package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BlockOptionalMeta;
import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.setting.TextSetting;
import britva.client.util.time.Stopwatch;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.FunTimeModuleGuard;
import sg.BotConfigStore;
import sg.BotAccountConfig;
import sg.BaritoneDefaults;

public class MineBaritone extends Module {
   private static final Map<Object, MineBaritone.AccountState> statesByOwner = new WeakHashMap<>();
   private static Object currentOwner;
   public static sg.LazyValue<MineBaritone> INSTANCE = sg.LazyValue.of(() -> Module.getModule(MineBaritone.class));
   MultiSelectSetting selectedOres;
   TextSetting firstAnarchy;
   TextSetting secondAnarchy;
   TextSetting thirdAnarchy;
   BooleanSetting autoEat;
   BooleanSetting saveResources;
   SliderSetting stacksBeforeSave;
   TextSetting saveAnarchy;
   public static final int MINE_MIN_X = -69;
   public static final int MINE_MAX_X = -49;
   public static final int MINE_MIN_Y = 69;
   public static final int MINE_MAX_Y = 78;
   public static final int MINE_MIN_Z = 24;
   public static final int MINE_MAX_Z = 44;
   static final double doubleValue26 = -50.0;
   static final double doubleValue29 = 78.0;
   static final double doubleValue30 = 34.0;
   static final double doubleValue27 = 2.5;
   static final double doubleValue28 = 1.0;
   static final long кI = 2000L;
   static final Pattern resetCountdownPattern = Pattern.compile(MineBaritone.COUNTDOWN_REGEX);
   MineBaritone.State state;
   Stopwatch stairsWarpStopwatch;
   MiningHumanBehaviorController humanBehavior;
   Stopwatch scanStopwatch;
   Stopwatch statusLogStopwatch;
   Stopwatch hubStopwatch;
   Stopwatch mineWarpStopwatch;
   Stopwatch anarchySwitchStopwatch;
   Stopwatch armorStandCountStopwatch;
   BlockPos positionBeforeMineWarp;
   String tourTargetAnarchy;
   public String currentAnarchy;
   final Map<String, Long> resetTimesByAnarchy;
   int tourIndex;
   String earliestResetAnarchy;
   MineBaritone.Ore ore;
   boolean selectedOreAvailable;
   BlockPos pathGoal;
   BlockPos pickupTarget;
   private final Map<Object, Map<String, Set<BlockPos>>> blacklistsByOwner;
   private final Map<Object, Map<String, Long>> blacklistResetTimesByOwner;
   boolean savingResources;
   boolean saveAnarchyArrived;
   boolean returningFromSave;
   boolean returnAnarchyArrived;
   BlockPos saveChest;
   BlockPos transitionOrigin;
   BlockPos stableArrivalPosition;
   String transitionDimension;
   String returnAnarchy;
   int resourcesBeforeDeposit;
   int chestOpenAttempts;
   int tourIndexBeforeSave;
   Stopwatch saveAnarchyStopwatch;
   Stopwatch chestOpenStopwatch;
   Stopwatch depositStopwatch;
   Stopwatch saveReturnStopwatch;
   boolean eating;
   int eatingHotbarSlot;
   long eatingStartedMillis;
   static final int цп = 2;
   Stopwatch foodSwapStopwatch;
   private static Boolean savedAllowPlace;
   private static Boolean savedAllowParkour;
   private static Boolean savedAllowParkourPlace;
   private static Boolean savedAllowDownward;
   private static Boolean savedLegitMine;
   private static Boolean savedExploreForBlocks;
   private static Integer savedMaxFallHeightNoWater;
   private static Integer savedMaxFallHeightBucket;
   private static Integer savedMinYLevelWhileMining;
   private static Integer savedMaxYLevelWhileMining;
   private static long savedUnusedMillis = 0L;
   Stopwatch movementStopwatch;
   Stopwatch stuckWarpStopwatch;
   BlockPos lastMovementPosition;
   boolean waitingForStuckWarp;
   Stopwatch blockedOreStopwatch;
   Stopwatch blockedOreScanStopwatch;
   BlockPos blockedOreTarget;
   Stopwatch stalledPathCancelStopwatch;
   private static final long кц = 20000L;
   Stopwatch pickaxeUseStopwatch;
   long pickaxeUseDelayMillis;
   private static final Set<Object> ownersRestrictingMineBounds = ConcurrentHashMap.newKeySet();
   Stopwatch unusedStopwatch;
   boolean tourCooldown;
   Stopwatch tourCooldownStopwatch;
   int tourEmptyChecks;
   int anarchySwitchAttempts;
   private static final long ко = 8000L;
   private static final String MODULE_NAME = "MineBaritone";
   private static final String MODULE_DESCRIPTION = "Баритон на шахту";
   private static final String ORES_LABEL = "Что копать";
   private static final String DEBRIS_LABEL = "Обломки";
   private static final String DIAMONDS_LABEL = "Алмазы";
   private static final String GOLD_LABEL = "Золото";
   private static final String LAPIS_LABEL = "Лазурит";
   private static final String REDSTONE_LABEL = "Редстоун";
   private static final String IRON_LABEL = "Железо";
   private static final String FIRST_ANARCHY_LABEL = "Анка 1";
   private static final String FIRST_ANARCHY_DEFAULT = "/an215";
   private static final String SECOND_ANARCHY_LABEL = "Анка 2";
   private static final String SECOND_ANARCHY_DEFAULT = "/an503";
   private static final String THIRD_ANARCHY_LABEL = "Анка 3";
   private static final String THIRD_ANARCHY_DEFAULT = "/an509";
   private static final String AUTO_EAT_LABEL = "Автоеда";
   private static final String SAVE_RESOURCES_LABEL = "Сейвить ресы";
   private static final String SAVE_RESOURCES_DESCRIPTION = "Ресурсы";
   private static final String STACKS_BEFORE_SAVE_LABEL = "Стаков для сейва";
   private static final float DEFAULT_STACKS_BEFORE_SAVE = 3.0F;
   private static final float MAX_STACKS_BEFORE_SAVE = 9.0F;
   private static final String STACKS_BEFORE_SAVE_DESCRIPTION = "Ресурсы";
   private static final String SAVE_ANARCHY_LABEL = "Анка сейва";
   private static final String SAVE_ANARCHY_DEFAULT = "/an509";
   private static final String SAVE_ANARCHY_DESCRIPTION = "Ресурсы";
   private static final String BULLDOZER_PICKAXE_MESSAGE = "Используйте кирку без бульдозера";
   private static final String BULLDOZER_CUSTOM_DATA_TOKEN = "бульдозер";
   private static final String BULLDOZER_DISPLAY_TOKEN = "бульдозер";
   private static final String XRAY_INCOMPATIBLE_MESSAGE = "Сначала выключите XrayBaritone — модули несовместимы";
   private static final String PICKAXE_RECOMMENDATION_MESSAGE = "\n\nЛучше всего использовать кирку с зачарованиями - Удача 5, Эффективность 5,Починка,Прочность 5(Или зачары выше)\n";
   private static final double STALLED_PATH_CANCEL_INTERVAL_MILLIS = 1000.0;
   private static final String STALLED_PATH_TRACE_CHANNEL = "mine";
   private static final double STUCK_WARP_WAIT_MILLIS = 7000.0;
   private static final double MOVEMENT_THRESHOLD = 2.0;
   private static final double STUCK_MOVE_TIMEOUT_MILLIS = 7500.0;
   private static final String STUCK_WARP_COMMAND = "/warp mine";
   private static final double BLOCKED_ORE_TIMEOUT_MILLIS = 20000.0;
   private static final double BLOCKED_ORE_SCAN_INTERVAL_MILLIS = 1000.0;
   private static final double INITIAL_BLOCKED_ORE_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long PICKAXE_USE_MIN_DELAY_MILLIS = 2000L;
   private static final double PICKAXE_USE_RANDOM_DELAY_RANGE_MILLIS = 13000.0;
   private static final double SMOOTH_LOOK_SPEED = 0.85;
   private static final String STATUS_NO_DATA = "нет данных";
   private static final String STATUS_SCAN = "скан";
   private static final String STATUS_ANARCHY_TOUR = "обход анархий";
   private static final String STATUS_MINING = "копает";
   private static final String STATUS_PICKUP = "подбирает";
   private static final String STATUS_HUB = "хаб";
   private static final String STATUS_TRANSITION = "переход";
   private static final String STATUS_SAVE_RESOURCES = "сейв ресов";
   private static final String GUARD_CONTEXT = "Шахта";
   private static final long STAIRS_WARP_RANDOM_BASE_MILLIS = 8000L;
   private static final long STAIRS_WARP_RANDOM_RANGE_MILLIS = 2400L;
   private static final double STAIRS_WARP_INTERVAL_MILLIS = 8000.0;
   private static final String STAIRS_WARP_COMMAND = "/warp mine";
   private static final double SCAN_INTERVAL_MILLIS = 1000.0;
   private static final String BREAK_TRACE_CHANNEL = "mine";
   private static final String LOOKING_AROUND_SUFFIX = ", осматриваюсь";
   private static final double STATUS_TRACE_INTERVAL_MILLIS = 2000.0;
   private static final String STATUS_TRACE_CHANNEL = "mine";
   private static final String UNKNOWN_ANARCHY_LABEL = "?";
   private static final String NO_TARGET_ANARCHY_LABEL = "нет";
   private static final long STATUS_SECONDS_DIVISOR = 1000L;
   private static final String NO_ORE_LABEL = "нет";
   private static final String NO_PICKUP_LABEL = "нет";
   private static final double YAW_OFFSET_DEGREES = 90.0;
   private static final String ANARCHY_OBJECTIVE_TOKEN = "Анархия-";
   private static final String ANARCHY_SPLIT_TOKEN = "Анархия-";
   private static final String ANARCHY_NON_DIGITS_REGEX = "\\D+";
   private static final String ANARCHY_STRIP_REGEX = "\\D";
   private static final long BLACKLIST_RESET_THRESHOLD_MILLIS = 5000L;
   private static final double ARMOR_STAND_COUNT_INTERVAL_MILLIS = 1000.0;
   private static final String RESET_SUMMARY_EQUALS = "=";
   private static final String RESET_SUMMARY_UNKNOWN = "?";
   private static final long RESET_SUMMARY_SECONDS_DIVISOR = 1000L;
   private static final String RESET_SUMMARY_SEPARATOR = " ";
   private static final double COUNTDOWN_MIN_X = -52.5;
   private static final double COUNTDOWN_MIN_Y = 75.5;
   private static final double COUNTDOWN_MIN_Z = 31.5;
   private static final double COUNTDOWN_MAX_X = -47.5;
   private static final double COUNTDOWN_MAX_Y = 80.5;
   private static final double COUNTDOWN_MAX_Z = 36.5;
   private static final long SECONDS_PER_MINUTE = 60L;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final double TOUR_COOLDOWN_MILLIS = 30000.0;
   private static final long TOUR_SWITCH_RANDOM_BASE_MILLIS = 1300L;
   private static final long TOUR_SWITCH_RANDOM_RANGE_MILLIS = 800L;
   private static final double TOUR_SWITCH_INTERVAL_MILLIS = 1000.0;
   private static final double PICKUP_TARGET_SEARCH_RADIUS = 1.5;
   private static final double INITIAL_PICKUP_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double PICKUP_SCAN_RADIUS = 2.0;
   private static final double PICKUP_NEAR_X_THRESHOLD = 0.3;
   private static final double PICKUP_NEAR_Z_THRESHOLD = 0.3;
   private static final double PICKUP_NEAR_Y_THRESHOLD = 0.3;
   private static final double MAX_PICKUP_DISTANCE_SQUARED = 4.0;
   private static final int MAX_MINE_COUNT = Integer.MAX_VALUE;
   private static final double WARP_MOVEMENT_THRESHOLD = 8.0;
   private static final double WARP_MOVE_SETTLE_MILLIS = 1500.0;
   private static final long WARP_RANDOM_BASE_MILLIS = 6000L;
   private static final long WARP_RANDOM_RANGE_MILLIS = 2000L;
   private static final double WARP_INTERVAL_MILLIS = 6000.0;
   private static final String WARP_COMMAND = "/warp mine";
   private static final String HUB_COMMAND = "/hub";
   private static final long INITIAL_EARLIEST_RESET_TIME_MILLIS = Long.MAX_VALUE;
   private static final long HUB_RANDOM_BASE_MILLIS = 4200L;
   private static final long HUB_RANDOM_RANGE_MILLIS = 1600L;
   private static final double HUB_INTERVAL_MILLIS = 4000.0;
   private static final String HUB_RETRY_COMMAND = "/hub";
   private static final long HUMAN_RESET_ENTRY_LEAD_MILLIS = 2000L;
   private static final long RESET_ENTRY_LEAD_MILLIS = 2000L;
   private static final long ENTRY_SWITCH_RANDOM_BASE_MILLIS = 1300L;
   private static final long ENTRY_SWITCH_RANDOM_RANGE_MILLIS = 800L;
   private static final double ENTRY_SWITCH_INTERVAL_MILLIS = 1000.0;
   private static final String ENTRY_TRACE_CHANNEL = "mine";
   private static final double POST_ENTRY_SCAN_WAIT_MILLIS = 2000.0;
   private static final long POST_RESET_SCAN_EXTRA_WAIT_MILLIS = 1500L;
   private static final double POST_RESET_SCAN_MAX_WAIT_MILLIS = 8000.0;
   private static final String ARRIVAL_ACTION_KEY = "arrive";
   private static final long ARRIVAL_ACTION_MIN_MILLIS = 120L;
   private static final long ARRIVAL_ACTION_MAX_MILLIS = 450L;
   private static final double ARRIVAL_ACTION_PROBABILITY = 0.3;
   private static final long ARRIVAL_ACTION_COOLDOWN_MILLIS = 1100L;
   private static final double ARRIVAL_LOOK_X = -58.5;
   private static final double ARRIVAL_LOOK_Y = 73.5;
   private static final double ARRIVAL_LOOK_Z = 34.5;
   private static final float MIN_BREAK_HEALTH = 14.0F;
   private static final double OTHER_PLAYER_BREAK_DISTANCE_SQUARED = 256.0;
   private static final String COMMAND_PREFIX = "/";
   private static final float LOW_HEALTH_FOOD_THRESHOLD = 15.0F;
   private static final long EAT_TIMEOUT_MILLIS = 8000L;
   private static final double FOOD_SWAP_MOVEMENT_THRESHOLD = 0.02;
   private static final long FOOD_SWAP_WAIT_MILLIS = 600L;
   private static final double FOOD_SWAP_INTERVAL_MILLIS = 80.0;
   private static final String SAVE_ANARCHY_STRIP_REGEX = "\\D";
   private static final double SAVE_ARRIVAL_DISTANCE_THRESHOLD = 32.0;
   private static final long SAVE_SWITCH_RANDOM_BASE_MILLIS = 8000L;
   private static final long SAVE_SWITCH_RANDOM_RANGE_MILLIS = 2400L;
   private static final double SAVE_SWITCH_INTERVAL_MILLIS = 8000.0;
   private static final double SAVE_STABLE_DISTANCE_THRESHOLD = 2.0;
   private static final double SAVE_ARRIVAL_SETTLE_MILLIS = 2500.0;
   private static final double INITIAL_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long INITIAL_CHEST_OPEN_ELAPSED_MILLIS = 10000L;
   private static final double CHEST_FIND_TIMEOUT_MILLIS = 20000.0;
   private static final long CHEST_INTERACTION_FALLBACK_WAIT_MILLIS = 2500L;
   private static final double HUMAN_CHEST_OPEN_INTERVAL_MILLIS = 10000.0;
   private static final double CHEST_OPEN_INTERVAL_MILLIS = 10000.0;
   private static final long MISSING_CHEST_MENU_ELAPSED_MILLIS = 10000L;
   private static final double DEPOSIT_CLICK_INTERVAL_MILLIS = 120.0;
   private static final double RETURN_ARRIVAL_DISTANCE_THRESHOLD = 32.0;
   private static final long RETURN_SWITCH_RANDOM_BASE_MILLIS = 8000L;
   private static final long RETURN_SWITCH_RANDOM_RANGE_MILLIS = 2400L;
   private static final double RETURN_SWITCH_INTERVAL_MILLIS = 8000.0;
   private static final double RETURN_STABLE_DISTANCE_THRESHOLD = 2.0;
   private static final double RETURN_SETTLE_MILLIS = 2500.0;
   private static final double RETURN_SETTLE_TIMEOUT_MILLIS = 12000.0;
   private static final long RETURN_HUMAN_SETTLE_MIN_MILLIS = 2000L;
   private static final long RETURN_HUMAN_SETTLE_MAX_MILLIS = 3200L;
   private static final long SAVE_HUMAN_SETTLE_MIN_MILLIS = 2000L;
   private static final long SAVE_HUMAN_SETTLE_MAX_MILLIS = 3200L;
   private static final long TOUR_HUMAN_COOLDOWN_MIN_MILLIS = 24000L;
   private static final long TOUR_HUMAN_COOLDOWN_MAX_MILLIS = 38000L;
   private static final long HUMAN_PICKAXE_USE_MIN_MILLIS = 40000L;
   private static final long HUMAN_PICKAXE_USE_MAX_MILLIS = 120000L;
   private static final long HUMAN_STUCK_TIMEOUT_MIN_MILLIS = 6800L;
   private static final long HUMAN_STUCK_TIMEOUT_MAX_MILLIS = 8800L;
   private static final long HUMAN_STUCK_WARP_MIN_MILLIS = 6200L;
   private static final long HUMAN_STUCK_WARP_MAX_MILLIS = 8200L;
   private static final String COUNTDOWN_REGEX = "(\\d{1,2}):(\\d{2})";

