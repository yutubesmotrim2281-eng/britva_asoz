package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class MegaPineFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<MegaPineFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m5f75adcb0347aecb -> foliagePlacerParts(arg0_m5f75adcb0347aecb)
         .and(IntProvider.codec(0, 24).fieldOf("crown_height").forGetter(arg0_m25ec29925dd80136 -> arg0_m25ec29925dd80136.crownHeight))
         .apply(arg0_m5f75adcb0347aecb, MegaPineFoliagePlacer::new)
   );
   private final IntProvider crownHeight;

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.MEGA_PINE_FOLIAGE_PLACER;
   }

   @Override
   public int foliageHeight(RandomSource arg0_mc81e38dcfce2c438, int arg1_mc81e38dcfce2c438, TreeConfiguration arg2_mc81e38dcfce2c438) {
      return this.crownHeight.sample(arg0_mc81e38dcfce2c438);
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_meed1c4f2ac238c5f,
      int arg1_meed1c4f2ac238c5f,
      int arg2_meed1c4f2ac238c5f,
      int arg3_meed1c4f2ac238c5f,
      int arg4_meed1c4f2ac238c5f,
      boolean arg5_meed1c4f2ac238c5f
   ) {
      return arg1_meed1c4f2ac238c5f + arg3_meed1c4f2ac238c5f >= 7
         ? true
         : arg1_meed1c4f2ac238c5f * arg1_meed1c4f2ac238c5f + arg3_meed1c4f2ac238c5f * arg3_meed1c4f2ac238c5f > arg4_meed1c4f2ac238c5f * arg4_meed1c4f2ac238c5f;
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m195024ea073d2fba,
      FoliagePlacer.FoliageSetter arg1_m195024ea073d2fba,
      RandomSource arg2_m195024ea073d2fba,
      TreeConfiguration arg3_m195024ea073d2fba,
      int arg4_m195024ea073d2fba,
      FoliagePlacer.FoliageAttachment arg5_m195024ea073d2fba,
      int arg6_m195024ea073d2fba,
      int arg7_m195024ea073d2fba,
      int arg8_m195024ea073d2fba
   ) {
      BlockPos local10_1_m195024ea073d2fba = arg5_m195024ea073d2fba.pos();
      int local11_2_m195024ea073d2fba = 0;

      for (int local12_3_m195024ea073d2fba = local10_1_m195024ea073d2fba.getY() - arg6_m195024ea073d2fba + arg8_m195024ea073d2fba;
         local12_3_m195024ea073d2fba <= local10_1_m195024ea073d2fba.getY() + arg8_m195024ea073d2fba;
         local12_3_m195024ea073d2fba++
      ) {
         int local13_4_m195024ea073d2fba = local10_1_m195024ea073d2fba.getY() - local12_3_m195024ea073d2fba;
         int local14_5_m195024ea073d2fba = arg7_m195024ea073d2fba
            + arg5_m195024ea073d2fba.radiusOffset()
            + Mth.floor((float)local13_4_m195024ea073d2fba / arg6_m195024ea073d2fba * 3.5F);
         int local15_6_m195024ea073d2fba;
         if (local13_4_m195024ea073d2fba > 0 && local14_5_m195024ea073d2fba == local11_2_m195024ea073d2fba && (local12_3_m195024ea073d2fba & 1) == 0) {
            local15_6_m195024ea073d2fba = local14_5_m195024ea073d2fba + 1;
         } else {
            local15_6_m195024ea073d2fba = local14_5_m195024ea073d2fba;
         }

         this.placeLeavesRow(
            arg0_m195024ea073d2fba,
            arg1_m195024ea073d2fba,
            arg2_m195024ea073d2fba,
            arg3_m195024ea073d2fba,
            new BlockPos(local10_1_m195024ea073d2fba.getX(), local12_3_m195024ea073d2fba, local10_1_m195024ea073d2fba.getZ()),
            local15_6_m195024ea073d2fba,
            0,
            arg5_m195024ea073d2fba.doubleTrunk()
         );
         local11_2_m195024ea073d2fba = local14_5_m195024ea073d2fba;
      }
   }

   public MegaPineFoliagePlacer(IntProvider arg0_mff80a3453f9f967c, IntProvider arg1_mff80a3453f9f967c, IntProvider arg2_mff80a3453f9f967c) {
      super(arg0_mff80a3453f9f967c, arg1_mff80a3453f9f967c);
      this.crownHeight = arg2_mff80a3453f9f967c;
   }
}
