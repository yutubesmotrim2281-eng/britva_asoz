package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;

public class TwoLayersFeatureSize extends FeatureSize {
   public static final MapCodec<TwoLayersFeatureSize> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m44c1c1c01445ab56 -> arg0_m44c1c1c01445ab56.group(
            Codec.intRange(0, 81).fieldOf("limit").orElse(1).forGetter(arg0_m6a8ca83a1f3a2f42 -> arg0_m6a8ca83a1f3a2f42.limit),
            Codec.intRange(0, 16).fieldOf("lower_size").orElse(0).forGetter(arg0_me714d784f254aedc -> arg0_me714d784f254aedc.lowerSize),
            Codec.intRange(0, 16).fieldOf("upper_size").orElse(1).forGetter(arg0_m10964764218af563 -> arg0_m10964764218af563.upperSize),
            minClippedHeightCodec()
         )
         .apply(arg0_m44c1c1c01445ab56, TwoLayersFeatureSize::new)
   );
   private final int limit;
   private final int lowerSize;
   private final int upperSize;

   public TwoLayersFeatureSize(int arg0_m7966dfffef8aded1, int arg1_m7966dfffef8aded1, int arg2_m7966dfffef8aded1, OptionalInt arg3_m7966dfffef8aded1) {
      super(arg3_m7966dfffef8aded1);
      this.limit = arg0_m7966dfffef8aded1;
      this.lowerSize = arg1_m7966dfffef8aded1;
      this.upperSize = arg2_m7966dfffef8aded1;
   }

   public TwoLayersFeatureSize(int arg0_m1b1fe021fdfbc127, int arg1_m1b1fe021fdfbc127, int arg2_m1b1fe021fdfbc127) {
      this(arg0_m1b1fe021fdfbc127, arg1_m1b1fe021fdfbc127, arg2_m1b1fe021fdfbc127, OptionalInt.empty());
   }

   @Override
   protected FeatureSizeType<?> type() {
      return FeatureSizeType.TWO_LAYERS_FEATURE_SIZE;
   }

   @Override
   public int getSizeAtHeight(int arg0_m8074670685e15fa6, int arg1_m8074670685e15fa6) {
      return arg1_m8074670685e15fa6 < this.limit ? this.lowerSize : this.upperSize;
   }
}
