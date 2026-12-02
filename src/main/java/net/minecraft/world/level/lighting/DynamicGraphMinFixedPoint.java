package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.function.LongPredicate;
import net.minecraft.util.Mth;

public abstract class DynamicGraphMinFixedPoint {
   public static final long SOURCE = Long.MAX_VALUE;
   private static final int NO_COMPUTED_LEVEL = 255;
   protected final int levelCount;
   private final LeveledPriorityQueue priorityQueue;
   private final Long2ByteMap computedLevels;
   private volatile boolean hasWork;

   private int calculatePriority(int arg0_ma48f1afa0c90f758, int arg1_ma48f1afa0c90f758) {
      return Math.min(Math.min(arg0_ma48f1afa0c90f758, arg1_ma48f1afa0c90f758), this.levelCount - 1);
   }

   protected DynamicGraphMinFixedPoint(int arg0_m8b55263255eee2f0, int arg1_m8b55263255eee2f0, final int arg2_m8b55263255eee2f0) {
      if (arg0_m8b55263255eee2f0 >= 254) {
         throw new IllegalArgumentException("Level count must be < 254.");
      }

      this.levelCount = arg0_m8b55263255eee2f0;
      this.priorityQueue = new LeveledPriorityQueue(arg0_m8b55263255eee2f0, arg1_m8b55263255eee2f0);
      this.computedLevels = new Long2ByteOpenHashMap(arg2_m8b55263255eee2f0, 0.5F) {
         @Override
         protected void rehash(int arg0_mc7d5fac2db5aa856) {
            if (arg0_mc7d5fac2db5aa856 > arg2_m8b55263255eee2f0) {
               super.rehash(arg0_mc7d5fac2db5aa856);
            }
         }
      };
      this.computedLevels.defaultReturnValue((byte)-1);
   }

   protected boolean isSource(long arg0_m3c45c65942c6f26d) {
      return arg0_m3c45c65942c6f26d == Long.MAX_VALUE;
   }

   protected abstract void setLevel(long var1, int var3);

   protected abstract void checkNeighborsAfterUpdate(long var1, int var3, boolean var4);

   public void removeIf(LongPredicate arg0_m6b509b8815d26092) {
      LongList local2_1_m6b509b8815d26092 = new LongArrayList();
      this.computedLevels.keySet().forEach(arg2_mc1ec6b64ecebddfe -> {
         if (arg0_m6b509b8815d26092.test(arg2_mc1ec6b64ecebddfe)) {
            local2_1_m6b509b8815d26092.add(arg2_mc1ec6b64ecebddfe);
         }
      });
      local2_1_m6b509b8815d26092.forEach(this::removeFromQueue);
   }

   protected abstract int getLevel(long var1);

   protected final void checkNeighbor(long arg0_mc8a9b704494d7451, long arg1_mc8a9b704494d7451, int arg2_mc8a9b704494d7451, boolean arg3_mc8a9b704494d7451) {
      int local7_1_mc8a9b704494d7451 = this.computedLevels.get(arg1_mc8a9b704494d7451) & 255;
      int local8_2_mc8a9b704494d7451 = Mth.clamp(
         this.computeLevelFromNeighbor(arg0_mc8a9b704494d7451, arg1_mc8a9b704494d7451, arg2_mc8a9b704494d7451), 0, this.levelCount - 1
      );
      if (arg3_mc8a9b704494d7451) {
         this.checkEdge(
            arg0_mc8a9b704494d7451,
            arg1_mc8a9b704494d7451,
            local8_2_mc8a9b704494d7451,
            this.getLevel(arg1_mc8a9b704494d7451),
            local7_1_mc8a9b704494d7451,
            arg3_mc8a9b704494d7451
         );
      } else {
         boolean local9_6_mc8a9b704494d7451 = local7_1_mc8a9b704494d7451 == 255;
         int local10_7_mc8a9b704494d7451;
         if (local9_6_mc8a9b704494d7451) {
            local10_7_mc8a9b704494d7451 = Mth.clamp(this.getLevel(arg1_mc8a9b704494d7451), 0, this.levelCount - 1);
         } else {
            local10_7_mc8a9b704494d7451 = local7_1_mc8a9b704494d7451;
         }

         if (local8_2_mc8a9b704494d7451 == local10_7_mc8a9b704494d7451) {
            this.checkEdge(
               arg0_mc8a9b704494d7451,
               arg1_mc8a9b704494d7451,
               this.levelCount - 1,
               local9_6_mc8a9b704494d7451 ? local10_7_mc8a9b704494d7451 : this.getLevel(arg1_mc8a9b704494d7451),
               local7_1_mc8a9b704494d7451,
               arg3_mc8a9b704494d7451
            );
         }
      }
   }

