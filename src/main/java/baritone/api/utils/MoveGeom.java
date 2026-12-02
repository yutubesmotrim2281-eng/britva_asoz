package baritone.api.utils;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class MoveGeom {
   public static final int K_W = 1;
   public static final int K_A = 2;
   public static final int K_D = 4;
   public static final int K_SPRINT = 8;
   public static final int K_JUMP = 16;
   public static final int K_EDGE = 32;
   public static final int K_S = 64;
   public static final double SLIPPERY = 0.7;
   public static final double CHAIN_SAFE_DROP = 3.0;
   public static final double DIRECT_SAFE_DROP = 2.0;
   public static final double FRICTION_DEFAULT = 0.6;
   private static final ConcurrentHashMap<Long, Double> FLAT_SPEED = new ConcurrentHashMap<>();
   public static final double JUMP_GRAB_FROM = 2.2;
   public static final double JUMP_GRAB_MARGIN = 0.03;
   public static final int AIR_HOLD = 0;
   public static final int AIR_NONE = 1;
   public static final int AIR_AIM = 2;
   public static final int AIR_FALL = 3;
   public static final double FALL_AIR_NEAR = 1.2;
   public static final int PLANNED_ASCENT = -2;
   public static final float CORNER_FACE_ERR = 25.0F;
   public static final double CORNER_FACE_FLAT = 1.6;
   private static final double AIR_DRAG = 0.91;
   public static final double FALL_LAND_DEAD = Double.parseDouble(System.getProperty("exec.fallLandDead", "0.25"));
   public static final int FLY_W = 0;
   public static final int FLY_NONE = 1;
   public static final int FLY_LAND = 2;
   private static final int FLIGHT_MAX = 26;
   public static Consumer<String> flightTrace;
   public static boolean TRACE_SUB;
   public static final double LAND_FIRM = 0.1;
   private static final int LAND_NONE = 0;
   private static final int LAND_W = 1;
   private static final int LAND_W_CLEAN = 2;
   public static final int STEP_CLEAN = 0;
   public static final int STEP_EARLY = 1;
   public static final int STEP_LATE = 2;
   public static final int STEP_LONG = 3;
   public static final int STEP_MISS = 4;
   public static final int STEP_ONTOP = 5;
   public static final float JUMP_YAW_SLACK = 3.0F;
   public static final double SWIM_DEPTH = 1.75;
   public static final double SWIM_BUMP_DEPTH = 1.0;
   public static final double SWIM_FREE_GAZE_LANE = 1.0;
   public static final double KNOCK_SAFE_DROP = 2.9;
   public static final int K_SNEAK = 128;
   public static final double DIVE_MAX_DEPTH = 6.0;
   public static final double DIVE_FEET = 0.45;
   public static final double SWIM_SPEED = 0.196;
   public static final int DIVE_TIMEOUT = 80;
   public static final double STEP_WALL_OFFSET = 0.1;
   public static final double SWIM_NEAR = 2.5;
   public static final boolean STEP_NO_FACE_TURN = !"false".equals(System.getProperty("move.stepNoFaceTurn"));
   public static final boolean EARLY_LATE = !"false".equals(System.getProperty("move.earlyLate"));
   private static final double EARLY_LATE_DIST = 1.0;
   public static final boolean BACK_STEER = !"false".equals(System.getProperty("move.backSteer"));

   public static boolean fallGuard(
      Voxels arg0_m2bd17ccfea928e27,
      double arg1_m2bd17ccfea928e27,
      double arg2_m2bd17ccfea928e27,
      double arg3_m2bd17ccfea928e27,
      double arg4_m2bd17ccfea928e27,
      double arg5_m2bd17ccfea928e27,
      float arg6_m2bd17ccfea928e27,
      float arg7_m2bd17ccfea928e27,
      float arg8_m2bd17ccfea928e27,
      boolean arg9_m2bd17ccfea928e27,
      boolean arg10_m2bd17ccfea928e27,
      double arg11_m2bd17ccfea928e27,
      MoveGeom.CellTest arg12_m2bd17ccfea928e27,
      MoveGeom.LandingPlan arg13_m2bd17ccfea928e27,
      double arg14_m2bd17ccfea928e27,
      double arg15_m2bd17ccfea928e27
   ) {
      return fallGuard(
         arg0_m2bd17ccfea928e27,
         arg1_m2bd17ccfea928e27,
         arg2_m2bd17ccfea928e27,
         arg3_m2bd17ccfea928e27,
         arg4_m2bd17ccfea928e27,
         arg5_m2bd17ccfea928e27,
         arg6_m2bd17ccfea928e27,
         arg7_m2bd17ccfea928e27,
         arg8_m2bd17ccfea928e27,
         arg9_m2bd17ccfea928e27,
         arg10_m2bd17ccfea928e27,
         arg11_m2bd17ccfea928e27,
         arg12_m2bd17ccfea928e27,
         arg13_m2bd17ccfea928e27,
         arg14_m2bd17ccfea928e27,
         arg15_m2bd17ccfea928e27,
         0.0,
         0.0
      );
   }

   public static boolean dipSkim(
      Voxels arg0_m86da3b4d361c627e,
      int arg1_m86da3b4d361c627e,
      int arg2_m86da3b4d361c627e,
      int arg3_m86da3b4d361c627e,
      double arg4_m86da3b4d361c627e,
      double arg5_m86da3b4d361c627e
   ) {
      int local8_4_m86da3b4d361c627e = arg4_m86da3b4d361c627e > 0.35 ? 1 : (arg4_m86da3b4d361c627e < -0.35 ? -1 : 0);
      int local9_8_m86da3b4d361c627e = arg5_m86da3b4d361c627e > 0.35 ? 1 : (arg5_m86da3b4d361c627e < -0.35 ? -1 : 0);
      return local8_4_m86da3b4d361c627e != 0
            && stepOver(arg0_m86da3b4d361c627e, arg1_m86da3b4d361c627e + local8_4_m86da3b4d361c627e, arg2_m86da3b4d361c627e, arg3_m86da3b4d361c627e)
         || local9_8_m86da3b4d361c627e != 0
            && stepOver(arg0_m86da3b4d361c627e, arg1_m86da3b4d361c627e, arg2_m86da3b4d361c627e, arg3_m86da3b4d361c627e + local9_8_m86da3b4d361c627e)
         || local8_4_m86da3b4d361c627e != 0
            && local9_8_m86da3b4d361c627e != 0
            && stepOver(
               arg0_m86da3b4d361c627e,
               arg1_m86da3b4d361c627e + local8_4_m86da3b4d361c627e,
               arg2_m86da3b4d361c627e,
               arg3_m86da3b4d361c627e + local9_8_m86da3b4d361c627e
            );
   }

   public static int landKeys(
      Voxels arg0_m0e361c6629a3145c,
      double arg1_m0e361c6629a3145c,
      double arg2_m0e361c6629a3145c,
      double arg3_m0e361c6629a3145c,
      double arg4_m0e361c6629a3145c,
      double arg5_m0e361c6629a3145c,
      double arg6_m0e361c6629a3145c,
      float arg7_m0e361c6629a3145c,
      boolean arg8_m0e361c6629a3145c,
      boolean arg9_m0e361c6629a3145c,
      int arg10_m0e361c6629a3145c,
      int arg11_m0e361c6629a3145c,
      int arg12_m0e361c6629a3145c
   ) {
      double local19_1_m0e361c6629a3145c = Math.toRadians(arg7_m0e361c6629a3145c);
      double local21_2_m0e361c6629a3145c = -Math.sin(local19_1_m0e361c6629a3145c);
      double local23_3_m0e361c6629a3145c = Math.cos(local19_1_m0e361c6629a3145c);
      boolean local25_6_m0e361c6629a3145c = landChoice(
            arg0_m0e361c6629a3145c,
            arg1_m0e361c6629a3145c,
            arg2_m0e361c6629a3145c,
            arg3_m0e361c6629a3145c,
            arg4_m0e361c6629a3145c,
            arg5_m0e361c6629a3145c,
            arg6_m0e361c6629a3145c,
            local21_2_m0e361c6629a3145c,
            local23_3_m0e361c6629a3145c,
            arg8_m0e361c6629a3145c,
            arg9_m0e361c6629a3145c,
            arg10_m0e361c6629a3145c,
            arg11_m0e361c6629a3145c,
            arg12_m0e361c6629a3145c
         )
         != 0;
      int local26_7_m0e361c6629a3145c = airStrafe(
         arg1_m0e361c6629a3145c,
         arg3_m0e361c6629a3145c,
         local21_2_m0e361c6629a3145c,
         local23_3_m0e361c6629a3145c,
         arg10_m0e361c6629a3145c + 0.5,
         arg12_m0e361c6629a3145c + 0.5
      );
      return (local25_6_m0e361c6629a3145c ? 1 : 0) | (local26_7_m0e361c6629a3145c > 0 ? 2 : (local26_7_m0e361c6629a3145c < 0 ? 4 : 0));
   }

   public static int fallTicks(double arg0_me00794c1c6be137a, double arg1_me00794c1c6be137a, double arg2_me00794c1c6be137a) {
      int local6_1_me00794c1c6be137a;
      for (local6_1_me00794c1c6be137a = 0;
         arg0_me00794c1c6be137a > arg2_me00794c1c6be137a + 0.001 && local6_1_me00794c1c6be137a < 60;
         local6_1_me00794c1c6be137a++
      ) {
         arg0_me00794c1c6be137a += arg1_me00794c1c6be137a;
         arg1_me00794c1c6be137a = (arg1_me00794c1c6be137a - 0.08) * 0.98;
      }

      return Math.max(1, local6_1_me00794c1c6be137a);
   }

   public static float wrapDegrees(float arg0_m5c2c30fce72a65aa) {
      float local1_1_m5c2c30fce72a65aa = arg0_m5c2c30fce72a65aa % 360.0F;
      if (local1_1_m5c2c30fce72a65aa >= 180.0F) {
         local1_1_m5c2c30fce72a65aa -= 360.0F;
      }

      if (local1_1_m5c2c30fce72a65aa < -180.0F) {
         local1_1_m5c2c30fce72a65aa += 360.0F;
      }

      return local1_1_m5c2c30fce72a65aa;
   }

   public static MoveGeom.LandingPlan pathPlan(
      int[][] arg0_ma6c0bd4770cb8d4f, int[][] arg1_ma6c0bd4770cb8d4f, MoveGeom.CellTest arg2_ma6c0bd4770cb8d4f, double arg3_ma6c0bd4770cb8d4f
   ) {
      int local5_1_ma6c0bd4770cb8d4f = Math.min(arg0_ma6c0bd4770cb8d4f.length, arg1_ma6c0bd4770cb8d4f.length);
      int[][] local6_2_ma6c0bd4770cb8d4f = new int[local5_1_ma6c0bd4770cb8d4f][];
      double[] local7_3_ma6c0bd4770cb8d4f = new double[local5_1_ma6c0bd4770cb8d4f];
      double[] local8_4_ma6c0bd4770cb8d4f = new double[local5_1_ma6c0bd4770cb8d4f];
      int local9_5_ma6c0bd4770cb8d4f = 0;

      for (int local10_6_ma6c0bd4770cb8d4f = 0; local10_6_ma6c0bd4770cb8d4f < local5_1_ma6c0bd4770cb8d4f; local10_6_ma6c0bd4770cb8d4f++) {
         int[] local11_7_ma6c0bd4770cb8d4f = arg0_ma6c0bd4770cb8d4f[local10_6_ma6c0bd4770cb8d4f];
         int[] local12_8_ma6c0bd4770cb8d4f = arg1_ma6c0bd4770cb8d4f[local10_6_ma6c0bd4770cb8d4f];
         if (local11_7_ma6c0bd4770cb8d4f == null || local12_8_ma6c0bd4770cb8d4f == null) {
            break;
         }

         double local15_10_ma6c0bd4770cb8d4f = -1.0;
         double local13_11_ma6c0bd4770cb8d4f;
         if (local12_8_ma6c0bd4770cb8d4f[1] < local11_7_ma6c0bd4770cb8d4f[1]) {
            local13_11_ma6c0bd4770cb8d4f = local11_7_ma6c0bd4770cb8d4f[1] - local12_8_ma6c0bd4770cb8d4f[1];
            double local17_12_ma6c0bd4770cb8d4f = arg0_ma6c0bd4770cb8d4f[0][1] - local12_8_ma6c0bd4770cb8d4f[1];
            if (local10_6_ma6c0bd4770cb8d4f > 0
               && local17_12_ma6c0bd4770cb8d4f > local13_11_ma6c0bd4770cb8d4f
               && local17_12_ma6c0bd4770cb8d4f <= arg3_ma6c0bd4770cb8d4f) {
               local15_10_ma6c0bd4770cb8d4f = local17_12_ma6c0bd4770cb8d4f;
            }
         } else {
            if (local12_8_ma6c0bd4770cb8d4f[1] <= local11_7_ma6c0bd4770cb8d4f[1]
               && (
                  arg2_ma6c0bd4770cb8d4f == null
                     || !arg2_ma6c0bd4770cb8d4f.test(local12_8_ma6c0bd4770cb8d4f[0], local12_8_ma6c0bd4770cb8d4f[1], local12_8_ma6c0bd4770cb8d4f[2])
               )) {
               continue;
            }

            local13_11_ma6c0bd4770cb8d4f = 0.0;
         }

         local6_2_ma6c0bd4770cb8d4f[local9_5_ma6c0bd4770cb8d4f] = local12_8_ma6c0bd4770cb8d4f;
         local7_3_ma6c0bd4770cb8d4f[local9_5_ma6c0bd4770cb8d4f] = local13_11_ma6c0bd4770cb8d4f;
         local8_4_ma6c0bd4770cb8d4f[local9_5_ma6c0bd4770cb8d4f] = local15_10_ma6c0bd4770cb8d4f;
         local9_5_ma6c0bd4770cb8d4f++;
      }

      int local10_19_ma6c0bd4770cb8d4f = local9_5_ma6c0bd4770cb8d4f;
      return (arg4_m35f599a2e371454d, arg5_m35f599a2e371454d, arg6_m35f599a2e371454d) -> {
         double local7_1_m35f599a2e371454d = -1.0;

         for (int local9_2_m35f599a2e371454d = 0; local9_2_m35f599a2e371454d < local10_19_ma6c0bd4770cb8d4f; local9_2_m35f599a2e371454d++) {
            int[] local10_3_m35f599a2e371454d = local6_2_ma6c0bd4770cb8d4f[local9_2_m35f599a2e371454d];
            if (Math.abs(local10_3_m35f599a2e371454d[0] - arg4_m35f599a2e371454d) <= 1
               && Math.abs(local10_3_m35f599a2e371454d[2] - arg6_m35f599a2e371454d) <= 1
               && Math.abs(local10_3_m35f599a2e371454d[1] - arg5_m35f599a2e371454d) <= 1) {
               local7_1_m35f599a2e371454d = Math.max(
                  local7_1_m35f599a2e371454d,
                  local7_3_ma6c0bd4770cb8d4f[local9_2_m35f599a2e371454d] + (local10_3_m35f599a2e371454d[1] - arg5_m35f599a2e371454d)
               );
               if (local8_4_ma6c0bd4770cb8d4f[local9_2_m35f599a2e371454d] >= 0.0 && local10_3_m35f599a2e371454d[1] == arg5_m35f599a2e371454d) {
                  local7_1_m35f599a2e371454d = Math.max(local7_1_m35f599a2e371454d, local8_4_ma6c0bd4770cb8d4f[local9_2_m35f599a2e371454d]);
               }
            }
         }

         return local7_1_m35f599a2e371454d;
      };
   }

   private static boolean canFall(
      Voxels arg0_m4e877c14dd269091,
      double arg1_m4e877c14dd269091,
      double arg2_m4e877c14dd269091,
      double arg3_m4e877c14dd269091,
      double arg4_m4e877c14dd269091,
      double arg5_m4e877c14dd269091,
      double arg6_m4e877c14dd269091
   ) {
      return arg0_m4e877c14dd269091.boxFree(
         arg1_m4e877c14dd269091 - 0.3 + 1.0E-7 + arg4_m4e877c14dd269091,
         arg2_m4e877c14dd269091 - arg6_m4e877c14dd269091 - 1.0E-7,
         arg3_m4e877c14dd269091 - 0.3 + 1.0E-7 + arg5_m4e877c14dd269091,
         arg1_m4e877c14dd269091 + 0.3 - 1.0E-7 + arg4_m4e877c14dd269091,
         arg2_m4e877c14dd269091,
         arg3_m4e877c14dd269091 + 0.3 - 1.0E-7 + arg5_m4e877c14dd269091
      );
   }

   public static boolean diveWanted(
      Voxels arg0_m407aa74b9aa3f656,
      double arg1_m407aa74b9aa3f656,
      double arg2_m407aa74b9aa3f656,
      double arg3_m407aa74b9aa3f656,
      double arg4_m407aa74b9aa3f656,
      double arg5_m407aa74b9aa3f656,
      double arg6_m407aa74b9aa3f656,
      int arg7_m407aa74b9aa3f656,
      boolean arg8_m407aa74b9aa3f656
   ) {
      return diveWanted(
         arg0_m407aa74b9aa3f656,
         arg1_m407aa74b9aa3f656,
         arg2_m407aa74b9aa3f656,
         arg3_m407aa74b9aa3f656,
         arg4_m407aa74b9aa3f656,
         arg5_m407aa74b9aa3f656,
         arg6_m407aa74b9aa3f656,
         arg7_m407aa74b9aa3f656,
         arg8_m407aa74b9aa3f656,
         false
      );
   }

   private static boolean stepDrop(Voxels arg0_m7a46ca69677701c0, int arg1_m7a46ca69677701c0, int arg2_m7a46ca69677701c0, int arg3_m7a46ca69677701c0) {
      if (!stepWall(arg0_m7a46ca69677701c0, arg1_m7a46ca69677701c0, arg2_m7a46ca69677701c0, arg3_m7a46ca69677701c0)
         && !arg0_m7a46ca69677701c0.solid(arg1_m7a46ca69677701c0, arg2_m7a46ca69677701c0 - 1, arg3_m7a46ca69677701c0)) {
         for (int local4_3_m7a46ca69677701c0 = 1; local4_3_m7a46ca69677701c0 <= 3; local4_3_m7a46ca69677701c0++) {
            if (arg0_m7a46ca69677701c0.fluid(arg1_m7a46ca69677701c0, arg2_m7a46ca69677701c0 - local4_3_m7a46ca69677701c0, arg3_m7a46ca69677701c0)) {
               return true;
            }

            if (local4_3_m7a46ca69677701c0 > 1
               && arg0_m7a46ca69677701c0.solid(arg1_m7a46ca69677701c0, arg2_m7a46ca69677701c0 - local4_3_m7a46ca69677701c0, arg3_m7a46ca69677701c0)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static double diveStart(double arg0_m752bb57ce26aaec4) {
      return Math.max(2.0, Math.min(4.5, 0.77 * arg0_m752bb57ce26aaec4 + 1.4));
   }

   private static boolean feetWet(Voxels arg0_md8698aa875afa2df, double arg1_md8698aa875afa2df, double arg2_md8698aa875afa2df, double arg3_md8698aa875afa2df) {
      for (int local7_1_md8698aa875afa2df = floor(arg1_md8698aa875afa2df - 0.299);
         local7_1_md8698aa875afa2df <= floor(arg1_md8698aa875afa2df + 0.299);
         local7_1_md8698aa875afa2df++
      ) {
         for (int local8_2_md8698aa875afa2df = floor(arg3_md8698aa875afa2df - 0.299);
            local8_2_md8698aa875afa2df <= floor(arg3_md8698aa875afa2df + 0.299);
            local8_2_md8698aa875afa2df++
         ) {
            for (int local9_3_md8698aa875afa2df = floor(arg2_md8698aa875afa2df + 0.001);
               local9_3_md8698aa875afa2df <= floor(arg2_md8698aa875afa2df + 0.5);
               local9_3_md8698aa875afa2df++
            ) {
               if (arg0_md8698aa875afa2df.fluid(local7_1_md8698aa875afa2df, local9_3_md8698aa875afa2df, local8_2_md8698aa875afa2df)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static double[] inputDir(double arg0_m0a860b5f462aa0c8, double arg1_m0a860b5f462aa0c8, boolean arg2_m0a860b5f462aa0c8, int arg3_m0a860b5f462aa0c8) {
      double local6_3_m0a860b5f462aa0c8 = arg2_m0a860b5f462aa0c8 ? 0.98 : 0.0;
      double local8_4_m0a860b5f462aa0c8 = arg3_m0a860b5f462aa0c8 * 0.98;
      double local10_5_m0a860b5f462aa0c8 = Math.sqrt(
         local6_3_m0a860b5f462aa0c8 * local6_3_m0a860b5f462aa0c8 + local8_4_m0a860b5f462aa0c8 * local8_4_m0a860b5f462aa0c8
      );
      if (local10_5_m0a860b5f462aa0c8 > 1.0) {
         local6_3_m0a860b5f462aa0c8 /= local10_5_m0a860b5f462aa0c8;
         local8_4_m0a860b5f462aa0c8 /= local10_5_m0a860b5f462aa0c8;
      }

      return new double[]{
         local8_4_m0a860b5f462aa0c8 * arg1_m0a860b5f462aa0c8 + local6_3_m0a860b5f462aa0c8 * arg0_m0a860b5f462aa0c8,
         local6_3_m0a860b5f462aa0c8 * arg1_m0a860b5f462aa0c8 - local8_4_m0a860b5f462aa0c8 * arg0_m0a860b5f462aa0c8
      };
   }

   public static boolean pickupReach(
      double arg0_me05adc231dddbc22,
      double arg1_me05adc231dddbc22,
      double arg2_me05adc231dddbc22,
      double arg3_me05adc231dddbc22,
      double arg4_me05adc231dddbc22,
      double arg5_me05adc231dddbc22,
      double arg6_me05adc231dddbc22
   ) {
      return Math.abs(arg4_me05adc231dddbc22 - arg0_me05adc231dddbc22) < 1.425
         && Math.abs(arg6_me05adc231dddbc22 - arg2_me05adc231dddbc22) < 1.425
         && arg5_me05adc231dddbc22 + 0.25 > arg1_me05adc231dddbc22 - 0.5
         && arg5_me05adc231dddbc22 < arg1_me05adc231dddbc22 + arg3_me05adc231dddbc22 + 0.5;
   }

   public static int simulate(
      Voxels arg0_m5f92129174da4a9f,
      double arg1_m5f92129174da4a9f,
      double arg2_m5f92129174da4a9f,
      double arg3_m5f92129174da4a9f,
      double arg4_m5f92129174da4a9f,
      double arg5_m5f92129174da4a9f,
      double arg6_m5f92129174da4a9f,
      double arg7_m5f92129174da4a9f,
      double arg8_m5f92129174da4a9f,
      double arg9_m5f92129174da4a9f,
      boolean arg10_m5f92129174da4a9f,
      boolean arg11_m5f92129174da4a9f,
      double arg12_m5f92129174da4a9f,
      MoveGeom.CellTest arg13_m5f92129174da4a9f,
      MoveGeom.LandingPlan arg14_m5f92129174da4a9f,
      double arg15_m5f92129174da4a9f,
      double arg16_m5f92129174da4a9f,
      int arg17_m5f92129174da4a9f,
      double arg18_m5f92129174da4a9f,
      double arg19_m5f92129174da4a9f
   ) {
      return simulate(
         arg0_m5f92129174da4a9f,
         arg1_m5f92129174da4a9f,
         arg2_m5f92129174da4a9f,
         arg3_m5f92129174da4a9f,
         arg4_m5f92129174da4a9f,
         arg5_m5f92129174da4a9f,
         arg6_m5f92129174da4a9f,
         arg7_m5f92129174da4a9f,
         arg8_m5f92129174da4a9f,
         arg9_m5f92129174da4a9f,
         arg10_m5f92129174da4a9f,
         arg11_m5f92129174da4a9f,
         arg12_m5f92129174da4a9f,
         arg13_m5f92129174da4a9f,
         arg14_m5f92129174da4a9f,
         Double.isNaN(arg15_m5f92129174da4a9f) ? null : new double[]{arg15_m5f92129174da4a9f, arg16_m5f92129174da4a9f},
         arg17_m5f92129174da4a9f,
         arg18_m5f92129174da4a9f,
         arg19_m5f92129174da4a9f
      );
   }

   public static boolean cornerFaceJump(
      double arg0_mc634dce88aad2e4e,
      double arg1_mc634dce88aad2e4e,
      float arg2_mc634dce88aad2e4e,
      double arg3_mc634dce88aad2e4e,
      double arg4_mc634dce88aad2e4e,
      boolean arg5_mc634dce88aad2e4e,
      boolean arg6_mc634dce88aad2e4e
   ) {
      if (arg6_mc634dce88aad2e4e) {
         return true;
      }

      double local11_2_mc634dce88aad2e4e = arg3_mc634dce88aad2e4e - arg0_mc634dce88aad2e4e;
      double local13_3_mc634dce88aad2e4e = arg4_mc634dce88aad2e4e - arg1_mc634dce88aad2e4e;
      float local15_4_mc634dce88aad2e4e = Math.abs(
         wrapDegrees((float)Math.toDegrees(Math.atan2(-local11_2_mc634dce88aad2e4e, local13_3_mc634dce88aad2e4e)) - arg2_mc634dce88aad2e4e)
      );
      return local15_4_mc634dce88aad2e4e < 25.0F
         && (
            arg5_mc634dce88aad2e4e
               || Math.sqrt(local11_2_mc634dce88aad2e4e * local11_2_mc634dce88aad2e4e + local13_3_mc634dce88aad2e4e * local13_3_mc634dce88aad2e4e) < 1.6
         );
   }

   public static double[] bodyFit(
      Voxels arg0_m6503088da4148f8e,
      double arg1_m6503088da4148f8e,
      double arg2_m6503088da4148f8e,
      int arg3_m6503088da4148f8e,
      int arg4_m6503088da4148f8e,
      int arg5_m6503088da4148f8e
   ) {
      double local8_1_m6503088da4148f8e = arg3_m6503088da4148f8e + 0.5;
      double local10_2_m6503088da4148f8e = arg5_m6503088da4148f8e + 0.5;
      if (!bodyFits(arg0_m6503088da4148f8e, arg1_m6503088da4148f8e, arg4_m6503088da4148f8e, arg2_m6503088da4148f8e)
         && bodyFits(arg0_m6503088da4148f8e, local8_1_m6503088da4148f8e, arg4_m6503088da4148f8e, local10_2_m6503088da4148f8e)) {
         double local12_5_m6503088da4148f8e = 0.0;
         double local14_6_m6503088da4148f8e = 1.0;

         for (int local16_7_m6503088da4148f8e = 0; local16_7_m6503088da4148f8e < 8; local16_7_m6503088da4148f8e++) {
            double local17_8_m6503088da4148f8e = (local12_5_m6503088da4148f8e + local14_6_m6503088da4148f8e) * 0.5;
            if (bodyFits(
               arg0_m6503088da4148f8e,
               local8_1_m6503088da4148f8e + (arg1_m6503088da4148f8e - local8_1_m6503088da4148f8e) * local17_8_m6503088da4148f8e,
               arg4_m6503088da4148f8e,
               local10_2_m6503088da4148f8e + (arg2_m6503088da4148f8e - local10_2_m6503088da4148f8e) * local17_8_m6503088da4148f8e
            )) {
               local12_5_m6503088da4148f8e = local17_8_m6503088da4148f8e;
            } else {
               local14_6_m6503088da4148f8e = local17_8_m6503088da4148f8e;
            }
         }

         return new double[]{
            local8_1_m6503088da4148f8e + (arg1_m6503088da4148f8e - local8_1_m6503088da4148f8e) * local12_5_m6503088da4148f8e,
            local10_2_m6503088da4148f8e + (arg2_m6503088da4148f8e - local10_2_m6503088da4148f8e) * local12_5_m6503088da4148f8e
         };
      } else {
         return new double[]{arg1_m6503088da4148f8e, arg2_m6503088da4148f8e};
      }
   }

   public static int arriveKeys(
      float arg0_m7ef3885762a8ea37,
      double arg1_m7ef3885762a8ea37,
      double arg2_m7ef3885762a8ea37,
      double arg3_m7ef3885762a8ea37,
      double arg4_m7ef3885762a8ea37,
      double arg5_m7ef3885762a8ea37,
      double arg6_m7ef3885762a8ea37,
      double arg7_m7ef3885762a8ea37,
      double arg8_m7ef3885762a8ea37
   ) {
      return stopKeys(
         arg0_m7ef3885762a8ea37,
         arg1_m7ef3885762a8ea37,
         arg2_m7ef3885762a8ea37,
         arg3_m7ef3885762a8ea37,
         arg4_m7ef3885762a8ea37,
         arg5_m7ef3885762a8ea37,
         arg6_m7ef3885762a8ea37,
         1.0 / (1.0 - arg7_m7ef3885762a8ea37 * 0.91),
         arg8_m7ef3885762a8ea37
      );
   }

   public static boolean glanceRoom(
      Voxels arg0_me5c45490d9848493,
      double arg1_me5c45490d9848493,
      double arg2_me5c45490d9848493,
      double arg3_me5c45490d9848493,
      float arg4_me5c45490d9848493,
      float arg5_me5c45490d9848493,
      double arg6_me5c45490d9848493
   ) {
      double local11_1_me5c45490d9848493 = Math.toRadians(arg4_me5c45490d9848493);
      double local13_2_me5c45490d9848493 = -Math.sin(local11_1_me5c45490d9848493);
      double local15_3_me5c45490d9848493 = Math.cos(local11_1_me5c45490d9848493);
      double local17_4_me5c45490d9848493 = -local15_3_me5c45490d9848493 * arg5_me5c45490d9848493;
      double local19_5_me5c45490d9848493 = local13_2_me5c45490d9848493 * arg5_me5c45490d9848493;
      double local21_6_me5c45490d9848493 = Math.min(16.0, arg6_me5c45490d9848493 - 0.5);

      for (double local23_7_me5c45490d9848493 = 1.0; local23_7_me5c45490d9848493 <= local21_6_me5c45490d9848493 + 0.001; local23_7_me5c45490d9848493++) {
         double local25_8_me5c45490d9848493 = arg1_me5c45490d9848493 + local13_2_me5c45490d9848493 * local23_7_me5c45490d9848493 + local17_4_me5c45490d9848493;
         double local27_9_me5c45490d9848493 = arg3_me5c45490d9848493 + local15_3_me5c45490d9848493 * local23_7_me5c45490d9848493 + local19_5_me5c45490d9848493;
         if (!bodyFits(arg0_me5c45490d9848493, local25_8_me5c45490d9848493, arg2_me5c45490d9848493, local27_9_me5c45490d9848493)
            || arg0_me5c45490d9848493.boxFree(
               local25_8_me5c45490d9848493 - 0.3,
               arg2_me5c45490d9848493 - 0.6,
               local27_9_me5c45490d9848493 - 0.3,
               local25_8_me5c45490d9848493 + 0.3,
               arg2_me5c45490d9848493 - 0.01,
               local27_9_me5c45490d9848493 + 0.3
            )) {
            return false;
         }
      }

      return true;
   }

   public static MoveGeom.Flight jumpFlight(
      Voxels arg0_m25b7e0e95d8ece81,
      double arg1_m25b7e0e95d8ece81,
      double arg2_m25b7e0e95d8ece81,
      double arg3_m25b7e0e95d8ece81,
      double arg4_m25b7e0e95d8ece81,
      double arg5_m25b7e0e95d8ece81,
      float arg6_m25b7e0e95d8ece81,
      float arg7_m25b7e0e95d8ece81,
      double arg8_m25b7e0e95d8ece81,
      boolean arg9_m25b7e0e95d8ece81,
      boolean arg10_m25b7e0e95d8ece81,
      int arg11_m25b7e0e95d8ece81,
      int arg12_m25b7e0e95d8ece81,
      int arg13_m25b7e0e95d8ece81,
      int arg14_m25b7e0e95d8ece81,
      int arg15_m25b7e0e95d8ece81
   ) {
      double local22_1_m25b7e0e95d8ece81 = Math.toRadians(arg6_m25b7e0e95d8ece81);
      double local24_2_m25b7e0e95d8ece81 = -Math.sin(local22_1_m25b7e0e95d8ece81);
      double local26_3_m25b7e0e95d8ece81 = Math.cos(local22_1_m25b7e0e95d8ece81);
      double local28_4_m25b7e0e95d8ece81 = slip(arg0_m25b7e0e95d8ece81, arg1_m25b7e0e95d8ece81, arg2_m25b7e0e95d8ece81, arg3_m25b7e0e95d8ece81);
      boolean local30_7_m25b7e0e95d8ece81 = arg9_m25b7e0e95d8ece81 && !arg10_m25b7e0e95d8ece81;
      double local31_8_m25b7e0e95d8ece81 = arg4_m25b7e0e95d8ece81;
      double local33_9_m25b7e0e95d8ece81 = arg5_m25b7e0e95d8ece81;
      double local35_10_m25b7e0e95d8ece81 = 0.42;
      if (local30_7_m25b7e0e95d8ece81) {
         local31_8_m25b7e0e95d8ece81 += local24_2_m25b7e0e95d8ece81 * 0.2;
         local33_9_m25b7e0e95d8ece81 += local26_3_m25b7e0e95d8ece81 * 0.2;
      }

      double local37_14_m25b7e0e95d8ece81 = groundAccel(
         local30_7_m25b7e0e95d8ece81 ? arg8_m25b7e0e95d8ece81 * 1.3 : arg8_m25b7e0e95d8ece81, local28_4_m25b7e0e95d8ece81
      );
      double[] local39_15_m25b7e0e95d8ece81 = inputDir(local24_2_m25b7e0e95d8ece81, local26_3_m25b7e0e95d8ece81, true, arg11_m25b7e0e95d8ece81);
      local31_8_m25b7e0e95d8ece81 += local39_15_m25b7e0e95d8ece81[0] * local37_14_m25b7e0e95d8ece81;
      local33_9_m25b7e0e95d8ece81 += local39_15_m25b7e0e95d8ece81[1] * local37_14_m25b7e0e95d8ece81;
      MoveGeom.Flight local40_16_m25b7e0e95d8ece81 = new MoveGeom.Flight();
      double local41_17_m25b7e0e95d8ece81 = arg1_m25b7e0e95d8ece81;
      double local43_18_m25b7e0e95d8ece81 = arg2_m25b7e0e95d8ece81;
      double local45_19_m25b7e0e95d8ece81 = arg3_m25b7e0e95d8ece81;
      double local47_20_m25b7e0e95d8ece81 = sweep(
         arg0_m25b7e0e95d8ece81, local41_17_m25b7e0e95d8ece81, local43_18_m25b7e0e95d8ece81, local45_19_m25b7e0e95d8ece81, 1, local35_10_m25b7e0e95d8ece81
      );
      boolean local49_23_m25b7e0e95d8ece81 = Math.abs(local47_20_m25b7e0e95d8ece81 - local35_10_m25b7e0e95d8ece81) > 1.0E-9;
      local43_18_m25b7e0e95d8ece81 += local47_20_m25b7e0e95d8ece81;
      double[] local50_24_m25b7e0e95d8ece81 = moveXZ(
         arg0_m25b7e0e95d8ece81,
         local41_17_m25b7e0e95d8ece81,
         local43_18_m25b7e0e95d8ece81,
         local45_19_m25b7e0e95d8ece81,
         local31_8_m25b7e0e95d8ece81,
         local33_9_m25b7e0e95d8ece81
      );
      boolean local51_27_m25b7e0e95d8ece81 = local50_24_m25b7e0e95d8ece81[2] != 0.0;
      if (local51_27_m25b7e0e95d8ece81) {
         local40_16_m25b7e0e95d8ece81.hit = true;
         local40_16_m25b7e0e95d8ece81.hitTick = 1;
         if (local50_24_m25b7e0e95d8ece81[3] != 0.0) {
            local31_8_m25b7e0e95d8ece81 = 0.0;
         }

         if (local50_24_m25b7e0e95d8ece81[4] != 0.0) {
            local33_9_m25b7e0e95d8ece81 = 0.0;
         }
      }

      arg10_m25b7e0e95d8ece81 = local51_27_m25b7e0e95d8ece81
         && !minorHit(
            local39_15_m25b7e0e95d8ece81[0],
            local39_15_m25b7e0e95d8ece81[1],
            local50_24_m25b7e0e95d8ece81[0] - local41_17_m25b7e0e95d8ece81,
            local50_24_m25b7e0e95d8ece81[1] - local45_19_m25b7e0e95d8ece81
         );
      local41_17_m25b7e0e95d8ece81 = local50_24_m25b7e0e95d8ece81[0];
      local45_19_m25b7e0e95d8ece81 = local50_24_m25b7e0e95d8ece81[1];
      if (local49_23_m25b7e0e95d8ece81) {
         local35_10_m25b7e0e95d8ece81 = 0.0;
      }

      local31_8_m25b7e0e95d8ece81 *= local28_4_m25b7e0e95d8ece81 * 0.91;
      local33_9_m25b7e0e95d8ece81 *= local28_4_m25b7e0e95d8ece81 * 0.91;
      local35_10_m25b7e0e95d8ece81 = (local35_10_m25b7e0e95d8ece81 - 0.08) * 0.98;
      if (arg7_m25b7e0e95d8ece81 != arg6_m25b7e0e95d8ece81) {
         double local52_33_m25b7e0e95d8ece81 = Math.toRadians(arg7_m25b7e0e95d8ece81);
         local24_2_m25b7e0e95d8ece81 = -Math.sin(local52_33_m25b7e0e95d8ece81);
         local26_3_m25b7e0e95d8ece81 = Math.cos(local52_33_m25b7e0e95d8ece81);
      }

      return flyOn(
         arg0_m25b7e0e95d8ece81,
         local41_17_m25b7e0e95d8ece81,
         local43_18_m25b7e0e95d8ece81,
         local45_19_m25b7e0e95d8ece81,
         local31_8_m25b7e0e95d8ece81,
         local35_10_m25b7e0e95d8ece81,
         local33_9_m25b7e0e95d8ece81,
         local24_2_m25b7e0e95d8ece81,
         local26_3_m25b7e0e95d8ece81,
         arg9_m25b7e0e95d8ece81,
         arg10_m25b7e0e95d8ece81,
         arg12_m25b7e0e95d8ece81,
         arg13_m25b7e0e95d8ece81,
         arg14_m25b7e0e95d8ece81,
         arg15_m25b7e0e95d8ece81,
         local40_16_m25b7e0e95d8ece81,
         1,
         false
      );
   }

   public static double stepBlockAhead(
      double arg0_m5104cbc7b87488d8,
      double arg1_m5104cbc7b87488d8,
      double arg2_m5104cbc7b87488d8,
      double arg3_m5104cbc7b87488d8,
      int arg4_m5104cbc7b87488d8,
      int arg5_m5104cbc7b87488d8,
      double arg6_m5104cbc7b87488d8
   ) {
      double local12_1_m5104cbc7b87488d8 = arg4_m5104cbc7b87488d8 - 0.3;
      double local14_2_m5104cbc7b87488d8 = arg4_m5104cbc7b87488d8 + 1.3;
      double local16_3_m5104cbc7b87488d8 = arg5_m5104cbc7b87488d8 - 0.3;
      double local18_4_m5104cbc7b87488d8 = arg5_m5104cbc7b87488d8 + 1.3;
      double local20_5_m5104cbc7b87488d8 = Double.NEGATIVE_INFINITY;
      double local22_6_m5104cbc7b87488d8 = Double.POSITIVE_INFINITY;
      if (Math.abs(arg2_m5104cbc7b87488d8) < 1.0E-9) {
         if (arg0_m5104cbc7b87488d8 <= local12_1_m5104cbc7b87488d8 || arg0_m5104cbc7b87488d8 >= local14_2_m5104cbc7b87488d8) {
            return -1.0;
         }
      } else {
         double local24_9_m5104cbc7b87488d8 = (local12_1_m5104cbc7b87488d8 - arg0_m5104cbc7b87488d8) / arg2_m5104cbc7b87488d8;
         double local26_10_m5104cbc7b87488d8 = (local14_2_m5104cbc7b87488d8 - arg0_m5104cbc7b87488d8) / arg2_m5104cbc7b87488d8;
         local20_5_m5104cbc7b87488d8 = Math.max(local20_5_m5104cbc7b87488d8, Math.min(local24_9_m5104cbc7b87488d8, local26_10_m5104cbc7b87488d8));
         local22_6_m5104cbc7b87488d8 = Math.min(local22_6_m5104cbc7b87488d8, Math.max(local24_9_m5104cbc7b87488d8, local26_10_m5104cbc7b87488d8));
      }

      if (Math.abs(arg3_m5104cbc7b87488d8) < 1.0E-9) {
         if (arg1_m5104cbc7b87488d8 <= local16_3_m5104cbc7b87488d8 || arg1_m5104cbc7b87488d8 >= local18_4_m5104cbc7b87488d8) {
            return -1.0;
         }
      } else {
         double local24_14_m5104cbc7b87488d8 = (local16_3_m5104cbc7b87488d8 - arg1_m5104cbc7b87488d8) / arg3_m5104cbc7b87488d8;
         double local26_15_m5104cbc7b87488d8 = (local18_4_m5104cbc7b87488d8 - arg1_m5104cbc7b87488d8) / arg3_m5104cbc7b87488d8;
         local20_5_m5104cbc7b87488d8 = Math.max(local20_5_m5104cbc7b87488d8, Math.min(local24_14_m5104cbc7b87488d8, local26_15_m5104cbc7b87488d8));
         local22_6_m5104cbc7b87488d8 = Math.min(local22_6_m5104cbc7b87488d8, Math.max(local24_14_m5104cbc7b87488d8, local26_15_m5104cbc7b87488d8));
      }

      if (!(local22_6_m5104cbc7b87488d8 <= local20_5_m5104cbc7b87488d8) && !(local22_6_m5104cbc7b87488d8 <= 0.0)) {
         double local24_19_m5104cbc7b87488d8 = Math.max(0.0, local20_5_m5104cbc7b87488d8);
         return local24_19_m5104cbc7b87488d8 <= arg6_m5104cbc7b87488d8 ? local24_19_m5104cbc7b87488d8 : -1.0;
      } else {
         return -1.0;
      }
   }

   public static double flatSpeed(double arg0_mbc7e304feceafc29, double arg1_mbc7e304feceafc29, boolean arg2_mbc7e304feceafc29) {
      long local5_3_mbc7e304feceafc29 = Math.round(arg0_mbc7e304feceafc29 * 10000.0) << 21
         ^ Math.round(arg1_mbc7e304feceafc29 * 10000.0) << 1
         ^ (arg2_mbc7e304feceafc29 ? 1L : 0L);
      Double local7_4_mbc7e304feceafc29 = FLAT_SPEED.get(local5_3_mbc7e304feceafc29);
      if (local7_4_mbc7e304feceafc29 != null) {
         return local7_4_mbc7e304feceafc29;
      }

      double local8_6_mbc7e304feceafc29 = 0.0;
      double local10_7_mbc7e304feceafc29 = 0.0;
      double local12_8_mbc7e304feceafc29 = 0.0;
      double local14_9_mbc7e304feceafc29 = 0.0;
      double local16_10_mbc7e304feceafc29 = 0.0;
      boolean local18_11_mbc7e304feceafc29 = true;
      int local19_12_mbc7e304feceafc29 = 0;

      for (int local20_13_mbc7e304feceafc29 = 0; local20_13_mbc7e304feceafc29 < 200; local20_13_mbc7e304feceafc29++) {
         if (local20_13_mbc7e304feceafc29 == 100) {
            local16_10_mbc7e304feceafc29 = local14_9_mbc7e304feceafc29;
         }

         if (local19_12_mbc7e304feceafc29 > 0) {
            local19_12_mbc7e304feceafc29--;
         }

         if (arg2_mbc7e304feceafc29 && local18_11_mbc7e304feceafc29 && local19_12_mbc7e304feceafc29 == 0) {
            local10_7_mbc7e304feceafc29 = 0.42;
            local8_6_mbc7e304feceafc29 += 0.2;
            local19_12_mbc7e304feceafc29 = 10;
         }

         double local21_19_mbc7e304feceafc29 = local18_11_mbc7e304feceafc29 ? arg1_mbc7e304feceafc29 : 1.0;
         local8_6_mbc7e304feceafc29 += (local18_11_mbc7e304feceafc29 ? groundAccel(arg0_mbc7e304feceafc29, local21_19_mbc7e304feceafc29) : 0.026) * 0.98;
         local14_9_mbc7e304feceafc29 += local8_6_mbc7e304feceafc29;
         double local23_22_mbc7e304feceafc29 = local12_8_mbc7e304feceafc29 + local10_7_mbc7e304feceafc29;
         boolean local25_25_mbc7e304feceafc29 = local23_22_mbc7e304feceafc29 <= 0.0 && local10_7_mbc7e304feceafc29 <= 0.0;
         local12_8_mbc7e304feceafc29 = local25_25_mbc7e304feceafc29 ? 0.0 : local23_22_mbc7e304feceafc29;
         local10_7_mbc7e304feceafc29 = ((local25_25_mbc7e304feceafc29 ? 0.0 : local10_7_mbc7e304feceafc29) - 0.08) * 0.98;
         local18_11_mbc7e304feceafc29 = local25_25_mbc7e304feceafc29;
         local8_6_mbc7e304feceafc29 *= local21_19_mbc7e304feceafc29 * 0.91;
      }

      double local20_32_mbc7e304feceafc29 = (local14_9_mbc7e304feceafc29 - local16_10_mbc7e304feceafc29) / 100.0;
      if (FLAT_SPEED.size() < 4096) {
         FLAT_SPEED.put(local5_3_mbc7e304feceafc29, local20_32_mbc7e304feceafc29);
      }

      return local20_32_mbc7e304feceafc29;
   }

   public static double swimTarget(boolean arg0_m842643c67f9cf904, double arg1_m842643c67f9cf904) {
      double local3_1_m842643c67f9cf904 = swimTarget(arg0_m842643c67f9cf904);
      return Math.max(Math.min(local3_1_m842643c67f9cf904, 0.3), Math.min(local3_1_m842643c67f9cf904, arg1_m842643c67f9cf904 - 0.3));
   }

   public static int waterExitKeys(
      double arg0_m813c6644ddeb4e94, double arg1_m813c6644ddeb4e94, float arg2_m813c6644ddeb4e94, int arg3_m813c6644ddeb4e94, int arg4_m813c6644ddeb4e94
   ) {
      double local7_1_m813c6644ddeb4e94 = arg3_m813c6644ddeb4e94 + 0.5;
      double local9_2_m813c6644ddeb4e94 = arg4_m813c6644ddeb4e94 + 0.5;
      float local11_3_m813c6644ddeb4e94 = (float)Math.toDegrees(
         Math.atan2(-(local7_1_m813c6644ddeb4e94 - arg0_m813c6644ddeb4e94), local9_2_m813c6644ddeb4e94 - arg1_m813c6644ddeb4e94)
      );
      float local12_4_m813c6644ddeb4e94 = wrapDegrees(local11_3_m813c6644ddeb4e94 - arg2_m813c6644ddeb4e94);
      float local13_5_m813c6644ddeb4e94 = Math.abs(local12_4_m813c6644ddeb4e94);
      int local14_6_m813c6644ddeb4e94 = 16;
      if (local13_5_m813c6644ddeb4e94 < 100.0F) {
         local14_6_m813c6644ddeb4e94 |= 1;
      }

      if (local13_5_m813c6644ddeb4e94 > 20.0F && local13_5_m813c6644ddeb4e94 < 160.0F) {
         local14_6_m813c6644ddeb4e94 |= local12_4_m813c6644ddeb4e94 > 0.0F ? 4 : 2;
      }

      return local14_6_m813c6644ddeb4e94;
   }

   public static double stepFaceAlong(
      Voxels arg0_mfb2bce2510a9272c,
      double arg1_mfb2bce2510a9272c,
      double arg2_mfb2bce2510a9272c,
      double arg3_mfb2bce2510a9272c,
      double arg4_mfb2bce2510a9272c,
      double arg5_mfb2bce2510a9272c,
      double arg6_mfb2bce2510a9272c,
      double arg7_mfb2bce2510a9272c
   ) {
      boolean local15_3_mfb2bce2510a9272c = arg7_mfb2bce2510a9272c <= 0.1;
      double local16_6_mfb2bce2510a9272c = local15_3_mfb2bce2510a9272c ? 0.001 : arg7_mfb2bce2510a9272c;
      double local18_7_mfb2bce2510a9272c = 0.05;

      double local20_8_mfb2bce2510a9272c;
      double local22_9_mfb2bce2510a9272c;
      while (true) {
         if (!(local18_7_mfb2bce2510a9272c <= arg6_mfb2bce2510a9272c)) {
            return -1.0;
         }

         local20_8_mfb2bce2510a9272c = arg1_mfb2bce2510a9272c + arg4_mfb2bce2510a9272c * local18_7_mfb2bce2510a9272c;
         local22_9_mfb2bce2510a9272c = arg3_mfb2bce2510a9272c + arg5_mfb2bce2510a9272c * local18_7_mfb2bce2510a9272c;
         if (!arg0_mfb2bce2510a9272c.boxFree(
            local20_8_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
            arg2_mfb2bce2510a9272c + 0.61,
            local22_9_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
            local20_8_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c,
            arg2_mfb2bce2510a9272c + 1.0,
            local22_9_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c
         )) {
            if (!local15_3_mfb2bce2510a9272c) {
               break;
            }

            double local24_10_mfb2bce2510a9272c = local20_8_mfb2bce2510a9272c + arg4_mfb2bce2510a9272c * 0.2;
            double local26_11_mfb2bce2510a9272c = local22_9_mfb2bce2510a9272c + arg5_mfb2bce2510a9272c * 0.2;
            double local28_12_mfb2bce2510a9272c = -arg5_mfb2bce2510a9272c * 0.15;
            double local30_13_mfb2bce2510a9272c = arg4_mfb2bce2510a9272c * 0.15;
            boolean local32_16_mfb2bce2510a9272c = !arg0_mfb2bce2510a9272c.boxFree(
               local24_10_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
               arg2_mfb2bce2510a9272c + 0.61,
               local26_11_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
               local24_10_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c,
               arg2_mfb2bce2510a9272c + 1.0,
               local26_11_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c
            );
            boolean local33_19_mfb2bce2510a9272c = arg0_mfb2bce2510a9272c.boxFree(
                  local20_8_mfb2bce2510a9272c + local28_12_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 0.61,
                  local22_9_mfb2bce2510a9272c + local30_13_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  local20_8_mfb2bce2510a9272c + local28_12_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 1.0,
                  local22_9_mfb2bce2510a9272c + local30_13_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c
               )
               && arg0_mfb2bce2510a9272c.boxFree(
                  local24_10_mfb2bce2510a9272c + local28_12_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 0.61,
                  local26_11_mfb2bce2510a9272c + local30_13_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  local24_10_mfb2bce2510a9272c + local28_12_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 1.0,
                  local26_11_mfb2bce2510a9272c + local30_13_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c
               );
            boolean local34_22_mfb2bce2510a9272c = arg0_mfb2bce2510a9272c.boxFree(
                  local20_8_mfb2bce2510a9272c - local28_12_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 0.61,
                  local22_9_mfb2bce2510a9272c - local30_13_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  local20_8_mfb2bce2510a9272c - local28_12_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 1.0,
                  local22_9_mfb2bce2510a9272c - local30_13_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c
               )
               && arg0_mfb2bce2510a9272c.boxFree(
                  local24_10_mfb2bce2510a9272c - local28_12_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 0.61,
                  local26_11_mfb2bce2510a9272c - local30_13_mfb2bce2510a9272c - local16_6_mfb2bce2510a9272c,
                  local24_10_mfb2bce2510a9272c - local28_12_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c,
                  arg2_mfb2bce2510a9272c + 1.0,
                  local26_11_mfb2bce2510a9272c - local30_13_mfb2bce2510a9272c + local16_6_mfb2bce2510a9272c
               );
            if (local32_16_mfb2bce2510a9272c && !local33_19_mfb2bce2510a9272c && !local34_22_mfb2bce2510a9272c) {
               break;
            }
         }

         local18_7_mfb2bce2510a9272c += 0.05;
      }

      return arg0_mfb2bce2510a9272c.boxFree(
            local20_8_mfb2bce2510a9272c - 0.3,
            arg2_mfb2bce2510a9272c + 1.01,
            local22_9_mfb2bce2510a9272c - 0.3,
            local20_8_mfb2bce2510a9272c + 0.3,
            arg2_mfb2bce2510a9272c + 2.8,
            local22_9_mfb2bce2510a9272c + 0.3
         )
         ? local18_7_mfb2bce2510a9272c
         : -1.0;
   }

   public static int simulate(
      Voxels arg0_m29ed01cfddfd23ff,
      double arg1_m29ed01cfddfd23ff,
      double arg2_m29ed01cfddfd23ff,
      double arg3_m29ed01cfddfd23ff,
      double arg4_m29ed01cfddfd23ff,
      double arg5_m29ed01cfddfd23ff,
      double arg6_m29ed01cfddfd23ff,
      double arg7_m29ed01cfddfd23ff,
      double arg8_m29ed01cfddfd23ff,
      double arg9_m29ed01cfddfd23ff,
      boolean arg10_m29ed01cfddfd23ff,
      boolean arg11_m29ed01cfddfd23ff,
      double arg12_m29ed01cfddfd23ff,
      MoveGeom.CellTest arg13_m29ed01cfddfd23ff,
      MoveGeom.LandingPlan arg14_m29ed01cfddfd23ff,
      double arg15_m29ed01cfddfd23ff,
      double arg16_m29ed01cfddfd23ff,
      int arg17_m29ed01cfddfd23ff
   ) {
      return simulate(
         arg0_m29ed01cfddfd23ff,
         arg1_m29ed01cfddfd23ff,
         arg2_m29ed01cfddfd23ff,
         arg3_m29ed01cfddfd23ff,
         arg4_m29ed01cfddfd23ff,
         arg5_m29ed01cfddfd23ff,
         arg6_m29ed01cfddfd23ff,
         arg7_m29ed01cfddfd23ff,
         arg8_m29ed01cfddfd23ff,
         arg9_m29ed01cfddfd23ff,
         arg10_m29ed01cfddfd23ff,
         arg11_m29ed01cfddfd23ff,
         arg12_m29ed01cfddfd23ff,
         arg13_m29ed01cfddfd23ff,
         arg14_m29ed01cfddfd23ff,
         arg15_m29ed01cfddfd23ff,
         arg16_m29ed01cfddfd23ff,
         arg17_m29ed01cfddfd23ff,
         0.0,
         0.0
      );
   }

   public static int fallGuardCode(
      Voxels arg0_mf6081c45e0eb8614,
      double arg1_mf6081c45e0eb8614,
      double arg2_mf6081c45e0eb8614,
      double arg3_mf6081c45e0eb8614,
      double arg4_mf6081c45e0eb8614,
      double arg5_mf6081c45e0eb8614,
      float arg6_mf6081c45e0eb8614,
      float arg7_mf6081c45e0eb8614,
      float arg8_mf6081c45e0eb8614,
      boolean arg9_mf6081c45e0eb8614,
      boolean arg10_mf6081c45e0eb8614,
      double arg11_mf6081c45e0eb8614,
      MoveGeom.CellTest arg12_mf6081c45e0eb8614,
      MoveGeom.LandingPlan arg13_mf6081c45e0eb8614,
      double[] arg14_mf6081c45e0eb8614,
      double arg15_mf6081c45e0eb8614,
      double arg16_mf6081c45e0eb8614,
      boolean arg17_mf6081c45e0eb8614,
      double[] arg18_mf6081c45e0eb8614
   ) {
      double local27_1_mf6081c45e0eb8614 = Math.toRadians(arg6_mf6081c45e0eb8614);
      double local29_2_mf6081c45e0eb8614 = Math.sin(local27_1_mf6081c45e0eb8614);
      double local31_3_mf6081c45e0eb8614 = Math.cos(local27_1_mf6081c45e0eb8614);
      double local33_4_mf6081c45e0eb8614 = arg7_mf6081c45e0eb8614 * 0.98;
      double local35_5_mf6081c45e0eb8614 = arg8_mf6081c45e0eb8614 * 0.98;
      double local37_6_mf6081c45e0eb8614 = Math.sqrt(
         local33_4_mf6081c45e0eb8614 * local33_4_mf6081c45e0eb8614 + local35_5_mf6081c45e0eb8614 * local35_5_mf6081c45e0eb8614
      );
      if (local37_6_mf6081c45e0eb8614 > 1.0) {
         local33_4_mf6081c45e0eb8614 /= local37_6_mf6081c45e0eb8614;
         local35_5_mf6081c45e0eb8614 /= local37_6_mf6081c45e0eb8614;
      }

      double local39_8_mf6081c45e0eb8614 = local35_5_mf6081c45e0eb8614 * local31_3_mf6081c45e0eb8614
         - local33_4_mf6081c45e0eb8614 * local29_2_mf6081c45e0eb8614;
      double local41_9_mf6081c45e0eb8614 = local33_4_mf6081c45e0eb8614 * local31_3_mf6081c45e0eb8614
         + local35_5_mf6081c45e0eb8614 * local29_2_mf6081c45e0eb8614;
      boolean local43_12_mf6081c45e0eb8614 = arg15_mf6081c45e0eb8614 * arg15_mf6081c45e0eb8614 + arg16_mf6081c45e0eb8614 * arg16_mf6081c45e0eb8614 > 1.0E-6;
      if (!arg9_mf6081c45e0eb8614 && !local43_12_mf6081c45e0eb8614) {
         double local44_13_mf6081c45e0eb8614 = groundAccel(
            arg11_mf6081c45e0eb8614, slip(arg0_mf6081c45e0eb8614, arg1_mf6081c45e0eb8614, arg2_mf6081c45e0eb8614, arg3_mf6081c45e0eb8614)
         );
         double local46_14_mf6081c45e0eb8614 = arg4_mf6081c45e0eb8614 + local39_8_mf6081c45e0eb8614 * local44_13_mf6081c45e0eb8614;
         double local48_15_mf6081c45e0eb8614 = arg5_mf6081c45e0eb8614 + local41_9_mf6081c45e0eb8614 * local44_13_mf6081c45e0eb8614;
         double local50_16_mf6081c45e0eb8614 = arg1_mf6081c45e0eb8614;
         double local52_17_mf6081c45e0eb8614 = arg3_mf6081c45e0eb8614;
         if (Math.abs(local46_14_mf6081c45e0eb8614) < Math.abs(local48_15_mf6081c45e0eb8614)) {
            local52_17_mf6081c45e0eb8614 += sweep(
               arg0_mf6081c45e0eb8614, local50_16_mf6081c45e0eb8614, arg2_mf6081c45e0eb8614, local52_17_mf6081c45e0eb8614, 2, local48_15_mf6081c45e0eb8614
            );
            local50_16_mf6081c45e0eb8614 += sweep(
               arg0_mf6081c45e0eb8614, local50_16_mf6081c45e0eb8614, arg2_mf6081c45e0eb8614, local52_17_mf6081c45e0eb8614, 0, local46_14_mf6081c45e0eb8614
            );
         } else {
            local50_16_mf6081c45e0eb8614 += sweep(
               arg0_mf6081c45e0eb8614, local50_16_mf6081c45e0eb8614, arg2_mf6081c45e0eb8614, local52_17_mf6081c45e0eb8614, 0, local46_14_mf6081c45e0eb8614
            );
            local52_17_mf6081c45e0eb8614 += sweep(
               arg0_mf6081c45e0eb8614, local50_16_mf6081c45e0eb8614, arg2_mf6081c45e0eb8614, local52_17_mf6081c45e0eb8614, 2, local48_15_mf6081c45e0eb8614
            );
         }

         if (supported(arg0_mf6081c45e0eb8614, local50_16_mf6081c45e0eb8614, arg2_mf6081c45e0eb8614, local52_17_mf6081c45e0eb8614)) {
            return 0;
         }
      }

      int local44_21_mf6081c45e0eb8614 = simulate(
         arg0_mf6081c45e0eb8614,
         arg1_mf6081c45e0eb8614,
         arg2_mf6081c45e0eb8614,
         arg3_mf6081c45e0eb8614,
         arg4_mf6081c45e0eb8614,
         arg5_mf6081c45e0eb8614,
         local39_8_mf6081c45e0eb8614,
         local41_9_mf6081c45e0eb8614,
         -local29_2_mf6081c45e0eb8614,
         local31_3_mf6081c45e0eb8614,
         arg9_mf6081c45e0eb8614,
         arg10_mf6081c45e0eb8614,
         arg11_mf6081c45e0eb8614,
         arg12_mf6081c45e0eb8614,
         arg13_mf6081c45e0eb8614,
         null,
         1,
         arg15_mf6081c45e0eb8614,
         arg16_mf6081c45e0eb8614
      );
      int local45_24_mf6081c45e0eb8614 = arg14_mf6081c45e0eb8614 == null
         ? simulate(
            arg0_mf6081c45e0eb8614,
            arg1_mf6081c45e0eb8614,
            arg2_mf6081c45e0eb8614,
            arg3_mf6081c45e0eb8614,
            arg4_mf6081c45e0eb8614,
            arg5_mf6081c45e0eb8614,
            local39_8_mf6081c45e0eb8614,
            local41_9_mf6081c45e0eb8614,
            -local29_2_mf6081c45e0eb8614,
            local31_3_mf6081c45e0eb8614,
            arg9_mf6081c45e0eb8614,
            arg10_mf6081c45e0eb8614,
            arg11_mf6081c45e0eb8614,
            arg12_mf6081c45e0eb8614,
            arg13_mf6081c45e0eb8614,
            null,
            0,
            arg15_mf6081c45e0eb8614,
            arg16_mf6081c45e0eb8614
         )
         : simulate(
            arg0_mf6081c45e0eb8614,
            arg1_mf6081c45e0eb8614,
            arg2_mf6081c45e0eb8614,
            arg3_mf6081c45e0eb8614,
            arg4_mf6081c45e0eb8614,
            arg5_mf6081c45e0eb8614,
            local39_8_mf6081c45e0eb8614,
            local41_9_mf6081c45e0eb8614,
            -local29_2_mf6081c45e0eb8614,
            local31_3_mf6081c45e0eb8614,
            arg9_mf6081c45e0eb8614,
            arg10_mf6081c45e0eb8614,
            arg11_mf6081c45e0eb8614,
            arg12_mf6081c45e0eb8614,
            arg13_mf6081c45e0eb8614,
            arg14_mf6081c45e0eb8614,
            2,
            arg15_mf6081c45e0eb8614,
            arg16_mf6081c45e0eb8614
         );
      if (arg9_mf6081c45e0eb8614 && arg14_mf6081c45e0eb8614 != null && local45_24_mf6081c45e0eb8614 == -2) {
         return -1;
      }

      if (arg18_mf6081c45e0eb8614 != null) {
         int local46_26_mf6081c45e0eb8614 = simulate(
            arg0_mf6081c45e0eb8614,
            arg1_mf6081c45e0eb8614,
            arg2_mf6081c45e0eb8614,
            arg3_mf6081c45e0eb8614,
            arg4_mf6081c45e0eb8614,
            arg5_mf6081c45e0eb8614,
            local39_8_mf6081c45e0eb8614,
            local41_9_mf6081c45e0eb8614,
            -local29_2_mf6081c45e0eb8614,
            local31_3_mf6081c45e0eb8614,
            arg9_mf6081c45e0eb8614,
            arg10_mf6081c45e0eb8614,
            arg11_mf6081c45e0eb8614,
            arg12_mf6081c45e0eb8614,
            arg13_mf6081c45e0eb8614,
            arg18_mf6081c45e0eb8614,
            3,
            arg15_mf6081c45e0eb8614,
            arg16_mf6081c45e0eb8614
         );
         if (local46_26_mf6081c45e0eb8614 < 0) {
            return -1;
         }

         if (local46_26_mf6081c45e0eb8614 > 0) {
            return local46_26_mf6081c45e0eb8614;
         }
      }

      if (arg17_mf6081c45e0eb8614 && arg14_mf6081c45e0eb8614 != null && local45_24_mf6081c45e0eb8614 < 0) {
         return -1;
      } else if (local44_21_mf6081c45e0eb8614 > 0) {
         return local44_21_mf6081c45e0eb8614;
      } else if (local45_24_mf6081c45e0eb8614 > 0) {
         return local45_24_mf6081c45e0eb8614;
      } else {
         return local44_21_mf6081c45e0eb8614 >= 0 && local45_24_mf6081c45e0eb8614 >= 0 ? 0 : -1;
      }
   }

   public static double[] jumpGrabPoint(
      Voxels arg0_m0fbabf6e5d03d6ab,
      double arg1_m0fbabf6e5d03d6ab,
      double arg2_m0fbabf6e5d03d6ab,
      int arg3_m0fbabf6e5d03d6ab,
      int arg4_m0fbabf6e5d03d6ab,
      int arg5_m0fbabf6e5d03d6ab
   ) {
      double[] local8_1_m0fbabf6e5d03d6ab = bodyFit(
         arg0_m0fbabf6e5d03d6ab, arg1_m0fbabf6e5d03d6ab, arg2_m0fbabf6e5d03d6ab, arg3_m0fbabf6e5d03d6ab, arg4_m0fbabf6e5d03d6ab, arg5_m0fbabf6e5d03d6ab
      );
      return new double[]{
         Math.max(arg3_m0fbabf6e5d03d6ab + 0.02, Math.min(arg3_m0fbabf6e5d03d6ab + 0.98, local8_1_m0fbabf6e5d03d6ab[0])),
         Math.max(arg5_m0fbabf6e5d03d6ab + 0.02, Math.min(arg5_m0fbabf6e5d03d6ab + 0.98, local8_1_m0fbabf6e5d03d6ab[1]))
      };
   }

   private static boolean bodyWet(Voxels arg0_m0b14e73cd371ba79, double arg1_m0b14e73cd371ba79, double arg2_m0b14e73cd371ba79, double arg3_m0b14e73cd371ba79) {
      double local7_1_m0b14e73cd371ba79 = arg2_m0b14e73cd371ba79 + 0.001;

      for (int local9_2_m0b14e73cd371ba79 = floor(arg1_m0b14e73cd371ba79 - 0.299);
         local9_2_m0b14e73cd371ba79 <= floor(arg1_m0b14e73cd371ba79 + 0.299);
         local9_2_m0b14e73cd371ba79++
      ) {
         for (int local10_3_m0b14e73cd371ba79 = floor(arg3_m0b14e73cd371ba79 - 0.299);
            local10_3_m0b14e73cd371ba79 <= floor(arg3_m0b14e73cd371ba79 + 0.299);
            local10_3_m0b14e73cd371ba79++
         ) {
            for (int local11_4_m0b14e73cd371ba79 = floor(local7_1_m0b14e73cd371ba79);
               local11_4_m0b14e73cd371ba79 <= floor(arg2_m0b14e73cd371ba79 + 1.799);
               local11_4_m0b14e73cd371ba79++
            ) {
               if (arg0_m0b14e73cd371ba79.fluid(local9_2_m0b14e73cd371ba79, local11_4_m0b14e73cd371ba79, local10_3_m0b14e73cd371ba79)
                  && local11_4_m0b14e73cd371ba79
                        + (
                           arg0_m0b14e73cd371ba79.fluid(local9_2_m0b14e73cd371ba79, local11_4_m0b14e73cd371ba79 + 1, local10_3_m0b14e73cd371ba79)
                              ? 1.0
                              : 0.8888888888888888
                        )
                     >= local7_1_m0b14e73cd371ba79) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean edgeAhead(
      Voxels arg0_mdec58170ee9719aa,
      double arg1_mdec58170ee9719aa,
      double arg2_mdec58170ee9719aa,
      double arg3_mdec58170ee9719aa,
      double arg4_mdec58170ee9719aa,
      double arg5_mdec58170ee9719aa,
      double arg6_mdec58170ee9719aa
   ) {
      return !supported(
         arg0_mdec58170ee9719aa,
         arg1_mdec58170ee9719aa + arg4_mdec58170ee9719aa * arg6_mdec58170ee9719aa,
         arg2_mdec58170ee9719aa,
         arg3_mdec58170ee9719aa + arg5_mdec58170ee9719aa * arg6_mdec58170ee9719aa
      );
   }

   public static int reachTicks(
      double arg0_m806924a055103f11,
      double arg1_m806924a055103f11,
      double arg2_m806924a055103f11,
      double arg3_m806924a055103f11,
      boolean arg4_m806924a055103f11
   ) {
      double local9_1_m806924a055103f11 = Math.max(0.0, arg2_m806924a055103f11);
      double local11_2_m806924a055103f11 = 0.0;
      double local13_3_m806924a055103f11 = 0.0;
      double local15_4_m806924a055103f11 = 0.0;
      boolean local17_5_m806924a055103f11 = true;
      int local18_6_m806924a055103f11 = 0;

      for (int local19_7_m806924a055103f11 = 1; local19_7_m806924a055103f11 <= 400; local19_7_m806924a055103f11++) {
         if (local18_6_m806924a055103f11 > 0) {
            local18_6_m806924a055103f11--;
         }

         if (arg4_m806924a055103f11 && local17_5_m806924a055103f11 && local18_6_m806924a055103f11 == 0) {
            local11_2_m806924a055103f11 = 0.42;
            local9_1_m806924a055103f11 += 0.2;
            local18_6_m806924a055103f11 = 10;
         }

         double local20_12_m806924a055103f11 = local17_5_m806924a055103f11 ? arg1_m806924a055103f11 : 1.0;
         local9_1_m806924a055103f11 += (local17_5_m806924a055103f11 ? groundAccel(arg0_m806924a055103f11, local20_12_m806924a055103f11) : 0.026) * 0.98;
         local15_4_m806924a055103f11 += local9_1_m806924a055103f11;
         if (local15_4_m806924a055103f11 >= arg3_m806924a055103f11) {
            return local19_7_m806924a055103f11;
         }

         double local22_16_m806924a055103f11 = local13_3_m806924a055103f11 + local11_2_m806924a055103f11;
         boolean local24_19_m806924a055103f11 = local22_16_m806924a055103f11 <= 0.0 && local11_2_m806924a055103f11 <= 0.0;
         local13_3_m806924a055103f11 = local24_19_m806924a055103f11 ? 0.0 : local22_16_m806924a055103f11;
         local11_2_m806924a055103f11 = ((local24_19_m806924a055103f11 ? 0.0 : local11_2_m806924a055103f11) - 0.08) * 0.98;
         local17_5_m806924a055103f11 = local24_19_m806924a055103f11;
         local9_1_m806924a055103f11 *= local20_12_m806924a055103f11 * 0.91;
      }

      return 400;
   }

   public static boolean flightFirm(Voxels arg0_m3bb90ad290cab683, MoveGeom.Flight arg1_m3bb90ad290cab683) {
      double local2_1_m3bb90ad290cab683 = 0.1;
      return arg1_m3bb90ad290cab683.landed
         && !arg0_m3bb90ad290cab683.boxFree(
            arg1_m3bb90ad290cab683.x - 0.3 + local2_1_m3bb90ad290cab683,
            arg1_m3bb90ad290cab683.y - 0.25,
            arg1_m3bb90ad290cab683.z - 0.3 + local2_1_m3bb90ad290cab683,
            arg1_m3bb90ad290cab683.x + 0.3 - local2_1_m3bb90ad290cab683,
            arg1_m3bb90ad290cab683.y - 0.001,
            arg1_m3bb90ad290cab683.z + 0.3 - local2_1_m3bb90ad290cab683
         );
   }

   public static int airHoldKeys(float arg0_m1812563a62f9127d) {
      float local1_1_m1812563a62f9127d = Math.abs(arg0_m1812563a62f9127d);
      int local2_2_m1812563a62f9127d = 0;
      if (local1_1_m1812563a62f9127d < 100.0F) {
         local2_2_m1812563a62f9127d |= 1;
      }

      if (local1_1_m1812563a62f9127d > 30.0F && local1_1_m1812563a62f9127d < 150.0F) {
         local2_2_m1812563a62f9127d |= arg0_m1812563a62f9127d > 0.0F ? 4 : 2;
      }

      return local2_2_m1812563a62f9127d;
   }

   public static boolean glanceStart(
      MoveGeom.Direct arg0_me0849cd642390515, double arg1_me0849cd642390515, boolean arg2_me0849cd642390515, double arg3_me0849cd642390515
   ) {
      return arg2_me0849cd642390515 && arg3_me0849cd642390515 > 0.12 && arg1_me0849cd642390515 > 7.0 && Math.abs(arg0_me0849cd642390515.err) < 20.0F;
   }

   public static int stepJump(
      Voxels arg0_m7a2755cd677ce3ec,
      double arg1_m7a2755cd677ce3ec,
      double arg2_m7a2755cd677ce3ec,
      double arg3_m7a2755cd677ce3ec,
      double arg4_m7a2755cd677ce3ec,
      double arg5_m7a2755cd677ce3ec,
      float arg6_m7a2755cd677ce3ec,
      float arg7_m7a2755cd677ce3ec,
      double arg8_m7a2755cd677ce3ec,
      boolean arg9_m7a2755cd677ce3ec,
      boolean arg10_m7a2755cd677ce3ec,
      int arg11_m7a2755cd677ce3ec,
      int arg12_m7a2755cd677ce3ec,
      int arg13_m7a2755cd677ce3ec,
      int arg14_m7a2755cd677ce3ec
   ) {
      if (arg2_m7a2755cd677ce3ec >= arg13_m7a2755cd677ce3ec - 0.01) {
         return 5;
      }

      MoveGeom.Flight local21_2_m7a2755cd677ce3ec = jumpFlight(
         arg0_m7a2755cd677ce3ec,
         arg1_m7a2755cd677ce3ec,
         arg2_m7a2755cd677ce3ec,
         arg3_m7a2755cd677ce3ec,
         arg4_m7a2755cd677ce3ec,
         arg5_m7a2755cd677ce3ec,
         arg6_m7a2755cd677ce3ec,
         arg7_m7a2755cd677ce3ec,
         arg8_m7a2755cd677ce3ec,
         arg9_m7a2755cd677ce3ec,
         arg10_m7a2755cd677ce3ec,
         arg11_m7a2755cd677ce3ec,
         2,
         arg12_m7a2755cd677ce3ec,
         arg13_m7a2755cd677ce3ec,
         arg14_m7a2755cd677ce3ec
      );
      if (flightClean(arg0_m7a2755cd677ce3ec, local21_2_m7a2755cd677ce3ec, arg12_m7a2755cd677ce3ec, arg13_m7a2755cd677ce3ec, arg14_m7a2755cd677ce3ec)) {
         for (float local25_4_m7a2755cd677ce3ec : new float[]{-3.0F, 3.0F}) {
            MoveGeom.Flight local26_5_m7a2755cd677ce3ec = jumpFlight(
               arg0_m7a2755cd677ce3ec,
               arg1_m7a2755cd677ce3ec,
               arg2_m7a2755cd677ce3ec,
               arg3_m7a2755cd677ce3ec,
               arg4_m7a2755cd677ce3ec,
               arg5_m7a2755cd677ce3ec,
               arg6_m7a2755cd677ce3ec + local25_4_m7a2755cd677ce3ec,
               arg7_m7a2755cd677ce3ec + local25_4_m7a2755cd677ce3ec,
               arg8_m7a2755cd677ce3ec,
               arg9_m7a2755cd677ce3ec,
               arg10_m7a2755cd677ce3ec,
               arg11_m7a2755cd677ce3ec,
               2,
               arg12_m7a2755cd677ce3ec,
               arg13_m7a2755cd677ce3ec,
               arg14_m7a2755cd677ce3ec
            );
            if (!flightClean(arg0_m7a2755cd677ce3ec, local26_5_m7a2755cd677ce3ec, arg12_m7a2755cd677ce3ec, arg13_m7a2755cd677ce3ec, arg14_m7a2755cd677ce3ec)) {
               return 1;
            }
         }

         return 0;
      } else if (!flightUp(local21_2_m7a2755cd677ce3ec, arg12_m7a2755cd677ce3ec, arg13_m7a2755cd677ce3ec, arg14_m7a2755cd677ce3ec)) {
         return local21_2_m7a2755cd677ce3ec.hit ? 4 : 1;
      } else if (!local21_2_m7a2755cd677ce3ec.hit) {
         return 1;
      } else {
         return local21_2_m7a2755cd677ce3ec.hitTick <= 3 ? 2 : 3;
      }
   }

   public static boolean hopLandingSafe(
      Voxels arg0_m5bc28b184c04ff16,
      double arg1_m5bc28b184c04ff16,
      double arg2_m5bc28b184c04ff16,
      double arg3_m5bc28b184c04ff16,
      float arg4_m5bc28b184c04ff16,
      MoveGeom.CellTest arg5_m5bc28b184c04ff16
   ) {
      double local9_1_m5bc28b184c04ff16 = -Math.sin(Math.toRadians(arg4_m5bc28b184c04ff16));
      double local11_2_m5bc28b184c04ff16 = Math.cos(Math.toRadians(arg4_m5bc28b184c04ff16));
      int local13_3_m5bc28b184c04ff16 = floor(arg2_m5bc28b184c04ff16 + 0.01);

      for (double local17_5_m5bc28b184c04ff16 : new double[]{1.5, 2.5}) {
         int local19_6_m5bc28b184c04ff16 = floor(arg1_m5bc28b184c04ff16 + local9_1_m5bc28b184c04ff16 * local17_5_m5bc28b184c04ff16);
         int local20_7_m5bc28b184c04ff16 = floor(arg3_m5bc28b184c04ff16 + local11_2_m5bc28b184c04ff16 * local17_5_m5bc28b184c04ff16);
         boolean local21_8_m5bc28b184c04ff16 = false;

         for (int local22_9_m5bc28b184c04ff16 = -1; local22_9_m5bc28b184c04ff16 <= 3; local22_9_m5bc28b184c04ff16++) {
            int local23_10_m5bc28b184c04ff16 = local13_3_m5bc28b184c04ff16 - local22_9_m5bc28b184c04ff16;
            if (arg0_m5bc28b184c04ff16.fluid(local19_6_m5bc28b184c04ff16, local23_10_m5bc28b184c04ff16, local20_7_m5bc28b184c04ff16)) {
               return false;
            }

            if (arg0_m5bc28b184c04ff16.solid(local19_6_m5bc28b184c04ff16, local23_10_m5bc28b184c04ff16 - 1, local20_7_m5bc28b184c04ff16)
               && !arg0_m5bc28b184c04ff16.solid(local19_6_m5bc28b184c04ff16, local23_10_m5bc28b184c04ff16, local20_7_m5bc28b184c04ff16)) {
               if (arg5_m5bc28b184c04ff16 != null
                  && arg5_m5bc28b184c04ff16.test(local19_6_m5bc28b184c04ff16, local23_10_m5bc28b184c04ff16, local20_7_m5bc28b184c04ff16)) {
                  return false;
               }

               local21_8_m5bc28b184c04ff16 = true;
               break;
            }
         }

         if (!local21_8_m5bc28b184c04ff16) {
            return false;
         }
      }

      return true;
   }

   private static boolean stepOver(Voxels arg0_m68fe40f7f0a24d6a, int arg1_m68fe40f7f0a24d6a, int arg2_m68fe40f7f0a24d6a, int arg3_m68fe40f7f0a24d6a) {
      return arg0_m68fe40f7f0a24d6a.solid(arg1_m68fe40f7f0a24d6a, arg2_m68fe40f7f0a24d6a, arg3_m68fe40f7f0a24d6a)
         && !arg0_m68fe40f7f0a24d6a.solid(arg1_m68fe40f7f0a24d6a, arg2_m68fe40f7f0a24d6a + 1, arg3_m68fe40f7f0a24d6a)
         && !arg0_m68fe40f7f0a24d6a.solid(arg1_m68fe40f7f0a24d6a, arg2_m68fe40f7f0a24d6a + 2, arg3_m68fe40f7f0a24d6a);
   }

   public static boolean stepAheadJumpable(
      Voxels arg0_mcc959b6a14fa8628, double arg1_mcc959b6a14fa8628, double arg2_mcc959b6a14fa8628, double arg3_mcc959b6a14fa8628, float arg4_mcc959b6a14fa8628
   ) {
      if (STEP_NO_FACE_TURN && arg0_mcc959b6a14fa8628 != null) {
         double local8_3_mcc959b6a14fa8628 = -Math.sin(Math.toRadians(arg4_mcc959b6a14fa8628));
         double local10_4_mcc959b6a14fa8628 = Math.cos(Math.toRadians(arg4_mcc959b6a14fa8628));
         double local12_5_mcc959b6a14fa8628 = stepFaceAlong(
            arg0_mcc959b6a14fa8628,
            arg1_mcc959b6a14fa8628,
            arg2_mcc959b6a14fa8628,
            arg3_mcc959b6a14fa8628,
            local8_3_mcc959b6a14fa8628,
            local10_4_mcc959b6a14fa8628,
            1.2,
            0.1
         );
         return local12_5_mcc959b6a14fa8628 >= 0.0
            && stepCellAlong(
                  arg0_mcc959b6a14fa8628,
                  arg1_mcc959b6a14fa8628,
                  arg2_mcc959b6a14fa8628,
                  arg3_mcc959b6a14fa8628,
                  local8_3_mcc959b6a14fa8628,
                  local10_4_mcc959b6a14fa8628,
                  local12_5_mcc959b6a14fa8628,
                  0.1
               )
               != null;
      } else {
         return false;
      }
   }

   private static boolean bodyFree(Voxels arg0_m064f39211aec8882, double arg1_m064f39211aec8882, double arg2_m064f39211aec8882, double arg3_m064f39211aec8882) {
      return arg0_m064f39211aec8882.boxFree(
         arg1_m064f39211aec8882 - 0.3,
         arg2_m064f39211aec8882,
         arg3_m064f39211aec8882 - 0.3,
         arg1_m064f39211aec8882 + 0.3,
         arg2_m064f39211aec8882 + 1.8,
         arg3_m064f39211aec8882 + 0.3
      );
   }

   private static double[] moveXZ(
      Voxels arg0_m940b6b3afad3063d,
      double arg1_m940b6b3afad3063d,
      double arg2_m940b6b3afad3063d,
      double arg3_m940b6b3afad3063d,
      double arg4_m940b6b3afad3063d,
      double arg5_m940b6b3afad3063d
   ) {
      double local11_2_m940b6b3afad3063d;
      double local13_1_m940b6b3afad3063d;
      if (Math.abs(arg4_m940b6b3afad3063d) < Math.abs(arg5_m940b6b3afad3063d)) {
         local13_1_m940b6b3afad3063d = sweep(
            arg0_m940b6b3afad3063d, arg1_m940b6b3afad3063d, arg2_m940b6b3afad3063d, arg3_m940b6b3afad3063d, 2, arg5_m940b6b3afad3063d
         );
         arg3_m940b6b3afad3063d += local13_1_m940b6b3afad3063d;
         local11_2_m940b6b3afad3063d = sweep(
            arg0_m940b6b3afad3063d, arg1_m940b6b3afad3063d, arg2_m940b6b3afad3063d, arg3_m940b6b3afad3063d, 0, arg4_m940b6b3afad3063d
         );
         arg1_m940b6b3afad3063d += local11_2_m940b6b3afad3063d;
      } else {
         local11_2_m940b6b3afad3063d = sweep(
            arg0_m940b6b3afad3063d, arg1_m940b6b3afad3063d, arg2_m940b6b3afad3063d, arg3_m940b6b3afad3063d, 0, arg4_m940b6b3afad3063d
         );
         arg1_m940b6b3afad3063d += local11_2_m940b6b3afad3063d;
         local13_1_m940b6b3afad3063d = sweep(
            arg0_m940b6b3afad3063d, arg1_m940b6b3afad3063d, arg2_m940b6b3afad3063d, arg3_m940b6b3afad3063d, 2, arg5_m940b6b3afad3063d
         );
         arg3_m940b6b3afad3063d += local13_1_m940b6b3afad3063d;
      }

      boolean local15_9_m940b6b3afad3063d = Math.abs(local11_2_m940b6b3afad3063d - arg4_m940b6b3afad3063d) > 1.0E-7;
      boolean local16_12_m940b6b3afad3063d = Math.abs(local13_1_m940b6b3afad3063d - arg5_m940b6b3afad3063d) > 1.0E-7;
      return new double[]{
         arg1_m940b6b3afad3063d,
         arg3_m940b6b3afad3063d,
         !local15_9_m940b6b3afad3063d && !local16_12_m940b6b3afad3063d ? 0.0 : 1.0,
         local15_9_m940b6b3afad3063d ? 1.0 : 0.0,
         local16_12_m940b6b3afad3063d ? 1.0 : 0.0
      };
   }

   public static MoveGeom.Dive diveKeys(
      double arg0_mfe611ef8088e71e0,
      double arg1_mfe611ef8088e71e0,
      double arg2_mfe611ef8088e71e0,
      double arg3_mfe611ef8088e71e0,
      double arg4_mfe611ef8088e71e0,
      boolean arg5_mfe611ef8088e71e0,
      boolean arg6_mfe611ef8088e71e0,
      boolean arg7_mfe611ef8088e71e0,
      float arg8_mfe611ef8088e71e0,
      double arg9_mfe611ef8088e71e0,
      double arg10_mfe611ef8088e71e0,
      double arg11_mfe611ef8088e71e0
   ) {
      MoveGeom.Dive local20_1_mfe611ef8088e71e0 = new MoveGeom.Dive();
      double local21_2_mfe611ef8088e71e0 = Math.floor(arg9_mfe611ef8088e71e0) + 0.5;
      double local23_3_mfe611ef8088e71e0 = Math.floor(arg11_mfe611ef8088e71e0) + 0.5;
      double local25_4_mfe611ef8088e71e0 = arg9_mfe611ef8088e71e0 - arg0_mfe611ef8088e71e0;
      double local27_5_mfe611ef8088e71e0 = arg11_mfe611ef8088e71e0 - arg2_mfe611ef8088e71e0;
      double local29_6_mfe611ef8088e71e0 = Math.sqrt(
         local25_4_mfe611ef8088e71e0 * local25_4_mfe611ef8088e71e0 + local27_5_mfe611ef8088e71e0 * local27_5_mfe611ef8088e71e0
      );
      double local31_9_mfe611ef8088e71e0 = arg6_mfe611ef8088e71e0 ? 0.6 : 1.8;
      double local33_10_mfe611ef8088e71e0 = arg1_mfe611ef8088e71e0 - (arg10_mfe611ef8088e71e0 + 0.45);
      double local35_11_mfe611ef8088e71e0 = arg10_mfe611ef8088e71e0 - (arg1_mfe611ef8088e71e0 + local31_9_mfe611ef8088e71e0 + 0.2);
      local20_1_mfe611ef8088e71e0.yaw = local29_6_mfe611ef8088e71e0 > 0.5
         ? (float)Math.toDegrees(Math.atan2(-local25_4_mfe611ef8088e71e0, local27_5_mfe611ef8088e71e0))
         : arg8_mfe611ef8088e71e0;
      double local37_16_mfe611ef8088e71e0 = arg1_mfe611ef8088e71e0 + (arg6_mfe611ef8088e71e0 ? 0.4 : 1.62);
      float local39_17_mfe611ef8088e71e0 = (float)Math.toDegrees(
         Math.atan2(local37_16_mfe611ef8088e71e0 - (arg10_mfe611ef8088e71e0 + 0.125), Math.max(local29_6_mfe611ef8088e71e0, 0.05))
      );
      double local40_20_mfe611ef8088e71e0 = 1.0 / (1.0 - (arg6_mfe611ef8088e71e0 ? 0.9 : 0.8));
      boolean local42_23_mfe611ef8088e71e0 = local33_10_mfe611ef8088e71e0 > 0.0
         && 0.77 * local33_10_mfe611ef8088e71e0 > Math.max(local29_6_mfe611ef8088e71e0 - 0.6, 0.0);
      if (!(local33_10_mfe611ef8088e71e0 > 0.0) || !(local29_6_mfe611ef8088e71e0 < 1.2) && !local42_23_mfe611ef8088e71e0) {
         local20_1_mfe611ef8088e71e0.pitch = Math.max(-60.0F, Math.min(90.0F, local39_17_mfe611ef8088e71e0));
         if (local35_11_mfe611ef8088e71e0 > 0.0) {
            local20_1_mfe611ef8088e71e0.keys |= 16;
         }

         if (local29_6_mfe611ef8088e71e0 < 1.0) {
            local20_1_mfe611ef8088e71e0.keys = local20_1_mfe611ef8088e71e0.keys
               | stopKeys(
                  arg8_mfe611ef8088e71e0,
                  arg0_mfe611ef8088e71e0,
                  arg2_mfe611ef8088e71e0,
                  arg3_mfe611ef8088e71e0,
                  arg4_mfe611ef8088e71e0,
                  local21_2_mfe611ef8088e71e0,
                  local23_3_mfe611ef8088e71e0,
                  local40_20_mfe611ef8088e71e0,
                  0.5
               );
            return local20_1_mfe611ef8088e71e0;
         }

         if (!arg6_mfe611ef8088e71e0 && !arg7_mfe611ef8088e71e0 && local33_10_mfe611ef8088e71e0 > 0.0) {
            local20_1_mfe611ef8088e71e0.keys |= 128;
         }

         local20_1_mfe611ef8088e71e0.keys |= 9;
         float local43_31_mfe611ef8088e71e0 = wrapDegrees(local20_1_mfe611ef8088e71e0.yaw - arg8_mfe611ef8088e71e0);
         if (Math.abs(local43_31_mfe611ef8088e71e0) > 27.0F) {
            local20_1_mfe611ef8088e71e0.keys |= local43_31_mfe611ef8088e71e0 < 0.0F ? 2 : 4;
         }

         return local20_1_mfe611ef8088e71e0;
      } else {
         local20_1_mfe611ef8088e71e0.sink = true;
         local20_1_mfe611ef8088e71e0.pitch = Math.min(90.0F, Math.max(local39_17_mfe611ef8088e71e0, 60.0F));
         local20_1_mfe611ef8088e71e0.keys = arg5_mfe611ef8088e71e0
            ? stopKeys(
               arg8_mfe611ef8088e71e0,
               arg0_mfe611ef8088e71e0,
               arg2_mfe611ef8088e71e0,
               arg3_mfe611ef8088e71e0,
               arg4_mfe611ef8088e71e0,
               local21_2_mfe611ef8088e71e0,
               local23_3_mfe611ef8088e71e0,
               local40_20_mfe611ef8088e71e0,
               0.1
            )
            : 128
               | stopKeys(
                  arg8_mfe611ef8088e71e0,
                  arg0_mfe611ef8088e71e0,
                  arg2_mfe611ef8088e71e0,
                  arg3_mfe611ef8088e71e0,
                  arg4_mfe611ef8088e71e0,
                  local21_2_mfe611ef8088e71e0,
                  local23_3_mfe611ef8088e71e0,
                  local40_20_mfe611ef8088e71e0,
                  0.25
               );
         return local20_1_mfe611ef8088e71e0;
      }
   }

   private static double sweep(
      Voxels arg0_m7ff3d75e556cdd79,
      double arg1_m7ff3d75e556cdd79,
      double arg2_m7ff3d75e556cdd79,
      double arg3_m7ff3d75e556cdd79,
      int arg4_m7ff3d75e556cdd79,
      double arg5_m7ff3d75e556cdd79
   ) {
      return arg0_m7ff3d75e556cdd79.collide(
         arg4_m7ff3d75e556cdd79,
         arg1_m7ff3d75e556cdd79 - 0.3,
         arg2_m7ff3d75e556cdd79,
         arg3_m7ff3d75e556cdd79 - 0.3,
         arg1_m7ff3d75e556cdd79 + 0.3,
         arg2_m7ff3d75e556cdd79 + 1.8,
         arg3_m7ff3d75e556cdd79 + 0.3,
         arg5_m7ff3d75e556cdd79
      );
   }

   public static boolean supported(Voxels arg0_m4fecb825be83057d, double arg1_m4fecb825be83057d, double arg2_m4fecb825be83057d, double arg3_m4fecb825be83057d) {
      return !arg0_m4fecb825be83057d.boxFree(
         arg1_m4fecb825be83057d - 0.3,
         arg2_m4fecb825be83057d - 0.25,
         arg3_m4fecb825be83057d - 0.3,
         arg1_m4fecb825be83057d + 0.3,
         arg2_m4fecb825be83057d - 0.001,
         arg3_m4fecb825be83057d + 0.3
      );
   }

   public static boolean edgeDrop(
      Voxels arg0_mdc8f0c85fb507a3c,
      double arg1_mdc8f0c85fb507a3c,
      double arg2_mdc8f0c85fb507a3c,
      double arg3_mdc8f0c85fb507a3c,
      double arg4_mdc8f0c85fb507a3c,
      double arg5_mdc8f0c85fb507a3c,
      MoveGeom.CellTest arg6_mdc8f0c85fb507a3c
   ) {
      double local12_1_mdc8f0c85fb507a3c = arg1_mdc8f0c85fb507a3c + arg4_mdc8f0c85fb507a3c * 2.0;
      double local14_2_mdc8f0c85fb507a3c = arg3_mdc8f0c85fb507a3c + arg5_mdc8f0c85fb507a3c * 2.0;
      if (!arg0_mdc8f0c85fb507a3c.boxFree(
         local12_1_mdc8f0c85fb507a3c - 0.3,
         arg2_mdc8f0c85fb507a3c - 0.25,
         local14_2_mdc8f0c85fb507a3c - 0.3,
         local12_1_mdc8f0c85fb507a3c + 0.3,
         arg2_mdc8f0c85fb507a3c - 0.001,
         local14_2_mdc8f0c85fb507a3c + 0.3
      )) {
         return false;
      }

      int local16_4_mdc8f0c85fb507a3c = floor(local12_1_mdc8f0c85fb507a3c);
      int local17_5_mdc8f0c85fb507a3c = floor(local14_2_mdc8f0c85fb507a3c);
      int local18_6_mdc8f0c85fb507a3c = floor(arg2_mdc8f0c85fb507a3c - 1.0);
      boolean local19_10_mdc8f0c85fb507a3c = arg0_mdc8f0c85fb507a3c.fluid(local16_4_mdc8f0c85fb507a3c, local18_6_mdc8f0c85fb507a3c, local17_5_mdc8f0c85fb507a3c)
         || arg0_mdc8f0c85fb507a3c.fluid(local16_4_mdc8f0c85fb507a3c, local18_6_mdc8f0c85fb507a3c - 1, local17_5_mdc8f0c85fb507a3c);
      if (!local19_10_mdc8f0c85fb507a3c
         && !arg0_mdc8f0c85fb507a3c.boxFree(
            local12_1_mdc8f0c85fb507a3c - 0.3,
            arg2_mdc8f0c85fb507a3c - 3.0,
            local14_2_mdc8f0c85fb507a3c - 0.3,
            local12_1_mdc8f0c85fb507a3c + 0.3,
            arg2_mdc8f0c85fb507a3c - 0.25,
            local14_2_mdc8f0c85fb507a3c + 0.3
         )) {
         int local20_13_mdc8f0c85fb507a3c = floor(arg2_mdc8f0c85fb507a3c + 0.01);

         for (int local21_14_mdc8f0c85fb507a3c = 1; local21_14_mdc8f0c85fb507a3c <= 3; local21_14_mdc8f0c85fb507a3c++) {
            int local22_15_mdc8f0c85fb507a3c = local20_13_mdc8f0c85fb507a3c - local21_14_mdc8f0c85fb507a3c;
            if (arg0_mdc8f0c85fb507a3c.solid(local16_4_mdc8f0c85fb507a3c, local22_15_mdc8f0c85fb507a3c - 1, local17_5_mdc8f0c85fb507a3c)) {
               return arg6_mdc8f0c85fb507a3c != null
                  && arg6_mdc8f0c85fb507a3c.test(local16_4_mdc8f0c85fb507a3c, local22_15_mdc8f0c85fb507a3c, local17_5_mdc8f0c85fb507a3c);
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static int landChoice(
      Voxels arg0_m372095acd594e158,
      double arg1_m372095acd594e158,
      double arg2_m372095acd594e158,
      double arg3_m372095acd594e158,
      double arg4_m372095acd594e158,
      double arg5_m372095acd594e158,
      double arg6_m372095acd594e158,
      double arg7_m372095acd594e158,
      double arg8_m372095acd594e158,
      boolean arg9_m372095acd594e158,
      boolean arg10_m372095acd594e158,
      int arg11_m372095acd594e158,
      int arg12_m372095acd594e158,
      int arg13_m372095acd594e158
   ) {
      MoveGeom.Flight local22_1_m372095acd594e158 = flyOn(
         arg0_m372095acd594e158,
         arg1_m372095acd594e158,
         arg2_m372095acd594e158,
         arg3_m372095acd594e158,
         arg4_m372095acd594e158,
         arg5_m372095acd594e158,
         arg6_m372095acd594e158,
         arg7_m372095acd594e158,
         arg8_m372095acd594e158,
         arg9_m372095acd594e158,
         arg10_m372095acd594e158,
         0,
         arg11_m372095acd594e158,
         arg12_m372095acd594e158,
         arg13_m372095acd594e158,
         new MoveGeom.Flight(),
         0,
         true
      );
      if (flightClean(arg0_m372095acd594e158, local22_1_m372095acd594e158, arg11_m372095acd594e158, arg12_m372095acd594e158, arg13_m372095acd594e158)) {
         return 2;
      } else {
         MoveGeom.Flight local23_3_m372095acd594e158 = flyOn(
            arg0_m372095acd594e158,
            arg1_m372095acd594e158,
            arg2_m372095acd594e158,
            arg3_m372095acd594e158,
            arg4_m372095acd594e158,
            arg5_m372095acd594e158,
            arg6_m372095acd594e158,
            arg7_m372095acd594e158,
            arg8_m372095acd594e158,
            arg9_m372095acd594e158,
            arg10_m372095acd594e158,
            1,
            arg11_m372095acd594e158,
            arg12_m372095acd594e158,
            arg13_m372095acd594e158,
            new MoveGeom.Flight(),
            0,
            true
         );
         if (flightClean(arg0_m372095acd594e158, local23_3_m372095acd594e158, arg11_m372095acd594e158, arg12_m372095acd594e158, arg13_m372095acd594e158)) {
            return 0;
         } else {
            boolean local24_5_m372095acd594e158 = flightUp(
               local22_1_m372095acd594e158, arg11_m372095acd594e158, arg12_m372095acd594e158, arg13_m372095acd594e158
            );
            boolean local25_6_m372095acd594e158 = flightUp(
               local23_3_m372095acd594e158, arg11_m372095acd594e158, arg12_m372095acd594e158, arg13_m372095acd594e158
            );
            if (local24_5_m372095acd594e158 != local25_6_m372095acd594e158) {
               return local24_5_m372095acd594e158 ? 1 : 0;
            } else if (local24_5_m372095acd594e158 && local22_1_m372095acd594e158.hit != local23_3_m372095acd594e158.hit) {
               return local22_1_m372095acd594e158.hit ? 0 : 1;
            } else {
               return 1;
            }
         }
      }
   }

   public static double[] stepOffset(
      Voxels arg0_m99a63b1dc0bbf19e,
      int arg1_m99a63b1dc0bbf19e,
      int arg2_m99a63b1dc0bbf19e,
      int arg3_m99a63b1dc0bbf19e,
      double arg4_m99a63b1dc0bbf19e,
      double arg5_m99a63b1dc0bbf19e
   ) {
      return stepOffset(
         arg0_m99a63b1dc0bbf19e, arg1_m99a63b1dc0bbf19e, arg2_m99a63b1dc0bbf19e, arg3_m99a63b1dc0bbf19e, arg4_m99a63b1dc0bbf19e, arg5_m99a63b1dc0bbf19e, true
      );
   }

   public static boolean straightAhead(
      double arg0_md81b7f3b01da4ca8,
      double arg1_md81b7f3b01da4ca8,
      double arg2_md81b7f3b01da4ca8,
      double arg3_md81b7f3b01da4ca8,
      MoveGeom.NodeAt arg4_md81b7f3b01da4ca8,
      double arg5_md81b7f3b01da4ca8
   ) {
      double local11_1_md81b7f3b01da4ca8 = arg2_md81b7f3b01da4ca8 - arg0_md81b7f3b01da4ca8;
      double local13_2_md81b7f3b01da4ca8 = arg3_md81b7f3b01da4ca8 - arg1_md81b7f3b01da4ca8;
      double local15_3_md81b7f3b01da4ca8 = Math.sqrt(
         local11_1_md81b7f3b01da4ca8 * local11_1_md81b7f3b01da4ca8 + local13_2_md81b7f3b01da4ca8 * local13_2_md81b7f3b01da4ca8
      );
      if (local15_3_md81b7f3b01da4ca8 < 1.0E-6) {
         return false;
      }

      double local17_5_md81b7f3b01da4ca8 = local11_1_md81b7f3b01da4ca8 / local15_3_md81b7f3b01da4ca8;
      double local19_6_md81b7f3b01da4ca8 = local13_2_md81b7f3b01da4ca8 / local15_3_md81b7f3b01da4ca8;

      for (int local21_7_md81b7f3b01da4ca8 = 0; local21_7_md81b7f3b01da4ca8 < 64; local21_7_md81b7f3b01da4ca8++) {
         double[] local22_8_md81b7f3b01da4ca8 = arg4_md81b7f3b01da4ca8.at(local21_7_md81b7f3b01da4ca8);
         if (local22_8_md81b7f3b01da4ca8 == null) {
            break;
         }

         double local23_10_md81b7f3b01da4ca8 = local22_8_md81b7f3b01da4ca8[0] - arg0_md81b7f3b01da4ca8;
         double local25_11_md81b7f3b01da4ca8 = local22_8_md81b7f3b01da4ca8[1] - arg1_md81b7f3b01da4ca8;
         double local27_12_md81b7f3b01da4ca8 = local23_10_md81b7f3b01da4ca8 * local17_5_md81b7f3b01da4ca8
            + local25_11_md81b7f3b01da4ca8 * local19_6_md81b7f3b01da4ca8;
         if (local21_7_md81b7f3b01da4ca8 == 0 && local27_12_md81b7f3b01da4ca8 < 0.3) {
            return false;
         }

         if (local27_12_md81b7f3b01da4ca8 > local15_3_md81b7f3b01da4ca8 + 0.5) {
            break;
         }

         if (Math.abs(local23_10_md81b7f3b01da4ca8 * local19_6_md81b7f3b01da4ca8 - local25_11_md81b7f3b01da4ca8 * local17_5_md81b7f3b01da4ca8)
            > arg5_md81b7f3b01da4ca8) {
            return false;
         }

         if (Math.abs(local22_8_md81b7f3b01da4ca8[0] - arg2_md81b7f3b01da4ca8) < 1.0E-6
            && Math.abs(local22_8_md81b7f3b01da4ca8[1] - arg3_md81b7f3b01da4ca8) < 1.0E-6) {
            break;
         }
      }

      return true;
   }

   public static boolean jumpRoom(
      Voxels arg0_m6dc5d868f8b316a9,
      double arg1_m6dc5d868f8b316a9,
      double arg2_m6dc5d868f8b316a9,
      double arg3_m6dc5d868f8b316a9,
      double arg4_m6dc5d868f8b316a9,
      double arg5_m6dc5d868f8b316a9,
      double arg6_m6dc5d868f8b316a9
   ) {
      double local13_1_m6dc5d868f8b316a9 = 0.0;

      while (true) {
         double local15_2_m6dc5d868f8b316a9 = Math.min(local13_1_m6dc5d868f8b316a9, Math.max(0.0, arg6_m6dc5d868f8b316a9));
         double local17_3_m6dc5d868f8b316a9 = arg1_m6dc5d868f8b316a9 + arg4_m6dc5d868f8b316a9 * local15_2_m6dc5d868f8b316a9;
         double local19_4_m6dc5d868f8b316a9 = arg3_m6dc5d868f8b316a9 + arg5_m6dc5d868f8b316a9 * local15_2_m6dc5d868f8b316a9;
         if (!arg0_m6dc5d868f8b316a9.boxFree(
            local17_3_m6dc5d868f8b316a9 - 0.3,
            arg2_m6dc5d868f8b316a9 + 1.8,
            local19_4_m6dc5d868f8b316a9 - 0.3,
            local17_3_m6dc5d868f8b316a9 + 0.3,
            arg2_m6dc5d868f8b316a9 + 2.85,
            local19_4_m6dc5d868f8b316a9 + 0.3
         )) {
            return false;
         }

         if (local15_2_m6dc5d868f8b316a9 >= arg6_m6dc5d868f8b316a9) {
            return true;
         }

         local13_1_m6dc5d868f8b316a9 += 0.3;
      }
   }

   public static int stopKeys(
      float arg0_mb21a64ce527cba1d,
      double arg1_mb21a64ce527cba1d,
      double arg2_mb21a64ce527cba1d,
      double arg3_mb21a64ce527cba1d,
      double arg4_mb21a64ce527cba1d,
      double arg5_mb21a64ce527cba1d,
      double arg6_mb21a64ce527cba1d,
      double arg7_mb21a64ce527cba1d,
      double arg8_mb21a64ce527cba1d
   ) {
      double local17_1_mb21a64ce527cba1d = arg5_mb21a64ce527cba1d - (arg1_mb21a64ce527cba1d + arg3_mb21a64ce527cba1d * arg7_mb21a64ce527cba1d);
      double local19_2_mb21a64ce527cba1d = arg6_mb21a64ce527cba1d - (arg2_mb21a64ce527cba1d + arg4_mb21a64ce527cba1d * arg7_mb21a64ce527cba1d);
      double local21_3_mb21a64ce527cba1d = Math.sqrt(
         local17_1_mb21a64ce527cba1d * local17_1_mb21a64ce527cba1d + local19_2_mb21a64ce527cba1d * local19_2_mb21a64ce527cba1d
      );
      if (local21_3_mb21a64ce527cba1d < arg8_mb21a64ce527cba1d) {
         return 0;
      }

      double local23_5_mb21a64ce527cba1d = Math.toRadians(arg0_mb21a64ce527cba1d);
      double local25_6_mb21a64ce527cba1d = Math.sin(local23_5_mb21a64ce527cba1d);
      double local27_7_mb21a64ce527cba1d = Math.cos(local23_5_mb21a64ce527cba1d);
      double local29_8_mb21a64ce527cba1d = (
            -local17_1_mb21a64ce527cba1d * local25_6_mb21a64ce527cba1d + local19_2_mb21a64ce527cba1d * local27_7_mb21a64ce527cba1d
         )
         / local21_3_mb21a64ce527cba1d;
      double local31_9_mb21a64ce527cba1d = (
            local17_1_mb21a64ce527cba1d * local27_7_mb21a64ce527cba1d + local19_2_mb21a64ce527cba1d * local25_6_mb21a64ce527cba1d
         )
         / local21_3_mb21a64ce527cba1d;
      int local33_10_mb21a64ce527cba1d = 0;
      if (local29_8_mb21a64ce527cba1d > 0.38) {
         local33_10_mb21a64ce527cba1d |= 1;
      } else if (local29_8_mb21a64ce527cba1d < -0.38) {
         local33_10_mb21a64ce527cba1d |= 64;
      }

      if (local31_9_mb21a64ce527cba1d > 0.38) {
         local33_10_mb21a64ce527cba1d |= 2;
      } else if (local31_9_mb21a64ce527cba1d < -0.38) {
         local33_10_mb21a64ce527cba1d |= 4;
      }

      return local33_10_mb21a64ce527cba1d;
   }

   public static int fallGuardCode(
      Voxels arg0_m2a077133608f4b69,
      double arg1_m2a077133608f4b69,
      double arg2_m2a077133608f4b69,
      double arg3_m2a077133608f4b69,
      double arg4_m2a077133608f4b69,
      double arg5_m2a077133608f4b69,
      float arg6_m2a077133608f4b69,
      float arg7_m2a077133608f4b69,
      float arg8_m2a077133608f4b69,
      boolean arg9_m2a077133608f4b69,
      boolean arg10_m2a077133608f4b69,
      double arg11_m2a077133608f4b69,
      MoveGeom.CellTest arg12_m2a077133608f4b69,
      MoveGeom.LandingPlan arg13_m2a077133608f4b69,
      double[] arg14_m2a077133608f4b69,
      double arg15_m2a077133608f4b69,
      double arg16_m2a077133608f4b69
   ) {
      return fallGuardCode(
         arg0_m2a077133608f4b69,
         arg1_m2a077133608f4b69,
         arg2_m2a077133608f4b69,
         arg3_m2a077133608f4b69,
         arg4_m2a077133608f4b69,
         arg5_m2a077133608f4b69,
         arg6_m2a077133608f4b69,
         arg7_m2a077133608f4b69,
         arg8_m2a077133608f4b69,
         arg9_m2a077133608f4b69,
         arg10_m2a077133608f4b69,
         arg11_m2a077133608f4b69,
         arg12_m2a077133608f4b69,
         arg13_m2a077133608f4b69,
         arg14_m2a077133608f4b69,
         arg15_m2a077133608f4b69,
         arg16_m2a077133608f4b69,
         false,
         null
      );
   }

   private static int airStrafe(
      double arg0_m6a31e8369143017a,
      double arg1_m6a31e8369143017a,
      double arg2_m6a31e8369143017a,
      double arg3_m6a31e8369143017a,
      double arg4_m6a31e8369143017a,
      double arg5_m6a31e8369143017a
   ) {
      double local12_1_m6a31e8369143017a = arg4_m6a31e8369143017a - arg0_m6a31e8369143017a;
      double local14_2_m6a31e8369143017a = arg5_m6a31e8369143017a - arg1_m6a31e8369143017a;
      if (local12_1_m6a31e8369143017a * local12_1_m6a31e8369143017a + local14_2_m6a31e8369143017a * local14_2_m6a31e8369143017a < 1.0E-6) {
         return 0;
      }

      float local16_4_m6a31e8369143017a = (float)Math.toDegrees(Math.atan2(-arg2_m6a31e8369143017a, arg3_m6a31e8369143017a));
      int local17_5_m6a31e8369143017a = airHoldKeys(
         wrapDegrees((float)Math.toDegrees(Math.atan2(-local12_1_m6a31e8369143017a, local14_2_m6a31e8369143017a)) - local16_4_m6a31e8369143017a)
      );
      return ((local17_5_m6a31e8369143017a & 2) != 0 ? 1 : 0) - ((local17_5_m6a31e8369143017a & 4) != 0 ? 1 : 0);
   }

   public static int stepJump(
      Voxels arg0_m01db065399dea118,
      double arg1_m01db065399dea118,
      double arg2_m01db065399dea118,
      double arg3_m01db065399dea118,
      double arg4_m01db065399dea118,
      double arg5_m01db065399dea118,
      float arg6_m01db065399dea118,
      double arg7_m01db065399dea118,
      boolean arg8_m01db065399dea118,
      boolean arg9_m01db065399dea118,
      int arg10_m01db065399dea118,
      int arg11_m01db065399dea118,
      int arg12_m01db065399dea118,
      int arg13_m01db065399dea118
   ) {
      return stepJump(
         arg0_m01db065399dea118,
         arg1_m01db065399dea118,
         arg2_m01db065399dea118,
         arg3_m01db065399dea118,
         arg4_m01db065399dea118,
         arg5_m01db065399dea118,
         arg6_m01db065399dea118,
         arg6_m01db065399dea118,
         arg7_m01db065399dea118,
         arg8_m01db065399dea118,
         arg9_m01db065399dea118,
         arg10_m01db065399dea118,
         arg11_m01db065399dea118,
         arg12_m01db065399dea118,
         arg13_m01db065399dea118
      );
   }

   public static double[] stepOffset(
      Voxels arg0_mfa469bd7bb0ce2a5,
      int arg1_mfa469bd7bb0ce2a5,
      int arg2_mfa469bd7bb0ce2a5,
      int arg3_mfa469bd7bb0ce2a5,
      double arg4_mfa469bd7bb0ce2a5,
      double arg5_mfa469bd7bb0ce2a5,
      boolean arg6_mfa469bd7bb0ce2a5
   ) {
      boolean local9_4_mfa469bd7bb0ce2a5 = !arg6_mfa469bd7bb0ce2a5
         || arg0_mfa469bd7bb0ce2a5.fluid(arg1_mfa469bd7bb0ce2a5, arg2_mfa469bd7bb0ce2a5, arg3_mfa469bd7bb0ce2a5);
      int local10_8_mfa469bd7bb0ce2a5 = arg4_mfa469bd7bb0ce2a5 > 0.1 ? 1 : (arg4_mfa469bd7bb0ce2a5 < -0.1 ? -1 : 0);
      int local11_12_mfa469bd7bb0ce2a5 = arg5_mfa469bd7bb0ce2a5 > 0.1 ? 1 : (arg5_mfa469bd7bb0ce2a5 < -0.1 ? -1 : 0);
      if (local10_8_mfa469bd7bb0ce2a5 != 0
         && stepWall(arg0_mfa469bd7bb0ce2a5, arg1_mfa469bd7bb0ce2a5 + local10_8_mfa469bd7bb0ce2a5, arg2_mfa469bd7bb0ce2a5, arg3_mfa469bd7bb0ce2a5)
         && (
            local9_4_mfa469bd7bb0ce2a5
               || !stepDrop(arg0_mfa469bd7bb0ce2a5, arg1_mfa469bd7bb0ce2a5 - local10_8_mfa469bd7bb0ce2a5, arg2_mfa469bd7bb0ce2a5, arg3_mfa469bd7bb0ce2a5)
         )) {
         arg4_mfa469bd7bb0ce2a5 = local10_8_mfa469bd7bb0ce2a5 * 0.1;
         local10_8_mfa469bd7bb0ce2a5 = 0;
      }

      if (local11_12_mfa469bd7bb0ce2a5 != 0
         && stepWall(arg0_mfa469bd7bb0ce2a5, arg1_mfa469bd7bb0ce2a5, arg2_mfa469bd7bb0ce2a5, arg3_mfa469bd7bb0ce2a5 + local11_12_mfa469bd7bb0ce2a5)
         && (
            local9_4_mfa469bd7bb0ce2a5
               || !stepDrop(arg0_mfa469bd7bb0ce2a5, arg1_mfa469bd7bb0ce2a5, arg2_mfa469bd7bb0ce2a5, arg3_mfa469bd7bb0ce2a5 - local11_12_mfa469bd7bb0ce2a5)
         )) {
         arg5_mfa469bd7bb0ce2a5 = local11_12_mfa469bd7bb0ce2a5 * 0.1;
         local11_12_mfa469bd7bb0ce2a5 = 0;
      }

      if (local10_8_mfa469bd7bb0ce2a5 != 0
         && local11_12_mfa469bd7bb0ce2a5 != 0
         && stepWall(
            arg0_mfa469bd7bb0ce2a5,
            arg1_mfa469bd7bb0ce2a5 + local10_8_mfa469bd7bb0ce2a5,
            arg2_mfa469bd7bb0ce2a5,
            arg3_mfa469bd7bb0ce2a5 + local11_12_mfa469bd7bb0ce2a5
         )
         && (
            local9_4_mfa469bd7bb0ce2a5
               || !stepDrop(
                  arg0_mfa469bd7bb0ce2a5,
                  arg1_mfa469bd7bb0ce2a5 - local10_8_mfa469bd7bb0ce2a5,
                  arg2_mfa469bd7bb0ce2a5,
                  arg3_mfa469bd7bb0ce2a5 - local11_12_mfa469bd7bb0ce2a5
               )
         )) {
         if (Math.abs(arg4_mfa469bd7bb0ce2a5) < Math.abs(arg5_mfa469bd7bb0ce2a5)) {
            arg4_mfa469bd7bb0ce2a5 = local10_8_mfa469bd7bb0ce2a5 * 0.1;
         } else {
            arg5_mfa469bd7bb0ce2a5 = local11_12_mfa469bd7bb0ce2a5 * 0.1;
         }
      }

      return new double[]{arg4_mfa469bd7bb0ce2a5, arg5_mfa469bd7bb0ce2a5};
   }

   public static boolean bodyFits(Voxels arg0_m9f4dcaaf65ed3270, double arg1_m9f4dcaaf65ed3270, double arg2_m9f4dcaaf65ed3270, double arg3_m9f4dcaaf65ed3270) {
      return arg0_m9f4dcaaf65ed3270.boxFree(
         arg1_m9f4dcaaf65ed3270 - 0.3,
         arg2_m9f4dcaaf65ed3270 + 0.01,
         arg3_m9f4dcaaf65ed3270 - 0.3,
         arg1_m9f4dcaaf65ed3270 + 0.3,
         arg2_m9f4dcaaf65ed3270 + 1.79,
         arg3_m9f4dcaaf65ed3270 + 0.3
      );
   }

   public static boolean cornerDip(Voxels arg0_m4e4bd7cb6a2d1371, int arg1_m4e4bd7cb6a2d1371, int arg2_m4e4bd7cb6a2d1371, int arg3_m4e4bd7cb6a2d1371) {
      return !arg0_m4e4bd7cb6a2d1371.solid(arg1_m4e4bd7cb6a2d1371, arg2_m4e4bd7cb6a2d1371 - 1, arg3_m4e4bd7cb6a2d1371)
         && !arg0_m4e4bd7cb6a2d1371.fluid(arg1_m4e4bd7cb6a2d1371, arg2_m4e4bd7cb6a2d1371 - 1, arg3_m4e4bd7cb6a2d1371)
         && arg0_m4e4bd7cb6a2d1371.solid(arg1_m4e4bd7cb6a2d1371, arg2_m4e4bd7cb6a2d1371 - 2, arg3_m4e4bd7cb6a2d1371)
         && !arg0_m4e4bd7cb6a2d1371.fluid(arg1_m4e4bd7cb6a2d1371, arg2_m4e4bd7cb6a2d1371 - 2, arg3_m4e4bd7cb6a2d1371);
   }

   public static int swimKeys(boolean arg0_m7ac14bf1f2bbe7e5, boolean arg1_m7ac14bf1f2bbe7e5, boolean arg2_m7ac14bf1f2bbe7e5) {
      if (arg2_m7ac14bf1f2bbe7e5) {
         return 16;
      } else {
         return !arg0_m7ac14bf1f2bbe7e5 && !arg1_m7ac14bf1f2bbe7e5 ? 17 : 9;
      }
   }

   public static MoveGeom.Direct directKeys(
      Voxels arg0_m62b4431ffd169a68,
      double arg1_m62b4431ffd169a68,
      double arg2_m62b4431ffd169a68,
      double arg3_m62b4431ffd169a68,
      double arg4_m62b4431ffd169a68,
      double arg5_m62b4431ffd169a68,
      boolean arg6_m62b4431ffd169a68,
      boolean arg7_m62b4431ffd169a68,
      float arg8_m62b4431ffd169a68,
      double arg9_m62b4431ffd169a68,
      double arg10_m62b4431ffd169a68,
      double arg11_m62b4431ffd169a68,
      float arg12_m62b4431ffd169a68,
      MoveGeom.CellTest arg13_m62b4431ffd169a68
   ) {
      MoveGeom.Direct local22_1_m62b4431ffd169a68 = new MoveGeom.Direct();
      double local23_2_m62b4431ffd169a68 = arg9_m62b4431ffd169a68 - arg1_m62b4431ffd169a68;
      double local25_3_m62b4431ffd169a68 = arg11_m62b4431ffd169a68 - arg3_m62b4431ffd169a68;
      float local27_4_m62b4431ffd169a68 = (float)Math.toDegrees(Math.atan2(-local23_2_m62b4431ffd169a68, local25_3_m62b4431ffd169a68));
      float local28_5_m62b4431ffd169a68 = wrapDegrees(local27_4_m62b4431ffd169a68 - arg8_m62b4431ffd169a68);
      float local29_6_m62b4431ffd169a68 = Math.abs(local28_5_m62b4431ffd169a68);
      local22_1_m62b4431ffd169a68.err = local28_5_m62b4431ffd169a68;
      boolean local30_9_m62b4431ffd169a68 = arg6_m62b4431ffd169a68
         && local23_2_m62b4431ffd169a68 * local23_2_m62b4431ffd169a68 + local25_3_m62b4431ffd169a68 * local25_3_m62b4431ffd169a68 < 6.25
         && local29_6_m62b4431ffd169a68 > 100.0F;
      boolean local31_14_m62b4431ffd169a68 = local29_6_m62b4431ffd169a68 <= 150.0F && !local30_9_m62b4431ffd169a68 || !arg6_m62b4431ffd169a68;
      local22_1_m62b4431ffd169a68.forward = local31_14_m62b4431ffd169a68;
      if (local31_14_m62b4431ffd169a68
         && arg6_m62b4431ffd169a68
         && edgeDrop(
            arg0_m62b4431ffd169a68,
            arg1_m62b4431ffd169a68,
            arg2_m62b4431ffd169a68,
            arg3_m62b4431ffd169a68,
            arg4_m62b4431ffd169a68,
            arg5_m62b4431ffd169a68,
            arg13_m62b4431ffd169a68
         )) {
         local22_1_m62b4431ffd169a68.keys = 32;
         return local22_1_m62b4431ffd169a68;
      }

      int local32_16_m62b4431ffd169a68 = 0;
      if (local31_14_m62b4431ffd169a68) {
         local32_16_m62b4431ffd169a68 |= 9;
         if (local29_6_m62b4431ffd169a68 > arg12_m62b4431ffd169a68) {
            local32_16_m62b4431ffd169a68 |= local28_5_m62b4431ffd169a68 < 0.0F ? 2 : 4;
         }
      } else if (BACK_STEER
         && arg6_m62b4431ffd169a68
         && !arg7_m62b4431ffd169a68
         && slip(arg0_m62b4431ffd169a68, arg1_m62b4431ffd169a68, arg2_m62b4431ffd169a68, arg3_m62b4431ffd169a68) <= 0.7) {
         int local33_20_m62b4431ffd169a68 = Math.round(local28_5_m62b4431ffd169a68 / 45.0F);
         if (local33_20_m62b4431ffd169a68 > -4 && local33_20_m62b4431ffd169a68 < 4) {
            if (Math.abs(local33_20_m62b4431ffd169a68) == 3) {
               local32_16_m62b4431ffd169a68 |= 64;
            }

            local32_16_m62b4431ffd169a68 |= local33_20_m62b4431ffd169a68 < 0 ? 2 : 4;
         } else {
            local32_16_m62b4431ffd169a68 |= 64;
         }
      }

      double local33_27_m62b4431ffd169a68 = arg4_m62b4431ffd169a68 * arg4_m62b4431ffd169a68 + arg5_m62b4431ffd169a68 * arg5_m62b4431ffd169a68;
      boolean local35_30_m62b4431ffd169a68 = local33_27_m62b4431ffd169a68 > 0.0144;
      double local36_31_m62b4431ffd169a68 = Math.sqrt(
         local23_2_m62b4431ffd169a68 * local23_2_m62b4431ffd169a68 + local25_3_m62b4431ffd169a68 * local25_3_m62b4431ffd169a68
      );
      boolean local38_34_m62b4431ffd169a68 = arg10_m62b4431ffd169a68 > arg2_m62b4431ffd169a68 + 0.5;
      double local39_39_m62b4431ffd169a68 = local36_31_m62b4431ffd169a68 > 0.001 && arg6_m62b4431ffd169a68
         ? stepFaceAlong(
            arg0_m62b4431ffd169a68,
            arg1_m62b4431ffd169a68,
            arg2_m62b4431ffd169a68,
            arg3_m62b4431ffd169a68,
            local23_2_m62b4431ffd169a68 / local36_31_m62b4431ffd169a68,
            local25_3_m62b4431ffd169a68 / local36_31_m62b4431ffd169a68,
            Math.min(3.0, local36_31_m62b4431ffd169a68),
            local38_34_m62b4431ffd169a68 ? 0.3 : 0.1
         )
         : -1.0;
      local22_1_m62b4431ffd169a68.faceLine = local39_39_m62b4431ffd169a68;
      boolean local41_42_m62b4431ffd169a68 = arg7_m62b4431ffd169a68 && arg6_m62b4431ffd169a68;
      boolean local42_46_m62b4431ffd169a68 = local39_39_m62b4431ffd169a68 >= 0.0
         && local39_39_m62b4431ffd169a68 < 1.2
         && (local35_30_m62b4431ffd169a68 || local41_42_m62b4431ffd169a68 && local29_6_m62b4431ffd169a68 < 35.0F);
      local22_1_m62b4431ffd169a68.stepUp = local42_46_m62b4431ffd169a68;
      boolean local43_49_m62b4431ffd169a68 = local35_30_m62b4431ffd169a68
         && local39_39_m62b4431ffd169a68 >= 0.0
         && arg6_m62b4431ffd169a68
         && stepFaceVel(
               arg0_m62b4431ffd169a68,
               arg1_m62b4431ffd169a68,
               arg2_m62b4431ffd169a68,
               arg3_m62b4431ffd169a68,
               arg4_m62b4431ffd169a68,
               arg5_m62b4431ffd169a68,
               3.0
            )
            >= 0.0;
      if (local31_14_m62b4431ffd169a68 && arg6_m62b4431ffd169a68 && (local42_46_m62b4431ffd169a68 || local43_49_m62b4431ffd169a68)) {
         local32_16_m62b4431ffd169a68 |= 16;
         local22_1_m62b4431ffd169a68.stepCell = stepCellAlong(
            arg0_m62b4431ffd169a68,
            arg1_m62b4431ffd169a68,
            arg2_m62b4431ffd169a68,
            arg3_m62b4431ffd169a68,
            local23_2_m62b4431ffd169a68 / local36_31_m62b4431ffd169a68,
            local25_3_m62b4431ffd169a68 / local36_31_m62b4431ffd169a68,
            local39_39_m62b4431ffd169a68,
            local38_34_m62b4431ffd169a68 ? 0.3 : 0.1
         );
         local22_1_m62b4431ffd169a68.stepEarly = !local42_46_m62b4431ffd169a68;
      }

      local22_1_m62b4431ffd169a68.keys = local32_16_m62b4431ffd169a68;
      return local22_1_m62b4431ffd169a68;
   }

   private static boolean stepWall(Voxels arg0_m8edf9e2cc7cfe873, int arg1_m8edf9e2cc7cfe873, int arg2_m8edf9e2cc7cfe873, int arg3_m8edf9e2cc7cfe873) {
      return arg0_m8edf9e2cc7cfe873.solid(arg1_m8edf9e2cc7cfe873, arg2_m8edf9e2cc7cfe873, arg3_m8edf9e2cc7cfe873)
         || arg0_m8edf9e2cc7cfe873.solid(arg1_m8edf9e2cc7cfe873, arg2_m8edf9e2cc7cfe873 + 1, arg3_m8edf9e2cc7cfe873);
   }

   public static boolean fallGuard(
      Voxels arg0_m4e8f10b3c61339e9,
      double arg1_m4e8f10b3c61339e9,
      double arg2_m4e8f10b3c61339e9,
      double arg3_m4e8f10b3c61339e9,
      double arg4_m4e8f10b3c61339e9,
      double arg5_m4e8f10b3c61339e9,
      float arg6_m4e8f10b3c61339e9,
      float arg7_m4e8f10b3c61339e9,
      float arg8_m4e8f10b3c61339e9,
      boolean arg9_m4e8f10b3c61339e9,
      boolean arg10_m4e8f10b3c61339e9,
      double arg11_m4e8f10b3c61339e9,
      MoveGeom.CellTest arg12_m4e8f10b3c61339e9,
      MoveGeom.LandingPlan arg13_m4e8f10b3c61339e9
   ) {
      return fallGuard(
         arg0_m4e8f10b3c61339e9,
         arg1_m4e8f10b3c61339e9,
         arg2_m4e8f10b3c61339e9,
         arg3_m4e8f10b3c61339e9,
         arg4_m4e8f10b3c61339e9,
         arg5_m4e8f10b3c61339e9,
         arg6_m4e8f10b3c61339e9,
         arg7_m4e8f10b3c61339e9,
         arg8_m4e8f10b3c61339e9,
         arg9_m4e8f10b3c61339e9,
         arg10_m4e8f10b3c61339e9,
         arg11_m4e8f10b3c61339e9,
         arg12_m4e8f10b3c61339e9,
         arg13_m4e8f10b3c61339e9,
         Double.NaN,
         Double.NaN
      );
   }

   private static int floor(double arg0_mf600317ab8852284) {
      int local2_1_mf600317ab8852284 = (int)arg0_mf600317ab8852284;
      return arg0_mf600317ab8852284 < local2_1_mf600317ab8852284 ? local2_1_mf600317ab8852284 - 1 : local2_1_mf600317ab8852284;
   }

   public static int simulate(
      Voxels arg0_mc692deca32400574,
      double arg1_mc692deca32400574,
      double arg2_mc692deca32400574,
      double arg3_mc692deca32400574,
      double arg4_mc692deca32400574,
      double arg5_mc692deca32400574,
      double arg6_mc692deca32400574,
      double arg7_mc692deca32400574,
      double arg8_mc692deca32400574,
      double arg9_mc692deca32400574,
      boolean arg10_mc692deca32400574,
      boolean arg11_mc692deca32400574,
      double arg12_mc692deca32400574,
      MoveGeom.CellTest arg13_mc692deca32400574,
      MoveGeom.LandingPlan arg14_mc692deca32400574,
      double[] arg15_mc692deca32400574,
      int arg16_mc692deca32400574,
      double arg17_mc692deca32400574,
      double arg18_mc692deca32400574
   ) {
      int local31_1_mc692deca32400574 = 0;
      boolean local32_2_mc692deca32400574 = false;
      boolean local33_3_mc692deca32400574 = false;
      float local34_4_mc692deca32400574 = (float)Math.toDegrees(Math.atan2(-arg8_mc692deca32400574, arg9_mc692deca32400574));
      double local35_5_mc692deca32400574 = -0.0784;
      boolean local37_6_mc692deca32400574 = true;
      double local38_7_mc692deca32400574 = arg2_mc692deca32400574;
      double local40_8_mc692deca32400574 = 0.0;

      for (int local42_9_mc692deca32400574 = 0; local42_9_mc692deca32400574 < 40; local42_9_mc692deca32400574++) {
         boolean local43_13_mc692deca32400574 = local42_9_mc692deca32400574 == 0 || !local37_6_mc692deca32400574 && arg16_mc692deca32400574 != 1;
         boolean local44_14_mc692deca32400574 = local37_6_mc692deca32400574;
         double local45_17_mc692deca32400574 = local44_14_mc692deca32400574
            ? slip(arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574)
            : 1.0;
         if (local42_9_mc692deca32400574 == 0 && arg10_mc692deca32400574) {
            local35_5_mc692deca32400574 = 0.42;
            if (arg11_mc692deca32400574) {
               arg4_mc692deca32400574 += arg8_mc692deca32400574 * 0.2;
               arg5_mc692deca32400574 += arg9_mc692deca32400574 * 0.2;
            }
         }

         if (local43_13_mc692deca32400574) {
            double local47_19_mc692deca32400574 = arg6_mc692deca32400574;
            double local49_20_mc692deca32400574 = arg7_mc692deca32400574;
            if (arg15_mc692deca32400574 != null
               && local31_1_mc692deca32400574 + 3 < arg15_mc692deca32400574.length
               && floor(arg1_mc692deca32400574) == floor(arg15_mc692deca32400574[local31_1_mc692deca32400574])
               && floor(arg3_mc692deca32400574) == floor(arg15_mc692deca32400574[local31_1_mc692deca32400574 + 1])) {
               local31_1_mc692deca32400574 += 2;
            }

            if (!local37_6_mc692deca32400574 && arg16_mc692deca32400574 == 2 && arg15_mc692deca32400574 != null) {
               double local51_22_mc692deca32400574 = arg15_mc692deca32400574[local31_1_mc692deca32400574];
               double local53_23_mc692deca32400574 = arg15_mc692deca32400574[local31_1_mc692deca32400574 + 1];
               double local55_24_mc692deca32400574 = local51_22_mc692deca32400574 - arg1_mc692deca32400574;
               double local57_25_mc692deca32400574 = local53_23_mc692deca32400574 - arg3_mc692deca32400574;
               double local59_26_mc692deca32400574 = Math.sqrt(
                  local55_24_mc692deca32400574 * local55_24_mc692deca32400574 + local57_25_mc692deca32400574 * local57_25_mc692deca32400574
               );
               if (local59_26_mc692deca32400574 > 1.0E-6) {
                  int local61_27_mc692deca32400574 = airHoldKeys(
                     wrapDegrees((float)Math.toDegrees(Math.atan2(-local55_24_mc692deca32400574, local57_25_mc692deca32400574)) - local34_4_mc692deca32400574)
                  );
                  double local62_30_mc692deca32400574 = (local61_27_mc692deca32400574 & 1) != 0 ? 0.98 : 0.0;
                  double local64_35_mc692deca32400574 = (((local61_27_mc692deca32400574 & 2) != 0 ? 1 : 0) - ((local61_27_mc692deca32400574 & 4) != 0 ? 1 : 0))
                     * 0.98;
                  double local66_36_mc692deca32400574 = Math.sqrt(
                     local62_30_mc692deca32400574 * local62_30_mc692deca32400574 + local64_35_mc692deca32400574 * local64_35_mc692deca32400574
                  );
                  if (local66_36_mc692deca32400574 > 1.0) {
                     local62_30_mc692deca32400574 /= local66_36_mc692deca32400574;
                     local64_35_mc692deca32400574 /= local66_36_mc692deca32400574;
                  }

                  local47_19_mc692deca32400574 = local64_35_mc692deca32400574 * arg9_mc692deca32400574 + local62_30_mc692deca32400574 * arg8_mc692deca32400574;
                  local49_20_mc692deca32400574 = local62_30_mc692deca32400574 * arg9_mc692deca32400574 - local64_35_mc692deca32400574 * arg8_mc692deca32400574;
               }
            }

            if (!local37_6_mc692deca32400574 && arg16_mc692deca32400574 == 3 && arg15_mc692deca32400574 != null && arg15_mc692deca32400574.length >= 3) {
               double local51_39_mc692deca32400574 = arg15_mc692deca32400574[0] - arg1_mc692deca32400574;
               double local53_40_mc692deca32400574 = arg15_mc692deca32400574[1] - arg3_mc692deca32400574;
               int local55_43_mc692deca32400574 = local51_39_mc692deca32400574 * local51_39_mc692deca32400574
                        + local53_40_mc692deca32400574 * local53_40_mc692deca32400574
                     < 1.44
                  ? fallAirKeys(
                     arg1_mc692deca32400574,
                     arg2_mc692deca32400574,
                     arg3_mc692deca32400574,
                     arg4_mc692deca32400574,
                     local35_5_mc692deca32400574,
                     arg5_mc692deca32400574,
                     local34_4_mc692deca32400574,
                     arg15_mc692deca32400574[0],
                     arg15_mc692deca32400574[2],
                     arg15_mc692deca32400574[1]
                  )
                  : airHoldKeys(
                     wrapDegrees((float)Math.toDegrees(Math.atan2(-local51_39_mc692deca32400574, local53_40_mc692deca32400574)) - local34_4_mc692deca32400574)
                  );
               double local56_48_mc692deca32400574 = ((local55_43_mc692deca32400574 & 1) != 0 ? 0.98 : 0.0)
                  - ((local55_43_mc692deca32400574 & 64) != 0 ? 0.98 : 0.0);
               double local58_53_mc692deca32400574 = (((local55_43_mc692deca32400574 & 2) != 0 ? 1 : 0) - ((local55_43_mc692deca32400574 & 4) != 0 ? 1 : 0))
                  * 0.98;
               double local60_54_mc692deca32400574 = Math.sqrt(
                  local56_48_mc692deca32400574 * local56_48_mc692deca32400574 + local58_53_mc692deca32400574 * local58_53_mc692deca32400574
               );
               if (local60_54_mc692deca32400574 > 1.0) {
                  local56_48_mc692deca32400574 /= local60_54_mc692deca32400574;
                  local58_53_mc692deca32400574 /= local60_54_mc692deca32400574;
               }

               local47_19_mc692deca32400574 = local58_53_mc692deca32400574 * arg9_mc692deca32400574 + local56_48_mc692deca32400574 * arg8_mc692deca32400574;
               local49_20_mc692deca32400574 = local56_48_mc692deca32400574 * arg9_mc692deca32400574 - local58_53_mc692deca32400574 * arg8_mc692deca32400574;
            }

            double local51_60_mc692deca32400574 = local37_6_mc692deca32400574
               ? groundAccel(arg12_mc692deca32400574, local45_17_mc692deca32400574)
               : (arg11_mc692deca32400574 ? 0.026 : 0.02);
            arg4_mc692deca32400574 += local47_19_mc692deca32400574 * local51_60_mc692deca32400574;
            arg5_mc692deca32400574 += local49_20_mc692deca32400574 * local51_60_mc692deca32400574;
         }

         double local47_62_mc692deca32400574 = arg4_mc692deca32400574;
         double local49_63_mc692deca32400574 = arg5_mc692deca32400574;
         double local51_64_mc692deca32400574 = local35_5_mc692deca32400574;
         boolean local53_68_mc692deca32400574 = local37_6_mc692deca32400574
            || local40_8_mc692deca32400574 < 0.6
               && !canFall(
                  arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 0.0, 0.0, 0.6 - local40_8_mc692deca32400574
               );
         if (local42_9_mc692deca32400574 > 0 && local53_68_mc692deca32400574 && !local43_13_mc692deca32400574 && local51_64_mc692deca32400574 <= 0.0) {
            while (
               local47_62_mc692deca32400574 != 0.0
                  && canFall(
                     arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, local47_62_mc692deca32400574, 0.0, 0.6
                  )
            ) {
               if (Math.abs(local47_62_mc692deca32400574) <= 0.05) {
                  local47_62_mc692deca32400574 = 0.0;
                  break;
               }

               local47_62_mc692deca32400574 -= Math.signum(local47_62_mc692deca32400574) * 0.05;
            }

            while (
               local49_63_mc692deca32400574 != 0.0
                  && canFall(
                     arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 0.0, local49_63_mc692deca32400574, 0.6
                  )
            ) {
               if (Math.abs(local49_63_mc692deca32400574) <= 0.05) {
                  local49_63_mc692deca32400574 = 0.0;
                  break;
               }

               local49_63_mc692deca32400574 -= Math.signum(local49_63_mc692deca32400574) * 0.05;
            }

            while (
               local47_62_mc692deca32400574 != 0.0
                  && local49_63_mc692deca32400574 != 0.0
                  && canFall(
                     arg0_mc692deca32400574,
                     arg1_mc692deca32400574,
                     arg2_mc692deca32400574,
                     arg3_mc692deca32400574,
                     local47_62_mc692deca32400574,
                     local49_63_mc692deca32400574,
                     0.6
                  )
            ) {
               local47_62_mc692deca32400574 = Math.abs(local47_62_mc692deca32400574) <= 0.05
                  ? 0.0
                  : local47_62_mc692deca32400574 - Math.signum(local47_62_mc692deca32400574) * 0.05;
               local49_63_mc692deca32400574 = Math.abs(local49_63_mc692deca32400574) <= 0.05
                  ? 0.0
                  : local49_63_mc692deca32400574 - Math.signum(local49_63_mc692deca32400574) * 0.05;
            }
         }

         double local54_79_mc692deca32400574 = sweep(
            arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 1, local51_64_mc692deca32400574
         );
         arg2_mc692deca32400574 += local54_79_mc692deca32400574;
         boolean local56_82_mc692deca32400574 = Math.abs(local54_79_mc692deca32400574 - local51_64_mc692deca32400574) > 1.0E-9;
         double local57_84_mc692deca32400574;
         double local59_83_mc692deca32400574;
         if (Math.abs(local47_62_mc692deca32400574) < Math.abs(local49_63_mc692deca32400574)) {
            local59_83_mc692deca32400574 = sweep(
               arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 2, local49_63_mc692deca32400574
            );
            arg3_mc692deca32400574 += local59_83_mc692deca32400574;
            local57_84_mc692deca32400574 = sweep(
               arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 0, local47_62_mc692deca32400574
            );
            arg1_mc692deca32400574 += local57_84_mc692deca32400574;
         } else {
            local57_84_mc692deca32400574 = sweep(
               arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 0, local47_62_mc692deca32400574
            );
            arg1_mc692deca32400574 += local57_84_mc692deca32400574;
            local59_83_mc692deca32400574 = sweep(
               arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574, 2, local49_63_mc692deca32400574
            );
            arg3_mc692deca32400574 += local59_83_mc692deca32400574;
         }

         if (Math.abs(local57_84_mc692deca32400574 - local47_62_mc692deca32400574) > 1.0E-9) {
            arg4_mc692deca32400574 = 0.0;
         }

         if (Math.abs(local59_83_mc692deca32400574 - local49_63_mc692deca32400574) > 1.0E-9) {
            arg5_mc692deca32400574 = 0.0;
         }

         local37_6_mc692deca32400574 = local56_82_mc692deca32400574 && local51_64_mc692deca32400574 < 0.0;
         if (local37_6_mc692deca32400574) {
            local40_8_mc692deca32400574 = 0.0;
         } else if (local54_79_mc692deca32400574 < 0.0) {
            local40_8_mc692deca32400574 -= local54_79_mc692deca32400574;
         }

         local35_5_mc692deca32400574 = ((local56_82_mc692deca32400574 ? 0.0 : local35_5_mc692deca32400574) - 0.08) * 0.98;
         double local61_99_mc692deca32400574 = local44_14_mc692deca32400574 ? local45_17_mc692deca32400574 * 0.91 : 0.91;
         arg4_mc692deca32400574 *= local61_99_mc692deca32400574;
         arg5_mc692deca32400574 *= local61_99_mc692deca32400574;
         if (local44_14_mc692deca32400574 && local37_6_mc692deca32400574) {
            arg4_mc692deca32400574 += arg17_mc692deca32400574;
            arg5_mc692deca32400574 += arg18_mc692deca32400574;
         }

         if (local44_14_mc692deca32400574 && !local37_6_mc692deca32400574) {
            local38_7_mc692deca32400574 = arg2_mc692deca32400574 - local54_79_mc692deca32400574;
         }

         int local63_102_mc692deca32400574 = floor(arg1_mc692deca32400574);
         int local64_103_mc692deca32400574 = floor(arg2_mc692deca32400574 + 0.01);
         int local65_104_mc692deca32400574 = floor(arg3_mc692deca32400574);
         if (feetWet(arg0_mc692deca32400574, arg1_mc692deca32400574, arg2_mc692deca32400574, arg3_mc692deca32400574)) {
            if (arg14_mc692deca32400574 != null
               && arg14_mc692deca32400574.plannedDrop(local63_102_mc692deca32400574, local64_103_mc692deca32400574, local65_104_mc692deca32400574) >= 0.0) {
               return -1;
            }

            if (!arg0_mc692deca32400574.solid(local63_102_mc692deca32400574, local64_103_mc692deca32400574 - 1, local65_104_mc692deca32400574)
               || arg0_mc692deca32400574.fluid(local63_102_mc692deca32400574, local64_103_mc692deca32400574 - 1, local65_104_mc692deca32400574)) {
               return 2;
            }
         }

         double local66_110_mc692deca32400574 = !local44_14_mc692deca32400574 && local37_6_mc692deca32400574 && arg14_mc692deca32400574 != null
            ? arg14_mc692deca32400574.plannedDrop(local63_102_mc692deca32400574, local64_103_mc692deca32400574, local65_104_mc692deca32400574)
            : -1.0;
         if (!local44_14_mc692deca32400574
            && local37_6_mc692deca32400574
            && local66_110_mc692deca32400574 >= 0.0
            && (
               local38_7_mc692deca32400574 - arg2_mc692deca32400574 <= local66_110_mc692deca32400574 + 0.6
                     && local38_7_mc692deca32400574 - arg2_mc692deca32400574 > 0.6
                  || arg2_mc692deca32400574 - local38_7_mc692deca32400574 > 0.5
            )) {
            local32_2_mc692deca32400574 = true;
            local33_3_mc692deca32400574 |= arg2_mc692deca32400574 - local38_7_mc692deca32400574 > 0.5;
         }

         if (!local44_14_mc692deca32400574
            && local37_6_mc692deca32400574
            && (!(local66_110_mc692deca32400574 >= 0.0) || !(local38_7_mc692deca32400574 - arg2_mc692deca32400574 <= local66_110_mc692deca32400574 + 0.6))) {
            if (local38_7_mc692deca32400574 - arg2_mc692deca32400574 >= 1.9) {
               return 1;
            }

            if (arg13_mc692deca32400574 != null
               && arg13_mc692deca32400574.test(local63_102_mc692deca32400574, local64_103_mc692deca32400574, local65_104_mc692deca32400574)) {
               return 3;
            }
         }

         if (!local37_6_mc692deca32400574 && local38_7_mc692deca32400574 - arg2_mc692deca32400574 > 6.0) {
            for (int local68_119_mc692deca32400574 = 0; local68_119_mc692deca32400574 <= 24; local68_119_mc692deca32400574++) {
               if (arg0_mc692deca32400574.solid(
                     local63_102_mc692deca32400574, local64_103_mc692deca32400574 - local68_119_mc692deca32400574 - 1, local65_104_mc692deca32400574
                  )
                  || arg0_mc692deca32400574.fluid(
                     local63_102_mc692deca32400574, local64_103_mc692deca32400574 - local68_119_mc692deca32400574, local65_104_mc692deca32400574
                  )) {
                  double local69_123_mc692deca32400574 = arg14_mc692deca32400574 == null
                     ? -1.0
                     : arg14_mc692deca32400574.plannedDrop(
                        local63_102_mc692deca32400574, local64_103_mc692deca32400574 - local68_119_mc692deca32400574, local65_104_mc692deca32400574
                     );
                  return !(local69_123_mc692deca32400574 >= 0.0)
                        || !arg0_mc692deca32400574.fluid(
                              local63_102_mc692deca32400574, local64_103_mc692deca32400574 - local68_119_mc692deca32400574, local65_104_mc692deca32400574
                           )
                           && !(
                              local38_7_mc692deca32400574 - (local64_103_mc692deca32400574 - local68_119_mc692deca32400574)
                                 <= local69_123_mc692deca32400574 + 0.6
                           )
                     ? 4
                     : -1;
               }
            }

            return 4;
         }

         if (local37_6_mc692deca32400574
            && !local43_13_mc692deca32400574
            && arg4_mc692deca32400574 * arg4_mc692deca32400574 + arg5_mc692deca32400574 * arg5_mc692deca32400574
               < 1.0E-5 + arg17_mc692deca32400574 * arg17_mc692deca32400574 + arg18_mc692deca32400574 * arg18_mc692deca32400574
            && local42_9_mc692deca32400574 > 12) {
            return local33_3_mc692deca32400574 ? -2 : (local32_2_mc692deca32400574 ? -1 : 0);
         }

         if (local37_6_mc692deca32400574
            && !local43_13_mc692deca32400574
            && arg17_mc692deca32400574 == 0.0
            && arg18_mc692deca32400574 == 0.0
            && arg4_mc692deca32400574 * arg4_mc692deca32400574 + arg5_mc692deca32400574 * arg5_mc692deca32400574 < 1.0E-5) {
            return local33_3_mc692deca32400574 ? -2 : (local32_2_mc692deca32400574 ? -1 : 0);
         }
      }

      return local33_3_mc692deca32400574 ? -2 : (local32_2_mc692deca32400574 ? -1 : 0);
   }

   public static int knockFlight(
      Voxels arg0_mf430f215c7754fa1,
      double arg1_mf430f215c7754fa1,
      double arg2_mf430f215c7754fa1,
      double arg3_mf430f215c7754fa1,
      double arg4_mf430f215c7754fa1,
      double arg5_mf430f215c7754fa1,
      double arg6_mf430f215c7754fa1,
      float arg7_mf430f215c7754fa1,
      int arg8_mf430f215c7754fa1,
      boolean arg9_mf430f215c7754fa1,
      double arg10_mf430f215c7754fa1,
      MoveGeom.CellTest arg11_mf430f215c7754fa1
   ) {
      double local19_1_mf430f215c7754fa1 = Math.toRadians(arg7_mf430f215c7754fa1);
      double local21_2_mf430f215c7754fa1 = -Math.sin(local19_1_mf430f215c7754fa1);
      double local23_3_mf430f215c7754fa1 = Math.cos(local19_1_mf430f215c7754fa1);
      double local25_8_mf430f215c7754fa1 = (((arg8_mf430f215c7754fa1 & 1) != 0 ? 1 : 0) - ((arg8_mf430f215c7754fa1 & 64) != 0 ? 1 : 0)) * 0.98;
      double local27_13_mf430f215c7754fa1 = (((arg8_mf430f215c7754fa1 & 2) != 0 ? 1 : 0) - ((arg8_mf430f215c7754fa1 & 4) != 0 ? 1 : 0)) * 0.98;
      double local29_14_mf430f215c7754fa1 = Math.sqrt(
         local25_8_mf430f215c7754fa1 * local25_8_mf430f215c7754fa1 + local27_13_mf430f215c7754fa1 * local27_13_mf430f215c7754fa1
      );
      if (local29_14_mf430f215c7754fa1 > 1.0) {
         local25_8_mf430f215c7754fa1 /= local29_14_mf430f215c7754fa1;
         local27_13_mf430f215c7754fa1 /= local29_14_mf430f215c7754fa1;
      }

      double local31_16_mf430f215c7754fa1 = local27_13_mf430f215c7754fa1 * local23_3_mf430f215c7754fa1
         + local25_8_mf430f215c7754fa1 * local21_2_mf430f215c7754fa1;
      double local33_17_mf430f215c7754fa1 = local25_8_mf430f215c7754fa1 * local23_3_mf430f215c7754fa1
         - local27_13_mf430f215c7754fa1 * local21_2_mf430f215c7754fa1;
      double local35_20_mf430f215c7754fa1 = arg9_mf430f215c7754fa1 && local25_8_mf430f215c7754fa1 > 0.0 ? 0.026 : 0.02;
      double local37_21_mf430f215c7754fa1 = arg4_mf430f215c7754fa1;
      double local39_22_mf430f215c7754fa1 = arg5_mf430f215c7754fa1;
      double local41_23_mf430f215c7754fa1 = arg6_mf430f215c7754fa1;
      boolean local43_24_mf430f215c7754fa1 = false;

      for (int local44_25_mf430f215c7754fa1 = 0; local44_25_mf430f215c7754fa1 < 40; local44_25_mf430f215c7754fa1++) {
         boolean local45_26_mf430f215c7754fa1 = local43_24_mf430f215c7754fa1;
         double local46_29_mf430f215c7754fa1 = local45_26_mf430f215c7754fa1
            ? slip(arg0_mf430f215c7754fa1, arg1_mf430f215c7754fa1, arg2_mf430f215c7754fa1, arg3_mf430f215c7754fa1)
            : 1.0;
         if (!local45_26_mf430f215c7754fa1) {
            local37_21_mf430f215c7754fa1 += local31_16_mf430f215c7754fa1 * local35_20_mf430f215c7754fa1;
            local41_23_mf430f215c7754fa1 += local33_17_mf430f215c7754fa1 * local35_20_mf430f215c7754fa1;
         }

         double local48_31_mf430f215c7754fa1 = local37_21_mf430f215c7754fa1;
         double local50_32_mf430f215c7754fa1 = local41_23_mf430f215c7754fa1;
         double local52_33_mf430f215c7754fa1 = local39_22_mf430f215c7754fa1;
         if (local45_26_mf430f215c7754fa1 && local52_33_mf430f215c7754fa1 <= 0.0) {
            while (
               local48_31_mf430f215c7754fa1 != 0.0
                  && canFall(
                     arg0_mf430f215c7754fa1, arg1_mf430f215c7754fa1, arg2_mf430f215c7754fa1, arg3_mf430f215c7754fa1, local48_31_mf430f215c7754fa1, 0.0, 0.6
                  )
            ) {
               local48_31_mf430f215c7754fa1 = Math.abs(local48_31_mf430f215c7754fa1) <= 0.05
                  ? 0.0
                  : local48_31_mf430f215c7754fa1 - Math.signum(local48_31_mf430f215c7754fa1) * 0.05;
            }

            while (
               local50_32_mf430f215c7754fa1 != 0.0
                  && canFall(
                     arg0_mf430f215c7754fa1, arg1_mf430f215c7754fa1, arg2_mf430f215c7754fa1, arg3_mf430f215c7754fa1, 0.0, local50_32_mf430f215c7754fa1, 0.6
                  )
            ) {
               local50_32_mf430f215c7754fa1 = Math.abs(local50_32_mf430f215c7754fa1) <= 0.05
                  ? 0.0
                  : local50_32_mf430f215c7754fa1 - Math.signum(local50_32_mf430f215c7754fa1) * 0.05;
            }

            while (
               local48_31_mf430f215c7754fa1 != 0.0
                  && local50_32_mf430f215c7754fa1 != 0.0
                  && canFall(
                     arg0_mf430f215c7754fa1,
                     arg1_mf430f215c7754fa1,
                     arg2_mf430f215c7754fa1,
                     arg3_mf430f215c7754fa1,
                     local48_31_mf430f215c7754fa1,
                     local50_32_mf430f215c7754fa1,
                     0.6
                  )
            ) {
               local48_31_mf430f215c7754fa1 = Math.abs(local48_31_mf430f215c7754fa1) <= 0.05
                  ? 0.0
                  : local48_31_mf430f215c7754fa1 - Math.signum(local48_31_mf430f215c7754fa1) * 0.05;
               local50_32_mf430f215c7754fa1 = Math.abs(local50_32_mf430f215c7754fa1) <= 0.05
                  ? 0.0
                  : local50_32_mf430f215c7754fa1 - Math.signum(local50_32_mf430f215c7754fa1) * 0.05;
            }
         }

         double local54_46_mf430f215c7754fa1 = sweep(
            arg0_mf430f215c7754fa1, arg1_mf430f215c7754fa1, arg2_mf430f215c7754fa1, arg3_mf430f215c7754fa1, 1, local52_33_mf430f215c7754fa1
         );
         arg2_mf430f215c7754fa1 += local54_46_mf430f215c7754fa1;
         boolean local56_49_mf430f215c7754fa1 = Math.abs(local54_46_mf430f215c7754fa1 - local52_33_mf430f215c7754fa1) > 1.0E-9;
         double local57_50_mf430f215c7754fa1 = arg1_mf430f215c7754fa1;
         double local59_51_mf430f215c7754fa1 = arg3_mf430f215c7754fa1;
         double[] local61_52_mf430f215c7754fa1 = moveFlat(
            arg0_mf430f215c7754fa1,
            arg1_mf430f215c7754fa1,
            arg2_mf430f215c7754fa1,
            arg3_mf430f215c7754fa1,
            local48_31_mf430f215c7754fa1,
            local50_32_mf430f215c7754fa1
         );
         double local62_53_mf430f215c7754fa1 = local61_52_mf430f215c7754fa1[0];
         double local64_54_mf430f215c7754fa1 = local61_52_mf430f215c7754fa1[1];
         if ((local45_26_mf430f215c7754fa1 || local56_49_mf430f215c7754fa1 && local52_33_mf430f215c7754fa1 < 0.0)
            && (
               Math.abs(local62_53_mf430f215c7754fa1 - local48_31_mf430f215c7754fa1) > 1.0E-9
                  || Math.abs(local64_54_mf430f215c7754fa1 - local50_32_mf430f215c7754fa1) > 1.0E-9
            )) {
            double local66_57_mf430f215c7754fa1 = sweep(
               arg0_mf430f215c7754fa1, local57_50_mf430f215c7754fa1, arg2_mf430f215c7754fa1, local59_51_mf430f215c7754fa1, 1, 0.6
            );
            double[] local68_58_mf430f215c7754fa1 = moveFlat(
               arg0_mf430f215c7754fa1,
               local57_50_mf430f215c7754fa1,
               arg2_mf430f215c7754fa1 + local66_57_mf430f215c7754fa1,
               local59_51_mf430f215c7754fa1,
               local48_31_mf430f215c7754fa1,
               local50_32_mf430f215c7754fa1
            );
            if (local68_58_mf430f215c7754fa1[0] * local68_58_mf430f215c7754fa1[0] + local68_58_mf430f215c7754fa1[1] * local68_58_mf430f215c7754fa1[1]
               > local62_53_mf430f215c7754fa1 * local62_53_mf430f215c7754fa1 + local64_54_mf430f215c7754fa1 * local64_54_mf430f215c7754fa1 + 1.0E-9) {
               double local69_59_mf430f215c7754fa1 = sweep(
                  arg0_mf430f215c7754fa1,
                  local57_50_mf430f215c7754fa1 + local68_58_mf430f215c7754fa1[0],
                  arg2_mf430f215c7754fa1 + local66_57_mf430f215c7754fa1,
                  local59_51_mf430f215c7754fa1 + local68_58_mf430f215c7754fa1[1],
                  1,
                  -local66_57_mf430f215c7754fa1
               );
               arg2_mf430f215c7754fa1 += local66_57_mf430f215c7754fa1 + local69_59_mf430f215c7754fa1;
               local62_53_mf430f215c7754fa1 = local68_58_mf430f215c7754fa1[0];
               local64_54_mf430f215c7754fa1 = local68_58_mf430f215c7754fa1[1];
            }
         }

         arg1_mf430f215c7754fa1 = local57_50_mf430f215c7754fa1 + local62_53_mf430f215c7754fa1;
         arg3_mf430f215c7754fa1 = local59_51_mf430f215c7754fa1 + local64_54_mf430f215c7754fa1;
         if (Math.abs(local62_53_mf430f215c7754fa1 - local48_31_mf430f215c7754fa1) > 1.0E-9) {
            local37_21_mf430f215c7754fa1 = 0.0;
         }

         if (Math.abs(local64_54_mf430f215c7754fa1 - local50_32_mf430f215c7754fa1) > 1.0E-9) {
            local41_23_mf430f215c7754fa1 = 0.0;
         }

         local43_24_mf430f215c7754fa1 = local56_49_mf430f215c7754fa1 && local52_33_mf430f215c7754fa1 < 0.0;
         local39_22_mf430f215c7754fa1 = ((local56_49_mf430f215c7754fa1 ? 0.0 : local39_22_mf430f215c7754fa1) - 0.08) * 0.98;
         double local66_69_mf430f215c7754fa1 = local45_26_mf430f215c7754fa1 ? local46_29_mf430f215c7754fa1 * 0.91 : 0.91;
         local37_21_mf430f215c7754fa1 *= local66_69_mf430f215c7754fa1;
         local41_23_mf430f215c7754fa1 *= local66_69_mf430f215c7754fa1;
         int local68_70_mf430f215c7754fa1 = floor(arg1_mf430f215c7754fa1);
         int local69_71_mf430f215c7754fa1 = floor(arg2_mf430f215c7754fa1 + 0.01);
         int local70_72_mf430f215c7754fa1 = floor(arg3_mf430f215c7754fa1);
         if (flightTrace != null && TRACE_SUB) {
            flightTrace.accept(
               String.format(
                  Locale.ROOT,
                  "    kf t%d %.3f %.3f %.3f v %.3f,%.3f,%.3f g %s",
                  local44_25_mf430f215c7754fa1,
                  arg1_mf430f215c7754fa1,
                  arg2_mf430f215c7754fa1,
                  arg3_mf430f215c7754fa1,
                  local37_21_mf430f215c7754fa1,
                  local39_22_mf430f215c7754fa1,
                  local41_23_mf430f215c7754fa1,
                  local43_24_mf430f215c7754fa1
               )
            );
         }

         if (bodyWet(arg0_mf430f215c7754fa1, arg1_mf430f215c7754fa1, arg2_mf430f215c7754fa1, arg3_mf430f215c7754fa1)) {
            return 2;
         }

         if (local43_24_mf430f215c7754fa1) {
            if (arg10_mf430f215c7754fa1 - arg2_mf430f215c7754fa1 > 2.9) {
               return 1;
            }

            if (arg11_mf430f215c7754fa1 != null
               && arg11_mf430f215c7754fa1.test(local68_70_mf430f215c7754fa1, local69_71_mf430f215c7754fa1, local70_72_mf430f215c7754fa1)) {
               return 3;
            }

            if (local37_21_mf430f215c7754fa1 * local37_21_mf430f215c7754fa1 + local41_23_mf430f215c7754fa1 * local41_23_mf430f215c7754fa1 < 1.0E-5) {
               return 0;
            }
         } else if (arg10_mf430f215c7754fa1 - arg2_mf430f215c7754fa1 > 6.0) {
            for (int local71_78_mf430f215c7754fa1 = 0; local71_78_mf430f215c7754fa1 <= 24; local71_78_mf430f215c7754fa1++) {
               if (arg0_mf430f215c7754fa1.fluid(
                  local68_70_mf430f215c7754fa1, local69_71_mf430f215c7754fa1 - local71_78_mf430f215c7754fa1, local70_72_mf430f215c7754fa1
               )) {
                  return 2;
               }

               if (arg0_mf430f215c7754fa1.solid(
                  local68_70_mf430f215c7754fa1, local69_71_mf430f215c7754fa1 - local71_78_mf430f215c7754fa1 - 1, local70_72_mf430f215c7754fa1
               )) {
                  return 4;
               }
            }

            return 4;
         }
      }

      return 0;
   }

   public static boolean flightUp(MoveGeom.Flight arg0_m0f86816a4bd3b3f8, int arg1_m0f86816a4bd3b3f8, int arg2_m0f86816a4bd3b3f8, int arg3_m0f86816a4bd3b3f8) {
      return arg0_m0f86816a4bd3b3f8.landed
         && arg0_m0f86816a4bd3b3f8.y >= arg2_m0f86816a4bd3b3f8 - 0.01
         && arg0_m0f86816a4bd3b3f8.y <= arg2_m0f86816a4bd3b3f8 + 0.6
         && overColumn(arg0_m0f86816a4bd3b3f8.x, arg0_m0f86816a4bd3b3f8.z, arg1_m0f86816a4bd3b3f8, arg3_m0f86816a4bd3b3f8, 0.0);
   }

   public static int[] stepCellAlong(
      Voxels arg0_m72e205729978a038,
      double arg1_m72e205729978a038,
      double arg2_m72e205729978a038,
      double arg3_m72e205729978a038,
      double arg4_m72e205729978a038,
      double arg5_m72e205729978a038,
      double arg6_m72e205729978a038,
      double arg7_m72e205729978a038
   ) {
      if (!(arg6_m72e205729978a038 < 0.0) && !(Math.abs(arg2_m72e205729978a038 - Math.rint(arg2_m72e205729978a038)) > 0.001)) {
         int local15_3_m72e205729978a038 = (int)Math.rint(arg2_m72e205729978a038) + 1;
         double local16_6_m72e205729978a038 = arg6_m72e205729978a038 + (arg7_m72e205729978a038 <= 0.1 ? 0.0 : arg7_m72e205729978a038);

         for (double local21_8_m72e205729978a038 : new double[]{
            local16_6_m72e205729978a038 + 0.05, local16_6_m72e205729978a038 + 0.3, local16_6_m72e205729978a038 + 0.55
         }) {
            int local23_9_m72e205729978a038 = floor(arg1_m72e205729978a038 + arg4_m72e205729978a038 * local21_8_m72e205729978a038);
            int local24_10_m72e205729978a038 = floor(arg3_m72e205729978a038 + arg5_m72e205729978a038 * local21_8_m72e205729978a038);
            if (arg0_m72e205729978a038.solid(local23_9_m72e205729978a038, local15_3_m72e205729978a038 - 1, local24_10_m72e205729978a038)
               && bodyFits(arg0_m72e205729978a038, local23_9_m72e205729978a038 + 0.5, local15_3_m72e205729978a038, local24_10_m72e205729978a038 + 0.5)) {
               return new int[]{local23_9_m72e205729978a038, local15_3_m72e205729978a038, local24_10_m72e205729978a038};
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static double swimTarget(boolean arg0_m83b01b45c43a6d7b) {
      return arg0_m83b01b45c43a6d7b ? 0.3 : 1.75;
   }

   private static boolean overColumn(
      double arg0_m509f3b9ea3faa4e4, double arg1_m509f3b9ea3faa4e4, int arg2_m509f3b9ea3faa4e4, int arg3_m509f3b9ea3faa4e4, double arg4_m509f3b9ea3faa4e4
   ) {
      return arg0_m509f3b9ea3faa4e4 + 0.3 - arg4_m509f3b9ea3faa4e4 > arg2_m509f3b9ea3faa4e4
         && arg0_m509f3b9ea3faa4e4 - 0.3 + arg4_m509f3b9ea3faa4e4 < arg2_m509f3b9ea3faa4e4 + 1
         && arg1_m509f3b9ea3faa4e4 + 0.3 - arg4_m509f3b9ea3faa4e4 > arg3_m509f3b9ea3faa4e4
         && arg1_m509f3b9ea3faa4e4 - 0.3 + arg4_m509f3b9ea3faa4e4 < arg3_m509f3b9ea3faa4e4 + 1;
   }

   public static double diveSurface(Voxels arg0_m41aaf565c0e18aa1, double arg1_m41aaf565c0e18aa1, double arg2_m41aaf565c0e18aa1, double arg3_m41aaf565c0e18aa1) {
      int local7_1_m41aaf565c0e18aa1 = floor(arg1_m41aaf565c0e18aa1);
      int local8_2_m41aaf565c0e18aa1 = floor(arg3_m41aaf565c0e18aa1);
      int local9_3_m41aaf565c0e18aa1 = floor(arg2_m41aaf565c0e18aa1 + 0.01);
      if (arg0_m41aaf565c0e18aa1.fluid(local7_1_m41aaf565c0e18aa1, local9_3_m41aaf565c0e18aa1, local8_2_m41aaf565c0e18aa1)
         && !arg0_m41aaf565c0e18aa1.solid(local7_1_m41aaf565c0e18aa1, local9_3_m41aaf565c0e18aa1, local8_2_m41aaf565c0e18aa1)) {
         int local10_6_m41aaf565c0e18aa1 = local9_3_m41aaf565c0e18aa1;

         while (
            local10_6_m41aaf565c0e18aa1 - local9_3_m41aaf565c0e18aa1 < 8
               && arg0_m41aaf565c0e18aa1.fluid(local7_1_m41aaf565c0e18aa1, local10_6_m41aaf565c0e18aa1 + 1, local8_2_m41aaf565c0e18aa1)
               && !arg0_m41aaf565c0e18aa1.solid(local7_1_m41aaf565c0e18aa1, local10_6_m41aaf565c0e18aa1 + 1, local8_2_m41aaf565c0e18aa1)
         ) {
            local10_6_m41aaf565c0e18aa1++;
         }

         if (!arg0_m41aaf565c0e18aa1.fluid(local7_1_m41aaf565c0e18aa1, local10_6_m41aaf565c0e18aa1 + 1, local8_2_m41aaf565c0e18aa1)
            && !arg0_m41aaf565c0e18aa1.solid(local7_1_m41aaf565c0e18aa1, local10_6_m41aaf565c0e18aa1 + 1, local8_2_m41aaf565c0e18aa1)) {
            double local11_10_m41aaf565c0e18aa1 = local10_6_m41aaf565c0e18aa1 + 0.8888888888888888;
            return local11_10_m41aaf565c0e18aa1 - arg2_m41aaf565c0e18aa1 <= 6.0 ? local11_10_m41aaf565c0e18aa1 : Double.NaN;
         } else {
            return Double.NaN;
         }
      } else {
         return Double.NaN;
      }
   }

   private static double[] moveFlat(
      Voxels arg0_m8ba5610e0596470a,
      double arg1_m8ba5610e0596470a,
      double arg2_m8ba5610e0596470a,
      double arg3_m8ba5610e0596470a,
      double arg4_m8ba5610e0596470a,
      double arg5_m8ba5610e0596470a
   ) {
      double local11_2_m8ba5610e0596470a;
      double local13_1_m8ba5610e0596470a;
      if (Math.abs(arg4_m8ba5610e0596470a) < Math.abs(arg5_m8ba5610e0596470a)) {
         local13_1_m8ba5610e0596470a = sweep(
            arg0_m8ba5610e0596470a, arg1_m8ba5610e0596470a, arg2_m8ba5610e0596470a, arg3_m8ba5610e0596470a, 2, arg5_m8ba5610e0596470a
         );
         local11_2_m8ba5610e0596470a = sweep(
            arg0_m8ba5610e0596470a,
            arg1_m8ba5610e0596470a,
            arg2_m8ba5610e0596470a,
            arg3_m8ba5610e0596470a + local13_1_m8ba5610e0596470a,
            0,
            arg4_m8ba5610e0596470a
         );
      } else {
         local11_2_m8ba5610e0596470a = sweep(
            arg0_m8ba5610e0596470a, arg1_m8ba5610e0596470a, arg2_m8ba5610e0596470a, arg3_m8ba5610e0596470a, 0, arg4_m8ba5610e0596470a
         );
         local13_1_m8ba5610e0596470a = sweep(
            arg0_m8ba5610e0596470a,
            arg1_m8ba5610e0596470a + local11_2_m8ba5610e0596470a,
            arg2_m8ba5610e0596470a,
            arg3_m8ba5610e0596470a,
            2,
            arg5_m8ba5610e0596470a
         );
      }

      return new double[]{local11_2_m8ba5610e0596470a, local13_1_m8ba5610e0596470a};
   }

   public static MoveGeom.LandingPlan directPlan(Voxels arg0_m1618dec11e87a6e0, MoveGeom.CellTest arg1_m1618dec11e87a6e0, double arg2_m1618dec11e87a6e0) {
      return (arg3_m5adfbe7626fa38ae, arg4_m5adfbe7626fa38ae, arg5_m5adfbe7626fa38ae) -> !arg0_m1618dec11e87a6e0.fluid(
               arg3_m5adfbe7626fa38ae, arg4_m5adfbe7626fa38ae, arg5_m5adfbe7626fa38ae
            )
            && !arg0_m1618dec11e87a6e0.fluid(arg3_m5adfbe7626fa38ae, arg4_m5adfbe7626fa38ae - 1, arg5_m5adfbe7626fa38ae)
            && (arg1_m1618dec11e87a6e0 == null || !arg1_m1618dec11e87a6e0.test(arg3_m5adfbe7626fa38ae, arg4_m5adfbe7626fa38ae, arg5_m5adfbe7626fa38ae))
         ? arg2_m1618dec11e87a6e0
         : -1.0;
   }

   public static boolean hopPays(double arg0_mbbbcd6efb7c9eb29, double arg1_mbbbcd6efb7c9eb29) {
      return flatSpeed(arg0_mbbbcd6efb7c9eb29, arg1_mbbbcd6efb7c9eb29, true) > flatSpeed(arg0_mbbbcd6efb7c9eb29, arg1_mbbbcd6efb7c9eb29, false) * 1.02;
   }

   public static double slip(Voxels arg0_m816887bf60f876ac, double arg1_m816887bf60f876ac, double arg2_m816887bf60f876ac, double arg3_m816887bf60f876ac) {
      return arg0_m816887bf60f876ac.friction(floor(arg1_m816887bf60f876ac), floor(arg2_m816887bf60f876ac - 0.500001), floor(arg3_m816887bf60f876ac));
   }

   public static int stepJumpKeys(
      Voxels arg0_maab9bed17f25c2ed,
      double arg1_maab9bed17f25c2ed,
      double arg2_maab9bed17f25c2ed,
      double arg3_maab9bed17f25c2ed,
      double arg4_maab9bed17f25c2ed,
      double arg5_maab9bed17f25c2ed,
      float arg6_maab9bed17f25c2ed,
      float arg7_maab9bed17f25c2ed,
      double arg8_maab9bed17f25c2ed,
      int arg9_maab9bed17f25c2ed,
      boolean arg10_maab9bed17f25c2ed,
      int arg11_maab9bed17f25c2ed,
      int arg12_maab9bed17f25c2ed,
      int arg13_maab9bed17f25c2ed,
      boolean arg14_maab9bed17f25c2ed
   ) {
      if ((arg9_maab9bed17f25c2ed & 1) == 0) {
         return -1;
      }

      boolean local21_4_maab9bed17f25c2ed = (arg9_maab9bed17f25c2ed & 8) != 0;
      int local22_9_maab9bed17f25c2ed = ((arg9_maab9bed17f25c2ed & 2) != 0 ? 1 : 0) - ((arg9_maab9bed17f25c2ed & 4) != 0 ? 1 : 0);
      int local23_10_maab9bed17f25c2ed = stepJump(
         arg0_maab9bed17f25c2ed,
         arg1_maab9bed17f25c2ed,
         arg2_maab9bed17f25c2ed,
         arg3_maab9bed17f25c2ed,
         arg4_maab9bed17f25c2ed,
         arg5_maab9bed17f25c2ed,
         arg6_maab9bed17f25c2ed,
         arg7_maab9bed17f25c2ed,
         arg8_maab9bed17f25c2ed,
         local21_4_maab9bed17f25c2ed,
         arg10_maab9bed17f25c2ed,
         local22_9_maab9bed17f25c2ed,
         arg11_maab9bed17f25c2ed,
         arg12_maab9bed17f25c2ed,
         arg13_maab9bed17f25c2ed
      );
      if (local23_10_maab9bed17f25c2ed == 5) {
         return -1;
      }

      if (local23_10_maab9bed17f25c2ed == 0) {
         return arg9_maab9bed17f25c2ed | 16;
      }

      if (local23_10_maab9bed17f25c2ed != 1
         && local21_4_maab9bed17f25c2ed
         && stepJump(
               arg0_maab9bed17f25c2ed,
               arg1_maab9bed17f25c2ed,
               arg2_maab9bed17f25c2ed,
               arg3_maab9bed17f25c2ed,
               arg4_maab9bed17f25c2ed,
               arg5_maab9bed17f25c2ed,
               arg6_maab9bed17f25c2ed,
               arg7_maab9bed17f25c2ed,
               arg8_maab9bed17f25c2ed,
               false,
               arg10_maab9bed17f25c2ed,
               local22_9_maab9bed17f25c2ed,
               arg11_maab9bed17f25c2ed,
               arg12_maab9bed17f25c2ed,
               arg13_maab9bed17f25c2ed
            )
            == 0) {
         return arg9_maab9bed17f25c2ed & -9 | 16;
      }

      if (arg14_maab9bed17f25c2ed && EARLY_LATE && (local23_10_maab9bed17f25c2ed == 2 || local23_10_maab9bed17f25c2ed == 3)) {
         double local24_15_maab9bed17f25c2ed = Math.sqrt(arg4_maab9bed17f25c2ed * arg4_maab9bed17f25c2ed + arg5_maab9bed17f25c2ed * arg5_maab9bed17f25c2ed);
         double local26_16_maab9bed17f25c2ed = -Math.sin(Math.toRadians(arg6_maab9bed17f25c2ed));
         double local28_17_maab9bed17f25c2ed = Math.cos(Math.toRadians(arg6_maab9bed17f25c2ed));
         if (local24_15_maab9bed17f25c2ed > 0.05
            && stepFaceAlong(
                  arg0_maab9bed17f25c2ed,
                  arg1_maab9bed17f25c2ed,
                  arg2_maab9bed17f25c2ed,
                  arg3_maab9bed17f25c2ed,
                  local26_16_maab9bed17f25c2ed,
                  local28_17_maab9bed17f25c2ed,
                  Math.max(local24_15_maab9bed17f25c2ed + 0.15, 1.0),
                  0.1
               )
               >= 0.0) {
            return arg9_maab9bed17f25c2ed | 16;
         }
      }

      return !arg14_maab9bed17f25c2ed && (local23_10_maab9bed17f25c2ed == 2 || local23_10_maab9bed17f25c2ed == 3) ? arg9_maab9bed17f25c2ed | 16 : -1;
   }

   public static boolean hopFaster(double arg0_m6cb3f796fe4b33b0, double arg1_m6cb3f796fe4b33b0, double arg2_m6cb3f796fe4b33b0, double arg3_m6cb3f796fe4b33b0) {
      return reachTicks(arg0_m6cb3f796fe4b33b0, arg1_m6cb3f796fe4b33b0, arg2_m6cb3f796fe4b33b0, arg3_m6cb3f796fe4b33b0, true)
         < reachTicks(arg0_m6cb3f796fe4b33b0, arg1_m6cb3f796fe4b33b0, arg2_m6cb3f796fe4b33b0, arg3_m6cb3f796fe4b33b0, false);
   }

   public static boolean jumpGrabReach(
      Voxels arg0_me770931b05b5ada9,
      double arg1_me770931b05b5ada9,
      double arg2_me770931b05b5ada9,
      double arg3_me770931b05b5ada9,
      double arg4_me770931b05b5ada9,
      double arg5_me770931b05b5ada9,
      double arg6_me770931b05b5ada9,
      double arg7_me770931b05b5ada9,
      double arg8_me770931b05b5ada9
   ) {
      double local17_1_me770931b05b5ada9 = 1.425 - arg8_me770931b05b5ada9;
      if (!(Math.abs(arg4_me770931b05b5ada9 - arg1_me770931b05b5ada9) >= local17_1_me770931b05b5ada9)
         && !(Math.abs(arg6_me770931b05b5ada9 - arg3_me770931b05b5ada9) >= local17_1_me770931b05b5ada9)) {
         double local19_4_me770931b05b5ada9 = arg5_me770931b05b5ada9 - arg2_me770931b05b5ada9;
         if (local19_4_me770931b05b5ada9 < arg7_me770931b05b5ada9) {
            return false;
         }

         double local21_6_me770931b05b5ada9 = local19_4_me770931b05b5ada9 - 2.3 + arg8_me770931b05b5ada9;
         if (local21_6_me770931b05b5ada9 > 1.25) {
            return false;
         }

         double local23_8_me770931b05b5ada9 = Math.max(0.0, local21_6_me770931b05b5ada9);
         return arg0_me770931b05b5ada9.boxFree(
            arg1_me770931b05b5ada9 - 0.3,
            arg2_me770931b05b5ada9 + 1.8,
            arg3_me770931b05b5ada9 - 0.3,
            arg1_me770931b05b5ada9 + 0.3,
            arg2_me770931b05b5ada9 + 1.8 + local23_8_me770931b05b5ada9 + 0.05,
            arg3_me770931b05b5ada9 + 0.3
         );
      } else {
         return false;
      }
   }

   public static float swimPitch(double arg0_mffe05e1009cc6c54, double arg1_mffe05e1009cc6c54, double arg2_mffe05e1009cc6c54) {
      double local6_1_mffe05e1009cc6c54 = arg0_mffe05e1009cc6c54 - arg1_mffe05e1009cc6c54 * 8.0 - arg2_mffe05e1009cc6c54;
      return (float)Math.max(-25.0, Math.min(25.0, -local6_1_mffe05e1009cc6c54 * 20.0));
   }

   public static int hangSideKeys(
      Voxels arg0_m1c8cfdddf8478fe1,
      double arg1_m1c8cfdddf8478fe1,
      double arg2_m1c8cfdddf8478fe1,
      float arg3_m1c8cfdddf8478fe1,
      int arg4_m1c8cfdddf8478fe1,
      int arg5_m1c8cfdddf8478fe1,
      int arg6_m1c8cfdddf8478fe1,
      int arg7_m1c8cfdddf8478fe1,
      int arg8_m1c8cfdddf8478fe1
   ) {
      if (headRoom(arg0_m1c8cfdddf8478fe1, arg1_m1c8cfdddf8478fe1, arg5_m1c8cfdddf8478fe1, arg2_m1c8cfdddf8478fe1)) {
         return 0;
      }

      double local11_4_m1c8cfdddf8478fe1 = arg7_m1c8cfdddf8478fe1 != 0 ? arg1_m1c8cfdddf8478fe1 : arg4_m1c8cfdddf8478fe1 + 0.5;
      double local13_7_m1c8cfdddf8478fe1 = arg8_m1c8cfdddf8478fe1 != 0 ? arg2_m1c8cfdddf8478fe1 : arg6_m1c8cfdddf8478fe1 + 0.5;
      return !headRoom(arg0_m1c8cfdddf8478fe1, local11_4_m1c8cfdddf8478fe1, arg5_m1c8cfdddf8478fe1, local13_7_m1c8cfdddf8478fe1)
         ? 0
         : stopKeys(
            arg3_m1c8cfdddf8478fe1,
            arg1_m1c8cfdddf8478fe1,
            arg2_m1c8cfdddf8478fe1,
            0.0,
            0.0,
            local11_4_m1c8cfdddf8478fe1,
            local13_7_m1c8cfdddf8478fe1,
            0.0,
            0.02
         );
   }

   public static boolean airPitBelow(
      Voxels arg0_m9b7459e2f9dff7d1,
      double arg1_m9b7459e2f9dff7d1,
      double arg2_m9b7459e2f9dff7d1,
      double arg3_m9b7459e2f9dff7d1,
      double arg4_m9b7459e2f9dff7d1,
      double arg5_m9b7459e2f9dff7d1,
      double arg6_m9b7459e2f9dff7d1
   ) {
      int local13_1_m9b7459e2f9dff7d1 = floor(arg4_m9b7459e2f9dff7d1);
      int local14_2_m9b7459e2f9dff7d1 = floor(arg6_m9b7459e2f9dff7d1);
      int local15_3_m9b7459e2f9dff7d1 = floor(arg5_m9b7459e2f9dff7d1 + 0.01);
      int local16_4_m9b7459e2f9dff7d1 = floor(arg2_m9b7459e2f9dff7d1 + 0.01);
      if (!arg0_m9b7459e2f9dff7d1.fluid(local13_1_m9b7459e2f9dff7d1, local15_3_m9b7459e2f9dff7d1, local14_2_m9b7459e2f9dff7d1)
         && local16_4_m9b7459e2f9dff7d1 >= local15_3_m9b7459e2f9dff7d1
         && !(arg2_m9b7459e2f9dff7d1 - arg5_m9b7459e2f9dff7d1 > 6.0)) {
         for (int local17_7_m9b7459e2f9dff7d1 = local15_3_m9b7459e2f9dff7d1;
            local17_7_m9b7459e2f9dff7d1 <= local16_4_m9b7459e2f9dff7d1;
            local17_7_m9b7459e2f9dff7d1++
         ) {
            if (arg0_m9b7459e2f9dff7d1.solid(local13_1_m9b7459e2f9dff7d1, local17_7_m9b7459e2f9dff7d1, local14_2_m9b7459e2f9dff7d1)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static MoveGeom.Flight jumpFlight(
      Voxels arg0_m577aca72b1379c31,
      double arg1_m577aca72b1379c31,
      double arg2_m577aca72b1379c31,
      double arg3_m577aca72b1379c31,
      double arg4_m577aca72b1379c31,
      double arg5_m577aca72b1379c31,
      float arg6_m577aca72b1379c31,
      double arg7_m577aca72b1379c31,
      boolean arg8_m577aca72b1379c31,
      boolean arg9_m577aca72b1379c31,
      int arg10_m577aca72b1379c31,
      int arg11_m577aca72b1379c31,
      int arg12_m577aca72b1379c31,
      int arg13_m577aca72b1379c31,
      int arg14_m577aca72b1379c31
   ) {
      return jumpFlight(
         arg0_m577aca72b1379c31,
         arg1_m577aca72b1379c31,
         arg2_m577aca72b1379c31,
         arg3_m577aca72b1379c31,
         arg4_m577aca72b1379c31,
         arg5_m577aca72b1379c31,
         arg6_m577aca72b1379c31,
         arg6_m577aca72b1379c31,
         arg7_m577aca72b1379c31,
         arg8_m577aca72b1379c31,
         arg9_m577aca72b1379c31,
         arg10_m577aca72b1379c31,
         arg11_m577aca72b1379c31,
         arg12_m577aca72b1379c31,
         arg13_m577aca72b1379c31,
         arg14_m577aca72b1379c31
      );
   }

   private static MoveGeom.Flight flyOn(
      Voxels arg0_mf7ad4a6fe147aebe,
      double arg1_mf7ad4a6fe147aebe,
      double arg2_mf7ad4a6fe147aebe,
      double arg3_mf7ad4a6fe147aebe,
      double arg4_mf7ad4a6fe147aebe,
      double arg5_mf7ad4a6fe147aebe,
      double arg6_mf7ad4a6fe147aebe,
      double arg7_mf7ad4a6fe147aebe,
      double arg8_mf7ad4a6fe147aebe,
      boolean arg9_mf7ad4a6fe147aebe,
      boolean arg10_mf7ad4a6fe147aebe,
      int arg11_mf7ad4a6fe147aebe,
      int arg12_mf7ad4a6fe147aebe,
      int arg13_mf7ad4a6fe147aebe,
      int arg14_mf7ad4a6fe147aebe,
      MoveGeom.Flight arg15_mf7ad4a6fe147aebe,
      int arg16_mf7ad4a6fe147aebe,
      boolean arg17_mf7ad4a6fe147aebe
   ) {
      boolean local26_3_mf7ad4a6fe147aebe = arg11_mf7ad4a6fe147aebe == 2;

      for (int local27_4_mf7ad4a6fe147aebe = arg16_mf7ad4a6fe147aebe; local27_4_mf7ad4a6fe147aebe < 26; local27_4_mf7ad4a6fe147aebe++) {
         boolean local28_7_mf7ad4a6fe147aebe = arg11_mf7ad4a6fe147aebe == 0;
         if (arg11_mf7ad4a6fe147aebe == 2) {
            int local29_8_mf7ad4a6fe147aebe = landChoice(
               arg0_mf7ad4a6fe147aebe,
               arg1_mf7ad4a6fe147aebe,
               arg2_mf7ad4a6fe147aebe,
               arg3_mf7ad4a6fe147aebe,
               arg4_mf7ad4a6fe147aebe,
               arg5_mf7ad4a6fe147aebe,
               arg6_mf7ad4a6fe147aebe,
               arg7_mf7ad4a6fe147aebe,
               arg8_mf7ad4a6fe147aebe,
               arg9_mf7ad4a6fe147aebe,
               arg10_mf7ad4a6fe147aebe,
               arg12_mf7ad4a6fe147aebe,
               arg13_mf7ad4a6fe147aebe,
               arg14_mf7ad4a6fe147aebe
            );
            local28_7_mf7ad4a6fe147aebe = local29_8_mf7ad4a6fe147aebe != 0;
            if (local29_8_mf7ad4a6fe147aebe == 2) {
               arg11_mf7ad4a6fe147aebe = 0;
            }
         }

         if (!local28_7_mf7ad4a6fe147aebe) {
            arg9_mf7ad4a6fe147aebe = false;
         }

         boolean local29_15_mf7ad4a6fe147aebe = arg9_mf7ad4a6fe147aebe && !arg10_mf7ad4a6fe147aebe;
         int local30_16_mf7ad4a6fe147aebe = airStrafe(
            arg1_mf7ad4a6fe147aebe,
            arg3_mf7ad4a6fe147aebe,
            arg7_mf7ad4a6fe147aebe,
            arg8_mf7ad4a6fe147aebe,
            arg12_mf7ad4a6fe147aebe + 0.5,
            arg14_mf7ad4a6fe147aebe + 0.5
         );
         double[] local31_17_mf7ad4a6fe147aebe = inputDir(
            arg7_mf7ad4a6fe147aebe, arg8_mf7ad4a6fe147aebe, local28_7_mf7ad4a6fe147aebe, local30_16_mf7ad4a6fe147aebe
         );
         if (local28_7_mf7ad4a6fe147aebe || local30_16_mf7ad4a6fe147aebe != 0) {
            double local32_21_mf7ad4a6fe147aebe = local29_15_mf7ad4a6fe147aebe ? 0.026 : 0.02;
            arg4_mf7ad4a6fe147aebe += local31_17_mf7ad4a6fe147aebe[0] * local32_21_mf7ad4a6fe147aebe;
            arg6_mf7ad4a6fe147aebe += local31_17_mf7ad4a6fe147aebe[1] * local32_21_mf7ad4a6fe147aebe;
         }

         double local32_23_mf7ad4a6fe147aebe = sweep(
            arg0_mf7ad4a6fe147aebe, arg1_mf7ad4a6fe147aebe, arg2_mf7ad4a6fe147aebe, arg3_mf7ad4a6fe147aebe, 1, arg5_mf7ad4a6fe147aebe
         );
         boolean local34_26_mf7ad4a6fe147aebe = Math.abs(local32_23_mf7ad4a6fe147aebe - arg5_mf7ad4a6fe147aebe) > 1.0E-9;
         arg2_mf7ad4a6fe147aebe += local32_23_mf7ad4a6fe147aebe;
         double[] local35_27_mf7ad4a6fe147aebe = moveXZ(
            arg0_mf7ad4a6fe147aebe, arg1_mf7ad4a6fe147aebe, arg2_mf7ad4a6fe147aebe, arg3_mf7ad4a6fe147aebe, arg4_mf7ad4a6fe147aebe, arg6_mf7ad4a6fe147aebe
         );
         boolean local36_30_mf7ad4a6fe147aebe = local35_27_mf7ad4a6fe147aebe[2] != 0.0;
         arg10_mf7ad4a6fe147aebe = local36_30_mf7ad4a6fe147aebe
            && !minorHit(
               local31_17_mf7ad4a6fe147aebe[0],
               local31_17_mf7ad4a6fe147aebe[1],
               local35_27_mf7ad4a6fe147aebe[0] - arg1_mf7ad4a6fe147aebe,
               local35_27_mf7ad4a6fe147aebe[1] - arg3_mf7ad4a6fe147aebe
            );
         arg1_mf7ad4a6fe147aebe = local35_27_mf7ad4a6fe147aebe[0];
         arg3_mf7ad4a6fe147aebe = local35_27_mf7ad4a6fe147aebe[1];
         if (flightTrace != null && (local26_3_mf7ad4a6fe147aebe || arg16_mf7ad4a6fe147aebe == 0 && TRACE_SUB)) {
            flightTrace.accept(
               String.format(
                  Locale.ROOT,
                  "    полёт %s т%d W%d спринт %d %.3f %.3f %.3f v %.3f %.3f %.3f%s%s",
                  local26_3_mf7ad4a6fe147aebe ? "посадка" : (arg11_mf7ad4a6fe147aebe == 0 ? "W" : "без"),
                  local27_4_mf7ad4a6fe147aebe + 1,
                  local28_7_mf7ad4a6fe147aebe ? 1 : 0,
                  local29_15_mf7ad4a6fe147aebe ? 1 : 0,
                  arg1_mf7ad4a6fe147aebe,
                  arg2_mf7ad4a6fe147aebe,
                  arg3_mf7ad4a6fe147aebe,
                  arg4_mf7ad4a6fe147aebe,
                  arg5_mf7ad4a6fe147aebe,
                  arg6_mf7ad4a6fe147aebe,
                  local36_30_mf7ad4a6fe147aebe ? " удар" : "",
                  local34_26_mf7ad4a6fe147aebe && arg5_mf7ad4a6fe147aebe < 0.0 ? " сел" : ""
               )
            );
         }

         if (local36_30_mf7ad4a6fe147aebe) {
            if (!arg15_mf7ad4a6fe147aebe.hit) {
               arg15_mf7ad4a6fe147aebe.hitTick = local27_4_mf7ad4a6fe147aebe + 1;
            }

            arg15_mf7ad4a6fe147aebe.hit = true;
            if (local35_27_mf7ad4a6fe147aebe[3] != 0.0) {
               arg4_mf7ad4a6fe147aebe = 0.0;
            }

            if (local35_27_mf7ad4a6fe147aebe[4] != 0.0) {
               arg6_mf7ad4a6fe147aebe = 0.0;
            }
         }

         if (local34_26_mf7ad4a6fe147aebe && arg5_mf7ad4a6fe147aebe < 0.0) {
            arg15_mf7ad4a6fe147aebe.landed = true;
            arg15_mf7ad4a6fe147aebe.x = arg1_mf7ad4a6fe147aebe;
            arg15_mf7ad4a6fe147aebe.y = arg2_mf7ad4a6fe147aebe;
            arg15_mf7ad4a6fe147aebe.z = arg3_mf7ad4a6fe147aebe;
            arg15_mf7ad4a6fe147aebe.ticks = local27_4_mf7ad4a6fe147aebe + 1;
            return arg15_mf7ad4a6fe147aebe;
         }

         if (arg17_mf7ad4a6fe147aebe && arg5_mf7ad4a6fe147aebe < 0.0 && arg2_mf7ad4a6fe147aebe < arg13_mf7ad4a6fe147aebe - 0.01) {
            arg15_mf7ad4a6fe147aebe.x = arg1_mf7ad4a6fe147aebe;
            arg15_mf7ad4a6fe147aebe.y = arg2_mf7ad4a6fe147aebe;
            arg15_mf7ad4a6fe147aebe.z = arg3_mf7ad4a6fe147aebe;
            arg15_mf7ad4a6fe147aebe.ticks = local27_4_mf7ad4a6fe147aebe + 1;
            return arg15_mf7ad4a6fe147aebe;
         }

         if (local34_26_mf7ad4a6fe147aebe) {
            arg5_mf7ad4a6fe147aebe = 0.0;
         }

         arg4_mf7ad4a6fe147aebe *= 0.91;
         arg6_mf7ad4a6fe147aebe *= 0.91;
         arg5_mf7ad4a6fe147aebe = (arg5_mf7ad4a6fe147aebe - 0.08) * 0.98;
      }

      arg15_mf7ad4a6fe147aebe.x = arg1_mf7ad4a6fe147aebe;
      arg15_mf7ad4a6fe147aebe.y = arg2_mf7ad4a6fe147aebe;
      arg15_mf7ad4a6fe147aebe.z = arg3_mf7ad4a6fe147aebe;
      arg15_mf7ad4a6fe147aebe.ticks = 26;
      return arg15_mf7ad4a6fe147aebe;
   }

   public static boolean alignedForJump(
      float arg0_m4741995513a06477, double arg1_m4741995513a06477, double arg2_m4741995513a06477, float arg3_m4741995513a06477, float arg4_m4741995513a06477
   ) {
      if (Math.abs(arg3_m4741995513a06477) > arg4_m4741995513a06477) {
         return false;
      }

      if (arg1_m4741995513a06477 * arg1_m4741995513a06477 + arg2_m4741995513a06477 * arg2_m4741995513a06477 < 1.0E-6) {
         return true;
      }

      float local7_3_m4741995513a06477 = (float)Math.toDegrees(Math.atan2(-arg1_m4741995513a06477, arg2_m4741995513a06477));
      return Math.abs(wrapDegrees(local7_3_m4741995513a06477 - arg0_m4741995513a06477)) <= arg4_m4741995513a06477;
   }

   public static double stepFaceVel(
      Voxels arg0_m23dff3c57e5c1379,
      double arg1_m23dff3c57e5c1379,
      double arg2_m23dff3c57e5c1379,
      double arg3_m23dff3c57e5c1379,
      double arg4_m23dff3c57e5c1379,
      double arg5_m23dff3c57e5c1379,
      double arg6_m23dff3c57e5c1379
   ) {
      double local13_1_m23dff3c57e5c1379 = Math.sqrt(arg4_m23dff3c57e5c1379 * arg4_m23dff3c57e5c1379 + arg5_m23dff3c57e5c1379 * arg5_m23dff3c57e5c1379);
      return local13_1_m23dff3c57e5c1379 < 0.07
         ? -1.0
         : stepFaceAlong(
            arg0_m23dff3c57e5c1379,
            arg1_m23dff3c57e5c1379,
            arg2_m23dff3c57e5c1379,
            arg3_m23dff3c57e5c1379,
            arg4_m23dff3c57e5c1379 / local13_1_m23dff3c57e5c1379,
            arg5_m23dff3c57e5c1379 / local13_1_m23dff3c57e5c1379,
            arg6_m23dff3c57e5c1379,
            0.3
         );
   }

   public static boolean minorHit(double arg0_m9636b4382e96d3ec, double arg1_m9636b4382e96d3ec, double arg2_m9636b4382e96d3ec, double arg3_m9636b4382e96d3ec) {
      double local8_1_m9636b4382e96d3ec = arg0_m9636b4382e96d3ec * arg0_m9636b4382e96d3ec + arg1_m9636b4382e96d3ec * arg1_m9636b4382e96d3ec;
      double local10_2_m9636b4382e96d3ec = arg2_m9636b4382e96d3ec * arg2_m9636b4382e96d3ec + arg3_m9636b4382e96d3ec * arg3_m9636b4382e96d3ec;
      return !(local8_1_m9636b4382e96d3ec < 1.0E-5F) && !(local10_2_m9636b4382e96d3ec < 1.0E-5F)
         ? Math.acos(
               (arg0_m9636b4382e96d3ec * arg2_m9636b4382e96d3ec + arg1_m9636b4382e96d3ec * arg3_m9636b4382e96d3ec)
                  / Math.sqrt(local8_1_m9636b4382e96d3ec * local10_2_m9636b4382e96d3ec)
            )
            < 0.13962634F
         : false;
   }

   public static boolean diveWanted(
      Voxels arg0_m97a532d4bd68658d,
      double arg1_m97a532d4bd68658d,
      double arg2_m97a532d4bd68658d,
      double arg3_m97a532d4bd68658d,
      double arg4_m97a532d4bd68658d,
      double arg5_m97a532d4bd68658d,
      double arg6_m97a532d4bd68658d,
      int arg7_m97a532d4bd68658d,
      boolean arg8_m97a532d4bd68658d,
      boolean arg9_m97a532d4bd68658d,
      boolean arg10_m97a532d4bd68658d
   ) {
      if (!Double.isNaN(diveSurface(arg0_m97a532d4bd68658d, arg4_m97a532d4bd68658d, arg5_m97a532d4bd68658d, arg6_m97a532d4bd68658d))
         || arg10_m97a532d4bd68658d
            && airPitBelow(
               arg0_m97a532d4bd68658d,
               arg1_m97a532d4bd68658d,
               arg2_m97a532d4bd68658d,
               arg3_m97a532d4bd68658d,
               arg4_m97a532d4bd68658d,
               arg5_m97a532d4bd68658d,
               arg6_m97a532d4bd68658d
            )) {
         double local17_3_m97a532d4bd68658d = arg4_m97a532d4bd68658d - arg1_m97a532d4bd68658d;
         double local19_4_m97a532d4bd68658d = arg6_m97a532d4bd68658d - arg3_m97a532d4bd68658d;
         double local21_5_m97a532d4bd68658d = Math.sqrt(
            local17_3_m97a532d4bd68658d * local17_3_m97a532d4bd68658d + local19_4_m97a532d4bd68658d * local19_4_m97a532d4bd68658d
         );
         double local23_6_m97a532d4bd68658d = arg2_m97a532d4bd68658d - (arg5_m97a532d4bd68658d + 0.45);
         double local25_7_m97a532d4bd68658d = diveStart(local23_6_m97a532d4bd68658d);
         if (arg8_m97a532d4bd68658d) {
            return local21_5_m97a532d4bd68658d <= local25_7_m97a532d4bd68658d + 1.5;
         } else {
            return local23_6_m97a532d4bd68658d > 0.0
               ? local21_5_m97a532d4bd68658d <= local25_7_m97a532d4bd68658d
                  && arg7_m97a532d4bd68658d <= diveEta(local21_5_m97a532d4bd68658d, local23_6_m97a532d4bd68658d)
               : arg9_m97a532d4bd68658d && local21_5_m97a532d4bd68658d <= 2.5 && arg7_m97a532d4bd68658d <= diveEta(local21_5_m97a532d4bd68658d, 0.0);
         }
      } else {
         return false;
      }
   }

   public static boolean glanceKeep(MoveGeom.Direct arg0_m499021ab726abdc7, double arg1_m499021ab726abdc7, boolean arg2_m499021ab726abdc7) {
      return !arg2_m499021ab726abdc7
         && (arg0_m499021ab726abdc7.keys & 1) != 0
         && !arg0_m499021ab726abdc7.stepUp
         && arg0_m499021ab726abdc7.faceLine < 0.0
         && arg1_m499021ab726abdc7 > 5.5
         && Math.abs(arg0_m499021ab726abdc7.err) < 75.0F;
   }

   public static boolean fallGuard(
      Voxels arg0_mbcb788dcfd972e3a,
      double arg1_mbcb788dcfd972e3a,
      double arg2_mbcb788dcfd972e3a,
      double arg3_mbcb788dcfd972e3a,
      double arg4_mbcb788dcfd972e3a,
      double arg5_mbcb788dcfd972e3a,
      float arg6_mbcb788dcfd972e3a,
      float arg7_mbcb788dcfd972e3a,
      float arg8_mbcb788dcfd972e3a,
      boolean arg9_mbcb788dcfd972e3a,
      boolean arg10_mbcb788dcfd972e3a,
      double arg11_mbcb788dcfd972e3a,
      MoveGeom.CellTest arg12_mbcb788dcfd972e3a,
      MoveGeom.LandingPlan arg13_mbcb788dcfd972e3a,
      double arg14_mbcb788dcfd972e3a,
      double arg15_mbcb788dcfd972e3a,
      double arg16_mbcb788dcfd972e3a,
      double arg17_mbcb788dcfd972e3a
   ) {
      return fallGuard(
         arg0_mbcb788dcfd972e3a,
         arg1_mbcb788dcfd972e3a,
         arg2_mbcb788dcfd972e3a,
         arg3_mbcb788dcfd972e3a,
         arg4_mbcb788dcfd972e3a,
         arg5_mbcb788dcfd972e3a,
         arg6_mbcb788dcfd972e3a,
         arg7_mbcb788dcfd972e3a,
         arg8_mbcb788dcfd972e3a,
         arg9_mbcb788dcfd972e3a,
         arg10_mbcb788dcfd972e3a,
         arg11_mbcb788dcfd972e3a,
         arg12_mbcb788dcfd972e3a,
         arg13_mbcb788dcfd972e3a,
         Double.isNaN(arg14_mbcb788dcfd972e3a) ? null : new double[]{arg14_mbcb788dcfd972e3a, arg15_mbcb788dcfd972e3a},
         arg16_mbcb788dcfd972e3a,
         arg17_mbcb788dcfd972e3a
      );
   }

   public static int stepJumpKeys(
      Voxels arg0_mbddf1fe21932313e,
      double arg1_mbddf1fe21932313e,
      double arg2_mbddf1fe21932313e,
      double arg3_mbddf1fe21932313e,
      double arg4_mbddf1fe21932313e,
      double arg5_mbddf1fe21932313e,
      float arg6_mbddf1fe21932313e,
      double arg7_mbddf1fe21932313e,
      int arg8_mbddf1fe21932313e,
      boolean arg9_mbddf1fe21932313e,
      int arg10_mbddf1fe21932313e,
      int arg11_mbddf1fe21932313e,
      int arg12_mbddf1fe21932313e,
      boolean arg13_mbddf1fe21932313e
   ) {
      return stepJumpKeys(
         arg0_mbddf1fe21932313e,
         arg1_mbddf1fe21932313e,
         arg2_mbddf1fe21932313e,
         arg3_mbddf1fe21932313e,
         arg4_mbddf1fe21932313e,
         arg5_mbddf1fe21932313e,
         arg6_mbddf1fe21932313e,
         arg6_mbddf1fe21932313e,
         arg7_mbddf1fe21932313e,
         arg8_mbddf1fe21932313e,
         arg9_mbddf1fe21932313e,
         arg10_mbddf1fe21932313e,
         arg11_mbddf1fe21932313e,
         arg12_mbddf1fe21932313e,
         arg13_mbddf1fe21932313e
      );
   }

   private MoveGeom() {
   }

   public static int diveEta(double arg0_md2aa747d7d58222f, double arg1_md2aa747d7d58222f) {
      return (int)Math.ceil(Math.max(0.0, arg0_md2aa747d7d58222f - 1.0) / 0.196 + Math.max(0.0, arg1_md2aa747d7d58222f) / 0.25 + 3.0);
   }

   public static boolean aboveGround(
      Voxels arg0_m8350ef93f04f3878, double arg1_m8350ef93f04f3878, double arg2_m8350ef93f04f3878, double arg3_m8350ef93f04f3878, double arg4_m8350ef93f04f3878
   ) {
      return arg4_m8350ef93f04f3878 < 0.6
         && !canFall(arg0_m8350ef93f04f3878, arg1_m8350ef93f04f3878, arg2_m8350ef93f04f3878, arg3_m8350ef93f04f3878, 0.0, 0.0, 0.6 - arg4_m8350ef93f04f3878);
   }

   private static boolean headRoom(Voxels arg0_ma2082227fcb29db4, double arg1_ma2082227fcb29db4, int arg2_ma2082227fcb29db4, double arg3_ma2082227fcb29db4) {
      double local6_1_ma2082227fcb29db4 = 0.001;
      return arg0_ma2082227fcb29db4.boxFree(
         arg1_ma2082227fcb29db4 - 0.3 + local6_1_ma2082227fcb29db4,
         arg2_ma2082227fcb29db4 + 1.8 + local6_1_ma2082227fcb29db4,
         arg3_ma2082227fcb29db4 - 0.3 + local6_1_ma2082227fcb29db4,
         arg1_ma2082227fcb29db4 + 0.3 - local6_1_ma2082227fcb29db4,
         arg2_ma2082227fcb29db4 + 2.8,
         arg3_ma2082227fcb29db4 + 0.3 - local6_1_ma2082227fcb29db4
      );
   }

   public static int knockKeys(
      Voxels arg0_m8e34f532d12c7569,
      double arg1_m8e34f532d12c7569,
      double arg2_m8e34f532d12c7569,
      double arg3_m8e34f532d12c7569,
      double arg4_m8e34f532d12c7569,
      double arg5_m8e34f532d12c7569,
      double arg6_m8e34f532d12c7569,
      float arg7_m8e34f532d12c7569,
      int arg8_m8e34f532d12c7569,
      int arg9_m8e34f532d12c7569,
      boolean arg10_m8e34f532d12c7569,
      double arg11_m8e34f532d12c7569,
      MoveGeom.CellTest arg12_m8e34f532d12c7569
   ) {
      int local20_1_m8e34f532d12c7569 = 71;
      int local21_2_m8e34f532d12c7569 = arg8_m8e34f532d12c7569 & 71;
      int local22_5_m8e34f532d12c7569 = knockFlight(
         arg0_m8e34f532d12c7569,
         arg1_m8e34f532d12c7569,
         arg2_m8e34f532d12c7569,
         arg3_m8e34f532d12c7569,
         arg4_m8e34f532d12c7569,
         arg5_m8e34f532d12c7569,
         arg6_m8e34f532d12c7569,
         arg7_m8e34f532d12c7569,
         local21_2_m8e34f532d12c7569,
         arg10_m8e34f532d12c7569 && (local21_2_m8e34f532d12c7569 & 1) != 0,
         arg11_m8e34f532d12c7569,
         arg12_m8e34f532d12c7569
      );
      if (local22_5_m8e34f532d12c7569 <= 0) {
         return -1;
      }

      int local23_9_m8e34f532d12c7569 = arg9_m8e34f532d12c7569 < 0 ? -1 : arg9_m8e34f532d12c7569 & 71;
      int local24_15_m8e34f532d12c7569 = local23_9_m8e34f532d12c7569 >= 0 && local23_9_m8e34f532d12c7569 != local21_2_m8e34f532d12c7569
         ? knockFlight(
            arg0_m8e34f532d12c7569,
            arg1_m8e34f532d12c7569,
            arg2_m8e34f532d12c7569,
            arg3_m8e34f532d12c7569,
            arg4_m8e34f532d12c7569,
            arg5_m8e34f532d12c7569,
            arg6_m8e34f532d12c7569,
            arg7_m8e34f532d12c7569,
            local23_9_m8e34f532d12c7569,
            arg10_m8e34f532d12c7569 && (local23_9_m8e34f532d12c7569 & 1) != 0,
            arg11_m8e34f532d12c7569,
            arg12_m8e34f532d12c7569
         )
         : local22_5_m8e34f532d12c7569;
      if (local24_15_m8e34f532d12c7569 <= 0) {
         return local23_9_m8e34f532d12c7569;
      }

      double local25_17_m8e34f532d12c7569 = Math.toRadians(arg7_m8e34f532d12c7569);
      double local27_18_m8e34f532d12c7569 = -Math.sin(local25_17_m8e34f532d12c7569);
      double local29_19_m8e34f532d12c7569 = Math.cos(local25_17_m8e34f532d12c7569);
      double local31_20_m8e34f532d12c7569 = Math.sqrt(arg4_m8e34f532d12c7569 * arg4_m8e34f532d12c7569 + arg6_m8e34f532d12c7569 * arg6_m8e34f532d12c7569);
      int local33_21_m8e34f532d12c7569 = -1;
      int local34_22_m8e34f532d12c7569 = Integer.MAX_VALUE;
      double local35_23_m8e34f532d12c7569 = Double.MAX_VALUE;

      for (int local37_24_m8e34f532d12c7569 = -1; local37_24_m8e34f532d12c7569 <= 1; local37_24_m8e34f532d12c7569++) {
         for (int local38_25_m8e34f532d12c7569 = -1; local38_25_m8e34f532d12c7569 <= 1; local38_25_m8e34f532d12c7569++) {
            int local39_32_m8e34f532d12c7569 = (local37_24_m8e34f532d12c7569 > 0 ? 1 : (local37_24_m8e34f532d12c7569 < 0 ? 64 : 0))
               | (local38_25_m8e34f532d12c7569 > 0 ? 2 : (local38_25_m8e34f532d12c7569 < 0 ? 4 : 0));
            int local40_38_m8e34f532d12c7569 = local39_32_m8e34f532d12c7569 == local21_2_m8e34f532d12c7569
               ? local22_5_m8e34f532d12c7569
               : (
                  local39_32_m8e34f532d12c7569 == local23_9_m8e34f532d12c7569
                     ? local24_15_m8e34f532d12c7569
                     : knockFlight(
                        arg0_m8e34f532d12c7569,
                        arg1_m8e34f532d12c7569,
                        arg2_m8e34f532d12c7569,
                        arg3_m8e34f532d12c7569,
                        arg4_m8e34f532d12c7569,
                        arg5_m8e34f532d12c7569,
                        arg6_m8e34f532d12c7569,
                        arg7_m8e34f532d12c7569,
                        local39_32_m8e34f532d12c7569,
                        arg10_m8e34f532d12c7569 && local37_24_m8e34f532d12c7569 > 0,
                        arg11_m8e34f532d12c7569,
                        arg12_m8e34f532d12c7569
                     )
               );
            int local41_39_m8e34f532d12c7569 = Math.max(0, local40_38_m8e34f532d12c7569);
            double local42_40_m8e34f532d12c7569;
            if (local41_39_m8e34f532d12c7569 == 0) {
               local42_40_m8e34f532d12c7569 = Integer.bitCount(local39_32_m8e34f532d12c7569 ^ local21_2_m8e34f532d12c7569);
            } else if (local39_32_m8e34f532d12c7569 == local23_9_m8e34f532d12c7569) {
               local42_40_m8e34f532d12c7569 = -1.0;
            } else if ((local37_24_m8e34f532d12c7569 != 0 || local38_25_m8e34f532d12c7569 != 0) && !(local31_20_m8e34f532d12c7569 < 1.0E-4)) {
               double local44_48_m8e34f532d12c7569 = Math.sqrt(
                  local37_24_m8e34f532d12c7569 * local37_24_m8e34f532d12c7569 + local38_25_m8e34f532d12c7569 * local38_25_m8e34f532d12c7569
               );
               local42_40_m8e34f532d12c7569 = (
                     (local38_25_m8e34f532d12c7569 * local29_19_m8e34f532d12c7569 + local37_24_m8e34f532d12c7569 * local27_18_m8e34f532d12c7569)
                           * arg4_m8e34f532d12c7569
                        + (local37_24_m8e34f532d12c7569 * local29_19_m8e34f532d12c7569 - local38_25_m8e34f532d12c7569 * local27_18_m8e34f532d12c7569)
                           * arg6_m8e34f532d12c7569
                  )
                  / (local44_48_m8e34f532d12c7569 * local31_20_m8e34f532d12c7569);
            } else {
               local42_40_m8e34f532d12c7569 = 0.0;
            }

            if (local41_39_m8e34f532d12c7569 < local34_22_m8e34f532d12c7569
               || local41_39_m8e34f532d12c7569 == local34_22_m8e34f532d12c7569 && local42_40_m8e34f532d12c7569 < local35_23_m8e34f532d12c7569) {
               local33_21_m8e34f532d12c7569 = local39_32_m8e34f532d12c7569;
               local34_22_m8e34f532d12c7569 = local41_39_m8e34f532d12c7569;
               local35_23_m8e34f532d12c7569 = local42_40_m8e34f532d12c7569;
            }
         }
      }

      return local33_21_m8e34f532d12c7569 == local21_2_m8e34f532d12c7569 ? -1 : local33_21_m8e34f532d12c7569;
   }

   public static double coastDist(double arg0_ma293ab601fc734a2, double arg1_ma293ab601fc734a2) {
      return arg0_ma293ab601fc734a2 / (1.0 - arg1_ma293ab601fc734a2 * 0.91);
   }

   public static int fallAirKeys(
      double arg0_md7e0c05fffd6f290,
      double arg1_md7e0c05fffd6f290,
      double arg2_md7e0c05fffd6f290,
      double arg3_md7e0c05fffd6f290,
      double arg4_md7e0c05fffd6f290,
      double arg5_md7e0c05fffd6f290,
      float arg6_md7e0c05fffd6f290,
      double arg7_md7e0c05fffd6f290,
      double arg8_md7e0c05fffd6f290,
      double arg9_md7e0c05fffd6f290
   ) {
      int local19_1_md7e0c05fffd6f290 = fallTicks(arg1_md7e0c05fffd6f290, arg4_md7e0c05fffd6f290, arg8_md7e0c05fffd6f290);
      double local20_2_md7e0c05fffd6f290 = (1.0 - Math.pow(0.91, local19_1_md7e0c05fffd6f290)) / 0.08999999999999997;
      double local22_3_md7e0c05fffd6f290 = arg7_md7e0c05fffd6f290 - (arg0_md7e0c05fffd6f290 + arg3_md7e0c05fffd6f290 * local20_2_md7e0c05fffd6f290);
      double local24_4_md7e0c05fffd6f290 = arg9_md7e0c05fffd6f290 - (arg2_md7e0c05fffd6f290 + arg5_md7e0c05fffd6f290 * local20_2_md7e0c05fffd6f290);
      double local26_5_md7e0c05fffd6f290 = Math.sqrt(
         local22_3_md7e0c05fffd6f290 * local22_3_md7e0c05fffd6f290 + local24_4_md7e0c05fffd6f290 * local24_4_md7e0c05fffd6f290
      );
      double local28_6_md7e0c05fffd6f290 = 0.0196 * local20_2_md7e0c05fffd6f290;
      if (local26_5_md7e0c05fffd6f290 < Math.max(FALL_LAND_DEAD, 0.5 * local28_6_md7e0c05fffd6f290)) {
         return 0;
      }

      double local30_8_md7e0c05fffd6f290 = Math.toRadians(arg6_md7e0c05fffd6f290);
      double local32_9_md7e0c05fffd6f290 = -Math.sin(local30_8_md7e0c05fffd6f290);
      double local34_10_md7e0c05fffd6f290 = Math.cos(local30_8_md7e0c05fffd6f290);
      int local36_11_md7e0c05fffd6f290 = 0;
      int local37_12_md7e0c05fffd6f290 = 0;
      double local38_13_md7e0c05fffd6f290 = -2.0;

      for (int local40_14_md7e0c05fffd6f290 = -1; local40_14_md7e0c05fffd6f290 <= 1; local40_14_md7e0c05fffd6f290++) {
         for (int local41_15_md7e0c05fffd6f290 = -1; local41_15_md7e0c05fffd6f290 <= 1; local41_15_md7e0c05fffd6f290++) {
            if (local40_14_md7e0c05fffd6f290 != 0 || local41_15_md7e0c05fffd6f290 != 0) {
               double local42_17_md7e0c05fffd6f290 = local41_15_md7e0c05fffd6f290 * local34_10_md7e0c05fffd6f290
                  + local40_14_md7e0c05fffd6f290 * local32_9_md7e0c05fffd6f290;
               double local44_18_md7e0c05fffd6f290 = local40_14_md7e0c05fffd6f290 * local34_10_md7e0c05fffd6f290
                  - local41_15_md7e0c05fffd6f290 * local32_9_md7e0c05fffd6f290;
               double local46_19_md7e0c05fffd6f290 = (
                     local42_17_md7e0c05fffd6f290 * local22_3_md7e0c05fffd6f290 + local44_18_md7e0c05fffd6f290 * local24_4_md7e0c05fffd6f290
                  )
                  / (
                     Math.sqrt(local42_17_md7e0c05fffd6f290 * local42_17_md7e0c05fffd6f290 + local44_18_md7e0c05fffd6f290 * local44_18_md7e0c05fffd6f290)
                        * local26_5_md7e0c05fffd6f290
                  );
               if (local46_19_md7e0c05fffd6f290 > local38_13_md7e0c05fffd6f290) {
                  local38_13_md7e0c05fffd6f290 = local46_19_md7e0c05fffd6f290;
                  local36_11_md7e0c05fffd6f290 = local40_14_md7e0c05fffd6f290;
                  local37_12_md7e0c05fffd6f290 = local41_15_md7e0c05fffd6f290;
               }
            }
         }
      }

      return (local36_11_md7e0c05fffd6f290 > 0 ? 1 : 0)
         | (local36_11_md7e0c05fffd6f290 < 0 ? 64 : 0)
         | (local37_12_md7e0c05fffd6f290 > 0 ? 2 : 0)
         | (local37_12_md7e0c05fffd6f290 < 0 ? 4 : 0);
   }

   public static boolean fallGuard(
      Voxels arg0_me629418099d7e428,
      double arg1_me629418099d7e428,
      double arg2_me629418099d7e428,
      double arg3_me629418099d7e428,
      double arg4_me629418099d7e428,
      double arg5_me629418099d7e428,
      float arg6_me629418099d7e428,
      float arg7_me629418099d7e428,
      float arg8_me629418099d7e428,
      boolean arg9_me629418099d7e428,
      boolean arg10_me629418099d7e428,
      double arg11_me629418099d7e428,
      MoveGeom.CellTest arg12_me629418099d7e428,
      MoveGeom.LandingPlan arg13_me629418099d7e428,
      double[] arg14_me629418099d7e428,
      double arg15_me629418099d7e428,
      double arg16_me629418099d7e428
   ) {
      return fallGuardCode(
            arg0_me629418099d7e428,
            arg1_me629418099d7e428,
            arg2_me629418099d7e428,
            arg3_me629418099d7e428,
            arg4_me629418099d7e428,
            arg5_me629418099d7e428,
            arg6_me629418099d7e428,
            arg7_me629418099d7e428,
            arg8_me629418099d7e428,
            arg9_me629418099d7e428,
            arg10_me629418099d7e428,
            arg11_me629418099d7e428,
            arg12_me629418099d7e428,
            arg13_me629418099d7e428,
            arg14_me629418099d7e428,
            arg15_me629418099d7e428,
            arg16_me629418099d7e428
         )
         > 0;
   }

   public static boolean flightClean(
      Voxels arg0_mc83067408d9f758d, MoveGeom.Flight arg1_mc83067408d9f758d, int arg2_mc83067408d9f758d, int arg3_mc83067408d9f758d, int arg4_mc83067408d9f758d
   ) {
      return flightUp(arg1_mc83067408d9f758d, arg2_mc83067408d9f758d, arg3_mc83067408d9f758d, arg4_mc83067408d9f758d)
         && !arg1_mc83067408d9f758d.hit
         && flightFirm(arg0_mc83067408d9f758d, arg1_mc83067408d9f758d)
         && overColumn(arg1_mc83067408d9f758d.x, arg1_mc83067408d9f758d.z, arg2_mc83067408d9f758d, arg4_mc83067408d9f758d, 0.1);
   }

   public static double groundAccel(double arg0_mf70d7f490c0b6317, double arg1_mf70d7f490c0b6317) {
      return arg0_mf70d7f490c0b6317 * (0.21600002 / (arg1_mf70d7f490c0b6317 * arg1_mf70d7f490c0b6317 * arg1_mf70d7f490c0b6317));
   }

   public static boolean diveWanted(
      Voxels arg0_m74b77046d7a4bf0c,
      double arg1_m74b77046d7a4bf0c,
      double arg2_m74b77046d7a4bf0c,
      double arg3_m74b77046d7a4bf0c,
      double arg4_m74b77046d7a4bf0c,
      double arg5_m74b77046d7a4bf0c,
      double arg6_m74b77046d7a4bf0c,
      int arg7_m74b77046d7a4bf0c,
      boolean arg8_m74b77046d7a4bf0c,
      boolean arg9_m74b77046d7a4bf0c
   ) {
      return diveWanted(
         arg0_m74b77046d7a4bf0c,
         arg1_m74b77046d7a4bf0c,
         arg2_m74b77046d7a4bf0c,
         arg3_m74b77046d7a4bf0c,
         arg4_m74b77046d7a4bf0c,
         arg5_m74b77046d7a4bf0c,
         arg6_m74b77046d7a4bf0c,
         arg7_m74b77046d7a4bf0c,
         arg8_m74b77046d7a4bf0c,
         arg9_m74b77046d7a4bf0c,
         false
      );
   }

   public interface CellTest {
      boolean test(int var1, int var2, int var3);
   }

   public static final class Direct {
      public int keys;
      public double faceLine = -1.0;
      public boolean stepUp;
      public int[] stepCell;
      public boolean stepEarly;
      public float err;
      public boolean forward;
   }

   public static final class Dive {
      public int keys;
      public float yaw;
      public float pitch;
      public boolean sink;
   }

   public static final class FaceTurn {
      private long until = Long.MIN_VALUE;

      public boolean update(boolean arg0_m7447f44e0f4df539, boolean arg1_m7447f44e0f4df539, float arg2_m7447f44e0f4df539, long arg3_m7447f44e0f4df539) {
         float local6_1_m7447f44e0f4df539 = Math.abs(arg2_m7447f44e0f4df539);
         if (arg0_m7447f44e0f4df539 && !(local6_1_m7447f44e0f4df539 <= 20.0F)) {
            if (arg1_m7447f44e0f4df539 && local6_1_m7447f44e0f4df539 > 35.0F && this.until == Long.MIN_VALUE) {
               this.until = arg3_m7447f44e0f4df539 + 20L;
            }

            return arg3_m7447f44e0f4df539 <= this.until;
         } else {
            this.until = Long.MIN_VALUE;
            return false;
         }
      }
   }

   public static final class Flight {
      public boolean hit;
      public int hitTick = -1;
      public boolean landed;
      public double x;
      public double y;
      public double z;
      public int ticks;
   }

   public interface LandingPlan {
      double plannedDrop(int var1, int var2, int var3);
   }

   public interface NodeAt {
      double[] at(int var1);
   }
}
