package britva.client.bot;

import baritone.api.IBaritone;
import britva.client.chat.ClientChat;
import com.mojang.authlib.GameProfile;
import java.net.InetSocketAddress;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import sg.BotLoginPacketListener;
import sg.ProxyConfig;
import sg.ProxyState;
import sg.BotConfigStore;
import sg.ClientConsoleLog;
import sg.BotAccountConfig;

public class BotSession {
   public static int defaultBackgroundViewDistance = 2;
   private ClientLevel previousLevel;
   private int transitionTargetX;
   private int transitionTargetY;
   private int transitionTargetZ;
   private long transitionDeadline;
   private static final Minecraft minecraft = Minecraft.getInstance();
   private final String nickname;
   private final String password;
   private final User user;
   private Connection connection;
   private ClientLevel rawLevel;
   private LocalPlayer rawPlayer;
   private MultiPlayerGameMode rawGameMode;
   private Entity rawCameraEntity;
   private ClientPacketListener rawPacketListener;
   private Gui gui;
   private Screen rawScreen;
   private boolean hub;
   private boolean timedBossBarVisible;
   private String bossText = "";
   private IBaritone baritone;
   private final Set<String> ownedModuleNames = new CopyOnWriteArraySet<>();
   private boolean controlled;
   private boolean primaryAccount;
   private boolean storedBooleanValue;
   private boolean idleLookEnabled;
   private boolean followControlledPlayer;
   private boolean controlSwitchPending;
   private long playerReadyAt;
   private long connectStartedAt;
   private long lastMovementPacketAt;
   private long lastConnectionWaitLogAt;
   private long storedLongValue;
   private int processedPacketCount;
   private long lastTickTraceAt;
   private double lastTracedX;
   private double lastTracedZ;
   private int tickCount;
   private int teleportCount;
   private Boolean resourcePackAccepted;
   private Inventory cachedInventory;
   private long inventoryFallbackStartedAt;
   private boolean idleLookActive;
   private float idleLookYaw;
   private float idleLookPitch;
   private long nextIdleLookAt;
   private boolean liteMode;
   private int temporaryViewDistance;
   private long temporaryViewDistanceChangedAt;
   private final ArrayDeque<double[]> positionHistory = new ArrayDeque<>();
   private long lastTeleportAt;
   private static final Object PROXY_OVERRIDE_LOCK = new Object();
   private static final long EMPTY_INVENTORY_FALLBACK_MILLIS = 3000L;
   private static final long ABSENT_PLAYER_INVENTORY_FALLBACK_MILLIS = 3000L;
   private static final long TEMPORARY_VIEW_DISTANCE_TIMEOUT_MILLIS = 6000L;
   private static final long TEMPORARY_VIEW_DISTANCE_MIN_WAIT_MILLIS = 400L;
   private static final double POSITION_HISTORY_MILLIS = 4000.0;
   private static final String STOP_MESSAGE = "Bot stopped";
   private static final String SERVER_COMMAND_PREFIX = "/";
   private static final String HELLO_SENT_MESSAGE = "рукопожатие и ник отправлены";

   public String getPassword() {
      return this.password;
   }

   public boolean isFollowingControlledPlayer() {
      return this.followControlledPlayer;
   }

   public long getConnectStartedAt() {
      return this.connectStartedAt;
   }

   public boolean isHub() {
      return this.controlled ? BossHealthOverlay.isHub : this.hub;
   }

   public void setCameraEntity(Entity cameraEntity) {
      this.rawCameraEntity = cameraEntity;
   }

   public void sendChatOrCommand(String text) {
      if (this.rawPacketListener != null && this.isConnected()) {
         BotSessionManager.getInstance().runInSessionContext(this, () -> {
            if (text.startsWith(SERVER_COMMAND_PREFIX)) {
               this.rawPacketListener.sendCommand(text.substring(1));
            } else {
               this.rawPacketListener.sendChat(text);
            }
         });
      } else {
         ClientChat.send("§c[Bot] " + this.nickname + " не в сети");
      }
   }

   public void incrementTickCount() {
      this.tickCount++;
   }

   public Screen getScreen() {
      return this.controlled ? BotSessionManager.getInstance().getForegroundScreen() : this.rawScreen;
   }

