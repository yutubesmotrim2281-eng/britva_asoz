package net.minecraft.world.phys;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

public class Vec3 implements Position {
   public static final Codec<Vec3> CODEC = Codec.DOUBLE
      .listOf()
      .comapFlatMap(
         arg0_mba962b452045d3b2 -> Util.fixedSize((List<Double>)arg0_mba962b452045d3b2, 3)
            .map(arg0_m0d8f93a686eaf66b -> new Vec3(arg0_m0d8f93a686eaf66b.get(0), arg0_m0d8f93a686eaf66b.get(1), arg0_m0d8f93a686eaf66b.get(2))),
         arg0_mb41c4cbf28139502 -> List.of(arg0_mb41c4cbf28139502.x(), arg0_mb41c4cbf28139502.y(), arg0_mb41c4cbf28139502.z())
      );
   public static final StreamCodec<ByteBuf, Vec3> STREAM_CODEC = new StreamCodec<ByteBuf, Vec3>() {
      public void encode(ByteBuf var1, Vec3 var2) {
         FriendlyByteBuf.writeVec3(var1, var2);
      }

      public Vec3 decode(ByteBuf var1) {
         return FriendlyByteBuf.readVec3(var1);
      }
   };
   public static final Vec3 ZERO = new Vec3(0.0, 0.0, 0.0);
   public final double x;
   public final double y;
   public final double z;

   public boolean closerThan(Position arg0_m176f8bf6377f0634, double arg1_m176f8bf6377f0634) {
      return this.distanceToSqr(arg0_m176f8bf6377f0634.x(), arg0_m176f8bf6377f0634.y(), arg0_m176f8bf6377f0634.z())
         < arg1_m176f8bf6377f0634 * arg1_m176f8bf6377f0634;
   }

   public double distanceToSqr(Vec3 arg0_mbbf8913d753e4b2e) {
      double local2_1_mbbf8913d753e4b2e = arg0_mbbf8913d753e4b2e.x - this.x;
      double local4_2_mbbf8913d753e4b2e = arg0_mbbf8913d753e4b2e.y - this.y;
      double local6_3_mbbf8913d753e4b2e = arg0_mbbf8913d753e4b2e.z - this.z;
      return local2_1_mbbf8913d753e4b2e * local2_1_mbbf8913d753e4b2e
         + local4_2_mbbf8913d753e4b2e * local4_2_mbbf8913d753e4b2e
         + local6_3_mbbf8913d753e4b2e * local6_3_mbbf8913d753e4b2e;
   }

   public double get(Direction.Axis arg0_m4a55e66255655e3b) {
      return arg0_m4a55e66255655e3b.choose(this.x, this.y, this.z);
   }

   public Vec3 multiply(Vec3 arg0_mab054bea931a803e) {
      return this.multiply(arg0_mab054bea931a803e.x, arg0_mab054bea931a803e.y, arg0_mab054bea931a803e.z);
   }

   public double horizontalDistanceSqr() {
      return this.x * this.x + this.z * this.z;
   }

   public Vec3 subtract(double arg0_m9fe1eb8581d85c68) {
      return this.subtract(arg0_m9fe1eb8581d85c68, arg0_m9fe1eb8581d85c68, arg0_m9fe1eb8581d85c68);
   }

   public Vec3 offsetRandom(RandomSource arg0_mac4e7b2eedc11129, float arg1_mac4e7b2eedc11129) {
      return this.add(
         (arg0_mac4e7b2eedc11129.nextFloat() - 0.5F) * arg1_mac4e7b2eedc11129,
         (arg0_mac4e7b2eedc11129.nextFloat() - 0.5F) * arg1_mac4e7b2eedc11129,
         (arg0_mac4e7b2eedc11129.nextFloat() - 0.5F) * arg1_mac4e7b2eedc11129
      );
   }

   public static Vec3 atLowerCornerWithOffset(
      Vec3i arg0_mf5fe42df40b9e1d1, double arg1_mf5fe42df40b9e1d1, double arg2_mf5fe42df40b9e1d1, double arg3_mf5fe42df40b9e1d1
   ) {
      return new Vec3(
         arg0_mf5fe42df40b9e1d1.getX() + arg1_mf5fe42df40b9e1d1,
         arg0_mf5fe42df40b9e1d1.getY() + arg2_mf5fe42df40b9e1d1,
         arg0_mf5fe42df40b9e1d1.getZ() + arg3_mf5fe42df40b9e1d1
      );
   }

