package baritone.cache;

import baritone.api.utils.BlockUtils;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BlockStateInterface;
import baritone.utils.pathing.PathingBlockType;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;

public final class ChunkPacker {
   private ChunkPacker() {
   }

   public static BlockState pathingTypeToBlock(PathingBlockType arg0_m031297dc3a5b360e, DimensionType arg1_m031297dc3a5b360e) {
      switch (arg0_m031297dc3a5b360e) {
         case AIR:
            return Blocks.AIR.defaultBlockState();
         case WATER:
            return Blocks.WATER.defaultBlockState();
         case AVOID:
            return Blocks.LAVA.defaultBlockState();
         case SOLID:
            if (arg1_m031297dc3a5b360e.natural()) {
               return Blocks.STONE.defaultBlockState();
            } else if (arg1_m031297dc3a5b360e.ultraWarm()) {
               return Blocks.NETHERRACK.defaultBlockState();
            } else if (arg1_m031297dc3a5b360e.effectsLocation().equals(BuiltinDimensionTypes.END_EFFECTS)) {
               return Blocks.END_STONE.defaultBlockState();
            }
         default:
            return null;
      }
   }

   public static CachedChunk pack(LevelChunk arg0_mafd1b78c0b71420c) {
      Map<String, List<BlockPos>> local1_1_mafd1b78c0b71420c = new HashMap<>();
      int local2_2_mafd1b78c0b71420c = arg0_mafd1b78c0b71420c.getLevel().dimensionType().height();
      BitSet local3_3_mafd1b78c0b71420c = new BitSet(CachedChunk.size(local2_2_mafd1b78c0b71420c));

      try {
         LevelChunkSection[] local4_4_mafd1b78c0b71420c = arg0_mafd1b78c0b71420c.getSections();

         for (int local5_5_mafd1b78c0b71420c = 0; local5_5_mafd1b78c0b71420c < local2_2_mafd1b78c0b71420c / 16; local5_5_mafd1b78c0b71420c++) {
            LevelChunkSection local6_6_mafd1b78c0b71420c = local4_4_mafd1b78c0b71420c[local5_5_mafd1b78c0b71420c];
            if (local6_6_mafd1b78c0b71420c != null) {
               PalettedContainer<BlockState> local7_8_mafd1b78c0b71420c = local6_6_mafd1b78c0b71420c.getStates();
               int local8_9_mafd1b78c0b71420c = local5_5_mafd1b78c0b71420c << 4;

               for (int local9_10_mafd1b78c0b71420c = 0; local9_10_mafd1b78c0b71420c < 16; local9_10_mafd1b78c0b71420c++) {
                  int local10_11_mafd1b78c0b71420c = local9_10_mafd1b78c0b71420c | local8_9_mafd1b78c0b71420c;

                  for (int local11_12_mafd1b78c0b71420c = 0; local11_12_mafd1b78c0b71420c < 16; local11_12_mafd1b78c0b71420c++) {
                     for (int local12_13_mafd1b78c0b71420c = 0; local12_13_mafd1b78c0b71420c < 16; local12_13_mafd1b78c0b71420c++) {
                        int local13_14_mafd1b78c0b71420c = CachedChunk.getPositionIndex(
                           local12_13_mafd1b78c0b71420c, local10_11_mafd1b78c0b71420c, local11_12_mafd1b78c0b71420c
                        );
                        BlockState local14_15_mafd1b78c0b71420c = local7_8_mafd1b78c0b71420c.get(
                           local12_13_mafd1b78c0b71420c, local9_10_mafd1b78c0b71420c, local11_12_mafd1b78c0b71420c
                        );
                        boolean[] local15_16_mafd1b78c0b71420c = getPathingBlockType(
                              local14_15_mafd1b78c0b71420c,
                              arg0_mafd1b78c0b71420c,
                              local12_13_mafd1b78c0b71420c,
                              local10_11_mafd1b78c0b71420c + arg0_mafd1b78c0b71420c.getMinY(),
                              local11_12_mafd1b78c0b71420c
                           )
                           .getBits();
                        local3_3_mafd1b78c0b71420c.set(local13_14_mafd1b78c0b71420c, local15_16_mafd1b78c0b71420c[0]);
                        local3_3_mafd1b78c0b71420c.set(local13_14_mafd1b78c0b71420c + 1, local15_16_mafd1b78c0b71420c[1]);
                        Block local16_17_mafd1b78c0b71420c = local14_15_mafd1b78c0b71420c.getBlock();
                        if (CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.contains(local16_17_mafd1b78c0b71420c)) {
                           String local17_18_mafd1b78c0b71420c = BlockUtils.blockToString(local16_17_mafd1b78c0b71420c);
                           local1_1_mafd1b78c0b71420c.computeIfAbsent(local17_18_mafd1b78c0b71420c, arg0_m56c59a6da588dd55 -> new ArrayList<>())
                              .add(
                                 new BlockPos(
                                    local12_13_mafd1b78c0b71420c, local10_11_mafd1b78c0b71420c + arg0_mafd1b78c0b71420c.getMinY(), local11_12_mafd1b78c0b71420c
                                 )
                              );
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception local4_25_mafd1b78c0b71420c) {
         local4_25_mafd1b78c0b71420c.printStackTrace();
      }

      BlockState[] local4_27_mafd1b78c0b71420c = new BlockState[256];

      for (int local5_28_mafd1b78c0b71420c = 0; local5_28_mafd1b78c0b71420c < 16; local5_28_mafd1b78c0b71420c++) {
         label58:
         for (int local6_29_mafd1b78c0b71420c = 0; local6_29_mafd1b78c0b71420c < 16; local6_29_mafd1b78c0b71420c++) {
            for (int local7_30_mafd1b78c0b71420c = local2_2_mafd1b78c0b71420c - 1; local7_30_mafd1b78c0b71420c >= 0; local7_30_mafd1b78c0b71420c--) {
               int local8_31_mafd1b78c0b71420c = CachedChunk.getPositionIndex(
                  local6_29_mafd1b78c0b71420c, local7_30_mafd1b78c0b71420c, local5_28_mafd1b78c0b71420c
               );
               if (local3_3_mafd1b78c0b71420c.get(local8_31_mafd1b78c0b71420c) || local3_3_mafd1b78c0b71420c.get(local8_31_mafd1b78c0b71420c + 1)) {
                  local4_27_mafd1b78c0b71420c[local5_28_mafd1b78c0b71420c << 4 | local6_29_mafd1b78c0b71420c] = BlockStateInterface.getFromChunk(
                     arg0_mafd1b78c0b71420c, local6_29_mafd1b78c0b71420c, local7_30_mafd1b78c0b71420c, local5_28_mafd1b78c0b71420c
                  );
                  continue label58;
               }
            }

            local4_27_mafd1b78c0b71420c[local5_28_mafd1b78c0b71420c << 4 | local6_29_mafd1b78c0b71420c] = Blocks.AIR.defaultBlockState();
         }
      }

      return new CachedChunk(
         arg0_mafd1b78c0b71420c.getPos().x,
         arg0_mafd1b78c0b71420c.getPos().z,
         local2_2_mafd1b78c0b71420c,
         local3_3_mafd1b78c0b71420c,
         local4_27_mafd1b78c0b71420c,
         local1_1_mafd1b78c0b71420c,
         System.currentTimeMillis()
      );
   }

   private static PathingBlockType getPathingBlockType(
      BlockState arg0_m40dd6d5649ac76f0, LevelChunk arg1_m40dd6d5649ac76f0, int arg2_m40dd6d5649ac76f0, int arg3_m40dd6d5649ac76f0, int arg4_m40dd6d5649ac76f0
   ) {
      Block local5_1_m40dd6d5649ac76f0 = arg0_m40dd6d5649ac76f0.getBlock();
      if (MovementHelper.isWater(arg0_m40dd6d5649ac76f0)) {
         if (MovementHelper.possiblyFlowing(arg0_m40dd6d5649ac76f0)) {
            return PathingBlockType.AVOID;
         }

         int local6_3_m40dd6d5649ac76f0 = arg3_m40dd6d5649ac76f0 - arg1_m40dd6d5649ac76f0.getLevel().dimensionType().minY();
         if ((
               arg2_m40dd6d5649ac76f0 == 15
                  || !MovementHelper.possiblyFlowing(
                     BlockStateInterface.getFromChunk(arg1_m40dd6d5649ac76f0, arg2_m40dd6d5649ac76f0 + 1, local6_3_m40dd6d5649ac76f0, arg4_m40dd6d5649ac76f0)
                  )
            )
            && (
               arg2_m40dd6d5649ac76f0 == 0
                  || !MovementHelper.possiblyFlowing(
                     BlockStateInterface.getFromChunk(arg1_m40dd6d5649ac76f0, arg2_m40dd6d5649ac76f0 - 1, local6_3_m40dd6d5649ac76f0, arg4_m40dd6d5649ac76f0)
                  )
            )
            && (
               arg4_m40dd6d5649ac76f0 == 15
                  || !MovementHelper.possiblyFlowing(
                     BlockStateInterface.getFromChunk(arg1_m40dd6d5649ac76f0, arg2_m40dd6d5649ac76f0, local6_3_m40dd6d5649ac76f0, arg4_m40dd6d5649ac76f0 + 1)
                  )
            )
            && (
               arg4_m40dd6d5649ac76f0 == 0
                  || !MovementHelper.possiblyFlowing(
                     BlockStateInterface.getFromChunk(arg1_m40dd6d5649ac76f0, arg2_m40dd6d5649ac76f0, local6_3_m40dd6d5649ac76f0, arg4_m40dd6d5649ac76f0 - 1)
                  )
            )) {
            if (arg2_m40dd6d5649ac76f0 != 0 && arg2_m40dd6d5649ac76f0 != 15 && arg4_m40dd6d5649ac76f0 != 0 && arg4_m40dd6d5649ac76f0 != 15) {
               return PathingBlockType.WATER;
            }

            Vec3 local7_10_m40dd6d5649ac76f0 = arg0_m40dd6d5649ac76f0.getFluidState()
               .getFlow(
                  arg1_m40dd6d5649ac76f0.getLevel(),
                  new BlockPos(
                     arg2_m40dd6d5649ac76f0 + (arg1_m40dd6d5649ac76f0.getPos().x << 4),
                     arg3_m40dd6d5649ac76f0,
                     arg4_m40dd6d5649ac76f0 + (arg1_m40dd6d5649ac76f0.getPos().z << 4)
                  )
               );
            return local7_10_m40dd6d5649ac76f0.x == 0.0 && local7_10_m40dd6d5649ac76f0.z == 0.0 ? PathingBlockType.AVOID : PathingBlockType.WATER;
         } else {
            return PathingBlockType.AVOID;
         }
      } else if (MovementHelper.avoidWalkingInto(arg0_m40dd6d5649ac76f0) || MovementHelper.isBottomSlab(arg0_m40dd6d5649ac76f0)) {
         return PathingBlockType.AVOID;
      } else {
         return !(local5_1_m40dd6d5649ac76f0 instanceof AirBlock)
               && !(local5_1_m40dd6d5649ac76f0 instanceof TallGrassBlock)
               && !(local5_1_m40dd6d5649ac76f0 instanceof DoublePlantBlock)
               && !(local5_1_m40dd6d5649ac76f0 instanceof FlowerBlock)
            ? PathingBlockType.SOLID
            : PathingBlockType.AIR;
      }
   }
}
