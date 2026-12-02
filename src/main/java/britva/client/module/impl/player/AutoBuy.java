package britva.client.module.impl.player;

import britva.client.BritvaClient;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.utils.AutoReconnect;
import britva.client.screen.autobuy.AutoBuyGui;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.TextSetting;
import britva.client.util.time.Stopwatch;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.IdleCameraMotion;
import sg.FunTimeModuleGuard;
import sg.AuctionPurchaseTracker;
import sg.DisabledTelegramSender;
import sg.RandomizedInventoryClicks;
import sg.AutomationTimingConfig;
import sg.AutoBuyItemSettings;
import sg.AutoTradeQuizGate;
import sg.AuctionPurchaseRules;
import sg.AfkTurnController;
import sg.SessionResourcePackState;

public class AutoBuy extends Module {
   public static sg.LazyValue<AutoBuy> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoBuy.class));
   ModeSetting category;
   public static MultiSelectSetting extraFunctions = new MultiSelectSetting(AutoBuy.EXTRA_FUNCTIONS_LABEL, AutoBuy.HISTORY_SETTING_OPTION, AutoBuy.NO_KNOCKBACK_SETTING_OPTION, AutoBuy.NO_THORNS_SETTING_OPTION).withDescription(AutoBuy.EXTRA_FUNCTIONS_DESCRIPTION);
   public static BooleanSetting balanceNotifications = new BooleanSetting(AutoBuy.BALANCE_NOTIFICATIONS_LABEL, false).withDescription(AutoBuy.BALANCE_NOTIFICATIONS_DESCRIPTION);
   public static TextSetting balanceThreshold = new TextSetting(AutoBuy.BALANCE_THRESHOLD_LABEL, AutoBuy.DEFAULT_BALANCE_THRESHOLD).numbersOnly().withDescription(AutoBuy.BALANCE_THRESHOLD_DESCRIPTION).visibleWhen(() -> balanceNotifications.getValue());
   public KeybindSetting menuKey;
   public BooleanSetting autoSetup;
   public BooleanSetting autoSell;
   public TextSetting afkIntervalMinutes;
   static Minecraft client = Minecraft.getInstance();
   private static Clip clip;
   private static LineListener soundLoopListener;
   private static boolean soundLoopEnabled = false;
   private Stopwatch balanceNotificationStopwatch;
   private Stopwatch afkIntervalStopwatch;
   private Stopwatch autoSellStopwatch;
   private Stopwatch autoSetupStopwatch;
   private Stopwatch afkSwitchStopwatch;
   private sg.AfkTurnController afkTurnController;
   private boolean belowBalanceThreshold;
   private int balanceNotificationCount;
   private AutoBuy.AfkState afkState;
   private static final long INITIAL_AFK_SWITCH_DELAY_MILLIS = 12000L;
   private static final long INITIAL_AUTOSELL_TIMEOUT_MILLIS = 300000L;
   private static final long INITIAL_AUTOSETUP_TIMEOUT_MILLIS = 180000L;
   private final Map<Object, AutoBuy.State> statesByOwner;
   private Object currentOwner;
   private long lastStatusLogMillis;
   private long totalTickNanos;
   private long historyTickNanos;
   private long auctionTickNanos;
   private long historySlotNanos;
   private int profiledTicks;
   private int maintenanceTicks;
   private static String notificationIconPath = null;
   public int balance;
   private int anarchy;
   private static final long INITIAL_NAVIGATION_TIMEOUT_MILLIS = 5000L;
   private int navigationStage;
   private long navigationStartedMillis;
   private long returnClickStartedMillis;
   private long returnClickDelayMillis;
   private int navigationContainerId;
   private static final long INITIAL_RETURN_CLICK_MIN_MILLIS = 50L;
   private static final long INITIAL_RETURN_CLICK_MAX_MILLIS = 110L;
   private static volatile long suppressScreenUntilMillis;
   private static volatile int suppressedContainerId = -1;
   private static volatile long suppressContainerUntilMillis;
   public Stopwatch refreshStopwatch;
   private static final long INITIAL_SWITCH_SUPPRESSION_MILLIS = 500L;
   private static final long INITIAL_OPEN_INTERVAL_MILLIS = 2000L;
   private long nextAuctionOpenMillis;
   private static final long INITIAL_ANARCHY_SWITCH_INTERVAL_MILLIS = 30000L;
   public Stopwatch purchaseStopwatch;
   private static final Map<Item, List<AutoBuy.BuyHandler>> handlersByItem = new HashMap<>();
   private static final List<AutoBuy.BuyHandler> genericHandlers = new ArrayList<>();
   private final Random random;
   private long refreshDelayMillis;
   private static final int INITIAL_REFRESH_WRONG_SLOT_PERCENT = 5;
   private long lastRefreshMillis;
   private static final long INITIAL_REFRESH_TIMEOUT_MILLIS = 3000L;
   private long nextCameraDriftMillis;
   private float remainingYawDrift;
   private float remainingPitchDrift;
   private int suspiciousContainerId;
   private long suspiciousStartedMillis;
   private static final long INITIAL_PURCHASE_TIMING_OFFSET_MILLIS = 60L;
   private boolean purchaseTimingAdjusted;
   private static int scannedLots;
   private static int lotsWithHandlers;
   private static int enabledHandlers;
   private static int disabledHandlers;
   private static final LinkedHashSet<String> unhandledItemNames = new LinkedHashSet<>();
   private long lastPageLogMillis;
   Stopwatch menuClickStopwatch;
   boolean needsCategorySelection;
   private boolean waitingInHub;
   Stopwatch hubStopwatch;
   public Stopwatch anarchySwitchStopwatch;
   int requestedAnarchy;
   private static final Pattern balancePattern = Pattern.compile(AutoBuy.BALANCE_NUMBER_REGEX);
   private static final String HISTORY_OPTION = "История";
   private static final String NO_THORNS_OPTION = "Броня без шипов";
   private static final String NO_KNOCKBACK_OPTION = "Мечи без отдачи";
   private static final String MODULE_NAME = "AutoBuy";
   private static final String MODULE_DESCRIPTION = "Автопокупка ресурсов с аукциона";
   private static final String CATEGORY_LABEL = "Категория";
   private static final String DEFAULT_CATEGORY = "Дефолт";
   private static final String DEFAULT_CATEGORY_OPTION = "Дефолт";
   private static final String REAL_ITEMS_CATEGORY = "Настоящие вещи";
   private static final String NETHER_CATEGORY = "Незер";
   private static final String SPHERES_CATEGORY = "Талики/Сферы";
   private static final String MENU_KEY_LABEL = "Меню автобая";
   private static final String AUTOSETUP_LABEL = "AutoSetup";
   private static final String AUTOSETUP_DESCRIPTION = "АФК";
   private static final String AUTOSELL_LABEL = "AutoSell";
   private static final String AUTOSELL_DESCRIPTION = "АФК";
   private static final String AFK_INTERVAL_LABEL = "Раз в минут";
   private static final String DEFAULT_AFK_INTERVAL = "20";
   private static final String AFK_INTERVAL_DESCRIPTION = "АФК";
   private static final String INCOME_SEARCH_ALIAS = "заработок";
   private static final String MONEY_SEARCH_ALIAS = "бабло";
   private static final String AUCTION_SEARCH_ALIAS = "аукцион";
   private static final String AUTOBUY_SEARCH_ALIAS = "автобай";
   private static final String NO_OWNER_STATE_TEXT = "нет данных";
   private static final String BUY_STATE_TEXT = "скупка";
   private static final String SETUP_SWITCH_TEXT = "переход → сетап";
   private static final String SETUP_RUN_TEXT = "сетап";
   private static final String SELL_SWITCH_TEXT = "переход → продажа";
   private static final String SELL_RUN_TEXT = "продажа";
   private static final String BUY_SWITCH_TEXT = "возврат к скупке";
   private static final String TRACE_CHANNEL = "autobuy";
   private static final long STATUS_LOG_INTERVAL_MILLIS = 1000L;
   private static final String NO_SCREEN_TEXT = "нет";
   private static final double REFRESH_PENDING_LOG_THRESHOLD = 2500.0;
   private static final String PERFORMANCE_FORMAT = "перф: тиков=%d всего=%.2fмс/тик (аукцион=%.2f из них учёт=%.2f, история=%.2f)";
   private static final double TICK_NANOS_PER_MILLI = 1000000.0;
   private static final double AUCTION_NANOS_PER_MILLI = 1000000.0;
   private static final double SLOT_NANOS_PER_MILLI = 1000000.0;
   private static final double HISTORY_NANOS_PER_MILLI = 1000000.0;
   private static final String GUARD_MODULE_NAME = "AutoBuy";
   private static final String RECONNECT_DISABLED_TEXT = "Отключил AutoReconnect";
   private static final long AFK_LOG_INTERVAL_MILLIS = 1000L;
   private static final double SOUND_VOLUME_NORMALIZER = 100.0;
   private static final double SOUND_MAX_VOLUME_NORMALIZER = 100.0;
   private static final String NOTIFICATION_ICON_RESOURCE = "/assets/britva/icon.png";
   private static final String MISSING_NOTIFICATION_ICON_TEXT = "[NOTIFY] icon.png не найден в ресурсах";
   private static final String NOTIFICATION_ICON_TEMP_PREFIX = "britva_icon";
   private static final String NOTIFICATION_ICON_TEMP_SUFFIX = ".png";
   private static final String TITLE_QUOTE = "'";
   private static final String TITLE_QUOTE_ESCAPE = "''";
   private static final String BODY_QUOTE = "'";
   private static final String BODY_QUOTE_ESCAPE = "''";
   private static final String ICON_PATH_QUOTE = "'";
   private static final String ICON_PATH_QUOTE_ESCAPE = "''";
   private static final String TEXT_TOAST_TEMPLATE_SCRIPT = "$template = [Windows.UI.Notifications.ToastNotificationManager]::GetTemplateContent([Windows.UI.Notifications.ToastTemplateType]::ToastText02);";
   private static final String NOTIFICATION_THREAD_NAME = "balance-notify";
   private static final String BALANCE_SETTING_SEPARATOR = ",";
   private static final double BALANCE_NOTIFICATION_INTERVAL_MILLIS = 10000.0;
   private static final String BALANCE_NOTIFICATION_TITLE = "Britva";
   private static final String BALANCE_NOTIFICATION_BODY = "Ваш баланс ниже установленного минимума";
   private static final String BALANCE_SOUND_NAME = "balance";
   private static final float BALANCE_SOUND_VOLUME = 80.0F;
   private static final String AUCTION_TITLE_FRAGMENT = "Аукцион";
   private static final String SEARCH_TITLE_FRAGMENT = "Поиск";
   private static final String CONFIRM_TITLE_FRAGMENT = "Подтверждение";
   private static final String SUSPICIOUS_TITLE_FRAGMENT = "Подозрительная";
   private static final String CATEGORY_TITLE_FRAGMENT = "Категория";
   private static final String NETHER_TITLE_FRAGMENT = "Незер";
   private static final long RETURN_CLICK_MIN_MILLIS = 50L;
   private static final String RENT_SLOTS_NAME_FRAGMENT = "Аренда слотов";
   private static final String RETURN_NAME_FRAGMENT = "Вернуться";
   private static final long NAVIGATION_TIMEOUT_MILLIS = 5000L;
   private static final long NAVIGATION_SUPPRESS_MILLIS = 200L;
   private static final double RENT_CLICK_DELAY_MILLIS = 900.0;
   private static final String RENT_CLICK_LOG = "жму аренду слотов";
   private static final String RETURN_CLICK_LOG = "возвращаюсь в общий аукцион";
   private static final long RENT_SUPPRESS_MILLIS = 2000L;
   private static final long CONTAINER_SUPPRESS_MILLIS = 3000L;
   private static final long AUCTION_OPEN_INTERVAL_MILLIS = 2000L;
   private static final String OPEN_NETHER_CATEGORY = "Незер";
   private static final String OPEN_NETHER_COMMAND = "ah search Незер";
   private static final long OPEN_SCREEN_SUPPRESS_MILLIS = 3000L;
   private static final String OPEN_AUCTION_LOG = "открываю аукцион";
   private static final String SELECT_REAL_CATEGORY = "Настоящие вещи";
   private static final String REAL_AUCTION_TITLE = "Аукцион";
   private static final double REAL_CATEGORY_OPEN_DELAY = 900.0;
   private static final String REAL_PACK_CATEGORY_TITLE = "0b1B1C2z2F";
   private static final double REAL_PACK_SELECT_DELAY = 900.0;
   private static final String REAL_CATEGORY_SELECT_TITLE = "Выбор категории";
   private static final double REAL_CATEGORY_SELECT_DELAY = 900.0;
   private static final String NETHER_CATEGORY_SKIP = "Незер";
   private static final String SELECT_SPHERES_CATEGORY = "Талики/Сферы";
   private static final String SPHERES_AUCTION_TITLE = "Аукцион";
   private static final double SPHERES_CATEGORY_OPEN_DELAY = 900.0;
   private static final String SPHERES_PACK_CATEGORY_TITLE = "0b1B1C2z2F";
   private static final double SPHERES_PACK_SELECT_DELAY = 900.0;
   private static final String SPHERES_CATEGORY_SELECT_TITLE = "Выбор категории";
   private static final double SPHERES_CATEGORY_SELECT_DELAY = 900.0;
   private static final String SUSPICIOUS_CONFIRM_TITLE = "Подозрительная";
   private static final String NO_PAGE_NAME_FRAGMENT = "Такой страницы нет..";
   private static final String REFRESH_TIMING_SECTION = "autobuy";
   private static final String REFRESH_JITTER_KEY = "refresh_jitter_pct";
   private static final long DEFAULT_REFRESH_JITTER_PERCENT = 25L;
   private static final long REFRESH_JITTER_NORMALIZER = 100L;
   private static final long REFRESH_JITTER_RANGE_SCALE = 2L;
   private static final long REFRESH_TIMEOUT_MILLIS = 3000L;
   private static final String CAMERA_TIMING_SECTION = "autobuy";
   private static final String CAMERA_DRIFT_KEY = "camera_drift";
   private static final long CAMERA_DRIFT_MIN_INTERVAL_MILLIS = 400L;
   private static final float CAMERA_DRIFT_YAW_RANGE = 1.5F;
   private static final float CAMERA_DRIFT_PITCH_RANGE = 0.8F;
   private static final float MIN_YAW_DRIFT_STEP = -0.1F;
   private static final float MAX_YAW_DRIFT_STEP = 0.1F;
   private static final float MIN_PITCH_DRIFT_STEP = -0.1F;
   private static final float MAX_PITCH_DRIFT_STEP = 0.1F;
   private static final float MIN_CAMERA_PITCH = -89.0F;
   private static final float MAX_CAMERA_PITCH = 89.0F;
   private static final String SUSPICIOUS_TIMING_SECTION = "autobuy";
   private static final String SUSPICIOUS_DELAY_KEY = "suspicious_delay_ms";
   private static final long MIN_SUSPICIOUS_DELAY_MILLIS = 120L;
   private static final long MAX_SUSPICIOUS_DELAY_MILLIS = 300L;
   private static final long PURCHASE_TIMING_OFFSET_MILLIS = 60L;
   private static final long PAGE_LOG_INTERVAL_MILLIS = 2000L;
   private static final String SHULKER_ITEM_KEY = "Шалкер";
   private static final String BAG_ITEM_KEY = "Мешок";
   private static final String ARES_SPHERE_ITEM_KEY = "Сфера Ареса";
   private static final String ATHENA_SPHERE_ITEM_KEY = "Сфера Афины";
   private static final String BEAST_SPHERE_ITEM_KEY = "Сфера Бестии";
   private static final String ERIS_SPHERE_ITEM_KEY = "Сфера Эрида";
   private static final String HYDRA_SPHERE_ITEM_KEY = "Сфера Гидры";
   private static final String ICARUS_SPHERE_ITEM_KEY = "Сфера Икара";
   private static final String SATYR_SPHERE_ITEM_KEY = "Сфера Сатира";
   private static final String TITAN_SPHERE_ITEM_KEY = "Сфера Титана";
   private static final String CHAOS_SPHERE_ITEM_KEY = "Сфера Хаоса";
   private static final String PUNISHER_TALISMAN_ITEM_KEY = "Талисман Карателя";
   private static final String CRUSHER_TALISMAN_ITEM_KEY = "Талисман Крушителя";
   private static final String WHIRLWIND_TALISMAN_ITEM_KEY = "Талисман Вихря";
   private static final String TYRANT_TALISMAN_ITEM_KEY = "Талисман Тирана";
   private static final String DISCORD_TALISMAN_ITEM_KEY = "Талисман Раздора";
   private static final String DEMON_TALISMAN_ITEM_KEY = "Талисман Демона";
   private static final String RAGE_TALISMAN_ITEM_KEY = "Талисман Ярости";
   private static final String DARKNESS_TALISMAN_ITEM_KEY = "Талисман Мрака";
   private static final String CRUSHER_BOOTS_ITEM_KEY = "Ботинки Крушителя";
   private static final String CRUSHER_LEGGINGS_ITEM_KEY = "Штаны Крушителя";
   private static final String CRUSHER_CHESTPLATE_ITEM_KEY = "Нагрудник Крушителя";
   private static final String CRUSHER_HELMET_ITEM_KEY = "Шлем Крушителя";
   private static final String CRUSHER_MACE_ITEM_KEY = "Булава Крушителя";
   private static final String CRUSHER_SWORD_ITEM_KEY = "Меч Крушителя";
   private static final String CRUSHER_TRIDENT_ITEM_KEY = "Трезубец Крушителя";
   private static final String CRUSHER_CROSSBOW_ITEM_KEY = "Арбалет Крушителя";
   private static final String CRUSHER_PICKAXE_ITEM_KEY = "Кирка Крушителя";
   private static final String ASSASSIN_POTION_ITEM_KEY = "Зелье Ассасина";
   private static final String RAGE_POTION_ITEM_KEY = "Зелье гнева";
   private static final String PALADIN_POTION_ITEM_KEY = "Зелье Палладина";
   private static final String SLEEP_POTION_ITEM_KEY = "Снотворное";
   private static final String HOLY_WATER_ITEM_KEY = "Святая вода";
   private static final String NORMAL_MYST_ITEM_KEY = "Обычный мист";
   private static final String RICH_MYST_ITEM_KEY = "Богатый мист";
   private static final String LEGENDARY_MYST_ITEM_KEY = "Легендарный мист";
   private static final String INEVITABLE_SKIN_ITEM_KEY = "Неизбежный скин";
   private static final String DRAGON_SKIN_ITEM_KEY = "Драконий скин";
   private static final String SPHERE_PICKLOCK_ITEM_KEY = "Отмычка к сферам";
   private static final String RESOURCE_PICKLOCK_ITEM_KEY = "Отмычка к ресурсам";
   private static final String PRIVILEGE_CASE_ITEM_KEY = "Ключ от кейса с Привилег";
   private static final String TOKEN_CASE_ITEM_KEY = "Ключ от кейса с Токенами";
   private static final String OMINOUS_KEY_ITEM_KEY = "Зловещий ключ";
   private static final String DAMAGER_BLOCK_ITEM_KEY = "Блок Дамагер";
   private static final String CHUNKER_BLOCK_ITEM_KEY = "Блок Чанкер";
   private static final String DIVINE_TOUCH_ITEM_KEY = "Божье касание";
   private static final String POWER_HIT_ITEM_KEY = "Мощный удар";
   private static final String DRAGON_HEAD_ITEM_KEY = "Голова дракона";
   private static final String PIGLIN_HEAD_ITEM_KEY = "Голова пиглина";
   private static final String SPAWNER_ITEM_KEY = "Рассадник монстров";
   private static final String WITHER_SKULL_ITEM_KEY = "Череп визер-скелета";
   private static final String BEACON_ITEM_KEY = "Маяк";
   private static final String WHITE_TNT_ITEM_KEY = "Таер вайт";
   private static final String BLACK_TNT_ITEM_KEY = "Таер блэк";
   private static final String ENCHANTED_GOLDEN_APPLE_ITEM_KEY = "Зачарованное золотое яб";
   private static final String GOLDEN_APPLE_ITEM_KEY = "Золотое яблоко";
   private static final String SILVER_ITEM_KEY = "Серебро";
   private static final String CURSED_SOUL_ITEM_KEY = "Проклятая душа";
   private static final String TRAP_ITEM_KEY = "Трапка";
   private static final String DIVINE_AURA_ITEM_KEY = "Божья аура";
   private static final String FREEZE_SNOWBALL_ITEM_KEY = "Снежок заморозка";
   private static final String NETHERITE_INGOT_ITEM_KEY = "Незеритовый слиток";
   private static final String NETHERITE_SCRAP_ITEM_KEY = "Незеритовый лом";
   private static final String ANCIENT_DEBRIS_ITEM_KEY = "Древние обломки";
   private static final String EMERALD_ORE_ITEM_KEY = "Изумрудная руда";
   private static final String MENDING_BOOK_ITEM_KEY = "Книга починка";
   private static final String ENDERMAN_EGG_ITEM_KEY = "Яйцо призыва эндермена";
   private static final String WARDEN_EGG_ITEM_KEY = "Яйцо призыва хранителя";
   private static final String GUARDIAN_EGG_ITEM_KEY = "Яйцо призыва стража";
   private static final String BREEZE_EGG_ITEM_KEY = "Яйцо призыва вихря";
   private static final String VILLAGER_EGG_ITEM_KEY = "Яйцо призыва крестьянина";
   private static final String ZOMBIE_VILLAGER_EGG_ITEM_KEY = "Яйцо призыва зомби-крестьянина";
   private static final String REGION_ITEM_KEY = "Регион 25x25";
   private static final String AIRDROP_ITEM_KEY = "АирДроп";
   private static final String UNDEAD_ALTAR_ITEM_KEY = "Алтарь Нежити";
   private static final String FLIGHT_MODIFIER_ITEM_KEY = "Модификатор полёта";
   private static final String MENDING_MODIFIER_ITEM_KEY = "Модификатор починки";
   private static final String UNBREAKABLE_ELYTRA_ITEM_KEY = "Нерушимые элитры";
   private static final String GOLD_BLOCK_ITEM_KEY = "Золотой блок";
   private static final String NETHERITE_SWORD_ITEM_KEY = "Незеритовый меч";
   private static final String PROTECTION4_BOOTS_ITEM_KEY = "Ботинки защита 4,починка";
   private static final String PROTECTION4_LEGGINGS_ITEM_KEY = "Поножи защита 4,починка";
   private static final String PROTECTION4_CHESTPLATE_ITEM_KEY = "Нагрудник защита 4,починка";
   private static final String PROTECTION4_HELMET_ITEM_KEY = "Шлем защита 4,починка";
   private static final String PROTECTION5_BOOTS_ITEM_KEY = "Ботинки защита 5,починка";
   private static final String PROTECTION5_LEGGINGS_ITEM_KEY = "Поножи защита 5,починка";
   private static final String PROTECTION5_CHESTPLATE_ITEM_KEY = "Нагрудник защита 5,починка";
   private static final String PROTECTION5_HELMET_ITEM_KEY = "Шлем защита 5,починка";
   private static final String LOT_PRICE_NAME_FRAGMENT = "$ Цена:";
   private static final String FULL_ANARCHY_MESSAGE_PREFIX = "Вы были кикнуты при подключении к серверу Anarchy";
   private static final String FULL_ANARCHY_MESSAGE_SUFFIX = ": Сервер заполнен!";
   private static final String ANARCHY_MESSAGE_REGEX = "Anarchy(\\d+)";
   private static final String UNAVAILABLE_SERVER_MESSAGE = "Сервер на который Вы пытаетесь подключиться в данный момент недоступен!";
   private static final String FULL_INVENTORY_MESSAGE_PREFIX = "[✘] ошибка! у вас полный инвентарь";
   private static final String FULL_INVENTORY_WARNING = "У тебя нету места в инвентаре";
   private static final String FULL_INVENTORY_STOP_PREFIX = "[☃] Инвентарь полон!";
   private static final String HUB_COMMAND = "hub";
   private static final String FULL_INVENTORY_STOP_WARNING = "Инвентарь полный, выключаю функцию";
   private static final String FULL_INVENTORY_TELEGRAM_TEXT = "Привет, выключил автобай, у тебя полный инвентарь и не включен автоселл";
   private static final long MIN_AFK_INTERVAL_MINUTES = 5L;
   private static final long CLAMPED_MIN_AFK_INTERVAL_MINUTES = 5L;
   private static final long MAX_AFK_INTERVAL_MINUTES = 60L;
   private static final long CLAMPED_MAX_AFK_INTERVAL_MINUTES = 60L;
   private static final long MILLIS_PER_MINUTE = 60000L;
   private static final String SELL_SWITCH_LOG = "AFK: переход на анархию, жду 10 сек перед AutoSell";
   private static final String SETUP_SWITCH_LOG = "AFK: переход на анархию, жду 10 сек перед AutoSetup";
   private static final double SETUP_SWITCH_DELAY_MILLIS = 12000.0;
   private static final String SETUP_STARTED_LOG = "AFK: запущен AutoSetup";
   private static final double SETUP_TIMEOUT_MILLIS = 180000.0;
   private static final String SETUP_TIMEOUT_LOG = "AFK: AutoSetup остановлен (таймаут 3 минуты)";
   private static final String SETUP_FINISHED_LOG = "AFK: AutoSetup завершён";
   private static final double SELL_SWITCH_DELAY_MILLIS = 12000.0;
   private static final String SELL_STARTED_LOG = "AFK: запущен AutoSell";
   private static final double SELL_TIMEOUT_MILLIS = 300000.0;
   private static final String SELL_TIMEOUT_LOG = "AFK: AutoSell остановлен (5 минут вышло)";
   private static final String SELL_THEN_SETUP_SWITCH_LOG = "AFK: переход на анархию, жду 10 сек перед AutoSetup";
   private static final String BUY_RESUMED_LOG = "AFK: AutoBuy возобновлён";
   private static final double ANARCHY_SWITCH_INTERVAL_MILLIS = 30000.0;
   private static final long CLOSE_NAVIGATION_TIMEOUT_MILLIS = 5000L;
   private static final String OWNER_GRANTED_WARNING = "\n\nФункция может банится, ИСПОЛЬЗУЙТЕ НА СВОЙ СТРАХ И РИСК\n";
   private static final String ANARCHY_OBJECTIVE_FRAGMENT = "Анархия-";
   private static final String ANARCHY_OBJECTIVE_SEPARATOR = "Анархия-";
   private static final double HUB_RECONNECT_DELAY_MILLIS = 3500.0;
   private static final long POST_ANARCHY_OPEN_DELAY_MILLIS = 500L;
   private static final String BALANCE_SPENT_LOG_PREFIX = "потрачено ";
   private static final String BALANCE_RECEIVED_LOG_PREFIX = "получено ";
   private static final String HIDDEN_SCORE_OWNER_PREFIX = "#";
   private static final String BALANCE_SCORE_FRAGMENT = "Монет: ";
   private static final String BALANCE_SCORE_SEPARATOR = ",";
   private static final String PROTECTION5_HELMET_PRICE_KEY = "Шлем защита 5,починка";
   private static final String PROTECTION5_CHESTPLATE_PRICE_KEY = "Нагрудник защита 5,починка";
   private static final String PROTECTION5_LEGGINGS_PRICE_KEY = "Поножи защита 5,починка";
   private static final String PROTECTION5_BOOTS_PRICE_KEY = "Ботинки защита 5,починка";
   private static final String PROTECTION4_HELMET_PRICE_KEY = "Шлем защита 4,починка";
   private static final String PROTECTION4_CHESTPLATE_PRICE_KEY = "Нагрудник защита 4,починка";
   private static final String PROTECTION4_LEGGINGS_PRICE_KEY = "Поножи защита 4,починка";
   private static final String PROTECTION4_BOOTS_PRICE_KEY = "Ботинки защита 4,починка";
   private static final String NETHERITE_SWORD_PRICE_KEY = "Незеритовый меч";
   private static final String GOLD_BLOCK_PRICE_KEY = "Золотой блок";
   private static final String UNBREAKABLE_ELYTRA_PRICE_KEY = "Нерушимые элитры";
   private static final String MENDING_MODIFIER_PRICE_KEY = "Модификатор починки";
   private static final String FLIGHT_MODIFIER_PRICE_KEY = "Модификатор полёта";
   private static final String UNDEAD_ALTAR_PRICE_KEY = "Алтарь Нежити";
   private static final String AIRDROP_PRICE_KEY = "АирДроп";
   private static final String REGION_PRICE_KEY = "Регион 25x25";
   private static final String ZOMBIE_VILLAGER_EGG_PRICE_KEY = "Яйцо призыва зомби-крестьянина";
   private static final String VILLAGER_EGG_PRICE_KEY = "Яйцо призыва крестьянина";
   private static final String BREEZE_EGG_PRICE_KEY = "Яйцо призыва вихря";
   private static final String GUARDIAN_EGG_PRICE_KEY = "Яйцо призыва стража";
   private static final String WARDEN_EGG_PRICE_KEY = "Яйцо призыва хранителя";
   private static final String ENDERMAN_EGG_PRICE_KEY = "Яйцо призыва эндермена";
   private static final String MENDING_BOOK_PRICE_KEY = "Книга починка";
   private static final String EMERALD_ORE_PRICE_KEY = "Изумрудная руда";
   private static final String ANCIENT_DEBRIS_PRICE_KEY = "Древние обломки";
   private static final String NETHERITE_SCRAP_PRICE_KEY = "Незеритовый лом";
   private static final String NETHERITE_INGOT_PRICE_KEY = "Незеритовый слиток";
   private static final String FREEZE_SNOWBALL_PRICE_KEY = "Снежок заморозка";
   private static final String DIVINE_AURA_PRICE_KEY = "Божья аура";
   private static final String TRAP_PRICE_KEY = "Трапка";
   private static final String CURSED_SOUL_PRICE_KEY = "Проклятая душа";
   private static final String SILVER_PRICE_KEY = "Серебро";
   private static final String GOLDEN_APPLE_PRICE_KEY = "Золотое яблоко";
   private static final String ENCHANTED_GOLDEN_APPLE_PRICE_KEY = "Зачарованное золотое яб";
   private static final String BLACK_TNT_PRICE_KEY = "Таер блэк";
   private static final String WHITE_TNT_PRICE_KEY = "Таер вайт";
   private static final String BEACON_PRICE_KEY = "Маяк";
   private static final String WITHER_SKULL_PRICE_KEY = "Череп визер-скелета";
   private static final String SPAWNER_PRICE_KEY = "Рассадник монстров";
   private static final String PIGLIN_HEAD_PRICE_KEY = "Голова пиглина";
   private static final String DRAGON_HEAD_PRICE_KEY = "Голова дракона";
   private static final String POWER_HIT_PRICE_KEY = "Мощный удар";
   private static final String DIVINE_TOUCH_PRICE_KEY = "Божье касание";
   private static final String CHUNKER_BLOCK_PRICE_KEY = "Блок Чанкер";
   private static final String DAMAGER_BLOCK_PRICE_KEY = "Блок Дамагер";
   private static final String OMINOUS_KEY_PRICE_KEY = "Зловещий ключ";
   private static final String TOKEN_CASE_PRICE_KEY = "Ключ от кейса с Токенами";
   private static final String PRIVILEGE_CASE_PRICE_KEY = "Ключ от кейса с Привилег";
   private static final String RESOURCE_PICKLOCK_PRICE_KEY = "Отмычка к ресурсам";
   private static final String SPHERE_PICKLOCK_PRICE_KEY = "Отмычка к сферам";
   private static final String DRAGON_SKIN_PRICE_KEY = "Драконий скин";
   private static final String INEVITABLE_SKIN_PRICE_KEY = "Неизбежный скин";
   private static final String LEGENDARY_MYST_PRICE_KEY = "Легендарный мист";
   private static final String RICH_MYST_PRICE_KEY = "Богатый мист";
   private static final String NORMAL_MYST_PRICE_KEY = "Обычный мист";
   private static final String HOLY_WATER_PRICE_KEY = "Святая вода";
   private static final String SLEEP_POTION_PRICE_KEY = "Снотворное";
   private static final String PALADIN_POTION_PRICE_KEY = "Зелье Палладина";
   private static final String RAGE_POTION_PRICE_KEY = "Зелье гнева";
   private static final String ASSASSIN_POTION_PRICE_KEY = "Зелье Ассасина";
   private static final String CRUSHER_PICKAXE_PRICE_KEY = "Кирка Крушителя";
   private static final String CRUSHER_CROSSBOW_PRICE_KEY = "Арбалет Крушителя";
   private static final String CRUSHER_TRIDENT_PRICE_KEY = "Трезубец Крушителя";
   private static final String CRUSHER_SWORD_PRICE_KEY = "Меч Крушителя";
   private static final String CRUSHER_MACE_PRICE_KEY = "Булава Крушителя";
   private static final String CRUSHER_HELMET_PRICE_KEY = "Шлем Крушителя";
   private static final String CRUSHER_CHESTPLATE_PRICE_KEY = "Нагрудник Крушителя";
   private static final String CRUSHER_LEGGINGS_PRICE_KEY = "Штаны Крушителя";
   private static final String CRUSHER_BOOTS_PRICE_KEY = "Ботинки Крушителя";
   private static final String DARKNESS_TALISMAN_PRICE_KEY = "Талисман Мрака";
   private static final String RAGE_TALISMAN_PRICE_KEY = "Талисман Ярости";
   private static final String DEMON_TALISMAN_PRICE_KEY = "Талисман Демона";
   private static final String DISCORD_TALISMAN_PRICE_KEY = "Талисман Раздора";
   private static final String TYRANT_TALISMAN_PRICE_KEY = "Талисман Тирана";
   private static final String WHIRLWIND_TALISMAN_PRICE_KEY = "Талисман Вихря";
   private static final String CRUSHER_TALISMAN_PRICE_KEY = "Талисман Крушителя";
   private static final String PUNISHER_TALISMAN_PRICE_KEY = "Талисман Карателя";
   private static final String CHAOS_SPHERE_PRICE_KEY = "Сфера Хаоса";
   private static final String TITAN_SPHERE_PRICE_KEY = "Сфера Титана";
   private static final String SATYR_SPHERE_PRICE_KEY = "Сфера Сатира";
   private static final String ICARUS_SPHERE_PRICE_KEY = "Сфера Икара";
   private static final String HYDRA_SPHERE_PRICE_KEY = "Сфера Гидры";
   private static final String ERIS_SPHERE_PRICE_KEY = "Сфера Эрида";
   private static final String BEAST_SPHERE_PRICE_KEY = "Сфера Бестии";
   private static final String ATHENA_SPHERE_PRICE_KEY = "Сфера Афины";
   private static final String ARES_SPHERE_PRICE_KEY = "Сфера Ареса";
   private static final int BAG_PRICE_LIMIT = 300000000;
   private static final int SHULKER_PRICE_LIMIT = 300000000;
   private static final String TOAST_SHELL = "powershell.exe";
   private static final String TOAST_NO_PROFILE_OPTION = "-NoProfile";
   private static final String TOAST_WINDOW_STYLE_OPTION = "-WindowStyle";
   private static final String TOAST_HIDDEN_STYLE = "Hidden";
   private static final String TOAST_COMMAND_OPTION = "-Command";
   private static final String EXTRA_FUNCTIONS_LABEL = "Доп функции";
   private static final String HISTORY_SETTING_OPTION = "История";
   private static final String NO_KNOCKBACK_SETTING_OPTION = "Мечи без отдачи";
   private static final String NO_THORNS_SETTING_OPTION = "Броня без шипов";
   private static final String EXTRA_FUNCTIONS_DESCRIPTION = "Настройки";
   private static final String BALANCE_NOTIFICATIONS_LABEL = "Уведомление при балансе";
   private static final String BALANCE_NOTIFICATIONS_DESCRIPTION = "Настройки";
   private static final String BALANCE_THRESHOLD_LABEL = "Баланс";
   private static final String DEFAULT_BALANCE_THRESHOLD = "1000000";
   private static final String BALANCE_THRESHOLD_DESCRIPTION = "Настройки";
   private static final String BALANCE_NUMBER_REGEX = "[\\d,]+";

   private static boolean isCurrentSessionOwner() {
      return BotSessionManager.getInstance().isModuleActiveForControlledSession(INSTANCE.get());
   }

   private boolean hasReturnClickDelayElapsed() {
      long nowMillis = System.currentTimeMillis();
      if (this.returnClickStartedMillis == 0L) {
         this.returnClickStartedMillis = nowMillis;
         this.returnClickDelayMillis = RETURN_CLICK_MIN_MILLIS + this.random.nextInt(61);
         return false;
      } else {
         return nowMillis - this.returnClickStartedMillis >= this.returnClickDelayMillis;
      }
   }

   private int chooseClickButton() {
      return sg.RandomizedInventoryClicks.chooseButton();
   }

   public int getOwnerBalance(Object owner) {
      if (owner == this.currentOwner) {
         return this.balance;
      }

      AutoBuy.State state = this.statesByOwner.get(owner);
      return state == null ? 0 : state.balance;
   }

   private void switchAnarchy(int anarchy) {
      if (client.player != null) {
         client.player.connection.sendCommand("an" + anarchy);
         this.requestedAnarchy = anarchy;
         this.anarchySwitchStopwatch.reset();
         this.nextAuctionOpenMillis = System.currentTimeMillis() + POST_ANARCHY_OPEN_DELAY_MILLIS;
      }
   }

   public static boolean isNoThornsEnabled() {
      return extraFunctions.isSelected(NO_THORNS_OPTION);
   }

   @Override
   public void onOwnerGranted() {
      this.bindOwnerState();
      ClientChat.send(OWNER_GRANTED_WARNING);
      this.resetAuctionState();
      this.balanceNotificationCount = 0;
      this.randomizeInitialRefresh();
      this.balanceNotificationStopwatch.reset();
      this.afkIntervalStopwatch.reset();
      this.autoSellStopwatch.reset();
      this.autoSetupStopwatch.reset();
      this.afkSwitchStopwatch.reset();
      this.afkState = AutoBuy.AfkState.IDLE;
   }

   @Override
   protected void onEnabled() {
      if (sg.AutoTradeQuizGate.checkModuleAccess(this)) {
         this.bindOwnerState();
         super.onEnabled();
         this.resetAuctionState();
         this.balanceNotificationCount = 0;
         this.balanceNotificationStopwatch.reset();
         this.afkIntervalStopwatch.reset();
         this.autoSellStopwatch.reset();
         this.autoSetupStopwatch.reset();
         this.afkSwitchStopwatch.reset();
         this.afkState = AutoBuy.AfkState.IDLE;
      }
   }

   public static Stopwatch getPurchaseStopwatch() {
      AutoBuy module = INSTANCE.get();
      module.bindOwnerState();
      return module.purchaseStopwatch;
   }

   private void updateBalance() {
      int balance = readBalance(client.level);
      if (balance >= 0) {
         if (this.balance > 0 && balance != this.balance) {
            int delta = balance - this.balance;
            this.trace(
               (delta < 0 ? BALANCE_SPENT_LOG_PREFIX : BALANCE_RECEIVED_LOG_PREFIX)
                  + Math.abs(delta)
                  + ", баланс "
                  + this.balance
                  + " -> "
                  + balance
            );
         }

         this.balance = balance;
      }
   }

   public int getOwnerAnarchy(Object owner) {
      if (owner == this.currentOwner) {
         return this.anarchy;
      }

      AutoBuy.State state = this.statesByOwner.get(owner);
      return state == null ? 0 : state.anarchy;
   }

   public static boolean isScreenSuppressed() {
      return System.currentTimeMillis() < suppressScreenUntilMillis && isCurrentSessionOwner();
   }

   private void handleSystemMessage(String message) {
      this.bindOwnerState();
      if (sg.AfkTurnController.isAfkRejection(message)) {
         this.afkTurnController.start();
         this.menuClickStopwatch.reset();
      } else {
         if (message.contains(FULL_ANARCHY_MESSAGE_PREFIX) && message.endsWith(FULL_ANARCHY_MESSAGE_SUFFIX)) {
            Matcher matcher = Pattern.compile(ANARCHY_MESSAGE_REGEX).matcher(message);
            if (matcher.find()) {
               int nextAnarchy = sg.AuctionPurchaseRules.nextAnarchy(Integer.parseInt(matcher.group(1)));
               this.switchAnarchy(nextAnarchy);
               this.menuClickStopwatch.reset();
               this.needsCategorySelection = true;
            }
         }

         if (message.startsWith(UNAVAILABLE_SERVER_MESSAGE)) {
            int nextAnarchy = sg.AuctionPurchaseRules.nextAnarchy(this.requestedAnarchy);
            this.switchAnarchy(nextAnarchy);
            this.requestedAnarchy = nextAnarchy;
            this.menuClickStopwatch.reset();
            this.needsCategorySelection = true;
         }

         if (message.toLowerCase().startsWith(FULL_INVENTORY_MESSAGE_PREFIX)) {
            ClientChat.send(FULL_INVENTORY_WARNING);
            BotSessionManager.getInstance().revokeCurrentModule(this);
         }

         if (message.startsWith(FULL_INVENTORY_STOP_PREFIX) && !this.autoSell.getValue()) {
            BotSessionManager.getInstance().revokeCurrentModule(this);
            client.player.connection.sendCommand(HUB_COMMAND);
            ClientChat.send(FULL_INVENTORY_STOP_WARNING);
            boolean telegramConfigured = sg.DisabledTelegramSender.botToken != null
               && !sg.DisabledTelegramSender.botToken.isEmpty()
               && sg.DisabledTelegramSender.clientId != null
               && !sg.DisabledTelegramSender.clientId.isEmpty();
            if (telegramConfigured) {
               sg.DisabledTelegramSender.onFullInventoryNotification(FULL_INVENTORY_TELEGRAM_TEXT);
            }
         }
      }
   }

   private static String extractNotificationIcon() {
      if (notificationIconPath != null) {
         return notificationIconPath;
      }

      try {
         InputStream resourceStream = AutoBuy.class.getResourceAsStream(NOTIFICATION_ICON_RESOURCE);
         if (resourceStream == null) {
            ClientChat.send(MISSING_NOTIFICATION_ICON_TEXT);
            return null;
         }

         File tempFile = File.createTempFile(NOTIFICATION_ICON_TEMP_PREFIX, NOTIFICATION_ICON_TEMP_SUFFIX);
         tempFile.deleteOnExit();

         try (
            resourceStream;
            FileOutputStream outputStream = new FileOutputStream(tempFile);
         ) {
            byte[] buffer = new byte[4096];

            int bytesRead;
            while ((bytesRead = resourceStream.read(buffer)) != -1) {
               outputStream.write(buffer, 0, bytesRead);
            }
         }

         notificationIconPath = tempFile.getAbsolutePath();
         return notificationIconPath;
      } catch (Throwable extractionFailure) {
         ClientChat.send("[NOTIFY] ошибка распаковки иконки: " + extractionFailure.getMessage());
         return null;
      }
   }

   public static void stopSound() {
      try {
         if (clip != null) {
            if (soundLoopListener != null) {
               clip.removeLineListener(soundLoopListener);
               soundLoopListener = null;
            }

            clip.stop();
            clip.close();
            clip = null;
         }
      } catch (Exception ignoredSoundCloseFailure) {
      }
   }

   private boolean isRentButton(ItemStack stack, boolean packAccepted) {
      return packAccepted
         ? stack.getItem() == Items.PAPER && stack.getHoverName().getString().contains(RENT_SLOTS_NAME_FRAGMENT)
         : stack.getItem() == Items.CRAFTING_TABLE;
   }

   public static boolean excludeKnockbackSwords() {
      return extraFunctions.isSelected(NO_KNOCKBACK_OPTION);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.bindOwnerState();
      if (sg.FunTimeModuleGuard.check(this, GUARD_MODULE_NAME)) {
         long tickStartNanos = System.nanoTime();

         try {
            this.tickAutomation();
         } finally {
            this.totalTickNanos = this.totalTickNanos + (System.nanoTime() - tickStartNanos);
            this.profiledTicks++;
         }
      }
   }

   private void removeOtherPlayers() {
      if (client.level != null && client.player != null) {
         try {
            if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(XrayBaritone.INSTANCE.get())) {
               return;
            }
         } catch (Throwable ignoredOwnerLookupFailure) {
         }

         new ArrayList<>(client.level.players()).forEach(player -> {
            if (player != client.player) {
               try {
                  player.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
               } catch (Throwable ignoredPlayerRemovalFailure) {
               }
            }
         });
      }
   }

   private void updateHubReconnect() {
      boolean inHub = BossHealthOverlay.isHub;
      if (inHub) {
         if (!this.waitingInHub) {
            this.waitingInHub = true;
            this.hubStopwatch.reset();
         }

         if (this.hubStopwatch.hasElapsedAtLeast(HUB_RECONNECT_DELAY_MILLIS)) {
            if (BossHealthOverlay.isHub) {
               int nextAnarchy = sg.AuctionPurchaseRules.nextAnarchy(this.anarchy);
               this.anarchy = nextAnarchy;
               this.switchAnarchy(this.anarchy);
            }

            this.waitingInHub = false;
         }
      } else if (this.waitingInHub) {
         this.waitingInHub = false;
      }
   }

   private void updateBalanceNotifications() {
      if (BossHealthOverlay.isHub) {
         this.belowBalanceThreshold = false;
         this.balanceNotificationCount = 0;
         stopBalanceSound();
      } else {
         int threshold;
         try {
            threshold = Integer.parseInt(balanceThreshold.getValue().replace(BALANCE_SETTING_SEPARATOR, "").trim());
         } catch (Exception invalidThreshold) {
            return;
         }

         boolean belowThreshold = this.balance < threshold;
         if (belowThreshold) {
            if (!this.belowBalanceThreshold) {
               this.belowBalanceThreshold = true;
               this.balanceNotificationCount = 0;
               this.balanceNotificationStopwatch.reset();
            }

            if (this.balanceNotificationStopwatch.hasElapsedAtLeast(BALANCE_NOTIFICATION_INTERVAL_MILLIS)) {
               if (balanceNotifications.getValue()) {
                  this.balanceNotificationCount++;
                  if (this.balanceNotificationCount <= 3) {
                     showDesktopNotification(BALANCE_NOTIFICATION_TITLE, BALANCE_NOTIFICATION_BODY);
                  } else {
                     playSound(BALANCE_SOUND_NAME, BALANCE_SOUND_VOLUME, false);
                  }
               }

               this.balanceNotificationStopwatch.reset();
            }
         } else {
            this.belowBalanceThreshold = false;
            this.balanceNotificationCount = 0;
            stopBalanceSound();
         }
      }
   }

   private void saveOwnerState(AutoBuy.State state) {
      state.balance = this.balance;
      state.anarchy = this.anarchy;
      state.requestedAnarchy = this.requestedAnarchy;
      state.balanceNotificationCount = this.balanceNotificationCount;
      state.needsCategorySelection = this.needsCategorySelection;
      state.waitingInHub = this.waitingInHub;
      state.belowBalanceThreshold = this.belowBalanceThreshold;
      state.afkState = this.afkState;
      state.refreshStopwatch = this.refreshStopwatch;
      state.purchaseStopwatch = this.purchaseStopwatch;
      state.anarchySwitchStopwatch = this.anarchySwitchStopwatch;
      state.hubStopwatch = this.hubStopwatch;
      state.menuClickStopwatch = this.menuClickStopwatch;
      state.balanceNotificationStopwatch = this.balanceNotificationStopwatch;
      state.afkIntervalStopwatch = this.afkIntervalStopwatch;
      state.autoSellStopwatch = this.autoSellStopwatch;
      state.autoSetupStopwatch = this.autoSetupStopwatch;
      state.afkSwitchStopwatch = this.afkSwitchStopwatch;
      state.afkTurnController = this.afkTurnController;
      state.lastStatusLogMillis = this.lastStatusLogMillis;
      state.refreshDelayMillis = this.refreshDelayMillis;
      state.purchaseTimingAdjusted = this.purchaseTimingAdjusted;
      state.lastRefreshMillis = this.lastRefreshMillis;
      state.navigationStage = this.navigationStage;
      state.navigationStartedMillis = this.navigationStartedMillis;
      state.nextAuctionOpenMillis = this.nextAuctionOpenMillis;
      state.returnClickStartedMillis = this.returnClickStartedMillis;
      state.returnClickDelayMillis = this.returnClickDelayMillis;
      state.navigationContainerId = this.navigationContainerId;
      state.totalTickNanos = this.totalTickNanos;
      state.profiledTicks = this.profiledTicks;
      state.historyTickNanos = this.historyTickNanos;
      state.auctionTickNanos = this.auctionTickNanos;
      state.maintenanceTicks = this.maintenanceTicks;
      state.historySlotNanos = this.historySlotNanos;
   }

   private void updateAnarchy() {
      if (!BossHealthOverlay.isHub && client.level != null) {
         Scoreboard scoreboard = client.level.getScoreboard();

         for (Objective objective : scoreboard.getObjectives()) {
            String objectiveName = objective.getDisplayName().getString();
            if (objectiveName.contains(ANARCHY_OBJECTIVE_FRAGMENT)) {
               try {
                  int anarchy = Integer.parseInt(objectiveName.split(ANARCHY_OBJECTIVE_SEPARATOR)[1]);
                  if (anarchy != this.anarchy) {
                     this.anarchy = anarchy;
                  }
               } catch (NumberFormatException ignoredAnarchyParseFailure) {
               }
               break;
            }
         }
      }
   }

   private boolean updateAuctionNavigation() {
      if (this.navigationStage == 0) {
         return false;
      }

      if (System.currentTimeMillis() - this.navigationStartedMillis > NAVIGATION_TIMEOUT_MILLIS) {
         this.navigationStage = 0;
         this.returnClickStartedMillis = 0L;
         this.navigationContainerId = -1;
         return false;
      }

      this.suppressScreen(NAVIGATION_SUPPRESS_MILLIS);
      if (client.player != null && client.player.containerMenu instanceof ChestMenu menu) {
         boolean packAccepted = sg.SessionResourcePackState.isAccepted();
         int slot = this.navigationStage == 1 ? 53 : (packAccepted ? 8 : 4);
         ItemStack stack = menu.getContainer().getItem(slot);
         boolean validButton = this.navigationStage == 1 ? this.isRentButton(stack, packAccepted) : this.isReturnButton(stack, packAccepted);
         if (!validButton) {
            return true;
         }

         this.navigationContainerId = menu.containerId;
         if (this.navigationStage == 1 ? this.menuClickStopwatch.hasElapsed(RENT_CLICK_DELAY_MILLIS, true) : this.hasReturnClickDelayElapsed()) {
            client.gameMode.handleInventoryMouseClick(menu.containerId, slot, 0, ClickType.PICKUP, client.player);
            this.trace(this.navigationStage == 1 ? RENT_CLICK_LOG : RETURN_CLICK_LOG);
            this.suppressContainer(menu.containerId);
            if (this.navigationStage == 1) {
               this.suppressScreen(RENT_SUPPRESS_MILLIS);
            } else {
               suppressScreenUntilMillis = 0L;
            }

            this.navigationStage = this.navigationStage == 1 ? 2 : 0;
            this.navigationStartedMillis = System.currentTimeMillis();
            this.returnClickStartedMillis = 0L;
            this.menuClickStopwatch.reset();
         }

         return true;
      } else {
         return true;
      }
   }

   private boolean isReturnButton(ItemStack stack, boolean packAccepted) {
      return packAccepted
         ? stack.getItem() == Items.PAPER && stack.getHoverName().getString().contains(RETURN_NAME_FRAGMENT)
         : stack.getItem() == Items.SPECTRAL_ARROW;
   }

   private boolean hasRefreshDelayElapsed() {
      if (this.refreshDelayMillis <= 0L) {
         this.refreshDelayMillis = this.chooseRefreshDelay();
      }

      if (!this.refreshStopwatch.hasElapsed(this.refreshDelayMillis, true)) {
         return false;
      }

      this.refreshDelayMillis = this.chooseRefreshDelay();
      return true;
   }

   private void updateAfkCycle() {
      if (client.player != null) {
         boolean afkEnabled = this.autoSetup.getValue() || this.autoSell.getValue();
         switch (this.afkState) {
            case IDLE:
               if (!afkEnabled) {
                  this.afkIntervalStopwatch.reset();
                  return;
               }

               long intervalMinutes;
               try {
                  intervalMinutes = Long.parseLong(this.afkIntervalMinutes.getValue().trim());
               } catch (Exception parseFailure) {
                  return;
               }

               if (intervalMinutes < MIN_AFK_INTERVAL_MINUTES) {
                  intervalMinutes = CLAMPED_MIN_AFK_INTERVAL_MINUTES;
               }

               if (intervalMinutes > MAX_AFK_INTERVAL_MINUTES) {
                  intervalMinutes = CLAMPED_MAX_AFK_INTERVAL_MINUTES;
               }

               if (this.afkIntervalStopwatch.hasElapsedAtLeast(intervalMinutes * MILLIS_PER_MINUTE)) {
                  if (this.autoSell.getValue()) {
                     this.switchToNextAnarchy();
                     this.afkSwitchStopwatch.reset();
                     this.afkState = AutoBuy.AfkState.SELL_SWITCH;
                     ClientChat.send(SELL_SWITCH_LOG);
                  } else if (this.autoSetup.getValue()) {
                     this.switchToNextAnarchy();
                     this.afkSwitchStopwatch.reset();
                     this.afkState = AutoBuy.AfkState.SETUP_SWITCH;
                     ClientChat.send(SETUP_SWITCH_LOG);
                  }
               }
               break;
            case SETUP_SWITCH:
               if (this.afkSwitchStopwatch.hasElapsedAtLeast(SETUP_SWITCH_DELAY_MILLIS)) {
                  this.setModuleEnabledForSession(AutoSetup.INSTANCE.get(), true);
                  this.autoSetupStopwatch.reset();
                  ClientChat.send(SETUP_STARTED_LOG);
                  this.afkState = AutoBuy.AfkState.SETUP_RUN;
               }
               break;
            case SETUP_RUN:
               boolean setupFinished = !this.isModuleEnabledForSession(AutoSetup.INSTANCE.get());
               boolean setupTimedOut = this.autoSetupStopwatch.hasElapsedAtLeast(SETUP_TIMEOUT_MILLIS);
               if (setupFinished || setupTimedOut) {
                  if (setupTimedOut && this.isModuleEnabledForSession(AutoSetup.INSTANCE.get())) {
                     this.setModuleEnabledForSession(AutoSetup.INSTANCE.get(), false);
                     ClientChat.send(SETUP_TIMEOUT_LOG);
                  } else {
                     ClientChat.send(SETUP_FINISHED_LOG);
                  }

                  this.switchToNextAnarchy();
                  this.afkIntervalStopwatch.reset();
                  this.afkState = AutoBuy.AfkState.BUY_SWITCH;
               }
               break;
            case SELL_SWITCH:
               if (this.afkSwitchStopwatch.hasElapsedAtLeast(SELL_SWITCH_DELAY_MILLIS)) {
                  this.setModuleEnabledForSession(AutoSell.instance.get(), true);
                  this.autoSellStopwatch.reset();
                  ClientChat.send(SELL_STARTED_LOG);
                  this.afkState = AutoBuy.AfkState.SELL_RUN;
               }
               break;
            case SELL_RUN:
               if (this.autoSellStopwatch.hasElapsedAtLeast(SELL_TIMEOUT_MILLIS) || !this.isModuleEnabledForSession(AutoSell.instance.get())) {
                  if (this.isModuleEnabledForSession(AutoSell.instance.get())) {
                     this.setModuleEnabledForSession(AutoSell.instance.get(), false);
                     ClientChat.send(SELL_TIMEOUT_LOG);
                  }

                  if (this.autoSetup.getValue()) {
                     this.switchToNextAnarchy();
                     this.afkSwitchStopwatch.reset();
                     this.afkState = AutoBuy.AfkState.SETUP_SWITCH;
                     ClientChat.send(SELL_THEN_SETUP_SWITCH_LOG);
                  } else {
                     this.switchToNextAnarchy();
                     this.afkIntervalStopwatch.reset();
                     this.afkState = AutoBuy.AfkState.BUY_SWITCH;
                  }
               }
               break;
            case BUY_SWITCH:
               this.afkState = AutoBuy.AfkState.IDLE;
               ClientChat.send(BUY_RESUMED_LOG);
         }
      }
   }

   private void switchToNextAnarchy() {
      this.anarchy = sg.AuctionPurchaseRules.nextAnarchy(this.anarchy);
      this.trace("перехожу на анархию " + this.anarchy);
      this.switchAnarchy(this.anarchy);
      this.requestedAnarchy = this.anarchy;
      this.menuClickStopwatch.reset();
      this.needsCategorySelection = true;
   }

   private static void stopBalanceSound() {
      stopSound();
   }

   private long chooseRefreshDelay() {
      long baseDelay = AutoBuyGui.refreshDelaySetting.getAsInt();
      if (baseDelay <= 0L) {
         return baseDelay;
      }

      long jitterPercent = sg.AutomationTimingConfig.getInstance().longValue(REFRESH_TIMING_SECTION, REFRESH_JITTER_KEY, DEFAULT_REFRESH_JITTER_PERCENT);
      if (jitterPercent <= 0L) {
         return baseDelay;
      }

      long jitterRange = Math.max(1L, baseDelay * jitterPercent / REFRESH_JITTER_NORMALIZER);
      return baseDelay - jitterRange + this.random.nextInt((int)(jitterRange * REFRESH_JITTER_RANGE_SCALE + 1L));
   }

   private void closeNavigationMenu() {
      if (this.navigationStage != 0 && this.navigationContainerId >= 0) {
         if (System.currentTimeMillis() - this.navigationStartedMillis <= CLOSE_NAVIGATION_TIMEOUT_MILLIS) {
            try {
               if (client.player == null || client.player.containerMenu == null) {
                  return;
               }

               if (client.player.containerMenu.containerId != this.navigationContainerId) {
                  return;
               }

               client.player.closeContainer();
               if (!BotSessionManager.getInstance().isContextSwapped()) {
                  suppressScreenUntilMillis = 0L;
                  suppressContainerUntilMillis = 0L;
               }
            } catch (Throwable ignoredCloseFailure) {
            }
         }
      }
   }

   private boolean hasRefreshTimedOut() {
      long timeoutMillis = REFRESH_TIMEOUT_MILLIS;
      if (timeoutMillis <= 0L) {
         return false;
      } else {
         long nowMillis = System.currentTimeMillis();
         if (this.lastRefreshMillis == 0L) {
            this.lastRefreshMillis = nowMillis;
            return false;
         } else {
            return nowMillis - this.lastRefreshMillis >= timeoutMillis;
         }
      }
   }

   private void suppressScreen(long durationMillis) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         suppressScreenUntilMillis = System.currentTimeMillis() + durationMillis;
      }
   }

   private void updateAuction() {
      boolean auctionScreen = this.isAuctionScreen();
      if (client.screen == null) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis >= this.nextAuctionOpenMillis && client.player != null && !BossHealthOverlay.isHub) {
            this.nextAuctionOpenMillis = nowMillis + AUCTION_OPEN_INTERVAL_MILLIS;
            if (this.category.isSelected(OPEN_NETHER_CATEGORY)) {
               client.player.connection.sendCommand(OPEN_NETHER_COMMAND);
            } else {
               client.player.connection.sendCommand("ah " + BotSessionManager.getInstance().getCurrentAccountName());
               this.navigationStage = 1;
               this.navigationStartedMillis = nowMillis;
               this.suppressScreen(OPEN_SCREEN_SUPPRESS_MILLIS);
            }

            this.trace(OPEN_AUCTION_LOG);
            this.refreshStopwatch.reset();
         }
      } else if (!this.updateAuctionNavigation()) {
         if (this.category.isSelected(SELECT_REAL_CATEGORY)) {
            if (this.needsCategorySelection) {
               String realTitle = client.screen.getTitle().getString();
               if (Objects.requireNonNull(client.player).containerMenu instanceof ChestMenu realMenu) {
                  boolean realPackAccepted = sg.SessionResourcePackState.isAccepted();
                  if (realTitle.contains(REAL_AUCTION_TITLE) && this.menuClickStopwatch.hasElapsed(REAL_CATEGORY_OPEN_DELAY, true)) {
                     client.gameMode.handleInventoryMouseClick(realMenu.containerId, 52, this.chooseClickButton(), ClickType.PICKUP, client.player);
                  }

                  if (realPackAccepted && realTitle.contains(REAL_PACK_CATEGORY_TITLE)) {
                     if (this.menuClickStopwatch.hasElapsed(REAL_PACK_SELECT_DELAY, true)) {
                        client.gameMode.handleInventoryMouseClick(realMenu.containerId, 26, this.chooseClickButton(), ClickType.PICKUP, client.player);
                        this.needsCategorySelection = false;
                     }

                     return;
                  }

                  if (realTitle.contains(REAL_CATEGORY_SELECT_TITLE) && this.menuClickStopwatch.hasElapsed(REAL_CATEGORY_SELECT_DELAY, true)) {
                     client.gameMode.handleInventoryMouseClick(realMenu.containerId, 31, this.chooseClickButton(), ClickType.PICKUP, client.player);
                     this.needsCategorySelection = false;
                  }

                  return;
               }

               return;
            }
         } else if (!this.category.isSelected(NETHER_CATEGORY_SKIP) && this.category.isSelected(SELECT_SPHERES_CATEGORY) && this.needsCategorySelection) {
            String spheresTitle = client.screen.getTitle().getString();
            if (Objects.requireNonNull(client.player).containerMenu instanceof ChestMenu spheresMenu) {
               boolean spheresPackAccepted = sg.SessionResourcePackState.isAccepted();
               if (spheresTitle.contains(SPHERES_AUCTION_TITLE) && this.menuClickStopwatch.hasElapsed(SPHERES_CATEGORY_OPEN_DELAY, true)) {
                  client.gameMode.handleInventoryMouseClick(spheresMenu.containerId, 52, this.chooseClickButton(), ClickType.PICKUP, client.player);
               }

               if (spheresPackAccepted && spheresTitle.contains(SPHERES_PACK_CATEGORY_TITLE)) {
                  if (this.menuClickStopwatch.hasElapsed(SPHERES_PACK_SELECT_DELAY, true)) {
                     client.gameMode.handleInventoryMouseClick(spheresMenu.containerId, 16, this.chooseClickButton(), ClickType.PICKUP, client.player);
                     this.needsCategorySelection = false;
                  }

                  return;
               }

               if (spheresTitle.contains(SPHERES_CATEGORY_SELECT_TITLE) && this.menuClickStopwatch.hasElapsed(SPHERES_CATEGORY_SELECT_DELAY, true)) {
                  client.gameMode.handleInventoryMouseClick(spheresMenu.containerId, 30, this.chooseClickButton(), ClickType.PICKUP, client.player);
                  this.needsCategorySelection = false;
               }

               return;
            }

            return;
         }

         if (auctionScreen) {
            this.scanAuctionLots();
         }
      }
   }

   @Override
   public void onOwnerRevoked() {
      this.bindOwnerState();
      super.onOwnerRevoked();
      this.stopAutomation();
   }

   private static void registerItemHandler(Item item, String itemKey, AutoBuy.BuyHandler handler) {
      handlersByItem.computeIfAbsent(item, registeredItemKey -> new ArrayList<>()).add((stack, slot) -> {
         if (!sg.AutoBuyItemSettings.get().isEnabled(itemKey)) {
            disabledHandlers++;
         } else {
            enabledHandlers++;
            handler.handleLot(stack, slot);
         }
      });
   }

   public static void showDesktopNotification(String title, String message) {
      String escapedTitle = (title + " " + getSessionUsername()).replace(TITLE_QUOTE, TITLE_QUOTE_ESCAPE);
      String escapedMessage = message.replace(BODY_QUOTE, BODY_QUOTE_ESCAPE);
      String iconPath = extractNotificationIcon();
      String templateScript;
      if (iconPath != null) {
         String escapedIconPath = iconPath.replace(ICON_PATH_QUOTE, ICON_PATH_QUOTE_ESCAPE);
         templateScript = "$template = [Windows.UI.Notifications.ToastNotificationManager]::GetTemplateContent([Windows.UI.Notifications.ToastTemplateType]::ToastImageAndText02);$imgs = $template.GetElementsByTagName('image');$imgs.Item(0).SetAttribute('src', '"
            + escapedIconPath
            + "') | Out-Null;";
      } else {
         templateScript = TEXT_TOAST_TEMPLATE_SCRIPT;
      }

      String notificationScript = "[Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType = WindowsRuntime] | Out-Null;"
         + templateScript
         + "$texts = $template.GetElementsByTagName('text');$texts.Item(0).AppendChild($template.CreateTextNode('"
         + escapedTitle
         + "')) | Out-Null;$texts.Item(1).AppendChild($template.CreateTextNode('"
         + escapedMessage
         + "')) | Out-Null;$toast = [Windows.UI.Notifications.ToastNotification]::new($template);[Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier('Britva').Show($toast);";

      try {
         new Thread(() -> {
            try {
               ProcessBuilder processBuilder = new ProcessBuilder(TOAST_SHELL, TOAST_NO_PROFILE_OPTION, TOAST_WINDOW_STYLE_OPTION, TOAST_HIDDEN_STYLE, TOAST_COMMAND_OPTION, notificationScript);
               processBuilder.redirectErrorStream(true);
               Process process = processBuilder.start();
               process.waitFor();
            } catch (Throwable notificationFailure) {
               ClientChat.send("[NOTIFY] PS ошибка: " + notificationFailure.getMessage());
            }
         }, NOTIFICATION_THREAD_NAME).start();
      } catch (Throwable threadFailure) {
         ClientChat.send("[NOTIFY] поток не запущен: " + threadFailure.getMessage());
      }
   }

   @Override
   protected void onDisabled() {
      this.bindOwnerState();
      super.onDisabled();
      this.afkIntervalStopwatch.reset();
      this.autoSellStopwatch.reset();
      this.autoSetupStopwatch.reset();
      this.afkSwitchStopwatch.reset();
      this.stopAutomation();
   }

   public void bindOwnerState() {
      Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (owner != this.currentOwner) {
         if (this.currentOwner != null) {
            this.saveOwnerState(this.statesByOwner.computeIfAbsent(this.currentOwner, previousOwnerKey -> new AutoBuy.State()));
         }

         this.restoreOwnerState(this.statesByOwner.computeIfAbsent(owner, nextOwnerKey -> new AutoBuy.State()));
         this.currentOwner = owner;
      }
   }

   private void tickAutomation() {
      this.afkTurnController.tick(client.screen == null);
      sg.IdleCameraMotion.forOwner(this.getName()).update(client.screen != null && !this.afkTurnController.isActive());
      if (BritvaClient.betaAccess) {
         if (AutoReconnect.INSTANCE.get().isEnabled()) {
            ClientChat.send(RECONNECT_DISABLED_TEXT);
            AutoReconnect.INSTANCE.get().setEnabled(false);
         }

         if (isHistoryEnabled()) {
            long historyStartNanos = System.nanoTime();
            sg.AuctionPurchaseTracker.currentTracker().update();
            this.historyTickNanos = this.historyTickNanos + (System.nanoTime() - historyStartNanos);
         }

         this.updateAfkCycle();
         if (this.afkState != AutoBuy.AfkState.IDLE) {
            if (sg.ClientTraceLog.isEnabled()) {
               long nowMillis = System.currentTimeMillis();
               if (nowMillis - this.lastStatusLogMillis >= AFK_LOG_INTERVAL_MILLIS) {
                  this.lastStatusLogMillis = nowMillis;
                  this.trace("пауза: идёт АФК-цикл, стадия " + this.afkState);
               }
            }

            return;
         }

         this.removeOtherPlayers();
         if (client.player != null) {
            if (++this.maintenanceTicks >= 4) {
               this.maintenanceTicks = 0;
               this.updateBalance();
               this.updateAnarchy();
               this.updateHubReconnect();
               this.updateBalanceNotifications();
            }

            this.updateCameraDrift();
            long auctionStartNanos = System.nanoTime();
            this.updateAuction();
            this.auctionTickNanos = this.auctionTickNanos + (System.nanoTime() - auctionStartNanos);
            this.updatePeriodicAnarchySwitch();
            this.logPageStatistics();
            this.logAutomationStatus();
         }
      }
   }

   private static boolean isOwnAuctionTitle(String title) {
      String username = BotSessionManager.getInstance().getCurrentAccountName();
      return username != null
         && username.length() >= 3
         && title.contains("Аукцион: " + username);
   }

   public static String getSessionUsername() {
      return BotSessionManager.getInstance().getCurrentAccountName();
   }

   private void stopAutomation() {
      this.afkTurnController.cancel();
      this.closeNavigationMenu();
      this.navigationStage = 0;
      this.returnClickStartedMillis = 0L;
      this.navigationContainerId = -1;
      if (this.isModuleEnabledForSession(AutoSetup.INSTANCE.get())) {
         this.setModuleEnabledForSession(AutoSetup.INSTANCE.get(), false);
      }

      if (this.isModuleEnabledForSession(AutoSell.instance.get())) {
         this.setModuleEnabledForSession(AutoSell.instance.get(), false);
      }

      this.afkState = AutoBuy.AfkState.IDLE;
   }

   public static boolean isSuppressedContainerScreen(Object screen) {
      return screen instanceof AbstractContainerScreen && isCurrentContainerSuppressed();
   }

   private void sendRefreshClick(int slot, boolean allowWrongSlot) {
      this.lastRefreshMillis = System.currentTimeMillis();
      Int2ObjectMap<ItemStack> changedSlots = new Int2ObjectOpenHashMap<>();
      client.player
         .connection
         .send(
            new ServerboundContainerClickPacket(
               client.player.containerMenu.containerId,
               client.player.containerMenu.getStateId(),
               allowWrongSlot ? this.chooseRefreshSlot(slot) : slot,
               sg.RandomizedInventoryClicks.chooseButton(),
               this.chooseClickType(),
               client.player.containerMenu.getCarried().copy(),
               changedSlots
            )
         );
      this.adjustPurchaseTiming();
   }

   public static boolean isEnabledForOwner(Object owner) {
      return owner instanceof BotSession botSession ? botSession.ownsModule(INSTANCE.get().getName()) : isCurrentSessionOwner();
   }

   private void logPageStatistics() {
      if (!sg.ClientTraceLog.isEnabled()) {
         disabledHandlers = 0;
         enabledHandlers = 0;
         lotsWithHandlers = 0;
         scannedLots = 0;
         unhandledItemNames.clear();
      } else {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - this.lastPageLogMillis >= PAGE_LOG_INTERVAL_MILLIS) {
            this.lastPageLogMillis = nowMillis;
            this.trace(
               "страница: лотов="
                  + scannedLots
                  + " с обработчиком="
                  + lotsWithHandlers
                  + " включённых="
                  + enabledHandlers
                  + " выключенных="
                  + disabledHandlers
                  + " | "
                  + sg.AuctionPurchaseRules.takePermitDiagnostics()
                  + " | "
                  + sg.AuctionPurchaseRules.takePurchaseDiagnostics()
                  + " | деньги="
                  + this.balance
                  + (unhandledItemNames.isEmpty() ? "" : " | без обработчика: " + unhandledItemNames)
            );
            disabledHandlers = 0;
            enabledHandlers = 0;
            lotsWithHandlers = 0;
            scannedLots = 0;
            unhandledItemNames.clear();
         }
      }
   }

   private void suppressContainer(int containerId) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         suppressedContainerId = containerId;
         suppressContainerUntilMillis = System.currentTimeMillis() + CONTAINER_SUPPRESS_MILLIS;
      }
   }

   static {
      registerHandlers();
   }

   public static int readBalance(ClientLevel level) {
      if (level == null) {
         return -1;
      }

      Scoreboard scoreboard = level.getScoreboard();
      Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
      if (objective == null) {
         return -1;
      }

      List<PlayerScoreEntry> scores = new ArrayList<>(scoreboard.listPlayerScores(objective));

      for (int index = scores.size() - 1; index >= 0; index--) {
         PlayerScoreEntry score = scores.get(index);
         if (!score.owner().startsWith(HIDDEN_SCORE_OWNER_PREFIX)) {
            PlayerTeam team = scoreboard.getPlayersTeam(score.owner());
            if (team != null) {
               String text = PlayerTeam.formatNameForTeam(
                     team, Component.literal(score.owner())
                  )
                  .getString();
               if (text.contains(BALANCE_SCORE_FRAGMENT)) {
                  Matcher matcher = balancePattern.matcher(text);
                  if (matcher.find()) {
                     try {
                        return Integer.parseInt(matcher.group().replace(BALANCE_SCORE_SEPARATOR, ""));
                     } catch (NumberFormatException parseFailure) {
                        return -1;
                     }
                  }
               }
            }
         }
      }

      return -1;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (BritvaClient.betaAccess && event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket packet) {
            String message = packet.content().getString();
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.handleSystemMessage(message));
         }
      }
   }

   private boolean isModuleEnabledForSession(Module module) {
      return BotSessionManager.getInstance().isModuleOwnedByCurrentSession(module);
   }

   private int chooseRefreshSlot(int slot) {
      return this.random.nextInt(100) < 5 ? 49 : slot;
   }

   public static int getCurrentBalance() {
      AutoBuy module = INSTANCE.get();
      if (module == null) {
         return 0;
      }

      module.bindOwnerState();
      return module.balance;
   }

   private void setModuleEnabledForSession(Module module, boolean enabled) {
      BotSessionManager.getInstance().setCurrentSessionModuleEnabled(module, enabled);
   }

   private boolean isAuctionScreen() {
      if (client.screen instanceof AbstractContainerScreen<?> screen) {
         String title = screen.getTitle().getString();
         return isOwnAuctionTitle(title)
            ? false
            : title.contains(AUCTION_TITLE_FRAGMENT)
               || title.contains(SEARCH_TITLE_FRAGMENT)
               || title.contains(CONFIRM_TITLE_FRAGMENT)
               || title.contains(SUSPICIOUS_TITLE_FRAGMENT)
               || title.contains(CATEGORY_TITLE_FRAGMENT)
               || title.contains(NETHER_TITLE_FRAGMENT);
      } else {
         return false;
      }
   }

   private void updatePeriodicAnarchySwitch() {
      if (!this.waitingInHub) {
         if (!BossHealthOverlay.isHub && this.anarchySwitchStopwatch.hasElapsed(ANARCHY_SWITCH_INTERVAL_MILLIS, true)) {
            this.switchToNextAnarchy();
         }
      }
   }

   private ClickType chooseClickType() {
      return sg.RandomizedInventoryClicks.chooseClickType();
   }

   private void scanAuctionLots() {
      if (client.player != null) {
         if (client.player.containerMenu instanceof ChestMenu menu) {
            Container container = menu.getContainer();
            if (client.screen instanceof AbstractContainerScreen<?> screen) {
               String title = screen.getTitle().getString();
               if (title.contains(SUSPICIOUS_CONFIRM_TITLE)) {
                  this.confirmSuspiciousPurchase(menu);
                  return;
               }
            }

            sg.AuctionPurchaseRules.clearLoreLineCache();
            sg.AuctionPurchaseTracker history = sg.AuctionPurchaseTracker.currentTracker();
            int slotCount = container.getContainerSize();

            for (int slot = 0; slot < slotCount; slot++) {
               ItemStack stack = container.getItem(slot);
               long slotStartNanos = System.nanoTime();
               history.onAutomatedStack(slot, stack);
               this.historySlotNanos = this.historySlotNanos + (System.nanoTime() - slotStartNanos);
               this.dispatchLot(stack, slot);
            }

            this.refreshAuctionPage(menu);
         }
      }
   }

   @Override
   public String getSessionStatus(Object owner) {
      AutoBuy.AfkState state = owner == this.currentOwner
         ? this.afkState
         : (this.statesByOwner.containsKey(owner) ? this.statesByOwner.get(owner).afkState : null);
      if (state == null) {
         return NO_OWNER_STATE_TEXT;
      }

      return switch (state) {
         case IDLE -> BUY_STATE_TEXT;
         case SETUP_SWITCH -> SETUP_SWITCH_TEXT;
         case SETUP_RUN -> SETUP_RUN_TEXT;
         case SELL_SWITCH -> SELL_SWITCH_TEXT;
         case SELL_RUN -> SELL_RUN_TEXT;
         case BUY_SWITCH -> BUY_SWITCH_TEXT;
      };
   }

   private void refreshAuctionPage(ChestMenu menu) {
      if (client.screen instanceof AbstractContainerScreen) {
         if (this.hasRefreshDelayElapsed() || this.hasRefreshTimedOut()) {
            if (sg.SessionResourcePackState.isAccepted()) {
               boolean missingPage = menu.getContainer().getItem(47).getDisplayName().getString().contains(NO_PAGE_NAME_FRAGMENT);
               this.sendRefreshClick(missingPage ? 51 : 47, false);
            } else {
               boolean emptyNextSlot = menu.getContainer().getItem(48).getItem() == Items.AIR;
               this.sendRefreshClick(emptyNextSlot ? 50 : 48, true);
            }
         }
      }
   }

   private void logAutomationStatus() {
      if (sg.ClientTraceLog.isEnabled()) {
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - this.lastStatusLogMillis >= STATUS_LOG_INTERVAL_MILLIS) {
            this.lastStatusLogMillis = nowMillis;
            String screenTitle = client.screen == null ? NO_SCREEN_TEXT : client.screen.getTitle().getString();
            if (screenTitle.length() > 24) {
               screenTitle = screenTitle.substring(0, 24);
            }

            this.trace(
               "анархия="
                  + this.anarchy
                  + " деньги="
                  + this.balance
                  + " экран="
                  + screenTitle
                  + " аукцион="
                  + this.isAuctionScreen()
                  + " хаб="
                  + BossHealthOverlay.isHub
                  + " афк="
                  + this.afkState
                  + " новаяАнка="
                  + this.needsCategorySelection
                  + " ждуОбновления="
                  + !this.refreshStopwatch.hasElapsedAtLeast(REFRESH_PENDING_LOG_THRESHOLD)
                  + " режим="
                  + this.category.getValue()
            );
            if (this.profiledTicks > 0) {
               this.trace(
                  String.format(Locale.ROOT, PERFORMANCE_FORMAT, this.profiledTicks, this.totalTickNanos / TICK_NANOS_PER_MILLI / this.profiledTicks, this.auctionTickNanos / AUCTION_NANOS_PER_MILLI / this.profiledTicks, this.historySlotNanos / SLOT_NANOS_PER_MILLI / this.profiledTicks, this.historyTickNanos / HISTORY_NANOS_PER_MILLI / this.profiledTicks)
               );
            }

            this.totalTickNanos = 0L;
            this.auctionTickNanos = 0L;
            this.historyTickNanos = 0L;
            this.historySlotNanos = 0L;
            this.profiledTicks = 0;
         }
      }
   }

   private void adjustPurchaseTiming() {
      long elapsedTarget = sg.AuctionPurchaseRules.purchaseDelayMillis() - PURCHASE_TIMING_OFFSET_MILLIS;
      if (elapsedTarget < 0L) {
         elapsedTarget = 0L;
      }

      if (this.purchaseStopwatch.elapsedMillis() <= elapsedTarget) {
         this.purchaseTimingAdjusted = false;
      } else if (!this.purchaseTimingAdjusted) {
         this.purchaseStopwatch.setElapsed(elapsedTarget);
         this.purchaseTimingAdjusted = true;
      }
   }

   private static void registerGenericHandler(String itemKey, AutoBuy.BuyHandler handler) {
      genericHandlers.add((stack, slot) -> {
         if (!sg.AutoBuyItemSettings.get().isEnabled(itemKey)) {
            disabledHandlers++;
         } else {
            enabledHandlers++;
            handler.handleLot(stack, slot);
         }
      });
   }

   public static boolean isCurrentContainerSuppressed() {
      try {
         if (!isCurrentSessionOwner()) {
            return false;
         }

         long nowMillis = System.currentTimeMillis();
         return nowMillis < suppressScreenUntilMillis
            ? true
            : nowMillis < suppressContainerUntilMillis && client.player != null && client.player.containerMenu != null && client.player.containerMenu.containerId == suppressedContainerId;
      } catch (Throwable ignoredSuppressionFailure) {
         return false;
      }
   }

   public AutoBuy() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.category = new ModeSetting(CATEGORY_LABEL, DEFAULT_CATEGORY, DEFAULT_CATEGORY_OPTION, REAL_ITEMS_CATEGORY, NETHER_CATEGORY, SPHERES_CATEGORY);
      this.menuKey = new KeybindSetting(MENU_KEY_LABEL, "", -1);
      this.autoSetup = new BooleanSetting(AUTOSETUP_LABEL, false).withDescription(AUTOSETUP_DESCRIPTION);
      this.autoSell = new BooleanSetting(AUTOSELL_LABEL, false).withDescription(AUTOSELL_DESCRIPTION);
      this.afkIntervalMinutes = new TextSetting(AFK_INTERVAL_LABEL, DEFAULT_AFK_INTERVAL).numbersOnly().visibleWhen(() -> this.autoSetup.getValue() || this.autoSell.getValue()).withDescription(AFK_INTERVAL_DESCRIPTION);
      this.balanceNotificationStopwatch = new Stopwatch();
      this.afkIntervalStopwatch = new Stopwatch();
      this.autoSellStopwatch = new Stopwatch();
      this.autoSetupStopwatch = new Stopwatch();
      this.afkSwitchStopwatch = new Stopwatch();
      this.afkTurnController = new sg.AfkTurnController();
      this.belowBalanceThreshold = false;
      this.balanceNotificationCount = 0;
      this.afkState = AutoBuy.AfkState.IDLE;
      this.statesByOwner = new WeakHashMap<>();
      this.balance = 0;
      this.anarchy = 1;
      this.navigationContainerId = -1;
      this.refreshStopwatch = new Stopwatch();
      this.purchaseStopwatch = new Stopwatch();
      this.random = new Random();
      this.suspiciousContainerId = -1;
      this.menuClickStopwatch = new Stopwatch();
      this.needsCategorySelection = true;
      this.waitingInHub = false;
      this.hubStopwatch = new Stopwatch();
      this.anarchySwitchStopwatch = new Stopwatch();
      this.requestedAnarchy = 0;
      this.setSessionScoped(true);
      this.setBetaOnly(true);
      this.addSettings(this.category, this.menuKey, extraFunctions, balanceNotifications, balanceThreshold, this.autoSetup, this.autoSell, this.afkIntervalMinutes);
      this.addSearchAliases(INCOME_SEARCH_ALIAS, MONEY_SEARCH_ALIAS, AUCTION_SEARCH_ALIAS, AUTOBUY_SEARCH_ALIAS);
   }

   public static boolean isHistoryEnabled() {
      return extraFunctions.isSelected(HISTORY_OPTION);
   }

   public static Stopwatch getRefreshStopwatch() {
      AutoBuy module = INSTANCE.get();
      module.bindOwnerState();
      return module.refreshStopwatch;
   }

   private void dispatchLot(ItemStack stack, int slot) {
      if (stack != null) {
         if (stack.getItem() != Items.AIR) {
            if (!stack.getDisplayName().getString().contains(LOT_PRICE_NAME_FRAGMENT)) {
               scannedLots++;
               int genericIndex = 0;

               for (int genericCount = genericHandlers.size(); genericIndex < genericCount; genericIndex++) {
                  genericHandlers.get(genericIndex).handleLot(stack, slot);
               }

               List<AutoBuy.BuyHandler> handlers = handlersByItem.get(stack.getItem());
               if (handlers != null) {
                  lotsWithHandlers++;
                  int handlerIndex = 0;

                  for (int handlerCount = handlers.size();
                     handlerIndex < handlerCount;
                     handlerIndex++
                  ) {
                     handlers.get(handlerIndex).handleLot(stack, slot);
                  }
               } else if (sg.ClientTraceLog.isEnabled() && unhandledItemNames.size() < 8) {
                  unhandledItemNames.add(stack.getHoverName().getString());
               }
            }
         }
      }
   }

   private void confirmSuspiciousPurchase(ChestMenu menu) {
      if (client.gameMode != null) {
         if (menu.containerId != this.suspiciousContainerId) {
            this.suspiciousContainerId = menu.containerId;
            this.suspiciousStartedMillis = System.currentTimeMillis();
         } else if (this.suspiciousStartedMillis != 0L) {
            long delayMillis = sg.AutomationTimingConfig.getInstance().rangeValue(SUSPICIOUS_TIMING_SECTION, SUSPICIOUS_DELAY_KEY, MIN_SUSPICIOUS_DELAY_MILLIS, MAX_SUSPICIOUS_DELAY_MILLIS);
            if (System.currentTimeMillis() - this.suspiciousStartedMillis >= delayMillis) {
               this.suspiciousStartedMillis = 0L;
               client.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, client.player);
            }
         }
      }
   }

   private void trace(String message) {
      sg.ClientTraceLog.log(TRACE_CHANNEL, getSessionUsername() + ": " + message);
   }

   private void randomizeInitialRefresh() {
      long baseDelay = AutoBuyGui.refreshDelaySetting.getAsInt();
      if (baseDelay > 0L) {
         this.refreshStopwatch.setElapsed(-this.random.nextInt((int)Math.max(1L, baseDelay)));
      }
   }

   private void updateCameraDrift() {
      if (client.player != null && client.screen != null) {
         sg.AutomationTimingConfig timing = sg.AutomationTimingConfig.getInstance();
         if (timing.longValue(CAMERA_TIMING_SECTION, CAMERA_DRIFT_KEY, 1L) > 0L) {
            long nowMillis = System.currentTimeMillis();
            if (nowMillis >= this.nextCameraDriftMillis) {
               this.nextCameraDriftMillis = nowMillis + CAMERA_DRIFT_MIN_INTERVAL_MILLIS + this.random.nextInt(1200);
               this.remainingYawDrift = (this.random.nextFloat() * 2.0F - 1.0F) * CAMERA_DRIFT_YAW_RANGE;
               this.remainingPitchDrift = (this.random.nextFloat() * 2.0F - 1.0F) * CAMERA_DRIFT_PITCH_RANGE;
            }

            float yawStep = Math.max(MIN_YAW_DRIFT_STEP, Math.min(MAX_YAW_DRIFT_STEP, this.remainingYawDrift));
            float pitchStep = Math.max(MIN_PITCH_DRIFT_STEP, Math.min(MAX_PITCH_DRIFT_STEP, this.remainingPitchDrift));
            this.remainingYawDrift -= yawStep;
            this.remainingPitchDrift -= pitchStep;
            client.player.setYRot(client.player.getYRot() + yawStep);
            client.player.setXRot(Mth.clamp(client.player.getXRot() + pitchStep, MIN_CAMERA_PITCH, MAX_CAMERA_PITCH));
         }
      }
   }

   public void resetAuctionState() {
      this.anarchySwitchStopwatch.reset();
      this.needsCategorySelection = true;
      this.navigationStage = 0;
      this.returnClickStartedMillis = 0L;
      this.navigationContainerId = -1;
      this.hubStopwatch.reset();
      this.waitingInHub = false;
      client.options.pauseOnLostFocus = false;
      this.updateAnarchy();
   }

   private void restoreOwnerState(AutoBuy.State state) {
      this.balance = state.balance;
      this.anarchy = state.anarchy;
      this.requestedAnarchy = state.requestedAnarchy;
      this.balanceNotificationCount = state.balanceNotificationCount;
      this.needsCategorySelection = state.needsCategorySelection;
      this.waitingInHub = state.waitingInHub;
      this.belowBalanceThreshold = state.belowBalanceThreshold;
      this.afkState = state.afkState;
      this.refreshStopwatch = state.refreshStopwatch;
      this.purchaseStopwatch = state.purchaseStopwatch;
      this.anarchySwitchStopwatch = state.anarchySwitchStopwatch;
      this.hubStopwatch = state.hubStopwatch;
      this.menuClickStopwatch = state.menuClickStopwatch;
      this.balanceNotificationStopwatch = state.balanceNotificationStopwatch;
      this.afkIntervalStopwatch = state.afkIntervalStopwatch;
      this.autoSellStopwatch = state.autoSellStopwatch;
      this.autoSetupStopwatch = state.autoSetupStopwatch;
      this.afkSwitchStopwatch = state.afkSwitchStopwatch;
      this.afkTurnController = state.afkTurnController;
      this.lastStatusLogMillis = state.lastStatusLogMillis;
      this.refreshDelayMillis = state.refreshDelayMillis;
      this.purchaseTimingAdjusted = state.purchaseTimingAdjusted;
      this.lastRefreshMillis = state.lastRefreshMillis;
      this.navigationStage = state.navigationStage;
      this.navigationStartedMillis = state.navigationStartedMillis;
      this.nextAuctionOpenMillis = state.nextAuctionOpenMillis;
      this.returnClickStartedMillis = state.returnClickStartedMillis;
      this.returnClickDelayMillis = state.returnClickDelayMillis;
      this.navigationContainerId = state.navigationContainerId;
      this.totalTickNanos = state.totalTickNanos;
      this.profiledTicks = state.profiledTicks;
      this.historyTickNanos = state.historyTickNanos;
      this.auctionTickNanos = state.auctionTickNanos;
      this.maintenanceTicks = state.maintenanceTicks;
      this.historySlotNanos = state.historySlotNanos;
   }

   private static void registerHandlers() {
      registerGenericHandler(SHULKER_ITEM_KEY, (stack, slot) -> sg.AuctionPurchaseRules.tryBuyValuableShulkerBox(stack, slot, SHULKER_PRICE_LIMIT));
      registerGenericHandler(BAG_ITEM_KEY, (stack, slot) -> sg.AuctionPurchaseRules.tryBuyValuableBundle(stack, slot, BAG_PRICE_LIMIT));
      registerItemHandler(
         Items.PLAYER_HEAD,
         ARES_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyAresOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(ARES_SPHERE_PRICE_KEY))
      );
      registerGenericHandler(
         ATHENA_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyAthenaOrb(
            stack, slot, sg.AutoBuyItemSettings.getPrice(ATHENA_SPHERE_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         BEAST_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyBeastOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(BEAST_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         ERIS_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyErisOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(ERIS_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         HYDRA_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyHydraOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(HYDRA_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         ICARUS_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyIcarusOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(ICARUS_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         SATYR_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuySatyrOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(SATYR_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         TITAN_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyTitanOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(TITAN_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.PLAYER_HEAD,
         CHAOS_SPHERE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyChaosOrb(stack, slot, sg.AutoBuyItemSettings.getPrice(CHAOS_SPHERE_PRICE_KEY))
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         PUNISHER_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyPunisherTalisman(stack, slot, sg.AutoBuyItemSettings.getPrice(PUNISHER_TALISMAN_PRICE_KEY))
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         CRUSHER_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherTalisman(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_TALISMAN_PRICE_KEY))
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         WHIRLWIND_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyWhirlwindTalisman(stack, slot, sg.AutoBuyItemSettings.getPrice(WHIRLWIND_TALISMAN_PRICE_KEY))
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         TYRANT_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyTyrantTalisman(stack, slot, sg.AutoBuyItemSettings.getPrice(TYRANT_TALISMAN_PRICE_KEY))
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         DISCORD_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDiscordTalisman(
            stack, slot, sg.AutoBuyItemSettings.getPrice(DISCORD_TALISMAN_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         DEMON_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDemonTalisman(stack, slot, sg.AutoBuyItemSettings.getPrice(DEMON_TALISMAN_PRICE_KEY))
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         RAGE_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyRageTalisman(
            stack, slot, sg.AutoBuyItemSettings.getPrice(RAGE_TALISMAN_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.TOTEM_OF_UNDYING,
         DARKNESS_TALISMAN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDarknessTalisman(stack, slot, sg.AutoBuyItemSettings.getPrice(DARKNESS_TALISMAN_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_BOOTS,
         CRUSHER_BOOTS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherBoots(
            stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_BOOTS_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.NETHERITE_LEGGINGS,
         CRUSHER_LEGGINGS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherLeggings(
            stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_LEGGINGS_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.NETHERITE_CHESTPLATE,
         CRUSHER_CHESTPLATE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherChestplate(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_CHESTPLATE_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_HELMET,
         CRUSHER_HELMET_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherHelmet(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_HELMET_PRICE_KEY))
      );
      registerItemHandler(
         Items.MACE,
         CRUSHER_MACE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherMace(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_MACE_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_SWORD,
         CRUSHER_SWORD_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherSword(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_SWORD_PRICE_KEY))
      );
      registerItemHandler(
         Items.TRIDENT,
         CRUSHER_TRIDENT_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherTrident(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_TRIDENT_PRICE_KEY))
      );
      registerItemHandler(
         Items.CROSSBOW,
         CRUSHER_CROSSBOW_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherCrossbow(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_CROSSBOW_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_PICKAXE,
         CRUSHER_PICKAXE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCrusherPickaxe(stack, slot, sg.AutoBuyItemSettings.getPrice(CRUSHER_PICKAXE_PRICE_KEY))
      );
      registerItemHandler(
         Items.SPLASH_POTION,
         ASSASSIN_POTION_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyAssassinPotion(stack, slot, sg.AutoBuyItemSettings.getPrice(ASSASSIN_POTION_PRICE_KEY))
      );
      registerItemHandler(
         Items.SPLASH_POTION,
         RAGE_POTION_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyRagePotion(stack, slot, sg.AutoBuyItemSettings.getPrice(RAGE_POTION_PRICE_KEY))
      );
      registerItemHandler(
         Items.SPLASH_POTION,
         PALADIN_POTION_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyPaladinPotion(
            stack, slot, sg.AutoBuyItemSettings.getPrice(PALADIN_POTION_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.SPLASH_POTION,
         SLEEP_POTION_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuySleepPotion(stack, slot, sg.AutoBuyItemSettings.getPrice(SLEEP_POTION_PRICE_KEY))
      );
      registerItemHandler(
         Items.SPLASH_POTION,
         HOLY_WATER_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyHolyWaterPotion(stack, slot, sg.AutoBuyItemSettings.getPrice(HOLY_WATER_PRICE_KEY))
      );
      registerItemHandler(
         Items.CAMPFIRE,
         NORMAL_MYST_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyOrdinaryMystery(stack, slot, sg.AutoBuyItemSettings.getPrice(NORMAL_MYST_PRICE_KEY))
      );
      registerItemHandler(
         Items.CAMPFIRE,
         RICH_MYST_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyRichMystery(
            stack, slot, sg.AutoBuyItemSettings.getPrice(RICH_MYST_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.SOUL_CAMPFIRE,
         LEGENDARY_MYST_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyLegendaryMystery(stack, slot, sg.AutoBuyItemSettings.getPrice(LEGENDARY_MYST_PRICE_KEY))
      );
      registerItemHandler(
         Items.PAPER,
         INEVITABLE_SKIN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyInevitableSkin(stack, slot, sg.AutoBuyItemSettings.getPrice(INEVITABLE_SKIN_PRICE_KEY))
      );
      registerItemHandler(
         Items.PAPER,
         DRAGON_SKIN_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDragonSkin(stack, slot, sg.AutoBuyItemSettings.getPrice(DRAGON_SKIN_PRICE_KEY))
      );
      registerItemHandler(
         Items.TRIPWIRE_HOOK,
         SPHERE_PICKLOCK_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyOrbLockpick(stack, slot, sg.AutoBuyItemSettings.getPrice(SPHERE_PICKLOCK_PRICE_KEY))
      );
      registerItemHandler(
         Items.TRIPWIRE_HOOK,
         RESOURCE_PICKLOCK_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyResourceLockpick(stack, slot, sg.AutoBuyItemSettings.getPrice(RESOURCE_PICKLOCK_PRICE_KEY))
      );
      registerItemHandler(
         Items.TRIAL_KEY,
         PRIVILEGE_CASE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyPrivilegeCaseKey(stack, slot, sg.AutoBuyItemSettings.getPrice(PRIVILEGE_CASE_PRICE_KEY))
      );
      registerItemHandler(
         Items.TRIAL_KEY,
         TOKEN_CASE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyTokenCaseKey(stack, slot, sg.AutoBuyItemSettings.getPrice(TOKEN_CASE_PRICE_KEY))
      );
      registerItemHandler(
         Items.OMINOUS_TRIAL_KEY,
         OMINOUS_KEY_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyOminousKey(stack, slot, sg.AutoBuyItemSettings.getPrice(OMINOUS_KEY_PRICE_KEY))
      );
      registerItemHandler(
         Items.JIGSAW,
         DAMAGER_BLOCK_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDamagerBlock(stack, slot, sg.AutoBuyItemSettings.getPrice(DAMAGER_BLOCK_PRICE_KEY))
      );
      registerItemHandler(
         Items.STRUCTURE_BLOCK,
         CHUNKER_BLOCK_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyChunkLoaderBlock(stack, slot, sg.AutoBuyItemSettings.getPrice(CHUNKER_BLOCK_PRICE_KEY))
      );
      registerItemHandler(
         Items.GOLDEN_PICKAXE,
         DIVINE_TOUCH_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuySpawnerPickaxe(stack, slot, sg.AutoBuyItemSettings.getPrice(DIVINE_TOUCH_PRICE_KEY))
      );
      registerItemHandler(
         Items.GOLDEN_PICKAXE,
         POWER_HIT_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyBedrockPickaxe(stack, slot, sg.AutoBuyItemSettings.getPrice(POWER_HIT_PRICE_KEY))
      );
      registerItemHandler(
         Items.DRAGON_HEAD,
         DRAGON_HEAD_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDragonHead(stack, slot, sg.AutoBuyItemSettings.getPrice(DRAGON_HEAD_PRICE_KEY))
      );
      registerItemHandler(
         Items.PIGLIN_HEAD,
         PIGLIN_HEAD_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyPiglinHead(stack, slot, sg.AutoBuyItemSettings.getPrice(PIGLIN_HEAD_PRICE_KEY))
      );
      registerItemHandler(
         Items.SPAWNER,
         SPAWNER_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuySpawner(stack, slot, sg.AutoBuyItemSettings.getPrice(SPAWNER_PRICE_KEY))
      );
      registerItemHandler(
         Items.WITHER_SKELETON_SKULL,
         WITHER_SKULL_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyWitherSkeletonSkull(stack, slot, sg.AutoBuyItemSettings.getPrice(WITHER_SKULL_PRICE_KEY))
      );
      registerItemHandler(
         Items.BEACON,
         BEACON_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyBeacon(
            stack, slot, sg.AutoBuyItemSettings.getPrice(BEACON_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.TNT,
         WHITE_TNT_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyWhiteTnt(stack, slot, sg.AutoBuyItemSettings.getPrice(WHITE_TNT_PRICE_KEY))
      );
      registerItemHandler(
         Items.TNT,
         BLACK_TNT_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyBlackTnt(stack, slot, sg.AutoBuyItemSettings.getPrice(BLACK_TNT_PRICE_KEY))
      );
      registerItemHandler(
         Items.ENCHANTED_GOLDEN_APPLE,
         ENCHANTED_GOLDEN_APPLE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyEnchantedGoldenApple(stack, slot, sg.AutoBuyItemSettings.getPrice(ENCHANTED_GOLDEN_APPLE_PRICE_KEY))
      );
      registerItemHandler(
         Items.GOLDEN_APPLE,
         GOLDEN_APPLE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyGoldenApple(stack, slot, sg.AutoBuyItemSettings.getPrice(GOLDEN_APPLE_PRICE_KEY))
      );
      registerItemHandler(
         Items.IRON_NUGGET,
         SILVER_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuySilver(stack, slot, sg.AutoBuyItemSettings.getPrice(SILVER_PRICE_KEY))
      );
      registerItemHandler(
         Items.SOUL_LANTERN,
         CURSED_SOUL_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyCursedSoul(
            stack, slot, sg.AutoBuyItemSettings.getPrice(CURSED_SOUL_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.NETHERITE_SCRAP,
         TRAP_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyTrap(stack, slot, sg.AutoBuyItemSettings.getPrice(TRAP_PRICE_KEY))
      );
      registerItemHandler(
         Items.PHANTOM_MEMBRANE,
         DIVINE_AURA_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyDivineAura(stack, slot, sg.AutoBuyItemSettings.getPrice(DIVINE_AURA_PRICE_KEY))
      );
      registerItemHandler(
         Items.SNOWBALL,
         FREEZE_SNOWBALL_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyFreezeSnowball(stack, slot, sg.AutoBuyItemSettings.getPrice(FREEZE_SNOWBALL_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_INGOT,
         NETHERITE_INGOT_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyNetheriteIngot(stack, slot, sg.AutoBuyItemSettings.getPrice(NETHERITE_INGOT_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_SCRAP,
         NETHERITE_SCRAP_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyNetheriteScrap(stack, slot, sg.AutoBuyItemSettings.getPrice(NETHERITE_SCRAP_PRICE_KEY))
      );
      registerItemHandler(
         Items.ANCIENT_DEBRIS,
         ANCIENT_DEBRIS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyAncientDebris(stack, slot, sg.AutoBuyItemSettings.getPrice(ANCIENT_DEBRIS_PRICE_KEY))
      );
      registerItemHandler(
         Items.EMERALD_ORE,
         EMERALD_ORE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyEmeraldOre(stack, slot, sg.AutoBuyItemSettings.getPrice(EMERALD_ORE_PRICE_KEY))
      );
      registerItemHandler(
         Items.ENCHANTED_BOOK,
         MENDING_BOOK_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyMendingBook(stack, slot, sg.AutoBuyItemSettings.getPrice(MENDING_BOOK_PRICE_KEY))
      );
      registerItemHandler(
         Items.ENDERMAN_SPAWN_EGG,
         ENDERMAN_EGG_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyEndermanEgg(stack, slot, sg.AutoBuyItemSettings.getPrice(ENDERMAN_EGG_PRICE_KEY))
      );
      registerItemHandler(
         Items.WARDEN_SPAWN_EGG,
         WARDEN_EGG_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyWardenEgg(stack, slot, sg.AutoBuyItemSettings.getPrice(WARDEN_EGG_PRICE_KEY))
      );
      registerItemHandler(
         Items.GUARDIAN_SPAWN_EGG,
         GUARDIAN_EGG_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyGuardianEgg(stack, slot, sg.AutoBuyItemSettings.getPrice(GUARDIAN_EGG_PRICE_KEY))
      );
      registerItemHandler(
         Items.BREEZE_SPAWN_EGG,
         BREEZE_EGG_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyBreezeEgg(stack, slot, sg.AutoBuyItemSettings.getPrice(BREEZE_EGG_PRICE_KEY))
      );
      registerItemHandler(
         Items.VILLAGER_SPAWN_EGG,
         VILLAGER_EGG_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyVillagerEgg(stack, slot, sg.AutoBuyItemSettings.getPrice(VILLAGER_EGG_PRICE_KEY))
      );
      registerItemHandler(
         Items.ZOMBIE_VILLAGER_SPAWN_EGG,
         ZOMBIE_VILLAGER_EGG_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyZombieVillagerEgg(stack, slot, sg.AutoBuyItemSettings.getPrice(ZOMBIE_VILLAGER_EGG_PRICE_KEY))
      );
      registerItemHandler(
         Items.CHAIN_COMMAND_BLOCK,
         REGION_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyRegionBlock(
            stack, slot, sg.AutoBuyItemSettings.getPrice(REGION_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.REDSTONE_TORCH,
         AIRDROP_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyAirdrop(stack, slot, sg.AutoBuyItemSettings.getPrice(AIRDROP_PRICE_KEY))
      );
      registerItemHandler(
         Items.END_PORTAL_FRAME,
         UNDEAD_ALTAR_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyUndeadAltar(stack, slot, sg.AutoBuyItemSettings.getPrice(UNDEAD_ALTAR_PRICE_KEY))
      );
      registerItemHandler(
         Items.FEATHER,
         FLIGHT_MODIFIER_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyFlightModifier(stack, slot, sg.AutoBuyItemSettings.getPrice(FLIGHT_MODIFIER_PRICE_KEY))
      );
      registerItemHandler(
         Items.AMETHYST_SHARD,
         MENDING_MODIFIER_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyRepairModifier(stack, slot, sg.AutoBuyItemSettings.getPrice(MENDING_MODIFIER_PRICE_KEY))
      );
      registerItemHandler(
         Items.ELYTRA,
         UNBREAKABLE_ELYTRA_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyUnbreakableElytra(stack, slot, sg.AutoBuyItemSettings.getPrice(UNBREAKABLE_ELYTRA_PRICE_KEY))
      );
      registerItemHandler(
         Items.GOLD_BLOCK,
         GOLD_BLOCK_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyGoldBlock(stack, slot, sg.AutoBuyItemSettings.getPrice(GOLD_BLOCK_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_SWORD,
         NETHERITE_SWORD_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyNetheriteSword(stack, slot, sg.AutoBuyItemSettings.getPrice(NETHERITE_SWORD_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_BOOTS,
         PROTECTION4_BOOTS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFourBoots(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION4_BOOTS_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_LEGGINGS,
         PROTECTION4_LEGGINGS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFourLeggings(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION4_LEGGINGS_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_CHESTPLATE,
         PROTECTION4_CHESTPLATE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFourChestplate(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION4_CHESTPLATE_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_HELMET,
         PROTECTION4_HELMET_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFourHelmet(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION4_HELMET_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_BOOTS,
         PROTECTION5_BOOTS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFiveBoots(
            stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION5_BOOTS_PRICE_KEY)
         )
      );
      registerItemHandler(
         Items.NETHERITE_LEGGINGS,
         PROTECTION5_LEGGINGS_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFiveLeggings(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION5_LEGGINGS_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_CHESTPLATE,
         PROTECTION5_CHESTPLATE_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFiveChestplate(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION5_CHESTPLATE_PRICE_KEY))
      );
      registerItemHandler(
         Items.NETHERITE_HELMET,
         PROTECTION5_HELMET_ITEM_KEY,
         (stack, slot) -> sg.AuctionPurchaseRules.tryBuyProtectionFiveHelmet(stack, slot, sg.AutoBuyItemSettings.getPrice(PROTECTION5_HELMET_PRICE_KEY))
      );
   }

   public static void playSound(String soundName, float volumePercent, boolean loop) {
      stopSound();

      try {
         clip = AudioSystem.getClip();
         String resourcePath = "/assets/britva/sound/" + soundName + ".wav";
         InputStream resourceStream = AutoBuy.class.getResourceAsStream(resourcePath);
         if (resourceStream == null) {
            System.out.println("Sound not found: " + resourcePath);
            return;
         }

         BufferedInputStream bufferedStream = new BufferedInputStream(resourceStream);
         AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedStream);
         clip.open(audioStream);
         clip.start();
         FloatControl gainControl = (FloatControl)clip.getControl(Type.MASTER_GAIN);
         float minGain = gainControl.getMinimum();
         float maxGain = gainControl.getMaximum();
         float gain = (float)(
            minGain * (1.0 - volumePercent / SOUND_VOLUME_NORMALIZER) + maxGain * (volumePercent / SOUND_MAX_VOLUME_NORMALIZER)
         );
         gainControl.setValue(gain);
         if (loop) {
            soundLoopListener = lineEvent -> {
               if (lineEvent.getType() == javax.sound.sampled.LineEvent.Type.STOP && soundLoopEnabled) {
                  clip.setFramePosition(0);
                  clip.start();
               }
            };
            clip.addLineListener(soundLoopListener);
         }
      } catch (Exception soundFailure) {
         soundFailure.printStackTrace();
      }
   }

   private enum AfkState {
      IDLE,
      SETUP_SWITCH,
      SETUP_RUN,
      SELL_SWITCH,
      SELL_RUN,
      BUY_SWITCH;
   }

   @FunctionalInterface
   private interface BuyHandler {
      void handleLot(ItemStack stack, int slot);
   }

   private static final class State {
      int balance;
      int anarchy = 1;
      int requestedAnarchy;
      int balanceNotificationCount;
      long lastStatusLogMillis;
      long totalTickNanos;
      int profiledTicks;
      long historyTickNanos;
      long historySlotNanos;
      int maintenanceTicks;
      long auctionTickNanos;
      boolean needsCategorySelection = true;
      boolean waitingInHub;
      boolean belowBalanceThreshold;
      AutoBuy.AfkState afkState = AutoBuy.AfkState.IDLE;
      Stopwatch refreshStopwatch = new Stopwatch();
      Stopwatch purchaseStopwatch = new Stopwatch();
      Stopwatch anarchySwitchStopwatch = new Stopwatch();
      Stopwatch hubStopwatch = new Stopwatch();
      Stopwatch menuClickStopwatch = new Stopwatch();
      Stopwatch balanceNotificationStopwatch = new Stopwatch();
      Stopwatch afkIntervalStopwatch = new Stopwatch();
      Stopwatch autoSellStopwatch = new Stopwatch();
      Stopwatch autoSetupStopwatch = new Stopwatch();
      Stopwatch afkSwitchStopwatch = new Stopwatch();
      sg.AfkTurnController afkTurnController = new sg.AfkTurnController();
      long refreshDelayMillis;
      long lastRefreshMillis;
      boolean purchaseTimingAdjusted;
      int navigationStage;
      long navigationStartedMillis;
      long returnClickStartedMillis;
      long returnClickDelayMillis;
      int navigationContainerId = -1;
      long nextAuctionOpenMillis;
   }
}
