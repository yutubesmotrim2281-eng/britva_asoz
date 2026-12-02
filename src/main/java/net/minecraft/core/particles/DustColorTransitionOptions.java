package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

public class DustColorTransitionOptions extends ScalableParticleOptionsBase {
   public static final int SCULK_PARTICLE_COLOR = 3790560;
   public static final DustColorTransitionOptions SCULK_TO_REDSTONE = new DustColorTransitionOptions(3790560, 16711680, 1.0F);
   public static final MapCodec<DustColorTransitionOptions> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m230607b1ef9c8c35 -> arg0_m230607b1ef9c8c35.group(
            ExtraCodecs.RGB_COLOR_CODEC.fieldOf("from_color").forGetter(arg0_mb8dad96dba68e45c -> arg0_mb8dad96dba68e45c.fromColor),
            ExtraCodecs.RGB_COLOR_CODEC.fieldOf("to_color").forGetter(arg0_ma702e6bbeb631bde -> arg0_ma702e6bbeb631bde.toColor),
            SCALE.fieldOf("scale").forGetter(ScalableParticleOptionsBase::getScale)
         )
         .apply(arg0_m230607b1ef9c8c35, DustColorTransitionOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, DustColorTransitionOptions> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT,
      arg0_m4aaf882c5f5105ef -> arg0_m4aaf882c5f5105ef.fromColor,
      ByteBufCodecs.INT,
      arg0_m26fb8525b859af29 -> arg0_m26fb8525b859af29.toColor,
      ByteBufCodecs.FLOAT,
      ScalableParticleOptionsBase::getScale,
      DustColorTransitionOptions::new
   );
   private final int fromColor;
   private final int toColor;

   public DustColorTransitionOptions(int arg0_m4cdb51d06040b7a4, int arg1_m4cdb51d06040b7a4, float arg2_m4cdb51d06040b7a4) {
      super(arg2_m4cdb51d06040b7a4);
      this.fromColor = arg0_m4cdb51d06040b7a4;
      this.toColor = arg1_m4cdb51d06040b7a4;
   }

   @Override
   public ParticleType<DustColorTransitionOptions> getType() {
      return ParticleTypes.DUST_COLOR_TRANSITION;
   }

   public Vector3f getFromColor() {
      return ARGB.vector3fFromRGB24(this.fromColor);
   }

   public Vector3f getToColor() {
      return ARGB.vector3fFromRGB24(this.toColor);
   }
}
