package baritone.utils.accessor;

import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.world.level.chunk.LevelChunk;

public interface IChunkArray {
   int centerX();

   int centerZ();

   void copyFrom(IChunkArray var1);

   int viewDistance();

   AtomicReferenceArray<LevelChunk> getChunks();
}
