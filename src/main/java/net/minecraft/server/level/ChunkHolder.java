package net.minecraft.server.level;

import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.util.BitSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;

public class ChunkHolder extends GenerationChunkHolder {
   public static final ChunkResult<LevelChunk> UNLOADED_LEVEL_CHUNK = ChunkResult.error("Unloaded level chunk");
   private static final CompletableFuture<ChunkResult<LevelChunk>> UNLOADED_LEVEL_CHUNK_FUTURE = CompletableFuture.completedFuture(UNLOADED_LEVEL_CHUNK);
   private final LevelHeightAccessor levelHeightAccessor;
   private volatile CompletableFuture<ChunkResult<LevelChunk>> fullChunkFuture = UNLOADED_LEVEL_CHUNK_FUTURE;
   private volatile CompletableFuture<ChunkResult<LevelChunk>> tickingChunkFuture = UNLOADED_LEVEL_CHUNK_FUTURE;
   private volatile CompletableFuture<ChunkResult<LevelChunk>> entityTickingChunkFuture = UNLOADED_LEVEL_CHUNK_FUTURE;
   private int oldTicketLevel;
   private int ticketLevel;
   private int queueLevel;
   private boolean hasChangedSections;
   private final ShortSet[] changedBlocksPerSection;
   private final BitSet blockChangedLightSectionFilter = new BitSet();
   private final BitSet skyChangedLightSectionFilter = new BitSet();
   private final LevelLightEngine lightEngine;
   private final ChunkHolder.LevelChangeListener onLevelChange;
   private final ChunkHolder.PlayerProvider playerProvider;
   private boolean wasAccessibleSinceLastSave;
   private CompletableFuture<?> pendingFullStateConfirmation = CompletableFuture.completedFuture(null);
   private CompletableFuture<?> sendSync = CompletableFuture.completedFuture(null);
   private CompletableFuture<?> saveSync = CompletableFuture.completedFuture(null);

