package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class OreVeinifier {
   private static final float VEININESS_THRESHOLD = 0.4F;
   private static final int EDGE_ROUNDOFF_BEGIN = 20;
   private static final double MAX_EDGE_ROUNDOFF = 0.2;
   private static final float VEIN_SOLIDNESS = 0.7F;
   private static final float MIN_RICHNESS = 0.1F;
   private static final float MAX_RICHNESS = 0.3F;
   private static final float MAX_RICHNESS_THRESHOLD = 0.6F;
   private static final float CHANCE_OF_RAW_ORE_BLOCK = 0.02F;
   private static final float SKIP_ORE_IF_GAP_NOISE_IS_BELOW = -0.3F;

   private OreVeinifier() {
   }

   protected static NoiseChunk.BlockStateFiller create(
      DensityFunction arg0_m32a68ee5460d465d,
      DensityFunction arg1_m32a68ee5460d465d,
      DensityFunction arg2_m32a68ee5460d465d,
      PositionalRandomFactory arg3_m32a68ee5460d465d
   ) {
      BlockState local4_1_m32a68ee5460d465d = null;
      return arg5_m42138bd99699746a -> {
         double local6_1_m42138bd99699746a = arg0_m32a68ee5460d465d.compute(arg5_m42138bd99699746a);
         int local8_2_m42138bd99699746a = arg5_m42138bd99699746a.blockY();
         OreVeinifier.VeinType local9_5_m42138bd99699746a = local6_1_m42138bd99699746a > 0.0 ? OreVeinifier.VeinType.COPPER : OreVeinifier.VeinType.IRON;
         double local10_6_m42138bd99699746a = Math.abs(local6_1_m42138bd99699746a);
         int local12_7_m42138bd99699746a = local9_5_m42138bd99699746a.maxY - local8_2_m42138bd99699746a;
         int local13_8_m42138bd99699746a = local8_2_m42138bd99699746a - local9_5_m42138bd99699746a.minY;
         if (local13_8_m42138bd99699746a >= 0 && local12_7_m42138bd99699746a >= 0) {
            int local14_9_m42138bd99699746a = Math.min(local12_7_m42138bd99699746a, local13_8_m42138bd99699746a);
            double local15_10_m42138bd99699746a = Mth.clampedMap(local14_9_m42138bd99699746a, 0.0, 20.0, -0.2, 0.0);
            if (local10_6_m42138bd99699746a + local15_10_m42138bd99699746a < 0.4F) {
               return local4_1_m32a68ee5460d465d;
            } else {
               RandomSource local17_12_m42138bd99699746a = arg3_m32a68ee5460d465d.at(
                  arg5_m42138bd99699746a.blockX(), local8_2_m42138bd99699746a, arg5_m42138bd99699746a.blockZ()
               );
               if (local17_12_m42138bd99699746a.nextFloat() > 0.7F) {
                  return local4_1_m32a68ee5460d465d;
               } else if (arg1_m32a68ee5460d465d.compute(arg5_m42138bd99699746a) >= 0.0) {
                  return local4_1_m32a68ee5460d465d;
               } else {
                  double local18_15_m42138bd99699746a = Mth.clampedMap(local10_6_m42138bd99699746a, 0.4F, 0.6F, 0.1F, 0.3F);
                  if (local17_12_m42138bd99699746a.nextFloat() < local18_15_m42138bd99699746a && arg2_m32a68ee5460d465d.compute(arg5_m42138bd99699746a) > -0.3F
                     )
                   {
                     return local17_12_m42138bd99699746a.nextFloat() < 0.02F ? local9_5_m42138bd99699746a.rawOreBlock : local9_5_m42138bd99699746a.ore;
                  } else {
                     return local9_5_m42138bd99699746a.filler;
                  }
               }
            }
         } else {
            return local4_1_m32a68ee5460d465d;
         }
      };
   }

   protected enum VeinType {
      COPPER(Blocks.COPPER_ORE.defaultBlockState(), Blocks.RAW_COPPER_BLOCK.defaultBlockState(), Blocks.GRANITE.defaultBlockState(), 0, 50),
      IRON(Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), Blocks.RAW_IRON_BLOCK.defaultBlockState(), Blocks.TUFF.defaultBlockState(), -60, -8);

      final BlockState ore;
      final BlockState rawOreBlock;
      final BlockState filler;
      protected final int minY;
      protected final int maxY;

      VeinType(
         BlockState arg2_m25fc3d5ab3a70609,
         BlockState arg3_m25fc3d5ab3a70609,
         BlockState arg4_m25fc3d5ab3a70609,
         int arg5_m25fc3d5ab3a70609,
         int arg6_m25fc3d5ab3a70609
      ) {
         this.ore = arg2_m25fc3d5ab3a70609;
         this.rawOreBlock = arg3_m25fc3d5ab3a70609;
         this.filler = arg4_m25fc3d5ab3a70609;
         this.minY = arg5_m25fc3d5ab3a70609;
         this.maxY = arg6_m25fc3d5ab3a70609;
      }
   }
}
