package net.minecraft.network.chat;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.SignatureUpdater;
import net.minecraft.util.SignatureValidator;

public record MessageSignature(byte[] bytes) {
   public static final Codec<MessageSignature> CODEC = ExtraCodecs.BASE64_STRING.xmap(MessageSignature::new, MessageSignature::bytes);
   public static final int BYTES = 256;

   public static MessageSignature read(FriendlyByteBuf arg0_m1e3d38c63df324ef) {
      byte[] local1_1_m1e3d38c63df324ef = new byte[256];
      arg0_m1e3d38c63df324ef.readBytes(local1_1_m1e3d38c63df324ef);
      return new MessageSignature(local1_1_m1e3d38c63df324ef);
   }

   @Override
   public boolean equals(Object arg0_mbe740ebc554251eb) {
      return this == arg0_mbe740ebc554251eb
         ? true
         : arg0_mbe740ebc554251eb instanceof MessageSignature local2_2_mbe740ebc554251eb && Arrays.equals(this.bytes, local2_2_mbe740ebc554251eb.bytes);
   }

   public MessageSignature.Packed pack(MessageSignatureCache arg0_mb8e6310a866a2c56) {
      int local2_1_mb8e6310a866a2c56 = arg0_mb8e6310a866a2c56.pack(this);
      return local2_1_mb8e6310a866a2c56 != -1 ? new MessageSignature.Packed(local2_1_mb8e6310a866a2c56) : new MessageSignature.Packed(this);
   }

   public ByteBuffer asByteBuffer() {
      return ByteBuffer.wrap(this.bytes);
   }

   public static void write(FriendlyByteBuf arg0_md51a58fa3d1a31cd, MessageSignature arg1_md51a58fa3d1a31cd) {
      arg0_md51a58fa3d1a31cd.writeBytes(arg1_md51a58fa3d1a31cd.bytes);
   }

   @Override
   public int hashCode() {
      return Arrays.hashCode(this.bytes);
   }

   public MessageSignature {
      Preconditions.checkState(bytes.length == 256, "Invalid message signature size");
   }

   public boolean verify(SignatureValidator arg0_m63428e8ef7a6ba29, SignatureUpdater arg1_m63428e8ef7a6ba29) {
      return arg0_m63428e8ef7a6ba29.validate(arg1_m63428e8ef7a6ba29, this.bytes);
   }

   @Override
   public String toString() {
      return Base64.getEncoder().encodeToString(this.bytes);
   }

   public record Packed(int id, @Nullable MessageSignature fullSignature) {
      public static final int FULL_SIGNATURE = -1;

      public static void write(FriendlyByteBuf arg0_m159d5a3c380bb87e, MessageSignature.Packed arg1_m159d5a3c380bb87e) {
         arg0_m159d5a3c380bb87e.writeVarInt(arg1_m159d5a3c380bb87e.id() + 1);
         if (arg1_m159d5a3c380bb87e.fullSignature() != null) {
            MessageSignature.write(arg0_m159d5a3c380bb87e, arg1_m159d5a3c380bb87e.fullSignature());
         }
      }

      public static MessageSignature.Packed read(FriendlyByteBuf arg0_m04e979cd05978423) {
         int local1_1_m04e979cd05978423 = arg0_m04e979cd05978423.readVarInt() - 1;
         return local1_1_m04e979cd05978423 == -1
            ? new MessageSignature.Packed(MessageSignature.read(arg0_m04e979cd05978423))
            : new MessageSignature.Packed(local1_1_m04e979cd05978423);
      }

      public Optional<MessageSignature> unpack(MessageSignatureCache arg0_m7b9482f0583988f2) {
         return this.fullSignature != null ? Optional.of(this.fullSignature) : Optional.ofNullable(arg0_m7b9482f0583988f2.unpack(this.id));
      }

      public Packed(MessageSignature arg0_m2a9221b7b106ce65) {
         this(-1, arg0_m2a9221b7b106ce65);
      }

      public Packed(int arg0_m570d8fe7527b079c) {
         this(arg0_m570d8fe7527b079c, null);
      }
   }
}
