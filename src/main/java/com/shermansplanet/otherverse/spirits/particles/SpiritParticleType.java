package com.shermansplanet.otherverse.spirits.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleType;

public class SpiritParticleType extends ParticleType<ItemParticleOption> {

  public SpiritParticleType() {
    super(false);
  }

  @Override
  public MapCodec<ItemParticleOption> codec() {
    return ItemParticleOption.codec(this);
  }

  @Override
  public StreamCodec<? super RegistryFriendlyByteBuf, ItemParticleOption> streamCodec() {
    return ItemParticleOption.streamCodec(this);
  }
}
