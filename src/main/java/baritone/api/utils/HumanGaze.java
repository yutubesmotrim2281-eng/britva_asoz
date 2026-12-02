package baritone.api.utils;

import java.util.Locale;
import java.util.Random;

public final class HumanGaze {
   private final Random rand;
   private HumanGaze.Habits habits;
   private boolean saccade;
   private float sacYaw;
   private float sacPitch;
   private float sacAmp;
   private int sacTicks;
   private int sinceEnd = 1000;
   private int refract;
   private boolean correcting;

   public void reset() {
      this.saccade = false;
      this.correcting = false;
      this.sinceEnd = 1000;
   }

   public HumanGaze(long arg0_m181107e0e7918b33, HumanGaze.Habits arg1_m181107e0e7918b33) {
      this.rand = new Random(arg0_m181107e0e7918b33);
      this.habits = arg1_m181107e0e7918b33;
      this.refract = arg1_m181107e0e7918b33.refractMin;
   }

   private float land(float arg0_m0b12709b6bd584ef) {
      float local2_1_m0b12709b6bd584ef = Math.abs(arg0_m0b12709b6bd584ef);
      double local3_5_m0b12709b6bd584ef = local2_1_m0b12709b6bd584ef > 20.0F ? 0.92 : (local2_1_m0b12709b6bd584ef > 8.0F ? 0.97 : 1.0);
      double local5_8_m0b12709b6bd584ef = local2_1_m0b12709b6bd584ef > 20.0F ? 0.05 : 0.07;
      return (float)(arg0_m0b12709b6bd584ef * clamp(local3_5_m0b12709b6bd584ef + this.rand.nextGaussian() * local5_8_m0b12709b6bd584ef, 0.75, 1.1));
   }

   private void start(
      float arg0_mbf8f48f3d288edd1,
      float arg1_mbf8f48f3d288edd1,
      float arg2_mbf8f48f3d288edd1,
      float arg3_mbf8f48f3d288edd1,
      boolean arg4_mbf8f48f3d288edd1,
      boolean arg5_mbf8f48f3d288edd1
   ) {
      float local7_1_mbf8f48f3d288edd1 = Math.abs(arg2_mbf8f48f3d288edd1);
      this.sacYaw = arg4_mbf8f48f3d288edd1 ? arg0_mbf8f48f3d288edd1 + this.land(arg2_mbf8f48f3d288edd1) : arg0_mbf8f48f3d288edd1;
      this.sacPitch = !arg5_mbf8f48f3d288edd1 && !(local7_1_mbf8f48f3d288edd1 > 20.0F)
         ? arg1_mbf8f48f3d288edd1
         : arg1_mbf8f48f3d288edd1 + (float)(arg3_mbf8f48f3d288edd1 * clamp(1.0 + this.rand.nextGaussian() * 0.08, 0.8, 1.1));
      this.sacAmp = Math.max(local7_1_mbf8f48f3d288edd1, Math.abs(arg3_mbf8f48f3d288edd1));
      this.correcting = arg4_mbf8f48f3d288edd1 && local7_1_mbf8f48f3d288edd1 > 20.0F;
      this.saccade = true;
      this.sacTicks = 0;
   }

   public boolean inSaccade() {
      return this.saccade;
   }

   private static double clamp(double arg0_m0d4b8e7a54f23956, double arg1_m0d4b8e7a54f23956, double arg2_m0d4b8e7a54f23956) {
      return arg0_m0d4b8e7a54f23956 < arg1_m0d4b8e7a54f23956 ? arg1_m0d4b8e7a54f23956 : Math.min(arg0_m0d4b8e7a54f23956, arg2_m0d4b8e7a54f23956);
   }

