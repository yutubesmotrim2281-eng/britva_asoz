package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.BlockPos;

public class PotentialCalculator {
   private final List<PotentialCalculator.PointCharge> charges = Lists.newArrayList();

   public double getPotentialEnergyChange(BlockPos arg0_mfd7ec635e9d449f0, double arg1_mfd7ec635e9d449f0) {
      if (arg1_mfd7ec635e9d449f0 == 0.0) {
         return 0.0;
      }

      double local4_2_mfd7ec635e9d449f0 = 0.0;

      for (PotentialCalculator.PointCharge local7_4_mfd7ec635e9d449f0 : this.charges) {
         local4_2_mfd7ec635e9d449f0 += local7_4_mfd7ec635e9d449f0.getPotentialChange(arg0_mfd7ec635e9d449f0);
      }

      return local4_2_mfd7ec635e9d449f0 * arg1_mfd7ec635e9d449f0;
   }

   public void addCharge(BlockPos arg0_me1d9b6efadae9375, double arg1_me1d9b6efadae9375) {
      if (arg1_me1d9b6efadae9375 != 0.0) {
         this.charges.add(new PotentialCalculator.PointCharge(arg0_me1d9b6efadae9375, arg1_me1d9b6efadae9375));
      }
   }

   static class PointCharge {
      private final BlockPos pos;
      private final double charge;

      public double getPotentialChange(BlockPos arg0_m0b82f6027292d960) {
         double local2_1_m0b82f6027292d960 = this.pos.distSqr(arg0_m0b82f6027292d960);
         return local2_1_m0b82f6027292d960 == 0.0 ? Double.POSITIVE_INFINITY : this.charge / Math.sqrt(local2_1_m0b82f6027292d960);
      }

      public PointCharge(BlockPos arg0_m65991d6585723063, double arg1_m65991d6585723063) {
         this.pos = arg0_m65991d6585723063;
         this.charge = arg1_m65991d6585723063;
      }
   }
}
