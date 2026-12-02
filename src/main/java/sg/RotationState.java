package sg;

import britva.client.util.rotation.CameraRotationHandler;
import britva.client.util.rotation.Rotation;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector2f;

public class RotationState {
   private float yaw;
   private float pitch;
   private static final double SENSITIVITY_MULTIPLIER = 0.6F;
   private static final double SENSITIVITY_OFFSET = 0.2F;
   private static final double SENSITIVITY_CUBIC_SCALE = 8.0;
   private static final double ROTATION_STEP_SCALE = 0.15;

   public double angularDistance(Rotation rotation) {
      double yawDifference = Mth.wrapDegrees(rotation.getYaw() - this.yaw);
      double pitchDifference = Mth.wrapDegrees(rotation.getPitch() - this.pitch);
      return Math.hypot(Math.abs(yawDifference), Math.abs(pitchDifference));
   }

   public static Rotation getCameraRotation() {
      return new Rotation(CameraRotationHandler.getYaw(), CameraRotationHandler.getPitch());
   }

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public RotationState(Entity entity) {
      this.yaw = entity.getYRot();
      this.pitch = entity.getXRot();
   }

   public static Vector2f truncateToMouseGrid(float yaw, float pitch) {
      float step = getRotationStep();
      yaw -= yaw % step;
      pitch -= pitch % step;
      return new Vector2f(yaw, pitch);
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public RotationState(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public static float getRotationStep() {
      double sensitivity = Minecraft.getInstance().options.sensitivity().get();
      double scaledSensitivity = sensitivity * SENSITIVITY_MULTIPLIER + SENSITIVITY_OFFSET;
      return (float)(scaledSensitivity * scaledSensitivity * scaledSensitivity * SENSITIVITY_CUBIC_SCALE * ROTATION_STEP_SCALE);
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public RotationState() {
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }
}
