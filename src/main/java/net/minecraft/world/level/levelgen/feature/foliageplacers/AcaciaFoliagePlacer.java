package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class AcaciaFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<AcaciaFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m90c4359cd3f577f2 -> foliagePlacerParts(arg0_m90c4359cd3f577f2).apply(arg0_m90c4359cd3f577f2, AcaciaFoliagePlacer::new)
   );

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_mbc23551440cc1d62,
      int arg1_mbc23551440cc1d62,
      int arg2_mbc23551440cc1d62,
      int arg3_mbc23551440cc1d62,
      int arg4_mbc23551440cc1d62,
      boolean arg5_mbc23551440cc1d62
   ) {
      return arg2_mbc23551440cc1d62 == 0
         ? (arg1_mbc23551440cc1d62 > 1 || arg3_mbc23551440cc1d62 > 1) && arg1_mbc23551440cc1d62 != 0 && arg3_mbc23551440cc1d62 != 0
         : arg1_mbc23551440cc1d62 == arg4_mbc23551440cc1d62 && arg3_mbc23551440cc1d62 == arg4_mbc23551440cc1d62 && arg4_mbc23551440cc1d62 > 0;
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m0be45f660d2b0502,
      FoliagePlacer.FoliageSetter arg1_m0be45f660d2b0502,
      RandomSource arg2_m0be45f660d2b0502,
      TreeConfiguration arg3_m0be45f660d2b0502,
      int arg4_m0be45f660d2b0502,
      FoliagePlacer.FoliageAttachment arg5_m0be45f660d2b0502,
      int arg6_m0be45f660d2b0502,
      int arg7_m0be45f660d2b0502,
      int arg8_m0be45f660d2b0502
   ) {
      boolean local10_1_m0be45f660d2b0502 = arg5_m0be45f660d2b0502.doubleTrunk();
      BlockPos local11_2_m0be45f660d2b0502 = arg5_m0be45f660d2b0502.pos().above(arg8_m0be45f660d2b0502);
      this.placeLeavesRow(
         arg0_m0be45f660d2b0502,
         arg1_m0be45f660d2b0502,
         arg2_m0be45f660d2b0502,
         arg3_m0be45f660d2b0502,
         local11_2_m0be45f660d2b0502,
         arg7_m0be45f660d2b0502 + arg5_m0be45f660d2b0502.radiusOffset(),
         -1 - arg6_m0be45f660d2b0502,
         local10_1_m0be45f660d2b0502
      );
      this.placeLeavesRow(
         arg0_m0be45f660d2b0502,
         arg1_m0be45f660d2b0502,
         arg2_m0be45f660d2b0502,
         arg3_m0be45f660d2b0502,
         local11_2_m0be45f660d2b0502,
         arg7_m0be45f660d2b0502 - 1,
         -arg6_m0be45f660d2b0502,
         local10_1_m0be45f660d2b0502
      );
      this.placeLeavesRow(
         arg0_m0be45f660d2b0502,
         arg1_m0be45f660d2b0502,
         arg2_m0be45f660d2b0502,
         arg3_m0be45f660d2b0502,
         local11_2_m0be45f660d2b0502,
         arg7_m0be45f660d2b0502 + arg5_m0be45f660d2b0502.radiusOffset() - 1,
         0,
         local10_1_m0be45f660d2b0502
      );
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.ACACIA_FOLIAGE_PLACER;
   }

   @Override
   public int foliageHeight(RandomSource arg0_mf3d483c82a7798f3, int arg1_mf3d483c82a7798f3, TreeConfiguration arg2_mf3d483c82a7798f3) {
      return 0;
   }

   public AcaciaFoliagePlacer(IntProvider arg0_me017f617c1dbb186, IntProvider arg1_me017f617c1dbb186) {
      super(arg0_me017f617c1dbb186, arg1_me017f617c1dbb186);
   }
}
