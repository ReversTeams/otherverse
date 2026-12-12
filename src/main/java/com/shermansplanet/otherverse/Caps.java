package com.shermansplanet.otherverse;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Optional;

/** Capability helpers replacing Forge's LazyOptional-based lookups. */
public final class Caps {
    private Caps() {}

    /** Old: {@code Caps.itemHandler(be)} */
    public static Optional<IItemHandler> itemHandler(BlockEntity be) {
        if (be == null || be.getLevel() == null) return Optional.empty();
        return Optional.ofNullable(be.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, be.getBlockPos(), be.getBlockState(), be, null));
    }

    /** Mod bus: expose the block entities that implement IItemHandler themselves. */
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Otherverse.CHALK_CIRCLE.get(), (be, side) -> be);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Otherverse.DEMESNES_BEACON_ENTITY.get(), (be, side) -> be);
    }
}
