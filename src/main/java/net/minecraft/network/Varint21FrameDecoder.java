package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.CorruptedFrameException;
import java.util.List;
import javax.annotation.Nullable;

public class Varint21FrameDecoder extends ByteToMessageDecoder {
   private static final int MAX_VARINT21_BYTES = 3;
   private final ByteBuf helperBuf = Unpooled.directBuffer(3);
   @Nullable
   private final BandwidthDebugMonitor monitor;

   public Varint21FrameDecoder(@Nullable BandwidthDebugMonitor arg0_mc6affa8c89d43e9a) {
      this.monitor = arg0_mc6affa8c89d43e9a;
   }

   private static boolean copyVarint(ByteBuf arg0_mce3d1c0d13e851a9, ByteBuf arg1_mce3d1c0d13e851a9) {
      for (int local2_1_mce3d1c0d13e851a9 = 0; local2_1_mce3d1c0d13e851a9 < 3; local2_1_mce3d1c0d13e851a9++) {
         if (!arg0_mce3d1c0d13e851a9.isReadable()) {
            return false;
         }

         byte local3_3_mce3d1c0d13e851a9 = arg0_mce3d1c0d13e851a9.readByte();
         arg1_mce3d1c0d13e851a9.writeByte(local3_3_mce3d1c0d13e851a9);
         if (!VarInt.hasContinuationBit(local3_3_mce3d1c0d13e851a9)) {
            return true;
         }
      }

      throw new CorruptedFrameException("length wider than 21-bit");
   }

   @Override
   protected void handlerRemoved0(ChannelHandlerContext arg0_m3cbd5eaaa64fcf91) {
      this.helperBuf.release();
   }

   @Override
   protected void decode(ChannelHandlerContext arg0_m94c3f17aaf8b9fd4, ByteBuf arg1_m94c3f17aaf8b9fd4, List<Object> arg2_m94c3f17aaf8b9fd4) {
      arg1_m94c3f17aaf8b9fd4.markReaderIndex();
      this.helperBuf.clear();
      if (!copyVarint(arg1_m94c3f17aaf8b9fd4, this.helperBuf)) {
         arg1_m94c3f17aaf8b9fd4.resetReaderIndex();
      } else {
         int local4_2_m94c3f17aaf8b9fd4 = VarInt.read(this.helperBuf);
         if (arg1_m94c3f17aaf8b9fd4.readableBytes() < local4_2_m94c3f17aaf8b9fd4) {
            arg1_m94c3f17aaf8b9fd4.resetReaderIndex();
         } else {
            if (this.monitor != null) {
               this.monitor.onReceive(local4_2_m94c3f17aaf8b9fd4 + VarInt.getByteSize(local4_2_m94c3f17aaf8b9fd4));
            }

            arg2_m94c3f17aaf8b9fd4.add(arg1_m94c3f17aaf8b9fd4.readBytes(local4_2_m94c3f17aaf8b9fd4));
         }
      }
   }
}
