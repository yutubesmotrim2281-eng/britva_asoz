package net.minecraft.client.multiplayer;

import baritone.utils.accessor.IChunkArray;
import baritone.utils.accessor.IClientChunkProvider;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.BotDebugLog;

@OnlyIn(Dist.CLIENT)
public class ClientChunkCache extends ChunkSource implements IClientChunkProvider {
   static final Logger LOGGER = LogUtils.getLogger();
   private final LevelChunk emptyChunk;
   private final LevelLightEngine lightEngine;
   volatile ClientChunkCache.Storage storage;
   final ClientLevel level;
   private boolean centerKnown;

   @Override
   public void tick(BooleanSupplier arg0_m141b07ecb010cb3f, boolean arg1_m141b07ecb010cb3f) {
   }

   @Override
   public LevelLightEngine getLightEngine() {
      return this.lightEngine;
   }

   public int britvaViewCenterX() {
      return this.storage.viewCenterX;
   }

   @Override
   public int getLoadedChunksCount() {
      return this.storage.chunkCount;
   }

   @Override
   public ClientChunkCache createThreadSafeCopy() {
      IChunkArray local1_1_m9b14291af5177645 = this.extractReferenceArray();
      ClientChunkCache local2_2_m9b14291af5177645 = new ClientChunkCache(this.level, local1_1_m9b14291af5177645.viewDistance() - 3);
      IChunkArray local3_3_m9b14291af5177645 = local2_2_m9b14291af5177645.extractReferenceArray();
      local3_3_m9b14291af5177645.copyFrom(local1_1_m9b14291af5177645);
      if (local3_3_m9b14291af5177645.viewDistance() != local1_1_m9b14291af5177645.viewDistance()) {
         throw new IllegalStateException(local3_3_m9b14291af5177645.viewDistance() + " " + local1_1_m9b14291af5177645.viewDistance());
      } else {
         return local2_2_m9b14291af5177645;
      }
   }

   @Nullable
   public LevelChunk getChunk(int arg0_mf68e978f13066525, int arg1_mf68e978f13066525, ChunkStatus arg2_mf68e978f13066525, boolean arg3_mf68e978f13066525) {
      if (this.storage.inRange(arg0_mf68e978f13066525, arg1_mf68e978f13066525)) {
         LevelChunk local5_1_mf68e978f13066525 = this.storage.getChunk(this.storage.getIndex(arg0_mf68e978f13066525, arg1_mf68e978f13066525));
         if (isValidChunk(local5_1_mf68e978f13066525, arg0_mf68e978f13066525, arg1_mf68e978f13066525)) {
            return local5_1_mf68e978f13066525;
         }
      }

      return arg3_mf68e978f13066525 ? this.emptyChunk : null;
   }

   public LongOpenHashSet getLoadedEmptySections() {
      return this.storage.loadedEmptySections;
   }

   private static boolean isValidChunk(@Nullable LevelChunk arg0_m5c6bf1077175dc10, int arg1_m5c6bf1077175dc10, int arg2_m5c6bf1077175dc10) {
      if (arg0_m5c6bf1077175dc10 == null) {
         return false;
      }

      ChunkPos local3_2_m5c6bf1077175dc10 = arg0_m5c6bf1077175dc10.getPos();
      return local3_2_m5c6bf1077175dc10.x == arg1_m5c6bf1077175dc10 && local3_2_m5c6bf1077175dc10.z == arg2_m5c6bf1077175dc10;
   }

   @Override
   public String gatherStats() {
      return this.storage.chunks.length() + ", " + this.getLoadedChunksCount();
   }

   private static int calculateStorageRange(int arg0_m3caec1a316d96c91) {
      return Math.max(2, arg0_m3caec1a316d96c91) + 3;
   }

