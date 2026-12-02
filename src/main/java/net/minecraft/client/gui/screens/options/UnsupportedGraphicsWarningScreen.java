package net.minecraft.client.gui.screens.options;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UnsupportedGraphicsWarningScreen extends Screen {
   private static final int BUTTON_PADDING = 20;
   private static final int BUTTON_MARGIN = 5;
   private static final int BUTTON_HEIGHT = 20;
   private final Component narrationMessage;
   private final List<Component> message;
   private final ImmutableList<UnsupportedGraphicsWarningScreen.ButtonOption> buttonOptions;
   private MultiLineLabel messageLines = MultiLineLabel.EMPTY;
   private int contentTop;
   private int buttonWidth;

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public void render(GuiGraphics arg0_m0791fe7d54a2bd7e, int arg1_m0791fe7d54a2bd7e, int arg2_m0791fe7d54a2bd7e, float arg3_m0791fe7d54a2bd7e) {
      super.render(arg0_m0791fe7d54a2bd7e, arg1_m0791fe7d54a2bd7e, arg2_m0791fe7d54a2bd7e, arg3_m0791fe7d54a2bd7e);
      arg0_m0791fe7d54a2bd7e.drawCenteredString(this.font, this.title, this.width / 2, this.contentTop - 18, -1);
      this.messageLines.renderCentered(arg0_m0791fe7d54a2bd7e, this.width / 2, this.contentTop);
   }

   @Override
   public Component getNarrationMessage() {
      return this.narrationMessage;
   }

   public UnsupportedGraphicsWarningScreen(
      Component arg0_ma93136e8fa0e7103,
      List<Component> arg1_ma93136e8fa0e7103,
      ImmutableList<UnsupportedGraphicsWarningScreen.ButtonOption> arg2_ma93136e8fa0e7103
   ) {
      super(arg0_ma93136e8fa0e7103);
      this.message = arg1_ma93136e8fa0e7103;
      this.narrationMessage = CommonComponents.joinForNarration(
         arg0_ma93136e8fa0e7103, ComponentUtils.formatList(arg1_ma93136e8fa0e7103, CommonComponents.EMPTY)
      );
      this.buttonOptions = arg2_ma93136e8fa0e7103;
   }

   @Override
   public void init() {
      for (UnsupportedGraphicsWarningScreen.ButtonOption local2_2_m215154c92c27bfa2 : this.buttonOptions) {
         this.buttonWidth = Math.max(this.buttonWidth, 20 + this.font.width(local2_2_m215154c92c27bfa2.message) + 20);
      }

      int local1_5_m215154c92c27bfa2 = 5 + this.buttonWidth + 5;
      int local2_6_m215154c92c27bfa2 = local1_5_m215154c92c27bfa2 * this.buttonOptions.size();
      this.messageLines = MultiLineLabel.create(this.font, local2_6_m215154c92c27bfa2, this.message.toArray(new Component[0]));
      int local3_7_m215154c92c27bfa2 = this.messageLines.getLineCount() * 9;
      this.contentTop = (int)(this.height / 2.0 - local3_7_m215154c92c27bfa2 / 2.0);
      int local4_8_m215154c92c27bfa2 = this.contentTop + local3_7_m215154c92c27bfa2 + 18;
      int local5_9_m215154c92c27bfa2 = (int)(this.width / 2.0 - local2_6_m215154c92c27bfa2 / 2.0);

      for (UnsupportedGraphicsWarningScreen.ButtonOption local7_11_m215154c92c27bfa2 : this.buttonOptions) {
         this.addRenderableWidget(
            Button.builder(local7_11_m215154c92c27bfa2.message, local7_11_m215154c92c27bfa2.onPress)
               .bounds(local5_9_m215154c92c27bfa2, local4_8_m215154c92c27bfa2, this.buttonWidth, 20)
               .build()
         );
         local5_9_m215154c92c27bfa2 += local1_5_m215154c92c27bfa2;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static final class ButtonOption {
      final Component message;
      final Button.OnPress onPress;

      public ButtonOption(Component var1, Button.OnPress var2) {
         this.message = var1;
         this.onPress = var2;
      }
   }
}
