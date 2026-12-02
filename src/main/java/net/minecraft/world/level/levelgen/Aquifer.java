package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import org.apache.commons.lang3.mutable.MutableDouble;

public interface Aquifer {
   boolean shouldScheduleFluidUpdate();

   static Aquifer createDisabled(final Aquifer.FluidPicker arg0_m6b17ee45fef2655e) {
      return new Aquifer() {
         @Nullable
         @Override
         public BlockState computeSubstance(DensityFunction.FunctionContext arg0_mb732f43cf1175084, double arg1_mb732f43cf1175084) {
            return arg1_mb732f43cf1175084 > 0.0
               ? null
               : arg0_m6b17ee45fef2655e.computeFluid(arg0_mb732f43cf1175084.blockX(), arg0_mb732f43cf1175084.blockY(), arg0_mb732f43cf1175084.blockZ())
                  .at(arg0_mb732f43cf1175084.blockY());
         }

         @Override
         public boolean shouldScheduleFluidUpdate() {
            return false;
         }
      };
   }

   static Aquifer create(
      NoiseChunk arg0_m9d82cc7abf86ee55,
      ChunkPos arg1_m9d82cc7abf86ee55,
      NoiseRouter arg2_m9d82cc7abf86ee55,
      PositionalRandomFactory arg3_m9d82cc7abf86ee55,
      int arg4_m9d82cc7abf86ee55,
      int arg5_m9d82cc7abf86ee55,
      Aquifer.FluidPicker arg6_m9d82cc7abf86ee55
   ) {
      return new Aquifer.NoiseBasedAquifer(
         arg0_m9d82cc7abf86ee55,
         arg1_m9d82cc7abf86ee55,
         arg2_m9d82cc7abf86ee55,
         arg3_m9d82cc7abf86ee55,
         arg4_m9d82cc7abf86ee55,
         arg5_m9d82cc7abf86ee55,
         arg6_m9d82cc7abf86ee55
      );
   }

   @Nullable
   BlockState computeSubstance(DensityFunction.FunctionContext var1, double var2);

   interface FluidPicker {
      Aquifer.FluidStatus computeFluid(int var1, int var2, int var3);
   }

   record FluidStatus(int fluidLevel, BlockState fluidType) {
      public BlockState at(int arg0_m38fac050e55cbf22) {
         return arg0_m38fac050e55cbf22 < this.fluidLevel ? this.fluidType : Blocks.AIR.defaultBlockState();
      }
   }

   class NoiseBasedAquifer implements Aquifer {
      private static final int X_RANGE = 10;
      private static final int Y_RANGE = 9;
      private static final int Z_RANGE = 10;
      private static final int X_SEPARATION = 6;
      private static final int Y_SEPARATION = 3;
      private static final int Z_SEPARATION = 6;
      private static final int X_SPACING = 16;
      private static final int Y_SPACING = 12;
      private static final int Z_SPACING = 16;
      private static final int MAX_REASONABLE_DISTANCE_TO_AQUIFER_CENTER = 11;
      private static final double FLOWING_UPDATE_SIMULARITY = similarity(Mth.square(10), Mth.square(12));
      private final NoiseChunk noiseChunk;
      private final DensityFunction barrierNoise;
      private final DensityFunction fluidLevelFloodednessNoise;
      private final DensityFunction fluidLevelSpreadNoise;
      private final DensityFunction lavaNoise;
      private final PositionalRandomFactory positionalRandomFactory;
      private final Aquifer.FluidStatus[] aquiferCache;
      private final long[] aquiferLocationCache;
      private final Aquifer.FluidPicker globalFluidPicker;
      private final DensityFunction erosion;
      private final DensityFunction depth;
      private boolean shouldScheduleFluidUpdate;
      private final int minGridX;
      private final int minGridY;
      private final int minGridZ;
      private final int gridSizeX;
      private final int gridSizeZ;
      private static final int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS = new int[][]{
         {0, 0}, {-2, -1}, {-1, -1}, {0, -1}, {1, -1}, {-3, 0}, {-2, 0}, {-1, 0}, {1, 0}, {-2, 1}, {-1, 1}, {0, 1}, {1, 1}
      };

      private int getIndex(int arg0_m77f33ab8cd40a1b0, int arg1_m77f33ab8cd40a1b0, int arg2_m77f33ab8cd40a1b0) {
         int local4_1_m77f33ab8cd40a1b0 = arg0_m77f33ab8cd40a1b0 - this.minGridX;
         int local5_2_m77f33ab8cd40a1b0 = arg1_m77f33ab8cd40a1b0 - this.minGridY;
         int local6_3_m77f33ab8cd40a1b0 = arg2_m77f33ab8cd40a1b0 - this.minGridZ;
         return (local5_2_m77f33ab8cd40a1b0 * this.gridSizeZ + local6_3_m77f33ab8cd40a1b0) * this.gridSizeX + local4_1_m77f33ab8cd40a1b0;
      }

