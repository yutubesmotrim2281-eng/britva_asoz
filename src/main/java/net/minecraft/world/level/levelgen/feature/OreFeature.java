package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class OreFeature extends Feature<OreConfiguration> {
   @Override
   public boolean place(FeaturePlaceContext<OreConfiguration> arg0_m708c253e5555fb28) {
      RandomSource local2_1_m708c253e5555fb28 = arg0_m708c253e5555fb28.random();
      BlockPos local3_2_m708c253e5555fb28 = arg0_m708c253e5555fb28.origin();
      WorldGenLevel local4_3_m708c253e5555fb28 = arg0_m708c253e5555fb28.level();
      OreConfiguration local5_4_m708c253e5555fb28 = arg0_m708c253e5555fb28.config();
      float local6_5_m708c253e5555fb28 = local2_1_m708c253e5555fb28.nextFloat() * (float) Math.PI;
      float local7_6_m708c253e5555fb28 = local5_4_m708c253e5555fb28.size / 8.0F;
      int local8_7_m708c253e5555fb28 = Mth.ceil((local5_4_m708c253e5555fb28.size / 16.0F * 2.0F + 1.0F) / 2.0F);
      double local9_8_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getX() + Math.sin(local6_5_m708c253e5555fb28) * local7_6_m708c253e5555fb28;
      double local11_9_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getX() - Math.sin(local6_5_m708c253e5555fb28) * local7_6_m708c253e5555fb28;
      double local13_10_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getZ() + Math.cos(local6_5_m708c253e5555fb28) * local7_6_m708c253e5555fb28;
      double local15_11_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getZ() - Math.cos(local6_5_m708c253e5555fb28) * local7_6_m708c253e5555fb28;
      int local17_12_m708c253e5555fb28 = 2;
      double local18_13_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getY() + local2_1_m708c253e5555fb28.nextInt(3) - 2;
      double local20_14_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getY() + local2_1_m708c253e5555fb28.nextInt(3) - 2;
      int local22_15_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getX() - Mth.ceil(local7_6_m708c253e5555fb28) - local8_7_m708c253e5555fb28;
      int local23_16_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getY() - 2 - local8_7_m708c253e5555fb28;
      int local24_17_m708c253e5555fb28 = local3_2_m708c253e5555fb28.getZ() - Mth.ceil(local7_6_m708c253e5555fb28) - local8_7_m708c253e5555fb28;
      int local25_18_m708c253e5555fb28 = 2 * (Mth.ceil(local7_6_m708c253e5555fb28) + local8_7_m708c253e5555fb28);
      int local26_19_m708c253e5555fb28 = 2 * (2 + local8_7_m708c253e5555fb28);

      for (int local27_20_m708c253e5555fb28 = local22_15_m708c253e5555fb28;
         local27_20_m708c253e5555fb28 <= local22_15_m708c253e5555fb28 + local25_18_m708c253e5555fb28;
         local27_20_m708c253e5555fb28++
      ) {
         for (int local28_21_m708c253e5555fb28 = local24_17_m708c253e5555fb28;
            local28_21_m708c253e5555fb28 <= local24_17_m708c253e5555fb28 + local25_18_m708c253e5555fb28;
            local28_21_m708c253e5555fb28++
         ) {
            if (local23_16_m708c253e5555fb28
               <= local4_3_m708c253e5555fb28.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, local27_20_m708c253e5555fb28, local28_21_m708c253e5555fb28)) {
               return this.doPlace(
                  local4_3_m708c253e5555fb28,
                  local2_1_m708c253e5555fb28,
                  local5_4_m708c253e5555fb28,
                  local9_8_m708c253e5555fb28,
                  local11_9_m708c253e5555fb28,
                  local13_10_m708c253e5555fb28,
                  local15_11_m708c253e5555fb28,
                  local18_13_m708c253e5555fb28,
                  local20_14_m708c253e5555fb28,
                  local22_15_m708c253e5555fb28,
                  local23_16_m708c253e5555fb28,
                  local24_17_m708c253e5555fb28,
                  local25_18_m708c253e5555fb28,
                  local26_19_m708c253e5555fb28
               );
            }
         }
      }

      return false;
   }

   protected boolean doPlace(
      WorldGenLevel arg0_m8b9744716e8c7838,
      RandomSource arg1_m8b9744716e8c7838,
      OreConfiguration arg2_m8b9744716e8c7838,
      double arg3_m8b9744716e8c7838,
      double arg4_m8b9744716e8c7838,
      double arg5_m8b9744716e8c7838,
      double arg6_m8b9744716e8c7838,
      double arg7_m8b9744716e8c7838,
      double arg8_m8b9744716e8c7838,
      int arg9_m8b9744716e8c7838,
      int arg10_m8b9744716e8c7838,
      int arg11_m8b9744716e8c7838,
      int arg12_m8b9744716e8c7838,
      int arg13_m8b9744716e8c7838
   ) {
      int local21_1_m8b9744716e8c7838 = 0;
      BitSet local22_2_m8b9744716e8c7838 = new BitSet(arg12_m8b9744716e8c7838 * arg13_m8b9744716e8c7838 * arg12_m8b9744716e8c7838);
      BlockPos.MutableBlockPos local23_3_m8b9744716e8c7838 = new BlockPos.MutableBlockPos();
      int local24_4_m8b9744716e8c7838 = arg2_m8b9744716e8c7838.size;
      double[] local25_5_m8b9744716e8c7838 = new double[local24_4_m8b9744716e8c7838 * 4];

      for (int local26_6_m8b9744716e8c7838 = 0; local26_6_m8b9744716e8c7838 < local24_4_m8b9744716e8c7838; local26_6_m8b9744716e8c7838++) {
         float local27_7_m8b9744716e8c7838 = (float)local26_6_m8b9744716e8c7838 / local24_4_m8b9744716e8c7838;
         double local28_8_m8b9744716e8c7838 = Mth.lerp(local27_7_m8b9744716e8c7838, arg3_m8b9744716e8c7838, arg4_m8b9744716e8c7838);
         double local30_9_m8b9744716e8c7838 = Mth.lerp(local27_7_m8b9744716e8c7838, arg7_m8b9744716e8c7838, arg8_m8b9744716e8c7838);
         double local32_10_m8b9744716e8c7838 = Mth.lerp(local27_7_m8b9744716e8c7838, arg5_m8b9744716e8c7838, arg6_m8b9744716e8c7838);
         double local34_11_m8b9744716e8c7838 = arg1_m8b9744716e8c7838.nextDouble() * local24_4_m8b9744716e8c7838 / 16.0;
         double local36_12_m8b9744716e8c7838 = ((Mth.sin((float) Math.PI * local27_7_m8b9744716e8c7838) + 1.0F) * local34_11_m8b9744716e8c7838 + 1.0) / 2.0;
         local25_5_m8b9744716e8c7838[local26_6_m8b9744716e8c7838 * 4 + 0] = local28_8_m8b9744716e8c7838;
         local25_5_m8b9744716e8c7838[local26_6_m8b9744716e8c7838 * 4 + 1] = local30_9_m8b9744716e8c7838;
         local25_5_m8b9744716e8c7838[local26_6_m8b9744716e8c7838 * 4 + 2] = local32_10_m8b9744716e8c7838;
         local25_5_m8b9744716e8c7838[local26_6_m8b9744716e8c7838 * 4 + 3] = local36_12_m8b9744716e8c7838;
      }

      for (int local26_15_m8b9744716e8c7838 = 0; local26_15_m8b9744716e8c7838 < local24_4_m8b9744716e8c7838 - 1; local26_15_m8b9744716e8c7838++) {
         if (!(local25_5_m8b9744716e8c7838[local26_15_m8b9744716e8c7838 * 4 + 3] <= 0.0)) {
            for (int local27_16_m8b9744716e8c7838 = local26_15_m8b9744716e8c7838 + 1;
               local27_16_m8b9744716e8c7838 < local24_4_m8b9744716e8c7838;
               local27_16_m8b9744716e8c7838++
            ) {
               if (!(local25_5_m8b9744716e8c7838[local27_16_m8b9744716e8c7838 * 4 + 3] <= 0.0)) {
                  double local28_17_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local26_15_m8b9744716e8c7838 * 4 + 0]
                     - local25_5_m8b9744716e8c7838[local27_16_m8b9744716e8c7838 * 4 + 0];
                  double local30_18_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local26_15_m8b9744716e8c7838 * 4 + 1]
                     - local25_5_m8b9744716e8c7838[local27_16_m8b9744716e8c7838 * 4 + 1];
                  double local32_19_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local26_15_m8b9744716e8c7838 * 4 + 2]
                     - local25_5_m8b9744716e8c7838[local27_16_m8b9744716e8c7838 * 4 + 2];
                  double local34_20_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local26_15_m8b9744716e8c7838 * 4 + 3]
                     - local25_5_m8b9744716e8c7838[local27_16_m8b9744716e8c7838 * 4 + 3];
                  if (local34_20_m8b9744716e8c7838 * local34_20_m8b9744716e8c7838
                     > local28_17_m8b9744716e8c7838 * local28_17_m8b9744716e8c7838
                        + local30_18_m8b9744716e8c7838 * local30_18_m8b9744716e8c7838
                        + local32_19_m8b9744716e8c7838 * local32_19_m8b9744716e8c7838) {
                     if (local34_20_m8b9744716e8c7838 > 0.0) {
                        local25_5_m8b9744716e8c7838[local27_16_m8b9744716e8c7838 * 4 + 3] = -1.0;
                     } else {
                        local25_5_m8b9744716e8c7838[local26_15_m8b9744716e8c7838 * 4 + 3] = -1.0;
                     }
                  }
               }
            }
         }
      }

      try (BulkSectionAccess local26_25_m8b9744716e8c7838 = new BulkSectionAccess(arg0_m8b9744716e8c7838)) {
         for (int local27_26_m8b9744716e8c7838 = 0; local27_26_m8b9744716e8c7838 < local24_4_m8b9744716e8c7838; local27_26_m8b9744716e8c7838++) {
            double local28_27_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local27_26_m8b9744716e8c7838 * 4 + 3];
            if (!(local28_27_m8b9744716e8c7838 < 0.0)) {
               double local30_28_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local27_26_m8b9744716e8c7838 * 4 + 0];
               double local32_29_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local27_26_m8b9744716e8c7838 * 4 + 1];
               double local34_30_m8b9744716e8c7838 = local25_5_m8b9744716e8c7838[local27_26_m8b9744716e8c7838 * 4 + 2];
               int local36_31_m8b9744716e8c7838 = Math.max(Mth.floor(local30_28_m8b9744716e8c7838 - local28_27_m8b9744716e8c7838), arg9_m8b9744716e8c7838);
               int local37_32_m8b9744716e8c7838 = Math.max(Mth.floor(local32_29_m8b9744716e8c7838 - local28_27_m8b9744716e8c7838), arg10_m8b9744716e8c7838);
               int local38_33_m8b9744716e8c7838 = Math.max(Mth.floor(local34_30_m8b9744716e8c7838 - local28_27_m8b9744716e8c7838), arg11_m8b9744716e8c7838);
               int local39_34_m8b9744716e8c7838 = Math.max(Mth.floor(local30_28_m8b9744716e8c7838 + local28_27_m8b9744716e8c7838), local36_31_m8b9744716e8c7838);
               int local40_35_m8b9744716e8c7838 = Math.max(Mth.floor(local32_29_m8b9744716e8c7838 + local28_27_m8b9744716e8c7838), local37_32_m8b9744716e8c7838);
               int local41_36_m8b9744716e8c7838 = Math.max(Mth.floor(local34_30_m8b9744716e8c7838 + local28_27_m8b9744716e8c7838), local38_33_m8b9744716e8c7838);

               for (int local42_37_m8b9744716e8c7838 = local36_31_m8b9744716e8c7838;
                  local42_37_m8b9744716e8c7838 <= local39_34_m8b9744716e8c7838;
                  local42_37_m8b9744716e8c7838++
               ) {
                  double local43_38_m8b9744716e8c7838 = (local42_37_m8b9744716e8c7838 + 0.5 - local30_28_m8b9744716e8c7838) / local28_27_m8b9744716e8c7838;
                  if (local43_38_m8b9744716e8c7838 * local43_38_m8b9744716e8c7838 < 1.0) {
                     for (int local45_39_m8b9744716e8c7838 = local37_32_m8b9744716e8c7838;
                        local45_39_m8b9744716e8c7838 <= local40_35_m8b9744716e8c7838;
                        local45_39_m8b9744716e8c7838++
                     ) {
                        double local46_40_m8b9744716e8c7838 = (local45_39_m8b9744716e8c7838 + 0.5 - local32_29_m8b9744716e8c7838)
                           / local28_27_m8b9744716e8c7838;
                        if (local43_38_m8b9744716e8c7838 * local43_38_m8b9744716e8c7838 + local46_40_m8b9744716e8c7838 * local46_40_m8b9744716e8c7838 < 1.0) {
                           for (int local48_41_m8b9744716e8c7838 = local38_33_m8b9744716e8c7838;
                              local48_41_m8b9744716e8c7838 <= local41_36_m8b9744716e8c7838;
                              local48_41_m8b9744716e8c7838++
                           ) {
                              double local49_42_m8b9744716e8c7838 = (local48_41_m8b9744716e8c7838 + 0.5 - local34_30_m8b9744716e8c7838)
                                 / local28_27_m8b9744716e8c7838;
                              if (local43_38_m8b9744716e8c7838 * local43_38_m8b9744716e8c7838
                                       + local46_40_m8b9744716e8c7838 * local46_40_m8b9744716e8c7838
                                       + local49_42_m8b9744716e8c7838 * local49_42_m8b9744716e8c7838
                                    < 1.0
                                 && !arg0_m8b9744716e8c7838.isOutsideBuildHeight(local45_39_m8b9744716e8c7838)) {
                                 int local51_43_m8b9744716e8c7838 = local42_37_m8b9744716e8c7838
                                    - arg9_m8b9744716e8c7838
                                    + (local45_39_m8b9744716e8c7838 - arg10_m8b9744716e8c7838) * arg12_m8b9744716e8c7838
                                    + (local48_41_m8b9744716e8c7838 - arg11_m8b9744716e8c7838) * arg12_m8b9744716e8c7838 * arg13_m8b9744716e8c7838;
                                 if (!local22_2_m8b9744716e8c7838.get(local51_43_m8b9744716e8c7838)) {
                                    local22_2_m8b9744716e8c7838.set(local51_43_m8b9744716e8c7838);
                                    local23_3_m8b9744716e8c7838.set(local42_37_m8b9744716e8c7838, local45_39_m8b9744716e8c7838, local48_41_m8b9744716e8c7838);
                                    if (arg0_m8b9744716e8c7838.ensureCanWrite(local23_3_m8b9744716e8c7838)) {
                                       LevelChunkSection local52_44_m8b9744716e8c7838 = local26_25_m8b9744716e8c7838.getSection(local23_3_m8b9744716e8c7838);
                                       if (local52_44_m8b9744716e8c7838 != null) {
                                          int local53_45_m8b9744716e8c7838 = SectionPos.sectionRelative(local42_37_m8b9744716e8c7838);
                                          int local54_46_m8b9744716e8c7838 = SectionPos.sectionRelative(local45_39_m8b9744716e8c7838);
                                          int local55_47_m8b9744716e8c7838 = SectionPos.sectionRelative(local48_41_m8b9744716e8c7838);
                                          BlockState local56_48_m8b9744716e8c7838 = local52_44_m8b9744716e8c7838.getBlockState(
                                             local53_45_m8b9744716e8c7838, local54_46_m8b9744716e8c7838, local55_47_m8b9744716e8c7838
                                          );

                                          for (OreConfiguration.TargetBlockState local58_50_m8b9744716e8c7838 : arg2_m8b9744716e8c7838.targetStates) {
                                             if (canPlaceOre(
                                                local56_48_m8b9744716e8c7838,
                                                local26_25_m8b9744716e8c7838::getBlockState,
                                                arg1_m8b9744716e8c7838,
                                                arg2_m8b9744716e8c7838,
                                                local58_50_m8b9744716e8c7838,
                                                local23_3_m8b9744716e8c7838
                                             )) {
                                                local52_44_m8b9744716e8c7838.setBlockState(
                                                   local53_45_m8b9744716e8c7838,
                                                   local54_46_m8b9744716e8c7838,
                                                   local55_47_m8b9744716e8c7838,
                                                   local58_50_m8b9744716e8c7838.state,
                                                   false
                                                );
                                                local21_1_m8b9744716e8c7838++;
                                                break;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return local21_1_m8b9744716e8c7838 > 0;
   }

   public static boolean canPlaceOre(
      BlockState arg0_m291fc38fb1e9b14e,
      Function<BlockPos, BlockState> arg1_m291fc38fb1e9b14e,
      RandomSource arg2_m291fc38fb1e9b14e,
      OreConfiguration arg3_m291fc38fb1e9b14e,
      OreConfiguration.TargetBlockState arg4_m291fc38fb1e9b14e,
      BlockPos.MutableBlockPos arg5_m291fc38fb1e9b14e
   ) {
      if (!arg4_m291fc38fb1e9b14e.target.test(arg0_m291fc38fb1e9b14e, arg2_m291fc38fb1e9b14e)) {
         return false;
      } else {
         return shouldSkipAirCheck(arg2_m291fc38fb1e9b14e, arg3_m291fc38fb1e9b14e.discardChanceOnAirExposure)
            ? true
            : !isAdjacentToAir(arg1_m291fc38fb1e9b14e, arg5_m291fc38fb1e9b14e);
      }
   }

   public OreFeature(Codec<OreConfiguration> arg0_m33a02ec7f2e9f702) {
      super(arg0_m33a02ec7f2e9f702);
   }

   protected static boolean shouldSkipAirCheck(RandomSource arg0_m0ae88dfe414687fa, float arg1_m0ae88dfe414687fa) {
      if (arg1_m0ae88dfe414687fa <= 0.0F) {
         return true;
      } else {
         return arg1_m0ae88dfe414687fa >= 1.0F ? false : arg0_m0ae88dfe414687fa.nextFloat() >= arg1_m0ae88dfe414687fa;
      }
   }
}
