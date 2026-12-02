package net.minecraft.client.gui.screens;

import com.mojang.logging.LogUtils;
import io.netty.channel.ChannelFuture;
import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.client.quickplay.QuickPlay;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.LoadingScreenRenderer;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.DefaultUncaughtExceptionHandler;

@OnlyIn(Dist.CLIENT)
public class ConnectScreen extends Screen {
   private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
   static final Logger LOGGER = LogUtils.getLogger();
   private static final long NARRATION_DELAY_MS = 2000L;
   public static final Component ABORT_CONNECTION = Component.translatable("connect.aborted");
   public static final Component UNKNOWN_HOST_MESSAGE = Component.translatable("disconnect.genericReason", Component.translatable("disconnect.unknownHost"));
   @Nullable
   volatile Connection connection;
   @Nullable
   ChannelFuture channelFuture;
   volatile boolean aborted;
   final Screen parent;
   private Component status = Component.translatable("connect.connecting");
   private long lastNarration = -1L;
   final Component connectFailedTitle;

   @Override
   public void render(GuiGraphics arg0_md3b2377e964cacef, int arg1_md3b2377e964cacef, int arg2_md3b2377e964cacef, float arg3_md3b2377e964cacef) {
      sg.LoadingScreenRenderer.renderProgress(
         arg0_md3b2377e964cacef, this.width, this.height, "Подключение", sg.LoadingScreenRenderer.statusLabel(this.status), -1.0F
      );
      super.render(arg0_md3b2377e964cacef, arg1_md3b2377e964cacef, arg2_md3b2377e964cacef, arg3_md3b2377e964cacef);
      long local5_1_md3b2377e964cacef = Util.getMillis();
      if (local5_1_md3b2377e964cacef - this.lastNarration > 2000L) {
         this.lastNarration = local5_1_md3b2377e964cacef;
         this.minecraft.getNarrator().sayNow(Component.translatable("narrator.joining"));
      }

      arg0_md3b2377e964cacef.drawCenteredString(this.font, this.status, this.width / 2, this.height / 2 - 50, 16777215);
   }

