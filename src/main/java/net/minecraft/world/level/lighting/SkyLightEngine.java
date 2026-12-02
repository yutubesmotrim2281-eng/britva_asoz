package net.minecraft.world.level.lighting;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import org.jetbrains.annotations.VisibleForTesting;

public final class SkyLightEngine extends LightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, SkyLightSectionStorage> {
   private static final long REMOVE_TOP_SKY_SOURCE_ENTRY = LightEngine.QueueEntry.decreaseAllDirections(15);
   private static final long REMOVE_SKY_SOURCE_ENTRY = LightEngine.QueueEntry.decreaseSkipOneDirection(15, Direction.UP);
   private static final long ADD_SKY_SOURCE_ENTRY = LightEngine.QueueEntry.increaseSkipOneDirection(15, false, Direction.UP);
   private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
   private final ChunkSkyLightSources emptyChunkSources;

   private static boolean isSourceLevel(int arg0_m666561200e0b46ed) {
      return arg0_m666561200e0b46ed == 15;
   }

   private void addSourcesAbove(int arg0_m8db6292359dba6e4, int arg1_m8db6292359dba6e4, int arg2_m8db6292359dba6e4, int arg3_m8db6292359dba6e4) {
      int local5_1_m8db6292359dba6e4 = SectionPos.blockToSectionCoord(arg0_m8db6292359dba6e4);
      int local6_2_m8db6292359dba6e4 = SectionPos.blockToSectionCoord(arg1_m8db6292359dba6e4);
      int local7_3_m8db6292359dba6e4 = Math.max(
         Math.max(
            this.getLowestSourceY(arg0_m8db6292359dba6e4 - 1, arg1_m8db6292359dba6e4, Integer.MIN_VALUE),
            this.getLowestSourceY(arg0_m8db6292359dba6e4 + 1, arg1_m8db6292359dba6e4, Integer.MIN_VALUE)
         ),
         Math.max(
            this.getLowestSourceY(arg0_m8db6292359dba6e4, arg1_m8db6292359dba6e4 - 1, Integer.MIN_VALUE),
            this.getLowestSourceY(arg0_m8db6292359dba6e4, arg1_m8db6292359dba6e4 + 1, Integer.MIN_VALUE)
         )
      );
      int local8_4_m8db6292359dba6e4 = Math.max(arg2_m8db6292359dba6e4, arg3_m8db6292359dba6e4);

      for (long local9_5_m8db6292359dba6e4 = SectionPos.asLong(
            local5_1_m8db6292359dba6e4, SectionPos.blockToSectionCoord(local8_4_m8db6292359dba6e4), local6_2_m8db6292359dba6e4
         );
         !this.storage.isAboveData(local9_5_m8db6292359dba6e4);
         local9_5_m8db6292359dba6e4 = SectionPos.offset(local9_5_m8db6292359dba6e4, Direction.UP)
      ) {
         if (this.storage.storingLightForSection(local9_5_m8db6292359dba6e4)) {
            int local11_6_m8db6292359dba6e4 = SectionPos.sectionToBlockCoord(SectionPos.y(local9_5_m8db6292359dba6e4));
            int local12_7_m8db6292359dba6e4 = local11_6_m8db6292359dba6e4 + 15;

            for (int local13_8_m8db6292359dba6e4 = Math.max(local11_6_m8db6292359dba6e4, local8_4_m8db6292359dba6e4);
               local13_8_m8db6292359dba6e4 <= local12_7_m8db6292359dba6e4;
               local13_8_m8db6292359dba6e4++
            ) {
               long local14_9_m8db6292359dba6e4 = BlockPos.asLong(arg0_m8db6292359dba6e4, local13_8_m8db6292359dba6e4, arg1_m8db6292359dba6e4);
               if (isSourceLevel(this.storage.getStoredLevel(local14_9_m8db6292359dba6e4))) {
                  return;
               }

               this.storage.setStoredLevel(local14_9_m8db6292359dba6e4, 15);
               if (local13_8_m8db6292359dba6e4 < local7_3_m8db6292359dba6e4 || local13_8_m8db6292359dba6e4 == arg2_m8db6292359dba6e4) {
                  this.enqueueIncrease(local14_9_m8db6292359dba6e4, ADD_SKY_SOURCE_ENTRY);
               }
            }
         }
      }
   }

