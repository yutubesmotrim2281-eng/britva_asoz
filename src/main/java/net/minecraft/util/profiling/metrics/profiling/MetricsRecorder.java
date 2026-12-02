package net.minecraft.util.profiling.metrics.profiling;

import net.minecraft.util.profiling.ProfilerFiller;

public interface MetricsRecorder {
   void cancel();

   void end();

   void startTick();

   ProfilerFiller getProfiler();

   void endTick();

   boolean isRecording();
}
