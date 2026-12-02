package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;

public class ThreeLayersFeatureSize extends FeatureSize {
   public static final MapCodec<ThreeLayersFeatureSize> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m3cd4325ec7235826 -> arg0_m3cd4325ec7235826.group(
            Codec.intRange(0, 80).fieldOf("limit").orElse(1).forGetter(arg0_m34206290c0b3fa85 -> arg0_m34206290c0b3fa85.limit),
            Codec.intRange(0, 80).fieldOf("upper_limit").orElse(1).forGetter(arg0_m48ab9a0c8d6ddbe5 -> arg0_m48ab9a0c8d6ddbe5.upperLimit),
            Codec.intRange(0, 16).fieldOf("lower_size").orElse(0).forGetter(arg0_mb48c484c6e3be6a6 -> arg0_mb48c484c6e3be6a6.lowerSize),
            Codec.intRange(0, 16).fieldOf("middle_size").orElse(1).forGetter(arg0_m8c18feb1462a3d05 -> arg0_m8c18feb1462a3d05.middleSize),
            Codec.intRange(0, 16).fieldOf("upper_size").orElse(1).forGetter(arg0_m5d31621279588a97 -> arg0_m5d31621279588a97.upperSize),
            minClippedHeightCodec()
         )
         .apply(arg0_m3cd4325ec7235826, ThreeLayersFeatureSize::new)
   );
   private final int limit;
   private final int upperLimit;
   private final int lowerSize;
   private final int middleSize;
   private final int upperSize;

   @Override
   protected FeatureSizeType<?> type() {
      return FeatureSizeType.THREE_LAYERS_FEATURE_SIZE;
   }

   public ThreeLayersFeatureSize(
      int arg0_m38fb935b33aba9aa,
      int arg1_m38fb935b33aba9aa,
      int arg2_m38fb935b33aba9aa,
      int arg3_m38fb935b33aba9aa,
      int arg4_m38fb935b33aba9aa,
      OptionalInt arg5_m38fb935b33aba9aa
   ) {
      super(arg5_m38fb935b33aba9aa);
      this.limit = arg0_m38fb935b33aba9aa;
      this.upperLimit = arg1_m38fb935b33aba9aa;
      this.lowerSize = arg2_m38fb935b33aba9aa;
      this.middleSize = arg3_m38fb935b33aba9aa;
      this.upperSize = arg4_m38fb935b33aba9aa;
   }

   @Override
   public int getSizeAtHeight(int arg0_mc043fb89adde35db, int arg1_mc043fb89adde35db) {
      if (arg1_mc043fb89adde35db < this.limit) {
         return this.lowerSize;
      } else {
         return arg1_mc043fb89adde35db >= arg0_mc043fb89adde35db - this.upperLimit ? this.upperSize : this.middleSize;
      }
   }
}
