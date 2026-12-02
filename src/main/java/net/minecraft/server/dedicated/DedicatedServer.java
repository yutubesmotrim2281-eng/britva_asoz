package net.minecraft.server.dedicated;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.ConsoleInput;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.gui.MinecraftServerGui;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.network.ServerTextFilter;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.server.rcon.RconConsoleSource;
import net.minecraft.server.rcon.thread.QueryThreadGs4;
import net.minecraft.server.rcon.thread.RconThread;
import net.minecraft.util.Mth;
import net.minecraft.util.debugchart.DebugSampleSubscriptionTracker;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.RemoteSampleLogger;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.monitoring.jmx.MinecraftServerStatistics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;
import net.minecraft.DefaultUncaughtExceptionHandler;

public class DedicatedServer extends MinecraftServer implements ServerInterface {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int CONVERSION_RETRY_DELAY_MS = 5000;
   private static final int CONVERSION_RETRIES = 2;
   private final List<ConsoleInput> consoleInput = Collections.synchronizedList(Lists.newArrayList());
   @Nullable
   private QueryThreadGs4 queryThreadGs4;
   private final RconConsoleSource rconConsoleSource;
   @Nullable
   private RconThread rconThread;
   private final DedicatedServerSettings settings;
   @Nullable
   private MinecraftServerGui gui;
   @Nullable
   private final ServerTextFilter serverTextFilter;
   @Nullable
   private RemoteSampleLogger tickTimeLogger;
   @Nullable
   private DebugSampleSubscriptionTracker debugSampleSubscriptionTracker;
   private final ServerLinks serverLinks;

   public DedicatedServer(
      Thread arg0_m399f6648d9b1e824,
      LevelStorageSource.LevelStorageAccess arg1_m399f6648d9b1e824,
      PackRepository arg2_m399f6648d9b1e824,
      WorldStem arg3_m399f6648d9b1e824,
      DedicatedServerSettings arg4_m399f6648d9b1e824,
      DataFixer arg5_m399f6648d9b1e824,
      Services arg6_m399f6648d9b1e824,
      ChunkProgressListenerFactory arg7_m399f6648d9b1e824
   ) {
      super(
         arg0_m399f6648d9b1e824,
         arg1_m399f6648d9b1e824,
         arg2_m399f6648d9b1e824,
         arg3_m399f6648d9b1e824,
         Proxy.NO_PROXY,
         arg5_m399f6648d9b1e824,
         arg6_m399f6648d9b1e824,
         arg7_m399f6648d9b1e824
      );
      this.settings = arg4_m399f6648d9b1e824;
      this.rconConsoleSource = new RconConsoleSource(this);
      this.serverTextFilter = ServerTextFilter.createFromConfig(arg4_m399f6648d9b1e824.getProperties());
      this.serverLinks = createServerLinks(arg4_m399f6648d9b1e824);
   }

   private static ServerLinks createServerLinks(DedicatedServerSettings arg0_mb6ac9d3aa8412896) {
      Optional<URI> local1_1_mb6ac9d3aa8412896 = parseBugReportLink(arg0_mb6ac9d3aa8412896.getProperties());
      return local1_1_mb6ac9d3aa8412896.<ServerLinks>map(
            arg0_m8e5937e4ac6bd4ae -> new ServerLinks(List.of(ServerLinks.KnownLinkType.BUG_REPORT.create(arg0_m8e5937e4ac6bd4ae)))
         )
         .orElse(ServerLinks.EMPTY);
   }

   @Override
   public ServerLinks serverLinks() {
      return this.serverLinks;
   }

   @Override
   public boolean isDedicatedServer() {
      return true;
   }

   public void handleConsoleInputs() {
      while (!this.consoleInput.isEmpty()) {
         ConsoleInput local1_1_maa0db21d4cbc2bac = this.consoleInput.remove(0);
         this.getCommands().performPrefixedCommand(local1_1_maa0db21d4cbc2bac.source, local1_1_maa0db21d4cbc2bac.msg);
      }
   }

