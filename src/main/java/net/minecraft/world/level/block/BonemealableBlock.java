package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

public interface BonemealableBlock {
   default BlockPos getParticlePos(BlockPos var1) {
      return switch (this.getType()) {
         case NEIGHBOR_SPREADER -> var1.above();
         case GROWER -> var1;
      };
   }

   boolean isBonemealSuccess(Level var1, RandomSource var2, BlockPos var3, BlockState var4);

   default BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.GROWER;
   }

   boolean isValidBonemealTarget(LevelReader var1, BlockPos var2, BlockState var3);

   void performBonemeal(ServerLevel var1, RandomSource var2, BlockPos var3, BlockState var4);

   enum Type {
      NEIGHBOR_SPREADER,
      GROWER;
   }
}
