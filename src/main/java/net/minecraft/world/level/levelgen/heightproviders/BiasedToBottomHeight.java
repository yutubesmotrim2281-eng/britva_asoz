package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import org.slf4j.Logger;

public class BiasedToBottomHeight extends HeightProvider {
   public static final MapCodec<BiasedToBottomHeight> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m79b980ef6672adeb -> arg0_m79b980ef6672adeb.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(arg0_m55e6907929927cea -> arg0_m55e6907929927cea.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(arg0_m2363fb1310e821e6 -> arg0_m2363fb1310e821e6.maxInclusive),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter(arg0_mcb0a8e8c2ccc3da1 -> arg0_mcb0a8e8c2ccc3da1.inner)
         )
         .apply(arg0_m79b980ef6672adeb, BiasedToBottomHeight::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VerticalAnchor minInclusive;
   private final VerticalAnchor maxInclusive;
   private final int inner;

   public static BiasedToBottomHeight of(VerticalAnchor arg0_mf4f109ff0d95fd1b, VerticalAnchor arg1_mf4f109ff0d95fd1b, int arg2_mf4f109ff0d95fd1b) {
      return new BiasedToBottomHeight(arg0_mf4f109ff0d95fd1b, arg1_mf4f109ff0d95fd1b, arg2_mf4f109ff0d95fd1b);
   }

   @Override
   public int sample(RandomSource arg0_me3cab1ed21e92248, WorldGenerationContext arg1_me3cab1ed21e92248) {
      int local3_1_me3cab1ed21e92248 = this.minInclusive.resolveY(arg1_me3cab1ed21e92248);
      int local4_2_me3cab1ed21e92248 = this.maxInclusive.resolveY(arg1_me3cab1ed21e92248);
      if (local4_2_me3cab1ed21e92248 - local3_1_me3cab1ed21e92248 - this.inner + 1 <= 0) {
         LOGGER.warn("Empty height range: {}", this);
         return local3_1_me3cab1ed21e92248;
      } else {
         int local5_4_me3cab1ed21e92248 = arg0_me3cab1ed21e92248.nextInt(local4_2_me3cab1ed21e92248 - local3_1_me3cab1ed21e92248 - this.inner + 1);
         return arg0_me3cab1ed21e92248.nextInt(local5_4_me3cab1ed21e92248 + this.inner) + local3_1_me3cab1ed21e92248;
      }
   }

   private BiasedToBottomHeight(VerticalAnchor arg0_mada91852da479587, VerticalAnchor arg1_mada91852da479587, int arg2_mada91852da479587) {
      this.minInclusive = arg0_mada91852da479587;
      this.maxInclusive = arg1_mada91852da479587;
      this.inner = arg2_mada91852da479587;
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.BIASED_TO_BOTTOM;
   }

   @Override
   public String toString() {
      return "biased[" + this.minInclusive + "-" + this.maxInclusive + " inner: " + this.inner + "]";
   }
}
