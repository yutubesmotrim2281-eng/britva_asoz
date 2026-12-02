package baritone.api.schematic.mask.shape;

import baritone.api.schematic.mask.AbstractMask;
import baritone.api.schematic.mask.StaticMask;

public final class SphereMask extends AbstractMask implements StaticMask {
   private final double centerX;
   private final double centerY;
   private final double centerZ;
   private final double radiusSqX;
   private final double radiusSqY;
   private final double radiusSqZ;
   private final boolean filled;

   @Override
   public boolean partOfMask(int arg0_md18f0e0fe9a18521, int arg1_md18f0e0fe9a18521, int arg2_md18f0e0fe9a18521) {
      double local4_1_md18f0e0fe9a18521 = Math.abs(arg0_md18f0e0fe9a18521 + 0.5 - this.centerX);
      double local6_2_md18f0e0fe9a18521 = Math.abs(arg1_md18f0e0fe9a18521 + 0.5 - this.centerY);
      double local8_3_md18f0e0fe9a18521 = Math.abs(arg2_md18f0e0fe9a18521 + 0.5 - this.centerZ);
      return this.outside(local4_1_md18f0e0fe9a18521, local6_2_md18f0e0fe9a18521, local8_3_md18f0e0fe9a18521)
         ? false
         : this.filled
            || this.outside(local4_1_md18f0e0fe9a18521 + 1.0, local6_2_md18f0e0fe9a18521, local8_3_md18f0e0fe9a18521)
            || this.outside(local4_1_md18f0e0fe9a18521, local6_2_md18f0e0fe9a18521 + 1.0, local8_3_md18f0e0fe9a18521)
            || this.outside(local4_1_md18f0e0fe9a18521, local6_2_md18f0e0fe9a18521, local8_3_md18f0e0fe9a18521 + 1.0);
   }

   private boolean outside(double arg0_ma9c48735ef0671f2, double arg1_ma9c48735ef0671f2, double arg2_ma9c48735ef0671f2) {
      return arg0_ma9c48735ef0671f2 * arg0_ma9c48735ef0671f2 / this.radiusSqX
            + arg1_ma9c48735ef0671f2 * arg1_ma9c48735ef0671f2 / this.radiusSqY
            + arg2_ma9c48735ef0671f2 * arg2_ma9c48735ef0671f2 / this.radiusSqZ
         > 1.0;
   }

   public SphereMask(int arg0_m546dceb5e77de146, int arg1_m546dceb5e77de146, int arg2_m546dceb5e77de146, boolean arg3_m546dceb5e77de146) {
      super(arg0_m546dceb5e77de146, arg1_m546dceb5e77de146, arg2_m546dceb5e77de146);
      this.centerX = arg0_m546dceb5e77de146 / 2.0;
      this.centerY = arg1_m546dceb5e77de146 / 2.0;
      this.centerZ = arg2_m546dceb5e77de146 / 2.0;
      this.radiusSqX = this.centerX * this.centerX;
      this.radiusSqY = this.centerY * this.centerY;
      this.radiusSqZ = this.centerZ * this.centerZ;
      this.filled = arg3_m546dceb5e77de146;
   }
}
