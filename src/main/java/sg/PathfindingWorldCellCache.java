package sg;

import java.util.Arrays;

public final class PathfindingWorldCellCache implements sg.WorldReachabilitySearch.Cells {
   private static final int STANDABLE_KNOWN = 1;
   private static final int STANDABLE_VALUE = 2;
   private static final int WATER_SURFACE_KNOWN = 4;
   private static final int WATER_SURFACE_VALUE = 8;
   private static final int AIR_CELL_KNOWN = 16;
   private static final int AIR_CELL_VALUE = 32;
   private static final int FLOOR_HEIGHT_KNOWN = 64;
   private final sg.PathfindingWorldCellCache.Probe probe;
   private long[] sectionKeys = new long[256];
   private sg.PathfindingWorldCellCache.Section[] sections = new sg.PathfindingWorldCellCache.Section[256];
   private int sectionCount;
   private final sg.PathfindingWorldCellCache.Section[] directSections = new sg.PathfindingWorldCellCache.Section[512];
   private int generation = 1;
   private int minX;
   private int minY;
   private int minZ;
   private int maxX;
   private int maxY;
   private int maxZ;
   private boolean hasActiveBounds;
   private boolean activeBoundsDirty = true;
   public long queryCount;
   public long cacheMissCount;
   private int[] invalidChunkX = new int[16];
   private int[] invalidChunkZ = new int[16];
   private static final long SECTION_X_MASK = 4194303L;
   private static final long SECTION_Z_MASK = 4194303L;
   private static final long SECTION_Y_MASK = 1048575L;
   private static final long HASH_MULTIPLIER = -49064778989728563L;

   private void removeSectionAt(int index) {
      sg.PathfindingWorldCellCache.Section section = this.sections[index];
      int directIndex = (section.x & 7) << 6 | (section.z & 7) << 3 | section.y & 7;
      if (this.directSections[directIndex] == section) {
         this.directSections[directIndex] = null;
      }

      int mask = this.sectionKeys.length - 1;
      this.sections[index] = null;
      this.sectionCount--;
      int scanIndex = index;

      while (true) {
         scanIndex = scanIndex + 1 & mask;
         if (this.sections[scanIndex] == null) {
            return;
         }

         int homeIndex = hashKey(this.sectionKeys[scanIndex]) & mask;
         if (index <= scanIndex
            ? homeIndex <= index || homeIndex > scanIndex
            : homeIndex <= index && homeIndex > scanIndex) {
            this.sectionKeys[index] = this.sectionKeys[scanIndex];
            this.sections[index] = this.sections[scanIndex];
            this.sections[scanIndex] = null;
            index = scanIndex;
         }
      }
   }

   private void insertSection(long key, sg.PathfindingWorldCellCache.Section section) {
      if ((this.sectionCount + 1) * 2 > this.sectionKeys.length) {
         this.growTable();
      }

      int mask = this.sectionKeys.length - 1;
      int index = hashKey(key) & mask;

      while (this.sections[index] != null) {
         index = index + 1 & mask;
      }

      this.sectionKeys[index] = key;
      this.sections[index] = section;
      this.sectionCount++;
   }

   public void clear() {
      Arrays.fill(this.sections, null);
      Arrays.fill(this.directSections, null);
      this.sectionCount = 0;
      this.activeBoundsDirty = true;
   }

   private void growTable() {
      long[] oldKeys = this.sectionKeys;
      sg.PathfindingWorldCellCache.Section[] oldSections = this.sections;
      this.sectionKeys = new long[oldKeys.length * 2];
      this.sections = new sg.PathfindingWorldCellCache.Section[oldSections.length * 2];
      int mask = this.sectionKeys.length - 1;

      for (int oldIndex = 0; oldIndex < oldKeys.length; oldIndex++) {
         if (oldSections[oldIndex] != null) {
            int index = hashKey(oldKeys[oldIndex]) & mask;

            while (this.sections[index] != null) {
               index = index + 1 & mask;
            }

            this.sectionKeys[index] = oldKeys[oldIndex];
            this.sections[index] = oldSections[oldIndex];
         }
      }
   }

   @Override
   public double floorHeightOffset(int x, int y, int z) {
      this.queryCount++;
      sg.PathfindingWorldCellCache.Section section = this.sectionForCell(x, y, z);
      if (section == null) {
         return this.probe.floorHeightOffset(x, y, z);
      }

      int cellIndex = (y & 15) << 8 | (z & 15) << 4 | x & 15;
      int flags = section.flags[cellIndex];
      if (section.floorHeightOffsets == null) {
         section.floorHeightOffsets = new float[4096];
      }

      if ((flags & 64) == 0) {
         this.cacheMissCount++;
         section.floorHeightOffsets[cellIndex] = (float)this.probe.floorHeightOffset(x, y, z);
         section.flags[cellIndex] = (byte)(flags | 64);
      }

      return section.floorHeightOffsets[cellIndex];
   }

