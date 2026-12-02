package net.minecraft.util;

import java.util.Locale;
import java.util.UUID;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.math.Fraction;
import org.apache.commons.lang3.math.NumberUtils;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Mth {
   private static final long UUID_VERSION = 61440L;
   private static final long UUID_VERSION_TYPE_4 = 16384L;
   private static final long UUID_VARIANT = -4611686018427387904L;
   private static final long UUID_VARIANT_2 = Long.MIN_VALUE;
   public static final float PI = (float) Math.PI;
   public static final float HALF_PI = (float) (Math.PI / 2);
   public static final float TWO_PI = (float) (Math.PI * 2);
   public static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
   public static final float RAD_TO_DEG = 180.0F / (float)Math.PI;
   public static final float EPSILON = 1.0E-5F;
   public static final float SQRT_OF_TWO = sqrt(2.0F);
   private static final float SIN_SCALE = 10430.378F;
   public static final Vector3f Y_AXIS = new Vector3f(0.0F, 1.0F, 0.0F);
   public static final Vector3f X_AXIS = new Vector3f(1.0F, 0.0F, 0.0F);
   public static final Vector3f Z_AXIS = new Vector3f(0.0F, 0.0F, 1.0F);
   private static final float[] SIN = Util.make(new float[65536], arg0_m61c1053cdb71f40a -> {
      for (int local1_1_m61c1053cdb71f40a = 0; local1_1_m61c1053cdb71f40a < arg0_m61c1053cdb71f40a.length; local1_1_m61c1053cdb71f40a++) {
         arg0_m61c1053cdb71f40a[local1_1_m61c1053cdb71f40a] = (float)Math.sin(local1_1_m61c1053cdb71f40a * Math.PI * 2.0 / 65536.0);
      }
   });
   private static final RandomSource RANDOM = RandomSource.createThreadSafe();
   private static final int[] MULTIPLY_DE_BRUIJN_BIT_POSITION = new int[]{
      0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9
   };
   private static final double ONE_SIXTH = 0.16666666666666666;
   private static final int FRAC_EXP = 8;
   private static final int LUT_SIZE = 257;
   private static final double FRAC_BIAS = Double.longBitsToDouble(4805340802404319232L);
   private static final double[] ASIN_TAB = new double[257];
   private static final double[] COS_TAB = new double[257];

   public static float randomBetween(RandomSource arg0_m821bfc3edfb7a59b, float arg1_m821bfc3edfb7a59b, float arg2_m821bfc3edfb7a59b) {
      return arg0_m821bfc3edfb7a59b.nextFloat() * (arg2_m821bfc3edfb7a59b - arg1_m821bfc3edfb7a59b) + arg1_m821bfc3edfb7a59b;
   }

   public static float invSqrt(float arg0_mb1f621a42fa068bf) {
      return org.joml.Math.invsqrt(arg0_mb1f621a42fa068bf);
   }

   public static float wrapDegrees(float arg0_mbff9a536512bad2d) {
      float local1_1_mbff9a536512bad2d = arg0_mbff9a536512bad2d % 360.0F;
      if (local1_1_mbff9a536512bad2d >= 180.0F) {
         local1_1_mbff9a536512bad2d -= 360.0F;
      }

      if (local1_1_mbff9a536512bad2d < -180.0F) {
         local1_1_mbff9a536512bad2d += 360.0F;
      }

      return local1_1_mbff9a536512bad2d;
   }

   public static float square(float arg0_md5512ef0fb54f70a) {
      return arg0_md5512ef0fb54f70a * arg0_md5512ef0fb54f70a;
   }

   public static int wrapDegrees(int arg0_m5b41801ba01a8bec) {
      int local1_1_m5b41801ba01a8bec = arg0_m5b41801ba01a8bec % 360;
      if (local1_1_m5b41801ba01a8bec >= 180) {
         local1_1_m5b41801ba01a8bec -= 360;
      }

      if (local1_1_m5b41801ba01a8bec < -180) {
         local1_1_m5b41801ba01a8bec += 360;
      }

      return local1_1_m5b41801ba01a8bec;
   }

   public static double lerp(double arg0_mf87893859a268f2d, double arg1_mf87893859a268f2d, double arg2_mf87893859a268f2d) {
      return arg1_mf87893859a268f2d + arg0_mf87893859a268f2d * (arg2_mf87893859a268f2d - arg1_mf87893859a268f2d);
   }

   public static Quaternionf rotationAroundAxis(Vector3f arg0_m6aa3d8c15acbf764, Quaternionf arg1_m6aa3d8c15acbf764, Quaternionf arg2_m6aa3d8c15acbf764) {
      float local3_1_m6aa3d8c15acbf764 = arg0_m6aa3d8c15acbf764.dot(arg1_m6aa3d8c15acbf764.x, arg1_m6aa3d8c15acbf764.y, arg1_m6aa3d8c15acbf764.z);
      return arg2_m6aa3d8c15acbf764.set(
            arg0_m6aa3d8c15acbf764.x * local3_1_m6aa3d8c15acbf764,
            arg0_m6aa3d8c15acbf764.y * local3_1_m6aa3d8c15acbf764,
            arg0_m6aa3d8c15acbf764.z * local3_1_m6aa3d8c15acbf764,
            arg1_m6aa3d8c15acbf764.w
         )
         .normalize();
   }

   public static double smoothstep(double arg0_mdc7b59c82f93318b) {
      return arg0_mdc7b59c82f93318b * arg0_mdc7b59c82f93318b * arg0_mdc7b59c82f93318b * (arg0_mdc7b59c82f93318b * (arg0_mdc7b59c82f93318b * 6.0 - 15.0) + 10.0);
   }

   public static IntStream outFromOrigin(int arg0_mc9b80e19f4992284, int arg1_mc9b80e19f4992284, int arg2_mc9b80e19f4992284) {
      return outFromOrigin(arg0_mc9b80e19f4992284, arg1_mc9b80e19f4992284, arg2_mc9b80e19f4992284, 1);
   }

   public static float cos(float arg0_m4bc29f9c334f0496) {
      return SIN[(int)(arg0_m4bc29f9c334f0496 * 10430.378F + 16384.0F) & 65535];
   }

   public static boolean equal(double arg0_mb1eb6ed866069378, double arg1_mb1eb6ed866069378) {
      return Math.abs(arg1_mb1eb6ed866069378 - arg0_mb1eb6ed866069378) < 1.0E-5F;
   }

   public static int lerpDiscrete(float arg0_m393e67d61edb7ce9, int arg1_m393e67d61edb7ce9, int arg2_m393e67d61edb7ce9) {
      int local3_1_m393e67d61edb7ce9 = arg2_m393e67d61edb7ce9 - arg1_m393e67d61edb7ce9;
      return arg1_m393e67d61edb7ce9 + floor(arg0_m393e67d61edb7ce9 * (local3_1_m393e67d61edb7ce9 - 1)) + (arg0_m393e67d61edb7ce9 > 0.0F ? 1 : 0);
   }

   public static boolean isMultipleOf(int arg0_me676a8b5aa22ec99, int arg1_me676a8b5aa22ec99) {
      return arg0_me676a8b5aa22ec99 % arg1_me676a8b5aa22ec99 == 0;
   }

   public static double lengthSquared(double arg0_m877baf7a1bc9810a, double arg1_m877baf7a1bc9810a) {
      return arg0_m877baf7a1bc9810a * arg0_m877baf7a1bc9810a + arg1_m877baf7a1bc9810a * arg1_m877baf7a1bc9810a;
   }

   public static int hsvToRgb(float arg0_m051ff9f04c53e879, float arg1_m051ff9f04c53e879, float arg2_m051ff9f04c53e879) {
      return hsvToArgb(arg0_m051ff9f04c53e879, arg1_m051ff9f04c53e879, arg2_m051ff9f04c53e879, 0);
   }

   public static Vec3 lerp(double arg0_m0443099c9ad7be1e, Vec3 arg1_m0443099c9ad7be1e, Vec3 arg2_m0443099c9ad7be1e) {
      return new Vec3(
         lerp(arg0_m0443099c9ad7be1e, arg1_m0443099c9ad7be1e.x, arg2_m0443099c9ad7be1e.x),
         lerp(arg0_m0443099c9ad7be1e, arg1_m0443099c9ad7be1e.y, arg2_m0443099c9ad7be1e.y),
         lerp(arg0_m0443099c9ad7be1e, arg1_m0443099c9ad7be1e.z, arg2_m0443099c9ad7be1e.z)
      );
   }

   public static int clamp(int arg0_m3ac6a3bd425304d3, int arg1_m3ac6a3bd425304d3, int arg2_m3ac6a3bd425304d3) {
      return Math.min(Math.max(arg0_m3ac6a3bd425304d3, arg1_m3ac6a3bd425304d3), arg2_m3ac6a3bd425304d3);
   }

   public static int log2(int arg0_m99bc82779f183c70) {
      return ceillog2(arg0_m99bc82779f183c70) - (isPowerOfTwo(arg0_m99bc82779f183c70) ? 0 : 1);
   }

   public static long square(long arg0_mdfa3275121a6a66a) {
      return arg0_mdfa3275121a6a66a * arg0_mdfa3275121a6a66a;
   }

   public static float clampedLerp(float arg0_mbd598eb4488c2ab0, float arg1_mbd598eb4488c2ab0, float arg2_mbd598eb4488c2ab0) {
      if (arg2_mbd598eb4488c2ab0 < 0.0F) {
         return arg0_mbd598eb4488c2ab0;
      } else {
         return arg2_mbd598eb4488c2ab0 > 1.0F ? arg1_mbd598eb4488c2ab0 : lerp(arg2_mbd598eb4488c2ab0, arg0_mbd598eb4488c2ab0, arg1_mbd598eb4488c2ab0);
      }
   }

   @Deprecated
   public static long getSeed(Vec3i arg0_m14fc726f2537a831) {
      return getSeed(arg0_m14fc726f2537a831.getX(), arg0_m14fc726f2537a831.getY(), arg0_m14fc726f2537a831.getZ());
   }

   public static float positiveModulo(float arg0_m3959314b71a80fc7, float arg1_m3959314b71a80fc7) {
      return (arg0_m3959314b71a80fc7 % arg1_m3959314b71a80fc7 + arg1_m3959314b71a80fc7) % arg1_m3959314b71a80fc7;
   }

   public static double length(double arg0_m20f3c89112eca801, double arg1_m20f3c89112eca801, double arg2_m20f3c89112eca801) {
      return Math.sqrt(lengthSquared(arg0_m20f3c89112eca801, arg1_m20f3c89112eca801, arg2_m20f3c89112eca801));
   }

   public static int ceil(double arg0_maab5fae0a26d572c) {
      int local2_1_maab5fae0a26d572c = (int)arg0_maab5fae0a26d572c;
      return arg0_maab5fae0a26d572c > local2_1_maab5fae0a26d572c ? local2_1_maab5fae0a26d572c + 1 : local2_1_maab5fae0a26d572c;
   }

   public static double lerp2(
      double arg0_ma249e850b6085df0,
      double arg1_ma249e850b6085df0,
      double arg2_ma249e850b6085df0,
      double arg3_ma249e850b6085df0,
      double arg4_ma249e850b6085df0,
      double arg5_ma249e850b6085df0
   ) {
      return lerp(
         arg1_ma249e850b6085df0,
         lerp(arg0_ma249e850b6085df0, arg2_ma249e850b6085df0, arg3_ma249e850b6085df0),
         lerp(arg0_ma249e850b6085df0, arg4_ma249e850b6085df0, arg5_ma249e850b6085df0)
      );
   }

   public static long clamp(long arg0_m1df0cf579d9c8d68, long arg1_m1df0cf579d9c8d68, long arg2_m1df0cf579d9c8d68) {
      return Math.min(Math.max(arg0_m1df0cf579d9c8d68, arg1_m1df0cf579d9c8d68), arg2_m1df0cf579d9c8d68);
   }

   public static float rotLerpRad(float arg0_m6883a3809055f178, float arg1_m6883a3809055f178, float arg2_m6883a3809055f178) {
      float local3_1_m6883a3809055f178 = arg2_m6883a3809055f178 - arg1_m6883a3809055f178;

      while (local3_1_m6883a3809055f178 < (float) -Math.PI) {
         local3_1_m6883a3809055f178 += (float) (Math.PI * 2);
      }

      while (local3_1_m6883a3809055f178 >= (float) Math.PI) {
         local3_1_m6883a3809055f178 -= (float) (Math.PI * 2);
      }

      return arg1_m6883a3809055f178 + arg0_m6883a3809055f178 * local3_1_m6883a3809055f178;
   }

   public static boolean equal(float arg0_m546bc81f9225508c, float arg1_m546bc81f9225508c) {
      return Math.abs(arg1_m546bc81f9225508c - arg0_m546bc81f9225508c) < 1.0E-5F;
   }

   public static int floorDiv(int arg0_md613699970bc8acf, int arg1_md613699970bc8acf) {
      return Math.floorDiv(arg0_md613699970bc8acf, arg1_md613699970bc8acf);
   }

   public static int getInt(String arg0_m7a8a5b24b94b2406, int arg1_m7a8a5b24b94b2406) {
      return NumberUtils.toInt(arg0_m7a8a5b24b94b2406, arg1_m7a8a5b24b94b2406);
   }

   public static double nextDouble(RandomSource arg0_mabc6e0e915f17432, double arg1_mabc6e0e915f17432, double arg2_mabc6e0e915f17432) {
      return arg1_mabc6e0e915f17432 >= arg2_mabc6e0e915f17432
         ? arg1_mabc6e0e915f17432
         : arg0_mabc6e0e915f17432.nextDouble() * (arg2_mabc6e0e915f17432 - arg1_mabc6e0e915f17432) + arg1_mabc6e0e915f17432;
   }

   public static double clampedMap(
      double arg0_mdabf207148d9a989, double arg1_mdabf207148d9a989, double arg2_mdabf207148d9a989, double arg3_mdabf207148d9a989, double arg4_mdabf207148d9a989
   ) {
      return clampedLerp(arg3_mdabf207148d9a989, arg4_mdabf207148d9a989, inverseLerp(arg0_mdabf207148d9a989, arg1_mdabf207148d9a989, arg2_mdabf207148d9a989));
   }

   public static float unpackDegrees(byte arg0_m1d7a8c01f6624c92) {
      return arg0_m1d7a8c01f6624c92 * 360 / 256.0F;
   }

   public static float lengthSquared(float arg0_md6f3ec69b33d4198, float arg1_md6f3ec69b33d4198, float arg2_md6f3ec69b33d4198) {
      return arg0_md6f3ec69b33d4198 * arg0_md6f3ec69b33d4198
         + arg1_md6f3ec69b33d4198 * arg1_md6f3ec69b33d4198
         + arg2_md6f3ec69b33d4198 * arg2_md6f3ec69b33d4198;
   }

   public static float approachDegrees(float arg0_m164f7847c9c07737, float arg1_m164f7847c9c07737, float arg2_m164f7847c9c07737) {
      float local3_1_m164f7847c9c07737 = degreesDifference(arg0_m164f7847c9c07737, arg1_m164f7847c9c07737);
      return approach(arg0_m164f7847c9c07737, arg0_m164f7847c9c07737 + local3_1_m164f7847c9c07737, arg2_m164f7847c9c07737);
   }

   public static boolean rayIntersectsAABB(Vec3 arg0_m6a4c48fbe8057fc6, Vec3 arg1_m6a4c48fbe8057fc6, AABB arg2_m6a4c48fbe8057fc6) {
      double local3_1_m6a4c48fbe8057fc6 = (arg2_m6a4c48fbe8057fc6.minX + arg2_m6a4c48fbe8057fc6.maxX) * 0.5;
      double local5_2_m6a4c48fbe8057fc6 = (arg2_m6a4c48fbe8057fc6.maxX - arg2_m6a4c48fbe8057fc6.minX) * 0.5;
      double local7_3_m6a4c48fbe8057fc6 = arg0_m6a4c48fbe8057fc6.x - local3_1_m6a4c48fbe8057fc6;
      if (Math.abs(local7_3_m6a4c48fbe8057fc6) > local5_2_m6a4c48fbe8057fc6 && local7_3_m6a4c48fbe8057fc6 * arg1_m6a4c48fbe8057fc6.x >= 0.0) {
         return false;
      }

      double local9_5_m6a4c48fbe8057fc6 = (arg2_m6a4c48fbe8057fc6.minY + arg2_m6a4c48fbe8057fc6.maxY) * 0.5;
      double local11_6_m6a4c48fbe8057fc6 = (arg2_m6a4c48fbe8057fc6.maxY - arg2_m6a4c48fbe8057fc6.minY) * 0.5;
      double local13_7_m6a4c48fbe8057fc6 = arg0_m6a4c48fbe8057fc6.y - local9_5_m6a4c48fbe8057fc6;
      if (Math.abs(local13_7_m6a4c48fbe8057fc6) > local11_6_m6a4c48fbe8057fc6 && local13_7_m6a4c48fbe8057fc6 * arg1_m6a4c48fbe8057fc6.y >= 0.0) {
         return false;
      }

      double local15_9_m6a4c48fbe8057fc6 = (arg2_m6a4c48fbe8057fc6.minZ + arg2_m6a4c48fbe8057fc6.maxZ) * 0.5;
      double local17_10_m6a4c48fbe8057fc6 = (arg2_m6a4c48fbe8057fc6.maxZ - arg2_m6a4c48fbe8057fc6.minZ) * 0.5;
      double local19_11_m6a4c48fbe8057fc6 = arg0_m6a4c48fbe8057fc6.z - local15_9_m6a4c48fbe8057fc6;
      if (Math.abs(local19_11_m6a4c48fbe8057fc6) > local17_10_m6a4c48fbe8057fc6 && local19_11_m6a4c48fbe8057fc6 * arg1_m6a4c48fbe8057fc6.z >= 0.0) {
         return false;
      }

      double local21_13_m6a4c48fbe8057fc6 = Math.abs(arg1_m6a4c48fbe8057fc6.x);
      double local23_14_m6a4c48fbe8057fc6 = Math.abs(arg1_m6a4c48fbe8057fc6.y);
      double local25_15_m6a4c48fbe8057fc6 = Math.abs(arg1_m6a4c48fbe8057fc6.z);
      double local27_16_m6a4c48fbe8057fc6 = arg1_m6a4c48fbe8057fc6.y * local19_11_m6a4c48fbe8057fc6 - arg1_m6a4c48fbe8057fc6.z * local13_7_m6a4c48fbe8057fc6;
      if (Math.abs(local27_16_m6a4c48fbe8057fc6)
         > local11_6_m6a4c48fbe8057fc6 * local25_15_m6a4c48fbe8057fc6 + local17_10_m6a4c48fbe8057fc6 * local23_14_m6a4c48fbe8057fc6) {
         return false;
      }

      local27_16_m6a4c48fbe8057fc6 = arg1_m6a4c48fbe8057fc6.z * local7_3_m6a4c48fbe8057fc6 - arg1_m6a4c48fbe8057fc6.x * local19_11_m6a4c48fbe8057fc6;
      if (Math.abs(local27_16_m6a4c48fbe8057fc6)
         > local5_2_m6a4c48fbe8057fc6 * local25_15_m6a4c48fbe8057fc6 + local17_10_m6a4c48fbe8057fc6 * local21_13_m6a4c48fbe8057fc6) {
         return false;
      }

      local27_16_m6a4c48fbe8057fc6 = arg1_m6a4c48fbe8057fc6.x * local13_7_m6a4c48fbe8057fc6 - arg1_m6a4c48fbe8057fc6.y * local7_3_m6a4c48fbe8057fc6;
      return Math.abs(local27_16_m6a4c48fbe8057fc6)
         < local5_2_m6a4c48fbe8057fc6 * local23_14_m6a4c48fbe8057fc6 + local11_6_m6a4c48fbe8057fc6 * local21_13_m6a4c48fbe8057fc6;
   }

   public static float sqrt(float arg0_mf3574b159cc2d01f) {
      return (float)Math.sqrt(arg0_mf3574b159cc2d01f);
   }

   public static boolean isPowerOfTwo(int arg0_mbb393ae6a71a27d2) {
      return arg0_mbb393ae6a71a27d2 != 0 && (arg0_mbb393ae6a71a27d2 & arg0_mbb393ae6a71a27d2 - 1) == 0;
   }

   public static int roundToward(int arg0_m61dfac3af860d74a, int arg1_m61dfac3af860d74a) {
      return positiveCeilDiv(arg0_m61dfac3af860d74a, arg1_m61dfac3af860d74a) * arg1_m61dfac3af860d74a;
   }

   public static float frac(float arg0_ma0423d70eea4a69f) {
      return arg0_ma0423d70eea4a69f - floor(arg0_ma0423d70eea4a69f);
   }

   public static float triangleWave(float arg0_ma6eca1ca144e7836, float arg1_ma6eca1ca144e7836) {
      return (Math.abs(arg0_ma6eca1ca144e7836 % arg1_ma6eca1ca144e7836 - arg1_ma6eca1ca144e7836 * 0.5F) - arg1_ma6eca1ca144e7836 * 0.25F)
         / (arg1_ma6eca1ca144e7836 * 0.25F);
   }

   public static UUID createInsecureUUID(RandomSource arg0_m548920f4dd344e5d) {
      long local1_1_m548920f4dd344e5d = arg0_m548920f4dd344e5d.nextLong() & -61441L | 16384L;
      long local3_2_m548920f4dd344e5d = arg0_m548920f4dd344e5d.nextLong() & 4611686018427387903L | Long.MIN_VALUE;
      return new UUID(local1_1_m548920f4dd344e5d, local3_2_m548920f4dd344e5d);
   }

   public static int quantize(double arg0_mc676b85bb7315d1e, int arg1_mc676b85bb7315d1e) {
      return floor(arg0_mc676b85bb7315d1e / arg1_mc676b85bb7315d1e) * arg1_mc676b85bb7315d1e;
   }

   public static double invSqrt(double arg0_mca83367d5b64cbdd) {
      return org.joml.Math.invsqrt(arg0_mca83367d5b64cbdd);
   }

   public static float normal(RandomSource arg0_mc99470acfd16b46b, float arg1_mc99470acfd16b46b, float arg2_mc99470acfd16b46b) {
      return arg1_mc99470acfd16b46b + (float)arg0_mc99470acfd16b46b.nextGaussian() * arg2_mc99470acfd16b46b;
   }

   public static float map(
      float arg0_m06b9afabbaea2bdb, float arg1_m06b9afabbaea2bdb, float arg2_m06b9afabbaea2bdb, float arg3_m06b9afabbaea2bdb, float arg4_m06b9afabbaea2bdb
   ) {
      return lerp(inverseLerp(arg0_m06b9afabbaea2bdb, arg1_m06b9afabbaea2bdb, arg2_m06b9afabbaea2bdb), arg3_m06b9afabbaea2bdb, arg4_m06b9afabbaea2bdb);
   }

   public static double clamp(double arg0_ma7179e0472ad39ac, double arg1_ma7179e0472ad39ac, double arg2_ma7179e0472ad39ac) {
      return arg0_ma7179e0472ad39ac < arg1_ma7179e0472ad39ac ? arg1_ma7179e0472ad39ac : Math.min(arg0_ma7179e0472ad39ac, arg2_ma7179e0472ad39ac);
   }

   public static double clampedLerp(double arg0_m685e994e4c2cad1f, double arg1_m685e994e4c2cad1f, double arg2_m685e994e4c2cad1f) {
      if (arg2_m685e994e4c2cad1f < 0.0) {
         return arg0_m685e994e4c2cad1f;
      } else {
         return arg2_m685e994e4c2cad1f > 1.0 ? arg1_m685e994e4c2cad1f : lerp(arg2_m685e994e4c2cad1f, arg0_m685e994e4c2cad1f, arg1_m685e994e4c2cad1f);
      }
   }

   public static double wobble(double arg0_m6ddeb0b8873c2cf1) {
      return arg0_m6ddeb0b8873c2cf1 + (2.0 * RandomSource.create(floor(arg0_m6ddeb0b8873c2cf1 * 3000.0)).nextDouble() - 1.0) * 1.0E-7 / 2.0;
   }

   public static float degreesDifferenceAbs(float arg0_m8c78af74bed5841d, float arg1_m8c78af74bed5841d) {
      return abs(degreesDifference(arg0_m8c78af74bed5841d, arg1_m8c78af74bed5841d));
   }

   public static int sign(double arg0_mde92852bcecda596) {
      if (arg0_mde92852bcecda596 == 0.0) {
         return 0;
      } else {
         return arg0_mde92852bcecda596 > 0.0 ? 1 : -1;
      }
   }

   public static float fastInvCubeRoot(float arg0_m43c6cc1c4515d0e2) {
      int local1_1_m43c6cc1c4515d0e2 = Float.floatToIntBits(arg0_m43c6cc1c4515d0e2);
      local1_1_m43c6cc1c4515d0e2 = 1419967116 - local1_1_m43c6cc1c4515d0e2 / 3;
      float local2_2_m43c6cc1c4515d0e2 = Float.intBitsToFloat(local1_1_m43c6cc1c4515d0e2);
      local2_2_m43c6cc1c4515d0e2 = 0.6666667F * local2_2_m43c6cc1c4515d0e2
         + 1.0F / (3.0F * local2_2_m43c6cc1c4515d0e2 * local2_2_m43c6cc1c4515d0e2 * arg0_m43c6cc1c4515d0e2);
      return 0.6666667F * local2_2_m43c6cc1c4515d0e2 + 1.0F / (3.0F * local2_2_m43c6cc1c4515d0e2 * local2_2_m43c6cc1c4515d0e2 * arg0_m43c6cc1c4515d0e2);
   }

   public static IntStream outFromOrigin(int arg0_mcbf54bde1b6e7d40, int arg1_mcbf54bde1b6e7d40, int arg2_mcbf54bde1b6e7d40, int arg3_mcbf54bde1b6e7d40) {
      if (arg1_mcbf54bde1b6e7d40 > arg2_mcbf54bde1b6e7d40) {
         throw new IllegalArgumentException(
            String.format(Locale.ROOT, "upperbound %d expected to be > lowerBound %d", arg2_mcbf54bde1b6e7d40, arg1_mcbf54bde1b6e7d40)
         );
      } else if (arg3_mcbf54bde1b6e7d40 < 1) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "steps expected to be >= 1, was %d", arg3_mcbf54bde1b6e7d40));
      } else {
         return arg0_mcbf54bde1b6e7d40 >= arg1_mcbf54bde1b6e7d40 && arg0_mcbf54bde1b6e7d40 <= arg2_mcbf54bde1b6e7d40
            ? IntStream.iterate(
               arg0_mcbf54bde1b6e7d40,
               arg3_mc0fba6ef15502deb -> {
                  int local4_1_mc0fba6ef15502deb = Math.abs(arg0_mcbf54bde1b6e7d40 - arg3_mc0fba6ef15502deb);
                  return arg0_mcbf54bde1b6e7d40 - local4_1_mc0fba6ef15502deb >= arg1_mcbf54bde1b6e7d40
                     || arg0_mcbf54bde1b6e7d40 + local4_1_mc0fba6ef15502deb <= arg2_mcbf54bde1b6e7d40;
               },
               arg4_mf877557da1729015 -> {
                  boolean local5_3_mf877557da1729015 = arg4_mf877557da1729015 <= arg0_mcbf54bde1b6e7d40;
                  int local6_4_mf877557da1729015 = Math.abs(arg0_mcbf54bde1b6e7d40 - arg4_mf877557da1729015);
                  boolean local7_7_mf877557da1729015 = arg0_mcbf54bde1b6e7d40 + local6_4_mf877557da1729015 + arg3_mcbf54bde1b6e7d40 <= arg2_mcbf54bde1b6e7d40;
                  if (!local5_3_mf877557da1729015 || !local7_7_mf877557da1729015) {
                     int local8_11_mf877557da1729015 = arg0_mcbf54bde1b6e7d40
                        - local6_4_mf877557da1729015
                        - (local5_3_mf877557da1729015 ? arg3_mcbf54bde1b6e7d40 : 0);
                     if (local8_11_mf877557da1729015 >= arg1_mcbf54bde1b6e7d40) {
                        return local8_11_mf877557da1729015;
                     }
                  }

                  return arg0_mcbf54bde1b6e7d40 + local6_4_mf877557da1729015 + arg3_mcbf54bde1b6e7d40;
               }
            )
            : IntStream.empty();
      }
   }

   public static long lfloor(double arg0_m5bf11e4ffc2ff1ba) {
      long local2_1_m5bf11e4ffc2ff1ba = (long)arg0_m5bf11e4ffc2ff1ba;
      return arg0_m5bf11e4ffc2ff1ba < local2_1_m5bf11e4ffc2ff1ba ? local2_1_m5bf11e4ffc2ff1ba - 1L : local2_1_m5bf11e4ffc2ff1ba;
   }

   public static float wrapDegrees(long arg0_m6e11d941831b66d2) {
      float local2_1_m6e11d941831b66d2 = (float)(arg0_m6e11d941831b66d2 % 360L);
      if (local2_1_m6e11d941831b66d2 >= 180.0F) {
         local2_1_m6e11d941831b66d2 -= 360.0F;
      }

      if (local2_1_m6e11d941831b66d2 < -180.0F) {
         local2_1_m6e11d941831b66d2 += 360.0F;
      }

      return local2_1_m6e11d941831b66d2;
   }

   public static float lerp(float arg0_mcf44b037f2a45203, float arg1_mcf44b037f2a45203, float arg2_mcf44b037f2a45203) {
      return arg1_mcf44b037f2a45203 + arg0_mcf44b037f2a45203 * (arg2_mcf44b037f2a45203 - arg1_mcf44b037f2a45203);
   }

   public static double lerp3(
      double arg0_m3c7ba5a411dfaaca,
      double arg1_m3c7ba5a411dfaaca,
      double arg2_m3c7ba5a411dfaaca,
      double arg3_m3c7ba5a411dfaaca,
      double arg4_m3c7ba5a411dfaaca,
      double arg5_m3c7ba5a411dfaaca,
      double arg6_m3c7ba5a411dfaaca,
      double arg7_m3c7ba5a411dfaaca,
      double arg8_m3c7ba5a411dfaaca,
      double arg9_m3c7ba5a411dfaaca,
      double arg10_m3c7ba5a411dfaaca
   ) {
      return lerp(
         arg2_m3c7ba5a411dfaaca,
         lerp2(arg0_m3c7ba5a411dfaaca, arg1_m3c7ba5a411dfaaca, arg3_m3c7ba5a411dfaaca, arg4_m3c7ba5a411dfaaca, arg5_m3c7ba5a411dfaaca, arg6_m3c7ba5a411dfaaca),
         lerp2(arg0_m3c7ba5a411dfaaca, arg1_m3c7ba5a411dfaaca, arg7_m3c7ba5a411dfaaca, arg8_m3c7ba5a411dfaaca, arg9_m3c7ba5a411dfaaca, arg10_m3c7ba5a411dfaaca)
      );
   }

   public static int floor(float arg0_m7f9885c8e98fb462) {
      int local1_1_m7f9885c8e98fb462 = (int)arg0_m7f9885c8e98fb462;
      return arg0_m7f9885c8e98fb462 < local1_1_m7f9885c8e98fb462 ? local1_1_m7f9885c8e98fb462 - 1 : local1_1_m7f9885c8e98fb462;
   }

   public static float degreesDifference(float arg0_m93643950b0135ca8, float arg1_m93643950b0135ca8) {
      return wrapDegrees(arg1_m93643950b0135ca8 - arg0_m93643950b0135ca8);
   }

   @Deprecated
   public static double fastInvSqrt(double arg0_m035f6b53efe5aca4) {
      double local2_1_m035f6b53efe5aca4 = 0.5 * arg0_m035f6b53efe5aca4;
      long local4_2_m035f6b53efe5aca4 = Double.doubleToRawLongBits(arg0_m035f6b53efe5aca4);
      local4_2_m035f6b53efe5aca4 = 6910469410427058090L - (local4_2_m035f6b53efe5aca4 >> 1);
      arg0_m035f6b53efe5aca4 = Double.longBitsToDouble(local4_2_m035f6b53efe5aca4);
      return arg0_m035f6b53efe5aca4 * (1.5 - local2_1_m035f6b53efe5aca4 * arg0_m035f6b53efe5aca4 * arg0_m035f6b53efe5aca4);
   }

   public static float sin(float arg0_m3adf60559b956365) {
      return SIN[(int)(arg0_m3adf60559b956365 * 10430.378F) & 65535];
   }

   public static double frac(double arg0_m15d1984b415cbffe) {
      return arg0_m15d1984b415cbffe - lfloor(arg0_m15d1984b415cbffe);
   }

   public static int positiveCeilDiv(int arg0_m08c056c45acaaf82, int arg1_m08c056c45acaaf82) {
      return -Math.floorDiv(-arg0_m08c056c45acaaf82, arg1_m08c056c45acaaf82);
   }

   public static int binarySearch(int arg0_mf827546c4d7a6d86, int arg1_mf827546c4d7a6d86, IntPredicate arg2_mf827546c4d7a6d86) {
      int local3_1_mf827546c4d7a6d86 = arg1_mf827546c4d7a6d86 - arg0_mf827546c4d7a6d86;

      while (local3_1_mf827546c4d7a6d86 > 0) {
         int local4_2_mf827546c4d7a6d86 = local3_1_mf827546c4d7a6d86 / 2;
         int local5_3_mf827546c4d7a6d86 = arg0_mf827546c4d7a6d86 + local4_2_mf827546c4d7a6d86;
         if (arg2_mf827546c4d7a6d86.test(local5_3_mf827546c4d7a6d86)) {
            local3_1_mf827546c4d7a6d86 = local4_2_mf827546c4d7a6d86;
         } else {
            arg0_mf827546c4d7a6d86 = local5_3_mf827546c4d7a6d86 + 1;
            local3_1_mf827546c4d7a6d86 -= local4_2_mf827546c4d7a6d86 + 1;
         }
      }

      return arg0_mf827546c4d7a6d86;
   }

   public static double smoothstepDerivative(double arg0_mf043381b17c6e250) {
      return 30.0 * arg0_mf043381b17c6e250 * arg0_mf043381b17c6e250 * (arg0_mf043381b17c6e250 - 1.0) * (arg0_mf043381b17c6e250 - 1.0);
   }

   public static double map(
      double arg0_m110d310e5e4fe419, double arg1_m110d310e5e4fe419, double arg2_m110d310e5e4fe419, double arg3_m110d310e5e4fe419, double arg4_m110d310e5e4fe419
   ) {
      return lerp(inverseLerp(arg0_m110d310e5e4fe419, arg1_m110d310e5e4fe419, arg2_m110d310e5e4fe419), arg3_m110d310e5e4fe419, arg4_m110d310e5e4fe419);
   }

   public static UUID createInsecureUUID() {
      return createInsecureUUID(RANDOM);
   }

   public static double inverseLerp(double arg0_m11055cdd2b435d28, double arg1_m11055cdd2b435d28, double arg2_m11055cdd2b435d28) {
      return (arg0_m11055cdd2b435d28 - arg1_m11055cdd2b435d28) / (arg2_m11055cdd2b435d28 - arg1_m11055cdd2b435d28);
   }

   public static int abs(int arg0_ma8681ddbb7428be5) {
      return Math.abs(arg0_ma8681ddbb7428be5);
   }

   public static double clamps(double arg0_m11c33f98269a5a4a, double arg1_m11c33f98269a5a4a, double arg2_m11c33f98269a5a4a) {
      return Math.max(arg0_m11c33f98269a5a4a, Math.min(arg1_m11c33f98269a5a4a, arg2_m11c33f98269a5a4a));
   }

   public static int lerpInt(float arg0_me80f77817e45d4f1, int arg1_me80f77817e45d4f1, int arg2_me80f77817e45d4f1) {
      return arg1_me80f77817e45d4f1 + floor(arg0_me80f77817e45d4f1 * (arg2_me80f77817e45d4f1 - arg1_me80f77817e45d4f1));
   }

   public static int square(int arg0_macbe38067dcf0d70) {
      return arg0_macbe38067dcf0d70 * arg0_macbe38067dcf0d70;
   }

   public static float length(float arg0_m7ef6abf812b5c80f, float arg1_m7ef6abf812b5c80f) {
      return (float)Math.sqrt(lengthSquared(arg0_m7ef6abf812b5c80f, arg1_m7ef6abf812b5c80f));
   }

   public static double positiveModulo(double arg0_m8cba2ede35cb7a1b, double arg1_m8cba2ede35cb7a1b) {
      return (arg0_m8cba2ede35cb7a1b % arg1_m8cba2ede35cb7a1b + arg1_m8cba2ede35cb7a1b) % arg1_m8cba2ede35cb7a1b;
   }

   public static double rotLerp(double arg0_m2374373c4e5e8b65, double arg1_m2374373c4e5e8b65, double arg2_m2374373c4e5e8b65) {
      return arg1_m2374373c4e5e8b65 + arg0_m2374373c4e5e8b65 * wrapDegrees(arg2_m2374373c4e5e8b65 - arg1_m2374373c4e5e8b65);
   }

   public static float catmullrom(
      float arg0_m51a956d62065b539, float arg1_m51a956d62065b539, float arg2_m51a956d62065b539, float arg3_m51a956d62065b539, float arg4_m51a956d62065b539
   ) {
      return 0.5F
         * (
            2.0F * arg2_m51a956d62065b539
               + (arg3_m51a956d62065b539 - arg1_m51a956d62065b539) * arg0_m51a956d62065b539
               + (2.0F * arg1_m51a956d62065b539 - 5.0F * arg2_m51a956d62065b539 + 4.0F * arg3_m51a956d62065b539 - arg4_m51a956d62065b539)
                  * arg0_m51a956d62065b539
                  * arg0_m51a956d62065b539
               + (3.0F * arg2_m51a956d62065b539 - arg1_m51a956d62065b539 - 3.0F * arg3_m51a956d62065b539 + arg4_m51a956d62065b539)
                  * arg0_m51a956d62065b539
                  * arg0_m51a956d62065b539
                  * arg0_m51a956d62065b539
         );
   }

   public static int positiveModulo(int arg0_m2d2b5ad2ffe7661a, int arg1_m2d2b5ad2ffe7661a) {
      return Math.floorMod(arg0_m2d2b5ad2ffe7661a, arg1_m2d2b5ad2ffe7661a);
   }

   public static float easeInOutSine(float arg0_m94f3705ec354d205) {
      return -(cos((float) Math.PI * arg0_m94f3705ec354d205) - 1.0F) / 2.0F;
   }

   public static float nextFloat(RandomSource arg0_m0cce17e3d4b8492d, float arg1_m0cce17e3d4b8492d, float arg2_m0cce17e3d4b8492d) {
      return arg1_m0cce17e3d4b8492d >= arg2_m0cce17e3d4b8492d
         ? arg1_m0cce17e3d4b8492d
         : arg0_m0cce17e3d4b8492d.nextFloat() * (arg2_m0cce17e3d4b8492d - arg1_m0cce17e3d4b8492d) + arg1_m0cce17e3d4b8492d;
   }

   public static int randomBetweenInclusive(RandomSource arg0_m54d43e6760142e7a, int arg1_m54d43e6760142e7a, int arg2_m54d43e6760142e7a) {
      return arg0_m54d43e6760142e7a.nextInt(arg2_m54d43e6760142e7a - arg1_m54d43e6760142e7a + 1) + arg1_m54d43e6760142e7a;
   }

   public static double lengthSquared(double arg0_m61aaf5b9c9571937, double arg1_m61aaf5b9c9571937, double arg2_m61aaf5b9c9571937) {
      return arg0_m61aaf5b9c9571937 * arg0_m61aaf5b9c9571937
         + arg1_m61aaf5b9c9571937 * arg1_m61aaf5b9c9571937
         + arg2_m61aaf5b9c9571937 * arg2_m61aaf5b9c9571937;
   }

   public static float approach(float arg0_mda7a25790b0c6c71, float arg1_mda7a25790b0c6c71, float arg2_mda7a25790b0c6c71) {
      arg2_mda7a25790b0c6c71 = abs(arg2_mda7a25790b0c6c71);
      return arg0_mda7a25790b0c6c71 < arg1_mda7a25790b0c6c71
         ? clamp(arg0_mda7a25790b0c6c71 + arg2_mda7a25790b0c6c71, arg0_mda7a25790b0c6c71, arg1_mda7a25790b0c6c71)
         : clamp(arg0_mda7a25790b0c6c71 - arg2_mda7a25790b0c6c71, arg1_mda7a25790b0c6c71, arg0_mda7a25790b0c6c71);
   }

   public static float clamp(float arg0_m2a1700415039bbf7, float arg1_m2a1700415039bbf7, float arg2_m2a1700415039bbf7) {
      return arg0_m2a1700415039bbf7 < arg1_m2a1700415039bbf7 ? arg1_m2a1700415039bbf7 : Math.min(arg0_m2a1700415039bbf7, arg2_m2a1700415039bbf7);
   }

   public static float rotLerp(float arg0_mfed964f5fc6788aa, float arg1_mfed964f5fc6788aa, float arg2_mfed964f5fc6788aa) {
      return arg1_mfed964f5fc6788aa + arg0_mfed964f5fc6788aa * wrapDegrees(arg2_mfed964f5fc6788aa - arg1_mfed964f5fc6788aa);
   }

   public static float inverseLerp(float arg0_m69026aa196ccab1d, float arg1_m69026aa196ccab1d, float arg2_m69026aa196ccab1d) {
      return (arg0_m69026aa196ccab1d - arg1_m69026aa196ccab1d) / (arg2_m69026aa196ccab1d - arg1_m69026aa196ccab1d);
   }

   public static double wrapDegrees(double arg0_m02cc95c370885e62) {
      double local2_1_m02cc95c370885e62 = arg0_m02cc95c370885e62 % 360.0;
      if (local2_1_m02cc95c370885e62 >= 180.0) {
         local2_1_m02cc95c370885e62 -= 360.0;
      }

      if (local2_1_m02cc95c370885e62 < -180.0) {
         local2_1_m02cc95c370885e62 += 360.0;
      }

      return local2_1_m02cc95c370885e62;
   }

   public static double absMax(double arg0_mb0d8b4f15cd6618e, double arg1_mb0d8b4f15cd6618e) {
      if (arg0_mb0d8b4f15cd6618e < 0.0) {
         arg0_mb0d8b4f15cd6618e = -arg0_mb0d8b4f15cd6618e;
      }

      if (arg1_mb0d8b4f15cd6618e < 0.0) {
         arg1_mb0d8b4f15cd6618e = -arg1_mb0d8b4f15cd6618e;
      }

      return Math.max(arg0_mb0d8b4f15cd6618e, arg1_mb0d8b4f15cd6618e);
   }

   public static int ceil(float arg0_mede8925a0e83826d) {
      int local1_1_mede8925a0e83826d = (int)arg0_mede8925a0e83826d;
      return arg0_mede8925a0e83826d > local1_1_mede8925a0e83826d ? local1_1_mede8925a0e83826d + 1 : local1_1_mede8925a0e83826d;
   }

   public static byte packDegrees(float arg0_m22f20d2389875511) {
      return (byte)floor(arg0_m22f20d2389875511 * 256.0F / 360.0F);
   }

   public static float clampedMap(
      float arg0_m2cca5a9553c3f8e4, float arg1_m2cca5a9553c3f8e4, float arg2_m2cca5a9553c3f8e4, float arg3_m2cca5a9553c3f8e4, float arg4_m2cca5a9553c3f8e4
   ) {
      return clampedLerp(arg3_m2cca5a9553c3f8e4, arg4_m2cca5a9553c3f8e4, inverseLerp(arg0_m2cca5a9553c3f8e4, arg1_m2cca5a9553c3f8e4, arg2_m2cca5a9553c3f8e4));
   }

   public static int floor(double arg0_ma73dfdc9a0c1fb93) {
      int local2_1_ma73dfdc9a0c1fb93 = (int)arg0_ma73dfdc9a0c1fb93;
      return arg0_ma73dfdc9a0c1fb93 < local2_1_ma73dfdc9a0c1fb93 ? local2_1_ma73dfdc9a0c1fb93 - 1 : local2_1_ma73dfdc9a0c1fb93;
   }

   static {
      for (int local0_0_mdee20ba78fde3c0d = 0; local0_0_mdee20ba78fde3c0d < 257; local0_0_mdee20ba78fde3c0d++) {
         double local1_1_mdee20ba78fde3c0d = local0_0_mdee20ba78fde3c0d / 256.0;
         double local3_2_mdee20ba78fde3c0d = Math.asin(local1_1_mdee20ba78fde3c0d);
         COS_TAB[local0_0_mdee20ba78fde3c0d] = Math.cos(local3_2_mdee20ba78fde3c0d);
         ASIN_TAB[local0_0_mdee20ba78fde3c0d] = local3_2_mdee20ba78fde3c0d;
      }
   }

   public static int murmurHash3Mixer(int arg0_med1101ff9112215e) {
      arg0_med1101ff9112215e ^= arg0_med1101ff9112215e >>> 16;
      arg0_med1101ff9112215e *= -2048144789;
      arg0_med1101ff9112215e ^= arg0_med1101ff9112215e >>> 13;
      arg0_med1101ff9112215e *= -1028477387;
      return arg0_med1101ff9112215e ^ arg0_med1101ff9112215e >>> 16;
   }

   public static int ceillog2(int arg0_ma845478aef6d3c4d) {
      arg0_ma845478aef6d3c4d = isPowerOfTwo(arg0_ma845478aef6d3c4d) ? arg0_ma845478aef6d3c4d : smallestEncompassingPowerOfTwo(arg0_ma845478aef6d3c4d);
      return MULTIPLY_DE_BRUIJN_BIT_POSITION[(int)(arg0_ma845478aef6d3c4d * 125613361L >> 27) & 31];
   }

   public static double square(double arg0_m0318de882d67b531) {
      return arg0_m0318de882d67b531 * arg0_m0318de882d67b531;
   }

   public static int hsvToArgb(float arg0_m446883d5dd99731e, float arg1_m446883d5dd99731e, float arg2_m446883d5dd99731e, int arg3_m446883d5dd99731e) {
      int local4_1_m446883d5dd99731e = (int)(arg0_m446883d5dd99731e * 6.0F) % 6;
      float local5_2_m446883d5dd99731e = arg0_m446883d5dd99731e * 6.0F - local4_1_m446883d5dd99731e;
      float local6_3_m446883d5dd99731e = arg2_m446883d5dd99731e * (1.0F - arg1_m446883d5dd99731e);
      float local7_4_m446883d5dd99731e = arg2_m446883d5dd99731e * (1.0F - local5_2_m446883d5dd99731e * arg1_m446883d5dd99731e);
      float local8_5_m446883d5dd99731e = arg2_m446883d5dd99731e * (1.0F - (1.0F - local5_2_m446883d5dd99731e) * arg1_m446883d5dd99731e);
      float local9_7_m446883d5dd99731e;
      float local10_8_m446883d5dd99731e;
      float local11_9_m446883d5dd99731e;
      switch (local4_1_m446883d5dd99731e) {
         case 0:
            local9_7_m446883d5dd99731e = arg2_m446883d5dd99731e;
            local10_8_m446883d5dd99731e = local8_5_m446883d5dd99731e;
            local11_9_m446883d5dd99731e = local6_3_m446883d5dd99731e;
            break;
         case 1:
            local9_7_m446883d5dd99731e = local7_4_m446883d5dd99731e;
            local10_8_m446883d5dd99731e = arg2_m446883d5dd99731e;
            local11_9_m446883d5dd99731e = local6_3_m446883d5dd99731e;
            break;
         case 2:
            local9_7_m446883d5dd99731e = local6_3_m446883d5dd99731e;
            local10_8_m446883d5dd99731e = arg2_m446883d5dd99731e;
            local11_9_m446883d5dd99731e = local8_5_m446883d5dd99731e;
            break;
         case 3:
            local9_7_m446883d5dd99731e = local6_3_m446883d5dd99731e;
            local10_8_m446883d5dd99731e = local7_4_m446883d5dd99731e;
            local11_9_m446883d5dd99731e = arg2_m446883d5dd99731e;
            break;
         case 4:
            local9_7_m446883d5dd99731e = local8_5_m446883d5dd99731e;
            local10_8_m446883d5dd99731e = local6_3_m446883d5dd99731e;
            local11_9_m446883d5dd99731e = arg2_m446883d5dd99731e;
            break;
         case 5:
            local9_7_m446883d5dd99731e = arg2_m446883d5dd99731e;
            local10_8_m446883d5dd99731e = local6_3_m446883d5dd99731e;
            local11_9_m446883d5dd99731e = local7_4_m446883d5dd99731e;
            break;
         default:
            throw new RuntimeException(
               "Something went wrong when converting from HSV to RGB. Input was "
                  + arg0_m446883d5dd99731e
                  + ", "
                  + arg1_m446883d5dd99731e
                  + ", "
                  + arg2_m446883d5dd99731e
            );
      }

      return ARGB.color(
         arg3_m446883d5dd99731e,
         clamp((int)(local9_7_m446883d5dd99731e * 255.0F), 0, 255),
         clamp((int)(local10_8_m446883d5dd99731e * 255.0F), 0, 255),
         clamp((int)(local11_9_m446883d5dd99731e * 255.0F), 0, 255)
      );
   }

   public static int mulAndTruncate(Fraction arg0_m0c2cb93c1fc042bd, int arg1_m0c2cb93c1fc042bd) {
      return arg0_m0c2cb93c1fc042bd.getNumerator() * arg1_m0c2cb93c1fc042bd / arg0_m0c2cb93c1fc042bd.getDenominator();
   }

   public static float abs(float arg0_m70741ad0040f837a) {
      return Math.abs(arg0_m70741ad0040f837a);
   }

   public static float rotateIfNecessary(float arg0_m8e1706a522840f83, float arg1_m8e1706a522840f83, float arg2_m8e1706a522840f83) {
      float local3_1_m8e1706a522840f83 = degreesDifference(arg0_m8e1706a522840f83, arg1_m8e1706a522840f83);
      float local4_2_m8e1706a522840f83 = clamp(local3_1_m8e1706a522840f83, -arg2_m8e1706a522840f83, arg2_m8e1706a522840f83);
      return arg1_m8e1706a522840f83 - local4_2_m8e1706a522840f83;
   }

   public static int smallestEncompassingPowerOfTwo(int arg0_m8598a95734e689b7) {
      int local1_1_m8598a95734e689b7 = arg0_m8598a95734e689b7 - 1;
      local1_1_m8598a95734e689b7 |= local1_1_m8598a95734e689b7 >> 1;
      local1_1_m8598a95734e689b7 |= local1_1_m8598a95734e689b7 >> 2;
      local1_1_m8598a95734e689b7 |= local1_1_m8598a95734e689b7 >> 4;
      local1_1_m8598a95734e689b7 |= local1_1_m8598a95734e689b7 >> 8;
      local1_1_m8598a95734e689b7 |= local1_1_m8598a95734e689b7 >> 16;
      return local1_1_m8598a95734e689b7 + 1;
   }

   @Deprecated
   public static long getSeed(int arg0_mdbe483d338c51302, int arg1_mdbe483d338c51302, int arg2_mdbe483d338c51302) {
      long local3_1_mdbe483d338c51302 = arg0_mdbe483d338c51302 * 3129871 ^ arg2_mdbe483d338c51302 * 116129781L ^ arg1_mdbe483d338c51302;
      local3_1_mdbe483d338c51302 = local3_1_mdbe483d338c51302 * local3_1_mdbe483d338c51302 * 42317861L + local3_1_mdbe483d338c51302 * 11L;
      return local3_1_mdbe483d338c51302 >> 16;
   }

   public static double length(double arg0_mafc1dd498544eca6, double arg1_mafc1dd498544eca6) {
      return Math.sqrt(lengthSquared(arg0_mafc1dd498544eca6, arg1_mafc1dd498544eca6));
   }

   public static double atan2(double arg0_mb3520ec78e275861, double arg1_mb3520ec78e275861) {
      double local4_1_mb3520ec78e275861 = arg1_mb3520ec78e275861 * arg1_mb3520ec78e275861 + arg0_mb3520ec78e275861 * arg0_mb3520ec78e275861;
      if (Double.isNaN(local4_1_mb3520ec78e275861)) {
         return Double.NaN;
      }

      boolean local6_5_mb3520ec78e275861 = arg0_mb3520ec78e275861 < 0.0;
      if (local6_5_mb3520ec78e275861) {
         arg0_mb3520ec78e275861 = -arg0_mb3520ec78e275861;
      }

      boolean local7_9_mb3520ec78e275861 = arg1_mb3520ec78e275861 < 0.0;
      if (local7_9_mb3520ec78e275861) {
         arg1_mb3520ec78e275861 = -arg1_mb3520ec78e275861;
      }

      boolean local8_13_mb3520ec78e275861 = arg0_mb3520ec78e275861 > arg1_mb3520ec78e275861;
      if (local8_13_mb3520ec78e275861) {
         double local9_14_mb3520ec78e275861 = arg1_mb3520ec78e275861;
         arg1_mb3520ec78e275861 = arg0_mb3520ec78e275861;
         arg0_mb3520ec78e275861 = local9_14_mb3520ec78e275861;
      }

      double local9_16_mb3520ec78e275861 = fastInvSqrt(local4_1_mb3520ec78e275861);
      arg1_mb3520ec78e275861 *= local9_16_mb3520ec78e275861;
      arg0_mb3520ec78e275861 *= local9_16_mb3520ec78e275861;
      double local11_17_mb3520ec78e275861 = FRAC_BIAS + arg0_mb3520ec78e275861;
      int local13_18_mb3520ec78e275861 = (int)Double.doubleToRawLongBits(local11_17_mb3520ec78e275861);
      double local14_19_mb3520ec78e275861 = ASIN_TAB[local13_18_mb3520ec78e275861];
      double local16_20_mb3520ec78e275861 = COS_TAB[local13_18_mb3520ec78e275861];
      double local18_21_mb3520ec78e275861 = local11_17_mb3520ec78e275861 - FRAC_BIAS;
      double local20_22_mb3520ec78e275861 = arg0_mb3520ec78e275861 * local16_20_mb3520ec78e275861 - arg1_mb3520ec78e275861 * local18_21_mb3520ec78e275861;
      double local22_23_mb3520ec78e275861 = (6.0 + local20_22_mb3520ec78e275861 * local20_22_mb3520ec78e275861)
         * local20_22_mb3520ec78e275861
         * 0.16666666666666666;
      double local24_24_mb3520ec78e275861 = local14_19_mb3520ec78e275861 + local22_23_mb3520ec78e275861;
      if (local8_13_mb3520ec78e275861) {
         local24_24_mb3520ec78e275861 = (Math.PI / 2) - local24_24_mb3520ec78e275861;
      }

      if (local7_9_mb3520ec78e275861) {
         local24_24_mb3520ec78e275861 = Math.PI - local24_24_mb3520ec78e275861;
      }

      if (local6_5_mb3520ec78e275861) {
         local24_24_mb3520ec78e275861 = -local24_24_mb3520ec78e275861;
      }

      return local24_24_mb3520ec78e275861;
   }

   public static int nextInt(RandomSource arg0_m1f45a39b6257c892, int arg1_m1f45a39b6257c892, int arg2_m1f45a39b6257c892) {
      return arg1_m1f45a39b6257c892 >= arg2_m1f45a39b6257c892
         ? arg1_m1f45a39b6257c892
         : arg0_m1f45a39b6257c892.nextInt(arg2_m1f45a39b6257c892 - arg1_m1f45a39b6257c892 + 1) + arg1_m1f45a39b6257c892;
   }
}
