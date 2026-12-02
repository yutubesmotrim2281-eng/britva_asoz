package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.event.events.TickEvent;
import baritone.api.event.listener.AbstractGameEventListener;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.pathing.movement.IMovement;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.HumanGlance;
import baritone.api.utils.HumanMotion;
import baritone.api.utils.IInputOverrideHandler;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.Voxels;
import baritone.api.utils.input.Input;
import baritone.api.utils.interfaces.IGoalRenderPos;
import baritone.behavior.PathingBehavior;
import baritone.pathing.movement.MovementHelper;
import baritone.process.CustomGoalProcess;
import baritone.utils.InputOverrideHandler;
import britva.client.api.MinecraftAccess;
import britva.client.util.rotation.CameraRotationHandler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import sg.PlanningVector3;
import sg.PathFailureClassifier;
import sg.AdaptiveLootPlanner;
import sg.LootPlanningParameters;
import sg.LootOpponentState;
import sg.LootCandidate;
import sg.GoalRepathThrottle;
import sg.LootPlayerState;
import sg.MovementTraceRecorder;
import sg.MovementStallPredicates;
import sg.LootPlan;

final class VBSuckerPathingController {
   private static final int ко = 14;
   private static final double ЬЙ = 0.04;
   private static final double Ьн = 4.0;
   private static final double Ьк = 9.0;
   private static final int ке = 20;
   private final VBSucker module;
   private sg.AdaptiveLootPlanner lootingBrain;
   private final Consumer<String> brainTraceSink;
   private double rememberedContestPenaltyScale = 1.0;
   private String brainAccountName = "";
   private IBaritone baritone;
   private final Map<Integer, Vec3> previousOpponentPositions = new HashMap<>();
   private final Map<Integer, Double> previousCandidateDistances = new HashMap<>();
   private final Map<Integer, Long> attackerTicks = new HashMap<>();
   private final Map<Integer, Double> opponentCruiseSpeeds = new HashMap<>();
   private int jumpGrabTargetId = -1;
   private int jumpGrabTicks;
   private boolean jumpGrabJumpForced;
   private double lastGroundY;
   private int diveTargetId = -1;
   private int diveTicks;
   private boolean diveInputsForced;
   private int idleGotoTicks;
   private int idleGotoTargetId = -1;
   private static final int кЦ = 40;
   private volatile int lastAttackerEntityId = -1;
   private volatile long damageEventSequence;
   private long handledDamageSequence;
   private BlockPos activeGoal;
   private int activeTargetId;
   private sg.LootPlan currentPlan;
   private List<sg.LootCandidate> lootCandidates;
   private IBaritone tickListenerBaritone;
   private final sg.GoalRepathThrottle goalRepathThrottle;
   private BlockPos lastRequestedGoal;
   private int lastRequestedTargetId;
   private boolean lastRequestedGoalWasEvade;
   private boolean lastRequestedGoalWasCarrot;
   private boolean requestingCarrotGoal;
   private long lastHandledPathFailureMillis;
   private long carrotDisabledUntilTick;
   private int rootedBlockedJumps;
   private long rootedHopDisabledUntilTick;
   private boolean rootedHopActive;
   private long rootedJumpStartedTick;
   private double rootedProgressDistance;
   private long rootedProgressTick;
   private long lastRetargetTick;
   private int lastFreshGoalTargetId;
   private long tickCount;
   private int noPathTicks;
   private static final int к7 = 20;
   private static final int кщ = 8;
   private boolean panicDriveWanted;
   private boolean panicDriveActive;
   private boolean bridgeDriveActive;
   private BlockPos waterExitGoal;
   private int trappedTicks;
   private int trappedEscapeCount;
   private long trappedEscapeUntilTick;
   private BlockPos directGoal;
   private sg.PlanningVector3 directPoint;
   private boolean directCoastArrival;
   private boolean stationHoldInputsForced;
   private int directSlowTicks;
   private int directCollisionTicks;
   private int directEligibleTicks;
   private int directIneligibleTicks;
   private int directFaceStallTicks;
   private long directDisabledUntilTick;
   private boolean directPathCancelPending;
   private int forwardStallTicks;
   private long sidestepUntilTick;
   private Input sidestepInput;
   private long lastWaterTrapTraceTick;
   private int pathStuckTicks;
   private long lastPathStuckTick;
   private int repeatedPathStuckCount;
   private int pickedItemCount;
   private boolean baritoneControlActive;
   private boolean cameraOwnerActive;
   private long lastCameraPlanMillis;
   private final VBSuckerBaritoneSettingsScope baritoneSettingsScope;
   private boolean throwFrozen;
   private boolean rootedMovement;
   private BlockPos carrotGoal;
   private int orphanForwardTicks;
   private double lastGroundFriction;
   private int cornerCollisionTicks;
   private String directRejectionReason;
   private final Voxels voxels;
   private final MoveGeom.CellTest cellTest;
   private boolean directCoastInputsForced;
   private long waterExitStartedTick;
   private boolean wasInWater;
   private boolean waitWaterJumpForced;
   private static final double Ьш = 2.0;
   private HumanGlance humanGlance;
   private String glanceAccountName;
   private List<sg.LootOpponentState> opponentStates;
   private boolean coastPickupWait;
   private int coastPickupTargetId;
   private int coastPickupTicks;
   private static final int кМ = 4;
   private long lastIdleGotoTick;
   private final ConcurrentLinkedQueue<int[]> pickupEvents;
   private boolean receivedPickupPackets;
   private final Set<Integer> countedPickedEntityIds;
   private long lastWaterSlownessTick;
   private long lastKnownAttackerTick;
   private double waterSpeedMultiplier;
   private int waterSlownessMemoryTicks;
   private static final long longValue16 = 2400L;
   private static final long longValue2 = 600L;
   private boolean preferDryEvade;
   private BlockPos lastDryEvadeGoal;
   private static final double ЬI = 40.0;
   private static final int INITIAL_ACTIVE_TARGET_ID = Integer.MIN_VALUE;
   private static final int INITIAL_REQUESTED_TARGET_ID = Integer.MIN_VALUE;
   private static final long INITIAL_ROOTED_JUMP_TICK = -1L;
   private static final long INITIAL_RETARGET_TICK = -1000L;
   private static final int INITIAL_FRESH_TARGET_ID = Integer.MIN_VALUE;
   private static final long INITIAL_ESCAPE_UNTIL_TICK = -1L;
   private static final long INITIAL_DIRECT_DISABLED_TICK = -1L;
   private static final long INITIAL_SIDESTEP_UNTIL_TICK = -1L;
   private static final long INITIAL_WATER_TRAP_TRACE_TICK = -1000L;
   private static final long INITIAL_PATH_STUCK_TICK = -1000L;
   private static final double DEFAULT_GROUND_FRICTION = 0.6;
   private static final long INITIAL_WATER_EXIT_TICK = -1L;
   private static final long INITIAL_IDLE_GOTO_TICK = -1L;
   private static final long INITIAL_WATER_SLOWNESS_TICK = -4611686018427387904L;
   private static final long INITIAL_ATTACKER_TICK = -4611686018427387904L;
   private static final double DEFAULT_WATER_SPEED_MULTIPLIER = 0.4;
   private static final String ROOTED_TRACE = "rooted";
   private static final String UNROOTED_TRACE = "unrooted";
   private static final String ROOTED_PATH_STOP_REASON = "rooted";
   private static final String ROOTED_DIRECT_STOP_REASON = "rooted";
   private static final String TARGET_OFFSET_TRACE_FORMAT = " ip=%.1f/%+.1f";
   private static final String DIRECT_TRACE_SUFFIX = " dir";
   private static final String PLAN_DISTANCE_TRACE_FORMAT = "%.1f";
   private static final double MISSING_PLAN_DISTANCE = -1.0;
   private static final String FAILURE_TARGET_OFFSET_TRACE_FORMAT = " ip=%.1f/%+.1f";
   private static final String FAILURE_DIRECT_TRACE_SUFFIX = " dir";
   private static final String FAILURE_PLAN_DISTANCE_TRACE_FORMAT = "%.1f";
   private static final double FAILURE_MISSING_PLAN_DISTANCE = -1.0;
   private static final float EVADE_REACTION_EXTRA_DISTANCE = 6.0F;
   private static final String THROW_DIRECT_STOP_REASON = "throw";
   private static final String THROW_FREEZE_TRACE = "freeze throw";
   private static final String THROW_UNFREEZE_TRACE = "unfreeze";
   private static final String THROW_PATH_STOP_REASON = "throw";
   private static final String DIRECT_MODE_TEXT = "direct";
   private static final String BRIDGE_MODE_TEXT = "bridge";
   private static final String PANIC_MODE_TEXT = "panic";
   private static final String SIDESTEP_MODE_TEXT = "side";
   private static final String ESCAPE_MODE_TEXT = "escape";
   private static final String JUMP_GRAB_MODE_TEXT = "jumpgrab";
   private static final String PATH_CALCULATING_TEXT = "calc";
   private static final String NO_PLAN_MODE_TEXT = "none";
   private static final String WAIT_MODE_TEXT = "wait";
   private static final String IDLE_MODE_TEXT = "idle";
   private static final String NO_PATH_MODE_TEXT = "none";
   private static final long NO_WATER_EXIT_TICK = -1L;
   private static final double WATER_EXIT_CENTER_X = 0.5;
   private static final double WATER_EXIT_CENTER_Z = 0.5;
   private static final String WATER_EXIT_PLAN_REASON = "water exit";
   private static final long WATER_TRAP_TRACE_INTERVAL = 100L;
   private static final String TRAPPED_WATER_TRACE = "trapped in water";
   private static final double ESCAPE_ANGLE_PI = Math.PI;
   private static final double ESCAPE_ANGLE_DIVISOR = 2.0;
   private static final long TRAPPED_ESCAPE_DURATION = 100L;
   private static final double TRAPPED_ESCAPE_RADIUS_X = 10.0;
   private static final double TRAPPED_ESCAPE_RADIUS_Z = 10.0;
   private static final String TRAPPED_PATH_STOP_REASON = "trapped";
   private static final double TRAPPED_GOAL_CENTER_X = 0.5;
   private static final double TRAPPED_GOAL_CENTER_Z = 0.5;
   private static final String TRAPPED_EVADE_PLAN_REASON = "trapped";
   private static final String STANDBY_NO_GOAL_TRACE = "standby no-goal";
   private static final double STANDBY_GOAL_CENTER_X = 0.5;
   private static final double STANDBY_GOAL_CENTER_Z = 0.5;
   private static final double STANDBY_ARRIVAL_RADIUS = 1.5;
   private static final String STANDBY_ARRIVAL_TRACE = "standby here";
   private static final String DIRECT_NEAR_REJECTION = "near";
   private static final String DIRECT_ENABLED_TRACE = "direct on";
   private static final double NEAR_CARROT_REPATH_DISTANCE_SQUARED = 25.0;
   private static final String FIDGET_PLAN_REASON = "fidget";
   private static final double FIDGET_GOAL_CHANGE_DISTANCE_SQUARED = 0.25;
   private static final double EVADE_GOAL_CHANGE_DISTANCE_SQUARED = 9.0;
   private static final double TARGET_GOAL_CHANGE_DISTANCE_SQUARED = 4.0;
   private static final long SAME_TARGET_RETARGET_INTERVAL = 20L;
   private static final String WAIT_DIRECT_STOP_REASON = "wait";
   private static final String WAIT_PATH_STOP_REASON = "wait";
   private static final String IDLE_DIRECT_STOP_REASON = "idle";
   private static final String IDLE_PATH_STOP_REASON = "idle";
   private static final double DRY_EVADE_SEARCH_DISTANCE_FACTOR = 0.6;
   private static final double EVADE_GOAL_SEARCH_RADIUS = 6.0;
   private static final String LANDING_REASON_TOKEN = "landing";
   private static final String FIDGET_REASON_TOKEN = "fidget";
   private static final String WAIT_REASON_TOKEN = "wait";
   private static final double PICKUP_GOAL_SEARCH_RADIUS = 1.5;
   private static final String FIDGET_GOAL_REASON = "fidget";
   private static final double PICKUP_GOAL_Y_EPSILON = 0.01;
   private static final String APPROACH_GOAL_REASON = "approach";
   private static final double APPROACH_GOAL_Y_EPSILON = 0.01;
   private static final double TARGET_GOAL_CENTER_X = 0.5;
   private static final double TARGET_GOAL_MAX_X_OFFSET = 1.6;
   private static final double TARGET_GOAL_CENTER_Z = 0.5;
   private static final double TARGET_GOAL_MAX_Z_OFFSET = 1.6;
   private static final double DEFAULT_GOAL_Y_EPSILON = 0.01;
   private static final String FAILED_GOAL_FIDGET_REASON = "fidget";
   private static final String FAILED_OTHER_GOAL_TRACE = "calc-failed other";
   private static final long CARROT_FAILURE_COOLDOWN_TICKS = 100L;
   private static final String FAILED_CARROT_GOAL_TRACE = "calc-failed carrot";
   private static final String FAILED_PATH_START_TRACE = "calc-failed start";
   private static final String FAILED_EVADE_GOAL_TRACE = "calc-failed evade";
   private static final double STATION_HOLD_MIN_FRICTION = 0.7;
   private static final double STATION_HOLD_ARRIVAL_RADIUS = 0.6;
   private static final String STATION_HOLD_TRACE = "station hold";
   private static final double ROOTED_PROGRESS_MIN_DISTANCE = 0.5;
   private static final long ROOTED_PROGRESS_TIMEOUT = 40L;
   private static final long ROOTED_PROGRESS_COOLDOWN = 60L;
   private static final String ROOTED_NO_PROGRESS_TRACE = "rooted hop: no progress";
   private static final float ROOTED_HOP_MAX_YAW_ERROR = 60.0F;
   private static final long ROOTED_AIRBORNE_JUMP_TICK = -1L;
   private static final long ROOTED_JUMP_BLOCK_TIMEOUT = 3L;
   private static final long ROOTED_BLOCKED_JUMP_RESET_TICK = -1L;
   private static final long ROOTED_BLOCKED_JUMP_COOLDOWN = 60L;
   private static final String ROOTED_BLOCKED_JUMP_TRACE = "rooted hop: jump blocked";
   private static final String ROOTED_HOP_TRACE = "rooted hop";
   private static final long ROOTED_CANCELLED_JUMP_TICK = -1L;
   private static final String ORPHAN_FORWARD_RELEASE_TRACE = "orphan W released";
   private static final double COLLISION_FEET_Y_EPSILON = 0.01;
   private static final double FIDGET_SEARCH_Y_EPSILON = 0.01;
   private static final double FIDGET_SEARCH_MAX_DISTANCE = 9.0;
   private static final double FIDGET_CELL_CENTER_X = 0.5;
   private static final double FIDGET_CELL_CENTER_Z = 0.5;
   private static final String ITEM_APPROACH_REASON_TOKEN = "to item";
   private static final String GRAB_REASON_TOKEN = "grab";
   private static final String DETOUR_REASON_TOKEN = "detour";
   private static final String APPROACH_REASON_TOKEN = "approach";
   private static final String DIRECT_DISABLED_REASON = "off";
   private static final String DIRECT_WRONG_KIND_REASON = "kind";
   private static final double JUMP_GRAB_DIRECT_MIN_DISTANCE = 0.15;
   private static final double ITEM_DIRECT_ARRIVAL_RADIUS = 0.6;
   private static final double GOAL_DIRECT_ARRIVAL_RADIUS = 1.2;
   private static final String DIRECT_ARRIVED_REASON = "near";
   private static final double DIRECT_MAX_DISTANCE = 14.0;
   private static final String DIRECT_TOO_FAR_REASON = "far";
   private static final String DIRECT_BLOCKED_CORRIDOR_REASON = "corridor";
   private static final String CARROT_SKIP_FIDGET_REASON = "fidget";
   private static final double CARROT_GOAL_CENTER_X = 0.5;
   private static final double CARROT_GOAL_CENTER_Z = 0.5;
   private static final double CARROT_MIN_GOAL_DISTANCE = 10.0;
   private static final double CARROT_INTERMEDIATE_DISTANCE = 8.0;
   private static final double CARROT_SEARCH_RADIUS = 2.0;
   private static final double CARROT_ESTIMATED_TRAVEL_DISTANCE = 8.0;
   private static final double CARROT_MIN_PLAYER_SPEED = 0.1;
   private static final double CARROT_TRAVEL_TICK_FACTOR = 1.4;
   private static final double CARROT_EXTRA_TRAVEL_TICKS = 4.0;
   private static final double DIRECT_CELL_CENTER_X = 0.5;
   private static final double DIRECT_CELL_CENTER_Z = 0.5;
   private static final double HOP_CORRIDOR_Y_EPSILON = 0.01;
   private static final double HOP_CORRIDOR_FIRST_DISTANCE = 0.9;
   private static final double HOP_CORRIDOR_SECOND_DISTANCE = 1.8;
   private static final double HOP_CORRIDOR_THIRD_DISTANCE = 2.7;
   private static final long WATER_EXIT_VALID_TICKS = 300L;
   private static final double WAIT_WATER_JUMP_MIN_DEPTH = 2.0;
   private static final double GLANCE_MAX_FRICTION = 0.7;
   private static final double GLANCE_ITEM_MIN_DISTANCE = 3.0;
   private static final double GLANCE_ITEM_MAX_DISTANCE = 16.0;
   private static final double GLANCE_AIRBORNE_ITEM_WEIGHT = 2.0;
   private static final double GLANCE_ITEM_Y_OFFSET = 0.2;
   private static final double GLANCE_OPPONENT_MIN_DISTANCE = 3.0;
   private static final double GLANCE_OPPONENT_MAX_DISTANCE = 10.0;
   private static final double GLANCE_OPPONENT_WEIGHT = 1.5;
   private static final double GLANCE_OPPONENT_Y_OFFSET = 1.5;
   private static final String CLOSED_DIRECT_REASON_PREFIX = "closed";
   private static final String CLOSED_DIRECT_NEAR_REASON = "closed:near";
   private static final double DIRECT_GOAL_CENTER_X = 0.5;
   private static final double DIRECT_GOAL_CENTER_Z = 0.5;
   private static final float DEFAULT_DIRECT_STEER_DEGREES = 25.0F;
   private static final double GLANCE_GAZE_DISTANCE_X = 8.0;
   private static final double GLANCE_GAZE_EYE_Y = 1.62;
   private static final double GLANCE_GAZE_DISTANCE_Z = 8.0;
   private static final String DIRECT_EDGE_TRACE = "direct edge";
   private static final long DIRECT_EDGE_COOLDOWN = 40L;
   private static final String DIRECT_EDGE_STOP_REASON = "edge";
   private static final double DIRECT_COAST_MIN_FRICTION = 0.7;
   private static final double DIRECT_COAST_DISTANCE_MARGIN = 0.5;
   private static final double DIRECT_COAST_ARRIVAL_RADIUS = 0.5;
   private static final double DIRECT_MOVING_SPEED_SQUARED = 0.0144;
   private static final double DIRECT_FORWARD_PROBE_DISTANCE = 1.1;
   private static final double DIRECT_FACE_STALL_DISTANCE = 1.2;
   private static final double DIRECT_SLIPPERY_FRICTION = 0.7;
   private static final double DIRECT_SLIPPERY_HOP_MIN_DISTANCE = 3.5;
   private static final double DIRECT_NORMAL_HOP_MIN_DISTANCE = 6.0;
   private static final float DIRECT_HOP_MAX_YAW_ERROR = 12.0F;
   private static final double DIRECT_SLIPPERY_HOP_MIN_SPEED_SQUARED = 0.0025;
   private static final double DIRECT_NORMAL_HOP_MIN_SPEED_SQUARED = 0.04;
   private static final double DIRECT_STALL_MAX_SPEED_SQUARED = 0.0016;
   private static final long DIRECT_STUCK_COOLDOWN = 60L;
   private static final String DIRECT_STUCK_TRACE = "direct stuck";
   private static final String DIRECT_STUCK_STOP_REASON = "stuck";
   private static final long SIDESTEP_DURATION = 8L;
   private static final double SIDESTEP_LEFT_PROBABILITY = 0.5;
   private static final String SIDESTEP_TRACE = "sidestep";
   private static final double CORNER_MAX_SPEED_SQUARED = 0.0025;
   private static final double CORNER_LEFT_FORWARD_X = 0.55;
   private static final double CORNER_LEFT_SIDE_X = 0.3;
   private static final double CORNER_LEFT_FORWARD_Z = 0.55;
   private static final double CORNER_LEFT_SIDE_Z = 0.3;
   private static final double CORNER_RIGHT_FORWARD_X = 0.55;
   private static final double CORNER_RIGHT_SIDE_X = 0.3;
   private static final double CORNER_RIGHT_FORWARD_Z = 0.55;
   private static final double CORNER_RIGHT_SIDE_Z = 0.3;
   private static final long CORNER_SIDESTEP_DURATION = 6L;
   private static final String CORNER_RIGHT_TEXT = "right";
   private static final String CORNER_LEFT_TEXT = "left";
   private static final double BRIDGE_GOAL_CENTER_X = 0.5;
   private static final double BRIDGE_GOAL_CENTER_Z = 0.5;
   private static final double BRIDGE_MIN_DISTANCE_SQUARED = 4.0;
   private static final double BRIDGE_GAZE_CENTER_X = 0.5;
   private static final double BRIDGE_GAZE_Y_OFFSET = 1.5;
   private static final double BRIDGE_GAZE_CENTER_Z = 0.5;
   private static final float BRIDGE_MAX_YAW_ERROR = 60.0F;
   private static final String BRIDGE_DRIVE_TRACE = "bridge";
   private static final double JUMP_GRAB_MIN_HEIGHT = 2.2;
   private static final double JUMP_GRAB_REACH_MARGIN = 0.03;
   private static final double JUMP_GRAB_GOAL_MIN_HEIGHT = 2.2;
   private static final double JUMP_GRAB_GOAL_MAX_HEIGHT = 3.6;
   private static final String DIVE_PATH_STOP_REASON = "dive";
   private static final double DIVE_GAZE_Y_OFFSET = 0.125;
   private static final String DIVE_STOP_TRACE = "dive off";
   private static final String PANIC_DRIVE_TRACE = "panic run";
   private static final double NO_PATH_GOAL_CENTER_X = 0.5;
   private static final double NO_PATH_GOAL_CENTER_Z = 0.5;
   private static final double NO_PATH_MIN_GOAL_DISTANCE = 2.0;
   private static final String NO_PATH_INVALID_START_TRACE = "no-path start";
   private static final String NO_PATH_EVADE_TRACE = "no-path evade";
   private static final String NO_PATH_SKIP_FIDGET_REASON = "fidget";
   private static final double PATH_STUCK_GOAL_CENTER_X = 0.5;
   private static final double PATH_STUCK_GOAL_CENTER_Z = 0.5;
   private static final double PATH_STUCK_MAX_SPEED = 0.04;
   private static final double PATH_STUCK_MIN_GOAL_DISTANCE = 1.5;
   private static final long REPEATED_STUCK_RESET_INTERVAL = 100L;
   private static final long STUCK_EDGE_FAILURE_MILLIS = 30000L;
   private static final String COAST_PICKUP_PLAN_REASON = "picking";
   private static final double COAST_PICKUP_MIN_SPEED_SQUARED = 0.01;
   private static final double IDLE_GOTO_MAX_SPEED_SQUARED = 1.0E-4;
   private static final double WAIT_TARGET_GAZE_Y_OFFSET = 0.1;
   private static final double WAIT_TARGET_GAZE_MIN_DISTANCE = 2.5;
   private static final float WAIT_TARGET_MIN_PITCH = -35.0F;
   private static final float WAIT_TARGET_MAX_PITCH = 35.0F;
   private static final double OPPONENT_MAX_DISTANCE_SQUARED = 900.0;
   private static final double OPPONENT_MIN_CRUISE_SPEED = 0.12;
   private static final double OPPONENT_SPEED_PREVIOUS_WEIGHT = 0.9;
   private static final double OPPONENT_SPEED_CURRENT_WEIGHT = 0.1;
   private static final long OPPONENT_ATTACKER_MEMORY_TICKS = 200L;
   private static final double FALLBACK_PICKUP_MAX_DISTANCE = 1.6;
   private static final double WATER_SLOWNESS_PER_LEVEL = 0.15;
   private static final long WATER_SLOWNESS_MEMORY_TICKS = 2400L;
   private static final long ATTACKER_DRY_EVADE_MEMORY_TICKS = 600L;
   private static final double DRY_EVADE_WATER_COST = 40.0;
   private static final int RESET_ACTIVE_TARGET_ID = Integer.MIN_VALUE;
   private static final float DEFAULT_EFFECTIVE_HEALTH = 20.0F;
   private static final float FALL_HEIGHT_SIX_HEALTH = 14.0F;
   private static final float FALL_HEIGHT_FIVE_HEALTH = 9.0F;
   private static final float FALL_HEIGHT_FOUR_HEALTH = 5.0F;
   private static final long CAMERA_PLAN_GRACE_MILLIS = 250L;
   private static final String BARITONE_RELEASE_TRACE = "release";
   private static final String NO_PLAN_STATUS_TEXT = "Афк";
   private static final String TARGET_GOTO_STATUS_TEXT = "Иду";
   private static final String STANDBY_GOTO_STATUS_TEXT = "Дежурю";
   private static final String FLEE_ZONE_PLAN_REASON = "flee zone";
   private static final String FLEE_ZONE_STATUS_TEXT = "Бегу";
   private static final String EVADE_STATUS_TEXT = "Ухожу";
   private static final String IDLE_STATUS_TEXT = "Стою";

