package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;

public class BiasedToBottomInt extends IntProvider {
   public static final MapCodec<BiasedToBottomInt> CODEC = RecordCodecBuilder.<BiasedToBottomInt>mapCodec(
         arg0_m54515ab587c1e5f3 -> arg0_m54515ab587c1e5f3.group(
               Codec.INT.fieldOf("min_inclusive").forGetter(arg0_m9ce759451fd8f0a4 -> arg0_m9ce759451fd8f0a4.minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(arg0_m00e6cdc4e84775fc -> arg0_m00e6cdc4e84775fc.maxInclusive)
            )
            .apply(arg0_m54515ab587c1e5f3, BiasedToBottomInt::new)
      )
      .validate(
         arg0_m7b11353b64efe9a5 -> arg0_m7b11353b64efe9a5.maxInclusive < arg0_m7b11353b64efe9a5.minInclusive
            ? DataResult.error(
               () -> "Max must be at least min, min_inclusive: "
                  + arg0_m7b11353b64efe9a5.minInclusive
                  + ", max_inclusive: "
                  + arg0_m7b11353b64efe9a5.maxInclusive
            )
            : DataResult.success(arg0_m7b11353b64efe9a5)
      );
   private final int minInclusive;
   private final int maxInclusive;

   public static BiasedToBottomInt of(int arg0_md5b89ab4d5852c03, int arg1_md5b89ab4d5852c03) {
      return new BiasedToBottomInt(arg0_md5b89ab4d5852c03, arg1_md5b89ab4d5852c03);
   }

   @Override
   public String toString() {
      return "[" + this.minInclusive + "-" + this.maxInclusive + "]";
   }

   @Override
   public IntProviderType<?> getType() {
      return IntProviderType.BIASED_TO_BOTTOM;
   }

   @Override
   public int sample(RandomSource arg0_me02ddb7da6d94091) {
      return this.minInclusive + arg0_me02ddb7da6d94091.nextInt(arg0_me02ddb7da6d94091.nextInt(this.maxInclusive - this.minInclusive + 1) + 1);
   }

   @Override
   public int getMaxValue() {
      return this.maxInclusive;
   }

   @Override
   public int getMinValue() {
      return this.minInclusive;
   }

   private BiasedToBottomInt(int arg0_m7c560796c1dc2a88, int arg1_m7c560796c1dc2a88) {
      this.minInclusive = arg0_m7c560796c1dc2a88;
      this.maxInclusive = arg1_m7c560796c1dc2a88;
   }
}
