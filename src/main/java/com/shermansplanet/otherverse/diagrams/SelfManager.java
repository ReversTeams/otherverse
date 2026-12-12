package com.shermansplanet.otherverse.diagrams;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.tick.ServerTickEvent;


import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.Otherverse;

import java.util.UUID;

import com.shermansplanet.otherverse.OtherverseConfig;
import com.shermansplanet.otherverse.familiar.FamiliarManager;
import com.shermansplanet.otherverse.registries.OtherverseItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@EventBusSubscriber(modid = Otherverse.MODID, bus = EventBusSubscriber.Bus.GAME)
public class SelfManager {

    private static final ResourceLocation selfModifierId = ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "spent_self");

    private static boolean wasDay = true;

    private static final Logger LOGGER = LogUtils.getLogger();

    public static boolean changeSelf(LivingEntity le, int selfDelta) {
        LOGGER.debug("Changing Self by " + selfDelta);
        AttributeInstance healthAttribute = le.getAttribute(Attributes.MAX_HEALTH);
        AttributeModifier prevMod = healthAttribute.getModifier(selfModifierId);
        double prevCoeff = prevMod == null ? 1 : (prevMod.amount() + 1);
        if (prevCoeff == 1 && selfDelta > 0) {
            return false;
        }
        var selfTotal = OtherverseConfig.TOTAL_SELF.get();
        double newCoeff = (Math.round(prevCoeff * selfTotal) + selfDelta) / (float) selfTotal;

        if (newCoeff <= 0) {
            return false;
        }
        healthAttribute.removeModifier(selfModifierId);
        if (newCoeff >= 0.99) {
            return true;
        }
        healthAttribute.addPermanentModifier(
                new AttributeModifier(selfModifierId, newCoeff - 1, Operation.ADD_MULTIPLIED_TOTAL));

        if (selfDelta < 0) {
            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, selfDelta * -240, 0, false, false, true));
        }

        le.setHealth(Math.min(le.getHealth(), le.getMaxHealth()));
        return true;
    }

    @SubscribeEvent
    public static void playerDeath(PlayerEvent.Clone event) {
        AttributeInstance oldHealthAttribute = event.getOriginal().getAttribute(Attributes.MAX_HEALTH);
        AttributeModifier prevMod = oldHealthAttribute.getModifier(selfModifierId);
        if (prevMod == null) return;
        var player = event.getEntity();
        player.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(prevMod);
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
    }

    @SubscribeEvent
    public static void onAdvancement(AdvancementEarnEvent event) {
        Player player = event.getEntity();
        var display = event.getAdvancement().value().display().orElse(null);
        if (player.level().isClientSide() || display == null || display.isHidden()) {
            return;
        }
        if (changeSelf(player, OtherverseConfig.ADVANCEMENT_SELF.get())) {
            player.displayClientMessage(Component.translatable("otherverse.self.restored_advancement"), true);
        }
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        

        boolean isNowDay = Otherverse.isDay(event.getServer().overworld());
        if (isNowDay == wasDay) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            FamiliarManager.updateAbilities(player);
            if (isNowDay && changeSelf(player, 3)) {
                player.displayClientMessage(Component.translatable("otherverse.self.restored_dawn"), true);
            }
        }
        wasDay = isNowDay;
    }

    public static void SelfDrainAttack(Mob attacker, LivingEntity target) {
        var prevHp = target.getHealth();
        attacker.doHurtTarget(target);
        var selfDamage = target.getHealth() - prevHp;
        selfDamage *= getSelfCoeff(target);
        SelfManager.changeSelf(target, Math.round(selfDamage / 2f));
    }

    public static float getSelfCoeff(LivingEntity target) {
        var coeff = 1f;
        for (var armor : target.getArmorSlots()) {
            if (armor.getItem() instanceof ArmorItem a && a.getMaterial().value() == OtherverseItems.RUINS_MATERIAL.get())
                coeff -= 0.25f;
        }
        return coeff;
    }
}
