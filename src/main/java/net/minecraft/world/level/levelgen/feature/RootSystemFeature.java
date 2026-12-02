package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.RootSystemConfiguration;

public class RootSystemFeature extends Feature<RootSystemConfiguration> {
   private static boolean spaceForTree(WorldGenLevel arg0_m948d859ac3019a4c, RootSystemConfiguration arg1_m948d859ac3019a4c, BlockPos arg2_m948d859ac3019a4c) {
      BlockPos.MutableBlockPos local3_1_m948d859ac3019a4c = arg2_m948d859ac3019a4c.mutable();

      for (int local4_2_m948d859ac3019a4c = 1; local4_2_m948d859ac3019a4c <= arg1_m948d859ac3019a4c.requiredVerticalSpaceForTree; local4_2_m948d859ac3019a4c++) {
         local3_1_m948d859ac3019a4c.move(Direction.UP);
         BlockState local5_3_m948d859ac3019a4c = arg0_m948d859ac3019a4c.getBlockState(local3_1_m948d859ac3019a4c);
         if (!isAllowedTreeSpace(local5_3_m948d859ac3019a4c, local4_2_m948d859ac3019a4c, arg1_m948d859ac3019a4c.allowedVerticalWaterForTree)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean place(FeaturePlaceContext<RootSystemConfiguration> arg0_m46ee75761aed9e5c) {
      WorldGenLevel local2_1_m46ee75761aed9e5c = arg0_m46ee75761aed9e5c.level();
      BlockPos local3_2_m46ee75761aed9e5c = arg0_m46ee75761aed9e5c.origin();
      if (!local2_1_m46ee75761aed9e5c.getBlockState(local3_2_m46ee75761aed9e5c).isAir()) {
         return false;
      }

      RandomSource local4_4_m46ee75761aed9e5c = arg0_m46ee75761aed9e5c.random();
      BlockPos local5_5_m46ee75761aed9e5c = arg0_m46ee75761aed9e5c.origin();
      RootSystemConfiguration local6_6_m46ee75761aed9e5c = arg0_m46ee75761aed9e5c.config();
      BlockPos.MutableBlockPos local7_7_m46ee75761aed9e5c = local5_5_m46ee75761aed9e5c.mutable();
      if (placeDirtAndTree(
         local2_1_m46ee75761aed9e5c,
         arg0_m46ee75761aed9e5c.chunkGenerator(),
         local6_6_m46ee75761aed9e5c,
         local4_4_m46ee75761aed9e5c,
         local7_7_m46ee75761aed9e5c,
         local5_5_m46ee75761aed9e5c
      )) {
         placeRoots(local2_1_m46ee75761aed9e5c, local6_6_m46ee75761aed9e5c, local4_4_m46ee75761aed9e5c, local5_5_m46ee75761aed9e5c, local7_7_m46ee75761aed9e5c);
      }

      return true;
   }

   public RootSystemFeature(Codec<RootSystemConfiguration> arg0_m170e6b132c8a3a05) {
      super(arg0_m170e6b132c8a3a05);
   }

   private static boolean placeDirtAndTree(
      WorldGenLevel arg0_m7ac5638e5b99b6ec,
      ChunkGenerator arg1_m7ac5638e5b99b6ec,
      RootSystemConfiguration arg2_m7ac5638e5b99b6ec,
      RandomSource arg3_m7ac5638e5b99b6ec,
      BlockPos.MutableBlockPos arg4_m7ac5638e5b99b6ec,
      BlockPos arg5_m7ac5638e5b99b6ec
   ) {
      for (int local6_1_m7ac5638e5b99b6ec = 0; local6_1_m7ac5638e5b99b6ec < arg2_m7ac5638e5b99b6ec.rootColumnMaxHeight; local6_1_m7ac5638e5b99b6ec++) {
         arg4_m7ac5638e5b99b6ec.move(Direction.UP);
         if (arg2_m7ac5638e5b99b6ec.allowedTreePosition.test(arg0_m7ac5638e5b99b6ec, arg4_m7ac5638e5b99b6ec)
            && spaceForTree(arg0_m7ac5638e5b99b6ec, arg2_m7ac5638e5b99b6ec, arg4_m7ac5638e5b99b6ec)) {
            BlockPos local7_2_m7ac5638e5b99b6ec = arg4_m7ac5638e5b99b6ec.below();
            if (arg0_m7ac5638e5b99b6ec.getFluidState(local7_2_m7ac5638e5b99b6ec).is(FluidTags.LAVA)
               || !arg0_m7ac5638e5b99b6ec.getBlockState(local7_2_m7ac5638e5b99b6ec).isSolid()) {
               return false;
            }

            if (arg2_m7ac5638e5b99b6ec.treeFeature
               .value()
               .place(arg0_m7ac5638e5b99b6ec, arg1_m7ac5638e5b99b6ec, arg3_m7ac5638e5b99b6ec, arg4_m7ac5638e5b99b6ec)) {
               placeDirt(
                  arg5_m7ac5638e5b99b6ec,
                  arg5_m7ac5638e5b99b6ec.getY() + local6_1_m7ac5638e5b99b6ec,
                  arg0_m7ac5638e5b99b6ec,
                  arg2_m7ac5638e5b99b6ec,
                  arg3_m7ac5638e5b99b6ec
               );
               return true;
            }
         }
      }

      return false;
   }

   private static void placeRoots(
      WorldGenLevel arg0_mf4b353a5953c9145,
      RootSystemConfiguration arg1_mf4b353a5953c9145,
      RandomSource arg2_mf4b353a5953c9145,
      BlockPos arg3_mf4b353a5953c9145,
      BlockPos.MutableBlockPos arg4_mf4b353a5953c9145
   ) {
      int local5_1_mf4b353a5953c9145 = arg1_mf4b353a5953c9145.hangingRootRadius;
      int local6_2_mf4b353a5953c9145 = arg1_mf4b353a5953c9145.hangingRootsVerticalSpan;

      for (int local7_3_mf4b353a5953c9145 = 0; local7_3_mf4b353a5953c9145 < arg1_mf4b353a5953c9145.hangingRootPlacementAttempts; local7_3_mf4b353a5953c9145++) {
         arg4_mf4b353a5953c9145.setWithOffset(
            arg3_mf4b353a5953c9145,
            arg2_mf4b353a5953c9145.nextInt(local5_1_mf4b353a5953c9145) - arg2_mf4b353a5953c9145.nextInt(local5_1_mf4b353a5953c9145),
            arg2_mf4b353a5953c9145.nextInt(local6_2_mf4b353a5953c9145) - arg2_mf4b353a5953c9145.nextInt(local6_2_mf4b353a5953c9145),
            arg2_mf4b353a5953c9145.nextInt(local5_1_mf4b353a5953c9145) - arg2_mf4b353a5953c9145.nextInt(local5_1_mf4b353a5953c9145)
         );
         if (arg0_mf4b353a5953c9145.isEmptyBlock(arg4_mf4b353a5953c9145)) {
            BlockState local8_4_mf4b353a5953c9145 = arg1_mf4b353a5953c9145.hangingRootStateProvider.getState(arg2_mf4b353a5953c9145, arg4_mf4b353a5953c9145);
            if (local8_4_mf4b353a5953c9145.canSurvive(arg0_mf4b353a5953c9145, arg4_mf4b353a5953c9145)
               && arg0_mf4b353a5953c9145.getBlockState(arg4_mf4b353a5953c9145.above())
                  .isFaceSturdy(arg0_mf4b353a5953c9145, arg4_mf4b353a5953c9145, Direction.DOWN)) {
               arg0_mf4b353a5953c9145.setBlock(arg4_mf4b353a5953c9145, local8_4_mf4b353a5953c9145, 2);
            }
         }
      }
   }

   private static void placeRootedDirt(
      WorldGenLevel arg0_mec87a7ed5146fc7a,
      RootSystemConfiguration arg1_mec87a7ed5146fc7a,
      RandomSource arg2_mec87a7ed5146fc7a,
      int arg3_mec87a7ed5146fc7a,
      int arg4_mec87a7ed5146fc7a,
      BlockPos.MutableBlockPos arg5_mec87a7ed5146fc7a
   ) {
      int local6_1_mec87a7ed5146fc7a = arg1_mec87a7ed5146fc7a.rootRadius;
      Predicate<BlockState> local7_2_mec87a7ed5146fc7a = arg1_ma22a7d457a21e7e3 -> arg1_ma22a7d457a21e7e3.is(arg1_mec87a7ed5146fc7a.rootReplaceable);

      for (int local8_3_mec87a7ed5146fc7a = 0; local8_3_mec87a7ed5146fc7a < arg1_mec87a7ed5146fc7a.rootPlacementAttempts; local8_3_mec87a7ed5146fc7a++) {
         arg5_mec87a7ed5146fc7a.setWithOffset(
            arg5_mec87a7ed5146fc7a,
            arg2_mec87a7ed5146fc7a.nextInt(local6_1_mec87a7ed5146fc7a) - arg2_mec87a7ed5146fc7a.nextInt(local6_1_mec87a7ed5146fc7a),
            0,
            arg2_mec87a7ed5146fc7a.nextInt(local6_1_mec87a7ed5146fc7a) - arg2_mec87a7ed5146fc7a.nextInt(local6_1_mec87a7ed5146fc7a)
         );
         if (local7_2_mec87a7ed5146fc7a.test(arg0_mec87a7ed5146fc7a.getBlockState(arg5_mec87a7ed5146fc7a))) {
            arg0_mec87a7ed5146fc7a.setBlock(
               arg5_mec87a7ed5146fc7a, arg1_mec87a7ed5146fc7a.rootStateProvider.getState(arg2_mec87a7ed5146fc7a, arg5_mec87a7ed5146fc7a), 2
            );
         }

         arg5_mec87a7ed5146fc7a.setX(arg3_mec87a7ed5146fc7a);
         arg5_mec87a7ed5146fc7a.setZ(arg4_mec87a7ed5146fc7a);
      }
   }

   private static boolean isAllowedTreeSpace(BlockState arg0_m3d1d8d4fe924526f, int arg1_m3d1d8d4fe924526f, int arg2_m3d1d8d4fe924526f) {
      if (arg0_m3d1d8d4fe924526f.isAir()) {
         return true;
      }

      int local3_2_m3d1d8d4fe924526f = arg1_m3d1d8d4fe924526f + 1;
      return local3_2_m3d1d8d4fe924526f <= arg2_m3d1d8d4fe924526f && arg0_m3d1d8d4fe924526f.getFluidState().is(FluidTags.WATER);
   }

   private static void placeDirt(
      BlockPos arg0_m1f91f0094baf0e3d,
      int arg1_m1f91f0094baf0e3d,
      WorldGenLevel arg2_m1f91f0094baf0e3d,
      RootSystemConfiguration arg3_m1f91f0094baf0e3d,
      RandomSource arg4_m1f91f0094baf0e3d
   ) {
      int local5_1_m1f91f0094baf0e3d = arg0_m1f91f0094baf0e3d.getX();
      int local6_2_m1f91f0094baf0e3d = arg0_m1f91f0094baf0e3d.getZ();
      BlockPos.MutableBlockPos local7_3_m1f91f0094baf0e3d = arg0_m1f91f0094baf0e3d.mutable();

      for (int local8_4_m1f91f0094baf0e3d = arg0_m1f91f0094baf0e3d.getY(); local8_4_m1f91f0094baf0e3d < arg1_m1f91f0094baf0e3d; local8_4_m1f91f0094baf0e3d++) {
         placeRootedDirt(
            arg2_m1f91f0094baf0e3d,
            arg3_m1f91f0094baf0e3d,
            arg4_m1f91f0094baf0e3d,
            local5_1_m1f91f0094baf0e3d,
            local6_2_m1f91f0094baf0e3d,
            local7_3_m1f91f0094baf0e3d.set(local5_1_m1f91f0094baf0e3d, local8_4_m1f91f0094baf0e3d, local6_2_m1f91f0094baf0e3d)
         );
      }
   }
}