   private void applyPlan(sg.LootPlan plan, List<sg.LootCandidate> candidates) {
      boolean pathingOrCalculating = this.isPathingOrCalculating();
      this.carrotGoal = null;
      this.coastPickupWait = plan.kind() == sg.LootPlan.Kind.WAIT && this.shouldCoastThroughPickupWait(plan);
      this.updatePanicDriveWanted(plan);
      if (MinecraftAccess.mc.player.isInWater()) {
         this.wasInWater = true;
      } else if (MinecraftAccess.mc.player.onGround()) {
         this.wasInWater = false;
      }

      boolean needsWaterExit = MinecraftAccess.mc.player.isInWater()
            && (!MinecraftAccess.mc.player.onGround() || MinecraftAccess.mc.player.isUnderWater())
         || this.wasInWater && !MinecraftAccess.mc.player.isInWater() && !MinecraftAccess.mc.player.onGround();
      if (!needsWaterExit) {
         this.waterExitGoal = null;
         this.waterExitStartedTick = NO_WATER_EXIT_TICK;
      } else if (this.waterExitStartedTick < 0L) {
         this.waterExitStartedTick = this.tickCount;
      }

      if (needsWaterExit
         && plan.targetId() < 0
         && plan.kind() != sg.LootPlan.Kind.EVADE
         && !this.isRecentDryWaterExitGoal(plan)) {
         sg.PlanningVector3 waterExitAnchor = plan.kind() == sg.LootPlan.Kind.GOTO && plan.point() != null
            ? plan.point()
            : this.module.getTargetPlanner().patrolAnchorVector();
         BlockPos exitGoal = this.module.getTargetPlanner().mainlandEscapeGoal(waterExitAnchor, this.waterExitGoal);
         if (exitGoal != null) {
            if (!exitGoal.equals(this.waterExitGoal)) {
               sg.MovementTraceRecorder.appendMark(
                  "water exit " + exitGoal.getX() + " " + exitGoal.getY() + " " + exitGoal.getZ()
               );
            }

            this.waterExitGoal = exitGoal;
            if (!pathingOrCalculating || !exitGoal.equals(this.activeGoal)) {
               this.startGoalPath(
                  exitGoal,
                  new sg.LootPlan(
                     sg.LootPlan.Kind.GOTO,
                     new sg.PlanningVector3(
                        exitGoal.getX() + WATER_EXIT_CENTER_X, exitGoal.getY(), exitGoal.getZ() + WATER_EXIT_CENTER_Z
                     ),
                     -1,
                     0,
                     WATER_EXIT_PLAN_REASON
                  )
               );
            }

            return;
         }

         if (this.tickCount - this.lastWaterTrapTraceTick > WATER_TRAP_TRACE_INTERVAL) {
            this.lastWaterTrapTraceTick = this.tickCount;
            sg.MovementTraceRecorder.appendMark(TRAPPED_WATER_TRACE);
         }
      }

      int reachableCellCount = this.module.getTargetPlanner().reachableCellCount();
      this.trappedTicks = reachableCellCount > 0
            && reachableCellCount < 40
            && MinecraftAccess.mc.player.onGround()
            && plan.targetId() < 0
         ? this.trappedTicks + 1
         : 0;
      if (this.trappedTicks > 40 && this.tickCount >= this.trappedEscapeUntilTick) {
         sg.PlanningVector3 playerPoint = toPlanningVector(MinecraftAccess.mc.player.position());
         sg.PlanningVector3 standbyAnchor = this.module.getTargetPlanner().patrolAnchorVector();
         double escapeAngle;
         if (standbyAnchor != null && this.trappedEscapeCount % 4 == 0) {
            escapeAngle = Math.atan2(
               standbyAnchor.z() - playerPoint.z(), standbyAnchor.x() - playerPoint.x()
            );
         } else {
            escapeAngle = this.trappedEscapeCount * ESCAPE_ANGLE_PI / ESCAPE_ANGLE_DIVISOR;
         }

         this.trappedEscapeCount++;
         this.trappedEscapeUntilTick = this.tickCount + TRAPPED_ESCAPE_DURATION;
         BlockPos escapeGoal = this.module
            .getTargetPlanner()
            .terrainTop(
               playerPoint.x() + Math.cos(escapeAngle) * TRAPPED_ESCAPE_RADIUS_X,
               playerPoint.z() + Math.sin(escapeAngle) * TRAPPED_ESCAPE_RADIUS_Z
            );
         if (escapeGoal != null) {
            this.cancelPath(TRAPPED_PATH_STOP_REASON);
            sg.MovementTraceRecorder.appendMark("trapped escape " + this.trappedEscapeCount);
            this.startGoalPath(
               escapeGoal,
               new sg.LootPlan(
                  sg.LootPlan.Kind.EVADE,
                  new sg.PlanningVector3(
                     escapeGoal.getX() + TRAPPED_GOAL_CENTER_X, escapeGoal.getY(), escapeGoal.getZ() + TRAPPED_GOAL_CENTER_Z
                  ),
                  -1,
                  0,
                  TRAPPED_EVADE_PLAN_REASON
               )
            );
            this.activeTargetId = -1;
            return;
         }
      }

      if (this.tickCount < this.trappedEscapeUntilTick && plan.targetId() < 0) {
         this.handleStuckPath(plan, this.activeGoal == null ? MinecraftAccess.mc.player.blockPosition() : this.activeGoal);
      } else if (this.diveTargetId >= 0
         && this.diveTargetId == plan.targetId()
         && plan.kind() != sg.LootPlan.Kind.IDLE
         && plan.kind() != sg.LootPlan.Kind.EVADE) {
         this.activeGoal = null;
      } else {
         switch (plan.kind()) {
            case WAIT:
               if (this.coastPickupWait) {
                  return;
               }

               this.cancelDirectDrive(WAIT_DIRECT_STOP_REASON);
               if (pathingOrCalculating) {
                  this.cancelPath(WAIT_PATH_STOP_REASON);
               }

               this.activeGoal = null;
               this.pathStuckTicks = 0;
               break;
            case IDLE:
               this.cancelDirectDrive(IDLE_DIRECT_STOP_REASON);
               if (pathingOrCalculating) {
                  this.cancelPath(IDLE_PATH_STOP_REASON);
               }

               this.activeGoal = null;
               this.pathStuckTicks = 0;
               break;
            case GOTO:
            case EVADE:
               this.handlePathCalculationFailure(plan);
               BlockPos goal = this.resolvePlanGoal(plan);
               if (goal == null) {
                  if (plan.kind() == sg.LootPlan.Kind.GOTO && plan.targetId() < 0) {
                     this.lootingBrain.clearNavigationPoints();
                     sg.MovementTraceRecorder.appendMark(STANDBY_NO_GOAL_TRACE);
                  }

                  return;
               }

               if (plan.kind() == sg.LootPlan.Kind.GOTO
                  && plan.targetId() < 0
                  && !pathingOrCalculating
                  && Math.hypot(
                        goal.getX() + STANDBY_GOAL_CENTER_X - MinecraftAccess.mc.player.getX(),
                        goal.getZ() + STANDBY_GOAL_CENTER_Z - MinecraftAccess.mc.player.getZ()
                     )
                     < STANDBY_ARRIVAL_RADIUS
                  && Math.abs(goal.getY() - MinecraftAccess.mc.player.getY()) <= 1.0) {
                  this.lootingBrain.updateStandbyPoint(toPlanningVector(MinecraftAccess.mc.player.position()));
                  sg.MovementTraceRecorder.appendMark(STANDBY_ARRIVAL_TRACE);
                  return;
               }

               boolean directEligible = this.canUseDirectDrive(plan, goal);
               this.directEligibleTicks = directEligible ? this.directEligibleTicks + 1 : 0;
               this.directIneligibleTicks = directEligible ? 0 : this.directIneligibleTicks + 1;
               if (this.directGoal != null ? this.directIneligibleTicks < 5 && !DIRECT_NEAR_REJECTION.equals(this.directRejectionReason) : this.directEligibleTicks >= 2) {
                  if (this.directGoal == null) {
                     sg.MovementTraceRecorder.appendMark(DIRECT_ENABLED_TRACE);
                     this.directSlowTicks = 0;
                     this.directCollisionTicks = 0;
                     this.directPathCancelPending = pathingOrCalculating;
                  }

                  this.directGoal = goal;
                  this.directPoint = this.resolveDirectPoint(plan, goal);
                  this.directCoastArrival = !isItemApproachPlan(plan);
                  this.activeGoal = goal;
                  this.baritoneControlActive = true;
                  if (plan.targetId() != this.activeTargetId) {
                     this.activeTargetId = plan.targetId();
                     this.repeatedPathStuckCount = 0;
                  }

                  return;
               }

               this.cancelDirectDrive("closed:" + this.directRejectionReason);
               BlockPos carrotGoal = this.resolveCarrotGoal(plan, goal);
               this.carrotGoal = carrotGoal != goal ? carrotGoal : null;
               this.requestingCarrotGoal = carrotGoal != goal;
               boolean nearPreviousCarrotGoal = carrotGoal != goal
                  && this.activeGoal != null
                  && this.activeGoal.distSqr(MinecraftAccess.mc.player.blockPosition()) <= NEAR_CARROT_REPATH_DISTANCE_SQUARED;
               goal = carrotGoal;
               boolean evadeOrStandby = plan.kind() == sg.LootPlan.Kind.EVADE || plan.targetId() < 0;
               boolean fidget = FIDGET_PLAN_REASON.equals(plan.why());
               boolean sameTarget = evadeOrStandby
                  ? this.activeTargetId == plan.targetId()
                  : plan.targetId() == this.activeTargetId;
               double goalChangeDistanceSquared = fidget ? FIDGET_GOAL_CHANGE_DISTANCE_SQUARED : (evadeOrStandby ? EVADE_GOAL_CHANGE_DISTANCE_SQUARED : TARGET_GOAL_CHANGE_DISTANCE_SQUARED);
               boolean goalChanged = this.activeGoal == null
                  || !this.activeGoal.equals(goal)
                     && (!sameTarget || this.activeGoal.distSqr(goal) >= goalChangeDistanceSquared);
               if (!pathingOrCalculating) {
                  this.startGoalPath(goal, plan);
               } else if (goalChanged
                  && (!sameTarget || fidget || nearPreviousCarrotGoal || this.tickCount - this.lastRetargetTick >= SAME_TARGET_RETARGET_INTERVAL)
                  )
                {
                  this.retargetGoal(goal, plan);
               }

               this.requestingCarrotGoal = false;
               this.handleStuckPath(plan, goal);
               this.handleMissingPath(plan, goal);
               this.handleIdleGoto(plan);
         }

         if (plan.targetId() != this.activeTargetId) {
            this.activeTargetId = plan.targetId();
            this.repeatedPathStuckCount = 0;
         }
      }
   }

