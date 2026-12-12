package com.shermansplanet.otherverse.registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.Registries;

import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.Otherverse;
import com.shermansplanet.otherverse.artifacts.BrazierItem;
import com.shermansplanet.otherverse.artifacts.RealmWrackedCoalItem;
import com.shermansplanet.otherverse.artifacts.WitchHatItem;
import com.shermansplanet.otherverse.binding.ContractItem;
import com.shermansplanet.otherverse.binding.IdolItem;
import com.shermansplanet.otherverse.demesnes.EscapeRopeItem;
import com.shermansplanet.otherverse.demesnes.WritItem;
import com.shermansplanet.otherverse.diagrams.ChalkItem;
import com.shermansplanet.otherverse.familiar.FamiliarNameTagItem;
import com.shermansplanet.otherverse.ruins.ClaimArrowItem;
import com.shermansplanet.otherverse.ruins.EyelessEyeItem;
import com.shermansplanet.otherverse.spirits.Spirits;
import com.shermansplanet.otherverse.sympathy.BloodySpindleItem;
import com.shermansplanet.otherverse.sympathy.SpindleItem;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

public class OtherverseItems {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, Otherverse.MODID);
    public static final List<DeferredHolder<Item, SpindleItem>> SPINDLES = new ArrayList<>();

    public static final HashMap<Item, DyeColor> spindleColors = new HashMap<>();

    static {
        for (var spirit : Spirits.colorSpiritTypes) {
            var spindle = ITEMS.register("spindle_" + spirit.label(),
                    () -> {
                        var item = new SpindleItem(new Item.Properties());
                        for (var dyeCol : Spirits.colorsByDye.entrySet()) {
                            if (dyeCol.getValue() != spirit) continue;
                            spindleColors.put(item, dyeCol.getKey());
                            break;
                        }
                        return item;
                    });
            SPINDLES.add(spindle);
        }
    }

    // ArmorMaterial is a registry object in 1.21 (was an enum implementing the interface)
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Otherverse.MODID);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RUINS_MATERIAL = ARMOR_MATERIALS.register("ruins",
            () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 3);
                map.put(ArmorItem.Type.LEGGINGS, 6);
                map.put(ArmorItem.Type.CHESTPLATE, 8);
                map.put(ArmorItem.Type.HELMET, 3);
                map.put(ArmorItem.Type.BODY, 8);
            }), 10, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BONE_BLOCK_BREAK), () -> Ingredient.of(Items.SCULK),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "ruins"))),
                    2.0F, 0.0F));
    private static final int RUINS_DURABILITY_MULTIPLIER = 33;

    public static final DeferredHolder<Item, Item> CHALK = ITEMS.register("chalk",
            () -> new ChalkItem(new Item.Properties().durability(64)));
    public static final DeferredHolder<Item, Item> CHARCOAL_STICK = ITEMS.register("charcoal_stick",
            () -> new ChalkItem(new Item.Properties().durability(8)));
    public static final DeferredHolder<Item, Item> SALT = ITEMS.register("salt",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SULFUR = ITEMS.register("sulfur",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CINNABAR = ITEMS.register("cinnabar",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SULFUR_ORE = ITEMS.register("sulfur_ore",
            () -> new BlockItem(OtherverseBlocks.SULFUR_ORE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SALT_CRYSTALS = ITEMS.register("salt_crystals",
            () -> new BlockItem(OtherverseBlocks.SALT_CRYSTALS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> QUICKSILVER = ITEMS.register("quicksilver",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> WEB_OF_FATE = ITEMS.register("web_of_fate",
            () -> new BlockItem(OtherverseBlocks.WEB_OF_FATE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SELF = ITEMS.register("self",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONTRACT = ITEMS.register("contract",
            () -> new ContractItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> FAMILIAR_NAME_TAG = ITEMS.register("familiar_name_tag",
            () -> new FamiliarNameTagItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SLATE_SCAFFOLDING = ITEMS.register("slate_scaffolding",
            () -> new BlockItem(OtherverseBlocks.SLATE_SCAFFOLDING.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> IDOL = ITEMS.register("idol", IdolItem::new);
    public static final DeferredHolder<Item, Item> SPAWN_ALTAR = ITEMS.register("spawn_altar",
            () -> new BlockItem(OtherverseBlocks.SPAWN_ALTAR.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> BIOME_BRAZIER = ITEMS.register("biome_brazier",
            () -> new BrazierItem(OtherverseBlocks.BIOME_BRAZIER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> CINNABAR_BLOCK = ITEMS.register("cinnabar_block",
            () -> new BlockItem(OtherverseBlocks.CINNABAR_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SULFUR_BLOCK = ITEMS.register("sulfur_block",
            () -> new BlockItem(OtherverseBlocks.SULFUR_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SALT_BLOCK = ITEMS.register("salt_block",
            () -> new BlockItem(OtherverseBlocks.SALT_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> DEMESNE_BEACON = ITEMS.register("demesne_beacon",
            () -> new BlockItem(OtherverseBlocks.DEMESNE_BEACON.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> REDSTONE_NETHER_BRICKS = ITEMS.register("redstone_nether_bricks",
            () -> new BlockItem(OtherverseBlocks.REDSTONE_NETHER_BRICKS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> MEMORY_SNARE = ITEMS.register("memory_snare",
            () -> new BlockItem(OtherverseBlocks.MEMORY_SNARE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> WITCH_HAT = ITEMS.register("witch_hat",
            () -> new WitchHatItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> WRIT = ITEMS.register("writ",
            () -> new WritItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ESCAPE_ROPE = ITEMS.register("escape_rope",
            () -> new EscapeRopeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPINDLE_BLOODY = ITEMS.register("spindle_bloody",
            () -> new BloodySpindleItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPIRIT_TABLET = ITEMS.register("spirit_tablet",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> REALM_WRACKED_COAL = ITEMS.register("realm_wracked_coal",
            () -> new RealmWrackedCoalItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SCRYING_POWDER = ITEMS.register("scrying_powder",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONNECTION_BLOCKER = ITEMS.register("connection_blocker",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> HOMUNCULUS_HEART = ITEMS.register("homunculus_heart",
            () -> new Item(new Item.Properties().durability(20)));

    public static final DeferredHolder<Item, Item> SNUFFUR = ITEMS.register("snuffur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHIVER_TOOTH = ITEMS.register("shiver_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> GLOOM_TENDRIL = ITEMS.register("gloom_tendril", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ENDED_PEARL = ITEMS.register("ended_pearl", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BANSHEE_MEMBRANE = ITEMS.register("banshee_membrane", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FURY_ROD = ITEMS.register("fury_rod", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLUE_HONEY = ITEMS.register("blue_honey", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RANCID_FLESH = ITEMS.register("rancid_flesh", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> RUINS_HELMET = ITEMS.register("ruins_helmet", () -> new ArmorItem(RUINS_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(RUINS_DURABILITY_MULTIPLIER))));
    public static final DeferredHolder<Item, Item> RUINS_CHESTPLATE = ITEMS.register("ruins_chestplate", () -> new ArmorItem(RUINS_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(RUINS_DURABILITY_MULTIPLIER))));
    public static final DeferredHolder<Item, Item> RUINS_LEGGINGS = ITEMS.register("ruins_leggings", () -> new ArmorItem(RUINS_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(RUINS_DURABILITY_MULTIPLIER))));
    public static final DeferredHolder<Item, Item> RUINS_BOOTS = ITEMS.register("ruins_boots", () -> new ArmorItem(RUINS_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(RUINS_DURABILITY_MULTIPLIER))));

    public static final DeferredHolder<Item, Item> CLAIM_ARROW = ITEMS.register("claim_arrow", () -> new ClaimArrowItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> EYE_OF_THE_EYELESS = ITEMS.register("eye_of_the_eyeless", () -> new EyelessEyeItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> PLUM_BRICKS_ITEM = ITEMS.register("plum_bricks",
            () -> new BlockItem(OtherverseBlocks.PLUM_BRICKS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANTI_PURPUR_BLOCK_ITEM = ITEMS.register("anti_purpur_block",
            () -> new BlockItem(OtherverseBlocks.ANTI_PURPUR_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLANDSTONE_ITEM = ITEMS.register("blandstone",
            () -> new BlockItem(OtherverseBlocks.BLANDSTONE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLANDESITE_ITEM = ITEMS.register("blandesite",
            () -> new BlockItem(OtherverseBlocks.BLANDESITE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SERPENT_SOIL_ITEM = ITEMS.register("serpent_soil",
            () -> new BlockItem(OtherverseBlocks.SERPENT_SOIL.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> COOL_BIRCH_PLANKS_ITEM = ITEMS.register("cool_birch_planks",
            () -> new BlockItem(OtherverseBlocks.COOL_BIRCH_PLANKS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> ROYAL_BRICKS_ITEM = ITEMS.register("royal_bricks",
            () -> new BlockItem(OtherverseBlocks.ROYAL_BRICKS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> VERDANT_MUD_ITEM = ITEMS.register("verdant_mud",
            () -> new BlockItem(OtherverseBlocks.VERDANT_MUD.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> FOOLS_EMERALD_ITEM = ITEMS.register("fools_emerald",
            () -> new BlockItem(OtherverseBlocks.FOOLS_EMERALD.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SKIN_CORAL_ITEM = ITEMS.register("skin_coral_block",
            () -> new BlockItem(OtherverseBlocks.SKIN_CORAL_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> FORBIDDEN_CANDY_ITEM = ITEMS.register("forbidden_candy_block",
            () -> new BlockItem(OtherverseBlocks.FORBIDDEN_CANDY_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASTEL_QUARTZ_BRICKS_ITEM = ITEMS.register("pastel_quartz_bricks",
            () -> new BlockItem(OtherverseBlocks.PASTEL_QUARTZ_BRICKS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> BURGUNDY_TILES_ITEM = ITEMS.register("burgundy_tiles",
            () -> new BlockItem(OtherverseBlocks.BURGUNDY_TILES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHISELED_PLUMSTONE_ITEM = ITEMS.register("chiseled_plumstone",
            () -> new BlockItem(OtherverseBlocks.CHISELED_PLUMSTONE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> GHOSTLY_NETHERRACK_ITEM = ITEMS.register("ghostly_netherrack",
            () -> new BlockItem(OtherverseBlocks.GHOSTLY_NETHERRACK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> MUSTARD_DIRT_ITEM = ITEMS.register("mustard_dirt",
            () -> new BlockItem(OtherverseBlocks.MUSTARD_DIRT.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> INTESTINES = ITEMS.register("intestines",
            () -> new BlockItem(OtherverseBlocks.INTESTINES.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> ROTTEN_FLESH_BLOCK = ITEMS.register("rotten_flesh_block",
            () -> new BlockItem(OtherverseBlocks.ROTTEN_FLESH_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> TRUCHET = ITEMS.register("truchet",
            () -> new BlockItem(OtherverseBlocks.TRUCHET.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> GILDED_TRUCHET = ITEMS.register("gilded_truchet",
            () -> new BlockItem(OtherverseBlocks.GILDED_TRUCHET.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> CANDYCANE = ITEMS.register("candycane",
            () -> new BlockItem(OtherverseBlocks.CANDYCANE.get(), new Item.Properties()));
}
