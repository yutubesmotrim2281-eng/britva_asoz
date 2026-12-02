package net.minecraft.client.gui.screens.reporting;

import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.UUID;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.ChatReport;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportType;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChatReportScreen extends AbstractReportScreen<ChatReport.Builder> {
   private static final Component TITLE = Component.translatable("gui.chatReport.title");
   private static final Component SELECT_CHAT_MESSAGE = Component.translatable("gui.chatReport.select_chat");
   private MultiLineEditBox commentBox;
   private Button selectMessagesButton;
   private Button selectReasonButton;

   public ChatReportScreen(Screen arg0_mff526fd83fc5645a, ReportingContext arg1_mff526fd83fc5645a, ChatReport arg2_mff526fd83fc5645a) {
      this(arg0_mff526fd83fc5645a, arg1_mff526fd83fc5645a, new ChatReport.Builder(arg2_mff526fd83fc5645a, arg1_mff526fd83fc5645a.sender().reportLimits()));
   }

   public ChatReportScreen(Screen arg0_m4b603e51bed7f5c7, ReportingContext arg1_m4b603e51bed7f5c7, UUID arg2_m4b603e51bed7f5c7) {
      this(arg0_m4b603e51bed7f5c7, arg1_m4b603e51bed7f5c7, new ChatReport.Builder(arg2_m4b603e51bed7f5c7, arg1_m4b603e51bed7f5c7.sender().reportLimits()));
   }

   @Override
   protected void addContent() {
      this.selectMessagesButton = this.layout
         .addChild(
            Button.builder(
                  SELECT_CHAT_MESSAGE,
                  arg0_m8c0ffcbe2ef4eabf -> this.minecraft
                     .setScreen(new ChatSelectionScreen(this, this.reportingContext, this.reportBuilder, arg0_m81b24c68eabe14fe -> {
                        this.reportBuilder = arg0_m81b24c68eabe14fe;
                        this.onReportChanged();
                     }))
               )
               .width(280)
               .build()
         );
      this.selectReasonButton = Button.builder(
            SELECT_REASON,
            arg0_mf8fabd99030cafbf -> this.minecraft
               .setScreen(new ReportReasonSelectionScreen(this, this.reportBuilder.reason(), ReportType.CHAT, arg0_me646e46097741cf2 -> {
                  this.reportBuilder.setReason(arg0_me646e46097741cf2);
                  this.onReportChanged();
               }))
         )
         .width(280)
         .build();
      this.layout.addChild(CommonLayouts.labeledElement(this.font, this.selectReasonButton, OBSERVED_WHAT_LABEL));
      this.commentBox = this.createCommentBox(280, 72, arg0_m823211ccfdee870c -> {
         this.reportBuilder.setComments(arg0_m823211ccfdee870c);
         this.onReportChanged();
      });
      this.layout
         .addChild(
            CommonLayouts.labeledElement(this.font, this.commentBox, MORE_COMMENTS_LABEL, arg0_m741ff9135f0453cb -> arg0_m741ff9135f0453cb.paddingBottom(12))
         );
   }

   private ChatReportScreen(Screen arg0_m027e5d6896007ead, ReportingContext arg1_m027e5d6896007ead, ChatReport.Builder arg2_m027e5d6896007ead) {
      super(TITLE, arg0_m027e5d6896007ead, arg1_m027e5d6896007ead, arg2_m027e5d6896007ead);
   }

   @Override
   public boolean mouseReleased(double arg0_mcf49ec4f2e9450fa, double arg1_mcf49ec4f2e9450fa, int arg2_mcf49ec4f2e9450fa) {
      return super.mouseReleased(arg0_mcf49ec4f2e9450fa, arg1_mcf49ec4f2e9450fa, arg2_mcf49ec4f2e9450fa)
         ? true
         : this.commentBox.mouseReleased(arg0_mcf49ec4f2e9450fa, arg1_mcf49ec4f2e9450fa, arg2_mcf49ec4f2e9450fa);
   }

   @Override
   protected void onReportChanged() {
      IntSet local1_1_m3fa6bcfc39f002d5 = this.reportBuilder.reportedMessages();
      if (local1_1_m3fa6bcfc39f002d5.isEmpty()) {
         this.selectMessagesButton.setMessage(SELECT_CHAT_MESSAGE);
      } else {
         this.selectMessagesButton.setMessage(Component.translatable("gui.chatReport.selected_chat", local1_1_m3fa6bcfc39f002d5.size()));
      }

      ReportReason local2_4_m3fa6bcfc39f002d5 = this.reportBuilder.reason();
      if (local2_4_m3fa6bcfc39f002d5 != null) {
         this.selectReasonButton.setMessage(local2_4_m3fa6bcfc39f002d5.title());
      } else {
         this.selectReasonButton.setMessage(SELECT_REASON);
      }

      super.onReportChanged();
   }
}
