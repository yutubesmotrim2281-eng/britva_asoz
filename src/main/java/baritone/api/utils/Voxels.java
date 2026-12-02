package baritone.api.utils;

public interface Voxels {
   default double collide(
      int arg0_mb7e4971972d88096,
      double arg1_mb7e4971972d88096,
      double arg2_mb7e4971972d88096,
      double arg3_mb7e4971972d88096,
      double arg4_mb7e4971972d88096,
      double arg5_mb7e4971972d88096,
      double arg6_mb7e4971972d88096,
      double arg7_mb7e4971972d88096
   ) {
      double local16_3_mb7e4971972d88096 = arg0_mb7e4971972d88096 == 0 ? arg7_mb7e4971972d88096 : 0.0;
      double local18_6_mb7e4971972d88096 = arg0_mb7e4971972d88096 == 1 ? arg7_mb7e4971972d88096 : 0.0;
      double local20_9_mb7e4971972d88096 = arg0_mb7e4971972d88096 == 2 ? arg7_mb7e4971972d88096 : 0.0;
      if (arg7_mb7e4971972d88096 != 0.0
         && !this.boxFree(
            arg1_mb7e4971972d88096 + local16_3_mb7e4971972d88096,
            arg2_mb7e4971972d88096 + local18_6_mb7e4971972d88096,
            arg3_mb7e4971972d88096 + local20_9_mb7e4971972d88096,
            arg4_mb7e4971972d88096 + local16_3_mb7e4971972d88096,
            arg5_mb7e4971972d88096 + local18_6_mb7e4971972d88096,
            arg6_mb7e4971972d88096 + local20_9_mb7e4971972d88096
         )) {
         double local22_12_mb7e4971972d88096 = 0.0;
         double local24_13_mb7e4971972d88096 = 1.0;

         for (int local26_14_mb7e4971972d88096 = 0; local26_14_mb7e4971972d88096 < 18; local26_14_mb7e4971972d88096++) {
            double local27_15_mb7e4971972d88096 = (local22_12_mb7e4971972d88096 + local24_13_mb7e4971972d88096) * 0.5;
            double local29_16_mb7e4971972d88096 = arg7_mb7e4971972d88096 * local27_15_mb7e4971972d88096;
            double local31_19_mb7e4971972d88096 = arg0_mb7e4971972d88096 == 0 ? local29_16_mb7e4971972d88096 : 0.0;
            double local33_22_mb7e4971972d88096 = arg0_mb7e4971972d88096 == 1 ? local29_16_mb7e4971972d88096 : 0.0;
            double local35_25_mb7e4971972d88096 = arg0_mb7e4971972d88096 == 2 ? local29_16_mb7e4971972d88096 : 0.0;
            if (this.boxFree(
               arg1_mb7e4971972d88096 + local31_19_mb7e4971972d88096,
               arg2_mb7e4971972d88096 + local33_22_mb7e4971972d88096,
               arg3_mb7e4971972d88096 + local35_25_mb7e4971972d88096,
               arg4_mb7e4971972d88096 + local31_19_mb7e4971972d88096,
               arg5_mb7e4971972d88096 + local33_22_mb7e4971972d88096,
               arg6_mb7e4971972d88096 + local35_25_mb7e4971972d88096
            )) {
               local22_12_mb7e4971972d88096 = local27_15_mb7e4971972d88096;
            } else {
               local24_13_mb7e4971972d88096 = local27_15_mb7e4971972d88096;
            }
         }

         return arg7_mb7e4971972d88096 * local22_12_mb7e4971972d88096;
      } else {
         return arg7_mb7e4971972d88096;
      }
   }

   boolean solid(int var1, int var2, int var3);

   boolean fluid(int var1, int var2, int var3);

   boolean boxFree(double var1, double var3, double var5, double var7, double var9, double var11);

   default double friction(int arg0_m27b079fcacf17317, int arg1_m27b079fcacf17317, int arg2_m27b079fcacf17317) {
      return 0.6;
   }
}
