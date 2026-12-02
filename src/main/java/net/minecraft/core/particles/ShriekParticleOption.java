package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ShriekParticleOption implements ParticleOptions {
   public static final MapCodec<ShriekParticleOption> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mebcf71ea7f353bf1 -> arg0_mebcf71ea7f353bf1.group(Codec.INT.fieldOf("delay").forGetter(arg0_m0b865a4ed2097e1d -> arg0_m0b865a4ed2097e1d.delay))
         .apply(arg0_mebcf71ea7f353bf1, ShriekParticleOption::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ShriekParticleOption> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, arg0_m9fa59fe982559f4e -> arg0_m9fa59fe982559f4e.delay, ShriekParticleOption::new
   );
   private final int delay;

   public int getDelay() {
      return this.delay;
   }

   public ShriekParticleOption(int arg0_m660962604c67e843) {
      this.delay = arg0_m660962604c67e843;
   }

   @Override
   public ParticleType<ShriekParticleOption> getType() {
      return ParticleTypes.SHRIEK;
   }
}
