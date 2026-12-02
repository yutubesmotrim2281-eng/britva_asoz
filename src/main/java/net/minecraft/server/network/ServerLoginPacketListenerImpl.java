package net.minecraft.server.network;

import com.google.common.primitives.Ints;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.security.PrivateKey;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ServerLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.Crypt;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.util.CryptException;
import net.minecraft.DefaultUncaughtExceptionHandler;

public class ServerLoginPacketListenerImpl implements TickablePacketListener, ServerLoginPacketListener {
   private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_TICKS_BEFORE_LOGIN = 600;
   private final byte[] challenge;
   final MinecraftServer server;
   final Connection connection;
   private volatile ServerLoginPacketListenerImpl.State state = ServerLoginPacketListenerImpl.State.HELLO;
   private int tick;
   @Nullable
   String requestedUsername;
   @Nullable
   private GameProfile authenticatedProfile;
   private final String serverId = "";
   private final boolean transferred;

   @Override
   public void handleKey(ServerboundKeyPacket arg0_m192860cb65816d9a) {
      Validate.validState(this.state == ServerLoginPacketListenerImpl.State.KEY, "Unexpected key packet");

      final String local2_9_m192860cb65816d9a;
      try {
         PrivateKey local3_4_m192860cb65816d9a = this.server.getKeyPair().getPrivate();
         if (!arg0_m192860cb65816d9a.isChallengeValid(this.challenge, local3_4_m192860cb65816d9a)) {
            throw new IllegalStateException("Protocol error");
         }

         SecretKey local4_6_m192860cb65816d9a = arg0_m192860cb65816d9a.getSecretKey(local3_4_m192860cb65816d9a);
         Cipher local5_7_m192860cb65816d9a = Crypt.getCipher(2, local4_6_m192860cb65816d9a);
         Cipher local6_8_m192860cb65816d9a = Crypt.getCipher(1, local4_6_m192860cb65816d9a);
         local2_9_m192860cb65816d9a = new BigInteger(Crypt.digestData("", this.server.getKeyPair().getPublic(), local4_6_m192860cb65816d9a)).toString(16);
         this.state = ServerLoginPacketListenerImpl.State.AUTHENTICATING;
         this.connection.setEncryptionKey(local5_7_m192860cb65816d9a, local6_8_m192860cb65816d9a);
      } catch (net.minecraft.util.CryptException local3_12_m192860cb65816d9a) {
         throw new IllegalStateException("Protocol error", local3_12_m192860cb65816d9a);
      }

      Thread local3_14_m192860cb65816d9a = new Thread("User Authenticator #" + UNIQUE_THREAD_ID.incrementAndGet()) {
         @Nullable
         private InetAddress getAddress() {
            SocketAddress var1 = ServerLoginPacketListenerImpl.this.connection.getRemoteAddress();
            return ServerLoginPacketListenerImpl.this.server.getPreventProxyConnections() && var1 instanceof InetSocketAddress
               ? ((InetSocketAddress)var1).getAddress()
               : null;
         }

         @Override
         public void run() {
            String var1 = Objects.requireNonNull(ServerLoginPacketListenerImpl.this.requestedUsername, "Player name not initialized");

            try {
               ProfileResult var2 = ServerLoginPacketListenerImpl.this.server
                  .getSessionService()
                  .hasJoinedServer(var1, local2_9_m192860cb65816d9a, this.getAddress());
               if (var2 != null) {
                  GameProfile var3 = var2.profile();
                  ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", var3.getName(), var3.getId());
                  ServerLoginPacketListenerImpl.this.startClientVerification(var3);
               } else if (ServerLoginPacketListenerImpl.this.server.isSingleplayer()) {
                  ServerLoginPacketListenerImpl.LOGGER.warn("Failed to verify username but will let them in anyway!");
                  ServerLoginPacketListenerImpl.this.startClientVerification(UUIDUtil.createOfflineProfile(var1));
               } else {
                  ServerLoginPacketListenerImpl.this.disconnect(Component.translatable("multiplayer.disconnect.unverified_username"));
                  ServerLoginPacketListenerImpl.LOGGER.error("Username '{}' tried to join with an invalid session", var1);
               }
            } catch (AuthenticationUnavailableException var4) {
               if (ServerLoginPacketListenerImpl.this.server.isSingleplayer()) {
                  ServerLoginPacketListenerImpl.LOGGER.warn("Authentication servers are down but will let them in anyway!");
                  ServerLoginPacketListenerImpl.this.startClientVerification(UUIDUtil.createOfflineProfile(var1));
               } else {
                  ServerLoginPacketListenerImpl.this.disconnect(Component.translatable("multiplayer.disconnect.authservers_down"));
                  ServerLoginPacketListenerImpl.LOGGER.error("Couldn't verify username because servers are unavailable");
               }
            }
         }
      };
      local3_14_m192860cb65816d9a.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER));
      local3_14_m192860cb65816d9a.start();
   }

   @Override
   public void handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket arg0_mc84799665973b8f4) {
      this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY);
   }

   @Override
   public void fillListenerSpecificCrashDetails(CrashReport arg0_m0f1202fe8de57a50, CrashReportCategory arg1_m0f1202fe8de57a50) {
      arg1_m0f1202fe8de57a50.setDetail("Login phase", () -> this.state.toString());
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   public void tick() {
      if (this.state == ServerLoginPacketListenerImpl.State.VERIFYING) {
         this.verifyLoginAndFinishConnectionSetup(Objects.requireNonNull(this.authenticatedProfile));
      }

      if (this.state == ServerLoginPacketListenerImpl.State.WAITING_FOR_DUPE_DISCONNECT
         && !this.isPlayerAlreadyInWorld(Objects.requireNonNull(this.authenticatedProfile))) {
         this.finishLoginAndWaitForClient(this.authenticatedProfile);
      }

      if (this.tick++ == 600) {
         this.disconnect(Component.translatable("multiplayer.disconnect.slow_login"));
      }
   }

   private boolean isPlayerAlreadyInWorld(GameProfile arg0_m1c14a19f914afea9) {
      return this.server.getPlayerList().getPlayer(arg0_m1c14a19f914afea9.getId()) != null;
   }

   public void disconnect(Component arg0_mae5e23c9e2ba95b1) {
      try {
         LOGGER.info("Disconnecting {}: {}", this.getUserName(), arg0_mae5e23c9e2ba95b1.getString());
         this.connection.send(new ClientboundLoginDisconnectPacket(arg0_mae5e23c9e2ba95b1));
         this.connection.disconnect(arg0_mae5e23c9e2ba95b1);
      } catch (Exception local2_3_mae5e23c9e2ba95b1) {
         LOGGER.error("Error whilst disconnecting player", local2_3_mae5e23c9e2ba95b1);
      }
   }

   private void verifyLoginAndFinishConnectionSetup(GameProfile arg0_mf66d39388bec3d88) {
      PlayerList local2_1_mf66d39388bec3d88 = this.server.getPlayerList();
      Component local3_2_mf66d39388bec3d88 = local2_1_mf66d39388bec3d88.canPlayerLogin(this.connection.getRemoteAddress(), arg0_mf66d39388bec3d88);
      if (local3_2_mf66d39388bec3d88 != null) {
         this.disconnect(local3_2_mf66d39388bec3d88);
      } else {
         if (this.server.getCompressionThreshold() >= 0 && !this.connection.isMemoryConnection()) {
            this.connection
               .send(
                  new ClientboundLoginCompressionPacket(this.server.getCompressionThreshold()),
                  PacketSendListener.thenRun(() -> this.connection.setupCompression(this.server.getCompressionThreshold(), true))
               );
         }

         boolean local4_5_mf66d39388bec3d88 = local2_1_mf66d39388bec3d88.disconnectAllPlayersWithProfile(arg0_mf66d39388bec3d88);
         if (local4_5_mf66d39388bec3d88) {
            this.state = ServerLoginPacketListenerImpl.State.WAITING_FOR_DUPE_DISCONNECT;
         } else {
            this.finishLoginAndWaitForClient(arg0_mf66d39388bec3d88);
         }
      }
   }

   public String getUserName() {
      String local1_1_mf87f94f49cd5f61d = this.connection.getLoggableAddress(this.server.logIPs());
      return this.requestedUsername != null ? this.requestedUsername + " (" + local1_1_mf87f94f49cd5f61d + ")" : local1_1_mf87f94f49cd5f61d;
   }

   void startClientVerification(GameProfile arg0_mfedfe03b06ad5d6f) {
      this.authenticatedProfile = arg0_mfedfe03b06ad5d6f;
      this.state = ServerLoginPacketListenerImpl.State.VERIFYING;
   }

   @Override
   public void handleCookieResponse(ServerboundCookieResponsePacket arg0_m5ba5b98bd243a559) {
      this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY);
   }

   private void finishLoginAndWaitForClient(GameProfile arg0_m08153f2c6dda1ba2) {
      this.state = ServerLoginPacketListenerImpl.State.PROTOCOL_SWITCHING;
      this.connection.send(new ClientboundLoginFinishedPacket(arg0_m08153f2c6dda1ba2));
   }

   @Override
   public void handleHello(ServerboundHelloPacket arg0_md240fecb1327882f) {
      Validate.validState(this.state == ServerLoginPacketListenerImpl.State.HELLO, "Unexpected hello packet");
      Validate.validState(StringUtil.isValidPlayerName(arg0_md240fecb1327882f.name()), "Invalid characters in username");
      this.requestedUsername = arg0_md240fecb1327882f.name();
      GameProfile local2_3_md240fecb1327882f = this.server.getSingleplayerProfile();
      if (local2_3_md240fecb1327882f != null && this.requestedUsername.equalsIgnoreCase(local2_3_md240fecb1327882f.getName())) {
         this.startClientVerification(local2_3_md240fecb1327882f);
      } else if (this.server.usesAuthentication() && !this.connection.isMemoryConnection()) {
         this.state = ServerLoginPacketListenerImpl.State.KEY;
         this.connection.send(new ClientboundHelloPacket("", this.server.getKeyPair().getPublic().getEncoded(), this.challenge, true));
      } else {
         this.startClientVerification(UUIDUtil.createOfflineProfile(this.requestedUsername));
      }
   }

   public ServerLoginPacketListenerImpl(MinecraftServer arg0_me24242f4fee80a41, Connection arg1_me24242f4fee80a41, boolean arg2_me24242f4fee80a41) {
      this.server = arg0_me24242f4fee80a41;
      this.connection = arg1_me24242f4fee80a41;
      this.challenge = Ints.toByteArray(RandomSource.create().nextInt());
      this.transferred = arg2_me24242f4fee80a41;
   }

   @Override
   public void handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket arg0_m04a0bd3ce8cf965a) {
      Validate.validState(this.state == ServerLoginPacketListenerImpl.State.PROTOCOL_SWITCHING, "Unexpected login acknowledgement packet");
      this.connection.setupOutboundProtocol(net.minecraft.network.protocol.configuration.ConfigurationProtocols.CLIENTBOUND);
      CommonListenerCookie local2_3_m04a0bd3ce8cf965a = CommonListenerCookie.createInitial(Objects.requireNonNull(this.authenticatedProfile), this.transferred);
      ServerConfigurationPacketListenerImpl local3_4_m04a0bd3ce8cf965a = new ServerConfigurationPacketListenerImpl(
         this.server, this.connection, local2_3_m04a0bd3ce8cf965a
      );
      this.connection.setupInboundProtocol(net.minecraft.network.protocol.configuration.ConfigurationProtocols.SERVERBOUND, local3_4_m04a0bd3ce8cf965a);
      local3_4_m04a0bd3ce8cf965a.startConfiguration();
      this.state = ServerLoginPacketListenerImpl.State.ACCEPTED;
   }

   @Override
   public void onDisconnect(DisconnectionDetails arg0_m5a999f43c03e780c) {
      LOGGER.info("{} lost connection: {}", this.getUserName(), arg0_m5a999f43c03e780c.reason().getString());
   }

   enum State {
      HELLO,
      KEY,
      AUTHENTICATING,
      NEGOTIATING,
      VERIFYING,
      WAITING_FOR_DUPE_DISCONNECT,
      PROTOCOL_SWITCHING,
      ACCEPTED;
   }
}