   public float[] target(
      float arg0_me25d7dfb3b5b3fdb,
      float arg1_me25d7dfb3b5b3fdb,
      float arg2_me25d7dfb3b5b3fdb,
      float arg3_me25d7dfb3b5b3fdb,
      HumanGaze.Mode arg4_me25d7dfb3b5b3fdb
   ) {
      if (arg4_me25d7dfb3b5b3fdb == HumanGaze.Mode.SWIM) {
         float[] local6_1_me25d7dfb3b5b3fdb = this.target(
            arg0_me25d7dfb3b5b3fdb, arg1_me25d7dfb3b5b3fdb, arg2_me25d7dfb3b5b3fdb, arg1_me25d7dfb3b5b3fdb, HumanGaze.Mode.FREE
         );
         return new float[]{local6_1_me25d7dfb3b5b3fdb[0], arg3_me25d7dfb3b5b3fdb};
      }

      float local6_3_me25d7dfb3b5b3fdb = wrap(arg2_me25d7dfb3b5b3fdb - arg0_me25d7dfb3b5b3fdb);
      float local7_4_me25d7dfb3b5b3fdb = arg3_me25d7dfb3b5b3fdb - arg1_me25d7dfb3b5b3fdb;
      if (arg4_me25d7dfb3b5b3fdb == HumanGaze.Mode.PRECISE) {
         this.saccade = false;
         this.correcting = false;
         this.sinceEnd = 1000;
         return new float[]{arg0_me25d7dfb3b5b3fdb + local6_3_me25d7dfb3b5b3fdb, arg3_me25d7dfb3b5b3fdb};
      }

      HumanGaze.Habits local8_6_me25d7dfb3b5b3fdb = this.habits;
      boolean local9_9_me25d7dfb3b5b3fdb = arg4_me25d7dfb3b5b3fdb == HumanGaze.Mode.STAND;
      float local10_12_me25d7dfb3b5b3fdb = local9_9_me25d7dfb3b5b3fdb ? local8_6_me25d7dfb3b5b3fdb.deadStand : local8_6_me25d7dfb3b5b3fdb.deadFree;
      float local11_15_me25d7dfb3b5b3fdb = local9_9_me25d7dfb3b5b3fdb ? local8_6_me25d7dfb3b5b3fdb.deadPitch * 2.0F : local8_6_me25d7dfb3b5b3fdb.deadPitch;
      if (this.saccade) {
         this.sacTicks++;
         float local12_16_me25d7dfb3b5b3fdb = Math.abs(wrap(arg2_me25d7dfb3b5b3fdb - this.sacYaw));
         if (local12_16_me25d7dfb3b5b3fdb > Math.max(10.0F, 0.4F * this.sacAmp)) {
            this.start(arg0_me25d7dfb3b5b3fdb, arg1_me25d7dfb3b5b3fdb, local6_3_me25d7dfb3b5b3fdb, local7_4_me25d7dfb3b5b3fdb, true, true);
            return new float[]{this.sacYaw, this.sacPitch};
         }

         boolean local13_20_me25d7dfb3b5b3fdb = Math.abs(wrap(this.sacYaw - arg0_me25d7dfb3b5b3fdb)) < 0.35F
            && Math.abs(this.sacPitch - arg1_me25d7dfb3b5b3fdb) < 0.35F;
         if (!local13_20_me25d7dfb3b5b3fdb && this.sacTicks <= 14) {
            return new float[]{this.sacYaw, this.sacPitch};
         }

         this.saccade = false;
         this.sinceEnd = 0;
         this.refract = local8_6_me25d7dfb3b5b3fdb.refractMin
            + (local8_6_me25d7dfb3b5b3fdb.refractSpan > 0 ? this.rand.nextInt(local8_6_me25d7dfb3b5b3fdb.refractSpan + 1) : 0);
      }

      this.sinceEnd++;
      float local12_25_me25d7dfb3b5b3fdb = Math.abs(local6_3_me25d7dfb3b5b3fdb);
      float local13_26_me25d7dfb3b5b3fdb = Math.abs(local7_4_me25d7dfb3b5b3fdb);
      if (local12_25_me25d7dfb3b5b3fdb > local8_6_me25d7dfb3b5b3fdb.bigErr) {
         this.start(arg0_me25d7dfb3b5b3fdb, arg1_me25d7dfb3b5b3fdb, local6_3_me25d7dfb3b5b3fdb, local7_4_me25d7dfb3b5b3fdb, true, true);
         return new float[]{this.sacYaw, this.sacPitch};
      }

      if (this.sinceEnd >= this.refract) {
         float local14_30_me25d7dfb3b5b3fdb = this.correcting ? Math.max(2.5F, 0.45F * local10_12_me25d7dfb3b5b3fdb) : local10_12_me25d7dfb3b5b3fdb;
         boolean local15_33_me25d7dfb3b5b3fdb = local12_25_me25d7dfb3b5b3fdb > local14_30_me25d7dfb3b5b3fdb;
         boolean local16_36_me25d7dfb3b5b3fdb = local13_26_me25d7dfb3b5b3fdb > local11_15_me25d7dfb3b5b3fdb;
         if (!local15_33_me25d7dfb3b5b3fdb
            && !local9_9_me25d7dfb3b5b3fdb
            && local12_25_me25d7dfb3b5b3fdb > 1.5F
            && this.rand.nextFloat() < local8_6_me25d7dfb3b5b3fdb.driftChance) {
            local15_33_me25d7dfb3b5b3fdb = true;
         }

         if (local15_33_me25d7dfb3b5b3fdb || local16_36_me25d7dfb3b5b3fdb) {
            this.start(
               arg0_me25d7dfb3b5b3fdb,
               arg1_me25d7dfb3b5b3fdb,
               local6_3_me25d7dfb3b5b3fdb,
               local7_4_me25d7dfb3b5b3fdb,
               local15_33_me25d7dfb3b5b3fdb,
               local16_36_me25d7dfb3b5b3fdb || local13_26_me25d7dfb3b5b3fdb > 0.5F * local11_15_me25d7dfb3b5b3fdb
            );
            return new float[]{this.sacYaw, this.sacPitch};
         }
      }

      return new float[]{arg0_me25d7dfb3b5b3fdb, arg1_me25d7dfb3b5b3fdb};
   }

