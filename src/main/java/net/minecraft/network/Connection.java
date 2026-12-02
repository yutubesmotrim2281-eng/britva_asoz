package net.minecraft.network;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.type.EventState;
import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.impl.EventPacket;
import com.google.common.base.Suppliers;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import io.netty.channel.DefaultEventLoopGroup;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.flow.FlowControlHandler;
import io.netty.handler.proxy.Socks4ProxyHandler;
import io.netty.handler.proxy.Socks5ProxyHandler;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.channels.ClosedChannelException;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import javax.crypto.Cipher;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.util.Mth;
import net.minecraft.util.debugchart.LocalSampleLogger;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import sg.ProxyConfig;
import sg.ClientTraceLog;
import sg.ProxyState;
import net.minecraft.network.SkipPacketException;
import net.minecraft.network.protocol.login.LoginProtocols;

public class Connection extends SimpleChannelInboundHandler<Packet<?>> {
   private static final float AVERAGE_PACKETS_SMOOTHING = 0.75F;
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Marker ROOT_MARKER = MarkerFactory.getMarker("NETWORK");
   public static final Marker PACKET_MARKER = Util.make(
      MarkerFactory.getMarker("NETWORK_PACKETS"), arg0_m1118bfd129d6dc74 -> arg0_m1118bfd129d6dc74.add(ROOT_MARKER)
   );
   public static final Marker PACKET_RECEIVED_MARKER = Util.make(
      MarkerFactory.getMarker("PACKET_RECEIVED"), arg0_m7d22516c86fa4772 -> arg0_m7d22516c86fa4772.add(PACKET_MARKER)
   );
   public static final Marker PACKET_SENT_MARKER = Util.make(
      MarkerFactory.getMarker("PACKET_SENT"), arg0_m8da8d8bb46ecf3f7 -> arg0_m8da8d8bb46ecf3f7.add(PACKET_MARKER)
   );
   public static final Supplier<NioEventLoopGroup> NETWORK_WORKER_GROUP = Suppliers.memoize(
      () -> new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build())
   );
   public static final Supplier<EpollEventLoopGroup> NETWORK_EPOLL_WORKER_GROUP = Suppliers.memoize(
      () -> new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).build())
   );
   public static final Supplier<DefaultEventLoopGroup> LOCAL_WORKER_GROUP = Suppliers.memoize(
      () -> new DefaultEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Local Client IO #%d").setDaemon(true).build())
   );
   private static final ProtocolInfo<ServerHandshakePacketListener> INITIAL_PROTOCOL = HandshakeProtocols.SERVERBOUND;
   private final PacketFlow receiving;
   private volatile boolean sendLoginDisconnect = true;
   private final Queue<Consumer<Connection>> pendingActions = Queues.newConcurrentLinkedQueue();
   private Channel channel;
   private SocketAddress address;
   @Nullable
   private volatile PacketListener disconnectListener;
   @Nullable
   private volatile PacketListener packetListener;
   @Nullable
   private DisconnectionDetails disconnectionDetails;
   private boolean encrypted;
   private boolean disconnectionHandled;
   private int receivedPackets;
   private int sentPackets;
   private float averageReceivedPackets;
   private float averageSentPackets;
   private int tickCount;
   private boolean handlingFault;
   @Nullable
   private volatile DisconnectionDetails delayedDisconnect;
   @Nullable
   BandwidthDebugMonitor bandwidthDebugMonitor;

   public Connection(PacketFlow arg0_mf7734233b7e983b7) {
      this.receiving = arg0_mf7734233b7e983b7;
   }

   public void runOnceConnected(Consumer<Connection> arg0_m954230cb43172065) {
      if (this.isConnected()) {
         this.flushQueue();
         arg0_m954230cb43172065.accept(this);
      } else {
         this.pendingActions.add(arg0_m954230cb43172065);
      }
   }

   private void baritonePacketSend(Packet<?> arg0_mfb0f5de3e7ebff77, EventState arg1_mfb0f5de3e7ebff77) {
      if (this.receiving == PacketFlow.CLIENTBOUND) {
         for (IBaritone local4_3_mfb0f5de3e7ebff77 : BaritoneAPI.getProvider().getAllBaritones()) {
            LocalPlayer local5_4_mfb0f5de3e7ebff77 = local4_3_mfb0f5de3e7ebff77.getPlayerContext().player();
            if (local5_4_mfb0f5de3e7ebff77 != null
               && local5_4_mfb0f5de3e7ebff77.connection != null
               && local5_4_mfb0f5de3e7ebff77.connection.getConnection() == this) {
               local4_3_mfb0f5de3e7ebff77.getGameEventHandler().onSendPacket(new PacketEvent(this, arg1_mfb0f5de3e7ebff77, arg0_mfb0f5de3e7ebff77));
            }
         }
      }
   }

   public PacketFlow getSending() {
      return this.receiving.getOpposite();
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext arg0_me706afeb89728ffd, Throwable arg1_me706afeb89728ffd) {
      if (arg1_me706afeb89728ffd instanceof net.minecraft.network.SkipPacketException) {
         LOGGER.debug("Skipping packet due to errors", arg1_me706afeb89728ffd.getCause());
      } else {
         boolean local3_4_me706afeb89728ffd = !this.handlingFault;
         this.handlingFault = true;
         if (this.channel.isOpen()) {
            if (arg1_me706afeb89728ffd instanceof TimeoutException) {
               LOGGER.debug("Timeout", arg1_me706afeb89728ffd);
               this.disconnect(Component.translatable("disconnect.timeout"));
            } else {
               Component local4_6_me706afeb89728ffd = Component.translatable("disconnect.genericReason", "Internal Exception: " + arg1_me706afeb89728ffd);
               PacketListener local5_7_me706afeb89728ffd = this.packetListener;
               DisconnectionDetails local6_8_me706afeb89728ffd;
               if (local5_7_me706afeb89728ffd != null) {
                  local6_8_me706afeb89728ffd = local5_7_me706afeb89728ffd.createDisconnectionInfo(local4_6_me706afeb89728ffd, arg1_me706afeb89728ffd);
               } else {
                  local6_8_me706afeb89728ffd = new DisconnectionDetails(local4_6_me706afeb89728ffd);
               }

               if (local3_4_me706afeb89728ffd) {
                  LOGGER.debug("Failed to sent packet", arg1_me706afeb89728ffd);
                  if (this.getSending() == PacketFlow.CLIENTBOUND) {
                     Packet<?> local7_13_me706afeb89728ffd = this.sendLoginDisconnect
                        ? new ClientboundLoginDisconnectPacket(local4_6_me706afeb89728ffd)
                        : new ClientboundDisconnectPacket(local4_6_me706afeb89728ffd);
                     this.send(local7_13_me706afeb89728ffd, PacketSendListener.thenRun(() -> this.disconnect(local6_8_me706afeb89728ffd)));
                  } else {
                     this.disconnect(local6_8_me706afeb89728ffd);
                  }

                  this.setReadOnly();
               } else {
                  LOGGER.debug("Double fault", arg1_me706afeb89728ffd);
                  this.disconnect(local6_8_me706afeb89728ffd);
               }
            }
         }
      }
   }

   private <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundConnection(
      String arg0_macd0f3e2a8061ce6,
      int arg1_macd0f3e2a8061ce6,
      ProtocolInfo<S> arg2_macd0f3e2a8061ce6,
      ProtocolInfo<C> arg3_macd0f3e2a8061ce6,
      C arg4_macd0f3e2a8061ce6,
      ClientIntent arg5_macd0f3e2a8061ce6
   ) {
      if (arg2_macd0f3e2a8061ce6.id() != arg3_macd0f3e2a8061ce6.id()) {
         throw new IllegalStateException("Mismatched initial protocols");
      }

      this.disconnectListener = arg4_macd0f3e2a8061ce6;
      this.runOnceConnected(
         arg6_m443ab802ad00e1b9 -> {
            this.setupInboundProtocol(arg3_macd0f3e2a8061ce6, arg4_macd0f3e2a8061ce6);
            arg6_m443ab802ad00e1b9.sendPacket(
               new ClientIntentionPacket(
                  SharedConstants.getCurrentVersion().getProtocolVersion(), arg0_macd0f3e2a8061ce6, arg1_macd0f3e2a8061ce6, arg5_macd0f3e2a8061ce6
               ),
               null,
               true
            );
            this.setupOutboundProtocol(arg2_macd0f3e2a8061ce6);
         }
      );
   }

   private void baritonePacketReceive(Packet<?> arg0_mc01e505ec3721c6e, EventState arg1_mc01e505ec3721c6e) {
      if (this.receiving == PacketFlow.CLIENTBOUND) {
         for (IBaritone local4_3_mc01e505ec3721c6e : BaritoneAPI.getProvider().getAllBaritones()) {
            LocalPlayer local5_4_mc01e505ec3721c6e = local4_3_mc01e505ec3721c6e.getPlayerContext().player();
            if (local5_4_mc01e505ec3721c6e != null
               && local5_4_mc01e505ec3721c6e.connection != null
               && local5_4_mc01e505ec3721c6e.connection.getConnection() == this) {
               local4_3_mc01e505ec3721c6e.getGameEventHandler().onReceivePacket(new PacketEvent(this, arg1_mc01e505ec3721c6e, arg0_mc01e505ec3721c6e));
            }
         }
      }
   }

   public void disconnect(Component arg0_m36baed2cd48268f6) {
      this.disconnect(new DisconnectionDetails(arg0_m36baed2cd48268f6));
   }

   private void sendPacket(Packet<?> arg0_m25b9e603fcdaa81a, @Nullable PacketSendListener arg1_m25b9e603fcdaa81a, boolean arg2_m25b9e603fcdaa81a) {
      this.baritonePacketSend(arg0_m25b9e603fcdaa81a, EventState.PRE);
      EventPacket local4_1_m25b9e603fcdaa81a = new EventPacket(EventPacket.PacketAction.SEND, arg0_m25b9e603fcdaa81a);
      BritvaClient.getInstance().getEventBus().post(local4_1_m25b9e603fcdaa81a);
      if (!local4_1_m25b9e603fcdaa81a.isCancelled()) {
         this.sentPackets++;
         if (this.channel.eventLoop().inEventLoop()) {
            this.doSendPacket(arg0_m25b9e603fcdaa81a, arg1_m25b9e603fcdaa81a, arg2_m25b9e603fcdaa81a);
         } else {
            this.channel.eventLoop().execute(() -> this.doSendPacket(arg0_m25b9e603fcdaa81a, arg1_m25b9e603fcdaa81a, arg2_m25b9e603fcdaa81a));
         }

         this.baritonePacketSend(arg0_m25b9e603fcdaa81a, EventState.POST);
      }
   }

   public void disconnect(DisconnectionDetails arg0_md48a6eea9037b3e6) {
      if (this.channel == null) {
         this.delayedDisconnect = arg0_md48a6eea9037b3e6;
      }

      if (this.isConnected()) {
         this.channel.close().awaitUninterruptibly();
         this.disconnectionDetails = arg0_md48a6eea9037b3e6;
      }
   }

   public void sendPacketWithoutEvent(Packet<?> arg0_ma3afbd3c1664154d) {
      this.sendPacketWithoutEvent(arg0_ma3afbd3c1664154d, null, true);
   }

   public PacketFlow getReceiving() {
      return this.receiving;
   }

   public void setupOutboundProtocol(ProtocolInfo<?> arg0_m50fd5cf17ea4c712) {
      if (arg0_m50fd5cf17ea4c712.flow() != this.getSending()) {
         throw new IllegalStateException("Invalid outbound protocol: " + arg0_m50fd5cf17ea4c712.id());
      }

      UnconfiguredPipelineHandler.OutboundConfigurationTask local2_2_m50fd5cf17ea4c712 = UnconfiguredPipelineHandler.setupOutboundProtocol(
         arg0_m50fd5cf17ea4c712
      );
      BundlerInfo local3_3_m50fd5cf17ea4c712 = arg0_m50fd5cf17ea4c712.bundlerInfo();
      if (local3_3_m50fd5cf17ea4c712 != null) {
         PacketBundleUnpacker local4_4_m50fd5cf17ea4c712 = new PacketBundleUnpacker(local3_3_m50fd5cf17ea4c712);
         local2_2_m50fd5cf17ea4c712 = local2_2_m50fd5cf17ea4c712.andThen(
            arg1_mb2420ae5525c2426 -> arg1_mb2420ae5525c2426.pipeline().addAfter("encoder", "unbundler", local4_4_m50fd5cf17ea4c712)
         );
      }

      boolean local4_8_m50fd5cf17ea4c712 = arg0_m50fd5cf17ea4c712.id() == ConnectionProtocol.LOGIN;
      syncAfterConfigurationChange(
         this.channel.writeAndFlush(local2_2_m50fd5cf17ea4c712.andThen(arg1_m46b8dd64d2847c94 -> this.sendLoginDisconnect = local4_8_m50fd5cf17ea4c712))
      );
   }

   public boolean isConnected() {
      return this.channel != null && this.channel.isOpen();
   }

   public void setReadOnly() {
      if (this.channel != null) {
         this.channel.config().setAutoRead(false);
      }
   }

   public static void configureSerialization(
      ChannelPipeline arg0_mef845d594e8c7e97,
      PacketFlow arg1_mef845d594e8c7e97,
      boolean arg2_mef845d594e8c7e97,
      @Nullable BandwidthDebugMonitor arg3_mef845d594e8c7e97
   ) {
      PacketFlow local4_1_mef845d594e8c7e97 = arg1_mef845d594e8c7e97.getOpposite();
      boolean local5_4_mef845d594e8c7e97 = arg1_mef845d594e8c7e97 == PacketFlow.SERVERBOUND;
      boolean local6_7_mef845d594e8c7e97 = local4_1_mef845d594e8c7e97 == PacketFlow.SERVERBOUND;
      arg0_mef845d594e8c7e97.addLast("splitter", createFrameDecoder(arg3_mef845d594e8c7e97, arg2_mef845d594e8c7e97))
         .addLast(new FlowControlHandler())
         .addLast(
            inboundHandlerName(local5_4_mef845d594e8c7e97),
            local5_4_mef845d594e8c7e97 ? new PacketDecoder<>(INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Inbound()
         )
         .addLast("prepender", createFrameEncoder(arg2_mef845d594e8c7e97))
         .addLast(
            outboundHandlerName(local6_7_mef845d594e8c7e97),
            local6_7_mef845d594e8c7e97 ? new PacketEncoder<>(INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Outbound()
         );
   }

   @Nullable
   public PacketListener getPacketListener() {
      return this.packetListener;
   }

   private static String inboundHandlerName(boolean arg0_m83490c93fcf329b2) {
      return arg0_m83490c93fcf329b2 ? "decoder" : "inbound_config";
   }

   public void send(Packet<?> arg0_m0c3d82443b944edf, @Nullable PacketSendListener arg1_m0c3d82443b944edf) {
      this.send(arg0_m0c3d82443b944edf, arg1_m0c3d82443b944edf, true);
   }

   public void configurePacketHandler(ChannelPipeline arg0_m35e12cd2600ee1ad) {
      arg0_m35e12cd2600ee1ad.addLast("hackfix", new ChannelOutboundHandlerAdapter() {
         @Override
         public void write(ChannelHandlerContext var1, Object var2, ChannelPromise var3) throws Exception {
            super.write(var1, var2, var3);
         }
      }).addLast("packet_handler", this);
   }

   public static Connection connectToLocalServer(SocketAddress arg0_mc4cc02db2d795536) {
      final Connection local1_1_mc4cc02db2d795536 = new Connection(PacketFlow.CLIENTBOUND);
      new Bootstrap().group(LOCAL_WORKER_GROUP.get()).handler(new ChannelInitializer<Channel>() {
         @Override
         protected void initChannel(Channel var1) {
            ChannelPipeline var2 = var1.pipeline();
            Connection.configureInMemoryPipeline(var2, PacketFlow.CLIENTBOUND);
            local1_1_mc4cc02db2d795536.configurePacketHandler(var2);
         }
      }).channel(LocalChannel.class).connect(arg0_mc4cc02db2d795536).syncUninterruptibly();
      return local1_1_mc4cc02db2d795536;
   }

   public void setupCompression(int arg0_m59903767af517b41, boolean arg1_m59903767af517b41) {
      if (arg0_m59903767af517b41 >= 0) {
         if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder local3_1_m59903767af517b41) {
            local3_1_m59903767af517b41.setThreshold(arg0_m59903767af517b41, arg1_m59903767af517b41);
         } else {
            this.channel.pipeline().addAfter("splitter", "decompress", new CompressionDecoder(arg0_m59903767af517b41, arg1_m59903767af517b41));
         }

         if (this.channel.pipeline().get("compress") instanceof CompressionEncoder local3_4_m59903767af517b41) {
            local3_4_m59903767af517b41.setThreshold(arg0_m59903767af517b41);
         } else {
            this.channel.pipeline().addAfter("prepender", "compress", new CompressionEncoder(arg0_m59903767af517b41));
         }
      } else {
         if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
            this.channel.pipeline().remove("decompress");
         }

         if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
            this.channel.pipeline().remove("compress");
         }
      }
   }

   public boolean isMemoryConnection() {
      return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
   }

   private static <T extends PacketListener> void genericsFtw(Packet<T> arg0_mffd58802a6e5390b, PacketListener arg1_mffd58802a6e5390b) {
      arg0_mffd58802a6e5390b.handle((T)arg1_mffd58802a6e5390b);
   }

   public void flushChannel() {
      if (this.isConnected()) {
         this.flush();
      } else {
         this.pendingActions.add(Connection::flush);
      }
   }

   public void send(Packet<?> arg0_m08e0ccb2959f7c28) {
      this.send(arg0_m08e0ccb2959f7c28, null);
   }

   public void sendPacketWithoutEvent(Packet<?> arg0_m23854f81c5a9148f, @Nullable PacketSendListener arg1_m23854f81c5a9148f, boolean arg2_m23854f81c5a9148f) {
      if (this.isConnected()) {
         this.flushQueue();
         this.sendPacket(arg0_m23854f81c5a9148f, arg1_m23854f81c5a9148f, arg2_m23854f81c5a9148f);
      } else {
         this.pendingActions
            .add(arg3_mc2b112715a098aa5 -> arg3_mc2b112715a098aa5.sendPacket(arg0_m23854f81c5a9148f, arg1_m23854f81c5a9148f, arg2_m23854f81c5a9148f));
      }
   }

   protected void channelRead0(ChannelHandlerContext arg0_m32c386f0322fc152, Packet<?> arg1_m32c386f0322fc152) {
      if (this.channel.isOpen()) {
         boolean local3_1_m32c386f0322fc152 = BotSessionManager.getInstance().isForegroundConnection(this);
         sg.ClientTraceLog.recordReceived(local3_1_m32c386f0322fc152, arg1_m32c386f0322fc152);
         if (local3_1_m32c386f0322fc152) {
            EventPacket local4_2_m32c386f0322fc152 = new EventPacket(EventPacket.PacketAction.RECEIVE, arg1_m32c386f0322fc152);
            BotSessionManager.getInstance().runInNetworkSessionContext(this, () -> BritvaClient.getInstance().getEventBus().post(local4_2_m32c386f0322fc152));
            if (local4_2_m32c386f0322fc152.isCancelled()) {
               sg.ClientTraceLog.recordCancelled(arg1_m32c386f0322fc152);
               return;
            }
         } else {
            BotSessionManager.getInstance().dispatchReceivedPacket(this, arg1_m32c386f0322fc152);
         }

         PacketListener local4_6_m32c386f0322fc152 = this.packetListener;
         if (local4_6_m32c386f0322fc152 == null) {
            throw new IllegalStateException("Received a packet before the packet listener was initialized");
         }

         if (local4_6_m32c386f0322fc152.shouldHandleMessage(arg1_m32c386f0322fc152)) {
            try {
               this.baritonePacketReceive(arg1_m32c386f0322fc152, EventState.PRE);
               genericsFtw(arg1_m32c386f0322fc152, local4_6_m32c386f0322fc152);
            } catch (RunningOnDifferentThreadException var6) {
            } catch (RejectedExecutionException local5_12_m32c386f0322fc152) {
               this.disconnect(Component.translatable("multiplayer.disconnect.server_shutdown"));
            } catch (ClassCastException local5_15_m32c386f0322fc152) {
               LOGGER.error("Received {} that couldn't be processed", arg1_m32c386f0322fc152.getClass(), local5_15_m32c386f0322fc152);
               this.disconnect(Component.translatable("multiplayer.disconnect.invalid_packet"));
            }

            this.receivedPackets++;
         }
      }

      if (this.channel.isOpen()) {
         this.baritonePacketReceive(arg1_m32c386f0322fc152, EventState.POST);
      }
   }

   private static ChannelOutboundHandler createFrameEncoder(boolean arg0_m07336356f947cacc) {
      return arg0_m07336356f947cacc ? new LocalFrameEncoder() : new Varint21LengthFieldPrepender();
   }

   private void flush() {
      if (this.channel.eventLoop().inEventLoop()) {
         this.channel.flush();
      } else {
         this.channel.eventLoop().execute(() -> this.channel.flush());
      }
   }

   public SocketAddress getRemoteAddress() {
      return this.address;
   }

   public void setEncryptionKey(Cipher arg0_me0cd5c379fcdcbfb, Cipher arg1_me0cd5c379fcdcbfb) {
      this.encrypted = true;
      this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(arg0_me0cd5c379fcdcbfb));
      this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(arg1_me0cd5c379fcdcbfb));
   }

   public static ChannelInboundHandler createFrameDecoder(@Nullable BandwidthDebugMonitor arg0_m3e48c360f02cd7b1, boolean arg1_m3e48c360f02cd7b1) {
      if (!arg1_m3e48c360f02cd7b1) {
         return new Varint21FrameDecoder(arg0_m3e48c360f02cd7b1);
      } else {
         return arg0_m3e48c360f02cd7b1 != null ? new MonitoredLocalFrameDecoder(arg0_m3e48c360f02cd7b1) : new LocalFrameDecoder();
      }
   }

   public static ChannelFuture connect(InetSocketAddress arg0_m033630980eb7e312, boolean arg1_m033630980eb7e312, final Connection arg2_m033630980eb7e312) {
      Class<? extends SocketChannel> local3_1_m033630980eb7e312;
      EventLoopGroup local4_2_m033630980eb7e312;
      if (Epoll.isAvailable() && arg1_m033630980eb7e312) {
         local3_1_m033630980eb7e312 = EpollSocketChannel.class;
         local4_2_m033630980eb7e312 = NETWORK_EPOLL_WORKER_GROUP.get();
      } else {
         local3_1_m033630980eb7e312 = NioSocketChannel.class;
         local4_2_m033630980eb7e312 = NETWORK_WORKER_GROUP.get();
      }

      return new Bootstrap()
         .group(local4_2_m033630980eb7e312)
         .handler(
            new ChannelInitializer<Channel>() {
               @Override
               protected void initChannel(Channel var1) {
                  sg.ProxyConfig var2 = sg.ProxyState.selectedProxy;
                  if (sg.ProxyState.enabled) {
                     sg.ProxyState.connectedProxy = var2;
                     if (var2.type == sg.ProxyConfig.ProxyType.SOCKS5) {
                        var1.pipeline()
                           .addFirst(
                              new Socks5ProxyHandler(
                                 new InetSocketAddress(var2.getHost(), var2.getPort()), var2.username.isEmpty() ? null : var2.username, var2.password.isEmpty() ? null : var2.password
                              )
                           );
                     } else {
                        var1.pipeline().addFirst(new Socks4ProxyHandler(new InetSocketAddress(var2.getHost(), var2.getPort()), var2.username.isEmpty() ? null : var2.username));
                     }
                  } else {
                     sg.ProxyState.connectedProxy = new sg.ProxyConfig();
                  }

                  if (sg.ProxyState.proxyButton != null) {
                     sg.ProxyState.proxyButton.setMessage(Component.literal("Proxy: " + sg.ProxyState.getConnectedHostLabel()));
                  }

                  try {
                     var1.config().setOption(ChannelOption.TCP_NODELAY, true);
                  } catch (ChannelException var4) {
                  }

                  ChannelPipeline var3 = var1.pipeline().addLast("timeout", new ReadTimeoutHandler(30));
                  Connection.configureSerialization(var3, PacketFlow.CLIENTBOUND, false, arg2_m033630980eb7e312.bandwidthDebugMonitor);
                  arg2_m033630980eb7e312.configurePacketHandler(var3);
               }
            }
         )
         .channel(local3_1_m033630980eb7e312)
         .connect(arg0_m033630980eb7e312.getAddress(), arg0_m033630980eb7e312.getPort());
   }

   @Nullable
   public DisconnectionDetails getDisconnectionDetails() {
      return this.disconnectionDetails;
   }

   public void setListenerForServerboundHandshake(PacketListener arg0_m40b254636683330e) {
      if (this.packetListener != null) {
         throw new IllegalStateException("Listener already set");
      }

      if (this.receiving == PacketFlow.SERVERBOUND
         && arg0_m40b254636683330e.flow() == PacketFlow.SERVERBOUND
         && arg0_m40b254636683330e.protocol() == INITIAL_PROTOCOL.id()) {
         this.packetListener = arg0_m40b254636683330e;
      } else {
         throw new IllegalStateException("Invalid initial listener");
      }
   }

   public void setBandwidthLogger(LocalSampleLogger arg0_m28bcaf3fc96a8042) {
      this.bandwidthDebugMonitor = new BandwidthDebugMonitor(arg0_m28bcaf3fc96a8042);
   }

   public void initiateServerboundStatusConnection(String arg0_m129fc76c7123e0bd, int arg1_m129fc76c7123e0bd, ClientStatusPacketListener arg2_m129fc76c7123e0bd) {
      this.initiateServerboundConnection(
         arg0_m129fc76c7123e0bd, arg1_m129fc76c7123e0bd, StatusProtocols.SERVERBOUND, StatusProtocols.CLIENTBOUND, arg2_m129fc76c7123e0bd, ClientIntent.STATUS
      );
   }

   protected void tickSecond() {
      this.averageSentPackets = Mth.lerp(0.75F, this.sentPackets, this.averageSentPackets);
      this.averageReceivedPackets = Mth.lerp(0.75F, this.receivedPackets, this.averageReceivedPackets);
      this.sentPackets = 0;
      this.receivedPackets = 0;
   }

   private static String outboundHandlerName(boolean arg0_meffb69514730a4c3) {
      return arg0_meffb69514730a4c3 ? "encoder" : "outbound_config";
   }

   private void doSendPacket(Packet<?> arg0_m45ef65db962ad19a, @Nullable PacketSendListener arg1_m45ef65db962ad19a, boolean arg2_m45ef65db962ad19a) {
      ChannelFuture local4_3_m45ef65db962ad19a = arg2_m45ef65db962ad19a
         ? this.channel.writeAndFlush(arg0_m45ef65db962ad19a)
         : this.channel.write(arg0_m45ef65db962ad19a);
      if (arg1_m45ef65db962ad19a != null) {
         local4_3_m45ef65db962ad19a.addListener(arg1_m878390175018b46a -> {
            if (arg1_m878390175018b46a.isSuccess()) {
               arg1_m45ef65db962ad19a.onSuccess();
            } else {
               Packet<?> local3_2_m878390175018b46a = arg1_m45ef65db962ad19a.onFailure();
               if (local3_2_m878390175018b46a != null) {
                  ChannelFuture local4_3_m878390175018b46a = this.channel.writeAndFlush(local3_2_m878390175018b46a);
                  local4_3_m878390175018b46a.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
               }
            }
         });
      }

      local4_3_m45ef65db962ad19a.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public static void configureInMemoryPipeline(ChannelPipeline arg0_m5875a8ea202482f4, PacketFlow arg1_m5875a8ea202482f4) {
      configureSerialization(arg0_m5875a8ea202482f4, arg1_m5875a8ea202482f4, true, null);
   }

   public <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundPlayConnection(
      String arg0_mfe02a1d58902a225,
      int arg1_mfe02a1d58902a225,
      ProtocolInfo<S> arg2_mfe02a1d58902a225,
      ProtocolInfo<C> arg3_mfe02a1d58902a225,
      C arg4_mfe02a1d58902a225,
      boolean arg5_mfe02a1d58902a225
   ) {
      this.initiateServerboundConnection(
         arg0_mfe02a1d58902a225,
         arg1_mfe02a1d58902a225,
         arg2_mfe02a1d58902a225,
         arg3_mfe02a1d58902a225,
         arg4_mfe02a1d58902a225,
         arg5_mfe02a1d58902a225 ? ClientIntent.TRANSFER : ClientIntent.LOGIN
      );
   }

   public float getAverageReceivedPackets() {
      return this.averageReceivedPackets;
   }

   private static void syncAfterConfigurationChange(ChannelFuture arg0_m02a113c1cddb4912) {
      try {
         arg0_m02a113c1cddb4912.syncUninterruptibly();
      } catch (Exception local1_3_m02a113c1cddb4912) {
         if (!(local1_3_m02a113c1cddb4912 instanceof ClosedChannelException)) {
            throw local1_3_m02a113c1cddb4912;
         }

         LOGGER.info("Connection closed during protocol change");
      }
   }

   public void handleDisconnection() {
      if (this.channel != null && !this.channel.isOpen()) {
         if (this.disconnectionHandled) {
            LOGGER.warn("handleDisconnection() called twice");
         } else {
            this.disconnectionHandled = true;
            PacketListener local1_2_m665fa851a2bbfa6f = this.getPacketListener();
            PacketListener local2_5_m665fa851a2bbfa6f = local1_2_m665fa851a2bbfa6f != null ? local1_2_m665fa851a2bbfa6f : this.disconnectListener;
            if (local2_5_m665fa851a2bbfa6f != null) {
               DisconnectionDetails local3_6_m665fa851a2bbfa6f = Objects.requireNonNullElseGet(
                  this.getDisconnectionDetails(), () -> new DisconnectionDetails(Component.translatable("multiplayer.disconnect.generic"))
               );
               local2_5_m665fa851a2bbfa6f.onDisconnect(local3_6_m665fa851a2bbfa6f);
            }
         }
      }
   }

   public void send(Packet<?> arg0_m8c802786e2b6b885, @Nullable PacketSendListener arg1_m8c802786e2b6b885, boolean arg2_m8c802786e2b6b885) {
      if (this.isConnected()) {
         this.flushQueue();
         this.sendPacket(arg0_m8c802786e2b6b885, arg1_m8c802786e2b6b885, arg2_m8c802786e2b6b885);
      } else {
         this.pendingActions
            .add(arg3_m63ec784cc7ec9e1e -> arg3_m63ec784cc7ec9e1e.sendPacket(arg0_m8c802786e2b6b885, arg1_m8c802786e2b6b885, arg2_m8c802786e2b6b885));
      }
   }

   public float getAverageSentPackets() {
      return this.averageSentPackets;
   }

   public String getLoggableAddress(boolean arg0_m905ebed9d88e4c73) {
      if (this.address == null) {
         return "local";
      } else {
         return arg0_m905ebed9d88e4c73 ? this.address.toString() : "IP hidden";
      }
   }

   private void validateListener(ProtocolInfo<?> arg0_m146d1a807e0ee8ff, PacketListener arg1_m146d1a807e0ee8ff) {
      Validate.notNull(arg1_m146d1a807e0ee8ff, "packetListener");
      PacketFlow local3_1_m146d1a807e0ee8ff = arg1_m146d1a807e0ee8ff.flow();
      if (local3_1_m146d1a807e0ee8ff != this.receiving) {
         throw new IllegalStateException(
            "Trying to set listener for wrong side: connection is " + this.receiving + ", but listener is " + local3_1_m146d1a807e0ee8ff
         );
      }

      ConnectionProtocol local4_3_m146d1a807e0ee8ff = arg1_m146d1a807e0ee8ff.protocol();
      if (arg0_m146d1a807e0ee8ff.id() != local4_3_m146d1a807e0ee8ff) {
         throw new IllegalStateException("Listener protocol (" + local4_3_m146d1a807e0ee8ff + ") does not match requested one " + arg0_m146d1a807e0ee8ff);
      }
   }

   public void tick() {
      this.flushQueue();
      if (this.packetListener instanceof TickablePacketListener local1_1_madcda7d895cd0213) {
         local1_1_madcda7d895cd0213.tick();
      }

      if (!this.isConnected() && !this.disconnectionHandled) {
         this.handleDisconnection();
      }

      if (this.channel != null) {
         this.channel.flush();
      }

      if (this.tickCount++ % 20 == 0) {
         this.tickSecond();
      }

      if (this.bandwidthDebugMonitor != null) {
         this.bandwidthDebugMonitor.tick();
      }
   }

   @Override
   public void channelInactive(ChannelHandlerContext arg0_m2b16e4e78d0638ab) {
      this.disconnect(Component.translatable("disconnect.endOfStream"));
   }

   @Override
   public void channelActive(ChannelHandlerContext arg0_md2e9bd3f0a511d66) throws Exception {
      super.channelActive(arg0_md2e9bd3f0a511d66);
      this.channel = arg0_md2e9bd3f0a511d66.channel();
      this.address = this.channel.remoteAddress();
      if (this.delayedDisconnect != null) {
         this.disconnect(this.delayedDisconnect);
      }
   }

   public void initiateServerboundPlayConnection(String arg0_md7888d4c666b02cd, int arg1_md7888d4c666b02cd, ClientLoginPacketListener arg2_md7888d4c666b02cd) {
      this.initiateServerboundConnection(
         arg0_md7888d4c666b02cd, arg1_md7888d4c666b02cd, net.minecraft.network.protocol.login.LoginProtocols.SERVERBOUND, net.minecraft.network.protocol.login.LoginProtocols.CLIENTBOUND, arg2_md7888d4c666b02cd, ClientIntent.LOGIN
      );
   }

   private void flushQueue() {
      if (this.channel != null && this.channel.isOpen()) {
         Consumer<Connection> local2_2_mda01b8ac5866418c;
         synchronized (this.pendingActions) {
            while ((local2_2_mda01b8ac5866418c = this.pendingActions.poll()) != null) {
               local2_2_mda01b8ac5866418c.accept(this);
            }
         }
      }
   }

   public boolean isEncrypted() {
      return this.encrypted;
   }

   public <T extends PacketListener> void setupInboundProtocol(ProtocolInfo<T> arg0_m072cfb6a03239286, T arg1_m072cfb6a03239286) {
      this.validateListener(arg0_m072cfb6a03239286, arg1_m072cfb6a03239286);
      if (arg0_m072cfb6a03239286.flow() != this.getReceiving()) {
         throw new IllegalStateException("Invalid inbound protocol: " + arg0_m072cfb6a03239286.id());
      }

      this.packetListener = arg1_m072cfb6a03239286;
      this.disconnectListener = null;
      UnconfiguredPipelineHandler.InboundConfigurationTask local3_2_m072cfb6a03239286 = UnconfiguredPipelineHandler.setupInboundProtocol(arg0_m072cfb6a03239286);
      BundlerInfo local4_3_m072cfb6a03239286 = arg0_m072cfb6a03239286.bundlerInfo();
      if (local4_3_m072cfb6a03239286 != null) {
         PacketBundlePacker local5_4_m072cfb6a03239286 = new PacketBundlePacker(local4_3_m072cfb6a03239286);
         local3_2_m072cfb6a03239286 = local3_2_m072cfb6a03239286.andThen(
            arg1_mfab73f96795bb29c -> arg1_mfab73f96795bb29c.pipeline().addAfter("decoder", "bundler", local5_4_m072cfb6a03239286)
         );
      }

      syncAfterConfigurationChange(this.channel.writeAndFlush(local3_2_m072cfb6a03239286));
   }

   public static Connection connectToServer(
      InetSocketAddress arg0_m8da64a6af336846a, boolean arg1_m8da64a6af336846a, @Nullable LocalSampleLogger arg2_m8da64a6af336846a
   ) {
      Connection local3_1_m8da64a6af336846a = new Connection(PacketFlow.CLIENTBOUND);
      if (arg2_m8da64a6af336846a != null) {
         local3_1_m8da64a6af336846a.setBandwidthLogger(arg2_m8da64a6af336846a);
      }

      ChannelFuture local4_3_m8da64a6af336846a = connect(arg0_m8da64a6af336846a, arg1_m8da64a6af336846a, local3_1_m8da64a6af336846a);
      local4_3_m8da64a6af336846a.syncUninterruptibly();
      return local3_1_m8da64a6af336846a;
   }

   public boolean isConnecting() {
      return this.channel == null;
   }
}
