package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.pathing.goals.GoalRunAway;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.utils.input.Input;
import baritone.behavior.LookBehavior;
import baritone.behavior.PathingBehavior;
import baritone.pathing.path.PathExecutor;
import baritone.utils.pathing.Avoidance;
import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.config.LootSelectionConfig;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.screen.loot.LootGui;
import britva.client.setting.ActionSetting;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import britva.client.setting.TextSetting;
import britva.client.ui.notification.NotificationManager;
import britva.client.util.movement.MovementDirectionUtils;
import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.SmoothRotationHandler;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Objective;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import sg.LazyValue;
import sg.EventLootFlightRotation;
import sg.ClientTraceLog;
import sg.SessionBlockRaycast;
import sg.LootItemCatalog;
import sg.BotConfigStore;
import sg.NeuralRotationSmoother;
import sg.StorageTargetSearch;
import sg.BotAccountConfig;
import sg.BaritoneDefaults;
import sg.EventLootInventoryRules;
import sg.InventorySnapshotRecovery;
import sg.ShaderGuiDrawing;

public class AutoLooter extends Module {
   public static final sg.LazyValue<AutoLooter> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoLooter.class));
   private final ModeSetting serverMode;
   private final TextSetting farmAnarchySetting;
   private final TextSetting unusedAlternateFarmAnarchySetting;
   private final TextSetting saveAnarchySetting;
   private final BooleanSetting excludeTrashSetting;
   private final BooleanSetting showChestTimersSetting;
   public final ActionSetting openLootSelectionAction;
   private final SliderSetting maxChestsSetting;
   private final SliderSetting maxPotsSetting;
   private final SliderSetting maxBrushedSandSetting;
   private final BooleanSetting keepElytraSetting;
   private static final long 西р = 3000L;
   private static final long 西й = 3000L;
   private static final long 西в = 800L;
   private static final long 西Ф = 120L;
   private static final long 西ш = 450L;
   private static final double Ьг = 0.65;
   private static final double Ьл = 1.2;
   private static final double ЬХ = 3.0;
   private static final long 西ж = 20000L;
   private static final long 西I = 1500L;
   private static final long 西К = 12000L;
   private static final long 西4 = 2500L;
   private static final double ЬЦ = 4.0;
   private static final double Ьъ = 32.0;
   private static final long 西ц = 15000L;
   private static final long 西а = 4000L;
   private static final long 西о = 250L;
   private static final long 西е = 400L;
   private static final long 西и = 3000L;
   private static final long 西诶 = 40000L;
   private static final int рЬ = 17;
   private static final float н4 = 15.0F;
   private static final int рБ = 2;
   private static final long 西6 = 10000L;
   private static final int р2 = 3;
   private static final double Ья = 4.3;
   private static final double ЬЭ = 3.0;
   private static final double ЬД = 1.3;
   private static final long 西г = 2000L;
   private static final long 西л = 5000L;
   private static final long 西Х = 3000L;
   private static final double Ь弟 = 2.5;
   private static final int р西 = 6;
   private static final long 西Ц = 500L;
   private static final double Ьт = 10.0;
   private static final long 西ъ = 60000L;
   private static final int рЙ = 4;
   private static final long 西я = 60000L;
   private static final long 西Э = 300000L;
   private static final long 西Д = 10000L;
   private static final double Ь7 = 6.0;
   private static final double Ьщ = 10.0;
   private static final double ЬЖ = 4.0;
   private static final float нц = 12.0F;
   private static final float на = 12.0F;
   private static final double ЬЩ = 5.0;
   private static final double Ьl = 10.0;
   private static final int рн = 10;
   private static final Random random = new Random();
   private static final int рк = 5;
   private static final int рр = 256;
   private static final int рй = 16;
   private static final Pattern CHEST_TIMER_PATTERN = Pattern.compile(AutoLooter.CHEST_TIMER_REGEX);
   private static final double ЬВ = 12.0;
   private static final double Ь9 = 12.0;
   private static final double Ьх = 16.0;
   private static final long 西弟 = 2500L;
   private static final long 西т = 8000L;
   private static final long 西7 = 5000L;
   private static final long 西щ = 60L;
   private static final int рв = 3;
   private static final long 西Ж = 30L;
   private static final int рФ = 7;
   private static final double ЬЫ = 100.0;
   private static final double ЬУ = 10.0;
   private static final double Ь8 = 20.0;
   private static final double Ь5 = 12.0;
   private static final Vec3 END_CENTER = new Vec3(AutoLooter.END_CENTER_X, 0.0, AutoLooter.END_CENTER_Z);
   private static final int рш = 71;
   private static final int рж = 82;
   private static final long 西Щ = 70000L;
   private static final long 西l = 5000L;
   private static final long 西В = 6000L;
   private static final long 西9 = 2000L;
   private static final long 西х = 650L;
   private static final double Ь衣 = 15.0;
   private static final long 西Ы = 6000L;
   private static final long 西У = 8000L;
   private static final float но = 16.0F;
   private static final double ЬЪ = 5.0;
   private static final long 西8 = 4000L;
   private static final long 西5 = 240000L;
   private static final long 西衣 = 300000L;
   private static final long 西Ъ = 1200L;
   private static final long 西Ч = 2600L;
   private static final long 西п = 10000L;
   private static final double ЬЧ = 3.0;
   private static final long 西Р = 6000L;
   private static final double Ьп = 12.0;
   private static final double ЬР = -0.2;
   private static final long 西М = 1500L;
   private static final long 西б = 30000L;
   private static final Map<Object, AutoLooter.State> statesBySession = new WeakHashMap<>();
   private static Object activeSessionKey;
   private AutoLooter.State state;
   private static final long 西Г = 1200000L;
   private static final Map<Object, Queue<String>> chatQueuesBySession = new ConcurrentHashMap<>();
   private static final int рI = 64;
   private final Matrix4f renderProjectionMatrix;
   private Vec3 renderCameraPosition;
   private boolean renderProjectionCaptured;
   private final AutoLooterPolicy.Cells cells;
   private static final double ЬМ = 20.0;
   private static final long 西Е = 3L;
   private static final long 西ю = 5000L;
   private static final double Ьб = 10.0;
   private static final int рК = 10;
   private static final int р4 = 2;
   private static final int рц = 3;
   private static final Map<AutoLooter.ClaimKey, AutoLooter.Claim> sharedChestClaims = new ConcurrentHashMap<>();
   private static final int ра = 64;
   private static final String MODULE_NAME = "AutoLooter";
   private static final String MODULE_DESCRIPTION = "Заправляет бота бафами для фарма";
   private static final String SERVER_SETTING_LABEL = "Режим";
   private static final String DEFAULT_SERVER_NAME = "Warden";
   private static final String FIRST_SERVER_OPTION = "Warden";
   private static final String SECOND_SERVER_OPTION = "End";
   private static final String FARM_ANARCHY_SETTING_LABEL = "Анка фарма";
   private static final String DEFAULT_FARM_ANARCHY = "/an1";
   private static final String UNUSED_ANARCHY_SETTING_LABEL = "Анка фарма 2";
   private static final String SAVE_ANARCHY_SETTING_LABEL = "Анка сейва";
   private static final String DEFAULT_SAVE_ANARCHY = "/an215";
   private static final String EXCLUDE_TRASH_SETTING_LABEL = "Не лутать мусор";
   private static final String SHOW_CHEST_TIMERS_SETTING_LABEL = "Показывать время";
   private static final String LOOT_SELECTION_ACTION_LABEL = "Что лутать";
   private static final String LOOT_SELECTION_ACTION_DESCRIPTION = "Открыть";
   private static final String LOOT_SELECTION_ACTION_ICON = "i";
   private static final String MAX_CHESTS_SETTING_LABEL = "Сундуков лутать";
   private static final float MAX_CHESTS_SETTING_UPPER_LIMIT = 3.0F;
   private static final String MAX_POTS_SETTING_LABEL = "Ваз ломать";
   private static final float MAX_POTS_SETTING_DEFAULT = 3.0F;
   private static final float MAX_POTS_SETTING_UPPER_LIMIT = 3.0F;
   private static final String MAX_BRUSHED_SAND_SETTING_LABEL = "Песка добывать";
   private static final float MAX_BRUSHED_SAND_SETTING_DEFAULT = 3.0F;
   private static final float MAX_BRUSHED_SAND_SETTING_UPPER_LIMIT = 3.0F;
   private static final String KEEP_ELYTRA_SETTING_LABEL = "Запись дебага";
   private static final String LOOTER_SEARCH_ALIAS = "лутер";
   private static final String LOOT_SEARCH_ALIAS = "фарм";
   private static final String CHESTS_SEARCH_ALIAS = "бафы";
   private static final String POTS_SEARCH_ALIAS = "looter";
   private static final String SAND_SEARCH_ALIAS = "варден";
   private static final String AUTOLOOT_SEARCH_ALIAS = "warden";
   private static final String ENABLE_INVALID_ANARCHY_MESSAGE = "§c[Лутер] Укажи анку фарма и анку сейва в настройках";
   private static final String DISABLED_MESSAGE = "выключен";
   private static final double RESTORED_MOB_AVOIDANCE_COEFFICIENT = 1.5;
   private static final double RESTORED_JUMP_PENALTY = 2.0;
   private static final double RESTORED_PATH_COST_HEURISTIC = 3.563;
   private static final String OWNER_REVOKED_MESSAGE = "владение снято — этот аккаунт больше не мой";
   private static final String INVALID_ANARCHY_CONFIGURATION_MESSAGE = "§c[Лутер] Укажи анку фарма и анку сейва в настройках";
   private static final long RESET_PHASE_TRACE_SENTINEL = -1L;
   private static final long RESET_DEBUG_PULSE_SENTINEL = -1L;
   private static final String ACCOUNT_WARDEN_MODE_VALUE = "Warden";
   private static final String ACCOUNT_END_MODE_VALUE = "End";
   private static final String BOT_MODE_CONFIGURATION_SOURCE_LABEL = "ClickGui этого аккаунта — в меню ботов режим не выбирали";
   private static final String MODE_CONFIGURATION_TRACE_KEY = "режим-источник";
   private static final String END_MODE_VALUE = "End";
   private static final String END_BIOME_PATH = "the_end";
   private static final String END_BIOME_PREFIX = "end_";
   private static final String END_ISLAND_BIOME_PATH = "small_end_islands";
   private static final long END_MIN_EFFECT_SECONDS_BEFORE_RESTOCK = 30L;
   private static final long OTHER_MIN_EFFECT_SECONDS_BEFORE_RESTOCK = 60L;
   private static final String NO_ALTERNATE_FARM_TRACE_KEY = "ротация";
   private static final String NO_ALTERNATE_FARM_MESSAGE = "ротация ферм выключена: вторая анка не указана";
   private static final long FARM_ROTATION_MILLIS_PER_MINUTE = 60000L;
   private static final long FARM_ROTATION_INTERVAL_MILLIS = 1200000L;
   private static final String ANARCHY_TEXT_NON_DIGIT_PATTERN = "\\D+";
   private static final String CHAT_FARM_FAILURE_TITLE = "Вызов на проверку читов";
   private static final String CHAT_FARM_FAILURE_DESCRIPTION = "Лутер на этом аккаунте выключен. Отвечать модератору — тебе.";
   private static final String CHAT_FARM_FAILURE_CAUSE = "вызвали на проверку читов";
   private static final String CHAT_STORAGE_FAILURE_TITLE = "Аккаунт забанен";
   private static final String CHAT_STORAGE_FAILURE_DESCRIPTION = "Лутер на этом аккаунте выключен и на анку больше не заходит.";
   private static final String CHAT_STORAGE_FAILURE_CAUSE = "аккаунт забанен";
   private static final String CHAT_SERVER_THROTTLE_FRAGMENT = "слишком быстро";
   private static final long MAX_SERVER_THROTTLE_BACKOFF_MILLIS = 12000L;
   private static final long BASE_SERVER_THROTTLE_BACKOFF_MILLIS = 1500L;
   private static final String CHAT_DEATH_LINE_PREFIX = "[✞]";
   private static final String CHAT_SELF_DEATH_FRAGMENT = "Вы погибли";
   private static final String CHAT_NAMED_DEATH_FRAGMENT = "Помянем";
   private static final long KILLER_AVOIDANCE_DURATION_MILLIS = 1200000L;
   private static final float CHEST_TIMER_FONT_SIZE = 13.0F;
   private static final long CHEST_TIMER_KNOWN_MIN_REMAINING_MILLIS = -60000L;
   private static final long NO_READY_OBSERVATION_AGE_MILLIS = Long.MAX_VALUE;
   private static final long CHEST_READY_OBSERVATION_VISIBLE_MILLIS = 600000L;
   private static final double CHEST_TIMER_CENTER_X_OFFSET = 0.5;
   private static final double CHEST_TIMER_HEIGHT_OFFSET = 1.4;
   private static final double CHEST_TIMER_CENTER_Z_OFFSET = 0.5;
   private static final float CHEST_TIMER_MIN_CLIP_W = 0.05F;
   private static final float CHEST_TIMER_MIN_SCREEN_X = -40.0F;
   private static final float CHEST_TIMER_MIN_SCREEN_Y = -20.0F;
   private static final float CHEST_TIMER_RIGHT_OVERSCAN = 40.0F;
   private static final float CHEST_TIMER_BOTTOM_OVERSCAN = 20.0F;
   private static final long CHEST_READY_LABEL_FRESH_MILLIS = 60000L;
   private static final String CHEST_READY_CONFIRMED_LABEL = "готов";
   private static final String CHEST_READY_UNCONFIRMED_LABEL = "готов?";
   private static final String CHEST_TIMER_EXPIRED_LABEL = "готов";
   private static final long CHEST_TIMER_ROUND_UP_MILLIS = 999L;
   private static final long CHEST_TIMER_MILLIS_PER_SECOND = 1000L;
   private static final String CHEST_TIMER_LABEL_FORMAT = "%02d:%02d";
   private static final long CHEST_TIMER_SECONDS_PER_MINUTE = 60L;
   private static final long CHEST_TIMER_SECONDS_MODULUS = 60L;
   private static final long CHEST_TIMER_URGENT_SECONDS = 30L;
   private static final float CHEST_TIMER_PANEL_PADDING = 4.0F;
   private static final float CHEST_TIMER_PANEL_RADIUS = 3.0F;
   private static final String NON_OWNER_TICK_TRACE_KEY = "владение";
   private static final String NON_OWNER_CLEAR_TRACE_KEY = "владение";
   private static final String HUB_RECOVERY_SAVE_LABEL = "сейв";
   private static final String HUB_RECOVERY_FARM_LABEL = "фарм";
   private static final String NULL_PHASE_LABEL = "старт";
   private static final double DRINK_ORDER_RANDOM_THRESHOLD = 0.25;
   private static final String CARRYING_LOOT_CLEAR_TRACE_KEY = "варден-смело";
   private static final double FOREIGN_WINDOW_CLOSE_INTERVAL_MILLIS = 2000.0;
   private static final String FOREIGN_WINDOW_CLOSED_MESSAGE = "в Энде открылось чужое окно — закрываю";
   private static final String INTERRUPTED_BRUSHING_MESSAGE = "шуршание кончилось вместе со стадией — отпускаю ПКМ";
   private static final long AIM_TARGET_EXPIRY_MILLIS = 100L;
   private static final String IMMEDIATE_ESCAPE_CAUSE_LABEL = "бьют";
   private static final String DELAYED_ESCAPE_CAUSE_LABEL = "хп мало";
   private static final String FARM_RETURN_CAUSE_LABEL = "злой варден гонится";
   private static final String FARM_JOIN_TRACE_LABEL = "фарма";
   private static final String SAVE_JOIN_TRACE_LABEL = "сейва";
   private static final String BACK_JOIN_TRACE_LABEL = "фарма";
   private static final String END_POTS_STARTED_MESSAGE = "медь: тур не нужен — возвращаюсь к вазам";
   private static final double RESPAWN_RETRY_INTERVAL_MILLIS = 1000.0;
   private static final String RESPAWN_SENT_MESSAGE = "умер — жму возрождение";
   private static final String RESPAWN_RESTOCK_MESSAGE = "после смерти иду на сейв: скорость, невидимость и морковь";
   private static final long HUB_JOIN_MAX_RETRY_MILLIS = 12000L;
   private static final long HUB_JOIN_BASE_RETRY_MILLIS = 1100L;
   private static final long HUB_JOIN_RETRY_STEP_MILLIS = 2000L;
   private static final long HUB_JOIN_TRACE_MAX_RETRY_MILLIS = 12000L;
   private static final long HUB_JOIN_TRACE_BASE_RETRY_MILLIS = 1100L;
   private static final long HUB_JOIN_TRACE_RETRY_STEP_MILLIS = 2000L;
   private static final long HUB_JOIN_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String JOIN_FARM_SERVER_NAME = "Warden";
   private static final double LONG_JOIN_RESUME_DELAY_CHANCE = 0.3;
   private static final long LONG_JOIN_RESUME_DELAY_MIN_MILLIS = 450L;
   private static final long LONG_JOIN_RESUME_DELAY_MAX_MILLIS = 1100L;
   private static final long SHORT_JOIN_RESUME_DELAY_MIN_MILLIS = 120L;
   private static final long SHORT_JOIN_RESUME_DELAY_MAX_MILLIS = 450L;
   private static final long TRASH_BEFORE_SAVE_POST_DROP_MIN_MILLIS = 60L;
   private static final long TRASH_BEFORE_SAVE_POST_DROP_MAX_MILLIS = 160L;
   private static final double TRASH_BEFORE_SAVE_ANGRY_WARDEN_RADIUS = 16.0;
   private static final String TRASH_BEFORE_SAVE_ABORTED_MESSAGE = "мусор не выкидываю — рядом опасно, ухожу как есть";
   private static final String TRASH_BEFORE_SAVE_STARTED_MESSAGE = "перед уходом на сейв — встаю выкинуть мусор";
   private static final long TRASH_BEFORE_SAVE_STOP_TIMEOUT_MILLIS = 2000L;
   private static final String TRASH_BEFORE_SAVE_MOVING_MESSAGE = "не могу встать — ухожу с мусором";
   private static final long TRASH_BEFORE_SAVE_STATIONARY_MILLIS = 350L;
   private static final double FARM_SPOT_FAR_DISTANCE_SQUARED = 25600.0;
   private static final String SCOREBOARD_ANARCHY_TITLE_MARKER = "Анархия-";
   private static final String SCOREBOARD_ANARCHY_TITLE_SEPARATOR = "Анархия-";
   private static final String SCOREBOARD_ANARCHY_NON_DIGIT_PATTERN = "\\D";
   private static final long MIN_JOIN_COMMAND_INTERVAL_MILLIS = 3000L;
   private static final double UNCHANGED_WORLD_JOIN_RETRY_MILLIS = 20000.0;
   private static final String HUB_SCOREBOARD_LABEL = "не видно";
   private static final long LOADED_WORLD_MAX_READY_WAIT_MILLIS = 3000L;
   private static final long UNLOADED_WORLD_MAX_READY_WAIT_MILLIS = 20000L;
   private static final String WORLD_READY_TRACE_EXPECTED_VALUE = "да";
   private static final String WORLD_READY_TRACE_EXPECTED_KEY = "мир-готов";
   private static final String WORLD_READY_TRACE_WRITE_KEY = "мир-готов";
   private static final String WORLD_READY_TRACE_WRITE_VALUE = "да";
   private static final String WORLD_READY_CONFIRMED_LABEL = "по сигналам";
   private static final String WORLD_READY_TIMEOUT_LABEL = "по потолку";
   private static final long EMPTY_TARGET_WORLD_SETTLE_MILLIS = 800L;
   private static final String TRACKED_COMMAND_TRACE_CHANNEL = "команда";
   private static final double SUPPLY_READINESS_RECHECK_MILLIS = 400.0;
   private static final String SUPPLY_READINESS_TRACE_KEY = "проверка";
   private static final String EMPTY_SUPPLY_WAIT_TRACE_KEY = "бочка-пауза";
   private static final long EMPTY_SUPPLY_WAIT_MILLIS_PER_SECOND = 1000L;
   private static final String LOW_FOOD_RESTOCK_MESSAGE_SUFFIX = " (заодно доберу морковь)";
   private static final long HOME_RETRY_SINCE_JOIN_MILLIS = 3000L;
   private static final long HOME_RETRY_INTERVAL_MILLIS = 10000L;
   private static final String HOME_RETURN_COMMAND = "home";
   private static final String SUPPLIES_READY_DRINK_MESSAGE = "припасы в карманах — пью на месте";
   private static final String SUPPLY_READY_TOUR_SERVER_NAME = "Warden";
   private static final String SUPPLY_READY_TOUR_MESSAGE = "заправлен — иду собирать таймеры сундуков";
   private static final String SUPPLY_READY_END_FARM_MESSAGE = "медная ферма: бью вазы и слежу за таймерами бочек";
   private static final String SUPPLY_READY_WRONG_DIMENSION_TRACE_KEY = "бафы";
   private static final String SUPPLY_READY_WRONG_DIMENSION_MESSAGE = "бафы и еда на месте, слежу (фарма для этого режима ещё нет)";
   private static final String DRINK_WHILE_HOME_PENDING_MESSAGE = "пью бафы, пока греется /home";
   private static final double END_PORTAL_CHECK_INTERVAL_MILLIS = 400.0;
   private static final long END_MISSING_PORTAL_HOME_GRACE_MILLIS = 3000L;
   private static final long END_MISSING_PORTAL_HOME_RETRY_MILLIS = 10000L;
   private static final String END_MISSING_PORTAL_HOME_EXHAUSTED_CAUSE = "после 3 /home портала в Энд над головой так и нет";
   private static final String END_MISSING_PORTAL_HOME_CAUSE = "home";
   private static final String END_PORTAL_CONFIRMED_TRACE_KEY = "портал-есть";
   private static final String END_PORTAL_CONFIRMED_MESSAGE = "портал в Энд над головой найден";
   private static final String END_PORTAL_SUPPLY_TRACE_KEY = "проверка";
   private static final String END_EMPTY_SUPPLY_WAIT_TRACE_KEY = "бочка-пауза";
   private static final long END_EMPTY_SUPPLY_WAIT_MILLIS_PER_SECOND = 1000L;
   private static final String END_PORTAL_JUMP_STARTED_MESSAGE = "комплект собран — пью невидимость и прыгаю в портал";
   private static final String ENTERED_END_MESSAGE = "телепортнуло в Энд";
   private static final String PORTAL_INVISIBILITY_WAIT_LABEL = "невид-прыжок";
   private static final String PORTAL_INVISIBILITY_WAIT_MESSAGE = "пью невидимость перед прыжком";
   private static final String PORTAL_MISSING_INVISIBILITY_MESSAGE = "невидимости нет ни в бафах, ни в карманах — назад к проверке";
   private static final String PORTAL_CLEAR_INVISIBILITY_WAIT_LABEL = "невид-прыжок";
   private static final String INSIDE_END_PORTAL_WAIT_LABEL = "портал";
   private static final String INSIDE_END_PORTAL_WAIT_MESSAGE = "стою в портале — жду телепорт";
   private static final String PORTAL_CLEAR_WAIT_LABEL = "портал";
   private static final double PORTAL_JUMP_INTERVAL_MILLIS = 1000.0;
   private static final String PORTAL_JUMP_MESSAGE = "прыжок под порталом";
   private static final long PORTAL_JUMP_TIMEOUT_MILLIS = 60000L;
   private static final String PORTAL_JUMP_TIMEOUT_MESSAGE = "минута прыжков без телепорта — проверяю место заново";
   private static final double END_SURFACE_MIN_HEIGHT = 71.0;
   private static final double END_FARM_LEVEL_MAX_HEIGHT = 71.0;
   private static final String END_ALREADY_AT_FARM_LEVEL_MESSAGE = "уже ниже 71 по высоте — перехожу к вазам";
   private static final double END_CENTER_DIVE_RADIUS = 10.0;
   private static final String END_CENTER_REACHED_MESSAGE = "десять блоков до центра — пью скорость и ныряю в дыру";
   private static final long END_CENTER_REPATH_INTERVAL_MILLIS = 4000L;
   private static final double END_DIVE_FALLING_VELOCITY_THRESHOLD = -0.2;
   private static final String END_DIVE_STARTED_MESSAGE = "падаю в дыру — внизу ищу вазы";
   private static final String END_DIVE_SPEED_WAIT_LABEL = "скор-нырок";
   private static final String END_DIVE_SPEED_WAIT_MESSAGE = "пью скорость перед нырком";
   private static final String END_DIVE_CLEAR_SPEED_LABEL = "скор-нырок";
   private static final String END_DIVE_WALL_WAIT_LABEL = "нырок-стена";
   private static final String END_DIVE_WALL_WAIT_MESSAGE = "на пути к дыре стена выше шага — упираюсь, жду сторожа фазы";
   private static final String END_DIVE_WALK_MESSAGE = "иду в дыру пешком";
   private static final double UNEXPECTED_END_SURFACE_HEIGHT = 71.0;
   private static final double END_DIVE_MIN_FORWARD_TARGET_DISTANCE_SQUARED = 1.0E-4;
   private static final double END_DIVE_UNUSED_PROBE_DISTANCE = 0.6;
   private static final double END_DIVE_FORWARD_PROBE_X_DISTANCE = 0.6;
   private static final double END_DIVE_FORWARD_PROBE_HEIGHT = 0.2;
   private static final double END_DIVE_FORWARD_PROBE_Z_DISTANCE = 0.6;
   private static final String END_DIVE_JUMP_OBSTACLE_TRACE_KEY = "ступенька";
   private static final String END_DIVE_JUMP_OBSTACLE_MESSAGE = "впереди ступенька — перепрыгиваю";
   private static final String COPPER_READY_BARREL_TIMER_SUFFIX = " (дозрела при нас)";
   private static final String COPPER_KEEP_POT_TARGET_TRACE_KEY = "бочка-подождёт";
   private static final String COPPER_KEEP_POT_TARGET_MESSAGE = "бочка с неизвестным таймером рядом, но вазы не добиты — сначала вазы";
   private static final String COPPER_CLEAR_POT_PRIORITY_TRACE_KEY = "бочка-подождёт";
   private static final double COPPER_BARREL_ESTIMATE_MILLIS_PER_SECOND = 1000.0;
   private static final double COPPER_RACE_START_SAFETY_SECONDS = 3.0;
   private static final long COPPER_BARREL_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String FARM_DRINK_SPEED_TRACE_KEY = "скор-энд";
   private static final String FARM_DRINK_SPEED_MESSAGE = "скорость спала — пью запасную прямо в Энде";
   private static final String FARM_CLEAR_SPEED_TRACE_KEY = "скор-энд";
   private static final String FARM_DRINK_INVISIBILITY_TRACE_KEY = "инвиз-энд";
   private static final String FARM_DRINK_INVISIBILITY_MESSAGE = "невидимость спала — пью запасную прямо в Энде";
   private static final String FARM_CLEAR_INVISIBILITY_TRACE_KEY = "инвиз-энд";
   private static final double FARM_FULL_INVENTORY_DROP_RADIUS = 3.0;
   private static final double FARM_CLOSE_BRUSH_TARGET_DISTANCE_SQUARED = 25.0;
   private static final long BRUSHED_BLOCK_DROP_CHECK_DELAY_MILLIS = 2000L;
   private static final long BRUSHED_BLOCK_DROP_CHECK_MIN_WAIT_MILLIS = 500L;
   private static final long BRUSHED_BLOCK_INTERACTION_COOLDOWN_MILLIS = 1000L;
   private static final double FARM_DROP_CHECK_VALUABLE_RADIUS = 5.0;
   private static final double FARM_DROP_CHECK_ANY_DROP_RADIUS = 5.0;
   private static final long FARM_DROP_CHECK_SHORTEN_MARGIN_MILLIS = 400L;
   private static final long FARM_DROP_CHECK_SHORTENED_DELAY_MILLIS = 400L;
   private static final String FARM_NO_VALUABLE_DROP_MESSAGE = "из вазы ничего ценного — не считаю, бью дальше";
   private static final double FARM_VALUABLE_DROP_SEARCH_RADIUS = 12.0;
   private static final long FARM_FULL_VALUABLE_INVENTORY_DROP_COOLDOWN_MILLIS = 30000L;
   private static final String FARM_PICKUP_FULL_INVENTORY_TRACE_KEY = "дроп-полн";
   private static final String FARM_PICKUP_FULL_INVENTORY_MESSAGE = "инвентарь полон — сперва выкидываю мусор, потом дроп";
   private static final String FARM_PICKUP_CLEAR_FULL_INVENTORY_TRACE_KEY = "дроп-полн";
   private static final long FARM_PICKUP_TIMEOUT_MILLIS = 6000L;
   private static final long FARM_UNPICKABLE_DROP_COOLDOWN_MILLIS = 30000L;
   private static final String FARM_UNPICKABLE_DROP_DIAGNOSTIC_CAUSE = "дроп не даётся 6 сек";
   private static final double FARM_DROP_MANUAL_WALK_DISTANCE = 3.5;
   private static final String FARM_DROP_MANUAL_WALK_MESSAGE = "дроп в паре блоков — дохожу ногами, без баритона";
   private static final double FARM_DROP_AIM_HEIGHT_OFFSET = 0.2;
   private static final float FARM_DROP_MANUAL_WALK_MAX_ANGLE = 12.0F;
   private static final double FARM_DROP_PATH_INTERVAL_MILLIS = 700.0;
   private static final String FARM_SAND_LIMIT_SAVE_SUFFIX = " сейвить";
   private static final String FARM_SAND_LIMIT_RESTOCK_SUFFIX = " (сейвить нечего)";
   private static final String FARM_POT_LIMIT_SAVE_SUFFIX = " сейвить";
   private static final String FARM_POT_LIMIT_RESTOCK_SUFFIX = " (сейвить нечего)";
   private static final String FARM_NO_BRUSH_SAVE_SUFFIX = " сейвить";
   private static final String FARM_NO_BRUSH_RESTOCK_SUFFIX = " (сейвить нечего)";
   private static final String FARM_POT_LIMIT_REACHED_TRACE_KEY = "лимит-кисть";
   private static final String FARM_POT_LIMIT_REACHED_MESSAGE = "лимит ваз набран — дошуршиваю песок, пока живы кисточки";
   private static final String FARM_CLEAR_POT_LIMIT_TRACE_KEY = "лимит-кисть";
   private static final double FARM_ARMORED_PLAYER_SCAN_RADIUS = 20.0;
   private static final double FARM_FOREIGN_PLAYER_SCAN_RADIUS = 20.0;
   private static final double FARM_PLAYER_BRUSH_CONFLICT_DISTANCE_SQUARED = 36.0;
   private static final String FARM_PLAYER_BRUSH_CONFLICT_TRACE_KEY = "песок-свидетель";
   private static final String FARM_PLAYER_BRUSH_CONFLICT_MESSAGE = "рядом игрок с предметом в руках — этот песок не копаю, ищу спокойное место";
   private static final String FARM_CLEAR_BRUSH_CONFLICT_TRACE_KEY = "песок-свидетель";
   private static final double FARM_OWN_TARGET_NEAR_DISTANCE_SQUARED = 25.0;
   private static final double FARM_ARMORED_PLAYER_TARGET_DISTANCE_SQUARED = 144.0;
   private static final String FARM_YIELD_TARGET_TO_ARMORED_PLAYER_MESSAGE = "цель под боком у одетого игрока — бросаю, ищу другую";
   private static final double FARM_TARGET_SCAN_INTERVAL_MILLIS = 1000.0;
   private static final long FARM_NEW_TARGET_CLAIM_MILLIS = 20000L;
   private static final String FARM_NEW_BRUSH_TARGET_LABEL = "подозрительный песок: ";
   private static final String FARM_NEW_POT_TARGET_LABEL = "ваза: ";
   private static final double FARM_TARGET_SWITCH_DISTANCE_MULTIPLIER = 2.0;
   private static final long FARM_CLOSER_TARGET_CLAIM_MILLIS = 20000L;
   private static final String FARM_SWITCH_BRUSH_TARGET_LABEL = "песок ";
   private static final String FARM_SWITCH_POT_TARGET_LABEL = "ваза ";
   private static final long FARM_MISSING_TARGET_WAIT_MILLIS = 5000L;
   private static final String FARM_EXIT_NO_TARGET_TRACE_KEY = "вазы";
   private static final String FARM_EXIT_NO_TARGET_MESSAGE = "ваз в радиусе не видно — ухожу в ожидание";
   private static final double FARM_COPPER_UNTIMED_CHEST_MIN_DISTANCE_SQUARED = 64.0;
   private static final String FARM_COPPER_UNTIMED_CHEST_TRACE_KEY = "изучение";
   private static final String FARM_COPPER_UNTIMED_CHEST_MESSAGE = "ваз нет — иду изучать таймеры бочек";
   private static final long FARM_COPPER_CHEST_REPATH_INTERVAL_MILLIS = 4000L;
   private static final String FARM_CLEAR_COPPER_CHEST_TRACE_KEY = "изучение";
   private static final String FARM_WANDER_NO_TARGET_TRACE_KEY = "вазы-респ";
   private static final String FARM_WANDER_NO_TARGET_MESSAGE = "ваз нет и сейвить нечего — гуляю рядом и жду респ";
   private static final double FARM_STALLED_WANDER_INTERVAL_MILLIS = 1000.0;
   private static final double FARM_IDLE_WANDER_INTERVAL_MILLIS = 2500.0;
   private static final double FARM_IDLE_WANDER_ANGLE_PI = Math.PI;
   private static final double FARM_IDLE_WANDER_FULL_TURN_FACTOR = 2.0;
   private static final double FARM_IDLE_WANDER_X_RADIUS = 5.0;
   private static final double FARM_IDLE_WANDER_Z_RADIUS = 5.0;
   private static final String FARM_CLEAR_NO_TARGET_TRACE_KEY = "вазы-респ";
   private static final String FARM_CLEAR_EXIT_TRACE_KEY = "вазы";
   private static final double FARM_BRUSH_FROM_SIDE_DISTANCE_SQUARED = 0.81;
   private static final double FARM_POT_INTERACTION_DISTANCE = 2.0;
   private static final double FARM_TARGET_MANUAL_WALK_DISTANCE = 3.5;
   private static final long FARM_MANUAL_APPROACH_TIMEOUT_MILLIS = 5000L;
   private static final long FARM_MANUAL_APPROACH_FAILED_COOLDOWN_MILLIS = 60000L;
   private static final String FARM_MANUAL_APPROACH_FAILED_MESSAGE = "не дошёл до цели ногами за 5 сек — игнорирую её на минуту";
   private static final String FARM_MANUAL_APPROACH_DIAGNOSTIC_CAUSE = "не дойти до цели ногами";
   private static final String FARM_MANUAL_APPROACH_STARTED_MESSAGE = "цель в паре блоков — подхожу ногами, без баритона";
   private static final double FARM_MANUAL_APPROACH_AIM_X_OFFSET = 0.5;
   private static final double FARM_MANUAL_APPROACH_EYE_Y_OFFSET = 0.4;
   private static final double FARM_MANUAL_APPROACH_AIM_Z_OFFSET = 0.5;
   private static final float FARM_MANUAL_APPROACH_MAX_ANGLE = 12.0F;
   private static final long FARM_STALLED_PATH_TIMEOUT_MILLIS = 5000L;
   private static final long FARM_STALLED_PATH_COOLDOWN_MILLIS = 60000L;
   private static final String FARM_STALLED_PATH_MESSAGE = "к цели не пройти (путь не строится) — игнорирую её на минуту";
   private static final String FARM_STALLED_PATH_DIAGNOSTIC_CAUSE = "к цели не строится путь";
   private static final long FARM_TARGET_REPATH_INTERVAL_MILLIS = 4000L;
   private static final double FARM_STALLED_TARGET_REPATH_INTERVAL_MILLIS = 700.0;
   private static final double FARM_BRUSH_STANDING_AIM_HEIGHT = 0.95;
   private static final double FARM_BRUSH_CENTER_X_OFFSET = 0.5;
   private static final double FARM_BRUSH_CENTER_HEIGHT_OFFSET = 0.95;
   private static final double FARM_BRUSH_CENTER_Z_OFFSET = 0.5;
   private static final float FARM_TARGET_MAX_INTERACTION_ANGLE = 12.0F;
   private static final double FARM_BRUSH_RAYCAST_RANGE = 4.0;
   private static final long FARM_BRUSH_RAY_FORCE_TOP_AFTER_MILLIS = 2500L;
   private static final String FARM_BRUSH_FORCE_TOP_MESSAGE = "луч не встаёт на песок 2.5 сек — иду вставать ровно на него";
   private static final long FARM_BRUSH_RAY_MISSING_TIMEOUT_MILLIS = 6000L;
   private static final long FARM_BRUSH_RAY_FAILED_COOLDOWN_MILLIS = 60000L;
   private static final String FARM_BRUSH_RAY_FAILED_MESSAGE = "песок не даётся даже в упор — игнорирую его на минуту";
   private static final long FARM_POT_HIT_MIN_INTERVAL_MILLIS = 300L;
   private static final long FARM_POT_HIT_MAX_INTERVAL_MILLIS = 240L;
   private static final long FARM_POT_DROP_CHECK_DELAY_MILLIS = 2000L;
   private static final long FARM_POT_INTERACTION_COOLDOWN_MILLIS = 1000L;
   private static final String FARM_POT_DROP_WAIT_MESSAGE = "ваза разбита — смотрю, что выпало";
   private static final double INITIAL_VALUABLE_DROP_NEAR_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String COPPER_STATUS_PREFIX = " |Медь:";
   private static final String END_STATUS_PREFIX = " |Энд:";
   private static final String FARM_ENVIRONMENT_STATUS_LABEL = " в_энде=";
   private static final String FARM_HEIGHT_STATUS_LABEL = " y=";
   private static final String END_CENTER_DISTANCE_STATUS_LABEL = " до_центра=";
   private static final String FARM_POT_STATUS_LABEL = " ваз_рядом=";
   private static final String FARM_BROKEN_POTS_STATUS_LABEL = " разбито=";
   private static final String FARM_POT_LIMIT_STATUS_SEPARATOR = "/";
   private static final String FARM_BRUSHED_SAND_STATUS_LABEL = " песка=";
   private static final String FARM_SAND_LIMIT_STATUS_SEPARATOR = "/";
   private static final double FARM_NEARBY_DROP_STATUS_RADIUS = 12.0;
   private static final String FARM_NEARBY_DROP_STATUS_LABEL = " дроп=";
   private static final String FARM_NO_DROP_STATUS_LABEL = "-";
   private static final String END_PORTAL_STATUS_LABEL = " портал=";
   private static final String END_FRAME_STATUS_LABEL = " в_портале=";
   private static final String FARM_SAVE_REQUEST_STATUS_LABEL = " сейвить=";
   private static final String FARM_COMBAT_STATUS_LABEL = " кт=";
   private static final String FARM_COMBAT_STATUS_SUFFIX = "с";
   private static final double POT_SCAN_CHUNK_RADIUS = 6.25;
   private static final double POT_SCAN_MAX_DISTANCE_SQUARED = 10000.0;
   private static final String ITEM_USE_FOREIGN_WINDOW_LABEL = "пкм-окно";
   private static final String ITEM_USE_FOREIGN_WINDOW_MESSAGE = "окно открыто — закрываю, пить с ним нельзя";
   private static final String ITEM_USE_CLEAR_WINDOW_LABEL = "пкм-окно";
   private static final double ITEM_USE_BLOCK_RAY_DISTANCE = 4.5;
   private static final String ITEM_USE_INTERACTIVE_BLOCK_LABEL = "пкм-блок";
   private static final String ITEM_USE_INTERACTIVE_BLOCK_MESSAGE = "прицел на открываемом блоке — увожу взгляд перед питьём";
   private static final double ITEM_USE_LOOK_AWAY_X_DISTANCE = 3.0;
   private static final double ITEM_USE_LOOK_AWAY_HEIGHT = 3.0;
   private static final double ITEM_USE_LOOK_AWAY_Z_DISTANCE = 3.0;
   private static final String ITEM_USE_CLEAR_BLOCK_LABEL = "пкм-блок";
   private static final long INITIAL_HUB_WAIT_READY_AT_MILLIS = Long.MAX_VALUE;
   private static final double HUB_WAIT_TRAVEL_MILLIS_PER_SECOND = 1000.0;
   private static final String HUB_WAIT_COMMAND = "hub";
   private static final long HUB_WAIT_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long HUB_DEPARTURE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String HUB_RETURN_CLEAR_TRACE_KEY = "хаб";
   private static final long HUB_CHEST_MILLIS_PER_SECOND = 1000L;
   private static final double HUB_ANGRY_WARDEN_RADIUS = 16.0;
   private static final double HUB_POST_ATTEMPT_THREAT_RADIUS = 16.0;
   private static final String HUB_COMBAT_BLOCKED_LABEL = "кт";
   private static final String HUB_WARDEN_BLOCKED_LABEL = "варден рядом";
   private static final double HUB_COMMAND_INTERVAL_MILLIS = 3000.0;
   private static final String HUB_COMMAND_RETRIES_EXHAUSTED_MESSAGE = "в хаб не пускает — жду в городе";
   private static final String HUB_COMMAND_CAUSE = "hub";
   private static final String HUB_WAIT_TRACE_KEY = "хаб";
   private static final long HUB_WAIT_LEAD_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long HOTBAR_CLEAR_SETTLE_MILLIS = 200L;
   private static final double INITIAL_NEAREST_FOREIGN_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final double NO_FOREIGN_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final String NO_FOREIGN_PLAYER_LABEL = "никого";
   private static final double IMMEDIATE_FOREIGN_PLAYER_ESCAPE_DISTANCE = 7.0;
   private static final String FOREIGN_PLAYER_COMBAT_SUFFIX = ", кт горит";
   private static final String FOREIGN_PLAYER_PENDING_SAVE_SUFFIX = ", сейв как спадёт кт";
   private static final double REMEMBERED_KILLER_MAX_DISTANCE_SQUARED = 576.0;
   private static final String DIAMOND_ARMOR_PREFIX = "diamond_";
   private static final String NETHERITE_ARMOR_PREFIX = "netherite_";
   private static final String FARM_BRUSH_NAME_FRAGMENT = "★";
   private static final double END_LOOT_SCAN_CHUNK_RADIUS = 6.25;
   private static final double INITIAL_END_LOOT_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double END_POT_PLAYER_EXCLUSION_DISTANCE_SQUARED = 144.0;
   private static final double END_BRUSH_PLAYER_EXCLUSION_DISTANCE_SQUARED = 144.0;
   private static final double END_LOOT_MAX_DISTANCE_SQUARED = 10000.0;
   private static final double INITIAL_NEAREST_GROUND_DROP_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String YES_LABEL = "да";
   private static final String NO_LABEL = "нет";
   private static final String MISSING_SPEED_LABEL = "скорость II";
   private static final String MISSING_INVISIBILITY_LABEL = "невидимость";
   private static final String MISSING_FOOD_LABEL = "морковь";
   private static final String MISSING_SUPPLY_LABEL_SEPARATOR = ", ";
   private static final String WAIT_COMBAT_TRACE_KEY = "кт";
   private static final String WAIT_COMBAT_MESSAGE = "я в кт — пью что есть, хожу точками и жду";
   private static final double FAST_COMBAT_WANDER_INTERVAL_MILLIS = 700.0;
   private static final double COMBAT_WANDER_INTERVAL_MILLIS = 2500.0;
   private static final double COMBAT_FALLBACK_ANGLE_PI = Math.PI;
   private static final double COMBAT_FALLBACK_ANGLE_FULL_TURN_FACTOR = 2.0;
   private static final double COMBAT_FALLBACK_X_RADIUS = 8.0;
   private static final double COMBAT_FALLBACK_Z_RADIUS = 8.0;
   private static final String COMBAT_EXPIRED_CLEAR_TRACE_KEY = "кт";
   private static final String SUPPLY_FOREIGN_MENU_TRACE_KEY = "окно";
   private static final String SUPPLY_FOREIGN_MENU_MESSAGE = "открыто чужое окно — закрываю, это не моя бочка";
   private static final String SUPPLY_CLEAR_MENU_TRACE_KEY = "окно";
   private static final double SUPPLY_TRANSFER_INTERVAL_MILLIS = 250.0;
   private static final long SUPPLY_CONTENT_REOPEN_DELAY_MILLIS = 3000L;
   private static final String SUPPLY_CONTENT_WAIT_MESSAGE = "бочка пуста и после выдержки — закрываю и открою заново через 3 сек";
   private static final long SUPPLY_REOPEN_ACTION_ELAPSED_MILLIS = 10000L;
   private static final String SUPPLY_REOPEN_MESSAGE = "пробую бочку заново — содержимое должно было доехать";
   private static final double SUPPLY_TARGET_CHECK_INTERVAL_MILLIS = 200.0;
   private static final double SUPPLY_WRONG_STORAGE_DISTANCE_SQUARED = 64.0;
   private static final double SUPPLY_CONTAINER_SEARCH_RADIUS = 4.0;
   private static final double MISSING_SUPPLY_CONTAINER_RETRY_MILLIS = 20000.0;
   private static final String MISSING_SUPPLY_CONTAINER_COMMAND = "§c[Лутер] Склад не прогрузился за 20 с";
   private static final String MISSING_SUPPLY_CONTAINER_CAUSE = "нет ни склада, ни бочки, ни сундука рядом со спавном сейва";
   private static final long SUPPLY_INITIAL_ACTION_ELAPSED_MILLIS = 10000L;
   private static final long SUPPLY_UNSTABLE_RAY_TIMEOUT_MILLIS = 4000L;
   private static final String SUPPLY_UNSTABLE_RAY_TRACE_KEY = "бочка-клик";
   private static final String SUPPLY_UNSTABLE_RAY_MESSAGE = "луч на бочке, но ещё не устоялся — жду";
   private static final String SUPPLY_CLEAR_RAY_TRACE_KEY = "бочка-клик";
   private static final String SUPPLY_UNSAFE_HAND_TRACE_KEY = "бочка-рука";
   private static final String SUPPLY_UNSAFE_HAND_MESSAGE = "рука не готова к клику по бочке — прибираю";
   private static final String SUPPLY_CLEAR_HAND_TRACE_KEY = "бочка-рука";
   private static final double SUPPLY_CLICK_INTERVAL_MILLIS = 10000.0;
   private static final long SUPPLY_OPEN_ATTEMPTS_TIMEOUT_MILLIS = 30000L;
   private static final String SUPPLY_RECONNECT_CAUSE = "бочка не открывается";
   private static final String SUPPLY_RECONNECT_MESSAGE = "бочка не открывается — перезахожу на анку сейва и пробую заново";
   private static final String SUPPLY_OPEN_FAILED_MESSAGE = "бочка не открылась и после перезахода — сдаюсь";
   private static final long SUPPLY_RAY_MISSING_TIMEOUT_MILLIS = 4000L;
   private static final String NO_RAY_HIT_LABEL = "ничего";
   private static final String SUPPLY_AIM_RETRIES_EXHAUSTED_MESSAGE = "бочку не поймать прицелом и после перевыбора точки — сдаюсь";
   private static final String SUPPLY_AIM_RETRY_CAUSE = "не встаёт прицел на бочку";
   private static final String EXCESS_SPEED_SUPPLY_LABEL = "лишняя скорость";
   private static final String EXCESS_INVISIBILITY_SUPPLY_LABEL = "лишняя невидимость";
   private static final String EXCESS_FOOD_SUPPLY_LABEL = "лишняя морковь";
   private static final String EXCESS_SUPPLY_RETURN_FAILED_TRACE_KEY = "излишки";
   private static final String EXCESS_SUPPLY_RETURN_FAILED_MESSAGE = "бочка не принимает излишки (полная?) — оставляю при себе";
   private static final String TAKE_SPEED_SUPPLY_LABEL = "скорость II";
   private static final String TAKE_INVISIBILITY_SUPPLY_LABEL = "невидимость";
   private static final String TAKE_FOOD_SUPPLY_LABEL = "золотая морковь";
   private static final String EMPTY_CHEST_CONTENTS_LABEL = "пусто";
   private static final long SPEED_ONLY_SHORTAGE_RETRY_MILLIS = 300000L;
   private static final String SPEED_ONLY_SHORTAGE_MESSAGE = "скорости в бочке нет — работаю без неё, спрошу снова через 5 мин";
   private static final long MISSING_SUPPLIES_RETRY_MILLIS = 60000L;
   private static final String RESTOCK_EXHAUSTED_CAUSE = "сдался с бочкой";
   private static final String RESTOCK_FAILED_MESSAGE = "бочка дала не всё — чего не хватило, разберётся проверка на фарме";
   private static final String RESTOCK_FINISHED_MESSAGE = "с бочкой закончил, возвращаюсь на фарм";
   private static final long DRINK_PHASE_MAX_DURATION_MILLIS = 40000L;
   private static final String DRINK_PHASE_TIMEOUT_CAUSE = "зелья не пьются: за 40 секунд бафы не встали";
   private static final String DRINK_OPEN_SCREEN_TRACE_KEY = "экран";
   private static final String DRINK_OPEN_SCREEN_MESSAGE = "открыт экран — пить начну, когда его закроешь";
   private static final String DRINK_CLEAR_SCREEN_TRACE_KEY = "экран";
   private static final long DRINK_HOME_TELEPORT_PENDING_MILLIS = 10000L;
   private static final double DRINK_WANDER_INTERVAL_MILLIS = 2500.0;
   private static final String DRINK_HOME_REQUIRED_MODE_VALUE = "Warden";
   private static final long DRINK_HOME_COMMAND_COOLDOWN_MILLIS = 10000L;
   private static final double DRINK_HOME_CHECK_INTERVAL_MILLIS = 1000.0;
   private static final String DRINK_HOME_COMMAND_CAUSE = "home";
   private static final long TOUR_MIN_LOOT_AGE_BEFORE_SAVE_MILLIS = 1500L;
   private static final double TOUR_RACE_MILLIS_PER_SECOND = 1000.0;
   private static final double TOUR_RACE_START_SAFETY_SECONDS = 3.0;
   private static final double TOUR_SUPPLY_ESTIMATE_MILLIS_PER_SECOND = 1000.0;
   private static final double TOUR_RECENT_READY_CHEST_RADIUS = 48.0;
   private static final double TOUR_NO_TIMED_CHEST_DETOUR_SECONDS = Double.MAX_VALUE;
   private static final double TOUR_READY_DETOUR_MILLIS_PER_SECOND = 1000.0;
   private static final double TOUR_READY_DETOUR_SAFETY_SECONDS = 3.0;
   private static final long TOUR_READY_OBSERVATION_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long TOUR_EXPIRED_TIMER_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long TOUR_APPROACH_PERSISTENCE_MILLIS = 20000L;
   private static final double TOUR_CLEAR_PATH_FAILURE_NEAR_DISTANCE = 6.0;
   private static final long TOUR_TICK_PAUSE_THRESHOLD_MILLIS = 300L;
   private static final String TOUR_DEAD_PATH_CONTEXT_LABEL = "тур";
   private static final long TOUR_DEAD_PATH_TRACE_MILLIS_PER_MINUTE = 60000L;
   private static final double TOUR_RESET_DISTANCE_AFTER_DEAD_PATH = Double.MAX_VALUE;
   private static final long TOUR_NO_PROGRESS_TIMEOUT_MILLIS = 10000L;
   private static final long TOUR_NO_PROGRESS_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long TOUR_NO_PROGRESS_TRACE_MILLIS_PER_MINUTE = 60000L;
   private static final double TOUR_RESET_DISTANCE_AFTER_NO_PROGRESS = Double.MAX_VALUE;
   private static final long TOUR_REPATH_INTERVAL_MILLIS = 6000L;
   private static final double TOUR_NO_TIMER_DROP_DETOUR_SECONDS = Double.MAX_VALUE;
   private static final double TOUR_DROP_DETOUR_MILLIS_PER_SECOND = 1000.0;
   private static final double TOUR_DROP_DETOUR_SAFETY_SECONDS = 3.0;
   private static final String TOUR_GROUND_DROP_TRACE_KEY = "подбор";
   private static final String TOUR_CLEAR_GROUND_DROP_TRACE_KEY = "подбор";
   private static final double TOUR_UNTIMED_DETOUR_MILLIS_PER_SECOND = 1000.0;
   private static final double TOUR_UNTIMED_DETOUR_SAFETY_SECONDS = 3.0;
   private static final String TOUR_WAITING_DETOUR_TRACE_KEY = "тур-ждёт";
   private static final String TOUR_PREPOSITION_TRACE_KEY = "тур-ждёт";
   private static final String TOUR_CLEAR_PREPOSITION_TRACE_KEY = "тур-ждёт";
   private static final double TOUR_IDLE_TRAVEL_SAFETY_SECONDS = 3.0;
   private static final double TOUR_IDLE_MILLIS_PER_SECOND = 1000.0;
   private static final double TOUR_IDLE_WANDER_MIN_MARGIN_SECONDS = 10.0;
   private static final String TOUR_IDLE_DETOUR_TRACE_KEY = "тур";
   private static final long TOUR_IDLE_DETOUR_TRACE_MILLIS_PER_MINUTE = 60000L;
   private static final String TOUR_IDLE_WANDER_TRACE_KEY = "тур";
   private static final String TOUR_CLEAR_IDLE_WANDER_TRACE_KEY = "тур-гуляю";
   private static final String TOUR_IDLE_PREPOSITION_TRACE_KEY = "тур";
   private static final String TOUR_NO_CHEST_TARGET_TRACE_KEY = "тур";
   private static final String TOUR_NO_CHEST_TARGET_MESSAGE = "сундуков пока не вижу — жду прогрузку или пополнение списка";
   private static final double TOUR_INITIAL_APPROACH_DISTANCE = Double.MAX_VALUE;
   private static final String TOUR_PATH_NOT_REQUESTED_SUFFIX = " — ПУТЬ НЕ ПОСТАВИЛСЯ, повторю";
   private static final String RACE_SAVE_ABORT_LABEL = "забег";
   private static final String RACE_CHEST_COVERED_MESSAGE = "сундук придавили блоком — ухожу, вернусь когда уберут";
   private static final long OPPORTUNISTIC_LOOT_MIN_REMAINING_MILLIS = 3000L;
   private static final long EARLIER_TIMER_DETOUR_MIN_REMAINING_MILLIS = 8000L;
   private static final long EARLIER_TIMER_DETOUR_MILLIS_PER_SECOND = 1000L;
   private static final long EARLIER_TIMER_DETOUR_SAFETY_SECONDS = 3L;
   private static final long EARLIER_TIMER_DETOUR_MAX_SECONDS = 10L;
   private static final double EARLIER_TIMER_DETOUR_RADIUS = 15.0;
   private static final double EARLIER_TIMER_TRAVEL_BLOCKS_PER_SECOND = 4.3;
   private static final long EARLIER_TIMER_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double EARLIER_TIMER_ESTIMATE_BLOCKS_PER_SECOND = 4.3;
   private static final long RACE_INITIAL_TIMER_MILLIS_PER_SECOND = 1000L;
   private static final long RACE_TIMER_RESET_MARGIN_MILLIS = 5000L;
   private static final double RACE_TIMER_RESET_NEAR_DISTANCE = 3.0;
   private static final String RACE_TIMER_RESET_NEAR_MESSAGE = "таймер перезапустили у меня под носом — открываю всё равно";
   private static final long RACE_RESET_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long RACE_ABORT_LONG_TIMER_MILLIS = 120000L;
   private static final long RACE_LONG_TIMER_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final long PREVIEW_CONTENT_SETTLE_MILLIS = 300L;
   private static final String EMPTY_PREVIEW_LABEL = "пусто";
   private static final String CAPTURED_PREVIEW_LABEL = "запомнил содержимое";
   private static final long UNCHANGED_PREVIEW_RETRY_CUTOFF_MILLIS = -5000L;
   private static final String UNCHANGED_PREVIEW_OPEN_TIMEOUT_MESSAGE = "две секунды открытий — лут так и не обновился, ухожу";
   private static final long POST_LOOT_REOPEN_CUTOFF_MILLIS = -2050L;
   private static final String POST_LOOT_REOPEN_COMPLETE_MESSAGE = "дожал окно после лута — на сейв";
   private static final String REPEATED_OPEN_TIMEOUT_MESSAGE = "две секунды открытий — лут так и не обновился, ухожу";
   private static final long READY_WITHOUT_CLICK_CUTOFF_MILLIS = -5000L;
   private static final String READY_WITHOUT_CLICK_MESSAGE = "пять секунд после нуля без клика — иду лутать его как готовый";
   private static final long RACE_FINAL_APPROACH_MILLIS = 2000L;
   private static final double CHEST_STAND_ARRIVAL_DISTANCE_SQUARED = 0.6400000000000001;
   private static final double CHEST_FALLBACK_STAND_DISTANCE = 3.75;
   private static final double CHEST_NORMAL_STAND_DISTANCE = 2.8;
   private static final String RACE_STAND_DISTANCE_FORMAT = "%.1f";
   private static final double RACE_AIM_START_DISTANCE = 5.0;
   private static final String RACE_MOVEMENT_WAIT_LABEL = "бой";
   private static final String RACE_MOVEMENT_WAIT_MESSAGE = "жду полной остановки перед наводкой";
   private static final String RACE_TOO_FAR_LABEL = "бой";
   private static final String RACE_TOO_FAR_DISTANCE_FORMAT = "%.1f";
   private static final float RACE_MAX_CLICK_ANGLE = 12.0F;
   private static final String RACE_AIM_WAIT_LABEL = "бой";
   private static final String RACE_CLEAR_WAIT_LABEL = "бой";
   private static final long PREVIEW_CLICK_BASE_MILLIS = 300L;
   private static final long PREVIEW_CLICK_JITTER_MILLIS = 220L;
   private static final long NO_PREVIEW_OPEN_DELAY_MILLIS = 1200L;
   private static final long CAPTURED_PREVIEW_OPEN_DELAY_MILLIS = 650L;
   private static final double READY_CLICK_INTERVAL_MILLIS = 100.0;
   private static final long RACE_WALK_REPOSITION_MIN_MILLIS = 6000L;
   private static final double EARLY_ARRIVAL_DISTANCE = 10.0;
   private static final long EARLY_ARRIVAL_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double READY_CHEST_CLOSE_DISTANCE = 2.5;
   private static final String READY_CHEST_OPEN_MESSAGE = "сундук открыт — лутаю";
   private static final long ACTIVE_PATH_RETRY_MILLIS = 6000L;
   private static final long IDLE_PATH_RETRY_MILLIS = 500L;
   private static final double CHEST_WANDER_MIN_RADIUS = 1.5;
   private static final double CHEST_WANDER_MAX_RADIUS = 3.5;
   private static final long WAITING_CHEST_LOOK_CONTEXT_LABEL = Long.MAX_VALUE;
   private static final double WAITING_CHEST_WANDER_ARRIVAL_DISTANCE_SQUARED = 2.25;
   private static final long WAITING_CHEST_WANDER_RETRY_MILLIS = 8000L;
   private static final double WAITING_CHEST_PAUSE_RANDOM_THRESHOLD = 0.35;
   private static final long WAITING_CHEST_PAUSE_MIN_MILLIS = 1500L;
   private static final long WAITING_CHEST_PAUSE_MAX_MILLIS = 3000L;
   private static final double WAITING_CHEST_WANDER_MIN_RADIUS = 3.0;
   private static final double WAITING_CHEST_WANDER_MAX_RADIUS = 6.0;
   private static final long WAITING_CHEST_NO_POINT_PAUSE_MIN_MILLIS = 1500L;
   private static final long WAITING_CHEST_NO_POINT_PAUSE_MAX_MILLIS = 3000L;
   private static final long CHEST_LOOK_CONTEXT_LABEL = Long.MAX_VALUE;
   private static final double INITIAL_READY_CHEST_DETOUR_DISTANCE = Double.MAX_VALUE;
   private static final double READY_CHEST_DETOUR_MAX_DISTANCE = 16.0;
   private static final double READY_CHEST_DETOUR_SECONDS_FACTOR = 1.3;
   private static final double READY_CHEST_DETOUR_BLOCKS_PER_SECOND = 4.3;
   private static final double READY_CHEST_DETOUR_INTERACTION_SECONDS = 1.5;
   private static final double READY_CHEST_DETOUR_MILLIS_PER_SECOND = 1000.0;
   private static final long READY_CHEST_DETOUR_SAFETY_MILLIS = 1000L;
   private static final double CHEST_UNCONDITIONAL_REACH_DISTANCE = 4.0;
   private static final double CHEST_EYE_REACH_DISTANCE_SQUARED = 22.090000000000003;
   private static final double CHEST_STAND_SAMPLE_CENTER_X = 0.5;
   private static final double CHEST_STAND_SAMPLE_EYE_HEIGHT = 1.62;
   private static final double CHEST_STAND_SAMPLE_CENTER_Z = 0.5;
   private static final double INITIAL_CHEST_STAND_DISTANCE = Double.MAX_VALUE;
   private static final long CHEST_STAND_SEARCH_RETRY_MILLIS = 500L;
   private static final long CHEST_STAND_NO_TIMER_SENTINEL = Long.MAX_VALUE;
   private static final double CHEST_STAND_FALLBACK_CLICK_DISTANCE = 4.0;
   private static final String CHEST_STAND_FALLBACK_DISTANCE_FORMAT = "%.1f";
   private static final String CHEST_STAND_MISSING_TRACE_KEY = "забег-подход";
   private static final long CHEST_STAND_NO_TIMER_TRACE_SENTINEL = Long.MAX_VALUE;
   private static final String CHEST_STAND_APPROACH_DISTANCE_FORMAT = "%.1f";
   private static final double CHEST_STAND_ARRIVAL_DISTANCE = 0.8;
   private static final double CHEST_STAND_PROGRESS_DISTANCE = 0.5;
   private static final long CHEST_STAND_NO_PROGRESS_TIMEOUT_MILLIS = 1500L;
   private static final double CHEST_STAND_REPATH_INTERVAL_MILLIS = 500.0;
   private static final double RANDOM_POINT_ANGLE_PI = Math.PI;
   private static final double RANDOM_POINT_FULL_TURN_FACTOR = 2.0;
   private static final double RANDOM_POINT_CENTER_X = 0.5;
   private static final double RANDOM_POINT_CENTER_Z = 0.5;
   private static final double RANDOM_PATH_ANGLE_PI = Math.PI;
   private static final double RANDOM_PATH_ANGLE_FULL_TURN_FACTOR = 2.0;
   private static final double RANDOM_PATH_CENTER_X = 0.5;
   private static final double RANDOM_PATH_CENTER_Z = 0.5;
   private static final double RANDOM_PATH_FALLBACK_ANGLE_PI = Math.PI;
   private static final double RANDOM_PATH_FALLBACK_FULL_TURN_FACTOR = 2.0;
   private static final double RANDOM_PATH_FALLBACK_X_RADIUS = 4.0;
   private static final double RANDOM_PATH_FALLBACK_Z_RADIUS = 4.0;
   private static final long ABANDONED_CHEST_RETRY_MILLIS = 70000L;
   private static final long CHEST_LOOT_MIN_CLAIM_MILLIS = 20000L;
   private static final long CHEST_LOOT_CLAIM_MARGIN_MILLIS = 15000L;
   private static final double CHEST_LOOT_PATH_REQUEST_MIN_DISTANCE = 3.5;
   private static final long CHEST_LOOT_ACTION_TIMER_ELAPSED_MILLIS = 2500L;
   private static final long CHEST_RACE_MIN_CLAIM_MILLIS = 20000L;
   private static final long CHEST_RACE_CLAIM_MARGIN_MILLIS = 15000L;
   private static final long CHEST_RACE_MILLIS_PER_SECOND = 1000L;
   private static final double INITIAL_CHEST_STAND_BEST_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_CHEST_RACE_PROGRESS_DISTANCE = Double.MAX_VALUE;
   private static final long CHEST_RACE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final float DAMAGE_HEALTH_DECREASE_EPSILON = 0.5F;
   private static final long DAMAGE_SEQUENCE_RESET_MILLIS = 2500L;
   private static final String NO_LOOT_RECOVERY_CANCELLED_MESSAGE = "карманы пустые — от ударов не бегу, работаю дальше";
   private static final long HEALTH_RECOVERY_HOLD_MILLIS = 6000L;
   private static final float HEALTH_RECOVERY_RESUME_THRESHOLD = 16.0F;
   private static final long HEALTH_RECOVERY_DAMAGE_COOLDOWN_MILLIS = 2500L;
   private static final double INITIAL_ESCAPE_THREAT_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_ESCAPE_WARDEN_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double ESCAPE_WARDEN_SCAN_DISTANCE_SQUARED = 784.0;
   private static final double ESCAPE_PLAYER_SCAN_DISTANCE_SQUARED = 400.0;
   private static final double ESCAPE_TARGET_ARRIVAL_DISTANCE_SQUARED = 12.25;
   private static final long ESCAPE_TARGET_TIMEOUT_MILLIS = 8000L;
   private static final double ESCAPE_TARGET_THREAT_RADIUS = 6.0;
   private static final double ESCAPE_FALLBACK_ANGLE_PI = Math.PI;
   private static final double ESCAPE_FALLBACK_ANGLE_FULL_TURN_FACTOR = 2.0;
   private static final double ESCAPE_FALLBACK_X_RADIUS = 12.0;
   private static final double ESCAPE_FALLBACK_Z_RADIUS = 12.0;
   private static final String STALE_PATH_CANCEL_TRACE_KEY = "побег-старый";
   private static final String STALE_PATH_CANCEL_MESSAGE = "побег: снял прежний путь — считаю путь прочь от себя";
   private static final double SAFE_RANDOM_POINT_PLAYER_SCAN_DISTANCE_SQUARED = 1600.0;
   private static final double SAFE_RANDOM_POINT_WARDEN_SCAN_DISTANCE_SQUARED = 1600.0;
   private static final double INITIAL_SAFE_RANDOM_POINT_SCORE = -1.0;
   private static final double INITIAL_SAFE_RANDOM_POINT_THREAT_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long RUN_AWAY_NEW_GOAL_INTERVAL_MILLIS = 5000L;
   private static final double RUN_AWAY_THREAT_MOVED_DISTANCE_SQUARED = 16.0;
   private static final long RUN_AWAY_REPATH_INTERVAL_MILLIS = 2000L;
   private static final long RUN_AWAY_FAILED_PATH_FALLBACK_MILLIS = 2000L;
   private static final String RUN_AWAY_FAILED_PATH_MESSAGE = "прочь от угрозы пути нет — бегу к точке";
   private static final long RUN_AWAY_DIRECTION_CHECK_DELAY_MILLIS = 500L;
   private static final double RUN_AWAY_TOWARD_WARDEN_THRESHOLD = 2.0;
   private static final String RUN_AWAY_PROGRESS_DISTANCE_FORMAT = "%.1f";
   private static final long RUN_AWAY_WRONG_DIRECTION_FALLBACK_MILLIS = 2000L;
   private static final long ENTITY_APPROACH_SAMPLE_INTERVAL_MILLIS = 500L;
   private static final long ENTITY_APPROACH_STALE_SAMPLE_MILLIS = 2000L;
   private static final double NO_WARDEN_THREAT_DISTANCE_SQUARED = -1.0;
   private static final double WARDEN_CLOSE_THREAT_DISTANCE_SQUARED = 25.0;
   private static final double WARDEN_ANGRY_THREAT_DISTANCE_SQUARED = 225.0;
   private static final double WARDEN_FAR_APPROACH_DISTANCE_SQUARED = 225.0;
   private static final double IMMEDIATE_LOOT_THREAT_IGNORE_DISTANCE_SQUARED = 100.0;
   private static final long MIN_LOOT_AGE_BEFORE_SAVE_ABORT_MILLIS = 1500L;
   private static final long LOOT_SAVE_RETRY_COOLDOWN_MILLIS = 300000L;
   private static final double CARRIED_LOOT_WARDEN_ANGER_THRESHOLD = 80.0;
   private static final String EMPTY_LOOT_WARDEN_IGNORE_TRACE_KEY = "варден-смело";
   private static final String EMPTY_LOOT_WARDEN_IGNORE_MESSAGE = "карманы пустые — от вардена не бегу, работаю дальше";
   private static final double READY_CHEST_THREAT_IGNORE_DISTANCE_SQUARED = 16.0;
   private static final long THREAT_NEAR_GROUND_DROP_RADIUS = 10L;
   private static final double THREAT_NEAR_GROUND_DROP_CHEST_RADIUS = 15.0;
   private static final String APPROACHING_WARDEN_LABEL = "гонится";
   private static final String NON_APPROACHING_WARDEN_LABEL = "заагрен";
   private static final String APPROACHING_WARDEN_ESCAPE_SUFFIX = " заранее";
   private static final long WARDEN_ESCAPE_HOLD_MILLIS = 4000L;
   private static final double WARDEN_EVASION_SCAN_DISTANCE_SQUARED = 100.0;
   private static final String WARDEN_EVASION_CLEAR_TRACE_KEY = "варден";
   private static final String WARDEN_EVASION_TRACE_KEY = "варден";
   private static final String DRINK_WARDEN_EVASION_LABEL = "отхожу";
   private static final String TARGET_WARDEN_EVASION_LABEL = "обхожу его по дуге";
   private static final double WARDEN_ESCAPE_ARRIVAL_DISTANCE = 3.0;
   private static final long FAST_WARDEN_ESCAPE_RETRY_MILLIS = 700L;
   private static final long WARDEN_ESCAPE_RETRY_MILLIS = 6000L;
   private static final double WARDEN_ESCAPE_POINT_INTERVAL_MILLIS = 1500.0;
   private static final double WARDEN_ESCAPE_MIN_TARGET_DIRECTION_SQUARED = 0.25;
   private static final double WARDEN_ESCAPE_FORWARD_DISTANCE = 8.0;
   private static final double WARDEN_ESCAPE_MIN_LATERAL_DIRECTION_SQUARED = 0.01;
   private static final double WARDEN_ESCAPE_REVERSE_LATERAL_FACTOR = -1.0;
   private static final double WARDEN_ESCAPE_REQUIRED_DISTANCE_SQUARED = 100.0;
   private static final double WARDEN_ESCAPE_FIRST_LATERAL_DISTANCE = 6.0;
   private static final double WARDEN_ESCAPE_SECOND_LATERAL_DISTANCE = 10.0;
   private static final double WARDEN_ESCAPE_THIRD_LATERAL_DISTANCE = 14.0;
   private static final double WARDEN_ESCAPE_FALLBACK_DISTANCE = 12.0;
   private static final double WARDEN_ESCAPE_DIRECT_DISTANCE = 12.0;
   private static final double PROGRESS_DISTANCE_SQUARED = 0.25;
   private static final String SECOND_COLLISION_JUMP_MESSAGE = "второй упор подряд — прыгаю через ступеньку";
   private static final String COLLISION_REPATH_MESSAGE = "упёрся в геометрию и толкаюсь — гашу путь и прошу новый";
   private static final long UNSNEAK_AFTER_PROGRESS_MILLIS = 1200L;
   private static final long LOW_CEILING_SNEAK_DELAY_MILLIS = 2000L;
   private static final String LOW_CEILING_SNEAK_MESSAGE = "застрял под низким потолком — приседаю и выползаю";
   private static final double INITIAL_SNEAK_WARDEN_DISTANCE = Double.MAX_VALUE;
   private static final double NO_SNEAK_CHEST_REMAINING_SECONDS = Double.MAX_VALUE;
   private static final double SNEAK_CHEST_MILLIS_PER_SECOND = 1000.0;
   private static final long TOUR_SNEAK_GRACE_PERIOD_MILLIS = 600L;
   private static final double NO_SNEAK_FOREIGN_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final double SNEAK_TARGET_NEAR_DISTANCE_SQUARED = 36.0;
   private static final double NO_SNEAK_TRAVEL_MARGIN = Double.MAX_VALUE;
   private static final double SNEAK_FOREIGN_PLAYER_EXCLUSION_DISTANCE = 24.0;
   private static final String SNEAK_RELEASED_MESSAGE = "перестаю красться у вардена";
   private static final String FAILURE_NOTIFICATION_DISMISS_LABEL = "Понял";
   private static final double STUCK_SNEAK_REPAIR_INTERVAL_MILLIS = 1000.0;
   private static final String STUCK_SNEAK_REPAIR_TRACE_KEY = "присед";
   private static final String STUCK_SNEAK_REPAIR_MESSAGE = "сижу без причины — жму шифт, чтобы встать";
   private static final String LOOT_TICK_FARM_SERVER_NAME = "Warden";
   private static final String LEFT_FARM_REGION_MESSAGE = "я не в городе (база дальше 160 бл) — фармить не с чего, иду через /home";
   private static final double LOOT_SUPPLY_RECHECK_INTERVAL_MILLIS = 5000.0;
   private static final double KEEP_LOOT_NEAR_CHEST_DISTANCE_SQUARED = 100.0;
   private static final double KEEP_LOOT_NEAR_DROP_DISTANCE_SQUARED = 100.0;
   private static final long KEEP_LOOT_NEAR_TIMER_MIN_MILLIS = 10L;
   private static final double KEEP_LOOT_NEAR_TIMER_RADIUS = 15.0;
   private static final String KEEP_LOOT_NEAR_TARGET_TRACE_KEY = "отсрочка";
   private static final String KEEP_LOOT_NEAR_TARGET_MESSAGE = "не хватает бафов/моркови, но сундук в 10 бл — сперва лут";
   private static final String KEEP_LOOT_FOOD_ONLY_TRACE_KEY = "отсрочка";
   private static final String KEEP_LOOT_FOOD_ONLY_MESSAGE = "морковь кончилась, но рядом сундук ≤10 сек — сперва лут";
   private static final String KEEP_LOOT_MISSING_BUFF_TRACE_KEY = "отсрочка";
   private static final String KEEP_LOOT_MISSING_BUFF_MESSAGE = "бафа нет, но к сундуку успеваю и без него, а сходив за ним — опоздаю: сперва лут";
   private static final String KEEP_LOOT_SUPPLY_TRACE_KEY = "отсрочка";
   private static final String NEED_SUPPLIES_RECHECK_MESSAGE = "кончились бафы или морковь — прерываю фарм, иду заправляться";
   private static final double HELD_SUPPLY_SWAP_INTERVAL_MILLIS = 250.0;
   private static final double INITIAL_READY_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double READY_CHEST_DWELL_RESET_DISTANCE_SQUARED = 256.0;
   private static final double READY_CHEST_SEARCH_DISTANCE_SQUARED = 144.0;
   private static final long READY_CHEST_BASE_SETTLE_MILLIS = 2500L;
   private static final String CHEST_LOOT_SAVE_ABORT_LABEL = "подход";
   private static final long CHEST_LOOT_TICK_PAUSE_THRESHOLD_MILLIS = 300L;
   private static final double NEAR_CHEST_LOOT_DISTANCE_SQUARED = 30.25;
   private static final String NEAR_CHEST_LOOT_TIMEOUT_LABEL = " (у сундука ";
   private static final String FAR_CHEST_LOOT_TIMEOUT_LABEL = " (дорога ";
   private static final long CHEST_LOOT_TIMEOUT_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double CLEAR_PATH_FAILURE_NEAR_CHEST_DISTANCE = 6.0;
   private static final double DEAD_CHEST_PATH_MIN_DISTANCE = 6.0;
   private static final String DEAD_CHEST_PATH_CONTEXT_LABEL = "лут";
   private static final long DEAD_CHEST_PATH_TRACE_MILLIS_PER_MINUTE = 60000L;
   private static final String COVERED_CHEST_LOOT_MESSAGE = "сундук придавили блоком — бросаю, вернусь когда уберут";
   private static final double CHEST_FRESH_TIMER_CHECK_MIN_DISTANCE = 3.0;
   private static final long CHEST_FRESH_TIMER_MESSAGE_WINDOW_MILLIS = 500L;
   private static final String CHEST_TIMER_REFRESH_ABORT_MESSAGE = "над сундуком снова таймер — опоздали, возвращаюсь в тур";
   private static final long CHEST_FRESH_TIMER_RETRY_DELAY_MILLIS = 15000L;
   private static final String SELECTED_CHEST_LOOT_FULL_INVENTORY_MESSAGE = "ИНВЕНТАРЬ ПОЛОН — QUICK_MOVE не перенесёт ничего!";
   private static final long CHEST_LOOT_TRANSFER_TIMEOUT_MILLIS = 2500L;
   private static final double CHEST_LOOT_TRANSFER_INTERVAL_MILLIS = 250.0;
   private static final double CHEST_LOOT_AIM_START_DISTANCE = 3.5;
   private static final long ACTIVE_CHEST_LOOT_REPATH_INTERVAL_MILLIS = 6000L;
   private static final long IDLE_CHEST_LOOT_REPATH_INTERVAL_MILLIS = 500L;
   private static final float CHEST_LOOT_MAX_CLICK_ANGLE = 12.0F;
   private static final String CHEST_LOOT_TOO_MANY_CLICKS_MESSAGE = "сундук не открылся за 3 попыток — возвращаюсь в тур";
   private static final long LOOTED_CHEST_RETRY_COOLDOWN_MILLIS = 70000L;
   private static final long MISSING_SUCCESS_RETURN_CHEST_REMAINING_MILLIS = -1L;
   private static final double SUCCESS_RETURN_CHEST_ESTIMATE_MILLIS_PER_SECOND = 1000.0;
   private static final long SUCCESS_RETURN_CHEST_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double SUCCESS_RETURN_CHEST_TRAVEL_BLOCKS_PER_SECOND = 4.3;
   private static final long SUCCESS_CHEST_REOPEN_WINDOW_MILLIS = 2050L;
   private static final String SUCCESS_CHEST_REOPEN_MESSAGE = "дожимаю сундук до T+2050 — вдруг доедет ещё порция";
   private static final long ADJACENT_PATH_FAILURE_TRACE_MILLIS_PER_MINUTE = 60000L;
   private static final long FAILED_CHEST_RETRY_COOLDOWN_MILLIS = 70000L;
   private static final long MISSING_RETURN_CHEST_REMAINING_MILLIS = -1L;
   private static final double RETURN_CHEST_ESTIMATE_MILLIS_PER_SECOND = 1000.0;
   private static final long RETURN_CHEST_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double RETURN_CHEST_TRAVEL_BLOCKS_PER_SECOND = 4.3;
   private static final long INFINITE_REMEMBERED_SPEED_SECONDS = 999999L;
   private static final long INFINITE_REMEMBERED_INVISIBILITY_SECONDS = 999999L;
   private static final long GLOWING_INVISIBILITY_SENTINEL_SECONDS = 999999L;
   private static final long FLEE_TICK_PAUSE_THRESHOLD_MILLIS = 1000L;
   private static final double FLEE_EFFECT_REFRESH_WINDOW_SECONDS = 20.0;
   private static final String FLEE_READY_WITHOUT_RESTOCK_MESSAGE = "ехать не за чем: карманы пусты, бафов хватает — остаюсь на фарме";
   private static final String FLEE_SAVE_RESTOCK_MESSAGE = "кт спал, мусора нет — сразу на сейв";
   private static final String FLEE_TRASH_THREAT_LABEL = "рядом угроза";
   private static final String FLEE_STOP_FOR_TRASH_MESSAGE = "кт спал — останавливаюсь перед выходом";
   private static final long FLEE_TRASH_STATIONARY_MILLIS = 350L;
   private static final long FLEE_POST_TRASH_DELAY_MIN_MILLIS = 60L;
   private static final long FLEE_POST_TRASH_DELAY_MAX_MILLIS = 160L;
   private static final String FLEE_CHECK_AFTER_TRASH_MESSAGE = "ехать не за чем: карманы пусты, бафов хватает — остаюсь на фарме";
   private static final String FLEE_SAVE_AFTER_TRASH_MESSAGE = "мусор выброшен — ухожу на сейв с лутом";
   private static final double FLEE_END_TARGET_RETRY_MILLIS = 2000.0;
   private static final double FLEE_END_NEAR_PLAYER_RADIUS = 20.0;
   private static final double FLEE_END_ARMED_PLAYER_RADIUS = 20.0;
   private static final String FLEE_RESUME_END_FARM_MESSAGE = "кт ещё держит, а цели снова видны — возвращаюсь к вазам";
   private static final double FLEE_WANDER_THREAT_RADIUS = 12.0;
   private static final long FLEE_RECENT_TIMER_MESSAGE_MILLIS = 1500L;
   private static final long FLEE_UNTIMED_CHEST_DWELL_MILLIS = 3000L;
   private static final long FLEE_PATH_CANCEL_RETRY_DELAY_MILLIS = 1000L;
   private static final long FLEE_WANDER_REPATH_INTERVAL_MILLIS = 2000L;
   private static final long FLEE_DEFAULT_WANDER_BUDGET_MILLIS = 12000L;
   private static final double FLEE_FAILED_CHEST_DISTANCE = 6.0;
   private static final long FLEE_FAILED_CHEST_BLACKLIST_MILLIS = 30000L;
   private static final long FLEE_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double FLEE_PATHLESS_WANDER_DELAY_MILLIS = 700.0;
   private static final double FLEE_READY_CHEST_RADIUS = 160.0;
   private static final String FLEE_READY_CHEST_TRACE_KEY = "отход-работа";
   private static final long FLEE_COMBAT_MILLIS_PER_SECOND = 1000L;
   private static final double FLEE_NEAR_READY_MIN_RADIUS = 3.0;
   private static final double FLEE_NEAR_READY_MAX_RADIUS = 8.0;
   private static final String FLEE_NEAR_READY_TRACE_KEY = "отход-работа";
   private static final double FLEE_EMPTY_SCAN_MIN_WANDER_RADIUS = 4.0;
   private static final double FLEE_EMPTY_SCAN_MAX_WANDER_RADIUS = 12.0;
   private static final String FLEE_SURROUNDING_TIMER_SCAN_TRACE_KEY = "отход-работа";
   private static final double FLEE_FORWARD_UNTIMED_SCAN_RADIUS = 160.0;
   private static final double FLEE_FALLBACK_UNTIMED_SCAN_RADIUS = 160.0;
   private static final double FLEE_STALE_TIMER_SCAN_RADIUS = 160.0;
   private static final String FLEE_UNTIMED_CHEST_TRACE_KEY = "отход-работа";
   private static final String FLEE_SUPPRESSED_UNTIMED_TRACE_KEY = "отход-работа";
   private static final double FLEE_OPPORTUNISTIC_CHEST_RADIUS = 20.0;
   private static final String FLEE_OPPORTUNISTIC_CHEST_TRACE_KEY = "отход-проверка";
   private static final double FLEE_FALLBACK_ANGLE_PI = Math.PI;
   private static final double FLEE_FALLBACK_FULL_TURN_FACTOR = 2.0;
   private static final double FLEE_FALLBACK_X_RADIUS = 8.0;
   private static final double FLEE_FALLBACK_Z_RADIUS = 8.0;
   private static final String FLEE_WANDER_TRACE_KEY = "отход";
   private static final String FLEE_WANDER_MESSAGE = "в кт — хожу точками подальше от игроков";
   private static final double WAITING_WANDER_INTERVAL_MILLIS = 700.0;
   private static final String WAITING_WANDER_LABEL = "тур-гуляю";
   private static final String WAITING_WANDER_MESSAGE = "жду таймер — хожу рядом, а не стою";
   private static final double HORIZONTAL_NORMALIZE_MIN_LENGTH = 1.0E-4;
   private static final long IDLE_BREAK_BASE_INTERVAL_MILLIS = 180000L;
   private static final double IDLE_BREAK_INTERVAL_JITTER_MILLIS = 60000.0;
   private static final double IDLE_BREAK_NEAR_CHEST_SKIP_DISTANCE = 10.0;
   private static final long IDLE_BREAK_NEAR_TIMER_SKIP_MILLIS = 10000L;
   private static final long IDLE_BREAK_BASE_DURATION_MILLIS = 1200L;
   private static final double IDLE_BREAK_DURATION_JITTER_MILLIS = 1400.0;
   private static final double IDLE_BREAK_LOOK_AROUND_CHANCE = 0.4;
   private static final float IDLE_BREAK_BASE_YAW_DEGREES = 60.0F;
   private static final float IDLE_BREAK_YAW_JITTER_DEGREES = 90.0F;
   private static final float IDLE_BREAK_BASE_PITCH_DEGREES = -8.0F;
   private static final float IDLE_BREAK_PITCH_JITTER_DEGREES = 20.0F;
   private static final double IDLE_BREAK_LOOK_DISTANCE = 8.0;
   private static final double ARRIVAL_WANDER_RANDOM_THRESHOLD = 0.2;
   private static final double ARRIVAL_WANDER_ANGLE_PI = Math.PI;
   private static final double ARRIVAL_WANDER_ANGLE_FULL_TURN_FACTOR = 2.0;
   private static final double ARRIVAL_WANDER_BASE_RADIUS = 1.2;
   private static final double ARRIVAL_WANDER_RADIUS_JITTER = 1.8;
   private static final double TIMED_CHEST_DETOUR_MILLIS_PER_SECOND = 1000.0;
   private static final long TIMED_DETOUR_FAILED_PATH_MILLIS = 150L;
   private static final double TIMED_DETOUR_FAR_DISTANCE_SQUARED = 36.0;
   private static final long TIMED_DETOUR_FAILED_BLACKLIST_MILLIS = 120000L;
   private static final long TIMED_DETOUR_REUSE_MILLIS = 60000L;
   private static final double TIMED_DETOUR_ARRIVAL_DISTANCE = 6.0;
   private static final long TIMED_DETOUR_READ_BLACKLIST_MILLIS = 20000L;
   private static final double TIMED_DETOUR_REUSE_TIME_MARGIN_SECONDS = 3.0;
   private static final double INITIAL_TIMED_DETOUR_SCORE = Double.MAX_VALUE;
   private static final double TIMED_DETOUR_MIN_DISTANCE = 6.0;
   private static final double TIMED_DETOUR_TIME_MARGIN_SECONDS = 3.0;
   private static final double TIMED_DETOUR_HEADING_MIN_DISTANCE = 0.5;
   private static final long GROUND_DROP_STAND_RETRY_MILLIS = 2000L;
   private static final double BETWEEN_POSITIONS_MILLIS_PER_SECOND = 1.3;
   private static final double BETWEEN_POSITIONS_BLOCKS_PER_SECOND = 4.3;
   private static final long GROUND_DROP_CACHE_MILLIS = 15000L;
   private static final double INITIAL_GROUND_DROP_SCORE = Double.MAX_VALUE;
   private static final double GROUND_DROP_SEARCH_RADIUS = 32.0;
   private static final double GROUND_DROP_PLAYER_EXCLUSION_RADIUS = 16.0;
   private static final double GROUND_DROP_ALIGNMENT_MIN_HORIZONTAL_DISTANCE = 0.5;
   private static final double NEARBY_VALUABLE_DROP_DISTANCE_SQUARED = 4.0;
   private static final double INITIAL_HORIZONTAL_FOREIGN_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final double CHEST_PLAYER_EXCLUSION_DISTANCE_SQUARED = 144.0;
   private static final double INITIAL_FORWARD_UNCONFIRMED_CHEST_SCORE = Double.MAX_VALUE;
   private static final double FORWARD_CHEST_ALIGNMENT_MIN_DISTANCE = 0.5;
   private static final double FORWARD_CHEST_MIN_ALIGNMENT = -0.2;
   private static final double INITIAL_UNCONFIRMED_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long INITIAL_OLDEST_CHEST_TIMER_MESSAGE_MILLIS = Long.MAX_VALUE;
   private static final double STALE_CHEST_TIMER_MIN_DISTANCE_SQUARED = 36.0;
   private static final long STALE_CHEST_TIMER_MESSAGE_MIN_AGE_MILLIS = 20000L;
   private static final String CHEST_OBSERVATION_MODE_VALUE = "Warden";
   private static final double CHEST_READINESS_OBSERVATION_RADIUS = 16.0;
   private static final double FARM_SPOT_NEAR_DISTANCE_SQUARED = 25600.0;
   private static final double FARM_SPOT_NEAR_HEIGHT = 20.0;
   private static final String HOME_SPOT_CHECK_MODE_VALUE = "Warden";
   private static final double READY_CHEST_DWELL_MAX_DISTANCE_SQUARED = 144.0;
   private static final long READY_CHEST_DWELL_MIN_MILLIS = 2500L;
   private static final long READY_CHEST_TIMER_MESSAGE_MIN_AGE_MILLIS = 2500L;
   private static final long RECENT_CHEST_TIMER_MESSAGE_WINDOW_MILLIS = 1500L;
   private static final double BEFORE_SAVE_READY_CHEST_RADIUS = 12.0;
   private static final long BEFORE_SAVE_TIMED_CHEST_MAX_SECONDS = 3L;
   private static final double BEFORE_SAVE_TIMED_CHEST_RADIUS = 20.0;
   private static final long BEFORE_SAVE_CHEST_MILLIS_PER_SECOND = 1000L;
   private static final double BEFORE_SAVE_TRAVEL_BLOCKS_PER_SECOND = 4.3;
   private static final double TARGET_WARDEN_EXCLUSION_DISTANCE_SQUARED = 784.0;
   private static final double INITIAL_LOOT_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_LOOT_WARDEN_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_CLOSE_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final double INITIAL_CLOSE_WARDEN_DISTANCE = Double.MAX_VALUE;
   private static final double WANDER_PLAYER_SCAN_DISTANCE_SQUARED = 2304.0;
   private static final double WANDER_WARDEN_SCAN_DISTANCE_SQUARED = 784.0;
   private static final double INITIAL_NEAREST_WANDER_THREAT_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double WANDER_HEADING_JITTER_RANGE_FACTOR = 2.0;
   private static final double WANDER_HEADING_JITTER_RADIANS = 0.45;
   private static final double INITIAL_FORWARD_WANDER_SCORE = -1.0;
   private static final double INITIAL_FALLBACK_WANDER_SCORE = -1.0;
   private static final double THREAT_WANDER_ANGLE_PI = Math.PI;
   private static final double THREAT_WANDER_ANGLE_FULL_TURN_FACTOR = 2.0;
   private static final double THREAT_WANDER_BASE_RADIUS = 12.0;
   private static final double THREAT_WANDER_RADIUS_JITTER = 10.0;
   private static final double INITIAL_WANDER_CANDIDATE_THREAT_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double WANDER_ALIGNMENT_MIN_HORIZONTAL_DISTANCE = 0.01;
   private static final double WANDER_BACKWARDS_ALIGNMENT_THRESHOLD = -0.2;
   private static final double UNREACHABLE_WANDER_SCORE_MULTIPLIER = 0.2;
   private static final double END_WANDER_CENTER_X_OFFSET = 0.5;
   private static final double END_WANDER_CENTER_Z_OFFSET = 0.5;
   private static final double END_WANDER_CENTER_PENALTY_DISTANCE_SQUARED = 3600.0;
   private static final double END_OUTWARD_WANDER_SCORE_MULTIPLIER = 0.03;
   private static final double CLEAR_EYE_RAY_TARGET_HEIGHT = 0.6;
   private static final String DEPOSIT_FOREIGN_MENU_TRACE_KEY = "окно";
   private static final String DEPOSIT_FOREIGN_MENU_MESSAGE = "открыто чужое окно — закрываю, это не мой сундук сейва";
   private static final String DEPOSIT_CLEAR_MENU_TRACE_KEY = "окно";
   private static final long DEPOSIT_CONTENT_SETTLE_MILLIS = 300L;
   private static final String DEPOSIT_FULL_FAILURE_TITLE = "Сундук сейва забит";
   private static final String DEPOSIT_OPTIONAL_SUPPLIES_SUFFIX = " (+сдать излишки)";
   private static final String DEPOSIT_FINISHED_BACK_MESSAGE = "бафов и моркови хватает — назад на фарм";
   private static final double DEPOSIT_TARGET_CHECK_INTERVAL_MILLIS = 200.0;
   private static final double DEPOSIT_CHEST_SEARCH_RADIUS = 4.0;
   private static final double MISSING_DEPOSIT_CHEST_RETRY_MILLIS = 20000.0;
   private static final String MISSING_DEPOSIT_CHEST_COMMAND = "§c[Лутер] Сундук сейва не прогрузился за 20 с — лут остаётся при мне";
   private static final String MISSING_DEPOSIT_CHEST_CAUSE = "сундука для сейва нет — возвращаюсь на фарм с лутом";
   private static final long DEPOSIT_INITIAL_ACTION_ELAPSED_MILLIS = 10000L;
   private static final double DEPOSIT_NEAR_CHEST_DISTANCE_SQUARED = 9.0;
   private static final String DEPOSIT_UNSTABLE_RAY_TRACE_KEY = "сундук-клик";
   private static final String DEPOSIT_UNSTABLE_RAY_MESSAGE = "луч на сундуке, но ещё не устоялся — жду";
   private static final String DEPOSIT_CLEAR_RAY_TRACE_KEY = "сундук-клик";
   private static final double DEPOSIT_CLICK_INTERVAL_MILLIS = 10000.0;
   private static final String DEPOSIT_TOO_MANY_CLICKS_CAUSE = "сундук сейва не открылся — возвращаюсь на фарм с лутом";
   private static final long DEPOSIT_RAY_MISSING_TIMEOUT_MILLIS = 8000L;
   private static final String DEPOSIT_TOO_MANY_APPROACHES_CAUSE = "сундук сейва не поймать прицелом — возвращаюсь на фарм с лутом";
   private static final double INITIAL_DEPOSIT_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double AIM_CACHE_EYE_DISTANCE_SQUARED = 0.25;
   private static final double AIM_SHAPE_BOUNDS_INFLATION = -0.06;
   private static final double AIM_FACE_FIRST_FRACTION = 0.5;
   private static final double AIM_FACE_SECOND_FRACTION = 0.22;
   private static final double AIM_FACE_THIRD_FRACTION = 0.78;
   private static final double AIM_FACE_MIN_RAY_LENGTH = 1.0E-4;
   private static final double AIM_FACE_RAY_EXTENSION = 0.25;
   private static final double TIMER_NAMEPLATE_SCAN_INTERVAL_MILLIS = 200.0;
   private static final double TIMER_NAMEPLATE_SCAN_PRIMARY_RADIUS = 12.0;
   private static final double TIMER_NAMEPLATE_SCAN_SECONDARY_RADIUS = 20.0;
   private static final double TIMER_NAMEPLATE_SCAN_RADIUS_PADDING = 12.0;
   private static final long TIMER_NAMEPLATE_SECONDS_PER_MINUTE = 60L;
   private static final String TIMER_NAMEPLATE_TRACE_FORMAT = "%02d:%02d";
   private static final long TIMER_NAMEPLATE_TRACE_SECONDS_PER_MINUTE = 60L;
   private static final long TIMER_NAMEPLATE_TRACE_SECONDS_MODULUS = 60L;
   private static final long TIMER_NAMEPLATE_MILLIS_PER_SECOND = 1000L;
   private static final double LOOT_CONTAINER_SCAN_INTERVAL_MILLIS = 2000.0;
   private static final long INITIAL_REACHABLE_CHEST_READY_AT_MILLIS = Long.MAX_VALUE;
   private static final long EXPIRED_CHEST_TIMER_MARGIN_MILLIS = 3000L;
   private static final double REACHABLE_CHEST_BLOCKS_PER_SECOND = 4.3;
   private static final double REACHABLE_CHEST_MILLIS_PER_SECOND = 1000.0;
   private static final double BLOCK_CENTER_DISTANCE_X_OFFSET = 0.5;
   private static final double BLOCK_CENTER_DISTANCE_Z_OFFSET = 0.5;
   private static final String COMBAT_CHEST_UNSAFE_TRACE_KEY = "кт-предел";
   private static final String COMBAT_CHEST_UNSAFE_MESSAGE = "кт-лут: сверх лимита рейса уже 2 — больше не беру, жду конца кт";
   private static final String COMBAT_CHEST_SAFE_CLEAR_TRACE_KEY = "кт-предел";
   private static final double COMBAT_READY_CHEST_RADIUS = 12.0;
   private static final String COMBAT_CHEST_MISSING_SUPPLY_TRACE_KEY = "кт-мало";
   private static final String COMBAT_CHEST_MISSING_SUPPLY_MESSAGE = "кт на исходе (≤ 12 с к моменту лута) — больше не беру, только сейв";
   private static final double COMBAT_TIMED_CHEST_RADIUS = 20.0;
   private static final double COMBAT_CHEST_ESTIMATE_MILLIS_PER_SECOND = 1000.0;
   private static final long COMBAT_CHEST_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final double COMBAT_CHEST_TRAVEL_BLOCKS_PER_SECOND = 4.3;
   private static final double INITIAL_OPPORTUNISTIC_CHEST_SCORE = Double.MAX_VALUE;
   private static final double OPPORTUNISTIC_CHEST_MIN_DISTANCE_SQUARED = 144.0;
   private static final long OPPORTUNISTIC_CHEST_TIMER_MESSAGE_COOLDOWN_MILLIS = 8000L;
   private static final double OPPORTUNISTIC_ALIGNMENT_MIN_HORIZONTAL_DISTANCE = 0.01;
   private static final double INITIAL_SETTLED_READY_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long SETTLED_READY_CHEST_BASE_DELAY_MILLIS = 2500L;
   private static final long INITIAL_UNVISITED_CHEST_REMAINING_MILLIS = Long.MAX_VALUE;
   private static final long UNVISITED_CHEST_MILLIS_PER_SECOND = 1000L;
   private static final long INITIAL_SOONEST_CHEST_REMAINING_MILLIS = Long.MAX_VALUE;
   private static final long SOONEST_CHEST_MILLIS_PER_SECOND = 1000L;
   private static final double LOOT_APPROACH_MILLIS_PER_SECOND = 1000.0;
   private static final long GROUND_DROP_CHEST_CHECK_RADIUS = 5L;
   private static final double GROUND_DROP_CHEST_NEAR_RADIUS = 10.0;
   private static final long RACE_OPENING_SOON_MILLIS = 8000L;
   private static final double INITIAL_UNTIMED_CHEST_SCORE = Double.MAX_VALUE;
   private static final double CHEST_ALIGNMENT_MIN_HORIZONTAL_DISTANCE = 0.5;
   private static final double RECENT_READY_CHEST_SCORE_MULTIPLIER = 0.6;
   private static final double RECENTLY_EXPIRED_CHEST_SCORE_MULTIPLIER = 0.7;
   private static final double MOVEMENT_DIRECTION_MIN_SPEED = 0.03;
   private static final double PATH_ESTIMATE_TICKS_PER_SECOND = 20.0;
   private static final double FALLBACK_TRAVEL_BLOCKS_PER_SECOND = 4.3;
   private static final double MISSING_SPEED_TRAVEL_MULTIPLIER = 1.4;
   private static final double REFILL_ESTIMATE_MILLIS_PER_SECOND = 1000.0;
   private static final double REFILL_TRAVEL_SAFETY_SECONDS = 3.0;
   private static final double HELD_SUPPLY_DRINK_ESTIMATE_SECONDS = 4.0;
   private static final double STORAGE_REFILL_ESTIMATE_SECONDS = 25.0;
   private static final double REFILL_DEPARTURE_SAFETY_SECONDS = 3.0;
   private static final double LOOTER_MOB_AVOIDANCE_COEFFICIENT = 2.5;
   private static final double LOOTER_JUMP_PENALTY = 2.0;
   private static final double LOOTER_PATH_COST_HEURISTIC = 4.5;
   private static final double LOOTER_SMOOTH_LOOK_SPEED = 0.85;
   private static final String PATH_REQUEST_ROTATION_BUSY_TRACE_KEY = "путь-наводка";
   private static final String PATH_REQUEST_ROTATION_BUSY_MESSAGE = "путь не ставлю: доводится наводка";
   private static final String PATH_REQUEST_CLEAR_ROTATION_TRACE_KEY = "путь-наводка";
   private static final String PATH_REQUEST_NO_BARITONE_TRACE_KEY = "путь-баритон";
   private static final String PATH_REQUEST_NO_BARITONE_MESSAGE = "путь не ставлю: у аккаунта нет своего Baritone";
   private static final String PATH_REQUEST_CLEAR_BARITONE_TRACE_KEY = "путь-баритон";
   private static final String DIAGNOSTIC_INVENTORY_MENU_LABEL = "нет";
   private static final String DIAGNOSTIC_FOREIGN_MENU_LABEL = "да";
   private static final String DIAGNOSTIC_NO_RAY_LABEL = "ничего в досягаемости";
   private static final String DIAGNOSTIC_RAY_DISTANCE_FORMAT = "%.2f";
   private static final String DIAGNOSTIC_CONTAINER_DISTANCE_LABEL = " (";
   private static final String DIAGNOSTIC_CONTAINER_DISTANCE_FORMAT = "%.1f";
   private static final String DIAGNOSTIC_CONTAINER_SEPARATOR = "бл) ";
   private static final String DIAGNOSTIC_NO_NEARBY_CONTAINER_LABEL = "нет";
   private static final String DIAGNOSTIC_NO_SUPPLY_TARGET_LABEL = "-";
   private static final String DIAGNOSTIC_NO_DEPOSIT_TARGET_LABEL = "-";
   private static final String DIAGNOSTIC_NO_LOOT_TARGET_LABEL = "-";
   private static final String BLOCK_DESCRIPTION_FAILURE_LABEL = "?";
   private static final String NULL_POSITION_LABEL = "-";
   private static final String VECTOR_TRACE_FORMAT = "%.2f/%.2f/%.2f";
   private static final long STALLED_MOVEMENT_CANCEL_COOLDOWN_MILLIS = 2000L;
   private static final long PERIODIC_PATH_CANCEL_INTERVAL_MILLIS = 1000L;
   private static final String PERIODIC_PATH_CANCEL_TRACE_KEY = "еда-путь";
   private static final String PERIODIC_PATH_CANCEL_MESSAGE = "ем/пью — гашу путь Baritone, чтобы не сбить использование";
   private static final float LOW_HEALTH_EATING_THRESHOLD = 15.0F;
   private static final String SPEED_TWO_POTION_NAME_FRAGMENT = "скорост";
   private static final String INVISIBILITY_POTION_NAME_FRAGMENT = "невидим";
   private static final String WARDEN_SPOT_CHECK_MODE_VALUE = "Warden";
   private static final String WARDEN_SPOT_CHECK_TRACE_KEY = "место";
   private static final String VALID_WARDEN_SPOT_LABEL = "ГОРОД";
   private static final String INVALID_WARDEN_SPOT_LABEL = "НЕ ГОРОД";
   private static final String COPPER_SPOT_CHECK_TRACE_KEY = "место";
   private static final String VALID_COPPER_SPOT_LABEL = "ФЕРМА";
   private static final String INVALID_COPPER_SPOT_LABEL = "НЕ ФЕРМА";
   private static final String UNSUPPORTED_SPOT_CHECK_TRACE_KEY = "режим";
   private static final String COPPER_BLOCK_FRAGMENT = "copper";
   private static final String COPPER_ORE_EXCLUSION_FRAGMENT = "ore";
   private static final String OXIDIZED_COPPER_FRAGMENT = "oxidized";
   private static final String WARDEN_LOCATION_MODE_VALUE = "Warden";
   private static final String WARDEN_LOCATION_DESCRIPTION = "в городе вардена";
   private static final String COPPER_LOCATION_MODE_VALUE = "Medniy";
   private static final String COPPER_LOCATION_DESCRIPTION = "на медной ферме";
   private static final String END_LOCATION_DESCRIPTION = "в энде";
   private static final String INITIAL_SPOT_SCAN_BIOME_LABEL = "?";
   private static final String UNKNOWN_SPOT_SCAN_BIOME_LABEL = "без ключа";
   private static final String WARDEN_FARM_BIOME_ID = "minecraft:deep_dark";
   private static final double INITIAL_NEAREST_SHRIEKER_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long AIM_STOP_SETTLED_DELAY_MILLIS = 150L;
   private static final long AIM_STOP_MAX_WAIT_MILLIS = 2000L;
   private static final long AIM_STOP_ACTION_TIMER_ELAPSED_MILLIS = 10000L;
   private static final double GLASS_BOTTLE_MOVE_INTERVAL_MILLIS = 250.0;
   private static final String GLASS_BOTTLE_MERGE_MESSAGE = "бутылки — к стопке в рюкзаке";
   private static final double FREE_HAND_SWAP_INTERVAL_MILLIS = 250.0;
   private static final double UNSAFE_HAND_SWAP_INTERVAL_MILLIS = 250.0;
   private static final String SAFE_HOTBAR_SELECTION_TRACE_KEY = "рука";
   private static final String CLICK_CHEST_TRACE_LABEL = "клик-по-блоку";
   private static final String ACCEPTED_CHEST_CLICK_LABEL = "принят";
   private static final String MISSED_CHEST_CLICK_LABEL = "мимо";
   private static final long AIMED_BLOCK_STABILITY_MILLIS = 100L;
   private static final double CONTAINER_MENU_TARGET_REACH_DISTANCE_SQUARED = 25.0;
   private static final String UNSAVED_VALUABLES_TRIP_SUFFIX = "; лут в карманах — на сейв ради него снова не раньше чем через 5 мин или после нового лута";
   private static final long ESCAPE_PHASE_TIMEOUT_MILLIS = 360000L;
   private static final long STORAGE_PHASE_TIMEOUT_MILLIS = 90000L;
   private static final long LOOT_PHASE_TIMEOUT_MILLIS = 90000L;
   private static final long RACE_PHASE_TIMEOUT_MILLIS = 180000L;
   private static final long DRINK_PHASE_TIMEOUT_MILLIS = 90000L;
   private static final long END_TRAVEL_PHASE_TIMEOUT_MILLIS = 180000L;
   private static final long JOIN_PHASE_TIMEOUT_MILLIS = 300000L;
   private static final long PHASE_TIMEOUT_TRACE_MILLIS_PER_SECOND = 1000L;
   private static final String TIMEOUT_TOUR_RECOVERY_MODE_VALUE = "Warden";
   private static final String WORLD_CHANGE_CHEST_TRACE_KEY = "мир-готов";
   private static final long UNKNOWN_RESTORED_CHEST_TIMER_SENTINEL = -1L;
   private static final String CHEST_MEMORY_PRUNE_TRACE_KEY = "база";
   private static final double INITIAL_RECENTLY_READY_CHEST_SCORE = Double.MAX_VALUE;
   private static final double RECENTLY_EXPIRED_CHEST_TRAVEL_MULTIPLIER = 1.25;
   private static final double INITIAL_UNTIMED_AROUND_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double UNTIMED_AROUND_CHEST_MIN_DISTANCE_SQUARED = 36.0;
   private static final double LOOT_APPROACH_IGNORE_THREATS_DISTANCE_SQUARED = 100.0;
   private static final String THREAT_AVOIDANCE_MODE_VALUE = "Warden";
   private static final double WARDEN_AVOIDANCE_SCAN_DISTANCE_SQUARED = 1600.0;
   private static final double ANGRY_WARDEN_AVOIDANCE_COEFFICIENT = 12.0;
   private static final double CALM_WARDEN_AVOIDANCE_COEFFICIENT = 3.0;
   private static final String EMERGENCY_SAVE_SERVER_NAME = "Warden";
   private static final long EMERGENCY_SAVE_JOIN_RETRY_MILLIS = 4000L;
   private static final String EMERGENCY_SAVE_REPEAT_JOIN_MESSAGE = "мир не сменился — повторяю /an на сейв на бегу";
   private static final double WORKFLOW_PULSE_INTERVAL_MILLIS = 2000.0;
   private static final String NO_PULSE_TARGET_LABEL = "-";
   private static final String NO_PULSE_CHEST_TIMER_LABEL = "-";
   private static final long PULSE_CHEST_MILLIS_PER_SECOND = 1000L;
   private static final long PULSE_FARM_MILLIS_PER_MINUTE = 60000L;
   private static final String EMPTY_MAIN_HAND_LABEL = "пусто";
   private static final long INFINITE_ACTIVE_EFFECT_SECONDS = 9999L;
   private static final double TRIANGULAR_RANDOM_SAMPLE_DIVISOR = 2.0;
   private static final long MONOTONIC_NANOS_PER_MILLISECOND = 1000000L;
   private static final String DEFAULT_SESSION_ACCOUNT_LABEL = "я";
   private static final String CHECK_PHASE_STATUS = "слежу за бафами";
   private static final String CALM_PHASE_STATUS = "жду выхода из кт";
   private static final String RESTOCK_PHASE_STATUS = "беру из бочки";
   private static final String BACK_PHASE_STATUS = "возврат на фарм";
   private static final String DRINK_PHASE_STATUS = "пью бафы";
   private static final String RUSH_PHASE_STATUS = "бегу к сундуку";
   private static final String LOOT_PHASE_STATUS = "лутаю сундук";
   private static final String FLEE_PHASE_STATUS = "ухожу с лутом (кт)";
   private static final String DEPOSIT_PHASE_STATUS = "складываю лут";
   private static final String END_JUMP_PHASE_STATUS = "прыгаю в портал";
   private static final String END_RUN_PHASE_STATUS = "Энд: бегу к центру";
   private static final String END_DIVE_PHASE_STATUS = "Энд: ныряю в дыру";
   private static final String COPPER_POTS_STATUS_PREFIX = "медь";
   private static final String END_POTS_STATUS_PREFIX = "Энд";
   private static final String HUB_PHASE_STATUS = "жду в хабе";
   private static final String UNAVAILABLE_SESSION_STATUS = "нет данных";
   private static final long OLD_CHEST_MEMORY_PRUNE_MILLIS = 600000L;
   private static final String CHEST_CONTENT_DESCRIPTION_SEPARATOR = ", ";
   private static final String CHEST_CONTENT_COUNT_SEPARATOR = "» ×";
   private static final String BRUSHED_SAND_END_MODE = "End";
   private static final String POTS_END_MODE = "End";
   private static final String CHESTS_WARDEN_MODE = "Warden";
   private static final String TIMER_HUD_WARDEN_MODE = "Warden";
   private static final String CHEST_TIMER_REGEX = "(\\d{1,2}):(\\d{2})";
   private static final double END_CENTER_X = 0.5;
   private static final double END_CENTER_Z = 0.5;

   private void tickStuckMovement() {
      if (mc.player.onClimbable()) {
         this.state.lastProgressPosition = null;
         this.setForcedSneaking(false);
      } else {
         IBaritone baritone = this.getSessionBaritone();
         if (baritone != null) {
            boolean pathingActive;
            try {
               pathingActive = baritone.getPathingBehavior().isPathing()
                  || baritone.getPathingBehavior().hasPath();
            } catch (Throwable pathStatusFailure) {
               pathingActive = false;
            }

            long nowMillis = monotonicTimeMillis();
            Vec3 position = mc.player.position();
            boolean madeProgress = this.state.lastProgressPosition == null || position.distanceToSqr(this.state.lastProgressPosition) > PROGRESS_DISTANCE_SQUARED;
            if (this.state.stuckPushGuard.shouldPush(nowMillis, madeProgress, mc.player.horizontalCollision, pathingActive)) {
               this.state.lastProgressPosition = null;
               this.setForcedSneaking(false);
               if (this.state.stuckPushGuard.shouldJump()) {
                  this.state.jumpPulse = true;
                  this.setBaritoneInputForced(Input.JUMP, true);
                  this.traceLooterMessage(SECOND_COLLISION_JUMP_MESSAGE);
               } else {
                  this.cancelAllPathing();
                  this.state.lastPathRequestedAtMillis = 0L;
                  this.state.lastLootPathRequestedAtMillis = 0L;
                  this.traceLooterMessage(COLLISION_REPATH_MESSAGE);
               }
            } else if (!pathingActive) {
               this.state.lastProgressPosition = null;
               this.setForcedSneaking(false);
            } else if (madeProgress) {
               this.state.lastProgressPosition = position;
               this.state.lastProgressAtMillis = nowMillis;
               if (this.state.forcedSneaking && nowMillis - this.state.sneakStartedAtMillis > UNSNEAK_AFTER_PROGRESS_MILLIS) {
                  this.setForcedSneaking(false);
               }
            } else {
               if (!this.state.forcedSneaking && nowMillis - this.state.lastProgressAtMillis > LOW_CEILING_SNEAK_DELAY_MILLIS && !mc.player.horizontalCollision && this.hasLowCeilingNearby()) {
                  this.setForcedSneaking(true);
                  this.traceLooterMessage(LOW_CEILING_SNEAK_MESSAGE);
               }
            }
         }
      }
   }

   private boolean ensureMovementStoppedForAim() {
      if (MovementDirectionUtils.isMoving()) {
         this.cancelAllPathing();
         if (!this.state.waitingForAimStop) {
            this.state.waitingForAimStop = true;
            this.state.aimStopStartedAtMillis = monotonicTimeMillis();
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean isManagedBotPlayer(Player player) {
      if (player == null) {
         return false;
      }

      try {
         String playerName = player.getGameProfile().getName();
         if (playerName == null) {
            return false;
         }

         for (BotSession session : BotSessionManager.getInstance().getSessions()) {
            if (playerName.equalsIgnoreCase(session.getNickname())) {
               return true;
            }
         }
      } catch (Throwable profileReadFailure) {
      }

      return false;
   }

   private BlockPos findLootDepositChest(double radius) {
      BlockPos bestPosition = null;
      double bestDistanceSquared = INITIAL_DEPOSIT_CHEST_DISTANCE_SQUARED;
      boolean bestHasHopper = false;
      BlockPos playerPosition = mc.player.blockPosition();
      int scanRadius = (int)Math.ceil(radius);

      for (int offsetX = -scanRadius; offsetX <= scanRadius; offsetX++) {
         for (int offsetY = -scanRadius;
            offsetY <= scanRadius;
            offsetY++
         ) {
            for (int offsetZ = -scanRadius;
               offsetZ <= scanRadius;
               offsetZ++
            ) {
               BlockPos candidatePosition = playerPosition.offset(
                  offsetX, offsetY, offsetZ
               );
               if (mc.level.getBlockState(candidatePosition).getBlock() instanceof ChestBlock
                  && !sg.StorageTargetSearch.isSignStorage(mc.level, candidatePosition)
                  && !sg.StorageTargetSearch.isSameContainer(mc.level, this.state.supplyContainerPosition, candidatePosition)
                  && !sg.StorageTargetSearch.isSameContainer(mc.level, candidatePosition, this.state.supplyContainerPosition)
                  && this.hasClearBlockLineOfSight(candidatePosition)) {
                  boolean hasHopper = sg.StorageTargetSearch.hasHopperUnderEitherHalf(mc.level, candidatePosition);
                  double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(candidatePosition));
                  if ((!bestHasHopper || hasHopper)
                     && (hasHopper && !bestHasHopper || distanceSquared < bestDistanceSquared)) {
                     bestHasHopper = hasHopper;
                     bestDistanceSquared = distanceSquared;
                     bestPosition = candidatePosition;
                  }
               }
            }
         }
      }

      return bestPosition;
   }

   private boolean isBaritonePathing() {
      try {
         IBaritone baritone = this.getSessionBaritone();
         return baritone != null
            && (baritone.getPathingBehavior().isPathing() || baritone.getPathingBehavior().hasPath());
      } catch (Throwable pathStatusFailure) {
         return false;
      }
   }

   private boolean hasValuableDropNear(BlockPos position) {
      Vec3 center = Vec3.atCenterOf(position);

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof ItemEntity dropEntity
            && !(dropEntity.position().distanceToSqr(center) > NEARBY_VALUABLE_DROP_DISTANCE_SQUARED)) {
            ItemStack stack = dropEntity.getItem();
            if (!stack.isEmpty() && this.isLootStackSelected(stack) && !this.isRequiredSupplyStack(stack)) {
               return true;
            }
         }
      }

      return false;
   }

   private BlockPos findChestStandPosition(BlockPos chestPosition) {
      for (int[] cell : AutoLooterPolicy.findChestInteractionCells(
         this.cells,
         chestPosition.getX(),
         chestPosition.getY(),
         chestPosition.getZ(),
         mc.player.getX(),
         mc.player.getY(),
         mc.player.getZ()
      )) {
         BlockPos candidatePosition = new BlockPos(cell[0], cell[1], cell[2]);
         if (!this.state.rejectedChestStandPositions.contains(candidatePosition)) {
            Vec3 eyePosition = new Vec3(
               cell[0] + CHEST_STAND_SAMPLE_CENTER_X, cell[1] + CHEST_STAND_SAMPLE_EYE_HEIGHT, cell[2] + CHEST_STAND_SAMPLE_CENTER_Z
            );
            BlockHitResult rayHit = mc.level
               .clip(
                  new ClipContext(
                     eyePosition, Vec3.atCenterOf(chestPosition), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player
                  )
               );
            if (rayHit.getType() != HitResult.Type.BLOCK
               || sg.StorageTargetSearch.isSameContainer(mc.level, chestPosition, rayHit.getBlockPos())) {
               return candidatePosition;
            }
         }
      }

      return null;
   }

   private void updateLastMovementTime() {
      if (MovementDirectionUtils.isMoving()) {
         this.state.lastMovementAtMillis = monotonicTimeMillis();
      }
   }

   private void tickChestRace() {
      if (this.prepareActiveLootTick()) {
         this.scanChestTimerNameplates();
         BlockPos chestPosition = this.state.raceChestPosition;
         if (chestPosition == null) {
            this.state.phase = AutoLooter.Phase.TOUR;
         } else if (!this.abortTargetToSaveAfterCombatExpired(chestPosition, RACE_SAVE_ABORT_LABEL)) {
            AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(chestPosition);
            long remainingMillis = chestInfo != null && chestInfo.readyAtMillis > 0L
               ? chestInfo.readyAtMillis - monotonicTimeMillis()
               : (this.state.raceExpectedReadyAtMillis != 0L ? this.state.raceExpectedReadyAtMillis - monotonicTimeMillis() : 0L);
            if (!(mc.player.containerMenu instanceof ChestMenu) && this.isChestCovered(chestPosition)) {
               this.abandonChestRace(chestPosition, RACE_CHEST_COVERED_MESSAGE);
            } else {
               if (remainingMillis > OPPORTUNISTIC_LOOT_MIN_REMAINING_MILLIS && !this.state.postLootReopen && this.hasRemainingChestLootCapacity()) {
                  BlockPos opportunisticPosition = this.findNearbyReadyChest();
                  if (opportunisticPosition == null) {
                     opportunisticPosition = this.findReadyChestDetourBeforeRace(chestPosition, remainingMillis);
                  }

                  if (opportunisticPosition != null && !opportunisticPosition.equals(chestPosition)) {
                     this.traceLooterMessage(
                        "попутный лут: "
                           + opportunisticPosition.getX()
                           + " "
                           + opportunisticPosition.getY()
                           + " "
                           + opportunisticPosition.getZ()
                           + ", потом обратно к "
                           + chestPosition.getX()
                           + " "
                           + chestPosition.getZ()
                     );
                     this.beginChestLoot(opportunisticPosition);
                     this.state.raceExpectedReadyAtMillis = 0L;
                     this.state.returnRaceChestPosition = chestPosition;
                     return;
                  }

                  if (remainingMillis > EARLIER_TIMER_DETOUR_MIN_REMAINING_MILLIS) {
                     BlockPos earlierTimedPosition = this.findSoonestTimedChestWithin(Math.min(remainingMillis / EARLIER_TIMER_DETOUR_MILLIS_PER_SECOND - EARLIER_TIMER_DETOUR_SAFETY_SECONDS, EARLIER_TIMER_DETOUR_MAX_SECONDS), EARLIER_TIMER_DETOUR_RADIUS);
                     long earlierRemainingMillis = earlierTimedPosition == null ? 0L : this.state.chestInfos.get(earlierTimedPosition).readyAtMillis - monotonicTimeMillis();
                     double earlierDistance = earlierTimedPosition == null
                        ? 0.0
                        : Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(earlierTimedPosition)));
                     if (earlierTimedPosition != null
                        && !earlierTimedPosition.equals(chestPosition)
                        && AutoLooterPolicy.canReachBeforeOpening(
                           earlierDistance, earlierTimedPosition.getY() - mc.player.getBlockY(), earlierRemainingMillis, EARLIER_TIMER_TRAVEL_BLOCKS_PER_SECOND
                        )) {
                        this.traceLooterMessage("по дороге сундук с меньшим таймером (" + earlierRemainingMillis / EARLIER_TIMER_TRACE_MILLIS_PER_SECOND + " сек) — сперва он, потом обратно");
                        this.beginTimedChestRace(earlierTimedPosition, earlierRemainingMillis, earlierDistance / EARLIER_TIMER_ESTIMATE_BLOCKS_PER_SECOND);
                        this.state.returnRaceChestPosition = chestPosition;
                        return;
                     }
                  }
               }

               double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition)));
               boolean matchingChestWindow = this.isChestWithinInteractionReach(chestPosition, distance);
               if (!(mc.player.containerMenu instanceof ChestMenu) && remainingMillis > this.state.raceInitialRemainingSeconds * RACE_INITIAL_TIMER_MILLIS_PER_SECOND + RACE_TIMER_RESET_MARGIN_MILLIS) {
                  if (distance <= RACE_TIMER_RESET_NEAR_DISTANCE) {
                     this.traceLooterMessage(RACE_TIMER_RESET_NEAR_MESSAGE);
                     this.beginChestLoot(chestPosition);
                  } else {
                     this.traceLooterMessage("сундук перехватили (таймер снова " + remainingMillis / RACE_RESET_TRACE_MILLIS_PER_SECOND + " сек)");
                     this.cancelAllPathing();
                     this.state.raceChestPosition = null;
                     this.releaseChestAim();
                     this.state.phase = this.state.lootedChestCount >= this.getChestsPerSave() ? AutoLooter.Phase.FLEE : AutoLooter.Phase.TOUR;
                     this.state.wanderPathActive = false;
                  }
               } else if (this.state.arrivedBeforeReady && remainingMillis > RACE_ABORT_LONG_TIMER_MILLIS && !(mc.player.containerMenu instanceof ChestMenu)) {
                  this.traceLooterMessage("до открытия " + remainingMillis / RACE_LONG_TIMER_TRACE_MILLIS_PER_SECOND + " сек — это не забег, возвращаюсь в тур");
                  this.cancelAllPathing();
                  this.releaseSessionClaim(chestPosition);
                  this.state.raceChestPosition = null;
                  this.releaseChestAim();
                  this.state.phase = this.state.lootedChestCount >= this.getChestsPerSave() ? AutoLooter.Phase.FLEE : AutoLooter.Phase.TOUR;
                  this.state.wanderPathActive = false;
               } else if (this.state.arrivedBeforeReady) {
                  if (mc.player.containerMenu instanceof ChestMenu previewMenu) {
                     if (!matchingChestWindow) {
                        this.traceLooterMessage("окно открылось, но я в " + (int)distance + " бл — чужое, закрываю");
                        mc.player.closeContainer();
                     } else {
                        long previewNowMillis = monotonicTimeMillis();
                        if (this.state.containerWindowOpenedAtMillis == 0L) {
                           this.state.containerWindowOpenedAtMillis = previewNowMillis;
                           this.state.lastRaceChestClickAtMillis = 0L;
                        }

                        String contentsFingerprint = this.fingerprintChestContents(previewMenu);
                        if (!contentsFingerprint.isEmpty() || previewNowMillis - this.state.containerWindowOpenedAtMillis >= PREVIEW_CONTENT_SETTLE_MILLIS) {
                           if (remainingMillis > 0L) {
                              this.state.previewContentsFingerprint = contentsFingerprint;
                              this.traceLooterMessage("предпросмотр (" + this.formatRelativeMillis(remainingMillis) + "): " + (contentsFingerprint.isEmpty() ? EMPTY_PREVIEW_LABEL : CAPTURED_PREVIEW_LABEL));
                              mc.player.closeContainer();
                              this.state.containerWindowOpenedAtMillis = 0L;
                           } else {
                              boolean contentsChanged = !contentsFingerprint.isEmpty()
                                 && (this.state.previewContentsFingerprint == null || !contentsFingerprint.equals(this.state.previewContentsFingerprint));
                              if (contentsChanged) {
                                 this.state.containerWindowOpenedAtMillis = 0L;
                                 this.traceLooterMessage("лут ОБНОВИЛСЯ (" + this.formatRelativeMillis(remainingMillis) + ") — лутаю");
                                 this.beginChestLoot(chestPosition);
                              } else {
                                 boolean openLoopExpired = this.state.firstPostReadyOpenAtMillis != 0L
                                    && previewNowMillis - this.state.firstPostReadyOpenAtMillis > AutoLooterPolicy.getLootRefreshTimeout(this.getClampedLatencyMillis());
                                 if (!openLoopExpired && remainingMillis > UNCHANGED_PREVIEW_RETRY_CUTOFF_MILLIS) {
                                    this.traceLooterMessage("лут не обновился (" + this.formatRelativeMillis(remainingMillis) + ") — закрываю, пробую снова");
                                    mc.player.closeContainer();
                                    this.state.containerWindowOpenedAtMillis = 0L;
                                 } else {
                                    this.abandonChestRace(chestPosition, UNCHANGED_PREVIEW_OPEN_TIMEOUT_MESSAGE);
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     this.state.containerWindowOpenedAtMillis = 0L;
                     long retryNowMillis = monotonicTimeMillis();
                     if (this.state.postLootReopen && remainingMillis < POST_LOOT_REOPEN_CUTOFF_MILLIS) {
                        this.abandonChestRace(chestPosition, POST_LOOT_REOPEN_COMPLETE_MESSAGE);
                     } else {
                        boolean repeatedOpensExpired = this.state.firstPostReadyOpenAtMillis != 0L && retryNowMillis - this.state.firstPostReadyOpenAtMillis > AutoLooterPolicy.getLootRefreshTimeout(this.getClampedLatencyMillis());
                        if (!this.state.postLootReopen && repeatedOpensExpired) {
                           this.abandonChestRace(chestPosition, REPEATED_OPEN_TIMEOUT_MESSAGE);
                        } else if (!this.state.postLootReopen && this.state.firstPostReadyOpenAtMillis == 0L && remainingMillis < READY_WITHOUT_CLICK_CUTOFF_MILLIS) {
                           this.traceLooterMessage(READY_WITHOUT_CLICK_MESSAGE);
                           this.beginChestLoot(chestPosition);
                        } else if (remainingMillis > RACE_FINAL_APPROACH_MILLIS) {
                           this.state.waitingAtChest = false;
                           this.releaseChestAim();
                           if (remainingMillis > RACE_WALK_REPOSITION_MIN_MILLIS) {
                              if (this.shouldIgnoreThreatAvoidanceForLoot() || !this.handleNearbyWardenEvasion(chestPosition)) {
                                 if (this.state.carryingValuableLoot) {
                                    this.tickMovementAroundWaitingChest(chestPosition);
                                 } else {
                                    this.lookTowardChest(chestPosition, false);
                                 }
                              }
                           } else {
                              this.lookTowardChest(chestPosition, true);
                           }
                        } else {
                           boolean atStandingPosition = this.state.chestStandPosition != null
                              && matchingChestWindow
                              && mc.player.position().distanceToSqr(Vec3.atBottomCenterOf(this.state.chestStandPosition)) <= CHEST_STAND_ARRIVAL_DISTANCE_SQUARED;
                           if (!atStandingPosition && distance > (this.state.chestStandingPointFallback ? CHEST_FALLBACK_STAND_DISTANCE : CHEST_NORMAL_STAND_DISTANCE)) {
                              this.state.waitingAtChest = false;
                              this.releaseChestAim();
                              this.tickChestStandingPointApproach(chestPosition, distance, remainingMillis);
                           } else {
                              if (!this.state.waitingAtChest) {
                                 this.state.waitingAtChest = true;
                                 this.cancelAllPathing();
                                 this.traceLooterMessage(
                                    "встал у сундука: до нуля " + remainingMillis + " мс, дист " + String.format(RACE_STAND_DISTANCE_FORMAT, distance)
                                 );
                              }

                              if (distance <= RACE_AIM_START_DISTANCE) {
                                 if (!this.state.aimingAtInteractionTarget && MovementDirectionUtils.isMoving()) {
                                    this.traceChangedMessage(RACE_MOVEMENT_WAIT_LABEL, RACE_MOVEMENT_WAIT_MESSAGE);
                                    return;
                                 }

                                 if (!this.state.aimingAtInteractionTarget) {
                                    this.traceLooterMessage("наводка встала: до нуля " + remainingMillis + " мс");
                                 }

                                 this.state.aimingAtInteractionTarget = true;
                                 this.setLooterRotationOwnership(true);
                                 float aimAngle = this.rotateTowardTargetPosition(this.findVisibleBlockAimPoint(chestPosition));
                                 if (!matchingChestWindow) {
                                    this.traceChangedMessage(RACE_TOO_FAR_LABEL, "НЕ кликаю: далеко, " + String.format(RACE_TOO_FAR_DISTANCE_FORMAT, distance) + " бл (нужно ≤4)");
                                    return;
                                 }

                                 boolean rayOnChest = chestPosition.equals(this.getAimedLootContainer());
                                 if (!rayOnChest && aimAngle > RACE_MAX_CLICK_ANGLE) {
                                    this.traceChangedMessage(RACE_AIM_WAIT_LABEL, "НЕ кликаю: угол не доведён, " + (int)aimAngle + "°");
                                    return;
                                 }

                                 this.state.lastTraceMessages.remove(RACE_CLEAR_WAIT_LABEL);
                                 long clickNowMillis = monotonicTimeMillis();
                                 boolean clickIntervalReady = this.state.lastRaceChestClickAtMillis == 0L
                                    || clickNowMillis - this.state.lastRaceChestClickAtMillis > AutoLooterPolicy.getPreviewClickDelay(this.getClampedLatencyMillis());
                                 if (remainingMillis > 0L
                                    && remainingMillis <= AutoLooterPolicy.getPreviewWindow(this.getClampedLatencyMillis())
                                    && this.state.previewContentsFingerprint == null
                                    && clickIntervalReady
                                    && this.state.raceClickTimer.hasElapsedRandomized(PREVIEW_CLICK_BASE_MILLIS, PREVIEW_CLICK_JITTER_MILLIS)) {
                                    if (this.handleUnsafeHeldItemBeforeContainerOpen()) {
                                       return;
                                    }

                                    this.traceLooterMessage("клик-предпросмотр (" + this.formatRelativeMillis(remainingMillis) + ")");
                                    this.state.lastRaceChestClickAtMillis = clickNowMillis;
                                    this.clickChestTop(chestPosition, 0);
                                    return;
                                 }

                                 long delayedOpenMillis = AutoLooterPolicy.getLagAdjustedClickDelay(this.state.previewContentsFingerprint == null ? NO_PREVIEW_OPEN_DELAY_MILLIS : CAPTURED_PREVIEW_OPEN_DELAY_MILLIS, this.getClampedLatencyMillis());
                                 if (remainingMillis <= -delayedOpenMillis && clickIntervalReady && this.state.raceClickTimer.hasElapsed(READY_CLICK_INTERVAL_MILLIS, true)) {
                                    if (this.handleUnsafeHeldItemBeforeContainerOpen()) {
                                       return;
                                    }

                                    if (this.state.firstPostReadyOpenAtMillis == 0L) {
                                       this.state.firstPostReadyOpenAtMillis = clickNowMillis;
                                    }

                                    this.traceLooterMessage("клик по сундуку (" + this.formatRelativeMillis(remainingMillis) + ")");
                                    this.state.lastRaceChestClickAtMillis = clickNowMillis;
                                    this.clickChestTop(chestPosition, 0);
                                 }
                              }
                           }
                        }
                     }
                  }
               } else if (remainingMillis > 0L
                  && distance <= EARLY_ARRIVAL_DISTANCE
                  && AutoLooterPolicy.isNearbyHeight(mc.player.getBlockY(), chestPosition.getY())) {
                  this.state.arrivedBeforeReady = true;
                  this.state.phaseActionTimer.reset();
                  this.traceLooterMessage("добежал заранее — кружу у сундука, до открытия " + remainingMillis / EARLY_ARRIVAL_TRACE_MILLIS_PER_SECOND + " сек");
               } else if (this.shouldIgnoreThreatAvoidanceForLoot() || !this.handleNearbyWardenEvasion(chestPosition)) {
                  if (remainingMillis <= 0L && distance <= READY_CHEST_CLOSE_DISTANCE) {
                     this.traceLooterMessage(READY_CHEST_OPEN_MESSAGE);
                     this.beginChestLoot(chestPosition);
                  } else if (remainingMillis <= 0L) {
                     this.traceLooterMessage("сундук открылся, пока бегу (" + (int)distance + " бл) — иду лутать его как готовый");
                     this.beginChestLoot(chestPosition);
                  } else {
                     long pathNowMillis = monotonicTimeMillis();
                     long repathDelayMillis = this.isBaritonePathing() && this.hasMatchingBaritoneNearGoal(chestPosition, 1) ? ACTIVE_PATH_RETRY_MILLIS : IDLE_PATH_RETRY_MILLIS;
                     if (pathNowMillis - this.state.lastPathRequestedAtMillis > repathDelayMillis
                        && this.requestBaritoneNearPath(chestPosition, 1)) {
                        this.state.lastPathRequestedAtMillis = pathNowMillis;
                     }
                  }
               }
            }
         }
      }
   }

   private static sg.BotAccountConfig getCurrentBotAccountConfig() {
      try {
         String accountName = BotSessionManager.getInstance().getCurrentAccountName();
         return accountName == null ? null : sg.BotConfigStore.getInstance().find(accountName);
      } catch (Throwable configReadFailure) {
         return null;
      }
   }

   private void sendJoinAnarchy(int anarchy) {
      this.state.joinCommandSentAtMillis = monotonicTimeMillis();
      this.sendTrackedCommand("an" + anarchy);
   }

   private int countNearbyDecoratedPots() {
      BlockPos playerPosition = mc.player.blockPosition();
      int chunkX = mc.player.chunkPosition().x;
      int chunkZ = mc.player.chunkPosition().z;
      int chunkRadius = (int)Math.ceil(POT_SCAN_CHUNK_RADIUS) + 1;
      int potCount = 0;

      for (int scanChunkX = chunkX - chunkRadius;
         scanChunkX <= chunkX + chunkRadius;
         scanChunkX++
      ) {
         for (int scanChunkZ = chunkZ - chunkRadius;
            scanChunkZ <= chunkZ + chunkRadius;
            scanChunkZ++
         ) {
            LevelChunk chunk = mc.level.getChunkSource().getChunk(scanChunkX, scanChunkZ, false);
            if (chunk != null) {
               for (Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                  if (entry.getValue() instanceof DecoratedPotBlockEntity) {
                     BlockPos potPosition = entry.getKey();
                     if ((!this.isEndMode() || potPosition.getY() <= 71)
                        && Math.abs(potPosition.getY() - playerPosition.getY()) <= 7
                        && !(this.horizontalDistanceSquaredToBlockCenter(potPosition) > POT_SCAN_MAX_DISTANCE_SQUARED)) {
                        potCount++;
                     }
                  }
               }
            }
         }
      }

      return potCount;
   }

   private void tickEndPortalEntry() {
      if (this.state.jumpPulse) {
         this.state.jumpPulse = false;
         this.setBaritoneInputForced(Input.JUMP, false);
      }

      if (this.isInEndEnvironment()) {
         this.setUsingMainHandItem(false);
         this.traceLooterMessage(ENTERED_END_MESSAGE);
         this.beginEndFarming();
      } else {
         this.releaseExpiredAimStop();
         if (!this.hasInvisibilityOrGlowingEffect()) {
            if (this.hasInventoryStackMatching(this::isInvisibilityPotion)) {
               this.traceChangedMessage(PORTAL_INVISIBILITY_WAIT_LABEL, PORTAL_INVISIBILITY_WAIT_MESSAGE);
               if (this.ensureHeldStackMatches(this::isInvisibilityPotion)) {
                  this.useHeldItemSafely();
               }
            } else {
               this.setUsingMainHandItem(false);
               this.traceLooterMessage(PORTAL_MISSING_INVISIBILITY_MESSAGE);
               this.state.phase = AutoLooter.Phase.CHECK;
               this.state.environmentCheckTimer.reset();
            }
         } else {
            this.state.lastTraceMessages.remove(PORTAL_CLEAR_INVISIBILITY_WAIT_LABEL);
            if (!mc.player.isUsingItem()) {
               this.setUsingMainHandItem(false);
               this.freeMainHandIntoInventory();
               if (this.isInsideEndPortalOrGateway()) {
                  this.traceChangedMessage(INSIDE_END_PORTAL_WAIT_LABEL, INSIDE_END_PORTAL_WAIT_MESSAGE);
               } else {
                  this.state.lastTraceMessages.remove(PORTAL_CLEAR_WAIT_LABEL);
                  if (mc.player.onGround() && this.state.phaseActionTimer.hasElapsed(PORTAL_JUMP_INTERVAL_MILLIS, true)) {
                     this.state.jumpPulse = true;
                     this.setBaritoneInputForced(Input.JUMP, true);
                     this.traceLooterMessage(PORTAL_JUMP_MESSAGE);
                  }

                  if (monotonicTimeMillis() - this.state.phaseStartedAtMillis > PORTAL_JUMP_TIMEOUT_MILLIS) {
                     this.state.phase = AutoLooter.Phase.CHECK;
                     this.state.environmentCheckTimer.reset();
                     this.traceLooterMessage(PORTAL_JUMP_TIMEOUT_MESSAGE);
                  }
               }
            }
         }
      }
   }

   private double estimateTravelSeconds(BlockPos position) {
      IBaritone baritone = this.getSessionBaritone();
      if (baritone != null && position.equals(this.state.tourChestPosition)) {
         Optional<Double> estimatedTicks = baritone.getPathingBehavior().estimatedTicksToGoal();
         if (estimatedTicks.isPresent() && estimatedTicks.get() > 0.0) {
            return estimatedTicks.get() / PATH_ESTIMATE_TICKS_PER_SECOND;
         }
      }

      double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(position)));
      return distance * AutoLooterPolicy.getHeightTravelMultiplier(position.getY() - mc.player.getBlockY()) / FALLBACK_TRAVEL_BLOCKS_PER_SECOND * (this.hasMovementSpeedEffect() ? 1.0 : MISSING_SPEED_TRAVEL_MULTIPLIER);
   }

   private boolean isLootSaveAttemptDue() {
      return this.state.lastUnsuccessfulSaveAtMillis == 0L || this.state.lastValuableLootAtMillis > this.state.lastUnsuccessfulSaveAtMillis || monotonicTimeMillis() - this.state.lastUnsuccessfulSaveAtMillis > LOOT_SAVE_RETRY_COOLDOWN_MILLIS;
   }

   private boolean isTargetAnarchyReady(int targetAnarchy) {
      if (this.isEndMode() && targetAnarchy == this.getActiveFarmAnarchy() && this.isPlayerChunkLoaded() && this.isInEndEnvironment() && sg.InventorySnapshotRecovery.occupiedSlots(mc.player) > 1) {
         return true;
      } else if (this.getCurrentAnarchy() != targetAnarchy) {
         return false;
      } else if (!this.isPlayerChunkLoaded()) {
         return false;
      } else {
         return sg.InventorySnapshotRecovery.occupiedSlots(mc.player) > 1 ? true : monotonicTimeMillis() - this.state.changedLevelSeenAtMillis >= EMPTY_TARGET_WORLD_SETTLE_MILLIS;
      }
   }

   private void tickWaitingWander() {
      boolean movementAvailable = this.isMovementStalled() && !this.state.waitingForAimStop;
      if (this.state.wanderTargetPosition != null) {
         double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.wanderTargetPosition)));
         if (!AutoLooterPolicy.canAbandonApproach(monotonicTimeMillis() - this.state.wanderTargetStartedAtMillis, distance, movementAvailable, false)) {
            return;
         }
      } else if (!this.state.phaseActionTimer.hasElapsed(WAITING_WANDER_INTERVAL_MILLIS, true)) {
         return;
      }

      BlockPos nextPosition = this.chooseThreatAvoidingWanderPosition();
      if (nextPosition != null) {
         this.state.wanderTargetPosition = this.requestBaritoneNearPath(nextPosition, 3) ? nextPosition : null;
         this.state.wanderUntimedChestTarget = false;
         this.state.wanderTargetStartedAtMillis = monotonicTimeMillis();
         this.traceChangedMessage(WAITING_WANDER_LABEL, WAITING_WANDER_MESSAGE);
      }
   }

   private void restoreBaritoneSettings() {
      try {
         Settings settings = BaritoneAPI.getSettings();
         this.setBaritoneAllowBreakOverride((Boolean)null);
         this.clearBaritoneThreatAvoidances();
         settings.allowParkour.value = false;
         settings.allowParkourAscend.value = false;
         if (!this.isModuleEnabled(XrayBaritone.class) && !this.isModuleEnabled(MineBaritone.class)) {
            settings.freeLook.value = false;
            settings.blockFreeLook.value = false;
         }

         settings.avoidance.value = false;
         settings.mobAvoidanceCoefficient.value = RESTORED_MOB_AVOIDANCE_COEFFICIENT;
         settings.mobAvoidanceRadius.value = 8;
         settings.jumpPenalty.value = RESTORED_JUMP_PENALTY;
         settings.costHeuristic.value = RESTORED_PATH_COST_HEURISTIC;
      } catch (Throwable settingsRestoreFailure) {
      }
   }

   private static long randomizedIdleBreakIntervalMillis() {
      return IDLE_BREAK_BASE_INTERVAL_MILLIS + (long)(random.nextDouble() * IDLE_BREAK_INTERVAL_JITTER_MILLIS);
   }

   private void beginEndFarming() {
      this.state.lootedPotCount = 0;
      this.state.brushedSandCount = 0;
      this.state.endTripLimitReached = false;
      if (mc.player.getY() > END_SURFACE_MIN_HEIGHT) {
         this.state.phase = AutoLooter.Phase.END_RUN;
         this.state.phaseActionTimer.reset();
         this.traceLooterMessage("я наверху острова (y=" + (int)mc.player.getY() + ") — бегу к центру");
      } else {
         this.state.phase = AutoLooter.Phase.END_POTS;
         this.state.endTargetPosition = null;
         this.state.endTargetsMissingSinceMillis = monotonicTimeMillis();
         this.state.phaseActionTimer.reset();
         this.traceLooterMessage("я уже внизу (y=" + (int)mc.player.getY() + ") — ищу вазы");
      }
   }

   int getInventoryInvisibilityCount() {
      return this.countInventoryMatchingItems(this::isInvisibilityPotion);
   }

   private void setBaritoneAllowBreakOverride(Boolean allowBreak) {
      if (this.getSessionBaritone() instanceof Baritone baritone) {
         baritone.setAllowBreak(allowBreak);
      }
   }

   private boolean handleRestockShortage(boolean missingSpeed, boolean missingInvisibility, boolean missingFood) {
      long nowMillis = monotonicTimeMillis();
      this.state.restockFailed = false;
      if (missingSpeed && !missingInvisibility && !missingFood) {
         this.state.speedRestockRetryAtMillis = nowMillis + SPEED_ONLY_SHORTAGE_RETRY_MILLIS;
         this.state.restockShortageAttempts = 0;
         this.state.restockRetryAtMillis = 0L;
         this.traceLooterMessage(SPEED_ONLY_SHORTAGE_MESSAGE);
         return false;
      } else {
         this.state.restockShortageAttempts++;
         if (this.state.restockShortageAttempts < 4) {
            this.state.restockRetryAtMillis = nowMillis + MISSING_SUPPLIES_RETRY_MILLIS;
            this.traceLooterMessage(
               "бочка не дала: "
                  + this.describeMissingSupplies(missingSpeed, missingInvisibility, missingFood)
                  + " — попытка "
                  + this.state.restockShortageAttempts
                  + " из 4, вернусь через 60 сек"
            );
            return false;
         } else {
            this.disableCurrentOwnerWithReason("бочка 4 раза подряд без: " + this.describeMissingSupplies(missingSpeed, missingInvisibility, missingFood));
            return true;
         }
      }
   }

   private int[] countNearbyCopperBlocks() {
      BlockPos playerPosition = mc.player.blockPosition();
      int nonOxidizedCount = 0;
      int oxidizedCount = 0;

      for (int offsetX = -12; offsetX <= 12; offsetX++) {
         for (int offsetY = -10; offsetY <= 10; offsetY++) {
            for (int offsetZ = -12; offsetZ <= 12; offsetZ++) {
               BlockState blockState = mc.level
                  .getBlockState(playerPosition.offset(offsetX, offsetY, offsetZ));
               if (!blockState.isAir()) {
                  String blockPath = BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getPath();
                  if (blockPath.contains(COPPER_BLOCK_FRAGMENT) && !blockPath.contains(COPPER_ORE_EXCLUSION_FRAGMENT)) {
                     if (blockPath.contains(OXIDIZED_COPPER_FRAGMENT)) {
                        oxidizedCount++;
                     } else {
                        nonOxidizedCount++;
                     }

                     if (nonOxidizedCount >= 1 && oxidizedCount >= 1) {
                        return new int[]{nonOxidizedCount, oxidizedCount};
                     }
                  }
               }
            }
         }
      }

      return new int[]{nonOxidizedCount, oxidizedCount};
   }

   private void markHandInventoryChanged() {
      this.state.lastHandInventoryChangeAtMillis = monotonicTimeMillis();
   }

   private boolean hasLootToDeposit() {
      Inventory inventory = mc.player.getInventory();

      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         ItemStack stack = inventory.getItem(slotIndex);
         if (!stack.isEmpty()
            && this.isLootStackSelected(stack)
            && stack.getItem() != Items.GOLDEN_CARROT
            && !this.isSpeedTwoPotion(stack)
            && !this.isInvisibilityPotion(stack)
            && (!this.isEndMode() || !this.isNamedFarmBrush(stack))) {
            return true;
         }
      }

      return false;
   }

   private BlockPos findSoonestTimedChestWithin(long maxRemainingSeconds, double radius) {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      long bestRemainingMillis = INITIAL_SOONEST_CHEST_REMAINING_MILLIS;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         if (chestInfo.readyAtMillis > 0L
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.isClaimedByAnotherSession(entry.getKey())
            && !this.state.lootedChestPositions.contains(entry.getKey())
            && !this.isChestCovered(entry.getKey())) {
            long remainingMillis = chestInfo.readyAtMillis - nowMillis;
            if (remainingMillis > 0L
               && remainingMillis <= maxRemainingSeconds * SOONEST_CHEST_MILLIS_PER_SECOND
               && !(mc.player.distanceToSqr(Vec3.atCenterOf(entry.getKey())) > radius * radius)
               && remainingMillis < bestRemainingMillis) {
               bestRemainingMillis = remainingMillis;
               bestPosition = entry.getKey();
            }
         }
      }

      return bestPosition;
   }

   private void pruneExpiryMap(Map<?, Long> expiries) {
      long nowMillis = monotonicTimeMillis();
      expiries.values()
         .removeIf(expiresAtMillis -> expiresAtMillis == null || nowMillis >= expiresAtMillis);
      if (expiries.size() >= 64) {
         expiries.clear();
      }
   }

   private void clickChestTop(BlockPos position, int attempt) {
      Direction face = Direction.UP;
      if (this.state.forcedSneaking) {
         this.setForcedSneaking(false);
      }

      InteractionResult result = mc.gameMode
         .useItemOn(
            mc.player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(position), face, position, false)
         );
      if (result != null && result.consumesAction()) {
         mc.player.swing(InteractionHand.MAIN_HAND);
      }

      this.getTraceRecorder()
         .recordAction(
            CLICK_CHEST_TRACE_LABEL,
            position.getX()
               + " "
               + position.getY()
               + " "
               + position.getZ()
               + " попытка "
               + attempt
               + " "
               + (result != null && result.consumesAction() ? ACCEPTED_CHEST_CLICK_LABEL : MISSED_CHEST_CLICK_LABEL)
         );
   }

   private boolean wouldMissChestByRestocking() {
      BlockPos chestPosition = this.state.raceChestPosition != null ? this.state.raceChestPosition : this.findEarliestReachableTimedChest();
      if (chestPosition == null) {
         return false;
      }

      AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(chestPosition);
      if (chestInfo != null && chestInfo.readyAtMillis > monotonicTimeMillis()) {
         double remainingSeconds = (chestInfo.readyAtMillis - monotonicTimeMillis()) / REFILL_ESTIMATE_MILLIS_PER_SECOND;
         double travelSeconds = this.estimateTravelSeconds(chestPosition);
         if (remainingSeconds < travelSeconds + REFILL_TRAVEL_SAFETY_SECONDS) {
            return false;
         }

         boolean canDrinkHeldSupply = !this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion) || !this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion);
         double requiredRefillSeconds = canDrinkHeldSupply ? HELD_SUPPLY_DRINK_ESTIMATE_SECONDS : STORAGE_REFILL_ESTIMATE_SECONDS;
         return remainingSeconds - travelSeconds - REFILL_DEPARTURE_SAFETY_SECONDS < requiredRefillSeconds;
      } else {
         return false;
      }
   }

   private BlockPos findBestGroundDropPosition() {
      long nowMillis = monotonicTimeMillis();
      if (this.state.groundDropPosition != null && nowMillis - this.state.groundDropChosenAtMillis < GROUND_DROP_CACHE_MILLIS && this.hasValuableDropNear(this.state.groundDropPosition)) {
         return this.state.groundDropPosition;
      }

      this.state.groundDropPosition = null;
      ItemEntity bestDrop = null;
      double bestScore = INITIAL_GROUND_DROP_SCORE;
      Vec3 forwardDirection = this.getHorizontalMovementDirection();
      Vec3 playerPosition = mc.player.position();

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof ItemEntity dropEntity) {
            ItemStack stack = dropEntity.getItem();
            if (!stack.isEmpty() && this.isLootStackSelected(stack) && !this.isRequiredSupplyStack(stack)) {
               Vec3 dropPosition = dropEntity.position();
               double distance = Math.sqrt(playerPosition.distanceToSqr(dropPosition));
               if (!(distance > GROUND_DROP_SEARCH_RADIUS)
                  && AutoLooterPolicy.hasEnoughEntityCombatTime(this.nearestHorizontalForeignPlayerDistance(dropPosition))
                  && (!this.state.carryingValuableLoot || !this.hasWardenNearPosition(dropPosition, GROUND_DROP_PLAYER_EXCLUSION_RADIUS))) {
                  double forwardAlignment = 1.0;
                  double deltaX = dropPosition.x - playerPosition.x;
                  double deltaZ = dropPosition.z - playerPosition.z;
                  double horizontalDistance = Math.sqrt(
                     deltaX * deltaX + deltaZ * deltaZ
                  );
                  if (forwardDirection != null && horizontalDistance > GROUND_DROP_ALIGNMENT_MIN_HORIZONTAL_DISTANCE) {
                     forwardAlignment = (
                           forwardDirection.x * deltaX + forwardDirection.z * deltaZ
                        )
                        / horizontalDistance;
                  }

                  double score = AutoLooterPolicy.scoreDirectionalDistance(distance, forwardAlignment);
                  if (score < bestScore) {
                     bestScore = score;
                     bestDrop = dropEntity;
                  }
               }
            }
         }
      }

      if (bestDrop == null) {
         return null;
      }

      this.state.groundDropPosition = bestDrop.blockPosition();
      this.state.groundDropChosenAtMillis = nowMillis;
      return this.state.groundDropPosition;
   }

   private void switchFarmSlotForNextRun() {
      if (this.getAlternateFarmAnarchy() > 0) {
         int previousFarmSlot = this.state.activeFarmSlot;
         this.state.activeFarmSlot = previousFarmSlot == 1 ? 2 : 1;
         this.traceLooterMessage(
            "ротация ферм: в прошлый раз фармил слот "
               + previousFarmSlot
               + " — начинаю с другого: слот "
               + this.state.activeFarmSlot
               + " (анка "
               + this.getActiveFarmAnarchy()
               + ")"
         );
      }

      this.state.farmSlotStartedAtMillis = monotonicTimeMillis();
   }

   @Override
   public String getSessionStatus(Object sessionKey) {
      AutoLooter.State state = sessionKey == activeSessionKey ? this.state : statesBySession.get(sessionKey);
      if (state == null) {
         return UNAVAILABLE_SESSION_STATUS;
      }

      AutoLooter.State previousState = this.state;

      try {
         this.state = state;
         return this.getWorkflowStatus();
      } finally {
         this.state = previousState;
      }
   }

   private boolean isRaceChestOpeningSoon() {
      if (this.state.phase == AutoLooter.Phase.RUSH && this.state.raceChestPosition != null) {
         AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(this.state.raceChestPosition);
         return chestInfo != null && chestInfo.readyAtMillis > 0L && chestInfo.readyAtMillis - monotonicTimeMillis() < RACE_OPENING_SOON_MILLIS;
      } else {
         return false;
      }
   }

   private void pathRandomPointAround(BlockPos center, double minRadius, double maxRadius) {
      for (int attempt = 0; attempt < 8; attempt++) {
         double angle = random.nextDouble() * RANDOM_PATH_ANGLE_PI * RANDOM_PATH_ANGLE_FULL_TURN_FACTOR;
         double radius = minRadius + random.nextDouble() * (maxRadius - minRadius);
         BlockPos candidatePosition = BlockPos.containing(
            center.getX() + RANDOM_PATH_CENTER_X + Math.cos(angle) * radius,
            center.getY(),
            center.getZ() + RANDOM_PATH_CENTER_Z + Math.sin(angle) * radius
         );
         if (this.isWalkableGroundCell(candidatePosition) && this.hasClearBlockLineOfSight(candidatePosition)) {
            this.requestBaritoneNearPath(candidatePosition, 1);
            return;
         }
      }

      double fallbackAngle = random.nextDouble() * RANDOM_PATH_FALLBACK_ANGLE_PI * RANDOM_PATH_FALLBACK_FULL_TURN_FACTOR;
      Vec3 fallbackPosition = mc.player.position().add(Math.cos(fallbackAngle) * RANDOM_PATH_FALLBACK_X_RADIUS, 0.0, Math.sin(fallbackAngle) * RANDOM_PATH_FALLBACK_Z_RADIUS);
      this.requestBaritoneNearPath(this.findNearbyWalkableGroundPosition(fallbackPosition), 1);
   }

   private BlockPos findNearbyReadyChest() {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      double bestDistanceSquared = INITIAL_READY_CHEST_DISTANCE_SQUARED;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(entry.getKey()));
         if (distanceSquared > READY_CHEST_DWELL_RESET_DISTANCE_SQUARED) {
            chestInfo.nearChestSinceMillis = 0L;
         } else if (chestInfo.nearChestSinceMillis == 0L) {
            chestInfo.nearChestSinceMillis = nowMillis;
         } else if (!(distanceSquared > READY_CHEST_SEARCH_DISTANCE_SQUARED)
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.lootedChestPositions.contains(entry.getKey())
            && !this.isClaimedByAnotherSession(entry.getKey())
            && !this.isChestCovered(entry.getKey())) {
            long settleMillis = AutoLooterPolicy.getChestObservationDelay(Math.sqrt(distanceSquared), this.hasRecentChestTimerMessage(nowMillis), READY_CHEST_BASE_SETTLE_MILLIS);
            if (nowMillis - chestInfo.nearChestSinceMillis >= settleMillis
               && (
                  chestInfo.lastTimerSeenAtMillis == 0L
                     || nowMillis - chestInfo.lastTimerSeenAtMillis >= settleMillis
               )
               && chestInfo.readyAtMillis <= nowMillis
               && distanceSquared < bestDistanceSquared) {
               bestDistanceSquared = distanceSquared;
               bestPosition = entry.getKey();
            }
         }
      }

      return bestPosition;
   }

   private BlockPos findRandomWalkablePointAround(BlockPos center, double minRadius, double maxRadius) {
      for (int attempt = 0; attempt < 12; attempt++) {
         double angle = random.nextDouble() * RANDOM_POINT_ANGLE_PI * RANDOM_POINT_FULL_TURN_FACTOR;
         double radius = minRadius + random.nextDouble() * (maxRadius - minRadius);
         BlockPos candidatePosition = BlockPos.containing(
            center.getX() + RANDOM_POINT_CENTER_X + Math.cos(angle) * radius,
            center.getY(),
            center.getZ() + RANDOM_POINT_CENTER_Z + Math.sin(angle) * radius
         );
         if (this.isWalkableGroundCell(candidatePosition) && this.hasClearBlockLineOfSight(candidatePosition)) {
            return candidatePosition;
         }
      }

      return null;
   }

   long getEffectRemainingSeconds(Holder<MobEffect> effect) {
      return this.getActiveEffectRemainingSeconds(effect);
   }

   private void useHeldItemSafely() {
      this.periodicallyCancelActivePath();
      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         this.traceChangedMessage(ITEM_USE_FOREIGN_WINDOW_LABEL, ITEM_USE_FOREIGN_WINDOW_MESSAGE);
         mc.player.closeContainer();
      } else {
         this.state.lastTraceMessages.remove(ITEM_USE_CLEAR_WINDOW_LABEL);
         BlockHitResult rayHit = this.raycastSessionBlocks(ITEM_USE_BLOCK_RAY_DISTANCE);
         if (rayHit != null && this.isInteractiveBlock(rayHit.getBlockPos())) {
            this.traceChangedMessage(ITEM_USE_INTERACTIVE_BLOCK_LABEL, ITEM_USE_INTERACTIVE_BLOCK_MESSAGE);
            Vec3 eyePosition = mc.player.getEyePosition();
            Vec3 lookDirection = mc.player.getLookAngle();
            this.rotateTowardTargetPosition(eyePosition.add(lookDirection.x * ITEM_USE_LOOK_AWAY_X_DISTANCE, ITEM_USE_LOOK_AWAY_HEIGHT, lookDirection.z * ITEM_USE_LOOK_AWAY_Z_DISTANCE));
         } else {
            this.state.lastTraceMessages.remove(ITEM_USE_CLEAR_BLOCK_LABEL);
            this.releaseSmoothRotationTarget();
            this.setUsingMainHandItem(true);
         }
      }
   }

   String getTraceConfigJsonFields() {
      return "  \"mode\": \""
         + this.getResolvedMode()
         + "\",\n  \"farmAnka\": "
         + this.getActiveFarmAnarchy()
         + ",\n  \"farmAnka2\": "
         + this.getAlternateFarmAnarchy()
         + ",\n  \"saveAnka\": "
         + this.getSaveAnarchy()
         + ",\n  \"skipJunk\": "
         + this.excludeTrashSetting.getValue()
         + ",\n  \"chestsPerTrip\": "
         + this.getChestsPerSave()
         + ",\n  \"potsPerTrip\": "
         + this.getLootedPotsPerSave()
         + ",\n  \"sandsPerTrip\": "
         + this.getBrushedSandPerSave()
         + ",\n  \"spot\": \""
         + this.getFarmLocationDescription()
         + "\"";
   }

   private static String formatBlockPosition(BlockPos position) {
      return position == null ? NULL_POSITION_LABEL : position.getX() + " " + position.getY() + " " + position.getZ();
   }

   private boolean isWardenFarmSpot(AutoLooter.SpotScan spotScan) {
      return spotScan.shriekersOnFloor() >= 3 ? true : spotScan.deepDark() && spotScan.shriekersOnFloor() > 0;
   }

   private void resetWorkflow() {
      this.setLooterRotationOwnership(false);
      this.state.phase = AutoLooter.Phase.FARM;
      this.state.previousObservedPhase = null;
      this.state.phaseStartedAtMillis = 0L;
      this.state.joinCommandSent = false;
      this.state.previousLevelReference = null;
      this.state.changedLevelSeenAtMillis = 0L;
      this.state.hubJoinRetryAttempts = 0;
      this.state.needsSpeedRestock = false;
      this.state.needsInvisibilityRestock = false;
      this.state.needsFoodRestock = false;
      this.state.speedRestockExhausted = false;
      this.state.invisibilityRestockExhausted = false;
      this.state.foodRestockExhausted = false;
      this.state.supplyContainerPosition = null;
      this.state.supplyOpenAttempts = 0;
      this.state.supplyOpenAttemptsStartedAtMillis = 0L;
      this.state.supplyReconnectAttempted = false;
      this.state.restockFailed = false;
      this.state.drinkStartedAtMillis = 0L;
      this.state.drinkHomeCommandSentAtMillis = 0L;
      this.state.drinkHomeCommandAttempts = 0;
      this.state.anarchyTransitionCompletedAtMillis = 0L;
      this.state.wardenEscapeUntilMillis = 0L;
      this.state.raceExpectedReadyAtMillis = 0L;
      this.state.postLootReopen = false;
      this.state.returnRaceChestPosition = null;
      this.state.previewContentsFingerprint = null;
      this.state.lastRaceChestClickAtMillis = 0L;
      this.state.deathDetected = false;
      this.state.chestInfos.clear();
      this.state.tourChestPosition = null;
      this.state.raceChestPosition = null;
      this.state.arrivedBeforeReady = false;
      this.state.waitingAtChest = false;
      this.state.currentLootChestPosition = null;
      this.state.lootChestClickAttempts = 0;
      this.state.aimingAtInteractionTarget = false;
      this.state.containerWindowOpenedAtMillis = 0L;
      this.state.saveRequested = false;
      this.state.lootedChestCount = 0;
      this.state.lootedChestPositions.clear();
      this.state.wanderPathActive = false;
      this.state.fleeTrashStopStartedAtMillis = 0L;
      this.state.fleeTrashDiscardedAtMillis = 0L;
      this.state.lastHandInventoryChangeAtMillis = 0L;
      this.state.aimStopStartedAtMillis = 0L;
      this.state.waitingForAimStop = false;
      this.state.lootDepositChestPosition = null;
      this.state.depositOpenAttempts = 0;
      this.state.rememberedSpeedRemainingSeconds = RESET_PHASE_TRACE_SENTINEL;
      this.state.rememberedInvisibilityRemainingSeconds = RESET_DEBUG_PULSE_SENTINEL;
      this.state.lastTraceMessages.clear();
      this.state.lastProgressPosition = null;
      this.state.endTargetPosition = null;
      this.state.lootedPotCount = 0;
      this.state.farmDropCheckPosition = null;
      this.state.farmDropCheckDeadlineMillis = 0L;
      this.state.farmDropCheckNotBeforeMillis = 0L;
      this.state.brushingHeld = false;
      this.state.activeBrushedBlockPosition = null;
      this.state.brushRayMissingSinceMillis = 0L;
      this.state.brushRequiresStandingAbove = false;
      this.state.blockTargetCooldowns.clear();
      this.state.endTargetStalledSinceMillis = 0L;
      this.state.brushedSandCount = 0;
      this.state.endTripLimitReached = false;
      this.state.trackedGroundDropEntityId = -1;
      this.state.groundDropPickupStartedAtMillis = 0L;
      this.state.entityIdCooldowns.clear();
      this.state.hotbarClearReadySinceMillis = 0L;
      this.state.farmInteractionCooldownUntilMillis = 0L;
      this.state.endTargetsMissingSinceMillis = 0L;
      if (this.state.forwardWalking) {
         this.state.forwardWalking = false;
         this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
      }

      if (this.state.jumpPulse) {
         this.state.jumpPulse = false;
         this.setBaritoneInputForced(Input.JUMP, false);
      }

      this.setForcedSneaking(false);
      this.state.phaseActionTimer.reset();
      this.state.environmentCheckTimer.reset();
      this.cancelAllPathing();
      this.state.evadingForeignPlayer = false;
      this.state.wardenSneaking = false;
      this.state.threatEscapePosition = null;
      this.state.chestStandPosition = null;
      this.state.wanderUntimedChestTarget = false;
      this.state.undepositedLootStackCount = 0;
      this.state.consecutiveIncompleteDeposits = 0;
      this.state.entityDistanceHistory.clear();
      this.state.avoidedKillerExpiryTimes.clear();
      this.state.lastRequestedPathTarget = null;
      this.state.chestWanderBlacklist.clear();
      this.state.trashBeforeSaveStartedAtMillis = 0L;
      this.state.trashBeforeSaveDiscardedAtMillis = 0L;
      this.state.trashBeforeSaveStationarySinceMillis = 0L;
      this.state.fleeTrashStationarySinceMillis = 0L;
      this.state.combatFreeSinceMillis = 0L;
      this.state.hubReturnAtMillis = 0L;
      this.state.hubWaitChestReadyAtMillis = 0L;
      this.state.hubWaitChestPosition = null;
      this.state.hubCommandAttempts = 0;
      this.state.tourWanderStartedAtMillis = 0L;
      this.state.loadedChunkCountStable = false;
      this.state.previousLoadedChunkCount = -1;
      this.state.lastChestDiscoveredAtMillis = 0L;
      this.state.chestStandingPointFallback = false;
      this.state.runAwayThreatPosition = null;
      this.state.runAwayPathRequestedAtMillis = 0L;
      this.state.runAwayFailedPathCount = 0;
      this.state.threatFleeRepathNotBeforeMillis = 0L;
   }

   private long getWanderNoProgressMillis(double distance) {
      long nowMillis = monotonicTimeMillis();
      if (this.state.wanderTargetPosition == null) {
         return 0L;
      }

      if (!this.state.wanderTargetPosition.equals(this.state.progressTrackedWanderPosition)) {
         this.state.progressTrackedWanderPosition = this.state.wanderTargetPosition;
         this.state.bestWanderDistance = distance;
         this.state.wanderLastProgressAtMillis = nowMillis;
      } else if (distance < this.state.bestWanderDistance - 1.0) {
         this.state.bestWanderDistance = distance;
         this.state.wanderLastProgressAtMillis = nowMillis;
      }

      return nowMillis - this.state.wanderLastProgressAtMillis;
   }

   private void beginDrinkWhileHomePending() {
      boolean canDrinkSupply = !this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion) || !this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion);
      if (canDrinkSupply) {
         this.state.phase = AutoLooter.Phase.DRINK;
         this.state.drinkStartedAtMillis = monotonicTimeMillis();
         this.traceLooterMessage(DRINK_WHILE_HOME_PENDING_MESSAGE);
      }
   }

   private boolean hasMatchingBaritoneNearGoal(BlockPos position, int radius) {
      try {
         IBaritone baritone = this.getSessionBaritone();
         Goal goal = baritone == null ? null : baritone.getCustomGoalProcess().getGoal();
         return goal != null && goal.equals(new GoalNear(position, radius));
      } catch (Throwable goalReadFailure) {
         return true;
      }
   }

   private BlockPos findNearbyWalkableGroundPosition(Vec3 position) {
      BlockPos origin = BlockPos.containing(position.x, position.y, position.z);

      for (int downOffset = 0; downOffset >= -6; downOffset--) {
         BlockPos downPosition = origin.offset(0, downOffset, 0);
         if (this.isWalkableGroundCell(downPosition)) {
            return downPosition;
         }
      }

      for (int upOffset = 1; upOffset <= 3; upOffset++) {
         BlockPos upPosition = origin.offset(0, upOffset, 0);
         if (this.isWalkableGroundCell(upPosition)) {
            return upPosition;
         }
      }

      return origin;
   }

   private boolean isClaimedByAnotherSession(BlockPos position) {
      AutoLooter.ClaimKey claimKey = this.createClaimKey(position);
      if (claimKey == null) {
         return false;
      } else {
         AutoLooter.Claim claim = sharedChestClaims.get(claimKey);
         if (claim == null) {
            return false;
         } else if (monotonicTimeMillis() >= claim.until()) {
            sharedChestClaims.remove(claimKey);
            return false;
         } else {
            Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            return sessionKey != null && claim.owner() != sessionKey;
         }
      }
   }

   private boolean isPlayerChunkLoaded() {
      return mc.level.getChunkSource().getChunk(mc.player.chunkPosition().x, mc.player.chunkPosition().z, false) != null;
   }

   private String describeBlockClass(BlockPos position) {
      try {
         BlockState blockState = mc.level.getBlockState(position);
         String blockClassText = String.valueOf(blockState.getBlock());
         int packageSeparator = blockClassText.lastIndexOf(46);
         return packageSeparator >= 0 ? blockClassText.substring(packageSeparator + 1) : blockClassText;
      } catch (Throwable descriptionFailure) {
         return BLOCK_DESCRIPTION_FAILURE_LABEL;
      }
   }

   private void tickEndCenterDive() {
      if (!this.isInEndEnvironment()) {
         this.stopEndMovementAndAim();
         this.state.phase = AutoLooter.Phase.CHECK;
         this.state.environmentCheckTimer.reset();
      } else {
         this.releaseExpiredAimStop();
         boolean wasWalking = this.state.forwardWalking;
         if (wasWalking) {
            this.state.forwardWalking = false;
            this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
         }

         if (!mc.player.onGround() && mc.player.getDeltaMovement().y < END_DIVE_FALLING_VELOCITY_THRESHOLD) {
            this.stopEndMovementAndAim();
            this.state.phase = AutoLooter.Phase.END_POTS;
            this.state.endTargetPosition = null;
            this.state.endTargetsMissingSinceMillis = monotonicTimeMillis();
            this.state.phaseActionTimer.reset();
            this.traceLooterMessage(END_DIVE_STARTED_MESSAGE);
         } else if (!this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
            this.traceChangedMessage(END_DIVE_SPEED_WAIT_LABEL, END_DIVE_SPEED_WAIT_MESSAGE);
            if (this.ensureHeldStackMatches(this::isSpeedTwoPotion)) {
               this.useHeldItemSafely();
            }
         } else if (!mc.player.isUsingItem()) {
            this.setUsingMainHandItem(false);
            this.state.lastTraceMessages.remove(END_DIVE_CLEAR_SPEED_LABEL);
            if (MovementDirectionUtils.isMoving() || !this.moveGlassBottleOutOfHotbar()) {
               Vec3 centerAtEyeHeight = new Vec3(END_CENTER.x, mc.player.getEyeY(), END_CENTER.z);
               if (this.isEndDiveForwardBlocked(centerAtEyeHeight)) {
                  this.traceChangedMessage(END_DIVE_WALL_WAIT_LABEL, END_DIVE_WALL_WAIT_MESSAGE);
               }

               this.rotateTowardTargetPosition(centerAtEyeHeight);
               if (!wasWalking) {
                  this.traceLooterMessage(END_DIVE_WALK_MESSAGE);
               }

               this.state.forwardWalking = true;
               this.setBaritoneInputForced(Input.MOVE_FORWARD, true);
            }
         }
      }
   }

   private int countInventoryMatchingItems(Predicate<ItemStack> predicate) {
      int count = 0;
      Inventory inventory = mc.player.getInventory();

      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         ItemStack stack = inventory.getItem(slotIndex);
         if (!stack.isEmpty() && predicate.test(stack)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private static String formatVector(Vec3 vector) {
      return String.format(Locale.ROOT, VECTOR_TRACE_FORMAT, vector.x, vector.y, vector.z);
   }

   private boolean isChestCovered(BlockPos position) {
      BlockPos abovePosition = position.above();
      return mc.level.getBlockState(abovePosition).isRedstoneConductor(mc.level, abovePosition);
   }

   @Subscribe
   public void onPostCameraOverlay(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (this.showChestTimersSetting.getValue() && this.renderProjectionCaptured && mc.level != null && mc.player != null) {
         if (!BotSessionManager.getInstance().isContextSwapped()) {
            switchToCurrentSessionState();
            if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(this) && !this.state.chestInfos.isEmpty()) {
               GuiTransform.push();

               try {
                  this.renderChestTimers();
               } finally {
                  GuiTransform.pop();
               }
            }
         }
      }
   }

   private void finishChestLootAttempt(AutoLooter.ChestInfo chestInfo, boolean preserveChestTimer) {
      this.releaseSessionClaim(this.state.currentLootChestPosition);
      if (chestInfo != null && !preserveChestTimer) {
         chestInfo.readyAtMillis = 0L;
         chestInfo.lastTimerSeenAtMillis = 0L;
         chestInfo.retryNotBeforeMillis = monotonicTimeMillis() + FAILED_CHEST_RETRY_COOLDOWN_MILLIS;
         if (++chestInfo.lootMissCount >= 2 && this.state.currentLootChestPosition != null) {
            this.state.chestInfos.remove(this.state.currentLootChestPosition);
            this.traceLooterMessage("сундук " + this.state.currentLootChestPosition.getX() + " " + this.state.currentLootChestPosition.getY() + " " + this.state.currentLootChestPosition.getZ() + " дважды не дался — вычёркиваю из базы");
         }
      }

      this.state.currentLootChestPosition = null;
      this.state.lootChestClickAttempts = 0;
      this.state.containerWindowOpenedAtMillis = 0L;
      this.releaseChestAim();
      BlockPos returnPosition = this.state.returnRaceChestPosition;
      this.state.returnRaceChestPosition = null;
      this.state.carryingValuableLoot = this.hasCarriedValuableLoot();
      if (returnPosition != null && !this.isChestCovered(returnPosition)) {
         AutoLooter.ChestInfo returnChestInfo = this.state.chestInfos.get(returnPosition);
         long remainingMillis = returnChestInfo == null ? MISSING_RETURN_CHEST_REMAINING_MILLIS : returnChestInfo.readyAtMillis - monotonicTimeMillis();
         if (returnChestInfo != null
            && AutoLooterPolicy.canResumeChestTarget(returnChestInfo.readyAtMillis, returnChestInfo.expiredReadyAtMillis, returnChestInfo.retryNotBeforeMillis, monotonicTimeMillis())
            && this.canSpendTimeOnChest(Math.max(remainingMillis / RETURN_CHEST_ESTIMATE_MILLIS_PER_SECOND, this.estimateTravelSeconds(returnPosition)))) {
            this.traceLooterMessage(
               "возвращаюсь к прежней цели "
                  + returnPosition.getX()
                  + " "
                  + returnPosition.getY()
                  + " "
                  + returnPosition.getZ()
                  + " ("
                  + remainingMillis / RETURN_CHEST_TRACE_MILLIS_PER_SECOND
                  + " сек)"
            );
            double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(returnPosition)));
            this.beginTimedChestRace(returnPosition, Math.max(0L, remainingMillis), distance / RETURN_CHEST_TRAVEL_BLOCKS_PER_SECOND);
            return;
         }
      }

      this.state.phase = this.state.lootedChestCount >= this.getChestsPerSave() ? AutoLooter.Phase.FLEE : AutoLooter.Phase.TOUR;
      this.state.wanderPathActive = false;
   }

   private void wanderAroundChest(BlockPos chestPosition) {
      this.pathRandomPointAround(chestPosition, CHEST_WANDER_MIN_RADIUS, CHEST_WANDER_MAX_RADIUS);
   }

   @Subscribe
   public void onPrePlayerTick(PlayerUpdateEvent.PrePlayerTickEvent event) {
      switchToCurrentSessionState();
      if (mc.player != null && mc.level != null) {
         if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
            if (this.state.forcedSneaking || this.state.wardenSneaking) {
               this.setSneakInput(true);
            }

            if (this.state.forwardWalking) {
               this.setBaritoneInputForced(Input.MOVE_FORWARD, true);
            }

            SmoothRotationHandler.getInstance().applyAimRotation();
         }
      }
   }

   @Override
   protected HitResult pickTarget(double range) {
      BlockHitResult rayHit = sg.SessionBlockRaycast.raycast(range, true);
      return rayHit != null ? rayHit : super.pickTarget(range);
   }

   boolean isSelectedLootStack(ItemStack stack) {
      return this.isLootStackSelected(stack);
   }

   private boolean hasPendingRequiredSupplyRestock() {
      if (this.state.needsSpeedRestock && !this.state.speedRestockExhausted && !this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
         return true;
      } else {
         return this.state.needsInvisibilityRestock && !this.state.invisibilityRestockExhausted && !this.hasInventoryStackMatching(this::isInvisibilityPotion) ? true : this.state.needsFoodRestock && !this.state.foodRestockExhausted && sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
      }
   }

   private static boolean hasPlayerNearChest(List<Vec3> playerPositions, BlockPos chestPosition) {
      Vec3 chestCenter = Vec3.atCenterOf(chestPosition);
      double maxDistanceSquared = CHEST_PLAYER_EXCLUSION_DISTANCE_SQUARED;

      for (Vec3 playerPosition : playerPositions) {
         if (playerPosition.distanceToSqr(chestCenter) <= maxDistanceSquared) {
            return true;
         }
      }

      return false;
   }

   private boolean hasMovementSpeedEffect() {
      return mc.player.hasEffect(MobEffects.MOVEMENT_SPEED);
   }

   private void rememberCurrentLevel() {
      this.state.previousLevelReference = new WeakReference<>(mc.level);
      this.state.changedLevelSeenAtMillis = 0L;
   }

   private int getActiveFarmAnarchy() {
      if (this.state.activeFarmSlot == 2 && this.getAlternateFarmAnarchy() > 0) {
         return this.getAlternateFarmAnarchy();
      }

      sg.BotAccountConfig accountConfig = getCurrentBotAccountConfig();
      return accountConfig != null && !accountConfig.looterFarmAnka.isEmpty() ? this.parseAnarchyNumber(accountConfig.looterFarmAnka) : this.parseAnarchyNumber(this.farmAnarchySetting.getValue());
   }

   private boolean abortTargetToSaveAfterCombatExpired(BlockPos position, String targetLabel) {
      if (!this.state.carryingValuableLoot || !this.isCombatFreeAndSettled() || monotonicTimeMillis() - this.state.lastValuableLootAtMillis <= MIN_LOOT_AGE_BEFORE_SAVE_ABORT_MILLIS) {
         return false;
      } else if (mc.player.containerMenu == mc.player.inventoryMenu && this.isLootSaveAttemptDue()) {
         this.state.saveRequested = true;
         this.traceLooterMessage("кт спал, лут при мне — бросаю " + targetLabel + " к " + formatBlockPosition(position) + " и иду сейвить");
         this.releaseSessionClaim(position);
         this.releaseChestAim();
         this.state.raceChestPosition = null;
         this.state.currentLootChestPosition = null;
         this.state.tourChestPosition = null;
         this.state.phase = AutoLooter.Phase.FLEE;
         this.state.wanderPathActive = false;
         this.state.phaseActionTimer.reset();
         return true;
      } else {
         return false;
      }
   }

   private void traceModeConfigurationSource() {
      sg.BotAccountConfig accountConfig = getCurrentBotAccountConfig();
      String configurationSource;
      if (accountConfig == null) {
         configurationSource = "ClickGui — аккаунта " + this.getSessionAccountName() + " нет в списке ботов";
      } else if (accountConfig.looterMode != null && !accountConfig.looterMode.isEmpty()) {
         configurationSource = "меню ботов, аккаунт " + accountConfig.nickname;
      } else {
         configurationSource = BOT_MODE_CONFIGURATION_SOURCE_LABEL;
      }

      this.traceChangedMessage(MODE_CONFIGURATION_TRACE_KEY, "режим " + this.getResolvedMode() + " (источник: " + configurationSource + "; анка фарма " + this.getActiveFarmAnarchy() + ", анка сейва " + this.getSaveAnarchy() + ")");
   }

   @Override
   public void onOwnerRevoked() {
      super.onOwnerRevoked();
      switchToCurrentSessionState();
      this.traceLooterMessage(OWNER_REVOKED_MESSAGE);
      this.getTraceRecorder().stop();
      this.releaseInteractionKeys();
      this.setUsingMainHandItem(false);
      this.setBaritoneAllowBreakOverride((Boolean)null);
      this.clearBaritoneThreatAvoidances();
      this.resetWorkflow();
   }

   private void selectEmptyHotbarSlot() {
      Inventory inventory = mc.player.getInventory();
      if (!inventory.getItem(inventory.selected).isEmpty()) {
         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            if (inventory.getItem(hotbarSlot).isEmpty()) {
               inventory.selected = hotbarSlot;
               return;
            }
         }
      }
   }

   private BlockPos findNearestEndLootTarget(boolean brushOnly, Player excludedPotPlayer, Player excludedBrushPlayer) {
      BlockPos playerPosition = mc.player.blockPosition();
      int chunkX = mc.player.chunkPosition().x;
      int chunkZ = mc.player.chunkPosition().z;
      int chunkRadius = (int)Math.ceil(END_LOOT_SCAN_CHUNK_RADIUS) + 1;
      boolean canBrush = this.hasNamedFarmBrush();
      if (brushOnly && !canBrush) {
         return null;
      }

      BlockPos bestPosition = null;
      double bestDistanceSquared = INITIAL_END_LOOT_DISTANCE_SQUARED;

      for (int scanChunkX = chunkX - chunkRadius;
         scanChunkX <= chunkX + chunkRadius;
         scanChunkX++
      ) {
         for (int scanChunkZ = chunkZ - chunkRadius;
            scanChunkZ <= chunkZ + chunkRadius;
            scanChunkZ++
         ) {
            LevelChunk chunk = mc.level.getChunkSource().getChunk(scanChunkX, scanChunkZ, false);
            if (chunk != null) {
               for (Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                  BlockEntity blockEntity = entry.getValue();
                  boolean brushable = blockEntity instanceof BrushableBlockEntity;
                  boolean targetKindAccepted = brushOnly
                     ? brushable
                     : blockEntity instanceof DecoratedPotBlockEntity || canBrush && brushable;
                  if (targetKindAccepted) {
                     BlockPos candidatePosition = entry.getKey();
                     if (!this.isBlockTargetOnCooldown(candidatePosition)
                        && !this.isClaimedByAnotherSession(candidatePosition)
                        && (!this.isEndMode() || candidatePosition.getY() <= 71)
                        && Math.abs(candidatePosition.getY() - playerPosition.getY()) <= 7
                        && (excludedPotPlayer == null || !(excludedPotPlayer.distanceToSqr(Vec3.atCenterOf(candidatePosition)) < END_POT_PLAYER_EXCLUSION_DISTANCE_SQUARED))
                        && (
                           !brushable
                              || excludedBrushPlayer == null
                              || !(excludedBrushPlayer.distanceToSqr(Vec3.atCenterOf(candidatePosition)) < END_BRUSH_PLAYER_EXCLUSION_DISTANCE_SQUARED)
                        )) {
                        double distanceSquared = this.horizontalDistanceSquaredToBlockCenter(candidatePosition);
                        if (!(distanceSquared > END_LOOT_MAX_DISTANCE_SQUARED) && distanceSquared < bestDistanceSquared) {
                           bestDistanceSquared = distanceSquared;
                           bestPosition = candidatePosition.immutable();
                        }
                     }
                  }
               }
            }
         }
      }

      return bestPosition;
   }

   private boolean isModuleEnabled(Class<? extends Module> moduleClass) {
      try {
         Module module = BritvaClient.getInstance().getModules().get(moduleClass);
         return module != null && module.isEnabled();
      } catch (Throwable moduleReadFailure) {
         return false;
      }
   }

   private BlockPos getAimedContainerHalf(BlockPos containerPosition) {
      if (containerPosition != null && mc.player != null && mc.level != null) {
         BlockHitResult rayHit = this.raycastSessionBlocks(mc.player.blockInteractionRange());
         if (rayHit == null) {
            return null;
         }

         BlockPos aimedPosition = rayHit.getBlockPos();
         return !sg.StorageTargetSearch.isSameContainer(mc.level, containerPosition, aimedPosition)
               && !sg.StorageTargetSearch.isSameContainer(mc.level, aimedPosition, containerPosition)
            ? null
            : aimedPosition;
      } else {
         return null;
      }
   }

   public String getConfiguredMode() {
      return this.serverMode.getValue();
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      switchToCurrentSessionState();
      if (mc.player != null && mc.level != null) {
         this.drainSessionChatQueue();
         this.traceModeConfigurationSource();
         this.updateChestMemoryAcrossWorldChanges();
         if (!BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
            this.traceChangedMessage(NON_OWNER_TICK_TRACE_KEY, "тик не мой: модуль включён, но владение не за мной (владельцев " + BotSessionManager.getInstance().countModuleOwners(this.getName()) + ")");
         } else {
            this.state.lastTraceMessages.remove(NON_OWNER_CLEAR_TRACE_KEY);
            if (mc.player.isDeadOrDying()) {
               this.state.deathDetected = true;
            }

            if (this.state.deathDetected) {
               this.getTraceRecorder().recordTick();
               this.tickDeathRecovery();
            } else if (BossHealthOverlay.isHub
               && this.state.phase != AutoLooter.Phase.FARM
               && this.state.phase != AutoLooter.Phase.SAVE
               && this.state.phase != AutoLooter.Phase.BACK
               && this.state.phase != AutoLooter.Phase.HUB) {
               this.setUsingMainHandItem(false);
               this.state.joinCommandSent = false;
               boolean recoverToSave = this.state.phase == AutoLooter.Phase.RESTOCK
                  || this.state.phase == AutoLooter.Phase.DEPOSIT
                  || this.state.phase == AutoLooter.Phase.FLEE
                  || this.state.carryingValuableLoot;
               this.state.phase = recoverToSave ? AutoLooter.Phase.SAVE : AutoLooter.Phase.FARM;
               if (this.state.carryingValuableLoot) {
                  this.state.saveRequested = true;
               }

               this.state.phaseActionTimer.reset();
               this.traceLooterMessage("оказался в хабе — иду обратно на " + (recoverToSave ? HUB_RECOVERY_SAVE_LABEL : HUB_RECOVERY_FARM_LABEL));
            } else {
               if (this.state.previousObservedPhase != this.state.phase) {
                  this.traceLooterMessage("фаза: " + (this.state.previousObservedPhase == null ? NULL_PHASE_LABEL : this.state.previousObservedPhase) + " -> " + this.state.phase);
                  this.state.previousObservedPhase = this.state.phase;
                  this.state.phaseStartedAtMillis = monotonicTimeMillis();
                  if (this.state.phase == AutoLooter.Phase.DRINK) {
                     this.state.wanderDuringDrinking = random.nextDouble() < DRINK_ORDER_RANDOM_THRESHOLD;
                  }

                  if (this.state.phase == AutoLooter.Phase.RESTOCK) {
                     this.state.supplyOpenAttempts = 0;
                     this.state.supplyOpenAttemptsStartedAtMillis = 0L;
                     this.state.supplyRayMissingSinceMillis = 0L;
                     this.state.supplyAimRetries = 0;
                     this.state.supplyContentsWaitCompleted = false;
                     this.state.supplyReopenNotBeforeMillis = 0L;
                     this.state.emptySupplyContentsSeenAtMillis = 0L;
                     this.state.excessSupplyReturnFailures = 0;
                  }

                  if (this.state.phase == AutoLooter.Phase.DEPOSIT) {
                     this.state.depositOpenAttempts = 0;
                     this.state.depositRayMissingSinceMillis = 0L;
                     this.state.depositApproachRetries = 0;
                  }
               }

               if (this.state.phaseStartedAtMillis == 0L) {
                  this.state.phaseStartedAtMillis = monotonicTimeMillis();
               }

               this.enforcePhaseTimeout();
               this.traceWorkflowPulse();
               this.updateLastMovementTime();
               this.state.carryingValuableLoot = this.hasCarriedValuableLoot();
               if (this.state.carryingValuableLoot) {
                  this.state.lastTraceMessages.remove(CARRYING_LOOT_CLEAR_TRACE_KEY);
               }

               this.updateWardenThreatAvoidances();
               this.updateChestReadinessObservations();
               this.getTraceRecorder().recordTick();
               if (this.state.phase != AutoLooter.Phase.TOUR
                  && this.state.phase != AutoLooter.Phase.RUSH
                  && this.state.phase != AutoLooter.Phase.LOOT
                  && this.state.phase != AutoLooter.Phase.FLEE
                  && this.state.phase != AutoLooter.Phase.END_RUN
                  && this.state.phase != AutoLooter.Phase.END_POTS) {
                  this.setForcedSneaking(false);
               }

               if (this.state.phase == AutoLooter.Phase.TOUR
                  || this.state.phase == AutoLooter.Phase.RUSH
                  || this.state.phase == AutoLooter.Phase.LOOT
                  || this.state.phase == AutoLooter.Phase.FLEE) {
                  this.updateWardenSneaking();
               } else if (this.state.wardenSneaking) {
                  this.state.wardenSneaking = false;
                  this.setSneakInput(this.state.forcedSneaking);
               }

               this.repairStuckSneakKey();
               if (this.state.forwardWalking && this.state.phase != AutoLooter.Phase.END_DIVE && this.state.phase != AutoLooter.Phase.END_POTS) {
                  this.state.forwardWalking = false;
                  this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
               }

               if (this.isInEndEnvironment() && mc.player.containerMenu != mc.player.inventoryMenu && this.state.foreignWindowCloseTimer.hasElapsed(FOREIGN_WINDOW_CLOSE_INTERVAL_MILLIS, true)) {
                  mc.player.closeContainer();
                  this.traceLooterMessage(FOREIGN_WINDOW_CLOSED_MESSAGE);
               }

               if (this.state.brushingHeld && this.state.phase != AutoLooter.Phase.END_POTS) {
                  this.state.brushingHeld = false;
                  this.setUsingMainHandItem(false);
                  this.traceLooterMessage(INTERRUPTED_BRUSHING_MESSAGE);
               }

               if (this.state.jumpPulse && this.state.phase != AutoLooter.Phase.END_JUMP) {
                  this.state.jumpPulse = false;
                  this.setBaritoneInputForced(Input.JUMP, false);
               }

               if (this.state.smoothRotationTargetAtMillis != 0L && monotonicTimeMillis() - this.state.smoothRotationTargetAtMillis > AIM_TARGET_EXPIRY_MILLIS) {
                  this.releaseSmoothRotationTarget();
               }

               if (this.state.phase != AutoLooter.Phase.LOOT
                  && this.state.phase != AutoLooter.Phase.RUSH
                  && this.state.phase != AutoLooter.Phase.END_POTS
                  && this.state.phase != AutoLooter.Phase.END_DIVE) {
                  this.releaseChestAim();
               }

               this.setLooterRotationOwnership(this.state.phase == AutoLooter.Phase.RESTOCK || this.state.phase == AutoLooter.Phase.DEPOSIT || this.state.phase == AutoLooter.Phase.END_DIVE || this.state.aimingAtInteractionTarget);
               if (!this.handleUnexpectedEndSurfaceHeight()) {
                  this.updateCombatFreeSinceTime();
                  if (this.handleDamageOrLowHealthRecovery()) {
                     boolean recentDamage = this.wasDamagedRecently();
                     this.tryEmergencySaveWhileMoving(recentDamage ? IMMEDIATE_ESCAPE_CAUSE_LABEL : DELAYED_ESCAPE_CAUSE_LABEL, recentDamage);
                  } else if (this.tryHandleWardenEscape()) {
                     this.tryEmergencySaveWhileMoving(FARM_RETURN_CAUSE_LABEL, false);
                  } else if (!this.handleNearbyForeignPlayer()) {
                     if (!this.tickIdleBreak()) {
                        switch (this.state.phase) {
                           case FARM:
                              this.tickAnarchyJoin(this.getActiveFarmAnarchy(), AutoLooter.Phase.CHECK, FARM_JOIN_TRACE_LABEL);
                              break;
                           case CHECK:
                              if (this.isEndMode()) {
                                 this.tickEndPortalCheck();
                              } else {
                                 this.tickSupplyAndFarmReadiness();
                              }
                              break;
                           case CALM:
                              this.tickCombatCooldown();
                              break;
                           case SAVE:
                              this.tickAnarchyJoin(this.getSaveAnarchy(), !this.state.saveRequested && !this.state.carryingValuableLoot ? AutoLooter.Phase.RESTOCK : AutoLooter.Phase.DEPOSIT, SAVE_JOIN_TRACE_LABEL);
                              break;
                           case RESTOCK:
                              this.tickSupplyRestock();
                              break;
                           case BACK:
                              this.tickAnarchyJoin(this.getActiveFarmAnarchy(), !this.isEndMode() && !this.isCopperMode() ? AutoLooter.Phase.DRINK : AutoLooter.Phase.CHECK, BACK_JOIN_TRACE_LABEL);
                              break;
                           case DRINK:
                              this.tickSupplyDrinking();
                              break;
                           case TOUR:
                              if (this.isCopperMode()) {
                                 this.state.phase = AutoLooter.Phase.END_POTS;
                                 this.state.endTargetPosition = null;
                                 this.state.endTargetsMissingSinceMillis = monotonicTimeMillis();
                                 this.state.phaseActionTimer.reset();
                                 this.traceLooterMessage(END_POTS_STARTED_MESSAGE);
                              } else {
                                 this.tickChestTour();
                              }
                              break;
                           case RUSH:
                              this.tickChestRace();
                              break;
                           case LOOT:
                              this.tickChestLoot();
                              break;
                           case FLEE:
                              this.tickFleeAndCombatWait();
                              break;
                           case DEPOSIT:
                              this.tickLootDeposit();
                              break;
                           case END_JUMP:
                              this.tickEndPortalEntry();
                              break;
                           case END_RUN:
                              this.tickEndCenterTravel();
                              break;
                           case END_DIVE:
                              this.tickEndCenterDive();
                              break;
                           case END_POTS:
                              this.tickEndPotAndSandFarming();
                              break;
                           case HUB:
                              this.tickHubWait();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void addEntityIdCooldown(int entityId, long durationMillis) {
      if (this.state.entityIdCooldowns.size() >= 64) {
         this.pruneExpiryMap(this.state.entityIdCooldowns);
      }

      this.state.entityIdCooldowns.put(entityId, monotonicTimeMillis() + durationMillis);
   }

   private void showPersistentFailureNotification(String title, String description) {
      try {
         BritvaClient.getInstance()
            .notifications
            .builder(NotificationManager.NotificationType.BAD, 119, title + " — " + BotSessionManager.getInstance().getCurrentAccountName())
            .description(description)
            .action(FAILURE_NOTIFICATION_DISMISS_LABEL, 73, null)
            .untilDismissed()
            .show();
      } catch (Throwable notificationFailure) {
      }

      try {
         mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL, 1.0F));
      } catch (Throwable soundFailure) {
      }
   }

   private void setForcedSneaking(boolean sneaking) {
      if (this.state.forcedSneaking != sneaking) {
         this.state.forcedSneaking = sneaking;
         this.state.sneakStartedAtMillis = monotonicTimeMillis();
         this.setSneakInput(sneaking);
      }
   }

   private void takeRequiredSuppliesFromMenu(ChestMenu supplyMenu) {
      if (this.state.needsSpeedRestock && !this.state.speedRestockExhausted && !this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
         boolean tookSpeedPotion = this.takeOneSupplyItemFromMenu(supplyMenu, this::isSpeedTwoPotion, TAKE_SPEED_SUPPLY_LABEL);
         this.state.speedRestockExhausted = !tookSpeedPotion;
         if (tookSpeedPotion) {
            this.state.speedRestockRetryAtMillis = 0L;
         }
      } else if (this.state.needsInvisibilityRestock && !this.state.invisibilityRestockExhausted && !this.hasInventoryStackMatching(this::isInvisibilityPotion)) {
         this.state.invisibilityRestockExhausted = !this.takeOneSupplyItemFromMenu(supplyMenu, this::isInvisibilityPotion, TAKE_INVISIBILITY_SUPPLY_LABEL);
      } else {
         if (this.state.needsFoodRestock && !this.state.foodRestockExhausted && sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount()) {
            this.state.foodRestockExhausted = !this.takeOneSupplyItemFromMenu(supplyMenu, stack -> stack.getItem() == Items.GOLDEN_CARROT, TAKE_FOOD_SUPPLY_LABEL);
         }
      }
   }

   private boolean isCarriedLootThreatenedByWarden() {
      if (!this.state.carryingValuableLoot) {
         return false;
      }

      double[] threatData = this.scanNearestWardenThreat();
      return threatData[0] >= 0.0 && (threatData[1] >= CARRIED_LOOT_WARDEN_ANGER_THRESHOLD || threatData[2] != 0.0);
   }

   private boolean handleUnsafeHeldItemBeforeContainerOpen() {
      Inventory inventory = mc.player.getInventory();
      if (this.isSafeHeldStackForContainerOpen(inventory.getItem(inventory.selected))) {
         return false;
      }

      int safeHotbarSlot = -1;

      for (int emptyHotbarSlot = 0; emptyHotbarSlot < 9; emptyHotbarSlot++) {
         if (inventory.getItem(emptyHotbarSlot).isEmpty()) {
            safeHotbarSlot = emptyHotbarSlot;
            break;
         }
      }

      if (safeHotbarSlot < 0) {
         for (int usableHotbarSlot = 0; usableHotbarSlot < 9; usableHotbarSlot++) {
            if (this.isSafeHeldStackForContainerOpen(inventory.getItem(usableHotbarSlot))) {
               safeHotbarSlot = usableHotbarSlot;
               break;
            }
         }
      }

      if (safeHotbarSlot < 0) {
         if (!this.isInventoryInteractionBlocked() && this.state.inventoryActionTimer.hasElapsed(UNSAFE_HAND_SWAP_INTERVAL_MILLIS, true) && this.ensureMovementStoppedForAim()) {
            for (int emptyInventorySlot = 9; emptyInventorySlot < 36; emptyInventorySlot++) {
               if (inventory.getItem(emptyInventorySlot).isEmpty()) {
                  mc.gameMode
                     .handleInventoryMouseClick(
                        mc.player.inventoryMenu.containerId, emptyInventorySlot, inventory.selected, ClickType.SWAP, mc.player
                     );
                  this.markHandInventoryChanged();
                  this.traceLooterMessage("рука занята опасным — убрал в рюкзак, слот " + emptyInventorySlot);
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         inventory.selected = safeHotbarSlot;
         this.traceChangedMessage(SAFE_HOTBAR_SELECTION_TRACE_KEY, "перед бочкой беру слот " + safeHotbarSlot);
         return true;
      }
   }

   private BlockPos findSoonestUnvisitedTimedChestWithin(long maxRemainingSeconds, double radius) {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      long bestRemainingMillis = INITIAL_UNVISITED_CHEST_REMAINING_MILLIS;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         if (chestInfo.readyAtMillis > 0L
            && !this.state.lootedChestPositions.contains(entry.getKey())
            && !this.isChestCovered(entry.getKey())) {
            long remainingMillis = chestInfo.readyAtMillis - nowMillis;
            if (remainingMillis > 0L
               && remainingMillis <= maxRemainingSeconds * UNVISITED_CHEST_MILLIS_PER_SECOND
               && !(this.horizontalDistanceSquaredToBlockCenter(entry.getKey()) > radius * radius)
               && remainingMillis < bestRemainingMillis) {
               bestRemainingMillis = remainingMillis;
               bestPosition = entry.getKey();
            }
         }
      }

      return bestPosition;
   }

   private int getChestsPerSave() {
      return Math.max(1, Math.min(3, Math.round(this.maxChestsSetting.getValue())));
   }

   private boolean isEndMode() {
      return this.isLootServerSelected(END_MODE_VALUE);
   }

   private BlockPos getPositionIfWithinRadius(BlockPos position, double radius) {
      return position != null && this.horizontalDistanceSquaredToBlockCenter(position) <= radius * radius
         ? position
         : null;
   }

   IBaritone getTraceBaritone() {
      return this.getSessionBaritone();
   }

   private void stopEndMovementAndAim() {
      if (this.state.forwardWalking) {
         this.state.forwardWalking = false;
         this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
      }

      this.setLooterRotationOwnership(false);
      this.releaseSmoothRotationTarget();
   }

   private BlockPos findNearestEndLootTarget(boolean brushOnly, Player excludedPlayer) {
      return this.findNearestEndLootTarget(brushOnly, excludedPlayer, null);
   }

   private boolean needsSuppliesBeforeFarming() {
      boolean missingSpeed = !this.hasMovementSpeedEffect();
      boolean missingInvisibility = !this.hasInvisibilityOrGlowingEffect();
      boolean missingFood = !sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT);
      if (!missingSpeed && !missingInvisibility && !missingFood) {
         return false;
      } else if ((!missingSpeed || !this.hasInventoryStackMatching(this::isSpeedTwoPotion)) && (!missingInvisibility || !this.hasInventoryStackMatching(this::isInvisibilityPotion))) {
         long nowMillis = monotonicTimeMillis();
         return nowMillis < this.state.restockRetryAtMillis
            ? false
            : missingSpeed && nowMillis >= this.state.speedRestockRetryAtMillis || missingInvisibility || missingFood;
      } else {
         return true;
      }
   }

   private BlockHitResult raycastSessionBlocks(double range) {
      return sg.SessionBlockRaycast.raycast(range, true);
   }

   private AutoLooter.ClaimKey createClaimKey(BlockPos position) {
      if (position == null) {
         return null;
      }

      int currentAnarchy = this.getCurrentAnarchy();
      return currentAnarchy <= 0 ? null : new AutoLooter.ClaimKey(currentAnarchy, position.immutable());
   }

   private void tickLootDeposit() {
      this.releaseExpiredAimStop();
      if (mc.player.containerMenu instanceof ChestMenu depositMenu) {
         if (!this.isContainerMenuWithinReachOf(this.state.lootDepositChestPosition)) {
            this.traceChangedMessage(DEPOSIT_FOREIGN_MENU_TRACE_KEY, DEPOSIT_FOREIGN_MENU_MESSAGE);
            mc.player.closeContainer();
         } else {
            this.state.lastTraceMessages.remove(DEPOSIT_CLEAR_MENU_TRACE_KEY);
            if (this.state.containerWindowOpenedAtMillis == 0L) {
               this.state.containerWindowOpenedAtMillis = monotonicTimeMillis();
            }

            if (monotonicTimeMillis() - this.state.containerWindowOpenedAtMillis >= DEPOSIT_CONTENT_SETTLE_MILLIS) {
               this.state.containerWindowOpenedAtMillis = 0L;
               int depositedStacks = this.depositSelectedLootFromMenu(depositMenu);
               mc.player.closeContainer();
               this.traceLooterMessage(
                  "сейв: сложил "
                     + depositedStacks
                     + " стопок"
                     + (this.state.discardableStackCount > 0 ? "; мусор (" + this.state.discardableStackCount + " стопок) в сундук не кладу — выкину на ферме перед следующим уходом" : "")
               );
               if (this.state.undepositedLootStackCount > 0) {
                  this.state.consecutiveIncompleteDeposits++;
                  if (AutoLooterPolicy.shouldStopForFullSave(this.state.consecutiveIncompleteDeposits)) {
                     this.showPersistentFailureNotification(DEPOSIT_FULL_FAILURE_TITLE, "Не влезло " + this.state.undepositedLootStackCount + " стопок. Бот стоит на сейве — освободи место и включи лутер снова.");
                     this.disableCurrentOwnerWithReason("сундук сейва забит: " + this.state.consecutiveIncompleteDeposits + " сдачи подряд не влезли, в карманах " + this.state.undepositedLootStackCount + " стопок");
                     return;
                  }

                  this.traceLooterMessage("сундук сейва не принял " + this.state.undepositedLootStackCount + " стопок — если не влезет и в следующий раз, остановлюсь");
               } else {
                  this.state.consecutiveIncompleteDeposits = 0;
               }

               this.state.saveRequested = false;
               this.state.lastUnsuccessfulSaveAtMillis = 0L;
               this.state.lootedChestCount = 0;
               this.state.lootedChestPositions.clear();
               this.state.needsSpeedRestock = this.state.rememberedSpeedRemainingSeconds >= 0L && this.state.rememberedSpeedRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isSpeedTwoPotion);
               this.state.needsInvisibilityRestock = this.state.rememberedInvisibilityRemainingSeconds >= 0L && this.state.rememberedInvisibilityRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isInvisibilityPotion);
               this.state.needsFoodRestock = sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
               if (!this.state.needsSpeedRestock && !this.state.needsInvisibilityRestock && !this.state.needsFoodRestock && !this.hasReturnableExcessSupplies()) {
                  this.state.phase = AutoLooter.Phase.BACK;
                  this.state.joinCommandSent = false;
                  this.state.phaseActionTimer.reset();
                  this.traceLooterMessage(DEPOSIT_FINISHED_BACK_MESSAGE);
               } else {
                  this.state.phase = AutoLooter.Phase.RESTOCK;
                  this.state.supplyContainerPosition = null;
                  this.state.supplyOpenAttempts = 0;
                  this.state.speedRestockExhausted = false;
                  this.state.invisibilityRestockExhausted = false;
                  this.state.foodRestockExhausted = false;
                  this.state.phaseActionTimer.reset();
                  this.traceLooterMessage("после сейва к бочке: " + this.describeMissingSupplies(this.state.needsSpeedRestock, this.state.needsInvisibilityRestock, this.state.needsFoodRestock) + (this.hasReturnableExcessSupplies() ? DEPOSIT_OPTIONAL_SUPPLIES_SUFFIX : ""));
               }
            }
         }
      } else if (!this.state.targetCheckTimer.hasElapsed(DEPOSIT_TARGET_CHECK_INTERVAL_MILLIS, true)) {
         if (this.state.lootDepositChestPosition != null) {
            this.rotateTowardTargetPosition(this.findVisibleBlockAimPoint(this.state.lootDepositChestPosition));
         }
      } else {
         if (this.state.lootDepositChestPosition != null && !(mc.level.getBlockState(this.state.lootDepositChestPosition).getBlock() instanceof ChestBlock)) {
            this.traceLooterMessage("сундук сейва " + formatBlockPosition(this.state.lootDepositChestPosition) + " — уже не сундук — выбираю заново");
            this.state.lootDepositChestPosition = null;
         }

         if (this.state.lootDepositChestPosition == null) {
            this.state.lootDepositChestPosition = this.findLootDepositChest(DEPOSIT_CHEST_SEARCH_RADIUS);
            this.state.depositOpenAttempts = 0;
            this.state.depositRayMissingSinceMillis = 0L;
            this.state.depositApproachRetries = 0;
            if (this.state.lootDepositChestPosition == null) {
               if (this.state.storageSearchTimer.hasElapsed(MISSING_DEPOSIT_CHEST_RETRY_MILLIS, true)) {
                  ClientChat.send(MISSING_DEPOSIT_CHEST_COMMAND);
                  this.finishUnsuccessfulSaveTrip(MISSING_DEPOSIT_CHEST_CAUSE);
               }

               return;
            }

            this.state.phaseActionTimer.setElapsed(DEPOSIT_INITIAL_ACTION_ELAPSED_MILLIS);
            this.traceLooterMessage("иду к сундуку сейва " + this.state.lootDepositChestPosition.getX() + " " + this.state.lootDepositChestPosition.getY() + " " + this.state.lootDepositChestPosition.getZ());
         }

         if (mc.player.distanceToSqr(Vec3.atCenterOf(this.state.lootDepositChestPosition)) <= DEPOSIT_NEAR_CHEST_DISTANCE_SQUARED && this.isBaritonePathing()) {
            this.cancelAllPathing();
         }

         this.rotateTowardTargetPosition(this.findVisibleBlockAimPoint(this.state.lootDepositChestPosition));
         BlockPos aimedPosition = this.getAimedContainerHalf(this.state.lootDepositChestPosition);
         boolean rayStable = aimedPosition != null && this.isAimedBlockStable(aimedPosition, mc.player.blockInteractionRange());
         if (aimedPosition != null) {
            this.state.depositRayMissingSinceMillis = 0L;
            if (!rayStable) {
               this.traceChangedMessage(DEPOSIT_UNSTABLE_RAY_TRACE_KEY, DEPOSIT_UNSTABLE_RAY_MESSAGE);
            } else {
               this.state.lastTraceMessages.remove(DEPOSIT_CLEAR_RAY_TRACE_KEY);
               if (!this.handleUnsafeHeldItemBeforeContainerOpen()) {
                  if (this.state.phaseActionTimer.hasElapsed(DEPOSIT_CLICK_INTERVAL_MILLIS, true)) {
                     this.clickChestTop(aimedPosition, this.state.depositOpenAttempts);
                     if (++this.state.depositOpenAttempts > 3) {
                        this.finishUnsuccessfulSaveTrip(DEPOSIT_TOO_MANY_CLICKS_CAUSE);
                     }
                  }
               }
            }
         } else {
            long nowMillis = monotonicTimeMillis();
            if (this.state.depositRayMissingSinceMillis == 0L) {
               this.state.depositRayMissingSinceMillis = nowMillis;
            }

            if (nowMillis - this.state.depositRayMissingSinceMillis > DEPOSIT_RAY_MISSING_TIMEOUT_MILLIS) {
               if (++this.state.depositApproachRetries > 2) {
                  this.finishUnsuccessfulSaveTrip(DEPOSIT_TOO_MANY_APPROACHES_CAUSE);
                  return;
               }

               this.traceLooterMessage("8 сек не могу поймать сундук сейва прицелом — подхожу вплотную (" + this.state.depositApproachRetries + "-й подход)");
               this.requestBaritoneNearPath(this.state.lootDepositChestPosition, 1);
               this.state.depositRayMissingSinceMillis = 0L;
            }
         }
      }
   }

   private void tickSupplyRestock() {
      if (this.hasPendingRequiredSupplyRestock() || this.hasReturnableExcessSupplies()) {
         if (mc.player.containerMenu instanceof ChestMenu supplyMenu) {
            if (!this.isContainerMenuWithinReachOf(this.state.supplyContainerPosition)) {
               this.traceChangedMessage(SUPPLY_FOREIGN_MENU_TRACE_KEY, SUPPLY_FOREIGN_MENU_MESSAGE);
               mc.player.closeContainer();
            } else {
               this.state.lastTraceMessages.remove(SUPPLY_CLEAR_MENU_TRACE_KEY);
               if (this.state.phaseActionTimer.hasElapsed(SUPPLY_TRANSFER_INTERVAL_MILLIS, true)) {
                  if (!this.returnExcessSuppliesToMenu(supplyMenu)) {
                     if (this.hasNoRequiredSuppliesInMenu(supplyMenu) && !this.state.supplyContentsWaitCompleted) {
                        long nowMillis = monotonicTimeMillis();
                        int occupiedSlots = 0;

                        for (int slotIndex = 0;
                           slotIndex < supplyMenu.getContainer().getContainerSize();
                           slotIndex++
                        ) {
                           if (!supplyMenu.getSlot(slotIndex).getItem().isEmpty()) {
                              occupiedSlots++;
                           }
                        }

                        if (this.state.emptySupplyContentsSeenAtMillis == 0L) {
                           this.state.emptySupplyContentsSeenAtMillis = nowMillis;
                           this.state.previousSupplyOccupiedSlotCount = occupiedSlots;
                           this.state.supplyContentsChangedAtMillis = nowMillis;
                        } else {
                           if (occupiedSlots != this.state.previousSupplyOccupiedSlotCount) {
                              this.state.previousSupplyOccupiedSlotCount = occupiedSlots;
                              this.state.supplyContentsChangedAtMillis = nowMillis;
                           }

                           if (AutoLooterPolicy.areContainerContentsSettled(nowMillis, this.state.emptySupplyContentsSeenAtMillis, this.state.supplyContentsChangedAtMillis, occupiedSlots)) {
                              this.state.supplyContentsWaitCompleted = true;
                              this.state.supplyReopenNotBeforeMillis = monotonicTimeMillis() + SUPPLY_CONTENT_REOPEN_DELAY_MILLIS;
                              this.traceLooterMessage(SUPPLY_CONTENT_WAIT_MESSAGE);
                              mc.player.closeContainer();
                           }
                        }
                     } else {
                        this.state.emptySupplyContentsSeenAtMillis = 0L;
                        this.takeRequiredSuppliesFromMenu(supplyMenu);
                     }
                  }
               }
            }
         } else {
            if (this.state.supplyReopenNotBeforeMillis != 0L) {
               if (monotonicTimeMillis() < this.state.supplyReopenNotBeforeMillis) {
                  return;
               }

               this.state.supplyReopenNotBeforeMillis = 0L;
               this.state.speedRestockExhausted = false;
               this.state.invisibilityRestockExhausted = false;
               this.state.foodRestockExhausted = false;
               this.state.phaseActionTimer.setElapsed(SUPPLY_REOPEN_ACTION_ELAPSED_MILLIS);
               this.traceLooterMessage(SUPPLY_REOPEN_MESSAGE);
            }

            if (!this.state.targetCheckTimer.hasElapsed(SUPPLY_TARGET_CHECK_INTERVAL_MILLIS, true)) {
               if (this.state.supplyContainerPosition != null) {
                  this.rotateTowardTargetPosition(this.findVisibleBlockAimPoint(this.state.supplyContainerPosition));
               }
            } else {
               if (this.state.supplyContainerPosition != null && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.supplyContainerPosition)) > SUPPLY_WRONG_STORAGE_DISTANCE_SQUARED) {
                  this.traceLooterMessage(
                     "цель припасов "
                        + formatBlockPosition(this.state.supplyContainerPosition)
                        + " оказалась в "
                        + (int)Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.supplyContainerPosition)))
                        + " бл — это не наш склад, выбираю заново"
                  );
                  this.state.supplyContainerPosition = null;
                  this.state.supplyRayUnstableSinceMillis = 0L;
               }

               if (this.state.supplyContainerPosition != null && !sg.StorageTargetSearch.isSupplyContainer(mc.level, this.state.supplyContainerPosition)) {
                  this.traceLooterMessage(
                     "цель припасов "
                        + formatBlockPosition(this.state.supplyContainerPosition)
                        + " — уже не контейнер («"
                        + mc.level.getBlockState(this.state.supplyContainerPosition).getBlock().getName().getString()
                        + "») — выбираю заново"
                  );
                  this.state.supplyContainerPosition = null;
                  this.state.supplyRayUnstableSinceMillis = 0L;
               }

               if (this.state.supplyContainerPosition == null) {
                  this.state.supplyContainerPosition = sg.StorageTargetSearch.findBestNearby(mc.level, mc.player, SUPPLY_CONTAINER_SEARCH_RADIUS, this::hasClearBlockLineOfSight);
                  this.state.supplyOpenAttempts = 0;
                  this.state.supplyRayMissingSinceMillis = 0L;
                  this.state.supplyAimRetries = 0;
                  if (this.state.supplyContainerPosition == null) {
                     if (this.state.storageSearchTimer.hasElapsed(MISSING_SUPPLY_CONTAINER_RETRY_MILLIS, true)) {
                        ClientChat.send(MISSING_SUPPLY_CONTAINER_COMMAND);
                        this.traceInteractionDiagnostics(MISSING_SUPPLY_CONTAINER_CAUSE);
                        this.finishRestockAfterFailure();
                     }

                     return;
                  }

                  this.state.phaseActionTimer.setElapsed(SUPPLY_INITIAL_ACTION_ELAPSED_MILLIS);
                  this.traceLooterMessage(
                     "беру припасы: "
                        + sg.StorageTargetSearch.describe(mc.level, this.state.supplyContainerPosition)
                        + " "
                        + this.state.supplyContainerPosition.getX()
                        + " "
                        + this.state.supplyContainerPosition.getY()
                        + " "
                        + this.state.supplyContainerPosition.getZ()
                  );
               }

               if (this.isBaritonePathing()) {
                  this.cancelAllPathing();
               }

               this.rotateTowardTargetPosition(this.findVisibleBlockAimPoint(this.state.supplyContainerPosition));
               BlockPos aimedPosition = this.getAimedContainerHalf(this.state.supplyContainerPosition);
               boolean rayStable = aimedPosition != null
                  && this.isAimedBlockStable(aimedPosition, mc.player.blockInteractionRange());
               if (aimedPosition != null) {
                  this.state.supplyRayMissingSinceMillis = 0L;
                  if (!rayStable) {
                     if (this.state.supplyRayUnstableSinceMillis == 0L) {
                        this.state.supplyRayUnstableSinceMillis = monotonicTimeMillis();
                     } else if (monotonicTimeMillis() - this.state.supplyRayUnstableSinceMillis > SUPPLY_UNSTABLE_RAY_TIMEOUT_MILLIS) {
                        this.state.supplyRayUnstableSinceMillis = 0L;
                        this.traceLooterMessage("луч на " + formatBlockPosition(this.state.supplyContainerPosition) + " не устоялся за 4 сек — выбираю цель заново");
                        this.state.supplyContainerPosition = null;
                        this.releaseChestAim();
                        return;
                     }

                     this.traceChangedMessage(SUPPLY_UNSTABLE_RAY_TRACE_KEY, SUPPLY_UNSTABLE_RAY_MESSAGE);
                  } else {
                     this.state.supplyRayUnstableSinceMillis = 0L;
                     this.state.lastTraceMessages.remove(SUPPLY_CLEAR_RAY_TRACE_KEY);
                     if (this.handleUnsafeHeldItemBeforeContainerOpen()) {
                        this.traceChangedMessage(SUPPLY_UNSAFE_HAND_TRACE_KEY, SUPPLY_UNSAFE_HAND_MESSAGE);
                     } else {
                        this.state.lastTraceMessages.remove(SUPPLY_CLEAR_HAND_TRACE_KEY);
                        if (this.state.phaseActionTimer.hasElapsed(SUPPLY_CLICK_INTERVAL_MILLIS, true)) {
                           this.clickChestTop(aimedPosition, this.state.supplyOpenAttempts);
                           this.state.supplyOpenAttempts++;
                           if (this.state.supplyOpenAttemptsStartedAtMillis == 0L) {
                              this.state.supplyOpenAttemptsStartedAtMillis = monotonicTimeMillis();
                           }

                           if (monotonicTimeMillis() - this.state.supplyOpenAttemptsStartedAtMillis > SUPPLY_OPEN_ATTEMPTS_TIMEOUT_MILLIS) {
                              if (!this.state.supplyReconnectAttempted) {
                                 this.state.supplyReconnectAttempted = true;
                                 this.state.supplyOpenAttempts = 0;
                                 this.state.supplyOpenAttemptsStartedAtMillis = 0L;
                                 this.state.supplyContainerPosition = null;
                                 this.traceInteractionDiagnostics(SUPPLY_RECONNECT_CAUSE);
                                 this.traceLooterMessage(SUPPLY_RECONNECT_MESSAGE);
                                 this.state.phase = AutoLooter.Phase.SAVE;
                                 this.state.joinCommandSent = false;
                                 this.state.phaseActionTimer.reset();
                                 return;
                              }

                              this.traceLooterMessage(SUPPLY_OPEN_FAILED_MESSAGE);
                              this.finishRestockAfterFailure();
                           }
                        }
                     }
                  }
               } else {
                  long rayMissingNowMillis = monotonicTimeMillis();
                  if (this.state.supplyRayMissingSinceMillis == 0L) {
                     this.state.supplyRayMissingSinceMillis = rayMissingNowMillis;
                  }

                  if (rayMissingNowMillis - this.state.supplyRayMissingSinceMillis > SUPPLY_RAY_MISSING_TIMEOUT_MILLIS) {
                     Vec3 targetAimPosition = this.findVisibleBlockAimPoint(this.state.supplyContainerPosition);
                     BlockHitResult rayHit = this.raycastSessionBlocks(mc.player.blockInteractionRange());
                     this.traceLooterMessage(
                        "не поймать бочку: целюсь в "
                           + formatVector(targetAimPosition)
                           + ", я "
                           + formatVector(mc.player.getEyePosition())
                           + ", угол "
                           + (int)mc.player.getYRot()
                           + "/"
                           + (int)mc.player.getXRot()
                           + ", под лучом "
                           + (
                              rayHit == null
                                 ? NO_RAY_HIT_LABEL
                                 : rayHit.getBlockPos().toShortString()
                                    + " ("
                                    + mc.level.getBlockState(rayHit.getBlockPos()).getBlock()
                                    + ")"
                           )
                           + ", путь "
                           + this.formatYesNo(this.isBaritonePathing())
                     );
                     this.state.cachedAimBlockPosition = null;
                     this.state.cachedAimPoint = null;
                     this.state.cachedAimEyePosition = null;
                     this.cancelAllPathing();
                     if (++this.state.supplyAimRetries > 3) {
                        this.traceLooterMessage(SUPPLY_AIM_RETRIES_EXHAUSTED_MESSAGE);
                        this.finishRestockAfterFailure();
                        return;
                     }

                     this.traceLooterMessage("прицел не встаёт (" + this.state.supplyAimRetries + "-й заход) — перевыбираю точку, с места");
                     this.traceInteractionDiagnostics(SUPPLY_AIM_RETRY_CAUSE);
                     this.state.supplyRayMissingSinceMillis = 0L;
                  }
               }
            }
         }
      } else if (mc.player.containerMenu != mc.player.inventoryMenu) {
         mc.player.closeContainer();
      } else {
         this.finishSupplyRestock();
      }
   }

   int getTraceEmptyInventorySlots() {
      return this.countEmptyInventorySlots();
   }

   private boolean handleNearbyForeignPlayer() {
      int currentAnarchy = this.getCurrentAnarchy();
      if (currentAnarchy <= 0 || currentAnarchy != this.getActiveFarmAnarchy() || BossHealthOverlay.isHub || this.isFarFromCurrentAnarchyFarmSpot()) {
         this.state.evadingForeignPlayer = false;
         return false;
      }

      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         return false;
      }

      boolean inCombat = !this.isCombatFreeAndSettled();
      double foreignPlayerDistance = this.nearestForeignPlayerDistance();
      Player nearestForeignPlayer = this.findNearbyRememberedKiller();
      if (nearestForeignPlayer != null) {
         foreignPlayerDistance = Math.min(foreignPlayerDistance, AutoLooterPolicy.normalizeWardenDistance(nearestForeignPlayer.distanceTo(mc.player)));
      }

      int evasionAction = AutoLooterPolicy.getPlayerAvoidanceAction(foreignPlayerDistance, this.state.evadingForeignPlayer, this.state.carryingValuableLoot, inCombat);
      if (evasionAction == 0) {
         if (this.state.evadingForeignPlayer) {
            this.state.evadingForeignPlayer = false;
            this.traceLooterMessage("игрок отстал (" + (foreignPlayerDistance == NO_FOREIGN_PLAYER_DISTANCE ? NO_FOREIGN_PLAYER_LABEL : (int)foreignPlayerDistance + " бл") + ") — возвращаюсь к делу");
         }

         return false;
      } else if (evasionAction == 2) {
         if (foreignPlayerDistance <= IMMEDIATE_FOREIGN_PLAYER_ESCAPE_DISTANCE) {
            if (!this.state.evadingForeignPlayer) {
               this.state.evadingForeignPlayer = true;
               this.state.threatEscapePosition = null;
            }

            this.releaseChestAim();
            this.state.waitingAtChest = false;
            this.tickThreatEscapeMovement();
            this.tryEmergencySaveWhileMoving("чужой игрок в " + (int)foreignPlayerDistance + " бл", true);
            return true;
         } else {
            this.state.evadingForeignPlayer = false;
            if (this.state.phase != AutoLooter.Phase.SAVE) {
               this.traceLooterMessage("чужой игрок в " + (int)foreignPlayerDistance + " бл, лут при мне, кт нет — встаю выкинуть мусор и ухожу на сейв");
               this.state.saveRequested = true;
               this.cancelAllPathing();
               this.releaseChestAim();
               this.state.phase = AutoLooter.Phase.SAVE;
               this.state.joinCommandSent = false;
               this.state.phaseActionTimer.reset();
            }

            return false;
         }
      } else {
         if (!this.state.evadingForeignPlayer) {
            this.state.evadingForeignPlayer = true;
            this.traceLooterMessage("чужой игрок в " + (int)foreignPlayerDistance + " бл" + (inCombat ? FOREIGN_PLAYER_COMBAT_SUFFIX : "") + " — отхожу" + (this.state.saveRequested ? FOREIGN_PLAYER_PENDING_SAVE_SUFFIX : ""));
            this.state.threatEscapePosition = null;
         }

         this.releaseChestAim();
         this.state.waitingAtChest = false;
         this.tickThreatEscapeMovement();
         return true;
      }
   }

   private void drainSessionChatQueue() {
      Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (sessionKey != null) {
         Queue<String> chatQueue = chatQueuesBySession.get(sessionKey);
         if (chatQueue != null) {
            boolean wasOwner = BotSessionManager.getInstance().isModuleActiveForCurrentSession(this);

            for (int lineIndex = 0;
               lineIndex < 64 && (!wasOwner || BotSessionManager.getInstance().isModuleActiveForCurrentSession(this));
               lineIndex++
            ) {
               String chatLine = chatQueue.poll();
               if (chatLine == null) {
                  break;
               }

               int traceCountBefore = this.getTraceRecorder().getNoteCount();

               try {
                  this.parseSessionChatLine(chatLine);
               } catch (Throwable chatParseFailure) {
                  this.traceLooterMessage("разбор строки чата упал: " + chatParseFailure);
               }

               this.getTraceRecorder().recordChat(chatLine, this.getTraceRecorder().getNoteCount() > traceCountBefore);
            }
         }
      }
   }

   private void configureLooterBaritoneSettings() {
      try {
         Settings settings = BaritoneAPI.getSettings();
         this.setBaritoneAllowBreakOverride(false);
         List<Block> blocksToAvoid = settings.blocksToAvoid.value;
         blocksToAvoid.remove(Blocks.SCULK_SENSOR);
         blocksToAvoid.remove(Blocks.CALIBRATED_SCULK_SENSOR);
         blocksToAvoid.remove(Blocks.SCULK_SHRIEKER);
         boolean relaxedPathActive = this.state.relaxGate.isActive(monotonicTimeMillis());
         settings.avoidance.value = !this.shouldIgnoreThreatAvoidanceForLoot() && !relaxedPathActive;
         settings.mobAvoidanceCoefficient.value = LOOTER_MOB_AVOIDANCE_COEFFICIENT;
         settings.mobAvoidanceRadius.value = 10;
         settings.jumpPenalty.value = LOOTER_JUMP_PENALTY;
         settings.costHeuristic.value = LOOTER_PATH_COST_HEURISTIC;
         settings.allowParkour.value = this.isCopperMode() || relaxedPathActive;
         settings.allowParkourAscend.value = this.isCopperMode() || relaxedPathActive;
         settings.smoothLook.value = true;
         if (settings.smoothLookSpeed.value <= 0.0 || settings.smoothLookSpeed.value >= 1.0) {
            settings.smoothLookSpeed.value = LOOTER_SMOOTH_LOOK_SPEED;
         }

         settings.freeLook.value = true;
         settings.blockFreeLook.value = true;
      } catch (Throwable settingsConfigurationFailure) {
      }
   }

   private void clearBaritoneThreatAvoidances() {
      if (this.getSessionBaritone() instanceof Baritone baritone) {
         baritone.setThreatAvoidances(null);
      }
   }

   private Vec3 getHorizontalMovementDirection() {
      Vec3 velocity = mc.player.getDeltaMovement();
      double horizontalSpeed = Math.sqrt(
         velocity.x * velocity.x + velocity.z * velocity.z
      );
      if (horizontalSpeed > MOVEMENT_DIRECTION_MIN_SPEED) {
         return new Vec3(velocity.x / horizontalSpeed, 0.0, velocity.z / horizontalSpeed);
      }

      double yawRadians = Math.toRadians(mc.player.getYRot());
      return new Vec3(-Math.sin(yawRadians), 0.0, Math.cos(yawRadians));
   }

   private void restoreChestHistory(BlockPos position, AutoLooter.ChestInfo chestInfo) {
      int currentAnarchy = this.getCurrentAnarchy();
      if (currentAnarchy > 0) {
         Map<BlockPos, long[]> historyByPosition = this.state.chestHistoryByAnarchy.get(currentAnarchy);
         if (historyByPosition != null) {
            long nowMillis = monotonicTimeMillis();
            historyByPosition.values().removeIf(expiryAndAttempts -> expiryAndAttempts[0] <= nowMillis);
            long[] historyEntry = historyByPosition.get(position);
            if (historyEntry != null) {
               chestInfo.retryNotBeforeMillis = Math.max(chestInfo.retryNotBeforeMillis, historyEntry[0]);
               chestInfo.retryBackoffLevel = (int)historyEntry[1];
            }
         }
      }
   }

   private boolean hasDiamondOrNetheriteArmor(Player player) {
      for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack armorStack = player.getItemBySlot(equipmentSlot);
         if (!armorStack.isEmpty()) {
            String itemPath = BuiltInRegistries.ITEM.getKey(armorStack.getItem()).getPath();
            if (itemPath.startsWith(DIAMOND_ARMOR_PREFIX) || itemPath.startsWith(NETHERITE_ARMOR_PREFIX)) {
               return true;
            }
         }
      }

      return false;
   }

   private void traceWorkflowPulse() {
      if (this.state.workflowPulseTimer.hasElapsed(WORKFLOW_PULSE_INTERVAL_MILLIS, true)) {
         BlockPos targetPosition = switch (this.state.phase) {
            case RESTOCK -> this.state.supplyContainerPosition;
            default -> null;
            case TOUR -> this.state.tourChestPosition;
            case RUSH -> this.state.raceChestPosition;
            case LOOT -> this.state.currentLootChestPosition;
            case DEPOSIT -> this.state.lootDepositChestPosition;
            case END_POTS -> this.state.endTargetPosition;
         };
         String targetDescription = targetPosition == null
            ? NO_PULSE_TARGET_LABEL
            : targetPosition.getX()
               + ","
               + targetPosition.getY()
               + ","
               + targetPosition.getZ()
               + " ("
               + (int)Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(targetPosition)))
               + " бл)";
         BlockPos soonestChestPosition = this.findEarliestReachableTimedChest();
         String soonestChestTimer = soonestChestPosition == null
            ? NO_PULSE_CHEST_TIMER_LABEL
            : (this.state.chestInfos.get(soonestChestPosition).readyAtMillis - monotonicTimeMillis()) / PULSE_CHEST_MILLIS_PER_SECOND + "с";
         String pulseDescription = this.state.phase
            + " поз="
            + (int)mc.player.getX()
            + ","
            + (int)mc.player.getY()
            + ","
            + (int)mc.player.getZ()
            + " цель="
            + targetDescription
            + " сундуков="
            + this.state.chestInfos.size()
            + " ближ="
            + soonestChestTimer
            + (this.getAlternateFarmAnarchy() > 0 ? " ферма=" + this.getActiveFarmAnarchy() + " (" + (monotonicTimeMillis() - this.state.farmSlotStartedAtMillis) / PULSE_FARM_MILLIS_PER_MINUTE + "/20 мин)" : "")
            + this.describeEndOrCopperFarmStatus()
            + " скор="
            + this.getActiveEffectRemainingSeconds(MobEffects.MOVEMENT_SPEED)
            + "с невид="
            + this.getActiveEffectRemainingSeconds(MobEffects.INVISIBILITY)
            + "с еда="
            + mc.player.getFoodData().getFoodLevel()
            + " хп="
            + (int)mc.player.getHealth()
            + " слотов="
            + this.countEmptyInventorySlots()
            + " рука="
            + this.describeMainHandItem()
            + " окно="
            + this.formatYesNo(mc.player.containerMenu != mc.player.inventoryMenu)
            + " движ="
            + this.formatYesNo(MovementDirectionUtils.isMoving())
            + " навод="
            + this.formatYesNo(this.state.aimingAtInteractionTarget)
            + " шуршу="
            + this.formatYesNo(this.state.brushingHeld)
            + " кт="
            + this.formatYesNo(ClientWorldUtils.isInCombat())
            + " лут-с-собой="
            + this.formatYesNo(this.state.saveRequested)
            + " лимиты[ваз="
            + this.state.lootedPotCount
            + "/"
            + this.getLootedPotsPerSave()
            + " песка="
            + this.state.brushedSandCount
            + "/"
            + this.getBrushedSandPerSave()
            + " лута="
            + this.state.lootedChestCount
            + "/"
            + this.getChestsPerSave()
            + "]";
         sg.ClientTraceLog.logLooter("[" + this.getSessionAccountName() + "] ПУЛЬС " + pulseDescription);
      }
   }

   private boolean isDecoratedPot(BlockPos position) {
      return mc.level.getBlockState(position).is(Blocks.DECORATED_POT);
   }

   private BlockPos findNearestEndLootTarget(boolean brushOnly) {
      return this.findNearestEndLootTarget(brushOnly, null, null);
   }

   private static long monotonicTimeMillis() {
      return System.nanoTime() / MONOTONIC_NANOS_PER_MILLISECOND;
   }

   private boolean tryRelaxedPathTo(String contextLabel, BlockPos position) {
      if (position == null || !this.state.relaxGate.tryEnter(monotonicTimeMillis())) {
         return false;
      } else if (!this.requestBaritoneNearPath(position, 1)) {
         this.state.relaxGate.reset();
         return false;
      } else {
         this.traceLooterMessage("(" + contextLabel + ") пути нет обычным ходом — пробую упрямо: паркур и без обхода мобов");
         return true;
      }
   }

   private boolean hasDiscardableInventoryStacks() {
      Inventory inventory = mc.player.getInventory();
      boolean[] retainedItemRules = new boolean[this.state.retainedInventoryStacks.size()];

      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         ItemStack stack = inventory.getItem(slotIndex);
         if (!stack.isEmpty() && !this.isLootStackSelected(stack) && !this.consumeRetainedStackMatch(stack, retainedItemRules)) {
            return true;
         }
      }

      return false;
   }

   private int readAnarchyFromScoreboard() {
      try {
         for (Objective objective : mc.level.getScoreboard().getObjectives()) {
            String objectiveTitle = objective.getDisplayName().getString();
            if (objectiveTitle.contains(SCOREBOARD_ANARCHY_TITLE_MARKER)) {
               String[] titleParts = objectiveTitle.split(SCOREBOARD_ANARCHY_TITLE_SEPARATOR);
               if (titleParts.length > 1) {
                  String anarchyDigits = titleParts[1].replaceAll(SCOREBOARD_ANARCHY_NON_DIGIT_PATTERN, "");
                  if (!anarchyDigits.isEmpty()) {
                     return Integer.parseInt(anarchyDigits);
                  }
               }
               break;
            }
         }
      } catch (Exception scoreboardParseFailure) {
      }

      return -1;
   }

   private int depositSelectedLootFromMenu(ChestMenu depositMenu) {
      int containerSlotCount = depositMenu.getContainer().getContainerSize();
      int depositedStacks = 0;
      this.state.undepositedLootStackCount = 0;
      this.state.discardableStackCount = 0;
      boolean[] retainedItemRules = new boolean[this.state.retainedInventoryStacks.size()];
      boolean keptFoodStack = false;
      boolean keptSpeedStack = false;
      boolean keptInvisibilityStack = false;

      for (int menuSlotIndex = containerSlotCount;
         menuSlotIndex < depositMenu.slots.size();
         menuSlotIndex++
      ) {
         ItemStack stack = depositMenu.getSlot(menuSlotIndex).getItem();
         if (!stack.isEmpty()) {
            if (!keptFoodStack && stack.getItem() == Items.GOLDEN_CARROT) {
               keptFoodStack = true;
            } else if (!keptSpeedStack && this.isSpeedTwoPotion(stack)) {
               keptSpeedStack = true;
            } else if (!keptInvisibilityStack && this.isInvisibilityPotion(stack)) {
               keptInvisibilityStack = true;
            } else if ((!this.isEndMode() || !this.isNamedFarmBrush(stack)) && !this.consumeRetainedStackMatch(stack, retainedItemRules)) {
               if (!this.isLootStackSelected(stack)) {
                  this.state.discardableStackCount++;
               } else {
                  mc.gameMode.handleInventoryMouseClick(depositMenu.containerId, menuSlotIndex, 0, ClickType.QUICK_MOVE, mc.player);
                  if (!depositMenu.getSlot(menuSlotIndex).getItem().isEmpty()) {
                     this.traceLooterMessage(
                        "сундук сейва НЕ ПРИНЯЛ «"
                           + depositMenu.getSlot(menuSlotIndex).getItem().getHoverName().getString()
                           + "» — похоже, он забит"
                     );
                     this.state.undepositedLootStackCount++;
                  } else {
                     depositedStacks++;
                  }
               }
            }
         }
      }

      return depositedStacks;
   }

   private static long randomTriangularMillis(long minMillis, long maxMillis) {
      double randomFraction = (random.nextDouble() + random.nextDouble()) / TRIANGULAR_RANDOM_SAMPLE_DIVISOR;
      return minMillis + Math.round(randomFraction * (maxMillis - minMillis));
   }

   private BlockPos findBestUntimedChestByDirection() {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      double bestScore = INITIAL_UNTIMED_CHEST_SCORE;
      Vec3 forwardDirection = this.getHorizontalMovementDirection();
      Vec3 playerPosition = mc.player.position();

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         if (entry.getValue().readyAtMillis <= 0L
            && nowMillis >= entry.getValue().retryNotBeforeMillis
            && !this.isChestCovered(entry.getKey())) {
            Vec3 chestCenter = Vec3.atCenterOf(entry.getKey());
            double distance = Math.sqrt(mc.player.distanceToSqr(chestCenter));
            double forwardAlignment = 1.0;
            double deltaX = chestCenter.x - playerPosition.x;
            double deltaZ = chestCenter.z - playerPosition.z;
            double horizontalDistance = Math.sqrt(
               deltaX * deltaX + deltaZ * deltaZ
            );
            if (forwardDirection != null && horizontalDistance > CHEST_ALIGNMENT_MIN_HORIZONTAL_DISTANCE) {
               forwardAlignment = (
                     forwardDirection.x * deltaX + forwardDirection.z * deltaZ
                  )
                  / horizontalDistance;
            }

            double score = AutoLooterPolicy.scoreDirectionalDistance(distance, forwardAlignment);
            if (AutoLooterPolicy.isReadyObservationRecent(entry.getValue().readyObservedAtMillis, nowMillis)) {
               score *= RECENT_READY_CHEST_SCORE_MULTIPLIER;
            } else if (AutoLooterPolicy.isChestTimerRecentlyExpired(entry.getValue().expiredReadyAtMillis, nowMillis)) {
               score *= RECENTLY_EXPIRED_CHEST_SCORE_MULTIPLIER;
            }

            if (score < bestScore) {
               bestScore = score;
               bestPosition = entry.getKey();
            }
         }
      }

      return bestPosition;
   }

   private String fingerprintChestContents(ChestMenu chestMenu) {
      StringBuilder fingerprint = new StringBuilder();
      int containerSlotCount = chestMenu.getContainer().getContainerSize();

      for (int slotIndex = 0; slotIndex < containerSlotCount; slotIndex++) {
         ItemStack stack = chestMenu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()) {
            fingerprint.append(slotIndex)
               .append(':')
               .append(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())
               .append('x')
               .append(stack.getCount())
               .append(';');
         }
      }

      return fingerprint.toString();
   }

   private int countEmptyInventorySlots() {
      int emptySlotCount = 0;
      Inventory inventory = mc.player.getInventory();

      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         if (inventory.getItem(slotIndex).isEmpty()) {
            emptySlotCount++;
         }
      }

      return emptySlotCount;
   }

   private String getResolvedMode() {
      sg.BotAccountConfig accountConfig = getCurrentBotAccountConfig();
      if (accountConfig == null) {
         return this.serverMode.getValue();
      }

      String configuredMode = accountConfig.looterMode;
      return configuredMode == null || !configuredMode.equalsIgnoreCase(ACCOUNT_WARDEN_MODE_VALUE) && !configuredMode.equalsIgnoreCase(ACCOUNT_END_MODE_VALUE)
         ? this.serverMode.getValue()
         : configuredMode;
   }

   private String describeChestContents(ChestMenu chestMenu) {
      LinkedHashMap<String, Integer> countsByItemName = new LinkedHashMap<>();
      int containerSlotCount = chestMenu.getContainer().getContainerSize();

      for (int slotIndex = 0; slotIndex < containerSlotCount; slotIndex++) {
         ItemStack stack = chestMenu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()) {
            countsByItemName.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
         }
      }

      if (countsByItemName.isEmpty()) {
         return EMPTY_CHEST_CONTENTS_LABEL;
      }

      StringBuilder description = new StringBuilder();
      countsByItemName.forEach((itemName, itemCount) -> {
         if (description.length() > 0) {
            description.append(CHEST_CONTENT_DESCRIPTION_SEPARATOR);
         }

         description.append('«').append(itemName).append(CHEST_CONTENT_COUNT_SEPARATOR).append(itemCount);
      });
      return description.toString();
   }

   private void finishFailedChestLootAttempt(AutoLooter.ChestInfo chestInfo) {
      this.finishChestLootAttempt(chestInfo, false);
   }

   private boolean wasDamagedRecently() {
      return this.state.lastDamageAtMillis != 0L && AutoLooterPolicy.isWithinRecentDamageWindow(monotonicTimeMillis() - this.state.lastDamageAtMillis);
   }

   private void scanNearbyLootContainers() {
      if (!this.isOnSaveAnarchy()) {
         if (this.state.containerScanTimer.hasElapsed(LOOT_CONTAINER_SCAN_INTERVAL_MILLIS, true)) {
            int chunkX = mc.player.chunkPosition().x;
            int chunkZ = mc.player.chunkPosition().z;
            int playerY = mc.player.blockPosition().getY();
            int loadedChunkCount = 0;

            for (int offsetChunkX = -5; offsetChunkX <= 5; offsetChunkX++) {
               for (int offsetChunkZ = -5; offsetChunkZ <= 5; offsetChunkZ++) {
                  LevelChunk chunk = mc.level
                     .getChunkSource()
                     .getChunk(chunkX + offsetChunkX, chunkZ + offsetChunkZ, false);
                  if (chunk != null) {
                     loadedChunkCount++;

                     for (Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                        BlockEntityType<? extends RandomizableContainerBlockEntity> requiredContainerType = this.isCopperMode()
                           ? BlockEntityType.BARREL
                           : BlockEntityType.CHEST;
                        if (entry.getValue().getType() == requiredContainerType
                           && Math.abs(entry.getKey().getY() - playerY) <= 16) {
                           this.state.chestInfos.computeIfAbsent(entry.getKey().immutable(), uncachedChestPosition -> {
                              AutoLooter.ChestInfo newChestInfo = new AutoLooter.ChestInfo();
                              this.restoreChestHistory(entry.getKey().immutable(), newChestInfo);
                              this.state.lastChestDiscoveredAtMillis = monotonicTimeMillis();
                              return newChestInfo;
                           });
                        }
                     }
                  }
               }
            }

            this.state.loadedChunkCountStable = loadedChunkCount > 0 && loadedChunkCount == this.state.previousLoadedChunkCount;
            this.state.previousLoadedChunkCount = loadedChunkCount;
         }
      }
   }

   @Subscribe
   public void onReceivedSystemChat(EventPacket event) {
      if (event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (sessionKey != null) {
               String chatLine;
               try {
                  chatLine = chatPacket.content().getString().trim();
               } catch (Throwable chatContentFailure) {
                  return;
               }

               if (!chatLine.isEmpty()) {
                  Queue<String> chatQueue = chatQueuesBySession.computeIfAbsent(
                     sessionKey, uncachedSessionKey -> new ConcurrentLinkedQueue<>()
                  );
                  if (chatQueue.size() >= 64) {
                     chatQueue.poll();
                  }

                  chatQueue.add(chatLine);
               }
            }
         }
      }
   }

   private void stopForwardMovementAndChestAim() {
      if (this.state.forwardWalking) {
         this.state.forwardWalking = false;
         this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
      }

      this.state.aimingAtInteractionTarget = false;
      this.releaseChestAim();
   }

   private String getFarmLocationDescription() {
      if (this.isLootServerSelected(WARDEN_LOCATION_MODE_VALUE)) {
         return WARDEN_LOCATION_DESCRIPTION;
      } else {
         return this.isLootServerSelected(COPPER_LOCATION_MODE_VALUE) ? COPPER_LOCATION_DESCRIPTION : END_LOCATION_DESCRIPTION;
      }
   }

   private boolean isThreatTooCloseForChestLoot() {
      Vec3 playerPosition = mc.player.position();
      double nearestPlayerDistance = INITIAL_LOOT_PLAYER_DISTANCE;

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player
            && !this.isManagedBotPlayer(otherPlayer)
            && otherPlayer.isAlive()
            && !otherPlayer.isSpectator()) {
            nearestPlayerDistance = Math.min(nearestPlayerDistance, otherPlayer.position().distanceTo(playerPosition));
         }
      }

      double nearestWardenDistance = INITIAL_LOOT_WARDEN_DISTANCE;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden) {
            nearestWardenDistance = Math.min(nearestWardenDistance, entity.position().distanceTo(playerPosition));
         }
      }

      return AutoLooterPolicy.hasNearbyThreat(nearestPlayerDistance, nearestWardenDistance);
   }

   private boolean returnExcessSuppliesToMenu(ChestMenu supplyMenu) {
      int containerSlotCount = supplyMenu.getContainer().getContainerSize();
      Predicate<ItemStack> excessPredicate = null;
      String supplyLabel = null;
      if (this.countInventoryMatchingItems(this::isSpeedTwoPotion) > 1) {
         excessPredicate = this::isSpeedTwoPotion;
         supplyLabel = EXCESS_SPEED_SUPPLY_LABEL;
      } else if (this.countInventoryMatchingItems(this::isInvisibilityPotion) > 1) {
         excessPredicate = this::isInvisibilityPotion;
         supplyLabel = EXCESS_INVISIBILITY_SUPPLY_LABEL;
      } else if (sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) > this.getDesiredGoldenCarrotCount()) {
         excessPredicate = stack -> stack.getItem() == Items.GOLDEN_CARROT;
         supplyLabel = EXCESS_FOOD_SUPPLY_LABEL;
         this.state.needsFoodRestock = true;
         this.state.foodRestockExhausted = false;
      }

      if (excessPredicate == null) {
         this.state.excessSupplyReturnFailures = 0;
         return false;
      }

      if (this.state.excessSupplyReturnFailures >= 3) {
         this.traceChangedMessage(EXCESS_SUPPLY_RETURN_FAILED_TRACE_KEY, EXCESS_SUPPLY_RETURN_FAILED_MESSAGE);
         return false;
      }

      for (int menuSlotIndex = containerSlotCount;
         menuSlotIndex < supplyMenu.slots.size();
         menuSlotIndex++
      ) {
         ItemStack stack = supplyMenu.getSlot(menuSlotIndex).getItem();
         if (!stack.isEmpty() && excessPredicate.test(stack)) {
            int inventoryCountBefore = this.countInventoryMatchingItems(excessPredicate);
            this.traceLooterMessage(supplyLabel + " ×" + stack.getCount() + " — сдаю в бочку");
            mc.gameMode.handleInventoryMouseClick(supplyMenu.containerId, menuSlotIndex, 0, ClickType.QUICK_MOVE, mc.player);
            if (this.countInventoryMatchingItems(excessPredicate) >= inventoryCountBefore) {
               this.state.excessSupplyReturnFailures++;
            } else {
               this.state.excessSupplyReturnFailures = 0;
            }

            return true;
         }
      }

      return false;
   }

   private void claimTargetForSession(BlockPos position, long durationMillis) {
      AutoLooter.ClaimKey claimKey = this.createClaimKey(position);
      if (claimKey != null) {
         Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         if (sessionKey != null) {
            sharedChestClaims.put(claimKey, new AutoLooter.Claim(sessionKey, monotonicTimeMillis() + durationMillis));
            if (sharedChestClaims.size() > 512) {
               long nowMillis = monotonicTimeMillis();
               sharedChestClaims.entrySet().removeIf(claimEntry -> nowMillis >= claimEntry.getValue().until());
            }
         }
      }
   }

   private void cancelMismatchedActivePath() {
      if (this.state.requestedPathGoal != null) {
         IBaritone baritone = this.getSessionBaritone();
         if (baritone != null && baritone.getPathingBehavior() instanceof PathingBehavior pathingBehavior) {
            PathExecutor currentExecutor = pathingBehavior.getCurrent();
            if (currentExecutor != null && !this.state.requestedPathGoal.equals(currentExecutor.getPath().getGoal())) {
               if (pathingBehavior.cancelSegmentIfSafe()) {
                  this.traceChangedMessage(STALE_PATH_CANCEL_TRACE_KEY, STALE_PATH_CANCEL_MESSAGE);
               }
            }
         }
      }
   }

   private void tickMovementAroundWaitingChest(BlockPos chestPosition) {
      long nowMillis = monotonicTimeMillis();
      if (nowMillis < this.state.waitingChestPauseUntilMillis) {
         this.tickChestStandingPointApproach(chestPosition, Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition))), WAITING_CHEST_LOOK_CONTEXT_LABEL);
      } else {
         boolean reachedWanderTarget = this.state.waitingChestWanderPosition == null || mc.player.distanceToSqr(Vec3.atCenterOf(this.state.waitingChestWanderPosition)) <= WAITING_CHEST_WANDER_ARRIVAL_DISTANCE_SQUARED;
         if (reachedWanderTarget || nowMillis - this.state.waitingChestWanderStartedAtMillis >= WAITING_CHEST_WANDER_RETRY_MILLIS) {
            if (this.state.waitingChestWanderPosition != null && random.nextDouble() < WAITING_CHEST_PAUSE_RANDOM_THRESHOLD) {
               this.state.waitingChestWanderPosition = null;
               this.state.waitingChestPauseUntilMillis = nowMillis + randomTriangularMillis(WAITING_CHEST_PAUSE_MIN_MILLIS, WAITING_CHEST_PAUSE_MAX_MILLIS);
            } else {
               BlockPos nextWanderPosition = this.findSafestRandomPositionAround(chestPosition, WAITING_CHEST_WANDER_MIN_RADIUS, WAITING_CHEST_WANDER_MAX_RADIUS);
               this.state.waitingChestWanderPosition = nextWanderPosition;
               this.state.waitingChestWanderStartedAtMillis = nowMillis;
               if (nextWanderPosition != null) {
                  this.requestBaritoneNearPath(nextWanderPosition, 1);
               } else {
                  this.state.waitingChestPauseUntilMillis = nowMillis + randomTriangularMillis(WAITING_CHEST_NO_POINT_PAUSE_MIN_MILLIS, WAITING_CHEST_NO_POINT_PAUSE_MAX_MILLIS);
               }
            }
         }
      }
   }

   private BlockPos getPositionIfNoWardenNearby(BlockPos position) {
      if (position == null) {
         return null;
      }

      Vec3 center = Vec3.atCenterOf(position);
      double exclusionDistanceSquared = TARGET_WARDEN_EXCLUSION_DISTANCE_SQUARED;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden
            && entity.position().distanceToSqr(center) < exclusionDistanceSquared) {
            return null;
         }
      }

      return position;
   }

   private boolean isNamedFarmBrush(ItemStack stack) {
      return stack.getItem() == Items.BRUSH && stack.getDisplayName().getString().contains(FARM_BRUSH_NAME_FRAGMENT);
   }

   private void updateWardenThreatAvoidances() {
      if (this.getSessionBaritone() instanceof Baritone baritone) {
         boolean ignoreThreatsForApproach = this.state.phase == AutoLooter.Phase.RUSH && this.shouldIgnoreThreatAvoidanceForLoot()
            || this.state.phase == AutoLooter.Phase.LOOT && this.state.currentLootChestPosition != null && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.currentLootChestPosition)) <= LOOT_APPROACH_IGNORE_THREATS_DISTANCE_SQUARED;
         if (this.isLootServerSelected(THREAT_AVOIDANCE_MODE_VALUE) && !this.isOnSaveAnarchy() && !ignoreThreatsForApproach) {
            List<Avoidance> avoidances = new ArrayList<>(3);

            for (Entity entity : mc.level.entitiesForRendering()) {
               if (entity instanceof Warden warden
                  && warden.isAlive()
                  && !(mc.player.distanceToSqr(warden) > WARDEN_AVOIDANCE_SCAN_DISTANCE_SQUARED)) {
                  boolean angry = warden.getClientAngerLevel() >= 80;
                  avoidances.add(
                     new Avoidance(warden.blockPosition(), angry ? ANGRY_WARDEN_AVOIDANCE_COEFFICIENT : CALM_WARDEN_AVOIDANCE_COEFFICIENT, angry ? 9 : 8)
                  );
               }
            }

            baritone.setThreatAvoidances(avoidances);
         } else {
            if (!baritone.getThreatAvoidances().isEmpty()) {
               baritone.setThreatAvoidances(null);
            }
         }
      }
   }

   private void enforcePhaseTimeout() {
      long elapsedMillis = monotonicTimeMillis() - this.state.phaseStartedAtMillis;

      long timeoutMillis = switch (this.state.phase) {
         case FARM, SAVE, BACK -> JOIN_PHASE_TIMEOUT_MILLIS;
         default -> 0L;
         case CALM, FLEE -> ESCAPE_PHASE_TIMEOUT_MILLIS;
         case RESTOCK, DEPOSIT -> STORAGE_PHASE_TIMEOUT_MILLIS;
         case DRINK -> DRINK_PHASE_TIMEOUT_MILLIS;
         case RUSH -> RACE_PHASE_TIMEOUT_MILLIS;
         case LOOT -> LOOT_PHASE_TIMEOUT_MILLIS;
         case END_JUMP, END_RUN, END_DIVE -> END_TRAVEL_PHASE_TIMEOUT_MILLIS;
      };
      if (timeoutMillis > 0L && elapsedMillis >= timeoutMillis) {
         this.traceLooterMessage("СТОРОЖ: фаза " + this.state.phase + " длится " + elapsedMillis / PHASE_TIMEOUT_TRACE_MILLIS_PER_SECOND + " сек — принудительный сброс цикла");
         this.setUsingMainHandItem(false);
         this.cancelAllPathing();
         this.releaseChestAim();
         this.state.aimingAtInteractionTarget = false;
         this.state.brushingHeld = false;
         if (this.state.forwardWalking) {
            this.state.forwardWalking = false;
            this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
         }

         if (this.state.jumpPulse) {
            this.state.jumpPulse = false;
            this.setBaritoneInputForced(Input.JUMP, false);
         }

         if (mc.player.containerMenu != mc.player.inventoryMenu) {
            mc.player.closeContainer();
         }

         this.state.currentLootChestPosition = null;
         this.state.raceChestPosition = null;
         this.state.tourChestPosition = null;
         this.state.endTargetPosition = null;
         this.state.supplyContainerPosition = null;
         this.state.lootDepositChestPosition = null;
         boolean wasChestPhase = this.state.phase == AutoLooter.Phase.LOOT || this.state.phase == AutoLooter.Phase.RUSH || this.state.phase == AutoLooter.Phase.FLEE;
         this.state.phase = wasChestPhase && !this.state.carryingValuableLoot && this.isLootServerSelected(TIMEOUT_TOUR_RECOVERY_MODE_VALUE) ? AutoLooter.Phase.TOUR : AutoLooter.Phase.SAVE;
         if (this.state.carryingValuableLoot) {
            this.state.saveRequested = true;
         }

         this.state.joinCommandSent = false;
         this.state.phaseActionTimer.reset();
         this.state.phaseStartedAtMillis = monotonicTimeMillis();
      }
   }

   private boolean isInEndEnvironment() {
      if (mc.level != null && mc.player != null) {
         try {
            String biomePath = mc.level
               .getBiome(mc.player.blockPosition())
               .unwrapKey()
               .map(biomeKey -> biomeKey.location().getPath())
               .orElse("");
            if (biomePath.equals(END_BIOME_PATH) || biomePath.startsWith(END_BIOME_PREFIX) || biomePath.equals(END_ISLAND_BIOME_PATH)) {
               return true;
            }
         } catch (Throwable biomeReadFailure) {
         }

         if (mc.level.dimension() == Level.END) {
            return true;
         }

         try {
            return mc.level.dimensionType().effectsLocation().equals(BuiltinDimensionTypes.END_EFFECTS);
         } catch (Throwable dimensionEffectsFailure) {
            return false;
         }
      } else {
         return false;
      }
   }

   private int findMenuMergeOrEmptySlot(ChestMenu menu, ItemStack stack, int startSlot, int endSlot) {
      int firstEmptySlot = -1;

      for (int slotIndex = startSlot; slotIndex < endSlot; slotIndex++) {
         ItemStack candidateStack = menu.getSlot(slotIndex).getItem();
         if (candidateStack.isEmpty()) {
            if (firstEmptySlot < 0) {
               firstEmptySlot = slotIndex;
            }
         } else if (ItemStack.isSameItemSameComponents(candidateStack, stack)
            && candidateStack.getCount() < candidateStack.getMaxStackSize()) {
            return slotIndex;
         }
      }

      return firstEmptySlot;
   }

   private void rotateFarmAfterSave() {
      if (this.getAlternateFarmAnarchy() <= 0) {
         this.traceChangedMessage(NO_ALTERNATE_FARM_TRACE_KEY, NO_ALTERNATE_FARM_MESSAGE);
      } else if (this.state.farmSlotStartedAtMillis != 0L) {
         long elapsedMinutes = (monotonicTimeMillis() - this.state.farmSlotStartedAtMillis) / FARM_ROTATION_MILLIS_PER_MINUTE;
         if (monotonicTimeMillis() - this.state.farmSlotStartedAtMillis < FARM_ROTATION_INTERVAL_MILLIS) {
            this.traceLooterMessage("ротация ферм: на анке " + this.getActiveFarmAnarchy() + " лишь " + elapsedMinutes + " мин из 20 — после сейва вернусь туда же");
         } else {
            int previousAnarchy = this.getActiveFarmAnarchy();
            this.state.activeFarmSlot = this.state.activeFarmSlot == 1 ? 2 : 1;
            this.state.farmSlotStartedAtMillis = monotonicTimeMillis();
            this.state.chestInfos.clear();
            this.state.tourChestPosition = null;
            this.state.raceChestPosition = null;
            this.traceLooterMessage("на анке " + previousAnarchy + " отфармлено " + elapsedMinutes + " мин — следующая ферма: анка " + this.getActiveFarmAnarchy());
            this.traceLooterMessage("ротация ферм: слот " + this.state.activeFarmSlot + ", таймер сброшен, база сундуков очищена (после сейва BACK поведёт на " + this.getActiveFarmAnarchy() + ")");
         }
      }
   }

   private boolean tryLootNearbyChestBeforeSave() {
      if (!this.hasRemainingChestLootCapacity()) {
         return false;
      } else {
         BlockPos readyPosition = this.findNearestSettledReadyChest(BEFORE_SAVE_READY_CHEST_RADIUS);
         if (readyPosition != null) {
            this.traceLooterMessage("перед сейвом: готовый сундук " + formatBlockPosition(readyPosition) + " рядом — забираю");
            this.beginChestLoot(readyPosition);
            this.state.raceExpectedReadyAtMillis = 0L;
            return true;
         } else {
            BlockPos timedPosition = this.findSoonestUnvisitedTimedChestWithin(BEFORE_SAVE_TIMED_CHEST_MAX_SECONDS, BEFORE_SAVE_TIMED_CHEST_RADIUS);
            if (timedPosition != null) {
               long remainingMillis = this.state.chestInfos.get(timedPosition).readyAtMillis - monotonicTimeMillis();
               double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(timedPosition)));
               this.traceLooterMessage(
                  "перед сейвом: сундук "
                     + formatBlockPosition(timedPosition)
                     + " откроется через "
                     + Math.max(0L, remainingMillis / BEFORE_SAVE_CHEST_MILLIS_PER_SECOND)
                     + " сек — дождусь и заберу"
               );
               this.beginTimedChestRace(timedPosition, Math.max(0L, remainingMillis), distance / BEFORE_SAVE_TRAVEL_BLOCKS_PER_SECOND);
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private BlockPos findOpportunisticChestWithin(double radius) {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      double bestScore = INITIAL_OPPORTUNISTIC_CHEST_SCORE;
      Vec3 playerPosition = mc.player.position();
      Vec3 forwardDirection = this.state.wanderHeading != null ? this.state.wanderHeading : this.getHorizontalMovementDirection();

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         double distanceSquared = this.horizontalDistanceSquaredToBlockCenter(entry.getKey());
         if (!(distanceSquared <= OPPORTUNISTIC_CHEST_MIN_DISTANCE_SQUARED)
            && !(distanceSquared > radius * radius)
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.chestWanderBlacklist.containsKey(entry.getKey())
            && !this.state.lootedChestPositions.contains(entry.getKey())
            && !this.isClaimedByAnotherSession(entry.getKey())
            && !this.isChestCovered(entry.getKey())
            && chestInfo.readyAtMillis <= nowMillis
            && (chestInfo.lastTimerSeenAtMillis == 0L || nowMillis - chestInfo.lastTimerSeenAtMillis >= OPPORTUNISTIC_CHEST_TIMER_MESSAGE_COOLDOWN_MILLIS)) {
            Vec3 relativeCenter = Vec3.atCenterOf(entry.getKey()).subtract(playerPosition);
            double horizontalDistance = Math.sqrt(
               relativeCenter.x * relativeCenter.x + relativeCenter.z * relativeCenter.z
            );
            double score = Math.sqrt(distanceSquared);
            if (horizontalDistance > OPPORTUNISTIC_ALIGNMENT_MIN_HORIZONTAL_DISTANCE) {
               score /= AutoLooterPolicy.getAlignmentWeight(
                  (relativeCenter.x * forwardDirection.x + relativeCenter.z * forwardDirection.z)
                     / horizontalDistance
               );
            }

            if (score < bestScore) {
               bestScore = score;
               bestPosition = entry.getKey();
            }
         }
      }

      return bestPosition;
   }

   private BlockPos chooseThreatAvoidingWanderPosition() {
      Vec3 playerPosition = mc.player.position();
      List<Vec3> threatPositions = new ArrayList<>();
      double playerScanDistanceSquared = WANDER_PLAYER_SCAN_DISTANCE_SQUARED;
      double wardenScanDistanceSquared = WANDER_WARDEN_SCAN_DISTANCE_SQUARED;

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player
            && !this.isManagedBotPlayer(otherPlayer)
            && otherPlayer.distanceToSqr(playerPosition) <= playerScanDistanceSquared) {
            threatPositions.add(otherPlayer.position());
         }
      }

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden
            && entity.distanceToSqr(playerPosition) <= wardenScanDistanceSquared) {
            threatPositions.add(entity.position());
         }
      }

      Vec3 nearestThreatPosition = null;
      double nearestThreatDistanceSquared = INITIAL_NEAREST_WANDER_THREAT_DISTANCE_SQUARED;

      for (Vec3 threatPosition : threatPositions) {
         double threatDistanceSquared = threatPosition.distanceToSqr(playerPosition);
         if (threatDistanceSquared < nearestThreatDistanceSquared) {
            nearestThreatDistanceSquared = threatDistanceSquared;
            nearestThreatPosition = threatPosition;
         }
      }

      if (nearestThreatPosition != null) {
         this.state.wanderHeading = normalizeHorizontalOrFallback(playerPosition.subtract(nearestThreatPosition));
      } else if (this.state.wanderHeading == null) {
         this.state.wanderHeading = normalizeHorizontalOrFallback(this.getHorizontalMovementDirection());
      }

      double headingJitterRadians = (random.nextDouble() * WANDER_HEADING_JITTER_RANGE_FACTOR - 1.0) * WANDER_HEADING_JITTER_RADIANS;
      double headingCosine = Math.cos(headingJitterRadians);
      double headingSine = Math.sin(headingJitterRadians);
      this.state.wanderHeading = normalizeHorizontalOrFallback(
         new Vec3(
            this.state.wanderHeading.x * headingCosine - this.state.wanderHeading.z * headingSine,
            0.0,
            this.state.wanderHeading.x * headingSine + this.state.wanderHeading.z * headingCosine
         )
      );
      BlockPos bestForwardPosition = null;
      BlockPos bestFallbackPosition = null;
      double bestForwardScore = INITIAL_FORWARD_WANDER_SCORE;
      double bestFallbackScore = INITIAL_FALLBACK_WANDER_SCORE;

      for (int attempt = 0; attempt < 16; attempt++) {
         double angle = random.nextDouble() * THREAT_WANDER_ANGLE_PI * THREAT_WANDER_ANGLE_FULL_TURN_FACTOR;
         double radius = THREAT_WANDER_BASE_RADIUS + random.nextDouble() * THREAT_WANDER_RADIUS_JITTER;
         BlockPos candidatePosition = this.findNearbyWalkableGroundPosition(
            playerPosition.add(
               Math.cos(angle) * radius,
               0.0,
               Math.sin(angle) * radius
            )
         );
         if (this.isWalkableGroundCell(candidatePosition)) {
            double score = INITIAL_WANDER_CANDIDATE_THREAT_DISTANCE_SQUARED;

            for (Vec3 scoringThreatPosition : threatPositions) {
               score = Math.min(
                  score, scoringThreatPosition.distanceToSqr(Vec3.atCenterOf(candidatePosition))
               );
            }

            if (threatPositions.isEmpty()) {
               score = 1.0;
            }

            Vec3 candidateDelta = Vec3.atCenterOf(candidatePosition).subtract(playerPosition);
            double horizontalDistance = Math.sqrt(
               candidateDelta.x * candidateDelta.x + candidateDelta.z * candidateDelta.z
            );
            double forwardAlignment = 1.0;
            if (horizontalDistance > WANDER_ALIGNMENT_MIN_HORIZONTAL_DISTANCE) {
               forwardAlignment = (candidateDelta.x * this.state.wanderHeading.x + candidateDelta.z * this.state.wanderHeading.z)
                  / horizontalDistance;
               score *= AutoLooterPolicy.getAlignmentWeight(forwardAlignment);
            }

            boolean backwardsCandidate = forwardAlignment < WANDER_BACKWARDS_ALIGNMENT_THRESHOLD;
            if (nearestThreatPosition != null) {
               Vec3 threatCandidateDelta = Vec3.atCenterOf(candidatePosition).subtract(playerPosition);
               Vec3 awayFromThreat = playerPosition.subtract(nearestThreatPosition);
               backwardsCandidate |= threatCandidateDelta.x * awayFromThreat.x
                     + threatCandidateDelta.z * awayFromThreat.z
                  < 0.0;
            }

            if (!this.hasClearEyeRayToPosition(candidatePosition)) {
               score *= UNREACHABLE_WANDER_SCORE_MULTIPLIER;
            }

            if (this.isEndMode() && this.isInEndEnvironment()) {
               double candidateCenterX = candidatePosition.getX() + END_WANDER_CENTER_X_OFFSET;
               double candidateCenterZ = candidatePosition.getZ() + END_WANDER_CENTER_Z_OFFSET;
               double candidateCenterDistanceSquared = candidateCenterX * candidateCenterX
                  + candidateCenterZ * candidateCenterZ;
               double currentCenterDistanceSquared = playerPosition.x * playerPosition.x
                  + playerPosition.z * playerPosition.z;
               if (candidateCenterDistanceSquared > END_WANDER_CENTER_PENALTY_DISTANCE_SQUARED && candidateCenterDistanceSquared > currentCenterDistanceSquared) {
                  score *= END_OUTWARD_WANDER_SCORE_MULTIPLIER;
               }
            }

            if (backwardsCandidate) {
               if (score > bestFallbackScore) {
                  bestFallbackScore = score;
                  bestFallbackPosition = candidatePosition;
               }
            } else if (score > bestForwardScore) {
               bestForwardScore = score;
               bestForwardPosition = candidatePosition;
            }
         }
      }

      return bestForwardPosition != null ? bestForwardPosition : bestFallbackPosition;
   }

   private void updateChestReadinessObservations() {
      if (this.isLootServerSelected(CHEST_OBSERVATION_MODE_VALUE)) {
         boolean scanActive = this.state.phase == AutoLooter.Phase.TOUR
            || this.state.phase == AutoLooter.Phase.RUSH
            || this.state.phase == AutoLooter.Phase.LOOT
            || this.state.phase == AutoLooter.Phase.FLEE
            || (this.state.phase == AutoLooter.Phase.DRINK || this.state.phase == AutoLooter.Phase.CHECK || this.state.phase == AutoLooter.Phase.CALM) && this.isNearCurrentAnarchyFarmSpot();
         if (scanActive) {
            this.scanChestTimerNameplates();
            this.scanNearbyLootContainers();
         }

         long nowMillis = monotonicTimeMillis();

         for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
            AutoLooter.ChestInfo chestInfo = entry.getValue();
            double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(entry.getKey()));
            chestInfo.nearChestSinceMillis = scanActive
               ? AutoLooterPolicy.updateProximityObservationTime(chestInfo.nearChestSinceMillis, Math.sqrt(distanceSquared), CHEST_READINESS_OBSERVATION_RADIUS, nowMillis)
               : 0L;
            if (scanActive
               && chestInfo.readyAtMillis <= nowMillis
               && nowMillis >= chestInfo.retryNotBeforeMillis
               && !this.state.lootedChestPositions.contains(entry.getKey())
               && this.isChestReadyAfterNearbyDwell(chestInfo, distanceSquared, nowMillis)) {
               if (chestInfo.readyObservedAtMillis == 0L) {
                  this.traceLooterMessage("узнал: сундук " + formatBlockPosition(entry.getKey()) + " готов (таблички нет)");
               }

               chestInfo.readyObservedAtMillis = nowMillis;
            }
         }
      }
   }

   private boolean shouldIgnoreThreatAvoidanceForLoot() {
      if (this.state.phase == AutoLooter.Phase.LOOT) {
         return true;
      }

      if (this.state.phase == AutoLooter.Phase.RUSH && this.state.raceChestPosition != null) {
         AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(this.state.raceChestPosition);
         if (chestInfo != null && chestInfo.readyAtMillis > 0L) {
            double remainingSeconds = (chestInfo.readyAtMillis - monotonicTimeMillis()) / LOOT_APPROACH_MILLIS_PER_SECOND;
            return AutoLooterPolicy.isOpeningWithinTravelWindow(remainingSeconds, this.estimateTravelSeconds(this.state.raceChestPosition));
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private String describeEndOrCopperFarmStatus() {
      if (!this.isEndMode() && !this.isCopperMode()) {
         return "";
      }

      StringBuilder description = new StringBuilder(this.isCopperMode() ? COPPER_STATUS_PREFIX : END_STATUS_PREFIX);
      boolean inFarmEnvironment = this.isCopperMode() || this.isInEndEnvironment();
      description.append(FARM_ENVIRONMENT_STATUS_LABEL).append(this.formatYesNo(inFarmEnvironment)).append(FARM_HEIGHT_STATUS_LABEL).append((int)mc.player.getY());
      if (inFarmEnvironment) {
         double centerDeltaX = mc.player.getX() - END_CENTER.x;
         double centerDeltaZ = mc.player.getZ() - END_CENTER.z;
         description.append(END_CENTER_DISTANCE_STATUS_LABEL)
            .append((int)Math.sqrt(centerDeltaX * centerDeltaX + centerDeltaZ * centerDeltaZ));
         description.append(FARM_POT_STATUS_LABEL).append(this.countNearbyDecoratedPots());
         description.append(FARM_BROKEN_POTS_STATUS_LABEL).append(this.state.lootedPotCount).append(FARM_POT_LIMIT_STATUS_SEPARATOR).append(this.getLootedPotsPerSave());
         description.append(FARM_BRUSHED_SAND_STATUS_LABEL).append(this.state.brushedSandCount).append(FARM_SAND_LIMIT_STATUS_SEPARATOR).append(this.getBrushedSandPerSave());
         ItemEntity nearbyDrop = this.findNearestValuableGroundDrop(FARM_NEARBY_DROP_STATUS_RADIUS);
         description.append(FARM_NEARBY_DROP_STATUS_LABEL)
            .append(nearbyDrop == null ? FARM_NO_DROP_STATUS_LABEL : nearbyDrop.getItem().getHoverName().getString());
      } else {
         description.append(END_PORTAL_STATUS_LABEL).append(this.formatYesNo(this.hasEndPortalOrGatewayAbove()));
         description.append(END_FRAME_STATUS_LABEL).append(this.formatYesNo(this.isInsideEndPortalOrGateway()));
      }

      description.append(FARM_SAVE_REQUEST_STATUS_LABEL).append(this.formatYesNo(this.state.saveRequested));
      description.append(FARM_COMBAT_STATUS_LABEL).append(ClientWorldUtils.getCombatRemainingSeconds()).append(FARM_COMBAT_STATUS_SUFFIX);
      return description.toString();
   }

   private boolean hasCloseLootThreat() {
      Vec3 playerPosition = mc.player.position();
      double nearestPlayerDistance = INITIAL_CLOSE_PLAYER_DISTANCE;

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player && !this.isManagedBotPlayer(otherPlayer)) {
            nearestPlayerDistance = Math.min(nearestPlayerDistance, otherPlayer.position().distanceTo(playerPosition));
         }
      }

      double nearestWardenDistance = INITIAL_CLOSE_WARDEN_DISTANCE;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden) {
            nearestWardenDistance = Math.min(nearestWardenDistance, entity.position().distanceTo(playerPosition));
         }
      }

      return AutoLooterPolicy.hasCloseThreat(nearestPlayerDistance, nearestWardenDistance);
   }

   private void setBaritoneInputForced(Input input, boolean pressed) {
      IBaritone baritone = this.getSessionBaritone();
      if (baritone != null) {
         try {
            baritone.getInputOverrideHandler().setInputForceState(input, pressed);
         } catch (Throwable inputOverrideFailure) {
         }
      }
   }

   private IBaritone getSessionBaritone() {
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession session) {
         return session.getBaritone();
      } else {
         if (mc.player == null) {
            return null;
         }

         IBaritone playerBaritone = BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
         return playerBaritone != null ? playerBaritone : BaritoneAPI.getProvider().getPrimaryBaritone();
      }
   }

   private String describeMissingSupplies(boolean missingSpeed, boolean missingInvisibility, boolean missingFood) {
      List<String> supplyLabels = new ArrayList<>();
      if (missingSpeed) {
         supplyLabels.add(MISSING_SPEED_LABEL);
      }

      if (missingInvisibility) {
         supplyLabels.add(MISSING_INVISIBILITY_LABEL);
      }

      if (missingFood) {
         supplyLabels.add(MISSING_FOOD_LABEL);
      }

      return String.join(MISSING_SUPPLY_LABEL_SEPARATOR, supplyLabels);
   }

   private void pathToGroundDropApproach(BlockPos dropPosition) {
      if (AutoLooterPolicy.isNearbyHeight(mc.player.getBlockY(), dropPosition.getY())) {
         this.requestThrottledTargetPath(dropPosition, 6);
      } else {
         long nowMillis = monotonicTimeMillis();
         if (!dropPosition.equals(this.state.approachedGroundDropPosition) || this.state.groundDropStandPosition == null && nowMillis - this.state.groundDropStandSearchAtMillis > GROUND_DROP_STAND_RETRY_MILLIS) {
            this.state.approachedGroundDropPosition = dropPosition;
            this.state.groundDropStandSearchAtMillis = nowMillis;
            this.state.groundDropStandPosition = this.findChestStandPosition(dropPosition);
         }

         if (this.state.groundDropStandPosition != null) {
            this.requestThrottledTargetPath(this.state.groundDropStandPosition, 0);
         } else {
            this.requestThrottledTargetPath(dropPosition, 2);
         }
      }
   }

   private Player findNearestArmoredForeignPlayer(double radius) {
      Player nearestPlayer = null;
      double bestDistanceSquared = radius * radius;

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player && !this.isManagedBotPlayer(otherPlayer)) {
            double distanceSquared = otherPlayer.distanceToSqr(mc.player);
            if (!(distanceSquared > bestDistanceSquared) && this.hasDiamondOrNetheriteArmor(otherPlayer)) {
               nearestPlayer = otherPlayer;
               bestDistanceSquared = distanceSquared;
            }
         }
      }

      return nearestPlayer;
   }

   AutoLooter.State getTraceState() {
      return this.state;
   }

   private boolean ensureHeldStackMatches(Predicate<ItemStack> predicate) {
      if (predicate.test(mc.player.getMainHandItem())) {
         return true;
      }

      if (!this.ensureMovementStoppedForAim()) {
         return false;
      }

      Inventory inventory = mc.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (predicate.test(inventory.getItem(hotbarSlot))) {
            inventory.selected = hotbarSlot;
            this.markHandInventoryChanged();
            return false;
         }
      }

      if (!this.isInventoryInteractionBlocked() && this.state.inventoryActionTimer.hasElapsed(HELD_SUPPLY_SWAP_INTERVAL_MILLIS, true)) {
         for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
            if (predicate.test(inventory.getItem(inventorySlot))) {
               mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, inventorySlot, this.findEmptyOrSelectedHotbarSlot(), ClickType.SWAP, mc.player);
               this.markHandInventoryChanged();
               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void releaseSmoothRotationTarget() {
      if (this.state.smoothRotationTargetAtMillis != 0L) {
         this.state.smoothRotationTargetAtMillis = 0L;
         if (mc.player != null) {
            try {
               SmoothRotationHandler.aim(new Rotation(mc.player), 1.0F, 1.0F, 0, 10);
               SmoothRotationHandler.getInstance().reset();
            } catch (Throwable rotationReleaseFailure) {
            }
         }
      }
   }

   private boolean tryLootChestWhileCombatActive() {
      if (!this.hasRemainingChestLootCapacity()) {
         this.traceChangedMessage(COMBAT_CHEST_UNSAFE_TRACE_KEY, COMBAT_CHEST_UNSAFE_MESSAGE);
         return false;
      }

      this.state.lastTraceMessages.remove(COMBAT_CHEST_SAFE_CLEAR_TRACE_KEY);
      BlockPos readyPosition = this.findNearestSettledReadyChest(COMBAT_READY_CHEST_RADIUS);
      if (readyPosition != null && !this.canSpendTimeOnChest(this.estimateTravelSeconds(readyPosition))) {
         this.traceChangedMessage(COMBAT_CHEST_MISSING_SUPPLY_TRACE_KEY, COMBAT_CHEST_MISSING_SUPPLY_MESSAGE);
         return false;
      }

      if (readyPosition != null) {
         this.traceLooterMessage(
            "кт-лут: сундук без таймера "
               + readyPosition.getX()
               + " "
               + readyPosition.getY()
               + " "
               + readyPosition.getZ()
         );
         this.beginChestLoot(readyPosition);
         this.state.raceExpectedReadyAtMillis = 0L;
         return true;
      }

      long combatRemainingSeconds = ClientWorldUtils.getCombatRemainingSeconds();
      BlockPos timedPosition = combatRemainingSeconds > 0L ? this.findSoonestUnvisitedTimedChestWithin(combatRemainingSeconds, COMBAT_TIMED_CHEST_RADIUS) : null;
      if (timedPosition != null
         && !this.canSpendTimeOnChest(Math.max((this.state.chestInfos.get(timedPosition).readyAtMillis - monotonicTimeMillis()) / COMBAT_CHEST_ESTIMATE_MILLIS_PER_SECOND, this.estimateTravelSeconds(timedPosition)))) {
         timedPosition = null;
      }

      if (timedPosition != null) {
         long remainingMillis = this.state.chestInfos.get(timedPosition).readyAtMillis - monotonicTimeMillis();
         double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(timedPosition)));
         this.traceLooterMessage(
            "кт ещё "
               + combatRemainingSeconds
               + " сек, сундук в "
               + (int)Math.sqrt(this.horizontalDistanceSquaredToBlockCenter(timedPosition))
               + " бл созреет через "
               + remainingMillis / COMBAT_CHEST_TRACE_MILLIS_PER_SECOND
               + " сек — успеваю, беру"
         );
         this.beginTimedChestRace(timedPosition, remainingMillis, distance / COMBAT_CHEST_TRAVEL_BLOCKS_PER_SECOND);
         return true;
      } else {
         return false;
      }
   }

   private boolean moveGlassBottleOutOfHotbar() {
      if (this.isInventoryInteractionBlocked()) {
         return false;
      }

      Inventory inventory = mc.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (inventory.getItem(hotbarSlot).getItem() == Items.GLASS_BOTTLE) {
            if (!this.state.inventoryActionTimer.hasElapsed(GLASS_BOTTLE_MOVE_INTERVAL_MILLIS, true)) {
               return true;
            }

            if (!this.ensureMovementStoppedForAim()) {
               return true;
            }

            int hotbarMenuSlot = hotbarSlot + 36;
            int menuId = mc.player.inventoryMenu.containerId;

            for (int mergeInventorySlot = 9; mergeInventorySlot < 36; mergeInventorySlot++) {
               ItemStack bottleStack = inventory.getItem(mergeInventorySlot);
               if (bottleStack.getItem() == Items.GLASS_BOTTLE
                  && bottleStack.getCount() < bottleStack.getMaxStackSize()) {
                  mc.gameMode.handleInventoryMouseClick(menuId, hotbarMenuSlot, 0, ClickType.PICKUP, mc.player);
                  mc.gameMode.handleInventoryMouseClick(menuId, mergeInventorySlot, 0, ClickType.PICKUP, mc.player);
                  mc.gameMode.handleInventoryMouseClick(menuId, hotbarMenuSlot, 0, ClickType.PICKUP, mc.player);
                  this.markHandInventoryChanged();
                  this.traceLooterMessage(GLASS_BOTTLE_MERGE_MESSAGE);
                  return true;
               }
            }

            for (int emptyInventorySlot = 9; emptyInventorySlot < 36; emptyInventorySlot++) {
               if (inventory.getItem(emptyInventorySlot).isEmpty()) {
                  mc.gameMode
                     .handleInventoryMouseClick(menuId, emptyInventorySlot, hotbarSlot, ClickType.SWAP, mc.player);
                  this.markHandInventoryChanged();
                  this.traceLooterMessage("бутылку — в рюкзак, слот " + emptyInventorySlot);
                  return true;
               }
            }

            return false;
         }
      }

      return false;
   }

   private void tryWanderFromArrivalPoint() {
      if (!(random.nextDouble() > ARRIVAL_WANDER_RANDOM_THRESHOLD)) {
         Vec3 playerPosition = mc.player.position();

         for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * ARRIVAL_WANDER_ANGLE_PI * ARRIVAL_WANDER_ANGLE_FULL_TURN_FACTOR;
            double radius = ARRIVAL_WANDER_BASE_RADIUS + random.nextDouble() * ARRIVAL_WANDER_RADIUS_JITTER;
            BlockPos candidatePosition = this.findNearbyWalkableGroundPosition(
               playerPosition.add(
                  Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius
               )
            );
            if (candidatePosition != null && this.isWalkableGroundCell(candidatePosition)) {
               if (this.requestBaritoneNearPath(candidatePosition, 1)) {
                  this.traceLooterMessage("отхожу от точки прибытия на " + (int)radius + " бл — не стоять столбом");
               }

               return;
            }
         }
      }
   }

   private double horizontalDistanceSquaredToBlockCenter(BlockPos position) {
      double deltaX = mc.player.getX() - (position.getX() + BLOCK_CENTER_DISTANCE_X_OFFSET);
      double deltaZ = mc.player.getZ() - (position.getZ() + BLOCK_CENTER_DISTANCE_Z_OFFSET);
      return deltaX * deltaX + deltaZ * deltaZ;
   }

   private int getCurrentAnarchy() {
      int sessionTick = BotSessionManager.getTickCount();
      if (this.state.anarchyCacheSessionTick == sessionTick) {
         return this.state.cachedAnarchy;
      }

      int currentAnarchy = this.readAnarchyFromScoreboard();
      this.state.anarchyCacheSessionTick = sessionTick;
      this.state.cachedAnarchy = currentAnarchy;
      return currentAnarchy;
   }

   private boolean isSafeHeldStackForContainerOpen(ItemStack stack) {
      return stack.isEmpty()
         || stack.getItem() == Items.GOLDEN_CARROT
         || stack.getItem() == Items.POTION
         || stack.getItem() == Items.GLASS_BOTTLE;
   }

   private String getSessionAccountName() {
      return BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession session ? session.getNickname() : DEFAULT_SESSION_ACCOUNT_LABEL;
   }

   private int getClampedLatencyMillis() {
      try {
         PlayerInfo playerInfo = mc.player != null && mc.player.connection != null
            ? mc.player.connection.getPlayerInfo(mc.player.getUUID())
            : null;
         int latencyMillis = playerInfo == null ? -1 : playerInfo.getLatency();
         return latencyMillis > 0 ? Math.min(latencyMillis, 1000) : 120;
      } catch (Throwable latencyReadFailure) {
         return 120;
      }
   }

   private void tickCombatCooldown() {
      this.releaseExpiredAimStop();
      if (this.isEndMode()) {
         if (!mc.player.isUsingItem()) {
            this.setUsingMainHandItem(false);
         }
      } else if (!this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
         if (this.ensureHeldStackMatches(this::isSpeedTwoPotion)) {
            this.useHeldItemSafely();
         }
      } else if (!this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion)) {
         if (this.ensureHeldStackMatches(this::isInvisibilityPotion)) {
            this.useHeldItemSafely();
         }
      } else if (!mc.player.isUsingItem()) {
         this.setUsingMainHandItem(false);
      }

      if (ClientWorldUtils.isInCombat()) {
         this.traceChangedMessage(WAIT_COMBAT_TRACE_KEY, WAIT_COMBAT_MESSAGE);
         if (!this.tryLootChestWhileCombatActive()) {
            boolean fastEscape = this.isMovementStalled() && !this.state.waitingForAimStop;
            if (this.state.phaseActionTimer.hasElapsed(fastEscape ? FAST_COMBAT_WANDER_INTERVAL_MILLIS : COMBAT_WANDER_INTERVAL_MILLIS, true)) {
               BlockPos escapePosition = this.chooseThreatAvoidingWanderPosition();
               if (escapePosition == null) {
                  double fallbackAngle = random.nextDouble() * COMBAT_FALLBACK_ANGLE_PI * COMBAT_FALLBACK_ANGLE_FULL_TURN_FACTOR;
                  escapePosition = this.findNearbyWalkableGroundPosition(
                     mc.player.position().add(Math.cos(fallbackAngle) * COMBAT_FALLBACK_X_RADIUS, 0.0, Math.sin(fallbackAngle) * COMBAT_FALLBACK_Z_RADIUS)
                  );
               }

               this.requestBaritoneNearPath(escapePosition, 3);
            }
         }
      } else {
         this.state.lastTraceMessages.remove(COMBAT_EXPIRED_CLEAR_TRACE_KEY);
         this.cancelAllPathing();
         this.discardUnselectedInventoryStacks();
         if (this.hasLootToDeposit()) {
            this.state.saveRequested = true;
         }

         this.rememberEffectRemainingSeconds();
         this.state.phase = AutoLooter.Phase.SAVE;
         this.state.joinCommandSent = false;
         this.state.phaseActionTimer.reset();
      }
   }

   private int getBrushedSandPerSave() {
      return Math.max(1, Math.min(3, Math.round(this.maxBrushedSandSetting.getValue())));
   }

   private boolean isInventoryInteractionBlocked() {
      return mc.player.containerMenu != mc.player.inventoryMenu ? true : !BotSessionManager.getInstance().isContextSwapped() && mc.screen != null;
   }

   private void clearChestPathFailureCount(BlockPos position) {
      AutoLooter.ChestInfo chestInfo = position == null ? null : this.state.chestInfos.get(position);
      if (chestInfo != null) {
         chestInfo.retryBackoffLevel = 0;
      }
   }

   private void periodicallyCancelActivePath() {
      long wallClockNowMillis = System.currentTimeMillis();
      if (wallClockNowMillis - this.state.lastPeriodicPathCancelWallMillis >= PERIODIC_PATH_CANCEL_INTERVAL_MILLIS) {
         this.state.lastPeriodicPathCancelWallMillis = wallClockNowMillis;
         if (this.isBaritonePathing()) {
            this.traceChangedMessage(PERIODIC_PATH_CANCEL_TRACE_KEY, PERIODIC_PATH_CANCEL_MESSAGE);
            this.cancelAllPathing();
         }
      }
   }

   private int getAlternateFarmAnarchy() {
      return -1;
   }

   private BlockPos findSafestRandomPositionAround(BlockPos center, double minRadius, double maxRadius) {
      Vec3 playerPosition = mc.player.position();
      List<Vec3> threatPositions = new ArrayList<>();

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player
            && !this.isManagedBotPlayer(otherPlayer)
            && otherPlayer.distanceToSqr(playerPosition) <= SAFE_RANDOM_POINT_PLAYER_SCAN_DISTANCE_SQUARED) {
            threatPositions.add(otherPlayer.position());
         }
      }

      for (Vec3 wardenPosition : this.getWardenPositions()) {
         if (wardenPosition.distanceToSqr(playerPosition) <= SAFE_RANDOM_POINT_WARDEN_SCAN_DISTANCE_SQUARED) {
            threatPositions.add(wardenPosition);
         }
      }

      BlockPos bestPosition = null;
      double bestThreatDistanceSquared = INITIAL_SAFE_RANDOM_POINT_SCORE;

      for (int attempt = 0; attempt < 8; attempt++) {
         BlockPos candidatePosition = this.findRandomWalkablePointAround(center, minRadius, maxRadius);
         if (candidatePosition != null) {
            if (threatPositions.isEmpty()) {
               return candidatePosition;
            }

            double nearestThreatDistanceSquared = INITIAL_SAFE_RANDOM_POINT_THREAT_DISTANCE_SQUARED;

            for (Vec3 threatPosition : threatPositions) {
               nearestThreatDistanceSquared = Math.min(
                  nearestThreatDistanceSquared, Vec3.atCenterOf(candidatePosition).distanceToSqr(threatPosition)
               );
            }

            if (nearestThreatDistanceSquared > bestThreatDistanceSquared) {
               bestThreatDistanceSquared = nearestThreatDistanceSquared;
               bestPosition = candidatePosition;
            }
         }
      }

      return bestPosition;
   }

   private boolean hasActiveSmoothRotation() {
      try {
         return SmoothRotationHandler.getInstance().isRotating();
      } catch (Throwable rotationStatusFailure) {
         return false;
      }
   }

   private void tickChestLoot() {
      if (this.prepareActiveLootTick()) {
         this.scanChestTimerNameplates();
         BlockPos chestPosition = this.state.currentLootChestPosition;
         if (chestPosition == null) {
            this.finishFailedChestLootAttempt((AutoLooter.ChestInfo)null);
         } else if (!this.abortTargetToSaveAfterCombatExpired(chestPosition, CHEST_LOOT_SAVE_ABORT_LABEL)) {
            AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(chestPosition);
            long nowMillis = monotonicTimeMillis();
            if (this.state.lastChestLootTickAtMillis != 0L && nowMillis - this.state.lastChestLootTickAtMillis > CHEST_LOOT_TICK_PAUSE_THRESHOLD_MILLIS) {
               long elapsedPause = nowMillis - this.state.lastChestLootTickAtMillis;
               if (this.state.chestLootStartedAtMillis != 0L) {
                  this.state.chestLootStartedAtMillis += elapsedPause;
               }

               if (this.state.nearChestLootStartedAtMillis != 0L) {
                  this.state.nearChestLootStartedAtMillis += elapsedPause;
               }
            }

            this.state.lastChestLootTickAtMillis = nowMillis;
            if (this.state.nearChestLootStartedAtMillis == 0L && mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition)) <= NEAR_CHEST_LOOT_DISTANCE_SQUARED) {
               this.state.nearChestLootStartedAtMillis = nowMillis;
            }

            boolean nearTimeout = this.state.nearChestLootStartedAtMillis != 0L
               && nowMillis - this.state.nearChestLootStartedAtMillis > AutoLooterPolicy.getRetryTimeout(AutoLooterPolicy.getOpenClickDelay(this.getClampedLatencyMillis()), 3);
            boolean farTimeout = this.state.nearChestLootStartedAtMillis == 0L && this.state.chestLootStartedAtMillis != 0L && nowMillis - this.state.chestLootStartedAtMillis > this.state.chestApproachTimeoutMillis;
            if (!nearTimeout && !farTimeout) {
               double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition)));
               if (distance <= CLEAR_PATH_FAILURE_NEAR_CHEST_DISTANCE) {
                  this.clearChestPathFailureCount(chestPosition);
               }

               AutoLooterPolicy.Dead deadPathResult = this.state.lootDeadPathGuard.update(monotonicTimeMillis(), distance > DEAD_CHEST_PATH_MIN_DISTANCE, this.isBaritoneCompletelyIdle());
               if (deadPathResult == AutoLooterPolicy.Dead.RETRY && this.requestBaritoneNearPath(chestPosition, 1)) {
                  this.traceLooterMessage(
                     "путь к сундуку " + formatBlockPosition(chestPosition) + " умер, пробую ещё раз (" + this.state.lootDeadPathGuard.getRetryCount() + "/2)"
                  );
               } else if (deadPathResult == AutoLooterPolicy.Dead.GIVE_UP && this.tryRelaxedPathTo(DEAD_CHEST_PATH_CONTEXT_LABEL, chestPosition)) {
                  this.state.lootDeadPathGuard.reset();
               } else if (deadPathResult == AutoLooterPolicy.Dead.GIVE_UP) {
                  long cooldownMillis = this.applyFailedChestPathCooldown(chestPosition, chestInfo);
                  this.applyPathFailureCooldownToAdjacentChestHalf(chestPosition);
                  this.traceLooterMessage(
                     "до сундука "
                        + formatBlockPosition(chestPosition)
                        + " пути нет (стою в "
                        + (int)distance
                        + " бл, мой y="
                        + mc.player.getBlockY()
                        + ") — откладываю на "
                        + cooldownMillis / DEAD_CHEST_PATH_TRACE_MILLIS_PER_MINUTE
                        + " мин"
                  );
                  this.state.lootDeadPathGuard.reset();
                  this.finishChestLootAttempt(chestInfo, true);
               } else {
                  double interactionDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition)));
                  if (!(mc.player.containerMenu instanceof ChestMenu) && this.isChestCovered(chestPosition)) {
                     this.traceLooterMessage(COVERED_CHEST_LOOT_MESSAGE);
                     this.finishFailedChestLootAttempt(chestInfo);
                  } else if (interactionDistance > CHEST_FRESH_TIMER_CHECK_MIN_DISTANCE
                     && !(mc.player.containerMenu instanceof ChestMenu)
                     && chestInfo != null
                     && chestInfo.lastTimerSeenAtMillis != 0L
                     && monotonicTimeMillis() - chestInfo.lastTimerSeenAtMillis < CHEST_FRESH_TIMER_MESSAGE_WINDOW_MILLIS
                     && chestInfo.readyAtMillis > monotonicTimeMillis()) {
                     this.traceLooterMessage(CHEST_TIMER_REFRESH_ABORT_MESSAGE);
                     if (chestInfo != null) {
                        chestInfo.retryNotBeforeMillis = Math.max(
                           chestInfo.retryNotBeforeMillis, Math.min(chestInfo.readyAtMillis, monotonicTimeMillis() + CHEST_FRESH_TIMER_RETRY_DELAY_MILLIS)
                        );
                     }

                     this.finishFailedChestLootAttempt((AutoLooter.ChestInfo)null);
                  } else if (mc.player.containerMenu instanceof ChestMenu chestMenu) {
                     if (!this.isChestWithinInteractionReach(chestPosition, interactionDistance)) {
                        mc.player.closeContainer();
                     } else {
                        long windowNowMillis = monotonicTimeMillis();
                        int occupiedSlots = 0;

                        for (int occupiedScanSlot = 0;
                           occupiedScanSlot < chestMenu.getContainer().getContainerSize();
                           occupiedScanSlot++
                        ) {
                           if (!chestMenu.getSlot(occupiedScanSlot).getItem().isEmpty()) {
                              occupiedSlots++;
                           }
                        }

                        if (this.state.containerWindowOpenedAtMillis == 0L) {
                           this.state.containerWindowOpenedAtMillis = windowNowMillis;
                           this.state.initialChestSelectedStackCount = -1;
                           this.state.previousChestOccupiedSlotCount = occupiedSlots;
                           this.state.chestContentsChangedAtMillis = windowNowMillis;
                           this.traceLooterMessage("окно лута открыто: внутри " + occupiedSlots + " стопок, свободных слотов у меня " + this.countEmptyInventorySlots());
                        } else {
                           if (occupiedSlots != this.state.previousChestOccupiedSlotCount) {
                              this.state.previousChestOccupiedSlotCount = occupiedSlots;
                              this.state.chestContentsChangedAtMillis = windowNowMillis;
                           }

                           int selectedLootCount = 0;
                           int containerSlotCount = chestMenu.getContainer().getContainerSize();

                           for (int selectedScanSlot = 0;
                              selectedScanSlot < containerSlotCount;
                              selectedScanSlot++
                           ) {
                              ItemStack selectedStack = chestMenu.getSlot(selectedScanSlot).getItem();
                              if (!selectedStack.isEmpty() && this.isLootStackSelected(selectedStack) && !this.isRequiredSupplyStack(selectedStack)) {
                                 selectedLootCount++;
                              }
                           }

                           if (this.state.initialChestSelectedStackCount >= 0
                              || selectedLootCount != 0
                              || AutoLooterPolicy.areContainerContentsSettled(windowNowMillis, this.state.containerWindowOpenedAtMillis, this.state.chestContentsChangedAtMillis, occupiedSlots)) {
                              if (this.state.initialChestSelectedStackCount < 0) {
                                 this.state.initialChestSelectedStackCount = selectedLootCount;
                                 this.state.chestTrashLogged = false;
                                 if (selectedLootCount > 0 && this.countEmptyInventorySlots() == 0) {
                                    this.traceLooterMessage(SELECTED_CHEST_LOOT_FULL_INVENTORY_MESSAGE);
                                 }
                              }

                              if (occupiedSlots == 0 && this.state.initialChestSelectedStackCount >= 0) {
                                 int initialLootCount = Math.max(0, this.state.initialChestSelectedStackCount);
                                 mc.player.closeContainer();
                                 if (initialLootCount == 0) {
                                    this.traceLooterMessage(
                                       "сундук "
                                          + chestPosition.getX()
                                          + " "
                                          + chestPosition.getY()
                                          + " "
                                          + chestPosition.getZ()
                                          + " без ценного (морковь и мусор не в счёт) — не считаю"
                                    );
                                    this.resetChestMissCount(chestInfo);
                                 } else {
                                    this.completeSuccessfulChestLoot(chestPosition, chestInfo, initialLootCount);
                                 }
                              } else if (windowNowMillis - this.state.containerWindowOpenedAtMillis > CHEST_LOOT_TRANSFER_TIMEOUT_MILLIS) {
                                 int takenLootCount = Math.max(0, this.state.initialChestSelectedStackCount - selectedLootCount);
                                 this.traceLooterMessage(
                                    "лут застрял (десинк?): "
                                       + selectedLootCount
                                       + " ценных так и не переехали, забрал "
                                       + takenLootCount
                                 );
                                 mc.player.closeContainer();
                                 if (takenLootCount == 0) {
                                    this.finishFailedChestLootAttempt(chestInfo);
                                 } else {
                                    this.completeSuccessfulChestLoot(chestPosition, chestInfo, takenLootCount);
                                 }
                              } else if (!mc.player.isUsingItem()) {
                                 if (this.state.raceClickTimer.hasElapsed(CHEST_LOOT_TRANSFER_INTERVAL_MILLIS, true)) {
                                    for (int transferSlot = 0;
                                       transferSlot < containerSlotCount;
                                       transferSlot++
                                    ) {
                                       ItemStack transferStack = chestMenu.getSlot(transferSlot).getItem();
                                       if (!transferStack.isEmpty()) {
                                          if (this.isLootStackSelected(transferStack)) {
                                             mc.gameMode
                                                .handleInventoryMouseClick(
                                                   chestMenu.containerId, transferSlot, 0, ClickType.QUICK_MOVE, mc.player
                                                );
                                          } else {
                                             if (!this.state.chestTrashLogged) {
                                                this.traceLooterMessage(
                                                   "мусор: «"
                                                      + transferStack.getHoverName().getString()
                                                      + "» ×"
                                                      + transferStack.getCount()
                                                      + " — выкидываю из сундука"
                                                );
                                             }

                                             mc.gameMode
                                                .handleInventoryMouseClick(
                                                   chestMenu.containerId, transferSlot, 1, ClickType.THROW, mc.player
                                                );
                                          }
                                       }
                                    }

                                    this.state.chestTrashLogged = true;
                                 }
                              }
                           }
                        }
                     }
                  } else if (!(interactionDistance > CHEST_LOOT_AIM_START_DISTANCE)) {
                     if (!this.state.aimingAtInteractionTarget) {
                        this.cancelAllPathing();
                        if (MovementDirectionUtils.isMoving()) {
                           return;
                        }

                        this.state.aimingAtInteractionTarget = true;
                        this.setLooterRotationOwnership(true);
                     }

                     float aimAngle = this.rotateTowardTargetPosition(this.findVisibleBlockAimPoint(chestPosition));
                     if (!(aimAngle > CHEST_LOOT_MAX_CLICK_ANGLE)) {
                        if (!this.handleUnsafeHeldItemBeforeContainerOpen()) {
                           if (this.state.phaseActionTimer.hasElapsed(AutoLooterPolicy.getOpenClickDelay(this.getClampedLatencyMillis()), true)) {
                              this.clickChestTop(chestPosition, this.state.lootChestClickAttempts);
                              if (++this.state.lootChestClickAttempts > 3) {
                                 this.traceLooterMessage(CHEST_LOOT_TOO_MANY_CLICKS_MESSAGE);
                                 this.finishFailedChestLootAttempt(chestInfo);
                              }
                           }
                        }
                     }
                  } else {
                     this.releaseChestAim();
                     long pathNowMillis = monotonicTimeMillis();
                     if (pathNowMillis - this.state.lastLootPathRequestedAtMillis
                           > (this.isBaritonePathing() && this.hasMatchingBaritoneNearGoal(chestPosition, 1) ? ACTIVE_CHEST_LOOT_REPATH_INTERVAL_MILLIS : IDLE_CHEST_LOOT_REPATH_INTERVAL_MILLIS)
                        && this.requestBaritoneNearPath(chestPosition, 1)) {
                        this.state.lastLootPathRequestedAtMillis = pathNowMillis;
                     }
                  }
               }
            } else {
               this.traceLooterMessage(
                  "лут не сложился за отведённое время — бросаю сундук "
                     + formatBlockPosition(chestPosition)
                     + (nearTimeout ? NEAR_CHEST_LOOT_TIMEOUT_LABEL : FAR_CHEST_LOOT_TIMEOUT_LABEL)
                     + (nowMillis - (nearTimeout ? this.state.nearChestLootStartedAtMillis : this.state.chestLootStartedAtMillis)) / CHEST_LOOT_TIMEOUT_TRACE_MILLIS_PER_SECOND
                     + " с)"
               );
               this.finishFailedChestLootAttempt(chestInfo);
            }
         }
      }
   }

   private boolean hasAngryWardenWithin(double radius) {
      double radiusSquared = radius * radius;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden warden
            && warden.getClientAngerLevel() >= 80
            && mc.player.distanceToSqr(warden) <= radiusSquared) {
            return true;
         }
      }

      return false;
   }

   private void repairStuckSneakKey() {
      if (!this.state.forcedSneaking && !this.state.wardenSneaking) {
         if (this.state.sneakRepairPulse) {
            this.state.sneakRepairPulse = false;
            IBaritone releaseBaritone = this.getSessionBaritone();
            if (releaseBaritone != null) {
               try {
                  releaseBaritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, false);
               } catch (Throwable sneakReleaseFailure) {
               }
            }

            if (!BotSessionManager.getInstance().isContextSwapped() && mc.options != null) {
               mc.options.keyShift.setDown(false);
            }
         } else if (mc.player.isCrouching()) {
            if (this.state.stuckSneakRepairTimer.hasElapsed(STUCK_SNEAK_REPAIR_INTERVAL_MILLIS, true)) {
               this.traceChangedMessage(STUCK_SNEAK_REPAIR_TRACE_KEY, STUCK_SNEAK_REPAIR_MESSAGE);
               this.state.sneakRepairPulse = true;
               IBaritone pressBaritone = this.getSessionBaritone();
               if (pressBaritone != null) {
                  try {
                     pressBaritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, true);
                  } catch (Throwable sneakPressFailure) {
                  }
               }

               if (!BotSessionManager.getInstance().isContextSwapped() && mc.options != null) {
                  mc.options.keyShift.setDown(true);
               }
            }
         }
      }
   }

   private ItemEntity findNearestValuableGroundDrop(double radius) {
      ItemEntity bestDrop = null;
      double bestDistanceSquared = INITIAL_NEAREST_GROUND_DROP_DISTANCE_SQUARED;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof ItemEntity dropEntity && !this.isEntityIdOnCooldown(dropEntity.getId())) {
            double distanceSquared = dropEntity.distanceToSqr(mc.player);
            if (!(distanceSquared > radius * radius)) {
               ItemStack stack = dropEntity.getItem();
               if (!stack.isEmpty() && this.isLootStackSelected(stack) && distanceSquared < bestDistanceSquared) {
                  bestDistanceSquared = distanceSquared;
                  bestDrop = dropEntity;
               }
            }
         }
      }

      return bestDrop;
   }

   private void traceChangedMessage(String key, String message) {
      String previousMessage = this.state.lastTraceMessages.get(key);
      if (!message.equals(previousMessage)) {
         if (this.state.lastTraceMessages.size() > 128) {
            this.state.lastTraceMessages.clear();
         }

         this.state.lastTraceMessages.put(key, message);
         this.traceLooterMessage(message);
      }
   }

   private int findEmptyOrSelectedHotbarSlot() {
      Inventory inventory = mc.player.getInventory();

      for (int slotIndex = 0; slotIndex < 9; slotIndex++) {
         if (inventory.getItem(slotIndex).isEmpty()) {
            return slotIndex;
         }
      }

      return inventory.selected;
   }

   private void tickEndCenterTravel() {
      if (!this.isInEndEnvironment()) {
         this.state.phase = AutoLooter.Phase.CHECK;
         this.state.environmentCheckTimer.reset();
      } else if (mc.player.getY() <= END_FARM_LEVEL_MAX_HEIGHT) {
         this.cancelAllPathing();
         this.state.phase = AutoLooter.Phase.END_POTS;
         this.state.endTargetPosition = null;
         this.state.phaseActionTimer.reset();
         this.traceLooterMessage(END_ALREADY_AT_FARM_LEVEL_MESSAGE);
      } else {
         this.releaseExpiredAimStop();
         this.tickStuckMovement();
         double centerDeltaX = mc.player.getX() - END_CENTER.x;
         double centerDeltaZ = mc.player.getZ() - END_CENTER.z;
         if (Math.sqrt(centerDeltaX * centerDeltaX + centerDeltaZ * centerDeltaZ) <= END_CENTER_DIVE_RADIUS) {
            this.cancelAllPathing();
            this.state.phase = AutoLooter.Phase.END_DIVE;
            this.state.phaseActionTimer.reset();
            this.traceLooterMessage(END_CENTER_REACHED_MESSAGE);
         } else {
            long nowMillis = monotonicTimeMillis();
            if (nowMillis - this.state.lastPathRequestedAtMillis > END_CENTER_REPATH_INTERVAL_MILLIS && this.requestBaritoneNearPath(new BlockPos(0, 82, 0), 2)) {
               this.state.lastPathRequestedAtMillis = nowMillis;
            }
         }
      }
   }

   private BlockPos findNearestSettledReadyChest(double radius) {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      double bestDistanceSquared = INITIAL_SETTLED_READY_CHEST_DISTANCE_SQUARED;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         double distanceSquared = this.horizontalDistanceSquaredToBlockCenter(entry.getKey());
         if (!(distanceSquared > radius * radius)) {
            if (chestInfo.nearChestSinceMillis == 0L) {
               chestInfo.nearChestSinceMillis = nowMillis;
            } else if (nowMillis >= chestInfo.retryNotBeforeMillis
               && !this.state.lootedChestPositions.contains(entry.getKey())
               && !this.isClaimedByAnotherSession(entry.getKey())
               && !this.isChestCovered(entry.getKey())) {
               long settleMillis = AutoLooterPolicy.getChestObservationDelay(
                  Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(entry.getKey()))), this.hasRecentChestTimerMessage(nowMillis), SETTLED_READY_CHEST_BASE_DELAY_MILLIS
               );
               if (nowMillis - chestInfo.nearChestSinceMillis >= settleMillis
                  && (
                     chestInfo.lastTimerSeenAtMillis == 0L
                        || nowMillis - chestInfo.lastTimerSeenAtMillis >= settleMillis
                  )
                  && chestInfo.readyAtMillis <= nowMillis
                  && distanceSquared < bestDistanceSquared) {
                  bestDistanceSquared = distanceSquared;
                  bestPosition = entry.getKey();
               }
            }
         }
      }

      return bestPosition;
   }

   private void releaseChestAim() {
      if (this.state.aimingAtInteractionTarget) {
         this.state.aimingAtInteractionTarget = false;
         if (mc.player != null) {
            try {
               SmoothRotationHandler.aim(new Rotation(mc.player), 1.0F, 1.0F, 0, 10);
               SmoothRotationHandler.getInstance().reset();
               this.state.smoothRotationTargetAtMillis = 0L;
            } catch (Throwable chestAimReleaseFailure) {
            }
         }
      }
   }

   private BlockPos findLootContainerBelow(BlockPos position) {
      for (int verticalOffset = 0; verticalOffset >= -3; verticalOffset--) {
         BlockPos candidatePosition = position.offset(0, verticalOffset, 0);
         Block block = mc.level.getBlockState(candidatePosition).getBlock();
         if (block instanceof ChestBlock) {
            return candidatePosition.immutable();
         }

         if (this.isCopperMode() && block instanceof BarrelBlock) {
            return candidatePosition.immutable();
         }
      }

      return null;
   }

   private double getRecentEntityApproachDistance(Entity entity, double distance) {
      long nowMillis = monotonicTimeMillis();
      double[] distanceHistory = this.state.entityDistanceHistory.get(entity.getId());
      if (distanceHistory == null) {
         this.state.entityDistanceHistory.put(entity.getId(), new double[]{distance, nowMillis, 0.0});
         return 0.0;
      }

      long sampleAgeMillis = nowMillis - (long)distanceHistory[1];
      if (sampleAgeMillis >= ENTITY_APPROACH_SAMPLE_INTERVAL_MILLIS) {
         distanceHistory[2] = sampleAgeMillis > ENTITY_APPROACH_STALE_SAMPLE_MILLIS ? 0.0 : distanceHistory[0] - distance;
         distanceHistory[0] = distance;
         distanceHistory[1] = nowMillis;
      }

      return distanceHistory[2];
   }

   boolean getTracePathingActive() {
      return this.isBaritonePathing();
   }

   private void tickDeathRecovery() {
      if (mc.player.isDeadOrDying()) {
         this.setUsingMainHandItem(false);
         if (this.state.phaseActionTimer.hasElapsed(RESPAWN_RETRY_INTERVAL_MILLIS, true)) {
            mc.player.respawn();
            if (!BotSessionManager.getInstance().isContextSwapped() && mc.screen instanceof DeathScreen) {
               mc.setScreen(null);
            }

            this.traceLooterMessage(RESPAWN_SENT_MESSAGE);
         }
      } else {
         this.state.deathDetected = false;
         this.state.lootedChestCount = 0;
         this.state.lootedChestPositions.clear();
         this.state.saveRequested = false;
         this.state.lootedPotCount = 0;
         this.state.brushedSandCount = 0;
         this.state.endTargetPosition = null;
         this.state.farmDropCheckPosition = null;
         this.state.farmDropCheckDeadlineMillis = 0L;
         this.state.brushingHeld = false;
         this.state.activeBrushedBlockPosition = null;
         if (this.state.forwardWalking) {
            this.state.forwardWalking = false;
            this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
         }

         this.state.aimingAtInteractionTarget = false;
         this.releaseChestAim();
         this.state.rememberedSpeedRemainingSeconds = 0L;
         this.state.rememberedInvisibilityRemainingSeconds = 0L;
         this.traceLooterMessage(RESPAWN_RESTOCK_MESSAGE);
         this.state.needsSpeedRestock = true;
         this.state.needsInvisibilityRestock = true;
         this.state.needsFoodRestock = true;
         this.state.speedRestockExhausted = false;
         this.state.invisibilityRestockExhausted = false;
         this.state.foodRestockExhausted = false;
         this.state.restockFailed = false;
         this.state.phase = AutoLooter.Phase.SAVE;
         this.state.joinCommandSent = false;
         this.state.phaseActionTimer.reset();
      }
   }

   private boolean isWalkableGroundCell(BlockPos position) {
      return mc.level.getBlockState(position).getCollisionShape(mc.level, position).isEmpty()
         && mc.level.getBlockState(position.above()).getCollisionShape(mc.level, position.above()).isEmpty()
         && !mc.level.getBlockState(position.below()).getCollisionShape(mc.level, position.below()).isEmpty();
   }

   private boolean isAimedBlockStable(BlockPos position, double range) {
      BlockPos aimedPosition = sg.SessionBlockRaycast.getBlockPos(range, true);
      long nowMillis = monotonicTimeMillis();
      if (aimedPosition == null || !aimedPosition.equals(position)) {
         this.state.stableRayBlockPosition = aimedPosition;
         this.state.stableRayStartedAtMillis = aimedPosition == null ? 0L : nowMillis;
         return false;
      }

      if (position.equals(this.state.stableRayBlockPosition) && this.state.stableRayStartedAtMillis != 0L) {
         return nowMillis - this.state.stableRayStartedAtMillis >= AIMED_BLOCK_STABILITY_MILLIS;
      }

      this.state.stableRayBlockPosition = position.immutable();
      this.state.stableRayStartedAtMillis = nowMillis;
      return false;
   }

   private boolean isInvisibilityPotion(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean hasKnownEffects = false;

            for (MobEffectInstance effect : potionContents.getAllEffects()) {
               hasKnownEffects = true;
               if (effect.getEffect().is(MobEffects.INVISIBILITY)) {
                  return true;
               }
            }

            if (hasKnownEffects) {
               return false;
            }
         }

         return stack.getHoverName().getString().toLowerCase().contains(INVISIBILITY_POTION_NAME_FRAGMENT);
      } else {
         return false;
      }
   }

   private boolean hasForeignPlayerWithin(double radius) {
      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player
            && !this.isManagedBotPlayer(otherPlayer)
            && otherPlayer.distanceToSqr(mc.player) <= radius * radius) {
            return true;
         }
      }

      return false;
   }

   private long getMinimumEffectSecondsBeforeRestock() {
      return this.isEndMode() ? END_MIN_EFFECT_SECONDS_BEFORE_RESTOCK : OTHER_MIN_EFFECT_SECONDS_BEFORE_RESTOCK;
   }

   private boolean isInteractiveBlock(BlockPos position) {
      BlockState blockState = mc.level.getBlockState(position);

      try {
         if (blockState.getMenuProvider(mc.level, position) != null) {
            return true;
         }
      } catch (Throwable menuProviderReadFailure) {
      }

      Block block = blockState.getBlock();
      return block instanceof ChestBlock
         || block instanceof BarrelBlock
         || block instanceof ShulkerBoxBlock
         || block instanceof EnderChestBlock
         || block instanceof DecoratedPotBlock
         || block instanceof ChiseledBookShelfBlock
         || block instanceof DoorBlock
         || block instanceof TrapDoorBlock
         || block instanceof FenceGateBlock
         || block instanceof ButtonBlock
         || block instanceof LeverBlock
         || block instanceof BedBlock;
   }

   private List<Vec3> getWardenPositions() {
      List<Vec3> positions = new ArrayList<>();

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden) {
            positions.add(entity.position());
         }
      }

      return positions;
   }

   int getTraceCurrentAnarchy() {
      return this.getCurrentAnarchy();
   }

   private float rotateTowardTargetPosition(Vec3 targetPosition) {
      if (this.state.smoothRotationTargetAtMillis == 0L) {
         this.state.targetRotationState.invalidate();
      }

      this.state.smoothRotationTargetAtMillis = monotonicTimeMillis();
      return sg.EventLootFlightRotation.rotateNeuralDirectToward(this.state.targetRotationState, targetPosition);
   }

   private void storeChestHistory(BlockPos position, AutoLooter.ChestInfo chestInfo) {
      if (position != null && chestInfo != null) {
         int currentAnarchy = this.getCurrentAnarchy();
         if (currentAnarchy > 0) {
            this.state
               .chestHistoryByAnarchy
               .computeIfAbsent(currentAnarchy, uncachedAnarchy -> new HashMap<>())
               .put(position.immutable(), new long[]{chestInfo.retryNotBeforeMillis, chestInfo.retryBackoffLevel});
         }
      }
   }

   private void tickSupplyDrinking() {
      if (monotonicTimeMillis() - this.state.drinkStartedAtMillis > DRINK_PHASE_MAX_DURATION_MILLIS) {
         this.setUsingMainHandItem(false);
         this.disableCurrentOwnerWithReason(DRINK_PHASE_TIMEOUT_CAUSE);
      } else if (mc.player.containerMenu != mc.player.inventoryMenu) {
         mc.player.closeContainer();
      } else if (mc.screen != null && !BotSessionManager.getInstance().isContextSwapped()) {
         this.state.drinkStartedAtMillis = monotonicTimeMillis();
         this.traceChangedMessage(DRINK_OPEN_SCREEN_TRACE_KEY, DRINK_OPEN_SCREEN_MESSAGE);
      } else {
         this.state.lastTraceMessages.remove(DRINK_CLEAR_SCREEN_TRACE_KEY);
         this.releaseExpiredAimStop();
         if (this.handleNearbyWardenEvasion(null)) {
            this.setUsingMainHandItem(false);
            this.state.drinkStartedAtMillis = monotonicTimeMillis();
         } else {
            boolean homeTeleportPending = this.state.drinkHomeCommandSentAtMillis != 0L && monotonicTimeMillis() - this.state.drinkHomeCommandSentAtMillis < DRINK_HOME_TELEPORT_PENDING_MILLIS;
            if (this.state.wanderDuringDrinking && !homeTeleportPending && !this.state.waitingForAimStop && this.state.phaseActionTimer.hasElapsed(DRINK_WANDER_INTERVAL_MILLIS, true)) {
               this.wanderAroundChest(mc.player.blockPosition());
            }

            if (this.isLootServerSelected(DRINK_HOME_REQUIRED_MODE_VALUE) && (this.state.drinkHomeCommandSentAtMillis == 0L || monotonicTimeMillis() - this.state.drinkHomeCommandSentAtMillis > DRINK_HOME_COMMAND_COOLDOWN_MILLIS) && (this.isFarFromCurrentAnarchyFarmSpot() || this.state.homeReturnCheckTimer.hasElapsed(DRINK_HOME_CHECK_INTERVAL_MILLIS, true) && this.shouldReturnHomeToFarmSpot())) {
               if (++this.state.drinkHomeCommandAttempts > 3) {
                  this.disableCurrentOwnerWithReason("не могу попасть в город: /home не сработал " + this.state.drinkHomeCommandAttempts + " раз");
                  return;
               }

               this.state.drinkHomeCommandSentAtMillis = monotonicTimeMillis();
               this.sendTrackedCommand(DRINK_HOME_COMMAND_CAUSE);
               this.traceLooterMessage("перед питьём не в городе — пишу /home и пью, пока греется телепорт (" + this.state.drinkHomeCommandAttempts + "/3)");
            }

            if (mc.player.isUsingItem() || !this.moveGlassBottleOutOfHotbar()) {
               if (!this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
                  if (this.ensureHeldStackMatches(this::isSpeedTwoPotion)) {
                     this.useHeldItemSafely();
                  }
               } else if (!this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion)) {
                  if (this.ensureHeldStackMatches(this::isInvisibilityPotion)) {
                     this.useHeldItemSafely();
                  }
               } else if (!this.needsFoodOrHealing() || !sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT)) {
                  this.setUsingMainHandItem(false);
                  this.freeMainHandIntoInventory();
                  this.state.phase = AutoLooter.Phase.CHECK;
                  this.state.environmentCheckTimer.reset();
                  this.traceLooterMessage("заправился: скорость=" + this.hasMovementSpeedEffect() + " невидимость=" + this.hasInvisibilityOrGlowingEffect() + " голод=" + mc.player.getFoodData().getFoodLevel());
               } else if (this.ensureHeldStackMatches(stack -> stack.getItem() == Items.GOLDEN_CARROT)) {
                  this.useHeldItemSafely();
               }
            }
         }
      }
   }

   private boolean isEntityIdOnCooldown(int entityId) {
      Long expiresAtMillis = this.state.entityIdCooldowns.get(entityId);
      if (expiresAtMillis == null) {
         return false;
      } else if (monotonicTimeMillis() >= expiresAtMillis) {
         this.state.entityIdCooldowns.remove(entityId);
         return false;
      } else {
         return true;
      }
   }

   private static double estimateBetweenPositionsMillis(BlockPos fromPosition, BlockPos toPosition) {
      double distance = Math.sqrt(Vec3.atCenterOf(fromPosition).distanceToSqr(Vec3.atCenterOf(toPosition)));
      return distance * BETWEEN_POSITIONS_MILLIS_PER_SECOND / BETWEEN_POSITIONS_BLOCKS_PER_SECOND;
   }

   private boolean hasRecentChestTimerMessage(long nowMillis) {
      for (AutoLooter.ChestInfo chestInfo : this.state.chestInfos.values()) {
         if (chestInfo.lastTimerSeenAtMillis != 0L && nowMillis - chestInfo.lastTimerSeenAtMillis < RECENT_CHEST_TIMER_MESSAGE_WINDOW_MILLIS) {
            return true;
         }
      }

      return false;
   }

   private BlockPos findBestRecentlyReadyChestWithin(double radius) {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      double bestScore = INITIAL_RECENTLY_READY_CHEST_SCORE;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         BlockPos position = entry.getKey();
         boolean recentReadyObservation = AutoLooterPolicy.isReadyObservationRecent(chestInfo.readyObservedAtMillis, nowMillis);
         if ((recentReadyObservation || AutoLooterPolicy.isChestTimerRecentlyExpired(chestInfo.expiredReadyAtMillis, nowMillis))
            && chestInfo.readyAtMillis <= nowMillis
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.lootedChestPositions.contains(position)
            && !this.isChestCovered(position)
            && !this.isClaimedByAnotherSession(position)
            && !(mc.player.distanceToSqr(Vec3.atCenterOf(position)) > radius * radius)
            && (!this.state.carryingValuableLoot || this.getPositionIfNoWardenNearby(position) != null)) {
            double score = this.estimateTravelSeconds(position) * (recentReadyObservation ? 1.0 : RECENTLY_EXPIRED_CHEST_TRAVEL_MULTIPLIER);
            if (score < bestScore) {
               bestScore = score;
               bestPosition = position;
            }
         }
      }

      return bestPosition;
   }

   private boolean hasWardenNearPosition(Vec3 position, double radius) {
      double radiusSquared = radius * radius;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden
            && entity.position().distanceToSqr(position) <= radiusSquared) {
            return true;
         }
      }

      return false;
   }

   private void updateWardenSneaking() {
      double nearestWardenDistance = INITIAL_SNEAK_WARDEN_DISTANCE;
      int nearestWardenAnger = 0;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden warden) {
            double wardenDistance = warden.distanceTo(mc.player);
            if (wardenDistance < nearestWardenDistance) {
               nearestWardenDistance = wardenDistance;
               nearestWardenAnger = warden.getClientAngerLevel();
            }
         }
      }

      double remainingChestSeconds = NO_SNEAK_CHEST_REMAINING_SECONDS;
      BlockPos targetChestPosition = this.state.phase == AutoLooter.Phase.RUSH ? this.state.raceChestPosition : (this.state.phase == AutoLooter.Phase.LOOT ? this.state.currentLootChestPosition : null);
      if (targetChestPosition != null) {
         AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(targetChestPosition);
         remainingChestSeconds = chestInfo != null && chestInfo.readyAtMillis > 0L
            ? (chestInfo.readyAtMillis - monotonicTimeMillis()) / SNEAK_CHEST_MILLIS_PER_SECOND
            : 0.0;
      }

      boolean recentNoise = monotonicTimeMillis() < this.state.healthRecoveryUntilMillis;
      boolean tourGraceActive = this.state.phase == AutoLooter.Phase.TOUR && monotonicTimeMillis() - this.state.tourWanderStartedAtMillis < TOUR_SNEAK_GRACE_PERIOD_MILLIS;
      double foreignPlayerDistance = this.state.carryingValuableLoot ? this.nearestForeignPlayerDistance() : NO_SNEAK_FOREIGN_PLAYER_DISTANCE;
      boolean quietTourSneak = tourGraceActive
         && AutoLooterPolicy.hasCalmTourWindow(nearestWardenDistance, nearestWardenAnger, recentNoise, foreignPlayerDistance);
      long nowMillis = monotonicTimeMillis();
      boolean chestReady = targetChestPosition != null
         && (
            this.state.phase == AutoLooter.Phase.LOOT
               || this.state.chestInfos.get(targetChestPosition) == null
               || this.state.chestInfos.get(targetChestPosition).readyAtMillis <= nowMillis
         );
      boolean closeToTarget = targetChestPosition != null
         && mc.player.distanceToSqr(Vec3.atCenterOf(targetChestPosition)) <= SNEAK_TARGET_NEAR_DISTANCE_SQUARED;
      boolean sneakSuppressed = nowMillis < this.state.wardenEscapeUntilMillis || nowMillis < this.state.healthRecoveryUntilMillis;
      double remainingTravelMargin = targetChestPosition == null
         ? NO_SNEAK_TRAVEL_MARGIN
         : (chestReady ? 0.0 : remainingChestSeconds - this.estimateTravelSeconds(targetChestPosition));
      boolean threatSneak = !closeToTarget
         && !sneakSuppressed
         && AutoLooterPolicy.hasCalmWardenDetourWindow(nearestWardenDistance, nearestWardenAnger, recentNoise, remainingTravelMargin)
         && foreignPlayerDistance > SNEAK_FOREIGN_PLAYER_EXCLUSION_DISTANCE;
      boolean shouldSneak = !this.isOnSaveAnarchy() && (threatSneak || quietTourSneak);
      if (shouldSneak != this.state.wardenSneaking) {
         this.state.wardenSneaking = shouldSneak;
         this.setSneakInput(shouldSneak || this.state.forcedSneaking);
         this.traceLooterMessage(
            !shouldSneak
               ? SNEAK_RELEASED_MESSAGE
               : (
                  quietTourSneak && nearestWardenAnger <= 0
                     ? "варден в " + (int)nearestWardenDistance + " бл, игроков нет — хожу вприсядку, чтобы не агрить"
                     : "варден в " + (int)nearestWardenDistance + " бл подозревает (злость " + nearestWardenAnger + ") — крадусь, чтобы не шуметь"
               )
         );
      }
   }

   private void renderChestTimers() {
      float screenWidth = GuiTransform.getScreenWidth();
      float screenHeight = GuiTransform.getScreenHeight();
      long nowMillis = monotonicTimeMillis();
      FontRenderer font = Fonts.V8.get(CHEST_TIMER_FONT_SIZE);
      float fontHeight = font.fontHeight();
      Vector4f clipPosition = new Vector4f();

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         long remainingMillis = chestInfo.readyAtMillis - nowMillis;
         boolean knownTimer = chestInfo.readyAtMillis > 0L && remainingMillis >= CHEST_TIMER_KNOWN_MIN_REMAINING_MILLIS;
         long readyObservationAgeMillis = chestInfo.readyObservedAtMillis == 0L
            ? NO_READY_OBSERVATION_AGE_MILLIS
            : nowMillis - chestInfo.readyObservedAtMillis;
         BlockPos chestPosition = entry.getKey();
         boolean currentTarget = chestPosition.equals(this.state.currentLootChestPosition)
            || !knownTimer && chestPosition.equals(this.state.raceChestPosition);
         boolean recentlyExpiredTimer = AutoLooterPolicy.isChestTimerRecentlyExpired(chestInfo.expiredReadyAtMillis, nowMillis);
         if (knownTimer || readyObservationAgeMillis < CHEST_READY_OBSERVATION_VISIBLE_MILLIS || recentlyExpiredTimer || currentTarget) {
            clipPosition.set(
               (float)(chestPosition.getX() + CHEST_TIMER_CENTER_X_OFFSET - this.renderCameraPosition.x),
               (float)(chestPosition.getY() + CHEST_TIMER_HEIGHT_OFFSET - this.renderCameraPosition.y),
               (float)(chestPosition.getZ() + CHEST_TIMER_CENTER_Z_OFFSET - this.renderCameraPosition.z),
               1.0F
            );
            this.renderProjectionMatrix.transform(clipPosition);
            if (!(clipPosition.w <= CHEST_TIMER_MIN_CLIP_W)) {
               float screenX = (clipPosition.x / clipPosition.w + 1.0F) * screenWidth / 2.0F;
               float screenY = (1.0F - clipPosition.y / clipPosition.w) * screenHeight / 2.0F;
               if (!(screenX < CHEST_TIMER_MIN_SCREEN_X)
                  && !(screenY < CHEST_TIMER_MIN_SCREEN_Y)
                  && !(screenX > screenWidth + CHEST_TIMER_RIGHT_OVERSCAN)
                  && !(screenY > screenHeight + CHEST_TIMER_BOTTOM_OVERSCAN)) {
                  String label;
                  int labelColor;
                  if (!knownTimer) {
                     boolean readyConfirmed = readyObservationAgeMillis < CHEST_READY_LABEL_FRESH_MILLIS || currentTarget;
                     label = readyConfirmed ? CHEST_READY_CONFIRMED_LABEL : CHEST_READY_UNCONFIRMED_LABEL;
                     labelColor = readyConfirmed ? ColorUtils.argb(120, 235, 120, 255) : ColorUtils.argb(150, 190, 150, 220);
                  } else if (remainingMillis <= 0L) {
                     label = CHEST_TIMER_EXPIRED_LABEL;
                     labelColor = ColorUtils.argb(120, 235, 120, 255);
                  } else {
                     long remainingSeconds = (remainingMillis + CHEST_TIMER_ROUND_UP_MILLIS) / CHEST_TIMER_MILLIS_PER_SECOND;
                     label = String.format(CHEST_TIMER_LABEL_FORMAT, remainingSeconds / CHEST_TIMER_SECONDS_PER_MINUTE, remainingSeconds % CHEST_TIMER_SECONDS_MODULUS);
                     labelColor = remainingSeconds <= CHEST_TIMER_URGENT_SECONDS
                        ? ColorUtils.argb(255, 215, 90, 255)
                        : ColorUtils.argb(255, 255, 255, 255);
                  }

                  float labelWidth = font.stringWidth(label);
                  float padding = CHEST_TIMER_PANEL_PADDING;
                  float panelWidth = labelWidth + padding * 2.0F;
                  float panelHeight = fontHeight + padding;
                  float panelX = screenX - panelWidth / 2.0F;
                  float panelY = screenY - panelHeight;
                  sg.ShaderGuiDrawing.Rounded.draw(
                     panelX,
                     Math.round(panelY),
                     panelWidth,
                     panelHeight,
                     CHEST_TIMER_PANEL_RADIUS,
                     ColorUtils.argb(18, 18, 18, 175)
                  );
                  font.drawString(
                     label,
                     panelX + padding,
                     panelY + (panelHeight - fontHeight) / 2.0F,
                     labelColor
                  );
               }
            }
         }
      }
   }

   private void lookTowardChest(BlockPos chestPosition, boolean unusedFlag) {
      this.tickChestStandingPointApproach(chestPosition, Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition))), CHEST_LOOK_CONTEXT_LABEL);
   }

   private BlockPos getAimedLootContainer() {
      if (mc.player != null && mc.level != null) {
         BlockHitResult rayHit = this.raycastSessionBlocks(mc.player.blockInteractionRange());
         if (rayHit == null) {
            return null;
         } else {
            Block block = mc.level.getBlockState(rayHit.getBlockPos()).getBlock();
            if (block instanceof ChestBlock) {
               return rayHit.getBlockPos();
            } else {
               return this.isCopperMode() && block instanceof BarrelBlock ? rayHit.getBlockPos() : null;
            }
         }
      } else {
         return null;
      }
   }

   private boolean isExpectedFarmSpot() {
      if (this.isLootServerSelected(WARDEN_SPOT_CHECK_MODE_VALUE)) {
         AutoLooter.SpotScan spotScan = this.scanWardenFarmSpot(2);
         boolean wardenSpot = this.isWardenFarmSpot(spotScan);
         this.state.farmScanChunksIncomplete = spotScan.chunksSeen() < spotScan.chunksTotal();
         this.traceChangedMessage(WARDEN_SPOT_CHECK_TRACE_KEY, "варден: " + spotScan.describe(mc.player.blockPosition().getY()) + " → " + (wardenSpot ? VALID_WARDEN_SPOT_LABEL : INVALID_WARDEN_SPOT_LABEL));
         return wardenSpot;
      }

      if (!this.isCopperMode()) {
         this.traceChangedMessage(UNSUPPORTED_SPOT_CHECK_TRACE_KEY, "режим " + this.getResolvedMode() + ": проверки места ещё нет — считаю, что стою где надо");
         return true;
      }

      int spawnerCount = 0;
      int vaultCount = 0;
      int chunkX = mc.player.chunkPosition().x;
      int chunkZ = mc.player.chunkPosition().z;
      int playerY = mc.player.blockPosition().getY();

      for (int offsetChunkX = -2; offsetChunkX <= 2; offsetChunkX++) {
         for (int offsetChunkZ = -2; offsetChunkZ <= 2; offsetChunkZ++) {
            LevelChunk chunk = mc.level
               .getChunkSource()
               .getChunk(chunkX + offsetChunkX, chunkZ + offsetChunkZ, false);
            if (chunk != null) {
               for (Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                  if (Math.abs(entry.getKey().getY() - playerY) <= 10) {
                     BlockEntityType<?> entityType = entry.getValue().getType();
                     if (entityType == BlockEntityType.TRIAL_SPAWNER) {
                        spawnerCount++;
                     } else if (entityType == BlockEntityType.VAULT) {
                        vaultCount++;
                     }
                  }
               }
            }
         }
      }

      int[] copperCounts = this.countNearbyCopperBlocks();
      boolean copperSpot = spawnerCount >= 1
         && vaultCount >= 1
         && copperCounts[0] >= 1
         && copperCounts[1] >= 1;
      this.traceChangedMessage(
         COPPER_SPOT_CHECK_TRACE_KEY,
         "медь: спаунеров="
            + spawnerCount
            + " хранилищ="
            + vaultCount
            + " меди="
            + copperCounts[0]
            + " окисленной="
            + copperCounts[1]
            + " → "
            + (copperSpot ? VALID_COPPER_SPOT_LABEL : INVALID_COPPER_SPOT_LABEL)
      );
      return copperSpot;
   }

   private void setLooterRotationOwnership(boolean owned) {
      if (this.state.ownsBaritoneRotation != owned) {
         this.state.ownsBaritoneRotation = owned;
         if (owned && mc.player != null) {
            this.state.targetRotationState.invalidate();
            this.traceLooterMessage("наводка: старт с yaw=" + (int)mc.player.getYRot() + "° pitch=" + (int)mc.player.getXRot() + "°");
         }

         IBaritone baritone = this.getSessionBaritone();
         if (baritone != null) {
            try {
               if (baritone.getLookBehavior() instanceof LookBehavior lookBehavior) {
                  lookBehavior.britvaTakeRotation(owned);
               }
            } catch (Throwable rotationOwnershipFailure) {
            }
         }
      }
   }

   private boolean consumeRetainedStackMatch(ItemStack stack, boolean[] matchedRetainedItems) {
      for (int retainedIndex = 0; retainedIndex < this.state.retainedInventoryStacks.size(); retainedIndex++) {
         if (!matchedRetainedItems[retainedIndex]
            && ItemStack.isSameItemSameComponents(this.state.retainedInventoryStacks.get(retainedIndex), stack)) {
            matchedRetainedItems[retainedIndex] = true;
            return true;
         }
      }

      return false;
   }

   private boolean hasInvisibilityOrGlowingEffect() {
      return mc.player.hasEffect(MobEffects.INVISIBILITY) || mc.player.hasEffect(MobEffects.GLOWING);
   }

   private boolean hasClearBlockLineOfSight(BlockPos position) {
      if (mc.level != null && mc.player != null) {
         Vec3 eyePosition = mc.player.getEyePosition(1.0F);
         Vec3 targetCenter = Vec3.atCenterOf(position);
         BlockHitResult rayHit = mc.level
            .clip(new ClipContext(eyePosition, targetCenter, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
         return rayHit.getType() != HitResult.Type.BLOCK || rayHit.getBlockPos().equals(position);
      } else {
         return false;
      }
   }

   private boolean handleNearbyWardenEvasion(BlockPos targetPosition) {
      Entity nearestWarden = null;
      double bestDistanceSquared = WARDEN_EVASION_SCAN_DISTANCE_SQUARED;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden) {
            double distanceSquared = mc.player.distanceToSqr(entity);
            if (distanceSquared <= bestDistanceSquared) {
               bestDistanceSquared = distanceSquared;
               nearestWarden = entity;
            }
         }
      }

      if (nearestWarden == null) {
         this.state.lastTraceMessages.remove(WARDEN_EVASION_CLEAR_TRACE_KEY);
         return false;
      }

      this.traceChangedMessage(WARDEN_EVASION_TRACE_KEY, "варден в " + (int)Math.sqrt(bestDistanceSquared) + " бл — " + (targetPosition == null ? DRINK_WARDEN_EVASION_LABEL : TARGET_WARDEN_EVASION_LABEL));
      if (this.state.wardenEscapePosition != null) {
         double escapeDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.wardenEscapePosition)));
         boolean fastEscape = this.isMovementStalled() && !this.state.waitingForAimStop;
         boolean escapeTargetExpired = escapeDistance <= WARDEN_ESCAPE_ARRIVAL_DISTANCE
            || fastEscape && monotonicTimeMillis() - this.state.wardenEscapeStartedAtMillis > FAST_WARDEN_ESCAPE_RETRY_MILLIS
            || monotonicTimeMillis() - this.state.wardenEscapeStartedAtMillis > WARDEN_ESCAPE_RETRY_MILLIS;
         if (!escapeTargetExpired) {
            return true;
         }

         this.state.wardenEscapePosition = null;
      }

      if (this.state.targetCheckTimer.hasElapsed(WARDEN_ESCAPE_POINT_INTERVAL_MILLIS, true)) {
         Vec3 playerPosition = mc.player.position();
         Vec3 escapeVector;
         if (targetPosition == null) {
            escapeVector = playerPosition.add(
               playerPosition.subtract(nearestWarden.position()).normalize().scale(WARDEN_ESCAPE_DIRECT_DISTANCE)
            );
         } else {
            Vec3 targetDirection = Vec3.atCenterOf(targetPosition).subtract(playerPosition);
            targetDirection = targetDirection.horizontalDistanceSqr() < WARDEN_ESCAPE_MIN_TARGET_DIRECTION_SQUARED
               ? Vec3.ZERO
               : new Vec3(targetDirection.x, 0.0, targetDirection.z).normalize().scale(WARDEN_ESCAPE_FORWARD_DISTANCE);
            Vec3 lateralDirection = new Vec3(-targetDirection.z, 0.0, targetDirection.x);
            if (lateralDirection.lengthSqr() < WARDEN_ESCAPE_MIN_LATERAL_DIRECTION_SQUARED) {
               lateralDirection = new Vec3(1.0, 0.0, 0.0);
            } else {
               lateralDirection = lateralDirection.normalize();
            }

            Vec3 awayFromWarden = playerPosition.subtract(nearestWarden.position());
            if (lateralDirection.x * awayFromWarden.x + lateralDirection.z * awayFromWarden.z < 0.0) {
               lateralDirection = lateralDirection.scale(WARDEN_ESCAPE_REVERSE_LATERAL_FACTOR);
            }

            escapeVector = null;
            double minWardenDistanceSquared = WARDEN_ESCAPE_REQUIRED_DISTANCE_SQUARED;

            for (double lateralDistance : new double[]{WARDEN_ESCAPE_FIRST_LATERAL_DISTANCE, WARDEN_ESCAPE_SECOND_LATERAL_DISTANCE, WARDEN_ESCAPE_THIRD_LATERAL_DISTANCE}) {
               Vec3 candidateEscape = playerPosition.add(targetDirection)
                  .add(lateralDirection.scale(lateralDistance));
               if (candidateEscape.distanceToSqr(nearestWarden.position()) >= minWardenDistanceSquared) {
                  escapeVector = candidateEscape;
                  break;
               }
            }

            if (escapeVector == null) {
               escapeVector = playerPosition.add(awayFromWarden.normalize().scale(WARDEN_ESCAPE_FALLBACK_DISTANCE));
            }
         }

         BlockPos escapePosition = this.findNearbyWalkableGroundPosition(escapeVector);
         this.state.wardenEscapePosition = this.requestBaritoneNearPath(escapePosition, 2) ? escapePosition : null;
         this.state.wardenEscapeStartedAtMillis = monotonicTimeMillis();
      }

      return true;
   }

   private void finishRestockAfterFailure() {
      this.traceInteractionDiagnostics(RESTOCK_EXHAUSTED_CAUSE);
      this.state.speedRestockExhausted = true;
      this.state.invisibilityRestockExhausted = true;
      this.state.foodRestockExhausted = true;
      this.finishSupplyRestock();
   }

   private boolean freeFullHotbarIntoInventory() {
      Inventory inventory = mc.player.getInventory();

      for (int emptyHotbarSlot = 0; emptyHotbarSlot < 9; emptyHotbarSlot++) {
         if (inventory.getItem(emptyHotbarSlot).isEmpty()) {
            return false;
         }
      }

      boolean hasEmptyInventorySlot = false;

      for (int emptyInventoryCheckSlot = 9; emptyInventoryCheckSlot < 36; emptyInventoryCheckSlot++) {
         if (inventory.getItem(emptyInventoryCheckSlot).isEmpty()) {
            hasEmptyInventorySlot = true;
            break;
         }
      }

      if (!hasEmptyInventorySlot) {
         return false;
      }

      if (this.isInventoryInteractionBlocked()) {
         return false;
      }

      if (!this.ensureMovementStoppedForAim()) {
         this.state.hotbarClearReadySinceMillis = 0L;
         return true;
      }

      long nowMillis = monotonicTimeMillis();
      if (this.state.hotbarClearReadySinceMillis == 0L) {
         this.state.hotbarClearReadySinceMillis = nowMillis;
         return true;
      }

      if (nowMillis - this.state.hotbarClearReadySinceMillis < HOTBAR_CLEAR_SETTLE_MILLIS) {
         return true;
      }

      this.state.hotbarClearReadySinceMillis = 0L;
      int movedStacks = 0;

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         ItemStack stack = inventory.getItem(hotbarSlot);
         if (!stack.isEmpty() && !this.isNamedFarmBrush(stack)) {
            int emptyInventorySlot = -1;

            for (int inventorySearchSlot = 9; inventorySearchSlot < 36; inventorySearchSlot++) {
               if (inventory.getItem(inventorySearchSlot).isEmpty()) {
                  emptyInventorySlot = inventorySearchSlot;
                  break;
               }
            }

            if (emptyInventorySlot < 0) {
               break;
            }

            mc.gameMode
               .handleInventoryMouseClick(
                  mc.player.inventoryMenu.containerId, emptyInventorySlot, hotbarSlot, ClickType.SWAP, mc.player
               );
            movedStacks++;
         }
      }

      if (movedStacks > 0) {
         this.markHandInventoryChanged();
         this.traceLooterMessage("хотбар был забит — перекинул в рюкзак " + movedStacks + " стопок");
         return true;
      } else {
         return false;
      }
   }

   private boolean hasCarriedValuableLoot() {
      Inventory inventory = mc.player.getInventory();
      boolean[] retainedItemRules = new boolean[this.state.retainedInventoryStacks.size()];

      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         ItemStack stack = inventory.getItem(slotIndex);
         if (!stack.isEmpty()
            && this.isLootStackSelected(stack)
            && !this.isRequiredSupplyStack(stack)
            && (!this.isEndMode() || !this.isNamedFarmBrush(stack))
            && !this.consumeRetainedStackMatch(stack, retainedItemRules)) {
            return true;
         }
      }

      return false;
   }

   private boolean hasEndPortalOrGatewayAbove() {
      BlockPos playerPosition = mc.player.blockPosition();

      for (int heightOffset = 1; heightOffset <= 32; heightOffset++) {
         for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               BlockState blockState = mc.level
                  .getBlockState(playerPosition.offset(offsetX, heightOffset, offsetZ));
               if (blockState.is(Blocks.END_PORTAL) || blockState.is(Blocks.END_GATEWAY)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private AutoLooter.SpotScan scanWardenFarmSpot(int chunkRadius) {
      String biomeId = INITIAL_SPOT_SCAN_BIOME_LABEL;

      try {
         biomeId = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(ResourceKey::location).map(Object::toString).orElse(UNKNOWN_SPOT_SCAN_BIOME_LABEL);
      } catch (Exception biomeScanFailure) {
      }

      boolean deepDarkBiome = biomeId.equals(WARDEN_FARM_BIOME_ID);
      int chunkX = mc.player.chunkPosition().x;
      int chunkZ = mc.player.chunkPosition().z;
      int playerY = mc.player.blockPosition().getY();
      int chunkDiameter = chunkRadius * 2 + 1;
      int chunksSeen = 0;
      int blockEntityCount = 0;
      int shriekerCount = 0;
      int nearHeightShriekerCount = 0;
      BlockPos nearestShriekerPosition = null;
      double nearestShriekerDistanceSquared = INITIAL_NEAREST_SHRIEKER_DISTANCE_SQUARED;

      for (int offsetChunkX = -chunkRadius; offsetChunkX <= chunkRadius; offsetChunkX++) {
         for (int offsetChunkZ = -chunkRadius;
            offsetChunkZ <= chunkRadius;
            offsetChunkZ++
         ) {
            LevelChunk chunk = mc.level
               .getChunkSource()
               .getChunk(chunkX + offsetChunkX, chunkZ + offsetChunkZ, false);
            if (chunk != null) {
               chunksSeen++;

               for (Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                  blockEntityCount++;
                  if (entry.getValue().getType() == BlockEntityType.SCULK_SHRIEKER) {
                     shriekerCount++;
                     if (Math.abs(entry.getKey().getY() - playerY) <= 10) {
                        nearHeightShriekerCount++;
                     }

                     double distanceSquared = entry.getKey().distSqr(mc.player.blockPosition());
                     if (distanceSquared < nearestShriekerDistanceSquared) {
                        nearestShriekerDistanceSquared = distanceSquared;
                        nearestShriekerPosition = entry.getKey().immutable();
                     }
                  }
               }
            }
         }
      }

      return new AutoLooter.SpotScan(
         biomeId,
         deepDarkBiome,
         chunksSeen,
         chunkDiameter * chunkDiameter,
         blockEntityCount,
         shriekerCount,
         nearHeightShriekerCount,
         nearestShriekerPosition
      );
   }

   public static void switchToCurrentSessionState() {
      if (Minecraft.getInstance().isSameThread()) {
         AutoLooter looter = INSTANCE.get();
         if (looter != null) {
            Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (sessionKey != activeSessionKey) {
               if (activeSessionKey != null) {
                  statesBySession.put(activeSessionKey, looter.state);
               }

               looter.state = statesBySession.computeIfAbsent(sessionKey, uncachedSessionKey -> new AutoLooter.State());
               activeSessionKey = sessionKey;
            }
         }
      }
   }

   private static Vec3 normalizeHorizontalOrFallback(Vec3 vector) {
      double horizontalLength = Math.sqrt(vector.x * vector.x + vector.z * vector.z);
      return horizontalLength < HORIZONTAL_NORMALIZE_MIN_LENGTH
         ? new Vec3(1.0, 0.0, 0.0)
         : new Vec3(vector.x / horizontalLength, 0.0, vector.z / horizontalLength);
   }

   int getTraceSpeedPotionCount() {
      return this.countInventoryMatchingItems(this::isSpeedTwoPotion);
   }

   private Vec3 findVisibleBlockAimPoint(BlockPos position) {
      Vec3 eyePosition = mc.player.getEyePosition();
      if (position.equals(this.state.cachedAimBlockPosition) && this.state.cachedAimPoint != null && this.state.cachedAimEyePosition != null && this.state.cachedAimEyePosition.distanceToSqr(eyePosition) < AIM_CACHE_EYE_DISTANCE_SQUARED) {
         return this.state.cachedAimPoint;
      }

      Vec3 aimPoint = null;
      BlockState blockState = mc.level.getBlockState(position);
      VoxelShape shape = blockState.getShape(mc.level, position);
      if (!shape.isEmpty()) {
         AABB bounds = shape.bounds().inflate(AIM_SHAPE_BOUNDS_INFLATION).move(position);
         double[] sampleFractions = new double[]{AIM_FACE_FIRST_FRACTION, AIM_FACE_SECOND_FRACTION, AIM_FACE_THIRD_FRACTION};
         List<Vec3> samplePoints = new ArrayList<>(54);

         for (double firstFraction : sampleFractions) {
            for (double secondFraction : sampleFractions) {
               double sampleX = bounds.minX
                  + (bounds.maxX - bounds.minX) * firstFraction;
               double sampleY = bounds.minY
                  + (bounds.maxY - bounds.minY) * secondFraction;
               double sampleZ = bounds.minZ
                  + (bounds.maxZ - bounds.minZ) * secondFraction;
               double reversedSampleZ = bounds.minZ
                  + (bounds.maxZ - bounds.minZ) * firstFraction;
               samplePoints.add(new Vec3(sampleX, sampleY, bounds.minZ));
               samplePoints.add(new Vec3(sampleX, sampleY, bounds.maxZ));
               samplePoints.add(new Vec3(bounds.minX, sampleY, reversedSampleZ));
               samplePoints.add(new Vec3(bounds.maxX, sampleY, reversedSampleZ));
               samplePoints.add(new Vec3(sampleX, bounds.minY, sampleZ));
               samplePoints.add(new Vec3(sampleX, bounds.maxY, sampleZ));
            }
         }

         samplePoints.sort(Comparator.comparingDouble(distanceCandidatePoint -> distanceCandidatePoint.distanceToSqr(eyePosition)));

         for (Vec3 candidatePoint : samplePoints) {
            Vec3 rayDirection = candidatePoint.subtract(eyePosition);
            double rayLength = rayDirection.length();
            if (!(rayLength < AIM_FACE_MIN_RAY_LENGTH)) {
               Vec3 extendedRayEnd = eyePosition.add(
                  rayDirection.scale((rayLength + AIM_FACE_RAY_EXTENSION) / rayLength)
               );
               BlockHitResult rayHit = mc.level
                  .clip(new ClipContext(eyePosition, extendedRayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
               if (rayHit.getType() == HitResult.Type.BLOCK && rayHit.getBlockPos().equals(position)) {
                  aimPoint = candidatePoint;
                  break;
               }
            }
         }
      }

      if (aimPoint == null) {
         aimPoint = Vec3.atCenterOf(position);
      }

      this.state.cachedAimBlockPosition = position.immutable();
      this.state.cachedAimPoint = aimPoint;
      this.state.cachedAimEyePosition = eyePosition;
      return aimPoint;
   }

   private boolean isMovementStalled() {
      return !mc.player.isUsingItem() && System.currentTimeMillis() - this.state.lastPeriodicPathCancelWallMillis >= STALLED_MOVEMENT_CANCEL_COOLDOWN_MILLIS
         ? AutoLooterPolicy.isPathIdle(MovementDirectionUtils.isMoving(), this.isBaritoneCompletelyIdle(), monotonicTimeMillis() - this.state.lastMovementAtMillis)
         : false;
   }

   private void scanChestTimerNameplates() {
      if (!this.isOnSaveAnarchy()) {
         if (this.state.chestTimerNameplateScanTimer.hasElapsed(TIMER_NAMEPLATE_SCAN_INTERVAL_MILLIS, true)) {
            long nowMillis = monotonicTimeMillis();
            double scanRadius = Math.max(TIMER_NAMEPLATE_SCAN_PRIMARY_RADIUS, TIMER_NAMEPLATE_SCAN_SECONDARY_RADIUS) + TIMER_NAMEPLATE_SCAN_RADIUS_PADDING;
            double scanDistanceSquared = scanRadius * scanRadius;
            java.util.Iterator<net.minecraft.world.entity.Entity> entities = mc.level.entitiesForRendering().iterator();

            while (true) {
               BlockPos chestPosition;
               long remainingSeconds;
               while (true) {
                  if (!entities.hasNext()) {
                     return;
                  }

                  Entity entity = (Entity)entities.next();
                  if (!(mc.player.distanceToSqr(entity) > scanDistanceSquared)) {
                     Component customName = entity.getCustomName();
                     if (customName != null) {
                        Matcher timerMatcher = CHEST_TIMER_PATTERN.matcher(ClientWorldUtils.stripFormatting(customName.getString()));
                        if (timerMatcher.find()) {
                           chestPosition = this.findLootContainerBelow(entity.blockPosition());
                           if (chestPosition != null) {
                              try {
                                 remainingSeconds = Long.parseLong(timerMatcher.group(1)) * TIMER_NAMEPLATE_SECONDS_PER_MINUTE
                                    + Long.parseLong(timerMatcher.group(2));
                                 break;
                              } catch (NumberFormatException timerParseFailure) {
                              }
                           }
                        }
                     }
                  }
               }

               AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(chestPosition);
               if (chestInfo == null) {
                  chestInfo = new AutoLooter.ChestInfo();
                  this.restoreChestHistory(chestPosition, chestInfo);
                  this.state.chestInfos.put(chestPosition, chestInfo);
                  this.state.lastChestDiscoveredAtMillis = nowMillis;
               }

               if (remainingSeconds != chestInfo.lastDisplayedRemainingSeconds || chestInfo.readyAtMillis <= 0L) {
                  if (chestInfo.readyAtMillis <= 0L) {
                     this.traceLooterMessage(
                        "узнал: сундук "
                           + formatBlockPosition(chestPosition)
                           + " — откроется через "
                           + String.format(TIMER_NAMEPLATE_TRACE_FORMAT, remainingSeconds / TIMER_NAMEPLATE_TRACE_SECONDS_PER_MINUTE, remainingSeconds % TIMER_NAMEPLATE_TRACE_SECONDS_MODULUS)
                     );
                  }

                  chestInfo.lastDisplayedRemainingSeconds = remainingSeconds;
                  chestInfo.readyAtMillis = nowMillis + remainingSeconds * TIMER_NAMEPLATE_MILLIS_PER_SECOND;
               }

               chestInfo.lastTimerSeenAtMillis = nowMillis;
               chestInfo.readyObservedAtMillis = 0L;
               chestInfo.expiredReadyAtMillis = 0L;
            }
         }
      }
   }

   public String getWorkflowStatus() {
      return switch (this.state.phase) {
         case FARM -> "иду на фарм " + this.getActiveFarmAnarchy();
         case CHECK -> CHECK_PHASE_STATUS;
         case CALM -> CALM_PHASE_STATUS;
         case SAVE -> "иду на сейв " + this.getSaveAnarchy();
         case RESTOCK -> RESTOCK_PHASE_STATUS;
         case BACK -> BACK_PHASE_STATUS;
         case DRINK -> DRINK_PHASE_STATUS;
         case TOUR -> "тур: " + this.state.chestInfos.size() + " сундуков";
         case RUSH -> RUSH_PHASE_STATUS;
         case LOOT -> LOOT_PHASE_STATUS;
         case FLEE -> FLEE_PHASE_STATUS;
         case DEPOSIT -> DEPOSIT_PHASE_STATUS;
         case END_JUMP -> END_JUMP_PHASE_STATUS;
         case END_RUN -> END_RUN_PHASE_STATUS;
         case END_DIVE -> END_DIVE_PHASE_STATUS;
         case END_POTS -> (this.isCopperMode() ? COPPER_POTS_STATUS_PREFIX : END_POTS_STATUS_PREFIX) + ": бью вазы (" + this.state.lootedPotCount + "/" + this.getLootedPotsPerSave() + ")";
         case HUB -> HUB_PHASE_STATUS;
      };
   }

   private long applyFailedChestPathCooldown(BlockPos position, AutoLooter.ChestInfo chestInfo) {
      if (chestInfo == null) {
         return 0L;
      }

      long cooldownMillis = AutoLooterPolicy.getRetryBackoff(chestInfo.retryBackoffLevel);
      chestInfo.retryBackoffLevel = AutoLooterPolicy.nextRetryBackoffIndex(chestInfo.retryBackoffLevel);
      chestInfo.retryNotBeforeMillis = Math.max(chestInfo.retryNotBeforeMillis, monotonicTimeMillis() + cooldownMillis);
      this.storeChestHistory(position, chestInfo);
      return cooldownMillis;
   }

   private boolean hasNamedFarmBrush() {
      return this.hasInventoryStackMatching(this::isNamedFarmBrush);
   }

   private boolean hasAnyGroundDropNear(BlockPos position, double radius) {
      if (position == null) {
         return false;
      }

      Vec3 center = Vec3.atCenterOf(position);

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof ItemEntity dropEntity
            && dropEntity.position().distanceToSqr(center) <= radius * radius) {
            return true;
         }
      }

      return false;
   }

   private boolean canSpendTimeOnChest(double requiredSeconds) {
      if (!this.state.carryingValuableLoot) {
         return true;
      } else {
         return this.isCombatFreeAndSettled() ? false : this.hasRemainingChestLootCapacity() && AutoLooterPolicy.hasCombatTimeReserve(ClientWorldUtils.getCombatRemainingSeconds(), requiredSeconds);
      }
   }

   @Override
   public void onOwnerGranted() {
      super.onOwnerGranted();
      switchToCurrentSessionState();
      if (this.getActiveFarmAnarchy() > 0 && this.getSaveAnarchy() > 0) {
         this.resetWorkflow();
         if (this.keepElytraSetting.getValue()) {
            this.getTraceRecorder().start();
         }

         this.switchFarmSlotForNextRun();
         this.traceLooterMessage("выдан аккаунту, иду на анку фарма " + this.getActiveFarmAnarchy());
      } else {
         ClientChat.send(INVALID_ANARCHY_CONFIGURATION_MESSAGE);
         this.revokeCurrentOwner();
      }
   }

   private boolean shouldReturnHomeToFarmSpot() {
      if (!this.isLootServerSelected(HOME_SPOT_CHECK_MODE_VALUE)) {
         return !this.isExpectedFarmSpot();
      } else if (this.isFarFromCurrentAnarchyFarmSpot()) {
         return true;
      } else if (this.isNearCurrentAnarchyFarmSpot()) {
         return false;
      } else {
         return this.isExpectedFarmSpot() ? false : AutoLooterPolicy.isModeSwitchGraceElapsed(this.state.farmScanChunksIncomplete, monotonicTimeMillis() - this.state.anarchyTransitionCompletedAtMillis);
      }
   }

   private boolean isJoinTargetWorldReady(int targetAnarchy) {
      long nowMillis = monotonicTimeMillis();
      boolean levelChanged = this.state.previousLevelReference == null || this.state.previousLevelReference.get() != mc.level;
      if (!levelChanged) {
         if (!this.state.phaseActionTimer.hasElapsed(UNCHANGED_WORLD_JOIN_RETRY_MILLIS, true)) {
            return false;
         }

         int currentAnarchy = this.getCurrentAnarchy();
         if (currentAnarchy == targetAnarchy) {
            return true;
         }

         this.traceLooterMessage(
            "мир не сменился за 20 с, табло: "
               + (currentAnarchy > 0 ? "анка " + currentAnarchy : HUB_SCOREBOARD_LABEL)
               + " вместо "
               + targetAnarchy
               + " — повторяю переход"
         );
         this.state.joinCommandSent = false;
         return false;
      } else {
         if (this.state.changedLevelSeenAtMillis == 0L) {
            this.state.changedLevelSeenAtMillis = nowMillis;
            this.state.joinThrottleFailures = 0;
            return false;
         }

         boolean confirmedReady = this.isTargetAnarchyReady(targetAnarchy);
         long maxWaitMillis = this.isPlayerChunkLoaded() ? LOADED_WORLD_MAX_READY_WAIT_MILLIS : UNLOADED_WORLD_MAX_READY_WAIT_MILLIS;
         if (!confirmedReady && nowMillis - this.state.changedLevelSeenAtMillis < maxWaitMillis) {
            return false;
         }

         if (!confirmedReady) {
            int observedAnarchy = this.getCurrentAnarchy();
            if (observedAnarchy > 0 && observedAnarchy != targetAnarchy) {
               this.traceLooterMessage("потолок ожидания вышел, но я на анке " + observedAnarchy + " вместо " + targetAnarchy + " — повторяю переход");
               this.state.joinCommandSent = false;
               this.state.phaseActionTimer.reset();
               return false;
            }
         }

         if (!WORLD_READY_TRACE_EXPECTED_VALUE.equals(this.state.lastTraceMessages.get(WORLD_READY_TRACE_EXPECTED_KEY))) {
            this.state.lastTraceMessages.put(WORLD_READY_TRACE_WRITE_KEY, WORLD_READY_TRACE_WRITE_VALUE);
            this.traceLooterMessage(
               "мир готов за "
                  + (nowMillis - this.state.joinCommandSentAtMillis)
                  + " мс ("
                  + (confirmedReady ? WORLD_READY_CONFIRMED_LABEL : WORLD_READY_TIMEOUT_LABEL)
                  + "): скорборд="
                  + this.getCurrentAnarchy()
                  + " предметов="
                  + sg.InventorySnapshotRecovery.occupiedSlots(mc.player)
                  + " чанк="
                  + this.formatYesNo(this.isPlayerChunkLoaded())
            );
         }

         return true;
      }
   }

   private boolean needsFoodOrHealing() {
      int foodLevel = mc.player.getFoodData().getFoodLevel();
      return foodLevel < 17 ? true : mc.player.getHealth() <= LOW_HEALTH_EATING_THRESHOLD && foodLevel < 20;
   }

   private void finishSupplyRestock() {
      boolean missingRequiredSupplies = this.state.needsSpeedRestock && !this.hasInventoryStackMatching(this::isSpeedTwoPotion)
         || this.state.needsInvisibilityRestock && !this.hasInventoryStackMatching(this::isInvisibilityPotion)
         || this.state.needsFoodRestock && !sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT);
      if (missingRequiredSupplies) {
         this.state.restockFailed = true;
         this.traceLooterMessage(RESTOCK_FAILED_MESSAGE);
      } else {
         this.state.restockShortageAttempts = 0;
         this.state.restockRetryAtMillis = 0L;
      }

      this.state.phase = AutoLooter.Phase.BACK;
      this.state.joinCommandSent = false;
      this.state.supplyContainerPosition = null;
      this.state.phaseActionTimer.reset();
      this.traceLooterMessage(RESTOCK_FINISHED_MESSAGE);
   }

   private void addBlockTargetCooldown(BlockPos position, long durationMillis) {
      if (position != null) {
         if (this.state.blockTargetCooldowns.size() >= 64) {
            this.pruneExpiryMap(this.state.blockTargetCooldowns);
         }

         this.state.blockTargetCooldowns.put(position.immutable(), monotonicTimeMillis() + durationMillis);
      }
   }

   private boolean isBrushableBlock(BlockPos position) {
      return mc.level.getBlockEntity(position) instanceof BrushableBlockEntity;
   }

   private boolean ensureGoldenCarrotHeld() {
      return this.ensureHeldStackMatches(stack -> stack.getItem() == Items.GOLDEN_CARROT);
   }

   private void freeMainHandIntoInventory() {
      Inventory inventory = mc.player.getInventory();
      if (!inventory.getItem(inventory.selected).isEmpty()) {
         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            if (inventory.getItem(hotbarSlot).isEmpty()) {
               inventory.selected = hotbarSlot;
               return;
            }
         }

         if (!this.isInventoryInteractionBlocked() && this.state.inventoryActionTimer.hasElapsed(FREE_HAND_SWAP_INTERVAL_MILLIS, true)) {
            if (this.ensureMovementStoppedForAim()) {
               for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
                  if (inventory.getItem(inventorySlot).isEmpty()) {
                     mc.gameMode
                        .handleInventoryMouseClick(
                           mc.player.inventoryMenu.containerId, inventorySlot, inventory.selected, ClickType.SWAP, mc.player
                        );
                     this.markHandInventoryChanged();
                     this.traceLooterMessage("освободил руку: стопка уехала в рюкзак, слот " + inventorySlot);
                     return;
                  }
               }
            }
         }
      }
   }

   private BlockPos findNearestUntimedChestAround(BlockPos center, double radius) {
      long nowMillis = monotonicTimeMillis();
      List<Vec3> wardenPositions = this.getWardenPositions();
      BlockPos bestPosition = null;
      double bestDistanceSquared = INITIAL_UNTIMED_AROUND_CHEST_DISTANCE_SQUARED;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         BlockPos position = entry.getKey();
         if (chestInfo.readyAtMillis <= 0L
            && !AutoLooterPolicy.isReadyObservationRecent(chestInfo.readyObservedAtMillis, nowMillis)
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.chestWanderBlacklist.containsKey(position)
            && !this.isChestCovered(position)) {
            double deltaX = position.getX() - center.getX();
            double deltaZ = position.getZ() - center.getZ();
            if (!(
               deltaX * deltaX + deltaZ * deltaZ
                  > radius * radius
            )) {
               double distanceSquared = this.horizontalDistanceSquaredToBlockCenter(position);
               if (!(distanceSquared <= UNTIMED_AROUND_CHEST_MIN_DISTANCE_SQUARED)
                  && (!this.state.carryingValuableLoot || !hasPlayerNearChest(wardenPositions, position))
                  && distanceSquared < bestDistanceSquared) {
                  bestDistanceSquared = distanceSquared;
                  bestPosition = position;
               }
            }
         }
      }

      return bestPosition;
   }

   private ItemEntity findNearestValuableDropNear(BlockPos position, double radius) {
      if (position == null) {
         return null;
      }

      Vec3 center = Vec3.atCenterOf(position);
      ItemEntity bestDrop = null;
      double bestDistanceSquared = INITIAL_VALUABLE_DROP_NEAR_DISTANCE_SQUARED;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof ItemEntity dropEntity) {
            double distanceSquared = dropEntity.position().distanceToSqr(center);
            if (!(distanceSquared > radius * radius)) {
               ItemStack stack = dropEntity.getItem();
               if (!stack.isEmpty()
                  && this.isLootStackSelected(stack)
                  && stack.getItem() != Items.GOLDEN_CARROT
                  && distanceSquared < bestDistanceSquared) {
                  bestDistanceSquared = distanceSquared;
                  bestDrop = dropEntity;
               }
            }
         }
      }

      return bestDrop;
   }

   private boolean handleDamageOrLowHealthRecovery() {
      long nowMillis = monotonicTimeMillis();
      float health = mc.player.getHealth();
      int playerIdentity = System.identityHashCode(mc.player);
      if (playerIdentity != this.state.trackedPlayerIdentity) {
         this.state.trackedPlayerIdentity = playerIdentity;
         this.state.previousPlayerHealth = health;
         this.state.healthBeforeDamage = health;
         this.state.lastDamageAtMillis = 0L;
      }

      if (health < this.state.previousPlayerHealth - DAMAGE_HEALTH_DECREASE_EPSILON && (mc.player.hurtTime > 0 || mc.player.invulnerableTime > 0)) {
         if (nowMillis - this.state.lastDamageAtMillis > DAMAGE_SEQUENCE_RESET_MILLIS) {
            this.state.healthBeforeDamage = this.state.previousPlayerHealth;
         }

         this.state.lastDamageAtMillis = nowMillis;
      }

      this.state.previousPlayerHealth = health;
      if (this.isOnSaveAnarchy() || BossHealthOverlay.isHub) {
         this.state.healthRecoveryUntilMillis = 0L;
         return false;
      }

      if (!this.state.carryingValuableLoot) {
         if (this.state.healthRecoveryUntilMillis != 0L) {
            this.traceLooterMessage(NO_LOOT_RECOVERY_CANCELLED_MESSAGE);
         }

         this.state.healthRecoveryUntilMillis = 0L;
         return false;
      } else {
         if (AutoLooterPolicy.isLowOrRecentlyDropped(health, this.state.healthBeforeDamage, mc.player.getMaxHealth(), nowMillis - this.state.lastDamageAtMillis)) {
            if (nowMillis >= this.state.healthRecoveryUntilMillis) {
               this.traceLooterMessage(
                  this.wasDamagedRecently()
                     ? "бьют: хп " + (int)health + " (было " + (int)this.state.healthBeforeDamage + ") — бросаю дела и отхожу"
                     : "мало хп (" + (int)health + "), ударов не было — не работаю, лечусь; с анки из-за этого не ухожу"
               );
            }

            this.state.healthRecoveryUntilMillis = nowMillis + HEALTH_RECOVERY_HOLD_MILLIS;
         }

         if (nowMillis >= this.state.healthRecoveryUntilMillis) {
            return false;
         }

         if (health >= HEALTH_RECOVERY_RESUME_THRESHOLD && nowMillis - this.state.lastDamageAtMillis > HEALTH_RECOVERY_DAMAGE_COOLDOWN_MILLIS) {
            this.state.healthRecoveryUntilMillis = 0L;
            this.state.healthBeforeDamage = health;
            this.traceLooterMessage("отпустило: хп " + (int)health + " — возвращаюсь к делу");
            return false;
         }

         this.releaseChestAim();
         this.state.waitingAtChest = false;
         if (this.needsFoodOrHealing() && sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT) && this.ensureGoldenCarrotHeld()) {
            this.useHeldItemSafely();
         }

         this.tickThreatEscapeMovement();
         return true;
      }
   }

   private void tickHubWait() {
      long nowMillis = monotonicTimeMillis();
      if (nowMillis >= this.state.hubReturnAtMillis) {
         this.state.phase = AutoLooter.Phase.FARM;
         this.state.joinCommandSent = false;
         this.state.phaseActionTimer.reset();
         this.state.lastTraceMessages.remove(HUB_RETURN_CLEAR_TRACE_KEY);
         this.traceLooterMessage(
            "из хаба назад на анку "
               + this.getActiveFarmAnarchy()
               + ": сундук "
               + formatBlockPosition(this.state.hubWaitChestPosition)
               + " откроется через "
               + Math.max(0L, (this.state.hubWaitChestReadyAtMillis - nowMillis) / HUB_CHEST_MILLIS_PER_SECOND)
               + " сек"
         );
      } else if (BossHealthOverlay.isHub) {
         this.traceChangedMessage(HUB_WAIT_TRACE_KEY, "в хабе — жду сундук " + formatBlockPosition(this.state.hubWaitChestPosition) + ", выйду за " + (this.state.hubWaitChestReadyAtMillis - this.state.hubReturnAtMillis) / HUB_WAIT_LEAD_TRACE_MILLIS_PER_SECOND + " сек до его открытия");
      } else {
         boolean cannotEnterHub = !this.isCombatFreeAndSettled() || this.hasAngryWardenWithin(HUB_ANGRY_WARDEN_RADIUS) || this.state.hubCommandAttempts > 0 && this.hasWardenWithin(HUB_POST_ATTEMPT_THREAT_RADIUS);
         if (cannotEnterHub) {
            this.traceLooterMessage("в хаб не успел: " + (!this.isCombatFreeAndSettled() ? HUB_COMBAT_BLOCKED_LABEL : HUB_WARDEN_BLOCKED_LABEL) + " — остаюсь в городе");
            this.state.hubReturnAtMillis = 0L;
            this.state.phase = AutoLooter.Phase.TOUR;
         } else if (this.state.phaseActionTimer.hasElapsed(HUB_COMMAND_INTERVAL_MILLIS, true)) {
            if (++this.state.hubCommandAttempts > 5) {
               this.traceLooterMessage(HUB_COMMAND_RETRIES_EXHAUSTED_MESSAGE);
               this.state.hubReturnAtMillis = 0L;
               this.state.phase = AutoLooter.Phase.TOUR;
            } else {
               this.sendTrackedCommand(HUB_COMMAND_CAUSE);
            }
         }
      }
   }

   private boolean hasNoRequiredSuppliesInMenu(ChestMenu supplyMenu) {
      int containerSlotCount = supplyMenu.getContainer().getContainerSize();

      for (int slotIndex = 0; slotIndex < containerSlotCount; slotIndex++) {
         ItemStack stack = supplyMenu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()
            && (this.isSpeedTwoPotion(stack) || this.isInvisibilityPotion(stack) || stack.getItem() == Items.GOLDEN_CARROT)) {
            return false;
         }
      }

      return true;
   }

   private boolean isJoinCommandCooldownElapsed() {
      long nowMillis = monotonicTimeMillis();
      return nowMillis >= this.state.joinRetryNotBeforeMillis && nowMillis - this.state.joinCommandSentAtMillis >= MIN_JOIN_COMMAND_INTERVAL_MILLIS;
   }

   private void parseSessionChatLine(String chatLine) {
      if (!chatLine.isEmpty()) {
         boolean ownsModule = BotSessionManager.getInstance().isModuleActiveForCurrentSession(this);
         if (ownsModule && AutoLooterPolicy.isCheckMessage(chatLine)) {
            this.getTraceRecorder().recordChat(chatLine, true);
            this.showPersistentFailureNotification(CHAT_FARM_FAILURE_TITLE, CHAT_FARM_FAILURE_DESCRIPTION);
            this.disableCurrentOwnerWithReason(CHAT_FARM_FAILURE_CAUSE);
         } else if (ownsModule && AutoLooterPolicy.isBanMessage(chatLine)) {
            this.getTraceRecorder().recordChat(chatLine, true);
            this.showPersistentFailureNotification(CHAT_STORAGE_FAILURE_TITLE, CHAT_STORAGE_FAILURE_DESCRIPTION);
            this.disableCurrentOwnerWithReason(CHAT_STORAGE_FAILURE_CAUSE);
         } else if (chatLine.contains(CHAT_SERVER_THROTTLE_FRAGMENT)) {
            this.state.joinThrottleFailures = Math.min(20, this.state.joinThrottleFailures + 1);
            long backoffMillis = Math.min(MAX_SERVER_THROTTLE_BACKOFF_MILLIS, BASE_SERVER_THROTTLE_BACKOFF_MILLIS * (1L << this.state.joinThrottleFailures - 1));
            this.state.joinRetryNotBeforeMillis = monotonicTimeMillis() + backoffMillis;
            this.state.joinCommandSent = false;
            this.traceLooterMessage("сервер просит помедленнее (" + this.state.joinThrottleFailures + " подряд) — повторю переход через " + backoffMillis + " мс");
         } else {
            String strippedLine = chatLine.strip();
            if (strippedLine.startsWith(CHAT_DEATH_LINE_PREFIX)
               && (
                  strippedLine.contains(CHAT_SELF_DEATH_FRAGMENT)
                     || strippedLine.contains(CHAT_NAMED_DEATH_FRAGMENT)
                        && mc.player != null
                        && strippedLine.contains(mc.player.getGameProfile().getName())
               )) {
               this.state.deathDetected = true;
               String killerName = AutoLooterPolicy.extractKillerName(chatLine);
               if (killerName != null && !BotSessionManager.getInstance().isActiveAccountName(killerName)) {
                  this.state.avoidedKillerExpiryTimes.put(killerName, monotonicTimeMillis() + KILLER_AVOIDANCE_DURATION_MILLIS);
                  this.traceLooterMessage("убил игрок " + killerName + " — запомнил: обхожу его с 24 бл");
               }
            }
         }
      }
   }

   private boolean handleTrashBeforeJoiningSave(int targetAnarchy) {
      if (targetAnarchy == this.getSaveAnarchy() && !BossHealthOverlay.isHub && this.getCurrentAnarchy() == this.getActiveFarmAnarchy() && this.hasDiscardableInventoryStacks()) {
         long nowMillis = monotonicTimeMillis();
         if (this.state.trashBeforeSaveDiscardedAtMillis == 0L) {
            if (!AutoLooterPolicy.hasSafeReturnWindow(this.nearestForeignPlayerDistance(), nowMillis - this.state.lastDamageAtMillis, this.hasAngryWardenWithin(TRASH_BEFORE_SAVE_ANGRY_WARDEN_RADIUS))) {
               if (this.state.trashBeforeSaveStartedAtMillis != 0L) {
                  this.traceLooterMessage(TRASH_BEFORE_SAVE_ABORTED_MESSAGE);
               }

               this.state.trashBeforeSaveStartedAtMillis = 0L;
               return false;
            } else {
               if (this.state.trashBeforeSaveStartedAtMillis == 0L) {
                  this.state.trashBeforeSaveStartedAtMillis = nowMillis;
                  this.cancelAllPathing();
                  this.releaseChestAim();
                  this.traceLooterMessage(TRASH_BEFORE_SAVE_STARTED_MESSAGE);
                  return true;
               }

               if (MovementDirectionUtils.isMoving()) {
                  this.state.trashBeforeSaveStationarySinceMillis = 0L;
                  if (nowMillis - this.state.trashBeforeSaveStartedAtMillis > TRASH_BEFORE_SAVE_STOP_TIMEOUT_MILLIS) {
                     this.traceLooterMessage(TRASH_BEFORE_SAVE_MOVING_MESSAGE);
                     this.state.trashBeforeSaveStartedAtMillis = 0L;
                     return false;
                  } else {
                     this.cancelAllPathing();
                     return true;
                  }
               } else {
                  if (this.state.trashBeforeSaveStationarySinceMillis == 0L) {
                     this.state.trashBeforeSaveStationarySinceMillis = nowMillis;
                  }

                  if (nowMillis - this.state.trashBeforeSaveStationarySinceMillis < TRASH_BEFORE_SAVE_STATIONARY_MILLIS) {
                     return true;
                  }

                  int discardedStacks = this.discardUnselectedInventoryStacks();
                  this.state.trashBeforeSaveDiscardedAtMillis = nowMillis;
                  this.traceLooterMessage("мусор выброшен (" + discardedStacks + " стопок) — ухожу на сейв");
                  return true;
               }
            }
         } else {
            if (nowMillis - this.state.trashBeforeSaveDiscardedAtMillis < randomTriangularMillis(TRASH_BEFORE_SAVE_POST_DROP_MIN_MILLIS, TRASH_BEFORE_SAVE_POST_DROP_MAX_MILLIS)) {
               return true;
            }

            this.state.trashBeforeSaveStartedAtMillis = 0L;
            this.state.trashBeforeSaveDiscardedAtMillis = 0L;
            return false;
         }
      } else {
         this.state.trashBeforeSaveStartedAtMillis = 0L;
         this.state.trashBeforeSaveDiscardedAtMillis = 0L;
         return false;
      }
   }

   private boolean isBaritoneCompletelyIdle() {
      try {
         IBaritone baritone = this.getSessionBaritone();
         if (baritone == null) {
            return false;
         }

         IPathingBehavior pathingBehavior = baritone.getPathingBehavior();
         return !pathingBehavior.isPathing()
            && !pathingBehavior.hasPath()
            && pathingBehavior.getGoal() == null
            && pathingBehavior.getInProgress().isEmpty();
      } catch (Throwable pathStateFailure) {
         return false;
      }
   }

   private boolean hasBlockCollision(BlockPos position) {
      return !mc.level.getBlockState(position).getCollisionShape(mc.level, position).isEmpty();
   }

   private boolean isEndDiveForwardBlocked(Vec3 targetPosition) {
      double deltaX = targetPosition.x - mc.player.getX();
      double deltaZ = targetPosition.z - mc.player.getZ();
      if (deltaX * deltaX + deltaZ * deltaZ < END_DIVE_MIN_FORWARD_TARGET_DISTANCE_SQUARED) {
         return false;
      }

      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      double unusedProbeDistance = END_DIVE_UNUSED_PROBE_DISTANCE;
      BlockPos probePosition = BlockPos.containing(
         mc.player.getX() + deltaX / horizontalDistance * END_DIVE_FORWARD_PROBE_X_DISTANCE,
         mc.player.getY() + END_DIVE_FORWARD_PROBE_HEIGHT,
         mc.player.getZ() + deltaZ / horizontalDistance * END_DIVE_FORWARD_PROBE_Z_DISTANCE
      );
      if (!this.hasBlockCollision(probePosition)) {
         return false;
      }

      if (!this.hasBlockCollision(probePosition.above()) && !this.hasBlockCollision(probePosition.above(2))) {
         if (mc.player.onGround() && !this.state.jumpPulse) {
            this.state.jumpPulse = true;
            this.setBaritoneInputForced(Input.JUMP, true);
            this.traceChangedMessage(END_DIVE_JUMP_OBSTACLE_TRACE_KEY, END_DIVE_JUMP_OBSTACLE_MESSAGE);
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean tryHandleWardenEscape() {
      if (this.isOnSaveAnarchy()) {
         return false;
      }

      if (mc.player.containerMenu instanceof ChestMenu) {
         return false;
      }

      if (!this.isCarriedLootThreatenedByWarden()) {
         if (this.state.phase == AutoLooter.Phase.RUSH && this.shouldIgnoreThreatAvoidanceForLoot()) {
            return false;
         }

         if (this.state.phase == AutoLooter.Phase.LOOT && this.state.currentLootChestPosition != null && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.currentLootChestPosition)) <= IMMEDIATE_LOOT_THREAT_IGNORE_DISTANCE_SQUARED) {
            return false;
         }
      }

      return this.handleWardenEscape();
   }

   private void updateCombatFreeSinceTime() {
      if (ClientWorldUtils.isInCombat()) {
         this.state.combatFreeSinceMillis = 0L;
      } else if (this.state.combatFreeSinceMillis == 0L) {
         this.state.combatFreeSinceMillis = monotonicTimeMillis();
      }
   }

   private void finishUnsuccessfulSaveTrip(String cause) {
      this.traceLooterMessage(
         cause
            + " (рейс закрыт: было "
            + this.state.lootedChestCount
            + "/"
            + this.getChestsPerSave()
            + ", координат в списке "
            + this.state.lootedChestPositions.size()
            + ")"
            + (this.state.carryingValuableLoot ? UNSAVED_VALUABLES_TRIP_SUFFIX : "")
      );
      this.state.lastUnsuccessfulSaveAtMillis = monotonicTimeMillis();
      this.state.saveRequested = false;
      this.state.lootedChestCount = 0;
      this.state.lootedChestPositions.clear();
      this.state.lootDepositChestPosition = null;
      this.state.depositOpenAttempts = 0;
      this.state.depositRayMissingSinceMillis = 0L;
      this.state.depositApproachRetries = 0;
      this.state.phase = AutoLooter.Phase.BACK;
      this.state.joinCommandSent = false;
      this.state.phaseActionTimer.reset();
   }

   private BlockPos findStalestChestTimerWithin(double radius) {
      long nowMillis = monotonicTimeMillis();
      List<Vec3> wardenPositions = this.getWardenPositions();
      BlockPos bestPosition = null;
      long oldestTimerMessageAtMillis = INITIAL_OLDEST_CHEST_TIMER_MESSAGE_MILLIS;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         BlockPos position = entry.getKey();
         if (chestInfo.readyAtMillis > 0L
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.chestWanderBlacklist.containsKey(position)
            && !this.isChestCovered(position)
            && !this.state.lootedChestPositions.contains(position)) {
            double distanceSquared = this.horizontalDistanceSquaredToBlockCenter(position);
            if (!(distanceSquared > radius * radius)
               && !(distanceSquared <= STALE_CHEST_TIMER_MIN_DISTANCE_SQUARED)
               && (chestInfo.lastTimerSeenAtMillis == 0L || nowMillis - chestInfo.lastTimerSeenAtMillis >= STALE_CHEST_TIMER_MESSAGE_MIN_AGE_MILLIS)
               && (!this.state.carryingValuableLoot || !hasPlayerNearChest(wardenPositions, position))
               && chestInfo.lastTimerSeenAtMillis < oldestTimerMessageAtMillis) {
               oldestTimerMessageAtMillis = chestInfo.lastTimerSeenAtMillis;
               bestPosition = position;
            }
         }
      }

      return bestPosition;
   }

   private void traceInteractionDiagnostics(String cause) {
      if (mc.player != null && mc.level != null) {
         try {
            BlockPos playerPosition = mc.player.blockPosition();
            this.traceLooterMessage(
               "РАЗБОР ["
                  + cause
                  + "] фаза="
                  + this.state.phase
                  + " поз="
                  + playerPosition.toShortString()
                  + " глаза="
                  + formatVector(mc.player.getEyePosition())
                  + " угол="
                  + (int)mc.player.getYRot()
                  + "/"
                  + (int)mc.player.getXRot()
                  + " движ="
                  + this.formatYesNo(MovementDirectionUtils.isMoving())
                  + " путь="
                  + this.formatYesNo(this.isBaritonePathing())
                  + " наводка="
                  + this.formatYesNo(this.hasActiveSmoothRotation())
                  + " окно="
                  + (mc.player.containerMenu == mc.player.inventoryMenu ? DIAGNOSTIC_INVENTORY_MENU_LABEL : DIAGNOSTIC_FOREIGN_MENU_LABEL)
                  + " рука="
                  + mc.player.getMainHandItem().getItem()
            );
            BlockHitResult rayHit = this.raycastSessionBlocks(mc.player.blockInteractionRange());
            this.traceLooterMessage(
               "РАЗБОР луч: "
                  + (
                     rayHit == null
                        ? DIAGNOSTIC_NO_RAY_LABEL
                        : rayHit.getBlockPos().toShortString()
                           + " = "
                           + mc.level.getBlockState(rayHit.getBlockPos()).getBlock()
                           + ", до него "
                           + String.format(Locale.ROOT, DIAGNOSTIC_RAY_DISTANCE_FORMAT, Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(rayHit.getBlockPos()))))
                           + " бл"
                  )
            );
            StringBuilder containerDescriptions = new StringBuilder();
            int containerCount = 0;

            for (BlockPos scanPosition : BlockPos.betweenClosed(
               playerPosition.offset(-6, -3, -6), playerPosition.offset(6, 3, 6)
            )) {
               Block block = mc.level.getBlockState(scanPosition).getBlock();
               boolean isContainer = block instanceof BarrelBlock
                  || block instanceof ChestBlock
                  || block instanceof EnderChestBlock
                  || block instanceof ShulkerBoxBlock;
               if (isContainer) {
                  if (++containerCount <= 12) {
                     containerDescriptions.append(scanPosition.toShortString())
                        .append('=')
                        .append(block)
                        .append(DIAGNOSTIC_CONTAINER_DISTANCE_LABEL)
                        .append(String.format(Locale.ROOT, DIAGNOSTIC_CONTAINER_DISTANCE_FORMAT, Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(scanPosition)))))
                        .append(DIAGNOSTIC_CONTAINER_SEPARATOR);
                  }
               }
            }

            this.traceLooterMessage(
               "РАЗБОР контейнеры в 6 блоках: "
                  + (containerCount == 0 ? DIAGNOSTIC_NO_NEARBY_CONTAINER_LABEL : containerDescriptions.toString().trim())
                  + " | выбранная бочка="
                  + (this.state.supplyContainerPosition == null ? DIAGNOSTIC_NO_SUPPLY_TARGET_LABEL : this.state.supplyContainerPosition.toShortString())
                  + " сундук сдачи="
                  + (this.state.lootDepositChestPosition == null ? DIAGNOSTIC_NO_DEPOSIT_TARGET_LABEL : this.state.lootDepositChestPosition.toShortString())
                  + " цель лута="
                  + (this.state.currentLootChestPosition == null ? DIAGNOSTIC_NO_LOOT_TARGET_LABEL : this.state.currentLootChestPosition.toShortString())
            );
            this.traceLooterMessage(
               "РАЗБОР вплотную: под="
                  + this.describeBlockClass(playerPosition.below())
                  + " ноги="
                  + this.describeBlockClass(playerPosition)
                  + " голова="
                  + this.describeBlockClass(playerPosition.above())
                  + " С="
                  + this.describeBlockClass(playerPosition.north())
                  + " Ю="
                  + this.describeBlockClass(playerPosition.south())
                  + " З="
                  + this.describeBlockClass(playerPosition.west())
                  + " В="
                  + this.describeBlockClass(playerPosition.east())
            );
         } catch (Throwable diagnosticFailure) {
            this.traceLooterMessage("РАЗБОР не собрался: " + diagnosticFailure);
         }
      }
   }

   private void tickThreatEscapeMovement() {
      long nowMillis = monotonicTimeMillis();
      this.cancelMismatchedActivePath();
      List<BlockPos> threatPositions = new ArrayList<>();
      double nearestThreatDistance = INITIAL_ESCAPE_THREAT_DISTANCE;
      BlockPos nearestThreatPosition = null;
      BlockPos nearestWardenPosition = null;
      double nearestWardenDistanceSquared = INITIAL_ESCAPE_WARDEN_DISTANCE_SQUARED;
      double wardenScanDistanceSquared = ESCAPE_WARDEN_SCAN_DISTANCE_SQUARED;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden warden) {
            double wardenDistanceSquared = mc.player.distanceToSqr(entity);
            if (!(wardenDistanceSquared > wardenScanDistanceSquared)
               && AutoLooterPolicy.isWardenWithinThreatRange(Math.sqrt(wardenDistanceSquared), warden.getClientAngerLevel())) {
               threatPositions.add(entity.blockPosition());
               if (wardenDistanceSquared < nearestThreatDistance * nearestThreatDistance) {
                  nearestThreatDistance = Math.sqrt(wardenDistanceSquared);
                  nearestThreatPosition = entity.blockPosition();
               }

               if (wardenDistanceSquared < nearestWardenDistanceSquared) {
                  nearestWardenDistanceSquared = wardenDistanceSquared;
                  nearestWardenPosition = entity.blockPosition();
               }
            }
         }
      }

      double playerScanDistanceSquared = ESCAPE_PLAYER_SCAN_DISTANCE_SQUARED;

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player && !this.isManagedBotPlayer(otherPlayer)) {
            double playerDistanceSquared = mc.player.distanceToSqr(otherPlayer);
            if (!(playerDistanceSquared > playerScanDistanceSquared)) {
               threatPositions.add(otherPlayer.blockPosition());
               if (playerDistanceSquared < nearestThreatDistance * nearestThreatDistance) {
                  nearestThreatDistance = Math.sqrt(playerDistanceSquared);
                  nearestThreatPosition = otherPlayer.blockPosition();
               }
            }
         }
      }

      if (nearestThreatPosition == null
         || nowMillis < this.state.threatFleeRepathNotBeforeMillis
         || !this.requestThreatRunAway(threatPositions, nearestThreatDistance, nearestThreatPosition, nearestWardenPosition, nowMillis)
         )
       {
         boolean arrived = this.state.threatEscapePosition != null && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.threatEscapePosition)) < ESCAPE_TARGET_ARRIVAL_DISTANCE_SQUARED;
         boolean timedOut = nowMillis - this.state.threatEscapeStartedAtMillis > ESCAPE_TARGET_TIMEOUT_MILLIS;
         boolean targetThreatened = this.state.threatEscapePosition != null && this.hasPlayerOrWardenNearPosition(this.state.threatEscapePosition, ESCAPE_TARGET_THREAT_RADIUS);
         boolean pathStopped = this.state.threatEscapePosition != null
            && AutoLooterPolicy.shouldRetryStalledPath(nowMillis - this.state.threatEscapeStartedAtMillis, !this.isBaritoneCompletelyIdle(), MovementDirectionUtils.isMoving());
         if (this.state.threatEscapePosition == null || arrived || timedOut || targetThreatened || pathStopped) {
            BlockPos nextEscapePosition = this.chooseThreatAvoidingWanderPosition();
            if (nextEscapePosition == null) {
               double fallbackAngle = random.nextDouble() * ESCAPE_FALLBACK_ANGLE_PI * ESCAPE_FALLBACK_ANGLE_FULL_TURN_FACTOR;
               nextEscapePosition = this.findNearbyWalkableGroundPosition(
                  mc.player.position().add(Math.cos(fallbackAngle) * ESCAPE_FALLBACK_X_RADIUS, 0.0, Math.sin(fallbackAngle) * ESCAPE_FALLBACK_Z_RADIUS)
               );
            }

            this.state.threatEscapePosition = nextEscapePosition;
            this.state.threatEscapeStartedAtMillis = nowMillis;
            if (nextEscapePosition != null && this.requestBaritoneNearPath(nextEscapePosition, 3)) {
               this.state.requestedPathGoal = new GoalNear(nextEscapePosition, 3);
               this.cancelMismatchedActivePath();
            }
         }
      }
   }

   private void releaseSessionClaim(BlockPos position) {
      AutoLooter.ClaimKey claimKey = this.createClaimKey(position);
      if (claimKey != null) {
         AutoLooter.Claim claim = sharedChestClaims.get(claimKey);
         if (claim != null && claim.owner() == BotSessionManager.getInstance().getCurrentOwnerKey()) {
            sharedChestClaims.remove(claimKey);
         }
      }
   }

   private boolean isOnSaveAnarchy() {
      int saveAnarchy = this.getSaveAnarchy();
      if (saveAnarchy <= 0) {
         return false;
      }

      int currentAnarchy = this.getCurrentAnarchy();
      return currentAnarchy > 0 && currentAnarchy == saveAnarchy;
   }

   private boolean requestBaritoneNearPath(BlockPos position, int radius) {
      if (this.hasActiveSmoothRotation()) {
         this.traceChangedMessage(PATH_REQUEST_ROTATION_BUSY_TRACE_KEY, PATH_REQUEST_ROTATION_BUSY_MESSAGE);
         return false;
      }

      this.state.lastTraceMessages.remove(PATH_REQUEST_CLEAR_ROTATION_TRACE_KEY);
      IBaritone baritone = this.getSessionBaritone();
      if (baritone == null) {
         this.traceChangedMessage(PATH_REQUEST_NO_BARITONE_TRACE_KEY, PATH_REQUEST_NO_BARITONE_MESSAGE);
         return false;
      }

      this.state.lastTraceMessages.remove(PATH_REQUEST_CLEAR_BARITONE_TRACE_KEY);
      this.configureLooterBaritoneSettings();

      try {
         baritone.getCustomGoalProcess().setGoalAndPath(new GoalNear(position, radius));
         return true;
      } catch (Throwable pathRequestFailure) {
         this.traceLooterMessage("не смог поставить путь: " + pathRequestFailure);
         return false;
      }
   }

   private void applyPathFailureCooldownToAdjacentChestHalf(BlockPos position) {
      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         BlockPos adjacentPosition = entry.getKey();
         if (!adjacentPosition.equals(position)
            && adjacentPosition.getY() == position.getY()
            && Math.abs(adjacentPosition.getX() - position.getX())
                  + Math.abs(adjacentPosition.getZ() - position.getZ())
               == 1) {
            long cooldownMillis = this.applyFailedChestPathCooldown(adjacentPosition, entry.getValue());
            this.traceLooterMessage(
               "вторая половина сундука " + formatBlockPosition(adjacentPosition) + " — туда же на " + cooldownMillis / ADJACENT_PATH_FAILURE_TRACE_MILLIS_PER_MINUTE + " мин"
            );
         }
      }
   }

   private boolean hasClearEyeRayToPosition(BlockPos position) {
      Vec3 eyePosition = mc.player.getEyePosition();
      Vec3 targetPosition = Vec3.atCenterOf(position).add(0.0, CLEAR_EYE_RAY_TARGET_HEIGHT, 0.0);
      BlockHitResult rayHit = mc.level
         .clip(new ClipContext(eyePosition, targetPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
      return rayHit.getType() == HitResult.Type.MISS;
   }

   private int parseAnarchyNumber(String text) {
      String digits = text == null ? "" : text.replaceAll(ANARCHY_TEXT_NON_DIGIT_PATTERN, "");
      if (digits.isEmpty()) {
         return -1;
      }

      try {
         return Integer.parseInt(digits);
      } catch (NumberFormatException anarchyParseFailure) {
         return -1;
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (this.showChestTimersSetting.getValue()) {
         this.renderProjectionMatrix.set(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix());
         Camera camera = event.getCamera();
         this.renderCameraPosition = camera != null ? camera.getPosition() : mc.gameRenderer.getMainCamera().getPosition();
         this.renderProjectionCaptured = true;
      }
   }

   private boolean isBlockTargetOnCooldown(BlockPos position) {
      Long expiresAtMillis = this.state.blockTargetCooldowns.get(position);
      if (expiresAtMillis == null) {
         return false;
      } else if (monotonicTimeMillis() >= expiresAtMillis) {
         this.state.blockTargetCooldowns.remove(position);
         return false;
      } else {
         return true;
      }
   }

   private boolean hasWardenWithin(double radius) {
      double radiusSquared = radius * radius;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden && mc.player.distanceToSqr(entity) <= radiusSquared) {
            return true;
         }
      }

      return false;
   }

   private boolean hasPlayerOrWardenNearPosition(BlockPos position, double radius) {
      Vec3 center = Vec3.atCenterOf(position);
      double radiusSquared = radius * radius;

      for (AbstractClientPlayer otherPlayer : mc.level.players()) {
         if (otherPlayer != mc.player
            && !this.isManagedBotPlayer(otherPlayer)
            && otherPlayer.position().distanceToSqr(center) < radiusSquared) {
            return true;
         }
      }

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden
            && entity.position().distanceToSqr(center) < radiusSquared) {
            return true;
         }
      }

      return false;
   }

   public boolean isCurrentlyAtWardenFarm() {
      return mc.player != null && mc.level != null ? this.isWardenFarmSpot(this.scanWardenFarmSpot(2)) : false;
   }

   private boolean isCopperMode() {
      return false;
   }

   private int getDesiredGoldenCarrotCount() {
      return !this.isEndMode() && !this.isCopperMode() ? 2 : 3;
   }

   private boolean shouldDelayEatingForChest() {
      return this.isRaceChestOpeningSoon() || this.findSoonestTimedChestWithin(GROUND_DROP_CHEST_CHECK_RADIUS, GROUND_DROP_CHEST_NEAR_RADIUS) != null;
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      switchToCurrentSessionState();
      if (this.getActiveFarmAnarchy() > 0 && this.getSaveAnarchy() > 0) {
         this.resetWorkflow();
         this.state.retainedInventoryStacks.clear();
         if (getCurrentBotAccountConfig() == null && mc.player != null) {
            Inventory inventory = mc.player.getInventory();

            for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
               if (!inventory.getItem(slotIndex).isEmpty()) {
                  this.state.retainedInventoryStacks.add(inventory.getItem(slotIndex).copy());
               }
            }
         }

         sg.BaritoneDefaults.restoreGlobal();
         this.configureLooterBaritoneSettings();
         this.switchFarmSlotForNextRun();
         if (this.keepElytraSetting.getValue()) {
            this.getTraceRecorder().start();
         }

         this.traceLooterMessage("включён, иду на анку фарма " + this.getActiveFarmAnarchy());
      } else {
         ClientChat.send(ENABLE_INVALID_ANARCHY_MESSAGE);
         this.revokeCurrentOwner();
         this.setEnabled(false);
      }
   }

   private boolean takeOneSupplyItemFromMenu(ChestMenu supplyMenu, Predicate<ItemStack> predicate, String supplyLabel) {
      int containerSlotCount = supplyMenu.getContainer().getContainerSize();
      int supplySlot = -1;

      for (int scanSlot = 0; scanSlot < containerSlotCount; scanSlot++) {
         if (predicate.test(supplyMenu.getSlot(scanSlot).getItem())) {
            supplySlot = scanSlot;
            break;
         }
      }

      if (supplySlot < 0) {
         this.traceLooterMessage("в бочке нет: " + supplyLabel + "; внутри: " + this.describeChestContents(supplyMenu));
         return false;
      }

      ItemStack supplyStack = supplyMenu.getSlot(supplySlot).getItem();
      int inventoryDestinationSlot = this.findMenuMergeOrEmptySlot(
         supplyMenu, supplyStack, containerSlotCount + 27, supplyMenu.slots.size()
      );
      if (inventoryDestinationSlot < 0) {
         inventoryDestinationSlot = this.findMenuMergeOrEmptySlot(supplyMenu, supplyStack, containerSlotCount, containerSlotCount + 27);
      }

      if (inventoryDestinationSlot < 0) {
         this.traceLooterMessage("в инвентаре совсем нет места под: " + supplyLabel);
         return false;
      }

      boolean singleItemStack = supplyMenu.getSlot(supplySlot).getItem().getCount() == 1;
      mc.gameMode.handleInventoryMouseClick(supplyMenu.containerId, supplySlot, 0, ClickType.PICKUP, mc.player);
      mc.gameMode
         .handleInventoryMouseClick(
            supplyMenu.containerId, inventoryDestinationSlot, singleItemStack ? 0 : 1, ClickType.PICKUP, mc.player
         );
      if (!singleItemStack) {
         mc.gameMode.handleInventoryMouseClick(supplyMenu.containerId, supplySlot, 0, ClickType.PICKUP, mc.player);
      }

      this.traceLooterMessage("взял из бочки: " + supplyLabel);
      return true;
   }

   private boolean isLootStackSelected(ItemStack stack) {
      if (!this.excludeTrashSetting.getValue()) {
         return true;
      }

      if (this.isRequiredSupplyStack(stack)) {
         return true;
      }

      Boolean selectionResult = sg.LootItemCatalog.isSelectedForLoot(stack, LootSelectionConfig.getLootConfig()::isEnabled);
      return selectionResult != null && selectionResult;
   }

   private boolean isInsideEndPortalOrGateway() {
      BlockPos playerPosition = mc.player.blockPosition();

      for (int heightOffset = 0; heightOffset <= 1; heightOffset++) {
         BlockState blockState = mc.level.getBlockState(playerPosition.above(heightOffset));
         if (blockState.is(Blocks.END_PORTAL) || blockState.is(Blocks.END_GATEWAY)) {
            return true;
         }
      }

      return false;
   }

   private boolean isContainerMenuWithinReachOf(BlockPos position) {
      return position == null ? false : mc.player.distanceToSqr(Vec3.atCenterOf(position)) <= CONTAINER_MENU_TARGET_REACH_DISTANCE_SQUARED;
   }

   private void setSneakInput(boolean sneaking) {
      this.setBaritoneInputForced(Input.SNEAK, sneaking);
      if (!BotSessionManager.getInstance().isContextSwapped() && mc.options != null) {
         mc.options.keyShift.setDown(sneaking);
      }
   }

   private boolean isCombatFreeAndSettled() {
      boolean inCombat = ClientWorldUtils.isInCombat();
      return AutoLooterPolicy.isPostCombatGraceElapsed(inCombat, !inCombat && this.state.combatFreeSinceMillis != 0L ? monotonicTimeMillis() - this.state.combatFreeSinceMillis : 0L);
   }

   private AutoLooterTraceRecorder getTraceRecorder() {
      if (this.state.autoLooterTraceRecorder == null) {
         this.state.autoLooterTraceRecorder = new AutoLooterTraceRecorder(this);
      }

      return this.state.autoLooterTraceRecorder;
   }

   private int getLootedPotsPerSave() {
      return Math.max(1, Math.min(3, Math.round(this.maxPotsSetting.getValue())));
   }

   private boolean hasReturnableExcessSupplies() {
      if (this.state.excessSupplyReturnFailures >= 3) {
         return false;
      } else if (sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) > this.getDesiredGoldenCarrotCount()) {
         return true;
      } else {
         return this.countInventoryMatchingItems(this::isSpeedTwoPotion) > 1 ? true : this.countInventoryMatchingItems(this::isInvisibilityPotion) > 1;
      }
   }

   private BlockPos findNearestUnconfirmedUntimedChestWithin(double radius) {
      long nowMillis = monotonicTimeMillis();
      List<Vec3> wardenPositions = this.getWardenPositions();
      BlockPos bestPosition = null;
      double bestDistanceSquared = INITIAL_UNCONFIRMED_CHEST_DISTANCE_SQUARED;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         BlockPos position = entry.getKey();
         if (chestInfo.readyAtMillis <= 0L
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.chestWanderBlacklist.containsKey(position)
            && !this.isClaimedByAnotherSession(position)
            && !this.isChestCovered(position)) {
            double distanceSquared = this.horizontalDistanceSquaredToBlockCenter(position);
            if (!(distanceSquared > radius * radius)
               && !this.isChestReadyAfterNearbyDwell(chestInfo, distanceSquared, nowMillis)
               && !AutoLooterPolicy.isReadyObservationRecent(chestInfo.readyObservedAtMillis, nowMillis)
               && (!this.state.carryingValuableLoot || !hasPlayerNearChest(wardenPositions, position))
               && distanceSquared < bestDistanceSquared) {
               bestDistanceSquared = distanceSquared;
               bestPosition = position;
            }
         }
      }

      return bestPosition;
   }

   private void tickChestTour() {
      if (this.prepareActiveLootTick()) {
         this.scanChestTimerNameplates();
         this.scanNearbyLootContainers();
         if (this.state.carryingValuableLoot && this.isCombatFreeAndSettled() && monotonicTimeMillis() - this.state.lastValuableLootAtMillis > TOUR_MIN_LOOT_AGE_BEFORE_SAVE_MILLIS && this.isLootSaveAttemptDue()) {
            this.state.saveRequested = true;
            this.traceLooterMessage("лут при себе, кт нет — иду сейвить (рейс " + this.state.lootedChestCount + "/" + this.getChestsPerSave() + ")");
            this.state.phase = AutoLooter.Phase.FLEE;
            this.state.wanderPathActive = false;
            this.state.phaseActionTimer.reset();
         } else {
            BlockPos readyChestPosition = this.findNearbyReadyChest();
            if (readyChestPosition != null && !this.canSpendTimeOnChest(this.estimateTravelSeconds(readyChestPosition))) {
               readyChestPosition = null;
            }

            if (readyChestPosition != null) {
               this.traceLooterMessage(
                  "сундук без таймера: "
                     + readyChestPosition.getX()
                     + " "
                     + readyChestPosition.getY()
                     + " "
                     + readyChestPosition.getZ()
               );
               this.state.raceExpectedReadyAtMillis = 0L;
               this.state.tourChestPosition = null;
               this.beginChestLoot(readyChestPosition);
            } else {
               BlockPos soonestTimedChestPosition = this.findEarliestReachableTimedChest();
               if (soonestTimedChestPosition != null) {
                  long remainingMillis = this.state.chestInfos.get(soonestTimedChestPosition).readyAtMillis - monotonicTimeMillis();
                  double travelSeconds = this.estimateTravelSeconds(soonestTimedChestPosition);
                  if (remainingMillis / TOUR_RACE_MILLIS_PER_SECOND <= travelSeconds + TOUR_RACE_START_SAFETY_SECONDS + AutoLooterPolicy.getLatencySecondsReserve(this.getClampedLatencyMillis())
                     && this.canSpendTimeOnChest(Math.max(remainingMillis / TOUR_SUPPLY_ESTIMATE_MILLIS_PER_SECOND, travelSeconds))) {
                     this.beginTimedChestRace(soonestTimedChestPosition, remainingMillis, travelSeconds);
                     return;
                  }
               }

               if (this.state.lootedChestCount < this.getChestsPerSave()) {
                  BlockPos recentlyReadyPosition = this.findBestRecentlyReadyChestWithin(TOUR_RECENT_READY_CHEST_RADIUS);
                  if (recentlyReadyPosition != null && !this.canSpendTimeOnChest(this.estimateTravelSeconds(recentlyReadyPosition))) {
                     recentlyReadyPosition = null;
                  }

                  if (recentlyReadyPosition != null) {
                     double readyTravelSeconds = this.estimateTravelSeconds(recentlyReadyPosition);
                     double availableDetourSeconds = soonestTimedChestPosition == null
                        ? TOUR_NO_TIMED_CHEST_DETOUR_SECONDS
                        : (this.state.chestInfos.get(soonestTimedChestPosition).readyAtMillis - monotonicTimeMillis()) / TOUR_READY_DETOUR_MILLIS_PER_SECOND - this.estimateTravelSeconds(soonestTimedChestPosition) - TOUR_READY_DETOUR_SAFETY_SECONDS;
                     if (AutoLooterPolicy.canFitDetourTime(readyTravelSeconds, availableDetourSeconds)) {
                        AutoLooter.ChestInfo readyChestInfo = this.state.chestInfos.get(recentlyReadyPosition);
                        boolean readyObservationRecent = readyChestInfo != null
                           && AutoLooterPolicy.isReadyObservationRecent(readyChestInfo.readyObservedAtMillis, monotonicTimeMillis());
                        this.traceLooterMessage(
                           "иду к готовому "
                              + formatBlockPosition(recentlyReadyPosition)
                              + " ("
                              + (
                                 readyObservationRecent
                                    ? "видел готовым " + (monotonicTimeMillis() - readyChestInfo.readyObservedAtMillis) / TOUR_READY_OBSERVATION_TRACE_MILLIS_PER_SECOND + " с назад"
                                    : "открылся без меня "
                                       + (readyChestInfo == null ? 0L : (monotonicTimeMillis() - readyChestInfo.expiredReadyAtMillis) / TOUR_EXPIRED_TIMER_TRACE_MILLIS_PER_SECOND)
                                       + " с назад"
                              )
                              + ", рейс "
                              + this.state.lootedChestCount
                              + "/"
                              + this.getChestsPerSave()
                              + ")"
                        );
                        this.state.tourChestPosition = null;
                        this.state.raceExpectedReadyAtMillis = 0L;
                        this.beginChestLoot(recentlyReadyPosition);
                        return;
                     }
                  }
               }

               if (!this.handleNearbyWardenEvasion(this.state.tourChestPosition != null ? this.state.tourChestPosition : soonestTimedChestPosition)) {
                  long nowMillis = monotonicTimeMillis();
                  AutoLooter.ChestInfo tourChestInfo = this.state.tourChestPosition == null ? null : this.state.chestInfos.get(this.state.tourChestPosition);
                  boolean continuingTourApproach = tourChestInfo != null
                     && tourChestInfo.readyAtMillis <= 0L
                     && nowMillis - this.state.tourApproachStartedAtMillis < TOUR_APPROACH_PERSISTENCE_MILLIS;
                  if (continuingTourApproach) {
                     double tourChestDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.tourChestPosition)));
                     if (tourChestDistance <= TOUR_CLEAR_PATH_FAILURE_NEAR_DISTANCE) {
                        this.clearChestPathFailureCount(this.state.tourChestPosition);
                     }

                     if (this.state.tourNoProgressSinceMillis == 0L) {
                        this.state.tourNoProgressSinceMillis = nowMillis;
                     }

                     if (this.state.lastTourApproachTickAtMillis != 0L && nowMillis - this.state.lastTourApproachTickAtMillis > TOUR_TICK_PAUSE_THRESHOLD_MILLIS) {
                        this.state.tourNoProgressSinceMillis += nowMillis - this.state.lastTourApproachTickAtMillis;
                     }

                     this.state.lastTourApproachTickAtMillis = nowMillis;
                     if (tourChestDistance < this.state.bestTourChestDistance - 1.0) {
                        this.state.bestTourChestDistance = tourChestDistance;
                        this.state.tourNoProgressSinceMillis = nowMillis;
                     }

                     int arrivalRadius = Math.max(6, this.state.tourChestApproachRadius);
                     AutoLooterPolicy.Dead deadPathResult = this.state
                        .tourDeadPathGuard
                        .update(nowMillis, tourChestDistance > arrivalRadius + 2, this.isBaritoneCompletelyIdle());
                     if (deadPathResult == AutoLooterPolicy.Dead.RETRY
                        && this.requestBaritoneNearPath(this.state.tourChestPosition, this.state.tourChestApproachRadius)) {
                        this.state.lastPathRequestedAtMillis = nowMillis;
                        this.traceLooterMessage("путь к сундуку " + formatBlockPosition(this.state.tourChestPosition) + " умер, пробую ещё раз (" + this.state.tourDeadPathGuard.getRetryCount() + "/2)");
                     } else if (deadPathResult == AutoLooterPolicy.Dead.GIVE_UP && this.tryRelaxedPathTo(TOUR_DEAD_PATH_CONTEXT_LABEL, this.state.tourChestPosition)) {
                        this.state.tourDeadPathGuard.reset();
                     } else if (deadPathResult == AutoLooterPolicy.Dead.GIVE_UP) {
                        long deadPathCooldownMillis = this.applyFailedChestPathCooldown(this.state.tourChestPosition, this.state.chestInfos.get(this.state.tourChestPosition));
                        this.applyPathFailureCooldownToAdjacentChestHalf(this.state.tourChestPosition);
                        this.traceLooterMessage(
                           "до сундука "
                              + formatBlockPosition(this.state.tourChestPosition)
                              + " пути нет (стою в "
                              + (int)tourChestDistance
                              + " бл, мой y="
                              + mc.player.getBlockY()
                              + "), откладываю его на "
                              + deadPathCooldownMillis / TOUR_DEAD_PATH_TRACE_MILLIS_PER_MINUTE
                              + " мин"
                        );
                        this.state.tourChestPosition = null;
                        this.state.bestTourChestDistance = TOUR_RESET_DISTANCE_AFTER_DEAD_PATH;
                        this.state.tourNoProgressSinceMillis = 0L;
                        this.state.tourDeadPathGuard.reset();
                        this.cancelAllPathing();
                     } else if (tourChestDistance > arrivalRadius + 2 && nowMillis - this.state.tourNoProgressSinceMillis > TOUR_NO_PROGRESS_TIMEOUT_MILLIS) {
                        long noProgressCooldownMillis = this.applyFailedChestPathCooldown(this.state.tourChestPosition, this.state.chestInfos.get(this.state.tourChestPosition));
                        this.applyPathFailureCooldownToAdjacentChestHalf(this.state.tourChestPosition);
                        this.traceLooterMessage(
                           "не приблизился к сундуку "
                              + formatBlockPosition(this.state.tourChestPosition)
                              + " за "
                              + (nowMillis - this.state.tourNoProgressSinceMillis) / TOUR_NO_PROGRESS_TRACE_MILLIS_PER_SECOND
                              + " сек: стою в "
                              + (int)tourChestDistance
                              + " бл, мой y="
                              + mc.player.getBlockY()
                              + " — похоже другой этаж, откладываю его на "
                              + noProgressCooldownMillis / TOUR_NO_PROGRESS_TRACE_MILLIS_PER_MINUTE
                              + " мин"
                        );
                        this.state.tourChestPosition = null;
                        this.state.bestTourChestDistance = TOUR_RESET_DISTANCE_AFTER_NO_PROGRESS;
                        this.state.tourNoProgressSinceMillis = 0L;
                        this.state.tourDeadPathGuard.reset();
                        this.cancelAllPathing();
                     } else {
                        if (nowMillis - this.state.lastPathRequestedAtMillis > TOUR_REPATH_INTERVAL_MILLIS && this.requestBaritoneNearPath(this.state.tourChestPosition, this.state.tourChestApproachRadius)) {
                           this.state.lastPathRequestedAtMillis = nowMillis;
                        }
                     }
                  } else {
                     BlockPos groundDropPosition = this.findBestGroundDropPosition();
                     if (groundDropPosition != null) {
                        double dropTravelSeconds = this.estimateTravelSeconds(groundDropPosition);
                        double dropDetourBudgetSeconds = soonestTimedChestPosition == null
                           ? TOUR_NO_TIMER_DROP_DETOUR_SECONDS
                           : (this.state.chestInfos.get(soonestTimedChestPosition).readyAtMillis - monotonicTimeMillis()) / TOUR_DROP_DETOUR_MILLIS_PER_SECOND - this.estimateTravelSeconds(soonestTimedChestPosition) - TOUR_DROP_DETOUR_SAFETY_SECONDS;
                        if (AutoLooterPolicy.canFitDetourTime(dropTravelSeconds, dropDetourBudgetSeconds)) {
                           this.requestThrottledTargetPath(groundDropPosition, 0);
                           this.traceChangedMessage(TOUR_GROUND_DROP_TRACE_KEY, "лежит лут " + formatBlockPosition(groundDropPosition) + " и рядом никого — иду забирать");
                           return;
                        }

                        this.state.groundDropPosition = null;
                     }

                     this.state.lastTraceMessages.remove(TOUR_CLEAR_GROUND_DROP_TRACE_KEY);
                     BlockPos untimedChestPosition = this.findBestUntimedChestByDirection();
                     if (untimedChestPosition != null && soonestTimedChestPosition != null) {
                        long timedRemainingMillis = this.state.chestInfos.get(soonestTimedChestPosition).readyAtMillis - monotonicTimeMillis();
                        double untimedDetourBudgetSeconds = timedRemainingMillis / TOUR_UNTIMED_DETOUR_MILLIS_PER_SECOND - this.estimateTravelSeconds(soonestTimedChestPosition) - TOUR_UNTIMED_DETOUR_SAFETY_SECONDS;
                        double untimedTravelSeconds = this.estimateTravelSeconds(untimedChestPosition);
                        if (!AutoLooterPolicy.canFitDetourTime(untimedTravelSeconds, untimedDetourBudgetSeconds)) {
                           if (this.state.tourChestPosition != null) {
                              this.state.tourChestPosition = null;
                           }

                           long waitingRemainingMillis = this.state.chestInfos.get(soonestTimedChestPosition).readyAtMillis - monotonicTimeMillis();
                           BlockPos waitingDetourPosition = this.selectTimedChestDetour(soonestTimedChestPosition, waitingRemainingMillis);
                           if (waitingDetourPosition != null) {
                              this.requestThrottledTargetPath(waitingDetourPosition, 6);
                              this.traceChangedMessage(
                                 TOUR_WAITING_DETOUR_TRACE_KEY,
                                 "не успеваю до забега прочитать ещё один сундук — схожу пока к "
                                    + formatBlockPosition(waitingDetourPosition)
                                    + " и вернусь к "
                                    + formatBlockPosition(soonestTimedChestPosition)
                              );
                              return;
                           }

                           this.pathToGroundDropApproach(soonestTimedChestPosition);
                           this.traceChangedMessage(
                              TOUR_PREPOSITION_TRACE_KEY, "не успеваю до забега прочитать ещё один сундук — подхожу заранее к " + formatBlockPosition(soonestTimedChestPosition)
                           );
                           return;
                        }
                     }

                     this.state.lastTraceMessages.remove(TOUR_CLEAR_PREPOSITION_TRACE_KEY);
                     if (untimedChestPosition == null) {
                        if (this.state.tourChestPosition != null) {
                           this.state.tourChestPosition = null;
                        }

                        if (soonestTimedChestPosition != null) {
                           if (this.tryWaitInHubForEarliestChest()) {
                              return;
                           }

                           long idleRemainingMillis = this.state.chestInfos.get(soonestTimedChestPosition).readyAtMillis - monotonicTimeMillis();
                           double idleChestDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(soonestTimedChestPosition)));
                           double idleTravelSeconds = this.estimateTravelSeconds(soonestTimedChestPosition) + TOUR_IDLE_TRAVEL_SAFETY_SECONDS;
                           boolean canWanderBeforeRace = idleRemainingMillis / TOUR_IDLE_MILLIS_PER_SECOND > idleTravelSeconds + TOUR_IDLE_WANDER_MIN_MARGIN_SECONDS;
                           BlockPos idleDetourPosition = canWanderBeforeRace
                              ? this.selectTimedChestDetour(soonestTimedChestPosition, idleRemainingMillis)
                              : null;
                           if (idleDetourPosition != null) {
                              this.state.waitingWanderActive = false;
                              this.state.tourWanderStartedAtMillis = monotonicTimeMillis();
                              this.requestThrottledTargetPath(idleDetourPosition, 6);
                              this.traceChangedMessage(
                                 TOUR_IDLE_DETOUR_TRACE_KEY,
                                 "времена собраны ("
                                    + this.state.chestInfos.size()
                                    + " сундуков), ближайший "
                                    + formatBlockPosition(soonestTimedChestPosition)
                                    + " через "
                                    + idleRemainingMillis / TOUR_IDLE_DETOUR_TRACE_MILLIS_PER_MINUTE
                                    + " мин — успею сходить к "
                                    + formatBlockPosition(idleDetourPosition)
                                    + " и вернуться"
                              );
                           } else if (AutoLooterPolicy.isWithinConditionalDistance(this.state.waitingWanderActive, canWanderBeforeRace, idleChestDistance)) {
                              this.state.waitingWanderActive = true;
                              this.state.tourWanderStartedAtMillis = monotonicTimeMillis();
                              this.tickWaitingWander();
                              this.traceChangedMessage(
                                 TOUR_IDLE_WANDER_TRACE_KEY,
                                 "времена собраны ("
                                    + this.state.chestInfos.size()
                                    + " сундуков), ближайший "
                                    + formatBlockPosition(soonestTimedChestPosition)
                                    + " — до других не успеть, гуляю рядом"
                              );
                           } else {
                              this.state.waitingWanderActive = false;
                              this.state.lastTraceMessages.remove(TOUR_CLEAR_IDLE_WANDER_TRACE_KEY);
                              this.pathToGroundDropApproach(soonestTimedChestPosition);
                              this.traceChangedMessage(
                                 TOUR_IDLE_PREPOSITION_TRACE_KEY,
                                 "времена собраны ("
                                    + this.state.chestInfos.size()
                                    + " сундуков), ближайший "
                                    + formatBlockPosition(soonestTimedChestPosition)
                                    + " — подхожу к нему заранее"
                              );
                           }
                        } else {
                           this.cancelAllPathing();
                           this.traceChangedMessage(TOUR_NO_CHEST_TARGET_TRACE_KEY, TOUR_NO_CHEST_TARGET_MESSAGE);
                        }
                     } else {
                        this.state.tourChestPosition = untimedChestPosition;
                        this.state.tourApproachStartedAtMillis = nowMillis;
                        this.state.lastPathRequestedAtMillis = nowMillis;
                        this.state.bestTourChestDistance = TOUR_INITIAL_APPROACH_DISTANCE;
                        this.state.tourNoProgressSinceMillis = nowMillis;
                        this.state.lastTourApproachTickAtMillis = nowMillis;
                        this.state.tourDeadPathGuard.reset();
                        this.state.tourChestApproachRadius = AutoLooterPolicy.getApproachRadiusForHeight(untimedChestPosition.getY() - mc.player.getBlockY());
                        boolean pathRequested = this.requestBaritoneNearPath(untimedChestPosition, this.state.tourChestApproachRadius);
                        this.traceLooterMessage(
                           "иду читать время: сундук "
                              + untimedChestPosition.getX()
                              + " "
                              + untimedChestPosition.getY()
                              + " "
                              + untimedChestPosition.getZ()
                              + (pathRequested ? "" : TOUR_PATH_NOT_REQUESTED_SUFFIX)
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private void tickEndPortalCheck() {
      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         mc.player.closeContainer();
      } else {
         this.releaseExpiredAimStop();
         if (this.isInEndEnvironment()) {
            this.beginEndFarming();
         } else if (!this.moveGlassBottleOutOfHotbar()) {
            if (this.state.environmentCheckTimer.hasElapsed(END_PORTAL_CHECK_INTERVAL_MILLIS, true)) {
               if (!this.hasEndPortalOrGatewayAbove()) {
                  long nowMillis = monotonicTimeMillis();
                  if (nowMillis - this.state.anarchyTransitionCompletedAtMillis >= END_MISSING_PORTAL_HOME_GRACE_MILLIS) {
                     if (this.state.drinkHomeCommandSentAtMillis == 0L || nowMillis - this.state.drinkHomeCommandSentAtMillis >= END_MISSING_PORTAL_HOME_RETRY_MILLIS) {
                        if (this.state.drinkHomeCommandAttempts >= 3) {
                           this.disableCurrentOwnerWithReason(END_MISSING_PORTAL_HOME_EXHAUSTED_CAUSE);
                        } else {
                           this.state.drinkHomeCommandAttempts++;
                           this.state.drinkHomeCommandSentAtMillis = nowMillis;
                           this.sendTrackedCommand(END_MISSING_PORTAL_HOME_CAUSE);
                           this.traceLooterMessage("портала над головой нет — пишу /home (попытка " + this.state.drinkHomeCommandAttempts + ")");
                        }
                     }
                  }
               } else {
                  this.state.drinkHomeCommandAttempts = 0;
                  this.state.drinkHomeCommandSentAtMillis = 0L;
                  this.traceChangedMessage(END_PORTAL_CONFIRMED_TRACE_KEY, END_PORTAL_CONFIRMED_MESSAGE);
                  boolean missingSpeed = !this.hasMovementSpeedEffect() && !this.hasInventoryStackMatching(this::isSpeedTwoPotion) && monotonicTimeMillis() >= this.state.speedRestockRetryAtMillis;
                  boolean missingInvisibility = !this.hasInvisibilityOrGlowingEffect() && !this.hasInventoryStackMatching(this::isInvisibilityPotion);
                  boolean missingFood = !sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT);
                  this.traceChangedMessage(
                     END_PORTAL_SUPPLY_TRACE_KEY,
                     "Энд: портал есть; в карманах скорость="
                        + this.formatYesNo(this.hasInventoryStackMatching(this::isSpeedTwoPotion))
                        + " невид="
                        + this.formatYesNo(this.hasInventoryStackMatching(this::isInvisibilityPotion))
                        + " морковь="
                        + sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT)
                        + "; надо из бочки: скорость="
                        + this.formatYesNo(missingSpeed)
                        + " невид="
                        + this.formatYesNo(missingInvisibility)
                        + " морковь="
                        + this.formatYesNo(missingFood)
                  );
                  if (missingSpeed || missingInvisibility || missingFood) {
                     if (this.state.restockFailed) {
                        if (this.handleRestockShortage(missingSpeed, missingInvisibility, missingFood)) {
                           return;
                        }
                     } else {
                        if (monotonicTimeMillis() >= this.state.restockRetryAtMillis) {
                           this.state.needsSpeedRestock = missingSpeed;
                           this.state.needsInvisibilityRestock = missingInvisibility;
                           this.state.needsFoodRestock = missingFood || sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
                           this.state.phase = AutoLooter.Phase.CALM;
                           this.state.phaseActionTimer.reset();
                           this.traceLooterMessage(
                              "не хватает: "
                                 + this.describeMissingSupplies(missingSpeed, missingInvisibility, missingFood)
                                 + " — иду на сейв за припасами"
                           );
                           return;
                        }

                        this.traceChangedMessage(END_EMPTY_SUPPLY_WAIT_TRACE_KEY, "бочка была пуста — жду " + (this.state.restockRetryAtMillis - monotonicTimeMillis()) / END_EMPTY_SUPPLY_WAIT_MILLIS_PER_SECOND + " сек и работаю как есть");
                     }
                  }

                  this.state.restockFailed = false;
                  this.state.phase = AutoLooter.Phase.END_JUMP;
                  this.state.phaseActionTimer.reset();
                  this.traceLooterMessage(END_PORTAL_JUMP_STARTED_MESSAGE);
               }
            }
         }
      }
   }

   private boolean hasLowCeilingNearby() {
      BlockPos headPosition = mc.player.blockPosition().above();
      if (!mc.level.getBlockState(headPosition.above()).getCollisionShape(mc.level, headPosition.above()).isEmpty()) {
         return true;
      }

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         BlockPos probePosition = headPosition.relative(direction).above();
         if (!mc.level.getBlockState(probePosition).getCollisionShape(mc.level, probePosition).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      switchToCurrentSessionState();
      this.releaseInteractionKeys();
      this.setUsingMainHandItem(false);
      this.resetWorkflow();

      try {
         SmoothRotationHandler.getInstance().resetAndReleaseCamera();
      } catch (Throwable rotationResetFailure) {
      }

      this.restoreBaritoneSettings();
      this.traceLooterMessage(DISABLED_MESSAGE);
      this.getTraceRecorder().stop();
   }

   private int getSaveAnarchy() {
      sg.BotAccountConfig accountConfig = getCurrentBotAccountConfig();
      return accountConfig != null && !accountConfig.looterSaveAnka.isEmpty() ? this.parseAnarchyNumber(accountConfig.looterSaveAnka) : this.parseAnarchyNumber(this.saveAnarchySetting.getValue());
   }

   private BlockPos findBestForwardUnconfirmedChestWithin(double radius) {
      long nowMillis = monotonicTimeMillis();
      List<Vec3> wardenPositions = this.getWardenPositions();
      Vec3 forwardDirection = this.getHorizontalMovementDirection();
      Vec3 playerPosition = mc.player.position();
      BlockPos bestPosition = null;
      double bestScore = INITIAL_FORWARD_UNCONFIRMED_CHEST_SCORE;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         if (entry.getValue().readyAtMillis <= 0L
            && nowMillis >= entry.getValue().retryNotBeforeMillis
            && !this.state.chestWanderBlacklist.containsKey(entry.getKey())
            && !this.isChestCovered(entry.getKey())
            && !(this.horizontalDistanceSquaredToBlockCenter(entry.getKey()) > radius * radius)
            && (!this.state.carryingValuableLoot || !hasPlayerNearChest(wardenPositions, entry.getKey()))
            && !this.isChestReadyAfterNearbyDwell(entry.getValue(), this.horizontalDistanceSquaredToBlockCenter(entry.getKey()), nowMillis)
            && !AutoLooterPolicy.isReadyObservationRecent(entry.getValue().readyObservedAtMillis, nowMillis)) {
            Vec3 chestCenter = Vec3.atCenterOf(entry.getKey());
            double deltaX = chestCenter.x - playerPosition.x;
            double deltaZ = chestCenter.z - playerPosition.z;
            double horizontalDistance = Math.sqrt(
               deltaX * deltaX + deltaZ * deltaZ
            );
            double forwardAlignment = 1.0;
            if (forwardDirection != null && horizontalDistance > FORWARD_CHEST_ALIGNMENT_MIN_DISTANCE) {
               forwardAlignment = (
                     forwardDirection.x * deltaX + forwardDirection.z * deltaZ
                  )
                  / horizontalDistance;
               if (forwardAlignment < FORWARD_CHEST_MIN_ALIGNMENT) {
                  continue;
               }
            }

            double score = AutoLooterPolicy.scoreDirectionalDistance(
               Math.sqrt(mc.player.distanceToSqr(chestCenter)), forwardAlignment
            );
            if (score < bestScore) {
               bestScore = score;
               bestPosition = entry.getKey();
            }
         }
      }

      return bestPosition;
   }

   private void completeSuccessfulChestLoot(BlockPos position, AutoLooter.ChestInfo chestInfo, int takenStackCount) {
      this.releaseSessionClaim(position);
      this.state.lastValuableLootAtMillis = monotonicTimeMillis();
      this.traceLooterMessage(
         "сундук "
            + position.getX()
            + " "
            + position.getY()
            + " "
            + position.getZ()
            + " разобран: "
            + takenStackCount
            + " стопок (проверено по окну)"
      );
      if (chestInfo != null) {
         chestInfo.readyAtMillis = 0L;
         chestInfo.lastTimerSeenAtMillis = 0L;
         chestInfo.retryNotBeforeMillis = monotonicTimeMillis() + LOOTED_CHEST_RETRY_COOLDOWN_MILLIS;
         chestInfo.lootMissCount = 0;
         chestInfo.retryBackoffLevel = 0;
      }

      this.state.currentLootChestPosition = null;
      this.state.lootChestClickAttempts = 0;
      this.state.containerWindowOpenedAtMillis = 0L;
      this.state.initialChestSelectedStackCount = -1;
      this.state.previousChestOccupiedSlotCount = -1;
      this.state.chestContentsChangedAtMillis = 0L;
      this.state.lootDeadPathGuard.reset();
      this.releaseChestAim();
      this.rememberEffectRemainingSeconds();
      if (takenStackCount > 0 && this.state.lootedChestPositions.add(position.immutable())) {
         this.state.lootedChestCount++;
      }

      this.state.saveRequested = true;
      BlockPos returnPosition = this.state.returnRaceChestPosition;
      this.state.returnRaceChestPosition = null;
      this.state.carryingValuableLoot = this.hasCarriedValuableLoot();
      if (returnPosition != null && !this.isChestCovered(returnPosition)) {
         AutoLooter.ChestInfo returnChestInfo = this.state.chestInfos.get(returnPosition);
         long remainingMillis = returnChestInfo == null ? MISSING_SUCCESS_RETURN_CHEST_REMAINING_MILLIS : returnChestInfo.readyAtMillis - monotonicTimeMillis();
         if (returnChestInfo != null
            && AutoLooterPolicy.canResumeChestTarget(returnChestInfo.readyAtMillis, returnChestInfo.expiredReadyAtMillis, returnChestInfo.retryNotBeforeMillis, monotonicTimeMillis())
            && this.canSpendTimeOnChest(Math.max(remainingMillis / SUCCESS_RETURN_CHEST_ESTIMATE_MILLIS_PER_SECOND, this.estimateTravelSeconds(returnPosition)))) {
            this.traceLooterMessage(
               "возвращаюсь к прежней цели "
                  + returnPosition.getX()
                  + " "
                  + returnPosition.getY()
                  + " "
                  + returnPosition.getZ()
                  + " ("
                  + remainingMillis / SUCCESS_RETURN_CHEST_TRACE_MILLIS_PER_SECOND
                  + " сек)"
            );
            double distance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(returnPosition)));
            this.beginTimedChestRace(returnPosition, Math.max(0L, remainingMillis), distance / SUCCESS_RETURN_CHEST_TRAVEL_BLOCKS_PER_SECOND);
            return;
         }
      }

      if ((this.state.previewContentsFingerprint == null || this.state.postLootReopen) && this.state.raceExpectedReadyAtMillis != 0L && monotonicTimeMillis() < this.state.raceExpectedReadyAtMillis + SUCCESS_CHEST_REOPEN_WINDOW_MILLIS) {
         this.traceLooterMessage(SUCCESS_CHEST_REOPEN_MESSAGE);
         this.state.phase = AutoLooter.Phase.RUSH;
         this.state.raceChestPosition = position;
         this.state.arrivedBeforeReady = true;
         this.state.waitingAtChest = true;
         this.state.postLootReopen = true;
         this.state.firstPostReadyOpenAtMillis = 0L;
         this.state.previewContentsFingerprint = "";
         this.state.lastRaceChestClickAtMillis = 0L;
         this.state.phaseActionTimer.reset();
      } else if (this.state.lootedChestCount < this.getChestsPerSave()) {
         this.traceLooterMessage("рейс не полон (" + this.state.lootedChestCount + "/" + this.getChestsPerSave() + ") — ищу следующий сундук");
         this.state.phase = AutoLooter.Phase.TOUR;
         this.state.tourChestPosition = null;
         this.state.phaseActionTimer.reset();
      } else {
         this.state.phase = AutoLooter.Phase.FLEE;
         this.state.wanderPathActive = false;
         this.state.phaseActionTimer.reset();
      }
   }

   private boolean isSpeedTwoPotion(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean hasKnownEffects = false;

            for (MobEffectInstance effect : potionContents.getAllEffects()) {
               hasKnownEffects = true;
               if (effect.getEffect().is(MobEffects.MOVEMENT_SPEED) && effect.getAmplifier() >= 1) {
                  return true;
               }
            }

            if (hasKnownEffects) {
               return false;
            }
         }

         return stack.getHoverName().getString().toLowerCase().contains(SPEED_TWO_POTION_NAME_FRAGMENT);
      } else {
         return false;
      }
   }

   private boolean handleWardenEscape() {
      long nowMillis = monotonicTimeMillis();
      double[] threatData = this.scanNearestWardenThreat();
      double wardenDistanceSquared = threatData[0];
      int wardenAnger = (int)threatData[1];
      boolean wardenApproaching = threatData[2] != 0.0;
      if (!this.state.carryingValuableLoot && nowMillis >= this.state.healthRecoveryUntilMillis) {
         if (wardenDistanceSquared >= 0.0) {
            this.traceChangedMessage(EMPTY_LOOT_WARDEN_IGNORE_TRACE_KEY, EMPTY_LOOT_WARDEN_IGNORE_MESSAGE);
         }

         this.state.wardenEscapeUntilMillis = 0L;
         return false;
      } else {
         if (wardenDistanceSquared < 0.0 && nowMillis >= this.state.wardenEscapeUntilMillis) {
            return false;
         }

         BlockPos readyChestPosition = this.findNearbyReadyChest();
         boolean nearReadyChest = readyChestPosition != null
            && mc.player.distanceToSqr(Vec3.atCenterOf(readyChestPosition)) <= READY_CHEST_THREAT_IGNORE_DISTANCE_SQUARED;
         boolean angryWarden = wardenAnger >= 80;
         boolean nearGroundDrop = !angryWarden && readyChestPosition == null && this.findSoonestTimedChestWithin(THREAT_NEAR_GROUND_DROP_RADIUS, THREAT_NEAR_GROUND_DROP_CHEST_RADIUS) != null;
         boolean carriedLootThreat = this.state.carryingValuableLoot && (angryWarden || wardenApproaching);
         if (nowMillis >= this.state.healthRecoveryUntilMillis
            && !carriedLootThreat
            && AutoLooterPolicy.hasWardenEscapeTarget(wardenAnger, nearReadyChest, readyChestPosition != null, nearGroundDrop)) {
            this.state.wardenEscapeUntilMillis = 0L;
            return false;
         }

         if (wardenDistanceSquared >= 0.0) {
            this.state.lastThreatWardenAnger = wardenAnger;
            this.state.lastThreatWardenApproaching = wardenApproaching;
            if (nowMillis >= this.state.wardenEscapeUntilMillis) {
               this.traceLooterMessage(
                  "варден "
                     + (wardenApproaching ? APPROACHING_WARDEN_LABEL : NON_APPROACHING_WARDEN_LABEL)
                     + " ("
                     + (int)Math.sqrt(wardenDistanceSquared)
                     + " бл, злость "
                     + wardenAnger
                     + ") — отбегаю"
                     + (wardenApproaching ? APPROACHING_WARDEN_ESCAPE_SUFFIX : "")
                     + ", лут подождёт"
               );
            }

            this.state.wardenEscapeUntilMillis = nowMillis + WARDEN_ESCAPE_HOLD_MILLIS;
         }

         if (nowMillis >= this.state.wardenEscapeUntilMillis) {
            return false;
         }

         this.releaseChestAim();
         this.state.waitingAtChest = false;
         this.tickThreatEscapeMovement();
         return true;
      }
   }

   private void tickEndPotAndSandFarming() {
      if (this.isEndMode() && !this.isInEndEnvironment()) {
         this.state.phase = AutoLooter.Phase.CHECK;
         this.state.environmentCheckTimer.reset();
      } else {
         this.releaseExpiredAimStop();
         this.tickStuckMovement();
         if (this.isCopperMode()) {
            this.scanChestTimerNameplates();
            this.scanNearbyLootContainers();
            if (!this.prepareActiveLootTick()) {
               return;
            }

            if (this.state.lootedChestCount < this.getChestsPerSave()) {
               BlockPos readyBarrelPosition = this.findNearbyReadyChest();
               if (readyBarrelPosition != null) {
                  AutoLooter.ChestInfo readyBarrelInfo = this.state.chestInfos.get(readyBarrelPosition);
                  boolean timedBarrel = readyBarrelInfo != null && readyBarrelInfo.readyAtMillis > 0L;
                  boolean farmingTargetPending = this.state.endTargetPosition != null || this.state.farmDropCheckPosition != null;
                  if (timedBarrel || !farmingTargetPending) {
                     this.traceLooterMessage(
                        "медь: готовая бочка "
                           + readyBarrelPosition.getX()
                           + " "
                           + readyBarrelPosition.getY()
                           + " "
                           + readyBarrelPosition.getZ()
                           + (timedBarrel ? COPPER_READY_BARREL_TIMER_SUFFIX : "")
                     );
                     this.beginChestLoot(readyBarrelPosition);
                     this.state.raceExpectedReadyAtMillis = 0L;
                     return;
                  }

                  this.traceChangedMessage(COPPER_KEEP_POT_TARGET_TRACE_KEY, COPPER_KEEP_POT_TARGET_MESSAGE);
               } else {
                  this.state.lastTraceMessages.remove(COPPER_CLEAR_POT_PRIORITY_TRACE_KEY);
               }

               BlockPos soonestBarrelPosition = this.findEarliestReachableTimedChest();
               if (soonestBarrelPosition != null) {
                  long barrelRemainingMillis = this.state.chestInfos.get(soonestBarrelPosition).readyAtMillis - monotonicTimeMillis();
                  double barrelTravelSeconds = this.estimateTravelSeconds(soonestBarrelPosition);
                  if (barrelRemainingMillis / COPPER_BARREL_ESTIMATE_MILLIS_PER_SECOND <= barrelTravelSeconds + COPPER_RACE_START_SAFETY_SECONDS + AutoLooterPolicy.getLatencySecondsReserve(this.getClampedLatencyMillis())) {
                     this.traceLooterMessage(
                        "медь: бочка созреет через " + barrelRemainingMillis / COPPER_BARREL_TRACE_MILLIS_PER_SECOND + " сек, бег " + (int)barrelTravelSeconds + " сек — выбегаю"
                     );
                     this.beginTimedChestRace(soonestBarrelPosition, barrelRemainingMillis, barrelTravelSeconds);
                     return;
                  }
               }
            }
         }

         boolean wasForwardWalking = this.state.forwardWalking;
         if (wasForwardWalking) {
            this.state.forwardWalking = false;
            this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
         }

         if (this.state.brushingHeld && (this.state.endTargetPosition == null || !this.isBrushableBlock(this.state.endTargetPosition))) {
            this.state.brushingHeld = false;
            this.setUsingMainHandItem(false);
         }

         if (this.needsFoodOrHealing() && !this.shouldDelayEatingForChest() && sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT)) {
            if (wasForwardWalking) {
               this.state.aimingAtInteractionTarget = false;
               this.releaseChestAim();
            }

            if (this.ensureGoldenCarrotHeld()) {
               this.useHeldItemSafely();
            }
         } else if (!this.state.brushingHeld && !this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
            this.traceChangedMessage(FARM_DRINK_SPEED_TRACE_KEY, FARM_DRINK_SPEED_MESSAGE);
            if (this.ensureHeldStackMatches(this::isSpeedTwoPotion)) {
               this.useHeldItemSafely();
            }
         } else {
            this.state.lastTraceMessages.remove(FARM_CLEAR_SPEED_TRACE_KEY);
            if (!this.state.brushingHeld && !this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion)) {
               this.traceChangedMessage(FARM_DRINK_INVISIBILITY_TRACE_KEY, FARM_DRINK_INVISIBILITY_MESSAGE);
               if (this.ensureHeldStackMatches(this::isInvisibilityPotion)) {
                  this.useHeldItemSafely();
               }
            } else {
               this.state.lastTraceMessages.remove(FARM_CLEAR_INVISIBILITY_TRACE_KEY);
               if (!mc.player.isUsingItem()) {
                  this.setUsingMainHandItem(false);
                  if (this.moveGlassBottleOutOfHotbar()) {
                     return;
                  }

                  if (this.freeFullHotbarIntoInventory()) {
                     return;
                  }

                  if (this.countEmptyInventorySlots() == 0 && !MovementDirectionUtils.isMoving() && this.isLookRayClear(FARM_FULL_INVENTORY_DROP_RADIUS) && this.discardUnselectedInventoryStacks() > 0) {
                     return;
                  }

                  boolean nearBrushTarget = this.state.endTargetPosition != null
                     && this.isBrushableBlock(this.state.endTargetPosition)
                     && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition)) <= FARM_CLOSE_BRUSH_TARGET_DISTANCE_SQUARED;
                  if (!this.state.brushingHeld && !nearBrushTarget) {
                     if (MovementDirectionUtils.isMoving()) {
                        this.selectEmptyHotbarSlot();
                     } else {
                        this.freeMainHandIntoInventory();
                     }
                  }
               }

               if (this.state.activeBrushedBlockPosition != null) {
                  BlockState brushedBlockState = mc.level.getBlockState(this.state.activeBrushedBlockPosition);
                  boolean suspiciousBlock = brushedBlockState.is(Blocks.SUSPICIOUS_SAND)
                     || brushedBlockState.is(Blocks.SUSPICIOUS_GRAVEL);
                  if (!suspiciousBlock) {
                     if (brushedBlockState.is(Blocks.SAND) || brushedBlockState.is(Blocks.GRAVEL)) {
                        this.state.brushedSandCount++;
                        this.state.farmDropCheckPosition = this.state.activeBrushedBlockPosition.immutable();
                        this.state.farmDropCheckDeadlineMillis = monotonicTimeMillis() + BRUSHED_BLOCK_DROP_CHECK_DELAY_MILLIS;
                        this.state.farmDropCheckNotBeforeMillis = monotonicTimeMillis() + BRUSHED_BLOCK_DROP_CHECK_MIN_WAIT_MILLIS;
                        this.state.farmInteractionCooldownUntilMillis = monotonicTimeMillis() + BRUSHED_BLOCK_INTERACTION_COOLDOWN_MILLIS;
                        this.traceLooterMessage("песок дошуршен, стал обычным (" + this.state.brushedSandCount + "-й за ходку) — смотрю, что выпало");
                     }

                     this.state.activeBrushedBlockPosition = null;
                     if (this.state.brushingHeld) {
                        this.state.brushingHeld = false;
                        this.setUsingMainHandItem(false);
                     }
                  }
               }

               if (this.state.farmDropCheckDeadlineMillis != 0L && monotonicTimeMillis() >= this.state.farmDropCheckNotBeforeMillis) {
                  long dropCheckNowMillis = monotonicTimeMillis();
                  ItemEntity valuablePotDrop = this.findNearestValuableDropNear(this.state.farmDropCheckPosition, FARM_DROP_CHECK_VALUABLE_RADIUS);
                  if (valuablePotDrop != null) {
                     this.state.lootedPotCount++;
                     this.state.farmDropCheckPosition = null;
                     this.state.farmDropCheckDeadlineMillis = 0L;
                     this.traceLooterMessage("из вазы выпало ценное — засчитана (" + this.state.lootedPotCount + "/" + this.getLootedPotsPerSave() + ")");
                  } else {
                     if (this.hasAnyGroundDropNear(this.state.farmDropCheckPosition, FARM_DROP_CHECK_ANY_DROP_RADIUS) && this.state.farmDropCheckDeadlineMillis > dropCheckNowMillis + FARM_DROP_CHECK_SHORTEN_MARGIN_MILLIS) {
                        this.state.farmDropCheckDeadlineMillis = dropCheckNowMillis + FARM_DROP_CHECK_SHORTENED_DELAY_MILLIS;
                     }

                     if (dropCheckNowMillis > this.state.farmDropCheckDeadlineMillis) {
                        this.state.farmDropCheckPosition = null;
                        this.state.farmDropCheckDeadlineMillis = 0L;
                        this.traceLooterMessage(FARM_NO_VALUABLE_DROP_MESSAGE);
                     }
                  }
               }

               ItemEntity nearbyValuableDrop = this.findNearestValuableGroundDrop(FARM_VALUABLE_DROP_SEARCH_RADIUS);
               if (nearbyValuableDrop != null) {
                  if (this.state.brushingHeld) {
                     this.state.brushingHeld = false;
                     this.setUsingMainHandItem(false);
                  }

                  if (this.hasLootToDeposit()) {
                     this.state.saveRequested = true;
                  }

                  if (this.countEmptyInventorySlots() != 0) {
                     this.state.lastTraceMessages.remove(FARM_PICKUP_CLEAR_FULL_INVENTORY_TRACE_KEY);
                     long pickupNowMillis = monotonicTimeMillis();
                     if (nearbyValuableDrop.getId() != this.state.trackedGroundDropEntityId) {
                        this.state.trackedGroundDropEntityId = nearbyValuableDrop.getId();
                        this.state.groundDropPickupStartedAtMillis = pickupNowMillis;
                     }

                     if (pickupNowMillis - this.state.groundDropPickupStartedAtMillis > FARM_PICKUP_TIMEOUT_MILLIS) {
                        this.addEntityIdCooldown(nearbyValuableDrop.getId(), FARM_UNPICKABLE_DROP_COOLDOWN_MILLIS);
                        this.state.trackedGroundDropEntityId = -1;
                        if (wasForwardWalking) {
                           this.state.aimingAtInteractionTarget = false;
                           this.releaseChestAim();
                        }

                        this.traceLooterMessage("дроп «" + nearbyValuableDrop.getItem().getHoverName().getString() + "» не даётся 6 секунд — пропускаю его");
                        this.traceInteractionDiagnostics(FARM_UNPICKABLE_DROP_DIAGNOSTIC_CAUSE);
                     } else {
                        double pickupDistance = Math.sqrt(nearbyValuableDrop.distanceToSqr(mc.player));
                        if (pickupDistance <= FARM_DROP_MANUAL_WALK_DISTANCE && !this.isEndDiveForwardBlocked(nearbyValuableDrop.position())) {
                           if (!wasForwardWalking) {
                              this.cancelAllPathing();
                              this.traceLooterMessage(FARM_DROP_MANUAL_WALK_MESSAGE);
                           }

                           this.state.aimingAtInteractionTarget = true;
                           this.setLooterRotationOwnership(true);
                           boolean pickupAimReady = this.rotateTowardTargetPosition(nearbyValuableDrop.position().add(0.0, FARM_DROP_AIM_HEIGHT_OFFSET, 0.0))
                              <= FARM_DROP_MANUAL_WALK_MAX_ANGLE;
                           this.state.forwardWalking = pickupAimReady;
                           this.setBaritoneInputForced(Input.MOVE_FORWARD, pickupAimReady);
                        } else {
                           if (wasForwardWalking) {
                              this.state.aimingAtInteractionTarget = false;
                              this.releaseChestAim();
                           }

                           if (this.state.phaseActionTimer.hasElapsed(FARM_DROP_PATH_INTERVAL_MILLIS, true)) {
                              this.traceLooterMessage("ценный дроп: «" + nearbyValuableDrop.getItem().getHoverName().getString() + "» — подбираю");
                              this.requestBaritoneNearPath(nearbyValuableDrop.blockPosition(), 1);
                           }
                        }
                     }
                  } else {
                     boolean hasDiscardableStacks = false;
                     Inventory inventory = mc.player.getInventory();
                     boolean[] retainedItemRules = new boolean[this.state.retainedInventoryStacks.size()];

                     for (int inventoryScanSlot = 0; inventoryScanSlot < 36 && !hasDiscardableStacks; inventoryScanSlot++) {
                        ItemStack inventoryStack = inventory.getItem(inventoryScanSlot);
                        hasDiscardableStacks = !inventoryStack.isEmpty()
                           && !this.isLootStackSelected(inventoryStack)
                           && !this.consumeRetainedStackMatch(inventoryStack, retainedItemRules);
                     }

                     if (wasForwardWalking) {
                        this.state.aimingAtInteractionTarget = false;
                        this.releaseChestAim();
                     }

                     if (!hasDiscardableStacks) {
                        this.addEntityIdCooldown(nearbyValuableDrop.getId(), FARM_FULL_VALUABLE_INVENTORY_DROP_COOLDOWN_MILLIS);
                        this.state.trackedGroundDropEntityId = -1;
                        this.traceLooterMessage(
                           "инвентарь полон ценным — дроп «" + nearbyValuableDrop.getItem().getHoverName().getString() + "» не поднять, пропускаю"
                        );
                     } else {
                        this.cancelAllPathing();
                        this.state.groundDropPickupStartedAtMillis = monotonicTimeMillis();
                        this.traceChangedMessage(FARM_PICKUP_FULL_INVENTORY_TRACE_KEY, FARM_PICKUP_FULL_INVENTORY_MESSAGE);
                     }
                  }
               } else {
                  this.state.trackedGroundDropEntityId = -1;
                  if (wasForwardWalking) {
                     this.state.aimingAtInteractionTarget = false;
                     this.releaseChestAim();
                  }

                  if (this.state.farmDropCheckDeadlineMillis == 0L) {
                     if (this.state.brushedSandCount >= this.getBrushedSandPerSave() && !ClientWorldUtils.isInCombat()) {
                        if (this.hasLootToDeposit()) {
                           this.state.saveRequested = true;
                        }

                        this.traceLooterMessage("вскопал " + this.state.brushedSandCount + " песка, кт нет — ухожу" + (this.state.saveRequested ? FARM_SAND_LIMIT_SAVE_SUFFIX : FARM_SAND_LIMIT_RESTOCK_SUFFIX));
                        this.state.endTripLimitReached = true;
                        this.state.phase = AutoLooter.Phase.FLEE;
                        this.state.wanderPathActive = false;
                        this.state.phaseActionTimer.reset();
                     } else {
                        boolean sandLimitReached = this.state.brushedSandCount >= this.getBrushedSandPerSave();
                        if (this.state.lootedPotCount >= 1 && !ClientWorldUtils.isInCombat()) {
                           if (this.hasLootToDeposit()) {
                              this.state.saveRequested = true;
                           }

                           this.traceLooterMessage("залутано " + this.state.lootedPotCount + " ваз и кт нет — ухожу" + (this.state.saveRequested ? FARM_POT_LIMIT_SAVE_SUFFIX : FARM_POT_LIMIT_RESTOCK_SUFFIX));
                           this.state.endTripLimitReached = true;
                           this.state.phase = AutoLooter.Phase.FLEE;
                           this.state.wanderPathActive = false;
                           this.state.phaseActionTimer.reset();
                        } else {
                           boolean potLimitReached = this.state.lootedPotCount >= this.getLootedPotsPerSave();
                           if (potLimitReached && !this.hasNamedFarmBrush()) {
                              if (this.hasLootToDeposit()) {
                                 this.state.saveRequested = true;
                              }

                              this.traceLooterMessage("залутал " + this.state.lootedPotCount + " ваз, кисточек нет — пережидаю кт и ухожу" + (this.state.saveRequested ? FARM_NO_BRUSH_SAVE_SUFFIX : FARM_NO_BRUSH_RESTOCK_SUFFIX));
                              this.state.endTripLimitReached = true;
                              this.state.phase = AutoLooter.Phase.FLEE;
                              this.state.wanderPathActive = false;
                              this.state.phaseActionTimer.reset();
                           } else {
                              if (potLimitReached) {
                                 this.traceChangedMessage(FARM_POT_LIMIT_REACHED_TRACE_KEY, FARM_POT_LIMIT_REACHED_MESSAGE);
                              } else {
                                 this.state.lastTraceMessages.remove(FARM_CLEAR_POT_LIMIT_TRACE_KEY);
                              }

                              Player armoredPlayer = this.findNearestArmoredForeignPlayer(FARM_ARMORED_PLAYER_SCAN_RADIUS);
                              Player nearbyForeignPlayer = this.findNearestArmedForeignPlayer(FARM_FOREIGN_PLAYER_SCAN_RADIUS);
                              if (nearbyForeignPlayer != null
                                 && this.state.endTargetPosition != null
                                 && this.isBrushableBlock(this.state.endTargetPosition)
                                 && mc.player.distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition)) <= FARM_PLAYER_BRUSH_CONFLICT_DISTANCE_SQUARED) {
                                 if (this.state.brushingHeld) {
                                    this.state.brushingHeld = false;
                                    this.setUsingMainHandItem(false);
                                 }

                                 this.traceChangedMessage(FARM_PLAYER_BRUSH_CONFLICT_TRACE_KEY, FARM_PLAYER_BRUSH_CONFLICT_MESSAGE);
                                 this.state.endTargetPosition = null;
                                 this.state.aimingAtInteractionTarget = false;
                                 this.releaseChestAim();
                              }

                              if (nearbyForeignPlayer == null) {
                                 this.state.lastTraceMessages.remove(FARM_CLEAR_BRUSH_CONFLICT_TRACE_KEY);
                              }

                              if (armoredPlayer != null && this.state.endTargetPosition != null) {
                                 boolean nearCurrentTarget = mc.player.distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition)) <= FARM_OWN_TARGET_NEAR_DISTANCE_SQUARED;
                                 if (!nearCurrentTarget && armoredPlayer.distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition)) < FARM_ARMORED_PLAYER_TARGET_DISTANCE_SQUARED) {
                                    this.traceLooterMessage(FARM_YIELD_TARGET_TO_ARMORED_PLAYER_MESSAGE);
                                    this.state.endTargetPosition = null;
                                    this.state.aimingAtInteractionTarget = false;
                                    this.releaseChestAim();
                                 }
                              }

                              if ((potLimitReached || sandLimitReached) && this.state.endTargetPosition != null && this.isDecoratedPot(this.state.endTargetPosition)) {
                                 this.state.endTargetPosition = null;
                              }

                              if (this.state.endTargetPosition != null && !this.isDecoratedPot(this.state.endTargetPosition) && !this.isBrushableBlock(this.state.endTargetPosition)) {
                                 if (this.state.brushingHeld) {
                                    this.state.brushingHeld = false;
                                    this.setUsingMainHandItem(false);
                                 }

                                 this.state.endTargetPosition = null;
                              }

                              if (this.state.endTargetScanTimer.hasElapsed(FARM_TARGET_SCAN_INTERVAL_MILLIS, true)) {
                                 BlockPos candidateTarget = this.findNearestEndLootTarget(
                                    potLimitReached || sandLimitReached, armoredPlayer, nearbyForeignPlayer
                                 );
                                 if (this.state.endTargetPosition == null) {
                                    this.state.endTargetPosition = candidateTarget;
                                    this.claimTargetForSession(candidateTarget, FARM_NEW_TARGET_CLAIM_MILLIS);
                                    if (this.state.endTargetPosition != null) {
                                       this.state.brushRequiresStandingAbove = false;
                                       this.state.brushRayMissingSinceMillis = 0L;
                                       this.traceLooterMessage(
                                          (this.isBrushableBlock(this.state.endTargetPosition) ? FARM_NEW_BRUSH_TARGET_LABEL : FARM_NEW_POT_TARGET_LABEL)
                                             + this.state.endTargetPosition.getX()
                                             + " "
                                             + this.state.endTargetPosition.getY()
                                             + " "
                                             + this.state.endTargetPosition.getZ()
                                             + " ("
                                             + (this.state.lootedPotCount + 1)
                                             + "/"
                                             + this.getLootedPotsPerSave()
                                             + ")"
                                       );
                                    }
                                 } else if (candidateTarget != null && !candidateTarget.equals(this.state.endTargetPosition) && !this.state.aimingAtInteractionTarget) {
                                    double candidateDistanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(candidateTarget));
                                    double currentTargetDistanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition));
                                    if (candidateDistanceSquared * FARM_TARGET_SWITCH_DISTANCE_MULTIPLIER < currentTargetDistanceSquared) {
                                       this.state.endTargetPosition = candidateTarget;
                                       this.claimTargetForSession(candidateTarget, FARM_CLOSER_TARGET_CLAIM_MILLIS);
                                       this.state.brushRequiresStandingAbove = false;
                                       this.state.brushRayMissingSinceMillis = 0L;
                                       this.state.lastPathRequestedAtMillis = 0L;
                                       this.traceLooterMessage(
                                          "по дороге цель ближе — переключаюсь: "
                                             + (this.isBrushableBlock(candidateTarget) ? FARM_SWITCH_BRUSH_TARGET_LABEL : FARM_SWITCH_POT_TARGET_LABEL)
                                             + candidateTarget.getX()
                                             + " "
                                             + candidateTarget.getY()
                                             + " "
                                             + candidateTarget.getZ()
                                       );
                                    }
                                 }
                              }

                              if (this.state.endTargetPosition != null) {
                                 this.state.lastTraceMessages.remove(FARM_CLEAR_NO_TARGET_TRACE_KEY);
                                 this.state.lastTraceMessages.remove(FARM_CLEAR_EXIT_TRACE_KEY);
                                 double targetDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition)));
                                 boolean brushableTarget = this.isBrushableBlock(this.state.endTargetPosition);
                                 boolean canInteractNow;
                                 if (brushableTarget) {
                                    canInteractNow = mc.player.blockPosition().equals(this.state.endTargetPosition.above())
                                       || !this.state.brushRequiresStandingAbove && mc.player.position().distanceToSqr(Vec3.atCenterOf(this.state.endTargetPosition.above())) <= FARM_BRUSH_FROM_SIDE_DISTANCE_SQUARED;
                                 } else {
                                    canInteractNow = targetDistance <= FARM_POT_INTERACTION_DISTANCE;
                                 }

                                 if (canInteractNow) {
                                    this.state.endTargetStalledSinceMillis = 0L;
                                    if (!this.state.aimingAtInteractionTarget) {
                                       this.cancelAllPathing();
                                       if (MovementDirectionUtils.isMoving()) {
                                          return;
                                       }

                                       this.state.aimingAtInteractionTarget = true;
                                       this.setLooterRotationOwnership(true);
                                    }

                                    boolean standingAboveBrushTarget = brushableTarget && mc.player.blockPosition().equals(this.state.endTargetPosition.above());
                                    Vec3 aimPoint;
                                    if (standingAboveBrushTarget) {
                                       aimPoint = new Vec3(mc.player.getX(), this.state.endTargetPosition.getY() + FARM_BRUSH_STANDING_AIM_HEIGHT, mc.player.getZ());
                                    } else if (brushableTarget) {
                                       aimPoint = new Vec3(this.state.endTargetPosition.getX() + FARM_BRUSH_CENTER_X_OFFSET, this.state.endTargetPosition.getY() + FARM_BRUSH_CENTER_HEIGHT_OFFSET, this.state.endTargetPosition.getZ() + FARM_BRUSH_CENTER_Z_OFFSET);
                                    } else {
                                       aimPoint = Vec3.atCenterOf(this.state.endTargetPosition);
                                    }

                                    float aimAngle = this.rotateTowardTargetPosition(aimPoint);
                                    if (!(aimAngle > FARM_TARGET_MAX_INTERACTION_ANGLE)) {
                                       if (this.isBrushableBlock(this.state.endTargetPosition)) {
                                          BlockHitResult brushRayHit = this.raycastSessionBlocks(FARM_BRUSH_RAYCAST_RANGE);
                                          boolean rayMatchesBrushTarget = brushRayHit != null
                                             && brushRayHit.getBlockPos().equals(this.state.endTargetPosition);
                                          if (!rayMatchesBrushTarget) {
                                             this.setUsingMainHandItem(false);
                                             this.state.brushingHeld = false;
                                             long rayMissingNowMillis = monotonicTimeMillis();
                                             if (this.state.brushRayMissingSinceMillis == 0L) {
                                                this.state.brushRayMissingSinceMillis = rayMissingNowMillis;
                                             }

                                             if (rayMissingNowMillis - this.state.brushRayMissingSinceMillis > FARM_BRUSH_RAY_FORCE_TOP_AFTER_MILLIS && !this.state.brushRequiresStandingAbove) {
                                                this.state.brushRequiresStandingAbove = true;
                                                this.state.aimingAtInteractionTarget = false;
                                                this.releaseChestAim();
                                                this.state.lastPathRequestedAtMillis = 0L;
                                                this.traceLooterMessage(FARM_BRUSH_FORCE_TOP_MESSAGE);
                                             }

                                             if (rayMissingNowMillis - this.state.brushRayMissingSinceMillis > FARM_BRUSH_RAY_MISSING_TIMEOUT_MILLIS) {
                                                this.addBlockTargetCooldown(this.state.endTargetPosition, FARM_BRUSH_RAY_FAILED_COOLDOWN_MILLIS);
                                                this.traceLooterMessage(FARM_BRUSH_RAY_FAILED_MESSAGE);
                                                this.state.endTargetPosition = null;
                                                this.state.brushRequiresStandingAbove = false;
                                                this.state.brushRayMissingSinceMillis = 0L;
                                                this.state.aimingAtInteractionTarget = false;
                                                this.releaseChestAim();
                                             }
                                          } else {
                                             this.state.brushRayMissingSinceMillis = 0L;
                                             if (MovementDirectionUtils.isMoving()) {
                                                this.cancelAllPathing();
                                                if (this.state.brushingHeld) {
                                                   this.state.brushingHeld = false;
                                                   this.setUsingMainHandItem(false);
                                                }
                                             } else if (monotonicTimeMillis() < this.state.farmInteractionCooldownUntilMillis) {
                                                this.setUsingMainHandItem(false);
                                                this.state.brushingHeld = false;
                                                Inventory brushCooldownInventory = mc.player.getInventory();
                                                if (this.isNamedFarmBrush(brushCooldownInventory.getItem(brushCooldownInventory.selected))) {
                                                   this.selectEmptyHotbarSlot();
                                                }
                                             } else {
                                                if (this.ensureHeldStackMatches(this::isNamedFarmBrush)) {
                                                   if (!this.state.brushingHeld) {
                                                      this.state.brushingHeld = true;
                                                      this.state.activeBrushedBlockPosition = this.state.endTargetPosition.immutable();
                                                      this.traceLooterMessage("шуршу кисточкой по песку " + this.state.endTargetPosition.getX() + " " + this.state.endTargetPosition.getY() + " " + this.state.endTargetPosition.getZ());
                                                   }

                                                   this.useHeldItemSafely();
                                                }
                                             }
                                          }
                                       } else if (this.state.phaseActionTimer.hasElapsedRandomized(FARM_POT_HIT_MIN_INTERVAL_MILLIS, FARM_POT_HIT_MAX_INTERVAL_MILLIS)) {
                                          this.traceLooterMessage("бью вазу " + this.state.endTargetPosition.getX() + " " + this.state.endTargetPosition.getY() + " " + this.state.endTargetPosition.getZ());
                                          mc.gameMode.startDestroyBlock(this.state.endTargetPosition, Direction.UP);
                                          mc.player.swing(InteractionHand.MAIN_HAND);
                                          this.state.farmDropCheckPosition = this.state.endTargetPosition.immutable();
                                          this.state.farmDropCheckDeadlineMillis = monotonicTimeMillis() + FARM_POT_DROP_CHECK_DELAY_MILLIS;
                                          this.state.farmInteractionCooldownUntilMillis = monotonicTimeMillis() + FARM_POT_INTERACTION_COOLDOWN_MILLIS;
                                          this.traceLooterMessage(FARM_POT_DROP_WAIT_MESSAGE);
                                          this.state.endTargetPosition = null;
                                          this.state.aimingAtInteractionTarget = false;
                                          this.releaseChestAim();
                                          this.state.phaseActionTimer.reset();
                                       }
                                    }
                                 } else if (targetDistance <= FARM_TARGET_MANUAL_WALK_DISTANCE && !this.isEndDiveForwardBlocked(Vec3.atCenterOf(this.state.endTargetPosition))) {
                                    long approachNowMillis = monotonicTimeMillis();
                                    if (this.state.endTargetStalledSinceMillis == 0L) {
                                       this.state.endTargetStalledSinceMillis = approachNowMillis;
                                    }

                                    if (approachNowMillis - this.state.endTargetStalledSinceMillis > FARM_MANUAL_APPROACH_TIMEOUT_MILLIS) {
                                       this.addBlockTargetCooldown(this.state.endTargetPosition, FARM_MANUAL_APPROACH_FAILED_COOLDOWN_MILLIS);
                                       this.state.endTargetPosition = null;
                                       this.state.endTargetStalledSinceMillis = 0L;
                                       this.stopForwardMovementAndChestAim();
                                       this.traceLooterMessage(FARM_MANUAL_APPROACH_FAILED_MESSAGE);
                                       this.traceInteractionDiagnostics(FARM_MANUAL_APPROACH_DIAGNOSTIC_CAUSE);
                                    } else {
                                       if (!wasForwardWalking) {
                                          this.cancelAllPathing();
                                          this.traceLooterMessage(FARM_MANUAL_APPROACH_STARTED_MESSAGE);
                                       }

                                       this.state.aimingAtInteractionTarget = true;
                                       this.setLooterRotationOwnership(true);
                                       boolean walkAimReady = this.rotateTowardTargetPosition(
                                             new Vec3(this.state.endTargetPosition.getX() + FARM_MANUAL_APPROACH_AIM_X_OFFSET, mc.player.getEyeY() - FARM_MANUAL_APPROACH_EYE_Y_OFFSET, this.state.endTargetPosition.getZ() + FARM_MANUAL_APPROACH_AIM_Z_OFFSET)
                                          )
                                          <= FARM_MANUAL_APPROACH_MAX_ANGLE;
                                       this.state.forwardWalking = walkAimReady;
                                       this.setBaritoneInputForced(Input.MOVE_FORWARD, walkAimReady);
                                    }
                                 } else {
                                    this.state.aimingAtInteractionTarget = false;
                                    this.releaseChestAim();
                                    long pathNowMillis = monotonicTimeMillis();
                                    boolean movementStalled = this.isMovementStalled() && !this.state.waitingForAimStop;
                                    if (movementStalled) {
                                       if (this.state.endTargetStalledSinceMillis == 0L) {
                                          this.state.endTargetStalledSinceMillis = pathNowMillis;
                                       }

                                       if (pathNowMillis - this.state.endTargetStalledSinceMillis > FARM_STALLED_PATH_TIMEOUT_MILLIS) {
                                          this.addBlockTargetCooldown(this.state.endTargetPosition, FARM_STALLED_PATH_COOLDOWN_MILLIS);
                                          this.state.endTargetPosition = null;
                                          this.state.endTargetStalledSinceMillis = 0L;
                                          this.traceLooterMessage(FARM_STALLED_PATH_MESSAGE);
                                          this.traceInteractionDiagnostics(FARM_STALLED_PATH_DIAGNOSTIC_CAUSE);
                                          return;
                                       }
                                    } else {
                                       this.state.endTargetStalledSinceMillis = 0L;
                                    }

                                    if ((pathNowMillis - this.state.lastPathRequestedAtMillis > FARM_TARGET_REPATH_INTERVAL_MILLIS || movementStalled && this.state.phaseActionTimer.hasElapsed(FARM_STALLED_TARGET_REPATH_INTERVAL_MILLIS, true))
                                       && this.requestBaritoneNearPath(
                                          brushableTarget ? this.state.endTargetPosition.above() : this.state.endTargetPosition, brushableTarget ? 0 : 1
                                       )) {
                                       this.state.lastPathRequestedAtMillis = pathNowMillis;
                                    }
                                 }
                              } else if (monotonicTimeMillis() - this.state.endTargetsMissingSinceMillis >= FARM_MISSING_TARGET_WAIT_MILLIS) {
                                 if (this.hasLootToDeposit()) {
                                    this.state.saveRequested = true;
                                 }

                                 if (!ClientWorldUtils.isInCombat() && !this.state.saveRequested && armoredPlayer == null) {
                                    if (this.isCopperMode()) {
                                       BlockPos untimedCopperChest = this.findBestUntimedChestByDirection();
                                       if (untimedCopperChest != null && mc.player.distanceToSqr(Vec3.atCenterOf(untimedCopperChest)) > FARM_COPPER_UNTIMED_CHEST_MIN_DISTANCE_SQUARED
                                          )
                                        {
                                          this.traceChangedMessage(FARM_COPPER_UNTIMED_CHEST_TRACE_KEY, FARM_COPPER_UNTIMED_CHEST_MESSAGE);
                                          long copperPathNowMillis = monotonicTimeMillis();
                                          if (copperPathNowMillis - this.state.lastPathRequestedAtMillis > FARM_COPPER_CHEST_REPATH_INTERVAL_MILLIS
                                             && this.requestBaritoneNearPath(untimedCopperChest, 6)) {
                                             this.state.lastPathRequestedAtMillis = copperPathNowMillis;
                                          }

                                          return;
                                       }

                                       this.state.lastTraceMessages.remove(FARM_CLEAR_COPPER_CHEST_TRACE_KEY);
                                    }

                                    this.traceChangedMessage(FARM_WANDER_NO_TARGET_TRACE_KEY, FARM_WANDER_NO_TARGET_MESSAGE);
                                    boolean retryWanderSoon = this.isMovementStalled() && !this.state.waitingForAimStop;
                                    if (this.state.phaseActionTimer.hasElapsed(retryWanderSoon ? FARM_STALLED_WANDER_INTERVAL_MILLIS : FARM_IDLE_WANDER_INTERVAL_MILLIS, true)) {
                                       double wanderAngle = random.nextDouble() * FARM_IDLE_WANDER_ANGLE_PI * FARM_IDLE_WANDER_FULL_TURN_FACTOR;
                                       BlockPos wanderPosition = this.findNearbyWalkableGroundPosition(
                                          mc.player
                                             .position()
                                             .add(Math.cos(wanderAngle) * FARM_IDLE_WANDER_X_RADIUS, 0.0, Math.sin(wanderAngle) * FARM_IDLE_WANDER_Z_RADIUS)
                                       );
                                       if (wanderPosition != null && this.isWalkableGroundCell(wanderPosition)) {
                                          this.requestBaritoneNearPath(wanderPosition, 1);
                                       }
                                    }
                                 } else {
                                    this.traceChangedMessage(FARM_EXIT_NO_TARGET_TRACE_KEY, FARM_EXIT_NO_TARGET_MESSAGE);
                                    this.state.phase = AutoLooter.Phase.FLEE;
                                    this.state.wanderPathActive = false;
                                    this.state.phaseActionTimer.reset();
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

   private void tickChestStandingPointApproach(BlockPos chestPosition, double chestDistance, long remainingMillis) {
      long nowMillis = monotonicTimeMillis();
      if (this.state.chestStandPosition != null && !this.state.rejectedChestStandPositions.contains(this.state.chestStandPosition)) {
         double standingPointDistance = Math.sqrt(mc.player.position().distanceToSqr(Vec3.atBottomCenterOf(this.state.chestStandPosition)));
         if (standingPointDistance <= CHEST_STAND_ARRIVAL_DISTANCE) {
            this.state.chestStandProgressAtMillis = nowMillis;
         } else {
            if (standingPointDistance < this.state.bestChestStandDistance - CHEST_STAND_PROGRESS_DISTANCE) {
               this.state.bestChestStandDistance = standingPointDistance;
               this.state.chestStandProgressAtMillis = nowMillis;
            } else if (MovementDirectionUtils.isMoving() && !this.isBaritoneCompletelyIdle()) {
               this.state.chestStandProgressAtMillis = nowMillis;
            }

            if (nowMillis - this.state.chestStandProgressAtMillis > CHEST_STAND_NO_PROGRESS_TIMEOUT_MILLIS) {
               this.traceLooterMessage("к точке клика " + formatBlockPosition(this.state.chestStandPosition) + " не пройти — беру другую");
               this.state.rejectedChestStandPositions.add(this.state.chestStandPosition);
               this.state.chestStandPosition = null;
            } else {
               if (!this.isBaritonePathing() && this.state.phaseActionTimer.hasElapsed(CHEST_STAND_REPATH_INTERVAL_MILLIS, true)) {
                  this.requestBaritoneNearPath(this.state.chestStandPosition, 0);
               }
            }
         }
      } else if (nowMillis >= this.state.chestStandSearchNotBeforeMillis) {
         this.state.chestStandPosition = this.findChestStandPosition(chestPosition);
         this.state.bestChestStandDistance = INITIAL_CHEST_STAND_DISTANCE;
         this.state.chestStandProgressAtMillis = nowMillis;
         if (this.state.chestStandPosition == null) {
            this.state.chestStandSearchNotBeforeMillis = nowMillis + CHEST_STAND_SEARCH_RETRY_MILLIS;
            if (remainingMillis != CHEST_STAND_NO_TIMER_SENTINEL) {
               if (!this.state.chestStandingPointFallback && AutoLooterPolicy.isWithinClickReach(chestDistance, CHEST_STAND_FALLBACK_CLICK_DISTANCE)) {
                  this.state.chestStandingPointFallback = true;
                  this.traceLooterMessage("точек клика у сундука нет — кликаю с места, " + String.format(CHEST_STAND_FALLBACK_DISTANCE_FORMAT, chestDistance) + " бл");
                  return;
               }

               this.traceChangedMessage(CHEST_STAND_MISSING_TRACE_KEY, "точек клика у сундука " + formatBlockPosition(chestPosition) + " нет — подхожу к нему самому");
               this.requestBaritoneNearPath(chestPosition, 1);
            } else {
               this.cancelAllPathing();
            }
         } else {
            this.requestBaritoneNearPath(this.state.chestStandPosition, 0);
            if (remainingMillis != CHEST_STAND_NO_TIMER_TRACE_SENTINEL) {
               this.traceLooterMessage(
                  "до нуля "
                     + remainingMillis
                     + " мс — к точке клика "
                     + formatBlockPosition(this.state.chestStandPosition)
                     + " (до сундука "
                     + String.format(CHEST_STAND_APPROACH_DISTANCE_FORMAT, chestDistance)
                     + " бл)"
               );
            }
         }
      }
   }

   private String describeMainHandItem() {
      ItemStack stack = mc.player.getMainHandItem();
      return stack.isEmpty() ? EMPTY_MAIN_HAND_LABEL : BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
   }

   private void traceLooterMessage(String message) {
      sg.ClientTraceLog.logLooter("[" + this.getSessionAccountName() + "] " + message);
      this.getTraceRecorder().recordNote(message);
   }

   private boolean isRequiredSupplyStack(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else {
         return stack.getItem() == Items.GOLDEN_CARROT ? true : this.isSpeedTwoPotion(stack) || this.isInvisibilityPotion(stack);
      }
   }

   private void completeAnarchyTransition(int anarchy, AutoLooter.Phase nextPhase, String targetLabel) {
      this.state.phase = nextPhase;
      this.state.joinCommandSent = false;
      this.state.anarchyTransitionCompletedAtMillis = monotonicTimeMillis();
      if (anarchy == this.getActiveFarmAnarchy()) {
         this.state.supplyReconnectAttempted = false;
      }

      this.state.phaseActionTimer.reset();
      this.state.environmentCheckTimer.reset();
      if (nextPhase == AutoLooter.Phase.RESTOCK) {
         this.state.supplyContainerPosition = null;
         this.state.supplyOpenAttempts = 0;
         this.state.supplyOpenAttemptsStartedAtMillis = 0L;
         this.state.speedRestockExhausted = false;
         this.state.invisibilityRestockExhausted = false;
         this.state.foodRestockExhausted = false;
         this.state.storageSearchTimer.reset();
      }

      if (nextPhase == AutoLooter.Phase.DEPOSIT) {
         this.state.lootDepositChestPosition = null;
         this.state.depositOpenAttempts = 0;
         this.state.storageSearchTimer.reset();
      }

      if (nextPhase == AutoLooter.Phase.RESTOCK || nextPhase == AutoLooter.Phase.DEPOSIT) {
         this.rotateFarmAfterSave();
      }

      if (nextPhase == AutoLooter.Phase.DRINK) {
         this.state.drinkStartedAtMillis = monotonicTimeMillis();
      }

      if (nextPhase == AutoLooter.Phase.CHECK || nextPhase == AutoLooter.Phase.DRINK) {
         this.state.drinkHomeCommandAttempts = 0;
         this.state.drinkHomeCommandSentAtMillis = 0L;
      }

      this.traceLooterMessage("на анке " + targetLabel + " " + anarchy);
   }

   private boolean handleUnexpectedEndSurfaceHeight() {
      if (!this.isEndMode() || !this.isInEndEnvironment()) {
         return false;
      }

      if (this.state.phase != AutoLooter.Phase.END_RUN && this.state.phase != AutoLooter.Phase.END_DIVE) {
         if (mc.player.getY() <= UNEXPECTED_END_SURFACE_HEIGHT) {
            return false;
         }

         if (this.state.forwardWalking) {
            this.state.forwardWalking = false;
            this.setBaritoneInputForced(Input.MOVE_FORWARD, false);
         }

         if (this.state.brushingHeld) {
            this.state.brushingHeld = false;
            this.setUsingMainHandItem(false);
         }

         this.releaseChestAim();
         this.setLooterRotationOwnership(false);
         this.cancelAllPathing();
         this.state.endTargetPosition = null;
         this.state.endTargetStalledSinceMillis = 0L;
         this.state.trackedGroundDropEntityId = -1;
         this.traceLooterMessage("оказался наверху (y=" + (int)mc.player.getY() + " > 71) в фазе " + this.state.phase + " — бросаю дела, иду к центру и прыгаю в дыру");
         this.state.phase = AutoLooter.Phase.END_RUN;
         this.state.phaseActionTimer.reset();
         return true;
      } else {
         return false;
      }
   }

   private BlockPos findReadyChestDetourBeforeRace(BlockPos raceChestPosition, long remainingMillis) {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestPosition = null;
      double bestDistance = INITIAL_READY_CHEST_DETOUR_DISTANCE;
      Vec3 raceChestCenter = Vec3.atCenterOf(raceChestPosition);

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         BlockPos position = entry.getKey();
         if (!position.equals(raceChestPosition)
            && AutoLooterPolicy.isReadyObservationRecent(chestInfo.readyObservedAtMillis, nowMillis)
            && chestInfo.readyAtMillis <= nowMillis
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.lootedChestPositions.contains(position)
            && !this.isChestCovered(position)
            && !this.isClaimedByAnotherSession(position)
            && AutoLooterPolicy.isNearbyHeight(mc.player.getBlockY(), position.getY())) {
            double outboundDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(position)));
            if (!(outboundDistance > READY_CHEST_DETOUR_MAX_DISTANCE)) {
               double returnDistance = Math.sqrt(Vec3.atCenterOf(position).distanceToSqr(raceChestCenter));
               double detourSeconds = (outboundDistance + returnDistance) * READY_CHEST_DETOUR_SECONDS_FACTOR / READY_CHEST_DETOUR_BLOCKS_PER_SECOND + READY_CHEST_DETOUR_INTERACTION_SECONDS;
               if (!(detourSeconds * READY_CHEST_DETOUR_MILLIS_PER_SECOND > remainingMillis - READY_CHEST_DETOUR_SAFETY_MILLIS) && outboundDistance < bestDistance) {
                  bestDistance = outboundDistance;
                  bestPosition = position;
               }
            }
         }
      }

      return bestPosition;
   }

   private boolean isChestReadyAfterNearbyDwell(AutoLooter.ChestInfo chestInfo, double distanceSquared, long nowMillis) {
      return distanceSquared <= READY_CHEST_DWELL_MAX_DISTANCE_SQUARED
         && chestInfo.nearChestSinceMillis != 0L
         && nowMillis - chestInfo.nearChestSinceMillis >= READY_CHEST_DWELL_MIN_MILLIS
         && (chestInfo.lastTimerSeenAtMillis == 0L || nowMillis - chestInfo.lastTimerSeenAtMillis >= READY_CHEST_TIMER_MESSAGE_MIN_AGE_MILLIS);
   }

   private void tickFleeAndCombatWait() {
      this.scanChestTimerNameplates();
      this.releaseExpiredAimStop();
      this.tickStuckMovement();
      long nowMillis = monotonicTimeMillis();
      if (this.state.lastFleeTickAtMillis != 0L && nowMillis - this.state.lastFleeTickAtMillis > FLEE_TICK_PAUSE_THRESHOLD_MILLIS && this.state.wanderTargetStartedAtMillis != 0L) {
         this.state.wanderTargetStartedAtMillis = Math.min(nowMillis, this.state.wanderTargetStartedAtMillis + (nowMillis - this.state.lastFleeTickAtMillis));
         this.state.progressTrackedWanderPosition = null;
      }

      this.state.lastFleeTickAtMillis = nowMillis;
      if (this.hasForeignPlayerWithin(FLEE_EFFECT_REFRESH_WINDOW_SECONDS)) {
         if (!this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion)) {
            if (this.ensureHeldStackMatches(this::isSpeedTwoPotion)) {
               this.useHeldItemSafely();
            }
         } else if (!this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion)) {
            if (this.ensureHeldStackMatches(this::isInvisibilityPotion)) {
               this.useHeldItemSafely();
            }
         } else if (!mc.player.isUsingItem()) {
            this.setUsingMainHandItem(false);
         }
      } else if (this.needsFoodOrHealing() && !this.shouldDelayEatingForChest() && sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT)) {
         if (this.ensureGoldenCarrotHeld()) {
            this.useHeldItemSafely();
         }
      } else if (!mc.player.isUsingItem()) {
         this.setUsingMainHandItem(false);
         if (this.moveGlassBottleOutOfHotbar()) {
            return;
         }

         this.freeMainHandIntoInventory();
      }

      if (this.isCombatFreeAndSettled()) {
         long settledNowMillis = monotonicTimeMillis();
         if (this.state.fleeTrashStopStartedAtMillis == 0L && !this.hasDiscardableInventoryStacks()) {
            this.rememberEffectRemainingSeconds();
            if (!this.state.saveRequested) {
               this.state.needsSpeedRestock = this.state.rememberedSpeedRemainingSeconds >= 0L && this.state.rememberedSpeedRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isSpeedTwoPotion);
               this.state.needsInvisibilityRestock = this.state.rememberedInvisibilityRemainingSeconds >= 0L && this.state.rememberedInvisibilityRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isInvisibilityPotion);
               this.state.needsFoodRestock = sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
            }

            if (!this.needsSupplyRestock()) {
               this.state.phase = AutoLooter.Phase.CHECK;
               this.state.phaseActionTimer.reset();
               this.traceLooterMessage(FLEE_READY_WITHOUT_RESTOCK_MESSAGE);
            } else {
               this.state.phase = AutoLooter.Phase.SAVE;
               this.state.joinCommandSent = false;
               this.state.phaseActionTimer.reset();
               this.traceLooterMessage(FLEE_SAVE_RESTOCK_MESSAGE);
            }
         } else if (this.state.fleeTrashStopStartedAtMillis == 0L) {
            if (this.isThreatTooCloseForChestLoot()) {
               this.tryEmergencySaveWhileMoving(FLEE_TRASH_THREAT_LABEL, true);
               if (this.state.phase == AutoLooter.Phase.SAVE) {
                  return;
               }
            }

            this.state.fleeTrashStopStartedAtMillis = settledNowMillis;
            this.cancelAllPathing();
            this.traceLooterMessage(FLEE_STOP_FOR_TRASH_MESSAGE);
         } else if (this.state.fleeTrashDiscardedAtMillis == 0L) {
            if (MovementDirectionUtils.isMoving()) {
               this.state.fleeTrashStationarySinceMillis = 0L;
               this.cancelAllPathing();
            } else {
               if (this.state.fleeTrashStationarySinceMillis == 0L) {
                  this.state.fleeTrashStationarySinceMillis = settledNowMillis;
               }

               if (settledNowMillis - this.state.fleeTrashStationarySinceMillis >= FLEE_TRASH_STATIONARY_MILLIS) {
                  this.state.fleeTrashDiscardedAtMillis = settledNowMillis;
                  this.discardUnselectedInventoryStacks();
               }
            }
         } else if (settledNowMillis - this.state.fleeTrashDiscardedAtMillis >= randomTriangularMillis(FLEE_POST_TRASH_DELAY_MIN_MILLIS, FLEE_POST_TRASH_DELAY_MAX_MILLIS)) {
            this.state.fleeTrashStopStartedAtMillis = 0L;
            this.state.fleeTrashDiscardedAtMillis = 0L;
            this.state.fleeTrashStationarySinceMillis = 0L;
            this.rememberEffectRemainingSeconds();
            if (!this.state.saveRequested) {
               this.state.needsSpeedRestock = this.state.rememberedSpeedRemainingSeconds >= 0L && this.state.rememberedSpeedRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isSpeedTwoPotion);
               this.state.needsInvisibilityRestock = this.state.rememberedInvisibilityRemainingSeconds >= 0L && this.state.rememberedInvisibilityRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isInvisibilityPotion);
               this.state.needsFoodRestock = sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
            }

            if (!this.needsSupplyRestock()) {
               this.state.phase = AutoLooter.Phase.CHECK;
               this.state.phaseActionTimer.reset();
               this.traceLooterMessage(FLEE_CHECK_AFTER_TRASH_MESSAGE);
            } else {
               this.state.phase = AutoLooter.Phase.SAVE;
               this.state.joinCommandSent = false;
               this.state.phaseActionTimer.reset();
               this.traceLooterMessage(FLEE_SAVE_AFTER_TRASH_MESSAGE);
            }
         }
      } else {
         this.state.fleeTrashStopStartedAtMillis = 0L;
         this.state.fleeTrashDiscardedAtMillis = 0L;
         this.state.fleeTrashStationarySinceMillis = 0L;
         if (!this.tryLootChestWhileCombatActive()) {
            if ((this.isEndMode() && this.isInEndEnvironment() || this.isCopperMode()) && !this.state.endTripLimitReached && this.state.endTargetScanTimer.hasElapsed(FLEE_END_TARGET_RETRY_MILLIS, true)) {
               BlockPos endTargetPosition = this.findNearestEndLootTarget(
                  this.state.lootedPotCount >= this.getLootedPotsPerSave() || this.state.brushedSandCount >= this.getBrushedSandPerSave(), this.findNearestArmoredForeignPlayer(FLEE_END_NEAR_PLAYER_RADIUS), this.findNearestArmedForeignPlayer(FLEE_END_ARMED_PLAYER_RADIUS)
               );
               if (endTargetPosition != null) {
                  this.state.phase = AutoLooter.Phase.END_POTS;
                  this.state.endTargetsMissingSinceMillis = monotonicTimeMillis();
                  this.state.endTargetPosition = null;
                  this.state.wanderPathActive = false;
                  this.state.phaseActionTimer.reset();
                  this.traceLooterMessage(FLEE_RESUME_END_FARM_MESSAGE);
                  return;
               }
            }

            boolean movementStalled = this.isMovementStalled() && !this.state.waitingForAimStop;
            if (this.state.wanderPathActive && this.state.wanderTargetPosition != null) {
               double wanderDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.wanderTargetPosition)));
               boolean targetThreatened = this.hasPlayerOrWardenNearPosition(this.state.wanderTargetPosition, FLEE_WANDER_THREAT_RADIUS);
               AutoLooter.ChestInfo wanderChestInfo = this.state.chestInfos.get(this.state.wanderTargetPosition);
               boolean knownTimerDiscovered = AutoLooterPolicy.isChestOpeningPending(
                  this.state.wanderUntimedChestTarget, wanderChestInfo != null ? wanderChestInfo.readyAtMillis : 0L, monotonicTimeMillis()
               );
               if (this.state.wanderStaleTimerTarget
                  && wanderChestInfo != null
                  && wanderChestInfo.lastTimerSeenAtMillis != 0L
                  && monotonicTimeMillis() - wanderChestInfo.lastTimerSeenAtMillis < FLEE_RECENT_TIMER_MESSAGE_MILLIS) {
                  knownTimerDiscovered = true;
               }

               boolean readyObserved = !knownTimerDiscovered
                  && this.state.wanderUntimedChestTarget
                  && wanderChestInfo != null
                  && AutoLooterPolicy.isReadyObservationRecent(wanderChestInfo.readyObservedAtMillis, monotonicTimeMillis());
               boolean arrived = mc.player.blockPosition().distSqr(this.state.wanderTargetPosition) <= (long)this.state.wanderTargetRadius * this.state.wanderTargetRadius;
               if (!knownTimerDiscovered
                  && !readyObserved
                  && (this.state.wanderUntimedChestTarget || this.state.wanderStaleTimerTarget)
                  && arrived
                  && !targetThreatened) {
                  long arrivalNowMillis = monotonicTimeMillis();
                  if (this.state.wanderTargetArrivalAtMillis == 0L) {
                     this.state.wanderTargetArrivalAtMillis = arrivalNowMillis;
                  }

                  if (arrivalNowMillis - this.state.wanderTargetArrivalAtMillis < FLEE_UNTIMED_CHEST_DWELL_MILLIS) {
                     return;
                  }

                  if (this.state.wanderTargetRadius > 3 && this.requestBaritoneNearPath(this.state.wanderTargetPosition, 3)) {
                     this.traceLooterMessage("у сундука " + formatBlockPosition(this.state.wanderTargetPosition) + " ни таблички, ни «готов» — подхожу ближе");
                     this.state.wanderTargetRadius = 3;
                     this.state.wanderTargetArrivalAtMillis = 0L;
                     this.state.wanderTargetStartedAtMillis = arrivalNowMillis;
                     return;
                  }
               } else if (!arrived) {
                  this.state.wanderTargetArrivalAtMillis = 0L;
               }

               if (!arrived
                  && !knownTimerDiscovered
                  && !readyObserved
                  && !targetThreatened
                  && this.isBaritoneCompletelyIdle()
                  && !mc.player.isUsingItem()
                  && System.currentTimeMillis() - this.state.lastPeriodicPathCancelWallMillis > FLEE_PATH_CANCEL_RETRY_DELAY_MILLIS
                  && monotonicTimeMillis() - this.state.lastWanderPathRetryAtMillis > FLEE_WANDER_REPATH_INTERVAL_MILLIS
                  && this.requestBaritoneNearPath(this.state.wanderTargetPosition, this.state.wanderTargetRadius)) {
                  this.state.lastWanderPathRetryAtMillis = monotonicTimeMillis();
                  return;
               }

               if (knownTimerDiscovered) {
                  this.traceLooterMessage("сундук " + formatBlockPosition(this.state.wanderTargetPosition) + " оказался с таймером — вопрос снят, ищу другую цель");
               } else if (readyObserved) {
                  this.traceLooterMessage("сундук " + formatBlockPosition(this.state.wanderTargetPosition) + " готов — узнал, иду дальше");
               } else {
                  if (!AutoLooterPolicy.canAbandonApproach(
                     monotonicTimeMillis() - this.state.wanderTargetStartedAtMillis,
                     wanderDistance,
                     movementStalled,
                     targetThreatened,
                     this.state.wanderTargetBudgetMillis > 0L ? this.state.wanderTargetBudgetMillis : FLEE_DEFAULT_WANDER_BUDGET_MILLIS,
                     this.getWanderNoProgressMillis(wanderDistance)
                  )) {
                     return;
                  }

                  if (targetThreatened) {
                     this.traceLooterMessage("к точке отхода " + formatBlockPosition(this.state.wanderTargetPosition) + " подошли — беру другую");
                  } else if (wanderChestInfo != null && wanderDistance > FLEE_FAILED_CHEST_DISTANCE) {
                     this.state.chestWanderBlacklist.put(this.state.wanderTargetPosition, monotonicTimeMillis() + FLEE_FAILED_CHEST_BLACKLIST_MILLIS);
                     this.traceLooterMessage(
                        "до сундука "
                           + formatBlockPosition(this.state.wanderTargetPosition)
                           + " в отходе не дошёл ("
                           + (
                              movementStalled
                                 ? "стою в " + (int)wanderDistance + " бл"
                                 : "за " + (monotonicTimeMillis() - this.state.wanderTargetStartedAtMillis) / FLEE_TRACE_MILLIS_PER_SECOND + " с, осталось " + (int)wanderDistance + " бл"
                           )
                           + ") — придержу на 30 сек"
                     );
                  }
               }
            } else if (this.state.wanderPathActive && !this.state.phaseActionTimer.hasElapsed(FLEE_PATHLESS_WANDER_DELAY_MILLIS, true)) {
               return;
            }

            long choiceNowMillis = monotonicTimeMillis();
            this.state.chestWanderBlacklist.values().removeIf(expiresAtMillis -> expiresAtMillis < choiceNowMillis);
            BlockPos chosenTarget = null;
            BlockPos untimedChestTarget = null;
            BlockPos staleTimerTarget = null;
            BlockPos readyChestTarget = null;
            BlockPos aroundReadyTarget = null;
            BlockPos recentlyReadyPosition = this.hasCloseLootThreat() ? null : this.findBestRecentlyReadyChestWithin(FLEE_READY_CHEST_RADIUS);
            if (recentlyReadyPosition != null && this.hasRemainingChestLootCapacity() && this.canSpendTimeOnChest(this.estimateTravelSeconds(recentlyReadyPosition))) {
               readyChestTarget = recentlyReadyPosition;
               chosenTarget = readyChestTarget;
               this.traceChangedMessage(FLEE_READY_CHEST_TRACE_KEY, "в кт иду к готовому " + formatBlockPosition(readyChestTarget) + " — он важнее чужих времён");
            } else if (recentlyReadyPosition != null) {
               long combatRemainingMillis = ClientWorldUtils.getCombatRemainingSeconds() * FLEE_COMBAT_MILLIS_PER_SECOND;
               if (AutoLooterPolicy.shouldCircleReadyChest(Math.sqrt(this.horizontalDistanceSquaredToBlockCenter(recentlyReadyPosition)), combatRemainingMillis)) {
                  aroundReadyTarget = this.findSafestRandomPositionAround(recentlyReadyPosition, FLEE_NEAR_READY_MIN_RADIUS, FLEE_NEAR_READY_MAX_RADIUS);
                  chosenTarget = aroundReadyTarget != null ? aroundReadyTarget : recentlyReadyPosition;
                  this.traceChangedMessage(FLEE_NEAR_READY_TRACE_KEY, "лимит в кт выбран — держусь у готового " + formatBlockPosition(recentlyReadyPosition) + ", хожу рядом");
               } else {
                  double surroundingRadius = AutoLooterPolicy.getCombatWaitDistance(combatRemainingMillis);
                  untimedChestTarget = this.findNearestUntimedChestAround(recentlyReadyPosition, surroundingRadius);
                  if (untimedChestTarget == null) {
                     aroundReadyTarget = this.findSafestRandomPositionAround(recentlyReadyPosition, FLEE_EMPTY_SCAN_MIN_WANDER_RADIUS, FLEE_EMPTY_SCAN_MAX_WANDER_RADIUS);
                  }

                  chosenTarget = untimedChestTarget != null ? untimedChestTarget : aroundReadyTarget;
                  if (chosenTarget != null) {
                     this.traceChangedMessage(
                        FLEE_SURROUNDING_TIMER_SCAN_TRACE_KEY,
                        "лимит в кт выбран — "
                           + (
                              untimedChestTarget != null
                                 ? "читаю время в "
                                    + (int)surroundingRadius
                                    + " бл от готового "
                                    + formatBlockPosition(recentlyReadyPosition)
                                    + ": иду к "
                                    + formatBlockPosition(untimedChestTarget)
                                 : "читать нечего, хожу у готового " + formatBlockPosition(recentlyReadyPosition) + " подальше от угроз"
                           )
                     );
                  }
               }
            } else if (!this.hasCloseLootThreat()) {
               untimedChestTarget = this.findBestForwardUnconfirmedChestWithin(FLEE_FORWARD_UNTIMED_SCAN_RADIUS);
               if (untimedChestTarget == null) {
                  untimedChestTarget = this.findNearestUnconfirmedUntimedChestWithin(FLEE_FALLBACK_UNTIMED_SCAN_RADIUS);
               }

               staleTimerTarget = untimedChestTarget == null ? this.findStalestChestTimerWithin(FLEE_STALE_TIMER_SCAN_RADIUS) : null;
               chosenTarget = untimedChestTarget != null ? untimedChestTarget : staleTimerTarget;
               if (chosenTarget != null) {
                  this.traceChangedMessage(FLEE_UNTIMED_CHEST_TRACE_KEY, "в кт никого рядом — вместо кругов иду к " + formatBlockPosition(chosenTarget));
               }
            } else {
               this.state.lastTraceMessages.remove(FLEE_SUPPRESSED_UNTIMED_TRACE_KEY);
            }

            BlockPos opportunisticChestPosition = chosenTarget == null && this.hasRemainingChestLootCapacity() ? this.findOpportunisticChestWithin(FLEE_OPPORTUNISTIC_CHEST_RADIUS) : null;
            BlockPos nextWanderPosition = chosenTarget != null
               ? chosenTarget
               : (opportunisticChestPosition != null ? opportunisticChestPosition : this.chooseThreatAvoidingWanderPosition());
            if (opportunisticChestPosition != null) {
               this.traceChangedMessage(
                  FLEE_OPPORTUNISTIC_CHEST_TRACE_KEY,
                  "в кт иду проверять сундук " + formatBlockPosition(opportunisticChestPosition) + " — тега не видно, но с такой дали его и не видно"
               );
            }

            if (nextWanderPosition == null) {
               double fallbackAngle = random.nextDouble() * FLEE_FALLBACK_ANGLE_PI * FLEE_FALLBACK_FULL_TURN_FACTOR;
               nextWanderPosition = this.findNearbyWalkableGroundPosition(
                  mc.player.position().add(Math.cos(fallbackAngle) * FLEE_FALLBACK_X_RADIUS, 0.0, Math.sin(fallbackAngle) * FLEE_FALLBACK_Z_RADIUS)
               );
            }

            int pathRadius = nextWanderPosition == null
                  || !nextWanderPosition.equals(untimedChestTarget) && !nextWanderPosition.equals(staleTimerTarget)
               ? 3
               : Math.max(3, AutoLooterPolicy.getApproachRadiusForHeight(nextWanderPosition.getY() - mc.player.getBlockY()));
            this.state.wanderPathActive = this.requestBaritoneNearPath(nextWanderPosition, pathRadius);
            this.state.wanderTargetRadius = pathRadius;
            this.state.wanderTargetArrivalAtMillis = 0L;
            this.state.wanderTargetPosition = this.state.wanderPathActive ? nextWanderPosition : null;
            this.state.wanderUntimedChestTarget = this.state.wanderPathActive
               && nextWanderPosition != null
               && (nextWanderPosition.equals(untimedChestTarget) || nextWanderPosition.equals(opportunisticChestPosition));
            this.state.wanderStaleTimerTarget = this.state.wanderPathActive && nextWanderPosition != null && nextWanderPosition.equals(staleTimerTarget);
            this.state.wanderReadyChestTarget = this.state.wanderPathActive && nextWanderPosition != null && nextWanderPosition.equals(readyChestTarget);
            this.state.wanderTargetStartedAtMillis = monotonicTimeMillis();
            this.state.wanderTargetBudgetMillis = nextWanderPosition == null || !this.state.wanderUntimedChestTarget && !this.state.wanderStaleTimerTarget && !this.state.wanderReadyChestTarget
               ? 0L
               : AutoLooterPolicy.getApproachTimeout(Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(nextWanderPosition))));
            this.traceChangedMessage(FLEE_WANDER_TRACE_KEY, FLEE_WANDER_MESSAGE);
         }
      }
   }

   private boolean isChestWithinInteractionReach(BlockPos chestPosition, double distance) {
      return distance <= CHEST_UNCONDITIONAL_REACH_DISTANCE ? true : mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(chestPosition)) <= CHEST_EYE_REACH_DISTANCE_SQUARED;
   }

   private void sendTrackedCommand(String command) {
      if (mc.player != null && mc.player.connection != null) {
         this.getTraceRecorder().recordAction(TRACKED_COMMAND_TRACE_CHANNEL, "/" + command);
         mc.player.connection.sendCommand(command);
      }
   }

   private boolean requestThreatRunAway(
      List<BlockPos> threatPositions,
      double nearestThreatDistance,
      BlockPos nearestThreatPosition,
      BlockPos nearestWardenPosition,
      long nowMillis
   ) {
      IBaritone baritone = this.getSessionBaritone();
      if (baritone == null) {
         return false;
      }

      boolean newFleeRun = this.state.runAwayThreatPosition == null || nowMillis - this.state.runAwayPathRequestedAtMillis > RUN_AWAY_NEW_GOAL_INTERVAL_MILLIS;
      boolean threatMoved = !newFleeRun && this.state.runAwayThreatPosition.distSqr(nearestThreatPosition) > RUN_AWAY_THREAT_MOVED_DISTANCE_SQUARED;
      boolean repathIntervalElapsed = !newFleeRun && nowMillis - this.state.runAwayPathRequestedAtMillis > RUN_AWAY_REPATH_INTERVAL_MILLIS;
      boolean failedPath = !newFleeRun
         && AutoLooterPolicy.shouldRetryStalledPath(nowMillis - this.state.runAwayPathRequestedAtMillis, !this.isBaritoneCompletelyIdle(), MovementDirectionUtils.isMoving());
      if (failedPath && ++this.state.runAwayFailedPathCount >= 2) {
         this.state.runAwayFailedPathCount = 0;
         this.state.runAwayThreatPosition = null;
         this.state.threatFleeRepathNotBeforeMillis = nowMillis + RUN_AWAY_FAILED_PATH_FALLBACK_MILLIS;
         this.traceLooterMessage(RUN_AWAY_FAILED_PATH_MESSAGE);
         return false;
      }

      if (!newFleeRun && this.state.runAwayOrigin != null && nearestWardenPosition != null && nowMillis - this.state.runAwayPathRequestedAtMillis > RUN_AWAY_DIRECTION_CHECK_DELAY_MILLIS) {
         Vec3 currentPosition = mc.player.position();
         Vec3 wardenPosition = Vec3.atCenterOf(nearestWardenPosition);
         double progressTowardWarden = AutoLooterPolicy.projectMovementTowardThreat(
            currentPosition.x - this.state.runAwayOrigin.x,
            currentPosition.z - this.state.runAwayOrigin.z,
            wardenPosition.x - this.state.runAwayOrigin.x,
            wardenPosition.z - this.state.runAwayOrigin.z
         );
         if (progressTowardWarden > RUN_AWAY_TOWARD_WARDEN_THRESHOLD) {
            this.traceLooterMessage("побег прочь ведёт к угрозе (" + String.format(RUN_AWAY_PROGRESS_DISTANCE_FORMAT, progressTowardWarden) + " бл к ней) — бегу к точке прочь");
            this.state.runAwayFailedPathCount = 0;
            this.state.runAwayThreatPosition = null;
            this.state.runAwayOrigin = null;
            this.state.threatFleeRepathNotBeforeMillis = nowMillis + RUN_AWAY_WRONG_DIRECTION_FALLBACK_MILLIS;
            this.state.threatEscapePosition = null;
            return false;
         }
      }

      if (!newFleeRun && !threatMoved && !repathIntervalElapsed && !failedPath) {
         return true;
      }

      if (this.hasActiveSmoothRotation()) {
         return true;
      }

      double fleeRadius = AutoLooterPolicy.getFleeDistance(nearestThreatDistance);
      final double negativeHeuristicMagnitude = GoalXZ.calculate(fleeRadius, 0.0);
      this.configureLooterBaritoneSettings();

      try {
         GoalRunAway goal = new GoalRunAway(fleeRadius, threatPositions.toArray(new BlockPos[0])) {
            @Override
            public double heuristic() {
               return -negativeHeuristicMagnitude;
            }
         };
         baritone.getCustomGoalProcess().setGoalAndPath(goal);
         this.state.requestedPathGoal = goal;
         this.cancelMismatchedActivePath();
      } catch (Throwable pathRequestFailure) {
         this.traceLooterMessage("не смог поставить побег: " + pathRequestFailure);
         return false;
      }

      if (newFleeRun) {
         this.traceLooterMessage(
            "бегу прочь от угрозы в "
               + (int)nearestThreatDistance
               + " бл — ищу путь, где до неё "
               + (int)fleeRadius
               + " бл"
               + (threatPositions.size() > 1 ? " (угроз " + threatPositions.size() + ")" : "")
         );
      }

      if (!failedPath) {
         this.state.runAwayFailedPathCount = 0;
      }

      this.state.runAwayThreatPosition = nearestThreatPosition;
      this.state.runAwayPathRequestedAtMillis = nowMillis;
      this.state.runAwayOrigin = mc.player.position();
      this.state.threatEscapePosition = null;
      return true;
   }

   private boolean tryWaitInHubForEarliestChest() {
      long nowMillis = monotonicTimeMillis();
      BlockPos earliestChestPosition = null;
      long earliestReadyAtMillis = INITIAL_HUB_WAIT_READY_AT_MILLIS;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         if (chestInfo.readyAtMillis > nowMillis
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.lootedChestPositions.contains(entry.getKey())
            && !this.isChestCovered(entry.getKey())
            && chestInfo.readyAtMillis < earliestReadyAtMillis) {
            earliestReadyAtMillis = chestInfo.readyAtMillis;
            earliestChestPosition = entry.getKey();
         }
      }

      if (earliestChestPosition == null) {
         return false;
      }

      if (!AutoLooterPolicy.canScheduleHubBreak(this.state.loadedChunkCountStable, nowMillis - this.state.lastChestDiscoveredAtMillis, nowMillis - this.state.anarchyTransitionCompletedAtMillis)) {
         return false;
      }

      long travelMillis = (long)(this.estimateTravelSeconds(earliestChestPosition) * HUB_WAIT_TRAVEL_MILLIS_PER_SECOND);
      if (!AutoLooterPolicy.canWaitInHubForOpening(nowMillis, earliestReadyAtMillis, travelMillis, this.isCombatFreeAndSettled(), this.state.saveRequested || this.state.carryingValuableLoot)) {
         return false;
      }

      this.state.hubReturnAtMillis = AutoLooterPolicy.getHubReturnDeadline(earliestReadyAtMillis, travelMillis);
      this.state.hubWaitChestReadyAtMillis = earliestReadyAtMillis;
      this.state.hubWaitChestPosition = earliestChestPosition;
      this.state.hubCommandAttempts = 0;
      this.cancelAllPathing();
      this.state.phase = AutoLooter.Phase.HUB;
      this.state.phaseActionTimer.reset();
      this.sendTrackedCommand(HUB_WAIT_COMMAND);
      this.traceLooterMessage(
         "все таймеры известны ("
            + this.state.chestInfos.size()
            + " сундуков), первым откроется "
            + formatBlockPosition(earliestChestPosition)
            + " через "
            + (earliestReadyAtMillis - nowMillis) / HUB_WAIT_TRACE_MILLIS_PER_SECOND
            + " сек — жду в хабе, выйду за "
            + (earliestReadyAtMillis - this.state.hubReturnAtMillis) / HUB_DEPARTURE_TRACE_MILLIS_PER_SECOND
            + " сек до открытия"
      );
      return true;
   }

   private boolean isLookRayClear(double distance) {
      Vec3 eyePosition = mc.player.getEyePosition();
      Vec3 rayEnd = eyePosition.add(mc.player.getLookAngle().scale(distance));
      BlockHitResult hit = mc.level
         .clip(new ClipContext(eyePosition, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
      return hit.getType() == HitResult.Type.MISS;
   }

   private boolean isNearCurrentAnarchyFarmSpot() {
      if (mc.player == null) {
         return false;
      }

      int anarchy = this.getCurrentAnarchy();
      BlockPos farmSpot = anarchy > 0 ? this.state.farmSpotsByAnarchy.get(anarchy) : null;
      return farmSpot != null
         && this.horizontalDistanceSquaredToBlockCenter(farmSpot) <= FARM_SPOT_NEAR_DISTANCE_SQUARED
         && Math.abs(mc.player.getY() - farmSpot.getY()) <= FARM_SPOT_NEAR_HEIGHT;
   }

   String getTraceAccountName() {
      return this.getSessionAccountName();
   }

   private void rememberEffectRemainingSeconds() {
      MobEffectInstance speedEffect = mc.player.getEffect(MobEffects.MOVEMENT_SPEED);
      MobEffectInstance invisibilityEffect = mc.player.getEffect(MobEffects.INVISIBILITY);
      this.state.rememberedSpeedRemainingSeconds = speedEffect == null
         ? 0L
         : (speedEffect.getDuration() < 0 ? INFINITE_REMEMBERED_SPEED_SECONDS : speedEffect.getDuration() / 20);
      this.state.rememberedInvisibilityRemainingSeconds = invisibilityEffect == null
         ? 0L
         : (invisibilityEffect.getDuration() < 0 ? INFINITE_REMEMBERED_INVISIBILITY_SECONDS : invisibilityEffect.getDuration() / 20);
      if (mc.player.hasEffect(MobEffects.GLOWING)) {
         this.state.rememberedInvisibilityRemainingSeconds = GLOWING_INVISIBILITY_SENTINEL_SECONDS;
      }

      this.traceLooterMessage("запомнил бафы: скорость " + this.state.rememberedSpeedRemainingSeconds + " сек, невидимость " + this.state.rememberedInvisibilityRemainingSeconds + " сек");
   }

   private double nearestForeignPlayerDistance() {
      double nearestDistance = INITIAL_NEAREST_FOREIGN_PLAYER_DISTANCE;

      for (AbstractClientPlayer player : mc.level.players()) {
         if (player != mc.player
            && !this.isManagedBotPlayer(player)
            && player.isAlive()
            && !player.isSpectator()) {
            nearestDistance = Math.min(nearestDistance, player.distanceTo(mc.player));
         }
      }

      return nearestDistance;
   }

   String getTraceMainHandItemId() {
      return this.describeMainHandItem();
   }

   private boolean hasRemainingChestLootCapacity() {
      return AutoLooterPolicy.isWithinLootCountReserve(this.state.lootedChestCount, this.getChestsPerSave());
   }

   private double[] scanNearestWardenThreat() {
      double nearestDistanceSquared = NO_WARDEN_THREAT_DISTANCE_SQUARED;
      int angerLevel = 0;
      boolean approachingFromFar = false;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof Warden warden) {
            double distanceSquared = mc.player.distanceToSqr(warden);
            boolean approachingThreat = AutoLooterPolicy.isAngryWardenInSonicRange(
               Math.sqrt(distanceSquared),
               warden.getClientAngerLevel(),
               this.getRecentEntityApproachDistance(warden, Math.sqrt(distanceSquared))
            );
            boolean withinThreatRange = distanceSquared <= WARDEN_CLOSE_THREAT_DISTANCE_SQUARED
               || warden.getClientAngerLevel() > 0 && distanceSquared <= WARDEN_ANGRY_THREAT_DISTANCE_SQUARED
               || approachingThreat;
            if (withinThreatRange && (nearestDistanceSquared < 0.0 || distanceSquared < nearestDistanceSquared)) {
               nearestDistanceSquared = distanceSquared;
               angerLevel = warden.getClientAngerLevel();
               approachingFromFar = approachingThreat && distanceSquared > WARDEN_FAR_APPROACH_DISTANCE_SQUARED;
            }
         }
      }

      return new double[]{nearestDistanceSquared, angerLevel, approachingFromFar ? 1.0 : 0.0};
   }

   private void tryEmergencySaveWhileMoving(String cause, boolean urgent) {
      if (this.isLootServerSelected(EMERGENCY_SAVE_SERVER_NAME) && !BossHealthOverlay.isHub && this.getCurrentAnarchy() == this.getActiveFarmAnarchy()) {
         if (this.state.carryingValuableLoot) {
            if (this.isCombatFreeAndSettled()) {
               if (this.state.phase == AutoLooter.Phase.SAVE && this.state.joinCommandSent) {
                  if (monotonicTimeMillis() - this.state.joinCommandSentAtMillis >= EMERGENCY_SAVE_JOIN_RETRY_MILLIS && this.isJoinCommandCooldownElapsed()) {
                     this.rememberCurrentLevel();
                     this.sendJoinAnarchy(this.getSaveAnarchy());
                     this.state.phaseActionTimer.reset();
                     this.traceLooterMessage(EMERGENCY_SAVE_REPEAT_JOIN_MESSAGE);
                  }
               } else if (this.isJoinCommandCooldownElapsed()) {
                  this.rememberEffectRemainingSeconds();
                  this.state.saveRequested = true;
                  this.releaseSessionClaim(this.state.currentLootChestPosition);
                  this.releaseSessionClaim(this.state.raceChestPosition);
                  this.state.raceChestPosition = null;
                  this.state.currentLootChestPosition = null;
                  this.state.tourChestPosition = null;
                  this.state.fleeTrashStopStartedAtMillis = 0L;
                  this.state.fleeTrashDiscardedAtMillis = 0L;
                  this.state.fleeTrashStationarySinceMillis = 0L;
                  this.state.phase = AutoLooter.Phase.SAVE;
                  this.rememberCurrentLevel();
                  this.sendJoinAnarchy(this.getSaveAnarchy());
                  this.state.joinCommandSent = true;
                  this.state.phaseActionTimer.reset();
                  this.traceLooterMessage("кт нет, а " + cause + " — ухожу на сейв на бегу, не останавливаясь (лут при мне)");
               }
            }
         }
      }
   }

   private String formatRelativeMillis(long remainingMillis) {
      return remainingMillis <= 0L ? "T+" + -remainingMillis + " мс" : "T-" + remainingMillis + " мс";
   }

   private long getActiveEffectRemainingSeconds(Holder<MobEffect> effect) {
      MobEffectInstance instance = mc.player.getEffect(effect);
      if (instance == null) {
         return 0L;
      } else {
         return instance.getDuration() < 0 ? INFINITE_ACTIVE_EFFECT_SECONDS : instance.getDuration() / 20;
      }
   }

   private int discardUnselectedInventoryStacks() {
      Inventory inventory = mc.player.getInventory();
      int discardedStacks = 0;
      boolean[] retainedTemplateMatches = new boolean[this.state.retainedInventoryStacks.size()];

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         ItemStack stack = inventory.getItem(inventorySlot);
         if (!stack.isEmpty() && !this.isLootStackSelected(stack) && !this.consumeRetainedStackMatch(stack, retainedTemplateMatches)) {
            this.traceLooterMessage(
               "мусор в инвентаре: «" + stack.getHoverName().getString() + "» ×" + stack.getCount() + " — выкидываю"
            );
            int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, menuSlot, 1, ClickType.THROW, mc.player);
            discardedStacks++;
         }
      }

      return discardedStacks;
   }

   private boolean needsSupplyRestock() {
      if (this.hasLootToDeposit()) {
         return true;
      }

      this.state.saveRequested = false;
      this.state.needsSpeedRestock = this.state.rememberedSpeedRemainingSeconds >= 0L && this.state.rememberedSpeedRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isSpeedTwoPotion);
      this.state.needsInvisibilityRestock = this.state.rememberedInvisibilityRemainingSeconds >= 0L && this.state.rememberedInvisibilityRemainingSeconds < this.getMinimumEffectSecondsBeforeRestock() && !this.hasInventoryStackMatching(this::isInvisibilityPotion);
      this.state.needsFoodRestock = sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
      return this.state.needsSpeedRestock || this.state.needsInvisibilityRestock || this.state.needsFoodRestock;
   }

   public AutoLooter() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.serverMode = new ModeSetting(SERVER_SETTING_LABEL, DEFAULT_SERVER_NAME, FIRST_SERVER_OPTION, SECOND_SERVER_OPTION);
      this.farmAnarchySetting = new TextSetting(FARM_ANARCHY_SETTING_LABEL, DEFAULT_FARM_ANARCHY);
      this.unusedAlternateFarmAnarchySetting = new TextSetting(UNUSED_ANARCHY_SETTING_LABEL, "").visibleWhen(false);
      this.saveAnarchySetting = new TextSetting(SAVE_ANARCHY_SETTING_LABEL, DEFAULT_SAVE_ANARCHY);
      this.excludeTrashSetting = new BooleanSetting(EXCLUDE_TRASH_SETTING_LABEL, true);
      this.showChestTimersSetting = new BooleanSetting(SHOW_CHEST_TIMERS_SETTING_LABEL, true).visibleWhen(() -> this.serverMode.isSelected(TIMER_HUD_WARDEN_MODE));
      this.openLootSelectionAction = new ActionSetting(LOOT_SELECTION_ACTION_LABEL, LOOT_SELECTION_ACTION_DESCRIPTION, LootGui::toggleStandardLoot).withIcon(LOOT_SELECTION_ACTION_ICON);
      this.maxChestsSetting = new SliderSetting(MAX_CHESTS_SETTING_LABEL, 2.0F, 1.0F, MAX_CHESTS_SETTING_UPPER_LIMIT, 1.0F).visibleWhen(() -> this.serverMode.isSelected(CHESTS_WARDEN_MODE));
      this.maxPotsSetting = new SliderSetting(MAX_POTS_SETTING_LABEL, MAX_POTS_SETTING_DEFAULT, 1.0F, MAX_POTS_SETTING_UPPER_LIMIT, 1.0F).visibleWhen(() -> this.serverMode.isSelected(POTS_END_MODE));
      this.maxBrushedSandSetting = new SliderSetting(MAX_BRUSHED_SAND_SETTING_LABEL, MAX_BRUSHED_SAND_SETTING_DEFAULT, 1.0F, MAX_BRUSHED_SAND_SETTING_UPPER_LIMIT, 1.0F).visibleWhen(() -> this.serverMode.isSelected(BRUSHED_SAND_END_MODE));
      this.keepElytraSetting = new BooleanSetting(KEEP_ELYTRA_SETTING_LABEL, true);
      this.state = new AutoLooter.State();
      this.renderProjectionMatrix = new Matrix4f();
      this.renderCameraPosition = Vec3.ZERO;
      this.cells = new AutoLooterPolicy.Cells() {
         @Override
         public boolean isWalkable(int x, int y, int z) {
            return AutoLooter.this.isWalkableGroundCell(new BlockPos(x, y, z));
         }

         @Override
         public boolean isSolid(int x, int y, int z) {
            BlockPos position = new BlockPos(x, y, z);
            return !MinecraftAccess.mc
               .level
               .getBlockState(position)
               .getCollisionShape(MinecraftAccess.mc.level, position)
               .isEmpty();
         }
      };
      this.setSessionScoped(true);
      this.addSettings(this.serverMode, this.farmAnarchySetting, this.unusedAlternateFarmAnarchySetting, this.saveAnarchySetting, this.excludeTrashSetting, this.openLootSelectionAction, this.maxChestsSetting, this.maxPotsSetting, this.maxBrushedSandSetting, this.showChestTimersSetting, this.keepElytraSetting);
      this.addSearchAliases(LOOTER_SEARCH_ALIAS, LOOT_SEARCH_ALIAS, CHESTS_SEARCH_ALIAS, POTS_SEARCH_ALIAS, SAND_SEARCH_ALIAS, AUTOLOOT_SEARCH_ALIAS);
   }

   private boolean isLootServerSelected(String serverName) {
      return this.getResolvedMode().equalsIgnoreCase(serverName);
   }

   private BlockPos findEarliestReachableTimedChest() {
      long nowMillis = monotonicTimeMillis();
      BlockPos bestChestPosition = null;
      long earliestReachableAtMillis = INITIAL_REACHABLE_CHEST_READY_AT_MILLIS;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo chestInfo = entry.getValue();
         if (chestInfo.readyAtMillis > 0L
            && nowMillis >= chestInfo.retryNotBeforeMillis
            && !this.state.lootedChestPositions.contains(entry.getKey())
            && !this.isChestCovered(entry.getKey())
            && !this.isClaimedByAnotherSession(entry.getKey())) {
            if (chestInfo.readyAtMillis < nowMillis - EXPIRED_CHEST_TIMER_MARGIN_MILLIS) {
               chestInfo.expiredReadyAtMillis = chestInfo.readyAtMillis;
               chestInfo.readyAtMillis = 0L;
            } else {
               long arrivalAtMillis = nowMillis
                  + (long)(
                     Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(entry.getKey())))
                        * AutoLooterPolicy.getHeightTravelMultiplier(entry.getKey().getY() - mc.player.getBlockY())
                        / REACHABLE_CHEST_BLOCKS_PER_SECOND
                        * REACHABLE_CHEST_MILLIS_PER_SECOND
                  );
               long reachableAtMillis = Math.max(chestInfo.readyAtMillis, arrivalAtMillis);
               if (reachableAtMillis < earliestReachableAtMillis) {
                  earliestReachableAtMillis = reachableAtMillis;
                  bestChestPosition = entry.getKey();
               }
            }
         }
      }

      return bestChestPosition;
   }

   private Player findNearestArmedForeignPlayer(double radius) {
      Player nearestPlayer = null;
      double nearestDistanceSquared = radius * radius;

      for (AbstractClientPlayer player : mc.level.players()) {
         if (player != mc.player && !this.isManagedBotPlayer(player)) {
            double distanceSquared = player.distanceToSqr(mc.player);
            if (!(distanceSquared > nearestDistanceSquared)
               && (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())) {
               nearestPlayer = player;
               nearestDistanceSquared = distanceSquared;
            }
         }
      }

      return nearestPlayer;
   }

   private Player findNearbyRememberedKiller() {
      if (this.state.avoidedKillerExpiryTimes.isEmpty()) {
         return null;
      }

      long nowMillis = monotonicTimeMillis();
      this.state.avoidedKillerExpiryTimes.values().removeIf(expiresAtMillis -> expiresAtMillis < nowMillis);
      double maxDistanceSquared = REMEMBERED_KILLER_MAX_DISTANCE_SQUARED;

      for (AbstractClientPlayer player : mc.level.players()) {
         if (player != mc.player) {
            String playerName = player.getGameProfile().getName();
            if (this.state.avoidedKillerExpiryTimes.containsKey(playerName) && mc.player.distanceToSqr(player) <= maxDistanceSquared) {
               return player;
            }
         }
      }

      return null;
   }

   private boolean prepareActiveLootTick() {
      this.releaseExpiredAimStop();
      this.tickStuckMovement();
      if (this.isLootServerSelected(LOOT_TICK_FARM_SERVER_NAME) && this.isFarFromCurrentAnarchyFarmSpot()) {
         this.setUsingMainHandItem(false);
         this.cancelAllPathing();
         this.releaseChestAim();
         this.releaseSessionClaim(this.state.currentLootChestPosition);
         this.state.raceChestPosition = null;
         this.state.tourChestPosition = null;
         this.state.currentLootChestPosition = null;
         this.state.phase = AutoLooter.Phase.CHECK;
         this.state.environmentCheckTimer.reset();
         this.traceLooterMessage(LEFT_FARM_REGION_MESSAGE);
         return false;
      }

      boolean missingEffects = !this.hasMovementSpeedEffect() || !this.hasInvisibilityOrGlowingEffect();
      boolean missingFood = !sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT);
      if (this.state.lootSupplyCheckTimer.hasElapsed(LOOT_SUPPLY_RECHECK_INTERVAL_MILLIS, true) && this.needsSuppliesBeforeFarming()) {
         BlockPos currentChestPosition = this.state.raceChestPosition != null ? this.state.raceChestPosition : this.state.currentLootChestPosition;
         boolean nearCurrentChest = currentChestPosition != null
            && mc.player.distanceToSqr(Vec3.atCenterOf(currentChestPosition)) <= KEEP_LOOT_NEAR_CHEST_DISTANCE_SQUARED;
         BlockPos groundDropPosition = this.findNearbyReadyChest();
         boolean nearGroundDrop = groundDropPosition != null
            && mc.player.distanceToSqr(Vec3.atCenterOf(groundDropPosition)) <= KEEP_LOOT_NEAR_DROP_DISTANCE_SQUARED;
         boolean foodOnlyNearTimer = !missingEffects && missingFood && this.findSoonestTimedChestWithin(KEEP_LOOT_NEAR_TIMER_MIN_MILLIS, KEEP_LOOT_NEAR_TIMER_RADIUS) != null;
         if (nearCurrentChest || nearGroundDrop) {
            this.traceChangedMessage(KEEP_LOOT_NEAR_TARGET_TRACE_KEY, KEEP_LOOT_NEAR_TARGET_MESSAGE);
         } else if (foodOnlyNearTimer) {
            this.traceChangedMessage(KEEP_LOOT_FOOD_ONLY_TRACE_KEY, KEEP_LOOT_FOOD_ONLY_MESSAGE);
         } else {
            if (!missingEffects || !this.wouldMissChestByRestocking()) {
               this.state.lastTraceMessages.remove(KEEP_LOOT_SUPPLY_TRACE_KEY);
               this.setUsingMainHandItem(false);
               this.cancelAllPathing();
               this.releaseChestAim();
               this.state.raceChestPosition = null;
               this.state.tourChestPosition = null;
               this.state.phase = AutoLooter.Phase.CHECK;
               this.state.environmentCheckTimer.reset();
               this.traceLooterMessage(NEED_SUPPLIES_RECHECK_MESSAGE);
               return false;
            }

            this.traceChangedMessage(KEEP_LOOT_MISSING_BUFF_TRACE_KEY, KEEP_LOOT_MISSING_BUFF_MESSAGE);
         }
      }

      if (this.needsFoodOrHealing() && sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT) && !this.shouldDelayEatingForChest()) {
         if (this.ensureGoldenCarrotHeld()) {
            this.useHeldItemSafely();
         }

         return false;
      } else {
         if (!mc.player.isUsingItem()) {
            this.setUsingMainHandItem(false);
            if (!this.moveGlassBottleOutOfHotbar()) {
               this.freeMainHandIntoInventory();
            }
         }

         return true;
      }
   }

   private void releaseExpiredAimStop() {
      if (this.state.waitingForAimStop) {
         long nowMillis = monotonicTimeMillis();
         boolean movementStoppedAfterAimStarted = this.state.lastHandInventoryChangeAtMillis >= this.state.aimStopStartedAtMillis;
         if (movementStoppedAfterAimStarted ? nowMillis - this.state.lastHandInventoryChangeAtMillis >= AIM_STOP_SETTLED_DELAY_MILLIS : nowMillis - this.state.aimStopStartedAtMillis >= AIM_STOP_MAX_WAIT_MILLIS) {
            this.state.waitingForAimStop = false;
            this.state.lastPathRequestedAtMillis = 0L;
            this.state.lastLootPathRequestedAtMillis = 0L;
            this.state.wanderPathActive = false;
            this.state.phaseActionTimer.setElapsed(AIM_STOP_ACTION_TIMER_ELAPSED_MILLIS);
         }
      }
   }

   private void abandonChestRace(BlockPos chestPosition, String cause) {
      this.traceLooterMessage(cause);
      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         mc.player.closeContainer();
      }

      AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(chestPosition);
      if (chestInfo != null) {
         chestInfo.readyAtMillis = 0L;
         chestInfo.lastTimerSeenAtMillis = 0L;
         chestInfo.retryNotBeforeMillis = monotonicTimeMillis() + ABANDONED_CHEST_RETRY_MILLIS;
      }

      this.cancelAllPathing();
      this.state.raceChestPosition = null;
      this.state.containerWindowOpenedAtMillis = 0L;
      this.state.firstPostReadyOpenAtMillis = 0L;
      this.state.previewContentsFingerprint = null;
      this.state.lastRaceChestClickAtMillis = 0L;
      this.state.raceExpectedReadyAtMillis = 0L;
      this.state.postLootReopen = false;
      this.state.returnRaceChestPosition = null;
      this.releaseChestAim();
      this.state.phase = this.state.lootedChestCount >= this.getChestsPerSave() ? AutoLooter.Phase.FLEE : AutoLooter.Phase.TOUR;
      this.state.wanderPathActive = false;
   }

   private double nearestHorizontalForeignPlayerDistance(Vec3 position) {
      double nearestDistance = INITIAL_HORIZONTAL_FOREIGN_PLAYER_DISTANCE;

      for (AbstractClientPlayer player : mc.level.players()) {
         if (player != mc.player && !this.isManagedBotPlayer(player)) {
            double deltaX = player.getX() - position.x;
            double deltaZ = player.getZ() - position.z;
            nearestDistance = Math.min(
               nearestDistance,
               Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
            );
         }
      }

      return nearestDistance;
   }

   private void requestThrottledTargetPath(BlockPos position, int radius) {
      long nowMillis = monotonicTimeMillis();
      if (AutoLooterPolicy.isRepathIntervalElapsed(position.equals(this.state.lastRequestedPathTarget), nowMillis - this.state.lastPathRequestedAtMillis)
         && this.requestBaritoneNearPath(position, radius)) {
         this.state.lastPathRequestedAtMillis = nowMillis;
         this.state.lastRequestedPathTarget = position;
      }
   }

   private void tickSupplyAndFarmReadiness() {
      if (mc.player.containerMenu != mc.player.inventoryMenu) {
         mc.player.closeContainer();
      } else {
         this.releaseExpiredAimStop();
         if (!this.moveGlassBottleOutOfHotbar()) {
            if (this.state.environmentCheckTimer.hasElapsed(SUPPLY_READINESS_RECHECK_MILLIS, true)) {
               boolean needsSpeed = !this.hasMovementSpeedEffect() && !this.hasInventoryStackMatching(this::isSpeedTwoPotion) && monotonicTimeMillis() >= this.state.speedRestockRetryAtMillis;
               boolean needsInvisibility = !this.hasInvisibilityOrGlowingEffect() && !this.hasInventoryStackMatching(this::isInvisibilityPotion);
               boolean needsFood = !sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT);
               this.traceChangedMessage(
                  SUPPLY_READINESS_TRACE_KEY,
                  "бафы: скорость="
                     + this.formatYesNo(this.hasMovementSpeedEffect())
                     + " невид="
                     + this.formatYesNo(this.hasInvisibilityOrGlowingEffect())
                     + "; в карманах: скорость="
                     + this.formatYesNo(this.hasInventoryStackMatching(this::isSpeedTwoPotion))
                     + " невид="
                     + this.formatYesNo(this.hasInventoryStackMatching(this::isInvisibilityPotion))
                     + " морковь="
                     + sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT)
                     + "; голод="
                     + mc.player.getFoodData().getFoodLevel()
                     + " хп="
                     + (int)mc.player.getHealth()
                     + "; надо из бочки: скорость="
                     + this.formatYesNo(needsSpeed)
                     + " невид="
                     + this.formatYesNo(needsInvisibility)
                     + " морковь="
                     + this.formatYesNo(needsFood)
               );
               if (needsSpeed || needsInvisibility || needsFood) {
                  if (this.state.restockFailed) {
                     if (this.handleRestockShortage(needsSpeed, needsInvisibility, needsFood)) {
                        return;
                     }
                  } else {
                     if (monotonicTimeMillis() >= this.state.restockRetryAtMillis) {
                        this.state.needsSpeedRestock = needsSpeed;
                        this.state.needsInvisibilityRestock = needsInvisibility;
                        this.state.needsFoodRestock = needsFood || sg.EventLootInventoryRules.countItem(mc.player, Items.GOLDEN_CARROT) < this.getDesiredGoldenCarrotCount();
                        this.state.phase = AutoLooter.Phase.CALM;
                        this.state.phaseActionTimer.reset();
                        this.traceLooterMessage(
                           "не хватает: "
                              + this.describeMissingSupplies(needsSpeed, needsInvisibility, needsFood)
                              + " — иду на сейв за припасами"
                              + (this.state.needsFoodRestock && !needsFood ? LOW_FOOD_RESTOCK_MESSAGE_SUFFIX : "")
                        );
                        return;
                     }

                     this.traceChangedMessage(EMPTY_SUPPLY_WAIT_TRACE_KEY, "бочка была пуста — жду " + (this.state.restockRetryAtMillis - monotonicTimeMillis()) / EMPTY_SUPPLY_WAIT_MILLIS_PER_SECOND + " сек и работаю как есть");
                  }
               }

               if (this.shouldReturnHomeToFarmSpot()) {
                  long nowMillis = monotonicTimeMillis();
                  if (nowMillis - this.state.anarchyTransitionCompletedAtMillis >= HOME_RETRY_SINCE_JOIN_MILLIS || this.isFarFromCurrentAnarchyFarmSpot()) {
                     if (this.state.drinkHomeCommandSentAtMillis != 0L && nowMillis - this.state.drinkHomeCommandSentAtMillis < HOME_RETRY_INTERVAL_MILLIS) {
                        this.beginDrinkWhileHomePending();
                     } else if (this.state.drinkHomeCommandAttempts >= 3) {
                        this.disableCurrentOwnerWithReason("после 3 /home так и не оказался: " + this.getFarmLocationDescription());
                     } else {
                        this.state.drinkHomeCommandAttempts++;
                        this.state.drinkHomeCommandSentAtMillis = nowMillis;
                        this.sendTrackedCommand(HOME_RETURN_COMMAND);
                        this.traceLooterMessage("не на месте (" + this.getFarmLocationDescription() + ") — пишу /home (попытка " + this.state.drinkHomeCommandAttempts + ")");
                        this.beginDrinkWhileHomePending();
                     }
                  }
               } else {
                  this.state.drinkHomeCommandAttempts = 0;
                  this.state.drinkHomeCommandSentAtMillis = 0L;
                  boolean canDrinkOrEat = !this.hasMovementSpeedEffect() && this.hasInventoryStackMatching(this::isSpeedTwoPotion)
                     || !this.hasInvisibilityOrGlowingEffect() && this.hasInventoryStackMatching(this::isInvisibilityPotion)
                     || this.needsFoodOrHealing() && sg.EventLootInventoryRules.hasItem(mc.player, Items.GOLDEN_CARROT);
                  if (canDrinkOrEat) {
                     this.state.phase = AutoLooter.Phase.DRINK;
                     this.state.drinkStartedAtMillis = monotonicTimeMillis();
                     this.traceLooterMessage(SUPPLIES_READY_DRINK_MESSAGE);
                  } else {
                     this.state.restockFailed = false;
                     if (this.isLootServerSelected(SUPPLY_READY_TOUR_SERVER_NAME)) {
                        this.state.phase = AutoLooter.Phase.TOUR;
                        this.state.tourChestPosition = null;
                        this.state.raceChestPosition = null;
                        this.state.arrivedBeforeReady = false;
                        this.state.lootSupplyCheckTimer.reset();
                        this.traceLooterMessage(SUPPLY_READY_TOUR_MESSAGE);
                     } else if (this.isCopperMode()) {
                        this.state.phase = AutoLooter.Phase.END_POTS;
                        this.state.endTargetPosition = null;
                        this.state.lootedPotCount = 0;
                        this.state.brushedSandCount = 0;
                        this.state.endTripLimitReached = false;
                        this.state.endTargetsMissingSinceMillis = monotonicTimeMillis();
                        this.state.lootSupplyCheckTimer.reset();
                        this.traceLooterMessage(SUPPLY_READY_END_FARM_MESSAGE);
                     } else {
                        this.freeMainHandIntoInventory();
                        this.traceChangedMessage(SUPPLY_READY_WRONG_DIMENSION_TRACE_KEY, SUPPLY_READY_WRONG_DIMENSION_MESSAGE);
                     }
                  }
               }
            }
         }
      }
   }

   private void updateChestMemoryAcrossWorldChanges() {
      Object currentWorld = mc.level;
      Object previousWorld = this.state.previousWorldReference == null ? null : this.state.previousWorldReference.get();
      if (previousWorld != currentWorld) {
         if (!this.state.chestInfos.isEmpty()) {
            int previousAnarchy = this.state.currentChestMemoryAnarchy;
            if (previousAnarchy > 0) {
               this.state.chestInfosByAnarchy.put(previousAnarchy, new HashMap<>(this.state.chestInfos));
               if (!this.state.chestInfos.isEmpty()) {
                  long sumX = 0L;
                  long sumY = 0L;
                  long sumZ = 0L;

                  for (BlockPos position : this.state.chestInfos.keySet()) {
                     sumX += position.getX();
                     sumY += position.getY();
                     sumZ += position.getZ();
                  }

                  int chestCount = this.state.chestInfos.size();
                  this.state
                     .farmSpotsByAnarchy
                     .put(
                        previousAnarchy,
                        new BlockPos(
                           (int)(sumX / chestCount),
                           (int)(sumY / chestCount),
                           (int)(sumZ / chestCount)
                        )
                     );
               }
            }

            this.traceLooterMessage("сменился мир — убираю базу сундуков (" + this.state.chestInfos.size() + " записей) в память анархии " + previousAnarchy);
            this.state.chestInfos.clear();
            this.state.lootedChestPositions.clear();
            this.state.tourChestPosition = null;
            this.state.detourChestPosition = null;
            this.state.supplyContainerPosition = null;
            this.state.supplyRayUnstableSinceMillis = 0L;
            this.state.groundDropPosition = null;
            this.state.raceChestPosition = null;
            this.state.currentLootChestPosition = null;
            this.state.entityDistanceHistory.clear();
            this.state.lastTraceMessages.remove(WORLD_CHANGE_CHEST_TRACE_KEY);
         }

         this.state.previousWorldReference = new WeakReference<>(currentWorld);
         this.state.currentAnarchyResolved = false;
         this.state.loadedChunkCountStable = false;
         this.state.previousLoadedChunkCount = -1;
      } else {
         if (!this.state.currentAnarchyResolved) {
            int anarchy = this.getCurrentAnarchy();
            if (anarchy > 0) {
               this.state.currentAnarchyResolved = true;
               this.state.currentChestMemoryAnarchy = anarchy;
               Map<BlockPos, AutoLooter.ChestInfo> cachedChestInfos = this.state.chestInfosByAnarchy.remove(anarchy);
               if (cachedChestInfos != null) {
                  long nowMillis = monotonicTimeMillis();
                  int knownTimers = 0;
                  int readyObserved = 0;
                  int unknownTimers = 0;

                  for (Entry<BlockPos, AutoLooter.ChestInfo> entry : cachedChestInfos.entrySet()) {
                     AutoLooter.ChestInfo chestInfo = entry.getValue();
                     if (chestInfo.readyAtMillis > nowMillis) {
                        knownTimers++;
                     } else if (AutoLooterPolicy.isChestTimedOrRecentlyReady(
                        chestInfo.readyAtMillis, chestInfo.readyObservedAtMillis, nowMillis
                     )) {
                        readyObserved++;
                     } else {
                        if (chestInfo.readyAtMillis > 0L) {
                           chestInfo.expiredReadyAtMillis = chestInfo.readyAtMillis;
                        }

                        chestInfo.readyAtMillis = 0L;
                        chestInfo.lastDisplayedRemainingSeconds = UNKNOWN_RESTORED_CHEST_TIMER_SENTINEL;
                        chestInfo.readyObservedAtMillis = 0L;
                        unknownTimers++;
                     }

                     chestInfo.lastTimerSeenAtMillis = 0L;
                     chestInfo.nearChestSinceMillis = 0L;
                     AutoLooter.ChestInfo currentChestInfo = this.state.chestInfos.get(entry.getKey());
                     if (currentChestInfo == null) {
                        this.state.chestInfos.put(entry.getKey(), chestInfo);
                     } else if (currentChestInfo.readyAtMillis <= 0L) {
                        currentChestInfo.readyAtMillis = chestInfo.readyAtMillis;
                        currentChestInfo.lastDisplayedRemainingSeconds = chestInfo.lastDisplayedRemainingSeconds;
                        if (currentChestInfo.readyObservedAtMillis == 0L) {
                           currentChestInfo.readyObservedAtMillis = chestInfo.readyObservedAtMillis;
                        }
                     }
                  }

                  if (!cachedChestInfos.isEmpty()) {
                     this.traceLooterMessage(
                        "вернулся на анку "
                           + anarchy
                           + " — забрал из памяти "
                           + cachedChestInfos.size()
                           + " сундуков: известных времён "
                           + knownTimers
                           + ", видел готовыми "
                           + readyObserved
                           + ", неизвестных "
                           + unknownTimers
                     );
                  }
               }
            }
         }

         if (this.state.chestInfos.size() > 256) {
            long pruneNowMillis = monotonicTimeMillis();
            this.state
               .chestInfos
               .entrySet()
               .removeIf(
                  entry -> entry.getValue().readyAtMillis <= 0L
                     && entry.getValue().lastTimerSeenAtMillis != 0L
                     && pruneNowMillis - entry.getValue().lastTimerSeenAtMillis > OLD_CHEST_MEMORY_PRUNE_MILLIS
               );
            if (this.state.chestInfos.size() > 256) {
               ArrayList<BlockPos> farthestChestPositions = new ArrayList<>(this.state.chestInfos.keySet());
               farthestChestPositions.sort(
                  Comparator.comparingDouble(position -> -mc.player.distanceToSqr(Vec3.atCenterOf(position)))
               );

               for (int index = 0;
                  index < farthestChestPositions.size() && this.state.chestInfos.size() > 256;
                  index++
               ) {
                  this.state.chestInfos.remove(farthestChestPositions.get(index));
               }

               this.traceChangedMessage(CHEST_MEMORY_PRUNE_TRACE_KEY, "база сундуков подрезана до " + this.state.chestInfos.size());
            }
         }
      }
   }

   private void beginTimedChestRace(BlockPos chestPosition, long remainingMillis, double travelSeconds) {
      this.claimTargetForSession(chestPosition, Math.max(CHEST_RACE_MIN_CLAIM_MILLIS, remainingMillis + CHEST_RACE_CLAIM_MARGIN_MILLIS));
      this.state.phase = AutoLooter.Phase.RUSH;
      this.state.raceChestPosition = chestPosition;
      this.state.raceInitialRemainingSeconds = Math.max(0L, remainingMillis / CHEST_RACE_MILLIS_PER_SECOND);
      this.state.arrivedBeforeReady = false;
      this.state.waitingAtChest = false;
      this.state.chestStandingPointFallback = false;
      this.state.chestStandPosition = null;
      this.state.rejectedChestStandPositions.clear();
      this.state.bestChestStandDistance = INITIAL_CHEST_STAND_BEST_DISTANCE;
      this.state.chestStandProgressAtMillis = 0L;
      this.state.chestStandSearchNotBeforeMillis = 0L;
      this.state.firstPostReadyOpenAtMillis = 0L;
      this.state.previewContentsFingerprint = null;
      this.state.lastRaceChestClickAtMillis = 0L;
      this.state.raceExpectedReadyAtMillis = monotonicTimeMillis() + Math.max(0L, remainingMillis);
      this.state.postLootReopen = false;
      this.state.waitingChestWanderPosition = null;
      this.state.waitingChestPauseUntilMillis = 0L;
      this.state.ЙЯ = INITIAL_CHEST_RACE_PROGRESS_DISTANCE;
      this.state.chestRaceStartedAtMillis = monotonicTimeMillis();
      this.state.returnRaceChestPosition = null;
      this.state.tourChestPosition = null;
      this.requestBaritoneNearPath(chestPosition, 1);
      this.traceLooterMessage(
         "бегу к сундуку "
            + chestPosition.getX()
            + " "
            + chestPosition.getY()
            + " "
            + chestPosition.getZ()
            + ": до открытия "
            + remainingMillis / CHEST_RACE_TRACE_MILLIS_PER_SECOND
            + " сек, бег ~"
            + (int)travelSeconds
            + " сек"
      );
   }

   private BlockPos selectTimedChestDetour(BlockPos raceChestPosition, long remainingMillis) {
      long nowMillis = monotonicTimeMillis();
      double remainingSeconds = remainingMillis / TIMED_CHEST_DETOUR_MILLIS_PER_SECOND;
      if (this.state.detourChestPosition != null
         && this.state.detourChestPosition.equals(this.state.lastRequestedPathTarget)
         && nowMillis - this.state.lastPathRequestedAtMillis > TIMED_DETOUR_FAILED_PATH_MILLIS
         && this.isBaritoneCompletelyIdle()
         && mc.player.blockPosition().distSqr(this.state.detourChestPosition) > TIMED_DETOUR_FAR_DISTANCE_SQUARED) {
         this.state.chestWanderBlacklist.put(this.state.detourChestPosition, nowMillis + TIMED_DETOUR_FAILED_BLACKLIST_MILLIS);
         this.traceLooterMessage("к сундуку " + formatBlockPosition(this.state.detourChestPosition) + " пути нет — ходка берёт другой");
         this.state.detourChestPosition = null;
         this.state.lastRequestedPathTarget = null;
      }

      this.state.chestWanderBlacklist.values().removeIf(expiresAtMillis -> expiresAtMillis < nowMillis);
      if (this.state.detourChestPosition != null
         && !this.state.detourChestPosition.equals(raceChestPosition)
         && this.state.chestInfos.containsKey(this.state.detourChestPosition)
         && nowMillis - this.state.detourChosenAtMillis < TIMED_DETOUR_REUSE_MILLIS) {
         double previousDistance = Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(this.state.detourChestPosition)));
         boolean timerRead = AutoLooterPolicy.isTimestampAfter(this.state.chestInfos.get(this.state.detourChestPosition).lastTimerSeenAtMillis, this.state.detourChosenAtMillis);
         if (!timerRead && !(previousDistance <= TIMED_DETOUR_ARRIVAL_DISTANCE)) {
            if (AutoLooterPolicy.canFitChestDetour(this.estimateTravelSeconds(this.state.detourChestPosition), estimateBetweenPositionsMillis(this.state.detourChestPosition, raceChestPosition), remainingSeconds, TIMED_DETOUR_REUSE_TIME_MARGIN_SECONDS)) {
               return this.state.detourChestPosition;
            }
         } else {
            this.state.chestWanderBlacklist.put(this.state.detourChestPosition, nowMillis + TIMED_DETOUR_READ_BLACKLIST_MILLIS);
            if (timerRead) {
               this.traceLooterMessage("ходка: время сундука " + formatBlockPosition(this.state.detourChestPosition) + " прочитал — дальше");
            }
         }
      }

      this.state.detourChestPosition = null;
      BlockPos bestPosition = null;
      double bestScore = INITIAL_TIMED_DETOUR_SCORE;
      Vec3 heading = this.getHorizontalMovementDirection();
      Vec3 playerPosition = mc.player.position();

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : this.state.chestInfos.entrySet()) {
         BlockPos position = entry.getKey();
         if (!position.equals(raceChestPosition)
            && nowMillis >= entry.getValue().retryNotBeforeMillis
            && !this.state.chestWanderBlacklist.containsKey(position)
            && !this.isChestCovered(position)
            && !AutoLooterPolicy.isChestReadRecent(entry.getValue().lastTimerSeenAtMillis, nowMillis)) {
            Vec3 chestCenter = Vec3.atCenterOf(position);
            double distance = Math.sqrt(mc.player.distanceToSqr(chestCenter));
            if (!(distance <= TIMED_DETOUR_MIN_DISTANCE)
               && AutoLooterPolicy.canFitChestDetourWithReturnReserve(
                  this.estimateTravelSeconds(position), estimateBetweenPositionsMillis(position, raceChestPosition), remainingSeconds, TIMED_DETOUR_TIME_MARGIN_SECONDS
               )) {
               double headingAlignment = 1.0;
               double deltaX = chestCenter.x - playerPosition.x;
               double deltaZ = chestCenter.z - playerPosition.z;
               double horizontalDistance = Math.sqrt(
                  deltaX * deltaX + deltaZ * deltaZ
               );
               if (heading != null && horizontalDistance > TIMED_DETOUR_HEADING_MIN_DISTANCE) {
                  headingAlignment = (
                        heading.x * deltaX + heading.z * deltaZ
                     )
                     / horizontalDistance;
               }

               double score = AutoLooterPolicy.scoreDirectionalDistance(distance, headingAlignment);
               if (score < bestScore) {
                  bestScore = score;
                  bestPosition = position;
               }
            }
         }
      }

      if (bestPosition != null) {
         this.state.detourChestPosition = bestPosition;
         this.state.detourChosenAtMillis = nowMillis;
      }

      return bestPosition;
   }

   private boolean isFarFromCurrentAnarchyFarmSpot() {
      if (mc.player == null) {
         return false;
      }

      double maxDistanceSquared = FARM_SPOT_FAR_DISTANCE_SQUARED;
      int anarchy = this.getCurrentAnarchy();
      BlockPos farmSpot = anarchy > 0 ? this.state.farmSpotsByAnarchy.get(anarchy) : null;
      if (farmSpot != null) {
         return this.horizontalDistanceSquaredToBlockCenter(farmSpot) > maxDistanceSquared;
      }

      if (this.state.chestInfos.isEmpty()) {
         return false;
      }

      for (BlockPos chestPosition : this.state.chestInfos.keySet()) {
         if (this.horizontalDistanceSquaredToBlockCenter(chestPosition) <= maxDistanceSquared) {
            return false;
         }
      }

      return true;
   }

   private void cancelAllPathing() {
      this.state.tourDeadPathGuard.reset();
      this.state.lootDeadPathGuard.reset();
      IBaritone baritone = this.getSessionBaritone();
      if (baritone != null) {
         mc.schedule(() -> {
            try {
               baritone.getPathingBehavior().cancelEverything();
            } catch (Throwable pathCancelFailure) {
            }
         });
      }
   }

   private boolean hasInventoryStackMatching(Predicate<ItemStack> predicate) {
      Inventory inventory = mc.player.getInventory();

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         if (predicate.test(inventory.getItem(inventorySlot))) {
            return true;
         }
      }

      return false;
   }

   private void tickAnarchyJoin(int anarchy, AutoLooter.Phase nextPhase, String anarchyLabel) {
      if (anarchy <= 0) {
         this.disableCurrentOwnerWithReason("не указана анка " + anarchyLabel);
      } else if (!this.state.joinCommandSent) {
         if (!BossHealthOverlay.isHub && this.getCurrentAnarchy() == anarchy) {
            this.traceLooterMessage("уже на анке " + anarchyLabel + " " + anarchy + " — перехожу к делу без /an");
            this.completeAnarchyTransition(anarchy, nextPhase, anarchyLabel);
         } else if (this.isJoinCommandCooldownElapsed()) {
            if (!this.handleTrashBeforeJoiningSave(anarchy)) {
               this.rememberCurrentLevel();
               this.sendJoinAnarchy(anarchy);
               this.state.joinCommandSent = true;
               this.state.phaseActionTimer.reset();
            }
         }
      } else if (BossHealthOverlay.isHub) {
         if (this.isJoinCommandCooldownElapsed()) {
            long retryDelayMillis = Math.min(HUB_JOIN_MAX_RETRY_MILLIS, HUB_JOIN_BASE_RETRY_MILLIS + this.state.hubJoinRetryAttempts * HUB_JOIN_RETRY_STEP_MILLIS);
            if (this.state.phaseActionTimer.hasElapsed(retryDelayMillis, true)) {
               if (++this.state.hubJoinRetryAttempts > 20) {
                  this.disableCurrentOwnerWithReason("не могу выйти из хаба на анку " + anarchy + " за 20 попыток — анка закрыта?");
                  return;
               }

               this.traceLooterMessage(
                  "сижу в хабе — повторяю переход на анку "
                     + anarchy
                     + " (попытка "
                     + this.state.hubJoinRetryAttempts
                     + ", следующая через "
                     + Math.min(HUB_JOIN_TRACE_MAX_RETRY_MILLIS, HUB_JOIN_TRACE_BASE_RETRY_MILLIS + this.state.hubJoinRetryAttempts * HUB_JOIN_TRACE_RETRY_STEP_MILLIS) / HUB_JOIN_TRACE_MILLIS_PER_SECOND
                     + " сек)"
               );
               this.rememberCurrentLevel();
               this.sendJoinAnarchy(anarchy);
            }
         }
      } else {
         this.state.hubJoinRetryAttempts = 0;
         if (this.isJoinTargetWorldReady(anarchy)) {
            if (this.state.anarchyArrivalResumeAtMillis == 0L) {
               if (anarchy == this.getActiveFarmAnarchy() && this.isLootServerSelected(JOIN_FARM_SERVER_NAME) && this.isFarFromCurrentAnarchyFarmSpot()) {
                  this.completeAnarchyTransition(anarchy, nextPhase, anarchyLabel);
               } else {
                  this.state.anarchyArrivalResumeAtMillis = monotonicTimeMillis() + (random.nextDouble() < LONG_JOIN_RESUME_DELAY_CHANCE ? randomTriangularMillis(LONG_JOIN_RESUME_DELAY_MIN_MILLIS, LONG_JOIN_RESUME_DELAY_MAX_MILLIS) : randomTriangularMillis(SHORT_JOIN_RESUME_DELAY_MIN_MILLIS, SHORT_JOIN_RESUME_DELAY_MAX_MILLIS));
                  this.tryWanderFromArrivalPoint();
               }
            } else if (monotonicTimeMillis() >= this.state.anarchyArrivalResumeAtMillis) {
               this.state.anarchyArrivalResumeAtMillis = 0L;
               this.completeAnarchyTransition(anarchy, nextPhase, anarchyLabel);
            }
         }
      }
   }

   private boolean tickIdleBreak() {
      long nowMillis = monotonicTimeMillis();
      if (this.state.carryingValuableLoot) {
         this.state.idleBreakUntilMillis = 0L;
      }

      if (nowMillis < this.state.idleBreakUntilMillis) {
         this.releaseInteractionKeys();
         if (this.state.idleBreakLookTarget != null) {
            this.rotateTowardTargetPosition(this.state.idleBreakLookTarget);
         }

         return true;
      } else {
         if (this.state.idleBreakLookTarget != null) {
            this.state.idleBreakLookTarget = null;
            this.releaseSmoothRotationTarget();
         }

         if (this.state.phase != AutoLooter.Phase.TOUR && this.state.phase != AutoLooter.Phase.FLEE) {
            return false;
         }

         if (this.state.carryingValuableLoot) {
            return false;
         }

         if (this.state.lastIdleBreakAtMillis == 0L) {
            this.state.lastIdleBreakAtMillis = nowMillis;
            this.state.idleBreakIntervalMillis = randomizedIdleBreakIntervalMillis();
            return false;
         }

         if (nowMillis - this.state.lastIdleBreakAtMillis < this.state.idleBreakIntervalMillis) {
            return false;
         }

         if (this.state.aimingAtInteractionTarget || this.state.brushingHeld) {
            return false;
         }

         if (mc.player.containerMenu != mc.player.inventoryMenu) {
            return false;
         }

         if (this.hasCloseLootThreat()) {
            return false;
         }

         if (this.hasWardenWithin(IDLE_BREAK_NEAR_CHEST_SKIP_DISTANCE)) {
            return false;
         }

         BlockPos nextTimedChest = this.findEarliestReachableTimedChest();
         if (nextTimedChest != null && this.state.chestInfos.get(nextTimedChest).readyAtMillis - nowMillis < IDLE_BREAK_NEAR_TIMER_SKIP_MILLIS) {
            return false;
         }

         long breakDurationMillis = IDLE_BREAK_BASE_DURATION_MILLIS + (long)(random.nextDouble() * IDLE_BREAK_DURATION_JITTER_MILLIS);
         this.state.lastIdleBreakAtMillis = nowMillis;
         this.state.idleBreakIntervalMillis = randomizedIdleBreakIntervalMillis();
         this.state.idleBreakUntilMillis = nowMillis + breakDurationMillis;
         this.cancelAllPathing();
         this.releaseInteractionKeys();
         if (random.nextDouble() < IDLE_BREAK_LOOK_AROUND_CHANCE) {
            float yaw = mc.player.getYRot() + (random.nextBoolean() ? 1 : -1) * (IDLE_BREAK_BASE_YAW_DEGREES + random.nextFloat() * IDLE_BREAK_YAW_JITTER_DEGREES);
            float pitch = IDLE_BREAK_BASE_PITCH_DEGREES + random.nextFloat() * IDLE_BREAK_PITCH_JITTER_DEGREES;
            Vec3 lookDirection = Vec3.directionFromRotation(pitch, yaw);
            this.state.idleBreakLookTarget = mc.player.getEyePosition().add(lookDirection.scale(IDLE_BREAK_LOOK_DISTANCE));
            this.traceLooterMessage("передышка: осматриваюсь " + breakDurationMillis + " мс");
         } else {
            this.traceLooterMessage("передышка на " + breakDurationMillis + " мс — никуда не спешу");
         }

         return true;
      }
   }

   private void beginChestLoot(BlockPos chestPosition) {
      long approachTimeoutMillis = AutoLooterPolicy.getLootApproachTimeout(this.estimateTravelSeconds(chestPosition));
      this.claimTargetForSession(chestPosition, Math.max(CHEST_LOOT_MIN_CLAIM_MILLIS, approachTimeoutMillis + CHEST_LOOT_CLAIM_MARGIN_MILLIS));
      boolean pathRequested = false;
      if (Math.sqrt(mc.player.distanceToSqr(Vec3.atCenterOf(chestPosition))) > CHEST_LOOT_PATH_REQUEST_MIN_DISTANCE) {
         pathRequested = this.requestBaritoneNearPath(chestPosition, 1);
      }

      if (!pathRequested) {
         this.cancelAllPathing();
      }

      this.state.raceChestPosition = null;
      this.state.returnRaceChestPosition = null;
      this.state.phase = AutoLooter.Phase.LOOT;
      this.state.currentLootChestPosition = chestPosition;
      this.state.lootChestClickAttempts = 0;
      this.state.phaseActionTimer.setElapsed(CHEST_LOOT_ACTION_TIMER_ELAPSED_MILLIS);
      this.state.containerWindowOpenedAtMillis = 0L;
      this.state.initialChestSelectedStackCount = -1;
      this.state.previousChestOccupiedSlotCount = -1;
      this.state.chestContentsChangedAtMillis = 0L;
      this.state.lootDeadPathGuard.reset();
      this.state.chestLootStartedAtMillis = monotonicTimeMillis();
      this.state.nearChestLootStartedAtMillis = 0L;
      this.state.lastChestLootTickAtMillis = 0L;
      this.state.chestApproachTimeoutMillis = approachTimeoutMillis;
      this.releaseChestAim();
      this.state.lastLootPathRequestedAtMillis = pathRequested ? monotonicTimeMillis() : 0L;
      AutoLooter.ChestInfo chestInfo = this.state.chestInfos.get(chestPosition);
      if (chestInfo != null) {
         chestInfo.readyAtMillis = 0L;
         chestInfo.expiredReadyAtMillis = 0L;
      }
   }

   private void disableCurrentOwnerWithReason(String cause) {
      this.traceInteractionDiagnostics(cause);
      this.setUsingMainHandItem(false);
      this.setLooterRotationOwnership(false);
      this.cancelAllPathing();
      this.traceLooterMessage(cause + " — выключаюсь");
      ClientChat.send("§c[Лутер] Выключил AutoLooter: " + cause);
      this.revokeCurrentOwner();
      if (BotSessionManager.getInstance().countModuleOwners(this.getName()) == 0) {
         this.setEnabled(false);
      }
   }

   private String formatYesNo(boolean value) {
      return value ? YES_LABEL : NO_LABEL;
   }

   private void resetChestMissCount(AutoLooter.ChestInfo chestInfo) {
      if (chestInfo != null) {
         chestInfo.lootMissCount = -1;
      }

      this.finishFailedChestLootAttempt(chestInfo);
   }

   static final class ChestInfo {
      long readyAtMillis = 0L;
      long lastTimerSeenAtMillis = 0L;
      long lastDisplayedRemainingSeconds;
      long nearChestSinceMillis;
      long readyObservedAtMillis;
      long expiredReadyAtMillis;
      long retryNotBeforeMillis;
      int lootMissCount;
      int retryBackoffLevel;
      private static final long UNKNOWN_DISPLAYED_REMAINING_SECONDS = -1L;

      ChestInfo() {
         this.lastDisplayedRemainingSeconds = UNKNOWN_DISPLAYED_REMAINING_SECONDS;
         this.nearChestSinceMillis = 0L;
         this.readyObservedAtMillis = 0L;
         this.expiredReadyAtMillis = 0L;
         this.retryNotBeforeMillis = 0L;
         this.lootMissCount = 0;
         this.retryBackoffLevel = 0;
      }
   }

   private record Claim(Object owner, long until) {
   }

   private record ClaimKey(int anarchy, BlockPos pos) {
   }

   public enum Phase {
      FARM,
      CHECK,
      CALM,
      SAVE,
      RESTOCK,
      BACK,
      DRINK,
      TOUR,
      RUSH,
      LOOT,
      FLEE,
      DEPOSIT,
      END_JUMP,
      END_RUN,
      END_DIVE,
      END_POTS,
      HUB;
   }

   private record SpotScan(
      String biomeId, boolean deepDark, int chunksSeen, int chunksTotal, int blockEntities, int shriekersTotal, int shriekersOnFloor, BlockPos nearest
   ) {
      String describe(int playerY) {
         return "биом="
            + this.biomeId
            + (this.deepDark ? " (тьма)" : " (НЕ тьма)")
            + " чанки="
            + this.chunksSeen
            + "/"
            + this.chunksTotal
            + " be="
            + this.blockEntities
            + " визжателей="
            + this.shriekersTotal
            + " на этаже(±10)="
            + this.shriekersOnFloor
            + (
               this.nearest == null
                  ? ""
                  : " ближайший=" + this.nearest.getX() + " " + this.nearest.getY() + " " + this.nearest.getZ() + " (мой y=" + playerY + ")"
            );
      }
   }

   static class State {
      AutoLooter.Phase phase = AutoLooter.Phase.FARM;
      AutoLooterTraceRecorder autoLooterTraceRecorder;
      long lastPeriodicPathCancelWallMillis;
      int activeFarmSlot = 2;
      long farmSlotStartedAtMillis = 0L;
      boolean joinCommandSent = false;
      WeakReference<Object> previousLevelReference = null;
      long changedLevelSeenAtMillis = 0L;
      long joinRetryNotBeforeMillis = 0L;
      long joinCommandSentAtMillis = 0L;
      int joinThrottleFailures = 0;
      int hubJoinRetryAttempts = 0;
      final Stopwatch phaseActionTimer = new Stopwatch();
      final Stopwatch targetCheckTimer = new Stopwatch();
      final Stopwatch inventoryActionTimer = new Stopwatch();
      final Stopwatch environmentCheckTimer = new Stopwatch();
      final sg.NeuralRotationSmoother targetRotationState = new sg.NeuralRotationSmoother();
      boolean needsSpeedRestock = false;
      boolean needsInvisibilityRestock = false;
      boolean needsFoodRestock = false;
      boolean speedRestockExhausted = false;
      boolean invisibilityRestockExhausted = false;
      boolean foodRestockExhausted = false;
      BlockPos supplyContainerPosition = null;
      long supplyRayUnstableSinceMillis = 0L;
      int supplyOpenAttempts = 0;
      long supplyRayMissingSinceMillis = 0L;
      int supplyAimRetries = 0;
      long supplyOpenAttemptsStartedAtMillis = 0L;
      boolean supplyReconnectAttempted = false;
      boolean supplyContentsWaitCompleted = false;
      long supplyReopenNotBeforeMillis = 0L;
      long emptySupplyContentsSeenAtMillis = 0L;
      int previousSupplyOccupiedSlotCount = -1;
      long supplyContentsChangedAtMillis = 0L;
      long depositRayMissingSinceMillis = 0L;
      int depositApproachRetries = 0;
      BlockPos cachedAimBlockPosition = null;
      Vec3 cachedAimPoint = null;
      Vec3 cachedAimEyePosition = null;
      BlockPos stableRayBlockPosition = null;
      long stableRayStartedAtMillis = 0L;
      WeakReference<Object> previousWorldReference = null;
      int cachedAnarchy = -1;
      int anarchyCacheSessionTick = -1;
      int excessSupplyReturnFailures = 0;
      boolean restockFailed = false;
      int restockShortageAttempts = 0;
      long restockRetryAtMillis = 0L;
      long speedRestockRetryAtMillis = 0L;
      long drinkStartedAtMillis = 0L;
      long drinkHomeCommandSentAtMillis = 0L;
      int drinkHomeCommandAttempts = 0;
      long anarchyTransitionCompletedAtMillis = 0L;
      final Map<Integer, Map<BlockPos, long[]>> chestHistoryByAnarchy = new HashMap<>();
      final Map<BlockPos, AutoLooter.ChestInfo> chestInfos = new HashMap<>();
      final Map<Integer, Map<BlockPos, AutoLooter.ChestInfo>> chestInfosByAnarchy = new HashMap<>();
      boolean currentAnarchyResolved = false;
      int currentChestMemoryAnarchy = -1;
      BlockPos tourChestPosition = null;
      long tourApproachStartedAtMillis = 0L;
      final AutoLooterPolicy.RelaxGate relaxGate = new AutoLooterPolicy.RelaxGate();
      final AutoLooterPolicy.DeadPathGuard tourDeadPathGuard = new AutoLooterPolicy.DeadPathGuard();
      long lastPathRequestedAtMillis = 0L;
      boolean waitingWanderActive = false;
      BlockPos detourChestPosition = null;
      long detourChosenAtMillis = 0L;
      BlockPos approachedGroundDropPosition = null;
      BlockPos groundDropStandPosition = null;
      long groundDropStandSearchAtMillis = 0L;
      BlockPos groundDropPosition = null;
      long groundDropChosenAtMillis = 0L;
      double bestTourChestDistance;
      long tourNoProgressSinceMillis;
      BlockPos raceChestPosition;
      boolean arrivedBeforeReady;
      boolean waitingAtChest;
      long firstPostReadyOpenAtMillis;
      float previousPlayerHealth;
      float healthBeforeDamage;
      long lastDamageAtMillis;
      long healthRecoveryUntilMillis;
      int trackedPlayerIdentity;
      boolean carryingValuableLoot;
      boolean evadingForeignPlayer;
      boolean wanderUntimedChestTarget;
      long wanderTargetBudgetMillis;
      long lastFleeTickAtMillis;
      BlockPos progressTrackedWanderPosition;
      double bestWanderDistance;
      long wanderLastProgressAtMillis;
      Vec3 idleBreakLookTarget;
      int undepositedLootStackCount;
      int discardableStackCount;
      int consecutiveIncompleteDeposits;
      Map<Integer, double[]> entityDistanceHistory;
      Map<String, Long> avoidedKillerExpiryTimes;
      long trashBeforeSaveStartedAtMillis;
      long trashBeforeSaveDiscardedAtMillis;
      long trashBeforeSaveStationarySinceMillis;
      long fleeTrashStationarySinceMillis;
      boolean wanderStaleTimerTarget;
      boolean wanderDuringDrinking;
      long combatFreeSinceMillis;
      long hubReturnAtMillis;
      long hubWaitChestReadyAtMillis;
      BlockPos hubWaitChestPosition;
      int hubCommandAttempts;
      boolean loadedChunkCountStable;
      int previousLoadedChunkCount;
      long lastChestDiscoveredAtMillis;
      long tourWanderStartedAtMillis;
      int tourChestApproachRadius;
      Map<Integer, BlockPos> farmSpotsByAnarchy;
      boolean farmScanChunksIncomplete;
      final List<ItemStack> retainedInventoryStacks;
      BlockPos lastRequestedPathTarget;
      Map<BlockPos, Long> chestWanderBlacklist;
      boolean chestStandingPointFallback;
      BlockPos runAwayThreatPosition;
      long runAwayPathRequestedAtMillis;
      Vec3 runAwayOrigin;
      int runAwayFailedPathCount;
      long threatFleeRepathNotBeforeMillis;
      boolean wardenSneaking;
      BlockPos chestStandPosition;
      boolean йз;
      final Set<BlockPos> rejectedChestStandPositions;
      double bestChestStandDistance;
      long chestStandProgressAtMillis;
      long chestStandSearchNotBeforeMillis;
      BlockPos threatEscapePosition;
      long threatEscapeStartedAtMillis;
      Goal requestedPathGoal;
      long wardenEscapeUntilMillis;
      String previewContentsFingerprint;
      long lastRaceChestClickAtMillis;
      long lastValuableLootAtMillis;
      long lastUnsuccessfulSaveAtMillis;
      BlockPos waitingChestWanderPosition;
      long waitingChestWanderStartedAtMillis;
      long waitingChestPauseUntilMillis;
      long raceExpectedReadyAtMillis;
      boolean postLootReopen;
      BlockPos returnRaceChestPosition;
      final Stopwatch containerScanTimer;
      final Stopwatch chestTimerNameplateScanTimer;
      final Stopwatch homeReturnCheckTimer;
      final Stopwatch lootSupplyCheckTimer;
      final Stopwatch raceClickTimer;
      final Stopwatch storageSearchTimer;
      final Stopwatch foreignWindowCloseTimer;
      long lastHandInventoryChangeAtMillis;
      long aimStopStartedAtMillis;
      boolean waitingForAimStop;
      BlockPos currentLootChestPosition;
      int lootChestClickAttempts;
      boolean aimingAtInteractionTarget;
      long lastLootPathRequestedAtMillis;
      long smoothRotationTargetAtMillis;
      long containerWindowOpenedAtMillis;
      int previousChestOccupiedSlotCount;
      long chestContentsChangedAtMillis;
      final AutoLooterPolicy.DeadPathGuard lootDeadPathGuard;
      int initialChestSelectedStackCount;
      boolean chestTrashLogged;
      long chestLootStartedAtMillis;
      long nearChestLootStartedAtMillis;
      long lastChestLootTickAtMillis;
      long chestApproachTimeoutMillis;
      long lastMovementAtMillis;
      long lastTourApproachTickAtMillis;
      boolean wanderReadyChestTarget;
      int wanderTargetRadius;
      long wanderTargetArrivalAtMillis;
      long lastWanderPathRetryAtMillis;
      int lastThreatWardenAnger;
      boolean lastThreatWardenApproaching;
      final Stopwatch workflowPulseTimer;
      AutoLooter.Phase previousObservedPhase;
      long phaseStartedAtMillis;
      Vec3 lastProgressPosition;
      long lastProgressAtMillis;
      final AutoLooterPolicy.StuckPushGuard stuckPushGuard;
      boolean forcedSneaking;
      long sneakStartedAtMillis;
      final Stopwatch stuckSneakRepairTimer;
      boolean sneakRepairPulse;
      final Stopwatch endTargetScanTimer;
      BlockPos endTargetPosition;
      int lootedPotCount;
      boolean forwardWalking;
      BlockPos farmDropCheckPosition;
      long farmDropCheckDeadlineMillis;
      long farmDropCheckNotBeforeMillis;
      boolean brushingHeld;
      BlockPos activeBrushedBlockPosition;
      long brushRayMissingSinceMillis;
      boolean brushRequiresStandingAbove;
      final Map<BlockPos, Long> blockTargetCooldowns;
      long endTargetStalledSinceMillis;
      int brushedSandCount;
      boolean endTripLimitReached;
      long hotbarClearReadySinceMillis;
      long farmInteractionCooldownUntilMillis;
      int trackedGroundDropEntityId;
      long groundDropPickupStartedAtMillis;
      final Map<Integer, Long> entityIdCooldowns;
      long endTargetsMissingSinceMillis;
      boolean jumpPulse;
      long raceInitialRemainingSeconds;
      boolean saveRequested;
      int lootedChestCount;
      final Set<BlockPos> lootedChestPositions;
      boolean wanderPathActive;
      BlockPos wanderTargetPosition;
      long wanderTargetStartedAtMillis;
      double ЙЯ;
      long chestRaceStartedAtMillis;
      Vec3 wanderHeading;
      BlockPos wardenEscapePosition;
      long wardenEscapeStartedAtMillis;
      long lastIdleBreakAtMillis;
      long idleBreakIntervalMillis;
      long idleBreakUntilMillis;
      long anarchyArrivalResumeAtMillis;
      long fleeTrashStopStartedAtMillis;
      long fleeTrashDiscardedAtMillis;
      BlockPos lootDepositChestPosition;
      int depositOpenAttempts;
      long rememberedSpeedRemainingSeconds;
      long rememberedInvisibilityRemainingSeconds;
      boolean deathDetected;
      boolean ownsBaritoneRotation;
      final Map<String, String> lastTraceMessages;
      private static final double INITIAL_TOUR_BEST_DISTANCE = Double.MAX_VALUE;
      private static final float INITIAL_TRACKED_HEALTH = 20.0F;
      private static final float INITIAL_HEALTH_BEFORE_DAMAGE = 20.0F;
      private static final double INITIAL_CHEST_STAND_BEST_DISTANCE = Double.MAX_VALUE;
      private static final long DEFAULT_CHEST_APPROACH_TIMEOUT_MILLIS = 20000L;
      private static final double doubleValue = Double.MAX_VALUE;
      private static final long UNKNOWN_REMEMBERED_SPEED_SECONDS = -1L;
      private static final long UNKNOWN_REMEMBERED_INVISIBILITY_SECONDS = -1L;

      State() {
         this.bestTourChestDistance = INITIAL_TOUR_BEST_DISTANCE;
         this.tourNoProgressSinceMillis = 0L;
         this.raceChestPosition = null;
         this.arrivedBeforeReady = false;
         this.waitingAtChest = false;
         this.firstPostReadyOpenAtMillis = 0L;
         this.previousPlayerHealth = INITIAL_TRACKED_HEALTH;
         this.healthBeforeDamage = INITIAL_HEALTH_BEFORE_DAMAGE;
         this.lastDamageAtMillis = 0L;
         this.healthRecoveryUntilMillis = 0L;
         this.trackedPlayerIdentity = 0;
         this.carryingValuableLoot = false;
         this.evadingForeignPlayer = false;
         this.wanderUntimedChestTarget = false;
         this.wanderTargetBudgetMillis = 0L;
         this.lastFleeTickAtMillis = 0L;
         this.progressTrackedWanderPosition = null;
         this.bestWanderDistance = 0.0;
         this.wanderLastProgressAtMillis = 0L;
         this.idleBreakLookTarget = null;
         this.undepositedLootStackCount = 0;
         this.discardableStackCount = 0;
         this.consecutiveIncompleteDeposits = 0;
         this.entityDistanceHistory = new HashMap<>();
         this.avoidedKillerExpiryTimes = new HashMap<>();
         this.trashBeforeSaveStartedAtMillis = 0L;
         this.trashBeforeSaveDiscardedAtMillis = 0L;
         this.trashBeforeSaveStationarySinceMillis = 0L;
         this.fleeTrashStationarySinceMillis = 0L;
         this.wanderStaleTimerTarget = false;
         this.wanderDuringDrinking = false;
         this.combatFreeSinceMillis = 0L;
         this.hubReturnAtMillis = 0L;
         this.hubWaitChestReadyAtMillis = 0L;
         this.hubWaitChestPosition = null;
         this.hubCommandAttempts = 0;
         this.loadedChunkCountStable = false;
         this.previousLoadedChunkCount = -1;
         this.lastChestDiscoveredAtMillis = 0L;
         this.tourWanderStartedAtMillis = 0L;
         this.tourChestApproachRadius = 2;
         this.farmSpotsByAnarchy = new HashMap<>();
         this.farmScanChunksIncomplete = false;
         this.retainedInventoryStacks = new ArrayList<>();
         this.lastRequestedPathTarget = null;
         this.chestWanderBlacklist = new HashMap<>();
         this.chestStandingPointFallback = false;
         this.runAwayThreatPosition = null;
         this.runAwayPathRequestedAtMillis = 0L;
         this.runAwayOrigin = null;
         this.runAwayFailedPathCount = 0;
         this.threatFleeRepathNotBeforeMillis = 0L;
         this.wardenSneaking = false;
         this.chestStandPosition = null;
         this.йз = false;
         this.rejectedChestStandPositions = new HashSet<>();
         this.bestChestStandDistance = INITIAL_CHEST_STAND_BEST_DISTANCE;
         this.chestStandProgressAtMillis = 0L;
         this.chestStandSearchNotBeforeMillis = 0L;
         this.threatEscapePosition = null;
         this.threatEscapeStartedAtMillis = 0L;
         this.requestedPathGoal = null;
         this.wardenEscapeUntilMillis = 0L;
         this.previewContentsFingerprint = null;
         this.lastRaceChestClickAtMillis = 0L;
         this.lastValuableLootAtMillis = 0L;
         this.lastUnsuccessfulSaveAtMillis = 0L;
         this.waitingChestWanderPosition = null;
         this.waitingChestWanderStartedAtMillis = 0L;
         this.waitingChestPauseUntilMillis = 0L;
         this.raceExpectedReadyAtMillis = 0L;
         this.postLootReopen = false;
         this.returnRaceChestPosition = null;
         this.containerScanTimer = new Stopwatch();
         this.chestTimerNameplateScanTimer = new Stopwatch();
         this.homeReturnCheckTimer = new Stopwatch();
         this.lootSupplyCheckTimer = new Stopwatch();
         this.raceClickTimer = new Stopwatch();
         this.storageSearchTimer = new Stopwatch();
         this.foreignWindowCloseTimer = new Stopwatch();
         this.lastHandInventoryChangeAtMillis = 0L;
         this.aimStopStartedAtMillis = 0L;
         this.waitingForAimStop = false;
         this.currentLootChestPosition = null;
         this.lootChestClickAttempts = 0;
         this.aimingAtInteractionTarget = false;
         this.lastLootPathRequestedAtMillis = 0L;
         this.smoothRotationTargetAtMillis = 0L;
         this.containerWindowOpenedAtMillis = 0L;
         this.previousChestOccupiedSlotCount = -1;
         this.chestContentsChangedAtMillis = 0L;
         this.lootDeadPathGuard = new AutoLooterPolicy.DeadPathGuard();
         this.initialChestSelectedStackCount = -1;
         this.chestTrashLogged = false;
         this.chestLootStartedAtMillis = 0L;
         this.nearChestLootStartedAtMillis = 0L;
         this.lastChestLootTickAtMillis = 0L;
         this.chestApproachTimeoutMillis = DEFAULT_CHEST_APPROACH_TIMEOUT_MILLIS;
         this.lastMovementAtMillis = 0L;
         this.lastTourApproachTickAtMillis = 0L;
         this.wanderReadyChestTarget = false;
         this.wanderTargetRadius = 3;
         this.wanderTargetArrivalAtMillis = 0L;
         this.lastWanderPathRetryAtMillis = 0L;
         this.lastThreatWardenAnger = 0;
         this.lastThreatWardenApproaching = false;
         this.workflowPulseTimer = new Stopwatch();
         this.previousObservedPhase = null;
         this.phaseStartedAtMillis = 0L;
         this.lastProgressPosition = null;
         this.lastProgressAtMillis = 0L;
         this.stuckPushGuard = new AutoLooterPolicy.StuckPushGuard();
         this.forcedSneaking = false;
         this.sneakStartedAtMillis = 0L;
         this.stuckSneakRepairTimer = new Stopwatch();
         this.sneakRepairPulse = false;
         this.endTargetScanTimer = new Stopwatch();
         this.endTargetPosition = null;
         this.lootedPotCount = 0;
         this.forwardWalking = false;
         this.farmDropCheckPosition = null;
         this.farmDropCheckDeadlineMillis = 0L;
         this.farmDropCheckNotBeforeMillis = 0L;
         this.brushingHeld = false;
         this.activeBrushedBlockPosition = null;
         this.brushRayMissingSinceMillis = 0L;
         this.brushRequiresStandingAbove = false;
         this.blockTargetCooldowns = new HashMap<>();
         this.endTargetStalledSinceMillis = 0L;
         this.brushedSandCount = 0;
         this.endTripLimitReached = false;
         this.hotbarClearReadySinceMillis = 0L;
         this.farmInteractionCooldownUntilMillis = 0L;
         this.trackedGroundDropEntityId = -1;
         this.groundDropPickupStartedAtMillis = 0L;
         this.entityIdCooldowns = new HashMap<>();
         this.endTargetsMissingSinceMillis = 0L;
         this.jumpPulse = false;
         this.raceInitialRemainingSeconds = 0L;
         this.saveRequested = false;
         this.lootedChestCount = 0;
         this.lootedChestPositions = new HashSet<>();
         this.wanderPathActive = false;
         this.wanderTargetPosition = null;
         this.wanderTargetStartedAtMillis = 0L;
         this.ЙЯ = doubleValue;
         this.chestRaceStartedAtMillis = 0L;
         this.wanderHeading = null;
         this.wardenEscapePosition = null;
         this.wardenEscapeStartedAtMillis = 0L;
         this.lastIdleBreakAtMillis = 0L;
         this.idleBreakIntervalMillis = 0L;
         this.idleBreakUntilMillis = 0L;
         this.anarchyArrivalResumeAtMillis = 0L;
         this.fleeTrashStopStartedAtMillis = 0L;
         this.fleeTrashDiscardedAtMillis = 0L;
         this.lootDepositChestPosition = null;
         this.depositOpenAttempts = 0;
         this.rememberedSpeedRemainingSeconds = UNKNOWN_REMEMBERED_SPEED_SECONDS;
         this.rememberedInvisibilityRemainingSeconds = UNKNOWN_REMEMBERED_INVISIBILITY_SECONDS;
         this.deathDetected = false;
         this.ownsBaritoneRotation = false;
         this.lastTraceMessages = new HashMap<>();
      }
   }
}
