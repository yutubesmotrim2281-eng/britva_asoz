package net.minecraft.client.gui.screens;

import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GenericMessageScreen extends Screen {
   @Nullable
   private FocusableTextWidget textWidget;

   @Override
   protected boolean shouldNarrateNavigation() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m4d9c7f4cde13ae7f, int arg1_m4d9c7f4cde13ae7f, int arg2_m4d9c7f4cde13ae7f, float arg3_m4d9c7f4cde13ae7f) {
   }

   @Override
   public void render(GuiGraphics arg0_m6ba9115a22cd8eca, int arg1_m6ba9115a22cd8eca, int arg2_m6ba9115a22cd8eca, float arg3_m6ba9115a22cd8eca) {
      sg.LoadingScreenRenderer.renderProgress(arg0_m6ba9115a22cd8eca, this.width, this.height, sg.LoadingScreenRenderer.statusLabel(this.title), "", -1.0F);
   }

   @Override
   protected void init() {
      this.textWidget = this.addRenderableWidget(new FocusableTextWidget(this.width, this.title, this.font, 12));
      this.repositionElements();
   }

   public GenericMessageScreen(Component arg0_m596b5a7cd2dd5d45) {
      super(arg0_m596b5a7cd2dd5d45);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   protected void repositionElements() {
      if (this.textWidget != null) {
         this.textWidget.containWithin(this.width);
         this.textWidget.setPosition(this.width / 2 - this.textWidget.getWidth() / 2, this.height / 2 - 4);
      }
   }
}