   @Override
   public boolean isLevelEnabled(Level arg0_md50f690e864e4e3a) {
      return arg0_md50f690e864e4e3a.dimension() == Level.NETHER ? this.getProperties().allowNether : true;
   }

   @Override
   public String getLevelIdName() {
      return this.storageSource.getLevelId();
   }

   @Override
   public boolean acceptsTransfers() {
      return this.settings.getProperties().acceptsTransfers;
   }

   @Override
   public SystemReport fillServerSystemReport(SystemReport arg0_m42c7bc0e3acd0379) {
      arg0_m42c7bc0e3acd0379.setDetail("Is Modded", () -> this.getModdedStatus().fullDescription());
      arg0_m42c7bc0e3acd0379.setDetail("Type", () -> "Dedicated Server (map_server.txt)");
      return arg0_m42c7bc0e3acd0379;
   }

   @Override
   public void onServerExit() {
      if (this.serverTextFilter != null) {
         this.serverTextFilter.close();
      }

      if (this.gui != null) {
         this.gui.close();
      }

      if (this.rconThread != null) {
         this.rconThread.stop();
      }

      if (this.queryThreadGs4 != null) {
         this.queryThreadGs4.stop();
      }
   }

   @Override
   public int getOperatorUserPermissionLevel() {
      return this.getProperties().opPermissionLevel;
   }

   @Override
   public boolean isSpawningMonsters() {
      return this.settings.getProperties().spawnMonsters && super.isSpawningMonsters();
   }

   @Override
   public boolean repliesToStatus() {
      return this.getProperties().enableStatus;
   }

   @Override
   public boolean logIPs() {
      return this.getProperties().logIPs;
   }

   @Override
   public boolean isSingleplayerOwner(GameProfile arg0_m61dd4680841e4e43) {
      return false;
   }

   @Override
   public int getScaledTrackingDistance(int arg0_m2da4f04883d4b976) {
      return this.getProperties().entityBroadcastRangePercentage * arg0_m2da4f04883d4b976 / 100;
   }

   @Override
   public TextFilter createTextFilterForPlayer(ServerPlayer arg0_m34a3af79a7bd65cb) {
      return this.serverTextFilter != null ? this.serverTextFilter.createContext(arg0_m34a3af79a7bd65cb.getGameProfile()) : TextFilter.DUMMY;
   }

   @Override
   public int pauseWhileEmptySeconds() {
      return this.settings.getProperties().pauseWhenEmptySeconds;
   }

   @Override
   public String getPluginNames() {
      return "";
   }

   @Override
   public int getAbsoluteMaxWorldSize() {
      return this.getProperties().maxWorldSize;
   }

   @Override
   public boolean shouldInformAdmins() {
      return this.getProperties().broadcastConsoleToOps;
   }

   @Override
   public String getServerIp() {
      return this.getLocalIp();
   }

   @Override
   public int getServerPort() {
      return this.getPort();
   }

   private void waitForRetry() {
      try {
         Thread.sleep(5000L);
      } catch (InterruptedException var2) {
      }
   }

   @Override
   public boolean isPublished() {
      return true;
   }

   @Override
   public void stopServer() {
      super.stopServer();
      Util.shutdownExecutors();
      SkullBlockEntity.clear();
   }

   @Override
   public int getCompressionThreshold() {
      return this.getProperties().networkCompressionThreshold;
   }

   @Override
   public void setPlayerIdleTimeout(int arg0_m046c2772ba0b56ee) {
      super.setPlayerIdleTimeout(arg0_m046c2772ba0b56ee);
      this.settings.update(arg1_ma843fc79592829ef -> arg1_ma843fc79592829ef.playerIdleTimeout.update(this.registryAccess(), arg0_m046c2772ba0b56ee));
   }

   @Override
   public DedicatedServerProperties getProperties() {
      return this.settings.getProperties();
   }

   @Override
   public boolean isTickTimeLoggingEnabled() {
      return this.debugSampleSubscriptionTracker.shouldLogSamples(RemoteDebugSampleType.TICK_TIME);
   }

   @Override
   public boolean isCommandBlockEnabled() {
      return this.getProperties().enableCommandBlock;
   }

