package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ImageWidget extends AbstractWidget {
   ImageWidget(int arg0_med6d3a189943619d, int arg1_med6d3a189943619d, int arg2_med6d3a189943619d, int arg3_med6d3a189943619d) {
      super(arg0_med6d3a189943619d, arg1_med6d3a189943619d, arg2_med6d3a189943619d, arg3_med6d3a189943619d, CommonComponents.EMPTY);
   }

   @Override
   public boolean isActive() {
      return false;
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_m4b39a2d3e27de614) {
      return null;
   }

   public static ImageWidget texture(
      int arg0_mf10da7d25fd7a70f, int arg1_mf10da7d25fd7a70f, ResourceLocation arg2_mf10da7d25fd7a70f, int arg3_mf10da7d25fd7a70f, int arg4_mf10da7d25fd7a70f
   ) {
      return new ImageWidget.Texture(
         0, 0, arg0_mf10da7d25fd7a70f, arg1_mf10da7d25fd7a70f, arg2_mf10da7d25fd7a70f, arg3_mf10da7d25fd7a70f, arg4_mf10da7d25fd7a70f
      );
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_m8dff5a13fceddd9a) {
   }

   @Override
   public void playDownSound(SoundManager arg0_m6ea7519210fb8ae2) {
   }

   public static ImageWidget sprite(int arg0_mca0dbe88689959d0, int arg1_mca0dbe88689959d0, ResourceLocation arg2_mca0dbe88689959d0) {
      return new ImageWidget.Sprite(0, 0, arg0_mca0dbe88689959d0, arg1_mca0dbe88689959d0, arg2_mca0dbe88689959d0);
   }

   @OnlyIn(Dist.CLIENT)
   static class Sprite extends ImageWidget {
      private final ResourceLocation sprite;

      public Sprite(
         int arg0_mfef36f2dcb7710bd,
         int arg1_mfef36f2dcb7710bd,
         int arg2_mfef36f2dcb7710bd,
         int arg3_mfef36f2dcb7710bd,
         ResourceLocation arg4_mfef36f2dcb7710bd
      ) {
         super(arg0_mfef36f2dcb7710bd, arg1_mfef36f2dcb7710bd, arg2_mfef36f2dcb7710bd, arg3_mfef36f2dcb7710bd);
         this.sprite = arg4_mfef36f2dcb7710bd;
      }

      @Override
      public void renderWidget(GuiGraphics arg0_m3b6043f4b4c3b4d0, int arg1_m3b6043f4b4c3b4d0, int arg2_m3b6043f4b4c3b4d0, float arg3_m3b6043f4b4c3b4d0) {
         arg0_m3b6043f4b4c3b4d0.blitSprite(RenderType::guiTextured, this.sprite, this.getX(), this.getY(), this.getWidth(), this.getHeight());
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Texture extends ImageWidget {
      private final ResourceLocation texture;
      private final int textureWidth;
      private final int textureHeight;

      public Texture(
         int arg0_ma3b54516f01d141d,
         int arg1_ma3b54516f01d141d,
         int arg2_ma3b54516f01d141d,
         int arg3_ma3b54516f01d141d,
         ResourceLocation arg4_ma3b54516f01d141d,
         int arg5_ma3b54516f01d141d,
         int arg6_ma3b54516f01d141d
      ) {
         super(arg0_ma3b54516f01d141d, arg1_ma3b54516f01d141d, arg2_ma3b54516f01d141d, arg3_ma3b54516f01d141d);
         this.texture = arg4_ma3b54516f01d141d;
         this.textureWidth = arg5_ma3b54516f01d141d;
         this.textureHeight = arg6_ma3b54516f01d141d;
      }

      @Override
      protected void renderWidget(GuiGraphics arg0_m8d6a5175ea4fc0d3, int arg1_m8d6a5175ea4fc0d3, int arg2_m8d6a5175ea4fc0d3, float arg3_m8d6a5175ea4fc0d3) {
         arg0_m8d6a5175ea4fc0d3.blit(
            RenderType::guiTextured,
            this.texture,
            this.getX(),
            this.getY(),
            0.0F,
            0.0F,
            this.getWidth(),
            this.getHeight(),
            this.textureWidth,
            this.textureHeight
         );
      }
   }
}