   public void drop(ChunkPos arg0_m02a8edf998d6fe8d) {
      if (this.storage.inRange(arg0_m02a8edf998d6fe8d.x, arg0_m02a8edf998d6fe8d.z)) {
         int local2_1_m02a8edf998d6fe8d = this.storage.getIndex(arg0_m02a8edf998d6fe8d.x, arg0_m02a8edf998d6fe8d.z);
         LevelChunk local3_2_m02a8edf998d6fe8d = this.storage.getChunk(local2_1_m02a8edf998d6fe8d);
         if (isValidChunk(local3_2_m02a8edf998d6fe8d, arg0_m02a8edf998d6fe8d.x, arg0_m02a8edf998d6fe8d.z)) {
            this.storage.drop(local2_1_m02a8edf998d6fe8d, local3_2_m02a8edf998d6fe8d);
         }
      }
   }

   public int britvaViewCenterZ() {
      return this.storage.viewCenterZ;
   }

   @Override
   public IChunkArray extractReferenceArray() {
      return this.storage;
   }

   public void updateViewRadius(int arg0_m34bd24699d238e63) {
      int local2_1_m34bd24699d238e63 = this.storage.chunkRadius;
      int local3_2_m34bd24699d238e63 = calculateStorageRange(arg0_m34bd24699d238e63);
      if (local2_1_m34bd24699d238e63 != local3_2_m34bd24699d238e63) {
         ClientChunkCache.Storage local4_3_m34bd24699d238e63 = new ClientChunkCache.Storage(local3_2_m34bd24699d238e63);
         local4_3_m34bd24699d238e63.viewCenterX = this.storage.viewCenterX;
         local4_3_m34bd24699d238e63.viewCenterZ = this.storage.viewCenterZ;

         for (int local5_4_m34bd24699d238e63 = 0; local5_4_m34bd24699d238e63 < this.storage.chunks.length(); local5_4_m34bd24699d238e63++) {
            LevelChunk local6_5_m34bd24699d238e63 = this.storage.chunks.get(local5_4_m34bd24699d238e63);
            if (local6_5_m34bd24699d238e63 != null) {
               ChunkPos local7_6_m34bd24699d238e63 = local6_5_m34bd24699d238e63.getPos();
               if (local4_3_m34bd24699d238e63.inRange(local7_6_m34bd24699d238e63.x, local7_6_m34bd24699d238e63.z)) {
                  local4_3_m34bd24699d238e63.replace(
                     local4_3_m34bd24699d238e63.getIndex(local7_6_m34bd24699d238e63.x, local7_6_m34bd24699d238e63.z), local6_5_m34bd24699d238e63
                  );
               }
            }
         }

         this.storage = local4_3_m34bd24699d238e63;
      }
   }

   public int britvaChunkRadius() {
      return this.storage.chunkRadius;
   }

   @Override
   public BlockGetter getLevel() {
      return this.level;
   }

   @Override
   public void onLightUpdate(LightLayer arg0_m37aa6fb421fd7d34, SectionPos arg1_m37aa6fb421fd7d34) {
      Minecraft.getInstance().levelRenderer.setSectionDirty(arg1_m37aa6fb421fd7d34.x(), arg1_m37aa6fb421fd7d34.y(), arg1_m37aa6fb421fd7d34.z());
   }

