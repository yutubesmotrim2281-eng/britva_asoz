package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToByteEncoder;

@Sharable
public class Varint21LengthFieldPrepender extends MessageToByteEncoder<ByteBuf> {
   public static final int MAX_VARINT21_BYTES = 3;

   protected void encode(ChannelHandlerContext arg0_m533d2336d3a78625, ByteBuf arg1_m533d2336d3a78625, ByteBuf arg2_m533d2336d3a78625) {
      int local4_1_m533d2336d3a78625 = arg1_m533d2336d3a78625.readableBytes();
      int local5_2_m533d2336d3a78625 = VarInt.getByteSize(local4_1_m533d2336d3a78625);
      if (local5_2_m533d2336d3a78625 > 3) {
         throw new EncoderException("Packet too large: size " + local4_1_m533d2336d3a78625 + " is over 8");
      }

      arg2_m533d2336d3a78625.ensureWritable(local5_2_m533d2336d3a78625 + local4_1_m533d2336d3a78625);
      VarInt.write(arg2_m533d2336d3a78625, local4_1_m533d2336d3a78625);
      arg2_m533d2336d3a78625.writeBytes(arg1_m533d2336d3a78625, arg1_m533d2336d3a78625.readerIndex(), local4_1_m533d2336d3a78625);
   }
}
