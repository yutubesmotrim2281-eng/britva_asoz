package net.minecraft.util;

public class SmoothDouble {
   private double targetValue;
   private double remainingValue;
   private double lastAmount;

   public double getNewDeltaValue(double arg0_m8c174bd3d52219e4, double arg1_m8c174bd3d52219e4) {
      this.targetValue += arg0_m8c174bd3d52219e4;
      double local5_1_m8c174bd3d52219e4 = this.targetValue - this.remainingValue;
      double local7_2_m8c174bd3d52219e4 = Mth.lerp(0.5, this.lastAmount, local5_1_m8c174bd3d52219e4);
      double local9_3_m8c174bd3d52219e4 = Math.signum(local5_1_m8c174bd3d52219e4);
      if (local9_3_m8c174bd3d52219e4 * local5_1_m8c174bd3d52219e4 > local9_3_m8c174bd3d52219e4 * this.lastAmount) {
         local5_1_m8c174bd3d52219e4 = local7_2_m8c174bd3d52219e4;
      }

      this.lastAmount = local7_2_m8c174bd3d52219e4;
      this.remainingValue += local5_1_m8c174bd3d52219e4 * arg1_m8c174bd3d52219e4;
      return local5_1_m8c174bd3d52219e4 * arg1_m8c174bd3d52219e4;
   }

   public void reset() {
      this.targetValue = 0.0;
      this.remainingValue = 0.0;
      this.lastAmount = 0.0;
   }
}