      @Nullable
      @Override
      public BlockState computeSubstance(DensityFunction.FunctionContext arg0_mfb6ddafb0bd46cc9, double arg1_mfb6ddafb0bd46cc9) {
         int local4_1_mfb6ddafb0bd46cc9 = arg0_mfb6ddafb0bd46cc9.blockX();
         int local5_2_mfb6ddafb0bd46cc9 = arg0_mfb6ddafb0bd46cc9.blockY();
         int local6_3_mfb6ddafb0bd46cc9 = arg0_mfb6ddafb0bd46cc9.blockZ();
         if (arg1_mfb6ddafb0bd46cc9 > 0.0) {
            this.shouldScheduleFluidUpdate = false;
            return null;
         }

         Aquifer.FluidStatus local7_5_mfb6ddafb0bd46cc9 = this.globalFluidPicker
            .computeFluid(local4_1_mfb6ddafb0bd46cc9, local5_2_mfb6ddafb0bd46cc9, local6_3_mfb6ddafb0bd46cc9);
         if (local7_5_mfb6ddafb0bd46cc9.at(local5_2_mfb6ddafb0bd46cc9).is(Blocks.LAVA)) {
            this.shouldScheduleFluidUpdate = false;
            return Blocks.LAVA.defaultBlockState();
         }

         int local8_7_mfb6ddafb0bd46cc9 = Math.floorDiv(local4_1_mfb6ddafb0bd46cc9 - 5, 16);
         int local9_8_mfb6ddafb0bd46cc9 = Math.floorDiv(local5_2_mfb6ddafb0bd46cc9 + 1, 12);
         int local10_9_mfb6ddafb0bd46cc9 = Math.floorDiv(local6_3_mfb6ddafb0bd46cc9 - 5, 16);
         int local11_10_mfb6ddafb0bd46cc9 = Integer.MAX_VALUE;
         int local12_11_mfb6ddafb0bd46cc9 = Integer.MAX_VALUE;
         int local13_12_mfb6ddafb0bd46cc9 = Integer.MAX_VALUE;
         int local14_13_mfb6ddafb0bd46cc9 = Integer.MAX_VALUE;
         long local15_14_mfb6ddafb0bd46cc9 = 0L;
         long local17_15_mfb6ddafb0bd46cc9 = 0L;
         long local19_16_mfb6ddafb0bd46cc9 = 0L;
         long local21_17_mfb6ddafb0bd46cc9 = 0L;

         for (int local23_18_mfb6ddafb0bd46cc9 = 0; local23_18_mfb6ddafb0bd46cc9 <= 1; local23_18_mfb6ddafb0bd46cc9++) {
            for (int local24_19_mfb6ddafb0bd46cc9 = -1; local24_19_mfb6ddafb0bd46cc9 <= 1; local24_19_mfb6ddafb0bd46cc9++) {
               for (int local25_20_mfb6ddafb0bd46cc9 = 0; local25_20_mfb6ddafb0bd46cc9 <= 1; local25_20_mfb6ddafb0bd46cc9++) {
                  int local26_21_mfb6ddafb0bd46cc9 = local8_7_mfb6ddafb0bd46cc9 + local23_18_mfb6ddafb0bd46cc9;
                  int local27_22_mfb6ddafb0bd46cc9 = local9_8_mfb6ddafb0bd46cc9 + local24_19_mfb6ddafb0bd46cc9;
                  int local28_23_mfb6ddafb0bd46cc9 = local10_9_mfb6ddafb0bd46cc9 + local25_20_mfb6ddafb0bd46cc9;
                  int local29_24_mfb6ddafb0bd46cc9 = this.getIndex(local26_21_mfb6ddafb0bd46cc9, local27_22_mfb6ddafb0bd46cc9, local28_23_mfb6ddafb0bd46cc9);
                  long local30_25_mfb6ddafb0bd46cc9 = this.aquiferLocationCache[local29_24_mfb6ddafb0bd46cc9];
                  long local32_26_mfb6ddafb0bd46cc9;
                  if (local30_25_mfb6ddafb0bd46cc9 != Long.MAX_VALUE) {
                     local32_26_mfb6ddafb0bd46cc9 = local30_25_mfb6ddafb0bd46cc9;
                  } else {
                     RandomSource local34_28_mfb6ddafb0bd46cc9 = this.positionalRandomFactory
                        .at(local26_21_mfb6ddafb0bd46cc9, local27_22_mfb6ddafb0bd46cc9, local28_23_mfb6ddafb0bd46cc9);
                     local32_26_mfb6ddafb0bd46cc9 = BlockPos.asLong(
                        local26_21_mfb6ddafb0bd46cc9 * 16 + local34_28_mfb6ddafb0bd46cc9.nextInt(10),
                        local27_22_mfb6ddafb0bd46cc9 * 12 + local34_28_mfb6ddafb0bd46cc9.nextInt(9),
                        local28_23_mfb6ddafb0bd46cc9 * 16 + local34_28_mfb6ddafb0bd46cc9.nextInt(10)
                     );
                     this.aquiferLocationCache[local29_24_mfb6ddafb0bd46cc9] = local32_26_mfb6ddafb0bd46cc9;
                  }

                  int local34_31_mfb6ddafb0bd46cc9 = BlockPos.getX(local32_26_mfb6ddafb0bd46cc9) - local4_1_mfb6ddafb0bd46cc9;
                  int local35_32_mfb6ddafb0bd46cc9 = BlockPos.getY(local32_26_mfb6ddafb0bd46cc9) - local5_2_mfb6ddafb0bd46cc9;
                  int local36_33_mfb6ddafb0bd46cc9 = BlockPos.getZ(local32_26_mfb6ddafb0bd46cc9) - local6_3_mfb6ddafb0bd46cc9;
                  int local37_34_mfb6ddafb0bd46cc9 = local34_31_mfb6ddafb0bd46cc9 * local34_31_mfb6ddafb0bd46cc9
                     + local35_32_mfb6ddafb0bd46cc9 * local35_32_mfb6ddafb0bd46cc9
                     + local36_33_mfb6ddafb0bd46cc9 * local36_33_mfb6ddafb0bd46cc9;
                  if (local11_10_mfb6ddafb0bd46cc9 >= local37_34_mfb6ddafb0bd46cc9) {
                     local21_17_mfb6ddafb0bd46cc9 = local19_16_mfb6ddafb0bd46cc9;
                     local19_16_mfb6ddafb0bd46cc9 = local17_15_mfb6ddafb0bd46cc9;
                     local17_15_mfb6ddafb0bd46cc9 = local15_14_mfb6ddafb0bd46cc9;
                     local15_14_mfb6ddafb0bd46cc9 = local32_26_mfb6ddafb0bd46cc9;
                     local14_13_mfb6ddafb0bd46cc9 = local13_12_mfb6ddafb0bd46cc9;
                     local13_12_mfb6ddafb0bd46cc9 = local12_11_mfb6ddafb0bd46cc9;
                     local12_11_mfb6ddafb0bd46cc9 = local11_10_mfb6ddafb0bd46cc9;
                     local11_10_mfb6ddafb0bd46cc9 = local37_34_mfb6ddafb0bd46cc9;
                  } else if (local12_11_mfb6ddafb0bd46cc9 >= local37_34_mfb6ddafb0bd46cc9) {
                     local21_17_mfb6ddafb0bd46cc9 = local19_16_mfb6ddafb0bd46cc9;
                     local19_16_mfb6ddafb0bd46cc9 = local17_15_mfb6ddafb0bd46cc9;
                     local17_15_mfb6ddafb0bd46cc9 = local32_26_mfb6ddafb0bd46cc9;
                     local14_13_mfb6ddafb0bd46cc9 = local13_12_mfb6ddafb0bd46cc9;
                     local13_12_mfb6ddafb0bd46cc9 = local12_11_mfb6ddafb0bd46cc9;
                     local12_11_mfb6ddafb0bd46cc9 = local37_34_mfb6ddafb0bd46cc9;
                  } else if (local13_12_mfb6ddafb0bd46cc9 >= local37_34_mfb6ddafb0bd46cc9) {
                     local21_17_mfb6ddafb0bd46cc9 = local19_16_mfb6ddafb0bd46cc9;
                     local19_16_mfb6ddafb0bd46cc9 = local32_26_mfb6ddafb0bd46cc9;
                     local14_13_mfb6ddafb0bd46cc9 = local13_12_mfb6ddafb0bd46cc9;
                     local13_12_mfb6ddafb0bd46cc9 = local37_34_mfb6ddafb0bd46cc9;
                  } else if (local14_13_mfb6ddafb0bd46cc9 >= local37_34_mfb6ddafb0bd46cc9) {
                     local21_17_mfb6ddafb0bd46cc9 = local32_26_mfb6ddafb0bd46cc9;
                     local14_13_mfb6ddafb0bd46cc9 = local37_34_mfb6ddafb0bd46cc9;
                  }
               }
            }
         }

         Aquifer.FluidStatus local23_42_mfb6ddafb0bd46cc9 = this.getAquiferStatus(local15_14_mfb6ddafb0bd46cc9);
         double local24_43_mfb6ddafb0bd46cc9 = similarity(local11_10_mfb6ddafb0bd46cc9, local12_11_mfb6ddafb0bd46cc9);
         BlockState local26_44_mfb6ddafb0bd46cc9 = local23_42_mfb6ddafb0bd46cc9.at(local5_2_mfb6ddafb0bd46cc9);
         if (local24_43_mfb6ddafb0bd46cc9 <= 0.0) {
            if (local24_43_mfb6ddafb0bd46cc9 >= FLOWING_UPDATE_SIMULARITY) {
               Aquifer.FluidStatus local27_45_mfb6ddafb0bd46cc9 = this.getAquiferStatus(local17_15_mfb6ddafb0bd46cc9);
               this.shouldScheduleFluidUpdate = !local23_42_mfb6ddafb0bd46cc9.equals(local27_45_mfb6ddafb0bd46cc9);
            } else {
               this.shouldScheduleFluidUpdate = false;
            }

            return local26_44_mfb6ddafb0bd46cc9;
         } else {
            if (local26_44_mfb6ddafb0bd46cc9.is(Blocks.WATER)
               && this.globalFluidPicker
                  .computeFluid(local4_1_mfb6ddafb0bd46cc9, local5_2_mfb6ddafb0bd46cc9 - 1, local6_3_mfb6ddafb0bd46cc9)
                  .at(local5_2_mfb6ddafb0bd46cc9 - 1)
                  .is(Blocks.LAVA)) {
               this.shouldScheduleFluidUpdate = true;
               return local26_44_mfb6ddafb0bd46cc9;
            }

            MutableDouble local27_53_mfb6ddafb0bd46cc9 = new MutableDouble(Double.NaN);
            Aquifer.FluidStatus local28_54_mfb6ddafb0bd46cc9 = this.getAquiferStatus(local17_15_mfb6ddafb0bd46cc9);
            double local29_55_mfb6ddafb0bd46cc9 = local24_43_mfb6ddafb0bd46cc9
               * this.calculatePressure(arg0_mfb6ddafb0bd46cc9, local27_53_mfb6ddafb0bd46cc9, local23_42_mfb6ddafb0bd46cc9, local28_54_mfb6ddafb0bd46cc9);
            if (arg1_mfb6ddafb0bd46cc9 + local29_55_mfb6ddafb0bd46cc9 > 0.0) {
               this.shouldScheduleFluidUpdate = false;
               return null;
            }

            Aquifer.FluidStatus local31_57_mfb6ddafb0bd46cc9 = this.getAquiferStatus(local19_16_mfb6ddafb0bd46cc9);
            double local32_58_mfb6ddafb0bd46cc9 = similarity(local11_10_mfb6ddafb0bd46cc9, local13_12_mfb6ddafb0bd46cc9);
            if (local32_58_mfb6ddafb0bd46cc9 > 0.0) {
               double local34_59_mfb6ddafb0bd46cc9 = local24_43_mfb6ddafb0bd46cc9
                  * local32_58_mfb6ddafb0bd46cc9
                  * this.calculatePressure(arg0_mfb6ddafb0bd46cc9, local27_53_mfb6ddafb0bd46cc9, local23_42_mfb6ddafb0bd46cc9, local31_57_mfb6ddafb0bd46cc9);
               if (arg1_mfb6ddafb0bd46cc9 + local34_59_mfb6ddafb0bd46cc9 > 0.0) {
                  this.shouldScheduleFluidUpdate = false;
                  return null;
               }
            }

            double local34_61_mfb6ddafb0bd46cc9 = similarity(local12_11_mfb6ddafb0bd46cc9, local13_12_mfb6ddafb0bd46cc9);
            if (local34_61_mfb6ddafb0bd46cc9 > 0.0) {
               double local36_62_mfb6ddafb0bd46cc9 = local24_43_mfb6ddafb0bd46cc9
                  * local34_61_mfb6ddafb0bd46cc9
                  * this.calculatePressure(arg0_mfb6ddafb0bd46cc9, local27_53_mfb6ddafb0bd46cc9, local28_54_mfb6ddafb0bd46cc9, local31_57_mfb6ddafb0bd46cc9);
               if (arg1_mfb6ddafb0bd46cc9 + local36_62_mfb6ddafb0bd46cc9 > 0.0) {
                  this.shouldScheduleFluidUpdate = false;
                  return null;
               }
            }

            boolean local36_66_mfb6ddafb0bd46cc9 = !local23_42_mfb6ddafb0bd46cc9.equals(local28_54_mfb6ddafb0bd46cc9);
            boolean local37_69_mfb6ddafb0bd46cc9 = local34_61_mfb6ddafb0bd46cc9 >= FLOWING_UPDATE_SIMULARITY
               && !local28_54_mfb6ddafb0bd46cc9.equals(local31_57_mfb6ddafb0bd46cc9);
            boolean local38_72_mfb6ddafb0bd46cc9 = local32_58_mfb6ddafb0bd46cc9 >= FLOWING_UPDATE_SIMULARITY
               && !local23_42_mfb6ddafb0bd46cc9.equals(local31_57_mfb6ddafb0bd46cc9);
            if (!local36_66_mfb6ddafb0bd46cc9 && !local37_69_mfb6ddafb0bd46cc9 && !local38_72_mfb6ddafb0bd46cc9) {
               this.shouldScheduleFluidUpdate = local32_58_mfb6ddafb0bd46cc9 >= FLOWING_UPDATE_SIMULARITY
                  && similarity(local11_10_mfb6ddafb0bd46cc9, local14_13_mfb6ddafb0bd46cc9) >= FLOWING_UPDATE_SIMULARITY
                  && !local23_42_mfb6ddafb0bd46cc9.equals(this.getAquiferStatus(local21_17_mfb6ddafb0bd46cc9));
            } else {
               this.shouldScheduleFluidUpdate = true;
            }

            return local26_44_mfb6ddafb0bd46cc9;
         }
      }

