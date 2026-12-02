package baritone.api.event.events;

import baritone.api.utils.Pair;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockChangeEvent {
   private final ChunkPos chunk;
   private final List<Pair<BlockPos, BlockState>> blocks;

   public List<Pair<BlockPos, BlockState>> getBlocks() {
      return this.blocks;
   }

   public BlockChangeEvent(ChunkPos arg0_m314d8a00dc6b95df, List<Pair<BlockPos, BlockState>> arg1_m314d8a00dc6b95df) {
      this.chunk = arg0_m314d8a00dc6b95df;
      this.blocks = arg1_m314d8a00dc6b95df;
   }

   public ChunkPos getChunkPos() {
      return this.chunk;
   }
}
