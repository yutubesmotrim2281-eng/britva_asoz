package net.minecraft.client.multiplayer;

import britva.client.bot.BotSessionManager;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.ClientTraceLog;
import sg.SimulatedEntityPacketFilter;
import sg.SessionResourcePackState;
import sg.ServerBrowserScreen;

@OnlyIn(Dist.CLIENT)
public abstract class ClientCommonPacketListenerImpl implements ClientCommonPacketListener {
   private static final Component GENERIC_DISCONNECT_MESSAGE = Component.translatable("disconnect.lost");
   private static final Logger LOGGER = LogUtils.getLogger();
   protected final Minecraft minecraft;
   protected final Connection connection;
   @Nullable
   protected final ServerData serverData;
   @Nullable
   protected String serverBrand;
   protected final WorldSessionTelemetryManager telemetryManager;
   @Nullable
   protected final Screen postDisconnectScreen;
   protected boolean isTransferring;
   private final List<ClientCommonPacketListenerImpl.DeferredPacket> deferredPackets = new ArrayList<>();
   protected final Map<ResourceLocation, byte[]> serverCookies;
   protected Map<String, String> customReportDetails;
   protected ServerLinks serverLinks;

   private Optional<Path> storeDisconnectionReport(@Nullable Packet arg0_m532028722ef66148, Throwable arg1_m532028722ef66148) {
      CrashReport local3_1_m532028722ef66148 = CrashReport.forThrowable(arg1_m532028722ef66148, "Packet handling error");
      PacketUtils.fillCrashReport(local3_1_m532028722ef66148, this, arg0_m532028722ef66148);
      Path local4_2_m532028722ef66148 = this.minecraft.gameDirectory.toPath().resolve("debug");
      Path local5_3_m532028722ef66148 = local4_2_m532028722ef66148.resolve("disconnect-" + Util.getFilenameFormattedDateTime() + "-client.txt");
      Optional<ServerLinks.Entry> local6_4_m532028722ef66148 = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT);
      List<String> local7_5_m532028722ef66148 = local6_4_m532028722ef66148.<List<String>>map(
            arg0_m3cdef9dbad422ce8 -> List.of("Server bug reporting link: " + arg0_m3cdef9dbad422ce8.link())
         )
         .orElse(List.of());
      return local3_1_m532028722ef66148.saveToFile(local5_3_m532028722ef66148, ReportType.NETWORK_PROTOCOL_ERROR, local7_5_m532028722ef66148)
         ? Optional.of(local5_3_m532028722ef66148)
         : Optional.empty();
   }

   @Override
   public void handleStoreCookie(ClientboundStoreCookiePacket arg0_m81e5f62716bcdb39) {
      PacketUtils.ensureRunningOnSameThread(arg0_m81e5f62716bcdb39, this, this.minecraft);
      this.serverCookies.put(arg0_m81e5f62716bcdb39.key(), arg0_m81e5f62716bcdb39.payload());
   }

   protected abstract void handleCustomPayload(CustomPacketPayload var1);

   @Override
   public void handleResourcePackPush(ClientboundResourcePackPushPacket arg0_meaf846f203b21b9e) {
      PacketUtils.ensureRunningOnSameThread(arg0_meaf846f203b21b9e, this, this.minecraft);
      UUID local2_1_meaf846f203b21b9e = arg0_meaf846f203b21b9e.id();
      if (BotSessionManager.getInstance().hasMultipleSessions()) {
         BotSessionManager local3_2_meaf846f203b21b9e = BotSessionManager.getInstance();
         if (!BotSessionManager.hasServerResourcePack() && !local3_2_meaf846f203b21b9e.isResourcePackDownloadRecent()) {
            ServerData local4_5_meaf846f203b21b9e = this.minecraft.getCurrentServer();
            if (local4_5_meaf846f203b21b9e != null && local4_5_meaf846f203b21b9e.getResourcePackStatus() == ServerData.ServerPackStatus.ENABLED) {
               URL local5_8_meaf846f203b21b9e = parseResourcePackUrl(arg0_meaf846f203b21b9e.url());
               if (local5_8_meaf846f203b21b9e == null) {
                  this.connection.send(new ServerboundResourcePackPacket(local2_1_meaf846f203b21b9e, ServerboundResourcePackPacket.Action.INVALID_URL));
               } else {
                  local3_2_meaf846f203b21b9e.markResourcePackDownloadStarted();
                  sg.ClientTraceLog.log("resourcePack", "пака в клиенте нет — грузим этой сессией");
                  sg.SessionResourcePackState.setAccepted(true);
                  this.minecraft.getDownloadedPackSource().britvaReportTo(this.connection);
                  this.minecraft.getDownloadedPackSource().pushPack(local2_1_meaf846f203b21b9e, local5_8_meaf846f203b21b9e, arg0_meaf846f203b21b9e.hash());
               }
            } else {
               sg.ClientTraceLog.log("resourcePack", "пак не разрешён в настройках сервера — отказ, грузить не будем");
               sg.SessionResourcePackState.setAccepted(false);
               this.connection.send(new ServerboundResourcePackPacket(local2_1_meaf846f203b21b9e, ServerboundResourcePackPacket.Action.DECLINED));
            }
         } else {
            sg.ClientTraceLog.log("resourcePack", "пак уже в клиенте — подтверждаем без перезагрузки ресурсов");
            sg.SessionResourcePackState.setAccepted(true);
            this.connection.send(new ServerboundResourcePackPacket(local2_1_meaf846f203b21b9e, ServerboundResourcePackPacket.Action.ACCEPTED));
            this.connection.send(new ServerboundResourcePackPacket(local2_1_meaf846f203b21b9e, ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED));
         }
      } else {
         sg.ClientTraceLog.log("resourcePack", "обычная игра — ПЕРЕЗАГРУЗКА РЕСУРСОВ");
         URL local3_11_meaf846f203b21b9e = parseResourcePackUrl(arg0_meaf846f203b21b9e.url());
         if (local3_11_meaf846f203b21b9e == null) {
            this.connection.send(new ServerboundResourcePackPacket(local2_1_meaf846f203b21b9e, ServerboundResourcePackPacket.Action.INVALID_URL));
         } else {
            String local4_13_meaf846f203b21b9e = arg0_meaf846f203b21b9e.hash();
            boolean local5_14_meaf846f203b21b9e = arg0_meaf846f203b21b9e.required();
            ServerData.ServerPackStatus local6_17_meaf846f203b21b9e = this.serverData != null
               ? this.serverData.getResourcePackStatus()
               : ServerData.ServerPackStatus.PROMPT;
            if (local6_17_meaf846f203b21b9e == ServerData.ServerPackStatus.PROMPT
               || local5_14_meaf846f203b21b9e && local6_17_meaf846f203b21b9e == ServerData.ServerPackStatus.DISABLED) {
               this.minecraft
                  .setScreen(
                     this.addOrUpdatePackPrompt(
                        local2_1_meaf846f203b21b9e,
                        local3_11_meaf846f203b21b9e,
                        local4_13_meaf846f203b21b9e,
                        local5_14_meaf846f203b21b9e,
                        arg0_meaf846f203b21b9e.prompt().orElse(null)
                     )
                  );
            } else {
               this.minecraft.getDownloadedPackSource().pushPack(local2_1_meaf846f203b21b9e, local3_11_meaf846f203b21b9e, local4_13_meaf846f203b21b9e);
            }
         }
      }
   }

   @Override
   public void handleRequestCookie(ClientboundCookieRequestPacket arg0_m67dde2200088f92e) {
      PacketUtils.ensureRunningOnSameThread(arg0_m67dde2200088f92e, this, this.minecraft);
      this.connection.send(new ServerboundCookieResponsePacket(arg0_m67dde2200088f92e.key(), this.serverCookies.get(arg0_m67dde2200088f92e.key())));
   }

   static Component preparePackPrompt(Component arg0_me4d71933a30b2700, @Nullable Component arg1_me4d71933a30b2700) {
      return arg1_me4d71933a30b2700 == null
         ? arg0_me4d71933a30b2700
         : Component.translatable("multiplayer.texturePrompt.serverPrompt", arg0_me4d71933a30b2700, arg1_me4d71933a30b2700);
   }

   @Override
   public void handleServerLinks(ClientboundServerLinksPacket arg0_m8587795207033cf2) {
      PacketUtils.ensureRunningOnSameThread(arg0_m8587795207033cf2, this, this.minecraft);
      List<ServerLinks.UntrustedEntry> local2_1_m8587795207033cf2 = arg0_m8587795207033cf2.links();
      Builder<ServerLinks.Entry> local3_2_m8587795207033cf2 = ImmutableList.builderWithExpectedSize(local2_1_m8587795207033cf2.size());

      for (ServerLinks.UntrustedEntry local5_4_m8587795207033cf2 : local2_1_m8587795207033cf2) {
         try {
            URI local6_5_m8587795207033cf2 = Util.parseAndValidateUntrustedUri(local5_4_m8587795207033cf2.link());
            local3_2_m8587795207033cf2.add(new ServerLinks.Entry(local5_4_m8587795207033cf2.type(), local6_5_m8587795207033cf2));
         } catch (Exception local6_8_m8587795207033cf2) {
            LOGGER.warn(
               "Received invalid link for type {}:{}", local5_4_m8587795207033cf2.type(), local5_4_m8587795207033cf2.link(), local6_8_m8587795207033cf2
            );
         }
      }

      this.serverLinks = new ServerLinks(local3_2_m8587795207033cf2.build());
   }

   @Override
   public void onDisconnect(DisconnectionDetails arg0_md223ea15ab763c7f) {
      if (BotSessionManager.getInstance().handleBackgroundDisconnect(this, arg0_md223ea15ab763c7f)) {
         LOGGER.warn("Background session disconnected: {}", arg0_md223ea15ab763c7f.reason().getString());
      } else {
         this.telemetryManager.onDisconnect();
         if (this.minecraft.level == null && this.minecraft.player == null && this.inMenu()) {
            LOGGER.warn("Disconnected after we already left ({}) — menu screen kept", arg0_md223ea15ab763c7f.reason().getString());
         } else {
            this.minecraft.disconnect(this.createDisconnectScreen(arg0_md223ea15ab763c7f), this.isTransferring);
            LOGGER.warn("Client disconnected with reason: {}", arg0_md223ea15ab763c7f.reason().getString());
         }
      }
   }

   @Override
   public void handleKeepAlive(ClientboundKeepAlivePacket arg0_m1185d0fb8334ebe8) {
      this.sendWhen(new ServerboundKeepAlivePacket(arg0_m1185d0fb8334ebe8.getId()), () -> !RenderSystem.isFrozenAtPollEvents(), Duration.ofMinutes(1L));
   }

   @Nullable
   public String serverBrand() {
      return this.serverBrand;
   }

   @Override
   public void onPacketError(Packet arg0_m5e5f0b6e568cd075, Exception arg1_m5e5f0b6e568cd075) {
      LOGGER.error("Failed to handle packet {}, disconnecting", arg0_m5e5f0b6e568cd075, arg1_m5e5f0b6e568cd075);
      Optional<Path> local3_1_m5e5f0b6e568cd075 = this.storeDisconnectionReport(arg0_m5e5f0b6e568cd075, arg1_m5e5f0b6e568cd075);
      Optional<URI> local4_2_m5e5f0b6e568cd075 = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map(ServerLinks.Entry::link);
      this.connection
         .disconnect(new DisconnectionDetails(Component.translatable("disconnect.packetError"), local3_1_m5e5f0b6e568cd075, local4_2_m5e5f0b6e568cd075));
   }

   public void send(Packet<?> arg0_m6f16151c99cfd0fc) {
      LocalPlayer local2_1_m6f16151c99cfd0fc = this.minecraft.player;
      if (local2_1_m6f16151c99cfd0fc == null
         || local2_1_m6f16151c99cfd0fc.connection != this
         || !sg.SimulatedEntityPacketFilter.shouldSuppress(local2_1_m6f16151c99cfd0fc, arg0_m6f16151c99cfd0fc)) {
         this.connection.send(arg0_m6f16151c99cfd0fc);
      }
   }

   private boolean inMenu() {
      Screen local1_1_m83cab4834091f702 = this.minecraft.screen;
      return local1_1_m83cab4834091f702 == null
         || local1_1_m83cab4834091f702 instanceof TitleScreen
         || local1_1_m83cab4834091f702 instanceof DisconnectedScreen
         || local1_1_m83cab4834091f702 instanceof sg.ServerBrowserScreen
         || local1_1_m83cab4834091f702 instanceof JoinMultiplayerScreen;
   }

   @Override
   public void handleDisconnect(ClientboundDisconnectPacket arg0_m727fa4575bbebe4b) {
      this.connection.disconnect(arg0_m727fa4575bbebe4b.reason());
   }

   @Override
   public void handlePing(ClientboundPingPacket arg0_mbffb34ae97bb99ae) {
      PacketUtils.ensureRunningOnSameThread(arg0_mbffb34ae97bb99ae, this, this.minecraft);
      this.send(new ServerboundPongPacket(arg0_mbffb34ae97bb99ae.getId()));
   }

   protected ClientCommonPacketListenerImpl(Minecraft arg0_mb36a3fc126b3bbf5, Connection arg1_mb36a3fc126b3bbf5, CommonListenerCookie arg2_mb36a3fc126b3bbf5) {
      this.minecraft = arg0_mb36a3fc126b3bbf5;
      this.connection = arg1_mb36a3fc126b3bbf5;
      this.serverData = arg2_mb36a3fc126b3bbf5.serverData();
      this.serverBrand = arg2_mb36a3fc126b3bbf5.serverBrand();
      this.telemetryManager = arg2_mb36a3fc126b3bbf5.telemetryManager();
      this.postDisconnectScreen = arg2_mb36a3fc126b3bbf5.postDisconnectScreen();
      this.serverCookies = arg2_mb36a3fc126b3bbf5.serverCookies();
      this.customReportDetails = arg2_mb36a3fc126b3bbf5.customReportDetails();
      this.serverLinks = arg2_mb36a3fc126b3bbf5.serverLinks();
   }

   public void sendPacketWithoutEvent(Packet<?> arg0_m067f9e1d5b06554c) {
      this.connection.sendPacketWithoutEvent(arg0_m067f9e1d5b06554c);
   }

   private void sendWhen(
      Packet<? extends ServerboundPacketListener> arg0_m32878a93914aead0, BooleanSupplier arg1_m32878a93914aead0, Duration arg2_m32878a93914aead0
   ) {
      if (arg1_m32878a93914aead0.getAsBoolean()) {
         this.send(arg0_m32878a93914aead0);
      } else {
         this.deferredPackets
            .add(
               new ClientCommonPacketListenerImpl.DeferredPacket(
                  arg0_m32878a93914aead0, arg1_m32878a93914aead0, Util.getMillis() + arg2_m32878a93914aead0.toMillis()
               )
            );
      }
   }

   @Override
   public void handleCustomReportDetails(ClientboundCustomReportDetailsPacket arg0_mfdfa4c25325478c2) {
      PacketUtils.ensureRunningOnSameThread(arg0_mfdfa4c25325478c2, this, this.minecraft);
      this.customReportDetails = arg0_mfdfa4c25325478c2.details();
   }

   private Screen addOrUpdatePackPrompt(
      UUID arg0_ma1c982a6f78d620b,
      URL arg1_ma1c982a6f78d620b,
      String arg2_ma1c982a6f78d620b,
      boolean arg3_ma1c982a6f78d620b,
      @Nullable Component arg4_ma1c982a6f78d620b
   ) {
      Screen local6_1_ma1c982a6f78d620b = this.minecraft.screen;
      return local6_1_ma1c982a6f78d620b instanceof ClientCommonPacketListenerImpl.PackConfirmScreen local7_2_ma1c982a6f78d620b
         ? local7_2_ma1c982a6f78d620b.update(
            this.minecraft, arg0_ma1c982a6f78d620b, arg1_ma1c982a6f78d620b, arg2_ma1c982a6f78d620b, arg3_ma1c982a6f78d620b, arg4_ma1c982a6f78d620b
         )
         : new ClientCommonPacketListenerImpl.PackConfirmScreen(
            this.minecraft,
            local6_1_ma1c982a6f78d620b,
            List.of(new ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest(arg0_ma1c982a6f78d620b, arg1_ma1c982a6f78d620b, arg2_ma1c982a6f78d620b)),
            arg3_ma1c982a6f78d620b,
            arg4_ma1c982a6f78d620b
         );
   }

   protected Screen createDisconnectScreen(DisconnectionDetails arg0_m4c99d6167d135d11) {
      Screen local2_1_m4c99d6167d135d11 = this.postDisconnectScreen;
      if (local2_1_m4c99d6167d135d11 == null) {
         local2_1_m4c99d6167d135d11 = this.connection.isMemoryConnection() ? new TitleScreen() : new sg.ServerBrowserScreen(new TitleScreen());
      }

      return this.serverData != null && this.serverData.isRealm()
         ? new DisconnectedRealmsScreen(local2_1_m4c99d6167d135d11, GENERIC_DISCONNECT_MESSAGE, arg0_m4c99d6167d135d11.reason())
         : new DisconnectedScreen(local2_1_m4c99d6167d135d11, GENERIC_DISCONNECT_MESSAGE, arg0_m4c99d6167d135d11);
   }

   public Connection britvaConnection() {
      return this.connection;
   }

   protected void sendDeferredPackets() {
      Iterator<ClientCommonPacketListenerImpl.DeferredPacket> local1_1_mac08cb1e0b8b2358 = this.deferredPackets.iterator();

      while (local1_1_mac08cb1e0b8b2358.hasNext()) {
         ClientCommonPacketListenerImpl.DeferredPacket local2_2_mac08cb1e0b8b2358 = local1_1_mac08cb1e0b8b2358.next();
         if (local2_2_mac08cb1e0b8b2358.sendCondition().getAsBoolean()) {
            this.send(local2_2_mac08cb1e0b8b2358.packet);
            local1_1_mac08cb1e0b8b2358.remove();
         } else if (local2_2_mac08cb1e0b8b2358.expirationTime() <= Util.getMillis()) {
            local1_1_mac08cb1e0b8b2358.remove();
         }
      }
   }

   @Nullable
   private static URL parseResourcePackUrl(String arg0_mca6ecd4949a16cbf) {
      try {
         URL local1_1_mca6ecd4949a16cbf = new URL(arg0_mca6ecd4949a16cbf);
         String local2_2_mca6ecd4949a16cbf = local1_1_mca6ecd4949a16cbf.getProtocol();
         return !"http".equals(local2_2_mca6ecd4949a16cbf) && !"https".equals(local2_2_mca6ecd4949a16cbf) ? null : local1_1_mca6ecd4949a16cbf;
      } catch (MalformedURLException local1_6_mca6ecd4949a16cbf) {
         return null;
      }
   }

   @Override
   public DisconnectionDetails createDisconnectionInfo(Component arg0_m179297606a54d7c0, Throwable arg1_m179297606a54d7c0) {
      Optional<Path> local3_1_m179297606a54d7c0 = this.storeDisconnectionReport(null, arg1_m179297606a54d7c0);
      Optional<URI> local4_2_m179297606a54d7c0 = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map(ServerLinks.Entry::link);
      return new DisconnectionDetails(arg0_m179297606a54d7c0, local3_1_m179297606a54d7c0, local4_2_m179297606a54d7c0);
   }

   @Override
   public boolean shouldHandleMessage(Packet<?> arg0_m3b4d9895229b58b6) {
      return ClientCommonPacketListener.super.shouldHandleMessage(arg0_m3b4d9895229b58b6)
         ? true
         : this.isTransferring
            && (arg0_m3b4d9895229b58b6 instanceof ClientboundStoreCookiePacket || arg0_m3b4d9895229b58b6 instanceof ClientboundTransferPacket);
   }

   @Override
   public void handleTransfer(ClientboundTransferPacket arg0_m08119758ac92ba3d) {
      this.isTransferring = true;
      PacketUtils.ensureRunningOnSameThread(arg0_m08119758ac92ba3d, this, this.minecraft);
      if (this.serverData == null) {
         throw new IllegalStateException("Cannot transfer to server from singleplayer");
      }

      this.connection.disconnect(Component.translatable("disconnect.transfer"));
      this.connection.setReadOnly();
      this.connection.handleDisconnection();
      ServerAddress local2_2_m08119758ac92ba3d = new ServerAddress(arg0_m08119758ac92ba3d.host(), arg0_m08119758ac92ba3d.port());
      ConnectScreen.startConnecting(
         Objects.requireNonNullElseGet(this.postDisconnectScreen, TitleScreen::new),
         this.minecraft,
         local2_2_m08119758ac92ba3d,
         this.serverData,
         false,
         new TransferState(this.serverCookies)
      );
   }

   @Override
   public void fillListenerSpecificCrashDetails(CrashReport arg0_m99a8d1f983d87b71, CrashReportCategory arg1_m99a8d1f983d87b71) {
      arg1_m99a8d1f983d87b71.setDetail("Is Local", () -> String.valueOf(this.connection.isMemoryConnection()));
      arg1_m99a8d1f983d87b71.setDetail("Server type", () -> this.serverData != null ? this.serverData.type().toString() : "<none>");
      arg1_m99a8d1f983d87b71.setDetail("Server brand", () -> this.serverBrand);
      if (!this.customReportDetails.isEmpty()) {
         CrashReportCategory local3_1_m99a8d1f983d87b71 = arg0_m99a8d1f983d87b71.addCategory("Custom Server Details");
         this.customReportDetails.forEach(local3_1_m99a8d1f983d87b71::setDetail);
      }
   }

   @Override
   public void handleCustomPayload(ClientboundCustomPayloadPacket arg0_m3e82c2e9e5579649) {
      CustomPacketPayload local2_1_m3e82c2e9e5579649 = arg0_m3e82c2e9e5579649.payload();
      if (!(local2_1_m3e82c2e9e5579649 instanceof DiscardedPayload)) {
         PacketUtils.ensureRunningOnSameThread(arg0_m3e82c2e9e5579649, this, this.minecraft);
         if (local2_1_m3e82c2e9e5579649 instanceof BrandPayload local3_2_m3e82c2e9e5579649) {
            this.serverBrand = local3_2_m3e82c2e9e5579649.brand();
            this.telemetryManager.onServerBrandReceived(local3_2_m3e82c2e9e5579649.brand());
         } else {
            this.handleCustomPayload(local2_1_m3e82c2e9e5579649);
         }
      }
   }

   @Override
   public void handleResourcePackPop(ClientboundResourcePackPopPacket arg0_m97d5f83a974af378) {
      PacketUtils.ensureRunningOnSameThread(arg0_m97d5f83a974af378, this, this.minecraft);
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         arg0_m97d5f83a974af378.id()
            .ifPresentOrElse(
               arg0_mcd6fd698c10adca4 -> this.minecraft.getDownloadedPackSource().popPack(arg0_mcd6fd698c10adca4),
               () -> this.minecraft.getDownloadedPackSource().popAll()
            );
      }
   }

   @OnlyIn(Dist.CLIENT)
   record DeferredPacket(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier sendCondition, long expirationTime) {
   }

   @OnlyIn(Dist.CLIENT)
   class PackConfirmScreen extends ConfirmScreen {
      private final List<ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest> requests;
      @Nullable
      private final Screen parentScreen;

      PackConfirmScreen(
         Minecraft arg1_m07f9f9f92f1e6923,
         @Nullable Screen arg2_m07f9f9f92f1e6923,
         List<ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest> arg3_m07f9f9f92f1e6923,
         boolean arg4_m07f9f9f92f1e6923,
         @Nullable Component arg5_m07f9f9f92f1e6923
      ) {
         super(
            arg5_m13567efe2b757046 -> {
               arg1_m07f9f9f92f1e6923.setScreen(arg2_m07f9f9f92f1e6923);
               DownloadedPackSource local6_1_m13567efe2b757046 = arg1_m07f9f9f92f1e6923.getDownloadedPackSource();
               if (arg5_m13567efe2b757046) {
                  if (ClientCommonPacketListenerImpl.this.serverData != null) {
                     ClientCommonPacketListenerImpl.this.serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
                  }

                  local6_1_m13567efe2b757046.allowServerPacks();
               } else {
                  local6_1_m13567efe2b757046.rejectServerPacks();
                  if (arg4_m07f9f9f92f1e6923) {
                     ClientCommonPacketListenerImpl.this.connection.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
                  } else if (ClientCommonPacketListenerImpl.this.serverData != null) {
                     ClientCommonPacketListenerImpl.this.serverData.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
                  }
               }

               for (ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest local8_7_m13567efe2b757046 : arg3_m07f9f9f92f1e6923) {
                  local6_1_m13567efe2b757046.pushPack(local8_7_m13567efe2b757046.id, local8_7_m13567efe2b757046.url, local8_7_m13567efe2b757046.hash);
               }

               if (ClientCommonPacketListenerImpl.this.serverData != null) {
                  ServerList.saveSingleServer(ClientCommonPacketListenerImpl.this.serverData);
               }
            },
            arg4_m07f9f9f92f1e6923
               ? Component.translatable("multiplayer.requiredTexturePrompt.line1")
               : Component.translatable("multiplayer.texturePrompt.line1"),
            ClientCommonPacketListenerImpl.preparePackPrompt(
               arg4_m07f9f9f92f1e6923
                  ? Component.translatable("multiplayer.requiredTexturePrompt.line2").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD)
                  : Component.translatable("multiplayer.texturePrompt.line2"),
               arg5_m07f9f9f92f1e6923
            ),
            arg4_m07f9f9f92f1e6923 ? CommonComponents.GUI_PROCEED : CommonComponents.GUI_YES,
            arg4_m07f9f9f92f1e6923 ? CommonComponents.GUI_DISCONNECT : CommonComponents.GUI_NO
         );
         this.requests = arg3_m07f9f9f92f1e6923;
         this.parentScreen = arg2_m07f9f9f92f1e6923;
      }

      public ClientCommonPacketListenerImpl.PackConfirmScreen update(
         Minecraft arg0_m557bc65882b045cc,
         UUID arg1_m557bc65882b045cc,
         URL arg2_m557bc65882b045cc,
         String arg3_m557bc65882b045cc,
         boolean arg4_m557bc65882b045cc,
         @Nullable Component arg5_m557bc65882b045cc
      ) {
         List<ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest> local7_1_m557bc65882b045cc = ImmutableList.<ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest>builderWithExpectedSize(
               this.requests.size() + 1
            )
            .addAll(this.requests)
            .add(new ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest(arg1_m557bc65882b045cc, arg2_m557bc65882b045cc, arg3_m557bc65882b045cc))
            .build();
         return ClientCommonPacketListenerImpl.this.new PackConfirmScreen(
            arg0_m557bc65882b045cc, this.parentScreen, local7_1_m557bc65882b045cc, arg4_m557bc65882b045cc, arg5_m557bc65882b045cc
         );
      }

      @OnlyIn(Dist.CLIENT)
      record PendingRequest(UUID id, URL url, String hash) {
      }
   }
}
