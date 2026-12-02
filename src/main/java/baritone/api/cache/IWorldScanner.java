package baritone.api.cache;

import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.IPlayerContext;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;

public interface IWorldScanner {
   int repack(IPlayerContext var1, int var2);

   default List<BlockPos> scanChunk(
      IPlayerContext arg0_m0560d2ed2862cf5a,
      List<Block> arg1_m0560d2ed2862cf5a,
      ChunkPos arg2_m0560d2ed2862cf5a,
      int arg3_m0560d2ed2862cf5a,
      int arg4_m0560d2ed2862cf5a
   ) {
      return this.scanChunk(
         arg0_m0560d2ed2862cf5a, new BlockOptionalMetaLookup(arg1_m0560d2ed2862cf5a), arg2_m0560d2ed2862cf5a, arg3_m0560d2ed2862cf5a, arg4_m0560d2ed2862cf5a
      );
   }

   default List<BlockPos> scanChunkRadius(
      IPlayerContext arg0_m5b7fd60f8785c031,
      List<Block> arg1_m5b7fd60f8785c031,
      int arg2_m5b7fd60f8785c031,
      int arg3_m5b7fd60f8785c031,
      int arg4_m5b7fd60f8785c031
   ) {
      return this.scanChunkRadius(
         arg0_m5b7fd60f8785c031,
         new BlockOptionalMetaLookup(arg1_m5b7fd60f8785c031.toArray(new Block[0])),
         arg2_m5b7fd60f8785c031,
         arg3_m5b7fd60f8785c031,
         arg4_m5b7fd60f8785c031
      );
   }

   int repack(IPlayerContext var1);

   List<BlockPos> scanChunk(IPlayerContext var1, BlockOptionalMetaLookup var2, ChunkPos var3, int var4, int var5);

   List<BlockPos> scanChunkRadius(IPlayerContext var1, BlockOptionalMetaLookup var2, int var3, int var4, int var5);
}