   @Override
   public String toString() {
      return "(" + this.x + ", " + this.y + ", " + this.z + ")";
   }

   public Vec3 vectorTo(Vec3 arg0_m7ebc808d0bdec3aa) {
      return new Vec3(arg0_m7ebc808d0bdec3aa.x - this.x, arg0_m7ebc808d0bdec3aa.y - this.y, arg0_m7ebc808d0bdec3aa.z - this.z);
   }

   public Vector3f toVector3f() {
      return new Vector3f((float)this.x, (float)this.y, (float)this.z);
   }

   public double lengthSqr() {
      return this.x * this.x + this.y * this.y + this.z * this.z;
   }

   public Vec3 subtract(double arg0_mfb8ec73e026d6cbd, double arg1_mfb8ec73e026d6cbd, double arg2_mfb8ec73e026d6cbd) {
      return this.add(-arg0_mfb8ec73e026d6cbd, -arg1_mfb8ec73e026d6cbd, -arg2_mfb8ec73e026d6cbd);
   }

   public Vec3 align(EnumSet<Direction.Axis> arg0_m20091bf72469150d) {
      double local2_3_m20091bf72469150d = arg0_m20091bf72469150d.contains(Direction.Axis.X) ? Mth.floor(this.x) : this.x;
      double local4_6_m20091bf72469150d = arg0_m20091bf72469150d.contains(Direction.Axis.Y) ? Mth.floor(this.y) : this.y;
      double local6_9_m20091bf72469150d = arg0_m20091bf72469150d.contains(Direction.Axis.Z) ? Mth.floor(this.z) : this.z;
      return new Vec3(local2_3_m20091bf72469150d, local4_6_m20091bf72469150d, local6_9_m20091bf72469150d);
   }

   public double horizontalDistance() {
      return Math.sqrt(this.x * this.x + this.z * this.z);
   }

   public Vec3 yRot(float arg0_m5eff3a9215f5ecae) {
      float local2_1_m5eff3a9215f5ecae = Mth.cos(arg0_m5eff3a9215f5ecae);
      float local3_2_m5eff3a9215f5ecae = Mth.sin(arg0_m5eff3a9215f5ecae);
      double local4_3_m5eff3a9215f5ecae = this.x * local2_1_m5eff3a9215f5ecae + this.z * local3_2_m5eff3a9215f5ecae;
      double local6_4_m5eff3a9215f5ecae = this.y;
      double local8_5_m5eff3a9215f5ecae = this.z * local2_1_m5eff3a9215f5ecae - this.x * local3_2_m5eff3a9215f5ecae;
      return new Vec3(local4_3_m5eff3a9215f5ecae, local6_4_m5eff3a9215f5ecae, local8_5_m5eff3a9215f5ecae);
   }

   public static Vec3 atLowerCornerOf(Vec3i arg0_m0b8487ea1455fe44) {
      return new Vec3(arg0_m0b8487ea1455fe44.getX(), arg0_m0b8487ea1455fe44.getY(), arg0_m0b8487ea1455fe44.getZ());
   }

   public Vec3(Vector3f arg0_m89f8dd36ab66ca6c) {
      this(arg0_m89f8dd36ab66ca6c.x(), arg0_m89f8dd36ab66ca6c.y(), arg0_m89f8dd36ab66ca6c.z());
   }

   @Override
   public final double z() {
      return this.z;
   }

   public static Vec3 directionFromRotation(Vec2 arg0_m3011f7846d07eb7e) {
      return directionFromRotation(arg0_m3011f7846d07eb7e.x, arg0_m3011f7846d07eb7e.y);
   }

   @Override
   public boolean equals(Object arg0_m7f6aa632a15b76a8) {
      if (this == arg0_m7f6aa632a15b76a8) {
         return true;
      }

      if (arg0_m7f6aa632a15b76a8 instanceof Vec3 local2_2_m7f6aa632a15b76a8) {
         if (Double.compare(local2_2_m7f6aa632a15b76a8.x, this.x) != 0) {
            return false;
         } else {
            return Double.compare(local2_2_m7f6aa632a15b76a8.y, this.y) != 0 ? false : Double.compare(local2_2_m7f6aa632a15b76a8.z, this.z) == 0;
         }
      } else {
         return false;
      }
   }

