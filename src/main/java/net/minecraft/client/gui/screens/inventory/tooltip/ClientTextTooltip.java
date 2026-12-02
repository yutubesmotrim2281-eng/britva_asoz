package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class ClientTextTooltip implements ClientTooltipComponent {
   private final FormattedCharSequence text;

   @Override
   public int getHeight(Font arg0_m7de00b0cb0331685) {
      return 10;
   }

   @Override
   public void renderText(
      Font arg0_m634fcae8158359fc,
      int arg1_m634fcae8158359fc,
      int arg2_m634fcae8158359fc,
      Matrix4f arg3_m634fcae8158359fc,
      MultiBufferSource.BufferSource arg4_m634fcae8158359fc
   ) {
      arg0_m634fcae8158359fc.drawInBatch(
         this.text,
         arg1_m634fcae8158359fc,
         arg2_m634fcae8158359fc,
         -1,
         true,
         arg3_m634fcae8158359fc,
         arg4_m634fcae8158359fc,
         Font.DisplayMode.NORMAL,
         0,
         15728880
      );
   }

   @Override
   public int getWidth(Font arg0_m0044dae18b1fffc6) {
      return arg0_m0044dae18b1fffc6.width(this.text);
   }

   public ClientTextTooltip(FormattedCharSequence arg0_m8e9139013a393d2a) {
      this.text = arg0_m8e9139013a393d2a;
   }
}
