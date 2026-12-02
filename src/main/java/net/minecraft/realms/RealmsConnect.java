package net.minecraft.realms;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.RealmsServer;
import java.net.InetSocketAddress;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsConnect {
   static final Logger LOGGER = LogUtils.getLogger();
   final Screen onlineScreen;
   volatile boolean aborted;
   @Nullable
   Connection connection;

   public RealmsConnect(Screen arg0_mf9554271842fd079) {
      this.onlineScreen = arg0_mf9554271842fd079;
   }

   public void connect(final RealmsServer arg0_maf8a123e47e4b44d, ServerAddress arg1_maf8a123e47e4b44d) {
      final Minecraft local3_1_maf8a123e47e4b44d = Minecraft.getInstance();
      local3_1_maf8a123e47e4b44d.prepareForMultiplayer();
      local3_1_maf8a123e47e4b44d.getNarrator().sayNow(Component.translatable("mco.connect.success"));
      final String local4_2_maf8a123e47e4b44d = arg1_maf8a123e47e4b44d.getHost();
      final int local5_3_maf8a123e47e4b44d = arg1_maf8a123e47e4b44d.getPort();
      (new Thread("Realms-connect-task") {
            @Override
            public void run() {
               InetSocketAddress var1 = null;

               try {
                  var1 = new InetSocketAddress(local4_2_maf8a123e47e4b44d, local5_3_maf8a123e47e4b44d);
                  if (RealmsConnect.this.aborted) {
                     return;
                  }

                  RealmsConnect.this.connection = Connection.connectToServer(
                     var1, local3_1_maf8a123e47e4b44d.options.useNativeTransport(), local3_1_maf8a123e47e4b44d.getDebugOverlay().getBandwidthLogger()
                  );
                  if (RealmsConnect.this.aborted) {
                     return;
                  }

                  ClientHandshakePacketListenerImpl var2 = new ClientHandshakePacketListenerImpl(
                     RealmsConnect.this.connection,
                     local3_1_maf8a123e47e4b44d,
                     arg0_maf8a123e47e4b44d.toServerData(local4_2_maf8a123e47e4b44d),
                     RealmsConnect.this.onlineScreen,
                     false,
                     null,
                     var0 -> {},
                     null
                  );
                  if (arg0_maf8a123e47e4b44d.isMinigameActive()) {
                     var2.setMinigameName(arg0_maf8a123e47e4b44d.minigameName);
                  }

                  if (RealmsConnect.this.aborted) {
                     return;
                  }

                  RealmsConnect.this.connection.initiateServerboundPlayConnection(local4_2_maf8a123e47e4b44d, local5_3_maf8a123e47e4b44d, var2);
                  if (RealmsConnect.this.aborted) {
                     return;
                  }

                  RealmsConnect.this.connection
                     .send(new ServerboundHelloPacket(local3_1_maf8a123e47e4b44d.getUser().getName(), local3_1_maf8a123e47e4b44d.getUser().getProfileId()));
                  local3_1_maf8a123e47e4b44d.updateReportEnvironment(ReportEnvironment.realm(arg0_maf8a123e47e4b44d));
                  local3_1_maf8a123e47e4b44d.quickPlayLog()
                     .setWorldData(
                        QuickPlayLog.Type.REALMS, String.valueOf(arg0_maf8a123e47e4b44d.id), Objects.requireNonNullElse(arg0_maf8a123e47e4b44d.name, "unknown")
                     );
                  local3_1_maf8a123e47e4b44d.getDownloadedPackSource()
                     .configureForServerControl(RealmsConnect.this.connection, ServerPackManager.PackPromptStatus.ALLOWED);
               } catch (Exception var5) {
                  local3_1_maf8a123e47e4b44d.getDownloadedPackSource().cleanupAfterDisconnect();
                  if (RealmsConnect.this.aborted) {
                     return;
                  }

                  RealmsConnect.LOGGER.error("Couldn't connect to world", var5);
                  String var3 = var5.toString();
                  if (var1 != null) {
                     String var4 = var1 + ":" + local5_3_maf8a123e47e4b44d;
                     var3 = var3.replaceAll(var4, "");
                  }

                  DisconnectedRealmsScreen var6 = new DisconnectedRealmsScreen(
                     RealmsConnect.this.onlineScreen, CommonComponents.CONNECT_FAILED, Component.translatable("disconnect.genericReason", var3)
                  );
                  local3_1_maf8a123e47e4b44d.execute(() -> local3_1_maf8a123e47e4b44d.setScreen(var6));
               }
            }
         })
         .start();
   }

   public void abort() {
      this.aborted = true;
      if (this.connection != null && this.connection.isConnected()) {
         this.connection.disconnect(Component.translatable("disconnect.genericReason"));
         this.connection.handleDisconnection();
      }
   }

   public void tick() {
      if (this.connection != null) {
         if (this.connection.isConnected()) {
            this.connection.tick();
         } else {
            this.connection.handleDisconnection();
         }
      }
   }
}
