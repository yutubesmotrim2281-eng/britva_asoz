package net.minecraft.world.level;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;

public final class NoiseColumn implements BlockColumn {
   private final int minY;
   private final BlockState[] column;

   @Override
   public void setBlock(int arg0_m5a4f1a007c7a0bf8, BlockState arg1_m5a4f1a007c7a0bf8) {
      int local3_1_m5a4f1a007c7a0bf8 = arg0_m5a4f1a007c7a0bf8 - this.minY;
      if (local3_1_m5a4f1a007c7a0bf8 >= 0 && local3_1_m5a4f1a007c7a0bf8 < this.column.length) {
         this.column[local3_1_m5a4f1a007c7a0bf8] = arg1_m5a4f1a007c7a0bf8;
      } else {
         throw new IllegalArgumentException("Outside of column height: " + arg0_m5a4f1a007c7a0bf8);
      }
   }

   public NoiseColumn(int arg0_m25482d0823395fe9, BlockState[] arg1_m25482d0823395fe9) {
      this.minY = arg0_m25482d0823395fe9;
      this.column = arg1_m25482d0823395fe9;
   }

   @Override
   public BlockState getBlock(int arg0_mc1d3837ed3a9de93) {
      int local2_1_mc1d3837ed3a9de93 = arg0_mc1d3837ed3a9de93 - this.minY;
      return local2_1_mc1d3837ed3a9de93 >= 0 && local2_1_mc1d3837ed3a9de93 < this.column.length
         ? this.column[local2_1_mc1d3837ed3a9de93]
         : Blocks.AIR.defaultBlockState();
   }
}
