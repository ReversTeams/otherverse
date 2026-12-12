# Port status: Java code ported to 1.21.1 NeoForge, not yet compiled

The Java has been ported (not just the build files). All 276 sources parse with the JDK 21 parser.
The project has not been compiled against Minecraft yet, so expect a round of compile errors
on the first `gradlew build`. PORTING_GUIDE.md explains the API changes behind each fix.

## What changed in the code
- Imports, registries (DeferredHolder), ResourceLocation, tags (forge -> c)
- Item NBT -> `ItemData` helper on top of the minecraft:custom_data component (old items keep data)
- Networking -> NeoForge payloads (`net/Channel`, `net/PacketContext`, `net/Target`); message classes unchanged
- Player practice capability -> data attachment (`OtherverseAttachments`)
- Item handler capabilities -> `Caps` helper + RegisterCapabilitiesEvent
- Tick / damage / interaction / spawn / pickup events -> NeoForge 21.1 events
- Enchantments: Blood Mending is now data/otherverse/enchantment/blood_mending.json (+ tags); `Enchants` helper
- Attributes (ResourceLocation ids), mob effects / potions as holders, brewing via RegisterBrewingRecipesEvent
- Block entities (HolderLookup.Provider save/load), blocks (useItemOn), saved data (SavedData.Factory)
- Armor material registered, dyeing via DYED_COLOR + minecraft:dyeable tag, food components
- Dimension teleports -> DimensionTransition; FillBucketEvent (removed) -> RightClickItem handler
- Rendering vertex API, GUI layer (LayeredDraw), partial ticks via DeltaTracker
- JEI 19 subtypes, GeckoLib 4 imports, Curios 9 API, Caelus -> NeoForgeMod.CREATIVE_FLIGHT
- Patchouli item strings -> component syntax

## Still to verify against the real 1.21.1 sources (mixins)
Mixin targets are only checked when the game loads them. These need checking first:
HorseInventoryMenuInjector, AbstractChestedHorseInjector, HorseInventoryScreenInjector,
ModelBakeryInjector, ItemRendererInjector, ServerPlayerInjector (new), FallingBlockEntityInjector,
BlockRenderDispatcherInjector, MultiPartInjector, LevelChunkInjector, BaseSpawnerInjector, ServerLevelInjector.
