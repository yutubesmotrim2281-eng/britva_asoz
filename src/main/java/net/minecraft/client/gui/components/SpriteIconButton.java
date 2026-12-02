package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class SpriteIconButton extends Button {
   protected final ResourceLocation sprite;
   protected final int spriteWidth;
   protected final int spriteHeight;

   public static SpriteIconButton.Builder builder(Component arg0_m5a1ba82b00d6d416, Button.OnPress arg1_m5a1ba82b00d6d416, boolean arg2_m5a1ba82b00d6d416) {
      return new SpriteIconButton.Builder(arg0_m5a1ba82b00d6d416, arg1_m5a1ba82b00d6d416, arg2_m5a1ba82b00d6d416);
   }

   SpriteIconButton(
      int arg0_mcfcefc5beeb570eb,
      int arg1_mcfcefc5beeb570eb,
      Component arg2_mcfcefc5beeb570eb,
      int arg3_mcfcefc5beeb570eb,
      int arg4_mcfcefc5beeb570eb,
      ResourceLocation arg5_mcfcefc5beeb570eb,
      Button.OnPress arg6_mcfcefc5beeb570eb,
      @Nullable Button.CreateNarration arg7_mcfcefc5beeb570eb
   ) {
      super(
         0,
         0,
         arg0_mcfcefc5beeb570eb,
         arg1_mcfcefc5beeb570eb,
         arg2_mcfcefc5beeb570eb,
         arg6_mcfcefc5beeb570eb,
         arg7_mcfcefc5beeb570eb == null ? DEFAULT_NARRATION : arg7_mcfcefc5beeb570eb
      );
      this.spriteWidth = arg3_mcfcefc5beeb570eb;
      this.spriteHeight = arg4_mcfcefc5beeb570eb;
      this.sprite = arg5_mcfcefc5beeb570eb;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final Component message;
      private final Button.OnPress onPress;
      private final boolean iconOnly;
      private int width = 150;
      private int height = 20;
      @Nullable
      private ResourceLocation sprite;
      private int spriteWidth;
      private int spriteHeight;
      @Nullable
      Button.CreateNarration narration;

      public SpriteIconButton.Builder width(int arg0_m6ff010122c564921) {
         this.width = arg0_m6ff010122c564921;
         return this;
      }

      public SpriteIconButton.Builder narration(Button.CreateNarration arg0_m0b09a01a08728741) {
         this.narration = arg0_m0b09a01a08728741;
         return this;
      }

      public SpriteIconButton.Builder sprite(ResourceLocation arg0_m3a0cdcdaf637b381, int arg1_m3a0cdcdaf637b381, int arg2_m3a0cdcdaf637b381) {
         this.sprite = arg0_m3a0cdcdaf637b381;
         this.spriteWidth = arg1_m3a0cdcdaf637b381;
         this.spriteHeight = arg2_m3a0cdcdaf637b381;
         return this;
      }

      public Builder(Component arg0_m8c390e4e479c2edc, Button.OnPress arg1_m8c390e4e479c2edc, boolean arg2_m8c390e4e479c2edc) {
         this.message = arg0_m8c390e4e479c2edc;
         this.onPress = arg1_m8c390e4e479c2edc;
         this.iconOnly = arg2_m8c390e4e479c2edc;
      }

      public SpriteIconButton.Builder size(int arg0_m7150caac30ccf9d2, int arg1_m7150caac30ccf9d2) {
         this.width = arg0_m7150caac30ccf9d2;
         this.height = arg1_m7150caac30ccf9d2;
         return this;
      }

      public SpriteIconButton build() {
         if (this.sprite == null) {
            throw new IllegalStateException("Sprite not set");
         } else {
            return this.iconOnly
               ? new SpriteIconButton.CenteredIcon(
                  this.width, this.height, this.message, this.spriteWidth, this.spriteHeight, this.sprite, this.onPress, this.narration
               )
               : new SpriteIconButton.TextAndIcon(
                  this.width, this.height, this.message, this.spriteWidth, this.spriteHeight, this.sprite, this.onPress, this.narration
               );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class CenteredIcon extends SpriteIconButton {
      @Override
      public void renderWidget(GuiGraphics arg0_mc1db74b6cc1a76ea, int arg1_mc1db74b6cc1a76ea, int arg2_mc1db74b6cc1a76ea, float arg3_mc1db74b6cc1a76ea) {
         super.renderWidget(arg0_mc1db74b6cc1a76ea, arg1_mc1db74b6cc1a76ea, arg2_mc1db74b6cc1a76ea, arg3_mc1db74b6cc1a76ea);
         int local5_1_mc1db74b6cc1a76ea = this.getX() + this.getWidth() / 2 - this.spriteWidth / 2;
         int local6_2_mc1db74b6cc1a76ea = this.getY() + this.getHeight() / 2 - this.spriteHeight / 2;
         arg0_mc1db74b6cc1a76ea.blitSprite(
            RenderType::guiTextured, this.sprite, local5_1_mc1db74b6cc1a76ea, local6_2_mc1db74b6cc1a76ea, this.spriteWidth, this.spriteHeight
         );
      }

      protected CenteredIcon(
         int arg0_m8acb211d26f4e8cd,
         int arg1_m8acb211d26f4e8cd,
         Component arg2_m8acb211d26f4e8cd,
         int arg3_m8acb211d26f4e8cd,
         int arg4_m8acb211d26f4e8cd,
         ResourceLocation arg5_m8acb211d26f4e8cd,
         Button.OnPress arg6_m8acb211d26f4e8cd,
         @Nullable Button.CreateNarration arg7_m8acb211d26f4e8cd
      ) {
         super(
            arg0_m8acb211d26f4e8cd,
            arg1_m8acb211d26f4e8cd,
            arg2_m8acb211d26f4e8cd,
            arg3_m8acb211d26f4e8cd,
            arg4_m8acb211d26f4e8cd,
            arg5_m8acb211d26f4e8cd,
            arg6_m8acb211d26f4e8cd,
            arg7_m8acb211d26f4e8cd
         );
      }

      @Override
      public void renderString(GuiGraphics arg0_m2d6d253eb3cfdfa2, Font arg1_m2d6d253eb3cfdfa2, int arg2_m2d6d253eb3cfdfa2) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class TextAndIcon extends SpriteIconButton {
      @Override
      public void renderWidget(GuiGraphics arg0_m93a075e3371962f1, int arg1_m93a075e3371962f1, int arg2_m93a075e3371962f1, float arg3_m93a075e3371962f1) {
         super.renderWidget(arg0_m93a075e3371962f1, arg1_m93a075e3371962f1, arg2_m93a075e3371962f1, arg3_m93a075e3371962f1);
         int local5_1_m93a075e3371962f1 = this.getX() + this.getWidth() - this.spriteWidth - 2;
         int local6_2_m93a075e3371962f1 = this.getY() + this.getHeight() / 2 - this.spriteHeight / 2;
         arg0_m93a075e3371962f1.blitSprite(
            RenderType::guiTextured, this.sprite, local5_1_m93a075e3371962f1, local6_2_m93a075e3371962f1, this.spriteWidth, this.spriteHeight
         );
      }

      @Override
      public void renderString(GuiGraphics arg0_m2d941217a7c0a5f1, Font arg1_m2d941217a7c0a5f1, int arg2_m2d941217a7c0a5f1) {
         int local4_1_m2d941217a7c0a5f1 = this.getX() + 2;
         int local5_2_m2d941217a7c0a5f1 = this.getX() + this.getWidth() - this.spriteWidth - 4;
         int local6_3_m2d941217a7c0a5f1 = this.getX() + this.getWidth() / 2;
         renderScrollingString(
            arg0_m2d941217a7c0a5f1,
            arg1_m2d941217a7c0a5f1,
            this.getMessage(),
            local6_3_m2d941217a7c0a5f1,
            local4_1_m2d941217a7c0a5f1,
            this.getY(),
            local5_2_m2d941217a7c0a5f1,
            this.getY() + this.getHeight(),
            arg2_m2d941217a7c0a5f1
         );
      }

      protected TextAndIcon(
         int arg0_m58c482fff1e23cc9,
         int arg1_m58c482fff1e23cc9,
         Component arg2_m58c482fff1e23cc9,
         int arg3_m58c482fff1e23cc9,
         int arg4_m58c482fff1e23cc9,
         ResourceLocation arg5_m58c482fff1e23cc9,
         Button.OnPress arg6_m58c482fff1e23cc9,
         @Nullable Button.CreateNarration arg7_m58c482fff1e23cc9
      ) {
         super(
            arg0_m58c482fff1e23cc9,
            arg1_m58c482fff1e23cc9,
            arg2_m58c482fff1e23cc9,
            arg3_m58c482fff1e23cc9,
            arg4_m58c482fff1e23cc9,
            arg5_m58c482fff1e23cc9,
            arg6_m58c482fff1e23cc9,
            arg7_m58c482fff1e23cc9
         );
      }
   }
}
