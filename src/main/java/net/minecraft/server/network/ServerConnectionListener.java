package net.minecraft.server.network;

import com.google.common.base.Suppliers;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.ServerSocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.Timer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.RateKickingConnection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

public class ServerConnectionListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Supplier<NioEventLoopGroup> SERVER_EVENT_GROUP = Suppliers.memoize(
      () -> new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Server IO #%d").setDaemon(true).build())
   );
   public static final Supplier<EpollEventLoopGroup> SERVER_EPOLL_EVENT_GROUP = Suppliers.memoize(
      () -> new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Server IO #%d").setDaemon(true).build())
   );
   final MinecraftServer server;
   public volatile boolean running;
   private final List<ChannelFuture> channels = Collections.synchronizedList(Lists.newArrayList());
   final List<Connection> connections = Collections.synchronizedList(Lists.newArrayList());

   public void startTcpServerListener(@Nullable InetAddress arg0_me6e72ce45155cce3, int arg1_me6e72ce45155cce3) throws IOException {
      synchronized (this.channels) {
         Class<? extends ServerSocketChannel> local4_2_me6e72ce45155cce3;
         EventLoopGroup local5_3_me6e72ce45155cce3;
         if (Epoll.isAvailable() && this.server.isEpollEnabled()) {
            local4_2_me6e72ce45155cce3 = EpollServerSocketChannel.class;
            local5_3_me6e72ce45155cce3 = SERVER_EPOLL_EVENT_GROUP.get();
            LOGGER.info("Using epoll channel type");
         } else {
            local4_2_me6e72ce45155cce3 = NioServerSocketChannel.class;
            local5_3_me6e72ce45155cce3 = SERVER_EVENT_GROUP.get();
            LOGGER.info("Using default channel type");
         }

         this.channels
            .add(
               new ServerBootstrap()
                  .channel(local4_2_me6e72ce45155cce3)
                  .childHandler(
                     new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel arg0_ma92f8fd766fd3b60) {
                           try {
                              arg0_ma92f8fd766fd3b60.config().setOption(ChannelOption.TCP_NODELAY, true);
                           } catch (ChannelException var5) {
                           }

                           ChannelPipeline local2_4_ma92f8fd766fd3b60 = arg0_ma92f8fd766fd3b60.pipeline().addLast("timeout", new ReadTimeoutHandler(30));
                           if (ServerConnectionListener.this.server.repliesToStatus()) {
                              local2_4_ma92f8fd766fd3b60.addLast("legacy_query", new LegacyQueryHandler(ServerConnectionListener.this.getServer()));
                           }

                           Connection.configureSerialization(local2_4_ma92f8fd766fd3b60, PacketFlow.SERVERBOUND, false, null);
                           int local3_6_ma92f8fd766fd3b60 = ServerConnectionListener.this.server.getRateLimitPacketsPerSecond();
                           Connection local4_9_ma92f8fd766fd3b60 = local3_6_ma92f8fd766fd3b60 > 0
                              ? new RateKickingConnection(local3_6_ma92f8fd766fd3b60)
                              : new Connection(PacketFlow.SERVERBOUND);
                           ServerConnectionListener.this.connections.add(local4_9_ma92f8fd766fd3b60);
                           local4_9_ma92f8fd766fd3b60.configurePacketHandler(local2_4_ma92f8fd766fd3b60);
                           local4_9_ma92f8fd766fd3b60.setListenerForServerboundHandshake(
                              new ServerHandshakePacketListenerImpl(ServerConnectionListener.this.server, local4_9_ma92f8fd766fd3b60)
                           );
                        }
                     }
                  )
                  .group(local5_3_me6e72ce45155cce3)
                  .localAddress(arg0_me6e72ce45155cce3, arg1_me6e72ce45155cce3)
                  .bind()
                  .syncUninterruptibly()
            );
      }
   }

   public void stop() {
      this.running = false;

      for (ChannelFuture local2_2_mf5132586bb8bf8b2 : this.channels) {
         try {
            local2_2_mf5132586bb8bf8b2.channel().close().sync();
         } catch (InterruptedException local3_5_mf5132586bb8bf8b2) {
            LOGGER.error("Interrupted whilst closing channel");
         }
      }
   }

   public ServerConnectionListener(MinecraftServer arg0_m450864efa7cecff0) {
      this.server = arg0_m450864efa7cecff0;
      this.running = true;
   }

   public MinecraftServer getServer() {
      return this.server;
   }

   public List<Connection> getConnections() {
      return this.connections;
   }

   public SocketAddress startMemoryChannel() {
      ChannelFuture local1_2_m77763ec566df462f;
      synchronized (this.channels) {
         local1_2_m77763ec566df462f = new ServerBootstrap().channel(LocalServerChannel.class).childHandler(new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(Channel var1) {
               Connection var2 = new Connection(PacketFlow.SERVERBOUND);
               var2.setListenerForServerboundHandshake(new MemoryServerHandshakePacketListenerImpl(ServerConnectionListener.this.server, var2));
               ServerConnectionListener.this.connections.add(var2);
               ChannelPipeline var3 = var1.pipeline();
               Connection.configureInMemoryPipeline(var3, PacketFlow.SERVERBOUND);
               var2.configurePacketHandler(var3);
            }
         }).group(SERVER_EVENT_GROUP.get()).localAddress(LocalAddress.ANY).bind().syncUninterruptibly();
         this.channels.add(local1_2_m77763ec566df462f);
      }

      return local1_2_m77763ec566df462f.channel().localAddress();
   }

   public void tick() {
      synchronized (this.connections) {
         Iterator<Connection> local2_2_m031bf8e73ad8cfa9 = this.connections.iterator();

         while (local2_2_m031bf8e73ad8cfa9.hasNext()) {
            Connection local3_3_m031bf8e73ad8cfa9 = local2_2_m031bf8e73ad8cfa9.next();
            if (!local3_3_m031bf8e73ad8cfa9.isConnecting()) {
               if (local3_3_m031bf8e73ad8cfa9.isConnected()) {
                  try {
                     local3_3_m031bf8e73ad8cfa9.tick();
                  } catch (Exception local4_7_m031bf8e73ad8cfa9) {
                     if (local3_3_m031bf8e73ad8cfa9.isMemoryConnection()) {
                        throw new ReportedException(CrashReport.forThrowable(local4_7_m031bf8e73ad8cfa9, "Ticking memory connection"));
                     }

                     LOGGER.warn(
                        "Failed to handle packet for {}", local3_3_m031bf8e73ad8cfa9.getLoggableAddress(this.server.logIPs()), local4_7_m031bf8e73ad8cfa9
                     );
                     Component local5_9_m031bf8e73ad8cfa9 = Component.literal("Internal server error");
                     local3_3_m031bf8e73ad8cfa9.send(
                        new ClientboundDisconnectPacket(local5_9_m031bf8e73ad8cfa9),
                        PacketSendListener.thenRun(() -> local3_3_m031bf8e73ad8cfa9.disconnect(local5_9_m031bf8e73ad8cfa9))
                     );
                     local3_3_m031bf8e73ad8cfa9.setReadOnly();
                  }
               } else {
                  local2_2_m031bf8e73ad8cfa9.remove();
                  local3_3_m031bf8e73ad8cfa9.handleDisconnection();
               }
            }
         }
      }
   }

   static class LatencySimulator extends ChannelInboundHandlerAdapter {
      private static final Timer TIMER = new HashedWheelTimer();
      private final int delay;
      private final int jitter;
      private final List<ServerConnectionListener.LatencySimulator.DelayedMessage> queuedMessages = Lists.newArrayList();

      private void delayDownstream(ChannelHandlerContext arg0_m46cb13eb7cd6b69f, Object arg1_m46cb13eb7cd6b69f) {
         int local3_1_m46cb13eb7cd6b69f = this.delay + (int)(Math.random() * this.jitter);
         this.queuedMessages.add(new ServerConnectionListener.LatencySimulator.DelayedMessage(arg0_m46cb13eb7cd6b69f, arg1_m46cb13eb7cd6b69f));
         TIMER.newTimeout(this::onTimeout, local3_1_m46cb13eb7cd6b69f, TimeUnit.MILLISECONDS);
      }

      public LatencySimulator(int arg0_m372ec459341a9105, int arg1_m372ec459341a9105) {
         this.delay = arg0_m372ec459341a9105;
         this.jitter = arg1_m372ec459341a9105;
      }

      private void onTimeout(Timeout arg0_m3f37fe0cc5d77fc1) {
         ServerConnectionListener.LatencySimulator.DelayedMessage local2_1_m3f37fe0cc5d77fc1 = this.queuedMessages.remove(0);
         local2_1_m3f37fe0cc5d77fc1.ctx.fireChannelRead(local2_1_m3f37fe0cc5d77fc1.msg);
      }

      @Override
      public void channelRead(ChannelHandlerContext arg0_m98df1c52dc112c1c, Object arg1_m98df1c52dc112c1c) {
         this.delayDownstream(arg0_m98df1c52dc112c1c, arg1_m98df1c52dc112c1c);
      }

      static class DelayedMessage {
         public final ChannelHandlerContext ctx;
         public final Object msg;

         public DelayedMessage(ChannelHandlerContext var1, Object var2) {
            this.ctx = var1;
            this.msg = var2;
         }
      }
   }
}
