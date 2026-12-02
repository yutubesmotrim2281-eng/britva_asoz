package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class DarkOakFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<DarkOakFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me646fcda45930040 -> foliagePlacerParts(arg0_me646fcda45930040).apply(arg0_me646fcda45930040, DarkOakFoliagePlacer::new)
   );

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m718bbd53cb848dbd,
      FoliagePlacer.FoliageSetter arg1_m718bbd53cb848dbd,
      RandomSource arg2_m718bbd53cb848dbd,
      TreeConfiguration arg3_m718bbd53cb848dbd,
      int arg4_m718bbd53cb848dbd,
      FoliagePlacer.FoliageAttachment arg5_m718bbd53cb848dbd,
      int arg6_m718bbd53cb848dbd,
      int arg7_m718bbd53cb848dbd,
      int arg8_m718bbd53cb848dbd
   ) {
      BlockPos local10_1_m718bbd53cb848dbd = arg5_m718bbd53cb848dbd.pos().above(arg8_m718bbd53cb848dbd);
      boolean local11_2_m718bbd53cb848dbd = arg5_m718bbd53cb848dbd.doubleTrunk();
      if (local11_2_m718bbd53cb848dbd) {
         this.placeLeavesRow(
            arg0_m718bbd53cb848dbd,
            arg1_m718bbd53cb848dbd,
            arg2_m718bbd53cb848dbd,
            arg3_m718bbd53cb848dbd,
            local10_1_m718bbd53cb848dbd,
            arg7_m718bbd53cb848dbd + 2,
            -1,
            local11_2_m718bbd53cb848dbd
         );
         this.placeLeavesRow(
            arg0_m718bbd53cb848dbd,
            arg1_m718bbd53cb848dbd,
            arg2_m718bbd53cb848dbd,
            arg3_m718bbd53cb848dbd,
            local10_1_m718bbd53cb848dbd,
            arg7_m718bbd53cb848dbd + 3,
            0,
            local11_2_m718bbd53cb848dbd
         );
         this.placeLeavesRow(
            arg0_m718bbd53cb848dbd,
            arg1_m718bbd53cb848dbd,
            arg2_m718bbd53cb848dbd,
            arg3_m718bbd53cb848dbd,
            local10_1_m718bbd53cb848dbd,
            arg7_m718bbd53cb848dbd + 2,
            1,
            local11_2_m718bbd53cb848dbd
         );
         if (arg2_m718bbd53cb848dbd.nextBoolean()) {
            this.placeLeavesRow(
               arg0_m718bbd53cb848dbd,
               arg1_m718bbd53cb848dbd,
               arg2_m718bbd53cb848dbd,
               arg3_m718bbd53cb848dbd,
               local10_1_m718bbd53cb848dbd,
               arg7_m718bbd53cb848dbd,
               2,
               local11_2_m718bbd53cb848dbd
            );
         }
      } else {
         this.placeLeavesRow(
            arg0_m718bbd53cb848dbd,
            arg1_m718bbd53cb848dbd,
            arg2_m718bbd53cb848dbd,
            arg3_m718bbd53cb848dbd,
            local10_1_m718bbd53cb848dbd,
            arg7_m718bbd53cb848dbd + 2,
            -1,
            local11_2_m718bbd53cb848dbd
         );
         this.placeLeavesRow(
            arg0_m718bbd53cb848dbd,
            arg1_m718bbd53cb848dbd,
            arg2_m718bbd53cb848dbd,
            arg3_m718bbd53cb848dbd,
            local10_1_m718bbd53cb848dbd,
            arg7_m718bbd53cb848dbd + 1,
            0,
            local11_2_m718bbd53cb848dbd
         );
      }
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_m5c184c4bbbbc4398,
      int arg1_m5c184c4bbbbc4398,
      int arg2_m5c184c4bbbbc4398,
      int arg3_m5c184c4bbbbc4398,
      int arg4_m5c184c4bbbbc4398,
      boolean arg5_m5c184c4bbbbc4398
   ) {
      if (arg2_m5c184c4bbbbc4398 == -1 && !arg5_m5c184c4bbbbc4398) {
         return arg1_m5c184c4bbbbc4398 == arg4_m5c184c4bbbbc4398 && arg3_m5c184c4bbbbc4398 == arg4_m5c184c4bbbbc4398;
      } else {
         return arg2_m5c184c4bbbbc4398 == 1 ? arg1_m5c184c4bbbbc4398 + arg3_m5c184c4bbbbc4398 > arg4_m5c184c4bbbbc4398 * 2 - 2 : false;
      }
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.DARK_OAK_FOLIAGE_PLACER;
   }

   @Override
   public int foliageHeight(RandomSource arg0_m222c11b67696c2c1, int arg1_m222c11b67696c2c1, TreeConfiguration arg2_m222c11b67696c2c1) {
      return 4;
   }

   public DarkOakFoliagePlacer(IntProvider arg0_m2c669f50d77ade0f, IntProvider arg1_m2c669f50d77ade0f) {
      super(arg0_m2c669f50d77ade0f, arg1_m2c669f50d77ade0f);
   }

   @Override
   protected boolean shouldSkipLocationSigned(
      RandomSource arg0_m2c2efcb7d1507141,
      int arg1_m2c2efcb7d1507141,
      int arg2_m2c2efcb7d1507141,
      int arg3_m2c2efcb7d1507141,
      int arg4_m2c2efcb7d1507141,
      boolean arg5_m2c2efcb7d1507141
   ) {
      return arg2_m2c2efcb7d1507141 == 0
            && arg5_m2c2efcb7d1507141
            && (arg1_m2c2efcb7d1507141 == -arg4_m2c2efcb7d1507141 || arg1_m2c2efcb7d1507141 >= arg4_m2c2efcb7d1507141)
            && (arg3_m2c2efcb7d1507141 == -arg4_m2c2efcb7d1507141 || arg3_m2c2efcb7d1507141 >= arg4_m2c2efcb7d1507141)
         ? true
         : super.shouldSkipLocationSigned(
            arg0_m2c2efcb7d1507141, arg1_m2c2efcb7d1507141, arg2_m2c2efcb7d1507141, arg3_m2c2efcb7d1507141, arg4_m2c2efcb7d1507141, arg5_m2c2efcb7d1507141
         );
   }
}
