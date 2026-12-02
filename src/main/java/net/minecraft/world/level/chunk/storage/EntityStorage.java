package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.ChunkEntities;
import net.minecraft.world.level.entity.EntityPersistentStorage;
import org.slf4j.Logger;

public class EntityStorage implements EntityPersistentStorage<Entity> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String ENTITIES_TAG = "Entities";
   private static final String POSITION_TAG = "Position";
   private final ServerLevel level;
   private final SimpleRegionStorage simpleRegionStorage;
   private final LongSet emptyChunks = new LongOpenHashSet();
   private final ConsecutiveExecutor entityDeserializerQueue;

   private static ChunkPos readChunkPos(CompoundTag arg0_mf4d9f93de96a610a) {
      int[] local1_1_mf4d9f93de96a610a = arg0_mf4d9f93de96a610a.getIntArray("Position");
      return new ChunkPos(local1_1_mf4d9f93de96a610a[0], local1_1_mf4d9f93de96a610a[1]);
   }

   public EntityStorage(SimpleRegionStorage arg0_md36d0be4cfb55480, ServerLevel arg1_md36d0be4cfb55480, Executor arg2_md36d0be4cfb55480) {
      this.simpleRegionStorage = arg0_md36d0be4cfb55480;
      this.level = arg1_md36d0be4cfb55480;
      this.entityDeserializerQueue = new ConsecutiveExecutor(arg2_md36d0be4cfb55480, "entity-deserializer");
   }

   @Override
   public void flush(boolean arg0_m197bd9a2e8fa7d0b) {
      this.simpleRegionStorage.synchronize(arg0_m197bd9a2e8fa7d0b).join();
      this.entityDeserializerQueue.runAll();
   }

   @Override
   public void storeEntities(ChunkEntities<Entity> arg0_m6556d9cb93508d2f) {
      ChunkPos local2_1_m6556d9cb93508d2f = arg0_m6556d9cb93508d2f.getPos();
      if (arg0_m6556d9cb93508d2f.isEmpty()) {
         if (this.emptyChunks.add(local2_1_m6556d9cb93508d2f.toLong())) {
            this.reportSaveFailureIfPresent(this.simpleRegionStorage.write(local2_1_m6556d9cb93508d2f, null), local2_1_m6556d9cb93508d2f);
         }
      } else {
         ListTag local3_3_m6556d9cb93508d2f = new ListTag();
         arg0_m6556d9cb93508d2f.getEntities().forEach(arg1_m88a948b0762f4a19 -> {
            CompoundTag local2_1_m88a948b0762f4a19 = new CompoundTag();
            if (arg1_m88a948b0762f4a19.save(local2_1_m88a948b0762f4a19)) {
               local3_3_m6556d9cb93508d2f.add(local2_1_m88a948b0762f4a19);
            }
         });
         CompoundTag local4_4_m6556d9cb93508d2f = NbtUtils.addCurrentDataVersion(new CompoundTag());
         local4_4_m6556d9cb93508d2f.put("Entities", local3_3_m6556d9cb93508d2f);
         writeChunkPos(local4_4_m6556d9cb93508d2f, local2_1_m6556d9cb93508d2f);
         this.reportSaveFailureIfPresent(this.simpleRegionStorage.write(local2_1_m6556d9cb93508d2f, local4_4_m6556d9cb93508d2f), local2_1_m6556d9cb93508d2f);
         this.emptyChunks.remove(local2_1_m6556d9cb93508d2f.toLong());
      }
   }

   @Override
   public CompletableFuture<ChunkEntities<Entity>> loadEntities(ChunkPos arg0_m08c2ca9f9961a861) {
      if (this.emptyChunks.contains(arg0_m08c2ca9f9961a861.toLong())) {
         return CompletableFuture.completedFuture(emptyChunk(arg0_m08c2ca9f9961a861));
      }

      CompletableFuture<Optional<CompoundTag>> local2_2_m08c2ca9f9961a861 = this.simpleRegionStorage.read(arg0_m08c2ca9f9961a861);
      this.reportLoadFailureIfPresent(local2_2_m08c2ca9f9961a861, arg0_m08c2ca9f9961a861);
      return local2_2_m08c2ca9f9961a861.thenApplyAsync(
         arg1_m4e4f5598f6c2ab22 -> {
            if (arg1_m4e4f5598f6c2ab22.isEmpty()) {
               this.emptyChunks.add(arg0_m08c2ca9f9961a861.toLong());
               return emptyChunk(arg0_m08c2ca9f9961a861);
            }

            try {
               ChunkPos local3_2_m4e4f5598f6c2ab22 = readChunkPos(arg1_m4e4f5598f6c2ab22.get());
               if (!Objects.equals(arg0_m08c2ca9f9961a861, local3_2_m4e4f5598f6c2ab22)) {
                  LOGGER.error(
                     "Chunk file at {} is in the wrong location. (Expected {}, got {})",
                     arg0_m08c2ca9f9961a861,
                     arg0_m08c2ca9f9961a861,
                     local3_2_m4e4f5598f6c2ab22
                  );
                  this.level.getServer().reportMisplacedChunk(local3_2_m4e4f5598f6c2ab22, arg0_m08c2ca9f9961a861, this.simpleRegionStorage.storageInfo());
               }
            } catch (Exception local3_5_m4e4f5598f6c2ab22) {
               LOGGER.warn("Failed to parse chunk {} position info", arg0_m08c2ca9f9961a861, local3_5_m4e4f5598f6c2ab22);
               this.level.getServer().reportChunkLoadFailure(local3_5_m4e4f5598f6c2ab22, this.simpleRegionStorage.storageInfo(), arg0_m08c2ca9f9961a861);
            }

            CompoundTag local3_7_m4e4f5598f6c2ab22 = this.simpleRegionStorage.upgradeChunkTag(arg1_m4e4f5598f6c2ab22.get(), -1);
            ListTag local4_8_m4e4f5598f6c2ab22 = local3_7_m4e4f5598f6c2ab22.getList("Entities", 10);
            List<Entity> local5_9_m4e4f5598f6c2ab22 = EntityType.loadEntitiesRecursive(local4_8_m4e4f5598f6c2ab22, this.level, EntitySpawnReason.LOAD)
               .collect(ImmutableList.toImmutableList());
            return new ChunkEntities<>(arg0_m08c2ca9f9961a861, local5_9_m4e4f5598f6c2ab22);
         },
         this.entityDeserializerQueue::schedule
      );
   }

   private void reportLoadFailureIfPresent(CompletableFuture<?> arg0_m2fa2435eef35106e, ChunkPos arg1_m2fa2435eef35106e) {
      arg0_m2fa2435eef35106e.exceptionally(arg1_m26f429294704391f -> {
         LOGGER.error("Failed to load entity chunk {}", arg1_m2fa2435eef35106e, arg1_m26f429294704391f);
         this.level.getServer().reportChunkLoadFailure(arg1_m26f429294704391f, this.simpleRegionStorage.storageInfo(), arg1_m2fa2435eef35106e);
         return null;
      });
   }

   @Override
   public void close() throws IOException {
      this.simpleRegionStorage.close();
   }

   private void reportSaveFailureIfPresent(CompletableFuture<?> arg0_m4b97bbe4ace67960, ChunkPos arg1_m4b97bbe4ace67960) {
      arg0_m4b97bbe4ace67960.exceptionally(arg1_m0843b5472effd376 -> {
         LOGGER.error("Failed to store entity chunk {}", arg1_m4b97bbe4ace67960, arg1_m0843b5472effd376);
         this.level.getServer().reportChunkSaveFailure(arg1_m0843b5472effd376, this.simpleRegionStorage.storageInfo(), arg1_m4b97bbe4ace67960);
         return null;
      });
   }

   private static ChunkEntities<Entity> emptyChunk(ChunkPos arg0_mdc4c89b2f6220cf0) {
      return new ChunkEntities<>(arg0_mdc4c89b2f6220cf0, ImmutableList.of());
   }

   private static void writeChunkPos(CompoundTag arg0_m85d3c3ef80ca965d, ChunkPos arg1_m85d3c3ef80ca965d) {
      arg0_m85d3c3ef80ca965d.put("Position", new IntArrayTag(new int[]{arg1_m85d3c3ef80ca965d.x, arg1_m85d3c3ef80ca965d.z}));
   }
}
