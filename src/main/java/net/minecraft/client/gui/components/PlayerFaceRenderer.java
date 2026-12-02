package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerFaceRenderer {
   public static final int SKIN_HEAD_U = 8;
   public static final int SKIN_HEAD_V = 8;
   public static final int SKIN_HEAD_WIDTH = 8;
   public static final int SKIN_HEAD_HEIGHT = 8;
   public static final int SKIN_HAT_U = 40;
   public static final int SKIN_HAT_V = 8;
   public static final int SKIN_HAT_WIDTH = 8;
   public static final int SKIN_HAT_HEIGHT = 8;
   public static final int SKIN_TEX_WIDTH = 64;
   public static final int SKIN_TEX_HEIGHT = 64;

   public static void draw(
      GuiGraphics arg0_m33308923c1985e23,
      PlayerSkin arg1_m33308923c1985e23,
      int arg2_m33308923c1985e23,
      int arg3_m33308923c1985e23,
      int arg4_m33308923c1985e23,
      int arg5_m33308923c1985e23
   ) {
      draw(
         arg0_m33308923c1985e23,
         arg1_m33308923c1985e23.texture(),
         arg2_m33308923c1985e23,
         arg3_m33308923c1985e23,
         arg4_m33308923c1985e23,
         true,
         false,
         arg5_m33308923c1985e23
      );
   }

   public static void draw(
      GuiGraphics arg0_m1dd169aa4ef3328c,
      ResourceLocation arg1_m1dd169aa4ef3328c,
      int arg2_m1dd169aa4ef3328c,
      int arg3_m1dd169aa4ef3328c,
      int arg4_m1dd169aa4ef3328c,
      boolean arg5_m1dd169aa4ef3328c,
      boolean arg6_m1dd169aa4ef3328c,
      int arg7_m1dd169aa4ef3328c
   ) {
      int local8_3_m1dd169aa4ef3328c = 8 + (arg6_m1dd169aa4ef3328c ? 8 : 0);
      int local9_6_m1dd169aa4ef3328c = 8 * (arg6_m1dd169aa4ef3328c ? -1 : 1);
      arg0_m1dd169aa4ef3328c.blit(
         RenderType::guiTextured,
         arg1_m1dd169aa4ef3328c,
         arg2_m1dd169aa4ef3328c,
         arg3_m1dd169aa4ef3328c,
         8.0F,
         local8_3_m1dd169aa4ef3328c,
         arg4_m1dd169aa4ef3328c,
         arg4_m1dd169aa4ef3328c,
         8,
         local9_6_m1dd169aa4ef3328c,
         64,
         64,
         arg7_m1dd169aa4ef3328c
      );
      if (arg5_m1dd169aa4ef3328c) {
         drawHat(
            arg0_m1dd169aa4ef3328c,
            arg1_m1dd169aa4ef3328c,
            arg2_m1dd169aa4ef3328c,
            arg3_m1dd169aa4ef3328c,
            arg4_m1dd169aa4ef3328c,
            arg6_m1dd169aa4ef3328c,
            arg7_m1dd169aa4ef3328c
         );
      }
   }

   private static void drawHat(
      GuiGraphics arg0_m4d9a5d6660511e04,
      ResourceLocation arg1_m4d9a5d6660511e04,
      int arg2_m4d9a5d6660511e04,
      int arg3_m4d9a5d6660511e04,
      int arg4_m4d9a5d6660511e04,
      boolean arg5_m4d9a5d6660511e04,
      int arg6_m4d9a5d6660511e04
   ) {
      int local7_3_m4d9a5d6660511e04 = 8 + (arg5_m4d9a5d6660511e04 ? 8 : 0);
      int local8_6_m4d9a5d6660511e04 = 8 * (arg5_m4d9a5d6660511e04 ? -1 : 1);
      arg0_m4d9a5d6660511e04.blit(
         RenderType::guiTextured,
         arg1_m4d9a5d6660511e04,
         arg2_m4d9a5d6660511e04,
         arg3_m4d9a5d6660511e04,
         40.0F,
         local7_3_m4d9a5d6660511e04,
         arg4_m4d9a5d6660511e04,
         arg4_m4d9a5d6660511e04,
         8,
         local8_6_m4d9a5d6660511e04,
         64,
         64,
         arg6_m4d9a5d6660511e04
      );
   }

   public static void draw(
      GuiGraphics arg0_m171557d8c8c58bca, PlayerSkin arg1_m171557d8c8c58bca, int arg2_m171557d8c8c58bca, int arg3_m171557d8c8c58bca, int arg4_m171557d8c8c58bca
   ) {
      draw(arg0_m171557d8c8c58bca, arg1_m171557d8c8c58bca, arg2_m171557d8c8c58bca, arg3_m171557d8c8c58bca, arg4_m171557d8c8c58bca, -1);
   }
}
