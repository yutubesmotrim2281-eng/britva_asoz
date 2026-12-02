package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.util.zip.Deflater;

public class CompressionEncoder extends MessageToByteEncoder<ByteBuf> {
   private final byte[] encodeBuf = new byte[8192];
   private final Deflater deflater;
   private int threshold;

   protected void encode(ChannelHandlerContext arg0_m3d6aeb023a049710, ByteBuf arg1_m3d6aeb023a049710, ByteBuf arg2_m3d6aeb023a049710) {
      int local4_1_m3d6aeb023a049710 = arg1_m3d6aeb023a049710.readableBytes();
      if (local4_1_m3d6aeb023a049710 > 8388608) {
         throw new IllegalArgumentException("Packet too big (is " + local4_1_m3d6aeb023a049710 + ", should be less than 8388608)");
      }

      if (local4_1_m3d6aeb023a049710 < this.threshold) {
         VarInt.write(arg2_m3d6aeb023a049710, 0);
         arg2_m3d6aeb023a049710.writeBytes(arg1_m3d6aeb023a049710);
      } else {
         byte[] local5_4_m3d6aeb023a049710 = new byte[local4_1_m3d6aeb023a049710];
         arg1_m3d6aeb023a049710.readBytes(local5_4_m3d6aeb023a049710);
         VarInt.write(arg2_m3d6aeb023a049710, local5_4_m3d6aeb023a049710.length);
         this.deflater.setInput(local5_4_m3d6aeb023a049710, 0, local4_1_m3d6aeb023a049710);
         this.deflater.finish();

         while (!this.deflater.finished()) {
            int local6_6_m3d6aeb023a049710 = this.deflater.deflate(this.encodeBuf);
            arg2_m3d6aeb023a049710.writeBytes(this.encodeBuf, 0, local6_6_m3d6aeb023a049710);
         }

         this.deflater.reset();
      }
   }

   public int getThreshold() {
      return this.threshold;
   }

   public void setThreshold(int arg0_m7fcaf440d9f09762) {
      this.threshold = arg0_m7fcaf440d9f09762;
   }

   public CompressionEncoder(int arg0_m0be1cc664216010c) {
      this.threshold = arg0_m0be1cc664216010c;
      this.deflater = new Deflater();
   }
}