   private boolean hasFeetOrHeadCollision(double x, double y, double z) {
      BlockPos feetCell = BlockPos.containing(x, y + COLLISION_FEET_Y_EPSILON, z);
      BlockPos headCell = feetCell.above();
      return !MinecraftAccess.mc
            .level
            .getBlockState(feetCell)
            .getCollisionShape(MinecraftAccess.mc.level, feetCell)
            .isEmpty()
         || !MinecraftAccess.mc
            .level
            .getBlockState(headCell)
            .getCollisionShape(MinecraftAccess.mc.level, headCell)
            .isEmpty();
   }

   int getPickedItemCount() {
      return this.pickedItemCount;
   }

   Integer getCurrentTargetId() {
      return this.currentPlan != null && this.currentPlan.targetId() >= 0 ? this.currentPlan.targetId() : null;
   }

   private boolean shouldCoastThroughPickupWait(sg.LootPlan plan) {
      if (this.directGoal != null && plan.targetId() >= 0 && COAST_PICKUP_PLAN_REASON.equals(plan.why()) && !MinecraftAccess.mc.player.isInWater()) {
         sg.LootCandidate candidate = this.findLootCandidate(plan.targetId());
         Vec3 velocity = MinecraftAccess.mc.player.getDeltaMovement();
         if (candidate != null && !(velocity.horizontalDistanceSqr() < COAST_PICKUP_MIN_SPEED_SQUARED)) {
            if ((candidate.pos().x() - MinecraftAccess.mc.player.getX()) * velocity.x
                  + (candidate.pos().z() - MinecraftAccess.mc.player.getZ()) * velocity.z
               <= 0.0) {
               return false;
            }

            if (this.coastPickupTargetId != plan.targetId()) {
               this.coastPickupTargetId = plan.targetId();
               this.coastPickupTicks = 0;
            }

            if (this.coastPickupTicks >= 4) {
               return false;
            }

            if (this.coastPickupTicks++ == 0) {
               sg.MovementTraceRecorder.appendMark("coast pickup " + plan.targetId());
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void releaseOrphanForwardInput() {
      try {
         IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
         boolean forwardInputOwned = this.directGoal != null
            || this.bridgeDriveActive
            || this.panicDriveActive
            || this.stationHoldInputsForced
            || this.tickCount < this.sidestepUntilTick
            || this.jumpGrabTargetId >= 0
            || this.diveTargetId >= 0
            || this.isPathing()
            || this.baritone instanceof Baritone bridgingBaritone && bridgingBaritone.getWalkHumanizer().isBridging();
         if (!forwardInputOwned && inputHandler.isInputForcedDown(Input.MOVE_FORWARD)) {
            if (++this.orphanForwardTicks > 2) {
               inputHandler.setInputForceState(Input.MOVE_FORWARD, false);
               inputHandler.setInputForceState(Input.SPRINT, false);
               sg.MovementTraceRecorder.appendMark(ORPHAN_FORWARD_RELEASE_TRACE);
               this.orphanForwardTicks = 0;
            }
         } else {
            this.orphanForwardTicks = 0;
         }
      } catch (Throwable orphanInputReleaseFailure) {
      }
   }

   private IBaritone findPrimaryBaritone() {
      try {
         return BaritoneAPI.getProvider() == null ? null : BaritoneAPI.getProvider().getPrimaryBaritone();
      } catch (Throwable baritoneLookupFailure) {
         return null;
      }
   }

   private void ensureTickListener() {
      if (this.tickListenerBaritone != this.baritone) {
         this.tickListenerBaritone = this.baritone;
         this.baritone.getGameEventHandler().registerEventListener(new AbstractGameEventListener() {
            @Override
            public void onTick(TickEvent event) {
               if (event.getType() == TickEvent.Type.IN) {
                  VBSuckerPathingController.this.onBaritoneTick();
               }
            }
         });
      }
   }

   private void retargetGoal(BlockPos goal, sg.LootPlan plan) {
      this.lastRetargetTick = this.tickCount;
      this.recordGoalRequest(goal, plan);

      try {
         ((CustomGoalProcess)this.baritone.getCustomGoalProcess()).retarget(new GoalNear(goal, getGoalRadius(plan)));
         sg.MovementTraceRecorder.appendMark(
            "goal retarget "
               + goal.getX()
               + " "
               + goal.getY()
               + " "
               + goal.getZ()
               + " "
               + plan.why()
         );
      } catch (Throwable retargetFailure) {
         this.baritone.getCustomGoalProcess().setGoalAndPath(new GoalNear(goal, getGoalRadius(plan)));
      }

      this.activeGoal = goal;
      this.baritoneControlActive = true;
      this.pathStuckTicks = 0;
   }

   private double sampleGroundFriction() {
      return MinecraftAccess.mc.level.getBlockState(MinecraftAccess.mc.player.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction();
   }

   private boolean isPathing() {
      try {
         return this.baritone.getPathingBehavior().isPathing();
      } catch (Throwable pathingQueryFailure) {
         return true;
      }
   }

   private void ensureLootingBrain() {
      String accountName = MinecraftAccess.mc.player.getGameProfile().getName();
      if (this.lootingBrain == null || !this.brainAccountName.equals(accountName)) {
         this.brainAccountName = accountName;
         this.lootingBrain = new sg.AdaptiveLootPlanner(this.createBrainTuning(), HumanMotion.hash64(accountName + "/vbsuck"));
         this.lootingBrain.setReachability(this.module.getTargetPlanner().lootReachability());
         this.lootingBrain.setContestCalibration(this.rememberedContestPenaltyScale);
      }
   }

   private boolean canJumpGrab(sg.LootCandidate candidate, double groundY) {
      return MoveGeom.jumpGrabReach(
         this.voxels,
         MinecraftAccess.mc.player.getX(),
         groundY,
         MinecraftAccess.mc.player.getZ(),
         candidate.pos().x(),
         candidate.pos().y(),
         candidate.pos().z(),
         JUMP_GRAB_MIN_HEIGHT,
         JUMP_GRAB_REACH_MARGIN
      );
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   void tickPlanning(
      List<VBSuckerTargetPlanner.TargetEntry> targetEntries, List<sg.LootCandidate> candidates, sg.PlanningVector3 standbyAnchor
   ) {
      if (MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         this.baritone = this.findPrimaryBaritone();
         if (this.baritone == null) {
            this.resetIfControlWasActive();
         } else {
            if (this.baritone instanceof Baritone controlledBaritone) {
               controlledBaritone.setTrapGuard(this.module.getTargetPlanner()::trappedCells);
               controlledBaritone.getInputOverrideHandler().holdControl();
               controlledBaritone.setAllowBreak(false);
            }

            this.tickCount++;
            this.applyBaritoneSettings();
            this.ensureLootingBrain();
            this.ensureTickListener();
            this.lootCandidates = candidates;
            boolean exceptionalPlanningExit = false /* VF: Semaphore variable */;

            try {
               exceptionalPlanningExit = true;
               this.processPickupEvents(candidates);
               this.processDamageEvent();
               this.updateDryEvadeMemory();
               sg.LootPlayerState playerState = new sg.LootPlayerState(
                  toPlanningVector(MinecraftAccess.mc.player.position()),
                  toPlanningVector(MinecraftAccess.mc.player.getDeltaMovement()),
                  MinecraftAccess.mc.player.getHealth() + MinecraftAccess.mc.player.getAbsorptionAmount(),
                  MinecraftAccess.mc.player.getMaxHealth(),
                  MinecraftAccess.mc.player.onGround(),
                  this.module.getTargetPlanner().estimateMoveSpeed()
               );
               List<sg.LootOpponentState> opponents = this.snapshotOpponents();
               this.opponentStates = opponents;
               this.lootingBrain.setDiagnosticSink(this.module.traceRecorder().isRecording() ? this.brainTraceSink : null);
               long brainStageStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.BRAIN);
               sg.LootPlan plan = this.lootingBrain
                  .choosePlan(this.tickCount, playerState, candidates, opponents, standbyAnchor);
               VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.BRAIN, brainStageStartNanos);
               if (this.baritone instanceof Baritone calmBaritone && this.lootingBrain.remainingWaitTicks() >= 8) {
                  calmBaritone.getWalkHumanizer().calm();
               }

               boolean rooted = this.module.getTargetPlanner().isMovementSeverelySlowed();
               if (rooted != this.rootedMovement) {
                  this.rootedMovement = rooted;
                  sg.MovementTraceRecorder.appendMark(rooted ? ROOTED_TRACE : UNROOTED_TRACE);
                  this.pathStuckTicks = 0;
                  this.noPathTicks = 0;
                  this.directSlowTicks = this.directCollisionTicks = this.directFaceStallTicks = 0;
                  this.forwardStallTicks = this.cornerCollisionTicks = 0;
               }

               this.coastPickupWait = false;
               this.updateDryEvadeWaterCost(plan);
               if (this.throwFrozen) {
                  this.clearThrowFreezeInputs();
               } else if (rooted) {
                  if (this.isPathingOrCalculating()) {
                     this.cancelPath(ROOTED_PATH_STOP_REASON);
                  }

                  this.cancelDirectDrive(ROOTED_DIRECT_STOP_REASON);
                  this.clearBridgeDriveInputs();
               } else {
                  this.applyPlan(plan, candidates);
               }

               this.currentPlan = plan;
               exceptionalPlanningExit = false;
            } finally {
               if (exceptionalPlanningExit) {
                  this.updateCameraOwnership();
                  if (sg.MovementTraceRecorder.isRecording() && this.currentPlan != null) {
                     String targetOffsetOnFailure = "";

                     for (sg.LootCandidate failureTraceCandidate : this.lootCandidates) {
                        if (failureTraceCandidate.id() == this.currentPlan.targetId()) {
                           targetOffsetOnFailure = String.format(
                              Locale.ROOT,
                              FAILURE_TARGET_OFFSET_TRACE_FORMAT,
                              Math.hypot(
                                 failureTraceCandidate.pos().x() - MinecraftAccess.mc.player.getX(),
                                 failureTraceCandidate.pos().z() - MinecraftAccess.mc.player.getZ()
                              ),
                              failureTraceCandidate.pos().y() - MinecraftAccess.mc.player.getY()
                           );
                           break;
                        }
                     }

                     sg.MovementTraceRecorder.setState(
                        this.getStatusText()
                           + " tgt="
                           + this.currentPlan.targetId()
                           + " snap="
                           + this.module.getTargetPlanner().reachableCellCount()
                           + (this.directGoal != null ? FAILURE_DIRECT_TRACE_SUFFIX : "")
                           + " mode="
                           + this.describeMovementMode()
                           + targetOffsetOnFailure
                           + " d="
                           + String.format(
                              Locale.ROOT,
                              FAILURE_PLAN_DISTANCE_TRACE_FORMAT,
                              this.currentPlan.point() == null
                                 ? FAILURE_MISSING_PLAN_DISTANCE
                                 : MinecraftAccess.mc
                                    .player
                                    .position()
                                    .distanceTo(
                                       new Vec3(this.currentPlan.point().x(), MinecraftAccess.mc.player.getY(), this.currentPlan.point().z())
                                    )
                           )
                           + " eta="
                           + this.currentPlan.etaTicks()
                           + " "
                           + this.currentPlan.why()
                     );
                  }
               }
            }

            this.updateCameraOwnership();
            if (sg.MovementTraceRecorder.isRecording() && this.currentPlan != null) {
               String targetOffset = "";

               for (sg.LootCandidate traceCandidate : this.lootCandidates) {
                  if (traceCandidate.id() == this.currentPlan.targetId()) {
                     targetOffset = String.format(
                        Locale.ROOT,
                        TARGET_OFFSET_TRACE_FORMAT,
                        Math.hypot(
                           traceCandidate.pos().x() - MinecraftAccess.mc.player.getX(),
                           traceCandidate.pos().z() - MinecraftAccess.mc.player.getZ()
                        ),
                        traceCandidate.pos().y() - MinecraftAccess.mc.player.getY()
                     );
                     break;
                  }
               }

               sg.MovementTraceRecorder.setState(
                  this.getStatusText()
                     + " tgt="
                     + this.currentPlan.targetId()
                     + " snap="
                     + this.module.getTargetPlanner().reachableCellCount()
                     + (this.directGoal != null ? DIRECT_TRACE_SUFFIX : "")
                     + " mode="
                     + this.describeMovementMode()
                     + targetOffset
                     + " d="
                     + String.format(
                        Locale.ROOT,
                        PLAN_DISTANCE_TRACE_FORMAT,
                        this.currentPlan.point() == null
                           ? MISSING_PLAN_DISTANCE
                           : MinecraftAccess.mc
                              .player
                              .position()
                              .distanceTo(new Vec3(this.currentPlan.point().x(), MinecraftAccess.mc.player.getY(), this.currentPlan.point().z()))
                     )
                     + " eta="
                     + this.currentPlan.etaTicks()
                     + " "
                     + this.currentPlan.why()
               );
            }
         }
      } else {
         this.resetControl();
      }
   }

   private boolean isEdgeDropAhead() {
      Vec3 velocity = MinecraftAccess.mc.player.getDeltaMovement();
      return MoveGeom.edgeDrop(
         this.voxels,
         MinecraftAccess.mc.player.getX(),
         MinecraftAccess.mc.player.getY(),
         MinecraftAccess.mc.player.getZ(),
         velocity.x,
         velocity.z,
         this.cellTest
      );
   }

   private BlockPos findFidgetGoal(sg.PlanningVector3 point) {
      BlockPos playerCell = MinecraftAccess.mc.player.blockPosition();
      BlockPos targetCell = BlockPos.containing(point.x(), point.y() + FIDGET_SEARCH_Y_EPSILON, point.z());
      VBSuckerTargetPlanner planner = this.module.getTargetPlanner();

      for (int targetYOffset : new int[]{0, 1, -1}) {
         BlockPos targetCandidate = targetCell.offset(0, targetYOffset, 0);
         if (!targetCandidate.equals(playerCell)
            && planner.reachSteps(targetCandidate) != null
            && !planner.isTrappedCell(targetCandidate)) {
            return targetCandidate;
         }
      }

      BlockPos bestGoal = null;
      double bestDistance = FIDGET_SEARCH_MAX_DISTANCE;

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
            for (int neighborYOffset : new int[]{0, 1, -1}) {
               BlockPos neighborCell = targetCell.offset(
                  offsetX, neighborYOffset, offsetZ
               );
               if (!neighborCell.equals(playerCell)
                  && planner.reachSteps(neighborCell) != null
                  && !planner.isTrappedCell(neighborCell)) {
                  double pointDistance = Math.hypot(
                     neighborCell.getX() + FIDGET_CELL_CENTER_X - point.x(),
                     neighborCell.getZ() + FIDGET_CELL_CENTER_Z - point.z()
                  );
                  if (pointDistance < bestDistance) {
                     bestDistance = pointDistance;
                     bestGoal = neighborCell;
                  }
               }
            }
         }
      }

      return bestGoal;
   }

   private void applyStationHoldInputs(sg.PlanningVector3 stationPoint) {
      try {
         IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
         int arrivalKeys = 0;
         if (stationPoint != null && !MinecraftAccess.mc.player.isInWater() && this.directGoal == null && !this.isPathing()) {
            double friction = this.getGroundFriction();
            if (friction > STATION_HOLD_MIN_FRICTION) {
               Vec3 velocity = MinecraftAccess.mc.player.getDeltaMovement();
               arrivalKeys = MoveGeom.arriveKeys(
                  MinecraftAccess.mc.player.getYRot(),
                  MinecraftAccess.mc.player.getX(),
                  MinecraftAccess.mc.player.getZ(),
                  velocity.x,
                  velocity.z,
                  stationPoint.x(),
                  stationPoint.z(),
                  friction,
                  STATION_HOLD_ARRIVAL_RADIUS
               );
            }
         }

         if (arrivalKeys == 0 && !this.stationHoldInputsForced) {
            return;
         }

         inputHandler.setInputForceState(Input.MOVE_FORWARD, (arrivalKeys & 1) != 0);
         inputHandler.setInputForceState(Input.MOVE_BACK, (arrivalKeys & 64) != 0);
         inputHandler.setInputForceState(Input.MOVE_LEFT, (arrivalKeys & 2) != 0);
         inputHandler.setInputForceState(Input.MOVE_RIGHT, (arrivalKeys & 4) != 0);
         inputHandler.setInputForceState(Input.SPRINT, false);
         if (arrivalKeys != 0 && !this.stationHoldInputsForced) {
            sg.MovementTraceRecorder.appendMark(STATION_HOLD_TRACE);
         }

         this.stationHoldInputsForced = arrivalKeys != 0;
      } catch (Throwable stationHoldFailure) {
      }
   }

   int getStandbyPathHighlightIndex() {
      return -1;
   }

   private void cancelPath(String reason) {
      this.goalRepathThrottle.reset();

      try {
         this.baritone.getPathingBehavior().cancelEverything();
         sg.MovementTraceRecorder.appendMark("stop " + reason);
      } catch (Throwable pathCancellationFailure) {
      }
   }

   private BlockPos resolvePlanGoal(sg.LootPlan plan) {
      if (plan.point() == null) {
         return null;
      }

      if (plan.kind() != sg.LootPlan.Kind.EVADE && plan.targetId() < 0) {
         return this.module.getTargetPlanner().nearestReachableGoal(plan.point());
      }

      if (plan.kind() == sg.LootPlan.Kind.EVADE || plan.targetId() < 0) {
         BlockPos goal = null;
         boolean preferDryRoute = plan.kind() == sg.LootPlan.Kind.EVADE && this.preferDryEvade && !MinecraftAccess.mc.player.isInWater();
         if (preferDryRoute) {
            sg.PlanningVector3 playerPoint = toPlanningVector(MinecraftAccess.mc.player.position());
            goal = this.module
               .getTargetPlanner()
               .cachedLandingGoal(playerPoint, plan.point(), DRY_EVADE_SEARCH_DISTANCE_FACTOR * playerPoint.flatDist(plan.point()));
            if (goal != null && !goal.equals(this.lastDryEvadeGoal)) {
               this.lastDryEvadeGoal = goal;
               sg.MovementTraceRecorder.appendMark(
                  "dry evade goal " + goal.getX() + "/" + goal.getY() + "/" + goal.getZ()
               );
            }
         }

         if (goal == null) {
            goal = this.module
               .getTargetPlanner()
               .findNearbyReachable(
                  plan.point(),
                  EVADE_GOAL_SEARCH_RADIUS,
                  plan.kind() != sg.LootPlan.Kind.EVADE,
                  plan.kind() != sg.LootPlan.Kind.EVADE
               );
         }

         if (goal == null && plan.kind() == sg.LootPlan.Kind.EVADE) {
            goal = this.module
               .getTargetPlanner()
               .directionalGoal(toPlanningVector(MinecraftAccess.mc.player.position()), plan.point());
         }

         if (goal != null) {
            return goal;
         }

         BlockPos surfaceGoal = this.module
            .getTargetPlanner()
            .terrainTop(plan.point().x(), plan.point().z());
         if (surfaceGoal != null) {
            return surfaceGoal;
         }
      }

      boolean pickupApproach = plan.why().contains(LANDING_REASON_TOKEN)
         || plan.why().contains(FIDGET_REASON_TOKEN)
         || plan.why().contains(WAIT_REASON_TOKEN);
      if (pickupApproach && plan.targetId() >= 0) {
         BlockPos playerCell = MinecraftAccess.mc.player.blockPosition();
         boolean pointBlocked = this.module.getTargetPlanner().isWaterAt(plan.point());
         BlockPos pickupGoal = this.module
            .getTargetPlanner()
            .findNearbyReachable(plan.point(), PICKUP_GOAL_SEARCH_RADIUS, !pointBlocked);
         if (pickupGoal != null && !pickupGoal.equals(playerCell)) {
            return pickupGoal;
         }

         if (pickupGoal == null && pointBlocked) {
            BlockPos candidateGoal = this.module.getTargetPlanner().candidateGoal(plan.targetId());
            if (candidateGoal != null && !candidateGoal.equals(playerCell)) {
               return candidateGoal;
            }
         }

         if (FIDGET_GOAL_REASON.equals(plan.why())) {
            return this.findFidgetGoal(plan.point());
         } else {
            return pickupGoal != null
               ? pickupGoal
               : BlockPos.containing(plan.point().x(), plan.point().y() + PICKUP_GOAL_Y_EPSILON, plan.point().z());
         }
      } else {
         if (APPROACH_GOAL_REASON.equals(plan.why())) {
            BlockPos approachCell = BlockPos.containing(
               plan.point().x(), plan.point().y() + APPROACH_GOAL_Y_EPSILON, plan.point().z()
            );

            for (int yOffset : new int[]{0, 1, -1}) {
               if (this.module.getTargetPlanner().reachSteps(approachCell.offset(0, yOffset, 0)) != null) {
                  return approachCell.offset(0, yOffset, 0);
               }
            }

            BlockPos approachGoal = this.module
               .getTargetPlanner()
               .findNearbyReachable(plan.point(), 1.0, !this.module.getTargetPlanner().isWaterAt(plan.point()));
            if (approachGoal != null && !approachGoal.equals(MinecraftAccess.mc.player.blockPosition())) {
               return approachGoal;
            }
         }

         if (plan.targetId() >= 0 && plan.kind() == sg.LootPlan.Kind.GOTO) {
            BlockPos targetGoal = this.module.getTargetPlanner().candidateGoal(plan.targetId());
            sg.PlanningVector3 targetPoint = plan.point();
            if (targetGoal != null
               && Math.abs(targetGoal.getX() + TARGET_GOAL_CENTER_X - targetPoint.x()) < TARGET_GOAL_MAX_X_OFFSET
               && Math.abs(targetGoal.getZ() + TARGET_GOAL_CENTER_Z - targetPoint.z()) < TARGET_GOAL_MAX_Z_OFFSET) {
               return targetGoal;
            }
         }

         return BlockPos.containing(plan.point().x(), plan.point().y() + DEFAULT_GOAL_Y_EPSILON, plan.point().z());
      }
   }

   private boolean shouldKeepCameraOwnership() {
      if (this.currentPlan != null && this.currentPlan.kind() != sg.LootPlan.Kind.IDLE) {
         this.lastCameraPlanMillis = System.currentTimeMillis();
         return true;
      } else {
         long graceMillis = CAMERA_PLAN_GRACE_MILLIS;
         return this.cameraOwnerActive && System.currentTimeMillis() - this.lastCameraPlanMillis < graceMillis;
      }
   }

   private void lookAtWaitTarget(sg.LootPlan plan, List<sg.LootCandidate> candidates) {
      if (plan.targetId() >= 0) {
         for (sg.LootCandidate candidate : candidates) {
            if (candidate.id() == plan.targetId()) {
               Vec3 gazePoint = new Vec3(
                  candidate.pos().x(), candidate.pos().y() + WAIT_TARGET_GAZE_Y_OFFSET, candidate.pos().z()
               );
               double horizontalDistance = Math.hypot(
                  gazePoint.x - MinecraftAccess.mc.player.getX(), gazePoint.z - MinecraftAccess.mc.player.getZ()
               );
               if (horizontalDistance < WAIT_TARGET_GAZE_MIN_DISTANCE) {
                  return;
               }

               Rotation rotation = RotationUtils.calcRotationFromVec3d(
                  MinecraftAccess.mc.player.getEyePosition(),
                  gazePoint,
                  new Rotation(MinecraftAccess.mc.player.getYRot(), MinecraftAccess.mc.player.getXRot())
               );
               rotation = rotation.withPitch(Mth.clamp(rotation.getPitch(), WAIT_TARGET_MIN_PITCH, WAIT_TARGET_MAX_PITCH));
               this.baritone.getLookBehavior().gazeHint(HumanGaze.Mode.FREE, gazePoint);
               this.baritone.getLookBehavior().updateTarget(rotation, false);
               return;
            }
         }
      }
   }

   private void restoreSettingsAndCamera() {
      this.releaseCameraOwnership();
      this.baritoneSettingsScope.restore();
   }

   private void startGoalPath(BlockPos goal, sg.LootPlan plan) {
      if (this.goalRepathThrottle
         .shouldRepath(goal.getX(), goal.getY(), goal.getZ(), this.tickCount)) {
         this.goalRepathThrottle.recordGoal(goal.getX(), goal.getY(), goal.getZ(), this.tickCount);
         this.lastFreshGoalTargetId = plan.targetId();
         this.recordGoalRequest(goal, plan);

         try {
            this.baritone.getCustomGoalProcess().setGoalAndPath(new GoalNear(goal, getGoalRadius(plan)));
            sg.MovementTraceRecorder.appendMark(
               "goal fresh "
                  + goal.getX()
                  + " "
                  + goal.getY()
                  + " "
                  + goal.getZ()
                  + " "
                  + plan.why()
            );
         } catch (Throwable goalPathStartFailure) {
         }

         this.activeGoal = goal;
         this.baritoneControlActive = true;
         this.pathStuckTicks = 0;
      }
   }

   private void handleStuckPath(sg.LootPlan plan, BlockPos goal) {
      if (!this.isPathingOrCalculating()) {
         this.pathStuckTicks = 0;
      } else {
         double speed = MinecraftAccess.mc.player.isInWater()
            ? MinecraftAccess.mc.player.getDeltaMovement().length()
            : MinecraftAccess.mc.player.getDeltaMovement().horizontalDistance();
         double goalDistance = Math.hypot(
            goal.getX() + PATH_STUCK_GOAL_CENTER_X - MinecraftAccess.mc.player.getX(), goal.getZ() + PATH_STUCK_GOAL_CENTER_Z - MinecraftAccess.mc.player.getZ()
         );
         if (speed < PATH_STUCK_MAX_SPEED && goalDistance > PATH_STUCK_MIN_GOAL_DISTANCE) {
            this.pathStuckTicks++;
         } else {
            this.pathStuckTicks = 0;
         }

         if (this.pathStuckTicks >= 14) {
            this.pathStuckTicks = 0;
            if (this.tickCount - this.lastPathStuckTick > REPEATED_STUCK_RESET_INTERVAL) {
               this.repeatedPathStuckCount = 0;
            }

            this.lastPathStuckTick = this.tickCount;
            this.repeatedPathStuckCount++;
            if (this.repeatedPathStuckCount <= 1) {
               sg.MovementTraceRecorder.appendMark("stuck repath " + plan.targetId());

               try {
                  IPathExecutor executor = this.baritone.getPathingBehavior().getCurrent();
                  if (executor != null
                     && executor.getPath() != null
                     && this.baritone instanceof Baritone failedEdgeBaritone) {
                     int movementIndex = executor.getPosition();
                     List<IMovement> movements = executor.getPath().movements();
                     if (movementIndex >= 0 && movementIndex < movements.size()) {
                        failedEdgeBaritone.failEdge(
                           movements.get(movementIndex).getSrc(),
                           movements.get(movementIndex).getDest(),
                           STUCK_EDGE_FAILURE_MILLIS
                        );
                        sg.MovementTraceRecorder.appendMark(
                           "stuck edge "
                              + movements.get(movementIndex).getSrc().x
                              + ","
                              + movements.get(movementIndex).getSrc().y
                              + ","
                              + movements.get(movementIndex).getSrc().z
                              + ">"
                              + movements.get(movementIndex).getDest().x
                              + ","
                              + movements.get(movementIndex).getDest().y
                              + ","
                              + movements.get(movementIndex).getDest().z
                        );
                     }
                  }
               } catch (Throwable failedEdgeRecordFailure) {
               }

               this.baritone.getPathingBehavior().cancelEverything();
               this.baritone.getCustomGoalProcess().setGoalAndPath(new GoalNear(goal, getGoalRadius(plan)));
            } else if (plan.targetId() >= 0) {
               sg.MovementTraceRecorder.appendMark("stuck block " + plan.targetId());
               this.lootingBrain.blockItem(plan.targetId(), this.tickCount, 400);
               this.repeatedPathStuckCount = 0;
            }
         }
      }
   }

   private boolean applyDivePickup(sg.LootPlan plan) {
      sg.LootCandidate candidate = null;
      boolean diveWanted = false;
      if (plan.targetId() >= 0
         && (plan.kind() == sg.LootPlan.Kind.GOTO || plan.kind() == sg.LootPlan.Kind.WAIT)
         && MinecraftAccess.mc.player.isInWater()) {
         candidate = this.findLootCandidate(plan.targetId());
         Vec3 initialPosition = MinecraftAccess.mc.player.position();
         diveWanted = candidate != null
            && !MoveGeom.pickupReach(
               initialPosition.x,
               initialPosition.y,
               initialPosition.z,
               MinecraftAccess.mc.player.getBbHeight(),
               candidate.pos().x(),
               candidate.pos().y(),
               candidate.pos().z()
            )
            && MoveGeom.diveWanted(
               this.voxels,
               initialPosition.x,
               initialPosition.y,
               initialPosition.z,
               candidate.pos().x(),
               candidate.pos().y(),
               candidate.pos().z(),
               candidate.pickupIn(),
               this.diveTargetId == plan.targetId(),
               !this.isPathing(),
               true
            );
      }

      if (!diveWanted) {
         this.clearDiveInputs();
         return false;
      }

      if (this.diveTargetId != plan.targetId()) {
         this.clearDiveInputs();
         this.diveTargetId = plan.targetId();
         this.diveTicks = 0;
         this.clearStationHoldInputs();
         this.applyWaitWaterJump(false);
         if (this.isPathingOrCalculating()) {
            this.cancelPath(DIVE_PATH_STOP_REASON);
         }

         this.clearBridgeDriveInputs();
         this.activeGoal = null;
         sg.MovementTraceRecorder.appendMark("dive " + plan.targetId());
      }

      if (++this.diveTicks > 80) {
         this.lootingBrain.blockItem(plan.targetId(), this.tickCount, 300);
         sg.MovementTraceRecorder.appendMark("dive failed " + plan.targetId());
         this.clearDiveInputs();
         return false;
      }

      try {
         Vec3 position = MinecraftAccess.mc.player.position();
         Vec3 velocity = MinecraftAccess.mc.player.getDeltaMovement();
         MoveGeom.Dive diveMotion = MoveGeom.diveKeys(
            position.x,
            position.y,
            position.z,
            velocity.x,
            velocity.z,
            MinecraftAccess.mc.player.onGround(),
            MinecraftAccess.mc.player.isSwimming(),
            MinecraftAccess.mc.player.isUnderWater(),
            MinecraftAccess.mc.player.getYRot(),
            candidate.pos().x(),
            candidate.pos().y(),
            candidate.pos().z()
         );
         IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
         inputHandler.setInputForceState(Input.MOVE_FORWARD, (diveMotion.keys & 1) != 0);
         inputHandler.setInputForceState(Input.MOVE_BACK, (diveMotion.keys & 64) != 0);
         inputHandler.setInputForceState(Input.MOVE_LEFT, (diveMotion.keys & 2) != 0);
         inputHandler.setInputForceState(Input.MOVE_RIGHT, (diveMotion.keys & 4) != 0);
         inputHandler.setInputForceState(Input.SPRINT, (diveMotion.keys & 8) != 0);
         inputHandler.setInputForceState(Input.SNEAK, (diveMotion.keys & 128) != 0);
         inputHandler.setInputForceState(Input.JUMP, (diveMotion.keys & 16) != 0);
         this.baritone
            .getLookBehavior()
            .gazeHint(
               HumanGaze.Mode.SWIM,
               new Vec3(candidate.pos().x(), candidate.pos().y() + DIVE_GAZE_Y_OFFSET, candidate.pos().z())
            );
         this.baritone.getLookBehavior().updateTarget(new Rotation(diveMotion.yaw, diveMotion.pitch), false);
         this.diveInputsForced = true;
      } catch (Throwable diveInputFailure) {
      }

      return true;
   }

   private boolean isHopLandingSafe(Vec3 position, float yaw) {
      return MoveGeom.hopLandingSafe(
         this.voxels, position.x, position.y, position.z, yaw, this.cellTest
      );
   }

   private void updateCameraOwnership() {
      if (this.shouldKeepCameraOwnership()) {
         this.acquireCameraOwnership();
      } else {
         this.releaseCameraOwnership();
      }
   }

   VBSuckerPathingController(VBSucker module) {
      this.activeTargetId = INITIAL_ACTIVE_TARGET_ID;
      this.lootCandidates = List.of();
      this.goalRepathThrottle = new sg.GoalRepathThrottle();
      this.lastRequestedTargetId = INITIAL_REQUESTED_TARGET_ID;
      this.rootedJumpStartedTick = INITIAL_ROOTED_JUMP_TICK;
      this.lastRetargetTick = INITIAL_RETARGET_TICK;
      this.lastFreshGoalTargetId = INITIAL_FRESH_TARGET_ID;
      this.trappedEscapeUntilTick = INITIAL_ESCAPE_UNTIL_TICK;
      this.directDisabledUntilTick = INITIAL_DIRECT_DISABLED_TICK;
      this.sidestepUntilTick = INITIAL_SIDESTEP_UNTIL_TICK;
      this.sidestepInput = Input.MOVE_RIGHT;
      this.lastWaterTrapTraceTick = INITIAL_WATER_TRAP_TRACE_TICK;
      this.lastPathStuckTick = INITIAL_PATH_STUCK_TICK;
      this.baritoneSettingsScope = new VBSuckerBaritoneSettingsScope();
      this.lastGroundFriction = DEFAULT_GROUND_FRICTION;
      this.directRejectionReason = "";
      this.voxels = new Voxels() {
         @Override
         public boolean solid(int x, int y, int z) {
            BlockPos cell = new BlockPos(x, y, z);
            return !MinecraftAccess.mc
               .level
               .getBlockState(cell)
               .getCollisionShape(MinecraftAccess.mc.level, cell)
               .isEmpty();
         }

         @Override
         public double friction(int x, int y, int z) {
            return MinecraftAccess.mc
               .level
               .getBlockState(new BlockPos(x, y, z))
               .getBlock()
               .getFriction();
         }

         @Override
         public boolean fluid(int x, int y, int z) {
            return !MinecraftAccess.mc.level.getFluidState(new BlockPos(x, y, z)).isEmpty();
         }

         @Override
         public boolean boxFree(
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ
         ) {
            return MinecraftAccess.mc
               .level
               .noBlockCollision(
                  MinecraftAccess.mc.player,
                  new AABB(
                     minX,
                     minY,
                     minZ,
                     maxX,
                     maxY,
                     maxZ
                  )
               );
         }
      };
      this.cellTest = this::isTrapCell;
      this.waterExitStartedTick = INITIAL_WATER_EXIT_TICK;
      this.glanceAccountName = "";
      this.opponentStates = List.of();
      this.coastPickupTargetId = -1;
      this.lastIdleGotoTick = INITIAL_IDLE_GOTO_TICK;
      this.pickupEvents = new ConcurrentLinkedQueue<>();
      this.countedPickedEntityIds = new HashSet<>();
      this.lastWaterSlownessTick = INITIAL_WATER_SLOWNESS_TICK;
      this.lastKnownAttackerTick = INITIAL_ATTACKER_TICK;
      this.waterSpeedMultiplier = DEFAULT_WATER_SPEED_MULTIPLIER;
      this.waterSlownessMemoryTicks = 30;
      this.module = module;
      this.brainTraceSink = message -> module.traceRecorder().recordBrainDecision(message);
   }

   private boolean isPathStartWalkable() {
      try {
         IPlayerContext playerContext = this.baritone.getPlayerContext();
         BetterBlockPos startCell = this.baritone.getPathingBehavior() instanceof PathingBehavior pathingBehavior
            ? pathingBehavior.pathStart()
            : playerContext.playerFeet();
         return MovementHelper.canWalkThrough(playerContext, startCell)
            && MovementHelper.canWalkThrough(playerContext, startCell.above())
            && (MovementHelper.canWalkOn(playerContext, startCell.below()) || !MinecraftAccess.mc.player.onGround());
      } catch (Throwable startWalkabilityFailure) {
         return true;
      }
   }

   private void onBaritoneTick() {
      sg.LootPlan plan = this.currentPlan;
      if (plan != null && MinecraftAccess.mc.player != null && this.baritone != null && this.module.isEnabled()) {
         if (this.throwFrozen) {
            this.clearThrowFreezeInputs();
         } else if (this.rootedMovement) {
            this.applyRootedHopDrive(plan);
         } else {
            this.clearRootedHopInputs();
            this.applyJumpGrab(plan);
            if (this.applyDivePickup(plan)) {
               this.releaseOrphanForwardInput();
            } else {
               if (plan.kind() == sg.LootPlan.Kind.WAIT && !this.coastPickupWait) {
                  this.lookAtWaitTarget(plan, this.lootCandidates);
                  this.applyStationHoldInputs(plan.point());
                  this.applyWaitWaterJump(true);
               } else {
                  this.clearStationHoldInputs();
                  this.applyWaitWaterJump(false);
                  if (plan.kind() == sg.LootPlan.Kind.EVADE && this.panicDriveWanted) {
                     this.applyPanicDrive(plan);
                  }
               }

               if (this.directGoal != null) {
                  this.applyDirectDrive();
               } else {
                  this.applyBridgeDrive(plan);
               }

               this.applyStallSidestep();
               this.releaseOrphanForwardInput();
            }
         }
      }
   }

   String getStatusText() {
      if (this.currentPlan == null) {
         return NO_PLAN_STATUS_TEXT;
      }

      return switch (this.currentPlan.kind()) {
         case WAIT -> "Жду " + this.currentPlan.etaTicks();
         case IDLE -> IDLE_STATUS_TEXT;
         case GOTO -> this.currentPlan.targetId() >= 0 ? TARGET_GOTO_STATUS_TEXT : STANDBY_GOTO_STATUS_TEXT;
         case EVADE -> FLEE_ZONE_PLAN_REASON.equals(this.currentPlan.why()) ? FLEE_ZONE_STATUS_TEXT : EVADE_STATUS_TEXT;
      };
   }

   private void clearRootedHopInputs() {
      if (this.rootedHopActive) {
         this.rootedHopActive = false;
         this.rootedJumpStartedTick = ROOTED_CANCELLED_JUMP_TICK;

         try {
            this.baritone.getInputOverrideHandler().clearAllKeys();
         } catch (Throwable rootedInputReleaseFailure) {
         }
      }
   }

   private List<sg.LootOpponentState> snapshotOpponents() {
      List<sg.LootOpponentState> opponents = new ArrayList<>();
      Vec3 playerPosition = MinecraftAccess.mc.player.position();

      for (Player opponent : MinecraftAccess.mc.level.players()) {
         if (opponent != MinecraftAccess.mc.player && opponent.isAlive() && !opponent.isSpectator()) {
            if (opponent.distanceToSqr(playerPosition) > OPPONENT_MAX_DISTANCE_SQUARED) {
               this.previousOpponentPositions.remove(opponent.getId());
            } else {
               Vec3 position = opponent.position();
               Vec3 previousPosition = this.previousOpponentPositions.put(opponent.getId(), position);
               Vec3 velocity = previousPosition == null
                  ? Vec3.ZERO
                  : position.subtract(previousPosition);
               Long lastAttackTick = this.attackerTicks.get(opponent.getId());
               double cruiseSpeed = Math.hypot(velocity.x, velocity.z);
               Double smoothedCruiseSpeed = this.opponentCruiseSpeeds.get(opponent.getId());
               if (cruiseSpeed > OPPONENT_MIN_CRUISE_SPEED) {
                  smoothedCruiseSpeed = smoothedCruiseSpeed == null
                     ? cruiseSpeed
                     : smoothedCruiseSpeed * OPPONENT_SPEED_PREVIOUS_WEIGHT + cruiseSpeed * OPPONENT_SPEED_CURRENT_WEIGHT;
                  this.opponentCruiseSpeeds.put(opponent.getId(), smoothedCruiseSpeed);
               }

               opponents.add(
                  new sg.LootOpponentState(
                     opponent.getId(),
                     toPlanningVector(position),
                     toPlanningVector(velocity),
                     lastAttackTick != null && this.tickCount - lastAttackTick < OPPONENT_ATTACKER_MEMORY_TICKS,
                     smoothedCruiseSpeed == null ? 0.0 : smoothedCruiseSpeed
                  )
               );
            }
         }
      }

      return opponents;
   }

   private double getGroundFriction() {
      if (MinecraftAccess.mc.player.onGround()) {
         this.lastGroundFriction = this.sampleGroundFriction();
      }

      return this.lastGroundFriction;
   }

   private boolean isPathingOrCalculating() {
      try {
         return this.baritone.getPathingBehavior().isPathing() || this.baritone.getPathingBehavior().getInProgress().isPresent();
      } catch (Throwable pathingQueryFailure) {
         return false;
      }
   }

   private void recordGoalRequest(BlockPos goal, sg.LootPlan plan) {
      this.lastRequestedGoal = goal;
      this.lastRequestedTargetId = plan.targetId();
      this.lastRequestedGoalWasEvade = plan.kind() == sg.LootPlan.Kind.EVADE || plan.targetId() < 0;
      this.lastRequestedGoalWasCarrot = this.requestingCarrotGoal;
   }

   private void applyBridgeDrive(sg.LootPlan plan) {
      boolean bridgeEligible = plan != null
         && plan.kind() == sg.LootPlan.Kind.GOTO
         && plan.point() != null
         && this.activeGoal != null
         && !this.panicDriveActive
         && !this.isPathing();
      if (bridgeEligible) {
         try {
            Vec3 position = MinecraftAccess.mc.player.position();
            double deltaX = this.activeGoal.getX() + BRIDGE_GOAL_CENTER_X - position.x;
            double deltaZ = this.activeGoal.getZ() + BRIDGE_GOAL_CENTER_Z - position.z;
            if (deltaX * deltaX + deltaZ * deltaZ > BRIDGE_MIN_DISTANCE_SQUARED
               && !MinecraftAccess.mc.player.isInWater()) {
               float targetYaw = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
               float targetPitch = this.baritone instanceof Baritone pitchBaritone
                  ? pitchBaritone.getWalkHumanizer().pitchTarget(MinecraftAccess.mc.player.getXRot())
                  : MinecraftAccess.mc.player.getXRot();
               this.baritone.getLookBehavior().gazeHint(HumanGaze.Mode.FREE, new Vec3(this.activeGoal.getX() + BRIDGE_GAZE_CENTER_X, this.activeGoal.getY() + BRIDGE_GAZE_Y_OFFSET, this.activeGoal.getZ() + BRIDGE_GAZE_CENTER_Z));
               this.baritone.getLookBehavior().updateTarget(new Rotation(targetYaw, targetPitch), false);
               float yawError = Math.abs(Mth.wrapDegrees(targetYaw - MinecraftAccess.mc.player.getYRot()));
               if (yawError < BRIDGE_MAX_YAW_ERROR
                  && this.module.getTargetPlanner().reachableHeadingHeight(position, MinecraftAccess.mc.player.getYRot())
                  && (!MinecraftAccess.mc.player.onGround() || !this.isEdgeDropAhead())) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_FORWARD, true);
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.SPRINT, true);
                  if (!this.bridgeDriveActive) {
                     sg.MovementTraceRecorder.appendMark(BRIDGE_DRIVE_TRACE);
                  }

                  this.bridgeDriveActive = true;
                  return;
               }
            }
         } catch (Throwable bridgeDriveFailure) {
         }
      }

