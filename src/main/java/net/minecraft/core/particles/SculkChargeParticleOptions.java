package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record SculkChargeParticleOptions(float roll) implements ParticleOptions {
   public static final MapCodec<SculkChargeParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8292bb48f34379db -> arg0_m8292bb48f34379db.group(Codec.FLOAT.fieldOf("roll").forGetter(arg0_m923b2418a696918a -> arg0_m923b2418a696918a.roll))
         .apply(arg0_m8292bb48f34379db, SculkChargeParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SculkChargeParticleOptions> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.FLOAT, arg0_m56e721ceef2180cf -> arg0_m56e721ceef2180cf.roll, SculkChargeParticleOptions::new
   );

   @Override
   public ParticleType<SculkChargeParticleOptions> getType() {
      return ParticleTypes.SCULK_CHARGE;
   }
}
