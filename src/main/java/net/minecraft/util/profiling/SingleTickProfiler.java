package net.minecraft.util.profiling;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.function.LongSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import org.slf4j.Logger;

public class SingleTickProfiler {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final LongSupplier realTime;
   private final long saveThreshold;
   private int tick;
   private final File location;
   private ProfileCollector profiler = InactiveProfiler.INSTANCE;

   @Nullable
   public static SingleTickProfiler createTickProfiler(String arg0_m99733c6d3d73e1ee) {
      return null;
   }

   public ProfilerFiller startTick() {
      this.profiler = new ActiveProfiler(this.realTime, () -> this.tick, false);
      this.tick++;
      return this.profiler;
   }

   public static ProfilerFiller decorateFiller(ProfilerFiller arg0_m37a9e64166c0db9e, @Nullable SingleTickProfiler arg1_m37a9e64166c0db9e) {
      return arg1_m37a9e64166c0db9e != null ? ProfilerFiller.combine(arg1_m37a9e64166c0db9e.startTick(), arg0_m37a9e64166c0db9e) : arg0_m37a9e64166c0db9e;
   }

   public SingleTickProfiler(LongSupplier arg0_mdf6e3bf3dfe7a5ac, String arg1_mdf6e3bf3dfe7a5ac, long arg2_mdf6e3bf3dfe7a5ac) {
      this.realTime = arg0_mdf6e3bf3dfe7a5ac;
      this.location = new File("debug", arg1_mdf6e3bf3dfe7a5ac);
      this.saveThreshold = arg2_mdf6e3bf3dfe7a5ac;
   }

   public void endTick() {
      if (this.profiler != InactiveProfiler.INSTANCE) {
         ProfileResults local1_1_m1d675b32cff38960 = this.profiler.getResults();
         this.profiler = InactiveProfiler.INSTANCE;
         if (local1_1_m1d675b32cff38960.getNanoDuration() >= this.saveThreshold) {
            File local2_2_m1d675b32cff38960 = new File(this.location, "tick-results-" + Util.getFilenameFormattedDateTime() + ".txt");
            local1_1_m1d675b32cff38960.saveResults(local2_2_m1d675b32cff38960.toPath());
            LOGGER.info("Recorded long tick -- wrote info to: {}", local2_2_m1d675b32cff38960.getAbsolutePath());
         }
      }
   }
}
