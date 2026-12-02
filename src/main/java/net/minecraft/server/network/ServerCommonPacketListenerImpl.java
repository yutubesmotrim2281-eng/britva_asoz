package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.util.profiling.Profiler;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public abstract class ServerCommonPacketListenerImpl implements ServerCommonPacketListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int LATENCY_CHECK_INTERVAL = 15000;
   private static final int CLOSED_LISTENER_TIMEOUT = 15000;
   private static final Component TIMEOUT_DISCONNECTION_MESSAGE = Component.translatable("disconnect.timeout");
   static final Component DISCONNECT_UNEXPECTED_QUERY = Component.translatable("multiplayer.disconnect.unexpected_query_response");
   protected final MinecraftServer server;
   protected final Connection connection;
   private final boolean transferred;
   private long keepAliveTime;
   private boolean keepAlivePending;
   private long keepAliveChallenge;
   private long closedListenerTime;
   private boolean closed = false;
   private int latency;
   private volatile boolean suspendFlushingOnServerThread = false;

   @net.minecraft.util.VisibleForDebug
   public GameProfile getOwner() {
      return this.playerProfile();
   }

   @Override
   public void handlePong(ServerboundPongPacket arg0_m04b832e26700392c) {
   }

   protected CommonListenerCookie createCookie(ClientInformation arg0_md90dc7f025f06e48) {
      return new CommonListenerCookie(this.playerProfile(), this.latency, arg0_md90dc7f025f06e48, this.transferred);
   }

   public void suspendFlushing() {
      this.suspendFlushingOnServerThread = true;
   }

   @Override
   public void handleCustomPayload(ServerboundCustomPayloadPacket arg0_m4c2eaa8f10e1cd7e) {
   }

   public void disconnect(DisconnectionDetails arg0_m6eb0b27a2c68d291) {
      this.connection
         .send(
            new ClientboundDisconnectPacket(arg0_m6eb0b27a2c68d291.reason()),
            PacketSendListener.thenRun(() -> this.connection.disconnect(arg0_m6eb0b27a2c68d291))
         );
      this.connection.setReadOnly();
      this.server.executeBlocking(this.connection::handleDisconnection);
   }

   private void close() {
      if (!this.closed) {
         this.closedListenerTime = Util.getMillis();
         this.closed = true;
      }
   }

   @Override
   public void onPacketError(Packet arg0_m1442cbfd6fba651a, Exception arg1_m1442cbfd6fba651a) throws ReportedException {
      ServerCommonPacketListener.super.onPacketError(arg0_m1442cbfd6fba651a, arg1_m1442cbfd6fba651a);
      this.server.reportPacketHandlingException(arg1_m1442cbfd6fba651a, arg0_m1442cbfd6fba651a.type());
   }

   @Override
   public void onDisconnect(DisconnectionDetails arg0_m5b5f4281705b0e47) {
      if (this.isSingleplayerOwner()) {
         LOGGER.info("Stopping singleplayer server as player logged out");
         this.server.halt(false);
      }
   }

   public int latency() {
      return this.latency;
   }

   protected boolean isSingleplayerOwner() {
      return this.server.isSingleplayerOwner(this.playerProfile());
   }

   private boolean checkIfClosed(long arg0_mda7c9d3801a66dc5) {
      if (this.closed) {
         if (arg0_mda7c9d3801a66dc5 - this.closedListenerTime >= 15000L) {
            this.disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
         }

         return false;
      } else {
         return true;
      }
   }

   public void disconnect(Component arg0_mca02ef9728887008) {
      this.disconnect(new DisconnectionDetails(arg0_mca02ef9728887008));
   }

   @Override
   public void handleResourcePackResponse(ServerboundResourcePackPacket arg0_m61572130bf541964) {
      PacketUtils.ensureRunningOnSameThread(arg0_m61572130bf541964, this, this.server);
      if (arg0_m61572130bf541964.action() == ServerboundResourcePackPacket.Action.DECLINED && this.server.isResourcePackRequired()) {
         LOGGER.info("Disconnecting {} due to resource pack {} rejection", this.playerProfile().getName(), arg0_m61572130bf541964.id());
         this.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
      }
   }

   public void resumeFlushing() {
      this.suspendFlushingOnServerThread = false;
      this.connection.flushChannel();
   }

   @Override
   public void handleCookieResponse(ServerboundCookieResponsePacket arg0_mf8f1dc9a74c3a059) {
      this.disconnect(DISCONNECT_UNEXPECTED_QUERY);
   }

   @Override
   public void handleKeepAlive(ServerboundKeepAlivePacket arg0_m49991bc580d3711c) {
      if (this.keepAlivePending && arg0_m49991bc580d3711c.getId() == this.keepAliveChallenge) {
         int local2_1_m49991bc580d3711c = (int)(Util.getMillis() - this.keepAliveTime);
         this.latency = (this.latency * 3 + local2_1_m49991bc580d3711c) / 4;
         this.keepAlivePending = false;
      } else if (!this.isSingleplayerOwner()) {
         this.disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
      }
   }

   public void send(Packet<?> arg0_m50b37c6dc10cdf85, @Nullable PacketSendListener arg1_m50b37c6dc10cdf85) {
      if (arg0_m50b37c6dc10cdf85.isTerminal()) {
         this.close();
      }

      boolean local3_5_m50b37c6dc10cdf85 = !this.suspendFlushingOnServerThread || !this.server.isSameThread();

      try {
         this.connection.send(arg0_m50b37c6dc10cdf85, arg1_m50b37c6dc10cdf85, local3_5_m50b37c6dc10cdf85);
      } catch (Throwable local4_8_m50b37c6dc10cdf85) {
         CrashReport local5_9_m50b37c6dc10cdf85 = CrashReport.forThrowable(local4_8_m50b37c6dc10cdf85, "Sending packet");
         CrashReportCategory local6_10_m50b37c6dc10cdf85 = local5_9_m50b37c6dc10cdf85.addCategory("Packet being sent");
         local6_10_m50b37c6dc10cdf85.setDetail("Packet class", () -> arg0_m50b37c6dc10cdf85.getClass().getCanonicalName());
         throw new ReportedException(local5_9_m50b37c6dc10cdf85);
      }
   }

   protected abstract GameProfile playerProfile();

   public ServerCommonPacketListenerImpl(MinecraftServer arg0_m833342ed7dd2dd45, Connection arg1_m833342ed7dd2dd45, CommonListenerCookie arg2_m833342ed7dd2dd45) {
      this.server = arg0_m833342ed7dd2dd45;
      this.connection = arg1_m833342ed7dd2dd45;
      this.keepAliveTime = Util.getMillis();
      this.latency = arg2_m833342ed7dd2dd45.latency();
      this.transferred = arg2_m833342ed7dd2dd45.transferred();
   }

   public void send(Packet<?> arg0_m19b6e9f9eeb32142) {
      this.send(arg0_m19b6e9f9eeb32142, null);
   }

   protected void keepConnectionAlive() {
      Profiler.get().push("keepAlive");
      long local1_1_m7735de16e6d686f2 = Util.getMillis();
      if (!this.isSingleplayerOwner() && local1_1_m7735de16e6d686f2 - this.keepAliveTime >= 15000L) {
         if (this.keepAlivePending) {
            this.disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
         } else if (this.checkIfClosed(local1_1_m7735de16e6d686f2)) {
            this.keepAlivePending = true;
            this.keepAliveTime = local1_1_m7735de16e6d686f2;
            this.keepAliveChallenge = local1_1_m7735de16e6d686f2;
            this.send(new ClientboundKeepAlivePacket(this.keepAliveChallenge));
         }
      }

      Profiler.get().pop();
   }
}
