package com.shermansplanet.otherverse.demesnes;
import com.shermansplanet.otherverse.ItemData;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class WritItem extends Item {
    public WritItem(Properties p_41383_) {
        super(p_41383_);
    }

    public Component getName(ItemStack item) {
        if(!ItemData.hasTag(item)) return Component.translatable("item.otherverse.writ");
        var perk = DemesnesManager.DemesnePerk.values()[ItemData.getTag(item).getInt("sanction")];
        return perk.getWritName();
    }
}
