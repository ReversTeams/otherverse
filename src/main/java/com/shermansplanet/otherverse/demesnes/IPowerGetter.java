package com.shermansplanet.otherverse.demesnes;

import net.minecraft.world.effect.MobEffect;

public interface IPowerGetter {
    public net.minecraft.core.Holder<MobEffect> getPrimaryPower();
    public net.minecraft.core.Holder<MobEffect> getSecondaryPower();
}
