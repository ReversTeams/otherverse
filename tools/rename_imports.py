"""Mechanical Forge -> NeoForge 21.1 renames (packages and simple class renames only).

Usage: python3 tools/rename_imports.py src/main/java
Safe to run once before starting the manual port. It only rewrites names that map 1:1;
anything whose API changed (networking, capabilities, tick events, ...) is left for
PORTING_GUIDE.md and will show up as compile errors.
"""
import re, sys
from pathlib import Path

# Order matters: most specific first.
RENAMES = [
    # event bus / FML
    ("net.minecraftforge.eventbus.api.SubscribeEvent", "net.neoforged.bus.api.SubscribeEvent"),
    ("net.minecraftforge.eventbus.api.EventPriority", "net.neoforged.bus.api.EventPriority"),
    ("net.minecraftforge.eventbus.api.Event", "net.neoforged.bus.api.Event"),
    ("net.minecraftforge.eventbus.api.IEventBus", "net.neoforged.bus.api.IEventBus"),
    ("net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus", "net.neoforged.fml.common.EventBusSubscriber.Bus"),
    ("net.minecraftforge.fml.common.Mod.EventBusSubscriber", "net.neoforged.fml.common.EventBusSubscriber"),
    ("net.minecraftforge.fml.", "net.neoforged.fml."),
    ("net.minecraftforge.api.distmarker.", "net.neoforged.api.distmarker."),
    ("net.minecraftforge.common.MinecraftForge", "net.neoforged.neoforge.common.NeoForge"),
    # renamed extension interfaces
    ("net.minecraftforge.common.extensions.IForgeBlockEntity", "net.neoforged.neoforge.common.extensions.IBlockEntityExtension"),
    ("net.minecraftforge.common.extensions.IForgeItem", "net.neoforged.neoforge.common.extensions.IItemExtension"),
    ("net.minecraftforge.common.extensions.IForgeBlock", "net.neoforged.neoforge.common.extensions.IBlockExtension"),
    ("net.minecraftforge.common.extensions.IForgeMenuType", "net.neoforged.neoforge.common.extensions.IMenuTypeExtension"),
    ("net.minecraftforge.common.ForgeSpawnEggItem", "net.neoforged.neoforge.common.DeferredSpawnEggItem"),
    ("net.minecraftforge.common.ForgeConfigSpec", "net.neoforged.neoforge.common.ModConfigSpec"),
    ("net.minecraftforge.common.ForgeMod", "net.neoforged.neoforge.common.NeoForgeMod"),
    # everything else under net.minecraftforge.* moved under net.neoforged.neoforge.*
    ("net.minecraftforge.", "net.neoforged.neoforge."),
]
# Bare identifiers (only applied in code, after imports are fixed)
IDENT = [
    (r"\bMinecraftForge\.EVENT_BUS\b", "NeoForge.EVENT_BUS"),
    (r"@Mod\.EventBusSubscriber\b", "@EventBusSubscriber"),
    (r"\bMod\.EventBusSubscriber\.Bus\b", "EventBusSubscriber.Bus"),
    (r"\bIForgeBlockEntity\b", "IBlockEntityExtension"),
    (r"\bIForgeItem\b", "IItemExtension"),
    (r"\bIForgeMenuType\b", "IMenuTypeExtension"),
    (r"\bForgeSpawnEggItem\b", "DeferredSpawnEggItem"),
    (r"\bForgeConfigSpec\b", "ModConfigSpec"),
    (r"\bForgeMod\b", "NeoForgeMod"),
]

root = Path(sys.argv[1] if len(sys.argv) > 1 else "src/main/java")
changed = 0
for f in root.rglob("*.java"):
    t = f.read_text(encoding="utf-8")
    o = t
    for a, b in RENAMES:
        t = t.replace(a, b)
    for a, b in IDENT:
        t = re.sub(a, b, t)
    # files that used @Mod.EventBusSubscriber now need the top-level import
    if "@EventBusSubscriber" in t and "import net.neoforged.fml.common.EventBusSubscriber;" not in t:
        t = re.sub(r"(package [^;]+;\s*)", r"\1\nimport net.neoforged.fml.common.EventBusSubscriber;\n", t, count=1)
    if t != o:
        f.write_text(t, encoding="utf-8")
        changed += 1
print(f"updated {changed} files")
