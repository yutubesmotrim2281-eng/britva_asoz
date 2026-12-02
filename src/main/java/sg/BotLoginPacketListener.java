package sg;

import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientRegistryLayer;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraft.world.flag.FeatureFlags;

public class BotLoginPacketListener implements ClientLoginPacketListener {
   private final BotSession session;
   private final Connection connection;
   private final Map<ResourceLocation, byte[]> cookies = new HashMap<>();
   private static final String AUTHENTICATION_REQUIRED_MESSAGE = "Bot: server requires authentication";
   private static final String CONFIGURATION_PHASE_MESSAGE = "логин принят, фаза конфигурации";

   @Override
   public void handleCompression(ClientboundLoginCompressionPacket packet) {
      BotSessionManager.logSession(this.session.getNickname(), "сжатие " + packet.getCompressionThreshold());
      if (!this.connection.isMemoryConnection()) {
         this.connection.setupCompression(packet.getCompressionThreshold(), false);
      }
   }

   @Override
   public void handleDisconnect(ClientboundLoginDisconnectPacket packet) {
      BotSessionManager.logSession(this.session.getNickname(), "§cотказ на логине: " + packet.getReason().getString());
      this.connection.disconnect(packet.getReason());
   }

   @Override
   public void handleLoginFinished(ClientboundLoginFinishedPacket packet) {
      BotSessionManager.logSession(this.session.getNickname(), CONFIGURATION_PHASE_MESSAGE);
      Minecraft minecraft = Minecraft.getInstance();
      this.connection
         .setupInboundProtocol(
            net.minecraft.network.protocol.configuration.ConfigurationProtocols.CLIENTBOUND,
            new ClientConfigurationPacketListenerImpl(
               minecraft,
               this.connection,
               new CommonListenerCookie(
                  packet.gameProfile(),
                  minecraft.getTelemetryManager().createWorldSessionManager(false, null, null),
                  ClientRegistryLayer.createRegistryAccess().compositeAccess(),
                  FeatureFlags.DEFAULT_FLAGS,
                  null,
                  minecraft.getCurrentServer(),
                  null,
                  this.cookies,
                  null,
                  Map.of(),
                  ServerLinks.EMPTY
               )
            )
         );
      this.connection.send(ServerboundLoginAcknowledgedPacket.INSTANCE);
      this.connection.setupOutboundProtocol(net.minecraft.network.protocol.configuration.ConfigurationProtocols.SERVERBOUND);
      this.connection.send(new ServerboundCustomPayloadPacket(new BrandPayload(ClientBrandRetriever.getClientModName())));
      this.connection.send(new ServerboundClientInformationPacket(BotSessionManager.getInstance().buildSessionClientInformation(this.session)));
   }

   @Override
   public void handleHello(ClientboundHelloPacket packet) {
      this.connection.disconnect(Component.literal(AUTHENTICATION_REQUIRED_MESSAGE));
      ClientChat.send("§c[Bot] " + this.session.getNickname() + " — сервер требует лицензию, оффлайн-бот не зайдёт");
   }

   public BotLoginPacketListener(BotSession session, Connection connection) {
      this.session = session;
      this.connection = connection;
   }

   @Override
   public void handleRequestCookie(ClientboundCookieRequestPacket packet) {
      this.connection.send(new ServerboundCookieResponsePacket(packet.key(), this.cookies.get(packet.key())));
   }

   @Override
   public void onDisconnect(DisconnectionDetails details) {
      BotSessionManager.getInstance().onSessionDisconnected(this.session, details.reason().getString());
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   public void handleCustomQuery(ClientboundCustomQueryPacket packet) {
      BotSessionManager.logSession(this.session.getNickname(), "запрос от прокси #" + packet.transactionId());
      this.connection.send(new ServerboundCustomQueryAnswerPacket(packet.transactionId(), null));
   }
}
