package net.minecraft.network.chat;

import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import java.security.SignatureException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureUpdater;

public record LastSeenMessages(List<MessageSignature> entries) {
   public static final Codec<LastSeenMessages> CODEC = MessageSignature.CODEC.listOf().xmap(LastSeenMessages::new, LastSeenMessages::entries);
   public static LastSeenMessages EMPTY = new LastSeenMessages(List.of());
   public static final int LAST_SEEN_MESSAGES_MAX_LENGTH = 20;

   public LastSeenMessages.Packed pack(MessageSignatureCache var1) {
      return new LastSeenMessages.Packed(this.entries.stream().map(var1x -> var1x.pack(var1)).toList());
   }

   public void updateSignature(SignatureUpdater.Output var1) throws SignatureException {
      var1.update(Ints.toByteArray(this.entries.size()));

      for (MessageSignature var3 : this.entries) {
         var1.update(var3.bytes());
      }
   }

   public record Packed(List<MessageSignature.Packed> entries) {
      public static final LastSeenMessages.Packed EMPTY = new LastSeenMessages.Packed(List.of());

      public void write(FriendlyByteBuf var1) {
         var1.writeCollection(this.entries, MessageSignature.Packed::write);
      }

      public Packed(FriendlyByteBuf var1) {
         this(var1.<MessageSignature.Packed, ArrayList<MessageSignature.Packed>>readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 20), MessageSignature.Packed::read));
      }

      public Optional<LastSeenMessages> unpack(MessageSignatureCache var1) {
         ArrayList var2 = new ArrayList(this.entries.size());

         for (MessageSignature.Packed var4 : this.entries) {
            java.util.Optional<net.minecraft.network.chat.MessageSignature> var5 = var4.unpack(var1);
            if (var5.isEmpty()) {
               return Optional.empty();
            }

            var2.add((MessageSignature)var5.get());
         }

         return Optional.of(new LastSeenMessages(var2));
      }
   }

   public record Update(int offset, BitSet acknowledged) {
      public void write(FriendlyByteBuf arg0_mfeeec48ec4846286) {
         arg0_mfeeec48ec4846286.writeVarInt(this.offset);
         arg0_mfeeec48ec4846286.writeFixedBitSet(this.acknowledged, 20);
      }

      public Update(FriendlyByteBuf arg0_mdd0d352e8564f6af) {
         this(arg0_mdd0d352e8564f6af.readVarInt(), arg0_mdd0d352e8564f6af.readFixedBitSet(20));
      }
   }
}
