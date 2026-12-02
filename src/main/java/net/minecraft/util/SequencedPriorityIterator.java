package net.minecraft.util;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.util.Deque;
import javax.annotation.Nullable;

public final class SequencedPriorityIterator<T> extends AbstractIterator<T> {
   private static final int MIN_PRIO = Integer.MIN_VALUE;
   @Nullable
   private Deque<T> highestPrioQueue = null;
   private int highestPrio = Integer.MIN_VALUE;
   private final Int2ObjectMap<Deque<T>> queuesByPriority = new Int2ObjectOpenHashMap<>();

   public void add(T arg0_me9bdbfb5db9bf0a5, int arg1_me9bdbfb5db9bf0a5) {
      if (arg1_me9bdbfb5db9bf0a5 == this.highestPrio && this.highestPrioQueue != null) {
         this.highestPrioQueue.addLast(arg0_me9bdbfb5db9bf0a5);
      } else {
         Deque<T> local3_2_me9bdbfb5db9bf0a5 = this.queuesByPriority.computeIfAbsent(arg1_me9bdbfb5db9bf0a5, arg0_m390abd8973cf4255 -> Queues.newArrayDeque());
         local3_2_me9bdbfb5db9bf0a5.addLast(arg0_me9bdbfb5db9bf0a5);
         if (arg1_me9bdbfb5db9bf0a5 >= this.highestPrio) {
            this.highestPrioQueue = local3_2_me9bdbfb5db9bf0a5;
            this.highestPrio = arg1_me9bdbfb5db9bf0a5;
         }
      }
   }

   private void switchCacheToNextHighestPrioQueue() {
      int local1_1_m2d9bc6a1ebddc891 = Integer.MIN_VALUE;
      Deque<T> local2_2_m2d9bc6a1ebddc891 = null;

      for (Entry<Deque<T>> local4_4_m2d9bc6a1ebddc891 : Int2ObjectMaps.fastIterable(this.queuesByPriority)) {
         Deque<T> local5_5_m2d9bc6a1ebddc891 = local4_4_m2d9bc6a1ebddc891.getValue();
         int local6_6_m2d9bc6a1ebddc891 = local4_4_m2d9bc6a1ebddc891.getIntKey();
         if (local6_6_m2d9bc6a1ebddc891 > local1_1_m2d9bc6a1ebddc891 && !local5_5_m2d9bc6a1ebddc891.isEmpty()) {
            local1_1_m2d9bc6a1ebddc891 = local6_6_m2d9bc6a1ebddc891;
            local2_2_m2d9bc6a1ebddc891 = local5_5_m2d9bc6a1ebddc891;
            if (local6_6_m2d9bc6a1ebddc891 == this.highestPrio - 1) {
               break;
            }
         }
      }

      this.highestPrio = local1_1_m2d9bc6a1ebddc891;
      this.highestPrioQueue = local2_2_m2d9bc6a1ebddc891;
   }

   @Nullable
   @Override
   protected T computeNext() {
      if (this.highestPrioQueue == null) {
         return this.endOfData();
      }

      T local1_2_mbe7a4b70c3f843c7 = this.highestPrioQueue.removeFirst();
      if (local1_2_mbe7a4b70c3f843c7 == null) {
         return this.endOfData();
      }

      if (this.highestPrioQueue.isEmpty()) {
         this.switchCacheToNextHighestPrioQueue();
      }

      return local1_2_mbe7a4b70c3f843c7;
   }
}
