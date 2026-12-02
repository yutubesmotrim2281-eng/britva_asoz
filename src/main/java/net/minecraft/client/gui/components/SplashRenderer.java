package net.minecraft.client.gui.components;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class SplashRenderer {
   public static final SplashRenderer CHRISTMAS = new SplashRenderer("Merry X-mas!");
   public static final SplashRenderer NEW_YEAR = new SplashRenderer("Happy new year!");
   public static final SplashRenderer HALLOWEEN = new SplashRenderer("OOoooOOOoooo! Spooky!");
   private static final int WIDTH_OFFSET = 123;
   private static final int HEIGH_OFFSET = 69;
   private final String splash;

   public void render(GuiGraphics arg0_mc99fb31baa0d46ab, int arg1_mc99fb31baa0d46ab, Font arg2_mc99fb31baa0d46ab, int arg3_mc99fb31baa0d46ab) {
      arg0_mc99fb31baa0d46ab.pose().pushPose();
      arg0_mc99fb31baa0d46ab.pose().translate(arg1_mc99fb31baa0d46ab / 2.0F + 123.0F, 69.0F, 0.0F);
      arg0_mc99fb31baa0d46ab.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-20.0F));
      float local5_1_mc99fb31baa0d46ab = 1.8F - Mth.abs(Mth.sin((float)(Util.getMillis() % 1000L) / 1000.0F * (float) (Math.PI * 2)) * 0.1F);
      local5_1_mc99fb31baa0d46ab = local5_1_mc99fb31baa0d46ab * 100.0F / (arg2_mc99fb31baa0d46ab.width(this.splash) + 32);
      arg0_mc99fb31baa0d46ab.pose().scale(local5_1_mc99fb31baa0d46ab, local5_1_mc99fb31baa0d46ab, local5_1_mc99fb31baa0d46ab);
      arg0_mc99fb31baa0d46ab.drawCenteredString(arg2_mc99fb31baa0d46ab, this.splash, 0, -8, 16776960 | arg3_mc99fb31baa0d46ab);
      arg0_mc99fb31baa0d46ab.pose().popPose();
   }

   public SplashRenderer(String arg0_m69f92f7583de2f3f) {
      this.splash = arg0_m69f92f7583de2f3f;
   }
}
