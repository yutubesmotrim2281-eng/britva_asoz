package net.minecraft.server.level;

public enum FullChunkStatus {
   INACCESSIBLE,
   FULL,
   BLOCK_TICKING,
   ENTITY_TICKING;

   public boolean isOrAfter(FullChunkStatus var1) {
      return this.ordinal() >= var1.ordinal();
   }
}
