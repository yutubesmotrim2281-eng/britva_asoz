package baritone.utils;

public final class BaritoneMath {
   private static final double FLOOR_DOUBLE_D = 1.0737418E9F;
   private static final int FLOOR_DOUBLE_I = 1073741824;

   private BaritoneMath() {
   }

   public static int fastFloor(double arg0_m49e66125817c58b9) {
      return (int)(arg0_m49e66125817c58b9 + 1.0737418E9F) - 1073741824;
   }

   public static int fastCeil(double arg0_m0a1eeee6b66d0114) {
      return 1073741824 - (int)(1.0737418E9F - arg0_m0a1eeee6b66d0114);
   }
}
