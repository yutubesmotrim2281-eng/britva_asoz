package net.minecraft.client.gui.components;

import britva.client.module.impl.utils.BetterMinecraft;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import ru.hogoshi.util.Easings;

@OnlyIn(Dist.CLIENT)
public class ChatComponent {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_CHAT_HISTORY = 100;
   private static final int MESSAGE_NOT_FOUND = -1;
   private static final int MESSAGE_INDENT = 4;
   private static final int MESSAGE_TAG_MARGIN_LEFT = 4;
   private static final int BOTTOM_MARGIN = 40;
   private static final int TIME_BEFORE_MESSAGE_DELETION = 60;
   private static final Component DELETED_CHAT_MESSAGE = Component.translatable("chat.deleted_marker").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
   private final Minecraft minecraft;
   private final ArrayListDeque<String> recentChat = new ArrayListDeque<>(100);
   private final List<GuiMessage> allMessages = Lists.newArrayList();
   private final List<GuiMessage.Line> trimmedMessages = Lists.newArrayList();
   private int chatScrollbarPos;
   private boolean newMessageSinceScroll;
   private final List<ChatComponent.DelayedMessageDeletion> messageDeletionQueue = new ArrayList<>();
   private final Map<FormattedCharSequence, Long> lineSpawnTime = new WeakHashMap<>();
   private int lastMessageCount = 1;
   private String lastMessageText = null;
   private Component lastBaseComponent = null;

   private boolean isChatHidden() {
      return this.minecraft.options.chatVisibility().get() == ChatVisiblity.HIDDEN;
   }

   @Nullable
   public GuiMessageTag getMessageTagAt(double arg0_mb81665642ae8c0b8, double arg1_mb81665642ae8c0b8) {
      double local5_1_mb81665642ae8c0b8 = this.screenToChatX(arg0_mb81665642ae8c0b8);
      double local7_2_mb81665642ae8c0b8 = this.screenToChatY(arg1_mb81665642ae8c0b8);
      int local9_3_mb81665642ae8c0b8 = this.getMessageEndIndexAt(local5_1_mb81665642ae8c0b8, local7_2_mb81665642ae8c0b8);
      if (local9_3_mb81665642ae8c0b8 >= 0 && local9_3_mb81665642ae8c0b8 < this.trimmedMessages.size()) {
         GuiMessage.Line local10_4_mb81665642ae8c0b8 = this.trimmedMessages.get(local9_3_mb81665642ae8c0b8);
         GuiMessageTag local11_5_mb81665642ae8c0b8 = local10_4_mb81665642ae8c0b8.tag();
         if (local11_5_mb81665642ae8c0b8 != null
            && this.hasSelectedMessageTag(local5_1_mb81665642ae8c0b8, local10_4_mb81665642ae8c0b8, local11_5_mb81665642ae8c0b8)) {
            return local11_5_mb81665642ae8c0b8;
         }
      }

      return null;
   }

   private double screenToChatY(double arg0_mba7b8def62745c34) {
      double local3_1_mba7b8def62745c34 = this.minecraft.getWindow().getGuiScaledHeight() - arg0_mba7b8def62745c34 - 40.0;
      return local3_1_mba7b8def62745c34 / (this.getScale() * this.getLineHeight());
   }

   private static double getTimeFactor(int arg0_m6468f9d333cd3f72) {
      double local1_1_m6468f9d333cd3f72 = arg0_m6468f9d333cd3f72 / 200.0;
      local1_1_m6468f9d333cd3f72 = 1.0 - local1_1_m6468f9d333cd3f72;
      local1_1_m6468f9d333cd3f72 *= 10.0;
      local1_1_m6468f9d333cd3f72 = Mth.clamp(local1_1_m6468f9d333cd3f72, 0.0, 1.0);
      return local1_1_m6468f9d333cd3f72 * local1_1_m6468f9d333cd3f72;
   }

   public ChatComponent.State storeState() {
      return new ChatComponent.State(List.copyOf(this.allMessages), List.copyOf(this.recentChat), List.copyOf(this.messageDeletionQueue));
   }

   public ChatComponent(Minecraft arg0_mbebf26414da68643) {
      this.minecraft = arg0_mbebf26414da68643;
      this.recentChat.addAll(arg0_mbebf26414da68643.commandHistory().history());
   }

   public boolean isChatFocused() {
      return this.minecraft.screen instanceof ChatScreen;
   }

   private int getLineHeight() {
      return (int)(9.0 * (this.minecraft.options.chatLineSpacing().get() + 1.0));
   }

   public int getWidth() {
      return getWidth(this.minecraft.options.chatWidth().get());
   }

