package net.minecraft.util;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;

public record PngInfo(int width, int height) {
   private static final HexFormat FORMAT = HexFormat.of().withUpperCase().withPrefix("0x");
   private static final long PNG_HEADER = -8552249625308161526L;
   private static final int IHDR_TYPE = 1229472850;
   private static final int IHDR_SIZE = 13;

   public static PngInfo fromBytes(byte[] arg0_m5a435036c50ef1ad) throws IOException {
      return fromStream(new ByteArrayInputStream(arg0_m5a435036c50ef1ad));
   }

   public static void validateHeader(ByteBuffer arg0_mcba84877df9abc90) throws IOException {
      ByteOrder local1_1_mcba84877df9abc90 = arg0_mcba84877df9abc90.order();
      arg0_mcba84877df9abc90.order(ByteOrder.BIG_ENDIAN);
      if (arg0_mcba84877df9abc90.getLong(0) != -8552249625308161526L) {
         throw new IOException("Bad PNG Signature");
      }

      if (arg0_mcba84877df9abc90.getInt(8) != 13) {
         throw new IOException("Bad length for IHDR chunk!");
      }

      if (arg0_mcba84877df9abc90.getInt(12) != 1229472850) {
         throw new IOException("Bad type for IHDR chunk!");
      }

      arg0_mcba84877df9abc90.order(local1_1_mcba84877df9abc90);
   }

   public static PngInfo fromStream(InputStream arg0_m59f2119a6fefb1a0) throws IOException {
      DataInputStream local1_1_m59f2119a6fefb1a0 = new DataInputStream(arg0_m59f2119a6fefb1a0);
      long local2_2_m59f2119a6fefb1a0 = local1_1_m59f2119a6fefb1a0.readLong();
      if (local2_2_m59f2119a6fefb1a0 != -8552249625308161526L) {
         throw new IOException("Bad PNG Signature: " + FORMAT.toHexDigits(local2_2_m59f2119a6fefb1a0));
      }

      int local4_4_m59f2119a6fefb1a0 = local1_1_m59f2119a6fefb1a0.readInt();
      if (local4_4_m59f2119a6fefb1a0 != 13) {
         throw new IOException("Bad length for IHDR chunk: " + local4_4_m59f2119a6fefb1a0);
      }

      int local5_6_m59f2119a6fefb1a0 = local1_1_m59f2119a6fefb1a0.readInt();
      if (local5_6_m59f2119a6fefb1a0 != 1229472850) {
         throw new IOException("Bad type for IHDR chunk: " + FORMAT.toHexDigits(local5_6_m59f2119a6fefb1a0));
      }

      int local6_8_m59f2119a6fefb1a0 = local1_1_m59f2119a6fefb1a0.readInt();
      int local7_9_m59f2119a6fefb1a0 = local1_1_m59f2119a6fefb1a0.readInt();
      return new PngInfo(local6_8_m59f2119a6fefb1a0, local7_9_m59f2119a6fefb1a0);
   }
}
