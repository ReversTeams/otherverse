package com.shermansplanet.otherverse;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;

/** Helpers for the 1.21 split of Block#use into useItemOn/useWithoutItem. */
public final class BlockCompat {
    private BlockCompat() {}

    /** Maps a 1.20-style use() result onto useItemOn's result type (PASS falls through as before). */
    public static ItemInteractionResult toItemResult(InteractionResult result) {
        return switch (result) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case FAIL -> ItemInteractionResult.FAIL;
            default -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        };
    }
}