   public ClientChunkCache(ClientLevel arg0_m83ac5aee7d89d29b, int arg1_m83ac5aee7d89d29b) {
      this.level = arg0_m83ac5aee7d89d29b;
      this.emptyChunk = new EmptyLevelChunk(
         arg0_m83ac5aee7d89d29b, new ChunkPos(0, 0), arg0_m83ac5aee7d89d29b.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS)
      );
      this.lightEngine = new LevelLightEngine(this, true, arg0_m83ac5aee7d89d29b.dimensionType().hasSkyLight());
      this.storage = new ClientChunkCache.Storage(calculateStorageRange(arg1_m83ac5aee7d89d29b));
   }

   public void replaceBiomes(int arg0_mdd451cd23118768f, int arg1_mdd451cd23118768f, FriendlyByteBuf arg2_mdd451cd23118768f) {
      if (!this.storage.inRange(arg0_mdd451cd23118768f, arg1_mdd451cd23118768f)) {
         LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", arg0_mdd451cd23118768f, arg1_mdd451cd23118768f);
      } else {
         int local4_2_mdd451cd23118768f = this.storage.getIndex(arg0_mdd451cd23118768f, arg1_mdd451cd23118768f);
         LevelChunk local5_3_mdd451cd23118768f = this.storage.chunks.get(local4_2_mdd451cd23118768f);
         if (!isValidChunk(local5_3_mdd451cd23118768f, arg0_mdd451cd23118768f, arg1_mdd451cd23118768f)) {
            LOGGER.warn("Ignoring chunk since it's not present: {}, {}", arg0_mdd451cd23118768f, arg1_mdd451cd23118768f);
         } else {
            local5_3_mdd451cd23118768f.replaceBiomes(arg2_mdd451cd23118768f);
         }
      }
   }

   @Override
   public void onSectionEmptinessChanged(int arg0_me783079a7db624d7, int arg1_me783079a7db624d7, int arg2_me783079a7db624d7, boolean arg3_me783079a7db624d7) {
      this.storage.onSectionEmptinessChanged(arg0_me783079a7db624d7, arg1_me783079a7db624d7, arg2_me783079a7db624d7, arg3_me783079a7db624d7);
   }

   @Nullable
   public LevelChunk replaceWithPacketData(
      int arg0_m8a2b973430701ba8,
      int arg1_m8a2b973430701ba8,
      FriendlyByteBuf arg2_m8a2b973430701ba8,
      CompoundTag arg3_m8a2b973430701ba8,
      Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> arg4_m8a2b973430701ba8
   ) {
      if (!this.centerKnown && !this.storage.inRange(arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8)) {
         sg.BotDebugLog.log(
            "chunks",
            "окно не двигали, встаю на первый чанк "
               + arg0_m8a2b973430701ba8
               + ","
               + arg1_m8a2b973430701ba8
               + " (было "
               + this.storage.viewCenterX
               + ","
               + this.storage.viewCenterZ
               + ")"
         );
         this.updateViewCenter(arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8);
      }

      if (!this.storage.inRange(arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8)) {
         sg.BotDebugLog.logThrottled(
            "chunks",
            "отказ",
            1000L,
            "чанк "
               + arg0_m8a2b973430701ba8
               + ","
               + arg1_m8a2b973430701ba8
               + " мимо окна: центр "
               + this.storage.viewCenterX
               + ","
               + this.storage.viewCenterZ
               + " радиус "
               + this.storage.chunkRadius
               + " (промах "
               + Math.max(Math.abs(arg0_m8a2b973430701ba8 - this.storage.viewCenterX), Math.abs(arg1_m8a2b973430701ba8 - this.storage.viewCenterZ))
               + ")"
         );
         LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8);
         return null;
      }

      int local6_3_m8a2b973430701ba8 = this.storage.getIndex(arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8);
      LevelChunk local7_4_m8a2b973430701ba8 = this.storage.chunks.get(local6_3_m8a2b973430701ba8);
      ChunkPos local8_5_m8a2b973430701ba8 = new ChunkPos(arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8);
      if (!isValidChunk(local7_4_m8a2b973430701ba8, arg0_m8a2b973430701ba8, arg1_m8a2b973430701ba8)) {
         local7_4_m8a2b973430701ba8 = new LevelChunk(this.level, local8_5_m8a2b973430701ba8);
         local7_4_m8a2b973430701ba8.replaceWithPacketData(arg2_m8a2b973430701ba8, arg3_m8a2b973430701ba8, arg4_m8a2b973430701ba8);
         this.storage.replace(local6_3_m8a2b973430701ba8, local7_4_m8a2b973430701ba8);
      } else {
         local7_4_m8a2b973430701ba8.replaceWithPacketData(arg2_m8a2b973430701ba8, arg3_m8a2b973430701ba8, arg4_m8a2b973430701ba8);
         this.storage.refreshEmptySections(local7_4_m8a2b973430701ba8);
      }

      this.level.onChunkLoaded(local8_5_m8a2b973430701ba8);
      return local7_4_m8a2b973430701ba8;
   }

   public void updateViewCenter(int arg0_m9c814ff343d7fe3b, int arg1_m9c814ff343d7fe3b) {
      this.centerKnown = true;
      this.storage.viewCenterX = arg0_m9c814ff343d7fe3b;
      this.storage.viewCenterZ = arg1_m9c814ff343d7fe3b;
   }

   @OnlyIn(Dist.CLIENT)
   final class Storage implements IChunkArray {
      final AtomicReferenceArray<LevelChunk> chunks;
      final LongOpenHashSet loadedEmptySections = new LongOpenHashSet();
      final int chunkRadius;
      private final int viewRange;
      volatile int viewCenterX;
      volatile int viewCenterZ;
      int chunkCount;

      private void dropEmptySections(LevelChunk arg0_m9341eb96e081b4f2) {
         LevelChunkSection[] local2_1_m9341eb96e081b4f2 = arg0_m9341eb96e081b4f2.getSections();

         for (int local3_2_m9341eb96e081b4f2 = 0; local3_2_m9341eb96e081b4f2 < local2_1_m9341eb96e081b4f2.length; local3_2_m9341eb96e081b4f2++) {
            ChunkPos local4_3_m9341eb96e081b4f2 = arg0_m9341eb96e081b4f2.getPos();
            this.loadedEmptySections
               .remove(
                  SectionPos.asLong(
                     local4_3_m9341eb96e081b4f2.x, arg0_m9341eb96e081b4f2.getSectionYFromSectionIndex(local3_2_m9341eb96e081b4f2), local4_3_m9341eb96e081b4f2.z
                  )
               );
         }
      }

      void refreshEmptySections(LevelChunk arg0_mba8dbe99ceebacc2) {
         ChunkPos local2_1_mba8dbe99ceebacc2 = arg0_mba8dbe99ceebacc2.getPos();
         LevelChunkSection[] local3_2_mba8dbe99ceebacc2 = arg0_mba8dbe99ceebacc2.getSections();

         for (int local4_3_mba8dbe99ceebacc2 = 0; local4_3_mba8dbe99ceebacc2 < local3_2_mba8dbe99ceebacc2.length; local4_3_mba8dbe99ceebacc2++) {
            LevelChunkSection local5_4_mba8dbe99ceebacc2 = local3_2_mba8dbe99ceebacc2[local4_3_mba8dbe99ceebacc2];
            long local6_5_mba8dbe99ceebacc2 = SectionPos.asLong(
               local2_1_mba8dbe99ceebacc2.x, arg0_mba8dbe99ceebacc2.getSectionYFromSectionIndex(local4_3_mba8dbe99ceebacc2), local2_1_mba8dbe99ceebacc2.z
            );
            if (local5_4_mba8dbe99ceebacc2.hasOnlyAir()) {
               this.loadedEmptySections.add(local6_5_mba8dbe99ceebacc2);
            } else if (this.loadedEmptySections.remove(local6_5_mba8dbe99ceebacc2)) {
               ClientChunkCache.this.level.onSectionBecomingNonEmpty(local6_5_mba8dbe99ceebacc2);
            }
         }
      }

      void drop(int arg0_m78810dfd7d81be96, LevelChunk arg1_m78810dfd7d81be96) {
         if (this.chunks.compareAndSet(arg0_m78810dfd7d81be96, arg1_m78810dfd7d81be96, null)) {
            this.chunkCount--;
            this.dropEmptySections(arg1_m78810dfd7d81be96);
         }

         ClientChunkCache.this.level.unload(arg1_m78810dfd7d81be96);
      }

      void replace(int arg0_m5b7ca712c0622ec6, @Nullable LevelChunk arg1_m5b7ca712c0622ec6) {
         LevelChunk local3_1_m5b7ca712c0622ec6 = this.chunks.getAndSet(arg0_m5b7ca712c0622ec6, arg1_m5b7ca712c0622ec6);
         if (local3_1_m5b7ca712c0622ec6 != null) {
            this.chunkCount--;
            this.dropEmptySections(local3_1_m5b7ca712c0622ec6);
            ClientChunkCache.this.level.unload(local3_1_m5b7ca712c0622ec6);
         }

         if (arg1_m5b7ca712c0622ec6 != null) {
            this.chunkCount++;
            this.addEmptySections(arg1_m5b7ca712c0622ec6);
         }
      }

      @Nullable
      protected LevelChunk getChunk(int arg0_m263f86e9d9211c0a) {
         return this.chunks.get(arg0_m263f86e9d9211c0a);
      }

      @Override
      public int centerX() {
         return this.viewCenterX;
      }

      private void addEmptySections(LevelChunk arg0_m9bc03fee54018fb2) {
         LevelChunkSection[] local2_1_m9bc03fee54018fb2 = arg0_m9bc03fee54018fb2.getSections();

         for (int local3_2_m9bc03fee54018fb2 = 0; local3_2_m9bc03fee54018fb2 < local2_1_m9bc03fee54018fb2.length; local3_2_m9bc03fee54018fb2++) {
            LevelChunkSection local4_3_m9bc03fee54018fb2 = local2_1_m9bc03fee54018fb2[local3_2_m9bc03fee54018fb2];
            if (local4_3_m9bc03fee54018fb2.hasOnlyAir()) {
               ChunkPos local5_4_m9bc03fee54018fb2 = arg0_m9bc03fee54018fb2.getPos();
               this.loadedEmptySections
                  .add(
                     SectionPos.asLong(
                        local5_4_m9bc03fee54018fb2.x,
                        arg0_m9bc03fee54018fb2.getSectionYFromSectionIndex(local3_2_m9bc03fee54018fb2),
                        local5_4_m9bc03fee54018fb2.z
                     )
                  );
            }
         }
      }

      @Override
      public int centerZ() {
         return this.viewCenterZ;
      }

      @Override
      public int viewDistance() {
         return this.chunkRadius;
      }

      boolean inRange(int arg0_mac8a2bb33d473a72, int arg1_mac8a2bb33d473a72) {
         return Math.abs(arg0_mac8a2bb33d473a72 - this.viewCenterX) <= this.chunkRadius
            && Math.abs(arg1_mac8a2bb33d473a72 - this.viewCenterZ) <= this.chunkRadius;
      }

      @Override
      public void copyFrom(IChunkArray arg0_m6e0a7127dc98d7a2) {
         this.viewCenterX = arg0_m6e0a7127dc98d7a2.centerX();
         this.viewCenterZ = arg0_m6e0a7127dc98d7a2.centerZ();
         AtomicReferenceArray<LevelChunk> local2_1_m6e0a7127dc98d7a2 = arg0_m6e0a7127dc98d7a2.getChunks();

         for (int local3_2_m6e0a7127dc98d7a2 = 0; local3_2_m6e0a7127dc98d7a2 < local2_1_m6e0a7127dc98d7a2.length(); local3_2_m6e0a7127dc98d7a2++) {
            LevelChunk local4_3_m6e0a7127dc98d7a2 = local2_1_m6e0a7127dc98d7a2.get(local3_2_m6e0a7127dc98d7a2);
            if (local4_3_m6e0a7127dc98d7a2 != null) {
               ChunkPos local5_4_m6e0a7127dc98d7a2 = local4_3_m6e0a7127dc98d7a2.getPos();
               if (this.inRange(local5_4_m6e0a7127dc98d7a2.x, local5_4_m6e0a7127dc98d7a2.z)) {
                  int local6_5_m6e0a7127dc98d7a2 = this.getIndex(local5_4_m6e0a7127dc98d7a2.x, local5_4_m6e0a7127dc98d7a2.z);
                  if (this.chunks.get(local6_5_m6e0a7127dc98d7a2) != null) {
                     throw new IllegalStateException("Doing this would mutate the client's REAL loaded chunks?!");
                  }

                  this.replace(local6_5_m6e0a7127dc98d7a2, local4_3_m6e0a7127dc98d7a2);
               }
            }
         }
      }

      private void dumpChunks(String arg0_mc2bacbed79b35f02) {
         try (FileOutputStream local2_1_mc2bacbed79b35f02 = new FileOutputStream(arg0_mc2bacbed79b35f02)) {
            int local3_2_mc2bacbed79b35f02 = ClientChunkCache.this.storage.chunkRadius;

            for (int local4_3_mc2bacbed79b35f02 = this.viewCenterZ - local3_2_mc2bacbed79b35f02;
               local4_3_mc2bacbed79b35f02 <= this.viewCenterZ + local3_2_mc2bacbed79b35f02;
               local4_3_mc2bacbed79b35f02++
            ) {
               for (int local5_4_mc2bacbed79b35f02 = this.viewCenterX - local3_2_mc2bacbed79b35f02;
                  local5_4_mc2bacbed79b35f02 <= this.viewCenterX + local3_2_mc2bacbed79b35f02;
                  local5_4_mc2bacbed79b35f02++
               ) {
                  LevelChunk local6_5_mc2bacbed79b35f02 = ClientChunkCache.this.storage
                     .chunks
                     .get(ClientChunkCache.this.storage.getIndex(local5_4_mc2bacbed79b35f02, local4_3_mc2bacbed79b35f02));
                  if (local6_5_mc2bacbed79b35f02 != null) {
                     ChunkPos local7_6_mc2bacbed79b35f02 = local6_5_mc2bacbed79b35f02.getPos();
                     local2_1_mc2bacbed79b35f02.write(
                        (local7_6_mc2bacbed79b35f02.x + "\t" + local7_6_mc2bacbed79b35f02.z + "\t" + local6_5_mc2bacbed79b35f02.isEmpty() + "\n")
                           .getBytes(StandardCharsets.UTF_8)
                     );
                  }
               }
            }
         } catch (IOException local2_17_mc2bacbed79b35f02) {
            ClientChunkCache.LOGGER.error("Failed to dump chunks to file {}", arg0_mc2bacbed79b35f02, local2_17_mc2bacbed79b35f02);
         }
      }

      Storage(int arg1_mfa19ff5c493dab9a) {
         this.chunkRadius = arg1_mfa19ff5c493dab9a;
         this.viewRange = arg1_mfa19ff5c493dab9a * 2 + 1;
         this.chunks = new AtomicReferenceArray<>(this.viewRange * this.viewRange);
      }

      public void onSectionEmptinessChanged(int arg0_mc4fd83f3f2d6237c, int arg1_mc4fd83f3f2d6237c, int arg2_mc4fd83f3f2d6237c, boolean arg3_mc4fd83f3f2d6237c) {
         if (this.inRange(arg0_mc4fd83f3f2d6237c, arg2_mc4fd83f3f2d6237c)) {
            long local5_1_mc4fd83f3f2d6237c = SectionPos.asLong(arg0_mc4fd83f3f2d6237c, arg1_mc4fd83f3f2d6237c, arg2_mc4fd83f3f2d6237c);
            if (arg3_mc4fd83f3f2d6237c) {
               this.loadedEmptySections.add(local5_1_mc4fd83f3f2d6237c);
            } else if (this.loadedEmptySections.remove(local5_1_mc4fd83f3f2d6237c)) {
               ClientChunkCache.this.level.onSectionBecomingNonEmpty(local5_1_mc4fd83f3f2d6237c);
            }
         }
      }

      int getIndex(int arg0_m51668eec3ea10044, int arg1_m51668eec3ea10044) {
         return Math.floorMod(arg1_m51668eec3ea10044, this.viewRange) * this.viewRange + Math.floorMod(arg0_m51668eec3ea10044, this.viewRange);
      }

      @Override
      public AtomicReferenceArray<LevelChunk> getChunks() {
         return this.chunks;
      }
   }
}