   public void setPlayerReadyAt(long playerReadyAt) {
      this.playerReadyAt = playerReadyAt;
   }

   public Screen getRawScreen() {
      return this.rawScreen;
   }

   public boolean isControlled() {
      return this.controlled;
   }

   public void setFollowControlledPlayer(boolean followControlledPlayer) {
      this.followControlledPlayer = followControlledPlayer;
   }

   public BotSession(String nickname, String password) {
      this.nickname = nickname;
      this.password = password == null ? "" : password;
      User primaryUser = minecraft.getUser();
      this.user = new User(
         nickname,
         UUIDUtil.createOfflinePlayerUUID(nickname),
         primaryUser.getAccessToken(),
         primaryUser.getXuid(),
         primaryUser.getClientId(),
         primaryUser.getType()
      );
   }

   public GameProfile getGameProfile() {
      return new GameProfile(this.user.getProfileId(), this.nickname);
   }

   public String getNickname() {
      return this.nickname;
   }

   public void setBaritone(IBaritone baritone) {
      this.baritone = baritone;
   }

   public long getPlayerReadyAt() {
      return this.playerReadyAt;
   }

   public void recordTeleport() {
      this.teleportCount++;
      this.lastTeleportAt = System.currentTimeMillis();
   }

   public void setConnection(Connection connection) {
      this.connection = connection;
   }

   public void setStoredLongValue(long value) {
      this.storedLongValue = value;
   }

   public void setLastMovementPacketAt(long lastMovementPacketAt) {
      this.lastMovementPacketAt = lastMovementPacketAt;
   }

   public void setProcessedPacketCount(int processedPacketCount) {
      this.processedPacketCount = processedPacketCount;
   }

   public boolean isPrimaryAccount() {
      return this.primaryAccount;
   }

   public double getLastTracedX() {
      return this.lastTracedX;
   }

   public Entity getRawCameraEntity() {
      return this.rawCameraEntity;
   }

   public void setLastTracedX(double lastTracedX) {
      this.lastTracedX = lastTracedX;
   }

   public void setLastConnectionWaitLogAt(long lastConnectionWaitLogAt) {
      this.lastConnectionWaitLogAt = lastConnectionWaitLogAt;
   }

   public ClientPacketListener getRawPacketListener() {
      return this.rawPacketListener;
   }

   public Boolean getResourcePackAccepted() {
      return this.resourcePackAccepted;
   }

   public boolean isControlSwitchPending() {
      return this.controlSwitchPending;
   }

   public Gui getGui() {
      return this.gui;
   }

   public long getLastTickTraceAt() {
      return this.lastTickTraceAt;
   }

   public long getLastMovementPacketAt() {
      return this.lastMovementPacketAt;
   }

   public void recordPosition(double x, double y, double z) {
      long now = System.currentTimeMillis();
      this.positionHistory.addLast(new double[]{x, y, z, now});

      while (this.positionHistory.size() > 16 || !this.positionHistory.isEmpty() && now - ((double[])this.positionHistory.peekFirst())[3] > POSITION_HISTORY_MILLIS) {
         this.positionHistory.removeFirst();
      }
   }

   public int getTemporaryViewDistance() {
      return this.temporaryViewDistance;
   }

   public MultiPlayerGameMode getRawGameMode() {
      return this.rawGameMode;
   }

   public IBaritone getBaritone() {
      return this.baritone;
   }

   public Inventory getInventory() {
      LocalPlayer player = this.getPlayer();
      if (player != null) {
         Inventory currentInventory = player.getInventory();
         if (this.cachedInventory != null && this.cachedInventory != currentInventory && isInventoryEmpty(currentInventory) && !isInventoryEmpty(this.cachedInventory)) {
            if (this.inventoryFallbackStartedAt == 0L) {
               this.inventoryFallbackStartedAt = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() - this.inventoryFallbackStartedAt <= EMPTY_INVENTORY_FALLBACK_MILLIS) {
               return this.cachedInventory;
            }
         }

         this.cachedInventory = currentInventory;
         this.inventoryFallbackStartedAt = 0L;
         return this.cachedInventory;
      } else {
         if (this.inventoryFallbackStartedAt == 0L) {
            this.inventoryFallbackStartedAt = System.currentTimeMillis();
         }

         if (System.currentTimeMillis() - this.inventoryFallbackStartedAt > ABSENT_PLAYER_INVENTORY_FALLBACK_MILLIS) {
            this.cachedInventory = null;
         }

         return this.cachedInventory;
      }
   }

