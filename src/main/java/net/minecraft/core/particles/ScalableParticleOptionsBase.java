package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;

public abstract class ScalableParticleOptionsBase implements ParticleOptions {
   public static final float MIN_SCALE = 0.01F;
   public static final float MAX_SCALE = 4.0F;
   protected static final Codec<Float> SCALE = Codec.FLOAT
      .validate(
         arg0_m0d2b46cb8f4b96ca -> arg0_m0d2b46cb8f4b96ca >= 0.01F && arg0_m0d2b46cb8f4b96ca <= 4.0F
            ? DataResult.success(arg0_m0d2b46cb8f4b96ca)
            : DataResult.error(() -> "Value must be within range [0.01;4.0]: " + arg0_m0d2b46cb8f4b96ca)
      );
   private final float scale;

   public float getScale() {
      return this.scale;
   }

   public ScalableParticleOptionsBase(float arg0_m2120076f4136fc1d) {
      this.scale = Mth.clamp(arg0_m2120076f4136fc1d, 0.01F, 4.0F);
   }
}
