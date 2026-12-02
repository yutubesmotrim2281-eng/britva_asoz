package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

public class DustParticleOptions extends ScalableParticleOptionsBase {
   public static final int REDSTONE_PARTICLE_COLOR = 16711680;
   public static final DustParticleOptions REDSTONE = new DustParticleOptions(16711680, 1.0F);
   public static final MapCodec<DustParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4947b3692de174b5 -> arg0_m4947b3692de174b5.group(
            ExtraCodecs.RGB_COLOR_CODEC.fieldOf("color").forGetter(arg0_m51d85f76707b5b39 -> arg0_m51d85f76707b5b39.color),
            SCALE.fieldOf("scale").forGetter(ScalableParticleOptionsBase::getScale)
         )
         .apply(arg0_m4947b3692de174b5, DustParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, DustParticleOptions> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT,
      arg0_m21f6d186a7f9d5c8 -> arg0_m21f6d186a7f9d5c8.color,
      ByteBufCodecs.FLOAT,
      ScalableParticleOptionsBase::getScale,
      DustParticleOptions::new
   );
   private final int color;

   public DustParticleOptions(int arg0_md677fef80d4327f2, float arg1_md677fef80d4327f2) {
      super(arg1_md677fef80d4327f2);
      this.color = arg0_md677fef80d4327f2;
   }

   @Override
   public ParticleType<DustParticleOptions> getType() {
      return ParticleTypes.DUST;
   }

   public Vector3f getColor() {
      return ARGB.vector3fFromRGB24(this.color);
   }
}
