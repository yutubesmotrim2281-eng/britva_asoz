package britva.client.module.impl.player;

import britva.client.BritvaClient;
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
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.IdleCameraMotion;
import sg.FunTimeModuleGuard;
import britva.client.module.impl.player.AutoSellWorkflow;
import sg.RandomizedInventoryClicks;
import sg.AutomationTimingConfig;
import sg.AutoBuyConfig;
import sg.AutoTradeQuizGate;
import sg.AuctionPurchaseRules;
import sg.AfkTurnController;
import sg.SessionResourcePackState;
import sg.AutoSellItemClassifier;

public class AutoSell extends Module {
   public static sg.LazyValue<AutoSell> instance = sg.LazyValue.of(() -> Module.getModule(AutoSell.class));
   public ModeSetting sellMode;
   ModeSetting adjustmentMode;
   TextSetting percentageAdjustment;
   TextSetting amountAdjustment;
   public BooleanSetting unpackShulkers;
   Stopwatch saleChatGuardTimer;
   public static long rotationDurationMillis;
   private static final Map<Object, AutoSell.State> sessionStates = new WeakHashMap<>();
   private static Object activeSession;
   public static long rotationStartedAtMillis;
   public static float rotationStartYaw;
   public static float rotationStartPitch;
   public static float rotationTargetYaw;
   public static float rotationTargetPitch;
   public static final Random random = new Random();
   public static final String[] armorNamePrefixes = new String[]{AutoSell.HELMET_NAME_PREFIX, AutoSell.CHESTPLATE_NAME_PREFIX, AutoSell.LEGGINGS_NAME_PREFIX, AutoSell.BOOTS_NAME_PREFIX};
   public static boolean armorSearchSent = false;
   public static int armorPagesScanned = 0;
   public static final int шп = 5;
   public static Map<String, List<Long>> armorUnitPriceSamples = new HashMap<>();
   public static List<Integer> listedGuiSlots = new ArrayList<>();
   public static int listingItemCount = 1;
   public static final String NETHERITE_SWORD_NAME = "Незеритовый меч";
   public static boolean swordSearchSent = false;
   public static int swordPagesScanned = 0;
   public static final int шб = 5;
   public static boolean swordScanComplete = false;
   public static List<Long> swordUnitPriceSamples = new ArrayList<>();
   public static int shulkerInventorySlot = -1;
   public static Stopwatch shulkerOpenTimer = new Stopwatch();
   public static sg.AfkTurnController afkTurnController = new sg.AfkTurnController();
   public static int remainingSplitClicks = 0;
   public static int splitContainerId = -1;
   public static int splitSourceSlot = -1;
   public static int splitDestinationSlot = -1;
   public static Stopwatch splitClickTimer = new Stopwatch();
   public static AutoSell.GuiPlace guiPlacement = new AutoSell.GuiPlace();
   public static int repriceAttempts = 0;
   public static long previousLowestUnitPrice = AutoSell.INITIAL_PREVIOUS_LOWEST_PRICE;
   public static int freshPriceStep = 0;
   public static final Minecraft minecraft = Minecraft.getInstance();
   public static AutoSell.Stage currentStage = AutoSell.Stage.FIND_ITEM;
   public static long actionStartedAtMillis = 0L;
   public static long ЙЕ = 0L;
   public static ItemStack currentTargetStack = ItemStack.EMPTY;
   public static long targetUnitPrice = 0L;
   public static String targetItemKey = null;
   public static boolean targetRequiresPagination = false;
   public static AutoSell.Stage delayJitterStage = null;
   public static long stageDelayOffsetMillis = 0L;
   public static AutoSell.Stage timeoutJitterStage = null;
   public static long stageTimeoutOffsetMillis = 0L;
   public static Stopwatch auctionTakeTimer = new Stopwatch();
   public static final Map<String, Long> sellPriceCache = new HashMap<>();
   private static final long ЙИ = 600000L;
   private static long priceCacheClearedAtMillis;
   public static Set<String> skippedItemKeys = new HashSet<>();
   public static Map<String, Integer> listingCountsByKey = new HashMap<>();
   public static Map<String, Integer> saleCountsByKey = new HashMap<>();
   public static int repriceThreshold = 6;
   public static int paginationAttempts = 0;
   public static final int шф = 10;
   public static Stopwatch ч西 = new Stopwatch();
   public static boolean armorScanComplete = false;
   public static Stopwatch anarchySwitchTimer = new Stopwatch();
   private static int currentAnarchy = 1;
   private static boolean waitingInHub = false;
   static Stopwatch hubWaitTimer = new Stopwatch();
   public static int inventorySearchStart = 0;
   public static long pauseUntilMonotonicMillis;
   public static long nextBreakAtMonotonicMillis;
   public static int itemsSinceThoughtPause;
   public static int thoughtPauseEvery;
   private static long nextAfkTurnAtMonotonicMillis;
   private static final String MODULE_NAME = "AutoSell";
   private static final String MODULE_DESCRIPTION = "Автоматически продаёт вещи из списка автобая";
   private static final String SELL_MODE_LABEL = "Режим продажи";
   private static final String DEFAULT_SELL_MODE = "Автомат-";
   private static final String LOWER_AUTO_SELL_MODE = "Автомат-";
   private static final String HIGHER_AUTO_SELL_MODE = "Автомат+";
   private static final String FIXED_SELL_MODE = "Фиксированная";
   private static final String ADJUSTMENT_MODE_LABEL = "Режим";
   private static final String DEFAULT_ADJUSTMENT_MODE = "Проценты";
   private static final String PERCENTAGE_ADJUSTMENT_MODE = "Проценты";
   private static final String AMOUNT_ADJUSTMENT_MODE = "Сумма";
   private static final String PERCENTAGE_ADJUSTMENT_LABEL = "Процент (+/-)";
   private static final String DEFAULT_PERCENTAGE_ADJUSTMENT = "1";
   private static final String AMOUNT_ADJUSTMENT_LABEL = "Сумма (+/-)";
   private static final String DEFAULT_AMOUNT_ADJUSTMENT = "1000";
   private static final String UNPACK_SHULKERS_LABEL = "Разбирать шалкеры";
   private static final String AUTO_SELL_ALIAS = "автоселл";
   private static final String AUTO_BUY_ALIAS = "автобай";
   private static final String ENABLE_WARNING = "\n\nФункция может банится, ИСПОЛЬЗУЙТЕ НА СВОЙ СТРАХ И РИСК\n";
   private static final long ENABLED_SWITCH_TIMER_ELAPSED = 10000L;
   private static final String START_PHASE_CONFIG_MODULE = "autosell";
   private static final String START_PHASE_SECONDS_KEY = "start_phase_sec";
   private static final long MAX_DEFAULT_START_PHASE_SECONDS = 5L;
   private static final long START_PHASE_MILLIS_PER_SECOND = 1000L;
   private static final String START_PHASE_TRACE_CATEGORY = "autosell";
   private static final long START_PHASE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long OWNER_GRANTED_SWITCH_TIMER_ELAPSED = 10000L;
   private static final String SWORD_CLASSIFICATION_KEY = "Незеритовый меч";
   private static final String SWORD_PRICE_CACHE_KEY = "Незеритовый меч";
   private static final String REPRICE_MIN_CONFIG_MODULE = "autosell";
   private static final String REPRICE_MIN_STEP_KEY = "recheck_step_min";
   private static final long DEFAULT_REPRICE_MIN_STEP = 4L;
   private static final String REPRICE_MAX_CONFIG_MODULE = "autosell";
   private static final String REPRICE_MAX_STEP_KEY = "recheck_step_max";
   private static final long DEFAULT_REPRICE_MAX_STEP = 8L;
   private static final long PRICE_CACHE_LIFETIME_MILLIS = 600000L;
   private static final long RESET_PREVIOUS_LOWEST_PRICE = -1L;
   private static final String SWORD_EXCLUDED_PRICE_LABEL = "$ Цена:";
   private static final long SWORD_INVALID_PRICE = Long.MAX_VALUE;
   private static final String FIXED_MODE_PREDICATE_VALUE = "Фиксированная";
   private static final String HIGHER_AUTO_MODE_PREDICATE_VALUE = "Автомат+";
   private static final String LOWER_AUTO_MODE_PREDICATE_VALUE = "Автомат-";
   private static final String HIGHER_AUTO_MODE_ALTERNATIVE_VALUE = "Автомат+";
   private static final String FULL_ANARCHY_MESSAGE_PREFIX = "Вы были кикнуты при подключении к серверу Anarchy";
   private static final String FULL_ANARCHY_MESSAGE_SUFFIX = ": Сервер заполнен!";
   private static final String ANARCHY_ID_PATTERN = "Anarchy(\\d+)";
   private static final double SALE_CHAT_GUARD_MILLIS = 10000.0;
   private static final String ITEM_BOUGHT_MESSAGE_PREFIX = "[☃] У Вас купили";
   private static final String ITEM_BOUGHT_MESSAGE_SUFFIX = "/ah";
   private static final String LISTING_FAILED_MESSAGE_PREFIX = "[☃] Не удалось выставить";
   private static final String LISTING_FAILED_MESSAGE_SUFFIX = ", освободите хранилище или арендуйте больше слотов на /ah rent!";
   private static final String MAX_PRICE_MESSAGE_PREFIX = "[☃] Максимальная цена на ";
   private static final String MIN_PRICE_MESSAGE_PREFIX = "[☃] Минимальная цена на ";
   private static final String PRICE_LIMIT_MESSAGE_FRAGMENT = " в текущий момент $";
   private static final String PRICE_LIMIT_MESSAGE_SUFFIX = "!";
   private static final double ANARCHY_SWITCH_INTERVAL_MILLIS = 900000.0;
   private static final double HUB_REJOIN_DELAY_MILLIS = 15000.0;
   private static final String SCOREBOARD_ANARCHY_MARKER = "Анархия-";
   private static final String SCOREBOARD_ANARCHY_SEPARATOR = "Анархия-";
   private static final String ARMOR_EXCLUDED_PRICE_LABEL = "$ Цена:";
   private static final long ARMOR_INVALID_PRICE = Long.MAX_VALUE;
   private static final long EMPTY_PRICE_SAMPLES_RESULT = -1L;
   private static final long MISSING_MINIMUM_PRICE_SAMPLE = -1L;
   private static final long NONPOSITIVE_MINIMUM_PRICE_SAMPLE = -1L;
   private static final double PRICE_SAMPLE_MAX_MINIMUM_MULTIPLIER = 1.1;
   private static final String GUARD_MODULE_NAME = "AutoSell";
   private static final double ANARCHY_SWITCH_SETTLE_MILLIS = 10000.0;
   private static final long NO_AUCTION_MINIMUM_RESULT = -1L;
   private static final long INITIAL_MINIMUM_PRICE = Long.MAX_VALUE;
   private static final String MINIMUM_PRICE_EXCLUDED_LABEL = "$ Цена:";
   private static final long MINIMUM_PRICE_INVALID_VALUE = Long.MAX_VALUE;
   private static final long UNRESOLVED_MINIMUM_PRICE = Long.MAX_VALUE;
   private static final long UNRESOLVED_MINIMUM_PRICE_RESULT = -1L;
   private static final long NO_AUCTION_FIRST_PRICE = -1L;
   private static final long NO_AUCTION_SECOND_PRICE = -1L;
   private static final long INITIAL_FIRST_MINIMUM_PRICE = Long.MAX_VALUE;
   private static final long INITIAL_SECOND_MINIMUM_PRICE = Long.MAX_VALUE;
   private static final String TWO_MINIMA_EXCLUDED_PRICE_LABEL = "$ Цена:";
   private static final long TWO_MINIMA_INVALID_PRICE = Long.MAX_VALUE;
   private static final long UNRESOLVED_FIRST_MINIMUM_PRICE = Long.MAX_VALUE;
   private static final long UNRESOLVED_FIRST_MINIMUM_RESULT = -1L;
   private static final long UNRESOLVED_SECOND_MINIMUM_PRICE = Long.MAX_VALUE;
   private static final long UNRESOLVED_SECOND_MINIMUM_RESULT = -1L;
   private static final long NO_ADJUSTED_MINIMUM_PRICE = -1L;
   private static final double FIRST_MINIMUM_OUTLIER_RATIO = 0.9;
   private static final String ACTION_EXTRA_CONFIG_MODULE = "autosell";
   private static final String ACTION_EXTRA_KEY = "action_extra";
   private static final long DEFAULT_ACTION_EXTRA_MILLIS = 500L;
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final String INITIAL_BREAK_INTERVAL_CONFIG_MODULE = "autosell";
   private static final String INITIAL_BREAK_INTERVAL_KEY = "break_every_min";
   private static final long DEFAULT_INITIAL_BREAK_INTERVAL_MINUTES = 60L;
   private static final long MAX_DEFAULT_INITIAL_BREAK_INTERVAL_MINUTES = 100L;
   private static final long INITIAL_BREAK_INTERVAL_MILLIS_PER_MINUTE = 60000L;
   private static final String BREAK_DURATION_CONFIG_MODULE = "autosell";
   private static final String BREAK_DURATION_KEY = "break_for_min";
   private static final long DEFAULT_BREAK_DURATION_MINUTES = 5L;
   private static final long MAX_DEFAULT_BREAK_DURATION_MINUTES = 20L;
   private static final long BREAK_DURATION_MILLIS_PER_MINUTE = 60000L;
   private static final String NEXT_BREAK_INTERVAL_CONFIG_MODULE = "autosell";
   private static final String NEXT_BREAK_INTERVAL_KEY = "break_every_min";
   private static final long DEFAULT_NEXT_BREAK_INTERVAL_MINUTES = 60L;
   private static final long MAX_DEFAULT_NEXT_BREAK_INTERVAL_MINUTES = 100L;
   private static final long NEXT_BREAK_INTERVAL_MILLIS_PER_MINUTE = 60000L;
   private static final String BREAK_TRACE_CATEGORY = "autosell";
   private static final long BREAK_TRACE_MILLIS_PER_MINUTE = 60000L;
   private static final long MIN_PAUSE_AFK_TURN_INTERVAL_MILLIS = 30000L;
   private static final int PAUSE_AFK_TURN_INTERVAL_JITTER_MILLIS = 60000;
   private static final String AMOUNT_VISIBILITY_MODE = "Сумма";
   private static final String AMOUNT_VISIBILITY_LOWER_SELL_MODE = "Автомат-";
   private static final String AMOUNT_VISIBILITY_HIGHER_SELL_MODE = "Автомат+";
   private static final String PERCENTAGE_VISIBILITY_MODE = "Проценты";
   private static final String PERCENTAGE_VISIBILITY_LOWER_SELL_MODE = "Автомат-";
   private static final String PERCENTAGE_VISIBILITY_HIGHER_SELL_MODE = "Автомат+";
   private static final String ADJUSTMENT_VISIBILITY_LOWER_SELL_MODE = "Автомат-";
   private static final String ADJUSTMENT_VISIBILITY_HIGHER_SELL_MODE = "Автомат+";
   private static final String HELMET_NAME_PREFIX = "Шлем";
   private static final String CHESTPLATE_NAME_PREFIX = "Нагрудник";
   private static final String LEGGINGS_NAME_PREFIX = "Поножи";
   private static final String BOOTS_NAME_PREFIX = "Ботинки";
   private static final long INITIAL_PREVIOUS_LOWEST_PRICE = -1L;

