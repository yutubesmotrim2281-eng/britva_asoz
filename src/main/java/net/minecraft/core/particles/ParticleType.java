package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public abstract class ParticleType<T extends ParticleOptions> {
   private final boolean overrideLimiter;

   protected ParticleType(boolean arg0_m2d2f652e6616d962) {
      this.overrideLimiter = arg0_m2d2f652e6616d962;
   }

   public boolean getOverrideLimiter() {
      return this.overrideLimiter;
   }

   public abstract StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();

   public abstract MapCodec<T> codec();
}
