package sg;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class AfkTurnController {
   private static final Minecraft minecraft = Minecraft.getInstance();
   private boolean active;
   private long startedAtMs;
   private long durationMs;
   private float startYaw;
   private float startPitch;
   private float targetYaw;
   private float targetPitch;
   private static final String AFK_REJECTION_PREFIX = "Данная команда недоступна в режиме AFK";
   private static final long NANOS_PER_MILLISECOND = 1000000L;
   private static final double PITCH_RANDOM_RANGE = 2.0;
   private static final float MIN_PITCH = -89.0F;
   private static final float MAX_PITCH = 89.0F;
   private static final String TRACE_CATEGORY = "afkturn";
   private static final float SMOOTHSTEP_CUBIC_FACTOR = 3.0F;

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLISECOND;
   }

   public boolean tick(boolean allowed) {
      if (!this.active) {
         return false;
      }

      if (minecraft.player != null && allowed) {
         float progress = Math.min(1.0F, (float)(monotonicMillis() - this.startedAtMs) / (float)this.durationMs);
         float easedProgress = progress * progress * (SMOOTHSTEP_CUBIC_FACTOR - 2.0F * progress);
         minecraft.player.setYRot(this.startYaw + (this.targetYaw - this.startYaw) * easedProgress);
         minecraft.player.setXRot(this.startPitch + (this.targetPitch - this.startPitch) * easedProgress);
         if (progress < 1.0F) {
            return true;
         }

         this.active = false;
         return false;
      } else {
         this.active = false;
         return false;
      }
   }

   public boolean isActive() {
      return this.active;
   }

   public boolean start() {
      if (minecraft.player == null) {
         return false;
      }

      sg.AutomationTimingConfig settings = sg.AutomationTimingConfig.getInstance();
      if (!settings.turnOnAfkRefusal()) {
         return false;
      }

      ThreadLocalRandom random = ThreadLocalRandom.current();
      float yawOffset = (float)settings.afkYawDegreesRange();
      if (random.nextBoolean()) {
         yawOffset = -yawOffset;
      }

      float pitchRange = (float)settings.afkPitchDegrees();
      this.startYaw = minecraft.player.getYRot();
      this.startPitch = minecraft.player.getXRot();
      this.targetYaw = this.startYaw + yawOffset;
      this.targetPitch = Mth.clamp(
         this.startPitch + (float)(random.nextDouble() * PITCH_RANDOM_RANGE - 1.0) * pitchRange, MIN_PITCH, MAX_PITCH
      );
      this.startedAtMs = monotonicMillis();
      this.durationMs = Math.max(1L, settings.afkTurnMillis());
      this.active = true;
      sg.ClientTraceLog.log(TRACE_CATEGORY, "сервер ответил «режим AFK» — поворот на " + Math.round(yawOffset) + "° за " + this.durationMs + "мс");
      return true;
   }

   public static boolean isAfkRejection(String message) {
      return message != null && message.startsWith(AFK_REJECTION_PREFIX);
   }

   public void cancel() {
      this.active = false;
   }
}
