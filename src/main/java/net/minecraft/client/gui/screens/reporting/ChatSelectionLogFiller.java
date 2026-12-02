package net.minecraft.client.gui.screens.reporting;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatEvent;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.client.multiplayer.chat.report.ChatReportContextBuilder;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.SignedMessageLink;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChatSelectionLogFiller {
   private final ChatLog log;
   private final ChatReportContextBuilder contextBuilder;
   private final Predicate<LoggedChatMessage.Player> canReport;
   @Nullable
   private SignedMessageLink previousLink = null;
   private int eventId;
   private int missedCount;
   @Nullable
   private PlayerChatMessage lastMessage;

   private boolean acceptMessage(ChatSelectionLogFiller.Output arg0_m64f727ad0ec85ab7, LoggedChatMessage.Player arg1_m64f727ad0ec85ab7) {
      PlayerChatMessage local3_1_m64f727ad0ec85ab7 = arg1_m64f727ad0ec85ab7.message();
      boolean local4_2_m64f727ad0ec85ab7 = this.contextBuilder.acceptContext(local3_1_m64f727ad0ec85ab7);
      if (this.canReport.test(arg1_m64f727ad0ec85ab7)) {
         this.contextBuilder.trackContext(local3_1_m64f727ad0ec85ab7);
         if (this.previousLink != null && !this.previousLink.isDescendantOf(local3_1_m64f727ad0ec85ab7.link())) {
            arg0_m64f727ad0ec85ab7.acceptDivider(
               Component.translatable("gui.chatSelection.join", arg1_m64f727ad0ec85ab7.profile().getName()).withStyle(ChatFormatting.YELLOW)
            );
         }

         this.previousLink = local3_1_m64f727ad0ec85ab7.link();
         return true;
      } else {
         return local4_2_m64f727ad0ec85ab7;
      }
   }

   public void fillNextPage(int arg0_m29286f92ef4bea1c, ChatSelectionLogFiller.Output arg1_m29286f92ef4bea1c) {
      int local3_1_m29286f92ef4bea1c = 0;

      while (local3_1_m29286f92ef4bea1c < arg0_m29286f92ef4bea1c) {
         LoggedChatEvent local4_2_m29286f92ef4bea1c = this.log.lookup(this.eventId);
         if (local4_2_m29286f92ef4bea1c == null) {
            break;
         }

         int local5_4_m29286f92ef4bea1c = this.eventId--;
         if (local4_2_m29286f92ef4bea1c instanceof LoggedChatMessage.Player local6_5_m29286f92ef4bea1c
            && !local6_5_m29286f92ef4bea1c.message().equals(this.lastMessage)) {
            if (this.acceptMessage(arg1_m29286f92ef4bea1c, local6_5_m29286f92ef4bea1c)) {
               if (this.missedCount > 0) {
                  arg1_m29286f92ef4bea1c.acceptDivider(Component.translatable("gui.chatSelection.fold", this.missedCount));
                  this.missedCount = 0;
               }

               arg1_m29286f92ef4bea1c.acceptMessage(local5_4_m29286f92ef4bea1c, local6_5_m29286f92ef4bea1c);
               local3_1_m29286f92ef4bea1c++;
            } else {
               this.missedCount++;
            }

            this.lastMessage = local6_5_m29286f92ef4bea1c.message();
         }
      }
   }

   public ChatSelectionLogFiller(ReportingContext arg0_md284fc8fd2b61499, Predicate<LoggedChatMessage.Player> arg1_md284fc8fd2b61499) {
      this.log = arg0_md284fc8fd2b61499.chatLog();
      this.contextBuilder = new ChatReportContextBuilder(arg0_md284fc8fd2b61499.sender().reportLimits().leadingContextMessageCount());
      this.canReport = arg1_md284fc8fd2b61499;
      this.eventId = this.log.end();
   }

   @OnlyIn(Dist.CLIENT)
   public interface Output {
      void acceptDivider(Component var1);

      void acceptMessage(int var1, LoggedChatMessage.Player var2);
   }
}
