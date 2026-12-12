package com.shermansplanet.otherverse.registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.Registries;

import com.shermansplanet.otherverse.Otherverse;
import com.shermansplanet.otherverse.artifacts.BiomeBrazierBlock;
import com.shermansplanet.otherverse.artifacts.SpawnAltarBlock;
import com.shermansplanet.otherverse.demesnes.DemesnesBeaconBlock;
import com.shermansplanet.otherverse.demesnes.DemesnesPortalBlock;
import com.shermansplanet.otherverse.diagrams.ChalkLineBlock;
import com.shermansplanet.otherverse.diagrams.SlateScaffoldingBlock;
import com.shermansplanet.otherverse.ruins.MemorySnareBlock;
import com.shermansplanet.otherverse.ruins.RedstoneNetherBricksBlock;
import com.shermansplanet.otherverse.sympathy.FateWebBlock;
import com.shermansplanet.otherverse.sympathy.SelectorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredRegister;

public class OtherverseBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, Otherverse.MODID);
    public static final DeferredHolder<Block, Block> CHALK_LINE = BLOCKS.register("chalk_line",
            ChalkLineBlock::new);
    public static final DeferredHolder<Block, Block> WEB_OF_FATE = BLOCKS.register("web_of_fate",
            () -> new FateWebBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TRIPWIRE)));
    public static final DeferredHolder<Block, Block> SELECTOR = BLOCKS.register("selector",
            () -> new SelectorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AIR).noCollission()));
    public static final DeferredHolder<Block, Block> FAMILIAR_CROWN = BLOCKS.register("familiar_crown",
            () -> new CrownBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AIR)));
    public static final DeferredHolder<Block, Block> SLATE_SCAFFOLDING = BLOCKS
            .register("slate_scaffolding", () -> new SlateScaffoldingBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).noOcclusion().sound(SoundType.DEEPSLATE_TILES).dynamicShape().isValidSpawn(OtherverseBlocks::never).pushReaction(PushReaction.DESTROY).isRedstoneConductor(OtherverseBlocks::never)));
    public static final DeferredHolder<Block, Block> SALT_CRYSTALS = BLOCKS.register("salt_crystals",
            () -> new AmethystClusterBlock(7, 3,
                    BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).forceSolidOn().noOcclusion()
                            .sound(SoundType.AMETHYST_CLUSTER).lightLevel(x -> 0).strength(0.3F).pushReaction(PushReaction.DESTROY)));
    public static final DeferredHolder<Block, Block> SULFUR_ORE = BLOCKS.register("sulfur_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_QUARTZ_ORE)));
    /*public static final DeferredHolder<Block, Block> BEAST_SKULL = BLOCKS.register("beastskull",
            () -> new AmethystClusterBlock(7, 3,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));*/
    public static final DeferredHolder<Block, Block> SPAWN_ALTAR = BLOCKS.register("spawn_altar",
            () -> new SpawnAltarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
    public static final DeferredHolder<Block, Block> BIOME_BRAZIER = BLOCKS.register("biome_brazier",
            () -> new BiomeBrazierBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).lightLevel(
                    (p_50763_) -> (p_50763_.getValue(BlockStateProperties.LIT) || p_50763_.getValue(BiomeBrazierBlock.SCRY)) ? 15 : 0)));
    public static final DeferredHolder<Block, Block> CINNABAR_BLOCK = BLOCKS.register("cinnabar_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)));
    public static final DeferredHolder<Block, Block> SULFUR_BLOCK = BLOCKS.register("sulfur_block",
            () -> new Block(BlockBehaviour.Properties.of().strength(0.3f)));
    public static final DeferredHolder<Block, Block> SALT_BLOCK = BLOCKS.register("salt_block",
            () -> new Block(BlockBehaviour.Properties.of().strength(0.3f)));
    public static final DeferredHolder<Block, Block> DEMESNE_BEACON = BLOCKS.register("demesne_beacon",
            () -> new DemesnesBeaconBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEACON)));
    public static final DeferredHolder<Block, Block> DEMESNE_PORTAL = BLOCKS.register("demesne_portal",
            () -> new DemesnesPortalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AIR)));
    public static final DeferredHolder<Block, Block> REDSTONE_NETHER_BRICKS = BLOCKS.register("redstone_nether_bricks",
            () -> new RedstoneNetherBricksBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RED_NETHER_BRICKS)));
    public static final DeferredHolder<Block, Block> MEMORY_SNARE = BLOCKS.register("memory_snare",
            () -> new MemorySnareBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).sound(SoundType.SCULK_SENSOR).lightLevel(bs -> 8)));

    public static final DeferredHolder<Block, Block> PLUM_BRICKS = BLOCKS.register("plum_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)));
    public static final DeferredHolder<Block, Block> ANTI_PURPUR_BLOCK = BLOCKS.register("anti_purpur_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PURPUR_BLOCK)));
    public static final DeferredHolder<Block, Block> BLANDSTONE = BLOCKS.register("blandstone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE)));
    public static final DeferredHolder<Block, Block> BLANDESITE = BLOCKS.register("blandesite",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE)));
    public static final DeferredHolder<Block, Block> SERPENT_SOIL = BLOCKS.register("serpent_soil",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SOUL_SOIL)));
    public static final DeferredHolder<Block, Block> COOL_BIRCH_PLANKS = BLOCKS.register("cool_birch_planks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_PLANKS)));
    public static final DeferredHolder<Block, Block> ROYAL_BRICKS = BLOCKS.register("royal_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS)));
    public static final DeferredHolder<Block, Block> VERDANT_MUD = BLOCKS.register("verdant_mud",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD)));
    public static final DeferredHolder<Block, Block> FOOLS_EMERALD = BLOCKS.register("fools_emerald",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.LAPIS_BLOCK)));
    public static final DeferredHolder<Block, Block> SKIN_CORAL_BLOCK = BLOCKS.register("skin_coral_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BRAIN_CORAL_BLOCK)));
    public static final DeferredHolder<Block, Block> FORBIDDEN_CANDY_BLOCK = BLOCKS.register("forbidden_candy_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_GOLD_BLOCK)));
    public static final DeferredHolder<Block, Block> PASTEL_QUARTZ_BRICKS = BLOCKS.register("pastel_quartz_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BRICKS)));
    public static final DeferredHolder<Block, Block> BURGUNDY_TILES = BLOCKS.register("burgundy_tiles",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES)));
    public static final DeferredHolder<Block, Block> CHISELED_PLUMSTONE = BLOCKS.register("chiseled_plumstone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CHISELED_STONE_BRICKS)));
    public static final DeferredHolder<Block, Block> GHOSTLY_NETHERRACK = BLOCKS.register("ghostly_netherrack",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERRACK)));
    public static final DeferredHolder<Block, Block> MUSTARD_DIRT = BLOCKS.register("mustard_dirt",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));

    public static final DeferredHolder<Block, Block> INTESTINES = BLOCKS.register("intestines",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD)));
    public static final DeferredHolder<Block, Block> TRUCHET = BLOCKS.register("truchet",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE)));
    public static final DeferredHolder<Block, Block> GILDED_TRUCHET = BLOCKS.register("gilded_truchet",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GILDED_BLACKSTONE)));
    public static final DeferredHolder<Block, Block> CANDYCANE = BLOCKS.register("candycane",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));
    public static final DeferredHolder<Block, Block> ROTTEN_FLESH_BLOCK = BLOCKS.register("rotten_flesh_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD)));

    private static Boolean never(BlockState p_50779_, BlockGetter p_50780_, BlockPos p_50781_, EntityType<?> p_50782_) {
        return false;
    }

    private static boolean never(BlockState p_50806_, BlockGetter p_50807_, BlockPos p_50808_) {
        return false;
    }
}