   @VisibleForTesting
   protected SkyLightEngine(LightChunkGetter arg0_m50381d2382e1de35, SkyLightSectionStorage arg1_m50381d2382e1de35) {
      super(arg0_m50381d2382e1de35, arg1_m50381d2382e1de35);
      this.emptyChunkSources = new ChunkSkyLightSources(arg0_m50381d2382e1de35.getLevel());
   }

   @Override
   protected void propagateDecrease(long arg0_m12f0731c12a014e9, long arg1_m12f0731c12a014e9) {
      int local5_1_m12f0731c12a014e9 = this.countEmptySectionsBelowIfAtBorder(arg0_m12f0731c12a014e9);
      int local6_2_m12f0731c12a014e9 = LightEngine.QueueEntry.getFromLevel(arg1_m12f0731c12a014e9);

      for (Direction local10_4_m12f0731c12a014e9 : PROPAGATION_DIRECTIONS) {
         if (LightEngine.QueueEntry.shouldPropagateInDirection(arg1_m12f0731c12a014e9, local10_4_m12f0731c12a014e9)) {
            long local11_5_m12f0731c12a014e9 = BlockPos.offset(arg0_m12f0731c12a014e9, local10_4_m12f0731c12a014e9);
            if (this.storage.storingLightForSection(SectionPos.blockToSection(local11_5_m12f0731c12a014e9))) {
               int local13_6_m12f0731c12a014e9 = this.storage.getStoredLevel(local11_5_m12f0731c12a014e9);
               if (local13_6_m12f0731c12a014e9 != 0) {
                  if (local13_6_m12f0731c12a014e9 <= local6_2_m12f0731c12a014e9 - 1) {
                     this.storage.setStoredLevel(local11_5_m12f0731c12a014e9, 0);
                     this.enqueueDecrease(
                        local11_5_m12f0731c12a014e9,
                        LightEngine.QueueEntry.decreaseSkipOneDirection(local13_6_m12f0731c12a014e9, local10_4_m12f0731c12a014e9.getOpposite())
                     );
                     this.propagateFromEmptySections(
                        local11_5_m12f0731c12a014e9, local10_4_m12f0731c12a014e9, local13_6_m12f0731c12a014e9, false, local5_1_m12f0731c12a014e9
                     );
                  } else {
                     this.enqueueIncrease(
                        local11_5_m12f0731c12a014e9,
                        LightEngine.QueueEntry.increaseOnlyOneDirection(local13_6_m12f0731c12a014e9, false, local10_4_m12f0731c12a014e9.getOpposite())
                     );
                  }
               }
            }
         }
      }
   }

   @Nullable
   private ChunkSkyLightSources getChunkSources(int arg0_md782a8a967ad9088, int arg1_md782a8a967ad9088) {
      LightChunk local3_1_md782a8a967ad9088 = this.chunkSource.getChunkForLighting(arg0_md782a8a967ad9088, arg1_md782a8a967ad9088);
      return local3_1_md782a8a967ad9088 != null ? local3_1_md782a8a967ad9088.getSkyLightSources() : null;
   }

   private void updateSourcesInColumn(int arg0_mcc080a92ea7aafa4, int arg1_mcc080a92ea7aafa4, int arg2_mcc080a92ea7aafa4) {
      int local4_1_mcc080a92ea7aafa4 = SectionPos.sectionToBlockCoord(this.storage.getBottomSectionY());
      this.removeSourcesBelow(arg0_mcc080a92ea7aafa4, arg1_mcc080a92ea7aafa4, arg2_mcc080a92ea7aafa4, local4_1_mcc080a92ea7aafa4);
      this.addSourcesAbove(arg0_mcc080a92ea7aafa4, arg1_mcc080a92ea7aafa4, arg2_mcc080a92ea7aafa4, local4_1_mcc080a92ea7aafa4);
   }

