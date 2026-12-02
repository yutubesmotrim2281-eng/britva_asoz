package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class PineFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<PineFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m71e47a4716f0d6e5 -> foliagePlacerParts(arg0_m71e47a4716f0d6e5)
         .and(IntProvider.codec(0, 24).fieldOf("height").forGetter(arg0_mb65d0f2d4a683e54 -> arg0_mb65d0f2d4a683e54.height))
         .apply(arg0_m71e47a4716f0d6e5, PineFoliagePlacer::new)
   );
   private final IntProvider height;

   @Override
   public int foliageRadius(RandomSource arg0_mb8526658ea0e2549, int arg1_mb8526658ea0e2549) {
      return super.foliageRadius(arg0_mb8526658ea0e2549, arg1_mb8526658ea0e2549) + arg0_mb8526658ea0e2549.nextInt(Math.max(arg1_mb8526658ea0e2549 + 1, 1));
   }

   @Override
   public int foliageHeight(RandomSource arg0_m3ca505a4fae1f600, int arg1_m3ca505a4fae1f600, TreeConfiguration arg2_m3ca505a4fae1f600) {
      return this.height.sample(arg0_m3ca505a4fae1f600);
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.PINE_FOLIAGE_PLACER;
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_ma5f7f6c2c68528f2,
      FoliagePlacer.FoliageSetter arg1_ma5f7f6c2c68528f2,
      RandomSource arg2_ma5f7f6c2c68528f2,
      TreeConfiguration arg3_ma5f7f6c2c68528f2,
      int arg4_ma5f7f6c2c68528f2,
      FoliagePlacer.FoliageAttachment arg5_ma5f7f6c2c68528f2,
      int arg6_ma5f7f6c2c68528f2,
      int arg7_ma5f7f6c2c68528f2,
      int arg8_ma5f7f6c2c68528f2
   ) {
      int local10_1_ma5f7f6c2c68528f2 = 0;

      for (int local11_2_ma5f7f6c2c68528f2 = arg8_ma5f7f6c2c68528f2;
         local11_2_ma5f7f6c2c68528f2 >= arg8_ma5f7f6c2c68528f2 - arg6_ma5f7f6c2c68528f2;
         local11_2_ma5f7f6c2c68528f2--
      ) {
         this.placeLeavesRow(
            arg0_ma5f7f6c2c68528f2,
            arg1_ma5f7f6c2c68528f2,
            arg2_ma5f7f6c2c68528f2,
            arg3_ma5f7f6c2c68528f2,
            arg5_ma5f7f6c2c68528f2.pos(),
            local10_1_ma5f7f6c2c68528f2,
            local11_2_ma5f7f6c2c68528f2,
            arg5_ma5f7f6c2c68528f2.doubleTrunk()
         );
         if (local10_1_ma5f7f6c2c68528f2 >= 1 && local11_2_ma5f7f6c2c68528f2 == arg8_ma5f7f6c2c68528f2 - arg6_ma5f7f6c2c68528f2 + 1) {
            local10_1_ma5f7f6c2c68528f2--;
         } else if (local10_1_ma5f7f6c2c68528f2 < arg7_ma5f7f6c2c68528f2 + arg5_ma5f7f6c2c68528f2.radiusOffset()) {
            local10_1_ma5f7f6c2c68528f2++;
         }
      }
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_mdb5c165b5ae7e58c,
      int arg1_mdb5c165b5ae7e58c,
      int arg2_mdb5c165b5ae7e58c,
      int arg3_mdb5c165b5ae7e58c,
      int arg4_mdb5c165b5ae7e58c,
      boolean arg5_mdb5c165b5ae7e58c
   ) {
      return arg1_mdb5c165b5ae7e58c == arg4_mdb5c165b5ae7e58c && arg3_mdb5c165b5ae7e58c == arg4_mdb5c165b5ae7e58c && arg4_mdb5c165b5ae7e58c > 0;
   }

   public PineFoliagePlacer(IntProvider arg0_m5d32880a6d821e01, IntProvider arg1_m5d32880a6d821e01, IntProvider arg2_m5d32880a6d821e01) {
      super(arg0_m5d32880a6d821e01, arg1_m5d32880a6d821e01);
      this.height = arg2_m5d32880a6d821e01;
   }
}
