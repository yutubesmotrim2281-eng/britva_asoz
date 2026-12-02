package net.minecraft.server.level;

import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public class PlayerRespawnLogic {
   @Nullable
   public static BlockPos getSpawnPosInChunk(ServerLevel arg0_meaa3a194bb7cf70b, ChunkPos arg1_meaa3a194bb7cf70b) {
      if (SharedConstants.debugVoidTerrain(arg1_meaa3a194bb7cf70b)) {
         return null;
      }

      for (int local2_2_meaa3a194bb7cf70b = arg1_meaa3a194bb7cf70b.getMinBlockX();
         local2_2_meaa3a194bb7cf70b <= arg1_meaa3a194bb7cf70b.getMaxBlockX();
         local2_2_meaa3a194bb7cf70b++
      ) {
         for (int local3_3_meaa3a194bb7cf70b = arg1_meaa3a194bb7cf70b.getMinBlockZ();
            local3_3_meaa3a194bb7cf70b <= arg1_meaa3a194bb7cf70b.getMaxBlockZ();
            local3_3_meaa3a194bb7cf70b++
         ) {
            BlockPos local4_4_meaa3a194bb7cf70b = getOverworldRespawnPos(arg0_meaa3a194bb7cf70b, local2_2_meaa3a194bb7cf70b, local3_3_meaa3a194bb7cf70b);
            if (local4_4_meaa3a194bb7cf70b != null) {
               return local4_4_meaa3a194bb7cf70b;
            }
         }
      }

      return null;
   }

   @Nullable
   protected static BlockPos getOverworldRespawnPos(ServerLevel arg0_m6aa57afebed916c8, int arg1_m6aa57afebed916c8, int arg2_m6aa57afebed916c8) {
      boolean local3_1_m6aa57afebed916c8 = arg0_m6aa57afebed916c8.dimensionType().hasCeiling();
      LevelChunk local4_2_m6aa57afebed916c8 = arg0_m6aa57afebed916c8.getChunk(
         SectionPos.blockToSectionCoord(arg1_m6aa57afebed916c8), SectionPos.blockToSectionCoord(arg2_m6aa57afebed916c8)
      );
      int local5_5_m6aa57afebed916c8 = local3_1_m6aa57afebed916c8
         ? arg0_m6aa57afebed916c8.getChunkSource().getGenerator().getSpawnHeight(arg0_m6aa57afebed916c8)
         : local4_2_m6aa57afebed916c8.getHeight(Heightmap.Types.MOTION_BLOCKING, arg1_m6aa57afebed916c8 & 15, arg2_m6aa57afebed916c8 & 15);
      if (local5_5_m6aa57afebed916c8 < arg0_m6aa57afebed916c8.getMinY()) {
         return null;
      }

      int local6_7_m6aa57afebed916c8 = local4_2_m6aa57afebed916c8.getHeight(
         Heightmap.Types.WORLD_SURFACE, arg1_m6aa57afebed916c8 & 15, arg2_m6aa57afebed916c8 & 15
      );
      if (local6_7_m6aa57afebed916c8 <= local5_5_m6aa57afebed916c8
         && local6_7_m6aa57afebed916c8
            > local4_2_m6aa57afebed916c8.getHeight(Heightmap.Types.OCEAN_FLOOR, arg1_m6aa57afebed916c8 & 15, arg2_m6aa57afebed916c8 & 15)) {
         return null;
      }

      BlockPos.MutableBlockPos local7_9_m6aa57afebed916c8 = new BlockPos.MutableBlockPos();

      for (int local8_10_m6aa57afebed916c8 = local5_5_m6aa57afebed916c8 + 1;
         local8_10_m6aa57afebed916c8 >= arg0_m6aa57afebed916c8.getMinY();
         local8_10_m6aa57afebed916c8--
      ) {
         local7_9_m6aa57afebed916c8.set(arg1_m6aa57afebed916c8, local8_10_m6aa57afebed916c8, arg2_m6aa57afebed916c8);
         BlockState local9_11_m6aa57afebed916c8 = arg0_m6aa57afebed916c8.getBlockState(local7_9_m6aa57afebed916c8);
         if (!local9_11_m6aa57afebed916c8.getFluidState().isEmpty()) {
            break;
         }

         if (Block.isFaceFull(local9_11_m6aa57afebed916c8.getCollisionShape(arg0_m6aa57afebed916c8, local7_9_m6aa57afebed916c8), Direction.UP)) {
            return local7_9_m6aa57afebed916c8.above().immutable();
         }
      }

      return null;
   }
}