   private void connect(
      final Minecraft arg0_m09b5062f27bfd23c,
      final ServerAddress arg1_m09b5062f27bfd23c,
      final ServerData arg2_m09b5062f27bfd23c,
      @Nullable final TransferState arg3_m09b5062f27bfd23c
   ) {
      LOGGER.info("Connecting to {}, {}", arg1_m09b5062f27bfd23c.getHost(), arg1_m09b5062f27bfd23c.getPort());
      Thread local5_1_m09b5062f27bfd23c = new Thread("Server Connector #" + UNIQUE_THREAD_ID.incrementAndGet()) {
         private static ServerPackManager.PackPromptStatus convertPackStatus(ServerData.ServerPackStatus var0) {
            return switch (var0) {
               case ENABLED -> ServerPackManager.PackPromptStatus.ALLOWED;
               case DISABLED -> ServerPackManager.PackPromptStatus.DECLINED;
               case PROMPT -> ServerPackManager.PackPromptStatus.PENDING;
            };
         }

         @Override
         public void run() {
            InetSocketAddress var1 = null;

            try {
               if (ConnectScreen.this.aborted) {
                  return;
               }

               java.util.Optional<java.net.InetSocketAddress> var2 = ServerNameResolver.DEFAULT.resolveAddress(arg1_m09b5062f27bfd23c).map(ResolvedServerAddress::asInetSocketAddress);
               if (ConnectScreen.this.aborted) {
                  return;
               }

               if (var2.isEmpty()) {
                  arg0_m09b5062f27bfd23c.execute(
                     () -> arg0_m09b5062f27bfd23c.setScreen(
                        new DisconnectedScreen(ConnectScreen.this.parent, ConnectScreen.this.connectFailedTitle, ConnectScreen.UNKNOWN_HOST_MESSAGE)
                     )
                  );
                  return;
               }

               var1 = (InetSocketAddress)var2.get();
               Connection var10;
               synchronized (ConnectScreen.this) {
                  if (ConnectScreen.this.aborted) {
                     return;
                  }

                  var10 = new Connection(PacketFlow.CLIENTBOUND);
                  var10.setBandwidthLogger(arg0_m09b5062f27bfd23c.getDebugOverlay().getBandwidthLogger());
                  ConnectScreen.this.channelFuture = Connection.connect(var1, arg0_m09b5062f27bfd23c.options.useNativeTransport(), var10);
               }

               ConnectScreen.this.channelFuture.syncUninterruptibly();
               synchronized (ConnectScreen.this) {
                  if (ConnectScreen.this.aborted) {
                     var10.disconnect(ConnectScreen.ABORT_CONNECTION);
                     return;
                  }

                  ConnectScreen.this.connection = var10;
                  arg0_m09b5062f27bfd23c.getDownloadedPackSource()
                     .configureForServerControl(var10, convertPackStatus(arg2_m09b5062f27bfd23c.getResourcePackStatus()));
               }

               ConnectScreen.this.connection
                  .initiateServerboundPlayConnection(
                     var1.getHostName(),
                     var1.getPort(),
                     net.minecraft.network.protocol.login.LoginProtocols.SERVERBOUND,
                     net.minecraft.network.protocol.login.LoginProtocols.CLIENTBOUND,
                     new ClientHandshakePacketListenerImpl(
                        ConnectScreen.this.connection,
                        arg0_m09b5062f27bfd23c,
                        arg2_m09b5062f27bfd23c,
                        ConnectScreen.this.parent,
                        false,
                        null,
                        ConnectScreen.this::updateStatus,
                        arg3_m09b5062f27bfd23c
                     ),
                     arg3_m09b5062f27bfd23c != null
                  );
               ConnectScreen.this.connection
                  .send(new ServerboundHelloPacket(arg0_m09b5062f27bfd23c.getUser().getName(), arg0_m09b5062f27bfd23c.getUser().getProfileId()));
            } catch (Exception var9) {
               if (ConnectScreen.this.aborted) {
                  return;
               }

               Exception var3;
               if (var9.getCause() instanceof Exception var4) {
                  var3 = var4;
               } else {
                  var3 = var9;
               }

               ConnectScreen.LOGGER.error("Couldn't connect to server", var9);
               String var11 = var1 == null
                  ? var3.getMessage()
                  : var3.getMessage().replaceAll(var1.getHostName() + ":" + var1.getPort(), "").replaceAll(var1.toString(), "");
               arg0_m09b5062f27bfd23c.execute(
                  () -> arg0_m09b5062f27bfd23c.setScreen(
                     new DisconnectedScreen(
                        ConnectScreen.this.parent, ConnectScreen.this.connectFailedTitle, Component.translatable("disconnect.genericReason", var11)
                     )
                  )
               );
            }
         }
      };
      local5_1_m09b5062f27bfd23c.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER));
      local5_1_m09b5062f27bfd23c.start();
   }

   private ConnectScreen(Screen arg0_m6b2e8afe14feee76, Component arg1_m6b2e8afe14feee76) {
      super(GameNarrator.NO_TITLE);
      this.parent = arg0_m6b2e8afe14feee76;
      this.connectFailedTitle = arg1_m6b2e8afe14feee76;
   }

   private void updateStatus(Component arg0_m49bed4b3c8d3e53e) {
      this.status = arg0_m49bed4b3c8d3e53e;
   }

   @Override
   public void tick() {
      if (this.connection != null) {
         if (this.connection.isConnected()) {
            this.connection.tick();
         } else {
            this.connection.handleDisconnection();
         }
      }
   }

   @Override
   protected void init() {
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, arg0_m683dbf3dad64c738 -> {
         synchronized (this) {
            this.aborted = true;
            if (this.channelFuture != null) {
               this.channelFuture.cancel(true);
               this.channelFuture = null;
            }

            if (this.connection != null) {
               this.connection.disconnect(ABORT_CONNECTION);
            }
         }

         this.minecraft.setScreen(this.parent);
      }).bounds(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20).build());
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   public static void startConnecting(
      Screen arg0_mb36c7bab33b9c783,
      Minecraft arg1_mb36c7bab33b9c783,
      ServerAddress arg2_mb36c7bab33b9c783,
      ServerData arg3_mb36c7bab33b9c783,
      boolean arg4_mb36c7bab33b9c783,
      @Nullable TransferState arg5_mb36c7bab33b9c783
   ) {
      if (arg1_mb36c7bab33b9c783.screen instanceof ConnectScreen) {
         LOGGER.error("Attempt to connect while already connecting");
      } else {
         Component local6_2_mb36c7bab33b9c783;
         if (arg5_mb36c7bab33b9c783 != null) {
            local6_2_mb36c7bab33b9c783 = CommonComponents.TRANSFER_CONNECT_FAILED;
         } else if (arg4_mb36c7bab33b9c783) {
            local6_2_mb36c7bab33b9c783 = QuickPlay.ERROR_TITLE;
         } else {
            local6_2_mb36c7bab33b9c783 = CommonComponents.CONNECT_FAILED;
         }

         ConnectScreen local7_7_mb36c7bab33b9c783 = new ConnectScreen(arg0_mb36c7bab33b9c783, local6_2_mb36c7bab33b9c783);
         if (arg5_mb36c7bab33b9c783 != null) {
            local7_7_mb36c7bab33b9c783.updateStatus(Component.translatable("connect.transferring"));
         }

         arg1_mb36c7bab33b9c783.disconnect();
         arg1_mb36c7bab33b9c783.prepareForMultiplayer();
         arg1_mb36c7bab33b9c783.updateReportEnvironment(ReportEnvironment.thirdParty(arg3_mb36c7bab33b9c783.ip));
         arg1_mb36c7bab33b9c783.quickPlayLog().setWorldData(QuickPlayLog.Type.MULTIPLAYER, arg3_mb36c7bab33b9c783.ip, arg3_mb36c7bab33b9c783.name);
         arg1_mb36c7bab33b9c783.setScreen(local7_7_mb36c7bab33b9c783);
         local7_7_mb36c7bab33b9c783.connect(arg1_mb36c7bab33b9c783, arg2_mb36c7bab33b9c783, arg3_mb36c7bab33b9c783, arg5_mb36c7bab33b9c783);
      }
   }
}
