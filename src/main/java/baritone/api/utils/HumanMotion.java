package baritone.api.utils;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import java.util.Locale;
import java.util.Random;
import net.minecraft.core.BlockPos;

public final class HumanMotion {
   private static final long SALT = new Random().nextLong();

   public static double blockOffset(long arg0_m1c5fadef689d45b7, BlockPos arg1_m1c5fadef689d45b7, int arg2_m1c5fadef689d45b7) {
      return unit(arg0_m1c5fadef689d45b7, arg1_m1c5fadef689d45b7.asLong(), arg2_m1c5fadef689d45b7) * 2.0 - 1.0;
   }

   public static double bellOffset(long arg0_mdff16edc6a8f52c9, BlockPos arg1_mdff16edc6a8f52c9, int arg2_mdff16edc6a8f52c9) {
      long local4_1_mdff16edc6a8f52c9 = arg1_mdff16edc6a8f52c9.asLong();
      return (
               unit(arg0_mdff16edc6a8f52c9, local4_1_mdff16edc6a8f52c9, arg2_mdff16edc6a8f52c9)
                  + unit(arg0_mdff16edc6a8f52c9, local4_1_mdff16edc6a8f52c9, arg2_mdff16edc6a8f52c9 + 31)
                  + unit(arg0_mdff16edc6a8f52c9, local4_1_mdff16edc6a8f52c9, arg2_mdff16edc6a8f52c9 + 67)
            )
            / 1.5
         - 1.0;
   }

   public static void applyPreset(String arg0_m8c4e9279d42a1284) {
      Settings local1_1_m8c4e9279d42a1284 = BaritoneAPI.getSettings();
      switch (arg0_m8c4e9279d42a1284 == null ? "" : arg0_m8c4e9279d42a1284.toLowerCase(Locale.ROOT)) {
         case "новичок":
         case "novice":
            local1_1_m8c4e9279d42a1284.humanJitterDeg.value = 0.05;
            local1_1_m8c4e9279d42a1284.humanWalkOffset.value = 0.15;
            local1_1_m8c4e9279d42a1284.humanAimOffset.value = 0.22;
            local1_1_m8c4e9279d42a1284.humanBreakJitterTicks.value = 4;
            local1_1_m8c4e9279d42a1284.humanJumpJitterTicks.value = 4;
            local1_1_m8c4e9279d42a1284.humanFlySpeedJitter.value = 0.12;
            local1_1_m8c4e9279d42a1284.humanFlySway.value = 0.15;
            local1_1_m8c4e9279d42a1284.humanFlyBob.value = 0.08;
            local1_1_m8c4e9279d42a1284.humanFlyLookWander.value = 16.0;
            local1_1_m8c4e9279d42a1284.humanFlyPauseChance.value = 0.008;
            break;
         case "киберспорт":
         case "esport":
            local1_1_m8c4e9279d42a1284.humanJitterDeg.value = 0.015;
            local1_1_m8c4e9279d42a1284.humanWalkOffset.value = 0.06;
            local1_1_m8c4e9279d42a1284.humanAimOffset.value = 0.1;
            local1_1_m8c4e9279d42a1284.humanBreakJitterTicks.value = 2;
            local1_1_m8c4e9279d42a1284.humanJumpJitterTicks.value = 2;
            local1_1_m8c4e9279d42a1284.humanFlySpeedJitter.value = 0.04;
            local1_1_m8c4e9279d42a1284.humanFlySway.value = 0.06;
            local1_1_m8c4e9279d42a1284.humanFlyBob.value = 0.03;
            local1_1_m8c4e9279d42a1284.humanFlyLookWander.value = 6.0;
            local1_1_m8c4e9279d42a1284.humanFlyPauseChance.value = 0.002;
            break;
         default:
            local1_1_m8c4e9279d42a1284.humanJitterDeg.value = 0.03;
            local1_1_m8c4e9279d42a1284.humanWalkOffset.value = 0.1;
            local1_1_m8c4e9279d42a1284.humanAimOffset.value = 0.15;
            local1_1_m8c4e9279d42a1284.humanBreakJitterTicks.value = 3;
            local1_1_m8c4e9279d42a1284.humanJumpJitterTicks.value = 3;
            local1_1_m8c4e9279d42a1284.humanFlySpeedJitter.value = 0.08;
            local1_1_m8c4e9279d42a1284.humanFlySway.value = 0.12;
            local1_1_m8c4e9279d42a1284.humanFlyBob.value = 0.06;
            local1_1_m8c4e9279d42a1284.humanFlyLookWander.value = 12.0;
            local1_1_m8c4e9279d42a1284.humanFlyPauseChance.value = 0.004;
      }
   }

   private static double lattice(long arg0_md1de64110866165d, long arg1_md1de64110866165d, long arg2_md1de64110866165d) {
      return unit(arg2_md1de64110866165d, arg0_md1de64110866165d * 1609587929392839161L + arg1_md1de64110866165d, 977);
   }

