package net.minecraft.client.telemetry.events;

import java.time.Duration;
import javax.annotation.Nullable;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldLoadTimesEvent {
   private final boolean newWorld;
   @Nullable
   private final Duration worldLoadDuration;

   public WorldLoadTimesEvent(boolean arg0_m6df01976bb82d6a1, @Nullable Duration arg1_m6df01976bb82d6a1) {
      this.worldLoadDuration = arg1_m6df01976bb82d6a1;
      this.newWorld = arg0_m6df01976bb82d6a1;
   }

   public void send(TelemetryEventSender arg0_ma8b2afdfa4609723) {
      if (this.worldLoadDuration != null) {
         arg0_ma8b2afdfa4609723.send(TelemetryEventType.WORLD_LOAD_TIMES, arg0_m89407f515afbd44b -> {
            arg0_m89407f515afbd44b.put(TelemetryProperty.WORLD_LOAD_TIME_MS, (int)this.worldLoadDuration.toMillis());
            arg0_m89407f515afbd44b.put(TelemetryProperty.NEW_WORLD, this.newWorld);
         });
      }
   }
}
