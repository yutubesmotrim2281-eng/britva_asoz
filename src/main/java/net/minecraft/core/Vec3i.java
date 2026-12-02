package net.minecraft.core;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.stream.IntStream;
import javax.annotation.concurrent.Immutable;
import net.minecraft.Util;
import net.minecraft.util.Mth;

@Immutable
public class Vec3i implements Comparable<Vec3i> {
   public static final Codec<Vec3i> CODEC = Codec.INT_STREAM
      .comapFlatMap(
         arg0_m5c6ca2862b955bd3 -> Util.fixedSize(arg0_m5c6ca2862b955bd3, 3)
            .map(arg0_md176a37068ed7db8 -> new Vec3i(arg0_md176a37068ed7db8[0], arg0_md176a37068ed7db8[1], arg0_md176a37068ed7db8[2])),
         arg0_m469ad2a44f467a94 -> IntStream.of(arg0_m469ad2a44f467a94.getX(), arg0_m469ad2a44f467a94.getY(), arg0_m469ad2a44f467a94.getZ())
      );
   public static final Vec3i ZERO = new Vec3i(0, 0, 0);
   private int x;
   private int y;
   private int z;

   protected Vec3i setX(int arg0_md8cad269ddf12127) {
      this.x = arg0_md8cad269ddf12127;
      return this;
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this).add("x", this.getX()).add("y", this.getY()).add("z", this.getZ()).toString();
   }

   public Vec3i multiply(int arg0_mb8cef494efc3e286) {
      if (arg0_mb8cef494efc3e286 == 1) {
         return this;
      } else {
         return arg0_mb8cef494efc3e286 == 0
            ? ZERO
            : new Vec3i(this.getX() * arg0_mb8cef494efc3e286, this.getY() * arg0_mb8cef494efc3e286, this.getZ() * arg0_mb8cef494efc3e286);
      }
   }

   public Vec3i relative(Direction.Axis arg0_me8fd34e0f6da82f4, int arg1_me8fd34e0f6da82f4) {
      if (arg1_me8fd34e0f6da82f4 == 0) {
         return this;
      }

      int local3_4_me8fd34e0f6da82f4 = arg0_me8fd34e0f6da82f4 == Direction.Axis.X ? arg1_me8fd34e0f6da82f4 : 0;
      int local4_7_me8fd34e0f6da82f4 = arg0_me8fd34e0f6da82f4 == Direction.Axis.Y ? arg1_me8fd34e0f6da82f4 : 0;
      int local5_10_me8fd34e0f6da82f4 = arg0_me8fd34e0f6da82f4 == Direction.Axis.Z ? arg1_me8fd34e0f6da82f4 : 0;
      return new Vec3i(this.getX() + local3_4_me8fd34e0f6da82f4, this.getY() + local4_7_me8fd34e0f6da82f4, this.getZ() + local5_10_me8fd34e0f6da82f4);
   }

   public double distSqr(Vec3i arg0_m4aa0e43bdea930c1) {
      return this.distToLowCornerSqr(arg0_m4aa0e43bdea930c1.getX(), arg0_m4aa0e43bdea930c1.getY(), arg0_m4aa0e43bdea930c1.getZ());
   }

   public Vec3i offset(Vec3i arg0_m090098e5e0d4c93b) {
      return this.offset(arg0_m090098e5e0d4c93b.getX(), arg0_m090098e5e0d4c93b.getY(), arg0_m090098e5e0d4c93b.getZ());
   }

   public Vec3i subtract(Vec3i arg0_m8941e7d282b165d4) {
      return this.offset(-arg0_m8941e7d282b165d4.getX(), -arg0_m8941e7d282b165d4.getY(), -arg0_m8941e7d282b165d4.getZ());
   }

   public int compareTo(Vec3i arg0_m7cee6cead4529b79) {
      if (this.getY() == arg0_m7cee6cead4529b79.getY()) {
         return this.getZ() == arg0_m7cee6cead4529b79.getZ() ? this.getX() - arg0_m7cee6cead4529b79.getX() : this.getZ() - arg0_m7cee6cead4529b79.getZ();
      } else {
         return this.getY() - arg0_m7cee6cead4529b79.getY();
      }
   }

   public boolean closerToCenterThan(Position arg0_m5b1df47159790371, double arg1_m5b1df47159790371) {
      return this.distToCenterSqr(arg0_m5b1df47159790371) < Mth.square(arg1_m5b1df47159790371);
   }

   public int getZ() {
      return this.z;
   }

   public Vec3i(int arg0_m05937cbb097bcf91, int arg1_m05937cbb097bcf91, int arg2_m05937cbb097bcf91) {
      this.x = arg0_m05937cbb097bcf91;
      this.y = arg1_m05937cbb097bcf91;
      this.z = arg2_m05937cbb097bcf91;
   }

   public Vec3i south() {
      return this.south(1);
   }

   public int distManhattan(Vec3i arg0_m36a5524bd0b327c8) {
      float local2_1_m36a5524bd0b327c8 = Math.abs(arg0_m36a5524bd0b327c8.getX() - this.getX());
      float local3_2_m36a5524bd0b327c8 = Math.abs(arg0_m36a5524bd0b327c8.getY() - this.getY());
      float local4_3_m36a5524bd0b327c8 = Math.abs(arg0_m36a5524bd0b327c8.getZ() - this.getZ());
      return (int)(local2_1_m36a5524bd0b327c8 + local3_2_m36a5524bd0b327c8 + local4_3_m36a5524bd0b327c8);
   }

   public double distToLowCornerSqr(double arg0_m83dc0557becb8d3e, double arg1_m83dc0557becb8d3e, double arg2_m83dc0557becb8d3e) {
      double local7_1_m83dc0557becb8d3e = this.getX() - arg0_m83dc0557becb8d3e;
      double local9_2_m83dc0557becb8d3e = this.getY() - arg1_m83dc0557becb8d3e;
      double local11_3_m83dc0557becb8d3e = this.getZ() - arg2_m83dc0557becb8d3e;
      return local7_1_m83dc0557becb8d3e * local7_1_m83dc0557becb8d3e
         + local9_2_m83dc0557becb8d3e * local9_2_m83dc0557becb8d3e
         + local11_3_m83dc0557becb8d3e * local11_3_m83dc0557becb8d3e;
   }

   public Vec3i above() {
      return this.above(1);
   }

   public Vec3i east(int arg0_m741e56afe823656e) {
      return this.relative(Direction.EAST, arg0_m741e56afe823656e);
   }

   public Vec3i east() {
      return this.east(1);
   }

   public int distChessboard(Vec3i arg0_maaf7ee76651f893d) {
      int local2_1_maaf7ee76651f893d = Math.abs(this.getX() - arg0_maaf7ee76651f893d.getX());
      int local3_2_maaf7ee76651f893d = Math.abs(this.getY() - arg0_maaf7ee76651f893d.getY());
      int local4_3_maaf7ee76651f893d = Math.abs(this.getZ() - arg0_maaf7ee76651f893d.getZ());
      return Math.max(Math.max(local2_1_maaf7ee76651f893d, local3_2_maaf7ee76651f893d), local4_3_maaf7ee76651f893d);
   }

   public int get(Direction.Axis arg0_m7e1c8460a716c7d5) {
      return arg0_m7e1c8460a716c7d5.choose(this.x, this.y, this.z);
   }

   public Vec3i relative(Direction arg0_m519df7323bf071f1) {
      return this.relative(arg0_m519df7323bf071f1, 1);
   }

   public Vec3i north(int arg0_m46f4e6374a09643c) {
      return this.relative(Direction.NORTH, arg0_m46f4e6374a09643c);
   }

   public Vec3i relative(Direction arg0_me5051d608d92bbd6, int arg1_me5051d608d92bbd6) {
      return arg1_me5051d608d92bbd6 == 0
         ? this
         : new Vec3i(
            this.getX() + arg0_me5051d608d92bbd6.getStepX() * arg1_me5051d608d92bbd6,
            this.getY() + arg0_me5051d608d92bbd6.getStepY() * arg1_me5051d608d92bbd6,
            this.getZ() + arg0_me5051d608d92bbd6.getStepZ() * arg1_me5051d608d92bbd6
         );
   }

   public Vec3i below(int arg0_m9eb4f41296efd141) {
      return this.relative(Direction.DOWN, arg0_m9eb4f41296efd141);
   }

   public Vec3i west(int arg0_mbe5e90c62ca7a626) {
      return this.relative(Direction.WEST, arg0_mbe5e90c62ca7a626);
   }

   public int getY() {
      return this.y;
   }

   public String toShortString() {
      return this.getX() + ", " + this.getY() + ", " + this.getZ();
   }

   public Vec3i offset(int arg0_m9959d5f56fd66d7d, int arg1_m9959d5f56fd66d7d, int arg2_m9959d5f56fd66d7d) {
      return arg0_m9959d5f56fd66d7d == 0 && arg1_m9959d5f56fd66d7d == 0 && arg2_m9959d5f56fd66d7d == 0
         ? this
         : new Vec3i(this.getX() + arg0_m9959d5f56fd66d7d, this.getY() + arg1_m9959d5f56fd66d7d, this.getZ() + arg2_m9959d5f56fd66d7d);
   }

   public int getX() {
      return this.x;
   }

   protected Vec3i setY(int arg0_m71abf9fdaef86148) {
      this.y = arg0_m71abf9fdaef86148;
      return this;
   }

   public Vec3i west() {
      return this.west(1);
   }

   protected Vec3i setZ(int arg0_m681e1f86493309b7) {
      this.z = arg0_m681e1f86493309b7;
      return this;
   }

   public static Codec<Vec3i> offsetCodec(int arg0_m563e94589d0aa578) {
      return CODEC.validate(
         arg1_mada1ddd032c776ef -> Math.abs(arg1_mada1ddd032c776ef.getX()) < arg0_m563e94589d0aa578
               && Math.abs(arg1_mada1ddd032c776ef.getY()) < arg0_m563e94589d0aa578
               && Math.abs(arg1_mada1ddd032c776ef.getZ()) < arg0_m563e94589d0aa578
            ? DataResult.success(arg1_mada1ddd032c776ef)
            : DataResult.error(() -> "Position out of range, expected at most " + arg0_m563e94589d0aa578 + ": " + arg1_mada1ddd032c776ef)
      );
   }

   public double distToCenterSqr(Position arg0_m4f4b8cda779f0322) {
      return this.distToCenterSqr(arg0_m4f4b8cda779f0322.x(), arg0_m4f4b8cda779f0322.y(), arg0_m4f4b8cda779f0322.z());
   }

   public Vec3i cross(Vec3i arg0_mc568895a17f1285b) {
      return new Vec3i(
         this.getY() * arg0_mc568895a17f1285b.getZ() - this.getZ() * arg0_mc568895a17f1285b.getY(),
         this.getZ() * arg0_mc568895a17f1285b.getX() - this.getX() * arg0_mc568895a17f1285b.getZ(),
         this.getX() * arg0_mc568895a17f1285b.getY() - this.getY() * arg0_mc568895a17f1285b.getX()
      );
   }

   public Vec3i north() {
      return this.north(1);
   }

   @Override
   public boolean equals(Object arg0_md9e762434922bda4) {
      if (this == arg0_md9e762434922bda4) {
         return true;
      }

      if (arg0_md9e762434922bda4 instanceof Vec3i local2_2_md9e762434922bda4) {
         if (this.getX() != local2_2_md9e762434922bda4.getX()) {
            return false;
         } else {
            return this.getY() != local2_2_md9e762434922bda4.getY() ? false : this.getZ() == local2_2_md9e762434922bda4.getZ();
         }
      } else {
         return false;
      }
   }

   public Vec3i above(int arg0_m2da2c9f6e5dafc19) {
      return this.relative(Direction.UP, arg0_m2da2c9f6e5dafc19);
   }

   public double distToCenterSqr(double arg0_m0cf73ae6d46fbb7a, double arg1_m0cf73ae6d46fbb7a, double arg2_m0cf73ae6d46fbb7a) {
      double local7_1_m0cf73ae6d46fbb7a = this.getX() + 0.5 - arg0_m0cf73ae6d46fbb7a;
      double local9_2_m0cf73ae6d46fbb7a = this.getY() + 0.5 - arg1_m0cf73ae6d46fbb7a;
      double local11_3_m0cf73ae6d46fbb7a = this.getZ() + 0.5 - arg2_m0cf73ae6d46fbb7a;
      return local7_1_m0cf73ae6d46fbb7a * local7_1_m0cf73ae6d46fbb7a
         + local9_2_m0cf73ae6d46fbb7a * local9_2_m0cf73ae6d46fbb7a
         + local11_3_m0cf73ae6d46fbb7a * local11_3_m0cf73ae6d46fbb7a;
   }

   public boolean closerThan(Vec3i arg0_m58677e31cb55030e, double arg1_m58677e31cb55030e) {
      return this.distSqr(arg0_m58677e31cb55030e) < Mth.square(arg1_m58677e31cb55030e);
   }

   public Vec3i south(int arg0_mc4dfef6bd0a5e3fa) {
      return this.relative(Direction.SOUTH, arg0_mc4dfef6bd0a5e3fa);
   }

   public Vec3i below() {
      return this.below(1);
   }

   @Override
   public int hashCode() {
      return (this.getY() + this.getZ() * 31) * 31 + this.getX();
   }
}