   public static double fieldNoise(double arg0_md9c2d41ece5054e8, double arg1_md9c2d41ece5054e8, double arg2_md9c2d41ece5054e8, long arg3_md9c2d41ece5054e8) {
      double local8_1_md9c2d41ece5054e8 = arg0_md9c2d41ece5054e8 / arg2_md9c2d41ece5054e8;
      double local10_2_md9c2d41ece5054e8 = arg1_md9c2d41ece5054e8 / arg2_md9c2d41ece5054e8;
      long local12_3_md9c2d41ece5054e8 = (long)Math.floor(local8_1_md9c2d41ece5054e8);
      long local14_4_md9c2d41ece5054e8 = (long)Math.floor(local10_2_md9c2d41ece5054e8);
      double local16_5_md9c2d41ece5054e8 = local8_1_md9c2d41ece5054e8 - local12_3_md9c2d41ece5054e8;
      double local18_6_md9c2d41ece5054e8 = local10_2_md9c2d41ece5054e8 - local14_4_md9c2d41ece5054e8;
      local16_5_md9c2d41ece5054e8 = local16_5_md9c2d41ece5054e8 * local16_5_md9c2d41ece5054e8 * (3.0 - 2.0 * local16_5_md9c2d41ece5054e8);
      local18_6_md9c2d41ece5054e8 = local18_6_md9c2d41ece5054e8 * local18_6_md9c2d41ece5054e8 * (3.0 - 2.0 * local18_6_md9c2d41ece5054e8);
      double local20_7_md9c2d41ece5054e8 = lattice(local12_3_md9c2d41ece5054e8, local14_4_md9c2d41ece5054e8, arg3_md9c2d41ece5054e8);
      double local22_8_md9c2d41ece5054e8 = lattice(local12_3_md9c2d41ece5054e8 + 1L, local14_4_md9c2d41ece5054e8, arg3_md9c2d41ece5054e8);
      double local24_9_md9c2d41ece5054e8 = lattice(local12_3_md9c2d41ece5054e8, local14_4_md9c2d41ece5054e8 + 1L, arg3_md9c2d41ece5054e8);
      double local26_10_md9c2d41ece5054e8 = lattice(local12_3_md9c2d41ece5054e8 + 1L, local14_4_md9c2d41ece5054e8 + 1L, arg3_md9c2d41ece5054e8);
      double local28_11_md9c2d41ece5054e8 = (
               local20_7_md9c2d41ece5054e8 * (1.0 - local16_5_md9c2d41ece5054e8) + local22_8_md9c2d41ece5054e8 * local16_5_md9c2d41ece5054e8
            )
            * (1.0 - local18_6_md9c2d41ece5054e8)
         + (local24_9_md9c2d41ece5054e8 * (1.0 - local16_5_md9c2d41ece5054e8) + local26_10_md9c2d41ece5054e8 * local16_5_md9c2d41ece5054e8)
            * local18_6_md9c2d41ece5054e8;
      return local28_11_md9c2d41ece5054e8 * 2.0 - 1.0;
   }

   public static long hash64(String arg0_mecb0af91af5643d3) {
      return HumanPersona.hash64(arg0_mecb0af91af5643d3);
   }

   public static double blockOffset(BlockPos arg0_mcd4536da6585fe46, int arg1_mcd4536da6585fe46) {
      return blockOffset(SALT, arg0_mcd4536da6585fe46, arg1_mcd4536da6585fe46);
   }

   private static double unit(long arg0_m500a8c1d5f7fa6a3, long arg1_m500a8c1d5f7fa6a3, int arg2_m500a8c1d5f7fa6a3) {
      long local5_1_m500a8c1d5f7fa6a3 = arg0_m500a8c1d5f7fa6a3
         ^ arg1_m500a8c1d5f7fa6a3 * -7046029254386353131L + arg2_m500a8c1d5f7fa6a3 * -4417276706812531889L;
      local5_1_m500a8c1d5f7fa6a3 ^= local5_1_m500a8c1d5f7fa6a3 >>> 33;
      local5_1_m500a8c1d5f7fa6a3 *= -49064778989728563L;
      local5_1_m500a8c1d5f7fa6a3 ^= local5_1_m500a8c1d5f7fa6a3 >>> 33;
      return (local5_1_m500a8c1d5f7fa6a3 >>> 11) / 9.007199E15F;
   }

   private HumanMotion() {
   }

   public static final class Pink {
      private final Random rand = new Random();
      private final double corr;
      private double value;

      public double next() {
         this.value = this.value * this.corr + this.rand.nextGaussian() * Math.sqrt(1.0 - this.corr * this.corr);
         if (this.value > 2.5) {
            this.value = 2.5;
         }

         if (this.value < -2.5) {
            this.value = -2.5;
         }

         return this.value;
      }

      public Pink(double arg0_m5133bd1cf66b28ff) {
         this.corr = arg0_m5133bd1cf66b28ff;
      }
   }
}
