# Pact Magic (otherverse): porting from 1.20.1 Forge to 1.21.1 NeoForge

This folder is the 1.4.0 source with the **build, metadata and data files already converted**.
The Java code is untouched. This guide covers everything in the Java that has to change.
`PORT_SCAN.md` lists each Java file and the sections below that apply to it.

**Already done in this folder**

| Area | Change |
|---|---|
| Gradle | ForgeGradle 5 → ModDevGradle 2.0.149, Gradle 7.5.1 → 9.2.1, Java 17 → 21, NeoForge 21.1.268, Parchment 2024.11.17 |
| Dependencies | JEI 19.27.0.340, Patchouli 1.21.1-93-NEOFORGE, Curios 9.5.1+1.21.1, Pehkui 3.8.3-1.21-neoforge, GeckoLib 4.9.2. **Caelus removed** (see D2). |
| Metadata | `META-INF/mods.toml` → `src/main/templates/META-INF/neoforge.mods.toml` (values come from `gradle.properties`). Mixin config is now declared in it (`[[mixins]]`). |
| Mixins | `compatibilityLevel` → `JAVA_21`, refmap removed (NeoForge runs on Mojang names, so no refmap is needed) |
| `pack.mcmeta` | `pack_format` 9 → 34 |
| Data folders | `recipes`→`recipe`, `loot_tables`→`loot_table`, `advancements`→`advancement`, `structures`→`structure`, `tags/items`→`tags/item`, `tags/blocks`→`tags/block`, `data/forge/loot_modifiers`→`data/neoforge/loot_modifiers`, `otherverse/forge/biome_modifier`→`otherverse/neoforge/biome_modifier` |
| Data JSON (69 files) | Recipe results `item`→`id`, Patchouli book NBT → `"components": {"patchouli:book": ...}`, advancement icons and item predicates, `looting_enchant`→`enchanted_count_increase`, silk-touch `match_tool` predicate, `forge:` → `neoforge:` types/conditions, `forge:nuggets` → `c:nuggets` |

The two scripts in `tools/` are `convert_data.py` (already run) and `rename_imports.py` (not run, see step 1).

---

## Recommended order

Work through compile errors in this order. Each step clears a whole class of errors and makes the rest readable.

1. Run `python3 tools/rename_imports.py src/main/java`. It moves every `net.minecraftforge.*` import to its `net.neoforged.*` home (107 files) and renames 1:1 classes (`MinecraftForge.EVENT_BUS`, `@Mod.EventBusSubscriber`, `ForgeConfigSpec`, `IForgeBlockEntity`, ...). After that, everything still red is a real API change.
2. Do the mod entry point and registries (B, C, D) so the mod class compiles.
3. Do networking (G) and item data (E). These are the two biggest jobs.
4. Do capabilities → attachments (F), events (H, I), then the rest alphabetically.
5. Temporarily comment out `"mixins"` / `"client"` entries in `mixins.otherverse.json` that fail, get the game to launch, then fix mixins one by one (MX).
6. Last, the integrations (D2).

Run `python3 tools/scan_port.py > PORT_SCAN.md` any time to see what's left.

---

## A. Forge imports
Handled by `tools/rename_imports.py`. Leftover red imports point to one of the sections below:
`ForgeRegistries` → C, `TickEvent` → H, `NetworkEvent`/`SimpleChannel` → G, `LazyOptional`/`Capability`/`ForgeCapabilities`/`AttachCapabilitiesEvent` → F, `ITeleporter` → S, `DistExecutor` → B, `RegistryObject` → C.

