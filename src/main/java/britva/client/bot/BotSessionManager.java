package britva.client.bot;

import baritone.BaritoneProvider;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.Rotation;
import baritone.behavior.LookBehavior;
import britva.client.BritvaClient;
import britva.client.chat.ClientChat;
import britva.client.event.impl.EventPacket;
import britva.client.module.api.Module;
import britva.client.module.api.Modules;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import sg.SessionBoundListener;
import sg.ClientTraceLog;
import sg.AutoRejoinController;
import sg.BotConfigStore;
import sg.ClientConsoleLog;
import sg.BotAccountConfig;

public final class BotSessionManager {
   private static BotSessionManager instance;
   private final List<BotSession> sessions = new ArrayList<>();
   private final Map<Connection, BotSession> sessionsByConnection = new ConcurrentHashMap<>();
   private BotSession controlledSession;
   private BotSession selectedSession;
   private volatile int contextDepth;
   private volatile ClientLevel foregroundLevel;
   private volatile LocalPlayer foregroundPlayer;
   private volatile MultiPlayerGameMode foregroundGameMode;
   private volatile Screen foregroundScreen;
   private volatile Gui foregroundGui;
   private ClientLevel contextLevel;
   private BotSession contextSession;
   private static final String[] defaultModuleNames = new String[]{BotSessionManager.DEFAULT_CAPTCHA_MODULE};
   private static final String к弟 = "server/";
   private long resourcePackDownloadStartedMillis;
   private static final long жЬ = 3000L;
   private final Map<String, Long> reconnectTimesByName = new ConcurrentHashMap<>();
   private long lastMissingLevelLogMillis;
   private long missingLevelStartedMillis;
   private Connection lastHandledDisconnectedConnection;
   private static final Object defaultOwnerKey = new Object();
   private final ThreadLocal<BotSession> networkSessionContext = new ThreadLocal<>();
   private final Set<String> globalModuleNames = ConcurrentHashMap.newKeySet();
   private int moduleChangeDepth;
   private static int tickCount;
   private final Map<Level, BotSessionManager.AnarchyStamp> anarchyCache = new WeakHashMap<>();
   private final List<BotSessionManager.PendingChat> pendingChats = new ArrayList<>();
   private static final float оШ = 2.5F;
   private static final String[] busyModuleNames = new String[]{
      BotSessionManager.BUSY_AUTOBUY_MODULE, BotSessionManager.BUSY_AUTOSELL_MODULE, BotSessionManager.BUSY_AUTOSETUP_MODULE, BotSessionManager.BUSY_XRAY_MODULE, BotSessionManager.BUSY_AUTOBREWING_MODULE, BotSessionManager.BUSY_POTION_MODULE
   };
   private static final double DEFAULT_SMOOTH_LOOK_SPEED = 0.85;
   private static final String CONSOLE_TRACE_CHANNEL = "bot";
   private static final String CLIENT_TRACE_CHANNEL = "bot";
   private static final String TRACE_RED_CODE = "§c";
   private static final String TRACE_GRAY_CODE = "§7";
   private static final String TRACE_GREEN_CODE = "§a";
   private static final String PLAYER_READY_MESSAGE = "мир и игрок получены";
   private static final String SESSION_REGISTRATION_TRACE_CHANNEL = "session";
   private static final String OWNER_MIGRATION_TRACE_CHANNEL = "module";
   private static final String NO_SERVER_MESSAGE = "§c[Bot] Сначала зайди на сервер";
   private static final String PRIMARY_SESSION_NOT_READY_MESSAGE = "§c[Bot] Основная сессия ещё не готова";
   private static final String SERVER_PACK_PREFIX = "server/";
   private static final long RESOURCE_PACK_DOWNLOAD_WINDOW_MILLIS = 60000L;
   private static final String CANNOT_STOP_PRIMARY_MESSAGE = "§c[Bot] Основную сессию остановить нельзя";
   private static final String CANNOT_RETURN_PRIMARY_MESSAGE = "§c[Bot] Не удалось вернуться на основной аккаунт";
   private static final String MODULE_REVOKE_TRACE_CHANNEL = "module";
   private static final String NONRETRYABLE_TRACE_CHANNEL = "bot";
   private static final String MISSING_RECONNECT_CONFIG_TRACE_CHANNEL = "bot";
   private static final String RECONNECT_SCHEDULE_TRACE_CHANNEL = "bot";
   private static final long RECONNECT_DELAY_MILLIS = 3000L;
   private static final String RECONNECT_CANCEL_TRACE_CHANNEL = "bot";
   private static final String RECONNECT_START_TRACE_CHANNEL = "bot";
   private static final String DISCONNECT_LOG_CHANNEL = "bot";
   private static final String CONTROL_SWITCH_TRACE_CHANNEL = "control";
   private static final String NO_PREVIOUS_SESSION_TEXT = "-";
   private static final String NO_SCREEN_TEXT = "нет";
   private static final long CONNECT_TIMEOUT_MILLIS = 45000L;
   private static final String PLAY_PHASE_READY_MESSAGE = "игровая фаза началась";
   private static final long CONTROL_SWITCH_SETTLE_MILLIS = 500L;
   private static final long POSITION_KEEPALIVE_INTERVAL_MILLIS = 1000L;
   private static final String SCREEN_OWNERSHIP_TRACE_CHANNEL = "setScreen";
   private static final String PRIMARY_RECREATE_TRACE_CHANNEL = "session";
   private static final String PRIMARY_REATTACH_TRACE_CHANNEL = "control";
   private static final String LEVEL_RECOVERY_TRACE_CHANNEL = "recover";
   private static final String LEVEL_MISSING_TRACE_CHANNEL = "levelGone";
   private static final String LEVEL_MISSING_MESSAGE = "мира больше нет — начало окна перенастройки";
   private static final long LEVEL_MISSING_LOG_INTERVAL_MILLIS = 1000L;
   private static final String UNKNOWN_CURRENT_ACCOUNT_TEXT = "?";
   private static final String MODULE_OWNER_MIGRATION_TRACE_CHANNEL = "module";
   private static final String STACK_THREAD_CLASS_PREFIX = "java.lang.Thread";
   private static final String STACK_MODULES_CLASS = "britva.client.module.api.Modules";
   private static final String STACK_SEPARATOR = " <- ";
   private static final String EMPTY_STACK_TEXT = "?";
   private static final String MANUAL_SCOPED_MODULE_TRACE_CHANNEL = "module";
   private static final String SCOPED_ENABLED_SUFFIX = " включён";
   private static final String SCOPED_DISABLED_SUFFIX = " выключен";
   private static final String MANUAL_GLOBAL_MODULE_TRACE_CHANNEL = "module";
   private static final String GLOBAL_ENABLED_SUFFIX = " включён";
   private static final String GLOBAL_DISABLED_SUFFIX = " выключен";
   private static final String MODULE_STATE_TRACE_CHANNEL = "module";
   private static final String MODULE_RAISED_SUFFIX = " поднят";
   private static final String MODULE_LOWERED_SUFFIX = " опущен";
   private static final String OWNER_GRANTED_CHAT_SUFFIX = " §aвключён на ";
   private static final String OWNER_REVOKED_CHAT_SUFFIX = " §cснят с ";
   private static final String XRAY_MODULE_NAME = "XrayBaritone";
   private static final String MINE_MODULE_NAME = "MineBaritone";
   private static final String LOOTER_MODULE_NAME = "AutoLooter";
   private static final String DISTINCT_XRAY_ANARCHIES_MESSAGE = "нужны две разные анархии — правый клик по кнопке (в меню ботов)";
   private static final String DISTINCT_MINE_ANARCHIES_MESSAGE = "нужны три разные анархии — правый клик по кнопке (в меню ботов)";
   private static final String DISTINCT_LOOTER_ANARCHIES_MESSAGE = "нужны анка фарма и анка сейва — правый клик по кнопке (в меню ботов)";
   private static final String CALLER_JAVA_PREFIX = "java.";
   private static final String CALLER_BOT_MANAGER_SUFFIX = ".BotManager";
   private static final String UNKNOWN_CALLER_TEXT = "неизвестно";
   private static final String MODULE_TOGGLE_TRACE_CHANNEL = "module";
   private static final String OWNER_GRANTED_TRACE_SUFFIX = " выдан ";
   private static final String OWNER_REVOKED_TRACE_SUFFIX = " снят с ";
   private static final long UNKNOWN_JOIN_ELAPSED_MILLIS = Long.MAX_VALUE;
   private static final double MAX_RECORDED_MOVE_DISTANCE = 4.0;
   private static final double OBSERVER_RELIABLE_DISTANCE = 24.0;
   private static final String OBSERVER_DISTANCE_FORMAT = " сверка ненадёжна: наблюдатель в %.0f блоках (у него анти-хрей)";
   private static final String CURRENT_BLOCK_LABEL = ": я=";
   private static final String OTHER_BLOCK_LABEL = " он=";
   private static final long ANARCHY_CACHE_MILLIS = 500L;
   private static final String ANARCHY_OBJECTIVE_TOKEN = "Анархия-";
   private static final String ANARCHY_STRIP_REGEX = "\\D";
   private static final long SKIPPED_TICK_LOG_INTERVAL_MILLIS = 1000L;
   private static final String SKIPPED_TICK_TRACE_CHANNEL = "skip";
   private static final long MOVEMENT_LOG_INTERVAL_MILLIS = 1000L;
   private static final String PATH_ROTATION_FORMAT = " прицел=%.0f/%.0f";
   private static final String MOVEMENT_TRACE_CHANNEL = "move";
   private static final String CONTROLLED_TRACE_SUFFIX = " [экран]";
   private static final String BACKGROUND_TRACE_SUFFIX = " [фон]";
   private static final String HEALTH_FORMAT = "%.0f+%.0f";
   private static final String POSITION_FORMAT = "%.1f %.1f %.1f";
   private static final String DISPLACEMENT_FORMAT = "%.3f";
   private static final String SPEED_FORMAT = "%.3f";
   private static final String PLAYER_ROTATION_FORMAT = " взгляд=%.0f/%.0f";
   private static final String PLAYER_NOT_READY_VISIBILITY_TEXT = " виден=нет";
   private static final String VISIBLE_PLAYER_ROTATION_FORMAT = " виден(%s)=%.0f/%.0f голова=%.0f";
   private static final String PLAYER_NOT_VISIBLE_TEXT = " виден=нет";
   private static final double BROADCAST_CHAT_JITTER_MILLIS = 1000.0;
   private static final String NO_CHAT_RECIPIENT_MESSAGE = "§c[Bot] Некому отправлять";
   private static final String AFK_CANCEL_TRACE_CHANNEL = "afk";
   private static final long AFK_LOOK_BASE_INTERVAL_MILLIS = 20000L;
   private static final double AFK_LOOK_RANDOM_INTERVAL_MILLIS = 2000.0;
   private static final double AFK_YAW_RANGE = 120.0;
   private static final double AFK_YAW_CENTER = 60.0;
   private static final double AFK_PITCH_RANGE = 60.0;
   private static final double AFK_PITCH_CENTER = 30.0;
   private static final float AFK_MIN_TARGET_PITCH = -90.0F;
   private static final float AFK_MAX_TARGET_PITCH = 90.0F;
   private static final String AFK_LOOK_TRACE_CHANNEL = "afk";
   private static final float AFK_MIN_YAW_STEP = -2.5F;
   private static final float AFK_MAX_YAW_STEP = 2.5F;
   private static final float AFK_MIN_PITCH_STEP = -2.5F;
   private static final float AFK_MAX_PITCH_STEP = 2.5F;
   private static final float YAW_WRAP_MODULUS = 360.0F;
   private static final float YAW_WRAP_UPPER_THRESHOLD = 180.0F;
   private static final float YAW_WRAP_UPPER_OFFSET = 360.0F;
   private static final float YAW_WRAP_LOWER_THRESHOLD = -180.0F;
   private static final float YAW_WRAP_LOWER_OFFSET = 360.0F;
   private static final long CONNECTION_WAIT_LOG_INTERVAL_MILLIS = 2000L;
   private static final String NO_CONNECTION_TEXT = "нет";
   private static final String CONNECTED_TEXT = "есть";
   private static final String CLOSED_CONNECTION_TEXT = "закрыто";
   private static final double FOLLOW_MIN_DISTANCE = 3.0;
   private static final double FOLLOW_STEP_DISTANCE = 0.2;
   private static final double FOLLOW_YAW_OFFSET_DEGREES = 90.0;
   private static final String PENDING_COMMAND_PREFIX = "/";
   private static final String DIRECT_COMMAND_PREFIX = "/";
   private static final String OWNER_REVOKED_ERROR_TRACE_CHANNEL = "module";
   private static final String OWNER_GRANTED_ERROR_TRACE_CHANNEL = "module";
   private static final String SCREEN_TICK_ERROR_TRACE_CHANNEL = "setScreen";
   private static final String DEFERRED_SWITCH_ERROR_TRACE_CHANNEL = "control";
   private static final String PRIMARY_REJOIN_MESSAGE = "§c[Bot] Вернуться на него можно только перезайдя на сервер";
   private static final String PRIMARY_NOT_SAVED_MESSAGE = "§7[Bot] Чтобы он остался в списке и после обрыва — добавь его в боты как обычный аккаунт (он хранится только в памяти, пока играешь им)";
   private static final String OWNER_CLEANUP_ERROR_TRACE_CHANNEL = "module";
   private static final String DEFAULT_CAPTCHA_MODULE = "AutoCaptcha";
   private static final String BUSY_AUTOBUY_MODULE = "AutoBuy";
   private static final String BUSY_AUTOSELL_MODULE = "AutoSell";
   private static final String BUSY_AUTOSETUP_MODULE = "AutoSetup";
   private static final String BUSY_XRAY_MODULE = "XrayBaritone";
   private static final String BUSY_AUTOBREWING_MODULE = "AutoBrewing";
   private static final String BUSY_POTION_MODULE = "PotionCombiner";

