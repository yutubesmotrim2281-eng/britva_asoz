package net.minecraft.world.level.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.util.CsvOutput;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class PersistentEntitySectionManager<T extends EntityAccess> implements AutoCloseable {
   static final Logger LOGGER = LogUtils.getLogger();
   final Set<UUID> knownUuids = Sets.newHashSet();
   final LevelCallback<T> callbacks;
   private final EntityPersistentStorage<T> permanentStorage;
   private final EntityLookup<T> visibleEntityStorage;
   final EntitySectionStorage<T> sectionStorage;
   private final LevelEntityGetter<T> entityGetter;
   private final Long2ObjectMap<Visibility> chunkVisibility = new Long2ObjectOpenHashMap<>();
   private final Long2ObjectMap<PersistentEntitySectionManager.ChunkLoadStatus> chunkLoadStatuses = new Long2ObjectOpenHashMap<>();
   private final LongSet chunksToUnload = new LongOpenHashSet();
   private final Queue<ChunkEntities<T>> loadingInbox = Queues.newConcurrentLinkedQueue();

   void startTicking(T arg0_mf03f43610fa2f614) {
      this.callbacks.onTickingStart(arg0_mf03f43610fa2f614);
   }

   private boolean addEntityUuid(T arg0_m8be0cabba2186cc1) {
      if (!this.knownUuids.add(arg0_m8be0cabba2186cc1.getUUID())) {
         LOGGER.warn("UUID of added entity already exists: {}", arg0_m8be0cabba2186cc1);
         return false;
      } else {
         return true;
      }
   }

   public void dumpSections(Writer arg0_mdee6654950f3a68c) throws IOException {
      CsvOutput local2_1_mdee6654950f3a68c = CsvOutput.builder()
         .addColumn("x")
         .addColumn("y")
         .addColumn("z")
         .addColumn("visibility")
         .addColumn("load_status")
         .addColumn("entity_count")
         .build(arg0_mdee6654950f3a68c);
      this.sectionStorage
         .getAllChunksWithExistingSections()
         .forEach(
            arg1_m53f0251b1f129823 -> {
               PersistentEntitySectionManager.ChunkLoadStatus local4_1_m53f0251b1f129823 = this.chunkLoadStatuses.get(arg1_m53f0251b1f129823);
               this.sectionStorage
                  .getExistingSectionPositionsInChunk(arg1_m53f0251b1f129823)
                  .forEach(
                     arg2_mdba8f5757f2bcce2 -> {
                        EntitySection<T> local5_1_mdba8f5757f2bcce2 = this.sectionStorage.getSection(arg2_mdba8f5757f2bcce2);
                        if (local5_1_mdba8f5757f2bcce2 != null) {
                           try {
                              local2_1_mdee6654950f3a68c.writeRow(
                                 SectionPos.x(arg2_mdba8f5757f2bcce2),
                                 SectionPos.y(arg2_mdba8f5757f2bcce2),
                                 SectionPos.z(arg2_mdba8f5757f2bcce2),
                                 local5_1_mdba8f5757f2bcce2.getStatus(),
                                 local4_1_m53f0251b1f129823,
                                 local5_1_mdba8f5757f2bcce2.size()
                              );
                           } catch (IOException local6_5_mdba8f5757f2bcce2) {
                              throw new UncheckedIOException(local6_5_mdba8f5757f2bcce2);
                           }
                        }
                     }
                  );
            }
         );
   }

   private void unloadEntity(EntityAccess arg0_mc8322553c1a927a7) {
      arg0_mc8322553c1a927a7.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK);
      arg0_mc8322553c1a927a7.setLevelCallback(EntityInLevelCallback.NULL);
   }

   public void addLegacyChunkEntities(Stream<T> arg0_mdb030bd0eeac472e) {
      arg0_mdb030bd0eeac472e.forEach(arg0_m90795c32cb913e17 -> this.addEntity((T)arg0_m90795c32cb913e17, true));
   }

   public boolean addNewEntity(T arg0_m6699c98057d497dc) {
      return this.addEntity(arg0_m6699c98057d497dc, false);
   }

   @net.minecraft.util.VisibleForDebug
   public int count() {
      return this.visibleEntityStorage.count();
   }

   public void updateChunkStatus(ChunkPos arg0_m77fc92f68020a6e0, Visibility arg1_m77fc92f68020a6e0) {
      long local3_1_m77fc92f68020a6e0 = arg0_m77fc92f68020a6e0.toLong();
      if (arg1_m77fc92f68020a6e0 == Visibility.HIDDEN) {
         this.chunkVisibility.remove(local3_1_m77fc92f68020a6e0);
         this.chunksToUnload.add(local3_1_m77fc92f68020a6e0);
      } else {
         this.chunkVisibility.put(local3_1_m77fc92f68020a6e0, arg1_m77fc92f68020a6e0);
         this.chunksToUnload.remove(local3_1_m77fc92f68020a6e0);
         this.ensureChunkQueuedForLoad(local3_1_m77fc92f68020a6e0);
      }

      this.sectionStorage.getExistingSectionsInChunk(local3_1_m77fc92f68020a6e0).forEach(arg1_m4f31acd8a0d08684 -> {
         Visibility local3_1_m4f31acd8a0d08684 = arg1_m4f31acd8a0d08684.updateChunkStatus(arg1_m77fc92f68020a6e0);
         boolean local4_2_m4f31acd8a0d08684 = local3_1_m4f31acd8a0d08684.isAccessible();
         boolean local5_3_m4f31acd8a0d08684 = arg1_m77fc92f68020a6e0.isAccessible();
         boolean local6_4_m4f31acd8a0d08684 = local3_1_m4f31acd8a0d08684.isTicking();
         boolean local7_5_m4f31acd8a0d08684 = arg1_m77fc92f68020a6e0.isTicking();
         if (local6_4_m4f31acd8a0d08684 && !local7_5_m4f31acd8a0d08684) {
            arg1_m4f31acd8a0d08684.getEntities().filter(arg0_md4fbad9fc82d242d -> !arg0_md4fbad9fc82d242d.isAlwaysTicking()).forEach(this::stopTicking);
         }

         if (local4_2_m4f31acd8a0d08684 && !local5_3_m4f31acd8a0d08684) {
            arg1_m4f31acd8a0d08684.getEntities().filter(arg0_mfcdd8677a509be46 -> !arg0_mfcdd8677a509be46.isAlwaysTicking()).forEach(this::stopTracking);
         } else if (!local4_2_m4f31acd8a0d08684 && local5_3_m4f31acd8a0d08684) {
            arg1_m4f31acd8a0d08684.getEntities().filter(arg0_m8528f829a563faae -> !arg0_m8528f829a563faae.isAlwaysTicking()).forEach(this::startTracking);
         }

         if (!local6_4_m4f31acd8a0d08684 && local7_5_m4f31acd8a0d08684) {
            arg1_m4f31acd8a0d08684.getEntities().filter(arg0_m011941dafbbf61cc -> !arg0_m011941dafbbf61cc.isAlwaysTicking()).forEach(this::startTicking);
         }
      });
   }

   public boolean canPositionTick(ChunkPos arg0_mcac3388c0f25b284) {
      return this.chunkVisibility.get(arg0_mcac3388c0f25b284.toLong()).isTicking();
   }

   @net.minecraft.util.VisibleForDebug
   public String gatherStats() {
      return this.knownUuids.size()
         + ","
         + this.visibleEntityStorage.count()
         + ","
         + this.sectionStorage.count()
         + ","
         + this.chunkLoadStatuses.size()
         + ","
         + this.chunkVisibility.size()
         + ","
         + this.loadingInbox.size()
         + ","
         + this.chunksToUnload.size();
   }

   private void requestChunkLoad(long arg0_m02a7352bfd1867c1) {
      this.chunkLoadStatuses.put(arg0_m02a7352bfd1867c1, PersistentEntitySectionManager.ChunkLoadStatus.PENDING);
      ChunkPos local3_1_m02a7352bfd1867c1 = new ChunkPos(arg0_m02a7352bfd1867c1);
      this.permanentStorage.loadEntities(local3_1_m02a7352bfd1867c1).thenAccept(this.loadingInbox::add).exceptionally(arg1_m2fea6eb49fb62f9c -> {
         LOGGER.error("Failed to read chunk {}", local3_1_m02a7352bfd1867c1, arg1_m2fea6eb49fb62f9c);
         return null;
      });
   }

   public void addWorldGenChunkEntities(Stream<T> arg0_mae1d64b47691a528) {
      arg0_mae1d64b47691a528.forEach(arg0_ma009e946797ae3cc -> this.addEntity((T)arg0_ma009e946797ae3cc, false));
   }

   public boolean canPositionTick(BlockPos arg0_m34555e9398496643) {
      return this.chunkVisibility.get(ChunkPos.asLong(arg0_m34555e9398496643)).isTicking();
   }

   void removeSectionIfEmpty(long arg0_m1c0701d98e6bb498, EntitySection<T> arg1_m1c0701d98e6bb498) {
      if (arg1_m1c0701d98e6bb498.isEmpty()) {
         this.sectionStorage.remove(arg0_m1c0701d98e6bb498);
      }
   }

   void stopTicking(T arg0_m962f9da6576a4c05) {
      this.callbacks.onTickingEnd(arg0_m962f9da6576a4c05);
   }

   static <T extends EntityAccess> Visibility getEffectiveStatus(T arg0_m0fa0b58fa70f2414, Visibility arg1_m0fa0b58fa70f2414) {
      return arg0_m0fa0b58fa70f2414.isAlwaysTicking() ? Visibility.TICKING : arg1_m0fa0b58fa70f2414;
   }

   private LongSet getAllChunksToSave() {
      LongSet local1_1_m1c972c48cc8e4767 = this.sectionStorage.getAllChunksWithExistingSections();

      for (Entry<PersistentEntitySectionManager.ChunkLoadStatus> local3_3_m1c972c48cc8e4767 : Long2ObjectMaps.fastIterable(this.chunkLoadStatuses)) {
         if (local3_3_m1c972c48cc8e4767.getValue() == PersistentEntitySectionManager.ChunkLoadStatus.LOADED) {
            local1_1_m1c972c48cc8e4767.add(local3_3_m1c972c48cc8e4767.getLongKey());
         }
      }

      return local1_1_m1c972c48cc8e4767;
   }

   private void ensureChunkQueuedForLoad(long arg0_m44e18b26d4117149) {
      PersistentEntitySectionManager.ChunkLoadStatus local3_1_m44e18b26d4117149 = this.chunkLoadStatuses.get(arg0_m44e18b26d4117149);
      if (local3_1_m44e18b26d4117149 == PersistentEntitySectionManager.ChunkLoadStatus.FRESH) {
         this.requestChunkLoad(arg0_m44e18b26d4117149);
      }
   }

   void startTracking(T arg0_mb1f985832da2dcdc) {
      this.visibleEntityStorage.add(arg0_mb1f985832da2dcdc);
      this.callbacks.onTrackingStart(arg0_mb1f985832da2dcdc);
   }

   private boolean addEntity(T arg0_md5127dcf9f0484e1, boolean arg1_md5127dcf9f0484e1) {
      if (!this.addEntityUuid(arg0_md5127dcf9f0484e1)) {
         return false;
      }

      long local3_2_md5127dcf9f0484e1 = SectionPos.asLong(arg0_md5127dcf9f0484e1.blockPosition());
      EntitySection<T> local5_3_md5127dcf9f0484e1 = this.sectionStorage.getOrCreateSection(local3_2_md5127dcf9f0484e1);
      local5_3_md5127dcf9f0484e1.add(arg0_md5127dcf9f0484e1);
      arg0_md5127dcf9f0484e1.setLevelCallback(
         new PersistentEntitySectionManager.Callback(arg0_md5127dcf9f0484e1, local3_2_md5127dcf9f0484e1, local5_3_md5127dcf9f0484e1)
      );
      if (!arg1_md5127dcf9f0484e1) {
         this.callbacks.onCreated(arg0_md5127dcf9f0484e1);
      }

      Visibility local6_5_md5127dcf9f0484e1 = getEffectiveStatus(arg0_md5127dcf9f0484e1, local5_3_md5127dcf9f0484e1.getStatus());
      if (local6_5_md5127dcf9f0484e1.isAccessible()) {
         this.startTracking(arg0_md5127dcf9f0484e1);
      }

      if (local6_5_md5127dcf9f0484e1.isTicking()) {
         this.startTicking(arg0_md5127dcf9f0484e1);
      }

      return true;
   }

   public PersistentEntitySectionManager(
      Class<T> arg0_m3afd317c6105f428, LevelCallback<T> arg1_m3afd317c6105f428, EntityPersistentStorage<T> arg2_m3afd317c6105f428
   ) {
      this.visibleEntityStorage = new EntityLookup<>();
      this.sectionStorage = new EntitySectionStorage<>(arg0_m3afd317c6105f428, this.chunkVisibility);
      this.chunkVisibility.defaultReturnValue(Visibility.HIDDEN);
      this.chunkLoadStatuses.defaultReturnValue(PersistentEntitySectionManager.ChunkLoadStatus.FRESH);
      this.callbacks = arg1_m3afd317c6105f428;
      this.permanentStorage = arg2_m3afd317c6105f428;
      this.entityGetter = new LevelEntityGetterAdapter<>(this.visibleEntityStorage, this.sectionStorage);
   }

   public boolean isLoaded(UUID arg0_mec7b57acbf580951) {
      return this.knownUuids.contains(arg0_mec7b57acbf580951);
   }

   public void tick() {
      this.processPendingLoads();
      this.processUnloads();
   }

   public void autoSave() {
      this.getAllChunksToSave().forEach(arg0_m78c3395a2275df13 -> {
         boolean local3_3_m78c3395a2275df13 = this.chunkVisibility.get(arg0_m78c3395a2275df13) == Visibility.HIDDEN;
         if (local3_3_m78c3395a2275df13) {
            this.processChunkUnload(arg0_m78c3395a2275df13);
         } else {
            this.storeChunkSections(arg0_m78c3395a2275df13, arg0_m0436735b6aa13d35 -> {});
         }
      });
   }

   public void updateChunkStatus(ChunkPos arg0_ma9927a6235a621de, FullChunkStatus arg1_ma9927a6235a621de) {
      Visibility local3_1_ma9927a6235a621de = Visibility.fromFullChunkStatus(arg1_ma9927a6235a621de);
      this.updateChunkStatus(arg0_ma9927a6235a621de, local3_1_ma9927a6235a621de);
   }

   public LevelEntityGetter<T> getEntityGetter() {
      return this.entityGetter;
   }

   public void saveAll() {
      LongSet local1_1_me169b1b755ceaea9 = this.getAllChunksToSave();

      while (!local1_1_me169b1b755ceaea9.isEmpty()) {
         this.permanentStorage.flush(false);
         this.processPendingLoads();
         local1_1_me169b1b755ceaea9.removeIf(
            arg0_m588bdb81208ac17e -> {
               boolean local3_3_m588bdb81208ac17e = this.chunkVisibility.get(arg0_m588bdb81208ac17e) == Visibility.HIDDEN;
               return local3_3_m588bdb81208ac17e
                  ? this.processChunkUnload(arg0_m588bdb81208ac17e)
                  : this.storeChunkSections(arg0_m588bdb81208ac17e, arg0_m030666dd27ee1577 -> {});
            }
         );
      }

      this.permanentStorage.flush(true);
   }

   private void processUnloads() {
      this.chunksToUnload
         .removeIf(
            arg0_m850aad3514124a7a -> this.chunkVisibility.get(arg0_m850aad3514124a7a) != Visibility.HIDDEN
               ? true
               : this.processChunkUnload(arg0_m850aad3514124a7a)
         );
   }

   @Override
   public void close() throws IOException {
      this.saveAll();
      this.permanentStorage.close();
   }

   public boolean areEntitiesLoaded(long arg0_m006dd1f541523b43) {
      return this.chunkLoadStatuses.get(arg0_m006dd1f541523b43) == PersistentEntitySectionManager.ChunkLoadStatus.LOADED;
   }

   private boolean processChunkUnload(long arg0_m9f3e3494fe402530) {
      boolean local3_1_m9f3e3494fe402530 = this.storeChunkSections(
         arg0_m9f3e3494fe402530, arg0_m0b4bd702ed247db3 -> arg0_m0b4bd702ed247db3.getPassengersAndSelf().forEach(this::unloadEntity)
      );
      if (!local3_1_m9f3e3494fe402530) {
         return false;
      }

      this.chunkLoadStatuses.remove(arg0_m9f3e3494fe402530);
      return true;
   }

   void stopTracking(T arg0_ma39ec2df072affc5) {
      this.callbacks.onTrackingEnd(arg0_ma39ec2df072affc5);
      this.visibleEntityStorage.remove(arg0_ma39ec2df072affc5);
   }

   private void processPendingLoads() {
      ChunkEntities<T> local1_1_m6f2b4aafe05650f3;
      while ((local1_1_m6f2b4aafe05650f3 = this.loadingInbox.poll()) != null) {
         local1_1_m6f2b4aafe05650f3.getEntities().forEach(arg0_m87dd792d45a2beb4 -> this.addEntity((T)arg0_m87dd792d45a2beb4, true));
         this.chunkLoadStatuses.put(local1_1_m6f2b4aafe05650f3.getPos().toLong(), PersistentEntitySectionManager.ChunkLoadStatus.LOADED);
      }
   }

   private boolean storeChunkSections(long arg0_m6192d91f602f68cb, Consumer<T> arg1_m6192d91f602f68cb) {
      PersistentEntitySectionManager.ChunkLoadStatus local4_1_m6192d91f602f68cb = this.chunkLoadStatuses.get(arg0_m6192d91f602f68cb);
      if (local4_1_m6192d91f602f68cb == PersistentEntitySectionManager.ChunkLoadStatus.PENDING) {
         return false;
      }

      List<T> local5_3_m6192d91f602f68cb = this.sectionStorage
         .getExistingSectionsInChunk(arg0_m6192d91f602f68cb)
         .flatMap(arg0_mbef207fbdcb9c5eb -> arg0_mbef207fbdcb9c5eb.getEntities().filter(EntityAccess::shouldBeSaved))
         .collect(Collectors.toList());
      if (local5_3_m6192d91f602f68cb.isEmpty()) {
         if (local4_1_m6192d91f602f68cb == PersistentEntitySectionManager.ChunkLoadStatus.LOADED) {
            this.permanentStorage.storeEntities(new ChunkEntities<>(new ChunkPos(arg0_m6192d91f602f68cb), ImmutableList.of()));
         }

         return true;
      } else if (local4_1_m6192d91f602f68cb == PersistentEntitySectionManager.ChunkLoadStatus.FRESH) {
         this.requestChunkLoad(arg0_m6192d91f602f68cb);
         return false;
      } else {
         this.permanentStorage.storeEntities(new ChunkEntities<>(new ChunkPos(arg0_m6192d91f602f68cb), local5_3_m6192d91f602f68cb));
         local5_3_m6192d91f602f68cb.forEach(arg1_m6192d91f602f68cb);
         return true;
      }
   }

   class Callback implements EntityInLevelCallback {
      private final T entity;
      private long currentSectionKey;
      private EntitySection<T> currentSection;

      private void updateStatus(Visibility arg0_md5c02442e56b2f1f, Visibility arg1_md5c02442e56b2f1f) {
         Visibility local3_1_md5c02442e56b2f1f = PersistentEntitySectionManager.getEffectiveStatus(this.entity, arg0_md5c02442e56b2f1f);
         Visibility local4_2_md5c02442e56b2f1f = PersistentEntitySectionManager.getEffectiveStatus(this.entity, arg1_md5c02442e56b2f1f);
         if (local3_1_md5c02442e56b2f1f == local4_2_md5c02442e56b2f1f) {
            if (local4_2_md5c02442e56b2f1f.isAccessible()) {
               PersistentEntitySectionManager.this.callbacks.onSectionChange(this.entity);
            }
         } else {
            boolean local5_4_md5c02442e56b2f1f = local3_1_md5c02442e56b2f1f.isAccessible();
            boolean local6_5_md5c02442e56b2f1f = local4_2_md5c02442e56b2f1f.isAccessible();
            if (local5_4_md5c02442e56b2f1f && !local6_5_md5c02442e56b2f1f) {
               PersistentEntitySectionManager.this.stopTracking(this.entity);
            } else if (!local5_4_md5c02442e56b2f1f && local6_5_md5c02442e56b2f1f) {
               PersistentEntitySectionManager.this.startTracking(this.entity);
            }

            boolean local7_8_md5c02442e56b2f1f = local3_1_md5c02442e56b2f1f.isTicking();
            boolean local8_9_md5c02442e56b2f1f = local4_2_md5c02442e56b2f1f.isTicking();
            if (local7_8_md5c02442e56b2f1f && !local8_9_md5c02442e56b2f1f) {
               PersistentEntitySectionManager.this.stopTicking(this.entity);
            } else if (!local7_8_md5c02442e56b2f1f && local8_9_md5c02442e56b2f1f) {
               PersistentEntitySectionManager.this.startTicking(this.entity);
            }

            if (local6_5_md5c02442e56b2f1f) {
               PersistentEntitySectionManager.this.callbacks.onSectionChange(this.entity);
            }
         }
      }

      @Override
      public void onRemove(Entity.RemovalReason arg0_mcda1bcad4a12f66f) {
         if (!this.currentSection.remove(this.entity)) {
            PersistentEntitySectionManager.LOGGER
               .warn("Entity {} wasn't found in section {} (destroying due to {})", this.entity, SectionPos.of(this.currentSectionKey), arg0_mcda1bcad4a12f66f);
         }

         Visibility local2_2_mcda1bcad4a12f66f = PersistentEntitySectionManager.getEffectiveStatus(this.entity, this.currentSection.getStatus());
         if (local2_2_mcda1bcad4a12f66f.isTicking()) {
            PersistentEntitySectionManager.this.stopTicking(this.entity);
         }

         if (local2_2_mcda1bcad4a12f66f.isAccessible()) {
            PersistentEntitySectionManager.this.stopTracking(this.entity);
         }

         if (arg0_mcda1bcad4a12f66f.shouldDestroy()) {
            PersistentEntitySectionManager.this.callbacks.onDestroyed(this.entity);
         }

         PersistentEntitySectionManager.this.knownUuids.remove(this.entity.getUUID());
         this.entity.setLevelCallback(NULL);
         PersistentEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
      }

      Callback(T arg1_m66f0e9c715aeecd9, long arg2_m66f0e9c715aeecd9, EntitySection<T> arg3_m66f0e9c715aeecd9) {
         this.entity = arg1_m66f0e9c715aeecd9;
         this.currentSectionKey = arg2_m66f0e9c715aeecd9;
         this.currentSection = arg3_m66f0e9c715aeecd9;
      }

      @Override
      public void onMove() {
         BlockPos local1_1_m01031d33ecc9bb10 = this.entity.blockPosition();
         long local2_2_m01031d33ecc9bb10 = SectionPos.asLong(local1_1_m01031d33ecc9bb10);
         if (local2_2_m01031d33ecc9bb10 != this.currentSectionKey) {
            Visibility local4_3_m01031d33ecc9bb10 = this.currentSection.getStatus();
            if (!this.currentSection.remove(this.entity)) {
               PersistentEntitySectionManager.LOGGER
                  .warn("Entity {} wasn't found in section {} (moving to {})", this.entity, SectionPos.of(this.currentSectionKey), local2_2_m01031d33ecc9bb10);
            }

            PersistentEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
            EntitySection<T> local5_5_m01031d33ecc9bb10 = PersistentEntitySectionManager.this.sectionStorage.getOrCreateSection(local2_2_m01031d33ecc9bb10);
            local5_5_m01031d33ecc9bb10.add(this.entity);
            this.currentSection = local5_5_m01031d33ecc9bb10;
            this.currentSectionKey = local2_2_m01031d33ecc9bb10;
            this.updateStatus(local4_3_m01031d33ecc9bb10, local5_5_m01031d33ecc9bb10.getStatus());
         }
      }
   }

   enum ChunkLoadStatus {
      FRESH,
      PENDING,
      LOADED;
   }
}
