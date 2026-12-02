package net.minecraft.world.level;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

public interface LevelWriter {
   boolean destroyBlock(BlockPos var1, boolean var2, @Nullable Entity var3, int var4);

   boolean removeBlock(BlockPos var1, boolean var2);

   default boolean setBlock(BlockPos arg0_mf4a3abd18bfa7d7f, BlockState arg1_mf4a3abd18bfa7d7f, int arg2_mf4a3abd18bfa7d7f) {
      return this.setBlock(arg0_mf4a3abd18bfa7d7f, arg1_mf4a3abd18bfa7d7f, arg2_mf4a3abd18bfa7d7f, 512);
   }

   default boolean addFreshEntity(Entity arg0_m819b0bfb0a50fe9d) {
      return false;
   }

   boolean setBlock(BlockPos var1, BlockState var2, int var3, int var4);

   default boolean destroyBlock(BlockPos arg0_m9faccb177d6f6f13, boolean arg1_m9faccb177d6f6f13, @Nullable Entity arg2_m9faccb177d6f6f13) {
      return this.destroyBlock(arg0_m9faccb177d6f6f13, arg1_m9faccb177d6f6f13, arg2_m9faccb177d6f6f13, 512);
   }

   default boolean destroyBlock(BlockPos arg0_m96073e8116653d2b, boolean arg1_m96073e8116653d2b) {
      return this.destroyBlock(arg0_m96073e8116653d2b, arg1_m96073e8116653d2b, null);
   }
}
