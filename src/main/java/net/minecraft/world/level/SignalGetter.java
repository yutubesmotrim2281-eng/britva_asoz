package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

public interface SignalGetter extends BlockGetter {
   Direction[] DIRECTIONS = Direction.values();

   default boolean hasNeighborSignal(BlockPos arg0_m1bda5ec71caa7ddf) {
      if (this.getSignal(arg0_m1bda5ec71caa7ddf.below(), Direction.DOWN) > 0) {
         return true;
      } else if (this.getSignal(arg0_m1bda5ec71caa7ddf.above(), Direction.UP) > 0) {
         return true;
      } else if (this.getSignal(arg0_m1bda5ec71caa7ddf.north(), Direction.NORTH) > 0) {
         return true;
      } else if (this.getSignal(arg0_m1bda5ec71caa7ddf.south(), Direction.SOUTH) > 0) {
         return true;
      } else {
         return this.getSignal(arg0_m1bda5ec71caa7ddf.west(), Direction.WEST) > 0 ? true : this.getSignal(arg0_m1bda5ec71caa7ddf.east(), Direction.EAST) > 0;
      }
   }

   default int getDirectSignalTo(BlockPos arg0_m844e08e359d697d3) {
      int local2_1_m844e08e359d697d3 = 0;
      local2_1_m844e08e359d697d3 = Math.max(local2_1_m844e08e359d697d3, this.getDirectSignal(arg0_m844e08e359d697d3.below(), Direction.DOWN));
      if (local2_1_m844e08e359d697d3 >= 15) {
         return local2_1_m844e08e359d697d3;
      }

      local2_1_m844e08e359d697d3 = Math.max(local2_1_m844e08e359d697d3, this.getDirectSignal(arg0_m844e08e359d697d3.above(), Direction.UP));
      if (local2_1_m844e08e359d697d3 >= 15) {
         return local2_1_m844e08e359d697d3;
      }

      local2_1_m844e08e359d697d3 = Math.max(local2_1_m844e08e359d697d3, this.getDirectSignal(arg0_m844e08e359d697d3.north(), Direction.NORTH));
      if (local2_1_m844e08e359d697d3 >= 15) {
         return local2_1_m844e08e359d697d3;
      }

      local2_1_m844e08e359d697d3 = Math.max(local2_1_m844e08e359d697d3, this.getDirectSignal(arg0_m844e08e359d697d3.south(), Direction.SOUTH));
      if (local2_1_m844e08e359d697d3 >= 15) {
         return local2_1_m844e08e359d697d3;
      }

      local2_1_m844e08e359d697d3 = Math.max(local2_1_m844e08e359d697d3, this.getDirectSignal(arg0_m844e08e359d697d3.west(), Direction.WEST));
      if (local2_1_m844e08e359d697d3 >= 15) {
         return local2_1_m844e08e359d697d3;
      }

      local2_1_m844e08e359d697d3 = Math.max(local2_1_m844e08e359d697d3, this.getDirectSignal(arg0_m844e08e359d697d3.east(), Direction.EAST));
      return local2_1_m844e08e359d697d3 >= 15 ? local2_1_m844e08e359d697d3 : local2_1_m844e08e359d697d3;
   }

   default int getDirectSignal(BlockPos arg0_m80ff019fc40a8325, Direction arg1_m80ff019fc40a8325) {
      return this.getBlockState(arg0_m80ff019fc40a8325).getDirectSignal(this, arg0_m80ff019fc40a8325, arg1_m80ff019fc40a8325);
   }

   default boolean hasSignal(BlockPos arg0_m98c9b1bacfda5555, Direction arg1_m98c9b1bacfda5555) {
      return this.getSignal(arg0_m98c9b1bacfda5555, arg1_m98c9b1bacfda5555) > 0;
   }

   default int getSignal(BlockPos arg0_mae484e0991e25d53, Direction arg1_mae484e0991e25d53) {
      BlockState local3_1_mae484e0991e25d53 = this.getBlockState(arg0_mae484e0991e25d53);
      int local4_2_mae484e0991e25d53 = local3_1_mae484e0991e25d53.getSignal(this, arg0_mae484e0991e25d53, arg1_mae484e0991e25d53);
      return local3_1_mae484e0991e25d53.isRedstoneConductor(this, arg0_mae484e0991e25d53)
         ? Math.max(local4_2_mae484e0991e25d53, this.getDirectSignalTo(arg0_mae484e0991e25d53))
         : local4_2_mae484e0991e25d53;
   }

   default int getBestNeighborSignal(BlockPos arg0_md002d33c65fc3114) {
      int local2_1_md002d33c65fc3114 = 0;

      for (Direction local6_3_md002d33c65fc3114 : DIRECTIONS) {
         int local7_4_md002d33c65fc3114 = this.getSignal(arg0_md002d33c65fc3114.relative(local6_3_md002d33c65fc3114), local6_3_md002d33c65fc3114);
         if (local7_4_md002d33c65fc3114 >= 15) {
            return 15;
         }

         if (local7_4_md002d33c65fc3114 > local2_1_md002d33c65fc3114) {
            local2_1_md002d33c65fc3114 = local7_4_md002d33c65fc3114;
         }
      }

      return local2_1_md002d33c65fc3114;
   }

   default int getControlInputSignal(BlockPos arg0_mfe49f6ba937f66b6, Direction arg1_mfe49f6ba937f66b6, boolean arg2_mfe49f6ba937f66b6) {
      BlockState local4_1_mfe49f6ba937f66b6 = this.getBlockState(arg0_mfe49f6ba937f66b6);
      if (arg2_mfe49f6ba937f66b6) {
         return DiodeBlock.isDiode(local4_1_mfe49f6ba937f66b6) ? this.getDirectSignal(arg0_mfe49f6ba937f66b6, arg1_mfe49f6ba937f66b6) : 0;
      } else if (local4_1_mfe49f6ba937f66b6.is(Blocks.REDSTONE_BLOCK)) {
         return 15;
      } else if (local4_1_mfe49f6ba937f66b6.is(Blocks.REDSTONE_WIRE)) {
         return local4_1_mfe49f6ba937f66b6.getValue(RedStoneWireBlock.POWER);
      } else {
         return local4_1_mfe49f6ba937f66b6.isSignalSource() ? this.getDirectSignal(arg0_mfe49f6ba937f66b6, arg1_mfe49f6ba937f66b6) : 0;
      }
   }
}
