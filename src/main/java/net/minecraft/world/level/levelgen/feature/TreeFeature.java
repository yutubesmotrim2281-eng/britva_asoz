package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class TreeFeature extends Feature<TreeConfiguration> {
   private static final int BLOCK_UPDATE_FLAGS = 19;

   @Override
   public final boolean place(FeaturePlaceContext<TreeConfiguration> arg0_mfc829107e48fe577) {
      final WorldGenLevel local2_1_mfc829107e48fe577 = arg0_mfc829107e48fe577.level();
      RandomSource local3_2_mfc829107e48fe577 = arg0_mfc829107e48fe577.random();
      BlockPos local4_3_mfc829107e48fe577 = arg0_mfc829107e48fe577.origin();
      TreeConfiguration local5_4_mfc829107e48fe577 = arg0_mfc829107e48fe577.config();
      Set<BlockPos> local6_5_mfc829107e48fe577 = Sets.newHashSet();
      Set<BlockPos> local7_6_mfc829107e48fe577 = Sets.newHashSet();
      final Set<BlockPos> local8_7_mfc829107e48fe577 = Sets.newHashSet();
      Set<BlockPos> local9_8_mfc829107e48fe577 = Sets.newHashSet();
      BiConsumer<BlockPos, BlockState> local10_9_mfc829107e48fe577 = (arg2_m92550cf9644accb9, arg3_m92550cf9644accb9) -> {
         local6_5_mfc829107e48fe577.add(arg2_m92550cf9644accb9.immutable());
         local2_1_mfc829107e48fe577.setBlock(arg2_m92550cf9644accb9, arg3_m92550cf9644accb9, 19);
      };
      BiConsumer<BlockPos, BlockState> local11_10_mfc829107e48fe577 = (arg2_mccdb9d2e181cbc96, arg3_mccdb9d2e181cbc96) -> {
         local7_6_mfc829107e48fe577.add(arg2_mccdb9d2e181cbc96.immutable());
         local2_1_mfc829107e48fe577.setBlock(arg2_mccdb9d2e181cbc96, arg3_mccdb9d2e181cbc96, 19);
      };
      FoliagePlacer.FoliageSetter local12_11_mfc829107e48fe577 = new FoliagePlacer.FoliageSetter() {
         @Override
         public boolean isSet(BlockPos var1) {
            return local8_7_mfc829107e48fe577.contains(var1);
         }

         @Override
         public void set(BlockPos var1, BlockState var2) {
            local8_7_mfc829107e48fe577.add(var1.immutable());
            local2_1_mfc829107e48fe577.setBlock(var1, var2, 19);
         }
      };
      BiConsumer<BlockPos, BlockState> local13_12_mfc829107e48fe577 = (arg2_md6f1a35868912afe, arg3_md6f1a35868912afe) -> {
         local9_8_mfc829107e48fe577.add(arg2_md6f1a35868912afe.immutable());
         local2_1_mfc829107e48fe577.setBlock(arg2_md6f1a35868912afe, arg3_md6f1a35868912afe, 19);
      };
      boolean local14_13_mfc829107e48fe577 = this.doPlace(
         local2_1_mfc829107e48fe577,
         local3_2_mfc829107e48fe577,
         local4_3_mfc829107e48fe577,
         local10_9_mfc829107e48fe577,
         local11_10_mfc829107e48fe577,
         local12_11_mfc829107e48fe577,
         local5_4_mfc829107e48fe577
      );
      if (local14_13_mfc829107e48fe577 && (!local7_6_mfc829107e48fe577.isEmpty() || !local8_7_mfc829107e48fe577.isEmpty())) {
         if (!local5_4_mfc829107e48fe577.decorators.isEmpty()) {
            TreeDecorator.Context local15_15_mfc829107e48fe577 = new TreeDecorator.Context(
               local2_1_mfc829107e48fe577,
               local13_12_mfc829107e48fe577,
               local3_2_mfc829107e48fe577,
               local7_6_mfc829107e48fe577,
               local8_7_mfc829107e48fe577,
               local6_5_mfc829107e48fe577
            );
            local5_4_mfc829107e48fe577.decorators.forEach(arg1_m1eb5825fb397cf78 -> arg1_m1eb5825fb397cf78.place(local15_15_mfc829107e48fe577));
         }

         return BoundingBox.encapsulatingPositions(
               Iterables.concat(local6_5_mfc829107e48fe577, local7_6_mfc829107e48fe577, local8_7_mfc829107e48fe577, local9_8_mfc829107e48fe577)
            )
            .map(
               arg4_mb74e149644258568 -> {
                  DiscreteVoxelShape local5_1_mb74e149644258568 = updateLeaves(
                     local2_1_mfc829107e48fe577, arg4_mb74e149644258568, local7_6_mfc829107e48fe577, local9_8_mfc829107e48fe577, local6_5_mfc829107e48fe577
                  );
                  StructureTemplate.updateShapeAtEdge(
                     local2_1_mfc829107e48fe577,
                     3,
                     local5_1_mb74e149644258568,
                     arg4_mb74e149644258568.minX(),
                     arg4_mb74e149644258568.minY(),
                     arg4_mb74e149644258568.minZ()
                  );
                  return true;
               }
            )
            .orElse(false);
      } else {
         return false;
      }
   }

   private static void setBlockKnownShape(LevelWriter arg0_m4f757cd7439e5883, BlockPos arg1_m4f757cd7439e5883, BlockState arg2_m4f757cd7439e5883) {
      arg0_m4f757cd7439e5883.setBlock(arg1_m4f757cd7439e5883, arg2_m4f757cd7439e5883, 19);
   }

   private static boolean isVine(LevelSimulatedReader arg0_m40feef1ee50aa6a3, BlockPos arg1_m40feef1ee50aa6a3) {
      return arg0_m40feef1ee50aa6a3.isStateAtPosition(arg1_m40feef1ee50aa6a3, arg0_m623e7a23c1575ea3 -> arg0_m623e7a23c1575ea3.is(Blocks.VINE));
   }

   @Override
   protected void setBlock(LevelWriter arg0_m204050c158354355, BlockPos arg1_m204050c158354355, BlockState arg2_m204050c158354355) {
      setBlockKnownShape(arg0_m204050c158354355, arg1_m204050c158354355, arg2_m204050c158354355);
   }

   private boolean doPlace(
      WorldGenLevel arg0_ma8f7fcf66f9bae50,
      RandomSource arg1_ma8f7fcf66f9bae50,
      BlockPos arg2_ma8f7fcf66f9bae50,
      BiConsumer<BlockPos, BlockState> arg3_ma8f7fcf66f9bae50,
      BiConsumer<BlockPos, BlockState> arg4_ma8f7fcf66f9bae50,
      FoliagePlacer.FoliageSetter arg5_ma8f7fcf66f9bae50,
      TreeConfiguration arg6_ma8f7fcf66f9bae50
   ) {
      int local8_1_ma8f7fcf66f9bae50 = arg6_ma8f7fcf66f9bae50.trunkPlacer.getTreeHeight(arg1_ma8f7fcf66f9bae50);
      int local9_2_ma8f7fcf66f9bae50 = arg6_ma8f7fcf66f9bae50.foliagePlacer
         .foliageHeight(arg1_ma8f7fcf66f9bae50, local8_1_ma8f7fcf66f9bae50, arg6_ma8f7fcf66f9bae50);
      int local10_3_ma8f7fcf66f9bae50 = local8_1_ma8f7fcf66f9bae50 - local9_2_ma8f7fcf66f9bae50;
      int local11_4_ma8f7fcf66f9bae50 = arg6_ma8f7fcf66f9bae50.foliagePlacer.foliageRadius(arg1_ma8f7fcf66f9bae50, local10_3_ma8f7fcf66f9bae50);
      BlockPos local12_5_ma8f7fcf66f9bae50 = arg6_ma8f7fcf66f9bae50.rootPlacer
         .<BlockPos>map(arg2_mea9750fdd4d6e583 -> arg2_mea9750fdd4d6e583.getTrunkOrigin(arg2_ma8f7fcf66f9bae50, arg1_ma8f7fcf66f9bae50))
         .orElse(arg2_ma8f7fcf66f9bae50);
      int local13_6_ma8f7fcf66f9bae50 = Math.min(arg2_ma8f7fcf66f9bae50.getY(), local12_5_ma8f7fcf66f9bae50.getY());
      int local14_7_ma8f7fcf66f9bae50 = Math.max(arg2_ma8f7fcf66f9bae50.getY(), local12_5_ma8f7fcf66f9bae50.getY()) + local8_1_ma8f7fcf66f9bae50 + 1;
      if (local13_6_ma8f7fcf66f9bae50 >= arg0_ma8f7fcf66f9bae50.getMinY() + 1 && local14_7_ma8f7fcf66f9bae50 <= arg0_ma8f7fcf66f9bae50.getMaxY() + 1) {
         OptionalInt local15_8_ma8f7fcf66f9bae50 = arg6_ma8f7fcf66f9bae50.minimumSize.minClippedHeight();
         int local16_9_ma8f7fcf66f9bae50 = this.getMaxFreeTreeHeight(
            arg0_ma8f7fcf66f9bae50, local8_1_ma8f7fcf66f9bae50, local12_5_ma8f7fcf66f9bae50, arg6_ma8f7fcf66f9bae50
         );
         if (local16_9_ma8f7fcf66f9bae50 >= local8_1_ma8f7fcf66f9bae50
            || !local15_8_ma8f7fcf66f9bae50.isEmpty() && local16_9_ma8f7fcf66f9bae50 >= local15_8_ma8f7fcf66f9bae50.getAsInt()) {
            if (arg6_ma8f7fcf66f9bae50.rootPlacer.isPresent()
               && !arg6_ma8f7fcf66f9bae50.rootPlacer
                  .get()
                  .placeRoots(
                     arg0_ma8f7fcf66f9bae50,
                     arg3_ma8f7fcf66f9bae50,
                     arg1_ma8f7fcf66f9bae50,
                     arg2_ma8f7fcf66f9bae50,
                     local12_5_ma8f7fcf66f9bae50,
                     arg6_ma8f7fcf66f9bae50
                  )) {
               return false;
            }

            List<FoliagePlacer.FoliageAttachment> local17_12_ma8f7fcf66f9bae50 = arg6_ma8f7fcf66f9bae50.trunkPlacer
               .placeTrunk(
                  arg0_ma8f7fcf66f9bae50,
                  arg4_ma8f7fcf66f9bae50,
                  arg1_ma8f7fcf66f9bae50,
                  local16_9_ma8f7fcf66f9bae50,
                  local12_5_ma8f7fcf66f9bae50,
                  arg6_ma8f7fcf66f9bae50
               );
            local17_12_ma8f7fcf66f9bae50.forEach(
               arg7_mc5d2fc440c759f4d -> arg6_ma8f7fcf66f9bae50.foliagePlacer
                  .createFoliage(
                     arg0_ma8f7fcf66f9bae50,
                     arg5_ma8f7fcf66f9bae50,
                     arg1_ma8f7fcf66f9bae50,
                     arg6_ma8f7fcf66f9bae50,
                     local16_9_ma8f7fcf66f9bae50,
                     arg7_mc5d2fc440c759f4d,
                     local9_2_ma8f7fcf66f9bae50,
                     local11_4_ma8f7fcf66f9bae50
                  )
            );
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isAirOrLeaves(LevelSimulatedReader arg0_m3151a2ca1c694e58, BlockPos arg1_m3151a2ca1c694e58) {
      return arg0_m3151a2ca1c694e58.isStateAtPosition(
         arg1_m3151a2ca1c694e58, arg0_m7f44fc43f8c1a156 -> arg0_m7f44fc43f8c1a156.isAir() || arg0_m7f44fc43f8c1a156.is(BlockTags.LEAVES)
      );
   }

   private static DiscreteVoxelShape updateLeaves(
      LevelAccessor arg0_m199c0e24e67d4ff4,
      BoundingBox arg1_m199c0e24e67d4ff4,
      Set<BlockPos> arg2_m199c0e24e67d4ff4,
      Set<BlockPos> arg3_m199c0e24e67d4ff4,
      Set<BlockPos> arg4_m199c0e24e67d4ff4
   ) {
      DiscreteVoxelShape local5_1_m199c0e24e67d4ff4 = new BitSetDiscreteVoxelShape(
         arg1_m199c0e24e67d4ff4.getXSpan(), arg1_m199c0e24e67d4ff4.getYSpan(), arg1_m199c0e24e67d4ff4.getZSpan()
      );
      int local6_2_m199c0e24e67d4ff4 = 7;
      List<Set<BlockPos>> local7_3_m199c0e24e67d4ff4 = Lists.newArrayList();

      for (int local8_4_m199c0e24e67d4ff4 = 0; local8_4_m199c0e24e67d4ff4 < 7; local8_4_m199c0e24e67d4ff4++) {
         local7_3_m199c0e24e67d4ff4.add(Sets.newHashSet());
      }

      for (BlockPos local9_7_m199c0e24e67d4ff4 : Lists.newArrayList(Sets.union(arg3_m199c0e24e67d4ff4, arg4_m199c0e24e67d4ff4))) {
         if (arg1_m199c0e24e67d4ff4.isInside(local9_7_m199c0e24e67d4ff4)) {
            local5_1_m199c0e24e67d4ff4.fill(
               local9_7_m199c0e24e67d4ff4.getX() - arg1_m199c0e24e67d4ff4.minX(),
               local9_7_m199c0e24e67d4ff4.getY() - arg1_m199c0e24e67d4ff4.minY(),
               local9_7_m199c0e24e67d4ff4.getZ() - arg1_m199c0e24e67d4ff4.minZ()
            );
         }
      }

      BlockPos.MutableBlockPos local8_10_m199c0e24e67d4ff4 = new BlockPos.MutableBlockPos();
      int local9_11_m199c0e24e67d4ff4 = 0;
      local7_3_m199c0e24e67d4ff4.get(0).addAll(arg2_m199c0e24e67d4ff4);

      while (true) {
         while (local9_11_m199c0e24e67d4ff4 >= 7 || !local7_3_m199c0e24e67d4ff4.get(local9_11_m199c0e24e67d4ff4).isEmpty()) {
            if (local9_11_m199c0e24e67d4ff4 >= 7) {
               return local5_1_m199c0e24e67d4ff4;
            }

            Iterator<BlockPos> local10_15_m199c0e24e67d4ff4 = local7_3_m199c0e24e67d4ff4.get(local9_11_m199c0e24e67d4ff4).iterator();
            BlockPos local11_16_m199c0e24e67d4ff4 = local10_15_m199c0e24e67d4ff4.next();
            local10_15_m199c0e24e67d4ff4.remove();
            if (arg1_m199c0e24e67d4ff4.isInside(local11_16_m199c0e24e67d4ff4)) {
               if (local9_11_m199c0e24e67d4ff4 != 0) {
                  BlockState local12_17_m199c0e24e67d4ff4 = arg0_m199c0e24e67d4ff4.getBlockState(local11_16_m199c0e24e67d4ff4);
                  setBlockKnownShape(
                     arg0_m199c0e24e67d4ff4,
                     local11_16_m199c0e24e67d4ff4,
                     local12_17_m199c0e24e67d4ff4.setValue(BlockStateProperties.DISTANCE, local9_11_m199c0e24e67d4ff4)
                  );
               }

               local5_1_m199c0e24e67d4ff4.fill(
                  local11_16_m199c0e24e67d4ff4.getX() - arg1_m199c0e24e67d4ff4.minX(),
                  local11_16_m199c0e24e67d4ff4.getY() - arg1_m199c0e24e67d4ff4.minY(),
                  local11_16_m199c0e24e67d4ff4.getZ() - arg1_m199c0e24e67d4ff4.minZ()
               );

               for (Direction local15_20_m199c0e24e67d4ff4 : Direction.values()) {
                  local8_10_m199c0e24e67d4ff4.setWithOffset(local11_16_m199c0e24e67d4ff4, local15_20_m199c0e24e67d4ff4);
                  if (arg1_m199c0e24e67d4ff4.isInside(local8_10_m199c0e24e67d4ff4)) {
                     int local16_21_m199c0e24e67d4ff4 = local8_10_m199c0e24e67d4ff4.getX() - arg1_m199c0e24e67d4ff4.minX();
                     int local17_22_m199c0e24e67d4ff4 = local8_10_m199c0e24e67d4ff4.getY() - arg1_m199c0e24e67d4ff4.minY();
                     int local18_23_m199c0e24e67d4ff4 = local8_10_m199c0e24e67d4ff4.getZ() - arg1_m199c0e24e67d4ff4.minZ();
                     if (!local5_1_m199c0e24e67d4ff4.isFull(local16_21_m199c0e24e67d4ff4, local17_22_m199c0e24e67d4ff4, local18_23_m199c0e24e67d4ff4)) {
                        BlockState local19_24_m199c0e24e67d4ff4 = arg0_m199c0e24e67d4ff4.getBlockState(local8_10_m199c0e24e67d4ff4);
                        OptionalInt local20_25_m199c0e24e67d4ff4 = LeavesBlock.getOptionalDistanceAt(local19_24_m199c0e24e67d4ff4);
                        if (!local20_25_m199c0e24e67d4ff4.isEmpty()) {
                           int local21_26_m199c0e24e67d4ff4 = Math.min(local20_25_m199c0e24e67d4ff4.getAsInt(), local9_11_m199c0e24e67d4ff4 + 1);
                           if (local21_26_m199c0e24e67d4ff4 < 7) {
                              local7_3_m199c0e24e67d4ff4.get(local21_26_m199c0e24e67d4ff4).add(local8_10_m199c0e24e67d4ff4.immutable());
                              local9_11_m199c0e24e67d4ff4 = Math.min(local9_11_m199c0e24e67d4ff4, local21_26_m199c0e24e67d4ff4);
                           }
                        }
                     }
                  }
               }
            }
         }

         local9_11_m199c0e24e67d4ff4++;
      }
   }

   private int getMaxFreeTreeHeight(
      LevelSimulatedReader arg0_m4d3102d4a8cf1ad7, int arg1_m4d3102d4a8cf1ad7, BlockPos arg2_m4d3102d4a8cf1ad7, TreeConfiguration arg3_m4d3102d4a8cf1ad7
   ) {
      BlockPos.MutableBlockPos local5_1_m4d3102d4a8cf1ad7 = new BlockPos.MutableBlockPos();

      for (int local6_2_m4d3102d4a8cf1ad7 = 0; local6_2_m4d3102d4a8cf1ad7 <= arg1_m4d3102d4a8cf1ad7 + 1; local6_2_m4d3102d4a8cf1ad7++) {
         int local7_3_m4d3102d4a8cf1ad7 = arg3_m4d3102d4a8cf1ad7.minimumSize.getSizeAtHeight(arg1_m4d3102d4a8cf1ad7, local6_2_m4d3102d4a8cf1ad7);

         for (int local8_4_m4d3102d4a8cf1ad7 = -local7_3_m4d3102d4a8cf1ad7;
            local8_4_m4d3102d4a8cf1ad7 <= local7_3_m4d3102d4a8cf1ad7;
            local8_4_m4d3102d4a8cf1ad7++
         ) {
            for (int local9_5_m4d3102d4a8cf1ad7 = -local7_3_m4d3102d4a8cf1ad7;
               local9_5_m4d3102d4a8cf1ad7 <= local7_3_m4d3102d4a8cf1ad7;
               local9_5_m4d3102d4a8cf1ad7++
            ) {
               local5_1_m4d3102d4a8cf1ad7.setWithOffset(
                  arg2_m4d3102d4a8cf1ad7, local8_4_m4d3102d4a8cf1ad7, local6_2_m4d3102d4a8cf1ad7, local9_5_m4d3102d4a8cf1ad7
               );
               if (!arg3_m4d3102d4a8cf1ad7.trunkPlacer.isFree(arg0_m4d3102d4a8cf1ad7, local5_1_m4d3102d4a8cf1ad7)
                  || !arg3_m4d3102d4a8cf1ad7.ignoreVines && isVine(arg0_m4d3102d4a8cf1ad7, local5_1_m4d3102d4a8cf1ad7)) {
                  return local6_2_m4d3102d4a8cf1ad7 - 2;
               }
            }
         }
      }

      return arg1_m4d3102d4a8cf1ad7;
   }

   public static boolean validTreePos(LevelSimulatedReader arg0_m2ccfa05740d615a2, BlockPos arg1_m2ccfa05740d615a2) {
      return arg0_m2ccfa05740d615a2.isStateAtPosition(
         arg1_m2ccfa05740d615a2, arg0_m01e3cc98479c3497 -> arg0_m01e3cc98479c3497.isAir() || arg0_m01e3cc98479c3497.is(BlockTags.REPLACEABLE_BY_TREES)
      );
   }

   public TreeFeature(Codec<TreeConfiguration> arg0_m8d10f1da11f91767) {
      super(arg0_m8d10f1da11f91767);
   }
}
