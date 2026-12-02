package net.minecraft.world.level;

public class GrassColor {
   private static int[] pixels = new int[65536];

   public static int getDefaultColor() {
      return get(0.5, 1.0);
   }

   public static int get(double arg0_m8850c2478db86aed, double arg1_m8850c2478db86aed) {
      arg1_m8850c2478db86aed *= arg0_m8850c2478db86aed;
      int local4_1_m8850c2478db86aed = (int)((1.0 - arg0_m8850c2478db86aed) * 255.0);
      int local5_2_m8850c2478db86aed = (int)((1.0 - arg1_m8850c2478db86aed) * 255.0);
      int local6_3_m8850c2478db86aed = local5_2_m8850c2478db86aed << 8 | local4_1_m8850c2478db86aed;
      return local6_3_m8850c2478db86aed >= pixels.length ? -65281 : pixels[local6_3_m8850c2478db86aed];
   }

   public static void init(int[] arg0_me2effabdec8c3b40) {
      pixels = arg0_me2effabdec8c3b40;
   }
}
