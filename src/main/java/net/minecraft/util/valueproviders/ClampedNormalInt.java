package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ClampedNormalInt extends IntProvider {
   public static final MapCodec<ClampedNormalInt> CODEC = RecordCodecBuilder.<ClampedNormalInt>mapCodec(
         arg0_m4c30b391317ca0a8 -> arg0_m4c30b391317ca0a8.group(
               Codec.FLOAT.fieldOf("mean").forGetter(arg0_me78e10327f294cc4 -> arg0_me78e10327f294cc4.mean),
               Codec.FLOAT.fieldOf("deviation").forGetter(arg0_m97cc83dcd116279a -> arg0_m97cc83dcd116279a.deviation),
               Codec.INT.fieldOf("min_inclusive").forGetter(arg0_mf1bcf1698db178d2 -> arg0_mf1bcf1698db178d2.minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(arg0_mb3e9b87b8910fabf -> arg0_mb3e9b87b8910fabf.maxInclusive)
            )
            .apply(arg0_m4c30b391317ca0a8, ClampedNormalInt::new)
      )
      .validate(
         arg0_mb0cf42325eb11d28 -> arg0_mb0cf42325eb11d28.maxInclusive < arg0_mb0cf42325eb11d28.minInclusive
            ? DataResult.error(() -> "Max must be larger than min: [" + arg0_mb0cf42325eb11d28.minInclusive + ", " + arg0_mb0cf42325eb11d28.maxInclusive + "]")
            : DataResult.success(arg0_mb0cf42325eb11d28)
      );
   private final float mean;
   private final float deviation;
   private final int minInclusive;
   private final int maxInclusive;

   public static ClampedNormalInt of(float arg0_m7eabb0d9aecf7751, float arg1_m7eabb0d9aecf7751, int arg2_m7eabb0d9aecf7751, int arg3_m7eabb0d9aecf7751) {
      return new ClampedNormalInt(arg0_m7eabb0d9aecf7751, arg1_m7eabb0d9aecf7751, arg2_m7eabb0d9aecf7751, arg3_m7eabb0d9aecf7751);
   }

   @Override
   public IntProviderType<?> getType() {
      return IntProviderType.CLAMPED_NORMAL;
   }

   private ClampedNormalInt(float arg0_mf76727fcb7f40009, float arg1_mf76727fcb7f40009, int arg2_mf76727fcb7f40009, int arg3_mf76727fcb7f40009) {
      this.mean = arg0_mf76727fcb7f40009;
      this.deviation = arg1_mf76727fcb7f40009;
      this.minInclusive = arg2_mf76727fcb7f40009;
      this.maxInclusive = arg3_mf76727fcb7f40009;
   }

   @Override
   public String toString() {
      return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.minInclusive + "-" + this.maxInclusive + "]";
   }

   @Override
   public int getMaxValue() {
      return this.maxInclusive;
   }

   public static int sample(
      RandomSource arg0_mae8d975f1c0b7571,
      float arg1_mae8d975f1c0b7571,
      float arg2_mae8d975f1c0b7571,
      float arg3_mae8d975f1c0b7571,
      float arg4_mae8d975f1c0b7571
   ) {
      return (int)Mth.clamp(Mth.normal(arg0_mae8d975f1c0b7571, arg1_mae8d975f1c0b7571, arg2_mae8d975f1c0b7571), arg3_mae8d975f1c0b7571, arg4_mae8d975f1c0b7571);
   }

   @Override
   public int getMinValue() {
      return this.minInclusive;
   }

   @Override
   public int sample(RandomSource arg0_m1dab6d064c117afd) {
      return sample(arg0_m1dab6d064c117afd, this.mean, this.deviation, this.minInclusive, this.maxInclusive);
   }
}