      private int gridX(int arg0_m81babdc4bab2f9e6) {
         return Math.floorDiv(arg0_m81babdc4bab2f9e6, 16);
      }

      private Aquifer.FluidStatus getAquiferStatus(long arg0_m18430759b50f0752) {
         int local3_1_m18430759b50f0752 = BlockPos.getX(arg0_m18430759b50f0752);
         int local4_2_m18430759b50f0752 = BlockPos.getY(arg0_m18430759b50f0752);
         int local5_3_m18430759b50f0752 = BlockPos.getZ(arg0_m18430759b50f0752);
         int local6_4_m18430759b50f0752 = this.gridX(local3_1_m18430759b50f0752);
         int local7_5_m18430759b50f0752 = this.gridY(local4_2_m18430759b50f0752);
         int local8_6_m18430759b50f0752 = this.gridZ(local5_3_m18430759b50f0752);
         int local9_7_m18430759b50f0752 = this.getIndex(local6_4_m18430759b50f0752, local7_5_m18430759b50f0752, local8_6_m18430759b50f0752);
         Aquifer.FluidStatus local10_8_m18430759b50f0752 = this.aquiferCache[local9_7_m18430759b50f0752];
         if (local10_8_m18430759b50f0752 != null) {
            return local10_8_m18430759b50f0752;
         }

         Aquifer.FluidStatus local11_10_m18430759b50f0752 = this.computeFluid(
            local3_1_m18430759b50f0752, local4_2_m18430759b50f0752, local5_3_m18430759b50f0752
         );
         this.aquiferCache[local9_7_m18430759b50f0752] = local11_10_m18430759b50f0752;
         return local11_10_m18430759b50f0752;
      }