   public static Vec3 atBottomCenterOf(Vec3i arg0_mcd3d306aa126c72e) {
      return atLowerCornerWithOffset(arg0_mcd3d306aa126c72e, 0.5, 0.0, 0.5);
   }

   public Vec3 horizontal() {
      return new Vec3(this.x, 0.0, this.z);
   }

   public Vec3 multiply(double arg0_ma698f9be799cb997, double arg1_ma698f9be799cb997, double arg2_ma698f9be799cb997) {
      return new Vec3(this.x * arg0_ma698f9be799cb997, this.y * arg1_ma698f9be799cb997, this.z * arg2_ma698f9be799cb997);
   }

   public static Vec3 atCenterOf(Vec3i arg0_m0a557f4098169293) {
      return atLowerCornerWithOffset(arg0_m0a557f4098169293, 0.5, 0.5, 0.5);
   }

   public static Vec3 upFromBottomCenterOf(Vec3i arg0_m469fbdc8f9726652, double arg1_m469fbdc8f9726652) {
      return atLowerCornerWithOffset(arg0_m469fbdc8f9726652, 0.5, arg1_m469fbdc8f9726652, 0.5);
   }

   public Vec3(Vec3i arg0_m799b98c54bda0c8f) {
      this(arg0_m799b98c54bda0c8f.getX(), arg0_m799b98c54bda0c8f.getY(), arg0_m799b98c54bda0c8f.getZ());
   }

   public Vec3 relative(Direction arg0_mf9b9da5c9424c230, double arg1_mf9b9da5c9424c230) {
      Vec3i local4_1_mf9b9da5c9424c230 = arg0_mf9b9da5c9424c230.getUnitVec3i();
      return new Vec3(
         this.x + arg1_mf9b9da5c9424c230 * local4_1_mf9b9da5c9424c230.getX(),
         this.y + arg1_mf9b9da5c9424c230 * local4_1_mf9b9da5c9424c230.getY(),
         this.z + arg1_mf9b9da5c9424c230 * local4_1_mf9b9da5c9424c230.getZ()
      );
   }

   public static Vec3 fromRGB24(int arg0_m7d3a08f33e2cb46c) {
      double local1_1_m7d3a08f33e2cb46c = (arg0_m7d3a08f33e2cb46c >> 16 & 0xFF) / 255.0;
      double local3_2_m7d3a08f33e2cb46c = (arg0_m7d3a08f33e2cb46c >> 8 & 0xFF) / 255.0;
      double local5_3_m7d3a08f33e2cb46c = (arg0_m7d3a08f33e2cb46c & 0xFF) / 255.0;
      return new Vec3(local1_1_m7d3a08f33e2cb46c, local3_2_m7d3a08f33e2cb46c, local5_3_m7d3a08f33e2cb46c);
   }

   public Vec3 with(Direction.Axis arg0_m09a6f150dabfe909, double arg1_m09a6f150dabfe909) {
      double local4_3_m09a6f150dabfe909 = arg0_m09a6f150dabfe909 == Direction.Axis.X ? arg1_m09a6f150dabfe909 : this.x;
      double local6_6_m09a6f150dabfe909 = arg0_m09a6f150dabfe909 == Direction.Axis.Y ? arg1_m09a6f150dabfe909 : this.y;
      double local8_9_m09a6f150dabfe909 = arg0_m09a6f150dabfe909 == Direction.Axis.Z ? arg1_m09a6f150dabfe909 : this.z;
      return new Vec3(local4_3_m09a6f150dabfe909, local6_6_m09a6f150dabfe909, local8_9_m09a6f150dabfe909);
   }

   public Vec3(double arg0_mac822c5f28ff8d21, double arg1_mac822c5f28ff8d21, double arg2_mac822c5f28ff8d21) {
      this.x = arg0_mac822c5f28ff8d21;
      this.y = arg1_mac822c5f28ff8d21;
      this.z = arg2_mac822c5f28ff8d21;
   }

   public Vec3 scale(double arg0_macaa9f520ab6e8da) {
      return this.multiply(arg0_macaa9f520ab6e8da, arg0_macaa9f520ab6e8da, arg0_macaa9f520ab6e8da);
   }

   public Vec3 add(double arg0_mda020a8e60c7c675) {
      return this.add(arg0_mda020a8e60c7c675, arg0_mda020a8e60c7c675, arg0_mda020a8e60c7c675);
   }

