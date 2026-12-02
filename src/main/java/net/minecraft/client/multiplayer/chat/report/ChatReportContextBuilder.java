package net.minecraft.client.multiplayer.chat.report;

import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChatReportContextBuilder {
   final int leadingCount;
   private final List<ChatReportContextBuilder.Collector> activeCollectors = new ArrayList<>();

   public void collectAllContext(ChatLog arg0_m0124873c8751d4eb, IntCollection arg1_m0124873c8751d4eb, ChatReportContextBuilder.Handler arg2_m0124873c8751d4eb) {
      IntSortedSet local4_1_m0124873c8751d4eb = new IntRBTreeSet(arg1_m0124873c8751d4eb);

      for (int local5_2_m0124873c8751d4eb = local4_1_m0124873c8751d4eb.lastInt();
         local5_2_m0124873c8751d4eb >= arg0_m0124873c8751d4eb.start() && (this.isActive() || !local4_1_m0124873c8751d4eb.isEmpty());
         local5_2_m0124873c8751d4eb--
      ) {
         if (arg0_m0124873c8751d4eb.lookup(local5_2_m0124873c8751d4eb) instanceof LoggedChatMessage.Player local7_5_m0124873c8751d4eb) {
            boolean local8_6_m0124873c8751d4eb = this.acceptContext(local7_5_m0124873c8751d4eb.message());
            if (local4_1_m0124873c8751d4eb.remove(local5_2_m0124873c8751d4eb)) {
               this.trackContext(local7_5_m0124873c8751d4eb.message());
               arg2_m0124873c8751d4eb.accept(local5_2_m0124873c8751d4eb, local7_5_m0124873c8751d4eb);
            } else if (local8_6_m0124873c8751d4eb) {
               arg2_m0124873c8751d4eb.accept(local5_2_m0124873c8751d4eb, local7_5_m0124873c8751d4eb);
            }
         }
      }
   }

   public boolean isActive() {
      return !this.activeCollectors.isEmpty();
   }

   public ChatReportContextBuilder(int arg0_m095b5dd7764af64e) {
      this.leadingCount = arg0_m095b5dd7764af64e;
   }

   public void trackContext(PlayerChatMessage arg0_m3b5558c63a7421f7) {
      this.activeCollectors.add(new ChatReportContextBuilder.Collector(arg0_m3b5558c63a7421f7));
   }

   public boolean acceptContext(PlayerChatMessage arg0_mf0dc1cb4a272d8d1) {
      boolean local2_1_mf0dc1cb4a272d8d1 = false;
      Iterator<ChatReportContextBuilder.Collector> local3_2_mf0dc1cb4a272d8d1 = this.activeCollectors.iterator();

      while (local3_2_mf0dc1cb4a272d8d1.hasNext()) {
         ChatReportContextBuilder.Collector local4_3_mf0dc1cb4a272d8d1 = local3_2_mf0dc1cb4a272d8d1.next();
         if (local4_3_mf0dc1cb4a272d8d1.accept(arg0_mf0dc1cb4a272d8d1)) {
            local2_1_mf0dc1cb4a272d8d1 = true;
            if (local4_3_mf0dc1cb4a272d8d1.isComplete()) {
               local3_2_mf0dc1cb4a272d8d1.remove();
            }
         }
      }

      return local2_1_mf0dc1cb4a272d8d1;
   }

   @OnlyIn(Dist.CLIENT)
   class Collector {
      private final Set<MessageSignature> lastSeenSignatures;
      private PlayerChatMessage lastChainMessage;
      private boolean collectingChain = true;
      private int count;

      Collector(PlayerChatMessage arg1_m7c8c3acd31cce25d) {
         this.lastSeenSignatures = new ObjectOpenHashSet<>(arg1_m7c8c3acd31cce25d.signedBody().lastSeen().entries());
         this.lastChainMessage = arg1_m7c8c3acd31cce25d;
      }

      boolean isComplete() {
         return this.count >= ChatReportContextBuilder.this.leadingCount || !this.collectingChain && this.lastSeenSignatures.isEmpty();
      }

      boolean accept(PlayerChatMessage arg0_m20831cf958ef5480) {
         if (arg0_m20831cf958ef5480.equals(this.lastChainMessage)) {
            return false;
         }

         boolean local2_2_m20831cf958ef5480 = this.lastSeenSignatures.remove(arg0_m20831cf958ef5480.signature());
         if (this.collectingChain && this.lastChainMessage.sender().equals(arg0_m20831cf958ef5480.sender())) {
            if (this.lastChainMessage.link().isDescendantOf(arg0_m20831cf958ef5480.link())) {
               local2_2_m20831cf958ef5480 = true;
               this.lastChainMessage = arg0_m20831cf958ef5480;
            } else {
               this.collectingChain = false;
            }
         }

         if (local2_2_m20831cf958ef5480) {
            this.count++;
         }

         return local2_2_m20831cf958ef5480;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface Handler {
      void accept(int var1, LoggedChatMessage.Player var2);
   }
}
