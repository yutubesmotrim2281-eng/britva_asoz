package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.utils.BetterBlockPos;
import baritone.behavior.PathingBehavior;
import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.api.Modules;
import britva.client.render.ColorUtils;
import britva.client.screen.basefinder.BaseFinderGui;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import britva.client.setting.SliderSetting;
import britva.client.setting.TextSetting;
import britva.client.util.movement.MovementDirectionUtils;
import britva.client.util.time.Stopwatch;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import sg.FlightDebugLog;
import sg.LazyValue;
import sg.ClientTraceLog;
import sg.BaseFinderRouteStore;
import sg.BaseFinderBaseStore;
import sg.InverseCameraBobbing;
import sg.BaseFinderTarget;
import sg.WorldLineQuads;
import sg.BaseFinderChunkStore;
import com.mojang.blaze3d.vertex.BufferUploader;

public class BaseFinder extends Module {
   public static final sg.LazyValue<BaseFinder> INSTANCE = sg.LazyValue.of(() -> Module.getModule(BaseFinder.class));
   private final SliderSetting worldBorder;
   private final SliderSetting shrinkChunks;
   private final BooleanSetting flightEnabled;
   private final SliderSetting flightSpeed;
   private final SliderSetting segmentLength;
   private final SliderSetting nextPointPercent;
   private final SliderSetting heightAboveGround;
   private final BooleanSetting debug;
   private final BooleanSetting exploreCaves;
   private final SliderSetting caveRadius;
   private final SliderSetting scanSpeed;
   private final BooleanSetting hudEnabled;
   private final BooleanSetting espEnabled;
   private final BooleanSetting tracersEnabled;
   private final TextSetting targetIdsText;
   private final Set<String> selectedTargetIds;
   private String cachedTargetIdsText;
   private final KeybindSetting openMenu;
   private final TextSetting heightRangesText;
   private final Map<String, int[]> targetHeightRanges;
   private String cachedHeightRangesText;
   private static final int Кь = Integer.MIN_VALUE;
   private static final double doubleValue9 = 48.0;
   private static final double doubleValue120 = 8.0;
   private static final int К必 = 6;
   private static final int К0 = 4;
   private static final long н5 = 1500L;
   private static final int Кс = 3;
   private static final long н衣 = 400L;
   private static final int Ку = 6;
   private static final long нЪ = 5000L;
   private static final long нЧ = 500L;
   private static final long нп = 400L;
   private static final int К3 = 4;
   private static final int КП = 8;
   private static final int Кэ = 48;
   private static final int К1 = 4;
   private static final int КО = 50;
   private static final int Кз = 4;
   private static final double doubleValue117 = 0.25;
   private static volatile Set<Block> selectedTargetBlocks = Set.of();
   private static final int КС = 20000;
   private static final double doubleValue2 = 4.0;
   private static final double doubleValue119 = 24.0;
   private static final double doubleValue10 = 0.15;
   private static final double doubleValue112 = 0.6;
   private static final long нР = 1200L;
   private static final long нМ = 4000L;
   private static final int КЗ = 2;
   private static final int КЮ = 14;
   private static final long нб = 12000L;
   private static final long нГ = 1500L;
   private static final int КЛ = 3;
   private static final double doubleValue5 = 400.0;
   private static final double doubleValue8 = 3.0;
   private static final double doubleValue4 = 3.0;
   private static final long нЕ = 6000L;
   private static final long ню = 15000L;
   private static final double doubleValue118 = 12.0;
   private static final int К_ = 8;
   private static final long нТ = 2000L;
   private static final int Км = 24;
   private static final int[][] CORNER_SIGNS = new int[][]{{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
   private static final Map<Object, BaseFinder.State> sessionStates = new WeakHashMap<>();
   private static Object activeSessionKey;
   private BaseFinder.State state;
   private static final double doubleValue114 = 1.5;
   private static final double doubleValue110 = 0.51;
   private static final float шь = 1.0F;
   private static final int КШ = 2048;
   private static List<sg.BaseFinderBaseStore.Base> cachedBases = List.of();
   private static long renderCacheUpdatedAt;
   private static List<BlockPos> renderedBlocks = List.of();
   private static List<BlockPos> baseFallbackCenters = List.of();
   private static List<BlockPos> tracerCenters = List.of();
   private static boolean renderLimitExceeded;
   private static final double doubleValue3 = 0.42;
   private static final float ш必 = 0.05F;
   private static final double doubleValue = 0.5;
   private static final int Кд = 8;
   private static final int intValue30 = 60;
   private static final int intValue24 = 3;
   private static final int intValue21 = 8;
   private static final int intValue20 = 24;
   private static final long нИ = 120000L;
   private static final double doubleValue121 = 0.22;
   private static final long нА = 12000L;
   private static final double doubleValue113 = 0.45;
   private static final double doubleValue111 = 0.3;
   private static final long нЯ = 20000L;
   private static final long нO = 20000L;
   private static final double doubleValue116 = 4.0;
   private static final long нф = 2500L;
   private static final long ны = 240000L;
   private static final long нь = 180000L;
   private static final int[][] CARDINAL_OFFSETS = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
   private static final int intValue31 = 4000;
   private static final int intValue22 = 2;
   private static final int[][] BASALT_NEIGHBOR_OFFSETS = createBasaltNeighborOffsets();
   private static final int intValue28 = 3;
   private static final double doubleValue82 = 8.0;
   private static final int intValue27 = 512;
   private static final int intValue29 = -64;
   private static final int intValue26 = 320;
   private static final int intValue25 = -64;
   private static final int intValue23 = 30;
   private static final String TARGET_ID_PARSE_DELIMITER = ",";
   private static final String TARGET_ID_SAVE_DELIMITER = ",";
   private static final String HEIGHT_RANGE_ENTRY_DELIMITER = ";";
   private static final String HEIGHT_RANGE_VALUE_DELIMITER = ":";
   private static final String MODULE_NAME = "BaseFinder";
   private static final String DESCRIPTION = "Облёт границ мира с записью пройденных чанков";
   private static final String WORLD_BORDER_LABEL = "Граница мира";
   private static final float DEFAULT_WORLD_BORDER = 3000.0F;
   private static final float MIN_WORLD_BORDER = 500.0F;
   private static final float MAX_WORLD_BORDER = 15000.0F;
   private static final float WORLD_BORDER_STEP = 100.0F;
   private static final String RING_SHRINK_LABEL = "Сужение, чанков";
   private static final float DEFAULT_RING_SHRINK_CHUNKS = 1.5F;
   private static final float MIN_RING_SHRINK_CHUNKS = 0.5F;
   private static final float MAX_RING_SHRINK_CHUNKS = 8.0F;
   private static final float RING_SHRINK_CHUNKS_STEP = 0.5F;
   private static final String FLIGHT_LABEL = "Полёт";
   private static final String FLIGHT_SPEED_LABEL = "Скорость полёта";
   private static final float MIN_FLIGHT_SPEED = 0.5F;
   private static final float MAX_FLIGHT_SPEED = 4.0F;
   private static final float FLIGHT_SPEED_STEP = 0.05F;
   private static final String SEGMENT_LENGTH_LABEL = "Длина отрезка";
   private static final float DEFAULT_SEGMENT_LENGTH = 100.0F;
   private static final float MIN_SEGMENT_LENGTH = 32.0F;
   private static final float MAX_SEGMENT_LENGTH = 256.0F;
   private static final float SEGMENT_LENGTH_STEP = 4.0F;
   private static final String NEXT_POINT_PERCENT_LABEL = "Следующая точка, %";
   private static final float DEFAULT_NEXT_POINT_PERCENT = 90.0F;
   private static final float MIN_NEXT_POINT_PERCENT = 50.0F;
   private static final float MAX_NEXT_POINT_PERCENT = 99.0F;
   private static final String HEIGHT_ABOVE_GROUND_LABEL = "Высота над землёй";
   private static final float DEFAULT_HEIGHT_ABOVE_GROUND = 3.0F;
   private static final float MAX_HEIGHT_ABOVE_GROUND = 32.0F;
   private static final String DEBUG_LABEL = "Дебаг";
   private static final String EXPLORE_CAVES_LABEL = "Обследовать пещеры";
   private static final String CAVE_RADIUS_LABEL = "Радиус пещеры";
   private static final float DEFAULT_CAVE_RADIUS = 96.0F;
   private static final float MIN_CAVE_RADIUS = 32.0F;
   private static final float MAX_CAVE_RADIUS = 256.0F;
   private static final float CAVE_RADIUS_STEP = 16.0F;
   private static final String SCAN_SPEED_LABEL = "Скорость скана";
   private static final float DEFAULT_SCAN_SPEED = 4.0F;
   private static final float MAX_SCAN_SPEED = 32.0F;
   private static final String HUD_LABEL = "HUD";
   private static final String ESP_LABEL = "ЕСП";
   private static final String TRACERS_LABEL = "Трейсеры";
   private static final String SEARCH_TARGETS_LABEL = "Цели поиска";
   private static final String DEFAULT_TARGET_ID_DELIMITER = ",";
   private static final String MENU_LABEL = "Меню";
   private static final String OPEN_MENU_ACTION = "Открыть";
   private static final String HEIGHT_RANGES_LABEL = "Высоты";
   private static final String ALIAS_BASE = "база";
   private static final String ALIAS_SCOUTING = "разведка";
   private static final String ALIAS_BORDERS = "границы";
   private static final String ALIAS_PATROL = "облёт";
   private static final String ALIAS_CHUNKS = "чанки";
   private static final String ALIAS_BASE_FINDER = "basefinder";
   private static final String ENABLE_LOG_FLIGHT_YES = "да";
   private static final String ENABLE_LOG_FLIGHT_NO = "нет";
   private static final long SESSION_READY_RECHECK_MILLIS = 5000L;
   private static final String RESET_LOG_UNKNOWN_SERVER = "?";
   private static final float RESTORED_PLAYER_FLIGHT_SPEED = 0.05F;
   private static final long RENDER_CACHE_INTERVAL_MILLIS = 500L;
   private static final float TRACER_ALPHA = 0.85F;
   private static final double TRACER_PIXEL_WIDTH = 1.5;
   private static final double ESP_BLOCK_CENTER_X = 0.5;
   private static final double ESP_BLOCK_CENTER_Y = 0.5;
   private static final double ESP_BLOCK_CENTER_Z = 0.5;
   private static final double ESP_MIN_X_PADDING = 0.51;
   private static final double ESP_MIN_Y_PADDING = 0.51;
   private static final double ESP_MIN_Z_PADDING = 0.51;
   private static final double ESP_MAX_X_PADDING = 0.51;
   private static final double ESP_MAX_Y_PADDING = 0.51;
   private static final double ESP_MAX_Z_PADDING = 0.51;
   private static final double BASE_BOX_CENTER_X = 0.5;
   private static final double BASE_BOX_CENTER_Y = 0.5;
   private static final double BASE_BOX_CENTER_Z = 0.5;
   private static final double BASE_BOX_MIN_X_PADDING = 1.5;
   private static final double BASE_BOX_MIN_Y_PADDING = 1.5;
   private static final double BASE_BOX_MIN_Z_PADDING = 1.5;
   private static final double BASE_BOX_MAX_X_PADDING = 1.5;
   private static final double BASE_BOX_MAX_Y_PADDING = 1.5;
   private static final double BASE_BOX_MAX_Z_PADDING = 1.5;
   private static final double TRACER_TARGET_CENTER_X = 0.5;
   private static final double TRACER_TARGET_CENTER_Y = 0.5;
   private static final double TRACER_TARGET_CENTER_Z = 0.5;
   private static final double MIN_RENDER_RADIUS = 64.0;
   private static final double RENDER_BLOCKS_PER_CHUNK = 16.0;
   private static final String RENDER_LIMIT_LOG_CATEGORY = "подсветка";
   private static final String RENDER_LIMIT_MESSAGE = "находок в радиусе больше 2048 — рисую ближайшие";
   private static final String MISSING_FLIGHT_MESSAGE = "§e[BaseFinder] Сервер не выдал полёт";
   private static final double MANUAL_FLIGHT_JUMP_VELOCITY = 0.42;
   private static final double MIN_MANUAL_MOVEMENT_LENGTH_SQUARED = 1.0E-8;
   private static final double MIN_AXIS_MOVEMENT_LENGTH_SQUARED = 1.0E-8;
   private static final double MIN_COLLISION_SAMPLE_DISTANCE = 1.0E-4;
   private static final double COLLISION_SAMPLE_STEP = 0.5;
   private static final long MILLIS_PER_SECOND_ELAPSED = 1000L;
   private static final double MIN_SEGMENT_DIRECTION_X_DISTANCE = 1.0E-6;
   private static final double MIN_SEGMENT_DIRECTION_Z_DISTANCE = 1.0E-6;
   private static final double MIN_UNLOADED_SEGMENT_LENGTH = 24.0;
   private static final double MIN_SEGMENT_DISTANCE = 1.0E-6;
   private static final double FIRST_LOADED_TERRAIN_SAMPLE = 8.0;
   private static final int UNLOADED_SEGMENT_TERRAIN = Integer.MIN_VALUE;
   private static final double LOADED_TERRAIN_SAMPLE_STEP = 8.0;
   private static final double LOADED_TERRAIN_END_MARGIN = 8.0;
   private static final double SEGMENT_REACHED_DISTANCE = 4.0;
   private static final double PERCENT_SCALE = 100.0;
   private static final float BLOCKS_PER_SHRINK_CHUNK = 16.0F;
   private static final double INITIAL_NEAREST_CORNER_DISTANCE = Double.MAX_VALUE;
   private static final int ABSENT_PREVIOUS_GOAL_HEIGHT = Integer.MIN_VALUE;
   private static final int UNKNOWN_NEW_GOAL_HEIGHT = Integer.MIN_VALUE;
   private static final String GOAL_REASON_NEW_POINT = "новая точка";
   private static final int UNKNOWN_CURRENT_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final String GOAL_REASON_UNSEEN_TERRAIN = "рельеф не виден";
   private static final long GOAL_RISE_WAIT_MILLIS = 400L;
   private static final String GOAL_REASON_WAIT_FOR_SMALL_RISE = "подъём мелкий, жду";
   private static final String GOAL_REASON_RISE = "подъём";
   private static final long GOAL_FALL_WAIT_MILLIS = 1500L;
   private static final String GOAL_REASON_FALL = "снижение";
   private static final String GOAL_REASON_HOLD = "держу";
   private static final long GOAL_CHANGE_WINDOW_MILLIS = 5000L;
   private static final String GOAL_LOG_CATEGORY = "цель";
   private static final int UNKNOWN_LOGGED_PREVIOUS_HEIGHT = Integer.MIN_VALUE;
   private static final String ABSENT_PREVIOUS_HEIGHT_TEXT = "нет";
   private static final int UNKNOWN_LOGGED_MEASURED_HEIGHT = Integer.MIN_VALUE;
   private static final String ABSENT_MEASURED_HEIGHT_TEXT = "нет";
   private static final String GOAL_OSCILLATION_LOG_CATEGORY = "ВНИМАНИЕ";
   private static final String GOAL_OSCILLATION_MESSAGE = "цель дёргается: 6 перестановок за 5000 мс — путь не успевает считаться, бот будет стоять";
   private static final double TERRAIN_LOOKAHEAD_DISTANCE = 48.0;
   private static final int INITIAL_MAX_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final double MIN_TERRAIN_DIRECTION_DISTANCE = 1.0E-6;
   private static final int UNKNOWN_SAMPLED_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final int UNINITIALIZED_SAMPLED_MAX_HEIGHT = Integer.MIN_VALUE;
   private static final double TERRAIN_SAMPLE_STEP = 8.0;
   private static final int UNKNOWN_TARGET_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final int UNINITIALIZED_TARGET_MAX_HEIGHT = Integer.MIN_VALUE;
   private static final int UNKNOWN_MAX_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final int UNKNOWN_COMPUTED_GOAL_HEIGHT = Integer.MIN_VALUE;
   private static final int UNKNOWN_MISSING_LEVEL_HEIGHT = Integer.MIN_VALUE;
   private static final int UNKNOWN_MISSING_CHUNK_HEIGHT = Integer.MIN_VALUE;
   private static final int UNKNOWN_EMPTY_HEIGHTMAP_HEIGHT = Integer.MIN_VALUE;
   private static final double MAX_VISITED_INTERPOLATION_DISTANCE = 64.0;
   private static final double VISITED_INTERPOLATION_STEP = 4.0;
   private static final int UNKNOWN_CAVE_ENTRANCE_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final double CAVE_NODE_CENTER_X = 0.5;
   private static final double CAVE_NODE_CENTER_Z = 0.5;
   private static final double CAVE_NODE_MIN_X_PADDING = 0.32;
   private static final double CAVE_NODE_MIN_Y_OFFSET = 0.05;
   private static final double CAVE_NODE_MIN_Z_PADDING = 0.32;
   private static final double CAVE_NODE_MAX_X_PADDING = 0.32;
   private static final double CAVE_NODE_MAX_Y_OFFSET = 1.85;
   private static final double CAVE_NODE_MAX_Z_PADDING = 0.32;
   private static final double INITIAL_NEAREST_CAVE_NODE_DISTANCE = Double.MAX_VALUE;
   private static final String CAVE_ENTRY_LOG_CATEGORY = "пещера";
   private static final String CAVE_ENTRANCE_LOST_REASON = "вход потерян";
   private static final double CAVE_ENTRY_HEIGHT_TOLERANCE = 0.6;
   private static final String CAVE_SWEEP_BEGIN_LOG_CATEGORY = "пещера";
   private static final String CAVE_SWEEP_BEGIN_MESSAGE = "внутри, начинаю обход";
   private static final long CAVE_ENTRY_TIMEOUT_MILLIS = 120000L;
   private static final String CAVE_ENTRY_TIMEOUT_REASON = "не прокопался за отведённое время";
   private static final double SHAFT_COLUMN_CENTER_X = 0.5;
   private static final double SHAFT_COLUMN_CENTER_Z = 0.5;
   private static final String SHAFT_MISSING_LEVEL_REASON = "мир пропал";
   private static final double SHAFT_MOVEMENT_CENTER_X = 0.5;
   private static final double SHAFT_MOVEMENT_CENTER_Z = 0.5;
   private static final double SHAFT_CENTER_DISTANCE_SQUARED = 0.2025;
   private static final double SHAFT_FEET_Y_EPSILON = 0.05;
   private static final double SHAFT_DESCENT_Y_TOLERANCE = 0.2;
   private static final double SHAFT_DESCENT_TARGET_Y_OFFSET = 0.3;
   private static final double MIN_SHAFT_VERTICAL_VELOCITY = -0.22;
   private static final double MAX_SHAFT_VERTICAL_VELOCITY = 0.22;
   private static final double MIN_SHAFT_X_VELOCITY = -0.2;
   private static final double MAX_SHAFT_X_VELOCITY = 0.2;
   private static final double MIN_SHAFT_Z_VELOCITY = -0.2;
   private static final double MAX_SHAFT_Z_VELOCITY = 0.2;
   private static final double SHAFT_DESCENT_DIG_Y_OFFSET = 0.3;
   private static final double SHAFT_DIG_REACH_Y_TOLERANCE = 0.6;
   private static final long BLOCK_DIG_TIMEOUT_MILLIS = 12000L;
   private static final float MAX_BLOCK_DIG_TICKS = 240.0F;
   private static final float TOOL_SPEED_IMPROVEMENT_THRESHOLD = 0.01F;
   private static final double LOOK_TARGET_CENTER_X = 0.5;
   private static final double LOOK_TARGET_CENTER_Y = 0.5;
   private static final double LOOK_TARGET_CENTER_Z = 0.5;
   private static final double YAW_DEGREES_PER_HALF_TURN = 180.0;
   private static final double YAW_RADIANS_PER_HALF_TURN = Math.PI;
   private static final float LOOK_YAW_OFFSET = 90.0F;
   private static final double PITCH_DEGREES_PER_HALF_TURN = 180.0;
   private static final double PITCH_RADIANS_PER_HALF_TURN = Math.PI;
   private static final long CAVE_SWEEP_TIMEOUT_MILLIS = 240000L;
   private static final String CAVE_SWEEP_TIMEOUT_REASON = "пещера бесконечная, ухожу";
   private static final double CAVE_REACH_TARGET_CENTER_X = 0.5;
   private static final double CAVE_REACH_TARGET_CENTER_Y = 0.5;
   private static final double CAVE_REACH_TARGET_CENTER_Z = 0.5;
   private static final double CAVE_NODE_REACHED_DISTANCE_SQUARED = 16.0;
   private static final long CAVE_NODE_TIMEOUT_MILLIS = 2500L;
   private static final String CAVE_NODE_UNREACHABLE_LOG_CATEGORY = "пещера";
   private static final String CAVE_SWEEP_COMPLETE_REASON = "обошёл всё, ходов больше нет";
   private static final int UNKNOWN_CAVE_EXIT_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final double CAVE_EXIT_HEIGHT_TOLERANCE = 1.5;
   private static final String CAVE_EXIT_COMPLETE_LOG_CATEGORY = "пещера";
   private static final String CAVE_EXIT_COMPLETE_MESSAGE = "вернулся к облёту";
   private static final long SHAFT_APPROACH_TIMEOUT_MILLIS = 20000L;
   private static final String SHAFT_FALLBACK_LOG_CATEGORY = "пещера";
   private static final String SHAFT_FALLBACK_MESSAGE = "до шахты не добрался — копаю вверх отсюда";
   private static final long CAVE_EXIT_RETRY_MILLIS = 1200L;
   private static final String CAVE_EXIT_RETRY_LOG_CATEGORY = "пещера";
   private static final long CAVE_EXIT_TIMEOUT_MILLIS = 180000L;
   private static final String CAVE_EXIT_FAILED_LOG_CATEGORY = "пещера";
   private static final long CAVE_SEARCH_COOLDOWN_MILLIS = 20000L;
   private static final String CAVE_EXIT_BEGIN_LOG_CATEGORY = "пещера";
   private static final double CAVE_SEARCH_INTERVAL_MILLIS = 1500.0;
   private static final double SCAN_BACKLOG_LOG_INTERVAL_MILLIS = 2000.0;
   private static final String SCAN_BACKLOG_LOG_CATEGORY = "скан";
   private static final double CHUNK_SCAN_INTERVAL_MILLIS = 400.0;
   private static final double SCAN_CACHE_MOVEMENT_DISTANCE_SQUARED = 0.0625;
   private static final double CHUNK_SCAN_RADIUS_SQUARED = 2500.0;
   private static final long SCAN_RATE_INTERVAL_MILLIS = 1000L;
   private static final double SCAN_RATE_MILLIS_PER_SECOND = 1000.0;
   private static final double ODD_BASALT_CLUSTER_DISTANCE_SQUARED = 64.0;
   private static final String HEIGHT_RANGE_FINGERPRINT_PREFIX = "y:";
   private static final String CAVE_FINGERPRINT_SUFFIX = "+пещеры";
   private static final String TARGET_CHANGE_LOG_CATEGORY = "цели";
   private static final String TARGET_CHANGE_MESSAGE = "§7[BaseFinder] Список целей изменился — осматриваю округу заново";
   private static final double ENTITY_SCAN_BLOCKS_PER_CHUNK = 16.0;
   private static final String DISABLED_STATUS = "Выключено";
   private static final String FLYING_STATUS = "Лечу и смотрю по сторонам";
   private static final String SCANNING_STATUS = "Смотрю по сторонам";
   private static final String FLIGHT_REVOKED_MESSAGE = "§e[BaseFinder] Сервер снял полёт — иду пешком";
   private static final String FLIGHT_REVOKED_TRACE = "права на полёт нет, иду пешком";
   private static final double STUCK_DIG_DETOUR_DISTANCE = 3.0;
   private static final double NORMAL_DIG_DETOUR_DISTANCE = 400.0;
   private static final String AIR_PATH_ENABLED_TRACE = "воздушные маршруты включены, путь пересобираю";
   private static final double FLIGHT_TAKEOFF_VELOCITY = 0.15;
   private static final long GROUND_CONTACT_BOOST_WINDOW_MILLIS = 4000L;
   private static final String GROUND_CONTACT_LOG_KEY = "base-ground";
   private static final long GROUND_CONTACT_LOG_INTERVAL_MILLIS = 1000L;
   private static final String GROUND_CONTACT_LOG_CATEGORY = "разведка";
   private static final long GROUND_CONTACT_BOOST_DECAY_MILLIS = 12000L;
   private static final double STUCK_RISE_VELOCITY = 0.6;
   private static final long FLIGHT_ABILITIES_SYNC_INTERVAL_MILLIS = 250L;
   private static final double STALE_PATH_DESTINATION_DISTANCE_SQUARED = 144.0;
   private static final String XRAY_BARITONE_MODULE = "XrayBaritone";
   private static final String MINE_BARITONE_MODULE = "MineBaritone";
   private static final String AUTO_LOOTER_MODULE = "AutoLooter";
   private static final long STUCK_RISE_GRACE_MILLIS = 1500L;
   private static final double MOVEMENT_PROGRESS_DISTANCE = 3.0;
   private static final long STUCK_TIMEOUT_MILLIS = 6000L;
   private static final long STUCK_DIG_DETOUR_MILLIS = 15000L;
   private static final String STUCK_SKIP_POINT_ACTION = "бросаю точку и беру новую";
   private static final long STUCK_RISE_DURATION_MILLIS = 1200L;
   private static final String STUCK_RISE_ACTION = "всплываю";
   private static final String STUCK_REBUILD_PATH_ACTION = "пересобираю путь";
   private static final String STUCK_LOG_CATEGORY = "ВНИМАНИЕ";
   private static final long SESSION_MAINTENANCE_INTERVAL_MILLIS = 2000L;
   private static final String MAINTENANCE_FLIGHT_YES = "да";
   private static final String MAINTENANCE_FLIGHT_NO = "нет";
   private static final String TRACE_CATEGORY = "base";
   private static final long TICK_LOG_INTERVAL_MILLIS = 500L;
   private static final double UNKNOWN_LOGGED_HORIZONTAL_DELTA = -1.0;
   private static final double UNKNOWN_LOGGED_VERTICAL_DELTA = -1.0;
   private static final String TICK_POSITION_PREFIX = "поз=";
   private static final String TICK_MOVEMENT_PREFIX = " сдвиг=";
   private static final String TICK_MOVEMENT_SEPARATOR = "/";
   private static final String TICK_SPEED_PREFIX = " скор=";
   private static final String TICK_ON_GROUND_MARKER = " НАЗЕМЛЕ";
   private static final String TICK_INSIDE_BLOCK_MARKER = " ВБЛОКЕ";
   private static final String TICK_CHUNK_COUNT_PREFIX = " чанков=";
   private static final String TICK_BASE_COUNT_PREFIX = " баз=";
   private static final String TICK_FLYING_PREFIX = " полёт=";
   private static final String TICK_FLYING_YES = "да";
   private static final String TICK_FLYING_NO = "нет";
   private static final String TICK_FLIGHT_PERMISSION_PREFIX = " право=";
   private static final String TICK_FLIGHT_PERMISSION_YES = "да";
   private static final String TICK_FLIGHT_PERMISSION_NO = "нет";
   private static final String TICK_FLIGHT_SPEED_PREFIX = " скорость=";
   private static final String TICK_LOG_KEY = "base-tick";
   private static final long TICK_LOG_RATE_LIMIT_MILLIS = 500L;
   private static final String TICK_LOG_CATEGORY = "разведка";
   private static final String DEBUG_CAVE_NODE_PREFIX = " | пещера: узел=";
   private static final String DEBUG_ABSENT_CAVE_NODE = "нет";
   private static final String DEBUG_CAVE_ENTRANCE_PREFIX = " вход=";
   private static final String DEBUG_ABSENT_CAVE_ENTRANCE = "нет";
   private static final String DEBUG_VISITED_CAVE_NODES_PREFIX = " пройдено=";
   private static final String DEBUG_QUEUED_CAVE_NODES_PREFIX = " в очереди=";
   private static final String DEBUG_SHAFT_COLUMN_PREFIX = " | шахта: колонна=";
   private static final String DEBUG_SHAFT_ENTRY_HEIGHT_PREFIX = " сверху=";
   private static final String DEBUG_AT_SHAFT_COLUMN_PREFIX = " наколонне=";
   private static final String DEBUG_AT_SHAFT_YES = "да";
   private static final String DEBUG_AT_SHAFT_NO = "НЕТ";
   private static final String DEBUG_DIGGING_BLOCK_PREFIX = " бью=";
   private static final String DEBUG_ABSENT_DIGGING_BLOCK = "нет";
   private static final String DEBUG_DIGGING_HARDNESS_PREFIX = " твёрдость=";
   private static final String DEBUG_DIGGING_DURATION_PREFIX = " держу=";
   private static final String DEBUG_DIGGING_DURATION_SUFFIX = "мс)";
   private static final String DEBUG_GOAL_PREFIX = " | цель=";
   private static final String DEBUG_ABSENT_GOAL = "нет";
   private static final String DEBUG_SEGMENT_TARGET_PREFIX = " точка=";
   private static final String DEBUG_FINAL_SEGMENT_SUFFIX = "(конец)";
   private static final String DEBUG_SEGMENT_LENGTH_PREFIX = " отрезок=";
   private static final String DEBUG_SEGMENT_REMAINING_PREFIX = " осталось=";
   private static final String DEBUG_UNKNOWN_SEGMENT_REMAINING = "?";
   private static final String DEBUG_PATHING_PREFIX = " | путь=";
   private static final String DEBUG_PATHING_YES = "идёт";
   private static final String DEBUG_PATHING_NO = "НЕТ";
   private static final String DEBUG_GOAL_PROCESS_PREFIX = " процесс=";
   private static final String DEBUG_GOAL_PROCESS_ACTIVE = "жив";
   private static final String DEBUG_GOAL_PROCESS_INACTIVE = "СПИТ";
   private static final String DEBUG_BARITONE_GOAL_PREFIX = " целья=";
   private static final String DEBUG_ABSENT_BARITONE_GOAL = "нет";
   private static final String DEBUG_PATH_LENGTH_PREFIX = " сегмент=";
   private static final String DEBUG_PATH_DESTINATION_PREFIX = " конец=";
   private static final String DEBUG_UNKNOWN_PATH_DESTINATION = "?";
   private static final String DEBUG_PATH_REACHES_GOAL = " ДОЦЕЛИ";
   private static final String DEBUG_PATH_TRUNCATED = " ОБРЫВОК";
   private static final String DEBUG_ABSENT_PATH_SEGMENT = " сегмента НЕТ";
   private static final String DEBUG_PATH_SNAPSHOT_FAILURE_PREFIX = " | путь: слепок оборван ";
   private static final String DEBUG_TERRAIN_SAMPLES_PREFIX = " | рельеф: проб ";
   private static final String DEBUG_CLEARANCE_RAISES_PREFIX = " подъём клетки +";
   private static final String DEBUG_PLAYER_TERRAIN_PREFIX = " земля=";
   private static final String DEBUG_TARGET_TERRAIN_PREFIX = " вцели=";
   private static final String DEBUG_FLIGHT_PERMISSION_PREFIX = " | полёт: право=";
   private static final String DEBUG_FLYING_PREFIX = " летим=";
   private static final String DEBUG_BARITONE_FLIGHT_ALLOWED_PREFIX = " разрешён=";
   private static final String DEBUG_BARITONE_FLIGHT_MODE_PREFIX = " режим=";
   private static final String DEBUG_BARITONE_STRAIGHT_FLIGHT_PREFIX = " прямая=";
   private static final String DEBUG_BARITONE_FLIGHT_SPEED_PREFIX = " скорость=";
   private static final String DEBUG_BARITONE_DIGGING_PREFIX = " копка=";
   private static final String DEBUG_STUCK_DURATION_PREFIX = " | стоим=";
   private static final String DEBUG_CONSECUTIVE_STUCK_PREFIX = "мс подряд=";
   private static final String DEBUG_DIG_DETOUR_MARKER = " КОПКА-РАЗРЕШЕНА";
   private static final String DEBUG_RISE_MARKER = " ВСПЛЫВАЮ";
   private static final long PRIMARY_PATH_TIMEOUT_MILLIS = 500L;
   private static final long FAILURE_PATH_TIMEOUT_MILLIS = 1500L;
   private static final long PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS = 1000L;
   private static final long PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS = 2000L;
   private static final String COORDINATE_FORMAT = "%.2f";
   private static final int UNKNOWN_FORMATTED_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final String UNKNOWN_TERRAIN_HEIGHT_TEXT = "?";
   private static final String NO_SESSION_DATA_TEXT = "нет данных";
   private static final String CAVE_ENTRY_SETTING_DISPLAY = "прокапываюсь в пещеру";
   private static final String CAVE_EXIT_SETTING_DISPLAY = "выбираюсь наверх";
   private static final double RENDER_SORT_CENTER_X = 0.5;
   private static final double RENDER_SORT_CENTER_Y = 0.5;
   private static final double RENDER_SORT_CENTER_Z = 0.5;

   private void scanEntities(ClientLevel level, LocalPlayer player, String dimension, String sessionLabel) {
      double scanRadius = (this.scanChunkRadius() + 1) * ENTITY_SCAN_BLOCKS_PER_CHUNK;
      double scanRadiusSquared = scanRadius * scanRadius;

      for (Entity entity : level.entitiesForRendering()) {
         if (entity != player
            && !(entity.distanceToSqr(player) > scanRadiusSquared)) {
            sg.BaseFinderTarget entityTarget = this.selectedEntityTarget(entity.getType());
            sg.BaseFinderTarget chargedCreeperTarget = sg.BaseFinderTarget.forSpecial(sg.BaseFinderTarget.Special.CHARGED_CREEPER);
            if (chargedCreeperTarget != null && this.isTargetSelected(chargedCreeperTarget.id()) && chargedCreeperTarget.matchesEntity(entity)) {
               if (this.state.seenEntityIds.add(entity.getUUID())) {
                  this.recordBaseTarget(chargedCreeperTarget, entity.blockPosition(), dimension, sessionLabel);
               }
            } else if (entityTarget != null && this.state.seenEntityIds.add(entity.getUUID())) {
               this.recordBaseTarget(entityTarget, entity.blockPosition(), dimension, sessionLabel);
            }
         }
      }

      if (this.state.seenEntityIds.size() > 20000) {
         this.state.seenEntityIds.clear();
      }
   }

   private void handleBlockUpdates(List<BlockPos> positions) {
      syncSessionState();
      ClientLevel level = mc.level;
      if (level != null && BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
         String dimension = level.dimension().location().toString();
         String sessionLabel = BotSessionManager.getInstance().getCurrentAccountName();
         boolean foundTarget = false;

         for (BlockPos position : positions) {
            if (level.hasChunk(position.getX() >> 4, position.getZ() >> 4)) {
               Block block = level.getBlockState(position).getBlock();
               sg.BaseFinderTarget target = this.state.blockTargets.get(block);
               if (target == null) {
                  target = this.state.blockEntityTargets.get(block);
               }

               if (target != null) {
                  this.recordBaseTarget(target, position, dimension, sessionLabel);
                  foundTarget = true;
               }
            }
         }

         if (foundTarget) {
            renderCacheUpdatedAt = 0L;
         }
      }
   }

   public BaseFinder() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.worldBorder = new SliderSetting(WORLD_BORDER_LABEL, DEFAULT_WORLD_BORDER, MIN_WORLD_BORDER, MAX_WORLD_BORDER, WORLD_BORDER_STEP);
      this.shrinkChunks = new SliderSetting(RING_SHRINK_LABEL, DEFAULT_RING_SHRINK_CHUNKS, MIN_RING_SHRINK_CHUNKS, MAX_RING_SHRINK_CHUNKS, RING_SHRINK_CHUNKS_STEP);
      this.flightEnabled = new BooleanSetting(FLIGHT_LABEL, true);
      this.flightSpeed = new SliderSetting(FLIGHT_SPEED_LABEL, 1.0F, MIN_FLIGHT_SPEED, MAX_FLIGHT_SPEED, FLIGHT_SPEED_STEP, false).visibleWhen(this.flightEnabled::getValue);
      this.segmentLength = new SliderSetting(SEGMENT_LENGTH_LABEL, DEFAULT_SEGMENT_LENGTH, MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH, SEGMENT_LENGTH_STEP);
      this.nextPointPercent = new SliderSetting(NEXT_POINT_PERCENT_LABEL, DEFAULT_NEXT_POINT_PERCENT, MIN_NEXT_POINT_PERCENT, MAX_NEXT_POINT_PERCENT, 1.0F);
      this.heightAboveGround = new SliderSetting(HEIGHT_ABOVE_GROUND_LABEL, DEFAULT_HEIGHT_ABOVE_GROUND, 1.0F, MAX_HEIGHT_ABOVE_GROUND, 1.0F);
      this.debug = new BooleanSetting(DEBUG_LABEL, true);
      this.exploreCaves = new BooleanSetting(EXPLORE_CAVES_LABEL, true);
      this.caveRadius = new SliderSetting(CAVE_RADIUS_LABEL, DEFAULT_CAVE_RADIUS, MIN_CAVE_RADIUS, MAX_CAVE_RADIUS, CAVE_RADIUS_STEP).visibleWhen(this.exploreCaves::getValue);
      this.scanSpeed = new SliderSetting(SCAN_SPEED_LABEL, DEFAULT_SCAN_SPEED, 1.0F, MAX_SCAN_SPEED, 1.0F);
      this.hudEnabled = new BooleanSetting(HUD_LABEL, false);
      this.espEnabled = new BooleanSetting(ESP_LABEL, true);
      this.tracersEnabled = new BooleanSetting(TRACERS_LABEL, false);
      this.targetIdsText = new TextSetting(SEARCH_TARGETS_LABEL, String.join(DEFAULT_TARGET_ID_DELIMITER, sg.BaseFinderTarget.defaultTargetIds())).visibleWhen(false).allowLiveChanges();
      this.selectedTargetIds = new LinkedHashSet<>();
      this.openMenu = new KeybindSetting(MENU_LABEL, OPEN_MENU_ACTION, -1, BaseFinderGui::toggleScreen);
      this.heightRangesText = new TextSetting(HEIGHT_RANGES_LABEL, "").visibleWhen(false).allowLiveChanges();
      this.targetHeightRanges = new HashMap<>();
      this.state = new BaseFinder.State();
      this.addSettings(this.openMenu, this.flightEnabled, this.flightSpeed, this.scanSpeed, this.hudEnabled, this.espEnabled, this.tracersEnabled, this.debug, this.targetIdsText, this.heightRangesText);
      this.addSearchAliases(ALIAS_BASE, ALIAS_SCOUTING, ALIAS_BORDERS, ALIAS_PATROL, ALIAS_CHUNKS, ALIAS_BASE_FINDER);
      this.setSessionScoped(true);
   }

   private void enqueueCaveNeighbors(BlockPos node) {
      if (this.state.caveNodeQueue.size() < 4000) {
         int radius = Math.round(this.caveRadius.getValue());
         int[][] offsets = new int[][]{{8, 0, 0}, {-8, 0, 0}, {0, 0, 8}, {0, 0, -8}, {0, 8, 0}, {0, -8, 0}};

         for (int[] offset : offsets) {
            BlockPos neighbor = node.offset(
               offset[0], offset[1], offset[2]
            );
            if (this.state.caveEntrance != null) {
               double offsetX = neighbor.getX() - this.state.caveEntrance.getX();
               double offsetZ = neighbor.getZ() - this.state.caveEntrance.getZ();
               if (Math.sqrt(offsetX * offsetX + offsetZ * offsetZ)
                     > radius
                  || Math.abs(neighbor.getY() - this.state.caveEntrance.getY()) > radius) {
                  continue;
               }
            }

            long nodeKey = neighbor.asLong();
            if (!this.state.visitedCaveNodes.contains(nodeKey)
               && !this.state.queuedCaveNodes.contains(nodeKey)
               && this.isCaveNodeTraversable(neighbor)) {
               this.state.queuedCaveNodes.add(nodeKey);
               this.state.caveNodeQueue.addLast(neighbor);
            }
         }
      }
   }

   private void cancelPathAsync() {
      IBaritone baritone = this.baritone();
      mc.schedule(() -> {
         if (baritone != null) {
            try {
               baritone.getPathingBehavior().cancelEverything();
            } catch (Throwable ignoredCancellationFailure) {
            }
         }
      });
   }

   private void logTrace(String message) {
      sg.ClientTraceLog.log(TRACE_CATEGORY, BotSessionManager.getInstance().getCurrentAccountName() + ": " + message);
   }

   private static boolean areCaveNodesNearby(BlockPos first, BlockPos second) {
      return first.distSqr(second) <= ODD_BASALT_CLUSTER_DISTANCE_SQUARED;
   }

   private void scanQueuedSections(ClientLevel level) {
      if (!this.state.sectionScanQueue.isEmpty()) {
         String dimension = level.dimension().location().toString();
         String sessionLabel = BotSessionManager.getInstance().getCurrentAccountName();
         int scanLimit = Math.max(1, Math.round(this.scanSpeed.getValue()));
         int boostedScanLimit = scanLimit;
         if (this.state.sectionScanQueue.size() > 48) {
            boostedScanLimit = Math.min(scanLimit * 8, scanLimit + this.state.sectionScanQueue.size() / 8);
         }

         this.updateSectionScanRate();
         BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

         for (int queueAttempts = 0; queueAttempts < boostedScanLimit && !this.state.sectionScanQueue.isEmpty(); queueAttempts++) {
            int[] sectionCoordinates = this.state.sectionScanQueue.pollFirst();
            this.state.sectionsScanned++;
            if (!level.hasChunk(sectionCoordinates[0], sectionCoordinates[1])) {
               long chunkKey = ChunkPos.asLong(sectionCoordinates[0], sectionCoordinates[1]);
               this.state.scannedChunks.remove(chunkKey);
               this.state.queuedChunks.remove(chunkKey);
               this.state.unloadedChunks++;
            } else {
               LevelChunk chunk = level.getChunk(sectionCoordinates[0], sectionCoordinates[1]);
               LevelChunkSection[] sections = chunk.getSections();
               if (sectionCoordinates[2] < sections.length) {
                  LevelChunkSection section = sections[sectionCoordinates[2]];
                  if (section != null && !section.hasOnlyAir()) {
                     int sectionBaseX = chunk.getPos().getMinBlockX();
                     int sectionBaseZ = chunk.getPos().getMinBlockZ();
                     int sectionBaseY = SectionPos.sectionToBlockCoord(
                        chunk.getSectionYFromSectionIndex(sectionCoordinates[2])
                     );

                     for (int localY = 0; localY < 16; localY++) {
                        for (int localX = 0; localX < 16; localX++) {
                           for (int localZ = 0; localZ < 16; localZ++) {
                              BlockState blockState = section.getBlockState(
                                 localX, localY, localZ
                              );
                              sg.BaseFinderTarget target = this.state.blockTargets.get(blockState.getBlock());
                              if (target != null) {
                                 this.recordBaseTarget(
                                    target,
                                    new BlockPos(
                                       sectionBaseX + localX,
                                       sectionBaseY + localY,
                                       sectionBaseZ + localZ
                                    ),
                                    dimension,
                                    sessionLabel
                                 );
                              }

                              if (this.state.oddBasaltTarget != null
                                 && blockState.is(Blocks.BASALT)
                                 && this.isOddBasalt(
                                    level,
                                    cursor,
                                    sectionBaseX + localX,
                                    sectionBaseY + localY,
                                    sectionBaseZ + localZ,
                                    blockState
                                 )) {
                                 this.recordOddBasaltCluster(
                                    new BlockPos(
                                       sectionBaseX + localX,
                                       sectionBaseY + localY,
                                       sectionBaseZ + localZ
                                    ),
                                    dimension,
                                    sessionLabel
                                 );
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

   private int nearestCornerIndex(double x, double z) {
      int nearestIndex = 0;
      double nearestDistanceSquared = INITIAL_NEAREST_CORNER_DISTANCE;

      for (int cornerIndex = 0; cornerIndex < CORNER_SIGNS.length; cornerIndex++) {
         double offsetX = this.cornerX(cornerIndex) - x;
         double offsetZ = this.cornerZ(cornerIndex) - z;
         double distanceSquared = offsetX * offsetX
            + offsetZ * offsetZ;
         if (distanceSquared < nearestDistanceSquared) {
            nearestDistanceSquared = distanceSquared;
            nearestIndex = cornerIndex;
         }
      }

      return nearestIndex;
   }

   private void scanChunkBlockEntitiesAndQueueSections(LevelChunk chunk, String dimension, String sessionLabel) {
      if (!this.state.blockEntityTargets.isEmpty()) {
         for (Entry<BlockPos, BlockEntity> blockEntityEntry : chunk.getBlockEntities().entrySet()) {
            sg.BaseFinderTarget target = this.state.blockEntityTargets.get(blockEntityEntry.getValue().getBlockState().getBlock());
            if (target != null) {
               this.recordBaseTarget(target, blockEntityEntry.getKey(), dimension, sessionLabel);
            }
         }
      }

      this.queueMatchingChunkSections(chunk);
   }

   private void advancePatrolLap() {
      this.state.lapsDone++;
      this.state.legsDone = 0;
      if (!this.shrinkToNextDistinctRing()) {
         this.state.phase = BaseFinder.Phase.CENTER;
         this.state.routeTargetX = 0.0;
         this.state.routeTargetZ = 0.0;
         this.state.forceGoalRefresh = true;
         this.selectNextSegment();
         ClientChat.send("§7[BaseFinder] Кольца кончились (" + this.state.lapsDone + " витков) — иду в центр за последними чанками");
         this.logTrace("кольца кончились после " + this.state.lapsDone + " витков, иду в 0 0");
      } else {
         this.state.phase = BaseFinder.Phase.GO_CORNER;
         this.state.routeTargetX = this.cornerX(this.state.cornerIndex);
         this.state.routeTargetZ = this.cornerZ(this.state.cornerIndex);
         this.state.forceGoalRefresh = true;
         this.selectNextSegment();
         ClientChat.send(
            "§7[BaseFinder] Виток " + this.state.lapsDone + " пройден, сужаюсь до ±" + this.state.ringRadius + ", чанков: " + sg.BaseFinderChunkStore.visitedCount(this.serverKey())
         );
         this.logTrace("виток " + this.state.lapsDone + " пройден, новое кольцо ±" + this.state.ringRadius + ", чанков " + sg.BaseFinderChunkStore.visitedCount(this.serverKey()));
      }
   }

   private void refreshTargetFingerprint() {
      StringBuilder fingerprintBuilder = new StringBuilder();

      for (String targetId : this.selectedTargetIds()) {
         fingerprintBuilder.append(targetId).append('|');
      }

      fingerprintBuilder.append(HEIGHT_RANGE_FINGERPRINT_PREFIX).append(this.heightRangesText.getValue());
      fingerprintBuilder.append(this.exploreCaves.getValue() ? CAVE_FINGERPRINT_SUFFIX : "");
      String fingerprint = fingerprintBuilder.toString();
      if (!fingerprint.equals(this.state.targetFingerprint)) {
         boolean firstFingerprint = this.state.targetFingerprint == null;
         this.state.targetFingerprint = fingerprint;
         if (!firstFingerprint) {
            int previousScannedCount = this.state.scannedChunks.size();
            this.state.scannedChunks.clear();
            this.state.queuedChunks.clear();
            this.state.seenEntityIds.clear();
            this.state.sectionScanQueue.clear();
            this.logDebug(TARGET_CHANGE_LOG_CATEGORY, "набор целей изменился — пересматриваю чанки заново (забыл " + previousScannedCount + " осмотренных)");
            ClientChat.send(TARGET_CHANGE_MESSAGE);
         }
      }
   }

   private double loadedSegmentLength(double directionX, double directionZ) {
      LocalPlayer player = mc.player;
      double maxSegmentLength = this.segmentLength.getValue().floatValue();
      double loadedLength = 0.0;

      for (double sampleDistance = FIRST_LOADED_TERRAIN_SAMPLE;
         sampleDistance <= maxSegmentLength
            && this.terrainHeight(
                  Mth.floor(player.getX() + directionX * sampleDistance),
                  Mth.floor(player.getZ() + directionZ * sampleDistance)
               )
               != UNLOADED_SEGMENT_TERRAIN;
         sampleDistance += LOADED_TERRAIN_SAMPLE_STEP
      ) {
         loadedLength = sampleDistance;
      }

      return Math.max(0.0, loadedLength - LOADED_TERRAIN_END_MARGIN);
   }

   private void beginCaveExit(String reason) {
      this.stopDigging();
      this.state.phase = BaseFinder.Phase.CAVE_EXIT;
      this.state.caveExitStartedAt = System.currentTimeMillis();
      this.state.exitAttempts = 0;
      this.state.shaftDiggingStarted = false;
      this.state.caveApproachStartedAt = System.currentTimeMillis();
      this.state.nextCaveSearchAt = System.currentTimeMillis() + CAVE_SEARCH_COOLDOWN_MILLIS;
      this.state.currentCaveNode = null;
      this.state.currentGoal = null;
      this.state.forceGoalRefresh = true;
      this.logTrace("выхожу из пещеры: " + reason);
      this.logDebug(CAVE_EXIT_BEGIN_LOG_CATEGORY, "выход: " + reason + " (узлов пройдено " + this.state.visitedCaveNodes.size() + ")");
   }

   private boolean hasFlightPermission() {
      LocalPlayer player = mc.player;
      return player != null
         && (player.getAbilities().mayfly || player.isCreative() || player.isSpectator());
   }

   private static boolean hasTwoBlockClearance(ClientLevel level, int x, int y, int z) {
      return !level.getBlockState(new BlockPos(x, y, z)).blocksMotion()
         && !level.getBlockState(new BlockPos(x, y + 1, z)).blocksMotion();
   }

   private void invalidateNearbyScanCacheAfterMovement(LocalPlayer player) {
      double x = player.getX();
      double y = player.getY();
      double z = player.getZ();
      double deltaX = x - this.state.lastScanPositionX;
      double deltaY = y - this.state.lastScanPositionY;
      double deltaZ = z - this.state.lastScanPositionZ;
      boolean invalidateCache = !this.state.hasScanPosition
         || deltaX * deltaX
               + deltaY * deltaY
               + deltaZ * deltaZ
            > SCAN_CACHE_MOVEMENT_DISTANCE_SQUARED;
      this.state.lastScanPositionX = x;
      this.state.lastScanPositionY = y;
      this.state.lastScanPositionZ = z;
      this.state.hasScanPosition = true;
      if (invalidateCache && this.state.sectionScanQueue.isEmpty()) {
         int chunkX = player.getBlockX() >> 4;
         int chunkZ = player.getBlockZ() >> 4;

         for (int offsetX = -4; offsetX <= 4; offsetX++) {
            for (int offsetZ = -4; offsetZ <= 4; offsetZ++) {
               int scannedChunkX = chunkX + offsetX;
               int scannedChunkZ = chunkZ + offsetZ;
               if (this.isChunkWithinScanRadius(x, z, scannedChunkX, scannedChunkZ)) {
                  long chunkKey = ChunkPos.asLong(scannedChunkX, scannedChunkZ);
                  this.state.scannedChunks.remove(chunkKey);
                  this.state.queuedChunks.remove(chunkKey);
               }
            }
         }
      }
   }

   private boolean shrinkToNextDistinctRing() {
      int previousCornerCoordinate = this.ringCornerCoordinate(this.state.ringRadius, 1);
      int ringRadius = this.state.ringRadius;

      for (int attempt = 0; attempt < 64; attempt++) {
         ringRadius -= this.ringShrinkBlocks();
         if (ringRadius < 24) {
            return false;
         }

         if (this.ringCornerCoordinate(ringRadius, 1) != previousCornerCoordinate) {
            this.state.ringRadius = ringRadius;
            return true;
         }
      }

      return false;
   }

   private void restoreRouteResumeState() {
      this.state.routeInitialized = false;
      if (this.state.ringRadius <= 0) {
         sg.BaseFinderRouteStore.Point savedRoute = sg.BaseFinderRouteStore.get(BotSessionManager.getInstance().getCurrentAccountName());
         if (savedRoute != null && savedRoute.ringRadius() > 0) {
            this.state.ringRadius = savedRoute.ringRadius();
            this.state.cornerIndex = savedRoute.cornerIndex();
            this.state.legsDone = savedRoute.legsDone();
            this.state.lapsDone = savedRoute.lapsDone();

            try {
               this.state.phase = BaseFinder.Phase.valueOf(savedRoute.phase());
            } catch (Exception invalidSavedRoute) {
               this.state.phase = BaseFinder.Phase.PATROL;
            }
         }
      }

      this.state.resumePending = this.state.ringRadius > 0 && this.state.phase != BaseFinder.Phase.DONE;
      if (!this.state.resumePending) {
         this.state.phase = BaseFinder.Phase.GO_CORNER;
         this.state.legsDone = 0;
         this.state.lapsDone = 0;
         this.state.ringRadius = 0;
      }
   }

   @Override
   protected void onEnabled() {
      syncSessionState();
      super.onEnabled();
      if (this.isEnabled()) {
         BotSessionManager.configureSmoothLook();
         if (this.debug.getValue()) {
            sg.FlightDebugLog.setEnabled(true);
            sg.FlightDebugLog.clearRateLimits();
         }

         this.resetSessionRunState();
         this.logTrace("включён: полёт " + (this.flightEnabled.getValue() ? ENABLE_LOG_FLIGHT_YES : ENABLE_LOG_FLIGHT_NO) + ", скорость " + this.flightSpeed.getValue() + ", целей выбрано " + this.selectedTargetCount());
      }
   }

   @Override
   public String getSessionStatus(Object requestedSessionKey) {
      BaseFinder.State state = requestedSessionKey == activeSessionKey ? this.state : sessionStates.get(requestedSessionKey);
      if (state == null) {
         return NO_SESSION_DATA_TEXT;
      }

      return switch (state.phase) {
         case GO_CORNER -> "в угол ±" + state.ringRadius + " (" + sg.BaseFinderChunkStore.visitedCount(this.serverKey()) + " чанк.)";
         case PATROL -> "виток "
            + (state.lapsDone + 1)
            + ", граница "
            + (state.legsDone + 1)
            + "/4 ("
            + sg.BaseFinderChunkStore.visitedCount(this.serverKey())
            + " чанк.)";
         case CENTER -> "добираю центр (" + sg.BaseFinderChunkStore.visitedCount(this.serverKey()) + " чанк.)";
         case CAVE_ENTER -> CAVE_ENTRY_SETTING_DISPLAY;
         case CAVE_SWEEP -> "в пещере (" + state.visitedCaveNodes.size() + " точек)";
         case CAVE_EXIT -> CAVE_EXIT_SETTING_DISPLAY;
         case DONE -> "готово, " + sg.BaseFinderChunkStore.visitedCount(this.serverKey()) + " чанк.";
      };
   }

   private static int chunkCenterCoordinate(int coordinate) {
      return (Math.floorDiv(coordinate, 16) << 4) + 8;
   }

   private void disableBaritoneFlight() {
      if (this.baritone() instanceof Baritone baritone) {
         baritone.setCreativeFlyMode(false);
         baritone.setCreativeFlyStraight(false);
         if (baritone.isCreativeFlyAllowed()) {
            baritone.setCreativeFlyAllowed(false);
            this.cancelPathAsync();
         }
      }

      if (this.state.playerFlightOwned) {
         this.state.playerFlightOwned = false;
         LocalPlayer player = mc.player;
         if (player != null) {
            if (!player.isCreative() && !player.isSpectator()) {
               player.getAbilities().flying = false;
               this.syncFlightAbilities();
            }
         }
      }
   }

   public int selectedTargetCount() {
      this.parseSelectedTargets();
      return this.selectedTargetIds.size();
   }

   public void resetRoute() {
      syncSessionState();
      String serverKey = this.serverKey();
      sg.BaseFinderChunkStore.removeServer(serverKey);

      try {
         sg.BaseFinderRouteStore.remove(BotSessionManager.getInstance().getCurrentAccountName());
      } catch (Throwable ignoredResetFailure) {
      }

      this.state.ringRadius = 0;
      this.state.cornerIndex = 0;
      this.state.legsDone = 0;
      this.state.lapsDone = 0;
      this.state.phase = BaseFinder.Phase.GO_CORNER;
      this.state.routeInitialized = false;
      this.state.resumePending = false;
      this.state.scannedChunks.clear();
      this.state.queuedChunks.clear();
      this.state.seenEntityIds.clear();
      this.state.sectionScanQueue.clear();
      this.state.currentGoal = null;
      this.state.forceGoalRefresh = true;
      this.cancelPathAsync();
      ClientChat.send(
         "§7[BaseFinder] Путь сброшен" + (serverKey.isEmpty() ? "" : " для анархии " + serverKey) + ", облёт начнётся заново"
      );
      this.logTrace("путь сброшен вручную, анархия " + (serverKey.isEmpty() ? RESET_LOG_UNKNOWN_SERVER : serverKey));
   }

   private void markVisitedChunksAlongMovement() {
      LocalPlayer player = mc.player;
      double x = player.getX();
      double z = player.getZ();
      int visitedRadius = this.scanChunkRadius();
      String serverKey = this.serverKey();
      if (this.state.hasVisitedPosition) {
         double deltaX = x - this.state.lastVisitedX;
         double deltaZ = z - this.state.lastVisitedZ;
         double distance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (distance <= MAX_VISITED_INTERPOLATION_DISTANCE && distance > 1.0) {
            int steps = (int)Math.ceil(distance / VISITED_INTERPOLATION_STEP);

            for (int step = 0; step < steps; step++) {
               double progress = (double)step / steps;
               this.markVisitedChunkArea(
                  serverKey,
                  Mth.floor(this.state.lastVisitedX + deltaX * progress) >> 4,
                  Mth.floor(this.state.lastVisitedZ + deltaZ * progress) >> 4,
                  visitedRadius
               );
            }
         }
      }

      this.markVisitedChunkArea(serverKey, player.getBlockX() >> 4, player.getBlockZ() >> 4, visitedRadius);
      this.state.lastVisitedX = x;
      this.state.lastVisitedZ = z;
      this.state.hasVisitedPosition = true;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      syncSessionState();
      if (mc.player != null && mc.level != null) {
         if (BotSessionManager.getInstance().isModuleActiveForCurrentSession(this)) {
            if (this.ensureSessionReady()) {
               this.markVisitedChunksAlongMovement();
               this.tickScan();
               this.tickSessionMaintenance();
               this.logTickState();
               this.updateManualFlight();
            }
         }
      }
   }

   private void configurePathTimeouts() {
      try {
         Settings settings = BaritoneAPI.getSettings();
         settings.primaryTimeoutMS.value = PRIMARY_PATH_TIMEOUT_MILLIS;
         settings.failureTimeoutMS.value = FAILURE_PATH_TIMEOUT_MILLIS;
         settings.planAheadPrimaryTimeoutMS.value = PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS;
         settings.planAheadFailureTimeoutMS.value = PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS;
      } catch (Throwable ignoredTimeoutConfigurationFailure) {
      }
   }

   private int ringShrinkBlocks() {
      return Math.max(8, Math.round(this.shrinkChunks.getValue() * BLOCKS_PER_SHRINK_CHUNK));
   }

   private void advanceSegmentWhenReady() {
      LocalPlayer player = mc.player;
      double segmentDistance = Math.hypot(this.state.segmentTargetX - this.state.segmentStartX, this.state.segmentTargetZ - this.state.segmentStartZ);
      double distanceFromSegmentStart = Math.hypot(player.getX() - this.state.segmentStartX, player.getZ() - this.state.segmentStartZ);
      double remainingDistance = Math.hypot(this.state.segmentTargetX - player.getX(), this.state.segmentTargetZ - player.getZ());
      boolean atSegmentEnd = remainingDistance <= SEGMENT_REACHED_DISTANCE;
      boolean advanceThresholdReached = segmentDistance > 1.0
         && distanceFromSegmentStart / segmentDistance >= this.nextPointPercent.getValue().floatValue() / PERCENT_SCALE;
      if (atSegmentEnd || advanceThresholdReached) {
         if (!this.state.finalSegment) {
            this.selectNextSegment();
         } else if (atSegmentEnd) {
            this.advancePatrolLeg();
         }
      }
   }

   private void markVisitedChunkArea(String serverKey, int centerChunkX, int centerChunkZ, int radius) {
      for (int offsetX = -radius; offsetX <= radius; offsetX++) {
         for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
            sg.BaseFinderChunkStore.markVisited(
               serverKey,
               ChunkPos.asLong(centerChunkX + offsetX, centerChunkZ + offsetZ)
            );
         }
      }
   }

   private void cancelStalePathSegment(BlockPos goal) {
      try {
         IPathingBehavior pathingBehavior = this.baritone().getPathingBehavior();
         IPathExecutor currentExecutor = pathingBehavior.getCurrent();
         if (currentExecutor != null
            && currentExecutor.getPath() != null
            && currentExecutor.getPath().getDest().distSqr(goal) > STALE_PATH_DESTINATION_DISTANCE_SQUARED
            && pathingBehavior instanceof PathingBehavior behavior) {
            behavior.secretInternalSegmentCancel();
         }
      } catch (Throwable ignoredStalePathFailure) {
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      syncSessionState();
      if (this.espEnabled.getValue() || this.tracersEnabled.getValue()) {
         ClientLevel level = mc.level;
         LocalPlayer player = mc.player;
         if (level != null && player != null) {
            long now = System.currentTimeMillis();
            if (now - renderCacheUpdatedAt > RENDER_CACHE_INTERVAL_MILLIS) {
               renderCacheUpdatedAt = now;
               cachedBases = sg.BaseFinderBaseStore.listByScore();
               this.refreshRenderLists(player, level);
            }

            if (!renderedBlocks.isEmpty() || !baseFallbackCenters.isEmpty() || !tracerCenters.isEmpty()) {
               Camera camera = mc.gameRenderer.getMainCamera();
               Vec3 cameraPosition = camera.getPosition();
               Vector3f cameraDirection = sg.InverseCameraBobbing.getForwardVector(camera, 1.0F);
               float[] tracerColor = ColorUtils.toRgba(ColorUtils.withNormalizedAlpha(BritvaClient.getTheme().accentColor(), TRACER_ALPHA));
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableDepthTest();
               RenderSystem.disableCull();
               RenderSystem.setShader(CoreShaders.POSITION_COLOR);
               BufferBuilder buffer = sg.WorldLineQuads.begin();
               double lineWidthScale = sg.WorldLineQuads.screenWidthScale(TRACER_PIXEL_WIDTH);
               if (this.espEnabled.getValue()) {
                  for (BlockPos position : renderedBlocks) {
                     double relativeX = position.getX() + ESP_BLOCK_CENTER_X - cameraPosition.x;
                     double relativeY = position.getY() + ESP_BLOCK_CENTER_Y - cameraPosition.y;
                     double relativeZ = position.getZ() + ESP_BLOCK_CENTER_Z - cameraPosition.z;
                     sg.WorldLineQuads.appendBoxOutline(
                        buffer,
                        relativeX - ESP_MIN_X_PADDING,
                        relativeY - ESP_MIN_Y_PADDING,
                        relativeZ - ESP_MIN_Z_PADDING,
                        relativeX + ESP_MAX_X_PADDING,
                        relativeY + ESP_MAX_Y_PADDING,
                        relativeZ + ESP_MAX_Z_PADDING,
                        lineWidthScale,
                        tracerColor
                     );
                  }

                  for (BlockPos center : baseFallbackCenters) {
                     double relativeX = center.getX() + BASE_BOX_CENTER_X - cameraPosition.x;
                     double relativeY = center.getY() + BASE_BOX_CENTER_Y - cameraPosition.y;
                     double relativeZ = center.getZ() + BASE_BOX_CENTER_Z - cameraPosition.z;
                     sg.WorldLineQuads.appendBoxOutline(
                        buffer,
                        relativeX - BASE_BOX_MIN_X_PADDING,
                        relativeY - BASE_BOX_MIN_Y_PADDING,
                        relativeZ - BASE_BOX_MIN_Z_PADDING,
                        relativeX + BASE_BOX_MAX_X_PADDING,
                        relativeY + BASE_BOX_MAX_Y_PADDING,
                        relativeZ + BASE_BOX_MAX_Z_PADDING,
                        lineWidthScale,
                        tracerColor
                     );
                  }
               }

               if (this.tracersEnabled.getValue()) {
                  for (BlockPos position : tracerCenters) {
                     sg.WorldLineQuads.appendLine(
                        buffer,
                        cameraDirection.x,
                        cameraDirection.y,
                        cameraDirection.z,
                        position.getX() + TRACER_TARGET_CENTER_X - cameraPosition.x,
                        position.getY() + TRACER_TARGET_CENTER_Y - cameraPosition.y,
                        position.getZ() + TRACER_TARGET_CENTER_Z - cameraPosition.z,
                        lineWidthScale,
                        tracerColor
                     );
                  }
               }

               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
               RenderSystem.enableCull();
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private void saveRoute() {
      try {
         BaseFinder.Phase savedPhase = this.isCavePhase() ? this.state.resumePhase : this.state.phase;
         sg.BaseFinderRouteStore.put(
            BotSessionManager.getInstance().getCurrentAccountName(), new sg.BaseFinderRouteStore.Point(this.state.ringRadius, this.state.cornerIndex, this.state.legsDone, this.state.lapsDone, savedPhase.name())
         );
      } catch (Throwable ignoredRouteSaveFailure) {
      }
   }

   private boolean isAtShaftColumn() {
      LocalPlayer player = mc.player;
      double deltaX = this.state.shaftColumnX + SHAFT_COLUMN_CENTER_X - player.getX();
      double deltaZ = this.state.shaftColumnZ + SHAFT_COLUMN_CENTER_Z - player.getZ();
      return deltaX * deltaX + deltaZ * deltaZ < 1.0;
   }

   public List<String> selectedTargetIds() {
      this.parseSelectedTargets();
      return new ArrayList<>(this.selectedTargetIds);
   }

   private void advancePatrolLeg() {
      if (this.state.phase == BaseFinder.Phase.CENTER) {
         this.state.phase = BaseFinder.Phase.DONE;
      } else {
         if (this.state.phase == BaseFinder.Phase.GO_CORNER) {
            this.state.phase = BaseFinder.Phase.PATROL;
            this.state.legsDone = 0;
            this.logTrace("угол " + this.state.cornerIndex + " кольца ±" + this.state.ringRadius + " достигнут, иду по периметру");
         } else {
            this.state.legsDone++;
            this.state.cornerIndex = (this.state.cornerIndex + 1) % CORNER_SIGNS.length;
            this.logTrace("граница " + this.state.legsDone + "/4 кольца ±" + this.state.ringRadius + " пройдена, чанков " + sg.BaseFinderChunkStore.visitedCount(this.serverKey()));
            if (this.state.legsDone >= CORNER_SIGNS.length) {
               this.advancePatrolLap();
               return;
            }
         }

         int nextCorner = (this.state.cornerIndex + 1) % CORNER_SIGNS.length;
         this.state.routeTargetX = this.cornerX(nextCorner);
         this.state.routeTargetZ = this.cornerZ(nextCorner);
         this.state.forceGoalRefresh = true;
         this.selectNextSegment();
         this.saveRoute();
      }
   }

   public static BaseFinder.Stats stats() {
      BaseFinder baseFinder = INSTANCE.get();
      if (baseFinder == null) {
         return new BaseFinder.Stats(false, 0L, 0, 0, 0, 0.0, 0);
      }

      Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      BaseFinder.State state = sessionKey == activeSessionKey ? baseFinder.state : sessionStates.get(sessionKey);
      boolean running = baseFinder.isEnabled() && BotSessionManager.getInstance().isModuleActiveForCurrentSession(baseFinder);
      return state == null
         ? new BaseFinder.Stats(running, 0L, 0, 0, 0, 0.0, sg.BaseFinderBaseStore.size())
         : new BaseFinder.Stats(
            running,
            state.sectionsScanned,
            state.sectionScanQueue.size(),
            state.scannedChunks.size(),
            state.unloadedChunks,
            state.sectionsPerSecond,
            sg.BaseFinderBaseStore.size()
         );
   }

   private void updateGoalHeight() {
      int height = this.terrainGoalHeight(this.state.segmentTargetX, this.state.segmentTargetZ);
      long now = System.currentTimeMillis();
      boolean sameGoalColumn = this.state.currentGoal != null && this.state.currentGoal.getX() == this.state.segmentTargetX && this.state.currentGoal.getZ() == this.state.segmentTargetZ;
      int previousHeight = this.state.currentGoal == null ? ABSENT_PREVIOUS_GOAL_HEIGHT : this.state.currentGoal.getY();
      String changeReason;
      int selectedGoalHeight;
      if (!sameGoalColumn) {
         selectedGoalHeight = height != UNKNOWN_NEW_GOAL_HEIGHT
            ? height
            : (this.state.currentGoal != null ? this.state.currentGoal.getY() : mc.player.getBlockY());
         changeReason = GOAL_REASON_NEW_POINT;
      } else if (height == UNKNOWN_CURRENT_TERRAIN_HEIGHT) {
         selectedGoalHeight = previousHeight;
         changeReason = GOAL_REASON_UNSEEN_TERRAIN;
      } else if (height > previousHeight) {
         if (height - previousHeight < 3 && now - this.state.goalHeightChangedAt < GOAL_RISE_WAIT_MILLIS) {
            selectedGoalHeight = previousHeight;
            changeReason = GOAL_REASON_WAIT_FOR_SMALL_RISE;
         } else {
            selectedGoalHeight = height;
            changeReason = GOAL_REASON_RISE;
         }
      } else if (previousHeight - height >= 4 && now - this.state.goalHeightChangedAt >= GOAL_FALL_WAIT_MILLIS) {
         selectedGoalHeight = height;
         changeReason = GOAL_REASON_FALL;
      } else {
         selectedGoalHeight = previousHeight;
         changeReason = GOAL_REASON_HOLD;
      }

      if (this.state.currentGoal == null || !sameGoalColumn || selectedGoalHeight != previousHeight) {
         this.state.currentGoal = new BlockPos(this.state.segmentTargetX, selectedGoalHeight, this.state.segmentTargetZ);
         this.state.goalHeightChangedAt = now;
         this.logGoalHeightChange(previousHeight, selectedGoalHeight, changeReason, height);
      }

      this.setGoalAndPath(this.state.currentGoal, this.state.forceGoalRefresh);
      this.state.forceGoalRefresh = false;
   }

   private int cornerZ(int cornerIndex) {
      return this.ringCornerCoordinate(this.state.ringRadius, CORNER_SIGNS[cornerIndex][1]);
   }

   private int terrainGoalHeight(int targetX, int targetZ) {
      ClientLevel level = mc.level;
      LocalPlayer player = mc.player;
      double deltaX = targetX - player.getX();
      double deltaZ = targetZ - player.getZ();
      double distance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      double sampleDistance = Math.min(distance, TERRAIN_LOOKAHEAD_DISTANCE);
      int maxTerrainHeight = INITIAL_MAX_TERRAIN_HEIGHT;
      int validSamples = 0;
      int totalSamples = 0;

      for (double sampleOffset = 0.0;
         sampleOffset <= sampleDistance;
         sampleOffset += TERRAIN_SAMPLE_STEP
      ) {
         double progress = distance < MIN_TERRAIN_DIRECTION_DISTANCE ? 0.0 : sampleOffset / distance;
         totalSamples++;
         int terrainHeight = this.terrainHeight(
            Mth.floor(player.getX() + deltaX * progress),
            Mth.floor(player.getZ() + deltaZ * progress)
         );
         if (terrainHeight != UNKNOWN_SAMPLED_TERRAIN_HEIGHT) {
            validSamples++;
            if (maxTerrainHeight == UNINITIALIZED_SAMPLED_MAX_HEIGHT || terrainHeight > maxTerrainHeight) {
               maxTerrainHeight = terrainHeight;
            }
         }
      }

      int targetTerrainHeight = this.terrainHeight(targetX, targetZ);
      totalSamples++;
      if (targetTerrainHeight != UNKNOWN_TARGET_TERRAIN_HEIGHT) {
         validSamples++;
         if (maxTerrainHeight == UNINITIALIZED_TARGET_MAX_HEIGHT || targetTerrainHeight > maxTerrainHeight) {
            maxTerrainHeight = targetTerrainHeight;
         }
      }

      this.state.validTerrainSamples = validSamples;
      this.state.totalTerrainSamples = totalSamples;
      this.state.goalClearanceRaises = 0;
      if (maxTerrainHeight == UNKNOWN_MAX_TERRAIN_HEIGHT) {
         return UNKNOWN_COMPUTED_GOAL_HEIGHT;
      }

      int goalHeight = maxTerrainHeight + Math.round(this.heightAboveGround.getValue()) + this.state.groundContactHeightBoost;

      for (int clearanceAttempt = 0;
         clearanceAttempt < 6 && !hasTwoBlockClearance(level, targetX, goalHeight, targetZ);
         clearanceAttempt++
      ) {
         goalHeight++;
         this.state.goalClearanceRaises++;
      }

      return Mth.clamp(goalHeight, level.getMinY() + 2, level.getMaxY() - 3);
   }

   public String statusText() {
      syncSessionState();
      if (!this.isEnabled()) {
         return DISABLED_STATUS;
      } else {
         return this.state.playerFlightOwned ? FLYING_STATUS : SCANNING_STATUS;
      }
   }

   private void parseHeightRanges() {
      String heightRangesText = this.heightRangesText.getValue();
      if (!heightRangesText.equals(this.cachedHeightRangesText)) {
         this.cachedHeightRangesText = heightRangesText;
         this.targetHeightRanges.clear();

         for (String entry : heightRangesText.split(HEIGHT_RANGE_ENTRY_DELIMITER)) {
            String[] parts = entry.split(HEIGHT_RANGE_VALUE_DELIMITER);
            if (parts.length == 3) {
               try {
                  String targetId = sg.BaseFinderTarget.byId(parts[0]) != null
                     ? parts[0]
                     : sg.BaseFinderTarget.resolveLegacyId(parts[0]);
                  if (targetId != null) {
                     this.targetHeightRanges
                        .put(
                           targetId,
                           new int[]{Integer.parseInt(parts[1]), Integer.parseInt(parts[2])}
                        );
                  }
               } catch (Exception invalidHeightRange) {
               }
            }
         }
      }
   }

   public boolean hasCustomHeightRange(sg.BaseFinderTarget target) {
      this.parseHeightRanges();
      return this.targetHeightRanges.containsKey(target.id());
   }

   @Override
   public void onOwnerGranted() {
      syncSessionState();
      this.resetSessionRunState();
   }

   private void initializeOrResumeRoute() {
      if (!this.state.routeInitialized) {
         LocalPlayer player = mc.player;
         if (this.state.resumePending) {
            this.state.resumePending = false;
            this.state.routeInitialized = true;
            this.state.forceGoalRefresh = true;
            int nextCorner = (this.state.cornerIndex + 1) % CORNER_SIGNS.length;
            this.state.routeTargetX = this.state.phase == BaseFinder.Phase.CENTER ? 0.0 : this.cornerX(nextCorner);
            this.state.routeTargetZ = this.state.phase == BaseFinder.Phase.CENTER ? 0.0 : this.cornerZ(nextCorner);
            this.selectNextSegment();
            ClientChat.send(
               "§7[BaseFinder] Продолжаю с того же места: кольцо ±" + this.state.ringRadius + ", виток " + (this.state.lapsDone + 1) + ", граница " + (this.state.legsDone + 1) + "/4"
            );
            this.logTrace("продолжение: кольцо ±" + this.state.ringRadius + " виток " + this.state.lapsDone + " граница " + this.state.legsDone + " угол " + this.state.cornerIndex);
         } else {
            this.state.ringRadius = Math.round(this.worldBorder.getValue());
            this.state.cornerIndex = this.nearestCornerIndex(player.getX(), player.getZ());
            this.state.phase = BaseFinder.Phase.GO_CORNER;
            this.state.routeTargetX = this.cornerX(this.state.cornerIndex);
            this.state.routeTargetZ = this.cornerZ(this.state.cornerIndex);
            this.state.routeInitialized = true;
            this.state.forceGoalRefresh = true;
            this.selectNextSegment();
            ClientChat.send(
               "§7[BaseFinder] Ближайший угол: §f"
                  + (int)this.state.routeTargetX
                  + " "
                  + (int)this.state.routeTargetZ
                  + "§7, лечу к нему; сужение по "
                  + this.shrinkChunks.getValue()
                  + " чанка за виток"
            );
            this.logTrace("маршрут: кольцо ±" + this.state.ringRadius + ", подлёт к углу " + (int)this.state.routeTargetX + " " + (int)this.state.routeTargetZ);
         }
      }
   }

   private void tryFindCaveEntrance() {
      if (this.exploreCaves.getValue()) {
         long now = System.currentTimeMillis();
         if (now >= this.state.nextCaveSearchAt) {
            if (this.state.caveSearchTimer.hasElapsed(CAVE_SEARCH_INTERVAL_MILLIS, true)) {
               BlockPos entrance = this.findCaveEntrance();
               if (entrance != null) {
                  this.beginCaveEntry(entrance);
               }
            }
         }
      }
   }

   private boolean isMovementCollisionFree(LocalPlayer player, Vec3 movement) {
      ClientLevel level = mc.level;
      if (level == null) {
         return false;
      }

      double distance = movement.length();
      if (distance < MIN_COLLISION_SAMPLE_DISTANCE) {
         return true;
      }

      AABB bounds = player.getBoundingBox();
      Vec3 position = movement.scale(1.0 / distance);
      int steps = Math.max(1, (int)Math.ceil(distance / COLLISION_SAMPLE_STEP));

      for (int step = 1; step <= steps; step++) {
         Vec3 samplePosition = position.scale(
            distance * step / steps
         );
         if (!level.noCollision(
            player,
            bounds.move(samplePosition.x, samplePosition.y, samplePosition.z)
         )) {
            return false;
         }
      }

      return true;
   }

   public static boolean isHudEnabled() {
      BaseFinder baseFinder = INSTANCE.get();
      return baseFinder != null && baseFinder.hudEnabled.getValue() && baseFinder.isEnabled();
   }

   private void logTickState() {
      if (this.debug.getValue()) {
         long now = System.currentTimeMillis();
         if (now - this.state.lastTickLogAt >= TICK_LOG_INTERVAL_MILLIS) {
            LocalPlayer player = mc.player;
            double horizontalDelta = this.state.lastTickLogAt == 0L
               ? UNKNOWN_LOGGED_HORIZONTAL_DELTA
               : Math.hypot(player.getX() - this.state.loggedX, player.getZ() - this.state.loggedZ);
            double verticalDelta = this.state.lastTickLogAt == 0L ? UNKNOWN_LOGGED_VERTICAL_DELTA : player.getY() - this.state.loggedY;
            this.state.lastTickLogAt = now;
            this.state.loggedX = player.getX();
            this.state.loggedY = player.getY();
            this.state.loggedZ = player.getZ();
            StringBuilder messageBuilder = new StringBuilder();
            messageBuilder.append(TICK_POSITION_PREFIX)
               .append(formatCoordinate(player.getX()))
               .append(' ')
               .append(formatCoordinate(player.getY()))
               .append(' ')
               .append(formatCoordinate(player.getZ()))
               .append(TICK_MOVEMENT_PREFIX)
               .append(formatCoordinate(horizontalDelta))
               .append(TICK_MOVEMENT_SEPARATOR)
               .append(formatCoordinate(verticalDelta))
               .append(TICK_SPEED_PREFIX)
               .append(formatCoordinate(player.getDeltaMovement().length()))
               .append(player.onGround() ? TICK_ON_GROUND_MARKER : "")
               .append(player.isInWall() ? TICK_INSIDE_BLOCK_MARKER : "");
            messageBuilder.append(TICK_CHUNK_COUNT_PREFIX)
               .append(sg.BaseFinderChunkStore.visitedCount(this.serverKey()))
               .append(TICK_BASE_COUNT_PREFIX)
               .append(sg.BaseFinderBaseStore.size())
               .append(TICK_FLYING_PREFIX)
               .append(player.getAbilities().flying ? TICK_FLYING_YES : TICK_FLYING_NO)
               .append(TICK_FLIGHT_PERMISSION_PREFIX)
               .append(player.getAbilities().mayfly ? TICK_FLIGHT_PERMISSION_YES : TICK_FLIGHT_PERMISSION_NO)
               .append(TICK_FLIGHT_SPEED_PREFIX)
               .append(formatCoordinate(player.getAbilities().getFlyingSpeed()));
            sg.FlightDebugLog.logRateLimited(TICK_LOG_KEY, TICK_LOG_RATE_LIMIT_MILLIS, BotSessionManager.getInstance().getCurrentAccountName(), TICK_LOG_CATEGORY, messageBuilder.toString());
         }
      }
   }

   private String digBlockOrFailure(BlockPos position) {
      LocalPlayer player = mc.player;
      ClientLevel level = mc.level;
      long now = System.currentTimeMillis();
      BlockState blockState = level.getBlockState(position);
      if (blockState.getDestroySpeed(level, position) < 0.0F) {
         return "упёрся в неразрушимое на " + position.getY();
      }

      for (Direction direction : Direction.values()) {
         if (this.isLava(position.relative(direction))) {
            return "за блоком на " + position.getY() + " лава";
         }
      }

      if (!position.equals(this.state.diggingBlock)) {
         this.state.diggingBlock = position;
         this.state.diggingBlockStartedAt = now;
      } else if (now - this.state.diggingBlockStartedAt > BLOCK_DIG_TIMEOUT_MILLIS) {
         return "блок на " + position.getY() + " не поддаётся";
      }

      this.selectBestHotbarTool(blockState, position);
      this.lookAtBlock(position);
      float destroySpeed = blockState.getDestroyProgress(
         player, level, position
      );
      if (!(destroySpeed <= 0.0F) && !(1.0F / destroySpeed > MAX_BLOCK_DIG_TICKS)) {
         Direction destroyDirection = player.getY() > position.getY() ? Direction.UP : Direction.DOWN;
         mc.gameMode.continueDestroyBlock(position, destroyDirection);
         player.swing(InteractionHand.MAIN_HAND);
         return null;
      } else {
         return "нечем копать (" + blockState.getBlock().getDescriptionId() + ")";
      }
   }

   private boolean isCavePhase() {
      return this.state.phase == BaseFinder.Phase.CAVE_ENTER || this.state.phase == BaseFinder.Phase.CAVE_SWEEP || this.state.phase == BaseFinder.Phase.CAVE_EXIT;
   }

   private void saveHeightRanges() {
      StringBuilder heightRangesBuilder = new StringBuilder();

      for (Entry<String, int[]> heightRangeEntry : this.targetHeightRanges.entrySet()) {
         if (heightRangesBuilder.length() > 0) {
            heightRangesBuilder.append(';');
         }

         heightRangesBuilder.append(heightRangeEntry.getKey())
            .append(':')
            .append(heightRangeEntry.getValue()[0])
            .append(':')
            .append(heightRangeEntry.getValue()[1]);
      }

      this.cachedHeightRangesText = heightRangesBuilder.toString();
      this.heightRangesText.setValue(this.cachedHeightRangesText);
   }

   private void stopAndResetForContextChange() {
      this.saveRoute();
      this.stopDigging();
      this.restorePlayerFlight();
      this.clearSessionTemporaryViewDistance();
      this.resetSessionRunState();
   }

   private void rebuildTargetBlockMaps() {
      this.state.blockTargets.clear();
      this.state.blockEntityTargets.clear();
      this.state.oddBasaltTarget = null;

      for (String targetId : this.selectedTargetIds()) {
         sg.BaseFinderTarget target = sg.BaseFinderTarget.byId(targetId);
         if (target != null) {
            if (target.special() == sg.BaseFinderTarget.Special.ODD_BASALT) {
               this.state.oddBasaltTarget = target;
            } else if (target.isBlockEntityTarget()) {
               for (Block block : target.blocks()) {
                  this.state.blockEntityTargets.put(block, target);
               }
            } else if (target.requiresSectionScan()) {
               for (Block block : target.blocks()) {
                  this.state.blockTargets.put(block, target);
               }
            }
         }
      }

      Set<Block> selectedBlocks = new HashSet<>(this.state.blockTargets.keySet());
      selectedBlocks.addAll(this.state.blockEntityTargets.keySet());
      selectedTargetBlocks = Set.copyOf(selectedBlocks);
   }

   private void logGoalHeightChange(int previousHeight, int height, String reason, int measuredHeight) {
      long now = System.currentTimeMillis();
      if (now - this.state.goalHeightChangeWindowAt > GOAL_CHANGE_WINDOW_MILLIS) {
         this.state.goalHeightChangeWindowAt = now;
         this.state.goalHeightChanges = 0;
      }

      this.state.goalHeightChanges++;
      this.logDebug(
         GOAL_LOG_CATEGORY,
         (previousHeight == UNKNOWN_LOGGED_PREVIOUS_HEIGHT ? ABSENT_PREVIOUS_HEIGHT_TEXT : String.valueOf(previousHeight))
            + " -> "
            + height
            + " ("
            + reason
            + ", замер="
            + (measuredHeight == UNKNOWN_LOGGED_MEASURED_HEIGHT ? ABSENT_MEASURED_HEIGHT_TEXT : measuredHeight)
            + ", проб "
            + this.state.validTerrainSamples
            + "/"
            + this.state.totalTerrainSamples
            + ", подъём клетки +"
            + this.state.goalClearanceRaises
            + ")"
      );
      if (this.state.goalHeightChanges >= 6) {
         this.state.goalHeightChanges = 0;
         this.state.goalHeightChangeWindowAt = now;
         this.logDebug(GOAL_OSCILLATION_LOG_CATEGORY, GOAL_OSCILLATION_MESSAGE);
      }
   }

   private boolean ensureSessionReady() {
      if (this.state.sessionReady) {
         return true;
      }

      long now = System.currentTimeMillis();
      if (now < this.state.nextSessionReadyCheckAt) {
         return false;
      }

      this.state.nextSessionReadyCheckAt = now + SESSION_READY_RECHECK_MILLIS;
      if (this.flightEnabled.getValue() && !this.hasFlightPermission()) {
         ClientChat.send("§e[BaseFinder] " + BotSessionManager.getInstance().getCurrentAccountName() + ": сервер сейчас не даёт полёт — иду пешком, взлечу как выдаст");
      }

      this.state.sessionReady = true;
      this.state.runStartedAt = now;
      return true;
   }

   private void updateBaritoneFlight() {
      if (this.baritone() instanceof Baritone baritone) {
         boolean flightAllowed = this.flightEnabled.getValue() && this.hasFlightPermission();
         baritone.setCreativeFlyMode(flightAllowed);
         if (!flightAllowed) {
            if (this.flightEnabled.getValue() && !this.state.missingFlightNoticeShown) {
               this.state.missingFlightNoticeShown = true;
               ClientChat.send(FLIGHT_REVOKED_MESSAGE);
               this.logTrace(FLIGHT_REVOKED_TRACE);
            }

            this.disableBaritoneFlight();
         } else {
            this.state.missingFlightNoticeShown = false;
            baritone.setCreativeFlySpeed(this.flightSpeed.getValue().doubleValue());
            baritone.setCreativeFlyDigDetour(System.currentTimeMillis() < this.state.digDetourUntil ? STUCK_DIG_DETOUR_DISTANCE : NORMAL_DIG_DETOUR_DISTANCE);
            baritone.setCreativeFlyLavaCareful(false);
            baritone.setCreativeFlyStraight(true);
            if (!baritone.isCreativeFlyAllowed()) {
               baritone.setCreativeFlyAllowed(true);
               this.cancelPathAsync();
               this.logTrace(AIR_PATH_ENABLED_TRACE);
            }

            LocalPlayer player = mc.player;
            if (player.onGround() && !player.isInWater()) {
               Vec3 velocity = player.getDeltaMovement();
               player.setDeltaMovement(velocity.x, FLIGHT_TAKEOFF_VELOCITY, velocity.z);
               player.fallDistance = 0.0F;
               long now = System.currentTimeMillis();
               if (!this.isCavePhase()) {
                  if (now - this.state.lastGroundContactAt < GROUND_CONTACT_BOOST_WINDOW_MILLIS) {
                     this.state.groundContactHeightBoost = Math.min(this.state.groundContactHeightBoost + 2, 14);
                  }

                  this.state.lastGroundContactAt = now;
                  this.state.currentGoal = null;
                  if (this.debug.getValue()) {
                     sg.FlightDebugLog.logRateLimited(
                        GROUND_CONTACT_LOG_KEY,
                        GROUND_CONTACT_LOG_INTERVAL_MILLIS,
                        BotSessionManager.getInstance().getCurrentAccountName(),
                        GROUND_CONTACT_LOG_CATEGORY,
                        "касаюсь земли на пути: ногиY="
                           + formatCoordinate(player.getY())
                           + " земля="
                           + formatTerrainHeight(this.terrainHeight(player.getBlockX(), player.getBlockZ()))
                           + " — поднимаю маршрут на +"
                           + this.state.groundContactHeightBoost
                     );
                  }
               }
            } else {
               if (!player.getAbilities().flying) {
                  player.getAbilities().flying = true;
                  this.syncFlightAbilities();
               }

               player.fallDistance = 0.0F;
               this.state.playerFlightOwned = true;
               if (this.state.groundContactHeightBoost > 0 && System.currentTimeMillis() - this.state.lastGroundContactAt > GROUND_CONTACT_BOOST_DECAY_MILLIS) {
                  this.state.groundContactHeightBoost = Math.max(0, this.state.groundContactHeightBoost - 2);
                  this.state.lastGroundContactAt = System.currentTimeMillis();
                  this.state.currentGoal = null;
               }

               if (System.currentTimeMillis() < this.state.riseOrRetryUntil) {
                  player.setDeltaMovement(0.0, STUCK_RISE_VELOCITY, 0.0);
                  player.fallDistance = 0.0F;
               }
            }
         }
      }
   }

   private int clampSegmentCoordinate(int coordinate, double segmentStart, double segmentEnd) {
      int positiveCornerCoordinate = this.ringCornerCoordinate(this.state.ringRadius, 1);
      int clampedCoordinate = Math.max(-positiveCornerCoordinate, Math.min(positiveCornerCoordinate, coordinate));
      if (segmentEnd > segmentStart) {
         return (int)Math.min(clampedCoordinate, Math.round(segmentEnd));
      } else {
         return segmentEnd < segmentStart
            ? (int)Math.max(clampedCoordinate, Math.round(segmentEnd))
            : clampedCoordinate;
      }
   }

   private void stopDigging() {
      if (this.state.diggingBlock != null) {
         this.state.diggingBlock = null;

         try {
            mc.gameMode.stopDestroyBlock();
         } catch (Throwable ignoredStopDiggingFailure) {
         }
      }
   }

   private void tickCaveExit() {
      LocalPlayer player = mc.player;
      long now = System.currentTimeMillis();
      if (now >= this.state.riseOrRetryUntil) {
         int terrainHeight = this.terrainHeight(this.state.shaftColumnX, this.state.shaftColumnZ);
         int exitHeight = terrainHeight == UNKNOWN_CAVE_EXIT_TERRAIN_HEIGHT
            ? Math.max(this.state.shaftEntryY, player.getBlockY() + 20)
            : terrainHeight + Math.round(this.heightAboveGround.getValue()) + this.state.groundContactHeightBoost;
         if (player.getY() >= exitHeight - CAVE_EXIT_HEIGHT_TOLERANCE) {
            this.stopDigging();
            this.state.phase = this.state.resumePhase;
            this.state.caveEntrance = null;
            this.state.currentCaveNode = null;
            this.state.diggingBlock = null;
            this.state.currentGoal = null;
            this.state.forceGoalRefresh = true;
            this.selectNextSegment();
            this.logDebug(CAVE_EXIT_COMPLETE_LOG_CATEGORY, CAVE_EXIT_COMPLETE_MESSAGE);
         } else {
            if (!this.state.shaftDiggingStarted) {
               if (!this.isAtShaftColumn()) {
                  if (now - this.state.caveApproachStartedAt <= SHAFT_APPROACH_TIMEOUT_MILLIS && this.state.caveEntrance != null) {
                     this.setGoalAndPath(this.state.caveEntrance, this.state.forceGoalRefresh);
                     this.state.forceGoalRefresh = false;
                     return;
                  }

                  this.state.shaftColumnX = player.getBlockX();
                  this.state.shaftColumnZ = player.getBlockZ();
                  this.state.shaftDiggingStarted = true;
                  this.state.diggingBlock = null;
                  this.cancelPathAsync();
                  this.logDebug(SHAFT_FALLBACK_LOG_CATEGORY, SHAFT_FALLBACK_MESSAGE);
                  return;
               }

               this.state.shaftDiggingStarted = true;
               this.cancelPathAsync();
            }

            String failureReason = this.moveThroughShaftOrFailure(exitHeight);
            if (failureReason != null) {
               this.state.riseOrRetryUntil = now + CAVE_EXIT_RETRY_MILLIS;
               this.state.exitAttempts++;
               this.state.diggingBlock = null;
               this.stopDigging();
               this.logDebug(CAVE_EXIT_RETRY_LOG_CATEGORY, "наверх не пробиться (" + failureReason + "), попытка " + this.state.exitAttempts);
               if (this.state.exitAttempts >= 3 || now - this.state.caveExitStartedAt > CAVE_EXIT_TIMEOUT_MILLIS) {
                  this.state.phase = this.state.resumePhase;
                  this.state.caveEntrance = null;
                  this.state.currentCaveNode = null;
                  this.state.currentGoal = null;
                  this.state.forceGoalRefresh = true;
                  this.selectNextSegment();
                  ClientChat.send("§e[BaseFinder] Не смог выбраться из пещеры (" + failureReason + ") — возвращаюсь к облёту");
                  this.logTrace("выход из пещеры провален: " + failureReason);
                  this.logDebug(CAVE_EXIT_FAILED_LOG_CATEGORY, "ВЫХОД ПРОВАЛЕН — возвращаюсь к облёту с глубины " + player.getBlockY());
               }
            }
         }
      }
   }

   private void restorePlayerFlight() {
      if (this.state.playerFlightOwned) {
         this.state.playerFlightOwned = false;
         LocalPlayer player = mc.player;
         if (player != null) {
            player.getAbilities().setFlyingSpeed(RESTORED_PLAYER_FLIGHT_SPEED);
            if (!player.isCreative() && !player.isSpectator()) {
               player.getAbilities().flying = false;
               this.syncFlightAbilities();
            }
         }
      }
   }

   private static int[] defaultHeightRangeForTarget(sg.BaseFinderTarget target) {
      return target.special() == sg.BaseFinderTarget.Special.ODD_BASALT ? new int[]{0, 128} : new int[]{-64, 30};
   }

   public static void syncSessionState() {
      if (Minecraft.getInstance().isSameThread()) {
         BaseFinder baseFinder = INSTANCE.get();
         if (baseFinder != null) {
            Object currentSessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (currentSessionKey != activeSessionKey) {
               if (activeSessionKey != null) {
                  sessionStates.put(activeSessionKey, baseFinder.state);
               }

               baseFinder.state = sessionStates.computeIfAbsent(currentSessionKey, ignoredSessionKey -> new BaseFinder.State());
               activeSessionKey = currentSessionKey;
            }
         }
      }
   }

   private void updateManualFlight() {
      LocalPlayer player = mc.player;
      if (!this.flightEnabled.getValue()) {
         this.restorePlayerFlight();
      } else if (!this.hasFlightPermission()) {
         if (!this.state.missingFlightNoticeShown) {
            this.state.missingFlightNoticeShown = true;
            ClientChat.send(MISSING_FLIGHT_MESSAGE);
         }
      } else {
         this.state.missingFlightNoticeShown = false;
         if (player.onGround()) {
            if (player.input.keyPresses.jump()) {
               Vec3 velocity = player.getDeltaMovement();
               player.setDeltaMovement(velocity.x, MANUAL_FLIGHT_JUMP_VELOCITY, velocity.z);
               player.fallDistance = 0.0F;
            }
         } else {
            if (!player.getAbilities().flying) {
               player.getAbilities().flying = true;
               this.syncFlightAbilities();
            }

            player.fallDistance = 0.0F;
            this.state.playerFlightOwned = true;
            player.getAbilities().setFlyingSpeed(0.0F);
            double speed = this.flightSpeed.getValue().doubleValue();
            float forwardInput = player.input.forwardImpulse;
            float strafeInput = player.input.leftImpulse;
            double movementX = 0.0;
            double movementZ = 0.0;
            if (forwardInput != 0.0F || strafeInput != 0.0F) {
               double directionRadians = MovementDirectionUtils.directionRadians(
                  player.getYRot(), forwardInput, strafeInput
               );
               movementX = -Math.sin(directionRadians);
               movementZ = Math.cos(directionRadians);
            }

            double verticalInput = 0.0;
            if (player.input.keyPresses.jump()) {
               verticalInput++;
            }

            if (player.input.keyPresses.shift()) {
               verticalInput--;
            }

            Vec3 movement = new Vec3(movementX, verticalInput, movementZ);
            if (movement.lengthSqr() < MIN_MANUAL_MOVEMENT_LENGTH_SQUARED) {
               player.setDeltaMovement(Vec3.ZERO);
            } else {
               player.setDeltaMovement(
                  this.collisionFreeVelocity(player, movement.normalize().scale(speed), speed)
               );
            }
         }
      }
   }

   private static BlockPos snapCaveNodeToGrid(BlockPos position) {
      return new BlockPos(
         Math.floorDiv(position.getX(), 8) * 8,
         Math.floorDiv(position.getY(), 8) * 8,
         Math.floorDiv(position.getZ(), 8) * 8
      );
   }

   private void parseSelectedTargets() {
      String targetIdsText = this.targetIdsText.getValue() == null ? "" : this.targetIdsText.getValue();
      if (!targetIdsText.equals(this.cachedTargetIdsText)) {
         this.cachedTargetIdsText = targetIdsText;
         this.selectedTargetIds.clear();

         for (String entry : targetIdsText.split(TARGET_ID_PARSE_DELIMITER)) {
            String targetId = entry.trim();
            if (!targetId.isEmpty()) {
               if (sg.BaseFinderTarget.byId(targetId) == null) {
                  String resolvedId = sg.BaseFinderTarget.resolveLegacyId(targetId);
                  if (resolvedId == null) {
                     continue;
                  }

                  targetId = resolvedId;
               }

               this.selectedTargetIds.add(targetId);
            }
         }
      }
   }

   public static int[] defaultHeightRange() {
      return new int[]{-64, 30};
   }

   private String moveThroughShaftOrFailure(int targetY) {
      LocalPlayer player = mc.player;
      ClientLevel level = mc.level;
      if (level == null) {
         return SHAFT_MISSING_LEVEL_REASON;
      }

      double shaftCenterX = this.state.shaftColumnX + SHAFT_MOVEMENT_CENTER_X;
      double shaftCenterZ = this.state.shaftColumnZ + SHAFT_MOVEMENT_CENTER_Z;
      double deltaX = shaftCenterX - player.getX();
      double deltaZ = shaftCenterZ - player.getZ();
      boolean atShaft = deltaX * deltaX
            + deltaZ * deltaZ
         < SHAFT_CENTER_DISTANCE_SQUARED;
      int feetY = Mth.floor(player.getY() + SHAFT_FEET_Y_EPSILON);
      boolean descending = player.getY() > targetY + SHAFT_DESCENT_Y_TOLERANCE;
      BlockPos blockToDig = null;
      int clearanceY = targetY;
      if (descending) {
         for (int y = feetY - 1;
            y >= targetY;
            y--
         ) {
            BlockPos shaftBlock = new BlockPos(this.state.shaftColumnX, y, this.state.shaftColumnZ);
            if (this.isLava(shaftBlock)) {
               return "в шахте лава на " + y;
            }

            if (level.getBlockState(shaftBlock).blocksMotion()) {
               blockToDig = shaftBlock;
               clearanceY = y + 1;
               break;
            }
         }
      } else {
         for (int y = feetY + 2;
            y <= targetY + 1;
            y++
         ) {
            BlockPos shaftBlock = new BlockPos(this.state.shaftColumnX, y, this.state.shaftColumnZ);
            if (this.isLava(shaftBlock)) {
               return "над шахтой лава на " + y;
            }

            if (level.getBlockState(shaftBlock).blocksMotion()) {
               blockToDig = shaftBlock;
               clearanceY = y - 2;
               break;
            }
         }
      }

      if (descending ? clearanceY <= targetY : clearanceY >= targetY) {
         blockToDig = null;
      }

      double verticalVelocity;
      if (!atShaft) {
         verticalVelocity = 0.0;
         blockToDig = null;
      } else {
         double movementTargetY = descending
            ? Math.max(targetY, clearanceY) + SHAFT_DESCENT_TARGET_Y_OFFSET
            : Math.min(targetY, clearanceY);
         verticalVelocity = Mth.clamp(movementTargetY - player.getY(), MIN_SHAFT_VERTICAL_VELOCITY, MAX_SHAFT_VERTICAL_VELOCITY);
      }

      player.setDeltaMovement(
         Mth.clamp(deltaX, MIN_SHAFT_X_VELOCITY, MAX_SHAFT_X_VELOCITY),
         verticalVelocity,
         Mth.clamp(deltaZ, MIN_SHAFT_Z_VELOCITY, MAX_SHAFT_Z_VELOCITY)
      );
      player.fallDistance = 0.0F;
      if (blockToDig != null
         && Math.abs(
               player.getY() - (descending ? clearanceY + SHAFT_DESCENT_DIG_Y_OFFSET : clearanceY)
            )
            > SHAFT_DIG_REACH_Y_TOLERANCE) {
         blockToDig = null;
      }

      if (blockToDig == null) {
         this.stopDigging();
         return null;
      } else {
         return this.digBlockOrFailure(blockToDig);
      }
   }

   private BlockPos pollNearestCaveNode() {
      LocalPlayer player = mc.player;
      BlockPos nearestNode = null;
      double nearestDistanceSquared = INITIAL_NEAREST_CAVE_NODE_DISTANCE;

      for (BlockPos node : this.state.caveNodeQueue) {
         double distanceSquared = node.distToCenterSqr(
            player.getX(), player.getY(), player.getZ()
         );
         if (distanceSquared < nearestDistanceSquared) {
            nearestDistanceSquared = distanceSquared;
            nearestNode = node;
         }
      }

      if (nearestNode != null) {
         this.state.caveNodeQueue.remove(nearestNode);
         this.state.queuedCaveNodes.remove(nearestNode.asLong());
      }

      return nearestNode;
   }

   private void selectNextSegment() {
      LocalPlayer player = mc.player;
      this.state.segmentStartX = player.getX();
      this.state.segmentStartZ = player.getZ();
      double deltaX = this.state.routeTargetX - this.state.segmentStartX;
      double deltaZ = this.state.routeTargetZ - this.state.segmentStartZ;
      double remainingDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      double segmentLength = Math.min(
         this.segmentLength.getValue().floatValue(),
         this.loadedSegmentLength(
            deltaX / Math.max(remainingDistance, MIN_SEGMENT_DIRECTION_X_DISTANCE),
            deltaZ / Math.max(remainingDistance, MIN_SEGMENT_DIRECTION_Z_DISTANCE)
         )
      );
      segmentLength = Math.max(segmentLength, MIN_UNLOADED_SEGMENT_LENGTH);
      this.state.currentSegmentLength = segmentLength;
      if (!(remainingDistance <= segmentLength) && !(remainingDistance < MIN_SEGMENT_DISTANCE)) {
         this.state.finalSegment = false;
         this.state.segmentTargetX = this.clampSegmentCoordinate(
            chunkCenterCoordinate((int)Math.round(this.state.segmentStartX + deltaX / remainingDistance * segmentLength)), this.state.segmentStartX, this.state.routeTargetX
         );
         this.state.segmentTargetZ = this.clampSegmentCoordinate(
            chunkCenterCoordinate((int)Math.round(this.state.segmentStartZ + deltaZ / remainingDistance * segmentLength)), this.state.segmentStartZ, this.state.routeTargetZ
         );
      } else {
         this.state.finalSegment = true;
         this.state.segmentTargetX = (int)Math.round(this.state.routeTargetX);
         this.state.segmentTargetZ = (int)Math.round(this.state.routeTargetZ);
      }

      this.state.currentGoal = null;
   }

   private void logDebug(String category, String message) {
      if (this.debug.getValue()) {
         sg.FlightDebugLog.log(BotSessionManager.getInstance().getCurrentAccountName(), category, message);
      }
   }

   private void refreshRenderLists(LocalPlayer player, ClientLevel level) {
      String dimension = level.dimension().location().toString();
      String serverKey = this.serverKey();
      double renderRadius = Math.max(MIN_RENDER_RADIUS, mc.options.getEffectiveRenderDistance() * RENDER_BLOCKS_PER_CHUNK);
      double renderRadiusSquared = renderRadius * renderRadius;
      List<BlockPos> blocks = new ArrayList<>();
      List<BlockPos> fallbackCenters = new ArrayList<>();
      List<BlockPos> centers = new ArrayList<>();

      for (sg.BaseFinderBaseStore.Base base : cachedBases) {
         if (base.dimension().equals(dimension) && base.anarchy().equals(serverKey)) {
            BlockPos position = base.center();
            centers.add(position);
            if (base.collectNearbyBlocks(
                  player.getX(),
                  player.getY(),
                  player.getZ(),
                  renderRadiusSquared,
                  blocks
               )
               == 0) {
               fallbackCenters.add(position);
            }
         }
      }

      boolean limitExceeded = blocks.size() > 2048;
      if (limitExceeded) {
         blocks.sort(
            Comparator.comparingDouble(
               position -> player.distanceToSqr(
                  position.getX() + RENDER_SORT_CENTER_X, position.getY() + RENDER_SORT_CENTER_Y, position.getZ() + RENDER_SORT_CENTER_Z
               )
            )
         );
         blocks = new ArrayList<>(blocks.subList(0, 2048));
      }

      if (limitExceeded != renderLimitExceeded) {
         renderLimitExceeded = limitExceeded;
         if (limitExceeded) {
            this.logDebug(RENDER_LIMIT_LOG_CATEGORY, RENDER_LIMIT_MESSAGE);
         }
      }

      renderedBlocks = blocks;
      baseFallbackCenters = fallbackCenters;
      tracerCenters = centers;
   }

   private void queueMatchingChunkSections(LevelChunk chunk) {
      boolean hasOddBasaltTarget = this.state.oddBasaltTarget != null;
      if (!this.state.blockTargets.isEmpty() || hasOddBasaltTarget) {
         LevelChunkSection[] sections = chunk.getSections();

         for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            LevelChunkSection section = sections[sectionIndex];
            if (section != null
               && !section.hasOnlyAir()
               && section.maybeHas(
                  blockState -> this.state.blockTargets.containsKey(blockState.getBlock())
                     || hasOddBasaltTarget && blockState.is(Blocks.BASALT)
               )) {
               this.state.sectionScanQueue.addLast(new int[]{chunk.getPos().x, chunk.getPos().z, sectionIndex});
            }
         }
      }
   }

   private void selectBestHotbarTool(BlockState blockState, BlockPos position) {
      LocalPlayer player = mc.player;
      int bestSlot = player.getInventory().selected;
      float bestDestroySpeed = player.getInventory().getItem(bestSlot).getDestroySpeed(blockState);

      for (int slot = 0; slot < 9; slot++) {
         float destroySpeed = player.getInventory()
            .getItem(slot)
            .getDestroySpeed(blockState);
         if (destroySpeed > bestDestroySpeed + TOOL_SPEED_IMPROVEMENT_THRESHOLD) {
            bestDestroySpeed = destroySpeed;
            bestSlot = slot;
         }
      }

      if (bestSlot != player.getInventory().selected) {
         player.getInventory().selected = bestSlot;
      }
   }

   public int visitedChunkCount() {
      return sg.BaseFinderChunkStore.visitedCount(this.serverKey());
   }

   private void saveSelectedTargets() {
      this.cachedTargetIdsText = String.join(TARGET_ID_SAVE_DELIMITER, this.selectedTargetIds);
      this.targetIdsText.setValue(this.cachedTargetIdsText);
   }

   private static void trimRecentNodeList(List<BlockPos> nodes) {
      while (nodes.size() > 512) {
         nodes.remove(0);
      }
   }

   private static String formatCoordinate(double value) {
      return String.format(Locale.ROOT, COORDINATE_FORMAT, value);
   }

   private void setGoalAndPath(BlockPos position, boolean cancelStaleSegment) {
      if (position != null) {
         IBaritone baritone = this.baritone();
         if (baritone != null) {
            boolean matchesCurrentGoal = baritone.getCustomGoalProcess().getGoal() instanceof GoalBlock currentGoal
               && currentGoal.x == position.getX()
               && currentGoal.y == position.getY()
               && currentGoal.z == position.getZ();
            if (!matchesCurrentGoal || !baritone.getCustomGoalProcess().isActive()) {
               if (cancelStaleSegment) {
                  this.cancelStalePathSegment(position);
               }

               baritone.getCustomGoalProcess()
                  .setGoalAndPath(new GoalBlock(position.getX(), position.getY(), position.getZ()));
            }
         }
      }
   }

   private Vec3 collisionFreeVelocity(LocalPlayer player, Vec3 movement, double speed) {
      if (this.isMovementCollisionFree(player, movement)) {
         return movement;
      }

      Vec3[] axisMovements = new Vec3[]{
         new Vec3(0.0, movement.y, 0.0),
         new Vec3(movement.x, 0.0, movement.z),
         new Vec3(movement.x, 0.0, 0.0),
         new Vec3(0.0, 0.0, movement.z)
      };

      for (Vec3 axisMovement : axisMovements) {
         if (!(axisMovement.lengthSqr() < MIN_AXIS_MOVEMENT_LENGTH_SQUARED)) {
            Vec3 scaledMovement = axisMovement.normalize().scale(speed);
            if (this.isMovementCollisionFree(player, scaledMovement)) {
               return scaledMovement;
            }
         }
      }

      return movement;
   }

   private void lookAtBlock(BlockPos position) {
      LocalPlayer player = mc.player;
      Vec3 eyePosition = player.getEyePosition();
      double deltaX = position.getX() + LOOK_TARGET_CENTER_X - eyePosition.x;
      double deltaY = position.getY() + LOOK_TARGET_CENTER_Y - eyePosition.y;
      double deltaZ = position.getZ() + LOOK_TARGET_CENTER_Z - eyePosition.z;
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      player.setYRot(
         (float)(Mth.atan2(deltaZ, deltaX) * YAW_DEGREES_PER_HALF_TURN / YAW_RADIANS_PER_HALF_TURN) - LOOK_YAW_OFFSET
      );
      player.setXRot((float)(-(Mth.atan2(deltaY, horizontalDistance) * PITCH_DEGREES_PER_HALF_TURN / PITCH_RADIANS_PER_HALF_TURN)));
   }

   private String conflictingAutomationModule() {
      BotSessionManager sessionManager = BotSessionManager.getInstance();

      for (Module module : Modules.getInstance().getModules()) {
         if (module != this) {
            String moduleName = module.getName();
            if ((moduleName.equals(XRAY_BARITONE_MODULE) || moduleName.equals(MINE_BARITONE_MODULE) || moduleName.equals(AUTO_LOOTER_MODULE))
               && sessionManager.isModuleActiveForCurrentSession(module)) {
               return moduleName;
            }
         }
      }

      return null;
   }

   private boolean isChunkWithinScanRadius(double x, double z, int chunkX, int chunkZ) {
      int chunkMinX = chunkX << 4;
      int chunkMinZ = chunkZ << 4;
      double distanceX = Math.max(
         Math.max(chunkMinX - x, 0.0), x - (chunkMinX + 15)
      );
      double distanceZ = Math.max(
         Math.max(chunkMinZ - z, 0.0), z - (chunkMinZ + 15)
      );
      return distanceX * distanceX + distanceZ * distanceZ <= CHUNK_SCAN_RADIUS_SQUARED;
   }

   private static double square(double value) {
      return value * value;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive()) {
         Set<Block> selectedBlocks = selectedTargetBlocks;
         if (!selectedBlocks.isEmpty()) {
            if (event.getPacket() instanceof ClientboundBlockUpdatePacket blockUpdate) {
               if (selectedBlocks.contains(blockUpdate.getBlockState().getBlock())) {
                  BlockPos position = blockUpdate.getPos().immutable();
                  BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.handleBlockUpdates(List.of(position)));
               }
            } else {
               if (event.getPacket() instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
                  List<BlockPos> positions = new ArrayList<>();
                  sectionUpdate.runUpdates((position, blockState) -> {
                     if (selectedBlocks.contains(blockState.getBlock())) {
                        positions.add(position.immutable());
                     }
                  });
                  if (!positions.isEmpty()) {
                     BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.handleBlockUpdates(positions));
                  }
               }
            }
         }
      }
   }

   private static String formatTerrainHeight(int height) {
      return height == UNKNOWN_FORMATTED_TERRAIN_HEIGHT ? UNKNOWN_TERRAIN_HEIGHT_TEXT : String.valueOf(height);
   }

   private static int[][] createBasaltNeighborOffsets() {
      List<int[]> offsets = new ArrayList<>(26);
      offsets.add(new int[]{0, -1, 0});
      offsets.add(new int[]{0, 1, 0});

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               if (offsetX != 0 || offsetZ != 0) {
                  offsets.add(new int[]{offsetX, offsetY, offsetZ});
               }
            }
         }
      }

      return offsets.toArray(new int[0][]);
   }

   private int scanChunkRadius() {
      int renderDistance = mc.options == null ? 8 : mc.options.getEffectiveRenderDistance();
      return Math.max(2, Math.min(renderDistance, 16));
   }

   private void resetSessionRunState() {
      this.state.currentGoal = null;
      this.state.hasVisitedPosition = false;
      this.state.lastMovementAt = System.currentTimeMillis();
      this.state.consecutiveStuckCount = 0;
      this.state.digDetourUntil = 0L;
      this.state.riseOrRetryUntil = 0L;
      this.state.diggingBlock = null;
      this.state.shaftDiggingStarted = false;
      this.state.exitAttempts = 0;
      this.state.completionAnnounced = false;
      this.state.sessionReady = false;
      this.state.nextSessionReadyCheckAt = 0L;
      this.state.runStartedAt = System.currentTimeMillis();
      this.state.goalHeightChangedAt = 0L;
      this.state.goalHeightChanges = 0;
      this.state.goalHeightChangeWindowAt = 0L;
      this.state.lastTickLogAt = 0L;
      this.state.scannedChunks.clear();
      this.state.queuedChunks.clear();
      this.state.seenEntityIds.clear();
      this.state.sectionScanQueue.clear();
   }

   private boolean isCaveNodeTraversable(BlockPos node) {
      ClientLevel level = mc.level;
      if (level == null) {
         return false;
      }

      if (node.getY() >= level.getMinY() + 2
         && node.getY() <= level.getMaxY() - 2) {
         if (!level.hasChunk(node.getX() >> 4, node.getZ() >> 4)) {
            return false;
         }

         double centerX = node.getX() + CAVE_NODE_CENTER_X;
         double centerZ = node.getZ() + CAVE_NODE_CENTER_Z;
         AABB bounds = new AABB(
            centerX - CAVE_NODE_MIN_X_PADDING,
            node.getY() + CAVE_NODE_MIN_Y_OFFSET,
            centerZ - CAVE_NODE_MIN_Z_PADDING,
            centerX + CAVE_NODE_MAX_X_PADDING,
            node.getY() + CAVE_NODE_MAX_Y_OFFSET,
            centerZ + CAVE_NODE_MAX_Z_PADDING
         );
         if (!level.noCollision(bounds)) {
            return false;
         }

         for (int heightOffset = 0; heightOffset <= 1; heightOffset++) {
            if (level.getBlockState(node.above(heightOffset)).getFluidState().is(FluidTags.LAVA)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean isLava(BlockPos position) {
      ClientLevel level = mc.level;
      return level != null && level.getBlockState(position).getFluidState().is(FluidTags.LAVA);
   }

   private void tickScan() {
      ClientLevel level = mc.level;
      LocalPlayer player = mc.player;
      if (level != null && player != null) {
         this.scanQueuedSections(level);
         if (this.state.scanBacklogLogTimer.hasElapsed(SCAN_BACKLOG_LOG_INTERVAL_MILLIS, true) && (!this.state.sectionScanQueue.isEmpty() || this.state.unloadedChunks > 0)) {
            this.logDebug(SCAN_BACKLOG_LOG_CATEGORY, "очередь секций " + this.state.sectionScanQueue.size() + ", осмотрено чанков " + this.state.scannedChunks.size() + ", не успели " + this.state.unloadedChunks);
            this.state.unloadedChunks = 0;
         }

         if (this.state.chunkScanTimer.hasElapsed(CHUNK_SCAN_INTERVAL_MILLIS, true)) {
            if (this.selectedTargetCount() != 0) {
               String dimension = level.dimension().location().toString();
               String sessionLabel = BotSessionManager.getInstance().getCurrentAccountName();
               this.rebuildTargetBlockMaps();
               this.refreshTargetFingerprint();
               this.invalidateNearbyScanCacheAfterMovement(player);
               sg.BaseFinderBaseStore.saveIfDue();
               sg.BaseFinderChunkStore.saveIfDue();
               int playerChunkX = player.getBlockX() >> 4;
               int playerChunkZ = player.getBlockZ() >> 4;
               int scanRadius = Math.max(this.scanChunkRadius() + 1, 4);

               for (int offsetX = -scanRadius;
                  offsetX <= scanRadius;
                  offsetX++
               ) {
                  for (int offsetZ = -scanRadius;
                     offsetZ <= scanRadius;
                     offsetZ++
                  ) {
                     int chunkX = playerChunkX + offsetX;
                     int chunkZ = playerChunkZ + offsetZ;
                     if (level.hasChunk(chunkX, chunkZ)) {
                        long chunkKey = ChunkPos.asLong(chunkX, chunkZ);
                        boolean needsBlockEntityScan = this.state.scannedChunks.add(chunkKey);
                        boolean needsSectionQueue = Math.max(Math.abs(offsetX), Math.abs(offsetZ)) <= 4
                           && this.state.queuedChunks.add(chunkKey);
                        if (needsBlockEntityScan || needsSectionQueue) {
                           this.scanChunkBlockEntitiesAndQueueSections(
                              level.getChunk(chunkX, chunkZ),
                              dimension,
                              sessionLabel
                           );
                        }
                     }
                  }
               }

               this.scanEntities(level, player, dimension, sessionLabel);
            }
         }
      }
   }

   private void appendDebugState(StringBuilder messageBuilder, LocalPlayer player, long now) {
      if (this.isCavePhase()) {
         messageBuilder.append(DEBUG_CAVE_NODE_PREFIX)
            .append(this.state.currentCaveNode == null ? DEBUG_ABSENT_CAVE_NODE : this.state.currentCaveNode.toShortString())
            .append(DEBUG_CAVE_ENTRANCE_PREFIX)
            .append(this.state.caveEntrance == null ? DEBUG_ABSENT_CAVE_ENTRANCE : this.state.caveEntrance.toShortString())
            .append(DEBUG_VISITED_CAVE_NODES_PREFIX)
            .append(this.state.visitedCaveNodes.size())
            .append(DEBUG_QUEUED_CAVE_NODES_PREFIX)
            .append(this.state.caveNodeQueue.size())
            .append(DEBUG_SHAFT_COLUMN_PREFIX)
            .append(this.state.shaftColumnX)
            .append(',')
            .append(this.state.shaftColumnZ)
            .append(DEBUG_SHAFT_ENTRY_HEIGHT_PREFIX)
            .append(this.state.shaftEntryY)
            .append(DEBUG_AT_SHAFT_COLUMN_PREFIX)
            .append(this.isAtShaftColumn() ? DEBUG_AT_SHAFT_YES : DEBUG_AT_SHAFT_NO)
            .append(DEBUG_DIGGING_BLOCK_PREFIX)
            .append(this.state.diggingBlock == null ? DEBUG_ABSENT_DIGGING_BLOCK : this.state.diggingBlock.toShortString());
         if (this.state.diggingBlock != null && mc.level != null) {
            BlockState diggingState = mc.level.getBlockState(this.state.diggingBlock);
            messageBuilder.append('(')
               .append(diggingState.getBlock().getDescriptionId())
               .append(DEBUG_DIGGING_HARDNESS_PREFIX)
               .append(formatCoordinate(diggingState.getDestroySpeed(mc.level, this.state.diggingBlock)))
               .append(DEBUG_DIGGING_DURATION_PREFIX)
               .append(System.currentTimeMillis() - this.state.diggingBlockStartedAt)
               .append(DEBUG_DIGGING_DURATION_SUFFIX);
         }
      }

      messageBuilder.append(DEBUG_GOAL_PREFIX)
         .append(this.state.currentGoal == null ? DEBUG_ABSENT_GOAL : this.state.currentGoal.toShortString())
         .append(DEBUG_SEGMENT_TARGET_PREFIX)
         .append(this.state.segmentTargetX)
         .append(',')
         .append(this.state.segmentTargetZ)
         .append(this.state.finalSegment ? DEBUG_FINAL_SEGMENT_SUFFIX : "")
         .append(DEBUG_SEGMENT_LENGTH_PREFIX)
         .append(formatCoordinate(this.state.currentSegmentLength))
         .append(DEBUG_SEGMENT_REMAINING_PREFIX)
         .append(this.state.currentGoal == null ? DEBUG_UNKNOWN_SEGMENT_REMAINING : formatCoordinate(Math.hypot(this.state.segmentTargetX - player.getX(), this.state.segmentTargetZ - player.getZ())));

      try {
         IBaritone baritone = this.baritone();
         IPathingBehavior pathingBehavior = baritone.getPathingBehavior();
         Goal goal = baritone.getCustomGoalProcess().getGoal();
         IPathExecutor executor = pathingBehavior.getCurrent();
         messageBuilder.append(DEBUG_PATHING_PREFIX)
            .append(pathingBehavior.isPathing() ? DEBUG_PATHING_YES : DEBUG_PATHING_NO)
            .append(DEBUG_GOAL_PROCESS_PREFIX)
            .append(baritone.getCustomGoalProcess().isActive() ? DEBUG_GOAL_PROCESS_ACTIVE : DEBUG_GOAL_PROCESS_INACTIVE)
            .append(DEBUG_BARITONE_GOAL_PREFIX)
            .append(goal == null ? DEBUG_ABSENT_BARITONE_GOAL : goal.toString());
         if (executor != null && executor.getPath() != null) {
            BetterBlockPos pathDestination = executor.getPath().getDest();
            messageBuilder.append(DEBUG_PATH_LENGTH_PREFIX)
               .append(executor.getPath().length())
               .append(DEBUG_PATH_DESTINATION_PREFIX)
               .append(pathDestination == null ? DEBUG_UNKNOWN_PATH_DESTINATION : pathDestination.toShortString())
               .append(
                  goal != null
                        && pathDestination != null
                        && goal.isInGoal(pathDestination.x, pathDestination.y, pathDestination.z)
                     ? DEBUG_PATH_REACHES_GOAL
                     : DEBUG_PATH_TRUNCATED
               );
         } else {
            messageBuilder.append(DEBUG_ABSENT_PATH_SEGMENT);
         }
      } catch (Throwable pathSnapshotFailure) {
         messageBuilder.append(DEBUG_PATH_SNAPSHOT_FAILURE_PREFIX).append(pathSnapshotFailure);
      }

      messageBuilder.append(DEBUG_TERRAIN_SAMPLES_PREFIX)
         .append(this.state.validTerrainSamples)
         .append('/')
         .append(this.state.totalTerrainSamples)
         .append(DEBUG_CLEARANCE_RAISES_PREFIX)
         .append(this.state.goalClearanceRaises)
         .append(DEBUG_PLAYER_TERRAIN_PREFIX)
         .append(formatTerrainHeight(this.terrainHeight(Mth.floor(player.getX()), Mth.floor(player.getZ()))))
         .append(DEBUG_TARGET_TERRAIN_PREFIX)
         .append(formatTerrainHeight(this.terrainHeight(this.state.segmentTargetX, this.state.segmentTargetZ)));

      try {
         if (this.baritone() instanceof Baritone creativeFlightBaritone) {
            messageBuilder.append(DEBUG_FLIGHT_PERMISSION_PREFIX)
               .append(player.getAbilities().mayfly)
               .append(DEBUG_FLYING_PREFIX)
               .append(player.getAbilities().flying)
               .append(DEBUG_BARITONE_FLIGHT_ALLOWED_PREFIX)
               .append(creativeFlightBaritone.isCreativeFlyAllowed())
               .append(DEBUG_BARITONE_FLIGHT_MODE_PREFIX)
               .append(creativeFlightBaritone.isCreativeFlyMode())
               .append(DEBUG_BARITONE_STRAIGHT_FLIGHT_PREFIX)
               .append(creativeFlightBaritone.isCreativeFlyStraight())
               .append(DEBUG_BARITONE_FLIGHT_SPEED_PREFIX)
               .append(formatCoordinate(creativeFlightBaritone.getCreativeFlySpeed()))
               .append(DEBUG_BARITONE_DIGGING_PREFIX)
               .append(creativeFlightBaritone.isCreativeFlyDigging())
               .append(
                  creativeFlightBaritone.getCreativeFlyDigTarget() == null
                     ? ""
                     : "@" + creativeFlightBaritone.getCreativeFlyDigTarget().toShortString()
               );
         }
      } catch (Throwable ignoredFlightSnapshotFailure) {
      }

      messageBuilder.append(DEBUG_STUCK_DURATION_PREFIX)
         .append(now - this.state.lastMovementAt)
         .append(DEBUG_CONSECUTIVE_STUCK_PREFIX)
         .append(this.state.consecutiveStuckCount)
         .append(now < this.state.digDetourUntil ? DEBUG_DIG_DETOUR_MARKER : "")
         .append(now < this.state.riseOrRetryUntil ? DEBUG_RISE_MARKER : "");
   }

   public int[] heightRangeForTarget(sg.BaseFinderTarget target) {
      this.parseHeightRanges();
      int[] customRange = this.targetHeightRanges.get(target.id());
      return customRange != null ? customRange : defaultHeightRangeForTarget(target);
   }

   private int ringCornerCoordinate(int radius, int sign) {
      int insetRadius = radius - 8;
      int coordinate = chunkCenterCoordinate(sign > 0 ? insetRadius : -insetRadius);
      if (sign > 0 && coordinate > insetRadius) {
         coordinate -= 16;
      }

      if (sign < 0 && coordinate < -insetRadius) {
         coordinate += 16;
      }

      return coordinate;
   }

   private int cornerX(int cornerIndex) {
      return this.ringCornerCoordinate(this.state.ringRadius, CORNER_SIGNS[cornerIndex][0]);
   }

   @Override
   protected void onDisabled() {
      syncSessionState();
      this.stopAndResetForContextChange();
      super.onDisabled();
   }

   public void clearCustomHeightRange(sg.BaseFinderTarget target) {
      this.parseHeightRanges();
      this.targetHeightRanges.remove(target.id());
      this.saveHeightRanges();
   }

   private void tickCaveSweep() {
      LocalPlayer player = mc.player;
      long now = System.currentTimeMillis();
      if (now - this.state.caveApproachStartedAt > CAVE_SWEEP_TIMEOUT_MILLIS) {
         this.beginCaveExit(CAVE_SWEEP_TIMEOUT_REASON);
      } else {
         if (this.state.currentCaveNode != null) {
            boolean nodeReached = player.distanceToSqr(
                  this.state.currentCaveNode.getX() + CAVE_REACH_TARGET_CENTER_X, this.state.currentCaveNode.getY() + CAVE_REACH_TARGET_CENTER_Y, this.state.currentCaveNode.getZ() + CAVE_REACH_TARGET_CENTER_Z
               )
               < CAVE_NODE_REACHED_DISTANCE_SQUARED;
            boolean nodeTimedOut = now - this.state.caveNodeSelectedAt > CAVE_NODE_TIMEOUT_MILLIS;
            if (nodeReached || nodeTimedOut) {
               this.state.visitedCaveNodes.add(this.state.currentCaveNode.asLong());
               if (nodeReached) {
                  this.enqueueCaveNeighbors(this.state.currentCaveNode);
               } else {
                  this.logDebug(CAVE_NODE_UNREACHABLE_LOG_CATEGORY, "узел " + this.state.currentCaveNode.toShortString() + " недостижим — пропускаю");
               }

               this.state.currentCaveNode = null;
            }
         }

         if (this.state.currentCaveNode == null) {
            this.enqueueCaveNeighbors(snapCaveNodeToGrid(player.blockPosition()));

            while ((this.state.currentCaveNode = this.pollNearestCaveNode()) != null && !this.isCaveNodeTraversable(this.state.currentCaveNode)) {
               this.state.visitedCaveNodes.add(this.state.currentCaveNode.asLong());
            }

            if (this.state.currentCaveNode == null) {
               this.beginCaveExit(CAVE_SWEEP_COMPLETE_REASON);
               return;
            }

            this.state.caveNodeSelectedAt = now;
            this.state.forceGoalRefresh = true;
         }

         this.setGoalAndPath(this.state.currentCaveNode, this.state.forceGoalRefresh);
         this.state.forceGoalRefresh = false;
      }
   }

   public void setHeightRange(sg.BaseFinderTarget target, int firstY, int secondY) {
      this.parseHeightRanges();
      int minY = Math.max(-64, Math.min(firstY, secondY));
      int maxY = Math.min(320, Math.max(firstY, secondY));
      int[] defaultRange = defaultHeightRangeForTarget(target);
      if (minY == defaultRange[0] && maxY == defaultRange[1]) {
         this.targetHeightRanges.remove(target.id());
      } else {
         this.targetHeightRanges.put(target.id(), new int[]{minY, maxY});
      }

      this.saveHeightRanges();
   }

   private BlockPos findCaveEntrance() {
      ClientLevel level = mc.level;
      LocalPlayer player = mc.player;
      int x = player.getBlockX();
      int z = player.getBlockZ();
      int terrainHeight = this.terrainHeight(x, z);
      if (terrainHeight == UNKNOWN_CAVE_ENTRANCE_TERRAIN_HEIGHT) {
         return null;
      }

      if (player.getBlockY() > terrainHeight + 24) {
         return null;
      }

      if (player.getBlockY() < terrainHeight - 24) {
         return null;
      }

      int searchTopY = Math.min(terrainHeight - 8, player.getBlockY() - 3);
      int searchBottomY = Math.max(level.getMinY() + 2, terrainHeight - 60);
      if (searchTopY <= searchBottomY) {
         return null;
      }

      boolean foundCeiling = false;
      int clearanceBlocks = 0;

      for (int y = searchTopY;
         y >= searchBottomY;
         y--
      ) {
         if (level.getBlockState(new BlockPos(x, y, z))
            .blocksMotion()) {
            foundCeiling = true;
            clearanceBlocks = 0;
         } else if (foundCeiling) {
            if (++clearanceBlocks >= 3) {
               return new BlockPos(x, y + 1, z);
            }
         }
      }

      return null;
   }

   private IBaritone baritone() {
      IBaritone playerBaritone = BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
      return playerBaritone != null ? playerBaritone : BaritoneAPI.getProvider().getPrimaryBaritone();
   }

   private void syncFlightAbilities() {
      LocalPlayer player = mc.player;
      if (player != null) {
         boolean flying = player.getAbilities().flying;
         long now = System.currentTimeMillis();
         if (flying != this.state.lastSyncedFlying) {
            if (now - this.state.flightAbilitiesSyncedAt >= FLIGHT_ABILITIES_SYNC_INTERVAL_MILLIS) {
               this.state.lastSyncedFlying = flying;
               this.state.flightAbilitiesSyncedAt = now;
               player.onUpdateAbilities();
            }
         }
      }
   }

   @Override
   public void onOwnerRevoked() {
      syncSessionState();
      this.stopAndResetForContextChange();
   }

   public void toggleTarget(String targetId) {
      this.parseSelectedTargets();
      if (!this.selectedTargetIds.remove(targetId)) {
         this.selectedTargetIds.add(targetId);
      }

      this.saveSelectedTargets();
   }

   private String serverKey() {
      try {
         return BotSessionManager.getInstance().getCachedAnarchy(mc.level);
      } catch (Throwable ignoredServerKeyFailure) {
         return "";
      }
   }

   private void updateSectionScanRate() {
      long now = System.currentTimeMillis();
      if (this.state.scanRateSampleAt == 0L) {
         this.state.scanRateSampleAt = now;
         this.state.sectionsAtRateSample = this.state.sectionsScanned;
      } else {
         long elapsedMillis = now - this.state.scanRateSampleAt;
         if (elapsedMillis >= SCAN_RATE_INTERVAL_MILLIS) {
            this.state.sectionsPerSecond = (this.state.sectionsScanned - this.state.sectionsAtRateSample) * SCAN_RATE_MILLIS_PER_SECOND / elapsedMillis;
            this.state.scanRateSampleAt = now;
            this.state.sectionsAtRateSample = this.state.sectionsScanned;
         }
      }
   }

   private sg.BaseFinderTarget selectedEntityTarget(EntityType<?> entityType) {
      sg.BaseFinderTarget target = sg.BaseFinderTarget.forEntityType(entityType);
      return target != null && this.isTargetSelected(target.id()) ? target : null;
   }

   public int visitedChunkCountForCurrentSession() {
      syncSessionState();
      return sg.BaseFinderChunkStore.visitedCount(this.serverKey());
   }

   private void recordBaseTarget(sg.BaseFinderTarget target, BlockPos position, String dimension, String sessionLabel) {
      if (this.isWithinTargetHeightRange(target, position.getY())) {
         int previousBaseCount = sg.BaseFinderBaseStore.size();
         sg.BaseFinderBaseStore.Base base = sg.BaseFinderBaseStore.recordBlock(
            target, position, dimension, this.serverKey(), sessionLabel
         );
         if (sg.BaseFinderBaseStore.size() > previousBaseCount) {
            BlockPos center = base.center();
            ClientChat.send(
               "§a[BaseFinder] Найдена база: §f"
                  + center.getX()
                  + " "
                  + center.getY()
                  + " "
                  + center.getZ()
                  + " §7("
                  + target.displayName()
                  + ")"
            );
            this.logTrace("новая база " + center.toShortString() + " по признаку " + target.displayName());
         }
      }
   }

   private void tickSessionMaintenance() {
      long now = System.currentTimeMillis();
      if (now - this.state.lastMaintenanceAt >= SESSION_MAINTENANCE_INTERVAL_MILLIS) {
         this.state.lastMaintenanceAt = now;
         this.setSessionTemporaryViewDistance();
         if (sg.ClientTraceLog.isEnabled()) {
            LocalPlayer player = mc.player;
            this.logTrace(
               "поз="
                  + player.getBlockX()
                  + " "
                  + player.getBlockY()
                  + " "
                  + player.getBlockZ()
                  + " чанков="
                  + sg.BaseFinderChunkStore.visitedCount(this.serverKey())
                  + " баз="
                  + sg.BaseFinderBaseStore.size()
                  + " полёт="
                  + (this.state.playerFlightOwned ? MAINTENANCE_FLIGHT_YES : MAINTENANCE_FLIGHT_NO)
            );
         }
      }
   }

   private void clearSessionTemporaryViewDistance() {
      try {
         BotSessionManager.getInstance().clearCurrentBotTemporaryViewDistance();
      } catch (Throwable ignoredSessionCleanupFailure) {
      }
   }

   private boolean isWithinTargetHeightRange(sg.BaseFinderTarget target, int y) {
      int[] heightRange = this.heightRangeForTarget(target);
      return y >= heightRange[0] && y <= heightRange[1];
   }

   public boolean isTargetSelected(String targetId) {
      this.parseSelectedTargets();
      return this.selectedTargetIds.contains(targetId);
   }

   private void recoverFromStuckMovement() {
      LocalPlayer player = mc.player;
      long now = System.currentTimeMillis();
      if (this.state.phase == BaseFinder.Phase.CAVE_ENTER || this.state.diggingBlock != null) {
         this.state.stuckSampleX = player.getX();
         this.state.stuckSampleY = player.getY();
         this.state.stuckSampleZ = player.getZ();
         this.state.lastMovementAt = now;
         this.state.consecutiveStuckCount = 0;
      } else if (now < this.state.riseOrRetryUntil + STUCK_RISE_GRACE_MILLIS) {
         this.state.stuckSampleX = player.getX();
         this.state.stuckSampleY = player.getY();
         this.state.stuckSampleZ = player.getZ();
         this.state.lastMovementAt = now;
      } else {
         double distanceMoved = Math.sqrt(
            square(player.getX() - this.state.stuckSampleX)
               + square(player.getY() - this.state.stuckSampleY)
               + square(player.getZ() - this.state.stuckSampleZ)
         );
         if (distanceMoved > MOVEMENT_PROGRESS_DISTANCE) {
            this.state.stuckSampleX = player.getX();
            this.state.stuckSampleY = player.getY();
            this.state.stuckSampleZ = player.getZ();
            this.state.lastMovementAt = now;
            this.state.consecutiveStuckCount = 0;
         } else if (now - this.state.lastMovementAt >= STUCK_TIMEOUT_MILLIS) {
            this.state.lastMovementAt = now;
            this.state.consecutiveStuckCount++;
            this.state.stuckSampleX = player.getX();
            this.state.stuckSampleY = player.getY();
            this.state.stuckSampleZ = player.getZ();
            if (!this.isCavePhase()) {
               this.state.digDetourUntil = now + STUCK_DIG_DETOUR_MILLIS;
            }

            this.state.currentGoal = null;
            this.state.forceGoalRefresh = true;
            this.cancelPathAsync();
            String recoveryAction;
            if (this.state.consecutiveStuckCount >= 3) {
               this.state.consecutiveStuckCount = 0;
               this.selectNextSegment();
               recoveryAction = STUCK_SKIP_POINT_ACTION;
            } else if (this.state.consecutiveStuckCount >= 2) {
               this.state.riseOrRetryUntil = now + STUCK_RISE_DURATION_MILLIS;
               recoveryAction = STUCK_RISE_ACTION;
            } else {
               recoveryAction = STUCK_REBUILD_PATH_ACTION;
            }

            String message = "застрял у "
               + player.getBlockX()
               + " "
               + player.getBlockY()
               + " "
               + player.getBlockZ()
               + " (подряд "
               + this.state.consecutiveStuckCount
               + ") — "
               + recoveryAction;
            this.logTrace(message);
            this.logDebug(
               STUCK_LOG_CATEGORY,
               message
                  + "; точка="
                  + this.state.segmentTargetX
                  + ","
                  + this.state.segmentTargetZ
                  + " земля="
                  + formatTerrainHeight(this.terrainHeight(player.getBlockX(), player.getBlockZ()))
                  + " вцели="
                  + formatTerrainHeight(this.terrainHeight(this.state.segmentTargetX, this.state.segmentTargetZ))
            );
         }
      }
   }

   private int terrainHeight(int x, int z) {
      ClientLevel level = mc.level;
      if (level == null) {
         return UNKNOWN_MISSING_LEVEL_HEIGHT;
      }

      if (!level.hasChunk(x >> 4, z >> 4)) {
         return UNKNOWN_MISSING_CHUNK_HEIGHT;
      }

      int terrainHeight = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
      return terrainHeight <= level.getMinY() + 1 ? UNKNOWN_EMPTY_HEIGHTMAP_HEIGHT : terrainHeight;
   }

   private void finishSpiral() {
      if (!this.state.completionAnnounced) {
         this.state.completionAnnounced = true;
         this.disableBaritoneFlight();
         this.cancelPathAsync();
         this.clearSessionTemporaryViewDistance();
         long elapsedSeconds = (System.currentTimeMillis() - this.state.runStartedAt) / MILLIS_PER_SECOND_ELAPSED;
         ClientChat.send(
            "§a[BaseFinder] Спираль пройдена: "
               + this.state.lapsDone
               + " витков за "
               + elapsedSeconds
               + "с, записано чанков: "
               + sg.BaseFinderChunkStore.visitedCount(this.serverKey())
         );
         this.logTrace(
            "спираль пройдена, витков " + this.state.lapsDone + ", чанков " + sg.BaseFinderChunkStore.visitedCount(this.serverKey()) + " за " + elapsedSeconds + "с"
         );
      }
   }

   private void beginCaveEntry(BlockPos entrance) {
      this.state.phase = BaseFinder.Phase.CAVE_ENTER;
      this.state.caveEntrance = entrance;
      this.state.shaftColumnX = entrance.getX();
      this.state.shaftColumnZ = entrance.getZ();
      this.state.shaftEntryY = mc.player.getBlockY();
      this.state.diggingBlock = null;
      this.state.caveApproachStartedAt = System.currentTimeMillis();
      this.state.visitedCaveNodes.clear();
      this.state.queuedCaveNodes.clear();
      this.state.caveNodeQueue.clear();
      this.state.currentCaveNode = null;
      this.state.currentGoal = null;
      this.state.forceGoalRefresh = true;
      this.cancelPathAsync();
      this.logTrace("нашёл полость " + entrance.toShortString() + " — прокапываюсь");
      this.logDebug(CAVE_ENTRY_LOG_CATEGORY, "вход " + entrance.toShortString() + ", копаю шахту с " + this.state.shaftEntryY);
   }

   private boolean isOddBasalt(
      ClientLevel level,
      BlockPos.MutableBlockPos cursor,
      int x,
      int y,
      int z,
      BlockState blockState
   ) {
      Direction.Axis axis = blockState.getValue(RotatedPillarBlock.AXIS);
      int differentAxisNeighbors = 0;

      for (int[] offset : BASALT_NEIGHBOR_OFFSETS) {
         cursor.set(
            x + offset[0],
            y + offset[1],
            z + offset[2]
         );
         BlockState neighborState = level.getBlockState(cursor);
         if (neighborState.is(Blocks.BASALT)) {
            if (neighborState.getValue(RotatedPillarBlock.AXIS) == axis) {
               return false;
            }

            differentAxisNeighbors++;
         }
      }

      return differentAxisNeighbors >= 2;
   }

   private void recordOddBasaltCluster(BlockPos position, String dimension, String sessionLabel) {
      if (!dimension.equals(this.state.oddBasaltDimension)) {
         this.state.pendingOddBasaltNodes.clear();
         this.state.confirmedOddBasaltNodes.clear();
         this.state.oddBasaltDimension = dimension;
      }

      for (BlockPos confirmedNode : this.state.confirmedOddBasaltNodes) {
         if (areCaveNodesNearby(confirmedNode, position)) {
            this.state.confirmedOddBasaltNodes.add(position);
            trimRecentNodeList(this.state.confirmedOddBasaltNodes);
            this.recordBaseTarget(this.state.oddBasaltTarget, position, dimension, sessionLabel);
            return;
         }
      }

      List<BlockPos> clusterNodes = new ArrayList<>();

      for (BlockPos pendingNode : this.state.pendingOddBasaltNodes) {
         if (areCaveNodesNearby(pendingNode, position)) {
            clusterNodes.add(pendingNode);
         }
      }

      if (clusterNodes.size() + 1 < 3) {
         this.state.pendingOddBasaltNodes.add(position);
         trimRecentNodeList(this.state.pendingOddBasaltNodes);
      } else {
         clusterNodes.add(position);
         this.state.pendingOddBasaltNodes.removeAll(clusterNodes);
         this.state.confirmedOddBasaltNodes.addAll(clusterNodes);
         trimRecentNodeList(this.state.confirmedOddBasaltNodes);

         for (BlockPos clusterNode : clusterNodes) {
            this.recordBaseTarget(this.state.oddBasaltTarget, clusterNode, dimension, sessionLabel);
         }

         this.logTrace("базальтиков рядом набралось " + clusterNodes.size() + " — записываю в базы");
      }
   }

   private void tickCaveEntry() {
      LocalPlayer player = mc.player;
      long now = System.currentTimeMillis();
      if (this.state.caveEntrance == null) {
         this.beginCaveExit(CAVE_ENTRANCE_LOST_REASON);
      } else if (player.getY() <= this.state.caveEntrance.getY() + CAVE_ENTRY_HEIGHT_TOLERANCE && this.isAtShaftColumn()) {
         this.state.phase = BaseFinder.Phase.CAVE_SWEEP;
         this.state.caveApproachStartedAt = now;
         this.state.diggingBlock = null;
         this.stopDigging();
         BlockPos currentNode = snapCaveNodeToGrid(player.blockPosition());
         this.state.visitedCaveNodes.add(currentNode.asLong());
         this.enqueueCaveNeighbors(currentNode);
         this.state.currentCaveNode = null;
         this.logDebug(CAVE_SWEEP_BEGIN_LOG_CATEGORY, CAVE_SWEEP_BEGIN_MESSAGE);
      } else if (now - this.state.caveApproachStartedAt > CAVE_ENTRY_TIMEOUT_MILLIS) {
         this.beginCaveExit(CAVE_ENTRY_TIMEOUT_REASON);
      } else {
         String failureReason = this.moveThroughShaftOrFailure(this.state.caveEntrance.getY());
         if (failureReason != null) {
            this.beginCaveExit(failureReason);
         }
      }
   }

   private void setSessionTemporaryViewDistance() {
      try {
         BotSessionManager.getInstance().setCurrentBotTemporaryViewDistance(8);
      } catch (Throwable ignoredMaintenanceFailure) {
      }
   }

   private enum Phase {
      GO_CORNER,
      PATROL,
      CENTER,
      CAVE_ENTER,
      CAVE_SWEEP,
      CAVE_EXIT,
      DONE;
   }

   private static final class State {
      BaseFinder.Phase phase = BaseFinder.Phase.GO_CORNER;
      int cornerIndex;
      int legsDone;
      int ringRadius;
      int lapsDone;
      boolean routeInitialized;
      boolean resumePending;
      double routeTargetX;
      double routeTargetZ;
      int segmentTargetX;
      int segmentTargetZ;
      double segmentStartX;
      double segmentStartZ;
      boolean finalSegment;
      double currentSegmentLength;
      BlockPos currentGoal;
      boolean forceGoalRefresh;
      final Set<Long> scannedChunks = new HashSet<>();
      final Set<Long> queuedChunks = new HashSet<>();
      double lastScanPositionX;
      double lastScanPositionY;
      double lastScanPositionZ;
      boolean hasScanPosition;
      String targetFingerprint = null;
      final Set<UUID> seenEntityIds = new HashSet<>();
      final Stopwatch chunkScanTimer = new Stopwatch();
      final ArrayDeque<int[]> sectionScanQueue = new ArrayDeque<>();
      int unloadedChunks;
      long sectionsScanned;
      double sectionsPerSecond;
      long scanRateSampleAt;
      long sectionsAtRateSample;
      final Stopwatch scanBacklogLogTimer = new Stopwatch();
      final Map<Block, sg.BaseFinderTarget> blockTargets = new HashMap<>();
      final Map<Block, sg.BaseFinderTarget> blockEntityTargets = new HashMap<>();
      sg.BaseFinderTarget oddBasaltTarget;
      final List<BlockPos> pendingOddBasaltNodes = new ArrayList<>();
      final List<BlockPos> confirmedOddBasaltNodes = new ArrayList<>();
      String oddBasaltDimension = "";
      double lastVisitedX;
      double lastVisitedZ;
      boolean hasVisitedPosition;
      boolean playerFlightOwned;
      boolean lastSyncedFlying;
      long flightAbilitiesSyncedAt;
      boolean missingFlightNoticeShown;
      BlockPos caveEntrance;
      BlockPos currentCaveNode;
      long caveApproachStartedAt;
      long nextCaveSearchAt;
      long caveNodeSelectedAt;
      int shaftColumnX;
      int shaftColumnZ;
      int shaftEntryY;
      int exitAttempts;
      boolean shaftDiggingStarted;
      long caveExitStartedAt;
      BlockPos diggingBlock;
      long diggingBlockStartedAt;
      BaseFinder.Phase resumePhase = BaseFinder.Phase.PATROL;
      final Set<Long> visitedCaveNodes = new HashSet<>();
      final Set<Long> queuedCaveNodes = new HashSet<>();
      final ArrayDeque<BlockPos> caveNodeQueue = new ArrayDeque<>();
      final Stopwatch caveSearchTimer = new Stopwatch();
      int groundContactHeightBoost;
      long lastGroundContactAt;
      double stuckSampleX;
      double stuckSampleY;
      double stuckSampleZ;
      long lastMovementAt;
      long digDetourUntil;
      long riseOrRetryUntil;
      int consecutiveStuckCount;
      long goalHeightChangedAt;
      int goalHeightChanges;
      long goalHeightChangeWindowAt;
      int validTerrainSamples;
      int totalTerrainSamples;
      int goalClearanceRaises;
      double loggedX;
      double loggedY;
      double loggedZ;
      long lastTickLogAt;
      long lastMaintenanceAt;
      long runStartedAt;
      boolean completionAnnounced;
      boolean sessionReady;
      long nextSessionReadyCheckAt;
   }

   public record Stats(boolean running, long done, int queued, int chunks, int missed, double perSec, int bases) {
      public int etaSec() {
         if (this.queued <= 0) {
            return 0;
         } else {
            return this.perSec <= 0.01 ? -1 : (int)Math.ceil(this.queued / this.perSec);
         }
      }

      public float progress() {
         long totalSections = this.done + this.queued;
         return totalSections <= 0L ? 1.0F : (float)this.done / (float)totalSections;
      }
   }
}
