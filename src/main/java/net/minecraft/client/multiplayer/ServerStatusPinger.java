package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ServerStatusPinger {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component CANT_CONNECT_MESSAGE = Component.translatable("multiplayer.status.cannot_connect").withColor(-65536);
   private final List<Connection> connections = Collections.synchronizedList(Lists.newArrayList());

   void onPingFailed(Component arg0_ma70561f442e60f56, ServerData arg1_ma70561f442e60f56) {
      LOGGER.error("Can't ping {}: {}", arg1_ma70561f442e60f56.ip, arg0_ma70561f442e60f56.getString());
      arg1_ma70561f442e60f56.motd = CANT_CONNECT_MESSAGE;
      arg1_ma70561f442e60f56.status = CommonComponents.EMPTY;
   }

   public void removeAll() {
      synchronized (this.connections) {
         Iterator<Connection> local2_2_mf39e4a0841542d33 = this.connections.iterator();

         while (local2_2_mf39e4a0841542d33.hasNext()) {
            Connection local3_3_mf39e4a0841542d33 = local2_2_mf39e4a0841542d33.next();
            if (local3_3_mf39e4a0841542d33.isConnected()) {
               local2_2_mf39e4a0841542d33.remove();
               local3_3_mf39e4a0841542d33.disconnect(Component.translatable("multiplayer.status.cancelled"));
            }
         }
      }
   }

   public void pingServer(final ServerData arg0_m334e2dd0ea66b284, final Runnable arg1_m334e2dd0ea66b284, final Runnable arg2_m334e2dd0ea66b284) throws UnknownHostException {
      final ServerAddress local4_1_m334e2dd0ea66b284 = ServerAddress.parseString(arg0_m334e2dd0ea66b284.ip);
      Optional<InetSocketAddress> local5_2_m334e2dd0ea66b284 = ServerNameResolver.DEFAULT
         .resolveAddress(local4_1_m334e2dd0ea66b284)
         .map(ResolvedServerAddress::asInetSocketAddress);
      if (local5_2_m334e2dd0ea66b284.isEmpty()) {
         this.onPingFailed(ConnectScreen.UNKNOWN_HOST_MESSAGE, arg0_m334e2dd0ea66b284);
      } else {
         final InetSocketAddress local6_4_m334e2dd0ea66b284 = local5_2_m334e2dd0ea66b284.get();
         final Connection local7_5_m334e2dd0ea66b284 = Connection.connectToServer(local6_4_m334e2dd0ea66b284, false, null);
         this.connections.add(local7_5_m334e2dd0ea66b284);
         arg0_m334e2dd0ea66b284.motd = Component.translatable("multiplayer.status.pinging");
         arg0_m334e2dd0ea66b284.playerList = Collections.emptyList();
         ClientStatusPacketListener local8_6_m334e2dd0ea66b284 = new ClientStatusPacketListener() {
            private boolean success;
            private boolean receivedPing;
            private long pingStart;

            @Override
            public void handlePongResponse(ClientboundPongResponsePacket arg0_mceae2723c360cd07) {
               long local2_1_mceae2723c360cd07 = this.pingStart;
               long local4_2_mceae2723c360cd07 = Util.getMillis();
               arg0_m334e2dd0ea66b284.ping = local4_2_mceae2723c360cd07 - local2_1_mceae2723c360cd07;
               local7_5_m334e2dd0ea66b284.disconnect(Component.translatable("multiplayer.status.finished"));
               arg2_m334e2dd0ea66b284.run();
            }

            @Override
            public void onDisconnect(DisconnectionDetails arg0_mbd22b841d119ef18) {
               if (!this.success) {
                  ServerStatusPinger.this.onPingFailed(arg0_mbd22b841d119ef18.reason(), arg0_m334e2dd0ea66b284);
                  ServerStatusPinger.this.pingLegacyServer(local6_4_m334e2dd0ea66b284, local4_1_m334e2dd0ea66b284, arg0_m334e2dd0ea66b284);
               }
            }

            @Override
            public boolean isAcceptingMessages() {
               return local7_5_m334e2dd0ea66b284.isConnected();
            }

            @Override
            public void handleStatusResponse(ClientboundStatusResponsePacket arg0_m762b44c5611f25bd) {
               if (this.receivedPing) {
                  local7_5_m334e2dd0ea66b284.disconnect(Component.translatable("multiplayer.status.unrequested"));
               } else {
                  this.receivedPing = true;
                  ServerStatus local2_2_m762b44c5611f25bd = arg0_m762b44c5611f25bd.status();
                  arg0_m334e2dd0ea66b284.motd = local2_2_m762b44c5611f25bd.description();
                  local2_2_m762b44c5611f25bd.version().ifPresentOrElse(arg1_mfc89cde5654d6942 -> {
                     arg0_m334e2dd0ea66b284.version = Component.literal(arg1_mfc89cde5654d6942.name());
                     arg0_m334e2dd0ea66b284.protocol = arg1_mfc89cde5654d6942.protocol();
                  }, () -> {
                     arg0_m334e2dd0ea66b284.version = Component.translatable("multiplayer.status.old");
                     arg0_m334e2dd0ea66b284.protocol = 0;
                  });
                  local2_2_m762b44c5611f25bd.players()
                     .ifPresentOrElse(
                        arg1_mb9019325143cb03c -> {
                           arg0_m334e2dd0ea66b284.status = ServerStatusPinger.formatPlayerCount(arg1_mb9019325143cb03c.online(), arg1_mb9019325143cb03c.max());
                           arg0_m334e2dd0ea66b284.players = arg1_mb9019325143cb03c;
                           if (!arg1_mb9019325143cb03c.sample().isEmpty()) {
                              List<Component> local2_1_mb9019325143cb03c = new ArrayList<>(arg1_mb9019325143cb03c.sample().size());

                              for (GameProfile local4_3_mb9019325143cb03c : arg1_mb9019325143cb03c.sample()) {
                                 local2_1_mb9019325143cb03c.add(Component.literal(local4_3_mb9019325143cb03c.getName()));
                              }

                              if (arg1_mb9019325143cb03c.sample().size() < arg1_mb9019325143cb03c.online()) {
                                 local2_1_mb9019325143cb03c.add(
                                    Component.translatable(
                                       "multiplayer.status.and_more", arg1_mb9019325143cb03c.online() - arg1_mb9019325143cb03c.sample().size()
                                    )
                                 );
                              }

                              arg0_m334e2dd0ea66b284.playerList = local2_1_mb9019325143cb03c;
                           } else {
                              arg0_m334e2dd0ea66b284.playerList = List.of();
                           }
                        },
                        () -> arg0_m334e2dd0ea66b284.status = Component.translatable("multiplayer.status.unknown").withStyle(ChatFormatting.DARK_GRAY)
                     );
                  local2_2_m762b44c5611f25bd.favicon().ifPresent(arg2_m8d7ff74907b90886 -> {
                     if (!Arrays.equals(arg2_m8d7ff74907b90886.iconBytes(), arg0_m334e2dd0ea66b284.getIconBytes())) {
                        arg0_m334e2dd0ea66b284.setIconBytes(ServerData.validateIcon(arg2_m8d7ff74907b90886.iconBytes()));
                        arg1_m334e2dd0ea66b284.run();
                     }
                  });
                  this.pingStart = Util.getMillis();
                  local7_5_m334e2dd0ea66b284.send(new ServerboundPingRequestPacket(this.pingStart));
                  this.success = true;
               }
            }
         };

         try {
            local7_5_m334e2dd0ea66b284.initiateServerboundStatusConnection(
               local4_1_m334e2dd0ea66b284.getHost(), local4_1_m334e2dd0ea66b284.getPort(), local8_6_m334e2dd0ea66b284
            );
            local7_5_m334e2dd0ea66b284.send(ServerboundStatusRequestPacket.INSTANCE);
         } catch (Throwable local9_9_m334e2dd0ea66b284) {
            LOGGER.error("Failed to ping server {}", local4_1_m334e2dd0ea66b284, local9_9_m334e2dd0ea66b284);
         }
      }
   }

   public void tick() {
      synchronized (this.connections) {
         Iterator<Connection> local2_2_mf68825dda6c558c2 = this.connections.iterator();

         while (local2_2_mf68825dda6c558c2.hasNext()) {
            Connection local3_3_mf68825dda6c558c2 = local2_2_mf68825dda6c558c2.next();
            if (local3_3_mf68825dda6c558c2.isConnected()) {
               local3_3_mf68825dda6c558c2.tick();
            } else {
               local2_2_mf68825dda6c558c2.remove();
               local3_3_mf68825dda6c558c2.handleDisconnection();
            }
         }
      }
   }

   public static Component formatPlayerCount(int arg0_m02fe3cd470597d12, int arg1_m02fe3cd470597d12) {
      Component local2_1_m02fe3cd470597d12 = Component.literal(Integer.toString(arg0_m02fe3cd470597d12)).withStyle(ChatFormatting.GRAY);
      Component local3_2_m02fe3cd470597d12 = Component.literal(Integer.toString(arg1_m02fe3cd470597d12)).withStyle(ChatFormatting.GRAY);
      return Component.translatable("multiplayer.status.player_count", local2_1_m02fe3cd470597d12, local3_2_m02fe3cd470597d12)
         .withStyle(ChatFormatting.DARK_GRAY);
   }

   void pingLegacyServer(InetSocketAddress arg0_m7bc0dcb0861eea59, final ServerAddress arg1_m7bc0dcb0861eea59, final ServerData arg2_m7bc0dcb0861eea59) {
      new Bootstrap()
         .group(Connection.NETWORK_WORKER_GROUP.get())
         .handler(
            new ChannelInitializer<Channel>() {
               @Override
               protected void initChannel(Channel arg0_m8cb16af19ff4b32e) {
                  try {
                     arg0_m8cb16af19ff4b32e.config().setOption(ChannelOption.TCP_NODELAY, true);
                  } catch (ChannelException var3) {
                  }

                  arg0_m8cb16af19ff4b32e.pipeline()
                     .addLast(
                        new LegacyServerPinger(
                           arg1_m7bc0dcb0861eea59,
                           (arg1_m1f547b2611c17392, arg2_m1f547b2611c17392, arg3_m1f547b2611c17392, arg4_m1f547b2611c17392, arg5_m1f547b2611c17392) -> {
                              arg2_m7bc0dcb0861eea59.setState(ServerData.State.INCOMPATIBLE);
                              arg2_m7bc0dcb0861eea59.version = Component.literal(arg2_m1f547b2611c17392);
                              arg2_m7bc0dcb0861eea59.motd = Component.literal(arg3_m1f547b2611c17392);
                              arg2_m7bc0dcb0861eea59.status = ServerStatusPinger.formatPlayerCount(arg4_m1f547b2611c17392, arg5_m1f547b2611c17392);
                              arg2_m7bc0dcb0861eea59.players = new ServerStatus.Players(arg5_m1f547b2611c17392, arg4_m1f547b2611c17392, List.of());
                           }
                        )
                     );
               }
            }
         )
         .channel(NioSocketChannel.class)
         .connect(arg0_m7bc0dcb0861eea59.getAddress(), arg0_m7bc0dcb0861eea59.getPort());
   }
}