   @Override
   public boolean enforceSecureProfile() {
      DedicatedServerProperties local1_1_m7fe0e3bbc12ba7e0 = this.getProperties();
      return local1_1_m7fe0e3bbc12ba7e0.enforceSecureProfile && local1_1_m7fe0e3bbc12ba7e0.onlineMode && this.services.canValidateProfileKeys();
   }

   @Override
   public void subscribeToDebugSample(ServerPlayer arg0_m9a20af91d6c48cf1, RemoteDebugSampleType arg1_m9a20af91d6c48cf1) {
      this.debugSampleSubscriptionTracker.subscribe(arg0_m9a20af91d6c48cf1, arg1_m9a20af91d6c48cf1);
   }

   @Override
   public boolean hasGui() {
      return this.gui != null;
   }

   @Override
   public int getMaxChainedNeighborUpdates() {
      return this.getProperties().maxChainedNeighborUpdates;
   }

   protected boolean convertOldUsers() {
      boolean local1_1_mb4281c4bfba13dc3 = false;

      for (int local2_2_mb4281c4bfba13dc3 = 0; !local1_1_mb4281c4bfba13dc3 && local2_2_mb4281c4bfba13dc3 <= 2; local2_2_mb4281c4bfba13dc3++) {
         if (local2_2_mb4281c4bfba13dc3 > 0) {
            LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
            this.waitForRetry();
         }

         local1_1_mb4281c4bfba13dc3 = OldUsersConverter.convertUserBanlist(this);
      }

      boolean local2_5_mb4281c4bfba13dc3 = false;

      for (int local3_6_mb4281c4bfba13dc3 = 0; !local2_5_mb4281c4bfba13dc3 && local3_6_mb4281c4bfba13dc3 <= 2; local3_6_mb4281c4bfba13dc3++) {
         if (local3_6_mb4281c4bfba13dc3 > 0) {
            LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
            this.waitForRetry();
         }

         local2_5_mb4281c4bfba13dc3 = OldUsersConverter.convertIpBanlist(this);
      }

      boolean local3_9_mb4281c4bfba13dc3 = false;

      for (int local4_10_mb4281c4bfba13dc3 = 0; !local3_9_mb4281c4bfba13dc3 && local4_10_mb4281c4bfba13dc3 <= 2; local4_10_mb4281c4bfba13dc3++) {
         if (local4_10_mb4281c4bfba13dc3 > 0) {
            LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
            this.waitForRetry();
         }

         local3_9_mb4281c4bfba13dc3 = OldUsersConverter.convertOpsList(this);
      }

      boolean local4_13_mb4281c4bfba13dc3 = false;

      for (int local5_14_mb4281c4bfba13dc3 = 0; !local4_13_mb4281c4bfba13dc3 && local5_14_mb4281c4bfba13dc3 <= 2; local5_14_mb4281c4bfba13dc3++) {
         if (local5_14_mb4281c4bfba13dc3 > 0) {
            LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
            this.waitForRetry();
         }

         local4_13_mb4281c4bfba13dc3 = OldUsersConverter.convertWhiteList(this);
      }

      boolean local5_17_mb4281c4bfba13dc3 = false;

      for (int local6_18_mb4281c4bfba13dc3 = 0; !local5_17_mb4281c4bfba13dc3 && local6_18_mb4281c4bfba13dc3 <= 2; local6_18_mb4281c4bfba13dc3++) {
         if (local6_18_mb4281c4bfba13dc3 > 0) {
            LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
            this.waitForRetry();
         }

         local5_17_mb4281c4bfba13dc3 = OldUsersConverter.convertPlayers(this);
      }

      return local1_1_mb4281c4bfba13dc3
         || local2_5_mb4281c4bfba13dc3
         || local3_9_mb4281c4bfba13dc3
         || local4_13_mb4281c4bfba13dc3
         || local5_17_mb4281c4bfba13dc3;
   }

   @Override
   public int getRateLimitPacketsPerSecond() {
      return this.getProperties().rateLimitPacketsPerSecond;
   }