   private void logChatMessage(GuiMessage arg0_mb9b0f056578b9511) {
      String local2_1_mb9b0f056578b9511 = arg0_mb9b0f056578b9511.content().getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n");
      String local3_2_mb9b0f056578b9511 = Optionull.map(arg0_mb9b0f056578b9511.tag(), GuiMessageTag::logTag);
      if (local3_2_mb9b0f056578b9511 != null) {
         LOGGER.info("[{}] [CHAT] {}", local3_2_mb9b0f056578b9511, local2_1_mb9b0f056578b9511);
      } else {
         LOGGER.info("[CHAT] {}", local2_1_mb9b0f056578b9511);
      }
   }

   private int getMessageLineIndexAt(double arg0_m88c76e2e49ed88b8, double arg1_m88c76e2e49ed88b8) {
      if (this.isChatFocused() && !this.isChatHidden()) {
         if (!(arg0_m88c76e2e49ed88b8 < -4.0) && !(arg0_m88c76e2e49ed88b8 > Mth.floor(this.getWidth() / this.getScale()))) {
            int local5_1_m88c76e2e49ed88b8 = Math.min(this.getLinesPerPage(), this.trimmedMessages.size());
            if (arg1_m88c76e2e49ed88b8 >= 0.0 && arg1_m88c76e2e49ed88b8 < local5_1_m88c76e2e49ed88b8) {
               int local6_2_m88c76e2e49ed88b8 = Mth.floor(arg1_m88c76e2e49ed88b8 + this.chatScrollbarPos);
               if (local6_2_m88c76e2e49ed88b8 >= 0 && local6_2_m88c76e2e49ed88b8 < this.trimmedMessages.size()) {
                  return local6_2_m88c76e2e49ed88b8;
               }
            }

            return -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public void tick() {
      if (!this.messageDeletionQueue.isEmpty()) {
         this.processMessageDeletionQueue();
      }
   }

   private void processMessageDeletionQueue() {
      int local1_1_m72651c3af9129adb = this.minecraft.gui.getGuiTicks();
      this.messageDeletionQueue
         .removeIf(
            arg1_mf25acb84287cebc2 -> local1_1_m72651c3af9129adb >= arg1_mf25acb84287cebc2.deletableAfter()
               ? this.deleteMessageOrDelay(arg1_mf25acb84287cebc2.signature()) == null
               : false
         );
   }

   @Nullable
   public Style getClickedComponentStyleAt(double arg0_mace52750a1c06697, double arg1_mace52750a1c06697) {
      double local5_1_mace52750a1c06697 = this.screenToChatX(arg0_mace52750a1c06697);
      double local7_2_mace52750a1c06697 = this.screenToChatY(arg1_mace52750a1c06697);
      int local9_3_mace52750a1c06697 = this.getMessageLineIndexAt(local5_1_mace52750a1c06697, local7_2_mace52750a1c06697);
      if (local9_3_mace52750a1c06697 >= 0 && local9_3_mace52750a1c06697 < this.trimmedMessages.size()) {
         GuiMessage.Line local10_4_mace52750a1c06697 = this.trimmedMessages.get(local9_3_mace52750a1c06697);
         return this.minecraft.font.getSplitter().componentStyleAtWidth(local10_4_mace52750a1c06697.content(), Mth.floor(local5_1_mace52750a1c06697));
      } else {
         return null;
      }
   }

   public ArrayListDeque<String> getRecentChat() {
      return this.recentChat;
   }

   public int britvaVisibleLines() {
      return Math.max(0, Math.min(this.getLinesPerPage(), this.trimmedMessages.size() - this.chatScrollbarPos));
   }

   public float britvaTopY(int arg0_m553083ad6c5af4df) {
      float local2_1_m553083ad6c5af4df = (float)this.getScale();
      int local3_2_m553083ad6c5af4df = Mth.floor((arg0_m553083ad6c5af4df - 40) / local2_1_m553083ad6c5af4df);
      return (local3_2_m553083ad6c5af4df - this.britvaVisibleLines() * this.getLineHeight()) * local2_1_m553083ad6c5af4df;
   }

   private boolean hasSelectedMessageTag(double arg0_m3138498c8fa043bd, GuiMessage.Line arg1_m3138498c8fa043bd, GuiMessageTag arg2_m3138498c8fa043bd) {
      if (arg0_m3138498c8fa043bd < 0.0) {
         return true;
      }

      GuiMessageTag.Icon local5_2_m3138498c8fa043bd = arg2_m3138498c8fa043bd.icon();
      if (local5_2_m3138498c8fa043bd == null) {
         return false;
      }

      int local6_4_m3138498c8fa043bd = this.getTagIconLeft(arg1_m3138498c8fa043bd);
      int local7_5_m3138498c8fa043bd = local6_4_m3138498c8fa043bd + local5_2_m3138498c8fa043bd.width;
      return arg0_m3138498c8fa043bd >= local6_4_m3138498c8fa043bd && arg0_m3138498c8fa043bd <= local7_5_m3138498c8fa043bd;
   }

   @Nullable
   private ChatComponent.DelayedMessageDeletion deleteMessageOrDelay(MessageSignature arg0_m412892236ab8c0c8) {
      int local2_1_m412892236ab8c0c8 = this.minecraft.gui.getGuiTicks();
      ListIterator<GuiMessage> local3_2_m412892236ab8c0c8 = this.allMessages.listIterator();

      while (local3_2_m412892236ab8c0c8.hasNext()) {
         GuiMessage local4_3_m412892236ab8c0c8 = local3_2_m412892236ab8c0c8.next();
         if (arg0_m412892236ab8c0c8.equals(local4_3_m412892236ab8c0c8.signature())) {
            int local5_4_m412892236ab8c0c8 = local4_3_m412892236ab8c0c8.addedTime() + 60;
            if (local2_1_m412892236ab8c0c8 >= local5_4_m412892236ab8c0c8) {
               local3_2_m412892236ab8c0c8.set(this.createDeletedMarker(local4_3_m412892236ab8c0c8));
               this.refreshTrimmedMessages();
               return null;
            }

            return new ChatComponent.DelayedMessageDeletion(arg0_m412892236ab8c0c8, local5_4_m412892236ab8c0c8);
         }
      }

      return null;
   }

   public void restoreState(ChatComponent.State arg0_m0c26c5b15e0ba4e2) {
      this.recentChat.clear();
      this.recentChat.addAll(arg0_m0c26c5b15e0ba4e2.history);
      this.messageDeletionQueue.clear();
      this.messageDeletionQueue.addAll(arg0_m0c26c5b15e0ba4e2.delayedMessageDeletions);
      this.allMessages.clear();
      this.allMessages.addAll(arg0_m0c26c5b15e0ba4e2.messages);
      this.refreshTrimmedMessages();
   }

   public void addMessage(Component arg0_m9a8a4136139cc613) {
      this.addMessage(arg0_m9a8a4136139cc613, null, this.minecraft.isSingleplayer() ? GuiMessageTag.systemSinglePlayer() : GuiMessageTag.system());
   }

   private int getTagIconLeft(GuiMessage.Line arg0_me9db1d0126aee370) {
      return this.minecraft.font.width(arg0_me9db1d0126aee370.content()) + 4;
   }

   public void rescaleChat() {
      this.resetChatScroll();
      this.refreshTrimmedMessages();
   }

   private void refreshTrimmedMessages() {
      this.trimmedMessages.clear();

      for (GuiMessage local2_2_mbcd481e3b35d48a2 : Lists.reverse(this.allMessages)) {
         this.addMessageToDisplayQueue(local2_2_mbcd481e3b35d48a2);
      }
   }

   private GuiMessage createDeletedMarker(GuiMessage arg0_m6a1da784efcd6a3a) {
      return new GuiMessage(arg0_m6a1da784efcd6a3a.addedTime(), DELETED_CHAT_MESSAGE, null, GuiMessageTag.system());
   }

   public void clearMessages(boolean arg0_m157dd6dca05721a0) {
      this.minecraft.getChatListener().clearQueue();
      this.messageDeletionQueue.clear();
      this.trimmedMessages.clear();
      this.allMessages.clear();
      if (arg0_m157dd6dca05721a0) {
         this.recentChat.clear();
         this.recentChat.addAll(this.minecraft.commandHistory().history());
      }
   }

   private void addMessageToDisplayQueue(GuiMessage arg0_mfa11998fb064bd92) {
      int local2_1_mfa11998fb064bd92 = Mth.floor(this.getWidth() / this.getScale());
      GuiMessageTag.Icon local3_2_mfa11998fb064bd92 = arg0_mfa11998fb064bd92.icon();
      if (local3_2_mfa11998fb064bd92 != null) {
         local2_1_mfa11998fb064bd92 -= local3_2_mfa11998fb064bd92.width + 4 + 2;
      }

      List<FormattedCharSequence> local4_4_mfa11998fb064bd92 = ComponentRenderUtils.wrapComponents(
         arg0_mfa11998fb064bd92.content(), local2_1_mfa11998fb064bd92, this.minecraft.font
      );
      boolean local5_5_mfa11998fb064bd92 = this.isChatFocused();

      for (int local6_6_mfa11998fb064bd92 = 0; local6_6_mfa11998fb064bd92 < local4_4_mfa11998fb064bd92.size(); local6_6_mfa11998fb064bd92++) {
         FormattedCharSequence local7_7_mfa11998fb064bd92 = local4_4_mfa11998fb064bd92.get(local6_6_mfa11998fb064bd92);
         if (local5_5_mfa11998fb064bd92 && this.chatScrollbarPos > 0) {
            this.newMessageSinceScroll = true;
            this.scrollChat(1);
         }

         boolean local8_11_mfa11998fb064bd92 = local6_6_mfa11998fb064bd92 == local4_4_mfa11998fb064bd92.size() - 1;
         this.trimmedMessages
            .add(
               0,
               new GuiMessage.Line(arg0_mfa11998fb064bd92.addedTime(), local7_7_mfa11998fb064bd92, arg0_mfa11998fb064bd92.tag(), local8_11_mfa11998fb064bd92)
            );
      }

      while (this.trimmedMessages.size() > 100) {
         this.trimmedMessages.remove(this.trimmedMessages.size() - 1);
      }
   }

   public boolean handleChatQueueClicked(double arg0_mc6be406c9a6f0f9e, double arg1_mc6be406c9a6f0f9e) {
      if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden()) {
         ChatListener local5_1_mc6be406c9a6f0f9e = this.minecraft.getChatListener();
         if (local5_1_mc6be406c9a6f0f9e.queueSize() == 0L) {
            return false;
         } else {
            double local6_3_mc6be406c9a6f0f9e = arg0_mc6be406c9a6f0f9e - 2.0;
            double local8_4_mc6be406c9a6f0f9e = this.minecraft.getWindow().getGuiScaledHeight() - arg1_mc6be406c9a6f0f9e - 40.0;
            if (local6_3_mc6be406c9a6f0f9e <= Mth.floor(this.getWidth() / this.getScale())
               && local8_4_mc6be406c9a6f0f9e < 0.0
               && local8_4_mc6be406c9a6f0f9e > Mth.floor(-9.0 * this.getScale())) {
               local5_1_mc6be406c9a6f0f9e.acceptNextDelayedMessage();
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void resetChatScroll() {
      this.chatScrollbarPos = 0;
      this.newMessageSinceScroll = false;
   }

   public static int getHeight(double arg0_m640203f10e042d72) {
      int local2_1_m640203f10e042d72 = 180;
      int local3_2_m640203f10e042d72 = 20;
      return Mth.floor(arg0_m640203f10e042d72 * 160.0 + 20.0);
   }

   private double screenToChatX(double arg0_ma0e0f29b8bc659c3) {
      return arg0_ma0e0f29b8bc659c3 / this.getScale() - 4.0;
   }

   public void addRecentChat(String arg0_m01e229ae9352898a) {
      if (!arg0_m01e229ae9352898a.equals(this.recentChat.peekLast())) {
         if (this.recentChat.size() >= 100) {
            this.recentChat.removeFirst();
         }

         this.recentChat.addLast(arg0_m01e229ae9352898a);
      }

      if (arg0_m01e229ae9352898a.startsWith("/")) {
         this.minecraft.commandHistory().addCommand(arg0_m01e229ae9352898a);
      }
   }

   public void addMessage(Component arg0_me7dacab5640b9938, @Nullable MessageSignature arg1_me7dacab5640b9938, @Nullable GuiMessageTag arg2_me7dacab5640b9938) {
      boolean var10;
      label24: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Чат")) {
               var10 = true;
               break label24;
            }
         }

         var10 = false;
      }

      boolean local4_3_me7dacab5640b9938 = var10;
      if (local4_3_me7dacab5640b9938) {
         String local5_4_me7dacab5640b9938 = arg0_me7dacab5640b9938.getString();
         if (!this.allMessages.isEmpty() && this.lastBaseComponent != null && local5_4_me7dacab5640b9938.equals(this.lastMessageText)) {
            this.lastMessageCount++;
            Component local6_5_me7dacab5640b9938 = Component.empty()
               .append(this.lastBaseComponent.copy())
               .append(Component.literal(" (x" + this.lastMessageCount + ")").withStyle(ChatFormatting.GRAY));
            GuiMessage local7_6_me7dacab5640b9938 = this.allMessages.get(0);
            GuiMessage local8_7_me7dacab5640b9938 = new GuiMessage(
               local7_6_me7dacab5640b9938.addedTime(), local6_5_me7dacab5640b9938, local7_6_me7dacab5640b9938.signature(), local7_6_me7dacab5640b9938.tag()
            );
            this.allMessages.set(0, local8_7_me7dacab5640b9938);
            this.refreshTrimmedMessages();
            return;
         }

         this.lastMessageText = local5_4_me7dacab5640b9938;
         this.lastMessageCount = 1;
         this.lastBaseComponent = arg0_me7dacab5640b9938;
      }

      GuiMessage local5_10_me7dacab5640b9938 = new GuiMessage(
         this.minecraft.gui.getGuiTicks(), arg0_me7dacab5640b9938, arg1_me7dacab5640b9938, arg2_me7dacab5640b9938
      );
      this.logChatMessage(local5_10_me7dacab5640b9938);
      this.addMessageToDisplayQueue(local5_10_me7dacab5640b9938);
      this.addMessageToQueue(local5_10_me7dacab5640b9938);
   }

   public void render(
      GuiGraphics arg0_mc5f8fc89a8a93d8b, int arg1_mc5f8fc89a8a93d8b, int arg2_mc5f8fc89a8a93d8b, int arg3_mc5f8fc89a8a93d8b, boolean arg4_mc5f8fc89a8a93d8b
   ) {
      if (!this.isChatHidden()) {
         int local6_1_mc5f8fc89a8a93d8b = this.getLinesPerPage();
         int local7_2_mc5f8fc89a8a93d8b = this.trimmedMessages.size();
         if (local7_2_mc5f8fc89a8a93d8b > 0) {
            ProfilerFiller local8_3_mc5f8fc89a8a93d8b = Profiler.get();
            local8_3_mc5f8fc89a8a93d8b.push("chat");
            float local9_4_mc5f8fc89a8a93d8b = (float)this.getScale();
            int local10_5_mc5f8fc89a8a93d8b = Mth.ceil(this.getWidth() / local9_4_mc5f8fc89a8a93d8b);
            int local11_6_mc5f8fc89a8a93d8b = arg0_mc5f8fc89a8a93d8b.guiHeight();
            arg0_mc5f8fc89a8a93d8b.pose().pushPose();
            arg0_mc5f8fc89a8a93d8b.pose().scale(local9_4_mc5f8fc89a8a93d8b, local9_4_mc5f8fc89a8a93d8b, 1.0F);
            arg0_mc5f8fc89a8a93d8b.pose().translate(4.0F, 0.0F, 0.0F);
            int local12_7_mc5f8fc89a8a93d8b = Mth.floor((local11_6_mc5f8fc89a8a93d8b - 40) / local9_4_mc5f8fc89a8a93d8b);
            int local13_8_mc5f8fc89a8a93d8b = this.getMessageEndIndexAt(this.screenToChatX(arg2_mc5f8fc89a8a93d8b), this.screenToChatY(arg3_mc5f8fc89a8a93d8b));
            double local14_9_mc5f8fc89a8a93d8b = this.minecraft.options.chatOpacity().get() * 0.9 + 0.1;
            double local16_10_mc5f8fc89a8a93d8b = this.minecraft.options.textBackgroundOpacity().get();
            double local18_11_mc5f8fc89a8a93d8b = this.minecraft.options.chatLineSpacing().get();
            int local20_12_mc5f8fc89a8a93d8b = this.getLineHeight();
            int local21_13_mc5f8fc89a8a93d8b = (int)Math.round(-8.0 * (local18_11_mc5f8fc89a8a93d8b + 1.0) + 4.0 * local18_11_mc5f8fc89a8a93d8b);
            int local22_14_mc5f8fc89a8a93d8b = 0;

            for (int local23_15_mc5f8fc89a8a93d8b = 0;
               local23_15_mc5f8fc89a8a93d8b + this.chatScrollbarPos < this.trimmedMessages.size() && local23_15_mc5f8fc89a8a93d8b < local6_1_mc5f8fc89a8a93d8b;
               local23_15_mc5f8fc89a8a93d8b++
            ) {
               int local24_16_mc5f8fc89a8a93d8b = local23_15_mc5f8fc89a8a93d8b + this.chatScrollbarPos;
               GuiMessage.Line local25_17_mc5f8fc89a8a93d8b = this.trimmedMessages.get(local24_16_mc5f8fc89a8a93d8b);
               if (local25_17_mc5f8fc89a8a93d8b != null) {
                  int local26_18_mc5f8fc89a8a93d8b = arg1_mc5f8fc89a8a93d8b - local25_17_mc5f8fc89a8a93d8b.addedTime();
                  if (local26_18_mc5f8fc89a8a93d8b < 200 || arg4_mc5f8fc89a8a93d8b) {
                     double local27_22_mc5f8fc89a8a93d8b = arg4_mc5f8fc89a8a93d8b ? 1.0 : getTimeFactor(local26_18_mc5f8fc89a8a93d8b);
                     int local29_23_mc5f8fc89a8a93d8b = (int)(255.0 * local27_22_mc5f8fc89a8a93d8b * local14_9_mc5f8fc89a8a93d8b);
                     int local30_24_mc5f8fc89a8a93d8b = (int)(255.0 * local27_22_mc5f8fc89a8a93d8b * local16_10_mc5f8fc89a8a93d8b);
                     local22_14_mc5f8fc89a8a93d8b++;
                     if (local29_23_mc5f8fc89a8a93d8b > 3) {
                        int local31_25_mc5f8fc89a8a93d8b = 0;
                        int local32_26_mc5f8fc89a8a93d8b = local12_7_mc5f8fc89a8a93d8b - local23_15_mc5f8fc89a8a93d8b * local20_12_mc5f8fc89a8a93d8b;
                        int local33_27_mc5f8fc89a8a93d8b = local32_26_mc5f8fc89a8a93d8b + local21_13_mc5f8fc89a8a93d8b;
                        arg0_mc5f8fc89a8a93d8b.fill(
                           -4,
                           local32_26_mc5f8fc89a8a93d8b - local20_12_mc5f8fc89a8a93d8b,
                           0 + local10_5_mc5f8fc89a8a93d8b + 4 + 4,
                           local32_26_mc5f8fc89a8a93d8b,
                           local30_24_mc5f8fc89a8a93d8b << 24
                        );
                        GuiMessageTag local34_28_mc5f8fc89a8a93d8b = local25_17_mc5f8fc89a8a93d8b.tag();
                        if (local34_28_mc5f8fc89a8a93d8b != null) {
                           int local35_29_mc5f8fc89a8a93d8b = local34_28_mc5f8fc89a8a93d8b.indicatorColor() | local29_23_mc5f8fc89a8a93d8b << 24;
                           arg0_mc5f8fc89a8a93d8b.fill(
                              -4, local32_26_mc5f8fc89a8a93d8b - local20_12_mc5f8fc89a8a93d8b, -2, local32_26_mc5f8fc89a8a93d8b, local35_29_mc5f8fc89a8a93d8b
                           );
                           if (local24_16_mc5f8fc89a8a93d8b == local13_8_mc5f8fc89a8a93d8b && local34_28_mc5f8fc89a8a93d8b.icon() != null) {
                              int local36_30_mc5f8fc89a8a93d8b = this.getTagIconLeft(local25_17_mc5f8fc89a8a93d8b);
                              int local37_31_mc5f8fc89a8a93d8b = local33_27_mc5f8fc89a8a93d8b + 9;
                              this.drawTagIcon(
                                 arg0_mc5f8fc89a8a93d8b, local36_30_mc5f8fc89a8a93d8b, local37_31_mc5f8fc89a8a93d8b, local34_28_mc5f8fc89a8a93d8b.icon()
                              );
                           }
                        }

                        boolean var56;
                        label67: {
                           if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
                              BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
                              if (BetterMinecraft.enhancementOptions.isSelected("Чат")) {
                                 var56 = true;
                                 break label67;
                              }
                           }

                           var56 = false;
                        }

                        boolean local35_35_mc5f8fc89a8a93d8b = var56;
                        float local36_36_mc5f8fc89a8a93d8b = 0.0F;
                        if (local35_35_mc5f8fc89a8a93d8b) {
                           FormattedCharSequence local37_37_mc5f8fc89a8a93d8b = local25_17_mc5f8fc89a8a93d8b.content();
                           long local38_38_mc5f8fc89a8a93d8b = System.currentTimeMillis();
                           Long local40_39_mc5f8fc89a8a93d8b = this.lineSpawnTime.get(local37_37_mc5f8fc89a8a93d8b);
                           if (local40_39_mc5f8fc89a8a93d8b == null) {
                              if (local26_18_mc5f8fc89a8a93d8b < 10) {
                                 local40_39_mc5f8fc89a8a93d8b = local38_38_mc5f8fc89a8a93d8b;
                                 this.lineSpawnTime.put(local37_37_mc5f8fc89a8a93d8b, local40_39_mc5f8fc89a8a93d8b);
                              } else {
                                 local40_39_mc5f8fc89a8a93d8b = local38_38_mc5f8fc89a8a93d8b - 1000L;
                              }
                           }

                           float local41_42_mc5f8fc89a8a93d8b = Mth.clamp(
                              (float)(local38_38_mc5f8fc89a8a93d8b - local40_39_mc5f8fc89a8a93d8b) / 250.0F, 0.0F, 1.0F
                           );
                           float local42_43_mc5f8fc89a8a93d8b = (float)Easings.EXPO_OUT.ease(local41_42_mc5f8fc89a8a93d8b);
                           local36_36_mc5f8fc89a8a93d8b = (1.0F - local42_43_mc5f8fc89a8a93d8b) * -20.0F;
                        }

                        arg0_mc5f8fc89a8a93d8b.pose().pushPose();
                        arg0_mc5f8fc89a8a93d8b.pose().translate(local36_36_mc5f8fc89a8a93d8b, 0.0F, 50.0F);
                        arg0_mc5f8fc89a8a93d8b.drawString(
                           this.minecraft.font,
                           local25_17_mc5f8fc89a8a93d8b.content(),
                           0,
                           local33_27_mc5f8fc89a8a93d8b,
                           ARGB.color(local29_23_mc5f8fc89a8a93d8b, -1)
                        );
                        arg0_mc5f8fc89a8a93d8b.pose().popPose();
                     }
                  }
               }
            }

            long local23_47_mc5f8fc89a8a93d8b = this.minecraft.getChatListener().queueSize();
            if (local23_47_mc5f8fc89a8a93d8b > 0L) {
               int local25_48_mc5f8fc89a8a93d8b = (int)(128.0 * local14_9_mc5f8fc89a8a93d8b);
               int local26_49_mc5f8fc89a8a93d8b = (int)(255.0 * local16_10_mc5f8fc89a8a93d8b);
               arg0_mc5f8fc89a8a93d8b.pose().pushPose();
               arg0_mc5f8fc89a8a93d8b.pose().translate(0.0F, local12_7_mc5f8fc89a8a93d8b, 0.0F);
               arg0_mc5f8fc89a8a93d8b.fill(-2, 0, local10_5_mc5f8fc89a8a93d8b + 4, 9, local26_49_mc5f8fc89a8a93d8b << 24);
               arg0_mc5f8fc89a8a93d8b.pose().translate(0.0F, 0.0F, 50.0F);
               arg0_mc5f8fc89a8a93d8b.drawString(
                  this.minecraft.font,
                  Component.translatable("chat.queue", local23_47_mc5f8fc89a8a93d8b),
                  0,
                  1,
                  16777215 + (local25_48_mc5f8fc89a8a93d8b << 24)
               );
               arg0_mc5f8fc89a8a93d8b.pose().popPose();
            }

            if (arg4_mc5f8fc89a8a93d8b) {
               int local25_51_mc5f8fc89a8a93d8b = this.getLineHeight();
               int local26_52_mc5f8fc89a8a93d8b = local7_2_mc5f8fc89a8a93d8b * local25_51_mc5f8fc89a8a93d8b;
               int local27_53_mc5f8fc89a8a93d8b = local22_14_mc5f8fc89a8a93d8b * local25_51_mc5f8fc89a8a93d8b;
               int local28_54_mc5f8fc89a8a93d8b = this.chatScrollbarPos * local27_53_mc5f8fc89a8a93d8b / local7_2_mc5f8fc89a8a93d8b
                  - local12_7_mc5f8fc89a8a93d8b;
               int local29_55_mc5f8fc89a8a93d8b = local27_53_mc5f8fc89a8a93d8b * local27_53_mc5f8fc89a8a93d8b / local26_52_mc5f8fc89a8a93d8b;
               if (local26_52_mc5f8fc89a8a93d8b != local27_53_mc5f8fc89a8a93d8b) {
                  int local30_58_mc5f8fc89a8a93d8b = local28_54_mc5f8fc89a8a93d8b > 0 ? 170 : 96;
                  int local31_61_mc5f8fc89a8a93d8b = this.newMessageSinceScroll ? 13382451 : 3355562;
                  int local32_62_mc5f8fc89a8a93d8b = local10_5_mc5f8fc89a8a93d8b + 4;
                  arg0_mc5f8fc89a8a93d8b.fill(
                     local32_62_mc5f8fc89a8a93d8b,
                     -local28_54_mc5f8fc89a8a93d8b,
                     local32_62_mc5f8fc89a8a93d8b + 2,
                     -local28_54_mc5f8fc89a8a93d8b - local29_55_mc5f8fc89a8a93d8b,
                     100,
                     local31_61_mc5f8fc89a8a93d8b + (local30_58_mc5f8fc89a8a93d8b << 24)
                  );
                  arg0_mc5f8fc89a8a93d8b.fill(
                     local32_62_mc5f8fc89a8a93d8b + 2,
                     -local28_54_mc5f8fc89a8a93d8b,
                     local32_62_mc5f8fc89a8a93d8b + 1,
                     -local28_54_mc5f8fc89a8a93d8b - local29_55_mc5f8fc89a8a93d8b,
                     100,
                     13421772 + (local30_58_mc5f8fc89a8a93d8b << 24)
                  );
               }
            }

            arg0_mc5f8fc89a8a93d8b.pose().popPose();
            local8_3_mc5f8fc89a8a93d8b.pop();
         }
      }
   }

   public static int getWidth(double arg0_m1b9e2ea8c75db43a) {
      int local2_1_m1b9e2ea8c75db43a = 320;
      int local3_2_m1b9e2ea8c75db43a = 40;
      return Mth.floor(arg0_m1b9e2ea8c75db43a * 280.0 + 40.0);
   }

   private void drawTagIcon(
      GuiGraphics arg0_me37425a8b7a10ade, int arg1_me37425a8b7a10ade, int arg2_me37425a8b7a10ade, GuiMessageTag.Icon arg3_me37425a8b7a10ade
   ) {
      int local5_1_me37425a8b7a10ade = arg2_me37425a8b7a10ade - arg3_me37425a8b7a10ade.height - 1;
      arg3_me37425a8b7a10ade.draw(arg0_me37425a8b7a10ade, arg1_me37425a8b7a10ade, local5_1_me37425a8b7a10ade);
   }

   public void deleteMessage(MessageSignature arg0_m01275a2acece1764) {
      ChatComponent.DelayedMessageDeletion local2_1_m01275a2acece1764 = this.deleteMessageOrDelay(arg0_m01275a2acece1764);
      if (local2_1_m01275a2acece1764 != null) {
         this.messageDeletionQueue.add(local2_1_m01275a2acece1764);
      }
   }

   public int getHeight() {
      return getHeight(this.isChatFocused() ? this.minecraft.options.chatHeightFocused().get() : this.minecraft.options.chatHeightUnfocused().get());
   }

   private int getMessageEndIndexAt(double arg0_m3dd03751f7b943e6, double arg1_m3dd03751f7b943e6) {
      int local5_1_m3dd03751f7b943e6 = this.getMessageLineIndexAt(arg0_m3dd03751f7b943e6, arg1_m3dd03751f7b943e6);
      if (local5_1_m3dd03751f7b943e6 == -1) {
         return -1;
      }

      while (local5_1_m3dd03751f7b943e6 >= 0) {
         if (this.trimmedMessages.get(local5_1_m3dd03751f7b943e6).endOfEntry()) {
            return local5_1_m3dd03751f7b943e6;
         }

         local5_1_m3dd03751f7b943e6--;
      }

      return local5_1_m3dd03751f7b943e6;
   }

   public double getScale() {
      return this.minecraft.options.chatScale().get();
   }

   public void scrollChat(int arg0_mfe902a38b524e814) {
      this.chatScrollbarPos += arg0_mfe902a38b524e814;
      int local2_1_mfe902a38b524e814 = this.trimmedMessages.size();
      if (this.chatScrollbarPos > local2_1_mfe902a38b524e814 - this.getLinesPerPage()) {
         this.chatScrollbarPos = local2_1_mfe902a38b524e814 - this.getLinesPerPage();
      }

      if (this.chatScrollbarPos <= 0) {
         this.chatScrollbarPos = 0;
         this.newMessageSinceScroll = false;
      }
   }

   public static double defaultUnfocusedPct() {
      int local0_0_md33cfd2c504612aa = 180;
      int local1_1_md33cfd2c504612aa = 20;
      return 70.0 / (getHeight(1.0) - 20);
   }

   private void addMessageToQueue(GuiMessage arg0_m4c96436f3ec9cbf8) {
      this.allMessages.add(0, arg0_m4c96436f3ec9cbf8);

      while (this.allMessages.size() > 100) {
         this.allMessages.remove(this.allMessages.size() - 1);
      }
   }

   public int getLinesPerPage() {
      return this.getHeight() / this.getLineHeight();
   }

   @OnlyIn(Dist.CLIENT)
   record DelayedMessageDeletion(MessageSignature signature, int deletableAfter) {
   }

   @OnlyIn(Dist.CLIENT)
   public static class State {
      final List<GuiMessage> messages;
      final List<String> history;
      final List<ChatComponent.DelayedMessageDeletion> delayedMessageDeletions;

      public State(List<GuiMessage> var1, List<String> var2, List<ChatComponent.DelayedMessageDeletion> var3) {
         this.messages = var1;
         this.history = var2;
         this.delayedMessageDeletions = var3;
      }
   }
}
