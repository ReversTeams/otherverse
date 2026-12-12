"""List which 1.20.1 Forge -> 1.21.1 NeoForge changes each Java file needs.

Usage: python3 tools/scan_port.py [src/main/java]  > scan.md
Re-run after each round of fixes; a file drops off the list once its patterns are gone.
"""
import re, sys
from pathlib import Path
from collections import defaultdict

ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else "src/main/java")

# (guide section, label, regex)
CHECKS = [
    ("A", "Forge imports", r"import net\.minecraftforge\."),
    ("B", "Mod bus / event subscriber setup", r"FMLJavaModLoadingContext|@Mod\.EventBusSubscriber|Mod\.EventBusSubscriber\.Bus|DistExecutor"),
    ("C", "Registries (RegistryObject/ForgeRegistries)", r"RegistryObject|ForgeRegistries|IForgeRegistry"),
    ("D", "ResourceLocation constructor", r"new ResourceLocation\("),
    ("E", "ItemStack NBT -> data components", r"\.getTag\(\)|getOrCreateTag|\.setTag\(|\.hasTag\(|getTagElement|getOrCreateTagElement|removeTagKey"),
    ("F", "Capabilities", r"getCapability|LazyOptional|ICapabilityProvider|AttachCapabilitiesEvent|ForgeCapabilities|CapabilityManager|INBTSerializable"),
    ("G", "Networking", r"SimpleChannel|NetworkEvent|PacketDistributor|NetworkRegistry|FriendlyByteBuf"),
    ("H", "Tick events", r"TickEvent"),
    ("I", "Damage / living events", r"LivingHurtEvent|LivingAttackEvent|LivingDamageEvent|LivingSetAttackTargetEvent|LivingChangeTargetEvent|LivingEvent\.LivingTickEvent|LivingTickEvent"),
    ("J", "Enchantments (now data-driven)", r"Enchantments\.|EnchantmentHelper|extends Enchantment\b|EnchantmentCategory"),
    ("K", "Attributes / modifiers", r"AttributeModifier|Attributes\.|getAttribute\("),
    ("L", "Mob effects / potions", r"MobEffectInstance|PotionUtils|extends MobEffect\b|MobEffects\."),
    ("M", "Block entity save/load", r"saveAdditional|void load\(CompoundTag|getUpdateTag|ClientboundBlockEntityDataPacket"),
    ("N", "Item tooltip / use signatures", r"appendHoverText|getUseDuration|releaseUsing|initializeClient|IClientItemExtensions"),
    ("O", "Block interaction / codecs", r"InteractionResult use\(BlockState|extends BaseEntityBlock|extends Block\b"),
    ("P", "Recipes", r"implements Recipe<|RecipeSerializer|Container container\)|CraftingContainer|assemble\(|getResultItem\("),
    ("Q", "Entity data / spawning packets", r"defineSynchedData|getAddEntityPacket|NetworkHooks|ForgeSpawnEggItem|IEntityAdditionalSpawnData"),
    ("R", "Menus / screens", r"IForgeMenuType|openScreen|MenuType<"),
    ("S", "Teleporting / dimensions", r"ITeleporter|changeDimension|teleportTo\("),
    ("T", "Rendering (vertex API)", r"\.endVertex\(\)|\.vertex\(|\.uv2\(|\.overlayCoords\(|Tesselator|BufferBuilder|DefaultVertexFormat"),
    ("U", "Config", r"ForgeConfigSpec|ModConfig"),
    ("V", "Saved data", r"extends SavedData|computeIfAbsent|SavedData\.Factory"),
    ("W", "Loot modifiers / conditions", r"IGlobalLootModifier|LootModifier|LootItemCondition|GLM"),
    ("X", "Advancement triggers", r"SimpleCriterionTrigger|AbstractCriterionTriggerInstance|CriteriaTriggers"),
    ("Y", "Particles", r"ParticleType<|ParticleOptions|ParticleProvider|Deserializer"),
    ("Z", "Food / armor / tiers / dyes", r"FoodProperties|ArmorMaterial|ArmorItem|Tier\b|Tiers\.|DyeableLeatherItem|DyeableArmorItem"),
    ("T2", "Tags (forge -> c)", r"Tags\.(Items|Blocks|Biomes|EntityTypes)\.|\"forge\""),
    ("D2", "Integrations (Curios/JEI/GeckoLib/Pehkui/Caelus)", r"top\.theillusivec4|mezz\.jei|software\.bernie|virtuoel\.pehkui"),
    ("MX", "Mixin (verify target signature)", r"@Mixin\("),
]
COMPILED = [(s, l, re.compile(p)) for s, l, p in CHECKS]

per_file = {}
totals = defaultdict(int)
for f in sorted(ROOT.rglob("*.java")):
    text = f.read_text(encoding="utf-8", errors="replace")
    hits = []
    for s, l, rx in COMPILED:
        n = len(rx.findall(text))
        if n:
            hits.append((s, l, n))
            totals[s] += 1
    if hits:
        per_file[f.relative_to(ROOT).as_posix().replace("com/shermansplanet/otherverse/", "")] = hits

print(f"# Port scan: {len(per_file)} of {sum(1 for _ in ROOT.rglob('*.java'))} Java files need changes\n")
print("## Files per change type\n")
print("| Section | Change | Files |\n|---|---|---|")
for s, l, _ in CHECKS:
    if totals[s]:
        print(f"| {s} | {l} | {totals[s]} |")
print("\n## Per file\n")
print("Letters refer to sections in PORTING_GUIDE.md. Number in brackets = matches.\n")
print("| File | Changes |\n|---|---|")
for f, hits in sorted(per_file.items(), key=lambda kv: -sum(h[2] for h in kv[1])):
    print(f"| `{f}` | " + ", ".join(f"{s} ({n})" for s, _, n in hits) + " |")
