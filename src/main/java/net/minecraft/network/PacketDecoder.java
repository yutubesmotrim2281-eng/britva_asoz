package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import org.slf4j.Logger;
import sg.ClientTraceLog;

public class PacketDecoder<T extends PacketListener> extends ByteToMessageDecoder implements ProtocolSwapHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ProtocolInfo<T> protocolInfo;
   private static volatile long lastRecipeWarn;

   @Override
   protected void decode(ChannelHandlerContext arg0_m3b1a8612c73c6ae1, ByteBuf arg1_m3b1a8612c73c6ae1, List<Object> arg2_m3b1a8612c73c6ae1) throws Exception {
      int local4_1_m3b1a8612c73c6ae1 = arg1_m3b1a8612c73c6ae1.readableBytes();
      if (local4_1_m3b1a8612c73c6ae1 != 0) {
         Packet<? super T> local5_3_m3b1a8612c73c6ae1;
         try {
            local5_3_m3b1a8612c73c6ae1 = this.protocolInfo.codec().decode(arg1_m3b1a8612c73c6ae1);
         } catch (DecoderException local6_5_m3b1a8612c73c6ae1) {
            if (String.valueOf(local6_5_m3b1a8612c73c6ae1.getMessage()).contains("recipe_book")) {
               long local7_6_m3b1a8612c73c6ae1 = System.currentTimeMillis();
               if (local7_6_m3b1a8612c73c6ae1 - lastRecipeWarn > 10000L) {
                  lastRecipeWarn = local7_6_m3b1a8612c73c6ae1;
                  sg.ClientTraceLog.log("net", "выбрасываю нечитаемые пакеты книги рецептов");
               }

               arg1_m3b1a8612c73c6ae1.skipBytes(arg1_m3b1a8612c73c6ae1.readableBytes());
               return;
            }

            throw local6_5_m3b1a8612c73c6ae1;
         }

         PacketType<? extends Packet<? super T>> local6_10_m3b1a8612c73c6ae1 = local5_3_m3b1a8612c73c6ae1.type();
         JvmProfiler.INSTANCE
            .onPacketReceived(this.protocolInfo.id(), local6_10_m3b1a8612c73c6ae1, arg0_m3b1a8612c73c6ae1.channel().remoteAddress(), local4_1_m3b1a8612c73c6ae1);
         if (arg1_m3b1a8612c73c6ae1.readableBytes() > 0) {
            throw new IOException(
               "Packet "
                  + this.protocolInfo.id().id()
                  + "/"
                  + local6_10_m3b1a8612c73c6ae1
                  + " ("
                  + local5_3_m3b1a8612c73c6ae1.getClass().getSimpleName()
                  + ") was larger than I expected, found "
                  + arg1_m3b1a8612c73c6ae1.readableBytes()
                  + " bytes extra whilst reading packet "
                  + local6_10_m3b1a8612c73c6ae1
            );
         }

         arg2_m3b1a8612c73c6ae1.add(local5_3_m3b1a8612c73c6ae1);
         if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(
               Connection.PACKET_RECEIVED_MARKER,
               " IN: [{}:{}] {} -> {} bytes",
               this.protocolInfo.id().id(),
               local6_10_m3b1a8612c73c6ae1,
               local5_3_m3b1a8612c73c6ae1.getClass().getName(),
               local4_1_m3b1a8612c73c6ae1
            );
         }

         ProtocolSwapHandler.handleInboundTerminalPacket(arg0_m3b1a8612c73c6ae1, local5_3_m3b1a8612c73c6ae1);
      }
   }

   public PacketDecoder(ProtocolInfo<T> arg0_m8a767464a5da7726) {
      this.protocolInfo = arg0_m8a767464a5da7726;
   }
}
