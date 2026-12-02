package net.minecraft.client.gui.screens.reporting;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.ChatTrustLevel;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.client.multiplayer.chat.report.ChatReport;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChatSelectionScreen extends Screen {
   static final ResourceLocation CHECKMARK_SPRITE = ResourceLocation.withDefaultNamespace("icon/checkmark");
   private static final Component TITLE = Component.translatable("gui.chatSelection.title");
   private static final Component CONTEXT_INFO = Component.translatable("gui.chatSelection.context");
   @Nullable
   private final Screen lastScreen;
   private final ReportingContext reportingContext;
   private Button confirmSelectedButton;
   private MultiLineLabel contextInfoLabel;
   @Nullable
   private ChatSelectionScreen.ChatSelectionList chatSelectionList;
   final ChatReport.Builder report;
   private final Consumer<ChatReport.Builder> onSelected;
   private ChatSelectionLogFiller chatLogFiller;

   void onReachedScrollTop() {
      this.extendLog();
   }

   @Override
   protected void init() {
      this.chatLogFiller = new ChatSelectionLogFiller(this.reportingContext, this::canReport);
      this.contextInfoLabel = MultiLineLabel.create(this.font, CONTEXT_INFO, this.width - 16);
      this.chatSelectionList = this.addRenderableWidget(
         new ChatSelectionScreen.ChatSelectionList(this.minecraft, (this.contextInfoLabel.getLineCount() + 1) * 9)
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m4a9229592c72ef50 -> this.onClose()).bounds(this.width / 2 - 155, this.height - 32, 150, 20).build()
      );
      this.confirmSelectedButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, arg0_m287d94921f88a7c1 -> {
         this.onSelected.accept(this.report);
         this.onClose();
      }).bounds(this.width / 2 - 155 + 160, this.height - 32, 150, 20).build());
      this.updateConfirmSelectedButton();
      this.extendLog();
      this.chatSelectionList.setScrollAmount(this.chatSelectionList.maxScrollAmount());
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), CONTEXT_INFO);
   }

   private boolean canReport(LoggedChatMessage arg0_m20b838b9a87c950a) {
      return arg0_m20b838b9a87c950a.canReport(this.report.reportedProfileId());
   }

   @Override
   public void render(GuiGraphics arg0_m7b06c0c0d1a28e9e, int arg1_m7b06c0c0d1a28e9e, int arg2_m7b06c0c0d1a28e9e, float arg3_m7b06c0c0d1a28e9e) {
      super.render(arg0_m7b06c0c0d1a28e9e, arg1_m7b06c0c0d1a28e9e, arg2_m7b06c0c0d1a28e9e, arg3_m7b06c0c0d1a28e9e);
      arg0_m7b06c0c0d1a28e9e.drawCenteredString(this.font, this.title, this.width / 2, 10, -1);
      AbuseReportLimits local5_1_m7b06c0c0d1a28e9e = this.reportingContext.sender().reportLimits();
      int local6_2_m7b06c0c0d1a28e9e = this.report.reportedMessages().size();
      int local7_3_m7b06c0c0d1a28e9e = local5_1_m7b06c0c0d1a28e9e.maxReportedMessageCount();
      Component local8_4_m7b06c0c0d1a28e9e = Component.translatable("gui.chatSelection.selected", local6_2_m7b06c0c0d1a28e9e, local7_3_m7b06c0c0d1a28e9e);
      arg0_m7b06c0c0d1a28e9e.drawCenteredString(this.font, local8_4_m7b06c0c0d1a28e9e, this.width / 2, 26, -1);
      this.contextInfoLabel.renderCentered(arg0_m7b06c0c0d1a28e9e, this.width / 2, this.chatSelectionList.getFooterTop());
   }

   public ChatSelectionScreen(
      @Nullable Screen arg0_m1df906ff23b8b456,
      ReportingContext arg1_m1df906ff23b8b456,
      ChatReport.Builder arg2_m1df906ff23b8b456,
      Consumer<ChatReport.Builder> arg3_m1df906ff23b8b456
   ) {
      super(TITLE);
      this.lastScreen = arg0_m1df906ff23b8b456;
      this.reportingContext = arg1_m1df906ff23b8b456;
      this.report = arg2_m1df906ff23b8b456.copy();
      this.onSelected = arg3_m1df906ff23b8b456;
   }

   void updateConfirmSelectedButton() {
      this.confirmSelectedButton.active = !this.report.reportedMessages().isEmpty();
   }

   private void extendLog() {
      int local1_1_m2349068d5d8789e6 = this.chatSelectionList.getMaxVisibleEntries();
      this.chatLogFiller.fillNextPage(local1_1_m2349068d5d8789e6, this.chatSelectionList);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @OnlyIn(Dist.CLIENT)
   public class ChatSelectionList extends ObjectSelectionList<ChatSelectionScreen.ChatSelectionList.Entry> implements ChatSelectionLogFiller.Output {
      @Nullable
      private ChatSelectionScreen.ChatSelectionList.Heading previousHeading;

      private boolean shouldHighlightEntry(ChatSelectionScreen.ChatSelectionList.Entry arg0_m912def639add16a2) {
         if (arg0_m912def639add16a2.canSelect()) {
            boolean local2_3_m912def639add16a2 = this.getSelected() == arg0_m912def639add16a2;
            boolean local3_6_m912def639add16a2 = this.getSelected() == null;
            boolean local4_9_m912def639add16a2 = this.getHovered() == arg0_m912def639add16a2;
            return local2_3_m912def639add16a2 || local3_6_m912def639add16a2 && local4_9_m912def639add16a2 && arg0_m912def639add16a2.canReport();
         } else {
            return false;
         }
      }

      @Override
      protected void renderItem(
         GuiGraphics arg0_mcd0097806b365d8e,
         int arg1_mcd0097806b365d8e,
         int arg2_mcd0097806b365d8e,
         float arg3_mcd0097806b365d8e,
         int arg4_mcd0097806b365d8e,
         int arg5_mcd0097806b365d8e,
         int arg6_mcd0097806b365d8e,
         int arg7_mcd0097806b365d8e,
         int arg8_mcd0097806b365d8e
      ) {
         ChatSelectionScreen.ChatSelectionList.Entry local10_1_mcd0097806b365d8e = this.getEntry(arg4_mcd0097806b365d8e);
         if (this.shouldHighlightEntry(local10_1_mcd0097806b365d8e)) {
            boolean local11_4_mcd0097806b365d8e = this.getSelected() == local10_1_mcd0097806b365d8e;
            int local12_7_mcd0097806b365d8e = this.isFocused() && local11_4_mcd0097806b365d8e ? -1 : -8355712;
            this.renderSelection(
               arg0_mcd0097806b365d8e, arg6_mcd0097806b365d8e, arg7_mcd0097806b365d8e, arg8_mcd0097806b365d8e, local12_7_mcd0097806b365d8e, -16777216
            );
         }

         local10_1_mcd0097806b365d8e.render(
            arg0_mcd0097806b365d8e,
            arg4_mcd0097806b365d8e,
            arg6_mcd0097806b365d8e,
            arg5_mcd0097806b365d8e,
            arg7_mcd0097806b365d8e,
            arg8_mcd0097806b365d8e,
            arg1_mcd0097806b365d8e,
            arg2_mcd0097806b365d8e,
            this.getHovered() == local10_1_mcd0097806b365d8e,
            arg3_mcd0097806b365d8e
         );
      }

      @Override
      public void acceptMessage(int arg0_m2218c615d28217cd, LoggedChatMessage.Player arg1_m2218c615d28217cd) {
         boolean local3_1_m2218c615d28217cd = arg1_m2218c615d28217cd.canReport(ChatSelectionScreen.this.report.reportedProfileId());
         ChatTrustLevel local4_2_m2218c615d28217cd = arg1_m2218c615d28217cd.trustLevel();
         GuiMessageTag local5_3_m2218c615d28217cd = local4_2_m2218c615d28217cd.createTag(arg1_m2218c615d28217cd.message());
         ChatSelectionScreen.ChatSelectionList.Entry local6_4_m2218c615d28217cd = new ChatSelectionScreen.ChatSelectionList.MessageEntry(
            arg0_m2218c615d28217cd,
            arg1_m2218c615d28217cd.toContentComponent(),
            arg1_m2218c615d28217cd.toNarrationComponent(),
            local5_3_m2218c615d28217cd,
            local3_1_m2218c615d28217cd,
            true
         );
         this.addEntryToTop(local6_4_m2218c615d28217cd);
         this.updateHeading(arg1_m2218c615d28217cd, local3_1_m2218c615d28217cd);
      }

      public void setSelected(@Nullable ChatSelectionScreen.ChatSelectionList.Entry arg0_m7b085275bdc27668) {
         super.setSelected(arg0_m7b085275bdc27668);
         ChatSelectionScreen.ChatSelectionList.Entry local2_1_m7b085275bdc27668 = this.nextEntry(ScreenDirection.UP);
         if (local2_1_m7b085275bdc27668 == null) {
            ChatSelectionScreen.this.onReachedScrollTop();
         }
      }

      @Override
      public boolean keyPressed(int arg0_mde02a5b19d5b9378, int arg1_mde02a5b19d5b9378, int arg2_mde02a5b19d5b9378) {
         ChatSelectionScreen.ChatSelectionList.Entry local4_1_mde02a5b19d5b9378 = this.getSelected();
         return local4_1_mde02a5b19d5b9378 != null
               && local4_1_mde02a5b19d5b9378.keyPressed(arg0_mde02a5b19d5b9378, arg1_mde02a5b19d5b9378, arg2_mde02a5b19d5b9378)
            ? true
            : super.keyPressed(arg0_mde02a5b19d5b9378, arg1_mde02a5b19d5b9378, arg2_mde02a5b19d5b9378);
      }

      @Nullable
      protected ChatSelectionScreen.ChatSelectionList.Entry nextEntry(ScreenDirection arg0_ma4d9fcaf35e474eb) {
         return this.nextEntry(arg0_ma4d9fcaf35e474eb, ChatSelectionScreen.ChatSelectionList.Entry::canSelect);
      }

      @Override
      public int getRowWidth() {
         return Math.min(350, this.width - 50);
      }

      @Override
      public void acceptDivider(Component arg0_ma74fa9af34e2614e) {
         this.addEntryToTop(new ChatSelectionScreen.ChatSelectionList.PaddingEntry());
         this.addEntryToTop(new ChatSelectionScreen.ChatSelectionList.DividerEntry(arg0_ma74fa9af34e2614e));
         this.addEntryToTop(new ChatSelectionScreen.ChatSelectionList.PaddingEntry());
         this.previousHeading = null;
      }

      public int getFooterTop() {
         return this.getBottom() + 9;
      }

      private void updateHeading(LoggedChatMessage.Player arg0_mb232403b0b22b93e, boolean arg1_mb232403b0b22b93e) {
         ChatSelectionScreen.ChatSelectionList.Entry local3_1_mb232403b0b22b93e = new ChatSelectionScreen.ChatSelectionList.MessageHeadingEntry(
            arg0_mb232403b0b22b93e.profile(), arg0_mb232403b0b22b93e.toHeadingComponent(), arg1_mb232403b0b22b93e
         );
         this.addEntryToTop(local3_1_mb232403b0b22b93e);
         ChatSelectionScreen.ChatSelectionList.Heading local4_2_mb232403b0b22b93e = new ChatSelectionScreen.ChatSelectionList.Heading(
            arg0_mb232403b0b22b93e.profileId(), local3_1_mb232403b0b22b93e
         );
         if (this.previousHeading != null && this.previousHeading.canCombine(local4_2_mb232403b0b22b93e)) {
            this.removeEntryFromTop(this.previousHeading.entry());
         }

         this.previousHeading = local4_2_mb232403b0b22b93e;
      }

      public int getMaxVisibleEntries() {
         return Mth.positiveCeilDiv(this.height, this.itemHeight);
      }

      @Override
      public void setScrollAmount(double arg0_m171ec03677b594c9) {
         double local3_1_m171ec03677b594c9 = this.scrollAmount();
         super.setScrollAmount(arg0_m171ec03677b594c9);
         if (this.maxScrollAmount() > 1.0E-5F && arg0_m171ec03677b594c9 <= 1.0E-5F && !Mth.equal(arg0_m171ec03677b594c9, local3_1_m171ec03677b594c9)) {
            ChatSelectionScreen.this.onReachedScrollTop();
         }
      }

      public ChatSelectionList(Minecraft arg1_mb8330b89a0360594, int arg2_mb8330b89a0360594) {
         super(arg1_mb8330b89a0360594, ChatSelectionScreen.this.width, ChatSelectionScreen.this.height - arg2_mb8330b89a0360594 - 80, 40, 16);
      }

      @OnlyIn(Dist.CLIENT)
      public class DividerEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         private final Component text;

         @Override
         public Component getNarration() {
            return this.text;
         }

         public DividerEntry(Component arg1_mcfa88a2f59e64124) {
            this.text = arg1_mcfa88a2f59e64124;
         }

         @Override
         public void render(
            GuiGraphics arg0_mae5f5c046521a93d,
            int arg1_mae5f5c046521a93d,
            int arg2_mae5f5c046521a93d,
            int arg3_mae5f5c046521a93d,
            int arg4_mae5f5c046521a93d,
            int arg5_mae5f5c046521a93d,
            int arg6_mae5f5c046521a93d,
            int arg7_mae5f5c046521a93d,
            boolean arg8_mae5f5c046521a93d,
            float arg9_mae5f5c046521a93d
         ) {
            int local11_1_mae5f5c046521a93d = arg2_mae5f5c046521a93d + arg5_mae5f5c046521a93d / 2;
            int local12_2_mae5f5c046521a93d = arg3_mae5f5c046521a93d + arg4_mae5f5c046521a93d - 8;
            int local13_3_mae5f5c046521a93d = ChatSelectionScreen.this.font.width(this.text);
            int local14_4_mae5f5c046521a93d = (arg3_mae5f5c046521a93d + local12_2_mae5f5c046521a93d - local13_3_mae5f5c046521a93d) / 2;
            int local15_5_mae5f5c046521a93d = local11_1_mae5f5c046521a93d - 4;
            arg0_mae5f5c046521a93d.drawString(ChatSelectionScreen.this.font, this.text, local14_4_mae5f5c046521a93d, local15_5_mae5f5c046521a93d, -6250336);
         }
      }

      @OnlyIn(Dist.CLIENT)
      public abstract static class Entry extends ObjectSelectionList.Entry<ChatSelectionScreen.ChatSelectionList.Entry> {
         @Override
         public Component getNarration() {
            return CommonComponents.EMPTY;
         }

         @Override
         public boolean mouseClicked(double arg0_m92339d8c99bdee16, double arg1_m92339d8c99bdee16, int arg2_m92339d8c99bdee16) {
            return this.canSelect();
         }

         public boolean isSelected() {
            return false;
         }

         public boolean canReport() {
            return this.canSelect();
         }

         public boolean canSelect() {
            return false;
         }
      }

      @OnlyIn(Dist.CLIENT)
      record Heading(UUID sender, ChatSelectionScreen.ChatSelectionList.Entry entry) {
         public boolean canCombine(ChatSelectionScreen.ChatSelectionList.Heading var1) {
            return var1.sender.equals(this.sender);
         }
      }

      @OnlyIn(Dist.CLIENT)
      public class MessageEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         private static final int CHECKMARK_WIDTH = 9;
         private static final int CHECKMARK_HEIGHT = 8;
         private static final int INDENT_AMOUNT = 11;
         private static final int TAG_MARGIN_LEFT = 4;
         private final int chatId;
         private final FormattedText text;
         private final Component narration;
         @Nullable
         private final List<FormattedCharSequence> hoverText;
         @Nullable
         private final GuiMessageTag.Icon tagIcon;
         @Nullable
         private final List<FormattedCharSequence> tagHoverText;
         private final boolean canReport;
         private final boolean playerMessage;

         @Override
         public boolean isSelected() {
            return ChatSelectionScreen.this.report.isReported(this.chatId);
         }

         private void renderSelectedCheckmark(
            GuiGraphics arg0_mfe432ce758168e93, int arg1_mfe432ce758168e93, int arg2_mfe432ce758168e93, int arg3_mfe432ce758168e93
         ) {
            int local5_1_mfe432ce758168e93 = arg1_mfe432ce758168e93 + (arg3_mfe432ce758168e93 - 8) / 2;
            arg0_mfe432ce758168e93.blitSprite(
               RenderType::guiTextured, ChatSelectionScreen.CHECKMARK_SPRITE, arg2_mfe432ce758168e93, local5_1_mfe432ce758168e93, 9, 8
            );
         }

         @Override
         public boolean mouseClicked(double arg0_m085d531d9791399e, double arg1_m085d531d9791399e, int arg2_m085d531d9791399e) {
            ChatSelectionList.this.setSelected((ChatSelectionScreen.ChatSelectionList.Entry)null);
            return this.toggleReport();
         }

         @Override
         public Component getNarration() {
            return this.isSelected() ? Component.translatable("narrator.select", this.narration) : this.narration;
         }

         private int getMaximumTextWidth() {
            int local1_3_m8ff39bac683d3233 = this.tagIcon != null ? this.tagIcon.width + 4 : 0;
            return ChatSelectionList.this.getRowWidth() - this.getTextIndent() - 4 - local1_3_m8ff39bac683d3233;
         }

         @Override
         public boolean keyPressed(int arg0_m1a0e7160a9a8f4bc, int arg1_m1a0e7160a9a8f4bc, int arg2_m1a0e7160a9a8f4bc) {
            return CommonInputs.selected(arg0_m1a0e7160a9a8f4bc) ? this.toggleReport() : false;
         }

         @Override
         public void render(
            GuiGraphics arg0_m4609019759fad100,
            int arg1_m4609019759fad100,
            int arg2_m4609019759fad100,
            int arg3_m4609019759fad100,
            int arg4_m4609019759fad100,
            int arg5_m4609019759fad100,
            int arg6_m4609019759fad100,
            int arg7_m4609019759fad100,
            boolean arg8_m4609019759fad100,
            float arg9_m4609019759fad100
         ) {
            if (this.isSelected() && this.canReport) {
               this.renderSelectedCheckmark(arg0_m4609019759fad100, arg2_m4609019759fad100, arg3_m4609019759fad100, arg5_m4609019759fad100);
            }

            int local11_2_m4609019759fad100 = arg3_m4609019759fad100 + this.getTextIndent();
            int local12_3_m4609019759fad100 = arg2_m4609019759fad100 + 1 + (arg5_m4609019759fad100 - 9) / 2;
            arg0_m4609019759fad100.drawString(
               ChatSelectionScreen.this.font,
               Language.getInstance().getVisualOrder(this.text),
               local11_2_m4609019759fad100,
               local12_3_m4609019759fad100,
               this.canReport ? -1 : -1593835521
            );
            if (this.hoverText != null && arg8_m4609019759fad100) {
               ChatSelectionScreen.this.setTooltipForNextRenderPass(this.hoverText);
            }

            int local13_7_m4609019759fad100 = ChatSelectionScreen.this.font.width(this.text);
            this.renderTag(
               arg0_m4609019759fad100,
               local11_2_m4609019759fad100 + local13_7_m4609019759fad100 + 4,
               arg2_m4609019759fad100,
               arg5_m4609019759fad100,
               arg6_m4609019759fad100,
               arg7_m4609019759fad100
            );
         }

         private void renderTag(
            GuiGraphics arg0_m4f459ea7087446a8,
            int arg1_m4f459ea7087446a8,
            int arg2_m4f459ea7087446a8,
            int arg3_m4f459ea7087446a8,
            int arg4_m4f459ea7087446a8,
            int arg5_m4f459ea7087446a8
         ) {
            if (this.tagIcon != null) {
               int local7_1_m4f459ea7087446a8 = arg2_m4f459ea7087446a8 + (arg3_m4f459ea7087446a8 - this.tagIcon.height) / 2;
               this.tagIcon.draw(arg0_m4f459ea7087446a8, arg1_m4f459ea7087446a8, local7_1_m4f459ea7087446a8);
               if (this.tagHoverText != null
                  && arg4_m4f459ea7087446a8 >= arg1_m4f459ea7087446a8
                  && arg4_m4f459ea7087446a8 <= arg1_m4f459ea7087446a8 + this.tagIcon.width
                  && arg5_m4f459ea7087446a8 >= local7_1_m4f459ea7087446a8
                  && arg5_m4f459ea7087446a8 <= local7_1_m4f459ea7087446a8 + this.tagIcon.height) {
                  ChatSelectionScreen.this.setTooltipForNextRenderPass(this.tagHoverText);
               }
            }
         }

         private boolean toggleReport() {
            if (this.canReport) {
               ChatSelectionScreen.this.report.toggleReported(this.chatId);
               ChatSelectionScreen.this.updateConfirmSelectedButton();
               return true;
            } else {
               return false;
            }
         }

         @Override
         public boolean canReport() {
            return this.canReport;
         }

         public MessageEntry(
            int arg1_mabb5400f86c7e692,
            Component arg2_mabb5400f86c7e692,
            Component arg3_mabb5400f86c7e692,
            @Nullable GuiMessageTag arg4_mabb5400f86c7e692,
            boolean arg5_mabb5400f86c7e692,
            boolean arg6_mabb5400f86c7e692
         ) {
            this.chatId = arg1_mabb5400f86c7e692;
            this.tagIcon = Optionull.map(arg4_mabb5400f86c7e692, GuiMessageTag::icon);
            this.tagHoverText = arg4_mabb5400f86c7e692 != null && arg4_mabb5400f86c7e692.text() != null
               ? ChatSelectionScreen.this.font.split(arg4_mabb5400f86c7e692.text(), ChatSelectionList.this.getRowWidth())
               : null;
            this.canReport = arg5_mabb5400f86c7e692;
            this.playerMessage = arg6_mabb5400f86c7e692;
            FormattedText local8_3_mabb5400f86c7e692 = ChatSelectionScreen.this.font
               .substrByWidth(arg2_mabb5400f86c7e692, this.getMaximumTextWidth() - ChatSelectionScreen.this.font.width(CommonComponents.ELLIPSIS));
            if (arg2_mabb5400f86c7e692 != local8_3_mabb5400f86c7e692) {
               this.text = FormattedText.composite(local8_3_mabb5400f86c7e692, CommonComponents.ELLIPSIS);
               this.hoverText = ChatSelectionScreen.this.font.split(arg2_mabb5400f86c7e692, ChatSelectionList.this.getRowWidth());
            } else {
               this.text = arg2_mabb5400f86c7e692;
               this.hoverText = null;
            }

            this.narration = arg3_mabb5400f86c7e692;
         }

         private int getTextIndent() {
            return this.playerMessage ? 11 : 0;
         }

         @Override
         public boolean canSelect() {
            return true;
         }
      }

      @OnlyIn(Dist.CLIENT)
      public class MessageHeadingEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         private static final int FACE_SIZE = 12;
         private static final int PADDING = 4;
         private final Component heading;
         private final Supplier<PlayerSkin> skin;
         private final boolean canReport;

         public MessageHeadingEntry(GameProfile arg1_mc7d4c642fe349b9e, Component arg2_mc7d4c642fe349b9e, boolean arg3_mc7d4c642fe349b9e) {
            this.heading = arg2_mc7d4c642fe349b9e;
            this.canReport = arg3_mc7d4c642fe349b9e;
            this.skin = ChatSelectionList.this.minecraft.getSkinManager().lookupInsecure(arg1_mc7d4c642fe349b9e);
         }

         @Override
         public void render(
            GuiGraphics arg0_m3f1932a6938918f2,
            int arg1_m3f1932a6938918f2,
            int arg2_m3f1932a6938918f2,
            int arg3_m3f1932a6938918f2,
            int arg4_m3f1932a6938918f2,
            int arg5_m3f1932a6938918f2,
            int arg6_m3f1932a6938918f2,
            int arg7_m3f1932a6938918f2,
            boolean arg8_m3f1932a6938918f2,
            float arg9_m3f1932a6938918f2
         ) {
            int local11_1_m3f1932a6938918f2 = arg3_m3f1932a6938918f2 - 12 + 4;
            int local12_2_m3f1932a6938918f2 = arg2_m3f1932a6938918f2 + (arg5_m3f1932a6938918f2 - 12) / 2;
            PlayerFaceRenderer.draw(arg0_m3f1932a6938918f2, this.skin.get(), local11_1_m3f1932a6938918f2, local12_2_m3f1932a6938918f2, 12);
            int local13_3_m3f1932a6938918f2 = arg2_m3f1932a6938918f2 + 1 + (arg5_m3f1932a6938918f2 - 9) / 2;
            arg0_m3f1932a6938918f2.drawString(
               ChatSelectionScreen.this.font,
               this.heading,
               local11_1_m3f1932a6938918f2 + 12 + 4,
               local13_3_m3f1932a6938918f2,
               this.canReport ? -1 : -1593835521
            );
         }
      }

      @OnlyIn(Dist.CLIENT)
      public static class PaddingEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         @Override
         public void render(
            GuiGraphics arg0_mbd934075e9fa8dc4,
            int arg1_mbd934075e9fa8dc4,
            int arg2_mbd934075e9fa8dc4,
            int arg3_mbd934075e9fa8dc4,
            int arg4_mbd934075e9fa8dc4,
            int arg5_mbd934075e9fa8dc4,
            int arg6_mbd934075e9fa8dc4,
            int arg7_mbd934075e9fa8dc4,
            boolean arg8_mbd934075e9fa8dc4,
            float arg9_mbd934075e9fa8dc4
         ) {
         }
      }
   }
}