   @Override
   public void onOwnerGranted() {
      switchSessionState();
      resetWorkflow();
      anarchySwitchTimer.reset();
      anarchySwitchTimer.setElapsed(OWNER_GRANTED_SWITCH_TIMER_ELAPSED);
   }

   public static boolean hasNextSearchPage() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         int nextPageSlot = getNextSearchPageSlot();
         return nextPageSlot >= menu.slots.size()
            ? false
            : !menu.getSlot(nextPageSlot).getItem().isEmpty();
      } else {
         return false;
      }
   }

   public static boolean isAutomaticPriceMode() {
      try {
         AutoSell autoSell = instance.get();
         return autoSell.sellMode.isSelected(LOWER_AUTO_MODE_PREDICATE_VALUE) || autoSell.sellMode.isSelected(HIGHER_AUTO_MODE_ALTERNATIVE_VALUE);
      } catch (Exception modeFailure) {
         return false;
      }
   }

   public static boolean hasPaginatedTargetOnPage(String itemKey) {
      if (!(minecraft.player.containerMenu instanceof ChestMenu menu)) {
         return false;
      } else {
         for (int slotIndex = 0; slotIndex <= 53 && slotIndex < menu.slots.size(); slotIndex++) {
            Slot slot = menu.slots.get(slotIndex);
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
               AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
               if (target != null && target.itemKey.equals(itemKey) && target.requiresSearchPagination) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static void sampleArmorUnitPrices() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         for (Slot slot : menu.slots) {
            if (slot.index <= 44) {
               ItemStack stack = slot.getItem();
               if (!stack.isEmpty()) {
                  String displayName = stack.getDisplayName().getString();
                  if (!displayName.contains(ARMOR_EXCLUDED_PRICE_LABEL)) {
                     AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
                     if (target != null) {
                        String itemKey = target.itemKey;
                        if (isArmorKey(itemKey)) {
                           String serializedComponents = BritvaClient.getStackComponentsText(stack);
                           long listingPrice = BritvaClient.parseAuctionPrice(serializedComponents);
                           if (listingPrice > 0L && listingPrice != ARMOR_INVALID_PRICE) {
                              int itemCount = stack.getCount();
                              if (itemCount < 1) {
                                 itemCount = 1;
                              }

                              long unitPrice = listingPrice / itemCount;
                              armorUnitPriceSamples.computeIfAbsent(itemKey, uncachedArmorKey -> new ArrayList<>()).add(unitPrice);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void refreshAuction() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, 49);
      }
   }

   private void updateHubRejoin() {
      boolean inHub = BossHealthOverlay.isHub;
      if (inHub) {
         if (!waitingInHub) {
            waitingInHub = true;
            hubWaitTimer.reset();
         }

         if (hubWaitTimer.hasElapsedAtLeast(HUB_REJOIN_DELAY_MILLIS)) {
            if (BossHealthOverlay.isHub) {
               currentAnarchy = sg.AuctionPurchaseRules.nextAnarchy(currentAnarchy);
               this.joinAnarchy(currentAnarchy);
               resetWorkflow();
            }

            waitingInHub = false;
         }
      } else if (waitingInHub) {
         waitingInHub = false;
      }
   }

   public static void clearCurrentTarget() {
      guiPlacement.reset();
      currentTargetStack = ItemStack.EMPTY;
      targetItemKey = null;
      targetUnitPrice = 0L;
      targetRequiresPagination = false;
      freshPriceStep = 0;
   }

   private void updateTimedAnarchySwitch() {
      if (!waitingInHub) {
         if (!BossHealthOverlay.isHub && anarchySwitchTimer.hasElapsed(ANARCHY_SWITCH_INTERVAL_MILLIS, true)) {
            resetWorkflow();
            this.joinNextAnarchy();
         }
      }
   }

   public static int getFixedSellUnitPrice(String itemKey) {
      try {
         JsonElement configuredValue = sg.AutoBuyConfig.getInstance().getGuiSettings().get("sellprice_" + itemKey);
         if (configuredValue != null && configuredValue.isJsonPrimitive()) {
            int price = configuredValue.getAsInt();
            return Math.max(price, 0);
         }
      } catch (Exception priceSettingFailure) {
      }

      return 0;
   }

   public static long getActionExtraMillis() {
      return sg.AutomationTimingConfig.getInstance().longValue(ACTION_EXTRA_CONFIG_MODULE, ACTION_EXTRA_KEY, DEFAULT_ACTION_EXTRA_MILLIS);
   }

   public static void selectSingleItemAllowHotbarSwap(ItemStack stack) {
      Inventory inventory = minecraft.player.getInventory();
      int containerId = minecraft.player.containerMenu.containerId;

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         ItemStack hotbarStack = inventory.getItem(hotbarSlot);
         if (!hotbarStack.isEmpty()
            && hotbarStack.getCount() == 1
            && ItemStack.isSameItemSameComponents(hotbarStack, stack)) {
            inventory.selected = hotbarSlot;
            return;
         }
      }

      for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
         ItemStack inventoryStack = inventory.getItem(inventorySlot);
         if (!inventoryStack.isEmpty()
            && inventoryStack.getCount() == 1
            && ItemStack.isSameItemSameComponents(inventoryStack, stack)) {
            int hotbarTarget = -1;

            for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
               ItemStack hotbarStack = inventory.getItem(hotbarSlot);
               if (hotbarStack.isEmpty()) {
                  hotbarTarget = hotbarSlot;
                  break;
               }

               if (ItemStack.isSameItemSameComponents(hotbarStack, stack) && hotbarStack.getCount() == 1) {
                  hotbarTarget = hotbarSlot;
                  break;
               }
            }

            if (hotbarTarget == -1) {
               int fallbackHotbarSlot = 0;
               int fallbackHotbarMenuSlot = 36;
               int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
               minecraft.gameMode.handleInventoryMouseClick(containerId, fallbackHotbarMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               minecraft.gameMode.handleInventoryMouseClick(containerId, fallbackHotbarMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               inventory.selected = fallbackHotbarSlot;
               return;
            }

            int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            int destinationMenuSlot = hotbarTarget < 9 ? hotbarTarget + 36 : hotbarTarget;
            minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            minecraft.gameMode.handleInventoryMouseClick(containerId, destinationMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            inventory.selected = hotbarTarget;
            return;
         }
      }
   }

   private void resetHumanizedSchedule() {
      nextBreakAtMonotonicMillis = 0L;
      long startPhaseMillis = sg.AutomationTimingConfig.getInstance().rangeValue(START_PHASE_CONFIG_MODULE, START_PHASE_SECONDS_KEY, 1L, MAX_DEFAULT_START_PHASE_SECONDS) * START_PHASE_MILLIS_PER_SECOND;
      pauseUntilMonotonicMillis = startPhaseMillis <= 0L ? 0L : monotonicMillis() + startPhaseMillis;
      if (startPhaseMillis > 0L) {
         sg.ClientTraceLog.log(START_PHASE_TRACE_CATEGORY, "разбег " + startPhaseMillis / START_PHASE_TRACE_MILLIS_PER_SECOND + " сек");
      }
   }

   private void joinAnarchy(int anarchy) {
      if (minecraft.player != null) {
         minecraft.player.connection.sendCommand("an" + anarchy);
         anarchySwitchTimer.reset();
      }
   }

   public static void switchSessionState() {
      AutoSell autoSell = instance.get();
      if (autoSell != null) {
         Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         if (sessionKey != activeSession) {
            if (activeSession != null) {
               autoSell.saveSessionState(sessionStates.computeIfAbsent(activeSession, previousSessionStateKey -> new AutoSell.State()));
            }

            autoSell.loadSessionState(sessionStates.computeIfAbsent(sessionKey, newSessionStateKey -> new AutoSell.State()));
            activeSession = sessionKey;
         }
      }
   }

   public static boolean isFixedPriceMode() {
      try {
         return instance.get().sellMode.isSelected(FIXED_MODE_PREDICATE_VALUE);
      } catch (Exception modeFailure) {
         return false;
      }
   }

   public static boolean tickStackSplit() {
      if (remainingSplitClicks <= 0) {
         return true;
      }

      if (minecraft.player == null || minecraft.player.containerMenu == null || minecraft.player.containerMenu.containerId != splitContainerId) {
         remainingSplitClicks = 0;
         return true;
      }

      if (minecraft.player.containerMenu.getCarried().isEmpty()) {
         remainingSplitClicks = 0;
         return true;
      }

      if (!splitClickTimer.hasElapsed(sg.AutomationTimingConfig.getInstance().rightClickDelayMillis(splitClickTimer), true)) {
         return false;
      }

      minecraft.gameMode.handleInventoryMouseClick(splitContainerId, splitDestinationSlot, 1, ClickType.PICKUP, minecraft.player);
      if (--remainingSplitClicks > 0) {
         return false;
      }

      minecraft.gameMode.handleInventoryMouseClick(splitContainerId, splitSourceSlot, 0, ClickType.PICKUP, minecraft.player);
      return true;
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   private void loadSessionState(AutoSell.State state) {
      rotationDurationMillis = state.rotationDurationMillis;
      rotationStartedAtMillis = state.rotationStartedAtMillis;
      rotationStartYaw = state.rotationStartYaw;
      rotationStartPitch = state.rotationStartPitch;
      rotationTargetYaw = state.rotationTargetYaw;
      rotationTargetPitch = state.rotationTargetPitch;
      armorSearchSent = state.armorSearchSent;
      armorScanComplete = state.armorScanComplete;
      armorPagesScanned = state.armorPagesScanned;
      armorUnitPriceSamples = state.armorUnitPriceSamples;
      listedGuiSlots = state.listedGuiSlots;
      listingItemCount = state.listingItemCount;
      swordSearchSent = state.swordSearchSent;
      swordScanComplete = state.swordScanComplete;
      swordPagesScanned = state.swordPagesScanned;
      swordUnitPriceSamples = state.swordUnitPriceSamples;
      shulkerInventorySlot = state.shulkerInventorySlot;
      shulkerOpenTimer = state.shulkerOpenTimer;
      repriceAttempts = state.repriceAttempts;
      previousLowestUnitPrice = state.previousLowestUnitPrice;
      freshPriceStep = state.freshPriceStep;
      currentStage = state.currentStage;
      actionStartedAtMillis = state.actionStartedAtMillis;
      ЙЕ = state.жД;
      currentTargetStack = state.currentTargetStack;
      targetUnitPrice = state.targetUnitPrice;
      targetItemKey = state.targetItemKey;
      targetRequiresPagination = state.targetRequiresPagination;
      paginationAttempts = state.paginationAttempts;
      auctionTakeTimer = state.auctionTakeTimer;
      ч西 = state.БФ;
      anarchySwitchTimer = state.anarchySwitchTimer;
      hubWaitTimer = state.hubWaitTimer;
      this.saleChatGuardTimer = state.saleChatGuardTimer;
      currentAnarchy = state.currentAnarchy;
      waitingInHub = state.waitingInHub;
      delayJitterStage = state.delayJitterStage;
      stageDelayOffsetMillis = state.stageDelayOffsetMillis;
      timeoutJitterStage = state.timeoutJitterStage;
      stageTimeoutOffsetMillis = state.stageTimeoutOffsetMillis;
      repriceThreshold = state.repriceThreshold;
      inventorySearchStart = state.inventorySearchStart;
      pauseUntilMonotonicMillis = state.pauseUntilMonotonicMillis;
      nextBreakAtMonotonicMillis = state.nextBreakAtMonotonicMillis;
      nextAfkTurnAtMonotonicMillis = state.nextAfkTurnAtMonotonicMillis;
      itemsSinceThoughtPause = state.itemsSinceThoughtPause;
      thoughtPauseEvery = state.thoughtPauseEvery;
      skippedItemKeys = state.skippedItemKeys;
      saleCountsByKey = state.saleCountsByKey;
      listingCountsByKey = state.listingCountsByKey;
      afkTurnController = state.afkTurnController;
      remainingSplitClicks = state.remainingSplitClicks;
      splitContainerId = state.splitContainerId;
      splitSourceSlot = state.splitSourceSlot;
      splitDestinationSlot = state.splitDestinationSlot;
      splitClickTimer = state.splitClickTimer;
      guiPlacement = state.guiPlacement;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (BritvaClient.betaAccess && event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            String message = chatPacket.content().getString();
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.handleSystemChat(message));
         }
      }
   }

   private void saveSessionState(AutoSell.State state) {
      state.rotationDurationMillis = rotationDurationMillis;
      state.rotationStartedAtMillis = rotationStartedAtMillis;
      state.rotationStartYaw = rotationStartYaw;
      state.rotationStartPitch = rotationStartPitch;
      state.rotationTargetYaw = rotationTargetYaw;
      state.rotationTargetPitch = rotationTargetPitch;
      state.armorSearchSent = armorSearchSent;
      state.armorScanComplete = armorScanComplete;
      state.armorPagesScanned = armorPagesScanned;
      state.armorUnitPriceSamples = armorUnitPriceSamples;
      state.listedGuiSlots = listedGuiSlots;
      state.listingItemCount = listingItemCount;
      state.swordSearchSent = swordSearchSent;
      state.swordScanComplete = swordScanComplete;
      state.swordPagesScanned = swordPagesScanned;
      state.swordUnitPriceSamples = swordUnitPriceSamples;
      state.shulkerInventorySlot = shulkerInventorySlot;
      state.shulkerOpenTimer = shulkerOpenTimer;
      state.repriceAttempts = repriceAttempts;
      state.previousLowestUnitPrice = previousLowestUnitPrice;
      state.freshPriceStep = freshPriceStep;
      state.currentStage = currentStage;
      state.actionStartedAtMillis = actionStartedAtMillis;
      state.жД = ЙЕ;
      state.currentTargetStack = currentTargetStack;
      state.targetUnitPrice = targetUnitPrice;
      state.targetItemKey = targetItemKey;
      state.targetRequiresPagination = targetRequiresPagination;
      state.paginationAttempts = paginationAttempts;
      state.auctionTakeTimer = auctionTakeTimer;
      state.БФ = ч西;
      state.anarchySwitchTimer = anarchySwitchTimer;
      state.hubWaitTimer = hubWaitTimer;
      state.saleChatGuardTimer = this.saleChatGuardTimer;
      state.currentAnarchy = currentAnarchy;
      state.waitingInHub = waitingInHub;
      state.delayJitterStage = delayJitterStage;
      state.stageDelayOffsetMillis = stageDelayOffsetMillis;
      state.timeoutJitterStage = timeoutJitterStage;
      state.stageTimeoutOffsetMillis = stageTimeoutOffsetMillis;
      state.repriceThreshold = repriceThreshold;
      state.inventorySearchStart = inventorySearchStart;
      state.pauseUntilMonotonicMillis = pauseUntilMonotonicMillis;
      state.nextBreakAtMonotonicMillis = nextBreakAtMonotonicMillis;
      state.nextAfkTurnAtMonotonicMillis = nextAfkTurnAtMonotonicMillis;
      state.itemsSinceThoughtPause = itemsSinceThoughtPause;
      state.thoughtPauseEvery = thoughtPauseEvery;
      state.skippedItemKeys = skippedItemKeys;
      state.saleCountsByKey = saleCountsByKey;
      state.listingCountsByKey = listingCountsByKey;
      state.afkTurnController = afkTurnController;
      state.remainingSplitClicks = remainingSplitClicks;
      state.splitContainerId = splitContainerId;
      state.splitSourceSlot = splitSourceSlot;
      state.splitDestinationSlot = splitDestinationSlot;
      state.splitClickTimer = splitClickTimer;
      state.guiPlacement = guiPlacement;
   }

   public static int findSellableShulkerSlot() {
      if (minecraft.player == null) {
         return -1;
      }

      Inventory inventory = minecraft.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (isShulker(stack) && hasSellableShulkerContents(stack)) {
            return inventorySlot;
         }
      }

      return -1;
   }

   public static long findLowestUnitPrice(String itemKey) {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         long minimum = INITIAL_MINIMUM_PRICE;

         for (Slot slot : menu.slots) {
            if (slot.index <= 44) {
               ItemStack stack = slot.getItem();
               if (!stack.isEmpty() && stack.getItem() != Items.GRAY_DYE) {
                  String displayName = stack.getDisplayName().getString();
                  if (!displayName.contains(MINIMUM_PRICE_EXCLUDED_LABEL)) {
                     AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
                     if (target != null && target.itemKey.equals(itemKey)) {
                        String serializedComponents = BritvaClient.getStackComponentsText(stack);
                        long listingPrice = BritvaClient.parseAuctionPrice(serializedComponents);
                        if (listingPrice > 0L && listingPrice != MINIMUM_PRICE_INVALID_VALUE) {
                           int itemCount = stack.getCount();
                           if (itemCount < 1) {
                              itemCount = 1;
                           }

                           long unitPrice = listingPrice / itemCount;
                           if (unitPrice < minimum) {
                              minimum = unitPrice;
                           }
                        }
                     }
                  }
               }
            }
         }

         return minimum == UNRESOLVED_MINIMUM_PRICE ? UNRESOLVED_MINIMUM_PRICE_RESULT : minimum;
      } else {
         return NO_AUCTION_MINIMUM_RESULT;
      }
   }

   public static void selectSingleItemUsingEmptyHotbarSlot(ItemStack stack) {
      Inventory inventory = minecraft.player.getInventory();
      int containerId = minecraft.player.containerMenu.containerId;

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         ItemStack hotbarStack = inventory.getItem(hotbarSlot);
         if (!hotbarStack.isEmpty()
            && hotbarStack.getCount() == 1
            && ItemStack.isSameItemSameComponents(hotbarStack, stack)) {
            inventory.selected = hotbarSlot;
            return;
         }
      }

      for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
         ItemStack inventoryStack = inventory.getItem(inventorySlot);
         if (!inventoryStack.isEmpty()
            && inventoryStack.getCount() == 1
            && ItemStack.isSameItemSameComponents(inventoryStack, stack)) {
            int hotbarTarget = findEmptyHotbarSlot();
            if (hotbarTarget == -1) {
               return;
            }

            int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            int destinationMenuSlot = hotbarTarget < 9 ? hotbarTarget + 36 : hotbarTarget;
            minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            minecraft.gameMode.handleInventoryMouseClick(containerId, destinationMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            inventory.selected = hotbarTarget;
            return;
         }
      }
   }

   public static void closeContainer() {
      if (minecraft.screen instanceof ContainerScreen) {
         minecraft.player.closeContainer();
      }
   }

   @Override
   protected void onDisabled() {
      switchSessionState();
      super.onDisabled();
   }

   public static void recordSaleAndMaybeReprice(String itemKey) {
      if (itemKey != null) {
         advanceInventorySearchAndThoughtPause();
         int sales = saleCountsByKey.getOrDefault(itemKey, 0) + 1;
         saleCountsByKey.put(itemKey, sales);
         if (sales >= repriceThreshold) {
            saleCountsByKey.put(itemKey, 0);
            repriceThreshold = chooseRepriceThreshold();
            sellPriceCache.remove(itemKey);
            skippedItemKeys.remove(itemKey);
            freshPriceStep = 0;
            if (isArmorKey(itemKey)) {
               armorScanComplete = false;
            }

            if (isSwordKey(itemKey)) {
               swordScanComplete = false;
            }
         }
      }
   }

   public static void resetWorkflow() {
      guiPlacement.reset();
      remainingSplitClicks = 0;
      currentStage = AutoSell.Stage.FIND_ITEM;
      waitingInHub = false;
      actionStartedAtMillis = 0L;
      ЙЕ = 0L;
      currentTargetStack = ItemStack.EMPTY;
      targetUnitPrice = 0L;
      targetItemKey = null;
      targetRequiresPagination = false;
      auctionTakeTimer.reset();
      listedGuiSlots.clear();
      listingItemCount = 1;
      if (monotonicMillis() - priceCacheClearedAtMillis > PRICE_CACHE_LIFETIME_MILLIS) {
         sellPriceCache.clear();
         priceCacheClearedAtMillis = monotonicMillis();
      }

      skippedItemKeys.clear();
      saleCountsByKey.clear();
      paginationAttempts = 0;
      armorSearchSent = false;
      armorPagesScanned = 0;
      armorUnitPriceSamples.clear();
      repriceAttempts = 0;
      previousLowestUnitPrice = RESET_PREVIOUS_LOWEST_PRICE;
      freshPriceStep = 0;
      armorScanComplete = false;
      swordSearchSent = false;
      swordPagesScanned = 0;
      swordUnitPriceSamples.clear();
      swordScanComplete = false;
      shulkerInventorySlot = -1;
      shulkerOpenTimer.reset();
      AutoSellWorkflow.clearListingCounts();
   }

   public static AutoSell.TargetResult findNextTarget() {
      NonNullList<ItemStack> items = minecraft.player.getInventory().items;
      int inventorySize = items.size();

      for (int offset = 0; offset < inventorySize; offset++) {
         ItemStack stack = items.get((inventorySearchStart + offset) % inventorySize);
         AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
         if (target != null && !skippedItemKeys.contains(target.itemKey)) {
            return target;
         }
      }

      return null;
   }

   public static int findEmptyPlayerSlot(AbstractContainerMenu menu) {
      if (menu == null) {
         return -1;
      }

      for (int slotIndex = 27; slotIndex < menu.slots.size(); slotIndex++) {
         if (menu.getSlot(slotIndex).getItem().isEmpty()) {
            return slotIndex;
         }
      }

      return -1;
   }

   private void joinNextAnarchy() {
      currentAnarchy = sg.AuctionPurchaseRules.nextAnarchy(currentAnarchy);
      this.joinAnarchy(currentAnarchy);
   }

   public static int chooseRepriceThreshold() {
      sg.AutomationTimingConfig config = sg.AutomationTimingConfig.getInstance();
      long minimum = config.longValue(REPRICE_MIN_CONFIG_MODULE, REPRICE_MIN_STEP_KEY, DEFAULT_REPRICE_MIN_STEP);
      long maximum = config.longValue(REPRICE_MAX_CONFIG_MODULE, REPRICE_MAX_STEP_KEY, DEFAULT_REPRICE_MAX_STEP);
      return maximum <= minimum
         ? (int)Math.max(1L, minimum)
         : (int)(minimum + new Random().nextInt((int)(maximum - minimum + 1L)));
   }

   public static boolean isShulker(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            return block instanceof ShulkerBoxBlock;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isArmorKey(String itemKey) {
      if (itemKey == null) {
         return false;
      }

      for (String prefix : armorNamePrefixes) {
         if (itemKey.equals(prefix + " защита 4,починка")) {
            return true;
         }

         if (itemKey.equals(prefix + " защита 5,починка")) {
            return true;
         }
      }

      return false;
   }

   public static void clickNextSearchPage() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, getNextSearchPageSlot());
      }
   }

   private static void scheduleAfkTurn(long nowMillis) {
      if (nowMillis >= nextAfkTurnAtMonotonicMillis) {
         nextAfkTurnAtMonotonicMillis = nowMillis + MIN_PAUSE_AFK_TURN_INTERVAL_MILLIS + new Random().nextInt(PAUSE_AFK_TURN_INTERVAL_JITTER_MILLIS);
         afkTurnController.start();
      }
   }

   public static void selectMatchingStackAtMost(ItemStack stack, int maxCount) {
      Inventory inventory = minecraft.player.getInventory();
      int containerId = minecraft.player.containerMenu.containerId;

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         ItemStack hotbarStack = inventory.getItem(hotbarSlot);
         if (!hotbarStack.isEmpty()
            && hotbarStack.getCount() <= maxCount
            && ItemStack.isSameItemSameComponents(hotbarStack, stack)) {
            inventory.selected = hotbarSlot;
            return;
         }
      }

      for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
         ItemStack inventoryStack = inventory.getItem(inventorySlot);
         if (!inventoryStack.isEmpty()
            && inventoryStack.getCount() <= maxCount
            && ItemStack.isSameItemSameComponents(inventoryStack, stack)) {
            int hotbarTarget = -1;

            for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
               ItemStack hotbarStack = inventory.getItem(hotbarSlot);
               if (hotbarStack.isEmpty()) {
                  hotbarTarget = hotbarSlot;
                  break;
               }

               if (ItemStack.isSameItemSameComponents(hotbarStack, stack)
                  && hotbarStack.getCount() <= maxCount) {
                  hotbarTarget = hotbarSlot;
                  break;
               }
            }

            if (hotbarTarget == -1) {
               int fallbackHotbarSlot = 0;
               int fallbackHotbarMenuSlot = 36;
               int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
               minecraft.gameMode.handleInventoryMouseClick(containerId, fallbackHotbarMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               minecraft.gameMode.handleInventoryMouseClick(containerId, fallbackHotbarMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               inventory.selected = fallbackHotbarSlot;
               return;
            }

            int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            int destinationMenuSlot = hotbarTarget < 9 ? hotbarTarget + 36 : hotbarTarget;
            minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            minecraft.gameMode.handleInventoryMouseClick(containerId, destinationMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            inventory.selected = hotbarTarget;
            return;
         }
      }
   }

   public static void clickSwordNextPage() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
         int nextPageSlot = resourcePackAccepted ? 51 : 50;
         sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, nextPageSlot);
      }
   }

   public static boolean hasSellableContainerItem(AbstractContainerMenu menu) {
      if (menu == null) {
         return false;
      }

      int containerSlots = Math.min(27, menu.slots.size());

      for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()) {
            AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
            if (target != null && !skippedItemKeys.contains(target.itemKey)) {
               return true;
            }
         }
      }

      return false;
   }

   public static void advanceInventorySearchAndThoughtPause() {
      inventorySearchStart = (inventorySearchStart + 1 + new Random().nextInt(9)) % 36;
      sg.AutomationTimingConfig config = sg.AutomationTimingConfig.getInstance();
      if (config.humanizationEnabled()) {
         if (thoughtPauseEvery <= 0) {
            thoughtPauseEvery = config.thoughtPauseEvery();
         }

         if (++itemsSinceThoughtPause >= thoughtPauseEvery) {
            itemsSinceThoughtPause = 0;
            thoughtPauseEvery = config.thoughtPauseEvery();
            if (!(ThreadLocalRandom.current().nextDouble() >= config.thoughtPauseChance())) {
               pauseUntilMonotonicMillis = monotonicMillis() + config.thoughtPauseMillis();
            }
         }
      }
   }

   public static void invalidateArmorAndSwordPrices() {
      for (String prefix : armorNamePrefixes) {
         sellPriceCache.remove(prefix + " защита 4,починка");
         sellPriceCache.remove(prefix + " защита 5,починка");
      }

      armorScanComplete = false;
      sellPriceCache.remove(SWORD_PRICE_CACHE_KEY);
      swordScanComplete = false;
   }

   public static int getConfiguredListingCount(String itemKey) {
      try {
         JsonElement configuredValue = sg.AutoBuyConfig.getInstance().getGuiSettings().get("count_" + itemKey);
         if (configuredValue != null && configuredValue.isJsonPrimitive()) {
            int itemCount = configuredValue.getAsInt();
            if (itemCount < 1) {
               itemCount = 1;
            }

            if (itemCount > 64) {
               itemCount = 64;
            }

            return itemCount;
         }
      } catch (Exception countSettingFailure) {
      }

      return 1;
   }

   public static void useInventoryItem(int inventorySlot) {
      if (minecraft.player != null && minecraft.gameMode != null) {
         Inventory inventory = minecraft.player.getInventory();
         int previousSelected = inventory.selected;
         if (inventorySlot < 9) {
            inventory.selected = inventorySlot;
            minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
            inventory.selected = previousSelected;
         } else {
            int hotbarSlot = findEmptyHotbarSlot();
            if (hotbarSlot == -1) {
               hotbarSlot = 0;
            }

            int containerId = minecraft.player.containerMenu.containerId;
            int sourceMenuSlot = inventorySlot;
            int hotbarMenuSlot = hotbarSlot + 36;
            minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            minecraft.gameMode.handleInventoryMouseClick(containerId, hotbarMenuSlot, 0, ClickType.PICKUP, minecraft.player);
            inventory.selected = hotbarSlot;
            minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
         }
      }
   }

   private static int getNextSearchPageSlot() {
      return sg.SessionResourcePackState.isAccepted() ? 51 : 47;
   }

   private void handleSystemChat(String message) {
      switchSessionState();
      if (sg.AfkTurnController.isAfkRejection(message)) {
         afkTurnController.start();
         actionStartedAtMillis = System.currentTimeMillis();
      } else if (message.contains(FULL_ANARCHY_MESSAGE_PREFIX) && message.endsWith(FULL_ANARCHY_MESSAGE_SUFFIX)) {
         Matcher matcher = Pattern.compile(ANARCHY_ID_PATTERN).matcher(message);
         if (matcher.find()) {
            int nextAnarchy = sg.AuctionPurchaseRules.nextAnarchy(Integer.parseInt(matcher.group(1)));
            this.joinAnarchy(nextAnarchy);
            this.saleChatGuardTimer.reset();
         }
      } else if (this.saleChatGuardTimer.hasElapsed(SALE_CHAT_GUARD_MILLIS, false)) {
         if (message.startsWith(ITEM_BOUGHT_MESSAGE_PREFIX) && message.endsWith(ITEM_BOUGHT_MESSAGE_SUFFIX)) {
            AutoSellWorkflow.onItemBought();
         }

         if (message.startsWith(LISTING_FAILED_MESSAGE_PREFIX) && message.endsWith(LISTING_FAILED_MESSAGE_SUFFIX)) {
            invalidateArmorAndSwordPrices();
            clearCurrentTarget();
            actionStartedAtMillis = System.currentTimeMillis();
            currentStage = AutoSell.Stage.WAIT;
         }

         if ((message.startsWith(MAX_PRICE_MESSAGE_PREFIX) || message.startsWith(MIN_PRICE_MESSAGE_PREFIX))
            && message.contains(PRICE_LIMIT_MESSAGE_FRAGMENT)
            && message.endsWith(PRICE_LIMIT_MESSAGE_SUFFIX)) {
            invalidateArmorAndSwordPrices();
            clearCurrentTarget();
            actionStartedAtMillis = System.currentTimeMillis();
            currentStage = AutoSell.Stage.WAIT;
         }
      }
   }

   public static void clickArmorNextPage() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
         int nextPageSlot = resourcePackAccepted ? 51 : 50;
         sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, nextPageSlot);
      }
   }

   public static void splitOneItem(int inventorySlot) {
      Inventory inventory = minecraft.player.getInventory();
      int containerId = minecraft.player.containerMenu.containerId;
      int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
      minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
      if (!minecraft.player.containerMenu.getCarried().isEmpty()) {
         for (int emptyInventorySlot = 0; emptyInventorySlot < 36; emptyInventorySlot++) {
            int emptyMenuSlot = emptyInventorySlot < 9 ? emptyInventorySlot + 36 : emptyInventorySlot;
            if (inventory.getItem(emptyInventorySlot).isEmpty() && emptyMenuSlot != sourceMenuSlot) {
               minecraft.gameMode.handleInventoryMouseClick(containerId, emptyMenuSlot, 1, ClickType.PICKUP, minecraft.player);
               break;
            }
         }

         minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
      }
   }

   public static boolean isActionDelayPending(long baseDelayMillis) {
      long delayMillis = baseDelayMillis + sg.AuctionPurchaseRules.purchaseDelayMillis() + getActionExtraMillis();
      if (System.currentTimeMillis() - actionStartedAtMillis < delayMillis) {
         return true;
      }

      actionStartedAtMillis = System.currentTimeMillis();
      return false;
   }

   public static long[] findTwoLowestUnitPrices(String itemKey) {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         long firstMinimum = INITIAL_FIRST_MINIMUM_PRICE;
         long secondMinimum = INITIAL_SECOND_MINIMUM_PRICE;

         for (Slot slot : menu.slots) {
            if (slot.index <= 44) {
               ItemStack stack = slot.getItem();
               if (!stack.isEmpty() && stack.getItem() != Items.GRAY_DYE) {
                  String displayName = stack.getDisplayName().getString();
                  if (!displayName.contains(TWO_MINIMA_EXCLUDED_PRICE_LABEL)) {
                     AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
                     if (target != null && target.itemKey.equals(itemKey)) {
                        String serializedComponents = BritvaClient.getStackComponentsText(stack);
                        long listingPrice = BritvaClient.parseAuctionPrice(serializedComponents);
                        if (listingPrice > 0L && listingPrice != TWO_MINIMA_INVALID_PRICE) {
                           int itemCount = stack.getCount();
                           if (itemCount < 1) {
                              itemCount = 1;
                           }

                           long unitPrice = listingPrice / itemCount;
                           if (unitPrice < firstMinimum) {
                              secondMinimum = firstMinimum;
                              firstMinimum = unitPrice;
                           } else if (unitPrice < secondMinimum) {
                              secondMinimum = unitPrice;
                           }
                        }
                     }
                  }
               }
            }
         }

         long firstResult = firstMinimum == UNRESOLVED_FIRST_MINIMUM_PRICE ? UNRESOLVED_FIRST_MINIMUM_RESULT : firstMinimum;
         long secondResult = secondMinimum == UNRESOLVED_SECOND_MINIMUM_PRICE ? UNRESOLVED_SECOND_MINIMUM_RESULT : secondMinimum;
         return new long[]{firstResult, secondResult};
      } else {
         return new long[]{NO_AUCTION_FIRST_PRICE, NO_AUCTION_SECOND_PRICE};
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      switchSessionState();
      if (sg.FunTimeModuleGuard.check(this, GUARD_MODULE_NAME)) {
         afkTurnController.tick(currentStage != AutoSell.Stage.ROTATE && minecraft.screen == null);
         sg.IdleCameraMotion.forOwner(this.getName()).update(minecraft.screen != null && currentStage != AutoSell.Stage.ROTATE && !afkTurnController.isActive());
         if (BritvaClient.betaAccess) {
            updateAnarchyFromScoreboard();
            this.updateHubRejoin();
            this.updateTimedAnarchySwitch();
            if (!anarchySwitchTimer.hasElapsed(ANARCHY_SWITCH_SETTLE_MILLIS, false)) {
               return;
            }

            if (isHumanizedPausePending()) {
               return;
            }

            AutoSellWorkflow.tickWorkflow();
         }
      }
   }

   public AutoSell() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.sellMode = new ModeSetting(SELL_MODE_LABEL, DEFAULT_SELL_MODE, LOWER_AUTO_SELL_MODE, HIGHER_AUTO_SELL_MODE, FIXED_SELL_MODE);
      this.adjustmentMode = new ModeSetting(ADJUSTMENT_MODE_LABEL, DEFAULT_ADJUSTMENT_MODE, PERCENTAGE_ADJUSTMENT_MODE, AMOUNT_ADJUSTMENT_MODE).visibleWhen(() -> this.sellMode.isSelected(ADJUSTMENT_VISIBILITY_LOWER_SELL_MODE) || this.sellMode.isSelected(ADJUSTMENT_VISIBILITY_HIGHER_SELL_MODE));
      this.percentageAdjustment = new TextSetting(PERCENTAGE_ADJUSTMENT_LABEL, DEFAULT_PERCENTAGE_ADJUSTMENT).numbersOnly().visibleWhen(() -> this.adjustmentMode.isSelected(PERCENTAGE_VISIBILITY_MODE) && (this.sellMode.isSelected(PERCENTAGE_VISIBILITY_LOWER_SELL_MODE) || this.sellMode.isSelected(PERCENTAGE_VISIBILITY_HIGHER_SELL_MODE)));
      this.amountAdjustment = new TextSetting(AMOUNT_ADJUSTMENT_LABEL, DEFAULT_AMOUNT_ADJUSTMENT).numbersOnly().visibleWhen(() -> this.adjustmentMode.isSelected(AMOUNT_VISIBILITY_MODE) && (this.sellMode.isSelected(AMOUNT_VISIBILITY_LOWER_SELL_MODE) || this.sellMode.isSelected(AMOUNT_VISIBILITY_HIGHER_SELL_MODE)));
      this.unpackShulkers = new BooleanSetting(UNPACK_SHULKERS_LABEL, false);
      this.saleChatGuardTimer = new Stopwatch();
      this.addSearchAliases(AUTO_SELL_ALIAS, AUTO_BUY_ALIAS);
      this.setBetaOnly(true);
      this.setSessionScoped(true);
      this.addSettings(this.sellMode, this.adjustmentMode, this.percentageAdjustment, this.amountAdjustment, this.unpackShulkers);
   }

   public static long rejectLowOutlierPrice(long firstMinimum, long secondMinimum) {
      if (firstMinimum <= 0L) {
         return NO_ADJUSTED_MINIMUM_PRICE;
      } else if (secondMinimum <= 0L) {
         return firstMinimum;
      } else {
         return firstMinimum < secondMinimum * FIRST_MINIMUM_OUTLIER_RATIO ? secondMinimum : firstMinimum;
      }
   }

   private static void updateAnarchyFromScoreboard() {
      if (!BossHealthOverlay.isHub && minecraft.level != null) {
         Scoreboard scoreboard = minecraft.level.getScoreboard();

         for (Objective objective : scoreboard.getObjectives()) {
            String displayName = objective.getDisplayName().getString();
            if (displayName.contains(SCOREBOARD_ANARCHY_MARKER)) {
               try {
                  int anarchy = Integer.parseInt(displayName.split(SCOREBOARD_ANARCHY_SEPARATOR)[1]);
                  if (anarchy != currentAnarchy) {
                     currentAnarchy = anarchy;
                  }
               } catch (NumberFormatException anarchyParseFailure) {
               }
               break;
            }
         }
      }
   }

   public static boolean isStackSplitActive() {
      return remainingSplitClicks > 0;
   }

   public static boolean hasSellableShulkerContents(ItemStack stack) {
      if (!isShulker(stack)) {
         return false;
      }

      ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
      if (contents == null) {
         return false;
      }

      for (ItemStack containedStack : contents.nonEmptyItems()) {
         if (!containedStack.isEmpty()) {
            AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(containedStack);
            if (target != null && !skippedItemKeys.contains(target.itemKey)) {
               return true;
            }
         }
      }

      return false;
   }

   public static void throwInventoryStack(int inventorySlot) {
      if (minecraft.player != null && minecraft.gameMode != null) {
         if (inventorySlot >= 0 && inventorySlot < 36) {
            int containerId = minecraft.player.containerMenu.containerId;
            int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            minecraft.gameMode.handleInventoryMouseClick(containerId, menuSlot, 1, ClickType.THROW, minecraft.player);
         }
      }
   }

   public static long averageNearMinimumPrice(List<Long> prices) {
      if (prices != null && !prices.isEmpty()) {
         long minimum = prices.stream().min(Long::compare).orElse(MISSING_MINIMUM_PRICE_SAMPLE);
         if (minimum <= 0L) {
            return NONPOSITIVE_MINIMUM_PRICE_SAMPLE;
         }

         double maximumIncludedPrice = minimum * PRICE_SAMPLE_MAX_MINIMUM_MULTIPLIER;
         List<Long> nearMinimumPrices = prices.stream()
            .filter(price -> price.longValue() <= maximumIncludedPrice)
            .toList();
         if (nearMinimumPrices.isEmpty()) {
            return minimum;
         }

         long total = 0L;

         for (long price : nearMinimumPrices) {
            total += price;
         }

         return total / nearMinimumPrices.size();
      } else {
         return EMPTY_PRICE_SAMPLES_RESULT;
      }
   }

   @Override
   protected void onEnabled() {
      if (sg.AutoTradeQuizGate.checkModuleAccess(this)) {
         switchSessionState();
         super.onEnabled();
         ClientChat.send(ENABLE_WARNING);
         resetWorkflow();
         anarchySwitchTimer.reset();
         anarchySwitchTimer.setElapsed(ENABLED_SWITCH_TIMER_ELAPSED);
         this.resetHumanizedSchedule();
      }
   }

   public static void sampleSwordUnitPrices() {
      if (minecraft.player.containerMenu instanceof ChestMenu menu) {
         for (Slot slot : menu.slots) {
            if (slot.index <= 44) {
               ItemStack stack = slot.getItem();
               if (!stack.isEmpty()) {
                  String displayName = stack.getDisplayName().getString();
                  if (!displayName.contains(SWORD_EXCLUDED_PRICE_LABEL)) {
                     AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
                     if (target != null && isSwordKey(target.itemKey)) {
                        String serializedComponents = BritvaClient.getStackComponentsText(stack);
                        long listingPrice = BritvaClient.parseAuctionPrice(serializedComponents);
                        if (listingPrice > 0L && listingPrice != SWORD_INVALID_PRICE) {
                           int itemCount = stack.getCount();
                           if (itemCount < 1) {
                              itemCount = 1;
                           }

                           long unitPrice = listingPrice / itemCount;
                           swordUnitPriceSamples.add(unitPrice);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean isSwordKey(String itemKey) {
      return SWORD_CLASSIFICATION_KEY.equals(itemKey);
   }

   public static int findEmptyHotbarSlot() {
      Inventory inventory = minecraft.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (inventory.getItem(hotbarSlot).isEmpty()) {
            return hotbarSlot;
         }
      }

      return -1;
   }

   public static boolean shouldUnpackShulkers() {
      try {
         return instance.get().unpackShulkers.getValue();
      } catch (Exception settingFailure) {
         return false;
      }
   }

   public static boolean isHigherAutoPriceMode() {
      try {
         return instance.get().sellMode.isSelected(HIGHER_AUTO_MODE_PREDICATE_VALUE);
      } catch (Exception modeFailure) {
         return false;
      }
   }

   public static boolean isHumanizedPausePending() {
      if (guiPlacement.active || remainingSplitClicks > 0) {
         return false;
      }

      if (currentStage != AutoSell.Stage.FIND_ITEM && currentStage != AutoSell.Stage.WAIT) {
         return false;
      }

      if (minecraft.screen instanceof ContainerScreen) {
         return false;
      }

      long nowMillis = monotonicMillis();
      if (pauseUntilMonotonicMillis > nowMillis) {
         scheduleAfkTurn(nowMillis);
         return true;
      }

      sg.AutomationTimingConfig config = sg.AutomationTimingConfig.getInstance();
      if (nextBreakAtMonotonicMillis == 0L) {
         nextBreakAtMonotonicMillis = nowMillis + config.rangeValue(INITIAL_BREAK_INTERVAL_CONFIG_MODULE, INITIAL_BREAK_INTERVAL_KEY, DEFAULT_INITIAL_BREAK_INTERVAL_MINUTES, MAX_DEFAULT_INITIAL_BREAK_INTERVAL_MINUTES) * INITIAL_BREAK_INTERVAL_MILLIS_PER_MINUTE;
         return false;
      }

      if (nowMillis < nextBreakAtMonotonicMillis) {
         return false;
      }

      long breakDurationMillis = config.rangeValue(BREAK_DURATION_CONFIG_MODULE, BREAK_DURATION_KEY, DEFAULT_BREAK_DURATION_MINUTES, MAX_DEFAULT_BREAK_DURATION_MINUTES) * BREAK_DURATION_MILLIS_PER_MINUTE;
      pauseUntilMonotonicMillis = nowMillis + breakDurationMillis;
      nextBreakAtMonotonicMillis = nowMillis + breakDurationMillis + config.rangeValue(NEXT_BREAK_INTERVAL_CONFIG_MODULE, NEXT_BREAK_INTERVAL_KEY, DEFAULT_NEXT_BREAK_INTERVAL_MINUTES, MAX_DEFAULT_NEXT_BREAK_INTERVAL_MINUTES) * NEXT_BREAK_INTERVAL_MILLIS_PER_MINUTE;
      sg.ClientTraceLog.log(BREAK_TRACE_CATEGORY, "перерыв " + breakDurationMillis / BREAK_TRACE_MILLIS_PER_MINUTE + " мин");
      return true;
   }

   public static void splitStackToCount(int inventorySlot, int targetCount) {
      Inventory inventory = minecraft.player.getInventory();
      int containerId = minecraft.player.containerMenu.containerId;
      int sourceMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
      ItemStack stack = inventory.getItem(inventorySlot);
      if (!stack.isEmpty()) {
         int itemCount = stack.getCount();
         if (targetCount < itemCount) {
            int destinationMenuSlot = -1;

            for (int emptyInventorySlot = 0; emptyInventorySlot < 36; emptyInventorySlot++) {
               int emptyMenuSlot = emptyInventorySlot < 9 ? emptyInventorySlot + 36 : emptyInventorySlot;
               if (inventory.getItem(emptyInventorySlot).isEmpty() && emptyMenuSlot != sourceMenuSlot) {
                  destinationMenuSlot = emptyMenuSlot;
                  break;
               }
            }

            if (destinationMenuSlot != -1) {
               minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
               if (!minecraft.player.containerMenu.getCarried().isEmpty()) {
                  if (sg.AutomationTimingConfig.getInstance().humanizationEnabled()) {
                     remainingSplitClicks = targetCount;
                     splitContainerId = containerId;
                     splitSourceSlot = sourceMenuSlot;
                     splitDestinationSlot = destinationMenuSlot;
                     splitClickTimer.reset();
                  } else {
                     for (int clickIndex = 0; clickIndex < targetCount; clickIndex++) {
                        minecraft.gameMode.handleInventoryMouseClick(containerId, destinationMenuSlot, 1, ClickType.PICKUP, minecraft.player);
                     }

                     minecraft.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, minecraft.player);
                  }
               }
            }
         }
      }
   }

   public static final class GuiPlace {
      public boolean active;
      public int containerId = -1;
      public int destinationSlot = -1;
      public int sourceSlot = -1;
      public int remainingSourceClicks;
      public int remainingItemCount;
      public int pickupAttempts;
      public String itemKey;
      public Stopwatch clickTimer = new Stopwatch();

      public void reset() {
         this.active = false;
         this.containerId = this.destinationSlot = this.sourceSlot = -1;
         this.remainingSourceClicks = this.remainingItemCount = this.pickupAttempts = 0;
         this.itemKey = null;
      }
   }

   public enum Stage {
      FIND_ITEM,
      SEARCH,
      WAIT_SPLIT,
      PAGINATE_SEARCH,
      SPLIT_ITEM,
      WAIT_CONTAINER,
      PARSE_PRICE,
      ARMOR_SCAN,
      SWORD_SCAN,
      OPEN_SHULKER,
      WAIT_SHULKER_OPEN,
      TAKE_FROM_SHULKER,
      SELL,
      WAIT_SELLGUI_OPEN,
      SELLGUI_DELAY,
      SELLGUI_PLACE,
      SELLGUI_CONFIRM,
      SELLGUI_AFK,
      WAIT,
      OPEN_AH,
      WAIT_AH_LOAD,
      ROTATE,
      TAKE_ITEMS,
      WAIT_AFTER_CLOSE,
      DONE;
   }

   private static final class State {
      long rotationDurationMillis;
      long rotationStartedAtMillis;
      float rotationStartYaw;
      float rotationStartPitch;
      float rotationTargetYaw;
      float rotationTargetPitch;
      boolean armorSearchSent;
      boolean armorScanComplete;
      int armorPagesScanned;
      Map<String, List<Long>> armorUnitPriceSamples = new HashMap<>();
      List<Integer> listedGuiSlots = new ArrayList<>();
      int listingItemCount = 1;
      boolean swordSearchSent;
      boolean swordScanComplete;
      int swordPagesScanned;
      List<Long> swordUnitPriceSamples = new ArrayList<>();
      int shulkerInventorySlot = -1;
      Stopwatch shulkerOpenTimer = new Stopwatch();
      sg.AfkTurnController afkTurnController = new sg.AfkTurnController();
      int remainingSplitClicks;
      int splitContainerId = -1;
      int splitSourceSlot = -1;
      int splitDestinationSlot = -1;
      Stopwatch splitClickTimer = new Stopwatch();
      AutoSell.GuiPlace guiPlacement = new AutoSell.GuiPlace();
      int repriceAttempts;
      long previousLowestUnitPrice;
      int freshPriceStep;
      AutoSell.Stage currentStage;
      long actionStartedAtMillis;
      long жД;
      long targetUnitPrice;
      ItemStack currentTargetStack;
      String targetItemKey;
      boolean targetRequiresPagination;
      int paginationAttempts;
      Stopwatch auctionTakeTimer;
      Stopwatch БФ;
      Stopwatch anarchySwitchTimer;
      Stopwatch hubWaitTimer;
      Stopwatch saleChatGuardTimer;
      int currentAnarchy;
      boolean waitingInHub;
      AutoSell.Stage delayJitterStage;
      long stageDelayOffsetMillis;
      AutoSell.Stage timeoutJitterStage;
      long stageTimeoutOffsetMillis;
      int repriceThreshold;
      int inventorySearchStart;
      long pauseUntilMonotonicMillis;
      long nextBreakAtMonotonicMillis;
      long nextAfkTurnAtMonotonicMillis;
      int itemsSinceThoughtPause;
      int thoughtPauseEvery;
      Set<String> skippedItemKeys;
      Map<String, Integer> saleCountsByKey;
      Map<String, Integer> listingCountsByKey;
      private static final long INITIAL_PREVIOUS_LOWEST_PRICE = -1L;

      private State() {
         this.previousLowestUnitPrice = INITIAL_PREVIOUS_LOWEST_PRICE;
         this.currentStage = AutoSell.Stage.FIND_ITEM;
         this.currentTargetStack = ItemStack.EMPTY;
         this.auctionTakeTimer = new Stopwatch();
         this.БФ = new Stopwatch();
         this.anarchySwitchTimer = new Stopwatch();
         this.hubWaitTimer = new Stopwatch();
         this.saleChatGuardTimer = new Stopwatch();
         this.currentAnarchy = 1;
         this.repriceThreshold = 6;
         this.skippedItemKeys = new HashSet<>();
         this.saleCountsByKey = new HashMap<>();
         this.listingCountsByKey = new HashMap<>();
      }
   }

   public static class TargetResult {
      public final ItemStack itemStack;
      public final String itemKey;
      public final boolean requiresSearchPagination;

      public TargetResult(ItemStack stack, String itemKey, boolean requiresSearchPagination) {
         this.itemStack = stack;
         this.itemKey = itemKey;
         this.requiresSearchPagination = requiresSearchPagination;
      }
   }
}
