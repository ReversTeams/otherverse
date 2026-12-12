package com.shermansplanet.otherverse.artifacts;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IItemExtension;

public class BrazierItem extends BlockItem implements IItemExtension {

    public BrazierItem(Block p_40565_, Properties p_40566_) {
        super(p_40565_, p_40566_);
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity)
    {
        return armorType == EquipmentSlot.HEAD;
    }
}
