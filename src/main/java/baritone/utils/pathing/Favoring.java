package baritone.utils.pathing;

import baritone.Baritone;
import baritone.api.pathing.calc.IPath;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.IPlayerContext;
import baritone.pathing.movement.CalculationContext;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;

public final class Favoring {
   private final Long2DoubleOpenHashMap favorings = new Long2DoubleOpenHashMap();

   public double calculate(long arg0_m0af55607f4d46003) {
      return this.favorings.get(arg0_m0af55607f4d46003);
   }

   public boolean isEmpty() {
      return this.favorings.isEmpty();
   }

   public Favoring(IPlayerContext arg0_me08b7e97e21981b8, IPath arg1_me08b7e97e21981b8, CalculationContext arg2_me08b7e97e21981b8) {
      this(arg1_me08b7e97e21981b8, arg2_me08b7e97e21981b8);

      for (Avoidance local5_2_me08b7e97e21981b8 : Avoidance.create(arg0_me08b7e97e21981b8)) {
         local5_2_me08b7e97e21981b8.applySpherical(this.favorings);
      }

      if (arg2_me08b7e97e21981b8.getBaritone() instanceof Baritone local4_5_me08b7e97e21981b8) {
         for (Avoidance local6_7_me08b7e97e21981b8 : local4_5_me08b7e97e21981b8.getThreatAvoidances()) {
            local6_7_me08b7e97e21981b8.applySpherical(this.favorings);
         }
      }

      Helper.HELPER.logDebug("Favoring size: " + this.favorings.size());
   }

   public Favoring(IPath arg0_m242b9c2f7029c98f, CalculationContext arg1_m242b9c2f7029c98f) {
      this.favorings.defaultReturnValue(1.0);
      double local3_1_m242b9c2f7029c98f = arg1_m242b9c2f7029c98f.backtrackCostFavoringCoefficient;
      if (local3_1_m242b9c2f7029c98f != 1.0 && arg0_m242b9c2f7029c98f != null) {
         arg0_m242b9c2f7029c98f.positions()
            .forEach(arg1_m9626153d866cdb9e -> this.favorings.put(BetterBlockPos.longHash(arg1_m9626153d866cdb9e), local3_1_m242b9c2f7029c98f));
      }
   }
}
