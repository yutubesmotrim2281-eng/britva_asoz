package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PageButton extends Button {
   private static final ResourceLocation PAGE_FORWARD_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/page_forward_highlighted");
   private static final ResourceLocation PAGE_FORWARD_SPRITE = ResourceLocation.withDefaultNamespace("widget/page_forward");
   private static final ResourceLocation PAGE_BACKWARD_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/page_backward_highlighted");
   private static final ResourceLocation PAGE_BACKWARD_SPRITE = ResourceLocation.withDefaultNamespace("widget/page_backward");
   private final boolean isForward;
   private final boolean playTurnSound;

   public PageButton(
      int arg0_m296ff9d88420e070,
      int arg1_m296ff9d88420e070,
      boolean arg2_m296ff9d88420e070,
      Button.OnPress arg3_m296ff9d88420e070,
      boolean arg4_m296ff9d88420e070
   ) {
      super(arg0_m296ff9d88420e070, arg1_m296ff9d88420e070, 23, 13, CommonComponents.EMPTY, arg3_m296ff9d88420e070, DEFAULT_NARRATION);
      this.isForward = arg2_m296ff9d88420e070;
      this.playTurnSound = arg4_m296ff9d88420e070;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_mca81d49ea3b29e14, int arg1_mca81d49ea3b29e14, int arg2_mca81d49ea3b29e14, float arg3_mca81d49ea3b29e14) {
      ResourceLocation local5_3_mca81d49ea3b29e14;
      if (this.isForward) {
         local5_3_mca81d49ea3b29e14 = this.isHoveredOrFocused() ? PAGE_FORWARD_HIGHLIGHTED_SPRITE : PAGE_FORWARD_SPRITE;
      } else {
         local5_3_mca81d49ea3b29e14 = this.isHoveredOrFocused() ? PAGE_BACKWARD_HIGHLIGHTED_SPRITE : PAGE_BACKWARD_SPRITE;
      }

      arg0_mca81d49ea3b29e14.blitSprite(RenderType::guiTextured, local5_3_mca81d49ea3b29e14, this.getX(), this.getY(), 23, 13);
   }

   @Override
   public void playDownSound(SoundManager arg0_md7a4e8a93238a8e3) {
      if (this.playTurnSound) {
         arg0_md7a4e8a93238a8e3.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
      }
   }
}