      NoiseBasedAquifer(
         NoiseChunk arg0_m8cf0f9a16da7492a,
         ChunkPos arg1_m8cf0f9a16da7492a,
         NoiseRouter arg2_m8cf0f9a16da7492a,
         PositionalRandomFactory arg3_m8cf0f9a16da7492a,
         int arg4_m8cf0f9a16da7492a,
         int arg5_m8cf0f9a16da7492a,
         Aquifer.FluidPicker arg6_m8cf0f9a16da7492a
      ) {
         this.noiseChunk = arg0_m8cf0f9a16da7492a;
         this.barrierNoise = arg2_m8cf0f9a16da7492a.barrierNoise();
         this.fluidLevelFloodednessNoise = arg2_m8cf0f9a16da7492a.fluidLevelFloodednessNoise();
         this.fluidLevelSpreadNoise = arg2_m8cf0f9a16da7492a.fluidLevelSpreadNoise();
         this.lavaNoise = arg2_m8cf0f9a16da7492a.lavaNoise();
         this.erosion = arg2_m8cf0f9a16da7492a.erosion();
         this.depth = arg2_m8cf0f9a16da7492a.depth();
         this.positionalRandomFactory = arg3_m8cf0f9a16da7492a;
         this.minGridX = this.gridX(arg1_m8cf0f9a16da7492a.getMinBlockX()) - 1;
         this.globalFluidPicker = arg6_m8cf0f9a16da7492a;
         int local8_1_m8cf0f9a16da7492a = this.gridX(arg1_m8cf0f9a16da7492a.getMaxBlockX()) + 1;
         this.gridSizeX = local8_1_m8cf0f9a16da7492a - this.minGridX + 1;
         this.minGridY = this.gridY(arg4_m8cf0f9a16da7492a) - 1;
         int local9_2_m8cf0f9a16da7492a = this.gridY(arg4_m8cf0f9a16da7492a + arg5_m8cf0f9a16da7492a) + 1;
         int local10_3_m8cf0f9a16da7492a = local9_2_m8cf0f9a16da7492a - this.minGridY + 1;
         this.minGridZ = this.gridZ(arg1_m8cf0f9a16da7492a.getMinBlockZ()) - 1;
         int local11_4_m8cf0f9a16da7492a = this.gridZ(arg1_m8cf0f9a16da7492a.getMaxBlockZ()) + 1;
         this.gridSizeZ = local11_4_m8cf0f9a16da7492a - this.minGridZ + 1;
         int local12_5_m8cf0f9a16da7492a = this.gridSizeX * local10_3_m8cf0f9a16da7492a * this.gridSizeZ;
         this.aquiferCache = new Aquifer.FluidStatus[local12_5_m8cf0f9a16da7492a];
         this.aquiferLocationCache = new long[local12_5_m8cf0f9a16da7492a];
         Arrays.fill(this.aquiferLocationCache, Long.MAX_VALUE);
      }

