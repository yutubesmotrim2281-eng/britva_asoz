package net.minecraft.client.telemetry.events;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class GameLoadTimesEvent {
   public static final GameLoadTimesEvent INSTANCE = new GameLoadTimesEvent(Ticker.systemTicker());
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Ticker timeSource;
   private final Map<TelemetryProperty<GameLoadTimesEvent.Measurement>, Stopwatch> measurements = new HashMap<>();
   private OptionalLong bootstrapTime = OptionalLong.empty();
   private static final String STEP_NOT_STARTED_MESSAGE = "Attempted to end step for {} before starting it";
   private static final String ONGOING_MEASUREMENT_DISCARDED_MESSAGE = "Measurement {} was discarded since it was still ongoing when the event {} was sent.";

   public synchronized void setBootstrapTime(long arg0_m31f71b22b440a178) {
      this.bootstrapTime = OptionalLong.of(arg0_m31f71b22b440a178);
   }

   private synchronized void beginStep(
      TelemetryProperty<GameLoadTimesEvent.Measurement> arg0_m4ad7036c11fbcfe4,
      Function<TelemetryProperty<GameLoadTimesEvent.Measurement>, Stopwatch> arg1_m4ad7036c11fbcfe4
   ) {
      this.measurements.computeIfAbsent(arg0_m4ad7036c11fbcfe4, arg1_m4ad7036c11fbcfe4);
   }

   public synchronized void beginStep(TelemetryProperty<GameLoadTimesEvent.Measurement> arg0_ma206c93ccbe8de40) {
      this.beginStep(arg0_ma206c93ccbe8de40, arg0_md7eceb631201fd1b -> Stopwatch.createStarted(this.timeSource));
   }

   public synchronized void endStep(TelemetryProperty<GameLoadTimesEvent.Measurement> arg0_m65ab289ec0d6dd51) {
      Stopwatch local2_1_m65ab289ec0d6dd51 = this.measurements.get(arg0_m65ab289ec0d6dd51);
      if (local2_1_m65ab289ec0d6dd51 == null) {
         LOGGER.warn(STEP_NOT_STARTED_MESSAGE, arg0_m65ab289ec0d6dd51.id());
      } else if (local2_1_m65ab289ec0d6dd51.isRunning()) {
         local2_1_m65ab289ec0d6dd51.stop();
      }
   }

   protected GameLoadTimesEvent(Ticker arg0_m276114542eca45e7) {
      this.timeSource = arg0_m276114542eca45e7;
   }

   public synchronized void beginStep(TelemetryProperty<GameLoadTimesEvent.Measurement> arg0_m6bbc958ead12f0b9, Stopwatch arg1_m6bbc958ead12f0b9) {
      this.beginStep(arg0_m6bbc958ead12f0b9, arg1_ma36b6e9a973c745d -> arg1_m6bbc958ead12f0b9);
   }

   public void send(TelemetryEventSender arg0_m57cdcaf1ebba886b) {
      arg0_m57cdcaf1ebba886b.send(
         TelemetryEventType.GAME_LOAD_TIMES,
         arg0_m99d937add66733da -> {
            synchronized (this) {
               this.measurements
                  .forEach(
                     (arg1_m344a1b450ff7924c, arg2_m344a1b450ff7924c) -> {
                        if (!arg2_m344a1b450ff7924c.isRunning()) {
                           long local3_1_m344a1b450ff7924c = arg2_m344a1b450ff7924c.elapsed(TimeUnit.MILLISECONDS);
                           arg0_m99d937add66733da.put(
                              (TelemetryProperty<GameLoadTimesEvent.Measurement>)arg1_m344a1b450ff7924c,
                              new GameLoadTimesEvent.Measurement((int)local3_1_m344a1b450ff7924c)
                           );
                        } else {
                           LOGGER.warn(ONGOING_MEASUREMENT_DISCARDED_MESSAGE, arg1_m344a1b450ff7924c.id(), TelemetryEventType.GAME_LOAD_TIMES.id());
                        }
                     }
                  );
               this.bootstrapTime
                  .ifPresent(
                     arg1_m9756f35d328544cb -> arg0_m99d937add66733da.put(
                        TelemetryProperty.LOAD_TIME_BOOTSTRAP_MS, new GameLoadTimesEvent.Measurement((int)arg1_m9756f35d328544cb)
                     )
                  );
               this.measurements.clear();
            }
         }
      );
   }

   @OnlyIn(Dist.CLIENT)
   public record Measurement(int millis) {
      public static final Codec<GameLoadTimesEvent.Measurement> CODEC = Codec.INT
         .xmap(GameLoadTimesEvent.Measurement::new, arg0_mde3bb6dec66adde6 -> arg0_mde3bb6dec66adde6.millis);
   }
}
