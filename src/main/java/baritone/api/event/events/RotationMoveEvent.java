package baritone.api.event.events;

import baritone.api.utils.Rotation;

public final class RotationMoveEvent {
   private final RotationMoveEvent.Type type;
   private final Rotation original;
   private float yaw;
   private float pitch;

   public void setYaw(float arg0_m4359f2ec1869a01f) {
      this.yaw = arg0_m4359f2ec1869a01f;
   }

   public RotationMoveEvent.Type getType() {
      return this.type;
   }

   public void setPitch(float arg0_m6aec4be3b2245ba4) {
      this.pitch = arg0_m6aec4be3b2245ba4;
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public Rotation getOriginal() {
      return this.original;
   }

   public RotationMoveEvent(RotationMoveEvent.Type arg0_ma81d11f6d1898559, float arg1_ma81d11f6d1898559, float arg2_ma81d11f6d1898559) {
      this.type = arg0_ma81d11f6d1898559;
      this.original = new Rotation(arg1_ma81d11f6d1898559, arg2_ma81d11f6d1898559);
      this.yaw = arg1_ma81d11f6d1898559;
      this.pitch = arg2_ma81d11f6d1898559;
   }

   public enum Type {
      MOTION_UPDATE,
      JUMP;
   }
}
