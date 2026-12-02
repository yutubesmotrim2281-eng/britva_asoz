package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.util.SortedArraySet;
import net.minecraft.util.thread.TaskScheduler;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;

public abstract class DistanceManager {
   static final Logger LOGGER = LogUtils.getLogger();
   static final int PLAYER_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
   private static final int INITIAL_TICKET_LIST_CAPACITY = 4;
   final Long2ObjectMap<ObjectSet<ServerPlayer>> playersPerChunk = new Long2ObjectOpenHashMap<>();
   final Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>> tickets = new Long2ObjectOpenHashMap<>();
   private final DistanceManager.ChunkTicketTracker ticketTracker = new DistanceManager.ChunkTicketTracker();
   private final DistanceManager.FixedPlayerDistanceChunkTracker naturalSpawnChunkCounter = new DistanceManager.FixedPlayerDistanceChunkTracker(8);
   private final TickingTracker tickingTicketsTracker = new TickingTracker();
   private final DistanceManager.PlayerTicketTracker playerTicketManager = new DistanceManager.PlayerTicketTracker(32);
   final Set<ChunkHolder> chunksToUpdateFutures = new ReferenceOpenHashSet<>();
   final ThrottlingChunkTaskDispatcher ticketDispatcher;
   final LongSet ticketsToRelease = new LongOpenHashSet();
   final Executor mainThreadExecutor;
   private long ticketTickCounter;
   private int simulationDistance = 10;

   protected void updatePlayerTickets(int arg0_m2b67fe956c9ab9c6) {
      this.playerTicketManager.updateViewDistance(arg0_m2b67fe956c9ab9c6);
   }

   public void removeTicketsOnClosing() {
      ImmutableSet<TicketType<?>> local1_1_mb661b55d3401d60c = ImmutableSet.of(TicketType.UNKNOWN);
      ObjectIterator<Entry<SortedArraySet<Ticket<?>>>> local2_2_mb661b55d3401d60c = this.tickets.long2ObjectEntrySet().fastIterator();

      while (local2_2_mb661b55d3401d60c.hasNext()) {
         Entry<SortedArraySet<Ticket<?>>> local3_3_mb661b55d3401d60c = local2_2_mb661b55d3401d60c.next();
         Iterator<Ticket<?>> local4_4_mb661b55d3401d60c = local3_3_mb661b55d3401d60c.getValue().iterator();
         boolean local5_5_mb661b55d3401d60c = false;

         while (local4_4_mb661b55d3401d60c.hasNext()) {
            Ticket<?> local6_6_mb661b55d3401d60c = local4_4_mb661b55d3401d60c.next();
            if (!local1_1_mb661b55d3401d60c.contains(local6_6_mb661b55d3401d60c.getType())) {
               local4_4_mb661b55d3401d60c.remove();
               local5_5_mb661b55d3401d60c = true;
               this.tickingTicketsTracker.removeTicket(local3_3_mb661b55d3401d60c.getLongKey(), local6_6_mb661b55d3401d60c);
            }
         }

         if (local5_5_mb661b55d3401d60c) {
            this.ticketTracker.update(local3_3_mb661b55d3401d60c.getLongKey(), getTicketLevelAt(local3_3_mb661b55d3401d60c.getValue()), false);
         }

         if (local3_3_mb661b55d3401d60c.getValue().isEmpty()) {
            local2_2_mb661b55d3401d60c.remove();
         }
      }
   }

   public String getDebugStatus() {
      return this.ticketDispatcher.getDebugStatus();
   }

   public boolean inBlockTickingRange(long arg0_m5ddc0979c7060d34) {
      return ChunkLevel.isBlockTicking(this.tickingTicketsTracker.getLevel(arg0_m5ddc0979c7060d34));
   }

