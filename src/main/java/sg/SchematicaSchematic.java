package sg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface SchematicaSchematic {
   int getHeight();

   int getWidth();

   int getLength();

   BlockState getBlockState(BlockPos position);
}
