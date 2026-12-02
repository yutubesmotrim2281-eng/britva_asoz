package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class BushFoliagePlacer extends BlobFoliagePlacer {
   public static final MapCodec<BushFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m3b93dca483bd0d34 -> blobParts(arg0_m3b93dca483bd0d34).apply(arg0_m3b93dca483bd0d34, BushFoliagePlacer::new)
   );

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.BUSH_FOLIAGE_PLACER;
   }

   public BushFoliagePlacer(IntProvider arg0_md769bb98e4ccc063, IntProvider arg1_md769bb98e4ccc063, int arg2_md769bb98e4ccc063) {
      super(arg0_md769bb98e4ccc063, arg1_md769bb98e4ccc063, arg2_md769bb98e4ccc063);
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m6f25b0cce8874302,
      FoliagePlacer.FoliageSetter arg1_m6f25b0cce8874302,
      RandomSource arg2_m6f25b0cce8874302,
      TreeConfiguration arg3_m6f25b0cce8874302,
      int arg4_m6f25b0cce8874302,
      FoliagePlacer.FoliageAttachment arg5_m6f25b0cce8874302,
      int arg6_m6f25b0cce8874302,
      int arg7_m6f25b0cce8874302,
      int arg8_m6f25b0cce8874302
   ) {
      for (int local10_1_m6f25b0cce8874302 = arg8_m6f25b0cce8874302;
         local10_1_m6f25b0cce8874302 >= arg8_m6f25b0cce8874302 - arg6_m6f25b0cce8874302;
         local10_1_m6f25b0cce8874302--
      ) {
         int local11_2_m6f25b0cce8874302 = arg7_m6f25b0cce8874302 + arg5_m6f25b0cce8874302.radiusOffset() - 1 - local10_1_m6f25b0cce8874302;
         this.placeLeavesRow(
            arg0_m6f25b0cce8874302,
            arg1_m6f25b0cce8874302,
            arg2_m6f25b0cce8874302,
            arg3_m6f25b0cce8874302,
            arg5_m6f25b0cce8874302.pos(),
            local11_2_m6f25b0cce8874302,
            local10_1_m6f25b0cce8874302,
            arg5_m6f25b0cce8874302.doubleTrunk()
         );
      }
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_mf037ad32d794ea3d,
      int arg1_mf037ad32d794ea3d,
      int arg2_mf037ad32d794ea3d,
      int arg3_mf037ad32d794ea3d,
      int arg4_mf037ad32d794ea3d,
      boolean arg5_mf037ad32d794ea3d
   ) {
      return arg1_mf037ad32d794ea3d == arg4_mf037ad32d794ea3d && arg3_mf037ad32d794ea3d == arg4_mf037ad32d794ea3d && arg0_mf037ad32d794ea3d.nextInt(2) == 0;
   }
}
