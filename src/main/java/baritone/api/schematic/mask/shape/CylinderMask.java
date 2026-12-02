package baritone.api.schematic.mask.shape;

import baritone.api.schematic.mask.AbstractMask;
import baritone.api.schematic.mask.StaticMask;
import net.minecraft.core.Direction;

public final class CylinderMask extends AbstractMask implements StaticMask {
   private final double centerA;
   private final double centerB;
   private final double radiusSqA;
   private final double radiusSqB;
   private final boolean filled;
   private final Direction.Axis alignment;

   public CylinderMask(
      int arg0_mf1337e93ac7853d0, int arg1_mf1337e93ac7853d0, int arg2_mf1337e93ac7853d0, boolean arg3_mf1337e93ac7853d0, Direction.Axis arg4_mf1337e93ac7853d0
   ) {
      super(arg0_mf1337e93ac7853d0, arg1_mf1337e93ac7853d0, arg2_mf1337e93ac7853d0);
      this.centerA = getA(arg0_mf1337e93ac7853d0, arg1_mf1337e93ac7853d0, arg4_mf1337e93ac7853d0) / 2.0;
      this.centerB = getB(arg1_mf1337e93ac7853d0, arg2_mf1337e93ac7853d0, arg4_mf1337e93ac7853d0) / 2.0;
      this.radiusSqA = (this.centerA - 1.0) * (this.centerA - 1.0);
      this.radiusSqB = (this.centerB - 1.0) * (this.centerB - 1.0);
      this.filled = arg3_mf1337e93ac7853d0;
      this.alignment = arg4_mf1337e93ac7853d0;
   }

   private boolean outside(double arg0_m0af16d34faefdd2f, double arg1_m0af16d34faefdd2f) {
      return arg0_m0af16d34faefdd2f * arg0_m0af16d34faefdd2f / this.radiusSqA + arg1_m0af16d34faefdd2f * arg1_m0af16d34faefdd2f / this.radiusSqB > 1.0;
   }

   private static int getB(int arg0_m0ce02b70f76db14a, int arg1_m0ce02b70f76db14a, Direction.Axis arg2_m0ce02b70f76db14a) {
      return arg2_m0ce02b70f76db14a == Direction.Axis.Z ? arg0_m0ce02b70f76db14a : arg1_m0ce02b70f76db14a;
   }

   @Override
   public boolean partOfMask(int arg0_m7498ee48daf1fb3a, int arg1_m7498ee48daf1fb3a, int arg2_m7498ee48daf1fb3a) {
      double local4_1_m7498ee48daf1fb3a = Math.abs(getA(arg0_m7498ee48daf1fb3a, arg1_m7498ee48daf1fb3a, this.alignment) + 0.5 - this.centerA);
      double local6_2_m7498ee48daf1fb3a = Math.abs(getB(arg1_m7498ee48daf1fb3a, arg2_m7498ee48daf1fb3a, this.alignment) + 0.5 - this.centerB);
      return this.outside(local4_1_m7498ee48daf1fb3a, local6_2_m7498ee48daf1fb3a)
         ? false
         : this.filled
            || this.outside(local4_1_m7498ee48daf1fb3a + 1.0, local6_2_m7498ee48daf1fb3a)
            || this.outside(local4_1_m7498ee48daf1fb3a, local6_2_m7498ee48daf1fb3a + 1.0);
   }

   private static int getA(int arg0_mf1b9a728d366c6dc, int arg1_mf1b9a728d366c6dc, Direction.Axis arg2_mf1b9a728d366c6dc) {
      return arg2_mf1b9a728d366c6dc == Direction.Axis.X ? arg1_mf1b9a728d366c6dc : arg0_mf1b9a728d366c6dc;
   }
}
