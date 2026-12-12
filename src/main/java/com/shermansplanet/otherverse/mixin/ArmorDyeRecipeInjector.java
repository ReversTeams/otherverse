package com.shermansplanet.otherverse.mixin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingInput;
import com.shermansplanet.otherverse.ItemData;

import com.shermansplanet.otherverse.registries.OtherverseItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ArmorDyeRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorDyeRecipe.class)
public class ArmorDyeRecipeInjector {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
    public void onAssemble(CraftingInput container, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> ci) {
        var stack = ci.getReturnValue();
        if (stack.is(OtherverseItems.CHARCOAL_STICK.get())) {
            stack.remove(DataComponents.DYED_COLOR);
            ItemData.setTag(stack, null);
            ci.setReturnValue(stack);
        }

        if (!stack.is(OtherverseItems.CHALK.get())) return;

        for (int i = 0; i < container.size(); ++i) {
            ItemStack itemstack = container.getItem(i);
            if (!(itemstack.getItem() instanceof DyeItem dyeItem)) continue;
            var tag = new CompoundTag();
            tag.putInt("dye_color", dyeItem.getDyeColor().ordinal());
            stack.remove(DataComponents.DYED_COLOR);
            ItemData.setTag(stack, tag);
            ci.setReturnValue(stack);
            return;
        }
    }
}
