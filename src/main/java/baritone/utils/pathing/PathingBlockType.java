package baritone.utils.pathing;

public enum PathingBlockType {
   AIR(0),
   WATER(1),
   AVOID(2),
   SOLID(3);

   private final boolean[] bits;

   PathingBlockType(int arg2_m706a9702fe9f2801) {
      this.bits = new boolean[]{(arg2_m706a9702fe9f2801 & 2) != 0, (arg2_m706a9702fe9f2801 & 1) != 0};
   }

   public final boolean[] getBits() {
      return this.bits;
   }

   public static PathingBlockType fromBits(boolean arg0_m85acac51de797a3a, boolean arg1_m85acac51de797a3a) {
      return arg0_m85acac51de797a3a ? (arg1_m85acac51de797a3a ? SOLID : AVOID) : (arg1_m85acac51de797a3a ? WATER : AIR);
   }
}
