package net.minecraft.server.level;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

public record ColumnPos(int x, int z) {
   private static final long COORD_BITS = 32L;
   private static final long COORD_MASK = 4294967295L;

   public static int getZ(long arg0_m19c18bf464571783) {
      return (int)(arg0_m19c18bf464571783 >>> 32 & 4294967295L);
   }

   public long toLong() {
      return asLong(this.x, this.z);
   }

   @Override
   public int hashCode() {
      return ChunkPos.hash(this.x, this.z);
   }

   public static int getX(long arg0_mca3235ba605fd3ce) {
      return (int)(arg0_mca3235ba605fd3ce & 4294967295L);
   }

   public ChunkPos toChunkPos() {
      return new ChunkPos(SectionPos.blockToSectionCoord(this.x), SectionPos.blockToSectionCoord(this.z));
   }

   public static long asLong(int arg0_mc1450cb6b362f3bf, int arg1_mc1450cb6b362f3bf) {
      return arg0_mc1450cb6b362f3bf & 4294967295L | (arg1_mc1450cb6b362f3bf & 4294967295L) << 32;
   }

   @Override
   public String toString() {
      return "[" + this.x + ", " + this.z + "]";
   }
}