   public Vec3 xRot(float arg0_mc01612f02620a10d) {
      float local2_1_mc01612f02620a10d = Mth.cos(arg0_mc01612f02620a10d);
      float local3_2_mc01612f02620a10d = Mth.sin(arg0_mc01612f02620a10d);
      double local4_3_mc01612f02620a10d = this.x;
      double local6_4_mc01612f02620a10d = this.y * local2_1_mc01612f02620a10d + this.z * local3_2_mc01612f02620a10d;
      double local8_5_mc01612f02620a10d = this.z * local2_1_mc01612f02620a10d - this.y * local3_2_mc01612f02620a10d;
      return new Vec3(local4_3_mc01612f02620a10d, local6_4_mc01612f02620a10d, local8_5_mc01612f02620a10d);
   }

   public double distanceToSqr(double arg0_m63238cebac49f18d, double arg1_m63238cebac49f18d, double arg2_m63238cebac49f18d) {
      double local7_1_m63238cebac49f18d = arg0_m63238cebac49f18d - this.x;
      double local9_2_m63238cebac49f18d = arg1_m63238cebac49f18d - this.y;
      double local11_3_m63238cebac49f18d = arg2_m63238cebac49f18d - this.z;
      return local7_1_m63238cebac49f18d * local7_1_m63238cebac49f18d
         + local9_2_m63238cebac49f18d * local9_2_m63238cebac49f18d
         + local11_3_m63238cebac49f18d * local11_3_m63238cebac49f18d;
   }

   @Override
   public final double y() {
      return this.y;
   }

   public Vec3 zRot(float arg0_m4da4edd881eee3b6) {
      float local2_1_m4da4edd881eee3b6 = Mth.cos(arg0_m4da4edd881eee3b6);
      float local3_2_m4da4edd881eee3b6 = Mth.sin(arg0_m4da4edd881eee3b6);
      double local4_3_m4da4edd881eee3b6 = this.x * local2_1_m4da4edd881eee3b6 + this.y * local3_2_m4da4edd881eee3b6;
      double local6_4_m4da4edd881eee3b6 = this.y * local2_1_m4da4edd881eee3b6 - this.x * local3_2_m4da4edd881eee3b6;
      double local8_5_m4da4edd881eee3b6 = this.z;
      return new Vec3(local4_3_m4da4edd881eee3b6, local6_4_m4da4edd881eee3b6, local8_5_m4da4edd881eee3b6);
   }

   public Vec3 cross(Vec3 arg0_m0750f5ef25992e90) {
      return new Vec3(
         this.y * arg0_m0750f5ef25992e90.z - this.z * arg0_m0750f5ef25992e90.y,
         this.z * arg0_m0750f5ef25992e90.x - this.x * arg0_m0750f5ef25992e90.z,
         this.x * arg0_m0750f5ef25992e90.y - this.y * arg0_m0750f5ef25992e90.x
      );
   }

   public Vec3 lerp(Vec3 arg0_m695d7ba92e3912d6, double arg1_m695d7ba92e3912d6) {
      return new Vec3(
         Mth.lerp(arg1_m695d7ba92e3912d6, this.x, arg0_m695d7ba92e3912d6.x),
         Mth.lerp(arg1_m695d7ba92e3912d6, this.y, arg0_m695d7ba92e3912d6.y),
         Mth.lerp(arg1_m695d7ba92e3912d6, this.z, arg0_m695d7ba92e3912d6.z)
      );
   }

   public double distanceTo(Vec3 arg0_m070b5f1babcbe926) {
      double local2_1_m070b5f1babcbe926 = arg0_m070b5f1babcbe926.x - this.x;
      double local4_2_m070b5f1babcbe926 = arg0_m070b5f1babcbe926.y - this.y;
      double local6_3_m070b5f1babcbe926 = arg0_m070b5f1babcbe926.z - this.z;
      return Math.sqrt(
         local2_1_m070b5f1babcbe926 * local2_1_m070b5f1babcbe926
            + local4_2_m070b5f1babcbe926 * local4_2_m070b5f1babcbe926
            + local6_3_m070b5f1babcbe926 * local6_3_m070b5f1babcbe926
      );
   }

