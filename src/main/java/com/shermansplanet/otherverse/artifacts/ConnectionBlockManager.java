package com.shermansplanet.otherverse.artifacts;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import com.shermansplanet.otherverse.ItemData;


import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.Otherverse;
import com.shermansplanet.otherverse.diagrams.ChalkCircle;
import com.shermansplanet.otherverse.diagrams.Diagram;
import com.shermansplanet.otherverse.potions.OtherversePotions;
import com.shermansplanet.otherverse.registries.OtherverseItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import java.util.HashSet;

@EventBusSubscriber(modid = Otherverse.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ConnectionBlockManager {
    public static boolean tryMakeBlocker(ServerLevel level, ChalkCircle circle, Diagram diagram) {
        if (!circle.getItem().is(Items.PAPER)) return false;
        var targetPos = circle.getPos();
        var hasCarrot = false;
        var hasEye = false;
        for (var influence : diagram.influences.entrySet()) {
            if (!targetPos.equals(influence.getValue())) continue;
            if (!(level.getBlockEntity(influence.getKey()) instanceof ChalkCircle cc)) continue;
            var item = cc.getItem();
            if (item.is(Items.GOLDEN_CARROT)) hasCarrot = true;
            else if (item.is(Items.FERMENTED_SPIDER_EYE)) hasEye = true;
        }
        if (!hasCarrot || !hasEye) return false;
        var powerSpent = diagram.getPowerSpent(level, targetPos, -1, new HashSet<>());
        if (powerSpent == 0) return false;
        circle.item = new ItemStack(OtherverseItems.CONNECTION_BLOCKER.get(), 1);
        var total = powerSpent;
        ItemData.getOrCreateTag(circle.item).putInt("connection_blocker_total", total);
        ItemData.getOrCreateTag(circle.item).putInt("connection_blocker_remaining", total);
        return true;
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LivingEntity)) return;
        var level = ((LivingEntity) event.getEntity()).level();
        if (level.isClientSide()) return;
        if (level.getGameTime() % 20 != 0) return;
        var blockedSeconds = ((LivingEntity) event.getEntity()).getPersistentData().getInt("connection_blocked_seconds");
        var isHoldingBlocker = ((LivingEntity) event.getEntity()).isHolding(OtherverseItems.CONNECTION_BLOCKER.get());
        if (isHoldingBlocker) {
            blockedSeconds++;
        }
        if (blockedSeconds == 0) return;
        if (!isHoldingBlocker) {
            ((LivingEntity) event.getEntity()).addEffect(new MobEffectInstance(OtherversePotions.REBOUND_EFFECT,
                    blockedSeconds * 20, 0, false, false, true));
            blockedSeconds = 0;
        }
        ((LivingEntity) event.getEntity()).getPersistentData().putInt("connection_blocked_seconds", blockedSeconds);
    }

    @SubscribeEvent
    public static void onRemove(MobEffectEvent.Remove event) {
        if (event.getEffect() == OtherversePotions.REBOUND_EFFECT) {
            event.setCanceled(true);
        }
    }

    public static boolean isBlocked(LivingEntity beholder, LivingEntity target) {
        if (target == null) return false;
        if (target.hasEffect(OtherversePotions.REBOUND_EFFECT)) return false;
        var blocker = target.getMainHandItem();
        var hand = InteractionHand.MAIN_HAND;
        if (!blocker.is(OtherverseItems.CONNECTION_BLOCKER.get())) {
            blocker = target.getOffhandItem();
            hand = InteractionHand.OFF_HAND;
        }
        if (!blocker.is(OtherverseItems.CONNECTION_BLOCKER.get())) return false;
        if (!ItemData.hasTag(blocker) || !ItemData.getTag(blocker).contains("connection_blocker_total")) return false;
        var time = target.level().getGameTime();
        var shouldDrain = !ItemData.getTag(blocker).contains("last_blocked_time") || (time - ItemData.getTag(blocker).getLong("last_blocked_time") >= 20);
        if (!shouldDrain) return true;
        ItemData.getTag(blocker).putLong("last_blocked_time", time);
        var remaining = ItemData.getTag(blocker).getInt("connection_blocker_remaining") - 1;
        if (remaining == 0) {
            target.setItemInHand(hand, ItemStack.EMPTY);
        } else {
            ItemData.getTag(blocker).putInt("connection_blocker_remaining", remaining);
        }
        return true;
    }
}