      private int computeSurfaceLevel(
         int arg0_m7ad607b5087c6d76,
         int arg1_m7ad607b5087c6d76,
         int arg2_m7ad607b5087c6d76,
         Aquifer.FluidStatus arg3_m7ad607b5087c6d76,
         int arg4_m7ad607b5087c6d76,
         boolean arg5_m7ad607b5087c6d76
      ) {
         DensityFunction.SinglePointContext local7_1_m7ad607b5087c6d76 = new DensityFunction.SinglePointContext(
            arg0_m7ad607b5087c6d76, arg1_m7ad607b5087c6d76, arg2_m7ad607b5087c6d76
         );
         double local8_2_m7ad607b5087c6d76;
         double local10_3_m7ad607b5087c6d76;
         if (OverworldBiomeBuilder.isDeepDarkRegion(this.erosion, this.depth, local7_1_m7ad607b5087c6d76)) {
            local8_2_m7ad607b5087c6d76 = -1.0;
            local10_3_m7ad607b5087c6d76 = -1.0;
         } else {
            int local12_5_m7ad607b5087c6d76 = arg4_m7ad607b5087c6d76 + 8 - arg1_m7ad607b5087c6d76;
            int local13_6_m7ad607b5087c6d76 = 64;
            double local14_9_m7ad607b5087c6d76 = arg5_m7ad607b5087c6d76 ? Mth.clampedMap(local12_5_m7ad607b5087c6d76, 0.0, 64.0, 1.0, 0.0) : 0.0;
            double local16_10_m7ad607b5087c6d76 = Mth.clamp(this.fluidLevelFloodednessNoise.compute(local7_1_m7ad607b5087c6d76), -1.0, 1.0);
            double local18_11_m7ad607b5087c6d76 = Mth.map(local14_9_m7ad607b5087c6d76, 1.0, 0.0, -0.3, 0.8);
            double local20_12_m7ad607b5087c6d76 = Mth.map(local14_9_m7ad607b5087c6d76, 1.0, 0.0, -0.8, 0.4);
            local8_2_m7ad607b5087c6d76 = local16_10_m7ad607b5087c6d76 - local20_12_m7ad607b5087c6d76;
            local10_3_m7ad607b5087c6d76 = local16_10_m7ad607b5087c6d76 - local18_11_m7ad607b5087c6d76;
         }

         int local12_15_m7ad607b5087c6d76;
         if (local10_3_m7ad607b5087c6d76 > 0.0) {
            local12_15_m7ad607b5087c6d76 = arg3_m7ad607b5087c6d76.fluidLevel;
         } else if (local8_2_m7ad607b5087c6d76 > 0.0) {
            local12_15_m7ad607b5087c6d76 = this.computeRandomizedFluidSurfaceLevel(
               arg0_m7ad607b5087c6d76, arg1_m7ad607b5087c6d76, arg2_m7ad607b5087c6d76, arg4_m7ad607b5087c6d76
            );
         } else {
            local12_15_m7ad607b5087c6d76 = DimensionType.WAY_BELOW_MIN_Y;
         }

         return local12_15_m7ad607b5087c6d76;
      }