   void addTicket(long arg0_m1451d5c1e340ef3f, Ticket<?> arg1_m1451d5c1e340ef3f) {
      SortedArraySet<Ticket<?>> local4_1_m1451d5c1e340ef3f = this.getTickets(arg0_m1451d5c1e340ef3f);
      int local5_2_m1451d5c1e340ef3f = getTicketLevelAt(local4_1_m1451d5c1e340ef3f);
      Ticket<?> local6_3_m1451d5c1e340ef3f = local4_1_m1451d5c1e340ef3f.addOrGet(arg1_m1451d5c1e340ef3f);
      local6_3_m1451d5c1e340ef3f.setCreatedTick(this.ticketTickCounter);
      if (arg1_m1451d5c1e340ef3f.getTicketLevel() < local5_2_m1451d5c1e340ef3f) {
         this.ticketTracker.update(arg0_m1451d5c1e340ef3f, arg1_m1451d5c1e340ef3f.getTicketLevel(), true);
      }
   }

   protected DistanceManager(Executor arg0_m8ee8912829e7e6c3, Executor arg1_m8ee8912829e7e6c3) {
      TaskScheduler<Runnable> local3_1_m8ee8912829e7e6c3 = TaskScheduler.wrapExecutor("player ticket throttler", arg1_m8ee8912829e7e6c3);
      this.ticketDispatcher = new ThrottlingChunkTaskDispatcher(local3_1_m8ee8912829e7e6c3, arg0_m8ee8912829e7e6c3, 4);
      this.mainThreadExecutor = arg1_m8ee8912829e7e6c3;
   }

   public void addPlayer(SectionPos arg0_m2c1d30720ff9ee7d, ServerPlayer arg1_m2c1d30720ff9ee7d) {
      ChunkPos local3_1_m2c1d30720ff9ee7d = arg0_m2c1d30720ff9ee7d.chunk();
      long local4_2_m2c1d30720ff9ee7d = local3_1_m2c1d30720ff9ee7d.toLong();
      this.playersPerChunk.computeIfAbsent(local4_2_m2c1d30720ff9ee7d, arg0_mbb35b3e7dcee3401 -> new ObjectOpenHashSet<>()).add(arg1_m2c1d30720ff9ee7d);
      this.naturalSpawnChunkCounter.update(local4_2_m2c1d30720ff9ee7d, 0, true);
      this.playerTicketManager.update(local4_2_m2c1d30720ff9ee7d, 0, true);
      this.tickingTicketsTracker.addTicket(TicketType.PLAYER, local3_1_m2c1d30720ff9ee7d, this.getPlayerTicketLevel(), local3_1_m2c1d30720ff9ee7d);
   }

   protected void purgeStaleTickets() {
      this.ticketTickCounter++;
      ObjectIterator<Entry<SortedArraySet<Ticket<?>>>> local1_1_mad32273cecd80355 = this.tickets.long2ObjectEntrySet().fastIterator();

      while (local1_1_mad32273cecd80355.hasNext()) {
         Entry<SortedArraySet<Ticket<?>>> local2_2_mad32273cecd80355 = local1_1_mad32273cecd80355.next();
         Iterator<Ticket<?>> local3_3_mad32273cecd80355 = local2_2_mad32273cecd80355.getValue().iterator();
         boolean local4_4_mad32273cecd80355 = false;

         while (local3_3_mad32273cecd80355.hasNext()) {
            Ticket<?> local5_5_mad32273cecd80355 = local3_3_mad32273cecd80355.next();
            if (local5_5_mad32273cecd80355.timedOut(this.ticketTickCounter)) {
               local3_3_mad32273cecd80355.remove();
               local4_4_mad32273cecd80355 = true;
               this.tickingTicketsTracker.removeTicket(local2_2_mad32273cecd80355.getLongKey(), local5_5_mad32273cecd80355);
            }
         }

         if (local4_4_mad32273cecd80355) {
            this.ticketTracker.update(local2_2_mad32273cecd80355.getLongKey(), getTicketLevelAt(local2_2_mad32273cecd80355.getValue()), false);
         }

         if (local2_2_mad32273cecd80355.getValue().isEmpty()) {
            local1_1_mad32273cecd80355.remove();
         }
      }
   }

