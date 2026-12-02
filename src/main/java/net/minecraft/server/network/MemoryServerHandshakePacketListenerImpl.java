package net.minecraft.server.network;

import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.protocol.login.LoginProtocols;

public class MemoryServerHandshakePacketListenerImpl implements ServerHandshakePacketListener {
   private final MinecraftServer server;
   private final Connection connection;

   @Override
   public void onDisconnect(DisconnectionDetails var1) {
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   public void handleIntention(ClientIntentionPacket var1) {
      if (var1.intention() != ClientIntent.LOGIN) {
         throw new UnsupportedOperationException("Invalid intention " + var1.intention());
      }

      this.connection.setupInboundProtocol(net.minecraft.network.protocol.login.LoginProtocols.SERVERBOUND, new ServerLoginPacketListenerImpl(this.server, this.connection, false));
      this.connection.setupOutboundProtocol(net.minecraft.network.protocol.login.LoginProtocols.CLIENTBOUND);
   }

   public MemoryServerHandshakePacketListenerImpl(MinecraftServer var1, Connection var2) {
      this.server = var1;
      this.connection = var2;
   }
}