   @Override
   public void onOwnerGranted() {
      bindCurrentOwnerState();
      this.resetMining();
      this.resetResourceSave();
      this.stopEating();
      this.cancelMiningAndPathing();
      this.tourIndex = 0;
      this.earliestResetAnarchy = null;
      this.tourTargetAnarchy = null;
      this.tourCooldown = false;
      this.tourCooldownStopwatch.reset();
      this.state = MineBaritone.State.TOUR_GO;
   }

   private void sendChatOrCommand(String text) {
      if (mc.player != null && mc.player.connection != null) {
         if (text.startsWith(COMMAND_PREFIX)) {
            mc.player.connection.sendCommand(text.substring(1));
         } else {
            mc.player.connection.sendChat(text);
         }
      }
   }

   private AABB getCountdownBounds() {
      return new AABB(COUNTDOWN_MIN_X, COUNTDOWN_MIN_Y, COUNTDOWN_MIN_Z, COUNTDOWN_MAX_X, COUNTDOWN_MAX_Y, COUNTDOWN_MAX_Z);
   }

   private void restoreOwnerState(MineBaritone.AccountState state) {
      this.state = state.state;
      this.stairsWarpStopwatch = state.stairsWarpStopwatch;
      this.scanStopwatch = state.scanStopwatch;
      this.statusLogStopwatch = state.statusLogStopwatch;
      this.hubStopwatch = state.hubStopwatch;
      this.mineWarpStopwatch = state.mineWarpStopwatch;
      this.anarchySwitchStopwatch = state.anarchySwitchStopwatch;
      this.armorStandCountStopwatch = state.armorStandCountStopwatch;
      this.positionBeforeMineWarp = state.positionBeforeMineWarp;
      this.tourTargetAnarchy = state.tourTargetAnarchy;
      this.currentAnarchy = state.currentAnarchy;
      this.tourIndex = state.tourIndex;
      this.earliestResetAnarchy = state.earliestResetAnarchy;
      this.ore = state.ore;
      this.selectedOreAvailable = state.selectedOreAvailable;
      this.pathGoal = state.pathGoal;
      this.pickupTarget = state.pickupTarget;
      this.savingResources = state.savingResources;
      this.saveChest = state.saveChest;
      this.transitionDimension = state.transitionDimension;
      this.returnAnarchy = state.returnAnarchy;
      this.resourcesBeforeDeposit = state.resourcesBeforeDeposit;
      this.tourIndexBeforeSave = state.tourIndexBeforeSave;
      this.saveAnarchyStopwatch = state.saveAnarchyStopwatch;
      this.chestOpenStopwatch = state.chestOpenStopwatch;
      this.depositStopwatch = state.depositStopwatch;
      this.saveReturnStopwatch = state.saveReturnStopwatch;
      this.eating = state.eating;
      this.eatingHotbarSlot = state.eatingHotbarSlot;
      this.eatingStartedMillis = state.eatingStartedMillis;
      this.foodSwapStopwatch = state.foodSwapStopwatch;
      savedUnusedMillis = state.savedUnusedMillis;
      this.movementStopwatch = state.movementStopwatch;
      this.stalledPathCancelStopwatch = state.stalledPathCancelStopwatch;
      this.stuckWarpStopwatch = state.stuckWarpStopwatch;
      this.lastMovementPosition = state.lastMovementPosition;
      this.waitingForStuckWarp = state.waitingForStuckWarp;
      this.blockedOreStopwatch = state.blockedOreStopwatch;
      this.blockedOreScanStopwatch = state.blockedOreScanStopwatch;
      this.blockedOreTarget = state.blockedOreTarget;
      this.pickaxeUseStopwatch = state.pickaxeUseStopwatch;
      this.pickaxeUseDelayMillis = state.pickaxeUseDelayMillis;
      this.tourCooldown = state.tourCooldown;
      this.tourCooldownStopwatch = state.tourCooldownStopwatch;
      this.tourEmptyChecks = state.tourEmptyChecks;
      this.anarchySwitchAttempts = state.anarchySwitchAttempts;
      this.humanBehavior = state.humanBehavior;
      this.saveAnarchyArrived = state.saveAnarchyArrived;
      this.returningFromSave = state.returningFromSave;
      this.returnAnarchyArrived = state.returnAnarchyArrived;
      this.transitionOrigin = state.transitionOrigin;
      this.stableArrivalPosition = state.stableArrivalPosition;
      this.chestOpenAttempts = state.chestOpenAttempts;
   }

