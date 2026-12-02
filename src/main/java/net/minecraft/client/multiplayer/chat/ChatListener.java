package net.minecraft.client.multiplayer.chat;

import com.google.common.collect.Queues;
import com.mojang.authlib.GameProfile;
import java.time.Instant;
import java.util.Deque;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.StringDecomposer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;

@OnlyIn(Dist.CLIENT)
public class ChatListener {
   private static final Component CHAT_VALIDATION_ERROR = Component.translatable("chat.validation_error").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC);
   private final Minecraft minecraft;
   private final Deque<ChatListener.Message> delayedMessageQueue = Queues.newArrayDeque();
   private long messageDelay;
   private long previousMessageTime;

   public long queueSize() {
      return this.delayedMessageQueue.size();
   }

   private boolean showMessageToPlayer(
      ChatType.Bound arg0_m52ae91fa552a1cf1,
      PlayerChatMessage arg1_m52ae91fa552a1cf1,
      Component arg2_m52ae91fa552a1cf1,
      GameProfile arg3_m52ae91fa552a1cf1,
      boolean arg4_m52ae91fa552a1cf1,
      Instant arg5_m52ae91fa552a1cf1
   ) {
      ChatTrustLevel local7_1_m52ae91fa552a1cf1 = this.evaluateTrustLevel(arg1_m52ae91fa552a1cf1, arg2_m52ae91fa552a1cf1, arg5_m52ae91fa552a1cf1);
      if (arg4_m52ae91fa552a1cf1 && local7_1_m52ae91fa552a1cf1.isNotSecure()) {
         return false;
      }

      if (!this.minecraft.isBlocked(arg1_m52ae91fa552a1cf1.sender()) && !arg1_m52ae91fa552a1cf1.isFullyFiltered()) {
         GuiMessageTag local8_3_m52ae91fa552a1cf1 = local7_1_m52ae91fa552a1cf1.createTag(arg1_m52ae91fa552a1cf1);
         MessageSignature local9_4_m52ae91fa552a1cf1 = arg1_m52ae91fa552a1cf1.signature();
         FilterMask local10_5_m52ae91fa552a1cf1 = arg1_m52ae91fa552a1cf1.filterMask();
         if (local10_5_m52ae91fa552a1cf1.isEmpty()) {
            this.minecraft.gui.getChat().addMessage(arg2_m52ae91fa552a1cf1, local9_4_m52ae91fa552a1cf1, local8_3_m52ae91fa552a1cf1);
            this.narrateChatMessage(arg0_m52ae91fa552a1cf1, arg1_m52ae91fa552a1cf1.decoratedContent());
         } else {
            Component local11_7_m52ae91fa552a1cf1 = local10_5_m52ae91fa552a1cf1.applyWithFormatting(arg1_m52ae91fa552a1cf1.signedContent());
            if (local11_7_m52ae91fa552a1cf1 != null) {
               this.minecraft
                  .gui
                  .getChat()
                  .addMessage(arg0_m52ae91fa552a1cf1.decorate(local11_7_m52ae91fa552a1cf1), local9_4_m52ae91fa552a1cf1, local8_3_m52ae91fa552a1cf1);
               this.narrateChatMessage(arg0_m52ae91fa552a1cf1, local11_7_m52ae91fa552a1cf1);
            }
         }

         this.logPlayerMessage(arg1_m52ae91fa552a1cf1, arg0_m52ae91fa552a1cf1, arg3_m52ae91fa552a1cf1, local7_1_m52ae91fa552a1cf1);
         this.previousMessageTime = Util.getMillis();
         return true;
      } else {
         return false;
      }
   }

   public boolean removeFromDelayedMessageQueue(MessageSignature arg0_mdf987f7cca3f2369) {
      return this.delayedMessageQueue.removeIf(arg1_m04cd0e411435f6a1 -> arg0_mdf987f7cca3f2369.equals(arg1_m04cd0e411435f6a1.signature()));
   }

   public ChatListener(Minecraft arg0_mcbeaef905edff1b4) {
      this.minecraft = arg0_mcbeaef905edff1b4;
   }

   public void handleDisguisedChatMessage(Component arg0_m393b34c51a294ae9, ChatType.Bound arg1_m393b34c51a294ae9) {
      Instant local3_1_m393b34c51a294ae9 = Instant.now();
      this.handleMessage(null, () -> {
         Component local4_1_maf94849209b6f86d = arg1_m393b34c51a294ae9.decorate(arg0_m393b34c51a294ae9);
         this.minecraft.gui.getChat().addMessage(local4_1_maf94849209b6f86d);
         this.narrateChatMessage(arg1_m393b34c51a294ae9, arg0_m393b34c51a294ae9);
         this.logSystemMessage(local4_1_maf94849209b6f86d, local3_1_m393b34c51a294ae9);
         this.previousMessageTime = Util.getMillis();
         return true;
      });
   }

   public void handlePlayerChatMessage(PlayerChatMessage arg0_m3f6ece8ceda8c3f0, GameProfile arg1_m3f6ece8ceda8c3f0, ChatType.Bound arg2_m3f6ece8ceda8c3f0) {
      boolean local4_1_m3f6ece8ceda8c3f0 = this.minecraft.options.onlyShowSecureChat().get();
      PlayerChatMessage local5_4_m3f6ece8ceda8c3f0 = local4_1_m3f6ece8ceda8c3f0 ? arg0_m3f6ece8ceda8c3f0.removeUnsignedContent() : arg0_m3f6ece8ceda8c3f0;
      Component local6_5_m3f6ece8ceda8c3f0 = arg2_m3f6ece8ceda8c3f0.decorate(local5_4_m3f6ece8ceda8c3f0.decoratedContent());
      Instant local7_6_m3f6ece8ceda8c3f0 = Instant.now();
      this.handleMessage(
         arg0_m3f6ece8ceda8c3f0.signature(),
         () -> {
            boolean local7_1_m2f2ca4c185ec2dd2 = this.showMessageToPlayer(
               arg2_m3f6ece8ceda8c3f0,
               arg0_m3f6ece8ceda8c3f0,
               local6_5_m3f6ece8ceda8c3f0,
               arg1_m3f6ece8ceda8c3f0,
               local4_1_m3f6ece8ceda8c3f0,
               local7_6_m3f6ece8ceda8c3f0
            );
            ClientPacketListener local8_2_m2f2ca4c185ec2dd2 = this.minecraft.getConnection();
            if (local8_2_m2f2ca4c185ec2dd2 != null) {
               local8_2_m2f2ca4c185ec2dd2.markMessageAsProcessed(arg0_m3f6ece8ceda8c3f0, local7_1_m2f2ca4c185ec2dd2);
            }

            return local7_1_m2f2ca4c185ec2dd2;
         }
      );
   }

   private void logSystemMessage(Component arg0_m878104ed7779ace7, Instant arg1_m878104ed7779ace7) {
      ChatLog local3_1_m878104ed7779ace7 = this.minecraft.getReportingContext().chatLog();
      local3_1_m878104ed7779ace7.push(LoggedChatMessage.system(arg0_m878104ed7779ace7, arg1_m878104ed7779ace7));
   }

   public void tick() {
      if (this.messageDelay != 0L && Util.getMillis() >= this.previousMessageTime + this.messageDelay) {
         ChatListener.Message local1_1_m93cadbdd1c2e4f34 = this.delayedMessageQueue.poll();

         while (local1_1_m93cadbdd1c2e4f34 != null && !local1_1_m93cadbdd1c2e4f34.accept()) {
            local1_1_m93cadbdd1c2e4f34 = this.delayedMessageQueue.poll();
         }
      }
   }

   public void handleSystemMessage(Component arg0_m0178eda8c7202338, boolean arg1_m0178eda8c7202338) {
      if (!this.minecraft.options.hideMatchedNames().get() || !this.minecraft.isBlocked(this.guessChatUUID(arg0_m0178eda8c7202338))) {
         if (arg1_m0178eda8c7202338) {
            this.minecraft.gui.setOverlayMessage(arg0_m0178eda8c7202338, false);
         } else {
            this.minecraft.gui.getChat().addMessage(arg0_m0178eda8c7202338);
            this.logSystemMessage(arg0_m0178eda8c7202338, Instant.now());
         }

         this.minecraft.getNarrator().say(arg0_m0178eda8c7202338);
      }
   }

   private UUID guessChatUUID(Component arg0_m77e50edd87f1592b) {
      String local2_1_m77e50edd87f1592b = StringDecomposer.getPlainText(arg0_m77e50edd87f1592b);
      String local3_2_m77e50edd87f1592b = StringUtils.substringBetween(local2_1_m77e50edd87f1592b, "<", ">");
      return local3_2_m77e50edd87f1592b == null ? Util.NIL_UUID : this.minecraft.getPlayerSocialManager().getDiscoveredUUID(local3_2_m77e50edd87f1592b);
   }

   private void logPlayerMessage(
      PlayerChatMessage arg0_m3257dd3a0faaa240,
      ChatType.Bound arg1_m3257dd3a0faaa240,
      GameProfile arg2_m3257dd3a0faaa240,
      ChatTrustLevel arg3_m3257dd3a0faaa240
   ) {
      ChatLog local5_1_m3257dd3a0faaa240 = this.minecraft.getReportingContext().chatLog();
      local5_1_m3257dd3a0faaa240.push(LoggedChatMessage.player(arg2_m3257dd3a0faaa240, arg0_m3257dd3a0faaa240, arg3_m3257dd3a0faaa240));
   }

   private ChatTrustLevel evaluateTrustLevel(PlayerChatMessage arg0_m211baa01ecb2fd80, Component arg1_m211baa01ecb2fd80, Instant arg2_m211baa01ecb2fd80) {
      return this.isSenderLocalPlayer(arg0_m211baa01ecb2fd80.sender())
         ? ChatTrustLevel.SECURE
         : ChatTrustLevel.evaluate(arg0_m211baa01ecb2fd80, arg1_m211baa01ecb2fd80, arg2_m211baa01ecb2fd80);
   }

   private void handleMessage(@Nullable MessageSignature arg0_m62a9ec69e934afa6, BooleanSupplier arg1_m62a9ec69e934afa6) {
      if (this.willDelayMessages()) {
         this.delayedMessageQueue.add(new ChatListener.Message(arg0_m62a9ec69e934afa6, arg1_m62a9ec69e934afa6));
      } else {
         arg1_m62a9ec69e934afa6.getAsBoolean();
      }
   }

   public void acceptNextDelayedMessage() {
      this.delayedMessageQueue.remove().accept();
   }

   private void narrateChatMessage(ChatType.Bound arg0_m0d136c1191c8719d, Component arg1_m0d136c1191c8719d) {
      this.minecraft.getNarrator().sayChat(arg0_m0d136c1191c8719d.decorateNarration(arg1_m0d136c1191c8719d));
   }

   public void handleChatMessageError(UUID arg0_m16d8fe7269246ee1, ChatType.Bound arg1_m16d8fe7269246ee1) {
      this.handleMessage(null, () -> {
         if (this.minecraft.isBlocked(arg0_m16d8fe7269246ee1)) {
            return false;
         }

         Component local3_2_m4a125b2306ec1795 = arg1_m16d8fe7269246ee1.decorate(CHAT_VALIDATION_ERROR);
         this.minecraft.gui.getChat().addMessage(local3_2_m4a125b2306ec1795, null, GuiMessageTag.chatError());
         this.previousMessageTime = Util.getMillis();
         return true;
      });
   }

   private boolean willDelayMessages() {
      return this.messageDelay > 0L && Util.getMillis() < this.previousMessageTime + this.messageDelay;
   }

   public void setMessageDelay(double arg0_m1b28849293616840) {
      long local3_1_m1b28849293616840 = (long)(arg0_m1b28849293616840 * 1000.0);
      if (local3_1_m1b28849293616840 == 0L && this.messageDelay > 0L) {
         this.delayedMessageQueue.forEach(ChatListener.Message::accept);
         this.delayedMessageQueue.clear();
      }

      this.messageDelay = local3_1_m1b28849293616840;
   }

   private boolean isSenderLocalPlayer(UUID arg0_m4f560c0edfc0c432) {
      if (this.minecraft.isLocalServer() && this.minecraft.player != null) {
         UUID local2_1_m4f560c0edfc0c432 = this.minecraft.player.getGameProfile().getId();
         return local2_1_m4f560c0edfc0c432.equals(arg0_m4f560c0edfc0c432);
      } else {
         return false;
      }
   }

   public void clearQueue() {
      this.delayedMessageQueue.forEach(ChatListener.Message::accept);
      this.delayedMessageQueue.clear();
   }

   @OnlyIn(Dist.CLIENT)
   record Message(@Nullable MessageSignature signature, BooleanSupplier handler) {
      public boolean accept() {
         return this.handler.getAsBoolean();
      }
   }
}