   private void invalidateCell(int x, int y, int z) {
      int sectionIndex = this.findSectionIndex(packSectionKey(x >> 4, y >> 4, z >> 4));
      if (sectionIndex >= 0) {
         this.sections[sectionIndex].flags[(y & 15) << 8 | (z & 15) << 4 | x & 15] = 0;
      }
   }

   public void setActiveBounds(
      int minX,
      int minY,
      int minZ,
      int maxX,
      int maxY,
      int maxZ
   ) {
      this.minX = minX;
      this.minY = minY;
      this.minZ = minZ;
      this.maxX = maxX;
      this.maxY = maxY;
      this.maxZ = maxZ;
      this.hasActiveBounds = true;
      this.activeBoundsDirty = false;
   }

   private static int hashKey(long key) {
      key ^= key >>> 33;
      key *= HASH_MULTIPLIER;
      key ^= key >>> 33;
      return (int)key;
   }

   public void invalidateBlockNeighborhood(int x, int y, int z) {
      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
            for (int offsetY = -2; offsetY <= 2; offsetY++) {
               this.invalidateCell(
                  x + offsetX,
                  y + offsetY,
                  z + offsetZ
               );
            }
         }
      }

      if (this.hasActiveBounds
         && x >= this.minX
         && x <= this.maxX
         && y >= this.minY
         && y <= this.maxY
         && z >= this.minZ
         && z <= this.maxZ) {
         this.activeBoundsDirty = true;
      }
   }

   @Override
   public boolean isWaterSurface(int x, int y, int z) {
      this.queryCount++;
      sg.PathfindingWorldCellCache.Section section = this.sectionForCell(x, y, z);
      if (section == null) {
         return this.probe.isWaterSurface(x, y, z);
      }

      int cellIndex = (y & 15) << 8 | (z & 15) << 4 | x & 15;
      int flags = section.flags[cellIndex];
      if ((flags & 4) != 0) {
         return (flags & 8) != 0;
      }

      this.cacheMissCount++;
      boolean waterSurface = this.probe.isWaterSurface(x, y, z);
      section.flags[cellIndex] = (byte)(flags | 4 | (waterSurface ? 8 : 0));
      return waterSurface;
   }

   public void trimToChunkRadius(int blockX, int blockZ, int radiusChunks) {
      int chunkX = blockX >> 4;
      int chunkZ = blockZ >> 4;
      int index = 0;

      while (index < this.sections.length) {
         sg.PathfindingWorldCellCache.Section section = this.sections[index];
         if (section == null
            || Math.abs(section.x - chunkX) <= radiusChunks
               && Math.abs(section.z - chunkZ) <= radiusChunks) {
            index++;
         } else {
            this.removeSectionAt(index);
         }
      }
   }

   public void validateChunkIdentities() {
      this.generation++;
      int invalidCount = 0;

      for (sg.PathfindingWorldCellCache.Section section : this.sections) {
         if (section != null) {
            if (section.chunkIdentity == this.probe.chunkIdentity(section.x, section.z)) {
               section.generation = this.generation;
            } else {
               if (invalidCount == this.invalidChunkX.length) {
                  this.invalidChunkX = Arrays.copyOf(this.invalidChunkX, invalidCount * 2);
                  this.invalidChunkZ = Arrays.copyOf(this.invalidChunkZ, invalidCount * 2);
               }

               this.invalidChunkX[invalidCount] = section.x;
               this.invalidChunkZ[invalidCount] = section.z;
               invalidCount++;
            }
         }
      }

      for (int index = 0; index < invalidCount; index++) {
         this.invalidateChunkNeighborhood(this.invalidChunkX[index], this.invalidChunkZ[index]);
      }
   }

   @Override
   public boolean isStandable(int x, int y, int z) {
      this.queryCount++;
      sg.PathfindingWorldCellCache.Section section = this.sectionForCell(x, y, z);
      if (section == null) {
         return this.probe.isStandable(x, y, z);
      }

      int cellIndex = (y & 15) << 8 | (z & 15) << 4 | x & 15;
      int flags = section.flags[cellIndex];
      if ((flags & 1) != 0) {
         return (flags & 2) != 0;
      }

      this.cacheMissCount++;
      boolean standable = this.probe.isStandable(x, y, z);
      section.flags[cellIndex] = (byte)(flags | 1 | (standable ? 2 : 0));
      return standable;
   }

   public boolean isActiveBoundsDirty() {
      return this.activeBoundsDirty;
   }

   public void invalidateChunkNeighborhood(int chunkX, int chunkZ) {
      int index = 0;

      while (index < this.sections.length) {
         sg.PathfindingWorldCellCache.Section section = this.sections[index];
         if (section != null
            && Math.abs(section.x - chunkX) <= 1
            && Math.abs(section.z - chunkZ) <= 1) {
            this.removeSectionAt(index);
         } else {
            index++;
         }
      }

      if (this.hasActiveBounds
         && (chunkX + 2) * 16 > this.minX
         && (chunkX - 1) * 16 <= this.maxX
         && (chunkZ + 2) * 16 > this.minZ
         && (chunkZ - 1) * 16 <= this.maxZ) {
         this.activeBoundsDirty = true;
      }
   }

   private sg.PathfindingWorldCellCache.Section sectionForCell(int x, int y, int z) {
      int sectionX = x >> 4;
      int sectionY = y >> 4;
      int sectionZ = z >> 4;
      int directIndex = (sectionX & 7) << 6 | (sectionZ & 7) << 3 | sectionY & 7;
      sg.PathfindingWorldCellCache.Section section = this.directSections[directIndex];
      if (section != null
         && section.x == sectionX
         && section.y == sectionY
         && section.z == sectionZ
         && section.generation == this.generation) {
         return section;
      }

      long key = packSectionKey(sectionX, sectionY, sectionZ);
      int index = this.findSectionIndex(key);
      section = index < 0 ? null : this.sections[index];
      if (section != null && section.generation == this.generation) {
         this.directSections[directIndex] = section;
         return section;
      }

      Object chunkIdentity = this.probe.chunkIdentity(sectionX, sectionZ);
      if (section != null && section.chunkIdentity != chunkIdentity) {
         this.invalidateChunkNeighborhood(sectionX, sectionZ);
         section = null;
      }

      if (chunkIdentity == null) {
         return null;
      }

      if (section == null) {
         section = new sg.PathfindingWorldCellCache.Section(
            sectionX, sectionY, sectionZ, chunkIdentity
         );
         this.insertSection(key, section);
      }

      section.generation = this.generation;
      this.directSections[directIndex] = section;
      return section;
   }

   public int sectionCount() {
      return this.sectionCount;
   }

   public PathfindingWorldCellCache(sg.PathfindingWorldCellCache.Probe probe) {
      this.probe = probe;
   }

   private int findSectionIndex(long key) {
      int mask = this.sectionKeys.length - 1;

      for (int index = hashKey(key) & mask;
         this.sections[index] != null;
         index = index + 1 & mask
      ) {
         if (this.sectionKeys[index] == key) {
            return index;
         }
      }

      return -1;
   }

   @Override
   public boolean isAirCell(int x, int y, int z) {
      this.queryCount++;
      sg.PathfindingWorldCellCache.Section section = this.sectionForCell(x, y, z);
      if (section == null) {
         return this.probe.isAirCell(x, y, z);
      }

      int cellIndex = (y & 15) << 8 | (z & 15) << 4 | x & 15;
      int flags = section.flags[cellIndex];
      if ((flags & 16) != 0) {
         return (flags & 32) != 0;
      }

      this.cacheMissCount++;
      boolean airCell = this.probe.isAirCell(x, y, z);
      section.flags[cellIndex] = (byte)(flags | 16 | (airCell ? 32 : 0));
      return airCell;
   }

   private static long packSectionKey(int x, int y, int z) {
      return (x & SECTION_X_MASK) << 42 | (z & SECTION_Z_MASK) << 20 | y & SECTION_Y_MASK;
   }

   public interface Probe {
      boolean isStandable(int x, int y, int z);

      double floorHeightOffset(int x, int y, int z);

      boolean isWaterSurface(int x, int y, int z);

      Object chunkIdentity(int chunkX, int chunkZ);

      boolean isAirCell(int x, int y, int z);
   }

   private static final class Section {
      final int x;
      final int y;
      final int z;
      Object chunkIdentity;
      int generation;
      final byte[] flags = new byte[4096];
      float[] floorHeightOffsets;

      Section(int x, int y, int z, Object chunkIdentity) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.chunkIdentity = chunkIdentity;
      }
   }
}