## B. Mod entry point and event subscribers
```java
// 1.20.1
public Otherverse() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
// 1.21.1
public Otherverse(IEventBus modBus, ModContainer container) {
    container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
```
- `@Mod.EventBusSubscriber(modid=..., bus=Bus.MOD, value=Dist.CLIENT)` → `@EventBusSubscriber(modid=..., bus=EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)`. The default bus is still GAME (was FORGE).
- `MinecraftForge.EVENT_BUS` → `NeoForge.EVENT_BUS`.
- `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ...)` is gone. Use `if (FMLEnvironment.dist == Dist.CLIENT) ClientOnlyClass.method();` (keep the client code in a separate class so it isn't loaded on servers). Used in 4 files.

## C. Registries
- `ForgeRegistries.ITEMS` → `BuiltInRegistries.ITEM` (same for `BLOCK`, `ENTITY_TYPE`, `MOB_EFFECT`, `SOUND_EVENT`...). `.getValue(rl)` → `.get(rl)`, `.getKey(x)` stays.
- `DeferredRegister.create(ForgeRegistries.ITEMS, MODID)` → `DeferredRegister.createItems(MODID)` / `createBlocks(MODID)` / `DeferredRegister.create(Registries.ENTITY_TYPE, MODID)`.
- `RegistryObject<Item>` → `DeferredItem<Item>`, `RegistryObject<Block>` → `DeferredBlock<Block>`, anything else → `DeferredHolder<RegistryType, T>`. `.get()` still works, and a `DeferredHolder` **is** a `Holder`, which matters for effects/attributes (K, L).
- `ForgeSpawnEggItem` → `DeferredSpawnEggItem` (renamed by the script).
- `OtherverseItems.java` has ~70 registrations and 30 armor/tier references; it also needs Z.

## D. ResourceLocation
The constructor is private in 1.21. 8 files, 11 places.
```java
new ResourceLocation(MODID, "x")   → ResourceLocation.fromNamespaceAndPath(MODID, "x")
new ResourceLocation("ns:x")        → ResourceLocation.parse("ns:x")
new ResourceLocation("x")           → ResourceLocation.withDefaultNamespace("x")
```

## E. Item NBT → data components (51 files, ~230 places)
`ItemStack.getTag()/getOrCreateTag()/setTag()` no longer exist. The least invasive path for this mod is to keep the **same CompoundTag keys** inside the vanilla `minecraft:custom_data` component. Minecraft's own world upgrader moves old item NBT into `custom_data` automatically, so items in existing 1.20.1 worlds keep their data (contracts, linked positions, implement uses, escape rope coordinates...).

Add one helper:
```java
public final class ItemData {
    /** Read-only copy. Never write into this. */
    public static CompoundTag read(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
    public static boolean has(ItemStack s, String key) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(key);
    }
    public static void edit(ItemStack s, Consumer<CompoundTag> f) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, f);
    }
    public static void remove(ItemStack s, String key) { edit(s, t -> t.remove(key)); }
}
```
Then:
| 1.20.1 | 1.21.1 |
|---|---|
| `stack.hasTag() && stack.getTag().contains("k")` | `ItemData.has(stack, "k")` |
| `stack.getTag().getInt("k")` | `ItemData.read(stack).getInt("k")` |
| `stack.getOrCreateTag().putInt("k", v)` | `ItemData.edit(stack, t -> t.putInt("k", v))` |
| `stack.setTag(tag)` | `stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag))` |
| `stack.removeTagKey("k")` | `ItemData.remove(stack, "k")` |
| `ItemStack.isSameItemSameTags(a, b)` | `ItemStack.isSameItemSameComponents(a, b)` |
| `stack.getHoverName()` with `setHoverName` | `stack.set(DataComponents.CUSTOM_NAME, c)` |
| dye color in NBT (`dye_color`, `display.color`) | `DataComponents.DYED_COLOR` / `DyedItemColor` |
| `stack.save(tag)` / `ItemStack.of(tag)` | `stack.save(registries)` / `ItemStack.parseOptional(registries, tag)` |

**Watch out:** `read()` returns a copy. Code that grabs the tag and then mutates it (`var t = stack.getOrCreateTag(); t.putX(...)`) must be moved into `edit(...)` or the change is silently lost. Search for `getOrCreateTag()` assigned to a variable.

Most-used keys, for find-and-replace: `hallow` (68 uses, the spirit data placed on *any* item, including vanilla ones, e.g. `stack.getTag().getCompound("hallow")` in `ItemRendererInjector`), `sympathy_target`, `linked_position_x/y/z`, `material`, `contract`, `mob_data`, `escape_rope_x/y/z`, `sanction`, `implement_max_uses`, `implement_mode`, `dye_color`, `wracked_time`, `wracked_biome`, `sympathy_label`. Because `hallow` lives on vanilla items, `custom_data` is the right home for it: it works on every item without registering anything.

There are 13 places that assign `getOrCreateTag()` to a variable (`grep -rn "= .*getOrCreateTag()" src`). Those are the ones to convert to `edit(...)` with care.

Later, you can promote hot keys to proper `DataComponentType`s registered with `DeferredRegister.createDataComponents(MODID)`. That's cleaner, but not needed for the port.

## F. Capabilities → data attachments and block capabilities (14 files)
**Player practice data** (`capabilities/PracticeCapabilityAttacher`, `ImplementManager.PRACTICE_HANDLER`, `MacabreCompat`): replace the capability with an attachment.
```java
public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
public static final Supplier<AttachmentType<PracticeHandler>> PRACTICE =
        ATTACHMENTS.register("practice", () -> AttachmentType.serializable(PracticeHandler::new)
                .copyOnDeath().build());
// PracticeHandler implements INBTSerializable<CompoundTag>; methods now take HolderLookup.Provider:
//   CompoundTag serializeNBT(HolderLookup.Provider p) / void deserializeNBT(HolderLookup.Provider p, CompoundTag t)

player.getCapability(PRACTICE_HANDLER).ifPresent(p -> ...)   →   PracticeHandler p = player.getData(PRACTICE);
```
Delete `AttachCapabilitiesEvent` and the `PlayerEvent.Clone` copy handler. `copyOnDeath()` replaces it. Data stored under the old capability key won't carry over from 1.20.1 worlds. If that matters, read the old key once from `player.getPersistentData()` or the `ForgeCaps` tag in a login handler.

**Item handlers on block entities** (`binding/ContractTask`, `ContractManager`):
```java
be.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve()        // Optional
→ IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side); // nullable, side may be null
```
If the mod **exposes** item handlers on its own block entities, register them in `RegisterCapabilitiesEvent` (mod bus): `event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MY_BE.get(), (be, side) -> be.handler)`.

## G. Networking (44 files: 1 handler + messages + every send site)
`SimpleChannel` is gone. Each message becomes a `record` payload:
```java
public record SightToggleMessage(boolean on) implements CustomPacketPayload {
    public static final Type<SightToggleMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "sight_toggle"));
    public static final StreamCodec<ByteBuf, SightToggleMessage> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(SightToggleMessage::new, SightToggleMessage::on);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(SightToggleMessage msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> { ServerPlayer sp = (ServerPlayer) ctx.player(); ... });
    }
}
```
For messages with hand-written `encode/decode(FriendlyByteBuf)`, keep that code and use
`StreamCodec.ofMember(Msg::encode, Msg::new)` (with `Msg(RegistryFriendlyByteBuf buf)` as the decode constructor). Use `RegistryFriendlyByteBuf` if a message writes `ItemStack`s.

Registration (mod bus) replaces `OtherversePacketHandler.register()`:
```java
@SubscribeEvent
public static void register(RegisterPayloadHandlersEvent event) {
    PayloadRegistrar r = event.registrar("1");
    r.playToServer(SightToggleMessage.TYPE, SightToggleMessage.STREAM_CODEC, SightToggleMessage::handle);
    r.playToClient(PracticeUpdateMessage.TYPE, PracticeUpdateMessage.STREAM_CODEC, ClientHandlers::practiceUpdate);
}
```
Send sites:
| 1.20.1 | 1.21.1 |
|---|---|
| `INSTANCE.sendToServer(m)` | `PacketDistributor.sendToServer(m)` |
| `INSTANCE.send(PacketDistributor.PLAYER.with(() -> sp), m)` | `PacketDistributor.sendToPlayer(sp, m)` |
| `INSTANCE.send(PacketDistributor.ALL.noArg(), m)` | `PacketDistributor.sendToAllPlayers(m)` |
| `PacketDistributor.TRACKING_ENTITY.with(() -> e)` | `PacketDistributor.sendToPlayersTrackingEntity(e, m)` |
| `ctx.get().getSender()` | `ctx.player()` |
| `ctx.get().setPacketHandled(true)` | delete |

Client-bound handlers must not reference client classes directly from common code. Put them in a client-only class.

## H. Tick events (18 files)
`TickEvent` and `Phase` are gone. Each phase is its own event:
| 1.20.1 | 1.21.1 |
|---|---|
| `TickEvent.ServerTickEvent` + `phase == END` | `ServerTickEvent.Post` |
| `TickEvent.PlayerTickEvent` | `PlayerTickEvent.Pre` / `.Post` (`event.getEntity()` replaces `event.player`) |
| `TickEvent.LevelTickEvent` | `LevelTickEvent.Pre` / `.Post` (`event.getLevel()`) |
| `TickEvent.ClientTickEvent` | `ClientTickEvent.Pre` / `.Post` (client.event package) |
| `TickEvent.RenderTickEvent` | `RenderFrameEvent.Pre` / `.Post` |
| `LivingEvent.LivingTickEvent` | `EntityTickEvent.Pre` + `if (event.getEntity() instanceof LivingEntity le)` |

Also `event.side`/`event.phase` checks become redundant. `ServerTickEvent` has `getServer()`.

## I. Damage and targeting events (11 files)
| 1.20.1 | 1.21.1 |
|---|---|
| `LivingAttackEvent` (cancel before damage) | `LivingIncomingDamageEvent` (cancellable, `setAmount`) |
| `LivingHurtEvent` (modify amount) | `LivingIncomingDamageEvent` (before armor), or `LivingDamageEvent.Pre` (after armor, `setNewDamage`) |
| `LivingDamageEvent` | `LivingDamageEvent.Pre` / `.Post` |
| `LivingSetAttackTargetEvent` | `LivingChangeTargetEvent` |
| `event.setResult(Event.Result.DENY)` | most events now have typed setters; check each event class |

`EntityMobGriefingEvent` still exists. Its result is now `setCanGrief(boolean)`.

## J. Enchantments (5 files)
Enchantments are data-driven. `Enchantments.SILK_TOUCH` is a `ResourceKey`, not an object.
```java
Holder<Enchantment> silk = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
        .getHolderOrThrow(Enchantments.SILK_TOUCH);
int lvl = EnchantmentHelper.getItemEnchantmentLevel(silk, stack);
// or: stack.getEnchantments().getLevel(silk)
```
Any custom `Enchantment` subclass has to become a JSON file in `data/otherverse/enchantment/` with effect components.

## K. Attributes (17 files; FamiliarManager has 55 uses)
- `Attributes.MAX_HEALTH` etc. are now `Holder<Attribute>`. `getAttribute(Attributes.X)` still works.
- `new AttributeModifier(UUID, "name", amount, Operation.ADDITION)` → `new AttributeModifier(ResourceLocation id, amount, Operation.ADD_VALUE)`.
  Operations: `ADDITION`→`ADD_VALUE`, `MULTIPLY_BASE`→`ADD_MULTIPLIED_BASE`, `MULTIPLY_TOTAL`→`ADD_MULTIPLIED_TOTAL`.
- `removeModifier(UUID)` → `removeModifier(ResourceLocation)`. Make each old UUID constant a `ResourceLocation` constant.
- `Item#getAttributeModifiers(slot, stack)` → `ItemAttributeModifiers` component / `Item.Properties.attributes(...)`.

## L. Mob effects and potions (18 files; FamiliarManager 88 uses)
- `MobEffects.X` are `Holder<MobEffect>`. Your own registered effects are `DeferredHolder<MobEffect, ...>`, which are holders too. Pass the holder, not `.get()`: `new MobEffectInstance(MY_EFFECT, ...)`, `hasEffect(MY_EFFECT)`, `getEffect(MY_EFFECT)`.
- `MobEffect#applyEffectTick` now returns `boolean`. `isDurationEffectTick` → `shouldApplyEffectTickThisTick`.
- `PotionUtils` is gone: `stack.get(DataComponents.POTION_CONTENTS)` / `PotionContents.createItemStack(item, potionHolder)`.

## M. Block entity save/load (10 files)
```java
protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)   // was load(CompoundTag)
public CompoundTag getUpdateTag(HolderLookup.Provider registries)
public void onDataPacket(Connection c, ClientboundBlockEntityDataPacket p, HolderLookup.Provider registries)
```
Stored `ItemStack`s: `stack.save(registries)` / `ItemStack.parseOptional(registries, tag)`.

## N. Item method signatures (5 files)
- `appendHoverText(ItemStack, @Nullable Level, List<Component>, TooltipFlag)` → `appendHoverText(ItemStack, Item.TooltipContext, List<Component>, TooltipFlag)`.
- `getUseDuration(ItemStack)` → `getUseDuration(ItemStack, LivingEntity)`.
- `initializeClient(Consumer<IClientItemExtensions>)` is removed. Register in `RegisterClientExtensionsEvent` (mod bus, client): `event.registerItem(new MyExtensions(), MY_ITEM.get())`. Affects the witch hat and any custom-model armor.
- `stack.hurt(...)`/`hurtAndBreak(int, entity, consumer)` → `hurtAndBreak(int, LivingEntity, EquipmentSlot)` or `(int, ServerLevel, @Nullable ServerPlayer, Consumer<Item>)`.

## O. Blocks (8 files)
- `use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` is split:
  `useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)` → `InteractionResult`, and
  `useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` → `ItemInteractionResult`.
- Every `BaseEntityBlock` subclass must implement `protected MapCodec<? extends BaseEntityBlock> codec()`. `simpleCodec(MyBlock::new)` works for blocks with a `(Properties)` constructor.

## P. Recipes (10 files: transfusion, smelting transfusion, color transfusion, binding...)
- `Recipe<Container>` → `Recipe<I extends RecipeInput>`. Use `SingleRecipeInput`/`CraftingInput`, or write a small `record MyInput(...) implements RecipeInput`.
- `assemble(C, RegistryAccess)` → `assemble(I, HolderLookup.Provider)`. `getResultItem(RegistryAccess)` → `getResultItem(HolderLookup.Provider)`.
- `RecipeSerializer`: `fromJson/fromNetwork/toNetwork` → `MapCodec<T> codec()` + `StreamCodec<RegistryFriendlyByteBuf, T> streamCodec()` (build with `RecordCodecBuilder.mapCodec`).
- `RecipeManager.getAllRecipesFor(type)` returns `List<RecipeHolder<T>>`. Use `.value()`.
- JEI categories that list vanilla recipes receive `RecipeHolder`s too.

## Q. Entities (2 files)
- `defineSynchedData()` → `defineSynchedData(SynchedEntityData.Builder builder)` with `builder.define(KEY, default)`. Call `super`.
- Delete `getAddEntityPacket()` overrides that return `NetworkHooks.getEntitySpawningPacket(this)`. `IEntityAdditionalSpawnData` → `IEntityWithComplexSpawn` (methods take `RegistryFriendlyByteBuf`).

## R. Menus (2 files: horse/chest UI)
- `IForgeMenuType.create(...)` → `IMenuTypeExtension.create(...)` (script renames it).
- `NetworkHooks.openScreen(sp, provider, buf -> ...)` → `sp.openMenu(provider, buf -> ...)`.

## S. Teleporting / dimensions (9 files)
`ITeleporter` is gone.
```java
entity.changeDimension(new DimensionTransition(targetLevel, targetPos, entity.getDeltaMovement(),
        entity.getYRot(), entity.getXRot(), DimensionTransition.DO_NOTHING));
```
`ServerPlayer.teleportTo(ServerLevel, x, y, z, yRot, xRot)` still exists and is the simplest replacement for player teleports into the practice world / demesnes.

## T. Rendering (8 files)
The vertex builder API changed:
```java
vc.vertex(pose, x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(o).uv2(light).normal(n, nx, ny, nz).endVertex();
→ vc.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(o).setLight(light).setNormal(poseEntry, nx, ny, nz);
```
(no `endVertex`). For immediate drawing:
```java
BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
... b.addVertex(...).setColor(...);
BufferUploader.drawWithShader(b.buildOrThrow());
```
`RenderLevelStageEvent` still exists. `pose.last().normal()` arguments now take a `PoseStack.Pose`.

## U. Config (2 files)
`ForgeConfigSpec` → `ModConfigSpec` (script renames it). Register via `container.registerConfig(...)` (see B).

## V. SavedData (12 files: practice world, demesnes, sympathy...)
```java
level.getDataStorage().computeIfAbsent(MyData::load, MyData::new, "name")
→ level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(MyData::new, MyData::load, null), "name")
// load(CompoundTag tag, HolderLookup.Provider registries)
// save(CompoundTag tag, HolderLookup.Provider registries)
```

## W. Loot modifiers (2 files) and data-loading listeners
- `ContractLootModifier`: `CODEC` must be a `MapCodec` (`RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(...))`), `codec()` returns `MapCodec<? extends IGlobalLootModifier>`, register under `NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS`. `doApply(ObjectArrayList<ItemStack>, LootContext)` is unchanged.
- **`data/otherverse/loot_modifiers/end_city.json`** stores contract filters as raw numeric IDs (`"filter_0": 272`, `"block_0": 355`). Numeric registry IDs shift between versions. If these are item/block IDs, switch them to string IDs, or the end-city contract will target the wrong things.
- **`binding/LootHelper.java` line 30** reads the folder `"loot_tables"`. That folder is now `loot_table`, so change the string.
- If `practice/` (340 JSON files) is read with item or block IDs, those still work. Only the singular folder names above changed.

## X. Advancement trigger (3 files: `otherverse:perform_practice`)
`SimpleCriterionTrigger<T>` now needs `Codec<T> codec()`. `TriggerInstance` is a `record` implementing `SimpleCriterionTrigger.SimpleInstance` with `Optional<ContextAwarePredicate> player()`. Register it with `DeferredRegister.create(Registries.TRIGGER_TYPE, MODID)` instead of `CriteriaTriggers.register`.

## Y. Particles (7 files)
- `ParticleType` subclasses: `codec()` returns `MapCodec<T>`, add `StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec()`. Remove the `Deserializer`.
- `ParticleOptions`: drop `writeToNetwork` and `writeToString`. Only `getType()` remains.

## Z. Food, armor, tiers, dye (7 files, mostly OtherverseItems)
- `ArmorMaterial` is now a record registered in `Registries.ARMOR_MATERIAL`. Items take a `Holder<ArmorMaterial>`: `new ArmorItem(MY_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15)))`.
- `Tier#getLevel()` is gone. Use `getIncorrectBlocksForDrops()` (a block tag) / `SimpleTier`.
- `FoodProperties.Builder`: `.nutrition(n).saturationModifier(f).alwaysEdible()` (was `.alwaysEat()`), `.effect(() -> new MobEffectInstance(...), chance)`.
- `DyeableLeatherItem`/`DyeableArmorItem` are gone: use `DataComponents.DYED_COLOR` + add the item to the `minecraft:dyeable` tag. This also affects `ArmorDyeRecipeInjector` (MX).

## T2. Tags (7 Java files plus data)
`forge:` tags are `c:` tags now, and many were renamed (`Tags.*` constants already point to the new names):
| 1.20.1 | 1.21.1 |
|---|---|
| `Tags.Blocks.STONE` | `Tags.Blocks.STONES` |
| `Tags.Blocks.SAND` | `Tags.Blocks.SANDS` |
| `Tags.Blocks.GRAVEL` | `Tags.Blocks.GRAVELS` |
| `Tags.Blocks.SANDSTONE` | `Tags.Blocks.SANDSTONE_BLOCKS` |
| `Tags.Items.ARMORS_BOOTS` | `ItemTags.FOOT_ARMOR` (vanilla) |
| `Tags.Items.SHEARS` | `Tags.Items.TOOLS_SHEAR` |
| `Tags.Items.TOOLS`, `DYES`, `ARMORS`, biome `IS_*` tags | same names, `c:` namespace |

Check the remaining biome tags (`IS_DEAD`, `IS_MAGICAL`, ...) against `net.neoforged.neoforge.common.Tags.Biomes` in your IDE.

Data leftovers I didn't convert, because they never loaded in 1.20.1 either (no registry folder):
`data/forge/tags/armors_*.json`, `data/forge/tags/ores.json`, `data/forge/tags/ores_in_ground/netherrack.json`, and `data/minecraft/tags/item/coals/pickaxe.json`. If you want them to work, move them to `data/c/tags/item/...` or `data/c/tags/block/...`. Otherwise delete them.

## D2. Integrations (19 files)
- **Caelus (FamiliarManager lines 643, 897):** `CaelusApi.getInstance().getFlightAttribute()` → `NeoForgeMod.CREATIVE_FLIGHT` (a built-in NeoForge attribute). Remove the import. Caelus has already been dropped from the build and mods.toml.
- **GeckoLib 4 on 1.21:** the `software.bernie.geckolib.core.*` packages were folded in. `core.animatable.GeoAnimatable` → `software.bernie.geckolib.animatable.GeoAnimatable`, `core.animation.*` → `software.bernie.geckolib.animation.*`, `core.object.*` → `software.bernie.geckolib.util.*`/`constant.*`. Let the IDE re-import. `GeoRenderEvent` and `GeoEntityRenderer#getTextureLocation` are unchanged.
- **Pehkui:** API (`ScaleTypes`, `ScaleRegistries`) is unchanged.
- **Curios 9 (8 files):** `CuriosApi.getCuriosInventory(entity)` returns `Optional<ICuriosItemHandler>` (was `LazyOptional`). Item curios: implement `ICurioItem` on the item, or register `CuriosApi.registerCurio(item, curio)` in common setup. A `ICurio` *capability* is registered in `RegisterCapabilitiesEvent` via `CuriosCapability.ITEM`. Renderers: `CuriosRendererRegistry.register(item, () -> renderer)` in `FMLClientSetupEvent`. The slot/entity JSON in `data/otherverse/curios/` needs no change.
- **JEI 19 (7 files):** plugin API is the same. `IRecipeCategory#getBackground` is deprecated: switch to `getWidth()/getHeight()` + `draw(...)` if you get warnings. Vanilla recipe lookups return `RecipeHolder`.
- **Patchouli:** no Java usage. Books and the `patchouli:book` component in recipes/advancements are already converted.

## MX. Mixins (44 files)
Mojang names stay the same between 1.20.1 and 1.21.1 for most targets. Here's my read on each one. Verify every "changed" and "check" entry against the 1.21.1 sources in your IDE (Ctrl-click the target class after the first Gradle sync).

| Mixin | Target → method | Expected status |
|---|---|---|
| AbstractClientPlayerInjector | `AbstractClientPlayer.getSkinTextureLocation` | **changed.** Removed in 1.20.2; inject into `getSkin()` and return a modified `PlayerSkin` |
| PlayerInjector | `Player.findRespawnPositionAndUseSpawnBlock` | **changed.** Moved to `ServerPlayer`, now returns `Optional<ServerPlayer.RespawnPosAngle>` |
| ArmorDyeRecipeInjector | `ArmorDyeRecipe.assemble` | **changed.** Takes `(CraftingInput, HolderLookup.Provider)`; dye logic uses `DYED_COLOR` |
| HorseInventoryMenuInjector | `HorseInventoryMenu.<init>` | **changed.** Constructor gained an `int inventoryColumns` parameter |
| HorseInventoryScreenInjector | `HorseInventoryScreen.renderBg` | check. Constructor changed the same way; `renderBg` signature likely the same |
| AbstractChestedHorseInjector | `AbstractChestedHorse.getInventorySize` | **check.** Horse inventory sizing was reworked to `getInventoryColumns()` |
| ModelBakeryInjector | `ModelBakery.getModel` | **check.** ModelBakery moved to `ModelResourceLocation` keys in 1.21 |
| ItemStackInjector | `ItemStack.isBarVisible/getBarWidth/getBarColor` | check. Same names; NeoForge routes them through `IItemExtension` |
| ItemRendererInjector | `ItemRenderer.render/getModel` | check. `render` parameter list is the same in 1.21.1 |
| BlockRenderDispatcherInjector, MultiPartInjector, LevelChunkInjector, BaseSpawnerInjector, DragonSittingScanningPhaseInjector, PhantomInjector, ShulkerInjector | `@Redirect`/`@ModifyVariable`/`@Accessor` without a `method=` I could read | check each target member |
| BlockItemInjector, BlockPlaceInjector, BucketItemInjector, CreeperInjector, ThrownEggInjector, ItemEntityInjector, FallingBlockEntityInjector, FlowingFluidInjector, LivingEntityInjector, LivingEntityRendererInjector, MobInjector, MonsterInjector, NearestAttackableTargetGoalInjector, SensorInjector, BrainInjector, AllayInjector, WardenInjector, WitherBossInjector, EnderDragonInjector, BeaconBlockEntityInjector, ServerLevelInjector, ClientLevelInjector, ClientDataInjector, NetherEffectsInjector, SpriteContentsInjector, HttpTextureInjector | same method names | likely unchanged. Re-check `@At` targets that call methods listed in E–L (ItemStack NBT, effects, attributes, enchantments) |
| GeoEntityRendererInjector | GeckoLib `getTextureLocation` | likely unchanged. Fix the `core.animatable` import |
| ContainerInjector | `AbstractContainerMenu` | not listed in `mixins.otherverse.json` (dead code in 1.4.0) |

`"defaultRequire": 1` means a missed injection crashes at startup with the mixin name. That's the quickest way to find the broken ones.

## Things to test in-game after it compiles
Old 1.20.1 world upgrade (contracts, linked items, escape ropes keep data via `custom_data`), player practice data, the practice dimension and demesne teleports, the end-city contract loot, every Patchouli book opening from its recipe item, JEI transfusion categories, witch hat on the Curios head slot, familiar flight (CREATIVE_FLIGHT) and scaling (Pehkui).
