package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;

public class VegetationPatchFeature extends Feature<VegetationPatchConfiguration> {
   protected boolean placeGround(
      WorldGenLevel arg0_m16abe7f66bc94db1,
      VegetationPatchConfiguration arg1_m16abe7f66bc94db1,
      Predicate<BlockState> arg2_m16abe7f66bc94db1,
      RandomSource arg3_m16abe7f66bc94db1,
      BlockPos.MutableBlockPos arg4_m16abe7f66bc94db1,
      int arg5_m16abe7f66bc94db1
   ) {
      for (int local7_1_m16abe7f66bc94db1 = 0; local7_1_m16abe7f66bc94db1 < arg5_m16abe7f66bc94db1; local7_1_m16abe7f66bc94db1++) {
         BlockState local8_2_m16abe7f66bc94db1 = arg1_m16abe7f66bc94db1.groundState.getState(arg3_m16abe7f66bc94db1, arg4_m16abe7f66bc94db1);
         BlockState local9_3_m16abe7f66bc94db1 = arg0_m16abe7f66bc94db1.getBlockState(arg4_m16abe7f66bc94db1);
         if (!local8_2_m16abe7f66bc94db1.is(local9_3_m16abe7f66bc94db1.getBlock())) {
            if (!arg2_m16abe7f66bc94db1.test(local9_3_m16abe7f66bc94db1)) {
               return local7_1_m16abe7f66bc94db1 != 0;
            }

            arg0_m16abe7f66bc94db1.setBlock(arg4_m16abe7f66bc94db1, local8_2_m16abe7f66bc94db1, 2);
            arg4_m16abe7f66bc94db1.move(arg1_m16abe7f66bc94db1.surface.getDirection());
         }
      }

      return true;
   }

