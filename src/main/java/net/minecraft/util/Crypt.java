package net.minecraft.util;

import com.google.common.primitives.Longs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.bytes.ByteArrays;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.EncodedKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Base64.Encoder;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.CryptException;

public class Crypt {
   private static final String SYMMETRIC_ALGORITHM = "AES";
   private static final int SYMMETRIC_BITS = 128;
   private static final String ASYMMETRIC_ALGORITHM = "RSA";
   private static final int ASYMMETRIC_BITS = 1024;
   private static final String BYTE_ENCODING = "ISO_8859_1";
   private static final String HASH_ALGORITHM = "SHA-1";
   public static final String SIGNING_ALGORITHM = "SHA256withRSA";
   public static final int SIGNATURE_BYTES = 256;
   private static final String PEM_RSA_PRIVATE_KEY_HEADER = "-----BEGIN RSA PRIVATE KEY-----";
   private static final String PEM_RSA_PRIVATE_KEY_FOOTER = "-----END RSA PRIVATE KEY-----";
   public static final String RSA_PUBLIC_KEY_HEADER = "-----BEGIN RSA PUBLIC KEY-----";
   private static final String RSA_PUBLIC_KEY_FOOTER = "-----END RSA PUBLIC KEY-----";
   public static final String MIME_LINE_SEPARATOR = "\n";
   public static final Encoder MIME_ENCODER = Base64.getMimeEncoder(76, "\n".getBytes(StandardCharsets.UTF_8));
   public static final Codec<PublicKey> PUBLIC_KEY_CODEC = Codec.STRING.comapFlatMap(arg0_ma665d5faa25bf66a -> {
      try {
         return DataResult.success(stringToRsaPublicKey(arg0_ma665d5faa25bf66a));
      } catch (net.minecraft.util.CryptException local1_3_ma665d5faa25bf66a) {
         return DataResult.error(local1_3_ma665d5faa25bf66a::getMessage);
      }
   }, Crypt::rsaPublicKeyToString);
   public static final Codec<PrivateKey> PRIVATE_KEY_CODEC = Codec.STRING.comapFlatMap(arg0_ma8079698580886cd -> {
      try {
         return DataResult.success(stringToPemRsaPrivateKey(arg0_ma8079698580886cd));
      } catch (net.minecraft.util.CryptException local1_3_ma8079698580886cd) {
         return DataResult.error(local1_3_ma8079698580886cd::getMessage);
      }
   }, Crypt::pemRsaPrivateKeyToString);

   public static String rsaPublicKeyToString(PublicKey arg0_m6cc3ea0b0321c60f) {
      if (!"RSA".equals(arg0_m6cc3ea0b0321c60f.getAlgorithm())) {
         throw new IllegalArgumentException("Public key must be RSA");
      } else {
         return "-----BEGIN RSA PUBLIC KEY-----\n" + MIME_ENCODER.encodeToString(arg0_m6cc3ea0b0321c60f.getEncoded()) + "\n-----END RSA PUBLIC KEY-----\n";
      }
   }

   public static byte[] encryptUsingKey(Key arg0_mcd3df0dea24c658c, byte[] arg1_mcd3df0dea24c658c) throws net.minecraft.util.CryptException {
      return cipherData(1, arg0_mcd3df0dea24c658c, arg1_mcd3df0dea24c658c);
   }

   public static PublicKey byteToPublicKey(byte[] arg0_mb12af1e5d27b6184) throws net.minecraft.util.CryptException {
      try {
         EncodedKeySpec local1_1_mb12af1e5d27b6184 = new X509EncodedKeySpec(arg0_mb12af1e5d27b6184);
         KeyFactory local2_2_mb12af1e5d27b6184 = KeyFactory.getInstance("RSA");
         return local2_2_mb12af1e5d27b6184.generatePublic(local1_1_mb12af1e5d27b6184);
      } catch (Exception local1_5_mb12af1e5d27b6184) {
         throw new net.minecraft.util.CryptException(local1_5_mb12af1e5d27b6184);
      }
   }

   public static PublicKey stringToRsaPublicKey(String arg0_ma2e74249218e69fa) throws net.minecraft.util.CryptException {
      return rsaStringToKey(arg0_ma2e74249218e69fa, "-----BEGIN RSA PUBLIC KEY-----", "-----END RSA PUBLIC KEY-----", Crypt::byteToPublicKey);
   }

