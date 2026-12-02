package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MipmapGenerator {
   private static final int ALPHA_CUTOUT_CUTOFF = 96;
   private static final float[] POW22 = Util.make(new float[256], arg0_m459e5d7d63029e4f -> {
      for (int local1_1_m459e5d7d63029e4f = 0; local1_1_m459e5d7d63029e4f < arg0_m459e5d7d63029e4f.length; local1_1_m459e5d7d63029e4f++) {
         arg0_m459e5d7d63029e4f[local1_1_m459e5d7d63029e4f] = (float)Math.pow(local1_1_m459e5d7d63029e4f / 255.0F, 2.2);
      }
   });

   public static NativeImage[] generateMipLevels(NativeImage[] arg0_m8dae3e073231dfc3, int arg1_m8dae3e073231dfc3) {
      if (arg1_m8dae3e073231dfc3 + 1 <= arg0_m8dae3e073231dfc3.length) {
         return arg0_m8dae3e073231dfc3;
      }

      NativeImage[] local2_2_m8dae3e073231dfc3 = new NativeImage[arg1_m8dae3e073231dfc3 + 1];
      local2_2_m8dae3e073231dfc3[0] = arg0_m8dae3e073231dfc3[0];
      boolean local3_3_m8dae3e073231dfc3 = hasTransparentPixel(local2_2_m8dae3e073231dfc3[0]);

      for (int local4_4_m8dae3e073231dfc3 = 1; local4_4_m8dae3e073231dfc3 <= arg1_m8dae3e073231dfc3; local4_4_m8dae3e073231dfc3++) {
         if (local4_4_m8dae3e073231dfc3 < arg0_m8dae3e073231dfc3.length) {
            local2_2_m8dae3e073231dfc3[local4_4_m8dae3e073231dfc3] = arg0_m8dae3e073231dfc3[local4_4_m8dae3e073231dfc3];
         } else {
            NativeImage local5_6_m8dae3e073231dfc3 = local2_2_m8dae3e073231dfc3[local4_4_m8dae3e073231dfc3 - 1];
            NativeImage local6_7_m8dae3e073231dfc3 = new NativeImage(
               local5_6_m8dae3e073231dfc3.getWidth() >> 1, local5_6_m8dae3e073231dfc3.getHeight() >> 1, false
            );
            int local7_8_m8dae3e073231dfc3 = local6_7_m8dae3e073231dfc3.getWidth();
            int local8_9_m8dae3e073231dfc3 = local6_7_m8dae3e073231dfc3.getHeight();

            for (int local9_10_m8dae3e073231dfc3 = 0; local9_10_m8dae3e073231dfc3 < local7_8_m8dae3e073231dfc3; local9_10_m8dae3e073231dfc3++) {
               for (int local10_11_m8dae3e073231dfc3 = 0; local10_11_m8dae3e073231dfc3 < local8_9_m8dae3e073231dfc3; local10_11_m8dae3e073231dfc3++) {
                  local6_7_m8dae3e073231dfc3.setPixel(
                     local9_10_m8dae3e073231dfc3,
                     local10_11_m8dae3e073231dfc3,
                     alphaBlend(
                        local5_6_m8dae3e073231dfc3.getPixel(local9_10_m8dae3e073231dfc3 * 2 + 0, local10_11_m8dae3e073231dfc3 * 2 + 0),
                        local5_6_m8dae3e073231dfc3.getPixel(local9_10_m8dae3e073231dfc3 * 2 + 1, local10_11_m8dae3e073231dfc3 * 2 + 0),
                        local5_6_m8dae3e073231dfc3.getPixel(local9_10_m8dae3e073231dfc3 * 2 + 0, local10_11_m8dae3e073231dfc3 * 2 + 1),
                        local5_6_m8dae3e073231dfc3.getPixel(local9_10_m8dae3e073231dfc3 * 2 + 1, local10_11_m8dae3e073231dfc3 * 2 + 1),
                        local3_3_m8dae3e073231dfc3
                     )
                  );
               }
            }

            local2_2_m8dae3e073231dfc3[local4_4_m8dae3e073231dfc3] = local6_7_m8dae3e073231dfc3;
         }
      }

      return local2_2_m8dae3e073231dfc3;
   }

   private static int alphaBlend(
      int arg0_m9df20290f86eb888, int arg1_m9df20290f86eb888, int arg2_m9df20290f86eb888, int arg3_m9df20290f86eb888, boolean arg4_m9df20290f86eb888
   ) {
      if (arg4_m9df20290f86eb888) {
         float local5_1_m9df20290f86eb888 = 0.0F;
         float local6_2_m9df20290f86eb888 = 0.0F;
         float local7_3_m9df20290f86eb888 = 0.0F;
         float local8_4_m9df20290f86eb888 = 0.0F;
         if (arg0_m9df20290f86eb888 >> 24 != 0) {
            local5_1_m9df20290f86eb888 += getPow22(arg0_m9df20290f86eb888 >> 24);
            local6_2_m9df20290f86eb888 += getPow22(arg0_m9df20290f86eb888 >> 16);
            local7_3_m9df20290f86eb888 += getPow22(arg0_m9df20290f86eb888 >> 8);
            local8_4_m9df20290f86eb888 += getPow22(arg0_m9df20290f86eb888 >> 0);
         }

         if (arg1_m9df20290f86eb888 >> 24 != 0) {
            local5_1_m9df20290f86eb888 += getPow22(arg1_m9df20290f86eb888 >> 24);
            local6_2_m9df20290f86eb888 += getPow22(arg1_m9df20290f86eb888 >> 16);
            local7_3_m9df20290f86eb888 += getPow22(arg1_m9df20290f86eb888 >> 8);
            local8_4_m9df20290f86eb888 += getPow22(arg1_m9df20290f86eb888 >> 0);
         }

         if (arg2_m9df20290f86eb888 >> 24 != 0) {
            local5_1_m9df20290f86eb888 += getPow22(arg2_m9df20290f86eb888 >> 24);
            local6_2_m9df20290f86eb888 += getPow22(arg2_m9df20290f86eb888 >> 16);
            local7_3_m9df20290f86eb888 += getPow22(arg2_m9df20290f86eb888 >> 8);
            local8_4_m9df20290f86eb888 += getPow22(arg2_m9df20290f86eb888 >> 0);
         }

         if (arg3_m9df20290f86eb888 >> 24 != 0) {
            local5_1_m9df20290f86eb888 += getPow22(arg3_m9df20290f86eb888 >> 24);
            local6_2_m9df20290f86eb888 += getPow22(arg3_m9df20290f86eb888 >> 16);
            local7_3_m9df20290f86eb888 += getPow22(arg3_m9df20290f86eb888 >> 8);
            local8_4_m9df20290f86eb888 += getPow22(arg3_m9df20290f86eb888 >> 0);
         }

         local5_1_m9df20290f86eb888 /= 4.0F;
         local6_2_m9df20290f86eb888 /= 4.0F;
         local7_3_m9df20290f86eb888 /= 4.0F;
         local8_4_m9df20290f86eb888 /= 4.0F;
         int local9_9_m9df20290f86eb888 = (int)(Math.pow(local5_1_m9df20290f86eb888, 0.45454545454545453) * 255.0);
         int local10_10_m9df20290f86eb888 = (int)(Math.pow(local6_2_m9df20290f86eb888, 0.45454545454545453) * 255.0);
         int local11_11_m9df20290f86eb888 = (int)(Math.pow(local7_3_m9df20290f86eb888, 0.45454545454545453) * 255.0);
         int local12_12_m9df20290f86eb888 = (int)(Math.pow(local8_4_m9df20290f86eb888, 0.45454545454545453) * 255.0);
         if (local9_9_m9df20290f86eb888 < 96) {
            local9_9_m9df20290f86eb888 = 0;
         }

         return ARGB.color(local9_9_m9df20290f86eb888, local10_10_m9df20290f86eb888, local11_11_m9df20290f86eb888, local12_12_m9df20290f86eb888);
      } else {
         int local5_15_m9df20290f86eb888 = gammaBlend(arg0_m9df20290f86eb888, arg1_m9df20290f86eb888, arg2_m9df20290f86eb888, arg3_m9df20290f86eb888, 24);
         int local6_16_m9df20290f86eb888 = gammaBlend(arg0_m9df20290f86eb888, arg1_m9df20290f86eb888, arg2_m9df20290f86eb888, arg3_m9df20290f86eb888, 16);
         int local7_17_m9df20290f86eb888 = gammaBlend(arg0_m9df20290f86eb888, arg1_m9df20290f86eb888, arg2_m9df20290f86eb888, arg3_m9df20290f86eb888, 8);
         int local8_18_m9df20290f86eb888 = gammaBlend(arg0_m9df20290f86eb888, arg1_m9df20290f86eb888, arg2_m9df20290f86eb888, arg3_m9df20290f86eb888, 0);
         return ARGB.color(local5_15_m9df20290f86eb888, local6_16_m9df20290f86eb888, local7_17_m9df20290f86eb888, local8_18_m9df20290f86eb888);
      }
   }

   private MipmapGenerator() {
   }

   private static int gammaBlend(
      int arg0_m57a61088fa285df4, int arg1_m57a61088fa285df4, int arg2_m57a61088fa285df4, int arg3_m57a61088fa285df4, int arg4_m57a61088fa285df4
   ) {
      float local5_1_m57a61088fa285df4 = getPow22(arg0_m57a61088fa285df4 >> arg4_m57a61088fa285df4);
      float local6_2_m57a61088fa285df4 = getPow22(arg1_m57a61088fa285df4 >> arg4_m57a61088fa285df4);
      float local7_3_m57a61088fa285df4 = getPow22(arg2_m57a61088fa285df4 >> arg4_m57a61088fa285df4);
      float local8_4_m57a61088fa285df4 = getPow22(arg3_m57a61088fa285df4 >> arg4_m57a61088fa285df4);
      float local9_5_m57a61088fa285df4 = (float)(
         (float)Math.pow(
            (local5_1_m57a61088fa285df4 + local6_2_m57a61088fa285df4 + local7_3_m57a61088fa285df4 + local8_4_m57a61088fa285df4) * 0.25, 0.45454545454545453
         )
      );
      return (int)(local9_5_m57a61088fa285df4 * 255.0);
   }

   private static float getPow22(int arg0_m2955ce47a9a3cc8b) {
      return POW22[arg0_m2955ce47a9a3cc8b & 0xFF];
   }

   private static boolean hasTransparentPixel(NativeImage arg0_m42950f1ed3a7e4a7) {
      for (int local1_1_m42950f1ed3a7e4a7 = 0; local1_1_m42950f1ed3a7e4a7 < arg0_m42950f1ed3a7e4a7.getWidth(); local1_1_m42950f1ed3a7e4a7++) {
         for (int local2_2_m42950f1ed3a7e4a7 = 0; local2_2_m42950f1ed3a7e4a7 < arg0_m42950f1ed3a7e4a7.getHeight(); local2_2_m42950f1ed3a7e4a7++) {
            if (ARGB.alpha(arg0_m42950f1ed3a7e4a7.getPixel(local1_1_m42950f1ed3a7e4a7, local2_2_m42950f1ed3a7e4a7)) == 0) {
               return true;
            }
         }
      }

      return false;
   }
}
