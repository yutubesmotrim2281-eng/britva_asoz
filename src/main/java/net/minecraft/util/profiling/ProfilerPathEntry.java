package net.minecraft.util.profiling;

import it.unimi.dsi.fastutil.objects.Object2LongMap;

public interface ProfilerPathEntry {
   long getMaxDuration();

   long getDuration();

   Object2LongMap<String> getCounters();

   long getCount();
}