   private void removeSourcesBelow(int arg0_m04b0ec968b47fdb3, int arg1_m04b0ec968b47fdb3, int arg2_m04b0ec968b47fdb3, int arg3_m04b0ec968b47fdb3) {
      if (arg2_m04b0ec968b47fdb3 > arg3_m04b0ec968b47fdb3) {
         int local5_1_m04b0ec968b47fdb3 = SectionPos.blockToSectionCoord(arg0_m04b0ec968b47fdb3);
         int local6_2_m04b0ec968b47fdb3 = SectionPos.blockToSectionCoord(arg1_m04b0ec968b47fdb3);
         int local7_3_m04b0ec968b47fdb3 = arg2_m04b0ec968b47fdb3 - 1;

         for (int local8_4_m04b0ec968b47fdb3 = SectionPos.blockToSectionCoord(local7_3_m04b0ec968b47fdb3);
            this.storage.hasLightDataAtOrBelow(local8_4_m04b0ec968b47fdb3);
            local8_4_m04b0ec968b47fdb3--
         ) {
            if (this.storage.storingLightForSection(SectionPos.asLong(local5_1_m04b0ec968b47fdb3, local8_4_m04b0ec968b47fdb3, local6_2_m04b0ec968b47fdb3))) {
               int local9_5_m04b0ec968b47fdb3 = SectionPos.sectionToBlockCoord(local8_4_m04b0ec968b47fdb3);
               int local10_6_m04b0ec968b47fdb3 = local9_5_m04b0ec968b47fdb3 + 15;

               for (int local11_7_m04b0ec968b47fdb3 = Math.min(local10_6_m04b0ec968b47fdb3, local7_3_m04b0ec968b47fdb3);
                  local11_7_m04b0ec968b47fdb3 >= local9_5_m04b0ec968b47fdb3;
                  local11_7_m04b0ec968b47fdb3--
               ) {
                  long local12_8_m04b0ec968b47fdb3 = BlockPos.asLong(arg0_m04b0ec968b47fdb3, local11_7_m04b0ec968b47fdb3, arg1_m04b0ec968b47fdb3);
                  if (!isSourceLevel(this.storage.getStoredLevel(local12_8_m04b0ec968b47fdb3))) {
                     return;
                  }

                  this.storage.setStoredLevel(local12_8_m04b0ec968b47fdb3, 0);
                  this.enqueueDecrease(
                     local12_8_m04b0ec968b47fdb3,
                     local11_7_m04b0ec968b47fdb3 == arg2_m04b0ec968b47fdb3 - 1 ? REMOVE_TOP_SKY_SOURCE_ENTRY : REMOVE_SKY_SOURCE_ENTRY
                  );
               }
            }
         }
      }
   }

   @Override
   public void setLightEnabled(ChunkPos arg0_m4c6c93d0fc954098, boolean arg1_m4c6c93d0fc954098) {
      super.setLightEnabled(arg0_m4c6c93d0fc954098, arg1_m4c6c93d0fc954098);
      if (arg1_m4c6c93d0fc954098) {
         ChunkSkyLightSources local3_1_m4c6c93d0fc954098 = Objects.requireNonNullElse(
            this.getChunkSources(arg0_m4c6c93d0fc954098.x, arg0_m4c6c93d0fc954098.z), this.emptyChunkSources
         );
         int local4_2_m4c6c93d0fc954098 = local3_1_m4c6c93d0fc954098.getHighestLowestSourceY() - 1;
         int local5_3_m4c6c93d0fc954098 = SectionPos.blockToSectionCoord(local4_2_m4c6c93d0fc954098) + 1;
         long local6_4_m4c6c93d0fc954098 = SectionPos.getZeroNode(arg0_m4c6c93d0fc954098.x, arg0_m4c6c93d0fc954098.z);
         int local8_5_m4c6c93d0fc954098 = this.storage.getTopSectionY(local6_4_m4c6c93d0fc954098);
         int local9_6_m4c6c93d0fc954098 = Math.max(this.storage.getBottomSectionY(), local5_3_m4c6c93d0fc954098);

         for (int local10_7_m4c6c93d0fc954098 = local8_5_m4c6c93d0fc954098 - 1;
            local10_7_m4c6c93d0fc954098 >= local9_6_m4c6c93d0fc954098;
            local10_7_m4c6c93d0fc954098--
         ) {
            DataLayer local11_8_m4c6c93d0fc954098 = this.storage
               .getDataLayerToWrite(SectionPos.asLong(arg0_m4c6c93d0fc954098.x, local10_7_m4c6c93d0fc954098, arg0_m4c6c93d0fc954098.z));
            if (local11_8_m4c6c93d0fc954098 != null && local11_8_m4c6c93d0fc954098.isEmpty()) {
               local11_8_m4c6c93d0fc954098.fill(15);
            }
         }
      }
   }

