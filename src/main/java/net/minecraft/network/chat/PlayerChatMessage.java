package net.minecraft.network.chat;

import com.google.common.primitives.Ints;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.SignatureException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.SignatureUpdater;
import net.minecraft.util.SignatureValidator;

public record PlayerChatMessage(
   SignedMessageLink link, @Nullable MessageSignature signature, SignedMessageBody signedBody, @Nullable Component unsignedContent, FilterMask filterMask
) {
   public static final MapCodec<PlayerChatMessage> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mbd14a4bf38ad0175 -> arg0_mbd14a4bf38ad0175.group(
            SignedMessageLink.CODEC.fieldOf("link").forGetter(PlayerChatMessage::link),
            MessageSignature.CODEC.optionalFieldOf("signature").forGetter(arg0_m8018a04128733304 -> Optional.ofNullable(arg0_m8018a04128733304.signature)),
            SignedMessageBody.MAP_CODEC.forGetter(PlayerChatMessage::signedBody),
            ComponentSerialization.CODEC
               .optionalFieldOf("unsigned_content")
               .forGetter(arg0_m57e30795f6a74811 -> Optional.ofNullable(arg0_m57e30795f6a74811.unsignedContent)),
            FilterMask.CODEC.optionalFieldOf("filter_mask", FilterMask.PASS_THROUGH).forGetter(PlayerChatMessage::filterMask)
         )
         .apply(
            arg0_mbd14a4bf38ad0175,
            (arg0_mc70b12e84cdd3c17, arg1_mc70b12e84cdd3c17, arg2_mc70b12e84cdd3c17, arg3_mc70b12e84cdd3c17, arg4_mc70b12e84cdd3c17) -> new PlayerChatMessage(
               arg0_mc70b12e84cdd3c17, arg1_mc70b12e84cdd3c17.orElse(null), arg2_mc70b12e84cdd3c17, arg3_mc70b12e84cdd3c17.orElse(null), arg4_mc70b12e84cdd3c17
            )
         )
   );
   private static final UUID SYSTEM_SENDER = Util.NIL_UUID;
   public static final Duration MESSAGE_EXPIRES_AFTER_SERVER = Duration.ofMinutes(5L);
   public static final Duration MESSAGE_EXPIRES_AFTER_CLIENT = MESSAGE_EXPIRES_AFTER_SERVER.plus(Duration.ofMinutes(2L));

   public boolean hasSignatureFrom(UUID arg0_m6c1279179c6d82b1) {
      return this.hasSignature() && this.link.sender().equals(arg0_m6c1279179c6d82b1);
   }

   public Component decoratedContent() {
      return Objects.requireNonNullElseGet(this.unsignedContent, () -> Component.literal(this.signedContent()));
   }

   public PlayerChatMessage withUnsignedContent(Component arg0_mf21c9a1887f5f6b0) {
      Component local2_3_mf21c9a1887f5f6b0 = !arg0_mf21c9a1887f5f6b0.equals(Component.literal(this.signedContent())) ? arg0_mf21c9a1887f5f6b0 : null;
      return new PlayerChatMessage(this.link, this.signature, this.signedBody, local2_3_mf21c9a1887f5f6b0, this.filterMask);
   }

   public static PlayerChatMessage unsigned(UUID arg0_m8712e99771cefed6, String arg1_m8712e99771cefed6) {
      SignedMessageBody local2_1_m8712e99771cefed6 = SignedMessageBody.unsigned(arg1_m8712e99771cefed6);
      SignedMessageLink local3_2_m8712e99771cefed6 = SignedMessageLink.unsigned(arg0_m8712e99771cefed6);
      return new PlayerChatMessage(local3_2_m8712e99771cefed6, null, local2_1_m8712e99771cefed6, null, FilterMask.PASS_THROUGH);
   }

   public boolean isSystem() {
      return this.sender().equals(SYSTEM_SENDER);
   }

   public Instant timeStamp() {
      return this.signedBody.timeStamp();
   }

   public boolean verify(SignatureValidator arg0_m1c53d89e65ba9a80) {
      return this.signature != null
         && this.signature.verify(arg0_m1c53d89e65ba9a80, arg0_mc390719796161fec -> updateSignature(arg0_mc390719796161fec, this.link, this.signedBody));
   }

   public UUID sender() {
      return this.link.sender();
   }

   public PlayerChatMessage filter(boolean arg0_m83362f4a5bf7ba1c) {
      return this.filter(arg0_m83362f4a5bf7ba1c ? this.filterMask : FilterMask.PASS_THROUGH);
   }

   public boolean hasSignature() {
      return this.signature != null;
   }

   public PlayerChatMessage removeSignature() {
      SignedMessageBody local1_1_m4f477ccb87228594 = SignedMessageBody.unsigned(this.signedContent());
      SignedMessageLink local2_2_m4f477ccb87228594 = SignedMessageLink.unsigned(this.sender());
      return new PlayerChatMessage(local2_2_m4f477ccb87228594, null, local1_1_m4f477ccb87228594, this.unsignedContent, this.filterMask);
   }

   public static PlayerChatMessage system(String arg0_m5d1a3d7a3c6f31ca) {
      return unsigned(SYSTEM_SENDER, arg0_m5d1a3d7a3c6f31ca);
   }

   public static void updateSignature(
      SignatureUpdater.Output arg0_m8059d0b3ef6788ca, SignedMessageLink arg1_m8059d0b3ef6788ca, SignedMessageBody arg2_m8059d0b3ef6788ca
   ) throws SignatureException {
      arg0_m8059d0b3ef6788ca.update(Ints.toByteArray(1));
      arg1_m8059d0b3ef6788ca.updateSignature(arg0_m8059d0b3ef6788ca);
      arg2_m8059d0b3ef6788ca.updateSignature(arg0_m8059d0b3ef6788ca);
   }

   public boolean isFullyFiltered() {
      return this.filterMask.isFullyFiltered();
   }

   public long salt() {
      return this.signedBody.salt();
   }

   public PlayerChatMessage removeUnsignedContent() {
      return this.unsignedContent != null ? new PlayerChatMessage(this.link, this.signature, this.signedBody, null, this.filterMask) : this;
   }

   public String signedContent() {
      return this.signedBody.content();
   }

   public PlayerChatMessage filter(FilterMask arg0_m5982b8527ae4824f) {
      return this.filterMask.equals(arg0_m5982b8527ae4824f)
         ? this
         : new PlayerChatMessage(this.link, this.signature, this.signedBody, this.unsignedContent, arg0_m5982b8527ae4824f);
   }

   public boolean hasExpiredServer(Instant arg0_m5669c583f0b66de5) {
      return arg0_m5669c583f0b66de5.isAfter(this.timeStamp().plus(MESSAGE_EXPIRES_AFTER_SERVER));
   }

   public boolean hasExpiredClient(Instant arg0_mebae73223ce19cc7) {
      return arg0_mebae73223ce19cc7.isAfter(this.timeStamp().plus(MESSAGE_EXPIRES_AFTER_CLIENT));
   }
}
