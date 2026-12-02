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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.BotConfigStore;
import sg.RandomizedInventoryClicks;
import sg.AuctionLotSelector;
import sg.AutomationTimingConfig;
import sg.BotAccountConfig;
import sg.AfkTurnController;
import sg.SessionResourcePackState;

public class PotionCombiner extends Module {
   public static final sg.LazyValue<PotionCombiner> INSTANCE = sg.LazyValue.of(() -> Module.getModule(PotionCombiner.class));
   private static final Map<Object, PotionCombiner.State> statesByOwner = new WeakHashMap<>();
   private static Object currentOwner;
   private int thoughtActionCount = 0;
   private int nextThoughtActionCount = 0;
   private long thoughtPauseUntilMillis = 0L;
   private int insufficientBalanceAttempts = 0;
   private int maxInsufficientBalanceAttempts = 0;
   private long balanceCooldownUntilMillis = 0L;
   private static final int жм = 0;
   private static final int жШ = 1;
   private static final int жд = 2;
   private Stopwatch experienceUseStopwatch = new Stopwatch();
   private Stopwatch anvilOpenStopwatch = new Stopwatch();
   private Stopwatch anvilClickStopwatch = new Stopwatch();
   private final ModeSetting mode;
   public final TextSetting experiencePrice;
   private static final int Iч = 64;
   private static final String 西н = "пузырек опыта";
   private static final String 西к = "exp_bottle";
   private Stopwatch searchOpenStopwatch;
   private Stopwatch auctionClickStopwatch;
   private static final long н2 = 250L;
   private Stopwatch pageClickStopwatch;
   private int auctionContainerId;
   private long auctionOpenedMillis;
   private long pendingPurchaseMillis;
   private int experienceBeforePurchase;
   private int auctionPagesVisited;
   private int balance;
   private boolean anvilOpen;
   private boolean usingVirtualAnvil;
   private float downRotationStartPitch;
   private long downRotationStartedMillis;
   private boolean rotatingDown;
   private static final long нк = 500L;
   private static final float вз = 90.0F;
   private final BooleanSetting autoSell;
   public final TextSetting sellPrice;
   public final TextSetting sellCount;
   private final BooleanSetting autoInvisibility;
   private Stopwatch storageStopwatch;
   private Stopwatch sellOpenStopwatch;
   private Stopwatch unusedStopwatch;
   private boolean storageFull;
   private long lastSellMillis;
   private boolean hasListedPotions;
   private long relistCooldownUntilMillis;
   private static final Map<Object, PotionCombiner.Signals> signalsByOwner = Collections.synchronizedMap(new WeakHashMap<>());
   private sg.AfkTurnController afkTurnController;
   private Stopwatch resultStopwatch;
   private boolean waitingForAnvilResult;
   private static final long нв = 240000L;
   private String lastScreenKey;
   private long screenUnchangedSinceMillis;
   private boolean drinkingInvisibility;
   private Stopwatch invisibilityUseStopwatch;
   private PotionCombiner.SgStep sellStep;
   private Stopwatch sellStepStopwatch;
   private long saleTotalPrice;
   private int saleStackSize;
   private final Random random;
   private int remainingSplitClicks;
   private int splitContainerId;
   private int splitSourceSlot;
   private int splitDestinationSlot;
   private Stopwatch splitClickStopwatch;
   private long sellPauseUntilMillis;
   private boolean sellCycleStarted;
   private long sellCooldownUntilMillis;
   private String lastSellStatus;
   private static final String STATUS_NO_DATA = "нет данных";
   private static final String STATUS_INVISIBILITY = "пьёт инвиз";
   private static final String STATUS_SELLING = "продажа";
   private static final String STATUS_COMBINING = "скрещивает";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final long LARGE_REMAINDER_PRICE_THRESHOLD = 10000L;
   private static final String MODULE_NAME = "PotionCombiner";
   private static final String MODULE_DESCRIPTION = "Автоматически объединяет зелья, улучшая их свойства с помощью наковальни";
   private static final String MODE_LABEL = "Режим";
   private static final String DEFAULT_MODE = "Скорка 3";
   private static final String SWIFTNESS_MODE_OPTION = "Скорка 3";
   private static final String STRENGTH_MODE_OPTION = "Силка 3";
   private static final String STRENGTH_SPEED_MODE_OPTION = "Силка+Скорка";
   private static final String HEAL_REGEN_MODE_OPTION = "Исцел+Реген";
   private static final String EXPERIENCE_PRICE_LABEL = "Цена опыта 1шт";
   private static final String DEFAULT_EXPERIENCE_PRICE = "1500";
   private static final String AUTOSELL_LABEL = "Автопродажа";
   private static final String SELL_PRICE_LABEL = "Цена продажи 1шт";
   private static final String DEFAULT_SELL_PRICE = "5000";
   private static final String SELL_COUNT_LABEL = "Кол-во для продажи";
   private static final String DEFAULT_SELL_COUNT = "1";
   private static final String AUTO_INVISIBILITY_LABEL = "Автоинвиз";
   private static final String MISSING_KEYBIND_MESSAGE = "Поставьте бинд";
   private static final String MISSING_INVISIBILITY_MESSAGE = "Нету инвиза";
   private static final String STORAGE_FULL_MESSAGE_PREFIX = "[☃]";
   private static final String STORAGE_FULL_MESSAGE_SUFFIX = ", освободите хранилище или арендуйте больше слотов на /ah rent!";
   private static final String STORAGE_EMPTY_MESSAGE = "В хранилище отсутствуют предметы для перевыставления";
   private static final String LOW_COST_SWIFTNESS_MODE = "Скорка 3";
   private static final String LOW_COST_STRENGTH_MODE = "Силка 3";
   private static final String COMBINED_NAME_TOKEN = "combined";
   private static final String READY_SWIFTNESS_MODE = "Скорка 3";
   private static final String READY_SWIFTNESS_KEY = "swiftness";
   private static final String READY_STRENGTH_MODE = "Силка 3";
   private static final String READY_STRENGTH_KEY = "strength";
   private static final String READY_STRENGTH_SPEED_MODE = "Силка+Скорка";
   private static final String READY_STRENGTH_SPEED_KEY = "cross_ss";
   private static final String READY_HEAL_REGEN_MODE = "Исцел+Реген";
   private static final String READY_HEAL_REGEN_KEY = "cross_hr";
   private static final String INPUT_SWIFTNESS_MODE = "Скорка 3";
   private static final String INPUT_SWIFTNESS_INVENTORY_KEY = "swiftness";
   private static final String INPUT_SWIFTNESS_ANVIL_KEY = "swiftness";
   private static final String INPUT_STRENGTH_MODE = "Силка 3";
   private static final String INPUT_STRENGTH_INVENTORY_KEY = "strength";
   private static final String INPUT_STRENGTH_ANVIL_KEY = "strength";
   private static final String INPUT_STRENGTH_SPEED_MODE = "Силка+Скорка";
   private static final String INPUT_CROSS_STRENGTH_INVENTORY_KEY = "strength";
   private static final String INPUT_CROSS_STRENGTH_ANVIL_KEY = "strength";
   private static final String INPUT_CROSS_SWIFTNESS_INVENTORY_KEY = "swiftness";
   private static final String INPUT_CROSS_SWIFTNESS_ANVIL_KEY = "swiftness";
   private static final String INPUT_HEAL_REGEN_MODE = "Исцел+Реген";
   private static final String INPUT_HEAL_INVENTORY_KEY = "heal";
   private static final String INPUT_HEAL_ANVIL_KEY = "heal";
   private static final String INPUT_REGEN_INVENTORY_KEY = "regen";
   private static final String INPUT_REGEN_ANVIL_KEY = "regen";
   private static final String BALANCE_SCORE_TOKEN = "Монет: ";
   private static final String BALANCE_NUMBER_REGEX = "[\\d,]+";
   private static final String BALANCE_COMMA = ",";
   private static final long PURCHASE_TIMEOUT_MILLIS = 4000L;
   private static final String PENDING_SUSPICIOUS_TITLE = "Подозрительная";
   private static final String EXPERIENCE_SEARCH_VARIANT_KEY = "exp_bottle";
   private static final String EXPERIENCE_SEARCH_TEXT_KEY = "exp_bottle";
   private static final String EXPERIENCE_SEARCH_FALLBACK = "пузырек опыта";
   private static final String EXPERIENCE_TITLE_TOKEN = "опыт";
   private static final String BUY_CONFIRM_TITLE = "Подтверждение";
   private static final String SUSPICIOUS_EXCLUSION_TITLE = "Подозрительная";
   private static final String SUSPICIOUS_CONFIRM_TITLE = "Подозрительная";
   private static final long AUCTION_OPEN_SETTLE_MILLIS = 300L;
   private static final int DEFAULT_MAX_EXPERIENCE_PRICE = Integer.MAX_VALUE;
   private static final long UNKNOWN_BALANCE = -1L;
   private static final String EXPERIENCE_TRACE_CHANNEL = "potion";
   private static final long BALANCE_COOLDOWN_SECONDS_DIVISOR = 1000L;
   private static final long MIN_BUY_CONFIRM_DELAY_MILLIS = 250L;
   private static final String AUCTION_PAGE_REGEX = "(\\d+)\\s*/\\s*(\\d+)";
   private static final String NUMBER_STRIP_REGEX = "\\D+";
   private static final long MAX_PARSED_NUMBER = 2147483647L;
   private static final long UNCHANGED_SCREEN_TIMEOUT_MILLIS = 240000L;
   private static final String SCREEN_TIMEOUT_TRACE_CHANNEL = "potion";
   private static final double ANVIL_RESULT_RECOVERY_DELAY_MILLIS = 150.0;
   private static final double ANVIL_INPUT_RECOVERY_DELAY_MILLIS = 200.0;
   private static final double VIRTUAL_ANVIL_COMMAND_INTERVAL_MILLIS = 1000.0;
   private static final String VIRTUAL_ANVIL_COMMAND = "anvil";
   private static final double ANVIL_INTERACTION_INTERVAL_MILLIS = 900.0;
   private static final double ANVIL_RESULT_TIMEOUT_MILLIS = 500.0;
   private static final double ANVIL_RESULT_CLICK_DELAY_MILLIS = 150.0;
   private static final double ANVIL_INPUT_TIMEOUT_MILLIS = 500.0;
   private static final String CRAFT_SWIFTNESS_MODE = "Скорка 3";
   private static final String FIRST_SWIFTNESS_INPUT_KEY = "swiftness";
   private static final String SECOND_SWIFTNESS_INPUT_KEY = "swiftness";
   private static final String CRAFT_STRENGTH_MODE = "Силка 3";
   private static final String FIRST_STRENGTH_INPUT_KEY = "strength";
   private static final String SECOND_STRENGTH_INPUT_KEY = "strength";
   private static final String CRAFT_STRENGTH_SPEED_MODE = "Силка+Скорка";
   private static final String CROSS_STRENGTH_INPUT_KEY = "strength";
   private static final String CROSS_SWIFTNESS_INPUT_KEY = "swiftness";
   private static final String CRAFT_HEAL_REGEN_MODE = "Исцел+Реген";
   private static final String HEAL_INPUT_KEY = "heal";
   private static final String REGEN_INPUT_KEY = "regen";
   private static final String COUNT_SWIFTNESS_MODE = "Скорка 3";
   private static final String COUNT_SWIFTNESS_KEY = "swiftness";
   private static final String COUNT_STRENGTH_MODE = "Силка 3";
   private static final String COUNT_STRENGTH_KEY = "strength";
   private static final String COUNT_STRENGTH_SPEED_MODE = "Силка+Скорка";
   private static final String COUNT_STRENGTH_SPEED_KEY = "cross_ss";
   private static final String COUNT_HEAL_REGEN_MODE = "Исцел+Реген";
   private static final String COUNT_HEAL_REGEN_KEY = "cross_hr";
   private static final String AUCTION_OPEN_COMMAND = "ah";
   private static final String STORAGE_TITLE = "Хранилище";
   private static final String AUCTION_TITLE = "Аукцион";
   private static final long LOW_LATENCY_ANVIL_CLICK_MILLIS = 150L;
   private static final long MEDIUM_LATENCY_ANVIL_CLICK_MILLIS = 200L;
   private static final long HIGH_LATENCY_ANVIL_CLICK_MILLIS = 250L;
   private static final String STRENGTH_SPEED_EFFECT_KEY = "cross_ss";
   private static final String HEAL_REGEN_EFFECT_KEY = "cross_hr";
   private static final String SWIFTNESS_EFFECT_KEY = "swiftness";
   private static final String STRENGTH_EFFECT_KEY = "strength";
   private static final String HEAL_EFFECT_KEY = "heal";
   private static final String REGEN_EFFECT_KEY = "regen";
   private static final String COMBINED_RENAME_TEXT = "combined_X";
   private static final double LOOK_BLOCK_CENTER_X = 0.5;
   private static final double LOOK_BLOCK_CENTER_Y = 0.5;
   private static final double LOOK_BLOCK_CENTER_Z = 0.5;
   private static final double LOOK_YAW_OFFSET_DEGREES = 90.0;
   private static final float MIN_LOOK_PITCH = -90.0F;
   private static final float MAX_LOOK_PITCH = 90.0F;
   private static final double INITIAL_ANVIL_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String NO_INVISIBILITY_NOTIFICATION = "Привет, выключил PotionCombiner и вышел в /hub.\nУ тебя нету инвиза";
   private static final String NO_INVISIBILITY_STATUS = "Нету инвиза, выхожу в хаб";
   private static final double INVISIBILITY_USE_DELAY_MILLIS = 150.0;
   private static final String SELL_BLOCK_INVALID_PRICE = "BLOCK: price<=0";
   private static final String SELL_BLOCK_RELIST_COOLDOWN = "BLOCK: relistCooldown";
   private static final String SELL_BLOCK_ANVIL_BUSY = "BLOCK: наковальня крафтит";
   private static final String SELL_SWIFTNESS_MODE = "Скорка 3";
   private static final String SELL_SWIFTNESS_KEY = "swiftness";
   private static final String SELL_STRENGTH_MODE = "Силка 3";
   private static final String SELL_STRENGTH_KEY = "strength";
   private static final String SELL_STRENGTH_SPEED_MODE = "Силка+Скорка";
   private static final String SELL_STRENGTH_SPEED_KEY = "cross_ss";
   private static final String SELL_HEAL_REGEN_MODE = "Исцел+Реген";
   private static final String SELL_HEAL_REGEN_KEY = "cross_hr";
   private static final String NO_SCREEN_CLASS = "null";
   private static final String UNKNOWN_SCREEN_TITLE = "?";
   private static final String SELL_OPEN_NO_STACK_STATUS = "OPEN: нет стака, largest<1 -> nothing";
   private static final String SELL_OPEN_INVALID_PRICE_STATUS = "OPEN: price<=0";
   private static final String SELL_OPEN_PAUSED_STATUS = "OPEN: пауза";
   private static final String SELL_OPEN_THOUGHT_STATUS = "OPEN: задумался";
   private static final String SELL_OPEN_TIMER_STATUS = "OPEN: жду sellTimer";
   private static final String SELL_WINDOW_OPEN_STATUS = "WAIT_OPEN: окно 'Продажа:' открыто -> DELAY";
   private static final String SELL_DELAY_WINDOW_CLOSED_STATUS = "DELAY: окно закрылось -> OPEN";
   private static final String SELL_PLACE_WINDOW_CLOSED_STATUS = "PLACE: окно закрылось -> OPEN";
   private static final String SELL_CONFIRM_WINDOW_CLOSED_STATUS = "CONFIRM: окно закрылось -> OPEN";
   private static final String SELL_SCREEN_TITLE_TOKEN = "Продажа:";
   private static final String PACKED_CONFIRM_BUTTON_TOKEN = "Подтвердить";
   private static final String LEGACY_CONFIRM_BUTTON_TOKEN = "Подтвердить";
   private static final String MATCH_STRENGTH_SPEED_KEY = "cross_ss";
   private static final String MATCH_HEAL_REGEN_KEY = "cross_hr";
   private static final long NEAR_TARGET_EXPERIENCE_USE_DELAY_MILLIS = 350L;
   private static final long EXPERIENCE_USE_DELAY_MILLIS = 50L;
   private static final float DOWN_ROTATION_COMPLETE_PITCH = 89.5F;
   private static final float DOWN_ROTATION_SNAP_PITCH = 90.0F;
   private static final float DOWN_ROTATION_DURATION_MILLIS = 500.0F;
   private static final float SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final float DOWN_ROTATION_TARGET_PITCH = 90.0F;
   private static final float DOWN_ROTATION_FINAL_PITCH = 90.0F;
   private static final String HIDDEN_SCORE_PREFIX = "#";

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