   @Override
   protected void checkNode(long arg0_m0e70a847523d9c00) {
      int local3_1_m0e70a847523d9c00 = BlockPos.getX(arg0_m0e70a847523d9c00);
      int local4_2_m0e70a847523d9c00 = BlockPos.getY(arg0_m0e70a847523d9c00);
      int local5_3_m0e70a847523d9c00 = BlockPos.getZ(arg0_m0e70a847523d9c00);
      long local6_4_m0e70a847523d9c00 = SectionPos.blockToSection(arg0_m0e70a847523d9c00);
      int local8_7_m0e70a847523d9c00 = this.storage.lightOnInSection(local6_4_m0e70a847523d9c00)
         ? this.getLowestSourceY(local3_1_m0e70a847523d9c00, local5_3_m0e70a847523d9c00, Integer.MAX_VALUE)
         : Integer.MAX_VALUE;
      if (local8_7_m0e70a847523d9c00 != Integer.MAX_VALUE) {
         this.updateSourcesInColumn(local3_1_m0e70a847523d9c00, local5_3_m0e70a847523d9c00, local8_7_m0e70a847523d9c00);
      }

      if (this.storage.storingLightForSection(local6_4_m0e70a847523d9c00)) {
         boolean local9_11_m0e70a847523d9c00 = local4_2_m0e70a847523d9c00 >= local8_7_m0e70a847523d9c00;
         if (local9_11_m0e70a847523d9c00) {
            this.enqueueDecrease(arg0_m0e70a847523d9c00, REMOVE_SKY_SOURCE_ENTRY);
            this.enqueueIncrease(arg0_m0e70a847523d9c00, ADD_SKY_SOURCE_ENTRY);
         } else {
            int local10_13_m0e70a847523d9c00 = this.storage.getStoredLevel(arg0_m0e70a847523d9c00);
            if (local10_13_m0e70a847523d9c00 > 0) {
               this.storage.setStoredLevel(arg0_m0e70a847523d9c00, 0);
               this.enqueueDecrease(arg0_m0e70a847523d9c00, LightEngine.QueueEntry.decreaseAllDirections(local10_13_m0e70a847523d9c00));
            } else {
               this.enqueueDecrease(arg0_m0e70a847523d9c00, PULL_LIGHT_IN_ENTRY);
            }
         }
      }
   }

