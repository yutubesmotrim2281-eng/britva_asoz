package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractScrollArea extends AbstractWidget {
   public static final int SCROLLBAR_WIDTH = 6;
   private double scrollAmount;
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("widget/scroller");
   private static final ResourceLocation SCROLLER_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("widget/scroller_background");
   private boolean scrolling;

   protected int scrollBarX() {
      return this.getRight() - 6;
   }

   public double scrollAmount() {
      return this.scrollAmount;
   }

   @Override
   public void onRelease(double arg0_m86e7a470281bec1b, double arg1_m86e7a470281bec1b) {
      this.scrolling = false;
   }

   public int maxScrollAmount() {
      return Math.max(0, this.contentHeight() - this.height);
   }

   protected int scrollerHeight() {
      return Mth.clamp((int)((float)(this.height * this.height) / this.contentHeight()), 32, this.height - 8);
   }

   protected int scrollBarY() {
      return Math.max(this.getY(), (int)this.scrollAmount * (this.height - this.scrollerHeight()) / this.maxScrollAmount() + this.getY());
   }

   protected void renderScrollbar(GuiGraphics arg0_mad404b576bf93d30) {
      if (this.scrollbarVisible()) {
         int local2_1_mad404b576bf93d30 = this.scrollBarX();
         int local3_2_mad404b576bf93d30 = this.scrollerHeight();
         int local4_3_mad404b576bf93d30 = this.scrollBarY();
         if (sg.VanillaUiSkinRenderer.isActive()) {
            sg.VanillaUiSkinRenderer.drawScrollbar(local2_1_mad404b576bf93d30, this.getY(), this.getHeight(), local4_3_mad404b576bf93d30, local3_2_mad404b576bf93d30);
            return;
         }

         arg0_mad404b576bf93d30.blitSprite(RenderType::guiTextured, SCROLLER_BACKGROUND_SPRITE, local2_1_mad404b576bf93d30, this.getY(), 6, this.getHeight());
         arg0_mad404b576bf93d30.blitSprite(
            RenderType::guiTextured, SCROLLER_SPRITE, local2_1_mad404b576bf93d30, local4_3_mad404b576bf93d30, 6, local3_2_mad404b576bf93d30
         );
      }
   }

   protected abstract double scrollRate();

   protected boolean scrollbarVisible() {
      return this.maxScrollAmount() > 0;
   }

   public void setScrollAmount(double arg0_m315c10051f51781d) {
      this.scrollAmount = Mth.clamp(arg0_m315c10051f51781d, 0.0, this.maxScrollAmount());
   }

   public void refreshScrollAmount() {
      this.setScrollAmount(this.scrollAmount);
   }

   protected abstract int contentHeight();

   public AbstractScrollArea(
      int arg0_mca77a043b37595f3, int arg1_mca77a043b37595f3, int arg2_mca77a043b37595f3, int arg3_mca77a043b37595f3, Component arg4_mca77a043b37595f3
   ) {
      super(arg0_mca77a043b37595f3, arg1_mca77a043b37595f3, arg2_mca77a043b37595f3, arg3_mca77a043b37595f3, arg4_mca77a043b37595f3);
   }

   public boolean updateScrolling(double arg0_mb8bf1ff7d2cd39e8, double arg1_mb8bf1ff7d2cd39e8, int arg2_mb8bf1ff7d2cd39e8) {
      this.scrolling = this.scrollbarVisible()
         && this.isValidClickButton(arg2_mb8bf1ff7d2cd39e8)
         && arg0_mb8bf1ff7d2cd39e8 >= this.scrollBarX()
         && arg0_mb8bf1ff7d2cd39e8 <= this.scrollBarX() + 6
         && arg1_mb8bf1ff7d2cd39e8 >= this.getY()
         && arg1_mb8bf1ff7d2cd39e8 < this.getBottom();
      return this.scrolling;
   }

   @Override
   public boolean mouseScrolled(double arg0_me7a60d587ca5e2e9, double arg1_me7a60d587ca5e2e9, double arg2_me7a60d587ca5e2e9, double arg3_me7a60d587ca5e2e9) {
      if (!this.visible) {
         return false;
      }

      this.setScrollAmount(this.scrollAmount() - arg3_me7a60d587ca5e2e9 * this.scrollRate());
      return true;
   }

   @Override
   public boolean mouseDragged(
      double arg0_m1998158649392253, double arg1_m1998158649392253, int arg2_m1998158649392253, double arg3_m1998158649392253, double arg4_m1998158649392253
   ) {
      if (this.scrolling) {
         if (arg1_m1998158649392253 < this.getY()) {
            this.setScrollAmount(0.0);
         } else if (arg1_m1998158649392253 > this.getBottom()) {
            this.setScrollAmount(this.maxScrollAmount());
         } else {
            double local10_3_m1998158649392253 = Math.max(1, this.maxScrollAmount());
            int local12_4_m1998158649392253 = this.scrollerHeight();
            double local13_5_m1998158649392253 = Math.max(1.0, local10_3_m1998158649392253 / (this.height - local12_4_m1998158649392253));
            this.setScrollAmount(this.scrollAmount() + arg4_m1998158649392253 * local13_5_m1998158649392253);
         }

         return true;
      } else {
         return super.mouseDragged(arg0_m1998158649392253, arg1_m1998158649392253, arg2_m1998158649392253, arg3_m1998158649392253, arg4_m1998158649392253);
      }
   }
}
