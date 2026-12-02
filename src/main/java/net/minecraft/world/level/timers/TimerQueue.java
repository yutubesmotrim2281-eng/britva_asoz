package net.minecraft.world.level.timers;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.google.common.primitives.UnsignedLong;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.slf4j.Logger;

public class TimerQueue<T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String CALLBACK_DATA_TAG = "Callback";
   private static final String TIMER_NAME_TAG = "Name";
   private static final String TIMER_TRIGGER_TIME_TAG = "TriggerTime";
   private final TimerCallbacks<T> callbacksRegistry;
   private final Queue<TimerQueue.Event<T>> queue = new PriorityQueue<>(createComparator());
   private UnsignedLong sequentialId = UnsignedLong.ZERO;
   private final Table<String, Long, TimerQueue.Event<T>> events = HashBasedTable.create();

   public void tick(T arg0_m7c79f2957f8a2d4c, long arg1_m7c79f2957f8a2d4c) {
      while (true) {
         TimerQueue.Event<T> local4_1_m7c79f2957f8a2d4c = this.queue.peek();
         if (local4_1_m7c79f2957f8a2d4c == null || local4_1_m7c79f2957f8a2d4c.triggerTime > arg1_m7c79f2957f8a2d4c) {
            return;
         }

         this.queue.remove();
         this.events.remove(local4_1_m7c79f2957f8a2d4c.id, arg1_m7c79f2957f8a2d4c);
         local4_1_m7c79f2957f8a2d4c.callback.handle(arg0_m7c79f2957f8a2d4c, this, arg1_m7c79f2957f8a2d4c);
      }
   }

   public ListTag store() {
      ListTag local1_1_m237036753cdf1609 = new ListTag();
      this.queue.stream().sorted(createComparator()).map(this::storeEvent).forEach(local1_1_m237036753cdf1609::add);
      return local1_1_m237036753cdf1609;
   }

   public Set<String> getEventsIds() {
      return Collections.unmodifiableSet(this.events.rowKeySet());
   }

   public TimerQueue(TimerCallbacks<T> arg0_md08bfe2c2eb51307, Stream<? extends Dynamic<?>> arg1_md08bfe2c2eb51307) {
      this(arg0_md08bfe2c2eb51307);
      this.queue.clear();
      this.events.clear();
      this.sequentialId = UnsignedLong.ZERO;
      arg1_md08bfe2c2eb51307.forEach(arg0_me9cf5493c9b126ed -> {
         Tag local2_1_me9cf5493c9b126ed = arg0_me9cf5493c9b126ed.convert(NbtOps.INSTANCE).getValue();
         if (local2_1_me9cf5493c9b126ed instanceof CompoundTag local3_2_me9cf5493c9b126ed) {
            this.loadEvent(local3_2_me9cf5493c9b126ed);
         } else {
            LOGGER.warn("Invalid format of events: {}", local2_1_me9cf5493c9b126ed);
         }
      });
   }

   private static <T> Comparator<TimerQueue.Event<T>> createComparator() {
      return Comparator.<TimerQueue.Event<T>>comparingLong(arg0_m12613ff530ec7f94 -> arg0_m12613ff530ec7f94.triggerTime)
         .thenComparing(arg0_m935e6fee2c50ffe6 -> arg0_m935e6fee2c50ffe6.sequentialId);
   }

   public TimerQueue(TimerCallbacks<T> arg0_m47f60241726596b5) {
      this.callbacksRegistry = arg0_m47f60241726596b5;
   }

   public void schedule(String arg0_m61580befececdd64, long arg1_m61580befececdd64, TimerCallback<T> arg2_m61580befececdd64) {
      if (!this.events.contains(arg0_m61580befececdd64, arg1_m61580befececdd64)) {
         this.sequentialId = this.sequentialId.plus(UnsignedLong.ONE);
         TimerQueue.Event<T> local5_1_m61580befececdd64 = new TimerQueue.Event<>(
            arg1_m61580befececdd64, this.sequentialId, arg0_m61580befececdd64, arg2_m61580befececdd64
         );
         this.events.put(arg0_m61580befececdd64, arg1_m61580befececdd64, local5_1_m61580befececdd64);
         this.queue.add(local5_1_m61580befececdd64);
      }
   }

   private CompoundTag storeEvent(TimerQueue.Event<T> arg0_m2a5825e152976757) {
      CompoundTag local2_1_m2a5825e152976757 = new CompoundTag();
      local2_1_m2a5825e152976757.putString("Name", arg0_m2a5825e152976757.id);
      local2_1_m2a5825e152976757.putLong("TriggerTime", arg0_m2a5825e152976757.triggerTime);
      local2_1_m2a5825e152976757.put("Callback", this.callbacksRegistry.serialize(arg0_m2a5825e152976757.callback));
      return local2_1_m2a5825e152976757;
   }

   private void loadEvent(CompoundTag arg0_md8869fbb4c1eb673) {
      CompoundTag local2_1_md8869fbb4c1eb673 = arg0_md8869fbb4c1eb673.getCompound("Callback");
      TimerCallback<T> local3_2_md8869fbb4c1eb673 = this.callbacksRegistry.deserialize(local2_1_md8869fbb4c1eb673);
      if (local3_2_md8869fbb4c1eb673 != null) {
         String local4_3_md8869fbb4c1eb673 = arg0_md8869fbb4c1eb673.getString("Name");
         long local5_4_md8869fbb4c1eb673 = arg0_md8869fbb4c1eb673.getLong("TriggerTime");
         this.schedule(local4_3_md8869fbb4c1eb673, local5_4_md8869fbb4c1eb673, local3_2_md8869fbb4c1eb673);
      }
   }

   public int remove(String arg0_m307ea547f4fa73f0) {
      Collection<TimerQueue.Event<T>> local2_1_m307ea547f4fa73f0 = this.events.row(arg0_m307ea547f4fa73f0).values();
      local2_1_m307ea547f4fa73f0.forEach(this.queue::remove);
      int local3_2_m307ea547f4fa73f0 = local2_1_m307ea547f4fa73f0.size();
      local2_1_m307ea547f4fa73f0.clear();
      return local3_2_m307ea547f4fa73f0;
   }

   public static class Event<T> {
      public final long triggerTime;
      public final UnsignedLong sequentialId;
      public final String id;
      public final TimerCallback<T> callback;

      Event(long arg0_mbc8af64236f910cf, UnsignedLong arg1_mbc8af64236f910cf, String arg2_mbc8af64236f910cf, TimerCallback<T> arg3_mbc8af64236f910cf) {
         this.triggerTime = arg0_mbc8af64236f910cf;
         this.sequentialId = arg1_mbc8af64236f910cf;
         this.id = arg2_mbc8af64236f910cf;
         this.callback = arg3_mbc8af64236f910cf;
      }
   }
}
