package net.minecraft.world.level;

public class FoliageColor {
   public static final int FOLIAGE_EVERGREEN = -10380959;
   public static final int FOLIAGE_BIRCH = -8345771;
   public static final int FOLIAGE_DEFAULT = -12012264;
   public static final int FOLIAGE_MANGROVE = -7158200;
   private static int[] pixels = new int[65536];

   public static void init(int[] arg0_m19fc5f5c52f72f88) {
      pixels = arg0_m19fc5f5c52f72f88;
   }

   public static int get(double arg0_m5c1e189bdcf01f71, double arg1_m5c1e189bdcf01f71) {
      arg1_m5c1e189bdcf01f71 *= arg0_m5c1e189bdcf01f71;
      int local4_1_m5c1e189bdcf01f71 = (int)((1.0 - arg0_m5c1e189bdcf01f71) * 255.0);
      int local5_2_m5c1e189bdcf01f71 = (int)((1.0 - arg1_m5c1e189bdcf01f71) * 255.0);
      int local6_3_m5c1e189bdcf01f71 = local5_2_m5c1e189bdcf01f71 << 8 | local4_1_m5c1e189bdcf01f71;
      return local6_3_m5c1e189bdcf01f71 >= pixels.length ? -12012264 : pixels[local6_3_m5c1e189bdcf01f71];
   }
}