      private static double similarity(int arg0_m558d42ff1e33ab52, int arg1_m558d42ff1e33ab52) {
         double local2_1_m558d42ff1e33ab52 = 25.0;
         return 1.0 - Math.abs(arg1_m558d42ff1e33ab52 - arg0_m558d42ff1e33ab52) / 25.0;
      }

      private int computeRandomizedFluidSurfaceLevel(
         int arg0_m403480b1a7de4cc1, int arg1_m403480b1a7de4cc1, int arg2_m403480b1a7de4cc1, int arg3_m403480b1a7de4cc1
      ) {
         int local5_1_m403480b1a7de4cc1 = 16;
         int local6_2_m403480b1a7de4cc1 = 40;
         int local7_3_m403480b1a7de4cc1 = Math.floorDiv(arg0_m403480b1a7de4cc1, 16);
         int local8_4_m403480b1a7de4cc1 = Math.floorDiv(arg1_m403480b1a7de4cc1, 40);
         int local9_5_m403480b1a7de4cc1 = Math.floorDiv(arg2_m403480b1a7de4cc1, 16);
         int local10_6_m403480b1a7de4cc1 = local8_4_m403480b1a7de4cc1 * 40 + 20;
         int local11_7_m403480b1a7de4cc1 = 10;
         double local12_8_m403480b1a7de4cc1 = this.fluidLevelSpreadNoise
               .compute(new DensityFunction.SinglePointContext(local7_3_m403480b1a7de4cc1, local8_4_m403480b1a7de4cc1, local9_5_m403480b1a7de4cc1))
            * 10.0;
         int local14_9_m403480b1a7de4cc1 = Mth.quantize(local12_8_m403480b1a7de4cc1, 3);
         int local15_10_m403480b1a7de4cc1 = local10_6_m403480b1a7de4cc1 + local14_9_m403480b1a7de4cc1;
         return Math.min(arg3_m403480b1a7de4cc1, local15_10_m403480b1a7de4cc1);
      }

      private int gridZ(int arg0_m060ba105decd31cf) {
         return Math.floorDiv(arg0_m060ba105decd31cf, 16);
      }

