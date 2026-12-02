package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.cookie.ServerCookiePacketListener;

public interface ServerLoginPacketListener extends ServerCookiePacketListener {
   void handleKey(ServerboundKeyPacket var1);

   void handleHello(ServerboundHelloPacket var1);

   void handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket var1);

   @Override
   default ConnectionProtocol protocol() {
      return ConnectionProtocol.LOGIN;
   }

   void handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket var1);
}
