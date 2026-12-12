package com.shermansplanet.otherverse;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;


import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shermansplanet.otherverse.artifacts.BiomeBrazierBlockEntity;
import com.shermansplanet.otherverse.binding.BindingManager;
import com.shermansplanet.otherverse.binding.IdolItem;
import com.shermansplanet.otherverse.binding.LootHelper;
import com.shermansplanet.otherverse.binding.MobBindingInfluenceUtils;
import com.shermansplanet.otherverse.demesnes.*;
import com.shermansplanet.otherverse.diagrams.ChalkCircle;
import com.shermansplanet.otherverse.diagrams.ChalkCircleMenu;
import com.shermansplanet.otherverse.diagrams.ChalkCircleRenderer;
import com.shermansplanet.otherverse.echoes.EchoEntity;
import com.shermansplanet.otherverse.echoes.EchoRenderer;
import com.shermansplanet.otherverse.familiar.FamiliarManager;
import com.shermansplanet.otherverse.familiar.ThrownTNT;
import com.shermansplanet.otherverse.implement.ImplementManager;
import com.shermansplanet.otherverse.integrations.jei.BindingRecipe;
import com.shermansplanet.otherverse.integrations.jei.BiomeCodeRecipe;
import com.shermansplanet.otherverse.integrations.jei.SpiritExtractionRecipe;
import com.shermansplanet.otherverse.integrations.jei.TransfusionRecipe;
import com.shermansplanet.otherverse.others.*;
import com.shermansplanet.otherverse.potions.OtherversePotions;
import com.shermansplanet.otherverse.registries.OtherverseBlocks;
import com.shermansplanet.otherverse.registries.OtherverseItems;
import com.shermansplanet.otherverse.resources.ContractLootModifier;
import com.shermansplanet.otherverse.resources.OtherverseFeatureGen;
import com.shermansplanet.otherverse.artifacts.SpawnAltarBlockEntity;
import com.shermansplanet.otherverse.artifacts.SpawnAltarRenderer;
import com.shermansplanet.otherverse.ruins.MemorySnareBlockEntity;
import com.shermansplanet.otherverse.spirits.*;
import com.shermansplanet.otherverse.spirits.particles.OtherverseParticles;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.HashSet;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mod(Otherverse.MODID)
public class Otherverse {

