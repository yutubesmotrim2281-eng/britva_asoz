package britva.client.util.rotation;

import britva.client.api.MinecraftAccess;
import lombok.Generated;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector2f;

public class Rotation implements MinecraftAccess {
   private float yaw;
   private float pitch;

   @Generated
   public Rotation() {
   }

   @Generated
   @Override
   public String toString() {
      return "Rotation(yaw=" + this.getYaw() + ", pitch=" + this.getPitch() + ")";
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   @Override
   public int hashCode() {
      int hashMultiplier = 59;
      int result = 1;
      result = result * 59 + Float.floatToIntBits(this.getYaw());
      return result * 59 + Float.floatToIntBits(this.getPitch());
   }

   public static float cameraPitch() {
      return (mc.gameRenderer.getMainCamera().isDetached() ? -1 : 1) * mc.gameRenderer.getMainCamera().getXRot();
   }

   @Generated
   @Override
   public boolean equals(Object other) {
      if (other == this) {
         return true;
      } else if (!(other instanceof Rotation otherRotation)) {
         return false;
      } else if (!otherRotation.canEqual(this)) {
         return false;
      } else {
         return Float.compare(this.getYaw(), otherRotation.getYaw()) != 0
            ? false
            : Float.compare(this.getPitch(), otherRotation.getPitch()) == 0;
      }
   }

   public Rotation(Entity entity) {
      this.yaw = entity.getYRot();
      this.pitch = entity.getXRot();
   }

   @Generated
   public Rotation(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public static float cameraYaw() {
      return Mth.wrapDegrees(mc.gameRenderer.getMainCamera().getYRot() + (mc.gameRenderer.getMainCamera().isDetached() ? 180 : 0));
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof Rotation;
   }

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public float angularDistance(Rotation other) {
      float yawDelta = Mth.wrapDegrees(other.getYaw() - this.yaw);
      float pitchDelta = other.getPitch() - this.pitch;
      return (float)Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   public static Vector2f cameraRotation() {
      return new Vector2f(cameraYaw(), cameraPitch());
   }
}
