"""Scripted, pattern-level rewrites for the 1.21.1 port (applied before hand edits).

Usage: python3 tools/port_rules.py src/main/java
Each rule is a regex rewrite; imports are added/removed afterwards based on what the
file now references.
"""
import re, sys
from pathlib import Path

REG = {  # ForgeRegistries name -> (BuiltInRegistries name, Registries key)
    "ITEMS": ("ITEM", "ITEM"), "BLOCKS": ("BLOCK", "BLOCK"), "ENTITY_TYPES": ("ENTITY_TYPE", "ENTITY_TYPE"),
    "BLOCK_ENTITY_TYPES": ("BLOCK_ENTITY_TYPE", "BLOCK_ENTITY_TYPE"), "SOUND_EVENTS": ("SOUND_EVENT", "SOUND_EVENT"),
    "RECIPE_TYPES": ("RECIPE_TYPE", "RECIPE_TYPE"), "RECIPE_SERIALIZERS": ("RECIPE_SERIALIZER", "RECIPE_SERIALIZER"),
    "MENU_TYPES": ("MENU", "MENU"), "MOB_EFFECTS": ("MOB_EFFECT", "MOB_EFFECT"), "POTIONS": ("POTION", "POTION"),
    "PARTICLE_TYPES": ("PARTICLE_TYPE", "PARTICLE_TYPE"), "FEATURES": ("FEATURE", "FEATURE"),
    "FLUIDS": ("FLUID", "FLUID"), "ATTRIBUTES": ("ATTRIBUTE", "ATTRIBUTE"),
}
# RegistryObject<T> -> DeferredHolder<R, T>
def holder_owner(t):
    base = t.split("<")[0].strip()
    m = {
        "Item": "Item", "SpindleItem": "Item", "Block": "Block", "MobEffect": "MobEffect", "Potion": "Potion",
        "CreativeModeTab": "CreativeModeTab", "SoundEvent": "SoundEvent", "Feature": "Feature<?>",
        "SimpleRecipeType": "RecipeType<?>", "RecipeType": "RecipeType<?>", "MenuType": "MenuType<?>",
        "EntityType": "EntityType<?>", "BlockEntityType": "BlockEntityType<?>", "ParticleType": "ParticleType<?>",
        "SimpleParticleType": "ParticleType<?>", "Attribute": "Attribute",
        "RecipeSerializer": "RecipeSerializer<?>",
    }
    return m.get(base)

def ro_repl(m):
    inner = m.group(1)
    owner = holder_owner(inner)
    return f"DeferredHolder<{owner}, {inner}>" if owner else m.group(0)

RULES = [
    # registries
    (r"DeferredRegister\.create\(\s*ForgeRegistries\.([A-Z_]+)\s*,", lambda m: f"DeferredRegister.create(Registries.{REG[m.group(1)][1]}," if m.group(1) in REG else m.group(0)),
    (r"ForgeRegistries\.([A-Z_]+)\.getValue\(", lambda m: f"BuiltInRegistries.{REG[m.group(1)][0]}.get(" if m.group(1) in REG else m.group(0)),
    (r"ForgeRegistries\.([A-Z_]+)\.getKeys\(\)", lambda m: f"BuiltInRegistries.{REG[m.group(1)][0]}.keySet()" if m.group(1) in REG else m.group(0)),
    (r"ForgeRegistries\.([A-Z_]+)\.getValues\(\)", lambda m: f"BuiltInRegistries.{REG[m.group(1)][0]}.stream().toList()" if m.group(1) in REG else m.group(0)),
    (r"ForgeRegistries\.(ITEMS|BLOCKS|ENTITY_TYPES|BLOCK_ENTITY_TYPES|SOUND_EVENTS|MOB_EFFECTS|POTIONS|PARTICLE_TYPES|FEATURES|FLUIDS|ATTRIBUTES|RECIPE_TYPES|MENU_TYPES)\b",
     lambda m: f"BuiltInRegistries.{REG[m.group(1)][0]}"),
    (r"RegistryObject<((?:[^<>]|<(?:[^<>]|<[^<>]*>)*>)+)>", ro_repl),
    # misc simple renames
    (r"\bTickEvent\.Phase\.END\b", "TickEvent.Phase.END"),  # handled by hand (H)
    (r"ItemStack\.isSameItemSameTags\(", "ItemStack.isSameItemSameComponents("),
    (r"\bAttributeModifier\.Operation\.ADDITION\b", "AttributeModifier.Operation.ADD_VALUE"),
    (r"\bAttributeModifier\.Operation\.MULTIPLY_BASE\b", "AttributeModifier.Operation.ADD_MULTIPLIED_BASE"),
    (r"\bAttributeModifier\.Operation\.MULTIPLY_TOTAL\b", "AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL"),
    (r"\bOperation\.ADDITION\b", "Operation.ADD_VALUE"),
    (r"\bOperation\.MULTIPLY_BASE\b", "Operation.ADD_MULTIPLIED_BASE"),
    (r"\bOperation\.MULTIPLY_TOTAL\b", "Operation.ADD_MULTIPLIED_TOTAL"),
    (r"\bTags\.Blocks\.STONE\b", "Tags.Blocks.STONES"),
    (r"\bTags\.Blocks\.SAND\b", "Tags.Blocks.SANDS"),
    (r"\bTags\.Blocks\.GRAVEL\b", "Tags.Blocks.GRAVELS"),
    (r"\bTags\.Blocks\.SANDSTONE\b", "Tags.Blocks.SANDSTONE_BLOCKS"),
    (r"\bTags\.Items\.SHEARS\b", "Tags.Items.TOOLS_SHEAR"),
    (r"\bTags\.Items\.ARMORS_BOOTS\b", "ItemTags.FOOT_ARMOR"),
    (r"new ResourceLocation\(([^,()]+),", r"ResourceLocation.fromNamespaceAndPath(\1,"),
    (r"new ResourceLocation\(", "ResourceLocation.parse("),
]

IMPORTS = {
    "BuiltInRegistries.": "net.minecraft.core.registries.BuiltInRegistries",
    "Registries.": "net.minecraft.core.registries.Registries",
    "DeferredHolder<": "net.neoforged.neoforge.registries.DeferredHolder",
    "ItemTags.": "net.minecraft.tags.ItemTags",
}
DROP = ["net.neoforged.neoforge.registries.ForgeRegistries", "net.neoforged.neoforge.registries.RegistryObject"]

def fix_imports(t):
    for imp in DROP:
        name = imp.rsplit(".", 1)[1]
        if not re.search(r"\b" + name + r"\b", re.sub(r"import [^;]+;", "", t)):
            t = t.replace(f"import {imp};\n", "")
    for marker, imp in IMPORTS.items():
        body = re.sub(r"import [^;]+;", "", t)
        simple = imp.rsplit(".", 1)[1]
        if marker == "Registries." and not re.search(r"(?<![A-Za-z])Registries\.", body):
            continue
        if marker != "Registries." and marker not in body:
            continue
        if f"import {imp};" in t or re.search(rf"import [\w.]+\.{simple};", t):
            continue
        t = re.sub(r"(package [^;]+;\n)", rf"\1import {imp};\n", t, count=1)
    return t

root = Path(sys.argv[1])
n = 0
for f in root.rglob("*.java"):
    t = f.read_text(encoding="utf-8")
    o = t
    for pat, rep in RULES:
        t = re.sub(pat, rep, t)
    if t != o:
        t = fix_imports(t)
        f.write_text(t, encoding="utf-8")
        n += 1
print(f"rewrote {n} files")
