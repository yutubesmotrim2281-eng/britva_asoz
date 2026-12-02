package net.minecraft.client.multiplayer;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.ForcedUsernameChangeException;
import com.mojang.authlib.exceptions.InsufficientPrivilegesException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.exceptions.UserBannedException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.logging.LogUtils;
import java.math.BigInteger;
import java.security.PublicKey;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.Util;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.CommonComponents;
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
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraft.util.Crypt;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;

@OnlyIn(Dist.CLIENT)
public class ClientHandshakePacketListenerImpl implements ClientLoginPacketListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Minecraft minecraft;
   @Nullable
   private final ServerData serverData;
   @Nullable
   private final Screen parent;
   private final Consumer<Component> updateStatus;
   private final Connection connection;
   private final boolean newWorld;
   @Nullable
   private final Duration worldLoadDuration;
   @Nullable
   private String minigameName;
   private final Map<ResourceLocation, byte[]> cookies;
   private final boolean wasTransferredTo;
   private final AtomicReference<ClientHandshakePacketListenerImpl.State> state = new AtomicReference<>(ClientHandshakePacketListenerImpl.State.CONNECTING);

   @Override
   public void fillListenerSpecificCrashDetails(CrashReport arg0_mde436f6a299efc04, CrashReportCategory arg1_mde436f6a299efc04) {
      arg1_mde436f6a299efc04.setDetail("Server type", () -> this.serverData != null ? this.serverData.type().toString() : "<unknown>");
      arg1_mde436f6a299efc04.setDetail("Login phase", () -> this.state.get().toString());
      arg1_mde436f6a299efc04.setDetail("Is Local", () -> String.valueOf(this.connection.isMemoryConnection()));
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   public void handleCompression(ClientboundLoginCompressionPacket arg0_m9a83df6c3ec04566) {
      if (!this.connection.isMemoryConnection()) {
         this.connection.setupCompression(arg0_m9a83df6c3ec04566.getCompressionThreshold(), false);
      }
   }

   @Override
   public void handleLoginFinished(ClientboundLoginFinishedPacket arg0_m257da72fba87f4a4) {
      this.switchState(ClientHandshakePacketListenerImpl.State.JOINING);
      GameProfile local2_1_m257da72fba87f4a4 = arg0_m257da72fba87f4a4.gameProfile();
      this.connection
         .setupInboundProtocol(
            net.minecraft.network.protocol.configuration.ConfigurationProtocols.CLIENTBOUND,
            new ClientConfigurationPacketListenerImpl(
               this.minecraft,
               this.connection,
               new CommonListenerCookie(
                  local2_1_m257da72fba87f4a4,
                  this.minecraft.getTelemetryManager().createWorldSessionManager(this.newWorld, this.worldLoadDuration, this.minigameName),
                  ClientRegistryLayer.createRegistryAccess().compositeAccess(),
                  FeatureFlags.DEFAULT_FLAGS,
                  null,
                  this.serverData,
                  this.parent,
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
      this.connection.send(new ServerboundClientInformationPacket(this.minecraft.options.buildPlayerInformation()));
   }

   public void setMinigameName(@Nullable String arg0_mc56cd02be30ebb4a) {
      this.minigameName = arg0_mc56cd02be30ebb4a;
   }

   private MinecraftSessionService getMinecraftSessionService() {
      return this.minecraft.getMinecraftSessionService();
   }

   @Override
   public void handleRequestCookie(ClientboundCookieRequestPacket arg0_m6a1445510acf714e) {
      this.connection.send(new ServerboundCookieResponsePacket(arg0_m6a1445510acf714e.key(), this.cookies.get(arg0_m6a1445510acf714e.key())));
   }

   private void setEncryption(ServerboundKeyPacket arg0_mce875d81f5cec69c, Cipher arg1_mce875d81f5cec69c, Cipher arg2_mce875d81f5cec69c) {
      this.switchState(ClientHandshakePacketListenerImpl.State.ENCRYPTING);
      this.connection
         .send(arg0_mce875d81f5cec69c, PacketSendListener.thenRun(() -> this.connection.setEncryptionKey(arg1_mce875d81f5cec69c, arg2_mce875d81f5cec69c)));
   }

   private void switchState(ClientHandshakePacketListenerImpl.State arg0_m1fd52e8602ec3431) {
      ClientHandshakePacketListenerImpl.State local2_1_m1fd52e8602ec3431 = this.state
         .updateAndGet(
            arg1_md44987f021d7bbbe -> {
               if (!arg0_m1fd52e8602ec3431.fromStates.contains(arg1_md44987f021d7bbbe)) {
                  throw new IllegalStateException(
                     "Tried to switch to "
                        + arg0_m1fd52e8602ec3431
                        + " from "
                        + arg1_md44987f021d7bbbe
                        + ", but expected one of "
                        + arg0_m1fd52e8602ec3431.fromStates
                  );
               } else {
                  return arg0_m1fd52e8602ec3431;
               }
            }
         );
      this.updateStatus.accept(local2_1_m1fd52e8602ec3431.message);
   }

   @Override
   public void handleDisconnect(ClientboundLoginDisconnectPacket arg0_m0e0b23f6df924d1f) {
      this.connection.disconnect(arg0_m0e0b23f6df924d1f.getReason());
   }

   @Override
   public void handleCustomQuery(ClientboundCustomQueryPacket arg0_mc644764f92931806) {
      this.updateStatus.accept(Component.translatable("connect.negotiating"));
      this.connection.send(new ServerboundCustomQueryAnswerPacket(arg0_mc644764f92931806.transactionId(), null));
   }

   @Override
   public void onDisconnect(DisconnectionDetails arg0_mce6bb86b1c097c23) {
      Component local2_3_mce6bb86b1c097c23 = this.wasTransferredTo ? CommonComponents.TRANSFER_CONNECT_FAILED : CommonComponents.CONNECT_FAILED;
      if (this.serverData != null && this.serverData.isRealm()) {
         this.minecraft.setScreen(new DisconnectedRealmsScreen(this.parent, local2_3_mce6bb86b1c097c23, arg0_mce6bb86b1c097c23.reason()));
      } else {
         this.minecraft.setScreen(new DisconnectedScreen(this.parent, local2_3_mce6bb86b1c097c23, arg0_mce6bb86b1c097c23));
      }
   }

   @Nullable
   private Component authenticateServer(String arg0_me4ef3ac59193faef) {
      try {
         this.getMinecraftSessionService()
            .joinServer(this.minecraft.getUser().getProfileId(), this.minecraft.getUser().getAccessToken(), arg0_me4ef3ac59193faef);
         return null;
      } catch (AuthenticationUnavailableException local2_3_me4ef3ac59193faef) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.serversUnavailable"));
      } catch (InvalidCredentialsException local2_5_me4ef3ac59193faef) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.invalidSession"));
      } catch (InsufficientPrivilegesException local2_7_me4ef3ac59193faef) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.insufficientPrivileges"));
      } catch (ForcedUsernameChangeException | UserBannedException local2_9_me4ef3ac59193faef) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.userBanned"));
      } catch (AuthenticationException local2_11_me4ef3ac59193faef) {
         return Component.translatable("disconnect.loginFailedInfo", local2_11_me4ef3ac59193faef.getMessage());
      }
   }

   @Override
   public void handleHello(ClientboundHelloPacket arg0_m9f663f47820d8b1f) {
      this.switchState(ClientHandshakePacketListenerImpl.State.AUTHORIZING);

      Cipher local2_5_m9f663f47820d8b1f;
      Cipher local3_6_m9f663f47820d8b1f;
      String local4_4_m9f663f47820d8b1f;
      ServerboundKeyPacket local5_8_m9f663f47820d8b1f;
      try {
         SecretKey local6_2_m9f663f47820d8b1f = Crypt.generateSecretKey();
         PublicKey local7_3_m9f663f47820d8b1f = arg0_m9f663f47820d8b1f.getPublicKey();
         local4_4_m9f663f47820d8b1f = new BigInteger(
               Crypt.digestData(arg0_m9f663f47820d8b1f.getServerId(), local7_3_m9f663f47820d8b1f, local6_2_m9f663f47820d8b1f)
            )
            .toString(16);
         local2_5_m9f663f47820d8b1f = Crypt.getCipher(2, local6_2_m9f663f47820d8b1f);
         local3_6_m9f663f47820d8b1f = Crypt.getCipher(1, local6_2_m9f663f47820d8b1f);
         byte[] local8_7_m9f663f47820d8b1f = arg0_m9f663f47820d8b1f.getChallenge();
         local5_8_m9f663f47820d8b1f = new ServerboundKeyPacket(local6_2_m9f663f47820d8b1f, local7_3_m9f663f47820d8b1f, local8_7_m9f663f47820d8b1f);
      } catch (Exception local6_10_m9f663f47820d8b1f) {
         throw new IllegalStateException("Protocol error", local6_10_m9f663f47820d8b1f);
      }

      if (arg0_m9f663f47820d8b1f.shouldAuthenticate()) {
         Util.ioPool().execute(() -> {
            Component local5_1_m79419bee885c1008 = this.authenticateServer(local4_4_m9f663f47820d8b1f);
            if (local5_1_m79419bee885c1008 != null) {
               if (this.serverData == null || !this.serverData.isLan()) {
                  this.connection.disconnect(local5_1_m79419bee885c1008);
                  return;
               }

               LOGGER.warn(local5_1_m79419bee885c1008.getString());
            }

            this.setEncryption(local5_8_m9f663f47820d8b1f, local2_5_m9f663f47820d8b1f, local3_6_m9f663f47820d8b1f);
         });
      } else {
         this.setEncryption(local5_8_m9f663f47820d8b1f, local2_5_m9f663f47820d8b1f, local3_6_m9f663f47820d8b1f);
      }
   }

   public ClientHandshakePacketListenerImpl(
      Connection arg0_m51dc4053a4c4c338,
      Minecraft arg1_m51dc4053a4c4c338,
      @Nullable ServerData arg2_m51dc4053a4c4c338,
      @Nullable Screen arg3_m51dc4053a4c4c338,
      boolean arg4_m51dc4053a4c4c338,
      @Nullable Duration arg5_m51dc4053a4c4c338,
      Consumer<Component> arg6_m51dc4053a4c4c338,
      @Nullable TransferState arg7_m51dc4053a4c4c338
   ) {
      this.connection = arg0_m51dc4053a4c4c338;
      this.minecraft = arg1_m51dc4053a4c4c338;
      this.serverData = arg2_m51dc4053a4c4c338;
      this.parent = arg3_m51dc4053a4c4c338;
      this.updateStatus = arg6_m51dc4053a4c4c338;
      this.newWorld = arg4_m51dc4053a4c4c338;
      this.worldLoadDuration = arg5_m51dc4053a4c4c338;
      this.cookies = arg7_m51dc4053a4c4c338 != null ? new HashMap<>(arg7_m51dc4053a4c4c338.cookies()) : new HashMap<>();
      this.wasTransferredTo = arg7_m51dc4053a4c4c338 != null;
   }

   @OnlyIn(Dist.CLIENT)
   enum State {
      CONNECTING(Component.translatable("connect.connecting"), Set.of()),
      AUTHORIZING(Component.translatable("connect.authorizing"), Set.of(CONNECTING)),
      ENCRYPTING(Component.translatable("connect.encrypting"), Set.of(AUTHORIZING)),
      JOINING(Component.translatable("connect.joining"), Set.of(ENCRYPTING, CONNECTING));

      final Component message;
      final Set<ClientHandshakePacketListenerImpl.State> fromStates;

      State(Component var3, Set<ClientHandshakePacketListenerImpl.State> var4) {
         this.message = var3;
         this.fromStates = var4;
      }
   }
}
