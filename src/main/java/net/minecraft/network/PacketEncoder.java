package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import org.slf4j.Logger;
import net.minecraft.network.SkipPacketException;

public class PacketEncoder<T extends PacketListener> extends MessageToByteEncoder<Packet<T>> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ProtocolInfo<T> protocolInfo;

   protected void encode(ChannelHandlerContext arg0_m92559d5d8dcb23e6, Packet<T> arg1_m92559d5d8dcb23e6, ByteBuf arg2_m92559d5d8dcb23e6) throws Exception {
      PacketType<? extends Packet<? super T>> local4_1_m92559d5d8dcb23e6 = arg1_m92559d5d8dcb23e6.type();

      try {
         this.protocolInfo.codec().encode(arg2_m92559d5d8dcb23e6, arg1_m92559d5d8dcb23e6);
         int local5_2_m92559d5d8dcb23e6 = arg2_m92559d5d8dcb23e6.readableBytes();
         if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(
               Connection.PACKET_SENT_MARKER,
               "OUT: [{}:{}] {} -> {} bytes",
               this.protocolInfo.id().id(),
               local4_1_m92559d5d8dcb23e6,
               arg1_m92559d5d8dcb23e6.getClass().getName(),
               local5_2_m92559d5d8dcb23e6
            );
         }

         JvmProfiler.INSTANCE
            .onPacketSent(this.protocolInfo.id(), local4_1_m92559d5d8dcb23e6, arg0_m92559d5d8dcb23e6.channel().remoteAddress(), local5_2_m92559d5d8dcb23e6);
      } catch (Throwable local5_6_m92559d5d8dcb23e6) {
         LOGGER.error("Error sending packet {}", local4_1_m92559d5d8dcb23e6, local5_6_m92559d5d8dcb23e6);
         if (arg1_m92559d5d8dcb23e6.isSkippable()) {
            throw new net.minecraft.network.SkipPacketException(local5_6_m92559d5d8dcb23e6);
         }

         throw local5_6_m92559d5d8dcb23e6;
      } finally {
         ProtocolSwapHandler.handleOutboundTerminalPacket(arg0_m92559d5d8dcb23e6, arg1_m92559d5d8dcb23e6);
      }
   }

   public PacketEncoder(ProtocolInfo<T> arg0_mee697b380c68d3bf) {
      this.protocolInfo = arg0_mee697b380c68d3bf;
   }
}
