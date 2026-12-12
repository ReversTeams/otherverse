package com.shermansplanet.otherverse.net;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Consumer;

/** Replacement for Forge's PacketDistributor.PacketTarget. */
public record Target(Consumer<CustomPacketPayload> sender) {
    public static Target all() {
        return new Target(PacketDistributor::sendToAllPlayers);
    }

    public static Target player(ServerPlayer player) {
        return new Target(p -> PacketDistributor.sendToPlayer(player, p));
    }

    public static Target trackingEntity(Entity entity) {
        return new Target(p -> PacketDistributor.sendToPlayersTrackingEntity(entity, p));
    }

    public static Target trackingEntityAndSelf(Entity entity) {
        return new Target(p -> PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, p));
    }
}
