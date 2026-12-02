package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ClampedInt extends IntProvider {
   public static final MapCodec<ClampedInt> CODEC = RecordCodecBuilder.<ClampedInt>mapCodec(
         arg0_mdebe7fc00d23bcd6 -> arg0_mdebe7fc00d23bcd6.group(
               IntProvider.CODEC.fieldOf("source").forGetter(arg0_m14c49b12b68840df -> arg0_m14c49b12b68840df.source),
               Codec.INT.fieldOf("min_inclusive").forGetter(arg0_m7f09b3ddd1d6c190 -> arg0_m7f09b3ddd1d6c190.minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(arg0_ma3e650da93ca1b90 -> arg0_ma3e650da93ca1b90.maxInclusive)
            )
            .apply(arg0_mdebe7fc00d23bcd6, ClampedInt::new)
      )
      .validate(
         arg0_m58f06fef36651b7d -> arg0_m58f06fef36651b7d.maxInclusive < arg0_m58f06fef36651b7d.minInclusive
            ? DataResult.error(
               () -> "Max must be at least min, min_inclusive: "
                  + arg0_m58f06fef36651b7d.minInclusive
                  + ", max_inclusive: "
                  + arg0_m58f06fef36651b7d.maxInclusive
            )
            : DataResult.success(arg0_m58f06fef36651b7d)
      );
   private final IntProvider source;
   private final int minInclusive;
   private final int maxInclusive;

   public ClampedInt(IntProvider arg0_m15118cee1c318ff1, int arg1_m15118cee1c318ff1, int arg2_m15118cee1c318ff1) {
      this.source = arg0_m15118cee1c318ff1;
      this.minInclusive = arg1_m15118cee1c318ff1;
      this.maxInclusive = arg2_m15118cee1c318ff1;
   }

   @Override
   public int getMaxValue() {
      return Math.min(this.maxInclusive, this.source.getMaxValue());
   }

   @Override
   public int getMinValue() {
      return Math.max(this.minInclusive, this.source.getMinValue());
   }

   public static ClampedInt of(IntProvider arg0_mc316854a22890d03, int arg1_mc316854a22890d03, int arg2_mc316854a22890d03) {
      return new ClampedInt(arg0_mc316854a22890d03, arg1_mc316854a22890d03, arg2_mc316854a22890d03);
   }

   @Override
   public int sample(RandomSource arg0_m35043b6ef5c55076) {
      return Mth.clamp(this.source.sample(arg0_m35043b6ef5c55076), this.minInclusive, this.maxInclusive);
   }

   @Override
   public IntProviderType<?> getType() {
      return IntProviderType.CLAMPED;
   }
}