    public static final String MODID = "otherverse";
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final PracticeJsonManager PRACTICE_JSON_MANAGER = new PracticeJsonManager();
    public static final LootHelper LOOT_HELPER = new LootHelper();
    public static final PracticeTrigger ADVANCEMENTS = new PracticeTrigger();

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_PRACTICE = CREATIVE_TABS.register("practice", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.otherverse.practice"))
            .icon(() -> OtherverseItems.CHALK.get().getDefaultInstance())
            .build()
    );
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_OTHERS = CREATIVE_TABS.register("others", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.otherverse.others"))
            .icon(() -> OtherverseItems.IDOL.get().getDefaultInstance())
            .build()
    );
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SPIRITS = CREATIVE_TABS.register("spirits", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.otherverse.spirits"))
            .icon(() -> Spirits.spiritItems.get(Spirits.COLOR_GRAY).get().getDefaultInstance())
            .build()
    );

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> GLM = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);
    private static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ContractLootModifier>> CONTRACT_LOOT = GLM.register("contract_loot", () -> ContractLootModifier.CODEC);

    // Enchantments are data-driven in 1.21: see data/otherverse/enchantment/blood_mending.json
    public static final ResourceKey<Enchantment> BLOOD_MENDING = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(MODID, "blood_mending"));

    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, MODID);
    private static final DeferredHolder<CriterionTrigger<?>, PracticeTrigger> PRACTICE_TRIGGER = TRIGGERS.register("perform_practice", () -> ADVANCEMENTS);

    private static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPLEMENT_RITUAL = SOUND_EVENTS.register("implement",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "implement")));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<EchoEntity>> ENTITY_ECHO = ENTITIES.register("echo",
            () -> EntityType.Builder.<EchoEntity>of(EchoEntity::new, MobCategory.MISC)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "echo"))));

    public static final DeferredHolder<EntityType<?>, EntityType<TyphloticShark>> TYPHLOTIC_SHARK = ENTITIES.register("typhlotic_shark",
            () -> EntityType.Builder.of(TyphloticShark::new, MobCategory.MONSTER)
                    .immuneTo(Blocks.POWDER_SNOW).sized(0.9F, 0.5F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "typhlotic_shark"))));

    public static final DeferredHolder<EntityType<?>, EntityType<TyphloticJellyfish>> TYPHLOTIC_JELLYFISH = ENTITIES.register("typhlotic_jellyfish",
            () -> EntityType.Builder.of(TyphloticJellyfish::new, MobCategory.MONSTER)
                    .sized(1.5F, 1F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "typhlotic_jellyfish"))));

    public static final DeferredHolder<EntityType<?>, EntityType<TyphloticZombie>> TYPHLOTIC_ZOMBIE = ENTITIES.register("typhlotic_zombie",
            () -> EntityType.Builder.of(TyphloticZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "typhlotic_zombie"))));

    public static final DeferredHolder<EntityType<?>, EntityType<Snuffer>> SNUFFER = ENTITIES.register("snuffer",
            () -> EntityType.Builder.of(Snuffer::new, MobCategory.MONSTER)
                    .sized(1.9F, 1.75F).fireImmune().clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "snuffer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<Guest>> GUEST = ENTITIES.register("guest",
            () -> EntityType.Builder.of(Guest::new, MobCategory.MONSTER)
                    .sized(0.6F, 2.9F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "guest"))));

    public static final DeferredHolder<EntityType<?>, EntityType<Buzzed>> BUZZED = ENTITIES.register("buzzed",
            () -> EntityType.Builder.of(Buzzed::new, MobCategory.MONSTER)
                    .sized(0.7F, 0.6F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "buzzed"))));

    public static final DeferredHolder<EntityType<?>, EntityType<Fury>> FURY = ENTITIES.register("fury",
            () -> EntityType.Builder.of(Fury::new, MobCategory.MONSTER)
                    .fireImmune().sized(0.6F, 1.8F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "fury"))));

    public static final DeferredHolder<EntityType<?>, EntityType<Banshee>> BANSHEE = ENTITIES.register("banshee",
            () -> EntityType.Builder.of(Banshee::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.5F).clientTrackingRange(8)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "banshee"))));

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownTNT>> ENTITY_THROWN_TNT = ENTITIES.register("thrown_tnt",
            () -> EntityType.Builder.<ThrownTNT>of(ThrownTNT::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(MODID, "thrown_tnt"))));

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChalkCircle>> CHALK_CIRCLE =
            BLOCK_ENTITIES.register("chalk_circle",
                    () -> BlockEntityType.Builder.of(ChalkCircle::new, OtherverseBlocks.CHALK_LINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpawnAltarBlockEntity>> SPAWN_ALTAR_ENTITY =
            BLOCK_ENTITIES.register("spawn_altar",
                    () -> BlockEntityType.Builder.of(SpawnAltarBlockEntity::new, OtherverseBlocks.SPAWN_ALTAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BiomeBrazierBlockEntity>> BIOME_BRAZIER_ENTITY =
            BLOCK_ENTITIES.register("biome_brazier",
                    () -> BlockEntityType.Builder.of(BiomeBrazierBlockEntity::new, OtherverseBlocks.BIOME_BRAZIER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DemesnesBeacon>> DEMESNES_BEACON_ENTITY =
            BLOCK_ENTITIES.register("demesnes_beacon",
                    () -> BlockEntityType.Builder.of(DemesnesBeacon::new, OtherverseBlocks.DEMESNE_BEACON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DemesnesPortal>> DEMESNES_PORTAL_ENTITY =
            BLOCK_ENTITIES.register("demesnes_portal",
                    () -> BlockEntityType.Builder.of(DemesnesPortal::new, OtherverseBlocks.DEMESNE_PORTAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MemorySnareBlockEntity>> MEMORY_SNARE_ENTITY =
            BLOCK_ENTITIES.register("memory_snare",
                    () -> BlockEntityType.Builder.of(MemorySnareBlockEntity::new, OtherverseBlocks.MEMORY_SNARE.get()).build(null));

    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MODID);
    public static final DeferredHolder<RecipeType<?>, SimpleRecipeType<SpiritExtractionRecipe>> SPIRIT_EXTRACTION = RECIPE_TYPES
            .register("spirit_extraction", () -> new SimpleRecipeType<>(MODID + ":spirit_extraction"));
    public static final DeferredHolder<RecipeType<?>, SimpleRecipeType<BindingRecipe>> BINDING = RECIPE_TYPES
            .register("binding", () -> new SimpleRecipeType<>(MODID + ":binding"));
    public static final DeferredHolder<RecipeType<?>, SimpleRecipeType<TransfusionRecipe>> TRANSFUSION = RECIPE_TYPES
            .register("transfusion", () -> new SimpleRecipeType<>(MODID + ":transfusion"));
    public static final DeferredHolder<RecipeType<?>, SimpleRecipeType<BiomeCodeRecipe>> BIOME_CODE = RECIPE_TYPES
            .register("biome_code", () -> new SimpleRecipeType<>(MODID + ":biome_code"));

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<DemesnesClaimMenu>> DEMESNES_CLAIM_MENU =
            MENU_TYPES.register("demesnes_claim_menu",
                    () -> IMenuTypeExtension.create(DemesnesClaimMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<DemesnesMenu>> DEMESNES_MENU =
            MENU_TYPES.register("demesnes_menu",
                    () -> IMenuTypeExtension.create(DemesnesMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ChalkCircleMenu>> CHALK_CIRCLE_MENU =
            MENU_TYPES.register("chalk_circle_menu",
                    () -> IMenuTypeExtension.create(ChalkCircleMenu::new));

    public Otherverse(IEventBus modEventBus, ModContainer container) {
        ENTITIES.register(modEventBus);
        OtherverseBlocks.BLOCKS.register(modEventBus);
        for (SpiritType st : Spirits.allSpiritTypes) {
            if (st == Spirits.EMPTY) continue;
            DeferredHolder<Item, Item> item = OtherverseItems.ITEMS.register(st.GetResourceLocation(),
                    () -> new SpiritItem(st, new Item.Properties()));
            Spirits.spiritItems.put(st, item);
        }
        OtherverseItems.ARMOR_MATERIALS.register(modEventBus);
        OtherverseItems.ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        SOUND_EVENTS.register(modEventBus);
        RECIPE_TYPES.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        TRIGGERS.register(modEventBus);
        OtherverseAttachments.ATTACHMENTS.register(modEventBus);
        GLM.register(modEventBus);
        OtherverseFeatureGen.FEATURES.register(modEventBus);
        bind(modEventBus, Registries.PARTICLE_TYPE, OtherverseParticles::registerParticles);

        OtherversePotions.EFFECTS.register(modEventBus);
        OtherversePotions.POTIONS.register(modEventBus);

        modEventBus.addListener(this::onSetup);

        IEventBus forgeEventBus = NeoForge.EVENT_BUS;
        forgeEventBus.register(BindingManager.class);
        forgeEventBus.addListener(this::addReloadListeners);

        modEventBus.addListener(OtherversePacketHandler::register);
        modEventBus.addListener(Caps::register);
        forgeEventBus.addListener(this::registerBrewing);

        CuriosApi.registerCurioPredicate(ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "implement_predicate"),
                (slotResult) -> ImplementManager.isImplement(slotResult.stack()));

        container.registerConfig(ModConfig.Type.COMMON, OtherverseConfig.SPEC, Otherverse.MODID + ".toml");
    }

    public static ChunkPos chunkAt(BlockPos pos) {
        return new ChunkPos(Mth.floor(pos.getX() / 16f), Mth.floor(pos.getZ() / 16f));
    }

    private static <T> void bind(IEventBus modBus, ResourceKey<Registry<T>> registry, Consumer<BiConsumer<T, ResourceLocation>> source) {
        modBus.addListener((RegisterEvent event) -> {
            if (registry.equals(event.getRegistryKey())) {
                source.accept((t, rl) -> event.register(registry, rl, () -> t));
            }
        });
    }

    public static boolean isDay(ServerLevel overworld) {
        return overworld.getDayTime() % 24000 < 12000;
    }

    public void addReloadListeners(AddReloadListenerEvent event) {
        PRACTICE_JSON_MANAGER.registryAccess = event.getRegistryAccess();
        event.addListener(PRACTICE_JSON_MANAGER);
        event.addListener(LOOT_HELPER);
        MobSpawnAnalyzer.addListeners(event);
    }

    public static String fromItem(ItemStack s) {
        if (s.is(OtherverseItems.IDOL.get())) {
            return "entity." + BuiltInRegistries.ENTITY_TYPE.getKey(IdolItem.getType(s)).toString();
        }
        return "item." + BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
    }

    public static ItemStack toItem(String s) {
        if (s.startsWith("entity")) {
            return MobBindingInfluenceUtils.getIdol(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(s.substring(7))));
        } else {
            return BuiltInRegistries.ITEM.get(ResourceLocation.parse(s.substring(5))).getDefaultInstance();
        }
    }

    public void onSetup(FMLCommonSetupEvent event) {
    }

    public void registerBrewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addMix(Potions.AWKWARD, Items.SLIME_BALL, OtherversePotions.WATER_RESISTANCE_POTION);
        event.getBuilder().addMix(OtherversePotions.WATER_RESISTANCE_POTION, Items.REDSTONE, OtherversePotions.LONG_WATER_RESISTANCE_POTION);
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onClientJoin(ClientPlayerNetworkEvent.LoggingIn event) {
            SpiritColorAnalyzer.AnalyzeAllColors();
        }

        @SubscribeEvent
        public static void onClientLeave(ClientPlayerNetworkEvent.LoggingOut event) {
            PracticeWorldManager.jeiInitialized = false;
        }
/*
        @SubscribeEvent
        public static void levelLoad(LevelEvent.Load event) {
            MobBindingInfluenceUtils.makeIdols(Minecraft.getInstance().level);
            if (event.getLevel() instanceof ClientLevel cl) DiagramManager.getOrCreateLevelData(cl); // do we need this??
        }*/
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ENTITY_ECHO.get(), EchoRenderer::new);
            event.registerEntityRenderer(TYPHLOTIC_SHARK.get(), TyphloticSharkRenderer::new);
            event.registerEntityRenderer(TYPHLOTIC_JELLYFISH.get(), TyphloticJellyfishRenderer::new);
            event.registerEntityRenderer(SNUFFER.get(), SnufferRenderer::new);
            event.registerEntityRenderer(GUEST.get(), GuestRenderer::new);
            event.registerEntityRenderer(BUZZED.get(), BuzzedRenderer::new);
            event.registerEntityRenderer(FURY.get(), FuryRenderer::new);
            event.registerEntityRenderer(BANSHEE.get(), BansheeRenderer::new);
            event.registerEntityRenderer(TYPHLOTIC_ZOMBIE.get(), TyphloticZombieRenderer::new);

            event.registerEntityRenderer(ENTITY_THROWN_TNT.get(), ThrownItemRenderer::new);
            event.registerBlockEntityRenderer(CHALK_CIRCLE.get(), ChalkCircleRenderer::new);
            event.registerBlockEntityRenderer(DEMESNES_BEACON_ENTITY.get(), DemesnesBeaconRenderer::new);
            event.registerBlockEntityRenderer(DEMESNES_PORTAL_ENTITY.get(), DemesnesPortalRenderer::new);
            event.registerBlockEntityRenderer(SPAWN_ALTAR_ENTITY.get(), SpawnAltarRenderer::new);
        }

        @SubscribeEvent
        public static void registerLayerDefinition(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(TyphloticSharkModel.LAYER_LOCATION, TyphloticSharkModel::createBodyLayer);
            event.registerLayerDefinition(TyphloticJellyfishModel.LAYER_LOCATION, TyphloticJellyfishModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiLayersEvent event) {
            event.registerBelowAll(ResourceLocation.fromNamespaceAndPath(MODID, "practitioner_sight"), SightOverlay.instance);
        }
    }
}
