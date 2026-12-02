package britva.client.module.impl.player;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.TextSetting;
import britva.client.util.time.Stopwatch;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.IdleCameraMotion;
import sg.BotConfigStore;
import sg.RandomizedInventoryClicks;
import sg.AuctionLotSelector;
import sg.AutomationTimingConfig;
import sg.BotAccountConfig;
import sg.AfkTurnController;
import sg.SessionResourcePackState;

public class ItemCrafter extends Module {
   public static final sg.LazyValue<ItemCrafter> INSTANCE = sg.LazyValue.of(() -> Module.getModule(ItemCrafter.class));
   private static final Map<Object, ItemCrafter.State> statesByOwner = new WeakHashMap<>();
   private static Object activeOwner;
   private int actionsSinceThoughtPause = 0;
   private int thoughtPauseActionThreshold = 0;
   private long thoughtPauseUntilMillis = 0L;
   private int emptyBalanceAttempts = 0;
   private int emptyBalanceAttemptLimit = 0;
   private long emptyBalanceCooldownUntilMillis = 0L;
   ModeSetting craftItemSetting;
   TextSetting fireworkSellPriceSetting;
   TextSetting gunpowderStackPriceSetting;
   TextSetting sugarCaneStackPriceSetting;
   TextSetting goldStackPriceSetting;
   TextSetting diamondStackPriceSetting;
   TextSetting appleStackPriceSetting;
   BooleanSetting useCraftCommandSetting;
   BooleanSetting sellTierItemsSetting;
   BooleanSetting autoInvisibilitySetting;
   TextSetting experienceSellPriceSetting;
   TextSetting goldenAppleSellPriceSetting;
   TextSetting enchantedAppleSellPriceSetting;
   TextSetting woodStackPriceSetting;
   TextSetting emeraldSwordSellPriceSetting;
   TextSetting dynamiteUnitPriceSetting;
   TextSetting redstoneStackPriceSetting;
   TextSetting tierWhiteSellPriceSetting;
   ModeSetting goldPurchaseModeSetting;
   TextSetting appleSellCountSetting;
   Stopwatch actionTimer;
   Stopwatch buyTimer;
   int auctionContainerId;
   Stopwatch auctionPageTimer;
   int suspiciousPriceContainerId;
   Stopwatch suspiciousPriceTimer;
   boolean soldNotificationPending;
   public static ItemCrafter.Phase phase = ItemCrafter.Phase.CheckInv;
   private ItemCrafter.Phase watchedPhase;
   private long watchedPhaseStartedMillis;
   private ItemCrafter.GbStep gbStep;
   private Stopwatch goldBlockConversionTimer;
   private static final long PHASE_TIMEOUT_MILLIS = 300000L;
   private ItemCrafter.TwBuy twBuy;
   private ItemCrafter.TwConvert twConvert;
   private ItemCrafter.TwConvStep twConvStep;
   private Stopwatch redstoneConversionTimer;
   private ItemCrafter.TwStep twStep;
   private Stopwatch tierWhiteCraftTimer;
   private static final int[] TIER_WHITE_DYNAMITE_SLOTS = new int[]{1, 2, 3, 4, 6, 7, 8, 9};
   private ItemCrafter.EsBuy esBuy;
   private ItemCrafter.EsShopStep esShopStep;
   private ItemCrafter.EsConvert esConvert;
   private ItemCrafter.EsConvStep esConvStep;
   private Stopwatch woodConversionTimer;
   private ItemCrafter.EsStep esStep;
   private Stopwatch emeraldSwordCraftTimer;
   private int emeraldSwordBatchCount;
   private static final int MAX_EMERALD_SWORD_BATCH = 16;
   private ItemCrafter.ChBuy chBuy;
   private ItemCrafter.ChConvStep chConvStep;
   private Stopwatch enchantedAppleGoldConversionTimer;
   private ItemCrafter.ChStep enchantedAppleCraftStep;
   private Stopwatch enchantedAppleCraftTimer;
   private static final int[] SINGLE_INPUT_SLOTS = new int[]{1};
   private static final int[] FULL_GRID_INPUT_SLOTS = new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9};
   private static final int[] APPLE_SURROUND_INPUT_SLOTS = new int[]{1, 2, 3, 4, 6, 7, 8, 9};
   private static final int[] CENTER_INPUT_SLOTS = new int[]{5};
   private static final int[] EMERALD_SWORD_EMERALD_SLOTS = new int[]{2, 5};
   private static final int[] EMERALD_SWORD_STICK_SLOTS = new int[]{8};
   private static final int[] STICK_RECIPE_PLANK_SLOTS = new int[]{2, 5};
   private Stopwatch missingRecipeTimer;
   private int auctionPagesFlipped;
   private Stopwatch auctionRefreshTimer;
   private static final int MAX_EXPERIENCE_STACK = 64;
   private static final int MAX_FIREWORK_STACK = 64;
   private int experienceMergeStep;
   private boolean aimingAtCraftingTable;
   private long craftAimStartedMillis;
   private long craftAimDurationMillis;
   private float craftAimStartYaw;
   private float craftAimStartPitch;
   private float craftAimTargetYaw;
   private float craftAimTargetPitch;
   private BlockPos craftingTablePosition;
   private ItemCrafter.ExpBuy expBuy;
   private ItemCrafter.ExpConvert expConvert;
   private ItemCrafter.ConvStep convStep;
   private Stopwatch goldNuggetConversionTimer;
   private ItemCrafter.DbStep dbStep;
   private boolean diamondConversionResultTaken;
   private Stopwatch diamondBlockConversionTimer;
   private boolean goldConversionResultTaken;
   private ItemCrafter.ExpStep expStep;
   private Stopwatch experienceCraftTimer;
   private int experienceCraftProgress;
   private static final int[] EXPERIENCE_NUGGET_SLOTS = new int[]{2, 4, 6, 8};
   private int experienceGoldProgress;
   private int experienceDiamondProgress;
   private ItemCrafter.GaBuy gaBuy;
   private ItemCrafter.GaStep gaStep;
   private Stopwatch goldenAppleCraftTimer;
   private static final Map<Object, ItemCrafter.Signals> signalsByOwner = Collections.synchronizedMap(new WeakHashMap<>());
   private sg.AfkTurnController afkTurnController;
   private ItemCrafter.SgStep sgStep;
   private Stopwatch sellTimer;
   private long sellTotalPrice;
   private int sellStackCount;
   private boolean sellResultPending;
   private int splitRemainingCount;
   private int splitContainerId;
   private int splitSourceSlot;
   private int splitTargetSlot;
   private Stopwatch splitClickTimer;
   private Predicate<ItemStack> sellItemMatcher;
   private static final Set<String> CRAFT_ACCESS_RANKS = Set.of(ItemCrafter.CRAFT_RANK_SQUID, ItemCrafter.CRAFT_RANK_HEAD, ItemCrafter.CRAFT_RANK_ELITE, ItemCrafter.CRAFT_RANK_TITAN, ItemCrafter.CRAFT_RANK_PRINCE, ItemCrafter.CRAFT_RANK_KNYAZ, ItemCrafter.CRAFT_RANK_DUKE);
   boolean fireworkCraftPending;
   private static final Set<String> FIREWORK_ACCESS_RANKS = Set.of(ItemCrafter.FIREWORK_RANK_ELITE, ItemCrafter.FIREWORK_RANK_TITAN, ItemCrafter.FIREWORK_RANK_PRINCE, ItemCrafter.FIREWORK_RANK_KNYAZ, ItemCrafter.FIREWORK_RANK_DUKE);
   public static int currentBalance = 0;
   boolean balanceKnown;
   boolean fireworkSellPending;
   Stopwatch fireworkActionTimer;
   private boolean drinkingInvisibility;
   private Stopwatch invisibilityUseTimer;
   private ItemCrafter.CraftStep craftStep;
   private Item fireworkIngredient;
   private int fireworkIngredientSlot;
   private boolean craftingPaper;
   private Stopwatch fireworkCraftTimer;
   private static final long NANOS_PER_MILLISECOND = 1000000L;
   private static final long LARGE_REMAINDER_PRICE_THRESHOLD = 10000L;
   private static final String TIER_WHITE_SELL_MODE = "Таер вайт";
   private static final String TIER_BLACK_SELL_MODE = "Таер блек";
   private static final String MODULE_NAME = "ItemCrafter";
   private static final String MODULE_DESCRIPTION = "Автокрафт и продажа вещей";
   private static final String CRAFT_ITEM_SETTING_LABEL = "Крафт";
   private static final String DEFAULT_CRAFT_ITEM = "Фейерверк";
   private static final String FIREWORK_MODE = "Фейерверк";
   private static final String EXPERIENCE_MODE = "Опыт";
   private static final String GOLDEN_APPLE_MODE = "Золотое яблоко";
   private static final String ENCHANTED_APPLE_MODE = "Чарка";
   private static final String EMERALD_SWORD_MODE = "Изумрудный меч";
   private static final String TIER_WHITE_MODE = "Таер вайт";
   private static final String FIREWORK_SELL_PRICE_LABEL = "Цена фейерверка";
   private static final String DEFAULT_FIREWORK_SELL_PRICE = "2499";
   private static final String FIREWORK_PRICE_DESCRIPTION = "Настройки";
   private static final String GUNPOWDER_STACK_PRICE_LABEL = "Цена пороха 64шт";
   private static final String DEFAULT_GUNPOWDER_STACK_PRICE = "100000";
   private static final String GUNPOWDER_PRICE_DESCRIPTION = "Настройки";
   private static final String SUGAR_CANE_STACK_PRICE_LABEL = "Цена тростника 64шт";
   private static final String DEFAULT_SUGAR_CANE_STACK_PRICE = "30000";
   private static final String SUGAR_CANE_PRICE_DESCRIPTION = "Настройки";
   private static final String GOLD_STACK_PRICE_LABEL = "Цена золота 64шт";
   private static final String DEFAULT_GOLD_STACK_PRICE = "65000";
   private static final String GOLD_PRICE_DESCRIPTION = "Настройки";
   private static final String DIAMOND_STACK_PRICE_LABEL = "Цена алмазов 64шт";
   private static final String DEFAULT_DIAMOND_STACK_PRICE = "250000";
   private static final String DIAMOND_PRICE_DESCRIPTION = "Настройки";
   private static final String APPLE_STACK_PRICE_LABEL = "Цена яблок 64шт";
   private static final String DEFAULT_APPLE_STACK_PRICE = "300000";
   private static final String APPLE_PRICE_DESCRIPTION = "Настройки";
   private static final String USE_CRAFT_COMMAND_LABEL = "Юзать /craft";
   private static final String CRAFT_COMMAND_DESCRIPTION = "Настройки";
   private static final String SELL_TIER_ITEMS_LABEL = "Продавать готовое";
   private static final String SELL_TIER_ITEMS_DESCRIPTION = "Настройки";
   private static final String AUTO_INVISIBILITY_LABEL = "Автоинвиз";
   private static final String AUTO_INVISIBILITY_DESCRIPTION = "Настройки";
   private static final String EXPERIENCE_SELL_PRICE_LABEL = "Цена опыта 1шт";
   private static final String DEFAULT_EXPERIENCE_SELL_PRICE = "1000";
   private static final String EXPERIENCE_PRICE_DESCRIPTION = "Настройки";
   private static final String GOLDEN_APPLE_SELL_PRICE_LABEL = "Цена золотого яблока";
   private static final String DEFAULT_GOLDEN_APPLE_SELL_PRICE = "50000";
   private static final String GOLDEN_APPLE_PRICE_DESCRIPTION = "Настройки";
   private static final String ENCHANTED_APPLE_SELL_PRICE_LABEL = "Цена чарки";
   private static final String DEFAULT_ENCHANTED_APPLE_SELL_PRICE = "150000";
   private static final String ENCHANTED_APPLE_PRICE_DESCRIPTION = "Настройки";
   private static final String WOOD_STACK_PRICE_LABEL = "Цена дерева 64шт";
   private static final String DEFAULT_WOOD_STACK_PRICE = "20000";
   private static final String WOOD_PRICE_DESCRIPTION = "Настройки";
   private static final String EMERALD_SWORD_SELL_PRICE_LABEL = "Цена меча";
   private static final String DEFAULT_EMERALD_SWORD_SELL_PRICE = "15000";
   private static final String SWORD_PRICE_DESCRIPTION = "Настройки";
   private static final String DYNAMITE_UNIT_PRICE_LABEL = "Цена динамита 1шт";
   private static final String DEFAULT_DYNAMITE_UNIT_PRICE = "5000";
   private static final String DYNAMITE_PRICE_DESCRIPTION = "Настройки";
   private static final String REDSTONE_STACK_PRICE_LABEL = "Цена редстоун пыли 64шт";
   private static final String DEFAULT_REDSTONE_STACK_PRICE = "30000";
   private static final String REDSTONE_PRICE_DESCRIPTION = "Настройки";
   private static final String TIER_WHITE_SELL_PRICE_LABEL = "Цена таер вайта";
   private static final String DEFAULT_TIER_WHITE_SELL_PRICE = "150000";
   private static final String TIER_WHITE_PRICE_DESCRIPTION = "Настройки";
   private static final String GOLD_PURCHASE_MODE_LABEL = "Покупать золото";
   private static final String DEFAULT_GOLD_PURCHASE_MODE = "Слитки";
   private static final String GOLD_INGOT_PURCHASE_MODE = "Слитки";
   private static final String GOLD_BLOCK_PURCHASE_MODE = "Блоки";
   private static final String GOLD_PURCHASE_MODE_DESCRIPTION = "Настройки";
   private static final String APPLE_SELL_COUNT_LABEL = "Продавать по (чарка/гэппл)";
   private static final String DEFAULT_APPLE_SELL_COUNT = "1";
   private static final String APPLE_SELL_COUNT_DESCRIPTION = "Настройки";
   private static final String NO_OWNER_STATE_TEXT = "нет данных";
   private static final String CHECK_INVENTORY_PHASE_TEXT = "проверка инвентаря";
   private static final String BUY_INGREDIENTS_PHASE_TEXT = "покупка ресов";
   private static final String CRAFT_PHASE_TEXT = "крафт";
   private static final String CONVERT_PHASE_TEXT = "переплавка";
   private static final String BOOST_PHASE_TEXT = "усиление";
   private static final String SELL_PHASE_TEXT = "продажа";
   private static final String RELIST_PHASE_TEXT = "перевыставление";
   private static final String WAIT_PHASE_TEXT = "ожидание";
   private static final long PHASE_STALL_TIMEOUT_MILLIS = 300000L;
   private static final String PHASE_STALL_TRACE_CHANNEL = "crafter";
   private static final String EXPERIENCE_WORKFLOW_MODE = "Опыт";
   private static final String GOLDEN_APPLE_WORKFLOW_MODE = "Золотое яблоко";
   private static final String ENCHANTED_APPLE_WORKFLOW_MODE = "Чарка";
   private static final String SWORD_WORKFLOW_MODE = "Изумрудный меч";
   private static final String TIER_WHITE_WORKFLOW_MODE = "Таер вайт";
   private static final String TIER_WHITE_REDSTONE_SEARCH_KEY = "redstone";
   private static final String DEFAULT_REDSTONE_SEARCH_TEXT = "Редстоуновая пыль";
   private static final String TIER_WHITE_REDSTONE_TARGET_KEY = "tierwhite_redstone";
   private static final String TIER_WHITE_REDSTONE_PLAN_KEY = "redstone";
   private static final String TIER_WHITE_REDSTONE_PRICE_KEY = "redstone";
   private static final String DYNAMITE_SEARCH_KEY = "dynamite";
   private static final String DEFAULT_DYNAMITE_SEARCH_TEXT = "Тнт обычный";
   private static final String TIER_WHITE_DYNAMITE_TARGET_KEY = "tierwhite_dynamite";
   private static final String TIER_WHITE_DYNAMITE_PLAN_KEY = "dynamite";
   private static final String TIER_WHITE_DYNAMITE_PRICE_KEY = "dynamite";
   private static final String REDSTONE_BLOCK_RECIPE_DESCRIPTION = "красный блок из пыли";
   private static final String TIER_WHITE_ITEM_NAME_TOKEN = "TIER WHITE";
   private static final String STAR_ITEM_NAME_TOKEN = "★";
   private static final String TIER_WHITE_EXCLUSION_TOKEN = "TIER WHITE";
   private static final String WOOD_SEARCH_KEY = "wood";
   private static final String DEFAULT_WOOD_SEARCH_TEXT = "Дерево";
   private static final String WOOD_PLAN_KEY = "wood";
   private static final String WOOD_PRICE_KEY = "wood";
   private static final double SHOP_OPEN_DELAY_MILLIS = 1000.0;
   private static final String SHOP_COMMAND = "/shop";
   private static final String SHOP_SELECTION_TITLE = "Выберите магазин";
   private static final double SHOP_SELECTION_DELAY_MILLIS = 800.0;
   private static final String SERVER_PACK_SHOP_TITLE = "0C1H2z2I";
   private static final String VANILLA_SHOP_TITLE = "Магазин";
   private static final double SHOP_BUY_DELAY_MILLIS = 800.0;
   private static final String PLANK_RECIPE_DESCRIPTION = "доски из брёвен";
   private static final String STICK_RECIPE_DESCRIPTION = "палки из досок";
   private static final String EMERALD_SWORD_RECIPE_DESCRIPTION = "изумрудный меч";
   private static final String ENCHANTED_APPLE_BLOCK_PURCHASE_MODE = "Блоки";
   private static final String ENCHANTED_APPLE_SEARCH_KEY = "apple";
   private static final String DEFAULT_ENCHANTED_APPLE_SEARCH_TEXT = "Яблоко";
   private static final String ENCHANTED_APPLE_TARGET_KEY = "charka_apple";
   private static final String ENCHANTED_APPLE_PLAN_KEY = "apple";
   private static final String ENCHANTED_APPLE_PRICE_KEY = "apple";
   private static final String ENCHANTED_GOLD_BLOCK_SEARCH_KEY = "gold_block";
   private static final String DEFAULT_ENCHANTED_GOLD_BLOCK_SEARCH_TEXT = "Золотой блок";
   private static final String ENCHANTED_GOLD_BLOCK_PLAN_KEY = "gold_block";
   private static final String ENCHANTED_GOLD_INGOT_SEARCH_KEY = "gold_ingot";
   private static final String DEFAULT_ENCHANTED_GOLD_INGOT_SEARCH_TEXT = "Золотой слиток";
   private static final String ENCHANTED_GOLD_INGOT_TARGET_KEY = "charka_gold_ingot";
   private static final String ENCHANTED_GOLD_INGOT_PLAN_KEY = "gold_ingot";
   private static final String ENCHANTED_GOLD_INGOT_PRICE_KEY = "gold_ingot";
   private static final String GOLD_BLOCK_RECIPE_DESCRIPTION = "золотой блок из слитков";
   private static final String ENCHANTED_APPLE_RECIPE_DESCRIPTION = "зачарованное яблоко";
   private static final int DEFAULT_MAX_INGREDIENT_COUNT = Integer.MAX_VALUE;
   private static final int INITIAL_MIN_GRID_COUNT = Integer.MAX_VALUE;
   private static final double MISSING_RECIPE_LOG_INTERVAL_MILLIS = 60000.0;
   private static final String MISSING_RECIPE_TRACE_CHANNEL = "crafter";
   private static final String GOLD_BLOCK_UNIT_PRICE_KEY = "gold_block";
   private static final String GOLD_INGOT_FALLBACK_PRICE_KEY = "gold_ingot";
   private static final double INGOTS_PER_GOLD_BLOCK = 9.0;
   private static final String BUY_CONFIRMATION_TITLE = "Подтверждение покупки";
   private static final String SUSPICIOUS_PRICE_TITLE = "Подозрительная цена";
   private static final long UNKNOWN_AVAILABLE_BALANCE = -1L;
   private static final String EMPTY_BALANCE_TRACE_CHANNEL = "crafter";
   private static final long MILLIS_PER_COOLDOWN_SECOND = 1000L;
   private static final String SUSPICIOUS_PRICE_CONFIRM_TITLE = "Подозрительная цена";
   private static final String AUCTION_PAGE_NUMBER_PATTERN = "(\\d+)\\s*/\\s*(\\d+)";
   private static final String EXPERIENCE_BLOCK_PURCHASE_MODE = "Блоки";
   private static final String COST_BLOCK_PURCHASE_MODE = "Блоки";
   private static final double COST_GOLD_STACK_SIZE = 64.0;
   private static final double COST_INGOTS_PER_BLOCK = 9.0;
   private static final double COST_INGOT_STACK_SIZE = 64.0;
   private static final double COST_DIAMOND_STACK_SIZE = 64.0;
   private static final double COST_APPLE_STACK_SIZE = 64.0;
   private static final double UNKNOWN_RECIPE_COST = -1.0;
   private static final String COST_EXPERIENCE_MODE = "Опыт";
   private static final double EXPERIENCE_GOLD_COST_PER_OUTPUT = 0.4444444444444444;
   private static final String COST_EXPERIENCE_ITEM_LABEL = "опыт";
   private static final String EXPERIENCE_RECIPE_COST_DESCRIPTION = "4 куска + 1 алмаз = 5 опыта";
   private static final String COST_GOLDEN_APPLE_MODE = "Золотое яблоко";
   private static final double GOLDEN_APPLE_INGOT_COUNT = 8.0;
   private static final String COST_GOLDEN_APPLE_ITEM_LABEL = "золотое яблоко";
   private static final String GOLDEN_APPLE_RECIPE_COST_DESCRIPTION = "8 слитков + 1 яблоко = 1 шт";
   private static final String COST_ENCHANTED_APPLE_MODE = "Чарка";
   private static final double ENCHANTED_APPLE_INGOT_COUNT = 72.0;
   private static final String COST_ENCHANTED_APPLE_ITEM_LABEL = "чарку";
   private static final String ENCHANTED_APPLE_RECIPE_COST_DESCRIPTION = "8 блоков + 1 яблоко = 1 шт";
   private static final String MISSING_COST_PRICES_MESSAGE = "§cЗаполните цены золота/алмазов/яблок для расчёта себестоимости";
   private static final double DEFAULT_COST_MARKUP_MULTIPLIER = 1.1;
   private static final double COST_MARKUP_MULTIPLIER = 1.1;
   private static final long COST_ROUNDING_OFFSET = 99L;
   private static final long COST_ROUNDING_DIVISOR = 100L;
   private static final long COST_ROUNDING_MULTIPLIER = 100L;
   private static final double PROFIT_PERCENT_SCALE = 100.0;
   private static final String PROFIT_PERCENT_FORMAT = "%.1f";
   private static final String CRAFT_COMMAND = "/craft";
   private static final double INITIAL_CRAFT_TABLE_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double TABLE_SEARCH_CENTER_X = 0.5;
   private static final double TABLE_SEARCH_CENTER_Y = 0.5;
   private static final double TABLE_SEARCH_CENTER_Z = 0.5;
   private static final double TABLE_AIM_CENTER_X = 0.5;
   private static final double TABLE_AIM_CENTER_Y = 0.5;
   private static final double TABLE_AIM_CENTER_Z = 0.5;
   private static final double TABLE_YAW_OFFSET_DEGREES = 90.0;
   private static final float AIM_SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final double TABLE_CLICK_CENTER_X = 0.5;
   private static final double TABLE_CLICK_CENTER_Y = 0.5;
   private static final double TABLE_CLICK_CENTER_Z = 0.5;
   private static final String EXPERIENCE_DIAMOND_SEARCH_KEY = "diamond";
   private static final String DEFAULT_EXPERIENCE_DIAMOND_SEARCH_TEXT = "Алмаз";
   private static final String EXPERIENCE_DIAMOND_TARGET_KEY = "exp_diamond";
   private static final String EXPERIENCE_DIAMOND_PLAN_KEY = "diamond";
   private static final String EXPERIENCE_DIAMOND_PRICE_KEY = "diamond";
   private static final String EXPERIENCE_GOLD_BLOCK_SEARCH_KEY = "gold_block";
   private static final String DEFAULT_EXPERIENCE_GOLD_BLOCK_SEARCH_TEXT = "Золотой блок";
   private static final String EXPERIENCE_GOLD_BLOCK_PLAN_KEY = "gold_block";
   private static final String EXPERIENCE_GOLD_INGOT_SEARCH_KEY = "gold_ingot";
   private static final String DEFAULT_EXPERIENCE_GOLD_INGOT_SEARCH_TEXT = "Золотой слиток";
   private static final String EXPERIENCE_GOLD_INGOT_TARGET_KEY = "exp_gold_ingot";
   private static final String EXPERIENCE_GOLD_INGOT_PLAN_KEY = "gold_ingot";
   private static final String EXPERIENCE_GOLD_INGOT_PRICE_KEY = "gold_ingot";
   private static final String DIAMOND_BLOCK_RECIPE_DESCRIPTION = "алмазы из алмазного блока";
   private static final String GOLD_INGOT_RECIPE_DESCRIPTION = "слитки из золотого блока";
   private static final String EXPERIENCE_BOTTLE_RECIPE_DESCRIPTION = "пузырёк опыта";
   private static final int INITIAL_MIN_EXPERIENCE_INGREDIENT_COUNT = Integer.MAX_VALUE;
   private static final int EMPTY_EXPERIENCE_INGREDIENT_COUNT = Integer.MAX_VALUE;
   private static final String GOLDEN_APPLE_BLOCK_PURCHASE_MODE = "Блоки";
   private static final String GOLDEN_APPLE_SEARCH_KEY = "apple";
   private static final String DEFAULT_GOLDEN_APPLE_SEARCH_TEXT = "Яблоко";
   private static final String GOLDEN_APPLE_TARGET_KEY = "goldapple_apple";
   private static final String GOLDEN_APPLE_PLAN_KEY = "apple";
   private static final String GOLDEN_APPLE_PRICE_KEY = "apple";
   private static final String GOLDEN_GOLD_BLOCK_SEARCH_KEY = "gold_block";
   private static final String DEFAULT_GOLDEN_GOLD_BLOCK_SEARCH_TEXT = "Золотой блок";
   private static final String GOLDEN_GOLD_BLOCK_PLAN_KEY = "gold_block";
   private static final String GOLDEN_GOLD_INGOT_SEARCH_KEY = "gold_ingot";
   private static final String DEFAULT_GOLDEN_GOLD_INGOT_SEARCH_TEXT = "Золотой слиток";
   private static final String GOLDEN_GOLD_INGOT_TARGET_KEY = "goldapple_gold_ingot";
   private static final String GOLDEN_GOLD_INGOT_PLAN_KEY = "gold_ingot";
   private static final String GOLDEN_GOLD_INGOT_PRICE_KEY = "gold_ingot";
   private static final String GOLDEN_APPLE_RECIPE_DESCRIPTION = "золотое яблоко";
   private static final String FIREWORK_GUNPOWDER_SEARCH_KEY = "gunpowder";
   private static final String DEFAULT_FIREWORK_GUNPOWDER_SEARCH_TEXT = "Порох";
   private static final String FIREWORK_GUNPOWDER_TARGET_KEY = "firework_gunpowder";
   private static final String FIREWORK_GUNPOWDER_PLAN_KEY = "gunpowder";
   private static final String FIREWORK_GUNPOWDER_PRICE_KEY = "gunpowder";
   private static final String FIREWORK_CANE_SEARCH_KEY = "sugar_cane";
   private static final String DEFAULT_FIREWORK_CANE_SEARCH_TEXT = "Тростник";
   private static final String FIREWORK_CANE_TITLE_SEARCH_KEY = "sugar_cane_title";
   private static final String DEFAULT_FIREWORK_CANE_TITLE = "Сахарный тростник";
   private static final String FIREWORK_CANE_TARGET_KEY = "firework_sugar_cane";
   private static final String FIREWORK_CANE_PLAN_KEY = "sugar_cane";
   private static final String FIREWORK_CANE_PRICE_KEY = "sugar_cane";
   private static final double FIREWORK_HAND_SWAP_DELAY_MILLIS = 500.0;
   private static final double FIREWORK_BOOST_DELAY_MILLIS = 500.0;
   private static final String FIREWORK_BOOST_COMMAND = "/firework power 4";
   private static final String AUCTION_STORAGE_COMMAND = "/ah";
   private static final String AUCTION_TITLE = "Аукцион";
   private static final String AUCTION_STORAGE_TITLE = "Хранилище";
   private static final String STORAGE_FULL_MESSAGE_PREFIX = "[☃]";
   private static final String STORAGE_FULL_MESSAGE_SUFFIX = ", освободите хранилище или арендуйте больше слотов на /ah rent!";
   private static final String ITEM_SOLD_MESSAGE_PREFIX = "[☃] У Вас купили";
   private static final String ITEM_SOLD_MESSAGE_SUFFIX = "/ah";
   private static final String FIREWORK_HAND_MISSING_MESSAGE = "⚡ Вы должны держать фейерверк для добавления эффектов.";
   private static final String SOLD_NOTIFICATION_TRACE_CHANNEL = "crafter";
   private static final String SOLD_IGNORED_TRACE_MESSAGE = "«У Вас купили» — доделываем начатое";
   private static final String ANARCHY_OBJECTIVE_TOKEN = "Анархия-";
   private static final String RECOVERY_HUB_COMMAND = "/hub";
   private static final String MISSING_SCOREBOARD_MESSAGE = "Включи /sbtoggle или выключи NoRender(Таблица)";
   private static final String SELL_GUI_TITLE = "Продажа:";
   private static final String MISSING_SELL_CONFIRM_MESSAGE = "ItemCrafter: не нашёл бумагу подтверждения";
   private static final String SERVER_PACK_SELL_CONFIRM_TEXT = "Подтвердить";
   private static final String VANILLA_SELL_CONFIRM_TEXT = "Подтвердить";
   private static final String NON_DIGIT_PATTERN = "\\D";
   private static final String COIN_LINE_TOKEN = "Монет: ";
   private static final String COIN_NUMBER_PATTERN = "[\\d,]+";
   private static final String COIN_GROUP_SEPARATOR = ",";
   private static final String FIREWORK_RANK_HIDDEN_PREFIX = "#";
   private static final String FIREWORK_RANK_LINE_TOKEN = "Ранг: ";
   private static final String FIREWORK_RANK_SUBSTRING_TOKEN = "Ранг: ";
   private static final String FIREWORK_RANK_TRAILING_PATTERN = "[^а-яёА-ЯЁ]+$";
   private static final String CRAFT_RANK_HIDDEN_PREFIX = "#";
   private static final String CRAFT_RANK_LINE_TOKEN = "Ранг: ";
   private static final String CRAFT_RANK_SUBSTRING_TOKEN = "Ранг: ";
   private static final String CRAFT_RANK_TRAILING_PATTERN = "[^а-яёА-ЯЁ]+$";
   private static final String COMMAND_PREFIX = "/";
   private static final String ENABLE_FIREWORK_MODE = "Фейерверк";
   private static final String MISSING_FIREWORK_RANK_MESSAGE = "Нужен донат от Элиты для крафта фейерверков";
   private static final String MISSING_INVISIBILITY_MESSAGE = "Нету инвиза";
   private static final String NO_INVISIBILITY_NOTIFICATION = "Привет, выключил ItemCraft и вышел в /hub.\nУ тебя нету инвиза";
   private static final String NO_INVISIBILITY_NOTIFICATION_DETAIL = "Нету инвиза, выхожу в хаб";
   private static final String NO_INVISIBILITY_HUB_COMMAND = "/hub";
   private static final double INVISIBILITY_ACTION_DELAY_MILLIS = 150.0;
   private static final String GUNPOWDER_TARGET_KEY = "firework_gunpowder";
   private static final String PAPER_TARGET_KEY = "firework_paper";
   private static final String SUGAR_CANE_TARGET_KEY = "firework_sugar_cane";
   private static final String BALANCE_HIDDEN_SCORE_PREFIX = "#";
   private static final String SELL_COUNT_ENCHANTED_APPLE_MODE = "Чарка";
   private static final String SELL_COUNT_GOLDEN_APPLE_MODE = "Золотое яблоко";
   private static final String GOLD_PURCHASE_EXPERIENCE_MODE = "Опыт";
   private static final String GOLD_PURCHASE_ENCHANTED_APPLE_MODE = "Чарка";
   private static final String GOLD_PURCHASE_GOLDEN_APPLE_MODE = "Золотое яблоко";
   private static final String TIER_WHITE_PRICE_VISIBLE_MODE = "Таер вайт";
   private static final String REDSTONE_PRICE_VISIBLE_MODE = "Таер вайт";
   private static final String DYNAMITE_PRICE_VISIBLE_MODE = "Таер вайт";
   private static final String SWORD_PRICE_VISIBLE_MODE = "Изумрудный меч";
   private static final String WOOD_PRICE_VISIBLE_MODE = "Изумрудный меч";
   private static final String ENCHANTED_APPLE_PRICE_VISIBLE_MODE = "Чарка";
   private static final String GOLDEN_APPLE_PRICE_VISIBLE_MODE = "Золотое яблоко";
   private static final String EXPERIENCE_PRICE_VISIBLE_MODE = "Опыт";
   private static final String TIER_SELL_WHITE_VISIBLE_MODE = "Таер вайт";
   private static final String TIER_SELL_BLACK_VISIBLE_MODE = "Таер блек";
   private static final String APPLE_PRICE_ENCHANTED_VISIBLE_MODE = "Чарка";
   private static final String APPLE_PRICE_GOLDEN_VISIBLE_MODE = "Золотое яблоко";
   private static final String DIAMOND_PRICE_VISIBLE_MODE = "Опыт";
   private static final String GOLD_PRICE_EXPERIENCE_VISIBLE_MODE = "Опыт";
   private static final String GOLD_PRICE_ENCHANTED_VISIBLE_MODE = "Чарка";
   private static final String GOLD_PRICE_GOLDEN_VISIBLE_MODE = "Золотое яблоко";
   private static final String CANE_PRICE_VISIBLE_MODE = "Фейерверк";
   private static final String GUNPOWDER_PRICE_VISIBLE_MODE = "Фейерверк";
   private static final String FIREWORK_PRICE_VISIBLE_MODE = "Фейерверк";
   private static final String CRAFT_RANK_SQUID = "Сквид";
   private static final String CRAFT_RANK_HEAD = "Глава";
   private static final String CRAFT_RANK_ELITE = "Элита";
   private static final String CRAFT_RANK_TITAN = "Титан";
   private static final String CRAFT_RANK_PRINCE = "Принц";
   private static final String CRAFT_RANK_KNYAZ = "Князь";
   private static final String CRAFT_RANK_DUKE = "Герцог";
   private static final String FIREWORK_RANK_ELITE = "Элита";
   private static final String FIREWORK_RANK_TITAN = "Титан";
   private static final String FIREWORK_RANK_PRINCE = "Принц";
   private static final String FIREWORK_RANK_KNYAZ = "Князь";
   private static final String FIREWORK_RANK_DUKE = "Герцог";

   private static ItemCrafter.Signals getSignalsForOwner(Object ownerKey) {
      synchronized (signalsByOwner) {
         return signalsByOwner.computeIfAbsent(ownerKey, signalsOwnerKey -> new ItemCrafter.Signals());
      }
   }

   private int findEmptyMenuSlot(AbstractContainerMenu menu) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         if (menu.getSlot(slotIndex).getItem().isEmpty()) {
            return slotIndex;
         }
      }

      return -1;
   }

   private int countCarriedItem(Item item) {
      ItemStack carriedStack = this.getCarriedStack();
      return !carriedStack.isEmpty() && carriedStack.getItem() == item
         ? carriedStack.getCount()
         : 0;
   }

   @Override
   public void migrateSessionState(Object previousOwner, Object nextOwner) {
      if (previousOwner != nextOwner) {
         if (activeOwner == previousOwner) {
            activeOwner = nextOwner;
         }

         ItemCrafter.State state = statesByOwner.remove(previousOwner);
         if (state != null) {
            statesByOwner.put(nextOwner, state);
         }
      }
   }

   private int findEmptyInventoryMenuSlot(AbstractContainerMenu menu) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot != null && slot.container == mc.player.getInventory() && !slot.hasItem()) {
            return slotIndex;
         }
      }

      return -1;
   }

   @Override
   public void onOwnerRevoked() {
      synchronizeOwnerState();
      super.onOwnerRevoked();
      this.setUsingMainHandItem(false);
      this.resetOwnerWorkflow();
   }

   private int toInventoryMenuSlot(int inventoryIndex) {
      if (inventoryIndex >= 9 && inventoryIndex <= 35) {
         return inventoryIndex;
      } else {
         return inventoryIndex >= 0 && inventoryIndex <= 8 ? inventoryIndex + 36 : -1;
      }
   }

   private int findExperienceBottleMenuSlot(AbstractContainerMenu menu) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         if (menu.getSlot(slotIndex).getItem().getItem() == Items.EXPERIENCE_BOTTLE) {
            return slotIndex;
         }
      }

      return 0;
   }

   private RecipeDisplayId findExperienceRecipe() {
      return this.findRecipeForOutput(Items.EXPERIENCE_BOTTLE);
   }

   private void distributeCarriedStack(CraftingMenu menu, int[] inputSlots) {
      int containerId = menu.containerId;
      mc.gameMode.handleInventoryMouseClick(containerId, -999, AbstractContainerMenu.getQuickcraftMask(0, 0), ClickType.QUICK_CRAFT, mc.player);

      for (int slotIndex : inputSlots) {
         if (menu.getSlot(slotIndex).mayPlace(menu.getCarried())) {
            mc.gameMode
               .handleInventoryMouseClick(
                  containerId, slotIndex, AbstractContainerMenu.getQuickcraftMask(1, 0), ClickType.QUICK_CRAFT, mc.player
               );
         }
      }

      mc.gameMode.handleInventoryMouseClick(containerId, -999, AbstractContainerMenu.getQuickcraftMask(2, 0), ClickType.QUICK_CRAFT, mc.player);
   }

   private boolean tickEnchantedAppleCraft(CraftingMenu menu) {
      if (!this.enchantedAppleCraftTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.enchantedAppleCraftStep) {
         case CHECK:
            if (this.countInventoryItem(Items.GOLD_BLOCK) >= 8 && this.countInventoryItem(Items.APPLE) >= 1) {
               this.enchantedAppleCraftStep = ItemCrafter.ChStep.PLACE_RECIPE;
               this.enchantedAppleCraftTimer.reset();
               return false;
            }

            return true;
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeForOutput(Items.ENCHANTED_GOLDEN_APPLE);
            if (recipe == null) {
               this.reportMissingRecipe(ENCHANTED_APPLE_RECIPE_DESCRIPTION);
               if (this.fillIngredientSlots(menu, APPLE_SURROUND_INPUT_SLOTS, Items.GOLD_BLOCK) && this.fillIngredientSlots(menu, CENTER_INPUT_SLOTS, Items.APPLE)) {
                  this.enchantedAppleCraftStep = ItemCrafter.ChStep.TAKE_RESULT;
                  this.enchantedAppleCraftTimer.reset();
                  return false;
               }

               this.enchantedAppleCraftTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.enchantedAppleCraftStep = ItemCrafter.ChStep.TAKE_RESULT;
            this.enchantedAppleCraftTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.enchantedAppleCraftTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.enchantedAppleCraftTimer.reset();
                  return false;
               }

               this.enchantedAppleCraftStep = ItemCrafter.ChStep.CLEAR;
               this.enchantedAppleCraftTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearSlot = 1; clearSlot <= 9; clearSlot++) {
               if (!menu.getSlot(clearSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.enchantedAppleCraftTimer.reset();
                  return false;
               }
            }

            if (this.countInventoryItem(Items.GOLD_BLOCK) >= 8 && this.countInventoryItem(Items.APPLE) >= 1) {
               this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
               this.enchantedAppleCraftTimer.reset();
               return false;
            }

            this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
            return true;
         default:
            return false;
      }
   }

   private boolean isThoughtPauseActive() {
      return this.thoughtPauseUntilMillis > monotonicMillis();
   }

   private RecipeDisplayId findRecipeForOutput(Item outputItem) {
      try {
         ClientRecipeBook recipeBook = mc.player.getRecipeBook();
         ContextMap displayContext = new ContextMap.Builder()
            .withParameter(SlotDisplayContext.REGISTRIES, mc.level.registryAccess())
            .create(SlotDisplayContext.CONTEXT);
         List<RecipeCollection> collections = recipeBook.getCollections();

         for (int collectionIndex = collections.size() - 1; collectionIndex >= 0; collectionIndex--) {
            List<RecipeDisplayEntry> recipes = collections.get(collectionIndex).getRecipes();

            for (int recipeIndex = recipes.size() - 1; recipeIndex >= 0; recipeIndex--) {
               RecipeDisplayEntry recipe = recipes.get(recipeIndex);

               for (ItemStack resultStack : recipe.resultItems(displayContext)) {
                  if (!resultStack.isEmpty() && resultStack.getItem() == outputItem) {
                     return recipe.id();
                  }
               }
            }
         }
      } catch (Throwable recipeLookupFailure) {
         recipeLookupFailure.printStackTrace();
      }

      return null;
   }

   private int findInventoryItemIndex(Item item) {
      for (int inventoryIndex = 0; inventoryIndex < mc.player.getInventory().items.size(); inventoryIndex++) {
         ItemStack stack = mc.player.getInventory().items.get(inventoryIndex);
         if (!stack.isEmpty() && stack.getItem() == item) {
            return inventoryIndex;
         }
      }

      return -1;
   }

   private boolean flipAuctionPage(ChestMenu menu) {
      boolean serverPackAccepted = sg.SessionResourcePackState.isAccepted();
      int nextPageSlot = serverPackAccepted ? getTimingConfig().serverPackNextPageSlot() : getTimingConfig().nextPageSlot();
      if (nextPageSlot >= 0 && nextPageSlot < menu.slots.size()) {
         ItemStack nextPageStack = menu.getSlot(nextPageSlot).getItem();
         if (nextPageStack.isEmpty()) {
            return false;
         }

         sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, nextPageSlot);
         return true;
      } else {
         return false;
      }
   }

   public boolean hasCraftAccessRank() {
      if (mc.level == null) {
         return false;
      }

      Scoreboard scoreboard = mc.level.getScoreboard();
      Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
      if (sidebar == null) {
         return false;
      }

      for (PlayerScoreEntry scoreEntry : scoreboard.listPlayerScores(sidebar)) {
         if (!scoreEntry.owner().startsWith(CRAFT_RANK_HIDDEN_PREFIX)) {
            PlayerTeam team = scoreboard.getPlayersTeam(scoreEntry.owner());
            if (team != null) {
               String scoreText = PlayerTeam.formatNameForTeam(
                     team, Component.literal(scoreEntry.owner())
                  )
                  .getString();
               if (scoreText.contains(CRAFT_RANK_LINE_TOKEN)) {
                  String rankName = scoreText.substring(scoreText.indexOf(CRAFT_RANK_SUBSTRING_TOKEN) + 6)
                     .replaceAll(CRAFT_RANK_TRAILING_PATTERN, "")
                     .trim();
                  if (!rankName.isEmpty()) {
                     return CRAFT_ACCESS_RANKS.contains(rankName);
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean hasCraftingGridItem(CraftingMenu menu, Item item) {
      for (int gridSlot = 1; gridSlot <= 9; gridSlot++) {
         if (menu.getSlot(gridSlot).getItem().getItem() == item) {
            return true;
         }
      }

      return false;
   }

   private void tickPhaseTimeout() {
      if (phase != this.watchedPhase) {
         this.watchedPhase = phase;
         this.watchedPhaseStartedMillis = System.currentTimeMillis();
      } else if (this.watchedPhaseStartedMillis == 0L) {
         this.watchedPhaseStartedMillis = System.currentTimeMillis();
      } else if (System.currentTimeMillis() - this.watchedPhaseStartedMillis >= PHASE_STALL_TIMEOUT_MILLIS) {
         sg.ClientTraceLog.log(PHASE_STALL_TRACE_CHANNEL, "фаза " + phase + " не менялась 5 мин — сброс на CheckInv");
         if (mc.screen != null) {
            mc.player.closeContainer();
         }

         this.setUsingMainHandItem(false);
         this.drinkingInvisibility = false;
         phase = ItemCrafter.Phase.CheckInv;
         this.watchedPhase = phase;
         this.watchedPhaseStartedMillis = System.currentTimeMillis();
      }
   }

   private int countOrdinaryDynamite() {
      int count = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (this.isOrdinaryDynamite(stack)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private int findEmptyChestSlot() {
      if (mc.player.containerMenu instanceof ChestMenu menu) {
         int chestSlotCount = menu.slots.size() - 36;
         if (chestSlotCount < 0) {
            chestSlotCount = 0;
         }

         for (int slotIndex = 0; slotIndex < chestSlotCount; slotIndex++) {
            if (menu.getSlot(slotIndex).getItem().isEmpty()) {
               return slotIndex;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private void tickGoldenAppleWorkflow() {
      switch (phase) {
         case CheckInv:
            int goldenAppleCount = this.countInventoryItem(Items.GOLDEN_APPLE);
            int goldIngotCount = this.countInventoryItem(Items.GOLD_INGOT);
            int appleCount = this.countInventoryItem(Items.APPLE);
            if (goldenAppleCount >= 1) {
               phase = ItemCrafter.Phase.Sell;
               return;
            }

            if (goldIngotCount >= 8 && appleCount >= 1) {
               phase = ItemCrafter.Phase.Craft;
               return;
            }

            if (goldIngotCount < 8) {
               if (this.countInventoryItem(Items.GOLD_BLOCK) >= 1) {
                  this.gbStep = ItemCrafter.GbStep.CHECK;
                  phase = ItemCrafter.Phase.ConvertGold;
                  return;
               }

               this.gaBuy = this.goldPurchaseModeSetting.isSelected(GOLDEN_APPLE_BLOCK_PURCHASE_MODE) ? ItemCrafter.GaBuy.GOLD_BLOCK : ItemCrafter.GaBuy.GOLD_INGOT;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            if (appleCount < 1) {
               this.gaBuy = ItemCrafter.GaBuy.APPLE;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            phase = ItemCrafter.Phase.CheckInv;
            break;
         case BuyItems:
            this.buyGoldenAppleIngredients();
            break;
         case Craft:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.gaStep = ItemCrafter.GaStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu craftMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickGoldenAppleCraft(craftMenu)) {
               mc.player.closeContainer();
               this.gaStep = ItemCrafter.GaStep.CHECK;
               phase = ItemCrafter.Phase.Sell;
            }
            break;
         case ConvertGold:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.gbStep = ItemCrafter.GbStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu convertMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickGoldBlockConversion(convertMenu)) {
               this.gbStep = ItemCrafter.GbStep.CHECK;
               mc.player.closeContainer();
               phase = ItemCrafter.Phase.CheckInv;
            }
            break;
         case FireWorkBoost:
         default:
            phase = ItemCrafter.Phase.CheckInv;
            break;
         case Sell:
            long sellUnitPrice = this.getConfiguredSellUnitPrice(this.goldenAppleSellPriceSetting);
            int sellCount = this.getConfiguredSellCount();
            boolean sellComplete = this.tickSellItem(Items.GOLDEN_APPLE, sellUnitPrice, sellCount, false);
            if (sellComplete && this.sgStep == ItemCrafter.SgStep.OPEN) {
               phase = ItemCrafter.Phase.CheckInv;
            }
            break;
         case Perevist:
            this.tickStorageRelist();
            break;
         case OZhid:
            this.tickStorageWait();
      }
   }

   public ItemCrafter() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.craftItemSetting = new ModeSetting(CRAFT_ITEM_SETTING_LABEL, DEFAULT_CRAFT_ITEM, FIREWORK_MODE, EXPERIENCE_MODE, GOLDEN_APPLE_MODE, ENCHANTED_APPLE_MODE, EMERALD_SWORD_MODE, TIER_WHITE_MODE);
      this.fireworkSellPriceSetting = new TextSetting(FIREWORK_SELL_PRICE_LABEL, DEFAULT_FIREWORK_SELL_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(FIREWORK_PRICE_VISIBLE_MODE)).withDescription(FIREWORK_PRICE_DESCRIPTION);
      this.gunpowderStackPriceSetting = new TextSetting(GUNPOWDER_STACK_PRICE_LABEL, DEFAULT_GUNPOWDER_STACK_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(GUNPOWDER_PRICE_VISIBLE_MODE)).withDescription(GUNPOWDER_PRICE_DESCRIPTION);
      this.sugarCaneStackPriceSetting = new TextSetting(SUGAR_CANE_STACK_PRICE_LABEL, DEFAULT_SUGAR_CANE_STACK_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(CANE_PRICE_VISIBLE_MODE)).withDescription(SUGAR_CANE_PRICE_DESCRIPTION);
      this.goldStackPriceSetting = new TextSetting(GOLD_STACK_PRICE_LABEL, DEFAULT_GOLD_STACK_PRICE)
         .numbersOnly(true)
         .visibleWhen(() -> this.craftItemSetting.isSelected(GOLD_PRICE_EXPERIENCE_VISIBLE_MODE) || this.craftItemSetting.isSelected(GOLD_PRICE_ENCHANTED_VISIBLE_MODE) || this.craftItemSetting.isSelected(GOLD_PRICE_GOLDEN_VISIBLE_MODE))
         .withDescription(GOLD_PRICE_DESCRIPTION);
      this.diamondStackPriceSetting = new TextSetting(DIAMOND_STACK_PRICE_LABEL, DEFAULT_DIAMOND_STACK_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(DIAMOND_PRICE_VISIBLE_MODE)).withDescription(DIAMOND_PRICE_DESCRIPTION);
      this.appleStackPriceSetting = new TextSetting(APPLE_STACK_PRICE_LABEL, DEFAULT_APPLE_STACK_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(APPLE_PRICE_ENCHANTED_VISIBLE_MODE) || this.craftItemSetting.isSelected(APPLE_PRICE_GOLDEN_VISIBLE_MODE)).withDescription(APPLE_PRICE_DESCRIPTION);
      this.useCraftCommandSetting = new BooleanSetting(USE_CRAFT_COMMAND_LABEL, false).withDescription(CRAFT_COMMAND_DESCRIPTION);
      this.sellTierItemsSetting = new BooleanSetting(SELL_TIER_ITEMS_LABEL, true).visibleWhen(() -> this.craftItemSetting.isSelected(TIER_SELL_WHITE_VISIBLE_MODE) || this.craftItemSetting.isSelected(TIER_SELL_BLACK_VISIBLE_MODE)).withDescription(SELL_TIER_ITEMS_DESCRIPTION);
      this.autoInvisibilitySetting = new BooleanSetting(AUTO_INVISIBILITY_LABEL, false).withDescription(AUTO_INVISIBILITY_DESCRIPTION);
      this.experienceSellPriceSetting = new TextSetting(EXPERIENCE_SELL_PRICE_LABEL, DEFAULT_EXPERIENCE_SELL_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(EXPERIENCE_PRICE_VISIBLE_MODE)).withDescription(EXPERIENCE_PRICE_DESCRIPTION);
      this.goldenAppleSellPriceSetting = new TextSetting(GOLDEN_APPLE_SELL_PRICE_LABEL, DEFAULT_GOLDEN_APPLE_SELL_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(GOLDEN_APPLE_PRICE_VISIBLE_MODE)).withDescription(GOLDEN_APPLE_PRICE_DESCRIPTION);
      this.enchantedAppleSellPriceSetting = new TextSetting(ENCHANTED_APPLE_SELL_PRICE_LABEL, DEFAULT_ENCHANTED_APPLE_SELL_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(ENCHANTED_APPLE_PRICE_VISIBLE_MODE)).withDescription(ENCHANTED_APPLE_PRICE_DESCRIPTION);
      this.woodStackPriceSetting = new TextSetting(WOOD_STACK_PRICE_LABEL, DEFAULT_WOOD_STACK_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(WOOD_PRICE_VISIBLE_MODE)).withDescription(WOOD_PRICE_DESCRIPTION);
      this.emeraldSwordSellPriceSetting = new TextSetting(EMERALD_SWORD_SELL_PRICE_LABEL, DEFAULT_EMERALD_SWORD_SELL_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(SWORD_PRICE_VISIBLE_MODE)).withDescription(SWORD_PRICE_DESCRIPTION);
      this.dynamiteUnitPriceSetting = new TextSetting(DYNAMITE_UNIT_PRICE_LABEL, DEFAULT_DYNAMITE_UNIT_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(DYNAMITE_PRICE_VISIBLE_MODE)).withDescription(DYNAMITE_PRICE_DESCRIPTION);
      this.redstoneStackPriceSetting = new TextSetting(REDSTONE_STACK_PRICE_LABEL, DEFAULT_REDSTONE_STACK_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(REDSTONE_PRICE_VISIBLE_MODE)).withDescription(REDSTONE_PRICE_DESCRIPTION);
      this.tierWhiteSellPriceSetting = new TextSetting(TIER_WHITE_SELL_PRICE_LABEL, DEFAULT_TIER_WHITE_SELL_PRICE).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(TIER_WHITE_PRICE_VISIBLE_MODE)).withDescription(TIER_WHITE_PRICE_DESCRIPTION);
      this.goldPurchaseModeSetting = new ModeSetting(GOLD_PURCHASE_MODE_LABEL, DEFAULT_GOLD_PURCHASE_MODE, GOLD_INGOT_PURCHASE_MODE, GOLD_BLOCK_PURCHASE_MODE).visibleWhen(() -> this.craftItemSetting.isSelected(GOLD_PURCHASE_EXPERIENCE_MODE) || this.craftItemSetting.isSelected(GOLD_PURCHASE_ENCHANTED_APPLE_MODE) || this.craftItemSetting.isSelected(GOLD_PURCHASE_GOLDEN_APPLE_MODE)).withDescription(GOLD_PURCHASE_MODE_DESCRIPTION);
      this.appleSellCountSetting = new TextSetting(APPLE_SELL_COUNT_LABEL, DEFAULT_APPLE_SELL_COUNT).numbersOnly(true).visibleWhen(() -> this.craftItemSetting.isSelected(SELL_COUNT_ENCHANTED_APPLE_MODE) || this.craftItemSetting.isSelected(SELL_COUNT_GOLDEN_APPLE_MODE)).withDescription(APPLE_SELL_COUNT_DESCRIPTION);
      this.actionTimer = new Stopwatch();
      this.buyTimer = new Stopwatch();
      this.auctionContainerId = -1;
      this.auctionPageTimer = new Stopwatch();
      this.suspiciousPriceContainerId = -1;
      this.suspiciousPriceTimer = new Stopwatch();
      this.soldNotificationPending = false;
      this.watchedPhase = null;
      this.watchedPhaseStartedMillis = 0L;
      this.gbStep = ItemCrafter.GbStep.CHECK;
      this.goldBlockConversionTimer = new Stopwatch();
      this.twBuy = ItemCrafter.TwBuy.DYNAMITE;
      this.twConvert = ItemCrafter.TwConvert.DUST_TO_BLOCK;
      this.twConvStep = ItemCrafter.TwConvStep.CHECK;
      this.redstoneConversionTimer = new Stopwatch();
      this.twStep = ItemCrafter.TwStep.CHECK;
      this.tierWhiteCraftTimer = new Stopwatch();
      this.esBuy = ItemCrafter.EsBuy.WOOD;
      this.esShopStep = ItemCrafter.EsShopStep.OPEN;
      this.esConvert = ItemCrafter.EsConvert.LOGS_TO_PLANKS;
      this.esConvStep = ItemCrafter.EsConvStep.CHECK;
      this.woodConversionTimer = new Stopwatch();
      this.esStep = ItemCrafter.EsStep.CHECK;
      this.emeraldSwordCraftTimer = new Stopwatch();
      this.emeraldSwordBatchCount = 0;
      this.chBuy = ItemCrafter.ChBuy.GOLD_INGOT;
      this.chConvStep = ItemCrafter.ChConvStep.CHECK;
      this.enchantedAppleGoldConversionTimer = new Stopwatch();
      this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
      this.enchantedAppleCraftTimer = new Stopwatch();
      this.missingRecipeTimer = new Stopwatch();
      this.auctionPagesFlipped = 0;
      this.auctionRefreshTimer = new Stopwatch();
      this.experienceMergeStep = 0;
      this.aimingAtCraftingTable = false;
      this.craftAimStartedMillis = 0L;
      this.craftAimDurationMillis = 0L;
      this.craftingTablePosition = null;
      this.expBuy = ItemCrafter.ExpBuy.DIAMOND;
      this.expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
      this.convStep = ItemCrafter.ConvStep.CHECK;
      this.goldNuggetConversionTimer = new Stopwatch();
      this.dbStep = ItemCrafter.DbStep.CHECK;
      this.diamondConversionResultTaken = false;
      this.diamondBlockConversionTimer = new Stopwatch();
      this.goldConversionResultTaken = false;
      this.expStep = ItemCrafter.ExpStep.CHECK;
      this.experienceCraftTimer = new Stopwatch();
      this.experienceCraftProgress = 0;
      this.experienceGoldProgress = 0;
      this.experienceDiamondProgress = 0;
      this.gaBuy = ItemCrafter.GaBuy.GOLD_INGOT;
      this.gaStep = ItemCrafter.GaStep.CHECK;
      this.goldenAppleCraftTimer = new Stopwatch();
      this.afkTurnController = new sg.AfkTurnController();
      this.sgStep = ItemCrafter.SgStep.OPEN;
      this.sellTimer = new Stopwatch();
      this.sellTotalPrice = 0L;
      this.sellStackCount = 64;
      this.sellResultPending = false;
      this.splitRemainingCount = 0;
      this.splitContainerId = -1;
      this.splitSourceSlot = -1;
      this.splitTargetSlot = -1;
      this.splitClickTimer = new Stopwatch();
      this.sellItemMatcher = null;
      this.fireworkCraftPending = false;
      this.balanceKnown = false;
      this.fireworkSellPending = false;
      this.fireworkActionTimer = new Stopwatch();
      this.drinkingInvisibility = false;
      this.invisibilityUseTimer = new Stopwatch();
      this.craftStep = ItemCrafter.CraftStep.CHECK;
      this.fireworkIngredient = null;
      this.fireworkIngredientSlot = -1;
      this.craftingPaper = false;
      this.fireworkCraftTimer = new Stopwatch();
      this.setSessionScoped(true);
      this.addSettings(
         this.craftItemSetting,
         this.useCraftCommandSetting,
         this.sellTierItemsSetting,
         this.autoInvisibilitySetting,
         this.fireworkSellPriceSetting,
         this.experienceSellPriceSetting,
         this.goldenAppleSellPriceSetting,
         this.enchantedAppleSellPriceSetting,
         this.emeraldSwordSellPriceSetting,
         this.tierWhiteSellPriceSetting,
         this.gunpowderStackPriceSetting,
         this.sugarCaneStackPriceSetting,
         this.goldPurchaseModeSetting,
         this.goldStackPriceSetting,
         this.diamondStackPriceSetting,
         this.appleStackPriceSetting,
         this.woodStackPriceSetting,
         this.dynamiteUnitPriceSetting,
         this.redstoneStackPriceSetting,
         this.appleSellCountSetting
      );
   }

   public int findUnboostedFireworkSlot(Player player) {
      AbstractContainerMenu menu = player.containerMenu;

      for (int slotIndex = menu.slots.size() - 1; slotIndex >= 0; slotIndex--) {
         ItemStack stack = menu.slots.get(slotIndex).getItem();
         if (!stack.isEmpty() && stack.getItem() == Items.FIREWORK_ROCKET && getFireworkPower(stack) != 4) {
            return slotIndex;
         }
      }

      return -1;
   }

   private boolean hasPendingCraftingItems(CraftingMenu menu) {
      if (!this.getCarriedStack().isEmpty()) {
         return true;
      }

      for (int gridSlot = 1; gridSlot <= 9; gridSlot++) {
         if (!menu.getSlot(gridSlot).getItem().isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private void reportMissingRecipe(String recipeDescription) {
      if (this.missingRecipeTimer.hasElapsed(MISSING_RECIPE_LOG_INTERVAL_MILLIS, true)) {
         sg.ClientTraceLog.log(MISSING_RECIPE_TRACE_CHANNEL, "нет рецепта в книге: " + recipeDescription + " — сервер его не открыл, руками разложить нечем");
         ClientChat.send("§c[Крафтер] сервер не открыл рецепт: " + recipeDescription);
      }
   }

   private int findInventoryIngredientSlot(CraftingMenu menu, Item item, int minCount) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container instanceof Inventory) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()
               && stack.getItem() == item
               && stack.getCount() >= minCount) {
               return slotIndex;
            }
         }
      }

      return -1;
   }

   private int countTierWhiteDynamite() {
      int count = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (this.isTierWhiteDynamite(stack)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private int countInventoryItem(Item item) {
      int count = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty() && stack.getItem() == item) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private int findFirstInventoryIngredientSlot(CraftingMenu menu, Item item) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container instanceof Inventory) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stack.getItem() == item) {
               return slotIndex;
            }
         }
      }

      return -1;
   }

   private void refreshAuctionSearch(ChestMenu menu) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      int maxPageFlips = timing.maxPageFlips();
      if (this.auctionPagesFlipped < maxPageFlips && this.hasNextAuctionPage()) {
         if (this.auctionRefreshTimer.hasElapsed(timing.pageFlipDelayMillis(this.auctionRefreshTimer), true)) {
            if (this.flipAuctionPage(menu)) {
               this.auctionPagesFlipped++;
               this.buyTimer.reset();
               return;
            }

            this.auctionPagesFlipped = maxPageFlips;
         }
      } else {
         if (this.auctionRefreshTimer.hasElapsed(timing.refreshDelayMillis(this.auctionRefreshTimer), true)) {
            sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, timing.refreshSlot());
            this.buyTimer.reset();
         }
      }
   }

   private void loadOwnerState(ItemCrafter.State state) {
      this.actionTimer = state.actionTimer;
      this.buyTimer = state.buyTimer;
      this.auctionContainerId = state.auctionContainerId;
      this.auctionPageTimer = state.auctionPageTimer;
      this.suspiciousPriceContainerId = state.suspiciousPriceContainerId;
      this.suspiciousPriceTimer = state.suspiciousPriceTimer;
      this.soldNotificationPending = state.soldNotificationPending;
      phase = state.phase;
      this.watchedPhase = state.watchedPhase;
      this.watchedPhaseStartedMillis = state.watchedPhaseStartedMillis;
      this.gbStep = state.gbStep;
      this.goldBlockConversionTimer = state.goldBlockConversionTimer;
      this.twBuy = state.twBuy;
      this.twConvert = state.twConvert;
      this.twConvStep = state.twConvStep;
      this.redstoneConversionTimer = state.redstoneConversionTimer;
      this.twStep = state.twStep;
      this.tierWhiteCraftTimer = state.tierWhiteCraftTimer;
      this.esBuy = state.esBuy;
      this.esShopStep = state.esShopStep;
      this.esConvert = state.esConvert;
      this.esConvStep = state.esConvStep;
      this.woodConversionTimer = state.woodConversionTimer;
      this.esStep = state.esStep;
      this.emeraldSwordCraftTimer = state.emeraldSwordCraftTimer;
      this.emeraldSwordBatchCount = state.emeraldSwordBatchCount;
      this.chBuy = state.chBuy;
      this.chConvStep = state.chConvStep;
      this.enchantedAppleGoldConversionTimer = state.enchantedAppleGoldConversionTimer;
      this.enchantedAppleCraftStep = state.enchantedAppleCraftStep;
      this.enchantedAppleCraftTimer = state.enchantedAppleCraftTimer;
      this.auctionPagesFlipped = state.auctionPagesFlipped;
      this.auctionRefreshTimer = state.auctionRefreshTimer;
      this.experienceMergeStep = state.experienceMergeStep;
      this.aimingAtCraftingTable = state.aimingAtCraftingTable;
      this.craftAimStartedMillis = state.craftAimStartedMillis;
      this.craftAimDurationMillis = state.craftAimDurationMillis;
      this.craftAimStartYaw = state.craftAimStartYaw;
      this.craftAimStartPitch = state.craftAimStartPitch;
      this.craftAimTargetYaw = state.craftAimTargetYaw;
      this.craftAimTargetPitch = state.craftAimTargetPitch;
      this.missingRecipeTimer = state.missingRecipeTimer;
      this.craftingTablePosition = state.craftingTablePosition;
      this.expBuy = state.expBuy;
      this.expConvert = state.expConvert;
      this.convStep = state.convStep;
      this.goldNuggetConversionTimer = state.goldNuggetConversionTimer;
      this.dbStep = state.dbStep;
      this.diamondConversionResultTaken = state.diamondConversionResultTaken;
      this.diamondBlockConversionTimer = state.diamondBlockConversionTimer;
      this.goldConversionResultTaken = state.goldConversionResultTaken;
      this.expStep = state.expStep;
      this.experienceCraftTimer = state.experienceCraftTimer;
      this.experienceCraftProgress = state.experienceCraftProgress;
      this.experienceGoldProgress = state.experienceGoldProgress;
      this.experienceDiamondProgress = state.experienceDiamondProgress;
      this.gaBuy = state.gaBuy;
      this.gaStep = state.gaStep;
      this.goldenAppleCraftTimer = state.goldenAppleCraftTimer;
      this.sgStep = state.sgStep;
      this.sellTimer = state.sellTimer;
      this.sellTotalPrice = state.sellTotalPrice;
      this.sellStackCount = state.sellStackCount;
      this.sellResultPending = state.sellResultPending;
      this.sellItemMatcher = state.sellItemMatcher;
      this.fireworkCraftPending = state.fireworkCraftPending;
      currentBalance = state.currentBalance;
      this.balanceKnown = state.balanceKnown;
      this.fireworkSellPending = state.fireworkSellPending;
      this.fireworkActionTimer = state.fireworkActionTimer;
      this.drinkingInvisibility = state.drinkingInvisibility;
      this.invisibilityUseTimer = state.invisibilityUseTimer;
      this.craftStep = state.craftStep;
      this.fireworkIngredient = state.fireworkIngredient;
      this.fireworkIngredientSlot = state.fireworkIngredientSlot;
      this.craftingPaper = state.craftingPaper;
      this.fireworkCraftTimer = state.fireworkCraftTimer;
      this.actionsSinceThoughtPause = state.actionsSinceThoughtPause;
      this.thoughtPauseActionThreshold = state.thoughtPauseActionThreshold;
      this.thoughtPauseUntilMillis = state.thoughtPauseUntilMillis;
      this.emptyBalanceAttempts = state.emptyBalanceAttempts;
      this.emptyBalanceAttemptLimit = state.emptyBalanceAttemptLimit;
      this.emptyBalanceCooldownUntilMillis = state.emptyBalanceCooldownUntilMillis;
      this.splitRemainingCount = state.splitRemainingCount;
      this.splitContainerId = state.splitContainerId;
      this.splitSourceSlot = state.splitSourceSlot;
      this.splitTargetSlot = state.splitTargetSlot;
      this.splitClickTimer = state.splitClickTimer;
      this.afkTurnController = state.afkTurnController;
   }

   private void returnCarriedStack(CraftingMenu menu, ItemStack carriedStack) {
      int emptySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
      int returnSlot = emptySlot != -1
         ? emptySlot
         : this.findInventoryIngredientSlot(menu, carriedStack.getItem(), 1);
      if (returnSlot != -1) {
         mc.gameMode.handleInventoryMouseClick(menu.containerId, returnSlot, 0, ClickType.PICKUP, mc.player);
      }
   }

   private int getMinimumExperienceIngredientCount(CraftingMenu menu) {
      int minCount = INITIAL_MIN_EXPERIENCE_INGREDIENT_COUNT;

      for (int ingredientSlot : EXPERIENCE_NUGGET_SLOTS) {
         minCount = Math.min(minCount, menu.getSlot(ingredientSlot).getItem().getCount());
      }

      return minCount == EMPTY_EXPERIENCE_INGREDIENT_COUNT ? 0 : minCount;
   }

   private boolean tickGoldBlockConversion(CraftingMenu menu) {
      if (!this.goldBlockConversionTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.gbStep) {
         case CHECK:
            if (this.goldConversionResultTaken && this.countInventoryItem(Items.GOLD_INGOT) >= 1) {
               this.goldConversionResultTaken = false;
               return true;
            } else {
               int goldBlockCount = this.countAvailableCraftIngredient(menu, Items.GOLD_BLOCK);
               if (goldBlockCount < 1) {
                  if (this.hasPendingCraftingItems(menu)) {
                     this.gbStep = ItemCrafter.GbStep.CLEAR;
                     this.goldBlockConversionTimer.reset();
                     return false;
                  }

                  this.gbStep = ItemCrafter.GbStep.CHECK;
                  this.goldConversionResultTaken = false;
                  return true;
               }

               this.gbStep = ItemCrafter.GbStep.PLACE_RECIPE;
               this.goldBlockConversionTimer.reset();
               return false;
            }
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeWithIngredient(Items.GOLD_INGOT, Items.GOLD_BLOCK);
            if (recipe == null) {
               this.reportMissingRecipe(GOLD_INGOT_RECIPE_DESCRIPTION);
               if (!this.fillIngredientSlots(menu, SINGLE_INPUT_SLOTS, Items.GOLD_BLOCK)) {
                  this.goldBlockConversionTimer.reset();
                  return false;
               }

               this.gbStep = ItemCrafter.GbStep.TAKE_RESULT;
               this.goldBlockConversionTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.gbStep = ItemCrafter.GbStep.TAKE_RESULT;
            this.goldBlockConversionTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            ItemStack resultStack = menu.getSlot(0).getItem();
            if (!carriedStack.isEmpty()) {
               int emptySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.goldBlockConversionTimer.reset();
               return false;
            } else {
               if (resultStack.getItem() == Items.GOLD_INGOT) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.goldConversionResultTaken = true;
                  this.goldBlockConversionTimer.reset();
                  return false;
               }

               this.gbStep = ItemCrafter.GbStep.CLEAR;
               this.goldBlockConversionTimer.reset();
               return false;
            }
         case CLEAR:
            ItemStack clearCarriedStack = this.getCarriedStack();
            if (!clearCarriedStack.isEmpty()) {
               int clearEmptySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (clearEmptySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearEmptySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.goldBlockConversionTimer.reset();
               return false;
            } else {
               for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
                  if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                     mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                     this.goldBlockConversionTimer.reset();
                     return false;
                  }
               }

               this.gbStep = ItemCrafter.GbStep.CHECK;
               this.goldConversionResultTaken = false;
               return true;
            }
         default:
            return false;
      }
   }

   private int getTargetAppleGoldBlockCount() {
      int appleCount = Math.min(this.countInventoryItem(Items.APPLE), 64);
      return appleCount * 8;
   }

   private void consumePendingSignals() {
      ItemCrafter.Signals signals = getSignalsForOwner(BotSessionManager.getInstance().getCurrentOwnerKey());
      if (signals.storageFull) {
         signals.storageFull = false;
         phase = ItemCrafter.Phase.Perevist;
         this.actionTimer.reset();
      }

      if (signals.itemSold) {
         signals.itemSold = false;
         if (getTimingConfig().humanizationEnabled() && ThreadLocalRandom.current().nextDouble() < getTimingConfig().ignoreSoldChance()) {
            sg.ClientTraceLog.log(SOLD_NOTIFICATION_TRACE_CHANNEL, SOLD_IGNORED_TRACE_MESSAGE);
         } else {
            if (mc.screen != null) {
               mc.player.closeContainer();
            }

            this.fireworkCraftPending = false;
            this.fireworkSellPending = false;
            this.resetSellWorkflow();
            this.soldNotificationPending = true;
            this.sellTimer.reset();
            phase = ItemCrafter.Phase.Sell;
         }
      }

      if (signals.fireworkMissingFromHand) {
         signals.fireworkMissingFromHand = false;
         this.recoverMissingFireworkHand();
      }

      if (signals.afkRejected) {
         signals.afkRejected = false;
         this.afkTurnController.start();
         this.actionTimer.reset();
      }
   }

   private void buyGoldenAppleIngredients() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      ItemCrafter.BuyPlan buyPlan;
      switch (this.gaBuy) {
         case APPLE:
            String appleSearchText = timing.searchText(GOLDEN_APPLE_SEARCH_KEY, DEFAULT_GOLDEN_APPLE_SEARCH_TEXT);
            int appleTargetCount = timing.targetCount(GOLDEN_APPLE_TARGET_KEY, 1);
            int appleCount = this.countInventoryItem(Items.APPLE);
            buyPlan = new ItemCrafter.BuyPlan(
               GOLDEN_APPLE_PLAN_KEY,
               appleSearchText,
               appleSearchText,
               appleStack -> appleStack.getItem() == Items.APPLE,
               this.getConfiguredUnitPriceLimit(GOLDEN_APPLE_PRICE_KEY, this.appleStackPriceSetting, 64),
               appleCount >= appleTargetCount,
               appleTargetCount - appleCount
            );
            break;
         case GOLD_BLOCK:
            String goldBlockSearchText = timing.searchText(GOLDEN_GOLD_BLOCK_SEARCH_KEY, DEFAULT_GOLDEN_GOLD_BLOCK_SEARCH_TEXT);
            int goldBlockCount = this.countInventoryItem(Items.GOLD_BLOCK);
            buyPlan = new ItemCrafter.BuyPlan(
               GOLDEN_GOLD_BLOCK_PLAN_KEY,
               goldBlockSearchText,
               goldBlockSearchText,
               goldBlockStack -> goldBlockStack.getItem() == Items.GOLD_BLOCK,
               this.getGoldBlockUnitPriceLimit(),
               goldBlockCount >= 1,
               1 - goldBlockCount
            );
            break;
         default:
            String goldIngotSearchText = timing.searchText(GOLDEN_GOLD_INGOT_SEARCH_KEY, DEFAULT_GOLDEN_GOLD_INGOT_SEARCH_TEXT);
            int goldIngotTargetCount = timing.targetCount(GOLDEN_GOLD_INGOT_TARGET_KEY, 8);
            int goldIngotCount = this.countInventoryItem(Items.GOLD_INGOT);
            buyPlan = new ItemCrafter.BuyPlan(
               GOLDEN_GOLD_INGOT_PLAN_KEY,
               goldIngotSearchText,
               goldIngotSearchText,
               goldIngotStack -> goldIngotStack.getItem() == Items.GOLD_INGOT,
               this.getConfiguredUnitPriceLimit(GOLDEN_GOLD_INGOT_PRICE_KEY, this.goldStackPriceSetting, 64),
               goldIngotCount >= goldIngotTargetCount,
               goldIngotTargetCount - goldIngotCount
            );
      }

      if (this.tickBuyPlan(buyPlan)) {
         phase = ItemCrafter.Phase.CheckInv;
      }
   }

   private boolean isHoldingUnboostedFirework() {
      ItemStack stack = mc.player.getMainHandItem();
      return !stack.isEmpty() && stack.getItem() == Items.FIREWORK_ROCKET
         ? getFireworkPower(stack) != 4
         : false;
   }

   private boolean hasInventoryStackAtLeast(Predicate<ItemStack> itemMatcher, int minCount) {
      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty()
            && itemMatcher.test(stack)
            && stack.getCount() >= minCount) {
            return true;
         }
      }

      return false;
   }

   private boolean tickTierWhiteCraft(CraftingMenu menu) {
      if (!this.tierWhiteCraftTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.twStep) {
         case CHECK:
            if (this.countOrdinaryDynamite() >= 8 && this.countInventoryItem(Items.REDSTONE_BLOCK) >= 1) {
               this.twStep = ItemCrafter.TwStep.PLACE_DYNAMITE;
               this.tierWhiteCraftTimer.reset();
               return false;
            }

            return true;
         case PLACE_DYNAMITE:
            ItemStack dynamiteCarriedStack = this.getCarriedStack();
            if (!dynamiteCarriedStack.isEmpty()) {
               for (int dynamiteSlot : TIER_WHITE_DYNAMITE_SLOTS) {
                  if (menu.getSlot(dynamiteSlot).getItem().isEmpty()) {
                     mc.gameMode.handleInventoryMouseClick(menu.containerId, dynamiteSlot, 1, ClickType.PICKUP, mc.player);
                     this.tierWhiteCraftTimer.reset();
                     return false;
                  }
               }

               int dynamiteReturnSlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (dynamiteReturnSlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, dynamiteReturnSlot, 0, ClickType.PICKUP, mc.player);
               }

               this.twStep = ItemCrafter.TwStep.PLACE_REDSTONE;
               this.tierWhiteCraftTimer.reset();
               return false;
            } else {
               int inventoryDynamiteSlot = this.findOrdinaryDynamiteIngredientSlot(menu);
               if (inventoryDynamiteSlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, inventoryDynamiteSlot, 0, ClickType.PICKUP, mc.player);
                  this.tierWhiteCraftTimer.reset();
                  return false;
               }

               boolean dynamiteGridComplete = true;

               for (int dynamiteGridSlot : TIER_WHITE_DYNAMITE_SLOTS) {
                  if (!this.isOrdinaryDynamite(menu.getSlot(dynamiteGridSlot).getItem())) {
                     dynamiteGridComplete = false;
                     break;
                  }
               }

               this.twStep = dynamiteGridComplete ? ItemCrafter.TwStep.PLACE_REDSTONE : ItemCrafter.TwStep.CLEAR;
               this.tierWhiteCraftTimer.reset();
               return false;
            }
         case PLACE_REDSTONE:
            ItemStack redstoneCarriedStack = this.getCarriedStack();
            if (redstoneCarriedStack.isEmpty()) {
               int redstoneInventorySlot = this.findFirstInventoryIngredientSlot(menu, Items.REDSTONE_BLOCK);
               if (redstoneInventorySlot == -1) {
                  this.twStep = ItemCrafter.TwStep.CLEAR;
                  this.tierWhiteCraftTimer.reset();
                  return false;
               }

               mc.gameMode.handleInventoryMouseClick(menu.containerId, redstoneInventorySlot, 0, ClickType.PICKUP, mc.player);
               this.tierWhiteCraftTimer.reset();
               return false;
            } else {
               if (redstoneCarriedStack.getItem() != Items.REDSTONE_BLOCK) {
                  this.returnCarriedStack(menu, redstoneCarriedStack);
                  this.tierWhiteCraftTimer.reset();
                  return false;
               }

               mc.gameMode.handleInventoryMouseClick(menu.containerId, 5, 1, ClickType.PICKUP, mc.player);
               int redstoneReturnSlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (redstoneReturnSlot != -1 && !this.getCarriedStack().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, redstoneReturnSlot, 0, ClickType.PICKUP, mc.player);
               }

               this.twStep = ItemCrafter.TwStep.TAKE_RESULT;
               this.tierWhiteCraftTimer.reset();
               return false;
            }
         case TAKE_RESULT:
            ItemStack resultCarriedStack = this.getCarriedStack();
            if (!resultCarriedStack.isEmpty()) {
               int resultReturnSlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (resultReturnSlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, resultReturnSlot, 0, ClickType.PICKUP, mc.player);
               }

               this.tierWhiteCraftTimer.reset();
               return false;
            } else {
               if (this.isTierWhiteDynamite(menu.getSlot(0).getItem())) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.tierWhiteCraftTimer.reset();
                  return false;
               }

               this.twStep = ItemCrafter.TwStep.CLEAR;
               this.tierWhiteCraftTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.tierWhiteCraftTimer.reset();
                  return false;
               }
            }

            if (this.countOrdinaryDynamite() >= 8 && this.countInventoryItem(Items.REDSTONE_BLOCK) >= 1) {
               this.twStep = ItemCrafter.TwStep.CHECK;
               this.tierWhiteCraftTimer.reset();
               return false;
            }

            this.twStep = ItemCrafter.TwStep.CHECK;
            return true;
         default:
            return false;
      }
   }

   private int findExperienceMergeTargetSlot(AbstractContainerMenu menu, ItemStack carriedStack) {
      for (int partialSlotIndex = 0; partialSlotIndex < menu.slots.size(); partialSlotIndex++) {
         ItemStack partialStack = menu.getSlot(partialSlotIndex).getItem();
         if (partialStack.getItem() == Items.EXPERIENCE_BOTTLE && partialStack.getCount() < 64) {
            return partialSlotIndex;
         }
      }

      for (int emptySlotIndex = 0; emptySlotIndex < menu.slots.size(); emptySlotIndex++) {
         if (menu.getSlot(emptySlotIndex).getItem().isEmpty()) {
            return emptySlotIndex;
         }
      }

      return -1;
   }

   public static int getFireworkPower(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.FIREWORK_ROCKET) {
         Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
         return fireworks == null ? 0 : fireworks.flightDuration();
      } else {
         return -1;
      }
   }

   private int parseDigitsOrZero(String text) {
      String digits = text == null ? "" : text.replaceAll(NON_DIGIT_PATTERN, "");
      if (digits.isEmpty()) {
         return 0;
      }

      try {
         return Integer.parseInt(digits);
      } catch (Exception parseFailure) {
         return 0;
      }
   }

   private boolean tickWoodConversion(CraftingMenu menu) {
      if (!this.woodConversionTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      Item conversionOutputItem = this.esConvert == ItemCrafter.EsConvert.LOGS_TO_PLANKS ? null : Items.STICK;
      switch (this.esConvStep) {
         case CHECK:
            if (this.esConvert == ItemCrafter.EsConvert.LOGS_TO_PLANKS) {
               if (this.countSelectedWoodType(true) >= 2) {
                  return true;
               }

               if (this.countAllLogs() < 1) {
                  return true;
               }
            } else {
               if (this.countInventoryItem(Items.STICK) >= 1) {
                  return true;
               }

               if (this.countSelectedWoodType(true) < 2) {
                  return true;
               }
            }

            this.esConvStep = ItemCrafter.EsConvStep.PLACE_RECIPE;
            this.woodConversionTimer.reset();
            return false;
         case PLACE_RECIPE:
            boolean convertingLogs = this.esConvert == ItemCrafter.EsConvert.LOGS_TO_PLANKS;
            RecipeDisplayId recipe = convertingLogs
               ? this.findPlankRecipe()
               : this.findStickRecipe();
            if (recipe == null) {
               this.reportMissingRecipe(convertingLogs ? PLANK_RECIPE_DESCRIPTION : STICK_RECIPE_DESCRIPTION);
               Item inputItem = this.selectMostAbundantWoodType(!convertingLogs);
               if (inputItem == null) {
                  return true;
               }

               if (!this.fillIngredientSlots(menu, convertingLogs ? SINGLE_INPUT_SLOTS : STICK_RECIPE_PLANK_SLOTS, inputItem)) {
                  this.woodConversionTimer.reset();
                  return false;
               }

               this.esConvStep = ItemCrafter.EsConvStep.TAKE_RESULT;
               this.woodConversionTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.esConvStep = ItemCrafter.EsConvStep.TAKE_RESULT;
            this.woodConversionTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.woodConversionTimer.reset();
               return false;
            } else {
               ItemStack resultStack = menu.getSlot(0).getItem();
               boolean resultMatches = this.esConvert == ItemCrafter.EsConvert.LOGS_TO_PLANKS
                  ? this.isPlank(resultStack.getItem())
                  : resultStack.getItem() == Items.STICK;
               if (resultMatches && !resultStack.isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.woodConversionTimer.reset();
                  return false;
               }

               this.esConvStep = ItemCrafter.EsConvStep.CLEAR;
               this.woodConversionTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.woodConversionTimer.reset();
                  return false;
               }
            }

            boolean conversionComplete = this.esConvert == ItemCrafter.EsConvert.LOGS_TO_PLANKS
               ? this.countSelectedWoodType(true) >= 2 || this.countAllLogs() < 1
               : this.countInventoryItem(Items.STICK) >= 1 || this.countSelectedWoodType(true) < 2;
            this.esConvStep = ItemCrafter.EsConvStep.CHECK;
            if (conversionComplete) {
               return true;
            } else {
               this.woodConversionTimer.reset();
               return false;
            }
         default:
            return false;
      }
   }

   private void reportCraftCostEstimate() {
      double ingotUnitCost;
      if (this.goldPurchaseModeSetting.isSelected(COST_BLOCK_PURCHASE_MODE)) {
         double goldBlockUnitCost = this.parseDigitsOrZero(this.goldStackPriceSetting.getValue()) / COST_GOLD_STACK_SIZE;
         ingotUnitCost = goldBlockUnitCost / COST_INGOTS_PER_BLOCK;
      } else {
         ingotUnitCost = this.parseDigitsOrZero(this.goldStackPriceSetting.getValue()) / COST_INGOT_STACK_SIZE;
      }

      double diamondUnitCost = this.parseDigitsOrZero(this.diamondStackPriceSetting.getValue()) / COST_DIAMOND_STACK_SIZE;
      double appleUnitCost = this.parseDigitsOrZero(this.appleStackPriceSetting.getValue()) / COST_APPLE_STACK_SIZE;
      double recipeCost = UNKNOWN_RECIPE_COST;
      int defaultOutputCount = 1;
      String itemLabel = "";
      String recipeDescription = "";
      byte recipeOutputCount;
      if (this.isCraftItemSelected(COST_EXPERIENCE_MODE)) {
         recipeCost = EXPERIENCE_GOLD_COST_PER_OUTPUT * ingotUnitCost + diamondUnitCost;
         recipeOutputCount = 5;
         itemLabel = COST_EXPERIENCE_ITEM_LABEL;
         recipeDescription = EXPERIENCE_RECIPE_COST_DESCRIPTION;
      } else if (this.isCraftItemSelected(COST_GOLDEN_APPLE_MODE)) {
         recipeCost = GOLDEN_APPLE_INGOT_COUNT * ingotUnitCost + appleUnitCost;
         recipeOutputCount = 1;
         itemLabel = COST_GOLDEN_APPLE_ITEM_LABEL;
         recipeDescription = GOLDEN_APPLE_RECIPE_COST_DESCRIPTION;
      } else {
         if (!this.isCraftItemSelected(COST_ENCHANTED_APPLE_MODE)) {
            return;
         }

         recipeCost = ENCHANTED_APPLE_INGOT_COUNT * ingotUnitCost + appleUnitCost;
         recipeOutputCount = 1;
         itemLabel = COST_ENCHANTED_APPLE_ITEM_LABEL;
         recipeDescription = ENCHANTED_APPLE_RECIPE_COST_DESCRIPTION;
      }

      if (recipeCost <= 0.0) {
         ClientChat.send(MISSING_COST_PRICES_MESSAGE);
      } else {
         double defaultMarkupMultiplier = DEFAULT_COST_MARKUP_MULTIPLIER;
         double unitCost = recipeCost / recipeOutputCount;
         long roundedUnitCost = Math.round(unitCost);
         long markedUpPrice = (long)Math.ceil(unitCost * COST_MARKUP_MULTIPLIER);
         long roundedSellPrice = (markedUpPrice + COST_ROUNDING_OFFSET) / COST_ROUNDING_DIVISOR * COST_ROUNDING_MULTIPLIER;
         long unitProfit = roundedSellPrice - roundedUnitCost;
         double profitPercent = (double)unitProfit / roundedUnitCost * PROFIT_PERCENT_SCALE;
         ClientChat.send("§e[ItemCrafter] §fРасчёт для: §a" + itemLabel);
         ClientChat.send(
            "§f1 слиток = §c"
               + Math.round(ingotUnitCost)
               + " §f| себестоимость 1 шт: §c"
               + roundedUnitCost
               + " §f| продавать от: §a"
               + roundedSellPrice
               + " §7(+"
               + String.format(PROFIT_PERCENT_FORMAT, profitPercent)
               + "%)"
         );
      }
   }

   private boolean isInvisibilityPotion(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents == null) {
            return false;
         }

         for (MobEffectInstance effect : potionContents.getAllEffects()) {
            if (effect.getEffect().value() == MobEffects.INVISIBILITY.value()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private String getConfiguredCraftItem() {
      sg.BotAccountConfig account = getCurrentAccountConfig();
      return account != null && !account.craftItem.isEmpty() ? account.craftItem : this.craftItemSetting.getValue();
   }

   @Override
   public void onOwnerGranted() {
      synchronizeOwnerState();
      super.onOwnerGranted();
      this.resetOwnerWorkflow();
   }

   private boolean tickBuyPlan(ItemCrafter.BuyPlan buyPlan) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      this.confirmSuspiciousPrice(timing);
      if (buyPlan.complete) {
         this.emptyBalanceAttempts = 0;
         this.emptyBalanceAttemptLimit = 0;
         this.emptyBalanceCooldownUntilMillis = 0L;
         if (mc.screen != null && this.actionTimer.hasElapsed(timing.closeWrongScreenDelayMillis(), false)) {
            mc.player.closeContainer();
         }

         return true;
      } else {
         Screen screen = mc.screen;
         String screenTitle = screen != null ? screen.getTitle().getString() : "";
         if (!(screen instanceof ContainerScreen)) {
            if (this.actionTimer.hasElapsed(timing.searchOpenDelayMillis(this.actionTimer), true)) {
               this.buyTimer.reset();
               this.auctionPagesFlipped = 0;
               this.auctionContainerId = -1;
               this.sendSessionChatOrCommand("/ah search " + this.chooseHumanizedSearchText(buyPlan.searchKey, buyPlan.searchText));
            }

            return false;
         } else if (screenTitle.contains(BUY_CONFIRMATION_TITLE)) {
            if (this.actionTimer.hasElapsed(timing.buyConfirmDelayMillis(this.actionTimer), true)) {
               mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
            }

            return false;
         } else {
            if (screenTitle.contains(SUSPICIOUS_PRICE_TITLE)) {
               return false;
            }

            if (!screenTitle.contains(buyPlan.expectedTitle)) {
               if (this.actionTimer.hasElapsed(timing.closeWrongScreenDelayMillis(), false)) {
                  mc.player.closeContainer();
               }

               return false;
            } else if (mc.player.containerMenu instanceof ChestMenu menu) {
               if (menu.containerId != this.auctionContainerId) {
                  this.auctionContainerId = menu.containerId;
                  this.auctionPageTimer.reset();
               }

               if (buyPlan.maxUnitPrice <= 0.0) {
                  this.refreshAuctionSearch(menu);
                  return false;
               }

               sg.AuctionLotSelector.Lot lot = sg.AuctionLotSelector.selectLot(
                  menu,
                  buyPlan.itemMatcher,
                  buyPlan.remainingCount,
                  buyPlan.maxUnitPrice,
                  this.balanceKnown ? currentBalance : UNKNOWN_AVAILABLE_BALANCE,
                  timing.preferSmallStacks(),
                  timing
               );
               if (lot == null) {
                  this.refreshAuctionSearch(menu);
                  return false;
               }

               if (!this.auctionPageTimer.hasElapsed(timing.pageToClickDelayMillis(this.auctionPageTimer, sg.AuctionLotSelector.countAuctionItems(menu)), false)) {
                  return false;
               }

               if (this.balanceKnown && lot.totalPrice > currentBalance) {
                  if (this.emptyBalanceCooldownUntilMillis > monotonicMillis()) {
                     return false;
                  }

                  if (!this.buyTimer.hasElapsed(timing.zeroMoneyRetryDelayMillis(this.buyTimer), true)) {
                     return false;
                  }

                  if (this.emptyBalanceAttemptLimit <= 0) {
                     this.emptyBalanceAttemptLimit = Math.max(1, timing.emptyBalanceMaxAttempts());
                  }

                  if (timing.humanizationEnabled() && ++this.emptyBalanceAttempts >= this.emptyBalanceAttemptLimit) {
                     long cooldownMillis = timing.emptyBalanceCooldownMillis();
                     this.emptyBalanceAttempts = 0;
                     this.emptyBalanceAttemptLimit = 0;
                     this.emptyBalanceCooldownUntilMillis = monotonicMillis() + cooldownMillis;
                     sg.ClientTraceLog.log(EMPTY_BALANCE_TRACE_CHANNEL, "не хватает денег на «" + buyPlan.searchText + "» — пауза " + cooldownMillis / MILLIS_PER_COOLDOWN_SECOND + " сек");
                     return false;
                  } else {
                     sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, timing.refreshSlot());
                     return false;
                  }
               } else {
                  this.emptyBalanceAttempts = 0;
                  this.emptyBalanceAttemptLimit = 0;
                  this.emptyBalanceCooldownUntilMillis = 0L;
                  if (this.isThoughtPauseActive()) {
                     return false;
                  }

                  if (this.buyTimer.hasElapsed(timing.betweenBuysDelayMillis(this.buyTimer), true)) {
                     mc.gameMode
                        .handleInventoryMouseClick(menu.containerId, lot.slot, 0, ClickType.QUICK_MOVE, mc.player);
                     this.auctionPagesFlipped = 0;
                     this.recordHumanizedAction();
                  }

                  return false;
               }
            } else {
               return false;
            }
         }
      }
   }

   private void buyEmeraldsFromShop() {
      if (this.countInventoryItem(Items.EMERALD) >= 2) {
         if (mc.screen != null && this.actionTimer.hasElapsed(getTimingConfig().closeWrongScreenDelayMillis(), false)) {
            mc.player.closeContainer();
         }

         this.esShopStep = ItemCrafter.EsShopStep.OPEN;
         phase = ItemCrafter.Phase.CheckInv;
      } else {
         Screen screen = mc.screen;
         String screenTitle = screen != null ? screen.getTitle().getString() : "";
         if (!(screen instanceof AbstractContainerScreen)) {
            if (this.actionTimer.hasElapsed(SHOP_OPEN_DELAY_MILLIS, true)) {
               this.sendSessionChatOrCommand(SHOP_COMMAND);
               this.esShopStep = ItemCrafter.EsShopStep.SELECT_SHOP;
            }
         } else if (screenTitle.contains(SHOP_SELECTION_TITLE)) {
            if (this.actionTimer.hasElapsed(SHOP_SELECTION_DELAY_MILLIS, true)) {
               ItemStack shopSelectorStack = mc.player.containerMenu.getSlot(21).getItem();
               if (!shopSelectorStack.isEmpty() && shopSelectorStack.getItem() == Items.GOLD_INGOT) {
                  mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, 21, 0, ClickType.PICKUP, mc.player);
                  this.esShopStep = ItemCrafter.EsShopStep.BUY_EMERALD;
               }
            }
         } else {
            boolean serverPackAccepted = sg.SessionResourcePackState.isAccepted();
            if (screenTitle.contains(serverPackAccepted ? SERVER_PACK_SHOP_TITLE : VANILLA_SHOP_TITLE)) {
               if (this.actionTimer.hasElapsed(SHOP_BUY_DELAY_MILLIS, true)) {
                  ItemStack emeraldShopStack = mc.player.containerMenu.getSlot(serverPackAccepted ? 14 : 23).getItem();
                  if (!emeraldShopStack.isEmpty()
                     && emeraldShopStack.getItem() == (serverPackAccepted ? Items.PAPER : Items.EMERALD)) {
                     mc.gameMode
                        .handleInventoryMouseClick(
                           mc.player.containerMenu.containerId, serverPackAccepted ? 14 : 23, 1, ClickType.QUICK_MOVE, mc.player
                        );
                  }
               }
            }
         }
      }
   }

   private boolean fillIngredientSlots(CraftingMenu menu, int[] inputSlots, Item item, int maxPerSlot) {
      ItemStack carriedStack = this.getCarriedStack();
      boolean carryingIngredient = !carriedStack.isEmpty() && carriedStack.getItem() == item;
      int minCountSlot = -1;
      int minSlotCount = INITIAL_MIN_GRID_COUNT;

      for (int inputSlot : inputSlots) {
         ItemStack gridStack = menu.getSlot(inputSlot).getItem();
         if (!gridStack.isEmpty() && gridStack.getItem() != item) {
            return true;
         }

         if (gridStack.getCount() < minSlotCount) {
            minSlotCount = gridStack.getCount();
            minCountSlot = inputSlot;
         }
      }

      int targetPerSlot = Math.min(item.getDefaultInstance().getMaxStackSize(), maxPerSlot);
      targetPerSlot = Math.max(
         1, Math.min(targetPerSlot, this.countAvailableCraftIngredient(menu, item) / inputSlots.length)
      );
      if (minSlotCount >= targetPerSlot) {
         if (carryingIngredient) {
            this.returnCarriedStack(menu, carriedStack);
            return false;
         } else {
            return true;
         }
      } else if (!carryingIngredient) {
         if (!carriedStack.isEmpty()) {
            this.returnCarriedStack(menu, carriedStack);
            return false;
         }

         int inventorySlot = this.findLargestInventoryIngredientSlot(menu, item);
         if (inventorySlot == -1) {
            return true;
         }

         mc.gameMode.handleInventoryMouseClick(menu.containerId, inventorySlot, 0, ClickType.PICKUP, mc.player);
         return false;
      } else if (inputSlots.length == 1) {
         mc.gameMode.handleInventoryMouseClick(menu.containerId, minCountSlot, 0, ClickType.PICKUP, mc.player);
         return false;
      } else if (carriedStack.getCount() < inputSlots.length) {
         mc.gameMode.handleInventoryMouseClick(menu.containerId, minCountSlot, 1, ClickType.PICKUP, mc.player);
         return false;
      } else {
         this.distributeCarriedStack(menu, inputSlots);
         return false;
      }
   }

   private void resetSellWorkflow() {
      this.sgStep = ItemCrafter.SgStep.OPEN;
      this.sellTotalPrice = 0L;
      this.sellStackCount = 64;
      this.sellResultPending = false;
      this.soldNotificationPending = false;
      this.sellTimer.reset();
      if (this.splitRemainingCount > 0) {
         this.returnSplitCarriedStack();
      }

      this.splitRemainingCount = 0;
      this.splitContainerId = -1;
      this.splitSourceSlot = -1;
      this.splitTargetSlot = -1;
   }

   private boolean tickGoldenAppleCraft(CraftingMenu menu) {
      if (!this.goldenAppleCraftTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.gaStep) {
         case CHECK:
            if (this.countInventoryItem(Items.GOLD_INGOT) >= 8 && this.countInventoryItem(Items.APPLE) >= 1) {
               this.gaStep = ItemCrafter.GaStep.PLACE_RECIPE;
               this.goldenAppleCraftTimer.reset();
               return false;
            }

            return true;
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeForOutput(Items.GOLDEN_APPLE);
            if (recipe == null) {
               this.reportMissingRecipe(GOLDEN_APPLE_RECIPE_DESCRIPTION);
               if (this.fillIngredientSlots(menu, APPLE_SURROUND_INPUT_SLOTS, Items.GOLD_INGOT) && this.fillIngredientSlots(menu, CENTER_INPUT_SLOTS, Items.APPLE)) {
                  this.gaStep = ItemCrafter.GaStep.TAKE_RESULT;
                  this.goldenAppleCraftTimer.reset();
                  return false;
               }

               this.goldenAppleCraftTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.gaStep = ItemCrafter.GaStep.TAKE_RESULT;
            this.goldenAppleCraftTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.goldenAppleCraftTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.GOLDEN_APPLE) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.goldenAppleCraftTimer.reset();
                  return false;
               }

               this.gaStep = ItemCrafter.GaStep.CLEAR;
               this.goldenAppleCraftTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.goldenAppleCraftTimer.reset();
                  return false;
               }
            }

            if (this.countInventoryItem(Items.GOLD_INGOT) >= 8 && this.countInventoryItem(Items.APPLE) >= 1) {
               this.gaStep = ItemCrafter.GaStep.CHECK;
               this.goldenAppleCraftTimer.reset();
               return false;
            }

            this.gaStep = ItemCrafter.GaStep.CHECK;
            return true;
         default:
            return false;
      }
   }

   private int findLargestInventoryIngredientSlot(CraftingMenu menu, Item item) {
      int bestSlot = -1;
      int bestCount = 0;

      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container instanceof Inventory) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()
               && stack.getItem() == item
               && stack.getCount() > bestCount) {
               bestCount = stack.getCount();
               bestSlot = slotIndex;
            }
         }
      }

      return bestSlot;
   }

   private boolean hasSugarCaneStackForPaper() {
      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty() && stack.getItem() == Items.SUGAR_CANE && stack.getCount() >= 3) {
            return true;
         }
      }

      return false;
   }

   private void buySwordWood() {
      String searchText = getTimingConfig().searchText(WOOD_SEARCH_KEY, DEFAULT_WOOD_SEARCH_TEXT);
      boolean ingredientsAvailable = this.countAllLogs() >= 1 || this.countSelectedWoodType(true) >= 2 || this.countInventoryItem(Items.STICK) >= 1;
      ItemCrafter.BuyPlan buyPlan = new ItemCrafter.BuyPlan(
         WOOD_PLAN_KEY,
         searchText,
         searchText,
         woodStack -> this.isLogOrWood(woodStack.getItem()),
         this.getConfiguredUnitPriceLimit(WOOD_PRICE_KEY, this.woodStackPriceSetting, 64),
         ingredientsAvailable,
         1
      );
      if (this.tickBuyPlan(buyPlan)) {
         phase = ItemCrafter.Phase.CheckInv;
      }
   }

   private boolean isCraftItemSelected(String craftItem) {
      return craftItem.equals(this.getConfiguredCraftItem());
   }

   private boolean placeSellStack(Predicate<ItemStack> itemMatcher, int sellCount) {
      this.splitRemainingCount = 0;
      if (!(mc.player.containerMenu instanceof ChestMenu menu)) {
         return false;
      } else {
         if (!mc.player.containerMenu.getCarried().isEmpty()) {
            return false;
         }

         Inventory inventory = mc.player.getInventory();
         int containerId = menu.containerId;
         int chestEmptySlot = this.findEmptyChestSlot();
         if (chestEmptySlot == -1) {
            return false;
         }

         int inventoryEmptySlots = 0;

         for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            if (inventory.getItem(inventorySlot).isEmpty()) {
               inventoryEmptySlots++;
            }
         }

         int sourceInventoryIndex = -1;

         for (int sourceIndex = 0; sourceIndex < 36; sourceIndex++) {
            ItemStack sourceStack = inventory.getItem(sourceIndex);
            if (!sourceStack.isEmpty()
               && itemMatcher.test(sourceStack)
               && sourceStack.getCount() >= sellCount) {
               sourceInventoryIndex = sourceIndex;
               break;
            }
         }

         if (sourceInventoryIndex == -1) {
            return false;
         }

         int sourceCount = inventory.getItem(sourceInventoryIndex).getCount();
         int countToPlace = sellCount;
         int sourceMenuSlot = this.toChestInventorySlot(menu, sourceInventoryIndex);
         if (sourceMenuSlot == -1) {
            return false;
         }

         if (countToPlace >= sourceCount) {
            mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(containerId, chestEmptySlot, 0, ClickType.PICKUP, mc.player);
            if (!mc.player.containerMenu.getCarried().isEmpty()) {
               mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            }

            return false;
         } else {
            if (inventoryEmptySlots < 1) {
               return false;
            }

            mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            if (mc.player.containerMenu.getCarried().isEmpty()) {
               return false;
            }

            if (getTimingConfig().humanizationEnabled()) {
               this.splitRemainingCount = countToPlace;
               this.splitContainerId = containerId;
               this.splitSourceSlot = sourceMenuSlot;
               this.splitTargetSlot = chestEmptySlot;
               return true;
            }

            for (int splitIndex = 0; splitIndex < countToPlace; splitIndex++) {
               mc.gameMode.handleInventoryMouseClick(containerId, chestEmptySlot, 1, ClickType.PICKUP, mc.player);
            }

            mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            return false;
         }
      }
   }

   private RecipeDisplayId findStickRecipe() {
      for (ItemStack plankStack : mc.player.getInventory().items) {
         if (!plankStack.isEmpty() && this.isPlank(plankStack.getItem())) {
            RecipeDisplayId recipe = this.findRecipeWithIngredient(Items.STICK, plankStack.getItem());
            if (recipe != null) {
               return recipe;
            }
         }
      }

      return null;
   }

   private int getExperienceBatchCount() {
      int nuggetCraftCount = this.countInventoryItem(Items.GOLD_NUGGET) / 4;
      int availableCraftCount = Math.min(nuggetCraftCount, this.countInventoryItem(Items.DIAMOND));
      return Math.min(availableCraftCount, 64);
   }

   private int getLargestMatchingStackCount(Predicate<ItemStack> itemMatcher) {
      int maxCount = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty() && itemMatcher.test(stack)) {
            maxCount = Math.max(maxCount, stack.getCount());
         }
      }

      return maxCount;
   }

   public boolean hasTargetGunpowderCount(Player player) {
      return this.hasConfiguredTargetCount(player, Items.GUNPOWDER, GUNPOWDER_TARGET_KEY);
   }

   private RecipeDisplayId findPlankRecipe() {
      Item[][] woodPairs = new Item[][]{
         {Items.OAK_LOG, Items.OAK_PLANKS},
         {Items.OAK_WOOD, Items.OAK_PLANKS},
         {Items.SPRUCE_LOG, Items.SPRUCE_PLANKS},
         {Items.SPRUCE_WOOD, Items.SPRUCE_PLANKS},
         {Items.BIRCH_LOG, Items.BIRCH_PLANKS},
         {Items.BIRCH_WOOD, Items.BIRCH_PLANKS},
         {Items.JUNGLE_LOG, Items.JUNGLE_PLANKS},
         {Items.JUNGLE_WOOD, Items.JUNGLE_PLANKS},
         {Items.ACACIA_LOG, Items.ACACIA_PLANKS},
         {Items.ACACIA_WOOD, Items.ACACIA_PLANKS},
         {Items.DARK_OAK_LOG, Items.DARK_OAK_PLANKS},
         {Items.DARK_OAK_WOOD, Items.DARK_OAK_PLANKS},
         {Items.MANGROVE_LOG, Items.MANGROVE_PLANKS},
         {Items.MANGROVE_WOOD, Items.MANGROVE_PLANKS},
         {Items.CHERRY_LOG, Items.CHERRY_PLANKS},
         {Items.CHERRY_WOOD, Items.CHERRY_PLANKS}
      };

      for (Item[] woodPair : woodPairs) {
         Item logItem = woodPair[0];
         Item plankItem = woodPair[1];
         if (this.countInventoryItem(logItem) >= 1) {
            RecipeDisplayId recipe = this.findRecipeForOutput(plankItem);
            if (recipe != null) {
               return recipe;
            }
         }
      }

      return null;
   }

   private void buyTierWhiteIngredients() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      ItemCrafter.BuyPlan buyPlan;
      if (this.twBuy == ItemCrafter.TwBuy.REDSTONE) {
         String redstoneSearchText = timing.searchText(TIER_WHITE_REDSTONE_SEARCH_KEY, DEFAULT_REDSTONE_SEARCH_TEXT);
         int redstoneTargetCount = timing.targetCount(TIER_WHITE_REDSTONE_TARGET_KEY, 9);
         int redstoneCount = this.countInventoryItem(Items.REDSTONE);
         boolean redstoneAvailable = this.countInventoryItem(Items.REDSTONE_BLOCK) >= 1 || redstoneCount >= redstoneTargetCount;
         buyPlan = new ItemCrafter.BuyPlan(
            TIER_WHITE_REDSTONE_PLAN_KEY,
            redstoneSearchText,
            redstoneSearchText,
            redstoneStack -> redstoneStack.getItem() == Items.REDSTONE,
            this.getConfiguredUnitPriceLimit(TIER_WHITE_REDSTONE_PRICE_KEY, this.redstoneStackPriceSetting, 64),
            redstoneAvailable,
            redstoneTargetCount - redstoneCount
         );
      } else {
         String dynamiteSearchText = timing.searchText(DYNAMITE_SEARCH_KEY, DEFAULT_DYNAMITE_SEARCH_TEXT);
         int dynamiteTargetCount = timing.targetCount(TIER_WHITE_DYNAMITE_TARGET_KEY, 8);
         int dynamiteCount = this.countOrdinaryDynamite();
         buyPlan = new ItemCrafter.BuyPlan(
            TIER_WHITE_DYNAMITE_PLAN_KEY,
            dynamiteSearchText,
            dynamiteSearchText,
            this::isOrdinaryDynamite,
            this.getConfiguredUnitPriceLimit(TIER_WHITE_DYNAMITE_PRICE_KEY, this.dynamiteUnitPriceSetting, 1),
            dynamiteCount >= dynamiteTargetCount,
            dynamiteTargetCount - dynamiteCount
         );
      }

      if (this.tickBuyPlan(buyPlan)) {
         phase = ItemCrafter.Phase.CheckInv;
      }
   }

   private int getEmeraldSwordBatchCapacity(CraftingMenu menu) {
      int emeraldCraftCount = this.countAvailableCraftIngredient(menu, Items.EMERALD) / 2;
      int stickCount = this.countAvailableCraftIngredient(menu, Items.STICK);
      int inventoryCapacity = this.countEmptyInventoryMenuSlots((AbstractContainerMenu)menu) - 3;
      return Math.min(Math.min(emeraldCraftCount, stickCount), Math.min(inventoryCapacity, 16 - this.emeraldSwordBatchCount));
   }

   private void buyEnchantedAppleIngredients() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      ItemCrafter.BuyPlan buyPlan;
      switch (this.chBuy) {
         case APPLE:
            String appleSearchText = timing.searchText(ENCHANTED_APPLE_SEARCH_KEY, DEFAULT_ENCHANTED_APPLE_SEARCH_TEXT);
            int appleTargetCount = timing.targetCount(ENCHANTED_APPLE_TARGET_KEY, 1);
            int appleCount = this.countInventoryItem(Items.APPLE);
            buyPlan = new ItemCrafter.BuyPlan(
               ENCHANTED_APPLE_PLAN_KEY,
               appleSearchText,
               appleSearchText,
               appleStack -> appleStack.getItem() == Items.APPLE,
               this.getConfiguredUnitPriceLimit(ENCHANTED_APPLE_PRICE_KEY, this.appleStackPriceSetting, 64),
               appleCount >= appleTargetCount,
               appleTargetCount - appleCount
            );
            break;
         case GOLD_BLOCK:
            String goldBlockSearchText = timing.searchText(ENCHANTED_GOLD_BLOCK_SEARCH_KEY, DEFAULT_ENCHANTED_GOLD_BLOCK_SEARCH_TEXT);
            int goldBlockTargetCount = 8;
            int goldBlockCount = this.countInventoryItem(Items.GOLD_BLOCK);
            buyPlan = new ItemCrafter.BuyPlan(
               ENCHANTED_GOLD_BLOCK_PLAN_KEY,
               goldBlockSearchText,
               goldBlockSearchText,
               goldBlockStack -> goldBlockStack.getItem() == Items.GOLD_BLOCK,
               this.getGoldBlockUnitPriceLimit(),
               goldBlockCount >= goldBlockTargetCount,
               goldBlockTargetCount - goldBlockCount
            );
            break;
         default:
            String goldIngotSearchText = timing.searchText(ENCHANTED_GOLD_INGOT_SEARCH_KEY, DEFAULT_ENCHANTED_GOLD_INGOT_SEARCH_TEXT);
            int goldIngotTargetCount = timing.targetCount(ENCHANTED_GOLD_INGOT_TARGET_KEY, 72);
            int goldIngotCount = this.countInventoryItem(Items.GOLD_INGOT);
            buyPlan = new ItemCrafter.BuyPlan(
               ENCHANTED_GOLD_INGOT_PLAN_KEY,
               goldIngotSearchText,
               goldIngotSearchText,
               goldIngotStack -> goldIngotStack.getItem() == Items.GOLD_INGOT,
               this.getConfiguredUnitPriceLimit(ENCHANTED_GOLD_INGOT_PRICE_KEY, this.goldStackPriceSetting, 64),
               goldIngotCount >= goldIngotTargetCount,
               goldIngotTargetCount - goldIngotCount
            );
      }

      if (this.tickBuyPlan(buyPlan)) {
         phase = ItemCrafter.Phase.CheckInv;
      }
   }

   private boolean tickGoldNuggetConversion(CraftingMenu menu) {
      if (!this.goldNuggetConversionTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.convStep) {
         case CHECK:
            if (this.countInventoryItem(Items.DIAMOND) < 1) {
               return true;
            } else {
               int targetNuggetCount = this.getTargetExperienceNuggetCount();
               int nuggetCount = this.countInventoryItem(Items.GOLD_NUGGET);
               if (nuggetCount >= targetNuggetCount) {
                  return true;
               } else {
                  if (this.countInventoryItem(Items.GOLD_INGOT) < 1) {
                     return true;
                  }

                  this.convStep = ItemCrafter.ConvStep.PLACE_RECIPE;
                  this.goldNuggetConversionTimer.reset();
                  return false;
               }
            }
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeWithIngredient(Items.GOLD_NUGGET, Items.GOLD_INGOT);
            if (recipe != null) {
               mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
               this.convStep = ItemCrafter.ConvStep.TAKE_RESULT;
               this.goldNuggetConversionTimer.reset();
               return false;
            }

            this.convStep = ItemCrafter.ConvStep.HAND_TAKE;
            this.goldNuggetConversionTimer.reset();
            return false;
         case HAND_TAKE:
            int ingotInventorySlot = this.findLargestInventoryIngredientSlot(menu, Items.GOLD_INGOT);
            if (ingotInventorySlot == -1) {
               return true;
            }

            mc.gameMode.handleInventoryMouseClick(menu.containerId, ingotInventorySlot, 0, ClickType.PICKUP, mc.player);
            this.convStep = ItemCrafter.ConvStep.HAND_PUT;
            this.goldNuggetConversionTimer.reset();
            return false;
         case HAND_PUT:
            mc.gameMode.handleInventoryMouseClick(menu.containerId, 1, 0, ClickType.PICKUP, mc.player);
            this.convStep = ItemCrafter.ConvStep.TAKE_RESULT;
            this.goldNuggetConversionTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               } else {
                  int existingIngredientSlot = this.findInventoryIngredientSlot(menu, carriedStack.getItem(), 1);
                  if (existingIngredientSlot != -1) {
                     mc.gameMode.handleInventoryMouseClick(menu.containerId, existingIngredientSlot, 0, ClickType.PICKUP, mc.player);
                  }
               }

               this.goldNuggetConversionTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.GOLD_NUGGET) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.goldNuggetConversionTimer.reset();
                  return false;
               }

               this.convStep = ItemCrafter.ConvStep.CLEAR;
               this.goldNuggetConversionTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.goldNuggetConversionTimer.reset();
                  return false;
               }
            }

            if (this.countInventoryItem(Items.GOLD_NUGGET) >= this.getTargetExperienceNuggetCount()) {
               this.convStep = ItemCrafter.ConvStep.CHECK;
               return true;
            } else {
               if (this.countInventoryItem(Items.GOLD_INGOT) >= 1) {
                  this.convStep = ItemCrafter.ConvStep.CHECK;
                  this.goldNuggetConversionTimer.reset();
                  return false;
               }

               this.convStep = ItemCrafter.ConvStep.CHECK;
               return true;
            }
         default:
            return false;
      }
   }

   private static sg.AutomationTimingConfig getTimingConfig() {
      return sg.AutomationTimingConfig.getInstance();
   }

   private int countEmptyChestSlots() {
      if (mc.player.containerMenu instanceof ChestMenu menu) {
         int chestSlotCount = menu.slots.size() - 36;
         if (chestSlotCount < 0) {
            chestSlotCount = 0;
         }

         int emptySlotCount = 0;

         for (int slotIndex = 0; slotIndex < chestSlotCount; slotIndex++) {
            if (menu.getSlot(slotIndex).getItem().isEmpty()) {
               emptySlotCount++;
            }
         }

         return emptySlotCount;
      } else {
         return 0;
      }
   }

   private int countSelectedWoodType(boolean planks) {
      Item item = this.selectMostAbundantWoodType(planks);
      return item == null ? 0 : this.countInventoryItem(item);
   }

   @Override
   public String getSessionStatus(Object ownerKey) {
      ItemCrafter.Phase ownerPhase = ownerKey == activeOwner
         ? phase
         : (statesByOwner.containsKey(ownerKey) ? statesByOwner.get(ownerKey).phase : null);
      if (ownerPhase == null) {
         return NO_OWNER_STATE_TEXT;
      }

      return switch (ownerPhase) {
         case CheckInv -> CHECK_INVENTORY_PHASE_TEXT;
         case BuyItems -> BUY_INGREDIENTS_PHASE_TEXT;
         case Craft -> CRAFT_PHASE_TEXT;
         case ConvertGold -> CONVERT_PHASE_TEXT;
         case FireWorkBoost -> BOOST_PHASE_TEXT;
         case Sell -> SELL_PHASE_TEXT;
         case Perevist -> RELIST_PHASE_TEXT;
         case OZhid -> WAIT_PHASE_TEXT;
      };
   }

   private int countAvailableCraftIngredient(CraftingMenu menu, Item item) {
      return this.countInventoryItem(item) + this.countCarriedItem(item) + this.countCraftingGridItem(menu, item);
   }

   private boolean tickExperienceCraft(CraftingMenu menu) {
      if (!this.experienceCraftTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.expStep) {
         case CHECK:
            if (this.countInventoryItem(Items.GOLD_NUGGET) >= 4 && this.countInventoryItem(Items.DIAMOND) >= 1) {
               this.expStep = ItemCrafter.ExpStep.PLACE_RECIPE;
               this.experienceCraftTimer.reset();
               return false;
            }

            return true;
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findExperienceRecipe();
            if (recipe == null) {
               this.reportMissingRecipe(EXPERIENCE_BOTTLE_RECIPE_DESCRIPTION);
               if (this.fillIngredientSlots(menu, EXPERIENCE_NUGGET_SLOTS, Items.GOLD_NUGGET) && this.fillIngredientSlots(menu, CENTER_INPUT_SLOTS, Items.DIAMOND)) {
                  this.expStep = ItemCrafter.ExpStep.TAKE_RESULT;
                  this.experienceCraftTimer.reset();
                  return false;
               }

               this.experienceCraftTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.expStep = ItemCrafter.ExpStep.TAKE_RESULT;
            this.experienceCraftTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.experienceCraftTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.EXPERIENCE_BOTTLE) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.experienceCraftTimer.reset();
                  return false;
               }

               this.expStep = ItemCrafter.ExpStep.CLEAR;
               this.experienceCraftTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.experienceCraftTimer.reset();
                  return false;
               }
            }

            if (this.countInventoryItem(Items.GOLD_NUGGET) >= 4 && this.countInventoryItem(Items.DIAMOND) >= 1) {
               this.expStep = ItemCrafter.ExpStep.CHECK;
               this.experienceCraftTimer.reset();
               return false;
            }

            this.expStep = ItemCrafter.ExpStep.CHECK;
            return true;
         default:
            return false;
      }
   }

   private boolean hasFireworkIngredients() {
      return this.countInventoryItem(Items.PAPER) >= 1 && this.countInventoryItem(Items.GUNPOWDER) >= 1;
   }

   private boolean tickEmeraldSwordCraft(CraftingMenu menu) {
      if (!this.emeraldSwordCraftTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.esStep) {
         case CHECK:
            if (this.emeraldSwordBatchCount >= 16) {
               return true;
            } else {
               if (this.countInventoryItem(Items.EMERALD) >= 2 && this.countInventoryItem(Items.STICK) >= 1) {
                  if (this.countEmptyInventoryMenuSlots((AbstractContainerMenu)menu) < 4) {
                     return true;
                  }

                  this.esStep = ItemCrafter.EsStep.PLACE_RECIPE;
                  this.emeraldSwordCraftTimer.reset();
                  return false;
               }

               return true;
            }
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeWithIngredient(Items.DIAMOND_SWORD, Items.EMERALD);
            if (recipe == null) {
               this.reportMissingRecipe(EMERALD_SWORD_RECIPE_DESCRIPTION);
               int batchCapacity = this.getEmeraldSwordBatchCapacity(menu);
               if (batchCapacity < 1) {
                  this.esStep = ItemCrafter.EsStep.CLEAR;
                  this.emeraldSwordCraftTimer.reset();
                  return false;
               }

               if (this.fillIngredientSlots(menu, EMERALD_SWORD_EMERALD_SLOTS, Items.EMERALD, batchCapacity)
                  && this.fillIngredientSlot(menu, EMERALD_SWORD_STICK_SLOTS[0], Items.STICK, batchCapacity)) {
                  this.esStep = ItemCrafter.EsStep.TAKE_RESULT;
                  this.emeraldSwordCraftTimer.reset();
                  return false;
               }

               this.emeraldSwordCraftTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, false);
            this.esStep = ItemCrafter.EsStep.TAKE_RESULT;
            this.emeraldSwordCraftTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.emeraldSwordCraftTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.DIAMOND_SWORD) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.emeraldSwordBatchCount = this.countInventoryItem(Items.DIAMOND_SWORD);
                  this.emeraldSwordCraftTimer.reset();
                  return false;
               }

               this.esStep = ItemCrafter.EsStep.CLEAR;
               this.emeraldSwordCraftTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.emeraldSwordCraftTimer.reset();
                  return false;
               }
            }

            this.esStep = ItemCrafter.EsStep.CHECK;
            this.emeraldSwordCraftTimer.reset();
            return false;
         default:
            return false;
      }
   }

   public boolean hasTargetSugarCaneCount(Player player) {
      return this.hasConfiguredTargetCount(player, Items.SUGAR_CANE, SUGAR_CANE_TARGET_KEY);
   }

   private BlockPos findNearestCraftingTable(int radius) {
      if (mc.level != null && mc.player != null) {
         BlockPos playerPosition = mc.player.blockPosition();
         BlockPos nearestPosition = null;
         double nearestDistanceSquared = INITIAL_CRAFT_TABLE_DISTANCE_SQUARED;

         for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetY = -radius; offsetY <= radius; offsetY++) {
               for (int offsetZ = -radius;
                  offsetZ <= radius;
                  offsetZ++
               ) {
                  BlockPos position = playerPosition.offset(
                     offsetX, offsetY, offsetZ
                  );
                  BlockState blockState = mc.level.getBlockState(position);
                  if (blockState.getBlock() == Blocks.CRAFTING_TABLE) {
                     double distanceSquared = mc.player
                        .position()
                        .distanceToSqr(position.getX() + TABLE_SEARCH_CENTER_X, position.getY() + TABLE_SEARCH_CENTER_Y, position.getZ() + TABLE_SEARCH_CENTER_Z);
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

   private boolean tickSellStackSplit() {
      if (this.splitRemainingCount <= 0) {
         return true;
      } else if (!(mc.player.containerMenu instanceof ChestMenu menu && this.isSellGuiOpen())) {
         this.returnSplitCarriedStack();
         this.splitRemainingCount = 0;
         return true;
      } else {
         if (mc.player.containerMenu.getCarried().isEmpty()) {
            this.splitRemainingCount = 0;
            return true;
         }

         if (!this.splitClickTimer.hasElapsed(getTimingConfig().rightClickDelayMillis(this.splitClickTimer), true)) {
            return false;
         }

         mc.gameMode.handleInventoryMouseClick(menu.containerId, this.splitTargetSlot, 1, ClickType.PICKUP, mc.player);
         if (--this.splitRemainingCount > 0) {
            return false;
         }

         this.returnSplitCarriedStack();
         return true;
      }
   }

   private RecipeDisplayId findRecipeWithIngredient(Item outputItem, Item ingredientItem) {
      try {
         ClientRecipeBook recipeBook = mc.player.getRecipeBook();
         ContextMap displayContext = new ContextMap.Builder()
            .withParameter(SlotDisplayContext.REGISTRIES, mc.level.registryAccess())
            .create(SlotDisplayContext.CONTEXT);

         for (RecipeCollection collection : recipeBook.getCollections()) {
            for (RecipeDisplayEntry recipe : collection.getRecipes()) {
               boolean outputMatches = false;

               for (ItemStack resultStack : recipe.resultItems(displayContext)) {
                  if (!resultStack.isEmpty() && resultStack.getItem() == outputItem) {
                     outputMatches = true;
                     break;
                  }
               }

               if (outputMatches && !recipe.craftingRequirements().isEmpty()) {
                  boolean ingredientMatches = false;
                  java.util.Iterator<net.minecraft.world.item.crafting.Ingredient> requirements = recipe.craftingRequirements().get().iterator();

                  while (true) {
                     if (requirements.hasNext()) {
                        Ingredient ingredient = (Ingredient)requirements.next();
                        boolean containsIngredient = ingredient.items()
                           .anyMatch(ingredientHolder -> ingredientHolder.value() == ingredientItem);
                        if (!containsIngredient) {
                           continue;
                        }

                        ingredientMatches = true;
                     }

                     if (ingredientMatches) {
                        return recipe.id();
                     }
                     break;
                  }
               }
            }
         }
      } catch (Throwable recipeLookupFailure) {
         recipeLookupFailure.printStackTrace();
      }

      return null;
   }

   private void tickStorageWait() {
      if (this.actionTimer.hasElapsed(getTimingConfig().storageClearDelayMillis(this.actionTimer), true)) {
         this.fireworkCraftPending = false;
         this.fireworkSellPending = false;
         if (mc.screen != null) {
            mc.player.closeContainer();
         }

         this.resetSellWorkflow();
         phase = ItemCrafter.Phase.Sell;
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
         if (this.drinkingInvisibility) {
            this.setUsingMainHandItem(false);
            this.drinkingInvisibility = false;
         }

         return false;
      } else {
         int potionInventoryIndex = this.findInvisibilityPotionIndex();
         if (potionInventoryIndex == -1) {
            if (this.drinkingInvisibility) {
               this.setUsingMainHandItem(false);
               this.drinkingInvisibility = false;
            }

            this.sendNotification(NO_INVISIBILITY_NOTIFICATION, NO_INVISIBILITY_NOTIFICATION_DETAIL);
            this.sendSessionChatOrCommand(NO_INVISIBILITY_HUB_COMMAND);
            BotSessionManager.getInstance().revokeCurrentModule(this);
            return true;
         } else if (mc.screen != null) {
            if (this.drinkingInvisibility) {
               this.setUsingMainHandItem(false);
               this.drinkingInvisibility = false;
            }

            mc.player.closeContainer();
            this.invisibilityUseTimer.reset();
            return true;
         } else {
            if (!this.invisibilityUseTimer.hasElapsed(INVISIBILITY_ACTION_DELAY_MILLIS, false)) {
               return true;
            }

            Inventory inventory = mc.player.getInventory();
            if (potionInventoryIndex > 8) {
               this.swapInventoryItemToSelectedHotbar(potionInventoryIndex);
               this.invisibilityUseTimer.reset();
               return true;
            }

            if (inventory.selected != potionInventoryIndex) {
               inventory.selected = potionInventoryIndex;
               this.invisibilityUseTimer.reset();
               return true;
            }

            this.drinkingInvisibility = true;
            this.setUsingMainHandItem(true);
            if (!mc.player.isUsingItem()) {
               mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }

            return true;
         }
      }
   }

   private int findTierWhiteInventoryIndex() {
      for (int inventoryIndex = 0; inventoryIndex < mc.player.getInventory().items.size(); inventoryIndex++) {
         if (this.isTierWhiteDynamite(mc.player.getInventory().items.get(inventoryIndex))) {
            return inventoryIndex;
         }
      }

      return -1;
   }

   private int findFullExperienceStackIndex() {
      for (int inventoryIndex = 0; inventoryIndex < mc.player.getInventory().getContainerSize(); inventoryIndex++) {
         ItemStack stack = mc.player.getInventory().getItem(inventoryIndex);
         if (stack.getItem() == Items.EXPERIENCE_BOTTLE && stack.getCount() >= 64) {
            return inventoryIndex;
         }
      }

      return -1;
   }

   private void tickEnchantedAppleWorkflow() {
      switch (phase) {
         case CheckInv:
            int enchantedAppleCount = this.countInventoryItem(Items.ENCHANTED_GOLDEN_APPLE);
            int goldBlockCount = this.countInventoryItem(Items.GOLD_BLOCK);
            int goldIngotCount = this.countInventoryItem(Items.GOLD_INGOT);
            int appleCount = this.countInventoryItem(Items.APPLE);
            if (enchantedAppleCount >= 1) {
               phase = ItemCrafter.Phase.Sell;
               return;
            }

            if (goldBlockCount >= 8 && appleCount >= 1) {
               phase = ItemCrafter.Phase.Craft;
               return;
            }

            if (appleCount < 1) {
               this.chBuy = ItemCrafter.ChBuy.APPLE;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            if (goldBlockCount < 8) {
               if (goldIngotCount >= 9) {
                  phase = ItemCrafter.Phase.ConvertGold;
                  return;
               }

               if (this.goldPurchaseModeSetting.isSelected(ENCHANTED_APPLE_BLOCK_PURCHASE_MODE)) {
                  this.chBuy = ItemCrafter.ChBuy.GOLD_BLOCK;
                  phase = ItemCrafter.Phase.BuyItems;
                  return;
               }

               this.chBuy = ItemCrafter.ChBuy.GOLD_INGOT;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            phase = ItemCrafter.Phase.CheckInv;
            break;
         case BuyItems:
            this.buyEnchantedAppleIngredients();
            break;
         case Craft:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu craftMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickEnchantedAppleCraft(craftMenu)) {
               mc.player.closeContainer();
               this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
               phase = ItemCrafter.Phase.Sell;
            }
            break;
         case ConvertGold:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.chConvStep = ItemCrafter.ChConvStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu convertMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickAppleGoldBlockConversion(convertMenu)) {
               this.chConvStep = ItemCrafter.ChConvStep.CHECK;
               if (this.countInventoryItem(Items.GOLD_BLOCK) >= 8 && this.countInventoryItem(Items.APPLE) >= 1 && this.isCraftingAreaClear(convertMenu)) {
                  this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
                  phase = ItemCrafter.Phase.Craft;
               } else {
                  mc.player.closeContainer();
                  phase = ItemCrafter.Phase.CheckInv;
               }
            }
            break;
         case FireWorkBoost:
         default:
            phase = ItemCrafter.Phase.CheckInv;
            break;
         case Sell:
            long sellUnitPrice = this.getConfiguredSellUnitPrice(this.enchantedAppleSellPriceSetting);
            int sellCount = this.getConfiguredSellCount();
            boolean sellComplete = this.tickSellItem(Items.ENCHANTED_GOLDEN_APPLE, sellUnitPrice, sellCount, false);
            if (sellComplete && this.sgStep == ItemCrafter.SgStep.OPEN) {
               phase = ItemCrafter.Phase.CheckInv;
            }
            break;
         case Perevist:
            this.tickStorageRelist();
            break;
         case OZhid:
            this.tickStorageWait();
      }
   }

   private boolean isLogOrWood(Item item) {
      return item == Items.OAK_WOOD
         || item == Items.SPRUCE_WOOD
         || item == Items.BIRCH_WOOD
         || item == Items.JUNGLE_WOOD
         || item == Items.ACACIA_WOOD
         || item == Items.DARK_OAK_WOOD
         || item == Items.MANGROVE_WOOD
         || item == Items.CHERRY_WOOD
         || item == Items.OAK_LOG
         || item == Items.SPRUCE_LOG
         || item == Items.BIRCH_LOG
         || item == Items.JUNGLE_LOG
         || item == Items.ACACIA_LOG
         || item == Items.DARK_OAK_LOG
         || item == Items.MANGROVE_LOG
         || item == Items.CHERRY_LOG;
   }

   private int getTargetExperienceNuggetCount() {
      int diamondCount = Math.min(this.countInventoryItem(Items.DIAMOND), 64);
      return diamondCount * 4;
   }

   private int findInvisibilityPotionIndex() {
      if (mc.player == null) {
         return -1;
      }

      Inventory inventory = mc.player.getInventory();

      for (int inventoryIndex = 0; inventoryIndex < inventory.items.size(); inventoryIndex++) {
         if (this.isInvisibilityPotion(inventory.items.get(inventoryIndex))) {
            return inventoryIndex;
         }
      }

      return -1;
   }

   private int findLargestSugarCaneIngredientSlot(CraftingMenu menu) {
      int bestSlot = -1;
      int bestCount = 0;

      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container instanceof Inventory) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()
               && stack.getItem() == Items.SUGAR_CANE
               && stack.getCount() > bestCount) {
               bestCount = stack.getCount();
               bestSlot = slotIndex;
            }
         }
      }

      return bestCount >= 3 ? bestSlot : -1;
   }

   private static String transposeSearchTextLetters(String text) {
      if (text != null && text.length() >= 4) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         char[] characters = text.toCharArray();

         for (int attempt = 0; attempt < 4; attempt++) {
            int characterIndex = 1 + random.nextInt(characters.length - 2);
            if (characters[characterIndex] != ' '
               && characters[characterIndex + 1] != ' '
               && characters[characterIndex] != characters[characterIndex + 1]) {
               char firstCharacter = characters[characterIndex];
               characters[characterIndex] = characters[characterIndex + 1];
               characters[characterIndex + 1] = firstCharacter;
               return new String(characters);
            }
         }

         return text;
      } else {
         return text;
      }
   }

   @Override
   protected void onEnabled() {
      synchronizeOwnerState();
      super.onEnabled();
      this.resetOwnerWorkflow();
      if (this.isCraftItemSelected(ENABLE_FIREWORK_MODE) && !this.hasFireworkAccessRank()) {
         ClientChat.send(MISSING_FIREWORK_RANK_MESSAGE);
         this.setEnabled(false);
         this.revokeCurrentOwner();
      } else if (this.autoInvisibilitySetting.getValue() && mc.player != null && this.findInvisibilityPotionIndex() == -1) {
         ClientChat.send(MISSING_INVISIBILITY_MESSAGE);
         this.setEnabled(false);
         this.revokeCurrentOwner();
      } else {
         this.reportCraftCostEstimate();
      }
   }

   private boolean tickSellItem(Item item, long unitPrice, int sellCount, boolean allowRemainder) {
      return this.tickSellMatchingItems(
         stack -> stack.getItem() == item,
         unitPrice,
         sellCount,
         allowRemainder
      );
   }

   private void tickExperienceStackMerge(AbstractContainerMenu menu) {
      ItemStack carriedStack = menu.getCarried();
      switch (this.experienceMergeStep) {
         case 0:
            if (!carriedStack.isEmpty()) {
               this.experienceMergeStep = 1;
               return;
            }

            for (int partialSlotIndex = 0; partialSlotIndex < menu.slots.size(); partialSlotIndex++) {
               ItemStack partialStack = menu.getSlot(partialSlotIndex).getItem();
               if (partialStack.getItem() == Items.EXPERIENCE_BOTTLE && partialStack.getCount() < 64) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, partialSlotIndex, 0, ClickType.PICKUP, mc.player);
                  this.experienceMergeStep = 1;
                  return;
               }
            }
            break;
         case 1:
            if (carriedStack.isEmpty() || carriedStack.getItem() != Items.EXPERIENCE_BOTTLE) {
               this.experienceMergeStep = 0;
               return;
            }

            int experienceSlot = this.findExperienceBottleMenuSlot(menu);
            mc.gameMode.handleInventoryMouseClick(menu.containerId, experienceSlot, 0, ClickType.PICKUP_ALL, mc.player);
            this.experienceMergeStep = 2;
            break;
         case 2:
            if (carriedStack.isEmpty()) {
               this.experienceMergeStep = 0;
               return;
            }

            int mergeTargetSlot = this.findExperienceMergeTargetSlot(menu, carriedStack);
            if (mergeTargetSlot != -1) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, mergeTargetSlot, 0, ClickType.PICKUP, mc.player);
            }

            this.experienceMergeStep = 0;
      }
   }

   private int countEmptyInventoryMenuSlots(AbstractContainerMenu menu) {
      int emptySlots = 0;

      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot != null && slot.container == mc.player.getInventory() && !slot.hasItem()) {
            emptySlots++;
         }
      }

      return emptySlots;
   }

   private long getConfiguredSellUnitPrice(TextSetting fallbackSetting) {
      sg.BotAccountConfig account = getCurrentAccountConfig();
      return account != null && !account.craftSellPrice.isEmpty()
         ? this.parseDigitsOrZero(account.craftSellPrice)
         : this.parseDigitsOrZero(fallbackSetting.getValue());
   }

   private void returnSplitCarriedStack() {
      if (mc.player != null && mc.player.containerMenu instanceof ChestMenu menu) {
         if (menu.containerId == this.splitContainerId) {
            if (!mc.player.containerMenu.getCarried().isEmpty()) {
               int returnSlot = this.splitSourceSlot;
               if (returnSlot < 0 || returnSlot >= menu.slots.size()) {
                  returnSlot = this.findEmptyInventoryMenuSlot(menu);
               }

               if (returnSlot >= 0) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, returnSlot, 0, ClickType.PICKUP, mc.player);
               }
            }
         }
      }
   }

   private boolean tickRedstoneBlockConversion(CraftingMenu menu) {
      if (!this.redstoneConversionTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.twConvStep) {
         case CHECK:
            if (this.countInventoryItem(Items.REDSTONE_BLOCK) >= 1) {
               return true;
            } else {
               if (this.countInventoryItem(Items.REDSTONE) < 9) {
                  return true;
               }

               this.twConvStep = ItemCrafter.TwConvStep.PLACE_RECIPE;
               this.redstoneConversionTimer.reset();
               return false;
            }
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeForOutput(Items.REDSTONE_BLOCK);
            if (recipe == null) {
               this.reportMissingRecipe(REDSTONE_BLOCK_RECIPE_DESCRIPTION);
               if (!this.fillIngredientSlots(menu, FULL_GRID_INPUT_SLOTS, Items.REDSTONE)) {
                  this.redstoneConversionTimer.reset();
                  return false;
               }

               this.twConvStep = ItemCrafter.TwConvStep.TAKE_RESULT;
               this.redstoneConversionTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, false);
            this.twConvStep = ItemCrafter.TwConvStep.TAKE_RESULT;
            this.redstoneConversionTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.redstoneConversionTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.REDSTONE_BLOCK) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.redstoneConversionTimer.reset();
                  return false;
               }

               this.twConvStep = ItemCrafter.TwConvStep.CLEAR;
               this.redstoneConversionTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.redstoneConversionTimer.reset();
                  return false;
               }
            }

            this.twConvStep = ItemCrafter.TwConvStep.CHECK;
            return true;
         default:
            return false;
      }
   }

   private void tickExperienceWorkflow() {
      switch (phase) {
         case CheckInv:
            this.experienceMergeStep = 0;
            int diamondCount = this.countInventoryItem(Items.DIAMOND);
            int nuggetCount = this.countInventoryItem(Items.GOLD_NUGGET);
            int goldIngotCount = this.countInventoryItem(Items.GOLD_INGOT);
            int experienceCount = this.countInventoryItem(Items.EXPERIENCE_BOTTLE);
            if (experienceCount >= 64) {
               phase = ItemCrafter.Phase.Sell;
               return;
            }

            if (nuggetCount >= 4 && diamondCount >= 1) {
               phase = ItemCrafter.Phase.Craft;
               return;
            }

            if (diamondCount < 1) {
               if (this.countInventoryItem(Items.DIAMOND_BLOCK) >= 1) {
                  this.expConvert = ItemCrafter.ExpConvert.DIAMOND_BLOCK_TO_DIAMOND;
                  this.dbStep = ItemCrafter.DbStep.CHECK;
                  this.diamondConversionResultTaken = false;
                  phase = ItemCrafter.Phase.ConvertGold;
                  return;
               }

               this.expBuy = ItemCrafter.ExpBuy.DIAMOND;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            if (nuggetCount < 4) {
               if (goldIngotCount >= 1) {
                  this.expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
                  phase = ItemCrafter.Phase.ConvertGold;
                  return;
               }

               if (this.countInventoryItem(Items.GOLD_BLOCK) >= 1) {
                  this.expConvert = ItemCrafter.ExpConvert.BLOCK_TO_INGOT;
                  this.gbStep = ItemCrafter.GbStep.CHECK;
                  phase = ItemCrafter.Phase.ConvertGold;
                  return;
               }

               this.expBuy = this.goldPurchaseModeSetting.isSelected(EXPERIENCE_BLOCK_PURCHASE_MODE) ? ItemCrafter.ExpBuy.GOLD_BLOCK : ItemCrafter.ExpBuy.GOLD_INGOT;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            phase = ItemCrafter.Phase.CheckInv;
            break;
         case BuyItems:
            this.buyExperienceIngredients();
            break;
         case Craft:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.expStep = ItemCrafter.ExpStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu craftMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickExperienceCraft(craftMenu)) {
               mc.player.closeContainer();
               this.expStep = ItemCrafter.ExpStep.CHECK;
               phase = ItemCrafter.Phase.Sell;
            }
            break;
         case ConvertGold:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.convStep = ItemCrafter.ConvStep.CHECK;
               this.gbStep = ItemCrafter.GbStep.CHECK;
               this.dbStep = ItemCrafter.DbStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu convertMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.expConvert != ItemCrafter.ExpConvert.DIAMOND_BLOCK_TO_DIAMOND
               || this.countAvailableCraftIngredient(convertMenu, Items.DIAMOND_BLOCK) < 1 && this.dbStep == ItemCrafter.DbStep.CHECK) {
               if (this.expConvert != ItemCrafter.ExpConvert.BLOCK_TO_INGOT
                  || this.countAvailableCraftIngredient(convertMenu, Items.GOLD_BLOCK) < 1 && this.gbStep == ItemCrafter.GbStep.CHECK) {
                  this.expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
                  if (this.tickGoldNuggetConversion(convertMenu)) {
                     this.convStep = ItemCrafter.ConvStep.CHECK;
                     if (this.countInventoryItem(Items.GOLD_NUGGET) >= 4 && this.countInventoryItem(Items.DIAMOND) >= 1 && this.isCraftingAreaClear(convertMenu)) {
                        this.expStep = ItemCrafter.ExpStep.CHECK;
                        phase = ItemCrafter.Phase.Craft;
                     } else {
                        mc.player.closeContainer();
                        phase = ItemCrafter.Phase.CheckInv;
                     }
                  }
                  break;
               }

               if (this.tickGoldBlockConversion(convertMenu)) {
                  this.gbStep = ItemCrafter.GbStep.CHECK;
                  this.expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
               }

               return;
            }

            if (this.tickDiamondBlockConversion(convertMenu)) {
               this.dbStep = ItemCrafter.DbStep.CHECK;
               this.diamondConversionResultTaken = false;
               this.expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
               mc.player.closeContainer();
               phase = ItemCrafter.Phase.CheckInv;
            }

            return;
         case FireWorkBoost:
         default:
            phase = ItemCrafter.Phase.CheckInv;
            break;
         case Sell:
            long sellUnitPrice = this.getConfiguredSellUnitPrice(this.experienceSellPriceSetting);
            boolean sellComplete = this.tickSellItem(Items.EXPERIENCE_BOTTLE, sellUnitPrice, 64, false);
            if (sellComplete && this.sgStep == ItemCrafter.SgStep.OPEN) {
               phase = ItemCrafter.Phase.CheckInv;
            }
            break;
         case Perevist:
            this.tickStorageRelist();
            break;
         case OZhid:
            this.tickStorageWait();
      }
   }

   private void tickStorageRelist() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (!(mc.screen instanceof ContainerScreen)) {
         if (mc.screen == null) {
            if (this.actionTimer.hasElapsed(timing.storageOpenDelayMillis(this.actionTimer), true)) {
               this.sendSessionChatOrCommand(AUCTION_STORAGE_COMMAND);
            }
         } else {
            mc.player.closeContainer();
         }
      } else {
         String screenTitle = mc.screen.getTitle().getString();
         if (screenTitle.contains(AUCTION_TITLE) && this.actionTimer.hasElapsed(timing.storageOpenDelayMillis(this.actionTimer), true)) {
            sg.RandomizedInventoryClicks.clickPickup(mc.player.containerMenu.containerId, 46);
         }

         if (screenTitle.contains(AUCTION_STORAGE_TITLE) && this.actionTimer.hasElapsed(timing.storageStepDelayMillis(this.actionTimer), true)) {
            mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, 52, 0, ClickType.PICKUP, mc.player);
            phase = ItemCrafter.Phase.OZhid;
         }
      }
   }

   public boolean hasTargetPaperCount(Player player) {
      return this.hasConfiguredTargetCount(player, Items.PAPER, PAPER_TARGET_KEY);
   }

   private void updateBalanceFromSidebar() {
      if (mc.level != null) {
         Scoreboard scoreboard = mc.level.getScoreboard();
         Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
         if (sidebar != null) {
            for (PlayerScoreEntry scoreEntry : scoreboard.listPlayerScores(sidebar)
               .stream()
               .filter(visibleScoreEntry -> !visibleScoreEntry.owner().startsWith(BALANCE_HIDDEN_SCORE_PREFIX))
               .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed())
               .collect(Collectors.toList())) {
               PlayerTeam team = scoreboard.getPlayersTeam(scoreEntry.owner());
               if (team != null) {
                  String scoreText = PlayerTeam.formatNameForTeam(
                        team, Component.literal(scoreEntry.owner())
                     )
                     .getString();
                  if (scoreText.contains(COIN_LINE_TOKEN)) {
                     Matcher coinMatcher = Pattern.compile(COIN_NUMBER_PATTERN).matcher(scoreText);
                     if (coinMatcher.find()) {
                        String coinDigits = coinMatcher.group().replace(COIN_GROUP_SEPARATOR, "");

                        try {
                           currentBalance = Integer.parseInt(coinDigits);
                           this.balanceKnown = true;
                        } catch (NumberFormatException parseFailure) {
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private void saveOwnerState(ItemCrafter.State state) {
      state.actionTimer = this.actionTimer;
      state.buyTimer = this.buyTimer;
      state.auctionContainerId = this.auctionContainerId;
      state.auctionPageTimer = this.auctionPageTimer;
      state.suspiciousPriceContainerId = this.suspiciousPriceContainerId;
      state.suspiciousPriceTimer = this.suspiciousPriceTimer;
      state.soldNotificationPending = this.soldNotificationPending;
      state.phase = phase;
      state.watchedPhase = this.watchedPhase;
      state.watchedPhaseStartedMillis = this.watchedPhaseStartedMillis;
      state.gbStep = this.gbStep;
      state.goldBlockConversionTimer = this.goldBlockConversionTimer;
      state.twBuy = this.twBuy;
      state.twConvert = this.twConvert;
      state.twConvStep = this.twConvStep;
      state.redstoneConversionTimer = this.redstoneConversionTimer;
      state.twStep = this.twStep;
      state.tierWhiteCraftTimer = this.tierWhiteCraftTimer;
      state.esBuy = this.esBuy;
      state.esShopStep = this.esShopStep;
      state.esConvert = this.esConvert;
      state.esConvStep = this.esConvStep;
      state.woodConversionTimer = this.woodConversionTimer;
      state.esStep = this.esStep;
      state.emeraldSwordCraftTimer = this.emeraldSwordCraftTimer;
      state.emeraldSwordBatchCount = this.emeraldSwordBatchCount;
      state.chBuy = this.chBuy;
      state.chConvStep = this.chConvStep;
      state.enchantedAppleGoldConversionTimer = this.enchantedAppleGoldConversionTimer;
      state.enchantedAppleCraftStep = this.enchantedAppleCraftStep;
      state.enchantedAppleCraftTimer = this.enchantedAppleCraftTimer;
      state.auctionPagesFlipped = this.auctionPagesFlipped;
      state.auctionRefreshTimer = this.auctionRefreshTimer;
      state.experienceMergeStep = this.experienceMergeStep;
      state.aimingAtCraftingTable = this.aimingAtCraftingTable;
      state.craftAimStartedMillis = this.craftAimStartedMillis;
      state.craftAimDurationMillis = this.craftAimDurationMillis;
      state.craftAimStartYaw = this.craftAimStartYaw;
      state.craftAimStartPitch = this.craftAimStartPitch;
      state.craftAimTargetYaw = this.craftAimTargetYaw;
      state.craftAimTargetPitch = this.craftAimTargetPitch;
      state.missingRecipeTimer = this.missingRecipeTimer;
      state.craftingTablePosition = this.craftingTablePosition;
      state.expBuy = this.expBuy;
      state.expConvert = this.expConvert;
      state.convStep = this.convStep;
      state.goldNuggetConversionTimer = this.goldNuggetConversionTimer;
      state.dbStep = this.dbStep;
      state.diamondConversionResultTaken = this.diamondConversionResultTaken;
      state.diamondBlockConversionTimer = this.diamondBlockConversionTimer;
      state.goldConversionResultTaken = this.goldConversionResultTaken;
      state.expStep = this.expStep;
      state.experienceCraftTimer = this.experienceCraftTimer;
      state.experienceCraftProgress = this.experienceCraftProgress;
      state.experienceGoldProgress = this.experienceGoldProgress;
      state.experienceDiamondProgress = this.experienceDiamondProgress;
      state.gaBuy = this.gaBuy;
      state.gaStep = this.gaStep;
      state.goldenAppleCraftTimer = this.goldenAppleCraftTimer;
      state.sgStep = this.sgStep;
      state.sellTimer = this.sellTimer;
      state.sellTotalPrice = this.sellTotalPrice;
      state.sellStackCount = this.sellStackCount;
      state.sellResultPending = this.sellResultPending;
      state.sellItemMatcher = this.sellItemMatcher;
      state.fireworkCraftPending = this.fireworkCraftPending;
      state.currentBalance = currentBalance;
      state.balanceKnown = this.balanceKnown;
      state.fireworkSellPending = this.fireworkSellPending;
      state.fireworkActionTimer = this.fireworkActionTimer;
      state.drinkingInvisibility = this.drinkingInvisibility;
      state.invisibilityUseTimer = this.invisibilityUseTimer;
      state.craftStep = this.craftStep;
      state.fireworkIngredient = this.fireworkIngredient;
      state.fireworkIngredientSlot = this.fireworkIngredientSlot;
      state.craftingPaper = this.craftingPaper;
      state.fireworkCraftTimer = this.fireworkCraftTimer;
      state.actionsSinceThoughtPause = this.actionsSinceThoughtPause;
      state.thoughtPauseActionThreshold = this.thoughtPauseActionThreshold;
      state.thoughtPauseUntilMillis = this.thoughtPauseUntilMillis;
      state.emptyBalanceAttempts = this.emptyBalanceAttempts;
      state.emptyBalanceAttemptLimit = this.emptyBalanceAttemptLimit;
      state.emptyBalanceCooldownUntilMillis = this.emptyBalanceCooldownUntilMillis;
      state.splitRemainingCount = this.splitRemainingCount;
      state.splitContainerId = this.splitContainerId;
      state.splitSourceSlot = this.splitSourceSlot;
      state.splitTargetSlot = this.splitTargetSlot;
      state.splitClickTimer = this.splitClickTimer;
      state.afkTurnController = this.afkTurnController;
   }

   private int countAllPlanks() {
      int count = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty() && this.isPlank(stack.getItem())) {
            count += stack.getCount();
         }
      }

      return count;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive() && event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
         String message = chatPacket.content().getString();
         ItemCrafter.Signals signals = getSignalsForOwner(BotSessionManager.getInstance().getCurrentOwnerKey());
         if (message.startsWith(STORAGE_FULL_MESSAGE_PREFIX) && message.contains(STORAGE_FULL_MESSAGE_SUFFIX)) {
            signals.storageFull = true;
         }

         if (message.startsWith(ITEM_SOLD_MESSAGE_PREFIX) && message.endsWith(ITEM_SOLD_MESSAGE_SUFFIX)) {
            signals.itemSold = true;
         }

         if (message.equals(FIREWORK_HAND_MISSING_MESSAGE)) {
            signals.fireworkMissingFromHand = true;
         }

         if (sg.AfkTurnController.isAfkRejection(message)) {
            signals.afkRejected = true;
         }
      }
   }

   private ItemCrafter.ExpBuy getDefaultExperiencePurchase() {
      return ItemCrafter.ExpBuy.GOLD_INGOT;
   }

   private void buyExperienceIngredients() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      ItemCrafter.BuyPlan buyPlan;
      switch (this.expBuy) {
         case DIAMOND:
            String diamondSearchText = timing.searchText(EXPERIENCE_DIAMOND_SEARCH_KEY, DEFAULT_EXPERIENCE_DIAMOND_SEARCH_TEXT);
            int diamondTargetCount = timing.targetCount(EXPERIENCE_DIAMOND_TARGET_KEY, 1);
            int diamondCount = this.countInventoryItem(Items.DIAMOND);
            buyPlan = new ItemCrafter.BuyPlan(
               EXPERIENCE_DIAMOND_PLAN_KEY,
               diamondSearchText,
               diamondSearchText,
               diamondStack -> diamondStack.getItem() == Items.DIAMOND,
               this.getConfiguredUnitPriceLimit(EXPERIENCE_DIAMOND_PRICE_KEY, this.diamondStackPriceSetting, 64),
               diamondCount >= diamondTargetCount,
               diamondTargetCount - diamondCount
            );
            break;
         case GOLD_BLOCK:
            String goldBlockSearchText = timing.searchText(EXPERIENCE_GOLD_BLOCK_SEARCH_KEY, DEFAULT_EXPERIENCE_GOLD_BLOCK_SEARCH_TEXT);
            int goldBlockCount = this.countInventoryItem(Items.GOLD_BLOCK);
            buyPlan = new ItemCrafter.BuyPlan(
               EXPERIENCE_GOLD_BLOCK_PLAN_KEY,
               goldBlockSearchText,
               goldBlockSearchText,
               goldBlockStack -> goldBlockStack.getItem() == Items.GOLD_BLOCK,
               this.getGoldBlockUnitPriceLimit(),
               goldBlockCount >= 1,
               1 - goldBlockCount
            );
            break;
         default:
            String goldIngotSearchText = timing.searchText(EXPERIENCE_GOLD_INGOT_SEARCH_KEY, DEFAULT_EXPERIENCE_GOLD_INGOT_SEARCH_TEXT);
            int goldIngotTargetCount = timing.targetCount(EXPERIENCE_GOLD_INGOT_TARGET_KEY, 1);
            int goldIngotCount = this.countInventoryItem(Items.GOLD_INGOT);
            buyPlan = new ItemCrafter.BuyPlan(
               EXPERIENCE_GOLD_INGOT_PLAN_KEY,
               goldIngotSearchText,
               goldIngotSearchText,
               goldIngotStack -> goldIngotStack.getItem() == Items.GOLD_INGOT,
               this.getConfiguredUnitPriceLimit(EXPERIENCE_GOLD_INGOT_PRICE_KEY, this.goldStackPriceSetting, 64),
               goldIngotCount >= goldIngotTargetCount,
               goldIngotTargetCount - goldIngotCount
            );
      }

      if (this.tickBuyPlan(buyPlan)) {
         phase = ItemCrafter.Phase.CheckInv;
      }
   }

   private ItemStack getCarriedStack() {
      return mc.player == null ? ItemStack.EMPTY : mc.player.containerMenu.getCarried();
   }

   private void resetOwnerWorkflow() {
      phase = ItemCrafter.Phase.CheckInv;
      this.experienceMergeStep = 0;
      this.twBuy = ItemCrafter.TwBuy.DYNAMITE;
      this.twConvert = ItemCrafter.TwConvert.DUST_TO_BLOCK;
      this.twConvStep = ItemCrafter.TwConvStep.CHECK;
      this.twStep = ItemCrafter.TwStep.CHECK;
      this.esBuy = ItemCrafter.EsBuy.WOOD;
      this.esShopStep = ItemCrafter.EsShopStep.OPEN;
      this.esConvert = ItemCrafter.EsConvert.LOGS_TO_PLANKS;
      this.esConvStep = ItemCrafter.EsConvStep.CHECK;
      this.esStep = ItemCrafter.EsStep.CHECK;
      this.emeraldSwordBatchCount = 0;
      this.chBuy = ItemCrafter.ChBuy.GOLD_INGOT;
      this.chConvStep = ItemCrafter.ChConvStep.CHECK;
      this.enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
      this.expBuy = ItemCrafter.ExpBuy.DIAMOND;
      this.expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
      this.convStep = ItemCrafter.ConvStep.CHECK;
      this.expStep = ItemCrafter.ExpStep.CHECK;
      this.experienceCraftProgress = 0;
      this.experienceGoldProgress = 0;
      this.experienceDiamondProgress = 0;
      this.dbStep = ItemCrafter.DbStep.CHECK;
      this.diamondConversionResultTaken = false;
      this.gaBuy = ItemCrafter.GaBuy.GOLD_INGOT;
      this.gaStep = ItemCrafter.GaStep.CHECK;
      this.gbStep = ItemCrafter.GbStep.CHECK;
      this.auctionPagesFlipped = 0;
      this.auctionRefreshTimer.reset();
      this.craftStep = ItemCrafter.CraftStep.CHECK;
      this.fireworkIngredient = null;
      this.fireworkIngredientSlot = -1;
      this.craftingPaper = false;
      this.fireworkCraftPending = false;
      this.fireworkSellPending = false;
      if (this.drinkingInvisibility) {
         this.setUsingMainHandItem(false);
         this.drinkingInvisibility = false;
      }

      this.invisibilityUseTimer.reset();
      this.actionTimer.reset();
      this.buyTimer.reset();
      this.redstoneConversionTimer.reset();
      this.tierWhiteCraftTimer.reset();
      this.woodConversionTimer.reset();
      this.emeraldSwordCraftTimer.reset();
      this.enchantedAppleGoldConversionTimer.reset();
      this.enchantedAppleCraftTimer.reset();
      this.goldNuggetConversionTimer.reset();
      this.experienceCraftTimer.reset();
      this.goldenAppleCraftTimer.reset();
      this.goldBlockConversionTimer.reset();
      this.diamondBlockConversionTimer.reset();
      this.fireworkCraftTimer.reset();
      this.fireworkActionTimer.reset();
      this.resetSellWorkflow();
      this.aimingAtCraftingTable = false;
      this.craftingTablePosition = null;
      this.afkTurnController.cancel();
      this.actionsSinceThoughtPause = 0;
      this.thoughtPauseActionThreshold = 0;
      this.thoughtPauseUntilMillis = 0L;
      this.emptyBalanceAttempts = 0;
      this.emptyBalanceAttemptLimit = 0;
      this.emptyBalanceCooldownUntilMillis = 0L;
   }

   private RecipeDisplayId findRecipeWithOutputCount(Item outputItem, int minOutputCount) {
      try {
         ClientRecipeBook recipeBook = mc.player.getRecipeBook();
         ContextMap displayContext = new ContextMap.Builder()
            .withParameter(SlotDisplayContext.REGISTRIES, mc.level.registryAccess())
            .create(SlotDisplayContext.CONTEXT);

         for (RecipeCollection collection : recipeBook.getCollections()) {
            for (RecipeDisplayEntry recipe : collection.getRecipes()) {
               for (ItemStack resultStack : recipe.resultItems(displayContext)) {
                  if (!resultStack.isEmpty()
                     && resultStack.getItem() == outputItem
                     && resultStack.getCount() >= minOutputCount) {
                     return recipe.id();
                  }
               }
            }
         }
      } catch (Throwable recipeLookupFailure) {
         recipeLookupFailure.printStackTrace();
      }

      return null;
   }

   private boolean tickDiamondBlockConversion(CraftingMenu menu) {
      if (!this.diamondBlockConversionTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.dbStep) {
         case CHECK:
            if (this.diamondConversionResultTaken && this.countInventoryItem(Items.DIAMOND) >= 1) {
               return true;
            } else {
               int diamondBlockCount = this.countAvailableCraftIngredient(menu, Items.DIAMOND_BLOCK);
               if (diamondBlockCount < 1) {
                  if (this.hasPendingCraftingItems(menu)) {
                     this.dbStep = ItemCrafter.DbStep.CLEAR;
                     this.diamondBlockConversionTimer.reset();
                     return false;
                  }

                  return true;
               }

               this.dbStep = ItemCrafter.DbStep.PLACE_RECIPE;
               this.diamondBlockConversionTimer.reset();
               return false;
            }
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeWithIngredient(Items.DIAMOND, Items.DIAMOND_BLOCK);
            if (recipe == null) {
               this.reportMissingRecipe(DIAMOND_BLOCK_RECIPE_DESCRIPTION);
               if (!this.fillIngredientSlots(menu, SINGLE_INPUT_SLOTS, Items.DIAMOND_BLOCK)) {
                  this.diamondBlockConversionTimer.reset();
                  return false;
               }

               this.dbStep = ItemCrafter.DbStep.TAKE_RESULT;
               this.diamondBlockConversionTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.dbStep = ItemCrafter.DbStep.TAKE_RESULT;
            this.diamondBlockConversionTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            ItemStack resultStack = menu.getSlot(0).getItem();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.diamondBlockConversionTimer.reset();
               return false;
            } else {
               if (resultStack.getItem() == Items.DIAMOND) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.diamondConversionResultTaken = true;
                  this.diamondBlockConversionTimer.reset();
                  return false;
               }

               this.dbStep = ItemCrafter.DbStep.CLEAR;
               this.diamondBlockConversionTimer.reset();
               return false;
            }
         case CLEAR:
            ItemStack clearCarriedStack = this.getCarriedStack();
            if (!clearCarriedStack.isEmpty()) {
               int clearEmptySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (clearEmptySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearEmptySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.diamondBlockConversionTimer.reset();
               return false;
            } else {
               for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
                  if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                     mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                     this.diamondBlockConversionTimer.reset();
                     return false;
                  }
               }

               this.dbStep = ItemCrafter.DbStep.CHECK;
               return true;
            }
         default:
            return false;
      }
   }

   private void aimAndOpenCraftingTable(BlockPos position) {
      if (mc.player != null && mc.gameMode != null) {
         if (!this.aimingAtCraftingTable) {
            Vec3 tableCenter = new Vec3(
               position.getX() + TABLE_AIM_CENTER_X, position.getY() + TABLE_AIM_CENTER_Y, position.getZ() + TABLE_AIM_CENTER_Z
            );
            Vec3 eyePosition = mc.player.getEyePosition(1.0F);
            double deltaX = tableCenter.x - eyePosition.x;
            double deltaY = tableCenter.y - eyePosition.y;
            double deltaZ = tableCenter.z - eyePosition.z;
            double horizontalDistance = Math.sqrt(
               deltaX * deltaX + deltaZ * deltaZ
            );
            float targetYaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - TABLE_YAW_OFFSET_DEGREES);
            float targetPitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
            this.craftAimStartYaw = mc.player.getYRot();
            this.craftAimStartPitch = mc.player.getXRot();
            float yawDifference = Mth.wrapDegrees(targetYaw - this.craftAimStartYaw);
            this.craftAimTargetYaw = this.craftAimStartYaw + yawDifference;
            this.craftAimTargetPitch = targetPitch;
            this.craftAimStartedMillis = System.currentTimeMillis();
            this.craftAimDurationMillis = getTimingConfig().craftAimDelayMillis();
            this.craftingTablePosition = position;
            this.aimingAtCraftingTable = true;
         } else {
            long elapsedMillis = System.currentTimeMillis() - this.craftAimStartedMillis;
            float durationMillis = this.craftAimDurationMillis <= 0L ? 1.0F : (float)this.craftAimDurationMillis;
            float progress = (float)elapsedMillis / durationMillis;
            if (progress > 1.0F) {
               progress = 1.0F;
            }

            float easedProgress = progress * progress * (AIM_SMOOTHSTEP_COEFFICIENT - 2.0F * progress);
            mc.player.setYRot(this.craftAimStartYaw + (this.craftAimTargetYaw - this.craftAimStartYaw) * easedProgress);
            mc.player.setXRot(this.craftAimStartPitch + (this.craftAimTargetPitch - this.craftAimStartPitch) * easedProgress);
            if (!(progress < 1.0F)) {
               this.aimingAtCraftingTable = false;
               BlockPos clickPosition = this.craftingTablePosition != null ? this.craftingTablePosition : position;
               Vec3 clickCenter = new Vec3(
                  clickPosition.getX() + TABLE_CLICK_CENTER_X, clickPosition.getY() + TABLE_CLICK_CENTER_Y, clickPosition.getZ() + TABLE_CLICK_CENTER_Z
               );
               BlockHitResult hitResult = new BlockHitResult(clickCenter, Direction.UP, clickPosition, false);
               mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hitResult);
               mc.player.swing(InteractionHand.MAIN_HAND);
            }
         }
      }
   }

   private void tickFireworkWorkflow() {
      if (phase == ItemCrafter.Phase.CheckInv) {
         boolean hasGunpowder = this.hasTargetGunpowderCount(mc.player);
         boolean hasSugarCane = this.hasTargetSugarCaneCount(mc.player);
         boolean hasPaper = this.hasTargetPaperCount(mc.player);
         boolean hasUnboostedFirework = false;
         boolean hasBoostedFirework = false;
         int inventoryIndex = 0;

         while (inventoryIndex < mc.player.getInventory().items.size()) {
            label159: {
               ItemStack stack = mc.player.getInventory().items.get(inventoryIndex);
               if (!stack.isEmpty() && stack.getItem() == Items.FIREWORK_ROCKET) {
                  int fireworkPower = getFireworkPower(stack);
                  if (fireworkPower != 4) {
                     hasUnboostedFirework = true;
                     if (inventoryIndex < 9) {
                        mc.player.getInventory().selected = inventoryIndex;
                     } else {
                        this.swapInventoryItemToSelectedHotbar(inventoryIndex);
                     }
                     break label159;
                  }

                  hasBoostedFirework = true;
               }

               inventoryIndex++;
               continue;
            }

            if (hasBoostedFirework && !hasUnboostedFirework) {
               phase = ItemCrafter.Phase.Sell;
               return;
            }

            if (hasGunpowder && (hasPaper || hasSugarCane)) {
               phase = ItemCrafter.Phase.Craft;
               this.fireworkCraftPending = true;
               return;
            }

            if (!hasGunpowder || !hasSugarCane || !hasPaper) {
               phase = ItemCrafter.Phase.BuyItems;
            }
            break;
         }
      }

      if (phase == ItemCrafter.Phase.BuyItems) {
         sg.AutomationTimingConfig timing = getTimingConfig();
         boolean gunpowderAvailable = this.hasTargetGunpowderCount(mc.player);
         boolean sugarCaneAvailable = this.hasTargetSugarCaneCount(mc.player);
         boolean paperAvailable = this.hasTargetPaperCount(mc.player);
         if (!gunpowderAvailable) {
            String gunpowderSearchText = timing.searchText(FIREWORK_GUNPOWDER_SEARCH_KEY, DEFAULT_FIREWORK_GUNPOWDER_SEARCH_TEXT);
            int gunpowderRemainingCount = timing.targetCount(FIREWORK_GUNPOWDER_TARGET_KEY, 60) - this.countInventoryItem(Items.GUNPOWDER);
            this.tickBuyPlan(
               new ItemCrafter.BuyPlan(
                  FIREWORK_GUNPOWDER_PLAN_KEY,
                  gunpowderSearchText,
                  gunpowderSearchText,
                  gunpowderStack -> gunpowderStack.getItem() == Items.GUNPOWDER,
                  this.getConfiguredUnitPriceLimit(FIREWORK_GUNPOWDER_PRICE_KEY, this.gunpowderStackPriceSetting, 64),
                  false,
                  gunpowderRemainingCount
               )
            );
            return;
         }

         if (mc.screen == null && (sugarCaneAvailable || paperAvailable)) {
            phase = ItemCrafter.Phase.Craft;
            return;
         }

         if (!sugarCaneAvailable) {
            String sugarCaneSearchText = timing.searchText(FIREWORK_CANE_SEARCH_KEY, DEFAULT_FIREWORK_CANE_SEARCH_TEXT);
            String sugarCaneTitle = timing.searchText(FIREWORK_CANE_TITLE_SEARCH_KEY, DEFAULT_FIREWORK_CANE_TITLE);
            int sugarCaneRemainingCount = timing.targetCount(FIREWORK_CANE_TARGET_KEY, 60) - this.countInventoryItem(Items.SUGAR_CANE);
            this.tickBuyPlan(
               new ItemCrafter.BuyPlan(
                  FIREWORK_CANE_PLAN_KEY,
                  sugarCaneSearchText,
                  sugarCaneTitle,
                  sugarCaneStack -> sugarCaneStack.getItem() == Items.SUGAR_CANE,
                  this.getConfiguredUnitPriceLimit(FIREWORK_CANE_PRICE_KEY, this.sugarCaneStackPriceSetting, 64),
                  false,
                  sugarCaneRemainingCount
               )
            );
            return;
         }

         if (mc.screen != null && this.actionTimer.hasElapsed(timing.closeWrongScreenDelayMillis(), false)) {
            mc.player.closeContainer();
         }
      }

      if (phase == ItemCrafter.Phase.Craft) {
         if (mc.screen instanceof CraftingScreen) {
            CraftingMenu craftMenu = ((CraftingScreen)mc.screen).getMenu();
            boolean craftComplete = this.tickFireworkCraft(craftMenu);
            if (craftComplete) {
               mc.player.closeContainer();
               this.craftStep = ItemCrafter.CraftStep.CHECK;
               phase = ItemCrafter.Phase.FireWorkBoost;
            }
         } else {
            this.craftStep = ItemCrafter.CraftStep.CHECK;
            if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
               this.openCraftingTable();
            }
         }
      } else {
         if (phase == ItemCrafter.Phase.FireWorkBoost) {
            if (!this.isHoldingUnboostedFirework() && this.actionTimer.hasElapsed(FIREWORK_HAND_SWAP_DELAY_MILLIS, true)) {
               int unboostedFireworkSlot = this.findUnboostedFireworkSlot(mc.player);
               if (unboostedFireworkSlot != -1) {
                  mc.gameMode
                     .handleInventoryMouseClick(
                        mc.player.containerMenu.containerId, unboostedFireworkSlot, mc.player.getInventory().selected, ClickType.SWAP, mc.player
                     );
               }
            }

            if (mc.player.getMainHandItem().getItem() == Items.FIREWORK_ROCKET && this.isHoldingUnboostedFirework() && this.actionTimer.hasElapsed(FIREWORK_BOOST_DELAY_MILLIS, true)) {
               this.sendSessionChatOrCommand(FIREWORK_BOOST_COMMAND);
            }

            if (this.areAllFireworksBoosted(mc.player)) {
               phase = ItemCrafter.Phase.Sell;
            }
         }

         if (phase == ItemCrafter.Phase.Sell) {
            long sellUnitPrice = this.getConfiguredSellUnitPrice(this.fireworkSellPriceSetting);
            boolean sellComplete = this.tickSellMatchingItems(
               boostedFireworkStack -> boostedFireworkStack.getItem() == Items.FIREWORK_ROCKET && getFireworkPower(boostedFireworkStack) == 4,
               sellUnitPrice,
               64,
               true
            );
            if (sellComplete && this.sgStep == ItemCrafter.SgStep.OPEN) {
               phase = ItemCrafter.Phase.CheckInv;
            }
         }

         if (phase == ItemCrafter.Phase.Perevist) {
            this.tickStorageRelist();
         }

         if (phase == ItemCrafter.Phase.OZhid) {
            this.tickStorageWait();
         }
      }
   }

   private boolean isPlank(Item item) {
      return item == Items.OAK_PLANKS
         || item == Items.SPRUCE_PLANKS
         || item == Items.BIRCH_PLANKS
         || item == Items.JUNGLE_PLANKS
         || item == Items.ACACIA_PLANKS
         || item == Items.DARK_OAK_PLANKS
         || item == Items.MANGROVE_PLANKS
         || item == Items.CHERRY_PLANKS;
   }

   private int toChestInventorySlot(ChestMenu menu, int inventoryIndex) {
      int chestSlotCount = menu.slots.size() - 36;
      if (chestSlotCount < 0) {
         return -1;
      } else {
         return inventoryIndex >= 9
            ? chestSlotCount + (inventoryIndex - 9)
            : chestSlotCount + 27 + inventoryIndex;
      }
   }

   private static sg.BotAccountConfig getCurrentAccountConfig() {
      try {
         String accountName = BotSessionManager.getInstance().getCurrentAccountName();
         return accountName == null ? null : sg.BotConfigStore.getInstance().find(accountName);
      } catch (Throwable accountLookupFailure) {
         return null;
      }
   }

   private void recordHumanizedAction() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (timing.humanizationEnabled()) {
         if (this.thoughtPauseActionThreshold <= 0) {
            this.thoughtPauseActionThreshold = timing.thoughtPauseEvery();
         }

         if (++this.actionsSinceThoughtPause >= this.thoughtPauseActionThreshold) {
            this.actionsSinceThoughtPause = 0;
            this.thoughtPauseActionThreshold = timing.thoughtPauseEvery();
            if (!(ThreadLocalRandom.current().nextDouble() >= timing.thoughtPauseChance())) {
               this.thoughtPauseUntilMillis = monotonicMillis() + timing.thoughtPauseMillis();
            }
         }
      }
   }

   private boolean isOrdinaryDynamite(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.TNT) {
         String displayName = stack.getHoverName().getString();
         return !displayName.contains(STAR_ITEM_NAME_TOKEN) && !displayName.toUpperCase().contains(TIER_WHITE_EXCLUSION_TOKEN);
      } else {
         return false;
      }
   }

   private boolean isCraftingAreaClear(CraftingMenu menu) {
      if (!this.getCarriedStack().isEmpty()) {
         return false;
      }

      for (int gridSlot = 1; gridSlot <= 9; gridSlot++) {
         if (!menu.getSlot(gridSlot).getItem().isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private void openCraftingTable() {
      if (this.useCraftCommandSetting.getValue()) {
         this.aimingAtCraftingTable = false;
         this.sendSessionChatOrCommand(CRAFT_COMMAND);
      } else {
         if (this.aimingAtCraftingTable && this.craftingTablePosition != null) {
            this.aimAndOpenCraftingTable(this.craftingTablePosition);
            return;
         }

         BlockPos position = this.findNearestCraftingTable(4);
         if (position != null) {
            if (mc.player.getMainHandItem().getItem() == Items.TNT) {
               mc.player.getInventory().selected = (mc.player.getInventory().selected + 1) % 9;
               return;
            }

            this.aimAndOpenCraftingTable(position);
         }
      }
   }

   public boolean hasFireworkAccessRank() {
      if (mc.level == null) {
         return false;
      }

      Scoreboard scoreboard = mc.level.getScoreboard();
      Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
      if (sidebar == null) {
         return false;
      }

      for (PlayerScoreEntry scoreEntry : scoreboard.listPlayerScores(sidebar)) {
         if (!scoreEntry.owner().startsWith(FIREWORK_RANK_HIDDEN_PREFIX)) {
            PlayerTeam team = scoreboard.getPlayersTeam(scoreEntry.owner());
            if (team != null) {
               String scoreText = PlayerTeam.formatNameForTeam(
                     team, Component.literal(scoreEntry.owner())
                  )
                  .getString();
               if (scoreText.contains(FIREWORK_RANK_LINE_TOKEN)) {
                  String rankName = scoreText.substring(scoreText.indexOf(FIREWORK_RANK_SUBSTRING_TOKEN) + 6)
                     .replaceAll(FIREWORK_RANK_TRAILING_PATTERN, "")
                     .trim();
                  if (!rankName.isEmpty()) {
                     return FIREWORK_ACCESS_RANKS.contains(rankName);
                  }
               }
            }
         }
      }

      return false;
   }

   private String getConfiguredSellCountText() {
      sg.BotAccountConfig account = getCurrentAccountConfig();
      return account != null && !account.craftSellCount.isEmpty() ? account.craftSellCount : this.appleSellCountSetting.getValue();
   }

   private void distributeExperienceNuggets(CraftingMenu menu) {
      int containerId = menu.containerId;
      mc.gameMode.handleInventoryMouseClick(containerId, -999, 0, ClickType.QUICK_CRAFT, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, 2, 1, ClickType.QUICK_CRAFT, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, 4, 1, ClickType.QUICK_CRAFT, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, 6, 1, ClickType.QUICK_CRAFT, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, 8, 1, ClickType.QUICK_CRAFT, mc.player);
      mc.gameMode.handleInventoryMouseClick(containerId, -999, 2, ClickType.QUICK_CRAFT, mc.player);
   }

   public static void synchronizeOwnerState() {
      if (Minecraft.getInstance().isSameThread()) {
         ItemCrafter module = INSTANCE.get();
         if (module != null) {
            Object ownerKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (ownerKey != activeOwner) {
               if (activeOwner != null) {
                  module.saveOwnerState(statesByOwner.computeIfAbsent(activeOwner, previousOwnerKey -> new ItemCrafter.State()));
               }

               module.loadOwnerState(statesByOwner.computeIfAbsent(ownerKey, nextOwnerKey -> new ItemCrafter.State()));
               activeOwner = ownerKey;
            }
         }
      }
   }

   private int countAllLogs() {
      int count = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty() && this.isLogOrWood(stack.getItem())) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private void recoverMissingFireworkHand() {
      if (mc.level != null) {
         Scoreboard scoreboard = mc.level.getScoreboard();

         for (Objective objective : scoreboard.getObjectives()) {
            String displayName = objective.getDisplayName().getString();
            if (displayName.contains(ANARCHY_OBJECTIVE_TOKEN)) {
               this.sendSessionChatOrCommand(RECOVERY_HUB_COMMAND);
               break;
            }

            ClientChat.send(MISSING_SCOREBOARD_MESSAGE);
         }
      }

      phase = ItemCrafter.Phase.CheckInv;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      synchronizeOwnerState();
      if (mc.player != null && mc.level != null) {
         this.tickPhaseTimeout();
         this.consumePendingSignals();
         this.afkTurnController.tick(!this.aimingAtCraftingTable);
         sg.IdleCameraMotion.forOwner(this.getName()).update(mc.screen != null && !this.aimingAtCraftingTable && !this.afkTurnController.isActive());
         this.updateBalanceFromSidebar();
         if (!this.tickAutoInvisibility()) {
            if (this.isCraftItemSelected(EXPERIENCE_WORKFLOW_MODE)) {
               this.tickExperienceWorkflow();
            } else if (this.isCraftItemSelected(GOLDEN_APPLE_WORKFLOW_MODE)) {
               this.tickGoldenAppleWorkflow();
            } else if (this.isCraftItemSelected(ENCHANTED_APPLE_WORKFLOW_MODE)) {
               this.tickEnchantedAppleWorkflow();
            } else if (this.isCraftItemSelected(SWORD_WORKFLOW_MODE)) {
               this.tickEmeraldSwordWorkflow();
            } else if (this.isCraftItemSelected(TIER_WHITE_WORKFLOW_MODE)) {
               this.tickTierWhiteWorkflow();
            } else {
               this.tickFireworkWorkflow();
            }
         }
      }
   }

   private int findSellConfirmSlot() {
      if (mc.player.containerMenu instanceof ChestMenu menu) {
         int chestSlotCount = menu.slots.size() - 36;
         if (chestSlotCount < 0) {
            chestSlotCount = 0;
         }

         boolean serverPackAccepted = sg.SessionResourcePackState.isAccepted();
         if (serverPackAccepted) {
            for (int packedSlotIndex = 0; packedSlotIndex < chestSlotCount; packedSlotIndex++) {
               ItemStack packedStack = menu.getSlot(packedSlotIndex).getItem();
               if (!packedStack.isEmpty() && packedStack.getItem() == Items.PAPER) {
                  String packedDisplayName = packedStack.getHoverName().getString();
                  if (packedDisplayName != null && packedDisplayName.contains(SERVER_PACK_SELL_CONFIRM_TEXT)) {
                     return packedSlotIndex;
                  }
               }
            }
         } else {
            for (int vanillaSlotIndex = 0; vanillaSlotIndex < chestSlotCount; vanillaSlotIndex++) {
               ItemStack vanillaStack = menu.getSlot(vanillaSlotIndex).getItem();
               if (!vanillaStack.isEmpty() && vanillaStack.getItem() == Items.LIME_DYE) {
                  String vanillaDisplayName = vanillaStack.getHoverName().getString();
                  if (vanillaDisplayName != null && vanillaDisplayName.contains(VANILLA_SELL_CONFIRM_TEXT)) {
                     return vanillaSlotIndex;
                  }
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public boolean areAllFireworksBoosted(Player player) {
      for (ItemStack stack : player.getInventory().items) {
         if (!stack.isEmpty() && stack.getItem() == Items.FIREWORK_ROCKET && getFireworkPower(stack) != 4) {
            return false;
         }
      }

      return true;
   }

   private boolean tickSellMatchingItems(Predicate<ItemStack> itemMatcher, long unitPrice, int sellCount, boolean allowRemainder) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      this.sellItemMatcher = itemMatcher;
      int totalCount = this.countMatchingInventoryItems(itemMatcher);
      switch (this.sgStep) {
         case OPEN:
            boolean fullSellCount;
            int sellStackCount;
            if (this.hasInventoryStackAtLeast(itemMatcher, sellCount)) {
               sellStackCount = sellCount;
               fullSellCount = true;
            } else {
               if (!allowRemainder || totalCount <= 0) {
                  return true;
               }

               sellStackCount = this.getLargestMatchingStackCount(itemMatcher);
               if (sellStackCount < 1) {
                  return true;
               }

               fullSellCount = false;
            }

            if (unitPrice <= 0L) {
               return true;
            } else {
               this.sellStackCount = sellStackCount;
               this.sellTotalPrice = this.roundSellPrice(unitPrice * sellStackCount, fullSellCount);
               if (this.soldNotificationPending) {
                  if (!this.sellTimer.hasElapsed(timing.soldNotificationDelayMillis(this.sellTimer), false)) {
                     return false;
                  }

                  this.soldNotificationPending = false;
               }

               if (this.isThoughtPauseActive()) {
                  return false;
               }

               if (this.actionTimer.hasElapsed(timing.openSellGuiDelayMillis(this.actionTimer), true)) {
                  this.sendSessionChatOrCommand("/ah sellgui " + this.sellTotalPrice);
                  this.sellTimer.reset();
                  this.sgStep = ItemCrafter.SgStep.WAIT_OPEN;
               }

               return false;
            }
         case WAIT_OPEN:
            if (this.sellTimer.hasElapsed(timing.sellOpenTimeoutMillis(), false)) {
               if (mc.screen != null) {
                  mc.player.closeContainer();
               }

               this.sgStep = ItemCrafter.SgStep.OPEN;
               return false;
            }

            if (this.isSellGuiOpen()) {
               this.sellTimer.reset();
               this.sgStep = ItemCrafter.SgStep.DELAY;
            }

            return false;
         case DELAY:
            if (!this.sellTimer.hasElapsed(timing.afterSellOpenDelayMillis(this.sellTimer), false)) {
               return false;
            } else if (!this.isSellGuiOpen()) {
               this.sgStep = ItemCrafter.SgStep.OPEN;
               return false;
            } else {
               if (this.countEmptyChestSlots() < 1) {
                  mc.player.closeContainer();
                  phase = ItemCrafter.Phase.Perevist;
                  this.sgStep = ItemCrafter.SgStep.OPEN;
                  return false;
               }

               this.sgStep = ItemCrafter.SgStep.PLACE;
               return false;
            }
         case PLACE:
            if (!this.sellTimer.hasElapsed(timing.sellPlaceDelayMillis(this.sellTimer), true)) {
               return false;
            } else if (!this.isSellGuiOpen()) {
               this.sgStep = ItemCrafter.SgStep.OPEN;
               return false;
            } else {
               if (this.placeSellStack(itemMatcher, this.sellStackCount)) {
                  this.splitClickTimer.reset();
                  this.sgStep = ItemCrafter.SgStep.SPLIT;
                  return false;
               }

               this.sgStep = ItemCrafter.SgStep.CONFIRM;
               this.sellTimer.reset();
               return false;
            }
         case SPLIT:
            if (!this.tickSellStackSplit()) {
               return false;
            }

            this.sgStep = ItemCrafter.SgStep.CONFIRM;
            this.sellTimer.reset();
            return false;
         case CONFIRM:
            if (!this.sellTimer.hasElapsed(timing.sellConfirmDelayMillis(this.sellTimer), true)) {
               return false;
            } else if (!this.isSellGuiOpen()) {
               this.sgStep = ItemCrafter.SgStep.OPEN;
               return false;
            } else {
               int confirmSlot = this.findSellConfirmSlot();
               if (confirmSlot == -1) {
                  ClientChat.send(MISSING_SELL_CONFIRM_MESSAGE);
                  mc.player.closeContainer();
                  this.sgStep = ItemCrafter.SgStep.OPEN;
                  return false;
               }

               mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, confirmSlot, 0, ClickType.PICKUP, mc.player);
               this.sgStep = ItemCrafter.SgStep.OPEN;
               this.recordHumanizedAction();
               return false;
            }
         default:
            return false;
      }
   }

   private boolean isSellGuiOpen() {
      if (!(mc.screen instanceof ContainerScreen)) {
         return false;
      }

      try {
         String screenTitle = mc.screen.getTitle().getString();
         return screenTitle != null && screenTitle.contains(SELL_GUI_TITLE);
      } catch (Throwable titleLookupFailure) {
         return false;
      }
   }

   private boolean isCraftingGridEmpty(CraftingMenu menu) {
      for (int gridSlot = 1; gridSlot <= 9; gridSlot++) {
         if (!menu.getSlot(gridSlot).getItem().isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private int getConfiguredSellCount() {
      int sellCount = this.parseDigitsOrZero(this.getConfiguredSellCountText());
      if (sellCount < 1) {
         sellCount = 1;
      }

      if (sellCount > 64) {
         sellCount = 64;
      }

      return sellCount;
   }

   public int findBoostedFireworkSlot(Player player) {
      AbstractContainerMenu menu = player.containerMenu;

      for (int slotIndex = menu.slots.size() - 1; slotIndex >= 0; slotIndex--) {
         ItemStack stack = menu.slots.get(slotIndex).getItem();
         if (!stack.isEmpty() && stack.getItem() == Items.FIREWORK_ROCKET && getFireworkPower(stack) == 4) {
            return slotIndex;
         }
      }

      return -1;
   }

   private double getGoldBlockUnitPriceLimit() {
      long configuredUnitPrice = getTimingConfig().unitPriceLimit(GOLD_BLOCK_UNIT_PRICE_KEY);
      return configuredUnitPrice > 0L ? configuredUnitPrice : this.getConfiguredUnitPriceLimit(GOLD_INGOT_FALLBACK_PRICE_KEY, this.goldStackPriceSetting, 64) * INGOTS_PER_GOLD_BLOCK;
   }

   @Override
   protected void onDisabled() {
      synchronizeOwnerState();
      super.onDisabled();
      if (this.drinkingInvisibility) {
         this.setUsingMainHandItem(false);
         this.drinkingInvisibility = false;
      }
   }

   private boolean shouldCraftPaper() {
      return this.countInventoryItem(Items.GUNPOWDER) < 1 ? false : this.countInventoryItem(Items.PAPER) < 1 && this.hasSugarCaneStackForPaper();
   }

   private Item selectMostAbundantWoodType(boolean planks) {
      Item bestItem = null;
      int bestCount = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (planks ? this.isPlank(item) : this.isLogOrWood(item)) {
               int count = this.countInventoryItem(item);
               if (count > bestCount) {
                  bestCount = count;
                  bestItem = item;
               }
            }
         }
      }

      return bestItem;
   }

   private boolean hasConfiguredTargetCount(Player player, Item item, String targetKey) {
      int targetCount = getTimingConfig().targetCount(targetKey, 60);
      int count = 0;

      for (ItemStack stack : player.getInventory().items) {
         if (!stack.isEmpty() && stack.getItem() == item) {
            count += stack.getCount();
            if (count >= targetCount) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean fillIngredientSlots(CraftingMenu menu, int[] inputSlots, Item item) {
      return this.fillIngredientSlots(menu, inputSlots, item, DEFAULT_MAX_INGREDIENT_COUNT);
   }

   private long roundSellPrice(long price, boolean fullStack) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (price <= 0L) {
         return 1L;
      }

      if (!timing.humanizationEnabled()) {
         return price;
      }

      long roundIncrement = timing.roundPriceToNearest();
      if (fullStack) {
         if (roundIncrement <= 0L) {
            return price;
         }

         long roundedFullPrice = Math.round((double)price / roundIncrement) * roundIncrement;
         return Math.max(roundIncrement, roundedFullPrice);
      } else {
         if (!timing.alwaysRoundRemainder()) {
            return price;
         }

         long remainderIncrement = timing.remainderRoundTo();
         if (remainderIncrement <= 0L) {
            remainderIncrement = roundIncrement > 0L ? roundIncrement : (price >= LARGE_REMAINDER_PRICE_THRESHOLD ? 1000 : 100);
         }

         long roundedRemainderPrice = price / remainderIncrement * remainderIncrement;
         return roundedRemainderPrice > 0L ? roundedRemainderPrice : price;
      }
   }

   private int findOrdinaryDynamiteIngredientSlot(CraftingMenu menu) {
      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container instanceof Inventory) {
            ItemStack stack = slot.getItem();
            if (this.isOrdinaryDynamite(stack)) {
               return slotIndex;
            }
         }
      }

      return -1;
   }

   private boolean tickAppleGoldBlockConversion(CraftingMenu menu) {
      if (!this.enchantedAppleGoldConversionTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      switch (this.chConvStep) {
         case CHECK:
            if (this.countInventoryItem(Items.APPLE) < 1) {
               return true;
            } else {
               int targetGoldBlockCount = this.getTargetAppleGoldBlockCount();
               int goldBlockCount = this.countInventoryItem(Items.GOLD_BLOCK);
               if (goldBlockCount >= targetGoldBlockCount) {
                  return true;
               } else {
                  if (this.countInventoryItem(Items.GOLD_INGOT) < 9) {
                     return true;
                  }

                  this.chConvStep = ItemCrafter.ChConvStep.PLACE_RECIPE;
                  this.enchantedAppleGoldConversionTimer.reset();
                  return false;
               }
            }
         case PLACE_RECIPE:
            RecipeDisplayId recipe = this.findRecipeForOutput(Items.GOLD_BLOCK);
            if (recipe == null) {
               this.reportMissingRecipe(GOLD_BLOCK_RECIPE_DESCRIPTION);
               if (!this.fillIngredientSlots(menu, FULL_GRID_INPUT_SLOTS, Items.GOLD_INGOT)) {
                  this.enchantedAppleGoldConversionTimer.reset();
                  return false;
               }

               this.chConvStep = ItemCrafter.ChConvStep.TAKE_RESULT;
               this.enchantedAppleGoldConversionTimer.reset();
               return false;
            }

            mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, true);
            this.chConvStep = ItemCrafter.ChConvStep.TAKE_RESULT;
            this.enchantedAppleGoldConversionTimer.reset();
            return false;
         case TAKE_RESULT:
            ItemStack carriedStack = this.getCarriedStack();
            if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.enchantedAppleGoldConversionTimer.reset();
               return false;
            } else {
               if (menu.getSlot(0).getItem().getItem() == Items.GOLD_BLOCK) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                  this.enchantedAppleGoldConversionTimer.reset();
                  return false;
               }

               this.chConvStep = ItemCrafter.ChConvStep.CLEAR;
               this.enchantedAppleGoldConversionTimer.reset();
               return false;
            }
         case CLEAR:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.enchantedAppleGoldConversionTimer.reset();
                  return false;
               }
            }

            if (this.countInventoryItem(Items.GOLD_BLOCK) >= this.getTargetAppleGoldBlockCount()) {
               this.chConvStep = ItemCrafter.ChConvStep.CHECK;
               return true;
            } else {
               if (this.countInventoryItem(Items.GOLD_INGOT) >= 9) {
                  this.chConvStep = ItemCrafter.ChConvStep.CHECK;
                  this.enchantedAppleGoldConversionTimer.reset();
                  return false;
               }

               this.chConvStep = ItemCrafter.ChConvStep.CHECK;
               return true;
            }
         default:
            return false;
      }
   }

   private boolean shouldSellCraftedItems() {
      if (!this.isCraftItemSelected(TIER_WHITE_SELL_MODE) && !this.isCraftItemSelected(TIER_BLACK_SELL_MODE)) {
         return true;
      }

      sg.BotAccountConfig account = getCurrentAccountConfig();
      return account == null ? this.sellTierItemsSetting.getValue() : account.craftSell;
   }

   private void swapInventoryItemToSelectedHotbar(int inventoryIndex) {
      if (!(mc.player.containerMenu instanceof InventoryMenu)) {
         mc.player.closeContainer();
      } else {
         int selectedHotbarIndex = mc.player.getInventory().selected;
         int menuSlot = this.toInventoryMenuSlot(inventoryIndex);
         if (menuSlot != -1) {
            mc.gameMode
               .handleInventoryMouseClick(
                  mc.player.containerMenu.containerId, menuSlot, selectedHotbarIndex, ClickType.SWAP, mc.player
               );
            mc.player.closeContainer();
         }
      }
   }

   private void tickTierWhiteWorkflow() {
      switch (phase) {
         case CheckInv:
            int tierWhiteCount = this.countTierWhiteDynamite();
            int dynamiteCount = this.countOrdinaryDynamite();
            int redstoneBlockCount = this.countInventoryItem(Items.REDSTONE_BLOCK);
            int redstoneDustCount = this.countInventoryItem(Items.REDSTONE);
            if (tierWhiteCount >= 1 && this.shouldSellCraftedItems()) {
               phase = ItemCrafter.Phase.Sell;
               return;
            }

            if (dynamiteCount >= 8 && redstoneBlockCount >= 1) {
               phase = ItemCrafter.Phase.Craft;
               return;
            }

            if (dynamiteCount >= 8 && redstoneBlockCount < 1 && redstoneDustCount >= 9) {
               this.twConvert = ItemCrafter.TwConvert.DUST_TO_BLOCK;
               phase = ItemCrafter.Phase.ConvertGold;
               return;
            }

            if (dynamiteCount < 8) {
               this.twBuy = ItemCrafter.TwBuy.DYNAMITE;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            if (redstoneBlockCount < 1 && redstoneDustCount < 9) {
               this.twBuy = ItemCrafter.TwBuy.REDSTONE;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            phase = ItemCrafter.Phase.CheckInv;
            break;
         case BuyItems:
            this.buyTierWhiteIngredients();
            break;
         case Craft:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.twStep = ItemCrafter.TwStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu craftMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickTierWhiteCraft(craftMenu)) {
               mc.player.closeContainer();
               this.twStep = ItemCrafter.TwStep.CHECK;
               phase = this.shouldSellCraftedItems() ? ItemCrafter.Phase.Sell : ItemCrafter.Phase.CheckInv;
            }
            break;
         case ConvertGold:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.twConvStep = ItemCrafter.TwConvStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu convertMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickRedstoneBlockConversion(convertMenu)) {
               this.twConvStep = ItemCrafter.TwConvStep.CHECK;
               if (this.countOrdinaryDynamite() >= 8 && this.countInventoryItem(Items.REDSTONE_BLOCK) >= 1 && this.isCraftingAreaClear(convertMenu)) {
                  this.twStep = ItemCrafter.TwStep.CHECK;
                  phase = ItemCrafter.Phase.Craft;
               } else {
                  mc.player.closeContainer();
                  phase = ItemCrafter.Phase.CheckInv;
               }
            }
            break;
         case FireWorkBoost:
         default:
            phase = ItemCrafter.Phase.CheckInv;
            break;
         case Sell:
            long sellUnitPrice = this.getConfiguredSellUnitPrice(this.tierWhiteSellPriceSetting);
            boolean sellComplete = this.tickSellMatchingItems(this::isTierWhiteDynamite, sellUnitPrice, 64, true);
            if (sellComplete && this.sgStep == ItemCrafter.SgStep.OPEN) {
               phase = ItemCrafter.Phase.CheckInv;
            }
            break;
         case Perevist:
            this.tickStorageRelist();
            break;
         case OZhid:
            this.tickStorageWait();
      }
   }

   private boolean hasNextAuctionPage() {
      if (mc.screen == null) {
         return false;
      }

      String screenTitle = mc.screen.getTitle().getString();
      Matcher pageMatcher = Pattern.compile(AUCTION_PAGE_NUMBER_PATTERN).matcher(screenTitle);
      if (!pageMatcher.find()) {
         return false;
      }

      try {
         int currentPage = Integer.parseInt(pageMatcher.group(1));
         int pageCount = Integer.parseInt(pageMatcher.group(2));
         return currentPage < pageCount;
      } catch (NumberFormatException parseFailure) {
         return false;
      }
   }

   private String chooseHumanizedSearchText(String searchKey, String fallbackText) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (timing.humanizationEnabled() && fallbackText != null && !fallbackText.isEmpty()) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         String searchText = fallbackText;
         if (searchKey != null) {
            List<String> variants = timing.searchVariants(searchKey);
            if (!variants.isEmpty() && random.nextDouble() < timing.searchVariantChance()) {
               searchText = variants.get(random.nextInt(variants.size()));
            }
         }

         if (random.nextDouble() < timing.typoChance()) {
            searchText = transposeSearchTextLetters(searchText);
         }

         return searchText;
      } else {
         return fallbackText;
      }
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

   private void tickEmeraldSwordWorkflow() {
      switch (phase) {
         case CheckInv:
            int swordCount = this.countInventoryItem(Items.DIAMOND_SWORD);
            int emeraldCount = this.countInventoryItem(Items.EMERALD);
            int stickCount = this.countInventoryItem(Items.STICK);
            int selectedPlankCount = this.countSelectedWoodType(true);
            int logCount = this.countAllLogs();
            if (swordCount >= 1) {
               phase = ItemCrafter.Phase.Sell;
               return;
            }

            if (emeraldCount >= 2 && stickCount >= 1) {
               phase = ItemCrafter.Phase.Craft;
               this.emeraldSwordBatchCount = 0;
               return;
            }

            if (stickCount < 1 && selectedPlankCount >= 2) {
               this.esConvert = ItemCrafter.EsConvert.PLANKS_TO_STICKS;
               phase = ItemCrafter.Phase.ConvertGold;
               return;
            }

            if (selectedPlankCount < 2 && logCount >= 1) {
               this.esConvert = ItemCrafter.EsConvert.LOGS_TO_PLANKS;
               phase = ItemCrafter.Phase.ConvertGold;
               return;
            }

            if (stickCount < 1 && selectedPlankCount < 2 && logCount < 1) {
               this.esBuy = ItemCrafter.EsBuy.WOOD;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            if (emeraldCount < 2) {
               this.esBuy = ItemCrafter.EsBuy.EMERALD;
               phase = ItemCrafter.Phase.BuyItems;
               return;
            }

            phase = ItemCrafter.Phase.CheckInv;
            break;
         case BuyItems:
            if (this.esBuy == ItemCrafter.EsBuy.EMERALD) {
               this.buyEmeraldsFromShop();
            } else {
               this.buySwordWood();
            }
            break;
         case Craft:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.esStep = ItemCrafter.EsStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu craftMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickEmeraldSwordCraft(craftMenu)) {
               mc.player.closeContainer();
               this.esStep = ItemCrafter.EsStep.CHECK;
               phase = ItemCrafter.Phase.Sell;
            }
            break;
         case ConvertGold:
            if (!(mc.screen instanceof CraftingScreen)) {
               this.esConvStep = ItemCrafter.EsConvStep.CHECK;
               if (this.aimingAtCraftingTable || this.actionTimer.hasElapsed(getTimingConfig().openCraftingTableDelayMillis(), true)) {
                  this.openCraftingTable();
               }

               return;
            }

            CraftingMenu convertMenu = ((CraftingScreen)mc.screen).getMenu();
            if (this.tickWoodConversion(convertMenu)) {
               this.esConvStep = ItemCrafter.EsConvStep.CHECK;
               if (!this.isCraftingAreaClear(convertMenu)) {
                  return;
               }

               if (this.countInventoryItem(Items.EMERALD) >= 2 && this.countInventoryItem(Items.STICK) >= 1) {
                  this.esStep = ItemCrafter.EsStep.CHECK;
                  this.emeraldSwordBatchCount = 0;
                  phase = ItemCrafter.Phase.Craft;
               } else if (this.countInventoryItem(Items.STICK) < 1 && this.countSelectedWoodType(true) >= 2) {
                  this.esConvert = ItemCrafter.EsConvert.PLANKS_TO_STICKS;
                  phase = ItemCrafter.Phase.ConvertGold;
               } else if (this.countSelectedWoodType(true) < 2 && this.countAllLogs() >= 1) {
                  this.esConvert = ItemCrafter.EsConvert.LOGS_TO_PLANKS;
                  phase = ItemCrafter.Phase.ConvertGold;
               } else {
                  mc.player.closeContainer();
                  phase = ItemCrafter.Phase.CheckInv;
               }
            }
            break;
         case FireWorkBoost:
         default:
            phase = ItemCrafter.Phase.CheckInv;
            break;
         case Sell:
            long sellUnitPrice = this.getConfiguredSellUnitPrice(this.emeraldSwordSellPriceSetting);
            boolean sellComplete = this.tickSellItem(Items.DIAMOND_SWORD, sellUnitPrice, 64, true);
            if (sellComplete && this.sgStep == ItemCrafter.SgStep.OPEN) {
               phase = ItemCrafter.Phase.CheckInv;
            }
            break;
         case Perevist:
            this.tickStorageRelist();
            break;
         case OZhid:
            this.tickStorageWait();
      }
   }

   private boolean fillIngredientSlot(CraftingMenu menu, int inputSlot, Item item, int targetCount) {
      ItemStack gridStack = menu.getSlot(inputSlot).getItem();
      if (!gridStack.isEmpty() && gridStack.getItem() != item) {
         return true;
      }

      int gridCount = gridStack.isEmpty() ? 0 : gridStack.getCount();
      ItemStack carriedStack = this.getCarriedStack();
      if (gridCount >= targetCount) {
         if (!carriedStack.isEmpty() && carriedStack.getItem() == item) {
            this.returnCarriedStack(menu, carriedStack);
            return false;
         } else {
            return true;
         }
      } else {
         if (!carriedStack.isEmpty() && carriedStack.getItem() == item) {
            mc.gameMode.handleInventoryMouseClick(menu.containerId, inputSlot, 1, ClickType.PICKUP, mc.player);
            return false;
         }

         if (!carriedStack.isEmpty()) {
            this.returnCarriedStack(menu, carriedStack);
            return false;
         }

         int inventorySlot = this.findLargestInventoryIngredientSlot(menu, item);
         if (inventorySlot == -1) {
            return true;
         }

         mc.gameMode.handleInventoryMouseClick(menu.containerId, inventorySlot, 0, ClickType.PICKUP, mc.player);
         return false;
      }
   }

   private void confirmSuspiciousPrice(sg.AutomationTimingConfig timing) {
      if (mc.screen instanceof ContainerScreen && mc.screen.getTitle().getString().contains(SUSPICIOUS_PRICE_CONFIRM_TITLE)) {
         AbstractContainerMenu menu = mc.player.containerMenu;
         if (menu != null && !menu.slots.isEmpty()) {
            if (menu.containerId != this.suspiciousPriceContainerId) {
               long confirmDelayMillis = timing.suspiciousPriceDelayMillis(this.suspiciousPriceTimer);
               if (confirmDelayMillis <= 0L || this.suspiciousPriceTimer.hasElapsed(confirmDelayMillis, false)) {
                  if (menu.getSlot(0).getItem().getItem() == Items.LIME_STAINED_GLASS_PANE) {
                     mc.gameMode.handleInventoryMouseClick(menu.containerId, 1, 0, ClickType.PICKUP, mc.player);
                     this.suspiciousPriceContainerId = menu.containerId;
                  }
               }
            }
         }
      } else {
         this.suspiciousPriceContainerId = -1;
         this.suspiciousPriceTimer.reset();
      }
   }

   private boolean tickFireworkCraft(CraftingMenu menu) {
      if (!this.fireworkCraftTimer.hasElapsed(getTimingConfig().craftStepDelayMillis(), false)) {
         return false;
      }

      ItemStack carriedStack = this.getCarriedStack();
      switch (this.craftStep) {
         case CHECK:
            if (!this.isCraftingGridEmpty(menu)) {
               this.craftStep = ItemCrafter.CraftStep.CLEAR_GRID;
               return false;
            } else if (!carriedStack.isEmpty()) {
               int emptyInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (emptyInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, emptyInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.fireworkCraftTimer.reset();
               return false;
            } else if (this.shouldCraftPaper()) {
               this.craftingPaper = true;
               this.craftStep = ItemCrafter.CraftStep.TAKE_INGREDIENT;
               this.fireworkIngredient = Items.SUGAR_CANE;
               this.fireworkCraftTimer.reset();
               return false;
            } else {
               if (this.hasFireworkIngredients()) {
                  this.craftingPaper = false;
                  this.craftStep = ItemCrafter.CraftStep.TAKE_INGREDIENT;
                  this.fireworkIngredient = Items.PAPER;
                  this.fireworkIngredientSlot = 1;
                  this.fireworkCraftTimer.reset();
                  return false;
               }

               return true;
            }
         case TAKE_INGREDIENT:
            int ingredientInventorySlot;
            if (this.craftingPaper) {
               ingredientInventorySlot = this.findLargestSugarCaneIngredientSlot(menu);
            } else {
               ingredientInventorySlot = this.findFirstInventoryIngredientSlot(menu, this.fireworkIngredient);
            }

            if (ingredientInventorySlot == -1) {
               this.craftStep = ItemCrafter.CraftStep.CHECK;
               this.fireworkCraftTimer.reset();
               return false;
            }

            mc.gameMode.handleInventoryMouseClick(menu.containerId, ingredientInventorySlot, 0, ClickType.PICKUP, mc.player);
            this.craftStep = this.craftingPaper ? ItemCrafter.CraftStep.DRAG_PAPER : ItemCrafter.CraftStep.PLACE_INGREDIENT;
            this.fireworkCraftTimer.reset();
            return false;
         case PLACE_INGREDIENT:
            if (!carriedStack.isEmpty()) {
               if (carriedStack.getItem() != this.fireworkIngredient) {
                  this.returnCarriedStack(menu, carriedStack);
                  this.fireworkCraftTimer.reset();
                  return false;
               }

               mc.gameMode.handleInventoryMouseClick(menu.containerId, this.fireworkIngredientSlot, 0, ClickType.PICKUP, mc.player);
               this.fireworkCraftTimer.reset();
               return false;
            } else if (this.fireworkIngredient == Items.PAPER && this.hasCraftingGridItem(menu, Items.PAPER)) {
               this.fireworkIngredient = Items.GUNPOWDER;
               this.fireworkIngredientSlot = 2;
               this.craftStep = ItemCrafter.CraftStep.TAKE_INGREDIENT;
               this.fireworkCraftTimer.reset();
               return false;
            } else {
               if (this.fireworkIngredient == Items.GUNPOWDER && this.hasCraftingGridItem(menu, Items.GUNPOWDER)) {
                  this.craftStep = ItemCrafter.CraftStep.TAKE_RESULT;
                  this.fireworkCraftTimer.reset();
                  return false;
               }

               return false;
            }
         case DRAG_PAPER:
            if (!carriedStack.isEmpty() && carriedStack.getItem() == Items.SUGAR_CANE) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, -999, 0, ClickType.QUICK_CRAFT, mc.player);
               mc.gameMode.handleInventoryMouseClick(menu.containerId, 1, 1, ClickType.QUICK_CRAFT, mc.player);
               mc.gameMode.handleInventoryMouseClick(menu.containerId, 2, 1, ClickType.QUICK_CRAFT, mc.player);
               mc.gameMode.handleInventoryMouseClick(menu.containerId, 3, 1, ClickType.QUICK_CRAFT, mc.player);
               mc.gameMode.handleInventoryMouseClick(menu.containerId, -999, 2, ClickType.QUICK_CRAFT, mc.player);
               this.craftStep = ItemCrafter.CraftStep.RETURN_CURSOR;
               this.fireworkCraftTimer.reset();
               return false;
            }

            this.craftStep = ItemCrafter.CraftStep.TAKE_RESULT;
            this.fireworkCraftTimer.reset();
            return false;
         case TAKE_RESULT:
            Item resultItem = this.craftingPaper ? Items.PAPER : Items.FIREWORK_ROCKET;
            if (menu.getSlot(0).getItem().getItem() == resultItem) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
               this.fireworkCraftTimer.reset();
               return false;
            }

            this.craftStep = ItemCrafter.CraftStep.CLEAR_GRID;
            this.fireworkCraftTimer.reset();
            return false;
         case RETURN_CURSOR:
            if (!carriedStack.isEmpty()) {
               int returnInventorySlot = this.findEmptyInventoryMenuSlot((AbstractContainerMenu)menu);
               if (returnInventorySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, returnInventorySlot, 0, ClickType.PICKUP, mc.player);
               }

               this.fireworkCraftTimer.reset();
               return false;
            }

            this.craftStep = ItemCrafter.CraftStep.TAKE_RESULT;
            this.fireworkCraftTimer.reset();
            return false;
         case CLEAR_GRID:
            for (int clearGridSlot = 1; clearGridSlot <= 9; clearGridSlot++) {
               if (!menu.getSlot(clearGridSlot).getItem().isEmpty()) {
                  mc.gameMode.handleInventoryMouseClick(menu.containerId, clearGridSlot, 0, ClickType.QUICK_MOVE, mc.player);
                  this.fireworkCraftTimer.reset();
                  return false;
               }
            }

            this.craftStep = ItemCrafter.CraftStep.CHECK;
            this.fireworkCraftTimer.reset();
            return false;
         default:
            return false;
      }
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLISECOND;
   }

   private boolean isTierWhiteDynamite(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() == Items.TNT
         ? stack.getHoverName().getString().toUpperCase().contains(TIER_WHITE_ITEM_NAME_TOKEN)
         : false;
   }

   private int countMatchingInventoryItems(Predicate<ItemStack> itemMatcher) {
      int count = 0;

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty() && itemMatcher.test(stack)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private double getConfiguredUnitPriceLimit(String itemKey, TextSetting priceSetting, int stackSize) {
      long configuredUnitPrice = getTimingConfig().unitPriceLimit(itemKey);
      return configuredUnitPrice > 0L ? configuredUnitPrice : (double)this.parseDigitsOrZero(priceSetting.getValue()) / stackSize;
   }

   private int countCraftingGridItem(CraftingMenu menu, Item item) {
      int count = 0;

      for (int gridSlot = 1; gridSlot <= 9; gridSlot++) {
         ItemStack stack = menu.getSlot(gridSlot).getItem();
         if (!stack.isEmpty() && stack.getItem() == item) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private static final class BuyPlan {
      final String searchKey;
      final String searchText;
      final String expectedTitle;
      final Predicate<ItemStack> itemMatcher;
      final double maxUnitPrice;
      final boolean complete;
      final int remainingCount;

      BuyPlan(
         String searchKey,
         String searchText,
         String expectedTitle,
         Predicate<ItemStack> itemMatcher,
         double maxUnitPrice,
         boolean complete,
         int remainingCount
      ) {
         this.searchKey = searchKey;
         this.searchText = searchText;
         this.expectedTitle = expectedTitle;
         this.itemMatcher = itemMatcher;
         this.maxUnitPrice = maxUnitPrice;
         this.complete = complete;
         this.remainingCount = Math.max(0, remainingCount);
      }
   }

   private enum ChBuy {
      GOLD_INGOT,
      APPLE,
      GOLD_BLOCK;
   }

   private enum ChConvStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum ChStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum ConvStep {
      CHECK,
      PLACE_RECIPE,
      HAND_TAKE,
      HAND_PUT,
      TAKE_RESULT,
      CLEAR;
   }

   private enum CraftStep {
      CHECK,
      TAKE_INGREDIENT,
      PLACE_INGREDIENT,
      DRAG_PAPER,
      TAKE_RESULT,
      RETURN_CURSOR,
      CLEAR_GRID;
   }

   private enum DbStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum EsBuy {
      WOOD,
      EMERALD;
   }

   private enum EsConvStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum EsConvert {
      LOGS_TO_PLANKS,
      PLANKS_TO_STICKS;
   }

   private enum EsShopStep {
      OPEN,
      SELECT_SHOP,
      BUY_EMERALD,
      DONE;
   }

   private enum EsStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum ExpBuy {
      DIAMOND,
      GOLD_INGOT,
      GOLD_BLOCK;
   }

   private enum ExpConvert {
      BLOCK_TO_INGOT,
      INGOT_TO_NUGGET,
      DIAMOND_BLOCK_TO_DIAMOND;
   }

   private enum ExpStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum GaBuy {
      GOLD_INGOT,
      APPLE,
      GOLD_BLOCK;
   }

   private enum GaStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum GbStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   public enum Phase {
      CheckInv,
      BuyItems,
      Craft,
      ConvertGold,
      FireWorkBoost,
      Sell,
      Perevist,
      OZhid;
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
      volatile boolean itemSold;
      volatile boolean storageFull;
      volatile boolean fireworkMissingFromHand;
      volatile boolean afkRejected;
   }

   private static final class State {
      Stopwatch actionTimer = new Stopwatch();
      Stopwatch buyTimer = new Stopwatch();
      int auctionContainerId = -1;
      Stopwatch auctionPageTimer = new Stopwatch();
      int suspiciousPriceContainerId = -1;
      Stopwatch suspiciousPriceTimer = new Stopwatch();
      boolean soldNotificationPending = false;
      ItemCrafter.Phase phase = ItemCrafter.Phase.CheckInv;
      ItemCrafter.Phase watchedPhase = null;
      long watchedPhaseStartedMillis = 0L;
      ItemCrafter.GbStep gbStep = ItemCrafter.GbStep.CHECK;
      Stopwatch goldBlockConversionTimer = new Stopwatch();
      ItemCrafter.TwBuy twBuy = ItemCrafter.TwBuy.DYNAMITE;
      ItemCrafter.TwConvert twConvert = ItemCrafter.TwConvert.DUST_TO_BLOCK;
      ItemCrafter.TwConvStep twConvStep = ItemCrafter.TwConvStep.CHECK;
      Stopwatch redstoneConversionTimer = new Stopwatch();
      ItemCrafter.TwStep twStep = ItemCrafter.TwStep.CHECK;
      Stopwatch tierWhiteCraftTimer = new Stopwatch();
      ItemCrafter.EsBuy esBuy = ItemCrafter.EsBuy.WOOD;
      ItemCrafter.EsShopStep esShopStep = ItemCrafter.EsShopStep.OPEN;
      ItemCrafter.EsConvert esConvert = ItemCrafter.EsConvert.LOGS_TO_PLANKS;
      ItemCrafter.EsConvStep esConvStep = ItemCrafter.EsConvStep.CHECK;
      Stopwatch woodConversionTimer = new Stopwatch();
      ItemCrafter.EsStep esStep = ItemCrafter.EsStep.CHECK;
      Stopwatch emeraldSwordCraftTimer = new Stopwatch();
      int emeraldSwordBatchCount = 0;
      ItemCrafter.ChBuy chBuy = ItemCrafter.ChBuy.GOLD_INGOT;
      ItemCrafter.ChConvStep chConvStep = ItemCrafter.ChConvStep.CHECK;
      Stopwatch enchantedAppleGoldConversionTimer = new Stopwatch();
      ItemCrafter.ChStep enchantedAppleCraftStep = ItemCrafter.ChStep.CHECK;
      Stopwatch enchantedAppleCraftTimer = new Stopwatch();
      int auctionPagesFlipped = 0;
      Stopwatch auctionRefreshTimer = new Stopwatch();
      int experienceMergeStep = 0;
      boolean aimingAtCraftingTable = false;
      long craftAimStartedMillis = 0L;
      long craftAimDurationMillis = 0L;
      float craftAimStartYaw;
      float craftAimStartPitch;
      float craftAimTargetYaw;
      float craftAimTargetPitch;
      Stopwatch missingRecipeTimer = new Stopwatch();
      BlockPos craftingTablePosition = null;
      ItemCrafter.ExpBuy expBuy = ItemCrafter.ExpBuy.DIAMOND;
      ItemCrafter.ExpConvert expConvert = ItemCrafter.ExpConvert.INGOT_TO_NUGGET;
      ItemCrafter.ConvStep convStep = ItemCrafter.ConvStep.CHECK;
      Stopwatch goldNuggetConversionTimer = new Stopwatch();
      ItemCrafter.DbStep dbStep = ItemCrafter.DbStep.CHECK;
      boolean diamondConversionResultTaken = false;
      Stopwatch diamondBlockConversionTimer = new Stopwatch();
      boolean goldConversionResultTaken = false;
      ItemCrafter.ExpStep expStep = ItemCrafter.ExpStep.CHECK;
      Stopwatch experienceCraftTimer = new Stopwatch();
      int experienceCraftProgress = 0;
      int experienceGoldProgress = 0;
      int experienceDiamondProgress = 0;
      ItemCrafter.GaBuy gaBuy = ItemCrafter.GaBuy.GOLD_INGOT;
      ItemCrafter.GaStep gaStep = ItemCrafter.GaStep.CHECK;
      Stopwatch goldenAppleCraftTimer = new Stopwatch();
      ItemCrafter.SgStep sgStep = ItemCrafter.SgStep.OPEN;
      Stopwatch sellTimer = new Stopwatch();
      long sellTotalPrice = 0L;
      int sellStackCount = 64;
      boolean sellResultPending = false;
      Predicate<ItemStack> sellItemMatcher = null;
      boolean fireworkCraftPending = false;
      int currentBalance = 0;
      boolean balanceKnown = false;
      boolean fireworkSellPending = false;
      Stopwatch fireworkActionTimer = new Stopwatch();
      boolean drinkingInvisibility = false;
      Stopwatch invisibilityUseTimer = new Stopwatch();
      ItemCrafter.CraftStep craftStep = ItemCrafter.CraftStep.CHECK;
      Item fireworkIngredient = null;
      int fireworkIngredientSlot = -1;
      boolean craftingPaper = false;
      Stopwatch fireworkCraftTimer = new Stopwatch();
      int actionsSinceThoughtPause = 0;
      int thoughtPauseActionThreshold = 0;
      long thoughtPauseUntilMillis = 0L;
      int emptyBalanceAttempts = 0;
      int emptyBalanceAttemptLimit = 0;
      long emptyBalanceCooldownUntilMillis = 0L;
      int splitRemainingCount = 0;
      int splitContainerId = -1;
      int splitSourceSlot = -1;
      int splitTargetSlot = -1;
      Stopwatch splitClickTimer = new Stopwatch();
      sg.AfkTurnController afkTurnController = new sg.AfkTurnController();
   }

   private enum TwBuy {
      DYNAMITE,
      REDSTONE;
   }

   private enum TwConvStep {
      CHECK,
      PLACE_RECIPE,
      TAKE_RESULT,
      CLEAR;
   }

   private enum TwConvert {
      DUST_TO_BLOCK;
   }

   private enum TwStep {
      CHECK,
      PLACE_DYNAMITE,
      PLACE_REDSTONE,
      TAKE_RESULT,
      CLEAR;
   }
}
