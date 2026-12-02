package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class SkyLightSectionStorage extends LayerLightSectionStorage<SkyLightSectionStorage.SkyDataLayerStorageMap> {
   protected int getTopSectionY(long arg0_m14e26468cab154ea) {
      return this.updatingSectionData.topSections.get(arg0_m14e26468cab154ea);
   }

   protected boolean isAboveData(long arg0_m50c733ff67d4e37e) {
      long local3_1_m50c733ff67d4e37e = SectionPos.getZeroNode(arg0_m50c733ff67d4e37e);
      int local5_2_m50c733ff67d4e37e = this.updatingSectionData.topSections.get(local3_1_m50c733ff67d4e37e);
      return local5_2_m50c733ff67d4e37e == this.updatingSectionData.currentLowestY || SectionPos.y(arg0_m50c733ff67d4e37e) >= local5_2_m50c733ff67d4e37e;
   }

   protected boolean hasLightDataAtOrBelow(int arg0_m16701ebc1fd0e885) {
      return arg0_m16701ebc1fd0e885 >= this.updatingSectionData.currentLowestY;
   }

   private static DataLayer repeatFirstLayer(DataLayer arg0_m91c3cea6b2915617) {
      if (arg0_m91c3cea6b2915617.isDefinitelyHomogenous()) {
         return arg0_m91c3cea6b2915617.copy();
      }

      byte[] local1_2_m91c3cea6b2915617 = arg0_m91c3cea6b2915617.getData();
      byte[] local2_3_m91c3cea6b2915617 = new byte[2048];

      for (int local3_4_m91c3cea6b2915617 = 0; local3_4_m91c3cea6b2915617 < 16; local3_4_m91c3cea6b2915617++) {
         System.arraycopy(local1_2_m91c3cea6b2915617, 0, local2_3_m91c3cea6b2915617, local3_4_m91c3cea6b2915617 * 128, 128);
      }

      return new DataLayer(local2_3_m91c3cea6b2915617);
   }

   @Override
   protected int getLightValue(long arg0_m7cbe682839d2cfe2) {
      return this.getLightValue(arg0_m7cbe682839d2cfe2, false);
   }

   protected int getBottomSectionY() {
      return this.updatingSectionData.currentLowestY;
   }

   protected int getLightValue(long arg0_mbef41c932b35c0c4, boolean arg1_mbef41c932b35c0c4) {
      long local4_1_mbef41c932b35c0c4 = SectionPos.blockToSection(arg0_mbef41c932b35c0c4);
      int local6_2_mbef41c932b35c0c4 = SectionPos.y(local4_1_mbef41c932b35c0c4);
      SkyLightSectionStorage.SkyDataLayerStorageMap local7_5_mbef41c932b35c0c4 = arg1_mbef41c932b35c0c4 ? this.updatingSectionData : this.visibleSectionData;
      int local8_6_mbef41c932b35c0c4 = local7_5_mbef41c932b35c0c4.topSections.get(SectionPos.getZeroNode(local4_1_mbef41c932b35c0c4));
      if (local8_6_mbef41c932b35c0c4 != local7_5_mbef41c932b35c0c4.currentLowestY && local6_2_mbef41c932b35c0c4 < local8_6_mbef41c932b35c0c4) {
         DataLayer local9_7_mbef41c932b35c0c4 = this.getDataLayer(local7_5_mbef41c932b35c0c4, local4_1_mbef41c932b35c0c4);
         if (local9_7_mbef41c932b35c0c4 == null) {
            arg0_mbef41c932b35c0c4 = BlockPos.getFlatIndex(arg0_mbef41c932b35c0c4);

            while (local9_7_mbef41c932b35c0c4 == null) {
               if (++local6_2_mbef41c932b35c0c4 >= local8_6_mbef41c932b35c0c4) {
                  return 15;
               }

               local4_1_mbef41c932b35c0c4 = SectionPos.offset(local4_1_mbef41c932b35c0c4, Direction.UP);
               local9_7_mbef41c932b35c0c4 = this.getDataLayer(local7_5_mbef41c932b35c0c4, local4_1_mbef41c932b35c0c4);
            }
         }

         return local9_7_mbef41c932b35c0c4.get(
            SectionPos.sectionRelative(BlockPos.getX(arg0_mbef41c932b35c0c4)),
            SectionPos.sectionRelative(BlockPos.getY(arg0_mbef41c932b35c0c4)),
            SectionPos.sectionRelative(BlockPos.getZ(arg0_mbef41c932b35c0c4))
         );
      } else {
         return arg1_mbef41c932b35c0c4 && !this.lightOnInSection(local4_1_mbef41c932b35c0c4) ? 0 : 15;
      }
   }

   @Override
   protected void onNodeAdded(long arg0_m30d7fb94d42a3e54) {
      int local3_1_m30d7fb94d42a3e54 = SectionPos.y(arg0_m30d7fb94d42a3e54);
      if (this.updatingSectionData.currentLowestY > local3_1_m30d7fb94d42a3e54) {
         this.updatingSectionData.currentLowestY = local3_1_m30d7fb94d42a3e54;
         this.updatingSectionData.topSections.defaultReturnValue(this.updatingSectionData.currentLowestY);
      }

      long local4_3_m30d7fb94d42a3e54 = SectionPos.getZeroNode(arg0_m30d7fb94d42a3e54);
      int local6_4_m30d7fb94d42a3e54 = this.updatingSectionData.topSections.get(local4_3_m30d7fb94d42a3e54);
      if (local6_4_m30d7fb94d42a3e54 < local3_1_m30d7fb94d42a3e54 + 1) {
         this.updatingSectionData.topSections.put(local4_3_m30d7fb94d42a3e54, local3_1_m30d7fb94d42a3e54 + 1);
      }
   }

   @Override
   protected void onNodeRemoved(long arg0_m4a702ad6e1232972) {
      long local3_1_m4a702ad6e1232972 = SectionPos.getZeroNode(arg0_m4a702ad6e1232972);
      int local5_2_m4a702ad6e1232972 = SectionPos.y(arg0_m4a702ad6e1232972);
      if (this.updatingSectionData.topSections.get(local3_1_m4a702ad6e1232972) == local5_2_m4a702ad6e1232972 + 1) {
         long local6_3_m4a702ad6e1232972;
         for (local6_3_m4a702ad6e1232972 = arg0_m4a702ad6e1232972;
            !this.storingLightForSection(local6_3_m4a702ad6e1232972) && this.hasLightDataAtOrBelow(local5_2_m4a702ad6e1232972);
            local6_3_m4a702ad6e1232972 = SectionPos.offset(local6_3_m4a702ad6e1232972, Direction.DOWN)
         ) {
            local5_2_m4a702ad6e1232972--;
         }

         if (this.storingLightForSection(local6_3_m4a702ad6e1232972)) {
            this.updatingSectionData.topSections.put(local3_1_m4a702ad6e1232972, local5_2_m4a702ad6e1232972 + 1);
         } else {
            this.updatingSectionData.topSections.remove(local3_1_m4a702ad6e1232972);
         }
      }
   }

   @Override
   protected DataLayer createDataLayer(long arg0_m46758fd3f7faab5d) {
      DataLayer local3_1_m46758fd3f7faab5d = this.queuedSections.get(arg0_m46758fd3f7faab5d);
      if (local3_1_m46758fd3f7faab5d != null) {
         return local3_1_m46758fd3f7faab5d;
      }

      int local4_3_m46758fd3f7faab5d = this.updatingSectionData.topSections.get(SectionPos.getZeroNode(arg0_m46758fd3f7faab5d));
      if (local4_3_m46758fd3f7faab5d != this.updatingSectionData.currentLowestY && SectionPos.y(arg0_m46758fd3f7faab5d) < local4_3_m46758fd3f7faab5d) {
         long local5_4_m46758fd3f7faab5d = SectionPos.offset(arg0_m46758fd3f7faab5d, Direction.UP);

         DataLayer local7_5_m46758fd3f7faab5d;
         while ((local7_5_m46758fd3f7faab5d = this.getDataLayer(local5_4_m46758fd3f7faab5d, true)) == null) {
            local5_4_m46758fd3f7faab5d = SectionPos.offset(local5_4_m46758fd3f7faab5d, Direction.UP);
         }

         return repeatFirstLayer(local7_5_m46758fd3f7faab5d);
      } else {
         return this.lightOnInSection(arg0_m46758fd3f7faab5d) ? new DataLayer(15) : new DataLayer();
      }
   }

   protected SkyLightSectionStorage(LightChunkGetter arg0_m82a07a3c123d8867) {
      super(
         LightLayer.SKY,
         arg0_m82a07a3c123d8867,
         new SkyLightSectionStorage.SkyDataLayerStorageMap(new Long2ObjectOpenHashMap<>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE)
      );
   }

   protected static final class SkyDataLayerStorageMap extends DataLayerStorageMap<SkyLightSectionStorage.SkyDataLayerStorageMap> {
      int currentLowestY;
      final Long2IntOpenHashMap topSections;

      public SkyLightSectionStorage.SkyDataLayerStorageMap copy() {
         return new SkyLightSectionStorage.SkyDataLayerStorageMap(this.map.clone(), this.topSections.clone(), this.currentLowestY);
      }

      public SkyDataLayerStorageMap(
         Long2ObjectOpenHashMap<DataLayer> arg0_m6c9f374bd12c562f, Long2IntOpenHashMap arg1_m6c9f374bd12c562f, int arg2_m6c9f374bd12c562f
      ) {
         super(arg0_m6c9f374bd12c562f);
         this.topSections = arg1_m6c9f374bd12c562f;
         arg1_m6c9f374bd12c562f.defaultReturnValue(arg2_m6c9f374bd12c562f);
         this.currentLowestY = arg2_m6c9f374bd12c562f;
      }
   }
}
