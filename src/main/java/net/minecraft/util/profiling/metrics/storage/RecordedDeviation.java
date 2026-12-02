package net.minecraft.util.profiling.metrics.storage;

import java.time.Instant;
import net.minecraft.util.profiling.ProfileResults;

public final class RecordedDeviation {
   public final Instant timestamp;
   public final int tick;
   public final ProfileResults profilerResultAtTick;

   public RecordedDeviation(Instant arg0_ma91faf0130092e92, int arg1_ma91faf0130092e92, ProfileResults arg2_ma91faf0130092e92) {
      this.timestamp = arg0_ma91faf0130092e92;
      this.tick = arg1_ma91faf0130092e92;
      this.profilerResultAtTick = arg2_ma91faf0130092e92;
   }
}
