package com.shermansplanet.otherverse.resources;
import com.shermansplanet.otherverse.ItemData;

import com.google.common.base.Suppliers;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shermansplanet.otherverse.registries.OtherverseItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ContractLootModifier extends LootModifier {

    public static final MapCodec<ContractLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(
            CompoundTag.CODEC.fieldOf("contract").forGetter(m -> m.contractTag)
    ).apply(inst, ContractLootModifier::new));

    private final CompoundTag contractTag;

    protected ContractLootModifier(LootItemCondition[] conditionsIn, CompoundTag contractTag) {
        super(conditionsIn);
        LogUtils.getLogger().debug("LOADING CONTRACT LOOT MODIFIER");
        this.contractTag = contractTag;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        var contract = new ItemStack(OtherverseItems.CONTRACT.get());
        ItemData.getOrCreateTag(contract).put("contract", contractTag);
        generatedLoot.add(contract);
        LogUtils.getLogger().debug("APPLYING CONTRACT LOOT MODIFIER");
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
