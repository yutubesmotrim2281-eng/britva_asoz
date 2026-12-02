package net.minecraft.world.entity.player;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record Input(boolean forward, boolean backward, boolean left, boolean right, boolean jump, boolean shift, boolean sprint) {
   private static final byte FLAG_FORWARD = 1;
   private static final byte FLAG_BACKWARD = 2;
   private static final byte FLAG_LEFT = 4;
   private static final byte FLAG_RIGHT = 8;
   private static final byte FLAG_JUMP = 16;
   private static final byte FLAG_SHIFT = 32;
   private static final byte FLAG_SPRINT = 64;
   public static final StreamCodec<FriendlyByteBuf, Input> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, Input>() {
      public void encode(FriendlyByteBuf arg0_me174aafcbeb5d601, Input arg1_me174aafcbeb5d601) {
         byte local3_1_me174aafcbeb5d601 = 0;
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.forward() ? 1 : 0));
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.backward() ? 2 : 0));
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.left() ? 4 : 0));
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.right() ? 8 : 0));
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.jump() ? 16 : 0));
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.shift() ? 32 : 0));
         local3_1_me174aafcbeb5d601 = (byte)(local3_1_me174aafcbeb5d601 | (arg1_me174aafcbeb5d601.sprint() ? 64 : 0));
         arg0_me174aafcbeb5d601.writeByte(local3_1_me174aafcbeb5d601);
      }

      public Input decode(FriendlyByteBuf arg0_m17b55198977d1491) {
         byte local2_1_m17b55198977d1491 = arg0_m17b55198977d1491.readByte();
         boolean local3_4_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 1) != 0;
         boolean local4_7_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 2) != 0;
         boolean local5_10_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 4) != 0;
         boolean local6_13_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 8) != 0;
         boolean local7_16_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 16) != 0;
         boolean local8_19_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 32) != 0;
         boolean local9_22_m17b55198977d1491 = (local2_1_m17b55198977d1491 & 64) != 0;
         return new Input(
            local3_4_m17b55198977d1491,
            local4_7_m17b55198977d1491,
            local5_10_m17b55198977d1491,
            local6_13_m17b55198977d1491,
            local7_16_m17b55198977d1491,
            local8_19_m17b55198977d1491,
            local9_22_m17b55198977d1491
         );
      }
   };
   public static Input EMPTY = new Input(false, false, false, false, false, false, false);
}