      private Aquifer.FluidStatus computeFluid(int arg0_ma9b26dc237bffef0, int arg1_ma9b26dc237bffef0, int arg2_ma9b26dc237bffef0) {
         Aquifer.FluidStatus local4_1_ma9b26dc237bffef0 = this.globalFluidPicker
            .computeFluid(arg0_ma9b26dc237bffef0, arg1_ma9b26dc237bffef0, arg2_ma9b26dc237bffef0);
         int local5_2_ma9b26dc237bffef0 = Integer.MAX_VALUE;
         int local6_3_ma9b26dc237bffef0 = arg1_ma9b26dc237bffef0 + 12;
         int local7_4_ma9b26dc237bffef0 = arg1_ma9b26dc237bffef0 - 12;
         boolean local8_5_ma9b26dc237bffef0 = false;

         for (int[] local12_7_ma9b26dc237bffef0 : SURFACE_SAMPLING_OFFSETS_IN_CHUNKS) {
            int local13_8_ma9b26dc237bffef0 = arg0_ma9b26dc237bffef0 + SectionPos.sectionToBlockCoord(local12_7_ma9b26dc237bffef0[0]);
            int local14_9_ma9b26dc237bffef0 = arg2_ma9b26dc237bffef0 + SectionPos.sectionToBlockCoord(local12_7_ma9b26dc237bffef0[1]);
            int local15_10_ma9b26dc237bffef0 = this.noiseChunk.preliminarySurfaceLevel(local13_8_ma9b26dc237bffef0, local14_9_ma9b26dc237bffef0);
            int local16_11_ma9b26dc237bffef0 = local15_10_ma9b26dc237bffef0 + 8;
            boolean local17_14_ma9b26dc237bffef0 = local12_7_ma9b26dc237bffef0[0] == 0 && local12_7_ma9b26dc237bffef0[1] == 0;
            if (local17_14_ma9b26dc237bffef0 && local7_4_ma9b26dc237bffef0 > local16_11_ma9b26dc237bffef0) {
               return local4_1_ma9b26dc237bffef0;
            }

            boolean local18_18_ma9b26dc237bffef0 = local6_3_ma9b26dc237bffef0 > local16_11_ma9b26dc237bffef0;
            if (local18_18_ma9b26dc237bffef0 || local17_14_ma9b26dc237bffef0) {
               Aquifer.FluidStatus local19_20_ma9b26dc237bffef0 = this.globalFluidPicker
                  .computeFluid(local13_8_ma9b26dc237bffef0, local16_11_ma9b26dc237bffef0, local14_9_ma9b26dc237bffef0);
               if (!local19_20_ma9b26dc237bffef0.at(local16_11_ma9b26dc237bffef0).isAir()) {
                  if (local17_14_ma9b26dc237bffef0) {
                     local8_5_ma9b26dc237bffef0 = true;
                  }

                  if (local18_18_ma9b26dc237bffef0) {
                     return local19_20_ma9b26dc237bffef0;
                  }
               }
            }

            local5_2_ma9b26dc237bffef0 = Math.min(local5_2_ma9b26dc237bffef0, local15_10_ma9b26dc237bffef0);
         }

         int local9_25_ma9b26dc237bffef0 = this.computeSurfaceLevel(
            arg0_ma9b26dc237bffef0,
            arg1_ma9b26dc237bffef0,
            arg2_ma9b26dc237bffef0,
            local4_1_ma9b26dc237bffef0,
            local5_2_ma9b26dc237bffef0,
            local8_5_ma9b26dc237bffef0
         );
         return new Aquifer.FluidStatus(
            local9_25_ma9b26dc237bffef0,
            this.computeFluidType(
               arg0_ma9b26dc237bffef0, arg1_ma9b26dc237bffef0, arg2_ma9b26dc237bffef0, local4_1_ma9b26dc237bffef0, local9_25_ma9b26dc237bffef0
            )
         );
      }

      @Override
      public boolean shouldScheduleFluidUpdate() {
         return this.shouldScheduleFluidUpdate;
      }

