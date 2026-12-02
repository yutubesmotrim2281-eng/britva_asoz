package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public abstract class LayerLightSectionStorage<M extends DataLayerStorageMap<M>> {
   private final LightLayer layer;
   protected final LightChunkGetter chunkSource;
   protected final Long2ByteMap sectionStates = new Long2ByteOpenHashMap();
   private final LongSet columnsWithSources = new LongOpenHashSet();
   protected volatile M visibleSectionData;
   protected final M updatingSectionData;
   protected final LongSet changedSections = new LongOpenHashSet();
   protected final LongSet sectionsAffectedByLightUpdates = new LongOpenHashSet();
   protected final Long2ObjectMap<DataLayer> queuedSections = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<>());
   private final LongSet columnsToRetainQueuedDataFor = new LongOpenHashSet();
   private final LongSet toRemove = new LongOpenHashSet();
   protected volatile boolean hasInconsistencies;

   protected int getStoredLevel(long arg0_m76dc9e9e2df9af3c) {
      long local3_1_m76dc9e9e2df9af3c = SectionPos.blockToSection(arg0_m76dc9e9e2df9af3c);
      DataLayer local5_2_m76dc9e9e2df9af3c = this.getDataLayer(local3_1_m76dc9e9e2df9af3c, true);
      return local5_2_m76dc9e9e2df9af3c.get(
         SectionPos.sectionRelative(BlockPos.getX(arg0_m76dc9e9e2df9af3c)),
         SectionPos.sectionRelative(BlockPos.getY(arg0_m76dc9e9e2df9af3c)),
         SectionPos.sectionRelative(BlockPos.getZ(arg0_m76dc9e9e2df9af3c))
      );
   }

   protected void markNewInconsistencies(LightEngine<M, ?> arg0_m60e9f80c643d6c25) {
      if (this.hasInconsistencies) {
         this.hasInconsistencies = false;

         for (long local3_2_m60e9f80c643d6c25 : this.toRemove) {
            DataLayer local5_3_m60e9f80c643d6c25 = this.queuedSections.remove(local3_2_m60e9f80c643d6c25);
            DataLayer local6_4_m60e9f80c643d6c25 = this.updatingSectionData.removeLayer(local3_2_m60e9f80c643d6c25);
            if (this.columnsToRetainQueuedDataFor.contains(SectionPos.getZeroNode(local3_2_m60e9f80c643d6c25))) {
               if (local5_3_m60e9f80c643d6c25 != null) {
                  this.queuedSections.put(local3_2_m60e9f80c643d6c25, local5_3_m60e9f80c643d6c25);
               } else if (local6_4_m60e9f80c643d6c25 != null) {
                  this.queuedSections.put(local3_2_m60e9f80c643d6c25, local6_4_m60e9f80c643d6c25);
               }
            }
         }

         this.updatingSectionData.clearCache();

         for (long local3_9_m60e9f80c643d6c25 : this.toRemove) {
            this.onNodeRemoved(local3_9_m60e9f80c643d6c25);
            this.changedSections.add(local3_9_m60e9f80c643d6c25);
         }

         this.toRemove.clear();
         ObjectIterator<Entry<DataLayer>> local2_12_m60e9f80c643d6c25 = Long2ObjectMaps.fastIterator(this.queuedSections);

         while (local2_12_m60e9f80c643d6c25.hasNext()) {
            Entry<DataLayer> local3_13_m60e9f80c643d6c25 = local2_12_m60e9f80c643d6c25.next();
            long local4_14_m60e9f80c643d6c25 = local3_13_m60e9f80c643d6c25.getLongKey();
            if (this.storingLightForSection(local4_14_m60e9f80c643d6c25)) {
               DataLayer local6_15_m60e9f80c643d6c25 = local3_13_m60e9f80c643d6c25.getValue();
               if (this.updatingSectionData.getLayer(local4_14_m60e9f80c643d6c25) != local6_15_m60e9f80c643d6c25) {
                  this.updatingSectionData.setLayer(local4_14_m60e9f80c643d6c25, local6_15_m60e9f80c643d6c25);
                  this.changedSections.add(local4_14_m60e9f80c643d6c25);
               }

               local2_12_m60e9f80c643d6c25.remove();
            }
         }

         this.updatingSectionData.clearCache();
      }
   }

   protected void onNodeRemoved(long arg0_m1acfd7276d8eb6c9) {
   }

   protected void swapSectionMap() {
      if (!this.changedSections.isEmpty()) {
         M local1_1_m4a9e3313ea467102 = this.updatingSectionData.copy();
         local1_1_m4a9e3313ea467102.disableCache();
         this.visibleSectionData = local1_1_m4a9e3313ea467102;
         this.changedSections.clear();
      }

      if (!this.sectionsAffectedByLightUpdates.isEmpty()) {
         LongIterator local1_3_m4a9e3313ea467102 = this.sectionsAffectedByLightUpdates.iterator();

         while (local1_3_m4a9e3313ea467102.hasNext()) {
            long local2_4_m4a9e3313ea467102 = local1_3_m4a9e3313ea467102.nextLong();
            this.chunkSource.onLightUpdate(this.layer, SectionPos.of(local2_4_m4a9e3313ea467102));
         }

         this.sectionsAffectedByLightUpdates.clear();
      }
   }

   private void removeSection(long arg0_m43752c51c357138a) {
      this.toRemove.add(arg0_m43752c51c357138a);
      this.hasInconsistencies = true;
   }

   protected void setStoredLevel(long arg0_m2ea9842904ee8398, int arg1_m2ea9842904ee8398) {
      long local4_1_m2ea9842904ee8398 = SectionPos.blockToSection(arg0_m2ea9842904ee8398);
      DataLayer local6_2_m2ea9842904ee8398;
      if (this.changedSections.add(local4_1_m2ea9842904ee8398)) {
         local6_2_m2ea9842904ee8398 = this.updatingSectionData.copyDataLayer(local4_1_m2ea9842904ee8398);
      } else {
         local6_2_m2ea9842904ee8398 = this.getDataLayer(local4_1_m2ea9842904ee8398, true);
      }

      local6_2_m2ea9842904ee8398.set(
         SectionPos.sectionRelative(BlockPos.getX(arg0_m2ea9842904ee8398)),
         SectionPos.sectionRelative(BlockPos.getY(arg0_m2ea9842904ee8398)),
         SectionPos.sectionRelative(BlockPos.getZ(arg0_m2ea9842904ee8398)),
         arg1_m2ea9842904ee8398
      );
      SectionPos.aroundAndAtBlockPos(arg0_m2ea9842904ee8398, this.sectionsAffectedByLightUpdates::add);
   }

   @Nullable
   protected DataLayer getDataLayer(M arg0_m3edbf4e350f0b669, long arg1_m3edbf4e350f0b669) {
      return arg0_m3edbf4e350f0b669.getLayer(arg1_m3edbf4e350f0b669);
   }

   protected void markSectionAndNeighborsAsAffected(long arg0_m2d6ee2229dae6ad0) {
      int local3_1_m2d6ee2229dae6ad0 = SectionPos.x(arg0_m2d6ee2229dae6ad0);
      int local4_2_m2d6ee2229dae6ad0 = SectionPos.y(arg0_m2d6ee2229dae6ad0);
      int local5_3_m2d6ee2229dae6ad0 = SectionPos.z(arg0_m2d6ee2229dae6ad0);

      for (int local6_4_m2d6ee2229dae6ad0 = -1; local6_4_m2d6ee2229dae6ad0 <= 1; local6_4_m2d6ee2229dae6ad0++) {
         for (int local7_5_m2d6ee2229dae6ad0 = -1; local7_5_m2d6ee2229dae6ad0 <= 1; local7_5_m2d6ee2229dae6ad0++) {
            for (int local8_6_m2d6ee2229dae6ad0 = -1; local8_6_m2d6ee2229dae6ad0 <= 1; local8_6_m2d6ee2229dae6ad0++) {
               this.sectionsAffectedByLightUpdates
                  .add(
                     SectionPos.asLong(
                        local3_1_m2d6ee2229dae6ad0 + local7_5_m2d6ee2229dae6ad0,
                        local4_2_m2d6ee2229dae6ad0 + local8_6_m2d6ee2229dae6ad0,
                        local5_3_m2d6ee2229dae6ad0 + local6_4_m2d6ee2229dae6ad0
                     )
                  );
            }
         }
      }
   }

   protected abstract int getLightValue(long var1);

   protected boolean lightOnInSection(long arg0_mcdb84e7f06c34390) {
      long local3_1_mcdb84e7f06c34390 = SectionPos.getZeroNode(arg0_mcdb84e7f06c34390);
      return this.columnsWithSources.contains(local3_1_mcdb84e7f06c34390);
   }

   @Nullable
   protected DataLayer getDataLayerToWrite(long arg0_m2d8ebfa4f71cac44) {
      DataLayer local3_1_m2d8ebfa4f71cac44 = this.updatingSectionData.getLayer(arg0_m2d8ebfa4f71cac44);
      if (local3_1_m2d8ebfa4f71cac44 == null) {
         return null;
      }

      if (this.changedSections.add(arg0_m2d8ebfa4f71cac44)) {
         local3_1_m2d8ebfa4f71cac44 = local3_1_m2d8ebfa4f71cac44.copy();
         this.updatingSectionData.setLayer(arg0_m2d8ebfa4f71cac44, local3_1_m2d8ebfa4f71cac44);
         this.updatingSectionData.clearCache();
      }

      return local3_1_m2d8ebfa4f71cac44;
   }

   @Nullable
   protected DataLayer getDataLayer(long arg0_meb99c0e69eff01fc, boolean arg1_meb99c0e69eff01fc) {
      return this.getDataLayer(arg1_meb99c0e69eff01fc ? this.updatingSectionData : this.visibleSectionData, arg0_meb99c0e69eff01fc);
   }

   public LayerLightSectionStorage.SectionType getDebugSectionType(long arg0_m9a0541b1218aabea) {
      return LayerLightSectionStorage.SectionState.type(this.sectionStates.get(arg0_m9a0541b1218aabea));
   }

   protected void onNodeAdded(long arg0_m5d59162d6a86e7b2) {
   }

   private void initializeSection(long arg0_mbdb7ccd7e7d766af) {
      if (!this.toRemove.remove(arg0_mbdb7ccd7e7d766af)) {
         this.updatingSectionData.setLayer(arg0_mbdb7ccd7e7d766af, this.createDataLayer(arg0_mbdb7ccd7e7d766af));
         this.changedSections.add(arg0_mbdb7ccd7e7d766af);
         this.onNodeAdded(arg0_mbdb7ccd7e7d766af);
         this.markSectionAndNeighborsAsAffected(arg0_mbdb7ccd7e7d766af);
         this.hasInconsistencies = true;
      }
   }

   @Nullable
   public DataLayer getDataLayerData(long arg0_m13c2515e812d745f) {
      DataLayer local3_1_m13c2515e812d745f = this.queuedSections.get(arg0_m13c2515e812d745f);
      return local3_1_m13c2515e812d745f != null ? local3_1_m13c2515e812d745f : this.getDataLayer(arg0_m13c2515e812d745f, false);
   }

   protected DataLayer createDataLayer(long arg0_m1eca66abe36a37f3) {
      DataLayer local3_1_m1eca66abe36a37f3 = this.queuedSections.get(arg0_m1eca66abe36a37f3);
      return local3_1_m1eca66abe36a37f3 != null ? local3_1_m1eca66abe36a37f3 : new DataLayer();
   }

   protected boolean storingLightForSection(long arg0_mea8980d9ca1d3af6) {
      return this.getDataLayer(arg0_mea8980d9ca1d3af6, true) != null;
   }

   protected boolean lightOnInColumn(long arg0_me1223607f573dcd5) {
      return this.columnsWithSources.contains(arg0_me1223607f573dcd5);
   }

   protected LayerLightSectionStorage(LightLayer arg0_m47a3482f3dacd6b9, LightChunkGetter arg1_m47a3482f3dacd6b9, M arg2_m47a3482f3dacd6b9) {
      this.layer = arg0_m47a3482f3dacd6b9;
      this.chunkSource = arg1_m47a3482f3dacd6b9;
      this.updatingSectionData = arg2_m47a3482f3dacd6b9;
      this.visibleSectionData = arg2_m47a3482f3dacd6b9.copy();
      this.visibleSectionData.disableCache();
      this.sectionStates.defaultReturnValue((byte)0);
   }

   public void retainData(long arg0_maaa17202919e158f, boolean arg1_maaa17202919e158f) {
      if (arg1_maaa17202919e158f) {
         this.columnsToRetainQueuedDataFor.add(arg0_maaa17202919e158f);
      } else {
         this.columnsToRetainQueuedDataFor.remove(arg0_maaa17202919e158f);
      }
   }

   protected void queueSectionData(long arg0_mc80378e5b73328ba, @Nullable DataLayer arg1_mc80378e5b73328ba) {
      if (arg1_mc80378e5b73328ba != null) {
         this.queuedSections.put(arg0_mc80378e5b73328ba, arg1_mc80378e5b73328ba);
         this.hasInconsistencies = true;
      } else {
         this.queuedSections.remove(arg0_mc80378e5b73328ba);
      }
   }

   protected void updateSectionStatus(long arg0_m9f4a3e5ec631f8be, boolean arg1_m9f4a3e5ec631f8be) {
      byte local4_1_m9f4a3e5ec631f8be = this.sectionStates.get(arg0_m9f4a3e5ec631f8be);
      byte local5_4_m9f4a3e5ec631f8be = LayerLightSectionStorage.SectionState.hasData(local4_1_m9f4a3e5ec631f8be, !arg1_m9f4a3e5ec631f8be);
      if (local4_1_m9f4a3e5ec631f8be != local5_4_m9f4a3e5ec631f8be) {
         this.putSectionState(arg0_m9f4a3e5ec631f8be, local5_4_m9f4a3e5ec631f8be);
         int local6_7_m9f4a3e5ec631f8be = arg1_m9f4a3e5ec631f8be ? -1 : 1;

         for (int local7_8_m9f4a3e5ec631f8be = -1; local7_8_m9f4a3e5ec631f8be <= 1; local7_8_m9f4a3e5ec631f8be++) {
            for (int local8_9_m9f4a3e5ec631f8be = -1; local8_9_m9f4a3e5ec631f8be <= 1; local8_9_m9f4a3e5ec631f8be++) {
               for (int local9_10_m9f4a3e5ec631f8be = -1; local9_10_m9f4a3e5ec631f8be <= 1; local9_10_m9f4a3e5ec631f8be++) {
                  if (local7_8_m9f4a3e5ec631f8be != 0 || local8_9_m9f4a3e5ec631f8be != 0 || local9_10_m9f4a3e5ec631f8be != 0) {
                     long local10_12_m9f4a3e5ec631f8be = SectionPos.offset(
                        arg0_m9f4a3e5ec631f8be, local7_8_m9f4a3e5ec631f8be, local8_9_m9f4a3e5ec631f8be, local9_10_m9f4a3e5ec631f8be
                     );
                     byte local12_13_m9f4a3e5ec631f8be = this.sectionStates.get(local10_12_m9f4a3e5ec631f8be);
                     this.putSectionState(
                        local10_12_m9f4a3e5ec631f8be,
                        LayerLightSectionStorage.SectionState.neighborCount(
                           local12_13_m9f4a3e5ec631f8be,
                           LayerLightSectionStorage.SectionState.neighborCount(local12_13_m9f4a3e5ec631f8be) + local6_7_m9f4a3e5ec631f8be
                        )
                     );
                  }
               }
            }
         }
      }
   }

   protected void setLightEnabled(long arg0_me7a1722603503d26, boolean arg1_me7a1722603503d26) {
      if (arg1_me7a1722603503d26) {
         this.columnsWithSources.add(arg0_me7a1722603503d26);
      } else {
         this.columnsWithSources.remove(arg0_me7a1722603503d26);
      }
   }

   protected void putSectionState(long arg0_mfeded21b761e9c4f, byte arg1_mfeded21b761e9c4f) {
      if (arg1_mfeded21b761e9c4f != 0) {
         if (this.sectionStates.put(arg0_mfeded21b761e9c4f, arg1_mfeded21b761e9c4f) == 0) {
            this.initializeSection(arg0_mfeded21b761e9c4f);
         }
      } else if (this.sectionStates.remove(arg0_mfeded21b761e9c4f) != 0) {
         this.removeSection(arg0_mfeded21b761e9c4f);
      }
   }

   protected boolean hasInconsistencies() {
      return this.hasInconsistencies;
   }

   protected static class SectionState {
      public static final byte EMPTY = 0;
      private static final int MIN_NEIGHBORS = 0;
      private static final int MAX_NEIGHBORS = 26;
      private static final byte HAS_DATA_BIT = 32;
      private static final byte NEIGHBOR_COUNT_BITS = 31;

      public static int neighborCount(byte arg0_m78c312c558778e12) {
         return arg0_m78c312c558778e12 & 31;
      }

      public static LayerLightSectionStorage.SectionType type(byte arg0_mbfdcea57a3415ff7) {
         if (arg0_mbfdcea57a3415ff7 == 0) {
            return LayerLightSectionStorage.SectionType.EMPTY;
         } else {
            return hasData(arg0_mbfdcea57a3415ff7) ? LayerLightSectionStorage.SectionType.LIGHT_AND_DATA : LayerLightSectionStorage.SectionType.LIGHT_ONLY;
         }
      }

      public static boolean hasData(byte arg0_m9fc2832d3e25eca5) {
         return (arg0_m9fc2832d3e25eca5 & 32) != 0;
      }

      public static byte hasData(byte arg0_m79048939a91e62f1, boolean arg1_m79048939a91e62f1) {
         return (byte)(arg1_m79048939a91e62f1 ? arg0_m79048939a91e62f1 | 32 : arg0_m79048939a91e62f1 & -33);
      }

      public static byte neighborCount(byte arg0_m2d721866d4a1b934, int arg1_m2d721866d4a1b934) {
         if (arg1_m2d721866d4a1b934 >= 0 && arg1_m2d721866d4a1b934 <= 26) {
            return (byte)(arg0_m2d721866d4a1b934 & -32 | arg1_m2d721866d4a1b934 & 31);
         } else {
            throw new IllegalArgumentException("Neighbor count was not within range [0; 26]");
         }
      }
   }

   public enum SectionType {
      EMPTY("2"),
      LIGHT_ONLY("1"),
      LIGHT_AND_DATA("0");

      private final String display;

      SectionType(String var3) {
         this.display = var3;
      }

      public String display() {
         return this.display;
      }
   }
}
