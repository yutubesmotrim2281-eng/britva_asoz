package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChunkSkyLightSources {
   private static final int SIZE = 16;
   public static final int NEGATIVE_INFINITY = Integer.MIN_VALUE;
   private final int minY;
   private final BitStorage heightmap;
   private final BlockPos.MutableBlockPos mutablePos1 = new BlockPos.MutableBlockPos();
   private final BlockPos.MutableBlockPos mutablePos2 = new BlockPos.MutableBlockPos();

   private boolean updateEdge(
      BlockGetter arg0_mc43a2f6319a0494f,
      int arg1_mc43a2f6319a0494f,
      int arg2_mc43a2f6319a0494f,
      BlockPos arg3_mc43a2f6319a0494f,
      BlockState arg4_mc43a2f6319a0494f,
      BlockPos arg5_mc43a2f6319a0494f,
      BlockState arg6_mc43a2f6319a0494f
   ) {
      int local8_1_mc43a2f6319a0494f = arg3_mc43a2f6319a0494f.getY();
      if (isEdgeOccluded(arg4_mc43a2f6319a0494f, arg6_mc43a2f6319a0494f)) {
         if (local8_1_mc43a2f6319a0494f > arg2_mc43a2f6319a0494f) {
            this.set(arg1_mc43a2f6319a0494f, local8_1_mc43a2f6319a0494f);
            return true;
         }
      } else if (local8_1_mc43a2f6319a0494f == arg2_mc43a2f6319a0494f) {
         this.set(arg1_mc43a2f6319a0494f, this.findLowestSourceBelow(arg0_mc43a2f6319a0494f, arg5_mc43a2f6319a0494f, arg6_mc43a2f6319a0494f));
         return true;
      }

      return false;
   }

   private int get(int arg0_m391e37db1583e04a) {
      return this.heightmap.get(arg0_m391e37db1583e04a) + this.minY;
   }

   private static int index(int arg0_m2a397396e79d3983, int arg1_m2a397396e79d3983) {
      return arg0_m2a397396e79d3983 + arg1_m2a397396e79d3983 * 16;
   }

   private void set(int arg0_ma85c31ab4a732f9f, int arg1_ma85c31ab4a732f9f) {
      this.heightmap.set(arg0_ma85c31ab4a732f9f, arg1_ma85c31ab4a732f9f - this.minY);
   }

   private void fill(int arg0_mb956cf89086cafa0) {
      int local2_1_mb956cf89086cafa0 = arg0_mb956cf89086cafa0 - this.minY;

      for (int local3_2_mb956cf89086cafa0 = 0; local3_2_mb956cf89086cafa0 < this.heightmap.getSize(); local3_2_mb956cf89086cafa0++) {
         this.heightmap.set(local3_2_mb956cf89086cafa0, local2_1_mb956cf89086cafa0);
      }
   }

   public boolean update(BlockGetter arg0_md57b719355c72f88, int arg1_md57b719355c72f88, int arg2_md57b719355c72f88, int arg3_md57b719355c72f88) {
      int local5_1_md57b719355c72f88 = arg2_md57b719355c72f88 + 1;
      int local6_2_md57b719355c72f88 = index(arg1_md57b719355c72f88, arg3_md57b719355c72f88);
      int local7_3_md57b719355c72f88 = this.get(local6_2_md57b719355c72f88);
      if (local5_1_md57b719355c72f88 < local7_3_md57b719355c72f88) {
         return false;
      }

      BlockPos local8_5_md57b719355c72f88 = this.mutablePos1.set(arg1_md57b719355c72f88, arg2_md57b719355c72f88 + 1, arg3_md57b719355c72f88);
      BlockState local9_6_md57b719355c72f88 = arg0_md57b719355c72f88.getBlockState(local8_5_md57b719355c72f88);
      BlockPos local10_7_md57b719355c72f88 = this.mutablePos2.set(arg1_md57b719355c72f88, arg2_md57b719355c72f88, arg3_md57b719355c72f88);
      BlockState local11_8_md57b719355c72f88 = arg0_md57b719355c72f88.getBlockState(local10_7_md57b719355c72f88);
      if (this.updateEdge(
         arg0_md57b719355c72f88,
         local6_2_md57b719355c72f88,
         local7_3_md57b719355c72f88,
         local8_5_md57b719355c72f88,
         local9_6_md57b719355c72f88,
         local10_7_md57b719355c72f88,
         local11_8_md57b719355c72f88
      )) {
         return true;
      }

      BlockPos local12_10_md57b719355c72f88 = this.mutablePos1.set(arg1_md57b719355c72f88, arg2_md57b719355c72f88 - 1, arg3_md57b719355c72f88);
      BlockState local13_11_md57b719355c72f88 = arg0_md57b719355c72f88.getBlockState(local12_10_md57b719355c72f88);
      return this.updateEdge(
         arg0_md57b719355c72f88,
         local6_2_md57b719355c72f88,
         local7_3_md57b719355c72f88,
         local10_7_md57b719355c72f88,
         local11_8_md57b719355c72f88,
         local12_10_md57b719355c72f88,
         local13_11_md57b719355c72f88
      );
   }

   private int extendSourcesBelowWorld(int arg0_m060dee92d168947e) {
      return arg0_m060dee92d168947e == this.minY ? Integer.MIN_VALUE : arg0_m060dee92d168947e;
   }

   public int getHighestLowestSourceY() {
      int local1_1_ma94218fdfe794010 = Integer.MIN_VALUE;

      for (int local2_2_ma94218fdfe794010 = 0; local2_2_ma94218fdfe794010 < this.heightmap.getSize(); local2_2_ma94218fdfe794010++) {
         int local3_3_ma94218fdfe794010 = this.heightmap.get(local2_2_ma94218fdfe794010);
         if (local3_3_ma94218fdfe794010 > local1_1_ma94218fdfe794010) {
            local1_1_ma94218fdfe794010 = local3_3_ma94218fdfe794010;
         }
      }

      return this.extendSourcesBelowWorld(local1_1_ma94218fdfe794010 + this.minY);
   }

   private int findLowestSourceY(ChunkAccess arg0_m205b3bd6a697102f, int arg1_m205b3bd6a697102f, int arg2_m205b3bd6a697102f, int arg3_m205b3bd6a697102f) {
      int local5_1_m205b3bd6a697102f = SectionPos.sectionToBlockCoord(arg0_m205b3bd6a697102f.getSectionYFromSectionIndex(arg1_m205b3bd6a697102f) + 1);
      BlockPos.MutableBlockPos local6_2_m205b3bd6a697102f = this.mutablePos1.set(arg2_m205b3bd6a697102f, local5_1_m205b3bd6a697102f, arg3_m205b3bd6a697102f);
      BlockPos.MutableBlockPos local7_3_m205b3bd6a697102f = this.mutablePos2.setWithOffset(local6_2_m205b3bd6a697102f, Direction.DOWN);
      BlockState local8_4_m205b3bd6a697102f = Blocks.AIR.defaultBlockState();

      for (int local9_5_m205b3bd6a697102f = arg1_m205b3bd6a697102f; local9_5_m205b3bd6a697102f >= 0; local9_5_m205b3bd6a697102f--) {
         LevelChunkSection local10_6_m205b3bd6a697102f = arg0_m205b3bd6a697102f.getSection(local9_5_m205b3bd6a697102f);
         if (local10_6_m205b3bd6a697102f.hasOnlyAir()) {
            local8_4_m205b3bd6a697102f = Blocks.AIR.defaultBlockState();
            int local11_7_m205b3bd6a697102f = arg0_m205b3bd6a697102f.getSectionYFromSectionIndex(local9_5_m205b3bd6a697102f);
            local6_2_m205b3bd6a697102f.setY(SectionPos.sectionToBlockCoord(local11_7_m205b3bd6a697102f));
            local7_3_m205b3bd6a697102f.setY(local6_2_m205b3bd6a697102f.getY() - 1);
         } else {
            for (int local11_10_m205b3bd6a697102f = 15; local11_10_m205b3bd6a697102f >= 0; local11_10_m205b3bd6a697102f--) {
               BlockState local12_11_m205b3bd6a697102f = local10_6_m205b3bd6a697102f.getBlockState(
                  arg2_m205b3bd6a697102f, local11_10_m205b3bd6a697102f, arg3_m205b3bd6a697102f
               );
               if (isEdgeOccluded(local8_4_m205b3bd6a697102f, local12_11_m205b3bd6a697102f)) {
                  return local6_2_m205b3bd6a697102f.getY();
               }

               local8_4_m205b3bd6a697102f = local12_11_m205b3bd6a697102f;
               local6_2_m205b3bd6a697102f.set(local7_3_m205b3bd6a697102f);
               local7_3_m205b3bd6a697102f.move(Direction.DOWN);
            }
         }
      }

      return this.minY;
   }

   private static boolean isEdgeOccluded(BlockState arg0_m651903d9ddd5faac, BlockState arg1_m651903d9ddd5faac) {
      if (arg1_m651903d9ddd5faac.getLightBlock() != 0) {
         return true;
      }

      VoxelShape local2_2_m651903d9ddd5faac = LightEngine.getOcclusionShape(arg0_m651903d9ddd5faac, Direction.DOWN);
      VoxelShape local3_3_m651903d9ddd5faac = LightEngine.getOcclusionShape(arg1_m651903d9ddd5faac, Direction.UP);
      return Shapes.faceShapeOccludes(local2_2_m651903d9ddd5faac, local3_3_m651903d9ddd5faac);
   }

   public ChunkSkyLightSources(LevelHeightAccessor arg0_ma979587945e95d59) {
      this.minY = arg0_ma979587945e95d59.getMinY() - 1;
      int local2_1_ma979587945e95d59 = arg0_ma979587945e95d59.getMaxY() + 1;
      int local3_2_ma979587945e95d59 = Mth.ceillog2(local2_1_ma979587945e95d59 - this.minY + 1);
      this.heightmap = new SimpleBitStorage(local3_2_ma979587945e95d59, 256);
   }

   public void fillFrom(ChunkAccess arg0_m04117a3ef89def5c) {
      int local2_1_m04117a3ef89def5c = arg0_m04117a3ef89def5c.getHighestFilledSectionIndex();
      if (local2_1_m04117a3ef89def5c == -1) {
         this.fill(this.minY);
      } else {
         for (int local3_3_m04117a3ef89def5c = 0; local3_3_m04117a3ef89def5c < 16; local3_3_m04117a3ef89def5c++) {
            for (int local4_4_m04117a3ef89def5c = 0; local4_4_m04117a3ef89def5c < 16; local4_4_m04117a3ef89def5c++) {
               int local5_5_m04117a3ef89def5c = Math.max(
                  this.findLowestSourceY(arg0_m04117a3ef89def5c, local2_1_m04117a3ef89def5c, local4_4_m04117a3ef89def5c, local3_3_m04117a3ef89def5c), this.minY
               );
               this.set(index(local4_4_m04117a3ef89def5c, local3_3_m04117a3ef89def5c), local5_5_m04117a3ef89def5c);
            }
         }
      }
   }

   public int getLowestSourceY(int arg0_m2fc439d518e3b078, int arg1_m2fc439d518e3b078) {
      int local3_1_m2fc439d518e3b078 = this.get(index(arg0_m2fc439d518e3b078, arg1_m2fc439d518e3b078));
      return this.extendSourcesBelowWorld(local3_1_m2fc439d518e3b078);
   }

   private int findLowestSourceBelow(BlockGetter arg0_mff62a573944362d5, BlockPos arg1_mff62a573944362d5, BlockState arg2_mff62a573944362d5) {
      BlockPos.MutableBlockPos local4_1_mff62a573944362d5 = this.mutablePos1.set(arg1_mff62a573944362d5);
      BlockPos.MutableBlockPos local5_2_mff62a573944362d5 = this.mutablePos2.setWithOffset(arg1_mff62a573944362d5, Direction.DOWN);
      BlockState local6_3_mff62a573944362d5 = arg2_mff62a573944362d5;

      while (local5_2_mff62a573944362d5.getY() >= this.minY) {
         BlockState local7_4_mff62a573944362d5 = arg0_mff62a573944362d5.getBlockState(local5_2_mff62a573944362d5);
         if (isEdgeOccluded(local6_3_mff62a573944362d5, local7_4_mff62a573944362d5)) {
            return local4_1_mff62a573944362d5.getY();
         }

         local6_3_mff62a573944362d5 = local7_4_mff62a573944362d5;
         local4_1_mff62a573944362d5.set(local5_2_mff62a573944362d5);
         local5_2_mff62a573944362d5.move(Direction.DOWN);
      }

      return this.minY;
   }
}
