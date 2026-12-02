package net.minecraft.client.telemetry.events;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldUnloadEvent {
   private static final int NOT_TRACKING_TIME = -1;
   private Optional<Instant> worldLoadedTime = Optional.empty();
   private long totalTicks;
   private long lastGameTime;
   private static final long LAST_GAME_TIME_RESET_SENTINEL = -1L;
   private static final long UNTRACKED_GAME_TIME_SENTINEL = -1L;

   public void send(TelemetryEventSender arg0_mf7bac9a219bb114b) {
      this.worldLoadedTime.ifPresent(arg1_m4569dca920b4e8db -> arg0_mf7bac9a219bb114b.send(TelemetryEventType.WORLD_UNLOADED, arg1_m5f6ad162117ea12b -> {
         arg1_m5f6ad162117ea12b.put(TelemetryProperty.SECONDS_SINCE_LOAD, this.getTimeInSecondsSinceLoad(arg1_m4569dca920b4e8db));
         arg1_m5f6ad162117ea12b.put(TelemetryProperty.TICKS_SINCE_LOAD, (int)this.totalTicks);
      }));
   }

   private int getTimeInSecondsSinceLoad(Instant arg0_mbebfc2671ed7ff31) {
      Duration local2_1_mbebfc2671ed7ff31 = Duration.between(arg0_mbebfc2671ed7ff31, Instant.now());
      return (int)local2_1_mbebfc2671ed7ff31.toSeconds();
   }

   public void onPlayerInfoReceived() {
      this.lastGameTime = LAST_GAME_TIME_RESET_SENTINEL;
      if (this.worldLoadedTime.isEmpty()) {
         this.worldLoadedTime = Optional.of(Instant.now());
      }
   }

   public void setTime(long arg0_me25a334408934d23) {
      if (this.lastGameTime != UNTRACKED_GAME_TIME_SENTINEL) {
         this.totalTicks = this.totalTicks + Math.max(0L, arg0_me25a334408934d23 - this.lastGameTime);
      }

      this.lastGameTime = arg0_me25a334408934d23;
   }
}
