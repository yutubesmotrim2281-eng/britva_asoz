package baritone.api.utils;

import java.util.Random;

public final class HumanTurn {
   private float velocity;
   public static float flickBase = 5.0F;
   public static float flickPerDeg = 0.022F;
   public static float flickSpread = 0.2F;
   public static float flickPace = Float.parseFloat(System.getProperty("head.flickPace", "0.7"));
   public static boolean holdFinish = !"false".equals(System.getProperty("head.holdFinish"));
   public static final float FLICK_MIN_DEG = 20.0F;
   private boolean flick;
   private float flickAmp;
   private float flickEnd;
   private int flickTicks;
   private int flickK;
   private float flickFrac = -1.0F;

   public boolean flicking() {
      return this.flickFrac >= 0.0F;
   }

   public float step(
      float arg0_md91b24ff0499618c, float arg1_md91b24ff0499618c, boolean arg2_md91b24ff0499618c, float arg3_md91b24ff0499618c, float arg4_md91b24ff0499618c
   ) {
      if (arg2_md91b24ff0499618c) {
         arg1_md91b24ff0499618c = arg0_md91b24ff0499618c + wrap(arg1_md91b24ff0499618c - arg0_md91b24ff0499618c);
      }

      arg4_md91b24ff0499618c = Math.max(0.3F, arg4_md91b24ff0499618c);
      float local6_2_md91b24ff0499618c = 2.0F / arg4_md91b24ff0499618c;
      float local7_3_md91b24ff0499618c = local6_2_md91b24ff0499618c;
      float local8_4_md91b24ff0499618c = 1.0F
         / (
            1.0F
               + local7_3_md91b24ff0499618c
               + 0.48F * local7_3_md91b24ff0499618c * local7_3_md91b24ff0499618c
               + 0.235F * local7_3_md91b24ff0499618c * local7_3_md91b24ff0499618c * local7_3_md91b24ff0499618c
         );
      float local9_5_md91b24ff0499618c = arg0_md91b24ff0499618c - arg1_md91b24ff0499618c;
      float local10_6_md91b24ff0499618c = Math.max(0.01F, arg3_md91b24ff0499618c) * arg4_md91b24ff0499618c;
      if (local9_5_md91b24ff0499618c > local10_6_md91b24ff0499618c) {
         local9_5_md91b24ff0499618c = local10_6_md91b24ff0499618c;
      }

      if (local9_5_md91b24ff0499618c < -local10_6_md91b24ff0499618c) {
         local9_5_md91b24ff0499618c = -local10_6_md91b24ff0499618c;
      }

      float local11_9_md91b24ff0499618c = arg0_md91b24ff0499618c - local9_5_md91b24ff0499618c;
      float local12_10_md91b24ff0499618c = this.velocity + local6_2_md91b24ff0499618c * local9_5_md91b24ff0499618c;
      this.velocity = (this.velocity - local6_2_md91b24ff0499618c * local12_10_md91b24ff0499618c) * local8_4_md91b24ff0499618c;
      float local13_11_md91b24ff0499618c = local11_9_md91b24ff0499618c
         + (local9_5_md91b24ff0499618c + local12_10_md91b24ff0499618c) * local8_4_md91b24ff0499618c;
      if (arg1_md91b24ff0499618c - arg0_md91b24ff0499618c > 0.0F == local13_11_md91b24ff0499618c > arg1_md91b24ff0499618c) {
         local13_11_md91b24ff0499618c = arg1_md91b24ff0499618c;
         this.velocity = 0.0F;
      }

      return local13_11_md91b24ff0499618c;
   }

   public float restAngle(float arg0_ma78d5ce08ffdcc9b, boolean arg1_ma78d5ce08ffdcc9b) {
      if (this.flick && holdFinish) {
         float local3_5_ma78d5ce08ffdcc9b = arg1_ma78d5ce08ffdcc9b ? wrap(this.flickEnd - arg0_ma78d5ce08ffdcc9b) : this.flickEnd - arg0_ma78d5ce08ffdcc9b;
         return Math.abs(local3_5_ma78d5ce08ffdcc9b) <= Math.max(8.0F, 0.25F * Math.abs(this.flickAmp))
            ? arg0_ma78d5ce08ffdcc9b + local3_5_ma78d5ce08ffdcc9b
            : arg0_ma78d5ce08ffdcc9b;
      } else {
         return arg0_ma78d5ce08ffdcc9b;
      }
   }

   public float flickFraction() {
      return this.flickFrac;
   }