      private double calculatePressure(
         DensityFunction.FunctionContext arg0_mf430ef0165b76143,
         MutableDouble arg1_mf430ef0165b76143,
         Aquifer.FluidStatus arg2_mf430ef0165b76143,
         Aquifer.FluidStatus arg3_mf430ef0165b76143
      ) {
         int local5_1_mf430ef0165b76143 = arg0_mf430ef0165b76143.blockY();
         BlockState local6_2_mf430ef0165b76143 = arg2_mf430ef0165b76143.at(local5_1_mf430ef0165b76143);
         BlockState local7_3_mf430ef0165b76143 = arg3_mf430ef0165b76143.at(local5_1_mf430ef0165b76143);
         if ((!local6_2_mf430ef0165b76143.is(Blocks.LAVA) || !local7_3_mf430ef0165b76143.is(Blocks.WATER))
            && (!local6_2_mf430ef0165b76143.is(Blocks.WATER) || !local7_3_mf430ef0165b76143.is(Blocks.LAVA))) {
            int local8_6_mf430ef0165b76143 = Math.abs(arg2_mf430ef0165b76143.fluidLevel - arg3_mf430ef0165b76143.fluidLevel);
            if (local8_6_mf430ef0165b76143 == 0) {
               return 0.0;
            }

            double local9_8_mf430ef0165b76143 = 0.5 * (arg2_mf430ef0165b76143.fluidLevel + arg3_mf430ef0165b76143.fluidLevel);
            double local11_9_mf430ef0165b76143 = local5_1_mf430ef0165b76143 + 0.5 - local9_8_mf430ef0165b76143;
            double local13_10_mf430ef0165b76143 = local8_6_mf430ef0165b76143 / 2.0;
            double local15_11_mf430ef0165b76143 = 0.0;
            double local17_12_mf430ef0165b76143 = 2.5;
            double local19_13_mf430ef0165b76143 = 1.5;
            double local21_14_mf430ef0165b76143 = 3.0;
            double local23_15_mf430ef0165b76143 = 10.0;
            double local25_16_mf430ef0165b76143 = 3.0;
            double local27_17_mf430ef0165b76143 = local13_10_mf430ef0165b76143 - Math.abs(local11_9_mf430ef0165b76143);
            double local29_19_mf430ef0165b76143;
            if (local11_9_mf430ef0165b76143 > 0.0) {
               double local31_18_mf430ef0165b76143 = 0.0 + local27_17_mf430ef0165b76143;
               if (local31_18_mf430ef0165b76143 > 0.0) {
                  local29_19_mf430ef0165b76143 = local31_18_mf430ef0165b76143 / 1.5;
               } else {
                  local29_19_mf430ef0165b76143 = local31_18_mf430ef0165b76143 / 2.5;
               }
            } else {
               double local31_23_mf430ef0165b76143 = 3.0 + local27_17_mf430ef0165b76143;
               if (local31_23_mf430ef0165b76143 > 0.0) {
                  local29_19_mf430ef0165b76143 = local31_23_mf430ef0165b76143 / 3.0;
               } else {
                  local29_19_mf430ef0165b76143 = local31_23_mf430ef0165b76143 / 10.0;
               }
            }

            double local31_27_mf430ef0165b76143 = 2.0;
            double local33_30_mf430ef0165b76143;
            if (!(local29_19_mf430ef0165b76143 < -2.0) && !(local29_19_mf430ef0165b76143 > 2.0)) {
               double local35_28_mf430ef0165b76143 = arg1_mf430ef0165b76143.getValue();
               if (Double.isNaN(local35_28_mf430ef0165b76143)) {
                  double local37_29_mf430ef0165b76143 = this.barrierNoise.compute(arg0_mf430ef0165b76143);
                  arg1_mf430ef0165b76143.setValue(local37_29_mf430ef0165b76143);
                  local33_30_mf430ef0165b76143 = local37_29_mf430ef0165b76143;
               } else {
                  local33_30_mf430ef0165b76143 = local35_28_mf430ef0165b76143;
               }
            } else {
               local33_30_mf430ef0165b76143 = 0.0;
            }

            return 2.0 * (local33_30_mf430ef0165b76143 + local29_19_mf430ef0165b76143);
         } else {
            return 2.0;
         }
      }

      private BlockState computeFluidType(
         int arg0_md4d2104d8c8b51b9,
         int arg1_md4d2104d8c8b51b9,
         int arg2_md4d2104d8c8b51b9,
         Aquifer.FluidStatus arg3_md4d2104d8c8b51b9,
         int arg4_md4d2104d8c8b51b9
      ) {
         BlockState local6_1_md4d2104d8c8b51b9 = arg3_md4d2104d8c8b51b9.fluidType;
         if (arg4_md4d2104d8c8b51b9 <= -10
            && arg4_md4d2104d8c8b51b9 != DimensionType.WAY_BELOW_MIN_Y
            && arg3_md4d2104d8c8b51b9.fluidType != Blocks.LAVA.defaultBlockState()) {
            int local7_2_md4d2104d8c8b51b9 = 64;
            int local8_3_md4d2104d8c8b51b9 = 40;
            int local9_4_md4d2104d8c8b51b9 = Math.floorDiv(arg0_md4d2104d8c8b51b9, 64);
            int local10_5_md4d2104d8c8b51b9 = Math.floorDiv(arg1_md4d2104d8c8b51b9, 40);
            int local11_6_md4d2104d8c8b51b9 = Math.floorDiv(arg2_md4d2104d8c8b51b9, 64);
            double local12_7_md4d2104d8c8b51b9 = this.lavaNoise
               .compute(new DensityFunction.SinglePointContext(local9_4_md4d2104d8c8b51b9, local10_5_md4d2104d8c8b51b9, local11_6_md4d2104d8c8b51b9));
            if (Math.abs(local12_7_md4d2104d8c8b51b9) > 0.3) {
               local6_1_md4d2104d8c8b51b9 = Blocks.LAVA.defaultBlockState();
            }
         }

         return local6_1_md4d2104d8c8b51b9;
      }

      private int gridY(int arg0_m54e1d36447251232) {
         return Math.floorDiv(arg0_m54e1d36447251232, 12);
      }
   }
}
