package baritone.api.utils;

public class Rotation {
   private final float yaw;
   private final float pitch;

   @Override
   public String toString() {
      return "Yaw: " + this.yaw + ", Pitch: " + this.pitch;
   }

   public static float normalizeYaw(float arg0_m2c0b0e9ae5402ad8) {
      float local1_1_m2c0b0e9ae5402ad8 = arg0_m2c0b0e9ae5402ad8 % 360.0F;
      if (local1_1_m2c0b0e9ae5402ad8 < -180.0F) {
         local1_1_m2c0b0e9ae5402ad8 += 360.0F;
      }

      if (local1_1_m2c0b0e9ae5402ad8 > 180.0F) {
         local1_1_m2c0b0e9ae5402ad8 -= 360.0F;
      }

      return local1_1_m2c0b0e9ae5402ad8;
   }

   public Rotation clamp() {
      return new Rotation(this.yaw, clampPitch(this.pitch));
   }

   public Rotation add(Rotation arg0_me9d70e7766c68ee1) {
      return new Rotation(this.yaw + arg0_me9d70e7766c68ee1.yaw, this.pitch + arg0_me9d70e7766c68ee1.pitch);
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public Rotation normalize() {
      return new Rotation(normalizeYaw(this.yaw), this.pitch);
   }

   public static float yawDistanceFromOffset(float arg0_meb52aa95a492710c, float arg1_meb52aa95a492710c) {
      if (!(arg0_meb52aa95a492710c > 0.0F ^ arg1_meb52aa95a492710c > 0.0F)
         || !((arg0_meb52aa95a492710c > 90.0F || arg0_meb52aa95a492710c < -90.0F) ^ (arg1_meb52aa95a492710c > 90.0F || arg1_meb52aa95a492710c < -90.0F))) {
         return arg0_meb52aa95a492710c - arg1_meb52aa95a492710c;
      } else {
         return arg0_meb52aa95a492710c < 0.0F
            ? 360.0F + (arg0_meb52aa95a492710c - arg1_meb52aa95a492710c)
            : 360.0F - (arg0_meb52aa95a492710c - arg1_meb52aa95a492710c);
      }
   }

   public static float clampPitch(float arg0_m7eaa39fd2d3d54b1) {
      return Math.max(-90.0F, Math.min(90.0F, arg0_m7eaa39fd2d3d54b1));
   }

   public Rotation subtract(Rotation arg0_ma29a83edb3782a8e) {
      return new Rotation(this.yaw - arg0_ma29a83edb3782a8e.yaw, this.pitch - arg0_ma29a83edb3782a8e.pitch);
   }

   public Rotation normalizeAndClamp() {
      return new Rotation(normalizeYaw(this.yaw), clampPitch(this.pitch));
   }

   public Rotation withPitch(float arg0_mfbc2c1e21dd6a6c2) {
      return new Rotation(this.yaw, arg0_mfbc2c1e21dd6a6c2);
   }

   public boolean isReallyCloseTo(Rotation arg0_mc30ea96ed0186586) {
      return this.yawIsReallyClose(arg0_mc30ea96ed0186586) && Math.abs(this.pitch - arg0_mc30ea96ed0186586.pitch) < 0.01;
   }

   public Rotation(float arg0_m167f3e49bc7e3a0a, float arg1_m167f3e49bc7e3a0a) {
      this.yaw = arg0_m167f3e49bc7e3a0a;
      this.pitch = arg1_m167f3e49bc7e3a0a;
      if (Float.isInfinite(arg0_m167f3e49bc7e3a0a)
         || Float.isNaN(arg0_m167f3e49bc7e3a0a)
         || Float.isInfinite(arg1_m167f3e49bc7e3a0a)
         || Float.isNaN(arg1_m167f3e49bc7e3a0a)) {
         throw new IllegalStateException(arg0_m167f3e49bc7e3a0a + " " + arg1_m167f3e49bc7e3a0a);
      }
   }

   public boolean yawIsReallyClose(Rotation arg0_m100eef34fd3cbf18) {
      float local2_1_m100eef34fd3cbf18 = Math.abs(normalizeYaw(this.yaw) - normalizeYaw(arg0_m100eef34fd3cbf18.yaw));
      return local2_1_m100eef34fd3cbf18 < 0.01 || local2_1_m100eef34fd3cbf18 > 359.99;
   }
}