   public boolean sectionLightChanged(LightLayer arg0_m58333ddc5f2f0407, int arg1_m58333ddc5f2f0407) {
      ChunkAccess local3_1_m58333ddc5f2f0407 = this.getChunkIfPresent(ChunkStatus.INITIALIZE_LIGHT);
      if (local3_1_m58333ddc5f2f0407 == null) {
         return false;
      }

      local3_1_m58333ddc5f2f0407.markUnsaved();
      LevelChunk local4_3_m58333ddc5f2f0407 = this.getTickingChunk();
      if (local4_3_m58333ddc5f2f0407 == null) {
         return false;
      }

      int local5_5_m58333ddc5f2f0407 = this.lightEngine.getMinLightSection();
      int local6_6_m58333ddc5f2f0407 = this.lightEngine.getMaxLightSection();
      if (arg1_m58333ddc5f2f0407 >= local5_5_m58333ddc5f2f0407 && arg1_m58333ddc5f2f0407 <= local6_6_m58333ddc5f2f0407) {
         BitSet local7_9_m58333ddc5f2f0407 = arg0_m58333ddc5f2f0407 == LightLayer.SKY ? this.skyChangedLightSectionFilter : this.blockChangedLightSectionFilter;
         int local8_10_m58333ddc5f2f0407 = arg1_m58333ddc5f2f0407 - local5_5_m58333ddc5f2f0407;
         if (!local7_9_m58333ddc5f2f0407.get(local8_10_m58333ddc5f2f0407)) {
            local7_9_m58333ddc5f2f0407.set(local8_10_m58333ddc5f2f0407);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Nullable
   public LevelChunk getTickingChunk() {
      return this.getTickingChunkFuture().getNow(UNLOADED_LEVEL_CHUNK).orElse(null);
   }

   public boolean hasChangesToBroadcast() {
      return this.hasChangedSections || !this.skyChangedLightSectionFilter.isEmpty() || !this.blockChangedLightSectionFilter.isEmpty();
   }

   @Override
   public int getTicketLevel() {
      return this.ticketLevel;
   }

   public ChunkHolder(
      ChunkPos arg0_mddb8ede171a028b7,
      int arg1_mddb8ede171a028b7,
      LevelHeightAccessor arg2_mddb8ede171a028b7,
      LevelLightEngine arg3_mddb8ede171a028b7,
      ChunkHolder.LevelChangeListener arg4_mddb8ede171a028b7,
      ChunkHolder.PlayerProvider arg5_mddb8ede171a028b7
   ) {
      super(arg0_mddb8ede171a028b7);
      this.levelHeightAccessor = arg2_mddb8ede171a028b7;
      this.lightEngine = arg3_mddb8ede171a028b7;
      this.onLevelChange = arg4_mddb8ede171a028b7;
      this.playerProvider = arg5_mddb8ede171a028b7;
      this.oldTicketLevel = ChunkLevel.MAX_LEVEL + 1;
      this.ticketLevel = this.oldTicketLevel;
      this.queueLevel = this.oldTicketLevel;
      this.setTicketLevel(arg1_mddb8ede171a028b7);
      this.changedBlocksPerSection = new ShortSet[arg2_mddb8ede171a028b7.getSectionsCount()];
   }

   public void refreshAccessibility() {
      this.wasAccessibleSinceLastSave = ChunkLevel.fullStatus(this.ticketLevel).isOrAfter(FullChunkStatus.FULL);
   }

   public CompletableFuture<ChunkResult<LevelChunk>> getTickingChunkFuture() {
      return this.tickingChunkFuture;
   }

   protected void updateFutures(ChunkMap arg0_md536ade4a7ceb95f, Executor arg1_md536ade4a7ceb95f) {
      FullChunkStatus local3_1_md536ade4a7ceb95f = ChunkLevel.fullStatus(this.oldTicketLevel);
      FullChunkStatus local4_2_md536ade4a7ceb95f = ChunkLevel.fullStatus(this.ticketLevel);
      boolean local5_3_md536ade4a7ceb95f = local3_1_md536ade4a7ceb95f.isOrAfter(FullChunkStatus.FULL);
      boolean local6_4_md536ade4a7ceb95f = local4_2_md536ade4a7ceb95f.isOrAfter(FullChunkStatus.FULL);
      this.wasAccessibleSinceLastSave |= local6_4_md536ade4a7ceb95f;
      if (!local5_3_md536ade4a7ceb95f && local6_4_md536ade4a7ceb95f) {
         this.fullChunkFuture = arg0_md536ade4a7ceb95f.prepareAccessibleChunk(this);
         this.scheduleFullChunkPromotion(arg0_md536ade4a7ceb95f, this.fullChunkFuture, arg1_md536ade4a7ceb95f, FullChunkStatus.FULL);
         this.addSaveDependency(this.fullChunkFuture);
      }

      if (local5_3_md536ade4a7ceb95f && !local6_4_md536ade4a7ceb95f) {
         this.fullChunkFuture.complete(UNLOADED_LEVEL_CHUNK);
         this.fullChunkFuture = UNLOADED_LEVEL_CHUNK_FUTURE;
      }

      boolean local7_7_md536ade4a7ceb95f = local3_1_md536ade4a7ceb95f.isOrAfter(FullChunkStatus.BLOCK_TICKING);
      boolean local8_8_md536ade4a7ceb95f = local4_2_md536ade4a7ceb95f.isOrAfter(FullChunkStatus.BLOCK_TICKING);
      if (!local7_7_md536ade4a7ceb95f && local8_8_md536ade4a7ceb95f) {
         this.tickingChunkFuture = arg0_md536ade4a7ceb95f.prepareTickingChunk(this);
         this.scheduleFullChunkPromotion(arg0_md536ade4a7ceb95f, this.tickingChunkFuture, arg1_md536ade4a7ceb95f, FullChunkStatus.BLOCK_TICKING);
         this.addSaveDependency(this.tickingChunkFuture);
      }

      if (local7_7_md536ade4a7ceb95f && !local8_8_md536ade4a7ceb95f) {
         this.tickingChunkFuture.complete(UNLOADED_LEVEL_CHUNK);
         this.tickingChunkFuture = UNLOADED_LEVEL_CHUNK_FUTURE;
      }

      boolean local9_11_md536ade4a7ceb95f = local3_1_md536ade4a7ceb95f.isOrAfter(FullChunkStatus.ENTITY_TICKING);
      boolean local10_12_md536ade4a7ceb95f = local4_2_md536ade4a7ceb95f.isOrAfter(FullChunkStatus.ENTITY_TICKING);
      if (!local9_11_md536ade4a7ceb95f && local10_12_md536ade4a7ceb95f) {
         if (this.entityTickingChunkFuture != UNLOADED_LEVEL_CHUNK_FUTURE) {
            throw (IllegalStateException)Util.pauseInIde(new IllegalStateException());
         }

         this.entityTickingChunkFuture = arg0_md536ade4a7ceb95f.prepareEntityTickingChunk(this);
         this.scheduleFullChunkPromotion(arg0_md536ade4a7ceb95f, this.entityTickingChunkFuture, arg1_md536ade4a7ceb95f, FullChunkStatus.ENTITY_TICKING);
         this.addSaveDependency(this.entityTickingChunkFuture);
      }

      if (local9_11_md536ade4a7ceb95f && !local10_12_md536ade4a7ceb95f) {
         this.entityTickingChunkFuture.complete(UNLOADED_LEVEL_CHUNK);
         this.entityTickingChunkFuture = UNLOADED_LEVEL_CHUNK_FUTURE;
      }

      if (!local4_2_md536ade4a7ceb95f.isOrAfter(local3_1_md536ade4a7ceb95f)) {
         this.demoteFullChunk(arg0_md536ade4a7ceb95f, local4_2_md536ade4a7ceb95f);
      }

      this.onLevelChange.onLevelChange(this.pos, this::getQueueLevel, this.ticketLevel, this::setQueueLevel);
      this.oldTicketLevel = this.ticketLevel;
   }

   @Nullable
   public LevelChunk getChunkToSend() {
      return !this.sendSync.isDone() ? null : this.getTickingChunk();
   }

   public boolean wasAccessibleSinceLastSave() {
      return this.wasAccessibleSinceLastSave;
   }

   public void broadcastChanges(LevelChunk arg0_mdc2fa6c13b9447c5) {
      if (this.hasChangesToBroadcast()) {
         Level local2_1_mdc2fa6c13b9447c5 = arg0_mdc2fa6c13b9447c5.getLevel();
         if (!this.skyChangedLightSectionFilter.isEmpty() || !this.blockChangedLightSectionFilter.isEmpty()) {
            List<ServerPlayer> local3_3_mdc2fa6c13b9447c5 = this.playerProvider.getPlayers(this.pos, true);
            if (!local3_3_mdc2fa6c13b9447c5.isEmpty()) {
               ClientboundLightUpdatePacket local4_4_mdc2fa6c13b9447c5 = new ClientboundLightUpdatePacket(
                  arg0_mdc2fa6c13b9447c5.getPos(), this.lightEngine, this.skyChangedLightSectionFilter, this.blockChangedLightSectionFilter
               );
               this.broadcast(local3_3_mdc2fa6c13b9447c5, local4_4_mdc2fa6c13b9447c5);
            }

            this.skyChangedLightSectionFilter.clear();
            this.blockChangedLightSectionFilter.clear();
         }

         if (this.hasChangedSections) {
            List<ServerPlayer> local3_7_mdc2fa6c13b9447c5 = this.playerProvider.getPlayers(this.pos, false);

            for (int local4_8_mdc2fa6c13b9447c5 = 0; local4_8_mdc2fa6c13b9447c5 < this.changedBlocksPerSection.length; local4_8_mdc2fa6c13b9447c5++) {
               ShortSet local5_9_mdc2fa6c13b9447c5 = this.changedBlocksPerSection[local4_8_mdc2fa6c13b9447c5];
               if (local5_9_mdc2fa6c13b9447c5 != null) {
                  this.changedBlocksPerSection[local4_8_mdc2fa6c13b9447c5] = null;
                  if (!local3_7_mdc2fa6c13b9447c5.isEmpty()) {
                     int local6_10_mdc2fa6c13b9447c5 = this.levelHeightAccessor.getSectionYFromSectionIndex(local4_8_mdc2fa6c13b9447c5);
                     SectionPos local7_11_mdc2fa6c13b9447c5 = SectionPos.of(arg0_mdc2fa6c13b9447c5.getPos(), local6_10_mdc2fa6c13b9447c5);
                     if (local5_9_mdc2fa6c13b9447c5.size() == 1) {
                        BlockPos local8_12_mdc2fa6c13b9447c5 = local7_11_mdc2fa6c13b9447c5.relativeToBlockPos(local5_9_mdc2fa6c13b9447c5.iterator().nextShort());
                        BlockState local9_13_mdc2fa6c13b9447c5 = local2_1_mdc2fa6c13b9447c5.getBlockState(local8_12_mdc2fa6c13b9447c5);
                        this.broadcast(local3_7_mdc2fa6c13b9447c5, new ClientboundBlockUpdatePacket(local8_12_mdc2fa6c13b9447c5, local9_13_mdc2fa6c13b9447c5));
                        this.broadcastBlockEntityIfNeeded(
                           local3_7_mdc2fa6c13b9447c5, local2_1_mdc2fa6c13b9447c5, local8_12_mdc2fa6c13b9447c5, local9_13_mdc2fa6c13b9447c5
                        );
                     } else {
                        LevelChunkSection local8_16_mdc2fa6c13b9447c5 = arg0_mdc2fa6c13b9447c5.getSection(local4_8_mdc2fa6c13b9447c5);
                        ClientboundSectionBlocksUpdatePacket local9_17_mdc2fa6c13b9447c5 = new ClientboundSectionBlocksUpdatePacket(
                           local7_11_mdc2fa6c13b9447c5, local5_9_mdc2fa6c13b9447c5, local8_16_mdc2fa6c13b9447c5
                        );
                        this.broadcast(local3_7_mdc2fa6c13b9447c5, local9_17_mdc2fa6c13b9447c5);
                        local9_17_mdc2fa6c13b9447c5.runUpdates(
                           (arg2_m33e219f6506e2cad, arg3_m33e219f6506e2cad) -> this.broadcastBlockEntityIfNeeded(
                              local3_7_mdc2fa6c13b9447c5, local2_1_mdc2fa6c13b9447c5, arg2_m33e219f6506e2cad, arg3_m33e219f6506e2cad
                           )
                        );
                     }
                  }
               }
            }

            this.hasChangedSections = false;
         }
      }
   }

   private void broadcastBlockEntity(List<ServerPlayer> arg0_m3279c84fa12d94f3, Level arg1_m3279c84fa12d94f3, BlockPos arg2_m3279c84fa12d94f3) {
      BlockEntity local4_1_m3279c84fa12d94f3 = arg1_m3279c84fa12d94f3.getBlockEntity(arg2_m3279c84fa12d94f3);
      if (local4_1_m3279c84fa12d94f3 != null) {
         Packet<?> local5_2_m3279c84fa12d94f3 = local4_1_m3279c84fa12d94f3.getUpdatePacket();
         if (local5_2_m3279c84fa12d94f3 != null) {
            this.broadcast(arg0_m3279c84fa12d94f3, local5_2_m3279c84fa12d94f3);
         }
      }
   }

   private void broadcastBlockEntityIfNeeded(
      List<ServerPlayer> arg0_md9eeef9e2e56f3ba, Level arg1_md9eeef9e2e56f3ba, BlockPos arg2_md9eeef9e2e56f3ba, BlockState arg3_md9eeef9e2e56f3ba
   ) {
      if (arg3_md9eeef9e2e56f3ba.hasBlockEntity()) {
         this.broadcastBlockEntity(arg0_md9eeef9e2e56f3ba, arg1_md9eeef9e2e56f3ba, arg2_md9eeef9e2e56f3ba);
      }
   }

   @Override
   protected void addSaveDependency(CompletableFuture<?> arg0_m3207b4314911027c) {
      if (this.saveSync.isDone()) {
         this.saveSync = arg0_m3207b4314911027c;
      } else {
         this.saveSync = this.saveSync
            .thenCombine((CompletionStage<? extends Object>)arg0_m3207b4314911027c, (arg0_m353581dd09b9424b, arg1_m353581dd09b9424b) -> null);
      }
   }

   private void setQueueLevel(int arg0_mccdd1abc39a01215) {
      this.queueLevel = arg0_mccdd1abc39a01215;
   }

   private void scheduleFullChunkPromotion(
      ChunkMap arg0_m452a3ddc68227a17,
      CompletableFuture<ChunkResult<LevelChunk>> arg1_m452a3ddc68227a17,
      Executor arg2_m452a3ddc68227a17,
      FullChunkStatus arg3_m452a3ddc68227a17
   ) {
      this.pendingFullStateConfirmation.cancel(false);
      CompletableFuture<Void> local5_1_m452a3ddc68227a17 = new CompletableFuture<>();
      local5_1_m452a3ddc68227a17.thenRunAsync(() -> arg0_m452a3ddc68227a17.onFullChunkStatusChange(this.pos, arg3_m452a3ddc68227a17), arg2_m452a3ddc68227a17);
      this.pendingFullStateConfirmation = local5_1_m452a3ddc68227a17;
      arg1_m452a3ddc68227a17.thenAccept(
         arg1_m5c786672fb05e84d -> arg1_m5c786672fb05e84d.ifSuccess(arg1_m887b37916ffbfe3f -> local5_1_m452a3ddc68227a17.complete(null))
      );
   }

   public boolean isReadyForSaving() {
      return this.saveSync.isDone();
   }

   public boolean blockChanged(BlockPos arg0_m2b1f3ad3ae9c1b58) {
      LevelChunk local2_1_m2b1f3ad3ae9c1b58 = this.getTickingChunk();
      if (local2_1_m2b1f3ad3ae9c1b58 == null) {
         return false;
      }

      boolean local3_3_m2b1f3ad3ae9c1b58 = this.hasChangedSections;
      int local4_4_m2b1f3ad3ae9c1b58 = this.levelHeightAccessor.getSectionIndex(arg0_m2b1f3ad3ae9c1b58.getY());
      if (this.changedBlocksPerSection[local4_4_m2b1f3ad3ae9c1b58] == null) {
         this.hasChangedSections = true;
         this.changedBlocksPerSection[local4_4_m2b1f3ad3ae9c1b58] = new ShortOpenHashSet();
      }

      this.changedBlocksPerSection[local4_4_m2b1f3ad3ae9c1b58].add(SectionPos.sectionRelativePos(arg0_m2b1f3ad3ae9c1b58));
      return !local3_3_m2b1f3ad3ae9c1b58;
   }

   private void broadcast(List<ServerPlayer> arg0_m208910962bb72dc1, Packet<?> arg1_m208910962bb72dc1) {
      arg0_m208910962bb72dc1.forEach(arg1_mdc397d16e5ef9bd3 -> arg1_mdc397d16e5ef9bd3.connection.send(arg1_m208910962bb72dc1));
   }

   public CompletableFuture<?> getSendSyncFuture() {
      return this.sendSync;
   }

   private void demoteFullChunk(ChunkMap arg0_mc3e28df2943c16f9, FullChunkStatus arg1_mc3e28df2943c16f9) {
      this.pendingFullStateConfirmation.cancel(false);
      arg0_mc3e28df2943c16f9.onFullChunkStatusChange(this.pos, arg1_mc3e28df2943c16f9);
   }

   public void setTicketLevel(int arg0_mf6b272be2b1c0eb8) {
      this.ticketLevel = arg0_mf6b272be2b1c0eb8;
   }

   public CompletableFuture<ChunkResult<LevelChunk>> getEntityTickingChunkFuture() {
      return this.entityTickingChunkFuture;
   }

   public CompletableFuture<ChunkResult<LevelChunk>> getFullChunkFuture() {
      return this.fullChunkFuture;
   }

   public CompletableFuture<?> getSaveSyncFuture() {
      return this.saveSync;
   }

   @Override
   public int getQueueLevel() {
      return this.queueLevel;
   }

   public void addSendDependency(CompletableFuture<?> arg0_me068e6140190fa2a) {
      if (this.sendSync.isDone()) {
         this.sendSync = arg0_me068e6140190fa2a;
      } else {
         this.sendSync = this.sendSync
            .thenCombine((CompletionStage<? extends Object>)arg0_me068e6140190fa2a, (arg0_m2812ac3bff5d06ed, arg1_m2812ac3bff5d06ed) -> null);
      }
   }

   @FunctionalInterface
   public interface LevelChangeListener {
      void onLevelChange(ChunkPos var1, IntSupplier var2, int var3, IntConsumer var4);
   }

   public interface PlayerProvider {
      List<ServerPlayer> getPlayers(ChunkPos var1, boolean var2);
   }
}
