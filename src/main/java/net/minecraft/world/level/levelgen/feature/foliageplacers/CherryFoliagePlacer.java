package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class CherryFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<CherryFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me74d068543354bd6 -> foliagePlacerParts(arg0_me74d068543354bd6)
         .and(
            arg0_me74d068543354bd6.group(
               IntProvider.codec(4, 16).fieldOf("height").forGetter(arg0_mcaf5927b83f05f99 -> arg0_mcaf5927b83f05f99.height),
               Codec.floatRange(0.0F, 1.0F)
                  .fieldOf("wide_bottom_layer_hole_chance")
                  .forGetter(arg0_m39447ca854fa7985 -> arg0_m39447ca854fa7985.wideBottomLayerHoleChance),
               Codec.floatRange(0.0F, 1.0F).fieldOf("corner_hole_chance").forGetter(arg0_m9eefdd28075d163d -> arg0_m9eefdd28075d163d.wideBottomLayerHoleChance),
               Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_leaves_chance").forGetter(arg0_mbf2f2546b93e62a0 -> arg0_mbf2f2546b93e62a0.hangingLeavesChance),
               Codec.floatRange(0.0F, 1.0F)
                  .fieldOf("hanging_leaves_extension_chance")
                  .forGetter(arg0_mad21ee570ce424a3 -> arg0_mad21ee570ce424a3.hangingLeavesExtensionChance)
            )
         )
         .apply(arg0_me74d068543354bd6, CherryFoliagePlacer::new)
   );
   private final IntProvider height;
   private final float wideBottomLayerHoleChance;
   private final float cornerHoleChance;
   private final float hangingLeavesChance;
   private final float hangingLeavesExtensionChance;

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m6bd2af2c5028a771,
      FoliagePlacer.FoliageSetter arg1_m6bd2af2c5028a771,
      RandomSource arg2_m6bd2af2c5028a771,
      TreeConfiguration arg3_m6bd2af2c5028a771,
      int arg4_m6bd2af2c5028a771,
      FoliagePlacer.FoliageAttachment arg5_m6bd2af2c5028a771,
      int arg6_m6bd2af2c5028a771,
      int arg7_m6bd2af2c5028a771,
      int arg8_m6bd2af2c5028a771
   ) {
      boolean local10_1_m6bd2af2c5028a771 = arg5_m6bd2af2c5028a771.doubleTrunk();
      BlockPos local11_2_m6bd2af2c5028a771 = arg5_m6bd2af2c5028a771.pos().above(arg8_m6bd2af2c5028a771);
      int local12_3_m6bd2af2c5028a771 = arg7_m6bd2af2c5028a771 + arg5_m6bd2af2c5028a771.radiusOffset() - 1;
      this.placeLeavesRow(
         arg0_m6bd2af2c5028a771,
         arg1_m6bd2af2c5028a771,
         arg2_m6bd2af2c5028a771,
         arg3_m6bd2af2c5028a771,
         local11_2_m6bd2af2c5028a771,
         local12_3_m6bd2af2c5028a771 - 2,
         arg6_m6bd2af2c5028a771 - 3,
         local10_1_m6bd2af2c5028a771
      );
      this.placeLeavesRow(
         arg0_m6bd2af2c5028a771,
         arg1_m6bd2af2c5028a771,
         arg2_m6bd2af2c5028a771,
         arg3_m6bd2af2c5028a771,
         local11_2_m6bd2af2c5028a771,
         local12_3_m6bd2af2c5028a771 - 1,
         arg6_m6bd2af2c5028a771 - 4,
         local10_1_m6bd2af2c5028a771
      );

      for (int local13_4_m6bd2af2c5028a771 = arg6_m6bd2af2c5028a771 - 5; local13_4_m6bd2af2c5028a771 >= 0; local13_4_m6bd2af2c5028a771--) {
         this.placeLeavesRow(
            arg0_m6bd2af2c5028a771,
            arg1_m6bd2af2c5028a771,
            arg2_m6bd2af2c5028a771,
            arg3_m6bd2af2c5028a771,
            local11_2_m6bd2af2c5028a771,
            local12_3_m6bd2af2c5028a771,
            local13_4_m6bd2af2c5028a771,
            local10_1_m6bd2af2c5028a771
         );
      }

      this.placeLeavesRowWithHangingLeavesBelow(
         arg0_m6bd2af2c5028a771,
         arg1_m6bd2af2c5028a771,
         arg2_m6bd2af2c5028a771,
         arg3_m6bd2af2c5028a771,
         local11_2_m6bd2af2c5028a771,
         local12_3_m6bd2af2c5028a771,
         -1,
         local10_1_m6bd2af2c5028a771,
         this.hangingLeavesChance,
         this.hangingLeavesExtensionChance
      );
      this.placeLeavesRowWithHangingLeavesBelow(
         arg0_m6bd2af2c5028a771,
         arg1_m6bd2af2c5028a771,
         arg2_m6bd2af2c5028a771,
         arg3_m6bd2af2c5028a771,
         local11_2_m6bd2af2c5028a771,
         local12_3_m6bd2af2c5028a771 - 1,
         -2,
         local10_1_m6bd2af2c5028a771,
         this.hangingLeavesChance,
         this.hangingLeavesExtensionChance
      );
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_m400e54218c9118de,
      int arg1_m400e54218c9118de,
      int arg2_m400e54218c9118de,
      int arg3_m400e54218c9118de,
      int arg4_m400e54218c9118de,
      boolean arg5_m400e54218c9118de
   ) {
      if (arg2_m400e54218c9118de == -1
         && (arg1_m400e54218c9118de == arg4_m400e54218c9118de || arg3_m400e54218c9118de == arg4_m400e54218c9118de)
         && arg0_m400e54218c9118de.nextFloat() < this.wideBottomLayerHoleChance) {
         return true;
      }

      boolean local7_5_m400e54218c9118de = arg1_m400e54218c9118de == arg4_m400e54218c9118de && arg3_m400e54218c9118de == arg4_m400e54218c9118de;
      boolean local8_8_m400e54218c9118de = arg4_m400e54218c9118de > 2;
      return local8_8_m400e54218c9118de
         ? local7_5_m400e54218c9118de
            || arg1_m400e54218c9118de + arg3_m400e54218c9118de > arg4_m400e54218c9118de * 2 - 2 && arg0_m400e54218c9118de.nextFloat() < this.cornerHoleChance
         : local7_5_m400e54218c9118de && arg0_m400e54218c9118de.nextFloat() < this.cornerHoleChance;
   }

   @Override
   public int foliageHeight(RandomSource arg0_m22ce6772ad9dfb91, int arg1_m22ce6772ad9dfb91, TreeConfiguration arg2_m22ce6772ad9dfb91) {
      return this.height.sample(arg0_m22ce6772ad9dfb91);
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.CHERRY_FOLIAGE_PLACER;
   }

   public CherryFoliagePlacer(
      IntProvider arg0_mb90647fd3c313ee7,
      IntProvider arg1_mb90647fd3c313ee7,
      IntProvider arg2_mb90647fd3c313ee7,
      float arg3_mb90647fd3c313ee7,
      float arg4_mb90647fd3c313ee7,
      float arg5_mb90647fd3c313ee7,
      float arg6_mb90647fd3c313ee7
   ) {
      super(arg0_mb90647fd3c313ee7, arg1_mb90647fd3c313ee7);
      this.height = arg2_mb90647fd3c313ee7;
      this.wideBottomLayerHoleChance = arg3_mb90647fd3c313ee7;
      this.cornerHoleChance = arg4_mb90647fd3c313ee7;
      this.hangingLeavesChance = arg5_mb90647fd3c313ee7;
      this.hangingLeavesExtensionChance = arg6_mb90647fd3c313ee7;
   }
}
