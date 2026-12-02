package net.minecraft.network;

import io.netty.buffer.ByteBuf;

public class VarInt {
   private static final int MAX_VARINT_SIZE = 5;
   private static final int DATA_BITS_MASK = 127;
   private static final int CONTINUATION_BIT_MASK = 128;
   private static final int DATA_BITS_PER_BYTE = 7;

   public static int getByteSize(int arg0_mdea67750f6e6bb0f) {
      for (int local1_1_mdea67750f6e6bb0f = 1; local1_1_mdea67750f6e6bb0f < 5; local1_1_mdea67750f6e6bb0f++) {
         if ((arg0_mdea67750f6e6bb0f & -1 << local1_1_mdea67750f6e6bb0f * 7) == 0) {
            return local1_1_mdea67750f6e6bb0f;
         }
      }

      return 5;
   }

   public static ByteBuf write(ByteBuf arg0_m90e9c45f7e4c7b84, int arg1_m90e9c45f7e4c7b84) {
      while ((arg1_m90e9c45f7e4c7b84 & -128) != 0) {
         arg0_m90e9c45f7e4c7b84.writeByte(arg1_m90e9c45f7e4c7b84 & 127 | 128);
         arg1_m90e9c45f7e4c7b84 >>>= 7;
      }

      arg0_m90e9c45f7e4c7b84.writeByte(arg1_m90e9c45f7e4c7b84);
      return arg0_m90e9c45f7e4c7b84;
   }

   public static int read(ByteBuf arg0_med50e6d0ff2707a1) {
      int local1_1_med50e6d0ff2707a1 = 0;
      int local2_2_med50e6d0ff2707a1 = 0;

      byte local3_3_med50e6d0ff2707a1;
      do {
         local3_3_med50e6d0ff2707a1 = arg0_med50e6d0ff2707a1.readByte();
         local1_1_med50e6d0ff2707a1 |= (local3_3_med50e6d0ff2707a1 & 127) << local2_2_med50e6d0ff2707a1++ * 7;
         if (local2_2_med50e6d0ff2707a1 > 5) {
            throw new RuntimeException("VarInt too big");
         }
      } while (hasContinuationBit(local3_3_med50e6d0ff2707a1));

      return local1_1_med50e6d0ff2707a1;
   }

   public static boolean hasContinuationBit(byte arg0_m0e1c4012b084dc6d) {
      return (arg0_m0e1c4012b084dc6d & 128) == 128;
   }
}
