package sg;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.proxy.Socks4ProxyHandler;
import io.netty.handler.proxy.Socks5ProxyHandler;
import io.netty.handler.timeout.ReadTimeoutHandler;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;

public class ProxyStatusPinger {
   public String statusText = "";
   private long pingStartedMillis;
   private Connection connection = null;
   private sg.ProxyConfig proxyConfig;
   private static final ThreadPoolExecutor EXECUTOR = new ScheduledThreadPoolExecutor(
      5, new ThreadFactoryBuilder().setNameFormat(sg.ProxyStatusPinger.THREAD_NAME_FORMAT).setDaemon(true).build()
   );
   private static final String THREAD_NAME_FORMAT = "Server Pinger #%d";

   public void pingAsync(String host, int port, sg.ProxyConfig proxyConfig) {
      this.proxyConfig = proxyConfig;
      EXECUTOR.submit(() -> this.ping(host, port));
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

   private Connection openConnection(InetAddress address, int port) {
      final Connection connection = new Connection(PacketFlow.CLIENTBOUND);
      Class<? extends SocketChannel> channelClass;
      Supplier<? extends EventLoopGroup> eventLoopGroup;
      if (Epoll.isAvailable() && Minecraft.getInstance().options.useNativeTransport()) {
         channelClass = EpollSocketChannel.class;
         eventLoopGroup = Connection.NETWORK_EPOLL_WORKER_GROUP;
      } else {
         channelClass = NioSocketChannel.class;
         eventLoopGroup = Connection.NETWORK_WORKER_GROUP;
      }

      new Bootstrap()
         .group(eventLoopGroup.get())
         .handler(
            new ChannelInitializer<Channel>() {
               private static final String TIMEOUT_HANDLER_NAME = "timeout";

               @Override
               protected void initChannel(Channel channel) {
                  try {
                     channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                  } catch (ChannelException var3) {
                  }

                  ChannelPipeline pipeline = channel.pipeline();
                  pipeline.addLast(TIMEOUT_HANDLER_NAME, new ReadTimeoutHandler(30));
                  Connection.configureSerialization(pipeline, PacketFlow.CLIENTBOUND, false, null);
                  connection.configurePacketHandler(pipeline);
                  if (sg.ProxyStatusPinger.this.proxyConfig.type == sg.ProxyConfig.ProxyType.SOCKS5) {
                     channel.pipeline()
                        .addFirst(
                           new Socks5ProxyHandler(
                              new InetSocketAddress(sg.ProxyStatusPinger.this.proxyConfig.getHost(), sg.ProxyStatusPinger.this.proxyConfig.getPort()),
                              sg.ProxyStatusPinger.this.proxyConfig.username.isEmpty() ? null : sg.ProxyStatusPinger.this.proxyConfig.username,
                              sg.ProxyStatusPinger.this.proxyConfig.password.isEmpty() ? null : sg.ProxyStatusPinger.this.proxyConfig.password
                           )
                        );
                  } else {
                     channel.pipeline()
                        .addFirst(
                           new Socks4ProxyHandler(
                              new InetSocketAddress(sg.ProxyStatusPinger.this.proxyConfig.getHost(), sg.ProxyStatusPinger.this.proxyConfig.getPort()),
                              sg.ProxyStatusPinger.this.proxyConfig.username.isEmpty() ? null : sg.ProxyStatusPinger.this.proxyConfig.username
                           )
                        );
                  }
               }
            }
         )
         .channel(channelClass)
         .connect(address, port)
         .syncUninterruptibly();
      return connection;
   }

   private void ping(final String host, int port) {
      this.statusText = "Pinging " + host + "...";

      final Connection connection;
      try {
         connection = this.openConnection(InetAddress.getByName(host), port);
      } catch (UnknownHostException unknownHost) {
         this.statusText = ChatFormatting.RED + "Can't connect to proxy";
         return;
      } catch (Exception connectionFailure) {
         this.statusText = ChatFormatting.RED + "Can't ping " + host;
         return;
      }

      this.connection = connection;
      connection.setListenerForServerboundHandshake(new ClientStatusPacketListener() {
         private boolean pongReceived;
         private static final String PONG_COMPLETE_DISCONNECT_REASON = "Finished";

         @Override
         public void handlePongResponse(ClientboundPongResponsePacket packet) {
            this.pongReceived = true;
            sg.ProxyStatusPinger.this.connection = null;
            long pingMillis = Util.getMillis() - sg.ProxyStatusPinger.this.pingStartedMillis;
            sg.ProxyStatusPinger.this.statusText = "Ping: " + pingMillis;
            connection.disconnect(Component.literal(PONG_COMPLETE_DISCONNECT_REASON));
         }

         @Override
         public boolean isAcceptingMessages() {
            return true;
         }

         @Override
         public void handleStatusResponse(ClientboundStatusResponsePacket packet) {
            sg.ProxyStatusPinger.this.pingStartedMillis = Util.getMillis();
            connection.send(new ServerboundPingRequestPacket(sg.ProxyStatusPinger.this.pingStartedMillis));
         }

         @Override
         public void onDisconnect(DisconnectionDetails details) {
            sg.ProxyStatusPinger.this.connection = null;
            if (!this.pongReceived) {
               sg.ProxyStatusPinger.this.statusText = ChatFormatting.RED + "Can't ping " + host + ": " + details.reason().getString();
            }
         }

         @Override
         public PacketFlow flow() {
            return PacketFlow.CLIENTBOUND;
         }

         @Override
         public ConnectionProtocol protocol() {
            return ConnectionProtocol.STATUS;
         }
      });

      try {
         connection.initiateServerboundStatusConnection(
            host, port, (ClientStatusPacketListener)connection.getPacketListener()
         );
         connection.send(new ServerboundStatusRequestPacket());
      } catch (Throwable statusRequestFailure) {
         this.statusText = ChatFormatting.RED + "Can't ping " + host;
      }
   }
}
