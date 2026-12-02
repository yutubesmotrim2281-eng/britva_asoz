package britva.client.module.impl.player;

import sg.AutomationTimingConfig;
import sg.AutoBuyItemSettings;
import sg.SessionResourcePackState;
import sg.AutoSellItemClassifier;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.module.impl.player.AutoSell;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoSellWorkflow {
   private static final Random random = new Random();
   private static long lastDebugPulseAtMillis = 0L;
   public static boolean debugLogging = false;
   private static int reclaimAttempts = 0;
   private static final String STAINED_GLASS_PANE_SUFFIX = "_stained_glass_pane";
   private static final String STAINED_GLASS_SUFFIX = "_stained_glass";
   private static final String GLASS_PANE_ID = "glass_pane";
   private static final String GLASS_ID = "glass";
   private static final String TIMING_CONFIG_MODULE = "autosell";
   private static final String EXTRA_DELAY_CONFIG_MODULE = "autosell";
   private static final String EXTRA_DELAY_KEY = "extra";
   private static final long DEFAULT_MIN_EXTRA_DELAY_MILLIS = 10L;
   private static final long DEFAULT_MAX_EXTRA_DELAY_MILLIS = 50L;
   private static final String STAGE_JITTER_CONFIG_MODULE = "autosell";
   private static final String STAGE_JITTER_KEY = "stage";
   private static final long DEFAULT_STAGE_JITTER_MILLIS = 250L;
   private static final String TIMEOUT_JITTER_CONFIG_MODULE = "autosell";
   private static final String TIMEOUT_JITTER_KEY = "timeout";
   private static final long DEFAULT_TIMEOUT_JITTER_MILLIS = 250L;
   private static final String CLICK_JITTER_CONFIG_MODULE = "autosell";
   private static final String SLOW_SELL_DELAY_KEY = "sell_slow";
   private static final long DEFAULT_SLOW_SELL_DELAY_MILLIS = 650L;
   private static final String SLOW_SELL_JITTER_CONFIG_MODULE = "autosell";
   private static final String SLOW_SELL_JITTER_KEY = "sell_slow";
   private static final long DEFAULT_SLOW_SELL_JITTER_MILLIS = 250L;
   private static final String FAST_SELL_DELAY_KEY = "sell_fast";
   private static final long DEFAULT_FAST_SELL_DELAY_MILLIS = 500L;
   private static final String FAST_SELL_JITTER_CONFIG_MODULE = "autosell";
   private static final String FAST_SELL_JITTER_KEY = "sell_fast";
   private static final long DEFAULT_FAST_SELL_JITTER_MILLIS = 150L;
   private static final long DEBUG_PULSE_INTERVAL_MILLIS = 1000L;
   private static final String NO_SCREEN_DEBUG_LABEL = "null";
   private static final String FOUND_SHULKER_DEBUG_MESSAGE = "FIND_ITEM: таргета нет, есть шалкер -> OPEN_SHULKER";
   private static final String NO_TARGET_DEBUG_MESSAGE = "FIND_ITEM: продавать нечего -> DONE";
   private static final double SHULKER_OPEN_INTERVAL_MILLIS = 2000.0;
   private static final String SHULKER_OPEN_TIMEOUT_KEY = "wait_shulker_open";
   private static final long DEFAULT_SHULKER_OPEN_TIMEOUT_MILLIS = 2500L;
   private static final String SHULKER_TAKE_DELAY_KEY = "take_from_shulker";
   private static final String STACK_SPLIT_WAIT_KEY = "wait_split";
   private static final String SEARCH_DELAY_KEY = "search";
   private static final String CONTAINER_WAIT_KEY = "wait_container";
   private static final String SEARCH_PAGINATION_DELAY_KEY = "paginate_search";
   private static final String LOST_PRICE_TARGET_DEBUG_MESSAGE = "PARSE_PRICE: findTarget null (предмет пропал) -> WAIT";
   private static final long LOST_TARGET_PREVIOUS_PRICE = -1L;
   private static final String FIRST_PRICE_REFRESH_DELAY_KEY = "parse_price";
   private static final String SECOND_PRICE_REFRESH_DELAY_KEY = "parse_price";
   private static final String REPRICE_TIMEOUT_KEY = "parse_price";
   private static final long DEFAULT_REPRICE_TIMEOUT_MILLIS = 2000L;
   private static final String NO_REPRICE_FALLBACK_DEBUG_MESSAGE = "PARSE_PRICE: lowest<=0, reprice пустой -> FIND_ITEM";
   private static final long NO_REPRICE_FALLBACK_PRICE = -1L;
   private static final double BUY_PRICE_DEBUG_FRACTION = 0.5;
   private static final double BUY_PRICE_REFRESH_THRESHOLD_RATIO = 0.5;
   private static final String REPRICE_REFRESH_DELAY_KEY = "parse_price_refresh";
   private static final double BUY_PRICE_SKIP_THRESHOLD_RATIO = 0.5;
   private static final long SKIPPED_PREVIOUS_PRICE = -1L;
   private static final long COMPLETED_PREVIOUS_PRICE = -1L;
   private static final String ARMOR_SEARCH_DELAY_KEY = "armor_scan";
   private static final String ARMOR_SEARCH_COMMAND = "ah search незеритовая броня";
   private static final String ARMOR_SEARCH_TIMEOUT_KEY = "armor_scan";
   private static final long DEFAULT_ARMOR_SEARCH_TIMEOUT_MILLIS = 1500L;
   private static final String ARMOR_SEARCH_RETRY_COMMAND = "ah search незеритовая броня";
   private static final String ARMOR_PAGE_DELAY_KEY = "armor_scan_page";
   private static final long DEFAULT_ARMOR_PAGE_DELAY_MILLIS = 2000L;
   private static final String PROTECTION_4_ARMOR_SUFFIX = " защита 4,починка";
   private static final String PROTECTION_5_ARMOR_SUFFIX = " защита 5,починка";
   private static final String SWORD_SEARCH_DELAY_KEY = "sword_scan";
   private static final String SWORD_SEARCH_COMMAND = "ah search Незеритовый меч";
   private static final String SWORD_SEARCH_TIMEOUT_KEY = "sword_scan";
   private static final long DEFAULT_SWORD_SEARCH_TIMEOUT_MILLIS = 1500L;
   private static final String SWORD_SEARCH_RETRY_COMMAND = "ah search Незеритовый меч";
   private static final String SWORD_PAGE_DELAY_KEY = "sword_scan_page";
   private static final long DEFAULT_SWORD_PAGE_DELAY_MILLIS = 2000L;
   private static final String SWORD_PRICE_CACHE_KEY = "Незеритовый меч";
   private static final String LOST_SELL_TARGET_DEBUG_MESSAGE = "SELL: findTarget null -> FIND_ITEM";
   private static final String EMPTY_SELL_STACK_DEBUG_MESSAGE = "SELL: targetStack пуст -> FIND_ITEM";
   private static final String EMPTY_SELL_INVENTORY_DEBUG_MESSAGE = "SELL: totalHave=0 -> FIND_ITEM";
   private static final String SELL_GUI_OPEN_TIMEOUT_KEY = "wait_sellgui_open";
   private static final long DEFAULT_SELL_GUI_OPEN_TIMEOUT_MILLIS = 5000L;
   private static final String MISSING_SELL_SCREEN_DEBUG_LABEL = "null";
   private static final String OPENED_SELL_GUI_DEBUG_MESSAGE = "WAIT_SELLGUI_OPEN: GUI 'Продажа:' открылось -> SELLGUI_DELAY";
   private static final long SELL_GUI_INITIAL_DELAY_MILLIS = 500L;
   private static final String CLOSED_SELL_GUI_DEBUG_MESSAGE = "SELLGUI_DELAY: GUI закрылось само -> FIND_ITEM";
   private static final String FULL_SELL_GUI_DEBUG_MESSAGE = "SELLGUI_DELAY: пустых нет -> закрываю, АФК 20с";
   private static final String SELL_GUI_PLACE_DELAY_KEY = "sellgui_place";
   private static final String CLOSED_PLACEMENT_GUI_DEBUG_MESSAGE = "SELLGUI_PLACE: GUI закрылось -> FIND_ITEM";
   private static final String PLACEMENT_FINISHED_DEBUG_MESSAGE = "SELLGUI_PLACE: разложено (placed=false), -> CONFIRM";
   private static final String SELL_GUI_CONFIRM_DELAY_KEY = "sellgui_confirm";
   private static final String CLOSED_CONFIRMATION_GUI_DEBUG_MESSAGE = "SELLGUI_CONFIRM: GUI уже закрыто -> SELL (проверить остаток)";
   private static final String MISSING_CONFIRMATION_DEBUG_MESSAGE = "SELLGUI_CONFIRM: бумага 'Подтвердить' не найдена -> закрываю";
   private static final String MISSING_CONFIRMATION_CHAT_MESSAGE = "AutoSell: не нашёл бумагу подтверждения";
   private static final String FULL_GUI_AFK_TIMEOUT_KEY = "sellgui_afk";
   private static final long DEFAULT_FULL_GUI_AFK_TIMEOUT_MILLIS = 20000L;
   private static final String AUCTION_RECHECK_WAIT_KEY = "wait";
   private static final long DEFAULT_AUCTION_RECHECK_WAIT_MILLIS = 15000L;
   private static final String OWN_AUCTION_OPEN_TIMEOUT_KEY = "wait_sellgui_open";
   private static final long DEFAULT_OWN_AUCTION_OPEN_TIMEOUT_MILLIS = 5000L;
   private static final String OWN_AUCTION_LOAD_WAIT_KEY = "wait_container";
   private static final String OWN_AUCTION_TAKE_DELAY_KEY = "take_items";
   private static final String NOTHING_TO_SELL_CHAT_MESSAGE = "AutoSell: продавать нечего и аукцион пуст выключаю";
   private static final String AFTER_CLOSE_WAIT_KEY = "wait_container";
   private static final float MIN_ROTATION_YAW_DELTA = 90.0F;
   private static final float ROTATION_YAW_DELTA_RANGE = 90.0F;
   private static final float NEGATIVE_YAW_DIRECTION = -1.0F;
   private static final float MIN_ROTATION_PITCH_DELTA = 40.0F;
   private static final float ROTATION_PITCH_DELTA_RANGE = 40.0F;
   private static final float NEGATIVE_PITCH_DIRECTION = -1.0F;
   private static final float MAX_PITCH_FOR_UPWARD_SPACE = 90.0F;
   private static final float MAX_PITCH_FOR_DOWNWARD_SPACE = 90.0F;
   private static final float MAX_TARGET_PITCH = 90.0F;
   private static final float CLAMPED_MAX_TARGET_PITCH = 90.0F;
   private static final float MIN_TARGET_PITCH = -90.0F;
   private static final float CLAMPED_MIN_TARGET_PITCH = -90.0F;
   private static final String DONE_DELAY_KEY = "done";
   private static final String DONE_WAIT_DEBUG_MESSAGE = "DONE -> WAIT (проверка аукциона)";
   private static final String NO_REMAINING_ITEMS_DEBUG_MESSAGE = "backToSellIfRemains: предмет закончился -> FIND_ITEM";
   private static final String UNCLASSIFIED_AUCTION_DEBUG_LABEL = "null";
   private static final String EMPTY_AUCTION_DEBUG_MESSAGE = "DUMP: непустых слотов (index<=44) нет — контейнер пуст?";
   private static final String SELL_GUI_TITLE_FRAGMENT = "Продажа:";
   private static final String CARRIED_ITEMS_PLACEMENT_DEBUG_MESSAGE = "place: карри не пуст в начале -> false";
   private static final String INSUFFICIENT_ITEMS_PLACEMENT_DEBUG_MESSAGE = "place: суммарно меньше perSlot -> false";
   private static final String CHANGED_PLACEMENT_WINDOW_DEBUG_MESSAGE = "place: окно сменилось -> набор отменён";
   private static final String TOO_MANY_PICKUPS_DEBUG_MESSAGE = "place: слишком много попыток взять стак -> стоп";
   private static final String NO_PLACEMENT_SOURCE_DEBUG_MESSAGE = "place: источников больше нет";
   private static final String ITEM_BOUGHT_DEBUG_MESSAGE = "onItemBought: у вас купили -> прерываю ожидание, FIND_ITEM";
   private static final String PAPER_CONFIRMATION_FRAGMENT = "Подтвердить";
   private static final String DYE_CONFIRMATION_FRAGMENT = "Подтвердить";
   private static final String PERCENTAGE_ADJUSTMENT_MODE = "Проценты";
   private static final double INCREASE_PERCENTAGE_SCALE = 100.0;
   private static final double DECREASE_PERCENTAGE_SCALE = 100.0;
   private static final String PRICE_OFFSET_CONFIG_MODULE = "autosell";
   private static final String PRICE_OFFSET_KEY = "price_offset_pct";
   private static final long DEFAULT_PRICE_OFFSET_TENTHS_PERCENT = 7L;
   private static final double PRICE_OFFSET_TENTHS_SCALE = 10.0;
   private static final int PERSONA_PRICE_HASH_MULTIPLIER = -1640531527;
   private static final double PERSONA_PRICE_OFFSET_SCALE = 1000.0;
   private static final double PRICE_OFFSET_PERCENTAGE_SCALE = 100.0;
   private static final String PRICE_ROUNDING_CONFIG_MODULE = "autosell";
   private static final String PRICE_ROUNDING_KEY = "price_round_to";
   private static final long HIGH_PRICE_ROUNDING_THRESHOLD = 100000L;
   private static final long HIGH_PRICE_ROUNDING_STEP = 500L;
   private static final long MEDIUM_PRICE_ROUNDING_THRESHOLD = 10000L;
   private static final long MEDIUM_PRICE_ROUNDING_STEP = 100L;
   private static final long LOW_PRICE_ROUNDING_STEP = 10L;
   private static final String INTEGER_SETTING_SEPARATOR_PATTERN = "[,\\s]";

   private static int getStageDelayWithJitter(int baseDelayMillis, int jitterMillis) {
      if (AutoSell.delayJitterStage != AutoSell.currentStage) {
         AutoSell.delayJitterStage = AutoSell.currentStage;
         AutoSell.stageDelayOffsetMillis = random.nextInt(jitterMillis * 2 + 1) - jitterMillis + extraDelayMillis();
      }

      long delayMillis = baseDelayMillis + AutoSell.stageDelayOffsetMillis;
      return delayMillis < 0L ? 0 : (int)delayMillis;
   }

   private static boolean reclaimUnderfilledListing(int listingCount) {
      if (listingCount <= 1) {
         reclaimAttempts = 0;
         return false;
      }

      if (reclaimAttempts >= 5) {
         reclaimAttempts = 0;
         return false;
      }

      if (AutoSell.minecraft.player.containerMenu instanceof ChestMenu menu) {
         if (!AutoSell.minecraft.player.containerMenu.getCarried().isEmpty()) {
            return false;
         }

         int containerSlots = menu.slots.size() - 36;
         if (containerSlots < 0) {
            containerSlots = 0;
         }

         int containerId = menu.containerId;

         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            ItemStack stack = menu.getSlot(slotIndex).getItem();
            if (!stack.isEmpty()) {
               AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
               if (target != null
                  && target.itemKey.equals(AutoSell.targetItemKey)
                  && stack.getCount() < listingCount) {
                  debug(
                     "reclaim: в GUI-слоте "
                        + slotIndex
                        + " недобор "
                        + stack.getCount()
                        + "/"
                        + listingCount
                        + " — забираю"
                  );
                  reclaimAttempts++;
                  AutoSell.minecraft
                     .gameMode
                     .handleInventoryMouseClick(containerId, slotIndex, 0, ClickType.QUICK_MOVE, AutoSell.minecraft.player);
                  return true;
               }
            }
         }

         reclaimAttempts = 0;
         return false;
      } else {
         reclaimAttempts = 0;
         return false;
      }
   }

   private static boolean isAuctionDecoration(ItemStack stack) {
      Item item = stack.getItem();
      if (item != Items.GRAY_DYE
         && item != Items.ARROW
         && item != Items.BARRIER
         && item != Items.LIGHT_GRAY_DYE
         && item != Items.BLACK_DYE) {
         String itemPath = BuiltInRegistries.ITEM.getKey(item).getPath();
         return itemPath.endsWith(STAINED_GLASS_PANE_SUFFIX)
            || itemPath.endsWith(STAINED_GLASS_SUFFIX)
            || itemPath.equals(GLASS_PANE_ID)
            || itemPath.equals(GLASS_ID);
      } else {
         return true;
      }
   }

   private static void debug(String message) {
      if (debugLogging) {
         try {
            ClientChat.send("§7[AS] " + message);
         } catch (Throwable chatFailure) {
         }

         try {
            System.out.println("[AutoSell][DBG] " + message);
         } catch (Throwable consoleFailure) {
         }
      }
   }

   private static AutoSellWorkflow.Place placeListing(String itemKey, int listingCount) {
      if (AutoSell.guiPlacement.active) {
         return tickPlacement(listingCount);
      } else if (!(AutoSell.minecraft.player.containerMenu instanceof ChestMenu menu)) {
         return AutoSellWorkflow.Place.FAILED;
      } else {
         if (!AutoSell.minecraft.player.containerMenu.getCarried().isEmpty()) {
            debug(CARRIED_ITEMS_PLACEMENT_DEBUG_MESSAGE);
            return AutoSellWorkflow.Place.FAILED;
         }

         Inventory inventory = AutoSell.minecraft.player.getInventory();
         int containerId = menu.containerId;
         int destinationSlot = findEmptyListingSlot();
         debug("place: guiSlotIndex=" + destinationSlot + " perSlot=" + listingCount);
         if (destinationSlot == -1) {
            return AutoSellWorkflow.Place.FAILED;
         }

         if (countInventoryItems(itemKey) < listingCount) {
            debug(INSUFFICIENT_ITEMS_PLACEMENT_DEBUG_MESSAGE);
            return AutoSellWorkflow.Place.FAILED;
         }

         if (sg.AutomationTimingConfig.getInstance().humanizationEnabled()) {
            AutoSell.guiPlacement.active = true;
            AutoSell.guiPlacement.containerId = containerId;
            AutoSell.guiPlacement.destinationSlot = destinationSlot;
            AutoSell.guiPlacement.sourceSlot = -1;
            AutoSell.guiPlacement.remainingSourceClicks = 0;
            AutoSell.guiPlacement.remainingItemCount = listingCount;
            AutoSell.guiPlacement.pickupAttempts = 0;
            AutoSell.guiPlacement.itemKey = itemKey;
            AutoSell.guiPlacement.clickTimer.reset();
            debug("place: начал набор слота " + destinationSlot + " x" + listingCount);
            return AutoSellWorkflow.Place.BUSY;
         }

         int remainingItems = listingCount;

         for (int inventorySlot = 0; inventorySlot < 36 && remainingItems > 0; inventorySlot++) {
            ItemStack stack = inventory.getItem(inventorySlot);
            if (!stack.isEmpty()) {
               AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
               if (target != null && itemKey.equals(target.itemKey)) {
                  int sourceSlot = inventoryToMenuSlot(menu, inventorySlot);
                  if (sourceSlot != -1) {
                     int sourceCount = stack.getCount();
                     int itemsToPlace = Math.min(remainingItems, sourceCount);
                     AutoSell.minecraft
                        .gameMode
                        .handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, AutoSell.minecraft.player);
                     if (AutoSell.minecraft.player.containerMenu.getCarried().isEmpty()) {
                        debug("place: не взял стак " + inventorySlot + " в курсор");
                     } else {
                        for (int clickIndex = 0; clickIndex < itemsToPlace; clickIndex++) {
                           AutoSell.minecraft
                              .gameMode
                              .handleInventoryMouseClick(containerId, destinationSlot, 1, ClickType.PICKUP, AutoSell.minecraft.player);
                        }

                        if (!AutoSell.minecraft.player.containerMenu.getCarried().isEmpty()) {
                           AutoSell.minecraft
                              .gameMode
                              .handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, AutoSell.minecraft.player);
                        }

                        remainingItems -= itemsToPlace;
                     }
                  }
               }
            }
         }

         int placedCount = menu.getSlot(destinationSlot).getItem().getCount();
         debug(
            "place(multi): guiSlotNow="
               + placedCount
               + " (ожидали "
               + listingCount
               + ") carriedEmpty="
               + AutoSell.minecraft.player.containerMenu.getCarried().isEmpty()
         );
         return placedCount >= listingCount ? AutoSellWorkflow.Place.DONE : AutoSellWorkflow.Place.FAILED;
      }
   }

   private static sg.AutomationTimingConfig timingConfig() {
      return sg.AutomationTimingConfig.getInstance();
   }

   private static int countInventoryItems(String itemKey) {
      Inventory inventory = AutoSell.minecraft.player.getInventory();
      int total = 0;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (!stack.isEmpty()) {
            AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
            if (target != null && itemKey.equals(target.itemKey)) {
               total += stack.getCount();
            }
         }
      }

      return total;
   }

   private static AutoSellWorkflow.Place tickPlacement(int listingCount) {
      AutoSell.GuiPlace placement = AutoSell.guiPlacement;
      Minecraft client = AutoSell.minecraft;
      if (client.player == null
         || !(
            client.player.containerMenu instanceof ChestMenu menu
               && menu.containerId == placement.containerId
         )) {
         debug(CHANGED_PLACEMENT_WINDOW_DEBUG_MESSAGE);
         placement.reset();
         return AutoSellWorkflow.Place.FAILED;
      }

      if (!placement.clickTimer.hasElapsed(sg.AutomationTimingConfig.getInstance().rightClickDelayMillis(placement.clickTimer), true)) {
         return AutoSellWorkflow.Place.BUSY;
      }

      boolean carryingItems = !client.player.containerMenu.getCarried().isEmpty();
      if (!carryingItems) {
         if (placement.remainingItemCount <= 0) {
            return finishPlacement(menu, listingCount);
         }

         if (++placement.pickupAttempts > 72) {
            debug(TOO_MANY_PICKUPS_DEBUG_MESSAGE);
            return finishPlacement(menu, listingCount);
         }

         Inventory inventory = client.player.getInventory();

         for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            ItemStack stack = inventory.getItem(inventorySlot);
            if (!stack.isEmpty()) {
               AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
               if (target != null && placement.itemKey.equals(target.itemKey)) {
                  int sourceSlot = inventoryToMenuSlot(menu, inventorySlot);
                  if (sourceSlot != -1) {
                     placement.sourceSlot = sourceSlot;
                     placement.remainingSourceClicks = Math.min(placement.remainingItemCount, stack.getCount());
                     client.gameMode
                        .handleInventoryMouseClick(
                           placement.containerId, sourceSlot, 0, ClickType.PICKUP, client.player
                        );
                     return AutoSellWorkflow.Place.BUSY;
                  }
               }
            }
         }

         debug(NO_PLACEMENT_SOURCE_DEBUG_MESSAGE);
         return finishPlacement(menu, listingCount);
      } else {
         if (placement.remainingSourceClicks > 0) {
            client.gameMode
               .handleInventoryMouseClick(placement.containerId, placement.destinationSlot, 1, ClickType.PICKUP, client.player);
            placement.remainingSourceClicks--;
            placement.remainingItemCount--;
            return AutoSellWorkflow.Place.BUSY;
         }

         if (placement.sourceSlot != -1) {
            client.gameMode
               .handleInventoryMouseClick(placement.containerId, placement.sourceSlot, 0, ClickType.PICKUP, client.player);
         }

         placement.sourceSlot = -1;
         return placement.remainingItemCount <= 0 ? finishPlacement(menu, listingCount) : AutoSellWorkflow.Place.BUSY;
      }
   }

   private static long humanizePrice(long price) {
      sg.AutomationTimingConfig config = timingConfig();
      if (config.humanizationEnabled() && price > 0L) {
         double maxOffsetPercent = config.longValue(PRICE_OFFSET_CONFIG_MODULE, PRICE_OFFSET_KEY, DEFAULT_PRICE_OFFSET_TENTHS_PERCENT) / PRICE_OFFSET_TENTHS_SCALE;
         if (maxOffsetPercent > 0.0) {
            String personaKey = BotSessionManager.getInstance().getCurrentAccountName();
            int personaHash = (personaKey == null ? 0 : personaKey.hashCode()) * PERSONA_PRICE_HASH_MULTIPLIER;
            double offsetFraction = ((personaHash >>> 8) % 2001 - 1000) / PERSONA_PRICE_OFFSET_SCALE;
            price = Math.round(price * (1.0 + offsetFraction * maxOffsetPercent / PRICE_OFFSET_PERCENTAGE_SCALE));
         }

         long roundingStep = config.longValue(PRICE_ROUNDING_CONFIG_MODULE, PRICE_ROUNDING_KEY, 0L);
         if (roundingStep <= 0L) {
            roundingStep = price >= HIGH_PRICE_ROUNDING_THRESHOLD ? HIGH_PRICE_ROUNDING_STEP : (price >= MEDIUM_PRICE_ROUNDING_THRESHOLD ? MEDIUM_PRICE_ROUNDING_STEP : LOW_PRICE_ROUNDING_STEP);
         }

         long roundedPrice = Math.round((double)price / roundingStep) * roundingStep;
         return roundedPrice > 0L ? roundedPrice : price;
      } else {
         return price;
      }
   }

   public static void tickWorkflow() {
      if (debugLogging && System.currentTimeMillis() - lastDebugPulseAtMillis > DEBUG_PULSE_INTERVAL_MILLIS) {
         lastDebugPulseAtMillis = System.currentTimeMillis();
         debug("pulse stage=" + AutoSell.currentStage + " screen=" + (AutoSell.minecraft.screen == null ? NO_SCREEN_DEBUG_LABEL : AutoSell.minecraft.screen.getClass().getSimpleName()));
      }

      try {
         if (AutoSell.currentStage == AutoSell.Stage.FIND_ITEM) {
            AutoSell.closeContainer();
            AutoSell.TargetResult target = AutoSell.findNextTarget();
            if (target != null) {
               debug("FIND_ITEM нашёл '" + target.itemKey + "' -> SPLIT_ITEM");
               AutoSell.currentTargetStack = target.itemStack;
               AutoSell.targetItemKey = target.itemKey;
               AutoSell.targetRequiresPagination = target.requiresSearchPagination;
               AutoSell.currentStage = AutoSell.Stage.SPLIT_ITEM;
               return;
            }

            if (AutoSell.shouldUnpackShulkers() && AutoSell.findSellableShulkerSlot() != -1) {
               debug(FOUND_SHULKER_DEBUG_MESSAGE);
               AutoSell.shulkerInventorySlot = -1;
               AutoSell.shulkerOpenTimer.reset();
               AutoSell.currentStage = AutoSell.Stage.OPEN_SHULKER;
               return;
            }

            debug(NO_TARGET_DEBUG_MESSAGE);
            AutoSell.currentStage = AutoSell.Stage.DONE;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.OPEN_SHULKER) {
            AutoSell.closeContainer();
            int shulkerSlot = AutoSell.findSellableShulkerSlot();
            if (shulkerSlot == -1) {
               AutoSell.shulkerInventorySlot = -1;
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            AutoSell.shulkerInventorySlot = shulkerSlot;
            if (AutoSell.shulkerOpenTimer.hasElapsed(SHULKER_OPEN_INTERVAL_MILLIS, true)) {
               AutoSell.useInventoryItem(shulkerSlot);
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.WAIT_SHULKER_OPEN;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT_SHULKER_OPEN) {
            AbstractContainerMenu waitingShulkerMenu = AutoSell.minecraft.player.containerMenu;
            boolean containerOpen = AutoSell.minecraft.screen instanceof AbstractContainerScreen
               && waitingShulkerMenu != null
               && waitingShulkerMenu != AutoSell.minecraft.player.inventoryMenu
               && waitingShulkerMenu.slots.size() >= 27;
            if (containerOpen) {
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.TAKE_FROM_SHULKER;
               return;
            }

            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis >= configuredTimeout(SHULKER_OPEN_TIMEOUT_KEY, DEFAULT_SHULKER_OPEN_TIMEOUT_MILLIS)) {
               AutoSell.currentStage = AutoSell.Stage.OPEN_SHULKER;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.TAKE_FROM_SHULKER) {
            AbstractContainerMenu takeShulkerMenu = AutoSell.minecraft.player.containerMenu;
            if (takeShulkerMenu != null
               && takeShulkerMenu != AutoSell.minecraft.player.inventoryMenu
               && takeShulkerMenu.slots.size() >= 27) {
               if (AutoSell.isActionDelayPending(randomizedConfiguredDelay(SHULKER_TAKE_DELAY_KEY, 375, 225))) {
                  return;
               }

               int unusedShulkerSlotLimit = 27;
               int containerSlots = Math.min(27, takeShulkerMenu.slots.size());
               boolean itemMoved = false;

               for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
                  ItemStack stack = takeShulkerMenu.getSlot(slotIndex).getItem();
                  if (!stack.isEmpty()) {
                     AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
                     if (target != null && !AutoSell.skippedItemKeys.contains(target.itemKey)) {
                        AutoSell.minecraft
                           .gameMode
                           .handleInventoryMouseClick(
                              takeShulkerMenu.containerId, slotIndex, 0, ClickType.QUICK_MOVE, AutoSell.minecraft.player
                           );
                        itemMoved = true;
                        AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                        return;
                     }
                  }
               }

               if (!itemMoved) {
                  AutoSell.minecraft.player.closeContainer();
                  AutoSell.shulkerInventorySlot = -1;
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                  AutoSell.currentStage = AutoSell.Stage.OPEN_SHULKER;
                  return;
               }

               return;
            }

            AutoSell.currentStage = AutoSell.Stage.OPEN_SHULKER;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SPLIT_ITEM) {
            debug("SPLIT_ITEM вход search='" + AutoSell.targetItemKey + "'");
            if (AutoSell.targetItemKey == null) {
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            AutoSell.TargetResult splitSourceTarget = AutoSell.findNextTarget();
            if (splitSourceTarget != null) {
               AutoSell.currentTargetStack = splitSourceTarget.itemStack;
            }

            int listingCount = AutoSell.getConfiguredListingCount(AutoSell.targetItemKey);
            if (AutoSell.currentTargetStack.getCount() <= listingCount) {
               AutoSell.currentStage = AutoSell.Stage.SEARCH;
               return;
            }

            if (!AutoSell.minecraft.player.containerMenu.getCarried().isEmpty()) {
               return;
            }

            for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
               ItemStack stack = AutoSell.minecraft.player.getInventory().getItem(inventorySlot);
               if (!stack.isEmpty() && stack.getCount() > listingCount) {
                  AutoSell.TargetResult splitInventoryTarget = sg.AutoSellItemClassifier.classify(stack);
                  if (splitInventoryTarget != null && splitInventoryTarget.itemKey.equals(AutoSell.targetItemKey)) {
                     AutoSell.splitStackToCount(inventorySlot, listingCount);
                     AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                     AutoSell.currentStage = AutoSell.Stage.WAIT_SPLIT;
                     return;
                  }
               }
            }

            AutoSell.currentStage = AutoSell.Stage.SEARCH;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT_SPLIT) {
            if (AutoSell.isStackSplitActive()) {
               AutoSell.tickStackSplit();
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               return;
            }

            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis >= configuredStageDelay(STACK_SPLIT_WAIT_KEY, 500) + AutoSell.getActionExtraMillis()) {
               AutoSell.currentStage = AutoSell.Stage.SEARCH;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SEARCH) {
            AutoSell.closeContainer();
            AutoSell.TargetResult target = AutoSell.findNextTarget();
            if (target == null) {
               AutoSell.clearCurrentTarget();
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.WAIT;
               return;
            }

            AutoSell.currentTargetStack = target.itemStack;
            AutoSell.targetItemKey = target.itemKey;
            AutoSell.targetRequiresPagination = target.requiresSearchPagination;
            if (AutoSell.isActionDelayPending(configuredStageDelay(SEARCH_DELAY_KEY, 700))) {
               return;
            }

            debug("SEARCH предмет='" + AutoSell.targetItemKey + "' fixed=" + AutoSell.isFixedPriceMode() + " cached=" + AutoSell.sellPriceCache.containsKey(AutoSell.targetItemKey));
            if (AutoSell.isFixedPriceMode()) {
               int fixedPrice = AutoSell.getFixedSellUnitPrice(AutoSell.targetItemKey);
               if (fixedPrice > 0) {
                  AutoSell.targetUnitPrice = fixedPrice;
                  AutoSell.currentStage = AutoSell.Stage.SELL;
               } else {
                  AutoSell.skippedItemKeys.add(AutoSell.targetItemKey);
                  AutoSell.clearCurrentTarget();
                  AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               }

               return;
            }

            if (!AutoSell.sellPriceCache.containsKey(AutoSell.targetItemKey)) {
               if (AutoSell.isArmorKey(AutoSell.targetItemKey) && !AutoSell.armorScanComplete) {
                  AutoSell.armorSearchSent = false;
                  AutoSell.armorPagesScanned = 0;
                  AutoSell.armorUnitPriceSamples.clear();
                  AutoSell.currentStage = AutoSell.Stage.ARMOR_SCAN;
                  return;
               }

               if (AutoSell.isArmorKey(AutoSell.targetItemKey) && AutoSell.armorScanComplete) {
                  AutoSell.skippedItemKeys.add(AutoSell.targetItemKey);
                  AutoSell.clearCurrentTarget();
                  AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
                  return;
               }

               if (AutoSell.isSwordKey(AutoSell.targetItemKey) && !AutoSell.swordScanComplete) {
                  AutoSell.swordSearchSent = false;
                  AutoSell.swordPagesScanned = 0;
                  AutoSell.swordUnitPriceSamples.clear();
                  AutoSell.currentStage = AutoSell.Stage.SWORD_SCAN;
                  return;
               }

               if (AutoSell.isSwordKey(AutoSell.targetItemKey) && AutoSell.swordScanComplete) {
                  AutoSell.skippedItemKeys.add(AutoSell.targetItemKey);
                  AutoSell.clearCurrentTarget();
                  AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
                  return;
               }

               AutoSell.minecraft.player.connection.sendCommand("ah search " + AutoSell.targetItemKey);
               AutoSell.paginationAttempts = 0;
               AutoSell.currentStage = AutoSell.Stage.WAIT_CONTAINER;
            } else {
               AutoSell.targetUnitPrice = AutoSell.sellPriceCache.get(AutoSell.targetItemKey);
               AutoSell.currentStage = AutoSell.Stage.SELL;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT_CONTAINER) {
            if (!(AutoSell.minecraft.screen instanceof ContainerScreen)) {
               if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis >= configuredStageDelay(CONTAINER_WAIT_KEY, 1000) + AutoSell.getActionExtraMillis()) {
                  AutoSell.minecraft.player.connection.sendCommand("ah search " + AutoSell.targetItemKey);
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               }

               return;
            }

            AutoSell.TargetResult target = AutoSell.findNextTarget();
            if (target != null && target.requiresSearchPagination) {
               AutoSell.currentStage = AutoSell.Stage.PAGINATE_SEARCH;
            } else {
               AutoSell.currentStage = AutoSell.Stage.PARSE_PRICE;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.PAGINATE_SEARCH) {
            if (!(AutoSell.minecraft.player.containerMenu instanceof ChestMenu)) {
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            if (AutoSell.isActionDelayPending(configuredStageDelay(SEARCH_PAGINATION_DELAY_KEY, 500))) {
               return;
            }

            if (AutoSell.hasPaginatedTargetOnPage(AutoSell.targetItemKey)) {
               AutoSell.paginationAttempts = 0;
               AutoSell.currentStage = AutoSell.Stage.PARSE_PRICE;
               return;
            }

            if (AutoSell.paginationAttempts < 10 && AutoSell.hasNextSearchPage()) {
               AutoSell.clickNextSearchPage();
               AutoSell.paginationAttempts++;
               return;
            }

            AutoSell.skippedItemKeys.add(AutoSell.targetItemKey);
            AutoSell.paginationAttempts = 0;
            AutoSell.closeContainer();
            AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.PARSE_PRICE) {
            if (AutoSell.repriceAttempts == 0 && AutoSell.findNextTarget() == null) {
               debug(LOST_PRICE_TARGET_DEBUG_MESSAGE);
               AutoSell.clearCurrentTarget();
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.WAIT;
               AutoSell.previousLowestUnitPrice = LOST_TARGET_PREVIOUS_PRICE;
               return;
            }

            if (AutoSell.repriceAttempts == 0 && AutoSell.freshPriceStep < 3) {
               if (AutoSell.freshPriceStep == 0) {
                  if (AutoSell.isActionDelayPending(configuredStageDelay(FIRST_PRICE_REFRESH_DELAY_KEY, 1000))) {
                     return;
                  }

                  AutoSell.refreshAuction();
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                  AutoSell.freshPriceStep = 1;
                  return;
               }

               if (AutoSell.freshPriceStep == 1) {
                  if (AutoSell.isActionDelayPending(configuredStageDelay(SECOND_PRICE_REFRESH_DELAY_KEY, 1000))) {
                     return;
                  }

                  AutoSell.freshPriceStep = 3;
               }
            }

            dumpAuctionPage(AutoSell.targetItemKey);
            long[] lowestPrices = AutoSell.findTwoLowestUnitPrices(AutoSell.targetItemKey);
            long lowestPrice = AutoSell.rejectLowOutlierPrice(lowestPrices[0], lowestPrices[1]);
            debug(
               "PARSE_PRICE: mins=["
                  + lowestPrices[0]
                  + ","
                  + lowestPrices[1]
                  + "] lowest="
                  + lowestPrice
                  + " freshStage="
                  + AutoSell.freshPriceStep
                  + " reprice="
                  + AutoSell.repriceAttempts
            );
            if (lowestPrice <= 0L) {
               if (AutoSell.repriceAttempts <= 0) {
                  debug("PARSE_PRICE: lowest<=0 (цена не спарсилась) -> SKIP '" + AutoSell.targetItemKey + "'");
                  AutoSell.skippedItemKeys.add(AutoSell.targetItemKey);
                  AutoSell.clearCurrentTarget();
                  AutoSell.closeContainer();
                  AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
                  return;
               }

               long elapsedMillis = System.currentTimeMillis() - AutoSell.actionStartedAtMillis;
               if (elapsedMillis < configuredTimeout(REPRICE_TIMEOUT_KEY, DEFAULT_REPRICE_TIMEOUT_MILLIS)) {
                  return;
               }

               if (AutoSell.previousLowestUnitPrice <= 0L) {
                  debug(NO_REPRICE_FALLBACK_DEBUG_MESSAGE);
                  AutoSell.repriceAttempts = 0;
                  AutoSell.previousLowestUnitPrice = NO_REPRICE_FALLBACK_PRICE;
                  AutoSell.closeContainer();
                  AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
                  return;
               }

               lowestPrice = AutoSell.previousLowestUnitPrice;
            }

            long buyPrice = sg.AutoBuyItemSettings.getPrice(AutoSell.targetItemKey);
            debug(
               "PARSE_PRICE: buyPrice="
                  + buyPrice
                  + " lowest="
                  + lowestPrice
                  + (buyPrice > 0L ? " половина=" + buyPrice * BUY_PRICE_DEBUG_FRACTION : "")
            );
            if (buyPrice > 0L && lowestPrice < buyPrice * BUY_PRICE_REFRESH_THRESHOLD_RATIO && AutoSell.repriceAttempts < 3) {
               if (AutoSell.isActionDelayPending(configuredStageDelay(REPRICE_REFRESH_DELAY_KEY, 900))) {
                  return;
               }

               AutoSell.previousLowestUnitPrice = lowestPrice;
               AutoSell.refreshAuction();
               AutoSell.repriceAttempts++;
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               return;
            }

            if (buyPrice > 0L && lowestPrice < buyPrice * BUY_PRICE_SKIP_THRESHOLD_RATIO) {
               debug("PARSE_PRICE: цена<50% покупки после 3 рефрешей -> SKIP '" + AutoSell.targetItemKey + "'");
               AutoSell.repriceAttempts = 0;
               AutoSell.previousLowestUnitPrice = SKIPPED_PREVIOUS_PRICE;
               ClientChat.send("Цена на " + AutoSell.targetItemKey + " меньше на 50% чем цена покупки, продам позже");
               AutoSell.skippedItemKeys.add(AutoSell.targetItemKey);
               AutoSell.clearCurrentTarget();
               AutoSell.closeContainer();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            AutoSell.repriceAttempts = 0;
            AutoSell.previousLowestUnitPrice = COMPLETED_PREVIOUS_PRICE;
            long sellUnitPrice = adjustSellUnitPrice(lowestPrice);
            AutoSell.targetUnitPrice = sellUnitPrice;
            AutoSell.sellPriceCache.put(AutoSell.targetItemKey, AutoSell.targetUnitPrice);
            debug("PARSE_PRICE: '" + AutoSell.targetItemKey + "' цена_1=" + AutoSell.targetUnitPrice + " -> SELL");
            AutoSell.closeContainer();
            AutoSell.currentStage = AutoSell.Stage.SELL;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.ARMOR_SCAN) {
            if (!AutoSell.armorSearchSent) {
               if (AutoSell.isActionDelayPending(configuredStageDelay(ARMOR_SEARCH_DELAY_KEY, 700))) {
                  return;
               }

               AutoSell.minecraft.player.connection.sendCommand(ARMOR_SEARCH_COMMAND);
               AutoSell.armorSearchSent = true;
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               return;
            }

            if (!(AutoSell.minecraft.player.containerMenu instanceof ChestMenu)) {
               if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis >= configuredTimeout(ARMOR_SEARCH_TIMEOUT_KEY, DEFAULT_ARMOR_SEARCH_TIMEOUT_MILLIS)) {
                  AutoSell.minecraft.player.connection.sendCommand(ARMOR_SEARCH_RETRY_COMMAND);
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               }

               return;
            }

            if (AutoSell.isActionDelayPending(configuredMillis(ARMOR_PAGE_DELAY_KEY, DEFAULT_ARMOR_PAGE_DELAY_MILLIS))) {
               return;
            }

            AutoSell.sampleArmorUnitPrices();
            AutoSell.armorPagesScanned++;
            if (AutoSell.armorPagesScanned < 5) {
               AutoSell.clickArmorNextPage();
               return;
            }

            AutoSell.armorScanComplete = true;

            for (String armorPrefix : AutoSell.armorNamePrefixes) {
               for (String enchantmentSuffix : new String[]{PROTECTION_4_ARMOR_SUFFIX, PROTECTION_5_ARMOR_SUFFIX}) {
                  String itemKey = armorPrefix + enchantmentSuffix;
                  long averagePrice = AutoSell.averageNearMinimumPrice(AutoSell.armorUnitPriceSamples.get(itemKey));
                  if (averagePrice > 0L) {
                     long adjustedPrice = adjustSellUnitPrice(averagePrice);
                     AutoSell.sellPriceCache.put(itemKey, adjustedPrice);
                  }
               }
            }

            AutoSell.closeContainer();
            AutoSell.currentStage = AutoSell.Stage.SEARCH;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SWORD_SCAN) {
            if (!AutoSell.swordSearchSent) {
               if (AutoSell.isActionDelayPending(configuredStageDelay(SWORD_SEARCH_DELAY_KEY, 700))) {
                  return;
               }

               AutoSell.minecraft.player.connection.sendCommand(SWORD_SEARCH_COMMAND);
               AutoSell.swordSearchSent = true;
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               return;
            }

            if (!(AutoSell.minecraft.player.containerMenu instanceof ChestMenu)) {
               if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis >= configuredTimeout(SWORD_SEARCH_TIMEOUT_KEY, DEFAULT_SWORD_SEARCH_TIMEOUT_MILLIS)) {
                  AutoSell.minecraft.player.connection.sendCommand(SWORD_SEARCH_RETRY_COMMAND);
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               }

               return;
            }

            if (AutoSell.isActionDelayPending(configuredMillis(SWORD_PAGE_DELAY_KEY, DEFAULT_SWORD_PAGE_DELAY_MILLIS))) {
               return;
            }

            AutoSell.sampleSwordUnitPrices();
            AutoSell.swordPagesScanned++;
            if (AutoSell.swordPagesScanned < 5) {
               AutoSell.clickSwordNextPage();
               return;
            }

            AutoSell.swordScanComplete = true;
            long averagePrice = AutoSell.averageNearMinimumPrice(AutoSell.swordUnitPriceSamples);
            if (averagePrice > 0L) {
               long adjustedPrice = adjustSellUnitPrice(averagePrice);
               AutoSell.sellPriceCache.put(SWORD_PRICE_CACHE_KEY, adjustedPrice);
            }

            AutoSell.closeContainer();
            AutoSell.currentStage = AutoSell.Stage.SEARCH;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SELL) {
            if (AutoSell.isActionDelayPending(getSellDelay())) {
               return;
            }

            debug("SELL вход, цена_1=" + AutoSell.targetUnitPrice + " предмет='" + AutoSell.targetItemKey + "'");
            AutoSell.TargetResult target = AutoSell.findNextTarget();
            if (target == null) {
               debug(LOST_SELL_TARGET_DEBUG_MESSAGE);
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            AutoSell.currentTargetStack = target.itemStack;
            if (AutoSell.currentTargetStack.isEmpty()) {
               debug(EMPTY_SELL_STACK_DEBUG_MESSAGE);
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            int configuredCount = AutoSell.getConfiguredListingCount(AutoSell.targetItemKey);
            if (configuredCount < 1) {
               configuredCount = 1;
            }

            int totalAvailable = countInventoryItems(AutoSell.targetItemKey);
            if (totalAvailable < 1) {
               debug(EMPTY_SELL_INVENTORY_DEBUG_MESSAGE);
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            int listingCount = totalAvailable >= configuredCount
               ? configuredCount
               : totalAvailable;
            AutoSell.listingItemCount = listingCount;
            long unitPrice = AutoSell.targetUnitPrice;
            if (unitPrice < 1L) {
               unitPrice = 1L;
            }

            long listingPrice = unitPrice * listingCount;
            if (listingPrice < 1L) {
               listingPrice = 1L;
            }

            AutoSell.listedGuiSlots.clear();
            debug(
               "SELL -> 'ah sellgui "
                  + listingPrice
                  + "' (slotSize="
                  + listingCount
                  + " totalHave="
                  + totalAvailable
                  + ")"
            );
            AutoSell.minecraft.player.connection.sendCommand("ah sellgui " + listingPrice);
            AutoSell.actionStartedAtMillis = System.currentTimeMillis();
            AutoSell.currentStage = AutoSell.Stage.WAIT_SELLGUI_OPEN;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT_SELLGUI_OPEN) {
            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis > configuredTimeout(SELL_GUI_OPEN_TIMEOUT_KEY, DEFAULT_SELL_GUI_OPEN_TIMEOUT_MILLIS)) {
               debug(
                  "WAIT_SELLGUI_OPEN: таймаут 5с, GUI не открылось -> FIND_ITEM. экран="
                     + (AutoSell.minecraft.screen == null ? MISSING_SELL_SCREEN_DEBUG_LABEL : AutoSell.minecraft.screen.getClass().getSimpleName())
                     + " title='"
                     + (AutoSell.minecraft.screen == null ? "" : AutoSell.minecraft.screen.getTitle().getString())
                     + "'"
               );
               AutoSell.closeContainer();
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            if (isSellGuiOpen()) {
               debug(OPENED_SELL_GUI_DEBUG_MESSAGE);
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.SELLGUI_DELAY;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SELLGUI_DELAY) {
            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis < SELL_GUI_INITIAL_DELAY_MILLIS + AutoSell.getActionExtraMillis()) {
               return;
            }

            if (!isSellGuiOpen()) {
               debug(CLOSED_SELL_GUI_DEBUG_MESSAGE);
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            int emptyListingSlots = countEmptyListingSlots();
            debug("SELLGUI_DELAY: пустых слотов в GUI=" + emptyListingSlots);
            if (emptyListingSlots >= 1) {
               AutoSell.currentStage = AutoSell.Stage.SELLGUI_PLACE;
            } else {
               debug(FULL_SELL_GUI_DEBUG_MESSAGE);
               AutoSell.closeContainer();
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.SELLGUI_AFK;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SELLGUI_PLACE) {
            boolean placementActive = AutoSell.guiPlacement.active;
            if (!placementActive && AutoSell.isActionDelayPending(randomizedConfiguredDelay(SELL_GUI_PLACE_DELAY_KEY, 200, 80))) {
               return;
            }

            if (!isSellGuiOpen()) {
               debug(CLOSED_PLACEMENT_GUI_DEBUG_MESSAGE);
               AutoSell.guiPlacement.reset();
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            int totalAvailable = countInventoryItems(AutoSell.targetItemKey);
            int listingCount = AutoSell.listingItemCount;
            if (placementActive || totalAvailable >= listingCount && listingCount >= 1) {
               AutoSellWorkflow.Place placementResult = placeListing(AutoSell.targetItemKey, listingCount);
               if (placementResult == AutoSellWorkflow.Place.BUSY) {
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                  return;
               }

               boolean placed = placementResult == AutoSellWorkflow.Place.DONE;
               if (placed) {
                  int listedCount = AutoSell.listingCountsByKey.getOrDefault(AutoSell.targetItemKey, 0) + 1;
                  AutoSell.listingCountsByKey.put(AutoSell.targetItemKey, listedCount);
                  debug("SELLGUI_PLACE: выложен слот x" + listingCount + ", всего по '" + AutoSell.targetItemKey + "'=" + listedCount);
                  if (listedCount >= AutoSell.repriceThreshold) {
                     debug("SELLGUI_PLACE: достигнут лимит " + AutoSell.repriceThreshold + " -> CONFIRM+пересчёт");
                     AutoSell.sellPriceCache.remove(AutoSell.targetItemKey);
                     AutoSell.skippedItemKeys.remove(AutoSell.targetItemKey);
                     AutoSell.freshPriceStep = 0;
                     if (AutoSell.isArmorKey(AutoSell.targetItemKey)) {
                        AutoSell.armorScanComplete = false;
                     }

                     if (AutoSell.isSwordKey(AutoSell.targetItemKey)) {
                        AutoSell.swordScanComplete = false;
                     }

                     AutoSell.listingCountsByKey.put(AutoSell.targetItemKey, 0);
                     AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                     AutoSell.currentStage = AutoSell.Stage.SELLGUI_CONFIRM;
                  }

                  return;
               }

               if (reclaimUnderfilledListing(listingCount)) {
                  AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                  return;
               }

               debug(PLACEMENT_FINISHED_DEBUG_MESSAGE);
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.SELLGUI_CONFIRM;
               return;
            }

            debug("SELLGUI_PLACE: осталось " + totalAvailable + " < slotSize " + listingCount + " -> CONFIRM");
            AutoSell.actionStartedAtMillis = System.currentTimeMillis();
            AutoSell.currentStage = AutoSell.Stage.SELLGUI_CONFIRM;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SELLGUI_CONFIRM) {
            if (AutoSell.isActionDelayPending(randomizedConfiguredDelay(SELL_GUI_CONFIRM_DELAY_KEY, 220, 80))) {
               return;
            }

            if (!isSellGuiOpen()) {
               debug(CLOSED_CONFIRMATION_GUI_DEBUG_MESSAGE);
               resumeSellingIfItemsRemain();
               return;
            }

            int confirmationSlot = findConfirmationSlot();
            if (confirmationSlot == -1) {
               debug(MISSING_CONFIRMATION_DEBUG_MESSAGE);
               ClientChat.send(MISSING_CONFIRMATION_CHAT_MESSAGE);
               AutoSell.closeContainer();
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            debug("SELLGUI_CONFIRM: клик по бумаге в слоте " + confirmationSlot);
            AutoSell.minecraft
               .gameMode
               .handleInventoryMouseClick(
                  ((ChestMenu)AutoSell.minecraft.player.containerMenu).containerId, confirmationSlot, 0, ClickType.PICKUP, AutoSell.minecraft.player
               );
            resumeSellingIfItemsRemain();
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.SELLGUI_AFK) {
            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis < configuredTimeout(FULL_GUI_AFK_TIMEOUT_KEY, DEFAULT_FULL_GUI_AFK_TIMEOUT_MILLIS)) {
               return;
            }

            AutoSell.minecraft.player.connection.sendCommand("ah " + BotSessionManager.getInstance().getCurrentAccountName());
            AutoSell.actionStartedAtMillis = System.currentTimeMillis();
            AutoSell.currentStage = AutoSell.Stage.OPEN_AH;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT) {
            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis < configuredTimeout(AUCTION_RECHECK_WAIT_KEY, DEFAULT_AUCTION_RECHECK_WAIT_MILLIS)) {
               return;
            }

            AutoSell.minecraft.player.connection.sendCommand("ah " + BotSessionManager.getInstance().getCurrentAccountName());
            AutoSell.actionStartedAtMillis = System.currentTimeMillis();
            AutoSell.currentStage = AutoSell.Stage.OPEN_AH;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.OPEN_AH) {
            if (AutoSell.minecraft.screen instanceof ContainerScreen) {
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.currentStage = AutoSell.Stage.WAIT_AH_LOAD;
               return;
            }

            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis > configuredTimeout(OWN_AUCTION_OPEN_TIMEOUT_KEY, DEFAULT_OWN_AUCTION_OPEN_TIMEOUT_MILLIS)) {
               AutoSell.clearCurrentTarget();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT_AH_LOAD) {
            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis < configuredStageDelay(OWN_AUCTION_LOAD_WAIT_KEY, 1000) + AutoSell.getActionExtraMillis()) {
               return;
            }

            AutoSell.currentStage = AutoSell.Stage.TAKE_ITEMS;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.TAKE_ITEMS) {
            if (AutoSell.minecraft.player.containerMenu instanceof ChestMenu ownAuctionMenu) {
               if (AutoSell.auctionTakeTimer.hasElapsed(randomizedConfiguredDelay(OWN_AUCTION_TAKE_DELAY_KEY, 360, 210), true)) {
                  boolean auctionEmpty = true;
                  int containerSlots = Math.min(ownAuctionMenu.slots.size() - 36, 19);
                  if (containerSlots < 0) {
                     containerSlots = 0;
                  }

                  for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
                     ItemStack stack = ownAuctionMenu.getSlot(slotIndex).getItem();
                     if (!stack.isEmpty() && !isAuctionDecoration(stack)) {
                        auctionEmpty = false;
                        AutoSell.minecraft
                           .gameMode
                           .handleInventoryMouseClick(
                              ownAuctionMenu.containerId, slotIndex, 0, ClickType.QUICK_MOVE, AutoSell.minecraft.player
                           );
                        return;
                     }
                  }

                  if (auctionEmpty) {
                     boolean noInventoryTarget = AutoSell.findNextTarget() == null;
                     boolean noShulkerTarget = !AutoSell.shouldUnpackShulkers() || AutoSell.findSellableShulkerSlot() == -1;
                     if (noInventoryTarget && noShulkerTarget) {
                        AutoSell.minecraft.player.closeContainer();
                        ClientChat.send(NOTHING_TO_SELL_CHAT_MESSAGE);
                        BotSessionManager.getInstance().revokeCurrentModule(AutoSell.instance.get());
                        AutoSell.currentStage = AutoSell.Stage.DONE;
                        return;
                     }

                     AutoSell.minecraft.player.closeContainer();
                     AutoSell.actionStartedAtMillis = System.currentTimeMillis();
                     AutoSell.currentStage = AutoSell.Stage.WAIT_AFTER_CLOSE;
                  }
               }

               return;
            }

            AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.WAIT_AFTER_CLOSE) {
            if (System.currentTimeMillis() - AutoSell.actionStartedAtMillis < configuredStageDelay(AFTER_CLOSE_WAIT_KEY, 1000) + AutoSell.getActionExtraMillis()) {
               return;
            }

            if (AutoSell.minecraft.player.containerMenu instanceof ChestMenu) {
               AutoSell.actionStartedAtMillis = System.currentTimeMillis();
               AutoSell.minecraft.player.closeContainer();
               return;
            }

            if (AutoSell.minecraft.player != null) {
               AutoSell.rotationStartedAtMillis = System.currentTimeMillis();
               AutoSell.rotationDurationMillis = 1300 + AutoSell.random.nextInt(701);
               AutoSell.rotationStartYaw = AutoSell.minecraft.player.getYRot();
               AutoSell.rotationStartPitch = AutoSell.minecraft.player.getXRot();
               float yawDelta = MIN_ROTATION_YAW_DELTA + AutoSell.random.nextFloat() * ROTATION_YAW_DELTA_RANGE;
               float yawDirection = AutoSell.random.nextBoolean() ? 1.0F : NEGATIVE_YAW_DIRECTION;
               AutoSell.rotationTargetYaw = AutoSell.rotationStartYaw + yawDelta * yawDirection;
               float pitchDelta = MIN_ROTATION_PITCH_DELTA + AutoSell.random.nextFloat() * ROTATION_PITCH_DELTA_RANGE;
               float pitchDirection = AutoSell.random.nextBoolean() ? 1.0F : NEGATIVE_PITCH_DIRECTION;
               float upwardPitchSpace = MAX_PITCH_FOR_UPWARD_SPACE - AutoSell.rotationStartPitch;
               float downwardPitchSpace = AutoSell.rotationStartPitch + MAX_PITCH_FOR_DOWNWARD_SPACE;
               float availablePitchSpace = pitchDirection > 0.0F ? upwardPitchSpace : downwardPitchSpace;
               if (availablePitchSpace < pitchDelta) {
                  pitchDirection = -pitchDirection;
               }

               float targetPitch = AutoSell.rotationStartPitch + pitchDelta * pitchDirection;
               if (targetPitch > MAX_TARGET_PITCH) {
                  targetPitch = CLAMPED_MAX_TARGET_PITCH;
               }

               if (targetPitch < MIN_TARGET_PITCH) {
                  targetPitch = CLAMPED_MIN_TARGET_PITCH;
               }

               AutoSell.rotationTargetPitch = targetPitch;
               AutoSell.currentStage = AutoSell.Stage.ROTATE;
            } else {
               AutoSell.resetWorkflow();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.ROTATE) {
            if (AutoSell.minecraft.player == null) {
               AutoSell.resetWorkflow();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
               return;
            }

            long rotationElapsedMillis = System.currentTimeMillis() - AutoSell.rotationStartedAtMillis;
            float rotationDurationMillis = AutoSell.rotationDurationMillis <= 0L ? 1.0F : (float)AutoSell.rotationDurationMillis;
            float rotationProgress = (float)rotationElapsedMillis / rotationDurationMillis;
            if (rotationProgress > 1.0F) {
               rotationProgress = 1.0F;
            }

            float easedProgress = 1.0F
               - (1.0F - rotationProgress) * (1.0F - rotationProgress) * (1.0F - rotationProgress);
            float yaw = AutoSell.rotationStartYaw + (AutoSell.rotationTargetYaw - AutoSell.rotationStartYaw) * easedProgress;
            float pitch = AutoSell.rotationStartPitch + (AutoSell.rotationTargetPitch - AutoSell.rotationStartPitch) * easedProgress;
            AutoSell.minecraft.player.setYRot(yaw);
            AutoSell.minecraft.player.setXRot(pitch);
            if (rotationProgress >= 1.0F) {
               AutoSell.resetWorkflow();
               AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
            }

            return;
         }

         if (AutoSell.currentStage == AutoSell.Stage.DONE) {
            if (AutoSell.isActionDelayPending(configuredStageDelay(DONE_DELAY_KEY, 500))) {
               return;
            }

            debug(DONE_WAIT_DEBUG_MESSAGE);
            AutoSell.actionStartedAtMillis = System.currentTimeMillis();
            AutoSell.currentStage = AutoSell.Stage.WAIT;
            return;
         }
      } catch (Throwable workflowFailure) {
         debug("ОШИБКА в okay(): " + workflowFailure);
         System.out.println("[AutoSell] ошибка в okay(): " + workflowFailure);
         workflowFailure.printStackTrace();
         AutoSell.clearCurrentTarget();
         AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
      }
   }

   public static void onItemBought() {
      if (AutoSell.currentStage == AutoSell.Stage.WAIT || AutoSell.currentStage == AutoSell.Stage.SELLGUI_AFK) {
         debug(ITEM_BOUGHT_DEBUG_MESSAGE);
         AutoSell.closeContainer();
         AutoSell.clearCurrentTarget();
         AutoSell.actionStartedAtMillis = System.currentTimeMillis();
         AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
      }
   }

   private static void dumpAuctionPage(String itemKey) {
      if (debugLogging) {
         if (!(AutoSell.minecraft.player.containerMenu instanceof ChestMenu menu)) {
            debug("DUMP: контейнер не ChestMenu (" + AutoSell.minecraft.player.containerMenu.getClass().getSimpleName() + ")");
         } else {
            debug("DUMP ищем='" + itemKey + "' слотов=" + menu.slots.size());
            int shownSlots = 0;

            for (Slot slot : menu.slots) {
               if (slot.index <= 44) {
                  ItemStack stack = slot.getItem();
                  if (!stack.isEmpty()) {
                     if (shownSlots >= 12) {
                        break;
                     }

                     String displayName = stack.getDisplayName().getString();
                     AutoSell.TargetResult target = sg.AutoSellItemClassifier.classify(stack);
                     String classifiedKey = target == null ? UNCLASSIFIED_AUCTION_DEBUG_LABEL : target.itemKey;
                     String serializedComponents = BritvaClient.getStackComponentsText(stack);
                     long listingPrice = BritvaClient.parseAuctionPrice(serializedComponents);
                     boolean matches = target != null
                        && itemKey.equals(target.itemKey);
                     debug(
                        "  ["
                           + slot.index
                           + "] '"
                           + displayName
                           + "' resolve="
                           + classifiedKey
                           + " match="
                           + matches
                           + " price="
                           + listingPrice
                           + " cnt="
                           + stack.getCount()
                     );
                     shownSlots++;
                  }
               }
            }

            if (shownSlots == 0) {
               debug(EMPTY_AUCTION_DEBUG_MESSAGE);
            }
         }
      }
   }

   private static int parseIntegerSetting(String text, int fallback) {
      if (text == null) {
         return fallback;
      }

      text = text.replaceAll(INTEGER_SETTING_SEPARATOR_PATTERN, "").trim();
      if (text.isEmpty()) {
         return fallback;
      }

      try {
         return Integer.parseInt(text);
      } catch (Exception parseFailure) {
         return fallback;
      }
   }

   private static long configuredMillis(String key, long fallbackMillis) {
      return timingConfig().longValue(TIMING_CONFIG_MODULE, key, fallbackMillis);
   }

   private static AutoSellWorkflow.Place finishPlacement(ChestMenu menu, int listingCount) {
      int destinationSlot = AutoSell.guiPlacement.destinationSlot;
      AutoSell.guiPlacement.reset();
      int placedCount = destinationSlot >= 0 && destinationSlot < menu.slots.size()
         ? menu.getSlot(destinationSlot).getItem().getCount()
         : 0;
      debug("place(multi): guiSlotNow=" + placedCount + " (ожидали " + listingCount + ")");
      return placedCount >= listingCount ? AutoSellWorkflow.Place.DONE : AutoSellWorkflow.Place.FAILED;
   }

   private static int countEmptyListingSlots() {
      if (AutoSell.minecraft.player.containerMenu instanceof ChestMenu menu) {
         int containerSlots = menu.slots.size() - 36;
         if (containerSlots < 0) {
            containerSlots = 0;
         }

         int emptySlots = 0;

         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            if (menu.getSlot(slotIndex).getItem().isEmpty()) {
               emptySlots++;
            }
         }

         return emptySlots;
      } else {
         return 0;
      }
   }

   private static int inventoryToMenuSlot(ChestMenu menu, int inventorySlot) {
      int containerSlots = menu.slots.size() - 36;
      if (containerSlots < 0) {
         return -1;
      } else {
         return inventorySlot >= 9
            ? containerSlots + (inventorySlot - 9)
            : containerSlots + 27 + inventorySlot;
      }
   }

   private static int findConfirmationSlot() {
      if (AutoSell.minecraft.player.containerMenu instanceof ChestMenu menu) {
         int containerSlots = menu.slots.size() - 36;
         if (containerSlots < 0) {
            containerSlots = 0;
         }

         boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
         if (resourcePackAccepted) {
            for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
               ItemStack stack = menu.getSlot(slotIndex).getItem();
               if (!stack.isEmpty() && stack.getItem() == Items.PAPER) {
                  String displayName = stack.getDisplayName().getString();
                  if (displayName != null && displayName.contains(PAPER_CONFIRMATION_FRAGMENT)) {
                     return slotIndex;
                  }
               }
            }
         } else {
            for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
               ItemStack stack = menu.getSlot(slotIndex).getItem();
               if (!stack.isEmpty() && stack.getItem() == Items.LIME_DYE) {
                  String displayName = stack.getDisplayName().getString();
                  if (displayName != null && displayName.contains(DYE_CONFIRMATION_FRAGMENT)) {
                     return slotIndex;
                  }
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private static int randomizedConfiguredDelay(String key, int baseDelayMillis, int jitterMillis) {
      return randomizedDelay((int)configuredMillis(key, (long)baseDelayMillis), (int)timingConfig().jitterValue(CLICK_JITTER_CONFIG_MODULE, key, jitterMillis));
   }

   private static long extraDelayMillis() {
      return timingConfig().rangeValue(EXTRA_DELAY_CONFIG_MODULE, EXTRA_DELAY_KEY, DEFAULT_MIN_EXTRA_DELAY_MILLIS, DEFAULT_MAX_EXTRA_DELAY_MILLIS);
   }

   private static int getStageDelayWithPositiveJitter(int baseDelayMillis) {
      if (AutoSell.delayJitterStage != AutoSell.currentStage) {
         AutoSell.delayJitterStage = AutoSell.currentStage;
         AutoSell.stageDelayOffsetMillis = random.nextInt(51) + extraDelayMillis();
      }

      long delayMillis = baseDelayMillis + AutoSell.stageDelayOffsetMillis;
      return delayMillis < 0L ? 0 : (int)delayMillis;
   }

   private static boolean isSellGuiOpen() {
      if (!(AutoSell.minecraft.screen instanceof ContainerScreen)) {
         return false;
      }

      try {
         String title = AutoSell.minecraft.screen.getTitle().getString();
         return title != null && title.contains(SELL_GUI_TITLE_FRAGMENT);
      } catch (Throwable titleFailure) {
         return false;
      }
   }

   private static long configuredTimeout(String key, long fallbackMillis) {
      return addStageTimeoutJitter(configuredMillis(key, fallbackMillis));
   }

   private static int randomizedDelay(int baseDelayMillis, int jitterMillis) {
      int jitter = random.nextInt(jitterMillis * 2 + 1) - jitterMillis;
      long delayMillis = baseDelayMillis + jitter + extraDelayMillis();
      return delayMillis < 0L ? 0 : (int)delayMillis;
   }

   private static int getConfiguredStageDelay(int baseDelayMillis) {
      if (AutoSell.delayJitterStage != AutoSell.currentStage) {
         AutoSell.delayJitterStage = AutoSell.currentStage;
         int jitterMillis = (int)timingConfig().jitterValue(STAGE_JITTER_CONFIG_MODULE, STAGE_JITTER_KEY, DEFAULT_STAGE_JITTER_MILLIS);
         AutoSell.stageDelayOffsetMillis = random.nextInt(jitterMillis * 2 + 1) - jitterMillis + extraDelayMillis();
      }

      long delayMillis = baseDelayMillis + AutoSell.stageDelayOffsetMillis;
      return delayMillis < 0L ? 0 : (int)delayMillis;
   }

   private static int findEmptyListingSlot() {
      if (AutoSell.minecraft.player.containerMenu instanceof ChestMenu menu) {
         int containerSlots = menu.slots.size() - 36;
         if (containerSlots < 0) {
            containerSlots = 0;
         }

         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            if (menu.getSlot(slotIndex).getItem().isEmpty()) {
               return slotIndex;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private static long addStageTimeoutJitter(long baseTimeoutMillis) {
      if (AutoSell.timeoutJitterStage != AutoSell.currentStage) {
         AutoSell.timeoutJitterStage = AutoSell.currentStage;
         AutoSell.stageTimeoutOffsetMillis = random.nextInt((int)timingConfig().jitterValue(TIMEOUT_JITTER_CONFIG_MODULE, TIMEOUT_JITTER_KEY, DEFAULT_TIMEOUT_JITTER_MILLIS) + 1);
      }

      return baseTimeoutMillis + AutoSell.stageTimeoutOffsetMillis;
   }

   private static long adjustSellUnitPrice(long price) {
      boolean percentageMode = AutoSell.instance.get().adjustmentMode.isSelected(PERCENTAGE_ADJUSTMENT_MODE);
      boolean increasePrice = AutoSell.isHigherAutoPriceMode();
      long adjustedPrice;
      if (percentageMode) {
         int percentage = parseIntegerSetting(AutoSell.instance.get().percentageAdjustment.getValue(), 1);
         double percentageMultiplier = increasePrice ? 1.0 + percentage / INCREASE_PERCENTAGE_SCALE : 1.0 - percentage / DECREASE_PERCENTAGE_SCALE;
         adjustedPrice = (long)(price * percentageMultiplier);
      } else {
         int amount = parseIntegerSetting(AutoSell.instance.get().amountAdjustment.getValue(), 0);
         adjustedPrice = increasePrice
            ? price + amount
            : price - amount;
      }

      adjustedPrice = humanizePrice(adjustedPrice);
      if (adjustedPrice < 1L) {
         adjustedPrice = 1L;
      }

      return adjustedPrice;
   }

   private static int getSellDelay() {
      if (AutoSell.delayJitterStage != AutoSell.currentStage) {
         AutoSell.delayJitterStage = AutoSell.currentStage;
         double slowSellChance = timingConfig().slowSellChance();
         if (random.nextDouble() < slowSellChance) {
            AutoSell.stageDelayOffsetMillis = configuredMillis(SLOW_SELL_DELAY_KEY, DEFAULT_SLOW_SELL_DELAY_MILLIS) + random.nextInt((int)timingConfig().jitterValue(SLOW_SELL_JITTER_CONFIG_MODULE, SLOW_SELL_JITTER_KEY, DEFAULT_SLOW_SELL_JITTER_MILLIS) + 1) + extraDelayMillis();
         } else {
            AutoSell.stageDelayOffsetMillis = configuredMillis(FAST_SELL_DELAY_KEY, DEFAULT_FAST_SELL_DELAY_MILLIS) + random.nextInt((int)timingConfig().jitterValue(FAST_SELL_JITTER_CONFIG_MODULE, FAST_SELL_JITTER_KEY, DEFAULT_FAST_SELL_JITTER_MILLIS) + 1) + extraDelayMillis();
         }
      }

      return (int)AutoSell.stageDelayOffsetMillis;
   }

   private static void resumeSellingIfItemsRemain() {
      int remainingItems = AutoSell.targetItemKey == null ? 0 : countInventoryItems(AutoSell.targetItemKey);
      AutoSell.actionStartedAtMillis = System.currentTimeMillis();
      if (remainingItems > 0) {
         debug("backToSellIfRemains: осталось " + remainingItems + " '" + AutoSell.targetItemKey + "' -> SELL (остаток)");
         AutoSell.currentStage = AutoSell.Stage.SELL;
      } else {
         debug(NO_REMAINING_ITEMS_DEBUG_MESSAGE);
         AutoSell.clearCurrentTarget();
         AutoSell.currentStage = AutoSell.Stage.FIND_ITEM;
      }
   }

   private static int configuredStageDelay(String key, int baseDelayMillis) {
      return getConfiguredStageDelay((int)configuredMillis(key, (long)baseDelayMillis));
   }

   public static void clearListingCounts() {
      AutoSell.listingCountsByKey.clear();
   }

   private enum Place {
      BUSY,
      DONE,
      FAILED;
   }
}
