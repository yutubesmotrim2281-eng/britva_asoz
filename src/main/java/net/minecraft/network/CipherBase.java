package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import javax.crypto.Cipher;
import javax.crypto.ShortBufferException;

public class CipherBase {
   private final Cipher cipher;
   private byte[] heapIn = new byte[0];
   private byte[] heapOut = new byte[0];

   protected void encipher(ByteBuf arg0_m6aa4dc666f5e7d91, ByteBuf arg1_m6aa4dc666f5e7d91) throws ShortBufferException {
      int local3_1_m6aa4dc666f5e7d91 = arg0_m6aa4dc666f5e7d91.readableBytes();
      byte[] local4_2_m6aa4dc666f5e7d91 = this.bufToByte(arg0_m6aa4dc666f5e7d91);
      int local5_3_m6aa4dc666f5e7d91 = this.cipher.getOutputSize(local3_1_m6aa4dc666f5e7d91);
      if (this.heapOut.length < local5_3_m6aa4dc666f5e7d91) {
         this.heapOut = new byte[local5_3_m6aa4dc666f5e7d91];
      }

      arg1_m6aa4dc666f5e7d91.writeBytes(this.heapOut, 0, this.cipher.update(local4_2_m6aa4dc666f5e7d91, 0, local3_1_m6aa4dc666f5e7d91, this.heapOut));
   }

   protected CipherBase(Cipher arg0_m9319b0c33d76d9fa) {
      this.cipher = arg0_m9319b0c33d76d9fa;
   }

   private byte[] bufToByte(ByteBuf arg0_m160c5607abbffda3) {
      int local2_1_m160c5607abbffda3 = arg0_m160c5607abbffda3.readableBytes();
      if (this.heapIn.length < local2_1_m160c5607abbffda3) {
         this.heapIn = new byte[local2_1_m160c5607abbffda3];
      }

      arg0_m160c5607abbffda3.readBytes(this.heapIn, 0, local2_1_m160c5607abbffda3);
      return this.heapIn;
   }

   protected ByteBuf decipher(ChannelHandlerContext arg0_m376de14211e368c9, ByteBuf arg1_m376de14211e368c9) throws ShortBufferException {
      int local3_1_m376de14211e368c9 = arg1_m376de14211e368c9.readableBytes();
      byte[] local4_2_m376de14211e368c9 = this.bufToByte(arg1_m376de14211e368c9);
      ByteBuf local5_3_m376de14211e368c9 = arg0_m376de14211e368c9.alloc().heapBuffer(this.cipher.getOutputSize(local3_1_m376de14211e368c9));
      local5_3_m376de14211e368c9.writerIndex(
         this.cipher
            .update(local4_2_m376de14211e368c9, 0, local3_1_m376de14211e368c9, local5_3_m376de14211e368c9.array(), local5_3_m376de14211e368c9.arrayOffset())
      );
      return local5_3_m376de14211e368c9;
   }
}
