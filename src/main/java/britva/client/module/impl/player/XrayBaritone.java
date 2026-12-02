package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.schematic.CompositeSchematic;
import baritone.api.schematic.FillSchematic;
import baritone.api.schematic.ISchematic;
import baritone.api.selection.ISelection;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import baritone.behavior.PathingBehavior;
import baritone.utils.InputOverrideHandler;
import britva.client.BritvaClient;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.MoveControlEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.render.XrayBypass;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.setting.TextSetting;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import java.io.IOException;
import java.lang.StackWalker.StackFrame;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import sg.ClientKeyboardInput;
import sg.FlightDebugLog;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.DisabledTelegramSender;
import sg.BotConfigStore;
import sg.InventoryActions;
import sg.BotAccountConfig;
import sg.StaffConfigStore;
import sg.BaritoneDefaults;

public class XrayBaritone extends Module {
   public static sg.LazyValue<XrayBaritone> INSTANCE = sg.LazyValue.of(() -> Module.getModule(XrayBaritone.class));
   TextSetting firstAnarchySetting;
   TextSetting secondAnarchySetting;
   MultiSelectSetting extraFunctionsSetting;
   SliderSetting minimumHealthSetting;
   SliderSetting hubCooldownMinutesSetting;
   private static final String WALK_NAVIGATION_MODE = "Без fly";
   private static final String FLY_NAVIGATION_MODE = "С fly";
   ModeSetting navigationSetting;
   private static final boolean рЛ = false;
   SliderSetting flightSpeedSetting;
   private static final double Й4 = 30.0;
   private static final double Йц = 1.5;
   private static final double Йа = 2.0;
   private static final double Йо = 16.0;
   BooleanSetting saveResourcesSetting;
   TextSetting saveAnarchySetting;
   ModeSetting completionActionSetting;
   BooleanSetting telegramSetting;
   MultiSelectSetting telegramFieldsSetting;
   XrayBaritone.State activeState;
   XrayBaritone.State resumeState;
   XrayBaritone.State stateAfterHub;
   private static final int иЛ = 3;
   BlockPos workPoint;
   BlockPos tntPosition;
   BlockPos retreatPoint;
   BlockPos savedResumePosition;
   BlockPos lastProgressPosition;
   BlockPos debrisTarget;
   List<BlockPos> visitedWorkPoints;
   List<BlockPos> debrisTargets;
   Stopwatch explosionTimer;
   Stopwatch ЬЦ;
   Stopwatch debrisSearchTimer;
   Stopwatch hubWaitTimer;
   Stopwatch anarchyJoinTimer;
   Stopwatch unexpectedHubGuardTimer;
   Stopwatch movementStuckTimer;
   Stopwatch rtpWaitTimer;
   Stopwatch lavaMovementTimer;
   Stopwatch foreignTntCooldownTimer;
   Stopwatch hubCommandRetryTimer;
   Stopwatch hubCooldownTimer;
   Stopwatch debrisRecoveryWaitTimer;
   Stopwatch inventoryActionTimer;
   Stopwatch saveAnarchyWaitTimer;
   Stopwatch saveChestClickTimer;
   Stopwatch depositClickTimer;
   Stopwatch saveReturnWaitTimer;
   boolean resumeStateSaved;
   boolean waitingRtp;
   boolean waitingForeignTnt;
   boolean emptyStaffWarningShown;
   boolean wasPathingBeforeForeignTnt;
   boolean unexpectedHub;
   boolean expectedHubGuard;
   boolean hubTransitionPlanned;
   boolean waitingAnarchyJoin;
   boolean friendWarningShown;
   boolean staffWarningShown;
   boolean hubCooldownActive;
   boolean debrisRecoveryWait;
   boolean rearrangingInventory;
   boolean friendDetected;
   boolean staffDetected;
   boolean pendingHubRetry;
   boolean savingResources;
   boolean leftForSaveAnarchy;
   boolean returningAfterDeposit;
   boolean leftSaveAnarchy;
   BlockPos saveChestPosition;
   BlockPos anarchyTransitionStartPosition;
   BlockPos lastAnarchyArrivalPosition;
   String anarchyTransitionStartDimension;
   String saveReturnAnarchyDigits;
   int debrisCountBeforeDeposit;
   int chestOpenAttempts;
   String currentAnarchyDigits;
   String hubReturnAnarchyDigits;
   int hubCommandAttempts;
   int hubCommandAttemptLimit;
   public int currentBalance;
   sg.StaffConfigStore staffConfigStore;
   XrayMiningEnvironment xrayMiningEnvironment;
   private BlockPos chorusResultStartPosition;
   Stopwatch chorusResultTimer;
   private BlockPos itemUseStartPosition;
   Stopwatch mendingTimer;
   private XrayBaritone.UseItem useItem;
   private long itemUseStartedMillis;
   private boolean correctItemSeen;
   private boolean itemUseWasActive;
   private long itemUseDeadlineMillis;
   int mendingJitterMillis;
   Random random;
   private Vec3 lavaProgressPosition;
   private static final double Йе = 2.0;
   private static final long й9 = 8000L;
   private int chorusAttempts;
   private boolean requirementsPassed;
   private long lastRequirementCheckMillis;
   private static final int 诶2 = 3;
   static final int CHORUS_HOTBAR_SLOT = 0;
   static final int PICKAXE_HOTBAR_SLOT = 1;
   static final int FOOD_HOTBAR_SLOT = 2;
   static final int POTION_HOTBAR_SLOT = 3;
   static final int LIGHTER_HOTBAR_SLOT = 4;
   static final int TNT_HOTBAR_SLOT = 5;
   private final Map<Object, XrayBaritone.Snapshot> snapshotsByOwner;
   private Object activeOwner;
   boolean automationRunning;
   private static Object frameRateLimitOwner;
   private static int savedFrameRateLimit = -1;
   boolean completionActionPending;
   Stopwatch workPointDistanceCheckTimer;
   Stopwatch ignitionClickTimer;
   Stopwatch tntPlacementTimer;
   boolean stuckPathResetAttempted;
   Stopwatch inactiveAutomationStopTimer;
   Stopwatch miningLandingWaitTimer;
   Stopwatch miningIdleLogTimer;
   long tntMissingSinceMillis;
   long lighterReadyMillis;
   Stopwatch inventoryRearrangementTimer;
   Stopwatch chorusResetTimer;
   private BlockPos П;
   private long й8;
   private long й5;
   private long updateTimeNanos;
   private long workPointSearchTimeNanos;
   private int measuredTickCount;
   private long lastPerformanceLogMillis;
   private XrayBaritone.State lastLoggedState;
   private final Stopwatch stateSnapshotLogTimer;
   private final Stopwatch worldCacheLogTimer;
   private int itemUseHotbarSlot;
   private static final long йп = 4000L;
   static final int 诶ж = 10;
   Stopwatch netherrackWarningTimer;
   Stopwatch survivalCheckDelayTimer;
   private BlockHitResult aimedBlockHit;
   private static final float цЙ = 22.0F;
   private boolean flightControlled;
   private boolean localFlightPermission;
   private boolean flightFallback;
   private long flightFallbackStartedMillis;
   private static final long йМ = 30000L;
   private boolean lastSentFlying;
   private long lastFlightAbilityPacketMillis;
   private static final long йГ = 250L;
   private static final double Йи = 0.15;
   private BlockPos landingDebrisPosition;
   private static final double Й诶 = 12.0;
   private BlockPos landingGoalPosition;
   private boolean landedOnDebris;
   private long landingProgressMillis;
   private boolean lastLoggedPathing;
   private static final double Й6 = 0.5;
   private static final long йю = 8000L;
   private static final int 诶I = 8;
   private static final int 诶К = 5;
   private final Stopwatch flightPickaxeWarningTimer;
   private Boolean configuredFlightTimeouts;
   private long buriedSinceMillis;
   private static final long йН = 400L;
   private static final double Йг = 0.5;
   private static final double Йл = 0.6;
   private boolean anarchyVisible;
   private long lastAnarchyCheckMillis;
   private static final long йА = 1000L;
   private long anarchyReadyMillis;
   private static final long йO = 1800L;
   private static final int 诶4 = 900;
   private static final double ЙХ = 10.0;
   private static final long йф = 1500L;
   private static final double ЙЦ = 3.0;
   private BlockPos lastMinedDebris;
   private long lastMinedDebrisMillis;
   private static final long йь = 10000L;
   private static final long й必 = 30000L;
   private static final double Йъ = 0.35;
   private long lastManualLandingMillis;
   private long manualLandingStartedMillis;
   private static final long йу = 1500L;
   private double bestLandingDistance;
   private Vec3 pathProgressPosition;
   private long lastPathProgressMillis;
   private String pathProgressGoalText;
   private double bestGoalHeuristic;
   private String lastLoggedGoalText;
   private String lastStuckGoalText;
   private long emergencyRiseUntilMillis;
   private static final long йэ = 1200L;
   private long relaxedFlightUntilMillis;
   private static final long йО = 4000L;
   private static final double ЙД = 3.0;
   private static final long йз = 20000L;
   private long lastLandingMineCancelMillis;
   private static final long йЗ = 500L;
   private static final int 诶ц = 4;
   private ArrayDeque<Vec3> movementTrail;
   private long lastTrailSampleMillis;
   private Vec3 flightRetreatTarget;
   private Vec3 flightRetreatStart;
   private long flightRetreatStartedMillis;
   private static final int 诶а = 400;
   private static final long й_ = 100L;
   private static final double Й弟 = 15.0;
   private static final double Йт = 1.5;
   private static final double Й7 = 4.0;
   private boolean retreatSawPrimedTnt;
   private static final double Йщ = 1.0;
   private static final long йм = 6000L;
   private boolean pathObstructed;
   private long heldItemReadyMillis;
   private BlockPos settledAimPosition;
   private boolean breakingTntObstruction;
   private static final long йд = 120L;
   private static final double ЙЖ = 0.15;
   private boolean walkingNearWorkPoint;
   private long lastWalkingModeChangeMillis;
   private static final long вЬ = 2500L;
   private static final double ЙЩ = 4.0;
   private static final long вБ = 600L;
   private long unsupportedNearWorkSinceMillis;
   private static final double Йl = 16.0;
   private static final double ЙВ = 3.0;
   private String flightDecision;
   private String lastLoggedFlightDecision;
   private Map<BlockPos, Integer> debrisFailureCounts;
   private static final int 诶о = 2;
   private BlockPos lastStartedMiningTarget;
   private long lastMiningStartMillis;
   private long firstMiningSwingMillis;
   private long lastGroundDiggingMillis;
   private static final long вк = 1500L;
   private long lastSupportedMillis;
   private static final long вй = 700L;
   private long slowDiggingStartedMillis;
   private long lastSlowDiggingMillis;
   private static final long вш = 1500L;
   private static final long вж = 700L;
   private long lastDebrisSwingMillis;
   private static final long вК = 1500L;
   private long lastAirTntPlaceMillis;
   private long вц;
   private static final long ва = 2500L;
   private static final long во = 10000L;
   private Map<BlockPos, Long> deferredDebrisUntilMillis;
   private static final long ве = 20000L;
   private static final long ви = 60000L;
   private static final long в诶 = 3000L;
   private static final long в6 = 5000L;
   private static final int 诶е = 3;
   private int stuckBlacklistAttempts;
   private static final int 诶诶 = 50;
   private static final int 诶6 = 3;
   private static final long вг = 20000L;
   private int forwardWalkAttempts;
   private BlockPos forwardWalkTarget;
   private Stopwatch forwardWalkTimer;
   Stopwatch workPointSearchTimer;
   private static final double Й9 = 24.0;
   private MiningHumanBehaviorController miningHumanBehaviorController;
   private int depositStep;
   private int depositSourceSlot;
   private long depositClickDelayMillis;
   private static final int 诶Ц = 110;
   private static final int 诶ъ = 150;
   private long lastSaveDebugLogMillis;
   private long fullyImmersedSinceMillis;
   private static final long въ = 3000L;
   private static final double FAST_FLIGHT_DIG_COST = 1.5;
   private static final double SLOW_FLIGHT_DIG_COST = 30.0;
   private static final double MAX_FAST_FLIGHT_DIG_COST = 2.0;
   private static final double NEAR_GOAL_DIG_DISTANCE = 16.0;
   private static final String NEAR_GOAL_DIG_LOG_KEY = "dig-near";
   private static final long NEAR_GOAL_DIG_LOG_INTERVAL_MILLIS = 2000L;
   private static final String NEAR_GOAL_DIG_LOG_CATEGORY = "путь";
   private static final double NEAR_GOAL_DIG_COST = 2.0;
   private static final String MODULE_NAME = "XrayBaritone";
   private static final String FIRST_ANARCHY_LABEL = "Анархия 1";
   private static final String DEFAULT_FIRST_ANARCHY_COMMAND = "/an215";
   private static final String SECOND_ANARCHY_LABEL = "Анархия 2";
   private static final String DEFAULT_SECOND_ANARCHY_COMMAND = "/an503";
   private static final String EXTRA_FUNCTIONS_LABEL = "Доп функции";
   private static final String LEAVE_FOREIGN_TNT_OPTION = "Лив от ТНТ";
   private static final String LEAVE_FRIENDS_OPTION = "Лив от друзей";
   private static final String ATTACK_MOBS_OPTION = "Бить мобов";
   private static final String MINIMUM_HEALTH_LABEL = "Здоровье";
   private static final float DEFAULT_MINIMUM_HEALTH = 5.0F;
   private static final float MAXIMUM_HEALTH_SETTING = 15.0F;
   private static final String HUB_COOLDOWN_LABEL = "Время в хабе";
   private static final float DEFAULT_HUB_COOLDOWN_MINUTES = 3.0F;
   private static final float MINIMUM_HUB_COOLDOWN_MINUTES = 3.0F;
   private static final float MAXIMUM_HUB_COOLDOWN_MINUTES = 10.0F;
   private static final String NAVIGATION_LABEL = "Навигация";
   private static final String DEFAULT_NAVIGATION_MODE = "Без fly";
   private static final String WALK_NAVIGATION_OPTION = "Без fly";
   private static final String FLY_NAVIGATION_OPTION = "С fly";
   private static final String FLIGHT_SPEED_LABEL = "Скорость полёта";
   private static final float DEFAULT_FLIGHT_SPEED = 3.0F;
   private static final float MINIMUM_FLIGHT_SPEED = 3.0F;
   private static final float MAXIMUM_FLIGHT_SPEED = 4.0F;
   private static final float FLIGHT_SPEED_STEP = 0.05F;
   private static final String SAVE_RESOURCES_LABEL = "Сейвить ресы";
   private static final String SAVE_RESOURCES_DESCRIPTION = "Ресурсы";
   private static final String SAVE_ANARCHY_LABEL = "Анка сейва";
   private static final String DEFAULT_SAVE_ANARCHY_COMMAND = "/an509";
   private static final String SAVE_ANARCHY_DESCRIPTION = "Ресурсы";
   private static final String COMPLETION_ACTION_LABEL = "Что делать";
   private static final String DEFAULT_COMPLETION_ACTION = "Выключать функцию";
   private static final String DISABLE_COMPLETION_OPTION = "Выключать функцию";
   private static final String SUSPEND_COMPLETION_OPTION = "Спящий режим пк";
   private static final String SHUTDOWN_COMPLETION_OPTION = "Выключение пк";
   private static final String COMPLETION_ACTION_DESCRIPTION = "Как закончились ресы";
   private static final String TELEGRAM_LABEL = "Телеграм";
   private static final String TELEGRAM_DESCRIPTION = "Телега";
   private static final String TELEGRAM_FIELDS_LABEL = "Что будет отправлять";
   private static final String TELEGRAM_TNT_OPTION = "Кол-во ТНТ";
   private static final String TELEGRAM_DEBRIS_OPTION = "Кол-во облм";
   private static final String TELEGRAM_ACCOUNT_OPTION = "Ник аккаунта";
   private static final String TELEGRAM_OTHER_OPTION = "Остальное";
   private static final String TELEGRAM_FIELDS_DESCRIPTION = "Телега";
   private static final double INITIAL_LANDING_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_GOAL_HEURISTIC = Double.MAX_VALUE;
   private static final long DEFAULT_DEPOSIT_CLICK_DELAY_MILLIS = 150L;
   private static final String COMMAND_PREFIX = "/";
   private static final String EMERGENCY_LOG_CATEGORY = "режим";
   private static final String EMERGENCY_FLIGHT_RISE_TRACE = "fly: аварийный выход через подъём, без хоруса";
   private static final double EMERGENCY_X_VELOCITY_SCALE = 0.2;
   private static final double EMERGENCY_RISE_VELOCITY = 0.6;
   private static final double EMERGENCY_Z_VELOCITY_SCALE = 0.2;
   private static final String NO_CHORUS_HUB_STATUS = "Нет хоруса, ливаю в хаб";
   private static final String EMERGENCY_HUB_COMMAND = "/hub";
   private static final String EMERGENCY_RTP_COMMAND = "rtp nether";
   private static final String MISSING_CHORUS_SLOT_TRACE = "хорус есть по флагу, но слот не найден — пропускаю поедание";
   private static final long OFFHAND_CHORUS_USE_MILLIS = 2000L;
   private static final long MAIN_HAND_CHORUS_USE_MILLIS = 2000L;
   private static final long CHORUS_USE_DEADLINE_GRACE_MILLIS = 4000L;
   private static final String COIN_SIDEBAR_LABEL = "Монет: ";
   private static final String COIN_DIGITS_PATTERN = "[\\d,]+";
   private static final String COIN_THOUSANDS_SEPARATOR = ",";
   private static final double BLOCK_PLACEMENT_PENALTY = 3.0;
   private static final long INITIAL_PATH_FAILURE_TIMEOUT_MILLIS = 2000L;
   private static final long INITIAL_PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS = 4000L;
   private static final double SMOOTH_LOOK_SPEED = 0.99;
   private static final String FIRST_ANARCHY_NON_DIGITS_PATTERN = "\\D";
   private static final String SECOND_ANARCHY_NON_DIGITS_PATTERN = "\\D";
   private static final String ANARCHY_CONFIGURATION_WARNING = "Вы должны поставить 2 разных анархии и на каждой анархии быть в аду";
   private static final String TELEGRAM_CONFIGURATION_HELP = "Чтобы настроить Телеграм, пропишите .telegram help";
   private static final String SAVE_ANARCHY_CONFIGURATION_WARNING = "Укажите анку сейва (например /an67)";
   private static final String XRAY_BYPASS_REQUIREMENT_WARNING = "§c[Xray] Включите XrayBypass";
   private static final int MINIMUM_STARTUP_BALANCE = 250000;
   private static final String RTP_CONFIRMATION_MESSAGE = "[✔] Введите команду ещё раз для подтверждения.";
   private static final String RTP_CONFIRMATION_COMMAND = "/rtp nether";
   private static final String RTP_INSUFFICIENT_FUNDS_MESSAGE = "[✘] Ошибка! Для покупки недостаточно средств!";
   private static final String RTP_NO_FUNDS_STATUS = "Бабла нету на ртп";
   private static final String RTP_NO_FUNDS_CHAT = "Бабла нету на ртп";
   private static final String RTP_NO_FUNDS_HUB_COMMAND = "hub";
   private static final double CHORUS_RESULT_WAIT_MILLIS = 2000.0;
   private static final double CHORUS_TELEPORT_MINIMUM_DISTANCE = 4.0;
   private static final String CHORUS_SUCCESS_STATUS = "Хорус телепортнул, продолжаю";
   private static final String CHORUS_ATTEMPTS_EXHAUSTED_STATUS = "Хорус не сработал за 3 попытки, /rtp nether";
   private static final String CHORUS_FALLBACK_RTP_COMMAND = "/rtp nether";
   private static final long PERFORMANCE_LOG_INTERVAL_MILLIS = 1000L;
   private static final String PERFORMANCE_LOG_CATEGORY = "xray";
   private static final String PERFORMANCE_LOG_FORMAT = ": перф: тиков=%d всего=%.2fмс/тик (поиск площадки=%.2f) стадия=%s";
   private static final double UPDATE_NANOS_PER_MILLISECOND = 1000000.0;
   private static final double SEARCH_NANOS_PER_MILLISECOND = 1000000.0;
   private static final String TRACE_LOG_CATEGORY = "xray";
   private static final double STATE_SNAPSHOT_LOG_INTERVAL_MILLIS = 1000.0;
   private static final double WORLD_CACHE_LOG_INTERVAL_MILLIS = 500.0;
   private static final String PHANTOM_CACHE_MARKER = "ФАНТОМ";
   private static final String NO_PLAYER_TARGET_DESCRIPTION = " (игрока нет)";
   private static final String STATE_DEBUG_PREFIX = "стадия=";
   private static final String POSITION_DEBUG_PREFIX = " поз=";
   private static final String ON_GROUND_DEBUG_PREFIX = " земля=";
   private static final String LAVA_DEBUG_PREFIX = " лава=";
   private static final String HEALTH_DEBUG_PREFIX = " хп=";
   private static final String FOOD_LEVEL_DEBUG_PREFIX = " еда=";
   private static final String FIRE_RESISTANCE_DEBUG_PREFIX = " огнестойка=";
   private static final String HELD_ITEM_DEBUG_PREFIX = " врук=";
   private static final String DIMENSION_DEBUG_PREFIX = " измерение=";
   private static final String NO_DIMENSION_DEBUG_VALUE = "нет";
   private static final String HUB_DEBUG_PREFIX = " хаб=";
   private static final String ANARCHY_DEBUG_PREFIX = " анархия=";
   private static final String HUB_WAIT_DEBUG_PREFIX = " | ждёт: хаб=";
   private static final String ANARCHY_JOIN_DEBUG_PREFIX = " вход=";
   private static final String CONNECTION_DEBUG_PREFIX = " коннект=";
   private static final String RTP_WAIT_DEBUG_PREFIX = " ртп=";
   private static final String FOREIGN_TNT_WAIT_DEBUG_PREFIX = " тнт=";
   private static final String PAUSE_DEBUG_PREFIX = " пауза=";
   private static final String REARRANGEMENT_DEBUG_PREFIX = " разбор=";
   private static final String SAVE_RESOURCES_DEBUG_PREFIX = " сейв=";
   private static final String ITEM_USE_DEBUG_PREFIX = " использую=";
   private static final String NO_ITEM_USE_DEBUG_VALUE = "нет";
   private static final String CHORUS_ATTEMPTS_DEBUG_PREFIX = " хорусов=";
   private static final String TARGET_COUNT_DEBUG_PREFIX = " | цели: найдено=";
   private static final String DEBRIS_MEMBERSHIP_DEBUG_PREFIX = " вОбломках=";
   private static final String DEBRIS_TARGET_DEBUG_PREFIX = " цель=";
   private static final String WORK_POINT_DEBUG_PREFIX = " площадка=";
   private static final String TNT_POSITION_DEBUG_PREFIX = " тнт=";
   private static final String RETREAT_POINT_DEBUG_PREFIX = " отход=";
   private static final String SAVED_STATE_DEBUG_PREFIX = " сохр=";
   private static final String SAVED_STATE_DEBUG_SEPARATOR = "/";
   private static final String PICKAXE_COUNT_DEBUG_PREFIX = " | инв: кирок=";
   private static final String TNT_COUNT_DEBUG_PREFIX = " тнт=";
   private static final String LIGHTER_COUNT_DEBUG_PREFIX = " огниво=";
   private static final String CHORUS_COUNT_DEBUG_PREFIX = " хорус=";
   private static final String FOOD_COUNT_DEBUG_PREFIX = " еда=";
   private static final String POTION_COUNT_DEBUG_PREFIX = " зелье=";
   private static final String BARITONE_PATH_DEBUG_PREFIX = " | baritone: путь=";
   private static final String BARITONE_GOAL_DEBUG_PREFIX = " цель=";
   private static final String BARITONE_MINE_DEBUG_PREFIX = " mine=";
   private static final String BARITONE_BUILDER_DEBUG_PREFIX = " builder=";
   private static final String NAVIGATION_DEBUG_PREFIX = " | навигация=";
   private static final String FLY_NAVIGATION_DEBUG_VALUE = "fly";
   private static final String WALK_NAVIGATION_DEBUG_VALUE = "пешком";
   private static final String FLYING_DEBUG_PREFIX = " летит=";
   private static final String FLIGHT_PERMISSION_DEBUG_PREFIX = " право=";
   private static final String LOCAL_FLIGHT_PERMISSION_DEBUG_VALUE = "локальное";
   private static final String SERVER_FLIGHT_PERMISSION_DEBUG_VALUE = "сервер";
   private static final String NO_FLIGHT_PERMISSION_DEBUG_VALUE = "нет";
   private static final String FLIGHT_CONTROL_DEBUG_PREFIX = " держим=";
   private static final String FLIGHT_FALLBACK_DEBUG_SUFFIX = " ОТКАЗ";
   private static final String WORK_POINT_SEARCH_DEBUG_SUFFIX = " | идёт поиск площадки";
   private static final String TRUNCATED_SNAPSHOT_DEBUG_PREFIX = " (слепок оборван: ";
   private static final double NEARBY_DEBUG_TARGET_DISTANCE_SQUARED = 36.0;
   private static final long REQUIREMENT_RETRY_INTERVAL_MILLIS = 5000L;
   private static final String FAILED_REQUIREMENTS_LOG_CATEGORY = "xray";
   private static final double WORK_POINT_FAR_HORIZONTAL_DISTANCE = 180.0;
   private static final double WORK_POINT_DISTANCE_CHECK_INTERVAL_MILLIS = 1000.0;
   private static final String PLAYER_DEATH_STATUS = "Вы умерли :C";
   private static final String ATTACK_MOBS_SELECTED_OPTION = "Бить мобов";
   private static final double MOB_SCAN_RADIUS = 4.0;
   private static final double MOB_ATTACK_RANGE = 4.0;
   private static final double MOB_MAXIMUM_VERTICAL_DISTANCE = 2.5;
   private static final float MOB_ATTACK_STRENGTH_PARTIAL_TICK = 0.5F;
   private static final String EMPTY_STAFF_LIST_WARNING = "Список стаффа пустой, используйте .staff help";
   private static final String LEAVE_FOREIGN_TNT_SELECTED_OPTION = "Лив от ТНТ";
   private static final String STAFF_CHECK_MESSAGE = "Вас вызвали на проверку";
   private static final double LOW_HEALTH_MONSTER_SCAN_RADIUS = 5.0;
   private static final long CHORUS_RESET_BASE_DELAY_MILLIS = 2500L;
   private static final long CHORUS_RESET_JITTER_MILLIS = 1000L;
   private static final double CHORUS_RESET_FIXED_DELAY_MILLIS = 2500.0;
   private static final double DEBRIS_RECOVERY_WAIT_MILLIS = 5000.0;
   private static final double INVENTORY_REARRANGEMENT_TIMEOUT_MILLIS = 10000.0;
   private static final double INVENTORY_MOVEMENT_THRESHOLD = 0.02;
   private static final double INVENTORY_MOVEMENT_SETTLE_MILLIS = 600.0;
   private static final double INVENTORY_ACTION_DELAY_MILLIS = 50.0;
   private static final long ITEM_USE_DEADLINE_GRACE_MILLIS = 4000L;
   private static final long MINIMUM_ITEM_USE_CHECK_MILLIS = 100L;
   private static final double ITEM_USE_CHORUS_TELEPORT_DISTANCE = 4.0;
   private static final String SUSPEND_COMPLETION_SELECTED_OPTION = "Спящий режим пк";
   private static final String SHUTDOWN_COMPLETION_SELECTED_OPTION = "Выключение пк";
   private static final String SUSPEND_EXECUTABLE = "powershell";
   private static final String SUSPEND_COMMAND_ARGUMENT = "-Command";
   private static final String SUSPEND_SCRIPT = "Add-Type -AssemblyName System.Windows.Forms; [System.Windows.Forms.Application]::SetSuspendState('Suspend', $false, $false)";
   private static final String BACKGROUND_SHUTDOWN_BLOCKED_WARNING = "§c[Xray] Выключение ПК пропущено: команда пришла от фонового аккаунта";
   private static final String SHUTDOWN_EXECUTABLE = "shutdown";
   private static final String SHUTDOWN_SWITCH = "/s";
   private static final String SHUTDOWN_TIME_SWITCH = "/t";
   private static final String SHUTDOWN_DELAY_ARGUMENT = "0";
   private static final double SURVIVAL_CHECK_INTERVAL_MILLIS = 1000.0;
   private static final String MISSING_LIGHTER_STATUS = "Нет огнива, ливаю";
   private static final String MISSING_LIGHTER_HUB_COMMAND = "/hub";
   private static final String MISSING_PICKAXE_STATUS = "Нет кирки, ливаю";
   private static final String MISSING_PICKAXE_HUB_COMMAND = "/hub";
   private static final String MISSING_FIRE_RESISTANCE_STATUS = "Нет огнестойки, ливаю";
   private static final String MISSING_FIRE_RESISTANCE_HUB_COMMAND = "/hub";
   private static final String WRONG_POTION_STATUS = "Зелье не огнестойкость, ливаю";
   private static final String WRONG_POTION_HUB_COMMAND = "/hub";
   private static final long FIRE_RESISTANCE_USE_MILLIS = 4000L;
   private static final float FOOD_LOW_HEALTH_THRESHOLD = 15.0F;
   private static final String MISSING_FOOD_STATUS = "Нет еды, ливаю";
   private static final String MISSING_FOOD_HUB_COMMAND = "/hub";
   private static final long FOOD_USE_MILLIS = 8000L;
   private static final String BARITONE_PAUSE_COMMAND = "pause";
   private static final String BARITONE_PAUSE_FALLBACK_COMMAND = "#pause";
   private static final String BARITONE_RESUME_COMMAND = "resume";
   private static final String BARITONE_RESUME_FALLBACK_COMMAND = "#resume";
   private static final String EXPLOSION_DURING_RETREAT_TRACE = "взорвалось на отходе — дальше не бегу";
   private static final double SAFE_POINT_ARRIVAL_DISTANCE_SQUARED = 4.0;
   private static final double SAVED_POINT_ARRIVAL_DISTANCE_SQUARED = 16.0;
   private static final double EXPECTED_HUB_GUARD_MILLIS = 15000.0;
   private static final String UNEXPECTED_HUB_REASON = "Незапланированный выход в хаб";
   private static final String UNKNOWN_RETURN_ANARCHY_TEXT = "анархию";
   private static final double NETHERRACK_WARNING_INTERVAL_MILLIS = 10000.0;
   private static final String NETHERRACK_HOTBAR_WARNING = "Положи незерак в хотбар";
   private static final String PLANNED_HUB_REASON = "Плановый выход в хаб";
   private static final String ANARCHY_OBJECTIVE_MARKER = "Анархия-";
   private static final float HUB_MINUTE_MILLIS_FLOAT = 60000.0F;
   private static final long HUB_MINUTE_MILLIS = 60000L;
   private static final double HUB_RETURN_WAIT_MILLIS = 2000.0;
   private static final long ANARCHY_JOIN_BASE_DELAY_MILLIS = 1300L;
   private static final long ANARCHY_JOIN_JITTER_MILLIS = 800L;
   private static final double ANARCHY_JOIN_FIXED_DELAY_MILLIS = 1200.0;
   private static final String FRIEND_LEAVE_HUB_COMMAND = "/hub";
   private static final String STAFF_LEAVE_HUB_COMMAND = "/hub";
   private static final String LOW_HEALTH_HUB_COMMAND = "/hub";
   private static final double HUB_COMMAND_RETRY_WAIT_MILLIS = 3000.0;
   private static final String HUB_RETRY_COMMAND = "/hub";
   private static final String HUB_TRANSITION_SUCCESS_REASON = "Успешный переход в хаб";
   private static final double INITIAL_FACE_ALIGNMENT = -Double.MAX_VALUE;
   private static final double NEAR_FACE_X_OFFSET = 0.45;
   private static final double NEAR_FACE_Y_OFFSET = 0.45;
   private static final double NEAR_FACE_Z_OFFSET = 0.45;
   private static final double VISIBLE_FACE_X_OFFSET = 0.45;
   private static final double VISIBLE_FACE_Y_OFFSET = 0.45;
   private static final double VISIBLE_FACE_Z_OFFSET = 0.45;
   private static final double MINIMUM_VISIBLE_RAY_DISTANCE = 1.0E-4;
   private static final double FALLBACK_FACE_X_OFFSET = 0.5;
   private static final double FALLBACK_FACE_Y_OFFSET = 0.5;
   private static final double FALLBACK_FACE_Z_OFFSET = 0.5;
   private static final double AIM_FACE_X_OFFSET = 0.45;
   private static final double AIM_FACE_Y_OFFSET = 0.45;
   private static final double AIM_FACE_Z_OFFSET = 0.45;
   private static final long FLIGHT_ABILITY_PACKET_INTERVAL_MILLIS = 250L;
   private static final String FLIGHT_ABILITY_LOG_CATEGORY = "режим";
   private static final double MISALIGNED_PATH_DESTINATION_DISTANCE_SQUARED = 144.0;
   private static final String MISALIGNED_PATH_LOG_CATEGORY = "путь";
   private static final long AIR_MINING_LANDING_SENTINEL = -1L;
   private static final String BEDROCK_TARGET_LOG_CATEGORY = "обломок";
   private static final String BEDROCK_TARGET_BLACKLIST_TRACE = "fly: над обломком бедрок — в блеклист";
   private static final long REPEATED_DEBRIS_WINDOW_MILLIS = 10000L;
   private static final long REPEATED_DEBRIS_BLACKLIST_MILLIS = 30000L;
   private static final String REPEATED_DEBRIS_LOG_CATEGORY = "копка";
   private static final long DEBRIS_SWING_IDLE_TIMEOUT_MILLIS = 1500L;
   private static final double LAVA_HOLD_TARGET_X_CENTER = 0.5;
   private static final double LAVA_HOLD_TARGET_Z_CENTER = 0.5;
   private static final double LAVA_HOLD_CORRECTION_DISTANCE = 0.25;
   private static final double MAXIMUM_LAVA_HOLD_SPEED = 0.1;
   private static final double LAVA_HOLD_SPEED_SCALE = 0.2;
   private static final String LAVA_HOLD_LOG_KEY = "lava-hold";
   private static final long LAVA_HOLD_LOG_INTERVAL_MILLIS = 1000L;
   private static final String LAVA_HOLD_LOG_CATEGORY = "обломок";
   private static final double MINING_LEAD_DISTANCE = 3.0;
   private static final String MINING_LEAD_LOG_KEY = "mine-lead";
   private static final long MINING_LEAD_LOG_INTERVAL_MILLIS = 1000L;
   private static final String MINING_LEAD_LOG_CATEGORY = "обломок";
   private static final double MAXIMUM_LAVA_DEBRIS_DISTANCE = 3.0;
   private static final String LAVA_DRIFT_LOG_KEY = "lava-drift";
   private static final long LAVA_DRIFT_LOG_INTERVAL_MILLIS = 1000L;
   private static final String LAVA_DRIFT_LOG_CATEGORY = "обломок";
   private static final long LANDED_SETTLE_GRACE_MILLIS = 1500L;
   private static final String LANDING_SETTLE_LOG_KEY = "land-settle";
   private static final long LANDING_SETTLE_LOG_INTERVAL_MILLIS = 500L;
   private static final String LANDING_SETTLE_LOG_CATEGORY = "обломок";
   private static final String LANDING_SUCCESS_LOG_KEY = "land-ok";
   private static final long LANDING_SUCCESS_LOG_INTERVAL_MILLIS = 1000L;
   private static final String LANDING_SUCCESS_LOG_CATEGORY = "обломок";
   private static final double NEW_TARGET_INITIAL_LANDING_DISTANCE = Double.MAX_VALUE;
   private static final long LANDING_MINE_CANCEL_INTERVAL_MILLIS = 500L;
   private static final String NEW_LANDING_TARGET_LOG_CATEGORY = "обломок";
   private static final double LANDING_TARGET_X_CENTER = 0.5;
   private static final double LANDING_TARGET_Z_CENTER = 0.5;
   private static final double LANDING_X_ALIGNMENT_TOLERANCE = 0.35;
   private static final double LANDING_Z_ALIGNMENT_TOLERANCE = 0.35;
   private static final double MINIMUM_LANDING_Y_OFFSET = -0.1;
   private static final double MAXIMUM_LANDING_Y_OFFSET = 0.5;
   private static final long UNSAFE_LAVA_LANDING_SENTINEL = -1L;
   private static final String UNSAFE_LAVA_LANDING_LOG_CATEGORY = "обломок";
   private static final String LANDED_DEBRIS_LOG_CATEGORY = "обломок";
   private static final double LANDING_PROGRESS_DISTANCE_DELTA = 0.3;
   private static final long LANDING_PROGRESS_TIMEOUT_MILLIS = 8000L;
   private static final long FAILED_LANDING_SENTINEL = -1L;
   private static final String FAILED_LANDING_LOG_CATEGORY = "обломок";
   private static final String AIR_MINING_FALLBACK_TRACE = "fly: посадка не удалась, копаю с воздуха";
   private static final double MANUAL_LANDING_HORIZONTAL_RANGE = 1.5;
   private static final double MANUAL_LANDING_VERTICAL_RANGE = 1.2;
   private static final long MANUAL_LANDING_WINDOW_MILLIS = 1500L;
   private static final double MANUAL_LANDING_TARGET_X_CENTER = 0.5;
   private static final double MANUAL_LANDING_TARGET_Y_OFFSET = 0.08;
   private static final double MANUAL_LANDING_TARGET_Z_CENTER = 0.5;
   private static final double MINIMUM_MANUAL_LANDING_DISTANCE = 0.05;
   private static final double MAXIMUM_MANUAL_LANDING_SPEED = 0.35;
   private static final String NEAR_LANDING_LOG_KEY = "land-close";
   private static final long NEAR_LANDING_LOG_INTERVAL_MILLIS = 250L;
   private static final String NEAR_LANDING_LOG_CATEGORY = "обломок";
   private static final String LANDING_SPACE_LOG_CATEGORY = "обломок";
   private static final String LANDING_APPROACH_LOG_KEY = "land-approach";
   private static final long LANDING_APPROACH_LOG_INTERVAL_MILLIS = 500L;
   private static final String LANDING_APPROACH_LOG_CATEGORY = "обломок";
   private static final long FLIGHT_PRIMARY_PATH_TIMEOUT_MILLIS = 900L;
   private static final long FLIGHT_PATH_FAILURE_TIMEOUT_MILLIS = 2500L;
   private static final long FLIGHT_PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS = 1200L;
   private static final long FLIGHT_PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS = 4000L;
   private static final long WALK_PRIMARY_PATH_TIMEOUT_MILLIS = 500L;
   private static final long WALK_PATH_FAILURE_TIMEOUT_MILLIS = 2000L;
   private static final long WALK_PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS = 4000L;
   private static final long WALK_PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS = 4000L;
   private static final String NAVIGATION_TIMEOUT_LOG_CATEGORY = "путь";
   private static final String FLIGHT_TIMEOUT_DESCRIPTION = "полётные (быстрые)";
   private static final String WALK_TIMEOUT_DESCRIPTION = "пешие (стоковые)";
   private static final String MAGNET_ITEM_DESCRIPTION = "Магнит";
   private static final long ANARCHY_VISIBILITY_CACHE_MILLIS = 1000L;
   private static final long ANARCHY_READY_BASE_DELAY_MILLIS = 1800L;
   private static final String ANARCHY_READY_LOG_CATEGORY = "режим";
   private static final String ANARCHY_COLOR_CODE_PATTERN = "§.";
   private static final String RUSSIAN_ANARCHY_MARKER = "анархи";
   private static final String ENGLISH_ANARCHY_MARKER = "anarchy";
   private static final double FLIGHT_PICKAXE_WARNING_INTERVAL_MILLIS = 60000.0;
   private static final String FLIGHT_PICKAXE_LOG_CATEGORY = "копка";
   private static final String FAST_PICKAXE_FLIGHT_DESCRIPTION = "в полёте";
   private static final String SLOW_PICKAXE_LANDING_DESCRIPTION = "с посадкой";
   private static final double CLEARED_PATH_GOAL_HEURISTIC = Double.MAX_VALUE;
   private static final double NEW_PATH_GOAL_HEURISTIC = Double.MAX_VALUE;
   private static final double PATH_PROGRESS_MINIMUM_MOVEMENT = 3.0;
   private static final long PATH_PROGRESS_TIMEOUT_MILLIS = 4000L;
   private static final double CIRCLING_PATH_MINIMUM_MOVEMENT = 3.0;
   private static final long RELAXED_FLIGHT_DURATION_MILLIS = 20000L;
   private static final double STUCK_PATH_GOAL_HEURISTIC = Double.MAX_VALUE;
   private static final String STUCK_FLIGHT_LOG_CATEGORY = "путь";
   private static final String CIRCLING_PATH_DESCRIPTION = "КРУЖУ без прогресса к цели 4с (частичные пути разворачивают друг друга)";
   private static final String STATIONARY_PATH_DESCRIPTION = "стою 4с";
   private static final String DIRECT_FLIGHT_DIGGING_TRACE = "fly: облёт не находится — временно копаю напрямик";
   private static final long EMERGENCY_RISE_DURATION_MILLIS = 1200L;
   private static final String EMERGENCY_RISE_LOG_CATEGORY = "путь";
   private static final String REPEATED_STUCK_GOAL_DESCRIPTION = "второй раз без прогресса у той же цели — аварийный подъём из ловушки (1200мс вверх)";
   private static final String DETACH_DEBRIS_LOG_CATEGORY = "обломок";
   private static final String UNKNOWN_PLAYER_POSITION_TEXT = "?";
   private static final double DETACH_NEARBY_DEBRIS_RADIUS = 10.0;
   private static final String REPLACEMENT_DEBRIS_LOG_CATEGORY = "обломок";
   private static final String NO_REPLACEMENT_DEBRIS_LOG_CATEGORY = "обломок";
   private static final String NO_REPLACEMENT_DEBRIS_DESCRIPTION = "обломков в радиусе 10 нет — цель выберет общая логика";
   private static final String FINISHED_MINING_LOG_CATEGORY = "обломок";
   private static final String FINISHED_MINING_FLIGHT_TRACE = "fly: добыча кончилась, возвращаю полёт";
   private static final String DISTANCE_FORMAT = "%.2f";
   private static final String FLIGHT_SELECTED_NAVIGATION_OPTION = "С fly";
   private static final long FLIGHT_FALLBACK_DURATION_MILLIS = 30000L;
   private static final long TRAIL_SAMPLE_INTERVAL_MILLIS = 100L;
   private static final double TRAIL_MINIMUM_SAMPLE_DISTANCE_SQUARED = 2.25;
   private static final double TRAIL_SAFE_TNT_DISTANCE = 15.0;
   private static final double TRAIL_MINIMUM_RETREAT_DISTANCE = 4.0;
   private static final String TRAIL_RETREAT_LOG_CATEGORY = "отлёт";
   private static final double RETREAT_DIRECTION_MINIMUM_LENGTH_SQUARED = 1.0E-4;
   private static final String FALLBACK_RETREAT_LOG_CATEGORY = "отлёт";
   private static final double FALLBACK_RETREAT_DISTANCE = 15.0;
   private static final String FLIGHT_RETREAT_START_LOG_CATEGORY = "отлёт";
   private static final String FLIGHT_RETREAT_START_TRACE = "fly: отлёт на 15 блоков назад по следу";
   private static final String RETREAT_EXPLOSION_LOG_CATEGORY = "отлёт";
   private static final double RETREAT_SAFE_TNT_DISTANCE = 15.0;
   private static final double RETREAT_ARRIVAL_DISTANCE = 3.0;
   private static final long RETREAT_TIMEOUT_MILLIS = 6000L;
   private static final String RETREAT_FINISHED_LOG_CATEGORY = "отлёт";
   private static final double RETREAT_FINISHED_SAFE_TNT_DISTANCE = 15.0;
   private static final double RETREAT_FINISHED_ARRIVAL_DISTANCE = 3.0;
   private static final String RETREAT_ARRIVED_DESCRIPTION = "дошёл";
   private static final String RETREAT_PROGRESS_LOG_KEY = "retreat";
   private static final long RETREAT_PROGRESS_LOG_INTERVAL_MILLIS = 500L;
   private static final String RETREAT_PROGRESS_LOG_CATEGORY = "отлёт";
   private static final double NEAR_WORK_POINT_X_CENTER = 0.5;
   private static final double NEAR_WORK_POINT_Z_CENTER = 0.5;
   private static final double WALK_MODE_EXIT_HORIZONTAL_DISTANCE = 20.0;
   private static final double WALK_MODE_EXIT_VERTICAL_DISTANCE = 7.0;
   private static final long WALK_MODE_UNSUPPORTED_GRACE_MILLIS = 600L;
   private static final double WALK_MODE_ENTER_HORIZONTAL_DISTANCE = 16.0;
   private static final double WALK_MODE_ENTER_VERTICAL_DISTANCE = 3.0;
   private static final long WALK_MODE_CHANGE_MINIMUM_INTERVAL_MILLIS = 2500L;
   private static final String WALK_MODE_CHANGE_LOG_CATEGORY = "режим";
   private static final String WALK_MODE_ENTER_DESCRIPTION = "перехожу на пеший режим";
   private static final String FLIGHT_MODE_RETURN_DESCRIPTION = "возвращаюсь в полёт";
   private static final long RECENT_SLOW_DIGGING_PATH_OBSTRUCTION_MILLIS = 1200L;
   private static final long HOTBAR_SYNC_WAIT_MILLIS = 120L;
   private static final String HOTBAR_SYNC_LOG_CATEGORY = "тнт";
   private static final double SETTLED_FACE_X_OFFSET = 0.45;
   private static final double SETTLED_FACE_Y_OFFSET = 0.45;
   private static final double SETTLED_FACE_Z_OFFSET = 0.45;
   private static final double MINIMUM_SETTLED_RAY_DISTANCE = 1.0E-4;
   private static final double MINIMUM_FACE_CENTER_COORDINATE = 0.15;
   private static final double MAXIMUM_FACE_CENTER_COORDINATE = 0.85;
   private static final String TNT_BREAK_RELEASE_LOG_CATEGORY = "тнт";
   private static final String TNT_BREAK_RELEASE_DESCRIPTION = "отпускаю копку (ABORT), как ваниль на отпускание ЛКМ";
   private static final double SUPPORT_CHECK_DEPTH = 0.35;
   private static final String FLIGHT_MODE_DISABLED_REASON = "режим fly выключен или полёт запрещён";
   private static final String NO_PLAYER_WORLD_FLIGHT_REASON = "нет игрока или мира";
   private static final String NOT_NETHER_FLIGHT_REASON = "не в аду";
   private static final String MINING_ON_DEBRIS_FLIGHT_REASON = "сижу на обломке и копаю";
   private static final String TNT_WALK_MODE_FLIGHT_REASON = "работаю с ТНТ / подхожу к площадке пешком";
   private static final String HUB_SAVE_WAIT_FLIGHT_REASON = "сохранение ресов / хаб / ожидание подключения";
   private static final String STALE_HUB_FLAG_LOG_KEY = "hub-stale";
   private static final long STALE_HUB_FLAG_LOG_INTERVAL_MILLIS = 5000L;
   private static final String STALE_HUB_FLAG_LOG_CATEGORY = "решение";
   private static final String FLYING_DECISION_DESCRIPTION = "лечу";
   private static final String UNKNOWN_FLIGHT_DECISION = "?";
   private static final String NO_SUPPORT_BLOCK_DESCRIPTION = "нет";
   private static final String CHANGED_FLIGHT_DECISION_LOG_CATEGORY = "решение";
   private static final String FLIGHT_DECISION_LOG_KEY = "decision";
   private static final long FLIGHT_DECISION_LOG_INTERVAL_MILLIS = 2000L;
   private static final String FLIGHT_DECISION_LOG_CATEGORY = "решение";
   private static final String FLIGHT_ERROR_LOG_CATEGORY = "режим";
   private static final String FLIGHT_UPDATE_FAILURE_DESCRIPTION = "updateFlight упал";
   private static final String ANARCHY_LOADING_DECISION_DESCRIPTION = "анархия ещё грузится";
   private static final String NO_ANARCHY_DECISION_DESCRIPTION = "не на анархии";
   private static final String NO_ANARCHY_LOG_KEY = "not-anarchy";
   private static final long NO_ANARCHY_LOG_INTERVAL_MILLIS = 5000L;
   private static final String NO_ANARCHY_LOG_CATEGORY = "режим";
   private static final String ANARCHY_LOADING_CHECK_DESCRIPTION = "анархия видна, но мир ещё грузится — проверок не делаю";
   private static final String NO_ANARCHY_CHECK_DESCRIPTION = "в сайдборде нет анархии — полёт и проверки предметов выключены";
   private static final String CANCELED_RETREAT_LOG_CATEGORY = "отлёт";
   private static final String SERVER_DENIED_FLIGHT_REASON = "сервер не даёт полёт";
   private static final String LOCAL_FLIGHT_TRACE_SUFFIX = " (право локальное)";
   private static final String FLIGHT_ENABLED_LOG_CATEGORY = "режим";
   private static final String LOCAL_FLIGHT_LOG_SUFFIX = " (право локальное)";
   private static final String SERVER_FLIGHT_LOG_SUFFIX = " (право от сервера)";
   private static final long SLOW_DIGGING_PAUSE_GRACE_MILLIS = 700L;
   private static final long SLOW_DIGGING_SUSTAINED_MILLIS = 1500L;
   private static final String GROUNDED_DIG_LOG_KEY = "dig-grounded";
   private static final long GROUNDED_DIG_LOG_INTERVAL_MILLIS = 1000L;
   private static final String GROUNDED_DIG_LOG_CATEGORY = "копка";
   private static final String AIR_DIG_LOG_KEY = "dig-air";
   private static final long AIR_DIG_LOG_INTERVAL_MILLIS = 1500L;
   private static final String AIR_DIG_LOG_CATEGORY = "решение";
   private static final String DIG_OVER_SUPPORT_LOG_CATEGORY = "решение";
   private static final long GROUND_DIG_TAKEOFF_DELAY_MILLIS = 1500L;
   private static final long UNSUPPORTED_TAKEOFF_DELAY_MILLIS = 700L;
   private static final String KEEP_GROUND_DIG_LOG_KEY = "dig-keep";
   private static final long KEEP_GROUND_DIG_LOG_INTERVAL_MILLIS = 1000L;
   private static final String KEEP_GROUND_DIG_LOG_CATEGORY = "решение";
   private static final String NEXT_GROUND_STEP_DESCRIPTION = " (падаю на следующую ступеньку)";
   private static final double TAKEOFF_Y_VELOCITY = 0.15;
   private static final String TAKEOFF_LOG_KEY = "takeoff";
   private static final long TAKEOFF_LOG_INTERVAL_MILLIS = 500L;
   private static final String TAKEOFF_LOG_CATEGORY = "режим";
   private static final String FLYING_ENABLED_LOG_CATEGORY = "режим";
   private static final double EMERGENCY_TRAP_RISE_VELOCITY = 0.6;
   private static final String EMERGENCY_TRAP_RISE_LOG_KEY = "escape-up";
   private static final long EMERGENCY_TRAP_RISE_LOG_INTERVAL_MILLIS = 400L;
   private static final String EMERGENCY_TRAP_RISE_LOG_CATEGORY = "движение";
   private static final long BURIED_FLIGHT_GRACE_MILLIS = 400L;
   private static final double BURIED_X_VELOCITY_SCALE = 0.3;
   private static final double BURIED_RISE_VELOCITY = 0.5;
   private static final double BURIED_Z_VELOCITY_SCALE = 0.3;
   private static final String BURIED_FLIGHT_LOG_KEY = "buried";
   private static final long BURIED_FLIGHT_LOG_INTERVAL_MILLIS = 500L;
   private static final String BURIED_FLIGHT_LOG_CATEGORY = "движение";
   private static final long MANUAL_LANDING_PATH_RESET_GRACE_MILLIS = 200L;
   private static final String PATH_GOAL_CHANGE_LOG_CATEGORY = "путь";
   private static final String GOAL_REACHED_PATH_SUFFIX = " ДО ЦЕЛИ";
   private static final String PATH_STATE_LOG_CATEGORY = "путь";
   private static final String PATH_FLIGHT_MODE_DESCRIPTION = "fly";
   private static final String PATH_WALK_MODE_DESCRIPTION = "пешком";
   private static final String CURRENT_GOAL_REACHED_PATH_SUFFIX = " В ЦЕЛИ";
   private static final String CURRENT_GOAL_NOT_REACHED_PATH_SUFFIX = " НЕ В ЦЕЛИ";
   private static final String CURRENT_PATH_GOAL_LOG_CATEGORY = "путь";
   private static final String NO_PATH_LOG_KEY = "nopath";
   private static final long NO_PATH_LOG_INTERVAL_MILLIS = 2000L;
   private static final String NO_PATH_LOG_CATEGORY = "путь";
   private static final String PATH_STATE_FAILURE_LOG_CATEGORY = "путь";
   private static final String PATH_STATE_FAILURE_DESCRIPTION = "не смог снять состояние пути";
   private static final String FLIGHT_DISABLED_TRACE = "fly: воздушные маршруты выключены, путь пересобираю";
   private static final String FLIGHT_DISABLED_LOG_CATEGORY = "режим";
   private static final String FLIGHT_DISABLED_DESCRIPTION = "воздушные маршруты ВЫКЛ, путь пересобираю";
   private static final String FLYING_DISABLED_LOG_CATEGORY = "режим";
   private static final String SERVER_GRANTED_FLIGHT_TRACE = "fly: сервер выдал право, возвращаюсь к полёту";
   private static final String SERVER_REVOKED_FLIGHT_REASON = "сервер снял право полёта";
   private static final String SET_GOAL_LOG_CATEGORY = "путь";
   private static final String SET_GOAL_FLIGHT_MODE_DESCRIPTION = "fly";
   private static final String SET_GOAL_WALK_MODE_DESCRIPTION = "пешком";
   private static final double INITIAL_UNBLOCKED_DEBRIS_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_ANY_DEBRIS_DISTANCE = Double.MAX_VALUE;
   private static final long DEBRIS_DEFERRAL_MILLIS = 20000L;
   private static final String DEFERRED_DEBRIS_LOG_CATEGORY = "копка";
   private static final long FAILED_DEBRIS_BLACKLIST_MILLIS = 10000L;
   private static final String FAILED_DEBRIS_LOG_CATEGORY = "копка";
   private static final String UNKNOWN_DEBRIS_DISTANCE_TEXT = "?";
   private static final String LAVA_FLIGHT_LOG_KEY = "lava-fly";
   private static final long LAVA_FLIGHT_LOG_INTERVAL_MILLIS = 2000L;
   private static final String LAVA_FLIGHT_LOG_CATEGORY = "обломок";
   private static final String LAVA_FLIGHT_RECOVERY_DESCRIPTION = "в лаве, но режим fly — выбираюсь сам, хорус не трогаю";
   private static final String INTENTIONAL_LAVA_LOG_KEY = "lava-work";
   private static final long INTENTIONAL_LAVA_LOG_INTERVAL_MILLIS = 2000L;
   private static final String INTENTIONAL_LAVA_LOG_CATEGORY = "обломок";
   private static final String INTENTIONAL_LAVA_WORK_DESCRIPTION = "в лаве намеренно (полёт+огнестойка) — утопление не считаю";
   private static final long FULL_LAVA_IMMERSION_TIMEOUT_MILLIS = 3000L;
   private static final String LAVA_NO_CHORUS_STATUS = "Утонул в лаве, а хоруса нет — /rtp nether";
   private static final String LAVA_NO_CHORUS_RTP_COMMAND = "/rtp nether";
   private static final String LAVA_CHORUS_RECOVERY_STATUS = "Утонул в лаве, ем хорус";
   private static final double EXPLOSION_VISIBILITY_TIMEOUT_MILLIS = 9000.0;
   private static final String EXPLOSION_VISIBILITY_TIMEOUT_TRACE = "взрыва не видно 9 с от прихода — иду по старому отсчёту";
   private static final double EXPLOSION_FIXED_WAIT_MILLIS = 4000.0;
   private static final String EXPLOSION_SCAN_DEBRIS_TRACE = "взрыв отгремел — форсирую скан обломков";
   private static final double PRIMED_TNT_BOUNDS_X_EXPANSION = 2.5;
   private static final double PRIMED_TNT_BOUNDS_Y_EXPANSION = 2.0;
   private static final double PRIMED_TNT_BOUNDS_Z_EXPANSION = 2.5;
   private static final double PRIMED_TNT_BOUNDS_DOWNWARD_EXPANSION = -8.0;
   private static final long MISSING_TNT_IGNITION_TIMEOUT_MILLIS = 1500L;
   private static final double TNT_IGNITION_TIMEOUT_MILLIS = 20000.0;
   private static final double TNT_IGNITION_MAXIMUM_DISTANCE_SQUARED = 20.0;
   private static final String ANARCHY_COMMAND_PREFIX = "/an";
   private static final double FOREIGN_TNT_SCAN_RADIUS = 70.0;
   private static final String FOREIGN_TNT_HUB_COMMAND = "/hub";
   private static final double ENTITY_TNT_BOUNDS_EXPANSION = 2.0;
   private static final double FOREIGN_TNT_FIXED_COOLDOWN_MILLIS = 10000.0;
   private static final double STUCK_MAXIMUM_PROGRESS_DISTANCE = 3.0;
   private static final long RECENT_BLOCK_BREAK_WINDOW_MILLIS = 5000L;
   private static final float BUSY_ATTACK_STRENGTH_THRESHOLD = 0.98F;
   private static final double STUCK_PATH_RESET_WAIT_MILLIS = 3000.0;
   private static final String STUCK_PATH_RESET_LOG_CATEGORY = "xray";
   private static final double STUCK_BLACKLIST_WAIT_MILLIS = 5000.0;
   private static final String STUCK_BLACKLIST_LOG_CATEGORY = "xray";
   private static final double UNSUPPORTED_STUCK_ESCAPE_WAIT_MILLIS = 14000.0;
   private static final double ABSOLUTE_STUCK_TIMEOUT_MILLIS = 60000.0;
   private static final double INACTIVE_MINING_STUCK_TIMEOUT_MILLIS = 20000.0;
   private static final String UNSUPPORTED_STUCK_ESCAPE_TRACE = "залип в яме (в воздухе, откаты сервера) — спасаюсь досрочно";
   private static final double NEARBY_MONSTER_RADIUS = 4.0;
   private static final String STUCK_RESET_RTP_COMMAND = "/rtp nether";
   private static final long CANCEL_MINING_LOG_INTERVAL_MILLIS = 500L;
   private static final String CANCEL_MINING_LOG_CATEGORY = "путь";
   private static final long STOP_PATH_MINING_LOG_INTERVAL_MILLIS = 500L;
   private static final String STOP_PATH_MINING_LOG_CATEGORY = "путь";
   private static final double INACTIVE_AUTOMATION_STOP_INTERVAL_MILLIS = 1000.0;
   private static final String INACTIVE_AUTOMATION_STOP_LOG_CATEGORY = "xray";
   private static final String TELEGRAM_STATUS_SELECTED_OPTION = "Остальное";
   private static final double RTP_RESET_WAIT_MILLIS = 1500.0;
   private static final double LAVA_PROGRESS_DISTANCE = 2.0;
   private static final double LAVA_STUCK_TIMEOUT_MILLIS = 8000.0;
   private static final String LAVA_STUCK_NO_CHORUS_STATUS = "Залип в лаве 8с, а хоруса нет — /rtp nether";
   private static final String LAVA_STUCK_NO_CHORUS_RTP_COMMAND = "/rtp nether";
   private static final String LAVA_STUCK_CHORUS_STATUS = "Залип в лаве 8с, ем хорус";
   private static final double DEBRIS_SEARCH_TIMEOUT_MILLIS = 4000.0;
   private static final String DEBRIS_SEARCH_TIMEOUT_TRACE = "после взрыва обломков не нашлось за 4с — начинаю цикл заново";
   private static final String TELEGRAM_POTION_COUNT_PREFIX = "\nКол-во Огнестойкости: ";
   private static final String TELEGRAM_POTION_COUNT_SEPARATOR = " ";
   private static final String TELEGRAM_PICKAXE_COUNT_PREFIX = "\nКол-во Кирок: ";
   private static final String TELEGRAM_PICKAXE_COUNT_SEPARATOR = " ";
   private static final String TELEGRAM_TNT_SELECTED_OPTION = "Кол-во ТНТ";
   private static final String TELEGRAM_TNT_COUNT_PREFIX = "\nКол-во ТНТ: ";
   private static final String TELEGRAM_TNT_COUNT_SEPARATOR = " ";
   private static final String TELEGRAM_DEBRIS_SELECTED_OPTION = "Кол-во облм";
   private static final String TELEGRAM_DEBRIS_COUNT_PREFIX = "\nКол-во обломков в инвентаре: ";
   private static final String TELEGRAM_DEBRIS_COUNT_SEPARATOR = " ";
   private static final String TELEGRAM_ACCOUNT_SELECTED_OPTION = "Ник аккаунта";
   private static final String TELEGRAM_ACCOUNT_PREFIX = "\nАккаунт: ||";
   private static final String TELEGRAM_ACCOUNT_SPOILER_SUFFIX = "||";
   private static final String TELEGRAM_ANARCHY_PREFIX = "\nАнархия: ";
   private static final String TELEGRAM_ANARCHY_SEPARATOR = " ";
   private static final String MISSING_TNT_STATUS = "Нет ТНТ в инвентаре, ливаю в хаб";
   private static final String MISSING_TNT_HUB_COMMAND = "/hub";
   private static final String WORK_POINT_DISTANCE_FORMAT = "%.0f";
   private static final double WORK_POINT_SEARCH_RTP_WAIT_MILLIS = 10000.0;
   private static final String WORK_POINT_SEARCH_RTP_COMMAND = "rtp nether";
   private static final double FORWARD_WALK_X_DISTANCE = 50.0;
   private static final double FORWARD_WALK_Z_DISTANCE = 50.0;
   private static final double FORWARD_WALK_ARRIVAL_DISTANCE_SQUARED = 16.0;
   private static final double FORWARD_WALK_PATH_END_WAIT_MILLIS = 1500.0;
   private static final double FORWARD_WALK_TIMEOUT_MILLIS = 20000.0;
   private static final double WORK_POINT_ARRIVAL_DISTANCE_SQUARED = 8.0;
   private static final String TNT_ARRIVAL_PAUSE_KEY = "tnt-arrive";
   private static final long TNT_ARRIVAL_PAUSE_MINIMUM_MILLIS = 120L;
   private static final long TNT_ARRIVAL_PAUSE_MAXIMUM_MILLIS = 420L;
   private static final String PAUSE_LOOK_AROUND_TRACE_SUFFIX = ", осматриваюсь";
   private static final float IDLE_LOOK_MINIMUM_HEALTH = 14.0F;
   private static final double IDLE_LOOK_MINIMUM_TARGET_DISTANCE_SQUARED = 36.0;
   private static final double IDLE_LOOK_MINIMUM_HORIZONTAL_SPEED_SQUARED = 0.010000000000000002;
   private static final double IDLE_LOOK_MONSTER_RADIUS = 10.0;
   private static final String UNUSABLE_TNT_POINT_LOG_CATEGORY = "тнт";
   private static final String UNSUPPORTED_TNT_POINT_SUFFIX = " без пола";
   private static final String LAVA_TNT_POINT_SUFFIX = " в лаве";
   private static final double LAVA_TNT_POINT_RETRY_MILLIS = 5000.0;
   private static final double UNSUPPORTED_TNT_POINT_RETRY_MILLIS = 20000.0;
   private static final String TNT_POINT_REPLACEMENT_LOG_CATEGORY = "тнт";
   private static final String LAVA_TNT_POINT_REPLACEMENT_LOG_CATEGORY = "тнт";
   private static final String TNT_PLACED_LOG_CATEGORY = "тнт";
   private static final String TNT_PLACEMENT_WAIT_LOG_KEY = "tnt-place";
   private static final long TNT_PLACEMENT_WAIT_LOG_INTERVAL_MILLIS = 1000L;
   private static final String TNT_PLACEMENT_WAIT_LOG_CATEGORY = "тнт";
   private static final double TNT_AIR_BREAK_REACH_SQUARED = 20.25;
   private static final String TNT_AIR_BREAK_SLOT_LOG_KEY = "tnt-airbreak-slot";
   private static final long TNT_AIR_BREAK_SLOT_LOG_INTERVAL_MILLIS = 1000L;
   private static final String TNT_AIR_BREAK_SLOT_LOG_CATEGORY = "тнт";
   private static final String TNT_AIR_BREAK_SLOT_WAIT_DESCRIPTION = "жду, пока сервер узнает о кирке — бить рано";
   private static final String TNT_AIR_BREAK_LOG_KEY = "tnt-airbreak";
   private static final long TNT_AIR_BREAK_LOG_INTERVAL_MILLIS = 500L;
   private static final String TNT_AIR_BREAK_LOG_CATEGORY = "тнт";
   private static final String TNT_AIR_BREAK_AIM_LOG_KEY = "tnt-airbreak-wait";
   private static final long TNT_AIR_BREAK_AIM_LOG_INTERVAL_MILLIS = 1000L;
   private static final String TNT_AIR_BREAK_AIM_LOG_CATEGORY = "тнт";
   private static final String TNT_AIR_BREAK_AIM_WAIT_DESCRIPTION = "навожусь на блок под ТНТ — вслепую не бью";
   private static final double TNT_AIR_PLACE_REACH_SQUARED = 20.25;
   private static final String TNT_AIR_PLACE_SLOT_LOG_KEY = "tnt-airplace-slot";
   private static final long TNT_AIR_PLACE_SLOT_LOG_INTERVAL_MILLIS = 2000L;
   private static final String TNT_AIR_PLACE_SLOT_LOG_CATEGORY = "тнт";
   private static final String TNT_BUILDER_STOP_LOG_CATEGORY = "тнт";
   private static final String TNT_BUILDER_STOP_DESCRIPTION = "глушу строителя: клетка готова, ставлю с воздуха сам";
   private static final String TNT_AIR_PLACE_SLOT_WAIT_LOG_KEY = "tnt-airplace-slotwait";
   private static final long TNT_AIR_PLACE_SLOT_WAIT_LOG_INTERVAL_MILLIS = 1000L;
   private static final String TNT_AIR_PLACE_SLOT_WAIT_LOG_CATEGORY = "тнт";
   private static final String TNT_AIR_PLACE_SLOT_WAIT_DESCRIPTION = "жду, пока сервер узнает о ТНТ в руке";
   private static final long TNT_AIR_PLACE_CLICK_INTERVAL_MILLIS = 300L;
   private static final String TNT_AIR_PLACE_LOG_KEY = "tnt-airplace";
   private static final long TNT_AIR_PLACE_LOG_INTERVAL_MILLIS = 400L;
   private static final String TNT_AIR_PLACE_LOG_CATEGORY = "тнт";
   private static final String TNT_AIR_PLACE_AIM_LOG_KEY = "tnt-airplace-wait";
   private static final long TNT_AIR_PLACE_AIM_LOG_INTERVAL_MILLIS = 1000L;
   private static final String TNT_AIR_PLACE_AIM_LOG_CATEGORY = "тнт";
   private static final String TNT_NO_HIT_FACE_DESCRIPTION = "нет";
   private static final String TNT_SCHEMATIC_NAME = "britvo";
   private static final String IDLE_MINING_LOG_KEY = "whynot";
   private static final long IDLE_MINING_LOG_INTERVAL_MILLIS = 1000L;
   private static final String IDLE_MINING_LOG_CATEGORY = "копка";
   private static final double IDLE_MINING_TRACE_INTERVAL_MILLIS = 1000.0;
   private static final String IDLE_MINING_TRACE_LOG_CATEGORY = "xray";
   private static final String ALL_PICKAXES_BROKEN_STATUS = "Все кирки сломались, ливаю в хаб";
   private static final String ALL_PICKAXES_BROKEN_HUB_COMMAND = "/hub";
   private static final long MENDING_BASE_INTERVAL_MILLIS = 200000L;
   private static final long MENDING_JITTER_MILLIS = 160000L;
   private static final int MENDING_FIXED_INTERVAL_MILLIS = 200000;
   private static final long MINING_TARGET_START_GUARD_MILLIS = 2500L;
   private static final double MINING_LANDING_WAIT_MILLIS = 1500.0;
   private static final double MAXIMUM_DEBRIS_MINING_DISTANCE = 70.0;
   private static final String PICKAXE_ITEM_MARKER = "pickaxe";
   private static final String MINING_START_LOG_CATEGORY = "копка";
   private static final int UNLIMITED_DEBRIS_MINING_COUNT = Integer.MAX_VALUE;
   private static final String MINING_START_TRACE_CATEGORY = "xray";
   private static final String MINING_START_DISTANCE_FORMAT = "%.1f";
   private static final String AIR_MINING_START_LOG_CATEGORY = "копка";
   private static final String FAR_MINING_TARGET_DISTANCE_FORMAT = "%.1f";
   private static final String MINING_WAIT_LANDING_REASON = "жду приземления перед стартом добычи";
   private static final String MINING_UNSAFE_LAVA_REASON = "над обломком лава, а огнестойки нет — выбрасываю цель";
   private static final String PICKAXES_BROKEN_DURING_MINING_STATUS = "Все кирки сломались во время копания, ливаю в хаб";
   private static final String PICKAXES_BROKEN_DURING_MINING_HUB_COMMAND = "/hub";
   private static final double FINISHED_MINING_TARGET_DISTANCE_SQUARED = 4.0;
   private static final String FINISHED_DEBRIS_MINING_LOG_CATEGORY = "копка";
   private static final String MINING_SWING_START_LOG_CATEGORY = "копка";
   private static final String UNKNOWN_LANDING_TO_SWING_DELAY = "?";
   private static final String MINING_PROGRESS_LOG_KEY = "mining";
   private static final long MINING_PROGRESS_LOG_INTERVAL_MILLIS = 1000L;
   private static final String MINING_PROGRESS_LOG_CATEGORY = "копка";
   private static final double NEARBY_DEBRIS_MAXIMUM_DISTANCE_SQUARED = 576.0;
   private static final double DEBRIS_DROP_SCAN_RADIUS = 10.0;
   private static final String IGNITION_MISSING_LIGHTER_STATUS = "Нет огнива в инвентаре, ливаю в хаб";
   private static final String IGNITION_MISSING_LIGHTER_HUB_COMMAND = "/hub";
   private static final long LIGHTER_SYNC_MINIMUM_DELAY_MILLIS = 140L;
   private static final long LIGHTER_SYNC_MAXIMUM_DELAY_MILLIS = 380L;
   private static final long LIGHTER_SYNC_FIXED_DELAY_MILLIS = 100L;
   private static final double HUMANIZED_IGNITION_CLICK_INTERVAL_MILLIS = 1000.0;
   private static final double FALLBACK_IGNITION_CLICK_INTERVAL_MILLIS = 1000.0;
   private static final String AIR_IGNITION_HIT_DESCRIPTION = "воздух";
   private static final double PLACEMENT_PRIMED_TNT_SCAN_RADIUS = 2.0;
   private static final String SAVE_ANARCHY_NON_DIGITS_PATTERN = "\\D";
   private static final double INITIAL_SAVE_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String MISSING_SAVE_ANARCHY_STATUS = "Не задана анка сейва, отмена";
   private static final double SAVE_ANARCHY_TRANSITION_DISTANCE = 32.0;
   private static final long SAVE_ANARCHY_LOAD_BASE_WAIT_MILLIS = 8000L;
   private static final long SAVE_ANARCHY_LOAD_JITTER_MILLIS = 2400L;
   private static final double SAVE_ANARCHY_LOAD_FIXED_WAIT_MILLIS = 8000.0;
   private static final double SAVE_ANARCHY_ARRIVAL_MOVEMENT_DISTANCE = 2.0;
   private static final double SAVE_ANARCHY_SETTLE_FIXED_WAIT_MILLIS = 2500.0;
   private static final long INITIAL_SAVE_CHEST_CLICK_ELAPSED_MILLIS = 10000L;
   private static final double SAVE_CHEST_LOAD_TIMEOUT_MILLIS = 20000.0;
   private static final String SAVE_CHEST_LOAD_TIMEOUT_STATUS = "Сундук не прогрузился за 20 с, возвращаюсь без сейва";
   private static final long SAVE_CHEST_FACE_FALLBACK_WAIT_MILLIS = 2500L;
   private static final double HUMANIZED_SAVE_CHEST_CLICK_INTERVAL_MILLIS = 10000.0;
   private static final String HUMANIZED_SAVE_CHEST_TIMEOUT_STATUS = "Сундук не открылся за 30 с, возвращаюсь";
   private static final String SAVE_CHEST_FACE_FALLBACK_TRACE = "сундук сейва: луч не сходится 2.5 с — кликаю по грани, как раньше";
   private static final double FIXED_SAVE_CHEST_CLICK_INTERVAL_MILLIS = 10000.0;
   private static final String FIXED_SAVE_CHEST_TIMEOUT_STATUS = "Сундук не открылся за 30 с, возвращаюсь";
   private static final long DEPOSIT_MENU_INITIAL_CHEST_ELAPSED_MILLIS = 10000L;
   private static final String DEPOSIT_CHEST_NO_SPACE_STATUS = "Нет места в сундуке, завершаю сейв";
   private static final String DEPOSIT_CHEST_FILLED_STATUS = "Сундук переполнен во время сейва";
   private static final String DEPOSIT_CARRIED_ITEM_NO_SPACE_STATUS = "Нет места в сундуке, завершаю сейв";
   private static final String EMPTY_DEPOSIT_COMPLETED_STATUS = "Сейв завершён, класть было нечего";
   private static final double SAVE_RETURN_TRANSITION_DISTANCE = 32.0;
   private static final long SAVE_RETURN_LOAD_BASE_WAIT_MILLIS = 8000L;
   private static final long SAVE_RETURN_LOAD_JITTER_MILLIS = 2400L;
   private static final double SAVE_RETURN_LOAD_FIXED_WAIT_MILLIS = 8000.0;
   private static final double SAVE_RETURN_ARRIVAL_MOVEMENT_DISTANCE = 2.0;
   private static final double SAVE_RETURN_SETTLE_FIXED_WAIT_MILLIS = 2500.0;
   private static final double SAVE_RETURN_TIMEOUT_MILLIS = 12000.0;
   private static final double INITIAL_NEAREST_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String SCOREBOARD_TITLE_PREFIX = "[title=";
   private static final String SCOREBOARD_TITLE_SUFFIX = "]";
   private static final String SCOREBOARD_OBJECTIVE_SEPARATOR = "|";
   private static final String SCOREBOARD_OBJECTIVES_PREFIX = " objs=";
   private static final long SAVE_DEBUG_LOG_INTERVAL_MILLIS = 1000L;
   private static final double UNKNOWN_TRANSITION_START_DISTANCE = -1.0;
   private static final double UNKNOWN_LAST_ANARCHY_ARRIVAL_DISTANCE = -1.0;
   private static final String TRANSITION_START_DISTANCE_FORMAT = "%.1f";
   private static final String LAST_ANARCHY_ARRIVAL_DISTANCE_FORMAT = "%.1f";
   private static final long SAVE_RETURN_SETTLE_MINIMUM_MILLIS = 2000L;
   private static final long SAVE_RETURN_SETTLE_MAXIMUM_MILLIS = 3200L;
   private static final long SAVE_ANARCHY_SETTLE_MINIMUM_MILLIS = 2000L;
   private static final long SAVE_ANARCHY_SETTLE_MAXIMUM_MILLIS = 3200L;
   private static final long CALLING_METHOD_STACK_SKIP = 2L;
   private static final String UNKNOWN_CALLING_METHOD_NAME = "?";
   private static final long FOREIGN_TNT_COOLDOWN_MINIMUM_MILLIS = 8500L;
   private static final long FOREIGN_TNT_COOLDOWN_MAXIMUM_MILLIS = 12500L;
   private static final long HUB_RETRY_MINIMUM_WAIT_MILLIS = 2600L;
   private static final long HUB_RETRY_MAXIMUM_WAIT_MILLIS = 3800L;
   private static final long HUB_RETURN_MINIMUM_WAIT_MILLIS = 1600L;
   private static final long HUB_RETURN_MAXIMUM_WAIT_MILLIS = 2800L;
   private static final String HIDDEN_SCORE_OWNER_PREFIX = "#";
   private static final String FLIGHT_SPEED_VISIBLE_MODE = "С fly";

   private static String formatDistance(double distance) {
      return String.format(Locale.ROOT, DISTANCE_FORMAT, distance);
   }

   @Override
   public void onEnabled() {
      this.synchronizeOwnerSnapshot();
      super.onEnabled();
      if (!BaritoneAPI.getSettings().allowWalkOnMagmaBlocks.value) {
         BaritoneAPI.getSettings().allowWalkOnMagmaBlocks.value = true;
      }

      if (!BaritoneAPI.getSettings().assumeSafeWalk.value) {
         BaritoneAPI.getSettings().assumeSafeWalk.value = false;
      }

      if (BaritoneAPI.getSettings().blockPlacementPenalty.value.intValue() != 3) {
         BaritoneAPI.getSettings().blockPlacementPenalty.value = BLOCK_PLACEMENT_PENALTY;
      }

      this.setBaritoneAllowBreak(true);
      BaritoneAPI.getSettings().allowPlace.value = true;
      BaritoneAPI.getSettings().allowInventory.value = true;
      sg.BaritoneDefaults.restoreGlobal();
      Settings settings = Baritone.settings();
      settings.allowParkour.value = false;
      settings.allowParkourPlace.value = false;
      settings.maxFallHeightNoWater.value = 10;
      settings.maxFallHeightBucket.value = 0;
      settings.allowDownward.value = true;
      settings.assumeWalkOnLava.value = false;
      settings.legitMine.value = false;
      settings.exploreForBlocks.value = true;
      settings.minYLevelWhileMining.value = 2;
      settings.maxYLevelWhileMining.value = 125;
      BaritoneAPI.getSettings().blacklistClosestOnFailure.value = true;
      BaritoneAPI.getSettings().freeLook.value = true;
      BaritoneAPI.getSettings().blockFreeLook.value = true;
      Baritone.settings().failureTimeoutMS.value = INITIAL_PATH_FAILURE_TIMEOUT_MILLIS;
      Baritone.settings().planAheadFailureTimeoutMS.value = INITIAL_PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS;
      settings.smoothLook.value = true;
      settings.smoothLookTicks.value = 5;
      settings.smoothLookSpeed.value = SMOOTH_LOOK_SPEED;
      this.resetWorkflow();
      this.completionActionPending = false;
      this.currentBalance = 0;
      this.flightFallback = false;
      this.flightFallbackStartedMillis = 0L;
      if (this.isFlightNavigationSelected() && !this.hasFlightPermission()) {
         ClientChat.send("§e[Xray] " + this.getCurrentAccountName() + ": режим «С fly» выбран, но сервер полёт не даёт — начну без него");
      }

      String firstAnarchyCommand = this.getConfiguredAnarchyCommand(true);
      String secondAnarchyCommand = this.getConfiguredAnarchyCommand(false);
      String firstAnarchyDigits = firstAnarchyCommand.replaceAll(FIRST_ANARCHY_NON_DIGITS_PATTERN, "");
      String secondAnarchyDigits = secondAnarchyCommand.replaceAll(SECOND_ANARCHY_NON_DIGITS_PATTERN, "");
      if (firstAnarchyDigits.equals(secondAnarchyDigits)) {
         ClientChat.send(ANARCHY_CONFIGURATION_WARNING);
         this.revokeCurrentOwner();
         this.setEnabled(false);
      }

      if (this.telegramSetting.getValue()
         && (sg.DisabledTelegramSender.botToken == null || sg.DisabledTelegramSender.botToken.isEmpty() || sg.DisabledTelegramSender.clientId == null || sg.DisabledTelegramSender.clientId.isEmpty())) {
         ClientChat.send(TELEGRAM_CONFIGURATION_HELP);
      }

      if (mc.options.pauseOnLostFocus) {
         mc.options.pauseOnLostFocus = false;
      }

      if (this.saveResourcesSetting.getValue() && this.getSaveAnarchyDigits().isEmpty()) {
         ClientChat.send(SAVE_ANARCHY_CONFIGURATION_WARNING);
         this.revokeCurrentOwner();
         this.setEnabled(false);
      }
   }

   private ItemStack getPreferredPickaxeStack() {
      if (mc.player == null) {
         return ItemStack.EMPTY;
      } else {
         ItemStack mainHandStack = mc.player.getMainHandItem();
         if (mainHandStack.getItem() != Items.NETHERITE_PICKAXE && mainHandStack.getItem() != Items.DIAMOND_PICKAXE) {
            ItemStack fallbackStack = mc.player.getInventory().getItem(1);
            return fallbackStack.getItem() != Items.NETHERITE_PICKAXE && fallbackStack.getItem() != Items.DIAMOND_PICKAXE
               ? mainHandStack
               : fallbackStack;
         } else {
            return mainHandStack;
         }
      }
   }

   private void recordMiningAction() {
      this.inventoryActionTimer.reset();
      if (MiningHumanBehaviorController.PACED_CLICKS_ENABLED) {
         this.miningHumanBehaviorController.scheduleInteractionDelay();
      }
   }

   private boolean isEntityNearTnt(Entity entity) {
      if (this.tntPosition != null) {
         AABB tntBounds = new AABB(this.tntPosition).inflate(ENTITY_TNT_BOUNDS_EXPANSION);
         return tntBounds.contains(entity.position());
      } else {
         return false;
      }
   }

   private int findEmptyChestSlot(ChestMenu menu) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container == menu.getContainer() && slot.getItem().isEmpty()) {
            return slotIndex;
         }
      }

      return -1;
   }

   private void logPathStateChanges() {
      if (sg.FlightDebugLog.isEnabled() && mc.player != null) {
         try {
            IBaritone baritone = this.getCurrentBaritone();
            if (baritone == null) {
               return;
            }

            IPathingBehavior pathing = baritone.getPathingBehavior();
            String goalText = String.valueOf(pathing.getGoal());
            if (!goalText.equals(this.lastLoggedGoalText)) {
               this.lastLoggedGoalText = goalText;
               sg.FlightDebugLog.log(
                  this.getCurrentAccountName(),
                  PATH_GOAL_CHANGE_LOG_CATEGORY,
                  "цель баритона: " + goalText + " (стадия=" + this.activeState + " поз=" + mc.player.blockPosition().toShortString() + ")"
               );
            }

            boolean isPathing = pathing.isPathing();
            if (isPathing != this.lastLoggedPathing) {
               this.lastLoggedPathing = isPathing;
               if (isPathing) {
                  int pathLength = -1;
                  String pathDestinationState = "";
                  IPathExecutor currentExecutor = pathing.getCurrent();
                  Goal currentGoal = pathing.getGoal();
                  if (currentExecutor != null && currentExecutor.getPath() != null) {
                     pathLength = currentExecutor.getPath().length();
                     BetterBlockPos destination = currentExecutor.getPath().getDest();
                     if (currentGoal != null && destination != null) {
                        pathDestinationState = currentGoal.isInGoal(
                              destination.x, destination.y, destination.z
                           )
                           ? GOAL_REACHED_PATH_SUFFIX
                           : " ЧАСТИЧНЫЙ (обрыв в "
                              + destination.x
                              + ","
                              + destination.y
                              + ","
                              + destination.z
                              + ")";
                     }
                  }

                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     PATH_STATE_LOG_CATEGORY,
                     "построен: сегментов="
                        + pathLength
                        + pathDestinationState
                        + " цель="
                        + pathing.getGoal()
                        + " режим="
                        + (this.isFlightNavigationSelected() ? PATH_FLIGHT_MODE_DESCRIPTION : PATH_WALK_MODE_DESCRIPTION)
                        + " поз="
                        + mc.player.blockPosition().toShortString()
                  );
               } else {
                  Goal finishedGoal = pathing.getGoal();
                  BlockPos playerPosition = mc.player.blockPosition();
                  String arrivalState = finishedGoal == null
                     ? ""
                     : (
                        finishedGoal.isInGoal(
                              playerPosition.getX(), playerPosition.getY(), playerPosition.getZ()
                           )
                           ? CURRENT_GOAL_REACHED_PATH_SUFFIX
                           : CURRENT_GOAL_NOT_REACHED_PATH_SUFFIX
                     );
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     CURRENT_PATH_GOAL_LOG_CATEGORY,
                     "кончился"
                        + arrivalState
                        + ": цель="
                        + pathing.getGoal()
                        + " поз="
                        + playerPosition.toShortString()
                        + " стадия="
                        + this.activeState
                  );
               }
            }

            if (!isPathing && pathing.getGoal() != null && pathing.getInProgress().isEmpty()) {
               sg.FlightDebugLog.logRateLimited(
                  NO_PATH_LOG_KEY,
                  NO_PATH_LOG_INTERVAL_MILLIS,
                  this.getCurrentAccountName(),
                  NO_PATH_LOG_CATEGORY,
                  "цель "
                     + pathing.getGoal()
                     + " есть, а пути нет и расчёт не идёт (стадия="
                     + this.activeState
                     + " летит="
                     + mc.player.getAbilities().flying
                     + " земля="
                     + mc.player.onGround()
                     + ")"
               );
            }
         } catch (Throwable pathStateFailure) {
            sg.FlightDebugLog.logError(this.getCurrentAccountName(), PATH_STATE_FAILURE_LOG_CATEGORY, PATH_STATE_FAILURE_DESCRIPTION, pathStateFailure);
         }
      }
   }

   private static void restoreSavedFrameRateLimit() {
      if (frameRateLimitOwner != null) {
         if (savedFrameRateLimit != -1) {
            mc.options.framerateLimit().set(savedFrameRateLimit);
         }

         frameRateLimitOwner = null;
         savedFrameRateLimit = -1;
      }
   }

   private void cancelItemUseWorkflow() {
      if (this.useItem != null) {
         this.setUsingItem(false, this.getItemUseHand());
         this.useItem = null;
         this.itemUseStartedMillis = 0L;
         this.itemUseDeadlineMillis = 0L;
         this.itemUseHotbarSlot = -1;
         this.correctItemSeen = false;
         this.itemUseWasActive = false;
      }
   }

   private void finishCurrentOwner() {
      BotSessionManager manager = BotSessionManager.getInstance();
      this.logTrace("СНИМАЮ модуль с аккаунта. Стадия=" + this.activeState + " " + this.describeAutomationState());
      this.releaseOwnedAutomation();
      manager.setCurrentSessionModuleEnabled(this, false);
      int remainingOwnerCount = manager.countModuleOwners(this.getName());
      if (remainingOwnerCount > 0) {
         ClientChat.send("§7[Xray] " + this.getCurrentAccountName() + ": закончил, продолжают ещё " + remainingOwnerCount);
      } else {
         this.performCompletionPowerAction();
      }
   }

   private void enterExplosionWait() {
      this.activeState = XrayBaritone.State.WAITING_BABAH;
   }

   private void tickHubCommandRetries() {
      if ((MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.hubCommandRetryTimer.hasElapsedCached(() -> this.miningHumanBehaviorController.sampleTriangularDelay(HUB_RETRY_MINIMUM_WAIT_MILLIS, HUB_RETRY_MAXIMUM_WAIT_MILLIS)) : this.hubCommandRetryTimer.hasElapsedAtLeast(HUB_COMMAND_RETRY_WAIT_MILLIS))
         && this.pendingHubRetry
         && !BossHealthOverlay.isHub) {
         if (this.hubCommandAttempts < this.hubCommandAttemptLimit) {
            this.hubCommandAttempts++;
            this.hubCommandRetryTimer.reset();
            this.sendSessionChatOrCommand(HUB_RETRY_COMMAND);
         } else {
            this.pendingHubRetry = false;
            this.hubCommandAttempts = 0;
            this.hubTransitionPlanned = false;
            this.friendDetected = false;
            this.staffDetected = false;
         }
      }

      if (this.pendingHubRetry && BossHealthOverlay.isHub && mc.level.dimension() == Level.OVERWORLD) {
         this.pendingHubRetry = false;
         this.hubCommandAttempts = 0;
         this.enterHubCooldown(HUB_TRANSITION_SUCCESS_REASON, false);
      }
   }

   private void tickAnarchyReturnFromHub() {
      if (this.activeState == XrayBaritone.State.WAITING_HUB
         && (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.hubWaitTimer.hasElapsedCached(() -> this.miningHumanBehaviorController.sampleTriangularDelay(HUB_RETURN_MINIMUM_WAIT_MILLIS, HUB_RETURN_MAXIMUM_WAIT_MILLIS)) : this.hubWaitTimer.hasElapsedAtLeast(HUB_RETURN_WAIT_MILLIS))) {
         String anarchyDigits = this.currentAnarchyDigits;
         if (anarchyDigits.isEmpty()) {
            anarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true));
         }

         this.stateAfterHub = XrayBaritone.State.WAITING_HUB;
         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.anarchyJoinTimer.hasElapsedRandomized(ANARCHY_JOIN_BASE_DELAY_MILLIS, ANARCHY_JOIN_JITTER_MILLIS) : this.anarchyJoinTimer.hasElapsed(ANARCHY_JOIN_FIXED_DELAY_MILLIS, true)) {
            this.sendSessionChatOrCommand("/an" + anarchyDigits);
         }

         this.waitingAnarchyJoin = true;
      }

      if (this.activeState == XrayBaritone.State.WAITING_BABAH && this.waitingAnarchyJoin && !BossHealthOverlay.isHub && mc.level.dimension() == Level.NETHER) {
         this.waitingAnarchyJoin = false;
         this.expectedHubGuard = false;
      }
   }

   public static void shutdownComputer() throws IOException {
      if (BotSessionManager.getInstance().isContextSwapped()) {
         ClientChat.send(BACKGROUND_SHUTDOWN_BLOCKED_WARNING);
      } else {
         new ProcessBuilder(SHUTDOWN_EXECUTABLE, SHUTDOWN_SWITCH, SHUTDOWN_TIME_SWITCH, SHUTDOWN_DELAY_ARGUMENT).start();
      }
   }

   private void tickTntPlacement() {
      this.refreshDebrisTargets();
      if (this.hasNearbyDebrisTarget()) {
         this.savedResumePosition = this.workPoint;
         this.resumeState = XrayBaritone.State.PLACE_TNT;
         this.stopPathingAndMining();
         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else if (this.tntPosition == null) {
         this.activeState = XrayBaritone.State.FIND_TNT_POINT;
      } else {
         boolean lavaAtTnt = this.isFlightNavigationSelected() && mc.player != null && (this.isLavaAt(this.tntPosition) || this.isLavaAt(this.tntPosition.above()));
         if (this.isFlightNavigationSelected() && mc.level != null) {
            BlockPos missingFloorPosition = this.tntPosition.below();
            boolean missingFloor = mc.level
               .getBlockState(missingFloorPosition)
               .getCollisionShape(mc.level, missingFloorPosition)
               .isEmpty();
            if (missingFloor || lavaAtTnt) {
               BlockPos replacementPosition = this.xrayMiningEnvironment.findTntPlacementPosition();
               if (replacementPosition != null && !replacementPosition.equals(this.tntPosition)) {
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     UNUSABLE_TNT_POINT_LOG_CATEGORY,
                     "клетка "
                        + this.tntPosition.toShortString()
                        + (missingFloor ? UNSUPPORTED_TNT_POINT_SUFFIX : LAVA_TNT_POINT_SUFFIX)
                        + " — сразу переставляю точку рядом: "
                        + replacementPosition.toShortString()
                  );
                  this.tntPosition = replacementPosition;
                  this.stopPathingAndMining();
                  this.tntPlacementTimer.reset();
                  return;
               }
            }
         }

         if (this.tntPlacementTimer.hasElapsedAtLeast(lavaAtTnt ? LAVA_TNT_POINT_RETRY_MILLIS : UNSUPPORTED_TNT_POINT_RETRY_MILLIS)) {
            if (this.isFlightNavigationSelected()) {
               BlockPos retryReplacementPosition = this.xrayMiningEnvironment.findTntPlacementPosition();
               if (retryReplacementPosition != null && !retryReplacementPosition.equals(this.tntPosition)) {
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     TNT_POINT_REPLACEMENT_LOG_CATEGORY,
                     "клетка " + this.tntPosition.toShortString() + " не даётся — переставляю точку рядом: " + retryReplacementPosition.toShortString()
                  );
                  this.tntPosition = retryReplacementPosition;
                  this.stopPathingAndMining();
                  this.tntPlacementTimer.reset();
                  return;
               }
            }

            if (lavaAtTnt) {
               sg.FlightDebugLog.log(this.getCurrentAccountName(), LAVA_TNT_POINT_REPLACEMENT_LOG_CATEGORY, "точка " + this.tntPosition.toShortString() + " залита лавой, строитель не работает — ищу площадку заново");
            }

            this.stopPathingAndMining();
            this.restartMiningCycle();
         } else {
            boolean tntPlaced = mc.level.getBlockState(this.tntPosition).getBlock() == Blocks.TNT;
            if (tntPlaced) {
               sg.FlightDebugLog.log(
                  this.getCurrentAccountName(), TNT_PLACED_LOG_CATEGORY, "ПОСТАВЛЕН на " + this.tntPosition.toShortString() + " — иду поджигать, летит=" + mc.player.getAbilities().flying
               );
               this.logTrace("ТНТ поставлен на " + this.tntPosition.toShortString() + " — иду поджигать");
               this.stopPathingAndMining();
               this.tntPlacementTimer.reset();
               this.activeState = XrayBaritone.State.ACTIVE_TNT;
            } else {
               sg.FlightDebugLog.logRateLimited(
                  TNT_PLACEMENT_WAIT_LOG_KEY,
                  TNT_PLACEMENT_WAIT_LOG_INTERVAL_MILLIS,
                  this.getCurrentAccountName(),
                  TNT_PLACEMENT_WAIT_LOG_CATEGORY,
                  "ставлю на "
                     + this.tntPosition.toShortString()
                     + " тнтВинв="
                     + (this.xrayMiningEnvironment.findItemSlot(Items.TNT) != -1)
                     + " строитель="
                     + this.getCurrentBaritone().getBuilderProcess().isActive()
                     + " дист="
                     + formatDistance(Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.tntPosition))))
                     + " летит="
                     + mc.player.getAbilities().flying
                     + " земля="
                     + mc.player.onGround()
               );
               boolean airPlaceHandled = false;
               boolean pathing = this.getCurrentBaritone().getPathingBehavior().isPathing();
               if (this.isFlightNavigationSelected() && mc.player.getAbilities().flying && !pathing) {
                  BlockState tntBlockState = mc.level.getBlockState(this.tntPosition);
                  boolean breakObstruction = !tntBlockState.isAir()
                     && tntBlockState.getBlock() != Blocks.TNT
                     && tntBlockState.getFluidState().isEmpty();
                  if (!breakObstruction) {
                     this.releaseTntBlockBreaking();
                  }

                  if (breakObstruction && mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(this.tntPosition)) < TNT_AIR_BREAK_REACH_SQUARED) {
                     int pickaxeSlot = this.xrayMiningEnvironment.findItemSlot(Items.NETHERITE_PICKAXE);
                     if (pickaxeSlot == -1) {
                        pickaxeSlot = this.xrayMiningEnvironment.findItemSlot(Items.DIAMOND_PICKAXE);
                     }

                     if (pickaxeSlot >= 0 && pickaxeSlot <= 8 && !this.selectHotbarSlotAndAwaitSync(pickaxeSlot)) {
                        sg.FlightDebugLog.logRateLimited(TNT_AIR_BREAK_SLOT_LOG_KEY, TNT_AIR_BREAK_SLOT_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), TNT_AIR_BREAK_SLOT_LOG_CATEGORY, TNT_AIR_BREAK_SLOT_WAIT_DESCRIPTION);
                     } else {
                        BlockHitResult breakHit = this.getSettledBlockHit(this.tntPosition);
                        if (breakHit != null) {
                           if (mc.gameMode.continueDestroyBlock(this.tntPosition, breakHit.getDirection())) {
                              mc.player.swing(InteractionHand.MAIN_HAND);
                           }

                           this.breakingTntObstruction = true;
                           sg.FlightDebugLog.logRateLimited(
                              TNT_AIR_BREAK_LOG_KEY,
                              TNT_AIR_BREAK_LOG_INTERVAL_MILLIS,
                              this.getCurrentAccountName(),
                              TNT_AIR_BREAK_LOG_CATEGORY,
                              "выбиваю блок под ТНТ с воздуха: "
                                 + tntBlockState.getBlock()
                                 + " грань="
                                 + breakHit.getDirection()
                           );
                        } else {
                           sg.FlightDebugLog.logRateLimited(TNT_AIR_BREAK_AIM_LOG_KEY, TNT_AIR_BREAK_AIM_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), TNT_AIR_BREAK_AIM_LOG_CATEGORY, TNT_AIR_BREAK_AIM_WAIT_DESCRIPTION);
                        }
                     }
                  }

                  BlockPos supportPosition = this.tntPosition.below();
                  boolean hasSupport = !mc.level
                     .getBlockState(supportPosition)
                     .getCollisionShape(mc.level, supportPosition)
                     .isEmpty();
                  boolean withinPlaceRange = mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(this.tntPosition)) < TNT_AIR_PLACE_REACH_SQUARED;
                  if (tntBlockState.isAir() && hasSupport && withinPlaceRange) {
                     int tntSlot = this.xrayMiningEnvironment.findItemSlot(Items.TNT);
                     if (tntSlot >= 0 && tntSlot <= 8) {
                        airPlaceHandled = true;
                        if (this.getCurrentBaritone().getBuilderProcess().isActive()) {
                           this.stopPathingAndMining();
                           sg.FlightDebugLog.log(this.getCurrentAccountName(), TNT_BUILDER_STOP_LOG_CATEGORY, TNT_BUILDER_STOP_DESCRIPTION);
                        }

                        if (!this.selectHotbarSlotAndAwaitSync(tntSlot)) {
                           sg.FlightDebugLog.logRateLimited(TNT_AIR_PLACE_SLOT_WAIT_LOG_KEY, TNT_AIR_PLACE_SLOT_WAIT_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), TNT_AIR_PLACE_SLOT_WAIT_LOG_CATEGORY, TNT_AIR_PLACE_SLOT_WAIT_DESCRIPTION);
                        } else {
                           BlockHitResult placeHit = this.getSettledFaceHit(supportPosition, Direction.UP);
                           long nowMillis = System.currentTimeMillis();
                           if (placeHit != null
                              && placeHit.getDirection() == Direction.UP
                              && nowMillis - this.lastAirTntPlaceMillis > TNT_AIR_PLACE_CLICK_INTERVAL_MILLIS) {
                              this.lastAirTntPlaceMillis = nowMillis;
                              InteractionResult placeResult = mc.gameMode
                                 .useItemOn(mc.player, InteractionHand.MAIN_HAND, placeHit);
                              if (placeResult instanceof InteractionResult.Success placeSuccess
                                 && placeSuccess.swingSource() != InteractionResult.SwingSource.NONE) {
                                 mc.player.swing(InteractionHand.MAIN_HAND);
                              }

                              sg.FlightDebugLog.logRateLimited(
                                 TNT_AIR_PLACE_LOG_KEY,
                                 TNT_AIR_PLACE_LOG_INTERVAL_MILLIS,
                                 this.getCurrentAccountName(),
                                 TNT_AIR_PLACE_LOG_CATEGORY,
                                 "ставлю ТНТ с воздуха: клик в "
                                    + supportPosition.toShortString()
                                    + " результат="
                                    + placeResult.getClass().getSimpleName()
                              );
                           } else {
                              sg.FlightDebugLog.logRateLimited(
                                 TNT_AIR_PLACE_AIM_LOG_KEY,
                                 TNT_AIR_PLACE_AIM_LOG_INTERVAL_MILLIS,
                                 this.getCurrentAccountName(),
                                 TNT_AIR_PLACE_AIM_LOG_CATEGORY,
                                 "навожусь для установки: попадание="
                                    + (placeHit == null ? TNT_NO_HIT_FACE_DESCRIPTION : String.valueOf(placeHit.getDirection()))
                              );
                           }
                        }
                     } else {
                        sg.FlightDebugLog.logRateLimited(
                           TNT_AIR_PLACE_SLOT_LOG_KEY,
                           TNT_AIR_PLACE_SLOT_LOG_INTERVAL_MILLIS,
                           this.getCurrentAccountName(),
                           TNT_AIR_PLACE_SLOT_LOG_CATEGORY,
                           "ТНТ не в хотбаре (слот " + tntSlot + ") — с воздуха не поставить, жду раскладку"
                        );
                     }
                  } else {
                     this.вц = 0L;
                  }
               }

               if (!airPlaceHandled && !this.getCurrentBaritone().getBuilderProcess().isActive()) {
                  this.getCurrentBaritone().getSelectionManager().removeAllSelections();
                  BetterBlockPos selectionPosition = new BetterBlockPos(this.tntPosition);
                  this.getCurrentBaritone().getSelectionManager().addSelection(selectionPosition, selectionPosition);
                  BlockOptionalMeta tntBlock = new BlockOptionalMeta(Blocks.TNT);
                  ISelection[] selections = this.getCurrentBaritone().getSelectionManager().getSelections();
                  if (selections.length > 0) {
                     BetterBlockPos schematicOrigin = selections[0].min();
                     CompositeSchematic schematic = new CompositeSchematic(0, 0, 0);

                     for (ISelection selection : selections) {
                        Vec3i selectionSize = selection.size();
                        BetterBlockPos selectionMin = selection.min();
                        ISchematic selectionFill = new FillSchematic(
                           selectionSize.getX(),
                           selectionSize.getY(),
                           selectionSize.getZ(),
                           tntBlock
                        );
                        schematic.put(
                           selectionFill,
                           selectionMin.x - schematicOrigin.x,
                           selectionMin.y - schematicOrigin.y,
                           selectionMin.z - schematicOrigin.z
                        );
                     }

                     this.getCurrentBaritone().getBuilderProcess().build(TNT_SCHEMATIC_NAME, schematic, schematicOrigin);
                  }
               }
            }
         }
      }
   }

   private String getSaveAnarchyDigits() {
      return this.saveAnarchySetting.getValue().replaceAll(SAVE_ANARCHY_NON_DIGITS_PATTERN, "");
   }

   private void tickChorusTeleportResult() {
      if (this.chorusResultTimer.hasElapsedAtLeast(CHORUS_RESULT_WAIT_MILLIS)) {
         boolean teleported = this.chorusResultStartPosition != null && Math.sqrt(this.chorusResultStartPosition.distSqr(mc.player.blockPosition())) > CHORUS_TELEPORT_MINIMUM_DISTANCE;
         this.logTrace("итог хоруса: телепорт=" + teleported + " попыток=" + this.chorusAttempts + " поз=" + mc.player.blockPosition().toShortString());
         this.chorusResultStartPosition = null;
         if (teleported) {
            this.sendStatusNotification(CHORUS_SUCCESS_STATUS);
            this.chorusAttempts = 0;
            this.resumeStateAfterItemUse();
         } else if (this.chorusAttempts < 3 && this.xrayMiningEnvironment.hasChorusFruit()) {
            this.sendStatusNotification("Хорус не сработал, ем ещё (попытка " + (this.chorusAttempts + 1) + "/3)");
            this.startChorusUse();
         } else {
            this.chorusAttempts = 0;
            this.chorusResetTimer.reset();
            this.activeState = XrayBaritone.State.CHORUS_RESET;
            this.sendStatusNotification(CHORUS_ATTEMPTS_EXHAUSTED_STATUS);
            this.resumeStateAfterItemUse();
            this.sendSessionChatOrCommand(CHORUS_FALLBACK_RTP_COMMAND);
         }
      }
   }

   private boolean hasNearbyDebrisTarget() {
      if (this.debrisTargets.isEmpty()) {
         return false;
      }

      BlockPos nearestDebris = this.xrayMiningEnvironment.findNearestDebris();
      return nearestDebris != null && mc.player.distanceToSqr(Vec3.atCenterOf(nearestDebris)) < NEARBY_DEBRIS_MAXIMUM_DISTANCE_SQUARED;
   }

   private void sendSessionChatOrCommand(String text) {
      if (mc.player != null && mc.player.connection != null) {
         if (text.startsWith(COMMAND_PREFIX)) {
            mc.player.connection.sendCommand(text.substring(1));
         } else {
            mc.player.connection.sendChat(text);
         }
      }
   }

   private void performCompletionPowerAction() {
      if (this.completionActionPending) {
         try {
            if (this.completionActionSetting.isSelected(SUSPEND_COMPLETION_SELECTED_OPTION)) {
               suspendComputer();
               this.completionActionPending = false;
            } else if (this.completionActionSetting.isSelected(SHUTDOWN_COMPLETION_SELECTED_OPTION)) {
               shutdownComputer();
               this.completionActionPending = false;
            }
         } catch (IOException powerActionFailure) {
         }
      }
   }

   private void resumeStateAfterItemUse() {
      if (this.resumeStateSaved && this.resumeState != null) {
         this.resumeBaritone();
         this.activeState = this.resumeState;
         this.resumeStateSaved = false;
         this.resumeState = null;
      }
   }

   private void updateFlight() {
      sg.FlightDebugLog.setEnabled(true);
      if (!this.isAnarchyReady()) {
         this.flightDecision = this.isAnarchyVisibleCached() ? ANARCHY_LOADING_DECISION_DESCRIPTION : NO_ANARCHY_DECISION_DESCRIPTION;
         this.disableFlight();
         sg.FlightDebugLog.logRateLimited(NO_ANARCHY_LOG_KEY, NO_ANARCHY_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), NO_ANARCHY_LOG_CATEGORY, this.isAnarchyVisibleCached() ? ANARCHY_LOADING_CHECK_DESCRIPTION : NO_ANARCHY_CHECK_DESCRIPTION);
      } else {
         if (this.getCurrentBaritone() instanceof Baritone flightModeBaritone) {
            flightModeBaritone.setCreativeFlyMode(this.isFlightNavigationSelected() && !this.isFlightFallbackActive() && !this.shouldWalkNearWorkPoint());
         }

         this.clearFinishedDebrisLanding();
         if (this.flightRetreatTarget != null && this.activeState != XrayBaritone.State.GOTO_SAVE_POINT) {
            sg.FlightDebugLog.log(this.getCurrentAccountName(), CANCELED_RETREAT_LOG_CATEGORY, "стадия сменилась на " + this.activeState + " — отлёт отменён");
            this.flightRetreatTarget = null;
         }

         this.updateNavigationTimeouts();
         this.recordMovementTrail();
         this.tickFlightPathProgress();
         this.warnFlightPickaxeRequirements();
         this.logPathStateChanges();
         boolean flightAllowed = this.shouldUseFlight();
         this.logFlightDecision();
         if (!flightAllowed) {
            this.disableFlight();
         } else if (!this.hasFlightPermission()) {
            this.fallBackFromFlight(SERVER_DENIED_FLIGHT_REASON);
         } else {
            if (this.getCurrentBaritone() instanceof Baritone flightSpeedBaritone) {
               flightSpeedBaritone.setCreativeFlySpeed(this.flightSpeedSetting.getValue().doubleValue());
               flightSpeedBaritone.setCreativeFlyDigDetour(this.getFlightDigDetourCost());

               flightSpeedBaritone.setCreativeFlyLavaCareful(switch (this.activeState) {
                  case MOVING_TO_POINT, FIND_TNT_POINT, PLACE_TNT, ACTIVE_TNT -> true;
                  default -> false;
               });
            }

            if (this.getCurrentBaritone() instanceof Baritone creativeFlightBaritone && !creativeFlightBaritone.isCreativeFlyAllowed()) {
               creativeFlightBaritone.setCreativeFlyAllowed(true);
               this.stopPathingAndMining();
               this.logTrace("fly: воздушные маршруты включены" + (this.localFlightPermission ? LOCAL_FLIGHT_TRACE_SUFFIX : "") + ", путь пересобираю");
               sg.FlightDebugLog.log(this.getCurrentAccountName(), FLIGHT_ENABLED_LOG_CATEGORY, "воздушные маршруты ВКЛ" + (this.localFlightPermission ? LOCAL_FLIGHT_LOG_SUFFIX : SERVER_FLIGHT_LOG_SUFFIX) + ", путь пересобираю");
            }

            boolean notDebrisState = this.activeState != XrayBaritone.State.MINING_DEBRIS && this.activeState != XrayBaritone.State.SEARCH_DEBRIS;
            boolean diggingBelow = this.getCurrentBaritone() instanceof Baritone belowTargetBaritone
               && belowTargetBaritone.getCreativeFlyDigTarget() != null
               && belowTargetBaritone.getCreativeFlyDigTarget().getY() < mc.player.getBlockY();
            boolean slowDigging = notDebrisState
               && diggingBelow
               && this.getPickaxeEfficiency() < 8
               && !mc.player.isInLava()
               && this.getCurrentBaritone() instanceof Baritone activeDigBaritone
               && activeDigBaritone.isCreativeFlyDigging()
               && this.getCurrentBaritone().getPathingBehavior().isPathing();
            long nowMillis = System.currentTimeMillis();
            if (slowDigging) {
               if (this.slowDiggingStartedMillis == 0L) {
                  this.slowDiggingStartedMillis = nowMillis;
               }

               this.lastSlowDiggingMillis = nowMillis;
            } else if (this.slowDiggingStartedMillis != 0L && nowMillis - this.lastSlowDiggingMillis > SLOW_DIGGING_PAUSE_GRACE_MILLIS) {
               this.slowDiggingStartedMillis = 0L;
            }

            boolean sustainedSlowDigging = this.slowDiggingStartedMillis != 0L && nowMillis - this.slowDiggingStartedMillis >= SLOW_DIGGING_SUSTAINED_MILLIS;
            if (slowDigging && mc.player.onGround()) {
               this.lastGroundDiggingMillis = System.currentTimeMillis();
               sg.FlightDebugLog.logRateLimited(
                  GROUNDED_DIG_LOG_KEY,
                  GROUNDED_DIG_LOG_INTERVAL_MILLIS,
                  this.getCurrentAccountName(),
                  GROUNDED_DIG_LOG_CATEGORY,
                  "ломаю стоя на земле — взлёт откладываю (эффективность " + this.getPickaxeEfficiency() + ", в воздухе было бы впятеро дольше)"
               );
            } else {
               if (slowDigging && !sustainedSlowDigging) {
                  sg.FlightDebugLog.logRateLimited(
                     AIR_DIG_LOG_KEY,
                     AIR_DIG_LOG_INTERVAL_MILLIS,
                     this.getCurrentAccountName(),
                     AIR_DIG_LOG_CATEGORY,
                     "пробиваю с воздуха: блок-другой, садиться дороже (серия " + (nowMillis - this.slowDiggingStartedMillis) + "мс)"
                  );
               }

               if (slowDigging && sustainedSlowDigging && this.hasSupportBelowPlayer()) {
                  this.lastGroundDiggingMillis = System.currentTimeMillis();
                  if (mc.player.getAbilities().flying) {
                     mc.player.getAbilities().flying = false;
                     this.syncFlightAbility();
                     sg.FlightDebugLog.log(
                        this.getCurrentAccountName(), DIG_OVER_SUPPORT_LOG_CATEGORY, "копаю над опорой — опускаюсь на ноги (подНогами=" + this.getBlockBelowPlayer() + "), маршрут не трогаю"
                     );
                  }

                  mc.player.fallDistance = 0.0F;
               } else {
                  long takeoffNowMillis = System.currentTimeMillis();
                  boolean hasSupport = mc.player.onGround() || this.hasSupportBelowPlayer();
                  if (hasSupport) {
                     this.lastSupportedMillis = takeoffNowMillis;
                  }

                  if (mc.player.getAbilities().flying
                     || takeoffNowMillis - this.lastGroundDiggingMillis >= GROUND_DIG_TAKEOFF_DELAY_MILLIS
                     || !hasSupport && takeoffNowMillis - this.lastSupportedMillis >= UNSUPPORTED_TAKEOFF_DELAY_MILLIS) {
                     if (mc.player.onGround()) {
                        Vec3 takeoffVelocity = mc.player.getDeltaMovement();
                        mc.player.setDeltaMovement(takeoffVelocity.x, TAKEOFF_Y_VELOCITY, takeoffVelocity.z);
                        mc.player.fallDistance = 0.0F;
                        sg.FlightDebugLog.logRateLimited(
                           TAKEOFF_LOG_KEY,
                           TAKEOFF_LOG_INTERVAL_MILLIS,
                           this.getCurrentAccountName(),
                           TAKEOFF_LOG_CATEGORY,
                           "отрываюсь от земли (импульс 0.15), полёт включу в воздухе поз=" + mc.player.blockPosition().toShortString()
                        );
                     } else {
                        if (!mc.player.getAbilities().flying) {
                           mc.player.getAbilities().flying = true;
                           this.syncFlightAbility();
                           sg.FlightDebugLog.log(this.getCurrentAccountName(), FLYING_ENABLED_LOG_CATEGORY, "flying=true поз=" + mc.player.blockPosition().toShortString());
                        }

                        mc.player.fallDistance = 0.0F;
                        this.flightControlled = true;
                        if (System.currentTimeMillis() < this.emergencyRiseUntilMillis) {
                           mc.player.setDeltaMovement(0.0, EMERGENCY_TRAP_RISE_VELOCITY, 0.0);
                           mc.player.fallDistance = 0.0F;
                           sg.FlightDebugLog.logRateLimited(
                              EMERGENCY_TRAP_RISE_LOG_KEY, EMERGENCY_TRAP_RISE_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), EMERGENCY_TRAP_RISE_LOG_CATEGORY, "аварийный подъём из ловушки поз=" + mc.player.blockPosition().toShortString()
                           );
                        } else {
                           if (mc.player.isInWall()) {
                              if (this.buriedSinceMillis == 0L) {
                                 this.buriedSinceMillis = System.currentTimeMillis();
                              }

                              if (System.currentTimeMillis() - this.buriedSinceMillis > BURIED_FLIGHT_GRACE_MILLIS) {
                                 Vec3 buriedVelocity = mc.player.getDeltaMovement();
                                 mc.player
                                    .setDeltaMovement(
                                       buriedVelocity.x * BURIED_X_VELOCITY_SCALE, BURIED_RISE_VELOCITY, buriedVelocity.z * BURIED_Z_VELOCITY_SCALE
                                    );
                                 mc.player.fallDistance = 0.0F;
                                 sg.FlightDebugLog.logRateLimited(
                                    BURIED_FLIGHT_LOG_KEY,
                                    BURIED_FLIGHT_LOG_INTERVAL_MILLIS,
                                    this.getCurrentAccountName(),
                                    BURIED_FLIGHT_LOG_CATEGORY,
                                    "засыпало (" + this.getBlockBelowPlayer() + " под ногами, голова в блоке) — всплываю"
                                 );
                              }
                           } else {
                              this.buriedSinceMillis = 0L;
                           }

                           if (!this.getCurrentBaritone().getPathingBehavior().isPathing() && System.currentTimeMillis() - this.lastManualLandingMillis > MANUAL_LANDING_PATH_RESET_GRACE_MILLIS) {
                              mc.player.setDeltaMovement(0.0, 0.0, 0.0);
                           }
                        }
                     }
                  } else {
                     sg.FlightDebugLog.logRateLimited(
                        KEEP_GROUND_DIG_LOG_KEY,
                        KEEP_GROUND_DIG_LOG_INTERVAL_MILLIS,
                        this.getCurrentAccountName(),
                        KEEP_GROUND_DIG_LOG_CATEGORY,
                        "пауза между блоками — остаюсь на ногах, полёт не дёргаю" + (hasSupport ? "" : NEXT_GROUND_STEP_DESCRIPTION)
                     );
                     mc.player.fallDistance = 0.0F;
                  }
               }
            }
         }
      }
   }

   private boolean tickTntIgnitionClick() {
      int lighterSlot = this.xrayMiningEnvironment.findItemSlot(Items.FLINT_AND_STEEL);
      if (lighterSlot == -1) {
         this.sendStatusNotification(IGNITION_MISSING_LIGHTER_STATUS);
         this.sendSessionChatOrCommand(IGNITION_MISSING_LIGHTER_HUB_COMMAND);
         this.finishCurrentOwner();
         return false;
      }

      if (mc.player.getMainHandItem().getItem() != Items.FLINT_AND_STEEL) {
         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            if (mc.player.getInventory().getItem(hotbarSlot).getItem() == Items.FLINT_AND_STEEL) {
               mc.player.getInventory().selected = hotbarSlot;
               this.lighterReadyMillis = System.currentTimeMillis()
                  + (MiningHumanBehaviorController.REACTIONS_ENABLED ? this.miningHumanBehaviorController.sampleTriangularDelay(LIGHTER_SYNC_MINIMUM_DELAY_MILLIS, LIGHTER_SYNC_MAXIMUM_DELAY_MILLIS) : LIGHTER_SYNC_FIXED_DELAY_MILLIS);
               return false;
            }
         }

         return false;
      } else {
         if (System.currentTimeMillis() < this.lighterReadyMillis) {
            return false;
         }

         if (this.tntPosition == null) {
            return false;
         }

         if (this.hasPrimedTntAtPlacement()) {
            return true;
         }

         if (mc.level.getBlockState(this.tntPosition).getBlock() != Blocks.TNT) {
            return false;
         }

         if (MiningHumanBehaviorController.HUMAN_AIM_ENABLED) {
            this.aimAtBlock(this.tntPosition);
            BlockHitResult humanizedHit = this.miningHumanBehaviorController.getSafeBlockHit(this.tntPosition, mc.player.blockInteractionRange());
            if (humanizedHit == null) {
               return false;
            }

            if (!this.ignitionClickTimer.hasElapsedAtLeast(HUMANIZED_IGNITION_CLICK_INTERVAL_MILLIS)) {
               return false;
            }

            this.ignitionClickTimer.reset();

            try {
               MiningHumanBehaviorController.useMainHandOnBlock(humanizedHit);
               this.logTrace("клик огнивом по ТНТ " + this.tntPosition.toShortString() + " по лучу, грань " + humanizedHit.getDirection());
            } catch (Exception humanizedIgnitionFailure) {
            }

            return false;
         } else {
            if (!this.ignitionClickTimer.hasElapsed(FALLBACK_IGNITION_CLICK_INTERVAL_MILLIS, true)) {
               return false;
            }

            try {
               this.aimAtBlock(this.tntPosition);
               BlockHitResult fallbackHit = this.aimedBlockHit;
               if (fallbackHit == null) {
                  HitResult pickResult = mc.player.pick(mc.player.blockInteractionRange(), 1.0F, false);
                  this.logTrace(
                     "огниво: ни одна грань ТНТ "
                        + this.tntPosition.toShortString()
                        + " не простреливается (перед носом "
                        + (
                           pickResult instanceof BlockHitResult pickedBlock
                              ? pickedBlock.getBlockPos().toShortString()
                              : AIR_IGNITION_HIT_DESCRIPTION
                        )
                        + ") — жду"
                  );
                  return false;
               }

               InteractionResult ignitionResult = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, fallbackHit);
               if (ignitionResult == InteractionResult.SUCCESS) {
                  mc.player.swing(InteractionHand.MAIN_HAND);
               }

               this.logTrace("клик огнивом по ТНТ " + this.tntPosition.toShortString());
            } catch (Exception ignitionFailure) {
            }

            return false;
         }
      }
   }

   private Vec3 getNearFacePoint(BlockPos position, Vec3 eyePosition) {
      Direction face = this.getFacingDirection(position, eyePosition);
      return Vec3.atCenterOf(position)
         .add(
            face.getStepX() * NEAR_FACE_X_OFFSET,
            face.getStepY() * NEAR_FACE_Y_OFFSET,
            face.getStepZ() * NEAR_FACE_Z_OFFSET
         );
   }

   private void logSaveDebugState() {
      if (mc.level != null && mc.player != null) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - this.lastSaveDebugLogMillis >= SAVE_DEBUG_LOG_INTERVAL_MILLIS) {
            this.lastSaveDebugLogMillis = nowMillis;
            BlockPos playerPosition = mc.player.blockPosition();
            String dimension = mc.level.dimension().location().toString();
            boolean anarchyUpdated = this.hasAnarchyObjective();
            double startDistance = this.anarchyTransitionStartPosition == null ? UNKNOWN_TRANSITION_START_DISTANCE : Math.sqrt(this.anarchyTransitionStartPosition.distSqr(playerPosition));
            double lastDistance = this.lastAnarchyArrivalPosition == null ? UNKNOWN_LAST_ANARCHY_ARRIVAL_DISTANCE : Math.sqrt(this.lastAnarchyArrivalPosition.distSqr(playerPosition));
            boolean chestOpen = mc.player.containerMenu instanceof ChestMenu;
            BlockPos nearChest = this.findNearestChest(3);
            BlockPos farChest = this.findNearestChest(6);
            ClientChat.send(
               "[save-dbg] st="
                  + this.activeState
                  + " dim="
                  + dimension
                  + " isHub="
                  + BossHealthOverlay.isHub
                  + " updAn="
                  + anarchyUpdated
                  + " left="
                  + this.leftForSaveAnarchy
                  + " retStart="
                  + this.returningAfterDeposit
                  + " retLeft="
                  + this.leftSaveAnarchy
                  + " dStart="
                  + String.format(TRANSITION_START_DISTANCE_FORMAT, startDistance)
                  + " dLast="
                  + String.format(LAST_ANARCHY_ARRIVAL_DISTANCE_FORMAT, lastDistance)
                  + " chest3="
                  + nearChest
                  + " chest6="
                  + farChest
                  + " chestOpen="
                  + chestOpen
                  + " chestPos="
                  + this.saveChestPosition
                  + " tries="
                  + this.chestOpenAttempts
            );
            ClientChat.send("[save-dbg-sb] " + this.describeScoreboardObjectives());
         }
      }
   }

   private void updateFlightSafely() {
      try {
         this.updateFlight();
      } catch (Throwable flightFailure) {
         sg.FlightDebugLog.logError(this.getCurrentAccountName(), FLIGHT_ERROR_LOG_CATEGORY, FLIGHT_UPDATE_FAILURE_DESCRIPTION, flightFailure);

         try {
            this.disableFlight();
         } catch (Throwable flightStopFailure) {
         }
      }
   }

   private String formatTargetDebugState() {
      return mc.player == null ? NO_PLAYER_TARGET_DESCRIPTION : " [поз=" + mc.player.blockPosition().toShortString() + " целей=" + this.debrisTargets.size() + " цель=" + this.debrisTarget + "]";
   }

   private static boolean containsAnarchyLabel(String text) {
      if (text != null && !text.isEmpty()) {
         String plainText = text.replaceAll(ANARCHY_COLOR_CODE_PATTERN, "").toLowerCase(Locale.ROOT);
         return plainText.contains(RUSSIAN_ANARCHY_MARKER) || plainText.contains(ENGLISH_ANARCHY_MARKER);
      } else {
         return false;
      }
   }

   private void loadOwnerSnapshot(XrayBaritone.Snapshot snapshot) {
      this.activeState = snapshot.activeState;
      this.resumeState = snapshot.resumeState;
      this.stateAfterHub = snapshot.stateAfterHub;
      this.workPoint = snapshot.workPoint;
      this.tntPosition = snapshot.tntPosition;
      this.retreatPoint = snapshot.retreatPoint;
      this.savedResumePosition = snapshot.savedResumePosition;
      this.lastProgressPosition = snapshot.lastProgressPosition;
      this.debrisTarget = snapshot.debrisTarget;
      this.visitedWorkPoints = snapshot.visitedWorkPoints;
      this.xrayMiningEnvironment = snapshot.xrayMiningEnvironment;
      this.debrisTargets = snapshot.debrisTargets;
      this.explosionTimer = snapshot.explosionTimer;
      this.ЬЦ = snapshot.Б4;
      this.debrisSearchTimer = snapshot.debrisSearchTimer;
      this.hubWaitTimer = snapshot.hubWaitTimer;
      this.anarchyJoinTimer = snapshot.anarchyJoinTimer;
      this.unexpectedHubGuardTimer = snapshot.unexpectedHubGuardTimer;
      this.movementStuckTimer = snapshot.movementStuckTimer;
      this.rtpWaitTimer = snapshot.rtpWaitTimer;
      this.lavaMovementTimer = snapshot.lavaMovementTimer;
      this.foreignTntCooldownTimer = snapshot.foreignTntCooldownTimer;
      this.hubCommandRetryTimer = snapshot.hubCommandRetryTimer;
      this.hubCooldownTimer = snapshot.hubCooldownTimer;
      this.debrisRecoveryWaitTimer = snapshot.debrisRecoveryWaitTimer;
      this.inventoryActionTimer = snapshot.inventoryActionTimer;
      this.saveAnarchyWaitTimer = snapshot.saveAnarchyWaitTimer;
      this.saveChestClickTimer = snapshot.saveChestClickTimer;
      this.depositClickTimer = snapshot.depositClickTimer;
      this.saveReturnWaitTimer = snapshot.saveReturnWaitTimer;
      this.chorusResultTimer = snapshot.chorusResultTimer;
      this.mendingTimer = snapshot.mendingTimer;
      this.forwardWalkTimer = snapshot.forwardWalkTimer;
      this.forwardWalkTarget = snapshot.forwardWalkTarget;
      this.forwardWalkAttempts = snapshot.forwardWalkAttempts;
      this.resumeStateSaved = snapshot.resumeStateSaved;
      this.waitingRtp = snapshot.waitingRtp;
      this.waitingForeignTnt = snapshot.waitingForeignTnt;
      this.emptyStaffWarningShown = snapshot.emptyStaffWarningShown;
      this.wasPathingBeforeForeignTnt = snapshot.wasPathingBeforeForeignTnt;
      this.unexpectedHub = snapshot.unexpectedHub;
      this.expectedHubGuard = snapshot.expectedHubGuard;
      this.hubTransitionPlanned = snapshot.hubTransitionPlanned;
      this.waitingAnarchyJoin = snapshot.waitingAnarchyJoin;
      this.friendWarningShown = snapshot.friendWarningShown;
      this.staffWarningShown = snapshot.staffWarningShown;
      this.hubCooldownActive = snapshot.hubCooldownActive;
      this.debrisRecoveryWait = snapshot.debrisRecoveryWait;
      this.rearrangingInventory = snapshot.rearrangingInventory;
      this.friendDetected = snapshot.friendDetected;
      this.staffDetected = snapshot.staffDetected;
      this.pendingHubRetry = snapshot.pendingHubRetry;
      this.savingResources = snapshot.savingResources;
      this.leftForSaveAnarchy = snapshot.leftForSaveAnarchy;
      this.returningAfterDeposit = snapshot.returningAfterDeposit;
      this.leftSaveAnarchy = snapshot.leftSaveAnarchy;
      this.saveChestPosition = snapshot.saveChestPosition;
      this.anarchyTransitionStartPosition = snapshot.anarchyTransitionStartPosition;
      this.lastAnarchyArrivalPosition = snapshot.lastAnarchyArrivalPosition;
      this.anarchyTransitionStartDimension = snapshot.anarchyTransitionStartDimension;
      this.saveReturnAnarchyDigits = snapshot.saveReturnAnarchyDigits;
      this.debrisCountBeforeDeposit = snapshot.debrisCountBeforeDeposit;
      this.chestOpenAttempts = snapshot.chestOpenAttempts;
      this.currentAnarchyDigits = snapshot.currentAnarchyDigits;
      this.hubReturnAnarchyDigits = snapshot.hubReturnAnarchyDigits;
      this.hubCommandAttempts = snapshot.hubCommandAttempts;
      this.hubCommandAttemptLimit = snapshot.hubCommandAttemptLimit;
      this.currentBalance = snapshot.currentBalance;
      this.chorusResultStartPosition = snapshot.chorusResultStartPosition;
      this.itemUseStartPosition = snapshot.itemUseStartPosition;
      this.useItem = snapshot.useItem;
      this.itemUseStartedMillis = snapshot.itemUseStartedMillis;
      this.itemUseDeadlineMillis = snapshot.itemUseDeadlineMillis;
      this.correctItemSeen = snapshot.correctItemSeen;
      this.itemUseWasActive = snapshot.itemUseWasActive;
      this.itemUseHotbarSlot = snapshot.itemUseHotbarSlot;
      this.mendingJitterMillis = snapshot.mendingJitterMillis;
      this.lavaProgressPosition = snapshot.lavaProgressPosition;
      this.chorusAttempts = snapshot.chorusAttempts;
      this.requirementsPassed = snapshot.requirementsPassed;
      this.lastRequirementCheckMillis = snapshot.lastRequirementCheckMillis;
      this.updateTimeNanos = snapshot.updateTimeNanos;
      this.workPointSearchTimeNanos = snapshot.workPointSearchTimeNanos;
      this.lastPerformanceLogMillis = snapshot.lastPerformanceLogMillis;
      this.measuredTickCount = snapshot.measuredTickCount;
      this.automationRunning = snapshot.automationRunning;
      this.completionActionPending = snapshot.completionActionPending;
      this.fullyImmersedSinceMillis = snapshot.fullyImmersedSinceMillis;
      this.chorusResetTimer = snapshot.chorusResetTimer;
      this.workPointSearchTimer = snapshot.workPointSearchTimer;
      this.workPointDistanceCheckTimer = snapshot.workPointDistanceCheckTimer;
      this.survivalCheckDelayTimer = snapshot.survivalCheckDelayTimer;
      this.netherrackWarningTimer = snapshot.netherrackWarningTimer;
      this.ignitionClickTimer = snapshot.ignitionClickTimer;
      this.inventoryRearrangementTimer = snapshot.inventoryRearrangementTimer;
      this.tntPlacementTimer = snapshot.tntPlacementTimer;
      this.stuckPathResetAttempted = snapshot.stuckPathResetAttempted;
      this.lastLoggedState = snapshot.lastLoggedState;
      this.flightControlled = snapshot.flightControlled;
      this.localFlightPermission = snapshot.localFlightPermission;
      this.flightFallback = snapshot.flightFallback;
      this.flightFallbackStartedMillis = snapshot.flightFallbackStartedMillis;
      this.landingGoalPosition = snapshot.landingGoalPosition;
      this.landingDebrisPosition = snapshot.landingDebrisPosition;
      this.landedOnDebris = snapshot.landedOnDebris;
      this.walkingNearWorkPoint = snapshot.walkingNearWorkPoint;
      this.lastWalkingModeChangeMillis = snapshot.lastWalkingModeChangeMillis;
      this.unsupportedNearWorkSinceMillis = snapshot.unsupportedNearWorkSinceMillis;
      this.retreatSawPrimedTnt = snapshot.retreatSawPrimedTnt;
      this.firstMiningSwingMillis = snapshot.firstMiningSwingMillis;
      this.lastGroundDiggingMillis = snapshot.lastGroundDiggingMillis;
      this.lastSupportedMillis = snapshot.lastSupportedMillis;
      this.slowDiggingStartedMillis = snapshot.slowDiggingStartedMillis;
      this.lastSlowDiggingMillis = snapshot.lastSlowDiggingMillis;
      this.lastDebrisSwingMillis = snapshot.lastDebrisSwingMillis;
      this.lastAirTntPlaceMillis = snapshot.lastAirTntPlaceMillis;
      this.вц = snapshot.жс;
      this.pathObstructed = snapshot.pathObstructed;
      this.miningHumanBehaviorController = snapshot.miningHumanBehaviorController;
      this.anarchyVisible = snapshot.anarchyVisible;
      this.lastAnarchyCheckMillis = snapshot.lastAnarchyCheckMillis;
      this.anarchyReadyMillis = snapshot.anarchyReadyMillis;
      this.aimedBlockHit = snapshot.aimedBlockHit;
      this.settledAimPosition = snapshot.settledAimPosition;
      this.heldItemReadyMillis = snapshot.heldItemReadyMillis;
      this.breakingTntObstruction = snapshot.breakingTntObstruction;
      this.lighterReadyMillis = snapshot.lighterReadyMillis;
      this.tntMissingSinceMillis = snapshot.tntMissingSinceMillis;
      this.lastManualLandingMillis = snapshot.lastManualLandingMillis;
      this.stuckBlacklistAttempts = snapshot.stuckBlacklistAttempts;
      this.flightDecision = snapshot.flightDecision;
      this.lastLoggedFlightDecision = snapshot.lastLoggedFlightDecision;
      this.inactiveAutomationStopTimer = snapshot.inactiveAutomationStopTimer;
      this.miningLandingWaitTimer = snapshot.miningLandingWaitTimer;
      this.miningIdleLogTimer = snapshot.miningIdleLogTimer;
      this.depositStep = snapshot.depositStep;
      this.depositSourceSlot = snapshot.depositSourceSlot;
      this.depositClickDelayMillis = snapshot.depositClickDelayMillis;
      this.landingProgressMillis = snapshot.landingProgressMillis;
      this.lastLoggedPathing = snapshot.lastLoggedPathing;
      this.lastSentFlying = snapshot.lastSentFlying;
      this.lastFlightAbilityPacketMillis = snapshot.lastFlightAbilityPacketMillis;
      this.movementTrail = snapshot.movementTrail;
      this.lastTrailSampleMillis = snapshot.lastTrailSampleMillis;
      this.flightRetreatStart = snapshot.flightRetreatStart;
      this.flightRetreatTarget = snapshot.flightRetreatTarget;
      this.flightRetreatStartedMillis = snapshot.flightRetreatStartedMillis;
      this.lastLandingMineCancelMillis = snapshot.lastLandingMineCancelMillis;
      this.manualLandingStartedMillis = snapshot.manualLandingStartedMillis;
      this.bestLandingDistance = snapshot.bestLandingDistance;
      this.lastMinedDebris = snapshot.lastMinedDebris;
      this.lastMinedDebrisMillis = snapshot.lastMinedDebrisMillis;
      this.buriedSinceMillis = snapshot.buriedSinceMillis;
      this.deferredDebrisUntilMillis = snapshot.deferredDebrisUntilMillis;
      this.pathProgressPosition = snapshot.pathProgressPosition;
      this.lastPathProgressMillis = snapshot.lastPathProgressMillis;
      this.relaxedFlightUntilMillis = snapshot.relaxedFlightUntilMillis;
      this.pathProgressGoalText = snapshot.pathProgressGoalText;
      this.bestGoalHeuristic = snapshot.bestGoalHeuristic;
      this.lastLoggedGoalText = snapshot.lastLoggedGoalText;
      this.lastStuckGoalText = snapshot.lastStuckGoalText;
      this.emergencyRiseUntilMillis = snapshot.emergencyRiseUntilMillis;
      this.debrisFailureCounts = snapshot.debrisFailureCounts;
      this.lastStartedMiningTarget = snapshot.lastStartedMiningTarget;
      this.lastMiningStartMillis = snapshot.lastMiningStartMillis;
   }

   private Vec3 chooseRetreatFromTrail() {
      Vec3 playerPosition = mc.player.position();
      Vec3 farthestTrailPoint = null;
      double farthestDistance = 0.0;
      Vec3 tntCenter = this.tntPosition != null ? Vec3.atCenterOf(this.tntPosition) : playerPosition;
      Iterator<Vec3> trailIterator = this.movementTrail.descendingIterator();

      while (trailIterator.hasNext()) {
         Vec3 trailPoint = trailIterator.next();
         double distance = trailPoint.distanceTo(tntCenter);
         if (distance >= TRAIL_SAFE_TNT_DISTANCE) {
            return trailPoint;
         }

         if (distance > farthestDistance) {
            farthestDistance = distance;
            farthestTrailPoint = trailPoint;
         }
      }

      if (farthestTrailPoint != null && farthestDistance >= TRAIL_MINIMUM_RETREAT_DISTANCE) {
         sg.FlightDebugLog.log(
            this.getCurrentAccountName(),
            TRAIL_RETREAT_LOG_CATEGORY,
            "след короче 15 блоков (точек=" + this.movementTrail.size() + ", дальняя=" + formatDistance(farthestDistance) + ") — ухожу по нему до конца, новый путь не строю"
         );
         return farthestTrailPoint;
      }

      Vec3 retreatDirection;
      if (farthestTrailPoint != null && farthestDistance > 1.0) {
         retreatDirection = playerPosition.subtract(farthestTrailPoint).normalize();
      } else {
         Vec3 lookDirection = mc.player.getLookAngle();
         retreatDirection = new Vec3(-lookDirection.x, 0.0, -lookDirection.z);
         if (retreatDirection.lengthSqr() < RETREAT_DIRECTION_MINIMUM_LENGTH_SQUARED) {
            retreatDirection = new Vec3(1.0, 0.0, 0.0);
         }

         retreatDirection = retreatDirection.normalize();
      }

      sg.FlightDebugLog.log(
         this.getCurrentAccountName(), FALLBACK_RETREAT_LOG_CATEGORY, "следа не хватило (точек=" + this.movementTrail.size() + ", дальняя=" + formatDistance(farthestDistance) + ") — ухожу по обратному вектору"
      );
      return playerPosition.add(retreatDirection.scale(FALLBACK_RETREAT_DISTANCE));
   }

   private Block getBlockBelowPlayer() {
      return mc.player != null && mc.level != null ? mc.level.getBlockState(mc.player.blockPosition().below()).getBlock() : Blocks.AIR;
   }

   private boolean hasPrimedTntNear(BlockPos position) {
      if (position != null && mc.level != null) {
         AABB tntBounds = new AABB(position)
            .inflate(PRIMED_TNT_BOUNDS_X_EXPANSION, PRIMED_TNT_BOUNDS_Y_EXPANSION, PRIMED_TNT_BOUNDS_Z_EXPANSION)
            .expandTowards(0.0, PRIMED_TNT_BOUNDS_DOWNWARD_EXPANSION, 0.0);
         return !mc.level.getEntitiesOfClass(PrimedTnt.class, tntBounds).isEmpty();
      } else {
         return false;
      }
   }

   private void clearFinishedDebrisLanding() {
      if (this.landedOnDebris || this.landingProgressMillis != 0L) {
         if (this.activeState != XrayBaritone.State.MINING_DEBRIS) {
            if (this.landedOnDebris) {
               sg.FlightDebugLog.log(this.getCurrentAccountName(), FINISHED_MINING_LOG_CATEGORY, "добыча кончилась (стадия " + this.activeState + ") — возвращаю полёт");
               this.logTrace(FINISHED_MINING_FLIGHT_TRACE);
            }

            this.landedOnDebris = false;
            this.landingDebrisPosition = null;
            this.landingGoalPosition = null;
            this.landingProgressMillis = 0L;
            if (this.getCurrentBaritone() instanceof Baritone baritone) {
               baritone.setCreativeFlyBrake(null);
            }
         }
      }
   }

   private void tickItemUseWorkflow() {
      if (this.useItem != null && this.useItem.active) {
         if (this.itemUseDeadlineMillis > 0L && System.currentTimeMillis() > this.itemUseDeadlineMillis) {
            this.cancelItemUseWorkflow();
            this.resumeStateAfterItemUse();
         } else if (this.isCorrectItemInUseHand()) {
            this.correctItemSeen = true;
            boolean usingItem = mc.player.isUsingItem();
            boolean useCompleted = false;
            if (usingItem) {
               this.itemUseWasActive = true;
            } else if (this.itemUseWasActive) {
               this.itemUseWasActive = false;
               useCompleted = true;
            }

            if (useCompleted && this.activeState == XrayBaritone.State.USE_POTION) {
               this.cancelItemUseWorkflow();
               this.resumeStateAfterItemUse();
            } else if (!MiningHumanBehaviorController.REACTIONS_ENABLED || System.currentTimeMillis() - this.itemUseStartedMillis >= this.miningHumanBehaviorController.itemUseReactionDelayMillis) {
               this.setUsingItem(true, this.getItemUseHand());
               long elapsedMillis = System.currentTimeMillis() - this.itemUseStartedMillis;
               if (elapsedMillis >= MINIMUM_ITEM_USE_CHECK_MILLIS) {
                  if (this.activeState == XrayBaritone.State.EAT_CHORUS) {
                     boolean chorusTeleported = this.itemUseStartPosition != null
                        && Math.sqrt(this.itemUseStartPosition.distSqr(mc.player.blockPosition())) > ITEM_USE_CHORUS_TELEPORT_DISTANCE;
                     if (chorusTeleported) {
                        this.chorusAttempts = 0;
                        this.cancelItemUseWorkflow();
                        this.resumeStateAfterItemUse();
                     } else if (useCompleted || elapsedMillis > this.useItem.durationMillis) {
                        this.cancelItemUseWorkflow();
                        this.chorusResultStartPosition = mc.player.blockPosition();
                        this.chorusResultTimer.reset();
                        this.activeState = XrayBaritone.State.CHORUS_WAIT_TP;
                     }
                  } else {
                     boolean itemUseComplete;
                     if (this.activeState == XrayBaritone.State.USE_POTION) {
                        itemUseComplete = mc.player.hasEffect(MobEffects.FIRE_RESISTANCE) || elapsedMillis > this.useItem.durationMillis;
                     } else {
                        itemUseComplete = mc.player.getFoodData().getFoodLevel() >= 20 || elapsedMillis > this.useItem.durationMillis;
                     }

                     if (itemUseComplete) {
                        this.cancelItemUseWorkflow();
                        this.resumeStateAfterItemUse();
                     }
                  }
               }
            }
         } else if (this.activeState == XrayBaritone.State.USE_POTION && this.correctItemSeen) {
            this.cancelItemUseWorkflow();
            this.resumeStateAfterItemUse();
         } else if (!this.recoverItemUseSlot()) {
            this.cancelItemUseWorkflow();
            this.resumeStateAfterItemUse();
         } else {
            this.setUsingItem(false, this.getItemUseHand());
            this.itemUseStartedMillis = System.currentTimeMillis();
            this.itemUseStartPosition = mc.player.blockPosition();
         }
      }
   }

   private void tickLavaImmersionRecovery() {
      if (mc.player != null) {
         if (this.isFlightNavigationSelected() && !this.isFlightFallbackActive()) {
            this.fullyImmersedSinceMillis = 0L;
            sg.FlightDebugLog.logRateLimited(LAVA_FLIGHT_LOG_KEY, LAVA_FLIGHT_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), LAVA_FLIGHT_LOG_CATEGORY, LAVA_FLIGHT_RECOVERY_DESCRIPTION);
         } else if (this.isProtectedLavaWork()) {
            this.fullyImmersedSinceMillis = 0L;
            sg.FlightDebugLog.logRateLimited(INTENTIONAL_LAVA_LOG_KEY, INTENTIONAL_LAVA_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), INTENTIONAL_LAVA_LOG_CATEGORY, INTENTIONAL_LAVA_WORK_DESCRIPTION);
         } else if (this.useItem == null && !this.rearrangingInventory) {
            if (this.activeState != XrayBaritone.State.EAT_CHORUS && this.activeState != XrayBaritone.State.CHORUS_WAIT_TP && this.activeState != XrayBaritone.State.CHORUS_RESET) {
               if (!this.isFullyImmersedInLava()) {
                  this.fullyImmersedSinceMillis = 0L;
               } else {
                  long nowMillis = System.currentTimeMillis();
                  if (this.fullyImmersedSinceMillis == 0L) {
                     this.fullyImmersedSinceMillis = nowMillis;
                  } else if (nowMillis - this.fullyImmersedSinceMillis >= FULL_LAVA_IMMERSION_TIMEOUT_MILLIS) {
                     this.logTrace(
                        "утонул в лаве целиком дольше 3с, хорус="
                           + this.xrayMiningEnvironment.hasChorusFruit()
                           + " огнестойка="
                           + mc.player.hasEffect(MobEffects.FIRE_RESISTANCE)
                     );
                     this.fullyImmersedSinceMillis = nowMillis;
                     if (!this.xrayMiningEnvironment.hasChorusFruit()) {
                        this.sendStatusNotification(LAVA_NO_CHORUS_STATUS);
                        this.stopPathingAndMining();
                        this.cancelItemUseWorkflow();
                        this.sendSessionChatOrCommand(LAVA_NO_CHORUS_RTP_COMMAND);
                        this.chorusResetTimer.reset();
                        this.activeState = XrayBaritone.State.CHORUS_RESET;
                        this.fullyImmersedSinceMillis = 0L;
                     } else {
                        this.sendStatusNotification(LAVA_CHORUS_RECOVERY_STATUS);
                        this.startChorusUse();
                     }
                  }
               }
            }
         }
      }
   }

   private void stopInactiveOwnedAutomation() {
      try {
         IBaritone baritone = this.getCurrentBaritone();
         if (baritone == null) {
            return;
         }

         boolean automationActive = baritone.getMineProcess().isActive()
            || baritone.getPathingBehavior().isPathing()
            || baritone.getCustomGoalProcess().isActive()
            || baritone.getBuilderProcess().isActive();
         if (!automationActive) {
            return;
         }

         if (!this.inactiveAutomationStopTimer.hasElapsed(INACTIVE_AUTOMATION_STOP_INTERVAL_MILLIS, true)) {
            return;
         }

         sg.ClientTraceLog.log(INACTIVE_AUTOMATION_STOP_LOG_CATEGORY, this.getCurrentAccountName() + ": модуль не работает, а Baritone активен — гашу (иначе долбит в пустоту)");
         this.releaseOwnedAutomation();
      } catch (Throwable stopFailure) {
      }
   }

   private boolean hasPrimedTntAtPlacement() {
      return this.tntPosition != null && mc.level != null ? !mc.level.getEntitiesOfClass(PrimedTnt.class, new AABB(this.tntPosition).inflate(PLACEMENT_PRIMED_TNT_SCAN_RADIUS)).isEmpty() : false;
   }

   private void sendBaritoneFallbackCommand(String command) {
      this.sendSessionChatOrCommand(command);
   }

   private void tickRetreatToSafePoint() {
      if (!this.isFlightNavigationSelected() || !this.tickFlightRetreat()) {
         this.refreshDebrisTargets();
         if (this.hasNearbyDebrisTarget()) {
            this.savedResumePosition = this.retreatPoint;
            this.resumeState = XrayBaritone.State.GOTO_SAVE_POINT;
            this.stopPathingAndMining();
            this.activeState = XrayBaritone.State.MINING_DEBRIS;
         } else if (MiningHumanBehaviorController.EXPLOSION_WAIT_ENABLED
            && this.miningHumanBehaviorController.isExplosionTarget(this.tntPosition)
            && this.miningHumanBehaviorController.waitForExplosion(this.tntPosition, this.hasPrimedTntNear(this.tntPosition))) {
            this.logTrace(EXPLOSION_DURING_RETREAT_TRACE);
            this.stopPathingAndMining();
            this.explosionTimer.reset();
            this.enterExplosionWait();
         } else if (this.retreatPoint == null) {
            this.explosionTimer.reset();
            this.activeState = XrayBaritone.State.WAITING_BABAH;
         } else {
            double safePointDistanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(this.retreatPoint));
            if (safePointDistanceSquared < SAFE_POINT_ARRIVAL_DISTANCE_SQUARED) {
               this.stopPathingAndMining();
               this.explosionTimer.reset();
               this.enterExplosionWait();
            } else {
               this.setGoalIfChanged(this.retreatPoint);
            }
         }
      }
   }

   private String describeScoreboardObjectives() {
      try {
         Scoreboard scoreboard = mc.level.getScoreboard();
         Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
         StringBuilder description = new StringBuilder();
         if (sidebar != null) {
            description.append(SCOREBOARD_TITLE_PREFIX).append(sidebar.getDisplayName().getString()).append(SCOREBOARD_TITLE_SUFFIX);
         }

         StringBuilder objectiveNames = new StringBuilder();

         for (Objective objective : scoreboard.getObjectives()) {
            objectiveNames.append(objective.getDisplayName().getString()).append(SCOREBOARD_OBJECTIVE_SEPARATOR);
         }

         description.append(SCOREBOARD_OBJECTIVES_PREFIX).append(objectiveNames);
         return description.toString();
      } catch (Exception scoreboardFailure) {
         return "err:" + scoreboardFailure;
      }
   }

   private void onFlightPermissionChanged(boolean flightPermitted) {
      this.synchronizeOwnerSnapshot();
      if (this.isFlightNavigationSelected()) {
         if (flightPermitted) {
            if (this.flightFallback) {
               this.flightFallback = false;
               this.logTrace(SERVER_GRANTED_FLIGHT_TRACE);
            }
         } else if (this.flightControlled || this.flightFallback) {
            this.fallBackFromFlight(SERVER_REVOKED_FLIGHT_REASON);
         }
      }
   }

   private void updateBalanceFromSidebar() {
      Scoreboard scoreboard = mc.level != null ? mc.level.getScoreboard() : null;
      if (scoreboard != null) {
         Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
         if (sidebar != null) {
            List<PlayerScoreEntry> scores = scoreboard.listPlayerScores(sidebar)
               .stream()
               .filter(scoreEntry -> !scoreEntry.owner().startsWith(HIDDEN_SCORE_OWNER_PREFIX))
               .collect(Collectors.toList());
            Collections.reverse(scores);

            for (PlayerScoreEntry visibleScoreEntry : scores) {
               PlayerTeam team = scoreboard.getPlayersTeam(visibleScoreEntry.owner());
               if (team != null) {
                  String scoreText = PlayerTeam.formatNameForTeam(
                        team, Component.literal(visibleScoreEntry.owner())
                     )
                     .getString();
                  if (scoreText.contains(COIN_SIDEBAR_LABEL)) {
                     Matcher coinMatcher = Pattern.compile(COIN_DIGITS_PATTERN).matcher(scoreText);
                     if (coinMatcher.find()) {
                        String coinDigits = coinMatcher.group().replace(COIN_THOUSANDS_SEPARATOR, "");

                        try {
                           this.currentBalance = Integer.parseInt(coinDigits);
                        } catch (NumberFormatException coinParseFailure) {
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private void setBaritoneAllowBreak(Boolean allowBreak) {
      if (this.getCurrentBaritone() instanceof Baritone baritone) {
         baritone.setAllowBreak(allowBreak);
      }
   }

   private void tickLavaStuckRecovery() {
      if (mc.player != null) {
         if (this.isFlightNavigationSelected() && !this.isFlightFallbackActive()) {
            this.lavaProgressPosition = null;
            this.lavaMovementTimer.reset();
         } else if (!mc.player.isInLava()) {
            this.lavaProgressPosition = null;
            this.lavaMovementTimer.reset();
         } else {
            Vec3 playerPosition = mc.player.position();
            if (this.lavaProgressPosition == null) {
               this.lavaProgressPosition = playerPosition;
               this.lavaMovementTimer.reset();
            } else {
               double deltaX = playerPosition.x - this.lavaProgressPosition.x;
               double deltaZ = playerPosition.z - this.lavaProgressPosition.z;
               double horizontalDistance = Math.sqrt(
                  deltaX * deltaX + deltaZ * deltaZ
               );
               if (horizontalDistance > LAVA_PROGRESS_DISTANCE) {
                  this.lavaProgressPosition = playerPosition;
                  this.lavaMovementTimer.reset();
               } else {
                  if (this.lavaMovementTimer.hasElapsedAtLeast(LAVA_STUCK_TIMEOUT_MILLIS)) {
                     if (this.useItem != null
                        || this.rearrangingInventory
                        || this.activeState == XrayBaritone.State.EAT_CHORUS
                        || this.activeState == XrayBaritone.State.CHORUS_WAIT_TP
                        || this.activeState == XrayBaritone.State.CHORUS_RESET) {
                        return;
                     }

                     if (!this.xrayMiningEnvironment.hasChorusFruit()) {
                        this.sendStatusNotification(LAVA_STUCK_NO_CHORUS_STATUS);
                        this.stopPathingAndMining();
                        this.cancelItemUseWorkflow();
                        this.sendSessionChatOrCommand(LAVA_STUCK_NO_CHORUS_RTP_COMMAND);
                        this.chorusResetTimer.reset();
                        this.activeState = XrayBaritone.State.CHORUS_RESET;
                        this.lavaProgressPosition = null;
                        this.lavaMovementTimer.reset();
                        return;
                     }

                     this.sendStatusNotification(LAVA_STUCK_CHORUS_STATUS);
                     this.startChorusUse();
                     this.lavaProgressPosition = null;
                     this.lavaMovementTimer.reset();
                  }
               }
            }
         }
      }
   }

   private void tickRtpReset() {
      if (this.rtpWaitTimer.hasElapsedAtLeast(RTP_RESET_WAIT_MILLIS) && this.activeState == XrayBaritone.State.WAITING_RTP) {
         this.waitingRtp = false;
         this.resetWorkflow();
         this.stopPathingAndMining();
         this.cancelItemUseWorkflow();
      }
   }

   private void startMainHandItemUse(int hotbarSlot, long durationMillis) {
      mc.player.getInventory().selected = hotbarSlot;
      this.itemUseHotbarSlot = hotbarSlot;
      this.useItem = new XrayBaritone.UseItem(InteractionHand.MAIN_HAND, durationMillis);
      this.itemUseStartedMillis = System.currentTimeMillis();
      this.itemUseDeadlineMillis = this.itemUseStartedMillis + durationMillis + ITEM_USE_DEADLINE_GRACE_MILLIS;
      this.correctItemSeen = false;
      this.itemUseWasActive = false;
      this.useItem.active = true;
      this.miningHumanBehaviorController.sampleItemUseReactionDelay();
   }

   private void pauseBaritone() {
      try {
         this.getCurrentBaritone().getCommandManager().execute(BARITONE_PAUSE_COMMAND);
      } catch (Throwable pauseFailure) {
         this.sendBaritoneFallbackCommand(BARITONE_PAUSE_FALLBACK_COMMAND);
      }
   }

   boolean isFlightNavigationSelected() {
      return this.navigationSetting.isSelected(FLIGHT_SELECTED_NAVIGATION_OPTION);
   }

   private boolean aimAtBlock(BlockPos position) {
      if (position != null && mc.player != null && mc.player.connection != null) {
         Vec3 eyePosition = mc.player.getEyePosition(1.0F);
         this.aimedBlockHit = this.findVisibleBlockHit(position);
         Vec3 aimPoint;
         if (MiningHumanBehaviorController.HUMAN_AIM_ENABLED) {
            aimPoint = this.miningHumanBehaviorController.getAimPointOnFace(position, this.aimedBlockHit);
         } else if (this.aimedBlockHit != null) {
            Direction hitFace = this.aimedBlockHit.getDirection();
            aimPoint = Vec3.atCenterOf(position)
               .add(
                  hitFace.getStepX() * AIM_FACE_X_OFFSET,
                  hitFace.getStepY() * AIM_FACE_Y_OFFSET,
                  hitFace.getStepZ() * AIM_FACE_Z_OFFSET
               );
         } else {
            aimPoint = this.getNearFacePoint(position, eyePosition);
         }

         this.lookAtPosition(aimPoint);
         return this.aimedBlockHit != null;
      } else {
         return false;
      }
   }

   private void detectPlannedHubTransition() {
      if (this.hubTransitionPlanned && BossHealthOverlay.isHub && mc.level.dimension() == Level.OVERWORLD) {
         this.enterHubCooldown(PLANNED_HUB_REASON, false);
      }
   }

   private int findMostDurablePickaxeSlot() {
      int bestSlot = -1;
      int bestDurability = -1;

      for (int inventoryIndex = 0; inventoryIndex < 36; inventoryIndex++) {
         ItemStack stack = mc.player.getInventory().getItem(inventoryIndex);
         if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (item == Items.DIAMOND_PICKAXE || item == Items.NETHERITE_PICKAXE) {
               int remainingDurability = stack.getMaxDamage() - stack.getDamageValue();
               if (remainingDurability > bestDurability) {
                  bestDurability = remainingDurability;
                  bestSlot = inventoryIndex;
               }
            }
         }
      }

      return bestSlot;
   }

   private void lookAtPosition(Vec3 target) {
      if (mc.player != null) {
         if (MiningHumanBehaviorController.HUMAN_AIM_ENABLED) {
            this.miningHumanBehaviorController.aimAtPoint(target);
         } else {
            Vec3 eyePosition = mc.player.getEyePosition(1.0F);
            double deltaX = target.x - eyePosition.x;
            double deltaY = target.y - eyePosition.y;
            double deltaZ = target.z - eyePosition.z;
            float yaw = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
            float pitch = (float)(
               -Math.toDegrees(
                  Math.atan2(
                     deltaY,
                     Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
                  )
               )
            );
            if (this.isFlightNavigationSelected()) {
               float[] humanizedRotations = this.miningHumanBehaviorController
                  .smoothRotation(
                     yaw,
                     pitch,
                     (float)Math.sqrt(
                        deltaX * deltaX
                           + deltaY * deltaY
                           + deltaZ * deltaZ
                     )
                  );
               yaw = humanizedRotations[0];
               pitch = humanizedRotations[1];
            }

            mc.player.setYRot(yaw);
            mc.player.setXRot(pitch);
            mc.player.yHeadRot = yaw;
            mc.player.yBodyRot = yaw;
         }
      }
   }

   private void saveResumeState() {
      if (!this.resumeStateSaved) {
         this.resumeState = this.activeState;
         this.savedResumePosition = mc.player.blockPosition();
         this.resumeStateSaved = true;
      }
   }

   private boolean startForwardWalkSearch() {
      if (mc.player == null) {
         return false;
      } else {
         float yaw = mc.player.getYRot();
         double directionX = -Math.sin(Math.toRadians(yaw));
         double directionZ = Math.cos(Math.toRadians(yaw));
         BlockPos playerPosition = mc.player.blockPosition();
         int targetX = playerPosition.getX() + (int)Math.round(directionX * FORWARD_WALK_X_DISTANCE);
         int targetZ = playerPosition.getZ() + (int)Math.round(directionZ * FORWARD_WALK_Z_DISTANCE);
         if (Math.abs(targetX) <= 1400 && Math.abs(targetZ) <= 1400) {
            this.forwardWalkTarget = new BlockPos(targetX, playerPosition.getY(), targetZ);
            this.forwardWalkAttempts++;
            this.stopPathingAndMining();
            this.setGoalAndPath(targetX, playerPosition.getY(), targetZ);
            this.forwardWalkTimer.reset();
            this.activeState = XrayBaritone.State.WALK_FORWARD;
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean canPerformIdleHumanAction() {
      if (mc.player == null || mc.level == null) {
         return false;
      } else if (this.useItem != null || this.rearrangingInventory || !this.automationRunning || mc.player.isUsingItem()) {
         return false;
      } else if (mc.player.containerMenu == mc.player.inventoryMenu && !mc.player.isInLava()) {
         IBaritone baritone = this.getCurrentBaritone();
         return baritone == null
            ? false
            : !baritone.getPathingBehavior().isPathing()
               && !baritone.getMineProcess().isActive()
               && !baritone.getCustomGoalProcess().isActive()
               && !baritone.getBuilderProcess().isActive();
      } else {
         return false;
      }
   }

   @Override
   public void onDisabled() {
      this.synchronizeOwnerSnapshot();
      super.onDisabled();
      this.completionActionPending = false;
      if (this.useItem != null) {
         this.cancelItemUseWorkflow();
      }

      BaritoneAPI.getSettings().allowInventory.value = false;
      this.setBaritoneAllowBreak((Boolean)null);
      Baritone.settings().assumeWalkOnLava.value = false;
      this.resetWorkflow();
      this.stopPathingAndMining();
      this.disableFlight();
      this.setUsingItem(false, this.getItemUseHand());
      this.emptyStaffWarningShown = false;
      this.rearrangingInventory = false;
      restoreSavedFrameRateLimit();
      if (mc.options.pauseOnLostFocus) {
         mc.options.pauseOnLostFocus = false;
      }

      if (mc.player != null && !BotSessionManager.getInstance().isContextSwapped()) {
         mc.player.input = new sg.ClientKeyboardInput(Minecraft.getInstance().options);
      }
   }

   private void tickReturnAfterDeposit() {
      if (!this.returningAfterDeposit) {
         if (mc.player.containerMenu instanceof ChestMenu) {
            mc.player.closeContainer();
         }

         if (mc.screen != null) {
            mc.setScreen(null);
         }

         if (this.debrisCountBeforeDeposit >= 0) {
            int depositedDebrisCount = Math.max(0, this.debrisCountBeforeDeposit - this.countInventoryDebris());
            this.sendStatusNotification(depositedDebrisCount > 0 ? "Засейвил, кол-во обломков: " + depositedDebrisCount : EMPTY_DEPOSIT_COMPLETED_STATUS);
         }

         this.debrisCountBeforeDeposit = -1;
         String returnAnarchyDigits = this.saveReturnAnarchyDigits;
         if (returnAnarchyDigits == null || returnAnarchyDigits.isEmpty()) {
            returnAnarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true));
         }

         this.setBaritoneAllowBreak(true);
         this.sendSessionChatOrCommand("/an" + returnAnarchyDigits);
         this.returningAfterDeposit = true;
         this.leftSaveAnarchy = false;
         this.anarchyTransitionStartPosition = mc.player.blockPosition();
         this.anarchyTransitionStartDimension = mc.level.dimension().location().toString();
         this.lastAnarchyArrivalPosition = null;
         this.saveReturnWaitTimer.reset();
      } else {
         BlockPos playerPosition = mc.player.blockPosition();
         String dimension = mc.level.dimension().location().toString();
         if (!this.leftSaveAnarchy) {
            boolean leftSaveAnarchy = !dimension.equals(this.anarchyTransitionStartDimension)
               || this.anarchyTransitionStartPosition != null && Math.sqrt(this.anarchyTransitionStartPosition.distSqr(playerPosition)) > SAVE_RETURN_TRANSITION_DISTANCE;
            if (leftSaveAnarchy) {
               this.leftSaveAnarchy = true;
               this.lastAnarchyArrivalPosition = playerPosition;
               this.saveReturnWaitTimer.reset();
            } else if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveReturnWaitTimer.hasElapsedRandomized(SAVE_RETURN_LOAD_BASE_WAIT_MILLIS, SAVE_RETURN_LOAD_JITTER_MILLIS) : this.saveReturnWaitTimer.hasElapsed(SAVE_RETURN_LOAD_FIXED_WAIT_MILLIS, true)) {
               String retryAnarchyDigits = this.saveReturnAnarchyDigits.isEmpty() ? this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true)) : this.saveReturnAnarchyDigits;
               this.sendSessionChatOrCommand("/an" + retryAnarchyDigits);
            }
         } else {
            if (this.lastAnarchyArrivalPosition == null || Math.sqrt(this.lastAnarchyArrivalPosition.distSqr(playerPosition)) > SAVE_RETURN_ARRIVAL_MOVEMENT_DISTANCE) {
               this.lastAnarchyArrivalPosition = playerPosition;
               this.saveReturnWaitTimer.reset();
               return;
            }

            if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.canPerformIdleHumanAction()) {
               this.miningHumanBehaviorController.updateIdleLook(null, false);
            }

            if ((MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveReturnWaitTimer.hasElapsedCached(() -> this.miningHumanBehaviorController.sampleTriangularDelay(SAVE_RETURN_SETTLE_MINIMUM_MILLIS, SAVE_RETURN_SETTLE_MAXIMUM_MILLIS)) : this.saveReturnWaitTimer.hasElapsedAtLeast(SAVE_RETURN_SETTLE_FIXED_WAIT_MILLIS))
               && mc.level.dimension() == Level.NETHER) {
               this.savingResources = false;
               this.returningAfterDeposit = false;
               this.leftForSaveAnarchy = false;
               this.leftSaveAnarchy = false;
               this.saveChestPosition = null;
               this.resetWorkflow();
            } else if (this.saveReturnWaitTimer.hasElapsedAtLeast(SAVE_RETURN_TIMEOUT_MILLIS)) {
               this.savingResources = false;
               this.returningAfterDeposit = false;
               this.leftForSaveAnarchy = false;
               this.leftSaveAnarchy = false;
               this.saveChestPosition = null;
               this.resetWorkflow();
            }
         }
      }
   }

   private void tickAutomation(PlayerUpdateEvent event) {
      if (!this.requirementsPassed) {
         long nowMillis = System.currentTimeMillis();
         if (this.lastRequirementCheckMillis != 0L && nowMillis - this.lastRequirementCheckMillis < REQUIREMENT_RETRY_INTERVAL_MILLIS) {
            this.stopInactiveOwnedAutomation();
            return;
         }

         this.lastRequirementCheckMillis = nowMillis;
         if (!this.validateAutomationRequirements()) {
            sg.ClientTraceLog.log(FAILED_REQUIREMENTS_LOG_CATEGORY, this.getCurrentAccountName() + ": проверки не пройдены — снимаю модуль и отпускаю Baritone");
            this.releaseOwnedAutomation();
            BotSessionManager.getInstance().setCurrentSessionModuleEnabled(this, false);
            return;
         }

         this.requirementsPassed = true;
      }

      this.applyOwnedFrameRateLimit();
      if (BritvaClient.betaAccess) {
         if (BritvaClient.getInstance().getModules().get(MineBaritone.class).isEnabled()) {
            BritvaClient.getInstance().getModules().get(MineBaritone.class).setEnabled(false);
         }

         if (this.activeState == XrayBaritone.State.MOVING_TO_POINT) {
            boolean customGoalActive = this.getCurrentBaritone().getCustomGoalProcess().isActive();
            if (customGoalActive && this.workPoint != null) {
               double goalDeltaX = this.workPoint.getX() - mc.player.getX();
               double goalDeltaZ = this.workPoint.getZ() - mc.player.getZ();
               double goalHorizontalDistance = Math.sqrt(
                  goalDeltaX * goalDeltaX + goalDeltaZ * goalDeltaZ
               );
               if (goalHorizontalDistance > WORK_POINT_FAR_HORIZONTAL_DISTANCE && this.workPointDistanceCheckTimer.hasElapsed(WORK_POINT_DISTANCE_CHECK_INTERVAL_MILLIS, true)) {
                  this.stopPathingAndMining();
                  this.resetWorkflow();
               }
            }
         }

         if (this.activeState != XrayBaritone.State.SEARCH_BEST_POINT) {
            this.workPointSearchTimer.reset();
         }

         if (BritvaClient.betaAccess && mc.level != null && mc.player != null) {
            this.miningHumanBehaviorController.bindBehaviorContext(this.activeState);
            this.setBaritoneAllowBreak(!this.isDepositingResources());
            this.updateFlightSafely();
            this.updateBalanceFromSidebar();
            this.warnMissingNetherrack();
            if (mc.player.containerMenu != null && mc.player.containerMenu instanceof ChestMenu unusedChestMenu) {
               ;
            }

            if (mc.player.isDeadOrDying()) {
               this.sendStatusNotification(PLAYER_DEATH_STATUS);
               this.finishCurrentOwner();
            } else if (this.savingResources) {
               this.tickResourceDepositWorkflow();
            } else {
               if (this.extraFunctionsSetting.isSelected(ATTACK_MOBS_SELECTED_OPTION) && (this.activeState == XrayBaritone.State.MINING_DEBRIS || this.activeState == XrayBaritone.State.PLACE_TNT)) {
                  double mobScanRadius = MOB_SCAN_RADIUS;
                  double mobAttackRange = MOB_ATTACK_RANGE;
                  double mobAttackRangeSquared = mobAttackRange * mobAttackRange;
                  boolean mobFound = false;

                  for (Entity entity : mc.level
                     .getEntitiesOfClass(Entity.class, mc.player.getBoundingBox().inflate(mobScanRadius))) {
                     if (entity instanceof LivingEntity
                        && entity != mc.player
                        && !(((LivingEntity)entity).getHealth() <= 0.0F)) {
                        EntityType<?> entityType = entity.getType();
                        if (entityType == EntityType.WITHER_SKELETON
                           || entityType == EntityType.HOGLIN
                           || entityType == EntityType.ZOGLIN
                           || entityType == EntityType.PIGLIN
                           || entityType == EntityType.ZOMBIFIED_PIGLIN
                           || entityType == EntityType.BLAZE
                           || entityType == EntityType.MAGMA_CUBE
                           || entityType == EntityType.WITHER
                           || entityType == EntityType.GHAST) {
                           double deltaX = entity.getX() - mc.player.getX();
                           double deltaY = entity.getY() - mc.player.getY();
                           double deltaZ = entity.getZ() - mc.player.getZ();
                           double maxVerticalDistance = MOB_MAXIMUM_VERTICAL_DISTANCE;
                           if (!(Math.abs(deltaY) > maxVerticalDistance)) {
                              double distanceSquared = deltaX * deltaX
                                 + deltaY * deltaY
                                 + deltaZ * deltaZ;
                              if (!(distanceSquared > mobAttackRangeSquared)) {
                                 mobFound = true;
                                 if (this.automationRunning) {
                                    this.pauseBaritone();
                                    this.automationRunning = false;
                                 }

                                 if (mc.player.getAttackStrengthScale(MOB_ATTACK_STRENGTH_PARTIAL_TICK) >= 1.0F) {
                                    mc.gameMode.attack(mc.player, entity);
                                    mc.player.swing(InteractionHand.MAIN_HAND);
                                 }
                                 break;
                              }
                           }
                        }
                     }
                  }

                  if (!mobFound && !this.automationRunning) {
                     this.resumeBaritone();
                     this.automationRunning = true;
                     return;
                  }

                  if (!this.automationRunning) {
                     return;
                  }
               }

               if (this.rearrangingInventory) {
                  this.tickInventoryRearrangement();
               } else if (this.xrayMiningEnvironment.needsInventoryOrganization()) {
                  this.startInventoryRearrangement();
               } else {
                  this.tickRtpReset();
                  if (this.activeState != XrayBaritone.State.WAITING_HUB && mc.level.dimension() != Level.NETHER) {
                     this.detectUnexpectedHubTransition();
                     this.detectPlannedHubTransition();
                  }

                  if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED) {
                     this.tickIdleHumanBehavior();
                  }

                  if (!this.tickHubCooldown()) {
                     this.tickAnarchyReturnFromHub();
                     this.tickForeignTntCooldown();
                     List<String> staffNames = sg.StaffConfigStore.getInstance().getEntries().stream().map(sg.StaffConfigStore.Entry::getName).toList();
                     if (staffNames.isEmpty() && !this.emptyStaffWarningShown) {
                        this.emptyStaffWarningShown = true;
                        ClientChat.send(EMPTY_STAFF_LIST_WARNING);
                     }

                     if (!this.waitingRtp && !this.waitingForeignTnt && !this.hubCooldownActive && mc.level.dimension() == Level.NETHER) {
                        this.tickMovementStuckRecovery();
                        this.tickLavaImmersionRecovery();
                        this.tickLavaStuckRecovery();
                        if (this.extraFunctionsSetting.isSelected(LEAVE_FOREIGN_TNT_SELECTED_OPTION)) {
                           this.leaveForForeignTnt();
                        }
                     }

                     this.xrayMiningEnvironment.updateAnarchyFromScoreboard();
                     if (BossHealthOverlay.prova) {
                        String checkMessage = STAFF_CHECK_MESSAGE;
                        if (this.telegramSetting.getValue()) {
                           sg.DisabledTelegramSender.onProfileNotification(checkMessage, this.getCurrentAccountName());
                        } else {
                           ClientChat.send(checkMessage);
                        }

                        this.finishCurrentOwner();
                     } else {
                        boolean staffOnline = this.hasOnlineStaff();
                        if (staffOnline && !this.staffDetected && !this.hubCooldownActive) {
                           this.staffDetected = true;
                           this.leaveForStaff();
                        } else {
                           String friendName = this.xrayMiningEnvironment.findOtherPlayerName();
                           if (mc.level.dimension() == Level.NETHER && !this.hubCooldownActive) {
                              if (friendName != null && !friendName.isEmpty() && !this.friendDetected) {
                                 this.friendDetected = true;
                                 System.out.println(friendName);
                                 this.leaveForFriend(friendName);
                                 return;
                              }

                              if (mc.player.getHealth() < this.minimumHealthSetting.getValue() && this.xrayMiningEnvironment.hasNearbyMonsters(LOW_HEALTH_MONSTER_SCAN_RADIUS)) {
                                 this.leaveForLowHealth();
                                 return;
                              }

                              if (friendName == null || friendName.isEmpty()) {
                                 this.friendDetected = false;
                              }

                              if (!staffOnline) {
                                 this.staffDetected = false;
                              }
                           }

                           if (mc.level.dimension() == Level.NETHER) {
                              if (this.useItem != null) {
                                 this.tickItemUseWorkflow();
                              }

                              if (this.activeState != XrayBaritone.State.EAT_CHORUS) {
                                 if (this.activeState == XrayBaritone.State.CHORUS_WAIT_TP) {
                                    this.tickChorusTeleportResult();
                                 } else if (this.activeState != XrayBaritone.State.CHORUS_RESET) {
                                    if (this.useItem != null && mc.screen != null && this.useItem.active) {
                                       mc.screen.onClose();
                                    }

                                    if (this.debrisRecoveryWait) {
                                       if (this.debrisRecoveryWaitTimer.hasElapsedAtLeast(DEBRIS_RECOVERY_WAIT_MILLIS)) {
                                          this.debrisRecoveryWait = false;
                                          this.debrisRecoveryWaitTimer.reset();
                                          this.activeState = XrayBaritone.State.WAITING_BABAH;
                                       }
                                    } else if (this.prepareSurvivalItems()) {
                                       switch (this.activeState) {
                                          case CHECK_OTHER_DEBRIS:
                                             this.tickExistingDebrisCheck();
                                             break;
                                          case SEARCH_BEST_POINT:
                                             this.tickWorkPointSearch();
                                             break;
                                          case WALK_FORWARD:
                                             this.tickForwardWalkSearch();
                                             break;
                                          case MOVING_TO_POINT:
                                             this.tickApproachWorkPoint();
                                             break;
                                          case FIND_TNT_POINT:
                                             this.tickTntPointSearch();
                                             break;
                                          case PLACE_TNT:
                                             this.tickTntPlacement();
                                             break;
                                          case ACTIVE_TNT:
                                             this.tickTntIgnition();
                                             break;
                                          case FIND_SAVE_POINT:
                                             this.findRetreatPoint();
                                             break;
                                          case GOTO_SAVE_POINT:
                                             this.tickRetreatToSafePoint();
                                             break;
                                          case WAITING_BABAH:
                                             this.tickExplosionWait();
                                          case WAITING_HUB:
                                          case EAT_FOOD:
                                          case USE_POTION:
                                          case EAT_CHORUS:
                                          case CHORUS_WAIT_TP:
                                          case CHORUS_RESET:
                                          case WAITING_RTP:
                                          case WAITING_SFO_TNT:
                                          default:
                                             break;
                                          case SEARCH_DEBRIS:
                                             this.tickDebrisSearch();
                                             break;
                                          case MINING_DEBRIS:
                                             this.tickDebrisMining();
                                             break;
                                          case BACK_TO_SAVED_POINT:
                                             this.tickReturnToSavedPoint();
                                       }
                                    }
                                 } else {
                                    if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.chorusResetTimer.hasElapsedRandomized(CHORUS_RESET_BASE_DELAY_MILLIS, CHORUS_RESET_JITTER_MILLIS) : this.chorusResetTimer.hasElapsed(CHORUS_RESET_FIXED_DELAY_MILLIS, true)) {
                                       this.workPointDistanceCheckTimer.reset();
                                       this.stopPathingAndMining();
                                       this.cancelItemUseWorkflow();
                                       this.waitingRtp = false;
                                       this.resetWorkflow();
                                       this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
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
      }
   }

   @Override
   public void onOwnerRevoked() {
      this.synchronizeOwnerSnapshot();
      this.setBaritoneAllowBreak((Boolean)null);
      this.releaseOwnedAutomation();
   }

   private boolean hasMagnetPickaxe() {
      try {
         ItemStack pickaxeStack = this.getPreferredPickaxeStack();
         if (pickaxeStack.isEmpty()) {
            return false;
         }

         String itemDescription = BritvaClient.getStackComponentsText(pickaxeStack);
         return itemDescription != null && itemDescription.contains(MAGNET_ITEM_DESCRIPTION);
      } catch (Throwable descriptionFailure) {
         return false;
      }
   }

   private void logFlightDecision() {
      if (mc.player != null) {
         String decision = "режим="
            + (this.flightDecision.isEmpty() ? UNKNOWN_FLIGHT_DECISION : this.flightDecision)
            + " стадия="
            + String.valueOf(this.activeState)
            + " летит="
            + mc.player.getAbilities().flying
            + " земля="
            + mc.player.onGround()
            + " опораПодНогами="
            + String.valueOf(this.hasSupportBelowPlayer() ? this.getBlockBelowPlayer() : NO_SUPPORT_BLOCK_DESCRIPTION)
            + " копает="
            + (this.getCurrentBaritone() instanceof Baritone baritone && baritone.isCreativeFlyDigging())
            + " лава="
            + mc.player.isInLava()
            + " эфф="
            + this.getPickaxeEfficiency()
            + " поз="
            + mc.player.blockPosition().toShortString();
         if (!this.flightDecision.equals(this.lastLoggedFlightDecision)) {
            this.lastLoggedFlightDecision = this.flightDecision;
            sg.FlightDebugLog.log(this.getCurrentAccountName(), CHANGED_FLIGHT_DECISION_LOG_CATEGORY, decision);
         } else {
            sg.FlightDebugLog.logRateLimited(FLIGHT_DECISION_LOG_KEY, FLIGHT_DECISION_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), FLIGHT_DECISION_LOG_CATEGORY, decision);
         }
      }
   }

   private void tickDebrisSearch() {
      this.refreshDebrisTargets();
      if (!this.debrisTargets.isEmpty()) {
         if (!this.completionActionPending) {
            this.completionActionPending = true;
         }

         this.logTrace("после взрыва найдено обломков: " + this.debrisTargets.size() + " (в реестре " + XrayBypass.getOreBoxes().size() + ") — начинаю добычу");
         ClientChat.send("Найдено " + XrayBypass.getOreBoxes().size() + " обломков, начинаю добычу.");
         if (this.telegramSetting.getValue()) {
            String telegramInventorySummary = this.formatTelegramInventorySummary();
            sg.DisabledTelegramSender.onInventorySummary(telegramInventorySummary);
         }

         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else if (this.debrisSearchTimer.hasElapsedAtLeast(DEBRIS_SEARCH_TIMEOUT_MILLIS)) {
         this.logTrace(DEBRIS_SEARCH_TIMEOUT_TRACE);
         this.restartMiningCycle();
      }
   }

   private String describeNearbyBlockCache() {
      try {
         Collection<BlockPos> positions = this.collectNearbyDebugPositions();
         return positions.isEmpty() ? "" : BotSessionManager.getInstance().describeBlockDifferences(new ArrayList<>(positions));
      } catch (Throwable cacheLookupFailure) {
         return "";
      }
   }

   public void stopPathingAndMining() {
      sg.FlightDebugLog.logRateLimited("stopAll-" + getCallingMethodName(), STOP_PATH_MINING_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), STOP_PATH_MINING_LOG_CATEGORY, "сбрасываю путь и добычу из " + getCallingMethodName() + " стадия=" + this.activeState);
      IBaritone baritone = this.getCurrentBaritone();
      mc.schedule(() -> {
         if (baritone != null) {
            baritone.getPathingBehavior().cancelEverything();
            baritone.getMineProcess().cancel();
         }
      });
   }

   private static boolean isOutsideFaceCenter(double coordinate) {
      return coordinate < MINIMUM_FACE_CENTER_COORDINATE || coordinate > MAXIMUM_FACE_CENTER_COORDINATE;
   }

   public XrayBaritone() {
      super(MODULE_NAME, Category.Player, -1);
      this.firstAnarchySetting = new TextSetting(FIRST_ANARCHY_LABEL, DEFAULT_FIRST_ANARCHY_COMMAND);
      this.secondAnarchySetting = new TextSetting(SECOND_ANARCHY_LABEL, DEFAULT_SECOND_ANARCHY_COMMAND);
      this.extraFunctionsSetting = new MultiSelectSetting(EXTRA_FUNCTIONS_LABEL, LEAVE_FOREIGN_TNT_OPTION, LEAVE_FRIENDS_OPTION, ATTACK_MOBS_OPTION);
      this.minimumHealthSetting = new SliderSetting(MINIMUM_HEALTH_LABEL, DEFAULT_MINIMUM_HEALTH, 2.0F, MAXIMUM_HEALTH_SETTING, 1.0F);
      this.hubCooldownMinutesSetting = new SliderSetting(HUB_COOLDOWN_LABEL, DEFAULT_HUB_COOLDOWN_MINUTES, MINIMUM_HUB_COOLDOWN_MINUTES, MAXIMUM_HUB_COOLDOWN_MINUTES, 1.0F);
      this.navigationSetting = new ModeSetting(NAVIGATION_LABEL, DEFAULT_NAVIGATION_MODE, WALK_NAVIGATION_OPTION, FLY_NAVIGATION_OPTION);
      this.flightSpeedSetting = new SliderSetting(FLIGHT_SPEED_LABEL, DEFAULT_FLIGHT_SPEED, MINIMUM_FLIGHT_SPEED, MAXIMUM_FLIGHT_SPEED, FLIGHT_SPEED_STEP, true).visibleWhen(() -> this.navigationSetting.isSelected(FLIGHT_SPEED_VISIBLE_MODE));
      this.saveResourcesSetting = new BooleanSetting(SAVE_RESOURCES_LABEL, false).withDescription(SAVE_RESOURCES_DESCRIPTION);
      this.saveAnarchySetting = new TextSetting(SAVE_ANARCHY_LABEL, DEFAULT_SAVE_ANARCHY_COMMAND).withDescription(SAVE_ANARCHY_DESCRIPTION);
      this.completionActionSetting = new ModeSetting(COMPLETION_ACTION_LABEL, DEFAULT_COMPLETION_ACTION, DISABLE_COMPLETION_OPTION, SUSPEND_COMPLETION_OPTION, SHUTDOWN_COMPLETION_OPTION).withDescription(COMPLETION_ACTION_DESCRIPTION);
      this.telegramSetting = new BooleanSetting(TELEGRAM_LABEL, false).withDescription(TELEGRAM_DESCRIPTION);
      this.telegramFieldsSetting = new MultiSelectSetting(TELEGRAM_FIELDS_LABEL, TELEGRAM_TNT_OPTION, TELEGRAM_DEBRIS_OPTION, TELEGRAM_ACCOUNT_OPTION, TELEGRAM_OTHER_OPTION)
         .withDescription(TELEGRAM_FIELDS_DESCRIPTION)
         .visibleWhen(() -> this.telegramSetting.getValue());
      this.activeState = XrayBaritone.State.CHECK_OTHER_DEBRIS;
      this.stateAfterHub = null;
      this.workPoint = null;
      this.tntPosition = null;
      this.retreatPoint = null;
      this.savedResumePosition = null;
      this.lastProgressPosition = null;
      this.debrisTarget = null;
      this.visitedWorkPoints = new ArrayList<>();
      this.debrisTargets = new ArrayList<>();
      this.explosionTimer = new Stopwatch();
      this.ЬЦ = new Stopwatch();
      this.debrisSearchTimer = new Stopwatch();
      this.hubWaitTimer = new Stopwatch();
      this.anarchyJoinTimer = new Stopwatch();
      this.unexpectedHubGuardTimer = new Stopwatch();
      this.movementStuckTimer = new Stopwatch();
      this.rtpWaitTimer = new Stopwatch();
      this.lavaMovementTimer = new Stopwatch();
      this.foreignTntCooldownTimer = new Stopwatch();
      this.hubCommandRetryTimer = new Stopwatch();
      this.hubCooldownTimer = new Stopwatch();
      this.debrisRecoveryWaitTimer = new Stopwatch();
      this.inventoryActionTimer = new Stopwatch();
      this.saveAnarchyWaitTimer = new Stopwatch();
      this.saveChestClickTimer = new Stopwatch();
      this.depositClickTimer = new Stopwatch();
      this.saveReturnWaitTimer = new Stopwatch();
      this.hubCooldownActive = false;
      this.debrisRecoveryWait = false;
      this.rearrangingInventory = false;
      this.friendDetected = false;
      this.staffDetected = false;
      this.pendingHubRetry = false;
      this.savingResources = false;
      this.leftForSaveAnarchy = false;
      this.returningAfterDeposit = false;
      this.leftSaveAnarchy = false;
      this.saveChestPosition = null;
      this.anarchyTransitionStartPosition = null;
      this.lastAnarchyArrivalPosition = null;
      this.anarchyTransitionStartDimension = "";
      this.saveReturnAnarchyDigits = "";
      this.debrisCountBeforeDeposit = -1;
      this.chestOpenAttempts = 0;
      this.currentAnarchyDigits = "";
      this.hubReturnAnarchyDigits = "";
      this.hubCommandAttempts = 0;
      this.hubCommandAttemptLimit = 5;
      this.currentBalance = 0;
      this.xrayMiningEnvironment = new XrayMiningEnvironment();
      this.chorusResultStartPosition = null;
      this.chorusResultTimer = new Stopwatch();
      this.itemUseStartPosition = null;
      this.mendingTimer = new Stopwatch();
      this.useItem = null;
      this.itemUseStartedMillis = 0L;
      this.correctItemSeen = false;
      this.itemUseWasActive = false;
      this.itemUseDeadlineMillis = 0L;
      this.random = new Random();
      this.lavaProgressPosition = null;
      this.chorusAttempts = 0;
      this.snapshotsByOwner = new WeakHashMap<>();
      this.automationRunning = true;
      this.completionActionPending = false;
      this.workPointDistanceCheckTimer = new Stopwatch();
      this.ignitionClickTimer = new Stopwatch();
      this.tntPlacementTimer = new Stopwatch();
      this.stuckPathResetAttempted = false;
      this.inactiveAutomationStopTimer = new Stopwatch();
      this.miningLandingWaitTimer = new Stopwatch();
      this.miningIdleLogTimer = new Stopwatch();
      this.tntMissingSinceMillis = 0L;
      this.lighterReadyMillis = 0L;
      this.inventoryRearrangementTimer = new Stopwatch();
      this.chorusResetTimer = new Stopwatch();
      this.П = null;
      this.й8 = 0L;
      this.й5 = 0L;
      this.stateSnapshotLogTimer = new Stopwatch();
      this.worldCacheLogTimer = new Stopwatch();
      this.itemUseHotbarSlot = -1;
      this.netherrackWarningTimer = new Stopwatch();
      this.survivalCheckDelayTimer = new Stopwatch();
      this.flightPickaxeWarningTimer = new Stopwatch();
      this.bestLandingDistance = INITIAL_LANDING_DISTANCE;
      this.bestGoalHeuristic = INITIAL_GOAL_HEURISTIC;
      this.movementTrail = new ArrayDeque<>();
      this.flightDecision = "";
      this.lastLoggedFlightDecision = "";
      this.debrisFailureCounts = new HashMap<>();
      this.lastStartedMiningTarget = null;
      this.lastMiningStartMillis = 0L;
      this.deferredDebrisUntilMillis = new HashMap<>();
      this.forwardWalkTimer = new Stopwatch();
      this.workPointSearchTimer = new Stopwatch();
      this.miningHumanBehaviorController = new MiningHumanBehaviorController();
      this.depositClickDelayMillis = DEFAULT_DEPOSIT_CLICK_DELAY_MILLIS;
      this.lastSaveDebugLogMillis = 0L;
      this.fullyImmersedSinceMillis = 0L;
      this.addSettings(this.firstAnarchySetting, this.secondAnarchySetting, this.minimumHealthSetting, this.hubCooldownMinutesSetting, this.navigationSetting, this.flightSpeedSetting, this.extraFunctionsSetting, this.completionActionSetting, this.saveResourcesSetting, this.saveAnarchySetting, this.telegramSetting, this.telegramFieldsSetting);
      this.saveAnarchySetting.visibleWhen(() -> this.saveResourcesSetting.getValue());
      this.setBetaOnly(true);
      this.setSessionScoped(true);
   }

   private void applyOwnedFrameRateLimit() {
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         if (frameRateLimitOwner != null && frameRateLimitOwner != ownerKey) {
            restoreSavedFrameRateLimit();
         }

         if (frameRateLimitOwner == null) {
            savedFrameRateLimit = mc.options.framerateLimit().get();
            if (savedFrameRateLimit != 60) {
               mc.options.framerateLimit().set(60);
            }

            frameRateLimitOwner = ownerKey;
         }
      } else if (frameRateLimitOwner == ownerKey) {
         restoreSavedFrameRateLimit();
      }
   }

   private Collection<BlockPos> collectNearbyDebugPositions() {
      LinkedHashSet<BlockPos> positions = new LinkedHashSet<>();
      if (mc.player == null) {
         return positions;
      }

      BlockPos playerPosition = mc.player.blockPosition();
      positions.add(playerPosition);
      positions.add(playerPosition.below());
      positions.add(playerPosition.above());
      positions.add(playerPosition.above(2));
      Vec3 lookDirection = mc.player.getLookAngle();
      BlockPos lookPosition = playerPosition.offset(
         (int)Math.round(lookDirection.x), 0, (int)Math.round(lookDirection.z)
      );
      positions.add(lookPosition);
      positions.add(lookPosition.above());

      try {
         this.getCurrentBaritone().getPlayerContext().getSelectedBlock().ifPresent(positions::add);
      } catch (Throwable selectedBlockFailure) {
      }

      if (this.debrisTarget != null && mc.player.distanceToSqr(Vec3.atCenterOf(this.debrisTarget)) < NEARBY_DEBUG_TARGET_DISTANCE_SQUARED) {
         positions.add(this.debrisTarget);
      }

      return positions;
   }

   private boolean isHitOutsideFaceCenter(BlockHitResult hit) {
      BlockPos position = hit.getBlockPos();
      Vec3 location = hit.getLocation();
      double relativeX = location.x - position.getX();
      double relativeY = location.y - position.getY();
      double relativeZ = location.z - position.getZ();

      return switch (hit.getDirection().getAxis()) {
         case X -> isOutsideFaceCenter(relativeY) || isOutsideFaceCenter(relativeZ);
         case Y -> isOutsideFaceCenter(relativeX) || isOutsideFaceCenter(relativeZ);
         case Z -> isOutsideFaceCenter(relativeX) || isOutsideFaceCenter(relativeY);
      };
   }

   private void cancelMisalignedPathSegment(BlockPos targetPosition) {
      try {
         IPathingBehavior pathing = this.getCurrentBaritone().getPathingBehavior();
         IPathExecutor executor = pathing.getCurrent();
         if (executor != null
            && executor.getPath() != null
            && executor.getPath().getDest().distSqr(targetPosition) > MISALIGNED_PATH_DESTINATION_DISTANCE_SQUARED
            && pathing instanceof PathingBehavior internalPathing) {
            sg.FlightDebugLog.log(
               this.getCurrentAccountName(),
               MISALIGNED_PATH_LOG_CATEGORY,
               "старый путь вёл в "
                  + executor.getPath().getDest().toShortString()
                  + ", а нужно в "
                  + targetPosition.toShortString()
                  + " — рублю сегмент, строю заново"
            );
            internalPathing.secretInternalSegmentCancel();
         }
      } catch (Throwable cancelFailure) {
      }
   }

   private boolean hasOnlineStaff() {
      try {
         if (mc.player == null || mc.player.connection == null) {
            return false;
         }

         List<sg.StaffConfigStore.Entry> staffEntries = sg.StaffConfigStore.getInstance().getEntries();
         if (staffEntries.isEmpty()) {
            return false;
         }

         for (PlayerInfo playerInfo : mc.player.connection.getListedOnlinePlayers()) {
            String playerName = playerInfo.getProfile().getName();

            for (sg.StaffConfigStore.Entry staffEntry : staffEntries) {
               if (playerName.equalsIgnoreCase(staffEntry.getName())) {
                  return true;
               }
            }
         }
      } catch (Throwable staffLookupFailure) {
      }

      return false;
   }

   private boolean hasNearbyMonsters() {
      return mc.level != null && mc.player != null
         ? !mc.level.getEntitiesOfClass(Monster.class, mc.player.getBoundingBox().inflate(NEARBY_MONSTER_RADIUS)).isEmpty()
         : false;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.synchronizeOwnerSnapshot();
      long startedNanos = System.nanoTime();

      try {
         this.tickAutomation(event);
      } finally {
         this.updateTimeNanos = this.updateTimeNanos + (System.nanoTime() - startedNanos);
         this.measuredTickCount++;
         this.logPerformance();
         this.logStateAndWorldChanges();
      }
   }

   private BlockHitResult getSettledBlockHit(BlockPos position) {
      if (!this.aimAtBlock(position)) {
         this.settledAimPosition = null;
         return null;
      } else {
         BlockPos previousTarget = this.settledAimPosition;
         this.settledAimPosition = position.immutable();
         if (!position.equals(previousTarget)) {
            return null;
         } else {
            BlockHitResult hit = this.aimedBlockHit;
            if (hit != null && hit.getBlockPos().equals(position)) {
               return this.isHitOutsideFaceCenter(hit) ? null : hit;
            } else {
               return null;
            }
         }
      }
   }

   private BlockHitResult getSettledFaceHit(BlockPos position, Direction face) {
      if (mc.player != null && mc.level != null) {
         Vec3 eyePosition = mc.player.getEyePosition(1.0F);
         Vec3 facePoint = Vec3.atCenterOf(position)
            .add(
               face.getStepX() * SETTLED_FACE_X_OFFSET,
               face.getStepY() * SETTLED_FACE_Y_OFFSET,
               face.getStepZ() * SETTLED_FACE_Z_OFFSET
            );
         this.lookAtPosition(facePoint);
         Vec3 delta = facePoint.subtract(eyePosition);
         double distance = delta.length();
         if (distance < MINIMUM_SETTLED_RAY_DISTANCE) {
            return null;
         } else {
            Vec3 rayEnd = eyePosition.add(
               delta.scale(mc.player.blockInteractionRange() / distance)
            );
            BlockHitResult hit = mc.level
               .clip(new ClipContext(eyePosition, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
            BlockPos previousTarget = this.settledAimPosition;
            this.settledAimPosition = position.immutable();
            if (hit.getType() != HitResult.Type.BLOCK
               || !hit.getBlockPos().equals(position)
               || hit.getDirection() != face) {
               return null;
            } else if (!position.equals(previousTarget)) {
               return null;
            } else {
               return this.isHitOutsideFaceCenter(hit) ? null : hit;
            }
         }
      } else {
         return null;
      }
   }

   public static boolean isManagedHotbarSlot(int slot) {
      return slot >= 0 && slot <= 5;
   }

   private void detectUnexpectedHubTransition() {
      if (this.expectedHubGuard && this.unexpectedHubGuardTimer.hasElapsedAtLeast(EXPECTED_HUB_GUARD_MILLIS)) {
         this.expectedHubGuard = false;
      }

      if (mc.level != null
         && BossHealthOverlay.isHub
         && mc.level.dimension() == Level.OVERWORLD
         && !this.hubCooldownActive
         && !this.unexpectedHub
         && !this.hubTransitionPlanned
         && !this.expectedHubGuard
         && !this.waitingAnarchyJoin
         && !this.hasAnarchyObjective()) {
         this.enterHubCooldown(UNEXPECTED_HUB_REASON, true);
      }
   }

   private void tickDebrisDeposit() {
      if (!(mc.player.containerMenu instanceof ChestMenu menu)) {
         this.depositStep = 0;
         this.saveChestClickTimer.setElapsed(DEPOSIT_MENU_INITIAL_CHEST_ELAPSED_MILLIS);
         this.activeState = XrayBaritone.State.SAVE_FIND_CHEST;
      } else if (this.depositClickTimer.hasElapsedAtLeast(this.depositClickDelayMillis)) {
         this.depositClickTimer.reset();
         this.depositClickDelayMillis = 110 + this.random.nextInt(150);
         int containerId = menu.containerId;
         if (this.depositStep == 1) {
            mc.gameMode.handleInventoryMouseClick(containerId, this.depositSourceSlot, 1, ClickType.PICKUP, mc.player);
            this.depositStep = 2;
         } else if (this.depositStep == 2) {
            int emptyDepositSlot = this.findEmptyChestSlot(menu);
            if (emptyDepositSlot == -1) {
               this.sendStatusNotification(DEPOSIT_CHEST_NO_SPACE_STATUS);
               this.returningAfterDeposit = false;
               this.depositStep = 0;
               this.activeState = XrayBaritone.State.SAVE_RETURN;
            } else {
               mc.gameMode.handleInventoryMouseClick(containerId, emptyDepositSlot, 0, ClickType.PICKUP, mc.player);
               this.depositStep = 0;
            }
         } else {
            ItemStack carriedStack = menu.getCarried();
            if (!carriedStack.isEmpty()) {
               int emptyCarriedSlot = this.findEmptyChestSlot(menu);
               if (emptyCarriedSlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(containerId, emptyCarriedSlot, 0, ClickType.PICKUP, mc.player);
               } else {
                  this.sendStatusNotification(DEPOSIT_CHEST_FILLED_STATUS);
                  this.returningAfterDeposit = false;
                  this.activeState = XrayBaritone.State.SAVE_RETURN;
               }
            } else {
               int sourceSlot = -1;

               for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
                  Slot slot = menu.slots.get(slotIndex);
                  if (slot.container == mc.player.getInventory()) {
                     ItemStack stack = slot.getItem();
                     if (stack.getItem() == Items.ANCIENT_DEBRIS && stack.getCount() >= 2) {
                        sourceSlot = slotIndex;
                        break;
                     }
                  }
               }

               if (sourceSlot == -1) {
                  this.returningAfterDeposit = false;
                  this.depositStep = 0;
                  this.activeState = XrayBaritone.State.SAVE_RETURN;
               } else if (this.findEmptyChestSlot(menu) == -1) {
                  this.sendStatusNotification(DEPOSIT_CARRIED_ITEM_NO_SPACE_STATUS);
                  this.returningAfterDeposit = false;
                  this.depositStep = 0;
                  this.activeState = XrayBaritone.State.SAVE_RETURN;
               } else {
                  mc.gameMode.handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
                  this.depositSourceSlot = sourceSlot;
                  this.depositStep = 1;
               }
            }
         }
      }
   }

   private boolean hasHotbarNetherrack() {
      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (mc.player.getInventory().getItem(hotbarSlot).getItem() == Items.NETHERRACK) {
            return true;
         }
      }

      return false;
   }

   private boolean selectHotbarSlotAndAwaitSync(int hotbarSlot) {
      if (mc.player == null || hotbarSlot < 0 || hotbarSlot > 8) {
         return false;
      }

      if (mc.player.getInventory().selected != hotbarSlot) {
         mc.player.getInventory().selected = hotbarSlot;

         try {
            this.getCurrentBaritone().getPlayerContext().playerController().syncHeldItem();
         } catch (Throwable syncFailure) {
         }

         this.heldItemReadyMillis = System.currentTimeMillis() + HOTBAR_SYNC_WAIT_MILLIS;
         sg.FlightDebugLog.log(
            this.getCurrentAccountName(),
            HOTBAR_SYNC_LOG_CATEGORY,
            "беру слот " + hotbarSlot + " (" + mc.player.getInventory().getItem(hotbarSlot).getItem() + "), жду синка 120мс"
         );
         return false;
      } else {
         return System.currentTimeMillis() >= this.heldItemReadyMillis;
      }
   }

   private void handleRtpServerMessage(String message) {
      this.synchronizeOwnerSnapshot();
      if (message.contains(RTP_CONFIRMATION_MESSAGE)) {
         this.sendSessionChatOrCommand(RTP_CONFIRMATION_COMMAND);
         this.chorusResetTimer.reset();
         this.stopPathingAndMining();
         this.activeState = XrayBaritone.State.CHORUS_RESET;
      }

      if (message.contains(RTP_INSUFFICIENT_FUNDS_MESSAGE)) {
         if (this.telegramSetting.getValue()) {
            this.sendStatusNotification(RTP_NO_FUNDS_STATUS);
         } else {
            ClientChat.send(RTP_NO_FUNDS_CHAT);
         }

         this.finishCurrentOwner();
         mc.player.connection.sendCommand(RTP_NO_FUNDS_HUB_COMMAND);
      }
   }

   private boolean hasFlightPermission() {
      return mc.player != null && (mc.player.getAbilities().mayfly || mc.player.isCreative() || mc.player.isSpectator());
   }

   private void tickFlightPathProgress() {
      IBaritone baritone = this.getCurrentBaritone();
      if (baritone != null && mc.player != null) {
         if (mc.level != null && mc.level.dimension() == Level.NETHER && !this.savingResources && !this.hubCooldownActive && !this.hubTransitionPlanned && !this.waitingAnarchyJoin) {
            long nowMillis = System.currentTimeMillis();

            boolean movementState = switch (this.activeState) {
               case WALK_FORWARD, MOVING_TO_POINT, GOTO_SAVE_POINT, SEARCH_DEBRIS, MINING_DEBRIS, BACK_TO_SAVED_POINT -> true;
               default -> false;
            };
            boolean miningActive = this.getCurrentBaritone().getMineProcess().isActive() && (mc.player.swinging || this.getCurrentBaritone().getPathingBehavior().isPathing());
            boolean progressExempt = this.landedOnDebris || this.rearrangingInventory || this.useItem != null || miningActive;
            if (movementState && !progressExempt) {
               Vec3 playerPosition = mc.player.position();
               Goal currentGoal = baritone.getCustomGoalProcess().getGoal();
               String goalText = currentGoal == null ? null : currentGoal.toString();
               if (goalText != null && !goalText.equals(this.pathProgressGoalText)) {
                  this.pathProgressGoalText = goalText;
                  this.bestGoalHeuristic = NEW_PATH_GOAL_HEURISTIC;
                  this.pathProgressPosition = playerPosition;
                  this.lastPathProgressMillis = nowMillis;
               }

               boolean madeProgress;
               if (currentGoal != null) {
                  BlockPos blockPosition = mc.player.blockPosition();
                  double goalHeuristic = currentGoal.heuristic(
                     blockPosition.getX(), blockPosition.getY(), blockPosition.getZ()
                  );
                  madeProgress = goalHeuristic < this.bestGoalHeuristic - 1.0;
                  if (madeProgress) {
                     this.bestGoalHeuristic = goalHeuristic;
                  }
               } else {
                  madeProgress = this.pathProgressPosition == null || playerPosition.distanceTo(this.pathProgressPosition) > PATH_PROGRESS_MINIMUM_MOVEMENT;
               }

               if (madeProgress || this.pathProgressPosition == null) {
                  this.pathProgressPosition = playerPosition;
                  this.lastPathProgressMillis = nowMillis;
               } else if (this.lastPathProgressMillis != 0L && nowMillis - this.lastPathProgressMillis > PATH_PROGRESS_TIMEOUT_MILLIS && nowMillis > this.relaxedFlightUntilMillis) {
                  boolean movedWithoutProgress = playerPosition.distanceTo(this.pathProgressPosition) > CIRCLING_PATH_MINIMUM_MOVEMENT;
                  this.relaxedFlightUntilMillis = nowMillis + RELAXED_FLIGHT_DURATION_MILLIS;
                  this.pathProgressPosition = playerPosition;
                  this.lastPathProgressMillis = nowMillis;
                  this.bestGoalHeuristic = STUCK_PATH_GOAL_HEURISTIC;
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     STUCK_FLIGHT_LOG_CATEGORY,
                     (movedWithoutProgress ? CIRCLING_PATH_DESCRIPTION : STATIONARY_PATH_DESCRIPTION) + " в стадии " + this.activeState + " — облёта нет, копаю напрямик (20с)"
                  );
                  this.logTrace(DIRECT_FLIGHT_DIGGING_TRACE);
                  this.stopPathingAndMining();
                  if (goalText != null && goalText.equals(this.lastStuckGoalText)) {
                     this.emergencyRiseUntilMillis = nowMillis + EMERGENCY_RISE_DURATION_MILLIS;
                     sg.FlightDebugLog.log(this.getCurrentAccountName(), EMERGENCY_RISE_LOG_CATEGORY, REPEATED_STUCK_GOAL_DESCRIPTION);
                  }

                  this.lastStuckGoalText = goalText;
               }
            } else {
               this.pathProgressPosition = null;
               this.lastPathProgressMillis = 0L;
               this.pathProgressGoalText = null;
               this.bestGoalHeuristic = CLEARED_PATH_GOAL_HEURISTIC;
            }

            if (baritone instanceof Baritone flightBaritone) {
               flightBaritone.setCreativeFlyRelaxed(nowMillis < this.relaxedFlightUntilMillis);
            }
         } else {
            this.pathProgressPosition = null;
            this.lastPathProgressMillis = 0L;
            this.relaxedFlightUntilMillis = 0L;
         }
      }
   }

   private int countInventoryDebris() {
      int count = 0;

      for (int inventoryIndex = 0; inventoryIndex < 36; inventoryIndex++) {
         ItemStack stack = mc.player.getInventory().getItem(inventoryIndex);
         if (stack.getItem() == Items.ANCIENT_DEBRIS) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private boolean isLavaAt(BlockPos position) {
      return mc.level != null && mc.level.getFluidState(position).is(FluidTags.LAVA);
   }

   private void updateNavigationTimeouts() {
      boolean flightNavigation = this.isFlightNavigationSelected();
      if (this.configuredFlightTimeouts == null || this.configuredFlightTimeouts != flightNavigation) {
         this.configuredFlightTimeouts = flightNavigation;
         Settings settings = Baritone.settings();
         if (flightNavigation) {
            settings.primaryTimeoutMS.value = FLIGHT_PRIMARY_PATH_TIMEOUT_MILLIS;
            settings.failureTimeoutMS.value = FLIGHT_PATH_FAILURE_TIMEOUT_MILLIS;
            settings.planAheadPrimaryTimeoutMS.value = FLIGHT_PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS;
            settings.planAheadFailureTimeoutMS.value = FLIGHT_PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS;
         } else {
            settings.primaryTimeoutMS.value = WALK_PRIMARY_PATH_TIMEOUT_MILLIS;
            settings.failureTimeoutMS.value = WALK_PATH_FAILURE_TIMEOUT_MILLIS;
            settings.planAheadPrimaryTimeoutMS.value = WALK_PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS;
            settings.planAheadFailureTimeoutMS.value = WALK_PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS;
         }

         sg.FlightDebugLog.log(this.getCurrentAccountName(), NAVIGATION_TIMEOUT_LOG_CATEGORY, "таймауты патфайндера: " + (flightNavigation ? FLIGHT_TIMEOUT_DESCRIPTION : WALK_TIMEOUT_DESCRIPTION));
      }
   }

   private boolean isAnarchyVisibleCached() {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastAnarchyCheckMillis < ANARCHY_VISIBILITY_CACHE_MILLIS) {
         return this.anarchyVisible;
      }

      this.lastAnarchyCheckMillis = nowMillis;
      boolean previouslyVisible = this.anarchyVisible;
      boolean currentlyVisible = this.isAnarchyVisible();
      if (currentlyVisible && !previouslyVisible) {
         this.anarchyReadyMillis = nowMillis + ANARCHY_READY_BASE_DELAY_MILLIS + this.random.nextInt(900);
         sg.FlightDebugLog.log(this.getCurrentAccountName(), ANARCHY_READY_LOG_CATEGORY, "вижу анархию — жду прогрузки " + (this.anarchyReadyMillis - nowMillis) + "мс перед проверками");
      }

      this.anarchyVisible = currentlyVisible;
      return currentlyVisible;
   }

   private boolean validateAutomationRequirements() {
      String accountName = this.getCurrentAccountName();
      if (!ClientWorldUtils.isFunTimeServer()) {
         ClientChat.send("§c[Xray] " + accountName + ": работает только на FunTime");
         return false;
      }

      if (!XrayBypass.INSTANCE.get().isEnabled()) {
         ClientChat.send(XRAY_BYPASS_REQUIREMENT_WARNING);
         return false;
      }

      if (!this.isFlightNavigationSelected() && !this.xrayMiningEnvironment.hasChorusFruit()) {
         ClientChat.send("§c[Xray] " + accountName + ": нет хоруса в инвентаре");
         return false;
      }

      if (!this.isFlightNavigationSelected()) {
         this.updateBalanceFromSidebar();
         if (this.currentBalance < MINIMUM_STARTUP_BALANCE) {
            ClientChat.send("§c[Xray] " + accountName + ": баланс должен быть больше 250к (сейчас " + this.currentBalance + ")");
            return false;
         }
      }

      return true;
   }

   private boolean tickDebrisLanding(BlockPos position) {
      if (this.isFlightNavigationSelected() && position != null && mc.player != null) {
         boolean airMiningFallback = this.landingProgressMillis == AIR_MINING_LANDING_SENTINEL && position.equals(this.landingDebrisPosition);
         if (mc.level.getBlockState(position.above()).getBlock() == Blocks.BEDROCK) {
            sg.FlightDebugLog.log(this.getCurrentAccountName(), BEDROCK_TARGET_LOG_CATEGORY, "над " + position.toShortString() + " бедрок — сверху не подобраться, в блеклист");
            this.logTrace(BEDROCK_TARGET_BLACKLIST_TRACE);
            this.debrisTargets.remove(position);
            XrayBypass.suppressMinedOre(position);
            XrayBypass.getOreBoxes().remove(position);
            this.debrisFailureCounts.remove(position);
            if (position.equals(this.debrisTarget)) {
               this.debrisTarget = null;
            }

            return false;
         } else if (this.landedOnDebris && position.equals(this.landingDebrisPosition)) {
            if (mc.player.isInWall()) {
               this.detachFromDebris("засыпало на обломке, голова в " + mc.level.getBlockState(BlockPos.containing(mc.player.getEyePosition())).getBlock());
               return false;
            }

            if (mc.level.getBlockState(position).getBlock() != Blocks.ANCIENT_DEBRIS) {
               this.debrisTargets.remove(position);
               XrayBypass.getOreBoxes().remove(position);
               this.debrisFailureCounts.remove(position);
               if (position.equals(this.debrisTarget)) {
                  this.debrisTarget = null;
               }

               long nowMillis = System.currentTimeMillis();
               if (position.equals(this.lastMinedDebris) && nowMillis - this.lastMinedDebrisMillis < REPEATED_DEBRIS_WINDOW_MILLIS) {
                  XrayBypass.suppressOre(position, REPEATED_DEBRIS_BLACKLIST_MILLIS);
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     REPEATED_DEBRIS_LOG_CATEGORY,
                     "обломок "
                        + position.toShortString()
                        + " выкопан повторно за "
                        + (nowMillis - this.lastMinedDebrisMillis)
                        + "мс — сервер его возвращает, баню на 30с"
                  );
               }

               this.lastMinedDebris = position;
               this.lastMinedDebrisMillis = nowMillis;
               this.detachFromDebris("обломок " + position.toShortString() + " выкопан");
               return false;
            } else {
               if (this.isStandingOnDebris(position)) {
                  sg.FlightDebugLog.logRateLimited(
                     LANDING_SUCCESS_LOG_KEY,
                     LANDING_SUCCESS_LOG_INTERVAL_MILLIS,
                     this.getCurrentAccountName(),
                     LANDING_SUCCESS_LOG_CATEGORY,
                     "копаю " + position.toShortString() + " y=" + formatDistance(mc.player.getY()) + " подНогами=" + this.getBlockBelowPlayer()
                  );
                  return true;
               }

               if (this.getCurrentBaritone().getMineProcess().isActive()) {
                  long idleNowMillis = System.currentTimeMillis();
                  if (mc.player.swinging || this.lastDebrisSwingMillis == 0L) {
                     this.lastDebrisSwingMillis = idleNowMillis;
                  }

                  if (idleNowMillis - this.lastDebrisSwingMillis > DEBRIS_SWING_IDLE_TIMEOUT_MILLIS) {
                     this.detachFromDebris("добыча стоит: рука не машет " + (idleNowMillis - this.lastDebrisSwingMillis) + "мс — захожу заново");
                     return false;
                  }

                  if (mc.player.isInLava()) {
                     double lavaDeltaX = position.getX() + LAVA_HOLD_TARGET_X_CENTER - mc.player.getX();
                     double lavaDeltaZ = position.getZ() + LAVA_HOLD_TARGET_Z_CENTER - mc.player.getZ();
                     double lavaHorizontalDistance = Math.sqrt(
                        lavaDeltaX * lavaDeltaX + lavaDeltaZ * lavaDeltaZ
                     );
                     if (lavaHorizontalDistance > LAVA_HOLD_CORRECTION_DISTANCE) {
                        Vec3 lavaVelocity = mc.player.getDeltaMovement();
                        double lavaCorrectionSpeed = Math.min(MAXIMUM_LAVA_HOLD_SPEED, lavaHorizontalDistance * LAVA_HOLD_SPEED_SCALE);
                        mc.player
                           .setDeltaMovement(
                              lavaDeltaX / lavaHorizontalDistance * lavaCorrectionSpeed,
                              lavaVelocity.y,
                              lavaDeltaZ / lavaHorizontalDistance * lavaCorrectionSpeed
                           );
                        sg.FlightDebugLog.logRateLimited(
                           LAVA_HOLD_LOG_KEY, LAVA_HOLD_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), LAVA_HOLD_LOG_CATEGORY, "лава тащит — держусь за обломок (снос=" + formatDistance(lavaHorizontalDistance) + ")"
                        );
                     }
                  }

                  double targetDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(position)));
                  if (targetDistance > MINING_LEAD_DISTANCE) {
                     this.detachFromDebris("унесло от обломка на " + formatDistance(targetDistance) + " при активной добыче");
                     return false;
                  } else {
                     sg.FlightDebugLog.logRateLimited(
                        MINING_LEAD_LOG_KEY,
                        MINING_LEAD_LOG_INTERVAL_MILLIS,
                        this.getCurrentAccountName(),
                        MINING_LEAD_LOG_CATEGORY,
                        "копает баритон, стою где ему удобно (подНогами=" + this.getBlockBelowPlayer() + " дист=" + formatDistance(targetDistance) + ")"
                     );
                     return true;
                  }
               } else if (mc.player.isInLava()) {
                  double lavaTargetDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(position)));
                  if (lavaTargetDistance <= MAXIMUM_LAVA_DEBRIS_DISTANCE) {
                     sg.FlightDebugLog.logRateLimited(
                        LAVA_DRIFT_LOG_KEY,
                        LAVA_DRIFT_LOG_INTERVAL_MILLIS,
                        this.getCurrentAccountName(),
                        LAVA_DRIFT_LOG_CATEGORY,
                        "лавой сносит, но цель в досягаемости (" + formatDistance(lavaTargetDistance) + ") — копаю дальше"
                     );
                     return true;
                  } else {
                     this.detachFromDebris("снесло лавой на " + formatDistance(lavaTargetDistance) + " блока");
                     return false;
                  }
               } else if (System.currentTimeMillis() - this.landingProgressMillis > LANDED_SETTLE_GRACE_MILLIS) {
                  this.detachFromDebris("сел мимо обломка, под ногами " + this.getBlockBelowPlayer());
                  return false;
               } else {
                  sg.FlightDebugLog.logRateLimited(
                     LANDING_SETTLE_LOG_KEY,
                     LANDING_SETTLE_LOG_INTERVAL_MILLIS,
                     this.getCurrentAccountName(),
                     LANDING_SETTLE_LOG_CATEGORY,
                     "приземляюсь на " + position.toShortString() + " подНогами=" + this.getBlockBelowPlayer() + " y=" + formatDistance(mc.player.getY())
                  );
                  return false;
               }
            }
         } else {
            if (this.landedOnDebris) {
               this.detachFromDebris("цель сменилась на " + position.toShortString());
               return false;
            }

            if (!position.equals(this.landingDebrisPosition)) {
               this.landingDebrisPosition = position;
               this.landingProgressMillis = System.currentTimeMillis();
               this.landedOnDebris = false;
               this.manualLandingStartedMillis = 0L;
               this.bestLandingDistance = NEW_TARGET_INITIAL_LANDING_DISTANCE;
               long newTargetNowMillis = System.currentTimeMillis();
               if (newTargetNowMillis - this.lastLandingMineCancelMillis > LANDING_MINE_CANCEL_INTERVAL_MILLIS) {
                  this.lastLandingMineCancelMillis = newTargetNowMillis;
                  this.cancelMining();
               }

               sg.FlightDebugLog.log(this.getCurrentAccountName(), NEW_LANDING_TARGET_LOG_CATEGORY, "новая цель " + position.toShortString() + ", захожу на посадку сверху");
            }

            BlockPos landingPosition = position.above();
            if (this.getCurrentBaritone() instanceof Baritone brakeBaritone) {
               brakeBaritone.setCreativeFlyBrake(landingPosition);
            }

            double landingDeltaX = landingPosition.getX() + LANDING_TARGET_X_CENTER - mc.player.getX();
            double landingDeltaZ = landingPosition.getZ() + LANDING_TARGET_Z_CENTER - mc.player.getZ();
            double landingHorizontalDistance = Math.sqrt(
               landingDeltaX * landingDeltaX + landingDeltaZ * landingDeltaZ
            );
            double landingDeltaY = mc.player.getY() - landingPosition.getY();
            boolean inLandingBlock = mc.player.blockPosition().equals(landingPosition);
            boolean alignedAboveDebris = inLandingBlock
               && Math.abs(landingDeltaX) < LANDING_X_ALIGNMENT_TOLERANCE
               && Math.abs(landingDeltaZ) < LANDING_Z_ALIGNMENT_TOLERANCE
               && mc.level.getBlockState(position).getBlock() == Blocks.ANCIENT_DEBRIS;
            if (alignedAboveDebris && landingDeltaY >= MINIMUM_LANDING_Y_OFFSET && landingDeltaY <= MAXIMUM_LANDING_Y_OFFSET) {
               mc.player.setDeltaMovement(0.0, 0.0, 0.0);
               mc.player.fallDistance = 0.0F;
               if ((this.isLavaAt(landingPosition) || this.isLavaAt(position)) && !mc.player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                  this.landingProgressMillis = UNSAFE_LAVA_LANDING_SENTINEL;
                  sg.FlightDebugLog.log(this.getCurrentAccountName(), UNSAFE_LAVA_LANDING_LOG_CATEGORY, "обломок " + position.toShortString() + " в лаве, а огнестойки нет — не лезу");
                  return true;
               }

               this.landedOnDebris = true;
               this.lastDebrisSwingMillis = 0L;
               this.firstMiningSwingMillis = 0L;
               this.landingProgressMillis = System.currentTimeMillis();
               this.landingGoalPosition = null;
               if (this.getCurrentBaritone() instanceof Baritone unbrakeBaritone) {
                  unbrakeBaritone.setCreativeFlyBrake(null);
               }

               this.stopPathingAndMining();
               this.disableFlight();
               sg.FlightDebugLog.log(
                  this.getCurrentAccountName(),
                  LANDED_DEBRIS_LOG_CATEGORY,
                  "остановился над "
                     + position.toShortString()
                     + " (гориз="
                     + formatDistance(landingHorizontalDistance)
                     + " dy="
                     + formatDistance(landingDeltaY)
                     + ") — полёт выключен, сажусь"
               );
               this.logTrace("fly: посадка на обломок " + position.toShortString());
               return false;
            } else {
               if (airMiningFallback) {
                  return true;
               }

               double landingDistance = landingHorizontalDistance + Math.abs(landingDeltaY);
               if (landingDistance < this.bestLandingDistance - LANDING_PROGRESS_DISTANCE_DELTA) {
                  this.bestLandingDistance = landingDistance;
                  this.landingProgressMillis = System.currentTimeMillis();
               }

               if (this.landingProgressMillis > 0L && System.currentTimeMillis() - this.landingProgressMillis > LANDING_PROGRESS_TIMEOUT_MILLIS) {
                  this.landingProgressMillis = FAILED_LANDING_SENTINEL;
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     FAILED_LANDING_LOG_CATEGORY,
                     "не смог сесть на "
                        + position.toShortString()
                        + " за 8с (гориз="
                        + formatDistance(landingHorizontalDistance)
                        + " dy="
                        + formatDistance(landingDeltaY)
                        + ") — копаю с воздуха"
                  );
                  this.logTrace(AIR_MINING_FALLBACK_TRACE);
                  return true;
               }

               boolean clearLandingSpace = this.isCollisionEmpty(landingPosition) && this.isCollisionEmpty(landingPosition.above());
               boolean closeEnough = landingHorizontalDistance < MANUAL_LANDING_HORIZONTAL_RANGE && Math.abs(landingDeltaY) < MANUAL_LANDING_VERTICAL_RANGE;
               boolean allowManualLanding = inLandingBlock || this.manualLandingStartedMillis == 0L || System.currentTimeMillis() - this.manualLandingStartedMillis < MANUAL_LANDING_WINDOW_MILLIS;
               if (closeEnough && clearLandingSpace && allowManualLanding && mc.player.getAbilities().flying) {
                  if (this.manualLandingStartedMillis == 0L) {
                     this.manualLandingStartedMillis = System.currentTimeMillis();
                  }

                  if (this.getCurrentBaritone().getCustomGoalProcess().isActive() || this.getCurrentBaritone().getPathingBehavior().isPathing()) {
                     this.stopPathingAndMining();
                  }

                  double manualDeltaX = landingPosition.getX() + MANUAL_LANDING_TARGET_X_CENTER - mc.player.getX();
                  double manualDeltaY = landingPosition.getY() + MANUAL_LANDING_TARGET_Y_OFFSET - mc.player.getY();
                  double manualDeltaZ = landingPosition.getZ() + MANUAL_LANDING_TARGET_Z_CENTER - mc.player.getZ();
                  double manualDistance = Math.sqrt(
                     manualDeltaX * manualDeltaX
                        + manualDeltaY * manualDeltaY
                        + manualDeltaZ * manualDeltaZ
                  );
                  if (manualDistance > MINIMUM_MANUAL_LANDING_DISTANCE) {
                     double manualScale = Math.min(MAXIMUM_MANUAL_LANDING_SPEED, manualDistance) / manualDistance;
                     mc.player
                        .setDeltaMovement(
                           manualDeltaX * manualScale,
                           manualDeltaY * manualScale,
                           manualDeltaZ * manualScale
                        );
                     mc.player.fallDistance = 0.0F;
                  }

                  this.lastManualLandingMillis = System.currentTimeMillis();
                  sg.FlightDebugLog.logRateLimited(
                     NEAR_LANDING_LOG_KEY,
                     NEAR_LANDING_LOG_INTERVAL_MILLIS,
                     this.getCurrentAccountName(),
                     NEAR_LANDING_LOG_CATEGORY,
                     "довожу вручную к "
                        + landingPosition.toShortString()
                        + " гориз="
                        + formatDistance(landingHorizontalDistance)
                        + " dy="
                        + formatDistance(landingDeltaY)
                        + " ост="
                        + formatDistance(manualDistance)
                  );
                  return false;
               } else {
                  if (landingPosition.equals(this.landingGoalPosition) && this.getCurrentBaritone().getCustomGoalProcess().isActive()) {
                     sg.FlightDebugLog.logRateLimited(
                        LANDING_APPROACH_LOG_KEY,
                        LANDING_APPROACH_LOG_INTERVAL_MILLIS,
                        this.getCurrentAccountName(),
                        LANDING_APPROACH_LOG_CATEGORY,
                        "подлёт к "
                           + landingPosition.toShortString()
                           + " гориз="
                           + formatDistance(landingHorizontalDistance)
                           + " dy="
                           + formatDistance(landingDeltaY)
                     );
                  } else {
                     this.cancelMisalignedPathSegment(landingPosition);
                     this.landingGoalPosition = landingPosition;
                     this.setGoalAndPath(landingPosition.getX(), landingPosition.getY(), landingPosition.getZ());
                     sg.FlightDebugLog.log(
                        this.getCurrentAccountName(),
                        LANDING_SPACE_LOG_CATEGORY,
                        "цель посадки "
                           + landingPosition.toShortString()
                           + " гориз="
                           + formatDistance(landingHorizontalDistance)
                           + " dy="
                           + formatDistance(landingDeltaY)
                     );
                  }

                  return false;
               }
            }
         }
      } else {
         return true;
      }
   }

   private long getLastBrokenBlockTimeMillis() {
      try {
         IBaritone baritone = BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
         if (baritone != null
            && baritone.getInputOverrideHandler() instanceof InputOverrideHandler inputOverride) {
            return inputOverride.getBlockBreakHelper().lastBrokenAt();
         }
      } catch (Throwable lookupFailure) {
      }

      return 0L;
   }

   private boolean shouldWalkNearWorkPoint() {
      if (this.hasFluidAtOrBelowPlayer()) {
         this.walkingNearWorkPoint = false;
         return false;
      }

      if (this.activeState != XrayBaritone.State.PLACE_TNT && this.activeState != XrayBaritone.State.ACTIVE_TNT) {
         BlockPos workPoint = switch (this.activeState) {
            case MOVING_TO_POINT, FIND_TNT_POINT -> this.workPoint;
            case BACK_TO_SAVED_POINT -> this.savedResumePosition;
            default -> null;
         };
         if (workPoint != null && mc.player != null) {
            double deltaX = workPoint.getX() + NEAR_WORK_POINT_X_CENTER - mc.player.getX();
            double deltaZ = workPoint.getZ() + NEAR_WORK_POINT_Z_CENTER - mc.player.getZ();
            double horizontalDistance = Math.sqrt(
               deltaX * deltaX + deltaZ * deltaZ
            );
            double verticalDistance = Math.abs(workPoint.getY() + 1 - mc.player.getY());
            long nowMillis = System.currentTimeMillis();
            boolean supported = mc.player.onGround() || this.hasSupportBelowPlayer();
            if (supported) {
               this.unsupportedNearWorkSinceMillis = 0L;
            } else if (this.unsupportedNearWorkSinceMillis == 0L) {
               this.unsupportedNearWorkSinceMillis = nowMillis;
            }

            if (this.getPickaxeEfficiency() >= 8) {
               this.walkingNearWorkPoint = false;
               return false;
            }

            boolean shouldWalk;
            if (this.walkingNearWorkPoint) {
               boolean tooFar = horizontalDistance >= WALK_MODE_EXIT_HORIZONTAL_DISTANCE || verticalDistance > WALK_MODE_EXIT_VERTICAL_DISTANCE;
               boolean unsupportedTooLong = this.unsupportedNearWorkSinceMillis != 0L && nowMillis - this.unsupportedNearWorkSinceMillis > WALK_MODE_UNSUPPORTED_GRACE_MILLIS;
               shouldWalk = !tooFar && !unsupportedTooLong && this.isPathObstructed();
            } else {
               shouldWalk = horizontalDistance < WALK_MODE_ENTER_HORIZONTAL_DISTANCE
                  && verticalDistance <= WALK_MODE_ENTER_VERTICAL_DISTANCE
                  && supported
                  && this.isPathObstructed();
            }

            if (shouldWalk != this.walkingNearWorkPoint && (!shouldWalk || nowMillis - this.lastWalkingModeChangeMillis >= WALK_MODE_CHANGE_MINIMUM_INTERVAL_MILLIS)) {
               this.walkingNearWorkPoint = shouldWalk;
               this.lastWalkingModeChangeMillis = nowMillis;
               sg.FlightDebugLog.log(
                  this.getCurrentAccountName(),
                  WALK_MODE_CHANGE_LOG_CATEGORY,
                  (shouldWalk ? WALK_MODE_ENTER_DESCRIPTION : FLIGHT_MODE_RETURN_DESCRIPTION)
                     + " у площадки: гориз="
                     + formatDistance(horizontalDistance)
                     + " dy="
                     + formatDistance(verticalDistance)
                     + " опора="
                     + supported
               );
            }

            return this.walkingNearWorkPoint;
         } else {
            this.walkingNearWorkPoint = false;
            return false;
         }
      } else {
         return true;
      }
   }

   private IBaritone getCurrentBaritone() {
      IBaritone baritone = mc.player == null ? null : BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
      return baritone != null ? baritone : BaritoneAPI.getProvider().getPrimaryBaritone();
   }

   private boolean isDepositingResources() {
      return switch (this.activeState) {
         case SAVE_WAIT_ANARCHY, SAVE_FIND_CHEST, SAVE_DEPOSIT -> true;
         default -> false;
      };
   }

   private BlockPos findNearestChest(int radius) {
      if (mc.level != null && mc.player != null) {
         BlockPos playerPosition = mc.player.blockPosition();
         BlockPos nearestPosition = null;
         double nearestDistanceSquared = INITIAL_NEAREST_CHEST_DISTANCE_SQUARED;

         for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetY = -radius; offsetY <= radius; offsetY++) {
               for (int offsetZ = -radius;
                  offsetZ <= radius;
                  offsetZ++
               ) {
                  BlockPos position = playerPosition.offset(
                     offsetX, offsetY, offsetZ
                  );
                  Block block = mc.level.getBlockState(position).getBlock();
                  if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
                     double distanceSquared = playerPosition.distSqr(position);
                     if (distanceSquared < nearestDistanceSquared) {
                        nearestDistanceSquared = distanceSquared;
                        nearestPosition = position;
                     }
                  }
               }
            }
         }

         return nearestPosition;
      } else {
         return null;
      }
   }

   private boolean canLookAroundWhileApproaching(double distanceSquared) {
      if (this.isFlightNavigationSelected() || mc.player == null || mc.level == null) {
         return false;
      }

      if (mc.player.onGround() && !mc.player.isInLava() && !mc.player.isInWater()) {
         if (mc.player.getHealth() < IDLE_LOOK_MINIMUM_HEALTH || this.useItem != null || this.rearrangingInventory || this.savingResources) {
            return false;
         }

         if (distanceSquared < IDLE_LOOK_MINIMUM_TARGET_DISTANCE_SQUARED) {
            return false;
         }

         Vec3 velocity = mc.player.getDeltaMovement();
         if (velocity.x * velocity.x + velocity.z * velocity.z < IDLE_LOOK_MINIMUM_HORIZONTAL_SPEED_SQUARED) {
            return false;
         }

         if (!mc.level.getEntitiesOfClass(Monster.class, mc.player.getBoundingBox().inflate(IDLE_LOOK_MONSTER_RADIUS)).isEmpty()) {
            return false;
         }

         String friendName = this.xrayMiningEnvironment.findOtherPlayerName();
         return friendName == null || friendName.isEmpty();
      } else {
         return false;
      }
   }

   private void syncFlightAbility() {
      if (mc.player != null) {
         if (!this.localFlightPermission) {
            boolean flying = mc.player.getAbilities().flying;
            long nowMillis = System.currentTimeMillis();
            if (flying != this.lastSentFlying) {
               if (nowMillis - this.lastFlightAbilityPacketMillis >= FLIGHT_ABILITY_PACKET_INTERVAL_MILLIS) {
                  this.lastSentFlying = flying;
                  this.lastFlightAbilityPacketMillis = nowMillis;
                  mc.player.onUpdateAbilities();
                  sg.FlightDebugLog.log(this.getCurrentAccountName(), FLIGHT_ABILITY_LOG_CATEGORY, "пакет способностей: flying=" + flying);
               }
            }
         }
      }
   }

   boolean hasAnarchyObjective() {
      if (mc.level == null) {
         return false;
      }

      for (Objective objective : mc.level.getScoreboard().getObjectives()) {
         String displayName = objective.getDisplayName().getString();
         if (displayName.contains(ANARCHY_OBJECTIVE_MARKER)) {
            return true;
         }
      }

      return false;
   }

   private void setSessionItemUse(boolean usingItem) {
      if (BotSessionManager.getInstance().isContextSwapped()) {
         if (usingItem) {
            this.setUsingItem(true, this.getItemUseHand());
         }
      } else {
         this.setUsingMainHandItem(usingItem);
      }
   }

   private boolean hasFluidAtOrBelowPlayer() {
      if (mc.player != null && mc.level != null) {
         BlockPos playerPosition = mc.player.blockPosition();
         return !mc.level.getFluidState(playerPosition).isEmpty() ? true : !mc.level.getFluidState(playerPosition.below()).isEmpty();
      } else {
         return false;
      }
   }

   boolean isFoodItem(Item item) {
      return new ItemStack(item).has(DataComponents.FOOD);
   }

   private void saveOwnerSnapshot(XrayBaritone.Snapshot snapshot) {
      snapshot.activeState = this.activeState;
      snapshot.resumeState = this.resumeState;
      snapshot.stateAfterHub = this.stateAfterHub;
      snapshot.workPoint = this.workPoint;
      snapshot.tntPosition = this.tntPosition;
      snapshot.retreatPoint = this.retreatPoint;
      snapshot.savedResumePosition = this.savedResumePosition;
      snapshot.lastProgressPosition = this.lastProgressPosition;
      snapshot.debrisTarget = this.debrisTarget;
      snapshot.visitedWorkPoints = this.visitedWorkPoints;
      snapshot.xrayMiningEnvironment = this.xrayMiningEnvironment;
      snapshot.debrisTargets = this.debrisTargets;
      snapshot.explosionTimer = this.explosionTimer;
      snapshot.Б4 = this.ЬЦ;
      snapshot.debrisSearchTimer = this.debrisSearchTimer;
      snapshot.hubWaitTimer = this.hubWaitTimer;
      snapshot.anarchyJoinTimer = this.anarchyJoinTimer;
      snapshot.unexpectedHubGuardTimer = this.unexpectedHubGuardTimer;
      snapshot.movementStuckTimer = this.movementStuckTimer;
      snapshot.rtpWaitTimer = this.rtpWaitTimer;
      snapshot.lavaMovementTimer = this.lavaMovementTimer;
      snapshot.foreignTntCooldownTimer = this.foreignTntCooldownTimer;
      snapshot.hubCommandRetryTimer = this.hubCommandRetryTimer;
      snapshot.hubCooldownTimer = this.hubCooldownTimer;
      snapshot.debrisRecoveryWaitTimer = this.debrisRecoveryWaitTimer;
      snapshot.inventoryActionTimer = this.inventoryActionTimer;
      snapshot.saveAnarchyWaitTimer = this.saveAnarchyWaitTimer;
      snapshot.saveChestClickTimer = this.saveChestClickTimer;
      snapshot.depositClickTimer = this.depositClickTimer;
      snapshot.saveReturnWaitTimer = this.saveReturnWaitTimer;
      snapshot.chorusResultTimer = this.chorusResultTimer;
      snapshot.mendingTimer = this.mendingTimer;
      snapshot.forwardWalkTimer = this.forwardWalkTimer;
      snapshot.forwardWalkTarget = this.forwardWalkTarget;
      snapshot.forwardWalkAttempts = this.forwardWalkAttempts;
      snapshot.resumeStateSaved = this.resumeStateSaved;
      snapshot.waitingRtp = this.waitingRtp;
      snapshot.waitingForeignTnt = this.waitingForeignTnt;
      snapshot.emptyStaffWarningShown = this.emptyStaffWarningShown;
      snapshot.wasPathingBeforeForeignTnt = this.wasPathingBeforeForeignTnt;
      snapshot.unexpectedHub = this.unexpectedHub;
      snapshot.expectedHubGuard = this.expectedHubGuard;
      snapshot.hubTransitionPlanned = this.hubTransitionPlanned;
      snapshot.waitingAnarchyJoin = this.waitingAnarchyJoin;
      snapshot.friendWarningShown = this.friendWarningShown;
      snapshot.staffWarningShown = this.staffWarningShown;
      snapshot.hubCooldownActive = this.hubCooldownActive;
      snapshot.debrisRecoveryWait = this.debrisRecoveryWait;
      snapshot.rearrangingInventory = this.rearrangingInventory;
      snapshot.friendDetected = this.friendDetected;
      snapshot.staffDetected = this.staffDetected;
      snapshot.pendingHubRetry = this.pendingHubRetry;
      snapshot.savingResources = this.savingResources;
      snapshot.leftForSaveAnarchy = this.leftForSaveAnarchy;
      snapshot.returningAfterDeposit = this.returningAfterDeposit;
      snapshot.leftSaveAnarchy = this.leftSaveAnarchy;
      snapshot.saveChestPosition = this.saveChestPosition;
      snapshot.anarchyTransitionStartPosition = this.anarchyTransitionStartPosition;
      snapshot.lastAnarchyArrivalPosition = this.lastAnarchyArrivalPosition;
      snapshot.anarchyTransitionStartDimension = this.anarchyTransitionStartDimension;
      snapshot.saveReturnAnarchyDigits = this.saveReturnAnarchyDigits;
      snapshot.debrisCountBeforeDeposit = this.debrisCountBeforeDeposit;
      snapshot.chestOpenAttempts = this.chestOpenAttempts;
      snapshot.currentAnarchyDigits = this.currentAnarchyDigits;
      snapshot.hubReturnAnarchyDigits = this.hubReturnAnarchyDigits;
      snapshot.hubCommandAttempts = this.hubCommandAttempts;
      snapshot.hubCommandAttemptLimit = this.hubCommandAttemptLimit;
      snapshot.currentBalance = this.currentBalance;
      snapshot.chorusResultStartPosition = this.chorusResultStartPosition;
      snapshot.itemUseStartPosition = this.itemUseStartPosition;
      snapshot.useItem = this.useItem;
      snapshot.itemUseStartedMillis = this.itemUseStartedMillis;
      snapshot.itemUseDeadlineMillis = this.itemUseDeadlineMillis;
      snapshot.correctItemSeen = this.correctItemSeen;
      snapshot.itemUseWasActive = this.itemUseWasActive;
      snapshot.itemUseHotbarSlot = this.itemUseHotbarSlot;
      snapshot.mendingJitterMillis = this.mendingJitterMillis;
      snapshot.lavaProgressPosition = this.lavaProgressPosition;
      snapshot.chorusAttempts = this.chorusAttempts;
      snapshot.requirementsPassed = this.requirementsPassed;
      snapshot.lastRequirementCheckMillis = this.lastRequirementCheckMillis;
      snapshot.updateTimeNanos = this.updateTimeNanos;
      snapshot.workPointSearchTimeNanos = this.workPointSearchTimeNanos;
      snapshot.lastPerformanceLogMillis = this.lastPerformanceLogMillis;
      snapshot.measuredTickCount = this.measuredTickCount;
      snapshot.automationRunning = this.automationRunning;
      snapshot.completionActionPending = this.completionActionPending;
      snapshot.fullyImmersedSinceMillis = this.fullyImmersedSinceMillis;
      snapshot.chorusResetTimer = this.chorusResetTimer;
      snapshot.workPointSearchTimer = this.workPointSearchTimer;
      snapshot.workPointDistanceCheckTimer = this.workPointDistanceCheckTimer;
      snapshot.survivalCheckDelayTimer = this.survivalCheckDelayTimer;
      snapshot.netherrackWarningTimer = this.netherrackWarningTimer;
      snapshot.ignitionClickTimer = this.ignitionClickTimer;
      snapshot.inventoryRearrangementTimer = this.inventoryRearrangementTimer;
      snapshot.tntPlacementTimer = this.tntPlacementTimer;
      snapshot.stuckPathResetAttempted = this.stuckPathResetAttempted;
      snapshot.lastLoggedState = this.lastLoggedState;
      snapshot.flightControlled = this.flightControlled;
      snapshot.localFlightPermission = this.localFlightPermission;
      snapshot.flightFallback = this.flightFallback;
      snapshot.flightFallbackStartedMillis = this.flightFallbackStartedMillis;
      snapshot.landingGoalPosition = this.landingGoalPosition;
      snapshot.landingDebrisPosition = this.landingDebrisPosition;
      snapshot.landedOnDebris = this.landedOnDebris;
      snapshot.walkingNearWorkPoint = this.walkingNearWorkPoint;
      snapshot.lastWalkingModeChangeMillis = this.lastWalkingModeChangeMillis;
      snapshot.unsupportedNearWorkSinceMillis = this.unsupportedNearWorkSinceMillis;
      snapshot.retreatSawPrimedTnt = this.retreatSawPrimedTnt;
      snapshot.firstMiningSwingMillis = this.firstMiningSwingMillis;
      snapshot.lastGroundDiggingMillis = this.lastGroundDiggingMillis;
      snapshot.lastSupportedMillis = this.lastSupportedMillis;
      snapshot.slowDiggingStartedMillis = this.slowDiggingStartedMillis;
      snapshot.lastSlowDiggingMillis = this.lastSlowDiggingMillis;
      snapshot.lastDebrisSwingMillis = this.lastDebrisSwingMillis;
      snapshot.lastAirTntPlaceMillis = this.lastAirTntPlaceMillis;
      snapshot.жс = this.вц;
      snapshot.pathObstructed = this.pathObstructed;
      snapshot.miningHumanBehaviorController = this.miningHumanBehaviorController;
      snapshot.anarchyVisible = this.anarchyVisible;
      snapshot.lastAnarchyCheckMillis = this.lastAnarchyCheckMillis;
      snapshot.anarchyReadyMillis = this.anarchyReadyMillis;
      snapshot.aimedBlockHit = this.aimedBlockHit;
      snapshot.settledAimPosition = this.settledAimPosition;
      snapshot.heldItemReadyMillis = this.heldItemReadyMillis;
      snapshot.breakingTntObstruction = this.breakingTntObstruction;
      snapshot.lighterReadyMillis = this.lighterReadyMillis;
      snapshot.tntMissingSinceMillis = this.tntMissingSinceMillis;
      snapshot.lastManualLandingMillis = this.lastManualLandingMillis;
      snapshot.stuckBlacklistAttempts = this.stuckBlacklistAttempts;
      snapshot.flightDecision = this.flightDecision;
      snapshot.lastLoggedFlightDecision = this.lastLoggedFlightDecision;
      snapshot.inactiveAutomationStopTimer = this.inactiveAutomationStopTimer;
      snapshot.miningLandingWaitTimer = this.miningLandingWaitTimer;
      snapshot.miningIdleLogTimer = this.miningIdleLogTimer;
      snapshot.depositStep = this.depositStep;
      snapshot.depositSourceSlot = this.depositSourceSlot;
      snapshot.depositClickDelayMillis = this.depositClickDelayMillis;
      snapshot.landingProgressMillis = this.landingProgressMillis;
      snapshot.lastLoggedPathing = this.lastLoggedPathing;
      snapshot.lastSentFlying = this.lastSentFlying;
      snapshot.lastFlightAbilityPacketMillis = this.lastFlightAbilityPacketMillis;
      snapshot.movementTrail = this.movementTrail;
      snapshot.lastTrailSampleMillis = this.lastTrailSampleMillis;
      snapshot.flightRetreatStart = this.flightRetreatStart;
      snapshot.flightRetreatTarget = this.flightRetreatTarget;
      snapshot.flightRetreatStartedMillis = this.flightRetreatStartedMillis;
      snapshot.lastLandingMineCancelMillis = this.lastLandingMineCancelMillis;
      snapshot.manualLandingStartedMillis = this.manualLandingStartedMillis;
      snapshot.bestLandingDistance = this.bestLandingDistance;
      snapshot.lastMinedDebris = this.lastMinedDebris;
      snapshot.lastMinedDebrisMillis = this.lastMinedDebrisMillis;
      snapshot.buriedSinceMillis = this.buriedSinceMillis;
      snapshot.deferredDebrisUntilMillis = this.deferredDebrisUntilMillis;
      snapshot.pathProgressPosition = this.pathProgressPosition;
      snapshot.lastPathProgressMillis = this.lastPathProgressMillis;
      snapshot.relaxedFlightUntilMillis = this.relaxedFlightUntilMillis;
      snapshot.pathProgressGoalText = this.pathProgressGoalText;
      snapshot.bestGoalHeuristic = this.bestGoalHeuristic;
      snapshot.lastLoggedGoalText = this.lastLoggedGoalText;
      snapshot.lastStuckGoalText = this.lastStuckGoalText;
      snapshot.emergencyRiseUntilMillis = this.emergencyRiseUntilMillis;
      snapshot.debrisFailureCounts = this.debrisFailureCounts;
      snapshot.lastStartedMiningTarget = this.lastStartedMiningTarget;
      snapshot.lastMiningStartMillis = this.lastMiningStartMillis;
   }

   private String formatTelegramInventorySummary() {
      StringBuilder summary = new StringBuilder("Найдено " + XrayBypass.getOreBoxes().size() + " обломков " + sg.DisabledTelegramSender.getRandomDecoration());
      summary.append(TELEGRAM_POTION_COUNT_PREFIX).append(sg.InventoryActions.countItems(Items.POTION)).append(TELEGRAM_POTION_COUNT_SEPARATOR).append(sg.DisabledTelegramSender.getRandomDecoration());
      summary.append(TELEGRAM_PICKAXE_COUNT_PREFIX).append(sg.InventoryActions.countUsablePickaxes()).append(TELEGRAM_PICKAXE_COUNT_SEPARATOR).append(sg.DisabledTelegramSender.getRandomDecoration());
      if (this.telegramFieldsSetting.isSelected(TELEGRAM_TNT_SELECTED_OPTION)) {
         summary.append(TELEGRAM_TNT_COUNT_PREFIX).append(sg.InventoryActions.countItems(Items.TNT)).append(TELEGRAM_TNT_COUNT_SEPARATOR).append(sg.DisabledTelegramSender.getRandomDecoration());
      }

      if (this.telegramFieldsSetting.isSelected(TELEGRAM_DEBRIS_SELECTED_OPTION)) {
         summary.append(TELEGRAM_DEBRIS_COUNT_PREFIX).append(sg.InventoryActions.countItems(Items.ANCIENT_DEBRIS)).append(TELEGRAM_DEBRIS_COUNT_SEPARATOR).append(sg.DisabledTelegramSender.getRandomDecoration());
      }

      if (this.telegramFieldsSetting.isSelected(TELEGRAM_ACCOUNT_SELECTED_OPTION)) {
         summary.append(TELEGRAM_ACCOUNT_PREFIX).append(this.getCurrentAccountName()).append(TELEGRAM_ACCOUNT_SPOILER_SUFFIX);
      }

      summary.append(TELEGRAM_ANARCHY_PREFIX).append(this.currentAnarchyDigits).append(TELEGRAM_ANARCHY_SEPARATOR).append(sg.DisabledTelegramSender.getRandomDecoration());
      return summary.toString();
   }

   private String getCurrentAccountName() {
      return BotSessionManager.getInstance().getCurrentAccountName();
   }

   private void recordMovementTrail() {
      if (mc.player != null) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - this.lastTrailSampleMillis >= TRAIL_SAMPLE_INTERVAL_MILLIS) {
            this.lastTrailSampleMillis = nowMillis;
            Vec3 position = mc.player.position();
            if (this.movementTrail.isEmpty() || !(this.movementTrail.peekLast().distanceToSqr(position) < TRAIL_MINIMUM_SAMPLE_DISTANCE_SQUARED)) {
               this.movementTrail.addLast(position);

               while (this.movementTrail.size() > 400) {
                  this.movementTrail.pollFirst();
               }
            }
         }
      }
   }

   private boolean tickHubCooldown() {
      if (this.hubCooldownActive
         && (
            BossHealthOverlay.isHub
               || mc.level.getBlockState(mc.player.blockPosition().below()).getBlock() == Blocks.BLACK_WOOL
               || mc.level.getBlockState(mc.player.blockPosition().below()).getBlock() == Blocks.BLACK_CONCRETE
         )
         && mc.level.dimension() == Level.OVERWORLD) {
         long cooldownMillis = (long)(this.hubCooldownMinutesSetting.getValue() * HUB_MINUTE_MILLIS_FLOAT);
         if (!this.hubCooldownTimer.hasElapsedAtLeast(cooldownMillis)) {
            return true;
         }

         if (this.hubReturnAnarchyDigits == null || this.hubReturnAnarchyDigits.isEmpty()) {
            this.hubReturnAnarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true));
         }

         this.survivalCheckDelayTimer.reset();
         this.logTrace("отсидка в хабе закончена (" + cooldownMillis / HUB_MINUTE_MILLIS + " мин) — иду на /an" + this.hubReturnAnarchyDigits);
         this.sendSessionChatOrCommand("/an" + this.hubReturnAnarchyDigits);
         this.waitingAnarchyJoin = true;
         this.hubCooldownActive = false;
         return true;
      } else if (this.waitingAnarchyJoin && !BossHealthOverlay.isHub && mc.level.dimension() == Level.NETHER) {
         this.restoreStateAfterHub();
         return false;
      } else {
         return false;
      }
   }

   private void logTrace(String message) {
      if (sg.ClientTraceLog.isEnabled()) {
         sg.ClientTraceLog.log(TRACE_LOG_CATEGORY, this.getCurrentAccountName() + ": " + message);
      }
   }

   private void warnMissingNetherrack() {
      if (mc.player != null) {
         if (mc.level.dimension() == Level.NETHER) {
            if (!this.hasHotbarNetherrack()) {
               if (this.netherrackWarningTimer.hasElapsed(NETHERRACK_WARNING_INTERVAL_MILLIS, true)) {
                  ClientChat.send(NETHERRACK_HOTBAR_WARNING);
               }
            } else {
               this.netherrackWarningTimer.reset();
            }
         } else {
            this.netherrackWarningTimer.reset();
         }
      }
   }

   private boolean hasSupportBelowPlayer() {
      if (mc.player != null && mc.level != null) {
         BlockPos supportPosition = BlockPos.containing(mc.player.getX(), mc.player.getY() - SUPPORT_CHECK_DEPTH, mc.player.getZ());
         return !mc.level.getBlockState(supportPosition).getCollisionShape(mc.level, supportPosition).isEmpty();
      } else {
         return false;
      }
   }

   private boolean isTntPlacementMissing() {
      return this.tntPosition != null && mc.level != null && mc.level.getBlockState(this.tntPosition).getBlock() != Blocks.TNT && !this.hasPrimedTntAtPlacement();
   }

   private BlockPos chooseFlightDebrisTarget() {
      BlockPos bestUnblocked = null;
      BlockPos bestAny = null;
      double bestUnblockedDistance = INITIAL_UNBLOCKED_DEBRIS_DISTANCE;
      double bestAnyDistance = INITIAL_ANY_DEBRIS_DISTANCE;

      for (BlockPos position : this.debrisTargets) {
         double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(position));
         if (distanceSquared < bestAnyDistance) {
            bestAnyDistance = distanceSquared;
            bestAny = position;
         }

         if (!this.isDebrisTemporarilyDeferred(position) && distanceSquared < bestUnblockedDistance) {
            bestUnblockedDistance = distanceSquared;
            bestUnblocked = position;
         }
      }

      return bestUnblocked != null ? bestUnblocked : bestAny;
   }

   public static void suspendComputer() throws IOException {
      new ProcessBuilder(SUSPEND_EXECUTABLE, SUSPEND_COMMAND_ARGUMENT, SUSPEND_SCRIPT).start();
   }

   public void synchronizeOwnerSnapshot() {
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (ownerKey != this.activeOwner) {
         if (this.activeOwner != null) {
            this.saveOwnerSnapshot(this.snapshotsByOwner.computeIfAbsent(this.activeOwner, previousOwnerKey -> new XrayBaritone.Snapshot()));
         }

         this.loadOwnerSnapshot(this.snapshotsByOwner.computeIfAbsent(ownerKey, nextOwnerKey -> new XrayBaritone.Snapshot()));
         this.activeOwner = ownerKey;
      }
   }

   private boolean isFullyImmersedInLava() {
      if (mc.player != null && mc.level != null) {
         BlockPos feetPosition = mc.player.blockPosition();
         BlockPos headPosition = feetPosition.above();
         return mc.level.getBlockState(feetPosition).getBlock() == Blocks.LAVA
            && mc.level.getBlockState(headPosition).getBlock() == Blocks.LAVA;
      } else {
         return false;
      }
   }

   public boolean shouldBlockMovementInput() {
      boolean flying = this.isFlightNavigationSelected() && mc.player != null && mc.player.getAbilities().flying;
      boolean unsafeLava = mc.player != null && mc.player.isInLava() && !flying && !this.isProtectedLavaWork();
      return !this.automationRunning || this.useItem != null && this.useItem.active || this.rearrangingInventory || unsafeLava;
   }

   private boolean hasSupportWithinDepth(int depth) {
      if (mc.player != null && mc.level != null) {
         BlockPos playerPosition = mc.player.blockPosition();

         for (int offsetY = 1; offsetY <= depth; offsetY++) {
            BlockPos position = playerPosition.below(offsetY);
            if (!mc.level.getBlockState(position).getCollisionShape(mc.level, position).isEmpty()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void recoverFromEmergency(String rtpCommand) {
      if (this.isFlightNavigationSelected() && !this.isFlightFallbackActive() && mc.player != null) {
         sg.FlightDebugLog.log(
            this.getCurrentAccountName(), EMERGENCY_LOG_CATEGORY, "аварийный выход: в полёте поднимаюсь и перестраиваю путь (хорус не трогаю), поз=" + mc.player.blockPosition().toShortString()
         );
         this.logTrace(EMERGENCY_FLIGHT_RISE_TRACE);
         mc.player.fallDistance = 0.0F;
         Vec3 velocity = mc.player.getDeltaMovement();
         mc.player.setDeltaMovement(velocity.x * EMERGENCY_X_VELOCITY_SCALE, EMERGENCY_RISE_VELOCITY, velocity.z * EMERGENCY_Z_VELOCITY_SCALE);
         this.stopPathingAndMining();
         this.resetWorkflow();
         this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
      } else if (!this.xrayMiningEnvironment.hasChorusFruit()) {
         this.sendStatusNotification(NO_CHORUS_HUB_STATUS);
         this.sendSessionChatOrCommand(EMERGENCY_HUB_COMMAND);
         this.finishCurrentOwner();
      } else {
         if (this.xrayMiningEnvironment.hasChorusLandingPosition()) {
            this.startChorusUse();
         } else {
            mc.player.connection.sendCommand(EMERGENCY_RTP_COMMAND);
            this.chorusResetTimer.reset();
            this.activeState = XrayBaritone.State.CHORUS_RESET;
         }
      }
   }

   private BlockHitResult getBlockHitOrFallbackFace(BlockPos position) {
      BlockHitResult visibleHit = this.findVisibleBlockHit(position);
      if (visibleHit != null) {
         return visibleHit;
      }

      Vec3 eyePosition = mc.player.getEyePosition(1.0F);
      Direction face = this.getFacingDirection(position, eyePosition);
      Vec3 facePoint = Vec3.atCenterOf(position)
         .add(
            face.getStepX() * FALLBACK_FACE_X_OFFSET,
            face.getStepY() * FALLBACK_FACE_Y_OFFSET,
            face.getStepZ() * FALLBACK_FACE_Z_OFFSET
         );
      return new BlockHitResult(facePoint, face, position, false);
   }

   private void tickMovementStuckRecovery() {
      if (mc.player != null) {
         if (mc.player.isInLava()) {
            this.lastProgressPosition = mc.player.blockPosition();
            this.movementStuckTimer.reset();
         } else {
            BlockPos playerPosition = mc.player.blockPosition();
            if (this.lastProgressPosition == null) {
               this.lastProgressPosition = playerPosition;
               this.movementStuckTimer.reset();
            } else {
               double distance = Math.sqrt(this.lastProgressPosition.distSqr(playerPosition));
               if (distance <= STUCK_MAXIMUM_PROGRESS_DISTANCE && !BossHealthOverlay.isHub) {
                  boolean recentlyBrokeBlock = System.currentTimeMillis() - this.getLastBrokenBlockTimeMillis() < RECENT_BLOCK_BREAK_WINDOW_MILLIS;
                  boolean busy = mc.player.isUsingItem()
                     || mc.player.swinging
                     || mc.player.getAttackStrengthScale(0.0F) < BUSY_ATTACK_STRENGTH_THRESHOLD
                     || this.hasNearbyMonsters()
                     || this.miningHumanBehaviorController.isBehaviorWaiting();
                  if (busy) {
                     this.movementStuckTimer.reset();
                     this.stuckPathResetAttempted = false;
                     this.stuckBlacklistAttempts = 0;
                     this.lastProgressPosition = playerPosition;
                     return;
                  }
                  boolean eligibleState = switch (this.activeState) {
                     case WAITING_BABAH, WAITING_HUB, EAT_FOOD, USE_POTION, EAT_CHORUS, CHORUS_WAIT_TP, CHORUS_RESET, WAITING_RTP, WAITING_SFO_TNT, SAVE_WAIT_ANARCHY, SAVE_FIND_CHEST, SAVE_DEPOSIT, SAVE_RETURN -> false;
                     default -> true;
                  };
                  if (eligibleState && !recentlyBrokeBlock && !this.stuckPathResetAttempted && this.movementStuckTimer.hasElapsedAtLeast(STUCK_PATH_RESET_WAIT_MILLIS)) {
                     this.stuckPathResetAttempted = true;
                     sg.ClientTraceLog.log(
                        STUCK_PATH_RESET_LOG_CATEGORY,
                        this.getCurrentAccountName()
                           + ": 3с на месте на "
                           + playerPosition
                           + " (стадия "
                           + this.activeState
                           + ") — перепрокладка, пусть доломает то, что мешает"
                     );
                     this.stopPathingAndMining();
                     return;
                  }

                  if (eligibleState && !recentlyBrokeBlock && this.stuckPathResetAttempted && this.stuckBlacklistAttempts < 3 && this.movementStuckTimer.hasElapsedAtLeast(STUCK_BLACKLIST_WAIT_MILLIS)) {
                     BlockPos blacklistPosition = this.debrisTarget != null ? this.debrisTarget : playerPosition;
                     sg.ClientTraceLog.log(
                        STUCK_BLACKLIST_LOG_CATEGORY, this.getCurrentAccountName() + ": 5с на месте, перепрокладка не помогла — " + blacklistPosition.toShortString() + " в блеклист"
                     );
                     this.deferOrBlacklistDebris(blacklistPosition);
                     this.stopPathingAndMining();
                     this.stuckBlacklistAttempts++;
                     if (this.stuckBlacklistAttempts < 3) {
                        this.stuckPathResetAttempted = false;
                        this.movementStuckTimer.reset();
                     }

                     return;
                  }

                  boolean unsupportedStuck = !mc.player.onGround()
                     && !mc.player.getAbilities().flying
                     && !recentlyBrokeBlock
                     && this.stuckPathResetAttempted
                     && this.movementStuckTimer.hasElapsedAtLeast(UNSUPPORTED_STUCK_ESCAPE_WAIT_MILLIS);
                  if (this.movementStuckTimer.hasElapsedAtLeast(ABSOLUTE_STUCK_TIMEOUT_MILLIS) || unsupportedStuck || !recentlyBrokeBlock && this.movementStuckTimer.hasElapsedAtLeast(INACTIVE_MINING_STUCK_TIMEOUT_MILLIS)) {
                     if (unsupportedStuck) {
                        this.logTrace(UNSUPPORTED_STUCK_ESCAPE_TRACE);
                     }

                     this.chorusResetTimer.reset();
                     this.recoverFromStuckState();
                  }
               } else {
                  this.lastProgressPosition = playerPosition;
                  this.stuckPathResetAttempted = false;
                  this.stuckBlacklistAttempts = 0;
                  this.movementStuckTimer.reset();
               }
            }
         }
      }
   }

   private void restoreStateAfterHub() {
      this.logTrace("вернулся из хаба на анархию " + this.currentAnarchyDigits + ", восстанавливаю стадию " + this.stateAfterHub);
      this.unexpectedHub = false;
      this.waitingAnarchyJoin = false;
      this.stopPathingAndMining();
      this.cancelItemUseWorkflow();
      this.xrayMiningEnvironment.resetScan();
      if (this.stateAfterHub != null && this.isResumableWorkingState(this.stateAfterHub)) {
         if (this.expectedHubGuard && this.stateAfterHub == XrayBaritone.State.WAITING_HUB) {
            this.activeState = XrayBaritone.State.WAITING_BABAH;
         } else {
            this.activeState = this.stateAfterHub;
         }

         this.stateAfterHub = null;
         this.explosionTimer.reset();
         this.resumeStateSaved = false;
         this.resumeState = null;
      } else {
         this.stateAfterHub = null;
         this.resetWorkflow();
         this.activeState = XrayBaritone.State.WAITING_BABAH;
      }

      this.friendWarningShown = false;
      this.staffWarningShown = false;
      this.friendDetected = false;
      this.staffDetected = false;
      this.pendingHubRetry = false;
      this.hubCommandAttempts = 0;
   }

   private boolean isAnarchyVisible() {
      try {
         if (mc.level == null) {
            return false;
         }

         Scoreboard scoreboard = mc.level.getScoreboard();
         Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
         if (sidebar == null) {
            return false;
         }

         if (containsAnarchyLabel(sidebar.getDisplayName().getString())) {
            return true;
         }

         for (PlayerScoreEntry scoreEntry : scoreboard.listPlayerScores(sidebar)) {
            PlayerTeam team = scoreboard.getPlayersTeam(scoreEntry.owner());
            String text = team == null
               ? scoreEntry.owner()
               : PlayerTeam.formatNameForTeam(team, Component.literal(scoreEntry.owner())).getString();
            if (containsAnarchyLabel(text)) {
               return true;
            }
         }
      } catch (Throwable scoreboardFailure) {
      }

      return false;
   }

   private boolean isAnarchyReady() {
      return this.isAnarchyVisibleCached() && System.currentTimeMillis() >= this.anarchyReadyMillis;
   }

   private void leaveForFriend(String friendName) {
      if (!this.pendingHubRetry && !this.hubCooldownActive) {
         this.cancelItemUseWorkflow();
         this.hubTransitionPlanned = true;
         this.pendingHubRetry = true;
         this.hubCommandAttempts = 1;
         this.hubCommandRetryTimer.reset();
         String nextAnarchyCommand = this.getOtherAnarchyCommand();
         if (!nextAnarchyCommand.isEmpty()) {
            this.hubReturnAnarchyDigits = this.stripAnarchyCommandPrefix(nextAnarchyCommand);
            if (!this.friendWarningShown) {
               this.sendStatusNotification(
                  "Обнаружен игрок "
                     + friendName
                     + " на анархии "
                     + this.currentAnarchyDigits
                     + ", ливаю в хаб на "
                     + this.hubCooldownMinutesSetting.getValue().intValue()
                     + " минут, затем перейду на анархию "
                     + this.hubReturnAnarchyDigits
               );
               this.friendWarningShown = true;
            }
         } else {
            this.hubReturnAnarchyDigits = this.currentAnarchyDigits;
            this.sendStatusNotification("Обнаружен игрок " + friendName + ", ливаю в хаб на " + this.hubCooldownMinutesSetting.getValue().intValue() + " минут");
         }

         this.sendSessionChatOrCommand(FRIEND_LEAVE_HUB_COMMAND);
         this.tickHubCommandRetries();
      }
   }

   private void startDebrisSearch() {
      this.miningHumanBehaviorController.clearExplosionTarget();
      this.debrisSearchTimer.reset();
      XrayBypass.forceRescan();
      this.activeState = XrayBaritone.State.SEARCH_DEBRIS;
   }

   private void restartMiningCycle() {
      this.miningHumanBehaviorController.clearExplosionTarget();
      this.debrisTarget = null;
      this.workPoint = null;
      this.tntPosition = null;
      this.retreatPoint = null;
      this.savedResumePosition = null;
      this.resumeState = null;
      this.debrisTargets.clear();
      this.setSessionItemUse(false);
      this.activeState = XrayBaritone.State.CHECK_OTHER_DEBRIS;
   }

   private void detachFromDebris(String reason) {
      sg.FlightDebugLog.log(
         this.getCurrentAccountName(),
         DETACH_DEBRIS_LOG_CATEGORY,
         "ОТРЫВ: "
            + reason
            + " — включаю полёт и захожу заново поз="
            + (mc.player != null ? mc.player.blockPosition().toShortString() : UNKNOWN_PLAYER_POSITION_TEXT)
            + " подНогами="
            + this.getBlockBelowPlayer()
      );
      this.logTrace("fly: отрыв от обломка (" + reason + "), возвращаю полёт");
      this.landedOnDebris = false;
      this.landingDebrisPosition = null;
      this.landingProgressMillis = 0L;
      this.landingGoalPosition = null;
      if (this.getCurrentBaritone() instanceof Baritone baritone) {
         baritone.setCreativeFlyBrake(null);
      }

      this.cancelMining();
      BlockPos nearestDebris = this.findNearbyDebris(DETACH_NEARBY_DEBRIS_RADIUS);
      if (nearestDebris != null) {
         this.debrisTarget = nearestDebris;
         sg.FlightDebugLog.log(
            this.getCurrentAccountName(),
            REPLACEMENT_DEBRIS_LOG_CATEGORY,
            "ближайший обломок "
               + nearestDebris.toShortString()
               + " дист="
               + formatDistance(Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(nearestDebris))))
         );
      } else {
         sg.FlightDebugLog.log(this.getCurrentAccountName(), NO_REPLACEMENT_DEBRIS_LOG_CATEGORY, NO_REPLACEMENT_DEBRIS_DESCRIPTION);
      }
   }

   private String getOtherAnarchyCommand() {
      String firstAnarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true));
      String secondAnarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(false));
      return this.currentAnarchyDigits.equals(firstAnarchyDigits) ? this.getConfiguredAnarchyCommand(false) : this.getConfiguredAnarchyCommand(true);
   }

   public void cancelMining() {
      sg.FlightDebugLog.logRateLimited("cancelMine-" + getCallingMethodName(), CANCEL_MINING_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), CANCEL_MINING_LOG_CATEGORY, "снимаю добычу (путь не трогаю) из " + getCallingMethodName() + " стадия=" + this.activeState);
      IBaritone baritone = this.getCurrentBaritone();
      mc.schedule(() -> {
         if (baritone != null) {
            baritone.getMineProcess().cancel();
         }
      });
   }

   private void tickTntIgnition() {
      if (this.tntPosition == null) {
         this.restartMiningCycle();
      } else if (this.hasPrimedTntAtPlacement()) {
         this.logTrace("ТНТ подожжён на " + this.tntPosition.toShortString() + " — отхожу и жду взрыв");
         this.tntMissingSinceMillis = 0L;
         this.explosionTimer.reset();
         this.miningHumanBehaviorController.observeExplosionTarget(this.tntPosition);
         this.activeState = XrayBaritone.State.FIND_SAVE_POINT;
      } else {
         if (this.isTntPlacementMissing()) {
            long nowMillis = System.currentTimeMillis();
            if (this.tntMissingSinceMillis == 0L) {
               this.tntMissingSinceMillis = nowMillis;
            } else if (nowMillis - this.tntMissingSinceMillis > MISSING_TNT_IGNITION_TIMEOUT_MILLIS) {
               this.logTrace("ТНТ пропал с точки " + this.tntPosition.toShortString() + " и не зажжён — сервер откатил установку, ставлю заново");
               this.tntMissingSinceMillis = 0L;
               this.stopPathingAndMining();
               this.tntPlacementTimer.reset();
               this.activeState = XrayBaritone.State.FIND_TNT_POINT;
               return;
            }
         } else {
            this.tntMissingSinceMillis = 0L;
         }

         if (this.tntPlacementTimer.hasElapsedAtLeast(TNT_IGNITION_TIMEOUT_MILLIS)) {
            this.logTrace("ТНТ не поджёгся за 20с (поз=" + mc.player.blockPosition().toShortString() + ", тнт=" + this.tntPosition.toShortString() + ") — начинаю цикл заново");
            this.stopPathingAndMining();
            this.restartMiningCycle();
         } else {
            double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(this.tntPosition));
            if (distanceSquared > TNT_IGNITION_MAXIMUM_DISTANCE_SQUARED) {
               this.setGoalIfChanged(this.tntPosition);
            } else {
               if (this.getCurrentBaritone().getCustomGoalProcess().isActive()) {
                  this.stopPathingAndMining();
               }

               this.aimAtBlock(this.tntPosition);
               if (this.tickTntIgnitionClick()) {
                  this.explosionTimer.reset();
                  this.miningHumanBehaviorController.observeExplosionTarget(this.tntPosition);
                  this.activeState = XrayBaritone.State.FIND_SAVE_POINT;
               }
            }
         }
      }
   }

   private double getFlightDigDetourCost() {
      double digCost = this.getPickaxeEfficiency() >= 8 ? FAST_FLIGHT_DIG_COST : SLOW_FLIGHT_DIG_COST;
      if (!(digCost <= MAX_FAST_FLIGHT_DIG_COST) && mc.player != null) {
         BlockPos targetPosition = null;
         if (this.getCurrentBaritone().getPathingBehavior().getGoal() instanceof GoalBlock goal) {
            targetPosition = new BlockPos(goal.x, goal.y, goal.z);
         } else if (this.debrisTarget != null) {
            targetPosition = this.debrisTarget;
         }

         if (targetPosition == null) {
            return digCost;
         } else {
            double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(targetPosition)));
            if (distance < NEAR_GOAL_DIG_DISTANCE) {
               sg.FlightDebugLog.logRateLimited(
                  NEAR_GOAL_DIG_LOG_KEY,
                  NEAR_GOAL_DIG_LOG_INTERVAL_MILLIS,
                  this.getCurrentAccountName(),
                  NEAR_GOAL_DIG_LOG_CATEGORY,
                  "цель в " + formatDistance(distance) + " блоках — копаю напрямик, облёты не ищу (цена копки 2.0)"
               );
               return NEAR_GOAL_DIG_COST;
            } else {
               return digCost;
            }
         }
      } else {
         return digCost;
      }
   }

   private boolean tickFlightRetreat() {
      if (mc.player == null) {
         return false;
      }

      if (this.flightRetreatTarget == null) {
         this.flightRetreatTarget = this.chooseRetreatFromTrail();
         this.flightRetreatStart = mc.player.position();
         if (this.getCurrentBaritone() instanceof Baritone baritone) {
            baritone.setCreativeFlyBrake(null);
         }

         this.flightRetreatStartedMillis = System.currentTimeMillis();
         this.retreatSawPrimedTnt = false;
         BlockPos retreatPosition = BlockPos.containing(this.flightRetreatTarget);
         this.stopPathingAndMining();
         this.setGoalAndPath(retreatPosition.getX(), retreatPosition.getY(), retreatPosition.getZ());
         sg.FlightDebugLog.log(
            this.getCurrentAccountName(),
            FLIGHT_RETREAT_START_LOG_CATEGORY,
            "начинаю через #goto: от "
               + mc.player.blockPosition().toShortString()
               + " к "
               + retreatPosition.toShortString()
               + " дист="
               + formatDistance(mc.player.position().distanceTo(this.flightRetreatTarget))
               + " точекСледа="
               + this.movementTrail.size()
         );
         this.logTrace(FLIGHT_RETREAT_START_TRACE);
         return true;
      } else {
         double remainingDistance = mc.player.position().distanceTo(this.flightRetreatTarget);
         long elapsedMillis = System.currentTimeMillis() - this.flightRetreatStartedMillis;
         Vec3 tntCenter = this.tntPosition != null ? Vec3.atCenterOf(this.tntPosition) : this.flightRetreatStart;
         double distanceFromTnt = tntCenter == null ? 0.0 : mc.player.position().distanceTo(tntCenter);
         if (this.hasPrimedTntAtPlacement()) {
            this.retreatSawPrimedTnt = true;
         } else if (this.retreatSawPrimedTnt) {
            this.stopPathingAndMining();
            sg.FlightDebugLog.log(
               this.getCurrentAccountName(), RETREAT_EXPLOSION_LOG_CATEGORY, "ТНТ уже взорвался на " + formatDistance(distanceFromTnt) + " блоке отхода — дальше не бегу, иду за обломками"
            );
            this.flightRetreatTarget = null;
            this.explosionTimer.reset();
            this.enterExplosionWait();
            return true;
         }

         if (!(distanceFromTnt >= RETREAT_SAFE_TNT_DISTANCE) && !(remainingDistance < RETREAT_ARRIVAL_DISTANCE) && elapsedMillis <= RETREAT_TIMEOUT_MILLIS) {
            if (!this.getCurrentBaritone().getCustomGoalProcess().isActive()) {
               BlockPos retryRetreatPosition = BlockPos.containing(this.flightRetreatTarget);
               this.setGoalAndPath(retryRetreatPosition.getX(), retryRetreatPosition.getY(), retryRetreatPosition.getZ());
            }

            sg.FlightDebugLog.logRateLimited(
               RETREAT_PROGRESS_LOG_KEY,
               RETREAT_PROGRESS_LOG_INTERVAL_MILLIS,
               this.getCurrentAccountName(),
               RETREAT_PROGRESS_LOG_CATEGORY,
               "иду назад: осталось="
                  + formatDistance(remainingDistance)
                  + " поз="
                  + mc.player.blockPosition().toShortString()
                  + " летит="
                  + mc.player.getAbilities().flying
                  + " путь="
                  + this.getCurrentBaritone().getPathingBehavior().isPathing()
            );
            return true;
         } else {
            this.stopPathingAndMining();
            sg.FlightDebugLog.log(
               this.getCurrentAccountName(),
               RETREAT_FINISHED_LOG_CATEGORY,
               (
                     distanceFromTnt >= RETREAT_FINISHED_SAFE_TNT_DISTANCE
                        ? "отошёл на " + formatDistance(distanceFromTnt)
                        : (remainingDistance < RETREAT_FINISHED_ARRIVAL_DISTANCE ? RETREAT_ARRIVED_DESCRIPTION : "таймаут " + elapsedMillis + "мс")
                  )
                  + ", встал на "
                  + mc.player.blockPosition().toShortString()
                  + " — жду взрыв"
            );
            this.flightRetreatTarget = null;
            this.explosionTimer.reset();
            this.enterExplosionWait();
            return true;
         }
      }
   }

   private boolean setGoalIfChanged(BlockPos position) {
      if (position == null) {
         return false;
      }

      boolean matchingGoal = this.getCurrentBaritone().getCustomGoalProcess().getGoal() instanceof GoalBlock currentGoal
         && currentGoal.x == position.getX()
         && currentGoal.y == position.getY()
         && currentGoal.z == position.getZ();
      if (matchingGoal && this.getCurrentBaritone().getCustomGoalProcess().isActive()) {
         return false;
      }

      this.cancelMisalignedPathSegment(position);
      this.setGoalAndPath(position.getX(), position.getY(), position.getZ());
      return true;
   }

   private Direction getFacingDirection(BlockPos position, Vec3 eyePosition) {
      Vec3 eyeDelta = eyePosition.subtract(Vec3.atCenterOf(position));
      Direction bestFace = Direction.UP;
      double bestAlignment = INITIAL_FACE_ALIGNMENT;

      for (Direction face : Direction.values()) {
         double alignment = face.getStepX() * eyeDelta.x
            + face.getStepY() * eyeDelta.y
            + face.getStepZ() * eyeDelta.z;
         if (alignment > bestAlignment) {
            bestAlignment = alignment;
            bestFace = face;
         }
      }

      return bestFace;
   }

   @Subscribe
   public void onMoveControl(MoveControlEvent event) {
      this.synchronizeOwnerSnapshot();
      if (BritvaClient.betaAccess && (this.rearrangingInventory || this.xrayMiningEnvironment.needsInventoryOrganization())) {
         event.clearDirectionalMovement();
      }
   }

   private InteractionHand getItemUseHand() {
      return this.useItem != null ? this.useItem.hand : InteractionHand.MAIN_HAND;
   }

   private void tickExistingDebrisCheck() {
      this.refreshDebrisTargets();
      if (!this.debrisTargets.isEmpty()) {
         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else {
         this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
      }
   }

   private void warnFlightPickaxeRequirements() {
      if (this.isFlightNavigationSelected() && mc.player != null) {
         if (this.isAnarchyReady()) {
            if (this.flightPickaxeWarningTimer.hasElapsed(FLIGHT_PICKAXE_WARNING_INTERVAL_MILLIS, true)) {
               int efficiency = this.getPickaxeEfficiency();
               boolean hasMagnet = this.hasMagnetPickaxe();
               if (!hasMagnet) {
                  ClientChat.send(
                     "§e[Xray] " + this.getCurrentAccountName() + ": на кирке нет «Магнита» — в полёте выбитое просто останется лежать. Для режима с fly нужна кирка на магнит."
                  );
               }

               if (efficiency < 5) {
                  ClientChat.send(
                     "§e[Xray] " + this.getCurrentAccountName() + ": эффективность кирки " + efficiency + ", нужно 5 и выше — иначе копка в полёте почти не идёт."
                  );
               }

               sg.FlightDebugLog.log(
                  this.getCurrentAccountName(),
                  FLIGHT_PICKAXE_LOG_CATEGORY,
                  "кирка: эффективность="
                     + efficiency
                     + " магнит="
                     + hasMagnet
                     + " режим копки="
                     + (efficiency >= 8 ? FAST_PICKAXE_FLIGHT_DESCRIPTION : SLOW_PICKAXE_LANDING_DESCRIPTION)
               );
            }
         }
      }
   }

   private void recoverFromStuckState() {
      this.logTrace("АВАРИЯ: стою на месте без прогресса — спасаюсь. " + this.describeAutomationState());
      this.recoverFromEmergency(STUCK_RESET_RTP_COMMAND);
      this.chorusResetTimer.reset();
      this.movementStuckTimer.reset();
      this.stuckPathResetAttempted = false;
   }

   private void logStateAndWorldChanges() {
      if (sg.ClientTraceLog.isEnabled()) {
         if (this.lastLoggedState != this.activeState) {
            this.logTrace("стадия " + this.lastLoggedState + " -> " + this.activeState + this.formatTargetDebugState());
            this.lastLoggedState = this.activeState;
         }

         if (this.stateSnapshotLogTimer.hasElapsed(STATE_SNAPSHOT_LOG_INTERVAL_MILLIS, true)) {
            this.logTrace("слепок: " + this.describeAutomationState());
         }

         if (this.worldCacheLogTimer.hasElapsed(WORLD_CACHE_LOG_INTERVAL_MILLIS, true)) {
            String worldCacheState = this.describeNearbyBlockCache();
            if (worldCacheState.contains(PHANTOM_CACHE_MARKER)) {
               this.logTrace("РАСХОЖДЕНИЕ МИРОВ:" + worldCacheState);
            }
         }
      }
   }

   private void tickWorkPointSearch() {
      this.refreshDebrisTargets();
      if (this.xrayMiningEnvironment.findItemSlot(Items.TNT) == -1) {
         this.sendStatusNotification(MISSING_TNT_STATUS);
         this.sendSessionChatOrCommand(MISSING_TNT_HUB_COMMAND);
         this.finishCurrentOwner();
      } else if (!this.debrisTargets.isEmpty()) {
         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else {
         long startedNanos = System.nanoTime();
         this.workPoint = this.xrayMiningEnvironment.searchMiningArea();
         this.workPointSearchTimeNanos = this.workPointSearchTimeNanos + (System.nanoTime() - startedNanos);
         if (this.workPoint != null || !this.xrayMiningEnvironment.isScanPending()) {
            if (this.workPoint != null) {
               this.logTrace(
                  "площадка найдена: "
                     + this.workPoint.toShortString()
                     + " дистанция="
                     + String.format(Locale.ROOT, WORK_POINT_DISTANCE_FORMAT, Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.workPoint))))
               );
               this.forwardWalkAttempts = 0;
               this.activeState = XrayBaritone.State.MOVING_TO_POINT;
            } else {
               if (this.forwardWalkAttempts < 3 && this.startForwardWalkSearch()) {
                  this.logTrace("площадки нет — прохожу вперёд 50 блоков (попытка " + this.forwardWalkAttempts + "/3)");
                  return;
               }

               if (this.workPointSearchTimer.hasElapsed(WORK_POINT_SEARCH_RTP_WAIT_MILLIS, true)) {
                  this.logTrace("площадки нет после " + this.forwardWalkAttempts + " проходов — /rtp nether");
                  this.forwardWalkAttempts = 0;
                  mc.player.connection.sendCommand(WORK_POINT_SEARCH_RTP_COMMAND);
                  this.chorusResetTimer.reset();
                  this.activeState = XrayBaritone.State.CHORUS_RESET;
               }
            }
         }
      }
   }

   private boolean isStandingOnDebris(BlockPos position) {
      return mc.player != null && mc.level != null
         ? mc.player.blockPosition().below().equals(position)
            && mc.level.getBlockState(position).getBlock() == Blocks.ANCIENT_DEBRIS
         : false;
   }

   private String describeAutomationState() {
      StringBuilder description = new StringBuilder();

      try {
         description.append(STATE_DEBUG_PREFIX).append(this.activeState);
         if (mc.player != null) {
            description.append(POSITION_DEBUG_PREFIX)
               .append(mc.player.blockPosition().toShortString())
               .append(ON_GROUND_DEBUG_PREFIX)
               .append(mc.player.onGround())
               .append(LAVA_DEBUG_PREFIX)
               .append(mc.player.isInLava())
               .append(HEALTH_DEBUG_PREFIX)
               .append((int)mc.player.getHealth())
               .append(FOOD_LEVEL_DEBUG_PREFIX)
               .append(mc.player.getFoodData().getFoodLevel())
               .append(FIRE_RESISTANCE_DEBUG_PREFIX)
               .append(mc.player.hasEffect(MobEffects.FIRE_RESISTANCE))
               .append(HELD_ITEM_DEBUG_PREFIX)
               .append(mc.player.getMainHandItem().getItem());
         }

         description.append(DIMENSION_DEBUG_PREFIX)
            .append(mc.level == null ? NO_DIMENSION_DEBUG_VALUE : mc.level.dimension().location().getPath())
            .append(HUB_DEBUG_PREFIX)
            .append(BossHealthOverlay.isHub)
            .append(ANARCHY_DEBUG_PREFIX)
            .append(this.currentAnarchyDigits);
         description.append(HUB_WAIT_DEBUG_PREFIX)
            .append(this.hubCooldownActive)
            .append(ANARCHY_JOIN_DEBUG_PREFIX)
            .append(this.hubTransitionPlanned)
            .append(CONNECTION_DEBUG_PREFIX)
            .append(this.waitingAnarchyJoin)
            .append(RTP_WAIT_DEBUG_PREFIX)
            .append(this.waitingRtp)
            .append(FOREIGN_TNT_WAIT_DEBUG_PREFIX)
            .append(this.waitingForeignTnt)
            .append(PAUSE_DEBUG_PREFIX)
            .append(this.resumeStateSaved)
            .append(REARRANGEMENT_DEBUG_PREFIX)
            .append(this.rearrangingInventory)
            .append(SAVE_RESOURCES_DEBUG_PREFIX)
            .append(this.savingResources)
            .append(ITEM_USE_DEBUG_PREFIX)
            .append(this.useItem == null ? NO_ITEM_USE_DEBUG_VALUE : this.activeState.name())
            .append(CHORUS_ATTEMPTS_DEBUG_PREFIX)
            .append(this.chorusAttempts);
         description.append(TARGET_COUNT_DEBUG_PREFIX)
            .append(this.debrisTargets.size())
            .append(DEBRIS_MEMBERSHIP_DEBUG_PREFIX)
            .append(XrayBypass.getOreBoxes().size())
            .append(DEBRIS_TARGET_DEBUG_PREFIX)
            .append(this.debrisTarget)
            .append(WORK_POINT_DEBUG_PREFIX)
            .append(this.workPoint)
            .append(TNT_POSITION_DEBUG_PREFIX)
            .append(this.tntPosition)
            .append(RETREAT_POINT_DEBUG_PREFIX)
            .append(this.retreatPoint)
            .append(SAVED_STATE_DEBUG_PREFIX)
            .append(this.resumeState)
            .append(SAVED_STATE_DEBUG_SEPARATOR)
            .append(this.savedResumePosition);
         description.append(PICKAXE_COUNT_DEBUG_PREFIX)
            .append(this.xrayMiningEnvironment.countUsablePickaxes())
            .append(TNT_COUNT_DEBUG_PREFIX)
            .append(this.xrayMiningEnvironment.findItemSlot(Items.TNT) != -1)
            .append(LIGHTER_COUNT_DEBUG_PREFIX)
            .append(this.xrayMiningEnvironment.findItemSlot(Items.FLINT_AND_STEEL) != -1)
            .append(CHORUS_COUNT_DEBUG_PREFIX)
            .append(this.xrayMiningEnvironment.hasChorusFruit())
            .append(FOOD_COUNT_DEBUG_PREFIX)
            .append(this.xrayMiningEnvironment.findFoodSlot() != -1)
            .append(POTION_COUNT_DEBUG_PREFIX)
            .append(this.xrayMiningEnvironment.findFireResistancePotionSlot() != -1);
         IBaritone baritone = this.getCurrentBaritone();
         if (baritone != null) {
            description.append(BARITONE_PATH_DEBUG_PREFIX)
               .append(baritone.getPathingBehavior().isPathing())
               .append(BARITONE_GOAL_DEBUG_PREFIX)
               .append(baritone.getCustomGoalProcess().isActive())
               .append(BARITONE_MINE_DEBUG_PREFIX)
               .append(baritone.getMineProcess().isActive())
               .append(BARITONE_BUILDER_DEBUG_PREFIX)
               .append(baritone.getBuilderProcess().isActive());
         }

         description.append(NAVIGATION_DEBUG_PREFIX).append(this.isFlightNavigationSelected() ? FLY_NAVIGATION_DEBUG_VALUE : WALK_NAVIGATION_DEBUG_VALUE);
         if (this.isFlightNavigationSelected()) {
            description.append(FLYING_DEBUG_PREFIX)
               .append(mc.player != null && mc.player.getAbilities().flying)
               .append(FLIGHT_PERMISSION_DEBUG_PREFIX)
               .append(this.hasFlightPermission() ? (this.localFlightPermission ? LOCAL_FLIGHT_PERMISSION_DEBUG_VALUE : SERVER_FLIGHT_PERMISSION_DEBUG_VALUE) : NO_FLIGHT_PERMISSION_DEBUG_VALUE)
               .append(FLIGHT_CONTROL_DEBUG_PREFIX)
               .append(this.flightControlled)
               .append(this.isFlightFallbackActive() ? FLIGHT_FALLBACK_DEBUG_SUFFIX : "");
         }

         if (this.xrayMiningEnvironment.isScanPending()) {
            description.append(WORK_POINT_SEARCH_DEBUG_SUFFIX);
         }

         description.append(this.describeNearbyBlockCache());
      } catch (Throwable descriptionFailure) {
         description.append(TRUNCATED_SNAPSHOT_DEBUG_PREFIX).append(descriptionFailure).append(')');
      }

      return description.toString();
   }

   private void tickInventoryRearrangement() {
      if (this.inventoryRearrangementTimer.hasElapsedAtLeast(INVENTORY_REARRANGEMENT_TIMEOUT_MILLIS)) {
         this.rearrangingInventory = false;
         this.miningHumanBehaviorController.clearClickState();
         this.resumeStateAfterItemUse();
      } else {
         if (MiningHumanBehaviorController.PACED_CLICKS_ENABLED) {
            Vec3 velocity = mc.player.getDeltaMovement();
            if (Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z)
                  > INVENTORY_MOVEMENT_THRESHOLD
               && !this.inventoryRearrangementTimer.hasElapsedAtLeast(INVENTORY_MOVEMENT_SETTLE_MILLIS)) {
               return;
            }

            if (!this.miningHumanBehaviorController.isInteractionReady()) {
               return;
            }
         } else if (!this.inventoryActionTimer.hasElapsedAtLeast(INVENTORY_ACTION_DELAY_MILLIS)) {
            return;
         }

         ItemStack offhandStack = mc.player.getOffhandItem();
         if (!offhandStack.isEmpty()) {
            Item offhandItem = offhandStack.getItem();
            if (offhandItem == Items.DIAMOND_PICKAXE
               || offhandItem == Items.NETHERITE_PICKAXE
               || offhandItem == Items.FLINT_AND_STEEL
               || offhandItem == Items.TNT
               || this.isFoodItem(offhandItem)
               || this.isFireResistancePotion(offhandStack)) {
               if (!MiningHumanBehaviorController.PACED_CLICKS_ENABLED || !this.xrayMiningEnvironment.moveOffhandToInventory()) {
                  this.xrayMiningEnvironment.swapToHotbar(40, 1);
               }

               this.recordMiningAction();
               return;
            }
         }

         int pickaxeSlot = this.findMostDurablePickaxeSlot();
         if (pickaxeSlot != -1 && pickaxeSlot != 1 && this.isPickaxeMoreDurable(pickaxeSlot, 1)) {
            this.xrayMiningEnvironment.swapToHotbar(pickaxeSlot, 1);
            this.recordMiningAction();
         } else {
            int foodSlot = this.xrayMiningEnvironment.findFoodSlot();
            if (foodSlot > 8) {
               this.xrayMiningEnvironment.swapToHotbar(foodSlot, 2);
               this.recordMiningAction();
            } else {
               int potionSlot = this.xrayMiningEnvironment.findFireResistancePotionSlot();
               if (potionSlot > 8) {
                  this.xrayMiningEnvironment.swapToHotbar(potionSlot, 3);
                  this.recordMiningAction();
               } else {
                  int lighterSlot = this.xrayMiningEnvironment.findItemSlot(Items.FLINT_AND_STEEL);
                  if (lighterSlot > 8) {
                     this.xrayMiningEnvironment.swapToHotbar(lighterSlot, 4);
                     this.recordMiningAction();
                  } else {
                     int tntSlot = this.xrayMiningEnvironment.findItemSlot(Items.TNT);
                     if (tntSlot > 8) {
                        this.xrayMiningEnvironment.swapToHotbar(tntSlot, 5);
                        this.recordMiningAction();
                     } else {
                        int chorusSlot = this.xrayMiningEnvironment.findChorusFruitSlot();
                        if (chorusSlot != -1 && chorusSlot != 0 && chorusSlot != 40) {
                           this.xrayMiningEnvironment.swapToHotbar(chorusSlot, 0);
                           this.recordMiningAction();
                        } else if (!MiningHumanBehaviorController.PACED_CLICKS_ENABLED || !this.miningHumanBehaviorController.waitForClickCooldown()) {
                           this.rearrangingInventory = false;
                           this.resumeStateAfterItemUse();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void leaveForLowHealth() {
      if (!this.pendingHubRetry && !this.hubCooldownActive) {
         this.cancelItemUseWorkflow();
         this.hubTransitionPlanned = true;
         this.pendingHubRetry = true;
         this.hubCommandAttempts = 1;
         this.hubCommandRetryTimer.reset();
         this.hubReturnAnarchyDigits = this.currentAnarchyDigits;
         this.sendStatusNotification("Низкое здоровье и рядом монстры, ливаю в хаб на " + this.hubCooldownMinutesSetting.getValue().intValue() + " минут");
         this.sendSessionChatOrCommand(LOW_HEALTH_HUB_COMMAND);
         this.tickHubCommandRetries();
      }
   }

   private boolean isCorrectItemInUseHand() {
      ItemStack stack = mc.player.getItemInHand(this.useItem != null ? this.useItem.hand : InteractionHand.MAIN_HAND);

      return switch (this.activeState) {
         case EAT_FOOD -> this.isFoodStack(stack);
         case USE_POTION -> this.isFireResistancePotion(stack);
         case EAT_CHORUS -> stack.getItem() == Items.CHORUS_FRUIT;
         default -> true;
      };
   }

   private void tickReturnToSavedPoint() {
      this.refreshDebrisTargets();
      if (this.hasNearbyDebrisTarget()) {
         this.stopPathingAndMining();
         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else if (this.savedResumePosition != null && this.resumeState != null) {
         double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(this.savedResumePosition));
         if (distanceSquared < SAVED_POINT_ARRIVAL_DISTANCE_SQUARED) {
            this.stopPathingAndMining();
            if (this.resumeState == XrayBaritone.State.MOVING_TO_POINT) {
               this.workPoint = this.savedResumePosition;
            }

            this.activeState = this.resumeState;
            this.savedResumePosition = null;
            this.resumeState = null;
         } else {
            this.setGoalIfChanged(this.savedResumePosition);
         }
      } else {
         this.restartMiningCycle();
      }
   }

   private boolean hasFullDebrisStack() {
      for (int inventoryIndex = 0; inventoryIndex < 36; inventoryIndex++) {
         ItemStack stack = mc.player.getInventory().getItem(inventoryIndex);
         if (stack.getItem() == Items.ANCIENT_DEBRIS && stack.getCount() >= 64) {
            return true;
         }
      }

      return false;
   }

   public void resetCurrentOwnerWorkflow() {
      this.synchronizeOwnerSnapshot();
      this.resetWorkflow();
   }

   private void tickDebrisMining() {
      this.refreshDebrisTargets();
      if (this.xrayMiningEnvironment.countUsablePickaxes() <= 0) {
         this.sendStatusNotification(ALL_PICKAXES_BROKEN_STATUS);
         this.sendSessionChatOrCommand(ALL_PICKAXES_BROKEN_HUB_COMMAND);
         this.finishCurrentOwner();
      } else if (this.debrisTargets.isEmpty()) {
         if (this.savedResumePosition != null && this.resumeState != null) {
            this.activeState = XrayBaritone.State.BACK_TO_SAVED_POINT;
         } else {
            this.restartMiningCycle();
         }
      } else {
         if (this.debrisTarget == null || !this.debrisTargets.contains(this.debrisTarget) || this.isDebrisTemporarilyDeferred(this.debrisTarget)) {
            this.debrisTarget = this.isFlightNavigationSelected() ? this.chooseFlightDebrisTarget() : this.xrayMiningEnvironment.findNearestDebris();
         }

         if (this.debrisTarget == null) {
            if (this.savedResumePosition != null && this.resumeState != null) {
               this.activeState = XrayBaritone.State.BACK_TO_SAVED_POINT;
            } else {
               this.restartMiningCycle();
            }
         } else if (this.tickDebrisLanding(this.debrisTarget)) {
            if (mc.player.getMainHandItem().getItem() == Items.NETHERITE_PICKAXE || mc.player.getMainHandItem().getItem() == Items.DIAMOND_PICKAXE) {
               boolean mendingIntervalElapsed = MiningHumanBehaviorController.TIMING_SPREAD_ENABLED
                  ? this.mendingTimer.hasElapsedRandomized(MENDING_BASE_INTERVAL_MILLIS, MENDING_JITTER_MILLIS)
                  : this.mendingTimer.hasElapsed(MENDING_FIXED_INTERVAL_MILLIS + this.mendingJitterMillis, true);
               if (mendingIntervalElapsed && MiningHumanBehaviorController.VANILLA_RIGHT_CLICK_ENABLED) {
                  this.miningHumanBehaviorController.performVanillaRightClick();
               } else if (mendingIntervalElapsed) {
                  this.mendingJitterMillis = 2000 + this.random.nextInt(3001);
                  if (BotSessionManager.getInstance().isContextSwapped()) {
                     mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                  } else {
                     mc.startUseItem();
                  }
               }
            }

            boolean inLava = mc.player.isInLava();
            boolean miningActive = this.getCurrentBaritone().getMineProcess().isActive();
            if (!miningActive) {
               if (this.lastStartedMiningTarget != null && mc.level.getBlockState(this.lastStartedMiningTarget).getBlock() != Blocks.ANCIENT_DEBRIS) {
                  this.lastStartedMiningTarget = null;
               }

               if (this.lastStartedMiningTarget != null && this.lastStartedMiningTarget.equals(this.debrisTarget) && System.currentTimeMillis() - this.lastMiningStartMillis < MINING_TARGET_START_GUARD_MILLIS) {
                  this.logWhyMiningIsIdle("MineProcess умер сразу после запуска (нет целей в его фильтре) вСписке=" + XrayBypass.getOreBoxes().containsKey(this.debrisTarget));
                  this.deferOrBlacklistDebris(this.lastStartedMiningTarget);
                  this.lastStartedMiningTarget = null;
                  if (this.debrisTarget == null) {
                     return;
                  }
               }

               if (this.xrayMiningEnvironment.hasProtectionForLavaAbove(this.debrisTarget)) {
                  if (mc.player.onGround() || inLava) {
                     this.miningLandingWaitTimer.reset();
                  }

                  boolean canStartMining = mc.player.onGround() || inLava || this.miningLandingWaitTimer.hasElapsedAtLeast(MINING_LANDING_WAIT_MILLIS);
                  if (canStartMining) {
                     double distance = Math.sqrt(mc.player.distanceToSqr(new Vec3(this.debrisTarget.getX(), this.debrisTarget.getY(), this.debrisTarget.getZ())));
                     if (distance < MAXIMUM_DEBRIS_MINING_DISTANCE) {
                        if (this.isFlightNavigationSelected() && !mc.player.getMainHandItem().getItem().toString().contains(PICKAXE_ITEM_MARKER)) {
                           int pickaxeSlot = this.xrayMiningEnvironment.findItemSlot(Items.NETHERITE_PICKAXE);
                           if (pickaxeSlot == -1) {
                              pickaxeSlot = this.xrayMiningEnvironment.findItemSlot(Items.DIAMOND_PICKAXE);
                           }

                           if (pickaxeSlot >= 0 && pickaxeSlot <= 8) {
                              this.selectHotbarSlotAndAwaitSync(pickaxeSlot);
                              sg.FlightDebugLog.log(
                                 this.getCurrentAccountName(),
                                 MINING_START_LOG_CATEGORY,
                                 "в руке был " + mc.player.getMainHandItem().getItem() + " — беру кирку из слота " + pickaxeSlot
                              );
                           }
                        }

                        BaritoneAPI.getProvider().getWorldScanner().repack(this.getCurrentBaritone().getPlayerContext());
                        this.getCurrentBaritone().getMineProcess().mine(UNLIMITED_DEBRIS_MINING_COUNT, new BlockOptionalMeta(Blocks.ANCIENT_DEBRIS));
                        this.lastStartedMiningTarget = this.debrisTarget;
                        this.lastMiningStartMillis = System.currentTimeMillis();
                        sg.ClientTraceLog.log(
                           MINING_START_TRACE_CATEGORY,
                           this.getCurrentAccountName()
                              + ": запускаю mine ancient_debris цель="
                              + this.debrisTarget
                              + " дист="
                              + String.format(Locale.ROOT, MINING_START_DISTANCE_FORMAT, distance)
                              + " найдено="
                              + this.debrisTargets.size()
                              + " вОбломках="
                              + XrayBypass.getOreBoxes().size()
                              + " земля="
                              + mc.player.onGround()
                        );
                        sg.FlightDebugLog.log(
                           this.getCurrentAccountName(),
                           AIR_MINING_START_LOG_CATEGORY,
                           "запускаю добычу обломка "
                              + this.debrisTarget.toShortString()
                              + " дист="
                              + formatDistance(distance)
                              + " земля="
                              + mc.player.onGround()
                              + " летит="
                              + mc.player.getAbilities().flying
                              + " кирок="
                              + this.xrayMiningEnvironment.countUsablePickaxes()
                              + " врук="
                              + mc.player.getMainHandItem().getItem()
                        );
                     } else {
                        this.logWhyMiningIsIdle("цель дальше 70 блоков (" + String.format(Locale.ROOT, FAR_MINING_TARGET_DISTANCE_FORMAT, distance) + ") — выбрасываю");
                        this.debrisTargets.remove(this.debrisTarget);
                        XrayBypass.getOreBoxes().remove(this.debrisTarget);
                        this.debrisFailureCounts.remove(this.debrisTarget);
                        this.debrisTarget = null;
                     }
                  } else {
                     this.logWhyMiningIsIdle(MINING_WAIT_LANDING_REASON);
                  }
               } else {
                  this.logWhyMiningIsIdle(MINING_UNSAFE_LAVA_REASON);
                  this.debrisTargets.remove(this.debrisTarget);
                  XrayBypass.getOreBoxes().remove(this.debrisTarget);
                  this.debrisFailureCounts.remove(this.debrisTarget);
                  this.debrisTarget = null;
               }
            } else {
               if (this.xrayMiningEnvironment.countUsablePickaxes() <= 0) {
                  this.sendStatusNotification(PICKAXES_BROKEN_DURING_MINING_STATUS);
                  this.stopPathingAndMining();
                  this.sendSessionChatOrCommand(PICKAXES_BROKEN_DURING_MINING_HUB_COMMAND);
                  this.finishCurrentOwner();
                  return;
               }

               if (this.debrisTarget != null) {
                  this.debrisFailureCounts.remove(this.debrisTarget);
               }

               double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(this.debrisTarget));
               if (distanceSquared < FINISHED_MINING_TARGET_DISTANCE_SQUARED && mc.level.getBlockState(this.debrisTarget).getBlock() != Blocks.ANCIENT_DEBRIS) {
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     FINISHED_DEBRIS_MINING_LOG_CATEGORY,
                     "обломок " + this.debrisTarget.toShortString() + " ВЫКОПАН, осталось целей=" + (this.debrisTargets.size() - 1) + " земля=" + mc.player.onGround()
                  );
                  this.debrisTargets.remove(this.debrisTarget);
                  XrayBypass.getOreBoxes().remove(this.debrisTarget);
                  this.debrisFailureCounts.remove(this.debrisTarget);
                  this.debrisTarget = null;
               } else {
                  if (this.firstMiningSwingMillis == 0L && this.getCurrentBaritone().getMineProcess().isActive() && mc.player.swinging) {
                     this.firstMiningSwingMillis = System.currentTimeMillis();
                     sg.FlightDebugLog.log(
                        this.getCurrentAccountName(),
                        MINING_SWING_START_LOG_CATEGORY,
                        "первый удар по "
                           + this.debrisTarget.toShortString()
                           + " через "
                           + (this.firstMiningSwingMillis - this.lastMiningStartMillis)
                           + "мс после запуска добычи (посадка→удар "
                           + (this.landingProgressMillis > 0L ? this.firstMiningSwingMillis - this.landingProgressMillis + "мс" : UNKNOWN_LANDING_TO_SWING_DELAY)
                           + ") земля="
                           + mc.player.onGround()
                     );
                  }

                  sg.FlightDebugLog.logRateLimited(
                     MINING_PROGRESS_LOG_KEY,
                     MINING_PROGRESS_LOG_INTERVAL_MILLIS,
                     this.getCurrentAccountName(),
                     MINING_PROGRESS_LOG_CATEGORY,
                     "копаю "
                        + this.debrisTarget.toShortString()
                        + " дист="
                        + formatDistance(Math.sqrt(distanceSquared))
                        + " блок="
                        + mc.level.getBlockState(this.debrisTarget).getBlock()
                        + " земля="
                        + mc.player.onGround()
                        + " летит="
                        + mc.player.getAbilities().flying
                  );
               }
            }
         }
      }
   }

   private boolean isPickaxeMoreDurable(int sourceSlot, int targetSlot) {
      ItemStack sourceStack = mc.player.getInventory().getItem(sourceSlot);
      ItemStack targetStack = mc.player.getInventory().getItem(targetSlot);
      if (targetStack.isEmpty()) {
         return true;
      }

      Item targetItem = targetStack.getItem();
      if (targetItem != Items.DIAMOND_PICKAXE && targetItem != Items.NETHERITE_PICKAXE) {
         return true;
      }

      int sourceDurability = sourceStack.getMaxDamage() - sourceStack.getDamageValue();
      int targetDurability = targetStack.getMaxDamage() - targetStack.getDamageValue();
      return sourceDurability > targetDurability;
   }

   private String getConfiguredAnarchyCommand(boolean firstAnarchy) {
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession session) {
         sg.BotAccountConfig account = sg.BotConfigStore.getInstance().find(session.getNickname());
         if (account != null && account.hasDistinctAnarchies()) {
            return firstAnarchy ? account.anarchy1 : account.anarchy2;
         }
      }

      return firstAnarchy ? this.firstAnarchySetting.getValue() : this.secondAnarchySetting.getValue();
   }

   private void findRetreatPoint() {
      if (this.tntPosition == null) {
         this.restartMiningCycle();
      } else {
         this.xrayMiningEnvironment.selectSafeRetreatPoint();
         if (this.retreatPoint == null) {
            this.retreatPoint = this.tntPosition.relative(Direction.NORTH, 8);
         }

         this.activeState = XrayBaritone.State.GOTO_SAVE_POINT;
      }
   }

   private void tickSaveChestSearch() {
      if (this.saveChestPosition == null) {
         this.saveChestPosition = this.findNearestSaveChest(3);
         if (this.saveChestPosition != null) {
            this.saveChestClickTimer.setElapsed(INITIAL_SAVE_CHEST_CLICK_ELAPSED_MILLIS);
         }
      }

      if (this.saveChestPosition == null) {
         if (this.saveAnarchyWaitTimer.hasElapsedAtLeast(SAVE_CHEST_LOAD_TIMEOUT_MILLIS)) {
            this.sendStatusNotification(SAVE_CHEST_LOAD_TIMEOUT_STATUS);
            this.returningAfterDeposit = false;
            this.activeState = XrayBaritone.State.SAVE_RETURN;
         }
      } else if (mc.player.containerMenu instanceof ChestMenu) {
         this.debrisCountBeforeDeposit = this.countInventoryDebris();
         this.logTrace("сундук открыт (" + this.saveChestPosition.toShortString() + "), в инвентаре обломков=" + this.debrisCountBeforeDeposit + " — раскладываю");
         this.depositClickTimer.reset();
         this.activeState = XrayBaritone.State.SAVE_DEPOSIT;
      } else if (!MiningHumanBehaviorController.HUMAN_AIM_ENABLED) {
         if (this.saveChestClickTimer.hasElapsed(FIXED_SAVE_CHEST_CLICK_INTERVAL_MILLIS, true)) {
            if (++this.chestOpenAttempts > 3) {
               this.sendStatusNotification(FIXED_SAVE_CHEST_TIMEOUT_STATUS);
               this.returningAfterDeposit = false;
               this.activeState = XrayBaritone.State.SAVE_RETURN;
               return;
            }

            this.aimAtBlock(this.saveChestPosition);
            BlockHitResult fallbackHit = this.getBlockHitOrFallbackFace(this.saveChestPosition);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, fallbackHit);
         }
      } else {
         this.aimAtBlock(this.saveChestPosition);
         BlockHitResult humanizedHit = this.miningHumanBehaviorController.getSafeBlockHit(this.saveChestPosition, mc.player.blockInteractionRange());
         boolean useFallbackFace = humanizedHit == null && this.miningHumanBehaviorController.hasAimedAtBlockLongerThan(this.saveChestPosition, SAVE_CHEST_FACE_FALLBACK_WAIT_MILLIS);
         if ((humanizedHit != null || useFallbackFace) && this.saveChestClickTimer.hasElapsedAtLeast(HUMANIZED_SAVE_CHEST_CLICK_INTERVAL_MILLIS)) {
            this.saveChestClickTimer.reset();
            if (++this.chestOpenAttempts > 3) {
               this.sendStatusNotification(HUMANIZED_SAVE_CHEST_TIMEOUT_STATUS);
               this.returningAfterDeposit = false;
               this.activeState = XrayBaritone.State.SAVE_RETURN;
               return;
            }

            if (useFallbackFace) {
               this.logTrace(SAVE_CHEST_FACE_FALLBACK_TRACE);
            }

            MiningHumanBehaviorController.useMainHandOnBlock(humanizedHit != null ? humanizedHit : this.getBlockHitOrFallbackFace(this.saveChestPosition));
         }
      }
   }

   private void resumeBaritone() {
      try {
         this.getCurrentBaritone().getCommandManager().execute(BARITONE_RESUME_COMMAND);
      } catch (Throwable resumeFailure) {
         this.sendBaritoneFallbackCommand(BARITONE_RESUME_FALLBACK_COMMAND);
      }
   }

   private void tickSaveAnarchyArrival() {
      BlockPos playerPosition = mc.player.blockPosition();
      String dimension = mc.level.dimension().location().toString();
      if (!this.leftForSaveAnarchy) {
         boolean leftSourceAnarchy = !dimension.equals(this.anarchyTransitionStartDimension)
            || this.anarchyTransitionStartPosition != null && Math.sqrt(this.anarchyTransitionStartPosition.distSqr(playerPosition)) > SAVE_ANARCHY_TRANSITION_DISTANCE;
         if (leftSourceAnarchy) {
            this.leftForSaveAnarchy = true;
            this.lastAnarchyArrivalPosition = playerPosition;
            this.saveAnarchyWaitTimer.reset();
         } else if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveAnarchyWaitTimer.hasElapsedRandomized(SAVE_ANARCHY_LOAD_BASE_WAIT_MILLIS, SAVE_ANARCHY_LOAD_JITTER_MILLIS) : this.saveAnarchyWaitTimer.hasElapsed(SAVE_ANARCHY_LOAD_FIXED_WAIT_MILLIS, true)) {
            this.sendSessionChatOrCommand("/an" + this.getSaveAnarchyDigits());
         }
      } else {
         if (this.lastAnarchyArrivalPosition == null || Math.sqrt(this.lastAnarchyArrivalPosition.distSqr(playerPosition)) > SAVE_ANARCHY_ARRIVAL_MOVEMENT_DISTANCE) {
            this.lastAnarchyArrivalPosition = playerPosition;
            this.saveAnarchyWaitTimer.reset();
            return;
         }

         if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.canPerformIdleHumanAction()) {
            this.miningHumanBehaviorController.updateIdleLook(null, false);
         }

         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveAnarchyWaitTimer.hasElapsedCached(() -> this.miningHumanBehaviorController.sampleTriangularDelay(SAVE_ANARCHY_SETTLE_MINIMUM_MILLIS, SAVE_ANARCHY_SETTLE_MAXIMUM_MILLIS)) : this.saveAnarchyWaitTimer.hasElapsedAtLeast(SAVE_ANARCHY_SETTLE_FIXED_WAIT_MILLIS)) {
            this.saveChestPosition = null;
            this.chestOpenAttempts = 0;
            this.saveChestClickTimer.reset();
            this.saveAnarchyWaitTimer.reset();
            this.activeState = XrayBaritone.State.SAVE_FIND_CHEST;
         }
      }
   }

   private void refreshDebrisTargets() {
      XrayBypass.updateOreCache();
      this.debrisTargets.clear();
      this.debrisTargets.addAll(XrayBypass.getOreBoxes().keySet());
      if (mc.level != null && mc.player != null) {
         for (ItemEntity itemEntity : mc.level.getEntitiesOfClass(ItemEntity.class, mc.player.getBoundingBox().inflate(DEBRIS_DROP_SCAN_RADIUS))) {
            if (itemEntity.getItem().getItem() == Items.ANCIENT_DEBRIS) {
               BlockPos position = itemEntity.blockPosition();
               if (!this.debrisTargets.contains(position) && !XrayBypass.isOreSuppressed(position)) {
                  this.debrisTargets.add(position);
               }
            }
         }
      }

      this.setSessionItemUse(false);
   }

   private void fallBackFromFlight(String reason) {
      if (!this.flightFallback) {
         ClientChat.send("§e[Xray] " + this.getCurrentAccountName() + ": " + reason + " — работаю без fly");
         this.logTrace("fly: отказ (" + reason + "), откат в обычную навигацию");
      }

      this.flightFallback = true;
      this.flightFallbackStartedMillis = System.currentTimeMillis();
      this.disableFlight();
   }

   private boolean isProtectedLavaWork() {
      if (!this.isFlightNavigationSelected() || mc.player == null) {
         return false;
      } else {
         return !mc.player.hasEffect(MobEffects.FIRE_RESISTANCE) ? false : mc.player.getAbilities().flying || this.landedOnDebris;
      }
   }

   private boolean isFlightFallbackActive() {
      return this.flightFallback && System.currentTimeMillis() - this.flightFallbackStartedMillis < FLIGHT_FALLBACK_DURATION_MILLIS;
   }

   private void tickApproachWorkPoint() {
      if (this.saveResourcesSetting.getValue() && this.hasFullDebrisStack()) {
         this.startResourceDeposit();
      } else {
         this.refreshDebrisTargets();
         if (this.hasNearbyDebrisTarget()) {
            this.savedResumePosition = this.workPoint;
            this.resumeState = XrayBaritone.State.MOVING_TO_POINT;
            this.stopPathingAndMining();
            this.activeState = XrayBaritone.State.MINING_DEBRIS;
         } else if (this.workPoint == null) {
            this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
         } else {
            double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(this.workPoint));
            if (distanceSquared < WORK_POINT_ARRIVAL_DISTANCE_SQUARED) {
               if (MiningHumanBehaviorController.REACTIONS_ENABLED && this.miningHumanBehaviorController.waitForReaction(TNT_ARRIVAL_PAUSE_KEY, TNT_ARRIVAL_PAUSE_MINIMUM_MILLIS, TNT_ARRIVAL_PAUSE_MAXIMUM_MILLIS)) {
                  return;
               }

               this.stopPathingAndMining();
               this.activeState = XrayBaritone.State.FIND_TNT_POINT;
            } else {
               if (MiningHumanBehaviorController.BREATHER_ENABLED && this.miningHumanBehaviorController.updateBreather(this.canLookAroundWhileApproaching(distanceSquared))) {
                  if (this.miningHumanBehaviorController.consumeBreatherStarted()) {
                     this.stopPathingAndMining();
                     this.logTrace("передышка " + this.miningHumanBehaviorController.getRemainingBreatherMillis() + " мс" + (this.miningHumanBehaviorController.hasFixedBreatherTarget() ? PAUSE_LOOK_AROUND_TRACE_SUFFIX : ""));
                  }

                  return;
               }

               this.setGoalIfChanged(this.workPoint);
            }
         }
      }
   }

   private BlockHitResult findVisibleBlockHit(BlockPos position) {
      if (position != null && mc.player != null && mc.level != null) {
         Vec3 eyePosition = mc.player.getEyePosition(1.0F);
         Vec3 center = Vec3.atCenterOf(position);
         Vec3 eyeDelta = eyePosition.subtract(center);
         double reach = mc.player.blockInteractionRange();
         Direction[] faces = (Direction[])Direction.values().clone();
         Arrays.sort(
            faces,
            (firstFace, secondFace) -> Double.compare(
               secondFace.getStepX() * eyeDelta.x
                  + secondFace.getStepY() * eyeDelta.y
                  + secondFace.getStepZ() * eyeDelta.z,
               firstFace.getStepX() * eyeDelta.x
                  + firstFace.getStepY() * eyeDelta.y
                  + firstFace.getStepZ() * eyeDelta.z
            )
         );

         for (Direction face : faces) {
            Vec3 facePoint = center.add(
               face.getStepX() * VISIBLE_FACE_X_OFFSET,
               face.getStepY() * VISIBLE_FACE_Y_OFFSET,
               face.getStepZ() * VISIBLE_FACE_Z_OFFSET
            );
            Vec3 delta = facePoint.subtract(eyePosition);
            double distance = delta.length();
            if (!(distance < MINIMUM_VISIBLE_RAY_DISTANCE)) {
               Vec3 rayEnd = eyePosition.add(
                  delta.scale(reach / distance)
               );
               BlockHitResult hit = mc.level
                  .clip(new ClipContext(eyePosition, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
               if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(position)) {
                  return hit;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean prepareSurvivalItems() {
      if (this.useItem != null && this.useItem.active) {
         return true;
      }

      if (!this.survivalCheckDelayTimer.hasElapsed(SURVIVAL_CHECK_INTERVAL_MILLIS, false)) {
         return true;
      }

      if (this.xrayMiningEnvironment.findItemSlot(Items.FLINT_AND_STEEL) == -1) {
         this.sendStatusNotification(MISSING_LIGHTER_STATUS);
         this.sendSessionChatOrCommand(MISSING_LIGHTER_HUB_COMMAND);
         this.finishCurrentOwner();
         return false;
      }

      if (this.xrayMiningEnvironment.countUsablePickaxes() <= 0) {
         this.sendStatusNotification(MISSING_PICKAXE_STATUS);
         this.sendSessionChatOrCommand(MISSING_PICKAXE_HUB_COMMAND);
         this.finishCurrentOwner();
         return false;
      }

      if (!mc.player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         int potionSlot = this.xrayMiningEnvironment.findFireResistancePotionSlot();
         if (potionSlot == -1) {
            this.sendStatusNotification(MISSING_FIRE_RESISTANCE_STATUS);
            this.sendSessionChatOrCommand(MISSING_FIRE_RESISTANCE_HUB_COMMAND);
            this.finishCurrentOwner();
            return false;
         }

         if (!this.xrayMiningEnvironment.isFireResistancePotionSlot(potionSlot)) {
            this.sendStatusNotification(WRONG_POTION_STATUS);
            this.sendSessionChatOrCommand(WRONG_POTION_HUB_COMMAND);
            this.finishCurrentOwner();
            return false;
         }

         if (this.useItem == null) {
            if (potionSlot > 8) {
               this.xrayMiningEnvironment.swapToHotbar(potionSlot, 3);
               this.inventoryActionTimer.reset();
               return false;
            }

            this.startMainHandItemUse(potionSlot, FIRE_RESISTANCE_USE_MILLIS);
            this.saveResumeState();
            this.pauseBaritone();
            this.activeState = XrayBaritone.State.USE_POTION;
         }

         return false;
      } else {
         int foodLevel = mc.player.getFoodData().getFoodLevel();
         boolean lowHealth = mc.player.getHealth() < FOOD_LOW_HEALTH_THRESHOLD;
         if (foodLevel < 16 || lowHealth && foodLevel < 20) {
            int foodSlot = this.xrayMiningEnvironment.findFoodSlot();
            if (foodSlot == -1) {
               this.sendStatusNotification(MISSING_FOOD_STATUS);
               this.sendSessionChatOrCommand(MISSING_FOOD_HUB_COMMAND);
               this.finishCurrentOwner();
               return false;
            }

            if (this.useItem == null) {
               if (foodSlot > 8) {
                  this.xrayMiningEnvironment.swapToHotbar(foodSlot, 2);
                  this.inventoryActionTimer.reset();
                  return false;
               }

               this.startMainHandItemUse(foodSlot, FOOD_USE_MILLIS);
               this.saveResumeState();
               this.pauseBaritone();
               this.activeState = XrayBaritone.State.EAT_FOOD;
            }

            return false;
         } else {
            return true;
         }
      }
   }

   private boolean rejectFlightDecision(String reason) {
      this.flightDecision = reason;
      return false;
   }

   public void resetWorkflow() {
      this.debrisFailureCounts.clear();
      this.lastStartedMiningTarget = null;
      this.lastMiningStartMillis = 0L;
      this.landingDebrisPosition = null;
      this.landingGoalPosition = null;
      this.landedOnDebris = false;
      this.landingProgressMillis = 0L;
      if (this.getCurrentBaritone() instanceof Baritone baritone) {
         baritone.setCreativeFlyBrake(null);
      }

      this.movementTrail.clear();
      this.lastTrailSampleMillis = 0L;
      this.flightRetreatTarget = null;
      this.flightRetreatStartedMillis = 0L;
      this.xrayMiningEnvironment.resetScan();
      this.forwardWalkAttempts = 0;
      this.forwardWalkTarget = null;
      this.activeState = XrayBaritone.State.CHECK_OTHER_DEBRIS;
      this.miningHumanBehaviorController.clearExplosionTarget();
      this.miningHumanBehaviorController.clearReaction();
      this.workPoint = null;
      this.tntPosition = null;
      this.retreatPoint = null;
      this.savedResumePosition = null;
      this.resumeState = null;
      this.automationRunning = true;
      this.debrisTargets.clear();
      this.visitedWorkPoints.clear();
      this.debrisTarget = null;
      this.resumeStateSaved = false;
      this.lastProgressPosition = null;
      this.waitingRtp = false;
      this.waitingForeignTnt = false;
      this.unexpectedHub = false;
      this.wasPathingBeforeForeignTnt = false;
      this.hubReturnAnarchyDigits = "";
      this.stateAfterHub = null;
      this.hubTransitionPlanned = false;
      this.waitingAnarchyJoin = false;
      this.hubCooldownActive = false;
      this.workPoint = null;
      this.expectedHubGuard = false;
      this.lavaProgressPosition = null;
      this.fullyImmersedSinceMillis = 0L;
      this.chorusAttempts = 0;
      this.savingResources = false;
      this.leftForSaveAnarchy = false;
      this.returningAfterDeposit = false;
      this.leftSaveAnarchy = false;
      this.saveChestPosition = null;
      this.chestOpenAttempts = 0;
      this.friendDetected = false;
      this.staffDetected = false;
      this.pendingHubRetry = false;
      this.staffWarningShown = false;
      this.friendWarningShown = false;
      this.hubCommandAttempts = 0;
   }

   private int getPickaxeEfficiency() {
      ItemStack stack = this.getPreferredPickaxeStack();
      if (stack.isEmpty()) {
         return 0;
      }

      ItemEnchantments enchantments = stack.getEnchantments();

      for (Holder<Enchantment> enchantment : enchantments.keySet()) {
         if (enchantment.is(Enchantments.EFFICIENCY)) {
            return enchantments.getLevel(enchantment);
         }
      }

      return 0;
   }

   private BlockPos findNearestSaveChest(int radius) {
      BlockPos playerPosition = mc.player.blockPosition();
      BlockPos nearestPosition = null;
      double nearestDistanceSquared = INITIAL_SAVE_CHEST_DISTANCE_SQUARED;

      for (int offsetX = -radius; offsetX <= radius; offsetX++) {
         for (int offsetY = -radius; offsetY <= radius; offsetY++) {
            for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
               BlockPos position = playerPosition.offset(
                  offsetX, offsetY, offsetZ
               );
               Block block = mc.level.getBlockState(position).getBlock();
               if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
                  double distanceSquared = playerPosition.distSqr(position);
                  if (distanceSquared < nearestDistanceSquared) {
                     nearestDistanceSquared = distanceSquared;
                     nearestPosition = position;
                  }
               }
            }
         }
      }

      return nearestPosition;
   }

   boolean isFireResistancePotion(ItemStack stack) {
      if (stack.getItem() != Items.POTION) {
         return false;
      }

      PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
      if (potionContents == null) {
         return false;
      }

      for (MobEffectInstance effect : potionContents.getAllEffects()) {
         if (effect.getEffect() == MobEffects.FIRE_RESISTANCE) {
            return true;
         }
      }

      return false;
   }

   boolean isFoodStack(ItemStack stack) {
      return stack.has(DataComponents.FOOD);
   }

   private void leaveForStaff() {
      if (!this.pendingHubRetry && !this.hubCooldownActive) {
         this.cancelItemUseWorkflow();
         this.hubTransitionPlanned = true;
         this.pendingHubRetry = true;
         this.hubCommandAttempts = 1;
         this.hubCommandRetryTimer.reset();
         String nextAnarchyCommand = this.getOtherAnarchyCommand();
         if (!nextAnarchyCommand.isEmpty()) {
            this.hubReturnAnarchyDigits = this.stripAnarchyCommandPrefix(nextAnarchyCommand);
            if (!this.staffWarningShown) {
               this.sendStatusNotification(
                  "Обнаружен стафф на анархии " + this.currentAnarchyDigits + ", ливаю в хаб на " + this.hubCooldownMinutesSetting.getValue().intValue() + " минут, затем перейду на анархию " + this.hubReturnAnarchyDigits
               );
               this.staffWarningShown = true;
            }
         } else {
            this.hubReturnAnarchyDigits = this.currentAnarchyDigits;
            this.sendStatusNotification("Обнаружен стафф, ливаю в хаб на " + this.hubCooldownMinutesSetting.getValue().intValue() + " минут");
         }

         this.sendSessionChatOrCommand(STAFF_LEAVE_HUB_COMMAND);
         this.tickHubCommandRetries();
      }
   }

   private void tickTntPointSearch() {
      this.refreshDebrisTargets();
      if (this.hasNearbyDebrisTarget()) {
         this.savedResumePosition = this.workPoint;
         this.resumeState = XrayBaritone.State.FIND_TNT_POINT;
         this.stopPathingAndMining();
         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else {
         this.tntPosition = this.xrayMiningEnvironment.findTntPlacementPosition();
         if (this.tntPosition != null) {
            this.tntPlacementTimer.reset();
            this.activeState = XrayBaritone.State.PLACE_TNT;
         } else {
            this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
         }
      }
   }

   private boolean isCollisionEmpty(BlockPos position) {
      return mc.level == null ? false : mc.level.getBlockState(position).getCollisionShape(mc.level, position).isEmpty();
   }

   private void logPerformance() {
      if (sg.ClientTraceLog.isEnabled()) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - this.lastPerformanceLogMillis >= PERFORMANCE_LOG_INTERVAL_MILLIS && this.measuredTickCount != 0) {
            this.lastPerformanceLogMillis = nowMillis;
            sg.ClientTraceLog.log(
               PERFORMANCE_LOG_CATEGORY,
               this.getCurrentAccountName() + String.format(Locale.ROOT, PERFORMANCE_LOG_FORMAT, this.measuredTickCount, this.updateTimeNanos / UPDATE_NANOS_PER_MILLISECOND / this.measuredTickCount, this.workPointSearchTimeNanos / SEARCH_NANOS_PER_MILLISECOND / this.measuredTickCount, this.activeState)
            );
            this.updateTimeNanos = 0L;
            this.workPointSearchTimeNanos = 0L;
            this.measuredTickCount = 0;
         }
      }
   }

   private boolean isDebrisTemporarilyDeferred(BlockPos position) {
      Long deferredUntilMillis = this.deferredDebrisUntilMillis.get(position);
      return deferredUntilMillis != null && System.currentTimeMillis() < deferredUntilMillis;
   }

   private void leaveForForeignTnt() {
      if (mc.level != null && mc.player != null) {
         for (Entity entity : mc.level.getEntitiesOfClass(PrimedTnt.class, mc.player.getBoundingBox().inflate(FOREIGN_TNT_SCAN_RADIUS))) {
            if (!this.isEntityNearTnt(entity)) {
               this.logTrace("ЧУЖОЙ ТНТ рядом (" + entity.blockPosition().toShortString() + "), наш=" + this.tntPosition + " — ливаю в хаб");
               this.wasPathingBeforeForeignTnt = this.getCurrentBaritone().getPathingBehavior().isPathing();
               if (this.wasPathingBeforeForeignTnt) {
                  this.pauseBaritone();
               }

               this.sendSessionChatOrCommand(FOREIGN_TNT_HUB_COMMAND);
               this.foreignTntCooldownTimer.reset();
               this.waitingForeignTnt = true;
               this.activeState = XrayBaritone.State.WAITING_SFO_TNT;
               return;
            }
         }
      }
   }

   private boolean shouldUseFlight() {
      if (!this.isFlightNavigationSelected() || this.isFlightFallbackActive()) {
         return this.rejectFlightDecision(FLIGHT_MODE_DISABLED_REASON);
      }

      if (mc.player != null && mc.level != null) {
         if (mc.level.dimension() != Level.NETHER) {
            return this.rejectFlightDecision(NOT_NETHER_FLIGHT_REASON);
         }

         if (this.landedOnDebris) {
            return this.rejectFlightDecision(MINING_ON_DEBRIS_FLIGHT_REASON);
         }

         if (!this.shouldWalkNearWorkPoint() || !this.walkingNearWorkPoint && !this.hasSupportWithinDepth(4)) {
            if (this.savingResources || this.hubCooldownActive || this.hubTransitionPlanned || this.waitingAnarchyJoin) {
               boolean workingState = switch (this.activeState) {
                  case CHECK_OTHER_DEBRIS, SEARCH_BEST_POINT, WALK_FORWARD, MOVING_TO_POINT, FIND_TNT_POINT, PLACE_TNT, ACTIVE_TNT, FIND_SAVE_POINT, GOTO_SAVE_POINT, WAITING_BABAH, SEARCH_DEBRIS, MINING_DEBRIS, BACK_TO_SAVED_POINT -> true;
                  default -> false;
               };
               if (!workingState) {
                  return this.rejectFlightDecision(HUB_SAVE_WAIT_FLIGHT_REASON);
               }

               sg.FlightDebugLog.logRateLimited(
                  STALE_HUB_FLAG_LOG_KEY,
                  STALE_HUB_FLAG_LOG_INTERVAL_MILLIS,
                  this.getCurrentAccountName(),
                  STALE_HUB_FLAG_LOG_CATEGORY,
                  "флаги хаба/сейва подняты, но я в аду в рабочей стадии " + this.activeState + " — считаю их протухшими, полёт не блокирую"
               );
            }

            this.flightDecision = FLYING_DECISION_DESCRIPTION;
            return true;
         } else {
            return this.rejectFlightDecision(TNT_WALK_MODE_FLIGHT_REASON);
         }
      } else {
         return this.rejectFlightDecision(NO_PLAYER_WORLD_FLIGHT_REASON);
      }
   }

   private void tickForeignTntCooldown() {
      if ((MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.foreignTntCooldownTimer.hasElapsedCached(() -> this.miningHumanBehaviorController.sampleTriangularDelay(FOREIGN_TNT_COOLDOWN_MINIMUM_MILLIS, FOREIGN_TNT_COOLDOWN_MAXIMUM_MILLIS)) : this.foreignTntCooldownTimer.hasElapsedAtLeast(FOREIGN_TNT_FIXED_COOLDOWN_MILLIS))
         && this.activeState == XrayBaritone.State.WAITING_SFO_TNT) {
         this.waitingForeignTnt = false;
         if (this.wasPathingBeforeForeignTnt) {
            this.resumeBaritone();
            this.wasPathingBeforeForeignTnt = false;
         }

         this.sendSessionChatOrCommand("/an" + this.currentAnarchyDigits);
         this.activeState = XrayBaritone.State.CHECK_OTHER_DEBRIS;
      }
   }

   private void tickExplosionWait() {
      if (MiningHumanBehaviorController.EXPLOSION_WAIT_ENABLED && this.miningHumanBehaviorController.isExplosionTarget(this.tntPosition)) {
         boolean exploded = this.miningHumanBehaviorController.waitForExplosion(this.tntPosition, this.hasPrimedTntNear(this.tntPosition));
         if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.canPerformIdleHumanAction()) {
            this.miningHumanBehaviorController.updateIdleLook(Vec3.atCenterOf(this.tntPosition), false);
         }

         if (exploded) {
            if (!this.miningHumanBehaviorController.isExplosionReactionReady()) {
               return;
            }

            this.logTrace("взрыв — реакция " + this.miningHumanBehaviorController.getExplosionReactionDelay() + " мс, иду за обломками");
            this.startDebrisSearch();
            return;
         }

         if (!this.explosionTimer.hasElapsedAtLeast(EXPLOSION_VISIBILITY_TIMEOUT_MILLIS)) {
            return;
         }

         this.logTrace(EXPLOSION_VISIBILITY_TIMEOUT_TRACE);
      } else if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.tntPosition != null && this.canPerformIdleHumanAction()) {
         this.miningHumanBehaviorController.updateIdleLook(Vec3.atCenterOf(this.tntPosition), false);
      }

      if (this.explosionTimer.hasElapsedAtLeast(EXPLOSION_FIXED_WAIT_MILLIS)) {
         this.logTrace(EXPLOSION_SCAN_DEBRIS_TRACE);
         this.startDebrisSearch();
      }
   }

   private void deferOrBlacklistDebris(BlockPos position) {
      if (this.isFlightNavigationSelected()) {
         this.deferredDebrisUntilMillis.put(position, System.currentTimeMillis() + DEBRIS_DEFERRAL_MILLIS);
         if (position.equals(this.debrisTarget)) {
            this.debrisTarget = null;
         }

         sg.FlightDebugLog.log(
            this.getCurrentAccountName(), DEFERRED_DEBRIS_LOG_CATEGORY, "обломок " + position.toShortString() + " не даётся прямо сейчас — откладываю на 20с, из списка НЕ убираю"
         );
      } else if (position != null) {
         if (XrayBypass.isOreSuppressed(position)) {
            if (position.equals(this.debrisTarget)) {
               this.debrisTarget = null;
            }

            this.debrisTargets.remove(position);
         } else {
            int attemptCount = this.debrisFailureCounts.merge(position, 1, Integer::sum);
            boolean lastTarget = this.debrisTargets.size() <= 1 && this.debrisTargets.contains(position);
            if (attemptCount < 2 && !lastTarget) {
               this.debrisTargets.remove(position);
               XrayBypass.suppressOre(position, FAILED_DEBRIS_BLACKLIST_MILLIS);
               if (position.equals(this.debrisTarget)) {
                  this.debrisTarget = null;
               }

               this.logTrace("цель " + position.toShortString() + " не даётся (попытка " + attemptCount + " из 2) — временный бан на 10с");
            } else {
               if (lastTarget) {
                  this.logTrace("цель " + position.toShortString() + " последняя в списке и не даётся — сразу насовсем");
               }

               if (attemptCount >= 2 || lastTarget) {
                  sg.FlightDebugLog.log(
                     this.getCurrentAccountName(),
                     FAILED_DEBRIS_LOG_CATEGORY,
                     "обломок "
                        + position.toShortString()
                        + " НЕ выкопан: попыток="
                        + attemptCount
                        + " последний="
                        + lastTarget
                        + " дист="
                        + (mc.player != null ? formatDistance(Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(position)))) : UNKNOWN_DEBRIS_DISTANCE_TEXT)
                        + " — бан на 10 минут"
                  );
                  this.debrisTargets.remove(position);
                  XrayBypass.suppressMinedOre(position);
                  this.debrisFailureCounts.remove(position);
                  this.logTrace("обломок " + position.toShortString() + " признан недобываемым — бан на 10 минут");
                  if (position.equals(this.debrisTarget)) {
                     this.debrisTarget = null;
                  }

                  ClientChat.send(
                     "[XrayBaritone] Обломок "
                        + position.getX()
                        + " "
                        + position.getY()
                        + " "
                        + position.getZ()
                        + " недостижим (лава), убираю из списка"
                  );
               }
            }
         }
      }
   }

   private boolean isPathObstructed() {
      long nowMillis = System.currentTimeMillis();
      if (this.lastSlowDiggingMillis != 0L && nowMillis - this.lastSlowDiggingMillis < RECENT_SLOW_DIGGING_PATH_OBSTRUCTION_MILLIS) {
         return true;
      }

      try {
         IPathExecutor executor = this.getCurrentBaritone().getPathingBehavior().getCurrent();
         if (executor == null || executor.getPath() == null) {
            return this.pathObstructed;
         }

         for (BetterBlockPos position : executor.getPath().positions()) {
            if (!mc.level.getBlockState(position).getCollisionShape(mc.level, position).isEmpty()
               || !mc.level.getBlockState(position.above()).getCollisionShape(mc.level, position.above()).isEmpty()) {
               this.pathObstructed = true;
               return true;
            }
         }

         this.pathObstructed = false;
      } catch (Throwable pathInspectionFailure) {
      }

      return this.pathObstructed;
   }

   private void setGoalAndPath(int x, int y, int z) {
      sg.FlightDebugLog.log(
         this.getCurrentAccountName(),
         SET_GOAL_LOG_CATEGORY,
         "ставлю цель "
            + x
            + " "
            + y
            + " "
            + z
            + " режим="
            + (this.isFlightNavigationSelected() ? SET_GOAL_FLIGHT_MODE_DESCRIPTION : SET_GOAL_WALK_MODE_DESCRIPTION)
            + " стадия="
            + this.activeState
            + (mc.player != null ? " поз=" + mc.player.blockPosition().toShortString() : "")
      );
      this.getCurrentBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(x, y, z));
   }

   private void startResourceDeposit() {
      this.cancelItemUseWorkflow();
      this.stopPathingAndMining();
      this.setSessionItemUse(false);
      this.saveReturnAnarchyDigits = this.currentAnarchyDigits;
      if (this.saveReturnAnarchyDigits == null || this.saveReturnAnarchyDigits.isEmpty()) {
         this.saveReturnAnarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true));
      }

      this.savingResources = true;
      this.leftForSaveAnarchy = false;
      this.returningAfterDeposit = false;
      this.debrisCountBeforeDeposit = -1;
      this.leftSaveAnarchy = false;
      this.saveChestPosition = null;
      this.chestOpenAttempts = 0;
      this.anarchyTransitionStartPosition = mc.player.blockPosition();
      this.anarchyTransitionStartDimension = mc.level.dimension().location().toString();
      this.lastAnarchyArrivalPosition = null;
      String saveAnarchyDigits = this.getSaveAnarchyDigits();
      if (saveAnarchyDigits.isEmpty()) {
         this.sendStatusNotification(MISSING_SAVE_ANARCHY_STATUS);
         this.savingResources = false;
         this.resetWorkflow();
      } else {
         this.logTrace("старт сейва ресов: обломков в инвентаре=" + this.countInventoryDebris() + " анка сейва=" + saveAnarchyDigits + " вернусь на=" + this.saveReturnAnarchyDigits);
         this.setBaritoneAllowBreak(false);
         this.sendSessionChatOrCommand("/an" + saveAnarchyDigits);
         this.saveAnarchyWaitTimer.reset();
         this.activeState = XrayBaritone.State.SAVE_WAIT_ANARCHY;
         this.sendStatusNotification("Инвентарь полон обломков, иду сейвить на анку " + saveAnarchyDigits);
      }
   }

   private void startInventoryRearrangement() {
      this.rearrangingInventory = true;
      this.saveResumeState();
      this.pauseBaritone();
      this.inventoryActionTimer.reset();
      this.inventoryRearrangementTimer.reset();
      if (MiningHumanBehaviorController.PACED_CLICKS_ENABLED) {
         this.miningHumanBehaviorController.markClickPerformed();
      }
   }

   private static String getCallingMethodName() {
      return StackWalker.getInstance()
         .walk(frames -> frames.skip(CALLING_METHOD_STACK_SKIP).findFirst().map(StackFrame::getMethodName).orElse(UNKNOWN_CALLING_METHOD_NAME));
   }

   private boolean recoverItemUseSlot() {
      if (this.useItem != null && this.useItem.hand == InteractionHand.OFF_HAND) {
         return !mc.player.getOffhandItem().isEmpty();
      }

      if (this.itemUseHotbarSlot >= 0 && this.itemUseHotbarSlot <= 8) {
         mc.player.getInventory().selected = this.itemUseHotbarSlot;
         if (this.isCorrectItemInUseHand()) {
            return true;
         }
      }
      int itemSlot = switch (this.activeState) {
         case EAT_FOOD -> this.xrayMiningEnvironment.findFoodSlot();
         case USE_POTION -> this.xrayMiningEnvironment.findFireResistancePotionSlot();
         case EAT_CHORUS -> this.xrayMiningEnvironment.findChorusFruitSlot();
         default -> -1;
      };
      if (itemSlot == -1) {
         return false;
      } else if (itemSlot > 8) {
         this.xrayMiningEnvironment.swapToHotbar(itemSlot, this.activeState == XrayBaritone.State.USE_POTION ? 3 : 2);
         this.inventoryActionTimer.reset();
         return true;
      } else {
         this.itemUseHotbarSlot = itemSlot;
         mc.player.getInventory().selected = itemSlot;
         return true;
      }
   }

   private void tickIdleHumanBehavior() {
      XrayBaritone.State currentState = this.activeState;
      boolean inHubCooldown = this.hubCooldownActive;
      boolean eligibleState = inHubCooldown
         || currentState == XrayBaritone.State.SEARCH_BEST_POINT
         || currentState == XrayBaritone.State.CHECK_OTHER_DEBRIS
         || currentState == XrayBaritone.State.SEARCH_DEBRIS
         || currentState == XrayBaritone.State.WAITING_HUB
         || currentState == XrayBaritone.State.WAITING_RTP
         || currentState == XrayBaritone.State.WAITING_SFO_TNT;
      if (eligibleState && this.canPerformIdleHumanAction()) {
         Vec3 lookTarget = currentState == XrayBaritone.State.SEARCH_DEBRIS && this.tntPosition != null ? Vec3.atCenterOf(this.tntPosition) : null;
         this.miningHumanBehaviorController
            .updateIdleLook(lookTarget, inHubCooldown || currentState == XrayBaritone.State.WAITING_HUB);
      }
   }

   private void tickResourceDepositWorkflow() {
      if (mc.level != null && mc.player != null) {
         switch (this.activeState) {
            case SAVE_WAIT_ANARCHY:
               this.tickSaveAnarchyArrival();
               break;
            case SAVE_FIND_CHEST:
               this.tickSaveChestSearch();
               break;
            case SAVE_DEPOSIT:
               this.tickDebrisDeposit();
               break;
            case SAVE_RETURN:
               this.tickReturnAfterDeposit();
               break;
            default:
               this.savingResources = false;
         }
      }
   }

   void sendStatusNotification(String message) {
      ClientChat.send("[XrayBaritone] " + message);
      if (this.telegramSetting.getValue() && this.telegramFieldsSetting.isSelected(TELEGRAM_STATUS_SELECTED_OPTION)) {
         sg.DisabledTelegramSender.onProfileNotification(sg.DisabledTelegramSender.getRandomDecoration() + message + " " + sg.DisabledTelegramSender.getRandomDecoration(), this.getCurrentAccountName());
      }
   }

   private void releaseOwnedAutomation() {
      try {
         this.cancelItemUseWorkflow();
         this.setUsingItem(false, this.getItemUseHand());
         this.setSessionItemUse(false);
         this.stopPathingAndMining();
         this.disableFlight();
         IBaritone baritone = this.getCurrentBaritone();
         if (baritone != null) {
            baritone.getInputOverrideHandler().clearAllKeys();
            baritone.getBuilderProcess().onLostControl();
            if (baritone.getInputOverrideHandler() instanceof InputOverrideHandler inputOverride) {
               inputOverride.getBlockBreakHelper().stopBreakingBlock();
            }
         }

         this.rearrangingInventory = false;
         this.resumeStateSaved = false;
      } catch (Throwable releaseFailure) {
      }
   }

   private void startChorusUse() {
      int chorusSlot = this.xrayMiningEnvironment.findChorusFruitSlot();
      if (chorusSlot == -1) {
         this.logTrace(MISSING_CHORUS_SLOT_TRACE);
      } else {
         this.logTrace("ем хорус: слот=" + chorusSlot + " попытка=" + (this.chorusAttempts + 1) + "/3");
         if (chorusSlot == 40) {
            this.useItem = new XrayBaritone.UseItem(InteractionHand.OFF_HAND, OFFHAND_CHORUS_USE_MILLIS);
            this.itemUseHotbarSlot = -1;
         } else {
            if (chorusSlot > 8) {
               this.xrayMiningEnvironment.swapToHotbar(chorusSlot, 0);
               this.inventoryActionTimer.reset();
               return;
            }

            mc.player.getInventory().selected = chorusSlot;
            this.itemUseHotbarSlot = chorusSlot;
            this.useItem = new XrayBaritone.UseItem(InteractionHand.MAIN_HAND, MAIN_HAND_CHORUS_USE_MILLIS);
         }

         this.itemUseStartedMillis = System.currentTimeMillis();
         this.itemUseDeadlineMillis = this.itemUseStartedMillis + this.useItem.durationMillis + CHORUS_USE_DEADLINE_GRACE_MILLIS;
         this.useItem.active = true;
         this.miningHumanBehaviorController.sampleItemUseReactionDelay();
         this.itemUseStartPosition = mc.player.blockPosition();
         this.chorusAttempts++;
         this.saveResumeState();
         this.pauseBaritone();
         this.activeState = XrayBaritone.State.EAT_CHORUS;
      }
   }

   private BlockPos findNearbyDebris(double radius) {
      if (mc.player != null && mc.level != null) {
         BlockPos nearestPosition = null;
         double nearestDistanceSquared = radius * radius;

         for (BlockPos position : this.debrisTargets) {
            if (mc.level.getBlockState(position).getBlock() == Blocks.ANCIENT_DEBRIS) {
               double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(position));
               if (distanceSquared < nearestDistanceSquared) {
                  nearestDistanceSquared = distanceSquared;
                  nearestPosition = position;
               }
            }
         }

         return nearestPosition;
      } else {
         return null;
      }
   }

   private boolean isResumableWorkingState(XrayBaritone.State state) {
      return switch (state) {
         case CHECK_OTHER_DEBRIS, SEARCH_BEST_POINT, WALK_FORWARD, MOVING_TO_POINT, FIND_TNT_POINT, PLACE_TNT, ACTIVE_TNT, FIND_SAVE_POINT, GOTO_SAVE_POINT, WAITING_BABAH, WAITING_HUB, SEARCH_DEBRIS, MINING_DEBRIS, BACK_TO_SAVED_POINT -> true;
         default -> false;
      };
   }

   private void disableFlight() {
      if (!this.isFlightNavigationSelected() && this.getCurrentBaritone() instanceof Baritone modeBaritone) {
         modeBaritone.setCreativeFlyMode(false);
      }

      if (this.getCurrentBaritone() instanceof Baritone allowedBaritone && allowedBaritone.isCreativeFlyAllowed()) {
         allowedBaritone.setCreativeFlyAllowed(false);
         this.stopPathingAndMining();
         this.logTrace(FLIGHT_DISABLED_TRACE);
         sg.FlightDebugLog.log(this.getCurrentAccountName(), FLIGHT_DISABLED_LOG_CATEGORY, FLIGHT_DISABLED_DESCRIPTION);
      }

      if (this.flightControlled) {
         this.flightControlled = false;
         if (mc.player != null) {
            if (!mc.player.isCreative() && !mc.player.isSpectator()) {
               sg.FlightDebugLog.log(
                  this.getCurrentAccountName(), FLYING_DISABLED_LOG_CATEGORY, "flying=false, полёт снят поз=" + mc.player.blockPosition().toShortString() + " земля=" + mc.player.onGround()
               );
               mc.player.getAbilities().flying = false;
               if (this.localFlightPermission) {
                  mc.player.getAbilities().mayfly = false;
                  this.localFlightPermission = false;
               } else {
                  this.syncFlightAbility();
               }
            }
         }
      }
   }

   private void enterHubCooldown(String reason, boolean unexpected) {
      this.logTrace(
         "уход в хаб: " + reason + " (незапланированный=" + unexpected + ") стадия=" + this.activeState + " возврат на анархию=" + this.hubReturnAnarchyDigits
      );
      ClientChat.send(
         "§e[Xray] " + this.getCurrentAccountName() + ": " + reason + (unexpected ? " — вернусь на " + (this.hubReturnAnarchyDigits == null ? UNKNOWN_RETURN_ANARCHY_TEXT : this.hubReturnAnarchyDigits) : "")
      );
      if (unexpected) {
         this.unexpectedHub = true;
         this.hubReturnAnarchyDigits = this.currentAnarchyDigits;
      }

      if (this.hubReturnAnarchyDigits == null) {
         this.hubReturnAnarchyDigits = this.stripAnarchyCommandPrefix(this.getConfiguredAnarchyCommand(true));
      }

      this.stateAfterHub = this.activeState;
      this.hubCooldownActive = true;
      this.hubTransitionPlanned = false;
      this.waitingAnarchyJoin = false;
      this.hubCooldownTimer.reset();
      if (BossHealthOverlay.isHub && mc.level.dimension() == Level.OVERWORLD) {
         this.stopPathingAndMining();
      }
   }

   private void tickForwardWalkSearch() {
      this.refreshDebrisTargets();
      if (this.hasNearbyDebrisTarget()) {
         this.savedResumePosition = null;
         this.resumeState = XrayBaritone.State.SEARCH_BEST_POINT;
         this.stopPathingAndMining();
         this.activeState = XrayBaritone.State.MINING_DEBRIS;
      } else if (this.forwardWalkTarget == null) {
         this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
      } else {
         boolean arrived = mc.player.distanceToSqr(Vec3.atCenterOf(this.forwardWalkTarget)) < FORWARD_WALK_ARRIVAL_DISTANCE_SQUARED;
         boolean pathEnded = this.forwardWalkTimer.hasElapsedAtLeast(FORWARD_WALK_PATH_END_WAIT_MILLIS) && !this.getCurrentBaritone().getCustomGoalProcess().isActive();
         boolean timedOut = this.forwardWalkTimer.hasElapsedAtLeast(FORWARD_WALK_TIMEOUT_MILLIS);
         if (arrived || pathEnded || timedOut) {
            this.stopPathingAndMining();
            this.forwardWalkTarget = null;
            this.workPointSearchTimer.reset();
            this.activeState = XrayBaritone.State.SEARCH_BEST_POINT;
         }
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (BritvaClient.betaAccess && event.isReceive()) {
         if (event.getPacket() instanceof ClientboundPlayerAbilitiesPacket abilitiesPacket) {
            boolean canFly = abilitiesPacket.canFly();
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.onFlightPermissionChanged(canFly));
         } else if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            String message = chatPacket.content().getString();
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.handleRtpServerMessage(message));
         }
      }
   }

   public static boolean isCurrentOwnerActive() {
      try {
         return BotSessionManager.getInstance().isModuleActiveForCurrentSession(INSTANCE.get());
      } catch (Throwable ownershipLookupFailure) {
         return false;
      }
   }

   @Override
   public void onOwnerGranted() {
      this.synchronizeOwnerSnapshot();
      this.cancelItemUseWorkflow();
      this.resetWorkflow();
      this.stopPathingAndMining();
      this.requirementsPassed = false;
      this.lastRequirementCheckMillis = 0L;
      this.savingResources = false;
      this.resumeStateSaved = false;
      this.resumeState = null;
      this.rearrangingInventory = false;
   }

   private void logWhyMiningIsIdle(String reason) {
      boolean traceEnabled = sg.ClientTraceLog.isEnabled();
      boolean flightLogEnabled = sg.FlightDebugLog.isEnabled();
      if (traceEnabled || flightLogEnabled) {
         String details = " | цель="
            + this.debrisTarget
            + " найдено="
            + this.debrisTargets.size()
            + " вОбломках="
            + XrayBypass.getOreBoxes().size()
            + " земля="
            + (mc.player != null && mc.player.onGround())
            + " лава="
            + (mc.player != null && mc.player.isInLava())
            + " летит="
            + (mc.player != null && mc.player.getAbilities().flying)
            + " кирок="
            + this.xrayMiningEnvironment.countUsablePickaxes();
         if (flightLogEnabled) {
            sg.FlightDebugLog.logRateLimited(IDLE_MINING_LOG_KEY, IDLE_MINING_LOG_INTERVAL_MILLIS, this.getCurrentAccountName(), IDLE_MINING_LOG_CATEGORY, "НЕ копаю — " + reason + details);
         }

         if (traceEnabled) {
            if (this.miningIdleLogTimer.hasElapsed(IDLE_MINING_TRACE_INTERVAL_MILLIS, true)) {
               sg.ClientTraceLog.log(IDLE_MINING_TRACE_LOG_CATEGORY, this.getCurrentAccountName() + ": не копаю — " + reason + details);
            }
         }
      }
   }

   private void releaseTntBlockBreaking() {
      if (this.breakingTntObstruction) {
         this.breakingTntObstruction = false;

         try {
            mc.gameMode.stopDestroyBlock();
         } catch (Throwable stopFailure) {
         }

         sg.FlightDebugLog.log(this.getCurrentAccountName(), TNT_BREAK_RELEASE_LOG_CATEGORY, TNT_BREAK_RELEASE_DESCRIPTION);
      }
   }

   private String stripAnarchyCommandPrefix(String command) {
      return command.replace(ANARCHY_COMMAND_PREFIX, "");
   }

   private static final class Snapshot {
      XrayBaritone.State activeState;
      XrayBaritone.State resumeState;
      XrayBaritone.State stateAfterHub;
      BlockPos workPoint;
      BlockPos tntPosition;
      BlockPos retreatPoint;
      BlockPos savedResumePosition;
      BlockPos lastProgressPosition;
      BlockPos debrisTarget;
      List<BlockPos> visitedWorkPoints;
      XrayMiningEnvironment xrayMiningEnvironment = new XrayMiningEnvironment();
      List<BlockPos> debrisTargets;
      Stopwatch explosionTimer;
      Stopwatch Б4;
      Stopwatch debrisSearchTimer;
      Stopwatch hubWaitTimer;
      Stopwatch anarchyJoinTimer;
      Stopwatch unexpectedHubGuardTimer;
      Stopwatch movementStuckTimer;
      Stopwatch rtpWaitTimer;
      Stopwatch lavaMovementTimer;
      Stopwatch foreignTntCooldownTimer;
      Stopwatch hubCommandRetryTimer;
      Stopwatch hubCooldownTimer;
      Stopwatch debrisRecoveryWaitTimer;
      Stopwatch inventoryActionTimer;
      Stopwatch saveAnarchyWaitTimer;
      Stopwatch saveChestClickTimer;
      Stopwatch depositClickTimer;
      Stopwatch saveReturnWaitTimer;
      Stopwatch chorusResultTimer;
      Stopwatch mendingTimer;
      Stopwatch forwardWalkTimer;
      BlockPos forwardWalkTarget;
      int forwardWalkAttempts;
      boolean resumeStateSaved;
      boolean waitingRtp;
      boolean waitingForeignTnt;
      boolean emptyStaffWarningShown;
      boolean wasPathingBeforeForeignTnt;
      boolean unexpectedHub;
      boolean expectedHubGuard;
      boolean hubTransitionPlanned;
      boolean waitingAnarchyJoin;
      boolean friendWarningShown;
      boolean staffWarningShown;
      boolean hubCooldownActive;
      boolean debrisRecoveryWait;
      boolean rearrangingInventory;
      boolean friendDetected;
      boolean staffDetected;
      boolean pendingHubRetry;
      boolean savingResources;
      boolean leftForSaveAnarchy;
      boolean returningAfterDeposit;
      boolean leftSaveAnarchy;
      BlockPos saveChestPosition;
      BlockPos anarchyTransitionStartPosition;
      BlockPos lastAnarchyArrivalPosition;
      String anarchyTransitionStartDimension;
      String saveReturnAnarchyDigits;
      int debrisCountBeforeDeposit = -1;
      int chestOpenAttempts;
      String currentAnarchyDigits;
      String hubReturnAnarchyDigits;
      int hubCommandAttempts;
      int hubCommandAttemptLimit;
      int currentBalance;
      BlockPos chorusResultStartPosition;
      BlockPos itemUseStartPosition;
      XrayBaritone.UseItem useItem;
      long itemUseStartedMillis;
      long itemUseDeadlineMillis;
      boolean correctItemSeen;
      boolean itemUseWasActive;
      int itemUseHotbarSlot = -1;
      int mendingJitterMillis;
      Vec3 lavaProgressPosition;
      int chorusAttempts;
      boolean requirementsPassed;
      long lastRequirementCheckMillis;
      long updateTimeNanos;
      long workPointSearchTimeNanos;
      long lastPerformanceLogMillis;
      int measuredTickCount;
      boolean automationRunning = true;
      boolean completionActionPending;
      long fullyImmersedSinceMillis;
      Stopwatch chorusResetTimer;
      Stopwatch workPointSearchTimer;
      Stopwatch workPointDistanceCheckTimer;
      Stopwatch survivalCheckDelayTimer;
      Stopwatch netherrackWarningTimer;
      Stopwatch ignitionClickTimer;
      Stopwatch inventoryRearrangementTimer;
      Stopwatch tntPlacementTimer;
      boolean stuckPathResetAttempted;
      boolean flightControlled;
      boolean localFlightPermission;
      boolean flightFallback;
      long flightFallbackStartedMillis;
      BlockPos landingDebrisPosition;
      BlockPos landingGoalPosition;
      boolean landedOnDebris;
      boolean walkingNearWorkPoint;
      long lastWalkingModeChangeMillis;
      long unsupportedNearWorkSinceMillis;
      boolean retreatSawPrimedTnt;
      long firstMiningSwingMillis;
      long lastGroundDiggingMillis;
      long lastSupportedMillis;
      long slowDiggingStartedMillis;
      long lastSlowDiggingMillis;
      long lastDebrisSwingMillis;
      long lastAirTntPlaceMillis;
      long жс;
      boolean pathObstructed;
      MiningHumanBehaviorController miningHumanBehaviorController = new MiningHumanBehaviorController();
      BlockHitResult aimedBlockHit;
      BlockPos settledAimPosition;
      long heldItemReadyMillis;
      boolean breakingTntObstruction;
      long lighterReadyMillis;
      long tntMissingSinceMillis;
      long lastManualLandingMillis;
      int stuckBlacklistAttempts;
      String flightDecision = "";
      String lastLoggedFlightDecision = "";
      Stopwatch inactiveAutomationStopTimer;
      Stopwatch miningLandingWaitTimer;
      Stopwatch miningIdleLogTimer;
      boolean anarchyVisible;
      long lastAnarchyCheckMillis;
      long anarchyReadyMillis;
      int depositStep;
      int depositSourceSlot;
      long depositClickDelayMillis;
      long landingProgressMillis;
      boolean lastLoggedPathing;
      boolean lastSentFlying;
      long lastFlightAbilityPacketMillis;
      ArrayDeque<Vec3> movementTrail;
      long lastTrailSampleMillis;
      Vec3 flightRetreatTarget;
      Vec3 flightRetreatStart;
      long flightRetreatStartedMillis;
      long lastLandingMineCancelMillis;
      long manualLandingStartedMillis;
      double bestLandingDistance;
      Vec3 pathProgressPosition;
      Map<BlockPos, Long> deferredDebrisUntilMillis;
      long buriedSinceMillis;
      BlockPos lastMinedDebris;
      long lastMinedDebrisMillis;
      long lastPathProgressMillis;
      long relaxedFlightUntilMillis;
      String pathProgressGoalText;
      double bestGoalHeuristic;
      String lastLoggedGoalText;
      String lastStuckGoalText;
      long emergencyRiseUntilMillis;
      XrayBaritone.State lastLoggedState;
      Map<BlockPos, Integer> debrisFailureCounts;
      BlockPos lastStartedMiningTarget;
      long lastMiningStartMillis;
      private static final long DEFAULT_DEPOSIT_CLICK_DELAY_MILLIS = 150L;
      private static final double INITIAL_GOAL_HEURISTIC = Double.MAX_VALUE;

      Snapshot() {
         this.depositClickDelayMillis = DEFAULT_DEPOSIT_CLICK_DELAY_MILLIS;
         this.movementTrail = new ArrayDeque<>();
         this.deferredDebrisUntilMillis = new HashMap<>();
         this.bestGoalHeuristic = INITIAL_GOAL_HEURISTIC;
         this.debrisFailureCounts = new HashMap<>();
         this.activeState = XrayBaritone.State.CHECK_OTHER_DEBRIS;
         this.visitedWorkPoints = new ArrayList<>();
         this.debrisTargets = new ArrayList<>();
         this.explosionTimer = new Stopwatch();
         this.Б4 = new Stopwatch();
         this.debrisSearchTimer = new Stopwatch();
         this.hubWaitTimer = new Stopwatch();
         this.anarchyJoinTimer = new Stopwatch();
         this.unexpectedHubGuardTimer = new Stopwatch();
         this.movementStuckTimer = new Stopwatch();
         this.rtpWaitTimer = new Stopwatch();
         this.lavaMovementTimer = new Stopwatch();
         this.foreignTntCooldownTimer = new Stopwatch();
         this.hubCommandRetryTimer = new Stopwatch();
         this.hubCooldownTimer = new Stopwatch();
         this.debrisRecoveryWaitTimer = new Stopwatch();
         this.inventoryActionTimer = new Stopwatch();
         this.saveAnarchyWaitTimer = new Stopwatch();
         this.saveChestClickTimer = new Stopwatch();
         this.depositClickTimer = new Stopwatch();
         this.saveReturnWaitTimer = new Stopwatch();
         this.chorusResultTimer = new Stopwatch();
         this.mendingTimer = new Stopwatch();
         this.forwardWalkTimer = new Stopwatch();
         this.inactiveAutomationStopTimer = new Stopwatch();
         this.miningLandingWaitTimer = new Stopwatch();
         this.miningIdleLogTimer = new Stopwatch();
         this.forwardWalkTarget = null;
         this.forwardWalkAttempts = 0;
         this.anarchyTransitionStartDimension = "";
         this.saveReturnAnarchyDigits = "";
         this.currentAnarchyDigits = "";
         this.hubReturnAnarchyDigits = "";
         this.hubCommandAttemptLimit = 5;
         this.chorusResetTimer = new Stopwatch();
         this.workPointSearchTimer = new Stopwatch();
         this.workPointDistanceCheckTimer = new Stopwatch();
         this.survivalCheckDelayTimer = new Stopwatch();
         this.netherrackWarningTimer = new Stopwatch();
         this.ignitionClickTimer = new Stopwatch();
         this.inventoryRearrangementTimer = new Stopwatch();
         this.tntPlacementTimer = new Stopwatch();
      }
   }

   enum State {
      CHECK_OTHER_DEBRIS,
      SEARCH_BEST_POINT,
      WALK_FORWARD,
      MOVING_TO_POINT,
      FIND_TNT_POINT,
      PLACE_TNT,
      ACTIVE_TNT,
      FIND_SAVE_POINT,
      GOTO_SAVE_POINT,
      WAITING_BABAH,
      WAITING_HUB,
      SEARCH_DEBRIS,
      MINING_DEBRIS,
      BACK_TO_SAVED_POINT,
      EAT_FOOD,
      USE_POTION,
      EAT_CHORUS,
      CHORUS_WAIT_TP,
      CHORUS_RESET,
      WAITING_RTP,
      WAITING_SFO_TNT,
      SAVE_WAIT_ANARCHY,
      SAVE_FIND_CHEST,
      SAVE_DEPOSIT,
      SAVE_RETURN;
   }

   private static class UseItem {
      final InteractionHand hand;
      final long durationMillis;
      boolean active;

      UseItem(InteractionHand hand, long durationMillis) {
         this.hand = hand;
         this.durationMillis = durationMillis;
         this.active = false;
      }
   }
}
