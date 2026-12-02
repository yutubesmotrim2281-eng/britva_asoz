package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;

public interface LevelHeightAccessor {
   default int getMinSectionY() {
      return SectionPos.blockToSectionCoord(this.getMinY());
   }

   default boolean isInsideBuildHeight(int arg0_m0786da75229b88cb) {
      return arg0_m0786da75229b88cb >= this.getMinY() && arg0_m0786da75229b88cb <= this.getMaxY();
   }

   default int getSectionIndex(int arg0_m71d0214fe123b5cf) {
      return this.getSectionIndexFromSectionY(SectionPos.blockToSectionCoord(arg0_m71d0214fe123b5cf));
   }

   int getMinY();

   default boolean isOutsideBuildHeight(BlockPos arg0_mf108bb5d137d3097) {
      return this.isOutsideBuildHeight(arg0_mf108bb5d137d3097.getY());
   }

   default int getSectionIndexFromSectionY(int arg0_m8b8ba4954e163454) {
      return arg0_m8b8ba4954e163454 - this.getMinSectionY();
   }

   default int getSectionYFromSectionIndex(int arg0_m95047f5727bc5cd6) {
      return arg0_m95047f5727bc5cd6 + this.getMinSectionY();
   }

   default int getMaxSectionY() {
      return SectionPos.blockToSectionCoord(this.getMaxY());
   }

   default int getSectionsCount() {
      return this.getMaxSectionY() - this.getMinSectionY() + 1;
   }

   static LevelHeightAccessor create(final int arg0_m3f7cbe140b8aae04, final int arg1_m3f7cbe140b8aae04) {
      return new LevelHeightAccessor() {
         @Override
         public int getMinY() {
            return arg0_m3f7cbe140b8aae04;
         }

         @Override
         public int getHeight() {
            return arg1_m3f7cbe140b8aae04;
         }
      };
   }

   default int getMaxY() {
      return this.getMinY() + this.getHeight() - 1;
   }

   default boolean isOutsideBuildHeight(int arg0_m1d9d08aa026dee99) {
      return arg0_m1d9d08aa026dee99 < this.getMinY() || arg0_m1d9d08aa026dee99 > this.getMaxY();
   }

   int getHeight();
}
