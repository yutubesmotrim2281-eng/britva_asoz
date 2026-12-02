package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.BitSet;
import java.util.Objects;
import javax.annotation.Nullable;

public class LastSeenMessagesTracker {
   private final LastSeenTrackedEntry[] trackedMessages;
   private int tail;
   private int offset;
   @Nullable
   private MessageSignature lastTrackedMessage;

   public void ignorePending(MessageSignature arg0_me00c403fdefd5ead) {
      for (int local2_1_me00c403fdefd5ead = 0; local2_1_me00c403fdefd5ead < this.trackedMessages.length; local2_1_me00c403fdefd5ead++) {
         LastSeenTrackedEntry local3_2_me00c403fdefd5ead = this.trackedMessages[local2_1_me00c403fdefd5ead];
         if (local3_2_me00c403fdefd5ead != null
            && local3_2_me00c403fdefd5ead.pending()
            && arg0_me00c403fdefd5ead.equals(local3_2_me00c403fdefd5ead.signature())) {
            this.trackedMessages[local2_1_me00c403fdefd5ead] = null;
            break;
         }
      }
   }

   public LastSeenMessagesTracker.Update generateAndApplyUpdate() {
      int local1_1_mea957087bc41f6b2 = this.getAndClearOffset();
      BitSet local2_2_mea957087bc41f6b2 = new BitSet(this.trackedMessages.length);
      ObjectList<MessageSignature> local3_3_mea957087bc41f6b2 = new ObjectArrayList<>(this.trackedMessages.length);

      for (int local4_4_mea957087bc41f6b2 = 0; local4_4_mea957087bc41f6b2 < this.trackedMessages.length; local4_4_mea957087bc41f6b2++) {
         int local5_5_mea957087bc41f6b2 = (this.tail + local4_4_mea957087bc41f6b2) % this.trackedMessages.length;
         LastSeenTrackedEntry local6_6_mea957087bc41f6b2 = this.trackedMessages[local5_5_mea957087bc41f6b2];
         if (local6_6_mea957087bc41f6b2 != null) {
            local2_2_mea957087bc41f6b2.set(local4_4_mea957087bc41f6b2, true);
            local3_3_mea957087bc41f6b2.add(local6_6_mea957087bc41f6b2.signature());
            this.trackedMessages[local5_5_mea957087bc41f6b2] = local6_6_mea957087bc41f6b2.acknowledge();
         }
      }

      LastSeenMessages local4_9_mea957087bc41f6b2 = new LastSeenMessages(local3_3_mea957087bc41f6b2);
      LastSeenMessages.Update local5_10_mea957087bc41f6b2 = new LastSeenMessages.Update(local1_1_mea957087bc41f6b2, local2_2_mea957087bc41f6b2);
      return new LastSeenMessagesTracker.Update(local4_9_mea957087bc41f6b2, local5_10_mea957087bc41f6b2);
   }

   public LastSeenMessagesTracker(int arg0_mc3553c117f417046) {
      this.trackedMessages = new LastSeenTrackedEntry[arg0_mc3553c117f417046];
   }

   public int getAndClearOffset() {
      int local1_1_me93332e1f7e54d6a = this.offset;
      this.offset = 0;
      return local1_1_me93332e1f7e54d6a;
   }

   public int offset() {
      return this.offset;
   }

   private void addEntry(@Nullable LastSeenTrackedEntry arg0_m50bca025a8ccca2e) {
      int local2_1_m50bca025a8ccca2e = this.tail;
      this.tail = (local2_1_m50bca025a8ccca2e + 1) % this.trackedMessages.length;
      this.offset++;
      this.trackedMessages[local2_1_m50bca025a8ccca2e] = arg0_m50bca025a8ccca2e;
   }

   public boolean addPending(MessageSignature arg0_mda4ec6af323063c7, boolean arg1_mda4ec6af323063c7) {
      if (Objects.equals(arg0_mda4ec6af323063c7, this.lastTrackedMessage)) {
         return false;
      }

      this.lastTrackedMessage = arg0_mda4ec6af323063c7;
      this.addEntry(arg1_mda4ec6af323063c7 ? new LastSeenTrackedEntry(arg0_mda4ec6af323063c7, true) : null);
      return true;
   }

   public record Update(LastSeenMessages lastSeen, LastSeenMessages.Update update) {
   }
}