   private static <T extends Key> T rsaStringToKey(
      String arg0_mdf556d3ef954ef4f, String arg1_mdf556d3ef954ef4f, String arg2_mdf556d3ef954ef4f, Crypt.ByteArrayToKeyFunction<T> arg3_mdf556d3ef954ef4f
   ) throws net.minecraft.util.CryptException {
      int local4_1_mdf556d3ef954ef4f = arg0_mdf556d3ef954ef4f.indexOf(arg1_mdf556d3ef954ef4f);
      if (local4_1_mdf556d3ef954ef4f != -1) {
         local4_1_mdf556d3ef954ef4f += arg1_mdf556d3ef954ef4f.length();
         int local5_2_mdf556d3ef954ef4f = arg0_mdf556d3ef954ef4f.indexOf(arg2_mdf556d3ef954ef4f, local4_1_mdf556d3ef954ef4f);
         arg0_mdf556d3ef954ef4f = arg0_mdf556d3ef954ef4f.substring(local4_1_mdf556d3ef954ef4f, local5_2_mdf556d3ef954ef4f + 1);
      }

      try {
         return arg3_mdf556d3ef954ef4f.apply(Base64.getMimeDecoder().decode(arg0_mdf556d3ef954ef4f));
      } catch (IllegalArgumentException local5_6_mdf556d3ef954ef4f) {
         throw new net.minecraft.util.CryptException(local5_6_mdf556d3ef954ef4f);
      }
   }

   public static SecretKey decryptByteToSecretKey(PrivateKey arg0_m3dd138464b01169d, byte[] arg1_m3dd138464b01169d) throws net.minecraft.util.CryptException {
      byte[] local2_1_m3dd138464b01169d = decryptUsingKey(arg0_m3dd138464b01169d, arg1_m3dd138464b01169d);

      try {
         return new SecretKeySpec(local2_1_m3dd138464b01169d, "AES");
      } catch (Exception local3_4_m3dd138464b01169d) {
         throw new net.minecraft.util.CryptException(local3_4_m3dd138464b01169d);
      }
   }

   private static byte[] cipherData(int arg0_m471f80fec27cbe5b, Key arg1_m471f80fec27cbe5b, byte[] arg2_m471f80fec27cbe5b) throws net.minecraft.util.CryptException {
      try {
         return setupCipher(arg0_m471f80fec27cbe5b, arg1_m471f80fec27cbe5b.getAlgorithm(), arg1_m471f80fec27cbe5b).doFinal(arg2_m471f80fec27cbe5b);
      } catch (Exception local3_3_m471f80fec27cbe5b) {
         throw new net.minecraft.util.CryptException(local3_3_m471f80fec27cbe5b);
      }
   }

   public static KeyPair generateKeyPair() throws net.minecraft.util.CryptException {
      try {
         KeyPairGenerator local0_1_m25748059ae98324f = KeyPairGenerator.getInstance("RSA");
         local0_1_m25748059ae98324f.initialize(1024);
         return local0_1_m25748059ae98324f.generateKeyPair();
      } catch (Exception local0_4_m25748059ae98324f) {
         throw new net.minecraft.util.CryptException(local0_4_m25748059ae98324f);
      }
   }

   private static Cipher setupCipher(int arg0_m3e1d5dec5075a806, String arg1_m3e1d5dec5075a806, Key arg2_m3e1d5dec5075a806) throws Exception {
      Cipher local3_1_m3e1d5dec5075a806 = Cipher.getInstance(arg1_m3e1d5dec5075a806);
      local3_1_m3e1d5dec5075a806.init(arg0_m3e1d5dec5075a806, arg2_m3e1d5dec5075a806);
      return local3_1_m3e1d5dec5075a806;
   }

   public static PrivateKey stringToPemRsaPrivateKey(String arg0_me11c0ae0d68e4905) throws net.minecraft.util.CryptException {
      return rsaStringToKey(arg0_me11c0ae0d68e4905, "-----BEGIN RSA PRIVATE KEY-----", "-----END RSA PRIVATE KEY-----", Crypt::byteToPrivateKey);
   }

   public static SecretKey generateSecretKey() throws net.minecraft.util.CryptException {
      try {
         KeyGenerator local0_1_m5b17ba736cf9698c = KeyGenerator.getInstance("AES");
         local0_1_m5b17ba736cf9698c.init(128);
         return local0_1_m5b17ba736cf9698c.generateKey();
      } catch (Exception local0_4_m5b17ba736cf9698c) {
         throw new net.minecraft.util.CryptException(local0_4_m5b17ba736cf9698c);
      }
   }

