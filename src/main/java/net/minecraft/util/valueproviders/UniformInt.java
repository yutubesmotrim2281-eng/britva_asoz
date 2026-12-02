package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class UniformInt extends IntProvider {
   public static final MapCodec<UniformInt> CODEC = RecordCodecBuilder.<UniformInt>mapCodec(
         arg0_m9f590890f310eb21 -> arg0_m9f590890f310eb21.group(
               Codec.INT.fieldOf("min_inclusive").forGetter(arg0_md61a9d12fb0bbb51 -> arg0_md61a9d12fb0bbb51.minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(arg0_me79804943320b49c -> arg0_me79804943320b49c.maxInclusive)
            )
            .apply(arg0_m9f590890f310eb21, UniformInt::new)
      )
      .validate(
         arg0_mafc04b01696e681c -> arg0_mafc04b01696e681c.maxInclusive < arg0_mafc04b01696e681c.minInclusive
            ? DataResult.error(
               () -> "Max must be at least min, min_inclusive: "
                  + arg0_mafc04b01696e681c.minInclusive
                  + ", max_inclusive: "
                  + arg0_mafc04b01696e681c.maxInclusive
            )
            : DataResult.success(arg0_mafc04b01696e681c)
      );
   private final int minInclusive;
   private final int maxInclusive;

   public static UniformInt of(int arg0_m3dd293d811789985, int arg1_m3dd293d811789985) {
      return new UniformInt(arg0_m3dd293d811789985, arg1_m3dd293d811789985);
   }

   @Override
   public int getMinValue() {
      return this.minInclusive;
   }

   @Override
   public IntProviderType<?> getType() {
      return IntProviderType.UNIFORM;
   }

   @Override
   public String toString() {
      return "[" + this.minInclusive + "-" + this.maxInclusive + "]";
   }

   @Override
   public int sample(RandomSource arg0_m0ae7e79d164382f8) {
      return Mth.randomBetweenInclusive(arg0_m0ae7e79d164382f8, this.minInclusive, this.maxInclusive);
   }

   private UniformInt(int arg0_mc8df08f4a2b42a62, int arg1_mc8df08f4a2b42a62) {
      this.minInclusive = arg0_mc8df08f4a2b42a62;
      this.maxInclusive = arg1_mc8df08f4a2b42a62;
   }

   @Override
   public int getMaxValue() {
      return this.maxInclusive;
   }
}
