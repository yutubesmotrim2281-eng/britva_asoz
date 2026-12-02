package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class BlockLightSectionStorage extends LayerLightSectionStorage<BlockLightSectionStorage.BlockDataLayerStorageMap> {
   protected BlockLightSectionStorage(LightChunkGetter arg0_mde03e490371206a3) {
      super(LightLayer.BLOCK, arg0_mde03e490371206a3, new BlockLightSectionStorage.BlockDataLayerStorageMap(new Long2ObjectOpenHashMap<>()));
   }

   @Override
   protected int getLightValue(long arg0_m184ffe12169eb256) {
      long local3_1_m184ffe12169eb256 = SectionPos.blockToSection(arg0_m184ffe12169eb256);
      DataLayer local5_2_m184ffe12169eb256 = this.getDataLayer(local3_1_m184ffe12169eb256, false);
      return local5_2_m184ffe12169eb256 == null
         ? 0
         : local5_2_m184ffe12169eb256.get(
            SectionPos.sectionRelative(BlockPos.getX(arg0_m184ffe12169eb256)),
            SectionPos.sectionRelative(BlockPos.getY(arg0_m184ffe12169eb256)),
            SectionPos.sectionRelative(BlockPos.getZ(arg0_m184ffe12169eb256))
         );
   }

   protected static final class BlockDataLayerStorageMap extends DataLayerStorageMap<BlockLightSectionStorage.BlockDataLayerStorageMap> {
      public BlockLightSectionStorage.BlockDataLayerStorageMap copy() {
         return new BlockLightSectionStorage.BlockDataLayerStorageMap(this.map.clone());
      }

      public BlockDataLayerStorageMap(Long2ObjectOpenHashMap<DataLayer> var1) {
         super(var1);
      }
   }
}