   public static void configureSmoothLook() {
      try {
         Settings settings = BaritoneAPI.getSettings();
         settings.smoothLook.value = true;
         if (settings.smoothLookSpeed.value <= 0.0 || settings.smoothLookSpeed.value >= 1.0) {
            settings.smoothLookSpeed.value = DEFAULT_SMOOTH_LOOK_SPEED;
         }
      } catch (Throwable ignoredSmoothLookFailure) {
      }
   }

   public String getModuleConfigurationIssue(BotSession session, Module module) {
      if (session == null) {
         return null;
      }

      if (this.sessions.size() <= 1) {
         return null;
      }

      sg.BotAccountConfig accountConfig = sg.BotConfigStore.getInstance().find(session.getNickname());
      if (accountConfig == null) {
         return null;
      }

      return switch (module.getName()) {
         case XRAY_MODULE_NAME -> accountConfig.hasDistinctAnarchies() ? null : DISTINCT_XRAY_ANARCHIES_MESSAGE;
         case MINE_MODULE_NAME -> accountConfig.hasDistinctMineAnarchies() ? null : DISTINCT_MINE_ANARCHIES_MESSAGE;
         case LOOTER_MODULE_NAME -> accountConfig.hasDistinctLooterAnarchies() ? null : DISTINCT_LOOTER_ANARCHIES_MESSAGE;
         default -> null;
      };
   }

   private void revokeSessionModules(BotSession session) {
      if (!session.getOwnedModules().isEmpty()) {
         List<String> moduleNames = new ArrayList<>(session.getOwnedModules());
         session.getOwnedModules().clear();

         for (String moduleName : moduleNames) {
            Module module = this.findModule(moduleName);
            if (module != null) {
               sg.ClientTraceLog.log(MODULE_REVOKE_TRACE_CHANNEL, moduleName + " снят вместе с " + session.getNickname());
               if (module.isEnabled()) {
                  this.runInSessionContext(session, () -> {
                     try {
                        module.onOwnerRevoked();
                     } catch (Throwable revokeFailure) {
                        sg.ClientTraceLog.log(OWNER_CLEANUP_ERROR_TRACE_CHANNEL, moduleName + ": onOwnerRevoked упал: " + revokeFailure);
                     }
                  });
               }

               this.synchronizeModuleEnabled(module);
            }
         }
      }
   }

   public boolean toggleSessionModule(BotSession session, Module module) {
      String moduleName = module.getName();
      if (!session.ownsModule(moduleName)) {
         String configurationIssue = this.getModuleConfigurationIssue(session, module);
         if (configurationIssue != null) {
            ClientChat.send("§c[Bot] " + session.getNickname() + " · " + moduleName + ": " + configurationIssue);
            return false;
         }
      }

      boolean granted;
      if (session.ownsModule(moduleName)) {
         session.releaseModule(moduleName);
         granted = false;
      } else {
         session.claimModule(moduleName);
         granted = true;
      }

      sg.ClientTraceLog.log(MODULE_TOGGLE_TRACE_CHANNEL, moduleName + (granted ? OWNER_GRANTED_TRACE_SUFFIX : OWNER_REVOKED_TRACE_SUFFIX) + session.getNickname() + " (по " + describeCaller() + ")");
      boolean wasEnabled = module.isEnabled();
      this.runInSessionContext(session, () -> {
         if (!granted && wasEnabled) {
            try {
               module.onOwnerRevoked();
            } catch (Throwable revokeFailure) {
               sg.ClientTraceLog.log(OWNER_REVOKED_ERROR_TRACE_CHANNEL, moduleName + ": onOwnerRevoked упал: " + revokeFailure);
            }
         }

         this.synchronizeModuleEnabled(module);
         if (granted && wasEnabled && module.isEnabled()) {
            try {
               module.onOwnerGranted();
            } catch (Throwable grantFailure) {
               sg.ClientTraceLog.log(OWNER_GRANTED_ERROR_TRACE_CHANNEL, moduleName + ": onOwnerGranted упал: " + grantFailure);
            }
         }
      });
      return granted;
   }

   public void queueChatForAllSessions(String text) {
      if (text != null && !text.isBlank()) {
         long nowMillis = System.currentTimeMillis();
         int recipientCount = 0;
         synchronized (this.pendingChats) {
            for (BotSession session : this.sessions) {
               if (session.getPlayer() != null) {
                  this.pendingChats
                     .add(
                        new BotSessionManager.PendingChat(
                           session, text, nowMillis + (long)(Math.random() * BROADCAST_CHAT_JITTER_MILLIS)
                        )
                     );
                  recipientCount++;
               }
            }
         }

         ClientChat.send(recipientCount == 0 ? NO_CHAT_RECIPIENT_MESSAGE : "§7[Bot] Отправят " + recipientCount + " акк.: §f" + text);
      }
   }

   public void clearContextWorld() {
      BotSession session = this.contextSession;
      if (session != null) {
         session.setLevel((ClientLevel)null);
         session.setPlayer((LocalPlayer)null);
         session.setGameMode((MultiPlayerGameMode)null);
         session.setCameraEntity((Entity)null);
         Minecraft.getInstance().screen = null;
         this.contextLevel = null;
      }
   }

   public boolean isContextSwapped() {
      return this.contextDepth > 0;
   }

   public boolean startSession(sg.BotAccountConfig accountConfig) {
      Minecraft minecraft = Minecraft.getInstance();
      ServerData server = minecraft.getCurrentServer();
      if (server == null) {
         ClientChat.send(NO_SERVER_MESSAGE);
         return false;
      } else if (this.ensureControlledSession() == null) {
         ClientChat.send(PRIMARY_SESSION_NOT_READY_MESSAGE);
         return false;
      } else if (this.findSession(accountConfig.nickname) != null) {
         ClientChat.send("§c[Bot] " + accountConfig.nickname + " уже запущен");
         return false;
      } else {
         BotSession session = new BotSession(accountConfig.nickname, accountConfig.password);
         session.setGui(new Gui(minecraft));
         session.setBaritone(((BaritoneProvider)BaritoneAPI.getProvider()).createForSession(session));
         session.setControlSwitchPending(true);
         this.sessions.add(session);
         this.grantDefaultModules(session);
         this.onSessionsChanged();
         session.connect(server.ip);
         ClientChat.send("§a[Bot] " + accountConfig.nickname + " подключается, сейчас пересажу...");
         return true;
      }
   }

   private void setEnabledInternally(Module module, boolean enabled) {
      if (module.isEnabled() != enabled) {
         this.moduleChangeDepth++;

         try {
            module.setEnabled(enabled);
         } finally {
            this.moduleChangeDepth--;
         }
      }
   }

   public void runInSessionContext(BotSession session, Runnable action) {
      if (session != null && session != this.controlledSession) {
         BotSessionManager.Snapshot snapshot = this.enterSessionContext(session);

         try {
            action.run();
         } finally {
            this.restoreSessionContext(snapshot);
         }
      } else {
         action.run();
      }
   }

   public BotSession findSessionForBaritone(IBaritone baritone) {
      if (baritone == null) {
         return null;
      }

      for (BotSession session : this.sessions) {
         if (session.getBaritone() == baritone) {
            return session;
         }
      }

      return null;
   }

   public boolean isModuleOwnedByCurrentSession(Module module) {
      if (!module.isEnabled()) {
         return false;
      } else {
         return this.getCurrentOwnerKey() instanceof BotSession session
            ? session.ownsModule(module.getName())
            : true;
      }
   }

   public BotSession getPrimaryAccountSession() {
      for (BotSession session : this.sessions) {
         if (session.isPrimaryAccount()) {
            return session;
         }
      }

      return null;
   }

   public int[] getModuleOwnerOrdinal(String moduleName) {
      boolean globalOwner = this.globalModuleNames.contains(moduleName);
      int totalOwners = (globalOwner ? 1 : 0) + this.countModuleOwners(moduleName);
      if (totalOwners < 1) {
         totalOwners = 1;
      }

      int ownerOrdinal = 0;
      if (this.getCurrentOwnerKey() instanceof BotSession session && session.ownsModule(moduleName)) {
         ownerOrdinal = globalOwner ? 1 : 0;

         for (BotSession otherSession : this.sessions) {
            if (otherSession == session) {
               break;
            }

            if (otherSession.ownsModule(moduleName)) {
               ownerOrdinal++;
            }
         }
      }

      if (ownerOrdinal >= totalOwners) {
         ownerOrdinal = totalOwners - 1;
      }

      return new int[]{ownerOrdinal, totalOwners};
   }

