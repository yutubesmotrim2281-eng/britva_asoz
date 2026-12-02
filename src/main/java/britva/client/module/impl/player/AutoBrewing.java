package britva.client.module.impl.player;

import baritone.api.utils.HumanPersona;
import baritone.api.utils.HumanTurn;
import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.TextSetting;
import britva.client.util.input.MouseSensitivityUtils;
import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.SteppedRotationHandler;
import britva.client.util.time.Stopwatch;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.InventoryTransferController;
import sg.BotConfigStore;
import sg.RandomizedInventoryClicks;
import sg.AuctionLotSelector;
import sg.AutomationTimingConfig;
import sg.BotAccountConfig;
import sg.BrewingStandLogic;
import sg.AfkTurnController;
import sg.SessionResourcePackState;
import sg.BrewingSupplyPlanner;

public class AutoBrewing extends Module {
   private static final Map<Object, AutoBrewing.State> sessionStates = new WeakHashMap<>();
   private static Object activeSessionKey;
   private int completedActions = 0;
   private int thoughtPauseEvery = 0;
   private long thoughtPauseUntilMonotonicMillis = 0L;
   private int emptyBalanceAttempts = 0;
   private int emptyBalanceMaxAttempts = 0;
   private long emptyBalanceCooldownUntilMonotonicMillis = 0L;
   public static sg.LazyValue<AutoBrewing> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoBrewing.class));
   private static final int че = 4;
   private static final int чи = 6;
   private static final int ч诶 = 6;
   private static final int ч6 = 10;
   private static final int чг = 3;
   private static final int[] BOTTLE_CRAFT_SLOTS = new int[]{4, 6, 8};
   private static final int[] BLAZE_POWDER_CRAFT_SLOTS = new int[]{5};
   private static final int[] SUGAR_CRAFT_SLOTS = new int[]{5};
   private static final int чл = 100000;
   private static final int чХ = -1073741824;
   private static final float ч弟 = 180.0F;
   private static final float чт = 20.0F;
   private static final int чЦ = 10;
   private static final float ч7 = 3.0F;
   private static final int чъ = 30;
   private static final int чя = 70;
   private static final double я = 8.5;
   private static final int чЭ = 4;
   private static final int чД = 2;
   private static final float чщ = 1.5F;
   private static final int intValue9 = 4;
   private static final long чр = 2000L;
   private static final int intValue7 = 64;
   private static final long чй = 60000L;
   private static final long чв = 4000L;
   private static final double Э = 256.0;
   private final ModeSetting recipeSetting;
   private final BooleanSetting autoBuySetting;
   private final BooleanSetting autoSellSetting;
   private final BooleanSetting autoInvisibilitySetting;
   public final TextSetting sellPriceSetting;
   public final TextSetting sellCountSetting;
   public final TextSetting glassPriceSetting;
   public final TextSetting blazeRodPriceSetting;
   public final TextSetting netherWartPriceSetting;
   public final TextSetting glowstonePriceSetting;
   public final TextSetting sugarCanePriceSetting;
   public final TextSetting magmaCreamPriceSetting;
   public final TextSetting redstonePriceSetting;
   public final TextSetting goldenCarrotPriceSetting;
   public final TextSetting fermentedSpiderEyePriceSetting;
   public final TextSetting glisteringMelonPriceSetting;
   public final TextSetting ghastTearPriceSetting;
   private Stopwatch actionTimer;
   private Stopwatch searchTimer;
   private int lastWaterUseTick;
   private int lastBottleProgressTick;
   private AutoBrewing.Aim aim;
   private long pendingInventorySyncAtMillis;
   private int observedWindowId;
   private long windowOpenedAtMillis;
   private long windowSettleDelayMillis;
   private long invisibilityRetryAtMillis;
   private long chestRetryAtMillis;
   private int chestWindowId;
   private Stopwatch sellOpenTimer;
   private EnumMap<AutoBrewing.Point, BlockPos> pointPositions;
   private AutoBrewing.BStandState standState;
   private AutoBrewing.BuyState buyState;
   private int balance;
   private String lastFailureReason;
   private String pendingEnvironmentReason;
   private long environmentMissingSinceMillis;
   private static final long longValue43 = 10000L;
   private static boolean previousPauseOnLostFocus;
   private static boolean pauseOptionCaptured;
   private AutoBrewing.Point pendingPoint;
   private BlockPos pendingPointPosition;
   private long pendingPointAtMillis;
   private BlockPos bottleProgressPosition;
   private int previousEmptyBottleCount;
   private int previousWaterBottleCount;
   private long bottleProgressAtMillis;
   private static final long longValue40 = 240000L;
   private static final int чх = 1035;
   private static final Map<Object, AutoBrewing.Signals> signalsBySession = Collections.synchronizedMap(new WeakHashMap<>());
   private static final Pattern purchaseMessagePattern = Pattern.compile(AutoBrewing.PURCHASE_MESSAGE_PATTERN, 66);
   private sg.AfkTurnController afkTurns;
   private Stopwatch storageTimer;
   private boolean needsStorageClear;
   private long storageClearUntilMillis;
   private String screenSignature;
   private long screenUnchangedSinceMillis;
   private boolean usingInvisibility;
   private Stopwatch invisibilityTimer;
   private AutoBrewing.SgStep sellStep;
   private Stopwatch sellWorkflowTimer;
   private long listingPrice;
   private int listingCount;
   private final Random random;
   private int splitClicksRemaining;
   private int splitWindowId;
   private int splitSourceSlot;
   private int splitDestinationSlot;
   private Stopwatch splitTimer;
   private boolean splitWholeStack;
   private boolean splitCursorReturnPending;
   private long sellThoughtPauseUntilMillis;
   private boolean sellThoughtStarted;
   Stopwatch storageRetryTimer;
   private Stopwatch purchaseTimer;
   private static final String UNAVAILABLE_STATUS = "нет данных";
   private static final String INVISIBILITY_STATUS = "пьёт инвиз";
   private static final String SELLING_STATUS = "продажа";
   private static final String BREWING_STATUS = "варит";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final long HIGH_PRICE_ROUNDING_THRESHOLD = 10000L;
   private static final String MODULE_NAME = "AutoBrewing";
   private static final String MODULE_DESCRIPTION = "Автоварка зелий";
   private static final String RECIPE_LABEL = "Зелье";
   private static final String AUTO_BUY_LABEL = "Автопокупка";
   private static final String AUTO_SELL_LABEL = "Автопродажа";
   private static final String AUTO_INVISIBILITY_LABEL = "Автоинвиз";
   private static final String SELL_UNIT_PRICE_LABEL = "Цена продажи 1шт";
   private static final String DEFAULT_SELL_UNIT_PRICE = "5000";
   private static final String SELL_COUNT_LABEL = "Кол-во для продажи";
   private static final String DEFAULT_SELL_COUNT = "1";
   private static final String GLASS_MAX_PRICE_LABEL = "Макс цена Стекла";
   private static final String BLAZE_ROD_MAX_PRICE_LABEL = "Макс цена Палки";
   private static final String NETHER_WART_MAX_PRICE_LABEL = "Макс цена Нароста";
   private static final String GLOWSTONE_MAX_PRICE_LABEL = "Макс цена Светопыли";
   private static final String SUGAR_CANE_MAX_PRICE_LABEL = "Макс цена Тростника";
   private static final String MAGMA_CREAM_MAX_PRICE_LABEL = "Макс цена Магмы";
   private static final String REDSTONE_MAX_PRICE_LABEL = "Макс цена Редстоуна";
   private static final String GOLDEN_CARROT_MAX_PRICE_LABEL = "Макс цена Моркови";
   private static final String SPIDER_EYE_MAX_PRICE_LABEL = "Макс цена Паучьего глаза";
   private static final String MELON_MAX_PRICE_LABEL = "Макс цена Арбуза";
   private static final String GHAST_TEAR_MAX_PRICE_LABEL = "Макс цена Слезы гаста";
   private static final int INITIAL_WATER_USE_TICK = -1073741824;
   private static final int INITIAL_BOTTLE_PROGRESS_TICK = -1073741824;
   private static final String POTION_SEARCH_ALIAS = "зелья";
   private static final String BREWING_SEARCH_ALIAS = "зельеварка";
   private static final String AUTO_POTION_SEARCH_ALIAS = "автопоушен";
   private static final String AUTO_BREW_SEARCH_ALIAS = "автозелье";
   private static final String SINGULAR_POTION_SEARCH_ALIAS = "зелье";
   private static final int MINIMUM_BALANCE = 100000;
   private static final String LOW_BALANCE_HUB_COMMAND = "hub";
   private static final String LOW_BALANCE_FAILURE_REASON = "Баланс ниже 100к, выхожу в хаб";
   private static final String AUCTION_COMMAND = "ah";
   private static final String AUCTION_WINDOW_TITLE = "Аукцион";
   private static final String STORAGE_WINDOW_TITLE = "Хранилище";
   private static final long STALLED_SCREEN_TIMEOUT_MILLIS = 240000L;
   private static final long PENDING_POINT_EXPIRY_MILLIS = 2500L;
   private static final String PENDING_CRAFTING_TABLE_FAILURE_REASON = "Не найден верстак рядом";
   private static final long INITIAL_RECENT_AUCTION_SEARCH_MILLIS = 2000L;
   private static final String STORAGE_FULL_CHAT_PREFIX = "[☃]";
   private static final String STORAGE_FULL_CHAT_FRAGMENT = ", освободите хранилище или арендуйте больше слотов на /ah rent!";
   private static final String MISSING_INVISIBILITY_REASON = "Нету инвиза";
   private static final String MISSING_RECIPE_MESSAGE = "§cНе выбран рецепт зелья";
   private static final double GLASS_STACK_SIZE = 64.0;
   private static final double BLAZE_ROD_STACK_SIZE = 64.0;
   private static final double POWDER_PER_BLAZE_ROD = 2.0;
   private static final double STAND_FUEL_COST_DIVISOR = 3.0;
   private static final double SUGAR_CANE_STACK_SIZE = 64.0;
   private static final double INGREDIENT_STACK_SIZE = 64.0;
   private static final double POTIONS_PER_BATCH = 3.0;
   private static final String COST_INGREDIENT_SEPARATOR = " + ";
   private static final String MISSING_INGREDIENT_PRICES_MESSAGE = "§cЗаполните цены ингредиентов для расчёта себестоимости";
   private static final double COST_MARKUP_MULTIPLIER = 1.1;
   private static final double APPLIED_COST_MARKUP_MULTIPLIER = 1.1;
   private static final long COST_ROUNDING_BIAS = 99L;
   private static final long COST_ROUNDING_DIVISOR = 100L;
   private static final long COST_ROUNDING_STEP = 100L;
   private static final double PROFIT_PERCENT_SCALE = 100.0;
   private static final String PROFIT_PERCENT_FORMAT = "%.1f";
   private static final String GLASS_COST_LABEL = "стекло";
   private static final String BLAZE_POWDER_COST_LABEL = "порошок";
   private static final String NETHER_WART_COST_LABEL = "нарост";
   private static final String GLOWSTONE_COST_LABEL = "светопыль";
   private static final String SUGAR_COST_LABEL = "сахар";
   private static final String MAGMA_CREAM_COST_LABEL = "магма";
   private static final String REDSTONE_COST_LABEL = "редстоун";
   private static final String GOLDEN_CARROT_COST_LABEL = "морковь";
   private static final String SPIDER_EYE_COST_LABEL = "глаз";
   private static final String MELON_COST_LABEL = "арбуз";
   private static final String GHAST_TEAR_COST_LABEL = "слеза";
   private static final int RESET_WATER_USE_TICK = -1073741824;
   private static final int RESET_BOTTLE_PROGRESS_TICK = -1073741824;
   private static final String MISSING_INVISIBILITY_NOTIFICATION = "Привет, выключил AutoBrew и вышел в /hub.\nУ тебя нету инвиза";
   private static final String MISSING_INVISIBILITY_HUB_REASON = "Нету инвиза, выхожу в хаб";
   private static final String MISSING_INVISIBILITY_HUB_COMMAND = "hub";
   private static final long INVISIBILITY_RETRY_LATENCY_PADDING_MILLIS = 350L;
   private static final String BALANCE_SCOREBOARD_PREFIX = "Монет: ";
   private static final String BALANCE_NUMBER_PATTERN = "[\\d,]+";
   private static final String BALANCE_THOUSANDS_SEPARATOR = ",";
   private static final String MISSING_BREWING_STANDS_REASON = "Нужно минимум 6 зельеварок в радиусе 4 блоков";
   private static final String MISSING_CRAFTING_TABLE_REASON = "Не найден верстак рядом";
   private static final String MISSING_WATER_REASON = "Не найдена вода рядом";
   private static final String MISSING_CHEST_REASON = "Не найден сундук рядом";
   private static final String SELL_WINDOW_TITLE_FRAGMENT = "Продажа:";
   private static final String SUSPICIOUS_WINDOW_TITLE_FRAGMENT = "Подозрительная";
   private static final String CONFIRM_WINDOW_TITLE_FRAGMENT = "Подтверждение";
   private static final String OPEN_AUCTION_WINDOW_TITLE = "Аукцион";
   private static final String OPEN_STORAGE_WINDOW_TITLE = "Хранилище";
   private static final long AUCTION_RECOGNITION_RECENT_SEARCH_MILLIS = 3600L;
   private static final long FAILED_FINISHED_STAND_BLOCK_MILLIS = 3000L;
   private static final long STAND_PLACEMENT_BLOCK_MILLIS = 15000L;
   private static final long STAND_INGREDIENT_TRANSFER_BLOCK_MILLIS = 15000L;
   private static final long FULL_CHEST_RETRY_MILLIS = 60000L;
   private static final String FULL_CHEST_MESSAGE = "Сундук полон — зелья складывать некуда, повторю через минуту";
   private static final String FULL_CHEST_TRACE_MESSAGE = "сундук полон — пауза 60 с";
   private static final String MISSING_SELL_PRICE_REASON = "Не задана цена продажи зелья";
   private static final String SLOT_DESCRIPTION_PREFIX = "слоты[";
   private static final String SLOT_DESCRIPTION_SEPARATOR = ",";
   private static final String SLOT_DESCRIPTION_VALUE_SEPARATOR = ":";
   private static final String SLOT_DESCRIPTION_SUFFIX = "]";
   private static final String NULL_SCREEN_DESCRIPTION = "null";
   private static final String FAILED_SCREEN_DESCRIPTION = "err";
   private static final String INVENTORY_DUMP_VALUE_SEPARATOR = "=";
   private static final String INVENTORY_DUMP_COUNT_SEPARATOR = "x";
   private static final String INVENTORY_DUMP_LABEL_PREFIX = "'";
   private static final String INVENTORY_DUMP_LABEL_SUFFIX = "' ";
   private static final String SELL_GUI_TITLE_FRAGMENT = "Продажа:";
   private static final String PAPER_CONFIRMATION_FRAGMENT = "Подтвердить";
   private static final String DYE_CONFIRMATION_FRAGMENT = "Подтвердить";
   private static final String UNKNOWN_BALANCE_START_REASON = "Не удалось определить количество монет на скорборде";
   private static final long UNKNOWN_BALANCE_RECENT_SEARCH_MILLIS = 3600L;
   private static final String UNKNOWN_BALANCE_AUCTION_REASON = "Не удалось определить количество монет на скорборде";
   private static final String SUSPICIOUS_CONFIRMATION_FRAGMENT = "Подозрительная";
   private static final String CONFIRMATION_FRAGMENT = "Подтверждение";
   private static final String OBFUSCATED_SUSPICIOUS_CONFIRMATION_FRAGMENT = "0X2z4Подозрительная цена!";
   private static final String SUSPICIOUS_CONFIRM_DELAY_FRAGMENT = "Подозрительная";
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final double AUCTION_STACK_PRICE_DIVISOR = 64.0;
   private static final String STORAGE_LOWERCASE_TITLE_FRAGMENT = "хранилище";
   private static final double STORAGE_CLOSE_DELAY_MILLIS = 500.0;
   private static final String AUCTION_REFRESH_FAILURE_REASON = "Не удалось обновить аукцион через звезду ада в 49 слоте";
   private static final long STAND_OPEN_TIMEOUT_MILLIS = 18000L;
   private static final String STAND_OPEN_FAILURE_REASON = "Не удалось открыть зельеварку, проверь доступ к стойке";
   private static final long ENVIRONMENT_WAIT_MILLIS = 10000L;
   private static final long ACTION_DELAY_BASE_MILLIS = 80L;
   private static final double ACTION_DELAY_TRIANGULAR_FACTOR = 0.5;
   private static final double ACTION_DELAY_RANGE_MILLIS = 120.0;
   private static final double ACTION_EXTRA_PAUSE_CHANCE = 0.04;
   private static final long ACTION_EXTRA_PAUSE_BASE_MILLIS = 150L;
   private static final long CLICK_DELAY_BASE_MILLIS = 70L;
   private static final double CLICK_DELAY_TRIANGULAR_FACTOR = 0.5;
   private static final double CLICK_DELAY_RANGE_MILLIS = 80.0;
   private static final long WINDOW_SETTLE_BASE_MILLIS = 110L;
   private static final double WINDOW_SETTLE_TRIANGULAR_FACTOR = 0.5;
   private static final double WINDOW_SETTLE_RANGE_MILLIS = 180.0;
   private static final long INVENTORY_SYNC_CLOSE_BASE_MILLIS = 100L;
   private static final long INVENTORY_SYNC_CLOSE_HASH_MULTIPLIER = -7046029254386353131L;
   private static final long INVENTORY_SYNC_CLOSE_JITTER_MODULUS = 81L;
   private static final long INVENTORY_SYNC_TIMEOUT_BASE_MILLIS = 250L;
   private static final long INVENTORY_SYNC_TIMEOUT_HASH_MULTIPLIER = -7046029254386353131L;
   private static final long INVENTORY_SYNC_TIMEOUT_JITTER_MODULUS = 451L;
   private static final long MIN_POINT_RETRY_MILLIS = 450L;
   private static final long POINT_RETRY_LATENCY_PADDING_MILLIS = 250L;
   private static final double INTERACTION_DISTANCE_SQUARED = 63.99;
   private static final float BLOCK_AIM_ANGULAR_TOLERANCE = 1.5F;
   private static final float YAW_QUARTER_TURN_OFFSET = 90.0F;
   private static final float STEPPED_AIM_YAW_RATE = 180.0F;
   private static final float STEPPED_AIM_PITCH_RATE = 20.0F;
   private static final double SMALL_ROTATION_THRESHOLD = 3.0;
   private static final float FLICK_TIME_DIVISOR = 1.5F;
   private static final float MIN_FLICK_YAW_CAP = 10.0F;
   private static final float MAX_FLICK_YAW_CAP = 35.0F;
   private static final float FLICK_PITCH_GAIN = 0.6F;
   private static final float MIN_FLICK_PITCH_CAP = 5.0F;
   private static final float MAX_FLICK_PITCH_CAP = 25.0F;
   private static final float SECONDARY_PITCH_TIME_FACTOR = 0.7F;
   private static final float MIN_AIM_PITCH = -90.0F;
   private static final float MAX_AIM_PITCH = 90.0F;
   private static final float RESUME_YAW_RATE = 180.0F;
   private static final float RESUME_PITCH_RATE = 20.0F;
   private static final float RELEASE_YAW_RATE = 180.0F;
   private static final float RELEASE_PITCH_RATE = 20.0F;
   private static final double EYE_MOVEMENT_RESAMPLE_DISTANCE_SQUARED = 0.09;
   private static final double BLOCK_SAMPLE_MIN_X = 0.25;
   private static final double BLOCK_SAMPLE_X_RANGE = 0.5;
   private static final double BLOCK_SAMPLE_MIN_Y = 0.25;
   private static final double BLOCK_SAMPLE_Y_RANGE = 0.5;
   private static final double BLOCK_SAMPLE_MIN_Z = 0.25;
   private static final double BLOCK_SAMPLE_Z_RANGE = 0.5;
   private static final double LOOK_RAY_DISTANCE = 8.5;
   private static final double MINIMUM_FLUID_HEIGHT = 0.2;
   private static final double WATER_SAMPLE_MIN_X = 0.25;
   private static final double WATER_SAMPLE_X_RANGE = 0.5;
   private static final double WATER_SAMPLE_MIN_HEIGHT_FRACTION = 0.3;
   private static final double WATER_SAMPLE_HEIGHT_RANGE = 0.4;
   private static final double WATER_SAMPLE_MIN_Z = 0.25;
   private static final double WATER_SAMPLE_Z_RANGE = 0.5;
   private static final float WATER_AIM_ANGULAR_TOLERANCE = 1.5F;
   private static final String UNKNOWN_ACCOUNT_LABEL = "?";
   private static final String TRACE_CHANNEL = "brew";
   private static final String NON_DIGIT_PATTERN = "\\D+";
   private static final long MAX_PARSED_INTEGER = 2147483647L;
   private static final long MIN_POINT_TIMEOUT_MILLIS = 900L;
   private static final long POINT_TIMEOUT_LATENCY_MULTIPLIER = 2L;
   private static final long POINT_TIMEOUT_LATENCY_PADDING_MILLIS = 300L;
   private static final long BOTTLE_PROGRESS_TIMEOUT_MILLIS = 2500L;
   private static final String WATER_FILL_FAILURE_REASON = "Не получается набрать воду, проверь доступ к воде";
   private static final String AUCTION_PAGE_PATTERN = "(\\d+)\\s*/\\s*(\\d+)";
   private static final String HIDDEN_SCOREBOARD_OWNER_PREFIX = "#";
   private static final String PURCHASE_MESSAGE_PATTERN = "вы успешно купили\\s+(.+?)\\s+x(\\d+)\\s+за\\s+\\$([\\d,]+)";

   private boolean isAutoSellEnabled() {
      sg.BotAccountConfig config = currentBotConfig();
      return config == null ? this.autoSellSetting.getValue() : config.brewSell;
   }

   private long pendingPointTimeoutMillis() {
      return Math.max(MIN_POINT_TIMEOUT_MILLIS, this.latencyMillis() * POINT_TIMEOUT_LATENCY_MULTIPLIER + POINT_TIMEOUT_LATENCY_PADDING_MILLIS);
   }

   @Override
   public void onOwnerGranted() {
      syncSession();
      super.onOwnerGranted();
      this.resetState();
   }

   private void observeContainerOpen() {
      if (mc.screen instanceof AbstractContainerScreen && mc.player != null) {
         int windowId = mc.player.containerMenu.containerId;
         if (windowId != this.observedWindowId) {
            if (windowId != this.chestWindowId) {
               this.chestWindowId = -1;
            }

            this.observedWindowId = windowId;
            this.windowOpenedAtMillis = System.currentTimeMillis();
            ThreadLocalRandom random = ThreadLocalRandom.current();
            this.windowSettleDelayMillis = WINDOW_SETTLE_BASE_MILLIS
               + Math.round((random.nextDouble() + random.nextDouble()) * WINDOW_SETTLE_TRIANGULAR_FACTOR * WINDOW_SETTLE_RANGE_MILLIS);
         }
      } else {
         this.observedWindowId = -1;
         this.chestWindowId = -1;
      }
   }

   private boolean isWrongPendingPoint(AutoBrewing.Point point) {
      if (this.pendingPoint == null) {
         return false;
      } else if (System.currentTimeMillis() - this.pendingPointAtMillis > this.pendingPointTimeoutMillis()) {
         this.clearPendingPoint();
         return false;
      } else {
         return this.pendingPoint != point || this.pendingPointPosition == null;
      }
   }

   private void setPendingPoint(AutoBrewing.Point point, BlockPos position) {
      this.pendingPoint = point;
      this.pendingPointPosition = position == null ? null : position.immutable();
      this.pendingPointAtMillis = System.currentTimeMillis();
   }

   private boolean finishInventorySync() {
      if (this.pendingInventorySyncAtMillis == 0L) {
         return true;
      }

      if (mc.player == null || mc.screen != null) {
         this.pendingInventorySyncAtMillis = 0L;
         return true;
      }

      if (mc.player.inventoryMenu.getCarried().isEmpty() && !sg.InventoryTransferController.hasPendingTransfer() && !this.isSplitting()) {
         long syncDelayMillis = INVENTORY_SYNC_CLOSE_BASE_MILLIS + Math.floorMod(this.pendingInventorySyncAtMillis * INVENTORY_SYNC_CLOSE_HASH_MULTIPLIER >>> 23, INVENTORY_SYNC_CLOSE_JITTER_MODULUS);
         if (System.currentTimeMillis() - this.pendingInventorySyncAtMillis < syncDelayMillis) {
            return false;
         }

         mc.player.connection.send(new ServerboundContainerClosePacket(mc.player.inventoryMenu.containerId));
         this.pendingInventorySyncAtMillis = 0L;
         this.actionTimer.reset();
         this.searchTimer.reset();
         this.sellOpenTimer.reset();
         this.storageTimer.reset();
         return false;
      } else {
         return false;
      }
   }

   private boolean tickAutoInvisibility() {
      if (!this.autoInvisibilitySetting.getValue()) {
         return false;
      }

      if (mc.player == null) {
         return false;
      }

      if (mc.player.hasEffect(MobEffects.INVISIBILITY)) {
         if (this.usingInvisibility) {
            this.setUsingMainHandItem(false);
            this.usingInvisibility = false;
         }

         this.invisibilityRetryAtMillis = 0L;
         return false;
      } else {
         int invisibilitySlot = this.findInvisibilitySlot();
         if (invisibilitySlot == -1) {
            if (this.usingInvisibility) {
               this.setUsingMainHandItem(false);
               this.usingInvisibility = false;
            }

            this.invisibilityRetryAtMillis = 0L;
            if (this.isInvisibilityRecipe()) {
               return false;
            }

            this.sendNotification(MISSING_INVISIBILITY_NOTIFICATION, MISSING_INVISIBILITY_HUB_REASON);
            mc.player.connection.sendCommand(MISSING_INVISIBILITY_HUB_COMMAND);
            BotSessionManager.getInstance().revokeCurrentModule(this);
            return true;
         } else if (mc.screen != null) {
            if (this.usingInvisibility) {
               this.setUsingMainHandItem(false);
               this.usingInvisibility = false;
            }

            this.closeAutomationContainer();
            this.invisibilityTimer.reset();
            return true;
         } else {
            if (!this.invisibilityTimer.hasElapsedCached(AutoBrewing::randomizedActionDelayMillis)) {
               return true;
            }

            Inventory inventory = mc.player.getInventory();
            if (invisibilitySlot >= 9) {
               mc.gameMode
                  .handleInventoryMouseClick(
                     mc.player.inventoryMenu.containerId, this.inventoryToPlayerMenuSlot(invisibilitySlot), inventory.selected, ClickType.SWAP, mc.player
                  );
               this.invisibilityTimer.reset();
               return true;
            }

            if (!this.finishInventorySync()) {
               this.invisibilityTimer.reset();
               return true;
            }

            if (inventory.selected != invisibilitySlot) {
               inventory.selected = invisibilitySlot;
               this.invisibilityTimer.reset();
               return true;
            }

            if (this.usingInvisibility && !mc.player.isUsingItem()) {
               long nowMillis = System.currentTimeMillis();
               if (this.invisibilityRetryAtMillis == 0L) {
                  this.invisibilityRetryAtMillis = nowMillis + this.latencyMillis() + INVISIBILITY_RETRY_LATENCY_PADDING_MILLIS;
                  this.setUsingMainHandItem(false);
               }

               if (nowMillis < this.invisibilityRetryAtMillis) {
                  return true;
               }
            }

            this.invisibilityRetryAtMillis = 0L;
            this.usingInvisibility = true;
            this.setUsingMainHandItem(true);
            if (!BotSessionManager.getInstance().isContextSwapped() && !mc.player.isUsingItem()) {
               mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }

            return true;
         }
      }
   }

   private static String itemPath(Item item) {
      try {
         return BuiltInRegistries.ITEM.getKey(item).getPath();
      } catch (Throwable registryFailure) {
         return null;
      }
   }

   private boolean settleCursor() {
      return sg.InventoryTransferController.returnCarriedStack(mc, this.actionTimer, this::canClick, this::stopWithReason);
   }

   private void saveSessionState(AutoBrewing.State state) {
      state.actionTimer = this.actionTimer;
      state.searchTimer = this.searchTimer;
      state.lastWaterUseTick = this.lastWaterUseTick;
      state.lastBottleProgressTick = this.lastBottleProgressTick;
      state.aim = this.aim;
      state.pendingInventorySyncAtMillis = this.pendingInventorySyncAtMillis;
      state.observedWindowId = this.observedWindowId;
      state.windowOpenedAtMillis = this.windowOpenedAtMillis;
      state.windowSettleDelayMillis = this.windowSettleDelayMillis;
      state.invisibilityRetryAtMillis = this.invisibilityRetryAtMillis;
      state.chestRetryAtMillis = this.chestRetryAtMillis;
      state.chestWindowId = this.chestWindowId;
      state.splitWholeStack = this.splitWholeStack;
      state.splitCursorReturnPending = this.splitCursorReturnPending;
      state.sellOpenTimer = this.sellOpenTimer;
      state.balance = this.balance;
      state.lastFailureReason = this.lastFailureReason;
      state.pendingEnvironmentReason = this.pendingEnvironmentReason;
      state.environmentMissingSinceMillis = this.environmentMissingSinceMillis;
      state.pendingPoint = this.pendingPoint;
      state.pendingPointPosition = this.pendingPointPosition;
      state.pendingPointAtMillis = this.pendingPointAtMillis;
      state.bottleProgressPosition = this.bottleProgressPosition;
      state.previousEmptyBottleCount = this.previousEmptyBottleCount;
      state.previousWaterBottleCount = this.previousWaterBottleCount;
      state.bottleProgressAtMillis = this.bottleProgressAtMillis;
      state.storageTimer = this.storageTimer;
      state.needsStorageClear = this.needsStorageClear;
      state.storageClearUntilMillis = this.storageClearUntilMillis;
      state.usingInvisibility = this.usingInvisibility;
      state.invisibilityTimer = this.invisibilityTimer;
      state.sellStep = this.sellStep;
      state.sellWorkflowTimer = this.sellWorkflowTimer;
      state.listingPrice = this.listingPrice;
      state.listingCount = this.listingCount;
      state.sellThoughtPauseUntilMillis = this.sellThoughtPauseUntilMillis;
      state.sellThoughtStarted = this.sellThoughtStarted;
      state.storageRetryTimer = this.storageRetryTimer;
      state.purchaseTimer = this.purchaseTimer;
      state.purchaseState = this.buyState;
      state.screenSignature = this.screenSignature;
      state.screenUnchangedSinceMillis = this.screenUnchangedSinceMillis;
      state.pointPositions = this.pointPositions;
      state.standState = this.standState;
      state.completedActions = this.completedActions;
      state.thoughtPauseEvery = this.thoughtPauseEvery;
      state.thoughtPauseUntilMonotonicMillis = this.thoughtPauseUntilMonotonicMillis;
      state.emptyBalanceAttempts = this.emptyBalanceAttempts;
      state.emptyBalanceMaxAttempts = this.emptyBalanceMaxAttempts;
      state.emptyBalanceCooldownUntilMonotonicMillis = this.emptyBalanceCooldownUntilMonotonicMillis;
      state.splitClicksRemaining = this.splitClicksRemaining;
      state.splitWindowId = this.splitWindowId;
      state.splitSourceSlot = this.splitSourceSlot;
      state.splitDestinationSlot = this.splitDestinationSlot;
      state.splitTimer = this.splitTimer;
      state.afkTurns = this.afkTurns;
   }

   private void openPointContainer(AutoBrewing.Point point) {
      BlockPos position = this.pointPosition(point);
      if (position != null) {
         if (this.pendingPoint != point || System.currentTimeMillis() - this.pendingPointAtMillis >= this.pendingPointRetryMillis()) {
            if (this.interactWithBlock(position)
               && (point == AutoBrewing.Point.Chest || point == AutoBrewing.Point.WorkBench)) {
               this.setPendingPoint(point, position);
            }
         }
      }
   }

   private int countMatchingPotionItems(ItemStack template, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      Inventory inventory = mc.player.getInventory();
      int total = 0;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)
            && ItemStack.isSameItemSameComponents(stack, template)) {
            total += stack.getCount();
         }
      }

      return total;
   }

   private String screenTitle() {
      try {
         return mc.screen == null ? NULL_SCREEN_DESCRIPTION : mc.screen.getTitle().getString();
      } catch (Throwable titleFailure) {
         return FAILED_SCREEN_DESCRIPTION;
      }
   }

   private sg.BrewingStandLogic.BrewView currentBrewView(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      sg.BrewingStandLogic.BrewView view = this.standState.currentView(recipe);
      if (view == null) {
         this.closeAutomationContainer();
      }

      return view;
   }

   private boolean isIngredientPriceVisible(Item item) {
      return this.autoBuySetting.getValue() && this.recipeUsesIngredient(this.selectedRecipe(), item);
   }

   private int findEmptyContainerSlot() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return -1;
      }

      int containerSlots = this.containerSlotCount();

      for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
         if (menu.getSlot(slotIndex).getItem().isEmpty()) {
            return slotIndex;
         }
      }

      return -1;
   }

   private int findPotionStack(sg.BrewingSupplyPlanner.PotionRecipe recipe, int minimumCount) {
      Inventory inventory = mc.player.getInventory();
      int fallbackSlot = -1;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)) {
            if (stack.getCount() >= minimumCount) {
               return inventorySlot;
            }

            if (fallbackSlot == -1) {
               fallbackSlot = inventorySlot;
            }
         }
      }

      return fallbackSlot;
   }

   private boolean isClientUnavailable() {
      return mc.player == null || mc.level == null || mc.gameMode == null;
   }

   private boolean checkBottleProgress(BlockPos waterPosition, sg.BrewingSupplyPlanner.InventoryState inventoryState) {
      int tick = BotSessionManager.getTickCount();
      if (tick - this.lastBottleProgressTick > 1) {
         this.resetBottleProgress();
      }

      this.lastBottleProgressTick = tick;
      if (inventoryState != null && waterPosition != null) {
         boolean positionChanged = !Objects.equals(this.bottleProgressPosition, waterPosition);
         boolean uninitialized = this.bottleProgressAtMillis == 0L || this.previousEmptyBottleCount < 0 || this.previousWaterBottleCount < 0;
         boolean bottlesChanged = !uninitialized
            && !positionChanged
            && sg.BrewingSupplyPlanner.needsBottleHandling(this.previousEmptyBottleCount, this.previousWaterBottleCount, inventoryState);
         if (!positionChanged && !uninitialized && !bottlesChanged) {
            if (System.currentTimeMillis() - this.bottleProgressAtMillis >= BOTTLE_PROGRESS_TIMEOUT_MILLIS) {
               this.stopWithReason(WATER_FILL_FAILURE_REASON);
               return false;
            } else {
               return true;
            }
         } else {
            this.bottleProgressPosition = waterPosition.immutable();
            this.previousEmptyBottleCount = inventoryState.emptyBottles;
            this.previousWaterBottleCount = inventoryState.waterBottles;
            this.bottleProgressAtMillis = System.currentTimeMillis();
            return true;
         }
      } else {
         this.resetBottleProgress();
         return true;
      }
   }

   private static void sendBrewChat(String message) {
      ClientChat.send("[AutoBrew] " + message);
   }

   private Rotation rotationTo(Vec3 target) {
      Vec3 eye = mc.player.getEyePosition(1.0F);
      double deltaX = target.x - eye.x;
      double deltaY = target.y - eye.y;
      double deltaZ = target.z - eye.z;
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - YAW_QUARTER_TURN_OFFSET;
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      return new Rotation(yaw, pitch);
   }

   private static long randomizedClickDelayMillis() {
      ThreadLocalRandom random = ThreadLocalRandom.current();
      return CLICK_DELAY_BASE_MILLIS + Math.round((random.nextDouble() + random.nextDouble()) * CLICK_DELAY_TRIANGULAR_FACTOR * CLICK_DELAY_RANGE_MILLIS);
   }

   private void applyClientSwing(InteractionResult result) {
      if (result instanceof InteractionResult.Success success
         && success.swingSource() == InteractionResult.SwingSource.CLIENT) {
         mc.player.swing(InteractionHand.MAIN_HAND);
      }
   }

   private void observeInventoryClick(Object packet) {
      if (packet instanceof ServerboundContainerClickPacket clickPacket) {
         if (mc.isSameThread() && mc.player != null && mc.screen == null) {
            if (clickPacket.getContainerId() == mc.player.inventoryMenu.containerId) {
               syncSession();
               this.pendingInventorySyncAtMillis = System.currentTimeMillis();
            }
         }
      }
   }

   private int findLargestPotionGroup(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      Inventory inventory = mc.player.getInventory();
      int bestSlot = -1;
      int bestCount = 0;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)) {
            int matchingCount = 0;

            for (int otherSlot = 0; otherSlot < inventory.items.size(); otherSlot++) {
               ItemStack otherStack = inventory.items.get(otherSlot);
               if (sg.BrewingSupplyPlanner.matchesFinalPotion(otherStack, recipe)
                  && ItemStack.isSameItemSameComponents(otherStack, stack)) {
                  matchingCount += otherStack.getCount();
               }
            }

            if (matchingCount > bestCount) {
               bestCount = matchingCount;
               bestSlot = inventorySlot;
            }
         }
      }

      return bestSlot;
   }

   private static sg.BotAccountConfig currentBotConfig() {
      try {
         String accountName = BotSessionManager.getInstance().getCurrentAccountName();
         return accountName == null ? null : sg.BotConfigStore.getInstance().find(accountName);
      } catch (Throwable configFailure) {
         return null;
      }
   }

   private boolean clearUnexpectedStandContents(
      BrewingStandMenu menu, sg.BrewingStandLogic.BrewView view, sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (view == null) {
         return false;
      }

      boolean unexpectedBottles = sg.BrewingStandLogic.isBlocked(view);
      if (unexpectedBottles
         && sg.InventoryTransferController.quickMoveBrewingSlots(
            mc,
            menu,
            this.actionTimer,
            bottle -> !bottle.isEmpty() && !sg.BrewingSupplyPlanner.isWaterBottle(bottle),
            0,
            1,
            2
         )) {
         return true;
      }

      if (sg.BrewingStandLogic.hasIncompatibleIngredient(view, recipe)
         || unexpectedBottles && !menu.getSlot(3).getItem().isEmpty()) {
         ItemStack ingredient = menu.getSlot(3).getItem();
         if (!ingredient.isEmpty()) {
            if (sg.InventoryTransferController.canStoreWholeStack(menu, mc.player.getInventory(), ingredient)) {
               sg.InventoryTransferController.quickMoveSlot(mc, menu, 3, this.actionTimer);
            } else {
               this.standState.blockStand(view.position, STAND_INGREDIENT_TRANSFER_BLOCK_MILLIS);
               this.closeAutomationContainer();
            }
         }

         return true;
      } else {
         return unexpectedBottles
            ? sg.InventoryTransferController.quickMoveBrewingSlots(mc, menu, this.actionTimer, bottle -> !bottle.isEmpty(), 0, 1, 2)
            : false;
      }
   }

   private String describePotionSlots(ItemStack template, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      Inventory inventory = mc.player.getInventory();
      StringBuilder description = new StringBuilder(SLOT_DESCRIPTION_PREFIX);
      boolean first = true;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)
            && ItemStack.isSameItemSameComponents(stack, template)) {
            if (!first) {
               description.append(SLOT_DESCRIPTION_SEPARATOR);
            }

            description.append(inventorySlot).append(SLOT_DESCRIPTION_VALUE_SEPARATOR).append(stack.getCount());
            first = false;
         }
      }

      description.append(SLOT_DESCRIPTION_SUFFIX);
      return description.toString();
   }

   private boolean shouldDepositPotions(sg.BrewingSupplyPlanner.InventoryState inventoryState, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      if (!this.isAutoSellEnabled() && inventoryState.finishedPotions > 0 && this.hasPoint(AutoBrewing.Point.Chest)) {
         if (System.currentTimeMillis() < this.chestRetryAtMillis) {
            return false;
         } else {
            return !this.hasTransferablePotion(recipe)
               ? false
               : inventoryState.finishedPotions >= 64 || !this.hasRoomForPotions(recipe);
         }
      } else {
         return false;
      }
   }

   @Override
   public void onOwnerRevoked() {
      syncSession();
      super.onOwnerRevoked();
      this.setUsingMainHandItem(false);
      this.resetState();
   }

   private boolean stopIfBalanceTooLow() {
      if (this.balance >= 0 && this.balance < MINIMUM_BALANCE) {
         this.sendCommand(LOW_BALANCE_HUB_COMMAND);
         this.stopWithReason(LOW_BALANCE_FAILURE_REASON);
         return true;
      } else {
         return false;
      }
   }

   private boolean tickStorageClear() {
      sg.AutomationTimingConfig config = timingConfig();
      if (mc.screen == null) {
         if (!this.finishInventorySync()) {
            return true;
         }

         if (this.storageTimer.hasElapsed(config.storageOpenDelayMillis(this.storageTimer), true)) {
            this.sendCommand(AUCTION_COMMAND);
         }

         return true;
      } else {
         if (!(mc.screen instanceof AbstractContainerScreen)) {
            return false;
         }

         String title = mc.screen.getTitle().getString();
         AbstractContainerMenu menu = mc.player.containerMenu;
         if (title.contains(AUCTION_WINDOW_TITLE)) {
            if (this.storageTimer.hasElapsed(config.storageOpenDelayMillis(this.storageTimer), true) && 46 < menu.slots.size()) {
               sg.RandomizedInventoryClicks.clickPickup(menu.containerId, 46);
            }

            return true;
         } else if (title.contains(STORAGE_WINDOW_TITLE)) {
            if (this.storageTimer.hasElapsed(config.storageStepDelayMillis(this.storageTimer), true) && 52 < menu.slots.size()) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, 52, 0, ClickType.PICKUP, mc.player);
               this.needsStorageClear = false;
               this.storageClearUntilMillis = System.currentTimeMillis() + config.storageClearDelayMillis(this.storageTimer);
               this.resetSellWorkflow();
               this.closeAutomationContainer();
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private boolean hasTransferablePotion(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      if (mc.player == null) {
         return false;
      }

      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe) && this.mayTransferPotion(stack)) {
            return true;
         }
      }

      return false;
   }

   private void resetBottleProgress() {
      this.bottleProgressPosition = null;
      this.previousEmptyBottleCount = -1;
      this.previousWaterBottleCount = -1;
      this.bottleProgressAtMillis = 0L;
   }

   private boolean isHumanizationPaused() {
      return this.thoughtPauseUntilMonotonicMillis > monotonicMillis();
   }

   private boolean hasEmptyInventorySlot() {
      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         if (inventory.getItem(inventorySlot).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private void closeAutomationContainer() {
      if (!sg.InventoryTransferController.hasPendingTransfer()) {
         if (!this.settleCursor() && !sg.InventoryTransferController.hasCarriedStack(mc)) {
            if (mc.player != null && mc.player.containerMenu == mc.player.inventoryMenu) {
               this.pendingInventorySyncAtMillis = 0L;
            }

            if (mc.player != null) {
               mc.player.closeContainer();
            }

            this.standState.clearOpenStand();
            this.clearPendingPoint();
            this.actionTimer.reset();
         }
      }
   }

   private boolean dispatchContainer(
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      sg.BrewingSupplyPlanner.InventoryState inventoryState,
      List<sg.BrewingStandLogic.BrewView> stands,
      sg.BrewingSupplyPlanner.RequireState requirements
   ) {
      if (mc.screen == null) {
         this.buyState.setConfirmationScreen(false);
         return false;
      }

      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu instanceof BrewingStandMenu) {
         this.clearPendingPoint();
         this.standState.finishOpening();
         this.tickBrewingStand(recipe, inventoryState);
         return true;
      }

      if (menu instanceof CraftingMenu) {
         if (this.isWrongPendingPoint(AutoBrewing.Point.WorkBench)) {
            this.closeAutomationContainer();
            return true;
         } else {
            this.tickCrafting(inventoryState, requirements);
            return true;
         }
      } else {
         if (!(mc.screen instanceof AbstractContainerScreen)) {
            return false;
         }

         String title = mc.screen.getTitle().getString();
         if (this.isAutoSellEnabled() && title.contains(SELL_WINDOW_TITLE_FRAGMENT)) {
            return false;
         }

         if (menu == mc.player.inventoryMenu) {
            return true;
         }

         this.recognizeChestContainer(menu);
         if (menu.containerId == this.chestWindowId) {
            if (!this.isAutoSellEnabled() && this.hasTransferablePotion(recipe)) {
               this.depositPotions(recipe);
            } else {
               this.closeAutomationContainer();
            }

            return true;
         } else if (!this.autoBuySetting.getValue() || !title.contains(SUSPICIOUS_WINDOW_TITLE_FRAGMENT) && !title.contains(CONFIRM_WINDOW_TITLE_FRAGMENT)) {
            this.buyState.setConfirmationScreen(false);
            if (!this.needsStorageClear || !title.contains(OPEN_AUCTION_WINDOW_TITLE) && !title.contains(OPEN_STORAGE_WINDOW_TITLE)) {
               if (sg.InventoryTransferController.isAuctionTitle(title)) {
                  if (!this.autoBuySetting.getValue()) {
                     this.closeAutomationContainer();
                     return true;
                  } else {
                     this.clearPendingPoint();
                     return this.tickAuctionPurchase();
                  }
               } else if (!this.autoBuySetting.getValue()
                  || !sg.InventoryTransferController.hasAuctionNavigationItem(menu) && !this.buyState.recognizesAuction(menu, AUCTION_RECOGNITION_RECENT_SEARCH_MILLIS)) {
                  if (this.isWrongPendingPoint(AutoBrewing.Point.Chest)) {
                     this.closeAutomationContainer();
                     return true;
                  } else {
                     this.closeAutomationContainer();
                     return true;
                  }
               } else {
                  this.clearPendingPoint();
                  return this.tickAuctionPurchase();
               }
            } else {
               return false;
            }
         } else {
            this.buyState.setConfirmationScreen(true);
            this.clearPendingPoint();
            return this.tickAuctionPurchase();
         }
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      syncSession();
      if (!this.isClientUnavailable() && this.standState.hasStands()) {
         Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
         sg.BrewingSupplyPlanner.PotionRecipe recipe = this.selectedRecipe();
         sg.BrewingSupplyPlanner.InventoryState inventoryState = sg.BrewingSupplyPlanner.scanInventory(
            mc.player.getInventory(), recipe, mc.player.containerMenu
         );
         List<sg.BrewingStandLogic.BrewView> stands = this.standState.views(recipe);
         sg.BrewingStandLogic.BrewView targetStand = this.standState
            .selectNextStand(recipe, inventoryState, stands);
         Map<BlockPos, sg.BrewingStandLogic.BrewView> standsByPosition = new HashMap<>();

         for (sg.BrewingStandLogic.BrewView stand : stands) {
            standsByPosition.putIfAbsent(stand.position, stand);
         }

         for (BlockPos position : this.standState.positions()) {
            sg.BrewingStandLogic.renderStand(
               camera, position, standsByPosition.get(position), targetStand
            );
         }
      }
   }

   private int containerSlotCount() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      return menu == null ? 0 : Math.max(menu.slots.size() - 36, 0);
   }

   private void clearPendingPoint() {
      this.pendingPoint = null;
      this.pendingPointPosition = null;
      this.pendingPointAtMillis = 0L;
   }

   private void recognizeChestContainer(AbstractContainerMenu menu) {
      if (menu.containerId != this.chestWindowId && this.isPendingPoint(AutoBrewing.Point.Chest)) {
         this.chestWindowId = menu.containerId;
         this.clearPendingPoint();
      }
   }

   private String humanizeSearchQuery(String itemKey, String query) {
      sg.AutomationTimingConfig config = timingConfig();
      if (config.humanizationEnabled() && query != null && !query.isEmpty()) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         String result = query;
         if (itemKey != null) {
            List<String> variants = config.searchVariants(itemKey);
            if (!variants.isEmpty() && random.nextDouble() < config.searchVariantChance()) {
               result = variants.get(random.nextInt(variants.size()));
            }
         }

         if (random.nextDouble() < config.typoChance()) {
            result = transposeSearchCharacters(result);
         }

         return result;
      } else {
         return query;
      }
   }

   private boolean tickSellWorkflow(Predicate<ItemStack> predicate, int unitPrice, int listingCount) {
      sg.AutomationTimingConfig config = timingConfig();
      switch (this.sellStep) {
         case OPEN:
            boolean fullListing = true;
            if (!this.hasStackWithCount(predicate, listingCount)) {
               int availableCount = this.largestMatchingStackCount(predicate);
               if (availableCount < 1) {
                  return true;
               }

               listingCount = availableCount;
               fullListing = false;
            }

            if (unitPrice <= 0) {
               return true;
            } else {
               this.listingCount = listingCount;
               this.listingPrice = this.humanizeListingPrice((long)unitPrice * listingCount, fullListing);
               this.beginSellThought();
               if (this.isSellThoughtPaused()) {
                  return false;
               } else if (this.isHumanizationPaused()) {
                  return false;
               } else {
                  if (!this.finishInventorySync()) {
                     return false;
                  }

                  if (this.sellOpenTimer.hasElapsed(config.openSellGuiDelayMillis(this.sellOpenTimer), true)) {
                     this.sendCommand("ah sellgui " + this.listingPrice);
                     this.sellWorkflowTimer.reset();
                     this.sellStep = AutoBrewing.SgStep.WAIT_OPEN;
                  }

                  return false;
               }
            }
         case WAIT_OPEN:
            if (this.sellWorkflowTimer.hasElapsed(config.sellOpenTimeoutMillis(), false)) {
               if (mc.screen != null) {
                  this.closeAutomationContainer();
               }

               this.sellStep = AutoBrewing.SgStep.OPEN;
               this.sellThoughtStarted = false;
               return false;
            }

            if (this.isSellGuiOpen()) {
               this.sellWorkflowTimer.reset();
               this.sellStep = AutoBrewing.SgStep.DELAY;
            }

            return false;
         case DELAY:
            if (!this.sellWorkflowTimer.hasElapsed(config.afterSellOpenDelayMillis(this.sellWorkflowTimer), false)) {
               return false;
            } else if (!this.isSellGuiOpen()) {
               this.sellStep = AutoBrewing.SgStep.OPEN;
               this.sellThoughtStarted = false;
               return false;
            } else {
               int emptySlots = this.countEmptyContainerSlots();
               int containerSlots = this.containerSlotCount();
               if (emptySlots < 1) {
                  this.closeAutomationContainer();
                  this.needsStorageClear = true;
                  this.storageTimer.reset();
                  this.sellStep = AutoBrewing.SgStep.OPEN;
                  this.sellThoughtStarted = false;
                  return false;
               }

               this.sellStep = AutoBrewing.SgStep.PLACE;
               return false;
            }
         case PLACE:
            if (!this.sellWorkflowTimer.hasElapsed(config.sellPlaceDelayMillis(this.sellWorkflowTimer), true)) {
               return false;
            } else if (!this.isSellGuiOpen()) {
               this.sellStep = AutoBrewing.SgStep.OPEN;
               this.sellThoughtStarted = false;
               return false;
            } else {
               AutoBrewing.Placed placement = this.placeSellStack(predicate, this.listingCount);
               if (placement == AutoBrewing.Placed.SPLITTING) {
                  this.splitTimer.reset();
                  this.sellStep = AutoBrewing.SgStep.SPLIT;
                  return false;
               }

               if (placement == AutoBrewing.Placed.NONE) {
                  this.sellStep = AutoBrewing.SgStep.CONFIRM;
                  this.sellWorkflowTimer.reset();
               }

               return false;
            }
         case SPLIT:
            if (!this.tickSplit(true)) {
               return false;
            }

            this.sellStep = AutoBrewing.SgStep.PLACE;
            this.sellWorkflowTimer.reset();
            return false;
         case CONFIRM:
            if (!this.sellWorkflowTimer.hasElapsed(config.sellConfirmDelayMillis(this.sellWorkflowTimer), true)) {
               return false;
            } else if (!this.isSellGuiOpen()) {
               this.sellStep = AutoBrewing.SgStep.OPEN;
               this.sellThoughtStarted = false;
               return false;
            } else {
               int confirmationSlot = this.findSellConfirmation();
               if (confirmationSlot == -1) {
                  this.closeAutomationContainer();
                  this.sellStep = AutoBrewing.SgStep.OPEN;
                  this.sellThoughtStarted = false;
                  return false;
               }

               mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, confirmationSlot, 0, ClickType.PICKUP, mc.player);
               this.sellStep = AutoBrewing.SgStep.OPEN;
               this.sellThoughtStarted = false;
               this.scheduleThoughtPause();
               return false;
            }
         default:
            return false;
      }
   }

   private boolean moveMatchingInventoryStack(int count, Predicate<ItemStack> predicate) {
      return sg.InventoryTransferController.fillOneSlot(mc, count, predicate, this.actionTimer, this::canClick, this::stopWithReason);
   }

   public AutoBrewing() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.recipeSetting = new ModeSetting(RECIPE_LABEL, sg.BrewingSupplyPlanner.PotionRecipe.STRENGTH.label, sg.BrewingSupplyPlanner.PotionRecipe.labels());
      this.autoBuySetting = new BooleanSetting(AUTO_BUY_LABEL, true);
      this.autoSellSetting = new BooleanSetting(AUTO_SELL_LABEL, false);
      this.autoInvisibilitySetting = new BooleanSetting(AUTO_INVISIBILITY_LABEL, false);
      this.sellPriceSetting = new TextSetting(SELL_UNIT_PRICE_LABEL, DEFAULT_SELL_UNIT_PRICE).numbersOnly().visibleWhen(this.autoSellSetting::getValue);
      this.sellCountSetting = new TextSetting(SELL_COUNT_LABEL, DEFAULT_SELL_COUNT).numbersOnly().visibleWhen(this.autoSellSetting::getValue);
      this.glassPriceSetting = new TextSetting(GLASS_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.GLASS)))
         .numbersOnly()
         .visibleWhen(this.autoBuySetting::getValue);
      this.blazeRodPriceSetting = new TextSetting(BLAZE_ROD_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.BLAZE_ROD)))
         .numbersOnly()
         .visibleWhen(this.autoBuySetting::getValue);
      this.netherWartPriceSetting = new TextSetting(NETHER_WART_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.NETHER_WART)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.NETHER_WART));
      this.glowstonePriceSetting = new TextSetting(GLOWSTONE_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.GLOWSTONE_DUST)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.GLOWSTONE_DUST));
      this.sugarCanePriceSetting = new TextSetting(SUGAR_CANE_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.SUGAR_CANE)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.SUGAR_CANE));
      this.magmaCreamPriceSetting = new TextSetting(MAGMA_CREAM_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.MAGMA_CREAM)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.MAGMA_CREAM));
      this.redstonePriceSetting = new TextSetting(REDSTONE_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.REDSTONE)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.REDSTONE));
      this.goldenCarrotPriceSetting = new TextSetting(GOLDEN_CARROT_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.GOLDEN_CARROT)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.GOLDEN_CARROT));
      this.fermentedSpiderEyePriceSetting = new TextSetting(SPIDER_EYE_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.FERMENTED_SPIDER_EYE)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.FERMENTED_SPIDER_EYE));
      this.glisteringMelonPriceSetting = new TextSetting(MELON_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.GLISTERING_MELON_SLICE)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.GLISTERING_MELON_SLICE));
      this.ghastTearPriceSetting = new TextSetting(GHAST_TEAR_MAX_PRICE_LABEL, Integer.toString(sg.BrewingSupplyPlanner.defaultMaxBuyPrice(Items.GHAST_TEAR)))
         .numbersOnly()
         .visibleWhen(() -> this.isIngredientPriceVisible(Items.GHAST_TEAR));
      this.actionTimer = new Stopwatch();
      this.searchTimer = new Stopwatch();
      this.lastWaterUseTick = INITIAL_WATER_USE_TICK;
      this.lastBottleProgressTick = INITIAL_BOTTLE_PROGRESS_TICK;
      this.aim = new AutoBrewing.Aim();
      this.observedWindowId = -1;
      this.chestWindowId = -1;
      this.sellOpenTimer = new Stopwatch();
      this.pointPositions = new EnumMap<>(AutoBrewing.Point.class);
      this.standState = new AutoBrewing.BStandState();
      this.buyState = new AutoBrewing.BuyState();
      this.lastFailureReason = "";
      this.pendingEnvironmentReason = "";
      this.environmentMissingSinceMillis = 0L;
      this.previousEmptyBottleCount = -1;
      this.previousWaterBottleCount = -1;
      this.afkTurns = new sg.AfkTurnController();
      this.storageTimer = new Stopwatch();
      this.screenSignature = "";
      this.screenUnchangedSinceMillis = 0L;
      this.usingInvisibility = false;
      this.invisibilityTimer = new Stopwatch();
      this.sellStep = AutoBrewing.SgStep.OPEN;
      this.sellWorkflowTimer = new Stopwatch();
      this.listingPrice = 0L;
      this.listingCount = 1;
      this.random = new Random();
      this.splitClicksRemaining = 0;
      this.splitWindowId = -1;
      this.splitSourceSlot = -1;
      this.splitDestinationSlot = -1;
      this.splitTimer = new Stopwatch();
      this.sellThoughtPauseUntilMillis = 0L;
      this.sellThoughtStarted = false;
      this.storageRetryTimer = new Stopwatch();
      this.purchaseTimer = new Stopwatch();
      this.setSessionScoped(true);
      this.addSettings(
         this.recipeSetting,
         this.autoSellSetting,
         this.autoInvisibilitySetting,
         this.sellPriceSetting,
         this.sellCountSetting,
         this.glassPriceSetting,
         this.blazeRodPriceSetting,
         this.netherWartPriceSetting,
         this.glowstonePriceSetting,
         this.sugarCanePriceSetting,
         this.magmaCreamPriceSetting,
         this.redstonePriceSetting,
         this.goldenCarrotPriceSetting,
         this.fermentedSpiderEyePriceSetting,
         this.glisteringMelonPriceSetting,
         this.ghastTearPriceSetting
      );
      this.addSearchAliases(POTION_SEARCH_ALIAS, BREWING_SEARCH_ALIAS, AUTO_POTION_SEARCH_ALIAS, AUTO_BREW_SEARCH_ALIAS, SINGULAR_POTION_SEARCH_ALIAS);
   }

   private long pendingPointRetryMillis() {
      return Math.max(MIN_POINT_RETRY_MILLIS, this.latencyMillis() + POINT_RETRY_LATENCY_PADDING_MILLIS);
   }

   private static sg.AutomationTimingConfig timingConfig() {
      return sg.AutomationTimingConfig.getInstance();
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isSend()) {
         this.observeInventoryClick(event.getPacket());
      } else if (event.getPacket() instanceof ClientboundLevelEventPacket levelEvent) {
         if (levelEvent.getType() == 1035 && !levelEvent.isGlobalEvent()) {
            Queue<BlockPos> finishedPositions = sessionSignals(BotSessionManager.getInstance().getCurrentOwnerKey()).finishedStandPositions;
            if (finishedPositions.size() < 256) {
               finishedPositions.add(levelEvent.getPos().immutable());
            }
         }
      } else if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
         String message = chatPacket.content().getString();
         AutoBrewing.Signals signals = sessionSignals(BotSessionManager.getInstance().getCurrentOwnerKey());
         if (message.startsWith(STORAGE_FULL_CHAT_PREFIX) && message.contains(STORAGE_FULL_CHAT_FRAGMENT)) {
            signals.storageFull = true;
         } else if (sg.AfkTurnController.isAfkRejection(message)) {
            signals.afkRejected = true;
         } else {
            Matcher purchaseMatcher = purchaseMessagePattern.matcher(message);
            if (purchaseMatcher.find()) {
               if (this.parseNonnegativeInt(purchaseMatcher.group(2)) > 0) {
                  signals.purchasedItemLabel = purchaseMatcher.group(1).trim();
               }
            }
         }
      }
   }

   private boolean tickPendingPurchase() {
      if (this.buyState.hasFailure()) {
         this.stopWithReason(this.buyState.failureReason());
         return true;
      }

      AutoBrewing.BuyTask task = this.buyState.peekTask();
      if (task == null && !this.buyState.hasPendingPurchase()) {
         return false;
      }

      if (this.buyState.awaitPurchase()) {
         if (this.buyState.hasFailure()) {
            this.stopWithReason(this.buyState.failureReason());
         }

         return true;
      } else if (this.buyState.hasFailure()) {
         this.stopWithReason(this.buyState.failureReason());
         return true;
      } else {
         task = this.buyState.peekTask();
         return this.buyState.awaitsStableInventory(task);
      }
   }

   private void resumeAimRotation() {
      if (mc.player != null && ownsAimRotation()) {
         SteppedRotationHandler.aim(new Rotation(mc.player), RESUME_YAW_RATE, RESUME_PITCH_RATE, randomRotationDurationTicks(), 10);
      }
   }

   private AutoBrewing.Placed placeSellStack(Predicate<ItemStack> predicate, int listingCount) {
      this.splitClicksRemaining = 0;
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return AutoBrewing.Placed.NONE;
      }

      if (!menu.getCarried().isEmpty()) {
         return AutoBrewing.Placed.NONE;
      }

      Inventory inventory = mc.player.getInventory();
      int windowId = menu.containerId;
      int destinationSlot = this.findEmptyContainerSlot();
      if (destinationSlot == -1) {
         return AutoBrewing.Placed.NONE;
      }

      int emptyInventorySlots = 0;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         if (inventory.getItem(inventorySlot).isEmpty()) {
            emptyInventorySlots++;
         }
      }

      int sourceInventorySlot = -1;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (!stack.isEmpty()
            && predicate.test(stack)
            && stack.getCount() >= listingCount) {
            sourceInventorySlot = inventorySlot;
            break;
         }
      }

      if (sourceInventorySlot == -1) {
         return AutoBrewing.Placed.NONE;
      }

      int sourceCount = inventory.getItem(sourceInventorySlot).getCount();
      int itemsToPlace = listingCount;
      int sourceMenuSlot = this.inventoryToContainerSlot(sourceInventorySlot);
      if (sourceMenuSlot == -1) {
         return AutoBrewing.Placed.NONE;
      }

      if (itemsToPlace >= sourceCount) {
         mc.gameMode.handleInventoryMouseClick(windowId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
         if (menu.getCarried().isEmpty()) {
            return AutoBrewing.Placed.NONE;
         }

         this.splitClicksRemaining = 1;
         this.splitWholeStack = true;
         this.splitCursorReturnPending = false;
         this.splitWindowId = windowId;
         this.splitSourceSlot = sourceMenuSlot;
         this.splitDestinationSlot = destinationSlot;
         return AutoBrewing.Placed.SPLITTING;
      } else {
         if (emptyInventorySlots < 1) {
            return AutoBrewing.Placed.NONE;
         }

         mc.gameMode.handleInventoryMouseClick(windowId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
         if (menu.getCarried().isEmpty()) {
            return AutoBrewing.Placed.NONE;
         }

         if (timingConfig().humanizationEnabled()) {
            this.splitClicksRemaining = itemsToPlace;
            this.splitWholeStack = false;
            this.splitCursorReturnPending = false;
            this.splitWindowId = windowId;
            this.splitSourceSlot = sourceMenuSlot;
            this.splitDestinationSlot = destinationSlot;
            return AutoBrewing.Placed.SPLITTING;
         }

         for (int clickIndex = 0; clickIndex < itemsToPlace; clickIndex++) {
            mc.gameMode.handleInventoryMouseClick(windowId, destinationSlot, 1, ClickType.PICKUP, mc.player);
         }

         mc.gameMode.handleInventoryMouseClick(windowId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
         return AutoBrewing.Placed.DONE;
      }
   }

   private void releaseAimRotation() {
      if (mc.player != null && ownsAimRotation()) {
         SteppedRotationHandler.aim(new Rotation(mc.player), RELEASE_YAW_RATE, RELEASE_PITCH_RATE, 0, 10);
      }
   }

   private boolean aimAt(Vec3 target) {
      if (!this.finishInventorySync()) {
         return false;
      }

      this.aim.lastAimTick = BotSessionManager.getTickCount();
      float previousYaw = mc.player.getYRot();
      float previousPitch = mc.player.getXRot();
      SteppedRotationHandler.aim(this.humanizeRotation(this.rotationTo(target)), STEPPED_AIM_YAW_RATE, STEPPED_AIM_PITCH_RATE, randomRotationDurationTicks(), 10);
      return mc.player.getYRot() == previousYaw && mc.player.getXRot() == previousPitch;
   }

   private boolean isLookingAtWater() {
      Vec3 eye = mc.player.getEyePosition();
      Vec3 rayEnd = eye.add(
         mc.player.calculateViewVector(mc.player.getXRot(), mc.player.getYRot()).scale(mc.player.blockInteractionRange())
      );
      BlockHitResult hit = mc.level
         .clip(new ClipContext(eye, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, mc.player));
      return hit.getType() == HitResult.Type.BLOCK
         && mc.level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
   }

   private boolean splitInventoryStack(int sourceInventorySlot, int count) {
      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         return false;
      }

      Inventory inventory = mc.player.getInventory();
      int windowId = mc.player.inventoryMenu.containerId;
      int sourceMenuSlot = this.inventoryToPlayerMenuSlot(sourceInventorySlot);
      if (sourceMenuSlot == -1) {
         return false;
      }

      ItemStack stack = inventory.getItem(sourceInventorySlot);
      if (stack.isEmpty()) {
         return false;
      }

      int sourceCount = stack.getCount();
      if (count >= sourceCount) {
         return false;
      }

      int emptyMenuSlot = -1;
      int unusedSecondaryEmptySlot = -1;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         int menuSlot = this.inventoryToPlayerMenuSlot(inventorySlot);
         if (menuSlot != -1
            && inventory.getItem(inventorySlot).isEmpty()
            && menuSlot != sourceMenuSlot) {
            emptyMenuSlot = menuSlot;
            break;
         }
      }

      if (emptyMenuSlot == -1) {
         return false;
      }

      mc.gameMode.handleInventoryMouseClick(windowId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
      if (mc.player.containerMenu.getCarried().isEmpty()) {
         return false;
      }

      if (timingConfig().humanizationEnabled()) {
         this.splitClicksRemaining = count;
         this.splitWholeStack = false;
         this.splitCursorReturnPending = false;
         this.splitWindowId = windowId;
         this.splitSourceSlot = sourceMenuSlot;
         this.splitDestinationSlot = emptyMenuSlot;
         this.splitTimer.reset();
         this.actionTimer.reset();
         return true;
      }

      for (int clickIndex = 0; clickIndex < count; clickIndex++) {
         mc.gameMode.handleInventoryMouseClick(windowId, emptyMenuSlot, 1, ClickType.PICKUP, mc.player);
      }

      mc.gameMode.handleInventoryMouseClick(windowId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
      return true;
   }

   private boolean recipeUsesIngredient(sg.BrewingSupplyPlanner.PotionRecipe recipe, Item item) {
      if (recipe != null && item != null) {
         Item purchasedItem = this.purchasedIngredient(item);

         for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
            if (this.purchasedIngredient(recipe.ingredientAt(stageIndex)) == purchasedItem) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int countEmptyContainerSlots() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return 0;
      }

      int containerSlots = this.containerSlotCount();
      int emptySlots = 0;

      for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
         if (menu.getSlot(slotIndex).getItem().isEmpty()) {
            emptySlots++;
         }
      }

      return emptySlots;
   }

   private boolean canRunAfkTurn() {
      if (mc.screen != null) {
         return false;
      } else {
         return this.sellStep == AutoBrewing.SgStep.OPEN && !this.isSplitting() ? !this.needsStorageClear && !this.hasPendingInteraction() : false;
      }
   }

   private static void trace(String message) {
      sg.ClientTraceLog.log(TRACE_CHANNEL, currentAccountName() + ": " + message);
   }

   private void sendCommand(String command) {
      if (mc.player != null && mc.player.connection != null) {
         mc.player.connection.sendCommand(command);
      }
   }

   private void beginSellThought() {
      if (!this.sellThoughtStarted) {
         this.sellThoughtStarted = true;
         this.sellThoughtPauseUntilMillis = 0L;
      }
   }

   private boolean isSellGuiOpen() {
      if (!(mc.screen instanceof AbstractContainerScreen)) {
         return false;
      }

      try {
         String title = mc.screen.getTitle().getString();
         return title != null && title.contains(SELL_GUI_TITLE_FRAGMENT);
      } catch (Throwable titleFailure) {
         return false;
      }
   }

   private String ingredientLabel(Item item) {
      if (item == Items.GLASS) {
         return GLASS_COST_LABEL;
      } else if (item == Items.BLAZE_ROD || item == Items.BLAZE_POWDER) {
         return BLAZE_POWDER_COST_LABEL;
      } else if (item == Items.NETHER_WART) {
         return NETHER_WART_COST_LABEL;
      } else if (item == Items.GLOWSTONE_DUST) {
         return GLOWSTONE_COST_LABEL;
      } else if (item == Items.SUGAR || item == Items.SUGAR_CANE) {
         return SUGAR_COST_LABEL;
      } else if (item == Items.MAGMA_CREAM) {
         return MAGMA_CREAM_COST_LABEL;
      } else if (item == Items.REDSTONE) {
         return REDSTONE_COST_LABEL;
      } else if (item == Items.GOLDEN_CARROT) {
         return GOLDEN_CARROT_COST_LABEL;
      } else if (item == Items.FERMENTED_SPIDER_EYE) {
         return SPIDER_EYE_COST_LABEL;
      } else if (item == Items.GLISTERING_MELON_SLICE) {
         return MELON_COST_LABEL;
      } else {
         return item == Items.GHAST_TEAR ? GHAST_TEAR_COST_LABEL : item.toString();
      }
   }

   private boolean tickStandOpening() {
      if (!this.standState.isOpening()) {
         return false;
      }

      if (mc.player.containerMenu instanceof BrewingStandMenu) {
         this.standState.finishOpening();
         return false;
      }

      BlockPos position = this.standState.openingPosition();
      if (position == null) {
         this.standState.clearOpening();
         return false;
      }

      if (this.standState.openingElapsedMillis() >= STAND_OPEN_TIMEOUT_MILLIS) {
         this.standState.clearOpening();
         this.stopWithReason(STAND_OPEN_FAILURE_REASON);
         return true;
      }

      if (this.standState.canRetryOpening() && this.canClick()) {
         if (this.interactWithBlock(position)) {
            this.standState.recordOpeningClick();
         }

         return true;
      } else {
         return true;
      }
   }

   private int maxBuyPrice(TextSetting setting, Item item) {
      int parsedPrice = this.parseNonnegativeInt(setting.getValue());
      return parsedPrice >= 0 ? parsedPrice : sg.BrewingSupplyPlanner.defaultMaxBuyPrice(item);
   }

   private boolean isSellThoughtPaused() {
      return System.currentTimeMillis() < this.sellThoughtPauseUntilMillis;
   }

   private void returnSplitCursor() {
      AbstractContainerMenu menu = mc.player == null ? null : mc.player.containerMenu;
      if (menu != null && menu.containerId == this.splitWindowId) {
         if (!menu.getCarried().isEmpty()) {
            int sourceSlot = this.splitSourceSlot;
            if (sourceSlot >= 0 && sourceSlot < menu.slots.size()) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
            }
         }
      }
   }

   private static int randomRotationDurationTicks() {
      return ThreadLocalRandom.current().nextInt(30, 71);
   }

   private void closeStalledScreen() {
      String signature = mc.screen == null ? "" : mc.screen.getClass().getSimpleName() + "|" + mc.screen.getTitle().getString();
      if (!signature.equals(this.screenSignature)) {
         this.screenSignature = signature;
         this.screenUnchangedSinceMillis = System.currentTimeMillis();
      } else if (!signature.isEmpty()) {
         if (this.screenUnchangedSinceMillis == 0L) {
            this.screenUnchangedSinceMillis = System.currentTimeMillis();
         } else if (System.currentTimeMillis() - this.screenUnchangedSinceMillis >= STALLED_SCREEN_TIMEOUT_MILLIS) {
            trace("окно «" + signature + "» висит 4 мин без изменений — закрываю");
            this.setUsingMainHandItem(false);
            this.usingInvisibility = false;
            if (mc.player != null) {
               mc.player.closeContainer();
            }

            this.screenSignature = "";
            this.screenUnchangedSinceMillis = System.currentTimeMillis();
         }
      }
   }

   @Override
   protected void onDisabled() {
      syncSession();
      super.onDisabled();
      if (pauseOptionCaptured && mc.options != null) {
         mc.options.pauseOnLostFocus = previousPauseOnLostFocus;
         pauseOptionCaptured = false;
      }

      this.resetState();
   }

   private void readBalance() {
      this.balance = -1;
      Scoreboard scoreboard = mc.level != null ? mc.level.getScoreboard() : null;
      if (scoreboard != null) {
         Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
         if (objective != null) {
            List<PlayerScoreEntry> visibleScores = scoreboard.listPlayerScores(objective)
               .stream()
               .filter(scoreEntry -> !scoreEntry.owner().startsWith(HIDDEN_SCOREBOARD_OWNER_PREFIX))
               .toList();
            List<PlayerScoreEntry> reversedScores = new ArrayList<>(visibleScores);
            Collections.reverse(reversedScores);

            for (PlayerScoreEntry score : reversedScores) {
               PlayerTeam team = scoreboard.getPlayersTeam(score.owner());
               if (team != null) {
                  String line = PlayerTeam.formatNameForTeam(
                        team, Component.literal(score.owner())
                     )
                     .getString();
                  if (line.contains(BALANCE_SCOREBOARD_PREFIX)) {
                     Matcher balanceMatcher = Pattern.compile(BALANCE_NUMBER_PATTERN).matcher(line);
                     if (balanceMatcher.find()) {
                        try {
                           this.balance = Integer.parseInt(balanceMatcher.group().replace(BALANCE_THOUSANDS_SEPARATOR, ""));
                        } catch (NumberFormatException balanceParseFailure) {
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean rayHitsBlock(Vec3 start, Vec3 end, BlockPos position) {
      BlockHitResult hit = mc.level
         .clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
      return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(position);
   }

   private static boolean ownsAimRotation() {
      SteppedRotationHandler rotationHandler = SteppedRotationHandler.getInstance();
      return rotationHandler.isRotating()
         && rotationHandler.getRotationTask() == SteppedRotationHandler.RotationTask.AIM
         && rotationHandler.getPriority() == 10;
   }

   private void drainSignals() {
      AutoBrewing.Signals signals = sessionSignals(BotSessionManager.getInstance().getCurrentOwnerKey());
      if (!signals.finishedStandPositions.isEmpty()) {
         sg.BrewingSupplyPlanner.PotionRecipe recipe = this.selectedRecipe();

         BlockPos finishedPosition;
         while ((finishedPosition = signals.finishedStandPositions.poll()) != null) {
            this.standState.onServerBrewComplete(finishedPosition, recipe);
         }
      }

      if (signals.storageFull) {
         signals.storageFull = false;
         if (this.isAutoSellEnabled()) {
            this.needsStorageClear = true;
            this.storageTimer.reset();
         }
      }

      if (signals.purchasedItemLabel != null) {
         String purchasedName = signals.purchasedItemLabel;
         signals.purchasedItemLabel = null;
         if (this.autoBuySetting.getValue()) {
            Item purchasedItem = this.buyState.matchPurchasedLabel(purchasedName);
            if (purchasedItem != null) {
               this.buyState.recordPurchaseMessage(purchasedItem);
            }
         }
      }

      if (signals.afkRejected) {
         signals.afkRejected = false;
         this.afkTurns.start();
         this.searchTimer.reset();
         this.sellOpenTimer.reset();
         this.storageTimer.reset();
      }
   }

   private void openStand(sg.BrewingStandLogic.BrewView view) {
      if (this.interactWithBlock(view.position)) {
         this.clearPendingPoint();
         this.standState.beginOpening(view.position);
      }
   }

   private boolean interactWithBlock(BlockPos position) {
      if (this.isWithinInteractionDistance(position) && this.canClick()) {
         Vec3 target = this.aimPoint(position, false);
         if (!this.aimAt(target)) {
            return false;
         }

         BlockHitResult hit = this.lookingBlockHit(position);
         if (hit == null) {
            if (new Rotation(mc.player).angularDistance(this.rotationTo(target)) > BLOCK_AIM_ANGULAR_TOLERANCE) {
               return false;
            }

            if (++this.aim.missedRayTicks < 4) {
               return false;
            }

            if (this.aim.aimResamples < 2) {
               this.aim.aimResamples++;
               this.aim.targetPoint = null;
               return false;
            }

            trace("луч не попадает в " + position.toShortString() + " — клик без луча");
            hit = new BlockHitResult(Vec3.atCenterOf(position), Direction.UP, position, false);
         }

         this.applyClientSwing(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit));
         this.aim.reset();
         this.actionTimer.reset();
         return true;
      } else {
         return false;
      }
   }

   private boolean hasRoomForPotions(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (stack.isEmpty()) {
            return true;
         }

         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)
            && stack.getCount() < stack.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   private void scanEnvironment() {
      sg.BrewingStandLogic.EnvState environment = mc.player == null
         ? new sg.BrewingStandLogic.EnvState()
         : sg.BrewingStandLogic.scanEnvironment(mc.level, mc.player, true, true, 4);
      this.standState.setPositions(environment.brewingStands);
      this.setPointPosition(AutoBrewing.Point.Chest, environment.nearestChest);
      this.setPointPosition(AutoBrewing.Point.WorkBench, environment.nearestCraftingTable);
      this.setPointPosition(AutoBrewing.Point.Water, environment.nearestWater);
   }

   public static void syncSession() {
      if (Minecraft.getInstance().isSameThread()) {
         AutoBrewing module = INSTANCE.get();
         if (module != null) {
            Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (sessionKey != activeSessionKey) {
               if (activeSessionKey != null) {
                  module.saveSessionState(sessionStates.computeIfAbsent(activeSessionKey, previousSessionKey -> new AutoBrewing.State()));
               }

               module.loadSessionState(sessionStates.computeIfAbsent(sessionKey, newSessionKey -> new AutoBrewing.State()));
               activeSessionKey = sessionKey;
            }
         }
      }
   }

   private boolean isStorageClearPaused() {
      return this.storageClearUntilMillis > 0L && System.currentTimeMillis() < this.storageClearUntilMillis;
   }

   private boolean startRequiredPurchase(sg.BrewingSupplyPlanner.RequireState requirements, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      if (this.balance < 0) {
         this.stopWithReason(UNKNOWN_BALANCE_START_REASON);
         return true;
      }

      this.buyState.queueRequirements(requirements, recipe);
      if (this.buyState.hasFailure()) {
         this.stopWithReason(this.buyState.failureReason());
         return true;
      }

      AutoBrewing.BuyTask task = this.buyState.takeTask();
      if (task == null) {
         return false;
      }

      if (this.buyState.awaitsStableInventory(task)) {
         return true;
      }

      if (mc.screen == null) {
         if (this.buyState.awaitPurchase()) {
            if (this.buyState.hasFailure()) {
               this.stopWithReason(this.buyState.failureReason());
            }

            return true;
         } else {
            if (this.buyState.hasFailure()) {
               this.stopWithReason(this.buyState.failureReason());
               return true;
            }

            if (!this.buyState.isTaskComplete(task)
               && !this.buyState.awaitsStableInventory(task)) {
               this.buyState.clearPage();
               if (!this.finishInventorySync()) {
                  return true;
               }

               if (this.searchTimer.hasElapsed(timingConfig().searchOpenDelayMillis(this.searchTimer), true)) {
                  this.buyState.recordSearch();
                  this.sendCommand("ah search " + this.humanizeSearchQuery(itemPath(task.item), task.searchLabel));
               }

               return true;
            } else {
               return true;
            }
         }
      } else if (!(mc.screen instanceof AbstractContainerScreen)) {
         if (this.buyState.awaitPurchase()) {
            if (this.buyState.hasFailure()) {
               this.stopWithReason(this.buyState.failureReason());
            }

            return true;
         } else if (this.buyState.hasFailure()) {
            this.stopWithReason(this.buyState.failureReason());
            return true;
         } else if (!this.buyState.isTaskComplete(task)
            && !this.buyState.awaitsStableInventory(task)) {
            this.buyState.clearPage();
            return true;
         } else {
            return true;
         }
      } else {
         String title = mc.screen.getTitle().getString();
         boolean auctionTitle = sg.InventoryTransferController.isAuctionTitle(title);
         boolean recognizedAuction = this.buyState.recognizesAuction(mc.player.containerMenu, UNKNOWN_BALANCE_RECENT_SEARCH_MILLIS);
         if (!auctionTitle && !recognizedAuction) {
            this.closeAutomationContainer();
            return true;
         } else {
            return this.tickAuctionPurchase();
         }
      }
   }

   private static AutoBrewing.Signals sessionSignals(Object sessionKey) {
      synchronized (signalsBySession) {
         return signalsBySession.computeIfAbsent(sessionKey, signalsSessionKey -> new AutoBrewing.Signals());
      }
   }

   private static String transposeSearchCharacters(String query) {
      if (query != null && query.length() >= 4) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         char[] characters = query.toCharArray();

         for (int attempt = 0; attempt < 4; attempt++) {
            int index = 1 + random.nextInt(characters.length - 2);
            if (characters[index] != ' '
               && characters[index + 1] != ' '
               && characters[index] != characters[index + 1]) {
               char character = characters[index];
               characters[index] = characters[index + 1];
               characters[index + 1] = character;
               return new String(characters);
            }
         }

         return query;
      } else {
         return query;
      }
   }

   private boolean hasPendingInteraction() {
      return this.pendingPoint != null || this.buyState.hasPendingPurchase() || this.buyState.isSearchRecent(INITIAL_RECENT_AUCTION_SEARCH_MILLIS);
   }

   private static boolean canFillStand(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingSupplyPlanner.InventoryState inventoryState,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      return hasFirstIngredient(inventoryState, recipe) && sg.BrewingStandLogic.hasRequiredBlazePowder(view, inventoryState, recipe, 0);
   }

   private int findMatchingPotionStack(ItemStack template, sg.BrewingSupplyPlanner.PotionRecipe recipe, int count) {
      Inventory inventory = mc.player.getInventory();
      int largerSlot = -1;
      int fallbackSlot = -1;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)
            && ItemStack.isSameItemSameComponents(stack, template)) {
            if (stack.getCount() == count) {
               return inventorySlot;
            }

            if (stack.getCount() > count && largerSlot == -1) {
               largerSlot = inventorySlot;
            }

            if (fallbackSlot == -1) {
               fallbackSlot = inventorySlot;
            }
         }
      }

      return largerSlot != -1 ? largerSlot : fallbackSlot;
   }

   private boolean refreshAuction() {
      AbstractContainerMenu menu = mc.player != null ? mc.player.containerMenu : null;
      if (menu != null && 49 < menu.slots.size()) {
         ItemStack refreshStack = menu.getSlot(49).getItem();
         if (!refreshStack.isEmpty()
            && (refreshStack.getItem() == Items.NETHER_STAR || refreshStack.getItem() == Items.PAPER)) {
            if (mc.gameMode != null) {
               sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, 49);
            }

            this.actionTimer.reset();
            this.purchaseTimer.reset();
            this.buyState.clearPage();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private int findInvisibilitySlot() {
      if (mc.player == null) {
         return -1;
      }

      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         if (this.isInvisibilityPotion(inventory.items.get(inventorySlot))) {
            return inventorySlot;
         }
      }

      return -1;
   }

   private Vec3 aimPoint(BlockPos position, boolean water) {
      Vec3 eye = mc.player.getEyePosition();
      if (!position.equals(this.aim.targetPosition)) {
         this.aim.reset();
         this.aim.targetPosition = position.immutable();
      }

      if (this.aim.targetPoint == null || this.aim.previousEyePosition == null || this.aim.previousEyePosition.distanceToSqr(eye) > EYE_MOVEMENT_RESAMPLE_DISTANCE_SQUARED) {
         this.aim.targetPoint = water
            ? this.sampleWaterAimPoint(position, eye)
            : this.sampleBlockAimPoint(position, eye);
         this.aim.previousEyePosition = eye;
         this.aim.missedRayTicks = 0;
      }

      return this.aim.targetPoint;
   }

   private void tickBrewingStand(sg.BrewingSupplyPlanner.PotionRecipe recipe, sg.BrewingSupplyPlanner.InventoryState inventoryState) {
      if (this.canClick()) {
         BrewingStandMenu menu = (BrewingStandMenu)mc.player.containerMenu;
         sg.BrewingStandLogic.BrewView view = this.currentBrewView(recipe);
         if (view != null) {
            if (!this.clearUnexpectedStandContents(menu, view, recipe)) {
               view = this.currentBrewView(recipe);
               if (view != null) {
                  if (view.phase == sg.BrewingStandLogic.StandPhase.Ready) {
                     if (!this.takeFinishedPotions(menu, recipe)) {
                        this.standState.blockStand(view.position, FAILED_FINISHED_STAND_BLOCK_MILLIS);
                        this.closeAutomationContainer();
                     }
                  } else if (view.phase == sg.BrewingStandLogic.StandPhase.Blocked) {
                     this.standState.blockStand(view.position, STAND_PLACEMENT_BLOCK_MILLIS);
                     this.closeAutomationContainer();
                  } else {
                     int emptyBottleSlot = sg.BrewingStandLogic.firstEmptyBottleSlot(menu);
                     if (emptyBottleSlot == -1
                        || !sg.BrewingStandLogic.canFillWithWater(view)
                        || inventoryState.waterBottles <= 0
                        || !canFillStand(view, inventoryState, recipe)
                        || !this.moveMatchingInventoryStack(emptyBottleSlot, sg.BrewingSupplyPlanner::isWaterBottle)) {
                        view = this.currentBrewView(recipe);
                        if (view != null
                           && !this.insertStageIngredient(menu, view, inventoryState, recipe)) {
                           view = this.currentBrewView(recipe);
                           if (view != null) {
                              if (!sg.BrewingStandLogic.canRefuelIngredient(view, inventoryState, recipe)
                                 || !this.moveMatchingInventoryStack(4, stack -> stack.getItem() == Items.BLAZE_POWDER)) {
                                 if (!sg.BrewingStandLogic.isRunningPhase(view.phase)
                                    && (
                                       menu.getSlot(3).getItem().isEmpty()
                                          || !sg.BrewingStandLogic.hasFuel(menu)
                                    )) {
                                    if (this.actionTimer.elapsedMillis() >= System.currentTimeMillis() - this.windowOpenedAtMillis) {
                                       this.standState.recordEmptyOpen(view.position);
                                    }

                                    this.standState.recordVisit(view.position);
                                    this.closeAutomationContainer();
                                 } else {
                                    this.standState.markBrewing(view.position, view, recipe);
                                    this.closeAutomationContainer();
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

   private boolean consolidateWaterBottles() {
      return sg.InventoryTransferController.consolidateInventoryStacks(mc, sg.BrewingSupplyPlanner::isWaterBottle, 64, this.actionTimer, this::canClick, this::stopWithReason);
   }

   private int findFirstPotionSlot(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(inventory.items.get(inventorySlot), recipe)) {
            return inventorySlot;
         }
      }

      return -1;
   }

   private void setPointPosition(AutoBrewing.Point point, BlockPos position) {
      if (position == null) {
         this.pointPositions.remove(point);
      } else {
         this.pointPositions.put(point, position.immutable());
      }
   }

   private boolean hasPoint(AutoBrewing.Point point) {
      return this.pointPositions.containsKey(point);
   }

   private boolean isPendingPoint(AutoBrewing.Point point) {
      if (this.pendingPoint == point && this.pendingPointPosition != null) {
         if (System.currentTimeMillis() - this.pendingPointAtMillis > this.pendingPointTimeoutMillis()) {
            this.clearPendingPoint();
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private void showPotionCost() {
      sg.BrewingSupplyPlanner.PotionRecipe recipe = this.selectedRecipe();
      if (recipe == null) {
         ClientChat.send(MISSING_RECIPE_MESSAGE);
      } else {
         double glassUnitCost = this.maxIngredientPrice(Items.GLASS) / GLASS_STACK_SIZE;
         double blazeRodUnitCost = this.maxIngredientPrice(Items.BLAZE_ROD) / BLAZE_ROD_STACK_SIZE;
         double blazePowderUnitCost = blazeRodUnitCost / POWDER_PER_BLAZE_ROD;
         int batchPotionCount = 3;
         double bottleCost = glassUnitCost;
         double fuelCost = blazePowderUnitCost / STAND_FUEL_COST_DIVISOR;
         double ingredientsCost = 0.0;
         StringBuilder ingredientLabels = new StringBuilder();

         for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
            Item ingredient = recipe.ingredientAt(stageIndex);
            Item purchasedItem = this.purchasedIngredient(ingredient);
            double ingredientUnitCost;
            if (ingredient == Items.BLAZE_POWDER) {
               ingredientUnitCost = blazePowderUnitCost;
            } else if (ingredient == Items.SUGAR) {
               ingredientUnitCost = this.maxIngredientPrice(Items.SUGAR_CANE) / SUGAR_CANE_STACK_SIZE;
            } else {
               ingredientUnitCost = this.maxIngredientPrice(purchasedItem) / INGREDIENT_STACK_SIZE;
            }

            ingredientsCost += ingredientUnitCost / POTIONS_PER_BATCH;
            if (ingredientLabels.length() > 0) {
               ingredientLabels.append(COST_INGREDIENT_SEPARATOR);
            }

            ingredientLabels.append(this.ingredientLabel(ingredient));
         }

         double totalCost = bottleCost + fuelCost + ingredientsCost;
         if (totalCost <= 0.0) {
            ClientChat.send(MISSING_INGREDIENT_PRICES_MESSAGE);
         } else {
            double unusedMarkupMultiplier = COST_MARKUP_MULTIPLIER;
            long roundedCost = Math.round(totalCost);
            long minimumMarkedUpPrice = (long)Math.ceil(totalCost * APPLIED_COST_MARKUP_MULTIPLIER);
            long roundedSellPrice = (minimumMarkedUpPrice + COST_ROUNDING_BIAS) / COST_ROUNDING_DIVISOR * COST_ROUNDING_STEP;
            long profit = roundedSellPrice - roundedCost;
            double profitPercent = roundedCost > 0L
               ? (double)profit / roundedCost * PROFIT_PERCENT_SCALE
               : 0.0;
            ClientChat.send("§e[AutoBrew] §fРасчёт для: §a" + recipe.label);
            ClientChat.send(
               "§fбутылка §c"
                  + Math.round(bottleCost)
                  + " §f+ топливо §c"
                  + Math.round(fuelCost)
                  + " §f+ ингр. §c"
                  + Math.round(ingredientsCost)
            );
            ClientChat.send(
               "§fсебестоимость 1 зелья: §c"
                  + roundedCost
                  + " §f| продавать от: §a"
                  + roundedSellPrice
                  + " §7(+"
                  + String.format(PROFIT_PERCENT_FORMAT, profitPercent)
                  + "%)"
            );
         }
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      syncSession();
      if (!this.isClientUnavailable()) {
         this.observeContainerOpen();
         this.closeStalledScreen();
         this.drainSignals();
         this.resumeAimRotation();
         this.checkInventorySyncTimeout();
         this.afkTurns.tick(!SteppedRotationHandler.getInstance().isRotating() || this.canReleaseAim());
         if (this.isSplitting() && this.sellStep != AutoBrewing.SgStep.SPLIT) {
            this.tickSplit(false);
         } else if (!this.tickAutoInvisibility()) {
            if (mc.screen == null && this.pendingPoint != null && System.currentTimeMillis() - this.pendingPointAtMillis > PENDING_POINT_EXPIRY_MILLIS) {
               this.clearPendingPoint();
            }

            if (!this.tickStandOpening()) {
               if (!sg.InventoryTransferController.advancePendingTransfer(mc, this.actionTimer, this::canClick, this::stopWithReason)) {
                  if (!this.settleCursor()) {
                     sg.BrewingSupplyPlanner.PotionRecipe recipe = this.selectedRecipe();
                     this.readBalance();
                     if (!this.stopIfBalanceTooLow()) {
                        sg.BrewingSupplyPlanner.InventoryState inventoryState = sg.BrewingSupplyPlanner.scanInventory(
                           mc.player.getInventory(), recipe, mc.player.containerMenu
                        );
                        this.scanEnvironment();
                        List<sg.BrewingStandLogic.BrewView> stands = this.standState.views(recipe);
                        sg.BrewingSupplyPlanner.RequireState requirements = sg.BrewingSupplyPlanner.calculateRequirements(
                           inventoryState, stands, recipe
                        );
                        this.buyState.scanInventory(mc.player.getInventory(), inventoryState, recipe, requirements);
                        if (this.validateEnvironment(stands)) {
                           if (!this.dispatchContainer(recipe, inventoryState, stands, requirements)) {
                              if (!this.autoBuySetting.getValue() || !this.tickPendingPurchase()) {
                                 if (mc.screen != null
                                    || !this.shouldDepositPotions(inventoryState, recipe)
                                    || this.pendingPoint != AutoBrewing.Point.Chest && this.hasPendingInteraction()) {
                                    sg.BrewingStandLogic.BrewView targetStand = this.standState
                                       .selectNextStand(recipe, inventoryState, stands);
                                    if (targetStand != null && this.canRunAfkTurn()) {
                                       this.openStand(targetStand);
                                    } else if (mc.screen == null
                                       && hasFirstIngredient(inventoryState, recipe)
                                       && this.needsWaterBottles(inventoryState, stands)
                                       && this.hasPoint(AutoBrewing.Point.Water)) {
                                       this.fillWaterBottles(inventoryState);
                                    } else if (!this.consolidateWaterBottles()) {
                                       if (this.isAutoSellEnabled()) {
                                          if (this.needsStorageClear && this.tickStorageClear()) {
                                             return;
                                          }

                                          if (!this.isStorageClearPaused()
                                             && inventoryState.finishedPotions > 0
                                             && this.preparePotionSale(recipe)) {
                                             return;
                                          }
                                       }

                                       if (sg.BrewingSupplyPlanner.needsCrafting(inventoryState, requirements)) {
                                          if (!this.hasPoint(AutoBrewing.Point.WorkBench)) {
                                             this.stopWithReason(PENDING_CRAFTING_TABLE_FAILURE_REASON);
                                          } else {
                                             this.openPointContainer(AutoBrewing.Point.WorkBench);
                                          }
                                       } else if (targetStand != null && !this.hasPendingInteraction()) {
                                          this.openStand(targetStand);
                                       } else {
                                          if (requirements.hasDeficit()) {
                                             if (!this.autoBuySetting.getValue()) {
                                                if (sg.BrewingStandLogic.hasActionableOrBrewingStand(stands, inventoryState, recipe)) {
                                                   return;
                                                }

                                                this.stopWithReason(
                                                   "Не хватает ресурсов: " + requirements.deficitSummary(recipe)
                                                );
                                                return;
                                             }

                                             if (this.startRequiredPurchase(requirements, recipe)) {
                                                return;
                                             }
                                          }

                                          this.buyState.clearTasks();
                                          if (mc.screen == null
                                             && !this.hasPendingInteraction()
                                             && inventoryState.emptyBottles > 0
                                             && this.hasPoint(AutoBrewing.Point.Water)) {
                                             this.fillWaterBottles(inventoryState);
                                          }
                                       }
                                    }
                                 } else {
                                    this.openPointContainer(AutoBrewing.Point.Chest);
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

   private boolean waitForEnvironment(boolean available, String reason) {
      if (available) {
         if (!this.pendingEnvironmentReason.isEmpty()) {
            this.pendingEnvironmentReason = "";
            this.environmentMissingSinceMillis = 0L;
         }

         return false;
      } else {
         long nowMillis = System.currentTimeMillis();
         if (!Objects.equals(this.pendingEnvironmentReason, reason)) {
            this.pendingEnvironmentReason = reason;
            this.environmentMissingSinceMillis = nowMillis;
            return true;
         }

         if (nowMillis - this.environmentMissingSinceMillis < ENVIRONMENT_WAIT_MILLIS) {
            return true;
         }

         this.pendingEnvironmentReason = "";
         this.environmentMissingSinceMillis = 0L;
         this.stopWithReason(reason);
         return true;
      }
   }

   private boolean takeFinishedPotions(BrewingStandMenu menu, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return sg.InventoryTransferController.takeFinishedPotions(mc, menu, recipe, this.actionTimer);
   }

   private void stopWithReason(String reason) {
      if (Objects.equals(this.lastFailureReason, reason)) {
         BotSessionManager.getInstance().revokeCurrentModule(this);
      } else {
         this.lastFailureReason = reason;
         sendBrewChat(reason);
         BotSessionManager.getInstance().revokeCurrentModule(this);
      }
   }

   private boolean insertStageIngredient(
      BrewingStandMenu menu,
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingSupplyPlanner.InventoryState inventoryState,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (!menu.getSlot(3).getItem().isEmpty()) {
         return false;
      }

      for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
         Item ingredient = recipe.ingredientAt(stageIndex);
         if (view.phase == sg.BrewingStandLogic.waitingPhase(stageIndex)
            && inventoryState.ingredientCount(stageIndex) > 0
            && this.moveMatchingInventoryStack(3, stack -> stack.getItem() == ingredient)) {
            return true;
         }
      }

      return false;
   }

   private Vec3 sampleBlockAimPoint(BlockPos position, Vec3 eye) {
      VoxelShape shape = mc.level.getBlockState(position).getShape(mc.level, position);
      if (!shape.isEmpty()) {
         List<AABB> boxes = shape.toAabbs();
         ThreadLocalRandom random = ThreadLocalRandom.current();

         for (int attempt = 0; attempt < 8; attempt++) {
            AABB box = boxes.get(random.nextInt(boxes.size()));
            Vec3 candidate = new Vec3(
               position.getX()
                  + box.minX
                  + box.getXsize() * (BLOCK_SAMPLE_MIN_X + BLOCK_SAMPLE_X_RANGE * random.nextDouble()),
               position.getY()
                  + box.minY
                  + box.getYsize() * (BLOCK_SAMPLE_MIN_Y + BLOCK_SAMPLE_Y_RANGE * random.nextDouble()),
               position.getZ()
                  + box.minZ
                  + box.getZsize() * (BLOCK_SAMPLE_MIN_Z + BLOCK_SAMPLE_Z_RANGE * random.nextDouble())
            );
            if (this.rayHitsBlock(eye, candidate, position)) {
               return candidate;
            }
         }

         for (AABB box : boxes) {
            Vec3 center = box.getCenter()
               .add(position.getX(), position.getY(), position.getZ());
            if (this.rayHitsBlock(eye, center, position)) {
               return center;
            }
         }
      }

      return Vec3.atCenterOf(position);
   }

   private BlockPos pointPosition(AutoBrewing.Point point) {
      return this.pointPositions.get(point);
   }

   @Override
   public String getSessionStatus(Object sessionKey) {
      if (sessionKey != activeSessionKey && !sessionStates.containsKey(sessionKey)) {
         return UNAVAILABLE_STATUS;
      } else {
         AutoBrewing.State state = sessionKey == activeSessionKey ? null : sessionStates.get(sessionKey);
         boolean usingInvisibility = state == null ? this.usingInvisibility : state.usingInvisibility;
         AutoBrewing.SgStep sellStep = state == null ? this.sellStep : state.sellStep;
         if (usingInvisibility) {
            return INVISIBILITY_STATUS;
         } else {
            return sellStep != null && sellStep != AutoBrewing.SgStep.OPEN ? SELLING_STATUS : BREWING_STATUS;
         }
      }
   }

   private void fillWaterBottles(sg.BrewingSupplyPlanner.InventoryState inventoryState) {
      BlockPos waterPosition = this.pointPosition(AutoBrewing.Point.Water);
      if (waterPosition != null) {
         if (this.checkBottleProgress(waterPosition, inventoryState)) {
            int bottleSlot = sg.InventoryTransferController.findHotbarSlot(
               mc.player.getInventory(), stack -> stack.getItem() == Items.GLASS_BOTTLE
            );
            if (bottleSlot == -1) {
               if (this.canClick()) {
                  sg.InventoryTransferController.swapMatchingStackToHotbar(mc, stack -> stack.getItem() == Items.GLASS_BOTTLE, this.actionTimer);
               }
            } else {
               Inventory inventory = mc.player.getInventory();
               if (inventory.selected != bottleSlot) {
                  if (this.canClick()) {
                     if (this.finishInventorySync()) {
                        inventory.selected = bottleSlot;
                        this.actionTimer.reset();
                        this.lastWaterUseTick = BotSessionManager.getTickCount();
                     }
                  }
               } else if (this.canClick()) {
                  Vec3 target = this.aimPoint(waterPosition, true);
                  if (this.aimAt(target)) {
                     if (!this.isLookingAtWater()) {
                        if (new Rotation(mc.player).angularDistance(this.rotationTo(target)) <= WATER_AIM_ANGULAR_TOLERANCE && ++this.aim.missedRayTicks >= 4) {
                           this.aim.targetPoint = null;
                        }
                     } else {
                        int tick = BotSessionManager.getTickCount();
                        if (tick - this.lastWaterUseTick >= 4) {
                           this.lastWaterUseTick = tick;
                           this.applyClientSwing(mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean tickSplit(boolean requireSellGui) {
      if (!this.isSplitting()) {
         return true;
      }

      AbstractContainerMenu menu = mc.player == null ? null : mc.player.containerMenu;
      if (menu != null && menu.containerId == this.splitWindowId && (!requireSellGui || this.isSellGuiOpen())) {
         if (menu.getCarried().isEmpty()) {
            this.clearSplit();
            return true;
         }

         if (!this.splitTimer.hasElapsed(timingConfig().rightClickDelayMillis(this.splitTimer), true)) {
            return false;
         }

         if (this.splitClicksRemaining > 0) {
            if (this.splitWholeStack) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, this.splitDestinationSlot, 0, ClickType.PICKUP, mc.player);
               this.splitClicksRemaining = 0;
            } else {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, this.splitDestinationSlot, 1, ClickType.PICKUP, mc.player);
               this.splitClicksRemaining--;
            }

            if (this.splitClicksRemaining == 0) {
               this.splitCursorReturnPending = true;
            }

            return false;
         } else {
            this.returnSplitCursor();
            this.clearSplit();
            return true;
         }
      } else {
         this.returnSplitCursor();
         this.clearSplit();
         return true;
      }
   }

   private void checkInventorySyncTimeout() {
      if (this.pendingInventorySyncAtMillis != 0L) {
         long syncDelayMillis = INVENTORY_SYNC_TIMEOUT_BASE_MILLIS + Math.floorMod(this.pendingInventorySyncAtMillis * INVENTORY_SYNC_TIMEOUT_HASH_MULTIPLIER >>> 17, INVENTORY_SYNC_TIMEOUT_JITTER_MODULUS);
         if (System.currentTimeMillis() - this.pendingInventorySyncAtMillis >= syncDelayMillis) {
            this.finishInventorySync();
         }
      }
   }

   private boolean isInvisibilityRecipe() {
      return this.selectedRecipe() == sg.BrewingSupplyPlanner.PotionRecipe.INVISIBILITY;
   }

   private void quickMove(int slot) {
      mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, 0, ClickType.QUICK_MOVE, mc.player);
      this.actionTimer.reset();
   }

   private boolean canReleaseAim() {
      return BotSessionManager.getTickCount() - this.aim.lastAimTick > 2 && ownsAimRotation();
   }

   private String sellCountText() {
      sg.BotAccountConfig config = currentBotConfig();
      return config != null && !config.brewSellCount.isEmpty() ? config.brewSellCount : this.sellCountSetting.getValue();
   }

   private Rotation humanizeRotation(Rotation target) {
      float currentYaw = mc.player.getYRot();
      float currentPitch = mc.player.getXRot();
      float yawDelta = Mth.wrapDegrees(target.getYaw() - currentYaw);
      float targetYaw = currentYaw + yawDelta;
      float pitchDelta = target.getPitch() - currentPitch;
      if (Math.hypot(yawDelta, pitchDelta) <= SMALL_ROTATION_THRESHOLD) {
         this.aim.yawTurn.reset();
         this.aim.pitchTurn.reset();
         float sensitivityStep = MouseSensitivityUtils.getRotationStep();
         return Math.abs(yawDelta) <= sensitivityStep && Math.abs(pitchDelta) <= sensitivityStep
            ? new Rotation(currentYaw, currentPitch)
            : new Rotation(targetYaw, target.getPitch());
      }

      HumanPersona persona = this.aim.personaFor(mc.player.getGameProfile().getName());
      float flickDuration = persona.turnTime / FLICK_TIME_DIVISOR;
      float yawCap = HumanTurn.capFor(yawDelta, persona.turnGain, MIN_FLICK_YAW_CAP, MAX_FLICK_YAW_CAP);
      float pitchCap = HumanTurn.capFor(
         pitchDelta, persona.turnGain * FLICK_PITCH_GAIN, MIN_FLICK_PITCH_CAP, MAX_FLICK_PITCH_CAP
      );
      float yaw;
      float pitch;
      if (Math.abs(yawDelta) >= Math.abs(pitchDelta)) {
         yaw = this.aim
            .yawTurn
            .stepFlick(
               currentYaw,
               targetYaw,
               true,
               flickDuration,
               this.aim.random,
               yawCap,
               persona.turnTime
            );
         float yawFlickFraction = this.aim.yawTurn.flickFraction();
         if (yawFlickFraction >= 0.0F) {
            pitch = currentPitch + pitchDelta * yawFlickFraction;
            this.aim.pitchTurn.reset();
         } else {
            pitch = this.aim
               .pitchTurn
               .step(
                  currentPitch,
                  target.getPitch(),
                  false,
                  pitchCap,
                  persona.turnTime * SECONDARY_PITCH_TIME_FACTOR
               );
         }
      } else {
         pitch = this.aim
            .pitchTurn
            .stepFlick(
               currentPitch,
               target.getPitch(),
               false,
               flickDuration,
               this.aim.random,
               pitchCap,
               persona.turnTime
            );
         float pitchFlickFraction = this.aim.pitchTurn.flickFraction();
         if (pitchFlickFraction >= 0.0F) {
            yaw = currentYaw + yawDelta * pitchFlickFraction;
            this.aim.yawTurn.reset();
         } else {
            yaw = this.aim
               .yawTurn
               .step(currentYaw, targetYaw, true, yawCap, persona.turnTime);
         }
      }

      return new Rotation(yaw, Mth.clamp(pitch, MIN_AIM_PITCH, MAX_AIM_PITCH));
   }

   private boolean isSplitting() {
      return this.splitClicksRemaining > 0 || this.splitCursorReturnPending;
   }

   private boolean nextAuctionPage() {
      AbstractContainerMenu menu = mc.player != null ? mc.player.containerMenu : null;
      boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
      int nextPageSlot = resourcePackAccepted ? 51 : 50;
      if (menu != null && nextPageSlot < menu.slots.size()) {
         ItemStack stack = menu.getSlot(nextPageSlot).getItem();
         if (stack.isEmpty()) {
            return false;
         }

         if (mc.gameMode != null) {
            sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, nextPageSlot);
         }

         this.actionTimer.reset();
         this.buyState.clearPage();
         this.buyState.recordPageChange();
         return true;
      } else {
         return false;
      }
   }

   private int findSellConfirmation() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return -1;
      }

      int containerSlots = this.containerSlotCount();
      boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
      if (resourcePackAccepted) {
         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            ItemStack stack = menu.getSlot(slotIndex).getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.PAPER) {
               String name = stack.getHoverName().getString();
               if (name != null && name.contains(PAPER_CONFIRMATION_FRAGMENT)) {
                  return slotIndex;
               }
            }
         }
      } else {
         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            ItemStack stack = menu.getSlot(slotIndex).getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.LIME_DYE) {
               String name = stack.getHoverName().getString();
               if (name != null && name.contains(DYE_CONFIRMATION_FRAGMENT)) {
                  return slotIndex;
               }
            }
         }
      }

      return -1;
   }

   @Override
   public void migrateSessionState(Object previousSessionKey, Object newSessionKey) {
      if (previousSessionKey != newSessionKey) {
         if (activeSessionKey == previousSessionKey) {
            activeSessionKey = newSessionKey;
         }

         AutoBrewing.State state = sessionStates.remove(previousSessionKey);
         if (state != null) {
            sessionStates.put(newSessionKey, state);
         }
      }
   }

   private boolean needsWaterBottles(sg.BrewingSupplyPlanner.InventoryState inventoryState, List<sg.BrewingStandLogic.BrewView> stands) {
      return sg.BrewingStandLogic.canFillEmptyBottles(inventoryState, stands, this.standState::isStandAvailable);
   }

   private int latencyMillis() {
      try {
         PlayerInfo playerInfo = mc.player != null && mc.player.connection != null
            ? mc.player.connection.getPlayerInfo(mc.player.getUUID())
            : null;
         int latency = playerInfo == null ? -1 : playerInfo.getLatency();
         return latency > 0 ? Math.min(latency, 1000) : 120;
      } catch (Throwable latencyFailure) {
         return 120;
      }
   }

   private static boolean hasFirstIngredient(sg.BrewingSupplyPlanner.InventoryState inventoryState, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return recipe.ingredientAt(0) == Items.BLAZE_POWDER ? inventoryState.blazePowder > 0 : inventoryState.ingredientCount(0) > 0;
   }

   private String recipeLabel() {
      sg.BotAccountConfig config = currentBotConfig();
      return config != null && !config.brewPotion.isEmpty() ? config.brewPotion : this.recipeSetting.getValue();
   }

   private void tickCrafting(sg.BrewingSupplyPlanner.InventoryState inventoryState, sg.BrewingSupplyPlanner.RequireState requirements) {
      if (this.canClick()) {
         if (!sg.BrewingSupplyPlanner.needsCrafting(inventoryState, requirements)) {
            this.closeAutomationContainer();
         } else {
            CraftingMenu menu = (CraftingMenu)mc.player.containerMenu;
            boolean craftPowder = sg.BrewingSupplyPlanner.needsBlazePowderCraft(inventoryState, requirements);
            boolean craftSugar = !craftPowder && sg.BrewingSupplyPlanner.needsSugarCraft(inventoryState, requirements);
            Item inputItem = craftPowder ? Items.BLAZE_ROD : (craftSugar ? Items.SUGAR_CANE : Items.GLASS);
            Item outputItem = craftPowder
               ? Items.BLAZE_POWDER
               : (craftSugar ? Items.SUGAR : Items.GLASS_BOTTLE);
            int[] craftingSlots = craftPowder ? BLAZE_POWDER_CRAFT_SLOTS : (craftSugar ? SUGAR_CRAFT_SLOTS : BOTTLE_CRAFT_SLOTS);
            if (!sg.InventoryTransferController.takeCraftingResult(mc, menu, outputItem, this.actionTimer)) {
               ItemStack outputStack = menu.getSlot(0).getItem();
               if (outputStack.isEmpty() || outputStack.getItem() != outputItem) {
                  boolean crafting = sg.InventoryTransferController.fillCraftingSlots(
                     mc,
                     menu,
                     inputItem,
                     outputItem,
                     this.actionTimer,
                     this::canClick,
                     this::stopWithReason,
                     craftingSlots
                  );
                  if (!crafting) {
                     this.closeAutomationContainer();
                  }
               }
            }
         }
      }
   }

   private boolean hasStackWithCount(Predicate<ItemStack> predicate, int minimumCount) {
      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (!stack.isEmpty()
            && predicate.test(stack)
            && stack.getCount() >= minimumCount) {
            return true;
         }
      }

      return false;
   }

   private int largestMatchingStackCount(Predicate<ItemStack> predicate) {
      Inventory inventory = mc.player.getInventory();
      int maximumCount = 0;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (!stack.isEmpty() && predicate.test(stack)) {
            maximumCount = Math.max(maximumCount, stack.getCount());
         }
      }

      return maximumCount;
   }

   private void resetSellWorkflow() {
      this.sellStep = AutoBrewing.SgStep.OPEN;
      this.sellWorkflowTimer.reset();
      this.sellThoughtStarted = false;
      this.sellThoughtPauseUntilMillis = 0L;
      if (this.isSplitting()) {
         this.returnSplitCursor();
      }

      this.clearSplit();
      this.splitWindowId = -1;
      this.splitSourceSlot = -1;
      this.splitDestinationSlot = -1;
   }

   private BlockHitResult lookingBlockHit(BlockPos position) {
      Vec3 eye = mc.player.getEyePosition();
      Vec3 rayEnd = eye.add(
         mc.player.calculateViewVector(mc.player.getXRot(), mc.player.getYRot()).scale(LOOK_RAY_DISTANCE)
      );
      BlockHitResult hit = mc.level
         .clip(new ClipContext(eye, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
      return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(position)
         ? hit
         : null;
   }

   private int parseNonnegativeInt(String text) {
      String digits = text == null ? "" : text.replaceAll(NON_DIGIT_PATTERN, "");
      if (digits.isEmpty()) {
         return -1;
      }

      try {
         return (int)Math.min(MAX_PARSED_INTEGER, Long.parseLong(digits));
      } catch (NumberFormatException parseFailure) {
         return -1;
      }
   }

   private void resetState() {
      this.releaseAimRotation();
      this.aim.reset();
      this.lastWaterUseTick = RESET_WATER_USE_TICK;
      this.lastBottleProgressTick = RESET_BOTTLE_PROGRESS_TICK;
      if (this.pendingInventorySyncAtMillis != 0L && mc.player != null && mc.screen == null && mc.player.inventoryMenu.getCarried().isEmpty()) {
         mc.player.connection.send(new ServerboundContainerClosePacket(mc.player.inventoryMenu.containerId));
      }

      this.pendingInventorySyncAtMillis = 0L;
      this.observedWindowId = -1;
      this.invisibilityRetryAtMillis = 0L;
      this.chestRetryAtMillis = 0L;
      this.chestWindowId = -1;
      this.actionTimer.reset();
      this.searchTimer.reset();
      this.sellOpenTimer.reset();
      this.storageTimer.reset();
      this.needsStorageClear = false;
      this.storageClearUntilMillis = 0L;
      this.resetSellWorkflow();
      this.pointPositions.clear();
      this.standState.reset();
      this.buyState.reset();
      sg.InventoryTransferController.clearPendingTransfer();
      this.balance = -1;
      this.lastFailureReason = "";
      this.clearPendingPoint();
      this.resetBottleProgress();
      if (this.usingInvisibility) {
         this.setUsingMainHandItem(false);
         this.usingInvisibility = false;
      }

      this.invisibilityTimer.reset();
      this.afkTurns.cancel();
      this.completedActions = 0;
      this.thoughtPauseEvery = 0;
      this.thoughtPauseUntilMonotonicMillis = 0L;
      this.emptyBalanceAttempts = 0;
      this.emptyBalanceMaxAttempts = 0;
      this.emptyBalanceCooldownUntilMonotonicMillis = 0L;
   }

   private boolean hasNextAuctionPage() {
      if (mc.screen == null) {
         return false;
      }

      String title = mc.screen.getTitle().getString();
      Matcher pageMatcher = Pattern.compile(AUCTION_PAGE_PATTERN).matcher(title);
      if (!pageMatcher.find()) {
         return true;
      }

      try {
         int currentPage = Integer.parseInt(pageMatcher.group(1));
         int totalPages = Integer.parseInt(pageMatcher.group(2));
         return currentPage < totalPages;
      } catch (NumberFormatException pageParseFailure) {
         return true;
      }
   }

   private Item purchasedIngredient(Item ingredient) {
      if (ingredient == Items.SUGAR) {
         return Items.SUGAR_CANE;
      } else {
         return ingredient == Items.BLAZE_POWDER ? Items.BLAZE_ROD : ingredient;
      }
   }

   private static String currentAccountName() {
      try {
         return BotSessionManager.getInstance().getCurrentAccountName();
      } catch (Throwable accountFailure) {
         return UNKNOWN_ACCOUNT_LABEL;
      }
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   private boolean mayTransferPotion(ItemStack stack) {
      return this.autoInvisibilitySetting.getValue() && this.isInvisibilityPotion(stack) ? this.countInvisibilityStacks() > 1 : true;
   }

   private sg.BrewingSupplyPlanner.PotionRecipe selectedRecipe() {
      return sg.BrewingSupplyPlanner.PotionRecipe.fromLabel(this.recipeLabel());
   }

   private void clearSplit() {
      this.splitClicksRemaining = 0;
      this.splitWholeStack = false;
      this.splitCursorReturnPending = false;
   }

   private boolean canClick() {
      return this.actionTimer.hasElapsedCached(sg.InventoryTransferController.hasPendingTransfer() ? AutoBrewing::randomizedClickDelayMillis : AutoBrewing::randomizedActionDelayMillis) && this.isContainerReady();
   }

   private void depositPotions(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      if (this.canClick()) {
         int slot = sg.InventoryTransferController.findInventorySlot(
            mc.player.containerMenu,
            mc.player.getInventory(),
            stack -> sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe) && this.mayTransferPotion(stack)
         );
         if (slot == -1) {
            this.closeAutomationContainer();
         } else {
            if (!sg.InventoryTransferController.quickMoveSlot(mc, mc.player.containerMenu, slot, this.actionTimer)) {
               this.chestRetryAtMillis = System.currentTimeMillis() + FULL_CHEST_RETRY_MILLIS;
               sendBrewChat(FULL_CHEST_MESSAGE);
               trace(FULL_CHEST_TRACE_MESSAGE);
               this.closeAutomationContainer();
            }
         }
      }
   }

   private void dumpSellGui(String label) {
      try {
         AbstractContainerMenu menu = mc.player.containerMenu;
         if (menu == null) {
            return;
         }

         int containerSlots = this.containerSlotCount();
         StringBuilder description = new StringBuilder("[SG] " + label + " верх(top=" + containerSlots + "): ");

         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            ItemStack stack = menu.getSlot(slotIndex).getItem();
            if (!stack.isEmpty()) {
               description.append(slotIndex)
                  .append(INVENTORY_DUMP_VALUE_SEPARATOR)
                  .append(stack.getItem())
                  .append(INVENTORY_DUMP_COUNT_SEPARATOR)
                  .append(stack.getCount())
                  .append(INVENTORY_DUMP_LABEL_PREFIX)
                  .append(stack.getHoverName().getString())
                  .append(INVENTORY_DUMP_LABEL_SUFFIX);
            }
         }

         ClientChat.send(description.toString());
      } catch (Throwable dumpFailure) {
      }
   }

   public int maxIngredientPrice(Item ingredient) {
      Item purchasedItem = this.purchasedIngredient(ingredient);
      if (purchasedItem == Items.GLASS) {
         return this.maxBuyPrice(this.glassPriceSetting, Items.GLASS);
      } else if (purchasedItem == Items.BLAZE_ROD) {
         return this.maxBuyPrice(this.blazeRodPriceSetting, Items.BLAZE_ROD);
      } else if (purchasedItem == Items.NETHER_WART) {
         return this.maxBuyPrice(this.netherWartPriceSetting, Items.NETHER_WART);
      } else if (purchasedItem == Items.GLOWSTONE_DUST) {
         return this.maxBuyPrice(this.glowstonePriceSetting, Items.GLOWSTONE_DUST);
      } else if (purchasedItem == Items.SUGAR_CANE) {
         return this.maxBuyPrice(this.sugarCanePriceSetting, Items.SUGAR_CANE);
      } else if (purchasedItem == Items.MAGMA_CREAM) {
         return this.maxBuyPrice(this.magmaCreamPriceSetting, Items.MAGMA_CREAM);
      } else if (purchasedItem == Items.REDSTONE) {
         return this.maxBuyPrice(this.redstonePriceSetting, Items.REDSTONE);
      } else if (purchasedItem == Items.GOLDEN_CARROT) {
         return this.maxBuyPrice(this.goldenCarrotPriceSetting, Items.GOLDEN_CARROT);
      } else if (purchasedItem == Items.FERMENTED_SPIDER_EYE) {
         return this.maxBuyPrice(this.fermentedSpiderEyePriceSetting, Items.FERMENTED_SPIDER_EYE);
      } else if (purchasedItem == Items.GLISTERING_MELON_SLICE) {
         return this.maxBuyPrice(this.glisteringMelonPriceSetting, Items.GLISTERING_MELON_SLICE);
      } else {
         return purchasedItem == Items.GHAST_TEAR
            ? this.maxBuyPrice(this.ghastTearPriceSetting, Items.GHAST_TEAR)
            : sg.BrewingSupplyPlanner.defaultMaxBuyPrice(purchasedItem);
      }
   }

   private Vec3 sampleWaterAimPoint(BlockPos position, Vec3 eye) {
      double fluidHeight = Math.max(MINIMUM_FLUID_HEIGHT, mc.level.getFluidState(position).getHeight(mc.level, position));
      ThreadLocalRandom random = ThreadLocalRandom.current();

      for (int attempt = 0; attempt < 8; attempt++) {
         Vec3 candidate = new Vec3(
            position.getX() + WATER_SAMPLE_MIN_X + WATER_SAMPLE_X_RANGE * random.nextDouble(),
            position.getY() + fluidHeight * (WATER_SAMPLE_MIN_HEIGHT_FRACTION + WATER_SAMPLE_HEIGHT_RANGE * random.nextDouble()),
            position.getZ() + WATER_SAMPLE_MIN_Z + WATER_SAMPLE_Z_RANGE * random.nextDouble()
         );
         BlockHitResult hit = mc.level
            .clip(new ClipContext(eye, candidate, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, mc.player));
         if (hit.getType() == HitResult.Type.BLOCK
            && mc.level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            return candidate;
         }
      }

      return Vec3.atCenterOf(position);
   }

   private long humanizeListingPrice(long price, boolean fullListing) {
      sg.AutomationTimingConfig config = timingConfig();
      if (price <= 0L) {
         return 1L;
      }

      if (!config.humanizationEnabled()) {
         return price;
      }

      long roundingStep = config.roundPriceToNearest();
      if (fullListing) {
         return roundingStep <= 0L
            ? price
            : Math.max(roundingStep, Math.round((double)price / roundingStep) * roundingStep);
      }

      if (!config.alwaysRoundRemainder()) {
         return price;
      }

      long remainderStep = config.remainderRoundTo();
      if (remainderStep <= 0L) {
         remainderStep = roundingStep > 0L ? roundingStep : (price >= HIGH_PRICE_ROUNDING_THRESHOLD ? 1000 : 100);
      }

      long roundedPrice = price / remainderStep * remainderStep;
      return roundedPrice > 0L ? roundedPrice : price;
   }

   private boolean tickAuctionPurchase() {
      if (!(mc.screen instanceof AbstractContainerScreen)) {
         return false;
      }

      if (this.buyState.hasFailure()) {
         this.stopWithReason(this.buyState.failureReason());
         return true;
      }

      AutoBrewing.BuyTask task = this.buyState.takeTask();
      if (task == null) {
         this.closeAutomationContainer();
         return true;
      }

      if (!this.canClick()) {
         return true;
      }

      if (this.balance < 0) {
         this.stopWithReason(UNKNOWN_BALANCE_AUCTION_REASON);
         return true;
      }

      if (this.buyState.awaitsStableInventory(task)) {
         return true;
      }

      String title = mc.screen.getTitle().getString();
      this.buyState.observePage(mc.player.containerMenu.containerId, title);
      if (!title.contains(SUSPICIOUS_CONFIRMATION_FRAGMENT) && !title.contains(CONFIRMATION_FRAGMENT) && !title.contains(OBFUSCATED_SUSPICIOUS_CONFIRMATION_FRAGMENT)) {
         if (this.buyState.isTaskComplete(task)) {
            this.closeAutomationContainer();
            return true;
         }

         if (this.buyState.hasPendingPurchase()) {
            boolean pendingVerification = this.buyState.awaitPurchase();
            if (this.buyState.hasFailure()) {
               this.stopWithReason(this.buyState.failureReason());
               return true;
            }

            if (pendingVerification
               || this.buyState.isTaskComplete(task)
               || this.buyState.awaitsStableInventory(task)) {
               return true;
            }
         }

         sg.AutomationTimingConfig config = timingConfig();
         if (!this.buyState.isAuctionPageReady(mc.player.containerMenu, config)) {
            return true;
         }

         sg.AuctionLotSelector.Lot lot = this.selectPurchaseLot(task, config);
         if (lot == null) {
            return this.retryPurchaseSearch(task);
         }

         if (lot.totalPrice <= this.balance) {
            this.emptyBalanceAttempts = 0;
            this.emptyBalanceMaxAttempts = 0;
            this.emptyBalanceCooldownUntilMonotonicMillis = 0L;
            if (this.isHumanizationPaused()) {
               return true;
            }

            if (!this.purchaseTimer.hasElapsed(config.betweenBuysDelayMillis(this.purchaseTimer), true)) {
               return true;
            }

            this.buyState.beginPurchase(task);
            this.quickMove(lot.slot);
            this.buyState.clearPage();
            this.scheduleThoughtPause();
            return true;
         } else {
            if (this.emptyBalanceCooldownUntilMonotonicMillis > monotonicMillis()) {
               return true;
            }

            if (!this.purchaseTimer.hasElapsed(config.zeroMoneyRetryDelayMillis(this.purchaseTimer), true)) {
               return true;
            }

            if (this.emptyBalanceMaxAttempts <= 0) {
               this.emptyBalanceMaxAttempts = Math.max(1, config.emptyBalanceMaxAttempts());
            }

            if (config.humanizationEnabled() && ++this.emptyBalanceAttempts >= this.emptyBalanceMaxAttempts) {
               long cooldownMillis = config.emptyBalanceCooldownMillis();
               this.emptyBalanceAttempts = 0;
               this.emptyBalanceMaxAttempts = 0;
               this.emptyBalanceCooldownUntilMonotonicMillis = monotonicMillis() + cooldownMillis;
               trace("не хватает денег на " + task.searchLabel + " — пауза " + cooldownMillis / MILLIS_PER_SECOND + " сек");
               return true;
            } else {
               return this.retryPurchaseSearch(task);
            }
         }
      } else {
         if (!this.buyState.hasPendingPurchase()) {
            this.closeAutomationContainer();
            return true;
         }

         if (this.buyState.hasRepeatedConfirmation(mc.player.containerMenu.containerId, title)) {
            this.stopWithReason("Обнаружено повторное окно подтверждения покупки " + task.searchLabel);
            return true;
         }

         if (this.buyState.isNewConfirmationWindow(mc.player.containerMenu.containerId, title)) {
            sg.AutomationTimingConfig confirmationConfig = timingConfig();
            long confirmationDelayMillis = title.contains(SUSPICIOUS_CONFIRM_DELAY_FRAGMENT)
               ? confirmationConfig.suspiciousPriceDelayMillis(this.buyState.pageTimer)
               : confirmationConfig.buyConfirmDelayMillis(this.buyState.pageTimer);
            if (confirmationDelayMillis > 0L && !this.buyState.pageTimer.hasElapsed(confirmationDelayMillis, false)) {
               return true;
            }

            this.buyState.recordConfirmation(mc.player.containerMenu.containerId, title);
            boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
            this.quickMove(resourcePackAccepted ? 32 : 0);
            return true;
         } else {
            boolean verified = this.buyState.awaitPurchase();
            if (this.buyState.hasFailure()) {
               this.stopWithReason(this.buyState.failureReason());
               return true;
            }

            if (verified) {
               return true;
            }

            this.closeAutomationContainer();
            return true;
         }
      }
   }

   private boolean isContainerReady() {
      return this.observedWindowId < 0 || System.currentTimeMillis() - this.windowOpenedAtMillis >= this.windowSettleDelayMillis;
   }

   private int inventoryToContainerSlot(int inventorySlot) {
      int containerSlots = this.containerSlotCount();
      if (containerSlots <= 0) {
         return -1;
      } else {
         return inventorySlot >= 9
            ? containerSlots + (inventorySlot - 9)
            : containerSlots + 27 + inventorySlot;
      }
   }

   private static long randomizedActionDelayMillis() {
      ThreadLocalRandom random = ThreadLocalRandom.current();
      long delayMillis = ACTION_DELAY_BASE_MILLIS
         + Math.round((random.nextDouble() + random.nextDouble()) * ACTION_DELAY_TRIANGULAR_FACTOR * ACTION_DELAY_RANGE_MILLIS);
      if (random.nextDouble() < ACTION_EXTRA_PAUSE_CHANCE) {
         delayMillis += ACTION_EXTRA_PAUSE_BASE_MILLIS + random.nextInt(301);
      }

      return delayMillis;
   }

   @Override
   protected void onEnabled() {
      syncSession();
      super.onEnabled();
      this.resetState();
      if (this.autoInvisibilitySetting.getValue() && mc.player != null && !this.isInvisibilityRecipe() && this.findInvisibilitySlot() == -1) {
         ClientChat.send(MISSING_INVISIBILITY_REASON);
         this.revokeCurrentOwner();
         this.setEnabled(false);
      } else {
         if (!pauseOptionCaptured) {
            pauseOptionCaptured = true;
            previousPauseOnLostFocus = mc.options.pauseOnLostFocus;
         }

         if (mc.options.pauseOnLostFocus) {
            mc.options.pauseOnLostFocus = false;
         }

         this.showPotionCost();
      }
   }

   private boolean isInvisibilityPotion(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
         if (contents == null) {
            return false;
         }

         for (MobEffectInstance effect : contents.getAllEffects()) {
            if (effect.getEffect() == MobEffects.INVISIBILITY) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private sg.AuctionLotSelector.Lot selectPurchaseLot(AutoBrewing.BuyTask task, sg.AutomationTimingConfig config) {
      double maxUnitPrice = task.maxStackPrice / AUCTION_STACK_PRICE_DIVISOR;
      int remainingCount = Math.max(0, task.targetCount - this.buyState.ingredientCount(task.item));
      return sg.AuctionLotSelector.selectLot(
         mc.player.containerMenu,
         stack -> stack.getItem() == task.item,
         remainingCount,
         maxUnitPrice,
         this.balance,
         false,
         config
      );
   }

   private void loadSessionState(AutoBrewing.State state) {
      this.actionTimer = state.actionTimer;
      this.searchTimer = state.searchTimer;
      this.lastWaterUseTick = state.lastWaterUseTick;
      this.lastBottleProgressTick = state.lastBottleProgressTick;
      if (state.aim == null) {
         state.aim = new AutoBrewing.Aim();
      }

      this.aim = state.aim;
      this.pendingInventorySyncAtMillis = state.pendingInventorySyncAtMillis;
      this.observedWindowId = state.observedWindowId;
      this.windowOpenedAtMillis = state.windowOpenedAtMillis;
      this.windowSettleDelayMillis = state.windowSettleDelayMillis;
      this.invisibilityRetryAtMillis = state.invisibilityRetryAtMillis;
      this.chestRetryAtMillis = state.chestRetryAtMillis;
      this.chestWindowId = state.chestWindowId;
      this.splitWholeStack = state.splitWholeStack;
      this.splitCursorReturnPending = state.splitCursorReturnPending;
      this.sellOpenTimer = state.sellOpenTimer;
      this.balance = state.balance;
      this.lastFailureReason = state.lastFailureReason;
      this.pendingEnvironmentReason = state.pendingEnvironmentReason;
      this.environmentMissingSinceMillis = state.environmentMissingSinceMillis;
      this.pendingPoint = state.pendingPoint;
      this.pendingPointPosition = state.pendingPointPosition;
      this.pendingPointAtMillis = state.pendingPointAtMillis;
      this.bottleProgressPosition = state.bottleProgressPosition;
      this.previousEmptyBottleCount = state.previousEmptyBottleCount;
      this.previousWaterBottleCount = state.previousWaterBottleCount;
      this.bottleProgressAtMillis = state.bottleProgressAtMillis;
      this.storageTimer = state.storageTimer;
      this.needsStorageClear = state.needsStorageClear;
      this.storageClearUntilMillis = state.storageClearUntilMillis;
      this.usingInvisibility = state.usingInvisibility;
      this.invisibilityTimer = state.invisibilityTimer;
      this.sellStep = state.sellStep;
      this.sellWorkflowTimer = state.sellWorkflowTimer;
      this.listingPrice = state.listingPrice;
      this.listingCount = state.listingCount;
      this.sellThoughtPauseUntilMillis = state.sellThoughtPauseUntilMillis;
      this.sellThoughtStarted = state.sellThoughtStarted;
      this.storageRetryTimer = state.storageRetryTimer;
      this.purchaseTimer = state.purchaseTimer;
      this.buyState = state.purchaseState;
      this.screenSignature = state.screenSignature;
      this.screenUnchangedSinceMillis = state.screenUnchangedSinceMillis;
      if (state.pointPositions == null) {
         state.pointPositions = new EnumMap<>(AutoBrewing.Point.class);
      }

      if (state.standState == null) {
         state.standState = new AutoBrewing.BStandState();
      }

      this.pointPositions = state.pointPositions;
      this.standState = state.standState;
      this.completedActions = state.completedActions;
      this.thoughtPauseEvery = state.thoughtPauseEvery;
      this.thoughtPauseUntilMonotonicMillis = state.thoughtPauseUntilMonotonicMillis;
      this.emptyBalanceAttempts = state.emptyBalanceAttempts;
      this.emptyBalanceMaxAttempts = state.emptyBalanceMaxAttempts;
      this.emptyBalanceCooldownUntilMonotonicMillis = state.emptyBalanceCooldownUntilMonotonicMillis;
      this.splitClicksRemaining = state.splitClicksRemaining;
      this.splitWindowId = state.splitWindowId;
      this.splitSourceSlot = state.splitSourceSlot;
      this.splitDestinationSlot = state.splitDestinationSlot;
      this.splitTimer = state.splitTimer;
      this.afkTurns = state.afkTurns;
   }

   private int inventoryToPlayerMenuSlot(int inventorySlot) {
      if (inventorySlot >= 9 && inventorySlot <= 35) {
         return inventorySlot;
      } else {
         return inventorySlot >= 0 && inventorySlot <= 8 ? inventorySlot + 36 : -1;
      }
   }

   private void scheduleThoughtPause() {
      sg.AutomationTimingConfig config = timingConfig();
      if (config.humanizationEnabled()) {
         if (this.thoughtPauseEvery <= 0) {
            this.thoughtPauseEvery = config.thoughtPauseEvery();
         }

         if (++this.completedActions >= this.thoughtPauseEvery) {
            this.completedActions = 0;
            this.thoughtPauseEvery = config.thoughtPauseEvery();
            if (!(ThreadLocalRandom.current().nextDouble() >= config.thoughtPauseChance())) {
               this.thoughtPauseUntilMonotonicMillis = monotonicMillis() + config.thoughtPauseMillis();
            }
         }
      }
   }

   private int countInvisibilityStacks() {
      if (mc.player == null) {
         return 0;
      }

      Inventory inventory = mc.player.getInventory();
      int stackCount = 0;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         if (this.isInvisibilityPotion(inventory.items.get(inventorySlot))) {
            stackCount++;
         }
      }

      return stackCount;
   }

   private String sellPriceText() {
      sg.BotAccountConfig config = currentBotConfig();
      return config != null && !config.brewSellPrice.isEmpty() ? config.brewSellPrice : this.sellPriceSetting.getValue();
   }

   private boolean preparePotionSale(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      if (this.isStorageClearPaused()) {
         return false;
      }

      int unitPrice = this.parseNonnegativeInt(this.sellPriceText());
      if (unitPrice <= 0) {
         this.stopWithReason(MISSING_SELL_PRICE_REASON);
         return true;
      }

      int listingCount = this.parseNonnegativeInt(this.sellCountText());
      if (listingCount < 1) {
         listingCount = 1;
      }

      if (listingCount > 64) {
         listingCount = 64;
      }

      int potionSlot = this.findLargestPotionGroup(recipe);
      if (potionSlot == -1) {
         this.resetSellWorkflow();
         return false;
      }

      ItemStack template = mc.player.getInventory().getItem(potionSlot).copy();
      if (this.autoInvisibilitySetting.getValue()
         && this.isInvisibilityPotion(template)
         && this.sellStep == AutoBrewing.SgStep.OPEN
         && !this.isSellGuiOpen()
         && this.countMatchingPotionItems(template, recipe) - listingCount < 1) {
         this.resetSellWorkflow();
         return false;
      }

      sg.BrewingSupplyPlanner.PotionRecipe listingRecipe = recipe;
      ItemStack listingTemplate = template;
      int exactCount = listingCount;
      Predicate<ItemStack> listingPredicate = stack -> sg.BrewingSupplyPlanner.matchesFinalPotion(
            stack, listingRecipe
         )
         && ItemStack.isSameItemSameComponents(stack, listingTemplate)
         && stack.getCount() == exactCount;
      if (this.sellStep == AutoBrewing.SgStep.OPEN && !this.isSellGuiOpen()) {
         boolean inventoryOpen = mc.screen == null && mc.player.containerMenu == mc.player.inventoryMenu;
         int matchingSlot = this.findMatchingPotionStack(template, recipe, listingCount);
         int stackCount = matchingSlot == -1 ? -1 : mc.player.getInventory().getItem(matchingSlot).getCount();
         if (matchingSlot != -1 && stackCount == listingCount) {
            boolean finished = this.tickSellWorkflow(listingPredicate, unitPrice, listingCount);
            if (finished) {
               this.resetSellWorkflow();
               return false;
            } else {
               return true;
            }
         } else if (!inventoryOpen) {
            if (mc.screen instanceof ChatScreen) {
               return true;
            }

            this.closeAutomationContainer();
            return true;
         } else if (matchingSlot == -1 || stackCount < listingCount) {
            if (sg.InventoryTransferController.consolidateInventoryStacks(
               mc,
               stack -> sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)
                  && ItemStack.isSameItemSameComponents(stack, template),
               template.getMaxStackSize(),
               this.actionTimer,
               this::canClick,
               this::stopWithReason
            )) {
               return true;
            }

            this.resetSellWorkflow();
            return false;
         } else if (!this.canClick()) {
            return true;
         } else if (!this.splitInventoryStack(matchingSlot, listingCount)) {
            this.resetSellWorkflow();
            return false;
         } else {
            return true;
         }
      } else {
         boolean finished = this.tickSellWorkflow(listingPredicate, unitPrice, listingCount);
         if (finished) {
            this.resetSellWorkflow();
            return false;
         } else {
            return true;
         }
      }
   }

   private boolean validateEnvironment(List<sg.BrewingStandLogic.BrewView> stands) {
      if (this.waitForEnvironment(stands.size() >= 6, MISSING_BREWING_STANDS_REASON)) {
         return false;
      } else if (this.waitForEnvironment(this.hasPoint(AutoBrewing.Point.WorkBench), MISSING_CRAFTING_TABLE_REASON)
         || this.waitForEnvironment(this.hasPoint(AutoBrewing.Point.Water), MISSING_WATER_REASON)) {
         return false;
      } else {
         return this.isAutoSellEnabled() ? true : !this.autoBuySetting.getValue() || !this.waitForEnvironment(this.hasPoint(AutoBrewing.Point.Chest), MISSING_CHEST_REASON);
      }
   }

   private int countFinishedPotions(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      Inventory inventory = mc.player.getInventory();
      int total = 0;

      for (int inventorySlot = 0; inventorySlot < inventory.items.size(); inventorySlot++) {
         ItemStack stack = inventory.items.get(inventorySlot);
         if (sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe)) {
            total += stack.getCount();
         }
      }

      return total;
   }

   private boolean retryPurchaseSearch(AutoBrewing.BuyTask task) {
      if (task == null) {
         return true;
      }

      if (!this.buyState.canRetryTask(task, true)) {
         this.buyState.removeTask(task);
         this.closeAutomationContainer();
         return true;
      }

      if (!this.buyState.canRefresh(task, timingConfig())) {
         return true;
      }

      if (this.buyState.hasExhaustedRefreshBatch(task)) {
         this.buyState.resetRefreshBatch(task);
         this.closeAutomationContainer();
         return true;
      }

      if (task.pagesVisited < 3 && this.hasNextAuctionPage()) {
         if (!this.purchaseTimer.hasElapsed(timingConfig().pageFlipDelayMillis(this.purchaseTimer), false)) {
            return true;
         }

         if (this.nextAuctionPage()) {
            task.pagesVisited++;
            task.lastRefreshAtMillis = System.currentTimeMillis();
            task.refreshTimer.reset();
            this.purchaseTimer.reset();
            return true;
         }

         task.pagesVisited = 3;
      } else {
         task.pagesVisited = 3;
      }

      if (mc.screen.getTitle().getString().toLowerCase().contains(STORAGE_LOWERCASE_TITLE_FRAGMENT) && this.storageRetryTimer.hasElapsed(STORAGE_CLOSE_DELAY_MILLIS, true)) {
         mc.player.closeContainer();
         return true;
      } else if (!this.refreshAuction()) {
         this.stopWithReason(AUCTION_REFRESH_FAILURE_REASON);
         return true;
      } else {
         this.buyState.recordRefresh(task);
         return true;
      }
   }

   private boolean isWithinInteractionDistance(BlockPos position) {
      return position != null && mc.player.distanceToSqr(Vec3.atCenterOf(position)) < INTERACTION_DISTANCE_SQUARED;
   }

   private static final class Aim {
      BlockPos targetPosition;
      Vec3 targetPoint;
      Vec3 previousEyePosition;
      int missedRayTicks;
      int aimResamples;
      int lastAimTick;
      final HumanTurn yawTurn;
      final HumanTurn pitchTurn;
      final Random random;
      private HumanPersona persona;
      private static final int INITIAL_AIM_TICK = -1073741824;

      private Aim() {
         this.lastAimTick = INITIAL_AIM_TICK;
         this.yawTurn = new HumanTurn();
         this.pitchTurn = new HumanTurn();
         this.random = new Random();
      }

      void reset() {
         this.targetPosition = null;
         this.targetPoint = null;
         this.previousEyePosition = null;
         this.missedRayTicks = 0;
         this.aimResamples = 0;
         this.yawTurn.reset();
         this.pitchTurn.reset();
      }

      HumanPersona personaFor(String accountName) {
         String name = accountName == null ? "" : accountName;
         if (this.persona == null || !this.persona.name().equals(name)) {
            this.persona = HumanPersona.of(name);
         }

         return this.persona;
      }
   }

   private final class BStandState {
      private final List<BlockPos> standPositions = new ArrayList<>();
      private final Map<BlockPos, sg.BrewingStandLogic.StandPhase> phases = new HashMap<>();
      private final Map<BlockPos, Long> blockedUntilMillis = new HashMap<>();
      private final Map<BlockPos, AutoBrewing.BrewRender> renderSnapshots = new HashMap<>();
      private final Map<BlockPos, Long> lastEmptyOpenAtMillis = new HashMap<>();
      private boolean serverCompletionEvents;
      private sg.BrewingSupplyPlanner.PotionRecipe recipe;
      private BlockPos openedPosition;
      private BlockPos openingPosition;
      private long openingStartedAtMillis;
      private long lastOpeningClickAtMillis;
      private BlockPos recentlyVisitedPosition;
      private long recentlyVisitedAtMillis;
      private static final double MAX_STAND_DISTANCE_SQUARED = 63.99;
      private static final long RECENT_VISIT_MILLIS = 1000L;
      private static final float INITIAL_BEST_ANGLE = Float.MAX_VALUE;
      private static final long SERVER_EVENT_FALLBACK_MARGIN_MILLIS = 4000L;
      private static final long TIMER_FALLBACK_MARGIN_MILLIS = 300L;
      private static final long MILLIS_PER_TICK = 50L;
      private static final long DEFAULT_BREW_MILLIS = 20000L;
      private static final String SERVER_COMPLETION_NOTICE = "сервер присылает «доварилось» (событие 1035) — конец варки ждём по нему, таймер только страховкой";
      private static final long MIN_SNAPSHOT_FRESH_MILLIS = 1500L;
      private static final long EMPTY_REOPEN_WINDOW_MILLIS = 60000L;
      private static final long EMPTY_REOPEN_BLOCK_MILLIS = 30000L;
      private static final double STALE_ENTRY_DISTANCE_SQUARED = 256.0;

      private boolean canRetryOpening() {
         return this.lastOpeningClickAtMillis <= 0L || System.currentTimeMillis() - this.lastOpeningClickAtMillis >= AutoBrewing.this.pendingPointRetryMillis();
      }

      private void captureRenderSnapshot(
         sg.BrewingStandLogic.BrewView view,
         long nowMillis,
         boolean force,
         sg.BrewingSupplyPlanner.PotionRecipe recipe
      ) {
         if (view != null && view.position != null) {
            if (force || view.phase != sg.BrewingStandLogic.StandPhase.Empty || sg.BrewingStandLogic.hasContentsOrActiveBrew(view)) {
               this.renderSnapshots
                  .put(
                     view.position.immutable(),
                     AutoBrewing.BrewRender.capture(view, nowMillis, recipe)
                  );
            }
         }
      }

      private sg.BrewingStandLogic.BrewView selectNextStand(
         sg.BrewingSupplyPlanner.PotionRecipe recipe,
         sg.BrewingSupplyPlanner.InventoryState inventoryState,
         List<sg.BrewingStandLogic.BrewView> stands
      ) {
         if (!stands.isEmpty() && MinecraftAccess.mc.player != null) {
            int fillableSlots = this.countFillableBottleSlots(stands);
            boolean recentVisit = this.recentlyVisitedPosition != null && System.currentTimeMillis() - this.recentlyVisitedAtMillis < RECENT_VISIT_MILLIS;
            Rotation currentRotation = new Rotation(MinecraftAccess.mc.player);
            sg.BrewingStandLogic.BrewView bestStand = null;
            sg.BrewingStandLogic.BrewView recentStand = null;
            float bestAngle = INITIAL_BEST_ANGLE;
            long nowMillis = System.currentTimeMillis();

            for (sg.BrewingStandLogic.BrewView stand : stands) {
               if (this.isStandAvailable(stand.position)) {
                  boolean needsInspection = this.needsBottleInspection(stand.position, nowMillis);
                  if (needsInspection
                     || sg.BrewingStandLogic.hasAvailableAction(stand, inventoryState, recipe)
                        && this.canServiceStand(stand, inventoryState, recipe, fillableSlots)) {
                     if (recentVisit && stand.position.equals(this.recentlyVisitedPosition)) {
                        recentStand = stand;
                     } else {
                        float angle = currentRotation.angularDistance(AutoBrewing.this.rotationTo(Vec3.atCenterOf(stand.position)));
                        if (angle < bestAngle) {
                           bestAngle = angle;
                           bestStand = stand;
                        }
                     }
                  }
               }
            }

            return bestStand != null ? bestStand : recentStand;
         } else {
            return null;
         }
      }

      private void markBrewing(BlockPos position, sg.BrewingStandLogic.BrewView view, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         if (position != null && view != null) {
            this.renderSnapshots
               .put(
                  position.immutable(),
                  AutoBrewing.BrewRender.captureBrew(view, System.currentTimeMillis(), recipe)
               );
         }

         long fallbackMarginMillis = this.serverCompletionEvents ? SERVER_EVENT_FALLBACK_MARGIN_MILLIS : TIMER_FALLBACK_MARGIN_MILLIS;
         this.blockStand(
            position,
            view != null && view.brewingTicks > 0
               ? view.brewingTicks * MILLIS_PER_TICK + fallbackMarginMillis
               : DEFAULT_BREW_MILLIS + fallbackMarginMillis
         );
      }

      private void blockStand(BlockPos position, long durationMillis) {
         if (position != null) {
            BlockPos immutablePosition = position.immutable();
            this.recordVisit(immutablePosition);
            this.blockedUntilMillis.put(immutablePosition, System.currentTimeMillis() + durationMillis);
         }
      }

      private boolean hasStands() {
         return !this.standPositions.isEmpty();
      }

      private boolean needsBottleInspection(BlockPos position, long nowMillis) {
         if (this.isSnapshotUsable(position, nowMillis)) {
            return false;
         }

         BlockState blockState = MinecraftAccess.mc.level.getBlockState(position);
         if (!(blockState.getBlock() instanceof BrewingStandBlock)) {
            return false;
         }

         for (int bottleIndex = 0; bottleIndex < 3; bottleIndex++) {
            if (blockState.getValue(BrewingStandBlock.HAS_BOTTLE[bottleIndex])) {
               return true;
            }
         }

         return false;
      }

      private boolean isStandBlocked(BlockPos position) {
         if (position == null) {
            return false;
         } else {
            Long blockedUntilMillis = this.blockedUntilMillis.get(position);
            if (blockedUntilMillis == null) {
               return false;
            } else if (System.currentTimeMillis() >= blockedUntilMillis) {
               this.blockedUntilMillis.remove(position);
               return false;
            } else {
               return true;
            }
         }
      }

      private boolean isOpening() {
         return this.openingPosition != null;
      }

      private void recordEmptyOpen(BlockPos position) {
         long nowMillis = System.currentTimeMillis();
         Long previousOpenAtMillis = this.lastEmptyOpenAtMillis.put(position.immutable(), nowMillis);
         if (previousOpenAtMillis != null && nowMillis - previousOpenAtMillis < EMPTY_REOPEN_WINDOW_MILLIS) {
            this.blockStand(position, EMPTY_REOPEN_BLOCK_MILLIS);
            AutoBrewing.trace("стойка " + position.toShortString() + " второй раз за минуту открыта впустую — пропускаю 30 с");
         }
      }

      private sg.BrewingStandLogic.BrewView currentView(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         sg.BrewingStandLogic.BrewView view = sg.BrewingStandLogic.readCurrentView(
            MinecraftAccess.mc.level,
            MinecraftAccess.mc.player,
            this.openedPosition,
            this.phases,
            recipe,
            this.openedPosition,
            MinecraftAccess.mc.player != null ? MinecraftAccess.mc.player.containerMenu : null
         );
         if (view != null) {
            this.captureRenderSnapshot(view, System.currentTimeMillis(), true, recipe);
         }

         return view;
      }

      private long openingElapsedMillis() {
         return this.openingStartedAtMillis <= 0L ? 0L : System.currentTimeMillis() - this.openingStartedAtMillis;
      }

      private List<sg.BrewingStandLogic.BrewView> views(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         if (this.recipe != recipe) {
            this.renderSnapshots.clear();
            this.phases.clear();
            this.recipe = recipe;
         }

         List<sg.BrewingStandLogic.BrewView> scannedViews = sg.BrewingStandLogic.readViews(
            MinecraftAccess.mc.level, MinecraftAccess.mc.player, this.standPositions, this.phases, recipe, MAX_STAND_DISTANCE_SQUARED
         );
         List<sg.BrewingStandLogic.BrewView> views = new ArrayList<>(scannedViews.size());
         long nowMillis = System.currentTimeMillis();

         for (sg.BrewingStandLogic.BrewView view : scannedViews) {
            views.add(this.viewWithFallback(view, nowMillis, recipe));
         }

         return views;
      }

      private List<BlockPos> positions() {
         return this.standPositions;
      }

      private int countFillableBottleSlots(List<sg.BrewingStandLogic.BrewView> stands) {
         int fillableSlots = 0;

         for (sg.BrewingStandLogic.BrewView stand : stands) {
            if (sg.BrewingStandLogic.canFillWithWater(stand)
               && stand.phase != sg.BrewingStandLogic.StandPhase.Ready
               && stand.phase != sg.BrewingStandLogic.StandPhase.Blocked
               && stand.emptyBottleSlots > 0
               && this.isStandAvailable(stand.position)) {
               fillableSlots += stand.emptyBottleSlots;
            }
         }

         return fillableSlots;
      }

      private void beginOpening(BlockPos position) {
         this.openingPosition = position == null ? null : position.immutable();
         this.openingStartedAtMillis = System.currentTimeMillis();
         this.lastOpeningClickAtMillis = this.openingStartedAtMillis;
      }

      private void clearOpenStand() {
         this.openedPosition = null;
         this.clearOpening();
      }

      private void onServerBrewComplete(BlockPos position, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         if (this.standPositions.contains(position)) {
            if (!this.serverCompletionEvents) {
               this.serverCompletionEvents = true;
               AutoBrewing.trace(SERVER_COMPLETION_NOTICE);
            }

            AutoBrewing.BrewRender snapshot = this.renderSnapshots.get(position);
            if (snapshot != null
               && snapshot.brewView() != null
               && sg.BrewingStandLogic.isRunningPhase(snapshot.brewView().phase)) {
               sg.BrewingStandLogic.BrewView view = sg.BrewingStandLogic.copyView(snapshot.brewView());
               sg.BrewingStandLogic.predictStageCompletion(view, snapshot.brewView().phase, recipe);
               this.renderSnapshots
                  .put(
                     position.immutable(),
                     new AutoBrewing.BrewRender(view, System.currentTimeMillis(), 0L, recipe)
                  );
            } else {
               this.renderSnapshots.remove(position);
            }

            this.blockedUntilMillis.remove(position);
         }
      }

      private void setPositions(List<BlockPos> positions) {
         this.standPositions.clear();

         for (BlockPos position : positions) {
            this.standPositions.add(position.immutable());
         }

         if (MinecraftAccess.mc.player != null) {
            BlockPos playerPosition = MinecraftAccess.mc.player.blockPosition();
            Predicate<BlockPos> farAway = candidatePosition -> candidatePosition.distSqr(playerPosition) > STALE_ENTRY_DISTANCE_SQUARED;
            this.phases.keySet().removeIf(farAway);
            this.blockedUntilMillis.keySet().removeIf(farAway);
            this.renderSnapshots.keySet().removeIf(farAway);
            this.lastEmptyOpenAtMillis.keySet().removeIf(farAway);
         }
      }

      private BlockPos openingPosition() {
         return this.openingPosition;
      }

      private sg.BrewingStandLogic.BrewView viewWithFallback(
         sg.BrewingStandLogic.BrewView view, long nowMillis, sg.BrewingSupplyPlanner.PotionRecipe recipe
      ) {
         if (view != null && view.position != null) {
            BlockPos position = view.position.immutable();
            AutoBrewing.BrewRender snapshot = this.renderSnapshots.get(position);
            if (snapshot != null
               && snapshot.isUseFallback(view)
               && this.isSnapshotUsable(position, nowMillis)) {
               return snapshot.viewAt(nowMillis);
            }

            this.captureRenderSnapshot(view, nowMillis, false, recipe);
            return view;
         } else {
            return view;
         }
      }

      private boolean isStandAvailable(BlockPos position) {
         return AutoBrewing.this.isWithinInteractionDistance(position) && !this.isStandBlocked(position);
      }

      private void clearOpening() {
         this.openingPosition = null;
         this.openingStartedAtMillis = 0L;
         this.lastOpeningClickAtMillis = 0L;
      }

      private void finishOpening() {
         if (this.openingPosition != null) {
            this.openedPosition = this.openingPosition.immutable();
         }

         this.clearOpening();
      }

      private boolean canServiceStand(
         sg.BrewingStandLogic.BrewView view,
         sg.BrewingSupplyPlanner.InventoryState inventoryState,
         sg.BrewingSupplyPlanner.PotionRecipe recipe,
         int fillableSlots
      ) {
         if (view.phase == sg.BrewingStandLogic.StandPhase.Ready) {
            return AutoBrewing.this.hasRoomForPotions(recipe);
         }

         if (sg.BrewingStandLogic.isBlockedOrHasIncompatibleIngredient(view, recipe)) {
            return AutoBrewing.this.hasEmptyInventorySlot();
         }

         if (sg.BrewingStandLogic.canRefuelIngredient(view, inventoryState, recipe)) {
            return true;
         }

         for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
            if (sg.BrewingStandLogic.canStartStage(view, inventoryState, recipe, stageIndex)) {
               return true;
            }
         }

         return !AutoBrewing.canFillStand(view, inventoryState, recipe)
            ? false
            : inventoryState.emptyBottles <= 0 || inventoryState.waterBottles >= fillableSlots;
      }

      private void recordOpeningClick() {
         this.lastOpeningClickAtMillis = System.currentTimeMillis();
      }

      private boolean isSnapshotUsable(BlockPos position, long nowMillis) {
         AutoBrewing.BrewRender snapshot = this.renderSnapshots.get(position);
         return snapshot != null && snapshot.brewView() != null
            ? nowMillis - snapshot.capturedAt() < MIN_SNAPSHOT_FRESH_MILLIS
               || snapshot.bottlesMatch(MinecraftAccess.mc.level.getBlockState(position))
            : false;
      }

      private void recordVisit(BlockPos position) {
         this.recentlyVisitedPosition = position == null ? null : position.immutable();
         this.recentlyVisitedAtMillis = System.currentTimeMillis();
      }

      private void reset() {
         this.openedPosition = null;
         this.openingPosition = null;
         this.openingStartedAtMillis = 0L;
         this.lastOpeningClickAtMillis = 0L;
         this.recentlyVisitedPosition = null;
         this.recentlyVisitedAtMillis = 0L;
         this.lastEmptyOpenAtMillis.clear();
      }
   }

   private record BrewRender(sg.BrewingStandLogic.BrewView brewView, long capturedAt, long brewEndsAt, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      private boolean bottlesMatch(BlockState blockState) {
         if (this.brewView != null && blockState.getBlock() instanceof BrewingStandBlock) {
            for (int bottleIndex = 0; bottleIndex < 3; bottleIndex++) {
               ItemStack stack = this.brewView.bottles[bottleIndex];
               boolean hasBottle = stack != null && !stack.isEmpty();
               if (hasBottle != blockState.getValue(BrewingStandBlock.HAS_BOTTLE[bottleIndex])) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      }

      private static AutoBrewing.BrewRender capture(
         sg.BrewingStandLogic.BrewView view, long nowMillis, sg.BrewingSupplyPlanner.PotionRecipe recipe
      ) {
         sg.BrewingStandLogic.BrewView snapshot = sg.BrewingStandLogic.copyView(view);
         long endsAtMillis = 0L;
         if (sg.BrewingStandLogic.hasIngredientOrActiveBrew(snapshot)) {
            int stageIndex = sg.BrewingStandLogic.stageIndex(snapshot.phase);
            if (stageIndex >= 0) {
               snapshot.phase = sg.BrewingStandLogic.runningPhase(stageIndex);
            }

            if (snapshot.brewingTicks > 0) {
               endsAtMillis = nowMillis + snapshot.brewingTicks * 50L;
            }
         }

         return new AutoBrewing.BrewRender(snapshot, nowMillis, endsAtMillis, recipe);
      }

      private sg.BrewingStandLogic.BrewView viewAt(long nowMillis) {
         sg.BrewingStandLogic.BrewView view = sg.BrewingStandLogic.copyView(this.brewView);
         if (view == null) {
            return null;
         }

         if (this.brewEndsAt > 0L && nowMillis < this.brewEndsAt) {
            long remainingMillis = Math.max(50L, this.brewEndsAt - nowMillis);
            view.brewingTicks = (int)Math.max(1L, (remainingMillis + 49L) / 50L);
            int stageIndex = sg.BrewingStandLogic.stageIndex(this.brewView.phase);
            if (stageIndex >= 0) {
               view.phase = sg.BrewingStandLogic.runningPhase(stageIndex);
            }

            return view;
         } else {
            if (this.brewEndsAt > 0L) {
               sg.BrewingStandLogic.predictStageCompletion(view, this.brewView.phase, this.recipe);
            }

            return view;
         }
      }

      private boolean isUseFallback(sg.BrewingStandLogic.BrewView currentView) {
         return this.brewView != null && this.brewView.phase != sg.BrewingStandLogic.StandPhase.Empty ? !sg.BrewingStandLogic.hasContentsOrActiveBrew(currentView) : false;
      }

      private static AutoBrewing.BrewRender captureBrew(
         sg.BrewingStandLogic.BrewView view, long nowMillis, sg.BrewingSupplyPlanner.PotionRecipe recipe
      ) {
         sg.BrewingStandLogic.BrewView snapshot = sg.BrewingStandLogic.copyView(view);
         int stageIndex = snapshot == null ? -1 : sg.BrewingStandLogic.stageIndex(snapshot.phase);
         if (snapshot != null && stageIndex >= 0) {
            snapshot.phase = sg.BrewingStandLogic.runningPhase(stageIndex);
         }

         long durationMillis = snapshot != null && snapshot.brewingTicks > 0
            ? snapshot.brewingTicks * 50L
            : sg.BrewingStandLogic.brewDurationMillis();
         if (snapshot != null && snapshot.brewingTicks <= 0 && stageIndex >= 0) {
            snapshot.brewingTicks = (int)Math.max(1L, (durationMillis + 49L) / 50L);
         }

         return new AutoBrewing.BrewRender(
            snapshot, nowMillis, nowMillis + durationMillis, recipe
         );
      }
   }

   private static final class BuyState {
      private final Deque<AutoBrewing.BuyTask> tasks = new ArrayDeque<>();
      private final Map<Item, Integer> attemptsSinceGrowth = new HashMap<>();
      private final Map<Item, Integer> ingredientCounts = new HashMap<>();
      private final Map<Item, Integer> actualInventoryCounts = new HashMap<>();
      private final Map<Item, Integer> stableInventoryCounts = new HashMap<>();
      private final Map<Item, Integer> previousIngredientCounts = new HashMap<>();
      private final Map<Item, Map<Integer, AutoBrewing.BuyState.InvSlotSeen>> slotObservations = new HashMap<>();
      private AutoBrewing.BuyTask currentTask;
      private boolean inConfirmationScreen;
      private long lastSearchAtMillis;
      private long pageOpenedAtMillis;
      private final Stopwatch pageTimer = new Stopwatch();
      private int pageWindowId = -1;
      private String pageTitle = "";
      private AutoBrewing.BuyState.PAuctionBuy pendingPurchase;
      private String failureReason = "";
      private sg.BrewingSupplyPlanner.RequireState requirements;
      private sg.BrewingSupplyPlanner.PotionRecipe recipe;
      private static final long PURCHASE_TIMEOUT_MILLIS = 4000L;
      private static final long MIN_SEARCH_SETTLE_MILLIS = 300L;
      private static final long PAGE_FALLBACK_DELAY_NUMERATOR = 3L;
      private static final long PAGE_FALLBACK_DELAY_DENOMINATOR = 2L;
      private static final long STABLE_INVENTORY_MILLIS = 1000L;

      private void reset() {
         this.attemptsSinceGrowth.clear();
         this.ingredientCounts.clear();
         this.actualInventoryCounts.clear();
         this.stableInventoryCounts.clear();
         this.previousIngredientCounts.clear();
         this.slotObservations.clear();
         this.pendingPurchase = null;
         this.clearTasks();
      }

      private void recordPageChange() {
         this.lastSearchAtMillis = System.currentTimeMillis();
      }

      private AutoBrewing.BuyTask peekTask() {
         return this.currentTask != null ? this.currentTask : this.tasks.peekFirst();
      }

      private boolean isNewConfirmationWindow(int windowId, String title) {
         return this.pendingPurchase != null && this.pendingPurchase.isNewConfirmationWindow(windowId, title);
      }

      private AutoBrewing.BuyTask takeTask() {
         return this.currentTask != null ? this.currentTask : (this.currentTask = this.tasks.pollFirst());
      }

      private void setConfirmationScreen(boolean confirming) {
         this.inConfirmationScreen = confirming;
      }

      private void clearTasks() {
         this.tasks.clear();
         this.currentTask = null;
         this.clearPage();
         this.lastSearchAtMillis = 0L;
         this.failureReason = "";
         this.requirements = null;
         this.recipe = null;
      }

      private String failureReason() {
         return this.failureReason;
      }

      private int stableCount(Item item) {
         return this.stableInventoryCounts.getOrDefault(item, 0);
      }

      private void recordConfirmation(int windowId, String title) {
         if (this.pendingPurchase != null) {
            this.pendingPurchase.recordConfirmation(windowId, title);
         }
      }

      private boolean hasDeficit(Item item) {
         return this.requirements != null && this.recipe != null ? this.rawDeficit(item, this.requirements, this.recipe) > 0 : false;
      }

      private boolean awaitsStableInventory(AutoBrewing.BuyTask task) {
         return task != null
            && this.pendingPurchase == null
            && this.ingredientCount(task.item) >= task.targetCount
            && this.stableCount(task.item) < task.targetCount;
      }

      private void removeTask(AutoBrewing.BuyTask task) {
         if (task != null) {
            if (this.currentTask == task) {
               this.currentTask = null;
            }

            this.tasks.removeIf(candidateTask -> candidateTask == task);
            this.clearPage();
            this.lastSearchAtMillis = 0L;
         }
      }

      private int ingredientCount(Item item) {
         return this.ingredientCounts.getOrDefault(item, 0);
      }

      private int actualCount(Item item) {
         return this.actualInventoryCounts.getOrDefault(item, 0);
      }

      private void pruneTasks() {
         if (this.currentTask != null && (this.isTaskComplete(this.currentTask) || !this.hasDeficit(this.currentTask.item))) {
            this.currentTask = null;
         }

         Deque<AutoBrewing.BuyTask> remainingTasks = new ArrayDeque<>();

         for (AutoBrewing.BuyTask task : this.tasks) {
            if (!this.isTaskComplete(task) && this.hasDeficit(task.item)) {
               remainingTasks.addLast(task);
            }
         }

         this.tasks.clear();
         this.tasks.addAll(remainingTasks);
         if (this.currentTask == null) {
            this.currentTask = this.tasks.pollFirst();
         }
      }

      private boolean hasTaskFor(Item item) {
         if (this.currentTask != null && this.currentTask.item == item && !this.isTaskComplete(this.currentTask)) {
            return true;
         }

         for (AutoBrewing.BuyTask task : this.tasks) {
            if (task.item == item && !this.isTaskComplete(task)) {
               return true;
            }
         }

         return false;
      }

      private boolean hasExhaustedRefreshBatch(AutoBrewing.BuyTask task) {
         return task != null && task.refreshAttempts >= 4;
      }

      private void enqueueDeficit(
         Item item, sg.BrewingSupplyPlanner.RequireState requirements, sg.BrewingSupplyPlanner.PotionRecipe recipe
      ) {
         int deficit = this.deficitCount(item, requirements, recipe);
         if (deficit > 0) {
            this.tasks.addLast(new AutoBrewing.BuyTask(item, this.ingredientCount(item) + deficit));
         }
      }

      private void observePage(int windowId, String title) {
         if (this.pageWindowId != windowId || !Objects.equals(this.pageTitle, title)) {
            this.pageWindowId = windowId;
            this.pageTitle = title;
            this.pageOpenedAtMillis = System.currentTimeMillis();
            this.pageTimer.reset();
         }
      }

      private boolean hasFailure() {
         return this.failureReason != null && !this.failureReason.isEmpty();
      }

      private boolean hasLoadedAuctionPrices(AbstractContainerMenu menu) {
         if (menu == null) {
            return false;
         }

         int lastAuctionSlot = Math.min(44, menu.slots.size() - 1);

         for (int slotIndex = 0; slotIndex <= lastAuctionSlot; slotIndex++) {
            ItemStack stack = menu.getSlot(slotIndex).getItem();
            if (!stack.isEmpty() && BritvaClient.parseAuctionPrice(BritvaClient.getSlotComponentsText(slotIndex)) > 0L) {
               return true;
            }
         }

         return false;
      }

      private boolean verifyPurchase() {
         if (this.pendingPurchase == null) {
            return false;
         }

         if (this.inConfirmationScreen) {
            return false;
         }

         int ingredientDelta = this.ingredientCount(this.pendingPurchase.item) - this.pendingPurchase.initialIngredientCount;
         int actualDelta = this.actualCount(this.pendingPurchase.item) - this.pendingPurchase.initialActualCount;
         int stableDelta = this.stableCount(this.pendingPurchase.item) - this.pendingPurchase.initialStableCount;
         if (ingredientDelta <= 0 && actualDelta <= 0 && stableDelta <= 0 && this.hasDeficit(this.pendingPurchase.item)) {
            return false;
         }

         this.pendingPurchase = null;
         this.clearPage();
         return true;
      }

      private boolean hasPendingPurchase() {
         return this.pendingPurchase != null;
      }

      private boolean hasRepeatedConfirmation(int windowId, String title) {
         return this.pendingPurchase != null && this.pendingPurchase.hasRepeatedConfirmation(windowId, title);
      }

      private void recordSearch() {
         this.lastSearchAtMillis = System.currentTimeMillis();
         this.clearPage();
      }

      private void resetRefreshBatch(AutoBrewing.BuyTask task) {
         if (task != null) {
            task.refreshAttempts = 0;
            task.pagesVisited = 0;
            task.lastRefreshAtMillis = 0L;
            this.lastSearchAtMillis = 0L;
            this.clearPage();
         }
      }

      private Item matchPurchasedLabel(String label) {
         if (this.pendingPurchase != null && sg.BrewingSupplyPlanner.matchesIngredientLabel(this.pendingPurchase.item, label)) {
            return this.pendingPurchase.item;
         }

         if (this.currentTask != null && sg.BrewingSupplyPlanner.matchesIngredientLabel(this.currentTask.item, label)) {
            return this.currentTask.item;
         }

         for (AutoBrewing.BuyTask task : this.tasks) {
            if (sg.BrewingSupplyPlanner.matchesIngredientLabel(task.item, label)) {
               return task.item;
            }
         }

         return null;
      }

      private boolean isAuctionPageReady(AbstractContainerMenu menu, sg.AutomationTimingConfig config) {
         if (this.pageOpenedAtMillis <= 0L) {
            return false;
         } else {
            long delayMillis = config.pageToClickDelayMillis(this.pageTimer, sg.AuctionLotSelector.countAuctionItems(menu));
            if (!this.pageTimer.hasElapsed(delayMillis, false)) {
               return false;
            } else {
               return this.lastSearchAtMillis > 0L && System.currentTimeMillis() - this.lastSearchAtMillis < MIN_SEARCH_SETTLE_MILLIS
                  ? false
                  : this.hasLoadedAuctionPrices(menu) || this.pageTimer.hasElapsed(delayMillis * PAGE_FALLBACK_DELAY_NUMERATOR / PAGE_FALLBACK_DELAY_DENOMINATOR, false);
            }
         }
      }

      private void scanStableInventory(Inventory inventory, Item item) {
         Map<Integer, AutoBrewing.BuyState.InvSlotSeen> observations = this.slotObservations
            .computeIfAbsent(item, observedItem -> new HashMap<>());
         long nowMillis = System.currentTimeMillis();
         int actualCount = 0;
         int stableCount = 0;

         for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            ItemStack stack = inventory.getItem(inventorySlot);
            if (!stack.isEmpty() && stack.getItem() == item) {
               actualCount += stack.getCount();
               AutoBrewing.BuyState.InvSlotSeen observation = observations.get(inventorySlot);
               if (observation == null || observation.count != stack.getCount()) {
                  observation = new AutoBrewing.BuyState.InvSlotSeen(stack.getCount(), nowMillis);
                  observations.put(inventorySlot, observation);
               }

               if (nowMillis - observation.firstSeenAt >= STABLE_INVENTORY_MILLIS) {
                  stableCount += stack.getCount();
               }
            } else {
               observations.remove(inventorySlot);
            }
         }

         if (actualCount > 0) {
            this.actualInventoryCounts.put(item, actualCount);
         } else {
            this.actualInventoryCounts.remove(item);
         }

         if (stableCount > 0) {
            this.stableInventoryCounts.put(item, stableCount);
         } else {
            this.stableInventoryCounts.remove(item);
         }

         if (observations.isEmpty()) {
            this.slotObservations.remove(item);
         }
      }

      private void recordPurchaseMessage(Item item) {
         if (this.currentTask != null && this.currentTask.item == item) {
            this.currentTask.refreshAttempts = 0;
         }
      }

      private Item purchasedIngredient(Item ingredient) {
         return ingredient == Items.SUGAR ? Items.SUGAR_CANE : ingredient;
      }

      private void clearSatisfiedAttemptCounts(sg.BrewingSupplyPlanner.RequireState requirements, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         for (Item item : this.purchasedIngredients(recipe)) {
            if (!this.hasTaskFor(item)
               && this.rawDeficit(item, requirements, recipe) <= 0
               && (this.pendingPurchase == null || this.pendingPurchase.item != item)) {
               this.attemptsSinceGrowth.remove(item);
            }
         }
      }

      private boolean canRefresh(AutoBrewing.BuyTask task, sg.AutomationTimingConfig config) {
         if (task == null) {
            return false;
         } else {
            return task.lastRefreshAtMillis <= 0L ? true : task.refreshTimer.hasElapsed(config.refreshDelayMillis(task.refreshTimer), false);
         }
      }

      private void queueRequirements(sg.BrewingSupplyPlanner.RequireState requirements, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         if (!this.hasFailure()) {
            this.failureReason = "";
            this.pruneTasks();
            this.clearSatisfiedAttemptCounts(requirements, recipe);
            if (this.currentTask != null && !this.hasDeficit(this.currentTask.item)) {
               this.currentTask = null;
            }

            if (this.currentTask != null && this.attemptCount(this.currentTask.item) >= 6 && !this.isTaskComplete(this.currentTask)) {
               this.failureReason = "Лимит закупки " + sg.BrewingSupplyPlanner.ingredientLabel(this.currentTask.item) + ": максимум 6 попыток без роста количества в инвентаре";
            } else if (this.currentTask == null && this.tasks.isEmpty()) {
               this.enqueueDeficit(Items.GLASS, requirements, recipe);
               this.enqueueDeficit(Items.BLAZE_ROD, requirements, recipe);

               for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
                  Item ingredient = recipe.ingredientAt(stageIndex);
                  if (ingredient != Items.BLAZE_POWDER) {
                     this.enqueueDeficit(this.purchasedIngredient(ingredient), requirements, recipe);
                  }
               }
            }
         }
      }

      private int attemptCount(Item item) {
         return this.attemptsSinceGrowth.getOrDefault(item, 0);
      }

      private List<Item> purchasedIngredients(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         List<Item> items = new ArrayList<>();
         items.add(Items.GLASS);
         items.add(Items.BLAZE_ROD);

         for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
            Item item = this.purchasedIngredient(recipe.ingredientAt(stageIndex));
            if (item != Items.BLAZE_POWDER && !items.contains(item)) {
               items.add(item);
            }
         }

         return items;
      }

      private void recordRefresh(AutoBrewing.BuyTask task) {
         if (task != null) {
            task.refreshAttempts++;
            long nowMillis = System.currentTimeMillis();
            task.lastRefreshAtMillis = nowMillis;
            task.refreshTimer.reset();
            this.lastSearchAtMillis = nowMillis;
            this.clearPage();
         }
      }

      private void scanInventory(
         Inventory inventory,
         sg.BrewingSupplyPlanner.InventoryState inventoryState,
         sg.BrewingSupplyPlanner.PotionRecipe recipe,
         sg.BrewingSupplyPlanner.RequireState requirements
      ) {
         this.requirements = requirements;
         this.recipe = recipe;

         for (Item item : this.purchasedIngredients(recipe)) {
            this.ingredientCounts.put(item, sg.BrewingSupplyPlanner.ingredientCount(inventoryState, recipe, item));
            this.scanStableInventory(inventory, item);
            this.recordInventoryGrowth(item);
         }
      }

      private int deficitCount(Item item, sg.BrewingSupplyPlanner.RequireState requirements, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         return Math.max(0, this.rawDeficit(item, requirements, recipe));
      }

      private void beginPurchase(AutoBrewing.BuyTask task) {
         this.attemptsSinceGrowth.merge(task.item, 1, Integer::sum);
         this.pendingPurchase = new AutoBrewing.BuyState.PAuctionBuy(
            task.item,
            System.currentTimeMillis(),
            this.ingredientCount(task.item),
            this.actualCount(task.item),
            this.stableCount(task.item)
         );
      }

      private boolean recognizesAuction(AbstractContainerMenu menu, long recentMillis) {
         if (!this.hasPendingPurchase() && this.peekTask() == null) {
            return false;
         } else if (sg.InventoryTransferController.hasAuctionNavigationItem(menu)) {
            return true;
         } else {
            return this.hasPendingPurchase() ? true : this.isSearchRecent(recentMillis);
         }
      }

      private boolean isTaskComplete(AutoBrewing.BuyTask task) {
         if (task == null) {
            return false;
         } else {
            return !this.hasDeficit(task.item) ? true : this.stableCount(task.item) >= task.targetCount;
         }
      }

      private boolean canRetryTask(AutoBrewing.BuyTask task, boolean ignoreRefreshLimit) {
         return task != null && (ignoreRefreshLimit || task.refreshAttempts < 10);
      }

      private boolean isSearchRecent(long durationMillis) {
         return this.lastSearchAtMillis > 0L && System.currentTimeMillis() - this.lastSearchAtMillis < Math.max(0L, durationMillis);
      }

      private int rawDeficit(Item item, sg.BrewingSupplyPlanner.RequireState requirements, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         if (item == Items.GLASS) {
            return requirements.glassDeficit;
         }

         if (item == Items.BLAZE_ROD) {
            return (requirements.blazePowderDeficit + 1) / 2;
         }

         for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
            Item ingredient = recipe.ingredientAt(stageIndex);
            if (ingredient == item) {
               return requirements.ingredientDeficit(stageIndex);
            }

            if (item == Items.SUGAR_CANE && ingredient == Items.SUGAR) {
               return requirements.ingredientDeficit(stageIndex);
            }
         }

         return 0;
      }

      private void recordInventoryGrowth(Item item) {
         int count = this.ingredientCount(item);
         Integer previousCount = this.previousIngredientCounts.put(item, count);
         if (previousCount != null && count > previousCount) {
            this.attemptsSinceGrowth.remove(item);
            if (this.currentTask != null && this.currentTask.item == item) {
               this.currentTask.refreshAttempts = 0;
            }
         }
      }

      private void clearPage() {
         this.pageOpenedAtMillis = 0L;
         this.pageWindowId = -1;
         this.pageTitle = "";
      }

      private boolean awaitPurchase() {
         if (this.pendingPurchase == null) {
            return false;
         } else if (this.verifyPurchase()) {
            return false;
         } else {
            long elapsedMillis = System.currentTimeMillis() - this.pendingPurchase.startedAtMillis;
            if (elapsedMillis < PURCHASE_TIMEOUT_MILLIS) {
               return true;
            } else {
               Item item = this.pendingPurchase.item;
               this.pendingPurchase = null;
               this.clearPage();
               if (this.attemptCount(item) >= 6) {
                  this.failureReason = "Лимит закупки " + sg.BrewingSupplyPlanner.ingredientLabel(item) + ": максимум 6 попыток без появления предмета в инвентаре";
                  return true;
               } else {
                  return false;
               }
            }
         }
      }

      private record InvSlotSeen(int count, long firstSeenAt) {
      }

      private static final class PAuctionBuy {
         private final Item item;
         private final long startedAtMillis;
         private final int initialIngredientCount;
         private final int initialActualCount;
         private final int initialStableCount;
         private int confirmedWindowCount;
         private int lastConfirmedWindowId;
         private String lastConfirmedTitle;
         private static final int INITIAL_CONFIRMED_WINDOW_ID = Integer.MIN_VALUE;

         private void recordConfirmation(int windowId, String title) {
            if (this.isNewConfirmationWindow(windowId, title)) {
               this.confirmedWindowCount++;
            }

            this.lastConfirmedWindowId = windowId;
            this.lastConfirmedTitle = title;
         }

         private PAuctionBuy(
            Item item, long startedAtMillis, int initialIngredientCount, int initialActualCount, int initialStableCount
         ) {
            this.lastConfirmedWindowId = INITIAL_CONFIRMED_WINDOW_ID;
            this.lastConfirmedTitle = "";
            this.item = item;
            this.startedAtMillis = startedAtMillis;
            this.initialIngredientCount = initialIngredientCount;
            this.initialActualCount = initialActualCount;
            this.initialStableCount = initialStableCount;
         }

         private boolean hasRepeatedConfirmation(int windowId, String title) {
            return this.isNewConfirmationWindow(windowId, title) && this.confirmedWindowCount >= 2;
         }

         private boolean isNewConfirmationWindow(int windowId, String title) {
            return windowId != this.lastConfirmedWindowId || !Objects.equals(title, this.lastConfirmedTitle);
         }
      }
   }

   private static class BuyTask {
      private final String searchLabel;
      private final Item item;
      private final int maxStackPrice;
      private final int targetCount;
      private int refreshAttempts;
      private long lastRefreshAtMillis;
      private final Stopwatch refreshTimer = new Stopwatch();
      private int pagesVisited;
      private long шЧ;

      private BuyTask(Item item, int targetCount) {
         this.searchLabel = sg.BrewingSupplyPlanner.ingredientLabel(item);
         this.item = item;
         this.maxStackPrice = sg.BrewingSupplyPlanner.maxBuyPrice(item);
         this.targetCount = targetCount;
      }
   }

   private enum Placed {
      NONE,
      DONE,
      SPLITTING;
   }

   private enum Point {
      Chest,
      WorkBench,
      Water;
   }

   private enum SgStep {
      OPEN,
      WAIT_OPEN,
      DELAY,
      PLACE,
      SPLIT,
      CONFIRM;
   }

   private static final class Signals {
      volatile boolean storageFull;
      volatile boolean afkRejected;
      volatile String purchasedItemLabel;
      final ConcurrentLinkedQueue<BlockPos> finishedStandPositions = new ConcurrentLinkedQueue<>();
   }

   private static final class State {
      Stopwatch actionTimer = new Stopwatch();
      Stopwatch searchTimer = new Stopwatch();
      int lastWaterUseTick;
      int lastBottleProgressTick;
      AutoBrewing.Aim aim;
      long pendingInventorySyncAtMillis;
      int observedWindowId;
      long windowOpenedAtMillis;
      long windowSettleDelayMillis;
      long invisibilityRetryAtMillis;
      long chestRetryAtMillis;
      int chestWindowId;
      boolean splitWholeStack;
      boolean splitCursorReturnPending;
      Stopwatch sellOpenTimer;
      int balance;
      String lastFailureReason;
      String pendingEnvironmentReason;
      long environmentMissingSinceMillis;
      AutoBrewing.Point pendingPoint;
      BlockPos pendingPointPosition;
      long pendingPointAtMillis;
      BlockPos bottleProgressPosition;
      int previousEmptyBottleCount;
      int previousWaterBottleCount;
      long bottleProgressAtMillis;
      Stopwatch storageTimer;
      boolean needsStorageClear;
      long storageClearUntilMillis;
      boolean usingInvisibility;
      Stopwatch invisibilityTimer;
      AutoBrewing.SgStep sellStep;
      Stopwatch sellWorkflowTimer;
      long listingPrice;
      int listingCount;
      long sellThoughtPauseUntilMillis;
      boolean sellThoughtStarted;
      Stopwatch storageRetryTimer;
      Stopwatch purchaseTimer;
      AutoBrewing.BuyState purchaseState;
      String screenSignature;
      long screenUnchangedSinceMillis;
      int completedActions;
      int thoughtPauseEvery;
      long thoughtPauseUntilMonotonicMillis;
      int emptyBalanceAttempts;
      int emptyBalanceMaxAttempts;
      long emptyBalanceCooldownUntilMonotonicMillis;
      int splitClicksRemaining;
      int splitWindowId;
      int splitSourceSlot;
      int splitDestinationSlot;
      Stopwatch splitTimer;
      sg.AfkTurnController afkTurns;
      EnumMap<AutoBrewing.Point, BlockPos> pointPositions;
      AutoBrewing.BStandState standState;
      private static final int INITIAL_WATER_USE_TICK = -1073741824;
      private static final int INITIAL_BOTTLE_PROGRESS_TICK = -1073741824;

      private State() {
         this.lastWaterUseTick = INITIAL_WATER_USE_TICK;
         this.lastBottleProgressTick = INITIAL_BOTTLE_PROGRESS_TICK;
         this.aim = new AutoBrewing.Aim();
         this.observedWindowId = -1;
         this.chestWindowId = -1;
         this.sellOpenTimer = new Stopwatch();
         this.lastFailureReason = "";
         this.pendingEnvironmentReason = "";
         this.environmentMissingSinceMillis = 0L;
         this.previousEmptyBottleCount = -1;
         this.previousWaterBottleCount = -1;
         this.storageTimer = new Stopwatch();
         this.usingInvisibility = false;
         this.invisibilityTimer = new Stopwatch();
         this.sellStep = AutoBrewing.SgStep.OPEN;
         this.sellWorkflowTimer = new Stopwatch();
         this.listingPrice = 0L;
         this.listingCount = 1;
         this.sellThoughtPauseUntilMillis = 0L;
         this.sellThoughtStarted = false;
         this.storageRetryTimer = new Stopwatch();
         this.purchaseTimer = new Stopwatch();
         this.purchaseState = new AutoBrewing.BuyState();
         this.screenSignature = "";
         this.screenUnchangedSinceMillis = 0L;
         this.completedActions = 0;
         this.thoughtPauseEvery = 0;
         this.thoughtPauseUntilMonotonicMillis = 0L;
         this.emptyBalanceAttempts = 0;
         this.emptyBalanceMaxAttempts = 0;
         this.emptyBalanceCooldownUntilMonotonicMillis = 0L;
         this.splitClicksRemaining = 0;
         this.splitWindowId = -1;
         this.splitSourceSlot = -1;
         this.splitDestinationSlot = -1;
         this.splitTimer = new Stopwatch();
         this.afkTurns = new sg.AfkTurnController();
      }
   }
}
