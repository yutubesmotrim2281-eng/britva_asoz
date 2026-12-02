package net.minecraft.world.level.portal;

import java.util.Comparator;
import java.util.Optional;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

public class PortalForcer {
   public static final int TICKET_RADIUS = 3;
   private static final int NETHER_PORTAL_RADIUS = 16;
   private static final int OVERWORLD_PORTAL_RADIUS = 128;
   private static final int FRAME_HEIGHT = 5;
   private static final int FRAME_WIDTH = 4;
   private static final int FRAME_BOX = 3;
   private static final int FRAME_HEIGHT_START = -1;
   private static final int FRAME_HEIGHT_END = 4;
   private static final int FRAME_WIDTH_START = -1;
   private static final int FRAME_WIDTH_END = 3;
   private static final int FRAME_BOX_START = -1;
   private static final int FRAME_BOX_END = 2;
   private static final int NOTHING_FOUND = -1;
   private final ServerLevel level;

   private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos arg0_m00280411690f8b10) {
      BlockState local2_1_m00280411690f8b10 = this.level.getBlockState(arg0_m00280411690f8b10);
      return local2_1_m00280411690f8b10.canBeReplaced() && local2_1_m00280411690f8b10.getFluidState().isEmpty();
   }

   private boolean canHostFrame(
      BlockPos arg0_m9e0ec4ed068dd31b, BlockPos.MutableBlockPos arg1_m9e0ec4ed068dd31b, Direction arg2_m9e0ec4ed068dd31b, int arg3_m9e0ec4ed068dd31b
   ) {
      Direction local5_1_m9e0ec4ed068dd31b = arg2_m9e0ec4ed068dd31b.getClockWise();

      for (int local6_2_m9e0ec4ed068dd31b = -1; local6_2_m9e0ec4ed068dd31b < 3; local6_2_m9e0ec4ed068dd31b++) {
         for (int local7_3_m9e0ec4ed068dd31b = -1; local7_3_m9e0ec4ed068dd31b < 4; local7_3_m9e0ec4ed068dd31b++) {
            arg1_m9e0ec4ed068dd31b.setWithOffset(
               arg0_m9e0ec4ed068dd31b,
               arg2_m9e0ec4ed068dd31b.getStepX() * local6_2_m9e0ec4ed068dd31b + local5_1_m9e0ec4ed068dd31b.getStepX() * arg3_m9e0ec4ed068dd31b,
               local7_3_m9e0ec4ed068dd31b,
               arg2_m9e0ec4ed068dd31b.getStepZ() * local6_2_m9e0ec4ed068dd31b + local5_1_m9e0ec4ed068dd31b.getStepZ() * arg3_m9e0ec4ed068dd31b
            );
            if (local7_3_m9e0ec4ed068dd31b < 0 && !this.level.getBlockState(arg1_m9e0ec4ed068dd31b).isSolid()) {
               return false;
            }

            if (local7_3_m9e0ec4ed068dd31b >= 0 && !this.canPortalReplaceBlock(arg1_m9e0ec4ed068dd31b)) {
               return false;
            }
         }
      }

      return true;
   }

   public Optional<BlockPos> findClosestPortalPosition(BlockPos arg0_me5f68ef05cf9115c, boolean arg1_me5f68ef05cf9115c, WorldBorder arg2_me5f68ef05cf9115c) {
      PoiManager local4_1_me5f68ef05cf9115c = this.level.getPoiManager();
      int local5_4_me5f68ef05cf9115c = arg1_me5f68ef05cf9115c ? 16 : 128;
      local4_1_me5f68ef05cf9115c.ensureLoadedAndValid(this.level, arg0_me5f68ef05cf9115c, local5_4_me5f68ef05cf9115c);
      return local4_1_me5f68ef05cf9115c.getInSquare(
            arg0_mfa959f4f5945c1f3 -> arg0_mfa959f4f5945c1f3.is(PoiTypes.NETHER_PORTAL),
            arg0_me5f68ef05cf9115c,
            local5_4_me5f68ef05cf9115c,
            PoiManager.Occupancy.ANY
         )
         .map(PoiRecord::getPos)
         .filter(arg2_me5f68ef05cf9115c::isWithinBounds)
         .filter(arg0_m446b3de0189b8a56 -> this.level.getBlockState(arg0_m446b3de0189b8a56).hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
         .min(
            Comparator.<BlockPos>comparingDouble(arg1_m1e2f2037f1501465 -> arg1_m1e2f2037f1501465.distSqr(arg0_me5f68ef05cf9115c))
               .thenComparingInt(Vec3i::getY)
         );
   }

   public PortalForcer(ServerLevel arg0_mf87fb3a678727d9f) {
      this.level = arg0_mf87fb3a678727d9f;
   }

   public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos arg0_md0faa7f87c30dfa5, Direction.Axis arg1_md0faa7f87c30dfa5) {
      Direction local3_1_md0faa7f87c30dfa5 = Direction.get(Direction.AxisDirection.POSITIVE, arg1_md0faa7f87c30dfa5);
      double local4_2_md0faa7f87c30dfa5 = -1.0;
      BlockPos local6_3_md0faa7f87c30dfa5 = null;
      double local7_4_md0faa7f87c30dfa5 = -1.0;
      BlockPos local9_5_md0faa7f87c30dfa5 = null;
      WorldBorder local10_6_md0faa7f87c30dfa5 = this.level.getWorldBorder();
      int local11_7_md0faa7f87c30dfa5 = Math.min(this.level.getMaxY(), this.level.getMinY() + this.level.getLogicalHeight() - 1);
      int local12_8_md0faa7f87c30dfa5 = 1;
      BlockPos.MutableBlockPos local13_9_md0faa7f87c30dfa5 = arg0_md0faa7f87c30dfa5.mutable();

      for (BlockPos.MutableBlockPos local15_11_md0faa7f87c30dfa5 : BlockPos.spiralAround(arg0_md0faa7f87c30dfa5, 16, Direction.EAST, Direction.SOUTH)) {
         int local16_12_md0faa7f87c30dfa5 = Math.min(
            local11_7_md0faa7f87c30dfa5,
            this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, local15_11_md0faa7f87c30dfa5.getX(), local15_11_md0faa7f87c30dfa5.getZ())
         );
         if (local10_6_md0faa7f87c30dfa5.isWithinBounds(local15_11_md0faa7f87c30dfa5)
            && local10_6_md0faa7f87c30dfa5.isWithinBounds(local15_11_md0faa7f87c30dfa5.move(local3_1_md0faa7f87c30dfa5, 1))) {
            local15_11_md0faa7f87c30dfa5.move(local3_1_md0faa7f87c30dfa5.getOpposite(), 1);

            for (int local17_13_md0faa7f87c30dfa5 = local16_12_md0faa7f87c30dfa5;
               local17_13_md0faa7f87c30dfa5 >= this.level.getMinY();
               local17_13_md0faa7f87c30dfa5--
            ) {
               local15_11_md0faa7f87c30dfa5.setY(local17_13_md0faa7f87c30dfa5);
               if (this.canPortalReplaceBlock(local15_11_md0faa7f87c30dfa5)) {
                  int local18_14_md0faa7f87c30dfa5 = local17_13_md0faa7f87c30dfa5;

                  while (local17_13_md0faa7f87c30dfa5 > this.level.getMinY() && this.canPortalReplaceBlock(local15_11_md0faa7f87c30dfa5.move(Direction.DOWN))) {
                     local17_13_md0faa7f87c30dfa5--;
                  }

                  if (local17_13_md0faa7f87c30dfa5 + 4 <= local11_7_md0faa7f87c30dfa5) {
                     int local19_16_md0faa7f87c30dfa5 = local18_14_md0faa7f87c30dfa5 - local17_13_md0faa7f87c30dfa5;
                     if (local19_16_md0faa7f87c30dfa5 <= 0 || local19_16_md0faa7f87c30dfa5 >= 3) {
                        local15_11_md0faa7f87c30dfa5.setY(local17_13_md0faa7f87c30dfa5);
                        if (this.canHostFrame(local15_11_md0faa7f87c30dfa5, local13_9_md0faa7f87c30dfa5, local3_1_md0faa7f87c30dfa5, 0)) {
                           double local20_18_md0faa7f87c30dfa5 = arg0_md0faa7f87c30dfa5.distSqr(local15_11_md0faa7f87c30dfa5);
                           if (this.canHostFrame(local15_11_md0faa7f87c30dfa5, local13_9_md0faa7f87c30dfa5, local3_1_md0faa7f87c30dfa5, -1)
                              && this.canHostFrame(local15_11_md0faa7f87c30dfa5, local13_9_md0faa7f87c30dfa5, local3_1_md0faa7f87c30dfa5, 1)
                              && (local4_2_md0faa7f87c30dfa5 == -1.0 || local4_2_md0faa7f87c30dfa5 > local20_18_md0faa7f87c30dfa5)) {
                              local4_2_md0faa7f87c30dfa5 = local20_18_md0faa7f87c30dfa5;
                              local6_3_md0faa7f87c30dfa5 = local15_11_md0faa7f87c30dfa5.immutable();
                           }

                           if (local4_2_md0faa7f87c30dfa5 == -1.0
                              && (local7_4_md0faa7f87c30dfa5 == -1.0 || local7_4_md0faa7f87c30dfa5 > local20_18_md0faa7f87c30dfa5)) {
                              local7_4_md0faa7f87c30dfa5 = local20_18_md0faa7f87c30dfa5;
                              local9_5_md0faa7f87c30dfa5 = local15_11_md0faa7f87c30dfa5.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (local4_2_md0faa7f87c30dfa5 == -1.0 && local7_4_md0faa7f87c30dfa5 != -1.0) {
         local6_3_md0faa7f87c30dfa5 = local9_5_md0faa7f87c30dfa5;
         local4_2_md0faa7f87c30dfa5 = local7_4_md0faa7f87c30dfa5;
      }

      if (local4_2_md0faa7f87c30dfa5 == -1.0) {
         int local14_26_md0faa7f87c30dfa5 = Math.max(this.level.getMinY() - -1, 70);
         int local15_27_md0faa7f87c30dfa5 = local11_7_md0faa7f87c30dfa5 - 9;
         if (local15_27_md0faa7f87c30dfa5 < local14_26_md0faa7f87c30dfa5) {
            return Optional.empty();
         }

         local6_3_md0faa7f87c30dfa5 = new BlockPos(
               arg0_md0faa7f87c30dfa5.getX() - local3_1_md0faa7f87c30dfa5.getStepX() * 1,
               Mth.clamp(arg0_md0faa7f87c30dfa5.getY(), local14_26_md0faa7f87c30dfa5, local15_27_md0faa7f87c30dfa5),
               arg0_md0faa7f87c30dfa5.getZ() - local3_1_md0faa7f87c30dfa5.getStepZ() * 1
            )
            .immutable();
         local6_3_md0faa7f87c30dfa5 = local10_6_md0faa7f87c30dfa5.clampToBounds(local6_3_md0faa7f87c30dfa5);
         Direction local16_29_md0faa7f87c30dfa5 = local3_1_md0faa7f87c30dfa5.getClockWise();

         for (int local17_30_md0faa7f87c30dfa5 = -1; local17_30_md0faa7f87c30dfa5 < 2; local17_30_md0faa7f87c30dfa5++) {
            for (int local18_31_md0faa7f87c30dfa5 = 0; local18_31_md0faa7f87c30dfa5 < 2; local18_31_md0faa7f87c30dfa5++) {
               for (int local19_32_md0faa7f87c30dfa5 = -1; local19_32_md0faa7f87c30dfa5 < 3; local19_32_md0faa7f87c30dfa5++) {
                  BlockState local20_35_md0faa7f87c30dfa5 = local19_32_md0faa7f87c30dfa5 < 0
                     ? Blocks.OBSIDIAN.defaultBlockState()
                     : Blocks.AIR.defaultBlockState();
                  local13_9_md0faa7f87c30dfa5.setWithOffset(
                     local6_3_md0faa7f87c30dfa5,
                     local18_31_md0faa7f87c30dfa5 * local3_1_md0faa7f87c30dfa5.getStepX()
                        + local17_30_md0faa7f87c30dfa5 * local16_29_md0faa7f87c30dfa5.getStepX(),
                     local19_32_md0faa7f87c30dfa5,
                     local18_31_md0faa7f87c30dfa5 * local3_1_md0faa7f87c30dfa5.getStepZ()
                        + local17_30_md0faa7f87c30dfa5 * local16_29_md0faa7f87c30dfa5.getStepZ()
                  );
                  this.level.setBlockAndUpdate(local13_9_md0faa7f87c30dfa5, local20_35_md0faa7f87c30dfa5);
               }
            }
         }
      }

      for (int local14_40_md0faa7f87c30dfa5 = -1; local14_40_md0faa7f87c30dfa5 < 3; local14_40_md0faa7f87c30dfa5++) {
         for (int local15_41_md0faa7f87c30dfa5 = -1; local15_41_md0faa7f87c30dfa5 < 4; local15_41_md0faa7f87c30dfa5++) {
            if (local14_40_md0faa7f87c30dfa5 == -1
               || local14_40_md0faa7f87c30dfa5 == 2
               || local15_41_md0faa7f87c30dfa5 == -1
               || local15_41_md0faa7f87c30dfa5 == 3) {
               local13_9_md0faa7f87c30dfa5.setWithOffset(
                  local6_3_md0faa7f87c30dfa5,
                  local14_40_md0faa7f87c30dfa5 * local3_1_md0faa7f87c30dfa5.getStepX(),
                  local15_41_md0faa7f87c30dfa5,
                  local14_40_md0faa7f87c30dfa5 * local3_1_md0faa7f87c30dfa5.getStepZ()
               );
               this.level.setBlock(local13_9_md0faa7f87c30dfa5, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
         }
      }

      BlockState local14_46_md0faa7f87c30dfa5 = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, arg1_md0faa7f87c30dfa5);

      for (int local15_47_md0faa7f87c30dfa5 = 0; local15_47_md0faa7f87c30dfa5 < 2; local15_47_md0faa7f87c30dfa5++) {
         for (int local16_48_md0faa7f87c30dfa5 = 0; local16_48_md0faa7f87c30dfa5 < 3; local16_48_md0faa7f87c30dfa5++) {
            local13_9_md0faa7f87c30dfa5.setWithOffset(
               local6_3_md0faa7f87c30dfa5,
               local15_47_md0faa7f87c30dfa5 * local3_1_md0faa7f87c30dfa5.getStepX(),
               local16_48_md0faa7f87c30dfa5,
               local15_47_md0faa7f87c30dfa5 * local3_1_md0faa7f87c30dfa5.getStepZ()
            );
            this.level.setBlock(local13_9_md0faa7f87c30dfa5, local14_46_md0faa7f87c30dfa5, 18);
         }
      }

      return Optional.of(new BlockUtil.FoundRectangle(local6_3_md0faa7f87c30dfa5.immutable(), 2, 3));
   }
}
