package net.minecraft.server.network;

import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;

public class LegacyProtocolUtils {
   public static final int CUSTOM_PAYLOAD_PACKET_ID = 250;
   public static final String CUSTOM_PAYLOAD_PACKET_PING_CHANNEL = "MC|PingHost";
   public static final int GET_INFO_PACKET_ID = 254;
   public static final int GET_INFO_PACKET_VERSION_1 = 1;
   public static final int DISCONNECT_PACKET_ID = 255;
   public static final int FAKE_PROTOCOL_VERSION = 127;

   public static void writeLegacyString(ByteBuf arg0_mda9cb5ac45579079, String arg1_mda9cb5ac45579079) {
      arg0_mda9cb5ac45579079.writeShort(arg1_mda9cb5ac45579079.length());
      arg0_mda9cb5ac45579079.writeCharSequence(arg1_mda9cb5ac45579079, StandardCharsets.UTF_16BE);
   }

   public static String readLegacyString(ByteBuf arg0_m8e6b77d6252abdd8) {
      int local1_1_m8e6b77d6252abdd8 = arg0_m8e6b77d6252abdd8.readShort();
      int local2_2_m8e6b77d6252abdd8 = local1_1_m8e6b77d6252abdd8 * 2;
      String local3_3_m8e6b77d6252abdd8 = arg0_m8e6b77d6252abdd8.toString(
         arg0_m8e6b77d6252abdd8.readerIndex(), local2_2_m8e6b77d6252abdd8, StandardCharsets.UTF_16BE
      );
      arg0_m8e6b77d6252abdd8.skipBytes(local2_2_m8e6b77d6252abdd8);
      return local3_3_m8e6b77d6252abdd8;
   }
}
