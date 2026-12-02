package britva.client.module.impl.player;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.utils.BetterBlockPos;
import baritone.behavior.LookBehavior;
import britva.client.BritvaClient;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.setting.TextSetting;
import britva.client.util.movement.MovementDirectionUtils;
import britva.client.util.rotation.SmoothRotationHandler;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import sg.BeaconApproachPosition;
import sg.ServerEventPhase;
import sg.LazyValue;
import sg.EventLootFlightRotation;
import sg.ClientTraceLog;
import sg.SessionBlockRaycast;
import sg.EventLootCoordination;
import sg.ServerEvent;
import sg.ServerEventLootTier;
import sg.ServerEventKind;
import sg.WorldLineQuads;
import sg.DisabledTelegramSender;
import sg.FunTimeApiClient;
import sg.NeuralRotationSmoother;
import sg.AnarchyServerNames;
import sg.StorageTargetSearch;
import sg.ServerEventChatParser;
import sg.AuctionPurchaseRules;
import sg.SessionResourcePackState;
import sg.EventLootInventoryRules;
import sg.EventLootJunkFilter;
import sg.InventorySnapshotRecovery;
import com.mojang.blaze3d.vertex.BufferUploader;

public class AutoEventLoot extends Module {
   public static final sg.LazyValue<AutoEventLoot> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoEventLoot.class));
   private final ModeSetting searchMode;
   private final MultiSelectSetting selectedEventKinds;
   private final TextSetting storageAnarchyCommand;
   private final ModeSetting fireworkFlightLevel;
   private final MultiSelectSetting additionalFunctions;
   private final BooleanSetting showHomePoint;
   private final SliderSetting appleHealthThreshold;
   private final ModeSetting takeoffMode;
   private final SliderSetting beaconTakeoffDelaySeconds;
   private final SliderSetting meteorTakeoffDelaySeconds;
   private static final long[][] EVENT_PAUSE_WINDOWS_SECONDS = new long[][]{
      {AutoEventLoot.LONG_EVENT_WINDOW_MIN_SECONDS, AutoEventLoot.LONG_EVENT_WINDOW_MAX_SECONDS, AutoEventLoot.LONG_EVENT_WINDOW_BASE_SECONDS}, {AutoEventLoot.SHORT_EVENT_WINDOW_MIN_SECONDS, AutoEventLoot.SHORT_EVENT_WINDOW_MAX_SECONDS, AutoEventLoot.SHORT_EVENT_WINDOW_BASE_SECONDS}, {1L, AutoEventLoot.IMMINENT_EVENT_WINDOW_MAX_SECONDS, 0L}
   };
   private static final long longValue56 = 60L;
   private static final long longValue54 = 120L;
   private static final long longValue58 = 160000L;
   private static final long longValue53 = 400000L;
   private static final long longValue48 = 8000L;
   private static final long longValue41 = 500L;
   private static final double н = 60.0;
   private static final int intValue12 = 25;
   private static final int intValue7 = 30;
   private static final int intValue8 = 70;
   private static final double к = 5.0;
   private static final double р = 10.0;
   private static final double й = 1.5;
   private static final double в = 3.0;
   private static final float Й = 75.0F;
   private static final float floatValue9 = 55.0F;
   private static final double Ф = 1.9;
   private static final float floatValue8 = 25.0F;
   private static final float floatValue10 = -30.0F;
   private static final float floatValue7 = 45.0F;
   private static final double ш = 45.0;
   private static final double ж = 12.0;
   private static final double I = 0.15;
   private static final long longValue62 = 500L;
   private static final long longValue51 = 1500L;
   private static final long longValue35 = 12000L;
   private static final long longValue40 = 450L;
   private static final long longValue3 = 6000L;
   private static final long longValue61 = 8000L;
   private static final long longValue47 = 30000L;
   private static final long longValue57 = 17000L;
   private static final long longValue50 = 220L;
   private static final int intValue = 160;
   private static final long longValue52 = 40000L;
   private static final long longValue67 = 4000L;
   private static final int[][] POPULATION_TAKEOFF_DELAYS_MILLIS = new int[][]{{230, 0}, {170, 500}, {140, 900}, {100, 1200}, {60, 1500}, {40, 2000}};
   private static final double К = 64.0;
   private static final double doubleValue = 2.0;
   private static final int intValue15 = 8;
   private static final long longValue5 = 3000L;
   private static final long longValue49 = 1000L;
   private static final long longValue55 = 3000L;
   private static final long longValue42 = 3000L;
   private static final long longValue43 = 25000L;
   private static final long longValue64 = 8000L;
   private static final long longValue65 = 24000L;
   private static final long longValue46 = 20000L;
   private static final long longValue38 = 17000L;
   private static final long longValue66 = 11000L;
   private static final int intValue9 = 15;
   private static final int intValue14 = 8;
   private static final long longValue59 = 15000L;
   private static final long longValue6 = 2000L;
   private static final long longValue63 = 250L;
   private static final long longValue39 = 700L;
   private static final double ц = 5.0;
   private static final int intValue11 = 12;
   private static final long longValue44 = 350L;
   private static final long longValue36 = 1000L;
   private static final float floatValue5 = 2.0F;
   private static final double а = 4.0;
   private static final long longValue37 = 10000L;
   private static final int intValue13 = 3;
   private static final long longValue34 = 500L;
   private static final long longValue60 = 120000L;
   private static final long longValue45 = 400000L;
   private static final int intValue16 = 500;
   private static final int intValue2 = 200;
   private static final int intValue10 = 3000;
   private static final int л = 300;
   private static final long У = 12000L;
   private static final double о = 250.0;
   private static final long longValue33 = 60000L;
   private static final int Х = 9;
   private static final long longValue4 = 360000L;
   private static final Map<Object, AutoEventLoot.State> sessionStates = new WeakHashMap<>();
   private static Object sessionKey;
   private AutoEventLoot.State state;
   private static final long 衣 = 5000L;
   private static final int Ц = 2;
   private static final int ъ = 3;
   private static final long Ъ = 5000L;
   private static final long Ч = 6000L;
   private static final long п = 30000L;
   private static volatile boolean apiScanPending;
   private static volatile int apiScanGeneration;
   private static final Map<Object, Queue<String>> chatLinesByOwner = new ConcurrentHashMap<>();
   private static final int Э = 128;
   private static final float floatValue4 = -90.0F;
   private static final float floatValue11 = 1.0F;
   private static final long Р = 30000L;
   private static final long М = 100L;
   private static final long б = 400L;
   private static final long Г = 300L;
   private static final long Е = 4000L;
   private static final int Д = 120;
   private static final long ю = 2000L;
   private static final long Т = 25000L;
   private static final long Н = 40000L;
   private static final long И = 1040L;
   private static final int 弟 = 2;
   private static final double е = 3.0;
   private static final float floatValue6 = 25.0F;
   private static final int т = 3;
   private static final double и = 0.1;
   private static final long А = 30L;
   private static final float floatValue3 = 16.0F;
   private static final long Я = 1800L;
   private static final long O = 3000L;
   private static final int intValue3 = 5;
   private static final int щ = 4;
   private static final long ф = 4000L;
   private static final long ы = 3000L;
   private static final double 诶 = 28.0;
   private static final int Ж = 45;
   private static final long ь = 1500L;
   private static final double doubleValue2 = 30.0;
   private static final int Щ = 24;
   private static final int l = 32;
   private static final int В = 3;
   private static final int intValue6 = 70;
   private static final int х = 6;
   private static final long 必 = 2000L;
   private static final long longValue = 22000L;
   private static final int Ы = 7;
   private static final long с = 2000L;
   private static final long у = 3000L;
   private static final double г = 3.0;
   private static final long longValue2 = 90000L;
   private static final String JUNK_DISCARD_FUNCTION = "Очистка мусора";
   private static final String APPLE_FUNCTION = "Хавать чарку";
   private static final String TOTEM_FUNCTION = "Юзать тотем";
   private static final String MODULE_NAME = "AutoEventLoot";
   private static final String MODULE_DESCRIPTION = "Лутает маяки и метеориты";
   private static final String SEARCH_SETTING_LABEL = "Поиск";
   private static final String DEFAULT_ANARCHY_SEARCH_MODE = "По анкам";
   private static final String ANARCHY_SEARCH_MODE = "По анкам";
   private static final String API_SEARCH_MODE = "Ивенты";
   private static final String EVENT_KINDS_SETTING_LABEL = "Ивенты";
   private static final String BEACON_OPTION = "Маяк";
   private static final String METEOR_OPTION = "Метеорит";
   private static final String STORAGE_ANARCHY_SETTING_LABEL = "Анархия сейва";
   private static final String DEFAULT_STORAGE_ANARCHY_COMMAND = "/an215";
   private static final String FIREWORK_LEVEL_SETTING_LABEL = "Уровень фейерверков";
   private static final String DEFAULT_FIREWORK_LEVEL = "4";
   private static final String FIREWORK_LEVEL_FOUR_OPTION = "4";
   private static final String FIREWORK_LEVEL_THREE_OPTION = "3";
   private static final String FIREWORK_LEVEL_TWO_OPTION = "2";
   private static final String FIREWORK_LEVEL_ONE_OPTION = "1";
   private static final String ADDITIONAL_FUNCTIONS_SETTING_LABEL = "Доп функции";
   private static final String JUNK_DISCARD_OPTION = "Очистка мусора";
   private static final String APPLE_OPTION = "Хавать чарку";
   private static final String TOTEM_OPTION = "Юзать тотем";
   private static final String SHOW_HOME_POINT_SETTING_LABEL = "Показывать точку дома";
   private static final String APPLE_HEALTH_SETTING_LABEL = "Хп для чарки";
   private static final float DEFAULT_APPLE_HEALTH = 16.0F;
   private static final float MIN_APPLE_HEALTH = 8.0F;
   private static final float MAX_APPLE_HEALTH = 16.0F;
   private static final String TAKEOFF_SETTING_LABEL = "Взлёт";
   private static final String DEFAULT_TAKEOFF_MODE = "Таймер";
   private static final String TIMER_TAKEOFF_MODE = "Таймер";
   private static final String AUTO_TAKEOFF_MODE = "Автомат";
   private static final String BEACON_TAKEOFF_SETTING_LABEL = "Взлёт для маяка";
   private static final float MAX_BEACON_TAKEOFF_SECONDS = 4.0F;
   private static final float BEACON_TAKEOFF_STEP_SECONDS = 0.5F;
   private static final String METEOR_TAKEOFF_SETTING_LABEL = "Взлёт для метеора";
   private static final float MAX_METEOR_TAKEOFF_SECONDS = 4.0F;
   private static final float METEOR_TAKEOFF_STEP_SECONDS = 0.5F;
   private static final String JUNK_DISCARD_VISIBILITY_OPTION = "Очистка мусора";
   private static final String APPLE_HEALTH_VISIBILITY_OPTION = "Хавать чарку";
   private static final String EVENT_ITEM_NAME_FRAGMENT = "ивент";
   private static final String BEACON_ITEM_NAME_FRAGMENT = "маяк";
   private static final String METEOR_ITEM_NAME_FRAGMENT = "метеорит";
   private static final String LOOT_ITEM_NAME_FRAGMENT = "лут";
   private static final String EVENT_ITEM_ENGLISH_NAME_FRAGMENT = "event";
   private static final String BEACON_ENABLE_OPTION = "Маяк";
   private static final String METEOR_ENABLE_OPTION = "Метеорит";
   private static final String EVENT_SELECTION_REQUIRED_MESSAGE = "§c[Ивенты] Выбери хотя бы один ивент в настройках";
   private static final String ENABLED_SCAN_MESSAGE = "включён, обхожу анархии";
   private static final String DISABLED_MESSAGE = "выключен";
   private static final String OWNER_GRANTED_SCAN_MESSAGE = "выдан аккаунту, обхожу анархии";
   private static final long UNKNOWN_NEXT_EVENT_SECONDS = -1L;
   private static final long UNKNOWN_SCAN_REPLY_SECONDS = -1L;
   private static final long MIN_CANDIDATE_LEAD_MILLIS = 120000L;
   private static final String API_CANDIDATE_SEARCH_MODE = "Ивенты";
   private static final long CANDIDATE_MILLIS_PER_SECOND = 1000L;
   private static final int UNSET_UPCOMING_CLAIM_COUNT = Integer.MAX_VALUE;
   private static final long MIN_UPCOMING_PAUSE_MILLIS = 1000L;
   private static final long UPCOMING_EVENT_RECHECK_BUFFER_MILLIS = 5000L;
   private static final double DELAYED_SCAN_RETRY_MILLIS = 1100.0;
   private static final long MIN_ANARCHY_JOIN_INTERVAL_MILLIS = 3000L;
   private static final long UNSPECIFIED_ANARCHY_POLL_MILLIS = 6000L;
   private static final long FIRST_ANARCHY_ARRIVAL_POLL_MILLIS = 20000L;
   private static final long RETRY_ANARCHY_ARRIVAL_POLL_MILLIS = 5000L;
   private static final String UNCHANGED_WORLD_ARRIVAL_CONTEXT = "мир не сменился";
   private static final long CHANGED_WORLD_ARRIVAL_GRACE_MILLIS = 450L;
   private static final String CHANGED_WORLD_ARRIVAL_CONTEXT = "мир сменился";
   private static final String HUB_LOCATION_DESCRIPTION = "в хабе";
   private static final String ANARCHY_SCOREBOARD_PREFIX = "Анархия-";
   private static final String ANARCHY_SCOREBOARD_SPLIT_PREFIX = "Анархия-";
   private static final String NON_DIGIT_SCOREBOARD_PATTERN = "\\D";
   private static final int UNSET_EVENT_PRIORITY = Integer.MAX_VALUE;
   private static final int UNSET_CANDIDATE_CLAIM_COUNT = Integer.MAX_VALUE;
   private static final long METEOR_OPEN_OFFSET_MILLIS = 6000L;
   private static final long CHAT_EVENT_MILLIS_PER_SECOND = 1000L;
   private static final String ANARCHY_SERVER_NAME_PREFIX = "anarchy";
   private static final String ANARCHY_SERVER_PREFIX_FOR_LENGTH = "anarchy";
   private static final String NON_DIGIT_SERVER_PATTERN = "[^0-9]+";
   private static final long API_SCAN_CLAIM_MILLIS = 30000L;
   private static final String NO_REACHABLE_EVENTS_PAUSE_REASON = "ивентов в досягаемости нет";
   private static final long NO_EVENTS_PAUSE_MILLIS = 160000L;
   private static final String REQUEST_API_EVENTS_MESSAGE = "спрашиваю базу ивентов";
   private static final String API_EVENT_KIND_FILTER = "all";
   private static final String API_EVENT_SERVER_FILTER = "all";
   private static final long API_EVENT_MILLIS_PER_SECOND = 1000L;
   private static final long API_METEOR_OPEN_OFFSET_MILLIS = 6000L;
   private static final String NON_DIGIT_STORAGE_ANARCHY_PATTERN = "\\D+";
   private static final String INVALID_STORAGE_ANARCHY_LOG_KEY = "сейв-анка";
   private static final String UNKNOWN_STORAGE_ANARCHY_LOG_KEY = "сейв-анка";
   private static final String JOIN_RATE_LIMIT_FRAGMENT = "слишком быстро";
   private static final long MAX_JOIN_BACKOFF_MILLIS = 12000L;
   private static final long INITIAL_JOIN_BACKOFF_MILLIS = 1500L;
   private static final String SERVER_UNAVAILABLE_FRAGMENT = "недоступен";
   private static final String ALREADY_CONNECTED_FRAGMENT = "уже подключены к этому серверу";
   private static final String KICKED_FRAGMENT = "кикнут";
   private static final String SERVER_FULL_FRAGMENT = "Сервер заполнен";
   private static final String DEATH_CHAT_FRAGMENT = "Вы погибли";
   private static final String DEATH_CHAT_ALTERNATE_FRAGMENT = "Помянем";
   private static final String COMMAND_WAIT_FRAGMENT = "Подождите";
   private static final String COMMAND_DELAY_FRAGMENT = "задержк";
   private static final String COMMAND_FAILURE_FRAGMENT = "не удалось";
   private static final String DELAY_RESPONSE_STATUS_FRAGMENT = "Статус:";
   private static final String DELAY_RESPONSE_OPEN_FRAGMENT = "открыт";
   private static final long UNKNOWN_EVENT_STATUS_SECONDS = -1L;
   private static final String SCAN_STATUS_FRAGMENT = "Статус:";
   private static final String SCAN_CLOSED_STATUS_FRAGMENT = "закрыт";
   private static final String SCAN_OPEN_STATUS_FRAGMENT = "открыт";
   private static final long MIN_SCANNED_EVENT_LEAD_SECONDS = 120L;
   private static final long UNKNOWN_PARSED_STATUS_SECONDS = -1L;
   private static final String OWNER_MISMATCH_LOG_KEY = "владение";
   private static final String OWNER_MISMATCH_CLEAR_LOG_KEY = "владение";
   private static final String CURSOR_CLEAR_LOG_KEY = "курсор";
   private static final String API_SCAN_MODE = "Ивенты";
   private static final String OTHER_WORKERS_PAUSE_REASON = "волну ждут остальные";
   private static final double SCAN_HUB_ADVANCE_DELAY_MILLIS = 1100.0;
   private static final double SCAN_JOIN_RETRY_DELAY_MILLIS = 6000.0;
   private static final String SCAN_DELAY_QUERY_COMMAND = "event delay";
   private static final long UNKNOWN_SCAN_QUERY_SECONDS = -1L;
   private static final long SCAN_REPLY_QUIET_MILLIS = 500L;
   private static final long SCAN_REPLY_TIMEOUT_MILLIS = 8000L;
   private static final long SHARED_PAUSE_MILLIS_PER_SECOND = 1000L;
   private static final long SCAN_PAUSE_MILLIS_PER_SECOND = 1000L;
   private static final double OTHER_SCANNERS_WAIT_MILLIS = 60000.0;
   private static final String WAIT_FOR_OTHER_SCANNERS_MESSAGE = "свою часть прошёл, жду остальных";
   private static final String EMPTY_SCAN_ROUND_PAUSE_REASON = "круг впустую";
   private static final String PACK_TELEPORT_MENU_TITLE = "0A1B2z2C";
   private static final String VANILLA_TELEPORT_MENU_TITLE = "Случайная телепортация";
   private static final double TELEPORT_BUTTON_WAIT_MILLIS = 3000.0;
   private static final String EMPTY_TELEPORT_BUTTON_DESCRIPTION = "пусто";
   private static final long TELEPORT_BUTTON_RETRY_MILLIS = 1000L;
   private static final long TELEPORT_BUTTON_CLICK_BASE_MILLIS = 220L;
   private static final String RANDOM_TELEPORT_COMMAND = "rtp";
   private static final long QUICK_RANDOM_TELEPORT_GRACE_MILLIS = 4000L;
   private static final long TELEPORT_MENU_TIMEOUT_BASE_MILLIS = 3000L;
   private static final long TELEPORT_MENU_TIMEOUT_PING_MULTIPLIER = 2L;
   private static final String TELEPORT_MENU_TIMEOUT_MESSAGE = "меню телепорта не открылось — повторяю /rtp";
   private static final long TELEPORT_MENU_RETRY_MILLIS = 1000L;
   private static final double PREPARE_TELEPORT_RETRY_DELAY_MILLIS = 800.0;
   private static final double PREPARE_TAKEOFF_DELAY_MILLIS = 2000.0;
   private static final String PREPARED_TAKEOFF_MESSAGE = "телепорт готов, взлетаю";
   private static final double HOME_RENDER_HORIZONTAL_TOLERANCE = 1.5;
   private static final double HOME_RENDER_VERTICAL_TOLERANCE = 3.0;
   private static final float READY_HOME_COLOR_RED = 0.35F;
   private static final float READY_HOME_COLOR_BLUE = 0.45F;
   private static final float READY_HOME_COLOR_ALPHA = 0.9F;
   private static final float PENDING_HOME_COLOR_ALPHA = 0.7F;
   private static final double HOME_LINE_WIDTH = 2.0;
   private static final double HOME_BOX_MIN_X_OFFSET = 1.5;
   private static final double HOME_BOX_MIN_Y_OFFSET = 3.0;
   private static final double HOME_BOX_MIN_Z_OFFSET = 1.5;
   private static final double HOME_BOX_MAX_X_OFFSET = 1.5;
   private static final double HOME_BOX_MAX_Y_OFFSET = 3.0;
   private static final double HOME_BOX_MAX_Z_OFFSET = 1.5;
   private static final float HOME_VERTICAL_LINE_ALPHA = 0.35F;
   private static final double HOME_VERTICAL_LINE_MIN_Y_OFFSET = 3.0;
   private static final double EVENT_CROSS_MIN_X_OFFSET = 0.5;
   private static final double EVENT_CROSS_MAX_X_OFFSET = 0.5;
   private static final double EVENT_CROSS_MIN_Z_OFFSET = 0.5;
   private static final double EVENT_CROSS_MAX_Z_OFFSET = 0.5;
   private static final long TAKEOFF_TIMEOUT_MILLIS = 30000L;
   private static final long TAKEOFF_EQUIPMENT_DELAY_MILLIS = 1200L;
   private static final String TAKEOFF_EQUIPMENT_CONTEXT = "взлёт";
   private static final float TAKEOFF_PITCH = -90.0F;
   private static final float CRUISE_CLIMB_PITCH = -40.0F;
   private static final double CRUISE_APPROACH_DISTANCE = 60.0;
   private static final double MAX_ACCEPTED_FLIGHT_SPEED = 1.9;
   private static final String BRAKE_CLEAR_LOG_KEY = "brake";
   private static final String BRAKE_LOG_KEY = "brake";
   private static final String BRAKE_MESSAGE = "разогнался сверх принимаемого — выравниваюсь";
   private static final float BRAKE_PITCH_CAP = 45.0F;
   private static final long MIN_BRAKE_ROCKET_INTERVAL_MILLIS = 400L;
   private static final long BRAKE_ROCKET_INTERVAL_REDUCTION_MILLIS = 100L;
   private static final double APPROACH_HEIGHT_OFFSET = 70.0;
   private static final float APPROACH_PITCH_CAP = 55.0F;
   private static final double APPROACH_FAST_ROTATION_DISTANCE = 45.0;
   private static final double APPROACH_SLOW_ROTATION_DISTANCE = 12.0;
   private static final double APPROACH_HORIZONTAL_TOLERANCE = 5.0;
   private static final double APPROACH_VERTICAL_TOLERANCE = 10.0;
   private static final double APPROACH_STALL_SPEED = 0.15;
   private static final double APPROACH_STALL_ROCKET_DELAY_MILLIS = 500.0;
   private static final String APPROACH_STALL_ROCKET_MESSAGE = "заход застопился, подталкиваю ракетой";
   private static final double APPROACH_CLIMB_HEIGHT_THRESHOLD = 10.0;
   private static final double APPROACH_ACCELERATION_DISTANCE = 10.0;
   private static final double APPROACH_ACCELERATION_SPEED = 1.46;
   private static final float DIVE_PITCH_CAP = 75.0F;
   private static final double DIVE_FAST_ROTATION_DISTANCE = 45.0;
   private static final double DIVE_SLOW_ROTATION_DISTANCE = 12.0;
   private static final double DIVE_HORIZONTAL_TOLERANCE = 1.5;
   private static final double DIVE_VERTICAL_TOLERANCE = 3.0;
   private static final long QUICK_RETURN_LEAD_MILLIS = 40000L;
   private static final float HOME_SET_PITCH = -30.0F;
   private static final String SET_HOME_COMMAND = "sethome";
   private static final String HOME_POSITION_TRACE_FORMAT = "дом: промах %.2f по горизонтали, %.2f по высоте, скорость %.2f";
   private static final String QUICK_RETURN_COMMAND = "rtp";
   private static final String ESCAPE_SPAWN_COMMAND = "spawn";
   private static final String HOME_FIXED_CHAT_MESSAGE = "§a[Ивенты] Точка закреплена, жду открытия";
   private static final String QUICK_RETURN_TRACE_DESCRIPTION = "срочно /rtp";
   private static final String SPAWN_ESCAPE_TRACE_DESCRIPTION = "ушёл на спавн";
   private static final double DIVE_REAPPROACH_HEIGHT_MARGIN = 3.0;
   private static final String DIVE_REAPPROACH_MESSAGE = "промахнулся, второй заход";
   private static final double ESCAPE_ANGLE_PI = Math.PI;
   private static final double ESCAPE_ANGLE_MULTIPLIER = 2.0;
   private static final double MIN_ESCAPE_RADIUS = 200.0;
   private static final double ESCAPE_RADIUS_RANGE = 300.0;
   private static final double MIN_ESCAPE_X = -3000.0;
   private static final double MAX_ESCAPE_X = 3000.0;
   private static final double MIN_ESCAPE_Z = -3000.0;
   private static final double MAX_ESCAPE_Z = 3000.0;
   private static final double ESCAPE_FLIGHT_Y = 300.0;
   private static final double ESCAPE_HOME_DISTANCE = 250.0;
   private static final double ESCAPE_HOME_TIMEOUT_MILLIS = 12000.0;
   private static final long ESCAPE_EQUIPMENT_WAIT_MILLIS = 8000L;
   private static final String KEEP_ELYTRA_ESCAPE_MESSAGE = "остаюсь в элитре";
   private static final String WEAR_CHESTPLATE_ESCAPE_MESSAGE = "переодеваюсь в нагрудник";
   private static final long ESCAPE_CHESTPLATE_SWAP_DELAY_MILLIS = 1500L;
   private static final String ESCAPE_CHESTPLATE_SWAP_CONTEXT = "перед хабом";
   private static final String ESCAPE_DELAY_QUERY_COMMAND = "event delay";
   private static final double ESCAPE_DELAY_REPLY_WAIT_MILLIS = 1200.0;
   private static final long RETURN_FROM_ESCAPE_LEAD_MILLIS = 30000L;
   private static final long ESCAPE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String ESCAPE_HUB_COMMAND = "hub";
   private static final double WAIT_HUB_RETRY_MILLIS = 5000.0;
   private static final String WAIT_HUB_COMMAND = "hub";
   private static final long RETURN_LEAD_MILLIS = 30000L;
   private static final long ABANDON_OVERDUE_EVENT_THRESHOLD_MILLIS = -120000L;
   private static final long OVERDUE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long RETURN_INITIAL_DELAY_QUERY_LEAD_MILLIS = 25000L;
   private static final String RETURN_DELAY_QUERY_COMMAND = "event delay";
   private static final double RETURN_DELAY_REPLY_WAIT_MILLIS = 1500.0;
   private static final long RETURN_EAT_START_LEAD_MILLIS = 24000L;
   private static final long RETURN_EAT_END_LEAD_MILLIS = 20000L;
   private static final long RETURN_RANDOM_TELEPORT_LEAD_MILLIS = 17000L;
   private static final long RETURN_JUNK_DISCARD_MAX_LEAD_MILLIS = 17000L;
   private static final long RETURN_JUNK_DISCARD_MIN_LEAD_MILLIS = 11000L;
   private static final double RETURN_GROUND_CLEARANCE_THRESHOLD = 2.0;
   private static final long RETURN_EQUIPMENT_RESET_LEAD_MILLIS = 8000L;
   private static final long RETURN_ELYTRA_SWAP_DELAY_MILLIS = 1500L;
   private static final String RETURN_ELYTRA_SWAP_CONTEXT = "возврат";
   private static final long RETURN_HOME_TELEPORT_LEAD_MILLIS = 8000L;
   private static final String RETURN_FINAL_DELAY_QUERY_COMMAND = "event delay";
   private static final double RETURN_FINAL_DELAY_REPLY_WAIT_MILLIS = 1500.0;
   private static final String QUICK_RETURN_FINAL_DELAY_QUERY_COMMAND = "event delay";
   private static final String RETURN_TELEPORT_WAIT_LOG_KEY = "возврат";
   private static final String RETURN_NO_PEARL_MESSAGE = "жемчуга нет — на ивент без эвакуации не лечу";
   private static final String RETURN_HOME_COMMAND = "home";
   private static final String RETURN_HOME_TAKEOFF_MESSAGE = "дома, взлетаю";
   private static final String BEACON_TAKEOFF_TRACE_KIND = "маяка";
   private static final String METEOR_TAKEOFF_TRACE_KIND = "метеора";
   private static final String HOVER_AUTO_TAKEOFF_MODE = "Автомат";
   private static final float TAKEOFF_MILLIS_PER_SECOND = 1000.0F;
   private static final double HOVER_HEIGHT_CEILING_OFFSET = 120.0;
   private static final float HOVER_PITCH = -90.0F;
   private static final String HOVER_TAKEOFF_PAUSE_LOG_KEY = "взлёт";
   private static final long HOVER_ESTIMATED_OPEN_LEAD_MILLIS = 1040L;
   private static final long HOVER_PEARL_DELAY_MILLIS = 400L;
   private static final String UNKNOWN_BOSS_BAR_SPEED_DESCRIPTION = "скорость не замерена";
   private static final long HOVER_OVERDUE_OPEN_MILLIS = 40000L;
   private static final long HOVER_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long HOVER_NO_BOSS_BAR_GRACE_MILLIS = 2000L;
   private static final String NO_BOSS_BAR_PEARL_MESSAGE = "полоски нет, ивент уже идёт — кидаю жемчуг сразу";
   private static final double NO_BOSS_BAR_ANARCHY_RETRY_MILLIS = 25000.0;
   private static final String NO_BOSS_BAR_RESCAN_REASON = "полоска ивента так и не появилась";
   private static final long HOVER_CHEST_SWAP_TIMEOUT_MILLIS = 300L;
   private static final double HOVER_CHEST_SWAP_DELAY_MILLIS = 1500.0;
   private static final String MISSING_BOSS_BAR_TRACE_SUFFIX = " (полоска пропала)";
   private static final String HOVER_CHEST_SWAP_LOG_KEY = "свап";
   private static final String PEARL_THROWN_MESSAGE = "жемчуг брошен — иду разбирать";
   private static final long HOVER_NO_PEARL_TIMEOUT_MILLIS = 4000L;
   private static final String HOVER_NO_PEARL_REASON = "жемчуга нет — без эвакуации на сундуки не иду";
   private static final String NO_SCREEN_TRACE_DESCRIPTION = "нет";
   private static final String EMPTY_MAIN_HAND_TRACE_DESCRIPTION = "пусто";
   private static final long INTERRUPTED_ITEM_USE_ELAPSED_MILLIS = 4001L;
   private static final long STUCK_ITEM_USE_TIMEOUT_MILLIS = 3000L;
   private static final double MAX_EVENT_PEARL_DISTANCE = 64.0;
   private static final String PEARL_LEFT_EVENT_LOG_KEY = "увели";
   private static final long UNKNOWN_BOSS_BAR_ESTIMATE = -1L;
   private static final long UNKNOWN_BOSS_BAR_ELAPSED_ESTIMATE = -1L;
   private static final double JUNK_VIEW_RAY_LENGTH_X = 3.0;
   private static final double JUNK_VIEW_RAY_LENGTH_Y = 3.0;
   private static final double JUNK_VIEW_RAY_LENGTH_Z = 3.0;
   private static final String JUNK_VIEW_CLEAR_LOG_KEY = "бросок";
   private static final String JUNK_VIEW_BLOCKED_LOG_KEY = "бросок";
   private static final String JUNK_VIEW_BLOCKED_MESSAGE = "впереди стена — доворачиваю, чтобы мусор не падал под ноги";
   private static final float JUNK_VIEW_YAW_STEP = 25.0F;
   private static final double EVENT_PEARL_WARNING_DISTANCE = 8.0;
   private static final String PEARL_OUTSIDE_EVENT_WARNING = " — ЭТО НЕ ИВЕНТ";
   private static final float JUMP_READY_PITCH = -90.0F;
   private static final String JUMP_PITCH_WAIT_LOG_KEY = "нос";
   private static final String JUMP_PITCH_WAIT_MESSAGE = "жду, пока нос встанет вертикально, потом прыгаю";
   private static final String JUMP_PITCH_READY_CLEAR_KEY = "нос";
   private static final double TAKEOFF_FALL_VELOCITY = -0.35;
   private static final double TAKEOFF_HEIGHT_THRESHOLD = 0.1;
   private static final String TAKEOFF_VELOCITY_FORMAT = "%.3f";
   private static final String TAKEOFF_HEIGHT_FORMAT = "%.2f";
   private static final long TAKEOFF_INITIAL_RESPONSE_GRACE_MILLIS = 30L;
   private static final float TAKEOFF_RETRY_PITCH = -90.0F;
   private static final long MIN_GLIDE_REQUEST_RETRY_MILLIS = 150L;
   private static final long GLIDE_REQUEST_PING_MULTIPLIER = 2L;
   private static final long GLIDE_REQUEST_PING_BUFFER_MILLIS = 100L;
   private static final String GLIDE_REQUEST_FAILURE_LOG_KEY = "срыв";
   private static final String GLIDE_REQUEST_FAILURE_MESSAGE = "элитра не раскрывается в воздухе — продолжаю просить, падать нельзя";
   private static final String GLIDE_REQUEST_READY_CLEAR_KEY = "срыв";
   private static final float INITIAL_ROCKET_PITCH = -90.0F;
   private static final long ROCKET_THRUST_CHECK_DELAY_MILLIS = 500L;
   private static final double MIN_ROCKET_SPEED_INCREASE = 0.05;
   private static final String PREVIOUS_ROCKET_SPEED_FORMAT = "%.2f";
   private static final String CURRENT_ROCKET_SPEED_FORMAT = "%.2f";
   private static final float MAX_TAKEOFF_ROCKET_PITCH = 25.0F;
   private static final String ROCKET_PITCH_WAIT_LOG_KEY = "ракета";
   private static final String ROCKET_PITCH_WAIT_MESSAGE = "нос вниз — жду подъёма, чтобы не воткнуться";
   private static final String ROCKET_PITCH_READY_CLEAR_KEY = "ракета";
   private static final long LOOT_CHESTPLATE_SWAP_DELAY_MILLIS = 1500L;
   private static final String LOOT_CHESTPLATE_SWAP_CONTEXT = "на ивенте";
   private static final long MAX_LOOT_DURATION_MILLIS = 15000L;
   private static final long LOOT_FINISH_QUIET_MILLIS = 2000L;
   private static final String LOOT_FINISHED_REASON = "отлутал";
   private static final double LOOT_AIRBORNE_TRACE_INTERVAL_MILLIS = 2000.0;
   private static final String LOOT_AIRBORNE_CLEAR_LOG_KEY = "сбор";
   private static final String LOOT_COUNTDOWN_STARTED_MESSAGE = "в сундуке появилась добыча, отсчёт сбора пошёл";
   private static final long EMPTY_LOOT_CHEST_GRACE_MILLIS = 700L;
   private static final String LOOT_EATING_PAUSE_LOG_KEY = "еда-пауза";
   private static final String LOOT_EATING_PAUSE_MESSAGE = "жую чарку — разбор сундука подождёт";
   private static final String LOOT_EATING_CLEAR_KEY = "еда-пауза";
   private static final double LOOT_PROGRESS_TRACE_INTERVAL_MILLIS = 2000.0;
   private static final float MAX_JUNK_THROW_PITCH = 3.0F;
   private static final double JUNK_DISCARD_INTERVAL_MILLIS = 250.0;
   private static final double EXCESS_STACK_THROW_INTERVAL_MILLIS = 250.0;
   private static final float DEFAULT_APPLE_HEALTH_FALLBACK = 16.0F;
   private static final long APPLE_USE_CONTINUE_GRACE_MILLIS = 3000L;
   private static final double APPLE_USE_RETRY_INTERVAL_MILLIS = 4000.0;
   private static final String APPLE_SCREEN_CLOSE_LOG_KEY = "чарка-окно";
   private static final String APPLE_SCREEN_CLOSE_MESSAGE = "закрываю сундук, чтобы чарка дожевалась";
   private static final String APPLE_SCREEN_CLOSED_CLEAR_KEY = "чарка-окно";
   private static final long APPLE_USE_HOLD_MILLIS = 1800L;
   private static final double APPLE_THREAT_DISTANCE_SQUARED = 25.0;
   private static final double CARROT_INTERACTIVE_RAY_RANGE = 4.5;
   private static final String CARROT_LOOK_AWAY_LOG_KEY = "еда";
   private static final String CARROT_LOOK_AWAY_MESSAGE = "прицел на открываемом блоке — увожу взгляд, потом ем";
   private static final float CARROT_LOOK_AWAY_PITCH = -35.0F;
   private static final String CARROT_VIEW_CLEAR_LOG_KEY = "еда";
   private static final long CARROT_USE_TIMEOUT_MILLIS = 3000L;
   private static final String CARROT_USE_TIMEOUT_LOG_KEY = "еда";
   private static final String CARROT_USE_TIMEOUT_MESSAGE = "морковь не жуётся — иду дальше, съем позже";
   private static final int UNSET_CHEST_CLAIM_COUNT = Integer.MAX_VALUE;
   private static final int UNSET_CHEST_HOPPER_PENALTY = Integer.MAX_VALUE;
   private static final double UNSET_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double WALK_CHEST_RESCAN_DELAY_MILLIS = 200.0;
   private static final double WALK_CHEST_PICKUP_RADIUS = 5.0;
   private static final String WALK_CHEST_PENDING_LOG_KEY = "дойти";
   private static final String WALK_CHEST_PENDING_MESSAGE = "иду ногами к сундуку, наводку не трогаю";
   private static final float UNKNOWN_LOOT_CHEST_ROTATION_ERROR = 999.0F;
   private static final double LOOT_CHEST_CLICK_DELAY_MILLIS = 350.0;
   private static final double LOOT_CHEST_SEARCH_DELAY_MILLIS = 200.0;
   private static final double LOOT_CHEST_PICKUP_RADIUS = 5.0;
   private static final double LOOT_CHEST_WALK_RADIUS = 30.0;
   private static final String WALK_CHEST_CHOSEN_LOG_KEY = "дойти";
   private static final String WALK_CHEST_MISSING_CLEAR_KEY = "дойти";
   private static final double LOOT_NO_CHEST_TRACE_INTERVAL_MILLIS = 2000.0;
   private static final String WALK_CHEST_FOUND_CLEAR_KEY = "дойти";
   private static final long LOOT_ALIGNED_CLICK_GRACE_MILLIS = 1000L;
   private static final double LOOT_ALIGNED_CLICK_DELAY_MILLIS = 350.0;
   private static final String LOOT_OBSTRUCTED_TRACE_SUFFIX = " (сквозь блоки)";
   private static final String NO_CROSSHAIR_PLAYER_DESCRIPTION = "нет игрока";
   private static final String CROSSHAIR_RANGE_FORMAT = "%.1f";
   private static final String CHEST_SAFE_HAND_LOG_KEY = "рука";
   private static final String EMPTY_SAFE_HAND_DESCRIPTION = "пусто";
   private static final String CHEST_CLICK_LOG_KEY = "клик";
   private static final long SAVE_TIMEOUT_MILLIS = 120000L;
   private static final String SAVE_TIMEOUT_REASON = "сейв не сложился за отведённое время — иду искать дальше";
   private static final String STORAGE_ANARCHY_REQUIRED_MESSAGE = "§c[Ивенты] Не указана анархия сейва — складывать некуда";
   private static final double SAVE_TRANSFER_DELAY_MILLIS = 500.0;
   private static final String SAVE_EATING_PAUSE_LOG_KEY = "еда-пауза-сейв";
   private static final String SAVE_EATING_PAUSE_MESSAGE = "жую чарку — склад подождёт";
   private static final String SAVE_EATING_CLEAR_KEY = "еда-пауза-сейв";
   private static final double PLAYER_ESCAPE_RADIUS_SQUARED = 784.0;
   private static final double PLAYER_ESCAPE_GOAL_INTERVAL_MILLIS = 1500.0;
   private static final double PLAYER_ESCAPE_DIRECTION_EPSILON = 0.1;
   private static final double PLAYER_ESCAPE_GOAL_DISTANCE_X = 45.0;
   private static final double PLAYER_ESCAPE_GOAL_DISTANCE_Z = 45.0;
   private static final double MAX_WALK_CHEST_DISTANCE_SQUARED = 900.0;
   private static final String WALK_CHEST_TOO_FAR_LOG_KEY = "дойти";
   private static final String DROWNING_ESCAPE_FINISHED_MESSAGE = "выбрался из воды, дышу";
   private static final String BARITONE_ROTATION_TAKEN_MESSAGE = "беру угол у баритона на сейв";
   private static final String BARITONE_ROTATION_RETURNED_MESSAGE = "возвращаю угол баритону";
   private static final String CURSOR_RETURN_LOG_KEY = "курсор";
   private static final String CURSOR_NO_SLOT_TRACE_SUFFIX = " — свободных слотов нет, выбрасываю";
   private static final String CURSOR_RETURN_TRACE_SUFFIX = " — кладу обратно";
   private static final String APPLE_RESERVED_MESSAGE = "отложил себе одну чарку";
   private static final String LOOT_SAVED_CHAT_MESSAGE = "§a[Ивенты] Всё сложено, ищу следующий ивент";
   private static final String SAVE_FINISHED_MESSAGE = "сейв закончен";
   private static final double RESTOCK_ACTION_DELAY_MILLIS = 500.0;
   private static final double RESTOCK_ROTATION_HOLD_MILLIS = 200.0;
   private static final double STORAGE_RESTOCK_SEARCH_RADIUS = 4.0;
   private static final double STORAGE_RESTOCK_SEARCH_TIMEOUT_MILLIS = 20000.0;
   private static final String STORAGE_RESTOCK_MISSING_MESSAGE = "склад не прогрузился за 20 с — ни таблички, ни бочки, ни сундука рядом не видно";
   private static final long STORAGE_RESTOCK_INITIAL_ELAPSED_MILLIS = 10000L;
   private static final double STORAGE_RESTOCK_OPEN_DELAY_MILLIS = 10000.0;
   private static final String STORAGE_RESTOCK_OPEN_FAILED_MESSAGE = "склад не открылся — ухожу как есть";
   private static final String ROCKET_RESTOCK_NAME = "ракеты";
   private static final String CARROT_RESTOCK_NAME = "морковь";
   private static final String PEARL_RESTOCK_NAME = "жемчуг";
   private static final double DURABILITY_PERCENT_MULTIPLIER = 100.0;
   private static final String CURSOR_RETURN_SLOT_LOG_KEY = "воронка";
   private static final String CURSOR_RETURN_SLOT_CHANGED_MESSAGE = "слот склада занят — кладу остаток в другой";
   private static final String TOTEM_STORAGE_EMPTY_MESSAGE = "в складе тотемов нет";
   private static final String TOTEM_INVENTORY_FULL_MESSAGE = "в инвентаре нет места под тотем";
   private static final String TOTEM_RESTOCKED_MESSAGE = "взял тотем из склада";
   private static final String APPLE_STORAGE_EMPTY_MESSAGE = "в складе чарок нет";
   private static final String APPLE_HOTBAR_FULL_MESSAGE = "в хотбаре нет места под чарку";
   private static final String APPLE_RESTOCKED_MESSAGE = "взял чарку из склада";
   private static final double OFFHAND_TOTEM_SWAP_DELAY_MILLIS = 1000.0;
   private static final String PLAIN_TOTEM_TRACE_SUFFIX = " (чистый)";
   private static final String ATTRIBUTE_TOTEM_TRACE_SUFFIX = " (с атрибутами)";
   private static final double SAVE_CHEST_ROTATION_HOLD_MILLIS = 200.0;
   private static final long SAVE_WORLD_LOAD_GRACE_MILLIS = 3000L;
   private static final String SAVE_WORLD_LOADING_LOG_KEY = "прогрузка";
   private static final String SAVE_WORLD_LOADING_MESSAGE = "жду прогрузки мира перед выбором сундука";
   private static final String SAVE_WORLD_LOADED_CLEAR_KEY = "прогрузка";
   private static final double SAVE_CHEST_SEARCH_RADIUS = 4.0;
   private static final String SAVE_HOPPER_TRACE_SUFFIX = " (на воронке)";
   private static final String SAVE_NO_HOPPER_TRACE_SUFFIX = " (воронки под ним нет)";
   private static final long SAVE_CHEST_INITIAL_ELAPSED_MILLIS = 10000L;
   private static final String SAVE_UNLOADED_WORLD_LOG_KEY = "сейв";
   private static final String SAVE_UNLOADED_WORLD_MESSAGE = "мир на анархии сейва не прогрузился — жду, а не сдаюсь";
   private static final String SAVE_WORLD_LOADED_RETRY_CLEAR_KEY = "сейв";
   private static final long SAVE_WORLD_LOAD_TIMEOUT_MILLIS = 13000L;
   private static final String SAVE_SIGN_STORAGE_LOG_KEY = "склад";
   private static final String SAVE_SIGN_STORAGE_CLEAR_KEY = "склад";
   private static final String SAVE_CROSSHAIR_MISSING_LOG_KEY = "прицел";
   private static final String SAVE_CROSSHAIR_FOUND_CLEAR_KEY = "прицел";
   private static final double SAVE_CHEST_OPEN_DELAY_MILLIS = 10000.0;
   private static final long SAVE_ALIGNED_CLICK_GRACE_MILLIS = 1000L;
   private static final double SAVE_ALIGNED_CLICK_DELAY_MILLIS = 10000.0;
   private static final String SAVE_OBSTRUCTED_TRACE_SUFFIX = " (сквозь помеху)";
   private static final String SAVE_ATTEMPTS_EXHAUSTED_REASON = "сундук на анархии сейва не нашёлся за 3 захода — добыча осталась при мне";
   private static final long SHARED_POST_SAVE_PAUSE_MILLIS = 400000L;
   private static final String LOOT_SAVED_PAUSE_REASON = "сложил лут";
   private static final String LOOT_RETAINED_PAUSE_REASON = "сложить не вышло, лут при мне";
   private static final long MIN_POST_SAVE_PAUSE_MILLIS = 1000L;
   private static final float UNKNOWN_MATCHING_BOSS_PROGRESS = -1.0F;
   private static final float UNKNOWN_ANY_BOSS_PROGRESS = -1.0F;
   private static final float BOSS_PROGRESS_PERCENT_MULTIPLIER = 100.0F;
   private static final String PEARL_MAIN_HAND_LOG_KEY = "жемчуг";
   private static final String PEARL_INVENTORY_UNTRUSTED_TRACE_SUFFIX = ", инвентарь врёт";
   private static final String PEARL_NO_SCREEN_DESCRIPTION = "нет";
   private static final float PEARL_THROW_PITCH = -90.0F;
   private static final String NO_ROCKETS_CHAT_MESSAGE = "§c[Ивенты] Фейерверки кончились — ухожу в хаб";
   private static final String NO_ROCKETS_FLIGHT_MESSAGE = "фейерверки кончились в полёте";
   private static final String NO_ROCKETS_PAUSE_REASON = "нет фейерверков";
   private static final long NO_ROCKETS_PAUSE_MILLIS = 160000L;
   private static final double MIN_CRUISE_BOOST_SPEED = 1.46;
   private static final double MAIN_HAND_SWAP_INTERVAL_MILLIS = 250.0;
   private static final String ELYTRA_EQUIPMENT_DESCRIPTION = "элитру";
   private static final String CHESTPLATE_EQUIPMENT_DESCRIPTION = "нагрудник";
   private static final String CHEST_EQUIPMENT_INVENTORY_UNTRUSTED_SUFFIX = ", инвентарь врёт";
   private static final String CHEST_EQUIPMENT_SWAPPED_LOG_KEY = "свап";
   private static final String CHEST_EQUIPMENT_FAILED_LOG_KEY = "свап";
   private static final long EVENT_WINDOW_WAIT_BUFFER_SECONDS = 60L;
   private static final long DEFAULT_EVENT_PAUSE_MILLIS = 160000L;
   private static final long MAX_EVENT_PAUSE_MILLIS = 400000L;
   private static final long MIN_EVENT_PAUSE_MILLIS = 15000L;
   private static final long EVENT_PAUSE_MILLIS_PER_SECOND = 1000L;
   private static final String PAUSE_HUB_COMMAND = "hub";
   private static final long PAUSE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long PAUSE_CHAT_MILLIS_PER_SECOND = 1000L;
   private static final String HUB_API_SEARCH_MODE = "Ивенты";
   private static final String HUB_API_SCAN_RESUMED_MESSAGE = "отдохнул, спрашиваю базу заново";
   private static final String HUB_ANARCHY_SCAN_RESUMED_MESSAGE = "отдохнул, иду обходить заново";
   private static final double HUB_COMMAND_RETRY_MILLIS = 3000.0;
   private static final String HUB_RETRY_COMMAND = "hub";
   private static final double PHASE_TRACE_INTERVAL_MILLIS = 2000.0;
   private static final String PHASE_TRACE_SEPARATOR = ": ";
   private static final String PHASE_TRACE_HEALTH_LABEL = ", хп ";
   private static final String PHASE_TRACE_GROUND_LABEL = ", земля=";
   private static final String PHASE_TRACE_ELYTRA_LABEL = ", элитра=";
   private static final String PHASE_TRACE_ITEMS_LABEL = ", предметов ";
   private static final String PHASE_TRACE_SCREEN_LABEL = ", окно ";
   private static final String PHASE_TRACE_NO_SCREEN_DESCRIPTION = "нет";
   private static final String PHASE_TRACE_OPENING_LABEL = ", до открытия ";
   private static final long PHASE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String SCAN_TRACE_ANARCHY_LABEL = ", анархия ";
   private static final String SCAN_TRACE_HUB_LABEL = ", хаб=";
   private static final String SCAN_TRACE_WAIT_WORLD_LABEL = ", жду мир=";
   private static final String SCAN_TRACE_WAIT_REPLY_LABEL = ", жду ответ=";
   private static final String SCAN_TRACE_CANDIDATES_LABEL = ", находок ";
   private static final String HUB_TRACE_WAIT_LABEL = ", ждать ещё ";
   private static final long HUB_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String PREPARE_TRACE_TARGET_LABEL = ", цель ";
   private static final String PREPARE_TRACE_TELEPORT_LABEL = ", телепорт=";
   private static final String FLIGHT_TRACE_TARGET_LABEL = ", цель ";
   private static final String FLIGHT_TRACE_ROCKETS_LABEL = ", ракет ";
   private static final String FLIGHT_TRACE_CRUISE_ALTITUDE_LABEL = ", набрал=";
   private static final String DIVE_TRACE_ROCKETS_LABEL = ", ракет ";
   private static final String DIVE_TRACE_SPEED_FORMAT = ", скорость %.2f";
   private static final String RETURN_TRACE_ANARCHY_LABEL = ", анархия=";
   private static final String RETURN_TRACE_TIME_CHECK_LABEL = ", сверка=";
   private static final String RETURN_TRACE_TELEPORT_LABEL = ", телепорт=";
   private static final String RETURN_TRACE_HOME_LABEL = ", дом=";
   private static final String RETURN_TRACE_QUICK_LABEL = ", срочно=";
   private static final String HOVER_TRACE_BOSS_BAR_LABEL = ", полоска ";
   private static final String HOVER_TRACE_PEARL_LABEL = ", жемчуг=";
   private static final String HOVER_TRACE_DEADLINE_LABEL = ", срок=";
   private static final String HOVER_TRACE_NO_DEADLINE_DESCRIPTION = "нет";
   private static final String LOOT_TRACE_CHEST_LABEL = ", сундук ";
   private static final String LOOT_TRACE_CHEST_COUNT_LABEL = ", разобрано ";
   private static final String LOOT_TRACE_CLICKS_LABEL = ", кликов ";
   private static final String LOOT_TRACE_ESCAPE_LABEL = ", бегу=";
   private static final String SAVE_TRACE_ARRIVED_LABEL = ", доехал=";
   private static final String SAVE_TRACE_TRANSFERRED_LABEL = ", сложил=";
   private static final String SAVE_TRACE_RESTOCK_LABEL = ", склад=";
   private static final String SAVE_TRACE_TARGET_LABEL = ", цель ";
   private static final long PHASE_DURATION_MILLIS_PER_SECOND = 1000L;
   private static final String NO_TARGET_PHASE_DESCRIPTION = "нет цели";
   private static final long MAX_PHASE_DURATION_MILLIS = 360000L;
   private static final long POSITION_CORRECTION_BURST_WINDOW_MILLIS = 2000L;
   private static final String FROZEN_PLAYER_EXEMPT_LOG_KEY = "замер";
   private static final double FROZEN_PLAYER_MOVE_TOLERANCE = 3.0;
   private static final String FROZEN_PLAYER_MOVED_CLEAR_KEY = "замер";
   private static final long FROZEN_PLAYER_GRACE_MILLIS = 3000L;
   private static final String FROZEN_PLAYER_WAIT_LOG_KEY = "замер";
   private static final long RECONNECT_CANCEL_LEAD_MILLIS = 22000L;
   private static final String FROZEN_PLAYER_RECONNECT_REASON = "вишу в пустоте без движения — мир не прогрузился";
   private static final String POSITION_CORRECTION_RECONNECT_REASON = "сервер откатывает пачками — мир не прогрузился";
   private static final String PREFLIGHT_RECONNECT_REASON = "мир пришёл битым";
   private static final String RECONNECT_HUB_COMMAND = "hub";
   private static final double RECONNECT_HUB_WAIT_MILLIS = 2000.0;
   private static final String RECONNECT_FLIGHT_RESTART_MESSAGE = "перезаход отменил перелёт — начинаю заход заново";
   private static final String COMBAT_FINISHED_MESSAGE = "кт спало — можно переходить";
   private static final long MAX_COMBAT_WAIT_MILLIS = 90000L;
   private static final String COMBAT_TIMEOUT_LOG_KEY = "кт-потолок";
   private static final String COMBAT_TIMEOUT_MESSAGE = "кт держит дольше 90 с — ухожу несмотря на таг, дальше ждать бессмысленно";
   private static final String COMBAT_WAIT_LOG_KEY = "кт";
   private static final String COMBAT_WAIT_MESSAGE = "в бою — переход отложен, жду спада тага";
   private static final String DEATH_DISABLE_REASON = "тебя убили";
   private static final String UNKNOWN_PROFILE_DESCRIPTION = "?";
   private static final String DISABLE_HUB_COMMAND = "hub";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final String PRIMARY_OWNER_DESCRIPTION = "я";
   private static final String OWNER_TRACE_CATEGORY = "event";
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final String WAITING_SCANNERS_STATUS = "жду остальных";
   private static final String ESCAPE_STATUS = "отхожу";
   private static final String PREPARE_STATUS = "телепорт";
   private static final String UNKNOWN_CRUISE_DISTANCE_DESCRIPTION = "?";
   private static final String APPROACH_STATUS = "заход";
   private static final String SAVE_TRANSFER_STATUS = "складываю";
   private static final String SAVE_TRAVEL_STATUS = "иду";
   private static final String NO_OWNER_STATE_STATUS = "нет данных";
   private static final String API_SCAN_FAILURE_TRACE_CATEGORY = "event";
   private static final String API_SCAN_SUCCESS_TRACE_CATEGORY = "event";
   private static final String METEOR_DELAY_VISIBILITY_MODE = "Таймер";
   private static final String BEACON_DELAY_VISIBILITY_MODE = "Таймер";
   private static final long LONG_EVENT_WINDOW_MIN_SECONDS = 1800L;
   private static final long LONG_EVENT_WINDOW_MAX_SECONDS = 2100L;
   private static final long LONG_EVENT_WINDOW_BASE_SECONDS = 1800L;
   private static final long SHORT_EVENT_WINDOW_MIN_SECONDS = 900L;
   private static final long SHORT_EVENT_WINDOW_MAX_SECONDS = 1200L;
   private static final long SHORT_EVENT_WINDOW_BASE_SECONDS = 900L;
   private static final long IMMINENT_EVENT_WINDOW_MAX_SECONDS = 300L;

   private void disableCurrentOwnerForFailure(String reason) {
      String profileName = mc.player == null ? UNKNOWN_PROFILE_DESCRIPTION : mc.player.getGameProfile().getName();
      this.cancelBaritoneControl();
      this.logOwnerMessage(reason + " — выключаюсь");
      boolean telegramConfigured = sg.DisabledTelegramSender.botToken != null && !sg.DisabledTelegramSender.botToken.isEmpty()
         || sg.DisabledTelegramSender.clientId != null && !sg.DisabledTelegramSender.clientId.isEmpty();
      if (telegramConfigured) {
         sg.DisabledTelegramSender.onProfileNotification("Привет, выключил AutoEventLoot\n" + reason, profileName);
      } else {
         ClientChat.send("§c[Ивенты] Выключил AutoEventLoot: " + reason);
      }

      this.sendCommand(DISABLE_HUB_COMMAND);
      this.revokeCurrentOwner();
      if (BotSessionManager.getInstance().countModuleOwners(this.getName()) == 0) {
         this.setEnabled(false);
      }
   }

   private boolean selectItemForMainHand(Item item) {
      return this.selectStackForMainHand(stack -> stack.getItem() == item);
   }

   @Override
   public void onOwnerRevoked() {
      super.onOwnerRevoked();
      syncSessionState();
      this.releaseInteractionKeys();
      this.setUsingMainHandItem(false);
      this.cancelBaritoneControl();
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession botSession) {
         botSession.clearTemporaryViewDistance();
      }

      sg.EventLootCoordination.releaseAnarchy(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.releaseChest(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.releaseSlots(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.removeWorker(BotSessionManager.getInstance().getCurrentOwnerKey());
      this.resetSessionRunState();
   }

   private int fireworkFlightLevel() {
      try {
         return Integer.parseInt(this.fireworkFlightLevel.getValue());
      } catch (NumberFormatException invalidFlightLevel) {
         return 0;
      }
   }

   private void requestElytraStart(long now, String reason) {
      mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
      this.state.glideRequestPending = true;
      this.state.lastGlideRequestAt = now;
      this.logOwnerMessage("раскрываю элитру: " + reason + " (жду ответ сервера, пинг " + this.currentPingMillis() + " мс)");
   }

   private double groundClearanceBelow() {
      if (mc.player != null && mc.level != null) {
         BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
         int blockX = Mth.floor(mc.player.getX());
         int blockZ = Mth.floor(mc.player.getZ());
         int playerY = Mth.floor(mc.player.getY());

         for (int downDistance = 0; downDistance <= 8; downDistance++) {
            cursor.set(blockX, playerY - downDistance, blockZ);
            if (!mc.level.getBlockState(cursor).isAir()) {
               return mc.player.getY() - (playerY - downDistance + 1);
            }
         }

         return EVENT_PEARL_WARNING_DISTANCE;
      } else {
         return 0.0;
      }
   }

   private boolean ensureFlightSuppliesAndState() {
      if (sg.EventLootInventoryRules.countItem(mc.player, Items.FIREWORK_ROCKET) <= 3) {
         ClientChat.send(NO_ROCKETS_CHAT_MESSAGE);
         this.logOwnerMessage(NO_ROCKETS_FLIGHT_MESSAGE);
         this.abortFlightForNoRockets();
         return false;
      } else if (!mc.player.isFallFlying() && !mc.player.onGround()) {
         this.state.phase = AutoEventLoot.Phase.TAKEOFF;
         this.state.Ьн = 0L;
         return false;
      } else if (mc.player.onGround()) {
         this.state.phase = AutoEventLoot.Phase.TAKEOFF;
         this.state.actionTimer.reset();
         return false;
      } else {
         return true;
      }
   }

   private boolean tryStartRandomTeleport() {
      if (monotonicMillis() < this.state.randomTeleportRetryAt) {
         return false;
      }

      this.sendCommand(RANDOM_TELEPORT_COMMAND);
      this.state.randomTeleportRequested = true;
      this.state.randomTeleportRequestAt = monotonicMillis();
      this.state.teleportMenuTimer.reset();
      this.state.actionTimer.reset();
      return true;
   }

   private float capPitchForOverspeed(float pitch) {
      if (sg.EventLootFlightRotation.movementSpeed() <= MAX_ACCEPTED_FLIGHT_SPEED) {
         this.state.lastLogMessageByKey.remove(BRAKE_CLEAR_LOG_KEY);
         return pitch;
      } else {
         this.logChangedMessage(BRAKE_LOG_KEY, BRAKE_MESSAGE);
         return Math.min(pitch, BRAKE_PITCH_CAP);
      }
   }

   private void cancelWalkGoal() {
      if (this.state.walkGoalChest != null) {
         this.state.walkGoalChest = null;
         this.state.lastLogMessageByKey.remove(WALK_CHEST_TOO_FAR_LOG_KEY);
         IBaritone baritone = this.baritoneForPlayer();
         if (baritone != null) {
            mc.schedule(() -> {
               try {
                  baritone.getPathingBehavior().cancelEverything();
               } catch (Throwable ignoredWalkCancelFailure) {
               }
            });
         }
      }
   }

   private boolean clearInventoryCursor() {
      if (mc.screen != null) {
         return false;
      }

      ItemStack carriedStack = this.carriedStack();
      if (carriedStack.isEmpty()) {
         return false;
      }

      Inventory inventory = mc.player.getInventory();
      int returnMenuSlot = -1;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         if (inventory.getItem(inventorySlot).isEmpty()) {
            returnMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            break;
         }
      }

      this.logChangedMessage(CURSOR_RETURN_LOG_KEY, "на курсоре застряло " + carriedStack.getItem() + (returnMenuSlot < 0 ? CURSOR_NO_SLOT_TRACE_SUFFIX : CURSOR_RETURN_TRACE_SUFFIX));
      mc.gameMode
         .handleInventoryMouseClick(
            mc.player.inventoryMenu.containerId, returnMenuSlot < 0 ? -999 : returnMenuSlot, 0, ClickType.PICKUP, mc.player
         );
      return true;
   }

   private static sg.ServerEventChatParser.Kind chatKindForEvent(sg.ServerEvent event) {
      sg.ServerEventKind eventKind = event.kind();
      if (eventKind == sg.ServerEventKind.METEOR) {
         return sg.ServerEventChatParser.Kind.METEOR;
      } else {
         return eventKind == sg.ServerEventKind.KILLER_BEACON ? sg.ServerEventChatParser.Kind.BEACON : null;
      }
   }

   private boolean validateAnarchyArrival(int expectedAnarchy, String arrivalContext) {
      if (expectedAnarchy <= 0) {
         return true;
      }

      boolean inHub = BossHealthOverlay.isHub;
      int actualAnarchy = inHub ? -1 : this.currentAnarchy();
      if (!inHub) {
         if (actualAnarchy <= 0) {
            return true;
         }

         if (actualAnarchy == expectedAnarchy) {
            this.state.anarchyArrivalRetryCount = 0;
            sg.EventLootCoordination.resetAnarchyFailures(expectedAnarchy);
            return true;
         }
      }

      String locationDescription = inHub ? HUB_LOCATION_DESCRIPTION : "на анархии " + actualAnarchy;
      if (++this.state.anarchyArrivalRetryCount > 3) {
         this.state.anarchyArrivalRetryCount = 0;
         this.logOwnerMessage("на " + expectedAnarchy + " не попасть (3 раза подряд оставался " + locationDescription + ") — считаю недостижимой");
         this.handleUnreachableAnarchy(expectedAnarchy);
         return false;
      } else {
         this.logOwnerMessage(
            arrivalContext
               + ", но я "
               + locationDescription
               + " вместо анархии "
               + expectedAnarchy
               + " — повторяю переход ("
               + this.state.anarchyArrivalRetryCount
               + " из 3)"
         );
         this.retryAnarchyTransition();
         return false;
      }
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   private static boolean isAllowedAnarchy(int anarchy) {
      return anarchy > 0 && !sg.AnarchyServerNames.isTwoDigitAnarchy("anarchy" + anarchy);
   }

   private void handleUnreachableAnarchy(int anarchy) {
      if (this.state.phase == AutoEventLoot.Phase.SAVE) {
         this.retryAnarchyTransition();
      } else {
         sg.EventLootCoordination.recordAnarchyFailure(anarchy);
         if (this.state.phase == AutoEventLoot.Phase.SCAN) {
            this.advanceScanRoute();
         } else {
            this.clearTarget();
            this.state.phase = AutoEventLoot.Phase.SCAN;
            this.state.actionTimer.reset();
         }
      }
   }

   private void resetSessionRunState() {
      this.setBaritoneRotationControl(false);
      this.cancelWalkGoal();

      try {
         SmoothRotationHandler.getInstance().resetAndReleaseCamera();
      } catch (Throwable ignoredOwnerCancelFailure) {
      }

      this.state.phase = AutoEventLoot.Phase.SCAN;
      this.state.scanRouteIndex = 0;
      this.state.scannedAnarchy = -1;
      this.state.scanRetryCount = 0;
      this.state.waitingForScanWorld = false;
      this.state.waitingForScanReply = false;
      this.state.scanQuerySentAt = 0L;
      this.state.lastScanReplyAt = 0L;
      this.clearTarget();
      this.state.eventApproachPoint = null;
      this.state.cruiseAltitudeReached = false;
      this.state.Ьн = 0L;
      this.state.чХ = false;
      this.state.randomTeleportRequested = false;
      this.state.randomTeleportRequestAt = 0L;
      this.state.randomTeleportRetryAt = 0L;
      this.state.quickReturn = false;
      this.state.quickRandomTeleportStartedAt = 0L;
      this.state.quickReturnDelayQuerySent = false;
      this.state.consecutiveJoinRateLimits = 0;
      this.state.intValue27 = 0;
      this.state.hubPauseUntil = 0L;
      this.state.reportedNextEventSeconds = UNKNOWN_NEXT_EVENT_SECONDS;
      this.state.nextEventReportedAt = 0L;
      this.state.scanNextEventSeconds = UNKNOWN_SCAN_REPLY_SECONDS;
      this.state.scanDelayQueryFailed = false;
      this.state.upcomingEventAnarchy = -1;
      this.state.upcomingEventRetryCount = 0;
      this.state.revisitingUpcomingEvent = false;
      this.state.intValue25 = 0;
      this.clearParsedEventStatus();
      this.state.previousPhase = null;
      this.state.phaseStartedAt = 0L;
      this.resetWorkerScanRoute();
   }

   private float appleHealthThreshold() {
      return this.isTotemFunctionEnabled() ? this.appleHealthThreshold.getValue() : DEFAULT_APPLE_HEALTH_FALLBACK;
   }

   private boolean takeTotemFromStorage(ChestMenu chestMenu) {
      int containerSize = chestMenu.getContainer().getContainerSize();
      int totemSlot = -1;

      for (int plainTotemSlot = 0; plainTotemSlot < containerSize; plainTotemSlot++) {
         if (sg.EventLootInventoryRules.isPlainTotem(chestMenu.getSlot(plainTotemSlot).getItem())) {
            totemSlot = plainTotemSlot;
            break;
         }
      }

      if (totemSlot < 0) {
         for (int anyTotemSlot = 0; anyTotemSlot < containerSize; anyTotemSlot++) {
            if (sg.EventLootInventoryRules.isTotem(chestMenu.getSlot(anyTotemSlot).getItem())) {
               totemSlot = anyTotemSlot;
               break;
            }
         }
      }

      if (totemSlot < 0) {
         this.logOwnerMessage(TOTEM_STORAGE_EMPTY_MESSAGE);
         return false;
      }

      int emptyPlayerMenuSlot = -1;

      for (int playerMenuSlot = containerSize;
         playerMenuSlot < chestMenu.slots.size();
         playerMenuSlot++
      ) {
         if (chestMenu.getSlot(playerMenuSlot).getItem().isEmpty()) {
            emptyPlayerMenuSlot = playerMenuSlot;
            break;
         }
      }

      if (emptyPlayerMenuSlot < 0) {
         this.logOwnerMessage(TOTEM_INVENTORY_FULL_MESSAGE);
         return false;
      } else {
         this.moveOneItem(chestMenu, totemSlot, emptyPlayerMenuSlot);
         this.logOwnerMessage(TOTEM_RESTOCKED_MESSAGE);
         return true;
      }
   }

   private long estimateBossBarRemainingMillis(int bossBarPercent, long now) {
      int progressConsumed = this.state.bossBarInitialPercent - bossBarPercent;
      if (progressConsumed < 2) {
         return UNKNOWN_BOSS_BAR_ESTIMATE;
      }

      long elapsedMillis = now - this.state.bossBarSampleStartedAt;
      return elapsedMillis <= 0L ? UNKNOWN_BOSS_BAR_ELAPSED_ESTIMATE : (long)(bossBarPercent * ((double)elapsedMillis / progressConsumed));
   }

   private boolean beginRestockItem(ChestMenu chestMenu, Predicate<ItemStack> predicate, String itemName) {
      int containerSize = chestMenu.getContainer().getContainerSize();
      int sourceSlot = -1;

      for (int containerSlot = 0; containerSlot < containerSize; containerSlot++) {
         if (predicate.test(chestMenu.getSlot(containerSlot).getItem())) {
            sourceSlot = containerSlot;
            break;
         }
      }

      if (sourceSlot < 0) {
         this.logOwnerMessage("в складе нет: " + itemName);
         return false;
      }

      int targetPlayerSlot = -1;

      for (int partialStackSlot = containerSize;
         partialStackSlot < chestMenu.slots.size();
         partialStackSlot++
      ) {
         ItemStack stack = chestMenu.getSlot(partialStackSlot).getItem();
         if (predicate.test(stack) && stack.getCount() < stack.getMaxStackSize()) {
            targetPlayerSlot = partialStackSlot;
            break;
         }
      }

      if (targetPlayerSlot < 0) {
         for (int emptySlot = containerSize;
            emptySlot < chestMenu.slots.size();
            emptySlot++
         ) {
            if (chestMenu.getSlot(emptySlot).getItem().isEmpty()) {
               targetPlayerSlot = emptySlot;
               break;
            }
         }
      }

      if (targetPlayerSlot < 0) {
         this.logOwnerMessage("некуда класть из склада: " + itemName);
         return false;
      } else {
         this.state.storageSourceSlot = sourceSlot;
         this.state.playerReturnSlot = targetPlayerSlot;
         this.state.restockSwapStage = 1;
         this.logOwnerMessage("добираю из склада: " + itemName);
         this.pickupMenuSlot(chestMenu, sourceSlot);
         return true;
      }
   }

   private boolean discardJunk() {
      if (this.isPlayerMoving()) {
         return false;
      }

      if (this.isPlayerUsingItem()) {
         return false;
      }

      InventoryMenu inventoryMenu = mc.player.inventoryMenu;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = mc.player.getInventory().getItem(inventorySlot);
         if (!stack.isEmpty()
            && sg.EventLootJunkFilter.isJunk(stack)
            && !sg.EventLootInventoryRules.shouldKeepStack(mc.player, stack, inventorySlot, this.fireworkFlightLevel())) {
            sg.EventLootFlightRotation.rotateFast(mc.player.getYRot(), 0.0F);
            if (Math.abs(mc.player.getXRot()) > MAX_JUNK_THROW_PITCH) {
               return true;
            }

            if (!this.canDiscardInViewDirection()) {
               return true;
            }

            if (!this.state.actionTimer.hasElapsed(JUNK_DISCARD_INTERVAL_MILLIS, true)) {
               return true;
            }

            int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            mc.gameMode.handleInventoryMouseClick(inventoryMenu.containerId, menuSlot, 1, ClickType.THROW, mc.player);
            return true;
         }
      }

      return false;
   }

   private void tickSave() {
      if (monotonicMillis() - this.state.saveStartedAt > SAVE_TIMEOUT_MILLIS) {
         if (mc.screen != null) {
            mc.player.closeContainer();
         }

         this.logOwnerMessage(SAVE_TIMEOUT_REASON);
         this.finishSaveAttempt();
      } else {
         int storageAnarchy = this.storageAnarchy();
         if (storageAnarchy <= 0) {
            ClientChat.send(STORAGE_ANARCHY_REQUIRED_MESSAGE);
            this.finishSaveAttempt();
         } else if (!this.state.storageAnarchyReached) {
            if (!this.state.targetAnarchyJoinSent) {
               if (!this.canSendAnarchyJoin()) {
                  this.walkAwayFromPlayer();
               } else {
                  this.cancelBaritoneControl();
                  this.rememberAnarchyJoinWorld();
                  this.joinAnarchy(storageAnarchy);
                  this.state.targetAnarchyJoinSent = true;
                  this.state.actionTimer.reset();
               }
            } else if (this.pollAnarchyArrival(storageAnarchy)) {
               this.cancelBaritoneControl();
               this.state.storageAnarchyReached = true;
               this.state.storageWorldJoinedAt = monotonicMillis();
               this.state.targetChest = null;
               this.state.actionTimer.reset();
               this.logOwnerMessage("на анархии сейва " + storageAnarchy);
            }
         } else if (this.state.lootSaved) {
            this.tickRestockAtStorage();
         } else if (!(mc.player.containerMenu instanceof ChestMenu chestMenu)) {
            if (mc.player.onGround()) {
               this.openSaveChest();
            }
         } else {
            int containerSize = chestMenu.getContainer().getContainerSize();
            if (this.state.actionTimer.hasElapsed(SAVE_TRANSFER_DELAY_MILLIS, true)) {
               if (this.isPlayerUsingItem()) {
                  this.state.clicksDuringItemUse++;
                  this.logChangedMessage(SAVE_EATING_PAUSE_LOG_KEY, SAVE_EATING_PAUSE_MESSAGE);
               } else {
                  this.state.lastLogMessageByKey.remove(SAVE_EATING_CLEAR_KEY);
                  if (!this.reserveAppleForHotbar(chestMenu, containerSize)) {
                     int reservedAppleSlot = this.isAppleFunctionEnabled() ? this.findSingleApplePlayerSlot(chestMenu, containerSize) : -1;

                     for (int playerMenuSlot = containerSize;
                        playerMenuSlot < chestMenu.slots.size();
                        playerMenuSlot++
                     ) {
                        ItemStack stack = chestMenu.getSlot(playerMenuSlot).getItem();
                        if (!stack.isEmpty()
                           && (
                              stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE
                                 ? playerMenuSlot != reservedAppleSlot
                                 : sg.EventLootInventoryRules.isTotem(stack)
                                    || !sg.EventLootInventoryRules.shouldKeepStack(mc.player, stack, playerMenuSlot, this.fireworkFlightLevel())
                           )) {
                           mc.gameMode
                              .handleInventoryMouseClick(
                                 chestMenu.containerId, playerMenuSlot, 0, ClickType.QUICK_MOVE, mc.player
                              );
                           return;
                        }
                     }

                     mc.player.closeContainer();
                     this.state.lootSaved = true;
                     this.state.targetChest = null;
                     this.state.actionTimer.reset();
                     this.state.chestSearchTimer.reset();
                     this.state.storageSearchTimer.reset();
                  }
               }
            }
         }
      }
   }

   private long populationTakeoffDelayMillis() {
      int onlinePlayers = this.onlinePlayerCount();
      if (onlinePlayers <= 0) {
         return 0L;
      }

      for (int rangeIndex = 0; rangeIndex < POPULATION_TAKEOFF_DELAYS_MILLIS.length - 1; rangeIndex++) {
         int upperPopulation = POPULATION_TAKEOFF_DELAYS_MILLIS[rangeIndex][0];
         int lowerPopulation = POPULATION_TAKEOFF_DELAYS_MILLIS[rangeIndex + 1][0];
         if (onlinePlayers >= upperPopulation) {
            return POPULATION_TAKEOFF_DELAYS_MILLIS[rangeIndex][1];
         }

         if (onlinePlayers > lowerPopulation) {
            double interpolation = (double)(onlinePlayers - lowerPopulation)
               / (upperPopulation - lowerPopulation);
            return Math.round(
               POPULATION_TAKEOFF_DELAYS_MILLIS[rangeIndex + 1][1]
                  + interpolation * (POPULATION_TAKEOFF_DELAYS_MILLIS[rangeIndex][1] - POPULATION_TAKEOFF_DELAYS_MILLIS[rangeIndex + 1][1])
            );
         }
      }

      return POPULATION_TAKEOFF_DELAYS_MILLIS[POPULATION_TAKEOFF_DELAYS_MILLIS.length - 1][1];
   }

   private void finishLootAndBeginSave(String reason) {
      this.setUsingMainHandItem(false);
      this.cancelBaritoneControl();
      sg.EventLootCoordination.releaseChest(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.releaseSlots(BotSessionManager.getInstance().getCurrentOwnerKey());
      this.logOwnerMessage("сбор окончен (" + reason + "), взял " + this.state.lootedChestCount + " сундуков");
      ClientChat.send("§a[Ивенты] Разобрал §f" + this.state.lootedChestCount + "§a сундуков, иду складывать");
      this.clearTarget();
      this.state.eventApproachPoint = null;
      this.state.targetChest = null;
      this.state.excludedChests.clear();
      this.state.phase = AutoEventLoot.Phase.SAVE;
      this.state.storageAnarchyReached = false;
      this.state.lootSaved = false;
      this.state.storageRestockFinished = false;
      this.state.appleRestockChecked = false;
      this.state.totemRestockChecked = false;
      this.state.elytraRestockChecked = false;
      this.state.restockSwapStage = 0;
      this.state.cursorReturnAttempts = 0;
      this.state.restockStorageChest = null;
      this.state.storageSearchTimer.reset();
      this.state.saveStartedAt = monotonicMillis();
      this.state.targetAnarchyJoinSent = false;
      this.state.actionTimer.reset();
   }

   private boolean chooseFoundEvent() {
      long now = monotonicMillis();
      List<AutoEventLoot.Candidate> candidates = new ArrayList<>();

      for (sg.EventLootCoordination.Found foundEvent : sg.EventLootCoordination.foundEvents()) {
         if (foundEvent.openAt() - now >= MIN_CANDIDATE_LEAD_MILLIS
            && isAllowedAnarchy(foundEvent.anarchy())
            && !sg.EventLootCoordination.isAnarchyBlocked(foundEvent.anarchy())) {
            sg.ServerEventChatParser.Kind kind;
            try {
               kind = sg.ServerEventChatParser.Kind.valueOf(foundEvent.kind());
            } catch (IllegalArgumentException unknownEventKind) {
               continue;
            }

            if (this.selectedEventKinds.isSelected(kind.shortName)) {
               candidates.add(
                  new AutoEventLoot.Candidate(
                     kind,
                     new Vec3(foundEvent.x(), foundEvent.y(), foundEvent.z()),
                     foundEvent.openAt(),
                     foundEvent.anarchy(),
                     foundEvent.loot()
                  )
               );
            }
         }
      }

      this.state.foundCandidates.clear();
      if (candidates.isEmpty()) {
         return this.chooseUpcomingEvent();
      }

      if (this.searchMode.isSelected(API_CANDIDATE_SEARCH_MODE)) {
         this.retainBestEventPriority(candidates);
      }

      AutoEventLoot.Candidate selectedCandidate = this.chooseLeastClaimedCandidate(candidates);
      sg.EventLootCoordination.claimAnarchy(BotSessionManager.getInstance().getCurrentOwnerKey(), selectedCandidate.anarchy());
      this.state.intValue25 = 0;
      this.state.eventKind = selectedCandidate.kind();
      this.state.travelPoint = selectedCandidate.pos();
      this.state.eventOpenAt = selectedCandidate.openAt();
      this.state.targetAnarchy = selectedCandidate.anarchy();
      int currentAnarchy = this.currentAnarchy();
      boolean alreadyOnTargetAnarchy = (currentAnarchy > 0 ? currentAnarchy : this.state.scannedAnarchy)
            == selectedCandidate.anarchy()
         && !BossHealthOverlay.isHub;
      this.state.scannedAnarchy = selectedCandidate.anarchy();
      this.state.actionTimer.reset();
      if (alreadyOnTargetAnarchy) {
         this.state.phase = AutoEventLoot.Phase.PREPARE;
         this.state.randomTeleportRequested = false;
      } else {
         this.state.phase = AutoEventLoot.Phase.GOTO;
         this.state.targetAnarchyJoinSent = false;
      }

      long remainingSeconds = (selectedCandidate.openAt() - now) / CANDIDATE_MILLIS_PER_SECOND;
      ClientChat.send(
         "§a[Ивенты] Круг пройден, нашёл §f"
            + candidates.size()
            + "§a — лечу на §f"
            + selectedCandidate.kind().shortName
            + "§a, анархия §f"
            + selectedCandidate.anarchy()
            + "§a, через §f"
            + remainingSeconds
            + "§a с"
      );
      this.logOwnerMessage(
         "из "
            + candidates.size()
            + " находок выбран "
            + selectedCandidate.kind().shortName
            + " на "
            + selectedCandidate.anarchy()
            + ", через "
            + remainingSeconds
            + "с"
      );
      return true;
   }

   private void observeFrozenAirbornePlayer() {
      if (mc.player != null) {
         if (!mc.player.onGround() && !mc.player.hasEffect(MobEffects.SLOW_FALLING)) {
            long now = monotonicMillis();
            Vec3 position = mc.player.position();
            if (this.state.frozenPlayerPosition == null || this.state.frozenPlayerPosition.distanceTo(position) > FROZEN_PLAYER_MOVE_TOLERANCE) {
               this.state.frozenPlayerPosition = position;
               this.state.frozenPlayerSince = now;
               this.state.frozenPlayerReconnectDone = false;
               this.state.lastLogMessageByKey.remove(FROZEN_PLAYER_MOVED_CLEAR_KEY);
            } else if (!this.state.frozenPlayerReconnectRequested && now - this.state.frozenPlayerSince >= FROZEN_PLAYER_GRACE_MILLIS) {
               this.state.frozenPlayerReconnectRequested = true;
               this.logChangedMessage(
                  FROZEN_PLAYER_WAIT_LOG_KEY,
                  "вишу в воздухе без движения на "
                     + (int)position.x
                     + " "
                     + (int)position.y
                     + " "
                     + (int)position.z
                     + ", стадия "
                     + this.state.phase
                     + " — мир не прогрузился"
               );
            }
         } else {
            this.state.frozenPlayerPosition = null;
            this.state.frozenPlayerSince = 0L;
            this.state.frozenPlayerReconnectDone = false;
            this.state.lastLogMessageByKey.remove(FROZEN_PLAYER_EXEMPT_LOG_KEY);
         }
      }
   }

   private boolean reserveAppleForHotbar(ChestMenu chestMenu, int containerSize) {
      if (!this.isAppleFunctionEnabled()) {
         return false;
      }

      if (this.findSingleApplePlayerSlot(chestMenu, containerSize) >= 0) {
         return false;
      }

      int hotbarStart = containerSize + 27;
      int appleSourceSlot = -1;
      int emptyHotbarSlot = -1;

      for (int playerMenuSlot = containerSize;
         playerMenuSlot < chestMenu.slots.size();
         playerMenuSlot++
      ) {
         ItemStack stack = chestMenu.getSlot(playerMenuSlot).getItem();
         if (stack.isEmpty()) {
            if (playerMenuSlot >= hotbarStart && emptyHotbarSlot < 0) {
               emptyHotbarSlot = playerMenuSlot;
            }
         } else if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE && appleSourceSlot < 0) {
            appleSourceSlot = playerMenuSlot;
         }
      }

      if (appleSourceSlot >= 0 && emptyHotbarSlot >= 0) {
         this.moveOneItem(chestMenu, appleSourceSlot, emptyHotbarSlot);
         this.logOwnerMessage(APPLE_RESERVED_MESSAGE);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void migrateSessionState(Object oldOwnerKey, Object newOwnerKey) {
      if (oldOwnerKey != newOwnerKey) {
         AutoEventLoot.State ownerState = sessionStates.remove(oldOwnerKey);
         if (ownerState != null) {
            sessionStates.put(newOwnerKey, ownerState);
         }

         if (sessionKey == oldOwnerKey) {
            sessionKey = newOwnerKey;
         }
      }
   }

   private void tickWaitBeforeReturn() {
      if (!BossHealthOverlay.isHub && this.state.actionTimer.hasElapsed(WAIT_HUB_RETRY_MILLIS, true)) {
         this.sendCommand(WAIT_HUB_COMMAND);
      } else if (monotonicMillis() >= this.state.eventOpenAt - RETURN_LEAD_MILLIS) {
         this.state.phase = AutoEventLoot.Phase.RETURN;
         this.state.targetAnarchyJoinSent = false;
         this.state.eventDelayQuerySent = false;
         this.state.randomTeleportRequested = false;
         this.state.homeTeleportSent = false;
         this.state.returnDelayQuerySent = false;
         this.state.homeReturnedAt = 0L;
         this.state.worldStateReconnectRequested = false;
         this.state.reconnectHubSent = false;
         this.state.worldStateReconnectDone = false;
         this.state.positionCorrectionReconnectDone = false;
         this.state.frozenPlayerReconnectDone = false;
         this.state.actionTimer.reset();
         this.logOwnerMessage("до открытия " + secondsUntil(this.state.eventOpenAt) + "с — возвращаюсь на " + this.state.targetAnarchy);
      }
   }

   private static int eventPriority(sg.ServerEventChatParser.Kind kind, int lootLevel) {
      int tierPriority = lootLevel >= 4 ? 0 : (lootLevel >= 2 ? 2 : 4);
      return tierPriority + (kind == sg.ServerEventChatParser.Kind.BEACON ? 0 : 1);
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      syncSessionState();
      if (!this.selectedEventKinds.isSelected(BEACON_ENABLE_OPTION) && !this.selectedEventKinds.isSelected(METEOR_ENABLE_OPTION)) {
         ClientChat.send(EVENT_SELECTION_REQUIRED_MESSAGE);
         this.revokeCurrentOwner();
         this.setEnabled(false);
      } else if (mc.player != null) {
         String missingRequirement = sg.EventLootInventoryRules.missingRequirement(mc.player, false);
         if (missingRequirement != null) {
            ClientChat.send("§c[Ивенты] " + missingRequirement);
            this.revokeCurrentOwner();
            this.setEnabled(false);
         } else {
            sg.EventLootCoordination.heartbeat(BotSessionManager.getInstance().getCurrentOwnerKey());
            this.resetSessionRunState();
            this.logOwnerMessage(ENABLED_SCAN_MESSAGE);
         }
      }
   }

   private void drainOwnerChatLines() {
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (ownerKey != null) {
         Queue<String> ownerQueue = chatLinesByOwner.get(ownerKey);
         if (ownerQueue != null) {
            for (int lineIndex = 0; lineIndex < 128; lineIndex++) {
               String chatLine = ownerQueue.poll();
               if (chatLine == null) {
                  break;
               }

               try {
                  this.handleOwnerChatLine(chatLine);
               } catch (Throwable chatParseFailure) {
                  this.logOwnerMessage("разбор строки чата упал: " + chatParseFailure);
               }
            }
         }
      }
   }

   private void finishLootAndResumeScan(String reason) {
      this.cancelBaritoneControl();
      this.cancelWalkGoal();
      sg.EventLootCoordination.releaseChest(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.releaseSlots(BotSessionManager.getInstance().getCurrentOwnerKey());
      ClientChat.send("§a[Ивенты] Ивент разобран: §f" + this.state.lootedChestCount + "§a сундуков");
      this.logOwnerMessage("сбор окончен (" + reason + "), взял " + this.state.lootedChestCount + " — дальше встанет сейв (этап 4)");
      this.clearTarget();
      this.state.eventApproachPoint = null;
      this.state.phase = AutoEventLoot.Phase.SCAN;
      this.state.actionTimer.reset();
   }

   private int currentPingMillis() {
      try {
         PlayerInfo playerInfo = mc.player != null && mc.player.connection != null
            ? mc.player.connection.getPlayerInfo(mc.player.getUUID())
            : null;
         int latencyMillis = playerInfo == null ? -1 : playerInfo.getLatency();
         return latencyMillis > 0 ? Math.min(latencyMillis, 1000) : 120;
      } catch (Throwable ignoredLatencyFailure) {
         return 120;
      }
   }

   private static boolean canMergeStack(ItemStack targetStack, ItemStack sourceStack) {
      return targetStack.isEmpty()
         ? true
         : ItemStack.isSameItemSameComponents(targetStack, sourceStack)
            && targetStack.getCount() < targetStack.getMaxStackSize();
   }

   @Override
   public void onOwnerGranted() {
      super.onOwnerGranted();
      syncSessionState();
      String missingRequirement = mc.player != null && this.hasUnexpectedChestMenu() ? sg.EventLootInventoryRules.missingRequirement(mc.player, false) : null;
      if (missingRequirement != null) {
         ClientChat.send("§c[Ивенты] " + missingRequirement);
         this.revokeCurrentOwner();
         this.logOwnerMessage("выдача отменена: " + missingRequirement);
      } else {
         sg.EventLootCoordination.heartbeat(BotSessionManager.getInstance().getCurrentOwnerKey());
         this.resetSessionRunState();
         this.logOwnerMessage(OWNER_GRANTED_SCAN_MESSAGE);
      }
   }

   private int pearlCount() {
      return sg.EventLootInventoryRules.countItem(mc.player, Items.ENDER_PEARL);
   }

   private boolean isQuickReturnTeleportReady() {
      return this.state.quickReturn && this.state.quickRandomTeleportStartedAt != 0L && monotonicMillis() - this.state.quickRandomTeleportStartedAt >= QUICK_RANDOM_TELEPORT_GRACE_MILLIS;
   }

   private int currentAnarchy() {
      int sessionTick = BotSessionManager.getTickCount();
      if (this.state.anarchyCacheTick == sessionTick) {
         return this.state.cachedAnarchy;
      }

      int anarchy = this.anarchyFromScoreboard();
      this.state.anarchyCacheTick = sessionTick;
      this.state.cachedAnarchy = anarchy;
      return anarchy;
   }

   private void abortFlightForNoRockets() {
      this.clearTarget();
      this.state.eventApproachPoint = null;
      this.pauseInHub(NO_ROCKETS_PAUSE_REASON, NO_ROCKETS_PAUSE_MILLIS);
   }

   private boolean isChest(BlockPos position, boolean enderChest) {
      Block block = mc.level.getBlockState(position).getBlock();
      return enderChest
         ? block == Blocks.ENDER_CHEST
         : block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST;
   }

   private long eventOpenAt(sg.ServerEventChatParser.Kind kind, long remainingSeconds) {
      long meteorOffsetMillis = kind == sg.ServerEventChatParser.Kind.METEOR ? METEOR_OPEN_OFFSET_MILLIS : 0L;
      return monotonicMillis() + remainingSeconds * CHAT_EVENT_MILLIS_PER_SECOND + meteorOffsetMillis;
   }

   private int findTotemSlot(boolean plainOnly) {
      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (plainOnly ? sg.EventLootInventoryRules.isPlainTotem(stack) : sg.EventLootInventoryRules.isTotem(stack)) {
            return inventorySlot;
         }
      }

      return -1;
   }

   private boolean needsMatchingRockets() {
      return this.matchingRocketCount() < 64;
   }

   private void tryOpenChest(BlockPos position) {
      this.state.openedChest = position.immutable();
      Direction clickFace = Direction.UP;
      boolean leftClickAttempt = this.state.chestOpenAttempts % 2 == 1;
      if (leftClickAttempt) {
         mc.gameMode.startDestroyBlock(position, clickFace);
         mc.gameMode.stopDestroyBlock();
         this.logChangedMessage(CHEST_CLICK_LOG_KEY, "сундук не открылся — тыкаю левой, попытка " + (this.state.chestOpenAttempts + 1));
      } else {
         mc.gameMode
            .useItemOn(
               mc.player,
               InteractionHand.MAIN_HAND,
               new BlockHitResult(Vec3.atCenterOf(position), clickFace, position, false)
            );
      }
   }

   public AutoEventLoot() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.searchMode = new ModeSetting(SEARCH_SETTING_LABEL, DEFAULT_ANARCHY_SEARCH_MODE, ANARCHY_SEARCH_MODE, API_SEARCH_MODE);
      this.selectedEventKinds = new MultiSelectSetting(EVENT_KINDS_SETTING_LABEL, BEACON_OPTION, METEOR_OPTION);
      this.storageAnarchyCommand = new TextSetting(STORAGE_ANARCHY_SETTING_LABEL, DEFAULT_STORAGE_ANARCHY_COMMAND);
      this.fireworkFlightLevel = new ModeSetting(FIREWORK_LEVEL_SETTING_LABEL, DEFAULT_FIREWORK_LEVEL, FIREWORK_LEVEL_FOUR_OPTION, FIREWORK_LEVEL_THREE_OPTION, FIREWORK_LEVEL_TWO_OPTION, FIREWORK_LEVEL_ONE_OPTION);
      this.additionalFunctions = new MultiSelectSetting(ADDITIONAL_FUNCTIONS_SETTING_LABEL, JUNK_DISCARD_OPTION, APPLE_OPTION, TOTEM_OPTION);
      this.showHomePoint = new BooleanSetting(SHOW_HOME_POINT_SETTING_LABEL, false);
      this.appleHealthThreshold = new SliderSetting(APPLE_HEALTH_SETTING_LABEL, DEFAULT_APPLE_HEALTH, MIN_APPLE_HEALTH, MAX_APPLE_HEALTH, 1.0F, true)
         .visibleWhen(() -> this.isAppleFunctionEnabled() && this.isTotemFunctionEnabled());
      this.takeoffMode = new ModeSetting(TAKEOFF_SETTING_LABEL, DEFAULT_TAKEOFF_MODE, TIMER_TAKEOFF_MODE, AUTO_TAKEOFF_MODE);
      this.beaconTakeoffDelaySeconds = new SliderSetting(BEACON_TAKEOFF_SETTING_LABEL, 0.0F, 0.0F, MAX_BEACON_TAKEOFF_SECONDS, BEACON_TAKEOFF_STEP_SECONDS, true).visibleWhen(() -> this.takeoffMode.isSelected(BEACON_DELAY_VISIBILITY_MODE));
      this.meteorTakeoffDelaySeconds = new SliderSetting(METEOR_TAKEOFF_SETTING_LABEL, 0.0F, 0.0F, MAX_METEOR_TAKEOFF_SECONDS, METEOR_TAKEOFF_STEP_SECONDS, true).visibleWhen(() -> this.takeoffMode.isSelected(METEOR_DELAY_VISIBILITY_MODE));
      this.state = new AutoEventLoot.State();
      this.setSessionScoped(true);
      this.setBetaOnly(true);
      this.additionalFunctions.toggle(JUNK_DISCARD_VISIBILITY_OPTION);
      this.additionalFunctions.toggle(APPLE_HEALTH_VISIBILITY_OPTION);
      this.addSettings(
         this.searchMode,
         this.selectedEventKinds,
         this.storageAnarchyCommand,
         this.fireworkFlightLevel,
         this.additionalFunctions,
         this.appleHealthThreshold,
         this.takeoffMode,
         this.beaconTakeoffDelaySeconds,
         this.meteorTakeoffDelaySeconds
      );
      this.addSearchAliases(EVENT_ITEM_NAME_FRAGMENT, BEACON_ITEM_NAME_FRAGMENT, METEOR_ITEM_NAME_FRAGMENT, LOOT_ITEM_NAME_FRAGMENT, EVENT_ITEM_ENGLISH_NAME_FRAGMENT);
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      syncSessionState();
      this.releaseInteractionKeys();
      this.cancelBaritoneControl();
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession botSession) {
         botSession.clearTemporaryViewDistance();
      }

      sg.EventLootCoordination.releaseAnarchy(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.releaseChest(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.releaseSlots(BotSessionManager.getInstance().getCurrentOwnerKey());
      sg.EventLootCoordination.removeWorker(BotSessionManager.getInstance().getCurrentOwnerKey());
      this.resetSessionRunState();
      this.logOwnerMessage(DISABLED_MESSAGE);
   }

   private void handleOwnerChatLine(String chatLine) {
      if (!chatLine.isEmpty()) {
         if (chatLine.contains(JOIN_RATE_LIMIT_FRAGMENT)) {
            this.state.consecutiveJoinRateLimits++;
            long backoffMillis = Math.min(MAX_JOIN_BACKOFF_MILLIS, INITIAL_JOIN_BACKOFF_MILLIS * (1L << this.state.consecutiveJoinRateLimits - 1));
            this.state.anarchyJoinBackoffUntil = monotonicMillis() + backoffMillis;
            this.retryAnarchyTransition();
            this.logOwnerMessage("сервер просит помедленнее (" + this.state.consecutiveJoinRateLimits + " подряд) — повторю переход через " + backoffMillis + " мс");
         } else if (chatLine.contains(SERVER_UNAVAILABLE_FRAGMENT)) {
            switch (this.state.phase) {
               case SCAN:
                  sg.EventLootCoordination.recordAnarchyFailure(this.state.scannedAnarchy);
                  this.logOwnerMessage("анархия " + this.state.scannedAnarchy + " недоступна — пропускаю её на круг");
                  this.advanceScanRoute();
                  break;
               case GOTO:
               case RETURN:
                  sg.EventLootCoordination.recordAnarchyFailure(this.state.targetAnarchy);
                  this.logOwnerMessage("цель на недоступной анархии " + this.state.targetAnarchy + " — беру другую");
                  this.clearTarget();
                  this.state.phase = AutoEventLoot.Phase.SCAN;
                  this.state.actionTimer.reset();
                  break;
               case SAVE:
                  this.retryAnarchyTransition();
            }
         } else if (chatLine.contains(ALREADY_CONNECTED_FRAGMENT)) {
            this.state.anarchyJoinWorld = null;
            this.state.scanJoinRetryPending = false;
            this.state.scanAdvancePending = false;
            this.logOwnerMessage("уже на нужной анархии (" + this.state.scannedAnarchy + ") — перехода не требуется");
         } else if (!chatLine.contains(KICKED_FRAGMENT) && !chatLine.contains(SERVER_FULL_FRAGMENT)) {
            if (!chatLine.contains(DEATH_CHAT_FRAGMENT)
               && (!chatLine.contains(DEATH_CHAT_ALTERNATE_FRAGMENT) || mc.player == null || !chatLine.contains(mc.player.getGameProfile().getName()))) {
               if (!chatLine.contains(COMMAND_WAIT_FRAGMENT) && !chatLine.contains(COMMAND_DELAY_FRAGMENT) && !chatLine.contains(COMMAND_FAILURE_FRAGMENT)) {
                  if (!this.state.awaitingEventDelayResponse
                     || this.state.phase != AutoEventLoot.Phase.ESCAPE
                        && this.state.phase != AutoEventLoot.Phase.RETURN
                        && this.state.phase != AutoEventLoot.Phase.HOVER) {
                     if (this.state.waitingForScanReply) {
                        this.logOwnerMessage("ответ: " + chatLine);
                        long nextEventSeconds = sg.ServerEventChatParser.parseNextEventSeconds(chatLine);
                        if (nextEventSeconds >= 0L) {
                           this.state.lastScanReplyAt = monotonicMillis();
                           this.consumeParsedEventStatus();
                           this.state.reportedNextEventSeconds = nextEventSeconds;
                           this.state.nextEventReportedAt = monotonicMillis();
                           this.state.scanNextEventSeconds = nextEventSeconds;
                        } else if (sg.ServerEventChatParser.isEventHeader(chatLine)) {
                           this.state.lastScanReplyAt = monotonicMillis();
                           this.consumeParsedEventStatus();
                           this.state.parsedEventKind = sg.ServerEventChatParser.parseKind(chatLine);
                           this.state.scanDelayQueryFailed = true;
                           this.state.parsedEventStatusSeen = true;
                           this.state.parsedEventSeconds = UNKNOWN_EVENT_STATUS_SECONDS;
                           this.state.parsedEventAlreadyOpen = false;
                           this.state.parsedEventCoordinates = null;
                        } else if (this.state.parsedEventStatusSeen) {
                           if (!chatLine.contains(SCAN_STATUS_FRAGMENT)) {
                              Vec3 coordinates = sg.ServerEventChatParser.parseCoordinates(chatLine);
                              if (coordinates != null) {
                                 this.state.lastScanReplyAt = monotonicMillis();
                                 this.state.parsedEventCoordinates = coordinates;
                                 this.consumeParsedEventStatus();
                              }
                           } else {
                              this.state.lastScanReplyAt = monotonicMillis();
                              String lowercaseStatus = chatLine.toLowerCase();
                              this.state.parsedEventAlreadyOpen = !lowercaseStatus.contains(SCAN_CLOSED_STATUS_FRAGMENT) && lowercaseStatus.contains(SCAN_OPEN_STATUS_FRAGMENT);
                              this.state.parsedEventSeconds = sg.ServerEventChatParser.parseDurationSeconds(chatLine);
                           }
                        }
                     }
                  } else {
                     this.logOwnerMessage("переспрос: " + chatLine);
                     if (sg.ServerEventChatParser.isEventHeader(chatLine)) {
                        this.state.delayResponseKind = sg.ServerEventChatParser.parseKind(chatLine);
                     } else {
                        if (this.state.delayResponseKind == this.state.eventKind && chatLine.contains(DELAY_RESPONSE_STATUS_FRAGMENT)) {
                           long remainingSeconds = sg.ServerEventChatParser.parseDurationSeconds(chatLine);
                           if (remainingSeconds >= 0L && !chatLine.toLowerCase().contains(DELAY_RESPONSE_OPEN_FRAGMENT)) {
                              this.state.eventOpenAt = this.eventOpenAt(this.state.eventKind, remainingSeconds);
                              this.logOwnerMessage("сверил время по серверу: " + remainingSeconds + "с (ждал " + this.state.eventKind + ")");
                           }

                           this.state.awaitingEventDelayResponse = false;
                        }
                     }
                  }
               } else {
                  if (this.state.phase == AutoEventLoot.Phase.SCAN) {
                     this.state.waitingForScanReply = false;
                     this.state.waitingForScanWorld = true;
                     this.state.actionTimer.reset();
                  }
               }
            } else {
               this.state.deathDetected = true;
            }
         } else if (this.state.phase == AutoEventLoot.Phase.SCAN) {
            this.logOwnerMessage("не пустило на " + this.state.scannedAnarchy + ": " + chatLine);
            this.advanceScanRoute();
         } else {
            if (this.state.phase == AutoEventLoot.Phase.GOTO
               || this.state.phase == AutoEventLoot.Phase.RETURN
               || this.state.phase == AutoEventLoot.Phase.SAVE) {
               this.logOwnerMessage("переход отклонён (" + chatLine + ") — повторяю, а не считаю, что доехал");
               this.retryAnarchyTransition();
            }
         }
      }
   }

   private void cancelBaritoneControl() {
      this.state.escapingDrowning = false;
      if (this.state.walkingAwayFromPlayer) {
         this.state.walkingAwayFromPlayer = false;
         IBaritone baritone = this.baritoneForPlayer();
         if (baritone != null) {
            mc.schedule(() -> {
               try {
                  baritone.getPathingBehavior().cancelEverything();
               } catch (Throwable ignoredControlCancelFailure) {
               }
            });
         }
      }
   }

   private int selectAndClaimLootSlot(List<Integer> slots, Random random) {
      if (this.state.openedChest == null) {
         return slots.get(random.nextInt(slots.size()));
      }

      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      List<Integer> unclaimedSlots = new ArrayList<>();

      for (int slot : slots) {
         if (!sg.EventLootCoordination.slotClaimedByOther(this.state.openedChest, slot, ownerKey)) {
            unclaimedSlots.add(slot);
         }
      }

      List<Integer> preferredSlots = unclaimedSlots.isEmpty() ? slots : unclaimedSlots;
      int selectedSlot = preferredSlots.get(random.nextInt(preferredSlots.size()));
      sg.EventLootCoordination.claimSlot(ownerKey, this.state.openedChest, selectedSlot);
      return selectedSlot;
   }

   private Vec3 randomEscapePosition() {
      Random random = new Random();
      double angleRadians = random.nextDouble() * ESCAPE_ANGLE_PI * ESCAPE_ANGLE_MULTIPLIER;
      double radius = MIN_ESCAPE_RADIUS + random.nextDouble() * ESCAPE_RADIUS_RANGE;
      double escapeX = Math.max(MIN_ESCAPE_X, Math.min(MAX_ESCAPE_X, mc.player.getX() + Math.cos(angleRadians) * radius));
      double escapeZ = Math.max(MIN_ESCAPE_Z, Math.min(MAX_ESCAPE_Z, mc.player.getZ() + Math.sin(angleRadians) * radius));
      return new Vec3(escapeX, ESCAPE_FLIGHT_Y, escapeZ);
   }

   private boolean phaseAllowsPreflightReconnect() {
      return this.state.phase == AutoEventLoot.Phase.SCAN
         || this.state.phase == AutoEventLoot.Phase.HUB
         || this.state.phase == AutoEventLoot.Phase.GOTO
         || this.state.phase == AutoEventLoot.Phase.PREPARE
         || this.state.phase == AutoEventLoot.Phase.RETURN;
   }

   private BlockPos targetedChest(boolean enderChest) {
      if (mc.player != null && mc.level != null) {
         if (mc.player.pick(mc.player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult blockHit) {
            if (blockHit.getType() != HitResult.Type.BLOCK) {
               return null;
            } else {
               return this.isChest(blockHit.getBlockPos(), enderChest) ? blockHit.getBlockPos() : null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private Player nearestOtherPlayer() {
      if (mc.level != null && mc.player != null) {
         Player nearestPlayer = null;
         double nearestDistanceSquared = PLAYER_ESCAPE_RADIUS_SQUARED;

         for (Player player : mc.level.players()) {
            if (player != mc.player && !BotSessionManager.getInstance().isKnownAccountName(player.getGameProfile().getName())) {
               double distanceSquared = player.distanceToSqr(mc.player);
               if (distanceSquared < nearestDistanceSquared) {
                  nearestDistanceSquared = distanceSquared;
                  nearestPlayer = player;
               }
            }
         }

         return nearestPlayer;
      } else {
         return null;
      }
   }

   private void tickApproach() {
      if (this.ensureFlightSuppliesAndState()) {
         if (this.state.eventApproachPoint == null) {
            this.state.eventApproachPoint = this.state.eventKind == sg.ServerEventChatParser.Kind.BEACON ? sg.BeaconApproachPosition.choose(this.state.travelPoint) : this.state.travelPoint;
            this.logOwnerMessage("точка захода " + (int)this.state.eventApproachPoint.x + " " + (int)this.state.eventApproachPoint.y + " " + (int)this.state.eventApproachPoint.z);
         }

         Vec3 approachPoint = new Vec3(this.state.eventApproachPoint.x, this.state.eventApproachPoint.y + APPROACH_HEIGHT_OFFSET, this.state.eventApproachPoint.z);
         float[] rotation = sg.EventLootFlightRotation.rotationToward(approachPoint);
         sg.EventLootFlightRotation.rotateByDistance(
            rotation[0],
            Math.min(rotation[1], this.capPitchForOverspeed(APPROACH_PITCH_CAP)),
            mc.player.position().distanceTo(approachPoint),
            APPROACH_FAST_ROTATION_DISTANCE,
            APPROACH_SLOW_ROTATION_DISTANCE
         );
         double horizontalDistance = sg.EventLootFlightRotation.horizontalDistanceTo(approachPoint);
         double verticalDistance = approachPoint.y - mc.player.getY();
         if (horizontalDistance <= APPROACH_HORIZONTAL_TOLERANCE && verticalDistance <= APPROACH_VERTICAL_TOLERANCE) {
            this.state.phase = AutoEventLoot.Phase.DIVE;
            this.logOwnerMessage("над сундуком на " + (int)mc.player.getY() + ", пикирую");
         } else {
            boolean flightStalled = mc.player.isFallFlying() && sg.EventLootFlightRotation.horizontalSpeed() < APPROACH_STALL_SPEED;
            if (flightStalled) {
               if (this.state.rocketTimer.hasElapsed(APPROACH_STALL_ROCKET_DELAY_MILLIS, false)) {
                  this.logOwnerMessage(APPROACH_STALL_ROCKET_MESSAGE);
                  this.useRocket();
               }
            } else {
               boolean needsClimb = verticalDistance > APPROACH_CLIMB_HEIGHT_THRESHOLD;
               boolean needsAcceleration = horizontalDistance > APPROACH_ACCELERATION_DISTANCE && sg.EventLootFlightRotation.horizontalSpeed() < APPROACH_ACCELERATION_SPEED;
               if ((needsClimb || needsAcceleration) && this.state.rocketTimer.hasElapsed(this.rocketIntervalMillis(), false)) {
                  this.useRocket();
               }
            }
         }
      }
   }

   private long pauseUntilNextEventMillis() {
      long waitSeconds = eventWindowPauseSeconds(this.state.reportedNextEventSeconds);
      if (waitSeconds <= 0L) {
         return DEFAULT_EVENT_PAUSE_MILLIS;
      }

      long elapsedMillis = monotonicMillis() - this.state.nextEventReportedAt;
      return Math.min(MAX_EVENT_PAUSE_MILLIS, Math.max(MIN_EVENT_PAUSE_MILLIS, waitSeconds * EVENT_PAUSE_MILLIS_PER_SECOND - elapsedMillis));
   }

   public static void recordPositionCorrection() {
      AutoEventLoot module = getModule(AutoEventLoot.class);
      if (module != null && module.isEnabled()) {
         if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(module)) {
            syncSessionState();
            AutoEventLoot.State ownerState = module.state;
            if (ownerState != null) {
               long now = monotonicMillis();
               ownerState.positionCorrectionTimes[ownerState.positionCorrectionCursor] = now;
               ownerState.positionCorrectionCursor = (ownerState.positionCorrectionCursor + 1) % ownerState.positionCorrectionTimes.length;
               long oldestCorrectionAt = ownerState.positionCorrectionTimes[ownerState.positionCorrectionCursor];
               if (oldestCorrectionAt != 0L && now - oldestCorrectionAt <= POSITION_CORRECTION_BURST_WINDOW_MILLIS) {
                  ownerState.positionCorrectionReconnectRequested = true;
               }
            }
         }
      }
   }

   private ItemStack carriedStack() {
      return mc.player != null && mc.player.containerMenu != null ? mc.player.containerMenu.getCarried() : ItemStack.EMPTY;
   }

   private boolean eatGoldenCarrot() {
      if (mc.screen != null) {
         this.setUsingMainHandItem(false);
         return false;
      }

      if (mc.player.getFoodData().getFoodLevel() >= 20) {
         this.setUsingMainHandItem(false);
         this.state.carrotUseStartedAt = 0L;
         return false;
      }

      if (!sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT)) {
         this.setUsingMainHandItem(false);
         this.state.carrotUseStartedAt = 0L;
         return false;
      }

      if (!this.selectItemForMainHand(Items.GOLDEN_CARROT)) {
         return true;
      }

      BlockHitResult blockHit = sg.SessionBlockRaycast.raycast(CARROT_INTERACTIVE_RAY_RANGE, true);
      if (blockHit != null && this.isInteractiveBlock(blockHit.getBlockPos())) {
         this.setUsingMainHandItem(false);
         this.logChangedMessage(CARROT_LOOK_AWAY_LOG_KEY, CARROT_LOOK_AWAY_MESSAGE);
         sg.EventLootFlightRotation.rotateFast(mc.player.getYRot(), CARROT_LOOK_AWAY_PITCH);
         return true;
      }

      this.state.lastLogMessageByKey.remove(CARROT_VIEW_CLEAR_LOG_KEY);
      long now = monotonicMillis();
      if (this.state.carrotUseStartedAt == 0L) {
         this.state.carrotUseStartedAt = now;
      }

      if (now - this.state.carrotUseStartedAt > CARROT_USE_TIMEOUT_MILLIS) {
         this.setUsingMainHandItem(false);
         this.state.carrotUseStartedAt = 0L;
         this.logChangedMessage(CARROT_USE_TIMEOUT_LOG_KEY, CARROT_USE_TIMEOUT_MESSAGE);
         return false;
      } else {
         this.setUsingMainHandItem(true);
         return true;
      }
   }

   private boolean isSignStorage(BlockPos position) {
      return sg.StorageTargetSearch.isSignStorage(mc.level, position);
   }

   private void clearTarget() {
      sg.EventLootCoordination.releaseAnarchy(BotSessionManager.getInstance().getCurrentOwnerKey());
      this.state.eventKind = null;
      this.state.travelPoint = null;
      this.state.eventOpenAt = 0L;
      this.state.targetAnarchy = -1;
      this.state.climbingOverTerrain = false;
   }

   private void retryAnarchyTransition() {
      switch (this.state.phase) {
         case SCAN:
            this.state.waitingForScanWorld = true;
            this.state.waitingForScanReply = false;
            this.state.scanJoinRetryPending = true;
            this.clearParsedEventStatus();
            break;
         case GOTO:
         case RETURN:
            this.state.targetAnarchyJoinSent = false;
            break;
         case SAVE:
            this.state.targetAnarchyJoinSent = false;
            this.state.storageAnarchyReached = false;
            this.state.lootSaved = false;
            this.state.storageRestockFinished = false;
            this.state.appleRestockChecked = false;
            this.state.totemRestockChecked = false;
            this.state.elytraRestockChecked = false;
            this.state.restockSwapStage = 0;
            this.state.cursorReturnAttempts = 0;
            this.state.restockStorageChest = null;
            this.state.storageSearchTimer.reset();
      }
   }

   private void tickTakeoff() {
      if (this.state.phaseStartedAt != 0L && monotonicMillis() - this.state.phaseStartedAt > TAKEOFF_TIMEOUT_MILLIS) {
         this.logOwnerMessage(
            "взлёт не идёт "
               + (monotonicMillis() - this.state.phaseStartedAt)
               + " мс на "
               + (int)mc.player.getX()
               + " "
               + (int)mc.player.getY()
               + " "
               + (int)mc.player.getZ()
               + ", земля="
               + mc.player.onGround()
               + ", в элитре="
               + mc.player.isFallFlying()
               + " — бросаю заход"
         );
         this.abortFlightForNoRockets();
      } else {
         String missingRequirement = this.hasUnexpectedChestMenu() ? sg.EventLootInventoryRules.missingRequirement(mc.player, false) : null;
         if (missingRequirement != null) {
            this.disableCurrentOwnerForFailure(missingRequirement + " (стадия " + this.state.phase + ")");
         } else if (this.hasUnexpectedChestMenu() && sg.EventLootInventoryRules.countItem(mc.player, Items.FIREWORK_ROCKET) <= 3) {
            this.disableCurrentOwnerForFailure("кончились фейерверки (занято " + sg.InventorySnapshotRecovery.occupiedSlots(mc.player) + " слотов)");
         } else if (!sg.EventLootInventoryRules.isUsableElytra(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
            this.state.jumpRequested = false;
            this.equipChestItemWhenReady(true, TAKEOFF_EQUIPMENT_DELAY_MILLIS, TAKEOFF_EQUIPMENT_CONTEXT);
         } else {
            sg.EventLootFlightRotation.rotateWithPitchStep(mc.player.getYRot(), TAKEOFF_PITCH);
            if (this.ensureTakeoff()) {
               if (this.ensureFlightSuppliesAndState()) {
                  double cruiseAltitude = sg.EventLootFlightRotation.cruiseAltitude(sg.EventLootFlightRotation.horizontalDistanceTo(this.state.travelPoint));
                  if (mc.player.getY() >= cruiseAltitude) {
                     this.state.cruiseAltitudeReached = true;
                     this.state.phase = AutoEventLoot.Phase.CRUISE;
                     this.state.actionTimer.reset();
                     this.logOwnerMessage("набрал " + (int)mc.player.getY() + ", курс на ивент");
                  }
               }
            }
         }
      }
   }

   private void trackPhaseTransition() {
      if (this.state.phase != this.state.previousPhase) {
         long phaseElapsedMillis = this.state.phaseStartedAt == 0L ? 0L : monotonicMillis() - this.state.phaseStartedAt;
         this.logOwnerMessage(
            "стадия "
               + this.state.previousPhase
               + " -> "
               + this.state.phase
               + " (в прошлой "
               + phaseElapsedMillis
               + " мс, до открытия "
               + (this.state.eventOpenAt > 0L ? (this.state.eventOpenAt - monotonicMillis()) / PHASE_DURATION_MILLIS_PER_SECOND + "с" : NO_TARGET_PHASE_DESCRIPTION)
               + ", предметов "
               + sg.InventorySnapshotRecovery.occupiedSlots(mc.player)
               + ")"
         );
         this.state.previousPhase = this.state.phase;
         this.state.phaseStartedAt = monotonicMillis();
      } else if (this.state.phaseStartedAt == 0L) {
         this.state.phaseStartedAt = monotonicMillis();
      } else if (this.state.phase != AutoEventLoot.Phase.WAIT && this.state.phase != AutoEventLoot.Phase.HUB) {
         if (monotonicMillis() - this.state.phaseStartedAt >= MAX_PHASE_DURATION_MILLIS) {
            this.logOwnerMessage("стадия " + this.state.phase + " не менялась 6 мин — сброс");
            this.resetSessionRunState();
         }
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (this.showHomePoint.getValue()) {
         if (mc.player != null && mc.level != null) {
            syncSessionState();
            if (this.state.eventApproachPoint != null) {
               int hoverHeightOffset = this.state.eventKind == sg.ServerEventChatParser.Kind.BEACON ? 25 : 30;
               Vec3 hoverPoint = new Vec3(this.state.eventApproachPoint.x, this.state.eventApproachPoint.y + hoverHeightOffset, this.state.eventApproachPoint.z);
               boolean atHoverPoint = sg.EventLootFlightRotation.horizontalDistanceTo(hoverPoint) <= HOME_RENDER_HORIZONTAL_TOLERANCE
                  && Math.abs(mc.player.getY() - hoverPoint.y) <= HOME_RENDER_VERTICAL_TOLERANCE;
               float[] color = atHoverPoint
                  ? new float[]{READY_HOME_COLOR_RED, 1.0F, READY_HOME_COLOR_BLUE, READY_HOME_COLOR_ALPHA}
                  : new float[]{1.0F, 1.0F, 1.0F, PENDING_HOME_COLOR_ALPHA};
               Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableDepthTest();
               RenderSystem.disableCull();
               RenderSystem.setShader(CoreShaders.POSITION_COLOR);
               BufferBuilder buffer = sg.WorldLineQuads.begin();
               double lineWidth = sg.WorldLineQuads.screenWidthScale(HOME_LINE_WIDTH);
               double hoverX = hoverPoint.x - cameraPosition.x;
               double hoverY = hoverPoint.y - cameraPosition.y;
               double hoverZ = hoverPoint.z - cameraPosition.z;
               sg.WorldLineQuads.appendBoxOutline(
                  buffer,
                  hoverX - HOME_BOX_MIN_X_OFFSET,
                  hoverY - HOME_BOX_MIN_Y_OFFSET,
                  hoverZ - HOME_BOX_MIN_Z_OFFSET,
                  hoverX + HOME_BOX_MAX_X_OFFSET,
                  hoverY + HOME_BOX_MAX_Y_OFFSET,
                  hoverZ + HOME_BOX_MAX_Z_OFFSET,
                  lineWidth,
                  color
               );
               float[] fillColor = new float[]{
                  color[0], color[1], color[2], HOME_VERTICAL_LINE_ALPHA
               };
               sg.WorldLineQuads.appendLine(
                  buffer,
                  hoverX,
                  hoverY - HOME_VERTICAL_LINE_MIN_Y_OFFSET,
                  hoverZ,
                  hoverX,
                  this.state.eventApproachPoint.y - cameraPosition.y,
                  hoverZ,
                  lineWidth,
                  fillColor
               );
               double eventX = this.state.eventApproachPoint.x - cameraPosition.x;
               double eventY = this.state.eventApproachPoint.y - cameraPosition.y;
               double eventZ = this.state.eventApproachPoint.z - cameraPosition.z;
               sg.WorldLineQuads.appendLine(
                  buffer,
                  eventX - EVENT_CROSS_MIN_X_OFFSET,
                  eventY,
                  eventZ,
                  eventX + EVENT_CROSS_MAX_X_OFFSET,
                  eventY,
                  eventZ,
                  lineWidth,
                  color
               );
               sg.WorldLineQuads.appendLine(
                  buffer,
                  eventX,
                  eventY,
                  eventZ - EVENT_CROSS_MIN_Z_OFFSET,
                  eventX,
                  eventY,
                  eventZ + EVENT_CROSS_MAX_Z_OFFSET,
                  lineWidth,
                  color
               );
               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
               RenderSystem.enableCull();
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private void equipOffhandTotem() {
      if (this.isTotemFunctionEnabled() && mc.player != null) {
         if (mc.screen == null) {
            if (!sg.EventLootInventoryRules.isTotem(mc.player.getOffhandItem())) {
               int totemInventorySlot = this.findTotemSlot(true);
               if (totemInventorySlot < 0) {
                  totemInventorySlot = this.findTotemSlot(false);
               }

               if (totemInventorySlot >= 0) {
                  if (this.state.offhandTotemTimer.hasElapsed(OFFHAND_TOTEM_SWAP_DELAY_MILLIS, true)) {
                     int totemMenuSlot = totemInventorySlot < 9 ? totemInventorySlot + 36 : totemInventorySlot;
                     int containerId = mc.player.inventoryMenu.containerId;
                     mc.gameMode.handleInventoryMouseClick(containerId, totemMenuSlot, 0, ClickType.PICKUP, mc.player);
                     mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, mc.player);
                     mc.gameMode.handleInventoryMouseClick(containerId, totemMenuSlot, 0, ClickType.PICKUP, mc.player);
                     this.logOwnerMessage("тотем в левую руку: слот " + totemInventorySlot + (this.findTotemSlot(true) == totemInventorySlot ? PLAIN_TOTEM_TRACE_SUFFIX : ATTRIBUTE_TOTEM_TRACE_SUFFIX));
                  }
               }
            }
         }
      }
   }

   private IBaritone baritoneForPlayer() {
      if (mc.player == null) {
         return null;
      }

      IBaritone baritone = BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
      return baritone != null ? baritone : BaritoneAPI.getProvider().getPrimaryBaritone();
   }

   private BlockPos chestNear(double radius, boolean enderChest) {
      return this.findChestNear(radius, enderChest, true);
   }

   @Subscribe
   public void onPrePlayerTick(PlayerUpdateEvent.PrePlayerTickEvent event) {
      if (this.isEnabled()) {
         syncSessionState();
         if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
            if (mc.player != null && mc.level != null) {
               SmoothRotationHandler.getInstance().applyAimRotation();
            }
         }
      }
   }

   private void tickReturn() {
      if (!this.handleRandomTeleportMenu()) {
         long remainingMillis = this.state.eventOpenAt - monotonicMillis();
         if (remainingMillis < ABANDON_OVERDUE_EVENT_THRESHOLD_MILLIS) {
            this.logOwnerMessage("ивент открылся " + -remainingMillis / OVERDUE_TRACE_MILLIS_PER_SECOND + " с назад, а я ещё не на месте — бросаю цель");
            this.clearTarget();
            this.state.phase = AutoEventLoot.Phase.SCAN;
            this.state.actionTimer.reset();
         } else if (!this.state.targetAnarchyJoinSent) {
            if (this.canSendAnarchyJoin()) {
               this.rememberAnarchyJoinWorld();
               this.joinAnarchy(this.state.targetAnarchy);
               this.state.targetAnarchyJoinSent = true;
               this.state.actionTimer.reset();
            }
         } else if (!this.state.eventDelayQuerySent) {
            if (this.pollAnarchyArrival(this.state.targetAnarchy)) {
               if (remainingMillis <= RETURN_INITIAL_DELAY_QUERY_LEAD_MILLIS) {
                  this.sendCommand(RETURN_DELAY_QUERY_COMMAND);
                  this.state.eventDelayQuerySent = true;
                  this.state.awaitingEventDelayResponse = true;
                  this.state.delayResponseKind = null;
                  this.state.actionTimer.reset();
               }
            }
         } else if (!this.state.awaitingEventDelayResponse || this.state.actionTimer.hasElapsed(RETURN_DELAY_REPLY_WAIT_MILLIS, false)) {
            this.state.awaitingEventDelayResponse = false;
            if (!this.state.quickReturn && remainingMillis <= RETURN_EAT_START_LEAD_MILLIS && remainingMillis >= RETURN_EAT_END_LEAD_MILLIS) {
               this.state.eatingBeforeReturn = this.eatGoldenCarrot();
               if (this.state.eatingBeforeReturn) {
                  return;
               }
            } else if (this.state.eatingBeforeReturn) {
               this.state.eatingBeforeReturn = false;
               this.setUsingMainHandItem(false);
            }

            if (!this.state.randomTeleportRequested) {
               if (remainingMillis <= RETURN_RANDOM_TELEPORT_LEAD_MILLIS) {
                  if (this.tryStartRandomTeleport()) {
                     this.logOwnerMessage("возврат: /rtp, до открытия " + remainingMillis + " мс");
                  }
               }
            } else if (!this.finishRandomTeleportWait()) {
               if (this.state.quickReturn || remainingMillis > RETURN_JUNK_DISCARD_MAX_LEAD_MILLIS || remainingMillis < RETURN_JUNK_DISCARD_MIN_LEAD_MILLIS || !this.discardOneJunkStack()) {
                  boolean waitingForRandomTeleport = this.state.randomTeleportRequested && this.state.randomTeleportRequestAt == 0L && this.groundClearanceBelow() > RETURN_GROUND_CLEARANCE_THRESHOLD;
                  if (!mc.player.onGround() && !waitingForRandomTeleport) {
                     if (!this.state.randomTeleportRequested || remainingMillis > RETURN_EQUIPMENT_RESET_LEAD_MILLIS) {
                        this.state.chestEquipmentTimer.reset();
                     }
                  } else if (!sg.EventLootInventoryRules.isUsableElytra(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
                     this.equipChestItemWhenReady(true, RETURN_ELYTRA_SWAP_DELAY_MILLIS, RETURN_ELYTRA_SWAP_CONTEXT);
                  } else {
                     if (!this.state.homeTeleportSent) {
                        if (remainingMillis > RETURN_HOME_TELEPORT_LEAD_MILLIS) {
                           return;
                        }

                        if (this.state.quickReturn && !this.isQuickReturnTeleportReady()) {
                           return;
                        }

                        if (!this.state.quickReturn && !this.state.returnDelayQuerySent) {
                           this.state.returnDelayQuerySent = true;
                           this.sendCommand(RETURN_FINAL_DELAY_QUERY_COMMAND);
                           this.state.awaitingEventDelayResponse = true;
                           this.state.delayResponseKind = null;
                           this.state.actionTimer.reset();
                           this.logOwnerMessage("сверяю время перед /home, сейчас до открытия " + remainingMillis + " мс");
                           return;
                        }

                        if (this.state.awaitingEventDelayResponse && !this.state.actionTimer.hasElapsed(RETURN_FINAL_DELAY_REPLY_WAIT_MILLIS, false)) {
                           return;
                        }

                        this.state.awaitingEventDelayResponse = false;
                        if (this.state.quickReturn && !this.state.quickReturnDelayQuerySent) {
                           this.state.quickReturnDelayQuerySent = true;
                           this.sendCommand(QUICK_RETURN_FINAL_DELAY_QUERY_COMMAND);
                           this.state.awaitingEventDelayResponse = true;
                           this.state.delayResponseKind = null;
                        }

                        if (this.state.randomTeleportRequestAt != 0L) {
                           this.logChangedMessage(RETURN_TELEPORT_WAIT_LOG_KEY, "жду меню телепорта, до открытия " + remainingMillis + " мс");
                           return;
                        }

                        this.equipOffhandTotem();
                        if (!sg.EventLootInventoryRules.hasItem(mc.player, Items.ENDER_PEARL)) {
                           if (sg.InventorySnapshotRecovery.isEmptyAfterDeathGrace(mc.player)) {
                              return;
                           }

                           this.finishLootAndResumeScan(RETURN_NO_PEARL_MESSAGE);
                           return;
                        }

                        this.logOwnerMessage(
                           "возврат: /home, до открытия "
                              + remainingMillis
                              + " мс, стою "
                              + (int)mc.player.getX()
                              + " "
                              + (int)mc.player.getY()
                              + " "
                              + (int)mc.player.getZ()
                              + ", на груди "
                              + mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem()
                        );
                        this.sendCommand(RETURN_HOME_COMMAND);
                        this.state.homeTeleportSent = true;
                        this.state.homeReturnedAt = monotonicMillis();
                        this.state.phase = AutoEventLoot.Phase.HOVER;
                        this.state.Ьн = 0L;
                        this.state.чХ = true;
                        this.state.rocketTimer.reset();
                        this.state.actionTimer.reset();
                        long takeoffDelayMillis = this.takeoffDelayMillis();
                        this.logOwnerMessage(
                           takeoffDelayMillis == 0L
                              ? RETURN_HOME_TAKEOFF_MESSAGE
                              : "дома, взлетаю через "
                                 + takeoffDelayMillis
                                 + " мс (пауза для "
                                 + (this.state.eventKind == sg.ServerEventChatParser.Kind.BEACON ? BEACON_TAKEOFF_TRACE_KIND : METEOR_TAKEOFF_TRACE_KIND)
                                 + ")"
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private long rocketBrakeIntervalMillis() {
      return Math.max(MIN_BRAKE_ROCKET_INTERVAL_MILLIS, this.rocketIntervalMillis() - BRAKE_ROCKET_INTERVAL_REDUCTION_MILLIS);
   }

   private boolean hasLootedChests() {
      return this.state.lootedChestCount > 0;
   }

   private void resetWorkerScanRoute() {
      this.state.foundCandidates.clear();
      this.state.pendingEvents.clear();
      this.state.scanRoute.clear();
      int[] workerPartition = sg.EventLootCoordination.workerPartition(BotSessionManager.getInstance().getCurrentOwnerKey());
      int workerIndex = workerPartition[0];
      int workerCount = Math.max(1, workerPartition[1]);
      this.state.scanWorkerCount = workerCount;
      int storageAnarchy = this.storageAnarchy();
      List<Integer> anarchies = this.availableAnarchies();
      anarchies.remove(Integer.valueOf(storageAnarchy));
      Collections.sort(anarchies);

      for (int partitionIndex = workerIndex;
         partitionIndex < anarchies.size();
         partitionIndex += workerCount
      ) {
         this.state.scanRoute.add(anarchies.get(partitionIndex));
      }

      Collections.shuffle(this.state.scanRoute, new Random());
      this.state.scanRouteIndex = 0;
      this.state.waitingForScanners = false;
      this.state.scanRoundTimer.reset();
      sg.EventLootCoordination.setWorkerFinished(BotSessionManager.getInstance().getCurrentOwnerKey(), false);
      if (workerCount > 1) {
         this.logOwnerMessage(
            "моя часть обхода: "
               + this.state.scanRoute.size()
               + " из "
               + anarchies.size()
               + " (я "
               + (workerIndex + 1)
               + " из "
               + workerCount
               + ")"
         );
      }
   }

   private void tickScanByAnarchy() {
      if (this.searchMode.isSelected(API_SCAN_MODE)) {
         this.tickApiScan();
      } else {
         long sharedPauseUntil = sg.EventLootCoordination.sharedPauseUntil();
         if (sharedPauseUntil > 0L && !this.state.waitingForScanWorld && !this.state.waitingForScanReply && this.state.foundCandidates.isEmpty()) {
            this.pauseInHub(OTHER_WORKERS_PAUSE_REASON, sharedPauseUntil - monotonicMillis());
         } else if (this.state.scanAdvancePending) {
            if (this.canSendAnarchyJoin()) {
               this.advanceScanRoute();
            }
         } else if (BossHealthOverlay.isHub && !this.state.waitingForScanWorld) {
            if (this.state.actionTimer.hasElapsed(SCAN_HUB_ADVANCE_DELAY_MILLIS, true)) {
               this.advanceScanRoute();
            }
         } else if (this.state.waitingForScanWorld) {
            if (BossHealthOverlay.isHub && this.canSendAnarchyJoin() && this.state.actionTimer.hasElapsed(SCAN_JOIN_RETRY_DELAY_MILLIS, true)) {
               if (++this.state.scanRetryCount > 2) {
                  this.logOwnerMessage("не смог зайти на " + this.state.scannedAnarchy + " из хаба");
                  this.state.revisitingUpcomingEvent = false;
                  this.state.upcomingEventAnarchy = -1;
                  this.advanceScanRoute();
               } else {
                  this.rememberAnarchyJoinWorld();
                  this.joinAnarchy(this.state.scannedAnarchy);
               }
            } else if (this.state.scanJoinRetryPending) {
               if (this.canSendAnarchyJoin()) {
                  this.state.scanJoinRetryPending = false;
                  this.rememberAnarchyJoinWorld();
                  this.state.actionTimer.reset();
                  this.joinAnarchy(this.state.scannedAnarchy);
               }
            } else if (this.pollAnarchyArrival(this.state.scannedAnarchy)) {
               this.sendCommand(SCAN_DELAY_QUERY_COMMAND);
               this.state.waitingForScanWorld = false;
               this.state.waitingForScanReply = true;
               this.state.scanQuerySentAt = monotonicMillis();
               this.state.lastScanReplyAt = 0L;
               this.state.scanNextEventSeconds = UNKNOWN_SCAN_QUERY_SECONDS;
               this.state.scanDelayQueryFailed = false;
            }
         } else if (!this.state.waitingForScanReply) {
            this.advanceScanRoute();
         } else {
            long now = monotonicMillis();
            boolean chatQuiet = this.state.lastScanReplyAt > 0L && now - this.state.lastScanReplyAt >= SCAN_REPLY_QUIET_MILLIS;
            boolean replyTimeout = now - this.state.scanQuerySentAt >= SCAN_REPLY_TIMEOUT_MILLIS;
            if (chatQuiet || replyTimeout) {
               this.consumeParsedEventStatus();
               this.state.waitingForScanReply = false;
               if (this.state.revisitingUpcomingEvent) {
                  this.state.revisitingUpcomingEvent = false;
                  if (this.chooseFoundEvent()) {
                     return;
                  }

                  this.state.upcomingEventAnarchy = -1;
               }

               long waitSeconds = this.state.foundCandidates.isEmpty() && !this.state.scanDelayQueryFailed ? eventWindowPauseSeconds(this.state.scanNextEventSeconds) : 0L;
               if (waitSeconds > 0L) {
                  sg.EventLootCoordination.extendSharedPause(monotonicMillis() + waitSeconds * SHARED_PAUSE_MILLIS_PER_SECOND);
                  this.pauseInHub("до отметки " + waitSeconds + " с", waitSeconds * SCAN_PAUSE_MILLIS_PER_SECOND);
               } else if (this.state.scanNextEventSeconds < 0L && !this.state.scanDelayQueryFailed && ++this.state.scanRetryCount <= 2) {
                  this.state.waitingForScanWorld = true;
                  this.state.anarchyJoinWorld = null;
                  this.state.worldChangedAt = monotonicMillis();
                  this.state.actionTimer.reset();
                  this.logOwnerMessage("ответа нет, повтор на анархии " + this.state.scannedAnarchy);
               } else {
                  this.advanceScanRoute();
               }
            }
         }
      }
   }

   private boolean takeAppleFromStorage(ChestMenu chestMenu) {
      int containerSize = chestMenu.getContainer().getContainerSize();
      int appleSlot = -1;

      for (int containerSlot = 0; containerSlot < containerSize; containerSlot++) {
         if (chestMenu.getSlot(containerSlot).getItem().getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
            appleSlot = containerSlot;
            break;
         }
      }

      if (appleSlot < 0) {
         this.logOwnerMessage(APPLE_STORAGE_EMPTY_MESSAGE);
         return false;
      }

      int emptyHotbarSlot = -1;

      for (int hotbarMenuSlot = containerSize + 27;
         hotbarMenuSlot < chestMenu.slots.size();
         hotbarMenuSlot++
      ) {
         if (chestMenu.getSlot(hotbarMenuSlot).getItem().isEmpty()) {
            emptyHotbarSlot = hotbarMenuSlot;
            break;
         }
      }

      if (emptyHotbarSlot < 0) {
         this.logOwnerMessage(APPLE_HOTBAR_FULL_MESSAGE);
         return false;
      } else {
         this.moveOneItem(chestMenu, appleSlot, emptyHotbarSlot);
         this.logOwnerMessage(APPLE_RESTOCKED_MESSAGE);
         return true;
      }
   }

   private int onlinePlayerCount() {
      try {
         return mc.getConnection() == null ? -1 : mc.getConnection().getOnlinePlayers().size();
      } catch (Throwable ignoredPlayerListFailure) {
         return -1;
      }
   }

   private boolean selectConfiguredRocket() {
      int flightLevel = this.fireworkFlightLevel();
      return flightLevel > 0 && this.matchingRocketCount() > 0
         ? this.selectStackForMainHand(
            rocketStack -> rocketStack.getItem() == Items.FIREWORK_ROCKET
               && sg.EventLootInventoryRules.rocketFlightDuration(rocketStack) == flightLevel
         )
         : this.selectItemForMainHand(Items.FIREWORK_ROCKET);
   }

   private boolean shouldWaitForCombatTag() {
      boolean inCombat;
      try {
         inCombat = ClientWorldUtils.isInCombat();
      } catch (Throwable ignoredCombatStatusFailure) {
         return false;
      }

      if (!inCombat) {
         if (this.state.combatWaitStartedAt != 0L) {
            this.logOwnerMessage(COMBAT_FINISHED_MESSAGE);
            this.state.combatWaitStartedAt = 0L;
         }

         return false;
      } else {
         long now = monotonicMillis();
         if (this.state.combatWaitStartedAt == 0L) {
            this.state.combatWaitStartedAt = now;
         }

         if (now - this.state.combatWaitStartedAt > MAX_COMBAT_WAIT_MILLIS) {
            this.logChangedMessage(COMBAT_TIMEOUT_LOG_KEY, COMBAT_TIMEOUT_MESSAGE);
            return false;
         } else {
            this.logChangedMessage(COMBAT_WAIT_LOG_KEY, COMBAT_WAIT_MESSAGE);
            return true;
         }
      }
   }

   private void pickupMenuSlot(ChestMenu chestMenu, int slot) {
      mc.gameMode.handleInventoryMouseClick(chestMenu.containerId, slot, 0, ClickType.PICKUP, mc.player);
   }

   private int anarchyFromScoreboard() {
      try {
         if (mc.level == null) {
            return -1;
         }

         for (Objective objective : mc.level.getScoreboard().getObjectives()) {
            String objectiveName = objective.getDisplayName().getString();
            if (objectiveName.contains(ANARCHY_SCOREBOARD_PREFIX)) {
               String[] anarchyParts = objectiveName.split(ANARCHY_SCOREBOARD_SPLIT_PREFIX);
               if (anarchyParts.length > 1) {
                  String digits = anarchyParts[1].replaceAll(NON_DIGIT_SCOREBOARD_PATTERN, "");
                  if (!digits.isEmpty()) {
                     return Integer.parseInt(digits);
                  }
               }
               break;
            }
         }
      } catch (Exception ignoredScoreboardFailure) {
      }

      return -1;
   }

   private int matchingRocketCount() {
      int flightLevel = this.fireworkFlightLevel();
      int rocketCount = 0;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = mc.player.getInventory().getItem(inventorySlot);
         if (stack.getItem() == Items.FIREWORK_ROCKET && sg.EventLootInventoryRules.rocketFlightDuration(stack) == flightLevel) {
            rocketCount += stack.getCount();
         }
      }

      return rocketCount;
   }

   private void boostFlightIfSlow() {
      if (!(sg.EventLootFlightRotation.horizontalSpeed() >= MIN_CRUISE_BOOST_SPEED)) {
         if (this.state.rocketTimer.hasElapsed(this.rocketIntervalMillis(), false)) {
            this.useRocket();
         }
      }
   }

   private void walkToChestGoal(BlockPos position) {
      this.state.targetChest = null;
      if (mc.player.distanceToSqr(Vec3.atCenterOf(position)) > MAX_WALK_CHEST_DISTANCE_SQUARED) {
         this.cancelWalkGoal();
      } else if (!position.equals(this.state.walkGoalChest)) {
         this.state.walkGoalChest = position.immutable();
         IBaritone baritone = this.baritoneForPlayer();
         if (baritone != null) {
            BotSessionManager.configureSmoothLook();
            int goalX = position.getX();
            int goalY = position.getY();
            int goalZ = position.getZ();
            mc.schedule(
               () -> {
                  try {
                     baritone.getCustomGoalProcess()
                        .setGoalAndPath(new GoalNear(new BetterBlockPos(goalX, goalY, goalZ), 3));
                  } catch (Throwable ignoredChestPathFailure) {
                  }
               }
            );
         }
      }
   }

   private void tickLoot() {
      long now = monotonicMillis();
      this.trackItemUse();
      boolean leftEventArea = this.hasPearlLeftEventArea();
      if (leftEventArea || !this.eatAppleIfThreatened()) {
         if (mc.screen == null && this.state.pearlThrown && sg.EventLootInventoryRules.isUsableElytra(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
            this.equipChestItemWhenReady(false, LOOT_CHESTPLATE_SWAP_DELAY_MILLIS, LOOT_CHESTPLATE_SWAP_CONTEXT);
         }

         if (!leftEventArea && now - this.state.lootStartedAt <= MAX_LOOT_DURATION_MILLIS) {
            if (!(mc.player.containerMenu instanceof ChestMenu chestMenu)) {
               if (mc.player.onGround()) {
                  this.openLootChest();
               } else if (this.state.lootTraceTimer.hasElapsed(LOOT_AIRBORNE_TRACE_INTERVAL_MILLIS, true)) {
                  this.logOwnerMessage("жду земли: Y=" + (int)mc.player.getY() + ", в элитре=" + mc.player.isFallFlying());
               }
            } else {
               this.state.lastLogMessageByKey.remove(LOOT_AIRBORNE_CLEAR_LOG_KEY);
               this.state.targetChest = null;
               Container container = chestMenu.getContainer();
               if (this.state.observedLootChest != this.state.openedChest) {
                  this.state.observedLootChest = this.state.openedChest;
                  this.state.lootClickCount = 0;
                  this.state.lootCountdownStarted = false;
                  this.logOwnerMessage("окно сундука открыто: слотов " + container.getContainerSize() + ", непустых " + this.occupiedContainerSlots(container));
               }

               List<Integer> lootSlots = new ArrayList<>();

               for (int containerSlot = 0; containerSlot < container.getContainerSize(); containerSlot++) {
                  if (!container.getItem(containerSlot).isEmpty()) {
                     lootSlots.add(containerSlot);
                  }
               }

               if (!lootSlots.isEmpty()) {
                  this.state.lootActivityAt = 0L;
                  if (!this.state.lootCountdownStarted) {
                     this.state.lootCountdownStarted = true;
                     this.state.lootStartedAt = monotonicMillis();
                     this.logOwnerMessage(LOOT_COUNTDOWN_STARTED_MESSAGE);
                  }
               }

               if (lootSlots.isEmpty()) {
                  if (this.state.lootActivityAt == 0L) {
                     this.state.lootActivityAt = monotonicMillis();
                  }

                  if (monotonicMillis() - this.state.lootActivityAt > EMPTY_LOOT_CHEST_GRACE_MILLIS) {
                     this.state.lootedChestCount++;
                     this.logOwnerMessage("сундук разобран за " + this.state.lootClickCount + " кликов, всего " + this.state.lootedChestCount);
                     if (this.state.openedChest != null) {
                        this.state.excludedChests.add(this.state.openedChest);
                        sg.EventLootCoordination.markChestLooted(this.state.openedChest);
                     }

                     this.state.openedChest = null;
                     sg.EventLootCoordination.releaseChest(BotSessionManager.getInstance().getCurrentOwnerKey());
                     sg.EventLootCoordination.releaseSlots(BotSessionManager.getInstance().getCurrentOwnerKey());
                     mc.player.closeContainer();
                     this.state.lootActivityAt = 0L;
                     this.state.actionTimer.reset();
                  }
               } else {
                  this.state.lootActivityAt = 0L;
                  if (this.state.actionTimer.hasElapsed(30 + new Random().nextInt(20), true)) {
                     if (this.isPlayerUsingItem()) {
                        this.state.clicksDuringItemUse++;
                        this.logChangedMessage(LOOT_EATING_PAUSE_LOG_KEY, LOOT_EATING_PAUSE_MESSAGE);
                     } else {
                        this.state.lastLogMessageByKey.remove(LOOT_EATING_CLEAR_KEY);
                        Random random = new Random();
                        if (!chestMenu.getCarried().isEmpty()) {
                           for (int playerMenuSlot = container.getContainerSize();
                              playerMenuSlot < chestMenu.slots.size();
                              playerMenuSlot++
                           ) {
                              if (chestMenu.getSlot(playerMenuSlot).getItem().isEmpty()) {
                                 mc.gameMode
                                    .handleInventoryMouseClick(
                                       chestMenu.containerId, playerMenuSlot, 0, ClickType.PICKUP, mc.player
                                    );
                                 return;
                              }
                           }
                        }

                        if (this.state.lootTraceTimer.hasElapsed(LOOT_PROGRESS_TRACE_INTERVAL_MILLIS, true)) {
                           this.logOwnerMessage(
                              "разбираю: в сундуке "
                                 + lootSlots.size()
                                 + ", кликов "
                                 + this.state.lootClickCount
                                 + ", прошло "
                                 + (now - this.state.lootStartedAt)
                                 + " мс, у меня "
                                 + sg.InventorySnapshotRecovery.occupiedSlots(mc.player)
                                 + " слотов занято"
                           );
                        }

                        this.state.lootClickCount++;
                        int lootSlot = this.selectAndClaimLootSlot(lootSlots, random);
                        ClickType[] clickTypes = new ClickType[]{ClickType.PICKUP, ClickType.QUICK_MOVE, ClickType.PICKUP_ALL};
                        mc.gameMode
                           .handleInventoryMouseClick(
                              chestMenu.containerId,
                              lootSlot,
                              random.nextInt(2),
                              clickTypes[random.nextInt(clickTypes.length)],
                              mc.player
                           );
                        this.state.lootActivityAt = monotonicMillis();
                     }
                  }
               }
            }
         } else {
            this.cancelWalkGoal();
            if (mc.screen != null) {
               mc.player.closeContainer();
            } else if (!this.escapeDrowning()) {
               if (!this.isJunkDiscardFunctionEnabled() || !this.discardJunk()) {
                  if (!this.eatGoldenCarrot()) {
                     if (ClientWorldUtils.isInCombat()) {
                        this.state.lootQuietStartedAt = 0L;
                        this.walkAwayFromPlayer();
                     } else {
                        this.cancelBaritoneControl();
                        if (this.state.lootQuietStartedAt == 0L) {
                           this.state.lootQuietStartedAt = now;
                        }

                        if (now - this.state.lootQuietStartedAt > LOOT_FINISH_QUIET_MILLIS) {
                           this.finishLootAndBeginSave(LOOT_FINISHED_REASON);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void tickCruise() {
      if (this.ensureFlightSuppliesAndState()) {
         double horizontalDistance = sg.EventLootFlightRotation.horizontalDistanceTo(this.state.travelPoint);
         Vec3 cruisePoint = new Vec3(this.state.travelPoint.x, Math.max(this.state.travelPoint.y, mc.player.getY()), this.state.travelPoint.z);
         this.state.climbingOverTerrain = sg.EventLootFlightRotation.shouldClimbOverTerrain(cruisePoint, this.state.climbingOverTerrain);
         if (this.state.climbingOverTerrain) {
            float[] rotation = sg.EventLootFlightRotation.rotationToward(cruisePoint);
            sg.EventLootFlightRotation.rotateFast(rotation[0], CRUISE_CLIMB_PITCH);
            if (this.state.rocketTimer.hasElapsed(this.rocketIntervalMillis(), false)) {
               this.useRocket();
            }
         } else {
            sg.EventLootFlightRotation.rotateFastToward(cruisePoint);
            this.boostFlightIfSlow();
         }

         if (horizontalDistance <= CRUISE_APPROACH_DISTANCE) {
            this.state.phase = AutoEventLoot.Phase.APPROACH;
            this.state.eventApproachPoint = null;
            this.state.actionTimer.reset();
            this.logOwnerMessage("подхожу, до точки " + (int)horizontalDistance);
         }
      }
   }

   private void joinAnarchy(int anarchy) {
      if (!this.shouldWaitForCombatTag()) {
         this.state.lastAnarchyJoinSentAt = monotonicMillis();
         this.sendCommand("an" + anarchy);
      }
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      if (BritvaClient.betaAccess) {
         syncSessionState();
         if (!BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
            return;
         }

         if (this.state.jumpRequested && (this.state.phase == AutoEventLoot.Phase.TAKEOFF || this.state.phase == AutoEventLoot.Phase.HOVER)) {
            event.setJump(true);
         }
      }
   }

   private static long secondsUntil(long deadline) {
      return Math.max(0L, (deadline - monotonicMillis()) / MILLIS_PER_SECOND);
   }

   private static int durabilityPercent(ItemStack stack) {
      return !stack.isEmpty() && stack.getMaxDamage() > 0
         ? (int)Math.round(DURABILITY_PERCENT_MULTIPLIER * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage())
         : 100;
   }

   private boolean hasUsableTotem() {
      return sg.EventLootInventoryRules.isTotem(mc.player.getOffhandItem()) || this.findTotemSlot(false) >= 0;
   }

   private String equipChestItem(boolean equipElytra) {
      String equipmentName = equipElytra ? ELYTRA_EQUIPMENT_DESCRIPTION : CHESTPLATE_EQUIPMENT_DESCRIPTION;
      if (mc.screen != null) {
         return "надеть " + equipmentName + " нельзя: открыто окно " + mc.screen.getClass().getSimpleName();
      }

      ItemStack currentChestStack = mc.player.getItemBySlot(EquipmentSlot.CHEST);
      boolean wearingElytra = currentChestStack.getItem() == Items.ELYTRA;
      if (wearingElytra == equipElytra) {
         return null;
      }

      int sourceMenuSlot = -1;
      int bestDurabilityPercent = -1;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = mc.player.getInventory().getItem(inventorySlot);
         if (!stack.isEmpty()) {
            boolean matchesChestType = equipElytra
               ? sg.EventLootInventoryRules.isUsableElytra(stack)
               : sg.EventLootInventoryRules.isCombatChestplate(stack);
            if (matchesChestType) {
               int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
               if (!equipElytra) {
                  sourceMenuSlot = menuSlot;
                  break;
               }

               int durabilityPercent = durabilityPercent(stack);
               if (durabilityPercent > bestDurabilityPercent) {
                  bestDurabilityPercent = durabilityPercent;
                  sourceMenuSlot = menuSlot;
               }
            }
         }
      }

      if (sourceMenuSlot == -1) {
         return "надеть "
            + equipmentName
            + " нечем: в инвентаре нет (занято "
            + sg.InventorySnapshotRecovery.occupiedSlots(mc.player)
            + " слотов"
            + (sg.InventorySnapshotRecovery.isEmptyAfterDeathGrace(mc.player) ? CHEST_EQUIPMENT_INVENTORY_UNTRUSTED_SUFFIX : "")
            + ")";
      }

      int containerId = mc.player.inventoryMenu.containerId;
      mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, 6, 0, ClickType.PICKUP, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
      this.logChangedMessage(
         CHEST_EQUIPMENT_SWAPPED_LOG_KEY,
         "свап груди: слот "
            + sourceMenuSlot
            + " -> 6, надеваю "
            + equipmentName
            + (equipElytra ? " на " + bestDurabilityPercent + "%" : "")
            + ", было "
            + currentChestStack.getItem()
      );
      return null;
   }

   private void tickRestockAtStorage() {
      boolean needsSupplies = !this.state.storageRestockFinished
         && (
            this.isAppleFunctionEnabled() && this.appleHotbarSlot() < 0
               || this.isTotemFunctionEnabled() && !this.hasUsableTotem()
               || this.needsMatchingRockets()
               || this.carrotCount() < 32
               || this.pearlCount() <= 3
               || !this.state.elytraRestockChecked
         );
      if (!needsSupplies) {
         if (mc.player.containerMenu != mc.player.inventoryMenu) {
            mc.player.closeContainer();
         } else {
            ClientChat.send(LOOT_SAVED_CHAT_MESSAGE);
            this.logOwnerMessage(SAVE_FINISHED_MESSAGE);
            this.finishSaveAttempt();
         }
      } else if (mc.player.containerMenu instanceof ChestMenu chestMenu) {
         if (this.state.actionTimer.hasElapsed(RESTOCK_ACTION_DELAY_MILLIS, true)) {
            if (!this.restockFromStorage(chestMenu)) {
               this.state.storageRestockFinished = true;
            }
         }
      } else if (!this.state.chestSearchTimer.hasElapsed(RESTOCK_ROTATION_HOLD_MILLIS, true)) {
         if (this.state.restockStorageChest != null) {
            sg.EventLootFlightRotation.rotateNeuralStableToward(this.state.chestRotationSmoother, Vec3.atCenterOf(this.state.restockStorageChest));
         }
      } else {
         if (this.state.restockStorageChest == null) {
            this.state.restockStorageChest = sg.StorageTargetSearch.findBestNearby(mc.level, mc.player, STORAGE_RESTOCK_SEARCH_RADIUS, this::hasClearViewOfBlock);
            this.state.chestOpenAttempts = 0;
            if (this.state.restockStorageChest == null) {
               if (this.state.storageSearchTimer.hasElapsed(STORAGE_RESTOCK_SEARCH_TIMEOUT_MILLIS, true)) {
                  this.logOwnerMessage(STORAGE_RESTOCK_MISSING_MESSAGE);
                  this.state.storageRestockFinished = true;
               }

               return;
            }

            this.state.actionTimer.setElapsed(STORAGE_RESTOCK_INITIAL_ELAPSED_MILLIS);
            this.logOwnerMessage(
               "беру припасы: "
                  + sg.StorageTargetSearch.describe(mc.level, this.state.restockStorageChest)
                  + " "
                  + this.state.restockStorageChest.getX()
                  + " "
                  + this.state.restockStorageChest.getY()
                  + " "
                  + this.state.restockStorageChest.getZ()
            );
         }

         BlockPos targetedStorageHalf = this.targetedContainerHalf(this.state.restockStorageChest);
         if (targetedStorageHalf != null) {
            if (this.state.actionTimer.hasElapsed(STORAGE_RESTOCK_OPEN_DELAY_MILLIS, true)) {
               if (!this.selectSafeChestOpeningSlot()) {
                  this.tryOpenChest(targetedStorageHalf);
                  if (++this.state.chestOpenAttempts > 3) {
                     this.logOwnerMessage(STORAGE_RESTOCK_OPEN_FAILED_MESSAGE);
                     this.state.storageRestockFinished = true;
                  }
               }
            }
         } else {
            sg.EventLootFlightRotation.rotateNeuralStableToward(this.state.chestRotationSmoother, Vec3.atCenterOf(this.state.restockStorageChest));
         }
      }
   }

   private boolean finishRandomTeleportWait() {
      if (this.state.randomTeleportRequested && this.state.randomTeleportRequestAt != 0L && mc.screen == null) {
         if (monotonicMillis() - this.state.randomTeleportRequestAt < TELEPORT_MENU_TIMEOUT_BASE_MILLIS + this.currentPingMillis() * TELEPORT_MENU_TIMEOUT_PING_MULTIPLIER) {
            return false;
         }

         this.logOwnerMessage(TELEPORT_MENU_TIMEOUT_MESSAGE);
         this.state.randomTeleportRequested = false;
         this.state.randomTeleportRequestAt = 0L;
         this.state.randomTeleportRetryAt = monotonicMillis() + TELEPORT_MENU_RETRY_MILLIS;
         return true;
      } else {
         return false;
      }
   }

   private boolean hasPearlLeftEventArea() {
      if (this.state.eventApproachPoint != null && mc.player != null) {
         double deltaX = mc.player.getX() - this.state.eventApproachPoint.x;
         double deltaZ = mc.player.getZ() - this.state.eventApproachPoint.z;
         double horizontalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (horizontalDistance <= MAX_EVENT_PEARL_DISTANCE) {
            this.state.hasReachedEventArea = true;
            return false;
         }

         if (!this.state.hasReachedEventArea) {
            return false;
         }

         this.logChangedMessage(PEARL_LEFT_EVENT_LOG_KEY, "жемчуг увёл с ивента: до точки " + (int)horizontalDistance + ", разобрано " + this.state.lootedChestCount + " — заканчиваю сбор");
         return true;
      } else {
         return false;
      }
   }

   private boolean isSafeChestOpeningStack(ItemStack stack) {
      return stack.isEmpty()
         || stack.getItem() == Items.GOLDEN_CARROT
         || stack.getItem() == Items.FIREWORK_ROCKET;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (BritvaClient.betaAccess) {
         if (event.isReceive()) {
            if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
               Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
               if (ownerKey != null) {
                  String chatLine;
                  try {
                     chatLine = chatPacket.content().getString().trim();
                  } catch (Throwable ignoredChatReadFailure) {
                     return;
                  }

                  if (!chatLine.isEmpty()) {
                     Queue<String> ownerQueue = chatLinesByOwner.computeIfAbsent(
                        ownerKey, newOwnerKey -> new ConcurrentLinkedQueue<>()
                     );
                     if (ownerQueue.size() >= 128) {
                        ownerQueue.poll();
                     }

                     ownerQueue.add(chatLine);
                  }
               }
            }
         }
      }
   }

   private void equipChestItemWhenReady(boolean equipElytra, long delayMillis, String failureContext) {
      if (this.state.chestEquipmentTimer.hasElapsed(delayMillis, false)) {
         String equipmentFailure = this.equipChestItem(equipElytra);
         if (equipmentFailure == null) {
            this.state.chestEquipmentTimer.reset();
         } else {
            this.logChangedMessage(CHEST_EQUIPMENT_FAILED_LOG_KEY, failureContext + ": " + equipmentFailure);
         }
      }
   }

   private void pauseInHub(String reason, long durationMillis) {
      if (this.shouldWaitForCombatTag()) {
         this.state.deferredHubPauseReason = reason;
         this.state.deferredHubPauseMillis = durationMillis;
      } else {
         this.state.deferredHubPauseReason = null;
         this.state.phase = AutoEventLoot.Phase.HUB;
         this.state.hubPauseUntil = monotonicMillis() + durationMillis;
         this.state.actionTimer.reset();
         if (!BossHealthOverlay.isHub) {
            this.sendCommand(PAUSE_HUB_COMMAND);
         }

         this.logOwnerMessage("в хаб на " + durationMillis / PAUSE_TRACE_MILLIS_PER_SECOND + " с: " + reason);
         ClientChat.send("§7[Ивенты] Жду волну: §f" + durationMillis / PAUSE_CHAT_MILLIS_PER_SECOND + "§7 с (" + reason + ")");
      }
   }

   private void trackItemUse() {
      if (mc.player != null) {
         boolean usingItem = mc.player.isUsingItem();
         if (this.state.wasUsingItem && !usingItem) {
            ItemStack mainHandStack = mc.player.getMainHandItem();
            this.logOwnerMessage(
               "еда оборвалась: оставалось "
                  + this.state.lastUseTicksRemaining
                  + " тиков, чарок "
                  + sg.EventLootInventoryRules.countItem(mc.player, Items.ENCHANTED_GOLDEN_APPLE)
                  + ", щит "
                  + (int)mc.player.getAbsorptionAmount()
                  + ", окно "
                  + (mc.screen == null ? NO_SCREEN_TRACE_DESCRIPTION : mc.screen.getClass().getSimpleName())
                  + ", слот "
                  + mc.player.getInventory().selected
                  + " (был "
                  + this.state.itemUseStartedSlot
                  + "), в руке "
                  + (mainHandStack.isEmpty() ? EMPTY_MAIN_HAND_TRACE_DESCRIPTION : mainHandStack.getItem() + " x" + mainHandStack.getCount())
                  + ", кликов за еду "
                  + this.state.clicksDuringItemUse
            );
            this.state.appleUseTimer.setElapsed(INTERRUPTED_ITEM_USE_ELAPSED_MILLIS);
         }

         if (!this.state.wasUsingItem && usingItem) {
            this.state.itemUseStartedSlot = mc.player.getInventory().selected;
            this.state.clicksDuringItemUse = 0;
            this.state.itemUseStartedAt = monotonicMillis();
         }

         if (usingItem && this.state.itemUseStartedAt != 0L && monotonicMillis() - this.state.itemUseStartedAt > STUCK_ITEM_USE_TIMEOUT_MILLIS) {
            this.logOwnerMessage("использование залипло на " + (monotonicMillis() - this.state.itemUseStartedAt) + " мс — сбрасываю");
            if (mc.gameMode != null) {
               mc.gameMode.releaseUsingItem(mc.player);
            }

            mc.player.stopUsingItem();
            this.state.itemUseStartedAt = 0L;
            this.state.appleUseHoldUntil = 0L;
            usingItem = false;
         }

         this.state.wasUsingItem = usingItem;
         if (usingItem) {
            this.state.lastUseTicksRemaining = mc.player.getUseItemRemainingTicks();
         }
      }
   }

   private void clearParsedEventStatus() {
      this.state.parsedEventKind = null;
      this.state.parsedEventStatusSeen = false;
      this.state.parsedEventSeconds = UNKNOWN_PARSED_STATUS_SECONDS;
      this.state.parsedEventAlreadyOpen = false;
      this.state.parsedEventCoordinates = null;
   }

   private void tickDive() {
      if (this.ensureFlightSuppliesAndState()) {
         int hoverHeightOffset = this.state.eventKind == sg.ServerEventChatParser.Kind.BEACON ? 25 : 30;
         Vec3 hoverPoint = new Vec3(this.state.eventApproachPoint.x, this.state.eventApproachPoint.y + hoverHeightOffset, this.state.eventApproachPoint.z);
         float[] rotation = sg.EventLootFlightRotation.rotationToward(hoverPoint);
         sg.EventLootFlightRotation.rotateByDistance(
            rotation[0],
            Math.min(rotation[1], this.capPitchForOverspeed(DIVE_PITCH_CAP)),
            mc.player.position().distanceTo(hoverPoint),
            DIVE_FAST_ROTATION_DISTANCE,
            DIVE_SLOW_ROTATION_DISTANCE
         );
         if (mc.player.isFallFlying() && this.state.rocketTimer.hasElapsed(this.rocketBrakeIntervalMillis(), false)) {
            this.useRocket();
         }

         boolean nearHorizontally = sg.EventLootFlightRotation.horizontalDistanceTo(hoverPoint) <= DIVE_HORIZONTAL_TOLERANCE;
         boolean nearVertically = Math.abs(mc.player.getY() - hoverPoint.y) <= DIVE_VERTICAL_TOLERANCE;
         if (nearHorizontally && nearVertically) {
            long now = monotonicMillis();
            boolean quickReturn = this.state.eventOpenAt > 0L && this.state.eventOpenAt - now <= QUICK_RETURN_LEAD_MILLIS;
            sg.EventLootFlightRotation.rotate(mc.player.getYRot(), HOME_SET_PITCH);
            this.sendCommand(SET_HOME_COMMAND);
            this.logOwnerMessage(
               String.format(
                  Locale.ROOT, HOME_POSITION_TRACE_FORMAT, sg.EventLootFlightRotation.horizontalDistanceTo(hoverPoint), mc.player.getY() - hoverPoint.y, sg.EventLootFlightRotation.horizontalSpeed()
               )
            );
            this.sendCommand(quickReturn ? QUICK_RETURN_COMMAND : ESCAPE_SPAWN_COMMAND);
            ClientChat.send(HOME_FIXED_CHAT_MESSAGE);
            this.logOwnerMessage("дом над ивентом, " + (quickReturn ? QUICK_RETURN_TRACE_DESCRIPTION : SPAWN_ESCAPE_TRACE_DESCRIPTION) + ", до открытия " + secondsUntil(this.state.eventOpenAt) + "с");
            this.state.quickReturn = quickReturn;
            this.state.quickRandomTeleportStartedAt = quickReturn ? now : 0L;
            this.state.quickReturnDelayQuerySent = false;
            if (quickReturn) {
               this.state.phase = AutoEventLoot.Phase.RETURN;
               this.state.targetAnarchyJoinSent = true;
               this.state.eventDelayQuerySent = true;
               this.state.awaitingEventDelayResponse = false;
               this.state.randomTeleportRequested = true;
               this.state.randomTeleportRequestAt = now;
               this.state.teleportMenuTimer.reset();
            } else {
               this.state.phase = AutoEventLoot.Phase.ESCAPE;
               this.state.eventDelayQuerySent = false;
               this.state.targetAnarchyJoinSent = false;
               this.state.randomTeleportRequested = false;
            }

            this.state.escapeHomePosition = mc.player.position();
            this.state.escapeFlightPoint = this.randomEscapePosition();
            this.state.escapeStartedAt = now;
            this.state.escapeEquipmentChosen = false;
            this.state.actionTimer.reset();
            this.state.homeTeleportSent = false;
            this.state.returnDelayQuerySent = false;
            this.state.homeReturnedAt = 0L;
            this.state.pearlThrown = false;
            this.state.pearlThrowAt = 0L;
            this.state.hasReachedEventArea = false;
            this.state.bossBarInitialPercent = -1;
            this.state.bossBarSampleStartedAt = 0L;
            this.state.lootedChestCount = 0;
            this.state.excludedChests.clear();
         } else {
            if (mc.player.getY() < hoverPoint.y - DIVE_REAPPROACH_HEIGHT_MARGIN) {
               this.state.phase = AutoEventLoot.Phase.APPROACH;
               this.logOwnerMessage(DIVE_REAPPROACH_MESSAGE);
            }
         }
      }
   }

   private void tickPrepare() {
      if (!this.handleRandomTeleportMenu()) {
         if (!this.state.randomTeleportRequested) {
            if (this.state.actionTimer.hasElapsed(PREPARE_TELEPORT_RETRY_DELAY_MILLIS, true)) {
               this.tryStartRandomTeleport();
            }
         } else if (!this.finishRandomTeleportWait()) {
            if (!mc.player.onGround() || !this.eatGoldenCarrot()) {
               if (mc.player.onGround()) {
                  this.equipOffhandTotem();
               }

               if (mc.player.onGround() && this.state.actionTimer.hasElapsed(PREPARE_TAKEOFF_DELAY_MILLIS, true)) {
                  this.state.phase = AutoEventLoot.Phase.TAKEOFF;
                  this.state.cruiseAltitudeReached = false;
                  this.state.Ьн = 0L;
                  this.state.eventApproachPoint = null;
                  this.state.chestEquipmentTimer.reset();
                  this.state.actionTimer.reset();
                  this.logOwnerMessage(PREPARED_TAKEOFF_MESSAGE);
               }
            }
         }
      }
   }

   private void moveOneItem(AbstractContainerMenu menu, int sourceSlot, int targetSlot) {
      boolean singleItem = menu.getSlot(sourceSlot).getItem().getCount() == 1;
      mc.gameMode.handleInventoryMouseClick(menu.containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
      mc.gameMode
         .handleInventoryMouseClick(menu.containerId, targetSlot, singleItem ? 0 : 1, ClickType.PICKUP, mc.player);
      if (!singleItem) {
         mc.gameMode.handleInventoryMouseClick(menu.containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
      }
   }

   private void advanceScanRoute() {
      this.clearParsedEventStatus();
      this.state.waitingForScanReply = false;
      int workerCount = Math.max(1, sg.EventLootCoordination.workerPartition(BotSessionManager.getInstance().getCurrentOwnerKey())[1]);
      if (workerCount != this.state.scanWorkerCount) {
         this.logOwnerMessage("работающих стало " + workerCount + " — пересобираю обход");
         this.resetWorkerScanRoute();
      }

      if (this.state.scanRoute.isEmpty()) {
         this.resetWorkerScanRoute();
      }

      while (this.state.scanRouteIndex < this.state.scanRoute.size() && sg.EventLootCoordination.isAnarchyBlocked(this.state.scanRoute.get(this.state.scanRouteIndex))) {
         this.state.scanRouteIndex++;
      }

      if (this.state.scanRouteIndex >= this.state.scanRoute.size()) {
         Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         sg.EventLootCoordination.setWorkerFinished(ownerKey, true);
         if (!sg.EventLootCoordination.otherScannersFinished(ownerKey) && !this.state.scanRoundTimer.hasElapsed(OTHER_SCANNERS_WAIT_MILLIS, false)) {
            if (!this.state.waitingForScanners) {
               this.state.waitingForScanners = true;
               this.logOwnerMessage(WAIT_FOR_OTHER_SCANNERS_MESSAGE);
            }
         } else {
            this.state.waitingForScanners = false;
            if (!this.chooseFoundEvent()) {
               this.resetWorkerScanRoute();
               this.state.intValue25 = 0;
               this.pauseInHub(EMPTY_SCAN_ROUND_PAUSE_REASON, this.pauseUntilNextEventMillis());
            }
         }
      } else if (!this.canSendAnarchyJoin()) {
         this.state.scanAdvancePending = true;
         this.state.waitingForScanWorld = false;
      } else {
         this.state.scanAdvancePending = false;
         this.state.scannedAnarchy = this.state.scanRoute.get(this.state.scanRouteIndex++);
         this.state.scanRetryCount = 0;
         this.state.waitingForScanWorld = true;
         this.rememberAnarchyJoinWorld();
         this.state.actionTimer.reset();
         this.joinAnarchy(this.state.scannedAnarchy);
      }
   }

   private int eventBossBarPercent() {
      if (mc.gui == null) {
         return -1;
      }

      float matchingProgress = UNKNOWN_MATCHING_BOSS_PROGRESS;
      float anyProgress = UNKNOWN_ANY_BOSS_PROGRESS;
      java.util.Iterator<net.minecraft.client.gui.components.LerpingBossEvent> bossEvents = mc.gui.getBossOverlay().britvaEvents().iterator();

      while (true) {
         float progress;
         while (true) {
            if (!bossEvents.hasNext()) {
               float selectedProgress = matchingProgress >= 0.0F ? matchingProgress : anyProgress;
               return selectedProgress < 0.0F ? -1 : (int)(selectedProgress * BOSS_PROGRESS_PERCENT_MULTIPLIER);
            }

            LerpingBossEvent bossEvent = (LerpingBossEvent)bossEvents.next();
            progress = bossEvent.getProgress();
            if (anyProgress < 0.0F || progress < anyProgress) {
               anyProgress = progress;
            }

            if (this.state.eventKind == null) {
               break;
            }

            String bossName;
            try {
               bossName = bossEvent.getName().getString();
            } catch (Throwable ignoredBossNameFailure) {
               continue;
            }

            if (bossName.contains(this.state.eventKind.shortName) || bossName.contains(this.state.eventKind.headerName)) {
               break;
            }
         }

         if (matchingProgress < 0.0F || progress < matchingProgress) {
            matchingProgress = progress;
         }
      }
   }

   private boolean pollAnarchyArrival(int expectedAnarchy) {
      long now = monotonicMillis();
      boolean worldChanged = this.state.anarchyJoinWorld == null || this.state.anarchyJoinWorld.get() != mc.level;
      if (!worldChanged) {
         long pollIntervalMillis = expectedAnarchy <= 0 ? UNSPECIFIED_ANARCHY_POLL_MILLIS : (this.state.anarchyArrivalRetryCount == 0 ? FIRST_ANARCHY_ARRIVAL_POLL_MILLIS : RETRY_ANARCHY_ARRIVAL_POLL_MILLIS);
         return !this.state.actionTimer.hasElapsed(pollIntervalMillis, true) ? false : this.validateAnarchyArrival(expectedAnarchy, UNCHANGED_WORLD_ARRIVAL_CONTEXT);
      } else if (this.state.worldChangedAt == 0L) {
         this.state.worldChangedAt = now;
         this.state.consecutiveJoinRateLimits = 0;
         return false;
      } else {
         return now - this.state.worldChangedAt < CHANGED_WORLD_ARRIVAL_GRACE_MILLIS ? false : this.validateAnarchyArrival(expectedAnarchy, CHANGED_WORLD_ARRIVAL_CONTEXT);
      }
   }

   private boolean canSendAnarchyJoin() {
      long now = monotonicMillis();
      return now >= this.state.anarchyJoinBackoffUntil && now - this.state.lastAnarchyJoinSentAt >= MIN_ANARCHY_JOIN_INTERVAL_MILLIS;
   }

   private int appleHotbarSlot() {
      Inventory inventory = mc.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (inventory.getItem(hotbarSlot).getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
            return hotbarSlot;
         }
      }

      return -1;
   }

   public String currentStatusDisplay() {
      return this.statusForPlayer(mc.player);
   }

   private int occupiedContainerSlots(Container container) {
      int occupiedSlots = 0;

      for (int slot = 0; slot < container.getContainerSize(); slot++) {
         if (!container.getItem(slot).isEmpty()) {
            occupiedSlots++;
         }
      }

      return occupiedSlots;
   }

   private void tickEscape() {
      boolean hasLeftHomePoint = this.state.escapeHomePosition == null || mc.player.position().distanceTo(this.state.escapeHomePosition) > ESCAPE_HOME_DISTANCE;
      if (!hasLeftHomePoint && !this.state.actionTimer.hasElapsed(ESCAPE_HOME_TIMEOUT_MILLIS, false)) {
         if (this.state.escapeFlightPoint != null) {
            sg.EventLootFlightRotation.rotateFastToward(this.state.escapeFlightPoint);
         }

         this.ensureTakeoff();
      } else {
         this.state.jumpRequested = false;
         if (monotonicMillis() - this.state.escapeStartedAt >= ESCAPE_EQUIPMENT_WAIT_MILLIS) {
            if (!this.state.escapeEquipmentChosen) {
               this.state.keepElytraForEscape = new Random().nextBoolean();
               this.state.escapeEquipmentChosen = true;
               this.state.actionTimer.reset();
               this.logOwnerMessage(this.state.keepElytraForEscape ? KEEP_ELYTRA_ESCAPE_MESSAGE : WEAR_CHESTPLATE_ESCAPE_MESSAGE);
            }

            if (!this.state.keepElytraForEscape && sg.EventLootInventoryRules.isUsableElytra(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
               if (mc.player.onGround()) {
                  this.equipChestItemWhenReady(false, ESCAPE_CHESTPLATE_SWAP_DELAY_MILLIS, ESCAPE_CHESTPLATE_SWAP_CONTEXT);
               }
            } else if (!this.state.eventDelayQuerySent) {
               this.sendCommand(ESCAPE_DELAY_QUERY_COMMAND);
               this.state.eventDelayQuerySent = true;
               this.state.awaitingEventDelayResponse = true;
               this.state.delayResponseKind = null;
               this.state.actionTimer.reset();
            } else if (this.state.actionTimer.hasElapsed(ESCAPE_DELAY_REPLY_WAIT_MILLIS, true)) {
               this.state.awaitingEventDelayResponse = false;
               this.state.escapeFlightPoint = null;
               long remainingMillis = this.state.eventOpenAt - monotonicMillis();
               if (remainingMillis <= RETURN_FROM_ESCAPE_LEAD_MILLIS) {
                  this.state.phase = AutoEventLoot.Phase.RETURN;
                  this.state.targetAnarchyJoinSent = true;
                  this.state.eventDelayQuerySent = false;
                  this.state.randomTeleportRequested = false;
                  this.state.homeTeleportSent = false;
                  this.state.returnDelayQuerySent = false;
                  this.state.homeReturnedAt = 0L;
                  this.state.worldStateReconnectRequested = false;
                  this.state.reconnectHubSent = false;
                  this.state.worldStateReconnectDone = false;
                  this.state.positionCorrectionReconnectDone = false;
                  this.state.frozenPlayerReconnectDone = false;
                  this.state.anarchyJoinWorld = null;
                  this.state.worldChangedAt = monotonicMillis();
                  this.state.actionTimer.reset();
                  this.logOwnerMessage("до открытия " + remainingMillis / ESCAPE_TRACE_MILLIS_PER_SECOND + "с — в хаб не иду, жду здесь");
               } else {
                  this.sendCommand(ESCAPE_HUB_COMMAND);
                  this.state.phase = AutoEventLoot.Phase.WAIT;
                  this.state.actionTimer.reset();
                  this.logOwnerMessage("ушёл в хаб, до открытия " + secondsUntil(this.state.eventOpenAt) + "с");
               }
            }
         }
      }
   }

   private boolean arePlayerBlocksUnloaded() {
      return mc.player != null && mc.level != null
         ? mc.level.getBlockState(mc.player.blockPosition().below()).isAir() && mc.level.getBlockState(mc.player.blockPosition()).isAir()
         : false;
   }

   private void tickHover() {
      long now = monotonicMillis();
      long takeoffDelayMillis = this.takeoffDelayMillis();
      boolean waitingForTakeoffDelay = takeoffDelayMillis > 0L
         && this.state.homeReturnedAt != 0L
         && now - this.state.homeReturnedAt < takeoffDelayMillis;
      boolean aboveHoverCeiling = this.state.eventApproachPoint != null && mc.player.getY() > this.state.eventApproachPoint.y + HOVER_HEIGHT_CEILING_OFFSET;
      sg.EventLootFlightRotation.rotateWithPitchStep(mc.player.getYRot(), HOVER_PITCH);
      if (waitingForTakeoffDelay) {
         this.state.jumpRequested = false;
         this.logChangedMessage(HOVER_TAKEOFF_PAUSE_LOG_KEY, "пауза перед взлётом " + takeoffDelayMillis + " мс");
      } else if (aboveHoverCeiling) {
         this.state.jumpRequested = false;
      } else {
         this.ensureTakeoff();
      }

      int bossBarPercent = this.eventBossBarPercent();
      if (bossBarPercent >= 0) {
         if (this.state.bossBarInitialPercent < 0 || bossBarPercent > this.state.bossBarInitialPercent) {
            this.state.bossBarInitialPercent = bossBarPercent;
            this.state.bossBarSampleStartedAt = now;
         }

         if (this.state.pearlThrowAt == 0L) {
            long estimatedRemainingMillis = this.estimateBossBarRemainingMillis(bossBarPercent, now);
            boolean openingSoon = estimatedRemainingMillis >= 0L ? estimatedRemainingMillis <= HOVER_ESTIMATED_OPEN_LEAD_MILLIS : bossBarPercent <= 15;
            if (openingSoon) {
               this.state.pearlThrowAt = now + HOVER_PEARL_DELAY_MILLIS;
               this.logOwnerMessage(
                  "полоска "
                     + bossBarPercent
                     + "% = "
                     + (estimatedRemainingMillis >= 0L ? estimatedRemainingMillis + " мс" : UNKNOWN_BOSS_BAR_SPEED_DESCRIPTION)
                     + " до открытия — жемчуг через 400 мс"
               );
            }
         }
      }

      boolean wearingElytra = sg.EventLootInventoryRules.isUsableElytra(mc.player.getItemBySlot(EquipmentSlot.CHEST));
      if (this.state.pearlThrowAt == 0L && now > this.state.eventOpenAt + HOVER_OVERDUE_OPEN_MILLIS) {
         this.logOwnerMessage(
            "вишу "
               + (now - this.state.eventOpenAt) / HOVER_TRACE_MILLIS_PER_SECOND
               + " сек после расчётного открытия (полоска "
               + bossBarPercent
               + "%) — кидаю жемчуг и иду на сбор"
         );
         this.state.pearlThrowAt = now;
      }

      if (bossBarPercent < 0 && this.state.pearlThrowAt == 0L) {
         if (now <= this.state.eventOpenAt + HOVER_NO_BOSS_BAR_GRACE_MILLIS) {
            if (this.state.actionTimer.hasElapsed(NO_BOSS_BAR_ANARCHY_RETRY_MILLIS, true)) {
               this.finishLootAndResumeScan(NO_BOSS_BAR_RESCAN_REASON);
               return;
            }

            return;
         }

         this.logOwnerMessage(NO_BOSS_BAR_PEARL_MESSAGE);
         this.state.pearlThrowAt = now;
      }

      boolean chestSwapTimeout = this.state.pearlThrowAt != 0L && now - this.state.pearlThrowAt > HOVER_CHEST_SWAP_TIMEOUT_MILLIS;
      if (wearingElytra && (this.state.pearlThrowAt != 0L || bossBarPercent <= 15)) {
         if (this.state.chestEquipmentTimer.hasElapsed(HOVER_CHEST_SWAP_DELAY_MILLIS, false)) {
            String equipmentFailure = this.equipChestItem(false);
            String progressSuffix = bossBarPercent >= 0 ? " на " + bossBarPercent + "%" : MISSING_BOSS_BAR_TRACE_SUFFIX;
            if (equipmentFailure == null) {
               this.state.chestEquipmentTimer.reset();
               this.logOwnerMessage("надел нагрудник" + progressSuffix);
            } else {
               this.logChangedMessage(HOVER_CHEST_SWAP_LOG_KEY, equipmentFailure + progressSuffix);
            }
         }

         if (!chestSwapTimeout) {
            return;
         }
      }

      if (this.state.pearlThrowAt != 0L
         && now >= this.state.pearlThrowAt
         && !this.state.pearlThrown
         && (chestSwapTimeout || sg.EventLootInventoryRules.isCombatChestplate(mc.player.getItemBySlot(EquipmentSlot.CHEST)))
         && this.throwPearlDown()) {
         this.state.pearlThrown = true;
         this.logOwnerMessage(PEARL_THROWN_MESSAGE);
         this.beginLoot();
      } else {
         if (this.state.pearlThrowAt != 0L
            && !this.state.pearlThrown
            && now - this.state.pearlThrowAt > HOVER_NO_PEARL_TIMEOUT_MILLIS
            && !sg.EventLootInventoryRules.hasItem(mc.player, Items.ENDER_PEARL)
            && !sg.InventorySnapshotRecovery.isEmptyAfterDeathGrace(mc.player)) {
            this.finishLootAndResumeScan(HOVER_NO_PEARL_REASON);
         }
      }
   }

   private boolean isPlayerMoving() {
      return mc.player != null && mc.player.input != null && MovementDirectionUtils.isMoving();
   }

   private boolean discardOneJunkStack() {
      if (mc.screen != null) {
         return false;
      }

      if (this.isPlayerMoving()) {
         return false;
      }

      if (this.isPlayerUsingItem()) {
         return false;
      }

      InventoryMenu inventoryMenu = mc.player.inventoryMenu;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = mc.player.getInventory().getItem(inventorySlot);
         if (!stack.isEmpty() && !sg.EventLootInventoryRules.shouldKeepStack(mc.player, stack, inventorySlot, this.fireworkFlightLevel())) {
            if (!this.canDiscardInViewDirection()) {
               return true;
            }

            if (!this.state.actionTimer.hasElapsed(EXCESS_STACK_THROW_INTERVAL_MILLIS, true)) {
               return true;
            }

            int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            mc.gameMode.handleInventoryMouseClick(inventoryMenu.containerId, menuSlot, 1, ClickType.THROW, mc.player);
            return true;
         }
      }

      return false;
   }

   private boolean throwPearlDown() {
      if (!this.selectItemForMainHand(Items.ENDER_PEARL)) {
         this.logChangedMessage(
            PEARL_MAIN_HAND_LOG_KEY,
            "жемчуг в руку не берётся: в хотбаре нет, предметов "
               + sg.InventorySnapshotRecovery.occupiedSlots(mc.player)
               + (sg.InventorySnapshotRecovery.isEmptyAfterDeathGrace(mc.player) ? PEARL_INVENTORY_UNTRUSTED_TRACE_SUFFIX : "")
               + ", окно "
               + (mc.screen == null ? PEARL_NO_SCREEN_DESCRIPTION : mc.screen.getClass().getSimpleName())
         );
         return false;
      } else {
         sg.EventLootFlightRotation.rotate(mc.player.getYRot(), PEARL_THROW_PITCH);
         mc.gameMode
            .startPrediction(
               mc.level,
               sequence -> new ServerboundUseItemPacket(
                  InteractionHand.MAIN_HAND, sequence, mc.player.getYRot(), mc.player.getXRot()
               )
            );
         mc.player.swing(InteractionHand.MAIN_HAND);
         return true;
      }
   }

   private int emptyOrSelectedHotbarSlot() {
      Inventory inventory = mc.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (inventory.getItem(hotbarSlot).isEmpty()) {
            return hotbarSlot;
         }
      }

      return inventory.selected;
   }

   private void beginLoot() {
      this.state.hasReachedEventArea = false;
      if (this.state.eventApproachPoint != null && mc.player != null) {
         double deltaX = mc.player.getX() - this.state.eventApproachPoint.x;
         double deltaZ = mc.player.getZ() - this.state.eventApproachPoint.z;
         int horizontalDistance = (int)Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         this.logOwnerMessage(
            "сбор начат: стою "
               + (int)mc.player.getX()
               + " "
               + (int)mc.player.getY()
               + " "
               + (int)mc.player.getZ()
               + ", до точки ивента "
               + horizontalDistance
               + (horizontalDistance > 64 ? PEARL_OUTSIDE_EVENT_WARNING : "")
         );
      }

      this.state.phase = AutoEventLoot.Phase.LOOT;
      this.state.lootStartedAt = monotonicMillis();
      this.state.lootActivityAt = 0L;
      this.state.lootQuietStartedAt = 0L;
      this.state.targetChest = null;
      this.state.actionTimer.reset();
      this.state.jumpRequested = false;
   }

   private int storageAnarchy() {
      String anarchyDigits = this.storageAnarchyCommand.getValue().replaceAll(NON_DIGIT_STORAGE_ANARCHY_PATTERN, "");
      if (anarchyDigits.isEmpty()) {
         return -1;
      }

      int anarchy;
      try {
         anarchy = Integer.parseInt(anarchyDigits);
      } catch (NumberFormatException invalidAnarchyNumber) {
         return -1;
      }

      if (anarchy >= 100 && anarchy <= 999) {
         if (!sg.AuctionPurchaseRules.ANARCHY_NUMBERS.contains(anarchy)) {
            this.logChangedMessage(
               UNKNOWN_STORAGE_ANARCHY_LOG_KEY, "анархии " + anarchy + " нет в списке обхода — работаю с ней, но проверь настройку, если сейв не находит сундук"
            );
         }

         return anarchy;
      } else {
         this.logChangedMessage(INVALID_STORAGE_ANARCHY_LOG_KEY, "в настройке анархия " + anarchy + " — это не похоже на номер анархии, сейв выключен, исправь настройку");
         return -1;
      }
   }

   private boolean isInteractiveBlock(BlockPos position) {
      if (mc.level != null && position != null) {
         Block block = mc.level.getBlockState(position).getBlock();
         return block instanceof ChestBlock
            || block instanceof EnderChestBlock
            || block instanceof BarrelBlock
            || block instanceof ShulkerBoxBlock
            || block instanceof DoorBlock
            || block instanceof TrapDoorBlock
            || block instanceof FenceGateBlock
            || block instanceof HopperBlock
            || block instanceof CraftingTableBlock
            || block instanceof AnvilBlock
            || block instanceof DecoratedPotBlock
            || block instanceof ChiseledBookShelfBlock;
      } else {
         return false;
      }
   }

   private BlockPos findChestNear(double radius, boolean enderChest, boolean requireClearView) {
      BlockPos bestChest = null;
      int fewestClaims = UNSET_CHEST_CLAIM_COUNT;
      int bestHopperPenalty = UNSET_CHEST_HOPPER_PENALTY;
      double bestDistanceSquared = UNSET_CHEST_DISTANCE_SQUARED;
      BlockPos playerPosition = mc.player.blockPosition();
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      int blockRadius = (int)Math.ceil(radius);
      BlockPos excludedStorageChest = enderChest
         ? null
         : sg.StorageTargetSearch.findBestNearby(mc.level, mc.player, radius, this::hasClearViewOfBlock);

      for (int offsetX = -blockRadius;
         offsetX <= blockRadius;
         offsetX++
      ) {
         for (int offsetY = -blockRadius;
            offsetY <= blockRadius;
            offsetY++
         ) {
            for (int offsetZ = -blockRadius;
               offsetZ <= blockRadius;
               offsetZ++
            ) {
               BlockPos position = playerPosition.offset(
                  offsetX, offsetY, offsetZ
               );
               if (!this.state.excludedChests.contains(position)
                  && this.isChest(position, enderChest)
                  && (enderChest || !this.isSignStorage(position))
                  && (excludedStorageChest == null || !sg.StorageTargetSearch.isSameContainer(mc.level, position, excludedStorageChest))
                  && (!enderChest || !sg.EventLootCoordination.isChestLooted(position))
                  && (!requireClearView || this.hasClearViewOfBlock(position))) {
                  int otherClaims = enderChest ? sg.EventLootCoordination.otherChestClaims(position, ownerKey) : 0;
                  int hopperPenalty = !enderChest
                        && !sg.StorageTargetSearch.hasHopperUnderEitherHalf(mc.level, position)
                     ? 1
                     : 0;
                  double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(position));
                  if (otherClaims < fewestClaims
                     || otherClaims == fewestClaims && hopperPenalty < bestHopperPenalty
                     || otherClaims == fewestClaims
                        && hopperPenalty == bestHopperPenalty
                        && distanceSquared < bestDistanceSquared) {
                     fewestClaims = otherClaims;
                     bestHopperPenalty = hopperPenalty;
                     bestDistanceSquared = distanceSquared;
                     bestChest = position;
                  }
               }
            }
         }
      }

      if (bestChest != null && enderChest) {
         sg.EventLootCoordination.claimChest(ownerKey, bestChest);
      }

      return bestChest;
   }

   private static boolean recordApiEvent(sg.ServerEvent event) {
      sg.ServerEventChatParser.Kind kind = chatKindForEvent(event);
      if (kind == null) {
         return false;
      }

      int anarchy = parseAnarchyNumber(event.server());
      if (!isAllowedAnarchy(anarchy)) {
         return false;
      }

      long remainingSeconds = event.left();
      if (remainingSeconds <= 0L) {
         return false;
      }

      sg.ServerEventPhase phase = event.phase();
      if (phase != sg.ServerEventPhase.OPENED
         && phase != sg.ServerEventPhase.LOOTING
         && phase != sg.ServerEventPhase.CLOSED) {
         long openAt = monotonicMillis()
            + remainingSeconds * API_EVENT_MILLIS_PER_SECOND
            + (kind == sg.ServerEventChatParser.Kind.METEOR ? API_METEOR_OPEN_OFFSET_MILLIS : 0L);
         if (!event.hasCoords()) {
            sg.EventLootCoordination.recordUpcomingEvent(kind.name(), openAt, anarchy);
            return true;
         } else {
            sg.ServerEvent.EventLocation coordinates = event.coords();
            sg.ServerEventLootTier lootTier = event.lootLevel();
            sg.EventLootCoordination.recordFoundEvent(
               kind.name(),
               coordinates.x(),
               coordinates.y(),
               coordinates.z(),
               openAt,
               anarchy,
               lootTier == null ? 0 : lootTier.getLevel()
            );
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean eatAppleIfThreatened() {
      if (!this.isAppleFunctionEnabled()) {
         return false;
      }

      if (mc.player.isUsingItem()
         && this.appleHotbarSlot() == mc.player.getInventory().selected
         && this.state.itemUseStartedAt != 0L
         && monotonicMillis() - this.state.itemUseStartedAt <= APPLE_USE_CONTINUE_GRACE_MILLIS) {
         this.cancelWalkGoal();
         return true;
      }

      if (this.state.appleUseHoldUntil != 0L && monotonicMillis() < this.state.appleUseHoldUntil) {
         this.cancelWalkGoal();
         return true;
      }

      this.state.appleUseHoldUntil = 0L;
      if (mc.player.getHealth() > this.appleHealthThreshold()) {
         return false;
      }

      int appleSlot = this.appleHotbarSlot();
      if (appleSlot < 0) {
         return false;
      }

      Inventory inventory = mc.player.getInventory();
      if (!this.isAppleUseThreatNearby()) {
         return false;
      }

      if (!mc.player.isUsingItem() && !this.state.appleUseTimer.hasElapsed(APPLE_USE_RETRY_INTERVAL_MILLIS, false)) {
         return false;
      }

      this.cancelWalkGoal();
      if (mc.screen != null) {
         mc.player.closeContainer();
         this.logChangedMessage(APPLE_SCREEN_CLOSE_LOG_KEY, APPLE_SCREEN_CLOSE_MESSAGE);
         return true;
      }

      this.state.lastLogMessageByKey.remove(APPLE_SCREEN_CLOSED_CLEAR_KEY);
      if (inventory.selected != appleSlot) {
         inventory.selected = appleSlot;
         return true;
      }

      if (!mc.player.isUsingItem() && !mc.player.isHandsBusy()) {
         this.state.appleUseTimer.reset();
         this.logOwnerMessage(
            "хп "
               + (int)mc.player.getHealth()
               + " щит "
               + (int)mc.player.getAbsorptionAmount()
               + " чарок "
               + sg.EventLootInventoryRules.countItem(mc.player, Items.ENCHANTED_GOLDEN_APPLE)
               + " — начал есть чарку не закрывая сундук"
         );
         mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
         this.state.appleUseHoldUntil = monotonicMillis() + APPLE_USE_HOLD_MILLIS;
      }

      return true;
   }

   private boolean isTotemFunctionEnabled() {
      return this.additionalFunctions.isSelected(TOTEM_FUNCTION);
   }

   private boolean isJunkDiscardFunctionEnabled() {
      return this.additionalFunctions.isSelected(JUNK_DISCARD_FUNCTION);
   }

   private void rememberAnarchyJoinWorld() {
      this.state.anarchyJoinWorld = new WeakReference<>(mc.level);
      this.state.worldChangedAt = 0L;
   }

   private boolean chooseUpcomingEvent() {
      long now = monotonicMillis();
      this.state.pendingEvents.clear();
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      sg.EventLootCoordination.Soon bestEvent = null;
      int fewestClaims = UNSET_UPCOMING_CLAIM_COUNT;

      for (sg.EventLootCoordination.Soon upcomingEvent : sg.EventLootCoordination.upcomingEvents()) {
         sg.ServerEventChatParser.Kind kind;
         try {
            kind = sg.ServerEventChatParser.Kind.valueOf(upcomingEvent.kind());
         } catch (IllegalArgumentException unknownEventKind) {
            continue;
         }

         if (this.selectedEventKinds.isSelected(kind.shortName)
            && isAllowedAnarchy(upcomingEvent.anarchy())
            && !sg.EventLootCoordination.isAnarchyBlocked(upcomingEvent.anarchy())) {
            int otherClaims = sg.EventLootCoordination.otherAnarchyClaims(upcomingEvent.anarchy(), ownerKey);
            if (otherClaims < fewestClaims
               || otherClaims == fewestClaims
                  && (bestEvent == null || upcomingEvent.startsAt() < bestEvent.startsAt())) {
               fewestClaims = otherClaims;
               bestEvent = upcomingEvent;
            }
         }
      }

      if (bestEvent == null) {
         return false;
      }

      sg.ServerEventChatParser.Kind selectedKind = sg.ServerEventChatParser.Kind.valueOf(bestEvent.kind());
      if (this.state.upcomingEventAnarchy == bestEvent.anarchy() && ++this.state.upcomingEventRetryCount > 2) {
         this.logOwnerMessage("на " + bestEvent.anarchy() + " ивент так и не начался, иду дальше");
         sg.EventLootCoordination.removeUpcomingEvent(bestEvent.anarchy(), bestEvent.kind());
         this.state.upcomingEventAnarchy = -1;
         this.state.upcomingEventRetryCount = 0;
         return false;
      }

      if (this.state.upcomingEventAnarchy != bestEvent.anarchy()) {
         this.state.upcomingEventRetryCount = 1;
      }

      long pauseMillis = Math.max(MIN_UPCOMING_PAUSE_MILLIS, bestEvent.startsAt() - now + UPCOMING_EVENT_RECHECK_BUFFER_MILLIS);
      this.state.upcomingEventAnarchy = bestEvent.anarchy();
      sg.EventLootCoordination.claimAnarchy(ownerKey, bestEvent.anarchy());
      this.state.intValue25 = 0;
      this.pauseInHub(selectedKind.shortName + " на " + bestEvent.anarchy() + " вот-вот начнётся", pauseMillis);
      return true;
   }

   private int findSingleApplePlayerSlot(ChestMenu chestMenu, int containerSize) {
      for (int playerMenuSlot = containerSize + 27;
         playerMenuSlot < chestMenu.slots.size();
         playerMenuSlot++
      ) {
         ItemStack stack = chestMenu.getSlot(playerMenuSlot).getItem();
         if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE && stack.getCount() == 1) {
            return playerMenuSlot;
         }
      }

      return -1;
   }

   private void tickGoto() {
      if (this.canSendAnarchyJoin()) {
         if (!this.state.targetAnarchyJoinSent) {
            this.rememberAnarchyJoinWorld();
            this.joinAnarchy(this.state.targetAnarchy);
            this.state.targetAnarchyJoinSent = true;
            this.state.actionTimer.reset();
         } else if (BossHealthOverlay.isHub) {
            if (this.state.actionTimer.hasElapsed(DELAYED_SCAN_RETRY_MILLIS, true)) {
               this.rememberAnarchyJoinWorld();
               this.joinAnarchy(this.state.targetAnarchy);
            }
         } else if (this.pollAnarchyArrival(this.state.targetAnarchy)) {
            this.state.phase = AutoEventLoot.Phase.PREPARE;
            this.state.randomTeleportRequested = false;
            this.state.actionTimer.reset();
            this.logOwnerMessage("на анархии " + this.state.targetAnarchy + ", готовлю телепорт");
         }
      }
   }

   private void consumeParsedEventStatus() {
      if (this.state.parsedEventStatusSeen) {
         sg.ServerEventChatParser.Kind kind = this.state.parsedEventKind;
         long remainingSeconds = this.state.parsedEventSeconds;
         boolean alreadyOpen = this.state.parsedEventAlreadyOpen;
         Vec3 coordinates = this.state.parsedEventCoordinates;
         this.clearParsedEventStatus();
         if (kind != null) {
            if (this.selectedEventKinds.isSelected(kind.shortName)) {
               if (alreadyOpen) {
                  this.logOwnerMessage(kind.shortName + " на " + this.state.scannedAnarchy + " уже открыт — опоздали");
               } else if (remainingSeconds < 0L) {
                  this.logOwnerMessage(kind.shortName + " на " + this.state.scannedAnarchy + ": не разобрал время из статуса — пропускаю");
               } else if (coordinates == null) {
                  long startsAt = this.eventOpenAt(kind, remainingSeconds);
                  this.state.pendingEvents.add(new AutoEventLoot.Pending(kind, startsAt, this.state.scannedAnarchy));
                  sg.EventLootCoordination.recordUpcomingEvent(kind.name(), startsAt, this.state.scannedAnarchy);
                  this.logOwnerMessage(kind.shortName + " на " + this.state.scannedAnarchy + " начнётся через " + remainingSeconds + "с, вернусь");
               } else if (remainingSeconds < MIN_SCANNED_EVENT_LEAD_SECONDS) {
                  this.logOwnerMessage(kind.shortName + " на " + this.state.scannedAnarchy + " через " + remainingSeconds + "с — не успеть, пропускаю");
               } else {
                  long openAt = this.eventOpenAt(kind, remainingSeconds);
                  this.state
                     .foundCandidates
                     .add(
                        new AutoEventLoot.Candidate(
                           kind, coordinates, openAt, this.state.scannedAnarchy, 0
                        )
                     );
                  sg.EventLootCoordination.recordFoundEvent(
                     kind.name(),
                     coordinates.x,
                     coordinates.y,
                     coordinates.z,
                     openAt,
                     this.state.scannedAnarchy,
                     0
                  );
                  this.logOwnerMessage(
                     "нашёл "
                        + kind.shortName
                        + " через "
                        + remainingSeconds
                        + "с на анархии "
                        + this.state.scannedAnarchy
                        + " ["
                        + (int)coordinates.x
                        + " "
                        + (int)coordinates.y
                        + " "
                        + (int)coordinates.z
                        + "]"
                  );
               }
            }
         }
      }
   }

   private void sendCommand(String command) {
      if (mc.player != null && mc.player.connection != null) {
         mc.player.connection.sendCommand(command);
      }
   }

   private void tickApiScan() {
      if (this.state.seenApiScanGeneration != apiScanGeneration) {
         this.state.seenApiScanGeneration = apiScanGeneration;
         if (this.chooseFoundEvent()) {
            return;
         }
      }

      if (!apiScanPending) {
         if (sg.EventLootCoordination.tryAcquireScan(API_SCAN_CLAIM_MILLIS)) {
            this.requestApiEvents();
         } else {
            this.pauseInHub(NO_REACHABLE_EVENTS_PAUSE_REASON, NO_EVENTS_PAUSE_MILLIS);
         }
      }
   }

   private boolean handleRandomTeleportMenu() {
      if (mc.screen instanceof AbstractContainerScreen<?> containerScreen) {
         boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
         String menuTitle = resourcePackAccepted ? PACK_TELEPORT_MENU_TITLE : VANILLA_TELEPORT_MENU_TITLE;
         if (!containerScreen.getTitle().getString().contains(menuTitle)) {
            return false;
         }

         int buttonSlot = resourcePackAccepted ? 0 : 12;
         Item buttonItem = resourcePackAccepted ? Items.PAPER : Items.DIRT_PATH;
         ItemStack buttonStack = containerScreen.getMenu().getSlot(buttonSlot).getItem();
         if (!buttonStack.isEmpty() && buttonStack.getItem() == buttonItem) {
            if (!this.state.teleportMenuTimer.hasElapsed(TELEPORT_BUTTON_CLICK_BASE_MILLIS + new Random().nextInt(160), true)) {
               return true;
            }

            mc.gameMode
               .handleInventoryMouseClick(containerScreen.getMenu().containerId, buttonSlot, 0, ClickType.PICKUP, mc.player);
            this.logOwnerMessage("меню телепорта: клик по слоту " + buttonSlot + " (" + buttonItem + ")");
            this.state.randomTeleportRequestAt = 0L;
            this.state.actionTimer.reset();
            return true;
         } else {
            this.state.teleportMenuTimer.reset();
            if (this.state.actionTimer.hasElapsed(TELEPORT_BUTTON_WAIT_MILLIS, true)) {
               this.logOwnerMessage(
                  "в слоте "
                     + buttonSlot
                     + " не "
                     + buttonItem
                     + ", а "
                     + (buttonStack.isEmpty() ? EMPTY_TELEPORT_BUTTON_DESCRIPTION : buttonStack.getItem())
                     + " — закрываю и повторю /rtp"
               );
               mc.player.closeContainer();
               this.state.randomTeleportRequested = false;
               this.state.randomTeleportRetryAt = monotonicMillis() + TELEPORT_BUTTON_RETRY_MILLIS;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private void retainBestEventPriority(List<AutoEventLoot.Candidate> candidates) {
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      List<AutoEventLoot.Candidate> unclaimedCandidates = new ArrayList<>();

      for (AutoEventLoot.Candidate candidate : candidates) {
         if (sg.EventLootCoordination.otherAnarchyClaims(candidate.anarchy(), ownerKey) == 0) {
            unclaimedCandidates.add(candidate);
         }
      }

      List<AutoEventLoot.Candidate> preferredCandidates = unclaimedCandidates.isEmpty() ? candidates : unclaimedCandidates;
      int bestPriority = UNSET_EVENT_PRIORITY;

      for (AutoEventLoot.Candidate candidate : preferredCandidates) {
         bestPriority = Math.min(bestPriority, eventPriority(candidate.kind(), candidate.loot()));
      }

      int selectedPriority = bestPriority;
      preferredCandidates.removeIf(
         priorityCandidate -> eventPriority(priorityCandidate.kind(), priorityCandidate.loot()) != selectedPriority
      );
      if (preferredCandidates != candidates) {
         candidates.clear();
         candidates.addAll(preferredCandidates);
      }
   }

   private boolean pollAnyAnarchyArrival() {
      return this.pollAnarchyArrival(-1);
   }

   private static int parseAnarchyNumber(String serverName) {
      if (serverName == null) {
         return -1;
      }

      String digits = serverName.replaceAll(NON_DIGIT_SERVER_PATTERN, "");
      if (digits.isEmpty()) {
         return -1;
      }

      try {
         return Integer.parseInt(digits);
      } catch (NumberFormatException invalidAnarchyNumber) {
         return -1;
      }
   }

   private boolean handleReconnectRequest() {
      if (!this.state.worldStateReconnectRequested && !this.state.positionCorrectionReconnectRequested && !this.state.frozenPlayerReconnectRequested) {
         return false;
      }

      if (!this.state.frozenPlayerReconnectRequested && !this.phaseAllowsPreflightReconnect()) {
         this.state.worldStateReconnectRequested = false;
         this.state.positionCorrectionReconnectRequested = false;
         return false;
      }

      if (ClientWorldUtils.isInCombat()) {
         return false;
      }

      int anarchy = this.state.targetAnarchy > 0 ? this.state.targetAnarchy : this.state.scannedAnarchy;
      if (anarchy <= 0) {
         this.state.worldStateReconnectRequested = false;
         this.state.positionCorrectionReconnectRequested = false;
         return false;
      }

      boolean positionCorrectionReconnect = this.state.positionCorrectionReconnectRequested;
      boolean frozenPlayerReconnect = this.state.frozenPlayerReconnectRequested;
      long remainingMillis = this.state.eventOpenAt - monotonicMillis();
      boolean alreadyReconnected = frozenPlayerReconnect
         ? this.state.frozenPlayerReconnectDone
         : (positionCorrectionReconnect ? this.state.positionCorrectionReconnectDone : this.state.worldStateReconnectDone || this.state.eventOpenAt > 0L && remainingMillis < RECONNECT_CANCEL_LEAD_MILLIS);
      if (alreadyReconnected) {
         this.state.worldStateReconnectRequested = false;
         this.state.positionCorrectionReconnectRequested = false;
         this.state.frozenPlayerReconnectRequested = false;
         this.state.reconnectHubSent = false;
         return false;
      }

      if (!this.state.reconnectHubSent) {
         this.state.reconnectHubSent = true;
         this.logOwnerMessage((frozenPlayerReconnect ? FROZEN_PLAYER_RECONNECT_REASON : (this.state.positionCorrectionReconnectRequested ? POSITION_CORRECTION_RECONNECT_REASON : PREFLIGHT_RECONNECT_REASON)) + " — ухожу в хаб");
         this.sendCommand(RECONNECT_HUB_COMMAND);
         this.state.reconnectTimer.reset();
         return true;
      }

      if (!this.state.reconnectTimer.hasElapsed(RECONNECT_HUB_WAIT_MILLIS, false)) {
         return true;
      }

      this.logOwnerMessage("перезахожу на " + anarchy);
      this.state.worldStateReconnectRequested = false;
      this.state.positionCorrectionReconnectRequested = false;
      this.state.frozenPlayerReconnectRequested = false;
      this.state.frozenPlayerPosition = null;
      this.state.frozenPlayerSince = 0L;
      Arrays.fill(this.state.positionCorrectionTimes, 0L);
      this.state.reconnectHubSent = false;
      if (frozenPlayerReconnect) {
         this.state.frozenPlayerReconnectDone = true;
      } else if (positionCorrectionReconnect) {
         this.state.positionCorrectionReconnectDone = true;
      } else {
         this.state.worldStateReconnectDone = true;
      }

      this.rememberAnarchyJoinWorld();
      this.joinAnarchy(anarchy);
      this.state.targetAnarchyJoinSent = true;
      this.state.eventDelayQuerySent = false;
      this.state.awaitingEventDelayResponse = false;
      this.state.randomTeleportRequested = false;
      this.state.randomTeleportRequestAt = 0L;
      this.state.randomTeleportRetryAt = 0L;
      this.state.homeTeleportSent = false;
      this.state.returnDelayQuerySent = false;
      this.state.homeReturnedAt = 0L;
      if (this.state.phase == AutoEventLoot.Phase.TAKEOFF
         || this.state.phase == AutoEventLoot.Phase.CRUISE
         || this.state.phase == AutoEventLoot.Phase.APPROACH
         || this.state.phase == AutoEventLoot.Phase.DIVE) {
         this.logOwnerMessage(RECONNECT_FLIGHT_RESTART_MESSAGE);
         this.state.phase = AutoEventLoot.Phase.PREPARE;
         this.state.cruiseAltitudeReached = false;
         this.state.Ьн = 0L;
         this.state.eventApproachPoint = null;
      }

      this.state.actionTimer.reset();
      return true;
   }

   private boolean useRocket() {
      if (!this.selectConfiguredRocket()) {
         return false;
      }

      if (mc.player.isHandsBusy()) {
         return false;
      }

      if (mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND) instanceof InteractionResult.Success success) {
         if (success.swingSource() == InteractionResult.SwingSource.CLIENT) {
            mc.player.swing(InteractionHand.MAIN_HAND);
         }

         if (!BotSessionManager.getInstance().isContextSwapped()) {
            mc.gameRenderer.itemInHandRenderer.itemUsed(InteractionHand.MAIN_HAND);
         }
      }

      this.state.rocketTimer.reset();
      return true;
   }

   private void openSaveChest() {
      if (!this.state.chestSearchTimer.hasElapsed(SAVE_CHEST_ROTATION_HOLD_MILLIS, true)) {
         if (this.state.targetChest != null) {
            sg.EventLootFlightRotation.rotateNeuralStableToward(this.state.chestRotationSmoother, Vec3.atCenterOf(this.state.targetChest));
         }
      } else {
         if (this.state.targetChest == null) {
            if (monotonicMillis() - this.state.storageWorldJoinedAt < SAVE_WORLD_LOAD_GRACE_MILLIS) {
               this.logChangedMessage(SAVE_WORLD_LOADING_LOG_KEY, SAVE_WORLD_LOADING_MESSAGE);
               return;
            }

            this.state.lastLogMessageByKey.remove(SAVE_WORLD_LOADED_CLEAR_KEY);
            this.state.targetChest = this.chestNear(SAVE_CHEST_SEARCH_RADIUS, false);
            this.state.chestOpenAttempts = 0;
            this.state.chestTargetChosenAt = monotonicMillis();
            if (this.state.targetChest != null) {
               this.logOwnerMessage(
                  "сгружаю в "
                     + this.state.targetChest.getX()
                     + " "
                     + this.state.targetChest.getY()
                     + " "
                     + this.state.targetChest.getZ()
                     + (sg.StorageTargetSearch.hasHopperUnderEitherHalf(mc.level, this.state.targetChest) ? SAVE_HOPPER_TRACE_SUFFIX : SAVE_NO_HOPPER_TRACE_SUFFIX)
               );
            }

            if (this.state.targetChest != null) {
               this.state.actionTimer.setElapsed(SAVE_CHEST_INITIAL_ELAPSED_MILLIS);
            }

            if (this.state.targetChest == null) {
               if (this.arePlayerBlocksUnloaded()) {
                  this.logChangedMessage(SAVE_UNLOADED_WORLD_LOG_KEY, SAVE_UNLOADED_WORLD_MESSAGE);
                  this.state.actionTimer.reset();
                  return;
               }

               this.state.lastLogMessageByKey.remove(SAVE_WORLD_LOADED_RETRY_CLEAR_KEY);
               if (monotonicMillis() - this.state.storageWorldJoinedAt > SAVE_WORLD_LOAD_TIMEOUT_MILLIS) {
                  ClientChat.send("§c[Ивенты] Сундук сейва не прогрузился за 10 с (заход " + (this.state.saveJoinAttempts + 1) + " из 3)");
                  this.logOwnerMessage(
                     "сундука на анархии сейва не нашлось: стою "
                        + (int)mc.player.getX()
                        + " "
                        + (int)mc.player.getY()
                        + " "
                        + (int)mc.player.getZ()
                        + ", радиус 4.0"
                  );
                  this.finishSaveAttempt();
               }

               return;
            }
         }

         BlockPos targetedSaveChest = this.targetedChest(false);
         if (targetedSaveChest != null && this.isSignStorage(targetedSaveChest)) {
            boolean targetIsStorage = this.isSignStorage(this.state.targetChest);
            if (!targetIsStorage && ++this.state.chestOpenAttempts <= 12) {
               this.logChangedMessage(SAVE_SIGN_STORAGE_LOG_KEY, "под прицелом склад, довожу наводку на " + this.state.targetChest);
               sg.EventLootFlightRotation.rotateNeuralStableToward(this.state.chestRotationSmoother, Vec3.atCenterOf(this.state.targetChest));
            } else {
               this.logOwnerMessage(
                  (
                        targetIsStorage
                           ? "цель " + this.state.targetChest + " оказалась складом"
                           : "луч упирается в склад " + targetedSaveChest + ", цель " + this.state.targetChest + " не открыть"
                     )
                     + " — в склад не складываем, беру другой сундук"
               );
               this.state.excludedChests.add(targetedSaveChest.immutable());
               this.state.excludedChests.add(this.state.targetChest.immutable());
               this.state.targetChest = null;
               this.state.chestOpenAttempts = 0;
            }
         } else {
            this.state.lastLogMessageByKey.remove(SAVE_SIGN_STORAGE_CLEAR_KEY);
            if (targetedSaveChest == null) {
               this.logChangedMessage(SAVE_CROSSHAIR_MISSING_LOG_KEY, "сундука под прицелом нет, цель " + this.state.targetChest + ", луч видит " + this.describeCrosshairBlock());
            } else {
               this.state.lastLogMessageByKey.remove(SAVE_CROSSHAIR_FOUND_CLEAR_KEY);
            }

            if (targetedSaveChest != null) {
               if (this.state.actionTimer.hasElapsed(SAVE_CHEST_OPEN_DELAY_MILLIS, true)) {
                  if (!this.selectSafeChestOpeningSlot()) {
                     this.tryOpenChest(targetedSaveChest);
                     if (++this.state.chestOpenAttempts > 3) {
                        this.state.excludedChests.add(this.state.targetChest.immutable());
                        this.state.targetChest = null;
                     }
                  }
               }
            } else {
               float rotationError = sg.EventLootFlightRotation.rotateNeuralStableToward(this.state.chestRotationSmoother, Vec3.atCenterOf(this.state.targetChest));
               double interactionRange = mc.player.blockInteractionRange();
               boolean alignedInRange = rotationError <= 2.0F
                  && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.targetChest)) <= interactionRange * interactionRange;
               if (alignedInRange && monotonicMillis() - this.state.chestTargetChosenAt > SAVE_ALIGNED_CLICK_GRACE_MILLIS && this.state.actionTimer.hasElapsed(SAVE_ALIGNED_CLICK_DELAY_MILLIS, true)) {
                  if (this.selectSafeChestOpeningSlot()) {
                     return;
                  }

                  this.logOwnerMessage(
                     "луч молчит, но навёлся — жму "
                        + this.state.targetChest.getX()
                        + " "
                        + this.state.targetChest.getY()
                        + " "
                        + this.state.targetChest.getZ()
                        + ", попытка "
                        + (this.state.chestOpenAttempts + 1)
                        + (this.hasClearViewOfBlock(this.state.targetChest) ? "" : SAVE_OBSTRUCTED_TRACE_SUFFIX)
                  );
                  this.tryOpenChest(this.state.targetChest);
                  if (++this.state.chestOpenAttempts > 3) {
                     this.state.excludedChests.add(this.state.targetChest.immutable());
                     this.state.targetChest = null;
                  }
               }
            }
         }
      }
   }

   private boolean selectStackForMainHand(Predicate<ItemStack> predicate) {
      if (predicate.test(mc.player.getMainHandItem())) {
         return true;
      }

      Inventory inventory = mc.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (predicate.test(inventory.getItem(hotbarSlot))) {
            inventory.selected = hotbarSlot;
            return false;
         }
      }

      if (mc.screen == null && this.state.hotbarSwapTimer.hasElapsed(MAIN_HAND_SWAP_INTERVAL_MILLIS, true)) {
         for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
            if (predicate.test(inventory.getItem(inventorySlot))) {
               int targetHotbarSlot = this.emptyOrSelectedHotbarSlot();
               mc.gameMode
                  .handleInventoryMouseClick(
                     mc.player.inventoryMenu.containerId, inventorySlot, targetHotbarSlot, ClickType.SWAP, mc.player
                  );
               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void requestApiEvents() {
      apiScanPending = true;
      this.logOwnerMessage(REQUEST_API_EVENTS_MESSAGE);
      sg.FunTimeApiClient.requestEvents(API_EVENT_KIND_FILTER, API_EVENT_SERVER_FILTER, result -> {
         apiScanPending = false;
         if (!result.ok()) {
            sg.ClientTraceLog.log(API_SCAN_FAILURE_TRACE_CATEGORY, "[база] опрос не удался: " + result.error());
         } else {
            int recordedEvents = 0;

            for (sg.ServerEvent event : sg.ServerEvent.parse(result.response())) {
               if (recordApiEvent(event)) {
                  recordedEvents++;
               }
            }

            apiScanGeneration++;
            sg.ClientTraceLog.log(API_SCAN_SUCCESS_TRACE_CATEGORY, "[база] взято " + recordedEvents + " ивентов");
         }
      });
   }

   private void setBaritoneRotationControl(boolean takeRotationControl) {
      if (this.state.ownsBaritoneRotation != takeRotationControl) {
         this.state.ownsBaritoneRotation = takeRotationControl;
         IBaritone baritone = this.baritoneForPlayer();
         if (baritone != null) {
            try {
               if (baritone.getLookBehavior() instanceof LookBehavior lookBehavior) {
                  lookBehavior.britvaTakeRotation(takeRotationControl);
                  this.logOwnerMessage(takeRotationControl ? BARITONE_ROTATION_TAKEN_MESSAGE : BARITONE_ROTATION_RETURNED_MESSAGE);
               }
            } catch (Throwable ignoredRotationControlFailure) {
            }
         }
      }
   }

   private boolean isAppleUseThreatNearby() {
      if (mc.level == null) {
         return false;
      }

      for (Player player : mc.level.players()) {
         if (player != mc.player
            && !BotSessionManager.getInstance().isKnownAccountName(player.getGameProfile().getName())
            && player.distanceToSqr(mc.player) <= APPLE_THREAT_DISTANCE_SQUARED) {
            return true;
         }
      }

      BlockPos playerPosition = mc.player.blockPosition();
      int searchRadius = 4;

      for (int offsetX = -searchRadius;
         offsetX <= searchRadius;
         offsetX++
      ) {
         for (int offsetY = -searchRadius;
            offsetY <= searchRadius;
            offsetY++
         ) {
            for (int offsetZ = -searchRadius;
               offsetZ <= searchRadius;
               offsetZ++
            ) {
               if (mc.level
                     .getBlockState(playerPosition.offset(offsetX, offsetY, offsetZ))
                     .getBlock()
                  == Blocks.ENDER_CHEST) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void logChangedMessage(String messageKey, String message) {
      String previousMessage = this.state.lastLogMessageByKey.get(messageKey);
      if (!message.equals(previousMessage)) {
         this.state.lastLogMessageByKey.put(messageKey, message);
         this.logOwnerMessage(message);
      }
   }

   private boolean isPlayerUsingItem() {
      return mc.player != null && mc.player.isUsingItem();
   }

   private int carrotCount() {
      return sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT);
   }

   private boolean escapeDrowning() {
      if (mc.player != null && mc.level != null) {
         boolean losingAir = mc.player.getAirSupply() < mc.player.getMaxAirSupply();
         if (!losingAir) {
            if (this.state.escapingDrowning) {
               this.state.escapingDrowning = false;
               this.logOwnerMessage(DROWNING_ESCAPE_FINISHED_MESSAGE);
               this.cancelBaritoneGoal();
            }

            return false;
         } else {
            if (this.nearestOtherPlayer() != null) {
               return false;
            }

            if (this.state.escapingDrowning) {
               return true;
            }

            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            int blockX = Mth.floor(mc.player.getX());
            int blockZ = Mth.floor(mc.player.getZ());
            int eyeY = Mth.floor(mc.player.getEyeY());
            int surfaceY = -1;

            for (int heightOffset = 0; heightOffset <= 24; heightOffset++) {
               cursor.set(
                  blockX, eyeY + heightOffset, blockZ
               );
               if (mc.level.getFluidState(cursor).isEmpty()) {
                  surfaceY = eyeY + heightOffset;
                  break;
               }
            }

            if (surfaceY < 0) {
               return false;
            }

            this.state.escapingDrowning = true;
            this.logOwnerMessage("тону: воздуха " + mc.player.getAirSupply() + " — выхожу к " + surfaceY);
            IBaritone baritone = this.baritoneForPlayer();
            if (baritone == null) {
               return true;
            }

            int goalY = surfaceY;
            BotSessionManager.configureSmoothLook();
            mc.schedule(() -> {
               try {
                  baritone.getCustomGoalProcess().setGoalAndPath(new GoalYLevel(goalY));
               } catch (Throwable ignoredDrowningPathFailure) {
               }
            });
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean beginElytraRestockSwap(ChestMenu chestMenu) {
      int containerSize = chestMenu.getContainer().getContainerSize();
      int wornElytraSlot = -1;
      int wornDurabilityPercent = 101;

      for (int playerMenuSlot = containerSize;
         playerMenuSlot < chestMenu.slots.size();
         playerMenuSlot++
      ) {
         ItemStack stack = chestMenu.getSlot(playerMenuSlot).getItem();
         if (sg.EventLootInventoryRules.isUsableElytra(stack)) {
            int durabilityPercent = durabilityPercent(stack);
            if (durabilityPercent < wornDurabilityPercent) {
               wornDurabilityPercent = durabilityPercent;
               wornElytraSlot = playerMenuSlot;
            }
         }
      }

      if (wornElytraSlot >= 0 && wornDurabilityPercent <= 70) {
         int replacementSlot = -1;
         int replacementDurabilityPercent = wornDurabilityPercent;

         for (int containerSlot = 0; containerSlot < containerSize; containerSlot++) {
            ItemStack stack = chestMenu.getSlot(containerSlot).getItem();
            if (sg.EventLootInventoryRules.isUsableElytra(stack)) {
               int durabilityPercent = durabilityPercent(stack);
               if (durabilityPercent > 70 && durabilityPercent > replacementDurabilityPercent) {
                  replacementDurabilityPercent = durabilityPercent;
                  replacementSlot = containerSlot;
               }
            }
         }

         if (replacementSlot < 0) {
            this.logOwnerMessage("в складе нет элитры лучше 70% (своя " + wornDurabilityPercent + "%)");
            this.state.elytraRestockChecked = true;
            return false;
         } else {
            this.logOwnerMessage("меняю элитру " + wornDurabilityPercent + "% на " + replacementDurabilityPercent + "% из склада");
            this.state.elytraRestockChecked = true;
            this.state.storageSourceSlot = replacementSlot;
            this.state.playerReturnSlot = wornElytraSlot;
            this.state.restockSwapStage = 1;
            this.pickupMenuSlot(chestMenu, replacementSlot);
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean restockFromStorage(ChestMenu chestMenu) {
      if (this.isAppleFunctionEnabled() && !this.state.appleRestockChecked && this.appleHotbarSlot() < 0) {
         this.state.appleRestockChecked = true;
         if (this.takeAppleFromStorage(chestMenu)) {
            return true;
         }
      }

      if (this.isTotemFunctionEnabled() && !this.state.totemRestockChecked && !this.hasUsableTotem()) {
         this.state.totemRestockChecked = true;
         if (this.takeTotemFromStorage(chestMenu)) {
            return true;
         }
      }

      if (this.state.restockSwapStage != 0) {
         return this.completeRestockSwap(chestMenu);
      } else if (!this.state.elytraRestockChecked && this.beginElytraRestockSwap(chestMenu)) {
         return true;
      } else if (this.needsMatchingRockets()
         && this.beginRestockItem(
            chestMenu,
            rocketStack -> rocketStack.getItem() == Items.FIREWORK_ROCKET
               && (this.fireworkFlightLevel() <= 0 || sg.EventLootInventoryRules.rocketFlightDuration(rocketStack) == this.fireworkFlightLevel()),
            ROCKET_RESTOCK_NAME
         )) {
         return true;
      } else {
         return this.carrotCount() < 32 && this.beginRestockItem(chestMenu, carrotStack -> carrotStack.getItem() == Items.GOLDEN_CARROT, CARROT_RESTOCK_NAME)
            ? true
            : this.pearlCount() <= 3 && this.beginRestockItem(chestMenu, pearlStack -> pearlStack.getItem() == Items.ENDER_PEARL, PEARL_RESTOCK_NAME);
      }
   }

   private int findCursorReturnSlot(ChestMenu chestMenu, ItemStack carriedStack) {
      int containerSize = chestMenu.getContainer().getContainerSize();
      if (this.state.storageSourceSlot >= 0
         && this.state.storageSourceSlot < containerSize
         && canMergeStack(chestMenu.getSlot(this.state.storageSourceSlot).getItem(), carriedStack)) {
         return this.state.storageSourceSlot;
      }

      for (int containerSlot = 0; containerSlot < containerSize; containerSlot++) {
         if (canMergeStack(chestMenu.getSlot(containerSlot).getItem(), carriedStack)) {
            this.logChangedMessage(CURSOR_RETURN_SLOT_LOG_KEY, CURSOR_RETURN_SLOT_CHANGED_MESSAGE);
            return containerSlot;
         }
      }

      for (int playerMenuSlot = containerSize;
         playerMenuSlot < chestMenu.slots.size();
         playerMenuSlot++
      ) {
         if (canMergeStack(chestMenu.getSlot(playerMenuSlot).getItem(), carriedStack)) {
            this.logOwnerMessage("склад полон — остаток " + carriedStack.getItem() + " забираю себе");
            return playerMenuSlot;
         }
      }

      this.logOwnerMessage("остаток " + carriedStack.getItem() + " девать некуда — бросаю");
      return -999;
   }

   private void openLootChest() {
      if (this.state.walkGoalChest != null) {
         if (this.state.chestSearchTimer.hasElapsed(WALK_CHEST_RESCAN_DELAY_MILLIS, true)) {
            BlockPos reachableChest = this.chestNear(WALK_CHEST_PICKUP_RADIUS, true);
            if (reachableChest == null) {
               this.logChangedMessage(WALK_CHEST_PENDING_LOG_KEY, WALK_CHEST_PENDING_MESSAGE);
            } else {
               this.cancelWalkGoal();
               this.state.targetChest = reachableChest;
               this.state.chestOpenAttempts = 0;
               this.state.chestTargetChosenAt = monotonicMillis();
               this.logOwnerMessage(
                  "дошёл, дотягиваюсь до сундука "
                     + reachableChest.getX()
                     + " "
                     + reachableChest.getY()
                     + " "
                     + reachableChest.getZ()
               );
            }
         }
      } else {
         float rotationError = this.state.targetChest == null ? UNKNOWN_LOOT_CHEST_ROTATION_ERROR : sg.EventLootFlightRotation.rotateNeuralStableToward(this.state.chestRotationSmoother, Vec3.atCenterOf(this.state.targetChest));
         BlockPos targetedLootChest = this.targetedChest(true);
         if (targetedLootChest != null && this.state.excludedChests.contains(targetedLootChest)) {
            targetedLootChest = null;
         }

         if (targetedLootChest != null) {
            if (this.state.actionTimer.hasElapsed(LOOT_CHEST_CLICK_DELAY_MILLIS, true)) {
               this.logOwnerMessage(
                  "жму сундук "
                     + targetedLootChest.getX()
                     + " "
                     + targetedLootChest.getY()
                     + " "
                     + targetedLootChest.getZ()
                     + ", попытка "
                     + (this.state.chestOpenAttempts + 1)
               );
               this.tryOpenChest(targetedLootChest);
               if (this.state.targetChest != null && ++this.state.chestOpenAttempts > 12) {
                  this.state.excludedChests.add(this.state.targetChest.immutable());
                  this.state.targetChest = null;
               }
            }
         } else {
            if (this.state.targetChest == null) {
               if (!this.state.chestSearchTimer.hasElapsed(LOOT_CHEST_SEARCH_DELAY_MILLIS, true)) {
                  return;
               }

               this.state.targetChest = this.chestNear(LOOT_CHEST_PICKUP_RADIUS, true);
               this.state.chestOpenAttempts = 0;
               if (this.state.targetChest == null) {
                  BlockPos distantChest = !this.state.walkingAwayFromPlayer && mc.player.onGround() ? this.findChestNear(LOOT_CHEST_WALK_RADIUS, true, false) : null;
                  if (distantChest != null) {
                     this.walkToChestGoal(distantChest);
                     this.logChangedMessage(WALK_CHEST_CHOSEN_LOG_KEY, "дотянуться не могу, иду ногами к " + distantChest);
                     return;
                  }

                  this.state.lastLogMessageByKey.remove(WALK_CHEST_MISSING_CLEAR_KEY);
                  if (this.state.lootTraceTimer.hasElapsed(LOOT_NO_CHEST_TRACE_INTERVAL_MILLIS, true)) {
                     this.logOwnerMessage(
                        "эндер-сундука рядом нет: стою "
                           + (int)mc.player.getX()
                           + " "
                           + (int)mc.player.getY()
                           + " "
                           + (int)mc.player.getZ()
                           + ", на земле="
                           + mc.player.onGround()
                           + ", разобрано мной="
                           + this.state.excludedChests.size()
                     );
                  }

                  return;
               }

               this.state.walkGoalChest = null;
               this.state.lastLogMessageByKey.remove(WALK_CHEST_FOUND_CLEAR_KEY);
               this.state.chestTargetChosenAt = monotonicMillis();
               this.logOwnerMessage("выбрал сундук " + this.state.targetChest.getX() + " " + this.state.targetChest.getY() + " " + this.state.targetChest.getZ());
            }

            double interactionRange = mc.player.blockInteractionRange();
            boolean alignedInRange = rotationError <= 2.0F
               && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.targetChest)) <= interactionRange * interactionRange;
            if (alignedInRange && monotonicMillis() - this.state.chestTargetChosenAt > LOOT_ALIGNED_CLICK_GRACE_MILLIS && this.state.actionTimer.hasElapsed(LOOT_ALIGNED_CLICK_DELAY_MILLIS, true)) {
               this.logOwnerMessage(
                  "луч молчит, но навёлся — жму "
                     + this.state.targetChest.getX()
                     + " "
                     + this.state.targetChest.getY()
                     + " "
                     + this.state.targetChest.getZ()
                     + ", попытка "
                     + (this.state.chestOpenAttempts + 1)
                     + (this.hasClearViewOfBlock(this.state.targetChest) ? "" : LOOT_OBSTRUCTED_TRACE_SUFFIX)
               );
               this.tryOpenChest(this.state.targetChest);
               if (++this.state.chestOpenAttempts > 12) {
                  this.state.excludedChests.add(this.state.targetChest.immutable());
                  this.state.targetChest = null;
               }
            }
         }
      }
   }

   private void logPhaseStatus() {
      if (this.state.statusTraceTimer.hasElapsed(PHASE_TRACE_INTERVAL_MILLIS, true)) {
         if (mc.player != null) {
            StringBuilder message = new StringBuilder(this.state.phase.toString()).append(PHASE_TRACE_SEPARATOR);
            message.append((int)mc.player.getX()).append(' ').append((int)mc.player.getY()).append(' ').append((int)mc.player.getZ());
            message.append(PHASE_TRACE_HEALTH_LABEL).append((int)mc.player.getHealth()).append('+').append((int)mc.player.getAbsorptionAmount());
            message.append(PHASE_TRACE_GROUND_LABEL).append(mc.player.onGround());
            message.append(PHASE_TRACE_ELYTRA_LABEL).append(mc.player.isFallFlying());
            message.append(PHASE_TRACE_ITEMS_LABEL).append(sg.InventorySnapshotRecovery.occupiedSlots(mc.player));
            message.append(PHASE_TRACE_SCREEN_LABEL).append(mc.screen == null ? PHASE_TRACE_NO_SCREEN_DESCRIPTION : mc.screen.getClass().getSimpleName());
            if (this.state.eventOpenAt > 0L) {
               message.append(PHASE_TRACE_OPENING_LABEL).append((this.state.eventOpenAt - monotonicMillis()) / PHASE_TRACE_MILLIS_PER_SECOND).append('с');
            }

            switch (this.state.phase) {
               case SCAN:
                  message.append(SCAN_TRACE_ANARCHY_LABEL)
                     .append(this.state.scannedAnarchy)
                     .append(SCAN_TRACE_HUB_LABEL)
                     .append(BossHealthOverlay.isHub)
                     .append(SCAN_TRACE_WAIT_WORLD_LABEL)
                     .append(this.state.waitingForScanWorld)
                     .append(SCAN_TRACE_WAIT_REPLY_LABEL)
                     .append(this.state.waitingForScanReply)
                     .append(SCAN_TRACE_CANDIDATES_LABEL)
                     .append(this.state.foundCandidates.size());
                  break;
               case HUB:
                  message.append(HUB_TRACE_WAIT_LABEL).append(Math.max(0L, this.state.hubPauseUntil - monotonicMillis()) / HUB_TRACE_MILLIS_PER_SECOND).append('с');
                  break;
               case GOTO:
               case PREPARE:
                  message.append(PREPARE_TRACE_TARGET_LABEL).append(this.state.targetAnarchy).append(PREPARE_TRACE_TELEPORT_LABEL).append(this.state.randomTeleportRequested).append('/').append(this.state.randomTeleportRequestAt != 0L);
                  break;
               case TAKEOFF:
               case CRUISE:
               case APPROACH:
                  message.append(FLIGHT_TRACE_TARGET_LABEL)
                     .append(this.state.targetAnarchy)
                     .append(FLIGHT_TRACE_ROCKETS_LABEL)
                     .append(sg.EventLootInventoryRules.countItem(mc.player, Items.FIREWORK_ROCKET))
                     .append(FLIGHT_TRACE_CRUISE_ALTITUDE_LABEL)
                     .append(this.state.cruiseAltitudeReached);
                  break;
               case DIVE:
                  message.append(DIVE_TRACE_ROCKETS_LABEL)
                     .append(sg.EventLootInventoryRules.countItem(mc.player, Items.FIREWORK_ROCKET))
                     .append(String.format(Locale.ROOT, DIVE_TRACE_SPEED_FORMAT, sg.EventLootFlightRotation.movementSpeed()));
               case ESCAPE:
               case WAIT:
               default:
                  break;
               case RETURN:
                  message.append(RETURN_TRACE_ANARCHY_LABEL)
                     .append(this.state.targetAnarchyJoinSent)
                     .append(RETURN_TRACE_TIME_CHECK_LABEL)
                     .append(this.state.eventDelayQuerySent)
                     .append(RETURN_TRACE_TELEPORT_LABEL)
                     .append(this.state.randomTeleportRequested)
                     .append('/')
                     .append(this.state.randomTeleportRequestAt != 0L)
                     .append(RETURN_TRACE_HOME_LABEL)
                     .append(this.state.homeTeleportSent)
                     .append(RETURN_TRACE_QUICK_LABEL)
                     .append(this.state.quickReturn);
                  break;
               case HOVER:
                  message.append(HOVER_TRACE_BOSS_BAR_LABEL)
                     .append(this.eventBossBarPercent())
                     .append('%')
                     .append(HOVER_TRACE_PEARL_LABEL)
                     .append(this.state.pearlThrown)
                     .append(HOVER_TRACE_DEADLINE_LABEL)
                     .append(this.state.pearlThrowAt == 0L ? HOVER_TRACE_NO_DEADLINE_DESCRIPTION : this.state.pearlThrowAt - monotonicMillis() + "мс");
                  break;
               case LOOT:
                  message.append(LOOT_TRACE_CHEST_LABEL)
                     .append(this.state.openedChest)
                     .append(LOOT_TRACE_CHEST_COUNT_LABEL)
                     .append(this.state.lootedChestCount)
                     .append(LOOT_TRACE_CLICKS_LABEL)
                     .append(this.state.lootClickCount)
                     .append(LOOT_TRACE_ESCAPE_LABEL)
                     .append(this.state.walkingAwayFromPlayer);
                  break;
               case SAVE:
                  message.append(SAVE_TRACE_ARRIVED_LABEL)
                     .append(this.state.storageAnarchyReached)
                     .append(SAVE_TRACE_TRANSFERRED_LABEL)
                     .append(this.state.lootSaved)
                     .append(SAVE_TRACE_RESTOCK_LABEL)
                     .append(this.state.storageRestockFinished)
                     .append(SAVE_TRACE_TARGET_LABEL)
                     .append(this.state.targetChest);
            }

            this.logOwnerMessage(message.toString());
         }
      }
   }

   private BlockPos targetedBlock(Block block) {
      if (mc.player != null && mc.level != null) {
         if (mc.player.pick(mc.player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult blockHit) {
            if (blockHit.getType() != HitResult.Type.BLOCK) {
               return null;
            } else {
               return mc.level.getBlockState(blockHit.getBlockPos()).getBlock() == block
                  ? blockHit.getBlockPos()
                  : null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void cancelBaritoneGoal() {
      IBaritone baritone = this.baritoneForPlayer();
      if (baritone != null) {
         mc.schedule(() -> {
            try {
               baritone.getPathingBehavior().cancelEverything();
            } catch (Throwable ignoredPathCancelFailure) {
            }
         });
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (BritvaClient.betaAccess) {
         syncSessionState();
         if (mc.player == null || mc.level == null) {
            return;
         }

         if (!BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
            this.logChangedMessage(OWNER_MISMATCH_LOG_KEY, "тик не мой: модуль включён, но владение не за мной (владельцев " + BotSessionManager.getInstance().countModuleOwners(this.getName()) + ")");
            return;
         }

         this.state.lastLogMessageByKey.remove(OWNER_MISMATCH_CLEAR_LOG_KEY);
         this.drainOwnerChatLines();
         if (this.state.deferredHubPauseReason != null) {
            String pauseReason = this.state.deferredHubPauseReason;
            long pauseMillis = this.state.deferredHubPauseMillis;
            this.state.deferredHubPauseReason = null;
            this.pauseInHub(pauseReason, pauseMillis);
            if (this.state.phase == AutoEventLoot.Phase.HUB) {
               return;
            }
         }

         if (mc.player.isDeadOrDying()) {
            this.state.deathDetected = true;
         }

         if (this.state.deathDetected) {
            this.disableAfterDeath();
            return;
         }

         Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         sg.EventLootCoordination.heartbeat(ownerKey);
         sg.EventLootCoordination.setWorkerScanning(ownerKey, this.state.phase == AutoEventLoot.Phase.SCAN);
         this.updateBotViewDistance(ownerKey);
         if (this.state.targetAnarchy > 0) {
            sg.EventLootCoordination.claimAnarchy(ownerKey, this.state.targetAnarchy);
         } else if (this.state.upcomingEventAnarchy > 0) {
            sg.EventLootCoordination.claimAnarchy(ownerKey, this.state.upcomingEventAnarchy);
         }

         if (this.state.phase == AutoEventLoot.Phase.LOOT) {
            if (this.state.openedChest != null) {
               sg.EventLootCoordination.claimChest(ownerKey, this.state.openedChest);
            } else if (this.state.targetChest != null) {
               sg.EventLootCoordination.claimChest(ownerKey, this.state.targetChest);
            }
         }

         this.trackPhaseTransition();
         this.observeFrozenAirbornePlayer();
         if (this.handleReconnectRequest()) {
            return;
         }

         if (this.clearInventoryCursor()) {
            return;
         }

         this.state.lastLogMessageByKey.remove(CURSOR_CLEAR_LOG_KEY);
         this.logPhaseStatus();
         this.setBaritoneRotationControl(
            this.state.phase == AutoEventLoot.Phase.SAVE
               || this.state.phase == AutoEventLoot.Phase.TAKEOFF
               || this.state.phase == AutoEventLoot.Phase.CRUISE
               || this.state.phase == AutoEventLoot.Phase.APPROACH
               || this.state.phase == AutoEventLoot.Phase.DIVE
               || this.state.phase == AutoEventLoot.Phase.ESCAPE
               || this.state.phase == AutoEventLoot.Phase.HOVER
               || this.state.phase == AutoEventLoot.Phase.LOOT && this.state.walkGoalChest == null && !this.state.walkingAwayFromPlayer && !this.state.escapingDrowning
         );
         switch (this.state.phase) {
            case SCAN:
               this.tickScanByAnarchy();
               break;
            case HUB:
               this.tickHub();
               break;
            case GOTO:
               this.tickGoto();
               break;
            case PREPARE:
               this.tickPrepare();
               break;
            case TAKEOFF:
               this.tickTakeoff();
               break;
            case CRUISE:
               this.tickCruise();
               break;
            case APPROACH:
               this.tickApproach();
               break;
            case DIVE:
               this.tickDive();
               break;
            case ESCAPE:
               this.tickEscape();
               break;
            case WAIT:
               this.tickWaitBeforeReturn();
               break;
            case RETURN:
               this.tickReturn();
               break;
            case HOVER:
               this.tickHover();
               break;
            case LOOT:
               this.tickLoot();
               break;
            case SAVE:
               this.tickSave();
         }
      }
   }

   public static void syncSessionState() {
      if (Minecraft.getInstance().isSameThread()) {
         AutoEventLoot module = INSTANCE.get();
         if (module != null) {
            Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (ownerKey != sessionKey) {
               if (sessionKey != null) {
                  sessionStates.put(sessionKey, module.state);
               }

               module.state = sessionStates.computeIfAbsent(ownerKey, newOwnerKey -> new AutoEventLoot.State());
               sessionKey = ownerKey;
            }
         }
      }
   }

   private long takeoffDelayMillis() {
      if (this.takeoffMode.isSelected(HOVER_AUTO_TAKEOFF_MODE)) {
         return this.populationTakeoffDelayMillis();
      }

      SliderSetting delaySetting = this.state.eventKind == sg.ServerEventChatParser.Kind.BEACON ? this.beaconTakeoffDelaySeconds : this.meteorTakeoffDelaySeconds;
      return (long)(delaySetting.getValue() * TAKEOFF_MILLIS_PER_SECOND);
   }

   private boolean hasClearViewOfBlock(BlockPos position) {
      if (mc.level != null && mc.player != null) {
         Vec3 eyePosition = mc.player.getEyePosition(1.0F);
         Vec3 blockCenter = Vec3.atCenterOf(position);
         BlockHitResult hit = mc.level
            .clip(new ClipContext(eyePosition, blockCenter, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
         return hit.getType() != HitResult.Type.BLOCK || hit.getBlockPos().equals(position);
      } else {
         return false;
      }
   }

   @Override
   public String getSessionStatus(Object ownerKey) {
      AutoEventLoot.State ownerState = ownerKey == sessionKey ? this.state : sessionStates.get(ownerKey);
      if (ownerState == null) {
         return NO_OWNER_STATE_STATUS;
      }

      AutoEventLoot.State previousState = this.state;

      try {
         this.state = ownerState;
         return this.statusForPlayer(
            ownerKey instanceof BotSession botSession ? botSession.getPlayer() : mc.player
         );
      } finally {
         this.state = previousState;
      }
   }

   private void walkAwayFromPlayer() {
      if (mc.level != null && mc.player != null) {
         Player player = this.nearestOtherPlayer();
         if (player == null) {
            this.cancelBaritoneControl();
         } else if (this.state.playerEscapeTimer.hasElapsed(PLAYER_ESCAPE_GOAL_INTERVAL_MILLIS, true)) {
            double awayX = mc.player.getX() - player.getX();
            double awayZ = mc.player.getZ() - player.getZ();
            double horizontalDistance = Math.sqrt(
               awayX * awayX + awayZ * awayZ
            );
            if (horizontalDistance < PLAYER_ESCAPE_DIRECTION_EPSILON) {
               awayX = 1.0;
               awayZ = 0.0;
               horizontalDistance = 1.0;
            }

            int goalX = (int)(mc.player.getX() + awayX / horizontalDistance * PLAYER_ESCAPE_GOAL_DISTANCE_X);
            int goalZ = (int)(mc.player.getZ() + awayZ / horizontalDistance * PLAYER_ESCAPE_GOAL_DISTANCE_Z);
            if (!this.state.walkingAwayFromPlayer) {
               this.state.walkingAwayFromPlayer = true;
               this.logOwnerMessage("рядом " + player.getGameProfile().getName() + " — ухожу с добычей");
            }

            IBaritone baritone = this.baritoneForPlayer();
            if (baritone != null) {
               BotSessionManager.configureSmoothLook();
               mc.schedule(() -> {
                  try {
                     baritone.getCustomGoalProcess().setGoalAndPath(new GoalXZ(goalX, goalZ));
                  } catch (Throwable ignoredEscapePathFailure) {
                  }
               });
            }
         }
      }
   }

   private void logOwnerMessage(String message) {
      String ownerName = BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession botSession
         ? botSession.getNickname()
         : PRIMARY_OWNER_DESCRIPTION;
      sg.ClientTraceLog.log(OWNER_TRACE_CATEGORY, "[" + ownerName + "] " + message);
   }

   private void tickHub() {
      if (monotonicMillis() >= this.state.hubPauseUntil) {
         this.state.phase = AutoEventLoot.Phase.SCAN;
         if (this.state.upcomingEventAnarchy > 0) {
            if (this.canSendAnarchyJoin()) {
               this.state.scannedAnarchy = this.state.upcomingEventAnarchy;
               this.state.scanRetryCount = 0;
               this.state.revisitingUpcomingEvent = true;
               this.state.waitingForScanWorld = true;
               this.rememberAnarchyJoinWorld();
               this.state.actionTimer.reset();
               this.joinAnarchy(this.state.scannedAnarchy);
               this.logOwnerMessage("время вышло, возвращаюсь на " + this.state.scannedAnarchy);
            }
         } else if (this.searchMode.isSelected(HUB_API_SEARCH_MODE)) {
            this.logOwnerMessage(HUB_API_SCAN_RESUMED_MESSAGE);
         } else {
            this.resetWorkerScanRoute();
            this.logOwnerMessage(HUB_ANARCHY_SCAN_RESUMED_MESSAGE);
         }
      } else {
         if (!BossHealthOverlay.isHub && this.state.actionTimer.hasElapsed(HUB_COMMAND_RETRY_MILLIS, true)) {
            this.sendCommand(HUB_RETRY_COMMAND);
         }
      }
   }

   private static long eventWindowPauseSeconds(long reportedDelaySeconds) {
      if (reportedDelaySeconds < 0L) {
         return 0L;
      }

      for (long[] windowSeconds : EVENT_PAUSE_WINDOWS_SECONDS) {
         if (reportedDelaySeconds >= windowSeconds[0] && reportedDelaySeconds <= windowSeconds[1]) {
            long pauseSeconds = reportedDelaySeconds - windowSeconds[2];
            return pauseSeconds > 0L ? pauseSeconds + EVENT_WINDOW_WAIT_BUFFER_SECONDS : 0L;
         }
      }

      return 0L;
   }

   public static void requestWorldStateReconnect() {
      AutoEventLoot module = getModule(AutoEventLoot.class);
      if (module != null && module.isEnabled()) {
         if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(module)) {
            syncSessionState();
            if (module.state != null) {
               module.state.worldStateReconnectRequested = true;
               module.state.reconnectTimer.reset();
            }
         }
      }
   }

   private long rocketIntervalMillis() {
      return sg.EventLootFlightRotation.rocketDelayMillis(this.fireworkFlightLevel.getValue());
   }

   private String describeCrosshairBlock() {
      if (mc.player != null && mc.level != null) {
         return mc.player.pick(mc.player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult blockHit
               && blockHit.getType() == HitResult.Type.BLOCK
            ? mc.level.getBlockState(blockHit.getBlockPos()).getBlock() + " в " + blockHit.getBlockPos()
            : "пустоту (дальность " + String.format(Locale.ROOT, CROSSHAIR_RANGE_FORMAT, mc.player.blockInteractionRange()) + ")";
      } else {
         return NO_CROSSHAIR_PLAYER_DESCRIPTION;
      }
   }

   private boolean selectSafeChestOpeningSlot() {
      Inventory inventory = mc.player.getInventory();
      if (this.isSafeChestOpeningStack(inventory.getItem(inventory.selected))) {
         return false;
      }

      int safeHotbarSlot = -1;

      for (int emptySlot = 0; emptySlot < 9; emptySlot++) {
         if (inventory.getItem(emptySlot).isEmpty()) {
            safeHotbarSlot = emptySlot;
            break;
         }
      }

      if (safeHotbarSlot < 0) {
         for (int safeStackSlot = 0; safeStackSlot < 9; safeStackSlot++) {
            if (this.isSafeChestOpeningStack(inventory.getItem(safeStackSlot))) {
               safeHotbarSlot = safeStackSlot;
               break;
            }
         }
      }

      if (safeHotbarSlot < 0) {
         return false;
      }

      inventory.selected = safeHotbarSlot;
      this.logChangedMessage(
         CHEST_SAFE_HAND_LOG_KEY,
         "перед сундуком беру слот "
            + safeHotbarSlot
            + " ("
            + (
               inventory.getItem(safeHotbarSlot).isEmpty()
                  ? EMPTY_SAFE_HAND_DESCRIPTION
                  : inventory.getItem(safeHotbarSlot).getItem()
            )
            + ")"
      );
      return true;
   }

   private boolean canDiscardInViewDirection() {
      if (mc.player != null && mc.level != null) {
         Vec3 eyePosition = mc.player.getEyePosition();
         Vec3 viewDirection = mc.player.getViewVector(1.0F);
         Vec3 rayEnd = eyePosition.add(
            viewDirection.x * JUNK_VIEW_RAY_LENGTH_X, viewDirection.y * JUNK_VIEW_RAY_LENGTH_Y, viewDirection.z * JUNK_VIEW_RAY_LENGTH_Z
         );
         BlockHitResult hit = mc.level
            .clip(new ClipContext(eyePosition, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
         if (hit.getType() != HitResult.Type.BLOCK) {
            this.state.lastLogMessageByKey.remove(JUNK_VIEW_CLEAR_LOG_KEY);
            return true;
         } else {
            this.logChangedMessage(JUNK_VIEW_BLOCKED_LOG_KEY, JUNK_VIEW_BLOCKED_MESSAGE);
            sg.EventLootFlightRotation.rotateFast(mc.player.getYRot() + JUNK_VIEW_YAW_STEP, 0.0F);
            return false;
         }
      } else {
         return true;
      }
   }

   private void disableAfterDeath() {
      this.state.deathDetected = false;
      this.disableCurrentOwnerForFailure(DEATH_DISABLE_REASON);
   }

   private List<Integer> availableAnarchies() {
      List<String> serverNames = sg.AnarchyServerNames.knownServers();
      if (serverNames.isEmpty()) {
         sg.FunTimeApiClient.requestServersInfo(result -> {
            if (result.ok()) {
               sg.AnarchyServerNames.acceptServerList(result.response());
            }
         });
         return new ArrayList<>(sg.AuctionPurchaseRules.ANARCHY_NUMBERS);
      }

      List<Integer> anarchies = new ArrayList<>();

      for (String serverName : serverNames) {
         String normalizedName = serverName == null ? "" : serverName.toLowerCase(Locale.ROOT);
         if (normalizedName.startsWith(ANARCHY_SERVER_NAME_PREFIX)) {
            String anarchyDigits = normalizedName.substring(ANARCHY_SERVER_PREFIX_FOR_LENGTH.length());
            if (!anarchyDigits.isEmpty()
               && anarchyDigits.chars().allMatch(Character::isDigit)
               && !sg.AnarchyServerNames.isTwoDigitAnarchy(serverName)) {
               anarchies.add(Integer.parseInt(anarchyDigits));
            }
         }
      }

      if (anarchies.isEmpty()) {
         return new ArrayList<>(sg.AuctionPurchaseRules.ANARCHY_NUMBERS);
      }

      this.logOwnerMessage("список анархий с базы: " + anarchies.size() + " против " + sg.AuctionPurchaseRules.ANARCHY_NUMBERS.size() + " зашитых");
      return anarchies;
   }

   private boolean hasUnexpectedChestMenu() {
      boolean preflightPhase = this.state.phase == AutoEventLoot.Phase.SCAN
         || this.state.phase == AutoEventLoot.Phase.HUB
         || this.state.phase == AutoEventLoot.Phase.GOTO
         || this.state.phase == AutoEventLoot.Phase.PREPARE
         || this.state.phase == AutoEventLoot.Phase.TAKEOFF
         || this.state.phase == AutoEventLoot.Phase.CRUISE
         || this.state.phase == AutoEventLoot.Phase.APPROACH
         || this.state.phase == AutoEventLoot.Phase.DIVE;
      if (!preflightPhase) {
         return false;
      } else if (this.arePlayerBlocksUnloaded() || BossHealthOverlay.isHub) {
         return false;
      } else {
         return !this.carriedStack().isEmpty() ? false : sg.InventorySnapshotRecovery.occupiedSlots(mc.player) > 1;
      }
   }

   private boolean completeRestockSwap(ChestMenu chestMenu) {
      if (this.state.restockSwapStage == 1) {
         this.state.restockSwapStage = 2;
         this.pickupMenuSlot(chestMenu, this.state.playerReturnSlot);
         return true;
      } else {
         ItemStack carriedStack = this.carriedStack();
         if (carriedStack.isEmpty()) {
            this.state.restockSwapStage = 0;
            this.state.cursorReturnAttempts = 0;
            return true;
         } else if (++this.state.cursorReturnAttempts > 6) {
            this.logOwnerMessage("остаток " + carriedStack.getItem() + " не удалось разложить за 6 попыток — бросаю, чтобы не висел на курсоре");
            this.state.restockSwapStage = 0;
            this.state.cursorReturnAttempts = 0;
            this.pickupMenuSlot(chestMenu, -999);
            return true;
         } else {
            this.pickupMenuSlot(chestMenu, this.findCursorReturnSlot(chestMenu, carriedStack));
            return true;
         }
      }
   }

   private void updateBotViewDistance(Object ownerKey) {
      if (ownerKey instanceof BotSession botSession) {
         boolean needsChunks = this.state.phase == AutoEventLoot.Phase.TAKEOFF
            || this.state.phase == AutoEventLoot.Phase.CRUISE
            || this.state.phase == AutoEventLoot.Phase.APPROACH
            || this.state.phase == AutoEventLoot.Phase.DIVE
            || this.state.phase == AutoEventLoot.Phase.ESCAPE
            || this.state.phase == AutoEventLoot.Phase.HOVER
            || this.state.phase == AutoEventLoot.Phase.LOOT
            || this.state.phase == AutoEventLoot.Phase.SAVE
            || this.state.phase == AutoEventLoot.Phase.RETURN;
         if (needsChunks) {
            botSession.setTemporaryViewDistance(9);
         } else {
            botSession.clearTemporaryViewDistance();
         }
      }
   }

   private AutoEventLoot.Candidate chooseLeastClaimedCandidate(List<AutoEventLoot.Candidate> candidates) {
      Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      List<AutoEventLoot.Candidate> leastClaimedCandidates = new ArrayList<>();
      int fewestClaims = UNSET_CANDIDATE_CLAIM_COUNT;

      for (AutoEventLoot.Candidate candidate : candidates) {
         int otherClaims = sg.EventLootCoordination.otherAnarchyClaims(candidate.anarchy(), ownerKey);
         if (otherClaims < fewestClaims) {
            fewestClaims = otherClaims;
            leastClaimedCandidates.clear();
            leastClaimedCandidates.add(candidate);
         } else if (otherClaims == fewestClaims) {
            leastClaimedCandidates.add(candidate);
         }
      }

      AutoEventLoot.Candidate selectedCandidate = leastClaimedCandidates.get(new Random().nextInt(leastClaimedCandidates.size()));
      if (fewestClaims > 0) {
         this.logOwnerMessage("свободных анархий нет, иду на " + selectedCandidate.anarchy() + " вместе с " + fewestClaims + " своими");
      }

      return selectedCandidate;
   }

   private boolean ensureTakeoff() {
      if (mc.player.onGround()) {
         this.state.groundedTicks++;
         this.state.airborneTicks = 0;
         this.state.takeoffGroundY = mc.player.getY();
         this.selectConfiguredRocket();
         if (this.state.groundedTicks >= 3) {
            this.state.Ьн = 0L;
            this.state.takeoffRocketNeeded = true;
            this.state.glideRequestPending = false;
            this.state.glideRequestAttempts = 0;
            this.state.lastGlideRequestAt = 0L;
            this.state.rocketThrustCheckStartedAt = 0L;
         }

         if (sg.EventLootFlightRotation.pitchError(JUMP_READY_PITCH) > 1.0F) {
            this.logChangedMessage(JUMP_PITCH_WAIT_LOG_KEY, JUMP_PITCH_WAIT_MESSAGE);
            this.state.jumpRequested = false;
            mc.player.setJumping(false);
            return false;
         } else {
            this.state.lastLogMessageByKey.remove(JUMP_PITCH_READY_CLEAR_KEY);
            this.state.jumpRequested = true;
            mc.player.setJumping(true);
            return false;
         }
      } else {
         this.state.groundedTicks = 0;
         this.state.airborneTicks++;
         this.state.jumpRequested = false;
         mc.player.setJumping(false);
         if (!mc.player.isFallFlying()) {
            if (!sg.EventLootInventoryRules.isUsableElytra(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
               return false;
            }

            long now = monotonicMillis();
            double verticalVelocity = mc.player.getDeltaMovement().y;
            double heightAboveTakeoff = mc.player.getY() - this.state.takeoffGroundY;
            if (!this.state.glideRequestPending) {
               if (this.state.airborneTicks < 1) {
                  return false;
               }

               boolean falling = verticalVelocity < TAKEOFF_FALL_VELOCITY;
               if (heightAboveTakeoff <= TAKEOFF_HEIGHT_THRESHOLD && !falling) {
                  return false;
               }

               this.requestElytraStart(
                  now,
                  falling
                     ? "падаю без элитры, vy=" + String.format(Locale.ROOT, TAKEOFF_VELOCITY_FORMAT, verticalVelocity)
                     : "оторвался на " + String.format(Locale.ROOT, TAKEOFF_HEIGHT_FORMAT, heightAboveTakeoff) + " м"
               );
               return false;
            } else if (!this.state.takeoffRocketNeeded || now - this.state.lastGlideRequestAt < TAKEOFF_INITIAL_RESPONSE_GRACE_MILLIS) {
               long retryDelayMillis = Math.max(MIN_GLIDE_REQUEST_RETRY_MILLIS, this.currentPingMillis() * GLIDE_REQUEST_PING_MULTIPLIER + GLIDE_REQUEST_PING_BUFFER_MILLIS);
               if (now - this.state.lastGlideRequestAt < retryDelayMillis) {
                  return false;
               }

               if (++this.state.glideRequestAttempts > 4) {
                  if (mc.player.onGround()) {
                     this.logOwnerMessage("элитра не раскрылась за " + this.state.glideRequestAttempts + " запросов (пинг " + this.currentPingMillis() + " мс) — сажусь и захожу заново");
                     this.state.glideRequestPending = false;
                     this.state.glideRequestAttempts = 0;
                     this.abortFlightForNoRockets();
                     return false;
                  }

                  this.logChangedMessage(GLIDE_REQUEST_FAILURE_LOG_KEY, GLIDE_REQUEST_FAILURE_MESSAGE);
                  this.state.glideRequestAttempts = 0;
               }

               this.requestElytraStart(now, "ответа нет " + (now - this.state.lastGlideRequestAt) + " мс, попытка " + this.state.glideRequestAttempts);
               this.state.takeoffRocketNeeded = true;
               return false;
            } else {
               if (sg.EventLootFlightRotation.pitchError(TAKEOFF_RETRY_PITCH) > 1.0F) {
                  return false;
               }

               if (!this.useRocket()) {
                  return false;
               }

               this.state.takeoffRocketNeeded = false;
               this.state.чХ = false;
               this.state.rocketThrustCheckStartedAt = now;
               this.state.rocketInitialSpeed = mc.player.getDeltaMovement().length();
               return false;
            }
         } else {
            this.state.glideRequestPending = false;
            this.state.glideRequestAttempts = 0;
            this.state.lastLogMessageByKey.remove(GLIDE_REQUEST_READY_CLEAR_KEY);
            if (this.state.takeoffRocketNeeded) {
               if (sg.EventLootFlightRotation.pitchError(INITIAL_ROCKET_PITCH) > 1.0F) {
                  return true;
               }

               if (!this.useRocket()) {
                  return true;
               }

               this.state.takeoffRocketNeeded = false;
               this.state.чХ = false;
               this.state.rocketThrustCheckStartedAt = monotonicMillis();
               this.state.rocketInitialSpeed = mc.player.getDeltaMovement().length();
               return true;
            } else {
               if (this.state.rocketThrustCheckStartedAt != 0L && monotonicMillis() - this.state.rocketThrustCheckStartedAt > ROCKET_THRUST_CHECK_DELAY_MILLIS) {
                  double movementSpeed = mc.player.getDeltaMovement().length();
                  if (movementSpeed <= this.state.rocketInitialSpeed + MIN_ROCKET_SPEED_INCREASE) {
                     this.logOwnerMessage(
                        "ракета не дала тяги (было "
                           + String.format(Locale.ROOT, PREVIOUS_ROCKET_SPEED_FORMAT, this.state.rocketInitialSpeed)
                           + ", стало "
                           + String.format(Locale.ROOT, CURRENT_ROCKET_SPEED_FORMAT, movementSpeed)
                           + ") — повторяю"
                     );
                     this.state.takeoffRocketNeeded = true;
                  }

                  this.state.rocketThrustCheckStartedAt = 0L;
               }

               if (mc.player.getXRot() > MAX_TAKEOFF_ROCKET_PITCH) {
                  this.logChangedMessage(ROCKET_PITCH_WAIT_LOG_KEY, ROCKET_PITCH_WAIT_MESSAGE);
                  return true;
               }

               this.state.lastLogMessageByKey.remove(ROCKET_PITCH_READY_CLEAR_KEY);
               if (this.state.rocketTimer.hasElapsed(this.rocketIntervalMillis(), false)) {
                  this.useRocket();
               }

               return true;
            }
         }
      }
   }

   private boolean isAppleFunctionEnabled() {
      return this.additionalFunctions.isSelected(APPLE_FUNCTION);
   }

   private void finishSaveAttempt() {
      if (!this.state.lootSaved && this.hasLootedChests() && ++this.state.saveJoinAttempts < 3) {
         this.logOwnerMessage("сейв не вышел, а добыча при мне — перезахожу на анархию сейва (заход " + (this.state.saveJoinAttempts + 1) + " из 3)");
         if (mc.screen != null) {
            mc.player.closeContainer();
         }

         this.state.storageAnarchyReached = false;
         this.state.targetAnarchyJoinSent = false;
         this.state.saveStartedAt = monotonicMillis();
         this.state.targetChest = null;
         this.state.actionTimer.reset();
         this.state.phase = AutoEventLoot.Phase.SAVE;
      } else if (!this.state.lootSaved && this.hasLootedChests()) {
         this.state.saveJoinAttempts = 0;
         this.disableCurrentOwnerForFailure(SAVE_ATTEMPTS_EXHAUSTED_REASON);
      } else {
         this.state.saveJoinAttempts = 0;
         this.cancelBaritoneControl();
         this.state.targetChest = null;
         this.state.excludedChests.clear();
         this.state.lootedChestCount = 0;
         this.state.upcomingEventAnarchy = -1;
         this.state.upcomingEventRetryCount = 0;
         this.resetWorkerScanRoute();
         long now = monotonicMillis();
         long sharedPauseUntil = sg.EventLootCoordination.getOrSetSharedPause(now + SHARED_POST_SAVE_PAUSE_MILLIS);
         this.pauseInHub(this.state.lootSaved ? LOOT_SAVED_PAUSE_REASON : LOOT_RETAINED_PAUSE_REASON, Math.max(MIN_POST_SAVE_PAUSE_MILLIS, sharedPauseUntil - now));
      }
   }

   private String statusForPlayer(Player player) {
      return switch (this.state.phase) {
         case SCAN -> this.state.waitingForScanners ? WAITING_SCANNERS_STATUS : "обход " + this.state.scanRouteIndex + "/" + this.state.scanRoute.size();
         case HUB -> "жду: " + secondsUntil(this.state.hubPauseUntil) + " сек";
         case GOTO -> "иду на " + this.state.targetAnarchy;
         case PREPARE -> PREPARE_STATUS;
         case TAKEOFF -> "взлёт " + (int)(player == null ? 0.0 : player.getY());
         case CRUISE -> "летит "
            + (
               this.state.travelPoint != null && player != null
                  ? (int)Math.sqrt(player.distanceToSqr(this.state.travelPoint.x, player.getY(), this.state.travelPoint.z))
                  : UNKNOWN_CRUISE_DISTANCE_DESCRIPTION
            )
            + " бл";
         case APPROACH -> APPROACH_STATUS;
         case DIVE -> "пике " + (int)(player == null ? 0.0 : player.getY());
         case ESCAPE -> ESCAPE_STATUS;
         case WAIT -> "ивент через " + secondsUntil(this.state.eventOpenAt) + " сек";
         case RETURN -> "возврат " + secondsUntil(this.state.eventOpenAt) + " сек";
         case HOVER -> "жду открытия " + this.eventBossBarPercent() + "%";
         case LOOT -> "сбор " + this.state.lootedChestCount;
         case SAVE -> "сейв " + (this.state.storageAnarchyReached ? SAVE_TRANSFER_STATUS : SAVE_TRAVEL_STATUS);
      };
   }

   private BlockPos targetedContainerHalf(BlockPos position) {
      if (position != null && mc.player != null && mc.level != null) {
         if (mc.player.pick(mc.player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult blockHit) {
            if (blockHit.getType() != HitResult.Type.BLOCK) {
               return null;
            }

            BlockPos targetedPosition = blockHit.getBlockPos();
            return !sg.StorageTargetSearch.isSameContainer(mc.level, position, targetedPosition)
                  && !sg.StorageTargetSearch.isSameContainer(mc.level, targetedPosition, position)
               ? null
               : targetedPosition;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private record Candidate(sg.ServerEventChatParser.Kind kind, Vec3 pos, long openAt, int anarchy, int loot) {
   }

   private record Pending(sg.ServerEventChatParser.Kind kind, long startsAt, int anarchy) {
   }

   public enum Phase {
      SCAN,
      HUB,
      GOTO,
      PREPARE,
      TAKEOFF,
      CRUISE,
      APPROACH,
      DIVE,
      ESCAPE,
      WAIT,
      RETURN,
      HOVER,
      LOOT,
      SAVE;
   }

   private static final class State {
      AutoEventLoot.Phase phase = AutoEventLoot.Phase.SCAN;
      final List<Integer> scanRoute = new ArrayList<>();
      int scanRouteIndex = 0;
      int scanWorkerCount = 1;
      boolean waitingForScanners = false;
      final Stopwatch scanRoundTimer = new Stopwatch();
      int scannedAnarchy = -1;
      int scanRetryCount = 0;
      int cachedAnarchy = -1;
      int anarchyCacheTick = -1;
      boolean waitingForScanWorld = false;
      boolean waitingForScanReply = false;
      long scanQuerySentAt = 0L;
      long lastScanReplyAt = 0L;
      final List<AutoEventLoot.Candidate> foundCandidates = new ArrayList<>();
      final List<AutoEventLoot.Pending> pendingEvents = new ArrayList<>();
      int upcomingEventAnarchy = -1;
      int upcomingEventRetryCount = 0;
      boolean revisitingUpcomingEvent = false;
      WeakReference<Level> anarchyJoinWorld = null;
      long worldChangedAt = 0L;
      sg.ServerEventChatParser.Kind eventKind = null;
      Vec3 travelPoint = null;
      long eventOpenAt = 0L;
      int targetAnarchy = -1;
      long hubPauseUntil = 0L;
      long reportedNextEventSeconds;
      long nextEventReportedAt;
      long scanNextEventSeconds;
      boolean scanDelayQueryFailed;
      int intValue25;
      final Stopwatch actionTimer;
      final Stopwatch У;
      final Stopwatch hotbarSwapTimer;
      final Stopwatch storageSearchTimer;
      final Stopwatch chestSearchTimer;
      final Stopwatch rocketTimer;
      final Stopwatch chestEquipmentTimer;
      final Stopwatch teleportMenuTimer;
      Vec3 eventApproachPoint;
      boolean cruiseAltitudeReached;
      long Ьн;
      boolean jumpRequested;
      boolean чХ;
      boolean climbingOverTerrain;
      boolean randomTeleportRequested;
      boolean worldStateReconnectRequested;
      boolean reconnectHubSent;
      boolean worldStateReconnectDone;
      boolean positionCorrectionReconnectDone;
      boolean positionCorrectionReconnectRequested;
      final long[] positionCorrectionTimes;
      int positionCorrectionCursor;
      final Stopwatch reconnectTimer;
      boolean homeTeleportSent;
      long homeReturnedAt;
      boolean returnDelayQuerySent;
      boolean pearlThrown;
      long pearlThrowAt;
      boolean eatingBeforeReturn;
      boolean walkingAwayFromPlayer;
      final Stopwatch playerEscapeTimer;
      final Stopwatch appleUseTimer;
      boolean eventDelayQuerySent;
      long escapeStartedAt;
      boolean escapeEquipmentChosen;
      boolean keepElytraForEscape;
      boolean targetAnarchyJoinSent;
      long anarchyJoinBackoffUntil;
      boolean scanJoinRetryPending;
      boolean scanAdvancePending;
      int seenApiScanGeneration;
      int anarchyArrivalRetryCount;
      long lastAnarchyJoinSentAt;
      int consecutiveJoinRateLimits;
      long randomTeleportRetryAt;
      long randomTeleportRequestAt;
      final sg.NeuralRotationSmoother chestRotationSmoother;
      BlockPos targetChest;
      BlockPos walkGoalChest;
      int restockSwapStage;
      int storageSourceSlot;
      int playerReturnSlot;
      int cursorReturnAttempts;
      boolean elytraRestockChecked;
      int chestOpenAttempts;
      long chestTargetChosenAt;
      BlockPos openedChest;
      boolean lootCountdownStarted;
      int lootClickCount;
      BlockPos observedLootChest;
      final Stopwatch lootTraceTimer;
      boolean deathDetected;
      boolean hasReachedEventArea;
      boolean wasUsingItem;
      int lastUseTicksRemaining;
      long itemUseStartedAt;
      long appleUseHoldUntil;
      int groundedTicks;
      boolean takeoffRocketNeeded;
      double takeoffGroundY;
      int airborneTicks;
      boolean glideRequestPending;
      long lastGlideRequestAt;
      int glideRequestAttempts;
      long rocketThrustCheckStartedAt;
      double rocketInitialSpeed;
      final Stopwatch statusTraceTimer;
      boolean ownsBaritoneRotation;
      final Stopwatch offhandTotemTimer;
      boolean escapingDrowning;
      long carrotUseStartedAt;
      boolean quickReturn;
      long quickRandomTeleportStartedAt;
      boolean quickReturnDelayQuerySent;
      boolean frozenPlayerReconnectRequested;
      boolean frozenPlayerReconnectDone;
      Vec3 frozenPlayerPosition;
      long frozenPlayerSince;
      int bossBarInitialPercent;
      long bossBarSampleStartedAt;
      final Map<String, String> lastLogMessageByKey;
      boolean awaitingEventDelayResponse;
      sg.ServerEventChatParser.Kind delayResponseKind;
      Vec3 escapeHomePosition;
      Vec3 escapeFlightPoint;
      int lootedChestCount;
      final Set<BlockPos> excludedChests;
      long lootActivityAt;
      long lootStartedAt;
      long lootQuietStartedAt;
      boolean storageAnarchyReached;
      long storageWorldJoinedAt;
      boolean lootSaved;
      int saveJoinAttempts;
      long combatWaitStartedAt;
      int itemUseStartedSlot;
      int clicksDuringItemUse;
      String deferredHubPauseReason;
      long deferredHubPauseMillis;
      boolean storageRestockFinished;
      boolean appleRestockChecked;
      boolean totemRestockChecked;
      BlockPos restockStorageChest;
      long saveStartedAt;
      int intValue27;
      sg.ServerEventChatParser.Kind parsedEventKind;
      boolean parsedEventStatusSeen;
      long parsedEventSeconds;
      boolean parsedEventAlreadyOpen;
      Vec3 parsedEventCoordinates;
      AutoEventLoot.Phase previousPhase;
      long phaseStartedAt;
      private static final long UNKNOWN_NEXT_EVENT_SECONDS = -1L;
      private static final long UNKNOWN_SCAN_EVENT_SECONDS = -1L;
      private static final long UNKNOWN_PARSED_EVENT_SECONDS = -1L;

      private State() {
         this.reportedNextEventSeconds = UNKNOWN_NEXT_EVENT_SECONDS;
         this.nextEventReportedAt = 0L;
         this.scanNextEventSeconds = UNKNOWN_SCAN_EVENT_SECONDS;
         this.scanDelayQueryFailed = false;
         this.intValue25 = 0;
         this.actionTimer = new Stopwatch();
         this.У = new Stopwatch();
         this.hotbarSwapTimer = new Stopwatch();
         this.storageSearchTimer = new Stopwatch();
         this.chestSearchTimer = new Stopwatch();
         this.rocketTimer = new Stopwatch();
         this.chestEquipmentTimer = new Stopwatch();
         this.teleportMenuTimer = new Stopwatch();
         this.eventApproachPoint = null;
         this.cruiseAltitudeReached = false;
         this.Ьн = 0L;
         this.jumpRequested = false;
         this.чХ = false;
         this.climbingOverTerrain = false;
         this.randomTeleportRequested = false;
         this.worldStateReconnectRequested = false;
         this.reconnectHubSent = false;
         this.worldStateReconnectDone = false;
         this.positionCorrectionReconnectDone = false;
         this.positionCorrectionReconnectRequested = false;
         this.positionCorrectionTimes = new long[7];
         this.positionCorrectionCursor = 0;
         this.reconnectTimer = new Stopwatch();
         this.homeTeleportSent = false;
         this.homeReturnedAt = 0L;
         this.returnDelayQuerySent = false;
         this.pearlThrown = false;
         this.pearlThrowAt = 0L;
         this.eatingBeforeReturn = false;
         this.walkingAwayFromPlayer = false;
         this.playerEscapeTimer = new Stopwatch();
         this.appleUseTimer = new Stopwatch();
         this.eventDelayQuerySent = false;
         this.escapeStartedAt = 0L;
         this.escapeEquipmentChosen = false;
         this.keepElytraForEscape = true;
         this.targetAnarchyJoinSent = false;
         this.anarchyJoinBackoffUntil = 0L;
         this.scanJoinRetryPending = false;
         this.scanAdvancePending = false;
         this.seenApiScanGeneration = -1;
         this.anarchyArrivalRetryCount = 0;
         this.lastAnarchyJoinSentAt = 0L;
         this.consecutiveJoinRateLimits = 0;
         this.randomTeleportRetryAt = 0L;
         this.randomTeleportRequestAt = 0L;
         this.chestRotationSmoother = new sg.NeuralRotationSmoother();
         this.targetChest = null;
         this.walkGoalChest = null;
         this.restockSwapStage = 0;
         this.storageSourceSlot = -1;
         this.playerReturnSlot = -1;
         this.cursorReturnAttempts = 0;
         this.elytraRestockChecked = false;
         this.chestOpenAttempts = 0;
         this.chestTargetChosenAt = 0L;
         this.openedChest = null;
         this.lootCountdownStarted = false;
         this.lootClickCount = 0;
         this.observedLootChest = null;
         this.lootTraceTimer = new Stopwatch();
         this.deathDetected = false;
         this.hasReachedEventArea = false;
         this.wasUsingItem = false;
         this.lastUseTicksRemaining = 0;
         this.itemUseStartedAt = 0L;
         this.appleUseHoldUntil = 0L;
         this.groundedTicks = 0;
         this.takeoffRocketNeeded = true;
         this.takeoffGroundY = 0.0;
         this.airborneTicks = 0;
         this.glideRequestPending = false;
         this.lastGlideRequestAt = 0L;
         this.glideRequestAttempts = 0;
         this.rocketThrustCheckStartedAt = 0L;
         this.rocketInitialSpeed = 0.0;
         this.statusTraceTimer = new Stopwatch();
         this.ownsBaritoneRotation = false;
         this.offhandTotemTimer = new Stopwatch();
         this.escapingDrowning = false;
         this.carrotUseStartedAt = 0L;
         this.quickReturn = false;
         this.quickRandomTeleportStartedAt = 0L;
         this.quickReturnDelayQuerySent = false;
         this.frozenPlayerReconnectRequested = false;
         this.frozenPlayerReconnectDone = false;
         this.frozenPlayerPosition = null;
         this.frozenPlayerSince = 0L;
         this.bossBarInitialPercent = -1;
         this.bossBarSampleStartedAt = 0L;
         this.lastLogMessageByKey = new HashMap<>();
         this.awaitingEventDelayResponse = false;
         this.delayResponseKind = null;
         this.escapeHomePosition = null;
         this.escapeFlightPoint = null;
         this.lootedChestCount = 0;
         this.excludedChests = new HashSet<>();
         this.lootActivityAt = 0L;
         this.lootStartedAt = 0L;
         this.lootQuietStartedAt = 0L;
         this.storageAnarchyReached = false;
         this.storageWorldJoinedAt = 0L;
         this.lootSaved = false;
         this.saveJoinAttempts = 0;
         this.combatWaitStartedAt = 0L;
         this.itemUseStartedSlot = -1;
         this.clicksDuringItemUse = 0;
         this.deferredHubPauseReason = null;
         this.deferredHubPauseMillis = 0L;
         this.storageRestockFinished = false;
         this.appleRestockChecked = false;
         this.totemRestockChecked = false;
         this.restockStorageChest = null;
         this.saveStartedAt = 0L;
         this.intValue27 = 0;
         this.parsedEventKind = null;
         this.parsedEventStatusSeen = false;
         this.parsedEventSeconds = UNKNOWN_PARSED_EVENT_SECONDS;
         this.parsedEventAlreadyOpen = false;
         this.parsedEventCoordinates = null;
         this.previousPhase = null;
         this.phaseStartedAt = 0L;
      }
   }
}
