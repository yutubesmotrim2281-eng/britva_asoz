package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.nio.charset.StandardCharsets;

public class Utf8String {
   public static void write(ByteBuf arg0_m049fd58957bf747b, CharSequence arg1_m049fd58957bf747b, int arg2_m049fd58957bf747b) {
      if (arg1_m049fd58957bf747b.length() > arg2_m049fd58957bf747b) {
         throw new EncoderException("String too big (was " + arg1_m049fd58957bf747b.length() + " characters, max " + arg2_m049fd58957bf747b + ")");
      }

      int local3_2_m049fd58957bf747b = ByteBufUtil.utf8MaxBytes(arg1_m049fd58957bf747b);
      ByteBuf local4_3_m049fd58957bf747b = arg0_m049fd58957bf747b.alloc().buffer(local3_2_m049fd58957bf747b);

      try {
         int local5_4_m049fd58957bf747b = ByteBufUtil.writeUtf8(local4_3_m049fd58957bf747b, arg1_m049fd58957bf747b);
         int local6_5_m049fd58957bf747b = ByteBufUtil.utf8MaxBytes(arg2_m049fd58957bf747b);
         if (local5_4_m049fd58957bf747b > local6_5_m049fd58957bf747b) {
            throw new EncoderException("String too big (was " + local5_4_m049fd58957bf747b + " bytes encoded, max " + local6_5_m049fd58957bf747b + ")");
         }

         VarInt.write(arg0_m049fd58957bf747b, local5_4_m049fd58957bf747b);
         arg0_m049fd58957bf747b.writeBytes(local4_3_m049fd58957bf747b);
      } finally {
         local4_3_m049fd58957bf747b.release();
      }
   }

   public static String read(ByteBuf arg0_m1c30f427998dad29, int arg1_m1c30f427998dad29) {
      int local2_1_m1c30f427998dad29 = ByteBufUtil.utf8MaxBytes(arg1_m1c30f427998dad29);
      int local3_2_m1c30f427998dad29 = VarInt.read(arg0_m1c30f427998dad29);
      if (local3_2_m1c30f427998dad29 > local2_1_m1c30f427998dad29) {
         throw new DecoderException(
            "The received encoded string buffer length is longer than maximum allowed ("
               + local3_2_m1c30f427998dad29
               + " > "
               + local2_1_m1c30f427998dad29
               + ")"
         );
      } else if (local3_2_m1c30f427998dad29 < 0) {
         throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
      } else {
         int local4_5_m1c30f427998dad29 = arg0_m1c30f427998dad29.readableBytes();
         if (local3_2_m1c30f427998dad29 > local4_5_m1c30f427998dad29) {
            throw new DecoderException("Not enough bytes in buffer, expected " + local3_2_m1c30f427998dad29 + ", but got " + local4_5_m1c30f427998dad29);
         } else {
            String local5_7_m1c30f427998dad29 = arg0_m1c30f427998dad29.toString(
               arg0_m1c30f427998dad29.readerIndex(), local3_2_m1c30f427998dad29, StandardCharsets.UTF_8
            );
            arg0_m1c30f427998dad29.readerIndex(arg0_m1c30f427998dad29.readerIndex() + local3_2_m1c30f427998dad29);
            if (local5_7_m1c30f427998dad29.length() > arg1_m1c30f427998dad29) {
               throw new DecoderException(
                  "The received string length is longer than maximum allowed (" + local5_7_m1c30f427998dad29.length() + " > " + arg1_m1c30f427998dad29 + ")"
               );
            } else {
               return local5_7_m1c30f427998dad29;
            }
         }
      }
   }
}
