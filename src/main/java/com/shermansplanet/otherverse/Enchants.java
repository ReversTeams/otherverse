package com.shermansplanet.otherverse;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.CommonHooks;

import javax.annotation.Nullable;

/** Enchantments are a data-driven (dynamic) registry in 1.21, so lookups need registry access. */
public final class Enchants {
    private Enchants() {}

    /** Resolves an enchantment through the running server (or the client's connection). */
    @Nullable
    public static Holder<Enchantment> get(ResourceKey<Enchantment> key) {
        HolderLookup.RegistryLookup<Enchantment> lookup = CommonHooks.resolveLookup(Registries.ENCHANTMENT);
        return lookup == null ? null : lookup.get(key).orElse(null);
    }

    @Nullable
    public static Holder<Enchantment> get(HolderLookup.Provider registries, ResourceKey<Enchantment> key) {
        return registries.lookup(Registries.ENCHANTMENT).flatMap(l -> l.get(key)).orElse(null);
    }

    public static int level(ItemStack stack, ResourceKey<Enchantment> key) {
        Holder<Enchantment> holder = get(key);
        return holder == null ? 0 : stack.getEnchantmentLevel(holder);
    }
}
