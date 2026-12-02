package net.minecraft.server.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.net.SocketAddress;
import java.util.Locale;
import net.minecraft.server.ServerInfo;
import org.slf4j.Logger;

public class LegacyQueryHandler extends ChannelInboundHandlerAdapter {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ServerInfo server;

   public LegacyQueryHandler(ServerInfo arg0_m158e9554ff6a39af) {
      this.server = arg0_m158e9554ff6a39af;
   }

   @Override
   public void channelRead(ChannelHandlerContext arg0_m7c932b77d67999c9, Object arg1_m7c932b77d67999c9) {
      ByteBuf local3_1_m7c932b77d67999c9 = (ByteBuf)arg1_m7c932b77d67999c9;
      local3_1_m7c932b77d67999c9.markReaderIndex();
      boolean local4_2_m7c932b77d67999c9 = true;

      try {
         try {
            if (local3_1_m7c932b77d67999c9.readUnsignedByte() != 254) {
               return;
            }

            SocketAddress local5_6_m7c932b77d67999c9 = arg0_m7c932b77d67999c9.channel().remoteAddress();
            int local6_7_m7c932b77d67999c9 = local3_1_m7c932b77d67999c9.readableBytes();
            if (local6_7_m7c932b77d67999c9 == 0) {
               LOGGER.debug("Ping: (<1.3.x) from {}", local5_6_m7c932b77d67999c9);
               String local7_8_m7c932b77d67999c9 = createVersion0Response(this.server);
               sendFlushAndClose(arg0_m7c932b77d67999c9, createLegacyDisconnectPacket(arg0_m7c932b77d67999c9.alloc(), local7_8_m7c932b77d67999c9));
            } else {
               if (local3_1_m7c932b77d67999c9.readUnsignedByte() != 1) {
                  return;
               }

               if (local3_1_m7c932b77d67999c9.isReadable()) {
                  if (!readCustomPayloadPacket(local3_1_m7c932b77d67999c9)) {
                     return;
                  }

                  LOGGER.debug("Ping: (1.6) from {}", local5_6_m7c932b77d67999c9);
               } else {
                  LOGGER.debug("Ping: (1.4-1.5.x) from {}", local5_6_m7c932b77d67999c9);
               }

               String local7_19_m7c932b77d67999c9 = createVersion1Response(this.server);
               sendFlushAndClose(arg0_m7c932b77d67999c9, createLegacyDisconnectPacket(arg0_m7c932b77d67999c9.alloc(), local7_19_m7c932b77d67999c9));
            }

            local3_1_m7c932b77d67999c9.release();
            local4_2_m7c932b77d67999c9 = false;
         } catch (RuntimeException var11) {
         }
      } finally {
         if (local4_2_m7c932b77d67999c9) {
            local3_1_m7c932b77d67999c9.resetReaderIndex();
            arg0_m7c932b77d67999c9.channel().pipeline().remove(this);
            arg0_m7c932b77d67999c9.fireChannelRead(arg1_m7c932b77d67999c9);
         }
      }
   }

   private static void sendFlushAndClose(ChannelHandlerContext arg0_m9db639f8d23cc1b1, ByteBuf arg1_m9db639f8d23cc1b1) {
      arg0_m9db639f8d23cc1b1.pipeline().firstContext().writeAndFlush(arg1_m9db639f8d23cc1b1).addListener(ChannelFutureListener.CLOSE);
   }

   private static ByteBuf createLegacyDisconnectPacket(ByteBufAllocator arg0_m917aeb72a055c2ab, String arg1_m917aeb72a055c2ab) {
      ByteBuf local2_1_m917aeb72a055c2ab = arg0_m917aeb72a055c2ab.buffer();
      local2_1_m917aeb72a055c2ab.writeByte(255);
      LegacyProtocolUtils.writeLegacyString(local2_1_m917aeb72a055c2ab, arg1_m917aeb72a055c2ab);
      return local2_1_m917aeb72a055c2ab;
   }

   private static String createVersion1Response(ServerInfo arg0_m4cf1b626d07419e0) {
      return String.format(
         Locale.ROOT,
         "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d",
         127,
         arg0_m4cf1b626d07419e0.getServerVersion(),
         arg0_m4cf1b626d07419e0.getMotd(),
         arg0_m4cf1b626d07419e0.getPlayerCount(),
         arg0_m4cf1b626d07419e0.getMaxPlayers()
      );
   }

   private static boolean readCustomPayloadPacket(ByteBuf arg0_m0ca1bbcce576f2f9) {
      short local1_1_m0ca1bbcce576f2f9 = arg0_m0ca1bbcce576f2f9.readUnsignedByte();
      if (local1_1_m0ca1bbcce576f2f9 != 250) {
         return false;
      }

      String local2_3_m0ca1bbcce576f2f9 = LegacyProtocolUtils.readLegacyString(arg0_m0ca1bbcce576f2f9);
      if (!"MC|PingHost".equals(local2_3_m0ca1bbcce576f2f9)) {
         return false;
      }

      int local3_5_m0ca1bbcce576f2f9 = arg0_m0ca1bbcce576f2f9.readUnsignedShort();
      if (arg0_m0ca1bbcce576f2f9.readableBytes() != local3_5_m0ca1bbcce576f2f9) {
         return false;
      }

      short local4_7_m0ca1bbcce576f2f9 = arg0_m0ca1bbcce576f2f9.readUnsignedByte();
      if (local4_7_m0ca1bbcce576f2f9 < 73) {
         return false;
      }

      String local5_9_m0ca1bbcce576f2f9 = LegacyProtocolUtils.readLegacyString(arg0_m0ca1bbcce576f2f9);
      int local6_10_m0ca1bbcce576f2f9 = arg0_m0ca1bbcce576f2f9.readInt();
      return local6_10_m0ca1bbcce576f2f9 <= 65535;
   }

   private static String createVersion0Response(ServerInfo arg0_mcd1753aac3cf728a) {
      return String.format(
         Locale.ROOT, "%s§%d§%d", arg0_mcd1753aac3cf728a.getMotd(), arg0_mcd1753aac3cf728a.getPlayerCount(), arg0_mcd1753aac3cf728a.getMaxPlayers()
      );
   }
}
