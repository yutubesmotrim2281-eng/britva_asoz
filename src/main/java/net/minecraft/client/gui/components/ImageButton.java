package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ImageButton extends Button {
   protected final WidgetSprites sprites;

   @Override
   public void renderWidget(GuiGraphics arg0_m44563a0e8a27e89f, int arg1_m44563a0e8a27e89f, int arg2_m44563a0e8a27e89f, float arg3_m44563a0e8a27e89f) {
      ResourceLocation local5_1_m44563a0e8a27e89f = this.sprites.get(this.isActive(), this.isHoveredOrFocused());
      arg0_m44563a0e8a27e89f.blitSprite(RenderType::guiTextured, local5_1_m44563a0e8a27e89f, this.getX(), this.getY(), this.width, this.height);
   }

   public ImageButton(
      int arg0_m393e4dae5bc4bf3c,
      int arg1_m393e4dae5bc4bf3c,
      int arg2_m393e4dae5bc4bf3c,
      int arg3_m393e4dae5bc4bf3c,
      WidgetSprites arg4_m393e4dae5bc4bf3c,
      Button.OnPress arg5_m393e4dae5bc4bf3c,
      Component arg6_m393e4dae5bc4bf3c
   ) {
      super(
         arg0_m393e4dae5bc4bf3c,
         arg1_m393e4dae5bc4bf3c,
         arg2_m393e4dae5bc4bf3c,
         arg3_m393e4dae5bc4bf3c,
         arg6_m393e4dae5bc4bf3c,
         arg5_m393e4dae5bc4bf3c,
         DEFAULT_NARRATION
      );
      this.sprites = arg4_m393e4dae5bc4bf3c;
   }

   public ImageButton(
      int arg0_mfcaff4da39d4852d,
      int arg1_mfcaff4da39d4852d,
      WidgetSprites arg2_mfcaff4da39d4852d,
      Button.OnPress arg3_mfcaff4da39d4852d,
      Component arg4_mfcaff4da39d4852d
   ) {
      this(0, 0, arg0_mfcaff4da39d4852d, arg1_mfcaff4da39d4852d, arg2_mfcaff4da39d4852d, arg3_mfcaff4da39d4852d, arg4_mfcaff4da39d4852d);
   }

   public ImageButton(
      int arg0_m1d490a3560db397d,
      int arg1_m1d490a3560db397d,
      int arg2_m1d490a3560db397d,
      int arg3_m1d490a3560db397d,
      WidgetSprites arg4_m1d490a3560db397d,
      Button.OnPress arg5_m1d490a3560db397d
   ) {
      this(
         arg0_m1d490a3560db397d,
         arg1_m1d490a3560db397d,
         arg2_m1d490a3560db397d,
         arg3_m1d490a3560db397d,
         arg4_m1d490a3560db397d,
         arg5_m1d490a3560db397d,
         CommonComponents.EMPTY
      );
   }
}
