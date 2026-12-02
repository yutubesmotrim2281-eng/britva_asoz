package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public class CompressionDecoder extends ByteToMessageDecoder {
   public static final int MAXIMUM_COMPRESSED_LENGTH = 2097152;
   public static final int MAXIMUM_UNCOMPRESSED_LENGTH = 8388608;
   private final Inflater inflater;
   private int threshold;
   private boolean validateDecompressed;

   private void setupInflaterInput(ByteBuf arg0_mabe672ae212b5f65) {
      ByteBuffer local2_1_mabe672ae212b5f65;
      if (arg0_mabe672ae212b5f65.nioBufferCount() > 0) {
         local2_1_mabe672ae212b5f65 = arg0_mabe672ae212b5f65.nioBuffer();
         arg0_mabe672ae212b5f65.skipBytes(arg0_mabe672ae212b5f65.readableBytes());
      } else {
         local2_1_mabe672ae212b5f65 = ByteBuffer.allocateDirect(arg0_mabe672ae212b5f65.readableBytes());
         arg0_mabe672ae212b5f65.readBytes(local2_1_mabe672ae212b5f65);
         local2_1_mabe672ae212b5f65.flip();
      }

      this.inflater.setInput(local2_1_mabe672ae212b5f65);
   }

   private ByteBuf inflate(ChannelHandlerContext arg0_mec728dc31840f917, int arg1_mec728dc31840f917) throws DataFormatException {
      ByteBuf local3_1_mec728dc31840f917 = arg0_mec728dc31840f917.alloc().directBuffer(arg1_mec728dc31840f917);

      try {
         ByteBuffer local4_2_mec728dc31840f917 = local3_1_mec728dc31840f917.internalNioBuffer(0, arg1_mec728dc31840f917);
         int local5_3_mec728dc31840f917 = local4_2_mec728dc31840f917.position();
         this.inflater.inflate(local4_2_mec728dc31840f917);
         int local6_4_mec728dc31840f917 = local4_2_mec728dc31840f917.position() - local5_3_mec728dc31840f917;
         if (local6_4_mec728dc31840f917 != arg1_mec728dc31840f917) {
            throw new DecoderException(
               "Badly compressed packet - actual length of uncompressed payload "
                  + local6_4_mec728dc31840f917
                  + " is does not match declared size "
                  + arg1_mec728dc31840f917
            );
         }

         local3_1_mec728dc31840f917.writerIndex(local3_1_mec728dc31840f917.writerIndex() + local6_4_mec728dc31840f917);
         return local3_1_mec728dc31840f917;
      } catch (Exception local4_8_mec728dc31840f917) {
         local3_1_mec728dc31840f917.release();
         throw local4_8_mec728dc31840f917;
      }
   }

   @Override
   protected void decode(ChannelHandlerContext arg0_m237586c4e2d6d5a3, ByteBuf arg1_m237586c4e2d6d5a3, List<Object> arg2_m237586c4e2d6d5a3) throws Exception {
      if (arg1_m237586c4e2d6d5a3.readableBytes() != 0) {
         int local4_1_m237586c4e2d6d5a3 = VarInt.read(arg1_m237586c4e2d6d5a3);
         if (local4_1_m237586c4e2d6d5a3 == 0) {
            arg2_m237586c4e2d6d5a3.add(arg1_m237586c4e2d6d5a3.readBytes(arg1_m237586c4e2d6d5a3.readableBytes()));
         } else {
            if (this.validateDecompressed) {
               if (local4_1_m237586c4e2d6d5a3 < this.threshold) {
                  throw new DecoderException(
                     "Badly compressed packet - size of " + local4_1_m237586c4e2d6d5a3 + " is below server threshold of " + this.threshold
                  );
               }

               if (local4_1_m237586c4e2d6d5a3 > 8388608) {
                  throw new DecoderException("Badly compressed packet - size of " + local4_1_m237586c4e2d6d5a3 + " is larger than protocol maximum of 8388608");
               }
            }

            this.setupInflaterInput(arg1_m237586c4e2d6d5a3);
            ByteBuf local5_5_m237586c4e2d6d5a3 = this.inflate(arg0_m237586c4e2d6d5a3, local4_1_m237586c4e2d6d5a3);
            this.inflater.reset();
            arg2_m237586c4e2d6d5a3.add(local5_5_m237586c4e2d6d5a3);
         }
      }
   }

   public CompressionDecoder(int arg0_m580f139dba58285e, boolean arg1_m580f139dba58285e) {
      this.threshold = arg0_m580f139dba58285e;
      this.validateDecompressed = arg1_m580f139dba58285e;
      this.inflater = new Inflater();
   }

   public void setThreshold(int arg0_m3c389b86ae27ab05, boolean arg1_m3c389b86ae27ab05) {
      this.threshold = arg0_m3c389b86ae27ab05;
      this.validateDecompressed = arg1_m3c389b86ae27ab05;
   }
}
