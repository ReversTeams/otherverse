# Port scan: 206 of 269 Java files need changes

## Files per change type

| Section | Change | Files |
|---|---|---|
| A | Forge imports | 102 |
| B | Mod bus / event subscriber setup | 43 |
| C | Registries (RegistryObject/ForgeRegistries) | 42 |
| D | ResourceLocation constructor | 8 |
| E | ItemStack NBT -> data components | 51 |
| F | Capabilities | 14 |
| G | Networking | 44 |
| H | Tick events | 18 |
| I | Damage / living events | 11 |
| J | Enchantments (now data-driven) | 5 |
| K | Attributes / modifiers | 17 |
| L | Mob effects / potions | 18 |
| M | Block entity save/load | 10 |
| N | Item tooltip / use signatures | 5 |
| O | Block interaction / codecs | 8 |
| P | Recipes | 10 |
| Q | Entity data / spawning packets | 2 |
| R | Menus / screens | 2 |
| S | Teleporting / dimensions | 9 |
| T | Rendering (vertex API) | 8 |
| U | Config | 2 |
| V | Saved data | 12 |
| W | Loot modifiers / conditions | 2 |
| X | Advancement triggers | 3 |
| Y | Particles | 7 |
| Z | Food / armor / tiers / dyes | 7 |
| T2 | Tags (forge -> c) | 7 |
| D2 | Integrations (Curios/JEI/GeckoLib/Pehkui/Caelus) | 19 |
| MX | Mixin (verify target signature) | 44 |

## Per file

Letters refer to sections in PORTING_GUIDE.md. Number in brackets = matches.