   protected Set<BlockPos> placeGroundPatch(
      WorldGenLevel arg0_m43b8e72c953e66a1,
      VegetationPatchConfiguration arg1_m43b8e72c953e66a1,
      RandomSource arg2_m43b8e72c953e66a1,
      BlockPos arg3_m43b8e72c953e66a1,
      Predicate<BlockState> arg4_m43b8e72c953e66a1,
      int arg5_m43b8e72c953e66a1,
      int arg6_m43b8e72c953e66a1
   ) {
      BlockPos.MutableBlockPos local8_1_m43b8e72c953e66a1 = arg3_m43b8e72c953e66a1.mutable();
      BlockPos.MutableBlockPos local9_2_m43b8e72c953e66a1 = local8_1_m43b8e72c953e66a1.mutable();
      Direction local10_3_m43b8e72c953e66a1 = arg1_m43b8e72c953e66a1.surface.getDirection();
      Direction local11_4_m43b8e72c953e66a1 = local10_3_m43b8e72c953e66a1.getOpposite();
      Set<BlockPos> local12_5_m43b8e72c953e66a1 = new HashSet<>();

      for (int local13_6_m43b8e72c953e66a1 = -arg5_m43b8e72c953e66a1; local13_6_m43b8e72c953e66a1 <= arg5_m43b8e72c953e66a1; local13_6_m43b8e72c953e66a1++) {
         boolean local14_10_m43b8e72c953e66a1 = local13_6_m43b8e72c953e66a1 == -arg5_m43b8e72c953e66a1 || local13_6_m43b8e72c953e66a1 == arg5_m43b8e72c953e66a1;

         for (int local15_11_m43b8e72c953e66a1 = -arg6_m43b8e72c953e66a1;
            local15_11_m43b8e72c953e66a1 <= arg6_m43b8e72c953e66a1;
            local15_11_m43b8e72c953e66a1++
         ) {
            boolean local16_15_m43b8e72c953e66a1 = local15_11_m43b8e72c953e66a1 == -arg6_m43b8e72c953e66a1
               || local15_11_m43b8e72c953e66a1 == arg6_m43b8e72c953e66a1;
            boolean local17_19_m43b8e72c953e66a1 = local14_10_m43b8e72c953e66a1 || local16_15_m43b8e72c953e66a1;
            boolean local18_22_m43b8e72c953e66a1 = local14_10_m43b8e72c953e66a1 && local16_15_m43b8e72c953e66a1;
            boolean local19_25_m43b8e72c953e66a1 = local17_19_m43b8e72c953e66a1 && !local18_22_m43b8e72c953e66a1;
            if (!local18_22_m43b8e72c953e66a1
               && (
                  !local19_25_m43b8e72c953e66a1
                     || arg1_m43b8e72c953e66a1.extraEdgeColumnChance != 0.0F
                        && !(arg2_m43b8e72c953e66a1.nextFloat() > arg1_m43b8e72c953e66a1.extraEdgeColumnChance)
               )) {
               local8_1_m43b8e72c953e66a1.setWithOffset(arg3_m43b8e72c953e66a1, local13_6_m43b8e72c953e66a1, 0, local15_11_m43b8e72c953e66a1);

               for (int local20_27_m43b8e72c953e66a1 = 0;
                  arg0_m43b8e72c953e66a1.isStateAtPosition(local8_1_m43b8e72c953e66a1, BlockBehaviour.BlockStateBase::isAir)
                     && local20_27_m43b8e72c953e66a1 < arg1_m43b8e72c953e66a1.verticalRange;
                  local20_27_m43b8e72c953e66a1++
               ) {
                  local8_1_m43b8e72c953e66a1.move(local10_3_m43b8e72c953e66a1);
               }

               for (int local20_29_m43b8e72c953e66a1 = 0;
                  arg0_m43b8e72c953e66a1.isStateAtPosition(local8_1_m43b8e72c953e66a1, arg0_m034df31a8ad29189 -> !arg0_m034df31a8ad29189.isAir())
                     && local20_29_m43b8e72c953e66a1 < arg1_m43b8e72c953e66a1.verticalRange;
                  local20_29_m43b8e72c953e66a1++
               ) {
                  local8_1_m43b8e72c953e66a1.move(local11_4_m43b8e72c953e66a1);
               }

               local9_2_m43b8e72c953e66a1.setWithOffset(local8_1_m43b8e72c953e66a1, arg1_m43b8e72c953e66a1.surface.getDirection());
               BlockState local20_31_m43b8e72c953e66a1 = arg0_m43b8e72c953e66a1.getBlockState(local9_2_m43b8e72c953e66a1);
               if (arg0_m43b8e72c953e66a1.isEmptyBlock(local8_1_m43b8e72c953e66a1)
                  && local20_31_m43b8e72c953e66a1.isFaceSturdy(
                     arg0_m43b8e72c953e66a1, local9_2_m43b8e72c953e66a1, arg1_m43b8e72c953e66a1.surface.getDirection().getOpposite()
                  )) {
                  int local21_34_m43b8e72c953e66a1 = arg1_m43b8e72c953e66a1.depth.sample(arg2_m43b8e72c953e66a1)
                     + (
                        arg1_m43b8e72c953e66a1.extraBottomBlockChance > 0.0F
                              && arg2_m43b8e72c953e66a1.nextFloat() < arg1_m43b8e72c953e66a1.extraBottomBlockChance
                           ? 1
                           : 0
                     );
                  BlockPos local22_35_m43b8e72c953e66a1 = local9_2_m43b8e72c953e66a1.immutable();
                  boolean local23_36_m43b8e72c953e66a1 = this.placeGround(
                     arg0_m43b8e72c953e66a1,
                     arg1_m43b8e72c953e66a1,
                     arg4_m43b8e72c953e66a1,
                     arg2_m43b8e72c953e66a1,
                     local9_2_m43b8e72c953e66a1,
                     local21_34_m43b8e72c953e66a1
                  );
                  if (local23_36_m43b8e72c953e66a1) {
                     local12_5_m43b8e72c953e66a1.add(local22_35_m43b8e72c953e66a1);
                  }
               }
            }
         }
      }

      return local12_5_m43b8e72c953e66a1;
   }

