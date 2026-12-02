package net.minecraft.util;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ARGB {
   public static int scaleRGB(int arg0_m513548c1f136c769, int arg1_m513548c1f136c769) {
      return color(
         alpha(arg0_m513548c1f136c769),
         Math.clamp((long)red(arg0_m513548c1f136c769) * arg1_m513548c1f136c769 / 255L, 0, 255),
         Math.clamp((long)green(arg0_m513548c1f136c769) * arg1_m513548c1f136c769 / 255L, 0, 255),
         Math.clamp((long)blue(arg0_m513548c1f136c769) * arg1_m513548c1f136c769 / 255L, 0, 255)
      );
   }

   public static int white(float arg0_ma4c8bb238718f32b) {
      return as8BitChannel(arg0_ma4c8bb238718f32b) << 24 | 16777215;
   }

   public static int green(int arg0_m3034c953ab8a94df) {
      return arg0_m3034c953ab8a94df >> 8 & 0xFF;
   }

   public static float redFloat(int arg0_m55135ae3a87c5acd) {
      return from8BitChannel(red(arg0_m55135ae3a87c5acd));
   }

   public static int opaque(int arg0_mddedffa732e68db2) {
      return arg0_mddedffa732e68db2 | 0xFF000000;
   }

   public static Vector3f vector3fFromRGB24(int arg0_m75f92aef6a297dfa) {
      float local1_1_m75f92aef6a297dfa = red(arg0_m75f92aef6a297dfa) / 255.0F;
      float local2_2_m75f92aef6a297dfa = green(arg0_m75f92aef6a297dfa) / 255.0F;
      float local3_3_m75f92aef6a297dfa = blue(arg0_m75f92aef6a297dfa) / 255.0F;
      return new Vector3f(local1_1_m75f92aef6a297dfa, local2_2_m75f92aef6a297dfa, local3_3_m75f92aef6a297dfa);
   }

   public static float blueFloat(int arg0_mee79ba20be99cf0b) {
      return from8BitChannel(blue(arg0_mee79ba20be99cf0b));
   }

   public static int average(int arg0_m3147902ea4b9142a, int arg1_m3147902ea4b9142a) {
      return color(
         (alpha(arg0_m3147902ea4b9142a) + alpha(arg1_m3147902ea4b9142a)) / 2,
         (red(arg0_m3147902ea4b9142a) + red(arg1_m3147902ea4b9142a)) / 2,
         (green(arg0_m3147902ea4b9142a) + green(arg1_m3147902ea4b9142a)) / 2,
         (blue(arg0_m3147902ea4b9142a) + blue(arg1_m3147902ea4b9142a)) / 2
      );
   }

   public static int blue(int arg0_mdd10b5b969ad1c3f) {
      return arg0_mdd10b5b969ad1c3f & 0xFF;
   }

   public static int as8BitChannel(float arg0_ma91f226b13721092) {
      return Mth.floor(arg0_ma91f226b13721092 * 255.0F);
   }

   public static int scaleRGB(int arg0_md387dcf62d359391, float arg1_md387dcf62d359391, float arg2_md387dcf62d359391, float arg3_md387dcf62d359391) {
      return color(
         alpha(arg0_md387dcf62d359391),
         Math.clamp((int)(red(arg0_md387dcf62d359391) * arg1_md387dcf62d359391), 0, 255),
         Math.clamp((int)(green(arg0_md387dcf62d359391) * arg2_md387dcf62d359391), 0, 255),
         Math.clamp((int)(blue(arg0_md387dcf62d359391) * arg3_md387dcf62d359391), 0, 255)
      );
   }

   public static int greyscale(int arg0_m401da43825be9c09) {
      int local1_1_m401da43825be9c09 = (int)(red(arg0_m401da43825be9c09) * 0.3F + green(arg0_m401da43825be9c09) * 0.59F + blue(arg0_m401da43825be9c09) * 0.11F);
      return color(local1_1_m401da43825be9c09, local1_1_m401da43825be9c09, local1_1_m401da43825be9c09);
   }

   public static int color(Vec3 arg0_m82c8a6894d55e5e7) {
      return color(
         as8BitChannel((float)arg0_m82c8a6894d55e5e7.x()), as8BitChannel((float)arg0_m82c8a6894d55e5e7.y()), as8BitChannel((float)arg0_m82c8a6894d55e5e7.z())
      );
   }

   public static int multiply(int arg0_m703f5e5d6a768fe6, int arg1_m703f5e5d6a768fe6) {
      if (arg0_m703f5e5d6a768fe6 == -1) {
         return arg1_m703f5e5d6a768fe6;
      } else {
         return arg1_m703f5e5d6a768fe6 == -1
            ? arg0_m703f5e5d6a768fe6
            : color(
               alpha(arg0_m703f5e5d6a768fe6) * alpha(arg1_m703f5e5d6a768fe6) / 255,
               red(arg0_m703f5e5d6a768fe6) * red(arg1_m703f5e5d6a768fe6) / 255,
               green(arg0_m703f5e5d6a768fe6) * green(arg1_m703f5e5d6a768fe6) / 255,
               blue(arg0_m703f5e5d6a768fe6) * blue(arg1_m703f5e5d6a768fe6) / 255
            );
      }
   }

   public static int fromABGR(int arg0_mc701a03993c3333e) {
      return toABGR(arg0_mc701a03993c3333e);
   }

   public static float greenFloat(int arg0_me67d611773ffc82f) {
      return from8BitChannel(green(arg0_me67d611773ffc82f));
   }

   public static int color(int arg0_m98a301a73cedf251, int arg1_m98a301a73cedf251) {
      return arg0_m98a301a73cedf251 << 24 | arg1_m98a301a73cedf251 & 16777215;
   }

   public static int color(int arg0_m8bc4849bf06705fc, int arg1_m8bc4849bf06705fc, int arg2_m8bc4849bf06705fc) {
      return color(255, arg0_m8bc4849bf06705fc, arg1_m8bc4849bf06705fc, arg2_m8bc4849bf06705fc);
   }

   public static int colorFromFloat(float arg0_ma30c727b5f41e1ac, float arg1_ma30c727b5f41e1ac, float arg2_ma30c727b5f41e1ac, float arg3_ma30c727b5f41e1ac) {
      return color(
         as8BitChannel(arg0_ma30c727b5f41e1ac),
         as8BitChannel(arg1_ma30c727b5f41e1ac),
         as8BitChannel(arg2_ma30c727b5f41e1ac),
         as8BitChannel(arg3_ma30c727b5f41e1ac)
      );
   }

   public static int red(int arg0_mbb0c1e1e37bd731b) {
      return arg0_mbb0c1e1e37bd731b >> 16 & 0xFF;
   }

   public static int scaleRGB(int arg0_me4c4bda7e8b1d159, float arg1_me4c4bda7e8b1d159) {
      return scaleRGB(arg0_me4c4bda7e8b1d159, arg1_me4c4bda7e8b1d159, arg1_me4c4bda7e8b1d159, arg1_me4c4bda7e8b1d159);
   }

   public static int toABGR(int arg0_m5b95711f31f5ab49) {
      return arg0_m5b95711f31f5ab49 & -16711936 | (arg0_m5b95711f31f5ab49 & 0xFF0000) >> 16 | (arg0_m5b95711f31f5ab49 & 0xFF) << 16;
   }

   public static int lerp(float arg0_mc918e160a63d6ba5, int arg1_mc918e160a63d6ba5, int arg2_mc918e160a63d6ba5) {
      int local3_1_mc918e160a63d6ba5 = Mth.lerpInt(arg0_mc918e160a63d6ba5, alpha(arg1_mc918e160a63d6ba5), alpha(arg2_mc918e160a63d6ba5));
      int local4_2_mc918e160a63d6ba5 = Mth.lerpInt(arg0_mc918e160a63d6ba5, red(arg1_mc918e160a63d6ba5), red(arg2_mc918e160a63d6ba5));
      int local5_3_mc918e160a63d6ba5 = Mth.lerpInt(arg0_mc918e160a63d6ba5, green(arg1_mc918e160a63d6ba5), green(arg2_mc918e160a63d6ba5));
      int local6_4_mc918e160a63d6ba5 = Mth.lerpInt(arg0_mc918e160a63d6ba5, blue(arg1_mc918e160a63d6ba5), blue(arg2_mc918e160a63d6ba5));
      return color(local3_1_mc918e160a63d6ba5, local4_2_mc918e160a63d6ba5, local5_3_mc918e160a63d6ba5, local6_4_mc918e160a63d6ba5);
   }

   public static int color(int arg0_m518c98942247d1c6, int arg1_m518c98942247d1c6, int arg2_m518c98942247d1c6, int arg3_m518c98942247d1c6) {
      return arg0_m518c98942247d1c6 << 24 | arg1_m518c98942247d1c6 << 16 | arg2_m518c98942247d1c6 << 8 | arg3_m518c98942247d1c6;
   }

   public static int alpha(int arg0_mb1d3635a8ba263e2) {
      return arg0_mb1d3635a8ba263e2 >>> 24;
   }

   private static float from8BitChannel(int arg0_m8fd0e8304d9870cb) {
      return arg0_m8fd0e8304d9870cb / 255.0F;
   }

   public static float alphaFloat(int arg0_m432fcd366ab27cb7) {
      return from8BitChannel(alpha(arg0_m432fcd366ab27cb7));
   }

   public static int transparent(int arg0_m173ad4a6531b3c95) {
      return arg0_m173ad4a6531b3c95 & 16777215;
   }
}