| File | Changes |
|---|---|
| `familiar/FamiliarManager.java` | A (16), B (2), C (4), E (8), F (6), G (2), H (9), I (2), K (55), L (88), S (4), D2 (3) |
| `registries/OtherverseItems.java` | A (3), C (70), Z (30) |
| `Otherverse.java` | A (21), B (7), C (43), G (3), L (5), R (8), U (2), W (9), X (2), D2 (1) |
| `implement/ImplementManager.java` | A (19), B (2), C (6), E (24), F (8), H (4), I (1), K (18), Z (3), T2 (5), D2 (2) |
| `spirits/HallowHelper.java` | A (19), B (2), C (3), E (58), I (2), K (2), V (1) |
| `demesnes/DemesnesManager.java` | A (21), B (2), E (12), F (3), G (10), H (11), I (4), S (1), T2 (1) |
| `ruins/RuinsManager.java` | A (17), B (2), E (3), G (5), H (4), I (2), J (4), L (9), S (4), Z (7) |
| `artifacts/BiomeBrazierBlockEntity.java` | A (2), C (42), E (1), M (8), T2 (3) |
| `binding/BindingManager.java` | A (14), B (2), C (5), E (2), G (6), H (1), I (3), K (9), L (8) |
| `registries/OtherverseBlocks.java` | A (3), C (41) |
| `binding/MobBindingInfluenceUtils.java` | A (2), C (8), E (7), K (3), T2 (21) |
| `others/OtherAttributeSupplier.java` | A (4), B (2), K (35) |
| `spirits/SpiritLabeler.java` | A (4), C (10), K (10), P (2), V (1), Z (5), T2 (8) |
| `binding/ContractTask.java` | A (3), C (7), E (7), F (13), K (2), L (3), P (2), S (1) |
| `diagrams/ChalkCircle.java` | A (5), E (15), F (10), M (8) |
| `sympathy/SympathyManager.java` | A (14), B (2), E (9), H (5), I (3), J (3), D2 (2) |
| `artifacts/ArtifactManager.java` | A (8), B (2), C (3), E (15), K (4), T2 (4) |
| `spirits/SpiritTransfusions.java` | A (5), B (2), C (13), E (11), L (3), P (1) |
| `diagrams/DiagramManager.java` | A (17), B (2), E (3), G (1), H (5), I (1), M (1), V (1) |
| `demesnes/DemesnesBeacon.java` | A (7), C (1), E (1), F (10), G (2), M (8) |
| `diagrams/SelfManager.java` | A (6), B (2), H (4), K (11), L (3), Z (3) |
| `binding/ContractManager.java` | A (9), B (2), E (5), F (3), G (3), P (5) |
| `spirits/ShrineHelper.java` | A (1), E (1), G (2), K (1), L (15), V (5), Y (2) |
| `potions/OtherversePotions.java` | A (3), C (13), L (10) |
| `OtherverseConfig.java` | A (2), C (3), U (19) |
| `ClientEvents.java` | A (9), B (2), C (3), E (6), Y (2), D2 (1) |
| `OtherversePacketHandler.java` | A (5), B (12), G (6) |
| `spirits/PlacedHallowRenderer.java` | A (9), B (2), C (2), H (4), N (2), T (2), V (2) |
| `MacabreCompat.java` | A (8), B (2), C (5), E (3), F (4) |
| `PracticeWorldManager.java` | A (12), B (4), G (5) |
| `diagrams/DiagramSightRenderer.java` | A (11), B (2), H (6), T (2) |
| `mixin/CreeperInjector.java` | L (20), MX (1) |
| `demesnes/DemesnesPortalRenderer.java` | T (20) |
| `spirits/FleshTechManager.java` | A (5), B (2), H (1), I (3), K (9) |
| `artifacts/ConnectionBlockManager.java` | A (4), B (2), E (9), H (1), I (1), L (2) |
| `binding/BindingRenderer.java` | A (10), B (2), H (4), D2 (2) |
| `binding/MobItemUser.java` | A (6), B (2), L (6), N (2), S (1), V (1) |
| `integrations/jei/OtherverseJeiPlugin.java` | A (4), B (2), G (2), Q (2), D2 (8) |
| `mixin/ItemRendererInjector.java` | A (3), C (2), E (6), N (2), T (2), V (2), MX (1) |
| `capabilities/PracticeCapabilityAttacher.java` | A (5), D (1), F (11) |
| `demesnes/DemesnesRenderer.java` | A (9), B (2), G (2), H (4) |
| `ForgeClientEvents.java` | A (7), B (2), G (1), H (4), D2 (2) |
| `binding/IdolRenderer.java` | A (5), B (2), C (1), E (6), T (2) |
| `resources/OtherverseFeatureGen.java` | A (3), C (13) |
| `integrations/jei/SpiritExtractionRecipeCategory.java` | A (1), C (2), E (1), K (2), D2 (9) |
| `resources/ContractLootModifier.java` | A (3), C (1), E (1), W (10) |
| `artifacts/SpawnAltarBlockEntity.java` | A (1), C (3), D (1), E (1), M (8) |
| `binding/BoundGoal.java` | A (1), E (8), G (2), K (2), S (1) |
| `binding/IdolItem.java` | A (2), C (2), E (6), N (4) |
| `binding/MobTransfusions.java` | A (1), C (8), E (3), P (1), V (1) |
| `demesnes/EscapeRopeItem.java` | A (1), E (9), S (4) |
| `integrations/jei/BindingRecipeCategory.java` | A (1), C (2), K (2), D2 (9) |
| `ReskinManager.java` | A (4), B (2), D (1), H (4), V (2) |
| `artifacts/SpiritAmountRenderer.java` | A (7), B (2), H (4) |
| `demesnes/DemesnesPortal.java` | A (2), M (7), S (4) |
| `spirits/Chronomancy.java` | A (5), B (2), G (6) |
| `PracticeJsonManager.java` | A (1), C (11) |
| `binding/FleshbindingManager.java` | A (4), B (2), C (4), I (2) |
| `diagrams/ChalkLineBlock.java` | A (5), B (2), E (3), O (2) |
| `integrations/jei/BiomeCodeRecipeCategory.java` | A (1), C (1), E (1), D2 (9) |
| `diagrams/TransientDiagramData.java` | A (1), E (2), G (8) |
| `implement/ImplementSlot.java` | A (5), B (2), D (2), D2 (2) |
| `sympathy/SympathySelectRenderer.java` | A (7), B (2), G (2) |
| `SightManager.java` | A (5), B (2), G (2), H (1) |
| `binding/BindingOrFleshbinding.java` | E (8), K (2) |
| `implement/VeinMiningRenderer.java` | A (4), B (2), T (4) |
| `others/TyphloticJellyfish.java` | A (1), C (3), L (6) |
| `ruins/MemorySnareBlockEntity.java` | E (1), M (8) |
| `binding/LootHelper.java` | A (1), C (4), D (1), Y (2) |
| `integrations/jei/ColorTransfusionRecipeCategory.java` | D2 (8) |
| `integrations/jei/TransfusionRecipeCategory.java` | D2 (8) |
| `mixin/ItemEntityInjector.java` | A (1), C (2), E (4), MX (1) |
| `Keybindings.java` | A (5), B (2) |
| `PracticeWorldUpdateMessage.java` | A (1), C (3), G (3) |
| `familiar/TreeStripper.java` | A (4), B (2), T2 (1) |
| `capabilities/PracticeCapability.java` | A (4), F (2) |
| `demesnes/DemesnesWave.java` | A (1), C (2), K (2), D2 (1) |
| `diagrams/BlockFocus.java` | A (1), C (3), E (2) |
| `echoes/EchoEntity.java` | A (2), B (2), Q (2) |
| `implement/ImplementVeinMining.java` | A (3), B (2), E (1) |
| `mixin/BlockItemInjector.java` | E (3), X (2), MX (1) |
| `others/Buzzed.java` | A (3), B (2), G (1) |
| `spirits/SpiritColorAnalyzer.java` | A (1), C (3), Z (2) |
| `OtherverseClientPacketHandler.java` | A (3), F (1), G (1) |
| `echoes/EchoData.java` | A (1), C (3), D (1) |
| `echoes/EchoSyncedData.java` | A (1), C (4) |
| `integrations/jei/BindingRecipe.java` | P (5) |
| `integrations/jei/BiomeCodeRecipe.java` | P (5) |
| `integrations/jei/SpiritExtractionRecipe.java` | P (5) |
| `integrations/jei/TransfusionRecipe.java` | P (5) |
| `mixin/ArmorDyeRecipeInjector.java` | E (2), P (2), MX (1) |
| `spirits/SpiritTransfer.java` | E (5) |
| `spirits/particles/OtherverseParticles.java` | D (2), Y (3) |
| `sympathy/BloodySpindleItem.java` | E (4), N (1) |
| `SightOverlay.java` | A (4) |
| `artifacts/WitchHatRenderer.java` | A (2), D2 (2) |
| `capabilities/IPracticeCapability.java` | A (2), F (2) |
| `demesnes/ClaimedDemesneData.java` | A (1), C (3) |
| `mixin/AbstractClientPlayerInjector.java` | J (3), MX (1) |
| `mixin/BlockPlaceInjector.java` | E (3), MX (1) |
| `mixin/GeoEntityRendererInjector.java` | D2 (3), MX (1) |
| `others/Snuffer.java` | J (1), L (3) |
| `spirits/HallowParticle.java` | A (2), Y (2) |
| `spirits/particles/SpiritParticle.java` | A (2), Y (2) |
| `sympathy/BloodMendingEnchantment.java` | J (4) |
| `ItemOrEntityType.java` | G (3) |
| `SightToggleMessage.java` | G (3) |
| `binding/BindingUpdateMessage.java` | G (3) |
| `binding/GiveItemMessage.java` | G (3) |
| `capabilities/PracticeCapabilityImplementation.java` | A (1), G (2) |
| `demesnes/DemesnesClaimStartMessage.java` | G (3) |
| `demesnes/DemesnesClientboundMessage.java` | G (3) |
| `demesnes/DemesnesPerkMessage.java` | G (3) |
| `demesnes/DemesnesWarpMessage.java` | G (3) |
| `diagrams/ChalkCircleScreen.java` | G (3) |
| `diagrams/ChalkItem.java` | F (1), Z (2) |
| `diagrams/DiagramProcess.java` | E (3) |
| `familiar/SummonFamiliarMessage.java` | G (3) |
| `implement/FetchImplementMessage.java` | G (3) |
| `implement/SyncPracticeDataMessage.java` | G (3) |
| `integrations/jei/SmeltingTransfusionRecipeCategory.java` | D2 (3) |
| `mixin/BucketItemInjector.java` | E (2), MX (1) |
| `mixin/ContainerInjector.java` | A (2), MX (1) |
| `mixin/ItemStackInjector.java` | E (2), MX (1) |
| `mixin/NetherEffectsInjector.java` | A (2), MX (1) |
| `mixin/SpriteContentsInjector.java` | A (2), MX (1) |
| `resources/MobDrops.java` | A (1), B (2) |
| `ruins/ShockLightningMessage.java` | G (3) |
| `spirits/ColorSpiritMessage.java` | G (3) |
| `spirits/HallowUpdateMessage.java` | G (3) |
| `spirits/OverflowMessage.java` | G (3) |
| `spirits/SpiritItem.java` | E (3) |
| `spirits/Spirits.java` | A (1), C (2) |
| `spirits/particles/SpiritParticleType.java` | Y (3) |
| `sympathy/SympathyRangeUpdateMessage.java` | G (3) |
| `sympathy/SympathyUpdateMessage.java` | G (3) |
| `PracticeTrigger.java` | X (2) |
| `artifacts/RealmWrackedCoalItem.java` | A (2) |
| `artifacts/WitchHatItem.java` | D2 (2) |
| `binding/ContractItem.java` | E (2) |
| `demesnes/DemesnesBeaconBlock.java` | O (2) |
| `demesnes/DemesnesClaimMenu.java` | G (2) |
| `demesnes/DemesnesClaimScreen.java` | A (2) |
| `demesnes/DemesnesMenu.java` | G (2) |
| `demesnes/WritItem.java` | E (2) |
| `diagrams/ChalkCircleMenu.java` | G (2) |
| `diagrams/ChalkCircleRenderer.java` | T (2) |
| `echoes/EchoRenderer.java` | T (2) |
| `familiar/MobRetexturer.java` | V (2) |
| `mixin/FallingBlockEntityInjector.java` | E (1), MX (1) |
| `mixin/HorseInventoryMenuInjector.java` | R (1), MX (1) |
| `mixin/LevelChunkInjector.java` | F (1), MX (1) |
| `others/BansheeRenderer.java` | A (2) |
| `others/BuzzedModel.java` | A (2) |
| `others/BuzzedRenderer.java` | A (2) |
| `others/BuzzedSoundInstance.java` | A (2) |
| `others/SnufferModel.java` | A (2) |
| `spirits/HallowTextureManager.java` | A (2) |
| `spirits/SavedPracticeData.java` | M (1), V (1) |
| `spirits/SpiritAffinityTracker.java` | M (1), V (1) |
| `MobSpawnAnalyzer.java` | A (1) |
| `artifacts/BiomeBrazierBlock.java` | O (1) |
| `artifacts/BrazierItem.java` | A (1) |
| `artifacts/ConnectionReboundEffect.java` | L (1) |
| `artifacts/SpawnAltarBlock.java` | O (1) |
| `demesnes/DemesnesClaimRitual.java` | A (1) |
| `diagrams/Diagram.java` | M (1) |
| `diagrams/SlateScaffoldingBlock.java` | O (1) |
| `familiar/FamiliarBlessingEffect.java` | L (1) |
| `mixin/AbstractChestedHorseInjector.java` | MX (1) |
| `mixin/AllayInjector.java` | MX (1) |
| `mixin/BaseSpawnerInjector.java` | MX (1) |
| `mixin/BeaconBlockEntityInjector.java` | MX (1) |
| `mixin/BlockRenderDispatcherInjector.java` | MX (1) |
| `mixin/BrainInjector.java` | MX (1) |
| `mixin/ClientDataInjector.java` | MX (1) |
| `mixin/ClientLevelInjector.java` | MX (1) |
| `mixin/DragonSittingScanningPhaseInjector.java` | MX (1) |
| `mixin/EnderDragonInjector.java` | MX (1) |
| `mixin/FlowingFluidInjector.java` | MX (1) |
| `mixin/HorseInventoryScreenInjector.java` | MX (1) |
| `mixin/HttpTextureInjector.java` | MX (1) |
| `mixin/LivingEntityInjector.java` | MX (1) |
| `mixin/LivingEntityRendererInjector.java` | MX (1) |
| `mixin/MobInjector.java` | MX (1) |
| `mixin/ModelBakeryInjector.java` | MX (1) |
| `mixin/MonsterInjector.java` | MX (1) |
| `mixin/MultiPartInjector.java` | MX (1) |
| `mixin/NearestAttackableTargetGoalInjector.java` | MX (1) |
| `mixin/PhantomInjector.java` | MX (1) |
| `mixin/PlayerInjector.java` | MX (1) |
| `mixin/SensorInjector.java` | MX (1) |
| `mixin/ServerLevelInjector.java` | MX (1) |
| `mixin/ShulkerInjector.java` | MX (1) |
| `mixin/ThrownEggInjector.java` | MX (1) |
| `mixin/WardenInjector.java` | MX (1) |
| `mixin/WitherBossInjector.java` | MX (1) |
| `others/Guest.java` | S (1) |
| `others/TyphloticSharkModel.java` | D (1) |
| `potions/HeavinessEffect.java` | L (1) |
| `potions/RuinsBoundEffect.java` | L (1) |
| `registries/CrownBlock.java` | O (1) |
| `ruins/MemorySnareBlock.java` | O (1) |
| `spirits/HallowCommand.java` | E (1) |
| `spirits/TransfusionProcess.java` | E (1) |
| `sympathy/ColorableBlock.java` | O (1) |
