package net.minecraft.server;

import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.datafixers.DataFixer;
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.net.Proxy;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.FileUtil;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.Util;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.DemoMode;
import net.minecraft.server.level.PlayerRespawnLogic;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.network.ServerConnectionListener;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.Crypt;
import net.minecraft.util.ModCheck;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.ServerMetricsSamplersProvider;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.WanderingTraderSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.CommandStorage;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import net.minecraft.util.CryptException;
import net.minecraft.obfuscate.DontObfuscate;

public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements ChunkIOErrorReporter, CommandSource, ServerInfo {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String VANILLA_BRAND = "vanilla";
   private static final float AVERAGE_TICK_TIME_SMOOTHING = 0.8F;
   private static final int TICK_STATS_SPAN = 100;
   private static final long OVERLOADED_THRESHOLD_NANOS = 20L * TimeUtil.NANOSECONDS_PER_SECOND / 20L;
   private static final int OVERLOADED_TICKS_THRESHOLD = 20;
   private static final long OVERLOADED_WARNING_INTERVAL_NANOS = 10L * TimeUtil.NANOSECONDS_PER_SECOND;
   private static final int OVERLOADED_TICKS_WARNING_INTERVAL = 100;
   private static final long STATUS_EXPIRE_TIME_NANOS = 5L * TimeUtil.NANOSECONDS_PER_SECOND;
   private static final long PREPARE_LEVELS_DEFAULT_DELAY_NANOS = 10L * TimeUtil.NANOSECONDS_PER_MILLISECOND;
   private static final int MAX_STATUS_PLAYER_SAMPLE = 12;
   private static final int SPAWN_POSITION_SEARCH_RADIUS = 5;
   private static final int AUTOSAVE_INTERVAL = 6000;
   private static final int MIMINUM_AUTOSAVE_TICKS = 100;
   private static final int MAX_TICK_LATENCY = 3;
   public static final int ABSOLUTE_MAX_WORLD_SIZE = 29999984;
   public static final LevelSettings DEMO_SETTINGS = new LevelSettings(
      "Demo World", GameType.SURVIVAL, false, Difficulty.NORMAL, false, new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT
   );
   public static final GameProfile ANONYMOUS_PLAYER_PROFILE = new GameProfile(Util.NIL_UUID, "Anonymous Player");
   protected final LevelStorageSource.LevelStorageAccess storageSource;
   protected final PlayerDataStorage playerDataStorage;
   private final List<Runnable> tickables = Lists.newArrayList();
   private MetricsRecorder metricsRecorder = InactiveMetricsRecorder.INSTANCE;
   private Consumer<ProfileResults> onMetricsRecordingStopped = arg0_m70d595e17714e35d -> this.stopRecordingMetrics();
   private Consumer<Path> onMetricsRecordingFinished = arg0_m94a2565b8cf9f2bb -> {};
   private boolean willStartRecordingMetrics;
   @Nullable
   private MinecraftServer.TimeProfiler debugCommandProfiler;
   private boolean debugCommandProfilerDelayStart;
   private final ServerConnectionListener connection;
   private final ChunkProgressListenerFactory progressListenerFactory;
   @Nullable
   private ServerStatus status;
   @Nullable
   private ServerStatus.Favicon statusIcon;
   private final RandomSource random = RandomSource.create();
   private final DataFixer fixerUpper;
   private String localIp;
   private int port = -1;
   private final LayeredRegistryAccess<RegistryLayer> registries;
   private final Map<ResourceKey<Level>, ServerLevel> levels = Maps.newLinkedHashMap();
   private PlayerList playerList;
   private volatile boolean running = true;
   private boolean stopped;
   private int tickCount;
   private int ticksUntilAutosave = 6000;
   protected final Proxy proxy;
   private boolean onlineMode;
   private boolean preventProxyConnections;
   private boolean pvp;
   private boolean allowFlight;
   @Nullable
   private String motd;
   private int playerIdleTimeout;
   private final long[] tickTimesNanos = new long[100];
   private long aggregatedTickTimesNanos = 0L;
   @Nullable
   private KeyPair keyPair;
   @Nullable
   private GameProfile singleplayerProfile;
   private boolean isDemo;
   private volatile boolean isReady;
   private long lastOverloadWarningNanos;
   protected final Services services;
   private long lastServerStatus;
   private final Thread serverThread;
   private long lastTickNanos = Util.getNanos();
   private long taskExecutionStartNanos = Util.getNanos();
   private long idleTimeNanos;
   private long nextTickTimeNanos = Util.getNanos();
   private boolean waitingForNextTick = false;
   private long delayedTasksMaxNextTickTimeNanos;
   private boolean mayHaveDelayedTasks;
   private final PackRepository packRepository;
   private final ServerScoreboard scoreboard = new ServerScoreboard(this);
   @Nullable
   private CommandStorage commandStorage;
   private final CustomBossEvents customBossEvents = new CustomBossEvents();
   private final ServerFunctionManager functionManager;
   private boolean enforceWhitelist;
   private float smoothedTickTimeMillis;
   private final Executor executor;
   @Nullable
   private String serverId;
   private MinecraftServer.ReloadableResources resources;
   private final StructureTemplateManager structureTemplateManager;
   private final ServerTickRateManager tickRateManager;
   protected final WorldData worldData;
   private final PotionBrewing potionBrewing;
   private FuelValues fuelValues;
   private int emptyTicks;
   private volatile boolean isSaving;
   private static final AtomicReference<RuntimeException> fatalException = new AtomicReference<>();
   private final SuppressedExceptionCollector suppressedExceptions = new SuppressedExceptionCollector();
   private final DiscontinuousFrame tickFrame;

   protected abstract SampleLogger getTickTimeLogger();

   public ServerTickRateManager tickRateManager() {
      return this.tickRateManager;
   }

   public ServerScoreboard getScoreboard() {
      return this.scoreboard;
   }

   public StructureTemplateManager getStructureManager() {
      return this.structureTemplateManager;
   }

   public abstract boolean isCommandBlockEnabled();

   public abstract boolean isSingleplayerOwner(GameProfile var1);

   public float getCurrentSmoothedTickTime() {
      return this.smoothedTickTimeMillis;
   }

   @Override
   public boolean pollTask() {
      boolean local1_1_m6e7292f1ae0aff49 = this.pollTaskInternal();
      this.mayHaveDelayedTasks = local1_1_m6e7292f1ae0aff49;
      return local1_1_m6e7292f1ae0aff49;
   }

   public abstract boolean shouldRconBroadcast();

   public boolean isStopped() {
      return this.stopped;
   }

   public void setPort(int arg0_m1157f58d57c92941) {
      this.port = arg0_m1157f58d57c92941;
   }

   public ChatDecorator getChatDecorator() {
      return ChatDecorator.PLAIN;
   }

   public DataFixer getFixerUpper() {
      return this.fixerUpper;
   }

   @Override
   public void executeIfPossible(Runnable arg0_mc9b3206d6ca9859a) {
      if (this.isStopped()) {
         throw new RejectedExecutionException("Server already shutting down");
      }

      super.executeIfPossible(arg0_mc9b3206d6ca9859a);
   }

   public void stopServer() {
      if (this.metricsRecorder.isRecording()) {
         this.cancelRecordingMetrics();
      }

      LOGGER.info("Stopping server");
      this.getConnection().stop();
      this.isSaving = true;
      if (this.playerList != null) {
         LOGGER.info("Saving players");
         this.playerList.saveAll();
         this.playerList.removeAll();
      }

      LOGGER.info("Saving worlds");

      for (ServerLevel local2_4_m19c9fc4229ac8ecd : this.getAllLevels()) {
         if (local2_4_m19c9fc4229ac8ecd != null) {
            local2_4_m19c9fc4229ac8ecd.noSave = false;
         }
      }

      while (this.levels.values().stream().anyMatch(arg0_m4afc63db192c5770 -> arg0_m4afc63db192c5770.getChunkSource().chunkMap.hasWork())) {
         this.nextTickTimeNanos = Util.getNanos() + TimeUtil.NANOSECONDS_PER_MILLISECOND;

         for (ServerLevel local2_8_m19c9fc4229ac8ecd : this.getAllLevels()) {
            local2_8_m19c9fc4229ac8ecd.getChunkSource().removeTicketsOnClosing();
            local2_8_m19c9fc4229ac8ecd.getChunkSource().tick(() -> true, false);
         }

         this.waitUntilNextTick();
      }

      this.saveAllChunks(false, true, false);

      for (ServerLevel local2_13_m19c9fc4229ac8ecd : this.getAllLevels()) {
         if (local2_13_m19c9fc4229ac8ecd != null) {
            try {
               local2_13_m19c9fc4229ac8ecd.close();
            } catch (IOException local3_17_m19c9fc4229ac8ecd) {
               LOGGER.error("Exception closing the level", local3_17_m19c9fc4229ac8ecd);
            }
         }
      }

      this.isSaving = false;
      this.resources.close();

      try {
         this.storageSource.close();
      } catch (IOException local1_23_m19c9fc4229ac8ecd) {
         LOGGER.error("Failed to unlock level {}", this.storageSource.getLevelId(), local1_23_m19c9fc4229ac8ecd);
      }
   }

   public abstract int getOperatorUserPermissionLevel();

   private void saveDebugReport(Path arg0_m528d91a2fc2bc328) {
      Path local2_1_m528d91a2fc2bc328 = arg0_m528d91a2fc2bc328.resolve("levels");

      try {
         for (Entry<ResourceKey<Level>, ServerLevel> local4_3_m528d91a2fc2bc328 : this.levels.entrySet()) {
            ResourceLocation local5_4_m528d91a2fc2bc328 = local4_3_m528d91a2fc2bc328.getKey().location();
            Path local6_5_m528d91a2fc2bc328 = local2_1_m528d91a2fc2bc328.resolve(local5_4_m528d91a2fc2bc328.getNamespace())
               .resolve(local5_4_m528d91a2fc2bc328.getPath());
            Files.createDirectories(local6_5_m528d91a2fc2bc328);
            local4_3_m528d91a2fc2bc328.getValue().saveDebugReport(local6_5_m528d91a2fc2bc328);
         }

         this.dumpGameRules(arg0_m528d91a2fc2bc328.resolve("gamerules.txt"));
         this.dumpClasspath(arg0_m528d91a2fc2bc328.resolve("classpath.txt"));
         this.dumpMiscStats(arg0_m528d91a2fc2bc328.resolve("stats.txt"));
         this.dumpThreads(arg0_m528d91a2fc2bc328.resolve("threads.txt"));
         this.dumpServerProperties(arg0_m528d91a2fc2bc328.resolve("server.properties.txt"));
         this.dumpNativeModules(arg0_m528d91a2fc2bc328.resolve("modules.txt"));
      } catch (IOException local3_10_m528d91a2fc2bc328) {
         LOGGER.warn("Failed to save debug report", local3_10_m528d91a2fc2bc328);
      }
   }

   @Override
   public abstract boolean shouldInformAdmins();

   private void dumpThreads(Path arg0_m63d0dc6c1b716eca) throws IOException {
      ThreadMXBean local2_1_m63d0dc6c1b716eca = ManagementFactory.getThreadMXBean();
      ThreadInfo[] local3_2_m63d0dc6c1b716eca = local2_1_m63d0dc6c1b716eca.dumpAllThreads(true, true);
      Arrays.sort(local3_2_m63d0dc6c1b716eca, Comparator.comparing(ThreadInfo::getThreadName));

      try (Writer local4_3_m63d0dc6c1b716eca = Files.newBufferedWriter(arg0_m63d0dc6c1b716eca)) {
         for (ThreadInfo local8_5_m63d0dc6c1b716eca : local3_2_m63d0dc6c1b716eca) {
            local4_3_m63d0dc6c1b716eca.write(local8_5_m63d0dc6c1b716eca.toString());
            local4_3_m63d0dc6c1b716eca.write(10);
         }
      }
   }

   public boolean forceSynchronousWrites() {
      return true;
   }

   public boolean isRunning() {
      return this.running;
   }

   public GameType getDefaultGameType() {
      return this.worldData.getGameType();
   }

   private void dumpNativeModules(Path arg0_mf51e992b2f4cfebb) throws IOException {
      try (Writer local2_1_mf51e992b2f4cfebb = Files.newBufferedWriter(arg0_mf51e992b2f4cfebb)) {
         List<NativeModuleLister.NativeModuleInfo> local3_2_mf51e992b2f4cfebb;
         try {
            local3_2_mf51e992b2f4cfebb = Lists.newArrayList(NativeModuleLister.listModules());
         } catch (Throwable local4_4_mf51e992b2f4cfebb) {
            LOGGER.warn("Failed to list native modules", local4_4_mf51e992b2f4cfebb);
            return;
         }

         local3_2_mf51e992b2f4cfebb.sort(Comparator.comparing(arg0_m14f4a2f54f955c5d -> arg0_m14f4a2f54f955c5d.name));

         for (NativeModuleLister.NativeModuleInfo local5_9_mf51e992b2f4cfebb : local3_2_mf51e992b2f4cfebb) {
            local2_1_mf51e992b2f4cfebb.write(local5_9_mf51e992b2f4cfebb.toString());
            local2_1_mf51e992b2f4cfebb.write(10);
         }
      }
   }

   private void logTickMethodTime(long arg0_md2d56c06529039f5) {
      if (this.isTickTimeLoggingEnabled()) {
         this.getTickTimeLogger().logPartialSample(Util.getNanos() - arg0_md2d56c06529039f5, TpsDebugDimensions.TICK_SERVER_METHOD.ordinal());
      }
   }

   public MinecraftServer(
      Thread arg0_m6451824a7cba4317,
      LevelStorageSource.LevelStorageAccess arg1_m6451824a7cba4317,
      PackRepository arg2_m6451824a7cba4317,
      WorldStem arg3_m6451824a7cba4317,
      Proxy arg4_m6451824a7cba4317,
      DataFixer arg5_m6451824a7cba4317,
      Services arg6_m6451824a7cba4317,
      ChunkProgressListenerFactory arg7_m6451824a7cba4317
   ) {
      super("Server");
      this.registries = arg3_m6451824a7cba4317.registries();
      this.worldData = arg3_m6451824a7cba4317.worldData();
      if (!this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM).containsKey(LevelStem.OVERWORLD)) {
         throw new IllegalStateException("Missing Overworld dimension data");
      }

      this.proxy = arg4_m6451824a7cba4317;
      this.packRepository = arg2_m6451824a7cba4317;
      this.resources = new MinecraftServer.ReloadableResources(arg3_m6451824a7cba4317.resourceManager(), arg3_m6451824a7cba4317.dataPackResources());
      this.services = arg6_m6451824a7cba4317;
      if (arg6_m6451824a7cba4317.profileCache() != null) {
         arg6_m6451824a7cba4317.profileCache().setExecutor(this);
      }

      this.connection = new ServerConnectionListener(this);
      this.tickRateManager = new ServerTickRateManager(this);
      this.progressListenerFactory = arg7_m6451824a7cba4317;
      this.storageSource = arg1_m6451824a7cba4317;
      this.playerDataStorage = arg1_m6451824a7cba4317.createPlayerStorage();
      this.fixerUpper = arg5_m6451824a7cba4317;
      this.functionManager = new ServerFunctionManager(this, this.resources.managers.getFunctionLibrary());
      HolderGetter<Block> local9_3_m6451824a7cba4317 = this.registries
         .compositeAccess()
         .lookupOrThrow(Registries.BLOCK)
         .filterFeatures(this.worldData.enabledFeatures());
      this.structureTemplateManager = new StructureTemplateManager(
         arg3_m6451824a7cba4317.resourceManager(), arg1_m6451824a7cba4317, arg5_m6451824a7cba4317, local9_3_m6451824a7cba4317
      );
      this.serverThread = arg0_m6451824a7cba4317;
      this.executor = Util.backgroundExecutor();
      this.potionBrewing = PotionBrewing.bootstrap(this.worldData.enabledFeatures());
      this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
      this.fuelValues = FuelValues.vanillaBurnTimes(this.registries.compositeAccess(), this.worldData.enabledFeatures());
      this.tickFrame = TracyClient.createDiscontinuousFrame("Server Tick");
   }

   public CommandStorage getCommandStorage() {
      if (this.commandStorage == null) {
         throw new NullPointerException("Called before server init");
      } else {
         return this.commandStorage;
      }
   }

   public void startTimeProfiler() {
      this.debugCommandProfilerDelayStart = true;
   }

   public Path getFile(String arg0_m6d0229f4e82fe4fc) {
      return this.getServerDirectory().resolve(arg0_m6d0229f4e82fe4fc);
   }

   public void setMotd(String arg0_m6cd0e3b964e296c0) {
      this.motd = arg0_m6cd0e3b964e296c0;
   }

   public void dumpServerProperties(Path arg0_m7cdd639bad50fe87) throws IOException {
   }

   public MinecraftSessionService getSessionService() {
      return this.services.sessionService();
   }

   private void setupDebugLevel(WorldData arg0_mb4d11f5a564afe80) {
      arg0_mb4d11f5a564afe80.setDifficulty(Difficulty.PEACEFUL);
      arg0_mb4d11f5a564afe80.setDifficultyLocked(true);
      ServerLevelData local2_1_mb4d11f5a564afe80 = arg0_mb4d11f5a564afe80.overworldData();
      local2_1_mb4d11f5a564afe80.setRaining(false);
      local2_1_mb4d11f5a564afe80.setThundering(false);
      local2_1_mb4d11f5a564afe80.setClearWeatherTime(1000000000);
      local2_1_mb4d11f5a564afe80.setDayTime(6000L);
      local2_1_mb4d11f5a564afe80.setGameType(GameType.SPECTATOR);
   }

   public boolean repliesToStatus() {
      return true;
   }

   public void setUsesAuthentication(boolean arg0_maf1bb478169252f7) {
      this.onlineMode = arg0_maf1bb478169252f7;
   }

   public void forceTimeSynchronization() {
      ProfilerFiller local1_1_m5be845b623e257da = Profiler.get();
      local1_1_m5be845b623e257da.push("timeSync");

      for (ServerLevel local3_3_m5be845b623e257da : this.getAllLevels()) {
         this.synchronizeTime(local3_3_m5be845b623e257da);
      }

      local1_1_m5be845b623e257da.pop();
   }

   @Override
   public boolean scheduleExecutables() {
      return super.scheduleExecutables() && !this.isStopped();
   }

   @Nullable
   public ServerStatus getStatus() {
      return this.status;
   }

   public boolean hasGui() {
      return false;
   }

   public boolean acceptsTransfers() {
      return false;
   }

   public int getSpawnProtectionRadius() {
      return 16;
   }

   private void logFullTickTime() {
      long local1_1_mc59a7f13364a25f2 = Util.getNanos();
      if (this.isTickTimeLoggingEnabled()) {
         this.getTickTimeLogger().logSample(local1_1_mc59a7f13364a25f2 - this.lastTickNanos);
      }

      this.lastTickNanos = local1_1_mc59a7f13364a25f2;
   }

   public void setPlayerList(PlayerList arg0_md031c4b2b1a0a9ab) {
      this.playerList = arg0_md031c4b2b1a0a9ab;
   }

   public Optional<Path> getWorldScreenshotFile() {
      return this.storageSource.getIconFile();
   }

   public void setDifficultyLocked(boolean arg0_m63de3b5b03d934bf) {
      this.worldData.setDifficultyLocked(arg0_m63de3b5b03d934bf);
      this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
   }

   public ServerPlayerGameMode createGameModeForPlayer(ServerPlayer arg0_m2479f466399f2c20) {
      return this.isDemo() ? new DemoMode(arg0_m2479f466399f2c20) : new ServerPlayerGameMode(arg0_m2479f466399f2c20);
   }

   public abstract SystemReport fillServerSystemReport(SystemReport var1);

   public void setLocalIp(String arg0_m39b50862f5e4e11f) {
      this.localIp = arg0_m39b50862f5e4e11f;
   }

   public void kickUnlistedPlayers(CommandSourceStack arg0_m5b92cf5c42917417) {
      if (this.isEnforceWhitelist()) {
         PlayerList local2_1_m5b92cf5c42917417 = arg0_m5b92cf5c42917417.getServer().getPlayerList();
         UserWhiteList local3_2_m5b92cf5c42917417 = local2_1_m5b92cf5c42917417.getWhiteList();

         for (ServerPlayer local5_4_m5b92cf5c42917417 : Lists.newArrayList(local2_1_m5b92cf5c42917417.getPlayers())) {
            if (!local3_2_m5b92cf5c42917417.isWhiteListed(local5_4_m5b92cf5c42917417.getGameProfile())) {
               local5_4_m5b92cf5c42917417.connection.disconnect(Component.translatable("multiplayer.disconnect.not_whitelisted"));
            }
         }
      }
   }

   public boolean isFlightAllowed() {
      return this.allowFlight;
   }

   public void startRecordingMetrics(Consumer<ProfileResults> arg0_m486c8f965b61e397, Consumer<Path> arg1_m486c8f965b61e397) {
      this.onMetricsRecordingStopped = arg1_m77d4ec374af24a28 -> {
         this.stopRecordingMetrics();
         arg0_m486c8f965b61e397.accept(arg1_m77d4ec374af24a28);
      };
      this.onMetricsRecordingFinished = arg1_m486c8f965b61e397;
      this.willStartRecordingMetrics = true;
   }

   public boolean isShutdown() {
      return !this.serverThread.isAlive();
   }

   public abstract int getRateLimitPacketsPerSecond();

   public boolean isSingleplayer() {
      return this.singleplayerProfile != null;
   }

   @Nullable
   public ServerLevel getLevel(ResourceKey<Level> arg0_m4b640f3f8ca9d73e) {
      return this.levels.get(arg0_m4b640f3f8ca9d73e);
   }

   protected void forceDifficulty() {
   }

   private void updateMobSpawningFlags() {
      for (ServerLevel local2_2_m8d40e22e0096d3b0 : this.getAllLevels()) {
         local2_2_m8d40e22e0096d3b0.setSpawnSettings(this.isSpawningMonsters());
      }
   }

   public void onServerCrash(CrashReport arg0_mc1323a5e0329ac14) {
   }

   public boolean isPaused() {
      return false;
   }

   public void setPvpAllowed(boolean arg0_m870e8a47c736ee82) {
      this.pvp = arg0_m870e8a47c736ee82;
   }

   public boolean isSpawningMonsters() {
      return this.worldData.getDifficulty() != Difficulty.PEACEFUL;
   }

   protected void loadLevel() {
      if (!JvmProfiler.INSTANCE.isRunning()) {
      }

      boolean local1_2_m0afdf3604502ab98 = false;
      ProfiledDuration local2_3_m0afdf3604502ab98 = JvmProfiler.INSTANCE.onWorldLoadedStarted();
      this.worldData.setModdedInfo(this.getServerModName(), this.getModdedStatus().shouldReportAsModified());
      ChunkProgressListener local3_4_m0afdf3604502ab98 = this.progressListenerFactory
         .create(this.worldData.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS));
      this.createLevels(local3_4_m0afdf3604502ab98);
      this.forceDifficulty();
      this.prepareLevels(local3_4_m0afdf3604502ab98);
      if (local2_3_m0afdf3604502ab98 != null) {
         local2_3_m0afdf3604502ab98.finish(true);
      }

      if (local1_2_m0afdf3604502ab98) {
         try {
            JvmProfiler.INSTANCE.stop();
         } catch (Throwable local4_9_m0afdf3604502ab98) {
            LOGGER.warn("Failed to stop JFR profiling", local4_9_m0afdf3604502ab98);
         }
      }
   }

   public Optional<MinecraftServer.ServerResourcePackInfo> getServerResourcePack() {
      return Optional.empty();
   }

   public boolean isHardcore() {
      return this.worldData.isHardcore();
   }

   private void synchronizeTime(ServerLevel arg0_mfcdf9ffefdd6baa6) {
      this.playerList
         .broadcastAll(
            new ClientboundSetTimePacket(
               arg0_mfcdf9ffefdd6baa6.getGameTime(),
               arg0_mfcdf9ffefdd6baa6.getDayTime(),
               arg0_mfcdf9ffefdd6baa6.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
            ),
            arg0_mfcdf9ffefdd6baa6.dimension()
         );
   }

   @Override
   public void reportChunkLoadFailure(Throwable arg0_m9efad418efaf07c7, RegionStorageInfo arg1_m9efad418efaf07c7, ChunkPos arg2_m9efad418efaf07c7) {
      LOGGER.error("Failed to load chunk {},{}", arg2_m9efad418efaf07c7.x, arg2_m9efad418efaf07c7.z, arg0_m9efad418efaf07c7);
      this.suppressedExceptions.addEntry("chunk/load", arg0_m9efad418efaf07c7);
      this.storeChunkIoError(CrashReport.forThrowable(arg0_m9efad418efaf07c7, "Chunk load failure"), arg2_m9efad418efaf07c7, arg1_m9efad418efaf07c7);
   }

   public int getProfilePermissions(GameProfile arg0_ma7e560d1455e873b) {
      if (this.getPlayerList().isOp(arg0_ma7e560d1455e873b)) {
         ServerOpListEntry local2_1_ma7e560d1455e873b = this.getPlayerList().getOps().get(arg0_ma7e560d1455e873b);
         if (local2_1_ma7e560d1455e873b != null) {
            return local2_1_ma7e560d1455e873b.getLevel();
         } else if (this.isSingleplayerOwner(arg0_ma7e560d1455e873b)) {
            return 4;
         } else if (this.isSingleplayer()) {
            return this.getPlayerList().isAllowCommandsForAllPlayers() ? 4 : 0;
         } else {
            return this.getOperatorUserPermissionLevel();
         }
      } else {
         return 0;
      }
   }

   public boolean isEnforceWhitelist() {
      return this.enforceWhitelist;
   }

   public int getPlayerIdleTimeout() {
      return this.playerIdleTimeout;
   }

   public void endMetricsRecordingTick() {
      this.metricsRecorder.endTick();
   }

   private void dumpGameRules(Path arg0_m46e766315b8a5855) throws IOException {
      try (Writer local2_1_m46e766315b8a5855 = Files.newBufferedWriter(arg0_m46e766315b8a5855)) {
         final List<String> local3_2_m46e766315b8a5855 = Lists.newArrayList();
         final GameRules local4_3_m46e766315b8a5855 = this.getGameRules();
         local4_3_m46e766315b8a5855.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> var1, GameRules.Type<T> var2) {
               local3_2_m46e766315b8a5855.add(String.format(Locale.ROOT, "%s=%s\n", var1.getId(), local4_3_m46e766315b8a5855.getRule(var1)));
            }
         });

         for (String local6_5_m46e766315b8a5855 : local3_2_m46e766315b8a5855) {
            local2_1_m46e766315b8a5855.write(local6_5_m46e766315b8a5855);
         }
      }
   }

   public boolean isLevelEnabled(Level arg0_mca8a8901ca3ee41f) {
      return true;
   }

   public PackRepository getPackRepository() {
      return this.packRepository;
   }

   protected void setId(String arg0_maca25f46f221f7f5) {
      this.serverId = arg0_maca25f46f221f7f5;
   }

   public int getPort() {
      return this.port;
   }

   @Nullable
   public GameProfileCache getProfileCache() {
      return this.services.profileCache();
   }

   protected void waitUntilNextTick() {
      this.runAllTasks();
      this.waitingForNextTick = true;

      try {
         this.managedBlock(() -> !this.haveTime());
      } finally {
         this.waitingForNextTick = false;
      }
   }

   public void setPlayerIdleTimeout(int arg0_me4c60c708d82710d) {
      this.playerIdleTimeout = arg0_me4c60c708d82710d;
   }

   public ReloadableServerRegistries.Holder reloadableRegistries() {
      return this.resources.managers.fullRegistries();
   }

   private void prepareLevels(ChunkProgressListener arg0_m0f9098473c2e2c76) {
      ServerLevel local2_1_m0f9098473c2e2c76 = this.overworld();
      LOGGER.info("Preparing start region for dimension {}", local2_1_m0f9098473c2e2c76.dimension().location());
      BlockPos local3_2_m0f9098473c2e2c76 = local2_1_m0f9098473c2e2c76.getSharedSpawnPos();
      arg0_m0f9098473c2e2c76.updateSpawnPos(new ChunkPos(local3_2_m0f9098473c2e2c76));
      ServerChunkCache local4_3_m0f9098473c2e2c76 = local2_1_m0f9098473c2e2c76.getChunkSource();
      this.nextTickTimeNanos = Util.getNanos();
      local2_1_m0f9098473c2e2c76.setDefaultSpawnPos(local3_2_m0f9098473c2e2c76, local2_1_m0f9098473c2e2c76.getSharedSpawnAngle());
      int local5_4_m0f9098473c2e2c76 = this.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS);
      int local6_7_m0f9098473c2e2c76 = local5_4_m0f9098473c2e2c76 > 0 ? Mth.square(ChunkProgressListener.calculateDiameter(local5_4_m0f9098473c2e2c76)) : 0;

      while (local4_3_m0f9098473c2e2c76.getTickingGenerated() < local6_7_m0f9098473c2e2c76) {
         this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
         this.waitUntilNextTick();
      }

      this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
      this.waitUntilNextTick();

      for (ServerLevel local8_10_m0f9098473c2e2c76 : this.levels.values()) {
         ForcedChunksSavedData local9_11_m0f9098473c2e2c76 = local8_10_m0f9098473c2e2c76.getDataStorage().get(ForcedChunksSavedData.factory(), "chunks");
         if (local9_11_m0f9098473c2e2c76 != null) {
            LongIterator local10_12_m0f9098473c2e2c76 = local9_11_m0f9098473c2e2c76.getChunks().iterator();

            while (local10_12_m0f9098473c2e2c76.hasNext()) {
               long local11_13_m0f9098473c2e2c76 = local10_12_m0f9098473c2e2c76.nextLong();
               ChunkPos local13_14_m0f9098473c2e2c76 = new ChunkPos(local11_13_m0f9098473c2e2c76);
               local8_10_m0f9098473c2e2c76.getChunkSource().updateChunkForced(local13_14_m0f9098473c2e2c76, true);
            }
         }
      }

      this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
      this.waitUntilNextTick();
      arg0_m0f9098473c2e2c76.stop();
      this.updateMobSpawningFlags();
   }

   public void onTickRateChanged() {
      int local1_1_m02d8f3c6f75bfa1c = this.computeNextAutosaveInterval();
      if (local1_1_m02d8f3c6f75bfa1c < this.ticksUntilAutosave) {
         this.ticksUntilAutosave = local1_1_m02d8f3c6f75bfa1c;
      }
   }

   private void dumpClasspath(Path arg0_m4cd47c5bc4481fb0) throws IOException {
      try (Writer local2_1_m4cd47c5bc4481fb0 = Files.newBufferedWriter(arg0_m4cd47c5bc4481fb0)) {
         String local3_2_m4cd47c5bc4481fb0 = System.getProperty("java.class.path");
         String local4_3_m4cd47c5bc4481fb0 = System.getProperty("path.separator");

         for (String local6_5_m4cd47c5bc4481fb0 : Splitter.on(local4_3_m4cd47c5bc4481fb0).split(local3_2_m4cd47c5bc4481fb0)) {
            local2_1_m4cd47c5bc4481fb0.write(local6_5_m4cd47c5bc4481fb0);
            local2_1_m4cd47c5bc4481fb0.write("\n");
         }
      }
   }

   public abstract boolean isDedicatedServer();

   private void startMeasuringTaskExecutionTime() {
      if (this.isTickTimeLoggingEnabled()) {
         this.taskExecutionStartNanos = Util.getNanos();
         this.idleTimeNanos = 0L;
      }
   }

   private static DataPackConfig getSelectedPacks(PackRepository arg0_m22ca54e0d1cbbae0, boolean arg1_m22ca54e0d1cbbae0) {
      Collection<String> local2_1_m22ca54e0d1cbbae0 = arg0_m22ca54e0d1cbbae0.getSelectedIds();
      List<String> local3_2_m22ca54e0d1cbbae0 = ImmutableList.copyOf(local2_1_m22ca54e0d1cbbae0);
      List<String> local4_5_m22ca54e0d1cbbae0 = arg1_m22ca54e0d1cbbae0
         ? arg0_m22ca54e0d1cbbae0.getAvailableIds()
            .stream()
            .filter(arg1_m9ad0fb63fd9f3dd8 -> !local2_1_m22ca54e0d1cbbae0.contains(arg1_m9ad0fb63fd9f3dd8))
            .toList()
         : List.of();
      return new DataPackConfig(local3_2_m22ca54e0d1cbbae0, local4_5_m22ca54e0d1cbbae0);
   }

   public abstract boolean isEpollEnabled();

   private ServerStatus buildServerStatus() {
      ServerStatus.Players local1_1_me3ef7ba67b49e00d = this.buildPlayerStatus();
      return new ServerStatus(
         Component.nullToEmpty(this.motd),
         Optional.of(local1_1_me3ef7ba67b49e00d),
         Optional.of(ServerStatus.Version.current()),
         Optional.ofNullable(this.statusIcon),
         this.enforceSecureProfile()
      );
   }

   public void tickConnection() {
      this.getConnection().tick();
   }

   public CommandSourceStack createCommandSourceStack() {
      ServerLevel local1_1_m72fc7601ce3054b8 = this.overworld();
      return new CommandSourceStack(
         this,
         local1_1_m72fc7601ce3054b8 == null ? Vec3.ZERO : Vec3.atLowerCornerOf(local1_1_m72fc7601ce3054b8.getSharedSpawnPos()),
         Vec2.ZERO,
         local1_1_m72fc7601ce3054b8,
         4,
         "Server",
         Component.literal("Server"),
         this,
         null
      );
   }

   public Set<ResourceKey<Level>> levelKeys() {
      return this.levels.keySet();
   }

   public Path getWorldPath(LevelResource arg0_mda8351ba5898e82f) {
      return this.storageSource.getLevelPath(arg0_mda8351ba5898e82f);
   }

   private static WorldDataConfiguration configureRepositoryWithSelection(
      PackRepository arg0_macb3ae25866d159a, Collection<String> arg1_macb3ae25866d159a, FeatureFlagSet arg2_macb3ae25866d159a, boolean arg3_macb3ae25866d159a
   ) {
      arg0_macb3ae25866d159a.setSelected(arg1_macb3ae25866d159a);
      enableForcedFeaturePacks(arg0_macb3ae25866d159a, arg2_macb3ae25866d159a);
      DataPackConfig local4_1_macb3ae25866d159a = getSelectedPacks(arg0_macb3ae25866d159a, arg3_macb3ae25866d159a);
      FeatureFlagSet local5_2_macb3ae25866d159a = arg0_macb3ae25866d159a.getRequestedFeatureFlags().join(arg2_macb3ae25866d159a);
      return new WorldDataConfiguration(local4_1_macb3ae25866d159a, local5_2_macb3ae25866d159a);
   }

   private static void setInitialSpawn(
      ServerLevel arg0_m4dae9cf7664e08cb, ServerLevelData arg1_m4dae9cf7664e08cb, boolean arg2_m4dae9cf7664e08cb, boolean arg3_m4dae9cf7664e08cb
   ) {
      if (arg3_m4dae9cf7664e08cb) {
         arg1_m4dae9cf7664e08cb.setSpawn(BlockPos.ZERO.above(80), 0.0F);
      } else {
         ServerChunkCache local4_2_m4dae9cf7664e08cb = arg0_m4dae9cf7664e08cb.getChunkSource();
         ChunkPos local5_3_m4dae9cf7664e08cb = new ChunkPos(local4_2_m4dae9cf7664e08cb.randomState().sampler().findSpawnPosition());
         int local6_4_m4dae9cf7664e08cb = local4_2_m4dae9cf7664e08cb.getGenerator().getSpawnHeight(arg0_m4dae9cf7664e08cb);
         if (local6_4_m4dae9cf7664e08cb < arg0_m4dae9cf7664e08cb.getMinY()) {
            BlockPos local7_5_m4dae9cf7664e08cb = local5_3_m4dae9cf7664e08cb.getWorldPosition();
            local6_4_m4dae9cf7664e08cb = arg0_m4dae9cf7664e08cb.getHeight(
               Heightmap.Types.WORLD_SURFACE, local7_5_m4dae9cf7664e08cb.getX() + 8, local7_5_m4dae9cf7664e08cb.getZ() + 8
            );
         }

         arg1_m4dae9cf7664e08cb.setSpawn(local5_3_m4dae9cf7664e08cb.getWorldPosition().offset(8, local6_4_m4dae9cf7664e08cb, 8), 0.0F);
         int local7_7_m4dae9cf7664e08cb = 0;
         int local8_8_m4dae9cf7664e08cb = 0;
         int local9_9_m4dae9cf7664e08cb = 0;
         int local10_10_m4dae9cf7664e08cb = -1;

         for (int local11_11_m4dae9cf7664e08cb = 0; local11_11_m4dae9cf7664e08cb < Mth.square(11); local11_11_m4dae9cf7664e08cb++) {
            if (local7_7_m4dae9cf7664e08cb >= -5 && local7_7_m4dae9cf7664e08cb <= 5 && local8_8_m4dae9cf7664e08cb >= -5 && local8_8_m4dae9cf7664e08cb <= 5) {
               BlockPos local12_12_m4dae9cf7664e08cb = PlayerRespawnLogic.getSpawnPosInChunk(
                  arg0_m4dae9cf7664e08cb,
                  new ChunkPos(local5_3_m4dae9cf7664e08cb.x + local7_7_m4dae9cf7664e08cb, local5_3_m4dae9cf7664e08cb.z + local8_8_m4dae9cf7664e08cb)
               );
               if (local12_12_m4dae9cf7664e08cb != null) {
                  arg1_m4dae9cf7664e08cb.setSpawn(local12_12_m4dae9cf7664e08cb, 0.0F);
                  break;
               }
            }

            if (local7_7_m4dae9cf7664e08cb == local8_8_m4dae9cf7664e08cb
               || local7_7_m4dae9cf7664e08cb < 0 && local7_7_m4dae9cf7664e08cb == -local8_8_m4dae9cf7664e08cb
               || local7_7_m4dae9cf7664e08cb > 0 && local7_7_m4dae9cf7664e08cb == 1 - local8_8_m4dae9cf7664e08cb) {
               int local12_16_m4dae9cf7664e08cb = local9_9_m4dae9cf7664e08cb;
               local9_9_m4dae9cf7664e08cb = -local10_10_m4dae9cf7664e08cb;
               local10_10_m4dae9cf7664e08cb = local12_16_m4dae9cf7664e08cb;
            }

            local7_7_m4dae9cf7664e08cb += local9_9_m4dae9cf7664e08cb;
            local8_8_m4dae9cf7664e08cb += local10_10_m4dae9cf7664e08cb;
         }

         if (arg2_m4dae9cf7664e08cb) {
            arg0_m4dae9cf7664e08cb.registryAccess()
               .lookup(Registries.CONFIGURED_FEATURE)
               .flatMap(arg0_m7b9e28f783bbcb66 -> arg0_m7b9e28f783bbcb66.get(MiscOverworldFeatures.BONUS_CHEST))
               .ifPresent(
                  arg3_m9652cb0f58b55654 -> arg3_m9652cb0f58b55654.value()
                     .place(
                        arg0_m4dae9cf7664e08cb, local4_2_m4dae9cf7664e08cb.getGenerator(), arg0_m4dae9cf7664e08cb.random, arg1_m4dae9cf7664e08cb.getSpawnPos()
                     )
               );
         }
      }
   }

   public CustomBossEvents getCustomBossEvents() {
      return this.customBossEvents;
   }

   public ServerConnectionListener getConnection() {
      return this.connection;
   }

   @net.minecraft.obfuscate.DontObfuscate
   public String getServerModName() {
      return "vanilla";
   }

   public GameProfileRepository getProfileRepository() {
      return this.services.profileRepository();
   }

   public int getMaxChainedNeighborUpdates() {
      return 1000000;
   }

   private void sendDifficultyUpdate(ServerPlayer arg0_m64adc60a4d3bc600) {
      LevelData local2_1_m64adc60a4d3bc600 = arg0_m64adc60a4d3bc600.level().getLevelData();
      arg0_m64adc60a4d3bc600.connection
         .send(new ClientboundChangeDifficultyPacket(local2_1_m64adc60a4d3bc600.getDifficulty(), local2_1_m64adc60a4d3bc600.isDifficultyLocked()));
   }

   @Override
   public void waitForTasks() {
      boolean local1_1_m005ea16104a03f10 = this.isTickTimeLoggingEnabled();
      long local2_4_m005ea16104a03f10 = local1_1_m005ea16104a03f10 ? Util.getNanos() : 0L;
      long local4_7_m005ea16104a03f10 = this.waitingForNextTick ? this.nextTickTimeNanos - Util.getNanos() : 100000L;
      LockSupport.parkNanos("waiting for tasks", local4_7_m005ea16104a03f10);
      if (local1_1_m005ea16104a03f10) {
         this.idleTimeNanos = this.idleTimeNanos + (Util.getNanos() - local2_4_m005ea16104a03f10);
      }
   }

   public boolean saveAllChunks(boolean arg0_m5decef8e1a8ec0d0, boolean arg1_m5decef8e1a8ec0d0, boolean arg2_m5decef8e1a8ec0d0) {
      boolean local4_1_m5decef8e1a8ec0d0 = false;

      for (ServerLevel local6_3_m5decef8e1a8ec0d0 : this.getAllLevels()) {
         if (!arg0_m5decef8e1a8ec0d0) {
            LOGGER.info("Saving chunks for level '{}'/{}", local6_3_m5decef8e1a8ec0d0, local6_3_m5decef8e1a8ec0d0.dimension().location());
         }

         local6_3_m5decef8e1a8ec0d0.save(null, arg1_m5decef8e1a8ec0d0, local6_3_m5decef8e1a8ec0d0.noSave && !arg2_m5decef8e1a8ec0d0);
         local4_1_m5decef8e1a8ec0d0 = true;
      }

      ServerLevel local5_9_m5decef8e1a8ec0d0 = this.overworld();
      ServerLevelData local6_10_m5decef8e1a8ec0d0 = this.worldData.overworldData();
      local6_10_m5decef8e1a8ec0d0.setWorldBorder(local5_9_m5decef8e1a8ec0d0.getWorldBorder().createSettings());
      this.worldData.setCustomBossEvents(this.getCustomBossEvents().save(this.registryAccess()));
      this.storageSource.saveDataTag(this.registryAccess(), this.worldData, this.getPlayerList().getSingleplayerData());
      if (arg1_m5decef8e1a8ec0d0) {
         for (ServerLevel local8_12_m5decef8e1a8ec0d0 : this.getAllLevels()) {
            LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", local8_12_m5decef8e1a8ec0d0.getChunkSource().chunkMap.getStorageName());
         }

         LOGGER.info("ThreadedAnvilChunkStorage: All dimensions are saved");
      }

      return local4_1_m5decef8e1a8ec0d0;
   }

   private ServerStatus.Players buildPlayerStatus() {
      List<ServerPlayer> local1_1_m10e8c4b5f42d8f13 = this.playerList.getPlayers();
      int local2_2_m10e8c4b5f42d8f13 = this.getMaxPlayers();
      if (this.hidesOnlinePlayers()) {
         return new ServerStatus.Players(local2_2_m10e8c4b5f42d8f13, local1_1_m10e8c4b5f42d8f13.size(), List.of());
      }

      int local3_4_m10e8c4b5f42d8f13 = Math.min(local1_1_m10e8c4b5f42d8f13.size(), 12);
      ObjectArrayList<GameProfile> local4_5_m10e8c4b5f42d8f13 = new ObjectArrayList<>(local3_4_m10e8c4b5f42d8f13);
      int local5_6_m10e8c4b5f42d8f13 = Mth.nextInt(this.random, 0, local1_1_m10e8c4b5f42d8f13.size() - local3_4_m10e8c4b5f42d8f13);

      for (int local6_7_m10e8c4b5f42d8f13 = 0; local6_7_m10e8c4b5f42d8f13 < local3_4_m10e8c4b5f42d8f13; local6_7_m10e8c4b5f42d8f13++) {
         ServerPlayer local7_8_m10e8c4b5f42d8f13 = local1_1_m10e8c4b5f42d8f13.get(local5_6_m10e8c4b5f42d8f13 + local6_7_m10e8c4b5f42d8f13);
         local4_5_m10e8c4b5f42d8f13.add(local7_8_m10e8c4b5f42d8f13.allowsListing() ? local7_8_m10e8c4b5f42d8f13.getGameProfile() : ANONYMOUS_PLAYER_PROFILE);
      }

      Util.shuffle(local4_5_m10e8c4b5f42d8f13, this.random);
      return new ServerStatus.Players(local2_2_m10e8c4b5f42d8f13, local1_1_m10e8c4b5f42d8f13.size(), local4_5_m10e8c4b5f42d8f13);
   }

   public void onServerExit() {
   }

   public void tickServer(BooleanSupplier arg0_m233df1c7a3ede527) {
      long local2_1_m233df1c7a3ede527 = Util.getNanos();
      int local4_2_m233df1c7a3ede527 = this.pauseWhileEmptySeconds() * 20;
      if (local4_2_m233df1c7a3ede527 > 0) {
         if (this.playerList.getPlayerCount() == 0 && !this.tickRateManager.isSprinting()) {
            this.emptyTicks++;
         } else {
            this.emptyTicks = 0;
         }

         if (this.emptyTicks >= local4_2_m233df1c7a3ede527) {
            if (this.emptyTicks == local4_2_m233df1c7a3ede527) {
               LOGGER.info("Server empty for {} seconds, pausing", this.pauseWhileEmptySeconds());
               this.autoSave();
            }

            this.tickConnection();
            return;
         }
      }

      this.tickCount++;
      this.tickRateManager.tick();
      this.tickChildren(arg0_m233df1c7a3ede527);
      if (local2_1_m233df1c7a3ede527 - this.lastServerStatus >= STATUS_EXPIRE_TIME_NANOS) {
         this.lastServerStatus = local2_1_m233df1c7a3ede527;
         this.status = this.buildServerStatus();
      }

      this.ticksUntilAutosave--;
      if (this.ticksUntilAutosave <= 0) {
         this.autoSave();
      }

      ProfilerFiller local5_9_m233df1c7a3ede527 = Profiler.get();
      local5_9_m233df1c7a3ede527.push("tallying");
      long local6_10_m233df1c7a3ede527 = Util.getNanos() - local2_1_m233df1c7a3ede527;
      int local8_11_m233df1c7a3ede527 = this.tickCount % 100;
      this.aggregatedTickTimesNanos = this.aggregatedTickTimesNanos - this.tickTimesNanos[local8_11_m233df1c7a3ede527];
      this.aggregatedTickTimesNanos += local6_10_m233df1c7a3ede527;
      this.tickTimesNanos[local8_11_m233df1c7a3ede527] = local6_10_m233df1c7a3ede527;
      this.smoothedTickTimeMillis = this.smoothedTickTimeMillis * 0.8F
         + (float)local6_10_m233df1c7a3ede527 / (float)TimeUtil.NANOSECONDS_PER_MILLISECOND * 0.19999999F;
      this.logTickMethodTime(local2_1_m233df1c7a3ede527);
      local5_9_m233df1c7a3ede527.pop();
   }

   @Override
   public String getMotd() {
      return this.motd;
   }

   public String[] getPlayerNames() {
      return this.playerList.getPlayerNamesArray();
   }

   public abstract boolean isPublished();

   public int getTickCount() {
      return this.tickCount;
   }

   private ProfilerFiller createProfiler() {
      if (this.willStartRecordingMetrics) {
         this.metricsRecorder = ActiveMetricsRecorder.createStarted(
            new ServerMetricsSamplersProvider(Util.timeSource, this.isDedicatedServer()),
            Util.timeSource,
            Util.ioPool(),
            new MetricsPersister("server"),
            this.onMetricsRecordingStopped,
            arg0_ma0c8a8441c4284b5 -> {
               this.executeBlocking(() -> this.saveDebugReport(arg0_ma0c8a8441c4284b5.resolve("server")));
               this.onMetricsRecordingFinished.accept(arg0_ma0c8a8441c4284b5);
            }
         );
         this.willStartRecordingMetrics = false;
      }

      this.metricsRecorder.startTick();
      return SingleTickProfiler.decorateFiller(this.metricsRecorder.getProfiler(), SingleTickProfiler.createTickProfiler("Server"));
   }

   public ServerFunctionManager getFunctions() {
      return this.functionManager;
   }

   public long getNextTickTime() {
      return this.nextTickTimeNanos;
   }

   public boolean isDemo() {
      return this.isDemo;
   }

   public boolean isCurrentlySaving() {
      return this.isSaving;
   }

   private static void enableForcedFeaturePacks(PackRepository arg0_mf06fd231972a572d, FeatureFlagSet arg1_mf06fd231972a572d) {
      FeatureFlagSet local2_1_mf06fd231972a572d = arg0_mf06fd231972a572d.getRequestedFeatureFlags();
      FeatureFlagSet local3_2_mf06fd231972a572d = arg1_mf06fd231972a572d.subtract(local2_1_mf06fd231972a572d);
      if (!local3_2_mf06fd231972a572d.isEmpty()) {
         Set<String> local4_3_mf06fd231972a572d = new ObjectArraySet<>(arg0_mf06fd231972a572d.getSelectedIds());

         for (Pack local6_5_mf06fd231972a572d : arg0_mf06fd231972a572d.getAvailablePacks()) {
            if (local3_2_mf06fd231972a572d.isEmpty()) {
               break;
            }

            if (local6_5_mf06fd231972a572d.getPackSource() == PackSource.FEATURE) {
               String local7_7_mf06fd231972a572d = local6_5_mf06fd231972a572d.getId();
               FeatureFlagSet local8_8_mf06fd231972a572d = local6_5_mf06fd231972a572d.getRequestedFeatures();
               if (!local8_8_mf06fd231972a572d.isEmpty()
                  && local8_8_mf06fd231972a572d.intersects(local3_2_mf06fd231972a572d)
                  && local8_8_mf06fd231972a572d.isSubsetOf(arg1_mf06fd231972a572d)) {
                  if (!local4_3_mf06fd231972a572d.add(local7_7_mf06fd231972a572d)) {
                     throw new IllegalStateException("Tried to force '" + local7_7_mf06fd231972a572d + "', but it was already enabled");
                  }

                  LOGGER.info("Found feature pack ('{}') for requested feature, forcing to enabled", local7_7_mf06fd231972a572d);
                  local3_2_mf06fd231972a572d = local3_2_mf06fd231972a572d.subtract(local8_8_mf06fd231972a572d);
               }
            }
         }

         arg0_mf06fd231972a572d.setSelected(local4_3_mf06fd231972a572d);
      }
   }

   private boolean pollTaskInternal() {
      if (super.pollTask()) {
         return true;
      }

      if (this.tickRateManager.isSprinting() || this.haveTime()) {
         for (ServerLevel local2_4_m53e0177af75e38df : this.getAllLevels()) {
            if (local2_4_m53e0177af75e38df.getChunkSource().pollTask()) {
               return true;
            }
         }
      }

      return false;
   }

   public void subscribeToDebugSample(ServerPlayer arg0_m96128dd981dbb873, RemoteDebugSampleType arg1_m96128dd981dbb873) {
   }

   public boolean logIPs() {
      return true;
   }

   public boolean isRecordingMetrics() {
      return this.metricsRecorder.isRecording();
   }

   public String getLocalIp() {
      return this.localIp;
   }

   public void halt(boolean arg0_m68f85f2a04a1e967) {
      this.running = false;
      if (arg0_m68f85f2a04a1e967) {
         try {
            this.serverThread.join();
         } catch (InterruptedException local2_4_m68f85f2a04a1e967) {
            LOGGER.error("Error while shutting down", local2_4_m68f85f2a04a1e967);
         }
      }
   }

   private void readScoreboard(DimensionDataStorage arg0_m3021d820d5e743d7) {
      arg0_m3021d820d5e743d7.computeIfAbsent(this.getScoreboard().dataFactory(), "scoreboard");
   }

   @Override
   public int getPlayerCount() {
      return this.playerList.getPlayerCount();
   }

   public boolean isPvpAllowed() {
      return this.pvp;
   }

   public Iterable<ServerLevel> getAllLevels() {
      return this.levels.values();
   }

   public ProfileResults stopTimeProfiler() {
      if (this.debugCommandProfiler == null) {
         return EmptyProfileResults.EMPTY;
      }

      ProfileResults local1_2_m6c86b57ee5e2747c = this.debugCommandProfiler.stop(Util.getNanos(), this.tickCount);
      this.debugCommandProfiler = null;
      return local1_2_m6c86b57ee5e2747c;
   }

   public int getCompressionThreshold() {
      return 256;
   }

   public GameRules getGameRules() {
      return this.overworld().getGameRules();
   }

   public ModCheck getModdedStatus() {
      return ModCheck.identify("vanilla", this::getServerModName, "Server", MinecraftServer.class);
   }

   public RegistryAccess.Frozen registryAccess() {
      return this.registries.compositeAccess();
   }

   public void setFlightAllowed(boolean arg0_m9a5cc3209960e06a) {
      this.allowFlight = arg0_m9a5cc3209960e06a;
   }

   private void storeChunkIoError(CrashReport arg0_md6c15e791a9c6072, ChunkPos arg1_md6c15e791a9c6072, RegionStorageInfo arg2_md6c15e791a9c6072) {
      Util.ioPool()
         .execute(
            () -> {
               try {
                  Path local4_1_m5ef7baf2643c948c = this.getFile("debug");
                  FileUtil.createDirectoriesSafe(local4_1_m5ef7baf2643c948c);
                  String local5_2_m5ef7baf2643c948c = FileUtil.sanitizeName(arg2_md6c15e791a9c6072.level());
                  Path local6_3_m5ef7baf2643c948c = local4_1_m5ef7baf2643c948c.resolve(
                     "chunk-" + local5_2_m5ef7baf2643c948c + "-" + Util.getFilenameFormattedDateTime() + "-server.txt"
                  );
                  FileStore local7_4_m5ef7baf2643c948c = Files.getFileStore(local4_1_m5ef7baf2643c948c);
                  long local8_5_m5ef7baf2643c948c = local7_4_m5ef7baf2643c948c.getUsableSpace();
                  if (local8_5_m5ef7baf2643c948c < 8192L) {
                     LOGGER.warn("Not storing chunk IO report due to low space on drive {}", local7_4_m5ef7baf2643c948c.name());
                     return;
                  }

                  CrashReportCategory local10_8_m5ef7baf2643c948c = arg0_md6c15e791a9c6072.addCategory("Chunk Info");
                  local10_8_m5ef7baf2643c948c.setDetail("Level", arg2_md6c15e791a9c6072::level);
                  local10_8_m5ef7baf2643c948c.setDetail("Dimension", () -> arg2_md6c15e791a9c6072.dimension().location().toString());
                  local10_8_m5ef7baf2643c948c.setDetail("Storage", arg2_md6c15e791a9c6072::type);
                  local10_8_m5ef7baf2643c948c.setDetail("Position", arg1_md6c15e791a9c6072::toString);
                  arg0_md6c15e791a9c6072.saveToFile(local6_3_m5ef7baf2643c948c, ReportType.CHUNK_IO_ERROR);
                  LOGGER.info("Saved details to {}", arg0_md6c15e791a9c6072.getSaveFile());
               } catch (Exception local4_11_m5ef7baf2643c948c) {
                  LOGGER.warn("Failed to store chunk IO exception", local4_11_m5ef7baf2643c948c);
               }
            }
         );
   }

   private static CrashReport constructOrExtractCrashReport(Throwable arg0_m7ce236fb31875998) {
      ReportedException local1_1_m7ce236fb31875998 = null;

      for (Throwable local2_2_m7ce236fb31875998 = arg0_m7ce236fb31875998;
         local2_2_m7ce236fb31875998 != null;
         local2_2_m7ce236fb31875998 = local2_2_m7ce236fb31875998.getCause()
      ) {
         if (local2_2_m7ce236fb31875998 instanceof ReportedException local3_3_m7ce236fb31875998) {
            local1_1_m7ce236fb31875998 = local3_3_m7ce236fb31875998;
         }
      }

      CrashReport local2_6_m7ce236fb31875998;
      if (local1_1_m7ce236fb31875998 != null) {
         local2_6_m7ce236fb31875998 = local1_1_m7ce236fb31875998.getReport();
         if (local1_1_m7ce236fb31875998 != arg0_m7ce236fb31875998) {
            local2_6_m7ce236fb31875998.addCategory("Wrapped in").setDetailError("Wrapping exception", arg0_m7ce236fb31875998);
         }
      } else {
         local2_6_m7ce236fb31875998 = new CrashReport("Exception in server tick loop", arg0_m7ce236fb31875998);
      }

      return local2_6_m7ce236fb31875998;
   }

   public void doRunTask(TickTask arg0_mebb28469047b85ff) {
      Profiler.get().incrementCounter("runTask");
      super.doRunTask(arg0_mebb28469047b85ff);
   }

   @Nullable
   public SignatureValidator getProfileKeySignatureValidator() {
      return this.services.profileKeySignatureValidator();
   }

   private int computeNextAutosaveInterval() {
      float local1_2_m7fe7f5cc2e02461d;
      if (this.tickRateManager.isSprinting()) {
         long local2_1_m7fe7f5cc2e02461d = this.getAverageTickTimeNanos() + 1L;
         local1_2_m7fe7f5cc2e02461d = (float)TimeUtil.NANOSECONDS_PER_SECOND / (float)local2_1_m7fe7f5cc2e02461d;
      } else {
         local1_2_m7fe7f5cc2e02461d = this.tickRateManager.tickrate();
      }

      int local2_5_m7fe7f5cc2e02461d = 300;
      return Math.max(100, (int)(local1_2_m7fe7f5cc2e02461d * 300.0F));
   }

   public void setSingleplayerProfile(@Nullable GameProfile arg0_m16742bed58e1cc21) {
      this.singleplayerProfile = arg0_m16742bed58e1cc21;
   }

   protected boolean shouldRun(TickTask arg0_m3fbc946ce121be67) {
      return arg0_m3fbc946ce121be67.getTick() + 3 < this.tickCount || this.haveTime();
   }

   public ServerAdvancementManager getAdvancements() {
      return this.resources.managers.getAdvancements();
   }

   public void stopRecordingMetrics() {
      this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
   }

   public abstract int getFunctionCompilationLevel();

   @Override
   public boolean acceptsFailure() {
      return true;
   }

   private Optional<ServerStatus.Favicon> loadStatusIcon() {
      Optional<Path> local1_1_mef77d4219abdd459 = Optional.of(this.getFile("server-icon.png"))
         .filter(arg0_md3b202cd28e523e2 -> Files.isRegularFile(arg0_md3b202cd28e523e2))
         .or(() -> this.storageSource.getIconFile().filter(arg0_m2bf91c6567fd00e0 -> Files.isRegularFile(arg0_m2bf91c6567fd00e0)));
      return local1_1_mef77d4219abdd459.flatMap(arg0_mf6725c941452ab3c -> {
         try {
            BufferedImage local1_1_mf6725c941452ab3c = ImageIO.read(arg0_mf6725c941452ab3c.toFile());
            Preconditions.checkState(local1_1_mf6725c941452ab3c.getWidth() == 64, "Must be 64 pixels wide");
            Preconditions.checkState(local1_1_mf6725c941452ab3c.getHeight() == 64, "Must be 64 pixels high");
            ByteArrayOutputStream local2_6_mf6725c941452ab3c = new ByteArrayOutputStream();
            ImageIO.write(local1_1_mf6725c941452ab3c, "PNG", local2_6_mf6725c941452ab3c);
            return Optional.of(new ServerStatus.Favicon(local2_6_mf6725c941452ab3c.toByteArray()));
         } catch (Exception local1_9_mf6725c941452ab3c) {
            LOGGER.error("Couldn't load server icon", local1_9_mf6725c941452ab3c);
            return Optional.empty();
         }
      });
   }

   public boolean saveEverything(boolean arg0_m0397e8966d579040, boolean arg1_m0397e8966d579040, boolean arg2_m0397e8966d579040) {
      boolean local4_1_m0397e8966d579040;
      try {
         this.isSaving = true;
         this.getPlayerList().saveAll();
         local4_1_m0397e8966d579040 = this.saveAllChunks(arg0_m0397e8966d579040, arg1_m0397e8966d579040, arg2_m0397e8966d579040);
      } finally {
         this.isSaving = false;
      }

      return local4_1_m0397e8966d579040;
   }

   public RecipeManager getRecipeManager() {
      return this.resources.managers.getRecipeManager();
   }

   public int getAbsoluteMaxWorldSize() {
      return 29999984;
   }

   @Nullable
   public GameType getForcedGameType() {
      return null;
   }

   public void finishRecordingMetrics() {
      this.metricsRecorder.end();
   }

   public TextFilter createTextFilterForPlayer(ServerPlayer arg0_m516995a6c6a82f60) {
      return TextFilter.DUMMY;
   }

   @Override
   public void sendSystemMessage(Component arg0_m4a70cb2304a3d61a) {
      LOGGER.info(arg0_m4a70cb2304a3d61a.getString());
   }

   public static <S extends MinecraftServer> S spin(Function<Thread, S> arg0_m404230eebf704816) {
      AtomicReference<S> local1_1_m404230eebf704816 = new AtomicReference<>();
      Thread local2_2_m404230eebf704816 = new Thread(() -> local1_1_m404230eebf704816.get().runServer(), "Server thread");
      local2_2_m404230eebf704816.setUncaughtExceptionHandler(
         (arg0_m22ff75e2329f7b53, arg1_m22ff75e2329f7b53) -> LOGGER.error("Uncaught exception in server thread", arg1_m22ff75e2329f7b53)
      );
      if (Runtime.getRuntime().availableProcessors() > 4) {
         local2_2_m404230eebf704816.setPriority(8);
      }

      S local3_4_m404230eebf704816 = (S)arg0_m404230eebf704816.apply(local2_2_m404230eebf704816);
      local1_1_m404230eebf704816.set(local3_4_m404230eebf704816);
      local2_2_m404230eebf704816.start();
      return local3_4_m404230eebf704816;
   }

   public boolean isResourcePackRequired() {
      return this.getServerResourcePack().filter(MinecraftServer.ServerResourcePackInfo::isRequired).isPresent();
   }

   private void finishMeasuringTaskExecutionTime() {
      if (this.isTickTimeLoggingEnabled()) {
         SampleLogger local1_1_m15c531275bfe6692 = this.getTickTimeLogger();
         local1_1_m15c531275bfe6692.logPartialSample(
            Util.getNanos() - this.taskExecutionStartNanos - this.idleTimeNanos, TpsDebugDimensions.SCHEDULED_TASKS.ordinal()
         );
         local1_1_m15c531275bfe6692.logPartialSample(this.idleTimeNanos, TpsDebugDimensions.IDLE.ordinal());
      }
   }

   public void cancelRecordingMetrics() {
      this.metricsRecorder.cancel();
   }

   public KeyPair getKeyPair() {
      return this.keyPair;
   }

   @Override
   public Thread getRunningThread() {
      return this.serverThread;
   }

   public boolean hidesOnlinePlayers() {
      return false;
   }

   public Commands getCommands() {
      return this.resources.managers.getCommands();
   }

   public boolean enforceSecureProfile() {
      return false;
   }

   public void invalidateStatus() {
      this.lastServerStatus = 0L;
   }

   public PotionBrewing potionBrewing() {
      return this.potionBrewing;
   }

   private void dumpMiscStats(Path arg0_mb59cf18eac3368a1) throws IOException {
      try (Writer local2_1_mb59cf18eac3368a1 = Files.newBufferedWriter(arg0_mb59cf18eac3368a1)) {
         local2_1_mb59cf18eac3368a1.write(String.format(Locale.ROOT, "pending_tasks: %d\n", this.getPendingTasksCount()));
         local2_1_mb59cf18eac3368a1.write(String.format(Locale.ROOT, "average_tick_time: %f\n", this.getCurrentSmoothedTickTime()));
         local2_1_mb59cf18eac3368a1.write(String.format(Locale.ROOT, "tick_times: %s\n", Arrays.toString(this.tickTimesNanos)));
         local2_1_mb59cf18eac3368a1.write(String.format(Locale.ROOT, "queue: %s\n", Util.backgroundExecutor()));
      }
   }

   public ServerLinks serverLinks() {
      return ServerLinks.EMPTY;
   }

   public int getSpawnRadius(@Nullable ServerLevel arg0_md6b0ca181d5f1b07) {
      return arg0_md6b0ca181d5f1b07 != null ? arg0_md6b0ca181d5f1b07.getGameRules().getInt(GameRules.RULE_SPAWN_RADIUS) : 10;
   }

   public boolean isUnderSpawnProtection(ServerLevel arg0_m14138db09baef2e1, BlockPos arg1_m14138db09baef2e1, Player arg2_m14138db09baef2e1) {
      return false;
   }

   protected void createLevels(ChunkProgressListener arg0_m7d82d982007a9886) {
      ServerLevelData local2_1_m7d82d982007a9886 = this.worldData.overworldData();
      boolean local3_2_m7d82d982007a9886 = this.worldData.isDebugWorld();
      Registry<LevelStem> local4_3_m7d82d982007a9886 = this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM);
      WorldOptions local5_4_m7d82d982007a9886 = this.worldData.worldGenOptions();
      long local6_5_m7d82d982007a9886 = local5_4_m7d82d982007a9886.seed();
      long local8_6_m7d82d982007a9886 = BiomeManager.obfuscateSeed(local6_5_m7d82d982007a9886);
      List<CustomSpawner> local10_7_m7d82d982007a9886 = ImmutableList.of(
         new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(local2_1_m7d82d982007a9886)
      );
      LevelStem local11_8_m7d82d982007a9886 = local4_3_m7d82d982007a9886.getValue(LevelStem.OVERWORLD);
      ServerLevel local12_9_m7d82d982007a9886 = new ServerLevel(
         this,
         this.executor,
         this.storageSource,
         local2_1_m7d82d982007a9886,
         Level.OVERWORLD,
         local11_8_m7d82d982007a9886,
         arg0_m7d82d982007a9886,
         local3_2_m7d82d982007a9886,
         local8_6_m7d82d982007a9886,
         local10_7_m7d82d982007a9886,
         true,
         null
      );
      this.levels.put(Level.OVERWORLD, local12_9_m7d82d982007a9886);
      DimensionDataStorage local13_10_m7d82d982007a9886 = local12_9_m7d82d982007a9886.getDataStorage();
      this.readScoreboard(local13_10_m7d82d982007a9886);
      this.commandStorage = new CommandStorage(local13_10_m7d82d982007a9886);
      WorldBorder local14_11_m7d82d982007a9886 = local12_9_m7d82d982007a9886.getWorldBorder();
      if (!local2_1_m7d82d982007a9886.isInitialized()) {
         try {
            setInitialSpawn(
               local12_9_m7d82d982007a9886, local2_1_m7d82d982007a9886, local5_4_m7d82d982007a9886.generateBonusChest(), local3_2_m7d82d982007a9886
            );
            local2_1_m7d82d982007a9886.setInitialized(true);
            if (local3_2_m7d82d982007a9886) {
               this.setupDebugLevel(this.worldData);
            }
         } catch (Throwable local15_15_m7d82d982007a9886) {
            CrashReport local16_16_m7d82d982007a9886 = CrashReport.forThrowable(local15_15_m7d82d982007a9886, "Exception initializing level");

            try {
               local12_9_m7d82d982007a9886.fillReportDetails(local16_16_m7d82d982007a9886);
            } catch (Throwable var22) {
            }

            throw new ReportedException(local16_16_m7d82d982007a9886);
         }

         local2_1_m7d82d982007a9886.setInitialized(true);
      }

      this.getPlayerList().addWorldborderListener(local12_9_m7d82d982007a9886);
      if (this.worldData.getCustomBossEvents() != null) {
         this.getCustomBossEvents().load(this.worldData.getCustomBossEvents(), this.registryAccess());
      }

      RandomSequences local15_23_m7d82d982007a9886 = local12_9_m7d82d982007a9886.getRandomSequences();

      for (Entry<ResourceKey<LevelStem>, LevelStem> local17_25_m7d82d982007a9886 : local4_3_m7d82d982007a9886.entrySet()) {
         ResourceKey<LevelStem> local18_26_m7d82d982007a9886 = local17_25_m7d82d982007a9886.getKey();
         if (local18_26_m7d82d982007a9886 != LevelStem.OVERWORLD) {
            ResourceKey<Level> local19_27_m7d82d982007a9886 = ResourceKey.create(Registries.DIMENSION, local18_26_m7d82d982007a9886.location());
            DerivedLevelData local20_28_m7d82d982007a9886 = new DerivedLevelData(this.worldData, local2_1_m7d82d982007a9886);
            ServerLevel local21_29_m7d82d982007a9886 = new ServerLevel(
               this,
               this.executor,
               this.storageSource,
               local20_28_m7d82d982007a9886,
               local19_27_m7d82d982007a9886,
               local17_25_m7d82d982007a9886.getValue(),
               arg0_m7d82d982007a9886,
               local3_2_m7d82d982007a9886,
               local8_6_m7d82d982007a9886,
               ImmutableList.of(),
               false,
               local15_23_m7d82d982007a9886
            );
            local14_11_m7d82d982007a9886.addListener(new BorderChangeListener.DelegateBorderChangeListener(local21_29_m7d82d982007a9886.getWorldBorder()));
            this.levels.put(local19_27_m7d82d982007a9886, local21_29_m7d82d982007a9886);
         }
      }

      local14_11_m7d82d982007a9886.applySettings(local2_1_m7d82d982007a9886.getWorldBorder());
   }

   public CompletableFuture<Void> reloadResources(Collection<String> arg0_mb399c2644da0e5f7) {
      CompletableFuture<Void> local2_1_mb399c2644da0e5f7 = CompletableFuture.<ImmutableList>supplyAsync(
            () -> arg0_mb399c2644da0e5f7.stream()
               .map(this.packRepository::getPack)
               .filter(Objects::nonNull)
               .map(Pack::open)
               .collect(ImmutableList.toImmutableList()),
            this
         )
         .thenCompose(
            arg0_m1302559ef006067d -> {
               CloseableResourceManager local2_1_m1302559ef006067d = new MultiPackResourceManager(PackType.SERVER_DATA, arg0_m1302559ef006067d);
               List<Registry.PendingTags<?>> local3_2_m1302559ef006067d = TagLoader.loadTagsForExistingRegistries(
                  local2_1_m1302559ef006067d, this.registries.compositeAccess()
               );
               return ReloadableServerResources.loadResources(
                     local2_1_m1302559ef006067d,
                     this.registries,
                     local3_2_m1302559ef006067d,
                     this.worldData.enabledFeatures(),
                     this.isDedicatedServer() ? Commands.CommandSelection.DEDICATED : Commands.CommandSelection.INTEGRATED,
                     this.getFunctionCompilationLevel(),
                     this.executor,
                     this
                  )
                  .whenComplete((arg1_m08c5c52ad10a0308, arg2_m08c5c52ad10a0308) -> {
                     if (arg2_m08c5c52ad10a0308 != null) {
                        local2_1_m1302559ef006067d.close();
                     }
                  })
                  .thenApply(arg1_m92c249780a99b4c5 -> new MinecraftServer.ReloadableResources(local2_1_m1302559ef006067d, arg1_m92c249780a99b4c5));
            }
         )
         .thenAcceptAsync(
            arg1_mf1f7c86d3faae361 -> {
               this.resources.close();
               this.resources = arg1_mf1f7c86d3faae361;
               this.packRepository.setSelected(arg0_mb399c2644da0e5f7);
               WorldDataConfiguration local3_1_mf1f7c86d3faae361 = new WorldDataConfiguration(
                  getSelectedPacks(this.packRepository, true), this.worldData.enabledFeatures()
               );
               this.worldData.setDataConfiguration(local3_1_mf1f7c86d3faae361);
               this.resources.managers.updateStaticRegistryTags();
               this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
               this.getPlayerList().saveAll();
               this.getPlayerList().reloadResources();
               this.functionManager.replaceLibrary(this.resources.managers.getFunctionLibrary());
               this.structureTemplateManager.onResourceManagerReload(this.resources.resourceManager);
               this.fuelValues = FuelValues.vanillaBurnTimes(this.registries.compositeAccess(), this.worldData.enabledFeatures());
            },
            this
         );
      if (this.isSameThread()) {
         this.managedBlock(local2_1_mb399c2644da0e5f7::isDone);
      }

      return local2_1_mb399c2644da0e5f7;
   }

   public boolean getPreventProxyConnections() {
      return this.preventProxyConnections;
   }

   protected abstract boolean initServer() throws IOException;

   public PlayerList getPlayerList() {
      return this.playerList;
   }

   protected void tickChildren(BooleanSupplier arg0_m194c0c6ad44fd887) {
      ProfilerFiller local2_1_m194c0c6ad44fd887 = Profiler.get();
      this.getPlayerList().getPlayers().forEach(arg0_ma6307e51edcbdea5 -> arg0_ma6307e51edcbdea5.connection.suspendFlushing());
      local2_1_m194c0c6ad44fd887.push("commandFunctions");
      this.getFunctions().tick();
      local2_1_m194c0c6ad44fd887.popPush("levels");

      for (ServerLevel local4_3_m194c0c6ad44fd887 : this.getAllLevels()) {
         local2_1_m194c0c6ad44fd887.push(() -> local4_3_m194c0c6ad44fd887 + " " + local4_3_m194c0c6ad44fd887.dimension().location());
         if (this.tickCount % 20 == 0) {
            local2_1_m194c0c6ad44fd887.push("timeSync");
            this.synchronizeTime(local4_3_m194c0c6ad44fd887);
            local2_1_m194c0c6ad44fd887.pop();
         }

         local2_1_m194c0c6ad44fd887.push("tick");

         try {
            local4_3_m194c0c6ad44fd887.tick(arg0_m194c0c6ad44fd887);
         } catch (Throwable local5_8_m194c0c6ad44fd887) {
            CrashReport local6_9_m194c0c6ad44fd887 = CrashReport.forThrowable(local5_8_m194c0c6ad44fd887, "Exception ticking world");
            local4_3_m194c0c6ad44fd887.fillReportDetails(local6_9_m194c0c6ad44fd887);
            throw new ReportedException(local6_9_m194c0c6ad44fd887);
         }

         local2_1_m194c0c6ad44fd887.pop();
         local2_1_m194c0c6ad44fd887.pop();
      }

      local2_1_m194c0c6ad44fd887.popPush("connection");
      this.tickConnection();
      local2_1_m194c0c6ad44fd887.popPush("players");
      this.playerList.tick();
      if (SharedConstants.IS_RUNNING_IN_IDE && this.tickRateManager.runsNormally()) {
         GameTestTicker.SINGLETON.tick();
      }

      local2_1_m194c0c6ad44fd887.popPush("server gui refresh");

      for (int local3_14_m194c0c6ad44fd887 = 0; local3_14_m194c0c6ad44fd887 < this.tickables.size(); local3_14_m194c0c6ad44fd887++) {
         this.tickables.get(local3_14_m194c0c6ad44fd887).run();
      }

      local2_1_m194c0c6ad44fd887.popPush("send chunks");

      for (ServerPlayer local4_17_m194c0c6ad44fd887 : this.playerList.getPlayers()) {
         local4_17_m194c0c6ad44fd887.connection.chunkSender.sendNextChunks(local4_17_m194c0c6ad44fd887);
         local4_17_m194c0c6ad44fd887.connection.resumeFlushing();
      }

      local2_1_m194c0c6ad44fd887.pop();
   }

   @Override
   public void close() {
      this.stopServer();
   }

   public LayeredRegistryAccess<RegistryLayer> registries() {
      return this.registries;
   }

   private boolean haveTime() {
      return this.runningTask() || Util.getNanos() < (this.mayHaveDelayedTasks ? this.delayedTasksMaxNextTickTimeNanos : this.nextTickTimeNanos);
   }

   public boolean usesAuthentication() {
      return this.onlineMode;
   }

   public void setEnforceWhitelist(boolean arg0_md70ebfa1ad487cb1) {
      this.enforceWhitelist = arg0_md70ebfa1ad487cb1;
   }

   @Override
   public int getMaxPlayers() {
      return this.playerList.getMaxPlayers();
   }

   public int getScaledTrackingDistance(int arg0_m6e42a448081a2c09) {
      return arg0_m6e42a448081a2c09;
   }

   public long getAverageTickTimeNanos() {
      return this.aggregatedTickTimesNanos / Math.min(100, Math.max(this.tickCount, 1));
   }

   public abstract boolean isTickTimeLoggingEnabled();

   protected void runServer() {
      try {
         if (!this.initServer()) {
            throw new IllegalStateException("Failed to initialize server");
         }

         this.nextTickTimeNanos = Util.getNanos();
         this.statusIcon = this.loadStatusIcon().orElse(null);
         this.status = this.buildServerStatus();

         while (this.running) {
            long local1_3_m1e74a67bb56889ea;
            if (!this.isPaused() && this.tickRateManager.isSprinting() && this.tickRateManager.checkShouldSprintThisTick()) {
               local1_3_m1e74a67bb56889ea = 0L;
               this.nextTickTimeNanos = Util.getNanos();
               this.lastOverloadWarningNanos = this.nextTickTimeNanos;
            } else {
               local1_3_m1e74a67bb56889ea = this.tickRateManager.nanosecondsPerTick();
               long local3_6_m1e74a67bb56889ea = Util.getNanos() - this.nextTickTimeNanos;
               if (local3_6_m1e74a67bb56889ea > OVERLOADED_THRESHOLD_NANOS + 20L * local1_3_m1e74a67bb56889ea
                  && this.nextTickTimeNanos - this.lastOverloadWarningNanos >= OVERLOADED_WARNING_INTERVAL_NANOS + 100L * local1_3_m1e74a67bb56889ea) {
                  long local5_7_m1e74a67bb56889ea = local3_6_m1e74a67bb56889ea / local1_3_m1e74a67bb56889ea;
                  LOGGER.warn(
                     "Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind",
                     local3_6_m1e74a67bb56889ea / TimeUtil.NANOSECONDS_PER_MILLISECOND,
                     local5_7_m1e74a67bb56889ea
                  );
                  this.nextTickTimeNanos += local5_7_m1e74a67bb56889ea * local1_3_m1e74a67bb56889ea;
                  this.lastOverloadWarningNanos = this.nextTickTimeNanos;
               }
            }

            boolean local3_11_m1e74a67bb56889ea = local1_3_m1e74a67bb56889ea == 0L;
            if (this.debugCommandProfilerDelayStart) {
               this.debugCommandProfilerDelayStart = false;
               this.debugCommandProfiler = new MinecraftServer.TimeProfiler(Util.getNanos(), this.tickCount);
            }

            this.nextTickTimeNanos += local1_3_m1e74a67bb56889ea;

            try (Profiler.Scope local4_14_m1e74a67bb56889ea = Profiler.use(this.createProfiler())) {
               ProfilerFiller local5_15_m1e74a67bb56889ea = Profiler.get();
               local5_15_m1e74a67bb56889ea.push("tick");
               this.tickFrame.start();
               this.tickServer(local3_11_m1e74a67bb56889ea ? () -> false : this::haveTime);
               this.tickFrame.end();
               local5_15_m1e74a67bb56889ea.popPush("nextTickWait");
               this.mayHaveDelayedTasks = true;
               this.delayedTasksMaxNextTickTimeNanos = Math.max(Util.getNanos() + local1_3_m1e74a67bb56889ea, this.nextTickTimeNanos);
               this.startMeasuringTaskExecutionTime();
               this.waitUntilNextTick();
               this.finishMeasuringTaskExecutionTime();
               if (local3_11_m1e74a67bb56889ea) {
                  this.tickRateManager.endTickWork();
               }

               local5_15_m1e74a67bb56889ea.pop();
               this.logFullTickTime();
            } finally {
               this.endMetricsRecordingTick();
            }

            this.isReady = true;
            JvmProfiler.INSTANCE.onServerTick(this.smoothedTickTimeMillis);
         }
      } catch (Throwable local1_42_m1e74a67bb56889ea) {
         LOGGER.error("Encountered an unexpected exception", local1_42_m1e74a67bb56889ea);
         CrashReport local2_43_m1e74a67bb56889ea = constructOrExtractCrashReport(local1_42_m1e74a67bb56889ea);
         this.fillSystemReport(local2_43_m1e74a67bb56889ea.getSystemReport());
         Path local3_44_m1e74a67bb56889ea = this.getServerDirectory()
            .resolve("crash-reports")
            .resolve("crash-" + Util.getFilenameFormattedDateTime() + "-server.txt");
         if (local2_43_m1e74a67bb56889ea.saveToFile(local3_44_m1e74a67bb56889ea, ReportType.CRASH)) {
            LOGGER.error("This crash report has been saved to: {}", local3_44_m1e74a67bb56889ea.toAbsolutePath());
         } else {
            LOGGER.error("We were unable to save this crash report to disk.");
         }

         this.onServerCrash(local2_43_m1e74a67bb56889ea);
      } finally {
         try {
            this.stopped = true;
            this.stopServer();
         } catch (Throwable local11_63_m1e74a67bb56889ea) {
            LOGGER.error("Exception stopping the server", local11_63_m1e74a67bb56889ea);
         } finally {
            if (this.services.profileCache() != null) {
               this.services.profileCache().clearExecutor();
            }

            this.onServerExit();
         }
      }
   }

   private void autoSave() {
      this.ticksUntilAutosave = this.computeNextAutosaveInterval();
      LOGGER.debug("Autosave started");
      ProfilerFiller local1_1_m5e81b89c0d534806 = Profiler.get();
      local1_1_m5e81b89c0d534806.push("save");
      this.saveEverything(true, false, false);
      local1_1_m5e81b89c0d534806.pop();
      LOGGER.debug("Autosave finished");
   }

   public FuelValues fuelValues() {
      return this.fuelValues;
   }

   protected int pauseWhileEmptySeconds() {
      return 0;
   }

   @Override
   public String getServerVersion() {
      return SharedConstants.getCurrentVersion().getName();
   }

   public boolean publishServer(@Nullable GameType arg0_ma2e15629ed5c1ea2, boolean arg1_ma2e15629ed5c1ea2, int arg2_ma2e15629ed5c1ea2) {
      return false;
   }

   public void reportPacketHandlingException(Throwable arg0_m3c830c2ccd15b8b0, PacketType<?> arg1_m3c830c2ccd15b8b0) {
      this.suppressedExceptions.addEntry("packet/" + arg1_m3c830c2ccd15b8b0.toString(), arg0_m3c830c2ccd15b8b0);
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public Path getServerDirectory() {
      return Path.of("");
   }

   public static boolean throwIfFatalException() {
      RuntimeException local0_0_m94c53dc211c7b364 = fatalException.get();
      if (local0_0_m94c53dc211c7b364 != null) {
         throw local0_0_m94c53dc211c7b364;
      } else {
         return true;
      }
   }

   public static WorldDataConfiguration configurePackRepository(
      PackRepository arg0_m965a262e825992a1, WorldDataConfiguration arg1_m965a262e825992a1, boolean arg2_m965a262e825992a1, boolean arg3_m965a262e825992a1
   ) {
      DataPackConfig local4_1_m965a262e825992a1 = arg1_m965a262e825992a1.dataPacks();
      FeatureFlagSet local5_4_m965a262e825992a1 = arg2_m965a262e825992a1 ? FeatureFlagSet.of() : arg1_m965a262e825992a1.enabledFeatures();
      FeatureFlagSet local6_7_m965a262e825992a1 = arg2_m965a262e825992a1 ? FeatureFlags.REGISTRY.allFlags() : arg1_m965a262e825992a1.enabledFeatures();
      arg0_m965a262e825992a1.reload();
      if (arg3_m965a262e825992a1) {
         return configureRepositoryWithSelection(arg0_m965a262e825992a1, List.of("vanilla"), local5_4_m965a262e825992a1, false);
      }

      Set<String> local7_9_m965a262e825992a1 = Sets.newLinkedHashSet();

      for (String local9_11_m965a262e825992a1 : local4_1_m965a262e825992a1.getEnabled()) {
         if (arg0_m965a262e825992a1.isAvailable(local9_11_m965a262e825992a1)) {
            local7_9_m965a262e825992a1.add(local9_11_m965a262e825992a1);
         } else {
            LOGGER.warn("Missing data pack {}", local9_11_m965a262e825992a1);
         }
      }

      for (Pack local9_16_m965a262e825992a1 : arg0_m965a262e825992a1.getAvailablePacks()) {
         String local10_17_m965a262e825992a1 = local9_16_m965a262e825992a1.getId();
         if (!local4_1_m965a262e825992a1.getDisabled().contains(local10_17_m965a262e825992a1)) {
            FeatureFlagSet local11_18_m965a262e825992a1 = local9_16_m965a262e825992a1.getRequestedFeatures();
            boolean local12_19_m965a262e825992a1 = local7_9_m965a262e825992a1.contains(local10_17_m965a262e825992a1);
            if (!local12_19_m965a262e825992a1 && local9_16_m965a262e825992a1.getPackSource().shouldAddAutomatically()) {
               if (local11_18_m965a262e825992a1.isSubsetOf(local6_7_m965a262e825992a1)) {
                  LOGGER.info("Found new data pack {}, loading it automatically", local10_17_m965a262e825992a1);
                  local7_9_m965a262e825992a1.add(local10_17_m965a262e825992a1);
               } else {
                  LOGGER.info(
                     "Found new data pack {}, but can't load it due to missing features {}",
                     local10_17_m965a262e825992a1,
                     FeatureFlags.printMissingFlags(local6_7_m965a262e825992a1, local11_18_m965a262e825992a1)
                  );
               }
            }

            if (local12_19_m965a262e825992a1 && !local11_18_m965a262e825992a1.isSubsetOf(local6_7_m965a262e825992a1)) {
               LOGGER.warn(
                  "Pack {} requires features {} that are not enabled for this world, disabling pack.",
                  local10_17_m965a262e825992a1,
                  FeatureFlags.printMissingFlags(local6_7_m965a262e825992a1, local11_18_m965a262e825992a1)
               );
               local7_9_m965a262e825992a1.remove(local10_17_m965a262e825992a1);
            }
         }
      }

      if (local7_9_m965a262e825992a1.isEmpty()) {
         LOGGER.info("No datapacks selected, forcing vanilla");
         local7_9_m965a262e825992a1.add("vanilla");
      }

      return configureRepositoryWithSelection(arg0_m965a262e825992a1, local7_9_m965a262e825992a1, local5_4_m965a262e825992a1, true);
   }

   public long[] getTickTimesNanos() {
      return this.tickTimesNanos;
   }

   @Override
   public void managedBlock(BooleanSupplier arg0_m989df78bb987f418) {
      super.managedBlock(() -> throwIfFatalException() && arg0_m989df78bb987f418.getAsBoolean());
   }

   public boolean isTimeProfilerRunning() {
      return this.debugCommandProfilerDelayStart || this.debugCommandProfiler != null;
   }

   public void logChatMessage(Component arg0_mf76dcd359d5a1fe5, ChatType.Bound arg1_mf76dcd359d5a1fe5, @Nullable String arg2_mf76dcd359d5a1fe5) {
      String local4_1_mf76dcd359d5a1fe5 = arg1_mf76dcd359d5a1fe5.decorate(arg0_mf76dcd359d5a1fe5).getString();
      if (arg2_mf76dcd359d5a1fe5 != null) {
         LOGGER.info("[{}] {}", arg2_mf76dcd359d5a1fe5, local4_1_mf76dcd359d5a1fe5);
      } else {
         LOGGER.info("{}", local4_1_mf76dcd359d5a1fe5);
      }
   }

   @Nullable
   public GameProfile getSingleplayerProfile() {
      return this.singleplayerProfile;
   }

   public static void setFatalException(RuntimeException arg0_m91f6a8a988b8c40e) {
      fatalException.compareAndSet(null, arg0_m91f6a8a988b8c40e);
   }

   public void setDifficulty(Difficulty arg0_m3086ed65c09401db, boolean arg1_m3086ed65c09401db) {
      if (arg1_m3086ed65c09401db || !this.worldData.isDifficultyLocked()) {
         this.worldData.setDifficulty(this.worldData.isHardcore() ? Difficulty.HARD : arg0_m3086ed65c09401db);
         this.updateMobSpawningFlags();
         this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
      }
   }

   public final ServerLevel overworld() {
      return this.levels.get(Level.OVERWORLD);
   }

   @Override
   public void reportChunkSaveFailure(Throwable arg0_m712e0d3a3460b15d, RegionStorageInfo arg1_m712e0d3a3460b15d, ChunkPos arg2_m712e0d3a3460b15d) {
      LOGGER.error("Failed to save chunk {},{}", arg2_m712e0d3a3460b15d.x, arg2_m712e0d3a3460b15d.z, arg0_m712e0d3a3460b15d);
      this.suppressedExceptions.addEntry("chunk/save", arg0_m712e0d3a3460b15d);
      this.storeChunkIoError(CrashReport.forThrowable(arg0_m712e0d3a3460b15d, "Chunk save failure"), arg2_m712e0d3a3460b15d, arg1_m712e0d3a3460b15d);
   }

   @Override
   public boolean acceptsSuccess() {
      return true;
   }

   public void setPreventProxyConnections(boolean arg0_m9cd013bb999bfa71) {
      this.preventProxyConnections = arg0_m9cd013bb999bfa71;
   }

   public ResourceManager getResourceManager() {
      return this.resources.resourceManager;
   }

   public void setDefaultGameType(GameType arg0_m7d14da70bf60b071) {
      this.worldData.setGameType(arg0_m7d14da70bf60b071);
   }

   public WorldData getWorldData() {
      return this.worldData;
   }

   public void setDemo(boolean arg0_mf8afa9514401a4ef) {
      this.isDemo = arg0_mf8afa9514401a4ef;
   }

   public void addTickable(Runnable arg0_md32ed20a09465d79) {
      this.tickables.add(arg0_md32ed20a09465d79);
   }

   public boolean isReady() {
      return this.isReady;
   }

   public TickTask wrapRunnable(Runnable arg0_m70c78972c62ea7f6) {
      return new TickTask(this.tickCount, arg0_m70c78972c62ea7f6);
   }

   protected void initializeKeyPair() {
      LOGGER.info("Generating keypair");

      try {
         this.keyPair = Crypt.generateKeyPair();
      } catch (net.minecraft.util.CryptException local1_4_m4a17165fc0182b85) {
         throw new IllegalStateException("Failed to generate key pair", local1_4_m4a17165fc0182b85);
      }
   }

   public SystemReport fillSystemReport(SystemReport arg0_m722ef87ef6471171) {
      arg0_m722ef87ef6471171.setDetail("Server Running", () -> Boolean.toString(this.running));
      if (this.playerList != null) {
         arg0_m722ef87ef6471171.setDetail(
            "Player Count", () -> this.playerList.getPlayerCount() + " / " + this.playerList.getMaxPlayers() + "; " + this.playerList.getPlayers()
         );
      }

      arg0_m722ef87ef6471171.setDetail("Active Data Packs", () -> PackRepository.displayPackList(this.packRepository.getSelectedPacks()));
      arg0_m722ef87ef6471171.setDetail("Available Data Packs", () -> PackRepository.displayPackList(this.packRepository.getAvailablePacks()));
      arg0_m722ef87ef6471171.setDetail(
         "Enabled Feature Flags",
         () -> FeatureFlags.REGISTRY.toNames(this.worldData.enabledFeatures()).stream().map(ResourceLocation::toString).collect(Collectors.joining(", "))
      );
      arg0_m722ef87ef6471171.setDetail("World Generation", () -> this.worldData.worldGenSettingsLifecycle().toString());
      arg0_m722ef87ef6471171.setDetail("World Seed", () -> String.valueOf(this.worldData.worldGenOptions().seed()));
      arg0_m722ef87ef6471171.setDetail("Suppressed Exceptions", this.suppressedExceptions::dump);
      if (this.serverId != null) {
         arg0_m722ef87ef6471171.setDetail("Server Id", () -> this.serverId);
      }

      return this.fillServerSystemReport(arg0_m722ef87ef6471171);
   }

   record ReloadableResources(CloseableResourceManager resourceManager, ReloadableServerResources managers) implements AutoCloseable {
      @Override
      public void close() {
         this.resourceManager.close();
      }
   }

   public record ServerResourcePackInfo(UUID id, String url, String hash, boolean isRequired, @Nullable Component prompt) {
   }

   static class TimeProfiler {
      final long startNanos;
      final int startTick;

      ProfileResults stop(final long arg0_m560e4e5cf8635f5e, final int arg1_m560e4e5cf8635f5e) {
         return new ProfileResults() {
            @Override
            public long getEndTimeNano() {
               return arg0_m560e4e5cf8635f5e;
            }

            @Override
            public boolean saveResults(Path var1) {
               return false;
            }

            @Override
            public List<ResultField> getTimes(String var1) {
               return Collections.emptyList();
            }

            @Override
            public int getStartTimeTicks() {
               return TimeProfiler.this.startTick;
            }

            @Override
            public int getEndTimeTicks() {
               return arg1_m560e4e5cf8635f5e;
            }

            @Override
            public String getProfilerResults() {
               return "";
            }

            @Override
            public long getStartTimeNano() {
               return TimeProfiler.this.startNanos;
            }
         };
      }

      TimeProfiler(long arg0_mcb6cae3a89da1e11, int arg1_mcb6cae3a89da1e11) {
         this.startNanos = arg0_mcb6cae3a89da1e11;
         this.startTick = arg1_mcb6cae3a89da1e11;
      }
   }
}
