package net.minecraft.client;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.impl.ClientTickEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.module.api.Module;
import britva.client.module.impl.combat.KillAura;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.player.VBSuckerPerformanceProfiler;
import britva.client.module.impl.utils.BetterMinecraft;
import britva.client.module.impl.utils.Bots;
import britva.client.screen.alpha.AlphaNoticeScreen;
import britva.client.screen.changelog.ChangelogScreen;
import britva.client.util.rotation.PlayerRotationInterpolator;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserFlag;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.yggdrasil.ProfileActionType;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.ServicesKeyType;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.ClientShutdownWatchdog;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.GlDebug;
import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.TimerQuery;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.datafixers.DataFixer;
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.FileUtil;
import net.minecraft.Optionull;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.Util;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpriteManager;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.BanNoticeScreens;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.OutOfMemoryScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.profiling.ClientMetricsSamplersProvider;
import net.minecraft.client.quickplay.QuickPlay;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.VirtualScreen;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.MapDecorationTextureManager;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.client.resources.PaintingTextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.sounds.MusicInfo;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.KeybindResolver;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.progress.ProcessorChunkProgressListener;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.FileZipper;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.ModCheck;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Unit;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.ContinuousProfiler;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.io.FileUtils;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.slf4j.Logger;
import sg.MenuWorldTransitionRenderer;
import sg.ClientTraceLog;
import com.mojang.blaze3d.TracyFrameCapture;
import sg.MenuWorldManager;
import sg.CombatFollowRecorder;
import sg.AutoRejoinController;
import sg.MenuSnapshotTransition;
import sg.FontPrewarmCoordinator;
import sg.DroneCoordinator;
import sg.NeuroBoostCoordinator;
import sg.ShaderPackManager;
import sg.GameInputPassthroughScreen;
import sg.MainThreadWatchdog;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.platform.GlUtil;

@OnlyIn(Dist.CLIENT)
public class Minecraft extends ReentrantBlockableEventLoop<Runnable> implements WindowEventHandler {
   static Minecraft instance;
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final boolean ON_OSX = Util.getPlatform() == Util.OS.OSX;
   public static final ResourceLocation DEFAULT_FONT = ResourceLocation.withDefaultNamespace("default");
   private static final ResourceLocation REGIONAL_COMPLIANCIES = ResourceLocation.withDefaultNamespace("regional_compliancies.json");
   private static final CompletableFuture<Unit> RESOURCE_RELOAD_INITIAL_TASK = CompletableFuture.completedFuture(Unit.INSTANCE);
   private static final Component SOCIAL_INTERACTIONS_NOT_AVAILABLE = Component.translatable("multiplayer.socialInteractions.not_available");
   private final long canary = Double.doubleToLongBits(Math.PI);
   private final Path resourcePackDirectory;
   private final CompletableFuture<ProfileResult> profileFuture;
   private final TextureManager textureManager;
   private final ShaderManager shaderManager;
   private final DataFixer fixerUpper;
   private final VirtualScreen virtualScreen;
   private final Window window;
   private final DeltaTracker.Timer deltaTracker = new DeltaTracker.Timer(20.0F, 0L, this::getTickTargetMillis);
   private final RenderBuffers renderBuffers;
   public final LevelRenderer levelRenderer;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private final ItemModelResolver itemModelResolver;
   private final ItemRenderer itemRenderer;
   private final MapRenderer mapRenderer;
   public final ParticleEngine particleEngine;
   public User user;
   public final Font font;
   public final Font fontFilterFishy;
   public final GameRenderer gameRenderer;
   public final DebugRenderer debugRenderer;
   private final AtomicReference<StoringChunkProgressListener> progressListener = new AtomicReference<>();
   public Gui gui;
   public final Options options;
   private final HotbarManager hotbarManager;
   public final MouseHandler mouseHandler;
   public final KeyboardHandler keyboardHandler;
   private InputType lastInputType = InputType.NONE;
   public final File gameDirectory;
   private final String launchedVersion;
   private final String versionType;
   private final Proxy proxy;
   private final LevelStorageSource levelSource;
   private final boolean demo;
   private final boolean allowsMultiplayer;
   private final boolean allowsChat;
   private final ReloadableResourceManager resourceManager;
   private final VanillaPackResources vanillaPackResources;
   private final DownloadedPackSource downloadedPackSource;
   private final PackRepository resourcePackRepository;
   private final LanguageManager languageManager;
   private final BlockColors blockColors;
   private final RenderTarget mainRenderTarget;
   @Nullable
   private final com.mojang.blaze3d.TracyFrameCapture tracyFrameCapture;
   private final SoundManager soundManager;
   private final MusicManager musicManager;
   private final FontManager fontManager;
   private final SplashManager splashManager;
   private final GpuWarnlistManager gpuWarnlistManager;
   private final PeriodicNotificationManager regionalCompliancies = new PeriodicNotificationManager(REGIONAL_COMPLIANCIES, Minecraft::countryEqualsISO3);
   private final YggdrasilAuthenticationService authenticationService;
   private final MinecraftSessionService minecraftSessionService;
   private final UserApiService userApiService;
   private final CompletableFuture<UserProperties> userPropertiesFuture;
   private final SkinManager skinManager;
   private final ModelManager modelManager;
   private final BlockRenderDispatcher blockRenderer;
   private final PaintingTextureManager paintingTextures;
   private final MobEffectTextureManager mobEffectTextures;
   private final MapTextureManager mapTextureManager;
   private final MapDecorationTextureManager mapDecorationTextures;
   private final GuiSpriteManager guiSprites;
   private final ToastManager toastManager;
   private final Tutorial tutorial;
   private final PlayerSocialManager playerSocialManager;
   private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
   private final ClientTelemetryManager telemetryManager;
   private final ProfileKeyPairManager profileKeyPairManager;
   private final RealmsDataFetcher realmsDataFetcher;
   private final QuickPlayLog quickPlayLog;
   @Nullable
   public MultiPlayerGameMode gameMode;
   @Nullable
   public ClientLevel level;
   @Nullable
   public LocalPlayer player;
   @Nullable
   private IntegratedServer singleplayerServer;
   @Nullable
   private Connection pendingConnection;
   private boolean isLocalServer;
   private BiFunction<EventState, TickEvent.Type, TickEvent> tickProvider;
   @Nullable
   public Entity cameraEntity;
   @Nullable
   public Entity crosshairPickEntity;
   @Nullable
   public HitResult hitResult;
   public int rightClickDelay;
   protected int missTime;
   private volatile boolean pause;
   private long lastNanoTime = Util.getNanos();
   private long lastTime;
   private int frames;
   public boolean noRender;
   @Nullable
   public Screen screen;
   @Nullable
   private Overlay overlay;
   private boolean clientLevelTeardownInProgress;
   Thread gameThread;
   private volatile boolean running;
   @Nullable
   private Supplier<CrashReport> delayedCrash;
   private static int fps;
   public String fpsString = "";
   private long frameTimeNs;
   private final FramerateLimitTracker framerateLimitTracker;
   public boolean wireframe;
   public boolean sectionPath;
   public boolean sectionVisibility;
   public boolean smartCull = true;
   private boolean windowActive;
   private final Queue<Runnable> progressTasks = Queues.newConcurrentLinkedQueue();
   @Nullable
   private CompletableFuture<Void> pendingReload;
   @Nullable
   private TutorialToast socialInteractionsToast;
   private int fpsPieRenderTicks;
   private final ContinuousProfiler fpsPieProfiler = new ContinuousProfiler(Util.timeSource, () -> this.fpsPieRenderTicks);
   private MetricsRecorder metricsRecorder = InactiveMetricsRecorder.INSTANCE;
   private final ResourceLoadStateTracker reloadStateTracker = new ResourceLoadStateTracker();
   private long savedCpuDuration;
   private double gpuUtilization;
   @Nullable
   private TimerQuery.FrameProfile currentFrameProfile;
   private final GameNarrator narrator;
   private final ChatListener chatListener;
   private ReportingContext reportingContext;
   private final CommandHistory commandHistory;
   private final DirectoryValidator directoryValidator;
   private boolean gameLoadFinished;
   private final long clientStartTimeMs;
   private long clientTickCount;
   private static final long HOOK_INTERVAL_NS = 50000000L;
   private long lastHookTime = Util.getNanos();
   private int accumulatedCalls;

   @Nullable
   public ClientPacketListener getConnection() {
      return this.player == null ? null : this.player.connection;
   }

   public void britvaSwapScreen(@Nullable Screen arg0_m8bb4381585325139) {
      Screen local2_1_m8bb4381585325139 = this.screen;
      if (local2_1_m8bb4381585325139 != arg0_m8bb4381585325139) {
         this.screen = arg0_m8bb4381585325139;
         if (arg0_m8bb4381585325139 == null) {
            if (local2_1_m8bb4381585325139 != null && !Bots.isOverlayVisible()) {
               this.mouseHandler.grabMouse();
            }
         } else if (local2_1_m8bb4381585325139 == null) {
            boolean local3_9_m8bb4381585325139 = arg0_m8bb4381585325139 instanceof sg.GameInputPassthroughScreen local4_4_m8bb4381585325139
                  && local4_4_m8bb4381585325139.passesGameInput()
               || AutoBuy.isSuppressedContainerScreen(arg0_m8bb4381585325139);
            if (!local3_9_m8bb4381585325139) {
               this.mouseHandler.releaseMouse();
               KeyMapping.releaseAll();
            }
         }

         if (arg0_m8bb4381585325139 != null) {
            try {
               arg0_m8bb4381585325139.resize(this, this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
            } catch (Throwable local3_14_m8bb4381585325139) {
               sg.ClientTraceLog.log("setScreen", "resize при подмене упал: " + local3_14_m8bb4381585325139);
            }
         }
      }
   }

   public void clearDownloadedResourcePacks() {
      if (BotSessionManager.getInstance().hasConnectedSession()) {
         sg.ClientTraceLog.log("resourcePack", "на сервере остались живые сессии — пак не выгружаем");
      } else {
         this.downloadedPackSource.cleanupAfterDisconnect();
         this.runAllTasks();
      }
   }

   public boolean isBlocked(UUID arg0_mfed43e2cbffc2fb9) {
      return this.getChatStatus().isChatAllowed(false)
         ? this.playerSocialManager.shouldHideMessageFrom(arg0_mfed43e2cbffc2fb9)
         : (this.player == null || !arg0_mfed43e2cbffc2fb9.equals(this.player.getUUID())) && !arg0_mfed43e2cbffc2fb9.equals(Util.NIL_UUID);
   }

   public PaintingTextureManager getPaintingTextures() {
      return this.paintingTextures;
   }

   private void baritonePlayerUpdatePost() {
      IBaritone local1_1_mc3e099dff8619551 = BaritoneAPI.getProvider().getBaritoneForPlayer(this.player);
      if (local1_1_mc3e099dff8619551 != null) {
         local1_1_mc3e099dff8619551.getGameEventHandler().onPlayerUpdate(new PlayerUpdateEvent(EventState.POST));
      }
   }

   public DataFixer getFixerUpper() {
      return this.fixerUpper;
   }

   public void destroy() {
      try {
         LOGGER.info("Stopping!");

         try {
            this.narrator.destroy();
         } catch (Throwable var7) {
         }

         try {
            if (this.level != null) {
               this.level.disconnect();
            }

            this.disconnect();
         } catch (Throwable var6) {
         }

         if (this.screen != null) {
            this.screen.removed();
         }

         this.close();
      } finally {
         Util.timeSource = System::nanoTime;
         if (this.delayedCrash == null) {
            System.exit(0);
         }
      }
   }

   public BlockRenderDispatcher getBlockRenderer() {
      return this.blockRenderer;
   }

   public void disconnect() {
      this.disconnect(new ProgressScreen(true), false);
   }

   public boolean isEnforceUnicode() {
      return this.options.forceUnicodeFont().get();
   }

   private void pickBlock() {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(this.player)) {
         if (this.hitResult != null && this.hitResult.getType() != HitResult.Type.MISS) {
            boolean local1_2_mcbdbba3d6971d9f3 = Screen.hasControlDown();
            HitResult local2_3_mcbdbba3d6971d9f3 = this.hitResult;
            Objects.requireNonNull(this.hitResult);
            Object local3_4_mcbdbba3d6971d9f3 = local2_3_mcbdbba3d6971d9f3;
            switch (local3_4_mcbdbba3d6971d9f3) {
               case BlockHitResult local6_7_mcbdbba3d6971d9f3:
                  this.gameMode.handlePickItemFromBlock(local6_7_mcbdbba3d6971d9f3.getBlockPos(), local1_2_mcbdbba3d6971d9f3);
                  break;
               case EntityHitResult local7_9_mcbdbba3d6971d9f3:
                  this.gameMode.handlePickItemFromEntity(local7_9_mcbdbba3d6971d9f3.getEntity(), local1_2_mcbdbba3d6971d9f3);
                  break;
               default:
            }
         }
      }
   }

   public CompletableFuture<Void> reloadResourcePacks() {
      return this.reloadResourcePacks(false, null);
   }

   public GpuWarnlistManager getGpuWarnlistManager() {
      return this.gpuWarnlistManager;
   }

   public boolean hasSingleplayerServer() {
      return this.isLocalServer && this.singleplayerServer != null;
   }

   public boolean isTextFilteringEnabled() {
      return this.userProperties().flag(UserFlag.PROFANITY_FILTER_ENABLED);
   }

   public void setLastInputType(InputType arg0_md23199e497ec33a5) {
      this.lastInputType = arg0_md23199e497ec33a5;
   }

   public boolean isLocalServer() {
      return this.isLocalServer;
   }

   @Nullable
   public Entity getCameraEntity() {
      return this.cameraEntity;
   }

   public static void crash(@Nullable Minecraft arg0_m83ef333fad7c25c8, File arg1_m83ef333fad7c25c8, CrashReport arg2_m83ef333fad7c25c8) {
      int local3_1_m83ef333fad7c25c8 = saveReport(arg1_m83ef333fad7c25c8, arg2_m83ef333fad7c25c8);
      if (arg0_m83ef333fad7c25c8 != null) {
         arg0_m83ef333fad7c25c8.soundManager.emergencyShutdown();
      }

      System.exit(local3_1_m83ef333fad7c25c8);
   }

   public Window getWindow() {
      return this.window;
   }

   public static boolean useAmbientOcclusion() {
      return instance.options.ambientOcclusion().get();
   }

   public RealmsDataFetcher realmsDataFetcher() {
      return this.realmsDataFetcher;
   }

   public boolean isRunning() {
      return this.running;
   }

   public boolean isPaused() {
      return this.pause;
   }

   public boolean allowsRealms() {
      return this.userProperties().flag(UserFlag.REALMS_ALLOWED) && this.multiplayerBan() == null;
   }

   private void fillUptime(CrashReportCategory arg0_m136d158f0cb02d62) {
      arg0_m136d158f0cb02d62.setDetail("JVM uptime", () -> formatSeconds(ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0));
      arg0_m136d158f0cb02d62.setDetail("Wall uptime", () -> formatSeconds((System.currentTimeMillis() - this.clientStartTimeMs) / 1000.0));
      arg0_m136d158f0cb02d62.setDetail("High-res time", () -> formatSeconds(Util.getMillis() / 1000.0));
      arg0_m136d158f0cb02d62.setDetail("Client ticks", () -> String.format(Locale.ROOT, "%d ticks / %.3fs", this.clientTickCount, this.clientTickCount / 20.0));
   }

   public MusicManager getMusicManager() {
      return this.musicManager;
   }

   private void debugClientMetricsCancel() {
      this.metricsRecorder.cancel();
      if (this.singleplayerServer != null) {
         this.singleplayerServer.cancelRecordingMetrics();
      }
   }

