package net.minecraft.client.gui.screens.telemetry;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TelemetryInfoScreen extends Screen {
   private static final Component TITLE = Component.translatable("telemetry_info.screen.title");
   private static final Component DESCRIPTION = Component.translatable("telemetry_info.screen.description").withColor(-4539718);
   private static final Component BUTTON_PRIVACY_STATEMENT = Component.translatable("telemetry_info.button.privacy_statement");
   private static final Component BUTTON_GIVE_FEEDBACK = Component.translatable("telemetry_info.button.give_feedback");
   private static final Component BUTTON_VIEW_DATA = Component.translatable("telemetry_info.button.show_data");
   private static final Component CHECKBOX_OPT_IN = Component.translatable("telemetry_info.opt_in.description");
   private static final int SPACING = 8;
   private static final boolean EXTRA_TELEMETRY_AVAILABLE = Minecraft.getInstance().extraTelemetryAvailable();
   private final Screen lastScreen;
   private final Options options;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(
      this, 81, EXTRA_TELEMETRY_AVAILABLE ? 33 + Checkbox.getBoxSize(Minecraft.getInstance().font) : 33
   );
   @Nullable
   private TelemetryEventWidget telemetryEventWidget;
   @Nullable
   private MultiLineTextWidget description;
   private double savedScroll;

   private AbstractWidget createTelemetryCheckbox() {
      OptionInstance<Boolean> local1_1_me58b2c3cb352f64c = this.options.telemetryOptInExtra();
      return Checkbox.builder(CHECKBOX_OPT_IN, this.font).selected(local1_1_me58b2c3cb352f64c).onValueChange(this::onOptInChanged).build();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private void openDataFolder(Button arg0_me61eeb33b87e9f7a) {
      Util.getPlatform().openPath(this.minecraft.getTelemetryManager().getLogDirectory());
   }

   private void openFeedbackLink(Button arg0_m09ec3e0306b42a60) {
      ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.RELEASE_FEEDBACK);
   }

   @Override
   protected void repositionElements() {
      if (this.telemetryEventWidget != null) {
         this.telemetryEventWidget.setScrollAmount(this.savedScroll);
         this.telemetryEventWidget.setWidth(this.width - 40);
         this.telemetryEventWidget.setHeight(this.layout.getContentHeight());
         this.telemetryEventWidget.updateLayout();
      }

      if (this.description != null) {
         this.description.setMaxWidth(this.width - 16);
      }

      this.layout.arrangeElements();
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), DESCRIPTION);
   }

   private void onOptInChanged(AbstractWidget arg0_m1abccc38d526ba5e, boolean arg1_m1abccc38d526ba5e) {
      if (this.telemetryEventWidget != null) {
         this.telemetryEventWidget.onOptInChanged(arg1_m1abccc38d526ba5e);
      }
   }

   @Override
   protected void init() {
      LinearLayout local1_1_mbac120fcdb23a2b6 = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
      local1_1_mbac120fcdb23a2b6.defaultCellSetting().alignHorizontallyCenter();
      local1_1_mbac120fcdb23a2b6.addChild(new StringWidget(TITLE, this.font));
      this.description = local1_1_mbac120fcdb23a2b6.addChild(new MultiLineTextWidget(DESCRIPTION, this.font).setCentered(true));
      LinearLayout local2_2_mbac120fcdb23a2b6 = local1_1_mbac120fcdb23a2b6.addChild(LinearLayout.horizontal().spacing(8));
      local2_2_mbac120fcdb23a2b6.addChild(Button.builder(BUTTON_PRIVACY_STATEMENT, this::openPrivacyStatementLink).build());
      local2_2_mbac120fcdb23a2b6.addChild(Button.builder(BUTTON_GIVE_FEEDBACK, this::openFeedbackLink).build());
      LinearLayout local3_3_mbac120fcdb23a2b6 = this.layout.addToFooter(LinearLayout.vertical().spacing(4));
      if (EXTRA_TELEMETRY_AVAILABLE) {
         local3_3_mbac120fcdb23a2b6.addChild(this.createTelemetryCheckbox());
      }

      LinearLayout local4_5_mbac120fcdb23a2b6 = local3_3_mbac120fcdb23a2b6.addChild(LinearLayout.horizontal().spacing(8));
      local4_5_mbac120fcdb23a2b6.addChild(Button.builder(BUTTON_VIEW_DATA, this::openDataFolder).build());
      local4_5_mbac120fcdb23a2b6.addChild(Button.builder(CommonComponents.GUI_DONE, arg0_mb494d4ce04271c3f -> this.onClose()).build());
      LinearLayout local5_6_mbac120fcdb23a2b6 = this.layout.addToContents(LinearLayout.vertical().spacing(8));
      this.telemetryEventWidget = local5_6_mbac120fcdb23a2b6.addChild(
         new TelemetryEventWidget(0, 0, this.width - 40, this.layout.getContentHeight(), this.font)
      );
      this.telemetryEventWidget.setOnScrolledListener(arg0_m19bec7387fb965fe -> this.savedScroll = arg0_m19bec7387fb965fe);
      this.layout.visitWidgets(arg0_mcd31cb29b2165ea6 -> {
         AbstractWidget local2_1_mcd31cb29b2165ea6 = this.addRenderableWidget(arg0_mcd31cb29b2165ea6);
      });
      this.repositionElements();
   }

   public TelemetryInfoScreen(Screen arg0_md8e40cb6343207cd, Options arg1_md8e40cb6343207cd) {
      super(TITLE);
      this.lastScreen = arg0_md8e40cb6343207cd;
      this.options = arg1_md8e40cb6343207cd;
   }

   @Override
   protected void setInitialFocus() {
      if (this.telemetryEventWidget != null) {
         this.setInitialFocus(this.telemetryEventWidget);
      }
   }

   private void openPrivacyStatementLink(Button arg0_m8bbe775297b8b23c) {
      ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.PRIVACY_STATEMENT);
   }
}
