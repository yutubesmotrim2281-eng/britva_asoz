package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class TransientEntitySectionManager<T extends EntityAccess> {
   static final Logger LOGGER = LogUtils.getLogger();
   final LevelCallback<T> callbacks;
   final EntityLookup<T> entityStorage;
   final EntitySectionStorage<T> sectionStorage;
   private final LongSet tickingChunks = new LongOpenHashSet();
   private final LevelEntityGetter<T> entityGetter;

   void removeSectionIfEmpty(long arg0_m7a1fc20f689c2164, EntitySection<T> arg1_m7a1fc20f689c2164) {
      if (arg1_m7a1fc20f689c2164.isEmpty()) {
         this.sectionStorage.remove(arg0_m7a1fc20f689c2164);
      }
   }

   public TransientEntitySectionManager(Class<T> arg0_ma09a0ef06db9790b, LevelCallback<T> arg1_ma09a0ef06db9790b) {
      this.entityStorage = new EntityLookup<>();
      this.sectionStorage = new EntitySectionStorage<>(
         arg0_ma09a0ef06db9790b, arg0_m9d43ec1a6e3a67e6 -> this.tickingChunks.contains(arg0_m9d43ec1a6e3a67e6) ? Visibility.TICKING : Visibility.TRACKED
      );
      this.callbacks = arg1_ma09a0ef06db9790b;
      this.entityGetter = new LevelEntityGetterAdapter<>(this.entityStorage, this.sectionStorage);
   }

   public void startTicking(ChunkPos arg0_m24645c832ebde84c) {
      long local2_1_m24645c832ebde84c = arg0_m24645c832ebde84c.toLong();
      this.tickingChunks.add(local2_1_m24645c832ebde84c);
      this.sectionStorage
         .getExistingSectionsInChunk(local2_1_m24645c832ebde84c)
         .forEach(
            arg0_md599e053b151bd2a -> {
               Visibility local2_1_md599e053b151bd2a = arg0_md599e053b151bd2a.updateChunkStatus(Visibility.TICKING);
               if (!local2_1_md599e053b151bd2a.isTicking()) {
                  arg0_md599e053b151bd2a.getEntities()
                     .filter(arg0_m4b7608a4c3942f7c -> !arg0_m4b7608a4c3942f7c.isAlwaysTicking())
                     .forEach(this.callbacks::onTickingStart);
               }
            }
         );
   }

   @net.minecraft.util.VisibleForDebug
   public int count() {
      return this.entityStorage.count();
   }

   public LevelEntityGetter<T> getEntityGetter() {
      return this.entityGetter;
   }

   @net.minecraft.util.VisibleForDebug
   public String gatherStats() {
      return this.entityStorage.count() + "," + this.sectionStorage.count() + "," + this.tickingChunks.size();
   }

   public void addEntity(T arg0_md4597267d427fe76) {
      this.entityStorage.add(arg0_md4597267d427fe76);
      long local2_1_md4597267d427fe76 = SectionPos.asLong(arg0_md4597267d427fe76.blockPosition());
      EntitySection<T> local4_2_md4597267d427fe76 = this.sectionStorage.getOrCreateSection(local2_1_md4597267d427fe76);
      local4_2_md4597267d427fe76.add(arg0_md4597267d427fe76);
      arg0_md4597267d427fe76.setLevelCallback(
         new TransientEntitySectionManager.Callback(arg0_md4597267d427fe76, local2_1_md4597267d427fe76, local4_2_md4597267d427fe76)
      );
      this.callbacks.onCreated(arg0_md4597267d427fe76);
      this.callbacks.onTrackingStart(arg0_md4597267d427fe76);
      if (arg0_md4597267d427fe76.isAlwaysTicking() || local4_2_md4597267d427fe76.getStatus().isTicking()) {
         this.callbacks.onTickingStart(arg0_md4597267d427fe76);
      }
   }

   public void stopTicking(ChunkPos arg0_m15044ce6cfefc4a1) {
      long local2_1_m15044ce6cfefc4a1 = arg0_m15044ce6cfefc4a1.toLong();
      this.tickingChunks.remove(local2_1_m15044ce6cfefc4a1);
      this.sectionStorage
         .getExistingSectionsInChunk(local2_1_m15044ce6cfefc4a1)
         .forEach(
            arg0_mafb621a5b994145c -> {
               Visibility local2_1_mafb621a5b994145c = arg0_mafb621a5b994145c.updateChunkStatus(Visibility.TRACKED);
               if (local2_1_mafb621a5b994145c.isTicking()) {
                  arg0_mafb621a5b994145c.getEntities()
                     .filter(arg0_m040a5499d83365fb -> !arg0_m040a5499d83365fb.isAlwaysTicking())
                     .forEach(this.callbacks::onTickingEnd);
               }
            }
         );
   }

   class Callback implements EntityInLevelCallback {
      private final T entity;
      private long currentSectionKey;
      private EntitySection<T> currentSection;

      @Override
      public void onRemove(Entity.RemovalReason arg0_m81d9819a0ccbf2a1) {
         if (!this.currentSection.remove(this.entity)) {
            TransientEntitySectionManager.LOGGER
               .warn("Entity {} wasn't found in section {} (destroying due to {})", this.entity, SectionPos.of(this.currentSectionKey), arg0_m81d9819a0ccbf2a1);
         }

         Visibility local2_2_m81d9819a0ccbf2a1 = this.currentSection.getStatus();
         if (local2_2_m81d9819a0ccbf2a1.isTicking() || this.entity.isAlwaysTicking()) {
            TransientEntitySectionManager.this.callbacks.onTickingEnd(this.entity);
         }

         TransientEntitySectionManager.this.callbacks.onTrackingEnd(this.entity);
         TransientEntitySectionManager.this.callbacks.onDestroyed(this.entity);
         TransientEntitySectionManager.this.entityStorage.remove(this.entity);
         this.entity.setLevelCallback(NULL);
         TransientEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
      }

      @Override
      public void onMove() {
         BlockPos local1_1_m4fad6982a6205eb2 = this.entity.blockPosition();
         long local2_2_m4fad6982a6205eb2 = SectionPos.asLong(local1_1_m4fad6982a6205eb2);
         if (local2_2_m4fad6982a6205eb2 != this.currentSectionKey) {
            Visibility local4_3_m4fad6982a6205eb2 = this.currentSection.getStatus();
            if (!this.currentSection.remove(this.entity)) {
               TransientEntitySectionManager.LOGGER
                  .warn("Entity {} wasn't found in section {} (moving to {})", this.entity, SectionPos.of(this.currentSectionKey), local2_2_m4fad6982a6205eb2);
            }

            TransientEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
            EntitySection<T> local5_5_m4fad6982a6205eb2 = TransientEntitySectionManager.this.sectionStorage.getOrCreateSection(local2_2_m4fad6982a6205eb2);
            local5_5_m4fad6982a6205eb2.add(this.entity);
            this.currentSection = local5_5_m4fad6982a6205eb2;
            this.currentSectionKey = local2_2_m4fad6982a6205eb2;
            TransientEntitySectionManager.this.callbacks.onSectionChange(this.entity);
            if (!this.entity.isAlwaysTicking()) {
               boolean local6_6_m4fad6982a6205eb2 = local4_3_m4fad6982a6205eb2.isTicking();
               boolean local7_7_m4fad6982a6205eb2 = local5_5_m4fad6982a6205eb2.getStatus().isTicking();
               if (local6_6_m4fad6982a6205eb2 && !local7_7_m4fad6982a6205eb2) {
                  TransientEntitySectionManager.this.callbacks.onTickingEnd(this.entity);
               } else if (!local6_6_m4fad6982a6205eb2 && local7_7_m4fad6982a6205eb2) {
                  TransientEntitySectionManager.this.callbacks.onTickingStart(this.entity);
               }
            }
         }
      }

      Callback(T arg1_m952929084bf66033, long arg2_m952929084bf66033, EntitySection<T> arg3_m952929084bf66033) {
         this.entity = arg1_m952929084bf66033;
         this.currentSectionKey = arg2_m952929084bf66033;
         this.currentSection = arg3_m952929084bf66033;
      }
   }
}