   public void habits(HumanGaze.Habits arg0_m0b922001b357bfb5) {
      this.habits = arg0_m0b922001b357bfb5;
   }

   private static float wrap(float arg0_m26c9ff66c8e8b48c) {
      arg0_m26c9ff66c8e8b48c %= 360.0F;
      if (arg0_m26c9ff66c8e8b48c >= 180.0F) {
         arg0_m26c9ff66c8e8b48c -= 360.0F;
      }

      if (arg0_m26c9ff66c8e8b48c < -180.0F) {
         arg0_m26c9ff66c8e8b48c += 360.0F;
      }

      return arg0_m26c9ff66c8e8b48c;
   }

   public HumanGaze.Habits habits() {
      return this.habits;
   }

   public static final class Habits {
      public final float deadFree;
      public final float deadStand;
      public final float deadPitch;
      public final float bigErr;
      public final int refractMin;
      public final int refractSpan;
      public final float driftChance;

      public Habits(
         float arg0_m4e438003ba05cb31,
         float arg1_m4e438003ba05cb31,
         float arg2_m4e438003ba05cb31,
         float arg3_m4e438003ba05cb31,
         int arg4_m4e438003ba05cb31,
         int arg5_m4e438003ba05cb31,
         float arg6_m4e438003ba05cb31
      ) {
         this.deadFree = arg0_m4e438003ba05cb31;
         this.deadStand = arg1_m4e438003ba05cb31;
         this.deadPitch = arg2_m4e438003ba05cb31;
         this.bigErr = arg3_m4e438003ba05cb31;
         this.refractMin = arg4_m4e438003ba05cb31;
         this.refractSpan = arg5_m4e438003ba05cb31;
         this.driftChance = arg6_m4e438003ba05cb31;
      }

      @Override
      public String toString() {
         return String.format(
            Locale.ROOT,
            "gaze[dead=%.1f/%.1f p=%.1f big=%.0f refr=%d+%d drift=%.2f]",
            this.deadFree,
            this.deadStand,
            this.deadPitch,
            this.bigErr,
            this.refractMin,
            this.refractSpan,
            this.driftChance
         );
      }
   }

   public enum Mode {
      PRECISE,
      FREE,
      STAND,
      SWIM;

      public char code() {
         return (char)(this == PRECISE ? 'P' : (this == FREE ? 'F' : (this == SWIM ? 'W' : 'S')));
      }
   }
}
