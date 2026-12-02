package net.minecraft.world.level.lighting;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class LevelLightEngine implements LightEventListener {
   public static final int LIGHT_SECTION_PADDING = 1;
   public static final LevelLightEngine EMPTY = new LevelLightEngine();
   protected final LevelHeightAccessor levelHeightAccessor;
   @Nullable
   private final LightEngine<?, ?> blockEngine;
   @Nullable
   private final LightEngine<?, ?> skyEngine;

   @Override
   public void checkBlock(BlockPos arg0_m5f976705c1c45e77) {
      if (this.blockEngine != null) {
         this.blockEngine.checkBlock(arg0_m5f976705c1c45e77);
      }

      if (this.skyEngine != null) {
         this.skyEngine.checkBlock(arg0_m5f976705c1c45e77);
      }
   }

   @Override
   public void updateSectionStatus(SectionPos arg0_m30018d84f4478eb2, boolean arg1_m30018d84f4478eb2) {
      if (this.blockEngine != null) {
         this.blockEngine.updateSectionStatus(arg0_m30018d84f4478eb2, arg1_m30018d84f4478eb2);
      }

      if (this.skyEngine != null) {
         this.skyEngine.updateSectionStatus(arg0_m30018d84f4478eb2, arg1_m30018d84f4478eb2);
      }
   }

   public LayerLightSectionStorage.SectionType getDebugSectionType(LightLayer arg0_mbeecc5d86648a62a, SectionPos arg1_mbeecc5d86648a62a) {
      if (arg0_mbeecc5d86648a62a == LightLayer.BLOCK) {
         if (this.blockEngine != null) {
            return this.blockEngine.getDebugSectionType(arg1_mbeecc5d86648a62a.asLong());
         }
      } else if (this.skyEngine != null) {
         return this.skyEngine.getDebugSectionType(arg1_mbeecc5d86648a62a.asLong());
      }

      return LayerLightSectionStorage.SectionType.EMPTY;
   }

   @Override
   public void propagateLightSources(ChunkPos arg0_me1f41b90818b4192) {
      if (this.blockEngine != null) {
         this.blockEngine.propagateLightSources(arg0_me1f41b90818b4192);
      }

      if (this.skyEngine != null) {
         this.skyEngine.propagateLightSources(arg0_me1f41b90818b4192);
      }
   }

   public int getMaxLightSection() {
      return this.getMinLightSection() + this.getLightSectionCount();
   }

   @Override
   public boolean hasLightWork() {
      return this.skyEngine != null && this.skyEngine.hasLightWork() ? true : this.blockEngine != null && this.blockEngine.hasLightWork();
   }

   public LayerLightEventListener getLayerListener(LightLayer arg0_mbc52f7348cd8688a) {
      if (arg0_mbc52f7348cd8688a == LightLayer.BLOCK) {
         return this.blockEngine == null ? LayerLightEventListener.DummyLightLayerEventListener.INSTANCE : this.blockEngine;
      } else {
         return this.skyEngine == null ? LayerLightEventListener.DummyLightLayerEventListener.INSTANCE : this.skyEngine;
      }
   }

   public void retainData(ChunkPos arg0_mc31ee7f56ce03b1f, boolean arg1_mc31ee7f56ce03b1f) {
      if (this.blockEngine != null) {
         this.blockEngine.retainData(arg0_mc31ee7f56ce03b1f, arg1_mc31ee7f56ce03b1f);
      }

      if (this.skyEngine != null) {
         this.skyEngine.retainData(arg0_mc31ee7f56ce03b1f, arg1_mc31ee7f56ce03b1f);
      }
   }

   public int getLightSectionCount() {
      return this.levelHeightAccessor.getSectionsCount() + 2;
   }

   private LevelLightEngine() {
      this.levelHeightAccessor = LevelHeightAccessor.create(0, 0);
      this.blockEngine = null;
      this.skyEngine = null;
   }

   public LevelLightEngine(LightChunkGetter arg0_mbe839fd5e65ac9ed, boolean arg1_mbe839fd5e65ac9ed, boolean arg2_mbe839fd5e65ac9ed) {
      this.levelHeightAccessor = arg0_mbe839fd5e65ac9ed.getLevel();
      this.blockEngine = arg1_mbe839fd5e65ac9ed ? new BlockLightEngine(arg0_mbe839fd5e65ac9ed) : null;
      this.skyEngine = arg2_mbe839fd5e65ac9ed ? new SkyLightEngine(arg0_mbe839fd5e65ac9ed) : null;
   }

   public String getDebugData(LightLayer arg0_m6bf1d4236c0c76d1, SectionPos arg1_m6bf1d4236c0c76d1) {
      if (arg0_m6bf1d4236c0c76d1 == LightLayer.BLOCK) {
         if (this.blockEngine != null) {
            return this.blockEngine.getDebugData(arg1_m6bf1d4236c0c76d1.asLong());
         }
      } else if (this.skyEngine != null) {
         return this.skyEngine.getDebugData(arg1_m6bf1d4236c0c76d1.asLong());
      }

      return "n/a";
   }

   @Override
   public int runLightUpdates() {
      int local1_1_m73d0ba5ad1bc4b3e = 0;
      if (this.blockEngine != null) {
         local1_1_m73d0ba5ad1bc4b3e += this.blockEngine.runLightUpdates();
      }

      if (this.skyEngine != null) {
         local1_1_m73d0ba5ad1bc4b3e += this.skyEngine.runLightUpdates();
      }

      return local1_1_m73d0ba5ad1bc4b3e;
   }

   public void queueSectionData(LightLayer arg0_m3cf7d123661d8b0e, SectionPos arg1_m3cf7d123661d8b0e, @Nullable DataLayer arg2_m3cf7d123661d8b0e) {
      if (arg0_m3cf7d123661d8b0e == LightLayer.BLOCK) {
         if (this.blockEngine != null) {
            this.blockEngine.queueSectionData(arg1_m3cf7d123661d8b0e.asLong(), arg2_m3cf7d123661d8b0e);
         }
      } else if (this.skyEngine != null) {
         this.skyEngine.queueSectionData(arg1_m3cf7d123661d8b0e.asLong(), arg2_m3cf7d123661d8b0e);
      }
   }

   public int getRawBrightness(BlockPos arg0_m59e56ea1225ae47c, int arg1_m59e56ea1225ae47c) {
      int local3_3_m59e56ea1225ae47c = this.skyEngine == null ? 0 : this.skyEngine.getLightValue(arg0_m59e56ea1225ae47c) - arg1_m59e56ea1225ae47c;
      int local4_6_m59e56ea1225ae47c = this.blockEngine == null ? 0 : this.blockEngine.getLightValue(arg0_m59e56ea1225ae47c);
      return Math.max(local4_6_m59e56ea1225ae47c, local3_3_m59e56ea1225ae47c);
   }

   public int getMinLightSection() {
      return this.levelHeightAccessor.getMinSectionY() - 1;
   }

   @Override
   public void setLightEnabled(ChunkPos arg0_mbf4aaf98ff7896e7, boolean arg1_mbf4aaf98ff7896e7) {
      if (this.blockEngine != null) {
         this.blockEngine.setLightEnabled(arg0_mbf4aaf98ff7896e7, arg1_mbf4aaf98ff7896e7);
      }

      if (this.skyEngine != null) {
         this.skyEngine.setLightEnabled(arg0_mbf4aaf98ff7896e7, arg1_mbf4aaf98ff7896e7);
      }
   }

   public boolean lightOnInColumn(long arg0_m84d920d61d283dae) {
      return this.blockEngine == null
         || this.blockEngine.storage.lightOnInColumn(arg0_m84d920d61d283dae)
            && (this.skyEngine == null || this.skyEngine.storage.lightOnInColumn(arg0_m84d920d61d283dae));
   }
}
