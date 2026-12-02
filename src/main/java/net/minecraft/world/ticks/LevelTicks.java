package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class LevelTicks<T> implements LevelTickAccess<T> {
   private static final Comparator<LevelChunkTicks<?>> CONTAINER_DRAIN_ORDER = (arg0_mb335daaf732b0aee, arg1_mb335daaf732b0aee) -> ScheduledTick.INTRA_TICK_DRAIN_ORDER
      .compare(arg0_mb335daaf732b0aee.peek(), arg1_mb335daaf732b0aee.peek());
   private final LongPredicate tickCheck;
   private final Long2ObjectMap<LevelChunkTicks<T>> allContainers = new Long2ObjectOpenHashMap<>();
   private final Long2LongMap nextTickForContainer = Util.make(
      new Long2LongOpenHashMap(), arg0_mc580a1a3734a22d8 -> arg0_mc580a1a3734a22d8.defaultReturnValue(Long.MAX_VALUE)
   );
   private final Queue<LevelChunkTicks<T>> containersToTick = new PriorityQueue<>(CONTAINER_DRAIN_ORDER);
   private final Queue<ScheduledTick<T>> toRunThisTick = new ArrayDeque<>();
   private final List<ScheduledTick<T>> alreadyRunThisTick = new ArrayList<>();
   private final Set<ScheduledTick<?>> toRunThisTickSet = new ObjectOpenCustomHashSet<>(ScheduledTick.UNIQUE_TICK_HASH);
   private final BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> chunkScheduleUpdater = (arg0_m9b20e38dc6ca4535, arg1_m9b20e38dc6ca4535) -> {
      if (arg1_m9b20e38dc6ca4535.equals(arg0_m9b20e38dc6ca4535.peek())) {
         this.updateContainerScheduling(arg1_m9b20e38dc6ca4535);
      }
   };

   public void clearArea(BoundingBox arg0_m46d16403011ce376) {
      Predicate<ScheduledTick<T>> local2_1_m46d16403011ce376 = arg1_mb836503210a89958 -> arg0_m46d16403011ce376.isInside(arg1_mb836503210a89958.pos());
      this.forContainersInArea(arg0_m46d16403011ce376, (arg1_m2b4e0a3cf1b1bc46, arg2_m2b4e0a3cf1b1bc46) -> {
         ScheduledTick<T> local5_1_m2b4e0a3cf1b1bc46 = arg2_m2b4e0a3cf1b1bc46.peek();
         arg2_m2b4e0a3cf1b1bc46.removeIf(local2_1_m46d16403011ce376);
         ScheduledTick<T> local6_2_m2b4e0a3cf1b1bc46 = arg2_m2b4e0a3cf1b1bc46.peek();
         if (local6_2_m2b4e0a3cf1b1bc46 != local5_1_m2b4e0a3cf1b1bc46) {
            if (local6_2_m2b4e0a3cf1b1bc46 != null) {
               this.updateContainerScheduling(local6_2_m2b4e0a3cf1b1bc46);
            } else {
               this.nextTickForContainer.remove(arg1_m2b4e0a3cf1b1bc46);
            }
         }
      });
      this.alreadyRunThisTick.removeIf(local2_1_m46d16403011ce376);
      this.toRunThisTick.removeIf(local2_1_m46d16403011ce376);
   }

   public void removeContainer(ChunkPos arg0_m92d495a7b3f144eb) {
      long local2_1_m92d495a7b3f144eb = arg0_m92d495a7b3f144eb.toLong();
      LevelChunkTicks<T> local4_2_m92d495a7b3f144eb = this.allContainers.remove(local2_1_m92d495a7b3f144eb);
      this.nextTickForContainer.remove(local2_1_m92d495a7b3f144eb);
      if (local4_2_m92d495a7b3f144eb != null) {
         local4_2_m92d495a7b3f144eb.setOnTickAdded(null);
      }
   }

   private void rescheduleLeftoverContainers() {
      for (LevelChunkTicks<T> local2_2_m70e820a60eb93705 : this.containersToTick) {
         this.updateContainerScheduling(local2_2_m70e820a60eb93705.peek());
      }
   }

   private boolean canScheduleMoreTicks(int arg0_mb98fc9bf9c37bdd7) {
      return this.toRunThisTick.size() < arg0_mb98fc9bf9c37bdd7;
   }

   private void forContainersInArea(BoundingBox arg0_mf1c9caf0be079aea, LevelTicks.PosAndContainerConsumer<T> arg1_mf1c9caf0be079aea) {
      int local3_1_mf1c9caf0be079aea = SectionPos.posToSectionCoord(arg0_mf1c9caf0be079aea.minX());
      int local4_2_mf1c9caf0be079aea = SectionPos.posToSectionCoord(arg0_mf1c9caf0be079aea.minZ());
      int local5_3_mf1c9caf0be079aea = SectionPos.posToSectionCoord(arg0_mf1c9caf0be079aea.maxX());
      int local6_4_mf1c9caf0be079aea = SectionPos.posToSectionCoord(arg0_mf1c9caf0be079aea.maxZ());

      for (int local7_5_mf1c9caf0be079aea = local3_1_mf1c9caf0be079aea; local7_5_mf1c9caf0be079aea <= local5_3_mf1c9caf0be079aea; local7_5_mf1c9caf0be079aea++) {
         for (int local8_6_mf1c9caf0be079aea = local4_2_mf1c9caf0be079aea;
            local8_6_mf1c9caf0be079aea <= local6_4_mf1c9caf0be079aea;
            local8_6_mf1c9caf0be079aea++
         ) {
            long local9_7_mf1c9caf0be079aea = ChunkPos.asLong(local7_5_mf1c9caf0be079aea, local8_6_mf1c9caf0be079aea);
            LevelChunkTicks<T> local11_8_mf1c9caf0be079aea = this.allContainers.get(local9_7_mf1c9caf0be079aea);
            if (local11_8_mf1c9caf0be079aea != null) {
               arg1_mf1c9caf0be079aea.accept(local9_7_mf1c9caf0be079aea, local11_8_mf1c9caf0be079aea);
            }
         }
      }
   }

   public void addContainer(ChunkPos arg0_m8ea73f0785ec79af, LevelChunkTicks<T> arg1_m8ea73f0785ec79af) {
      long local3_1_m8ea73f0785ec79af = arg0_m8ea73f0785ec79af.toLong();
      this.allContainers.put(local3_1_m8ea73f0785ec79af, arg1_m8ea73f0785ec79af);
      ScheduledTick<T> local5_2_m8ea73f0785ec79af = arg1_m8ea73f0785ec79af.peek();
      if (local5_2_m8ea73f0785ec79af != null) {
         this.nextTickForContainer.put(local3_1_m8ea73f0785ec79af, local5_2_m8ea73f0785ec79af.triggerTick());
      }

      arg1_m8ea73f0785ec79af.setOnTickAdded(this.chunkScheduleUpdater);
   }

   public void tick(long arg0_md0ce5d614c97c064, int arg1_md0ce5d614c97c064, BiConsumer<BlockPos, T> arg2_md0ce5d614c97c064) {
      ProfilerFiller local5_1_md0ce5d614c97c064 = Profiler.get();
      local5_1_md0ce5d614c97c064.push("collect");
      this.collectTicks(arg0_md0ce5d614c97c064, arg1_md0ce5d614c97c064, local5_1_md0ce5d614c97c064);
      local5_1_md0ce5d614c97c064.popPush("run");
      local5_1_md0ce5d614c97c064.incrementCounter("ticksToRun", this.toRunThisTick.size());
      this.runCollectedTicks(arg2_md0ce5d614c97c064);
      local5_1_md0ce5d614c97c064.popPush("cleanup");
      this.cleanupAfterTick();
      local5_1_md0ce5d614c97c064.pop();
   }

   @Override
   public int count() {
      return this.allContainers.values().stream().mapToInt(TickAccess::count).sum();
   }

   private void collectTicks(long arg0_m82878b13ae8a7c2f, int arg1_m82878b13ae8a7c2f, ProfilerFiller arg2_m82878b13ae8a7c2f) {
      this.sortContainersToTick(arg0_m82878b13ae8a7c2f);
      arg2_m82878b13ae8a7c2f.incrementCounter("containersToTick", this.containersToTick.size());
      this.drainContainers(arg0_m82878b13ae8a7c2f, arg1_m82878b13ae8a7c2f);
      this.rescheduleLeftoverContainers();
   }

   private void runCollectedTicks(BiConsumer<BlockPos, T> arg0_m31f8096e8a12e2c8) {
      while (!this.toRunThisTick.isEmpty()) {
         ScheduledTick<T> local2_1_m31f8096e8a12e2c8 = this.toRunThisTick.poll();
         if (!this.toRunThisTickSet.isEmpty()) {
            this.toRunThisTickSet.remove(local2_1_m31f8096e8a12e2c8);
         }

         this.alreadyRunThisTick.add(local2_1_m31f8096e8a12e2c8);
         arg0_m31f8096e8a12e2c8.accept(local2_1_m31f8096e8a12e2c8.pos(), local2_1_m31f8096e8a12e2c8.type());
      }
   }

   private void sortContainersToTick(long arg0_m1015809b91b22879) {
      ObjectIterator<Entry> local3_1_m1015809b91b22879 = Long2LongMaps.fastIterator(this.nextTickForContainer);

      while (local3_1_m1015809b91b22879.hasNext()) {
         Entry local4_2_m1015809b91b22879 = local3_1_m1015809b91b22879.next();
         long local5_3_m1015809b91b22879 = local4_2_m1015809b91b22879.getLongKey();
         long local7_4_m1015809b91b22879 = local4_2_m1015809b91b22879.getLongValue();
         if (local7_4_m1015809b91b22879 <= arg0_m1015809b91b22879) {
            LevelChunkTicks<T> local9_5_m1015809b91b22879 = this.allContainers.get(local5_3_m1015809b91b22879);
            if (local9_5_m1015809b91b22879 == null) {
               local3_1_m1015809b91b22879.remove();
            } else {
               ScheduledTick<T> local10_7_m1015809b91b22879 = local9_5_m1015809b91b22879.peek();
               if (local10_7_m1015809b91b22879 == null) {
                  local3_1_m1015809b91b22879.remove();
               } else if (local10_7_m1015809b91b22879.triggerTick() > arg0_m1015809b91b22879) {
                  local4_2_m1015809b91b22879.setValue(local10_7_m1015809b91b22879.triggerTick());
               } else if (this.tickCheck.test(local5_3_m1015809b91b22879)) {
                  local3_1_m1015809b91b22879.remove();
                  this.containersToTick.add(local9_5_m1015809b91b22879);
               }
            }
         }
      }
   }

   @Override
   public boolean hasScheduledTick(BlockPos arg0_m63428de6511d46b7, T arg1_m63428de6511d46b7) {
      LevelChunkTicks<T> local3_1_m63428de6511d46b7 = this.allContainers.get(ChunkPos.asLong(arg0_m63428de6511d46b7));
      return local3_1_m63428de6511d46b7 != null && local3_1_m63428de6511d46b7.hasScheduledTick(arg0_m63428de6511d46b7, arg1_m63428de6511d46b7);
   }

   private void cleanupAfterTick() {
      this.toRunThisTick.clear();
      this.containersToTick.clear();
      this.alreadyRunThisTick.clear();
      this.toRunThisTickSet.clear();
   }

   @Override
   public void schedule(ScheduledTick<T> arg0_mff1a370711540a5b) {
      long local2_1_mff1a370711540a5b = ChunkPos.asLong(arg0_mff1a370711540a5b.pos());
      LevelChunkTicks<T> local4_2_mff1a370711540a5b = this.allContainers.get(local2_1_mff1a370711540a5b);
      if (local4_2_mff1a370711540a5b == null) {
         Util.logAndPauseIfInIde("Trying to schedule tick in not loaded position " + arg0_mff1a370711540a5b.pos());
      } else {
         local4_2_mff1a370711540a5b.schedule(arg0_mff1a370711540a5b);
      }
   }

   private void calculateTickSetIfNeeded() {
      if (this.toRunThisTickSet.isEmpty() && !this.toRunThisTick.isEmpty()) {
         this.toRunThisTickSet.addAll(this.toRunThisTick);
      }
   }

   public void copyAreaFrom(LevelTicks<T> arg0_m575ad7fdda490e91, BoundingBox arg1_m575ad7fdda490e91, Vec3i arg2_m575ad7fdda490e91) {
      List<ScheduledTick<T>> local4_1_m575ad7fdda490e91 = new ArrayList<>();
      Predicate<ScheduledTick<T>> local5_2_m575ad7fdda490e91 = arg1_mf27f0b436dcfbd6a -> arg1_m575ad7fdda490e91.isInside(arg1_mf27f0b436dcfbd6a.pos());
      arg0_m575ad7fdda490e91.alreadyRunThisTick.stream().filter(local5_2_m575ad7fdda490e91).forEach(local4_1_m575ad7fdda490e91::add);
      arg0_m575ad7fdda490e91.toRunThisTick.stream().filter(local5_2_m575ad7fdda490e91).forEach(local4_1_m575ad7fdda490e91::add);
      arg0_m575ad7fdda490e91.forContainersInArea(
         arg1_m575ad7fdda490e91,
         (arg2_mf810556481d1610f, arg3_mf810556481d1610f) -> arg3_mf810556481d1610f.getAll()
            .filter(local5_2_m575ad7fdda490e91)
            .forEach(local4_1_m575ad7fdda490e91::add)
      );
      LongSummaryStatistics local6_3_m575ad7fdda490e91 = local4_1_m575ad7fdda490e91.stream().mapToLong(ScheduledTick::subTickOrder).summaryStatistics();
      long local7_4_m575ad7fdda490e91 = local6_3_m575ad7fdda490e91.getMin();
      long local9_5_m575ad7fdda490e91 = local6_3_m575ad7fdda490e91.getMax();
      local4_1_m575ad7fdda490e91.forEach(
         arg3_md505511bfb50cc38 -> this.schedule(
            new ScheduledTick<>(
               arg3_md505511bfb50cc38.type(),
               arg3_md505511bfb50cc38.pos().offset(arg2_m575ad7fdda490e91),
               arg3_md505511bfb50cc38.triggerTick(),
               arg3_md505511bfb50cc38.priority(),
               arg3_md505511bfb50cc38.subTickOrder() - local7_4_m575ad7fdda490e91 + local9_5_m575ad7fdda490e91 + 1L
            )
         )
      );
   }

   private void scheduleForThisTick(ScheduledTick<T> arg0_m35ef6116a1aeb9f9) {
      this.toRunThisTick.add(arg0_m35ef6116a1aeb9f9);
   }

   private void drainContainers(long arg0_m1a432d584b2ef379, int arg1_m1a432d584b2ef379) {
      LevelChunkTicks<T> local4_1_m1a432d584b2ef379;
      while (this.canScheduleMoreTicks(arg1_m1a432d584b2ef379) && (local4_1_m1a432d584b2ef379 = this.containersToTick.poll()) != null) {
         ScheduledTick<T> local5_2_m1a432d584b2ef379 = local4_1_m1a432d584b2ef379.poll();
         this.scheduleForThisTick(local5_2_m1a432d584b2ef379);
         this.drainFromCurrentContainer(this.containersToTick, local4_1_m1a432d584b2ef379, arg0_m1a432d584b2ef379, arg1_m1a432d584b2ef379);
         ScheduledTick<T> local6_3_m1a432d584b2ef379 = local4_1_m1a432d584b2ef379.peek();
         if (local6_3_m1a432d584b2ef379 != null) {
            if (local6_3_m1a432d584b2ef379.triggerTick() <= arg0_m1a432d584b2ef379 && this.canScheduleMoreTicks(arg1_m1a432d584b2ef379)) {
               this.containersToTick.add(local4_1_m1a432d584b2ef379);
            } else {
               this.updateContainerScheduling(local6_3_m1a432d584b2ef379);
            }
         }
      }
   }

   @Override
   public boolean willTickThisTick(BlockPos arg0_m364ec0dd6f2ee74b, T arg1_m364ec0dd6f2ee74b) {
      this.calculateTickSetIfNeeded();
      return this.toRunThisTickSet.contains(ScheduledTick.probe(arg1_m364ec0dd6f2ee74b, arg0_m364ec0dd6f2ee74b));
   }

   private void drainFromCurrentContainer(
      Queue<LevelChunkTicks<T>> arg0_md33cbfa4e5fb42a7, LevelChunkTicks<T> arg1_md33cbfa4e5fb42a7, long arg2_md33cbfa4e5fb42a7, int arg3_md33cbfa4e5fb42a7
   ) {
      if (this.canScheduleMoreTicks(arg3_md33cbfa4e5fb42a7)) {
         LevelChunkTicks<T> local6_1_md33cbfa4e5fb42a7 = arg0_md33cbfa4e5fb42a7.peek();
         ScheduledTick<T> local7_4_md33cbfa4e5fb42a7 = local6_1_md33cbfa4e5fb42a7 != null ? local6_1_md33cbfa4e5fb42a7.peek() : null;

         while (this.canScheduleMoreTicks(arg3_md33cbfa4e5fb42a7)) {
            ScheduledTick<T> local8_5_md33cbfa4e5fb42a7 = arg1_md33cbfa4e5fb42a7.peek();
            if (local8_5_md33cbfa4e5fb42a7 == null
               || local8_5_md33cbfa4e5fb42a7.triggerTick() > arg2_md33cbfa4e5fb42a7
               || local7_4_md33cbfa4e5fb42a7 != null
                  && ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(local8_5_md33cbfa4e5fb42a7, local7_4_md33cbfa4e5fb42a7) > 0) {
               break;
            }

            arg1_md33cbfa4e5fb42a7.poll();
            this.scheduleForThisTick(local8_5_md33cbfa4e5fb42a7);
         }
      }
   }

   public void copyArea(BoundingBox arg0_m822dcbc3287d436e, Vec3i arg1_m822dcbc3287d436e) {
      this.copyAreaFrom(this, arg0_m822dcbc3287d436e, arg1_m822dcbc3287d436e);
   }

   public LevelTicks(LongPredicate arg0_me9554c098f04a88e) {
      this.tickCheck = arg0_me9554c098f04a88e;
   }

   private void updateContainerScheduling(ScheduledTick<T> arg0_m0273e8fb03565002) {
      this.nextTickForContainer.put(ChunkPos.asLong(arg0_m0273e8fb03565002.pos()), arg0_m0273e8fb03565002.triggerTick());
   }

   @FunctionalInterface
   interface PosAndContainerConsumer<T> {
      void accept(long var1, LevelChunkTicks<T> var3);
   }
}
