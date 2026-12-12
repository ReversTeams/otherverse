package com.shermansplanet.otherverse;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;

/**
 * Stand-in for the 1.20 ItemStack NBT methods, backed by the minecraft:custom_data component.
 * Keeps the mod's existing tag keys, and items from 1.20.1 worlds are migrated into custom_data
 * by the vanilla data fixer, so old items keep their data.
 * <p>
 * getTag/getOrCreateTag first give the stack its own private copy of the component, so writes
 * to the returned tag stick to that stack and never leak into stacks sharing the old instance.
 */
@SuppressWarnings("deprecation")
public final class ItemData {
    private ItemData() {}

    public static boolean hasTag(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        return d != null && !d.isEmpty();
    }

    /**
     * Equivalent of the old {@code stack.getTag()}: null when the stack has no custom data.
     * The returned tag belongs to this stack only, so writing to it behaves like 1.20.
     */
    @Nullable
    public static CompoundTag getTag(ItemStack stack) {
        return hasTag(stack) ? getOrCreateTag(stack) : null;
    }

    /** Fast read-only view for hot paths (rendering). Do not write to the result. */
    @Nullable
    public static CompoundTag peekTag(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        return d == null || d.isEmpty() ? null : d.getUnsafe();
    }

    /** Equivalent of the old {@code stack.getOrCreateTag()}: returns a tag that is safe to write to. */
    public static CompoundTag getOrCreateTag(ItemStack stack) {
        CompoundTag copy = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(copy));
        // CustomData.of copies again, so fetch the instance this stack now owns exclusively
        return stack.get(DataComponents.CUSTOM_DATA).getUnsafe();
    }

    public static void setTag(ItemStack stack, @Nullable CompoundTag tag) {
        if (tag == null || tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Nullable
    public static CompoundTag getTagElement(ItemStack stack, String key) {
        CompoundTag t = getTag(stack);
        return t != null && t.contains(key, 10) ? t.getCompound(key) : null;
    }

    public static CompoundTag getOrCreateTagElement(ItemStack stack, String key) {
        CompoundTag t = getOrCreateTag(stack);
        if (!t.contains(key, 10)) t.put(key, new CompoundTag());
        return t.getCompound(key);
    }

    public static void removeTagKey(ItemStack stack, String key) {
        CompoundTag t = peekTag(stack);
        if (t == null || !t.contains(key)) return;
        CompoundTag copy = t.copy();
        copy.remove(key);
        setTag(stack, copy);
    }

    /** 1.20's DyeColor#getTextureDiffuseColors (RGB as 0..1 floats); 1.21 returns packed ARGB. */
    public static float[] diffuseColors(net.minecraft.world.item.DyeColor color) {
        int c = color.getTextureDiffuseColor();
        return new float[]{((c >> 16) & 0xFF) / 255f, ((c >> 8) & 0xFF) / 255f, (c & 0xFF) / 255f};
    }

    /** Replacement for 1.20's BowlFoodItem check: food that leaves a bowl behind. */
    public static boolean isBowlFood(ItemStack stack) {
        var food = stack.get(DataComponents.FOOD);
        return food != null && food.usingConvertsTo().map(s -> s.is(net.minecraft.world.item.Items.BOWL)).orElse(false);
    }

    /** float[] RGB (0..1) -> opaque ARGB int, for APIs that took float[] colors in 1.20. */
    public static int argb(float[] rgb) {
        return 0xFF000000 | ((int) (rgb[0] * 255) << 16) | ((int) (rgb[1] * 255) << 8) | (int) (rgb[2] * 255);
    }
}