   private void updateGoHub() {
      if (this.isInHub()) {
         this.state = MineBaritone.State.HUB_WAIT;
      } else {
         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.hubStopwatch.hasElapsedRandomized(HUB_RANDOM_BASE_MILLIS, HUB_RANDOM_RANGE_MILLIS) : this.hubStopwatch.hasElapsed(HUB_INTERVAL_MILLIS, true)) {
            this.sendChatOrCommand(HUB_RETRY_COMMAND);
         }
      }
   }

   private boolean isSelectedPickupItem(Item item) {
      for (MineBaritone.Ore ore : MineBaritone.Ore.values()) {
         if (this.selectedOres.isSelected(ore.settingLabel)) {
            for (Item oreItem : ore.items) {
               if (item == oreItem) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private String findEarliestResetAnarchy() {
      String earliestAnarchy = null;
      long earliestResetMillis = INITIAL_EARLIEST_RESET_TIME_MILLIS;

      for (int tourIndex = 0; tourIndex < 3; tourIndex++) {
         String anarchy = this.getTourAnarchyDigits(tourIndex);
         if (anarchy != null && !anarchy.isEmpty()) {
            Long resetMillis = this.resetTimesByAnarchy.get(anarchy);
            if (resetMillis != null && resetMillis < earliestResetMillis) {
               earliestResetMillis = resetMillis;
               earliestAnarchy = anarchy;
            }
         }
      }

      return earliestAnarchy;
   }

   private void updatePickup() {
      if (this.pickupTarget != null && this.hasPickupAt(this.pickupTarget)) {
         this.pathToBlock(this.pickupTarget);
      } else {
         this.pickupTarget = null;
         this.pathGoal = null;
         this.state = MineBaritone.State.MINING;
      }
   }

   private boolean updateStuckRecovery() {
      if (this.waitingForStuckWarp) {
         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.stuckWarpStopwatch.hasElapsedCached(() -> this.humanBehavior.sampleTriangularDelay(HUMAN_STUCK_WARP_MIN_MILLIS, HUMAN_STUCK_WARP_MAX_MILLIS)) : this.stuckWarpStopwatch.hasElapsedAtLeast(STUCK_WARP_WAIT_MILLIS)) {
            this.waitingForStuckWarp = false;
            this.lastMovementPosition = mc.player.blockPosition();
            this.movementStopwatch.reset();
         }

         return true;
      } else {
         boolean canTrackMovement = (
               this.state == MineBaritone.State.MINING
                  || this.state == MineBaritone.State.PICKUP
                  || this.state == MineBaritone.State.SCAN_ON_START
                  || this.state == MineBaritone.State.TOUR_GO
            )
            && !this.tourCooldown
            && !this.humanBehavior.isBehaviorWaiting();
         if (!canTrackMovement) {
            this.lastMovementPosition = mc.player.blockPosition();
            this.movementStopwatch.reset();
            this.cancelStalledPath();
            return false;
         }

         BlockPos position = mc.player.blockPosition();
         if (this.lastMovementPosition == null) {
            this.lastMovementPosition = position;
            this.movementStopwatch.reset();
            return false;
         }

         if (Math.sqrt(this.lastMovementPosition.distSqr(position)) > MOVEMENT_THRESHOLD) {
            this.lastMovementPosition = position;
            this.movementStopwatch.reset();
            return false;
         }

         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? !this.movementStopwatch.hasElapsedCached(() -> this.humanBehavior.sampleTriangularDelay(HUMAN_STUCK_TIMEOUT_MIN_MILLIS, HUMAN_STUCK_TIMEOUT_MAX_MILLIS)) : !this.movementStopwatch.hasElapsedAtLeast(STUCK_MOVE_TIMEOUT_MILLIS)) {
            return false;
         }

         this.sendChatOrCommand(STUCK_WARP_COMMAND);
         this.waitingForStuckWarp = true;
         this.stuckWarpStopwatch.reset();
         return true;
      }
   }

   private int findFoodSlot() {
      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getItem(slot);
         if (this.hasFoodComponent(stack.getItem())) {
            return slot;
         }
      }

      return -1;
   }

   private void returnToMineBounds() {
      BlockPos position = mc.player.blockPosition();
      int x = Math.max(-68, Math.min(-50, position.getX()));
      int z = Math.max(25, Math.min(43, position.getZ()));
      BlockPos.MutableBlockPos scanPosition = new BlockPos.MutableBlockPos();
      BlockPos walkPosition = null;

      for (int y = 78; y >= 69; y--) {
         scanPosition.set(x, y, z);
         if (mc.level.hasChunkAt(scanPosition)) {
            BlockState below = mc.level
               .getBlockState(scanPosition.set(x, y - 1, z));
            BlockState feet = mc.level
               .getBlockState(scanPosition.set(x, y, z));
            BlockState head = mc.level
               .getBlockState(scanPosition.set(x, y + 1, z));
            if (!below.isAir() && feet.isAir() && head.isAir()) {
               walkPosition = new BlockPos(x, y, z);
               break;
            }
         }
      }

      if (walkPosition == null) {
         walkPosition = new BlockPos(
            x, Math.max(69, Math.min(78, position.getY())), z
         );
      }

      this.pathToBlock(walkPosition);
   }

   private void updateTourCheck() {
      if (this.tourTargetAnarchy == null) {
         this.state = MineBaritone.State.TOUR_GO;
      } else {
         this.updateCurrentAnarchy();
         if (this.currentAnarchy.equals(this.tourTargetAnarchy)) {
            this.anarchySwitchAttempts = 0;
            if (this.isMineChunkLoaded()) {
               this.updateResetTimes();
               this.scanSelectedOres();
               if (this.selectedOreAvailable) {
                  if (!this.performArrivalBehavior()) {
                     this.tourTargetAnarchy = null;
                     this.tourEmptyChecks = 0;
                     this.state = MineBaritone.State.MINING;
                  }
               } else {
                  this.tourEmptyChecks++;
                  if (this.tourEmptyChecks >= 10) {
                     this.tourEmptyChecks = 0;
                     this.tourTargetAnarchy = null;
                     if (!this.startSaveIfNeeded()) {
                        this.tourIndex++;
                        if (this.tourIndex >= 3) {
                           this.finishAnarchyTour();
                        } else {
                           this.state = MineBaritone.State.TOUR_GO;
                        }
                     }
                  }
               }
            }
         } else {
            if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.anarchySwitchStopwatch.hasElapsedRandomized(TOUR_SWITCH_RANDOM_BASE_MILLIS, TOUR_SWITCH_RANDOM_RANGE_MILLIS) : this.anarchySwitchStopwatch.hasElapsed(TOUR_SWITCH_INTERVAL_MILLIS, true)) {
               if (++this.anarchySwitchAttempts >= 15) {
                  this.anarchySwitchAttempts = 0;
                  this.tourEmptyChecks = 0;
                  this.tourTargetAnarchy = null;
                  if (this.startSaveIfNeeded()) {
                     return;
                  }

                  this.tourIndex++;
                  if (this.tourIndex >= 3) {
                     this.finishAnarchyTour();
                  } else {
                     this.state = MineBaritone.State.TOUR_GO;
                  }

                  return;
               }

               this.sendChatOrCommand("/an" + this.tourTargetAnarchy);
            }
         }
      }
   }

   private void resetResourceSave() {
      this.savingResources = false;
      this.saveAnarchyArrived = false;
      this.returningFromSave = false;
      this.returnAnarchyArrived = false;
      this.saveChest = null;
      this.chestOpenAttempts = 0;
   }

   private String getSaveAnarchyDigits() {
      return this.saveAnarchy.getValue().replaceAll(SAVE_ANARCHY_STRIP_REGEX, "");
   }

   private void updatePickaxeUse() {
      if (!this.eating) {
         if (this.state == MineBaritone.State.MINING) {
            if (this.getPlayerBaritone().getMineProcess().isActive()) {
               if (MiningHumanBehaviorController.VANILLA_RIGHT_CLICK_ENABLED) {
                  if (this.pickaxeUseStopwatch.hasElapsedCached(() -> this.humanBehavior.sampleTriangularDelay(HUMAN_PICKAXE_USE_MIN_MILLIS, HUMAN_PICKAXE_USE_MAX_MILLIS)) && this.humanBehavior.performVanillaRightClick()) {
                     this.pickaxeUseStopwatch.reset();
                  }
               } else {
                  if (this.pickaxeUseStopwatch.hasElapsed(this.pickaxeUseDelayMillis, true)) {
                     mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     this.pickaxeUseDelayMillis = this.randomPickaxeUseDelayMillis();
                  }
               }
            }
         }
      }
   }

   private void lookAtBlock(BlockPos block) {
      Vec3 eye = mc.player.getEyePosition();
      Vec3 target = Vec3.atCenterOf(block);
      double deltaX = target.x - eye.x;
      double deltaY = target.y - eye.y;
      double deltaZ = target.z - eye.z;
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - YAW_OFFSET_DEGREES);
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      mc.player.setYRot(yaw);
      mc.player.setXRot(pitch);
   }

   private void breakHeadObstruction() {
      BlockPos eyeBlock = BlockPos.containing(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());
      BlockState eyeState = mc.level.getBlockState(eyeBlock);
      if (!eyeState.isAir() && eyeState.getBlock() != Blocks.BEDROCK) {
         mc.gameMode.continueDestroyBlock(eyeBlock, Direction.UP);
         mc.player.swing(InteractionHand.MAIN_HAND);
      }
   }

   private BlockPos findNearbyPickup() {
      if (mc.level != null && mc.player != null) {
         BlockPos nearestPickup = null;
         double nearestDistanceSquared = INITIAL_PICKUP_DISTANCE_SQUARED;
         Vec3 position = mc.player.position();

         for (ItemEntity itemEntity : mc.level.getEntitiesOfClass(ItemEntity.class, mc.player.getBoundingBox().inflate(PICKUP_SCAN_RADIUS))) {
            if (this.isSelectedPickupItem(itemEntity.getItem().getItem())) {
               double deltaX = Math.abs(itemEntity.getX() - position.x);
               double deltaY = Math.abs(itemEntity.getY() - position.y);
               double deltaZ = Math.abs(itemEntity.getZ() - position.z);
               if (!(deltaX <= PICKUP_NEAR_X_THRESHOLD) || !(deltaZ <= PICKUP_NEAR_Z_THRESHOLD) || !(deltaY <= PICKUP_NEAR_Y_THRESHOLD)) {
                  double distanceSquared = mc.player.distanceToSqr(itemEntity);
                  if (!(distanceSquared > MAX_PICKUP_DISTANCE_SQUARED) && distanceSquared < nearestDistanceSquared) {
                     nearestDistanceSquared = distanceSquared;
                     nearestPickup = itemEntity.blockPosition();
                  }
               }
            }
         }

         return nearestPickup;
      } else {
         return null;
      }
   }

   private void finishAnarchyTour() {
      this.earliestResetAnarchy = this.findEarliestResetAnarchy();
      if (this.earliestResetAnarchy == null) {
         this.tourCooldown = true;
         this.tourCooldownStopwatch.reset();
         this.tourIndex = 0;
         this.state = MineBaritone.State.TOUR_GO;
      } else {
         this.cancelMiningAndPathing();
         this.sendChatOrCommand(HUB_COMMAND);
         this.hubStopwatch.reset();
         this.state = MineBaritone.State.GO_HUB;
         ClientChat.send("минимальная анка " + this.earliestResetAnarchy + " (" + this.formatResetSummary() + ")");
      }
   }

   private void updatePostEntryScan() {
      this.updateResetTimes();
      this.scanSelectedOres();
      if (this.selectedOreAvailable) {
         if (!this.performArrivalBehavior()) {
            this.humanBehavior.scheduledOpeningAt = 0L;
            this.state = MineBaritone.State.MINING;
         }
      } else {
         boolean scanWaitElapsed = this.hubStopwatch.hasElapsedAtLeast(POST_ENTRY_SCAN_WAIT_MILLIS);
         if (MiningHumanBehaviorController.HUB_LEAD_ENABLED && this.humanBehavior.scheduledOpeningAt > 0L && System.currentTimeMillis() < this.humanBehavior.scheduledOpeningAt + POST_RESET_SCAN_EXTRA_WAIT_MILLIS && !this.hubStopwatch.hasElapsedAtLeast(POST_RESET_SCAN_MAX_WAIT_MILLIS)) {
            scanWaitElapsed = false;
         }

         if (scanWaitElapsed) {
            this.hubStopwatch.reset();
            this.humanBehavior.scheduledOpeningAt = 0L;
            this.tourIndex = 0;
            this.state = MineBaritone.State.TOUR_GO;
         }
      }
   }

   private void updateAnarchyTour() {
      if (this.tourCooldown) {
         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? !this.tourCooldownStopwatch.hasElapsedCached(() -> this.humanBehavior.sampleTriangularDelay(TOUR_HUMAN_COOLDOWN_MIN_MILLIS, TOUR_HUMAN_COOLDOWN_MAX_MILLIS)) : !this.tourCooldownStopwatch.hasElapsedAtLeast(TOUR_COOLDOWN_MILLIS)) {
            return;
         }

         this.tourCooldown = false;
      }

      String anarchy;
      for (anarchy = this.getTourAnarchyDigits(this.tourIndex);
         (anarchy == null || anarchy.isEmpty()) && this.tourIndex < 3;
         anarchy = this.getTourAnarchyDigits(this.tourIndex)
      ) {
         this.tourIndex++;
      }

      if (this.tourIndex >= 3) {
         this.finishAnarchyTour();
      } else if (!this.currentAnarchy.equals(anarchy)) {
         this.tourTargetAnarchy = anarchy;
         this.sendChatOrCommand("/an" + anarchy);
         this.anarchySwitchStopwatch.reset();
         this.state = MineBaritone.State.TOUR_CHECK;
      } else if (this.isMineChunkLoaded()) {
         this.updateResetTimes();
         this.scanSelectedOres();
         if (this.selectedOreAvailable) {
            if (!this.performArrivalBehavior()) {
               this.state = MineBaritone.State.MINING;
            }
         } else if (!this.startSaveIfNeeded()) {
            this.tourIndex++;
            if (this.tourIndex >= 3) {
               this.finishAnarchyTour();
            }
         }
      }
   }

   private boolean performArrivalBehavior() {
      if (!MiningHumanBehaviorController.REACTIONS_ENABLED) {
         return false;
      }

      if (!this.humanBehavior.waitForReaction(ARRIVAL_ACTION_KEY, ARRIVAL_ACTION_MIN_MILLIS, ARRIVAL_ACTION_MAX_MILLIS, ARRIVAL_ACTION_PROBABILITY, ARRIVAL_ACTION_COOLDOWN_MILLIS)) {
         return false;
      }

      if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.canPerformIdleBehavior()) {
         this.humanBehavior.updateIdleLook(getArrivalLookPosition(), false);
      }

      return true;
   }

   private void setAllowBreakOverride(Boolean allowBreak) {
      if (this.getPlayerBaritone() instanceof Baritone baritone) {
         baritone.setAllowBreak(allowBreak);
      }
   }

   private void updateMining() {
      this.scanSelectedOres();
      boolean mineProcessActive = this.getPlayerBaritone().getMineProcess().isActive();
      if (!mineProcessActive) {
         if (this.selectedOreAvailable && this.ore != null) {
            this.startSelectedOreMining();
         } else {
            BlockPos pickup = this.findNearbyPickup();
            if (pickup != null) {
               this.pickupTarget = pickup;
               this.state = MineBaritone.State.PICKUP;
            } else {
               this.cancelMiningAndPathing();
               if (!this.startSaveIfNeeded()) {
                  this.tourIndex = 0;
                  this.state = MineBaritone.State.TOUR_GO;
               }
            }
         }
      }
   }

   private void updateResourceSave() {
      if (mc.level != null && mc.player != null) {
         switch (this.state) {
            case SAVE_WAIT_ANARCHY:
               this.updateSaveAnarchyArrival();
               break;
            case SAVE_FIND_CHEST:
               this.updateFindSaveChest();
               break;
            case SAVE_DEPOSIT:
               this.updateDeposit();
               break;
            case SAVE_RETURN:
               this.updateSaveReturn();
               break;
            default:
               this.savingResources = false;
         }
      }
   }

   private boolean hasUnblacklistedOre(MineBaritone.Ore ore, BlockPos.MutableBlockPos scanPosition, Set<BlockPos> blacklist) {
      for (int y = 69; y <= 78; y++) {
         for (int x = -69; x <= -49; x++) {
            for (int z = 24; z <= 44; z++) {
               scanPosition.set(x, y, z);
               if (mc.level.hasChunkAt(scanPosition) && !blacklist.contains(scanPosition)) {
                  Block block = mc.level.getBlockState(scanPosition).getBlock();

                  for (Block oreBlock : ore.blocks) {
                     if (block == oreBlock) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private int countCountdownArmorStands() {
      AABB bounds = this.getCountdownBounds();
      return mc.level.getEntitiesOfClass(ArmorStand.class, bounds).size();
   }

   private Long readResetCountdownMillis() {
      for (ArmorStand armorStand : mc.level.getEntitiesOfClass(ArmorStand.class, this.getCountdownBounds())) {
         if (armorStand.getCustomName() != null) {
            Matcher matcher = resetCountdownPattern.matcher(armorStand.getCustomName().getString());
            if (matcher.find()) {
               int minutes = Integer.parseInt(matcher.group(1));
               int seconds = Integer.parseInt(matcher.group(2));
               return (minutes * SECONDS_PER_MINUTE + seconds) * MILLIS_PER_SECOND;
            }
         }
      }

      return null;
   }

   private void startSelectedOreMining() {
      if (!this.getPlayerBaritone().getMineProcess().isActive()) {
         this.pathGoal = null;
         BaritoneAPI.getProvider().getWorldScanner().repack(this.getPlayerBaritone().getPlayerContext());
         BlockOptionalMeta[] blocks = new BlockOptionalMeta[this.ore.blocks.length];

         for (int index = 0; index < this.ore.blocks.length; index++) {
            blocks[index] = new BlockOptionalMeta(this.ore.blocks[index]);
         }

         this.getPlayerBaritone().getMineProcess().mine(MAX_MINE_COUNT, blocks);
      }
   }

   public static void blacklistBlock(BlockPos block) {
      try {
         bindCurrentOwnerState();
         MineBaritone module = BritvaClient.getInstance().getModules().get(MineBaritone.class);
         if (module != null
            && module.isEnabled()
            && module.currentAnarchy != null
            && !module.currentAnarchy.isEmpty()) {
            module.getOwnerBlacklists()
               .computeIfAbsent(module.currentAnarchy, anarchy -> new HashSet<>())
               .add(block.immutable());
            Long resetMillis = module.resetTimesByAnarchy.get(module.currentAnarchy);
            if (resetMillis != null) {
               module.getOwnerBlacklistResetTimes().putIfAbsent(module.currentAnarchy, resetMillis);
            }
         }
      } catch (Exception ignoredBlacklistFailure) {
      }
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      bindCurrentOwnerState();
      this.resetMining();
      this.state = MineBaritone.State.TOUR_GO;
      this.tourIndex = 0;
      this.earliestResetAnarchy = null;
      this.tourTargetAnarchy = null;
      this.tourCooldown = false;
      this.tourCooldownStopwatch.reset();

      try {
         if (BritvaClient.getInstance().getModules().getXrayBaritone().isEnabled()) {
            ClientChat.send(XRAY_INCOMPATIBLE_MESSAGE);
            this.revokeCurrentOwner();
            this.setEnabled(false);
            return;
         }
      } catch (Throwable ignoredXrayLookupFailure) {
      }

      sg.BaritoneDefaults.restoreGlobal();
      ClientChat.send(PICKAXE_RECOMMENDATION_MESSAGE, ChatFormatting.RED);
      this.rejectBulldozerPickaxe();
      BaritoneAPI.getSettings().blacklistClosestOnFailure.value = true;
      BaritoneAPI.getSettings().freeLook.value = true;
      BaritoneAPI.getSettings().blockFreeLook.value = true;
      this.setAllowBreakOverride(true);
      this.getOwnerBlacklists().clear();
      this.getOwnerBlacklistResetTimes().clear();
      this.resetTimesByAnarchy.clear();
      this.tourIndex = 0;
      this.earliestResetAnarchy = null;
      this.tourTargetAnarchy = null;
      this.resetResourceSave();
      this.stopEating();
      this.saveBaritoneSettings();
      this.configureMiningSettings();
   }

   private String getTourAnarchyDigits(int tourIndex) {
      if (tourIndex >= 0 && tourIndex <= 2) {
         String anarchy = this.getConfiguredAnarchyCommand(tourIndex + 1).replaceAll(ANARCHY_STRIP_REGEX, "");
         String saveAnarchy = stripNonDigits(this.saveAnarchy.getValue());
         return !saveAnarchy.isEmpty() && saveAnarchy.equals(anarchy) ? "" : anarchy;
      } else {
         return "";
      }
   }

   private void restoreBaritoneSettings() {
      Settings settings = Baritone.settings();
      if (savedAllowPlace != null) {
         settings.allowPlace.value = savedAllowPlace;
      }

      if (savedAllowParkour != null) {
         settings.allowParkour.value = savedAllowParkour;
      }

      if (savedAllowParkourPlace != null) {
         settings.allowParkourPlace.value = savedAllowParkourPlace;
      }

      if (savedMaxFallHeightNoWater != null) {
         settings.maxFallHeightNoWater.value = savedMaxFallHeightNoWater;
      }

      if (savedMaxFallHeightBucket != null) {
         settings.maxFallHeightBucket.value = savedMaxFallHeightBucket;
      }

      if (savedAllowDownward != null) {
         settings.allowDownward.value = savedAllowDownward;
      }

      if (savedLegitMine != null) {
         settings.legitMine.value = savedLegitMine;
      }

      if (savedExploreForBlocks != null) {
         settings.exploreForBlocks.value = savedExploreForBlocks;
      }

      if (savedMinYLevelWhileMining != null) {
         settings.minYLevelWhileMining.value = savedMinYLevelWhileMining;
      }

      if (savedMaxYLevelWhileMining != null) {
         settings.maxYLevelWhileMining.value = savedMaxYLevelWhileMining;
      }

      savedAllowParkourPlace = null;
      savedAllowParkour = null;
      savedAllowPlace = null;
      savedExploreForBlocks = null;
      savedLegitMine = null;
      savedAllowDownward = null;
      savedMaxFallHeightBucket = null;
      savedMaxFallHeightNoWater = null;
      savedMaxYLevelWhileMining = null;
      savedMinYLevelWhileMining = null;
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (owner != null) {
         ownersRestrictingMineBounds.remove(owner);
      }

      bindCurrentOwnerState();
      this.cancelMiningAndPathing();
      this.resetMining();
      this.getOwnerBlacklists().clear();
      this.getOwnerBlacklistResetTimes().clear();
      this.resetTimesByAnarchy.clear();
      this.tourIndex = 0;
      this.earliestResetAnarchy = null;
      this.tourTargetAnarchy = null;
      this.resetResourceSave();
      this.stopEating();
      this.releaseInteractionKeys();
      this.setAllowBreakOverride(null);
      this.restoreBaritoneSettings();
   }

   private void startResourceSave() {
      this.cancelMiningAndPathing();
      this.returnAnarchy = this.currentAnarchy;
      if (this.returnAnarchy == null || this.returnAnarchy.isEmpty()) {
         this.returnAnarchy = this.getTourAnarchyDigits(0);
      }

      this.tourIndexBeforeSave = this.tourIndex;
      this.savingResources = true;
      this.saveAnarchyArrived = false;
      this.returningFromSave = false;
      this.returnAnarchyArrived = false;
      this.saveChest = null;
      this.chestOpenAttempts = 0;
      this.transitionOrigin = mc.player.blockPosition();
      this.transitionDimension = mc.level.dimension().location().toString();
      this.stableArrivalPosition = null;
      String saveAnarchy = this.getSaveAnarchyDigits();
      if (saveAnarchy.isEmpty()) {
         this.savingResources = false;
      } else {
         this.setAllowBreakOverride(false);
         this.sendChatOrCommand("/an" + saveAnarchy);
         this.saveAnarchyStopwatch.reset();
         this.state = MineBaritone.State.SAVE_WAIT_ANARCHY;
      }
   }

   private static String stripNonDigits(String text) {
      return text == null ? "" : text.replaceAll(ANARCHY_NON_DIGITS_REGEX, "");
   }

   private void resetMining() {
      this.ore = null;
      this.selectedOreAvailable = false;
      this.pathGoal = null;
      this.tourEmptyChecks = 0;
      this.pickupTarget = null;
      this.tourTargetAnarchy = null;
      this.scanStopwatch.reset();
      this.lastMovementPosition = null;
      this.movementStopwatch.reset();
      this.waitingForStuckWarp = false;
   }

   private boolean needsFood() {
      int foodLevel = mc.player.getFoodData().getFoodLevel();
      boolean lowHealth = mc.player.getHealth() < LOW_HEALTH_FOOD_THRESHOLD;
      return foodLevel < 15 || lowHealth && foodLevel < 20;
   }

   private void scanSelectedOres() {
      this.ore = null;
      this.selectedOreAvailable = false;
      Set<BlockPos> blacklist = this.getCurrentAnarchyBlacklist();
      BlockPos.MutableBlockPos scanPosition = new BlockPos.MutableBlockPos();

      for (MineBaritone.Ore ore : MineBaritone.Ore.values()) {
         if (this.selectedOres.isSelected(ore.settingLabel) && this.hasUnblacklistedOre(ore, scanPosition, blacklist)) {
            this.ore = ore;
            this.selectedOreAvailable = true;
            return;
         }
      }
   }

   private void updateBlockedOreBlacklist() {
      if (this.isAnarchyMiningState() && mc.player != null && mc.level != null) {
         if (this.currentAnarchy != null && !this.currentAnarchy.isEmpty()) {
            if (this.blockedOreTarget != null && !this.isSelectedOreBlock(mc.level.getBlockState(this.blockedOreTarget).getBlock())) {
               this.blockedOreTarget = null;
            }

            if (this.blockedOreTarget != null) {
               if (this.blockedOreStopwatch.hasElapsedAtLeast(BLOCKED_ORE_TIMEOUT_MILLIS)) {
                  this.getCurrentAnarchyBlacklist().add(this.blockedOreTarget);
                  this.blockedOreTarget = null;
               }
            } else if (this.blockedOreScanStopwatch.hasElapsed(BLOCKED_ORE_SCAN_INTERVAL_MILLIS, true)) {
               BlockPos position = mc.player.blockPosition();
               Set<BlockPos> blacklist = this.getCurrentAnarchyBlacklist();
               BlockPos.MutableBlockPos scanPosition = new BlockPos.MutableBlockPos();
               BlockPos nearestOre = null;
               double nearestDistanceSquared = INITIAL_BLOCKED_ORE_DISTANCE_SQUARED;
               int radius = 10;

               for (int offsetX = -radius;
                  offsetX <= radius;
                  offsetX++
               ) {
                  for (int offsetY = -radius;
                     offsetY <= radius;
                     offsetY++
                  ) {
                     for (int offsetZ = -radius;
                        offsetZ <= radius;
                        offsetZ++
                     ) {
                        scanPosition.set(
                           position.getX() + offsetX,
                           position.getY() + offsetY,
                           position.getZ() + offsetZ
                        );
                        if (!blacklist.contains(scanPosition)
                           && this.isSelectedOreBlock(mc.level.getBlockState(scanPosition).getBlock())) {
                           double distanceSquared = scanPosition.distSqr(position);
                           if (distanceSquared < nearestDistanceSquared) {
                              nearestDistanceSquared = distanceSquared;
                              nearestOre = scanPosition.immutable();
                           }
                        }
                     }
                  }
               }

               if (nearestOre != null) {
                  this.blockedOreTarget = nearestOre;
                  this.blockedOreStopwatch.reset();
               }
            }
         }
      }
   }

   private boolean canTakeMiningBreak() {
      if (mc.player == null || mc.level == null || mc.gameMode == null) {
         return false;
      }

      if (!this.eating && !mc.gameMode.isDestroying() && mc.player.onGround()) {
         if (!mc.player.isInWater() && !mc.player.isInLava() && !(mc.player.getHealth() < MIN_BREAK_HEALTH)) {
            if (!this.getPlayerBaritone().getMineProcess().isActive()) {
               return false;
            }

            for (Player otherPlayer : mc.level.players()) {
               if (otherPlayer != mc.player
                  && !BotSessionManager.getInstance().isKnownAccountName(otherPlayer.getName().getString())
                  && otherPlayer.distanceToSqr(mc.player) < OTHER_PLAYER_BREAK_DISTANCE_SQUARED) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void updateCurrentAnarchy() {
      for (Objective objective : mc.level.getScoreboard().getObjectives()) {
         String title = objective.getDisplayName().getString();
         if (title.contains(ANARCHY_OBJECTIVE_TOKEN)) {
            this.currentAnarchy = title.split(ANARCHY_SPLIT_TOKEN)[1].trim();
            return;
         }
      }

      if (this.isInHub()) {
         this.currentAnarchy = "";
      }
   }

   private void updateDeposit() {
      if (!(mc.player.containerMenu instanceof ChestMenu menu)) {
         this.humanBehavior.saveSplitStage = 0;
         this.chestOpenStopwatch.setElapsed(MISSING_CHEST_MENU_ELAPSED_MILLIS);
         this.state = MineBaritone.State.SAVE_FIND_CHEST;
      } else if (MiningHumanBehaviorController.PACED_CLICKS_ENABLED) {
         this.updateHumanDeposit(menu);
      } else if (this.depositStopwatch.hasElapsedAtLeast(DEPOSIT_CLICK_INTERVAL_MILLIS)) {
         this.depositStopwatch.reset();
         int containerId = menu.containerId;
         ItemStack carried = menu.getCarried();
         if (!carried.isEmpty()) {
            int emptySlot = this.findEmptyChestSlot(menu);
            if (emptySlot != -1) {
               mc.gameMode.handleInventoryMouseClick(containerId, emptySlot, 0, ClickType.PICKUP, mc.player);
            } else {
               this.returningFromSave = false;
               this.state = MineBaritone.State.SAVE_RETURN;
            }
         } else {
            int resourceSlot = -1;

            for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
               Slot slot = menu.slots.get(slotIndex);
               if (slot.container == mc.player.getInventory()) {
                  ItemStack stack = slot.getItem();
                  if (this.isSelectedSaveItem(stack.getItem()) && stack.getCount() >= 2) {
                     resourceSlot = slotIndex;
                     break;
                  }
               }
            }

            if (resourceSlot == -1) {
               this.returningFromSave = false;
               this.state = MineBaritone.State.SAVE_RETURN;
            } else {
               int emptySlot = this.findEmptyChestSlot(menu);
               if (emptySlot == -1) {
                  this.returningFromSave = false;
                  this.state = MineBaritone.State.SAVE_RETURN;
               } else {
                  mc.gameMode.handleInventoryMouseClick(containerId, resourceSlot, 0, ClickType.PICKUP, mc.player);
                  mc.gameMode.handleInventoryMouseClick(containerId, resourceSlot, 1, ClickType.PICKUP, mc.player);
                  mc.gameMode.handleInventoryMouseClick(containerId, emptySlot, 0, ClickType.PICKUP, mc.player);
               }
            }
         }
      }
   }

   private boolean isInsideMineBounds() {
      BlockPos position = mc.player.blockPosition();
      return position.getX() >= -69
         && position.getX() <= -49
         && position.getY() >= 69
         && position.getY() <= 78
         && position.getZ() >= 24
         && position.getZ() <= 44;
   }

   private void saveBaritoneSettings() {
      Settings settings = Baritone.settings();
      savedAllowPlace = settings.allowPlace.value;
      savedAllowParkour = settings.allowParkour.value;
      savedAllowParkourPlace = settings.allowParkourPlace.value;
      savedMaxFallHeightNoWater = settings.maxFallHeightNoWater.value;
      savedMaxFallHeightBucket = settings.maxFallHeightBucket.value;
      savedAllowDownward = settings.allowDownward.value;
      savedLegitMine = settings.legitMine.value;
      savedExploreForBlocks = settings.exploreForBlocks.value;
      savedMinYLevelWhileMining = settings.minYLevelWhileMining.value;
      savedMaxYLevelWhileMining = settings.maxYLevelWhileMining.value;
   }

   @Override
   public void onOwnerRevoked() {
      bindCurrentOwnerState();
      this.stopEating();
      this.releaseInteractionKeys();
      this.cancelMiningAndPathing();
      this.setAllowBreakOverride(null);

      try {
         this.getPlayerBaritone().getInputOverrideHandler().clearAllKeys();
      } catch (Throwable ignoredInputClearFailure) {
      }
   }

   private void swapFoodToHotbar(int inventorySlot, int hotbarSlot) {
      if (inventorySlot >= 9 && inventorySlot <= 35 && hotbarSlot >= 0 && hotbarSlot <= 8) {
         mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, inventorySlot, hotbarSlot, ClickType.SWAP, mc.player);
      }
   }

   private long randomPickaxeUseDelayMillis() {
      return PICKAXE_USE_MIN_DELAY_MILLIS + (long)(Math.random() * PICKAXE_USE_RANDOM_DELAY_RANGE_MILLIS);
   }

   private void stopEating() {
      this.setUsingMainHandItem(false);
      this.humanBehavior.clearClickState();
      this.eating = false;
      this.eatingHotbarSlot = -1;
      this.eatingStartedMillis = 0L;
   }

   private boolean shouldSaveResources() {
      return this.saveResources.getValue() && !this.getSaveAnarchyDigits().isEmpty() ? this.countFullResourceStacks() >= this.stacksBeforeSave.getValue().intValue() : false;
   }

   private void expireBlacklistOnReset() {
      if (this.currentAnarchy != null && !this.currentAnarchy.isEmpty()) {
         Long resetMillis = this.resetTimesByAnarchy.get(this.currentAnarchy);
         if (resetMillis != null) {
            Long blacklistResetMillis = this.getOwnerBlacklistResetTimes().get(this.currentAnarchy);
            if (blacklistResetMillis == null) {
               this.getOwnerBlacklistResetTimes().put(this.currentAnarchy, resetMillis);
            } else {
               if (resetMillis > blacklistResetMillis + BLACKLIST_RESET_THRESHOLD_MILLIS) {
                  Set<BlockPos> blacklist = this.getOwnerBlacklists().get(this.currentAnarchy);
                  if (blacklist != null && !blacklist.isEmpty()) {
                     blacklist.clear();
                  }

                  this.getOwnerBlacklistResetTimes().put(this.currentAnarchy, resetMillis);
               }
            }
         }
      }
   }

   private boolean isBulldozerPickaxe(ItemStack stack) {
      try {
         String customDataText = BritvaClient.getStackComponentsText(stack);
         if (customDataText != null && customDataText.toLowerCase().contains(BULLDOZER_CUSTOM_DATA_TOKEN)) {
            return true;
         }
      } catch (Throwable ignoredCustomDataFailure) {
      }

      try {
         String displayName = stack.getDisplayName().getString();
         if (displayName != null && displayName.toLowerCase().contains(BULLDOZER_DISPLAY_TOKEN)) {
            return true;
         }
      } catch (Throwable ignoredDisplayNameFailure) {
      }

      return false;
   }

   private void updateHumanDeposit(ChestMenu menu) {
      if (this.depositStopwatch.hasElapsedAtLeast(this.humanBehavior.saveClickDelayMillis)) {
         this.depositStopwatch.reset();
         this.humanBehavior.saveClickDelayMillis = this.humanBehavior.sampleSaveClickDelay();
         int containerId = menu.containerId;
         if (this.humanBehavior.saveSplitStage == 1) {
            mc.gameMode.handleInventoryMouseClick(containerId, this.humanBehavior.saveSourceSlot, 1, ClickType.PICKUP, mc.player);
            this.humanBehavior.saveSplitStage = 2;
         } else if (this.humanBehavior.saveSplitStage == 2) {
            int emptySlot = this.findEmptyChestSlot(menu);
            this.humanBehavior.saveSplitStage = 0;
            if (emptySlot == -1) {
               this.returningFromSave = false;
               this.state = MineBaritone.State.SAVE_RETURN;
            } else {
               mc.gameMode.handleInventoryMouseClick(containerId, emptySlot, 0, ClickType.PICKUP, mc.player);
            }
         } else {
            ItemStack carried = menu.getCarried();
            if (!carried.isEmpty()) {
               int emptySlot = this.findEmptyChestSlot(menu);
               if (emptySlot != -1) {
                  mc.gameMode.handleInventoryMouseClick(containerId, emptySlot, 0, ClickType.PICKUP, mc.player);
               } else {
                  this.returningFromSave = false;
                  this.state = MineBaritone.State.SAVE_RETURN;
               }
            } else {
               int resourceSlot = -1;

               for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
                  Slot slot = menu.slots.get(slotIndex);
                  if (slot.container == mc.player.getInventory()) {
                     ItemStack stack = slot.getItem();
                     if (this.isSelectedSaveItem(stack.getItem()) && stack.getCount() >= 2) {
                        resourceSlot = slotIndex;
                        break;
                     }
                  }
               }

               if (resourceSlot != -1 && this.findEmptyChestSlot(menu) != -1) {
                  mc.gameMode.handleInventoryMouseClick(containerId, resourceSlot, 0, ClickType.PICKUP, mc.player);
                  this.humanBehavior.saveSourceSlot = resourceSlot;
                  this.humanBehavior.saveSplitStage = 1;
               } else {
                  this.returningFromSave = false;
                  this.state = MineBaritone.State.SAVE_RETURN;
               }
            }
         }
      }
   }

   private Map<String, Set<BlockPos>> getOwnerBlacklists() {
      Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
      synchronized (this.blacklistsByOwner) {
         return this.blacklistsByOwner.computeIfAbsent(owner, blacklistOwnerKey -> new HashMap<>());
      }
   }

   private void startEating(int hotbarSlot) {
      this.cancelMiningAndPathing();
      this.getPlayerBaritone().getInputOverrideHandler().clearAllKeys();
      this.eatingHotbarSlot = hotbarSlot;
      mc.player.getInventory().selected = hotbarSlot;
      this.eatingStartedMillis = System.currentTimeMillis();
      this.humanBehavior.sampleItemUseReactionDelay();
      this.eating = true;
   }

   private void updateMineWarp() {
      BlockPos position = mc.player.blockPosition();
      boolean movedAfterWarp = this.positionBeforeMineWarp != null && Math.sqrt(this.positionBeforeMineWarp.distSqr(position)) > WARP_MOVEMENT_THRESHOLD;
      if (movedAfterWarp) {
         if (this.mineWarpStopwatch.hasElapsedAtLeast(WARP_MOVE_SETTLE_MILLIS)) {
            this.positionBeforeMineWarp = null;
            this.state = MineBaritone.State.MINING;
         }
      } else if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.mineWarpStopwatch.hasElapsedRandomized(WARP_RANDOM_BASE_MILLIS, WARP_RANDOM_RANGE_MILLIS) : this.mineWarpStopwatch.hasElapsed(WARP_INTERVAL_MILLIS, true)) {
         this.sendChatOrCommand(WARP_COMMAND);
         this.positionBeforeMineWarp = mc.player.blockPosition();
      }
   }

   public MineBaritone() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.selectedOres = new MultiSelectSetting(ORES_LABEL, DEBRIS_LABEL, DIAMONDS_LABEL, GOLD_LABEL, LAPIS_LABEL, REDSTONE_LABEL, IRON_LABEL);
      this.firstAnarchy = new TextSetting(FIRST_ANARCHY_LABEL, FIRST_ANARCHY_DEFAULT);
      this.secondAnarchy = new TextSetting(SECOND_ANARCHY_LABEL, SECOND_ANARCHY_DEFAULT);
      this.thirdAnarchy = new TextSetting(THIRD_ANARCHY_LABEL, THIRD_ANARCHY_DEFAULT);
      this.autoEat = new BooleanSetting(AUTO_EAT_LABEL, true);
      this.saveResources = new BooleanSetting(SAVE_RESOURCES_LABEL, false).withDescription(SAVE_RESOURCES_DESCRIPTION);
      this.stacksBeforeSave = new SliderSetting(STACKS_BEFORE_SAVE_LABEL, DEFAULT_STACKS_BEFORE_SAVE, 1.0F, MAX_STACKS_BEFORE_SAVE, 1.0F).withDescription(STACKS_BEFORE_SAVE_DESCRIPTION);
      this.saveAnarchy = new TextSetting(SAVE_ANARCHY_LABEL, SAVE_ANARCHY_DEFAULT).withDescription(SAVE_ANARCHY_DESCRIPTION);
      this.state = MineBaritone.State.TOUR_GO;
      this.stairsWarpStopwatch = new Stopwatch();
      this.humanBehavior = new MiningHumanBehaviorController();
      this.scanStopwatch = new Stopwatch();
      this.statusLogStopwatch = new Stopwatch();
      this.hubStopwatch = new Stopwatch();
      this.mineWarpStopwatch = new Stopwatch();
      this.anarchySwitchStopwatch = new Stopwatch();
      this.armorStandCountStopwatch = new Stopwatch();
      this.positionBeforeMineWarp = null;
      this.tourTargetAnarchy = null;
      this.currentAnarchy = "";
      this.resetTimesByAnarchy = new HashMap<>();
      this.tourIndex = 0;
      this.earliestResetAnarchy = null;
      this.ore = null;
      this.selectedOreAvailable = false;
      this.pathGoal = null;
      this.pickupTarget = null;
      this.blacklistsByOwner = new WeakHashMap<>();
      this.blacklistResetTimesByOwner = new WeakHashMap<>();
      this.savingResources = false;
      this.saveAnarchyArrived = false;
      this.returningFromSave = false;
      this.returnAnarchyArrived = false;
      this.saveChest = null;
      this.transitionOrigin = null;
      this.stableArrivalPosition = null;
      this.transitionDimension = "";
      this.returnAnarchy = "";
      this.resourcesBeforeDeposit = 0;
      this.chestOpenAttempts = 0;
      this.tourIndexBeforeSave = 0;
      this.saveAnarchyStopwatch = new Stopwatch();
      this.chestOpenStopwatch = new Stopwatch();
      this.depositStopwatch = new Stopwatch();
      this.saveReturnStopwatch = new Stopwatch();
      this.eating = false;
      this.eatingHotbarSlot = -1;
      this.eatingStartedMillis = 0L;
      this.foodSwapStopwatch = new Stopwatch();
      this.movementStopwatch = new Stopwatch();
      this.stuckWarpStopwatch = new Stopwatch();
      this.lastMovementPosition = null;
      this.waitingForStuckWarp = false;
      this.blockedOreStopwatch = new Stopwatch();
      this.blockedOreScanStopwatch = new Stopwatch();
      this.blockedOreTarget = null;
      this.stalledPathCancelStopwatch = new Stopwatch();
      this.pickaxeUseStopwatch = new Stopwatch();
      this.pickaxeUseDelayMillis = this.randomPickaxeUseDelayMillis();
      this.unusedStopwatch = new Stopwatch();
      this.tourCooldown = false;
      this.tourCooldownStopwatch = new Stopwatch();
      this.tourEmptyChecks = 0;
      this.anarchySwitchAttempts = 0;
      this.setSessionScoped(true);
      this.addSettings(this.selectedOres, this.firstAnarchy, this.secondAnarchy, this.thirdAnarchy, this.autoEat, this.saveResources, this.stacksBeforeSave, this.saveAnarchy);
      this.saveAnarchy.visibleWhen(() -> this.saveResources.getValue());
      this.stacksBeforeSave.visibleWhen(() -> this.saveResources.getValue());
   }

   private void resumeAfterResourceSave() {
      this.savingResources = false;
      this.returningFromSave = false;
      this.saveAnarchyArrived = false;
      this.returnAnarchyArrived = false;
      this.saveChest = null;
      this.tourIndex = this.tourIndexBeforeSave;
      this.scanStopwatch.reset();
      this.state = MineBaritone.State.SCAN_ON_START;
   }

   private boolean pathToBlock(BlockPos block) {
      if (block == null) {
         return false;
      }

      double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(block));
      if (distanceSquared <= 1.0) {
         return true;
      }

      boolean goalActive;
      try {
         goalActive = this.getPlayerBaritone().getCustomGoalProcess().isActive();
      } catch (Throwable ignoredGoalLookupFailure) {
         goalActive = false;
      }

      if (!block.equals(this.pathGoal) || !goalActive) {
         this.pathGoal = block.immutable();
         BlockPos goal = block.immutable();
         IBaritone baritone = this.getPlayerBaritone();
         mc.schedule(
            () -> {
               try {
                  baritone.getCustomGoalProcess()
                     .setGoalAndPath(new GoalBlock(goal.getX(), goal.getY(), goal.getZ()));
               } catch (Throwable ignoredPathScheduleFailure) {
               }
            }
         );
      }

      return false;
   }

   private void configureMiningSettings() {
      Settings settings = Baritone.settings();
      settings.allowPlace.value = false;
      settings.allowParkour.value = true;
      settings.allowParkourPlace.value = false;
      settings.maxFallHeightNoWater.value = 255;
      settings.maxFallHeightBucket.value = 0;
      settings.allowDownward.value = true;
      settings.legitMine.value = false;
      settings.exploreForBlocks.value = false;
      settings.minYLevelWhileMining.value = 0;
      settings.maxYLevelWhileMining.value = 120;
      settings.smoothLook.value = true;
      settings.smoothLookTicks.value = 5;
      settings.smoothLookSpeed.value = SMOOTH_LOOK_SPEED;
   }

   @Override
   public String getSessionStatus(Object owner) {
      MineBaritone.State state = owner == currentOwner
         ? this.state
         : (statesByOwner.containsKey(owner) ? statesByOwner.get(owner).state : null);
      if (state == null) {
         return STATUS_NO_DATA;
      }

      return switch (state) {
         case TOUR_GO, TOUR_CHECK -> STATUS_ANARCHY_TOUR;
         case MINING -> STATUS_MINING;
         case PICKUP -> STATUS_PICKUP;
         case GO_HUB, HUB_WAIT -> STATUS_HUB;
         case ENTER_ANARCHY, WARP_WAIT -> STATUS_TRANSITION;
         case SCAN_AFTER_ENTER, SCAN_ON_START -> STATUS_SCAN;
         case SAVE_WAIT_ANARCHY, SAVE_FIND_CHEST, SAVE_DEPOSIT, SAVE_RETURN -> STATUS_SAVE_RESOURCES;
      };
   }

   private boolean isSaveAnarchy() {
      String saveAnarchy = stripNonDigits(this.saveAnarchy.getValue());
      return !saveAnarchy.isEmpty() && saveAnarchy.equals(stripNonDigits(this.currentAnarchy));
   }

   private void cancelStalledPath() {
      try {
         IBaritone baritone = this.getPlayerBaritone();
         if (baritone == null) {
            return;
         }

         boolean pathOrMineActive = baritone.getMineProcess().isActive()
            || baritone.getPathingBehavior().isPathing()
            || baritone.getCustomGoalProcess().isActive();
         if (!pathOrMineActive) {
            return;
         }

         if (!this.stalledPathCancelStopwatch.hasElapsed(STALLED_PATH_CANCEL_INTERVAL_MILLIS, true)) {
            return;
         }

         sg.ClientTraceLog.log(STALLED_PATH_TRACE_CHANNEL, "стадия " + this.state + " не двигается, а Baritone активен — гашу");
         this.cancelMiningAndPathing();
         baritone.getInputOverrideHandler().clearAllKeys();
      } catch (Throwable ignoredCancelFailure) {
      }
   }

   private boolean isBoundedMiningState() {
      return this.state == MineBaritone.State.SCAN_ON_START || this.state == MineBaritone.State.MINING || this.state == MineBaritone.State.PICKUP;
   }

   private BlockPos findNearbyChest(int radius) {
      BlockPos position = mc.player.blockPosition();
      BlockPos nearestChest = null;
      double nearestDistanceSquared = INITIAL_CHEST_DISTANCE_SQUARED;

      for (int offsetX = -radius; offsetX <= radius; offsetX++) {
         for (int offsetY = -radius; offsetY <= radius; offsetY++) {
            for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
               BlockPos candidate = position.offset(
                  offsetX, offsetY, offsetZ
               );
               Block block = mc.level.getBlockState(candidate).getBlock();
               if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
                  double distanceSquared = position.distSqr(candidate);
                  if (distanceSquared < nearestDistanceSquared) {
                     nearestDistanceSquared = distanceSquared;
                     nearestChest = candidate;
                  }
               }
            }
         }
      }

      return nearestChest;
   }

   private void updateFindSaveChest() {
      if (this.saveChest == null) {
         this.saveChest = this.findNearbyChest(3);
         if (this.saveChest != null) {
            this.chestOpenStopwatch.setElapsed(INITIAL_CHEST_OPEN_ELAPSED_MILLIS);
         }
      }

      if (this.saveChest == null) {
         if (this.saveAnarchyStopwatch.hasElapsedAtLeast(CHEST_FIND_TIMEOUT_MILLIS)) {
            this.returningFromSave = false;
            this.state = MineBaritone.State.SAVE_RETURN;
         }
      } else if (mc.player.containerMenu instanceof ChestMenu) {
         this.resourcesBeforeDeposit = this.countResourceItems();
         this.depositStopwatch.reset();
         this.state = MineBaritone.State.SAVE_DEPOSIT;
      } else if (!MiningHumanBehaviorController.HUMAN_AIM_ENABLED) {
         if (this.chestOpenStopwatch.hasElapsed(CHEST_OPEN_INTERVAL_MILLIS, true)) {
            if (++this.chestOpenAttempts > 3) {
               this.returningFromSave = false;
               this.state = MineBaritone.State.SAVE_RETURN;
               return;
            }

            this.lookAtBlock(this.saveChest);
            BlockHitResult directHit = new BlockHitResult(Vec3.atCenterOf(this.saveChest), Direction.UP, this.saveChest, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, directHit);
         }
      } else {
         BlockHitResult suggestedHit = MiningHumanBehaviorController.findVisibleBlockHit(this.saveChest);
         this.humanBehavior.aimAtPoint(this.humanBehavior.getAimPointOnFace(this.saveChest, suggestedHit));
         BlockHitResult reachableHit = this.humanBehavior.getSafeBlockHit(this.saveChest, mc.player.blockInteractionRange());
         boolean allowFallbackHit = reachableHit == null && this.humanBehavior.hasAimedAtBlockLongerThan(this.saveChest, CHEST_INTERACTION_FALLBACK_WAIT_MILLIS);
         if ((reachableHit != null || allowFallbackHit) && this.chestOpenStopwatch.hasElapsedAtLeast(HUMAN_CHEST_OPEN_INTERVAL_MILLIS)) {
            this.chestOpenStopwatch.reset();
            if (++this.chestOpenAttempts > 3) {
               this.returningFromSave = false;
               this.state = MineBaritone.State.SAVE_RETURN;
               return;
            }

            MiningHumanBehaviorController.useMainHandOnBlock(reachableHit != null ? reachableHit : MiningHumanBehaviorController.getBlockHitOrFallback(this.saveChest));
         }
      }
   }

   private Set<BlockPos> getCurrentAnarchyBlacklist() {
      if (this.currentAnarchy != null && !this.currentAnarchy.isEmpty()) {
         this.expireBlacklistOnReset();
         return this.getOwnerBlacklists().computeIfAbsent(this.currentAnarchy, anarchy -> new HashSet<>());
      } else {
         return Collections.emptySet();
      }
   }

   public static boolean isOutsideRestrictedMineBounds(int x, int y, int z) {
      MineBaritone module = INSTANCE.get();
      return module != null && module.isEnabled() && !ownersRestrictingMineBounds.isEmpty()
         ? x < -69
            || x > -49
            || y < 69
            || y > 78
            || z < 24
            || z > 44
         : false;
   }

   private int countResourceItems() {
      int count = 0;

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getItem(slot);
         if (this.isSelectedSaveItem(stack.getItem())) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private int countFullResourceStacks() {
      int fullStacks = 0;

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getItem(slot);
         if (this.isSelectedSaveItem(stack.getItem()) && stack.getCount() >= stack.getMaxStackSize()) {
            fullStacks++;
         }
      }

      return fullStacks;
   }

   private void updateWaitForReset() {
      if (this.earliestResetAnarchy == null) {
         this.tourIndex = 0;
         this.state = MineBaritone.State.TOUR_GO;
      } else {
         Long resetMillis = this.resetTimesByAnarchy.get(this.earliestResetAnarchy);
         if (resetMillis == null) {
            this.tourIndex = 0;
            this.state = MineBaritone.State.TOUR_GO;
         } else {
            long timeUntilResetMillis = resetMillis - System.currentTimeMillis();
            long entryLeadMillis = MiningHumanBehaviorController.HUB_LEAD_ENABLED ? this.humanBehavior.getHubLeadDelay(this.earliestResetAnarchy, HUMAN_RESET_ENTRY_LEAD_MILLIS) : RESET_ENTRY_LEAD_MILLIS;
            if (timeUntilResetMillis <= entryLeadMillis) {
               this.sendChatOrCommand("/an" + this.earliestResetAnarchy);
               if (MiningHumanBehaviorController.HUB_LEAD_ENABLED) {
                  this.humanBehavior.clearHubTarget();
                  this.humanBehavior.scheduledOpeningAt = resetMillis;
               }

               this.anarchySwitchStopwatch.reset();
               this.state = MineBaritone.State.ENTER_ANARCHY;
            }
         }
      }
   }

   public static boolean isConfiguredOreItem(Item item) {
      MineBaritone module;
      try {
         module = BritvaClient.getInstance().getModules().get(MineBaritone.class);
      } catch (Exception ignoredModuleLookupFailure) {
         return false;
      }

      if (module == null) {
         return false;
      }

      for (MineBaritone.Ore ore : MineBaritone.Ore.values()) {
         if (module.selectedOres.isSelected(ore.settingLabel)) {
            for (Item oreItem : ore.items) {
               if (item == oreItem) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void updateAutoEat() {
      if (this.eating) {
         if (this.eatingStartedMillis != 0L && System.currentTimeMillis() - this.eatingStartedMillis <= EAT_TIMEOUT_MILLIS) {
            if (this.eatingHotbarSlot >= 0 && this.eatingHotbarSlot <= 8 && mc.player.getInventory().selected != this.eatingHotbarSlot) {
               mc.player.getInventory().selected = this.eatingHotbarSlot;
            }

            if (!this.hasFoodComponent(mc.player.getMainHandItem().getItem())) {
               this.stopEating();
            } else if (!MiningHumanBehaviorController.REACTIONS_ENABLED || System.currentTimeMillis() - this.eatingStartedMillis >= this.humanBehavior.itemUseReactionDelayMillis) {
               this.setUsingMainHandItem(true);
               if (mc.player.getFoodData().getFoodLevel() >= 20) {
                  this.stopEating();
               }
            }
         } else {
            this.stopEating();
         }
      } else if (!this.needsFood()) {
         this.humanBehavior.clearClickState();
      } else {
         int foodSlot = this.findFoodSlot();
         if (foodSlot == -1) {
            this.humanBehavior.clearClickState();
         } else if (foodSlot > 8) {
            if (MiningHumanBehaviorController.PACED_CLICKS_ENABLED) {
               if (!this.humanBehavior.hasPerformedClick()) {
                  this.cancelMiningAndPathing();
                  this.getPlayerBaritone().getInputOverrideHandler().clearAllKeys();
                  this.humanBehavior.markClickPerformed();
               } else {
                  Vec3 velocity = mc.player.getDeltaMovement();
                  if (!(
                        Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z)
                           > FOOD_SWAP_MOVEMENT_THRESHOLD
                     )
                     || this.humanBehavior.hasTimeSinceClick(FOOD_SWAP_WAIT_MILLIS)) {
                     if (this.humanBehavior.isInteractionReady()) {
                        this.swapFoodToHotbar(foodSlot, 2);
                        this.humanBehavior.scheduleInteractionDelay();
                     }
                  }
               }
            } else {
               if (this.foodSwapStopwatch.hasElapsed(FOOD_SWAP_INTERVAL_MILLIS, true)) {
                  this.moveFoodToHotbarByClicks(foodSlot, 2);
               }
            }
         } else if (!MiningHumanBehaviorController.PACED_CLICKS_ENABLED || !this.humanBehavior.hasPerformedClick() || !this.humanBehavior.waitForClickCooldown()) {
            this.startEating(foodSlot);
         }
      }
   }

   private boolean isSelectedSaveItem(Item item) {
      for (MineBaritone.Ore ore : MineBaritone.Ore.values()) {
         if (this.selectedOres.isSelected(ore.settingLabel)) {
            for (Item oreItem : ore.items) {
               if (item == oreItem) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean isMineChunkLoaded() {
      BlockPos minePosition = new BlockPos(-59, 73, 34);
      return mc.level.hasChunkAt(minePosition);
   }

   private boolean isSelectedOreBlock(Block block) {
      for (MineBaritone.Ore ore : MineBaritone.Ore.values()) {
         if (this.selectedOres.isSelected(ore.settingLabel)) {
            for (Block oreBlock : ore.blocks) {
               if (oreBlock == block) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void updateEnterAnarchy() {
      if (this.earliestResetAnarchy == null) {
         this.tourIndex = 0;
         this.state = MineBaritone.State.TOUR_GO;
      } else {
         this.updateCurrentAnarchy();
         if (this.currentAnarchy.equals(this.earliestResetAnarchy)) {
            if (this.isMineChunkLoaded()) {
               this.scanStopwatch.reset();
               this.hubStopwatch.reset();
               this.state = MineBaritone.State.SCAN_AFTER_ENTER;
            }
         } else {
            if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.anarchySwitchStopwatch.hasElapsedRandomized(ENTRY_SWITCH_RANDOM_BASE_MILLIS, ENTRY_SWITCH_RANDOM_RANGE_MILLIS) : this.anarchySwitchStopwatch.hasElapsed(ENTRY_SWITCH_INTERVAL_MILLIS, true)) {
               if (++this.anarchySwitchAttempts >= 15) {
                  this.anarchySwitchAttempts = 0;
                  sg.ClientTraceLog.log(ENTRY_TRACE_CHANNEL, "на " + this.earliestResetAnarchy + " не попасть за 15 попыток — возвращаюсь к обходу");
                  this.earliestResetAnarchy = null;
                  this.tourIndex = 0;
                  this.state = MineBaritone.State.TOUR_GO;
                  return;
               }

               this.sendChatOrCommand("/an" + this.earliestResetAnarchy);
            }
         }
      }
   }

   private IBaritone getPlayerBaritone() {
      return mc.player == null ? null : BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
   }

   private Map<String, Long> getOwnerBlacklistResetTimes() {
      Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
      synchronized (this.blacklistResetTimesByOwner) {
         return this.blacklistResetTimesByOwner.computeIfAbsent(owner, resetTimesOwnerKey -> new HashMap<>());
      }
   }

   private boolean hasPickupAt(BlockPos block) {
      AABB bounds = new AABB(block).inflate(PICKUP_TARGET_SEARCH_RADIUS);

      for (ItemEntity itemEntity : mc.level.getEntitiesOfClass(ItemEntity.class, bounds)) {
         if (this.isSelectedPickupItem(itemEntity.getItem().getItem())) {
            return true;
         }
      }

      return false;
   }

   private void updateSaveReturn() {
      if (!this.returningFromSave) {
         if (mc.player.containerMenu instanceof ChestMenu) {
            mc.player.closeContainer();
         }

         if (mc.screen != null) {
            mc.setScreen(null);
         }

         int depositedItems = Math.max(0, this.resourcesBeforeDeposit - this.countResourceItems());
         String returnAnarchy = this.returnAnarchy;
         if (returnAnarchy == null || returnAnarchy.isEmpty()) {
            returnAnarchy = this.getTourAnarchyDigits(0);
         }

         this.setAllowBreakOverride(true);
         this.sendChatOrCommand("/an" + returnAnarchy);
         this.returningFromSave = true;
         this.returnAnarchyArrived = false;
         this.transitionOrigin = mc.player.blockPosition();
         this.transitionDimension = mc.level.dimension().location().toString();
         this.stableArrivalPosition = null;
         this.saveReturnStopwatch.reset();
      } else {
         BlockPos position = mc.player.blockPosition();
         String dimension = mc.level.dimension().location().toString();
         if (!this.returnAnarchyArrived) {
            boolean arrived = !dimension.equals(this.transitionDimension)
               || this.transitionOrigin != null && Math.sqrt(this.transitionOrigin.distSqr(position)) > RETURN_ARRIVAL_DISTANCE_THRESHOLD;
            if (arrived) {
               this.returnAnarchyArrived = true;
               this.stableArrivalPosition = position;
               this.saveReturnStopwatch.reset();
            } else if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveReturnStopwatch.hasElapsedRandomized(RETURN_SWITCH_RANDOM_BASE_MILLIS, RETURN_SWITCH_RANDOM_RANGE_MILLIS) : this.saveReturnStopwatch.hasElapsed(RETURN_SWITCH_INTERVAL_MILLIS, true)) {
               String anarchy = this.returnAnarchy.isEmpty() ? this.getTourAnarchyDigits(0) : this.returnAnarchy;
               this.sendChatOrCommand("/an" + anarchy);
            }
         } else {
            if (this.stableArrivalPosition == null || Math.sqrt(this.stableArrivalPosition.distSqr(position)) > RETURN_STABLE_DISTANCE_THRESHOLD) {
               this.stableArrivalPosition = position;
               this.saveReturnStopwatch.reset();
               return;
            }

            if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.canPerformIdleBehavior()) {
               this.humanBehavior.updateIdleLook(null, false);
            }

            if ((MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveReturnStopwatch.hasElapsedCached(() -> this.humanBehavior.sampleTriangularDelay(RETURN_HUMAN_SETTLE_MIN_MILLIS, RETURN_HUMAN_SETTLE_MAX_MILLIS)) : this.saveReturnStopwatch.hasElapsedAtLeast(RETURN_SETTLE_MILLIS)) && this.currentAnarchy.equals(this.returnAnarchy)) {
               this.resumeAfterResourceSave();
            } else if (this.saveReturnStopwatch.hasElapsedAtLeast(RETURN_SETTLE_TIMEOUT_MILLIS)) {
               this.resumeAfterResourceSave();
            }
         }
      }
   }

   private boolean isInHub() {
      return mc.level != null && BossHealthOverlay.isHub && mc.level.dimension() == Level.OVERWORLD;
   }

   private void updateResetTimes() {
      if (!this.currentAnarchy.isEmpty()) {
         Long countdownMillis = this.readResetCountdownMillis();
         if (countdownMillis != null) {
            this.resetTimesByAnarchy.put(this.currentAnarchy, System.currentTimeMillis() + countdownMillis);
         }

         if (this.armorStandCountStopwatch.hasElapsed(ARMOR_STAND_COUNT_INTERVAL_MILLIS, true) && !this.isInHub()) {
            int unusedArmorStandCount = this.countCountdownArmorStands();
         }
      }
   }

   private void updateSaveAnarchyArrival() {
      BlockPos position = mc.player.blockPosition();
      String dimension = mc.level.dimension().location().toString();
      if (!this.saveAnarchyArrived) {
         boolean arrived = !dimension.equals(this.transitionDimension)
            || this.transitionOrigin != null && Math.sqrt(this.transitionOrigin.distSqr(position)) > SAVE_ARRIVAL_DISTANCE_THRESHOLD;
         if (arrived) {
            this.saveAnarchyArrived = true;
            this.stableArrivalPosition = position;
            this.saveAnarchyStopwatch.reset();
         } else if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveAnarchyStopwatch.hasElapsedRandomized(SAVE_SWITCH_RANDOM_BASE_MILLIS, SAVE_SWITCH_RANDOM_RANGE_MILLIS) : this.saveAnarchyStopwatch.hasElapsed(SAVE_SWITCH_INTERVAL_MILLIS, true)) {
            this.sendChatOrCommand("/an" + this.getSaveAnarchyDigits());
         }
      } else {
         if (this.stableArrivalPosition == null || Math.sqrt(this.stableArrivalPosition.distSqr(position)) > SAVE_STABLE_DISTANCE_THRESHOLD) {
            this.stableArrivalPosition = position;
            this.saveAnarchyStopwatch.reset();
            return;
         }

         if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED && this.canPerformIdleBehavior()) {
            this.humanBehavior.updateIdleLook(null, false);
         }

         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.saveAnarchyStopwatch.hasElapsedCached(() -> this.humanBehavior.sampleTriangularDelay(SAVE_HUMAN_SETTLE_MIN_MILLIS, SAVE_HUMAN_SETTLE_MAX_MILLIS)) : this.saveAnarchyStopwatch.hasElapsedAtLeast(SAVE_ARRIVAL_SETTLE_MILLIS)) {
            this.saveChest = null;
            this.chestOpenAttempts = 0;
            this.chestOpenStopwatch.reset();
            this.saveAnarchyStopwatch.reset();
            this.state = MineBaritone.State.SAVE_FIND_CHEST;
         }
      }
   }

   private void saveOwnerState(MineBaritone.AccountState state) {
      state.state = this.state;
      state.stairsWarpStopwatch = this.stairsWarpStopwatch;
      state.scanStopwatch = this.scanStopwatch;
      state.statusLogStopwatch = this.statusLogStopwatch;
      state.hubStopwatch = this.hubStopwatch;
      state.mineWarpStopwatch = this.mineWarpStopwatch;
      state.anarchySwitchStopwatch = this.anarchySwitchStopwatch;
      state.armorStandCountStopwatch = this.armorStandCountStopwatch;
      state.positionBeforeMineWarp = this.positionBeforeMineWarp;
      state.tourTargetAnarchy = this.tourTargetAnarchy;
      state.currentAnarchy = this.currentAnarchy;
      state.tourIndex = this.tourIndex;
      state.earliestResetAnarchy = this.earliestResetAnarchy;
      state.ore = this.ore;
      state.selectedOreAvailable = this.selectedOreAvailable;
      state.pathGoal = this.pathGoal;
      state.pickupTarget = this.pickupTarget;
      state.savingResources = this.savingResources;
      state.saveChest = this.saveChest;
      state.transitionDimension = this.transitionDimension;
      state.returnAnarchy = this.returnAnarchy;
      state.resourcesBeforeDeposit = this.resourcesBeforeDeposit;
      state.tourIndexBeforeSave = this.tourIndexBeforeSave;
      state.saveAnarchyStopwatch = this.saveAnarchyStopwatch;
      state.chestOpenStopwatch = this.chestOpenStopwatch;
      state.depositStopwatch = this.depositStopwatch;
      state.saveReturnStopwatch = this.saveReturnStopwatch;
      state.eating = this.eating;
      state.eatingHotbarSlot = this.eatingHotbarSlot;
      state.eatingStartedMillis = this.eatingStartedMillis;
      state.foodSwapStopwatch = this.foodSwapStopwatch;
      state.savedUnusedMillis = savedUnusedMillis;
      state.movementStopwatch = this.movementStopwatch;
      state.stalledPathCancelStopwatch = this.stalledPathCancelStopwatch;
      state.stuckWarpStopwatch = this.stuckWarpStopwatch;
      state.lastMovementPosition = this.lastMovementPosition;
      state.waitingForStuckWarp = this.waitingForStuckWarp;
      state.blockedOreStopwatch = this.blockedOreStopwatch;
      state.blockedOreScanStopwatch = this.blockedOreScanStopwatch;
      state.blockedOreTarget = this.blockedOreTarget;
      state.pickaxeUseStopwatch = this.pickaxeUseStopwatch;
      state.pickaxeUseDelayMillis = this.pickaxeUseDelayMillis;
      state.tourCooldown = this.tourCooldown;
      state.tourCooldownStopwatch = this.tourCooldownStopwatch;
      state.tourEmptyChecks = this.tourEmptyChecks;
      state.anarchySwitchAttempts = this.anarchySwitchAttempts;
      state.humanBehavior = this.humanBehavior;
      state.saveAnarchyArrived = this.saveAnarchyArrived;
      state.returningFromSave = this.returningFromSave;
      state.returnAnarchyArrived = this.returnAnarchyArrived;
      state.transitionOrigin = this.transitionOrigin;
      state.stableArrivalPosition = this.stableArrivalPosition;
      state.chestOpenAttempts = this.chestOpenAttempts;
   }

   public void rejectBulldozerPickaxe() {
      if (mc.player != null) {
         Inventory inventory = mc.player.getInventory();

         for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof PickaxeItem && this.isBulldozerPickaxe(stack)) {
               ClientChat.send(BULLDOZER_PICKAXE_MESSAGE);
               this.revokeCurrentOwner();
               this.setEnabled(false);
               return;
            }
         }
      }
   }

   private void updateInitialScan() {
      this.scanSelectedOres();
      if (this.selectedOreAvailable && this.ore != null) {
         if (this.performArrivalBehavior()) {
            return;
         }

         this.state = MineBaritone.State.MINING;
      } else {
         this.tourIndex = 0;
         this.state = MineBaritone.State.TOUR_GO;
      }
   }

   private static Vec3 getArrivalLookPosition() {
      return new Vec3(ARRIVAL_LOOK_X, ARRIVAL_LOOK_Y, ARRIVAL_LOOK_Z);
   }

   private void cancelMiningAndPathing() {
      IBaritone baritone = this.getPlayerBaritone();
      mc.schedule(() -> {
         baritone.getPathingBehavior().cancelEverything();
         baritone.getMineProcess().cancel();
      });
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

   private void moveFoodToHotbarByClicks(int inventorySlot, int hotbarSlot) {
      if (inventorySlot >= 0 && hotbarSlot >= 0 && hotbarSlot <= 8) {
         int containerId = mc.player.inventoryMenu.containerId;
         int sourceSlot = inventorySlot;
         int targetSlot = 36 + hotbarSlot;
         mc.gameMode.handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
         mc.gameMode.handleInventoryMouseClick(containerId, targetSlot, 0, ClickType.PICKUP, mc.player);
         mc.gameMode.handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
         this.foodSwapStopwatch.reset();
      }
   }

   public static void bindCurrentOwnerState() {
      if (Minecraft.getInstance().isSameThread()) {
         MineBaritone module = INSTANCE.get();
         if (module != null) {
            Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (owner != currentOwner) {
               if (currentOwner != null) {
                  module.saveOwnerState(statesByOwner.computeIfAbsent(currentOwner, previousOwnerKey -> new MineBaritone.AccountState()));
               }

               module.restoreOwnerState(statesByOwner.computeIfAbsent(owner, nextOwnerKey -> new MineBaritone.AccountState()));
               currentOwner = owner;
            }
         }
      }
   }

   private String formatResetSummary() {
      StringBuilder summary = new StringBuilder();
      long nowMillis = System.currentTimeMillis();

      for (int tourIndex = 0; tourIndex < 3; tourIndex++) {
         String anarchy = this.getTourAnarchyDigits(tourIndex);
         if (anarchy != null && !anarchy.isEmpty()) {
            Long resetMillis = this.resetTimesByAnarchy.get(anarchy);
            summary.append(anarchy)
               .append(RESET_SUMMARY_EQUALS)
               .append(resetMillis == null ? RESET_SUMMARY_UNKNOWN : (resetMillis - nowMillis) / RESET_SUMMARY_SECONDS_DIVISOR + "с")
               .append(RESET_SUMMARY_SEPARATOR);
         }
      }

      return summary.toString();
   }

   private boolean startSaveIfNeeded() {
      if (this.shouldSaveResources()) {
         this.startResourceSave();
         return true;
      } else {
         return false;
      }
   }

   private String getConfiguredAnarchyCommand(int anarchyIndex) {
      try {
         String accountName = BotSessionManager.getInstance().getCurrentAccountName();
         sg.BotAccountConfig accountConfig = accountName == null
            ? null
            : sg.BotConfigStore.getInstance().find(accountName);
         if (accountConfig != null) {
            String configuredAnarchy = switch (anarchyIndex) {
               case 1 -> accountConfig.mineAnarchy1;
               case 2 -> accountConfig.mineAnarchy2;
               default -> accountConfig.mineAnarchy3;
            };
            if (configuredAnarchy != null && !sg.BotAccountConfig.digitsOnly(configuredAnarchy).isEmpty()) {
               return "/an" + sg.BotAccountConfig.digitsOnly(configuredAnarchy);
            }
         }
      } catch (Throwable ignoredAccountConfigFailure) {
      }
      return switch (anarchyIndex) {
         case 1 -> (String)this.firstAnarchy.getValue();
         case 2 -> (String)this.secondAnarchy.getValue();
         default -> (String)this.thirdAnarchy.getValue();
      };
   }

   private boolean hasFoodComponent(Item item) {
      return new ItemStack(item).has(DataComponents.FOOD);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      bindCurrentOwnerState();
      if (mc.level != null && mc.player != null) {
         if (sg.FunTimeModuleGuard.check(this, GUARD_CONTEXT)) {
            this.humanBehavior.bindBehaviorContext(this.state);
            this.setAllowBreakOverride(!this.shouldPreventBreaking());
            Object owner = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (owner != null) {
               if (this.isBoundedMiningState()) {
                  ownersRestrictingMineBounds.add(owner);
               } else {
                  ownersRestrictingMineBounds.remove(owner);
               }
            }

            if (mc.level.getBlockState(mc.player.blockPosition().below()).getBlock() == Blocks.SPRUCE_STAIRS) {
               if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? this.stairsWarpStopwatch.hasElapsedRandomized(STAIRS_WARP_RANDOM_BASE_MILLIS, STAIRS_WARP_RANDOM_RANGE_MILLIS) : this.stairsWarpStopwatch.hasElapsed(STAIRS_WARP_INTERVAL_MILLIS, true)) {
                  this.sendChatOrCommand(STAIRS_WARP_COMMAND);
               }
            } else {
               this.stairsWarpStopwatch.reset();
            }

            if (!this.updateStuckRecovery()) {
               if (!this.eating) {
                  this.breakHeadObstruction();
               }

               this.updateCurrentAnarchy();
               this.updateBlockedOreBlacklist();
               this.updateResetTimes();
               boolean scanElapsed = this.scanStopwatch.hasElapsed(SCAN_INTERVAL_MILLIS, true);
               if (this.savingResources) {
                  this.updateResourceSave();
               } else if (!this.isInHub() && this.isSaveAnarchy() && this.isAnarchyMiningState()) {
                  IBaritone baritone = this.getPlayerBaritone();
                  if (baritone != null) {
                     mc.schedule(() -> {
                        baritone.getPathingBehavior().cancelEverything();
                        baritone.getMineProcess().cancel();
                     });
                  }

                  this.pathGoal = null;
                  this.state = MineBaritone.State.GO_HUB;
               } else {
                  if (this.autoEat.getValue()) {
                     this.updateAutoEat();
                     if (this.eating || this.humanBehavior.hasPerformedClick()) {
                        return;
                     }
                  }

                  this.updatePickaxeUse();
                  if (this.isBoundedMiningState() && !this.isInsideMineBounds()) {
                     if (this.getPlayerBaritone().getMineProcess().isActive()) {
                        this.getPlayerBaritone().getMineProcess().cancel();
                        this.pathGoal = null;
                     }

                     this.returnToMineBounds();
                  } else if (MiningHumanBehaviorController.BREATHER_ENABLED && this.state == MineBaritone.State.MINING && this.humanBehavior.updateBreather(this.canTakeMiningBreak())) {
                     if (this.humanBehavior.consumeBreatherStarted()) {
                        this.cancelMiningAndPathing();
                        this.getPlayerBaritone().getInputOverrideHandler().clearAllKeys();
                        this.blockedOreStopwatch.reset();
                        sg.ClientTraceLog.log(BREAK_TRACE_CHANNEL, "передышка " + this.humanBehavior.getRemainingBreatherMillis() + " мс" + (this.humanBehavior.hasFixedBreatherTarget() ? LOOKING_AROUND_SUFFIX : ""));
                     }
                  } else {
                     if (MiningHumanBehaviorController.IDLE_LOOK_ENABLED) {
                        this.updateIdleLooking();
                     }

                     switch (this.state) {
                        case TOUR_GO:
                           this.updateAnarchyTour();
                           break;
                        case TOUR_CHECK:
                           this.updateTourCheck();
                           break;
                        case MINING:
                           this.updateMining();
                           break;
                        case PICKUP:
                           this.updatePickup();
                           break;
                        case GO_HUB:
                           this.updateGoHub();
                           break;
                        case HUB_WAIT:
                           this.updateWaitForReset();
                           break;
                        case ENTER_ANARCHY:
                           this.updateEnterAnarchy();
                           break;
                        case SCAN_AFTER_ENTER:
                           this.updatePostEntryScan();
                           break;
                        case WARP_WAIT:
                           this.updateMineWarp();
                           break;
                        case SCAN_ON_START:
                           this.updateInitialScan();
                           break;
                        case SAVE_WAIT_ANARCHY:
                        case SAVE_FIND_CHEST:
                        case SAVE_DEPOSIT:
                        case SAVE_RETURN:
                           this.updateResourceSave();
                     }

                     if (this.statusLogStopwatch.hasElapsed(STATUS_TRACE_INTERVAL_MILLIS, true)) {
                        Long targetResetMillis = this.earliestResetAnarchy == null ? null : this.resetTimesByAnarchy.get(this.earliestResetAnarchy);
                        sg.ClientTraceLog.log(
                           STATUS_TRACE_CHANNEL,
                           this.state
                              + ": "
                              + (int)mc.player.getX()
                              + " "
                              + (int)mc.player.getY()
                              + " "
                              + (int)mc.player.getZ()
                              + ", анка "
                              + (this.currentAnarchy.isEmpty() ? UNKNOWN_ANARCHY_LABEL : this.currentAnarchy)
                              + ", в кубе "
                              + this.isInsideMineBounds()
                              + ", обход "
                              + this.tourIndex
                              + ", цель "
                              + (this.earliestResetAnarchy == null ? NO_TARGET_ANARCHY_LABEL : this.earliestResetAnarchy)
                              + (targetResetMillis == null ? "" : " (через " + (targetResetMillis - System.currentTimeMillis()) / STATUS_SECONDS_DIVISOR + "с)")
                              + ", копаю "
                              + (this.ore == null ? NO_ORE_LABEL : this.ore.settingLabel)
                              + ", подбор "
                              + (this.pickupTarget == null ? NO_PICKUP_LABEL : this.pickupTarget.toShortString())
                              + ", сейв "
                              + this.savingResources
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private boolean canPerformIdleBehavior() {
      if (mc.player == null || this.eating || mc.player.isUsingItem()) {
         return false;
      }

      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         return false;
      }

      IBaritone baritone = this.getPlayerBaritone();
      return baritone == null
         ? false
         : !baritone.getPathingBehavior().isPathing()
            && !baritone.getMineProcess().isActive()
            && !baritone.getCustomGoalProcess().isActive();
   }

   private boolean isAnarchyMiningState() {
      return this.state == MineBaritone.State.SCAN_ON_START
         || this.state == MineBaritone.State.TOUR_GO
         || this.state == MineBaritone.State.TOUR_CHECK
         || this.state == MineBaritone.State.MINING
         || this.state == MineBaritone.State.PICKUP
         || this.state == MineBaritone.State.SCAN_AFTER_ENTER;
   }

   private boolean shouldPreventBreaking() {
      return switch (this.state) {
         case SAVE_WAIT_ANARCHY, SAVE_FIND_CHEST, SAVE_DEPOSIT -> true;
         case SAVE_RETURN -> false;
         default -> this.isSaveAnarchy();
      };
   }

   private void updateIdleLooking() {
      boolean transitionState = this.state == MineBaritone.State.TOUR_CHECK
         || this.state == MineBaritone.State.SCAN_AFTER_ENTER
         || this.state == MineBaritone.State.HUB_WAIT
         || this.state == MineBaritone.State.GO_HUB
         || this.state == MineBaritone.State.ENTER_ANARCHY
         || this.state == MineBaritone.State.WARP_WAIT;
      if (transitionState && this.canPerformIdleBehavior()) {
         boolean inHub = this.isInHub();
         this.humanBehavior.updateIdleLook(inHub ? null : getArrivalLookPosition(), inHub);
      }
   }

   private static final class AccountState {
      MineBaritone.State state = MineBaritone.State.TOUR_GO;
      Stopwatch stairsWarpStopwatch = new Stopwatch();
      Stopwatch scanStopwatch = new Stopwatch();
      Stopwatch statusLogStopwatch = new Stopwatch();
      Stopwatch hubStopwatch = new Stopwatch();
      Stopwatch mineWarpStopwatch = new Stopwatch();
      Stopwatch anarchySwitchStopwatch = new Stopwatch();
      Stopwatch armorStandCountStopwatch = new Stopwatch();
      BlockPos positionBeforeMineWarp = null;
      String tourTargetAnarchy = null;
      String currentAnarchy = "";
      int tourIndex = 0;
      String earliestResetAnarchy = null;
      MineBaritone.Ore ore = null;
      boolean selectedOreAvailable = false;
      BlockPos pathGoal = null;
      BlockPos pickupTarget = null;
      boolean savingResources = false;
      boolean saveAnarchyArrived = false;
      boolean returningFromSave = false;
      boolean returnAnarchyArrived = false;
      BlockPos saveChest = null;
      BlockPos transitionOrigin = null;
      BlockPos stableArrivalPosition = null;
      String transitionDimension = "";
      String returnAnarchy = "";
      int resourcesBeforeDeposit = 0;
      int chestOpenAttempts = 0;
      int tourIndexBeforeSave = 0;
      Stopwatch saveAnarchyStopwatch = new Stopwatch();
      Stopwatch chestOpenStopwatch = new Stopwatch();
      Stopwatch depositStopwatch = new Stopwatch();
      Stopwatch saveReturnStopwatch = new Stopwatch();
      boolean eating = false;
      int eatingHotbarSlot = -1;
      long eatingStartedMillis = 0L;
      Stopwatch foodSwapStopwatch = new Stopwatch();
      long savedUnusedMillis = 0L;
      Stopwatch movementStopwatch = new Stopwatch();
      Stopwatch stalledPathCancelStopwatch = new Stopwatch();
      Stopwatch stuckWarpStopwatch = new Stopwatch();
      BlockPos lastMovementPosition = null;
      boolean waitingForStuckWarp = false;
      Stopwatch blockedOreStopwatch = new Stopwatch();
      Stopwatch blockedOreScanStopwatch = new Stopwatch();
      BlockPos blockedOreTarget = null;
      Stopwatch pickaxeUseStopwatch = new Stopwatch();
      long pickaxeUseDelayMillis;
      boolean tourCooldown = false;
      Stopwatch tourCooldownStopwatch = new Stopwatch();
      int tourEmptyChecks = 0;
      int anarchySwitchAttempts = 0;
      MiningHumanBehaviorController humanBehavior = new MiningHumanBehaviorController();
   }

   enum Ore {
      DEBRIS("Обломки", new Block[]{Blocks.ANCIENT_DEBRIS}, new Item[]{Items.ANCIENT_DEBRIS}),
      DIAMOND(
         "Алмазы", new Block[]{Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE}, new Item[]{Items.DIAMOND, Items.DIAMOND_ORE, Items.DEEPSLATE_DIAMOND_ORE}
      ),
      GOLD(
         "Золото",
         new Block[]{Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE},
         new Item[]{Items.RAW_GOLD, Items.GOLD_ORE, Items.GOLD_INGOT, Items.DEEPSLATE_GOLD_ORE}
      ),
      LAPIS("Лазурит", new Block[]{Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE}, new Item[]{Items.LAPIS_LAZULI, Items.LAPIS_ORE, Items.DEEPSLATE_LAPIS_ORE}),
      REDSTONE(
         "Редстоун",
         new Block[]{Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE},
         new Item[]{Items.REDSTONE, Items.REDSTONE_ORE, Items.DEEPSLATE_REDSTONE_ORE}
      ),
      IRON("Железо", new Block[]{Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE}, new Item[]{Items.RAW_IRON, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE});

      final String settingLabel;
      final Block[] blocks;
      final Item[] items;

      Ore(String settingLabel, Block[] blocks, Item[] items) {
         this.settingLabel = settingLabel;
         this.blocks = blocks;
         this.items = items;
      }
   }

   enum State {
      TOUR_GO,
      TOUR_CHECK,
      MINING,
      PICKUP,
      GO_HUB,
      HUB_WAIT,
      ENTER_ANARCHY,
      SCAN_AFTER_ENTER,
      WARP_WAIT,
      SCAN_ON_START,
      SAVE_WAIT_ANARCHY,
      SAVE_FIND_CHEST,
      SAVE_DEPOSIT,
      SAVE_RETURN;
   }
}
