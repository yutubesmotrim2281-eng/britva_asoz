package net.minecraft.client.gui.screens.reporting;

import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.WarningScreen;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ThrowingComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractReportScreen<B extends Report.Builder<?>> extends Screen {
   private static final Component REPORT_SENT_MESSAGE = Component.translatable("gui.abuseReport.report_sent_msg");
   private static final Component REPORT_SENDING_TITLE = Component.translatable("gui.abuseReport.sending.title").withStyle(ChatFormatting.BOLD);
   private static final Component REPORT_SENT_TITLE = Component.translatable("gui.abuseReport.sent.title").withStyle(ChatFormatting.BOLD);
   private static final Component REPORT_ERROR_TITLE = Component.translatable("gui.abuseReport.error.title").withStyle(ChatFormatting.BOLD);
   private static final Component REPORT_SEND_GENERIC_ERROR = Component.translatable("gui.abuseReport.send.generic_error");
   protected static final Component SEND_REPORT = Component.translatable("gui.abuseReport.send");
   protected static final Component OBSERVED_WHAT_LABEL = Component.translatable("gui.abuseReport.observed_what");
   protected static final Component SELECT_REASON = Component.translatable("gui.abuseReport.select_reason");
   private static final Component DESCRIBE_PLACEHOLDER = Component.translatable("gui.abuseReport.describe");
   protected static final Component MORE_COMMENTS_LABEL = Component.translatable("gui.abuseReport.more_comments");
   private static final Component MORE_COMMENTS_NARRATION = Component.translatable("gui.abuseReport.comments");
   private static final Component ATTESTATION_CHECKBOX = Component.translatable("gui.abuseReport.attestation");
   protected static final int BUTTON_WIDTH = 120;
   protected static final int MARGIN = 20;
   protected static final int SCREEN_WIDTH = 280;
   protected static final int SPACING = 8;
   private static final Logger LOGGER = LogUtils.getLogger();
   protected final Screen lastScreen;
   protected final ReportingContext reportingContext;
   protected final LinearLayout layout = LinearLayout.vertical().spacing(8);
   protected B reportBuilder;
   private Checkbox attestation;
   protected Button sendButton;

   protected void createFooter() {
      this.attestation = this.layout
         .addChild(
            Checkbox.builder(ATTESTATION_CHECKBOX, this.font)
               .selected(this.reportBuilder.attested())
               .maxWidth(280)
               .onValueChange((arg0_ma9adbd2161414b03, arg1_ma9adbd2161414b03) -> {
                  this.reportBuilder.setAttested(arg1_ma9adbd2161414b03);
                  this.onReportChanged();
               })
               .build()
         );
      LinearLayout local1_1_mf676684304d821d5 = this.layout.addChild(LinearLayout.horizontal().spacing(8));
      local1_1_mf676684304d821d5.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_m928c3b8c9841734b -> this.onClose()).width(120).build());
      this.sendButton = local1_1_mf676684304d821d5.addChild(Button.builder(SEND_REPORT, arg0_m9ea2ce3b84d88174 -> this.sendReport()).width(120).build());
   }

   @Override
   public void onClose() {
      if (this.reportBuilder.hasContent()) {
         this.minecraft.setScreen(new AbstractReportScreen.DiscardReportWarningScreen());
      } else {
         this.minecraft.setScreen(this.lastScreen);
      }
   }

   void clearDraft() {
      this.reportingContext.setReportDraft(null);
   }

   protected AbstractReportScreen(
      Component arg0_m3d123403ad9a7b3e, Screen arg1_m3d123403ad9a7b3e, ReportingContext arg2_m3d123403ad9a7b3e, B arg3_m3d123403ad9a7b3e
   ) {
      super(arg0_m3d123403ad9a7b3e);
      this.lastScreen = arg1_m3d123403ad9a7b3e;
      this.reportingContext = arg2_m3d123403ad9a7b3e;
      this.reportBuilder = arg3_m3d123403ad9a7b3e;
   }

   void saveDraft() {
      if (this.reportBuilder.hasContent()) {
         this.reportingContext.setReportDraft(this.reportBuilder.report().copy());
      }
   }

   protected MultiLineEditBox createCommentBox(int arg0_m48a32baf315b4c60, int arg1_m48a32baf315b4c60, Consumer<String> arg2_m48a32baf315b4c60) {
      AbuseReportLimits local4_1_m48a32baf315b4c60 = this.reportingContext.sender().reportLimits();
      MultiLineEditBox local5_2_m48a32baf315b4c60 = new MultiLineEditBox(
         this.font, 0, 0, arg0_m48a32baf315b4c60, arg1_m48a32baf315b4c60, DESCRIBE_PLACEHOLDER, MORE_COMMENTS_NARRATION
      );
      local5_2_m48a32baf315b4c60.setValue(this.reportBuilder.comments());
      local5_2_m48a32baf315b4c60.setCharacterLimit(local4_1_m48a32baf315b4c60.maxOpinionCommentsLength());
      local5_2_m48a32baf315b4c60.setValueListener(arg2_m48a32baf315b4c60);
      return local5_2_m48a32baf315b4c60;
   }

   @Override
   public void removed() {
      this.saveDraft();
      super.removed();
   }

   protected void createHeader() {
      this.layout.addChild(new StringWidget(this.title, this.font));
   }

   @Override
   protected void init() {
      this.layout.defaultCellSetting().alignHorizontallyCenter();
      this.createHeader();
      this.addContent();
      this.createFooter();
      this.onReportChanged();
      this.layout.visitWidgets(arg0_m242df1db7613cd35 -> {
         AbstractWidget local2_1_m242df1db7613cd35 = this.addRenderableWidget(arg0_m242df1db7613cd35);
      });
      this.repositionElements();
   }

   private void onReportSendError(Throwable arg0_m49bdb04d4722835f) {
      LOGGER.error("Encountered error while sending abuse report", arg0_m49bdb04d4722835f);
      Component local2_2_m49bdb04d4722835f;
      if (arg0_m49bdb04d4722835f.getCause() instanceof ThrowingComponent local3_1_m49bdb04d4722835f) {
         local2_2_m49bdb04d4722835f = local3_1_m49bdb04d4722835f.getComponent();
      } else {
         local2_2_m49bdb04d4722835f = REPORT_SEND_GENERIC_ERROR;
      }

      this.displayReportSendError(local2_2_m49bdb04d4722835f);
   }

   private void onReportSendSuccess() {
      this.clearDraft();
      this.minecraft
         .setScreen(
            GenericWaitingScreen.createCompleted(REPORT_SENT_TITLE, REPORT_SENT_MESSAGE, CommonComponents.GUI_DONE, () -> this.minecraft.setScreen(null))
         );
   }

   protected void onReportChanged() {
      Report.CannotBuildReason local1_1_m8629b154e1fbdbdf = this.reportBuilder.checkBuildable();
      this.sendButton.active = local1_1_m8629b154e1fbdbdf == null && this.attestation.selected();
      this.sendButton.setTooltip(Optionull.map(local1_1_m8629b154e1fbdbdf, Report.CannotBuildReason::tooltip));
   }

   protected abstract void addContent();

   protected void sendReport() {
      this.reportBuilder
         .build(this.reportingContext)
         .ifLeft(
            arg0_md111657c64f3e178 -> {
               CompletableFuture<?> local2_1_md111657c64f3e178 = this.reportingContext
                  .sender()
                  .send(arg0_md111657c64f3e178.id(), arg0_md111657c64f3e178.reportType(), arg0_md111657c64f3e178.report());
               this.minecraft.setScreen(GenericWaitingScreen.createWaiting(REPORT_SENDING_TITLE, CommonComponents.GUI_CANCEL, () -> {
                  this.minecraft.setScreen(this);
                  local2_1_md111657c64f3e178.cancel(true);
               }));
               local2_1_md111657c64f3e178.handleAsync((arg0_m0f1f9174a0e025bb, arg1_m0f1f9174a0e025bb) -> {
                  if (arg1_m0f1f9174a0e025bb == null) {
                     this.onReportSendSuccess();
                  } else {
                     if (arg1_m0f1f9174a0e025bb instanceof CancellationException) {
                        return null;
                     }

                     this.onReportSendError(arg1_m0f1f9174a0e025bb);
                  }

                  return null;
               }, this.minecraft);
            }
         )
         .ifRight(arg0_m9751eefed99182df -> this.displayReportSendError(arg0_m9751eefed99182df.message()));
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   private void displayReportSendError(Component arg0_m8003ee2963cb74b0) {
      Component local2_1_m8003ee2963cb74b0 = arg0_m8003ee2963cb74b0.copy().withStyle(ChatFormatting.RED);
      this.minecraft
         .setScreen(
            GenericWaitingScreen.createCompleted(
               REPORT_ERROR_TITLE, local2_1_m8003ee2963cb74b0, CommonComponents.GUI_BACK, () -> this.minecraft.setScreen(this)
            )
         );
   }

   @OnlyIn(Dist.CLIENT)
   class DiscardReportWarningScreen extends WarningScreen {
      private static final Component TITLE = Component.translatable("gui.abuseReport.discard.title").withStyle(ChatFormatting.BOLD);
      private static final Component MESSAGE = Component.translatable("gui.abuseReport.discard.content");
      private static final Component RETURN = Component.translatable("gui.abuseReport.discard.return");
      private static final Component DRAFT = Component.translatable("gui.abuseReport.discard.draft");
      private static final Component DISCARD = Component.translatable("gui.abuseReport.discard.discard");

      @Override
      public void onClose() {
         this.minecraft.setScreen(AbstractReportScreen.this);
      }

      @Override
      protected Layout addFooterButtons() {
         LinearLayout var1 = LinearLayout.vertical().spacing(8);
         var1.defaultCellSetting().alignHorizontallyCenter();
         LinearLayout var2 = var1.addChild(LinearLayout.horizontal().spacing(8));
         var2.addChild(Button.builder(RETURN, var1x -> this.onClose()).build());
         var2.addChild(Button.builder(DRAFT, var1x -> {
            AbstractReportScreen.this.saveDraft();
            this.minecraft.setScreen(AbstractReportScreen.this.lastScreen);
         }).build());
         var1.addChild(Button.builder(DISCARD, var1x -> {
            AbstractReportScreen.this.clearDraft();
            this.minecraft.setScreen(AbstractReportScreen.this.lastScreen);
         }).build());
         return var1;
      }

      @Override
      public boolean shouldCloseOnEsc() {
         return false;
      }

      protected DiscardReportWarningScreen() {
         super(TITLE, MESSAGE, MESSAGE);
      }
   }
}