   public <T> void removeRegionTicket(
      TicketType<T> arg0_m3c23b7dc9cf13b4b, ChunkPos arg1_m3c23b7dc9cf13b4b, int arg2_m3c23b7dc9cf13b4b, T arg3_m3c23b7dc9cf13b4b
   ) {
      Ticket<T> local5_1_m3c23b7dc9cf13b4b = new Ticket<>(
         arg0_m3c23b7dc9cf13b4b, ChunkLevel.byStatus(FullChunkStatus.FULL) - arg2_m3c23b7dc9cf13b4b, arg3_m3c23b7dc9cf13b4b
      );
      long local6_2_m3c23b7dc9cf13b4b = arg1_m3c23b7dc9cf13b4b.toLong();
      this.removeTicket(local6_2_m3c23b7dc9cf13b4b, local5_1_m3c23b7dc9cf13b4b);
      this.tickingTicketsTracker.removeTicket(local6_2_m3c23b7dc9cf13b4b, local5_1_m3c23b7dc9cf13b4b);
   }

   private void dumpTickets(String arg0_m1f3b366b897d3071) {
      try (FileOutputStream local2_1_m1f3b366b897d3071 = new FileOutputStream(new File(arg0_m1f3b366b897d3071))) {
         for (Entry<SortedArraySet<Ticket<?>>> local4_3_m1f3b366b897d3071 : this.tickets.long2ObjectEntrySet()) {
            ChunkPos local5_4_m1f3b366b897d3071 = new ChunkPos(local4_3_m1f3b366b897d3071.getLongKey());

            for (Ticket<?> local7_6_m1f3b366b897d3071 : local4_3_m1f3b366b897d3071.getValue()) {
               local2_1_m1f3b366b897d3071.write(
                  (local5_4_m1f3b366b897d3071.x
                        + "\t"
                        + local5_4_m1f3b366b897d3071.z
                        + "\t"
                        + local7_6_m1f3b366b897d3071.getType()
                        + "\t"
                        + local7_6_m1f3b366b897d3071.getTicketLevel()
                        + "\t\n")
                     .getBytes(StandardCharsets.UTF_8)
               );
            }
         }
      } catch (IOException local2_17_m1f3b366b897d3071) {
         LOGGER.error("Failed to dump tickets to {}", arg0_m1f3b366b897d3071, local2_17_m1f3b366b897d3071);
      }
   }

   private static int getTicketLevelAt(SortedArraySet<Ticket<?>> arg0_mc686e21c5aaf85fd) {
      return !arg0_mc686e21c5aaf85fd.isEmpty() ? arg0_mc686e21c5aaf85fd.first().getTicketLevel() : ChunkLevel.MAX_LEVEL + 1;
   }

   @Nullable
   protected abstract ChunkHolder updateChunkScheduling(long var1, int var3, @Nullable ChunkHolder var4, int var5);

   public boolean inEntityTickingRange(long arg0_m72b23e16586d8834) {
      return ChunkLevel.isEntityTicking(this.tickingTicketsTracker.getLevel(arg0_m72b23e16586d8834));
   }

   protected abstract boolean isChunkToRemove(long var1);

   public boolean hasPlayersNearby(long arg0_m1c539e131cd60715) {
      this.naturalSpawnChunkCounter.runAllUpdates();
      return this.naturalSpawnChunkCounter.chunks.containsKey(arg0_m1c539e131cd60715);
   }

   public boolean hasTickets() {
      return !this.tickets.isEmpty();
   }

   void removeTicket(long arg0_m2e07c24c65e179ee, Ticket<?> arg1_m2e07c24c65e179ee) {
      SortedArraySet<Ticket<?>> local4_1_m2e07c24c65e179ee = this.getTickets(arg0_m2e07c24c65e179ee);
      if (local4_1_m2e07c24c65e179ee.remove(arg1_m2e07c24c65e179ee)) {
      }

      if (local4_1_m2e07c24c65e179ee.isEmpty()) {
         this.tickets.remove(arg0_m2e07c24c65e179ee);
      }

      this.ticketTracker.update(arg0_m2e07c24c65e179ee, getTicketLevelAt(local4_1_m2e07c24c65e179ee), false);
   }

