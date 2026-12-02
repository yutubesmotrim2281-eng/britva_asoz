package baritone.api.pathing.goals;

import baritone.api.BaritoneAPI;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class GoalXZ implements Goal {
   private static final double SQRT_2 = Math.sqrt(2.0);
   private final int x;
   private final int z;

   public int getZ() {
      return this.z;
   }

   @Override
   public boolean isInGoal(int arg0_m711899855113401a, int arg1_m711899855113401a, int arg2_m711899855113401a) {
      return arg0_m711899855113401a == this.x && arg2_m711899855113401a == this.z;
   }

   @Override
   public double heuristic(int arg0_m42dead865ea4de01, int arg1_m42dead865ea4de01, int arg2_m42dead865ea4de01) {
      int local4_1_m42dead865ea4de01 = arg0_m42dead865ea4de01 - this.x;
      int local5_2_m42dead865ea4de01 = arg2_m42dead865ea4de01 - this.z;
      return calculate(local4_1_m42dead865ea4de01, local5_2_m42dead865ea4de01);
   }

   public GoalXZ(BetterBlockPos arg0_m0a318887b22c7687) {
      this.x = arg0_m0a318887b22c7687.x;
      this.z = arg0_m0a318887b22c7687.z;
   }

   public GoalXZ(int arg0_mcd744b7087154645, int arg1_mcd744b7087154645) {
      this.x = arg0_mcd744b7087154645;
      this.z = arg1_mcd744b7087154645;
   }

   public static GoalXZ fromDirection(Vec3 arg0_meb98a2a1a338cdff, float arg1_meb98a2a1a338cdff, double arg2_meb98a2a1a338cdff) {
      float local4_1_meb98a2a1a338cdff = (float)Math.toRadians(arg1_meb98a2a1a338cdff);
      double local5_2_meb98a2a1a338cdff = arg0_meb98a2a1a338cdff.x - Mth.sin(local4_1_meb98a2a1a338cdff) * arg2_meb98a2a1a338cdff;
      double local7_3_meb98a2a1a338cdff = arg0_meb98a2a1a338cdff.z + Mth.cos(local4_1_meb98a2a1a338cdff) * arg2_meb98a2a1a338cdff;
      return new GoalXZ(Mth.floor(local5_2_meb98a2a1a338cdff), Mth.floor(local7_3_meb98a2a1a338cdff));
   }

   @Override
   public String toString() {
      return String.format("GoalXZ{x=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.z));
   }

   @Override
   public int hashCode() {
      int local1_1_me01d30ebfbc907aa = 1791873246;
      local1_1_me01d30ebfbc907aa = local1_1_me01d30ebfbc907aa * 222601791 + this.x;
      return local1_1_me01d30ebfbc907aa * -1331679453 + this.z;
   }

   public static double calculate(double arg0_md53702b403fac2d5, double arg1_md53702b403fac2d5) {
      double local4_1_md53702b403fac2d5 = Math.abs(arg0_md53702b403fac2d5);
      double local6_2_md53702b403fac2d5 = Math.abs(arg1_md53702b403fac2d5);
      double local8_3_md53702b403fac2d5;
      double local10_4_md53702b403fac2d5;
      if (local4_1_md53702b403fac2d5 < local6_2_md53702b403fac2d5) {
         local8_3_md53702b403fac2d5 = local6_2_md53702b403fac2d5 - local4_1_md53702b403fac2d5;
         local10_4_md53702b403fac2d5 = local4_1_md53702b403fac2d5;
      } else {
         local8_3_md53702b403fac2d5 = local4_1_md53702b403fac2d5 - local6_2_md53702b403fac2d5;
         local10_4_md53702b403fac2d5 = local6_2_md53702b403fac2d5;
      }

      local10_4_md53702b403fac2d5 *= SQRT_2;
      return (local10_4_md53702b403fac2d5 + local8_3_md53702b403fac2d5) * BaritoneAPI.getSettings().costHeuristic.value;
   }

   public int getX() {
      return this.x;
   }

   @Override
   public boolean equals(Object arg0_m7fc1bb35a58a2d61) {
      if (this == arg0_m7fc1bb35a58a2d61) {
         return true;
      } else if (arg0_m7fc1bb35a58a2d61 != null && this.getClass() == arg0_m7fc1bb35a58a2d61.getClass()) {
         GoalXZ local2_4_m7fc1bb35a58a2d61 = (GoalXZ)arg0_m7fc1bb35a58a2d61;
         return this.x == local2_4_m7fc1bb35a58a2d61.x && this.z == local2_4_m7fc1bb35a58a2d61.z;
      } else {
         return false;
      }
   }
}