   public void toggleSessionModuleFromMenu(BotSession session, Module module) {
      String moduleName = module.getName();
      if (session.isPrimaryAccount() && !session.ownsModule(moduleName) && this.globalModuleNames.contains(moduleName)) {
         this.globalModuleNames.remove(moduleName);
         this.synchronizeModuleEnabled(module);
      } else {
         this.toggleSessionModule(session, module);
      }
   }

   public static boolean hasServerResourcePack() {
      for (String packId : Minecraft.getInstance().getResourcePackRepository().getSelectedIds()) {
         if (packId.startsWith(SERVER_PACK_PREFIX)) {
            return true;
         }
      }

      return false;
   }

   private void tickSessionScreen(BotSession session) {
      if (session.getRawScreen() != null) {
         this.runInSessionContext(
            session,
            () -> {
               Screen screen = Minecraft.getInstance().screen;
               if (screen != null) {
                  try {
                     screen.tick();
                  } catch (Throwable tickFailure) {
                     sg.ClientTraceLog.log(
                        SCREEN_TICK_ERROR_TRACE_CHANNEL,
                        session.getNickname()
                           + ": tick экрана "
                           + screen.getClass().getSimpleName()
                           + " упал: "
                           + tickFailure
                     );
                  }
               }
            }
         );
      }
   }

   private void applyControlSwitch(BotSession session) {
      Minecraft minecraft = Minecraft.getInstance();
      BotSession previousSession = this.controlledSession;
      if (previousSession != null) {
         previousSession.setLevel(minecraft.level);
         previousSession.setPlayer(minecraft.player);
         previousSession.setGameMode(minecraft.gameMode);
         previousSession.setCameraEntity(minecraft.cameraEntity);
         previousSession.setScreen(minecraft.screen);
         previousSession.setHub(BossHealthOverlay.isHub);
         previousSession.setTimedBossBarVisible(BossHealthOverlay.prova);
         previousSession.setBossText(BossHealthOverlay.bossText);
         previousSession.setControlled(false);
      }

      ClientLevel level = session.getRawLevel();
      LocalPlayer player = session.getRawPlayer();
      MultiPlayerGameMode gameMode = session.getRawGameMode();
      Screen screen = session.getRawScreen();
      this.controlledSession = session;
      session.setControlled(true);
      this.selectedSession = null;
      minecraft.level = level;
      minecraft.player = player;
      minecraft.gameMode = gameMode;
      minecraft.cameraEntity = player;
      minecraft.user = session.getUser();
      if (session.getGui() != null) {
         minecraft.gui = session.getGui();
      }

      minecraft.britvaSwapLevel(session.getLevel());
      minecraft.britvaSwapScreen(screen);
      BossHealthOverlay.isHub = session.isRawHub();
      BossHealthOverlay.prova = session.isTimedBossBarVisible();
      BossHealthOverlay.bossText = session.getBossText();
      if (previousSession != null) {
         previousSession.sendClientInformation();
      }

      session.sendClientInformation();
      sg.ClientTraceLog.log(
         CONTROL_SWITCH_TRACE_CHANNEL,
         "управление передано: "
            + (previousSession == null ? NO_PREVIOUS_SESSION_TEXT : previousSession.getNickname())
            + " -> "
            + session.getNickname()
            + " экран="
            + (screen == null ? NO_SCREEN_TEXT : screen.getTitle().getString())
            + " хаб="
            + BossHealthOverlay.isHub
      );
      ClientChat.send("§a[Bot] Управление: " + session.getNickname());
   }

   private void sendPositionKeepalive(BotSession session, long nowMillis) {
      LocalPlayer player = session.getPlayer();
      session.getConnection()
         .send(
            new ServerboundMovePlayerPacket.PosRot(
               player.getX(),
               player.getY(),
               player.getZ(),
               player.getYRot(),
               player.getXRot(),
               player.onGround(),
               false
            )
         );
      session.setLastMovementPacketAt(nowMillis);
   }

   public int countModuleOwners(String moduleName) {
      int ownerCount = 0;

      for (BotSession session : this.sessions) {
         if (session.ownsModule(moduleName)) {
            ownerCount++;
         }
      }

      return ownerCount;
   }

   public BotSession findSessionForPlayer(LocalPlayer player) {
      if (player == null) {
         return null;
      }

      for (BotSession session : this.sessions) {
         if (session.getPlayer() == player) {
            return session;
         }
      }

      return null;
   }

