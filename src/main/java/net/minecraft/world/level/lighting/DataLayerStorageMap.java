package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.world.level.chunk.DataLayer;

public abstract class DataLayerStorageMap<M extends DataLayerStorageMap<M>> {
   private static final int CACHE_SIZE = 2;
   private final long[] lastSectionKeys = new long[2];
   private final DataLayer[] lastSections = new DataLayer[2];
   private boolean cacheEnabled;
   protected final Long2ObjectOpenHashMap<DataLayer> map;

   public void disableCache() {
      this.cacheEnabled = false;
   }

   public abstract M copy();

   @Nullable
   public DataLayer getLayer(long arg0_m0d2dadbc97b374ea) {
      if (this.cacheEnabled) {
         for (int local3_1_m0d2dadbc97b374ea = 0; local3_1_m0d2dadbc97b374ea < 2; local3_1_m0d2dadbc97b374ea++) {
            if (arg0_m0d2dadbc97b374ea == this.lastSectionKeys[local3_1_m0d2dadbc97b374ea]) {
               return this.lastSections[local3_1_m0d2dadbc97b374ea];
            }
         }
      }

      DataLayer local3_4_m0d2dadbc97b374ea = this.map.get(arg0_m0d2dadbc97b374ea);
      if (local3_4_m0d2dadbc97b374ea == null) {
         return null;
      }

      if (this.cacheEnabled) {
         for (int local4_6_m0d2dadbc97b374ea = 1; local4_6_m0d2dadbc97b374ea > 0; local4_6_m0d2dadbc97b374ea--) {
            this.lastSectionKeys[local4_6_m0d2dadbc97b374ea] = this.lastSectionKeys[local4_6_m0d2dadbc97b374ea - 1];
            this.lastSections[local4_6_m0d2dadbc97b374ea] = this.lastSections[local4_6_m0d2dadbc97b374ea - 1];
         }

         this.lastSectionKeys[0] = arg0_m0d2dadbc97b374ea;
         this.lastSections[0] = local3_4_m0d2dadbc97b374ea;
      }

      return local3_4_m0d2dadbc97b374ea;
   }

   protected DataLayerStorageMap(Long2ObjectOpenHashMap<DataLayer> arg0_m970924f2b9f50d3b) {
      this.map = arg0_m970924f2b9f50d3b;
      this.clearCache();
      this.cacheEnabled = true;
   }

   public DataLayer copyDataLayer(long arg0_m114a71d3b83bfe74) {
      DataLayer local3_1_m114a71d3b83bfe74 = this.map.get(arg0_m114a71d3b83bfe74).copy();
      this.map.put(arg0_m114a71d3b83bfe74, local3_1_m114a71d3b83bfe74);
      this.clearCache();
      return local3_1_m114a71d3b83bfe74;
   }

   public void clearCache() {
      for (int local1_1_m4a464307f6d3fc67 = 0; local1_1_m4a464307f6d3fc67 < 2; local1_1_m4a464307f6d3fc67++) {
         this.lastSectionKeys[local1_1_m4a464307f6d3fc67] = Long.MAX_VALUE;
         this.lastSections[local1_1_m4a464307f6d3fc67] = null;
      }
   }

   public void setLayer(long arg0_mf70212b7a4b99885, DataLayer arg1_mf70212b7a4b99885) {
      this.map.put(arg0_mf70212b7a4b99885, arg1_mf70212b7a4b99885);
   }

   @Nullable
   public DataLayer removeLayer(long arg0_m7b096feb22b4d26d) {
      return this.map.remove(arg0_m7b096feb22b4d26d);
   }

   public boolean hasLayer(long arg0_mcffd172d48994081) {
      return this.map.containsKey(arg0_mcffd172d48994081);
   }
}
