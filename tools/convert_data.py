"""Convert Pact Magic's data/ folder from the 1.20.1 Forge layout to 1.21.1 NeoForge.

Usage: python3 convert_data.py <path to src/main/resources>
Moves folders to their 1.21 singular names and rewrites JSON whose format changed.
Prints every file it touched.
"""
import json, os, shutil, sys
from pathlib import Path

root = Path(sys.argv[1])
data = root / "data"
log = []

def move(src, dst):
    if src.exists():
        dst.parent.mkdir(parents=True, exist_ok=True)
        if dst.exists():
            for f in src.rglob("*"):
                if f.is_file():
                    t = dst / f.relative_to(src)
                    t.parent.mkdir(parents=True, exist_ok=True)
                    shutil.move(str(f), str(t))
            shutil.rmtree(src)
        else:
            shutil.move(str(src), str(dst))
        log.append(f"moved   {src.relative_to(root)} -> {dst.relative_to(root)}")

# 1. Folder renames (1.21 uses singular registry folder names)
for ns in [p for p in data.iterdir() if p.is_dir()]:
    tags = ns / "tags"
    for old, new in [("items", "item"), ("blocks", "block"), ("entity_types", "entity_type"),
                     ("fluids", "fluid"), ("game_events", "game_event"), ("functions", "function")]:
        move(tags / old, tags / new)
    for old, new in [("advancements", "advancement"), ("recipes", "recipe"), ("loot_tables", "loot_table"),
                     ("structures", "structure"), ("predicates", "predicate"), ("item_modifiers", "item_modifier"),
                     ("functions", "function")]:
        move(ns / old, ns / new)
    # Forge-namespaced registries owned by the mod (biome modifiers)
    move(ns / "forge" / "biome_modifier", ns / "neoforge" / "biome_modifier")
    if (ns / "forge").exists() and not any((ns / "forge").iterdir()):
        (ns / "forge").rmdir()

# Global loot modifier list lives under the neoforge namespace now
move(data / "forge" / "loot_modifiers", data / "neoforge" / "loot_modifiers")

# 2. JSON rewrites
def item_pred(p):
    """1.20 item predicate -> 1.21 item predicate."""
    if not isinstance(p, dict):
        return p
    if "item" in p:
        p["items"] = p.pop("item")
    if "tag" in p:
        p["items"] = "#" + p.pop("tag")
    if "nbt" in p:
        p["components"] = json.loads(nbt_to_json(p.pop("nbt")))
    if "enchantments" in p:
        ench = p.pop("enchantments")
        for e in ench:
            if "enchantment" in e:
                e["enchantments"] = e.pop("enchantment")
        p.setdefault("predicates", {})["minecraft:enchantments"] = ench
    return p

def nbt_to_json(s):
    # The only NBT used in this mod is {"patchouli:book": "otherverse:x"} (as a string or an object),
    # which maps 1:1 onto Patchouli's patchouli:book data component.
    return s if isinstance(s, str) else json.dumps(s)

def walk(o, fn):
    if isinstance(o, dict):
        fn(o)
        for v in list(o.values()):
            walk(v, fn)
    elif isinstance(o, list):
        for v in o:
            walk(v, fn)

def fix(obj, kind):
    changed = [False]
    def f(d):
        before = json.dumps(d, sort_keys=True)
        # namespaces
        for k in ("type", "condition"):
            if isinstance(d.get(k), str) and d[k].startswith("forge:"):
                d[k] = "neoforge:" + d[k][len("forge:"):]
        # forge:* item/block tags became c:* common tags
        if isinstance(d.get("tag"), str) and d["tag"].startswith("forge:"):
            d["tag"] = "c:" + d["tag"][len("forge:"):]
        if kind == "recipe" and isinstance(d.get("result"), dict):
            r = d["result"]
            if "item" in r:
                r["id"] = r.pop("item")
            if "nbt" in r:
                r["components"] = json.loads(nbt_to_json(r.pop("nbt")))
        if kind == "advancement":
            ic = d.get("icon")
            if isinstance(ic, dict):
                if "item" in ic:
                    ic["id"] = ic.pop("item")
                if "nbt" in ic:
                    ic["components"] = json.loads(nbt_to_json(ic.pop("nbt")))
            if isinstance(d.get("items"), list) and d.get("items") and isinstance(d["items"][0], dict):
                d["items"] = [item_pred(x) for x in d["items"]]
        if d.get("condition") == "minecraft:match_tool" and "predicate" in d:
            item_pred(d["predicate"])
        if d.get("function") == "minecraft:looting_enchant":
            d["function"] = "minecraft:enchanted_count_increase"
            d["enchantment"] = "minecraft:looting"
        if json.dumps(d, sort_keys=True) != before:
            changed[0] = True
    walk(obj, f)
    return changed[0]

for path in sorted(data.rglob("*.json")):
    rel = path.relative_to(data).parts
    kind = rel[1] if len(rel) > 1 else ""
    try:
        obj = json.loads(path.read_text(encoding="utf-8"))
    except Exception as e:
        log.append(f"SKIPPED (bad json: {e}) {path.relative_to(root)}")
        continue
    if fix(obj, kind):
        path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        log.append(f"rewrote {path.relative_to(root)}")

print("\n".join(log))