   public Minecraft(final GameConfig arg0_m435b546e7d38d8df) {
      super("Client");
      instance = this;
      this.clientStartTimeMs = System.currentTimeMillis();
      this.gameDirectory = arg0_m435b546e7d38d8df.location.gameDirectory;
      File local2_1_m435b546e7d38d8df = arg0_m435b546e7d38d8df.location.assetDirectory;
      this.resourcePackDirectory = arg0_m435b546e7d38d8df.location.resourcePackDirectory.toPath();
      this.launchedVersion = arg0_m435b546e7d38d8df.game.launchVersion;
      this.versionType = arg0_m435b546e7d38d8df.game.versionType;
      Path local3_2_m435b546e7d38d8df = this.gameDirectory.toPath();
      this.directoryValidator = LevelStorageSource.parseValidator(local3_2_m435b546e7d38d8df.resolve("allowed_symlinks.txt"));
      ClientPackSource local4_3_m435b546e7d38d8df = new ClientPackSource(arg0_m435b546e7d38d8df.location.getExternalAssetSource(), this.directoryValidator);
      this.downloadedPackSource = new DownloadedPackSource(this, local3_2_m435b546e7d38d8df.resolve("downloads"), arg0_m435b546e7d38d8df.user);
      RepositorySource local5_4_m435b546e7d38d8df = new FolderRepositorySource(
         this.resourcePackDirectory, PackType.CLIENT_RESOURCES, PackSource.DEFAULT, this.directoryValidator
      );
      this.resourcePackRepository = new PackRepository(
         local4_3_m435b546e7d38d8df, this.downloadedPackSource.createRepositorySource(), local5_4_m435b546e7d38d8df
      );
      this.vanillaPackResources = local4_3_m435b546e7d38d8df.getVanillaPack();
      this.proxy = arg0_m435b546e7d38d8df.user.proxy;
      this.authenticationService = new YggdrasilAuthenticationService(this.proxy);
      this.minecraftSessionService = this.authenticationService.createMinecraftSessionService();
      this.user = arg0_m435b546e7d38d8df.user.user;
      this.profileFuture = CompletableFuture.supplyAsync(
         () -> this.minecraftSessionService.fetchProfile(this.user.getProfileId(), true), Util.nonCriticalIoPool()
      );
      this.userApiService = this.createUserApiService(this.authenticationService, arg0_m435b546e7d38d8df);
      this.userPropertiesFuture = CompletableFuture.supplyAsync(() -> {
         try {
            return this.userApiService.fetchProperties();
         } catch (AuthenticationException local1_3_m376e8acb5494c3d6) {
            LOGGER.error("Failed to fetch user properties", local1_3_m376e8acb5494c3d6);
            return UserApiService.OFFLINE_PROPERTIES;
         }
      }, Util.nonCriticalIoPool());
      LOGGER.info("Setting user: {}", this.user.getName());
      LOGGER.debug("(Session ID is {})", this.user.getSessionId());
      this.demo = arg0_m435b546e7d38d8df.game.demo;
      this.allowsMultiplayer = !arg0_m435b546e7d38d8df.game.disableMultiplayer;
      this.allowsChat = !arg0_m435b546e7d38d8df.game.disableChat;
      this.singleplayerServer = null;
      KeybindResolver.setKeyResolver(KeyMapping::createNameSupplier);
      this.fixerUpper = DataFixers.getDataFixer();
      this.toastManager = new ToastManager(this);
      this.gameThread = Thread.currentThread();
      this.options = new Options(this, this.gameDirectory);
      RenderSystem.setShaderGlintAlpha(this.options.glintStrength().get());
      this.running = true;
      this.tutorial = new Tutorial(this, this.options);
      this.hotbarManager = new HotbarManager(local3_2_m435b546e7d38d8df, this.fixerUpper);
      LOGGER.info("Backend library: {}", RenderSystem.getBackendDescription());
      DisplayData local6_9_m435b546e7d38d8df;
      if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
         local6_9_m435b546e7d38d8df = new DisplayData(
            this.options.overrideWidth,
            this.options.overrideHeight,
            arg0_m435b546e7d38d8df.display.fullscreenWidth,
            arg0_m435b546e7d38d8df.display.fullscreenHeight,
            arg0_m435b546e7d38d8df.display.isFullscreen
         );
      } else {
         local6_9_m435b546e7d38d8df = arg0_m435b546e7d38d8df.display;
      }