   @Override
   public void forceDifficulty() {
      this.setDifficulty(this.getProperties().difficulty, true);
   }

   @Override
   public void dumpServerProperties(Path arg0_m3d7a35a4e4fd9e93) throws IOException {
      DedicatedServerProperties local2_1_m3d7a35a4e4fd9e93 = this.getProperties();

      try (Writer local3_2_m3d7a35a4e4fd9e93 = Files.newBufferedWriter(arg0_m3d7a35a4e4fd9e93)) {
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "sync-chunk-writes=%s%n", local2_1_m3d7a35a4e4fd9e93.syncChunkWrites));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "gamemode=%s%n", local2_1_m3d7a35a4e4fd9e93.gamemode));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "spawn-monsters=%s%n", local2_1_m3d7a35a4e4fd9e93.spawnMonsters));
         local3_2_m3d7a35a4e4fd9e93.write(
            String.format(Locale.ROOT, "entity-broadcast-range-percentage=%d%n", local2_1_m3d7a35a4e4fd9e93.entityBroadcastRangePercentage)
         );
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "max-world-size=%d%n", local2_1_m3d7a35a4e4fd9e93.maxWorldSize));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "view-distance=%d%n", local2_1_m3d7a35a4e4fd9e93.viewDistance));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "simulation-distance=%d%n", local2_1_m3d7a35a4e4fd9e93.simulationDistance));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "generate-structures=%s%n", local2_1_m3d7a35a4e4fd9e93.worldOptions.generateStructures()));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "use-native=%s%n", local2_1_m3d7a35a4e4fd9e93.useNativeTransport));
         local3_2_m3d7a35a4e4fd9e93.write(String.format(Locale.ROOT, "rate-limit=%d%n", local2_1_m3d7a35a4e4fd9e93.rateLimitPacketsPerSecond));
      }
   }

   @Override
   public int getSpawnProtectionRadius() {
      return this.getProperties().spawnProtection;
   }

   @Override
   public boolean shouldRconBroadcast() {
      return this.getProperties().broadcastRconToOps;
   }

   @Override
   public void endMetricsRecordingTick() {
      super.endMetricsRecordingTick();
      this.debugSampleSubscriptionTracker.tick(this.getTickCount());
   }

   public void storeUsingWhiteList(boolean arg0_m3ba57d55b0f1cbf7) {
      this.settings.update(arg1_m32f6c231c9ed99be -> arg1_m32f6c231c9ed99be.whiteList.update(this.registryAccess(), arg0_m3ba57d55b0f1cbf7));
   }

   @Override
   public boolean isEpollEnabled() {
      return this.getProperties().useNativeTransport;
   }

   @Override
   public int getFunctionCompilationLevel() {
      return this.getProperties().functionPermissionLevel;
   }

   @Override
   public boolean hidesOnlinePlayers() {
      return this.getProperties().hideOnlinePlayers;
   }

   public DedicatedPlayerList getPlayerList() {
      return (DedicatedPlayerList)super.getPlayerList();
   }

   @Override
   public boolean initServer() throws IOException {
      Thread local1_1_m918916500e7a101a = new Thread("Server console handler") {
         @Override
         public void run() {
            BufferedReader var1 = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

            String var2;
            try {
               while (!DedicatedServer.this.isStopped() && DedicatedServer.this.isRunning() && (var2 = var1.readLine()) != null) {
                  DedicatedServer.this.handleConsoleInput(var2, DedicatedServer.this.createCommandSourceStack());
               }
            } catch (IOException var4) {
               DedicatedServer.LOGGER.error("Exception handling console input", var4);
            }
         }
      };
      local1_1_m918916500e7a101a.setDaemon(true);
      local1_1_m918916500e7a101a.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER));
      local1_1_m918916500e7a101a.start();
      LOGGER.info("Starting minecraft server version {}", SharedConstants.getCurrentVersion().getName());
      if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
         LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
      }

      LOGGER.info("Loading properties");
      DedicatedServerProperties local2_3_m918916500e7a101a = this.settings.getProperties();
      if (this.isSingleplayer()) {
         this.setLocalIp("127.0.0.1");
      } else {
         this.setUsesAuthentication(local2_3_m918916500e7a101a.onlineMode);
         this.setPreventProxyConnections(local2_3_m918916500e7a101a.preventProxyConnections);
         this.setLocalIp(local2_3_m918916500e7a101a.serverIp);
      }

      this.setPvpAllowed(local2_3_m918916500e7a101a.pvp);
      this.setFlightAllowed(local2_3_m918916500e7a101a.allowFlight);
      this.setMotd(local2_3_m918916500e7a101a.motd);
      super.setPlayerIdleTimeout(local2_3_m918916500e7a101a.playerIdleTimeout.get());
      this.setEnforceWhitelist(local2_3_m918916500e7a101a.enforceWhitelist);
      this.worldData.setGameType(local2_3_m918916500e7a101a.gamemode);
      LOGGER.info("Default game type: {}", local2_3_m918916500e7a101a.gamemode);
      InetAddress local3_6_m918916500e7a101a = null;
      if (!this.getLocalIp().isEmpty()) {
         local3_6_m918916500e7a101a = InetAddress.getByName(this.getLocalIp());
      }

      if (this.getPort() < 0) {
         this.setPort(local2_3_m918916500e7a101a.serverPort);
      }

      this.initializeKeyPair();
      LOGGER.info("Starting Minecraft server on {}:{}", this.getLocalIp().isEmpty() ? "*" : this.getLocalIp(), this.getPort());

      try {
         this.getConnection().startTcpServerListener(local3_6_m918916500e7a101a, this.getPort());
      } catch (IOException local4_14_m918916500e7a101a) {
         LOGGER.warn("**** FAILED TO BIND TO PORT!");
         LOGGER.warn("The exception was: {}", local4_14_m918916500e7a101a.toString());
         LOGGER.warn("Perhaps a server is already running on that port?");
         return false;
      }

      if (!this.usesAuthentication()) {
         LOGGER.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
         LOGGER.warn("The server will make no attempt to authenticate usernames. Beware.");
         LOGGER.warn(
            "While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose."
         );
         LOGGER.warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
      }

      if (this.convertOldUsers()) {
         this.getProfileCache().save();
      }

      if (!OldUsersConverter.serverReadyAfterUserconversion(this)) {
         return false;
      }

      this.setPlayerList(new DedicatedPlayerList(this, this.registries(), this.playerDataStorage));
      this.debugSampleSubscriptionTracker = new DebugSampleSubscriptionTracker(this.getPlayerList());
      this.tickTimeLogger = new RemoteSampleLogger(TpsDebugDimensions.values().length, this.debugSampleSubscriptionTracker, RemoteDebugSampleType.TICK_TIME);
      long local4_19_m918916500e7a101a = Util.getNanos();
      SkullBlockEntity.setup(this.services, this);
      GameProfileCache.setUsesAuthentication(this.usesAuthentication());
      LOGGER.info("Preparing level \"{}\"", this.getLevelIdName());
      this.loadLevel();
      long local6_20_m918916500e7a101a = Util.getNanos() - local4_19_m918916500e7a101a;
      String local8_21_m918916500e7a101a = String.format(Locale.ROOT, "%.3fs", local6_20_m918916500e7a101a / 1.0E9);
      LOGGER.info("Done ({})! For help, type \"help\"", local8_21_m918916500e7a101a);
      if (local2_3_m918916500e7a101a.announcePlayerAchievements != null) {
         this.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(local2_3_m918916500e7a101a.announcePlayerAchievements, this);
      }

      if (local2_3_m918916500e7a101a.enableQuery) {
         LOGGER.info("Starting GS4 status listener");
         this.queryThreadGs4 = QueryThreadGs4.create(this);
      }

      if (local2_3_m918916500e7a101a.enableRcon) {
         LOGGER.info("Starting remote control listener");
         this.rconThread = RconThread.create(this);
      }

      if (this.getMaxTickLength() > 0L) {
         Thread local9_25_m918916500e7a101a = new Thread(new ServerWatchdog(this));
         local9_25_m918916500e7a101a.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(LOGGER));
         local9_25_m918916500e7a101a.setName("Server Watchdog");
         local9_25_m918916500e7a101a.setDaemon(true);
         local9_25_m918916500e7a101a.start();
      }

      if (local2_3_m918916500e7a101a.enableJmxMonitoring) {
         MinecraftServerStatistics.registerJmxMonitoring(this);
         LOGGER.info("JMX monitoring enabled");
      }

      return true;
   }

   private static Optional<URI> parseBugReportLink(DedicatedServerProperties arg0_ma4392ab037b01838) {
      String local1_1_ma4392ab037b01838 = arg0_ma4392ab037b01838.bugReportLink;
      if (local1_1_ma4392ab037b01838.isEmpty()) {
         return Optional.empty();
      }

      try {
         return Optional.of(Util.parseAndValidateUntrustedUri(local1_1_ma4392ab037b01838));
      } catch (Exception local2_5_ma4392ab037b01838) {
         LOGGER.warn("Failed to parse bug link {}", local1_1_ma4392ab037b01838, local2_5_ma4392ab037b01838);
         return Optional.empty();
      }
   }

   @Override
   public SampleLogger getTickTimeLogger() {
      return this.tickTimeLogger;
   }

   @Override
   public String getServerName() {
      return this.getMotd();
   }

   @Override
   public boolean isUnderSpawnProtection(ServerLevel arg0_m50ea608715d460db, BlockPos arg1_m50ea608715d460db, Player arg2_m50ea608715d460db) {
      if (arg0_m50ea608715d460db.dimension() != Level.OVERWORLD) {
         return false;
      }

      if (this.getPlayerList().getOps().isEmpty()) {
         return false;
      }

      if (this.getPlayerList().isOp(arg2_m50ea608715d460db.getGameProfile())) {
         return false;
      }

      if (this.getSpawnProtectionRadius() <= 0) {
         return false;
      }

      BlockPos local4_5_m50ea608715d460db = arg0_m50ea608715d460db.getSharedSpawnPos();
      int local5_6_m50ea608715d460db = Mth.abs(arg1_m50ea608715d460db.getX() - local4_5_m50ea608715d460db.getX());
      int local6_7_m50ea608715d460db = Mth.abs(arg1_m50ea608715d460db.getZ() - local4_5_m50ea608715d460db.getZ());
      int local7_8_m50ea608715d460db = Math.max(local5_6_m50ea608715d460db, local6_7_m50ea608715d460db);
      return local7_8_m50ea608715d460db <= this.getSpawnProtectionRadius();
   }

   public void showGui() {
      if (this.gui == null) {
         this.gui = MinecraftServerGui.showFrameFor(this);
      }
   }

   public long getMaxTickLength() {
      return this.getProperties().maxTickTime;
   }

   @Override
   public boolean forceSynchronousWrites() {
      return this.settings.getProperties().syncChunkWrites;
   }

   @Override
   public Optional<MinecraftServer.ServerResourcePackInfo> getServerResourcePack() {
      return this.settings.getProperties().serverResourcePackInfo;
   }

   public void handleConsoleInput(String arg0_mcc2e2990ae174937, CommandSourceStack arg1_mcc2e2990ae174937) {
      this.consoleInput.add(new ConsoleInput(arg0_mcc2e2990ae174937, arg1_mcc2e2990ae174937));
   }

   @Nullable
   @Override
   public GameType getForcedGameType() {
      return this.settings.getProperties().forceGameMode ? this.worldData.getGameType() : null;
   }

   @Override
   public void tickConnection() {
      super.tickConnection();
      this.handleConsoleInputs();
   }

   @Override
   public String runCommand(String arg0_m5a0ca641152de0f4) {
      this.rconConsoleSource.prepareForCommand();
      this.executeBlocking(() -> this.getCommands().performPrefixedCommand(this.rconConsoleSource.createCommandSourceStack(), arg0_m5a0ca641152de0f4));
      return this.rconConsoleSource.getCommandResponse();
   }
}