   public float stepFlick(
      float arg0_mc53e8fe98f78ec38,
      float arg1_mc53e8fe98f78ec38,
      boolean arg2_mc53e8fe98f78ec38,
      float arg3_mc53e8fe98f78ec38,
      Random arg4_mc53e8fe98f78ec38,
      float arg5_mc53e8fe98f78ec38,
      float arg6_mc53e8fe98f78ec38
   ) {
      if (arg2_mc53e8fe98f78ec38) {
         arg1_mc53e8fe98f78ec38 = arg0_mc53e8fe98f78ec38 + wrap(arg1_mc53e8fe98f78ec38 - arg0_mc53e8fe98f78ec38);
      }

      this.flickFrac = -1.0F;
      float local8_2_mc53e8fe98f78ec38 = arg1_mc53e8fe98f78ec38 - arg0_mc53e8fe98f78ec38;
      if (holdFinish && this.flick && Math.abs(local8_2_mc53e8fe98f78ec38) < 1.0E-4F) {
         float local9_5_mc53e8fe98f78ec38 = arg2_mc53e8fe98f78ec38 ? wrap(this.flickEnd - arg0_mc53e8fe98f78ec38) : this.flickEnd - arg0_mc53e8fe98f78ec38;
         if (Math.abs(local9_5_mc53e8fe98f78ec38) <= Math.max(8.0F, 0.25F * Math.abs(this.flickAmp))) {
            arg1_mc53e8fe98f78ec38 = arg0_mc53e8fe98f78ec38 + local9_5_mc53e8fe98f78ec38;
            local8_2_mc53e8fe98f78ec38 = local9_5_mc53e8fe98f78ec38;
         }
      }

      if (this.flick) {
         float local9_9_mc53e8fe98f78ec38 = arg2_mc53e8fe98f78ec38 ? wrap(arg1_mc53e8fe98f78ec38 - this.flickEnd) : arg1_mc53e8fe98f78ec38 - this.flickEnd;
         if (Math.abs(local9_9_mc53e8fe98f78ec38) > Math.max(8.0F, 0.25F * Math.abs(this.flickAmp))) {
            this.flick = false;
         }
      }

      if (!this.flick) {
         if (Math.abs(local8_2_mc53e8fe98f78ec38) < 20.0F) {
            return this.step(arg0_mc53e8fe98f78ec38, arg1_mc53e8fe98f78ec38, false, arg5_mc53e8fe98f78ec38, arg6_mc53e8fe98f78ec38);
         }

         this.flick = true;
         this.flickAmp = local8_2_mc53e8fe98f78ec38;
         this.flickEnd = arg1_mc53e8fe98f78ec38;
         this.flickK = 0;
         double local9_12_mc53e8fe98f78ec38 = (flickBase + flickPerDeg * Math.abs(local8_2_mc53e8fe98f78ec38)) * arg3_mc53e8fe98f78ec38 * flickPace
            * (1.0 + (arg4_mc53e8fe98f78ec38.nextDouble() * 2.0 - 1.0) * flickSpread);
         this.flickTicks = Math.max(2, (int)Math.round(local9_12_mc53e8fe98f78ec38));
         this.velocity = 0.0F;
      }

      this.flickK++;
      double local9_14_mc53e8fe98f78ec38 = minJerk((double)(this.flickK - 1) / this.flickTicks);
      if (this.flickK >= this.flickTicks) {
         this.flick = false;
         this.velocity = 0.0F;
         this.flickFrac = 1.0F;
         return arg1_mc53e8fe98f78ec38;
      } else {
         double local11_16_mc53e8fe98f78ec38 = minJerk((double)this.flickK / this.flickTicks);
         this.flickFrac = (float)((local11_16_mc53e8fe98f78ec38 - local9_14_mc53e8fe98f78ec38) / Math.max(1.0E-6, 1.0 - local9_14_mc53e8fe98f78ec38));
         float local13_17_mc53e8fe98f78ec38 = arg0_mc53e8fe98f78ec38
            + (float)((local11_16_mc53e8fe98f78ec38 - local9_14_mc53e8fe98f78ec38) * this.flickAmp * (1.0 + arg4_mc53e8fe98f78ec38.nextGaussian() * 0.12));
         if (arg1_mc53e8fe98f78ec38 - arg0_mc53e8fe98f78ec38 > 0.0F == local13_17_mc53e8fe98f78ec38 > arg1_mc53e8fe98f78ec38) {
            this.flick = false;
            this.velocity = 0.0F;
            this.flickFrac = 1.0F;
            return arg1_mc53e8fe98f78ec38;
         } else {
            return local13_17_mc53e8fe98f78ec38;
         }
      }
   }

   public void reset() {
      this.velocity = 0.0F;
      this.flick = false;
      this.flickFrac = -1.0F;
   }

   private static double minJerk(double arg0_ma59b287c53074920) {
      arg0_ma59b287c53074920 = Math.max(0.0, Math.min(1.0, arg0_ma59b287c53074920));
      return arg0_ma59b287c53074920
         * arg0_ma59b287c53074920
         * arg0_ma59b287c53074920
         * (10.0 + arg0_ma59b287c53074920 * (-15.0 + 6.0 * arg0_ma59b287c53074920));
   }

   public static float capFor(float arg0_mfcc4eb4f8a4681be, float arg1_mfcc4eb4f8a4681be, float arg2_mfcc4eb4f8a4681be, float arg3_mfcc4eb4f8a4681be) {
      float local4_1_mfcc4eb4f8a4681be = Math.abs(arg0_mfcc4eb4f8a4681be) * arg1_mfcc4eb4f8a4681be;
      if (local4_1_mfcc4eb4f8a4681be < arg2_mfcc4eb4f8a4681be) {
         local4_1_mfcc4eb4f8a4681be = arg2_mfcc4eb4f8a4681be;
      }

      if (local4_1_mfcc4eb4f8a4681be > arg3_mfcc4eb4f8a4681be) {
         local4_1_mfcc4eb4f8a4681be = arg3_mfcc4eb4f8a4681be;
      }

      return local4_1_mfcc4eb4f8a4681be;
   }

   private static float wrap(float arg0_m2db6f132561d2556) {
      arg0_m2db6f132561d2556 %= 360.0F;
      if (arg0_m2db6f132561d2556 >= 180.0F) {
         arg0_m2db6f132561d2556 -= 360.0F;
      }

      if (arg0_m2db6f132561d2556 < -180.0F) {
         arg0_m2db6f132561d2556 += 360.0F;
      }

      return arg0_m2db6f132561d2556;
   }
}
