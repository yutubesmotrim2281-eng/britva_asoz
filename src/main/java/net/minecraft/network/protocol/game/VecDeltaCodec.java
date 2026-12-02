package net.minecraft.network.protocol.game;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.VisibleForTesting;

public class VecDeltaCodec {
   private static final double TRUNCATION_STEPS = 4096.0;
   private Vec3 base = Vec3.ZERO;

   public Vec3 decode(long arg0_m1fa633aa7658d62d, long arg1_m1fa633aa7658d62d, long arg2_m1fa633aa7658d62d) {
      if (arg0_m1fa633aa7658d62d == 0L && arg1_m1fa633aa7658d62d == 0L && arg2_m1fa633aa7658d62d == 0L) {
         return this.base;
      }

      double local7_4_m1fa633aa7658d62d = arg0_m1fa633aa7658d62d == 0L ? this.base.x : decode(encode(this.base.x) + arg0_m1fa633aa7658d62d);
      double local9_7_m1fa633aa7658d62d = arg1_m1fa633aa7658d62d == 0L ? this.base.y : decode(encode(this.base.y) + arg1_m1fa633aa7658d62d);
      double local11_10_m1fa633aa7658d62d = arg2_m1fa633aa7658d62d == 0L ? this.base.z : decode(encode(this.base.z) + arg2_m1fa633aa7658d62d);
      return new Vec3(local7_4_m1fa633aa7658d62d, local9_7_m1fa633aa7658d62d, local11_10_m1fa633aa7658d62d);
   }

   public long encodeX(Vec3 arg0_maae9a494653270c9) {
      return encode(arg0_maae9a494653270c9.x) - encode(this.base.x);
   }

   public void setBase(Vec3 arg0_m133fa93590988b5b) {
      this.base = arg0_m133fa93590988b5b;
   }

   @VisibleForTesting
   static double decode(long arg0_ma37d75d9e49f03cf) {
      return arg0_ma37d75d9e49f03cf / 4096.0;
   }

   public Vec3 getBase() {
      return this.base;
   }

   public Vec3 delta(Vec3 arg0_mcbe8c3caa1400c50) {
      return arg0_mcbe8c3caa1400c50.subtract(this.base);
   }

   public long encodeZ(Vec3 arg0_mb29b1a82cfb0166a) {
      return encode(arg0_mb29b1a82cfb0166a.z) - encode(this.base.z);
   }

   @VisibleForTesting
   static long encode(double arg0_m459fb5651f0ff8f2) {
      return Math.round(arg0_m459fb5651f0ff8f2 * 4096.0);
   }

   public long encodeY(Vec3 arg0_m7bbfa2761a1778cc) {
      return encode(arg0_m7bbfa2761a1778cc.y) - encode(this.base.y);
   }
}
