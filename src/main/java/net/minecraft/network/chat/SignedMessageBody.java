package net.minecraft.network.chat;

import com.google.common.primitives.Ints;
import com.google.common.primitives.Longs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.SignatureUpdater;

public record SignedMessageBody(String content, Instant timeStamp, long salt, LastSeenMessages lastSeen) {
   public static final MapCodec<SignedMessageBody> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4f55fc4bba95a54c -> arg0_m4f55fc4bba95a54c.group(
            Codec.STRING.fieldOf("content").forGetter(SignedMessageBody::content),
            ExtraCodecs.INSTANT_ISO8601.fieldOf("time_stamp").forGetter(SignedMessageBody::timeStamp),
            Codec.LONG.fieldOf("salt").forGetter(SignedMessageBody::salt),
            LastSeenMessages.CODEC.optionalFieldOf("last_seen", LastSeenMessages.EMPTY).forGetter(SignedMessageBody::lastSeen)
         )
         .apply(arg0_m4f55fc4bba95a54c, SignedMessageBody::new)
   );

   public static SignedMessageBody unsigned(String arg0_m5e3ad8a2bbd70f15) {
      return new SignedMessageBody(arg0_m5e3ad8a2bbd70f15, Instant.now(), 0L, LastSeenMessages.EMPTY);
   }

   public SignedMessageBody.Packed pack(MessageSignatureCache arg0_m0a559d81b52d15ec) {
      return new SignedMessageBody.Packed(this.content, this.timeStamp, this.salt, this.lastSeen.pack(arg0_m0a559d81b52d15ec));
   }

   public void updateSignature(SignatureUpdater.Output arg0_md2f2932aee332feb) throws SignatureException {
      arg0_md2f2932aee332feb.update(Longs.toByteArray(this.salt));
      arg0_md2f2932aee332feb.update(Longs.toByteArray(this.timeStamp.getEpochSecond()));
      byte[] local2_1_md2f2932aee332feb = this.content.getBytes(StandardCharsets.UTF_8);
      arg0_md2f2932aee332feb.update(Ints.toByteArray(local2_1_md2f2932aee332feb.length));
      arg0_md2f2932aee332feb.update(local2_1_md2f2932aee332feb);
      this.lastSeen.updateSignature(arg0_md2f2932aee332feb);
   }

   public record Packed(String content, Instant timeStamp, long salt, LastSeenMessages.Packed lastSeen) {
      public Optional<SignedMessageBody> unpack(MessageSignatureCache arg0_mdf508101b2a9a3d7) {
         return this.lastSeen
            .unpack(arg0_mdf508101b2a9a3d7)
            .map(arg0_m3b56e16661b9af22 -> new SignedMessageBody(this.content, this.timeStamp, this.salt, arg0_m3b56e16661b9af22));
      }

      public void write(FriendlyByteBuf arg0_mc873f038bd066030) {
         arg0_mc873f038bd066030.writeUtf(this.content, 256);
         arg0_mc873f038bd066030.writeInstant(this.timeStamp);
         arg0_mc873f038bd066030.writeLong(this.salt);
         this.lastSeen.write(arg0_mc873f038bd066030);
      }

      public Packed(FriendlyByteBuf arg0_m8534c219f9b0ee13) {
         this(
            arg0_m8534c219f9b0ee13.readUtf(256),
            arg0_m8534c219f9b0ee13.readInstant(),
            arg0_m8534c219f9b0ee13.readLong(),
            new LastSeenMessages.Packed(arg0_m8534c219f9b0ee13)
         );
      }
   }
}
