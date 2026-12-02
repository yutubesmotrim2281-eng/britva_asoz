package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class FancyFoliagePlacer extends BlobFoliagePlacer {
   public static final MapCodec<FancyFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m983744fc3de07277 -> blobParts(arg0_m983744fc3de07277).apply(arg0_m983744fc3de07277, FancyFoliagePlacer::new)
   );

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m14778d57f88cf9de,
      FoliagePlacer.FoliageSetter arg1_m14778d57f88cf9de,
      RandomSource arg2_m14778d57f88cf9de,
      TreeConfiguration arg3_m14778d57f88cf9de,
      int arg4_m14778d57f88cf9de,
      FoliagePlacer.FoliageAttachment arg5_m14778d57f88cf9de,
      int arg6_m14778d57f88cf9de,
      int arg7_m14778d57f88cf9de,
      int arg8_m14778d57f88cf9de
   ) {
      for (int local10_1_m14778d57f88cf9de = arg8_m14778d57f88cf9de;
         local10_1_m14778d57f88cf9de >= arg8_m14778d57f88cf9de - arg6_m14778d57f88cf9de;
         local10_1_m14778d57f88cf9de--
      ) {
         int local11_4_m14778d57f88cf9de = arg7_m14778d57f88cf9de
            + (local10_1_m14778d57f88cf9de != arg8_m14778d57f88cf9de && local10_1_m14778d57f88cf9de != arg8_m14778d57f88cf9de - arg6_m14778d57f88cf9de ? 1 : 0);
         this.placeLeavesRow(
            arg0_m14778d57f88cf9de,
            arg1_m14778d57f88cf9de,
            arg2_m14778d57f88cf9de,
            arg3_m14778d57f88cf9de,
            arg5_m14778d57f88cf9de.pos(),
            local11_4_m14778d57f88cf9de,
            local10_1_m14778d57f88cf9de,
            arg5_m14778d57f88cf9de.doubleTrunk()
         );
      }
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_m2e1ca6823536e784,
      int arg1_m2e1ca6823536e784,
      int arg2_m2e1ca6823536e784,
      int arg3_m2e1ca6823536e784,
      int arg4_m2e1ca6823536e784,
      boolean arg5_m2e1ca6823536e784
   ) {
      return Mth.square(arg1_m2e1ca6823536e784 + 0.5F) + Mth.square(arg3_m2e1ca6823536e784 + 0.5F) > arg4_m2e1ca6823536e784 * arg4_m2e1ca6823536e784;
   }

   public FancyFoliagePlacer(IntProvider arg0_m2d1107c658f2a553, IntProvider arg1_m2d1107c658f2a553, int arg2_m2d1107c658f2a553) {
      super(arg0_m2d1107c658f2a553, arg1_m2d1107c658f2a553, arg2_m2d1107c658f2a553);
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.FANCY_FOLIAGE_PLACER;
   }
}