   public MultiPlayerGameMode getGameMode() {
      return this.controlled ? BotSessionManager.getInstance().getForegroundGameMode() : this.rawGameMode;
   }

   public ClientLevel getLevel() {
      return this.controlled ? BotSessionManager.getInstance().getForegroundLevel() : this.rawLevel;
   }

   public void setIdleLookRotation(float idleLookYaw, float idleLookPitch) {
      this.idleLookYaw = idleLookYaw;
      this.idleLookPitch = idleLookPitch;
   }

   public boolean ownsModule(String moduleName) {
      return this.ownedModuleNames.contains(moduleName.toLowerCase());
   }

   public void setLastTracedZ(double lastTracedZ) {
      this.lastTracedZ = lastTracedZ;
   }

   public void setTimedBossBarVisible(boolean timedBossBarVisible) {
      this.timedBossBarVisible = timedBossBarVisible;
   }

   public boolean isLiteMode() {
      return this.liteMode;
   }

   public void setIdleLookActive(boolean idleLookActive) {
      this.idleLookActive = idleLookActive;
   }

   public boolean isLevelTransitionReady(long now) {
      if (this.transitionDeadline == 0L) {
         return false;
      } else if (now > this.transitionDeadline) {
         this.clearLevelTransition();
         return false;
      } else {
         return this.rawPlayer != null && this.rawLevel != null && this.rawLevel != this.previousLevel;
      }
   }

   public boolean isTimedBossBarVisible() {
      return this.timedBossBarVisible;
   }

   public void setBossText(String bossText) {
      this.bossText = bossText == null ? "" : bossText;
   }

   public LocalPlayer getPlayer() {
      return this.controlled ? BotSessionManager.getInstance().getForegroundPlayer() : this.rawPlayer;
   }

   public Set<String> getOwnedModules() {
      return this.ownedModuleNames;
   }

   public void connect(String serverAddress) {
      BotSessionManager.logSession(this.nickname, "резолв адреса " + serverAddress);
      this.connectStartedAt = System.currentTimeMillis();
      Util.ioPool()
         .execute(
            () -> {
               try {
                  ServerAddress parsedAddress = ServerAddress.parseString(serverAddress);
                  Optional<InetSocketAddress> resolvedAddress = ServerNameResolver.DEFAULT
                     .resolveAddress(parsedAddress)
                     .map(ResolvedServerAddress::asInetSocketAddress);
                  if (resolvedAddress.isEmpty()) {
                     BotSessionManager.logSession(this.nickname, "§cне удалось разрезолвить " + serverAddress);
                     return;
                  }

                  InetSocketAddress socketAddress = resolvedAddress.get();
                  BotSessionManager.logSession(this.nickname, "коннект на " + socketAddress);
                  Connection newConnection = this.connectWithConfiguredProxy(socketAddress);
                  this.connection = newConnection;
                  BotSessionManager.getInstance().registerConnection(newConnection, this);
                  newConnection.initiateServerboundPlayConnection(
                     parsedAddress.getHost(), parsedAddress.getPort(), new sg.BotLoginPacketListener(this, newConnection)
                  );
                  newConnection.send(new ServerboundHelloPacket(this.nickname, this.user.getProfileId()));
                  BotSessionManager.logSession(this.nickname, HELLO_SENT_MESSAGE);
               } catch (Exception connectFailure) {
                  sg.ClientConsoleLog.error("bot " + this.nickname + " connect: " + connectFailure);
                  BotSessionManager.logSession(this.nickname, "§cошибка подключения: " + connectFailure);
                  minecraft.execute(this::stop);
               }
            }
         );
   }

   public void stop() {
      if (this.connection != null) {
         BotSessionManager.getInstance().unregisterConnection(this.connection);
         if (this.connection.isConnected()) {
            this.connection.disconnect(Component.literal(STOP_MESSAGE));
         }
      }

      this.connection = null;
      this.rawPacketListener = null;
      this.rawLevel = null;
      this.rawPlayer = null;
      this.rawGameMode = null;
      this.rawCameraEntity = null;
      this.storedBooleanValue = false;
      this.controlled = false;
   }

