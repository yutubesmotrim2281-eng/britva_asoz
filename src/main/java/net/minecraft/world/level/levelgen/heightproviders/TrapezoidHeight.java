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

public class TrapezoidHeight extends HeightProvider {
   public static final MapCodec<TrapezoidHeight> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m37993b76c249fc7e -> arg0_m37993b76c249fc7e.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(arg0_mb24807d2901e72f2 -> arg0_mb24807d2901e72f2.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(arg0_mdc5c00636deb41dc -> arg0_mdc5c00636deb41dc.maxInclusive),
            Codec.INT.optionalFieldOf("plateau", 0).forGetter(arg0_m4188dec9c5263509 -> arg0_m4188dec9c5263509.plateau)
         )
         .apply(arg0_m37993b76c249fc7e, TrapezoidHeight::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VerticalAnchor minInclusive;
   private final VerticalAnchor maxInclusive;
   private final int plateau;

   public static TrapezoidHeight of(VerticalAnchor arg0_m18073dad23a6300d, VerticalAnchor arg1_m18073dad23a6300d, int arg2_m18073dad23a6300d) {
      return new TrapezoidHeight(arg0_m18073dad23a6300d, arg1_m18073dad23a6300d, arg2_m18073dad23a6300d);
   }

   @Override
   public String toString() {
      return this.plateau == 0
         ? "triangle (" + this.minInclusive + "-" + this.maxInclusive + ")"
         : "trapezoid(" + this.plateau + ") in [" + this.minInclusive + "-" + this.maxInclusive + "]";
   }

   public static TrapezoidHeight of(VerticalAnchor arg0_m29f116b6f31f36f4, VerticalAnchor arg1_m29f116b6f31f36f4) {
      return of(arg0_m29f116b6f31f36f4, arg1_m29f116b6f31f36f4, 0);
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.TRAPEZOID;
   }

   private TrapezoidHeight(VerticalAnchor arg0_mc87ed2ef42bb0fb2, VerticalAnchor arg1_mc87ed2ef42bb0fb2, int arg2_mc87ed2ef42bb0fb2) {
      this.minInclusive = arg0_mc87ed2ef42bb0fb2;
      this.maxInclusive = arg1_mc87ed2ef42bb0fb2;
      this.plateau = arg2_mc87ed2ef42bb0fb2;
   }

   @Override
   public int sample(RandomSource arg0_mfdf01110139ce132, WorldGenerationContext arg1_mfdf01110139ce132) {
      int local3_1_mfdf01110139ce132 = this.minInclusive.resolveY(arg1_mfdf01110139ce132);
      int local4_2_mfdf01110139ce132 = this.maxInclusive.resolveY(arg1_mfdf01110139ce132);
      if (local3_1_mfdf01110139ce132 > local4_2_mfdf01110139ce132) {
         LOGGER.warn("Empty height range: {}", this);
         return local3_1_mfdf01110139ce132;
      }

      int local5_4_mfdf01110139ce132 = local4_2_mfdf01110139ce132 - local3_1_mfdf01110139ce132;
      if (this.plateau >= local5_4_mfdf01110139ce132) {
         return Mth.randomBetweenInclusive(arg0_mfdf01110139ce132, local3_1_mfdf01110139ce132, local4_2_mfdf01110139ce132);
      }

      int local6_6_mfdf01110139ce132 = (local5_4_mfdf01110139ce132 - this.plateau) / 2;
      int local7_7_mfdf01110139ce132 = local5_4_mfdf01110139ce132 - local6_6_mfdf01110139ce132;
      return local3_1_mfdf01110139ce132
         + Mth.randomBetweenInclusive(arg0_mfdf01110139ce132, 0, local7_7_mfdf01110139ce132)
         + Mth.randomBetweenInclusive(arg0_mfdf01110139ce132, 0, local6_6_mfdf01110139ce132);
   }
}