      Util.timeSource = RenderSystem.initBackendSystem();
      this.virtualScreen = new VirtualScreen(this);
      this.window = this.virtualScreen.newWindow(local6_9_m435b546e7d38d8df, this.options.fullscreenVideoModeString, this.createTitle());
      this.setWindowActive(true);
      this.window.setWindowCloseCallback(new Runnable() {
         private boolean threadStarted;

         @Override
         public void run() {
            if (!this.threadStarted) {
               this.threadStarted = true;
               ClientShutdownWatchdog.startShutdownWatchdog(arg0_m435b546e7d38d8df.location.gameDirectory, Minecraft.this.gameThread.threadId());
            }
         }
      });
      GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS);

      try {
         this.window.setIcon(this.vanillaPackResources, SharedConstants.getCurrentVersion().isStable() ? IconSet.RELEASE : IconSet.SNAPSHOT);
      } catch (IOException local7_17_m435b546e7d38d8df) {
         LOGGER.error("Couldn't set icon", local7_17_m435b546e7d38d8df);
      }

      this.mouseHandler = new MouseHandler(this);
      this.mouseHandler.setup(this.window.getWindow());
      this.keyboardHandler = new KeyboardHandler(this);
      this.keyboardHandler.setup(this.window.getWindow());
      RenderSystem.initRenderer(this.options.glDebugVerbosity, false);
      this.mainRenderTarget = new MainTarget(this.window.getWidth(), this.window.getHeight());
      this.mainRenderTarget.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.mainRenderTarget.clear();
      this.resourceManager = new ReloadableResourceManager(PackType.CLIENT_RESOURCES);
      this.resourcePackRepository.reload();
      this.options.loadSelectedResourcePacks(this.resourcePackRepository);
      this.languageManager = new LanguageManager(this.options.languageCode, arg0_m08faa42f3533fdc1 -> {
         if (this.player != null) {
            this.player.connection.updateSearchTrees();
         }
      });
      this.resourceManager.registerReloadListener(this.languageManager);
      this.textureManager = new TextureManager(this.resourceManager);
      this.resourceManager.registerReloadListener(this.textureManager);
      this.shaderManager = new ShaderManager(this.textureManager, this::triggerResourcePackRecovery);
      this.resourceManager.registerReloadListener(this.shaderManager);
      this.skinManager = new SkinManager(local2_1_m435b546e7d38d8df.toPath().resolve("skins"), this.minecraftSessionService, this);
      this.levelSource = new LevelStorageSource(
         local3_2_m435b546e7d38d8df.resolve("saves"), local3_2_m435b546e7d38d8df.resolve("backups"), this.directoryValidator, this.fixerUpper
      );
      this.commandHistory = new CommandHistory(local3_2_m435b546e7d38d8df);
      this.soundManager = new SoundManager(this.options);
      this.resourceManager.registerReloadListener(this.soundManager);
      this.splashManager = new SplashManager(this.user);
      this.resourceManager.registerReloadListener(this.splashManager);
      this.musicManager = new MusicManager(this);
      this.fontManager = new FontManager(this.textureManager);
      this.font = this.fontManager.createFont();
      this.fontFilterFishy = this.fontManager.createFontFilterFishy();
      this.resourceManager.registerReloadListener(this.fontManager);
      this.updateFontOptions();
      this.resourceManager.registerReloadListener(new GrassColorReloadListener());
      this.resourceManager.registerReloadListener(new FoliageColorReloadListener());
      this.window.setErrorSection("Startup");
      RenderSystem.setupDefaultState(0, 0, this.window.getWidth(), this.window.getHeight());
      this.window.setErrorSection("Post startup");
      this.blockColors = BlockColors.createDefault();
      this.modelManager = new ModelManager(this.textureManager, this.blockColors, this.options.mipmapLevels().get());
      this.resourceManager.registerReloadListener(this.modelManager);
      EquipmentAssetManager local7_19_m435b546e7d38d8df = new EquipmentAssetManager();
      this.resourceManager.registerReloadListener(local7_19_m435b546e7d38d8df);
      this.itemModelResolver = new ItemModelResolver(this.modelManager);
      this.itemRenderer = new ItemRenderer(this.itemModelResolver);
      this.mapTextureManager = new MapTextureManager(this.textureManager);
      this.mapDecorationTextures = new MapDecorationTextureManager(this.textureManager);
      this.resourceManager.registerReloadListener(this.mapDecorationTextures);
      this.mapRenderer = new MapRenderer(this.mapDecorationTextures, this.mapTextureManager);

      try {
         int local8_21_m435b546e7d38d8df = Runtime.getRuntime().availableProcessors();
         Tesselator.init();
         this.renderBuffers = new RenderBuffers(local8_21_m435b546e7d38d8df);
      } catch (OutOfMemoryError local8_24_m435b546e7d38d8df) {
         TinyFileDialogs.tinyfd_messageBox(
            "Minecraft",
            "Oh no! The game was unable to allocate memory off-heap while trying to start. You may try to free some memory by closing other applications on your computer, check that your system meets the minimum requirements, and try again. If the problem persists, please visit: "
               + CommonLinks.GENERAL_HELP,
            "ok",
            "error",
            true
         );
         throw new SilentInitException("Unable to allocate render buffers", local8_24_m435b546e7d38d8df);
      }

      this.playerSocialManager = new PlayerSocialManager(this, this.userApiService);
      this.blockRenderer = new BlockRenderDispatcher(this.modelManager.getBlockModelShaper(), this.modelManager.specialBlockModelRenderer(), this.blockColors);
      this.resourceManager.registerReloadListener(this.blockRenderer);
      this.entityRenderDispatcher = new EntityRenderDispatcher(
         this,
         this.textureManager,
         this.itemModelResolver,
         this.itemRenderer,
         this.mapRenderer,
         this.blockRenderer,
         this.font,
         this.options,
         this.modelManager.entityModels(),
         local7_19_m435b546e7d38d8df
      );
      this.resourceManager.registerReloadListener(this.entityRenderDispatcher);
      this.blockEntityRenderDispatcher = new BlockEntityRenderDispatcher(
         this.font, this.modelManager.entityModels(), this.blockRenderer, this.itemModelResolver, this.itemRenderer, this.entityRenderDispatcher
      );
      this.resourceManager.registerReloadListener(this.blockEntityRenderDispatcher);
      this.particleEngine = new ParticleEngine(this.level, this.textureManager);
      this.resourceManager.registerReloadListener(this.particleEngine);
      this.paintingTextures = new PaintingTextureManager(this.textureManager);
      this.resourceManager.registerReloadListener(this.paintingTextures);
      this.mobEffectTextures = new MobEffectTextureManager(this.textureManager);
      this.resourceManager.registerReloadListener(this.mobEffectTextures);
      this.guiSprites = new GuiSpriteManager(this.textureManager);
      this.resourceManager.registerReloadListener(this.guiSprites);
      this.gameRenderer = new GameRenderer(this, this.entityRenderDispatcher.getItemInHandRenderer(), this.resourceManager, this.renderBuffers);
      this.levelRenderer = new LevelRenderer(this, this.entityRenderDispatcher, this.blockEntityRenderDispatcher, this.renderBuffers);
      this.resourceManager.registerReloadListener(this.levelRenderer);
      this.resourceManager.registerReloadListener(this.levelRenderer.getCloudRenderer());
      this.gpuWarnlistManager = new GpuWarnlistManager();
      this.resourceManager.registerReloadListener(this.gpuWarnlistManager);
      this.resourceManager.registerReloadListener(this.regionalCompliancies);
      this.gui = new Gui(this);
      this.debugRenderer = new DebugRenderer(this);
      RealmsClient local8_26_m435b546e7d38d8df = RealmsClient.create(this);
      this.realmsDataFetcher = new RealmsDataFetcher(local8_26_m435b546e7d38d8df);
      RenderSystem.setErrorCallback(this::onFullscreenError);
      if (this.mainRenderTarget.width != this.window.getWidth() || this.mainRenderTarget.height != this.window.getHeight()) {
         StringBuilder local9_28_m435b546e7d38d8df = new StringBuilder(
            "Recovering from unsupported resolution ("
               + this.window.getWidth()
               + "x"
               + this.window.getHeight()
               + ").\nPlease make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions)."
         );
         if (GlDebug.isDebugEnabled()) {
            local9_28_m435b546e7d38d8df.append("\n\nReported GL debug messages:\n").append(String.join("\n", GlDebug.getLastOpenGlDebugMessages()));
         }

         this.window.setWindowed(this.mainRenderTarget.width, this.mainRenderTarget.height);
         TinyFileDialogs.tinyfd_messageBox("Minecraft", local9_28_m435b546e7d38d8df.toString(), "ok", "error", false);
      } else if (this.options.fullscreen().get() && !this.window.isFullscreen()) {
         this.window.toggleFullScreen();
         this.options.fullscreen().set(this.window.isFullscreen());
      }

      this.window.updateVsync(this.options.enableVsync().get());
      this.window.updateRawMouseInput(this.options.rawMouseInput().get());
      this.window.setDefaultErrorCallback();
      this.resizeDisplay();
      this.gameRenderer.preloadUiShader(this.vanillaPackResources.asProvider());
      this.telemetryManager = new ClientTelemetryManager(this, this.userApiService, this.user);
      this.profileKeyPairManager = ProfileKeyPairManager.create(this.userApiService, this.user, local3_2_m435b546e7d38d8df);
      this.narrator = new GameNarrator(this);
      this.narrator.checkStatus(this.options.narrator().get() != NarratorStatus.OFF);
      this.chatListener = new ChatListener(this);
      this.chatListener.setMessageDelay(this.options.chatDelay().get());
      this.reportingContext = ReportingContext.create(ReportEnvironment.local(), this.userApiService);
      LoadingOverlay.registerTextures(this.textureManager);
      this.setScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("gui.loadingMinecraft")));
      List<PackResources> local9_35_m435b546e7d38d8df = this.resourcePackRepository.openAllSelected();
      this.reloadStateTracker.startReload(ResourceLoadStateTracker.ReloadReason.INITIAL, local9_35_m435b546e7d38d8df);
      ReloadInstance local10_36_m435b546e7d38d8df = this.resourceManager
         .createReload(Util.backgroundExecutor().forName("resourceLoad"), this, RESOURCE_RELOAD_INITIAL_TASK, local9_35_m435b546e7d38d8df);
      GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
      Minecraft.GameLoadCookie local11_37_m435b546e7d38d8df = new Minecraft.GameLoadCookie(local8_26_m435b546e7d38d8df, arg0_m435b546e7d38d8df.quickPlay);
      this.setOverlay(
         new LoadingOverlay(
            this,
            local10_36_m435b546e7d38d8df,
            arg1_me046567ce44f7939 -> Util.ifElse(
               arg1_me046567ce44f7939, arg1_mff92ddbf623dc5a0 -> this.rollbackResourcePacks(arg1_mff92ddbf623dc5a0, local11_37_m435b546e7d38d8df), () -> {
                  if (SharedConstants.IS_RUNNING_IN_IDE) {
                     this.selfTest();
                  }

                  this.reloadStateTracker.finishReload();
                  this.onResourceLoadFinished(local11_37_m435b546e7d38d8df);
               }
            ),
            false
         )
      );
      this.quickPlayLog = QuickPlayLog.of(arg0_m435b546e7d38d8df.quickPlay.path());
      this.framerateLimitTracker = new FramerateLimitTracker(this.options, this);
      if (TracyClient.isAvailable() && arg0_m435b546e7d38d8df.game.captureTracyImages) {
         this.tracyFrameCapture = new com.mojang.blaze3d.TracyFrameCapture();
      } else {
         this.tracyFrameCapture = null;
      }

      BritvaClient.getInstance();
      BaritoneAPI.getProvider().getPrimaryBaritone();
   }

   public boolean debugClientMetricsStart(Consumer<Component> arg0_m4ab16f535fdf7580) {
      if (this.metricsRecorder.isRecording()) {
         this.debugClientMetricsStop();
         return false;
      }

      Consumer<ProfileResults> local2_2_m4ab16f535fdf7580 = arg1_m0e6a6345976a7322 -> {
         if (arg1_m0e6a6345976a7322 != EmptyProfileResults.EMPTY) {
            int local3_1_m0e6a6345976a7322 = arg1_m0e6a6345976a7322.getTickDuration();
            double local4_2_m0e6a6345976a7322 = (double)arg1_m0e6a6345976a7322.getNanoDuration() / TimeUtil.NANOSECONDS_PER_SECOND;
            this.execute(
               () -> arg0_m4ab16f535fdf7580.accept(
                  Component.translatable(
                     "commands.debug.stopped",
                     String.format(Locale.ROOT, "%.2f", local4_2_m0e6a6345976a7322),
                     local3_1_m0e6a6345976a7322,
                     String.format(Locale.ROOT, "%.2f", local3_1_m0e6a6345976a7322 / local4_2_m0e6a6345976a7322)
                  )
               )
            );
         }
      };
      Consumer<Path> local3_3_m4ab16f535fdf7580 = arg1_mebe11c9b3eacbf0d -> {
         Component local3_1_mebe11c9b3eacbf0d = Component.literal(arg1_mebe11c9b3eacbf0d.toString())
            .withStyle(ChatFormatting.UNDERLINE)
            .withStyle(
               arg1_mbe74acce5e7a8a92 -> arg1_mbe74acce5e7a8a92.withClickEvent(
                  new ClickEvent(ClickEvent.Action.OPEN_FILE, arg1_mebe11c9b3eacbf0d.toFile().getParent())
               )
            );
         this.execute(() -> arg0_m4ab16f535fdf7580.accept(Component.translatable("debug.profiling.stop", local3_1_mebe11c9b3eacbf0d)));
      };
      SystemReport local4_4_m4ab16f535fdf7580 = fillSystemReport(new SystemReport(), this, this.languageManager, this.launchedVersion, this.options);
      Consumer<List<Path>> local5_5_m4ab16f535fdf7580 = arg2_me3bed91ddf3cfa3f -> {
         Path local4_1_me3bed91ddf3cfa3f = this.archiveProfilingReport(local4_4_m4ab16f535fdf7580, arg2_me3bed91ddf3cfa3f);
         local3_3_m4ab16f535fdf7580.accept(local4_1_me3bed91ddf3cfa3f);
      };
      Consumer<Path> local6_6_m4ab16f535fdf7580;
      if (this.singleplayerServer == null) {
         local6_6_m4ab16f535fdf7580 = arg1_ma603c3681b412bb5 -> local5_5_m4ab16f535fdf7580.accept(ImmutableList.of(arg1_ma603c3681b412bb5));
      } else {
         this.singleplayerServer.fillSystemReport(local4_4_m4ab16f535fdf7580);
         CompletableFuture<Path> local7_8_m4ab16f535fdf7580 = new CompletableFuture<>();
         CompletableFuture<Path> local8_9_m4ab16f535fdf7580 = new CompletableFuture<>();
         CompletableFuture.allOf(local7_8_m4ab16f535fdf7580, local8_9_m4ab16f535fdf7580)
            .thenRunAsync(
               () -> local5_5_m4ab16f535fdf7580.accept(ImmutableList.of(local7_8_m4ab16f535fdf7580.join(), local8_9_m4ab16f535fdf7580.join())), Util.ioPool()
            );
         this.singleplayerServer.startRecordingMetrics(arg0_m6573a9078359e2c4 -> {}, local8_9_m4ab16f535fdf7580::complete);
         local6_6_m4ab16f535fdf7580 = local7_8_m4ab16f535fdf7580::complete;
      }

      this.metricsRecorder = ActiveMetricsRecorder.createStarted(
         new ClientMetricsSamplersProvider(Util.timeSource, this.levelRenderer),
         Util.timeSource,
         Util.ioPool(),
         new MetricsPersister("client"),
         arg1_maa737afbb18e68ee -> {
            this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
            local2_2_m4ab16f535fdf7580.accept(arg1_maa737afbb18e68ee);
         },
         local6_6_m4ab16f535fdf7580
      );
      return true;
   }

   public void doWorldLoad(
      LevelStorageSource.LevelStorageAccess arg0_m7c43120b9e45f6ce,
      PackRepository arg1_m7c43120b9e45f6ce,
      WorldStem arg2_m7c43120b9e45f6ce,
      boolean arg3_m7c43120b9e45f6ce
   ) {
      this.disconnect();
      this.progressListener.set(null);
      Instant local5_1_m7c43120b9e45f6ce = Instant.now();

      try {
         arg0_m7c43120b9e45f6ce.saveDataTag(arg2_m7c43120b9e45f6ce.registries().compositeAccess(), arg2_m7c43120b9e45f6ce.worldData());
         Services local6_2_m7c43120b9e45f6ce = Services.create(this.authenticationService, this.gameDirectory);
         local6_2_m7c43120b9e45f6ce.profileCache().setExecutor(this);
         SkullBlockEntity.setup(local6_2_m7c43120b9e45f6ce, this);
         GameProfileCache.setUsesAuthentication(false);
         this.singleplayerServer = MinecraftServer.spin(
            arg4_ma6303374244b4ee6 -> new IntegratedServer(
               arg4_ma6303374244b4ee6,
               this,
               arg0_m7c43120b9e45f6ce,
               arg1_m7c43120b9e45f6ce,
               arg2_m7c43120b9e45f6ce,
               local6_2_m7c43120b9e45f6ce,
               arg0_md5fc851ea3e007b2 -> {
                  StoringChunkProgressListener local2_1_md5fc851ea3e007b2 = StoringChunkProgressListener.createFromGameruleRadius(arg0_md5fc851ea3e007b2 + 0);
                  this.progressListener.set(local2_1_md5fc851ea3e007b2);
                  return ProcessorChunkProgressListener.createStarted(local2_1_md5fc851ea3e007b2, this.progressTasks::add);
               }
            )
         );
         this.isLocalServer = true;
         this.updateReportEnvironment(ReportEnvironment.local());
         this.quickPlayLog.setWorldData(QuickPlayLog.Type.SINGLEPLAYER, arg0_m7c43120b9e45f6ce.getLevelId(), arg2_m7c43120b9e45f6ce.worldData().getLevelName());
      } catch (Throwable local6_5_m7c43120b9e45f6ce) {
         CrashReport local7_6_m7c43120b9e45f6ce = CrashReport.forThrowable(local6_5_m7c43120b9e45f6ce, "Starting integrated server");
         CrashReportCategory local8_7_m7c43120b9e45f6ce = local7_6_m7c43120b9e45f6ce.addCategory("Starting integrated server");
         local8_7_m7c43120b9e45f6ce.setDetail("Level ID", arg0_m7c43120b9e45f6ce.getLevelId());
         local8_7_m7c43120b9e45f6ce.setDetail("Level Name", () -> arg2_m7c43120b9e45f6ce.worldData().getLevelName());
         throw new ReportedException(local7_6_m7c43120b9e45f6ce);
      }

      while (this.progressListener.get() == null) {
         Thread.yield();
      }

      LevelLoadingScreen local6_10_m7c43120b9e45f6ce = new LevelLoadingScreen(this.progressListener.get());
      ProfilerFiller local7_11_m7c43120b9e45f6ce = Profiler.get();
      this.setScreen(local6_10_m7c43120b9e45f6ce);
      local7_11_m7c43120b9e45f6ce.push("waitForServer");

      for (; !this.singleplayerServer.isReady() || this.overlay != null; this.handleDelayedCrash()) {
         local6_10_m7c43120b9e45f6ce.tick();
         this.runTick(false);

         try {
            Thread.sleep(16L);
         } catch (InterruptedException var11) {
         }
      }

      local7_11_m7c43120b9e45f6ce.pop();
      Duration local8_19_m7c43120b9e45f6ce = Duration.between(local5_1_m7c43120b9e45f6ce, Instant.now());
      SocketAddress local9_20_m7c43120b9e45f6ce = this.singleplayerServer.getConnection().startMemoryChannel();
      Connection local10_21_m7c43120b9e45f6ce = Connection.connectToLocalServer(local9_20_m7c43120b9e45f6ce);
      local10_21_m7c43120b9e45f6ce.initiateServerboundPlayConnection(
         local9_20_m7c43120b9e45f6ce.toString(),
         0,
         new ClientHandshakePacketListenerImpl(
            local10_21_m7c43120b9e45f6ce, this, null, null, arg3_m7c43120b9e45f6ce, local8_19_m7c43120b9e45f6ce, arg0_mde22d1f7a77228cb -> {}, null
         )
      );
      local10_21_m7c43120b9e45f6ce.send(new ServerboundHelloPacket(this.getUser().getName(), this.getUser().getProfileId()));
      this.pendingConnection = local10_21_m7c43120b9e45f6ce;
   }

   @Override
   protected boolean shouldRun(Runnable arg0_m1f12bb547e3f36db) {
      return true;
   }

   public CompletableFuture<Void> delayTextureReload() {
      return this.<CompletableFuture<Void>>submit(() -> this.reloadResourcePacks())
         .thenCompose(arg0_m45a32c05f1a3a24e -> (CompletionStage<Void>)arg0_m45a32c05f1a3a24e);
   }

   public static boolean useShaderTransparency() {
      return !instance.gameRenderer.isPanoramicMode()
         && instance.options.graphicsMode().get().getId() >= GraphicsStatus.FABULOUS.getId()
         && !sg.ShaderPackManager.isEnabled();
   }

   @Nullable
   public IntegratedServer getSingleplayerServer() {
      return this.singleplayerServer;
   }

   private void updateLevelInEngines(@Nullable ClientLevel arg0_m14dcfa58f067f1dc) {
      this.levelRenderer.setLevel(arg0_m14dcfa58f067f1dc);
      this.particleEngine.setLevel(arg0_m14dcfa58f067f1dc);
      this.blockEntityRenderDispatcher.setLevel(arg0_m14dcfa58f067f1dc);
      this.updateTitle();
   }

   public TextureManager getTextureManager() {
      return this.textureManager;
   }

   public User getUser() {
      return this.user;
   }

   public MobEffectTextureManager getMobEffectTextures() {
      return this.mobEffectTextures;
   }

   @Override
   public void cursorEntered() {
      this.mouseHandler.cursorEntered();
   }

   public static boolean renderNames() {
      return !instance.options.hideGui;
   }

   public boolean shouldEntityAppearGlowing(Entity arg0_mfbde246da68a2db4) {
      return arg0_mfbde246da68a2db4.isCurrentlyGlowing()
         || this.player != null
            && this.player.isSpectator()
            && this.options.keySpectatorOutlines.isDown()
            && arg0_mfbde246da68a2db4.getType() == EntityType.PLAYER;
   }

   public void clearClientLevel(Screen arg0_mc7f8d37794a252a5) {
      sg.ClientTraceLog.log("clearClientLevel", "экран -> " + arg0_mc7f8d37794a252a5.getClass().getSimpleName());
      ClientPacketListener local2_1_mc7f8d37794a252a5 = this.getConnection();
      if (BotSessionManager.getInstance().isContextSwapped()) {
         if (local2_1_mc7f8d37794a252a5 != null) {
            local2_1_mc7f8d37794a252a5.clearLevel();
         }

         this.level = null;
         this.player = null;
         this.gameMode = null;
         BotSessionManager.getInstance().clearContextWorld();
      } else {
         sg.NeuroBoostCoordinator.resetRooms();
         if (local2_1_mc7f8d37794a252a5 != null) {
            local2_1_mc7f8d37794a252a5.clearLevel();
         }

         if (this.metricsRecorder.isRecording()) {
            this.debugClientMetricsCancel();
         }

         this.gameRenderer.resetData();
         this.gameMode = null;
         this.narrator.clear();
         this.clientLevelTeardownInProgress = true;

         try {
            this.updateScreenAndTick(arg0_mc7f8d37794a252a5);
            this.gui.onDisconnected();
            this.level = null;
            this.updateLevelInEngines(null);
            this.player = null;
         } finally {
            this.clientLevelTeardownInProgress = false;
         }

         SkullBlockEntity.clear();
      }
   }

   private static boolean countryEqualsISO3(Object arg0_me707c5df924658ef) {
      try {
         return Locale.getDefault().getISO3Country().equals(arg0_me707c5df924658ef);
      } catch (MissingResourceException local1_3_me707c5df924658ef) {
         return false;
      }
   }

   private String createTitle() {
      return "cracked by @paznoprads";
   }

   public SplashManager getSplashManager() {
      return this.splashManager;
   }

   public MapRenderer getMapRenderer() {
      return this.mapRenderer;
   }

   public int getFps() {
      return fps;
   }

   public RenderBuffers renderBuffers() {
      return this.renderBuffers;
   }

   public void pauseGame(boolean arg0_m99ef1b95359f81d6) {
      if (this.screen == null) {
         boolean local2_3_m99ef1b95359f81d6 = this.hasSingleplayerServer() && !this.singleplayerServer.isPublished();
         if (local2_3_m99ef1b95359f81d6) {
            this.setScreen(new PauseScreen(!arg0_m99ef1b95359f81d6));
            this.soundManager.pause();
         } else {
            this.setScreen(new PauseScreen(true));
         }
      }
   }

   private void rollbackResourcePacks(Throwable arg0_m25ee2a868a269bd9, @Nullable Minecraft.GameLoadCookie arg1_m25ee2a868a269bd9) {
      if (this.resourcePackRepository.getSelectedIds().size() > 1) {
         this.clearResourcePacksOnError(arg0_m25ee2a868a269bd9, null, arg1_m25ee2a868a269bd9);
      } else {
         Util.throwAsRuntime(arg0_m25ee2a868a269bd9);
      }
   }

   public void updateMaxMipLevel(int arg0_m6ef70d103513cdca) {
      this.modelManager.updateMaxMipLevel(arg0_m6ef70d103513cdca);
   }

   @Nullable
   public BanDetails multiplayerBan() {
      return this.userProperties().bannedScopes().get("MULTIPLAYER");
   }

   public void run() {
      this.gameThread = Thread.currentThread();
      if (Runtime.getRuntime().availableProcessors() > 4) {
         this.gameThread.setPriority(10);
      }

      DiscontinuousFrame local1_2_m9104a9233212f1a7 = TracyClient.createDiscontinuousFrame("Client Tick");

      try {
         boolean local2_3_m9104a9233212f1a7 = false;

         while (this.running) {
            this.handleDelayedCrash();

            try {
               SingleTickProfiler local3_5_m9104a9233212f1a7 = SingleTickProfiler.createTickProfiler("Renderer");
               boolean local4_6_m9104a9233212f1a7 = this.getDebugOverlay().showProfilerChart();

               try (Profiler.Scope local5_7_m9104a9233212f1a7 = Profiler.use(this.constructProfiler(local4_6_m9104a9233212f1a7, local3_5_m9104a9233212f1a7))) {
                  this.metricsRecorder.startTick();
                  local1_2_m9104a9233212f1a7.start();
                  this.runTick(!local2_3_m9104a9233212f1a7);
                  local1_2_m9104a9233212f1a7.end();
                  this.metricsRecorder.endTick();
               }

               this.finishProfilers(local4_6_m9104a9233212f1a7, local3_5_m9104a9233212f1a7);
            } catch (OutOfMemoryError local3_19_m9104a9233212f1a7) {
               if (local2_3_m9104a9233212f1a7) {
                  throw local3_19_m9104a9233212f1a7;
               }

               this.emergencySave();
               this.setScreen(new OutOfMemoryScreen());
               System.gc();
               LOGGER.error(LogUtils.FATAL_MARKER, "Out of memory", local3_19_m9104a9233212f1a7);
               local2_3_m9104a9233212f1a7 = true;
            }
         }
      } catch (ReportedException local2_24_m9104a9233212f1a7) {
         LOGGER.error(LogUtils.FATAL_MARKER, "Reported exception thrown!", local2_24_m9104a9233212f1a7);
         this.emergencySaveAndCrash(local2_24_m9104a9233212f1a7.getReport());
      } catch (Throwable local2_27_m9104a9233212f1a7) {
         LOGGER.error(LogUtils.FATAL_MARKER, "Unreported exception thrown!", local2_27_m9104a9233212f1a7);
         this.emergencySaveAndCrash(new CrashReport("Unexpected error", local2_27_m9104a9233212f1a7));
      }
   }

   private void handleKeybinds() {
      while (this.options.keyTogglePerspective.consumeClick()) {
         CameraType local1_1_mc5d6ca441695f321;
         CameraType local2_2_mc5d6ca441695f321;
         boolean var9;
         label127: {
            local1_1_mc5d6ca441695f321 = this.options.getCameraType();
            local2_2_mc5d6ca441695f321 = local1_1_mc5d6ca441695f321.cycle();
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("Камера")) {
                  var9 = true;
                  break label127;
               }
            }

            var9 = false;
         }

         boolean local3_5_mc5d6ca441695f321 = var9;
         if (local3_5_mc5d6ca441695f321 && local2_2_mc5d6ca441695f321 == CameraType.FIRST_PERSON) {
            float local4_6_mc5d6ca441695f321 = this.gameRenderer.getMainCamera().getLastTargetDist();
            this.gameRenderer.startFirstPersonEntry(local4_6_mc5d6ca441695f321);
         } else {
            this.options.setCameraType(local2_2_mc5d6ca441695f321);
            if (local1_1_mc5d6ca441695f321.isFirstPerson() != local2_2_mc5d6ca441695f321.isFirstPerson()) {
               this.gameRenderer.checkEntityPostEffect(local2_2_mc5d6ca441695f321.isFirstPerson() ? this.getCameraEntity() : null);
            }

            if (local3_5_mc5d6ca441695f321) {
               this.gameRenderer.onPerspectiveChanged(local2_2_mc5d6ca441695f321);
            }
         }

         this.levelRenderer.needsUpdate();
      }

      while (this.options.keySmoothCamera.consumeClick()) {
         this.options.smoothCamera = !this.options.smoothCamera;
      }

      for (int local1_18_mc5d6ca441695f321 = 0; local1_18_mc5d6ca441695f321 < 9; local1_18_mc5d6ca441695f321++) {
         boolean local2_19_mc5d6ca441695f321 = this.options.keySaveHotbarActivator.isDown();
         boolean local3_20_mc5d6ca441695f321 = this.options.keyLoadHotbarActivator.isDown();
         if (this.options.keyHotbarSlots[local1_18_mc5d6ca441695f321].consumeClick()) {
            if (this.player.isSpectator()) {
               this.gui.getSpectatorGui().onHotbarSelected(local1_18_mc5d6ca441695f321);
            } else if (this.player.isCreative() && this.screen == null && (local3_20_mc5d6ca441695f321 || local2_19_mc5d6ca441695f321)) {
               CreativeModeInventoryScreen.handleHotbarLoadOrSave(this, local1_18_mc5d6ca441695f321, local3_20_mc5d6ca441695f321, local2_19_mc5d6ca441695f321);
            } else {
               this.player.getInventory().selected = local1_18_mc5d6ca441695f321;
            }
         }
      }

      while (this.options.keySocialInteractions.consumeClick()) {
         if (!this.isMultiplayerServer()) {
            this.player.displayClientMessage(SOCIAL_INTERACTIONS_NOT_AVAILABLE, true);
            this.narrator.sayNow(SOCIAL_INTERACTIONS_NOT_AVAILABLE);
         } else {
            if (this.socialInteractionsToast != null) {
               this.socialInteractionsToast.hide();
               this.socialInteractionsToast = null;
            }

            this.setScreen(new SocialInteractionsScreen());
         }
      }

      while (this.options.keyInventory.consumeClick()) {
         if (!sg.NeuroBoostCoordinator.isControlledPlayer(this.player)) {
            if (this.gameMode.isServerControlledInventory()) {
               this.player.sendOpenInventory();
            } else {
               this.tutorial.onOpenInventory();
               this.setScreen(new InventoryScreen(this.player));
            }
         }
      }

      while (this.options.keyAdvancements.consumeClick()) {
         this.setScreen(new AdvancementsScreen(this.player.connection.getAdvancements()));
      }

      while (this.options.keySwapOffhand.consumeClick()) {
         if (!this.player.isSpectator() && !sg.NeuroBoostCoordinator.isControlledPlayer(this.player)) {
            this.getConnection()
               .send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
         }
      }

      while (this.options.keyDrop.consumeClick()) {
         if (!sg.NeuroBoostCoordinator.isControlledPlayer(this.player) && !this.player.isSpectator() && this.player.drop(Screen.hasControlDown())) {
            this.player.swing(InteractionHand.MAIN_HAND);
         }
      }

      while (this.options.keyChat.consumeClick()) {
         this.openChatScreen("");
      }

      if (this.screen == null && this.overlay == null && this.options.keyCommand.consumeClick()) {
         this.openChatScreen("/");
      }

      boolean local1_38_mc5d6ca441695f321 = false;
      if (this.player.isUsingItem()) {
         if (this.screen == null && !this.options.keyUse.isDown()) {
            this.gameMode.releaseUsingItem(this.player);
         }

         while (this.options.keyAttack.consumeClick()) {
         }

         while (this.options.keyUse.consumeClick()) {
         }

         while (this.options.keyPickItem.consumeClick()) {
         }
      } else {
         while (this.options.keyAttack.consumeClick()) {
            local1_38_mc5d6ca441695f321 |= this.startAttack();
         }

         while (this.options.keyUse.consumeClick()) {
            this.startUseItem();
         }

         while (this.options.keyPickItem.consumeClick()) {
            this.pickBlock();
         }
      }

      if (this.options.keyUse.isDown() && this.rightClickDelay == 0 && !this.player.isUsingItem()) {
         this.startUseItem();
      }

      this.continueAttack(this.screen == null && !local1_38_mc5d6ca441695f321 && this.options.keyAttack.isDown() && this.mouseHandler.isMouseGrabbed());
   }

   private void emergencySave() {
      MemoryReserve.release();

      try {
         if (this.isLocalServer && this.singleplayerServer != null) {
            this.singleplayerServer.halt(true);
         }

         this.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("menu.savingLevel")));
      } catch (Throwable var2) {
      }

      System.gc();
   }

   private ProfilerFiller constructProfiler(boolean arg0_m3393aebb0e35e953, @Nullable SingleTickProfiler arg1_m3393aebb0e35e953) {
      if (!arg0_m3393aebb0e35e953) {
         this.fpsPieProfiler.disable();
         if (!this.metricsRecorder.isRecording() && arg1_m3393aebb0e35e953 == null) {
            return InactiveProfiler.INSTANCE;
         }
      }

      ProfilerFiller local3_3_m3393aebb0e35e953;
      if (arg0_m3393aebb0e35e953) {
         if (!this.fpsPieProfiler.isEnabled()) {
            this.fpsPieRenderTicks = 0;
            this.fpsPieProfiler.enable();
         }

         this.fpsPieRenderTicks++;
         local3_3_m3393aebb0e35e953 = this.fpsPieProfiler.getFiller();
      } else {
         local3_3_m3393aebb0e35e953 = InactiveProfiler.INSTANCE;
      }

      if (this.metricsRecorder.isRecording()) {
         local3_3_m3393aebb0e35e953 = ProfilerFiller.combine(local3_3_m3393aebb0e35e953, this.metricsRecorder.getProfiler());
      }

      return SingleTickProfiler.decorateFiller(local3_3_m3393aebb0e35e953, arg1_m3393aebb0e35e953);
   }

   public void disconnect(Screen arg0_m628f4c457e741478) {
      this.disconnect(arg0_m628f4c457e741478, false);
   }

   private Screen passEvents(Minecraft arg0_md129ca6cc0b97760) {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing() && this.player != null ? null : arg0_md129ca6cc0b97760.screen;
   }

   public void britvaSwapLevel(ClientLevel arg0_meee9bf1f67d5c6f1) {
      this.level = arg0_meee9bf1f67d5c6f1;
      this.updateLevelInEngines(arg0_meee9bf1f67d5c6f1);
   }

   public ItemModelResolver getItemModelResolver() {
      return this.itemModelResolver;
   }

   private void debugClientMetricsStop() {
      this.metricsRecorder.end();
      if (this.singleplayerServer != null) {
         this.singleplayerServer.finishRecordingMetrics();
      }
   }

   public static int saveReport(File arg0_m0e0224f2bb7a20b2, CrashReport arg1_m0e0224f2bb7a20b2) {
      Path local2_1_m0e0224f2bb7a20b2 = arg0_m0e0224f2bb7a20b2.toPath().resolve("crash-reports");
      Path local3_2_m0e0224f2bb7a20b2 = local2_1_m0e0224f2bb7a20b2.resolve("crash-" + Util.getFilenameFormattedDateTime() + "-client.txt");
      Bootstrap.realStdoutPrintln(arg1_m0e0224f2bb7a20b2.getFriendlyReport(ReportType.CRASH));
      if (arg1_m0e0224f2bb7a20b2.getSaveFile() != null) {
         Bootstrap.realStdoutPrintln("#@!@# Game crashed! Crash report saved to: #@!@# " + arg1_m0e0224f2bb7a20b2.getSaveFile().toAbsolutePath());
         return -1;
      } else if (arg1_m0e0224f2bb7a20b2.saveToFile(local3_2_m0e0224f2bb7a20b2, ReportType.CRASH)) {
         Bootstrap.realStdoutPrintln("#@!@# Game crashed! Crash report saved to: #@!@# " + local3_2_m0e0224f2bb7a20b2.toAbsolutePath());
         return -1;
      } else {
         Bootstrap.realStdoutPrintln("#@?@# Game crashed! Crash report could not be saved. #@?@#");
         return -2;
      }
   }

   private float getTickTargetMillis(float arg0_mb7a60dabd93116c3) {
      if (this.level != null) {
         TickRateManager local2_1_mb7a60dabd93116c3 = this.level.tickRateManager();
         if (local2_1_mb7a60dabd93116c3.runsNormally()) {
            return Math.max(arg0_mb7a60dabd93116c3, local2_1_mb7a60dabd93116c3.millisecondsPerTick());
         }
      }

      return arg0_mb7a60dabd93116c3;
   }

   public boolean showOnlyReducedInfo() {
      return this.player != null && this.player.isReducedDebugInfo() || this.options.reducedDebugInfo().get();
   }

   void updateFontOptions() {
      this.fontManager.updateOptions(this.options);
   }

   public boolean allowsTelemetry() {
      return SharedConstants.IS_RUNNING_IN_IDE ? false : this.userProperties().flag(UserFlag.TELEMETRY_ENABLED);
   }

   public boolean canValidateProfileKeys() {
      return !this.authenticationService.getServicesKeySet().keys(ServicesKeyType.PROFILE_KEY).isEmpty();
   }

   public boolean allowsMultiplayer() {
      return this.allowsMultiplayer && this.userProperties().flag(UserFlag.SERVERS_ALLOWED) && this.multiplayerBan() == null && !this.isNameBanned();
   }

   public void startUseItem() {
      if (!this.gameMode.isDestroying()) {
         this.rightClickDelay = 4;
         if (!this.player.isHandsBusy()) {
            if (this.hitResult == null) {
               LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
            }

            for (InteractionHand local4_3_m4fc4264c910db367 : InteractionHand.values()) {
               ItemStack local5_4_m4fc4264c910db367 = this.player.getItemInHand(local4_3_m4fc4264c910db367);
               if (!local5_4_m4fc4264c910db367.isItemEnabled(this.level.enabledFeatures())) {
                  return;
               }

               if (this.hitResult != null && !Module.wasConsumableUsedRecently()) {
                  switch (this.hitResult.getType()) {
                     case ENTITY:
                        EntityHitResult local6_7_m4fc4264c910db367 = (EntityHitResult)this.hitResult;
                        Entity local7_8_m4fc4264c910db367 = local6_7_m4fc4264c910db367.getEntity();
                        if (!this.level.getWorldBorder().isWithinBounds(local7_8_m4fc4264c910db367.blockPosition())) {
                           return;
                        }

                        InteractionResult local8_10_m4fc4264c910db367 = this.gameMode
                           .interactAt(this.player, local7_8_m4fc4264c910db367, local6_7_m4fc4264c910db367, local4_3_m4fc4264c910db367);
                        if (!local8_10_m4fc4264c910db367.consumesAction()) {
                           local8_10_m4fc4264c910db367 = this.gameMode.interact(this.player, local7_8_m4fc4264c910db367, local4_3_m4fc4264c910db367);
                        }

                        if (local8_10_m4fc4264c910db367 instanceof InteractionResult.Success local9_12_m4fc4264c910db367) {
                           if (local9_12_m4fc4264c910db367.swingSource() == InteractionResult.SwingSource.CLIENT) {
                              this.player.swing(local4_3_m4fc4264c910db367);
                           }

                           return;
                        }
                        break;
                     case BLOCK:
                        BlockHitResult local9_16_m4fc4264c910db367 = (BlockHitResult)this.hitResult;
                        int local10_17_m4fc4264c910db367 = local5_4_m4fc4264c910db367.getCount();
                        InteractionResult local11_18_m4fc4264c910db367 = this.gameMode
                           .useItemOn(this.player, local4_3_m4fc4264c910db367, local9_16_m4fc4264c910db367);
                        if (local11_18_m4fc4264c910db367 instanceof InteractionResult.Success local12_19_m4fc4264c910db367) {
                           if (local12_19_m4fc4264c910db367.swingSource() == InteractionResult.SwingSource.CLIENT) {
                              this.player.swing(local4_3_m4fc4264c910db367);
                              if (!local5_4_m4fc4264c910db367.isEmpty()
                                 && (local5_4_m4fc4264c910db367.getCount() != local10_17_m4fc4264c910db367 || this.gameMode.hasInfiniteItems())) {
                                 this.gameRenderer.itemInHandRenderer.itemUsed(local4_3_m4fc4264c910db367);
                              }
                           }

                           return;
                        }

                        if (local11_18_m4fc4264c910db367 instanceof InteractionResult.Fail) {
                           return;
                        }
                  }
               }

               if (!local5_4_m4fc4264c910db367.isEmpty()
                  && this.gameMode.useItem(this.player, local4_3_m4fc4264c910db367) instanceof InteractionResult.Success local6_24_m4fc4264c910db367) {
                  if (local6_24_m4fc4264c910db367.swingSource() == InteractionResult.SwingSource.CLIENT) {
                     this.player.swing(local4_3_m4fc4264c910db367);
                  }

                  this.gameRenderer.itemInHandRenderer.itemUsed(local4_3_m4fc4264c910db367);
                  return;
               }
            }
         }
      }
   }

   public void setCameraEntity(Entity arg0_mdfe22fc690659530) {
      this.cameraEntity = arg0_mdfe22fc690659530;
      this.gameRenderer.checkEntityPostEffect(arg0_mdfe22fc690659530);
   }

   public String getVersionType() {
      return this.versionType;
   }

   private Runnable buildInitialScreens(@Nullable Minecraft.GameLoadCookie arg0_m23544f2328833977) {
      List<Function<Runnable, Screen>> local2_1_m23544f2328833977 = new ArrayList<>();
      this.addInitialScreens(local2_1_m23544f2328833977);
      Runnable local3_2_m23544f2328833977 = () -> {
         if (arg0_m23544f2328833977 != null && arg0_m23544f2328833977.quickPlayData().isEnabled()) {
            QuickPlay.connect(this, arg0_m23544f2328833977.quickPlayData(), arg0_m23544f2328833977.realmsClient());
         } else {
            this.setScreen(new TitleScreen());
         }
      };

      for (Function<Runnable, Screen> local5_4_m23544f2328833977 : Lists.reverse(local2_1_m23544f2328833977)) {
         Screen local6_5_m23544f2328833977 = local5_4_m23544f2328833977.apply(local3_2_m23544f2328833977);
         local3_2_m23544f2328833977 = () -> this.setScreen(local6_5_m23544f2328833977);
      }

      return local3_2_m23544f2328833977;
   }

   public void tick() {
      sg.MenuWorldManager.restoreContext();
      this.clientTickCount++;
      BotSessionManager.getInstance().tickSessionConnections();
      sg.AutoRejoinController.tick();
      AlphaNoticeScreen.showIfNeeded();
      ChangelogScreen.maybeOpenAfterQuietPeriod();
      sg.DroneCoordinator.tick();
      sg.CombatFollowRecorder.tick();
      if (this.level != null && !this.pause) {
         this.level.tickRateManager().tick();
      }

      if (this.rightClickDelay > 0) {
         this.rightClickDelay--;
      }

      ProfilerFiller local1_3_m77da98cafeeba3fa = Profiler.get();
      local1_3_m77da98cafeeba3fa.push("gui");
      this.chatListener.tick();
      this.gui.tick(this.pause);
      local1_3_m77da98cafeeba3fa.pop();
      this.gameRenderer.pick(1.0F);
      this.tutorial.onLookAt(this.level, this.hitResult);
      local1_3_m77da98cafeeba3fa.push("gameMode");
      if (!this.pause && this.level != null) {
         this.gameMode.tick();
      }

      local1_3_m77da98cafeeba3fa.popPush("textures");
      if (this.isLevelRunningNormally()) {
         this.textureManager.tick();
      }

      if (this.screen != null || this.player == null) {
         if (this.screen instanceof InBedChatScreen local2_7_m77da98cafeeba3fa && !this.player.isSleeping()) {
            local2_7_m77da98cafeeba3fa.onPlayerWokeUp();
         }
      } else if (this.player.isDeadOrDying() && !(this.screen instanceof DeathScreen)) {
         this.setScreen(null);
      } else if (this.player.isSleeping() && this.level != null) {
         this.setScreen(new InBedChatScreen());
      }

      if (this.screen != null) {
         this.missTime = 10000;
      }

      this.baritonePreTick();
      if (this.screen != null) {
         try {
            this.screen.tick();
         } catch (Throwable local2_16_m77da98cafeeba3fa) {
            CrashReport local3_17_m77da98cafeeba3fa = CrashReport.forThrowable(local2_16_m77da98cafeeba3fa, "Ticking screen");
            this.screen.fillCrashDetails(local3_17_m77da98cafeeba3fa);
            throw new ReportedException(local3_17_m77da98cafeeba3fa);
         }
      }

      if (!this.getDebugOverlay().showDebugScreen()) {
         this.gui.clearCache();
      }

      if (this.overlay == null && this.passEvents(this) == null) {
         local1_3_m77da98cafeeba3fa.popPush("Keybindings");
         this.handleKeybinds();
         if (this.missTime > 0) {
            this.missTime--;
         }
      }

      if (this.level != null) {
         local1_3_m77da98cafeeba3fa.popPush("gameRenderer");
         if (!this.pause) {
            this.gameRenderer.tick();
         }

         local1_3_m77da98cafeeba3fa.popPush("levelRenderer");
         if (!this.pause) {
            this.levelRenderer.tick();
         }

         local1_3_m77da98cafeeba3fa.popPush("level");
         if (!this.pause) {
            this.level.tickEntities();
            sg.NeuroBoostCoordinator.tickRooms();
            BotSessionManager.getInstance().tickSessionWorlds();
            BotSessionManager.getInstance().tickReconnects();
            this.baritonePlayerUpdatePost();
         }
      } else if (this.gameRenderer.currentPostEffect() != null) {
         this.gameRenderer.clearPostEffect();
      }

      if (!this.pause) {
         this.musicManager.tick();
      }

      this.soundManager.tick(this.pause);
      if (this.level != null) {
         if (!this.pause) {
            if (!this.options.joinedFirstServer && this.isMultiplayerServer()) {
               Component local2_26_m77da98cafeeba3fa = Component.translatable("tutorial.socialInteractions.title");
               Component local3_27_m77da98cafeeba3fa = Component.translatable("tutorial.socialInteractions.description", Tutorial.key("socialInteractions"));
               this.socialInteractionsToast = new TutorialToast(
                  this.font, TutorialToast.Icons.SOCIAL_INTERACTIONS, local2_26_m77da98cafeeba3fa, local3_27_m77da98cafeeba3fa, true, 8000
               );
               this.toastManager.addToast(this.socialInteractionsToast);
               this.options.joinedFirstServer = true;
               this.options.save();
            }

            this.tutorial.tick();

            try {
               this.level.tick(() -> true);
            } catch (Throwable local2_32_m77da98cafeeba3fa) {
               CrashReport local3_33_m77da98cafeeba3fa = CrashReport.forThrowable(local2_32_m77da98cafeeba3fa, "Exception in world tick");
               if (this.level == null) {
                  CrashReportCategory local4_34_m77da98cafeeba3fa = local3_33_m77da98cafeeba3fa.addCategory("Affected level");
                  local4_34_m77da98cafeeba3fa.setDetail("Problem", "Level is null!");
               } else {
                  this.level.fillReportDetails(local3_33_m77da98cafeeba3fa);
               }

               throw new ReportedException(local3_33_m77da98cafeeba3fa);
            }
         }

         local1_3_m77da98cafeeba3fa.popPush("animateTick");
         if (!this.pause && this.isLevelRunningNormally()) {
            this.level.animateTick(this.player.getBlockX(), this.player.getBlockY(), this.player.getBlockZ());
         }

         local1_3_m77da98cafeeba3fa.popPush("particles");
         if (!this.pause && this.isLevelRunningNormally()) {
            this.particleEngine.tick();
         }

         ClientPacketListener local2_41_m77da98cafeeba3fa = this.getConnection();
         if (local2_41_m77da98cafeeba3fa != null && !this.pause) {
            local2_41_m77da98cafeeba3fa.send(ServerboundClientTickEndPacket.INSTANCE);
         }
      } else if (this.pendingConnection != null) {
         local1_3_m77da98cafeeba3fa.popPush("pendingConnection");
         this.pendingConnection.tick();
      }

      local1_3_m77da98cafeeba3fa.popPush("keyboard");
      this.keyboardHandler.tick();
      local1_3_m77da98cafeeba3fa.pop();
      sg.MenuWorldManager.tick();
      this.baritonePostTick();
   }

   public double getGpuUtilization() {
      return this.gpuUtilization;
   }

   @Nullable
   public Overlay getOverlay() {
      return this.overlay;
   }

   public PlayerSocialManager getPlayerSocialManager() {
      return this.playerSocialManager;
   }

   @Nullable
   public StoringChunkProgressListener getProgressListener() {
      return this.progressListener.get();
   }

   public PackRepository getResourcePackRepository() {
      return this.resourcePackRepository;
   }

   private void addInitialScreens(List<Function<Runnable, Screen>> arg0_ma0858403595b125f) {
      if (this.options.onboardAccessibility) {
         arg0_ma0858403595b125f.add(arg0_mff08859655ba944e -> new AccessibilityOnboardingScreen(this.options, arg0_mff08859655ba944e));
      }

      BanDetails local2_2_ma0858403595b125f = this.multiplayerBan();
      if (local2_2_ma0858403595b125f != null) {
         arg0_ma0858403595b125f.add(arg1_mddb7d10be1a60557 -> BanNoticeScreens.create(arg1_mdbbeb1f05f903ea5 -> {
            if (arg1_mdbbeb1f05f903ea5) {
               Util.getPlatform().openUri(CommonLinks.SUSPENSION_HELP);
            }

            arg1_mddb7d10be1a60557.run();
         }, local2_2_ma0858403595b125f));
      }

      ProfileResult local3_4_ma0858403595b125f = this.profileFuture.join();
      if (local3_4_ma0858403595b125f != null) {
         GameProfile local4_5_ma0858403595b125f = local3_4_ma0858403595b125f.profile();
         Set<ProfileActionType> local5_6_ma0858403595b125f = local3_4_ma0858403595b125f.actions();
         if (local5_6_ma0858403595b125f.contains(ProfileActionType.FORCED_NAME_CHANGE)) {
            arg0_ma0858403595b125f.add(arg1_m48778c5a6c141822 -> BanNoticeScreens.createNameBan(local4_5_ma0858403595b125f.getName(), arg1_m48778c5a6c141822));
         }

         if (local5_6_ma0858403595b125f.contains(ProfileActionType.USING_BANNED_SKIN)) {
            arg0_ma0858403595b125f.add(BanNoticeScreens::createSkinBan);
         }
      }
   }

   public boolean isSingleplayer() {
      IntegratedServer local1_1_m2dcefca9c98d3190 = this.getSingleplayerServer();
      return local1_1_m2dcefca9c98d3190 != null && !local1_1_m2dcefca9c98d3190.isPublished();
   }

   private void runTick(boolean arg0_m08d00f23dc48faf6) {
      sg.MainThreadWatchdog.heartbeat();
      sg.FontPrewarmCoordinator.tick();
      long local2_1_m08d00f23dc48faf6 = Util.getNanos();
      long local4_2_m08d00f23dc48faf6 = local2_1_m08d00f23dc48faf6 - this.lastHookTime;
      this.accumulatedCalls += (int)(local4_2_m08d00f23dc48faf6 / 50000000L);
      this.lastHookTime = this.lastHookTime + this.accumulatedCalls * 50000000L;

      for (this.accumulatedCalls = Math.min(this.accumulatedCalls, 60); this.accumulatedCalls > 0; this.accumulatedCalls--) {
         BritvaClient.getInstance().getEventBus().post(ClientTickEvent.getInstance());
      }

      this.window.setErrorSection("Pre render");
      if (this.window.shouldClose()) {
         this.stop();
      }

      if (this.pendingReload != null && !(this.overlay instanceof LoadingOverlay)) {
         CompletableFuture<Void> local4_6_m08d00f23dc48faf6 = this.pendingReload;
         this.pendingReload = null;
         this.reloadResourcePacks().thenRun(() -> local4_6_m08d00f23dc48faf6.complete(null));
      }

      Runnable local4_8_m08d00f23dc48faf6;
      while ((local4_8_m08d00f23dc48faf6 = this.progressTasks.poll()) != null) {
         local4_8_m08d00f23dc48faf6.run();
      }

      int local5_10_m08d00f23dc48faf6 = this.deltaTracker.advanceTime(Util.getMillis(), arg0_m08d00f23dc48faf6);
      ProfilerFiller local6_11_m08d00f23dc48faf6 = Profiler.get();
      if (arg0_m08d00f23dc48faf6) {
         local6_11_m08d00f23dc48faf6.push("scheduledExecutables");
         this.runAllTasks();
         local6_11_m08d00f23dc48faf6.pop();
         local6_11_m08d00f23dc48faf6.push("tick");

         for (int local7_12_m08d00f23dc48faf6 = 0; local7_12_m08d00f23dc48faf6 < Math.min(10, local5_10_m08d00f23dc48faf6); local7_12_m08d00f23dc48faf6++) {
            local6_11_m08d00f23dc48faf6.incrementCounter("clientTick");
            this.tick();
         }

         local6_11_m08d00f23dc48faf6.pop();
      }

      this.window.setErrorSection("Render");
      local6_11_m08d00f23dc48faf6.push("sound");
      this.soundManager.updateSource(this.gameRenderer.getMainCamera());
      local6_11_m08d00f23dc48faf6.popPush("toasts");
      this.toastManager.update();
      local6_11_m08d00f23dc48faf6.popPush("render");
      long local7_15_m08d00f23dc48faf6 = Util.getNanos();
      boolean local9_16_m08d00f23dc48faf6;
      if (!this.getDebugOverlay().showDebugScreen() && !this.metricsRecorder.isRecording()) {
         local9_16_m08d00f23dc48faf6 = false;
         this.gpuUtilization = 0.0;
      } else {
         local9_16_m08d00f23dc48faf6 = this.currentFrameProfile == null || this.currentFrameProfile.isDone();
         if (local9_16_m08d00f23dc48faf6) {
            TimerQuery.getInstance().ifPresent(TimerQuery::beginProfile);
         }
      }

      RenderSystem.clear(16640);
      this.mainRenderTarget.bindWrite(true);
      RenderSystem.setShaderFog(FogParameters.NO_FOG);
      local6_11_m08d00f23dc48faf6.push("display");
      RenderSystem.enableCull();
      local6_11_m08d00f23dc48faf6.popPush("mouse");
      this.mouseHandler.handleAccumulatedMovement();
      PlayerRotationInterpolator.update();
      local6_11_m08d00f23dc48faf6.pop();
      if (!this.noRender) {
         local6_11_m08d00f23dc48faf6.popPush("gameRenderer");
         this.gameRenderer.render(this.deltaTracker, arg0_m08d00f23dc48faf6);
         local6_11_m08d00f23dc48faf6.pop();
      }

      local6_11_m08d00f23dc48faf6.push("blit");
      this.mainRenderTarget.unbindWrite();
      if (!this.window.isMinimized()) {
         this.mainRenderTarget.blitToScreen(this.window.getWidth(), this.window.getHeight());
      }

      this.frameTimeNs = Util.getNanos() - local7_15_m08d00f23dc48faf6;
      if (local9_16_m08d00f23dc48faf6) {
         TimerQuery.getInstance().ifPresent(arg0_m418d73050fd235f8 -> this.currentFrameProfile = arg0_m418d73050fd235f8.endProfile());
      }

      local6_11_m08d00f23dc48faf6.popPush("updateDisplay");
      if (this.tracyFrameCapture != null) {
         this.tracyFrameCapture.upload();
         this.tracyFrameCapture.capture(this.mainRenderTarget);
      }

      this.window.updateDisplay(this.tracyFrameCapture);
      int local10_27_m08d00f23dc48faf6 = this.framerateLimitTracker.getFramerateLimit();
      if (local10_27_m08d00f23dc48faf6 < 260) {
         RenderSystem.limitDisplayFPS(local10_27_m08d00f23dc48faf6);
      }

      local6_11_m08d00f23dc48faf6.popPush("yield");
      Thread.yield();
      local6_11_m08d00f23dc48faf6.pop();
      this.window.setErrorSection("Post render");
      this.frames++;
      this.pause = this.hasSingleplayerServer()
         && (this.screen != null && this.screen.isPauseScreen() || this.overlay != null && this.overlay.isPauseScreen())
         && !this.singleplayerServer.isPublished();
      this.deltaTracker.updatePauseState(this.pause);
      this.deltaTracker.updateFrozenState(!this.isLevelRunningNormally());
      long local11_35_m08d00f23dc48faf6 = Util.getNanos();
      long local13_36_m08d00f23dc48faf6 = local11_35_m08d00f23dc48faf6 - this.lastNanoTime;
      if (local9_16_m08d00f23dc48faf6) {
         this.savedCpuDuration = local13_36_m08d00f23dc48faf6;
      }

      this.getDebugOverlay().logFrameDuration(local13_36_m08d00f23dc48faf6);
      this.lastNanoTime = local11_35_m08d00f23dc48faf6;
      local6_11_m08d00f23dc48faf6.push("fpsUpdate");
      if (this.currentFrameProfile != null && this.currentFrameProfile.isDone()) {
         this.gpuUtilization = this.currentFrameProfile.get() * 100.0 / this.savedCpuDuration;
      }

      while (Util.getMillis() >= this.lastTime + 1000L) {
         String local15_41_m08d00f23dc48faf6;
         if (this.gpuUtilization > 0.0) {
            local15_41_m08d00f23dc48faf6 = " GPU: " + (this.gpuUtilization > 100.0 ? ChatFormatting.RED + "100%" : Math.round(this.gpuUtilization) + "%");
         } else {
            local15_41_m08d00f23dc48faf6 = "";
         }

         fps = this.frames;
         this.fpsString = String.format(
            Locale.ROOT,
            "%d fps T: %s%s%s%s B: %d%s",
            fps,
            local10_27_m08d00f23dc48faf6 == 260 ? "inf" : local10_27_m08d00f23dc48faf6,
            this.options.enableVsync().get() ? " vsync " : " ",
            this.options.graphicsMode().get(),
            this.options.cloudStatus().get() == CloudStatus.OFF
               ? ""
               : (this.options.cloudStatus().get() == CloudStatus.FAST ? " fast-clouds" : " fancy-clouds"),
            this.options.biomeBlendRadius().get(),
            local15_41_m08d00f23dc48faf6
         );
         this.lastTime += 1000L;
         this.frames = 0;
      }

      local6_11_m08d00f23dc48faf6.pop();
   }

   public LevelStorageSource getLevelSource() {
      return this.levelSource;
   }

   public boolean isWindowActive() {
      return this.windowActive;
   }

   private void baritonePostTick() {
      if (this.tickProvider != null) {
         long local1_2_mf305260adfcd93a0 = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.BARITONE);

         for (IBaritone local4_4_mf305260adfcd93a0 : BaritoneAPI.getProvider().getAllBaritones()) {
            BotSessionManager.getInstance()
               .runInBaritoneSessionContext(
                  local4_4_mf305260adfcd93a0,
                  () -> {
                     TickEvent.Type local2_3_m4fec7b99b8d65cbb = local4_4_mf305260adfcd93a0.getPlayerContext().player() != null
                           && local4_4_mf305260adfcd93a0.getPlayerContext().world() != null
                        ? TickEvent.Type.IN
                        : TickEvent.Type.OUT;
                     local4_4_mf305260adfcd93a0.getGameEventHandler().onPostTick(this.tickProvider.apply(EventState.POST, local2_3_m4fec7b99b8d65cbb));
                  }
               );
         }

         this.tickProvider = null;
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.BARITONE, local1_2_mf305260adfcd93a0);
      }
   }

   public ToastManager getToastManager() {
      return this.toastManager;
   }

   private void onResourceLoadFinished(@Nullable Minecraft.GameLoadCookie arg0_mf669685e7a62cb3b) {
      if (!this.gameLoadFinished) {
         this.gameLoadFinished = true;
         this.onGameLoadFinished(arg0_mf669685e7a62cb3b);
      }
   }

   public Path getResourcePackDirectory() {
      return this.resourcePackDirectory;
   }

   public EntityModelSet getEntityModels() {
      return this.modelManager.entityModels().get();
   }

   public InputType getLastInputType() {
      return this.lastInputType;
   }

   @Override
   protected Thread getRunningThread() {
      return this.gameThread;
   }

   public MinecraftSessionService getMinecraftSessionService() {
      return this.minecraftSessionService;
   }

   public static Minecraft getInstance() {
      return instance;
   }

   public void prepareForMultiplayer() {
      this.playerSocialManager.startOnlineMode();
      this.getProfileKeyPairManager().prepareKeyPair();
   }

   private Component grabHugeScreenshot(
      File arg0_m17538ba9e387a1bd, int arg1_m17538ba9e387a1bd, int arg2_m17538ba9e387a1bd, int arg3_m17538ba9e387a1bd, int arg4_m17538ba9e387a1bd
   ) {
      try {
         ByteBuffer local6_1_m17538ba9e387a1bd = com.mojang.blaze3d.platform.GlUtil.allocateMemory(arg1_m17538ba9e387a1bd * arg2_m17538ba9e387a1bd * 3);
         Screenshot local7_2_m17538ba9e387a1bd = new Screenshot(arg0_m17538ba9e387a1bd, arg3_m17538ba9e387a1bd, arg4_m17538ba9e387a1bd, arg2_m17538ba9e387a1bd);
         float local8_3_m17538ba9e387a1bd = (float)arg3_m17538ba9e387a1bd / arg1_m17538ba9e387a1bd;
         float local9_4_m17538ba9e387a1bd = (float)arg4_m17538ba9e387a1bd / arg2_m17538ba9e387a1bd;
         float local10_7_m17538ba9e387a1bd = local8_3_m17538ba9e387a1bd > local9_4_m17538ba9e387a1bd ? local8_3_m17538ba9e387a1bd : local9_4_m17538ba9e387a1bd;

         for (int local11_8_m17538ba9e387a1bd = (arg4_m17538ba9e387a1bd - 1) / arg2_m17538ba9e387a1bd * arg2_m17538ba9e387a1bd;
            local11_8_m17538ba9e387a1bd >= 0;
            local11_8_m17538ba9e387a1bd -= arg2_m17538ba9e387a1bd
         ) {
            for (int local12_9_m17538ba9e387a1bd = 0;
               local12_9_m17538ba9e387a1bd < arg3_m17538ba9e387a1bd;
               local12_9_m17538ba9e387a1bd += arg1_m17538ba9e387a1bd
            ) {
               RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
               float local13_10_m17538ba9e387a1bd = (arg3_m17538ba9e387a1bd - arg1_m17538ba9e387a1bd) / 2.0F * 2.0F - local12_9_m17538ba9e387a1bd * 2;
               float local14_11_m17538ba9e387a1bd = (arg4_m17538ba9e387a1bd - arg2_m17538ba9e387a1bd) / 2.0F * 2.0F - local11_8_m17538ba9e387a1bd * 2;
               local13_10_m17538ba9e387a1bd /= arg1_m17538ba9e387a1bd;
               local14_11_m17538ba9e387a1bd /= arg2_m17538ba9e387a1bd;
               this.gameRenderer.renderZoomed(local10_7_m17538ba9e387a1bd, local13_10_m17538ba9e387a1bd, local14_11_m17538ba9e387a1bd);
               local6_1_m17538ba9e387a1bd.clear();
               RenderSystem.pixelStore(3333, 1);
               RenderSystem.pixelStore(3317, 1);
               RenderSystem.readPixels(0, 0, arg1_m17538ba9e387a1bd, arg2_m17538ba9e387a1bd, 32992, 5121, local6_1_m17538ba9e387a1bd);
               local7_2_m17538ba9e387a1bd.addRegion(
                  local6_1_m17538ba9e387a1bd, local12_9_m17538ba9e387a1bd, local11_8_m17538ba9e387a1bd, arg1_m17538ba9e387a1bd, arg2_m17538ba9e387a1bd
               );
            }

            local7_2_m17538ba9e387a1bd.saveRow();
         }

         File local11_15_m17538ba9e387a1bd = local7_2_m17538ba9e387a1bd.close();
         com.mojang.blaze3d.platform.GlUtil.freeMemory(local6_1_m17538ba9e387a1bd);
         Component local12_16_m17538ba9e387a1bd = Component.literal(local11_15_m17538ba9e387a1bd.getName())
            .withStyle(ChatFormatting.UNDERLINE)
            .withStyle(
               arg1_m0f7d02556df4367c -> arg1_m0f7d02556df4367c.withClickEvent(
                  new ClickEvent(ClickEvent.Action.OPEN_FILE, local11_15_m17538ba9e387a1bd.getAbsolutePath())
               )
            );
         return Component.translatable("screenshot.success", local12_16_m17538ba9e387a1bd);
      } catch (Exception local6_19_m17538ba9e387a1bd) {
         LOGGER.warn("Couldn't save screenshot", local6_19_m17538ba9e387a1bd);
         return Component.translatable("screenshot.failure", local6_19_m17538ba9e387a1bd.getMessage());
      }
   }

   private static SystemReport fillSystemReport(
      SystemReport arg0_m9bed0b46137dd80e,
      @Nullable Minecraft arg1_m9bed0b46137dd80e,
      @Nullable LanguageManager arg2_m9bed0b46137dd80e,
      String arg3_m9bed0b46137dd80e,
      @Nullable Options arg4_m9bed0b46137dd80e
   ) {
      arg0_m9bed0b46137dd80e.setDetail("Launched Version", () -> arg3_m9bed0b46137dd80e);
      String local5_1_m9bed0b46137dd80e = getLauncherBrand();
      if (local5_1_m9bed0b46137dd80e != null) {
         arg0_m9bed0b46137dd80e.setDetail("Launcher name", local5_1_m9bed0b46137dd80e);
      }

      arg0_m9bed0b46137dd80e.setDetail("Backend library", RenderSystem::getBackendDescription);
      arg0_m9bed0b46137dd80e.setDetail("Backend API", RenderSystem::getApiDescription);
      arg0_m9bed0b46137dd80e.setDetail(
         "Window size",
         () -> arg1_m9bed0b46137dd80e != null
            ? arg1_m9bed0b46137dd80e.window.getWidth() + "x" + arg1_m9bed0b46137dd80e.window.getHeight()
            : "<not initialized>"
      );
      arg0_m9bed0b46137dd80e.setDetail("GFLW Platform", Window::getPlatform);
      arg0_m9bed0b46137dd80e.setDetail("GL Caps", RenderSystem::getCapsString);
      arg0_m9bed0b46137dd80e.setDetail(
         "GL debug messages", () -> GlDebug.isDebugEnabled() ? String.join("\n", GlDebug.getLastOpenGlDebugMessages()) : "<disabled>"
      );
      arg0_m9bed0b46137dd80e.setDetail("Is Modded", () -> checkModStatus().fullDescription());
      arg0_m9bed0b46137dd80e.setDetail("Universe", () -> arg1_m9bed0b46137dd80e != null ? Long.toHexString(arg1_m9bed0b46137dd80e.canary) : "404");
      arg0_m9bed0b46137dd80e.setDetail("Type", "Client (map_client.txt)");
      if (arg4_m9bed0b46137dd80e != null) {
         if (arg1_m9bed0b46137dd80e != null) {
            String local6_3_m9bed0b46137dd80e = arg1_m9bed0b46137dd80e.getGpuWarnlistManager().getAllWarnings();
            if (local6_3_m9bed0b46137dd80e != null) {
               arg0_m9bed0b46137dd80e.setDetail("GPU Warnings", local6_3_m9bed0b46137dd80e);
            }
         }

         arg0_m9bed0b46137dd80e.setDetail("Graphics mode", arg4_m9bed0b46137dd80e.graphicsMode().get().toString());
         arg0_m9bed0b46137dd80e.setDetail(
            "Render Distance", arg4_m9bed0b46137dd80e.getEffectiveRenderDistance() + "/" + arg4_m9bed0b46137dd80e.renderDistance().get() + " chunks"
         );
      }

      if (arg1_m9bed0b46137dd80e != null) {
         arg0_m9bed0b46137dd80e.setDetail(
            "Resource Packs", () -> PackRepository.displayPackList(arg1_m9bed0b46137dd80e.getResourcePackRepository().getSelectedPacks())
         );
      }

      if (arg2_m9bed0b46137dd80e != null) {
         arg0_m9bed0b46137dd80e.setDetail("Current Language", () -> arg2_m9bed0b46137dd80e.getSelected());
      }

      arg0_m9bed0b46137dd80e.setDetail("Locale", String.valueOf(Locale.getDefault()));
      arg0_m9bed0b46137dd80e.setDetail("System encoding", () -> System.getProperty("sun.jnu.encoding", "<not set>"));
      arg0_m9bed0b46137dd80e.setDetail("File encoding", () -> System.getProperty("file.encoding", "<not set>"));
      arg0_m9bed0b46137dd80e.setDetail("CPU", com.mojang.blaze3d.platform.GlUtil::getCpuInfo);
      return arg0_m9bed0b46137dd80e;
   }

   public boolean startAttack() {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this.player)) {
         if (this.missTime <= 0 && !this.player.isHandsBusy()) {
            sg.NeuroBoostCoordinator.onAttack();
            if (this.hitResult != null && this.hitResult.getType() == HitResult.Type.MISS && this.gameMode.hasMissTime()) {
               this.missTime = 10;
            }

            this.player.swing(InteractionHand.MAIN_HAND);
            return false;
         } else {
            return false;
         }
      } else {
         if (this.missTime > 0) {
            return false;
         }

         if (this.hitResult == null) {
            LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
            if (this.gameMode.hasMissTime()) {
               this.missTime = 10;
            }

            return false;
         } else {
            if (this.player.isHandsBusy()) {
               return false;
            }

            ItemStack local1_9_m40c8cd4bcabb4838 = this.player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!local1_9_m40c8cd4bcabb4838.isItemEnabled(this.level.enabledFeatures())) {
               return false;
            }

            boolean local2_11_m40c8cd4bcabb4838 = false;
            switch (this.hitResult.getType()) {
               case ENTITY:
                  KillAura.notifyManualAttack(((EntityHitResult)this.hitResult).getEntity());
                  this.gameMode.attack(this.player, ((EntityHitResult)this.hitResult).getEntity());
                  break;
               case BLOCK:
                  BlockHitResult local3_14_m40c8cd4bcabb4838 = (BlockHitResult)this.hitResult;
                  BlockPos local4_15_m40c8cd4bcabb4838 = local3_14_m40c8cd4bcabb4838.getBlockPos();
                  if (!this.level.getBlockState(local4_15_m40c8cd4bcabb4838).isAir()) {
                     this.gameMode.startDestroyBlock(local4_15_m40c8cd4bcabb4838, local3_14_m40c8cd4bcabb4838.getDirection());
                     if (this.level.getBlockState(local4_15_m40c8cd4bcabb4838).isAir()) {
                        local2_11_m40c8cd4bcabb4838 = true;
                     }
                     break;
                  }
               case MISS:
                  if (this.gameMode.hasMissTime()) {
                     this.missTime = 10;
                  }

                  this.player.resetAttackStrengthTicker();
            }

            this.player.swing(InteractionHand.MAIN_HAND);
            return local2_11_m40c8cd4bcabb4838;
         }
      }
   }

   public void stop() {
      this.running = false;
   }

   private void baritonePreTick() {
      long local1_1_m9bbec3cea0b47c12 = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.BARITONE);
      this.tickProvider = TickEvent.createNextProvider();

      for (IBaritone local4_3_m9bbec3cea0b47c12 : BaritoneAPI.getProvider().getAllBaritones()) {
         BotSessionManager.getInstance()
            .runInBaritoneSessionContext(
               local4_3_m9bbec3cea0b47c12,
               () -> {
                  TickEvent.Type local2_3_m8d4cbb35179bde58 = local4_3_m9bbec3cea0b47c12.getPlayerContext().player() != null
                        && local4_3_m9bbec3cea0b47c12.getPlayerContext().world() != null
                     ? TickEvent.Type.IN
                     : TickEvent.Type.OUT;
                  local4_3_m9bbec3cea0b47c12.getGameEventHandler().onTick(this.tickProvider.apply(EventState.PRE, local2_3_m8d4cbb35179bde58));
               }
            );
      }

      VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.BARITONE, local1_1_m9bbec3cea0b47c12);
   }

   @Nullable
   public static String getLauncherBrand() {
      return System.getProperty("minecraft.launcher.brand");
   }

   public void delayCrash(CrashReport arg0_mef77a1eb51418b2b) {
      this.delayedCrash = () -> this.fillReport(arg0_mef77a1eb51418b2b);
   }

   public void updateTitle() {
      this.window.setTitle(this.createTitle());
   }

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public ReportingContext getReportingContext() {
      return this.reportingContext;
   }

   public Minecraft.ChatStatus getChatStatus() {
      if (this.options.chatVisibility().get() == ChatVisiblity.HIDDEN) {
         return Minecraft.ChatStatus.DISABLED_BY_OPTIONS;
      } else if (!this.allowsChat) {
         return Minecraft.ChatStatus.DISABLED_BY_LAUNCHER;
      } else {
         return !this.userProperties().flag(UserFlag.CHAT_ALLOWED) ? Minecraft.ChatStatus.DISABLED_BY_PROFILE : Minecraft.ChatStatus.ENABLED;
      }
   }

   public MapDecorationTextureManager getMapDecorationTextures() {
      return this.mapDecorationTextures;
   }

   private void openChatScreen(String arg0_mdb73270e88fb555d) {
      Minecraft.ChatStatus local2_1_mdb73270e88fb555d = this.getChatStatus();
      if (!local2_1_mdb73270e88fb555d.isChatAllowed(this.isLocalServer())) {
         if (this.gui.isShowingChatDisabledByPlayer()) {
            this.gui.setChatDisabledByPlayerShown(false);
            this.setScreen(new ConfirmLinkScreen(arg0_mdbcc534fbe7b00ee -> {
               if (arg0_mdbcc534fbe7b00ee) {
                  Util.getPlatform().openUri(CommonLinks.ACCOUNT_SETTINGS);
               }

               this.setScreen(null);
            }, Minecraft.ChatStatus.INFO_DISABLED_BY_PROFILE, CommonLinks.ACCOUNT_SETTINGS, true));
         } else {
            Component local3_3_mdb73270e88fb555d = local2_1_mdb73270e88fb555d.getMessage();
            this.gui.setOverlayMessage(local3_3_mdb73270e88fb555d, false);
            this.narrator.sayNow(local3_3_mdb73270e88fb555d);
            this.gui.setChatDisabledByPlayerShown(local2_1_mdb73270e88fb555d == Minecraft.ChatStatus.DISABLED_BY_PROFILE);
         }
      } else {
         this.setScreen(new ChatScreen(arg0_mdb73270e88fb555d));
      }
   }

   public void forceSetScreen(Screen arg0_m81279e99583dcc01) {
      try (Zone local2_1_m81279e99583dcc01 = Profiler.get().zone("forcedTick")) {
         this.setScreen(arg0_m81279e99583dcc01);
         this.runTick(false);
      }
   }

   public void setScreen(@Nullable Screen arg0_m447b4381f793023a) {
      if (BotSessionManager.getInstance().isContextSwapped()) {
         sg.ClientTraceLog.log("setScreen", "ФОН: " + (arg0_m447b4381f793023a == null ? "null" : arg0_m447b4381f793023a.getClass().getSimpleName()));
         Screen local2_3_m447b4381f793023a = this.screen;
         if (local2_3_m447b4381f793023a != null) {
            try {
               local2_3_m447b4381f793023a.removed();
            } catch (Throwable local3_7_m447b4381f793023a) {
               sg.ClientTraceLog.log("setScreen", "removed() фонового экрана упал: " + local3_7_m447b4381f793023a);
            }
         }

         this.screen = arg0_m447b4381f793023a;
         if (arg0_m447b4381f793023a != null) {
            try {
               arg0_m447b4381f793023a.added();
               arg0_m447b4381f793023a.init(this, this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
            } catch (Throwable local3_12_m447b4381f793023a) {
               sg.ClientTraceLog.log("setScreen", "init фонового экрана упал: " + local3_12_m447b4381f793023a);
            }
         }
      } else {
         sg.ClientTraceLog.log("setScreen", arg0_m447b4381f793023a == null ? "null" : arg0_m447b4381f793023a.getClass().getSimpleName());
         if (SharedConstants.IS_RUNNING_IN_IDE && Thread.currentThread() != this.gameThread) {
            LOGGER.error("setScreen called from non-game thread");
         }

         if (this.screen != null) {
            if (!sg.MenuSnapshotTransition.begin(this.screen, arg0_m447b4381f793023a, arg0_m447b4381f793023a == null && this.level == null)) {
               this.screen.removed();
            }
         } else {
            this.setLastInputType(InputType.NONE);
         }

         if (arg0_m447b4381f793023a == null && this.clientLevelTeardownInProgress) {
            throw new IllegalStateException("Trying to return to in-game GUI during disconnection");
         }

         if (arg0_m447b4381f793023a == null && this.level == null) {
            arg0_m447b4381f793023a = new TitleScreen();
         } else if (arg0_m447b4381f793023a == null && this.player.isDeadOrDying()) {
            if (this.player.shouldShowDeathScreen()) {
               arg0_m447b4381f793023a = new DeathScreen(null, this.level.getLevelData().isHardcore());
            } else {
               this.player.respawn();
            }
         }

         this.screen = arg0_m447b4381f793023a;
         if (this.screen != null) {
            this.screen.added();
         }

         com.mojang.blaze3d.vertex.BufferUploader.reset();
         if (arg0_m447b4381f793023a != null) {
            boolean local2_32_m447b4381f793023a = arg0_m447b4381f793023a instanceof sg.GameInputPassthroughScreen local3_27_m447b4381f793023a
                  && local3_27_m447b4381f793023a.passesGameInput()
               || AutoBuy.isSuppressedContainerScreen(arg0_m447b4381f793023a);
            if (!local2_32_m447b4381f793023a) {
               this.mouseHandler.releaseMouse();
               KeyMapping.releaseAll();
            }

            arg0_m447b4381f793023a.init(this, this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
            this.noRender = false;
         } else {
            this.soundManager.resume();
            if (Bots.isOverlayVisible()) {
               com.mojang.blaze3d.vertex.BufferUploader.reset();
               return;
            }

            this.mouseHandler.grabMouse();
         }

         this.updateTitle();
      }
   }

   public static void fillReport(
      @Nullable Minecraft arg0_mdc01fdc364900722,
      @Nullable LanguageManager arg1_mdc01fdc364900722,
      String arg2_mdc01fdc364900722,
      @Nullable Options arg3_mdc01fdc364900722,
      CrashReport arg4_mdc01fdc364900722
   ) {
      SystemReport local5_1_mdc01fdc364900722 = arg4_mdc01fdc364900722.getSystemReport();
      fillSystemReport(local5_1_mdc01fdc364900722, arg0_mdc01fdc364900722, arg1_mdc01fdc364900722, arg2_mdc01fdc364900722, arg3_mdc01fdc364900722);
   }

   public ModelManager getModelManager() {
      return this.modelManager;
   }

   public FramerateLimitTracker getFramerateLimitTracker() {
      return this.framerateLimitTracker;
   }

   public QuickPlayLog quickPlayLog() {
      return this.quickPlayLog;
   }

   public ResourceManager getResourceManager() {
      return this.resourceManager;
   }

   private static String formatSeconds(double arg0_m56b75dca89ee31c6) {
      return String.format(Locale.ROOT, "%.3fs", arg0_m56b75dca89ee31c6);
   }

   private boolean isMultiplayerServer() {
      return !this.isLocalServer || this.singleplayerServer != null && this.singleplayerServer.isPublished();
   }

   private void abortResourcePackRecovery() {
      this.setOverlay(null);
      if (this.level != null) {
         this.level.disconnect();
         this.disconnect();
      }

      this.setScreen(new TitleScreen());
      this.addResourcePackLoadFailToast(null);
   }

   public void disconnect(Screen arg0_md3f00bc5c5f8ec6f, boolean arg1_md3f00bc5c5f8ec6f) {
      Bots.closeActiveMenu();
      if (!BotSessionManager.getInstance().isContextSwapped() && !sg.MenuWorldManager.isMenuWorld(this.level)) {
         sg.MenuWorldTransitionRenderer.armTransition();
      }

      ClientPacketListener local3_2_md3f00bc5c5f8ec6f = this.getConnection();
      if (local3_2_md3f00bc5c5f8ec6f != null) {
         this.dropAllTasks();
         local3_2_md3f00bc5c5f8ec6f.close();
         if (!arg1_md3f00bc5c5f8ec6f) {
            this.clearDownloadedResourcePacks();
         }
      }

      if (!BotSessionManager.getInstance().isContextSwapped()) {
         sg.NeuroBoostCoordinator.resetRooms();
      }

      this.playerSocialManager.stopOnlineMode();
      if (this.metricsRecorder.isRecording()) {
         this.debugClientMetricsCancel();
      }

      IntegratedServer local4_6_md3f00bc5c5f8ec6f = this.singleplayerServer;
      this.singleplayerServer = null;
      this.gameRenderer.resetData();
      this.gameMode = null;
      this.narrator.clear();
      this.clientLevelTeardownInProgress = true;

      try {
         this.updateScreenAndTick(arg0_md3f00bc5c5f8ec6f);
         if (this.level != null) {
            if (local4_6_md3f00bc5c5f8ec6f != null) {
               ProfilerFiller local5_8_md3f00bc5c5f8ec6f = Profiler.get();
               local5_8_md3f00bc5c5f8ec6f.push("waitForServer");

               while (!local4_6_md3f00bc5c5f8ec6f.isShutdown()) {
                  this.runTick(false);
               }

               local5_8_md3f00bc5c5f8ec6f.pop();
            }

            this.gui.onDisconnected();
            this.isLocalServer = false;
         }

         this.level = null;
         this.updateLevelInEngines(null);
         this.player = null;
      } finally {
         this.clientLevelTeardownInProgress = false;
      }

      SkullBlockEntity.clear();
   }

   public boolean extraTelemetryAvailable() {
      return this.allowsTelemetry() && this.userProperties().flag(UserFlag.OPTIONAL_TELEMETRY_AVAILABLE);
   }

   public Component grabPanoramixScreenshot(File arg0_m4325e5332a250e63, int arg1_m4325e5332a250e63, int arg2_m4325e5332a250e63) {
      int local4_1_m4325e5332a250e63 = this.window.getWidth();
      int local5_2_m4325e5332a250e63 = this.window.getHeight();
      RenderTarget local6_3_m4325e5332a250e63 = this.getMainRenderTarget();
      float local7_4_m4325e5332a250e63 = this.player.getXRot();
      float local8_5_m4325e5332a250e63 = this.player.getYRot();
      float local9_6_m4325e5332a250e63 = this.player.xRotO;
      float local10_7_m4325e5332a250e63 = this.player.yRotO;
      this.gameRenderer.setRenderBlockOutline(false);

      MutableComponent local11_26_m4325e5332a250e63;
      try {
         this.gameRenderer.setPanoramicMode(true);
         this.window.setWidth(arg1_m4325e5332a250e63);
         this.window.setHeight(arg2_m4325e5332a250e63);
         local6_3_m4325e5332a250e63.resize(arg1_m4325e5332a250e63, arg2_m4325e5332a250e63);

         for (int local12_9_m4325e5332a250e63 = 0; local12_9_m4325e5332a250e63 < 6; local12_9_m4325e5332a250e63++) {
            switch (local12_9_m4325e5332a250e63) {
               case 0:
                  this.player.setYRot(local8_5_m4325e5332a250e63);
                  this.player.setXRot(0.0F);
                  break;
               case 1:
                  this.player.setYRot((local8_5_m4325e5332a250e63 + 90.0F) % 360.0F);
                  this.player.setXRot(0.0F);
                  break;
               case 2:
                  this.player.setYRot((local8_5_m4325e5332a250e63 + 180.0F) % 360.0F);
                  this.player.setXRot(0.0F);
                  break;
               case 3:
                  this.player.setYRot((local8_5_m4325e5332a250e63 - 90.0F) % 360.0F);
                  this.player.setXRot(0.0F);
                  break;
               case 4:
                  this.player.setYRot(local8_5_m4325e5332a250e63);
                  this.player.setXRot(-90.0F);
                  break;
               case 5:
               default:
                  this.player.setYRot(local8_5_m4325e5332a250e63);
                  this.player.setXRot(90.0F);
            }

            this.player.yRotO = this.player.getYRot();
            this.player.xRotO = this.player.getXRot();
            local6_3_m4325e5332a250e63.bindWrite(true);
            this.gameRenderer.renderLevel(DeltaTracker.ONE);

            try {
               Thread.sleep(10L);
            } catch (InterruptedException var18) {
            }

            Screenshot.grab(
               arg0_m4325e5332a250e63, "panorama_" + local12_9_m4325e5332a250e63 + ".png", local6_3_m4325e5332a250e63, arg0_maa26d42cc9da3273 -> {}
            );
         }

         Component local12_22_m4325e5332a250e63 = Component.literal(arg0_m4325e5332a250e63.getName())
            .withStyle(ChatFormatting.UNDERLINE)
            .withStyle(
               arg1_m1ed2d4529efdaecc -> arg1_m1ed2d4529efdaecc.withClickEvent(
                  new ClickEvent(ClickEvent.Action.OPEN_FILE, arg0_m4325e5332a250e63.getAbsolutePath())
               )
            );
         return Component.translatable("screenshot.success", local12_22_m4325e5332a250e63);
      } catch (Exception local12_25_m4325e5332a250e63) {
         LOGGER.error("Couldn't save image", local12_25_m4325e5332a250e63);
         local11_26_m4325e5332a250e63 = Component.translatable("screenshot.failure", local12_25_m4325e5332a250e63.getMessage());
      } finally {
         this.player.setXRot(local7_4_m4325e5332a250e63);
         this.player.setYRot(local8_5_m4325e5332a250e63);
         this.player.xRotO = local9_6_m4325e5332a250e63;
         this.player.yRotO = local10_7_m4325e5332a250e63;
         this.gameRenderer.setRenderBlockOutline(true);
         this.window.setWidth(local4_1_m4325e5332a250e63);
         this.window.setHeight(local5_2_m4325e5332a250e63);
         local6_3_m4325e5332a250e63.resize(local4_1_m4325e5332a250e63, local5_2_m4325e5332a250e63);
         this.gameRenderer.setPanoramicMode(false);
         this.getMainRenderTarget().bindWrite(true);
      }

      return local11_26_m4325e5332a250e63;
   }

   public GuiSpriteManager getGuiSprites() {
      return this.guiSprites;
   }

   public void clearResourcePacksOnError(
      Throwable arg0_maf8ae9c512450b61, @Nullable Component arg1_maf8ae9c512450b61, @Nullable Minecraft.GameLoadCookie arg2_maf8ae9c512450b61
   ) {
      LOGGER.info("Caught error loading resourcepacks, removing all selected resourcepacks", arg0_maf8ae9c512450b61);
      this.reloadStateTracker.startRecovery(arg0_maf8ae9c512450b61);
      this.downloadedPackSource.onRecovery();
      this.resourcePackRepository.setSelected(Collections.emptyList());
      this.options.resourcePacks.clear();
      this.options.incompatibleResourcePacks.clear();
      this.options.save();
      this.reloadResourcePacks(true, arg2_maf8ae9c512450b61).thenRunAsync(() -> this.addResourcePackLoadFailToast(arg1_maf8ae9c512450b61), this);
   }

   private CompletableFuture<Void> reloadResourcePacks(boolean arg0_m9d3087ea26c99ba5, @Nullable Minecraft.GameLoadCookie arg1_m9d3087ea26c99ba5) {
      if (this.pendingReload != null) {
         return this.pendingReload;
      }

      CompletableFuture<Void> local3_2_m9d3087ea26c99ba5 = new CompletableFuture<>();
      if (!arg0_m9d3087ea26c99ba5 && this.overlay instanceof LoadingOverlay) {
         this.pendingReload = local3_2_m9d3087ea26c99ba5;
         return local3_2_m9d3087ea26c99ba5;
      }

      this.resourcePackRepository.reload();
      List<PackResources> local4_4_m9d3087ea26c99ba5 = this.resourcePackRepository.openAllSelected();
      if (!arg0_m9d3087ea26c99ba5) {
         this.reloadStateTracker.startReload(ResourceLoadStateTracker.ReloadReason.MANUAL, local4_4_m9d3087ea26c99ba5);
      }

      this.setOverlay(
         new LoadingOverlay(
            this,
            this.resourceManager
               .createReload(Util.backgroundExecutor().forName("resourceLoad"), this, RESOURCE_RELOAD_INITIAL_TASK, local4_4_m9d3087ea26c99ba5),
            arg3_ma62b8b654dbe8fe3 -> Util.ifElse(arg3_ma62b8b654dbe8fe3, arg2_mc7cac5963a2c135c -> {
               if (arg0_m9d3087ea26c99ba5) {
                  this.downloadedPackSource.onRecoveryFailure();
                  this.abortResourcePackRecovery();
               } else {
                  this.rollbackResourcePacks(arg2_mc7cac5963a2c135c, arg1_m9d3087ea26c99ba5);
               }
            }, () -> {
               sg.ShaderPackManager.closePack();
               this.levelRenderer.allChanged();
               this.reloadStateTracker.finishReload();
               this.downloadedPackSource.onReloadSuccess();
               local3_2_m9d3087ea26c99ba5.complete(null);
               this.onResourceLoadFinished(arg1_m9d3087ea26c99ba5);
            }),
            !arg0_m9d3087ea26c99ba5
         )
      );
      return local3_2_m9d3087ea26c99ba5;
   }

   public String getLaunchedVersion() {
      return this.launchedVersion;
   }

   public CommandHistory commandHistory() {
      return this.commandHistory;
   }

   public RenderTarget getMainRenderTarget() {
      return this.mainRenderTarget;
   }

   public BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
      return this.blockEntityRenderDispatcher;
   }

   public EntityRenderDispatcher getEntityRenderDispatcher() {
      return this.entityRenderDispatcher;
   }

   @Override
   public void close() {
      if (this.currentFrameProfile != null) {
         this.currentFrameProfile.cancel();
      }

      try {
         this.telemetryManager.close();
         this.regionalCompliancies.close();
         this.modelManager.close();
         this.fontManager.close();
         this.gameRenderer.close();
         this.shaderManager.close();
         this.levelRenderer.close();
         this.soundManager.destroy();
         this.particleEngine.close();
         this.mobEffectTextures.close();
         this.paintingTextures.close();
         this.mapDecorationTextures.close();
         this.guiSprites.close();
         this.mapTextureManager.close();
         this.textureManager.close();
         this.resourceManager.close();
         if (this.tracyFrameCapture != null) {
            this.tracyFrameCapture.close();
         }

         FreeTypeUtil.destroy();
         Util.shutdownExecutors();
      } catch (Throwable local1_5_m9a7fc081ec1883dc) {
         LOGGER.error("Shutdown failure!", local1_5_m9a7fc081ec1883dc);
         throw local1_5_m9a7fc081ec1883dc;
      } finally {
         this.virtualScreen.close();
         this.window.close();
      }
   }

   public static ModCheck checkModStatus() {
      return ModCheck.identify("vanilla", ClientBrandRetriever::getClientModName, "Client", Minecraft.class);
   }

   public BlockColors getBlockColors() {
      return this.blockColors;
   }

   public SoundManager getSoundManager() {
      return this.soundManager;
   }

   private UserApiService createUserApiService(YggdrasilAuthenticationService arg0_m670843a3010a5089, GameConfig arg1_m670843a3010a5089) {
      return arg1_m670843a3010a5089.user.user.getType() != User.Type.MSA
         ? UserApiService.OFFLINE
         : arg0_m670843a3010a5089.createUserApiService(arg1_m670843a3010a5089.user.user.getAccessToken());
   }

   public long getFrameTimeNs() {
      return this.frameTimeNs;
   }

   public GameNarrator getNarrator() {
      return this.narrator;
   }

   public LanguageManager getLanguageManager() {
      return this.languageManager;
   }

   @Override
   public void resizeDisplay() {
      int local1_1_m757affa55b7bf304 = this.window.calculateScale(this.options.guiScale().get(), this.isEnforceUnicode());
      this.window.setGuiScale(local1_1_m757affa55b7bf304);
      if (this.screen != null) {
         this.screen.resize(this, this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
      }

      RenderTarget local2_3_m757affa55b7bf304 = this.getMainRenderTarget();
      local2_3_m757affa55b7bf304.resize(this.window.getWidth(), this.window.getHeight());
      sg.ShaderPackManager.requestClearTargets();
      sg.MenuWorldManager.requestChunkRebuild();
      this.gameRenderer.resize(this.window.getWidth(), this.window.getHeight());
      this.mouseHandler.setIgnoreFirstMove();
   }

   private void updateScreenAndTick(Screen arg0_m40d08b1810cc52d5) {
      ProfilerFiller local2_1_m40d08b1810cc52d5 = Profiler.get();
      local2_1_m40d08b1810cc52d5.push("forcedTick");
      this.soundManager.stop();
      this.cameraEntity = null;
      this.pendingConnection = null;
      this.setScreen(arg0_m40d08b1810cc52d5);
      this.runTick(false);
      local2_1_m40d08b1810cc52d5.pop();
   }

   public void setLevel(ClientLevel arg0_m2eb851cd286a9178, ReceivingLevelScreen.Reason arg1_m2eb851cd286a9178) {
      if (BotSessionManager.getInstance().isContextSwapped()) {
         sg.ClientTraceLog.log("setLevel", "мир выдан ФОНОВОЙ сессии: " + (arg0_m2eb851cd286a9178 != null));
         BotSessionManager.getInstance().setContextLevel(arg0_m2eb851cd286a9178);
         this.level = arg0_m2eb851cd286a9178;
      } else {
         sg.ClientTraceLog.log("setLevel", "мир выдан АКТИВНОЙ сессии: " + (arg0_m2eb851cd286a9178 != null));
         sg.MenuWorldManager.close();
         if (this.level != null || arg0_m2eb851cd286a9178 != null) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onWorldEvent(new WorldEvent(arg0_m2eb851cd286a9178, EventState.PRE));
         }

         BritvaClient.getInstance().getEventBus().post(new WorldChangeEvent());
         this.updateScreenAndTick(new ReceivingLevelScreen(() -> false, arg1_m2eb851cd286a9178));
         this.level = arg0_m2eb851cd286a9178;
         this.updateLevelInEngines(arg0_m2eb851cd286a9178);
         if (!this.isLocalServer) {
            Services local3_8_m2eb851cd286a9178 = Services.create(this.authenticationService, this.gameDirectory);
            local3_8_m2eb851cd286a9178.profileCache().setExecutor(this);
            SkullBlockEntity.setup(local3_8_m2eb851cd286a9178, this);
            GameProfileCache.setUsesAuthentication(false);
         }

         BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onWorldEvent(new WorldEvent(arg0_m2eb851cd286a9178, EventState.POST));
      }
   }

   @Nullable
   public SignatureValidator getProfileKeySignatureValidator() {
      return SignatureValidator.from(this.authenticationService.getServicesKeySet(), ServicesKeyType.PROFILE_KEY);
   }

   public CrashReport fillReport(CrashReport arg0_m3b11f553727dc11b) {
      SystemReport local2_1_m3b11f553727dc11b = arg0_m3b11f553727dc11b.getSystemReport();

      try {
         fillSystemReport(local2_1_m3b11f553727dc11b, this, this.languageManager, this.launchedVersion, this.options);
         this.fillUptime(arg0_m3b11f553727dc11b.addCategory("Uptime"));
         if (this.level != null) {
            this.level.fillReportDetails(arg0_m3b11f553727dc11b);
         }

         if (this.singleplayerServer != null) {
            this.singleplayerServer.fillSystemReport(local2_1_m3b11f553727dc11b);
         }

         this.reloadStateTracker.fillCrashReport(arg0_m3b11f553727dc11b);
      } catch (Throwable local3_6_m3b11f553727dc11b) {
         LOGGER.error("Failed to collect details", local3_6_m3b11f553727dc11b);
      }

      return arg0_m3b11f553727dc11b;
   }

   public boolean isNameBanned() {
      ProfileResult local1_1_mfb470574bce03212 = this.profileFuture.getNow(null);
      return local1_1_mfb470574bce03212 != null && local1_1_mfb470574bce03212.actions().contains(ProfileActionType.FORCED_NAME_CHANGE);
   }

   public ItemRenderer getItemRenderer() {
      return this.itemRenderer;
   }

   public WorldOpenFlows createWorldOpenFlows() {
      return new WorldOpenFlows(this, this.levelSource);
   }

   public ClientTelemetryManager getTelemetryManager() {
      return this.telemetryManager;
   }

   public ProfileKeyPairManager getProfileKeyPairManager() {
      return this.profileKeyPairManager;
   }

   private void continueAttack(boolean arg0_md4de541b0ad563a1) {
      if (!arg0_md4de541b0ad563a1) {
         this.missTime = 0;
      }

      if (this.missTime <= 0 && !this.player.isUsingItem()) {
         if (arg0_md4de541b0ad563a1 && this.hitResult != null && this.hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult local2_2_md4de541b0ad563a1 = (BlockHitResult)this.hitResult;
            BlockPos local3_3_md4de541b0ad563a1 = local2_2_md4de541b0ad563a1.getBlockPos();
            if (!this.level.getBlockState(local3_3_md4de541b0ad563a1).isAir()) {
               Direction local4_4_md4de541b0ad563a1 = local2_2_md4de541b0ad563a1.getDirection();
               if (this.gameMode.continueDestroyBlock(local3_3_md4de541b0ad563a1, local4_4_md4de541b0ad563a1)) {
                  this.particleEngine.crack(local3_3_md4de541b0ad563a1, local4_4_md4de541b0ad563a1);
                  this.player.swing(InteractionHand.MAIN_HAND);
               }
            }
         } else {
            this.gameMode.stopDestroyBlock();
         }
      }
   }

   public ShaderManager getShaderManager() {
      return this.shaderManager;
   }

   @Override
   public Runnable wrapRunnable(Runnable arg0_m3f867ef9050fe99d) {
      return arg0_m3f867ef9050fe99d;
   }

   private void onFullscreenError(int arg0_mdf05d5b1fbb46f52, long arg1_mdf05d5b1fbb46f52) {
      this.options.enableVsync().set(false);
      this.options.save();
   }

   public MusicInfo getSituationalMusic() {
      Music local1_1_m24fe9d978eef5a7a = Optionull.map(this.screen, Screen::getBackgroundMusic);
      if (local1_1_m24fe9d978eef5a7a != null) {
         return new MusicInfo(local1_1_m24fe9d978eef5a7a);
      }

      if (this.player != null) {
         Level local2_3_m24fe9d978eef5a7a = this.player.level();
         if (local2_3_m24fe9d978eef5a7a.dimension() == Level.END) {
            return this.gui.getBossOverlay().shouldPlayMusic() ? new MusicInfo(Musics.END_BOSS) : new MusicInfo(Musics.END);
         }

         Holder<Biome> local3_7_m24fe9d978eef5a7a = local2_3_m24fe9d978eef5a7a.getBiome(this.player.blockPosition());
         float local4_8_m24fe9d978eef5a7a = local3_7_m24fe9d978eef5a7a.value().getBackgroundMusicVolume();
         if (!this.musicManager.isPlayingMusic(Musics.UNDER_WATER)
            && (!this.player.isUnderWater() || !local3_7_m24fe9d978eef5a7a.is(BiomeTags.PLAYS_UNDERWATER_MUSIC))) {
            if (local2_3_m24fe9d978eef5a7a.dimension() != Level.NETHER && this.player.getAbilities().instabuild && this.player.getAbilities().mayfly) {
               return new MusicInfo(Musics.CREATIVE, local4_8_m24fe9d978eef5a7a);
            } else {
               Optional<SimpleWeightedRandomList<Music>> local5_11_m24fe9d978eef5a7a = local3_7_m24fe9d978eef5a7a.value().getBackgroundMusic();
               if (local5_11_m24fe9d978eef5a7a.isPresent()) {
                  Optional<Music> local6_12_m24fe9d978eef5a7a = local5_11_m24fe9d978eef5a7a.get().getRandomValue(local2_3_m24fe9d978eef5a7a.random);
                  return new MusicInfo(local6_12_m24fe9d978eef5a7a.orElse(null), local4_8_m24fe9d978eef5a7a);
               } else {
                  return new MusicInfo(Musics.GAME, local4_8_m24fe9d978eef5a7a);
               }
            }
         } else {
            return new MusicInfo(Musics.UNDER_WATER, local4_8_m24fe9d978eef5a7a);
         }
      } else {
         return new MusicInfo(Musics.MENU);
      }
   }

   @Override
   public void setWindowActive(boolean arg0_m15ddcf095a7a6f5f) {
      this.windowActive = arg0_m15ddcf095a7a6f5f;
   }

   @Nullable
   public ServerData getCurrentServer() {
      return Optionull.map(this.getConnection(), ClientPacketListener::getServerData);
   }

   public void triggerResourcePackRecovery(Exception arg0_m011da6a30a9a6f7a) {
      if (!this.resourcePackRepository.isAbleToClearAnyPack()) {
         if (this.resourcePackRepository.getSelectedIds().size() <= 1) {
            LOGGER.error(LogUtils.FATAL_MARKER, arg0_m011da6a30a9a6f7a.getMessage(), arg0_m011da6a30a9a6f7a);
            this.emergencySaveAndCrash(new CrashReport(arg0_m011da6a30a9a6f7a.getMessage(), arg0_m011da6a30a9a6f7a));
         } else {
            this.schedule(this::abortResourcePackRecovery);
         }
      } else {
         this.clearResourcePacksOnError(arg0_m011da6a30a9a6f7a, Component.translatable("resourcePack.runtime_failure"), null);
      }
   }

   private void finishProfilers(boolean arg0_mf3e3e7a159787869, @Nullable SingleTickProfiler arg1_mf3e3e7a159787869) {
      if (arg1_mf3e3e7a159787869 != null) {
         arg1_mf3e3e7a159787869.endTick();
      }

      ProfilerPieChart local3_2_mf3e3e7a159787869 = this.getDebugOverlay().getProfilerPieChart();
      if (arg0_mf3e3e7a159787869) {
         local3_2_mf3e3e7a159787869.setPieChartResults(this.fpsPieProfiler.getResults());
      } else {
         local3_2_mf3e3e7a159787869.setPieChartResults(null);
      }
   }

   public VanillaPackResources getVanillaPackResources() {
      return this.vanillaPackResources;
   }

   private void handleDelayedCrash() {
      if (this.delayedCrash != null) {
         crash(this, this.gameDirectory, this.delayedCrash.get());
      }
   }

   public Function<ResourceLocation, TextureAtlasSprite> getTextureAtlas(ResourceLocation arg0_ma47c6bd4ef02d543) {
      return this.modelManager.getAtlas(arg0_ma47c6bd4ef02d543)::getSprite;
   }

   public DirectoryValidator directoryValidator() {
      return this.directoryValidator;
   }

   public GameProfile getGameProfile() {
      ProfileResult local1_1_m61af51583b3319bc = this.profileFuture.join();
      return local1_1_m61af51583b3319bc != null ? local1_1_m61af51583b3319bc.profile() : new GameProfile(this.user.getProfileId(), this.user.getName());
   }

   public DebugScreenOverlay getDebugOverlay() {
      return this.gui.getDebugOverlay();
   }

   private UserProperties userProperties() {
      return this.userPropertiesFuture.join();
   }

   public DownloadedPackSource getDownloadedPackSource() {
      return this.downloadedPackSource;
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public static boolean useFancyGraphics() {
      return instance.options.graphicsMode().get().getId() >= GraphicsStatus.FANCY.getId();
   }

   public boolean isLocalPlayer(UUID arg0_m4324554101fe49bc) {
      return arg0_m4324554101fe49bc.equals(this.getUser().getProfileId());
   }

   private boolean isLevelRunningNormally() {
      return this.level == null || this.level.tickRateManager().runsNormally();
   }

   public ChatListener getChatListener() {
      return this.chatListener;
   }

   public boolean telemetryOptInExtra() {
      return this.extraTelemetryAvailable() && this.options.telemetryOptInExtra().get();
   }

   public void emergencySaveAndCrash(CrashReport arg0_mbf06531f6bf6a1fa) {
      MemoryReserve.release();
      CrashReport local2_1_mbf06531f6bf6a1fa = this.fillReport(arg0_mbf06531f6bf6a1fa);
      this.emergencySave();
      crash(this, this.gameDirectory, local2_1_mbf06531f6bf6a1fa);
   }

   public boolean isGameLoadFinished() {
      return this.gameLoadFinished;
   }

   public MapTextureManager getMapTextureManager() {
      return this.mapTextureManager;
   }

   public void setOverlay(@Nullable Overlay arg0_m7a6d9fb3c2e2bcb2) {
      this.overlay = arg0_m7a6d9fb3c2e2bcb2;
   }

   public HotbarManager getHotbarManager() {
      return this.hotbarManager;
   }

   public Tutorial getTutorial() {
      return this.tutorial;
   }

   private void onGameLoadFinished(@Nullable Minecraft.GameLoadCookie arg0_mb3627e3b19e8e21f) {
      Runnable local2_1_mb3627e3b19e8e21f = this.buildInitialScreens(arg0_mb3627e3b19e8e21f);
      GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
      GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS);
      GameLoadTimesEvent.INSTANCE.send(this.telemetryManager.getOutsideSessionSender());
      local2_1_mb3627e3b19e8e21f.run();
   }

   private Path archiveProfilingReport(SystemReport arg0_m33c82e6d3fdf4cbc, List<Path> arg1_m33c82e6d3fdf4cbc) {
      String local3_1_m33c82e6d3fdf4cbc;
      if (this.isLocalServer()) {
         local3_1_m33c82e6d3fdf4cbc = this.getSingleplayerServer().getWorldData().getLevelName();
      } else {
         ServerData local4_3_m33c82e6d3fdf4cbc = this.getCurrentServer();
         local3_1_m33c82e6d3fdf4cbc = local4_3_m33c82e6d3fdf4cbc != null ? local4_3_m33c82e6d3fdf4cbc.name : "unknown";
      }

      Path local4_9_m33c82e6d3fdf4cbc;
      try {
         String local5_7_m33c82e6d3fdf4cbc = String.format(
            Locale.ROOT, "%s-%s-%s", Util.getFilenameFormattedDateTime(), local3_1_m33c82e6d3fdf4cbc, SharedConstants.getCurrentVersion().getId()
         );
         String local6_8_m33c82e6d3fdf4cbc = FileUtil.findAvailableName(MetricsPersister.PROFILING_RESULTS_DIR, local5_7_m33c82e6d3fdf4cbc, ".zip");
         local4_9_m33c82e6d3fdf4cbc = MetricsPersister.PROFILING_RESULTS_DIR.resolve(local6_8_m33c82e6d3fdf4cbc);
      } catch (IOException local5_11_m33c82e6d3fdf4cbc) {
         throw new UncheckedIOException(local5_11_m33c82e6d3fdf4cbc);
      }

      try (FileZipper local5_13_m33c82e6d3fdf4cbc = new FileZipper(local4_9_m33c82e6d3fdf4cbc)) {
         local5_13_m33c82e6d3fdf4cbc.add(Paths.get("system.txt"), arg0_m33c82e6d3fdf4cbc.toLineSeparatedString());
         local5_13_m33c82e6d3fdf4cbc.add(Paths.get("client").resolve(this.options.getFile().getName()), this.options.dumpOptionsForReport());
         arg1_m33c82e6d3fdf4cbc.forEach(local5_13_m33c82e6d3fdf4cbc::add);
      } finally {
         for (Path local10_31_m33c82e6d3fdf4cbc : arg1_m33c82e6d3fdf4cbc) {
            try {
               FileUtils.forceDelete(local10_31_m33c82e6d3fdf4cbc.toFile());
            } catch (IOException local11_34_m33c82e6d3fdf4cbc) {
               LOGGER.warn("Failed to delete temporary profiling result {}", local10_31_m33c82e6d3fdf4cbc, local11_34_m33c82e6d3fdf4cbc);
            }
         }
      }

      return local4_9_m33c82e6d3fdf4cbc;
   }

   public SkinManager getSkinManager() {
      return this.skinManager;
   }

   public void delayCrashRaw(CrashReport arg0_m00ba176872f36456) {
      this.delayedCrash = () -> arg0_m00ba176872f36456;
   }

   public final boolean isDemo() {
      return this.demo;
   }

   public void updateReportEnvironment(ReportEnvironment arg0_meb477545f38b02ad) {
      if (!this.reportingContext.matches(arg0_meb477545f38b02ad)) {
         this.reportingContext = ReportingContext.create(arg0_meb477545f38b02ad, this.userApiService);
      }
   }

   private void addResourcePackLoadFailToast(@Nullable Component arg0_m2067357c77c0a330) {
      ToastManager local2_1_m2067357c77c0a330 = this.getToastManager();
      SystemToast.addOrUpdate(
         local2_1_m2067357c77c0a330, SystemToast.SystemToastId.PACK_LOAD_FAILURE, Component.translatable("resourcePack.load_fail"), arg0_m2067357c77c0a330
      );
   }

   private void selfTest() {
      boolean local1_1_m4a0027acea5031a1 = false;
      BlockModelShaper local2_2_m4a0027acea5031a1 = this.getBlockRenderer().getBlockModelShaper();
      BakedModel local3_3_m4a0027acea5031a1 = local2_2_m4a0027acea5031a1.getModelManager().getMissingModel();

      for (Block local5_5_m4a0027acea5031a1 : BuiltInRegistries.BLOCK) {
         for (BlockState local7_7_m4a0027acea5031a1 : local5_5_m4a0027acea5031a1.getStateDefinition().getPossibleStates()) {
            if (local7_7_m4a0027acea5031a1.getRenderShape() == RenderShape.MODEL) {
               BakedModel local8_8_m4a0027acea5031a1 = local2_2_m4a0027acea5031a1.getBlockModel(local7_7_m4a0027acea5031a1);
               if (local8_8_m4a0027acea5031a1 == local3_3_m4a0027acea5031a1) {
                  LOGGER.debug("Missing model for: {}", local7_7_m4a0027acea5031a1);
                  local1_1_m4a0027acea5031a1 = true;
               }
            }
         }
      }

      TextureAtlasSprite local4_12_m4a0027acea5031a1 = local3_3_m4a0027acea5031a1.getParticleIcon();

      for (Block local6_14_m4a0027acea5031a1 : BuiltInRegistries.BLOCK) {
         for (BlockState local8_16_m4a0027acea5031a1 : local6_14_m4a0027acea5031a1.getStateDefinition().getPossibleStates()) {
            TextureAtlasSprite local9_17_m4a0027acea5031a1 = local2_2_m4a0027acea5031a1.getParticleIcon(local8_16_m4a0027acea5031a1);
            if (!local8_16_m4a0027acea5031a1.isAir() && local9_17_m4a0027acea5031a1 == local4_12_m4a0027acea5031a1) {
               LOGGER.debug("Missing particle icon for: {}", local8_16_m4a0027acea5031a1);
            }
         }
      }

      BuiltInRegistries.ITEM.listElements().forEach(arg0_m92555969bdb8175b -> {
         Item local1_1_m92555969bdb8175b = arg0_m92555969bdb8175b.value();
         String local2_2_m92555969bdb8175b = local1_1_m92555969bdb8175b.getDescriptionId();
         String local3_3_m92555969bdb8175b = Component.translatable(local2_2_m92555969bdb8175b).getString();
         if (local3_3_m92555969bdb8175b.toLowerCase(Locale.ROOT).equals(local1_1_m92555969bdb8175b.getDescriptionId())) {
            LOGGER.debug("Missing translation for: {} {} {}", arg0_m92555969bdb8175b.key().location(), local2_2_m92555969bdb8175b, local1_1_m92555969bdb8175b);
         }
      });
      local1_1_m4a0027acea5031a1 |= MenuScreens.selfTest();
      local1_1_m4a0027acea5031a1 |= EntityRenderers.validateRegistrations();
      if (local1_1_m4a0027acea5031a1) {
         throw new IllegalStateException("Your game data is foobar, fix the errors above!");
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum ChatStatus {
      ENABLED(CommonComponents.EMPTY) {
         @Override
         public boolean isChatAllowed(boolean arg0_m146ca8954ab01003) {
            return true;
         }
      },
      DISABLED_BY_OPTIONS(Component.translatable("chat.disabled.options").withStyle(ChatFormatting.RED)) {
         @Override
         public boolean isChatAllowed(boolean arg0_mb02a29729137310d) {
            return false;
         }
      },
      DISABLED_BY_LAUNCHER(Component.translatable("chat.disabled.launcher").withStyle(ChatFormatting.RED)) {
         @Override
         public boolean isChatAllowed(boolean arg0_m80136f90b6bf6b0c) {
            return arg0_m80136f90b6bf6b0c;
         }
      },
      DISABLED_BY_PROFILE(
         Component.translatable("chat.disabled.profile", Component.keybind(Minecraft.instance.options.keyChat.getName())).withStyle(ChatFormatting.RED)
      ) {
         @Override
         public boolean isChatAllowed(boolean arg0_m2dc04212381f443d) {
            return arg0_m2dc04212381f443d;
         }
      };

      static final Component INFO_DISABLED_BY_PROFILE = Component.translatable("chat.disabled.profile.moreInfo");
      private final Component message;

      ChatStatus(Component var3) {
         this.message = var3;
      }

      public Component getMessage() {
         return this.message;
      }

      public abstract boolean isChatAllowed(boolean var1);
   }

   @OnlyIn(Dist.CLIENT)
   record GameLoadCookie(RealmsClient realmsClient, GameConfig.QuickPlayData quickPlayData) {
   }
}
