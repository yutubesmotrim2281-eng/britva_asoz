package britva.client.module.impl.player;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.movement.AntiAFK;
import britva.client.setting.SliderSetting;
import britva.client.util.time.Stopwatch;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.FunTimeModuleGuard;
import sg.RandomizedInventoryClicks;
import sg.AutomationTimingConfig;
import sg.AutoBuyItemSettings;
import sg.AutoBuyConfig;
import sg.AutoTradeQuizGate;
import sg.AuctionPurchaseRules;
import sg.AfkTurnController;
import sg.SessionResourcePackState;
import sg.AuctionItemNames;

public class AutoSetup extends Module {
   static Minecraft minecraft = Minecraft.getInstance();
   public static SliderSetting discountPercent = new SliderSetting(AutoSetup.DISCOUNT_LABEL, AutoSetup.DEFAULT_DISCOUNT_PERCENT, 1.0F, AutoSetup.MAX_DISCOUNT_PERCENT, 1.0F);
   public static sg.LazyValue<AutoSetup> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoSetup.class));
   private List<Entry<String, Boolean>> itemsToScan = new ArrayList<>(sg.AuctionItemNames.UNIT_PRICED_ITEMS.entrySet());
   public static int itemIndex = 0;
   public static long stageStartedAt = 0L;
   public static AutoSetup.Stage stage = AutoSetup.Stage.SEARCH;
   public static boolean afkTurnActive = false;
   public static float afkTargetYaw;
   public static float afkTargetPitch;
   private static float afkStartYaw;
   private static float afkStartPitch;
   private static long afkTurnStartedAt;
   private static long afkTurnDurationMillis = AutoSetup.DEFAULT_AFK_TURN_DURATION_MILLIS;
   private float шС;
   boolean antiAfkInitialized;
   private static final Map<Object, AutoSetup.State> sessionStates = new WeakHashMap<>();
   private static Object sessionKey;
   private sg.AfkTurnController afkTurnController;
   static Stopwatch afkTurnTimer = new Stopwatch();
   private static final String[] crusherArmorNames = new String[]{AutoSetup.CRUSHER_HELMET_NAME, AutoSetup.CRUSHER_CHESTPLATE_NAME, AutoSetup.CRUSHER_LEGGINGS_NAME, AutoSetup.CRUSHER_BOOTS_NAME};
   Random random;
   private long searchDelayMillis;
   private long pageLoadDelayMillis;
   private long timeoutJitterAnchor;
   private long timeoutJitterMillis;
   private static int anarchyNumber = 1;
   private int itemsSinceAnarchySwitch;
   private int itemsPerAnarchySwitch;
   private Stopwatch anarchyWaitTimer;
   private boolean waitingForAnarchy;
   private long anarchyWaitMillis;
   int afkCycleJitterMillis;
   public static int lastDiscountPercent = -1;
   AntiAFK antiAFK;
   private boolean armorScanActive;
   private boolean armorScanCompleted;
   private boolean armorSearchSent;
   private int armorPagesScanned;
   private long armorActionAt;
   private long pageViewDeadline;
   private int emptySearchAttempts;
   private int scanPageLimit;
   private long pauseUntilMonotonicMillis;
   private long nextBreakMonotonicMillis;
   private int actionsSinceThoughtPause;
   private int thoughtPauseEvery;
   private static final Map<String, Object[]> itemClaims = new HashMap<>();
   private static final double doubleValue2 = 1.1;
   private static final String[] enchantedArmorNames = new String[]{AutoSetup.ENCHANTED_HELMET_NAME, AutoSetup.ENCHANTED_CHESTPLATE_NAME, AutoSetup.ENCHANTED_LEGGINGS_NAME, AutoSetup.ENCHANTED_BOOTS_NAME};
   private List<List<Long>> protection4Prices;
   private List<List<Long>> protection5Prices;
   private boolean groupScanActive;
   private AutoSetup.ScanGroup scanGroup;
   private String groupSearchName;
   private List<String> groupItemNames;
   private boolean groupSearchSent;
   private int groupPagesScanned;
   private int groupPageLimit;
   private long groupActionAt;
   private Map<String, List<Long>> groupPrices;
   private Set<String> completedGroups;
   private long lastPageFingerprint;
   private int unchangedPageCount;
   private static final int intValue9 = 6;
   private int extraPagesRemaining;
   private long minimumTotalPrice;
   private double minimumUnitPrice;
   private boolean swordScanActive;
   private boolean swordScanCompleted;
   private boolean swordSearchSent;
   private int swordPagesScanned;
   private long swordActionAt;
   private List<Long> swordPrices;
   private static final String 西衣 = "Незеритовый меч";
   private static final String MODULE_NAME = "AutoSetup";
   private static final String DESCRIPTION = "Автоматически настраивает цены на предметы в автобае";
   private static final float чщ4 = 2.5F;
   private static final long DEFAULT_SEARCH_DELAY_MILLIS = 780L;
   private static final long DEFAULT_PAGE_LOAD_DELAY_MILLIS = 2080L;
   private static final long DEFAULT_ANARCHY_WAIT_MILLIS = 11080L;
   private static final long INITIAL_MINIMUM_TOTAL_PRICE = Long.MAX_VALUE;
   private static final double INITIAL_MINIMUM_UNIT_PRICE = Double.MAX_VALUE;
   private static final String ALIAS_AUTO_SETUP_RUSSIAN = "автосетап";
   private static final String ALIAS_AUTO_PARSE = "autoparse";
   private static final String ALIAS_AUTO_PARSE_RUSSIAN = "автопарс";
   private static final String ALIAS_AUTO_BUY_RUSSIAN = "автобай";
   private static final float EXAMPLE_ITEM_PRICE = 1000000.0F;
   private static final double DISCOUNT_PERCENT_SCALE = 100.0;
   private static final String BAN_RISK_MESSAGE = "\n\nФункция может банится, ИСПОЛЬЗУЙТЕ НА СВОЙ СТРАХ И РИСК\n";
   private static final String MISSING_KEYBIND_MESSAGE = "Поставьте бинд на AutoSetup";
   private static final double AFK_YAW_RANDOM_RANGE = 120.0;
   private static final double AFK_YAW_RANDOM_OFFSET = 60.0;
   private static final double AFK_PITCH_RANDOM_RANGE = 60.0;
   private static final double AFK_PITCH_RANDOM_OFFSET = 30.0;
   private static final long AFK_TURN_BASE_DURATION_MILLIS = 600L;
   private static final double AFK_TURN_DURATION_JITTER_MILLIS = 500.0;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;
   private static final float YAW_WRAP_PERIOD = 360.0F;
   private static final float YAW_POSITIVE_WRAP_THRESHOLD = 180.0F;
   private static final float YAW_POSITIVE_WRAP_PERIOD = 360.0F;
   private static final float YAW_NEGATIVE_WRAP_THRESHOLD = -180.0F;
   private static final float YAW_NEGATIVE_WRAP_PERIOD = 360.0F;
   private static final String START_PAUSE_SECTION = "autosetup";
   private static final String START_PAUSE_KEY = "start_phase_sec";
   private static final long MAX_START_PAUSE_SECONDS = 5L;
   private static final long MILLIS_PER_SECOND_START_PAUSE = 1000L;
   private static final String START_PAUSE_TRACE_SECTION = "autosetup";
   private static final long MILLIS_PER_SECOND_START_PAUSE_TRACE = 1000L;
   private static final String ACTION_EXTRA_SECTION = "autosetup";
   private static final String ACTION_EXTRA_KEY = "action_extra";
   private static final long DEFAULT_ACTION_EXTRA_MILLIS = 1000L;
   private static final String ACTION_DELAY_SECTION = "autosetup";
   private static final String ACTION_JITTER_SECTION = "autosetup";
   private static final String EXTRA_DELAY_SECTION = "autosetup";
   private static final String EXTRA_DELAY_KEY = "extra";
   private static final long MIN_EXTRA_DELAY_MILLIS = 10L;
   private static final long MAX_EXTRA_DELAY_MILLIS = 50L;
   private static final String TIMEOUT_JITTER_SECTION = "autosetup";
   private static final String TIMEOUT_JITTER_KEY = "timeout";
   private static final long DEFAULT_TIMEOUT_JITTER_MILLIS = 250L;
   private static final String SEARCH_RETRIES_SECTION = "autosetup";
   private static final String SEARCH_RETRIES_KEY = "search_retries";
   private static final long DEFAULT_SEARCH_RETRY_LIMIT = 3L;
   private static final String EMPTY_SEARCH_TRACE_SECTION = "autosetup";
   private static final String PAGE_VIEW_SECTION = "autosetup";
   private static final String PAGE_VIEW_KEY = "page_view_ms";
   private static final long MIN_PAGE_VIEW_MILLIS = 500L;
   private static final long MAX_PAGE_VIEW_MILLIS = 3000L;
   private static final String CLOSE_COOLDOWN_SECTION = "autosetup";
   private static final String CLOSE_COOLDOWN_KEY = "close_cooldown_ms";
   private static final long MIN_CLOSE_COOLDOWN_MILLIS = 500L;
   private static final long MAX_CLOSE_COOLDOWN_MILLIS = 3000L;
   private static final String MIN_SCAN_PAGES_SECTION = "autosetup";
   private static final String MIN_SCAN_PAGES_KEY = "scan_pages_min";
   private static final long DEFAULT_MIN_SCAN_PAGES = 3L;
   private static final String MAX_SCAN_PAGES_SECTION = "autosetup";
   private static final String MAX_SCAN_PAGES_KEY = "scan_pages_max";
   private static final long DEFAULT_MAX_SCAN_PAGES = 6L;
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final String CLAIM_LIFETIME_SECTION = "autosetup";
   private static final String CLAIM_LIFETIME_KEY = "claim_ttl_min";
   private static final long MILLIS_PER_MINUTE_CLAIM_OVERRIDE = 60000L;
   private static final String CLAIM_ANARCHY_RANGE_MODULE = "AutoBuy";
   private static final long MILLIS_PER_MINUTE_CLAIM_ANARCHY = 60000L;
   private static final long CLAIM_LIFETIME_EXTRA_MILLIS = 60000L;
   private static final String SCAN_CYCLE_TRACE_SECTION = "autosetup";
   private static final long MILLIS_PER_MINUTE_CLAIM_TRACE = 60000L;
   private static final String BREAK_INTERVAL_SECTION = "autosetup";
   private static final String BREAK_INTERVAL_KEY = "break_every_min";
   private static final long MIN_BREAK_INTERVAL_MINUTES = 60L;
   private static final long MAX_BREAK_INTERVAL_MINUTES = 100L;
   private static final long MILLIS_PER_MINUTE_BREAK_INTERVAL = 60000L;
   private static final String BREAK_DURATION_SECTION = "autosetup";
   private static final String BREAK_DURATION_KEY = "break_for_min";
   private static final long MIN_BREAK_DURATION_MINUTES = 5L;
   private static final long MAX_BREAK_DURATION_MINUTES = 20L;
   private static final long MILLIS_PER_MINUTE_BREAK_DURATION = 60000L;
   private static final String NEXT_BREAK_INTERVAL_SECTION = "autosetup";
   private static final String NEXT_BREAK_INTERVAL_KEY = "break_every_min";
   private static final long MIN_NEXT_BREAK_INTERVAL_MINUTES = 60L;
   private static final long MAX_NEXT_BREAK_INTERVAL_MINUTES = 100L;
   private static final long MILLIS_PER_MINUTE_NEXT_BREAK_INTERVAL = 60000L;
   private static final String BREAK_TRACE_SECTION = "autosetup";
   private static final long MILLIS_PER_MINUTE_BREAK_TRACE = 60000L;
   private static final String BEGIN_ARMOR_SEARCH_KEY = "search";
   private static final long BEGIN_ARMOR_SEARCH_DELAY_MILLIS = 780L;
   private static final long BEGIN_ARMOR_SEARCH_JITTER_MILLIS = 400L;
   private static final String ARMOR_SEARCH_TEXT = "незеритовая броня";
   private static final String ARMOR_RECOVERY_SECTION = "autosetup";
   private static final String ARMOR_RECOVERY_KEY = "recover_timeout";
   private static final long DEFAULT_ARMOR_RECOVERY_MILLIS = 10000L;
   private static final String RETRY_ARMOR_SEARCH_KEY = "search";
   private static final long RETRY_ARMOR_SEARCH_DELAY_MILLIS = 780L;
   private static final long RETRY_ARMOR_SEARCH_JITTER_MILLIS = 400L;
   private static final String EXCLUDED_ARMOR_NAME_FRAGMENT = "Крушител";
   private static final long INVALID_ARMOR_PRICE = Long.MAX_VALUE;
   private static final String AFTER_ARMOR_SEARCH_KEY = "search";
   private static final long AFTER_ARMOR_SEARCH_DELAY_MILLIS = 780L;
   private static final long AFTER_ARMOR_SEARCH_JITTER_MILLIS = 400L;
   private static final long EMPTY_PRICE_RESULT = -1L;
   private static final long EMPTY_MINIMUM_PRICE = -1L;
   private static final long INVALID_MINIMUM_PRICE = -1L;
   private static final double NEAR_MINIMUM_LIMIT_FACTOR = 1.1;
   private static final double BATCH_DISCOUNT_PERCENT_SCALE = 100.0;
   private static final String BEGIN_SWORD_SEARCH_KEY = "search";
   private static final long BEGIN_SWORD_SEARCH_DELAY_MILLIS = 780L;
   private static final long BEGIN_SWORD_SEARCH_JITTER_MILLIS = 400L;
   private static final String SWORD_SEARCH_TEXT = "Незеритовый меч";
   private static final String SWORD_RECOVERY_SECTION = "autosetup";
   private static final String SWORD_RECOVERY_KEY = "recover_timeout";
   private static final long DEFAULT_SWORD_RECOVERY_MILLIS = 10000L;
   private static final String RETRY_SWORD_SEARCH_KEY = "search";
   private static final long RETRY_SWORD_SEARCH_DELAY_MILLIS = 780L;
   private static final long RETRY_SWORD_SEARCH_JITTER_MILLIS = 400L;
   private static final String EXCLUDED_SWORD_NAME_FRAGMENT = "Крушител";
   private static final long INVALID_SWORD_PRICE = Long.MAX_VALUE;
   private static final String ENABLED_SWORD_ITEM_NAME = "Незеритовый меч";
   private static final String PRICED_SWORD_ITEM_NAME = "Незеритовый меч";
   private static final String AFTER_SWORD_SEARCH_KEY = "search";
   private static final long AFTER_SWORD_SEARCH_DELAY_MILLIS = 780L;
   private static final long AFTER_SWORD_SEARCH_JITTER_MILLIS = 400L;
   private static final String BEGIN_GROUP_SEARCH_KEY = "search";
   private static final long BEGIN_GROUP_SEARCH_DELAY_MILLIS = 780L;
   private static final long BEGIN_GROUP_SEARCH_JITTER_MILLIS = 400L;
   private static final String GROUP_SCAN_TRACE_SECTION = "autosetup";
   private static final String MIN_GROUP_PAGES_SECTION = "autosetup";
   private static final String MIN_GROUP_PAGES_KEY = "group_pages_min";
   private static final long DEFAULT_MIN_GROUP_PAGES = 9L;
   private static final String MAX_GROUP_PAGES_SECTION = "autosetup";
   private static final String MAX_GROUP_PAGES_KEY = "group_pages_max";
   private static final long DEFAULT_MAX_GROUP_PAGES = 15L;
   private static final String GROUP_RECOVERY_SECTION = "autosetup";
   private static final String GROUP_RECOVERY_KEY = "recover_timeout";
   private static final long DEFAULT_GROUP_RECOVERY_MILLIS = 10000L;
   private static final String RETRY_GROUP_SEARCH_KEY = "search";
   private static final long RETRY_GROUP_SEARCH_DELAY_MILLIS = 780L;
   private static final long RETRY_GROUP_SEARCH_JITTER_MILLIS = 400L;
   private static final String GROUP_EXCLUDED_NAME_FRAGMENT = "$ Цена:";
   private static final long INVALID_GROUP_PRICE = Long.MAX_VALUE;
   private static final String VILLAGER_EGG_NAME = "Яйцо призыва крестьянина";
   private static final String ZOMBIE_VILLAGER_EGG_NAME = "Яйцо призыва зомби-крестьянина";
   private static final String FINISH_GROUP_TRACE_SECTION = "autosetup";
   private static final String AFTER_GROUP_SEARCH_KEY = "search";
   private static final long AFTER_GROUP_SEARCH_DELAY_MILLIS = 780L;
   private static final long AFTER_GROUP_SEARCH_JITTER_MILLIS = 400L;
   private static final String PAGE_LOAD_SECTION = "autosetup";
   private static final String PAGE_LOAD_KEY = "page_load";
   private static final long DEFAULT_PAGE_LOAD_MILLIS = 480L;
   private static final String PAGE_LOAD_JITTER_SECTION = "autosetup";
   private static final String PAGE_LOAD_JITTER_KEY = "page_load";
   private static final long DEFAULT_PAGE_LOAD_JITTER_MILLIS = 800L;
   private static final String PAGE_LOAD_EXTRA_SECTION = "autosetup";
   private static final String PAGE_LOAD_EXTRA_KEY = "extra";
   private static final long MIN_PAGE_LOAD_EXTRA_MILLIS = 10L;
   private static final long MAX_PAGE_LOAD_EXTRA_MILLIS = 50L;
   private static final long PAGE_FINGERPRINT_SEED = 1125899906842597L;
   private static final long PAGE_FINGERPRINT_SLOT_FACTOR = 31L;
   private static final long PAGE_FINGERPRINT_NAME_FACTOR = 31L;
   private static final long PAGE_FINGERPRINT_COUNT_FACTOR = 31L;
   private static final long PAGE_FINGERPRINT_PRICE_FACTOR = 31L;
   private static final String SEARCH_CASE_SECTION = "autosetup";
   private static final String LOWERCASE_CHANCE_KEY = "lowercase_pct";
   private static final long DEFAULT_LOWERCASE_CHANCE_PERCENT = 35L;
   private static final double EMPTY_FINISHED_UNIT_PRICE = Double.MAX_VALUE;
   private static final long EMPTY_FINISHED_TOTAL_PRICE = Long.MAX_VALUE;
   private static final double ITEM_DISCOUNT_PERCENT_SCALE = 100.0;
   private static final long RESET_FINISHED_TOTAL_PRICE = Long.MAX_VALUE;
   private static final double RESET_FINISHED_UNIT_PRICE = Double.MAX_VALUE;
   private static final long RESET_SCAN_TOTAL_PRICE = Long.MAX_VALUE;
   private static final double RESET_SCAN_UNIT_PRICE = Double.MAX_VALUE;
   private static final String EXTRA_PAGE_SECTION = "autosetup";
   private static final String EXTRA_PAGE_CHANCE_KEY = "extra_page_pct";
   private static final long DEFAULT_EXTRA_PAGE_CHANCE_PERCENT = 25L;
   private static final String MODULE_GUARD_NAME = "AutoSetup";
   private static final String BUILT_IN_ANTI_AFK_MESSAGE = "АнтиАфк встроен в функцию, не нужно включать";
   private static final String AFK_CYCLE_DELAY_KEY = "cycle";
   private static final long AFK_CYCLE_BASE_DELAY_MILLIS = 20080L;
   private static final long AFK_CYCLE_JITTER_MILLIS = 4000L;
   private static final String SCOREBOARD_ANARCHY_MARKER = "Анархия-";
   private static final String SCOREBOARD_ANARCHY_DELIMITER = "Анархия-";
   private static final String ANARCHY_SWITCH_WAIT_KEY = "anchor_wait";
   private static final long ANARCHY_SWITCH_BASE_WAIT_MILLIS = 11080L;
   private static final long ANARCHY_SWITCH_WAIT_JITTER_MILLIS = 2000L;
   private static final String AFTER_ANARCHY_SEARCH_KEY = "search";
   private static final long AFTER_ANARCHY_SEARCH_DELAY_MILLIS = 780L;
   private static final long AFTER_ANARCHY_SEARCH_JITTER_MILLIS = 400L;
   private static final String SCAN_COMPLETED_MESSAGE = "AutoSetup завершён";
   private static final String UNCONFIGURED_SCRAP_ITEM_NAME = "Незеритовый лом";
   private static final String UNCONFIGURED_SCRAP_MESSAGE = "Автосетап не настроил незеритовый лом, настройте сами";
   private static final String UNCONFIGURED_TRAP_ITEM_NAME = "Трапка";
   private static final String UNCONFIGURED_TRAP_MESSAGE = "Автосетап не настроил трапку, настройте сами";
   private static final String SKIPPED_SCRAP_ITEM_NAME = "Незеритовый лом";
   private static final String SKIPPED_TRAP_ITEM_NAME = "Трапка";
   private static final String CHECK_ARMOR_CLAIM_KEY = "@armor";
   private static final String SET_ARMOR_CLAIM_KEY = "@armor";
   private static final String SWORD_ITEM_NAME = "Незеритовый меч";
   private static final String CHECK_ENABLED_SWORD_NAME = "Незеритовый меч";
   private static final String CHECK_SWORD_CLAIM_KEY = "@sword";
   private static final String SET_SWORD_CLAIM_KEY = "@sword";
   private static final String SINGLE_SEARCH_TRACE_SECTION = "autosetup";
   private static final String SINGLE_SEARCH_DELAY_KEY = "search";
   private static final long SINGLE_SEARCH_DELAY_MILLIS = 780L;
   private static final long SINGLE_SEARCH_JITTER_MILLIS = 400L;
   private static final String SINGLE_RECOVERY_SECTION = "autosetup";
   private static final String SINGLE_RECOVERY_KEY = "recover_timeout";
   private static final long DEFAULT_SINGLE_RECOVERY_MILLIS = 10000L;
   private static final String RETRY_SINGLE_SEARCH_KEY = "search";
   private static final long RETRY_SINGLE_SEARCH_DELAY_MILLIS = 780L;
   private static final long RETRY_SINGLE_SEARCH_JITTER_MILLIS = 400L;
   private static final double INITIAL_PAGE_MINIMUM_TOTAL_PRICE = Double.MAX_VALUE;
   private static final double INITIAL_PAGE_MINIMUM_UNIT_PRICE = Double.MAX_VALUE;
   private static final String SINGLE_EXCLUDED_NAME_FRAGMENT = "$ Цена:";
   private static final long INVALID_SINGLE_PRICE = Long.MAX_VALUE;
   private static final String AFTER_SINGLE_SEARCH_KEY = "search";
   private static final long AFTER_SINGLE_SEARCH_DELAY_MILLIS = 780L;
   private static final long AFTER_SINGLE_SEARCH_JITTER_MILLIS = 400L;
   private static final long AFK_REJECTION_MIN_WAIT_MILLIS = 2500L;
   private static final String SERVER_FULL_MESSAGE_FRAGMENT = "Вы были кикнуты при подключении к серверу Anarchy";
   private static final String SERVER_FULL_MESSAGE_SUFFIX = ": Сервер заполнен!";
   private static final String SERVER_ANARCHY_PATTERN = "Anarchy(\\d+)";
   private static final String SERVER_FULL_ANCHOR_WAIT_KEY = "anchor_wait";
   private static final long SERVER_FULL_BASE_WAIT_MILLIS = 11080L;
   private static final long SERVER_FULL_WAIT_JITTER_MILLIS = 2000L;
   private static final long OWNER_GRANTED_TOTAL_PRICE = Long.MAX_VALUE;
   private static final double OWNER_GRANTED_UNIT_PRICE = Double.MAX_VALUE;
   private static final long DISABLED_TOTAL_PRICE = Long.MAX_VALUE;
   private static final double DISABLED_UNIT_PRICE = Double.MAX_VALUE;
   private static final String DISCOUNT_LABEL = "Скидка";
   private static final float DEFAULT_DISCOUNT_PERCENT = 67.0F;
   private static final float MAX_DISCOUNT_PERCENT = 100.0F;
   private static final long DEFAULT_AFK_TURN_DURATION_MILLIS = 700L;
   private static final String CRUSHER_HELMET_NAME = "Шлем";
   private static final String CRUSHER_CHESTPLATE_NAME = "Нагрудник";
   private static final String CRUSHER_LEGGINGS_NAME = "Штаны";
   private static final String CRUSHER_BOOTS_NAME = "Ботинки";
   private static final String ENCHANTED_HELMET_NAME = "Шлем";
   private static final String ENCHANTED_CHESTPLATE_NAME = "Нагрудник";
   private static final String ENCHANTED_LEGGINGS_NAME = "Поножи";
   private static final String ENCHANTED_BOOTS_NAME = "Ботинки";

   private void clickSlot(ChestMenu menu, int slotIndex) {
      if (slotIndex >= 0 && slotIndex < menu.slots.size()) {
         sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, slotIndex);
      }
   }

   private String randomizeSearchCase(String searchText) {
      long lowercaseChancePercent = timingConfig().longValue(SEARCH_CASE_SECTION, LOWERCASE_CHANCE_KEY, DEFAULT_LOWERCASE_CHANCE_PERCENT);
      if (lowercaseChancePercent <= 0L) {
         return searchText;
      } else {
         return this.random.nextInt(100) < lowercaseChancePercent ? searchText.toLowerCase() : searchText;
      }
   }

   private void finishGroupScan() {
      this.groupScanActive = false;
      this.completedGroups.add(this.groupSearchName);
      if (minecraft.player.containerMenu != null) {
         minecraft.player.closeContainer();
      }

      int updatedItems = 0;

      for (String itemName : this.groupItemNames) {
         if (sg.AutoBuyItemSettings.get().isEnabled(itemName)) {
            long averagePrice = this.averageNearMinimumPrice(this.groupPrices.getOrDefault(itemName, List.of()));
            if (averagePrice <= 0L) {
               ClientChat.send(itemName + " не найден");
            } else {
               this.setDiscountedPrice(itemName, averagePrice);
               updatedItems++;
            }
         }
      }

      sg.ClientTraceLog.log(FINISH_GROUP_TRACE_SECTION, "пачка «" + this.groupSearchName + "» закрыта: страниц " + this.groupPagesScanned + ", проставлено " + updatedItems);
      this.groupPrices.clear();
      claimItem("@" + this.groupSearchName, BotSessionManager.getInstance().getCurrentOwnerKey());
      stage = AutoSetup.Stage.SEARCH;
      stageStartedAt = System.currentTimeMillis();
      this.searchDelayMillis = this.randomActionDelay(AFTER_GROUP_SEARCH_KEY, AFTER_GROUP_SEARCH_DELAY_MILLIS, AFTER_GROUP_SEARCH_JITTER_MILLIS);
      this.advanceAnarchySwitchCounter();
   }

   private void saveSessionState(AutoSetup.State snapshot) {
      snapshot.itemIndex = itemIndex;
      snapshot.stageStartedAt = stageStartedAt;
      snapshot.stage = stage;
      snapshot.afkTurnActive = afkTurnActive;
      snapshot.afkTargetYaw = afkTargetYaw;
      snapshot.afkTargetPitch = afkTargetPitch;
      snapshot.afkStartYaw = afkStartYaw;
      snapshot.afkStartPitch = afkStartPitch;
      snapshot.afkTurnStartedAt = afkTurnStartedAt;
      snapshot.afkTurnDurationMillis = afkTurnDurationMillis;
      snapshot.afkTurnTimer = afkTurnTimer;
      snapshot.anarchyNumber = anarchyNumber;
      snapshot.searchDelayMillis = this.searchDelayMillis;
      snapshot.pageLoadDelayMillis = this.pageLoadDelayMillis;
      snapshot.timeoutJitterAnchor = this.timeoutJitterAnchor;
      snapshot.timeoutJitterMillis = this.timeoutJitterMillis;
      snapshot.itemsSinceAnarchySwitch = this.itemsSinceAnarchySwitch;
      snapshot.itemsPerAnarchySwitch = this.itemsPerAnarchySwitch;
      snapshot.anarchyWaitTimer = this.anarchyWaitTimer;
      snapshot.waitingForAnarchy = this.waitingForAnarchy;
      snapshot.anarchyWaitMillis = this.anarchyWaitMillis;
      snapshot.afkCycleJitterMillis = this.afkCycleJitterMillis;
      snapshot.armorScanActive = this.armorScanActive;
      snapshot.armorScanCompleted = this.armorScanCompleted;
      snapshot.armorSearchSent = this.armorSearchSent;
      snapshot.armorPagesScanned = this.armorPagesScanned;
      snapshot.armorActionAt = this.armorActionAt;
      snapshot.protection4Prices = this.protection4Prices;
      snapshot.protection5Prices = this.protection5Prices;
      snapshot.swordScanActive = this.swordScanActive;
      snapshot.swordScanCompleted = this.swordScanCompleted;
      snapshot.swordSearchSent = this.swordSearchSent;
      snapshot.swordPagesScanned = this.swordPagesScanned;
      snapshot.swordActionAt = this.swordActionAt;
      snapshot.swordPrices = this.swordPrices;
      snapshot.groupScanActive = this.groupScanActive;
      snapshot.groupSearchSent = this.groupSearchSent;
      snapshot.groupSearchName = this.groupSearchName;
      snapshot.scanGroup = this.scanGroup;
      snapshot.lastPageFingerprint = this.lastPageFingerprint;
      snapshot.unchangedPageCount = this.unchangedPageCount;
      snapshot.groupItemNames = this.groupItemNames;
      snapshot.groupPagesScanned = this.groupPagesScanned;
      snapshot.groupPageLimit = this.groupPageLimit;
      snapshot.groupActionAt = this.groupActionAt;
      snapshot.groupPrices = this.groupPrices;
      snapshot.completedGroups = this.completedGroups;
      snapshot.extraPagesRemaining = this.extraPagesRemaining;
      snapshot.minimumTotalPrice = this.minimumTotalPrice;
      snapshot.minimumUnitPrice = this.minimumUnitPrice;
      snapshot.pageViewDeadline = this.pageViewDeadline;
      snapshot.afkTurnController = this.afkTurnController;
      snapshot.itemsToScan = this.itemsToScan;
      snapshot.scanPageLimit = this.scanPageLimit;
      snapshot.emptySearchAttempts = this.emptySearchAttempts;
      snapshot.pauseUntilMonotonicMillis = this.pauseUntilMonotonicMillis;
      snapshot.nextBreakMonotonicMillis = this.nextBreakMonotonicMillis;
      snapshot.actionsSinceThoughtPause = this.actionsSinceThoughtPause;
      snapshot.thoughtPauseEvery = this.thoughtPauseEvery;
   }

   private void clickNextPage(ChestMenu menu) {
      boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
      this.clickSlot(menu, resourcePackAccepted ? 51 : 50);
   }

   private void tickSwordScan() {
      if (this.swordScanActive) {
         if (!this.swordSearchSent) {
            if (System.currentTimeMillis() - this.swordActionAt >= this.searchDelayMillis) {
               minecraft.player.connection.sendCommand("ah search " + this.randomizeSearchCase(SWORD_SEARCH_TEXT));
               this.swordSearchSent = true;
               this.swordActionAt = System.currentTimeMillis();
               this.pageLoadDelayMillis = this.randomPageLoadDelay();
            }
         } else if (minecraft.screen instanceof ContainerScreen && minecraft.player.containerMenu instanceof ChestMenu menu) {
            if (System.currentTimeMillis() - this.swordActionAt >= this.pageLoadDelayMillis) {
               boolean pageUnchanged = this.isPageUnchanged(menu);
               if (this.swordPagesScanned <= 0 || !pageUnchanged) {
                  for (Slot slot : menu.slots) {
                     if (slot.index <= 44) {
                        ItemStack stack = slot.getItem();
                        if (!stack.isEmpty()
                           && stack.getItem() != Items.GRAY_DYE
                           && !isShulkerBox(stack)
                           && stack.getItem() == Items.NETHERITE_SWORD) {
                           String displayName = stack.getDisplayName().getString();
                           if (!displayName.contains(EXCLUDED_SWORD_NAME_FRAGMENT)) {
                              int sharpnessLevel = enchantmentLevel(stack, Enchantments.SHARPNESS);
                              if (sharpnessLevel >= 7) {
                                 String componentsText = BritvaClient.getStackComponentsText(stack);
                                 if (componentsText != null) {
                                    long price = BritvaClient.parseAuctionPrice(componentsText);
                                    if (price > 0L && price != INVALID_SWORD_PRICE) {
                                       this.swordPrices.add(price);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  this.swordPagesScanned++;
                  if (this.swordPagesScanned >= this.scanPageLimit) {
                     this.finishSwordScan();
                  } else {
                     boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
                     int nextPageSlot = resourcePackAccepted ? 51 : 50;
                     this.clickSlot(menu, nextPageSlot);
                     this.swordActionAt = System.currentTimeMillis();
                     this.pageLoadDelayMillis = this.randomPageLoadDelay();
                  }
               } else if (this.unchangedPageCount <= 6) {
                  this.swordActionAt = System.currentTimeMillis();
                  this.pageLoadDelayMillis = this.randomPageLoadDelay();
               } else {
                  this.finishSwordScan();
               }
            }
         } else {
            if (System.currentTimeMillis() - this.swordActionAt > this.timeoutWithJitter(timingConfig().longValue(SWORD_RECOVERY_SECTION, SWORD_RECOVERY_KEY, DEFAULT_SWORD_RECOVERY_MILLIS), this.swordActionAt)) {
               this.swordSearchSent = false;
               this.swordActionAt = System.currentTimeMillis();
               this.searchDelayMillis = this.randomActionDelay(RETRY_SWORD_SEARCH_KEY, RETRY_SWORD_SEARCH_DELAY_MILLIS, RETRY_SWORD_SEARCH_JITTER_MILLIS);
            }
         }
      }
   }

   private void switchToNextAnarchy() {
      if (minecraft.player != null) {
         updateAnarchyNumberFromScoreboard();
         anarchyNumber = sg.AuctionPurchaseRules.nextAnarchy(anarchyNumber);
         minecraft.player.connection.sendCommand("an" + anarchyNumber);
      }
   }

   private void finishArmorScan() {
      this.armorScanActive = false;
      this.armorScanCompleted = true;
      if (minecraft.player.containerMenu != null) {
         minecraft.player.closeContainer();
      }

      for (int armorIndex = 0; armorIndex < enchantedArmorNames.length; armorIndex++) {
         String armorName = enchantedArmorNames[armorIndex];
         long protection4Price = this.averageNearMinimumPrice(this.protection4Prices.get(armorIndex));
         long protection5Price = this.averageNearMinimumPrice(this.protection5Prices.get(armorIndex));
         String protection4Name = armorName + " защита 4,починка";
         String protection5Name = armorName + " защита 5,починка";
         if (protection4Price > 0L && sg.AutoBuyItemSettings.get().isEnabled(protection4Name)) {
            this.setDiscountedPrice(protection4Name, protection4Price);
         }

         if (protection5Price > 0L && sg.AutoBuyItemSettings.get().isEnabled(protection5Name)) {
            this.setDiscountedPrice(protection5Name, protection5Price);
         }
      }

      for (List<Long> prices : this.protection4Prices) {
         prices.clear();
      }

      for (List<Long> prices : this.protection5Prices) {
         prices.clear();
      }

      stage = AutoSetup.Stage.SEARCH;
      stageStartedAt = System.currentTimeMillis();
      this.searchDelayMillis = this.randomActionDelay(AFTER_ARMOR_SEARCH_KEY, AFTER_ARMOR_SEARCH_DELAY_MILLIS, AFTER_ARMOR_SEARCH_JITTER_MILLIS);
   }

   private void finishItemScan(String itemName, boolean unitPriced) {
      int minimumPrice = -1;
      if (unitPriced) {
         if (this.minimumUnitPrice < EMPTY_FINISHED_UNIT_PRICE) {
            minimumPrice = (int)this.minimumUnitPrice;
         }
      } else if (this.minimumTotalPrice < EMPTY_FINISHED_TOTAL_PRICE) {
         minimumPrice = (int)this.minimumTotalPrice;
      }

      if (minimumPrice > 0) {
         int discountPercent = this.itemDiscountPercent(itemName);
         int purchasePrice = (int)(minimumPrice * (discountPercent / ITEM_DISCOUNT_PERCENT_SCALE));
         sg.AutoBuyItemSettings.setPrice(itemName, purchasePrice);
         claimItem(itemName, BotSessionManager.getInstance().getCurrentOwnerKey());
         ClientChat.send(itemName + " : " + purchasePrice);
      } else {
         ClientChat.send(itemName + " не найден");
      }

      this.minimumTotalPrice = RESET_FINISHED_TOTAL_PRICE;
      this.minimumUnitPrice = RESET_FINISHED_UNIT_PRICE;
      this.extraPagesRemaining = 0;
      stage = AutoSetup.Stage.NEXT;
   }

   private void restoreSessionState(AutoSetup.State snapshot) {
      itemIndex = snapshot.itemIndex;
      stageStartedAt = snapshot.stageStartedAt;
      stage = snapshot.stage;
      afkTurnActive = snapshot.afkTurnActive;
      afkTargetYaw = snapshot.afkTargetYaw;
      afkTargetPitch = snapshot.afkTargetPitch;
      afkStartYaw = snapshot.afkStartYaw;
      afkStartPitch = snapshot.afkStartPitch;
      afkTurnStartedAt = snapshot.afkTurnStartedAt;
      afkTurnDurationMillis = snapshot.afkTurnDurationMillis;
      afkTurnTimer = snapshot.afkTurnTimer;
      anarchyNumber = snapshot.anarchyNumber;
      this.searchDelayMillis = snapshot.searchDelayMillis;
      this.pageLoadDelayMillis = snapshot.pageLoadDelayMillis;
      this.timeoutJitterAnchor = snapshot.timeoutJitterAnchor;
      this.timeoutJitterMillis = snapshot.timeoutJitterMillis;
      this.itemsSinceAnarchySwitch = snapshot.itemsSinceAnarchySwitch;
      this.itemsPerAnarchySwitch = snapshot.itemsPerAnarchySwitch;
      this.anarchyWaitTimer = snapshot.anarchyWaitTimer;
      this.waitingForAnarchy = snapshot.waitingForAnarchy;
      this.anarchyWaitMillis = snapshot.anarchyWaitMillis;
      this.afkCycleJitterMillis = snapshot.afkCycleJitterMillis;
      this.armorScanActive = snapshot.armorScanActive;
      this.armorScanCompleted = snapshot.armorScanCompleted;
      this.armorSearchSent = snapshot.armorSearchSent;
      this.armorPagesScanned = snapshot.armorPagesScanned;
      this.armorActionAt = snapshot.armorActionAt;
      this.protection4Prices = snapshot.protection4Prices;
      this.protection5Prices = snapshot.protection5Prices;
      this.swordScanActive = snapshot.swordScanActive;
      this.swordScanCompleted = snapshot.swordScanCompleted;
      this.swordSearchSent = snapshot.swordSearchSent;
      this.swordPagesScanned = snapshot.swordPagesScanned;
      this.swordActionAt = snapshot.swordActionAt;
      this.swordPrices = snapshot.swordPrices;
      this.groupScanActive = snapshot.groupScanActive;
      this.groupSearchSent = snapshot.groupSearchSent;
      this.groupSearchName = snapshot.groupSearchName;
      this.scanGroup = snapshot.scanGroup;
      this.lastPageFingerprint = snapshot.lastPageFingerprint;
      this.unchangedPageCount = snapshot.unchangedPageCount;
      this.groupItemNames = snapshot.groupItemNames;
      this.groupPagesScanned = snapshot.groupPagesScanned;
      this.groupPageLimit = snapshot.groupPageLimit;
      this.groupActionAt = snapshot.groupActionAt;
      this.groupPrices = snapshot.groupPrices;
      this.completedGroups = snapshot.completedGroups;
      this.extraPagesRemaining = snapshot.extraPagesRemaining;
      this.minimumTotalPrice = snapshot.minimumTotalPrice;
      this.minimumUnitPrice = snapshot.minimumUnitPrice;
      this.pageViewDeadline = snapshot.pageViewDeadline;
      this.afkTurnController = snapshot.afkTurnController;
      this.scanPageLimit = snapshot.scanPageLimit;
      this.emptySearchAttempts = snapshot.emptySearchAttempts;
      this.pauseUntilMonotonicMillis = snapshot.pauseUntilMonotonicMillis;
      this.nextBreakMonotonicMillis = snapshot.nextBreakMonotonicMillis;
      this.actionsSinceThoughtPause = snapshot.actionsSinceThoughtPause;
      this.thoughtPauseEvery = snapshot.thoughtPauseEvery;
      if (snapshot.itemsToScan == null) {
         snapshot.itemsToScan = new ArrayList<>(sg.AuctionItemNames.UNIT_PRICED_ITEMS.entrySet());
      }

      this.itemsToScan = snapshot.itemsToScan;
   }

   private static boolean isUnitPricedItem(String itemName) {
      Boolean unitPriced = sg.AuctionItemNames.UNIT_PRICED_ITEMS.get(itemName);
      return unitPriced != null && unitPriced;
   }

   private void setDiscountedPrice(String itemName, long observedPrice) {
      int discountPercent = this.itemDiscountPercent(itemName);
      int purchasePrice = (int)(observedPrice * (discountPercent / BATCH_DISCOUNT_PERCENT_SCALE));
      sg.AutoBuyItemSettings.setPrice(itemName, purchasePrice);
      ClientChat.send(itemName + " : " + purchasePrice);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      syncSessionState();
      if (sg.FunTimeModuleGuard.check(this, MODULE_GUARD_NAME)) {
         this.afkTurnController.tick(!afkTurnActive);
         if (BritvaClient.betaAccess) {
            if (this.armorScanActive) {
               this.tickArmorScan();
               this.updateAfkTurn();
               return;
            }

            if (this.swordScanActive) {
               this.tickSwordScan();
               this.updateAfkTurn();
               return;
            }

            if (this.groupScanActive) {
               this.tickGroupScan();
               this.updateAfkTurn();
               return;
            }

            this.tickItemScan();
            this.updateAfkTurn();
            if (this.antiAFK.isEnabled()) {
               this.antiAFK.setEnabled(false);
               ClientChat.send(BUILT_IN_ANTI_AFK_MESSAGE);
            }

            if (afkTurnTimer.hasElapsed(this.randomActionDelay(AFK_CYCLE_DELAY_KEY, AFK_CYCLE_BASE_DELAY_MILLIS, AFK_CYCLE_JITTER_MILLIS) + this.afkCycleJitterMillis, true)) {
               this.afkCycleJitterMillis = this.random.nextInt(2000) + 1;
               beginAfkTurn();
            }
         }
      }
   }

   public void updateAfkTurn() {
      if (afkTurnActive && minecraft.player != null) {
         long elapsedMillis = System.currentTimeMillis() - afkTurnStartedAt;
         float durationMillis = afkTurnDurationMillis <= 0L ? 1.0F : (float)afkTurnDurationMillis;
         float progress = (float)elapsedMillis / durationMillis;
         if (progress > 1.0F) {
            progress = 1.0F;
         }

         float easedProgress = 1.0F
            - (1.0F - progress) * (1.0F - progress) * (1.0F - progress);
         float yaw = afkStartYaw + this.wrapYaw(afkTargetYaw - afkStartYaw) * easedProgress;
         float pitch = afkStartPitch + (afkTargetPitch - afkStartPitch) * easedProgress;
         minecraft.player.setYRot(yaw);
         minecraft.player.setXRot(pitch);
         if (progress >= 1.0F) {
            minecraft.player.setYRot(afkTargetYaw);
            minecraft.player.setXRot(afkTargetPitch);
            afkTurnActive = false;
         }
      }
   }

   public void beginArmorScan() {
      this.armorScanActive = true;
      this.armorSearchSent = false;
      this.armorPagesScanned = 0;
      this.lastPageFingerprint = 0L;
      this.unchangedPageCount = 0;
      this.armorActionAt = System.currentTimeMillis();
      this.searchDelayMillis = this.randomActionDelay(BEGIN_ARMOR_SEARCH_KEY, BEGIN_ARMOR_SEARCH_DELAY_MILLIS, BEGIN_ARMOR_SEARCH_JITTER_MILLIS);

      for (List<Long> prices : this.protection4Prices) {
         prices.clear();
      }

      for (List<Long> prices : this.protection5Prices) {
         prices.clear();
      }
   }

   private void advanceAnarchySwitchCounter() {
      this.itemsSinceAnarchySwitch++;
      if (this.itemsSinceAnarchySwitch >= this.itemsPerAnarchySwitch) {
         this.itemsSinceAnarchySwitch = 0;
         this.itemsPerAnarchySwitch = this.randomItemsPerAnarchySwitch();
         if (minecraft.player.containerMenu != null) {
            minecraft.player.closeContainer();
         }

         this.switchToNextAnarchy();
         this.waitingForAnarchy = true;
         this.anarchyWaitMillis = this.randomActionDelay(ANARCHY_SWITCH_WAIT_KEY, ANARCHY_SWITCH_BASE_WAIT_MILLIS, ANARCHY_SWITCH_WAIT_JITTER_MILLIS);
         this.anarchyWaitTimer.reset();
      }
   }

   private long pageFingerprint(ChestMenu menu) {
      long fingerprint = PAGE_FINGERPRINT_SEED;

      for (Slot slot : menu.slots) {
         if (slot.index <= 44) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
               fingerprint = fingerprint * PAGE_FINGERPRINT_SLOT_FACTOR + slot.index;
               fingerprint = fingerprint * PAGE_FINGERPRINT_NAME_FACTOR + stack.getDisplayName().getString().hashCode();
               fingerprint = fingerprint * PAGE_FINGERPRINT_COUNT_FACTOR + stack.getCount();
               String componentsText = BritvaClient.getStackComponentsText(stack);
               if (componentsText != null) {
                  fingerprint = fingerprint * PAGE_FINGERPRINT_PRICE_FACTOR + BritvaClient.parseAuctionPrice(componentsText);
               }
            }
         }
      }

      return fingerprint;
   }

   private void resetAnarchySwitchCounter() {
      this.itemsSinceAnarchySwitch = 0;
      this.itemsPerAnarchySwitch = this.randomItemsPerAnarchySwitch();
      this.waitingForAnarchy = false;
      this.anarchyWaitTimer.reset();
   }

   @Override
   protected void onEnabled() {
      if (sg.AutoTradeQuizGate.checkModuleAccess(this)) {
         syncSessionState();
         super.onEnabled();
         if (!this.antiAfkInitialized) {
            this.antiAFK = AntiAFK.INSTANCE.get();
            this.antiAfkInitialized = true;
         }

         int examplePurchasePrice = (int)(EXAMPLE_ITEM_PRICE * discountPercent.getValue() / DISCOUNT_PERCENT_SCALE);
         ClientChat.send(
            "\n\nУ тебя процент: "
               + discountPercent.getValue().intValue()
               + ", значит, если предмет стоит 1кк, то поставит ему цену покупки "
               + examplePurchasePrice / 1000
               + "к\n",
            ChatFormatting.RED
         );
         resetScan();
         this.resetAnarchySwitchCounter();
         ClientChat.send(BAN_RISK_MESSAGE);
         if (this.getKeybind() == -1 && !BotSessionManager.getInstance().isInternalModuleChange()) {
            ClientChat.send(MISSING_KEYBIND_MESSAGE);
            this.setEnabled(false);
         }
      }
   }

   private static int armorIndex(ItemStack stack) {
      Item item = stack.getItem();
      if (item == Items.NETHERITE_HELMET) {
         return 0;
      } else if (item == Items.NETHERITE_CHESTPLATE) {
         return 1;
      } else if (item == Items.NETHERITE_LEGGINGS) {
         return 2;
      } else {
         return item == Items.NETHERITE_BOOTS ? 3 : -1;
      }
   }

   public AutoSetup() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.шС = чщ4;
      this.antiAfkInitialized = false;
      this.afkTurnController = new sg.AfkTurnController();
      this.random = new Random();
      this.searchDelayMillis = DEFAULT_SEARCH_DELAY_MILLIS;
      this.pageLoadDelayMillis = DEFAULT_PAGE_LOAD_DELAY_MILLIS;
      this.itemsSinceAnarchySwitch = 0;
      this.itemsPerAnarchySwitch = this.randomItemsPerAnarchySwitch();
      this.anarchyWaitTimer = new Stopwatch();
      this.waitingForAnarchy = false;
      this.anarchyWaitMillis = DEFAULT_ANARCHY_WAIT_MILLIS;
      this.afkCycleJitterMillis = 0;
      this.antiAFK = null;
      this.armorScanActive = false;
      this.armorScanCompleted = false;
      this.armorSearchSent = false;
      this.armorPagesScanned = 0;
      this.armorActionAt = 0L;
      this.scanPageLimit = 5;
      this.protection4Prices = createArmorPriceLists();
      this.protection5Prices = createArmorPriceLists();
      this.groupScanActive = false;
      this.scanGroup = null;
      this.groupSearchName = "";
      this.groupItemNames = new ArrayList<>();
      this.groupSearchSent = false;
      this.groupPagesScanned = 0;
      this.groupPageLimit = 0;
      this.groupActionAt = 0L;
      this.groupPrices = new HashMap<>();
      this.completedGroups = new HashSet<>();
      this.lastPageFingerprint = 0L;
      this.unchangedPageCount = 0;
      this.extraPagesRemaining = 0;
      this.minimumTotalPrice = INITIAL_MINIMUM_TOTAL_PRICE;
      this.minimumUnitPrice = INITIAL_MINIMUM_UNIT_PRICE;
      this.swordScanActive = false;
      this.swordScanCompleted = false;
      this.swordSearchSent = false;
      this.swordPagesScanned = 0;
      this.swordActionAt = 0L;
      this.swordPrices = new ArrayList<>();
      this.addSearchAliases(ALIAS_AUTO_SETUP_RUSSIAN, ALIAS_AUTO_PARSE, ALIAS_AUTO_PARSE_RUSSIAN, ALIAS_AUTO_BUY_RUSSIAN);
      this.addSettings(discountPercent);
      this.setBetaOnly(true);
      this.setSessionScoped(true);
   }

   public static void beginAfkTurn() {
      afkTurnActive = true;
      afkTargetYaw = minecraft.player.getYRot() + (float)(Math.random() * AFK_YAW_RANDOM_RANGE - AFK_YAW_RANDOM_OFFSET);
      afkTargetPitch = clampPitch(minecraft.player.getXRot() + (float)(Math.random() * AFK_PITCH_RANDOM_RANGE - AFK_PITCH_RANDOM_OFFSET));
      afkStartYaw = minecraft.player.getYRot();
      afkStartPitch = minecraft.player.getXRot();
      afkTurnStartedAt = System.currentTimeMillis();
      afkTurnDurationMillis = AFK_TURN_BASE_DURATION_MILLIS + (long)(Math.random() * AFK_TURN_DURATION_JITTER_MILLIS);
   }

   private static long claimLifetimeMillis() {
      long configuredMinutes = sg.AutomationTimingConfig.getInstance().longValue(CLAIM_LIFETIME_SECTION, CLAIM_LIFETIME_KEY, 0L);
      if (configuredMinutes > 0L) {
         return configuredMinutes * MILLIS_PER_MINUTE_CLAIM_OVERRIDE;
      }

      int anarchyCount = Math.max(1, BotSessionManager.getInstance().getModuleOwnerOrdinal(CLAIM_ANARCHY_RANGE_MODULE)[1]);
      return anarchyCount * 3 * MILLIS_PER_MINUTE_CLAIM_ANARCHY + CLAIM_LIFETIME_EXTRA_MILLIS;
   }

   private boolean isEnchantedArmorName(String itemName) {
      for (String armorName : enchantedArmorNames) {
         if (itemName.equals(armorName + " защита 4,починка")) {
            return true;
         }

         if (itemName.equals(armorName + " защита 5,починка")) {
            return true;
         }
      }

      return false;
   }

   private long averageNearMinimumPrice(List<Long> prices) {
      if (prices.isEmpty()) {
         return EMPTY_PRICE_RESULT;
      }

      long minimumPrice = prices.stream().min(Long::compare).orElse(EMPTY_MINIMUM_PRICE);
      if (minimumPrice <= 0L) {
         return INVALID_MINIMUM_PRICE;
      }

      double nearMinimumLimit = minimumPrice * NEAR_MINIMUM_LIMIT_FACTOR;
      List<Long> nearMinimumPrices = prices.stream()
         .filter(price -> price.longValue() <= nearMinimumLimit)
         .toList();
      if (nearMinimumPrices.isEmpty()) {
         return minimumPrice;
      }

      long priceSum = 0L;

      for (long price : nearMinimumPrices) {
         priceSum += price;
      }

      return priceSum / nearMinimumPrices.size();
   }

   public static int enchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantmentKey) {
      if (stack != null && minecraft.level != null) {
         ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
         if (enchantments == null) {
            return 0;
         }

         Registry<Enchantment> enchantmentRegistry = minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         return enchantments.getLevel(enchantmentRegistry.getOrThrow(enchantmentKey));
      } else {
         return 0;
      }
   }

   private static List<List<Long>> createArmorPriceLists() {
      List<List<Long>> priceLists = new ArrayList<>();

      for (int armorIndex = 0; armorIndex < enchantedArmorNames.length; armorIndex++) {
         priceLists.add(new ArrayList<>());
      }

      return priceLists;
   }

   public void beginSwordScan() {
      this.swordScanActive = true;
      this.swordSearchSent = false;
      this.swordPagesScanned = 0;
      this.lastPageFingerprint = 0L;
      this.unchangedPageCount = 0;
      this.swordActionAt = System.currentTimeMillis();
      this.searchDelayMillis = this.randomActionDelay(BEGIN_SWORD_SEARCH_KEY, BEGIN_SWORD_SEARCH_DELAY_MILLIS, BEGIN_SWORD_SEARCH_JITTER_MILLIS);
      this.swordPrices.clear();
   }

   private static sg.AutomationTimingConfig timingConfig() {
      return sg.AutomationTimingConfig.getInstance();
   }

   private void scheduleStartPause() {
      this.nextBreakMonotonicMillis = 0L;
      long startPauseMillis = timingConfig().rangeValue(START_PAUSE_SECTION, START_PAUSE_KEY, 1L, MAX_START_PAUSE_SECONDS) * MILLIS_PER_SECOND_START_PAUSE;
      this.pauseUntilMonotonicMillis = startPauseMillis <= 0L ? 0L : monotonicMillis() + startPauseMillis;
      if (startPauseMillis > 0L) {
         sg.ClientTraceLog.log(START_PAUSE_TRACE_SECTION, "разбег " + startPauseMillis / MILLIS_PER_SECOND_START_PAUSE_TRACE + " сек");
      }
   }

   private static long actionExtraMillis() {
      return timingConfig().longValue(ACTION_EXTRA_SECTION, ACTION_EXTRA_KEY, DEFAULT_ACTION_EXTRA_MILLIS);
   }

   private static boolean isShulkerBox(ItemStack stack) {
      return stack.getItem() == Items.SHULKER_BOX
         || stack.getItem() == Items.WHITE_SHULKER_BOX
         || stack.getItem() == Items.ORANGE_SHULKER_BOX
         || stack.getItem() == Items.MAGENTA_SHULKER_BOX
         || stack.getItem() == Items.LIGHT_BLUE_SHULKER_BOX
         || stack.getItem() == Items.YELLOW_SHULKER_BOX
         || stack.getItem() == Items.LIME_SHULKER_BOX
         || stack.getItem() == Items.PINK_SHULKER_BOX
         || stack.getItem() == Items.GRAY_SHULKER_BOX
         || stack.getItem() == Items.LIGHT_GRAY_SHULKER_BOX
         || stack.getItem() == Items.CYAN_SHULKER_BOX
         || stack.getItem() == Items.PURPLE_SHULKER_BOX
         || stack.getItem() == Items.BLUE_SHULKER_BOX
         || stack.getItem() == Items.BROWN_SHULKER_BOX
         || stack.getItem() == Items.GREEN_SHULKER_BOX
         || stack.getItem() == Items.RED_SHULKER_BOX
         || stack.getItem() == Items.BLACK_SHULKER_BOX;
   }

   private boolean hasNextPage(ChestMenu menu) {
      boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
      int nextPageSlot = resourcePackAccepted ? 51 : 50;
      if (nextPageSlot >= 0 && nextPageSlot < menu.slots.size()) {
         ItemStack nextPageStack = menu.slots.get(nextPageSlot).getItem();
         return nextPageStack.isEmpty() ? false : nextPageStack.getItem() != Items.GRAY_DYE;
      } else {
         return false;
      }
   }

   private boolean isPageUnchanged(ChestMenu menu) {
      long fingerprint = this.pageFingerprint(menu);
      if (fingerprint == this.lastPageFingerprint) {
         this.unchangedPageCount++;
         return true;
      } else {
         this.lastPageFingerprint = fingerprint;
         this.unchangedPageCount = 0;
         return false;
      }
   }

   private boolean skipAfterEmptySearchAttempts(String itemName) {
      int retryLimit = (int)timingConfig().longValue(SEARCH_RETRIES_SECTION, SEARCH_RETRIES_KEY, DEFAULT_SEARCH_RETRY_LIMIT);
      if (++this.emptySearchAttempts < Math.max(1, retryLimit)) {
         return false;
      }

      sg.ClientTraceLog.log(EMPTY_SEARCH_TRACE_SECTION, "«" + itemName + "»: " + this.emptySearchAttempts + " попыток впустую — пропускаю");
      this.emptySearchAttempts = 0;
      itemIndex++;
      return true;
   }

   private float wrapYaw(float yaw) {
      yaw %= YAW_WRAP_PERIOD;
      if (yaw >= YAW_POSITIVE_WRAP_THRESHOLD) {
         yaw -= YAW_POSITIVE_WRAP_PERIOD;
      }

      if (yaw < YAW_NEGATIVE_WRAP_THRESHOLD) {
         yaw += YAW_NEGATIVE_WRAP_PERIOD;
      }

      return yaw;
   }

   private void resetItemPriceScan() {
      this.minimumTotalPrice = RESET_SCAN_TOTAL_PRICE;
      this.minimumUnitPrice = RESET_SCAN_UNIT_PRICE;
      long extraPageChancePercent = timingConfig().longValue(EXTRA_PAGE_SECTION, EXTRA_PAGE_CHANCE_KEY, DEFAULT_EXTRA_PAGE_CHANCE_PERCENT);
      this.extraPagesRemaining = extraPageChancePercent > 0L && this.random.nextInt(100) < extraPageChancePercent ? 1 : 0;
   }

   private void tickGroupScan() {
      if (this.groupScanActive) {
         if (!this.groupSearchSent) {
            if (System.currentTimeMillis() - this.groupActionAt >= this.searchDelayMillis) {
               minecraft.player.connection.sendCommand("ah search " + this.randomizeSearchCase(this.groupSearchName));
               this.groupSearchSent = true;
               this.groupActionAt = System.currentTimeMillis();
               this.pageLoadDelayMillis = this.randomPageLoadDelay();
            }
         } else if (minecraft.screen instanceof ContainerScreen && minecraft.player.containerMenu instanceof ChestMenu menu) {
            if (System.currentTimeMillis() - this.groupActionAt >= this.pageLoadDelayMillis) {
               boolean pageUnchanged = this.isPageUnchanged(menu);
               if (this.groupPagesScanned <= 0 || !pageUnchanged) {
                  int listingCount = this.collectGroupPrices(menu);
                  this.groupPagesScanned++;
                  if (listingCount != 0 && this.groupPagesScanned < this.groupPageLimit && this.hasNextPage(menu)) {
                     this.clickNextPage(menu);
                     this.groupActionAt = System.currentTimeMillis();
                     this.pageLoadDelayMillis = this.randomPageLoadDelay();
                  } else {
                     this.finishGroupScan();
                  }
               } else if (this.unchangedPageCount <= 6) {
                  this.groupActionAt = System.currentTimeMillis();
                  this.pageLoadDelayMillis = this.randomPageLoadDelay();
               } else {
                  this.finishGroupScan();
               }
            }
         } else {
            if (System.currentTimeMillis() - this.groupActionAt > this.timeoutWithJitter(timingConfig().longValue(GROUP_RECOVERY_SECTION, GROUP_RECOVERY_KEY, DEFAULT_GROUP_RECOVERY_MILLIS), this.groupActionAt)) {
               this.groupSearchSent = false;
               this.groupActionAt = System.currentTimeMillis();
               this.searchDelayMillis = this.randomActionDelay(RETRY_GROUP_SEARCH_KEY, RETRY_GROUP_SEARCH_DELAY_MILLIS, RETRY_GROUP_SEARCH_JITTER_MILLIS);
            }
         }
      }
   }

   private static void claimItem(String itemName, Object session) {
      itemClaims.put(itemName, new Object[]{session, System.currentTimeMillis()});
   }

   private int randomItemsPerAnarchySwitch() {
      return 7 + this.random.nextInt(9);
   }

   private boolean shouldWaitForPageView() {
      long now = System.currentTimeMillis();
      if (this.pageViewDeadline == 0L) {
         this.pageViewDeadline = now + timingConfig().rangeValue(PAGE_VIEW_SECTION, PAGE_VIEW_KEY, MIN_PAGE_VIEW_MILLIS, MAX_PAGE_VIEW_MILLIS);
         return true;
      }

      if (now < this.pageViewDeadline) {
         return true;
      }

      this.pageViewDeadline = 0L;
      return false;
   }

   private long randomActionDelay(String timingKey, long defaultDelayMillis, long defaultJitterMillis) {
      return this.randomizedDelay(timingConfig().longValue(ACTION_DELAY_SECTION, timingKey, defaultDelayMillis), timingConfig().jitterValue(ACTION_JITTER_SECTION, timingKey, defaultJitterMillis));
   }

   private static Item spawnEggForName(String itemName) {
      if (VILLAGER_EGG_NAME.equals(itemName)) {
         return Items.VILLAGER_SPAWN_EGG;
      } else {
         return ZOMBIE_VILLAGER_EGG_NAME.equals(itemName) ? Items.ZOMBIE_VILLAGER_SPAWN_EGG : null;
      }
   }

   private int itemDiscountPercent(String itemName) {
      String percentKey = "percent_" + itemName;
      JsonElement percentSetting = sg.AutoBuyConfig.getInstance().getGuiSettings().get(percentKey);
      return percentSetting != null && percentSetting.isJsonPrimitive() ? percentSetting.getAsInt() : 100;
   }

   private void finishSwordScan() {
      this.swordScanActive = false;
      this.swordScanCompleted = true;
      if (minecraft.player.containerMenu != null) {
         minecraft.player.closeContainer();
      }

      long averagePrice = this.averageNearMinimumPrice(this.swordPrices);
      if (averagePrice > 0L && sg.AutoBuyItemSettings.get().isEnabled(ENABLED_SWORD_ITEM_NAME)) {
         this.setDiscountedPrice(PRICED_SWORD_ITEM_NAME, averagePrice);
      }

      this.swordPrices.clear();
      stage = AutoSetup.Stage.SEARCH;
      stageStartedAt = System.currentTimeMillis();
      this.searchDelayMillis = this.randomActionDelay(AFTER_SWORD_SEARCH_KEY, AFTER_SWORD_SEARCH_DELAY_MILLIS, AFTER_SWORD_SEARCH_JITTER_MILLIS);
   }

   private void scheduleThoughtPause() {
      sg.AutomationTimingConfig config = timingConfig();
      if (config.humanizationEnabled()) {
         if (this.thoughtPauseEvery <= 0) {
            this.thoughtPauseEvery = config.thoughtPauseEvery();
         }

         if (++this.actionsSinceThoughtPause >= this.thoughtPauseEvery) {
            this.actionsSinceThoughtPause = 0;
            this.thoughtPauseEvery = config.thoughtPauseEvery();
            if (!(this.random.nextDouble() >= config.thoughtPauseChance())) {
               this.pauseUntilMonotonicMillis = monotonicMillis() + config.thoughtPauseMillis();
            }
         }
      }
   }

   private static boolean isClaimedByAnotherSession(String itemName, Object session) {
      Object[] claim = itemClaims.get(itemName);
      if (claim == null) {
         return false;
      } else if (System.currentTimeMillis() - (Long)claim[1] > claimLifetimeMillis()) {
         itemClaims.remove(itemName);
         return false;
      } else {
         return claim[0] != session;
      }
   }

   private long timeoutWithJitter(long baseTimeoutMillis, long anchorTime) {
      if (this.timeoutJitterAnchor != anchorTime) {
         this.timeoutJitterAnchor = anchorTime;
         this.timeoutJitterMillis = this.random.nextInt((int)timingConfig().jitterValue(TIMEOUT_JITTER_SECTION, TIMEOUT_JITTER_KEY, DEFAULT_TIMEOUT_JITTER_MILLIS) + 1);
      }

      return baseTimeoutMillis + this.timeoutJitterMillis;
   }

   public static void syncSessionState() {
      AutoSetup autoSetup = INSTANCE.get();
      if (autoSetup != null) {
         Object currentSessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         if (currentSessionKey != sessionKey) {
            if (sessionKey != null) {
               autoSetup.saveSessionState(sessionStates.computeIfAbsent(sessionKey, ignoredSessionKey -> new AutoSetup.State()));
            }

            autoSetup.restoreSessionState(sessionStates.computeIfAbsent(currentSessionKey, ignoredSessionKey -> new AutoSetup.State()));
            sessionKey = currentSessionKey;
         }
      }
   }

   private int randomGroupPageLimit() {
      long minPages = timingConfig().longValue(MIN_GROUP_PAGES_SECTION, MIN_GROUP_PAGES_KEY, DEFAULT_MIN_GROUP_PAGES);
      long maxPages = timingConfig().longValue(MAX_GROUP_PAGES_SECTION, MAX_GROUP_PAGES_KEY, DEFAULT_MAX_GROUP_PAGES);
      return maxPages <= minPages
         ? (int)Math.max(1L, minPages)
         : (int)(minPages + this.random.nextInt((int)(maxPages - minPages + 1L)));
   }

   private void beginGroupScan(AutoSetup.ScanGroup group) {
      this.groupScanActive = true;
      this.groupSearchSent = false;
      this.scanGroup = group;
      this.lastPageFingerprint = 0L;
      this.unchangedPageCount = 0;
      this.groupSearchName = group.searchName;
      this.groupItemNames = group.itemNames();
      this.groupPagesScanned = 0;
      this.groupPageLimit = this.randomGroupPageLimit();
      this.groupActionAt = System.currentTimeMillis();
      this.searchDelayMillis = this.randomActionDelay(BEGIN_GROUP_SEARCH_KEY, BEGIN_GROUP_SEARCH_DELAY_MILLIS, BEGIN_GROUP_SEARCH_JITTER_MILLIS);
      this.groupPrices = new HashMap<>();

      for (String itemName : this.groupItemNames) {
         this.groupPrices.put(itemName, new ArrayList<>());
      }

      sg.ClientTraceLog.log(GROUP_SCAN_TRACE_SECTION, "пачка «" + this.groupSearchName + "»: " + this.groupItemNames.size() + " позиций, листаю до " + this.groupPageLimit + " страниц");
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (BritvaClient.betaAccess && event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            String message = chatPacket.content().getString();
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.handleSystemMessage(message));
         }
      }
   }

   @Override
   protected void onDisabled() {
      syncSessionState();
      super.onDisabled();
      this.armorScanActive = false;
      this.armorScanCompleted = false;
      this.armorSearchSent = false;
      this.armorPagesScanned = 0;

      for (List<Long> prices : this.protection4Prices) {
         prices.clear();
      }

      for (List<Long> prices : this.protection5Prices) {
         prices.clear();
      }

      this.swordScanActive = false;
      this.swordScanCompleted = false;
      this.swordSearchSent = false;
      this.swordPagesScanned = 0;
      this.swordPrices.clear();
      this.groupScanActive = false;
      this.groupSearchSent = false;
      this.scanGroup = null;
      this.groupPagesScanned = 0;
      this.groupPrices.clear();
      this.completedGroups.clear();
      this.lastPageFingerprint = 0L;
      this.unchangedPageCount = 0;
      this.extraPagesRemaining = 0;
      this.minimumTotalPrice = DISABLED_TOTAL_PRICE;
      this.minimumUnitPrice = DISABLED_UNIT_PRICE;
      this.resetAnarchySwitchCounter();
   }

   private long randomPageLoadDelay() {
      long baseDelayMillis = timingConfig().longValue(PAGE_LOAD_SECTION, PAGE_LOAD_KEY, DEFAULT_PAGE_LOAD_MILLIS);
      long jitterLimitMillis = timingConfig().jitterValue(PAGE_LOAD_JITTER_SECTION, PAGE_LOAD_JITTER_KEY, DEFAULT_PAGE_LOAD_JITTER_MILLIS);
      long jitterMillis = jitterLimitMillis > 0L ? this.random.nextInt((int)jitterLimitMillis) : 0L;
      return baseDelayMillis + jitterMillis + timingConfig().rangeValue(PAGE_LOAD_EXTRA_SECTION, PAGE_LOAD_EXTRA_KEY, MIN_PAGE_LOAD_EXTRA_MILLIS, MAX_PAGE_LOAD_EXTRA_MILLIS) + sg.AuctionPurchaseRules.purchaseDelayMillis();
   }

   private int collectGroupPrices(ChestMenu menu) {
      int listingCount = 0;

      for (Slot slot : menu.slots) {
         if (slot.index <= 44) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()
               && stack.getItem() != Items.GRAY_DYE
               && !isShulkerBox(stack)) {
               String displayName = stack.getDisplayName().getString();
               if (!displayName.contains(GROUP_EXCLUDED_NAME_FRAGMENT)) {
                  listingCount++;
                  String itemName = this.scanGroup == null ? null : this.scanGroup.matchItemName(stack, displayName, this.groupItemNames);
                  if (itemName != null && this.groupPrices.containsKey(itemName)) {
                     String componentsText = BritvaClient.getStackComponentsText(stack);
                     if (componentsText != null) {
                        long price = BritvaClient.parseAuctionPrice(componentsText);
                        if (price > 0L && price != INVALID_GROUP_PRICE) {
                           int stackCount = Math.max(1, stack.getCount());
                           long normalizedPrice = isUnitPricedItem(itemName)
                              ? price / stackCount
                              : price;
                           this.groupPrices.computeIfAbsent(itemName, ignoredItemName -> new ArrayList<>()).add(normalizedPrice);
                        }
                     }
                  }
               }
            }
         }
      }

      return listingCount;
   }

   private long randomizedDelay(long baseDelayMillis, long jitterLimitMillis) {
      long jitterMillis = jitterLimitMillis > 0L ? this.random.nextInt((int)jitterLimitMillis) : 0L;
      long extraMillis = timingConfig().rangeValue(EXTRA_DELAY_SECTION, EXTRA_DELAY_KEY, MIN_EXTRA_DELAY_MILLIS, MAX_EXTRA_DELAY_MILLIS);
      return baseDelayMillis + jitterMillis + extraMillis + actionExtraMillis() + sg.AuctionPurchaseRules.purchaseDelayMillis();
   }

   private static float clampPitch(float pitch) {
      return clamp(pitch, MIN_PITCH, MAX_PITCH);
   }

   private boolean shouldWaitForPause() {
      long now = monotonicMillis();
      if (this.pauseUntilMonotonicMillis > now) {
         return true;
      }

      if (this.nextBreakMonotonicMillis == 0L) {
         this.nextBreakMonotonicMillis = now + timingConfig().rangeValue(BREAK_INTERVAL_SECTION, BREAK_INTERVAL_KEY, MIN_BREAK_INTERVAL_MINUTES, MAX_BREAK_INTERVAL_MINUTES) * MILLIS_PER_MINUTE_BREAK_INTERVAL;
         return false;
      }

      if (now < this.nextBreakMonotonicMillis) {
         return false;
      }

      long breakDurationMillis = timingConfig().rangeValue(BREAK_DURATION_SECTION, BREAK_DURATION_KEY, MIN_BREAK_DURATION_MINUTES, MAX_BREAK_DURATION_MINUTES) * MILLIS_PER_MINUTE_BREAK_DURATION;
      this.pauseUntilMonotonicMillis = now + breakDurationMillis;
      this.nextBreakMonotonicMillis = now + breakDurationMillis + timingConfig().rangeValue(NEXT_BREAK_INTERVAL_SECTION, NEXT_BREAK_INTERVAL_KEY, MIN_NEXT_BREAK_INTERVAL_MINUTES, MAX_NEXT_BREAK_INTERVAL_MINUTES) * MILLIS_PER_MINUTE_NEXT_BREAK_INTERVAL;
      sg.ClientTraceLog.log(BREAK_TRACE_SECTION, "перерыв " + breakDurationMillis / MILLIS_PER_MINUTE_BREAK_TRACE + " мин");
      return true;
   }

   private void tickArmorScan() {
      if (this.armorScanActive) {
         if (!this.armorSearchSent) {
            if (System.currentTimeMillis() - this.armorActionAt >= this.searchDelayMillis) {
               minecraft.player.connection.sendCommand("ah search " + this.randomizeSearchCase(ARMOR_SEARCH_TEXT));
               this.armorSearchSent = true;
               this.armorActionAt = System.currentTimeMillis();
               this.pageLoadDelayMillis = this.randomPageLoadDelay();
            }
         } else if (minecraft.screen instanceof ContainerScreen && minecraft.player.containerMenu instanceof ChestMenu menu) {
            if (System.currentTimeMillis() - this.armorActionAt >= this.pageLoadDelayMillis) {
               boolean pageUnchanged = this.isPageUnchanged(menu);
               if (this.armorPagesScanned <= 0 || !pageUnchanged) {
                  for (Slot slot : menu.slots) {
                     if (slot.index <= 44) {
                        ItemStack stack = slot.getItem();
                        if (!stack.isEmpty()
                           && stack.getItem() != Items.GRAY_DYE
                           && !isShulkerBox(stack)) {
                           int armorIndex = armorIndex(stack);
                           if (armorIndex >= 0) {
                              String displayName = stack.getDisplayName().getString();
                              if (!displayName.contains(EXCLUDED_ARMOR_NAME_FRAGMENT)) {
                                 int protectionLevel = enchantmentLevel(stack, Enchantments.PROTECTION);
                                 boolean hasMending = enchantmentLevel(stack, Enchantments.MENDING) >= 1;
                                 if (hasMending) {
                                    String componentsText = BritvaClient.getStackComponentsText(stack);
                                    if (componentsText != null) {
                                       long price = BritvaClient.parseAuctionPrice(componentsText);
                                       if (price > 0L && price != INVALID_ARMOR_PRICE) {
                                          if (protectionLevel == 5) {
                                             this.protection5Prices.get(armorIndex).add(price);
                                          } else if (protectionLevel == 4) {
                                             this.protection4Prices.get(armorIndex).add(price);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  this.armorPagesScanned++;
                  if (this.armorPagesScanned >= this.scanPageLimit) {
                     this.finishArmorScan();
                  } else {
                     boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
                     int nextPageSlot = resourcePackAccepted ? 51 : 50;
                     this.clickSlot(menu, nextPageSlot);
                     this.armorActionAt = System.currentTimeMillis();
                     this.pageLoadDelayMillis = this.randomPageLoadDelay();
                  }
               } else if (this.unchangedPageCount <= 6) {
                  this.armorActionAt = System.currentTimeMillis();
                  this.pageLoadDelayMillis = this.randomPageLoadDelay();
               } else {
                  this.finishArmorScan();
               }
            }
         } else {
            if (System.currentTimeMillis() - this.armorActionAt > this.timeoutWithJitter(timingConfig().longValue(ARMOR_RECOVERY_SECTION, ARMOR_RECOVERY_KEY, DEFAULT_ARMOR_RECOVERY_MILLIS), this.armorActionAt)) {
               this.armorSearchSent = false;
               this.armorActionAt = System.currentTimeMillis();
               this.searchDelayMillis = this.randomActionDelay(RETRY_ARMOR_SEARCH_KEY, RETRY_ARMOR_SEARCH_DELAY_MILLIS, RETRY_ARMOR_SEARCH_JITTER_MILLIS);
            }
         }
      }
   }

   private void scheduleCloseCooldown() {
      this.pageViewDeadline = 0L;
      stageStartedAt = System.currentTimeMillis();
      this.searchDelayMillis = timingConfig().rangeValue(CLOSE_COOLDOWN_SECTION, CLOSE_COOLDOWN_KEY, MIN_CLOSE_COOLDOWN_MILLIS, MAX_CLOSE_COOLDOWN_MILLIS);
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   public void tickItemScan() {
      if (!this.shouldWaitForPause()) {
         if (this.waitingForAnarchy) {
            if (minecraft.player != null && minecraft.player.containerMenu != null) {
               minecraft.player.closeContainer();
            }

            if (this.anarchyWaitTimer.hasElapsedAtLeast(this.anarchyWaitMillis)) {
               this.waitingForAnarchy = false;
               stageStartedAt = System.currentTimeMillis();
               this.searchDelayMillis = this.randomActionDelay(AFTER_ANARCHY_SEARCH_KEY, AFTER_ANARCHY_SEARCH_DELAY_MILLIS, AFTER_ANARCHY_SEARCH_JITTER_MILLIS);
               stage = AutoSetup.Stage.SEARCH;
            }
         } else if (itemIndex >= this.itemsToScan.size()) {
            ClientChat.send(SCAN_COMPLETED_MESSAGE);
            if (sg.AutoBuyItemSettings.get().isEnabled(UNCONFIGURED_SCRAP_ITEM_NAME)) {
               ClientChat.send(UNCONFIGURED_SCRAP_MESSAGE);
            }

            if (sg.AutoBuyItemSettings.get().isEnabled(UNCONFIGURED_TRAP_ITEM_NAME)) {
               ClientChat.send(UNCONFIGURED_TRAP_MESSAGE);
            }

            stage = AutoSetup.Stage.DONE;
            BotSessionManager.getInstance().revokeCurrentModule(this);
         } else {
            Entry<String, Boolean> itemEntry = this.itemsToScan.get(itemIndex);
            String itemName = itemEntry.getKey();
            boolean unitPriced = itemEntry.getValue();
            switch (stage) {
               case SEARCH:
                  if (itemName.equals(SKIPPED_SCRAP_ITEM_NAME) || itemName.equals(SKIPPED_TRAP_ITEM_NAME)) {
                     itemIndex++;
                     return;
                  }

                  if (this.isEnchantedArmorName(itemName)) {
                     if (this.armorScanCompleted) {
                        itemIndex++;
                        return;
                     }

                     if (!sg.AutoBuyItemSettings.get().isEnabled(itemName)) {
                        itemIndex++;
                        return;
                     }

                     if (!this.hasEnabledEnchantedArmor()) {
                        itemIndex++;
                        return;
                     }

                     Object armorSession = BotSessionManager.getInstance().getCurrentOwnerKey();
                     if (isClaimedByAnotherSession(CHECK_ARMOR_CLAIM_KEY, armorSession)) {
                        itemIndex++;
                        return;
                     }

                     if (System.currentTimeMillis() - stageStartedAt < this.searchDelayMillis) {
                        return;
                     }

                     claimItem(SET_ARMOR_CLAIM_KEY, armorSession);
                     this.beginArmorScan();
                     return;
                  }

                  if (itemName.equals(SWORD_ITEM_NAME)) {
                     if (this.swordScanCompleted) {
                        itemIndex++;
                        return;
                     }

                     if (!sg.AutoBuyItemSettings.get().isEnabled(CHECK_ENABLED_SWORD_NAME)) {
                        itemIndex++;
                        return;
                     }

                     Object swordSession = BotSessionManager.getInstance().getCurrentOwnerKey();
                     if (isClaimedByAnotherSession(CHECK_SWORD_CLAIM_KEY, swordSession)) {
                        itemIndex++;
                        return;
                     }

                     if (System.currentTimeMillis() - stageStartedAt < this.searchDelayMillis) {
                        return;
                     }

                     claimItem(SET_SWORD_CLAIM_KEY, swordSession);
                     this.beginSwordScan();
                     return;
                  }

                  if (!sg.AutoBuyItemSettings.get().isEnabled(itemName)) {
                     itemIndex++;
                     return;
                  }

                  AutoSetup.ScanGroup group = AutoSetup.ScanGroup.groupForItemName(itemName);
                  if (group != null && this.completedGroups.contains(group.searchName)) {
                     itemIndex++;
                     return;
                  }

                  if (group == null || !group.alwaysBatch && group.enabledItemCount() <= 1) {
                     Object itemSession = BotSessionManager.getInstance().getCurrentOwnerKey();
                     if (isClaimedByAnotherSession(itemName, itemSession)) {
                        itemIndex++;
                        return;
                     }

                     if (System.currentTimeMillis() - stageStartedAt < this.searchDelayMillis) {
                        return;
                     }

                     claimItem(itemName, itemSession);
                     sg.ClientTraceLog.log(SINGLE_SEARCH_TRACE_SECTION, "ищу «" + itemName + "» (" + (itemIndex + 1) + "/" + this.itemsToScan.size() + ")");
                     this.resetItemPriceScan();
                     minecraft.player.connection.sendCommand("ah search " + this.randomizeSearchCase(itemName));
                     stageStartedAt = System.currentTimeMillis();
                     this.scheduleThoughtPause();
                     this.searchDelayMillis = this.randomActionDelay(SINGLE_SEARCH_DELAY_KEY, SINGLE_SEARCH_DELAY_MILLIS, SINGLE_SEARCH_JITTER_MILLIS);
                     stage = AutoSetup.Stage.WAIT_CONTAINER;
                     break;
                  }

                  Object groupSession = BotSessionManager.getInstance().getCurrentOwnerKey();
                  if (isClaimedByAnotherSession("@" + group.searchName, groupSession)) {
                     itemIndex++;
                     return;
                  }

                  if (System.currentTimeMillis() - stageStartedAt < this.searchDelayMillis) {
                     return;
                  }

                  claimItem("@" + group.searchName, groupSession);
                  this.beginGroupScan(group);
                  return;
               case WAIT_CONTAINER:
                  if (!(minecraft.screen instanceof ContainerScreen containerScreen)) {
                     if (System.currentTimeMillis() - stageStartedAt > this.timeoutWithJitter(timingConfig().longValue(SINGLE_RECOVERY_SECTION, SINGLE_RECOVERY_KEY, DEFAULT_SINGLE_RECOVERY_MILLIS), stageStartedAt)) {
                        stage = AutoSetup.Stage.SEARCH;
                        stageStartedAt = System.currentTimeMillis();
                        this.searchDelayMillis = this.randomActionDelay(RETRY_SINGLE_SEARCH_KEY, RETRY_SINGLE_SEARCH_DELAY_MILLIS, RETRY_SINGLE_SEARCH_JITTER_MILLIS);
                     }

                     return;
                  }

                  String title = containerScreen.getTitle().getString();
                  String parsedTitleItem = sg.AuctionItemNames.parseContainerTitle(title);
                  String detectedSpawnEggItem = null;
                  if (spawnEggForName(itemName) != null && minecraft.player.containerMenu instanceof ChestMenu spawnEggMenu) {
                     detectedSpawnEggItem = sg.AuctionItemNames.detectSpawnEggItem(spawnEggMenu.getContainer());
                  }

                  boolean matchesSearch = detectedSpawnEggItem != null
                     ? detectedSpawnEggItem.equalsIgnoreCase(itemName)
                     : parsedTitleItem != null && parsedTitleItem.equalsIgnoreCase(itemName);
                  if (matchesSearch) {
                     this.emptySearchAttempts = 0;
                     stage = AutoSetup.Stage.PARSE;
                  } else {
                     if (this.shouldWaitForPageView()) {
                        return;
                     }

                     minecraft.player.closeContainer();
                     stage = AutoSetup.Stage.SEARCH;
                     this.skipAfterEmptySearchAttempts(itemName);
                     this.scheduleCloseCooldown();
                  }
                  break;
               case PARSE:
                  if (!(minecraft.screen instanceof ContainerScreen parseContainerScreen)) {
                     stage = AutoSetup.Stage.SEARCH;
                     this.scheduleCloseCooldown();
                     return;
                  }

                  if (!(minecraft.player.containerMenu instanceof ChestMenu menu)) {
                     stage = AutoSetup.Stage.SEARCH;
                     this.scheduleCloseCooldown();
                     return;
                  }

                  Slot cheapestTotalSlot = null;
                  Slot cheapestUnitSlot = null;
                  double minimumTotalPrice = INITIAL_PAGE_MINIMUM_TOTAL_PRICE;
                  double minimumUnitPrice = INITIAL_PAGE_MINIMUM_UNIT_PRICE;
                  Item spawnEgg = spawnEggForName(itemName);

                  for (Slot slot : menu.slots) {
                     if (slot.index <= 44) {
                        ItemStack stack = slot.getItem();
                        if (!stack.isEmpty()
                           && stack.getItem() != Items.GRAY_DYE
                           && !isShulkerBox(stack)
                           && (spawnEgg == null || stack.getItem() == spawnEgg)) {
                           String displayName = stack.getDisplayName().getString();
                           if (!displayName.contains(SINGLE_EXCLUDED_NAME_FRAGMENT)) {
                              String componentsText = BritvaClient.getStackComponentsText(stack);
                              if (componentsText != null) {
                                 long totalPrice = BritvaClient.parseAuctionPrice(componentsText);
                                 if (totalPrice > 0L && totalPrice != INVALID_SINGLE_PRICE) {
                                    if (totalPrice < minimumTotalPrice) {
                                       minimumTotalPrice = totalPrice;
                                       cheapestTotalSlot = slot;
                                    }

                                    double unitPrice = (double)totalPrice / stack.getCount();
                                    if (unitPrice < minimumUnitPrice) {
                                       minimumUnitPrice = unitPrice;
                                       cheapestUnitSlot = slot;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (cheapestTotalSlot != null && (long)minimumTotalPrice < this.minimumTotalPrice) {
                     this.minimumTotalPrice = (long)minimumTotalPrice;
                  }

                  if (cheapestUnitSlot != null && minimumUnitPrice < this.minimumUnitPrice) {
                     this.minimumUnitPrice = minimumUnitPrice;
                  }

                  if (this.extraPagesRemaining > 0 && this.hasNextPage(menu)) {
                     this.extraPagesRemaining--;
                     this.clickNextPage(menu);
                     stageStartedAt = System.currentTimeMillis();
                     this.pageLoadDelayMillis = this.randomPageLoadDelay();
                     stage = AutoSetup.Stage.PAGE_WAIT;
                     return;
                  }

                  this.finishItemScan(itemName, unitPriced);
                  break;
               case PAGE_WAIT:
                  if (!(minecraft.screen instanceof ContainerScreen) || !(minecraft.player.containerMenu instanceof ChestMenu)) {
                     this.extraPagesRemaining = 0;
                     this.finishItemScan(itemName, unitPriced);
                     return;
                  }

                  if (System.currentTimeMillis() - stageStartedAt < this.pageLoadDelayMillis) {
                     return;
                  }

                  stage = AutoSetup.Stage.PARSE;
                  break;
               case NEXT:
                  if (this.shouldWaitForPageView()) {
                     return;
                  }

                  if (minecraft.player.containerMenu != null) {
                     minecraft.player.closeContainer();
                  }

                  itemIndex++;
                  this.emptySearchAttempts = 0;
                  stage = AutoSetup.Stage.SEARCH;
                  stageStartedAt = System.currentTimeMillis();
                  this.searchDelayMillis = this.randomActionDelay(AFTER_SINGLE_SEARCH_KEY, AFTER_SINGLE_SEARCH_DELAY_MILLIS, AFTER_SINGLE_SEARCH_JITTER_MILLIS);
                  this.advanceAnarchySwitchCounter();
               case DONE:
            }
         }
      }
   }

   private static void updateAnarchyNumberFromScoreboard() {
      if (!BossHealthOverlay.isHub && minecraft.level != null) {
         Scoreboard scoreboard = minecraft.level.getScoreboard();

         for (Objective objective : scoreboard.getObjectives()) {
            String objectiveTitle = objective.getDisplayName().getString();
            if (objectiveTitle.contains(SCOREBOARD_ANARCHY_MARKER)) {
               try {
                  int parsedAnarchyNumber = Integer.parseInt(objectiveTitle.split(SCOREBOARD_ANARCHY_DELIMITER)[1]);
                  if (parsedAnarchyNumber != anarchyNumber) {
                     anarchyNumber = parsedAnarchyNumber;
                  }
               } catch (NumberFormatException invalidAnarchyNumber) {
               }
               break;
            }
         }
      }
   }

   private void joinAnarchy(int anarchyNumber) {
      if (minecraft.player != null) {
         minecraft.player.connection.sendCommand("an" + anarchyNumber);
         this.anarchyWaitTimer.reset();
      }
   }

   private void handleSystemMessage(String message) {
      syncSessionState();
      if (sg.AfkTurnController.isAfkRejection(message)) {
         afkTurnActive = false;
         if (this.afkTurnController.start()) {
            this.waitingForAnarchy = true;
            this.anarchyWaitMillis = Math.max(this.anarchyWaitMillis, AFK_REJECTION_MIN_WAIT_MILLIS);
            this.anarchyWaitTimer.reset();
         }
      } else {
         if (message.contains(SERVER_FULL_MESSAGE_FRAGMENT) && message.endsWith(SERVER_FULL_MESSAGE_SUFFIX)) {
            Matcher anarchyMatcher = Pattern.compile(SERVER_ANARCHY_PATTERN).matcher(message);
            if (anarchyMatcher.find()) {
               int anarchyNumber = Integer.parseInt(anarchyMatcher.group(1));
               anarchyNumber = sg.AuctionPurchaseRules.nextAnarchy(anarchyNumber);
               this.joinAnarchy(anarchyNumber);
               this.waitingForAnarchy = true;
               this.anarchyWaitMillis = this.randomActionDelay(SERVER_FULL_ANCHOR_WAIT_KEY, SERVER_FULL_BASE_WAIT_MILLIS, SERVER_FULL_WAIT_JITTER_MILLIS);
               this.anarchyWaitTimer.reset();
               stage = AutoSetup.Stage.SEARCH;
            }
         }
      }
   }

   private int randomScanPageLimit() {
      long minPages = timingConfig().longValue(MIN_SCAN_PAGES_SECTION, MIN_SCAN_PAGES_KEY, DEFAULT_MIN_SCAN_PAGES);
      long maxPages = timingConfig().longValue(MAX_SCAN_PAGES_SECTION, MAX_SCAN_PAGES_KEY, DEFAULT_MAX_SCAN_PAGES);
      return maxPages <= minPages
         ? (int)Math.max(1L, minPages)
         : (int)(minPages + this.random.nextInt((int)(maxPages - minPages + 1L)));
   }

   private void shuffleItemsForScan() {
      List<Entry<String, Boolean>> shuffledItems = new ArrayList<>(sg.AuctionItemNames.UNIT_PRICED_ITEMS.entrySet());
      Collections.shuffle(shuffledItems, this.random);
      this.itemsToScan = shuffledItems;
      itemIndex = 0;
      this.completedGroups.clear();
      this.groupScanActive = false;
      this.scanPageLimit = this.randomScanPageLimit();
      this.pageViewDeadline = 0L;
      this.emptySearchAttempts = 0;
      sg.ClientTraceLog.log(
         SCAN_CYCLE_TRACE_SECTION, "круг: " + shuffledItems.size() + " позиций, занято другими " + itemClaims.size() + ", заявка живёт " + claimLifetimeMillis() / MILLIS_PER_MINUTE_CLAIM_TRACE + " мин"
      );
   }

   private boolean hasEnabledEnchantedArmor() {
      for (String armorName : enchantedArmorNames) {
         if (sg.AutoBuyItemSettings.get().isEnabled(armorName + " защита 4,починка")) {
            return true;
         }

         if (sg.AutoBuyItemSettings.get().isEnabled(armorName + " защита 5,починка")) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onOwnerGranted() {
      syncSessionState();
      resetScan();
      this.resetAnarchySwitchCounter();
      this.armorScanActive = false;
      this.armorScanCompleted = false;
      this.armorSearchSent = false;
      this.armorPagesScanned = 0;
      this.swordScanActive = false;
      this.swordScanCompleted = false;
      this.swordSearchSent = false;
      this.swordPagesScanned = 0;
      this.swordPrices.clear();
      this.groupScanActive = false;
      this.groupSearchSent = false;
      this.scanGroup = null;
      this.groupPagesScanned = 0;
      this.groupPrices.clear();
      this.completedGroups.clear();
      this.lastPageFingerprint = 0L;
      this.unchangedPageCount = 0;
      this.extraPagesRemaining = 0;
      this.minimumTotalPrice = OWNER_GRANTED_TOTAL_PRICE;
      this.minimumUnitPrice = OWNER_GRANTED_UNIT_PRICE;
   }

   public static void resetScan() {
      itemIndex = 0;
      stageStartedAt = 0L;
      stage = AutoSetup.Stage.SEARCH;
      afkTurnActive = false;
      afkTurnTimer.reset();
      beginAfkTurn();
      AutoSetup autoSetup = INSTANCE.get();
      if (autoSetup != null) {
         autoSetup.shuffleItemsForScan();
         autoSetup.scheduleStartPause();
      }
   }

   private static float clamp(float value, float minValue, float maxValue) {
      return Math.max(minValue, Math.min(maxValue, value));
   }

   private enum ScanGroup {
      SPHERES("Сферы", itemName -> itemName.startsWith("Сфера "), false),
      TALISMANS("Талисманы", itemName -> itemName.startsWith("Талисман "), false),
      CRUSHER_ARMOR("Броня Крушителя", AutoSetup.ScanGroup::isCrusherArmorName, false),
      MISTS("Мистик", itemName -> itemName.endsWith(" мист"), true);

      final String searchName;
      final boolean alwaysBatch;
      private final Predicate<String> itemNamePredicate;

      ScanGroup(String searchName, Predicate<String> itemNamePredicate, boolean alwaysBatch) {
         this.searchName = searchName;
         this.itemNamePredicate = itemNamePredicate;
         this.alwaysBatch = alwaysBatch;
      }

      private static boolean isCrusherArmorName(String itemName) {
         for (String armorName : AutoSetup.crusherArmorNames) {
            if (itemName.equals(armorName + " Крушителя")) {
               return true;
            }
         }

         return false;
      }

      static AutoSetup.ScanGroup groupForItemName(String itemName) {
         for (AutoSetup.ScanGroup group : values()) {
            if (group.itemNamePredicate.test(itemName)) {
               return group;
            }
         }

         return null;
      }

      List<String> itemNames() {
         List<String> names = new ArrayList<>();

         for (String itemName : sg.AuctionItemNames.UNIT_PRICED_ITEMS.keySet()) {
            if (this.itemNamePredicate.test(itemName)) {
               names.add(itemName);
            }
         }

         return names;
      }

      String matchItemName(ItemStack stack, String displayName, List<String> itemNames) {
         if (this == CRUSHER_ARMOR) {
            int armorIndex = AutoSetup.armorIndex(stack);
            return armorIndex < 0 ? null : AutoSetup.crusherArmorNames[armorIndex] + " Крушителя";
         }

         if (this == MISTS) {
            Item item = stack.getItem();
            if (item != Items.CAMPFIRE && item != Items.SOUL_CAMPFIRE) {
               return null;
            } else {
               String componentsText = BritvaClient.getStackComponentsText(stack);
               if (componentsText == null) {
                  return null;
               } else if (item == Items.SOUL_CAMPFIRE) {
                  return componentsText.contains("Легендарн") ? "Легендарный мист" : null;
               } else if (componentsText.contains("Богат")) {
                  return "Богатый мист";
               } else {
                  return componentsText.contains("Обычн") ? "Обычный мист" : null;
               }
            }
         } else {
            String longestMatch = null;
            String lowercaseDisplayName = displayName.toLowerCase();

            for (String itemName : itemNames) {
               if (lowercaseDisplayName.contains(itemName.toLowerCase())
                  && (longestMatch == null || itemName.length() > longestMatch.length())) {
                  longestMatch = itemName;
               }
            }

            return longestMatch;
         }
      }

      int enabledItemCount() {
         int enabledCount = 0;

         for (String itemName : this.itemNames()) {
            if (sg.AutoBuyItemSettings.get().isEnabled(itemName)) {
               enabledCount++;
            }
         }

         return enabledCount;
      }
   }

   private enum Stage {
      SEARCH,
      WAIT_CONTAINER,
      PARSE,
      PAGE_WAIT,
      NEXT,
      DONE;
   }

   private static final class State {
      int itemIndex;
      long stageStartedAt;
      AutoSetup.Stage stage = AutoSetup.Stage.SEARCH;
      boolean afkTurnActive;
      float afkTargetYaw;
      float afkTargetPitch;
      float afkStartYaw;
      float afkStartPitch;
      long afkTurnStartedAt;
      long afkTurnDurationMillis;
      Stopwatch afkTurnTimer;
      int anarchyNumber;
      long searchDelayMillis;
      long pageLoadDelayMillis;
      long timeoutJitterAnchor;
      long timeoutJitterMillis;
      int itemsSinceAnarchySwitch;
      int itemsPerAnarchySwitch;
      Stopwatch anarchyWaitTimer;
      boolean waitingForAnarchy;
      long anarchyWaitMillis;
      int afkCycleJitterMillis;
      sg.AfkTurnController afkTurnController;
      boolean armorScanActive;
      boolean armorScanCompleted;
      boolean armorSearchSent;
      int armorPagesScanned;
      long armorActionAt;
      List<List<Long>> protection4Prices;
      List<List<Long>> protection5Prices;
      boolean swordScanActive;
      boolean swordScanCompleted;
      boolean swordSearchSent;
      int swordPagesScanned;
      long swordActionAt;
      List<Long> swordPrices;
      boolean groupScanActive;
      boolean groupSearchSent;
      AutoSetup.ScanGroup scanGroup;
      long lastPageFingerprint;
      int unchangedPageCount;
      String groupSearchName;
      List<String> groupItemNames;
      int groupPagesScanned;
      int groupPageLimit;
      long groupActionAt;
      Map<String, List<Long>> groupPrices;
      Set<String> completedGroups;
      int extraPagesRemaining;
      long minimumTotalPrice;
      double minimumUnitPrice;
      long pageViewDeadline;
      List<Entry<String, Boolean>> itemsToScan;
      int emptySearchAttempts;
      int scanPageLimit;
      long pauseUntilMonotonicMillis;
      long nextBreakMonotonicMillis;
      int actionsSinceThoughtPause;
      int thoughtPauseEvery;
      private static final long DEFAULT_AFK_TURN_DURATION_MILLIS = 700L;
      private static final long DEFAULT_SEARCH_DELAY_MILLIS = 780L;
      private static final long DEFAULT_PAGE_LOAD_DELAY_MILLIS = 2080L;
      private static final long DEFAULT_ANARCHY_WAIT_MILLIS = 11080L;
      private static final long INITIAL_MINIMUM_TOTAL_PRICE = Long.MAX_VALUE;
      private static final double INITIAL_MINIMUM_UNIT_PRICE = Double.MAX_VALUE;

      private State() {
         this.afkTurnDurationMillis = DEFAULT_AFK_TURN_DURATION_MILLIS;
         this.afkTurnTimer = new Stopwatch();
         this.anarchyNumber = 1;
         this.searchDelayMillis = DEFAULT_SEARCH_DELAY_MILLIS;
         this.pageLoadDelayMillis = DEFAULT_PAGE_LOAD_DELAY_MILLIS;
         this.itemsPerAnarchySwitch = 15;
         this.anarchyWaitTimer = new Stopwatch();
         this.anarchyWaitMillis = DEFAULT_ANARCHY_WAIT_MILLIS;
         this.afkTurnController = new sg.AfkTurnController();
         this.protection4Prices = AutoSetup.createArmorPriceLists();
         this.protection5Prices = AutoSetup.createArmorPriceLists();
         this.swordPrices = new ArrayList<>();
         this.groupSearchName = "";
         this.groupItemNames = new ArrayList<>();
         this.groupPrices = new HashMap<>();
         this.completedGroups = new HashSet<>();
         this.minimumTotalPrice = INITIAL_MINIMUM_TOTAL_PRICE;
         this.minimumUnitPrice = INITIAL_MINIMUM_UNIT_PRICE;
         this.scanPageLimit = 5;
      }
   }
}