   public <T> void removeTicket(TicketType<T> arg0_m98d039fd3249692e, ChunkPos arg1_m98d039fd3249692e, int arg2_m98d039fd3249692e, T arg3_m98d039fd3249692e) {
      Ticket<T> local5_1_m98d039fd3249692e = new Ticket<>(arg0_m98d039fd3249692e, arg2_m98d039fd3249692e, arg3_m98d039fd3249692e);
      this.removeTicket(arg1_m98d039fd3249692e.toLong(), local5_1_m98d039fd3249692e);
   }

   public LongIterator getSpawnCandidateChunks() {
      this.naturalSpawnChunkCounter.runAllUpdates();
      return this.naturalSpawnChunkCounter.chunks.keySet().iterator();
   }

   public boolean runAllUpdates(ChunkMap arg0_mfcc99488c39b6308) {
      this.naturalSpawnChunkCounter.runAllUpdates();
      this.tickingTicketsTracker.runAllUpdates();
      this.playerTicketManager.runAllUpdates();
      int local2_1_mfcc99488c39b6308 = Integer.MAX_VALUE - this.ticketTracker.runDistanceUpdates(Integer.MAX_VALUE);
      boolean local3_4_mfcc99488c39b6308 = local2_1_mfcc99488c39b6308 != 0;
      if (local3_4_mfcc99488c39b6308) {
      }

      if (!this.chunksToUpdateFutures.isEmpty()) {
         for (ChunkHolder local5_7_mfcc99488c39b6308 : this.chunksToUpdateFutures) {
            local5_7_mfcc99488c39b6308.updateHighestAllowedStatus(arg0_mfcc99488c39b6308);
         }

         for (ChunkHolder local5_11_mfcc99488c39b6308 : this.chunksToUpdateFutures) {
            local5_11_mfcc99488c39b6308.updateFutures(arg0_mfcc99488c39b6308, this.mainThreadExecutor);
         }

         this.chunksToUpdateFutures.clear();
         return true;
      } else {
         if (!this.ticketsToRelease.isEmpty()) {
            LongIterator local4_15_mfcc99488c39b6308 = this.ticketsToRelease.iterator();

            while (local4_15_mfcc99488c39b6308.hasNext()) {
               long local5_16_mfcc99488c39b6308 = local4_15_mfcc99488c39b6308.nextLong();
               if (this.getTickets(local5_16_mfcc99488c39b6308)
                  .stream()
                  .anyMatch(arg0_m47a85f64fe4b6b02 -> arg0_m47a85f64fe4b6b02.getType() == TicketType.PLAYER)) {
                  ChunkHolder local7_17_mfcc99488c39b6308 = arg0_mfcc99488c39b6308.getUpdatingChunkIfPresent(local5_16_mfcc99488c39b6308);
                  if (local7_17_mfcc99488c39b6308 == null) {
                     throw new IllegalStateException();
                  }

                  CompletableFuture<ChunkResult<LevelChunk>> local8_19_mfcc99488c39b6308 = local7_17_mfcc99488c39b6308.getEntityTickingChunkFuture();
                  local8_19_mfcc99488c39b6308.thenAccept(
                     arg1_mc83f392f2677490e -> this.mainThreadExecutor
                        .execute(() -> this.ticketDispatcher.release(local5_16_mfcc99488c39b6308, () -> {}, false))
                  );
               }
            }

            this.ticketsToRelease.clear();
         }

         return local3_4_mfcc99488c39b6308;
      }
   }

