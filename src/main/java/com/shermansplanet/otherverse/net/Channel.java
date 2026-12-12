package com.shermansplanet.otherverse.net;

import com.shermansplanet.otherverse.Otherverse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Replacement for Forge's SimpleChannel. Each message class keeps its encode/decode methods and
 * gets wrapped in a {@link Packet} payload with its own type id.
 */
public final class Channel {
    /** Wraps one of the mod's message objects as a NeoForge payload. */
    public record Packet<M>(CustomPacketPayload.Type<Packet<M>> type, M msg) implements CustomPacketPayload {
    }

    private final Map<Class<?>, CustomPacketPayload.Type<?>> types = new HashMap<>();
    private PayloadRegistrar registrar;

    public void begin(PayloadRegistrar registrar) {
        this.registrar = registrar;
    }

    /** Registers a message usable in both directions (the handler checks the side as before). */
    public <M> void registerMessage(String name, Class<M> cls, BiConsumer<M, FriendlyByteBuf> encoder,
                                    Function<FriendlyByteBuf, M> decoder,
                                    BiConsumer<M, Supplier<PacketContext>> handler) {
        CustomPacketPayload.Type<Packet<M>> type = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, name));
        StreamCodec<RegistryFriendlyByteBuf, Packet<M>> codec = StreamCodec.of(
                (buf, p) -> encoder.accept(p.msg(), buf),
                buf -> new Packet<>(type, decoder.apply(buf)));
        registrar.playBidirectional(type, codec, (payload, ctx) -> {
            PacketContext pc = new PacketContext(ctx);
            handler.accept(payload.msg(), () -> pc);
        });
        types.put(cls, type);
    }

    @SuppressWarnings("unchecked")
    public <M> CustomPacketPayload wrap(M msg) {
        CustomPacketPayload.Type<Packet<M>> type = (CustomPacketPayload.Type<Packet<M>>) types.get(msg.getClass());
        if (type == null) throw new IllegalStateException("Unregistered message " + msg.getClass().getName());
        return new Packet<>(type, msg);
    }

    public void sendToServer(Object msg) {
        PacketDistributor.sendToServer(wrap(msg));
    }

    public void send(Target target, Object msg) {
        target.sender().accept(wrap(msg));
    }
}