   protected void distributeVegetation(
      FeaturePlaceContext<VegetationPatchConfiguration> arg0_m4b0e86e82c4e7990,
      WorldGenLevel arg1_m4b0e86e82c4e7990,
      VegetationPatchConfiguration arg2_m4b0e86e82c4e7990,
      RandomSource arg3_m4b0e86e82c4e7990,
      Set<BlockPos> arg4_m4b0e86e82c4e7990,
      int arg5_m4b0e86e82c4e7990,
      int arg6_m4b0e86e82c4e7990
   ) {
      for (BlockPos local9_2_m4b0e86e82c4e7990 : arg4_m4b0e86e82c4e7990) {
         if (arg2_m4b0e86e82c4e7990.vegetationChance > 0.0F && arg3_m4b0e86e82c4e7990.nextFloat() < arg2_m4b0e86e82c4e7990.vegetationChance) {
            this.placeVegetation(
               arg1_m4b0e86e82c4e7990, arg2_m4b0e86e82c4e7990, arg0_m4b0e86e82c4e7990.chunkGenerator(), arg3_m4b0e86e82c4e7990, local9_2_m4b0e86e82c4e7990
            );
         }
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<VegetationPatchConfiguration> arg0_m9fd6c22894518286) {
      WorldGenLevel local2_1_m9fd6c22894518286 = arg0_m9fd6c22894518286.level();
      VegetationPatchConfiguration local3_2_m9fd6c22894518286 = arg0_m9fd6c22894518286.config();
      RandomSource local4_3_m9fd6c22894518286 = arg0_m9fd6c22894518286.random();
      BlockPos local5_4_m9fd6c22894518286 = arg0_m9fd6c22894518286.origin();
      Predicate<BlockState> local6_5_m9fd6c22894518286 = arg1_m22f01a608f05e9a9 -> arg1_m22f01a608f05e9a9.is(local3_2_m9fd6c22894518286.replaceable);
      int local7_6_m9fd6c22894518286 = local3_2_m9fd6c22894518286.xzRadius.sample(local4_3_m9fd6c22894518286) + 1;
      int local8_7_m9fd6c22894518286 = local3_2_m9fd6c22894518286.xzRadius.sample(local4_3_m9fd6c22894518286) + 1;
      Set<BlockPos> local9_8_m9fd6c22894518286 = this.placeGroundPatch(
         local2_1_m9fd6c22894518286,
         local3_2_m9fd6c22894518286,
         local4_3_m9fd6c22894518286,
         local5_4_m9fd6c22894518286,
         local6_5_m9fd6c22894518286,
         local7_6_m9fd6c22894518286,
         local8_7_m9fd6c22894518286
      );
      this.distributeVegetation(
         arg0_m9fd6c22894518286,
         local2_1_m9fd6c22894518286,
         local3_2_m9fd6c22894518286,
         local4_3_m9fd6c22894518286,
         local9_8_m9fd6c22894518286,
         local7_6_m9fd6c22894518286,
         local8_7_m9fd6c22894518286
      );
      return !local9_8_m9fd6c22894518286.isEmpty();
   }

   public VegetationPatchFeature(Codec<VegetationPatchConfiguration> arg0_m4e88dd62b2217035) {
      super(arg0_m4e88dd62b2217035);
   }

   protected boolean placeVegetation(
      WorldGenLevel arg0_m0ff94d4204002356,
      VegetationPatchConfiguration arg1_m0ff94d4204002356,
      ChunkGenerator arg2_m0ff94d4204002356,
      RandomSource arg3_m0ff94d4204002356,
      BlockPos arg4_m0ff94d4204002356
   ) {
      return arg1_m0ff94d4204002356.vegetationFeature
         .value()
         .place(
            arg0_m0ff94d4204002356,
            arg2_m0ff94d4204002356,
            arg3_m0ff94d4204002356,
            arg4_m0ff94d4204002356.relative(arg1_m0ff94d4204002356.surface.getDirection().getOpposite())
         );
   }
}
