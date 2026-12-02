package net.minecraft.server.network;

import net.minecraft.SharedConstants;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.protocol.login.LoginProtocols;

public class ServerHandshakePacketListenerImpl implements ServerHandshakePacketListener {
   private static final Component IGNORE_STATUS_REASON = Component.translatable("disconnect.ignoring_status_request");
   private final MinecraftServer server;
   private final Connection connection;

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   public void handleIntention(ClientIntentionPacket arg0_m7c4623c2abc8afa6) {
      switch (arg0_m7c4623c2abc8afa6.intention()) {
         case LOGIN:
            this.beginLogin(arg0_m7c4623c2abc8afa6, false);
            break;
         case STATUS:
            ServerStatus local2_3_m7c4623c2abc8afa6 = this.server.getStatus();
            this.connection.setupOutboundProtocol(StatusProtocols.CLIENTBOUND);
            if (this.server.repliesToStatus() && local2_3_m7c4623c2abc8afa6 != null) {
               this.connection
                  .setupInboundProtocol(StatusProtocols.SERVERBOUND, new ServerStatusPacketListenerImpl(local2_3_m7c4623c2abc8afa6, this.connection));
            } else {
               this.connection.disconnect(IGNORE_STATUS_REASON);
            }
            break;
         case TRANSFER:
            if (!this.server.acceptsTransfers()) {
               this.connection.setupOutboundProtocol(net.minecraft.network.protocol.login.LoginProtocols.CLIENTBOUND);
               Component local3_6_m7c4623c2abc8afa6 = Component.translatable("multiplayer.disconnect.transfers_disabled");
               this.connection.send(new ClientboundLoginDisconnectPacket(local3_6_m7c4623c2abc8afa6));
               this.connection.disconnect(local3_6_m7c4623c2abc8afa6);
            } else {
               this.beginLogin(arg0_m7c4623c2abc8afa6, true);
            }
            break;
         default:
            throw new UnsupportedOperationException("Invalid intention " + arg0_m7c4623c2abc8afa6.intention());
      }
   }

   public ServerHandshakePacketListenerImpl(MinecraftServer arg0_ma36008006a8a6c08, Connection arg1_ma36008006a8a6c08) {
      this.server = arg0_ma36008006a8a6c08;
      this.connection = arg1_ma36008006a8a6c08;
   }

   private void beginLogin(ClientIntentionPacket arg0_mfd34d6d5750d819e, boolean arg1_mfd34d6d5750d819e) {
      this.connection.setupOutboundProtocol(net.minecraft.network.protocol.login.LoginProtocols.CLIENTBOUND);
      if (arg0_mfd34d6d5750d819e.protocolVersion() != SharedConstants.getCurrentVersion().getProtocolVersion()) {
         Component local3_1_mfd34d6d5750d819e;
         if (arg0_mfd34d6d5750d819e.protocolVersion() < 754) {
            local3_1_mfd34d6d5750d819e = Component.translatable("multiplayer.disconnect.outdated_client", SharedConstants.getCurrentVersion().getName());
         } else {
            local3_1_mfd34d6d5750d819e = Component.translatable("multiplayer.disconnect.incompatible", SharedConstants.getCurrentVersion().getName());
         }

         this.connection.send(new ClientboundLoginDisconnectPacket(local3_1_mfd34d6d5750d819e));
         this.connection.disconnect(local3_1_mfd34d6d5750d819e);
      } else {
         this.connection
            .setupInboundProtocol(net.minecraft.network.protocol.login.LoginProtocols.SERVERBOUND, new ServerLoginPacketListenerImpl(this.server, this.connection, arg1_mfd34d6d5750d819e));
      }
   }

   @Override
   public void onDisconnect(DisconnectionDetails arg0_m4b689c550406f704) {
   }
}
