package net.minecraft.client.telemetry;

import java.time.Duration;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.telemetry.events.PerformanceMetricsEvent;
import net.minecraft.client.telemetry.events.WorldLoadEvent;
import net.minecraft.client.telemetry.events.WorldLoadTimesEvent;
import net.minecraft.client.telemetry.events.WorldUnloadEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldSessionTelemetryManager {
   private final UUID worldSessionId = UUID.randomUUID();
   private final TelemetryEventSender eventSender;
   private final WorldLoadEvent worldLoadEvent;
   private final WorldUnloadEvent worldUnloadEvent = new WorldUnloadEvent();
   private final PerformanceMetricsEvent performanceMetricsEvent;
   private final WorldLoadTimesEvent worldLoadTimesEvent;

   public void onAdvancementDone(Level arg0_m2c5b97acab55e36a, AdvancementHolder arg1_m2c5b97acab55e36a) {
      ResourceLocation local3_1_m2c5b97acab55e36a = arg1_m2c5b97acab55e36a.id();
      if (arg1_m2c5b97acab55e36a.value().sendsTelemetryEvent() && "minecraft".equals(local3_1_m2c5b97acab55e36a.getNamespace())) {
         long local4_2_m2c5b97acab55e36a = arg0_m2c5b97acab55e36a.getGameTime();
         this.eventSender.send(TelemetryEventType.ADVANCEMENT_MADE, arg2_m22892dc4ebba731a -> {
            arg2_m22892dc4ebba731a.put(TelemetryProperty.ADVANCEMENT_ID, local3_1_m2c5b97acab55e36a.toString());
            arg2_m22892dc4ebba731a.put(TelemetryProperty.ADVANCEMENT_GAME_TIME, local4_2_m2c5b97acab55e36a);
         });
      }
   }

   public void onPlayerInfoReceived(GameType arg0_m7d9d530a44facb52, boolean arg1_m7d9d530a44facb52) {
      this.worldLoadEvent.setGameMode(arg0_m7d9d530a44facb52, arg1_m7d9d530a44facb52);
      this.worldUnloadEvent.onPlayerInfoReceived();
      this.worldSessionStart();
   }

   public void onServerBrandReceived(String arg0_m216c34d7a196c079) {
      this.worldLoadEvent.setServerBrand(arg0_m216c34d7a196c079);
      this.worldSessionStart();
   }

   public WorldSessionTelemetryManager(
      TelemetryEventSender arg0_mf69a63ec9b51547a,
      boolean arg1_mf69a63ec9b51547a,
      @Nullable Duration arg2_mf69a63ec9b51547a,
      @Nullable String arg3_mf69a63ec9b51547a
   ) {
      this.worldLoadEvent = new WorldLoadEvent(arg3_mf69a63ec9b51547a);
      this.performanceMetricsEvent = new PerformanceMetricsEvent();
      this.worldLoadTimesEvent = new WorldLoadTimesEvent(arg1_mf69a63ec9b51547a, arg2_mf69a63ec9b51547a);
      this.eventSender = arg0_mf69a63ec9b51547a.decorate(arg0_m1f8774e1c619d3ad -> {
         this.worldLoadEvent.addProperties(arg0_m1f8774e1c619d3ad);
         arg0_m1f8774e1c619d3ad.put(TelemetryProperty.WORLD_SESSION_ID, this.worldSessionId);
      });
   }

   public void setTime(long arg0_m59c2d5aa516263e5) {
      this.worldUnloadEvent.setTime(arg0_m59c2d5aa516263e5);
   }

   public void onDisconnect() {
      this.worldLoadEvent.send(this.eventSender);
      this.performanceMetricsEvent.stop();
      this.worldUnloadEvent.send(this.eventSender);
   }

   public void tick() {
      this.performanceMetricsEvent.tick(this.eventSender);
   }

   public void worldSessionStart() {
      if (this.worldLoadEvent.send(this.eventSender)) {
         this.worldLoadTimesEvent.send(this.eventSender);
         this.performanceMetricsEvent.start();
      }
   }
}