   public void removePlayer(SectionPos arg0_m799007ee075b347e, ServerPlayer arg1_m799007ee075b347e) {
      ChunkPos local3_1_m799007ee075b347e = arg0_m799007ee075b347e.chunk();
      long local4_2_m799007ee075b347e = local3_1_m799007ee075b347e.toLong();
      ObjectSet<ServerPlayer> local6_3_m799007ee075b347e = this.playersPerChunk.get(local4_2_m799007ee075b347e);
      local6_3_m799007ee075b347e.remove(arg1_m799007ee075b347e);
      if (local6_3_m799007ee075b347e.isEmpty()) {
         this.playersPerChunk.remove(local4_2_m799007ee075b347e);
         this.naturalSpawnChunkCounter.update(local4_2_m799007ee075b347e, Integer.MAX_VALUE, false);
         this.playerTicketManager.update(local4_2_m799007ee075b347e, Integer.MAX_VALUE, false);
         this.tickingTicketsTracker.removeTicket(TicketType.PLAYER, local3_1_m799007ee075b347e, this.getPlayerTicketLevel(), local3_1_m799007ee075b347e);
      }
   }

   public int getNaturalSpawnChunkCount() {
      this.naturalSpawnChunkCounter.runAllUpdates();
      return this.naturalSpawnChunkCounter.chunks.size();
   }

   protected void updateChunkForced(ChunkPos arg0_m7d00dfbc81eef145, boolean arg1_m7d00dfbc81eef145) {
      Ticket<ChunkPos> local3_1_m7d00dfbc81eef145 = new Ticket<>(TicketType.FORCED, ChunkMap.FORCED_TICKET_LEVEL, arg0_m7d00dfbc81eef145);
      long local4_2_m7d00dfbc81eef145 = arg0_m7d00dfbc81eef145.toLong();
      if (arg1_m7d00dfbc81eef145) {
         this.addTicket(local4_2_m7d00dfbc81eef145, local3_1_m7d00dfbc81eef145);
         this.tickingTicketsTracker.addTicket(local4_2_m7d00dfbc81eef145, local3_1_m7d00dfbc81eef145);
      } else {
         this.removeTicket(local4_2_m7d00dfbc81eef145, local3_1_m7d00dfbc81eef145);
         this.tickingTicketsTracker.removeTicket(local4_2_m7d00dfbc81eef145, local3_1_m7d00dfbc81eef145);
      }
   }

   protected String getTicketDebugString(long arg0_m470f29fa720ecfbf) {
      SortedArraySet<Ticket<?>> local3_1_m470f29fa720ecfbf = this.tickets.get(arg0_m470f29fa720ecfbf);
      return local3_1_m470f29fa720ecfbf != null && !local3_1_m470f29fa720ecfbf.isEmpty() ? local3_1_m470f29fa720ecfbf.first().toString() : "no_ticket";
   }

   public LongSet getTickingChunks() {
      return this.tickingTicketsTracker.getTickingChunks();
   }

   @VisibleForTesting
   TickingTracker tickingTracker() {
      return this.tickingTicketsTracker;
   }

   private SortedArraySet<Ticket<?>> getTickets(long arg0_m5d0efeebd42b2091) {
      return this.tickets.computeIfAbsent(arg0_m5d0efeebd42b2091, arg0_mc07cfaf3e846401e -> SortedArraySet.create(4));
   }

   public <T> void addRegionTicket(TicketType<T> arg0_m47cd593f415249e1, ChunkPos arg1_m47cd593f415249e1, int arg2_m47cd593f415249e1, T arg3_m47cd593f415249e1) {
      Ticket<T> local5_1_m47cd593f415249e1 = new Ticket<>(
         arg0_m47cd593f415249e1, ChunkLevel.byStatus(FullChunkStatus.FULL) - arg2_m47cd593f415249e1, arg3_m47cd593f415249e1
      );
      long local6_2_m47cd593f415249e1 = arg1_m47cd593f415249e1.toLong();
      this.addTicket(local6_2_m47cd593f415249e1, local5_1_m47cd593f415249e1);
      this.tickingTicketsTracker.addTicket(local6_2_m47cd593f415249e1, local5_1_m47cd593f415249e1);
   }

