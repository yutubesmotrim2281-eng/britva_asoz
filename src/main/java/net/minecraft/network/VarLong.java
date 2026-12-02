package net.minecraft.network;

import io.netty.buffer.ByteBuf;

public class VarLong {
   private static final int MAX_VARLONG_SIZE = 10;
   private static final int DATA_BITS_MASK = 127;
   private static final int CONTINUATION_BIT_MASK = 128;
   private static final int DATA_BITS_PER_BYTE = 7;

   public static ByteBuf write(ByteBuf arg0_m75ff123bf10b7511, long arg1_m75ff123bf10b7511) {
      while ((arg1_m75ff123bf10b7511 & -128L) != 0L) {
         arg0_m75ff123bf10b7511.writeByte((int)(arg1_m75ff123bf10b7511 & 127L) | 128);
         arg1_m75ff123bf10b7511 >>>= 7;
      }

      arg0_m75ff123bf10b7511.writeByte((int)arg1_m75ff123bf10b7511);
      return arg0_m75ff123bf10b7511;
   }

   public static boolean hasContinuationBit(byte arg0_m54ad1579656fce2d) {
      return (arg0_m54ad1579656fce2d & 128) == 128;
   }

   public static long read(ByteBuf arg0_m4941c1ffb3776c02) {
      long local1_1_m4941c1ffb3776c02 = 0L;
      int local3_2_m4941c1ffb3776c02 = 0;

      byte local4_3_m4941c1ffb3776c02;
      do {
         local4_3_m4941c1ffb3776c02 = arg0_m4941c1ffb3776c02.readByte();
         local1_1_m4941c1ffb3776c02 |= (long)(local4_3_m4941c1ffb3776c02 & 127) << local3_2_m4941c1ffb3776c02++ * 7;
         if (local3_2_m4941c1ffb3776c02 > 10) {
            throw new RuntimeException("VarLong too big");
         }
      } while (hasContinuationBit(local4_3_m4941c1ffb3776c02));

      return local1_1_m4941c1ffb3776c02;
   }

   public static int getByteSize(long arg0_mb9119b5d9c527216) {
      for (int local2_1_mb9119b5d9c527216 = 1; local2_1_mb9119b5d9c527216 < 10; local2_1_mb9119b5d9c527216++) {
         if ((arg0_mb9119b5d9c527216 & -1L << local2_1_mb9119b5d9c527216 * 7) == 0L) {
            return local2_1_mb9119b5d9c527216;
         }
      }

      return 10;
   }
}
