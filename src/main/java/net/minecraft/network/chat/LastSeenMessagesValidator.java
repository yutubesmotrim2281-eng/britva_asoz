package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.Optional;
import javax.annotation.Nullable;

public class LastSeenMessagesValidator {
   private final int lastSeenCount;
   private final ObjectList<LastSeenTrackedEntry> trackedMessages = new ObjectArrayList<>();
   @Nullable
   private MessageSignature lastPendingMessage;

   public LastSeenMessagesValidator(int arg0_mb009987c7dfeea3b) {
      this.lastSeenCount = arg0_mb009987c7dfeea3b;

      for (int local2_1_mb009987c7dfeea3b = 0; local2_1_mb009987c7dfeea3b < arg0_mb009987c7dfeea3b; local2_1_mb009987c7dfeea3b++) {
         this.trackedMessages.add(null);
      }
   }

   public Optional<LastSeenMessages> applyUpdate(LastSeenMessages.Update arg0_me4185ff808f412a4) {
      if (!this.applyOffset(arg0_me4185ff808f412a4.offset())) {
         return Optional.empty();
      }

      ObjectList<MessageSignature> local2_2_me4185ff808f412a4 = new ObjectArrayList<>(arg0_me4185ff808f412a4.acknowledged().cardinality());
      if (arg0_me4185ff808f412a4.acknowledged().length() > this.lastSeenCount) {
         return Optional.empty();
      }

      for (int local3_4_me4185ff808f412a4 = 0; local3_4_me4185ff808f412a4 < this.lastSeenCount; local3_4_me4185ff808f412a4++) {
         boolean local4_5_me4185ff808f412a4 = arg0_me4185ff808f412a4.acknowledged().get(local3_4_me4185ff808f412a4);
         LastSeenTrackedEntry local5_6_me4185ff808f412a4 = this.trackedMessages.get(local3_4_me4185ff808f412a4);
         if (local4_5_me4185ff808f412a4) {
            if (local5_6_me4185ff808f412a4 == null) {
               return Optional.empty();
            }

            this.trackedMessages.set(local3_4_me4185ff808f412a4, local5_6_me4185ff808f412a4.acknowledge());
            local2_2_me4185ff808f412a4.add(local5_6_me4185ff808f412a4.signature());
         } else {
            if (local5_6_me4185ff808f412a4 != null && !local5_6_me4185ff808f412a4.pending()) {
               return Optional.empty();
            }

            this.trackedMessages.set(local3_4_me4185ff808f412a4, null);
         }
      }

      return Optional.of(new LastSeenMessages(local2_2_me4185ff808f412a4));
   }

   public boolean applyOffset(int arg0_mf38cc73669a116be) {
      int local2_1_mf38cc73669a116be = this.trackedMessages.size() - this.lastSeenCount;
      if (arg0_mf38cc73669a116be >= 0 && arg0_mf38cc73669a116be <= local2_1_mf38cc73669a116be) {
         this.trackedMessages.removeElements(0, arg0_mf38cc73669a116be);
         return true;
      } else {
         return false;
      }
   }

   public void addPending(MessageSignature arg0_mde31e0e58b08e4eb) {
      if (!arg0_mde31e0e58b08e4eb.equals(this.lastPendingMessage)) {
         this.trackedMessages.add(new LastSeenTrackedEntry(arg0_mde31e0e58b08e4eb, true));
         this.lastPendingMessage = arg0_mde31e0e58b08e4eb;
      }
   }

   public int trackedMessagesCount() {
      return this.trackedMessages.size();
   }
}
