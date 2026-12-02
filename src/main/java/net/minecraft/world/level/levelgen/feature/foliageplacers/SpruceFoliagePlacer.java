package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class SpruceFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<SpruceFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m2bbe92b420d28f23 -> foliagePlacerParts(arg0_m2bbe92b420d28f23)
         .and(IntProvider.codec(0, 24).fieldOf("trunk_height").forGetter(arg0_mbe4db3fa1b621e30 -> arg0_mbe4db3fa1b621e30.trunkHeight))
         .apply(arg0_m2bbe92b420d28f23, SpruceFoliagePlacer::new)
   );
   private final IntProvider trunkHeight;

   @Override
   public int foliageHeight(RandomSource arg0_ma8d2b765c3e03762, int arg1_ma8d2b765c3e03762, TreeConfiguration arg2_ma8d2b765c3e03762) {
      return Math.max(4, arg1_ma8d2b765c3e03762 - this.trunkHeight.sample(arg0_ma8d2b765c3e03762));
   }

   public SpruceFoliagePlacer(IntProvider arg0_m40a5887f5d0e2031, IntProvider arg1_m40a5887f5d0e2031, IntProvider arg2_m40a5887f5d0e2031) {
      super(arg0_m40a5887f5d0e2031, arg1_m40a5887f5d0e2031);
      this.trunkHeight = arg2_m40a5887f5d0e2031;
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.SPRUCE_FOLIAGE_PLACER;
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_mb5980637b1eedc73,
      FoliagePlacer.FoliageSetter arg1_mb5980637b1eedc73,
      RandomSource arg2_mb5980637b1eedc73,
      TreeConfiguration arg3_mb5980637b1eedc73,
      int arg4_mb5980637b1eedc73,
      FoliagePlacer.FoliageAttachment arg5_mb5980637b1eedc73,
      int arg6_mb5980637b1eedc73,
      int arg7_mb5980637b1eedc73,
      int arg8_mb5980637b1eedc73
   ) {
      BlockPos local10_1_mb5980637b1eedc73 = arg5_mb5980637b1eedc73.pos();
      int local11_2_mb5980637b1eedc73 = arg2_mb5980637b1eedc73.nextInt(2);
      int local12_3_mb5980637b1eedc73 = 1;
      int local13_4_mb5980637b1eedc73 = 0;

      for (int local14_5_mb5980637b1eedc73 = arg8_mb5980637b1eedc73; local14_5_mb5980637b1eedc73 >= -arg6_mb5980637b1eedc73; local14_5_mb5980637b1eedc73--) {
         this.placeLeavesRow(
            arg0_mb5980637b1eedc73,
            arg1_mb5980637b1eedc73,
            arg2_mb5980637b1eedc73,
            arg3_mb5980637b1eedc73,
            local10_1_mb5980637b1eedc73,
            local11_2_mb5980637b1eedc73,
            local14_5_mb5980637b1eedc73,
            arg5_mb5980637b1eedc73.doubleTrunk()
         );
         if (local11_2_mb5980637b1eedc73 >= local12_3_mb5980637b1eedc73) {
            local11_2_mb5980637b1eedc73 = local13_4_mb5980637b1eedc73;
            local13_4_mb5980637b1eedc73 = 1;
            local12_3_mb5980637b1eedc73 = Math.min(local12_3_mb5980637b1eedc73 + 1, arg7_mb5980637b1eedc73 + arg5_mb5980637b1eedc73.radiusOffset());
         } else {
            local11_2_mb5980637b1eedc73++;
         }
      }
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_m09a9993916246196,
      int arg1_m09a9993916246196,
      int arg2_m09a9993916246196,
      int arg3_m09a9993916246196,
      int arg4_m09a9993916246196,
      boolean arg5_m09a9993916246196
   ) {
      return arg1_m09a9993916246196 == arg4_m09a9993916246196 && arg3_m09a9993916246196 == arg4_m09a9993916246196 && arg4_m09a9993916246196 > 0;
   }
}