   private static PrivateKey byteToPrivateKey(byte[] arg0_m0b1b71d02b5ecda3) throws net.minecraft.util.CryptException {
      try {
         EncodedKeySpec local1_1_m0b1b71d02b5ecda3 = new PKCS8EncodedKeySpec(arg0_m0b1b71d02b5ecda3);
         KeyFactory local2_2_m0b1b71d02b5ecda3 = KeyFactory.getInstance("RSA");
         return local2_2_m0b1b71d02b5ecda3.generatePrivate(local1_1_m0b1b71d02b5ecda3);
      } catch (Exception local1_5_m0b1b71d02b5ecda3) {
         throw new net.minecraft.util.CryptException(local1_5_m0b1b71d02b5ecda3);
      }
   }

   private static byte[] digestData(byte[]... arg0_m2b7367a0f1f004c5) throws Exception {
      MessageDigest local1_1_m2b7367a0f1f004c5 = MessageDigest.getInstance("SHA-1");

      for (byte[] local5_3_m2b7367a0f1f004c5 : arg0_m2b7367a0f1f004c5) {
         local1_1_m2b7367a0f1f004c5.update(local5_3_m2b7367a0f1f004c5);
      }

      return local1_1_m2b7367a0f1f004c5.digest();
   }

   public static byte[] digestData(String arg0_m9722a9da6fdd0c9f, PublicKey arg1_m9722a9da6fdd0c9f, SecretKey arg2_m9722a9da6fdd0c9f) throws net.minecraft.util.CryptException {
      try {
         return digestData(arg0_m9722a9da6fdd0c9f.getBytes("ISO_8859_1"), arg2_m9722a9da6fdd0c9f.getEncoded(), arg1_m9722a9da6fdd0c9f.getEncoded());
      } catch (Exception local3_3_m9722a9da6fdd0c9f) {
         throw new net.minecraft.util.CryptException(local3_3_m9722a9da6fdd0c9f);
      }
   }

   public static Cipher getCipher(int arg0_mf82355854c4d5772, Key arg1_mf82355854c4d5772) throws net.minecraft.util.CryptException {
      try {
         Cipher local2_1_mf82355854c4d5772 = Cipher.getInstance("AES/CFB8/NoPadding");
         local2_1_mf82355854c4d5772.init(arg0_mf82355854c4d5772, arg1_mf82355854c4d5772, new IvParameterSpec(arg1_mf82355854c4d5772.getEncoded()));
         return local2_1_mf82355854c4d5772;
      } catch (Exception local2_4_mf82355854c4d5772) {
         throw new net.minecraft.util.CryptException(local2_4_mf82355854c4d5772);
      }
   }

   public static String pemRsaPrivateKeyToString(PrivateKey arg0_m4abbcc9ff9a107fe) {
      if (!"RSA".equals(arg0_m4abbcc9ff9a107fe.getAlgorithm())) {
         throw new IllegalArgumentException("Private key must be RSA");
      } else {
         return "-----BEGIN RSA PRIVATE KEY-----\n" + MIME_ENCODER.encodeToString(arg0_m4abbcc9ff9a107fe.getEncoded()) + "\n-----END RSA PRIVATE KEY-----\n";
      }
   }

   public static byte[] decryptUsingKey(Key arg0_m71bdb0d28050ce33, byte[] arg1_m71bdb0d28050ce33) throws net.minecraft.util.CryptException {
      return cipherData(2, arg0_m71bdb0d28050ce33, arg1_m71bdb0d28050ce33);
   }

   interface ByteArrayToKeyFunction<T extends Key> {
      T apply(byte[] var1) throws net.minecraft.util.CryptException;
   }

   public record SaltSignaturePair(long salt, byte[] signature) {
      public static final Crypt.SaltSignaturePair EMPTY = new Crypt.SaltSignaturePair(0L, ByteArrays.EMPTY_ARRAY);

      public boolean isValid() {
         return this.signature.length > 0;
      }

      public static void write(FriendlyByteBuf arg0_m4e7b79017e7ee9de, Crypt.SaltSignaturePair arg1_m4e7b79017e7ee9de) {
         arg0_m4e7b79017e7ee9de.writeLong(arg1_m4e7b79017e7ee9de.salt);
         arg0_m4e7b79017e7ee9de.writeByteArray(arg1_m4e7b79017e7ee9de.signature);
      }

      public SaltSignaturePair(FriendlyByteBuf arg0_m17f97532e1247154) {
         this(arg0_m17f97532e1247154.readLong(), arg0_m17f97532e1247154.readByteArray());
      }

      public byte[] saltAsBytes() {
         return Longs.toByteArray(this.salt);
      }
   }

   public static class SaltSupplier {
      private static final SecureRandom secureRandom = new SecureRandom();

      public static long getLong() {
         return secureRandom.nextLong();
      }
   }
}
