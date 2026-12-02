package net.minecraft.server.rcon;

import java.nio.charset.StandardCharsets;

public class PktUtils {
   public static final int MAX_PACKET_SIZE = 1460;
   public static final char[] HEX_CHAR = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

   public static int intFromNetworkByteArray(byte[] arg0_m1e4d103f22c1cd1c, int arg1_m1e4d103f22c1cd1c, int arg2_m1e4d103f22c1cd1c) {
      return 0 > arg2_m1e4d103f22c1cd1c - arg1_m1e4d103f22c1cd1c - 4
         ? 0
         : arg0_m1e4d103f22c1cd1c[arg1_m1e4d103f22c1cd1c] << 24
            | (arg0_m1e4d103f22c1cd1c[arg1_m1e4d103f22c1cd1c + 1] & 0xFF) << 16
            | (arg0_m1e4d103f22c1cd1c[arg1_m1e4d103f22c1cd1c + 2] & 0xFF) << 8
            | arg0_m1e4d103f22c1cd1c[arg1_m1e4d103f22c1cd1c + 3] & 0xFF;
   }

   public static String toHexString(byte arg0_m42603ac5100d19c3) {
      return "" + HEX_CHAR[(arg0_m42603ac5100d19c3 & 240) >>> 4] + HEX_CHAR[arg0_m42603ac5100d19c3 & 15];
   }

   public static String stringFromByteArray(byte[] arg0_m3204ee139c9ddfc1, int arg1_m3204ee139c9ddfc1, int arg2_m3204ee139c9ddfc1) {
      int local3_1_m3204ee139c9ddfc1 = arg2_m3204ee139c9ddfc1 - 1;
      int local4_4_m3204ee139c9ddfc1 = arg1_m3204ee139c9ddfc1 > local3_1_m3204ee139c9ddfc1 ? local3_1_m3204ee139c9ddfc1 : arg1_m3204ee139c9ddfc1;

      while (0 != arg0_m3204ee139c9ddfc1[local4_4_m3204ee139c9ddfc1] && local4_4_m3204ee139c9ddfc1 < local3_1_m3204ee139c9ddfc1) {
         local4_4_m3204ee139c9ddfc1++;
      }

      return new String(arg0_m3204ee139c9ddfc1, arg1_m3204ee139c9ddfc1, local4_4_m3204ee139c9ddfc1 - arg1_m3204ee139c9ddfc1, StandardCharsets.UTF_8);
   }

   public static int intFromByteArray(byte[] arg0_mfefa85c688317318, int arg1_mfefa85c688317318) {
      return intFromByteArray(arg0_mfefa85c688317318, arg1_mfefa85c688317318, arg0_mfefa85c688317318.length);
   }

   public static int intFromByteArray(byte[] arg0_m6edad56e4869f065, int arg1_m6edad56e4869f065, int arg2_m6edad56e4869f065) {
      return 0 > arg2_m6edad56e4869f065 - arg1_m6edad56e4869f065 - 4
         ? 0
         : arg0_m6edad56e4869f065[arg1_m6edad56e4869f065 + 3] << 24
            | (arg0_m6edad56e4869f065[arg1_m6edad56e4869f065 + 2] & 0xFF) << 16
            | (arg0_m6edad56e4869f065[arg1_m6edad56e4869f065 + 1] & 0xFF) << 8
            | arg0_m6edad56e4869f065[arg1_m6edad56e4869f065] & 0xFF;
   }
}