   public static Vec3 directionFromRotation(float arg0_m65f5b34d09964533, float arg1_m65f5b34d09964533) {
      float local2_1_m65f5b34d09964533 = Mth.cos(-arg1_m65f5b34d09964533 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float local3_2_m65f5b34d09964533 = Mth.sin(-arg1_m65f5b34d09964533 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float local4_3_m65f5b34d09964533 = -Mth.cos(-arg0_m65f5b34d09964533 * (float) (Math.PI / 180.0));
      float local5_4_m65f5b34d09964533 = Mth.sin(-arg0_m65f5b34d09964533 * (float) (Math.PI / 180.0));
      return new Vec3(
         local3_2_m65f5b34d09964533 * local4_3_m65f5b34d09964533, local5_4_m65f5b34d09964533, local2_1_m65f5b34d09964533 * local4_3_m65f5b34d09964533
      );
   }

   public Vec3 normalize() {
      double local1_1_m81fd7319c25181ab = Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
      return local1_1_m81fd7319c25181ab < 1.0E-5F
         ? ZERO
         : new Vec3(this.x / local1_1_m81fd7319c25181ab, this.y / local1_1_m81fd7319c25181ab, this.z / local1_1_m81fd7319c25181ab);
   }

   public boolean closerThan(Vec3 arg0_ma43e9f7aa7676d19, double arg1_ma43e9f7aa7676d19, double arg2_ma43e9f7aa7676d19) {
      double local6_1_ma43e9f7aa7676d19 = arg0_ma43e9f7aa7676d19.x() - this.x;
      double local8_2_ma43e9f7aa7676d19 = arg0_ma43e9f7aa7676d19.y() - this.y;
      double local10_3_ma43e9f7aa7676d19 = arg0_ma43e9f7aa7676d19.z() - this.z;
      return Mth.lengthSquared(local6_1_ma43e9f7aa7676d19, local10_3_ma43e9f7aa7676d19) < Mth.square(arg1_ma43e9f7aa7676d19)
         && Math.abs(local8_2_ma43e9f7aa7676d19) < arg2_ma43e9f7aa7676d19;
   }

   public Vec3 add(double arg0_m8abcadc794702151, double arg1_m8abcadc794702151, double arg2_m8abcadc794702151) {
      return new Vec3(this.x + arg0_m8abcadc794702151, this.y + arg1_m8abcadc794702151, this.z + arg2_m8abcadc794702151);
   }

   @Override
   public int hashCode() {
      long local1_1_m95afbd92dfe302e8 = Double.doubleToLongBits(this.x);
      int local3_2_m95afbd92dfe302e8 = (int)(local1_1_m95afbd92dfe302e8 ^ local1_1_m95afbd92dfe302e8 >>> 32);
      local1_1_m95afbd92dfe302e8 = Double.doubleToLongBits(this.y);
      local3_2_m95afbd92dfe302e8 = 31 * local3_2_m95afbd92dfe302e8 + (int)(local1_1_m95afbd92dfe302e8 ^ local1_1_m95afbd92dfe302e8 >>> 32);
      local1_1_m95afbd92dfe302e8 = Double.doubleToLongBits(this.z);
      return 31 * local3_2_m95afbd92dfe302e8 + (int)(local1_1_m95afbd92dfe302e8 ^ local1_1_m95afbd92dfe302e8 >>> 32);
   }

   public Vec3 add(Vec3 arg0_m94bf794d0cc55ecf) {
      return this.add(arg0_m94bf794d0cc55ecf.x, arg0_m94bf794d0cc55ecf.y, arg0_m94bf794d0cc55ecf.z);
   }

   public double length() {
      return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
   }

   public Vec3 subtract(Vec3 arg0_m609479897cbe6c2d) {
      return this.subtract(arg0_m609479897cbe6c2d.x, arg0_m609479897cbe6c2d.y, arg0_m609479897cbe6c2d.z);
   }

   public Vec3 projectedOn(Vec3 arg0_mbaac2fac5ca2e3ab) {
      return arg0_mbaac2fac5ca2e3ab.lengthSqr() == 0.0
         ? arg0_mbaac2fac5ca2e3ab
         : arg0_mbaac2fac5ca2e3ab.scale(this.dot(arg0_mbaac2fac5ca2e3ab)).scale(1.0 / arg0_mbaac2fac5ca2e3ab.lengthSqr());
   }

   public double dot(Vec3 arg0_ma7c8cdb104917129) {
      return this.x * arg0_ma7c8cdb104917129.x + this.y * arg0_ma7c8cdb104917129.y + this.z * arg0_ma7c8cdb104917129.z;
   }

   @Override
   public final double x() {
      return this.x;
   }

   public Vec3 reverse() {
      return this.scale(-1.0);
   }
}
