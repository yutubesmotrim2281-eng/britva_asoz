package net.minecraft.world.level.levelgen.synth;

import java.util.Locale;

public class NoiseUtils {
   public static void parityNoiseOctaveConfigString(
      StringBuilder arg0_mf3c25231f54d121b,
      double arg1_mf3c25231f54d121b,
      double arg2_mf3c25231f54d121b,
      double arg3_mf3c25231f54d121b,
      byte[] arg4_mf3c25231f54d121b
   ) {
      arg0_mf3c25231f54d121b.append(
         String.format(
            Locale.ROOT,
            "xo=%.3f, yo=%.3f, zo=%.3f, p0=%d, p255=%d",
            (float)arg1_mf3c25231f54d121b,
            (float)arg2_mf3c25231f54d121b,
            (float)arg3_mf3c25231f54d121b,
            arg4_mf3c25231f54d121b[0],
            arg4_mf3c25231f54d121b[255]
         )
      );
   }

   public static double biasTowardsExtreme(double arg0_m0bfcca8d02daac40, double arg1_m0bfcca8d02daac40) {
      return arg0_m0bfcca8d02daac40 + Math.sin(Math.PI * arg0_m0bfcca8d02daac40) * arg1_m0bfcca8d02daac40 / Math.PI;
   }

   public static void parityNoiseOctaveConfigString(
      StringBuilder arg0_mbd7664886dc00699,
      double arg1_mbd7664886dc00699,
      double arg2_mbd7664886dc00699,
      double arg3_mbd7664886dc00699,
      int[] arg4_mbd7664886dc00699
   ) {
      arg0_mbd7664886dc00699.append(
         String.format(
            Locale.ROOT,
            "xo=%.3f, yo=%.3f, zo=%.3f, p0=%d, p255=%d",
            (float)arg1_mbd7664886dc00699,
            (float)arg2_mbd7664886dc00699,
            (float)arg3_mbd7664886dc00699,
            arg4_mbd7664886dc00699[0],
            arg4_mbd7664886dc00699[255]
         )
      );
   }
}