   private void returnSplitRemainder() {
      AbstractContainerMenu menu = mc.player == null ? null : mc.player.containerMenu;
      if (menu != null && menu.containerId == this.splitContainerId) {
         if (!menu.getCarried().isEmpty()) {
            int sourceSlot = this.splitSourceSlot;
            if (sourceSlot >= 0 && sourceSlot < menu.slots.size()) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
            }
         }
      }
   }

   private boolean matchesPotion(ItemStack stack, String effectKey, int level) {
      if (!stack.isEmpty() && stack.getItem() instanceof PotionItem) {
         PotionCombiner.EffectInfo effects = this.readPotionEffects(stack);
         if (effects == null) {
            return false;
         } else {
            return !effectKey.equals(MATCH_STRENGTH_SPEED_KEY) && !effectKey.equals(MATCH_HEAL_REGEN_KEY)
               ? effects.type == PotionCombiner.PotionType.SINGLE
                  && effects.effectKey.equalsIgnoreCase(effectKey)
                  && (level < 0 || effects.level == level)
               : effects.type == PotionCombiner.PotionType.CROSS && effects.effectKey.equals(effectKey);
         }
      } else {
         return false;
      }
   }

   private boolean hasNextAuctionPage() {
      if (mc.screen == null) {
         return false;
      }

      String title = mc.screen.getTitle().getString();
      Matcher pageMatcher = Pattern.compile(AUCTION_PAGE_REGEX).matcher(title);
      if (!pageMatcher.find()) {
         return true;
      }

      try {
         return Integer.parseInt(pageMatcher.group(1)) < Integer.parseInt(pageMatcher.group(2));
      } catch (NumberFormatException ignoredPageParseFailure) {
         return true;
      }
   }

   private static sg.AutomationTimingConfig getTimingConfig() {
      return sg.AutomationTimingConfig.getInstance();
   }

   private void confirmExperiencePurchase(boolean suspiciousPrice) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      long delayMillis = suspiciousPrice ? timing.suspiciousPriceDelayMillis(this.auctionClickStopwatch) : timing.buyConfirmDelayMillis(this.auctionClickStopwatch);
      if (this.auctionClickStopwatch.hasElapsedAtLeast(Math.max(delayMillis, MIN_BUY_CONFIRM_DELAY_MILLIS))) {
         boolean packAccepted = sg.SessionResourcePackState.isAccepted();
         mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, packAccepted ? 32 : 0, 0, ClickType.QUICK_MOVE, mc.player);
         this.auctionClickStopwatch.reset();
      }
   }

   private void advanceThoughtPause() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (timing.humanizationEnabled()) {
         if (this.nextThoughtActionCount <= 0) {
            this.nextThoughtActionCount = timing.thoughtPauseEvery();
         }

         if (++this.thoughtActionCount >= this.nextThoughtActionCount) {
            this.thoughtActionCount = 0;
            this.nextThoughtActionCount = timing.thoughtPauseEvery();
            if (!(ThreadLocalRandom.current().nextDouble() >= timing.thoughtPauseChance())) {
               this.thoughtPauseUntilMillis = monotonicMillis() + timing.thoughtPauseMillis();
            }
         }
      }
   }

   private int countMatchingPotions(String effectKey, int level) {
      Inventory inventory = mc.player.getInventory();
      int count = 0;

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         if (this.matchesPotion(inventory.items.get(slot), effectKey, level)) {
            count += inventory.items.get(slot).getCount();
         }
      }

      return count;
   }

   private void resetSellEngine() {
      this.sellStep = PotionCombiner.SgStep.OPEN;
      this.sellStepStopwatch.reset();
      this.sellCycleStarted = false;
      this.sellPauseUntilMillis = 0L;
      if (this.remainingSplitClicks > 0) {
         this.returnSplitRemainder();
      }

      this.remainingSplitClicks = 0;
      this.splitContainerId = -1;
      this.splitSourceSlot = -1;
      this.splitDestinationSlot = -1;
   }

   private boolean shouldClearStorage() {
      if (!this.isAutoSellEnabled()) {
         return false;
      } else if (System.currentTimeMillis() < this.relistCooldownUntilMillis) {
         return false;
      } else {
         return this.storageFull ? true : this.hasListedPotions && this.countReadyPotions() == 0 && !this.hasCraftInputs();
      }
   }

   private boolean updateAutoSell() {
      if (System.currentTimeMillis() < this.sellCooldownUntilMillis) {
         this.recordSellStatus("BLOCK: кулдаун " + (this.sellCooldownUntilMillis - System.currentTimeMillis()) + "мс");
         return false;
      }

      int unitPrice = this.parsePositiveInteger(this.getSellPriceText());
      if (unitPrice <= 0) {
         this.recordSellStatus(SELL_BLOCK_INVALID_PRICE);
         return false;
      }

      int requestedCount = this.parsePositiveInteger(this.getSellCountText());
      if (requestedCount < 1) {
         requestedCount = 1;
      }

      if (requestedCount > 64) {
         requestedCount = 64;
      }

      if (System.currentTimeMillis() < this.relistCooldownUntilMillis) {
         this.recordSellStatus(SELL_BLOCK_RELIST_COOLDOWN);
         return false;
      }

      if (this.hasAnvilItems()) {
         this.recordSellStatus(SELL_BLOCK_ANVIL_BUSY);
         return false;
      }

      String effectKey;
      int level;
      if (this.isMode(SELL_SWIFTNESS_MODE)) {
         effectKey = SELL_SWIFTNESS_KEY;
         level = 3;
      } else if (this.isMode(SELL_STRENGTH_MODE)) {
         effectKey = SELL_STRENGTH_KEY;
         level = 3;
      } else if (this.isMode(SELL_STRENGTH_SPEED_MODE)) {
         effectKey = SELL_STRENGTH_SPEED_KEY;
         level = -1;
      } else {
         if (!this.isMode(SELL_HEAL_REGEN_MODE)) {
            return false;
         }

         effectKey = SELL_HEAL_REGEN_KEY;
         level = -1;
      }

      String selectedEffectKey = effectKey;
      int selectedLevel = level;
      if (this.sellStep != PotionCombiner.SgStep.OPEN) {
         this.recordSellStatus("continue: step=" + this.sellStep + " screen=" + this.getScreenClassName());
         boolean saleFinished = this.advanceSellEngine(
            stack -> this.matchesPotion(stack, selectedEffectKey, selectedLevel), unitPrice, 1
         );
         if (saleFinished) {
            this.resetSellEngine();
            return false;
         } else {
            return true;
         }
      } else {
         int totalCount = this.countMatchingPotions(effectKey, level);
         if (totalCount <= 0) {
            this.resetSellEngine();
            return false;
         }

         int saleCount;
         if (totalCount >= requestedCount) {
            saleCount = requestedCount;
         } else {
            if (this.hasCraftInputs()) {
               this.resetSellEngine();
               return false;
            }

            saleCount = totalCount;
         }

         this.recordSellStatus(
            "handleSell: key="
               + effectKey
               + " total="
               + totalCount
               + " count="
               + requestedCount
               + " stackSize="
               + saleCount
               + " step="
               + this.sellStep
               + " anvilCraft="
               + this.hasAnvilItems()
               + " screen="
               + this.getScreenClassName()
         );
         boolean saleFinished = this.advanceSellEngine(
            stack -> this.matchesPotion(stack, selectedEffectKey, selectedLevel),
            unitPrice,
            saleCount
         );
         if (saleFinished) {
            this.resetSellEngine();
            return false;
         } else {
            return true;
         }
      }
   }

   private void advanceExperienceAuction(sg.AutomationTimingConfig timing) {
      if (this.auctionPagesVisited < 3 && this.hasNextAuctionPage()) {
         if (this.auctionClickStopwatch.hasElapsed(timing.pageFlipDelayMillis(this.auctionClickStopwatch), true)) {
            if (this.clickNextAuctionPage()) {
               this.auctionPagesVisited++;
               this.auctionContainerId = -1;
               this.auctionOpenedMillis = System.currentTimeMillis();
            } else {
               this.auctionPagesVisited = 3;
            }
         }
      } else if (this.auctionClickStopwatch.hasElapsed(timing.refreshDelayMillis(this.auctionClickStopwatch), true)) {
         if (this.refreshExperienceAuction()) {
            this.auctionContainerId = -1;
            this.auctionOpenedMillis = System.currentTimeMillis();
         }
      }
   }

   private void renameCombinedResult(AnvilScreen screen) {
      try {
         mc.player.connection.send(new ServerboundRenameItemPacket(COMBINED_RENAME_TEXT));
      } catch (Exception ignoredRenameFailure) {
      }
   }

   private void closeUnchangedScreen() {
      String screenKey = mc.screen == null ? "" : mc.screen.getClass().getSimpleName() + "|" + mc.screen.getTitle().getString();
      if (!screenKey.equals(this.lastScreenKey)) {
         this.lastScreenKey = screenKey;
         this.screenUnchangedSinceMillis = System.currentTimeMillis();
      } else if (!screenKey.isEmpty()) {
         if (this.screenUnchangedSinceMillis == 0L) {
            this.screenUnchangedSinceMillis = System.currentTimeMillis();
         } else if (System.currentTimeMillis() - this.screenUnchangedSinceMillis >= UNCHANGED_SCREEN_TIMEOUT_MILLIS) {
            sg.ClientTraceLog.log(SCREEN_TIMEOUT_TRACE_CHANNEL, "окно «" + screenKey + "» висит 4 мин без изменений — закрываю");
            this.setUsingMainHandItem(false);
            this.drinkingInvisibility = false;
            if (mc.player != null) {
               mc.player.closeContainer();
            }

            this.lastScreenKey = "";
            this.screenUnchangedSinceMillis = System.currentTimeMillis();
         }
      }
   }

   private String randomizeSearchText(String searchKey, String fallback) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (timing.humanizationEnabled() && fallback != null && !fallback.isEmpty()) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         String searchText = fallback;
         List<String> variants = timing.searchVariants(searchKey);
         if (!variants.isEmpty() && random.nextDouble() < timing.searchVariantChance()) {
            searchText = variants.get(random.nextInt(variants.size()));
         }

         if (random.nextDouble() < timing.typoChance()) {
            searchText = transposeSearchCharacters(searchText);
         }

         return searchText;
      } else {
         return fallback;
      }
   }

   private int findSellConfirmSlot() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return -1;
      }

      int containerSlotCount = this.getContainerSlotCount();
      boolean packAccepted = sg.SessionResourcePackState.isAccepted();
      if (packAccepted) {
         for (int slot = 0; slot < containerSlotCount; slot++) {
            ItemStack stack = menu.getSlot(slot).getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.PAPER) {
               String name = stack.getHoverName().getString();
               if (name != null && name.contains(PACKED_CONFIRM_BUTTON_TOKEN)) {
                  return slot;
               }
            }
         }
      } else {
         for (int slot = 0; slot < containerSlotCount; slot++) {
            ItemStack stack = menu.getSlot(slot).getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.LIME_DYE) {
               String name = stack.getHoverName().getString();
               if (name != null && name.contains(LEGACY_CONFIRM_BUTTON_TOKEN)) {
                  return slot;
               }
            }
         }
      }

      return -1;
   }

   private int countAnvilInputPotions(String effectKey, int level) {
      if (!(mc.screen instanceof AnvilScreen screen)) {
         return 0;
      } else {
         AbstractContainerMenu menu = screen.getMenu();
         if (menu.slots.size() <= 1) {
            return 0;
         }

         int count = 0;

         for (int slot : new int[]{0, 1}) {
            ItemStack stack = menu.getSlot(slot).getItem();
            if (!stack.isEmpty() && stack.getItem() instanceof PotionItem) {
               PotionCombiner.EffectInfo effects = this.readPotionEffects(stack);
               if (effects != null
                  && effects.type == PotionCombiner.PotionType.SINGLE
                  && effects.effectKey.equalsIgnoreCase(effectKey)
                  && (level < 0 || effects.level == level)) {
                  count += stack.getCount();
               }
            }
         }

         return count;
      }
   }

   private boolean isThoughtPaused() {
      return this.thoughtPauseUntilMillis > monotonicMillis();
   }

   private boolean hasCraftInputs() {
      if (this.isMode(INPUT_SWIFTNESS_MODE)) {
         return this.countUncombinedPotions(INPUT_SWIFTNESS_INVENTORY_KEY, 2) + this.countAnvilInputPotions(INPUT_SWIFTNESS_ANVIL_KEY, 2) >= 2;
      } else if (this.isMode(INPUT_STRENGTH_MODE)) {
         return this.countUncombinedPotions(INPUT_STRENGTH_INVENTORY_KEY, 2) + this.countAnvilInputPotions(INPUT_STRENGTH_ANVIL_KEY, 2) >= 2;
      } else if (this.isMode(INPUT_STRENGTH_SPEED_MODE)) {
         return this.countUncombinedPotions(INPUT_CROSS_STRENGTH_INVENTORY_KEY, 3) + this.countAnvilInputPotions(INPUT_CROSS_STRENGTH_ANVIL_KEY, 3) >= 1 && this.countUncombinedPotions(INPUT_CROSS_SWIFTNESS_INVENTORY_KEY, 3) + this.countAnvilInputPotions(INPUT_CROSS_SWIFTNESS_ANVIL_KEY, 3) >= 1;
      } else {
         return !this.isMode(INPUT_HEAL_REGEN_MODE) ? false : this.countUncombinedPotions(INPUT_HEAL_INVENTORY_KEY, 2) + this.countAnvilInputPotions(INPUT_HEAL_ANVIL_KEY, 2) >= 1 && this.countUncombinedPotions(INPUT_REGEN_INVENTORY_KEY, -1) + this.countAnvilInputPotions(INPUT_REGEN_ANVIL_KEY, -1) >= 1;
      }
   }

   @Override
   public String getSessionStatus(Object owner) {
      if (owner != currentOwner && !statesByOwner.containsKey(owner)) {
         return STATUS_NO_DATA;
      } else {
         PotionCombiner.State state = owner == currentOwner ? null : statesByOwner.get(owner);
         boolean drinkingInvisibility = state == null ? this.drinkingInvisibility : state.drinkingInvisibility;
         PotionCombiner.SgStep sellStep = state == null ? this.sellStep : state.sellStep;
         if (drinkingInvisibility) {
            return STATUS_INVISIBILITY;
         } else {
            return sellStep != null && sellStep != PotionCombiner.SgStep.OPEN ? STATUS_SELLING : STATUS_COMBINING;
         }
      }
   }

   private int countUncombinedPotions(String effectKey, int level) {
      if (mc.player == null) {
         return 0;
      }

      Inventory inventory = mc.player.getInventory();
      int count = 0;

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         ItemStack stack = inventory.items.get(slot);
         if (stack.getItem() instanceof PotionItem && !this.hasCombinedName(stack)) {
            PotionCombiner.EffectInfo effects = this.readPotionEffects(stack);
            if (effects != null
               && effects.type == PotionCombiner.PotionType.SINGLE
               && effects.effectKey.equalsIgnoreCase(effectKey)
               && (level < 0 || effects.level == level)) {
               count += stack.getCount();
            }
         }
      }

      return count;
   }

   @Override
   public void onOwnerGranted() {
      bindCurrentOwnerState();
      super.onOwnerGranted();
      this.resetAutomation();
   }

   private String getScreenClassName() {
      return mc.screen == null ? NO_SCREEN_CLASS : mc.screen.getClass().getSimpleName();
   }

   private String getScreenTitle() {
      try {
         return mc.screen == null ? "" : mc.screen.getTitle().getString();
      } catch (Throwable ignoredTitleFailure) {
         return UNKNOWN_SCREEN_TITLE;
      }
   }

   private BlockPos findNearbyAnvil(int radius) {
      if (mc.player != null && mc.level != null) {
         BlockPos position = mc.player.blockPosition();
         BlockPos.MutableBlockPos scanPosition = new BlockPos.MutableBlockPos();
         BlockPos nearestAnvil = null;
         double nearestDistanceSquared = INITIAL_ANVIL_DISTANCE_SQUARED;

         for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetY = -radius; offsetY <= radius; offsetY++) {
               for (int offsetZ = -radius;
                  offsetZ <= radius;
                  offsetZ++
               ) {
                  scanPosition.set(
                     position.getX() + offsetX,
                     position.getY() + offsetY,
                     position.getZ() + offsetZ
                  );
                  if (mc.level.getBlockState(scanPosition).getBlock() instanceof AnvilBlock) {
                     double distanceSquared = position.distSqr(scanPosition);
                     if (distanceSquared < nearestDistanceSquared) {
                        nearestDistanceSquared = distanceSquared;
                        nearestAnvil = scanPosition.immutable();
                     }
                  }
               }
            }
         }

         return nearestAnvil;
      } else {
         return null;
      }
   }

   private String getSellPriceText() {
      sg.BotAccountConfig accountConfig = getCurrentAccountConfig();
      return accountConfig != null && !accountConfig.potionSellPrice.isEmpty() ? accountConfig.potionSellPrice : this.sellPrice.getValue();
   }

   private void rightClickAnvilSlot(AnvilScreen screen, int slot) {
      mc.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, slot, 1, ClickType.PICKUP, mc.player);
   }

   private int parsePositiveInteger(String text) {
      String digits = text == null ? "" : text.replaceAll(NUMBER_STRIP_REGEX, "");
      if (digits.isEmpty()) {
         return -1;
      }

      try {
         return (int)Math.min(MAX_PARSED_NUMBER, Long.parseLong(digits));
      } catch (NumberFormatException ignoredNumberParseFailure) {
         return -1;
      }
   }

   public static void bindCurrentOwnerState() {
      if (Minecraft.getInstance().isSameThread()) {
         PotionCombiner module = INSTANCE.get();
         if (module != null) {
            Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (owner != currentOwner) {
               if (currentOwner != null) {
                  module.saveOwnerState(statesByOwner.computeIfAbsent(currentOwner, previousOwnerKey -> new PotionCombiner.State()));
               }

               module.restoreOwnerState(statesByOwner.computeIfAbsent(owner, nextOwnerKey -> new PotionCombiner.State()));
               currentOwner = owner;
            }
         }
      }
   }

   private static PotionCombiner.Signals getOwnerSignals(Object owner) {
      synchronized (signalsByOwner) {
         return signalsByOwner.computeIfAbsent(owner, signalsOwnerKey -> new PotionCombiner.Signals());
      }
   }

   private Slot findCraftPotionSlot(String effectKey, int level, int minCount, int excludedSlot) {
      if (mc.player != null && mc.player.containerMenu != null) {
         for (Slot slot : mc.player.containerMenu.slots) {
            if (slot.index != excludedSlot && slot.container == mc.player.getInventory()) {
               ItemStack stack = slot.getItem();
               if (!this.hasCombinedName(stack)
                  && stack.getItem() instanceof PotionItem
                  && stack.getCount() >= minCount) {
                  PotionCombiner.EffectInfo effects = this.readPotionEffects(stack);
                  if (effects != null
                     && effects.type != PotionCombiner.PotionType.CROSS
                     && effects.type == PotionCombiner.PotionType.SINGLE
                     && effects.effectKey.equalsIgnoreCase(effectKey)
                     && (level < 0 || effects.level == level)) {
                     return slot;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Override
   public void migrateSessionState(Object oldOwner, Object newOwner) {
      if (oldOwner != newOwner) {
         if (currentOwner == oldOwner) {
            currentOwner = newOwner;
         }

         PotionCombiner.State state = statesByOwner.remove(oldOwner);
         if (state != null) {
            statesByOwner.put(newOwner, state);
         }
      }
   }

   private int findInventoryItem(Item item) {
      Inventory inventory = mc.player.getInventory();

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         if (inventory.items.get(slot).getItem() == item) {
            return slot;
         }
      }

      return -1;
   }

   private boolean isAutoSellEnabled() {
      sg.BotAccountConfig accountConfig = getCurrentAccountConfig();
      return accountConfig == null ? this.autoSell.getValue() : accountConfig.potionSell;
   }

   public PotionCombiner() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.mode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, SWIFTNESS_MODE_OPTION, STRENGTH_MODE_OPTION, STRENGTH_SPEED_MODE_OPTION, HEAL_REGEN_MODE_OPTION);
      this.experiencePrice = new TextSetting(EXPERIENCE_PRICE_LABEL, DEFAULT_EXPERIENCE_PRICE).numbersOnly();
      this.searchOpenStopwatch = new Stopwatch();
      this.auctionClickStopwatch = new Stopwatch();
      this.pageClickStopwatch = new Stopwatch();
      this.auctionContainerId = -1;
      this.experienceBeforePurchase = -1;
      this.balance = -1;
      this.autoSell = new BooleanSetting(AUTOSELL_LABEL, false);
      this.sellPrice = new TextSetting(SELL_PRICE_LABEL, DEFAULT_SELL_PRICE).numbersOnly().visibleWhen(this.autoSell::getValue);
      this.sellCount = new TextSetting(SELL_COUNT_LABEL, DEFAULT_SELL_COUNT).numbersOnly().visibleWhen(this.autoSell::getValue);
      this.autoInvisibility = new BooleanSetting(AUTO_INVISIBILITY_LABEL, false);
      this.storageStopwatch = new Stopwatch();
      this.sellOpenStopwatch = new Stopwatch();
      this.unusedStopwatch = new Stopwatch();
      this.afkTurnController = new sg.AfkTurnController();
      this.resultStopwatch = new Stopwatch();
      this.lastScreenKey = "";
      this.screenUnchangedSinceMillis = 0L;
      this.drinkingInvisibility = false;
      this.invisibilityUseStopwatch = new Stopwatch();
      this.sellStep = PotionCombiner.SgStep.OPEN;
      this.sellStepStopwatch = new Stopwatch();
      this.saleTotalPrice = 0L;
      this.saleStackSize = 1;
      this.random = new Random();
      this.remainingSplitClicks = 0;
      this.splitContainerId = -1;
      this.splitSourceSlot = -1;
      this.splitDestinationSlot = -1;
      this.splitClickStopwatch = new Stopwatch();
      this.sellPauseUntilMillis = 0L;
      this.sellCycleStarted = false;
      this.sellCooldownUntilMillis = 0L;
      this.lastSellStatus = "";
      this.setSessionScoped(true);
      this.addSettings(this.mode, this.experiencePrice, this.autoSell, this.sellPrice, this.sellCount, this.autoInvisibility);
   }

   private static sg.BotAccountConfig getCurrentAccountConfig() {
      try {
         String accountName = BotSessionManager.getInstance().getCurrentAccountName();
         return accountName == null ? null : sg.BotConfigStore.getInstance().find(accountName);
      } catch (Throwable ignoredAccountConfigFailure) {
         return null;
      }
   }

   private boolean clearAuctionStorage() {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (mc.screen == null) {
         if (this.storageStopwatch.hasElapsed(timing.storageOpenDelayMillis(this.storageStopwatch), true)) {
            mc.player.connection.sendCommand(AUCTION_OPEN_COMMAND);
         }

         return true;
      } else {
         if (!(mc.screen instanceof AbstractContainerScreen)) {
            return true;
         }

         String title = mc.screen.getTitle().getString();
         AbstractContainerMenu menu = mc.player.containerMenu;
         if (title.contains(STORAGE_TITLE)) {
            if (this.storageStopwatch.hasElapsed(timing.storageStepDelayMillis(this.storageStopwatch), true) && 52 < menu.slots.size()) {
               mc.gameMode.handleInventoryMouseClick(menu.containerId, 52, 0, ClickType.PICKUP, mc.player);
               this.storageFull = false;
               this.relistCooldownUntilMillis = System.currentTimeMillis() + timing.storageClearDelayMillis(this.storageStopwatch);
               mc.player.closeContainer();
            }

            return true;
         } else if (title.contains(AUCTION_TITLE)) {
            if (this.storageStopwatch.hasElapsed(timing.storageOpenDelayMillis(this.storageStopwatch), true) && 46 < menu.slots.size()) {
               sg.RandomizedInventoryClicks.clickPickup(menu.containerId, 46);
            }

            return true;
         } else {
            mc.player.closeContainer();
            return true;
         }
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      bindCurrentOwnerState();
      if (mc.player != null && mc.level != null) {
         this.closeUnchangedScreen();
         this.applyOwnerSignals();
         this.afkTurnController.tick(!this.rotatingDown);
         if (!this.updateAutoInvisibility()) {
            if (!this.isAutoSellEnabled() || !this.shouldClearStorage() || !this.clearAuctionStorage()) {
               if (!this.isAutoSellEnabled() || !this.updateAutoSell()) {
                  if (this.isAutoSellEnabled() && this.sellStep != PotionCombiner.SgStep.OPEN) {
                     this.recordSellStatus("onUpdate: движок активен (step=" + this.sellStep + "), блок наковальни");
                  } else if (System.currentTimeMillis() >= this.sellCooldownUntilMillis) {
                     if (mc.player.experienceLevel < this.requiredExperienceLevels()) {
                        if (!(mc.screen instanceof ChatScreen)) {
                           this.anvilOpen = false;
                           if (this.countExperienceBottles() > 0 && !this.isPurchasePending()) {
                              if (mc.player.containerMenu != null && mc.screen != null) {
                                 mc.player.closeContainer();
                              }

                              if (mc.screen == null) {
                                 this.useExperienceBottle();
                              }
                           } else {
                              this.buyExperienceBottles();
                           }
                        }
                     } else if (this.hasCraftInputs()) {
                        if (!(mc.screen instanceof AnvilScreen)) {
                           BlockPos anvilPosition = this.findNearbyAnvil(4);
                           if (anvilPosition == null) {
                              this.usingVirtualAnvil = true;
                              if (mc.screen == null && this.anvilOpenStopwatch.hasElapsed(VIRTUAL_ANVIL_COMMAND_INTERVAL_MILLIS, true)) {
                                 mc.player.connection.sendCommand(VIRTUAL_ANVIL_COMMAND);
                              }

                              return;
                           }

                           this.usingVirtualAnvil = false;
                           this.anvilOpen = false;
                           if (!this.afkTurnController.isActive()) {
                              this.lookAtBlock(anvilPosition);
                           }

                           HitResult hitResult = mc.player.pick(mc.player.blockInteractionRange(), 0.0F, false);
                           if (hitResult != null
                              && hitResult.getType() == HitResult.Type.BLOCK
                              && hitResult instanceof BlockHitResult blockHit
                              && mc.level.getBlockState(blockHit.getBlockPos()).getBlock() instanceof AnvilBlock
                              && this.anvilOpenStopwatch.hasElapsed(ANVIL_INTERACTION_INTERVAL_MILLIS, true)) {
                              mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, blockHit);
                           }
                        } else {
                           this.anvilOpen = true;
                        }

                        if (mc.screen instanceof AnvilScreen screen) {
                           AbstractContainerMenu menu = screen.getMenu();
                           Slot firstInputSlot = menu.getSlot(0);
                           Slot secondInputSlot = menu.getSlot(1);
                           Slot resultSlot = menu.getSlot(2);
                           boolean hasFirstInput = firstInputSlot.hasItem();
                           boolean hasSecondInput = secondInputSlot.hasItem();
                           boolean hasResult = resultSlot.hasItem();
                           if (hasResult) {
                              if (!this.waitingForAnvilResult) {
                                 this.waitingForAnvilResult = true;
                                 this.resultStopwatch.reset();
                              }

                              if (this.resultStopwatch.hasElapsedAtLeast(ANVIL_RESULT_TIMEOUT_MILLIS)) {
                                 mc.player.closeContainer();
                                 this.waitingForAnvilResult = false;
                                 this.anvilClickStopwatch.reset();
                              } else {
                                 if (this.anvilClickStopwatch.hasElapsedAtLeast(ANVIL_RESULT_CLICK_DELAY_MILLIS)) {
                                    this.renameCombinedResult(screen);
                                    this.takeAnvilResult(screen);
                                    this.anvilClickStopwatch.reset();
                                 }
                              }
                           } else {
                              this.waitingForAnvilResult = false;
                              if (hasFirstInput && hasSecondInput) {
                                 if (this.anvilClickStopwatch.hasElapsedAtLeast(ANVIL_INPUT_TIMEOUT_MILLIS)) {
                                    mc.player.closeContainer();
                                    this.anvilClickStopwatch.reset();
                                 }
                              } else if (this.anvilClickStopwatch.hasElapsedAtLeast(this.anvilClickDelayMillis())) {
                                 String firstEffectKey;
                                 String secondEffectKey;
                                 int firstLevel;
                                 int secondLevel;
                                 if (this.isMode(CRAFT_SWIFTNESS_MODE)) {
                                    firstEffectKey = FIRST_SWIFTNESS_INPUT_KEY;
                                    firstLevel = 2;
                                    secondEffectKey = SECOND_SWIFTNESS_INPUT_KEY;
                                    secondLevel = 2;
                                 } else if (this.isMode(CRAFT_STRENGTH_MODE)) {
                                    firstEffectKey = FIRST_STRENGTH_INPUT_KEY;
                                    firstLevel = 2;
                                    secondEffectKey = SECOND_STRENGTH_INPUT_KEY;
                                    secondLevel = 2;
                                 } else if (this.isMode(CRAFT_STRENGTH_SPEED_MODE)) {
                                    firstEffectKey = CROSS_STRENGTH_INPUT_KEY;
                                    firstLevel = 3;
                                    secondEffectKey = CROSS_SWIFTNESS_INPUT_KEY;
                                    secondLevel = 3;
                                 } else {
                                    if (!this.isMode(CRAFT_HEAL_REGEN_MODE)) {
                                       return;
                                    }

                                    firstEffectKey = HEAL_INPUT_KEY;
                                    firstLevel = 2;
                                    secondEffectKey = REGEN_INPUT_KEY;
                                    secondLevel = -1;
                                 }

                                 if (!hasFirstInput) {
                                    Slot firstPotionSlot = this.findCraftPotionSlot(firstEffectKey, firstLevel, 1, -1);
                                    if (firstPotionSlot == null) {
                                       this.anvilClickStopwatch.reset();
                                    } else {
                                       this.placeSinglePotionInAnvil(screen, firstPotionSlot, 0);
                                       this.anvilClickStopwatch.reset();
                                    }
                                 } else if (!hasSecondInput) {
                                    Slot secondPotionSlot = this.findCraftPotionSlot(secondEffectKey, secondLevel, 1, -1);
                                    if (secondPotionSlot == null) {
                                       this.anvilClickStopwatch.reset();
                                    } else {
                                       this.placeSinglePotionInAnvil(screen, secondPotionSlot, 1);
                                       this.anvilClickStopwatch.reset();
                                    }
                                 }
                              }
                           }
                        }
                     } else {
                        if (mc.screen instanceof AnvilScreen recoveryScreen) {
                           AbstractContainerMenu recoveryMenu = recoveryScreen.getMenu();
                           boolean recoveryFirstInput = recoveryMenu.getSlot(0).hasItem();
                           boolean recoverySecondInput = recoveryMenu.getSlot(1).hasItem();
                           boolean recoveryResult = recoveryMenu.getSlot(2).hasItem();
                           if (recoveryFirstInput && recoverySecondInput || recoveryResult) {
                              if (this.anvilClickStopwatch.hasElapsedAtLeast(ANVIL_RESULT_RECOVERY_DELAY_MILLIS)) {
                                 this.renameCombinedResult(recoveryScreen);
                                 this.takeAnvilResult(recoveryScreen);
                                 this.anvilClickStopwatch.reset();
                              }

                              return;
                           }

                           if ((recoveryFirstInput || recoverySecondInput) && this.anvilClickStopwatch.hasElapsed(ANVIL_INPUT_RECOVERY_DELAY_MILLIS, true)) {
                              if (recoveryFirstInput) {
                                 mc.gameMode.handleInventoryMouseClick(recoveryMenu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
                              } else {
                                 mc.gameMode.handleInventoryMouseClick(recoveryMenu.containerId, 1, 0, ClickType.QUICK_MOVE, mc.player);
                              }

                              return;
                           }

                           if (!recoveryFirstInput && !recoverySecondInput && !recoveryResult) {
                              mc.player.closeContainer();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean mergePotionStacks(String effectKey, int level, int count) {
      Inventory inventory = mc.player.getInventory();
      int containerId = mc.player.inventoryMenu.containerId;
      int firstInventorySlot = -1;

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         if (this.matchesPotion(inventory.items.get(slot), effectKey, level)) {
            firstInventorySlot = slot;
            break;
         }
      }

      if (firstInventorySlot != -1 && inventory.getItem(firstInventorySlot).getCount() < count) {
         int secondInventorySlot = -1;

         for (int slot = firstInventorySlot + 1;
            slot < inventory.items.size();
            slot++
         ) {
            ItemStack stack = inventory.items.get(slot);
            if (this.matchesPotion(stack, effectKey, level)
               && ItemStack.isSameItemSameComponents(stack, inventory.getItem(firstInventorySlot))) {
               secondInventorySlot = slot;
               break;
            }
         }

         if (secondInventorySlot == -1) {
            return false;
         }

         int firstMenuSlot = this.inventoryIndexToPlayerMenuSlot(firstInventorySlot);
         int secondMenuSlot = this.inventoryIndexToPlayerMenuSlot(secondInventorySlot);
         mc.gameMode.handleInventoryMouseClick(containerId, secondMenuSlot, 0, ClickType.PICKUP, mc.player);
         mc.gameMode.handleInventoryMouseClick(containerId, firstMenuSlot, 0, ClickType.PICKUP, mc.player);
         if (!mc.player.containerMenu.getCarried().isEmpty()) {
            mc.gameMode.handleInventoryMouseClick(containerId, secondMenuSlot, 0, ClickType.PICKUP, mc.player);
         }

         return true;
      } else {
         return false;
      }
   }

   private void beginSellCycle() {
      if (!this.sellCycleStarted) {
         this.sellCycleStarted = true;
         this.sellPauseUntilMillis = 0L;
      }
   }

   private boolean rotateDownForExperience() {
      float pitch = mc.player.getXRot();
      if (pitch >= DOWN_ROTATION_COMPLETE_PITCH) {
         this.rotatingDown = false;
         mc.player.setXRot(DOWN_ROTATION_SNAP_PITCH);
         return true;
      }

      if (!this.rotatingDown) {
         this.rotatingDown = true;
         this.downRotationStartPitch = pitch;
         this.downRotationStartedMillis = System.currentTimeMillis();
      }

      long elapsedMillis = System.currentTimeMillis() - this.downRotationStartedMillis;
      float progress = (float)elapsedMillis / DOWN_ROTATION_DURATION_MILLIS;
      if (progress > 1.0F) {
         progress = 1.0F;
      }

      float easedProgress = progress * progress * (SMOOTHSTEP_COEFFICIENT - 2.0F * progress);
      mc.player.setXRot(this.downRotationStartPitch + (DOWN_ROTATION_TARGET_PITCH - this.downRotationStartPitch) * easedProgress);
      if (progress >= 1.0F) {
         this.rotatingDown = false;
         mc.player.setXRot(DOWN_ROTATION_FINAL_PITCH);
         return true;
      } else {
         return false;
      }
   }

   private void placeSinglePotionInAnvil(AnvilScreen screen, Slot sourceSlot, int destinationSlot) {
      int stackCount = sourceSlot.getItem().getCount();
      if (stackCount <= 1) {
         this.leftClickAnvilSlot(screen, sourceSlot.index);
         this.leftClickAnvilSlot(screen, destinationSlot);
      } else {
         this.leftClickAnvilSlot(screen, sourceSlot.index);
         this.rightClickAnvilSlot(screen, destinationSlot);
         this.leftClickAnvilSlot(screen, sourceSlot.index);
      }
   }

   private void restoreOwnerState(PotionCombiner.State state) {
      this.experienceUseStopwatch = state.experienceUseStopwatch;
      this.anvilOpenStopwatch = state.anvilOpenStopwatch;
      this.anvilClickStopwatch = state.anvilClickStopwatch;
      this.searchOpenStopwatch = state.searchOpenStopwatch;
      this.auctionClickStopwatch = state.auctionClickStopwatch;
      this.auctionOpenedMillis = state.auctionOpenedMillis;
      this.pendingPurchaseMillis = state.pendingPurchaseMillis;
      this.experienceBeforePurchase = state.experienceBeforePurchase;
      this.auctionPagesVisited = state.auctionPagesVisited;
      this.balance = state.balance;
      this.anvilOpen = state.anvilOpen;
      this.usingVirtualAnvil = state.usingVirtualAnvil;
      this.downRotationStartPitch = state.downRotationStartPitch;
      this.downRotationStartedMillis = state.downRotationStartedMillis;
      this.rotatingDown = state.rotatingDown;
      this.storageStopwatch = state.storageStopwatch;
      this.sellOpenStopwatch = state.sellOpenStopwatch;
      this.unusedStopwatch = state.unusedStopwatch;
      this.storageFull = state.storageFull;
      this.lastSellMillis = state.lastSellMillis;
      this.hasListedPotions = state.hasListedPotions;
      this.relistCooldownUntilMillis = state.relistCooldownUntilMillis;
      this.resultStopwatch = state.resultStopwatch;
      this.waitingForAnvilResult = state.waitingForAnvilResult;
      this.drinkingInvisibility = state.drinkingInvisibility;
      this.invisibilityUseStopwatch = state.invisibilityUseStopwatch;
      this.lastScreenKey = state.lastScreenKey;
      this.screenUnchangedSinceMillis = state.screenUnchangedSinceMillis;
      this.sellStep = state.sellStep;
      this.sellStepStopwatch = state.sellStepStopwatch;
      this.saleTotalPrice = state.saleTotalPrice;
      this.saleStackSize = state.saleStackSize;
      this.sellPauseUntilMillis = state.sellPauseUntilMillis;
      this.sellCycleStarted = state.sellCycleStarted;
      this.sellCooldownUntilMillis = state.sellCooldownUntilMillis;
      this.lastSellStatus = state.lastSellStatus;
      this.pageClickStopwatch = state.pageClickStopwatch;
      this.auctionContainerId = state.auctionContainerId;
      this.thoughtActionCount = state.thoughtActionCount;
      this.nextThoughtActionCount = state.nextThoughtActionCount;
      this.thoughtPauseUntilMillis = state.thoughtPauseUntilMillis;
      this.insufficientBalanceAttempts = state.insufficientBalanceAttempts;
      this.maxInsufficientBalanceAttempts = state.maxInsufficientBalanceAttempts;
      this.balanceCooldownUntilMillis = state.balanceCooldownUntilMillis;
      this.remainingSplitClicks = state.remainingSplitClicks;
      this.splitContainerId = state.splitContainerId;
      this.splitSourceSlot = state.splitSourceSlot;
      this.splitDestinationSlot = state.splitDestinationSlot;
      this.splitClickStopwatch = state.splitClickStopwatch;
      this.afkTurnController = state.afkTurnController;
   }

   private PotionCombiner.Placed placeSaleStack(Predicate<ItemStack> predicate, int count) {
      this.remainingSplitClicks = 0;
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return PotionCombiner.Placed.NONE;
      }

      if (!menu.getCarried().isEmpty()) {
         return PotionCombiner.Placed.NONE;
      }

      Inventory inventory = mc.player.getInventory();
      int containerId = menu.containerId;
      int destinationSlot = this.findEmptyContainerSlot();
      if (destinationSlot == -1) {
         return PotionCombiner.Placed.NONE;
      }

      int emptyInventorySlots = 0;

      for (int slot = 0; slot < 36; slot++) {
         if (inventory.getItem(slot).isEmpty()) {
            emptyInventorySlots++;
         }
      }

      int sourceInventorySlot = -1;

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty()
            && predicate.test(stack)
            && stack.getCount() >= count) {
            sourceInventorySlot = slot;
            break;
         }
      }

      if (sourceInventorySlot == -1) {
         return PotionCombiner.Placed.NONE;
      }

      int stackCount = inventory.getItem(sourceInventorySlot).getCount();
      int saleCount = count;
      int sourceMenuSlot = this.inventoryIndexToContainerSlot(sourceInventorySlot);
      if (sourceMenuSlot == -1) {
         return PotionCombiner.Placed.NONE;
      }

      if (saleCount >= stackCount) {
         mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
         mc.gameMode.handleInventoryMouseClick(containerId, destinationSlot, 0, ClickType.PICKUP, mc.player);
         if (!menu.getCarried().isEmpty()) {
            mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            return PotionCombiner.Placed.NONE;
         } else {
            return PotionCombiner.Placed.DONE;
         }
      } else {
         if (emptyInventorySlots < 1) {
            return PotionCombiner.Placed.NONE;
         }

         mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
         if (menu.getCarried().isEmpty()) {
            return PotionCombiner.Placed.NONE;
         }

         if (getTimingConfig().humanizationEnabled()) {
            this.remainingSplitClicks = saleCount;
            this.splitContainerId = containerId;
            this.splitSourceSlot = sourceMenuSlot;
            this.splitDestinationSlot = destinationSlot;
            return PotionCombiner.Placed.SPLITTING;
         }

         for (int clickIndex = 0; clickIndex < saleCount; clickIndex++) {
            mc.gameMode.handleInventoryMouseClick(containerId, destinationSlot, 1, ClickType.PICKUP, mc.player);
         }

         mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
         return PotionCombiner.Placed.DONE;
      }
   }

   private void resetAutomation() {
      if (this.drinkingInvisibility) {
         this.setUsingMainHandItem(false);
         this.drinkingInvisibility = false;
      }

      this.usingVirtualAnvil = false;
      this.rotatingDown = false;
      this.anvilOpen = false;
      this.storageFull = false;
      this.hasListedPotions = false;
      this.relistCooldownUntilMillis = 0L;
      this.lastSellMillis = 0L;
      this.pendingPurchaseMillis = 0L;
      this.experienceBeforePurchase = -1;
      this.auctionContainerId = -1;
      this.auctionOpenedMillis = 0L;
      this.auctionPagesVisited = 0;
      this.balance = -1;
      this.resetSellEngine();
      this.sellCooldownUntilMillis = 0L;
      this.afkTurnController.cancel();
      this.thoughtActionCount = 0;
      this.nextThoughtActionCount = 0;
      this.thoughtPauseUntilMillis = 0L;
      this.insufficientBalanceAttempts = 0;
      this.maxInsufficientBalanceAttempts = 0;
      this.balanceCooldownUntilMillis = 0L;
   }

   private int findPotionStackForCount(String effectKey, int level, int count) {
      Inventory inventory = mc.player.getInventory();
      int largerStackSlot = -1;
      int firstMatchingSlot = -1;

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         if (this.matchesPotion(inventory.items.get(slot), effectKey, level)) {
            int stackCount = inventory.items.get(slot).getCount();
            if (stackCount == count) {
               return slot;
            }

            if (stackCount > count && largerStackSlot == -1) {
               largerStackSlot = slot;
            }

            if (firstMatchingSlot == -1) {
               firstMatchingSlot = slot;
            }
         }
      }

      return largerStackSlot != -1 ? largerStackSlot : firstMatchingSlot;
   }

   private boolean clickNextAuctionPage() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null || 51 >= menu.slots.size()) {
         return false;
      }

      if (menu.getSlot(51).getItem().isEmpty()) {
         return false;
      }

      sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, 51);
      return true;
   }

   private int inventoryIndexToPlayerMenuSlot(int inventoryIndex) {
      if (inventoryIndex >= 9 && inventoryIndex <= 35) {
         return inventoryIndex;
      } else {
         return inventoryIndex >= 0 && inventoryIndex <= 8 ? inventoryIndex + 36 : inventoryIndex;
      }
   }

   private int countReadyPotions() {
      String effectKey;
      int level;
      if (this.isMode(COUNT_SWIFTNESS_MODE)) {
         effectKey = COUNT_SWIFTNESS_KEY;
         level = 3;
      } else if (this.isMode(COUNT_STRENGTH_MODE)) {
         effectKey = COUNT_STRENGTH_KEY;
         level = 3;
      } else if (this.isMode(COUNT_STRENGTH_SPEED_MODE)) {
         effectKey = COUNT_STRENGTH_SPEED_KEY;
         level = -1;
      } else {
         if (!this.isMode(COUNT_HEAL_REGEN_MODE)) {
            return 0;
         }

         effectKey = COUNT_HEAL_REGEN_KEY;
         level = -1;
      }

      return this.countMatchingPotions(effectKey, level);
   }

   private int countEmptyContainerSlots() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return 0;
      }

      int containerSlotCount = this.getContainerSlotCount();
      int emptyCount = 0;

      for (int slot = 0; slot < containerSlotCount; slot++) {
         if (menu.getSlot(slot).getItem().isEmpty()) {
            emptyCount++;
         }
      }

      return emptyCount;
   }

   private void takeAnvilResult(AnvilScreen screen) {
      Slot resultSlot = screen.getMenu().getSlot(2);
      if (resultSlot.hasItem()) {
         mc.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, 2, 0, ClickType.QUICK_MOVE, mc.player);
      }
   }

   private void lookAtBlock(BlockPos block) {
      if (block != null) {
         Vec3 eye = mc.player.getEyePosition();
         double deltaX = block.getX() + LOOK_BLOCK_CENTER_X - eye.x;
         double deltaY = block.getY() + LOOK_BLOCK_CENTER_Y - eye.y;
         double deltaZ = block.getZ() + LOOK_BLOCK_CENTER_Z - eye.z;
         double horizontalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - LOOK_YAW_OFFSET_DEGREES);
         float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
         mc.player.setYRot(yaw);
         mc.player.setXRot(Mth.clamp(pitch, MIN_LOOK_PITCH, MAX_LOOK_PITCH));
      }
   }

   private int getContainerSlotCount() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return 0;
      }

      int containerSlotCount = menu.slots.size() - 36;
      return Math.max(containerSlotCount, 0);
   }

   private int largestMatchingStack(Predicate<ItemStack> predicate) {
      Inventory inventory = mc.player.getInventory();
      int largestCount = 0;

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty() && predicate.test(stack)) {
            largestCount = Math.max(largestCount, stack.getCount());
         }
      }

      return largestCount;
   }

   private boolean updateAutoInvisibility() {
      if (!this.autoInvisibility.getValue()) {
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
         int invisibilitySlot = this.findInvisibilityPotion();
         if (invisibilitySlot == -1) {
            if (this.drinkingInvisibility) {
               this.setUsingMainHandItem(false);
               this.drinkingInvisibility = false;
            }

            this.sendNotification(NO_INVISIBILITY_NOTIFICATION, NO_INVISIBILITY_STATUS);
            BotSessionManager.getInstance().revokeCurrentModule(this);
            return true;
         } else if (mc.screen != null) {
            if (this.drinkingInvisibility) {
               this.setUsingMainHandItem(false);
               this.drinkingInvisibility = false;
            }

            mc.player.closeContainer();
            this.invisibilityUseStopwatch.reset();
            return true;
         } else {
            if (!this.invisibilityUseStopwatch.hasElapsed(INVISIBILITY_USE_DELAY_MILLIS, false)) {
               return true;
            }

            Inventory inventory = mc.player.getInventory();
            if (invisibilitySlot >= 9) {
               mc.gameMode
                  .handleInventoryMouseClick(
                     mc.player.inventoryMenu.containerId,
                     this.inventoryIndexToPlayerMenuSlot(invisibilitySlot),
                     inventory.selected,
                     ClickType.SWAP,
                     mc.player
                  );
               this.invisibilityUseStopwatch.reset();
               return true;
            }

            if (inventory.selected != invisibilitySlot) {
               inventory.selected = invisibilitySlot;
               this.invisibilityUseStopwatch.reset();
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

   private long roundSalePrice(long totalPrice, boolean fullBatch) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      if (totalPrice <= 0L) {
         return 1L;
      }

      if (!timing.humanizationEnabled()) {
         return totalPrice;
      }

      long roundTo = timing.roundPriceToNearest();
      if (fullBatch) {
         return roundTo <= 0L
            ? totalPrice
            : Math.max(roundTo, Math.round((double)totalPrice / roundTo) * roundTo);
      }

      if (!timing.alwaysRoundRemainder()) {
         return totalPrice;
      }

      long remainderRoundTo = timing.remainderRoundTo();
      if (remainderRoundTo <= 0L) {
         remainderRoundTo = roundTo > 0L ? roundTo : (totalPrice >= LARGE_REMAINDER_PRICE_THRESHOLD ? 1000 : 100);
      }

      long roundedPrice = totalPrice / remainderRoundTo * remainderRoundTo;
      return roundedPrice > 0L ? roundedPrice : totalPrice;
   }

   private static String transposeSearchCharacters(String text) {
      if (text != null && text.length() >= 4) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         char[] characters = text.toCharArray();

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

         return text;
      } else {
         return text;
      }
   }

   private void splitInventoryStack(int inventoryIndex, int count) {
      Inventory inventory = mc.player.getInventory();
      int containerId = mc.player.inventoryMenu.containerId;
      int sourceMenuSlot = this.inventoryIndexToPlayerMenuSlot(inventoryIndex);
      ItemStack stack = inventory.getItem(inventoryIndex);
      if (!stack.isEmpty() && count < stack.getCount()) {
         int emptyMenuSlot = -1;

         for (int slot = 0; slot < 36; slot++) {
            int menuSlot = this.inventoryIndexToPlayerMenuSlot(slot);
            if (inventory.getItem(slot).isEmpty() && menuSlot != sourceMenuSlot) {
               emptyMenuSlot = menuSlot;
               break;
            }
         }

         if (emptyMenuSlot != -1) {
            mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            if (!mc.player.containerMenu.getCarried().isEmpty()) {
               for (int clickIndex = 0; clickIndex < count; clickIndex++) {
                  mc.gameMode.handleInventoryMouseClick(containerId, emptyMenuSlot, 1, ClickType.PICKUP, mc.player);
               }

               mc.gameMode.handleInventoryMouseClick(containerId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
            }
         }
      }
   }

   private boolean isSellScreen() {
      if (!(mc.screen instanceof AbstractContainerScreen)) {
         return false;
      }

      try {
         String title = mc.screen.getTitle().getString();
         return title != null && title.contains(SELL_SCREEN_TITLE_TOKEN);
      } catch (Throwable ignoredTitleFailure) {
         return false;
      }
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   private void leftClickAnvilSlot(AnvilScreen screen, int slot) {
      mc.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, slot, 0, ClickType.PICKUP, mc.player);
   }

   private boolean hasReadyPotions() {
      if (this.isMode(READY_SWIFTNESS_MODE)) {
         return this.countUncombinedPotions(READY_SWIFTNESS_KEY, 3) >= 1;
      } else if (this.isMode(READY_STRENGTH_MODE)) {
         return this.countUncombinedPotions(READY_STRENGTH_KEY, 3) >= 1;
      } else if (this.isMode(READY_STRENGTH_SPEED_MODE)) {
         return this.countCrossPotions(READY_STRENGTH_SPEED_KEY) >= 1;
      } else {
         return this.isMode(READY_HEAL_REGEN_MODE) ? this.countCrossPotions(READY_HEAL_REGEN_KEY) >= 1 : false;
      }
   }

   private boolean advanceSellEngine(Predicate<ItemStack> predicate, int unitPrice, int count) {
      sg.AutomationTimingConfig timing = getTimingConfig();
      switch (this.sellStep) {
         case OPEN:
            boolean fullBatch = true;
            if (!this.hasMatchingStack(predicate, count)) {
               int largestCount = this.largestMatchingStack(predicate);
               if (largestCount < 1) {
                  this.recordSellStatus(SELL_OPEN_NO_STACK_STATUS);
                  return true;
               }

               count = largestCount;
               fullBatch = false;
            }

            if (unitPrice <= 0) {
               this.recordSellStatus(SELL_OPEN_INVALID_PRICE_STATUS);
               return true;
            } else {
               this.saleStackSize = count;
               this.saleTotalPrice = this.roundSalePrice((long)unitPrice * count, fullBatch);
               this.beginSellCycle();
               if (this.isSellPaused()) {
                  this.recordSellStatus(SELL_OPEN_PAUSED_STATUS);
                  return false;
               } else {
                  if (this.isThoughtPaused()) {
                     this.recordSellStatus(SELL_OPEN_THOUGHT_STATUS);
                     return false;
                  }

                  if (this.sellOpenStopwatch.hasElapsed(timing.openSellGuiDelayMillis(this.sellOpenStopwatch), true)) {
                     mc.player.connection.sendCommand("ah sellgui " + this.saleTotalPrice);
                     this.recordSellStatus("OPEN -> шлю 'ah sellgui " + this.saleTotalPrice + "' stackSize=" + this.saleStackSize);
                     this.sellStepStopwatch.reset();
                     this.sellStep = PotionCombiner.SgStep.WAIT_OPEN;
                  } else {
                     this.recordSellStatus(SELL_OPEN_TIMER_STATUS);
                  }

                  return false;
               }
            }
         case WAIT_OPEN:
            if (this.sellStepStopwatch.hasElapsed(timing.sellOpenTimeoutMillis(), false)) {
               this.recordSellStatus("WAIT_OPEN: таймаут 5с, окно не открылось. screen=" + this.getScreenClassName());
               if (mc.screen != null) {
                  mc.player.closeContainer();
               }

               this.sellStep = PotionCombiner.SgStep.OPEN;
               this.sellCycleStarted = false;
               return false;
            }

            if (this.isSellScreen()) {
               this.recordSellStatus(SELL_WINDOW_OPEN_STATUS);
               this.sellStepStopwatch.reset();
               this.sellStep = PotionCombiner.SgStep.DELAY;
            } else {
               this.recordSellStatus("WAIT_OPEN: жду окно. screen=" + this.getScreenClassName() + " title='" + this.getScreenTitle() + "'");
            }

            return false;
         case DELAY:
            if (!this.sellStepStopwatch.hasElapsed(timing.afterSellOpenDelayMillis(this.sellStepStopwatch), false)) {
               return false;
            } else if (!this.isSellScreen()) {
               this.recordSellStatus(SELL_DELAY_WINDOW_CLOSED_STATUS);
               this.sellStep = PotionCombiner.SgStep.OPEN;
               this.sellCycleStarted = false;
               return false;
            } else {
               int emptySlots = this.countEmptyContainerSlots();
               this.recordSellStatus("DELAY: пустых слотов=" + emptySlots);
               if (emptySlots < 1) {
                  mc.player.closeContainer();
                  this.storageFull = true;
                  this.relistCooldownUntilMillis = 0L;
                  this.storageStopwatch.reset();
                  this.sellStep = PotionCombiner.SgStep.OPEN;
                  this.sellCycleStarted = false;
                  return false;
               }

               this.sellStep = PotionCombiner.SgStep.PLACE;
               return false;
            }
         case PLACE:
            if (!this.sellStepStopwatch.hasElapsed(timing.sellPlaceDelayMillis(this.sellStepStopwatch), true)) {
               return false;
            } else if (!this.isSellScreen()) {
               this.recordSellStatus(SELL_PLACE_WINDOW_CLOSED_STATUS);
               this.sellStep = PotionCombiner.SgStep.OPEN;
               this.sellCycleStarted = false;
               return false;
            } else {
               PotionCombiner.Placed placed = this.placeSaleStack(predicate, this.saleStackSize);
               this.recordSellStatus("PLACE: placed=" + placed);
               if (placed == PotionCombiner.Placed.SPLITTING) {
                  this.splitClickStopwatch.reset();
                  this.sellStep = PotionCombiner.SgStep.SPLIT;
                  return false;
               } else {
                  if (placed == PotionCombiner.Placed.DONE) {
                     return false;
                  }

                  this.sellStep = PotionCombiner.SgStep.CONFIRM;
                  this.sellStepStopwatch.reset();
                  return false;
               }
            }
         case SPLIT:
            if (!this.advanceSaleSplit()) {
               return false;
            }

            this.sellStep = PotionCombiner.SgStep.PLACE;
            this.sellStepStopwatch.reset();
            return false;
         case CONFIRM:
            if (!this.sellStepStopwatch.hasElapsed(timing.sellConfirmDelayMillis(this.sellStepStopwatch), true)) {
               return false;
            } else if (!this.isSellScreen()) {
               this.recordSellStatus(SELL_CONFIRM_WINDOW_CLOSED_STATUS);
               this.sellStep = PotionCombiner.SgStep.OPEN;
               this.sellCycleStarted = false;
               return false;
            } else {
               int confirmSlot = this.findSellConfirmSlot();
               this.recordSellStatus("CONFIRM: paper слот=" + confirmSlot);
               if (confirmSlot == -1) {
                  mc.player.closeContainer();
                  this.sellStep = PotionCombiner.SgStep.OPEN;
                  this.sellCycleStarted = false;
                  return false;
               }

               mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, confirmSlot, 0, ClickType.PICKUP, mc.player);
               this.hasListedPotions = true;
               this.lastSellMillis = System.currentTimeMillis();
               int cooldownMillis = 500 + this.random.nextInt(501);
               this.sellCooldownUntilMillis = System.currentTimeMillis() + cooldownMillis;
               this.sellStep = PotionCombiner.SgStep.OPEN;
               this.sellCycleStarted = false;
               this.advanceThoughtPause();
               return false;
            }
         default:
            return false;
      }
   }

   private boolean refreshExperienceAuction() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu != null && 49 < menu.slots.size()) {
         ItemStack refreshButton = menu.getSlot(49).getItem();
         if (!refreshButton.isEmpty()
            && (refreshButton.getItem() == Items.NETHER_STAR || refreshButton.getItem() == Items.PAPER)) {
            sg.RandomizedInventoryClicks.clickRandomized(menu.containerId, 49);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void useExperienceBottle() {
      if (mc.player.experienceLevel < this.requiredExperienceLevels()) {
         if (this.findNearbyAnvil(4) != null || this.rotateDownForExperience()) {
            long delayMillis = mc.player.experienceLevel >= this.requiredExperienceLevels() - 1 ? NEAR_TARGET_EXPERIENCE_USE_DELAY_MILLIS : EXPERIENCE_USE_DELAY_MILLIS;
            if (this.experienceUseStopwatch.hasElapsedAtLeast(delayMillis)) {
               Inventory inventory = mc.player.getInventory();
               int bottleSlot = this.findInventoryItem(Items.EXPERIENCE_BOTTLE);
               if (bottleSlot != -1) {
                  if (bottleSlot < 9) {
                     inventory.selected = bottleSlot;
                  } else {
                     mc.gameMode
                        .handleInventoryMouseClick(
                           mc.player.inventoryMenu.containerId,
                           this.inventoryIndexToPlayerMenuSlot(bottleSlot),
                           inventory.selected,
                           ClickType.SWAP,
                           mc.player
                        );
                  }

                  AABB nearbyBounds = mc.player.getBoundingBox().inflate(1.0);

                  for (Player otherPlayer : mc.level.getEntitiesOfClass(Player.class, nearbyBounds)) {
                     if (otherPlayer != mc.player && !BotSessionManager.getInstance().isActiveAccountName(otherPlayer.getGameProfile().getName())) {
                        return;
                     }
                  }

                  mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                  this.experienceUseStopwatch.reset();
               }
            }
         }
      }
   }

   @Override
   protected void onEnabled() {
      bindCurrentOwnerState();
      super.onEnabled();
      if (this.getKeybind() == -1 && !BotSessionManager.getInstance().isInternalModuleChange() && BotSessionManager.getInstance().isForegroundOwnerContext()) {
         this.setEnabled(false);
         this.revokeCurrentOwner();
         ClientChat.send(MISSING_KEYBIND_MESSAGE);
      } else if (mc.player != null) {
         if (this.autoInvisibility.getValue() && this.findInvisibilityPotion() == -1) {
            ClientChat.send(MISSING_INVISIBILITY_MESSAGE);
            this.setEnabled(false);
            this.revokeCurrentOwner();
         } else {
            this.storageFull = false;
            this.hasListedPotions = false;
            this.lastSellMillis = 0L;
            this.relistCooldownUntilMillis = 0L;
            if (!this.hasCraftInputs() && (!this.isAutoSellEnabled() || !this.hasReadyPotions())) {
               ClientChat.send("§c[PotionCombiner] Недостаточно зелий для режима \"" + this.getModeName() + "\" (нужно минимум 2 или готовые зелья для продажи)");
               this.setEnabled(false);
               this.revokeCurrentOwner();
            }
         }
      }
   }

   private int findInvisibilityPotion() {
      if (mc.player == null) {
         return -1;
      }

      Inventory inventory = mc.player.getInventory();

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         if (this.isInvisibilityPotion(inventory.items.get(slot))) {
            return slot;
         }
      }

      return -1;
   }

   private void recordSellStatus(String status) {
      if (!status.equals(this.lastSellStatus)) {
         this.lastSellStatus = status;
      }
   }

   private boolean isSellPaused() {
      return System.currentTimeMillis() < this.sellPauseUntilMillis;
   }

   private void applyOwnerSignals() {
      PotionCombiner.Signals signals = getOwnerSignals(BotSessionManager.getInstance().getCurrentOwnerKey());
      if (signals.storageFull) {
         signals.storageFull = false;
         if (this.isAutoSellEnabled()) {
            this.storageFull = true;
            this.relistCooldownUntilMillis = 0L;
            this.storageStopwatch.reset();
         }
      }

      if (signals.storageEmpty) {
         signals.storageEmpty = false;
         if (this.isAutoSellEnabled()) {
            if (this.countReadyPotions() == 0 && !this.hasCraftInputs()) {
               BotSessionManager.getInstance().revokeCurrentModule(this);
            } else {
               this.storageFull = false;
            }
         }
      }

      if (signals.afkRejected) {
         signals.afkRejected = false;
         this.afkTurnController.start();
         this.searchOpenStopwatch.reset();
         this.sellOpenStopwatch.reset();
         this.storageStopwatch.reset();
      }
   }

   private boolean isMode(String modeName) {
      return modeName.equals(this.getModeName());
   }

   private boolean hasAnvilItems() {
      if (mc.screen instanceof AnvilScreen screen) {
         AbstractContainerMenu menu = screen.getMenu();
         return menu.slots.size() <= 2
            ? false
            : menu.getSlot(0).hasItem()
               || menu.getSlot(1).hasItem()
               || menu.getSlot(2).hasItem();
      } else {
         return false;
      }
   }

   private int findEmptyContainerSlot() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null) {
         return -1;
      }

      int containerSlotCount = this.getContainerSlotCount();

      for (int slot = 0; slot < containerSlotCount; slot++) {
         if (menu.getSlot(slot).getItem().isEmpty()) {
            return slot;
         }
      }

      return -1;
   }

   private int inventoryIndexToContainerSlot(int inventoryIndex) {
      int containerSlotCount = this.getContainerSlotCount();
      if (containerSlotCount <= 0) {
         return -1;
      } else {
         return inventoryIndex >= 9
            ? containerSlotCount + (inventoryIndex - 9)
            : containerSlotCount + 27 + inventoryIndex;
      }
   }

   private boolean hasCombinedName(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         Component customName = stack.get(DataComponents.CUSTOM_NAME);
         return customName == null ? false : customName.getString().toLowerCase().contains(COMBINED_NAME_TOKEN);
      } else {
         return false;
      }
   }

   private String getSellCountText() {
      sg.BotAccountConfig accountConfig = getCurrentAccountConfig();
      return accountConfig != null && !accountConfig.potionSellCount.isEmpty() ? accountConfig.potionSellCount : this.sellCount.getValue();
   }

   private PotionCombiner.EffectInfo readPotionEffects(ItemStack stack) {
      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      if (contents == null) {
         return null;
      }

      int speedLevel = 0;
      int strengthLevel = 0;
      int healLevel = 0;
      int regenLevel = 0;

      for (MobEffectInstance effect : contents.getAllEffects()) {
         if (effect.getEffect() == MobEffects.MOVEMENT_SPEED) {
            speedLevel = effect.getAmplifier() + 1;
         } else if (effect.getEffect() == MobEffects.DAMAGE_BOOST) {
            strengthLevel = effect.getAmplifier() + 1;
         } else if (effect.getEffect() == MobEffects.HEAL) {
            healLevel = effect.getAmplifier() + 1;
         } else if (effect.getEffect() == MobEffects.REGENERATION) {
            regenLevel = effect.getAmplifier() + 1;
         }
      }

      if (speedLevel > 0 && strengthLevel > 0) {
         return new PotionCombiner.EffectInfo(PotionCombiner.PotionType.CROSS, STRENGTH_SPEED_EFFECT_KEY, 0);
      } else if (healLevel > 0 && regenLevel > 0) {
         return new PotionCombiner.EffectInfo(PotionCombiner.PotionType.CROSS, HEAL_REGEN_EFFECT_KEY, 0);
      } else if (speedLevel > 0) {
         return new PotionCombiner.EffectInfo(PotionCombiner.PotionType.SINGLE, SWIFTNESS_EFFECT_KEY, speedLevel);
      } else if (strengthLevel > 0) {
         return new PotionCombiner.EffectInfo(PotionCombiner.PotionType.SINGLE, STRENGTH_EFFECT_KEY, strengthLevel);
      } else if (healLevel > 0) {
         return new PotionCombiner.EffectInfo(PotionCombiner.PotionType.SINGLE, HEAL_EFFECT_KEY, healLevel);
      } else {
         return regenLevel > 0 ? new PotionCombiner.EffectInfo(PotionCombiner.PotionType.SINGLE, REGEN_EFFECT_KEY, regenLevel) : null;
      }
   }

   private void buyExperienceBottles() {
      this.readBalance();
      if (this.pendingPurchaseMillis > 0L) {
         if (this.countExperienceBottles() > this.experienceBeforePurchase) {
            this.pendingPurchaseMillis = 0L;
            this.experienceBeforePurchase = -1;
         } else {
            if (System.currentTimeMillis() - this.pendingPurchaseMillis <= PURCHASE_TIMEOUT_MILLIS) {
               if (mc.screen instanceof AbstractContainerScreen) {
                  this.confirmExperiencePurchase(mc.screen.getTitle().getString().contains(PENDING_SUSPICIOUS_TITLE));
               }

               return;
            }

            this.pendingPurchaseMillis = 0L;
            this.experienceBeforePurchase = -1;
         }
      }

      if (mc.screen instanceof AnvilScreen) {
         mc.player.closeContainer();
      } else if (this.countExperienceBottles() >= 64) {
         if (mc.screen != null) {
            mc.player.closeContainer();
         }
      } else {
         sg.AutomationTimingConfig timing = getTimingConfig();
         if (mc.screen == null) {
            if (this.searchOpenStopwatch.hasElapsed(timing.searchOpenDelayMillis(this.searchOpenStopwatch), true)) {
               mc.player.connection.sendCommand("ah search " + this.randomizeSearchText(EXPERIENCE_SEARCH_VARIANT_KEY, timing.searchText(EXPERIENCE_SEARCH_TEXT_KEY, EXPERIENCE_SEARCH_FALLBACK)));
               this.auctionOpenedMillis = System.currentTimeMillis();
               this.auctionContainerId = -1;
               this.auctionPagesVisited = 0;
            }
         } else if (mc.screen instanceof AbstractContainerScreen) {
            String title = mc.screen.getTitle().getString();
            if (!title.toLowerCase().contains(EXPERIENCE_TITLE_TOKEN)) {
               mc.player.closeContainer();
            }

            if (!title.contains(BUY_CONFIRM_TITLE) && !title.contains(SUSPICIOUS_EXCLUSION_TITLE)) {
               AbstractContainerMenu menu = mc.player.containerMenu;
               if (menu != null) {
                  if (menu.containerId != this.auctionContainerId) {
                     this.auctionContainerId = menu.containerId;
                     this.pageClickStopwatch.reset();
                  }

                  if (this.pageClickStopwatch.hasElapsed(timing.pageToClickDelayMillis(this.pageClickStopwatch, sg.AuctionLotSelector.countAuctionItems(menu)), false)) {
                     if (this.auctionOpenedMillis <= 0L || System.currentTimeMillis() - this.auctionOpenedMillis >= AUCTION_OPEN_SETTLE_MILLIS) {
                        int maxUnitPrice = this.parsePositiveInteger(this.experiencePrice.getValue());
                        if (maxUnitPrice <= 0) {
                           maxUnitPrice = DEFAULT_MAX_EXPERIENCE_PRICE;
                        }

                        int neededBottles = 64 - this.countExperienceBottles();
                        sg.AuctionLotSelector.Lot lot = sg.AuctionLotSelector.selectLot(
                           menu,
                           stack -> stack.getItem() == Items.EXPERIENCE_BOTTLE,
                           neededBottles,
                           maxUnitPrice,
                           this.balance >= 0 ? this.balance : UNKNOWN_BALANCE,
                           false,
                           timing
                        );
                        if (lot == null) {
                           this.advanceExperienceAuction(timing);
                        } else if (this.balance >= 0) {
                           if (lot.totalPrice > this.balance) {
                              if (this.balanceCooldownUntilMillis <= monotonicMillis()) {
                                 if (this.auctionClickStopwatch.hasElapsed(timing.zeroMoneyRetryDelayMillis(this.auctionClickStopwatch), true)) {
                                    if (this.maxInsufficientBalanceAttempts <= 0) {
                                       this.maxInsufficientBalanceAttempts = Math.max(1, timing.emptyBalanceMaxAttempts());
                                    }

                                    if (timing.humanizationEnabled() && ++this.insufficientBalanceAttempts >= this.maxInsufficientBalanceAttempts) {
                                       long cooldownMillis = timing.emptyBalanceCooldownMillis();
                                       this.insufficientBalanceAttempts = 0;
                                       this.maxInsufficientBalanceAttempts = 0;
                                       this.balanceCooldownUntilMillis = monotonicMillis() + cooldownMillis;
                                       sg.ClientTraceLog.log(EXPERIENCE_TRACE_CHANNEL, "не хватает денег на опыт — пауза " + cooldownMillis / BALANCE_COOLDOWN_SECONDS_DIVISOR + " сек");
                                    } else {
                                       this.refreshExperienceAuction();
                                    }
                                 }
                              }
                           } else {
                              this.insufficientBalanceAttempts = 0;
                              this.maxInsufficientBalanceAttempts = 0;
                              this.balanceCooldownUntilMillis = 0L;
                              if (!this.isThoughtPaused()) {
                                 if (this.auctionClickStopwatch.hasElapsedAtLeast(timing.betweenBuysDelayMillis(this.auctionClickStopwatch))) {
                                    this.pendingPurchaseMillis = System.currentTimeMillis();
                                    this.experienceBeforePurchase = this.countExperienceBottles();
                                    mc.gameMode
                                       .handleInventoryMouseClick(
                                          menu.containerId, lot.slot, 0, ClickType.QUICK_MOVE, mc.player
                                       );
                                    this.auctionClickStopwatch.reset();
                                    this.auctionContainerId = -1;
                                    this.advanceThoughtPause();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            } else {
               this.confirmExperiencePurchase(title.contains(SUSPICIOUS_CONFIRM_TITLE));
            }
         }
      }
   }

   private void readBalance() {
      this.balance = -1;
      Scoreboard scoreboard = mc.level != null ? mc.level.getScoreboard() : null;
      if (scoreboard != null) {
         Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
         if (objective != null) {
            List<PlayerScoreEntry> scores = scoreboard.listPlayerScores(objective)
               .stream()
               .filter(score -> !score.owner().startsWith(HIDDEN_SCORE_PREFIX))
               .toList();
            List<PlayerScoreEntry> reversedScores = new ArrayList<>(scores);
            Collections.reverse(reversedScores);

            for (PlayerScoreEntry score : reversedScores) {
               PlayerTeam team = scoreboard.getPlayersTeam(score.owner());
               if (team != null) {
                  String text = PlayerTeam.formatNameForTeam(
                        team, Component.literal(score.owner())
                     )
                     .getString();
                  if (text.contains(BALANCE_SCORE_TOKEN)) {
                     Matcher matcher = Pattern.compile(BALANCE_NUMBER_REGEX).matcher(text);
                     if (matcher.find()) {
                        try {
                           this.balance = Integer.parseInt(matcher.group().replace(BALANCE_COMMA, ""));
                        } catch (NumberFormatException ignoredBalanceParseFailure) {
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private int getPlayerLatency() {
      if (mc.player != null && mc.player.connection != null) {
         PlayerInfo playerInfo = mc.player.connection.getPlayerInfo(mc.player.getUUID());
         return playerInfo != null ? playerInfo.getLatency() : -1;
      } else {
         return -1;
      }
   }

   private void saveOwnerState(PotionCombiner.State state) {
      state.experienceUseStopwatch = this.experienceUseStopwatch;
      state.anvilOpenStopwatch = this.anvilOpenStopwatch;
      state.anvilClickStopwatch = this.anvilClickStopwatch;
      state.searchOpenStopwatch = this.searchOpenStopwatch;
      state.auctionClickStopwatch = this.auctionClickStopwatch;
      state.auctionOpenedMillis = this.auctionOpenedMillis;
      state.pendingPurchaseMillis = this.pendingPurchaseMillis;
      state.experienceBeforePurchase = this.experienceBeforePurchase;
      state.auctionPagesVisited = this.auctionPagesVisited;
      state.balance = this.balance;
      state.anvilOpen = this.anvilOpen;
      state.usingVirtualAnvil = this.usingVirtualAnvil;
      state.downRotationStartPitch = this.downRotationStartPitch;
      state.downRotationStartedMillis = this.downRotationStartedMillis;
      state.rotatingDown = this.rotatingDown;
      state.storageStopwatch = this.storageStopwatch;
      state.sellOpenStopwatch = this.sellOpenStopwatch;
      state.unusedStopwatch = this.unusedStopwatch;
      state.storageFull = this.storageFull;
      state.lastSellMillis = this.lastSellMillis;
      state.hasListedPotions = this.hasListedPotions;
      state.relistCooldownUntilMillis = this.relistCooldownUntilMillis;
      state.resultStopwatch = this.resultStopwatch;
      state.waitingForAnvilResult = this.waitingForAnvilResult;
      state.drinkingInvisibility = this.drinkingInvisibility;
      state.invisibilityUseStopwatch = this.invisibilityUseStopwatch;
      state.lastScreenKey = this.lastScreenKey;
      state.screenUnchangedSinceMillis = this.screenUnchangedSinceMillis;
      state.sellStep = this.sellStep;
      state.sellStepStopwatch = this.sellStepStopwatch;
      state.saleTotalPrice = this.saleTotalPrice;
      state.saleStackSize = this.saleStackSize;
      state.sellPauseUntilMillis = this.sellPauseUntilMillis;
      state.sellCycleStarted = this.sellCycleStarted;
      state.sellCooldownUntilMillis = this.sellCooldownUntilMillis;
      state.lastSellStatus = this.lastSellStatus;
      state.pageClickStopwatch = this.pageClickStopwatch;
      state.auctionContainerId = this.auctionContainerId;
      state.thoughtActionCount = this.thoughtActionCount;
      state.nextThoughtActionCount = this.nextThoughtActionCount;
      state.thoughtPauseUntilMillis = this.thoughtPauseUntilMillis;
      state.insufficientBalanceAttempts = this.insufficientBalanceAttempts;
      state.maxInsufficientBalanceAttempts = this.maxInsufficientBalanceAttempts;
      state.balanceCooldownUntilMillis = this.balanceCooldownUntilMillis;
      state.remainingSplitClicks = this.remainingSplitClicks;
      state.splitContainerId = this.splitContainerId;
      state.splitSourceSlot = this.splitSourceSlot;
      state.splitDestinationSlot = this.splitDestinationSlot;
      state.splitClickStopwatch = this.splitClickStopwatch;
      state.afkTurnController = this.afkTurnController;
   }

   private boolean advanceSaleSplit() {
      if (this.remainingSplitClicks <= 0) {
         return true;
      }

      AbstractContainerMenu menu = mc.player.containerMenu;
      if (menu == null || !this.isSellScreen()) {
         this.returnSplitRemainder();
         this.remainingSplitClicks = 0;
         return true;
      }

      if (menu.getCarried().isEmpty()) {
         this.remainingSplitClicks = 0;
         return true;
      }

      if (!this.splitClickStopwatch.hasElapsed(getTimingConfig().rightClickDelayMillis(this.splitClickStopwatch), true)) {
         return false;
      }

      mc.gameMode.handleInventoryMouseClick(menu.containerId, this.splitDestinationSlot, 1, ClickType.PICKUP, mc.player);
      if (--this.remainingSplitClicks > 0) {
         return false;
      }

      this.returnSplitRemainder();
      return true;
   }

   private boolean hasMatchingStack(Predicate<ItemStack> predicate, int count) {
      Inventory inventory = mc.player.getInventory();

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty()
            && predicate.test(stack)
            && stack.getCount() >= count) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket packet) {
            String message = packet.content().getString();
            PotionCombiner.Signals signals = getOwnerSignals(BotSessionManager.getInstance().getCurrentOwnerKey());
            if (message.startsWith(STORAGE_FULL_MESSAGE_PREFIX) && message.contains(STORAGE_FULL_MESSAGE_SUFFIX)) {
               signals.storageFull = true;
            }

            if (message.contains(STORAGE_EMPTY_MESSAGE)) {
               signals.storageEmpty = true;
            }

            if (sg.AfkTurnController.isAfkRejection(message)) {
               signals.afkRejected = true;
            }
         }
      }
   }

   private String getModeName() {
      sg.BotAccountConfig accountConfig = getCurrentAccountConfig();
      return accountConfig != null && !accountConfig.potionMode.isEmpty() ? accountConfig.potionMode : this.mode.getValue();
   }

   @Override
   protected void onDisabled() {
      bindCurrentOwnerState();
      super.onDisabled();
      this.resetAutomation();
   }

   private int requiredExperienceLevels() {
      return !this.isMode(LOW_COST_SWIFTNESS_MODE) && !this.isMode(LOW_COST_STRENGTH_MODE) ? 6 : 3;
   }

   private int countCrossPotions(String effectKey) {
      if (mc.player == null) {
         return 0;
      }

      Inventory inventory = mc.player.getInventory();
      int count = 0;

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         ItemStack stack = inventory.items.get(slot);
         if (stack.getItem() instanceof PotionItem) {
            PotionCombiner.EffectInfo effects = this.readPotionEffects(stack);
            if (effects != null
               && effects.type == PotionCombiner.PotionType.CROSS
               && effects.effectKey.equals(effectKey)) {
               count += stack.getCount();
            }
         }
      }

      return count;
   }

   private boolean isPurchasePending() {
      return this.pendingPurchaseMillis > 0L;
   }

   @Override
   public void onOwnerRevoked() {
      bindCurrentOwnerState();
      super.onOwnerRevoked();
      this.setUsingMainHandItem(false);
      this.resetAutomation();
   }

   private long anvilClickDelayMillis() {
      int latency = this.getPlayerLatency();
      if (latency < 0 || latency < 100) {
         return LOW_LATENCY_ANVIL_CLICK_MILLIS;
      } else {
         return latency < 150 ? MEDIUM_LATENCY_ANVIL_CLICK_MILLIS : HIGH_LATENCY_ANVIL_CLICK_MILLIS;
      }
   }

   private int countExperienceBottles() {
      Inventory inventory = mc.player.getInventory();
      int count = 0;

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         if (inventory.items.get(slot).getItem() == Items.EXPERIENCE_BOTTLE) {
            count += inventory.items.get(slot).getCount();
         }
      }

      return count;
   }

   private static class EffectInfo {
      public final PotionCombiner.PotionType type;
      public final String effectKey;
      public final int level;

      public EffectInfo(PotionCombiner.PotionType type, String effectKey, int level) {
         this.type = type;
         this.effectKey = effectKey;
         this.level = level;
      }
   }

   private enum Placed {
      NONE,
      DONE,
      SPLITTING;
   }

   private enum PotionType {
      SINGLE,
      CROSS;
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
      volatile boolean storageEmpty;
      volatile boolean afkRejected;
   }

   private static final class State {
      Stopwatch experienceUseStopwatch = new Stopwatch();
      Stopwatch anvilOpenStopwatch = new Stopwatch();
      Stopwatch anvilClickStopwatch = new Stopwatch();
      Stopwatch searchOpenStopwatch = new Stopwatch();
      Stopwatch auctionClickStopwatch = new Stopwatch();
      long auctionOpenedMillis;
      long pendingPurchaseMillis;
      int experienceBeforePurchase = -1;
      int auctionPagesVisited;
      int balance = -1;
      boolean anvilOpen;
      boolean usingVirtualAnvil;
      float downRotationStartPitch;
      long downRotationStartedMillis;
      boolean rotatingDown;
      Stopwatch storageStopwatch = new Stopwatch();
      Stopwatch sellOpenStopwatch = new Stopwatch();
      Stopwatch unusedStopwatch = new Stopwatch();
      boolean storageFull;
      long lastSellMillis;
      boolean hasListedPotions;
      long relistCooldownUntilMillis;
      Stopwatch resultStopwatch = new Stopwatch();
      boolean waitingForAnvilResult;
      boolean drinkingInvisibility = false;
      Stopwatch invisibilityUseStopwatch = new Stopwatch();
      String lastScreenKey = "";
      long screenUnchangedSinceMillis = 0L;
      PotionCombiner.SgStep sellStep = PotionCombiner.SgStep.OPEN;
      Stopwatch sellStepStopwatch = new Stopwatch();
      long saleTotalPrice = 0L;
      int saleStackSize = 1;
      long sellPauseUntilMillis = 0L;
      boolean sellCycleStarted = false;
      long sellCooldownUntilMillis = 0L;
      String lastSellStatus = "";
      Stopwatch pageClickStopwatch = new Stopwatch();
      int auctionContainerId = -1;
      int thoughtActionCount = 0;
      int nextThoughtActionCount = 0;
      long thoughtPauseUntilMillis = 0L;
      int insufficientBalanceAttempts = 0;
      int maxInsufficientBalanceAttempts = 0;
      long balanceCooldownUntilMillis = 0L;
      int remainingSplitClicks = 0;
      int splitContainerId = -1;
      int splitSourceSlot = -1;
      int splitDestinationSlot = -1;
      Stopwatch splitClickStopwatch = new Stopwatch();
      sg.AfkTurnController afkTurnController = new sg.AfkTurnController();
   }
}
