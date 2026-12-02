package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.UiStyleMath;
import sg.CornerRadii;
import sg.UiRenderer;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractTextAreaWidget extends AbstractScrollArea {
   private static final WidgetSprites BACKGROUND_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/text_field"), ResourceLocation.withDefaultNamespace("widget/text_field_highlighted")
   );
   private static final int INNER_PADDING = 4;

   @Override
   public void playDownSound(SoundManager arg0_m7c2660014c0fc509) {
   }

   @Override
   protected int scrollBarX() {
      return this.getRight();
   }

   protected void renderBorder(
      GuiGraphics arg0_mc05434a316765c87, int arg1_mc05434a316765c87, int arg2_mc05434a316765c87, int arg3_mc05434a316765c87, int arg4_mc05434a316765c87
   ) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         float local6_1_mc05434a316765c87 = sg.VanillaUiSkinRenderer.updateHover(this, this.isFocused());
         sg.UiRenderer.drawPanel(
            arg1_mc05434a316765c87,
            arg2_mc05434a316765c87,
            arg3_mc05434a316765c87,
            arg4_mc05434a316765c87,
            sg.CornerRadii.all(8.0F),
            1.0F,
            0.12F,
            sg.UiStyleMath.lerpColor(318767103, sg.UiStyleMath.scaleAlpha(-8210689, 0.7F), local6_1_mc05434a316765c87)
         );
      } else {
         ResourceLocation local6_3_mc05434a316765c87 = BACKGROUND_SPRITES.get(this.isActive(), this.isFocused());
         arg0_mc05434a316765c87.blitSprite(
            RenderType::guiTextured, local6_3_mc05434a316765c87, arg1_mc05434a316765c87, arg2_mc05434a316765c87, arg3_mc05434a316765c87, arg4_mc05434a316765c87
         );
      }
   }

   protected int getInnerLeft() {
      return this.getX() + this.innerPadding();
   }

   @Override
   public boolean isMouseOver(double arg0_m8d431f1b143e9e50, double arg1_m8d431f1b143e9e50) {
      return this.active
         && this.visible
         && arg0_m8d431f1b143e9e50 >= this.getX()
         && arg1_m8d431f1b143e9e50 >= this.getY()
         && arg0_m8d431f1b143e9e50 < this.getRight() + 6
         && arg1_m8d431f1b143e9e50 < this.getBottom();
   }

   protected abstract void renderContents(GuiGraphics var1, int var2, int var3, float var4);

   protected int innerPadding() {
      return 4;
   }

   protected int getInnerTop() {
      return this.getY() + this.innerPadding();
   }

   protected void renderDecorations(GuiGraphics arg0_m31df4f18c5d234a2) {
      this.renderScrollbar(arg0_m31df4f18c5d234a2);
   }

   @Override
   protected int contentHeight() {
      return this.getInnerHeight() + this.totalInnerPadding();
   }

   @Override
   public void renderWidget(GuiGraphics arg0_md2f8b10a304208cc, int arg1_md2f8b10a304208cc, int arg2_md2f8b10a304208cc, float arg3_md2f8b10a304208cc) {
      if (this.visible) {
         this.renderBackground(arg0_md2f8b10a304208cc);
         arg0_md2f8b10a304208cc.enableScissor(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1);
         arg0_md2f8b10a304208cc.pose().pushPose();
         arg0_md2f8b10a304208cc.pose().translate(0.0, -this.scrollAmount(), 0.0);
         this.renderContents(arg0_md2f8b10a304208cc, arg1_md2f8b10a304208cc, arg2_md2f8b10a304208cc, arg3_md2f8b10a304208cc);
         arg0_md2f8b10a304208cc.pose().popPose();
         arg0_md2f8b10a304208cc.disableScissor();
         this.renderDecorations(arg0_md2f8b10a304208cc);
      }
   }

   protected int totalInnerPadding() {
      return this.innerPadding() * 2;
   }

   public AbstractTextAreaWidget(
      int arg0_md7b163afed66e1b2, int arg1_md7b163afed66e1b2, int arg2_md7b163afed66e1b2, int arg3_md7b163afed66e1b2, Component arg4_md7b163afed66e1b2
   ) {
      super(arg0_md7b163afed66e1b2, arg1_md7b163afed66e1b2, arg2_md7b163afed66e1b2, arg3_md7b163afed66e1b2, arg4_md7b163afed66e1b2);
   }

   @Override
   public boolean mouseClicked(double arg0_m2c79f4b5400917bd, double arg1_m2c79f4b5400917bd, int arg2_m2c79f4b5400917bd) {
      boolean local6_1_m2c79f4b5400917bd = this.updateScrolling(arg0_m2c79f4b5400917bd, arg1_m2c79f4b5400917bd, arg2_m2c79f4b5400917bd);
      return super.mouseClicked(arg0_m2c79f4b5400917bd, arg1_m2c79f4b5400917bd, arg2_m2c79f4b5400917bd) || local6_1_m2c79f4b5400917bd;
   }

   protected boolean withinContentAreaTopBottom(int arg0_me3f707db1fe0b3cb, int arg1_me3f707db1fe0b3cb) {
      return arg1_me3f707db1fe0b3cb - this.scrollAmount() >= this.getY() && arg0_me3f707db1fe0b3cb - this.scrollAmount() <= this.getY() + this.height;
   }

   @Override
   public boolean keyPressed(int arg0_m1f15d8f98bb20ca0, int arg1_m1f15d8f98bb20ca0, int arg2_m1f15d8f98bb20ca0) {
      boolean local4_3_m1f15d8f98bb20ca0 = arg0_m1f15d8f98bb20ca0 == 265;
      boolean local5_6_m1f15d8f98bb20ca0 = arg0_m1f15d8f98bb20ca0 == 264;
      if (local4_3_m1f15d8f98bb20ca0 || local5_6_m1f15d8f98bb20ca0) {
         double local6_8_m1f15d8f98bb20ca0 = this.scrollAmount();
         this.setScrollAmount(this.scrollAmount() + (local4_3_m1f15d8f98bb20ca0 ? -1 : 1) * this.scrollRate());
         if (local6_8_m1f15d8f98bb20ca0 != this.scrollAmount()) {
            return true;
         }
      }

      return super.keyPressed(arg0_m1f15d8f98bb20ca0, arg1_m1f15d8f98bb20ca0, arg2_m1f15d8f98bb20ca0);
   }

   protected abstract int getInnerHeight();

   protected void renderBackground(GuiGraphics arg0_m47d76bec25d26346) {
      this.renderBorder(arg0_m47d76bec25d26346, this.getX(), this.getY(), this.getWidth(), this.getHeight());
   }
}
