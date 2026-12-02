package britva.client.module.impl.movement;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.util.time.Stopwatch;
import java.util.Random;
import net.minecraft.client.Minecraft;
import sg.LazyValue;

public class AntiAFK extends Module {
   public static sg.LazyValue<AntiAFK> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AntiAFK.class));
   private static final Minecraft minecraft = Minecraft.getInstance();
   private final Stopwatch stopwatch = new Stopwatch();
   private final Random random = new Random();
   private final float floatValue = 2.5F;
   private boolean rotating;
   private float targetYaw;
   private float targetPitch;
   private int randomDelayMillis;
   private static final String MODULE_NAME = "AntiAFK";
   private static final String DESCRIPTION = "Не даёт игроку зайти в афк на FunTime";
   private static final float чоЫ = 2.5F;
   private static final String ALIAS_ANTI_AFK_RUSSIAN = "антиафк";
   private static final String ALIAS_AFK = "afk";
   private static final String ALIAS_ANTI_AFK = "antiafk";
   private static final double YAW_RANDOM_RANGE = 120.0;
   private static final double YAW_RANDOM_OFFSET = 60.0;
   private static final double PITCH_RANDOM_RANGE = 60.0;
   private static final double PITCH_RANDOM_OFFSET = 30.0;
   private static final float MIN_YAW_STEP = -2.5F;
   private static final float MAX_YAW_STEP = 2.5F;
   private static final float MIN_PITCH_STEP = -2.5F;
   private static final float MAX_PITCH_STEP = 2.5F;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;
   private static final float FULL_YAW_CIRCLE = 360.0F;
   private static final float POSITIVE_WRAP_THRESHOLD = 180.0F;
   private static final float POSITIVE_WRAP_SUBTRACTION = 360.0F;
   private static final float NEGATIVE_WRAP_THRESHOLD = -180.0F;
   private static final float NEGATIVE_WRAP_ADDITION = 360.0F;

   private void updateRotation() {
      if (this.rotating) {
         float yaw = minecraft.player.getYRot();
         float pitch = minecraft.player.getXRot();
         float yawDelta = wrapDegrees(this.targetYaw - yaw);
         float pitchDelta = this.targetPitch - pitch;
         float nextYaw = yaw + clamp(yawDelta, MIN_YAW_STEP, MAX_YAW_STEP);
         float nextPitch = pitch + clamp(pitchDelta, MIN_PITCH_STEP, MAX_PITCH_STEP);
         minecraft.player.setYRot(nextYaw);
         minecraft.player.setXRot(nextPitch);
         if (Math.abs(yawDelta) <= 1.0F && Math.abs(pitchDelta) <= 1.0F) {
            this.rotating = false;
         }
      }
   }

   public AntiAFK() {
      super(MODULE_NAME, Category.Movement, -1, DESCRIPTION);
      this.rotating = false;
      this.randomDelayMillis = 0;
      this.addSearchAliases(ALIAS_ANTI_AFK_RUSSIAN, ALIAS_AFK, ALIAS_ANTI_AFK);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (minecraft.player != null) {
         this.updateRotation();
         if (this.stopwatch.hasElapsed(20000 + this.randomDelayMillis, true)) {
            this.randomDelayMillis = this.random.nextInt(2000) + 1;
            this.chooseTargetRotation();
         }
      }
   }

   private void chooseTargetRotation() {
      this.rotating = true;
      this.targetYaw = minecraft.player.getYRot() + (float)(Math.random() * YAW_RANDOM_RANGE - YAW_RANDOM_OFFSET);
      this.targetPitch = clampPitch(minecraft.player.getXRot() + (float)(Math.random() * PITCH_RANDOM_RANGE - PITCH_RANDOM_OFFSET));
   }

   private static float clamp(float value, float minimum, float maximum) {
      return Math.max(minimum, Math.min(maximum, value));
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.stopwatch.reset();
      if (minecraft.player != null) {
         this.chooseTargetRotation();
      }
   }

   private static float clampPitch(float pitch) {
      return clamp(pitch, MIN_PITCH, MAX_PITCH);
   }

   private static float wrapDegrees(float yaw) {
      yaw %= FULL_YAW_CIRCLE;
      if (yaw >= POSITIVE_WRAP_THRESHOLD) {
         yaw -= POSITIVE_WRAP_SUBTRACTION;
      }

      if (yaw < NEGATIVE_WRAP_THRESHOLD) {
         yaw += NEGATIVE_WRAP_ADDITION;
      }

      return yaw;
   }
}