   private int getPlayerTicketLevel() {
      return Math.max(0, ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING) - this.simulationDistance);
   }

   @Nullable
   protected abstract ChunkHolder getChunk(long var1);

   public <T> void addTicket(TicketType<T> arg0_m1419ac8d776ff312, ChunkPos arg1_m1419ac8d776ff312, int arg2_m1419ac8d776ff312, T arg3_m1419ac8d776ff312) {
      this.addTicket(arg1_m1419ac8d776ff312.toLong(), new Ticket<>(arg0_m1419ac8d776ff312, arg2_m1419ac8d776ff312, arg3_m1419ac8d776ff312));
   }

   public void updateSimulationDistance(int arg0_m7a3d15266fb2e7ca) {
      if (arg0_m7a3d15266fb2e7ca != this.simulationDistance) {
         this.simulationDistance = arg0_m7a3d15266fb2e7ca;
         this.tickingTicketsTracker.replacePlayerTicketsLevel(this.getPlayerTicketLevel());
      }
   }

   class ChunkTicketTracker extends ChunkTracker {
      private static final int MAX_LEVEL = ChunkLevel.MAX_LEVEL + 1;

      public int runDistanceUpdates(int arg0_m0dea02195cbb2513) {
         return this.runUpdates(arg0_m0dea02195cbb2513);
      }

      public ChunkTicketTracker() {
         super(MAX_LEVEL + 1, 16, 256);
      }

      @Override
      protected int getLevel(long arg0_m909b4c91f4ee7794) {
         if (!DistanceManager.this.isChunkToRemove(arg0_m909b4c91f4ee7794)) {
            ChunkHolder local3_1_m909b4c91f4ee7794 = DistanceManager.this.getChunk(arg0_m909b4c91f4ee7794);
            if (local3_1_m909b4c91f4ee7794 != null) {
               return local3_1_m909b4c91f4ee7794.getTicketLevel();
            }
         }

         return MAX_LEVEL;
      }

      @Override
      protected int getLevelFromSource(long arg0_m2de91e897c32a05c) {
         SortedArraySet<Ticket<?>> local3_1_m2de91e897c32a05c = DistanceManager.this.tickets.get(arg0_m2de91e897c32a05c);
         if (local3_1_m2de91e897c32a05c == null) {
            return Integer.MAX_VALUE;
         } else {
            return local3_1_m2de91e897c32a05c.isEmpty() ? Integer.MAX_VALUE : local3_1_m2de91e897c32a05c.first().getTicketLevel();
         }
      }

      @Override
      protected void setLevel(long arg0_md0481bea9f085907, int arg1_md0481bea9f085907) {
         ChunkHolder local4_1_md0481bea9f085907 = DistanceManager.this.getChunk(arg0_md0481bea9f085907);
         int local5_4_md0481bea9f085907 = local4_1_md0481bea9f085907 == null ? MAX_LEVEL : local4_1_md0481bea9f085907.getTicketLevel();
         if (local5_4_md0481bea9f085907 != arg1_md0481bea9f085907) {
            local4_1_md0481bea9f085907 = DistanceManager.this.updateChunkScheduling(
               arg0_md0481bea9f085907, arg1_md0481bea9f085907, local4_1_md0481bea9f085907, local5_4_md0481bea9f085907
            );
            if (local4_1_md0481bea9f085907 != null) {
               DistanceManager.this.chunksToUpdateFutures.add(local4_1_md0481bea9f085907);
            }
         }
      }
   }

   class FixedPlayerDistanceChunkTracker extends ChunkTracker {
      protected final Long2ByteMap chunks = new Long2ByteOpenHashMap();
      protected final int maxDistance;

      protected void onLevelChange(long arg0_m0f7a79757218e8ac, int arg1_m0f7a79757218e8ac, int arg2_m0f7a79757218e8ac) {
      }

      @Override
      protected int getLevelFromSource(long arg0_ma5a766cc32cd1285) {
         return this.havePlayer(arg0_ma5a766cc32cd1285) ? 0 : Integer.MAX_VALUE;
      }

      private void dumpChunks(String arg0_md2640da28b40d881) {
         try (FileOutputStream local2_1_md2640da28b40d881 = new FileOutputStream(new File(arg0_md2640da28b40d881))) {
            for (it.unimi.dsi.fastutil.longs.Long2ByteMap.Entry local4_3_md2640da28b40d881 : this.chunks.long2ByteEntrySet()) {
               ChunkPos local5_4_md2640da28b40d881 = new ChunkPos(local4_3_md2640da28b40d881.getLongKey());
               String local6_5_md2640da28b40d881 = Byte.toString(local4_3_md2640da28b40d881.getByteValue());
               local2_1_md2640da28b40d881.write(
                  (local5_4_md2640da28b40d881.x + "\t" + local5_4_md2640da28b40d881.z + "\t" + local6_5_md2640da28b40d881 + "\n")
                     .getBytes(StandardCharsets.UTF_8)
               );
            }
         } catch (IOException local2_15_md2640da28b40d881) {
            DistanceManager.LOGGER.error("Failed to dump chunks to {}", arg0_md2640da28b40d881, local2_15_md2640da28b40d881);
         }
      }

      private boolean havePlayer(long arg0_m88c91a974094a752) {
         ObjectSet<ServerPlayer> local3_1_m88c91a974094a752 = DistanceManager.this.playersPerChunk.get(arg0_m88c91a974094a752);
         return local3_1_m88c91a974094a752 != null && !local3_1_m88c91a974094a752.isEmpty();
      }

      @Override
      protected void setLevel(long arg0_ma202a7150f1c7fc3, int arg1_ma202a7150f1c7fc3) {
         byte local4_1_ma202a7150f1c7fc3;
         if (arg1_ma202a7150f1c7fc3 > this.maxDistance) {
            local4_1_ma202a7150f1c7fc3 = this.chunks.remove(arg0_ma202a7150f1c7fc3);
         } else {
            local4_1_ma202a7150f1c7fc3 = this.chunks.put(arg0_ma202a7150f1c7fc3, (byte)arg1_ma202a7150f1c7fc3);
         }

         this.onLevelChange(arg0_ma202a7150f1c7fc3, local4_1_ma202a7150f1c7fc3, arg1_ma202a7150f1c7fc3);
      }

      protected FixedPlayerDistanceChunkTracker(int arg1_m86bfff36507d8ddd) {
         super(arg1_m86bfff36507d8ddd + 2, 16, 256);
         this.maxDistance = arg1_m86bfff36507d8ddd;
         this.chunks.defaultReturnValue((byte)(arg1_m86bfff36507d8ddd + 2));
      }

      public void runAllUpdates() {
         this.runUpdates(Integer.MAX_VALUE);
      }

      @Override
      protected int getLevel(long arg0_mf97209b30d0627eb) {
         return this.chunks.get(arg0_mf97209b30d0627eb);
      }
   }

   class PlayerTicketTracker extends DistanceManager.FixedPlayerDistanceChunkTracker {
      private int viewDistance;
      private final Long2IntMap queueLevels = Long2IntMaps.synchronize(new Long2IntOpenHashMap());
      private final LongSet toUpdate = new LongOpenHashSet();

      @Override
      protected void onLevelChange(long arg0_ma455668afdaa79a1, int arg1_ma455668afdaa79a1, int arg2_ma455668afdaa79a1) {
         this.toUpdate.add(arg0_ma455668afdaa79a1);
      }

      protected PlayerTicketTracker(int arg1_m6fcb384d56a27b38) {
         super(arg1_m6fcb384d56a27b38);
         this.viewDistance = 0;
         this.queueLevels.defaultReturnValue(arg1_m6fcb384d56a27b38 + 2);
      }

      public void updateViewDistance(int arg0_ma59b75db16401239) {
         for (it.unimi.dsi.fastutil.longs.Long2ByteMap.Entry local3_2_ma59b75db16401239 : this.chunks.long2ByteEntrySet()) {
            byte local4_3_ma59b75db16401239 = local3_2_ma59b75db16401239.getByteValue();
            long local5_4_ma59b75db16401239 = local3_2_ma59b75db16401239.getLongKey();
            this.onLevelChange(
               local5_4_ma59b75db16401239,
               local4_3_ma59b75db16401239,
               this.haveTicketFor(local4_3_ma59b75db16401239),
               local4_3_ma59b75db16401239 <= arg0_ma59b75db16401239
            );
         }

         this.viewDistance = arg0_ma59b75db16401239;
      }

      private void onLevelChange(long arg0_mf95709cff443a829, int arg1_mf95709cff443a829, boolean arg2_mf95709cff443a829, boolean arg3_mf95709cff443a829) {
         if (arg2_mf95709cff443a829 != arg3_mf95709cff443a829) {
            Ticket<?> local6_1_mf95709cff443a829 = new Ticket<>(TicketType.PLAYER, DistanceManager.PLAYER_TICKET_LEVEL, new ChunkPos(arg0_mf95709cff443a829));
            if (arg3_mf95709cff443a829) {
               DistanceManager.this.ticketDispatcher.submit(() -> DistanceManager.this.mainThreadExecutor.execute(() -> {
                  if (this.haveTicketFor(this.getLevel(arg0_mf95709cff443a829))) {
                     DistanceManager.this.addTicket(arg0_mf95709cff443a829, local6_1_mf95709cff443a829);
                     DistanceManager.this.ticketsToRelease.add(arg0_mf95709cff443a829);
                  } else {
                     DistanceManager.this.ticketDispatcher.release(arg0_mf95709cff443a829, () -> {}, false);
                  }
               }), arg0_mf95709cff443a829, () -> arg1_mf95709cff443a829);
            } else {
               DistanceManager.this.ticketDispatcher
                  .release(
                     arg0_mf95709cff443a829,
                     () -> DistanceManager.this.mainThreadExecutor
                        .execute(() -> DistanceManager.this.removeTicket(arg0_mf95709cff443a829, local6_1_mf95709cff443a829)),
                     true
                  );
            }
         }
      }

      private boolean haveTicketFor(int arg0_mb3f12fe0ea41b9e0) {
         return arg0_mb3f12fe0ea41b9e0 <= this.viewDistance;
      }

      @Override
      public void runAllUpdates() {
         super.runAllUpdates();
         if (!this.toUpdate.isEmpty()) {
            LongIterator local1_1_mb11b7b4a7f98d32a = this.toUpdate.iterator();

            while (local1_1_mb11b7b4a7f98d32a.hasNext()) {
               long local2_2_mb11b7b4a7f98d32a = local1_1_mb11b7b4a7f98d32a.nextLong();
               int local4_3_mb11b7b4a7f98d32a = this.queueLevels.get(local2_2_mb11b7b4a7f98d32a);
               int local5_4_mb11b7b4a7f98d32a = this.getLevel(local2_2_mb11b7b4a7f98d32a);
               if (local4_3_mb11b7b4a7f98d32a != local5_4_mb11b7b4a7f98d32a) {
                  DistanceManager.this.ticketDispatcher
                     .onLevelChange(
                        new ChunkPos(local2_2_mb11b7b4a7f98d32a),
                        () -> this.queueLevels.get(local2_2_mb11b7b4a7f98d32a),
                        local5_4_mb11b7b4a7f98d32a,
                        arg1_m3e6114111c0df19f -> {
                           if (arg1_m3e6114111c0df19f >= this.queueLevels.defaultReturnValue()) {
                              this.queueLevels.remove(local2_2_mb11b7b4a7f98d32a);
                           } else {
                              this.queueLevels.put(local2_2_mb11b7b4a7f98d32a, arg1_m3e6114111c0df19f);
                           }
                        }
                     );
                  this.onLevelChange(
                     local2_2_mb11b7b4a7f98d32a,
                     local5_4_mb11b7b4a7f98d32a,
                     this.haveTicketFor(local4_3_mb11b7b4a7f98d32a),
                     this.haveTicketFor(local5_4_mb11b7b4a7f98d32a)
                  );
               }
            }

            this.toUpdate.clear();
         }
      }
   }
}