   public boolean isRawHub() {
      return this.hub;
   }

   public void setLastTickTraceAt(long lastTickTraceAt) {
      this.lastTickTraceAt = lastTickTraceAt;
   }

   public long getLastTeleportAt() {
      return this.lastTeleportAt;
   }

   public void sendClientInformation() {
      if (this.connection != null && this.connection.isConnected()) {
         try {
            this.connection.send(new ServerboundClientInformationPacket(BotSessionManager.getInstance().buildSessionClientInformation(this)));
         } catch (Exception informationFailure) {
            sg.ClientConsoleLog.error("bot " + this.nickname + " view distance: " + informationFailure);
         }
      }
   }

   public long getNextIdleLookAt() {
      return this.nextIdleLookAt;
   }

   public void setPlayer(LocalPlayer player) {
      this.rawPlayer = player;
   }

   public boolean isConnected() {
      return this.connection != null && this.connection.isConnected();
   }

   public float getIdleLookPitch() {
      return this.idleLookPitch;
   }

   public ClientLevel getRawLevel() {
      return this.rawLevel;
   }

   public int takeTeleportCount() {
      int count = this.teleportCount;
      this.teleportCount = 0;
      return count;
   }

   public void clearTemporaryViewDistance() {
      if (this.temporaryViewDistance != 0) {
         this.temporaryViewDistance = 0;
         this.sendClientInformation();
      }
   }

   public int getTransitionTargetZ() {
      return this.transitionTargetZ;
   }

   public long getLastConnectionWaitLogAt() {
      return this.lastConnectionWaitLogAt;
   }

   public boolean claimModule(String moduleName) {
      return this.ownedModuleNames.add(moduleName.toLowerCase());
   }

   public void setTemporaryViewDistance(int viewDistance) {
      if (this.temporaryViewDistance != viewDistance) {
         this.temporaryViewDistance = viewDistance;
         this.temporaryViewDistanceChangedAt = System.currentTimeMillis();
         this.sendClientInformation();
      }
   }

   public boolean releaseModule(String moduleName) {
      return this.ownedModuleNames.remove(moduleName.toLowerCase());
   }

   public void setNextIdleLookAt(long nextIdleLookAt) {
      this.nextIdleLookAt = nextIdleLookAt;
   }

