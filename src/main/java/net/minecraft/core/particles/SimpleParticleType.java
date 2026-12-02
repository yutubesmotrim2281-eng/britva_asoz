package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class SimpleParticleType extends ParticleType<SimpleParticleType> implements ParticleOptions {
   private final MapCodec<SimpleParticleType> codec = MapCodec.unit(this::getType);
   private final StreamCodec<RegistryFriendlyByteBuf, SimpleParticleType> streamCodec = StreamCodec.unit(this);

   @Override
   public StreamCodec<RegistryFriendlyByteBuf, SimpleParticleType> streamCodec() {
      return this.streamCodec;
   }

   public SimpleParticleType getType() {
      return this;
   }

   @Override
   public MapCodec<SimpleParticleType> codec() {
      return this.codec;
   }

   protected SimpleParticleType(boolean arg0_m36328bfa3597b0fc) {
      super(arg0_m36328bfa3597b0fc);
   }
}