   @Override
   protected void propagateIncrease(long arg0_ma9855c040cbc9133, long arg1_ma9855c040cbc9133, int arg2_ma9855c040cbc9133) {
      BlockState local6_1_ma9855c040cbc9133 = null;
      int local7_2_ma9855c040cbc9133 = this.countEmptySectionsBelowIfAtBorder(arg0_ma9855c040cbc9133);

      for (Direction local11_4_ma9855c040cbc9133 : PROPAGATION_DIRECTIONS) {
         if (LightEngine.QueueEntry.shouldPropagateInDirection(arg1_ma9855c040cbc9133, local11_4_ma9855c040cbc9133)) {
            long local12_5_ma9855c040cbc9133 = BlockPos.offset(arg0_ma9855c040cbc9133, local11_4_ma9855c040cbc9133);
            if (this.storage.storingLightForSection(SectionPos.blockToSection(local12_5_ma9855c040cbc9133))) {
               int local14_6_ma9855c040cbc9133 = this.storage.getStoredLevel(local12_5_ma9855c040cbc9133);
               int local15_7_ma9855c040cbc9133 = arg2_ma9855c040cbc9133 - 1;
               if (local15_7_ma9855c040cbc9133 > local14_6_ma9855c040cbc9133) {
                  this.mutablePos.set(local12_5_ma9855c040cbc9133);
                  BlockState local16_8_ma9855c040cbc9133 = this.getState(this.mutablePos);
                  int local17_9_ma9855c040cbc9133 = arg2_ma9855c040cbc9133 - this.getOpacity(local16_8_ma9855c040cbc9133);
                  if (local17_9_ma9855c040cbc9133 > local14_6_ma9855c040cbc9133) {
                     if (local6_1_ma9855c040cbc9133 == null) {
                        local6_1_ma9855c040cbc9133 = LightEngine.QueueEntry.isFromEmptyShape(arg1_ma9855c040cbc9133)
                           ? Blocks.AIR.defaultBlockState()
                           : this.getState(this.mutablePos.set(arg0_ma9855c040cbc9133));
                     }

                     if (!this.shapeOccludes(local6_1_ma9855c040cbc9133, local16_8_ma9855c040cbc9133, local11_4_ma9855c040cbc9133)) {
                        this.storage.setStoredLevel(local12_5_ma9855c040cbc9133, local17_9_ma9855c040cbc9133);
                        if (local17_9_ma9855c040cbc9133 > 1) {
                           this.enqueueIncrease(
                              local12_5_ma9855c040cbc9133,
                              LightEngine.QueueEntry.increaseSkipOneDirection(
                                 local17_9_ma9855c040cbc9133, isEmptyShape(local16_8_ma9855c040cbc9133), local11_4_ma9855c040cbc9133.getOpposite()
                              )
                           );
                        }

                        this.propagateFromEmptySections(
                           local12_5_ma9855c040cbc9133, local11_4_ma9855c040cbc9133, local17_9_ma9855c040cbc9133, true, local7_2_ma9855c040cbc9133
                        );
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void propagateLightSources(ChunkPos arg0_ma43a166cd5f8db25) {
      long local2_1_ma43a166cd5f8db25 = SectionPos.getZeroNode(arg0_ma43a166cd5f8db25.x, arg0_ma43a166cd5f8db25.z);
      this.storage.setLightEnabled(local2_1_ma43a166cd5f8db25, true);
      ChunkSkyLightSources local4_2_ma43a166cd5f8db25 = Objects.requireNonNullElse(
         this.getChunkSources(arg0_ma43a166cd5f8db25.x, arg0_ma43a166cd5f8db25.z), this.emptyChunkSources
      );
      ChunkSkyLightSources local5_3_ma43a166cd5f8db25 = Objects.requireNonNullElse(
         this.getChunkSources(arg0_ma43a166cd5f8db25.x, arg0_ma43a166cd5f8db25.z - 1), this.emptyChunkSources
      );
      ChunkSkyLightSources local6_4_ma43a166cd5f8db25 = Objects.requireNonNullElse(
         this.getChunkSources(arg0_ma43a166cd5f8db25.x, arg0_ma43a166cd5f8db25.z + 1), this.emptyChunkSources
      );
      ChunkSkyLightSources local7_5_ma43a166cd5f8db25 = Objects.requireNonNullElse(
         this.getChunkSources(arg0_ma43a166cd5f8db25.x - 1, arg0_ma43a166cd5f8db25.z), this.emptyChunkSources
      );
      ChunkSkyLightSources local8_6_ma43a166cd5f8db25 = Objects.requireNonNullElse(
         this.getChunkSources(arg0_ma43a166cd5f8db25.x + 1, arg0_ma43a166cd5f8db25.z), this.emptyChunkSources
      );
      int local9_7_ma43a166cd5f8db25 = this.storage.getTopSectionY(local2_1_ma43a166cd5f8db25);
      int local10_8_ma43a166cd5f8db25 = this.storage.getBottomSectionY();
      int local11_9_ma43a166cd5f8db25 = SectionPos.sectionToBlockCoord(arg0_ma43a166cd5f8db25.x);
      int local12_10_ma43a166cd5f8db25 = SectionPos.sectionToBlockCoord(arg0_ma43a166cd5f8db25.z);

      for (int local13_11_ma43a166cd5f8db25 = local9_7_ma43a166cd5f8db25 - 1;
         local13_11_ma43a166cd5f8db25 >= local10_8_ma43a166cd5f8db25;
         local13_11_ma43a166cd5f8db25--
      ) {
         long local14_12_ma43a166cd5f8db25 = SectionPos.asLong(arg0_ma43a166cd5f8db25.x, local13_11_ma43a166cd5f8db25, arg0_ma43a166cd5f8db25.z);
         DataLayer local16_13_ma43a166cd5f8db25 = this.storage.getDataLayerToWrite(local14_12_ma43a166cd5f8db25);
         if (local16_13_ma43a166cd5f8db25 != null) {
            int local17_14_ma43a166cd5f8db25 = SectionPos.sectionToBlockCoord(local13_11_ma43a166cd5f8db25);
            int local18_15_ma43a166cd5f8db25 = local17_14_ma43a166cd5f8db25 + 15;
            boolean local19_16_ma43a166cd5f8db25 = false;

            for (int local20_17_ma43a166cd5f8db25 = 0; local20_17_ma43a166cd5f8db25 < 16; local20_17_ma43a166cd5f8db25++) {
               for (int local21_18_ma43a166cd5f8db25 = 0; local21_18_ma43a166cd5f8db25 < 16; local21_18_ma43a166cd5f8db25++) {
                  int local22_19_ma43a166cd5f8db25 = local4_2_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25, local20_17_ma43a166cd5f8db25);
                  if (local22_19_ma43a166cd5f8db25 <= local18_15_ma43a166cd5f8db25) {
                     int local23_22_ma43a166cd5f8db25 = local20_17_ma43a166cd5f8db25 == 0
                        ? local5_3_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25, 15)
                        : local4_2_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25, local20_17_ma43a166cd5f8db25 - 1);
                     int local24_25_ma43a166cd5f8db25 = local20_17_ma43a166cd5f8db25 == 15
                        ? local6_4_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25, 0)
                        : local4_2_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25, local20_17_ma43a166cd5f8db25 + 1);
                     int local25_28_ma43a166cd5f8db25 = local21_18_ma43a166cd5f8db25 == 0
                        ? local7_5_ma43a166cd5f8db25.getLowestSourceY(15, local20_17_ma43a166cd5f8db25)
                        : local4_2_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25 - 1, local20_17_ma43a166cd5f8db25);
                     int local26_31_ma43a166cd5f8db25 = local21_18_ma43a166cd5f8db25 == 15
                        ? local8_6_ma43a166cd5f8db25.getLowestSourceY(0, local20_17_ma43a166cd5f8db25)
                        : local4_2_ma43a166cd5f8db25.getLowestSourceY(local21_18_ma43a166cd5f8db25 + 1, local20_17_ma43a166cd5f8db25);
                     int local27_32_ma43a166cd5f8db25 = Math.max(
                        Math.max(local23_22_ma43a166cd5f8db25, local24_25_ma43a166cd5f8db25),
                        Math.max(local25_28_ma43a166cd5f8db25, local26_31_ma43a166cd5f8db25)
                     );

                     for (int local28_33_ma43a166cd5f8db25 = local18_15_ma43a166cd5f8db25;
                        local28_33_ma43a166cd5f8db25 >= Math.max(local17_14_ma43a166cd5f8db25, local22_19_ma43a166cd5f8db25);
                        local28_33_ma43a166cd5f8db25--
                     ) {
                        local16_13_ma43a166cd5f8db25.set(
                           local21_18_ma43a166cd5f8db25, SectionPos.sectionRelative(local28_33_ma43a166cd5f8db25), local20_17_ma43a166cd5f8db25, 15
                        );
                        if (local28_33_ma43a166cd5f8db25 == local22_19_ma43a166cd5f8db25 || local28_33_ma43a166cd5f8db25 < local27_32_ma43a166cd5f8db25) {
                           long local29_35_ma43a166cd5f8db25 = BlockPos.asLong(
                              local11_9_ma43a166cd5f8db25 + local21_18_ma43a166cd5f8db25,
                              local28_33_ma43a166cd5f8db25,
                              local12_10_ma43a166cd5f8db25 + local20_17_ma43a166cd5f8db25
                           );
                           this.enqueueIncrease(
                              local29_35_ma43a166cd5f8db25,
                              LightEngine.QueueEntry.increaseSkySourceInDirections(
                                 local28_33_ma43a166cd5f8db25 == local22_19_ma43a166cd5f8db25,
                                 local28_33_ma43a166cd5f8db25 < local23_22_ma43a166cd5f8db25,
                                 local28_33_ma43a166cd5f8db25 < local24_25_ma43a166cd5f8db25,
                                 local28_33_ma43a166cd5f8db25 < local25_28_ma43a166cd5f8db25,
                                 local28_33_ma43a166cd5f8db25 < local26_31_ma43a166cd5f8db25
                              )
                           );
                        }
                     }

                     if (local22_19_ma43a166cd5f8db25 < local17_14_ma43a166cd5f8db25) {
                        local19_16_ma43a166cd5f8db25 = true;
                     }
                  }
               }
            }

            if (!local19_16_ma43a166cd5f8db25) {
               break;
            }
         }
      }
   }

   private int getLowestSourceY(int arg0_m7d48fdcb546e76bf, int arg1_m7d48fdcb546e76bf, int arg2_m7d48fdcb546e76bf) {
      ChunkSkyLightSources local4_1_m7d48fdcb546e76bf = this.getChunkSources(
         SectionPos.blockToSectionCoord(arg0_m7d48fdcb546e76bf), SectionPos.blockToSectionCoord(arg1_m7d48fdcb546e76bf)
      );
      return local4_1_m7d48fdcb546e76bf == null
         ? arg2_m7d48fdcb546e76bf
         : local4_1_m7d48fdcb546e76bf.getLowestSourceY(SectionPos.sectionRelative(arg0_m7d48fdcb546e76bf), SectionPos.sectionRelative(arg1_m7d48fdcb546e76bf));
   }

   private static boolean crossedSectionEdge(Direction arg0_m5aedd49bdbdee632, int arg1_m5aedd49bdbdee632, int arg2_m5aedd49bdbdee632) {
      return switch (arg0_m5aedd49bdbdee632) {
         case NORTH -> arg2_m5aedd49bdbdee632 == 15;
         case SOUTH -> arg2_m5aedd49bdbdee632 == 0;
         case WEST -> arg1_m5aedd49bdbdee632 == 15;
         case EAST -> arg1_m5aedd49bdbdee632 == 0;
         default -> false;
      };
   }

   private void propagateFromEmptySections(
      long arg0_ma4b3244124b4266c, Direction arg1_ma4b3244124b4266c, int arg2_ma4b3244124b4266c, boolean arg3_ma4b3244124b4266c, int arg4_ma4b3244124b4266c
   ) {
      if (arg4_ma4b3244124b4266c != 0) {
         int local7_1_ma4b3244124b4266c = BlockPos.getX(arg0_ma4b3244124b4266c);
         int local8_2_ma4b3244124b4266c = BlockPos.getZ(arg0_ma4b3244124b4266c);
         if (crossedSectionEdge(
            arg1_ma4b3244124b4266c, SectionPos.sectionRelative(local7_1_ma4b3244124b4266c), SectionPos.sectionRelative(local8_2_ma4b3244124b4266c)
         )) {
            int local9_3_ma4b3244124b4266c = BlockPos.getY(arg0_ma4b3244124b4266c);
            int local10_4_ma4b3244124b4266c = SectionPos.blockToSectionCoord(local7_1_ma4b3244124b4266c);
            int local11_5_ma4b3244124b4266c = SectionPos.blockToSectionCoord(local8_2_ma4b3244124b4266c);
            int local12_6_ma4b3244124b4266c = SectionPos.blockToSectionCoord(local9_3_ma4b3244124b4266c) - 1;
            int local13_7_ma4b3244124b4266c = local12_6_ma4b3244124b4266c - arg4_ma4b3244124b4266c + 1;

            while (local12_6_ma4b3244124b4266c >= local13_7_ma4b3244124b4266c) {
               if (!this.storage
                  .storingLightForSection(SectionPos.asLong(local10_4_ma4b3244124b4266c, local12_6_ma4b3244124b4266c, local11_5_ma4b3244124b4266c))) {
                  local12_6_ma4b3244124b4266c--;
               } else {
                  int local14_9_ma4b3244124b4266c = SectionPos.sectionToBlockCoord(local12_6_ma4b3244124b4266c);

                  for (int local15_10_ma4b3244124b4266c = 15; local15_10_ma4b3244124b4266c >= 0; local15_10_ma4b3244124b4266c--) {
                     long local16_11_ma4b3244124b4266c = BlockPos.asLong(
                        local7_1_ma4b3244124b4266c, local14_9_ma4b3244124b4266c + local15_10_ma4b3244124b4266c, local8_2_ma4b3244124b4266c
                     );
                     if (arg3_ma4b3244124b4266c) {
                        this.storage.setStoredLevel(local16_11_ma4b3244124b4266c, arg2_ma4b3244124b4266c);
                        if (arg2_ma4b3244124b4266c > 1) {
                           this.enqueueIncrease(
                              local16_11_ma4b3244124b4266c,
                              LightEngine.QueueEntry.increaseSkipOneDirection(arg2_ma4b3244124b4266c, true, arg1_ma4b3244124b4266c.getOpposite())
                           );
                        }
                     } else {
                        this.storage.setStoredLevel(local16_11_ma4b3244124b4266c, 0);
                        this.enqueueDecrease(
                           local16_11_ma4b3244124b4266c,
                           LightEngine.QueueEntry.decreaseSkipOneDirection(arg2_ma4b3244124b4266c, arg1_ma4b3244124b4266c.getOpposite())
                        );
                     }
                  }

                  local12_6_ma4b3244124b4266c--;
               }
            }
         }
      }
   }

   private int countEmptySectionsBelowIfAtBorder(long arg0_mccd1cc0d0d524fc5) {
      int local3_1_mccd1cc0d0d524fc5 = BlockPos.getY(arg0_mccd1cc0d0d524fc5);
      int local4_2_mccd1cc0d0d524fc5 = SectionPos.sectionRelative(local3_1_mccd1cc0d0d524fc5);
      if (local4_2_mccd1cc0d0d524fc5 != 0) {
         return 0;
      }

      int local5_4_mccd1cc0d0d524fc5 = BlockPos.getX(arg0_mccd1cc0d0d524fc5);
      int local6_5_mccd1cc0d0d524fc5 = BlockPos.getZ(arg0_mccd1cc0d0d524fc5);
      int local7_6_mccd1cc0d0d524fc5 = SectionPos.sectionRelative(local5_4_mccd1cc0d0d524fc5);
      int local8_7_mccd1cc0d0d524fc5 = SectionPos.sectionRelative(local6_5_mccd1cc0d0d524fc5);
      if (local7_6_mccd1cc0d0d524fc5 != 0 && local7_6_mccd1cc0d0d524fc5 != 15 && local8_7_mccd1cc0d0d524fc5 != 0 && local8_7_mccd1cc0d0d524fc5 != 15) {
         return 0;
      }

      int local9_9_mccd1cc0d0d524fc5 = SectionPos.blockToSectionCoord(local5_4_mccd1cc0d0d524fc5);
      int local10_10_mccd1cc0d0d524fc5 = SectionPos.blockToSectionCoord(local3_1_mccd1cc0d0d524fc5);
      int local11_11_mccd1cc0d0d524fc5 = SectionPos.blockToSectionCoord(local6_5_mccd1cc0d0d524fc5);
      int local12_12_mccd1cc0d0d524fc5 = 0;

      while (
         !this.storage
               .storingLightForSection(
                  SectionPos.asLong(local9_9_mccd1cc0d0d524fc5, local10_10_mccd1cc0d0d524fc5 - local12_12_mccd1cc0d0d524fc5 - 1, local11_11_mccd1cc0d0d524fc5)
               )
            && this.storage.hasLightDataAtOrBelow(local10_10_mccd1cc0d0d524fc5 - local12_12_mccd1cc0d0d524fc5 - 1)
      ) {
         local12_12_mccd1cc0d0d524fc5++;
      }

      return local12_12_mccd1cc0d0d524fc5;
   }

   public SkyLightEngine(LightChunkGetter arg0_mb3ab5a0285c48d67) {
      this(arg0_mb3ab5a0285c48d67, new SkyLightSectionStorage(arg0_mb3ab5a0285c48d67));
   }
}
