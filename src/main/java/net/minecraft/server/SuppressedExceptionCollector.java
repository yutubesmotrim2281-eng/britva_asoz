package net.minecraft.server;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Queue;
import net.minecraft.util.ArrayListDeque;

public class SuppressedExceptionCollector {
   private static final int LATEST_ENTRY_COUNT = 8;
   private final Queue<SuppressedExceptionCollector.LongEntry> latestEntries = new ArrayListDeque<>();
   private final Object2IntLinkedOpenHashMap<SuppressedExceptionCollector.ShortEntry> entryCounts = new Object2IntLinkedOpenHashMap<>();

   public synchronized String dump() {
      long local1_1_mea5bd75a7d75f038 = currentTimeMs();
      StringBuilder local3_2_mea5bd75a7d75f038 = new StringBuilder();
      if (!this.latestEntries.isEmpty()) {
         local3_2_mea5bd75a7d75f038.append("\n\t\tLatest entries:\n");

         for (SuppressedExceptionCollector.LongEntry local5_4_mea5bd75a7d75f038 : this.latestEntries) {
            local3_2_mea5bd75a7d75f038.append("\t\t\t")
               .append(local5_4_mea5bd75a7d75f038.location)
               .append(":")
               .append(local5_4_mea5bd75a7d75f038.cls)
               .append(": ")
               .append(local5_4_mea5bd75a7d75f038.message)
               .append(" (")
               .append(local1_1_mea5bd75a7d75f038 - local5_4_mea5bd75a7d75f038.timestampMs)
               .append("ms ago)")
               .append("\n");
         }
      }

      if (!this.entryCounts.isEmpty()) {
         if (local3_2_mea5bd75a7d75f038.isEmpty()) {
            local3_2_mea5bd75a7d75f038.append("\n");
         }

         local3_2_mea5bd75a7d75f038.append("\t\tEntry counts:\n");

         for (Entry<SuppressedExceptionCollector.ShortEntry> local5_9_mea5bd75a7d75f038 : Object2IntMaps.fastIterable(this.entryCounts)) {
            local3_2_mea5bd75a7d75f038.append("\t\t\t")
               .append(local5_9_mea5bd75a7d75f038.getKey().location)
               .append(":")
               .append(local5_9_mea5bd75a7d75f038.getKey().cls)
               .append(" x ")
               .append(local5_9_mea5bd75a7d75f038.getIntValue())
               .append("\n");
         }
      }

      return local3_2_mea5bd75a7d75f038.isEmpty() ? "~~NONE~~" : local3_2_mea5bd75a7d75f038.toString();
   }

   private static long currentTimeMs() {
      return System.currentTimeMillis();
   }

   public synchronized void addEntry(String arg0_m3d78554e5bd90649, Throwable arg1_m3d78554e5bd90649) {
      long local3_1_m3d78554e5bd90649 = currentTimeMs();
      String local5_2_m3d78554e5bd90649 = arg1_m3d78554e5bd90649.getMessage();
      this.latestEntries
         .add(
            new SuppressedExceptionCollector.LongEntry(
               local3_1_m3d78554e5bd90649, arg0_m3d78554e5bd90649, (Class<? extends Throwable>)arg1_m3d78554e5bd90649.getClass(), local5_2_m3d78554e5bd90649
            )
         );

      while (this.latestEntries.size() > 8) {
         this.latestEntries.remove();
      }

      SuppressedExceptionCollector.ShortEntry local6_5_m3d78554e5bd90649 = new SuppressedExceptionCollector.ShortEntry(
         arg0_m3d78554e5bd90649, (Class<? extends Throwable>)arg1_m3d78554e5bd90649.getClass()
      );
      int local7_6_m3d78554e5bd90649 = this.entryCounts.getInt(local6_5_m3d78554e5bd90649);
      this.entryCounts.putAndMoveToFirst(local6_5_m3d78554e5bd90649, local7_6_m3d78554e5bd90649 + 1);
   }

   record LongEntry(long timestampMs, String location, Class<? extends Throwable> cls, String message) {
   }

   record ShortEntry(String location, Class<? extends Throwable> cls) {
   }
}
