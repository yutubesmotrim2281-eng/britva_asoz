package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ClampedNormalFloat extends FloatProvider {
   public static final MapCodec<ClampedNormalFloat> CODEC = RecordCodecBuilder.<ClampedNormalFloat>mapCodec(
         arg0_m986a6e0112984c91 -> arg0_m986a6e0112984c91.group(
               Codec.FLOAT.fieldOf("mean").forGetter(arg0_m1997607e48f9e6d9 -> arg0_m1997607e48f9e6d9.mean),
               Codec.FLOAT.fieldOf("deviation").forGetter(arg0_m8309ef748c5202e5 -> arg0_m8309ef748c5202e5.deviation),
               Codec.FLOAT.fieldOf("min").forGetter(arg0_m041afa35df70d540 -> arg0_m041afa35df70d540.min),
               Codec.FLOAT.fieldOf("max").forGetter(arg0_m706f6160f57fb3f2 -> arg0_m706f6160f57fb3f2.max)
            )
            .apply(arg0_m986a6e0112984c91, ClampedNormalFloat::new)
      )
      .validate(
         arg0_m213cec4d44013b4f -> arg0_m213cec4d44013b4f.max < arg0_m213cec4d44013b4f.min
            ? DataResult.error(() -> "Max must be larger than min: [" + arg0_m213cec4d44013b4f.min + ", " + arg0_m213cec4d44013b4f.max + "]")
            : DataResult.success(arg0_m213cec4d44013b4f)
      );
   private final float mean;
   private final float deviation;
   private final float min;
   private final float max;

   @Override
   public float getMaxValue() {
      return this.max;
   }

   private ClampedNormalFloat(float arg0_m1b0644e8ad511aa0, float arg1_m1b0644e8ad511aa0, float arg2_m1b0644e8ad511aa0, float arg3_m1b0644e8ad511aa0) {
      this.mean = arg0_m1b0644e8ad511aa0;
      this.deviation = arg1_m1b0644e8ad511aa0;
      this.min = arg2_m1b0644e8ad511aa0;
      this.max = arg3_m1b0644e8ad511aa0;
   }

   @Override
   public FloatProviderType<?> getType() {
      return FloatProviderType.CLAMPED_NORMAL;
   }

   @Override
   public String toString() {
      return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.min + "-" + this.max + "]";
   }

   @Override
   public float sample(RandomSource arg0_mb905d5bff7959dc5) {
      return sample(arg0_mb905d5bff7959dc5, this.mean, this.deviation, this.min, this.max);
   }

   public static float sample(
      RandomSource arg0_md0b77dc14d0efc51,
      float arg1_md0b77dc14d0efc51,
      float arg2_md0b77dc14d0efc51,
      float arg3_md0b77dc14d0efc51,
      float arg4_md0b77dc14d0efc51
   ) {
      return Mth.clamp(Mth.normal(arg0_md0b77dc14d0efc51, arg1_md0b77dc14d0efc51, arg2_md0b77dc14d0efc51), arg3_md0b77dc14d0efc51, arg4_md0b77dc14d0efc51);
   }

   @Override
   public float getMinValue() {
      return this.min;
   }

   public static ClampedNormalFloat of(float arg0_m17335f91640d4b96, float arg1_m17335f91640d4b96, float arg2_m17335f91640d4b96, float arg3_m17335f91640d4b96) {
      return new ClampedNormalFloat(arg0_m17335f91640d4b96, arg1_m17335f91640d4b96, arg2_m17335f91640d4b96, arg3_m17335f91640d4b96);
   }
}