      this.clearBridgeDriveInputs();
   }

   private void applyRootedHopDrive(sg.LootPlan plan) {
      try {
         IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
         boolean hopEligible = plan != null
            && (plan.kind() == sg.LootPlan.Kind.GOTO || plan.kind() == sg.LootPlan.Kind.EVADE)
            && plan.point() != null
            && !MinecraftAccess.mc.player.isFullyFrozen()
            && !MinecraftAccess.mc.player.isInWater()
            && this.tickCount >= this.rootedHopDisabledUntilTick;
         Vec3 position = MinecraftAccess.mc.player.position();
         double deltaX = hopEligible ? plan.point().x() - position.x : 0.0;
         double deltaZ = hopEligible ? plan.point().z() - position.z : 0.0;
         if (!hopEligible
            || deltaX * deltaX + deltaZ * deltaZ < 1.0) {
            this.clearRootedHopInputs();
            return;
         }

         double goalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (this.rootedHopActive && !(goalDistance < this.rootedProgressDistance - ROOTED_PROGRESS_MIN_DISTANCE)) {
            if (this.tickCount - this.rootedProgressTick > ROOTED_PROGRESS_TIMEOUT) {
               this.rootedHopDisabledUntilTick = this.tickCount + ROOTED_PROGRESS_COOLDOWN;
               sg.MovementTraceRecorder.appendMark(ROOTED_NO_PROGRESS_TRACE);
               this.clearRootedHopInputs();
               return;
            }
         } else {
            this.rootedProgressDistance = goalDistance;
            this.rootedProgressTick = this.tickCount;
         }

         float targetYaw = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
         float targetPitch = this.baritone instanceof Baritone pitchBaritone
            ? pitchBaritone.getWalkHumanizer().pitchTarget(MinecraftAccess.mc.player.getXRot())
            : MinecraftAccess.mc.player.getXRot();
         this.baritone
            .getLookBehavior()
            .gazeHint(
               HumanGaze.Mode.FREE, new Vec3(plan.point().x(), plan.point().y() + 1.0, plan.point().z())
            );
         this.baritone.getLookBehavior().updateTarget(new Rotation(targetYaw, targetPitch), false);
         float yawError = Math.abs(Mth.wrapDegrees(targetYaw - MinecraftAccess.mc.player.getYRot()));
         boolean facingGoal = yawError < ROOTED_HOP_MAX_YAW_ERROR;
         boolean onGround = MinecraftAccess.mc.player.onGround();
         boolean landingSafe = facingGoal && this.isHopLandingSafe(position, MinecraftAccess.mc.player.getYRot());
         if (!onGround) {
            this.rootedJumpStartedTick = ROOTED_AIRBORNE_JUMP_TICK;
            this.rootedBlockedJumps = 0;
         } else if (this.rootedJumpStartedTick >= 0L && this.tickCount - this.rootedJumpStartedTick >= ROOTED_JUMP_BLOCK_TIMEOUT) {
            this.rootedJumpStartedTick = ROOTED_BLOCKED_JUMP_RESET_TICK;
            if (++this.rootedBlockedJumps >= 2) {
               this.rootedBlockedJumps = 0;
               this.rootedHopDisabledUntilTick = this.tickCount + ROOTED_BLOCKED_JUMP_COOLDOWN;
               sg.MovementTraceRecorder.appendMark(ROOTED_BLOCKED_JUMP_TRACE);
               this.clearRootedHopInputs();
               return;
            }
         }

         inputHandler.setInputForceState(
            Input.MOVE_FORWARD, facingGoal && (landingSafe || !onGround)
         );
         inputHandler.setInputForceState(
            Input.SPRINT, facingGoal && (landingSafe || !onGround)
         );
         boolean jumpWanted = onGround && landingSafe;
         inputHandler.setInputForceState(Input.JUMP, jumpWanted);
         if (jumpWanted) {
            if (this.baritone instanceof Baritone jumpBaritone) {
               jumpBaritone.getInputOverrideHandler().jumpNow();
            }

            if (this.rootedJumpStartedTick < 0L) {
               this.rootedJumpStartedTick = this.tickCount;
            }
         }

         if (!this.rootedHopActive) {
            sg.MovementTraceRecorder.appendMark(ROOTED_HOP_TRACE);
         }

         this.rootedHopActive = true;
      } catch (Throwable rootedDriveFailure) {
      }
   }

   private static boolean isItemApproachPlan(sg.LootPlan plan) {
      String reason = plan.why();
      return reason.contains(ITEM_APPROACH_REASON_TOKEN)
         || reason.contains(GRAB_REASON_TOKEN)
         || reason.contains(DETOUR_REASON_TOKEN)
         || reason.contains(APPROACH_REASON_TOKEN);
   }

   void resetBrainForEnable() {
      this.throwFrozen = false;
      if (this.lootingBrain != null) {
         this.rememberedContestPenaltyScale = this.lootingBrain.getContestCalibration();
      }

      this.lootingBrain = null;
      this.attackerTicks.clear();
   }

   private void updateDryEvadeWaterCost(sg.LootPlan plan) {
      if (this.baritone instanceof Baritone controlledBaritone) {
         boolean evading = plan != null && plan.kind() == sg.LootPlan.Kind.EVADE;
         controlledBaritone.setWaterAvoidCost(evading && this.preferDryEvade ? DRY_EVADE_WATER_COST : 0.0);
      }
   }

   private void processDamageEvent() {
      long damageSequence = this.damageEventSequence;
      if (damageSequence != this.handledDamageSequence) {
         this.handledDamageSequence = damageSequence;
         int attackerEntityId = this.lastAttackerEntityId;
         if (attackerEntityId >= 0) {
            this.attackerTicks.put(attackerEntityId, this.tickCount);
            this.lastKnownAttackerTick = this.tickCount;
         }

         this.lootingBrain.onAttacked(this.tickCount, attackerEntityId);
         sg.MovementTraceRecorder.appendMark("hurt by " + attackerEntityId);
      }
   }

   void resetBrainPreservingCalibration() {
      if (this.lootingBrain != null) {
         this.rememberedContestPenaltyScale = this.lootingBrain.getContestCalibration();
      }

      this.lootingBrain = null;
   }

   private boolean isHopCorridorClear(Vec3 position, float yaw) {
      double forwardX = -Math.sin(Math.toRadians(yaw));
      double forwardZ = Math.cos(Math.toRadians(yaw));
      int feetY = (int)Math.floor(position.y + HOP_CORRIDOR_Y_EPSILON);

      for (double probeDistance : new double[]{HOP_CORRIDOR_FIRST_DISTANCE, HOP_CORRIDOR_SECOND_DISTANCE, HOP_CORRIDOR_THIRD_DISTANCE}) {
         Integer stepOffset = this.module
            .getTargetPlanner()
            .reachableHeightInHeading(position, yaw, probeDistance);
         if (stepOffset == null || stepOffset != 0) {
            return false;
         }

         BlockPos headCell = new BlockPos(
            (int)Math.floor(position.x + forwardX * probeDistance),
            feetY + 2,
            (int)Math.floor(position.z + forwardZ * probeDistance)
         );
         if (!MinecraftAccess.mc
            .level
            .getBlockState(headCell)
            .getCollisionShape(MinecraftAccess.mc.level, headCell)
            .isEmpty()) {
            return false;
         }
      }

      return true;
   }

   boolean isStandbyGoto() {
      return this.currentPlan != null && this.currentPlan.kind() == sg.LootPlan.Kind.GOTO && this.currentPlan.targetId() < 0;
   }

   private boolean isTrapCell(int x, int y, int z) {
      return this.module.getTargetPlanner().isTrappedCell(new BlockPos(x, y, z));
   }

   private void updateDryEvadeMemory() {
      MobEffectInstance slowness = MinecraftAccess.mc.player.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
      if (slowness != null && MinecraftAccess.mc.player.isInWater()) {
         this.lastWaterSlownessTick = this.tickCount;
         this.waterSpeedMultiplier = Math.max(0.0, 1.0 - WATER_SLOWNESS_PER_LEVEL * (slowness.getAmplifier() + 1));
         if (!slowness.isInfiniteDuration()) {
            this.waterSlownessMemoryTicks = Math.max(10, Math.min(100, slowness.getDuration()));
         }
      }

      boolean preferDryRoute = this.tickCount - this.lastWaterSlownessTick < WATER_SLOWNESS_MEMORY_TICKS || this.tickCount - this.lastKnownAttackerTick < ATTACKER_DRY_EVADE_MEMORY_TICKS;
      this.preferDryEvade = preferDryRoute;
      this.lootingBrain.setDryRouteAvoidance(preferDryRoute ? this.waterSlownessMemoryTicks : 0, this.waterSpeedMultiplier);
   }

   private sg.LootPlanningParameters createBrainTuning() {
      return sg.LootPlanningParameters.defaults()
         .withReaction(this.module.getReactionTicks().getValue().intValue())
         .withEvade(this.module.getAttackerRetreatDistance().getValue().floatValue(), this.module.getRetreatHealth().getValue(), this.module.getRetreatHealth().getValue() + EVADE_REACTION_EXTRA_DISTANCE);
   }

   private sg.PlanningVector3 resolveDirectPoint(sg.LootPlan plan, BlockPos goal) {
      if (isItemApproachPlan(plan)
         && this.module.getTargetPlanner().hasReachableHeightAtGoal(plan.point(), goal)) {
         return this.fitDirectPointToBody(plan.point(), goal);
      } else if (isItemApproachPlan(plan)
         && this.findJumpGrabCandidate(plan, goal) != null) {
         double[] jumpGrabPoint = MoveGeom.jumpGrabPoint(
            this.voxels,
            plan.point().x(),
            plan.point().z(),
            goal.getX(),
            goal.getY(),
            goal.getZ()
         );
         return new sg.PlanningVector3(jumpGrabPoint[0], goal.getY(), jumpGrabPoint[1]);
      } else {
         return new sg.PlanningVector3(goal.getX() + DIRECT_CELL_CENTER_X, goal.getY(), goal.getZ() + DIRECT_CELL_CENTER_Z);
      }
   }

   private void handlePathCalculationFailure(sg.LootPlan plan) {
      Goal failedGoal;
      long failedAtMillis;
      try {
         PathingBehavior pathingBehavior = (PathingBehavior)this.baritone.getPathingBehavior();
         failedGoal = pathingBehavior.lastFailedGoal();
         failedAtMillis = pathingBehavior.lastFailedAt();
      } catch (Throwable failureQueryFailure) {
         return;
      }

      if (failedGoal != null && failedAtMillis > this.lastHandledPathFailureMillis) {
         BlockPos failedGoalPosition = failedGoal instanceof IGoalRenderPos renderableGoal
            ? renderableGoal.getGoalPos()
            : null;
         sg.PathFailureClassifier.Verdict verdict = sg.PathFailureClassifier.classify(
            failedAtMillis,
            this.lastHandledPathFailureMillis,
            System.currentTimeMillis(),
            failedGoalPosition == null
               ? null
               : new int[]{failedGoalPosition.getX(), failedGoalPosition.getY(), failedGoalPosition.getZ()},
            this.lastRequestedGoal == null ? null : new int[]{this.lastRequestedGoal.getX(), this.lastRequestedGoal.getY(), this.lastRequestedGoal.getZ()},
            this.lastRequestedGoalWasCarrot,
            this.lastRequestedGoalWasEvade,
            this.isPathStartWalkable(),
            plan.targetId() == this.lastRequestedTargetId,
            FAILED_GOAL_FIDGET_REASON.equals(plan.why())
         );
         this.lastHandledPathFailureMillis = failedAtMillis;
         switch (verdict) {
            case OTHER:
               sg.MovementTraceRecorder.appendMark(FAILED_OTHER_GOAL_TRACE);
               break;
            case CARROT:
               this.carrotDisabledUntilTick = this.tickCount + CARROT_FAILURE_COOLDOWN_TICKS;
               sg.MovementTraceRecorder.appendMark(FAILED_CARROT_GOAL_TRACE);
               break;
            case START:
               sg.MovementTraceRecorder.appendMark(FAILED_PATH_START_TRACE);
               break;
            case EVADE:
               this.lootingBrain.clearNavigationPoints();
               sg.MovementTraceRecorder.appendMark(FAILED_EVADE_GOAL_TRACE);
               break;
            case BLOCK:
               this.lootingBrain.blockItem(plan.targetId(), this.tickCount, 300);
               sg.MovementTraceRecorder.appendMark("calc-failed block " + plan.targetId());
         }
      }
   }

   private void applyStallSidestep() {
      try {
         IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
         boolean movingSlowly = !this.stationHoldInputsForced
            && !this.directCoastInputsForced
            && sg.MovementStallPredicates.isMovingSlowly(
               inputHandler.isInputForcedDown(Input.MOVE_FORWARD),
               MinecraftAccess.mc.player.onGround(),
               MinecraftAccess.mc.player.horizontalCollision,
               MinecraftAccess.mc.player.isInWater(),
               MinecraftAccess.mc.player.getDeltaMovement().horizontalDistanceSqr(),
               this.isPlayerAhead(),
               false
            );
         this.forwardStallTicks = movingSlowly ? this.forwardStallTicks + 1 : 0;
         if (this.forwardStallTicks > 5 && this.tickCount >= this.sidestepUntilTick) {
            this.sidestepUntilTick = this.tickCount + SIDESTEP_DURATION;
            this.sidestepInput = Math.random() < SIDESTEP_LEFT_PROBABILITY ? Input.MOVE_LEFT : Input.MOVE_RIGHT;
            sg.MovementTraceRecorder.appendMark(SIDESTEP_TRACE);
         }

         boolean cornerCollision = inputHandler.isInputForcedDown(Input.MOVE_FORWARD)
            && MinecraftAccess.mc.player.onGround()
            && MinecraftAccess.mc.player.horizontalCollision
            && !MinecraftAccess.mc.player.isInWater()
            && MinecraftAccess.mc.player.getDeltaMovement().horizontalDistanceSqr() < CORNER_MAX_SPEED_SQUARED;
         this.cornerCollisionTicks = cornerCollision ? this.cornerCollisionTicks + 1 : 0;
         if (this.cornerCollisionTicks > 2 && this.tickCount >= this.sidestepUntilTick) {
            double yawRadians = Math.toRadians(MinecraftAccess.mc.player.getYRot());
            double forwardX = -Math.sin(yawRadians);
            double forwardZ = Math.cos(yawRadians);
            double leftX = -Math.cos(yawRadians);
            double leftZ = -Math.sin(yawRadians);
            Vec3 position = MinecraftAccess.mc.player.position();
            boolean leftBlocked = this.hasFeetOrHeadCollision(
               position.x + forwardX * CORNER_LEFT_FORWARD_X - leftX * CORNER_LEFT_SIDE_X,
               position.y,
               position.z + forwardZ * CORNER_LEFT_FORWARD_Z - leftZ * CORNER_LEFT_SIDE_Z
            );
            boolean rightBlocked = this.hasFeetOrHeadCollision(
               position.x + forwardX * CORNER_RIGHT_FORWARD_X + leftX * CORNER_RIGHT_SIDE_X,
               position.y,
               position.z + forwardZ * CORNER_RIGHT_FORWARD_Z + leftZ * CORNER_RIGHT_SIDE_Z
            );
            if (leftBlocked != rightBlocked) {
               this.sidestepUntilTick = this.tickCount + CORNER_SIDESTEP_DURATION;
               this.sidestepInput = leftBlocked ? Input.MOVE_RIGHT : Input.MOVE_LEFT;
               sg.MovementTraceRecorder.appendMark("corner " + (leftBlocked ? CORNER_RIGHT_TEXT : CORNER_LEFT_TEXT));
            }
         }

         if (this.tickCount < this.sidestepUntilTick && inputHandler.isInputForcedDown(Input.MOVE_FORWARD)) {
            inputHandler.setInputForceState(this.sidestepInput, true);
            inputHandler.setInputForceState(this.sidestepInput == Input.MOVE_LEFT ? Input.MOVE_RIGHT : Input.MOVE_LEFT, false);
         }
      } catch (Throwable sidestepInputFailure) {
      }
   }

   private void applyDirectDrive() {
      try {
         if (this.directPathCancelPending) {
            this.directPathCancelPending = false;
            this.baritone.getPathingBehavior().cancelEverything();
            this.goalRepathThrottle.reset();
         }

         sg.PlanningVector3 targetPoint = this.directPoint != null ? this.directPoint : new sg.PlanningVector3(this.directGoal.getX() + DIRECT_GOAL_CENTER_X, this.directGoal.getY(), this.directGoal.getZ() + DIRECT_GOAL_CENTER_Z);
         Vec3 position = MinecraftAccess.mc.player.position();
         double deltaX = targetPoint.x() - position.x;
         double deltaZ = targetPoint.z() - position.z;
         float targetYaw = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
         float targetPitch = this.baritone instanceof Baritone pitchBaritone
            ? pitchBaritone.getWalkHumanizer().pitchTarget(MinecraftAccess.mc.player.getXRot())
            : MinecraftAccess.mc.player.getXRot();
         float steerDegrees = this.baritone instanceof Baritone steerBaritone
            ? steerBaritone.getWalkHumanizer().steerDeg()
            : DEFAULT_DIRECT_STEER_DEGREES;
         IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
         if (inputHandler instanceof InputOverrideHandler directInputHandler) {
            directInputHandler.markDirectDrive();
         }

         Vec3 velocity = MinecraftAccess.mc.player.getDeltaMovement();
         MoveGeom.Direct directMotion = MoveGeom.directKeys(
            this.voxels,
            position.x,
            position.y,
            position.z,
            velocity.x,
            velocity.z,
            MinecraftAccess.mc.player.onGround(),
            MinecraftAccess.mc.player.horizontalCollision,
            MinecraftAccess.mc.player.getYRot(),
            targetPoint.x(),
            targetPoint.y(),
            targetPoint.z(),
            steerDegrees,
            this.cellTest
         );
         float[] glanceRotation = this.updateHumanGlance(
            position,
            targetYaw,
            directMotion,
            Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
         );
         if (glanceRotation != null) {
            double glanceYawRadians = Math.toRadians(glanceRotation[0]);
            this.baritone
               .getLookBehavior()
               .gazeHint(
                  HumanGaze.Mode.FREE,
                  new Vec3(
                     position.x - Math.sin(glanceYawRadians) * GLANCE_GAZE_DISTANCE_X,
                     position.y + GLANCE_GAZE_EYE_Y,
                     position.z + Math.cos(glanceYawRadians) * GLANCE_GAZE_DISTANCE_Z
                  )
               );
            this.baritone.getLookBehavior().updateTarget(new Rotation(glanceRotation[0], glanceRotation[1]), false);
         } else {
            this.baritone
               .getLookBehavior()
               .gazeHint(HumanGaze.Mode.FREE, new Vec3(targetPoint.x(), targetPoint.y(), targetPoint.z()));
            this.baritone.getLookBehavior().updateTarget(new Rotation(targetYaw, targetPitch), false);
         }

         float yawError = Math.abs(directMotion.err);
         boolean forwardWanted = directMotion.forward;
         if ((directMotion.keys & 32) != 0) {
            inputHandler.setInputForceState(Input.MOVE_FORWARD, false);
            inputHandler.setInputForceState(Input.SPRINT, false);
            inputHandler.setInputForceState(Input.SNEAK, true);
            sg.MovementTraceRecorder.appendMark(DIRECT_EDGE_TRACE);
            this.directDisabledUntilTick = this.tickCount + DIRECT_EDGE_COOLDOWN;
            this.cancelDirectDrive(DIRECT_EDGE_STOP_REASON);
            return;
         }

         double goalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         double friction = this.getGroundFriction();
         if (this.directCoastArrival
            && friction > DIRECT_COAST_MIN_FRICTION
            && !MinecraftAccess.mc.player.isInWater()
            && MoveGeom.coastDist(
                  Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z),
                  friction
               )
               >= goalDistance - DIRECT_COAST_DISTANCE_MARGIN) {
            int arrivalKeys = MoveGeom.arriveKeys(
               MinecraftAccess.mc.player.getYRot(),
               position.x,
               position.z,
               velocity.x,
               velocity.z,
               targetPoint.x(),
               targetPoint.z(),
               friction,
               DIRECT_COAST_ARRIVAL_RADIUS
            );
            inputHandler.setInputForceState(Input.MOVE_FORWARD, (arrivalKeys & 1) != 0);
            inputHandler.setInputForceState(Input.MOVE_BACK, (arrivalKeys & 64) != 0);
            inputHandler.setInputForceState(Input.MOVE_LEFT, (arrivalKeys & 2) != 0);
            inputHandler.setInputForceState(Input.MOVE_RIGHT, (arrivalKeys & 4) != 0);
            inputHandler.setInputForceState(Input.SPRINT, false);
            inputHandler.setInputForceState(Input.JUMP, false);
            this.directCoastInputsForced = true;
            this.directSlowTicks = 0;
            this.directCollisionTicks = MinecraftAccess.mc.player.horizontalCollision ? this.directCollisionTicks + 1 : 0;
            return;
         }

         if (this.directCoastInputsForced) {
            this.directCoastInputsForced = false;
            inputHandler.setInputForceState(Input.MOVE_BACK, false);
         }

         inputHandler.setInputForceState(Input.MOVE_FORWARD, (directMotion.keys & 1) != 0);
         inputHandler.setInputForceState(Input.MOVE_BACK, (directMotion.keys & 64) != 0);
         inputHandler.setInputForceState(Input.MOVE_LEFT, (directMotion.keys & 2) != 0);
         inputHandler.setInputForceState(Input.MOVE_RIGHT, (directMotion.keys & 4) != 0);
         inputHandler.setInputForceState(Input.SPRINT, (directMotion.keys & 8) != 0);
         double speedSquared = MinecraftAccess.mc.player.getDeltaMovement().horizontalDistanceSqr();
         boolean moving = speedSquared > DIRECT_MOVING_SPEED_SQUARED;
         double hopGoalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         Integer forwardStepOffset = this.module
            .getTargetPlanner()
            .reachableHeightInHeading(position, MinecraftAccess.mc.player.getYRot(), DIRECT_FORWARD_PROBE_DISTANCE);
         boolean stepUp = directMotion.stepUp;
         this.directFaceStallTicks = directMotion.faceLine >= 0.0
               && directMotion.faceLine < DIRECT_FACE_STALL_DISTANCE
               && !moving
               && !stepUp
            ? this.directFaceStallTicks + 1
            : 0;
         boolean hopCorridorClear = forwardStepOffset != null
            && forwardStepOffset == 0
            && this.isHopCorridorClear(position, MinecraftAccess.mc.player.getYRot());
         boolean slipperySurface = friction > DIRECT_SLIPPERY_FRICTION;
         boolean hopRangeAndYawSafe = hopGoalDistance >= (slipperySurface ? DIRECT_SLIPPERY_HOP_MIN_DISTANCE : DIRECT_NORMAL_HOP_MIN_DISTANCE)
            && yawError < DIRECT_HOP_MAX_YAW_ERROR;
         boolean freeHopAllowed = !stepUp
            && hopCorridorClear
            && this.baritone instanceof Baritone hopBaritone
            && hopBaritone.getWalkHumanizer().hopFree(hopRangeAndYawSafe, hopGoalDistance);
         inputHandler.setInputForceState(
            Input.JUMP,
            (directMotion.keys & 16) != 0
               || forwardWanted
                  && MinecraftAccess.mc.player.onGround()
                  && freeHopAllowed
                  && hopRangeAndYawSafe
                  && speedSquared > (slipperySurface ? DIRECT_SLIPPERY_HOP_MIN_SPEED_SQUARED : DIRECT_NORMAL_HOP_MIN_SPEED_SQUARED)
         );
         if (inputHandler instanceof InputOverrideHandler flightInputHandler) {
            if ((directMotion.keys & 16) != 0 && directMotion.stepCell != null) {
               flightInputHandler.stepTarget(
                  directMotion.stepCell[0],
                  directMotion.stepCell[1],
                  directMotion.stepCell[2],
                  directMotion.stepEarly
               );
            }

            flightInputHandler.flightControl(true);
         }

         this.directSlowTicks = forwardWanted && speedSquared < DIRECT_STALL_MAX_SPEED_SQUARED ? this.directSlowTicks + 1 : 0;
         this.directCollisionTicks = MinecraftAccess.mc.player.horizontalCollision ? this.directCollisionTicks + 1 : 0;
         if (this.directSlowTicks > 10 || this.directCollisionTicks > 4 || this.directFaceStallTicks > 3) {
            this.directDisabledUntilTick = this.tickCount + DIRECT_STUCK_COOLDOWN;
            sg.MovementTraceRecorder.appendMark(DIRECT_STUCK_TRACE);
            this.cancelDirectDrive(DIRECT_STUCK_STOP_REASON);
         }
      } catch (Throwable directDriveFailure) {
      }
   }

   public void releaseBaritoneControl(IBaritone baritone) {
      if (baritone != null) {
         if (baritone instanceof Baritone guardedBaritone) {
            guardedBaritone.setTrapGuard(null);
            guardedBaritone.setWaterAvoidCost(0.0);
            guardedBaritone.setAllowBreak(null);
         }

         sg.MovementTraceRecorder.appendMark(BARITONE_RELEASE_TRACE);
         baritone.getPathingBehavior().cancelEverything();
         baritone.getPathingBehavior().forceCancel();
         baritone.getSelectionManager().removeAllSelections();
         baritone.getCustomGoalProcess().onLostControl();
         baritone.getCustomGoalProcess().path();
         baritone.getInputOverrideHandler().setInputForceState(Input.SPRINT, false);
         baritone.getInputOverrideHandler().clearAllKeys();
         if (baritone instanceof Baritone controlledBaritone) {
            controlledBaritone.getInputOverrideHandler().releaseControl();
         }
      }
   }

   private void releasePrimaryBaritoneControl() {
      try {
         this.releaseBaritoneControl(this.findPrimaryBaritone());
      } catch (Throwable baritoneControlReleaseFailure) {
      }
   }

   private void applyPanicDrive(sg.LootPlan plan) {
      try {
         if (this.isPathing()) {
            return;
         }

         Vec3 position = MinecraftAccess.mc.player.position();
         double deltaX = plan.point().x() - position.x;
         double deltaZ = plan.point().z() - position.z;
         if (deltaX * deltaX + deltaZ * deltaZ < 1.0) {
            return;
         }

         float targetYaw = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
         float targetPitch = this.baritone instanceof Baritone pitchBaritone
            ? pitchBaritone.getWalkHumanizer().pitchTarget(MinecraftAccess.mc.player.getXRot())
            : MinecraftAccess.mc.player.getXRot();
         this.baritone
            .getLookBehavior()
            .gazeHint(HumanGaze.Mode.FREE, new Vec3(plan.point().x(), plan.point().y(), plan.point().z()));
         this.baritone.getLookBehavior().updateTarget(new Rotation(targetYaw, targetPitch), false);
         boolean edgeAhead = MinecraftAccess.mc.player.onGround() && this.isEdgeDropAhead();
         this.baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_FORWARD, !edgeAhead);
         this.baritone.getInputOverrideHandler().setInputForceState(Input.SPRINT, !edgeAhead);
         this.baritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, edgeAhead);
         this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, !edgeAhead && MinecraftAccess.mc.player.horizontalCollision);
         if (!this.panicDriveActive) {
            sg.MovementTraceRecorder.appendMark(PANIC_DRIVE_TRACE);
         }

         this.panicDriveActive = true;
      } catch (Throwable panicDriveFailure) {
      }
   }

   private BlockPos resolveCarrotGoal(sg.LootPlan plan, BlockPos goal) {
      if (plan.kind() == sg.LootPlan.Kind.GOTO
         && plan.targetId() >= 0
         && !CARROT_SKIP_FIDGET_REASON.equals(plan.why())
         && this.tickCount >= this.carrotDisabledUntilTick) {
         double deltaX = goal.getX() + CARROT_GOAL_CENTER_X - MinecraftAccess.mc.player.getX();
         double deltaZ = goal.getZ() + CARROT_GOAL_CENTER_Z - MinecraftAccess.mc.player.getZ();
         double goalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (goalDistance <= CARROT_MIN_GOAL_DISTANCE) {
            return goal;
         }

         double interpolationFactor = CARROT_INTERMEDIATE_DISTANCE / goalDistance;
         sg.PlanningVector3 intermediatePoint = new sg.PlanningVector3(
            MinecraftAccess.mc.player.getX() + deltaX * interpolationFactor,
            MinecraftAccess.mc.player.getY() + (goal.getY() - MinecraftAccess.mc.player.getY()) * interpolationFactor,
            MinecraftAccess.mc.player.getZ() + deltaZ * interpolationFactor
         );
         BlockPos carrotGoal = this.module.getTargetPlanner().findNearbyReachable(intermediatePoint, CARROT_SEARCH_RADIUS, true);
         if (carrotGoal == null) {
            return goal;
         }

         Integer reachableTicks = this.module.getTargetPlanner().reachSteps(carrotGoal);
         double expectedTravelTicks = CARROT_ESTIMATED_TRAVEL_DISTANCE / Math.max(CARROT_MIN_PLAYER_SPEED, this.module.getTargetPlanner().estimateMoveSpeed());
         if (reachableTicks != null && !(reachableTicks.intValue() > expectedTravelTicks * CARROT_TRAVEL_TICK_FACTOR + CARROT_EXTRA_TRAVEL_TICKS)) {
            if (!carrotGoal.equals(this.activeGoal)) {
               sg.MovementTraceRecorder.appendMark(
                  "carrot " + carrotGoal.getX() + " " + carrotGoal.getY() + " " + carrotGoal.getZ()
               );
            }

            return carrotGoal;
         } else {
            return goal;
         }
      } else {
         return goal;
      }
   }

   private void applyWaitWaterJump(boolean waiting) {
      try {
         double waterDepth = this.baritone instanceof Baritone depthBaritone
            ? depthBaritone.getWalkHumanizer().waterDepth()
            : 0.0;
         boolean jumpWanted = waiting
            && MinecraftAccess.mc.player.isInWater()
            && !MinecraftAccess.mc.player.onGround()
            && waterDepth > WAIT_WATER_JUMP_MIN_DEPTH;
         if (jumpWanted == this.waitWaterJumpForced) {
            if (jumpWanted) {
               this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
            }

            return;
         }

         this.waitWaterJumpForced = jumpWanted;
         this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, jumpWanted);
      } catch (Throwable waterJumpInputFailure) {
      }
   }

   private void handleIdleGoto(sg.LootPlan plan) {
      sg.LootCandidate candidate = plan.kind() == sg.LootPlan.Kind.GOTO && plan.targetId() >= 0
         ? this.findLootCandidate(plan.targetId())
         : null;
      boolean idleGoto = candidate != null
         && candidate.readyIn() <= 0
         && this.directGoal == null
         && this.jumpGrabTargetId < 0
         && !this.isPathingOrCalculating()
         && MinecraftAccess.mc.player.onGround()
         && !MinecraftAccess.mc.player.isInWater()
         && MinecraftAccess.mc.player.getDeltaMovement().horizontalDistanceSqr() < IDLE_GOTO_MAX_SPEED_SQUARED;
      if (!idleGoto || plan.targetId() != this.idleGotoTargetId || this.tickCount - this.lastIdleGotoTick > 1L) {
         this.idleGotoTicks = 0;
      }

      this.idleGotoTargetId = plan.targetId();
      if (idleGoto) {
         this.lastIdleGotoTick = this.tickCount;
         if (++this.idleGotoTicks >= 40) {
            this.idleGotoTicks = 0;
            this.lootingBrain.blockItem(plan.targetId(), this.tickCount, 300);
            sg.MovementTraceRecorder.appendMark("idle goto block " + plan.targetId());
         }
      }
   }

   private sg.LootCandidate findLootCandidate(int entityId) {
      for (sg.LootCandidate candidate : this.lootCandidates) {
         if (candidate.id() == entityId) {
            return candidate;
         }
      }

      return null;
   }

   void recordDamageSource(int attackerEntityId) {
      this.lastAttackerEntityId = attackerEntityId;
      this.damageEventSequence++;
   }

   private void resetIfControlWasActive() {
      if (this.baritoneControlActive || this.baritoneSettingsScope.hasOverrides()) {
         this.resetControl();
      }
   }

   private boolean isRecentDryWaterExitGoal(sg.LootPlan plan) {
      if (plan.kind() == sg.LootPlan.Kind.GOTO
         && plan.point() != null
         && this.activeGoal != null
         && this.waterExitStartedTick >= 0L
         && this.tickCount - this.waterExitStartedTick <= WATER_EXIT_VALID_TICKS) {
         BlockPos goal = this.resolvePlanGoal(plan);
         return goal != null
            && goal.equals(this.activeGoal)
            && MinecraftAccess.mc.level.getFluidState(goal).isEmpty()
            && MinecraftAccess.mc.level.getFluidState(goal.below()).isEmpty();
      } else {
         return false;
      }
   }

   private static sg.PlanningVector3 toPlanningVector(Vec3 vector) {
      return new sg.PlanningVector3(vector.x, vector.y, vector.z);
   }

   private static int getGoalRadius(sg.LootPlan plan) {
      return 0;
   }

   private sg.LootCandidate findJumpGrabCandidate(sg.LootPlan plan, BlockPos goal) {
      sg.LootCandidate candidate = plan.targetId() >= 0 ? this.findLootCandidate(plan.targetId()) : null;
      if (candidate != null && (candidate.onGround() || candidate.landTicks() <= 2)) {
         double heightAboveGoal = candidate.pos().y() - goal.getY();
         return heightAboveGoal >= JUMP_GRAB_GOAL_MIN_HEIGHT && heightAboveGoal < JUMP_GRAB_GOAL_MAX_HEIGHT ? candidate : null;
      } else {
         return null;
      }
   }

   void recordItemPickup(int itemEntityId, int collectorEntityId) {
      this.pickupEvents.add(new int[]{itemEntityId, collectorEntityId});
   }

   private String describePathMode() {
      try {
         IPathingBehavior pathingBehavior = this.baritone.getPathingBehavior();
         IPathExecutor executor = pathingBehavior.getCurrent();
         if (executor != null && executor.getPath() != null) {
            return "path" + executor.getPosition() + "/" + executor.getPath().length();
         }

         if (pathingBehavior.getInProgress().isPresent()) {
            return PATH_CALCULATING_TEXT;
         }
      } catch (Throwable pathModeQueryFailure) {
      }

      if (this.currentPlan == null) {
         return NO_PLAN_MODE_TEXT;
      }

      return switch (this.currentPlan.kind()) {
         case WAIT -> WAIT_MODE_TEXT;
         case IDLE -> IDLE_MODE_TEXT;
         default -> NO_PATH_MODE_TEXT;
      };
   }

   boolean isThrowFrozen() {
      return this.throwFrozen;
   }

   void setThrowFrozen(boolean frozen) {
      if (frozen != this.throwFrozen) {
         this.throwFrozen = frozen;
         if (frozen) {
            this.cancelDirectDrive(THROW_DIRECT_STOP_REASON);
            this.clearBridgeDriveInputs();
            this.jumpGrabTargetId = -1;
            this.jumpGrabJumpForced = false;
            this.diveTargetId = -1;
            this.diveInputsForced = false;
            this.activeGoal = null;
            this.clearThrowFreezeInputs();
            sg.MovementTraceRecorder.appendMark(THROW_FREEZE_TRACE);
         } else {
            sg.MovementTraceRecorder.appendMark(THROW_UNFREEZE_TRACE);
         }
      }
   }

   private void updatePanicDriveWanted(sg.LootPlan plan) {
      boolean pathing = this.isPathing();
      boolean panicWanted = plan != null
         && plan.kind() == sg.LootPlan.Kind.EVADE
         && plan.point() != null
         && !pathing;
      if (!panicWanted && this.panicDriveActive && !pathing) {
         try {
            this.baritone.getInputOverrideHandler().clearAllKeys();
         } catch (Throwable panicInputReleaseFailure) {
         }

         this.panicDriveActive = false;
      }

      if (pathing) {
         this.panicDriveActive = false;
      }

      this.panicDriveWanted = panicWanted;
   }

   private void clearBridgeDriveInputs() {
      if (this.bridgeDriveActive) {
         this.bridgeDriveActive = false;

         try {
            if (!this.isPathing()) {
               this.baritone.getInputOverrideHandler().clearAllKeys();
            }
         } catch (Throwable bridgeInputReleaseFailure) {
         }
      }
   }

   private void cancelDirectDrive(String reason) {
      if (this.directGoal != null) {
         if (this.humanGlance != null) {
            this.humanGlance.cancel(this.tickCount);
         }

         this.directGoal = null;
         this.directPoint = null;
         this.directPathCancelPending = false;

         try {
            IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
            if (this.directCoastInputsForced) {
               this.directCoastInputsForced = false;
               inputHandler.setInputForceState(Input.MOVE_BACK, false);
            }

            inputHandler.setInputForceState(Input.MOVE_LEFT, false);
            inputHandler.setInputForceState(Input.MOVE_RIGHT, false);
            inputHandler.setInputForceState(Input.JUMP, false);
            if (!reason.startsWith(CLOSED_DIRECT_REASON_PREFIX) || reason.equals(CLOSED_DIRECT_NEAR_REASON)) {
               inputHandler.setInputForceState(Input.MOVE_FORWARD, false);
               inputHandler.setInputForceState(Input.SPRINT, false);
            }
         } catch (Throwable directInputReleaseFailure) {
         }

         sg.MovementTraceRecorder.appendMark("direct off " + reason);
      }
   }

   void resetControl() {
      boolean hadControlOrSettings = this.baritoneControlActive || this.baritoneSettingsScope.hasOverrides();
      this.activeGoal = null;
      this.activeTargetId = RESET_ACTIVE_TARGET_ID;
      this.currentPlan = null;
      this.pathStuckTicks = 0;
      this.previousOpponentPositions.clear();
      this.previousCandidateDistances.clear();
      this.restoreSettingsAndCamera();
      IBaritone primaryBaritone = this.findPrimaryBaritone();
      boolean baritoneBusy = primaryBaritone != null
         && (primaryBaritone.getPathingBehavior().isPathing() || primaryBaritone.getCustomGoalProcess().isActive());
      if (hadControlOrSettings || baritoneBusy) {
         this.releasePrimaryBaritoneControl();
      }

      this.baritoneControlActive = false;
   }

   private void applyJumpGrab(sg.LootPlan plan) {
      if (MinecraftAccess.mc.player.onGround()) {
         this.lastGroundY = MinecraftAccess.mc.player.getY();
      }

      boolean jumpGrabWanted = false;
      if (plan.targetId() >= 0
         && (plan.kind() == sg.LootPlan.Kind.GOTO || plan.kind() == sg.LootPlan.Kind.WAIT)) {
         sg.LootCandidate candidate = this.findLootCandidate(plan.targetId());
         jumpGrabWanted = candidate != null
            && (candidate.onGround() || candidate.landTicks() <= 2)
            && candidate.pickupIn() <= 3
            && this.canJumpGrab(candidate, this.lastGroundY);
      }

      if (jumpGrabWanted) {
         if (this.jumpGrabTargetId != plan.targetId()) {
            this.jumpGrabTargetId = plan.targetId();
            this.jumpGrabTicks = 0;
            sg.MovementTraceRecorder.appendMark("jump-grab " + plan.targetId());
         }

         if (++this.jumpGrabTicks > 30) {
            this.lootingBrain.blockItem(plan.targetId(), this.tickCount, 300);
            sg.MovementTraceRecorder.appendMark("jump-grab failed " + plan.targetId());
            this.jumpGrabTargetId = -1;
            jumpGrabWanted = false;
         }
      } else {
         this.jumpGrabTargetId = -1;
      }

      try {
         if (jumpGrabWanted && MinecraftAccess.mc.player.onGround()) {
            this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
            if (this.baritone instanceof Baritone jumpBaritone) {
               jumpBaritone.getInputOverrideHandler().jumpNow();
            }

            this.jumpGrabJumpForced = true;
         } else if (this.jumpGrabJumpForced) {
            this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, false);
            this.jumpGrabJumpForced = false;
         }
      } catch (Throwable jumpGrabInputFailure) {
      }
   }

   private void acquireCameraOwnership() {
      if (MinecraftAccess.mc.player != null) {
         if (CameraRotationHandler.hasOwner(this)) {
            this.cameraOwnerActive = true;
         } else {
            CameraRotationHandler.acquireOwner(this, MinecraftAccess.mc.gameRenderer.getMainCamera().getYRot(), MinecraftAccess.mc.gameRenderer.getMainCamera().getXRot());
            this.cameraOwnerActive = true;
         }
      }
   }

   sg.LootPlan getCurrentPlan() {
      return this.currentPlan;
   }

   private boolean canUseDirectDrive(sg.LootPlan plan, BlockPos goal) {
      if (this.module.getDirectWalk().getValue() && this.tickCount >= this.directDisabledUntilTick) {
         if (plan.kind() == sg.LootPlan.Kind.GOTO && plan.targetId() >= 0 && !MinecraftAccess.mc.player.isInWater()) {
            sg.PlanningVector3 directPoint = this.resolveDirectPoint(plan, goal);
            double pointDistance = Math.hypot(
               directPoint.x() - MinecraftAccess.mc.player.getX(), directPoint.z() - MinecraftAccess.mc.player.getZ()
            );
            sg.LootCandidate jumpGrabCandidate = isItemApproachPlan(plan)
               ? this.findJumpGrabCandidate(plan, goal)
               : null;
            boolean arrived = jumpGrabCandidate != null
               ? pointDistance < JUMP_GRAB_DIRECT_MIN_DISTANCE
                  || MinecraftAccess.mc.player.onGround() && this.canJumpGrab(jumpGrabCandidate, MinecraftAccess.mc.player.getY())
               : pointDistance < (isItemApproachPlan(plan) ? ITEM_DIRECT_ARRIVAL_RADIUS : GOAL_DIRECT_ARRIVAL_RADIUS);
            if (arrived) {
               this.directRejectionReason = DIRECT_ARRIVED_REASON;
               return false;
            } else if (pointDistance > DIRECT_MAX_DISTANCE) {
               this.directRejectionReason = DIRECT_TOO_FAR_REASON;
               return false;
            } else {
               boolean corridorClear = this.module
                  .getTargetPlanner()
                  .hasDirectDryCorridor(MinecraftAccess.mc.player.position(), goal);
               this.directRejectionReason = corridorClear ? "" : DIRECT_BLOCKED_CORRIDOR_REASON;
               return corridorClear;
            }
         } else {
            this.directRejectionReason = DIRECT_WRONG_KIND_REASON;
            return false;
         }
      } else {
         this.directRejectionReason = DIRECT_DISABLED_REASON;
         return false;
      }
   }

   private boolean isPlayerAhead() {
      Vec3 position = MinecraftAccess.mc.player.position();
      float yaw = MinecraftAccess.mc.player.getYRot();

      for (Player player : MinecraftAccess.mc.level.players()) {
         if (player != MinecraftAccess.mc.player
            && player.isAlive()
            && !player.isSpectator()
            && sg.MovementStallPredicates.isPlayerAhead(
               position.x,
               position.y,
               position.z,
               yaw,
               player.getX(),
               player.getY(),
               player.getZ()
            )) {
            return true;
         }
      }

      return false;
   }

   private void clearStationHoldInputs() {
      if (this.stationHoldInputsForced) {
         this.stationHoldInputsForced = false;

         try {
            IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
            inputHandler.setInputForceState(Input.MOVE_BACK, false);
            inputHandler.setInputForceState(Input.MOVE_LEFT, false);
            inputHandler.setInputForceState(Input.MOVE_RIGHT, false);
            inputHandler.setInputForceState(Input.MOVE_FORWARD, false);
         } catch (Throwable stationInputReleaseFailure) {
         }
      }
   }

   private sg.PlanningVector3 fitDirectPointToBody(sg.PlanningVector3 point, BlockPos goal) {
      double[] fittedPoint = MoveGeom.bodyFit(
         this.voxels,
         point.x(),
         point.z(),
         goal.getX(),
         goal.getY(),
         goal.getZ()
      );
      return new sg.PlanningVector3(fittedPoint[0], point.y(), fittedPoint[1]);
   }

   private void releaseCameraOwnership() {
      if (this.cameraOwnerActive || CameraRotationHandler.hasOwner(this)) {
         CameraRotationHandler.removeOwner(this);
         this.cameraOwnerActive = false;
         this.lastCameraPlanMillis = 0L;
      }
   }

   private void clearDiveInputs() {
      if (this.diveTargetId >= 0) {
         this.diveTargetId = -1;
         if (this.diveInputsForced) {
            this.diveInputsForced = false;

            try {
               IInputOverrideHandler inputHandler = this.baritone.getInputOverrideHandler();
               inputHandler.setInputForceState(Input.MOVE_FORWARD, false);
               inputHandler.setInputForceState(Input.MOVE_BACK, false);
               inputHandler.setInputForceState(Input.MOVE_LEFT, false);
               inputHandler.setInputForceState(Input.MOVE_RIGHT, false);
               inputHandler.setInputForceState(Input.SPRINT, false);
               inputHandler.setInputForceState(Input.SNEAK, false);
               inputHandler.setInputForceState(Input.JUMP, false);
            } catch (Throwable diveInputReleaseFailure) {
            }

            sg.MovementTraceRecorder.appendMark(DIVE_STOP_TRACE);
         }
      }
   }

   private float[] updateHumanGlance(Vec3 position, float pathYaw, MoveGeom.Direct directMotion, double goalDistance) {
      String accountName = MinecraftAccess.mc.player.getGameProfile().getName();
      if (this.humanGlance == null || !this.glanceAccountName.equals(accountName)) {
         this.humanGlance = new HumanGlance(HumanMotion.hash64(accountName + "/glance"));
         this.glanceAccountName = accountName;
      }

      Vec3 velocity = MinecraftAccess.mc.player.getDeltaMovement();
      boolean canKeepGlance = MoveGeom.glanceKeep(directMotion, goalDistance, MinecraftAccess.mc.player.isInWater())
         && (directMotion.keys & 32) == 0
         && this.getGroundFriction() <= GLANCE_MAX_FRICTION
         && (
            !this.humanGlance.active()
               || MoveGeom.glanceRoom(
                  this.voxels,
                  position.x,
                  position.y,
                  position.z,
                  pathYaw,
                  this.humanGlance.side(),
                  goalDistance
               )
         );
      boolean canStartGlance = canKeepGlance
         && MoveGeom.glanceStart(
            directMotion, goalDistance, MinecraftAccess.mc.player.onGround(), velocity.horizontalDistance()
         );
      float glanceYaw = Float.NaN;
      float glancePitch = 0.0F;
      if (canStartGlance && !this.humanGlance.active()) {
         double eyeY = position.y + MinecraftAccess.mc.player.getEyeHeight();
         double bestWeight = 0.0;
         int currentTargetId = this.currentPlan != null ? this.currentPlan.targetId() : -1;

         for (sg.LootCandidate candidate : this.lootCandidates) {
            double itemDeltaX = candidate.pos().x() - position.x;
            double itemDeltaZ = candidate.pos().z() - position.z;
            double itemDistance = Math.hypot(itemDeltaX, itemDeltaZ);
            if (candidate.id() != currentTargetId
               && !(itemDistance < GLANCE_ITEM_MIN_DISTANCE)
               && !(itemDistance > GLANCE_ITEM_MAX_DISTANCE)) {
               double itemWeight = (candidate.onGround() ? 1.0 : GLANCE_AIRBORNE_ITEM_WEIGHT) / itemDistance;
               if (itemWeight > bestWeight) {
                  bestWeight = itemWeight;
                  glanceYaw = (float)Math.toDegrees(Math.atan2(-itemDeltaX, itemDeltaZ));
                  glancePitch = (float)(
                     -Math.toDegrees(Math.atan2(candidate.pos().y() + GLANCE_ITEM_Y_OFFSET - eyeY, itemDistance))
                  );
               }
            }
         }

         for (sg.LootOpponentState opponent : this.opponentStates) {
            double opponentDeltaX = opponent.pos().x() - position.x;
            double opponentDeltaZ = opponent.pos().z() - position.z;
            double opponentDistance = Math.hypot(opponentDeltaX, opponentDeltaZ);
            if (!(opponentDistance < GLANCE_OPPONENT_MIN_DISTANCE) && !(opponentDistance > GLANCE_OPPONENT_MAX_DISTANCE)) {
               double opponentWeight = GLANCE_OPPONENT_WEIGHT / opponentDistance;
               if (opponentWeight > bestWeight) {
                  bestWeight = opponentWeight;
                  glanceYaw = (float)Math.toDegrees(Math.atan2(-opponentDeltaX, opponentDeltaZ));
                  glancePitch = (float)(
                     -Math.toDegrees(Math.atan2(opponent.pos().y() + GLANCE_OPPONENT_Y_OFFSET - eyeY, opponentDistance))
                  );
               }
            }
         }

         if (!Float.isNaN(glanceYaw)
            && !MoveGeom.glanceRoom(
               this.voxels,
               position.x,
               position.y,
               position.z,
               pathYaw,
               Math.signum(MoveGeom.wrapDegrees(glanceYaw - pathYaw)),
               goalDistance
            )) {
            glanceYaw = Float.NaN;
         }
      }

      boolean wasGlancing = this.humanGlance.active();
      float[] glanceRotation = this.humanGlance
         .step(
            this.tickCount,
            pathYaw,
            canStartGlance,
            canKeepGlance,
            glanceYaw,
            glancePitch
         );
      if (glanceRotation != null && !wasGlancing) {
         sg.MovementTraceRecorder.appendMark("glance " + Math.round(MoveGeom.wrapDegrees(glanceRotation[0] - pathYaw)));
      }

      return glanceRotation;
   }

   private String describeMovementMode() {
      String mode;
      if (this.directGoal != null) {
         mode = DIRECT_MODE_TEXT;
      } else if (this.bridgeDriveActive) {
         mode = BRIDGE_MODE_TEXT;
      } else if (this.panicDriveActive) {
         mode = PANIC_MODE_TEXT;
      } else if (this.tickCount < this.sidestepUntilTick) {
         mode = SIDESTEP_MODE_TEXT;
      } else if (this.tickCount < this.trappedEscapeUntilTick) {
         mode = ESCAPE_MODE_TEXT;
      } else if (this.jumpGrabTargetId >= 0) {
         mode = JUMP_GRAB_MODE_TEXT;
      } else if (this.diveTargetId >= 0) {
         mode = "dive" + this.diveTicks;
      } else {
         mode = this.describePathMode();
      }

      if (this.carrotGoal != null) {
         mode = mode + "+carrot";
      }

      if (this.activeGoal != null) {
         mode = mode + "@" + this.activeGoal.getX() + "," + this.activeGoal.getY() + "," + this.activeGoal.getZ();
      }

      return mode;
   }

   private void clearThrowFreezeInputs() {
      try {
         if (this.baritone == null) {
            return;
         }

         if (this.isPathingOrCalculating()) {
            this.cancelPath(THROW_PATH_STOP_REASON);
         }

         this.baritone.getInputOverrideHandler().clearAllKeys();
      } catch (Throwable throwFreezeInputReleaseFailure) {
      }
   }

   private void handleMissingPath(sg.LootPlan plan, BlockPos goal) {
      double goalDistance = Math.hypot(
         goal.getX() + NO_PATH_GOAL_CENTER_X - MinecraftAccess.mc.player.getX(), goal.getZ() + NO_PATH_GOAL_CENTER_Z - MinecraftAccess.mc.player.getZ()
      );
      if (!this.isPathing() && !(goalDistance < NO_PATH_MIN_GOAL_DISTANCE)) {
         if (++this.noPathTicks >= 20) {
            this.noPathTicks = 0;
            this.goalRepathThrottle.reset();
            if (!this.isPathStartWalkable()) {
               sg.MovementTraceRecorder.appendMark(NO_PATH_INVALID_START_TRACE);
            } else if (plan.kind() != sg.LootPlan.Kind.EVADE && plan.targetId() >= 0) {
               if (!NO_PATH_SKIP_FIDGET_REASON.equals(plan.why())) {
                  this.lootingBrain.blockItem(plan.targetId(), this.tickCount, 300);
                  sg.MovementTraceRecorder.appendMark("no-path block " + plan.targetId());
               }
            } else {
               this.lootingBrain.clearNavigationPoints();
               sg.MovementTraceRecorder.appendMark(NO_PATH_EVADE_TRACE);
            }
         }
      } else {
         this.noPathTicks = 0;
      }
   }

   private void applyBaritoneSettings() {
      Settings settings = BaritoneAPI.getSettings();
      if (settings != null) {
         this.baritoneSettingsScope.applyMovementProfile(settings, this.module.getWalkOnMagma().getValue().booleanValue());
         this.baritoneSettingsScope
            .setScopedValue(
               settings.forceSprint,
               Boolean.valueOf(this.currentPlan != null && this.currentPlan.kind() == sg.LootPlan.Kind.EVADE)
            );
         float effectiveHealth = MinecraftAccess.mc.player == null
            ? DEFAULT_EFFECTIVE_HEALTH
            : MinecraftAccess.mc.player.getHealth() + MinecraftAccess.mc.player.getAbsorptionAmount();
         int maxSafeFallHeight = effectiveHealth > FALL_HEIGHT_SIX_HEALTH
            ? 6
            : (effectiveHealth > FALL_HEIGHT_FIVE_HEALTH ? 5 : (effectiveHealth > FALL_HEIGHT_FOUR_HEALTH ? 4 : 3));
         if (this.currentPlan != null && this.currentPlan.kind() == sg.LootPlan.Kind.GOTO && this.currentPlan.targetId() < 0) {
            maxSafeFallHeight = 2;
         }

         this.baritoneSettingsScope.setScopedValue(settings.maxFallHeightNoWater, maxSafeFallHeight);
      }
   }

   private void processPickupEvents(List<sg.LootCandidate> candidates) {
      int playerEntityId = MinecraftAccess.mc.player.getId();

      int[] pickupEvent;
      while ((pickupEvent = this.pickupEvents.poll()) != null) {
         this.receivedPickupPackets = true;
         if (pickupEvent[1] == playerEntityId) {
            if (this.countedPickedEntityIds.add(pickupEvent[0])) {
               this.pickedItemCount++;
               this.lootingBrain.onItemPicked(pickupEvent[0]);
               sg.MovementTraceRecorder.appendMark("picked " + pickupEvent[0]);
            }
         } else {
            this.lootingBrain.onItemLost(pickupEvent[0]);
         }
      }

      if (this.countedPickedEntityIds.size() > 512) {
         this.countedPickedEntityIds.clear();
      }

      Map<Integer, Double> currentDistances = new HashMap<>();
      Vec3 playerPosition = MinecraftAccess.mc.player.position();

      for (sg.LootCandidate candidate : candidates) {
         currentDistances.put(
            candidate.id(),
            Math.hypot(candidate.pos().x() - playerPosition.x, candidate.pos().z() - playerPosition.z)
         );
      }

      for (Entry<Integer, Double> previousCandidate : this.previousCandidateDistances.entrySet()) {
         if (!currentDistances.containsKey(previousCandidate.getKey())
            && !this.receivedPickupPackets
            && previousCandidate.getValue() <= FALLBACK_PICKUP_MAX_DISTANCE
            && this.countedPickedEntityIds.add(previousCandidate.getKey())) {
            this.pickedItemCount++;
            this.lootingBrain.onItemPicked(previousCandidate.getKey());
            sg.MovementTraceRecorder.appendMark("picked " + previousCandidate.getKey());
         }
      }

      this.previousCandidateDistances.clear();
      this.previousCandidateDistances.putAll(currentDistances);
   }
}
