package net.minecraft.client.gui.screens;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.LoadingScreenRenderer;
import sg.AutoRejoinController;

@OnlyIn(Dist.CLIENT)
public class DisconnectedScreen extends Screen {
   private static final Component TO_SERVER_LIST = Component.translatable("gui.toMenu");
   private static final Component TO_TITLE = Component.translatable("gui.toTitle");
   private static final Component REPORT_TO_SERVER_TITLE = Component.translatable("gui.report_to_server");
   private static final Component OPEN_REPORT_DIR_TITLE = Component.translatable("gui.open_report_dir");
   private final Screen parent;
   private final DisconnectionDetails details;
   private final Component buttonText;
   private final LinearLayout layout = LinearLayout.vertical();

   public DisconnectedScreen(Screen arg0_m21d28359ea73c0e3, Component arg1_m21d28359ea73c0e3, Component arg2_m21d28359ea73c0e3) {
      this(arg0_m21d28359ea73c0e3, arg1_m21d28359ea73c0e3, new DisconnectionDetails(arg2_m21d28359ea73c0e3));
   }

   public DisconnectedScreen(
      Screen arg0_m17ace11d3467ab73, Component arg1_m17ace11d3467ab73, Component arg2_m17ace11d3467ab73, Component arg3_m17ace11d3467ab73
   ) {
      this(arg0_m17ace11d3467ab73, arg1_m17ace11d3467ab73, new DisconnectionDetails(arg2_m17ace11d3467ab73), arg3_m17ace11d3467ab73);
   }

   public DisconnectedScreen(Screen arg0_meddab7a12b9471b1, Component arg1_meddab7a12b9471b1, DisconnectionDetails arg2_meddab7a12b9471b1) {
      this(arg0_meddab7a12b9471b1, arg1_meddab7a12b9471b1, arg2_meddab7a12b9471b1, TO_SERVER_LIST);
   }

   @Override
   protected void init() {
      this.layout.defaultCellSetting().alignHorizontallyCenter().padding(2);
      this.details
         .bugReportLink()
         .ifPresent(
            arg0_m84f75cc7a780644b -> this.layout
               .addChild(Button.builder(REPORT_TO_SERVER_TITLE, ConfirmLinkScreen.confirmLink(this, arg0_m84f75cc7a780644b, false)).width(200).build())
         );
      this.details
         .report()
         .ifPresent(
            arg0_m0fe26c1eb74d7ae5 -> this.layout
               .addChild(
                  Button.builder(OPEN_REPORT_DIR_TITLE, arg1_m9efb0282e776026f -> Util.getPlatform().openPath(arg0_m0fe26c1eb74d7ae5.getParent()))
                     .width(200)
                     .build()
               )
         );
      Button local1_1_me8656da680a7e502;
      if (this.minecraft.allowsMultiplayer()) {
         local1_1_me8656da680a7e502 = Button.builder(this.buttonText, arg0_m1016be1ada055170 -> this.minecraft.setScreen(this.parent)).width(200).build();
      } else {
         local1_1_me8656da680a7e502 = Button.builder(TO_TITLE, arg0_m91c696732e0e26ba -> this.minecraft.setScreen(new TitleScreen())).width(200).build();
      }

      this.layout.addChild(local1_1_me8656da680a7e502);
      this.layout.arrangeElements();
      this.layout.visitWidgets(this::addRenderableWidget);
      this.repositionElements();
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   protected void repositionElements() {
      FrameLayout.centerInRectangle(this.layout, 0, (int)(this.height * 0.58F), this.width, (int)(this.height * 0.3F));
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.title, this.details.reason());
   }

   public Component britvaReason() {
      return this.details.reason();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m83c6eb6f3f56e21b, int arg1_m83c6eb6f3f56e21b, int arg2_m83c6eb6f3f56e21b, float arg3_m83c6eb6f3f56e21b) {
   }

   public DisconnectedScreen(
      Screen arg0_m0ffef26c3f423ab6, Component arg1_m0ffef26c3f423ab6, DisconnectionDetails arg2_m0ffef26c3f423ab6, Component arg3_m0ffef26c3f423ab6
   ) {
      super(arg1_m0ffef26c3f423ab6);
      this.parent = arg0_m0ffef26c3f423ab6;
      this.details = arg2_m0ffef26c3f423ab6;
      this.buttonText = arg3_m0ffef26c3f423ab6;
   }

   @Override
   public void render(GuiGraphics arg0_md6e7dc45aba03fce, int arg1_md6e7dc45aba03fce, int arg2_md6e7dc45aba03fce, float arg3_md6e7dc45aba03fce) {
      sg.LoadingScreenRenderer.renderMessage(
         arg0_md6e7dc45aba03fce,
         this.width,
         this.height,
         sg.LoadingScreenRenderer.statusLabel(this.title),
         sg.LoadingScreenRenderer.statusLabel(this.details.reason()),
         this.height * 0.4F
      );
      super.render(arg0_md6e7dc45aba03fce, arg1_md6e7dc45aba03fce, arg2_md6e7dc45aba03fce, arg3_md6e7dc45aba03fce);
      long local5_1_md6e7dc45aba03fce = sg.AutoRejoinController.secondsUntilRetry();
      if (local5_1_md6e7dc45aba03fce >= 0L) {
         arg0_md6e7dc45aba03fce.drawCenteredString(
            this.font,
            "Перезаход через " + local5_1_md6e7dc45aba03fce + " с (попытка " + sg.AutoRejoinController.getNextAttemptNumber() + " из 12)",
            this.width / 2,
            (int)(this.height * 0.52F),
            -5592406
         );
      }
   }
}
