package net.minecraft.world.level.lighting;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;

public interface LayerLightEventListener extends LightEventListener {
   @Nullable
   DataLayer getDataLayerData(SectionPos var1);

   int getLightValue(BlockPos var1);

   enum DummyLightLayerEventListener implements LayerLightEventListener {
      INSTANCE;

      @Nullable
      @Override
      public DataLayer getDataLayerData(SectionPos arg0_m9c80fa7b10cbc130) {
         return null;
      }

      @Override
      public int getLightValue(BlockPos arg0_m9d871bcf098b8a35) {
         return 0;
      }

      @Override
      public void checkBlock(BlockPos arg0_me8c7a5df82c69c23) {
      }

      @Override
      public boolean hasLightWork() {
         return false;
      }

      @Override
      public int runLightUpdates() {
         return 0;
      }

      @Override
      public void updateSectionStatus(SectionPos arg0_m536c2c29f726a1d4, boolean arg1_m536c2c29f726a1d4) {
      }

      @Override
      public void setLightEnabled(ChunkPos arg0_m675ef53120ec340a, boolean arg1_m675ef53120ec340a) {
      }

      @Override
      public void propagateLightSources(ChunkPos arg0_mbfccd2fa927f91c6) {
      }
   }
}
