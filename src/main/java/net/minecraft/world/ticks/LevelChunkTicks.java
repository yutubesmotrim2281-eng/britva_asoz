package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;

public class LevelChunkTicks<T> implements SerializableTickContainer<T>, TickContainerAccess<T> {
   private final Queue<ScheduledTick<T>> tickQueue = new PriorityQueue<>(ScheduledTick.DRAIN_ORDER);
   @Nullable
   private List<SavedTick<T>> pendingTicks;
   private final Set<ScheduledTick<?>> ticksPerPosition = new ObjectOpenCustomHashSet<>(ScheduledTick.UNIQUE_TICK_HASH);
   @Nullable
   private BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> onTickAdded;

   @Override
   public boolean hasScheduledTick(BlockPos arg0_m2774c66fb0a6ae4d, T arg1_m2774c66fb0a6ae4d) {
      return this.ticksPerPosition.contains(ScheduledTick.probe(arg1_m2774c66fb0a6ae4d, arg0_m2774c66fb0a6ae4d));
   }

   public LevelChunkTicks() {
   }

   public Stream<ScheduledTick<T>> getAll() {
      return this.tickQueue.stream();
   }

   @Nullable
   public ScheduledTick<T> peek() {
      return this.tickQueue.peek();
   }

   @Override
   public int count() {
      return this.tickQueue.size() + (this.pendingTicks != null ? this.pendingTicks.size() : 0);
   }

   public void removeIf(Predicate<ScheduledTick<T>> arg0_m2378635546b26c4e) {
      Iterator<ScheduledTick<T>> local2_1_m2378635546b26c4e = this.tickQueue.iterator();

      while (local2_1_m2378635546b26c4e.hasNext()) {
         ScheduledTick<T> local3_2_m2378635546b26c4e = local2_1_m2378635546b26c4e.next();
         if (arg0_m2378635546b26c4e.test(local3_2_m2378635546b26c4e)) {
            local2_1_m2378635546b26c4e.remove();
            this.ticksPerPosition.remove(local3_2_m2378635546b26c4e);
         }
      }
   }

   public ListTag save(long arg0_m7cb2841ada9015b3, Function<T, String> arg1_m7cb2841ada9015b3) {
      ListTag local4_1_m7cb2841ada9015b3 = new ListTag();

      for (SavedTick<T> local6_3_m7cb2841ada9015b3 : this.pack(arg0_m7cb2841ada9015b3)) {
         local4_1_m7cb2841ada9015b3.add(local6_3_m7cb2841ada9015b3.save(arg1_m7cb2841ada9015b3));
      }

      return local4_1_m7cb2841ada9015b3;
   }

   public void setOnTickAdded(@Nullable BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> arg0_mc7d57ac79a9ea463) {
      this.onTickAdded = arg0_mc7d57ac79a9ea463;
   }

   private void scheduleUnchecked(ScheduledTick<T> arg0_m1d05369c69ac3980) {
      this.tickQueue.add(arg0_m1d05369c69ac3980);
      if (this.onTickAdded != null) {
         this.onTickAdded.accept(this, arg0_m1d05369c69ac3980);
      }
   }

   @Nullable
   public ScheduledTick<T> poll() {
      ScheduledTick<T> local1_1_m792f1143cf08b0e3 = this.tickQueue.poll();
      if (local1_1_m792f1143cf08b0e3 != null) {
         this.ticksPerPosition.remove(local1_1_m792f1143cf08b0e3);
      }

      return local1_1_m792f1143cf08b0e3;
   }

   public void unpack(long arg0_m08d6d3367e288c8c) {
      if (this.pendingTicks != null) {
         int local3_1_m08d6d3367e288c8c = -this.pendingTicks.size();

         for (SavedTick<T> local5_3_m08d6d3367e288c8c : this.pendingTicks) {
            this.scheduleUnchecked(local5_3_m08d6d3367e288c8c.unpack(arg0_m08d6d3367e288c8c, local3_1_m08d6d3367e288c8c++));
         }
      }

      this.pendingTicks = null;
   }

   @Override
   public void schedule(ScheduledTick<T> arg0_m19e85e74dbaa0fd3) {
      if (this.ticksPerPosition.add(arg0_m19e85e74dbaa0fd3)) {
         this.scheduleUnchecked(arg0_m19e85e74dbaa0fd3);
      }
   }

   @Override
   public List<SavedTick<T>> pack(long arg0_m6f09eb56da49906a) {
      List<SavedTick<T>> local3_1_m6f09eb56da49906a = new ArrayList<>(this.tickQueue.size());
      if (this.pendingTicks != null) {
         local3_1_m6f09eb56da49906a.addAll(this.pendingTicks);
      }

      for (ScheduledTick<T> local5_4_m6f09eb56da49906a : this.tickQueue) {
         local3_1_m6f09eb56da49906a.add(local5_4_m6f09eb56da49906a.toSavedTick(arg0_m6f09eb56da49906a));
      }

      return local3_1_m6f09eb56da49906a;
   }

   public LevelChunkTicks(List<SavedTick<T>> arg0_m96f3169e4599f203) {
      this.pendingTicks = arg0_m96f3169e4599f203;

      for (SavedTick<T> local3_2_m96f3169e4599f203 : arg0_m96f3169e4599f203) {
         this.ticksPerPosition.add(ScheduledTick.probe(local3_2_m96f3169e4599f203.type(), local3_2_m96f3169e4599f203.pos()));
      }
   }

   public static <T> LevelChunkTicks<T> load(
      ListTag arg0_m31beb887425739fc, Function<String, Optional<T>> arg1_m31beb887425739fc, ChunkPos arg2_m31beb887425739fc
   ) {
      return new LevelChunkTicks<>(SavedTick.loadTickList(arg0_m31beb887425739fc, arg1_m31beb887425739fc, arg2_m31beb887425739fc));
   }
}
