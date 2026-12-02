package net.minecraft.client.gui.screens.inventory.tooltip;

import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class TooltipRenderUtil {
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("tooltip/background");
   private static final ResourceLocation FRAME_SPRITE = ResourceLocation.withDefaultNamespace("tooltip/frame");
   public static final int MOUSE_OFFSET = 12;
   private static final int PADDING = 3;
   public static final int PADDING_LEFT = 3;
   public static final int PADDING_RIGHT = 3;
   public static final int PADDING_TOP = 3;
   public static final int PADDING_BOTTOM = 3;
   private static final int MARGIN = 9;

   private static ResourceLocation getBackgroundSprite(@Nullable ResourceLocation arg0_mf06f9d6a3d146761) {
      return arg0_mf06f9d6a3d146761 == null
         ? BACKGROUND_SPRITE
         : arg0_mf06f9d6a3d146761.withPath(arg0_m2597704a6f5430fa -> "tooltip/" + arg0_m2597704a6f5430fa + "_background");
   }

   public static void renderTooltipBackground(
      GuiGraphics arg0_med382a1a672e15fd,
      int arg1_med382a1a672e15fd,
      int arg2_med382a1a672e15fd,
      int arg3_med382a1a672e15fd,
      int arg4_med382a1a672e15fd,
      int arg5_med382a1a672e15fd,
      @Nullable ResourceLocation arg6_med382a1a672e15fd
   ) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawTooltipPanel(arg1_med382a1a672e15fd - 4.0F, arg2_med382a1a672e15fd - 4.0F, arg3_med382a1a672e15fd + 8.0F, arg4_med382a1a672e15fd + 8.0F);
      } else {
         int local7_2_med382a1a672e15fd = arg1_med382a1a672e15fd - 3 - 9;
         int local8_3_med382a1a672e15fd = arg2_med382a1a672e15fd - 3 - 9;
         int local9_4_med382a1a672e15fd = arg3_med382a1a672e15fd + 3 + 3 + 18;
         int local10_5_med382a1a672e15fd = arg4_med382a1a672e15fd + 3 + 3 + 18;
         arg0_med382a1a672e15fd.pose().pushPose();
         arg0_med382a1a672e15fd.pose().translate(0.0F, 0.0F, arg5_med382a1a672e15fd);
         arg0_med382a1a672e15fd.blitSprite(
            RenderType::guiTextured,
            getBackgroundSprite(arg6_med382a1a672e15fd),
            local7_2_med382a1a672e15fd,
            local8_3_med382a1a672e15fd,
            local9_4_med382a1a672e15fd,
            local10_5_med382a1a672e15fd
         );
         arg0_med382a1a672e15fd.blitSprite(
            RenderType::guiTextured,
            getFrameSprite(arg6_med382a1a672e15fd),
            local7_2_med382a1a672e15fd,
            local8_3_med382a1a672e15fd,
            local9_4_med382a1a672e15fd,
            local10_5_med382a1a672e15fd
         );
         arg0_med382a1a672e15fd.pose().popPose();
      }
   }

   private static ResourceLocation getFrameSprite(@Nullable ResourceLocation arg0_m3503a4980b8f3631) {
      return arg0_m3503a4980b8f3631 == null
         ? FRAME_SPRITE
         : arg0_m3503a4980b8f3631.withPath(arg0_m4c9114f53e70d9aa -> "tooltip/" + arg0_m4c9114f53e70d9aa + "_frame");
   }
}
