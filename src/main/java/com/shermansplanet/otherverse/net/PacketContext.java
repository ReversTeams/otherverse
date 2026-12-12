package com.shermansplanet.otherverse.net;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

/** Thin stand-in for Forge's PacketContext so existing handlers keep their shape. */
public final class PacketContext {
    private final IPayloadContext ctx;

    public PacketContext(IPayloadContext ctx) {
        this.ctx = ctx;
    }

    /** The sending player when this packet arrived on the server, otherwise null (as in Forge). */
    @Nullable
    public ServerPlayer getSender() {
        return ctx.player() instanceof ServerPlayer sp ? sp : null;
    }

    public Player player() {
        return ctx.player();
    }

    public CompletableFuture<Void> enqueueWork(Runnable work) {
        return ctx.enqueueWork(work);
    }

    /** No-op: NeoForge marks payloads handled automatically. */
    public void setPacketHandled(boolean handled) {
    }

    public IPayloadContext raw() {
        return ctx;
    }
}
