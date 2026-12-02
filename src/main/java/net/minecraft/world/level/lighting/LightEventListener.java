package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

public interface LightEventListener {
   boolean hasLightWork();

   default void updateSectionStatus(BlockPos arg0_me53c707362ab7bd8, boolean arg1_me53c707362ab7bd8) {
      this.updateSectionStatus(SectionPos.of(arg0_me53c707362ab7bd8), arg1_me53c707362ab7bd8);
   }

   void propagateLightSources(ChunkPos var1);

   void checkBlock(BlockPos var1);

   void setLightEnabled(ChunkPos var1, boolean var2);

   int runLightUpdates();

   void updateSectionStatus(SectionPos var1, boolean var2);
}
