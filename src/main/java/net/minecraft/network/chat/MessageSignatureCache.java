package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

public class MessageSignatureCache {
   public static final int NOT_FOUND = -1;
   private static final int DEFAULT_CAPACITY = 128;
   private final MessageSignature[] entries;

   @Nullable
   public MessageSignature unpack(int arg0_mb4019e1d3a1308db) {
      return this.entries[arg0_mb4019e1d3a1308db];
   }

   public void push(SignedMessageBody arg0_m9f04767a13bcc513, @Nullable MessageSignature arg1_m9f04767a13bcc513) {
      List<MessageSignature> local3_1_m9f04767a13bcc513 = arg0_m9f04767a13bcc513.lastSeen().entries();
      ArrayDeque<MessageSignature> local4_2_m9f04767a13bcc513 = new ArrayDeque<>(local3_1_m9f04767a13bcc513.size() + 1);
      local4_2_m9f04767a13bcc513.addAll(local3_1_m9f04767a13bcc513);
      if (arg1_m9f04767a13bcc513 != null) {
         local4_2_m9f04767a13bcc513.add(arg1_m9f04767a13bcc513);
      }

      this.push(local4_2_m9f04767a13bcc513);
   }

   @VisibleForTesting
   void push(List<MessageSignature> arg0_m36b0a86379731f6a) {
      this.push(new ArrayDeque<>(arg0_m36b0a86379731f6a));
   }

   public static MessageSignatureCache createDefault() {
      return new MessageSignatureCache(128);
   }

   public MessageSignatureCache(int arg0_m82acca97f2fbfad3) {
      this.entries = new MessageSignature[arg0_m82acca97f2fbfad3];
   }

   public int pack(MessageSignature arg0_ma6ee83c46dc50394) {
      for (int local2_1_ma6ee83c46dc50394 = 0; local2_1_ma6ee83c46dc50394 < this.entries.length; local2_1_ma6ee83c46dc50394++) {
         if (arg0_ma6ee83c46dc50394.equals(this.entries[local2_1_ma6ee83c46dc50394])) {
            return local2_1_ma6ee83c46dc50394;
         }
      }

      return -1;
   }

   private void push(ArrayDeque<MessageSignature> arg0_m08e6e119e6b416f2) {
      Set<MessageSignature> local2_1_m08e6e119e6b416f2 = new ObjectOpenHashSet<>(arg0_m08e6e119e6b416f2);

      for (int local3_2_m08e6e119e6b416f2 = 0;
         !arg0_m08e6e119e6b416f2.isEmpty() && local3_2_m08e6e119e6b416f2 < this.entries.length;
         local3_2_m08e6e119e6b416f2++
      ) {
         MessageSignature local4_3_m08e6e119e6b416f2 = this.entries[local3_2_m08e6e119e6b416f2];
         this.entries[local3_2_m08e6e119e6b416f2] = arg0_m08e6e119e6b416f2.removeLast();
         if (local4_3_m08e6e119e6b416f2 != null && !local2_1_m08e6e119e6b416f2.contains(local4_3_m08e6e119e6b416f2)) {
            arg0_m08e6e119e6b416f2.addFirst(local4_3_m08e6e119e6b416f2);
         }
      }
   }
}
