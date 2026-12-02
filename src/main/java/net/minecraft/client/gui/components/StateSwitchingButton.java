package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StateSwitchingButton extends AbstractWidget {
   @Nullable
   protected WidgetSprites sprites;
   protected boolean isStateTriggered;

   public boolean isStateTriggered() {
      return this.isStateTriggered;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m4ea76fe438d90950, int arg1_m4ea76fe438d90950, int arg2_m4ea76fe438d90950, float arg3_m4ea76fe438d90950) {
      if (this.sprites != null) {
         arg0_m4ea76fe438d90950.blitSprite(
            RenderType::guiTextured, this.sprites.get(this.isStateTriggered, this.isHoveredOrFocused()), this.getX(), this.getY(), this.width, this.height
         );
      }
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_m968968f2c0d3e929) {
      this.defaultButtonNarrationText(arg0_m968968f2c0d3e929);
   }

   public StateSwitchingButton(
      int arg0_mc767d89730a9bd83, int arg1_mc767d89730a9bd83, int arg2_mc767d89730a9bd83, int arg3_mc767d89730a9bd83, boolean arg4_mc767d89730a9bd83
   ) {
      super(arg0_mc767d89730a9bd83, arg1_mc767d89730a9bd83, arg2_mc767d89730a9bd83, arg3_mc767d89730a9bd83, CommonComponents.EMPTY);
      this.isStateTriggered = arg4_mc767d89730a9bd83;
   }

   public void setStateTriggered(boolean arg0_m75aea19bb7c0a771) {
      this.isStateTriggered = arg0_m75aea19bb7c0a771;
   }

   public void initTextureValues(WidgetSprites arg0_meb33602e76dbe623) {
      this.sprites = arg0_meb33602e76dbe623;
   }
}
