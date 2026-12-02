package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DatapackLoadFailureScreen extends Screen {
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   private final Runnable cancelCallback;
   private final Runnable safeModeCallback;

   @Override
   protected void init() {
      super.init();
      this.message = MultiLineLabel.create(this.font, this.getTitle(), this.width - 50);
      this.addRenderableWidget(
         Button.builder(Component.translatable("datapackFailure.safeMode"), arg0_m8e42b325c7365f16 -> this.safeModeCallback.run())
            .bounds(this.width / 2 - 155, this.height / 6 + 96, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_mc0af41187656a898 -> this.cancelCallback.run())
            .bounds(this.width / 2 - 155 + 160, this.height / 6 + 96, 150, 20)
            .build()
      );
   }

   public DatapackLoadFailureScreen(Runnable arg0_m67a07eedb1663749, Runnable arg1_m67a07eedb1663749) {
      super(Component.translatable("datapackFailure.title"));
      this.cancelCallback = arg0_m67a07eedb1663749;
      this.safeModeCallback = arg1_m67a07eedb1663749;
   }

   @Override
   public void render(GuiGraphics arg0_m5649bdb1007e2566, int arg1_m5649bdb1007e2566, int arg2_m5649bdb1007e2566, float arg3_m5649bdb1007e2566) {
      super.render(arg0_m5649bdb1007e2566, arg1_m5649bdb1007e2566, arg2_m5649bdb1007e2566, arg3_m5649bdb1007e2566);
      this.message.renderCentered(arg0_m5649bdb1007e2566, this.width / 2, 70);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }
}
