package net.minecraft.world.phys;

import net.minecraft.util.Mth;

public class Vec2 {
   public static final Vec2 ZERO = new Vec2(0.0F, 0.0F);
   public static final Vec2 ONE = new Vec2(1.0F, 1.0F);
   public static final Vec2 UNIT_X = new Vec2(1.0F, 0.0F);
   public static final Vec2 NEG_UNIT_X = new Vec2(-1.0F, 0.0F);
   public static final Vec2 UNIT_Y = new Vec2(0.0F, 1.0F);
   public static final Vec2 NEG_UNIT_Y = new Vec2(0.0F, -1.0F);
   public static final Vec2 MAX = new Vec2(Float.MAX_VALUE, Float.MAX_VALUE);
   public static final Vec2 MIN = new Vec2(Float.MIN_VALUE, Float.MIN_VALUE);
   public final float x;
   public final float y;

   public Vec2(float arg0_m70843b53919ea22c, float arg1_m70843b53919ea22c) {
      this.x = arg0_m70843b53919ea22c;
      this.y = arg1_m70843b53919ea22c;
   }

   public Vec2 negated() {
      return new Vec2(-this.x, -this.y);
   }

   public float length() {
      return Mth.sqrt(this.x * this.x + this.y * this.y);
   }

   public Vec2 add(float arg0_mafd607b745f0e3db) {
      return new Vec2(this.x + arg0_mafd607b745f0e3db, this.y + arg0_mafd607b745f0e3db);
   }

   public boolean equals(Vec2 arg0_mb55a715c437fa551) {
      return this.x == arg0_mb55a715c437fa551.x && this.y == arg0_mb55a715c437fa551.y;
   }

   public Vec2 normalized() {
      float local1_1_m9c850553b4597f0b = Mth.sqrt(this.x * this.x + this.y * this.y);
      return local1_1_m9c850553b4597f0b < 1.0E-4F ? ZERO : new Vec2(this.x / local1_1_m9c850553b4597f0b, this.y / local1_1_m9c850553b4597f0b);
   }

   public float distanceToSqr(Vec2 arg0_mfe4d484350cd89e6) {
      float local2_1_mfe4d484350cd89e6 = arg0_mfe4d484350cd89e6.x - this.x;
      float local3_2_mfe4d484350cd89e6 = arg0_mfe4d484350cd89e6.y - this.y;
      return local2_1_mfe4d484350cd89e6 * local2_1_mfe4d484350cd89e6 + local3_2_mfe4d484350cd89e6 * local3_2_mfe4d484350cd89e6;
   }

   public Vec2 add(Vec2 arg0_mf7c344b539c5cf05) {
      return new Vec2(this.x + arg0_mf7c344b539c5cf05.x, this.y + arg0_mf7c344b539c5cf05.y);
   }

   public Vec2 scale(float arg0_m79e01fe143193a66) {
      return new Vec2(this.x * arg0_m79e01fe143193a66, this.y * arg0_m79e01fe143193a66);
   }

   public float lengthSquared() {
      return this.x * this.x + this.y * this.y;
   }

   public float dot(Vec2 arg0_ma74b311e3d0155b1) {
      return this.x * arg0_ma74b311e3d0155b1.x + this.y * arg0_ma74b311e3d0155b1.y;
   }
}
