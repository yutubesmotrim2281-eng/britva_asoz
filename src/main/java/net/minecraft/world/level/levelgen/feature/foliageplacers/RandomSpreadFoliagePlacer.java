package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class RandomSpreadFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<RandomSpreadFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me338ec48b0d597c4 -> foliagePlacerParts(arg0_me338ec48b0d597c4)
         .and(
            arg0_me338ec48b0d597c4.group(
               IntProvider.codec(1, 512).fieldOf("foliage_height").forGetter(arg0_me59fc09c95a1ea27 -> arg0_me59fc09c95a1ea27.foliageHeight),
               Codec.intRange(0, 256).fieldOf("leaf_placement_attempts").forGetter(arg0_m90cc6f2cf43df9ed -> arg0_m90cc6f2cf43df9ed.leafPlacementAttempts)
            )
         )
         .apply(arg0_me338ec48b0d597c4, RandomSpreadFoliagePlacer::new)
   );
   private final IntProvider foliageHeight;
   private final int leafPlacementAttempts;

   @Override
   public int foliageHeight(RandomSource arg0_m2ac7e3b3457365c0, int arg1_m2ac7e3b3457365c0, TreeConfiguration arg2_m2ac7e3b3457365c0) {
      return this.foliageHeight.sample(arg0_m2ac7e3b3457365c0);
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m2c636908ae862e55,
      FoliagePlacer.FoliageSetter arg1_m2c636908ae862e55,
      RandomSource arg2_m2c636908ae862e55,
      TreeConfiguration arg3_m2c636908ae862e55,
      int arg4_m2c636908ae862e55,
      FoliagePlacer.FoliageAttachment arg5_m2c636908ae862e55,
      int arg6_m2c636908ae862e55,
      int arg7_m2c636908ae862e55,
      int arg8_m2c636908ae862e55
   ) {
      BlockPos local10_1_m2c636908ae862e55 = arg5_m2c636908ae862e55.pos();
      BlockPos.MutableBlockPos local11_2_m2c636908ae862e55 = local10_1_m2c636908ae862e55.mutable();

      for (int local12_3_m2c636908ae862e55 = 0; local12_3_m2c636908ae862e55 < this.leafPlacementAttempts; local12_3_m2c636908ae862e55++) {
         local11_2_m2c636908ae862e55.setWithOffset(
            local10_1_m2c636908ae862e55,
            arg2_m2c636908ae862e55.nextInt(arg7_m2c636908ae862e55) - arg2_m2c636908ae862e55.nextInt(arg7_m2c636908ae862e55),
            arg2_m2c636908ae862e55.nextInt(arg6_m2c636908ae862e55) - arg2_m2c636908ae862e55.nextInt(arg6_m2c636908ae862e55),
            arg2_m2c636908ae862e55.nextInt(arg7_m2c636908ae862e55) - arg2_m2c636908ae862e55.nextInt(arg7_m2c636908ae862e55)
         );
         tryPlaceLeaf(arg0_m2c636908ae862e55, arg1_m2c636908ae862e55, arg2_m2c636908ae862e55, arg3_m2c636908ae862e55, local11_2_m2c636908ae862e55);
      }
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.RANDOM_SPREAD_FOLIAGE_PLACER;
   }

   public RandomSpreadFoliagePlacer(
      IntProvider arg0_m1351046ea623fa1e, IntProvider arg1_m1351046ea623fa1e, IntProvider arg2_m1351046ea623fa1e, int arg3_m1351046ea623fa1e
   ) {
      super(arg0_m1351046ea623fa1e, arg1_m1351046ea623fa1e);
      this.foliageHeight = arg2_m1351046ea623fa1e;
      this.leafPlacementAttempts = arg3_m1351046ea623fa1e;
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_me238f3ac7ef03e11,
      int arg1_me238f3ac7ef03e11,
      int arg2_me238f3ac7ef03e11,
      int arg3_me238f3ac7ef03e11,
      int arg4_me238f3ac7ef03e11,
      boolean arg5_me238f3ac7ef03e11
   ) {
      return false;
   }
}