   private void checkEdge(
      long arg0_m23cb5fb661a167ee,
      long arg1_m23cb5fb661a167ee,
      int arg2_m23cb5fb661a167ee,
      int arg3_m23cb5fb661a167ee,
      int arg4_m23cb5fb661a167ee,
      boolean arg5_m23cb5fb661a167ee
   ) {
      if (!this.isSource(arg1_m23cb5fb661a167ee)) {
         arg2_m23cb5fb661a167ee = Mth.clamp(arg2_m23cb5fb661a167ee, 0, this.levelCount - 1);
         arg3_m23cb5fb661a167ee = Mth.clamp(arg3_m23cb5fb661a167ee, 0, this.levelCount - 1);
         boolean local9_3_m23cb5fb661a167ee = arg4_m23cb5fb661a167ee == 255;
         if (local9_3_m23cb5fb661a167ee) {
            arg4_m23cb5fb661a167ee = arg3_m23cb5fb661a167ee;
         }

         int local10_5_m23cb5fb661a167ee;
         if (arg5_m23cb5fb661a167ee) {
            local10_5_m23cb5fb661a167ee = Math.min(arg4_m23cb5fb661a167ee, arg2_m23cb5fb661a167ee);
         } else {
            local10_5_m23cb5fb661a167ee = Mth.clamp(
               this.getComputedLevel(arg1_m23cb5fb661a167ee, arg0_m23cb5fb661a167ee, arg2_m23cb5fb661a167ee), 0, this.levelCount - 1
            );
         }

         int local11_8_m23cb5fb661a167ee = this.calculatePriority(arg3_m23cb5fb661a167ee, arg4_m23cb5fb661a167ee);
         if (arg3_m23cb5fb661a167ee != local10_5_m23cb5fb661a167ee) {
            int local12_9_m23cb5fb661a167ee = this.calculatePriority(arg3_m23cb5fb661a167ee, local10_5_m23cb5fb661a167ee);
            if (local11_8_m23cb5fb661a167ee != local12_9_m23cb5fb661a167ee && !local9_3_m23cb5fb661a167ee) {
               this.priorityQueue.dequeue(arg1_m23cb5fb661a167ee, local11_8_m23cb5fb661a167ee, local12_9_m23cb5fb661a167ee);
            }

            this.priorityQueue.enqueue(arg1_m23cb5fb661a167ee, local12_9_m23cb5fb661a167ee);
            this.computedLevels.put(arg1_m23cb5fb661a167ee, (byte)local10_5_m23cb5fb661a167ee);
         } else if (!local9_3_m23cb5fb661a167ee) {
            this.priorityQueue.dequeue(arg1_m23cb5fb661a167ee, local11_8_m23cb5fb661a167ee, this.levelCount);
            this.computedLevels.remove(arg1_m23cb5fb661a167ee);
         }
      }
   }

   protected void checkEdge(long arg0_m460f3cf966140cff, long arg1_m460f3cf966140cff, int arg2_m460f3cf966140cff, boolean arg3_m460f3cf966140cff) {
      this.checkEdge(
         arg0_m460f3cf966140cff,
         arg1_m460f3cf966140cff,
         arg2_m460f3cf966140cff,
         this.getLevel(arg1_m460f3cf966140cff),
         this.computedLevels.get(arg1_m460f3cf966140cff) & 255,
         arg3_m460f3cf966140cff
      );
      this.hasWork = !this.priorityQueue.isEmpty();
   }

   protected void checkNode(long arg0_me9dc87b655bf0d15) {
      this.checkEdge(arg0_me9dc87b655bf0d15, arg0_me9dc87b655bf0d15, this.levelCount - 1, false);
   }

   protected abstract int getComputedLevel(long var1, long var3, int var5);

   protected abstract int computeLevelFromNeighbor(long var1, long var3, int var5);

   protected void removeFromQueue(long arg0_meb0551ac3e71889c) {
      int local3_1_meb0551ac3e71889c = this.computedLevels.remove(arg0_meb0551ac3e71889c) & 255;
      if (local3_1_meb0551ac3e71889c != 255) {
         int local4_2_meb0551ac3e71889c = this.getLevel(arg0_meb0551ac3e71889c);
         int local5_3_meb0551ac3e71889c = this.calculatePriority(local4_2_meb0551ac3e71889c, local3_1_meb0551ac3e71889c);
         this.priorityQueue.dequeue(arg0_meb0551ac3e71889c, local5_3_meb0551ac3e71889c, this.levelCount);
         this.hasWork = !this.priorityQueue.isEmpty();
      }
   }

   public int getQueueSize() {
      return this.computedLevels.size();
   }

   protected final boolean hasWork() {
      return this.hasWork;
   }

   protected final int runUpdates(int arg0_m519777bfb46cb7d5) {
      if (this.priorityQueue.isEmpty()) {
         return arg0_m519777bfb46cb7d5;
      }

      while (!this.priorityQueue.isEmpty() && arg0_m519777bfb46cb7d5 > 0) {
         arg0_m519777bfb46cb7d5--;
         long local2_2_m519777bfb46cb7d5 = this.priorityQueue.removeFirstLong();
         int local4_3_m519777bfb46cb7d5 = Mth.clamp(this.getLevel(local2_2_m519777bfb46cb7d5), 0, this.levelCount - 1);
         int local5_4_m519777bfb46cb7d5 = this.computedLevels.remove(local2_2_m519777bfb46cb7d5) & 255;
         if (local5_4_m519777bfb46cb7d5 < local4_3_m519777bfb46cb7d5) {
            this.setLevel(local2_2_m519777bfb46cb7d5, local5_4_m519777bfb46cb7d5);
            this.checkNeighborsAfterUpdate(local2_2_m519777bfb46cb7d5, local5_4_m519777bfb46cb7d5, true);
         } else if (local5_4_m519777bfb46cb7d5 > local4_3_m519777bfb46cb7d5) {
            this.setLevel(local2_2_m519777bfb46cb7d5, this.levelCount - 1);
            if (local5_4_m519777bfb46cb7d5 != this.levelCount - 1) {
               this.priorityQueue.enqueue(local2_2_m519777bfb46cb7d5, this.calculatePriority(this.levelCount - 1, local5_4_m519777bfb46cb7d5));
               this.computedLevels.put(local2_2_m519777bfb46cb7d5, (byte)local5_4_m519777bfb46cb7d5);
            }

            this.checkNeighborsAfterUpdate(local2_2_m519777bfb46cb7d5, local4_3_m519777bfb46cb7d5, false);
         }
      }

      this.hasWork = !this.priorityQueue.isEmpty();
      return arg0_m519777bfb46cb7d5;
   }
}
