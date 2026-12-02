package net.minecraft.world.level.lighting;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;

public final class BlockLightEngine extends LightEngine<BlockLightSectionStorage.BlockDataLayerStorageMap, BlockLightSectionStorage> {
   private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

   public BlockLightEngine(LightChunkGetter arg0_mdcebd9b658f6aef6) {
      this(arg0_mdcebd9b658f6aef6, new BlockLightSectionStorage(arg0_mdcebd9b658f6aef6));
   }

   @Override
   protected void propagateIncrease(long arg0_mc44e790e030f92c7, long arg1_mc44e790e030f92c7, int arg2_mc44e790e030f92c7) {
      BlockState local6_1_mc44e790e030f92c7 = null;

      for (Direction local10_3_mc44e790e030f92c7 : PROPAGATION_DIRECTIONS) {
         if (LightEngine.QueueEntry.shouldPropagateInDirection(arg1_mc44e790e030f92c7, local10_3_mc44e790e030f92c7)) {
            long local11_4_mc44e790e030f92c7 = BlockPos.offset(arg0_mc44e790e030f92c7, local10_3_mc44e790e030f92c7);
            if (this.storage.storingLightForSection(SectionPos.blockToSection(local11_4_mc44e790e030f92c7))) {
               int local13_5_mc44e790e030f92c7 = this.storage.getStoredLevel(local11_4_mc44e790e030f92c7);
               int local14_6_mc44e790e030f92c7 = arg2_mc44e790e030f92c7 - 1;
               if (local14_6_mc44e790e030f92c7 > local13_5_mc44e790e030f92c7) {
                  this.mutablePos.set(local11_4_mc44e790e030f92c7);
                  BlockState local15_7_mc44e790e030f92c7 = this.getState(this.mutablePos);
                  int local16_8_mc44e790e030f92c7 = arg2_mc44e790e030f92c7 - this.getOpacity(local15_7_mc44e790e030f92c7);
                  if (local16_8_mc44e790e030f92c7 > local13_5_mc44e790e030f92c7) {
                     if (local6_1_mc44e790e030f92c7 == null) {
                        local6_1_mc44e790e030f92c7 = LightEngine.QueueEntry.isFromEmptyShape(arg1_mc44e790e030f92c7)
                           ? Blocks.AIR.defaultBlockState()
                           : this.getState(this.mutablePos.set(arg0_mc44e790e030f92c7));
                     }

                     if (!this.shapeOccludes(local6_1_mc44e790e030f92c7, local15_7_mc44e790e030f92c7, local10_3_mc44e790e030f92c7)) {
                        this.storage.setStoredLevel(local11_4_mc44e790e030f92c7, local16_8_mc44e790e030f92c7);
                        if (local16_8_mc44e790e030f92c7 > 1) {
                           this.enqueueIncrease(
                              local11_4_mc44e790e030f92c7,
                              LightEngine.QueueEntry.increaseSkipOneDirection(
                                 local16_8_mc44e790e030f92c7, isEmptyShape(local15_7_mc44e790e030f92c7), local10_3_mc44e790e030f92c7.getOpposite()
                              )
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void propagateLightSources(ChunkPos arg0_m5d571aa286821634) {
      this.setLightEnabled(arg0_m5d571aa286821634, true);
      LightChunk local2_1_m5d571aa286821634 = this.chunkSource.getChunkForLighting(arg0_m5d571aa286821634.x, arg0_m5d571aa286821634.z);
      if (local2_1_m5d571aa286821634 != null) {
         local2_1_m5d571aa286821634.findBlockLightSources(
            (arg0_m9ecee1cfdf6f376c, arg1_m9ecee1cfdf6f376c) -> {
               int local3_1_m9ecee1cfdf6f376c = arg1_m9ecee1cfdf6f376c.getLightEmission();
               this.enqueueIncrease(
                  arg0_m9ecee1cfdf6f376c.asLong(),
                  LightEngine.QueueEntry.increaseLightFromEmission(local3_1_m9ecee1cfdf6f376c, isEmptyShape(arg1_m9ecee1cfdf6f376c))
               );
            }
         );
      }
   }

   @VisibleForTesting
   public BlockLightEngine(LightChunkGetter arg0_mb38c640fdc4267b2, BlockLightSectionStorage arg1_mb38c640fdc4267b2) {
      super(arg0_mb38c640fdc4267b2, arg1_mb38c640fdc4267b2);
   }

   @Override
   protected void propagateDecrease(long arg0_m6cd0a03119805060, long arg1_m6cd0a03119805060) {
      int local5_1_m6cd0a03119805060 = LightEngine.QueueEntry.getFromLevel(arg1_m6cd0a03119805060);

      for (Direction local9_3_m6cd0a03119805060 : PROPAGATION_DIRECTIONS) {
         if (LightEngine.QueueEntry.shouldPropagateInDirection(arg1_m6cd0a03119805060, local9_3_m6cd0a03119805060)) {
            long local10_4_m6cd0a03119805060 = BlockPos.offset(arg0_m6cd0a03119805060, local9_3_m6cd0a03119805060);
            if (this.storage.storingLightForSection(SectionPos.blockToSection(local10_4_m6cd0a03119805060))) {
               int local12_5_m6cd0a03119805060 = this.storage.getStoredLevel(local10_4_m6cd0a03119805060);
               if (local12_5_m6cd0a03119805060 != 0) {
                  if (local12_5_m6cd0a03119805060 <= local5_1_m6cd0a03119805060 - 1) {
                     BlockState local13_6_m6cd0a03119805060 = this.getState(this.mutablePos.set(local10_4_m6cd0a03119805060));
                     int local14_7_m6cd0a03119805060 = this.getEmission(local10_4_m6cd0a03119805060, local13_6_m6cd0a03119805060);
                     this.storage.setStoredLevel(local10_4_m6cd0a03119805060, 0);
                     if (local14_7_m6cd0a03119805060 < local12_5_m6cd0a03119805060) {
                        this.enqueueDecrease(
                           local10_4_m6cd0a03119805060,
                           LightEngine.QueueEntry.decreaseSkipOneDirection(local12_5_m6cd0a03119805060, local9_3_m6cd0a03119805060.getOpposite())
                        );
                     }

                     if (local14_7_m6cd0a03119805060 > 0) {
                        this.enqueueIncrease(
                           local10_4_m6cd0a03119805060,
                           LightEngine.QueueEntry.increaseLightFromEmission(local14_7_m6cd0a03119805060, isEmptyShape(local13_6_m6cd0a03119805060))
                        );
                     }
                  } else {
                     this.enqueueIncrease(
                        local10_4_m6cd0a03119805060,
                        LightEngine.QueueEntry.increaseOnlyOneDirection(local12_5_m6cd0a03119805060, false, local9_3_m6cd0a03119805060.getOpposite())
                     );
                  }
               }
            }
         }
      }
   }

   private int getEmission(long arg0_m1c39eabb28c6877a, BlockState arg1_m1c39eabb28c6877a) {
      int local4_1_m1c39eabb28c6877a = arg1_m1c39eabb28c6877a.getLightEmission();
      return local4_1_m1c39eabb28c6877a > 0 && this.storage.lightOnInSection(SectionPos.blockToSection(arg0_m1c39eabb28c6877a))
         ? local4_1_m1c39eabb28c6877a
         : 0;
   }

   @Override
   protected void checkNode(long arg0_me669073442eb9f91) {
      long local3_1_me669073442eb9f91 = SectionPos.blockToSection(arg0_me669073442eb9f91);
      if (this.storage.storingLightForSection(local3_1_me669073442eb9f91)) {
         BlockState local5_2_me669073442eb9f91 = this.getState(this.mutablePos.set(arg0_me669073442eb9f91));
         int local6_3_me669073442eb9f91 = this.getEmission(arg0_me669073442eb9f91, local5_2_me669073442eb9f91);
         int local7_4_me669073442eb9f91 = this.storage.getStoredLevel(arg0_me669073442eb9f91);
         if (local6_3_me669073442eb9f91 < local7_4_me669073442eb9f91) {
            this.storage.setStoredLevel(arg0_me669073442eb9f91, 0);
            this.enqueueDecrease(arg0_me669073442eb9f91, LightEngine.QueueEntry.decreaseAllDirections(local7_4_me669073442eb9f91));
         } else {
            this.enqueueDecrease(arg0_me669073442eb9f91, PULL_LIGHT_IN_ENTRY);
         }

         if (local6_3_me669073442eb9f91 > 0) {
            this.enqueueIncrease(
               arg0_me669073442eb9f91, LightEngine.QueueEntry.increaseLightFromEmission(local6_3_me669073442eb9f91, isEmptyShape(local5_2_me669073442eb9f91))
            );
         }
      }
   }
}