   private static boolean isInventoryEmpty(Inventory inventory) {
      for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
         if (!inventory.getItem(slot).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public boolean isIdleLookEnabled() {
      return this.idleLookEnabled;
   }

   public long getStoredLongValue() {
      return this.storedLongValue;
   }

   public User getUser() {
      return this.user;
   }

   public void setHub(boolean hub) {
      this.hub = hub;
   }

   public boolean getStoredBooleanValue() {
      return this.storedBooleanValue;
   }

   public void setIdleLookEnabled(boolean idleLookEnabled) {
      this.idleLookEnabled = idleLookEnabled;
   }

   public void clearLevelTransition() {
      this.transitionDeadline = 0L;
      this.previousLevel = null;
   }

   public void setPacketListener(ClientPacketListener packetListener) {
      this.rawPacketListener = packetListener;
   }

   public void setControlled(boolean controlled) {
      this.controlled = controlled;
   }

   public List<double[]> recentPositions(long maximumAgeMillis) {
      long now = System.currentTimeMillis();
      List<double[]> recentPositions = new ArrayList<>();

      for (double[] positionSample : this.positionHistory) {
         if (now - positionSample[3] <= maximumAgeMillis) {
            recentPositions.add(positionSample);
         }
      }

      return recentPositions;
   }

   public void setLiteMode(boolean liteMode) {
      this.liteMode = liteMode;
   }

   public boolean areNearbyChunksReady() {
      if (this.temporaryViewDistance == 0) {
         return true;
      }

      long elapsedMillis = System.currentTimeMillis() - this.temporaryViewDistanceChangedAt;
      if (elapsedMillis > TEMPORARY_VIEW_DISTANCE_TIMEOUT_MILLIS) {
         return true;
      }

      if (elapsedMillis < TEMPORARY_VIEW_DISTANCE_MIN_WAIT_MILLIS) {
         return false;
      }

      LocalPlayer player = this.getPlayer();
      ClientLevel level = this.getLevel();
      if (player != null && level != null) {
         int playerChunkX = player.blockPosition().getX() >> 4;
         int playerChunkZ = player.blockPosition().getZ() >> 4;
         int totalChunks = 0;
         int loadedChunks = 0;

         for (int chunkOffsetX = -4; chunkOffsetX <= 4; chunkOffsetX++) {
            for (int chunkOffsetZ = -4; chunkOffsetZ <= 4; chunkOffsetZ++) {
               totalChunks++;
               if (level.getChunkSource()
                  .hasChunk(playerChunkX + chunkOffsetX, playerChunkZ + chunkOffsetZ)) {
                  loadedChunks++;
               }
            }
         }

         return loadedChunks * 100 >= totalChunks * 70;
      } else {
         return false;
      }
   }

   public void setScreen(Screen screen) {
      this.rawScreen = screen;
   }

   public boolean isIdleLookActive() {
      return this.idleLookActive;
   }

   public LocalPlayer getRawPlayer() {
      return this.rawPlayer;
   }

   public int getTransitionTargetX() {
      return this.transitionTargetX;
   }

   private Connection connectWithConfiguredProxy(InetSocketAddress socketAddress) {
      sg.BotAccountConfig accountConfig = sg.BotConfigStore.getInstance().find(this.nickname);
      if (accountConfig != null && accountConfig.hasProxy()) {
         synchronized (PROXY_OVERRIDE_LOCK) {
            boolean previousProxyEnabled = sg.ProxyState.enabled;
            sg.ProxyConfig previousProxy = sg.ProxyState.selectedProxy;

            Connection connection;
            try {
               sg.ProxyState.selectedProxy = new sg.ProxyConfig(
                  accountConfig.socks4, accountConfig.proxyAddress, accountConfig.proxyUsername, accountConfig.proxyPassword
               );
               sg.ProxyState.enabled = true;
               BotSessionManager.logSession(this.nickname, "через прокси " + accountConfig.proxyDisplay());
               connection = Connection.connectToServer(socketAddress, minecraft.options.useNativeTransport(), null);
            } finally {
               sg.ProxyState.selectedProxy = previousProxy;
               sg.ProxyState.enabled = previousProxyEnabled;
            }

            return connection;
         }
      } else {
         return Connection.connectToServer(socketAddress, minecraft.options.useNativeTransport(), null);
      }
   }

   public String getBossText() {
      return this.bossText;
   }

   public void setControlSwitchPending(boolean controlSwitchPending) {
      this.controlSwitchPending = controlSwitchPending;
   }

   public void setLevelTransitionTarget(
      int targetX, int targetY, int targetZ, ClientLevel previousLevel, long deadline
   ) {
      this.transitionTargetX = targetX;
      this.transitionTargetY = targetY;
      this.transitionTargetZ = targetZ;
      this.previousLevel = previousLevel;
      this.transitionDeadline = deadline;
   }

   public int getProcessedPacketCount() {
      return this.processedPacketCount;
   }

   public int takeTickCount() {
      int count = this.tickCount;
      this.tickCount = 0;
      return count;
   }

   public float getIdleLookYaw() {
      return this.idleLookYaw;
   }

   public boolean hasPendingLevelTransition() {
      return this.transitionDeadline > 0L;
   }

   public void setStoredBooleanValue(boolean value) {
      this.storedBooleanValue = value;
   }

   public double getLastTracedZ() {
      return this.lastTracedZ;
   }

   public void setGameMode(MultiPlayerGameMode gameMode) {
      this.rawGameMode = gameMode;
   }

   public Connection getConnection() {
      return this.rawPacketListener != null ? this.rawPacketListener.getConnection() : this.connection;
   }

   public void setGui(Gui gui) {
      this.gui = gui;
   }

   public void setResourcePackAccepted(boolean accepted) {
      this.resourcePackAccepted = accepted;
   }

   public int getTransitionTargetY() {
      return this.transitionTargetY;
   }

   public void setLevel(ClientLevel level) {
      this.rawLevel = level;
   }

   public void setPrimaryAccount(boolean primaryAccount) {
      this.primaryAccount = primaryAccount;
   }
}
