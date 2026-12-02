package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import org.slf4j.Logger;

public class VeryBiasedToBottomHeight extends HeightProvider {
   public static final MapCodec<VeryBiasedToBottomHeight> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m845419bd6f5cd859 -> arg0_m845419bd6f5cd859.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(arg0_mf8c0fb69f1bd0bb4 -> arg0_mf8c0fb69f1bd0bb4.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(arg0_m3a2947cd8d74ee48 -> arg0_m3a2947cd8d74ee48.maxInclusive),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter(arg0_mc6ed1f6441a13b43 -> arg0_mc6ed1f6441a13b43.inner)
         )
         .apply(arg0_m845419bd6f5cd859, VeryBiasedToBottomHeight::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VerticalAnchor minInclusive;
   private final VerticalAnchor maxInclusive;
   private final int inner;

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.VERY_BIASED_TO_BOTTOM;
   }

   @Override
   public String toString() {
      return "biased[" + this.minInclusive + "-" + this.maxInclusive + " inner: " + this.inner + "]";
   }

   @Override
   public int sample(RandomSource arg0_m178ca2bdd00c778a, WorldGenerationContext arg1_m178ca2bdd00c778a) {
      int local3_1_m178ca2bdd00c778a = this.minInclusive.resolveY(arg1_m178ca2bdd00c778a);
      int local4_2_m178ca2bdd00c778a = this.maxInclusive.resolveY(arg1_m178ca2bdd00c778a);
      if (local4_2_m178ca2bdd00c778a - local3_1_m178ca2bdd00c778a - this.inner + 1 <= 0) {
         LOGGER.warn("Empty height range: {}", this);
         return local3_1_m178ca2bdd00c778a;
      } else {
         int local5_4_m178ca2bdd00c778a = Mth.nextInt(arg0_m178ca2bdd00c778a, local3_1_m178ca2bdd00c778a + this.inner, local4_2_m178ca2bdd00c778a);
         int local6_5_m178ca2bdd00c778a = Mth.nextInt(arg0_m178ca2bdd00c778a, local3_1_m178ca2bdd00c778a, local5_4_m178ca2bdd00c778a - 1);
         return Mth.nextInt(arg0_m178ca2bdd00c778a, local3_1_m178ca2bdd00c778a, local6_5_m178ca2bdd00c778a - 1 + this.inner);
      }
   }

   private VeryBiasedToBottomHeight(VerticalAnchor arg0_mcf48085712c1a9e5, VerticalAnchor arg1_mcf48085712c1a9e5, int arg2_mcf48085712c1a9e5) {
      this.minInclusive = arg0_mcf48085712c1a9e5;
      this.maxInclusive = arg1_mcf48085712c1a9e5;
      this.inner = arg2_mcf48085712c1a9e5;
   }

   public static VeryBiasedToBottomHeight of(VerticalAnchor arg0_m66fcfd60df015604, VerticalAnchor arg1_m66fcfd60df015604, int arg2_m66fcfd60df015604) {
      return new VeryBiasedToBottomHeight(arg0_m66fcfd60df015604, arg1_m66fcfd60df015604, arg2_m66fcfd60df015604);
   }
}
