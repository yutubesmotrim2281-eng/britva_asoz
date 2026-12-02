package baritone.api.cache;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface IBlockTypeAccess {
   BlockState getBlock(int var1, int var2, int var3);

   default BlockState getBlock(BlockPos arg0_md4fe51ec2341b88b) {
      return this.getBlock(arg0_md4fe51ec2341b88b.getX(), arg0_md4fe51ec2341b88b.getY(), arg0_md4fe51ec2341b88b.getZ());
   }
}
