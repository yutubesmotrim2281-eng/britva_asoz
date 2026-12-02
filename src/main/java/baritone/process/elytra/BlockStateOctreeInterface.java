package baritone.process.elytra;

import dev.babbaj.pathfinder.NetherPathfinder;
import dev.babbaj.pathfinder.Octree;

public final class BlockStateOctreeInterface {
   private final NetherPathfinderContext context;
   private final long contextPtr;
   transient long chunkPtr;
   private int prevChunkX = Integer.MAX_VALUE;
   private int prevChunkZ = Integer.MAX_VALUE;

   public boolean get0(int arg0_m2ffb67e30c879880, int arg1_m2ffb67e30c879880, int arg2_m2ffb67e30c879880) {
      if ((arg1_m2ffb67e30c879880 | 127 - arg1_m2ffb67e30c879880) < 0) {
         return false;
      }

      int local4_2_m2ffb67e30c879880 = arg0_m2ffb67e30c879880 >> 4;
      int local5_3_m2ffb67e30c879880 = arg2_m2ffb67e30c879880 >> 4;
      if (this.chunkPtr == 0L | (local4_2_m2ffb67e30c879880 ^ this.prevChunkX | local5_3_m2ffb67e30c879880 ^ this.prevChunkZ) != 0) {
         this.prevChunkX = local4_2_m2ffb67e30c879880;
         this.prevChunkZ = local5_3_m2ffb67e30c879880;
         this.chunkPtr = NetherPathfinder.getOrCreateChunk(this.contextPtr, local4_2_m2ffb67e30c879880, local5_3_m2ffb67e30c879880);
      }

      return Octree.getBlock(this.chunkPtr, arg0_m2ffb67e30c879880 & 15, arg1_m2ffb67e30c879880 & 127, arg2_m2ffb67e30c879880 & 15);
   }

   public BlockStateOctreeInterface(NetherPathfinderContext arg0_m3c52cd89e2518ebd) {
      this.context = arg0_m3c52cd89e2518ebd;
      this.contextPtr = arg0_m3c52cd89e2518ebd.context;
   }
}
