package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class UniformFloat extends FloatProvider {
   public static final MapCodec<UniformFloat> CODEC = RecordCodecBuilder.<UniformFloat>mapCodec(
         arg0_mecce5b2314269eb8 -> arg0_mecce5b2314269eb8.group(
               Codec.FLOAT.fieldOf("min_inclusive").forGetter(arg0_m364569a4f85f248c -> arg0_m364569a4f85f248c.minInclusive),
               Codec.FLOAT.fieldOf("max_exclusive").forGetter(arg0_m7d42fc8d33aa72be -> arg0_m7d42fc8d33aa72be.maxExclusive)
            )
            .apply(arg0_mecce5b2314269eb8, UniformFloat::new)
      )
      .validate(
         arg0_m9bf1831aa84e6e85 -> arg0_m9bf1831aa84e6e85.maxExclusive <= arg0_m9bf1831aa84e6e85.minInclusive
            ? DataResult.error(
               () -> "Max must be larger than min, min_inclusive: "
                  + arg0_m9bf1831aa84e6e85.minInclusive
                  + ", max_exclusive: "
                  + arg0_m9bf1831aa84e6e85.maxExclusive
            )
            : DataResult.success(arg0_m9bf1831aa84e6e85)
      );
   private final float minInclusive;
   private final float maxExclusive;

   public static UniformFloat of(float arg0_mea79f36d2d6e7147, float arg1_mea79f36d2d6e7147) {
      if (arg1_mea79f36d2d6e7147 <= arg0_mea79f36d2d6e7147) {
         throw new IllegalArgumentException("Max must exceed min");
      } else {
         return new UniformFloat(arg0_mea79f36d2d6e7147, arg1_mea79f36d2d6e7147);
      }
   }

   private UniformFloat(float arg0_mf96b26b430e2a821, float arg1_mf96b26b430e2a821) {
      this.minInclusive = arg0_mf96b26b430e2a821;
      this.maxExclusive = arg1_mf96b26b430e2a821;
   }

   @Override
   public float sample(RandomSource arg0_m504cbb999a54e5b5) {
      return Mth.randomBetween(arg0_m504cbb999a54e5b5, this.minInclusive, this.maxExclusive);
   }

   @Override
   public float getMinValue() {
      return this.minInclusive;
   }

   @Override
   public FloatProviderType<?> getType() {
      return FloatProviderType.UNIFORM;
   }

   @Override
   public float getMaxValue() {
      return this.maxExclusive;
   }

   @Override
   public String toString() {
      return "[" + this.minInclusive + "-" + this.maxExclusive + "]";
   }
}
