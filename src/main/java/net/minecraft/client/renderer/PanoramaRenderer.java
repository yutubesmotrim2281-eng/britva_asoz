package net.minecraft.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PanoramaRenderer {
   public static final ResourceLocation PANORAMA_OVERLAY = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_overlay.png");
   private final Minecraft minecraft;
   private final CubeMap cubeMap;
   private float spin;

   public PanoramaRenderer(CubeMap arg0_maab851a7079dc521) {
      this.cubeMap = arg0_maab851a7079dc521;
      this.minecraft = Minecraft.getInstance();
   }

   private static float wrap(float arg0_m250bfc0186219421, float arg1_m250bfc0186219421) {
      return arg0_m250bfc0186219421 > arg1_m250bfc0186219421 ? arg0_m250bfc0186219421 - arg1_m250bfc0186219421 : arg0_m250bfc0186219421;
   }

   public void render(
      GuiGraphics arg0_meedd9139391ba0ac, int arg1_meedd9139391ba0ac, int arg2_meedd9139391ba0ac, float arg3_meedd9139391ba0ac, float arg4_meedd9139391ba0ac
   ) {
      float local6_1_meedd9139391ba0ac = this.minecraft.getDeltaTracker().getRealtimeDeltaTicks();
      float local7_2_meedd9139391ba0ac = (float)(local6_1_meedd9139391ba0ac * this.minecraft.options.panoramaSpeed().get());
      this.spin = wrap(this.spin + local7_2_meedd9139391ba0ac * 0.1F, 360.0F);
      arg0_meedd9139391ba0ac.flush();
      this.cubeMap.render(this.minecraft, 10.0F, -this.spin, arg3_meedd9139391ba0ac);
      arg0_meedd9139391ba0ac.flush();
      arg0_meedd9139391ba0ac.blit(
         RenderType::guiTextured,
         PANORAMA_OVERLAY,
         0,
         0,
         0.0F,
         0.0F,
         arg1_meedd9139391ba0ac,
         arg2_meedd9139391ba0ac,
         16,
         128,
         16,
         128,
         ARGB.white(arg3_meedd9139391ba0ac)
      );
   }
}
