package net.minecraft.network.chat;

import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.SignatureException;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.SignatureUpdater;

public record SignedMessageLink(int index, UUID sender, UUID sessionId) {
   public static final Codec<SignedMessageLink> CODEC = RecordCodecBuilder.create(
      arg0_mf9b57c27481f2114 -> arg0_mf9b57c27481f2114.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("index").forGetter(SignedMessageLink::index),
            UUIDUtil.CODEC.fieldOf("sender").forGetter(SignedMessageLink::sender),
            UUIDUtil.CODEC.fieldOf("session_id").forGetter(SignedMessageLink::sessionId)
         )
         .apply(arg0_mf9b57c27481f2114, SignedMessageLink::new)
   );

   public boolean isDescendantOf(SignedMessageLink arg0_m05bb0cc7add750b4) {
      return this.index > arg0_m05bb0cc7add750b4.index()
         && this.sender.equals(arg0_m05bb0cc7add750b4.sender())
         && this.sessionId.equals(arg0_m05bb0cc7add750b4.sessionId());
   }

   public static SignedMessageLink unsigned(UUID arg0_mb0d2f7928647a926) {
      return root(arg0_mb0d2f7928647a926, Util.NIL_UUID);
   }

   public static SignedMessageLink root(UUID arg0_m4cfa5a87324de5c7, UUID arg1_m4cfa5a87324de5c7) {
      return new SignedMessageLink(0, arg0_m4cfa5a87324de5c7, arg1_m4cfa5a87324de5c7);
   }

   @Nullable
   public SignedMessageLink advance() {
      return this.index == Integer.MAX_VALUE ? null : new SignedMessageLink(this.index + 1, this.sender, this.sessionId);
   }

   public void updateSignature(SignatureUpdater.Output arg0_me06f78e18ea3d87b) throws SignatureException {
      arg0_me06f78e18ea3d87b.update(UUIDUtil.uuidToByteArray(this.sender));
      arg0_me06f78e18ea3d87b.update(UUIDUtil.uuidToByteArray(this.sessionId));
      arg0_me06f78e18ea3d87b.update(Ints.toByteArray(this.index));
   }
}