   private void logSessionMovement(BotSession session) {
      if (sg.ClientTraceLog.isEnabled()) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - session.getLastTickTraceAt() >= MOVEMENT_LOG_INTERVAL_MILLIS) {
            session.setLastTickTraceAt(nowMillis);
            LocalPlayer player = session.getPlayer();
            double deltaX = player.getX() - session.getLastTracedX();
            double deltaZ = player.getZ() - session.getLastTracedZ();
            session.setLastTracedX(player.getX());
            session.setLastTracedZ(player.getZ());
            Input input = player.input.keyPresses;
            IBaritone baritone = session.getBaritone();
            Vec3 velocity = player.getDeltaMovement();
            String pathRotationText = "";

            try {
               if (baritone != null && baritone.getLookBehavior() instanceof LookBehavior lookBehavior) {
                  Optional<Rotation> effectiveRotation = lookBehavior.getEffectiveRotation();
                  if (effectiveRotation != null && effectiveRotation.isPresent()) {
                     pathRotationText = String.format(
                        Locale.ROOT, PATH_ROTATION_FORMAT, effectiveRotation.get().getYaw(), effectiveRotation.get().getPitch()
                     );
                  }
               }
            } catch (Throwable ignoredRotationLookupFailure) {
            }

            sg.ClientTraceLog.log(
               MOVEMENT_TRACE_CHANNEL,
               session.getNickname()
                  + (session == this.controlledSession ? CONTROLLED_TRACE_SUFFIX : BACKGROUND_TRACE_SUFFIX)
                  + " хп="
                  + String.format(HEALTH_FORMAT, player.getHealth(), player.getAbsorptionAmount())
                  + " воздух="
                  + player.getAirSupply()
                  + " поз="
                  + String.format(POSITION_FORMAT, player.getX(), player.getY(), player.getZ())
                  + " смещение="
                  + String.format(
                     DISPLACEMENT_FORMAT, Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
                  )
                  + " тиков="
                  + session.takeTickCount()
                  + " телепортов="
                  + session.takeTeleportCount()
                  + " скорость="
                  + String.format(
                     SPEED_FORMAT,
                     Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z)
                  )
                  + " земля="
                  + player.onGround()
                  + " загружен="
                  + player.hasClientLoaded()
                  + " ввод="
                  + player.input.getClass().getSimpleName()
                  + " вперёд="
                  + input.forward()
                  + " прыжок="
                  + input.jump()
                  + " шифт="
                  + input.shift()
                  + " путь="
                  + (baritone != null && baritone.getPathingBehavior().isPathing())
                  + String.format(Locale.ROOT, PLAYER_ROTATION_FORMAT, player.getYRot(), player.getXRot())
                  + pathRotationText
                  + this.describeObservedRotation(session)
            );
         }
      }
   }

   private static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   public String getCachedAnarchy(Level level) {
      if (level == null) {
         return "";
      }

      long nowMillis = System.currentTimeMillis();
      BotSessionManager.AnarchyStamp cached = this.anarchyCache.get(level);
      if (cached != null && nowMillis - cached.at() < ANARCHY_CACHE_MILLIS) {
         return cached.value();
      }

      String anarchy = readAnarchy(level);
      this.anarchyCache.put(level, new BotSessionManager.AnarchyStamp(anarchy, nowMillis));
      return anarchy;
   }

   public String describeBlockDifferences(List<BlockPos> positions) {
      try {
         if (!(this.getCurrentOwnerKey() instanceof BotSession currentSession)) {
            return "";
         }

         ClientLevel currentLevel = currentSession.getLevel();
         if (currentLevel == null || positions == null || positions.isEmpty()) {
            return "";
         }

         for (BotSession otherSession : this.sessions) {
            if (otherSession != currentSession) {
               ClientLevel otherLevel = otherSession.getLevel();
               if (otherLevel != null && otherLevel.dimension().equals(currentLevel.dimension())) {
                  String currentAnarchy = readAnarchy(currentLevel);
                  String otherAnarchy = readAnarchy(otherLevel);
                  if (!currentAnarchy.isEmpty()
                     && !otherAnarchy.isEmpty()
                     && !currentAnarchy.equals(otherAnarchy)) {
                     return " сверка невозможна: разные анархии (я=" + currentAnarchy + " он=" + otherAnarchy + ")";
                  }

                  LocalPlayer currentPlayer = currentSession.getPlayer();
                  LocalPlayer otherPlayer = otherSession.getPlayer();
                  if (currentPlayer != null && otherPlayer != null) {
                     double distance = Math.sqrt(currentPlayer.distanceToSqr(otherPlayer));
                     if (distance > OBSERVER_RELIABLE_DISTANCE) {
                        return String.format(Locale.ROOT, OBSERVER_DISTANCE_FORMAT, distance);
                     }

                     StringBuilder differences = new StringBuilder();
                     int comparedCount = 0;
                     int differenceCount = 0;
                     int unloadedCount = 0;

                     for (BlockPos position : positions) {
                        if (position != null) {
                           if (!otherLevel.hasChunkAt(position)) {
                              unloadedCount++;
                           } else {
                              Block currentBlock = currentLevel.getBlockState(position).getBlock();
                              Block otherBlock = otherLevel.getBlockState(position).getBlock();
                              comparedCount++;
                              if (currentBlock != otherBlock) {
                                 differenceCount++;
                                 differences.append(' ')
                                    .append(position.toShortString())
                                    .append(CURRENT_BLOCK_LABEL)
                                    .append(shortBlockName(currentBlock))
                                    .append(OTHER_BLOCK_LABEL)
                                    .append(shortBlockName(otherBlock));
                              }
                           }
                        }
                     }

                     if (comparedCount == 0) {
                        return " сверка(" + otherSession.getNickname() + ")=чанков нет";
                     }

                     if (differenceCount == 0) {
                        return " сверка("
                           + otherSession.getNickname()
                           + ")=совпало "
                           + comparedCount
                           + (unloadedCount > 0 ? " (без чанка " + unloadedCount + ")" : "");
                     }

                     return " ФАНТОМ?("
                        + otherSession.getNickname()
                        + ", "
                        + differenceCount
                        + " из "
                        + comparedCount
                        + ", он в "
                        + Math.round(distance)
                        + " бл.):"
                        + differences;
                  }
               }
            }
         }
      } catch (Throwable ignoredBlockComparisonFailure) {
      }

      return "";
   }

   public List<BotSession> getSessions() {
      return this.sessions;
   }

   private void grantDefaultModules(BotSession session) {
      for (Module module : BritvaClient.getInstance().getModules().getModules()) {
         for (String defaultModuleName : defaultModuleNames) {
            if (module.getName().equalsIgnoreCase(defaultModuleName)
               && !session.ownsModule(module.getName())) {
               this.toggleSessionModule(session, module);
            }
         }
      }
   }

   private static String describeCaller() {
      try {
         for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            String className = frame.getClassName();
            if (!className.startsWith(CALLER_JAVA_PREFIX) && !className.endsWith(CALLER_BOT_MANAGER_SUFFIX)) {
               int lastDot = className.lastIndexOf(46);
               return (lastDot < 0 ? className : className.substring(lastDot + 1))
                  + "."
                  + frame.getMethodName()
                  + ":"
                  + frame.getLineNumber();
            }
         }
      } catch (Throwable ignoredCallerLookupFailure) {
      }

      return UNKNOWN_CALLER_TEXT;
   }

   public boolean isActiveAccountName(String accountName) {
      if (accountName != null && !accountName.isEmpty()) {
         for (BotSession session : this.sessions) {
            if (accountName.equalsIgnoreCase(session.getNickname())) {
               return true;
            }
         }

         Minecraft minecraft = Minecraft.getInstance();
         return minecraft.getUser() != null && accountName.equalsIgnoreCase(minecraft.getUser().getName());
      } else {
         return false;
      }
   }

   public void dispatchReceivedPacket(Connection connection, Packet<?> packet) {
      if (!this.sessions.isEmpty()) {
         BotSession session = this.sessionsByConnection.get(connection);
         if (session != null && !session.getOwnedModules().isEmpty()) {
            Minecraft.getInstance()
               .execute(
                  () -> this.runInSessionContext(
                     session,
                     () -> BritvaClient.getInstance().getEventBus().post(new EventPacket(EventPacket.PacketAction.RECEIVE, packet))
                  )
               );
         }
      }
   }

   public void executeInCurrentSessionContext(Runnable action) {
      Object owner = this.getCurrentOwnerKey();
      Minecraft minecraft = Minecraft.getInstance();
      Runnable contextAction = owner instanceof BotSession session && session != this.controlledSession
         ? () -> this.runInSessionContext(session, action)
         : action;
      if (minecraft.isSameThread()) {
         contextAction.run();
      } else {
         minecraft.execute(contextAction);
      }
   }

   public void onSessionDisconnected(BotSession session, String reason) {
      sg.ClientConsoleLog.warn(DISCONNECT_LOG_CHANNEL, session.getNickname() + " disconnected: " + reason);
      Minecraft.getInstance().execute(() -> {
         ClientChat.send("§c[Bot] " + session.getNickname() + " отключился: " + reason);
         if (session != this.controlledSession) {
            this.scheduleReconnect(session, reason);
            this.revokeSessionModules(session);
            session.stop();
            this.sessions.remove(session);
            if (this.selectedSession == session) {
               this.selectedSession = null;
            }
         }
      });
   }

   public BotSessionManager.Snapshot enterPacketListenerContext(PacketListener listener) {
      if (this.sessionsByConnection.isEmpty()) {
         return null;
      }

      BotSession session = this.findSessionForListener(listener);
      return session != null && session != this.controlledSession ? this.enterSessionContext(session) : null;
   }

   public boolean hasConnectedSession() {
      for (BotSession session : this.sessions) {
         Connection connection = session.getConnection();
         if (connection != null && connection.isConnected()) {
            return true;
         }
      }

      return false;
   }

   public Gui getForegroundGui() {
      Gui gui = this.foregroundGui;
      return this.contextDepth > 0 && gui != null ? gui : Minecraft.getInstance().gui;
   }

   private String describeObservedRotation(BotSession session) {
      try {
         LocalPlayer player = session.getPlayer();
         if (player == null) {
            return PLAYER_NOT_READY_VISIBILITY_TEXT;
         }

         for (BotSession otherSession : this.sessions) {
            if (otherSession != session) {
               ClientLevel otherLevel = otherSession.getLevel();
               if (otherLevel != null) {
                  Player observedPlayer = otherLevel.getPlayerByUUID(player.getUUID());
                  if (observedPlayer != null && observedPlayer != player) {
                     return String.format(
                        Locale.ROOT,
                        VISIBLE_PLAYER_ROTATION_FORMAT,
                        otherSession.getNickname(),
                        observedPlayer.getYRot(),
                        observedPlayer.getXRot(),
                        observedPlayer.getYHeadRot()
                     );
                  }
               }
            }
         }
      } catch (Throwable ignoredObserverLookupFailure) {
      }

      return PLAYER_NOT_VISIBLE_TEXT;
   }

   public void registerConnection(Connection connection, BotSession session) {
      this.sessionsByConnection.put(connection, session);
   }

   public void setCurrentSessionModuleEnabled(Module module, boolean enabled) {
      if (this.getCurrentOwnerKey() instanceof BotSession session) {
         if (session.ownsModule(module.getName()) != enabled) {
            this.toggleSessionModule(session, module);
         }
      } else {
         this.setEnabledInternally(module, enabled);
      }
   }

   private Module findModule(String moduleName) {
      for (Module module : Modules.getInstance().getModules()) {
         if (module.getName().equalsIgnoreCase(moduleName)) {
            return module;
         }
      }

      return null;
   }

   private BotSession findSessionForListener(PacketListener listener) {
      return listener instanceof ClientCommonPacketListenerImpl commonListener
         ? this.sessionsByConnection.get(commonListener.britvaConnection())
         : null;
   }

   public boolean isControlledSessionLite() {
      return this.controlledSession != null && this.controlledSession.isLiteMode();
   }

   private void scheduleReconnect(BotSession session, String reason) {
      if (!session.isPrimaryAccount()) {
         if (!sg.AutoRejoinController.isRetryableDisconnect(reason)) {
            sg.ClientTraceLog.log(NONRETRYABLE_TRACE_CHANNEL, session.getNickname() + " отключён (" + reason + ") — это не сетевой обрыв, не переподключаю");
            ClientChat.send("§c[Bot] " + session.getNickname() + " не переподключаю: " + reason);
         } else {
            String accountName = session.getNickname();
            sg.BotAccountConfig accountConfig = sg.BotConfigStore.getInstance().find(accountName);
            if (accountConfig == null) {
               sg.ClientTraceLog.log(MISSING_RECONNECT_CONFIG_TRACE_CHANNEL, accountName + " вылетел, но его нет в конфиге — переподключать нечем");
            } else {
               sg.ClientTraceLog.log(RECONNECT_SCHEDULE_TRACE_CHANNEL, accountName + " вылетел (" + reason + "), переподключаю через 3000 мс");
               ClientChat.send("§7[Bot] " + accountName + " переподключается через 3 с");
               this.reconnectTimesByName.put(accountName, System.currentTimeMillis() + RECONNECT_DELAY_MILLIS);
            }
         }
      }
   }

   public void recordManualModuleToggle(Module module, boolean enabled) {
      if (this.moduleChangeDepth <= 0) {
         String moduleName = module.getName();
         String callerChain = describeCallerChain();
         BotSession session = this.getCurrentOwnerKey() instanceof BotSession ownerSession
            ? ownerSession
            : this.controlledSession;
         if (module.isSessionScoped() && session != null) {
            if (enabled) {
               session.claimModule(moduleName);
            } else {
               session.releaseModule(moduleName);
            }

            this.globalModuleNames.remove(moduleName);
            sg.ClientTraceLog.log(
               MANUAL_SCOPED_MODULE_TRACE_CHANNEL,
               moduleName
                  + (enabled ? SCOPED_ENABLED_SUFFIX : SCOPED_DISABLED_SUFFIX)
                  + " вручную (закреплён за "
                  + session.getNickname()
                  + "), позвал: "
                  + callerChain
            );
         } else {
            if (enabled) {
               this.globalModuleNames.add(moduleName);
            } else {
               this.globalModuleNames.remove(moduleName);
            }

            sg.ClientTraceLog.log(
               MANUAL_GLOBAL_MODULE_TRACE_CHANNEL, moduleName + (enabled ? GLOBAL_ENABLED_SUFFIX : GLOBAL_DISABLED_SUFFIX) + " вручную (общий флаг), позвал: " + callerChain
            );
         }
      }
   }

   private static float wrapYaw(float yaw) {
      yaw %= YAW_WRAP_MODULUS;
      if (yaw >= YAW_WRAP_UPPER_THRESHOLD) {
         yaw -= YAW_WRAP_UPPER_OFFSET;
      }

      if (yaw < YAW_WRAP_LOWER_THRESHOLD) {
         yaw += YAW_WRAP_LOWER_OFFSET;
      }

      return yaw;
   }

   public boolean shouldDispatchListener(Object listener) {
      if (listener instanceof sg.SessionBoundListener sessionListener) {
         return sessionListener.getSessionKey() == this.getCurrentOwnerKey();
      } else {
         if (this.sessions.size() <= 1) {
            return true;
         }

         if (listener instanceof Module module) {
            if (module.isGlobalEventListener()) {
               return true;
            }

            String moduleName = module.getName();
            if (this.getCurrentOwnerKey() instanceof BotSession session) {
               if (session != this.controlledSession) {
                  return session.ownsModule(moduleName);
               }

               if (session.ownsModule(moduleName)) {
                  return !this.isBackgroundSessionContext();
               }
            }

            if (!this.globalModuleNames.contains(moduleName) && this.countModuleOwners(moduleName) == 0) {
               if (module.isSessionScoped()) {
                  return false;
               }

               this.globalModuleNames.add(moduleName);
            }

            return !this.isBackgroundSessionContext() && this.globalModuleNames.contains(moduleName);
         } else {
            return true;
         }
      }
   }

   public boolean isKnownAccountName(String accountName) {
      if (accountName == null || accountName.isEmpty()) {
         return false;
      }

      if (this.findSession(accountName) != null) {
         return true;
      }

      for (sg.BotAccountConfig accountConfig : sg.BotConfigStore.getInstance().getAccounts()) {
         if (accountName.equalsIgnoreCase(accountConfig.nickname)) {
            return true;
         }
      }

      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.getUser() != null && accountName.equalsIgnoreCase(minecraft.getUser().getName());
   }

   public void setContextLevel(ClientLevel level) {
      this.contextLevel = level;
   }

   private boolean isSessionReady(BotSession session) {
      return session.getPlayer() != null
         && session.getLevel() != null
         && session.getGameMode() != null;
   }

   public void toggleControlledSessionModule(Module module) {
      String moduleName = module.getName();
      if (this.controlledSession != null && this.controlledSession.ownsModule(moduleName)) {
         this.toggleSessionModule(this.controlledSession, module);
         ClientChat.send("§7[Bot] " + moduleName + " §cснят§7 с " + this.controlledSession.getNickname());
      } else if (this.globalModuleNames.contains(moduleName)) {
         this.globalModuleNames.remove(moduleName);
         this.synchronizeModuleEnabled(module);
         int otherOwners = this.countModuleOwners(moduleName);
         ClientChat.send(
            "§7[Bot] "
               + moduleName
               + " §cвыключен §7на твоём аккаунте"
               + (otherOwners > 0 ? "; ботов с ним: " + otherOwners : "")
         );
      } else if (module.isSessionScoped() && this.controlledSession != null) {
         boolean granted = this.toggleSessionModule(this.controlledSession, module);
         if (BritvaClient.betaAccess) {
            ClientChat.send(
               "§7[Bot] " + moduleName + (granted ? OWNER_GRANTED_CHAT_SUFFIX : OWNER_REVOKED_CHAT_SUFFIX) + "§7" + this.controlledSession.getNickname() + " §8(закреплён за аккаунтом)"
            );
         }
      } else {
         this.globalModuleNames.add(moduleName);
         this.synchronizeModuleEnabled(module);
         if (this.sessions.size() > 1) {
            int otherOwners = this.countModuleOwners(moduleName);
            ClientChat.send(
               "§7[Bot] "
                  + moduleName
                  + " §aвключён §7на твоём аккаунте"
                  + (otherOwners > 0 ? "; ботов с ним: " + otherOwners : "")
            );
         }
      }
   }

   public void stopSession(BotSession session) {
      if (session != null) {
         if (session.isPrimaryAccount()) {
            ClientChat.send(CANNOT_STOP_PRIMARY_MESSAGE);
         } else if (session == this.controlledSession && !this.switchControlTo(this.getPrimaryAccountSession())) {
            ClientChat.send(CANNOT_RETURN_PRIMARY_MESSAGE);
         } else {
            if (session.getBaritone() != null) {
               BaritoneAPI.getProvider().destroyBaritone(session.getBaritone());
               session.setBaritone(null);
            }

            this.revokeSessionModules(session);
            session.stop();
            this.sessions.remove(session);
            if (this.selectedSession == session) {
               this.selectedSession = null;
            }

            ClientChat.send("§7[Bot] " + session.getNickname() + " отключён");
         }
      }
   }

   private boolean isSessionBusy(BotSession session) {
      IBaritone baritone = session.getBaritone();
      if (baritone == null
         || !baritone.getPathingBehavior().isPathing()
            && !baritone.getPathingBehavior().hasPath()
            && !baritone.getCustomGoalProcess().isActive()) {
         for (String busyModuleName : busyModuleNames) {
            if (session.ownsModule(busyModuleName)) {
               Module module = BritvaClient.getInstance()
                  .getModules()
                  .getModules()
                  .stream()
                  .filter(candidateModule -> candidateModule.getName().equalsIgnoreCase(busyModuleName))
                  .findFirst()
                  .orElse(null);
               if (module != null && module.isEnabled()) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean hasPrimaryUserChanged(BotSession session) {
      if (session != null && session.isPrimaryAccount()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.getUser() == null) {
            return false;
         }

         String currentUserName = minecraft.getUser().getName();
         return currentUserName != null && !currentUserName.equals(session.getNickname());
      } else {
         return false;
      }
   }

   public List<double[]> getCurrentSessionMovementTrail(long nowMillis) {
      BotSession session = this.getCurrentOwnerKey() instanceof BotSession ownerSession ? ownerSession : this.controlledSession;
      return session == null ? List.of() : session.recentPositions(nowMillis);
   }

   public Object getCurrentOwnerKey() {
      BotSession networkSession = this.networkSessionContext.get();
      if (networkSession != null) {
         return networkSession;
      } else if (!Minecraft.getInstance().isSameThread()) {
         return defaultOwnerKey;
      } else if (this.contextDepth > 0 && this.contextSession != null) {
         return this.contextSession;
      } else {
         return this.controlledSession != null ? this.controlledSession : defaultOwnerKey;
      }
   }

   public void tickSessionWorlds() {
      if (!this.sessions.isEmpty()) {
         if (this.controlledSession != null && this.isSessionReady(this.controlledSession)) {
            this.controlledSession.incrementTickCount();
            this.logSessionMovement(this.controlledSession);
            Gui gui = this.controlledSession.getGui() != null ? this.controlledSession.getGui() : Minecraft.getInstance().gui;
            if (gui != null) {
               gui.getBossOverlay().britvaUpdateState();
            }
         }

         for (BotSession session : new ArrayList<>(this.sessions)) {
            if (session != this.controlledSession) {
               if (!this.isSessionReady(session)) {
                  this.logSkippedSessionTick(
                     session,
                     "мир="
                        + (session.getLevel() != null)
                        + " игрок="
                        + (session.getPlayer() != null)
                        + " gameMode="
                        + (session.getGameMode() != null)
                  );
               } else {
                  session.incrementTickCount();
                  this.tickIdleLook(session);
                  this.runInSessionContext(
                     session,
                     () -> {
                        try {
                           ClientLevel level = session.getLevel();
                           LocalPlayer player = session.getPlayer();
                           if (level != null) {
                              level.tick(() -> true);
                              level.tickEntities();
                           }

                           if (player != null
                              && !player.isPassenger()
                              && (level == null || !level.isTickingEntity(player))) {
                              if (level != null) {
                                 level.tickNonPassenger(player);
                              } else {
                                 player.tick();
                              }
                           }

                           if (session.getGui() != null) {
                              session.getGui().getBossOverlay().britvaUpdateState();
                           }

                           IBaritone baritone = session.getBaritone();
                           if (baritone != null) {
                              baritone.getGameEventHandler().onPlayerUpdate(new PlayerUpdateEvent(EventState.POST));
                           }

                           ClientPacketListener packetListener = session.getRawPacketListener();
                           if (packetListener != null) {
                              packetListener.send(ServerboundClientTickEndPacket.INSTANCE);
                           }
                        } catch (Exception tickFailure) {
                           sg.ClientConsoleLog.error("bot " + session.getNickname() + " tick: " + tickFailure);
                        }
                     }
                  );
                  this.logSessionMovement(session);
               }
            }
         }
      }
   }

   public BotSession getControlledSession() {
      return this.controlledSession;
   }

   public void revokeCurrentModule(Module module) {
      if (this.getCurrentOwnerKey() instanceof BotSession session && session.ownsModule(module.getName())) {
         this.toggleSessionModule(session, module);
      } else {
         this.globalModuleNames.remove(module.getName());
         this.synchronizeModuleEnabled(module);
      }
   }

   public long getCurrentSessionTimeSinceJoinMillis() {
      return this.getCurrentOwnerKey() instanceof BotSession session && session.getLastTeleportAt() > 0L
         ? System.currentTimeMillis() - session.getLastTeleportAt()
         : UNKNOWN_JOIN_ELAPSED_MILLIS;
   }

   private boolean isBackgroundSessionContext() {
      return Minecraft.getInstance().isSameThread() && this.contextDepth > 0;
   }

   public void markResourcePackDownloadStarted() {
      this.resourcePackDownloadStartedMillis = System.currentTimeMillis();
   }

   private void logSkippedSessionTick(BotSession session, String reason) {
      if (sg.ClientTraceLog.isEnabled()) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - session.getLastTickTraceAt() >= SKIPPED_TICK_LOG_INTERVAL_MILLIS) {
            session.setLastTickTraceAt(nowMillis);
            sg.ClientTraceLog.log(SKIPPED_TICK_TRACE_CHANNEL, session.getNickname() + " не тикается: " + reason);
         }
      }
   }

   public BotSession getSelectedSession() {
      return this.selectedSession;
   }

   public static int getTickCount() {
      return tickCount;
   }

   public boolean isModuleActiveForSession(BotSession session, Module module) {
      if (!module.isEnabled()) {
         return false;
      } else {
         return session.ownsModule(module.getName())
            ? true
            : session == this.controlledSession && this.globalModuleNames.contains(module.getName());
      }
   }

   public List<BlockPos> findDifferentBlocks(List<BlockPos> positions) {
      List<BlockPos> differentPositions = new ArrayList<>();

      try {
         if (!(this.getCurrentOwnerKey() instanceof BotSession currentSession)) {
            return differentPositions;
         }

         ClientLevel currentLevel = currentSession.getLevel();
         if (currentLevel == null || positions == null) {
            return differentPositions;
         }

         for (BotSession otherSession : this.sessions) {
            if (otherSession != currentSession) {
               ClientLevel otherLevel = otherSession.getLevel();
               if (otherLevel != null && otherLevel.dimension().equals(currentLevel.dimension())) {
                  String currentAnarchy = readAnarchy(currentLevel);
                  String otherAnarchy = readAnarchy(otherLevel);
                  if (!currentAnarchy.isEmpty()
                     && !otherAnarchy.isEmpty()
                     && !currentAnarchy.equals(otherAnarchy)) {
                     return differentPositions;
                  }

                  for (BlockPos position : positions) {
                     if (position != null
                        && otherLevel.hasChunkAt(position)
                        && currentLevel.getBlockState(position).getBlock()
                           != otherLevel.getBlockState(position).getBlock()) {
                        differentPositions.add(position.immutable());
                     }
                  }

                  return differentPositions;
               }
            }
         }
      } catch (Throwable ignoredBlockComparisonFailure) {
      }

      return differentPositions;
   }

   public void setSelectedSession(BotSession session) {
      this.selectedSession = session;
   }

   public void disconnectAllSessions() {
      for (BotSession session : new ArrayList<>(this.sessions)) {
         session.stop();
      }

      this.sessions.clear();
      this.sessionsByConnection.clear();
      this.controlledSession = null;
      this.selectedSession = null;
      this.contextDepth = 0;
   }

   private boolean isPrimarySessionStale(BotSession session) {
      return this.hasPrimaryUserChanged(session) && !session.isConnected();
   }

   private void tickMissingForegroundWorld() {
      Minecraft minecraft = Minecraft.getInstance();
      long nowMillis = System.currentTimeMillis();
      if (minecraft.level != null) {
         if (this.missingLevelStartedMillis != 0L) {
            sg.ClientTraceLog.log(LEVEL_RECOVERY_TRACE_CHANNEL, "мир вернулся через " + (nowMillis - this.missingLevelStartedMillis) + " мс");
            this.missingLevelStartedMillis = 0L;
         }
      } else {
         if (this.missingLevelStartedMillis == 0L) {
            this.missingLevelStartedMillis = nowMillis;
            sg.ClientTraceLog.log(LEVEL_MISSING_TRACE_CHANNEL, LEVEL_MISSING_MESSAGE);
         }

         if (nowMillis - this.lastMissingLevelLogMillis >= LEVEL_MISSING_LOG_INTERVAL_MILLIS) {
            this.lastMissingLevelLogMillis = nowMillis;
            sg.ClientTraceLog.logTickSummary("мира нет " + (nowMillis - this.missingLevelStartedMillis) + " мс");
         }

         if (this.controlledSession != null) {
            Connection connection = this.controlledSession.getConnection();
            if (connection != null) {
               if (connection.isConnected()) {
                  connection.tick();
                  this.lastHandledDisconnectedConnection = null;
               } else if (this.lastHandledDisconnectedConnection != connection) {
                  this.lastHandledDisconnectedConnection = connection;
                  connection.handleDisconnection();
               }
            }
         }
      }
   }

   private void reattachPrimaryConnection() {
      if (!this.sessions.isEmpty() && this.controlledSession != null) {
         if (!this.controlledSession.isConnected()) {
            ClientPacketListener packetListener = Minecraft.getInstance().getConnection();
            if (packetListener != null) {
               Connection connection = packetListener.britvaConnection();
               if (connection != null && connection.isConnected()) {
                  if (connection != this.controlledSession.getConnection()) {
                     BotSession registeredSession = this.sessionsByConnection.get(connection);
                     if (registeredSession == null || registeredSession == this.controlledSession) {
                        if (this.hasPrimaryUserChanged(this.controlledSession)) {
                           BotSession previousSession = this.controlledSession;
                           sg.ClientTraceLog.log(
                              PRIMARY_RECREATE_TRACE_CHANNEL,
                              "аккаунт сменился: "
                                 + previousSession.getNickname()
                                 + " -> "
                                 + Minecraft.getInstance().getUser().getName()
                                 + " — основная сессия пересоздаётся"
                           );
                           Connection previousConnection = previousSession.getConnection();
                           if (previousConnection != null) {
                              this.unregisterConnection(previousConnection);
                           }

                           if (this.selectedSession == previousSession) {
                              this.selectedSession = null;
                           }

                           this.sessions.remove(previousSession);
                           this.controlledSession = null;
                           if (this.ensureControlledSession() == null) {
                              this.sessions.add(previousSession);
                              this.controlledSession = previousSession;
                           }
                        } else {
                           Connection previousConnection = this.controlledSession.getConnection();
                           if (previousConnection != null) {
                              this.unregisterConnection(previousConnection);
                           }

                           this.controlledSession.setPacketListener(packetListener);
                           this.controlledSession.setConnection(connection);
                           this.registerConnection(connection, this.controlledSession);
                           sg.ClientTraceLog.log(PRIMARY_REATTACH_TRACE_CHANNEL, this.controlledSession.getNickname() + " переподключился — сессия перецеплена");
                           ClientChat.send("§7[Bot] " + this.controlledSession.getNickname() + " переподключился, сессия восстановлена");
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public int getDestroyStage(Player player, BlockPos position) {
      if (player != null && position != null) {
         try {
            return Minecraft.getInstance().levelRenderer.britvaDestroyStage(player.getId(), position);
         } catch (Throwable ignoredDestroyStageFailure) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public BotSession ensureControlledSession() {
      Minecraft minecraft = Minecraft.getInstance();
      boolean initialRegistration = this.controlledSession == null;
      if (this.controlledSession != null) {
         if (!this.isPrimarySessionStale(this.controlledSession)) {
            return this.controlledSession;
         }

         sg.ClientTraceLog.log(
            SESSION_REGISTRATION_TRACE_CHANNEL, "основная сессия " + this.controlledSession.getNickname() + " протухла (сейчас " + minecraft.getUser().getName() + ") — регистрирую заново"
         );
         Connection oldConnection = this.controlledSession.getConnection();
         if (oldConnection != null) {
            this.unregisterConnection(oldConnection);
         }

         if (this.selectedSession == this.controlledSession) {
            this.selectedSession = null;
         }

         this.sessions.remove(this.controlledSession);
         this.controlledSession = null;
      }

      if (minecraft.player != null && minecraft.getConnection() != null) {
         BotSession session = new BotSession(minecraft.getUser().getName(), "");
         session.setPrimaryAccount(true);
         session.setControlled(true);
         session.setLevel(minecraft.level);
         session.setPlayer(minecraft.player);
         session.setGameMode(minecraft.gameMode);
         session.setCameraEntity(minecraft.cameraEntity);
         session.setPacketListener(minecraft.getConnection());
         session.setConnection(minecraft.getConnection().britvaConnection());
         session.setGui(minecraft.gui);
         session.setStoredBooleanValue(true);
         this.registerConnection(session.getConnection(), session);
         this.sessions.add(session);
         this.controlledSession = session;
         if (initialRegistration) {
            this.migrateModuleOwnerState(defaultOwnerKey, session);
         }

         IBaritone primaryBaritone = BaritoneAPI.getProvider().getPrimaryBaritone();
         ((BaritoneProvider)BaritoneAPI.getProvider()).bindPrimary(session);
         session.setBaritone(primaryBaritone);
         this.migrateEnabledScopedModules(session);
         this.onSessionsChanged();
         return session;
      } else {
         return null;
      }
   }

   public void dropSessionInventoryItem(BotSession session, int inventoryIndex) {
      if (session != null) {
         LocalPlayer player = session.getPlayer();
         MultiPlayerGameMode gameMode = session.getGameMode();
         if (player != null && gameMode != null) {
            int menuSlot;
            if (inventoryIndex >= 0 && inventoryIndex <= 8) {
               menuSlot = 36 + inventoryIndex;
            } else if (inventoryIndex <= 35) {
               menuSlot = inventoryIndex;
            } else if (inventoryIndex <= 39) {
               menuSlot = 5 + (39 - inventoryIndex);
            } else {
               if (inventoryIndex != 40) {
                  return;
               }

               menuSlot = 45;
            }

            if (!player.getInventory().getItem(inventoryIndex).isEmpty()) {
               this.runInSessionContext(
                  session,
                  () -> {
                     if (player.containerMenu != player.inventoryMenu) {
                        player.closeContainer();
                     }

                     gameMode.handleInventoryMouseClick(
                        player.inventoryMenu.containerId, menuSlot, 1, ClickType.THROW, player
                     );
                  }
               );
               ClientChat.send("§7[Bot] " + session.getNickname() + " выбросил предмет");
            }
         }
      }
   }

   private BotSessionManager() {
   }

   public void unregisterConnection(Connection connection) {
      this.sessionsByConnection.remove(connection);
   }

   public void recordCurrentSessionTeleport() {
      BotSession session = this.contextDepth > 0 && this.contextSession != null ? this.contextSession : this.controlledSession;
      if (session != null) {
         session.recordTeleport();
      }
   }

   private void migrateModuleOwnerState(Object oldOwner, Object newOwner) {
      if (oldOwner != newOwner) {
         for (Module module : Modules.getInstance().getModules()) {
            try {
               module.migrateSessionState(oldOwner, newOwner);
            } catch (Throwable migrationFailure) {
               sg.ClientTraceLog.log(MODULE_OWNER_MIGRATION_TRACE_CHANNEL, module.getName() + ": migrateOwner упал: " + migrationFailure);
            }
         }
      }
   }

   private BotSessionManager.Snapshot enterSessionContext(BotSession session) {
      Minecraft minecraft = Minecraft.getInstance();
      BotSessionManager.Snapshot snapshot = new BotSessionManager.Snapshot(
         session,
         minecraft.level,
         minecraft.player,
         minecraft.gameMode,
         minecraft.cameraEntity,
         minecraft.gui,
         minecraft.screen,
         this.contextLevel,
         BossHealthOverlay.isHub,
         BossHealthOverlay.prova,
         BossHealthOverlay.bossText
      );
      this.contextLevel = null;
      if (this.contextDepth == 0) {
         this.foregroundLevel = minecraft.level;
         this.foregroundPlayer = minecraft.player;
         this.foregroundGameMode = minecraft.gameMode;
         this.foregroundScreen = minecraft.screen;
         this.foregroundGui = minecraft.gui;
      }

      minecraft.level = session.getLevel();
      minecraft.player = session.getPlayer();
      minecraft.gameMode = session.getGameMode();
      minecraft.cameraEntity = session.getRawCameraEntity();
      if (session.getGui() != null) {
         minecraft.gui = session.getGui();
      }

      minecraft.screen = session.getRawScreen();
      BossHealthOverlay.isHub = session.isRawHub();
      BossHealthOverlay.prova = session.isTimedBossBarVisible();
      BossHealthOverlay.bossText = session.getBossText();
      this.contextSession = session;
      this.contextDepth++;
      return snapshot;
   }

   private static String shortBlockName(Block block) {
      String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
      return path.length() > 14 ? path.substring(0, 14) : path;
   }

   public void recordCurrentSessionMovement(double x, double y, double z, double distance) {
      if (!(distance > MAX_RECORDED_MOVE_DISTANCE)) {
         BotSession session = this.contextDepth > 0 && this.contextSession != null ? this.contextSession : this.controlledSession;
         if (session != null) {
            session.recordPosition(x, y, z);
         }
      }
   }

   public ClientLevel getForegroundLevel() {
      return this.contextDepth > 0 ? this.foregroundLevel : Minecraft.getInstance().level;
   }

   public void runInNetworkSessionContext(Connection connection, Runnable action) {
      BotSession session = this.sessionsByConnection.get(connection);
      if (session == null) {
         action.run();
      } else {
         this.networkSessionContext.set(session);

         try {
            action.run();
         } finally {
            this.networkSessionContext.remove();
         }
      }
   }

   private boolean checkControlSwitchReady(BotSession session) {
      if (session == this.controlledSession) {
         ClientChat.send("§7[Bot] Уже играешь за " + session.getNickname());
         return true;
      }

      if (session.isConnected()
         && session.getPlayer() != null
         && session.getLevel() != null
         && session.getGameMode() != null) {
         return true;
      }

      ClientChat.send("§c[Bot] " + session.getNickname() + " ещё не догрузился");
      logSession(
         session.getNickname(),
         "отказ переключения: соединение="
            + session.isConnected()
            + " мир="
            + (session.getLevel() != null)
            + " игрок="
            + (session.getPlayer() != null)
            + " режим="
            + (session.getGameMode() != null)
      );
      return false;
   }

   public boolean switchControlTo(BotSession session) {
      if (session == null) {
         return false;
      }

      if (!this.checkControlSwitchReady(session)) {
         return false;
      }

      Minecraft.getInstance()
         .execute(
            () -> {
               if (session != this.controlledSession) {
                  if (session.isConnected()
                     && session.getRawPlayer() != null
                     && session.getRawLevel() != null
                     && session.getRawGameMode() != null) {
                     this.applyControlSwitch(session);
                  } else {
                     String readiness = "соединение="
                        + session.isConnected()
                        + " мир="
                        + (session.getRawLevel() != null)
                        + " игрок="
                        + (session.getRawPlayer() != null)
                        + " режим="
                        + (session.getRawGameMode() != null);
                     ClientChat.send("§c[Bot] " + session.getNickname() + " не готов: §7" + readiness);
                     sg.ClientTraceLog.log(DEFERRED_SWITCH_ERROR_TRACE_CHANNEL, "отказ (отложенный) " + session.getNickname() + ": " + readiness);
                  }
               }
            }
         );
      return true;
   }

   public MultiPlayerGameMode getForegroundGameMode() {
      return this.contextDepth > 0 ? this.foregroundGameMode : Minecraft.getInstance().gameMode;
   }

   public void setCurrentBotTemporaryViewDistance(int viewDistance) {
      if (this.getCurrentOwnerKey() instanceof BotSession session) {
         session.setTemporaryViewDistance(viewDistance);
      }
   }

   public void tickReconnects() {
      if (!this.reconnectTimesByName.isEmpty()) {
         long nowMillis = System.currentTimeMillis();

         for (Entry<String, Long> reconnectEntry : new ArrayList<>(this.reconnectTimesByName.entrySet())) {
            if (nowMillis >= reconnectEntry.getValue()) {
               String accountName = reconnectEntry.getKey();
               this.reconnectTimesByName.remove(accountName);
               if (this.findSession(accountName) == null) {
                  if (Minecraft.getInstance().getCurrentServer() == null) {
                     sg.ClientTraceLog.log(RECONNECT_CANCEL_TRACE_CHANNEL, accountName + ": переподключение отменено — мы не на сервере");
                  } else {
                     sg.BotAccountConfig accountConfig = sg.BotConfigStore.getInstance().find(accountName);
                     if (accountConfig != null) {
                        sg.ClientTraceLog.log(RECONNECT_START_TRACE_CHANNEL, accountName + ": поднимаю заново после обрыва");
                        this.startSession(accountConfig);
                     }
                  }
               }
            }
         }
      }
   }

   public boolean isForegroundConnection(Connection connection) {
      if (this.sessionsByConnection.isEmpty()) {
         return true;
      }

      BotSession session = this.sessionsByConnection.get(connection);
      return session == null ? true : session == this.controlledSession;
   }

   private void onSessionsChanged() {
   }

   private void logWaitingSession(BotSession session, long nowMillis) {
      if (sg.ClientTraceLog.isEnabled() && nowMillis - session.getLastConnectionWaitLogAt() >= CONNECTION_WAIT_LOG_INTERVAL_MILLIS) {
         session.setLastConnectionWaitLogAt(nowMillis);
         Connection connection = session.getConnection();
         logSession(
            session.getNickname(),
            "ждём: соединение="
               + (connection == null ? NO_CONNECTION_TEXT : (connection.isConnected() ? CONNECTED_TEXT : CLOSED_CONNECTION_TEXT))
               + " игр.фаза="
               + (session.getRawPacketListener() != null)
               + " мир="
               + (session.getLevel() != null)
               + " игрок="
               + (session.getPlayer() != null)
               + " пакетов="
               + session.getProcessedPacketCount()
         );
      }
   }

   private void tickIdleLook(BotSession session) {
      if (session.isIdleLookEnabled()) {
         LocalPlayer player = session.getPlayer();
         if (player != null) {
            if (this.isSessionBusy(session)) {
               session.setIdleLookActive(false);
               session.setIdleLookEnabled(false);
               sg.ClientTraceLog.log(AFK_CANCEL_TRACE_CHANNEL, session.getNickname() + ": выключен — аккаунт занят делом");
            } else {
               long nowMillis = System.currentTimeMillis();
               if (nowMillis >= session.getNextIdleLookAt()) {
                  session.setNextIdleLookAt(nowMillis + AFK_LOOK_BASE_INTERVAL_MILLIS + (long)(Math.random() * AFK_LOOK_RANDOM_INTERVAL_MILLIS));
                  session.setIdleLookRotation(
                     player.getYRot() + (float)(Math.random() * AFK_YAW_RANGE - AFK_YAW_CENTER),
                     clamp(player.getXRot() + (float)(Math.random() * AFK_PITCH_RANGE - AFK_PITCH_CENTER), AFK_MIN_TARGET_PITCH, AFK_MAX_TARGET_PITCH)
                  );
                  session.setIdleLookActive(true);
                  sg.ClientTraceLog.log(
                     AFK_LOOK_TRACE_CHANNEL, session.getNickname() + " поворот к " + Math.round(session.getIdleLookYaw()) + " / " + Math.round(session.getIdleLookPitch())
                  );
               }

               if (session.isIdleLookActive()) {
                  float yawDelta = wrapYaw(session.getIdleLookYaw() - player.getYRot());
                  float pitchDelta = session.getIdleLookPitch() - player.getXRot();
                  player.setYRot(player.getYRot() + clamp(yawDelta, AFK_MIN_YAW_STEP, AFK_MAX_YAW_STEP));
                  player.setXRot(player.getXRot() + clamp(pitchDelta, AFK_MIN_PITCH_STEP, AFK_MAX_PITCH_STEP));
                  session.setLastMovementPacketAt(0L);
                  if (Math.abs(yawDelta) <= 1.0F && Math.abs(pitchDelta) <= 1.0F) {
                     session.setIdleLookActive(false);
                  }
               }
            }
         }
      }
   }

   public void stopBackgroundSessions() {
      for (BotSession session : new ArrayList<>(this.sessions)) {
         if (session != this.controlledSession) {
            this.stopSession(session);
         }
      }
   }

   private static String readAnarchy(Level level) {
      try {
         for (Objective objective : level.getScoreboard().getObjectives()) {
            String title = objective.getDisplayName().getString();
            int anarchyStart = title.indexOf(ANARCHY_OBJECTIVE_TOKEN);
            if (anarchyStart >= 0) {
               String anarchy = title.substring(anarchyStart).replaceAll(ANARCHY_STRIP_REGEX, "");
               if (!anarchy.isEmpty()) {
                  return anarchy;
               }
            }
         }
      } catch (Throwable ignoredAnarchyLookupFailure) {
      }

      return "";
   }

   public LocalPlayer getForegroundPlayer() {
      return this.contextDepth > 0 ? this.foregroundPlayer : Minecraft.getInstance().player;
   }

   public void runInBaritoneSessionContext(IBaritone baritone, Runnable action) {
      BotSession session = null;

      for (BotSession candidate : this.sessions) {
         if (candidate.getBaritone() == baritone) {
            session = candidate;
            break;
         }
      }

      if (session == null) {
         action.run();
      } else if (!this.isSessionReady(session)) {
         this.logSkippedSessionTick(
            session,
            "Baritone пропущен: мир="
               + (session.getLevel() != null)
               + " игрок="
               + (session.getPlayer() != null)
               + " gameMode="
               + (session.getGameMode() != null)
         );
      } else {
         this.runInSessionContext(session, action);
      }
   }

   public boolean handleBackgroundDisconnect(ClientCommonPacketListenerImpl listener, DisconnectionDetails details) {
      if (this.sessionsByConnection.isEmpty()) {
         return false;
      } else {
         BotSession session = this.sessionsByConnection.get(listener.britvaConnection());
         if (session != null && session != this.controlledSession) {
            String reason = details.reason().getString();
            logSession(session.getNickname(), "§cсоединение оборвано: " + reason);
            Minecraft.getInstance().execute(() -> {
               if (session.isPrimaryAccount()) {
                  ClientChat.send("§c[Bot] Основной аккаунт " + session.getNickname() + " вылетел: " + reason);
                  ClientChat.send(PRIMARY_REJOIN_MESSAGE);
               } else {
                  ClientChat.send("§c[Bot] " + session.getNickname() + " вылетел: " + reason);
                  this.scheduleReconnect(session, reason);
               }

               this.revokeSessionModules(session);
               session.stop();
               this.sessions.remove(session);
               if (this.selectedSession == session) {
                  this.selectedSession = null;
               }

               if (session.isPrimaryAccount() && sg.BotConfigStore.getInstance().find(session.getNickname()) == null) {
                  ClientChat.send(PRIMARY_NOT_SAVED_MESSAGE);
               }
            });
            return true;
         } else {
            return false;
         }
      }
   }

   private void followControlledPlayer(BotSession session) {
      LocalPlayer controlledPlayer = Minecraft.getInstance().player;
      LocalPlayer player = session.getPlayer();
      double deltaX = controlledPlayer.getX() - player.getX();
      double deltaZ = controlledPlayer.getZ() - player.getZ();
      double distance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      if (!(distance < FOLLOW_MIN_DISTANCE)) {
         double stepDistance = Math.min(FOLLOW_STEP_DISTANCE, distance);
         double targetX = player.getX()
            + deltaX / distance * stepDistance;
         double targetZ = player.getZ()
            + deltaZ / distance * stepDistance;
         float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - FOLLOW_YAW_OFFSET_DEGREES);
         player.setPos(targetX, controlledPlayer.getY(), targetZ);
         player.setYRot(yaw);
         session.getConnection()
            .send(
               new ServerboundMovePlayerPacket.PosRot(
                  targetX,
                  controlledPlayer.getY(),
                  targetZ,
                  yaw,
                  player.getXRot(),
                  true,
                  false
               )
            );
         session.setLastMovementPacketAt(System.currentTimeMillis());
      }
   }

   public boolean areCurrentBotChunksReady() {
      return !(this.getCurrentOwnerKey() instanceof BotSession session && !session.areNearbyChunksReady());
   }

   public Screen getForegroundScreen() {
      return this.contextDepth > 0 ? this.foregroundScreen : Minecraft.getInstance().screen;
   }

   public BotSession findFirstModuleOwner(String moduleName) {
      if (this.sessions.isEmpty()) {
         return null;
      }

      for (BotSession session : this.sessions) {
         if (session.ownsModule(moduleName)) {
            return session;
         }
      }

      return null;
   }

   public boolean hasMultipleSessions() {
      return this.sessions.size() > 1;
   }

   public void sendSessionChat(BotSession session, String text) {
      if (session != null && text != null && !text.isBlank()) {
         ClientPacketListener packetListener = session.getRawPacketListener();
         if (packetListener != null && session.getPlayer() != null) {
            this.runInSessionContext(session, () -> {
               if (text.startsWith(DIRECT_COMMAND_PREFIX)) {
                  packetListener.sendCommand(text.substring(1));
               } else {
                  packetListener.sendChat(text);
               }
            });
            ClientChat.send("§7[Bot] " + session.getNickname() + ": §f" + text);
         } else {
            ClientChat.send("§c[Bot] " + session.getNickname() + " ещё не в игре");
         }
      }
   }

   public void clearCurrentBotTemporaryViewDistance() {
      if (this.getCurrentOwnerKey() instanceof BotSession session) {
         session.clearTemporaryViewDistance();
      }
   }

   private void restoreSessionContext(BotSessionManager.Snapshot snapshot) {
      Minecraft minecraft = Minecraft.getInstance();
      BotSession session = snapshot.session();
      session.setProcessedPacketCount(session.getProcessedPacketCount() + 1);
      if (this.contextLevel != null) {
         session.setLevel(this.contextLevel);
      }

      if (session.getPlayer() == null && minecraft.player != null) {
         session.setPlayerReadyAt(System.currentTimeMillis());
         logSession(session.getNickname(), PLAYER_READY_MESSAGE);
      }

      session.setPlayer(minecraft.player);
      session.setGameMode(minecraft.gameMode);
      session.setCameraEntity(minecraft.cameraEntity);
      session.setScreen(minecraft.screen);
      session.setHub(BossHealthOverlay.isHub);
      session.setTimedBossBarVisible(BossHealthOverlay.prova);
      session.setBossText(BossHealthOverlay.bossText);
      minecraft.level = snapshot.level();
      minecraft.player = snapshot.player();
      minecraft.gameMode = snapshot.gameMode();
      minecraft.cameraEntity = snapshot.cameraEntity();
      minecraft.gui = snapshot.gui();
      minecraft.screen = snapshot.screen();
      BossHealthOverlay.isHub = snapshot.hub();
      BossHealthOverlay.prova = snapshot.prova();
      BossHealthOverlay.bossText = snapshot.bossText();
      this.contextLevel = snapshot.contextLevel();
      this.contextDepth--;
      if (this.contextDepth == 0) {
         this.contextSession = null;
      }

      if (this.contextDepth == 0) {
         this.foregroundLevel = null;
         this.foregroundPlayer = null;
         this.foregroundGameMode = null;
         this.foregroundScreen = null;
         this.foregroundGui = null;
      }
   }

   public boolean isResourcePackDownloadRecent() {
      return this.resourcePackDownloadStartedMillis != 0L && System.currentTimeMillis() - this.resourcePackDownloadStartedMillis < RESOURCE_PACK_DOWNLOAD_WINDOW_MILLIS;
   }

   private void sendPendingChats(long nowMillis) {
      synchronized (this.pendingChats) {
         if (!this.pendingChats.isEmpty()) {
            this.pendingChats.removeIf(pendingChat -> {
               if (nowMillis < pendingChat.at()) {
                  return false;
               } else {
                  BotSession session = pendingChat.session();
                  ClientPacketListener packetListener = session.getRawPacketListener();
                  if (packetListener != null && session.getPlayer() != null) {
                     String text = pendingChat.text();
                     this.runInSessionContext(session, () -> {
                        if (text.startsWith(PENDING_COMMAND_PREFIX)) {
                           packetListener.sendCommand(text.substring(1));
                        } else {
                           packetListener.sendChat(text);
                        }
                     });
                     return true;
                  } else {
                     return true;
                  }
               }
            });
         }
      }
   }

   public ClientInformation buildSessionClientInformation(BotSession session) {
      ClientInformation baseInformation = Minecraft.getInstance().options.buildPlayerInformation();
      if (session == null) {
         return baseInformation;
      }

      int viewDistance = session.isLiteMode() ? 2 : (session.isControlled() ? 0 : BotSession.defaultBackgroundViewDistance);
      int temporaryViewDistance = session.getTemporaryViewDistance();
      if (temporaryViewDistance > 0 && viewDistance > 0 && temporaryViewDistance > viewDistance) {
         viewDistance = temporaryViewDistance;
      }

      return viewDistance <= 0
         ? baseInformation
         : new ClientInformation(
            baseInformation.language(),
            viewDistance,
            baseInformation.chatVisibility(),
            baseInformation.chatColors(),
            baseInformation.modelCustomisation(),
            baseInformation.mainHand(),
            baseInformation.textFilteringEnabled(),
            baseInformation.allowsListing(),
            baseInformation.particleStatus()
         );
   }

   public boolean isModuleActiveForCurrentSession(Module module) {
      if (!module.isEnabled()) {
         return false;
      } else {
         return this.getCurrentOwnerKey() instanceof BotSession session
            ? this.isModuleActiveForSession(session, module)
            : true;
      }
   }

   private static String describeCallerChain() {
      StringBuilder chain = new StringBuilder();
      int frameCount = 0;

      for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
         String className = frame.getClassName();
         if (!className.startsWith(STACK_THREAD_CLASS_PREFIX)
            && !className.equals(BotSessionManager.class.getName())
            && !className.equals(STACK_MODULES_CLASS)) {
            if (frameCount > 0) {
               chain.append(STACK_SEPARATOR);
            }

            chain.append(className.substring(className.lastIndexOf(46) + 1))
               .append('.')
               .append(frame.getMethodName())
               .append(':')
               .append(frame.getLineNumber());
            if (++frameCount >= 4) {
               break;
            }
         }
      }

      return chain.length() == 0 ? EMPTY_STACK_TEXT : chain.toString();
   }

   private void synchronizeModuleEnabled(Module module) {
      String moduleName = module.getName();
      boolean enabled = this.globalModuleNames.contains(moduleName) || this.countModuleOwners(moduleName) > 0;
      if (module.isEnabled() != enabled) {
         sg.ClientTraceLog.log(
            MODULE_STATE_TRACE_CHANNEL,
            moduleName
               + (enabled ? MODULE_RAISED_SUFFIX : MODULE_LOWERED_SUFFIX)
               + ": экран="
               + this.globalModuleNames.contains(moduleName)
               + " владельцев="
               + this.countModuleOwners(moduleName)
         );
      }

      this.setEnabledInternally(module, enabled);
   }

   public boolean areCompatibleAnarchies(Level firstLevel, Level secondLevel) {
      if (firstLevel != null && secondLevel != null && firstLevel != secondLevel) {
         String firstAnarchy = this.getCachedAnarchy(firstLevel);
         String secondAnarchy = this.getCachedAnarchy(secondLevel);
         return firstAnarchy.isEmpty() || secondAnarchy.isEmpty() || firstAnarchy.equals(secondAnarchy);
      } else {
         return true;
      }
   }

   public boolean isModuleActiveForControlledSession(Module module) {
      if (!module.isEnabled()) {
         return false;
      }

      if (this.sessions.size() <= 1) {
         return true;
      }

      String moduleName = module.getName();
      return this.controlledSession != null && this.controlledSession.ownsModule(moduleName) || this.globalModuleNames.contains(moduleName);
   }

   private void migrateEnabledScopedModules(BotSession session) {
      for (Module module : BritvaClient.getInstance().getModules().getModules()) {
         if (module.isSessionScoped() && module.isEnabled() && this.globalModuleNames.remove(module.getName())) {
            session.claimModule(module.getName());
            sg.ClientTraceLog.log(
               OWNER_MIGRATION_TRACE_CHANNEL, module.getName() + " закреплён за " + session.getNickname() + " (был включён до появления сессии)"
            );
         }
      }
   }

   public static void logSession(String accountName, String message) {
      sg.ClientConsoleLog.debug(CONSOLE_TRACE_CHANNEL, accountName + ": " + message);
      sg.ClientTraceLog.log(CLIENT_TRACE_CHANNEL, accountName + ": " + message.replace(TRACE_RED_CODE, "").replace(TRACE_GRAY_CODE, "").replace(TRACE_GREEN_CODE, ""));
   }

   public static BotSessionManager getInstance() {
      if (instance == null) {
         instance = new BotSessionManager();
      }

      return instance;
   }

   public boolean isInternalModuleChange() {
      return this.moduleChangeDepth > 0;
   }

   public static Rotation getEffectivePlayerRotation(Player player) {
      if (player instanceof LocalPlayer localPlayer) {
         try {
            IBaritone baritone = BaritoneAPI.getProvider().getBaritoneForPlayer(localPlayer);
            if (baritone == null) {
               return null;
            }

            if (baritone.getLookBehavior() instanceof LookBehavior lookBehavior) {
               return lookBehavior.getEffectiveRotation().orElse(null);
            }
         } catch (Throwable ignoredEffectiveRotationFailure) {
         }

         return null;
      } else {
         return null;
      }
   }

   public BotSession findSession(String accountName) {
      for (BotSession session : this.sessions) {
         if (session.getNickname().equalsIgnoreCase(accountName)) {
            return session;
         }
      }

      return null;
   }

   public String getCurrentAccountName() {
      if (this.getCurrentOwnerKey() instanceof BotSession session) {
         return session.getNickname();
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         return minecraft.getUser() != null ? minecraft.getUser().getName() : UNKNOWN_CURRENT_ACCOUNT_TEXT;
      }
   }

   public boolean isForegroundOwnerContext() {
      return !(this.getCurrentOwnerKey() instanceof BotSession session && session != this.controlledSession);
   }

   public void tickSessionConnections() {
      tickCount++;
      ClientChat.flushPendingMessages();
      if (!this.sessions.isEmpty()) {
         long nowMillis = System.currentTimeMillis();
         this.reattachPrimaryConnection();
         this.tickMissingForegroundWorld();
         this.sendPendingChats(nowMillis);
         this.synchronizeScreenOwnership();

         for (BotSession session : new ArrayList<>(this.sessions)) {
            if (session != this.controlledSession) {
               if (session.isControlSwitchPending()) {
                  this.logWaitingSession(session, nowMillis);
               }

               if (!session.isPrimaryAccount()
                  && session.getPlayer() == null
                  && session.getRawPacketListener() == null
                  && session.getConnectStartedAt() > 0L
                  && nowMillis - session.getConnectStartedAt() > CONNECT_TIMEOUT_MILLIS) {
                  ClientChat.send("§c[Bot] " + session.getNickname() + " не подключился за 45с — снимаю");
                  this.revokeSessionModules(session);
                  session.stop();
                  this.sessions.remove(session);
                  if (this.selectedSession == session) {
                     this.selectedSession = null;
                  }
               } else {
                  Connection connection = session.getConnection();
                  if (connection != null) {
                     this.runInSessionContext(session, () -> {
                        MultiPlayerGameMode gameMode = session.getGameMode();
                        if (gameMode != null) {
                           gameMode.tick();
                        } else {
                           connection.tick();
                        }
                     });
                     this.tickSessionScreen(session);
                     if (connection.isConnected()) {
                        if (session.getRawPacketListener() == null
                           && connection.getPacketListener() instanceof ClientPacketListener packetListener) {
                           session.setPacketListener(packetListener);
                           logSession(session.getNickname(), PLAY_PHASE_READY_MESSAGE);
                        }

                        if (session.getPlayer() != null) {
                           if (session.isControlSwitchPending() && nowMillis - session.getPlayerReadyAt() > CONTROL_SWITCH_SETTLE_MILLIS) {
                              if (this.switchControlTo(session)) {
                                 session.setControlSwitchPending(false);
                              }
                           } else {
                              if (session.isLevelTransitionReady(nowMillis)) {
                                 int goalX = session.getTransitionTargetX();
                                 int goalY = session.getTransitionTargetY();
                                 int goalZ = session.getTransitionTargetZ();
                                 session.clearLevelTransition();
                                 LocalPlayer foregroundPlayer = this.getForegroundPlayer();
                                 if (foregroundPlayer == null
                                    || foregroundPlayer.level() == null
                                    || session.getRawLevel() == null
                                    || !session.getRawLevel()
                                       .dimension()
                                       .equals(foregroundPlayer.level().dimension())) {
                                    ClientChat.send("§c[Bot] " + session.getNickname() + ": ты в другом измерении, цель отменена");
                                    continue;
                                 }

                                 IBaritone baritone = session.getBaritone();
                                 if (baritone != null) {
                                    configureSmoothLook();
                                    this.runInSessionContext(
                                       session,
                                       () -> baritone.getCustomGoalProcess()
                                          .setGoalAndPath(new GoalBlock(goalX, goalY, goalZ))
                                    );
                                    ClientChat.send(
                                       "§7[Bot] "
                                          + session.getNickname()
                                          + " перешёл и идёт к "
                                          + goalX
                                          + " "
                                          + goalY
                                          + " "
                                          + goalZ
                                    );
                                 }
                              }

                              if (this.isSessionReady(session)) {
                                 session.setLastMovementPacketAt(nowMillis);
                              } else if (session.isFollowingControlledPlayer() && Minecraft.getInstance().player != null) {
                                 this.followControlledPlayer(session);
                              } else if (nowMillis - session.getLastMovementPacketAt() > POSITION_KEEPALIVE_INTERVAL_MILLIS) {
                                 this.sendPositionKeepalive(session, nowMillis);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void synchronizeScreenOwnership() {
      if (this.sessions.size() > 1 && this.controlledSession != null) {
         Minecraft minecraft = Minecraft.getInstance();
         Screen screen = minecraft.screen;
         if (screen == null) {
            this.controlledSession.setScreen((Screen)null);
         } else {
            for (BotSession session : this.sessions) {
               if (session != this.controlledSession && session.getRawScreen() == screen) {
                  sg.ClientTraceLog.log(SCREEN_OWNERSHIP_TRACE_CHANNEL, "снят чужой экран (" + session.getNickname() + ") с аккаунта " + this.controlledSession.getNickname());
                  session.setScreen((Screen)null);
                  minecraft.britvaSwapScreen(null);
                  return;
               }
            }

            this.controlledSession.setScreen(screen);
         }
      }
   }

   public void exitPacketListenerContext(BotSessionManager.Snapshot snapshot) {
      if (snapshot != null) {
         this.restoreSessionContext(snapshot);
      }
   }

   private record AnarchyStamp(String value, long at) {
   }

   private record PendingChat(BotSession session, String text, long at) {
   }

   public record Snapshot(
      BotSession session,
      ClientLevel level,
      LocalPlayer player,
      MultiPlayerGameMode gameMode,
      Entity cameraEntity,
      Gui gui,
      Screen screen,
      ClientLevel contextLevel,
      boolean hub,
      boolean prova,
      String bossText
   ) {
   }
}
