package sg;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;

public final class AdaptiveLootPlanner implements sg.LootPlanningPolicy {
   private final sg.LootPlanningParameters parameters;
   private final Random random;
   private final Map<Integer, Long> firstSeenTickByItem = new HashMap<>();
   private final Map<Integer, Double> initialDistanceByItem = new HashMap<>();
   private final Map<Integer, Long> blockedUntilByItem = new HashMap<>();
   private final Map<Integer, Long> noPickupUntilByItem = new HashMap<>();
   private final Map<Integer, Long> hostileUntilByOpponent = new HashMap<>();
   private final Map<Integer, Long> abandonedAtByItem = new HashMap<>();
   private long lastTargetSwitchTick;
   private final Map<Integer, Long> lastSeenTickByItem;
   private final Map<Integer, Long> interceptionTickByItem;
   private long missingTargetSinceTick;
   private static final int intValue8 = 4;
   private static final int intValue15 = 12;
   private static final int intValue3 = 20;
   private final Map<Integer, sg.LootCandidate> rememberedCandidates;
   private List<sg.LootCandidate> effectiveCandidates;
   static final boolean NEIGHBOR_HOLD_ENABLED = !sg.AdaptiveLootPlanner.NEIGHBOR_HOLD_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.NEIGHBOR_HOLD_PROPERTY));
   private final Map<Integer, sg.AdaptiveLootPlanner.OpponentIntent> opponentIntents;
   private long attentionCacheTick;
   private final Map<Integer, Double> currentContestProbabilities;
   private final Map<Integer, Double> smoothedContestProbabilities;
   private static final double Й必 = 0.6;
   private static final double Й0 = 0.15;
   private double contestCalibration;
   private static final double Йу = 0.3;
   private static final double Й3 = 4.0;
   private static final double ЙП = 0.12;
   private final Map<Integer, Double> predictedSuccessByItem;
   private final Map<Integer, Long> missingPredictionSinceTickByItem;
   private final Map<Integer, double[]> lastPredictionStateByItem;
   private int calibrationWins;
   private int calibrationLosses;
   private int targetItemId;
   private sg.PlanningVector3 waitOffset;
   private long targetCommittedAtTick;
   private long landingWaitSinceTick;
   private int playerExitCost;
   private long lastFidgetTick;
   private long pickupAttemptSinceTick;
   private final Map<Integer, Long> threatHoldUntilByOpponent;
   private boolean retreatingForHealth;
   private long attackedEvadeHoldUntilTick;
   private sg.PlanningVector3 evadePoint;
   private long evadePointCreatedAtTick;
   private final ArrayDeque<long[]> hitTickHistory;
   private final ArrayDeque<sg.PlanningVector3> hitPositionHistory;
   private sg.PlanningVector3 smoothedLandingCenter;
   private long landingCenterUpdatedAtTick;
   private final List<sg.AdaptiveLootPlanner.DangerZone> dangerZones;
   private sg.PlanningVector3 zoneFleePoint;
   private long zoneFleeUntilTick;
   private final ArrayDeque<double[]> healthHistory;
   private boolean zoneGrabActive;
   static final boolean ZONE_GRAB_ENABLED = !sg.AdaptiveLootPlanner.ZONE_GRAB_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.ZONE_GRAB_PROPERTY));
   private int detourItemId;
   private long detourPickupSinceTick;
   private static final int intValue6 = 6;
   static final double Йэ = 3.0;
   static final double Й1 = 14.0;
   static final double ЙО = 4.0;
   static final double Йз = 3.0;
   static final double ЙС = 1.15;
   static final boolean CLOSE_SWITCH_ENABLED = !Boolean.getBoolean(sg.AdaptiveLootPlanner.NO_CLOSE_SWITCH_PROPERTY);
   private static final double LYING_SURVIVAL_TICKS = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.LYING_SURVIVAL_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_LYING_SURVIVAL_PROPERTY_VALUE));
   public static final double CONTEST_GAMMA = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.CONTEST_GAMMA_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_CONTEST_GAMMA_PROPERTY_VALUE));
   private static final int intValue4 = 18;
   private static final int intValue14 = 25;
   public static final boolean FOV_TIME_PENALTY_ENABLED = !sg.AdaptiveLootPlanner.FOV_TIME_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.FOV_TIME_PROPERTY));
   private static final double FOV_SIDE_TICKS = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.FOV_SIDE_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_FOV_SIDE_PROPERTY_VALUE));
   private static final double FOV_BACK_TICKS = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.FOV_BACK_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_FOV_BACK_PROPERTY_VALUE));
   private static final double FOV_BACK_VALUE_FACTOR = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.FOV_BACK_VALUE_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_FOV_BACK_VALUE_PROPERTY_VALUE));
   public static final boolean PACE_CALIBRATION_ENABLED = !sg.AdaptiveLootPlanner.PACE_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.PACE_PROPERTY));
   private static final double ЙШ = 0.12;
   private static final double Йд = 0.1;
   private static final int intValue10 = 20;
   private static final double нч = 0.15;
   private static final double PACE_FLOOR = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.PACE_FLOOR_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_PACE_FLOOR_PROPERTY_VALUE));
   private double measuredPace;
   private int paceSamples;
   private long previousPaceTick;
   private double currentBaseSpeed;
   private static final double н西 = 7.5;
   private static final double SWIM_TICKS_PER_BLOCK = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.SWIM_TICKS_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_SWIM_TICKS_PROPERTY_VALUE));
   private static final double нн = 0.5;
   private static final int гч = 3;
   static final int гЬ = 10;
   private static final int гБ = 3;
   private static final double нк = 1.0;
   private int reactionLatencyTicks;
   private sg.LootReachability reachability;
   private int dryRouteAvoidanceTicks;
   private double movementSpeedFactor;
   public int detourCount;
   private int consecutiveEvasionTicks;
   private long evasionCooldownUntilTick;
   private static final int гк = 60;
   private static final int гр = 100;
   private static final int гй = 30;
   private static final int гв = 45;
   private static final int гФ = 12;
   public static final boolean STAND_GRAB_ENABLED = !sg.AdaptiveLootPlanner.STAND_GRAB_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.STAND_GRAB_PROPERTY));
   private static final int STAND_GRAB_TICKS = Integer.getInteger(sg.AdaptiveLootPlanner.STAND_GRAB_TICKS_PROPERTY, 25);
   private static final double нй = 2.0;
   private static final int гж = 20;
   private final Map<Integer, Long> closingThreatUntilByOpponent;
   private sg.PlanningVector3 previousPlayerPosition;
   private sg.PlanningVector3 movementHeading;
   private Consumer<String> diagnosticSink;
   private final StringBuilder currentDiagnosticEvents;
   private List<sg.AdaptiveLootPlanner.ScoredCandidate> scoredCandidates;
   private final int[] rejectedCounts;
   private static final String[] REJECTION_LABELS = new String[]{
      sg.AdaptiveLootPlanner.REACTION_REJECTION_LABEL,
      sg.AdaptiveLootPlanner.NO_PICKUP_REJECTION_LABEL,
      sg.AdaptiveLootPlanner.BLOCKED_REJECTION_LABEL,
      sg.AdaptiveLootPlanner.NO_LANDING_REJECTION_LABEL,
      sg.AdaptiveLootPlanner.FLEE_REJECTION_LABEL,
      sg.AdaptiveLootPlanner.NO_EXIT_REJECTION_LABEL
   };
   private static final int гI = 0;
   private static final int гК = 1;
   private static final int г4 = 2;
   private static final int гц = 3;
   private static final int га = 4;
   private static final int го = 5;
   private int diagnosticCandidateLimit;
   private final StringBuilder pendingDiagnosticEvents;
   private boolean diagnosticCaptureActive;
   private final double initialRandomAngle;
   private sg.LootPlan lastPlan;
   public int targetSwitchCount;
   public int evasionCount;
   public static final double RIVAL_APPROACH_FACTOR = Double.parseDouble(System.getProperty(sg.AdaptiveLootPlanner.RIVAL_APPROACH_PROPERTY, sg.AdaptiveLootPlanner.DEFAULT_RIVAL_APPROACH_PROPERTY_VALUE));
   private static final int[] WIDE_EVADE_ANGLE_OFFSETS = new int[]{0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5};
   private static final int[] NARROW_EVADE_ANGLE_OFFSETS = new int[]{0, 1, -1, 2, -2, 3, -3};
   private static final int г6 = 100;
   private static final int гг = 100;
   private static final double нш = 0.25;
   public static final boolean CHASER_FLEE_ENABLED = !sg.AdaptiveLootPlanner.CHASER_FLEE_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.CHASER_FLEE_PROPERTY));
   private static final double нж = 2.0;
   private static final double нI = 20.0;
   public static final boolean FAST_EVADE_ENABLED = !sg.AdaptiveLootPlanner.FAST_EVADE_DISABLED_VALUE.equals(System.getProperty(sg.AdaptiveLootPlanner.FAST_EVADE_PROPERTY));
   public static final double нК = 0.6;
   private List<sg.LootOpponentState> hostileOpponents;
   static final double н4 = 6.0;
   static final double нц = 0.2;
   private sg.PlanningVector3 standbyPoint;
   private long standbyPointCreatedAtTick;
   private long standbyPauseUntilTick;
   private static final double SET_CALIBRATION_MIN = 0.3;
   private static final double SET_CALIBRATION_MAX = 4.0;
   private static final double UPDATE_CALIBRATION_MIN = 0.3;
   private static final double UPDATE_CALIBRATION_MAX = 4.0;
   private static final double CALIBRATION_LEARNING_RATE = 0.24;
   private static final double CALIBRATION_WIN_THRESHOLD = 0.5;
   private static final String CALIBRATION_DIAGNOSTIC_FORMAT = "calib %d c=%.2f o=%.0f k=%.2f";
   private static final long MISSING_PREDICTION_GRACE_TICKS = 12L;
   private static final double MAX_CALIBRATION_LOSS_DISTANCE = 24.0;
   private static final double MAX_CALIBRATION_LOSS_READY_TICKS = 2.0;
   private static final long INITIAL_TARGET_SWITCH_TICK = -100000L;
   private static final long INITIAL_MISSING_TARGET_TICK = -1L;
   private static final long INITIAL_ATTENTION_CACHE_TICK = Long.MIN_VALUE;
   private static final long INITIAL_LANDING_WAIT_TICK = -1L;
   private static final long INITIAL_FIDGET_TICK = -100000L;
   private static final long INITIAL_PICKUP_ATTEMPT_TICK = -1L;
   private static final long INITIAL_ATTACKED_HOLD_TICK = -1L;
   private static final long INITIAL_EVADE_POINT_TICK = -1L;
   private static final long INITIAL_LANDING_CENTER_TICK = -100000L;
   private static final long INITIAL_ZONE_FLEE_TICK = -1L;
   private static final long INITIAL_DETOUR_PICKUP_TICK = -1L;
   private static final double INITIAL_MEASURED_PACE = -1.0;
   private static final long INITIAL_PACE_TICK = -4611686018427387904L;
   private static final double DEFAULT_BASE_SPEED = 0.28;
   private static final long INITIAL_EVASION_COOLDOWN_TICK = -1L;
   private static final long INITIAL_STANDBY_POINT_TICK = -100000L;
   private static final long INITIAL_STANDBY_PAUSE_TICK = -1L;
   private static final double INITIAL_RANDOM_ANGLE_HALF_TURN = Math.PI;
   private static final double INITIAL_RANDOM_ANGLE_TURN_FACTOR = 2.0;
   private static final String POLICY_NAME = "smart";
   private static final long PICKED_LANDING_WAIT_RESET_TICK = -1L;
   private static final long LOST_LANDING_WAIT_RESET_TICK = -1L;
   private static final long BLOCKED_LANDING_WAIT_RESET_TICK = -1L;
   private static final long ATTACK_HOSTILITY_TICKS = 600L;
   private static final long HIT_HISTORY_WINDOW_TICKS = 100L;
   private static final long MIN_NEARBY_HITS_FOR_ZONE = 3L;
   private static final double DANGER_ZONE_RADIUS = 4.0;
   private static final long DANGER_ZONE_LIFETIME_TICKS = 400L;
   private static final long ATTACK_ZONE_FLEE_TICKS = 100L;
   private static final String PLAYER_DIAGNOSTIC_FORMAT = " me=%.2f,%.2f,%.2f v=%.3f sp=%.3f hp=%.0f";
   private static final String DRY_ROUTE_DIAGNOSTIC_FORMAT = " ws=%d/%.2f";
   private static final String HEADING_DIAGNOSTIC_FORMAT = " hd=%.0f";
   private static final String ITEMS_DIAGNOSTIC_LABEL = " items=";
   private static final String REJECTIONS_DIAGNOSTIC_LABEL = " skip=";
   private static final String REJECTION_DIAGNOSTIC_SEPARATOR = ",";
   private static final String RIVALS_DIAGNOSTIC_LABEL = " rivals=";
   private static final String RIVAL_DIAGNOSTIC_SEPARATOR = " | ";
   private static final String TARGET_DIAGNOSTIC_LABEL = " tgt=";
   private static final String ETA_DIAGNOSTIC_LABEL = " eta=";
   private static final String PLAN_POINT_DIAGNOSTIC_FORMAT = " pt=%.2f,%.2f,%.2f";
   private static final String PLAN_DIAGNOSTIC_LABEL = " | plan=";
   private static final String TARGET_AGE_DIAGNOSTIC_LABEL = " age=";
   private static final String DETOUR_DIAGNOSTIC_LABEL = " det=";
   private static final String SWITCH_COUNT_DIAGNOSTIC_LABEL = " sw=";
   private static final String EVADE_COUNT_DIAGNOSTIC_LABEL = " ev=";
   private static final String ZONE_COUNT_DIAGNOSTIC_LABEL = " zones=";
   private static final String CALIBRATION_COUNTS_DIAGNOSTIC_FORMAT = " k=%.2f w=%d l=%d";
   private static final String EVENTS_DIAGNOSTIC_SEPARATOR = " |";
   private static final String CANDIDATES_DIAGNOSTIC_LABEL = " | cands=";
   private static final String CANDIDATE_DIAGNOSTIC_FORMAT = "d=%.1f,dy=%+.1f,rdy=%d,arr=%d,pick=%d,con=%.2f,val=%.2f,rate=%.4f";
   private static final String HEADING_COSINE_DIAGNOSTIC_FORMAT = ",cos=%.2f";
   private static final String CANDIDATE_FLAGS_DIAGNOSTIC_LABEL = ",fl=";
   private static final String AIRBORNE_CANDIDATE_DIAGNOSTIC_FLAG = ",air";
   private static final long MEMORY_PRUNE_TICK_MASK = 63L;
   private static final double MIN_PACE_SAMPLE_DISTANCE = 0.12;
   private static final double PACE_PREVIOUS_SAMPLE_FACTOR = 0.9;
   private static final double PACE_CURRENT_SAMPLE_FACTOR = 0.1;
   private static final double MIN_HEADING_SPEED = 0.1;
   private static final double HEALTH_HISTORY_WINDOW_TICKS = 100.0;
   private static final double BLEEDING_FLEE_HEALTH_FRACTION = 0.25;
   private static final String BLEEDING_FLEE_DIAGNOSTIC_FORMAT = "bleeding flee %.0f";
   private static final long BLEEDING_FLEE_TICKS = 100L;
   private static final double LANDING_CENTER_X_SMOOTHING = 0.05;
   private static final double LANDING_CENTER_Y_SMOOTHING = 0.05;
   private static final double LANDING_CENTER_Z_SMOOTHING = 0.05;
   private static final double ZONE_FLEE_ARRIVAL_DISTANCE = 2.0;
   private static final double ZONE_CENTER_AWAY_DIRECTION_DISTANCE = 0.5;
   private static final double ZONE_LOOT_BIAS_X_FACTOR = 0.6;
   private static final double ZONE_LOOT_BIAS_Z_FACTOR = 0.6;
   private static final double MIN_ZONE_DIRECTION_LENGTH = 1.0E-6;
   private static final double ZONE_FLEE_DISTANCE = 8.0;
   private static final long ZONE_FLEE_LANDING_WAIT_RESET_TICK = -1L;
   private static final String ZONE_FLEE_REASON = "flee zone";
   private static final long PLAN_HIT_HISTORY_WINDOW_TICKS = 100L;
   private static final String KNOCK_EDGE_DIAGNOSTIC_FLAG = "knock edge";
   private static final float TAP_IGNORE_MIN_HEALTH_FRACTION = 0.4F;
   private static final double MIN_THREAT_CLOSING_SPEED = 0.05;
   private static final long CLOSING_THREAT_HOLD_TICKS = 20L;
   private static final String TAP_IGNORED_DIAGNOSTIC_FLAG = "tap-ignored";
   private static final double FAST_CHASER_SPEED_FRACTION = 0.95;
   private static final long FUTILE_EVADE_COOLDOWN_TICKS = 100L;
   private static final String FUTILE_EVADE_DIAGNOSTIC_FLAG = "futile";
   private static final String GRAB_FIRST_DIAGNOSTIC_FLAG = "grab first";
   private static final String RETREATING_DIAGNOSTIC_FLAG = " retreating";
   private static final long ESCAPE_LOOT_LANDING_WAIT_RESET_TICK = -1L;
   private static final String ESCAPE_LOOT_REASON = "loot away";
   private static final long EVADE_LANDING_WAIT_RESET_TICK = -1L;
   private static final long EVADE_POINT_REUSE_TICKS = 40L;
   private static final double EVADE_POINT_REUSE_MIN_DISTANCE = 1.5;
   private static final double UNBOUNDED_PREVIOUS_GOAL_KNOCK_RADIUS = Double.MAX_VALUE;
   private static final double PREVIOUS_GOAL_REUSE_MIN_DISTANCE = 2.0;
   private static final double PREVIOUS_GOAL_REUSE_MIN_COSINE = 0.2;
   private static final double HEALTH_RETREAT_DISTANCE_FACTOR = 2.5;
   private static final String HEALTH_RETREAT_REASON = "retreat hp";
   private static final String EVADE_REASON = "evade";
   private static final String LANDING_REASON_FRAGMENT = "landing";
   private static final String WAIT_REASON_FRAGMENT = "wait";
   private static final String FIDGET_REASON_FRAGMENT = "fidget";
   private static final String UNSCORED_TARGET_DIAGNOSTIC_SUFFIX = " unscored";
   private static final String ABSENT_TARGET_DIAGNOSTIC_SUFFIX = " absent";
   private static final String HOLD_REASON_PREFIX = "hold ";
   private static final long MISSING_TARGET_RESET_TICK = -1L;
   private static final long NO_CANDIDATES_LANDING_WAIT_RESET_TICK = -1L;
   private static final double MIN_CURRENT_TARGET_TURN_DISTANCE = 0.5;
   private static final double MIN_BEST_TARGET_TURN_DISTANCE = 0.5;
   private static final double MIN_SWITCH_DIRECTION_COSINE = -1.0;
   private static final double SWITCH_TURN_HYSTERESIS_FACTOR = 0.4;
   private static final double SWITCH_HALF_TURN_DEGREES = 180.0;
   private static final double SWITCH_PICKUP_TIME_HYSTERESIS_FACTOR = 0.4;
   private static final double SWITCH_PICKUP_TIME_SCALE_TICKS = 60.0;
   private static final double MIN_AIRBORNE_SWITCH_RATE_FACTOR = 2.0;
   private static final double NEAR_COMMITTED_TARGET_DISTANCE = 2.5;
   private static final double MIN_COMMITTED_TARGET_CONTEST_PROBABILITY = 0.15;
   private static final double CLOSE_SWITCH_RATE_FACTOR = 1.15;
   private static final String SWITCH_DIAGNOSTIC_FORMAT = "cur=%d r=%.4f best=%d r=%.4f need=%.2f turn=%.0f%s%s%s%s%s";
   private static final String BETTER_TARGET_DIAGNOSTIC_SUFFIX = " better";
   private static final String YOUNG_TARGET_DIAGNOSTIC_SUFFIX = " young";
   private static final String SWITCH_COOLING_DIAGNOSTIC_SUFFIX = " cooling";
   private static final String COMMITTED_TARGET_DIAGNOSTIC_SUFFIX = " mine";
   private static final String CLOSE_TARGET_DIAGNOSTIC_SUFFIX = " close";
   private static final double COMMIT_OVERRIDE_RATE_FACTOR = 2.0;
   private static final long TARGET_SWITCH_LANDING_WAIT_RESET_TICK = -1L;
   private static final long TARGET_SWITCH_PICKUP_ATTEMPT_RESET_TICK = -1L;
   private static final long TARGET_SWITCH_FIDGET_RESET_TICK = -100000L;
   private static final double WAIT_OFFSET_HALF_TURN = Math.PI;
   private static final double WAIT_OFFSET_TURN_FACTOR = 2.0;
   private static final double WAIT_OFFSET_RADIUS_BASE_FACTOR = 0.5;
   private static final double NEAR_LANDING_READY_DISTANCE = 0.75;
   private static final double MIN_WAIT_LEVEL_DELTA_Y = -0.75;
   private static final double MAX_WAIT_LEVEL_DELTA_Y = 2.3;
   private static final String LANDING_DIAGNOSTIC_FORMAT = "land d=%.2f dw=%.2f dy=%+.2f rdy=%d%s";
   private static final String OFF_LEVEL_DIAGNOSTIC_SUFFIX = " !level";
   private static final double OFF_LEVEL_DIRECT_TARGET_DISTANCE = 2.5;
   private static final String OFF_LEVEL_DIRECT_TARGET_REASON = "to item";
   private static final double WAIT_POINT_ARRIVAL_DISTANCE = 1.2;
   private static final double LANDING_POINT_ARRIVAL_DISTANCE = 1.3;
   private static final double MIN_FIDGET_RADIAL_DISTANCE = 0.001;
   private static final double FIDGET_RADIUS_BASE = 0.5;
   private static final double FIDGET_RADIUS_RANGE = 0.4;
   private static final double FIDGET_MOVE_MIN_DISTANCE = 1.2;
   private static final String FIDGET_REASON = "fidget";
   private static final double READY_WAIT_OFFSET_MAX_LENGTH = 0.7;
   private static final double MIN_READY_RADIAL_DISTANCE = 0.001;
   private static final double READY_WAIT_OFFSET_LENGTH = 0.4;
   private static final String LANDING_APPROACH_REASON = "to landing";
   private static final double MIN_READY_HEIGHT_DELTA_Y = -0.75;
   private static final double MAX_READY_HEIGHT_DELTA_Y = 3.6;
   private static final String READY_DIAGNOSTIC_FORMAT = "ready d=%.2f dy=%+.2f%s";
   private static final String OFF_HEIGHT_DIAGNOSTIC_SUFFIX = " !height";
   private static final double PICKUP_BOX_X_HALF_EXTENT = 1.15;
   private static final double PICKUP_BOX_Z_HALF_EXTENT = 1.15;
   private static final double MIN_PICKUP_BOX_DELTA_Y = -0.7;
   private static final double MAX_PICKUP_BOX_DELTA_Y = 2.2;
   private static final double JUMP_GRAB_BOX_X_HALF_EXTENT = 1.15;
   private static final double JUMP_GRAB_BOX_Z_HALF_EXTENT = 1.15;
   private static final double MIN_JUMP_GRAB_DELTA_Y = 2.2;
   private static final double MAX_JUMP_GRAB_DELTA_Y = 3.5;
   private static final double PICKUP_WAIT_DISTANCE = 0.45;
   private static final double PICKUP_REAPPROACH_DISTANCE = 0.45;
   private static final long PICKUP_REAPPROACH_DELAY_TICKS = 12L;
   private static final long PICKUP_REAPPROACH_END_TICKS = 40L;
   private static final String PICKUP_REAPPROACH_REASON = "approach";
   private static final long PICKUP_TIMEOUT_TICKS = 40L;
   private static final long PICKUP_TIMEOUT_BLOCK_TICKS = 400L;
   private static final long TIMED_OUT_PICKUP_RESET_TICK = -1L;
   private static final long TIMED_OUT_LANDING_WAIT_RESET_TICK = -1L;
   private static final String UNREACHABLE_REASON = "unreachable";
   private static final String PICKING_REASON = "picking";
   private static final long APPROACH_PICKUP_ATTEMPT_RESET_TICK = -1L;
   private static final long APPROACH_LANDING_WAIT_RESET_TICK = -1L;
   private static final String READY_ITEM_APPROACH_REASON = "to item";
   private static final double MIN_INTERCEPT_SPEED = 0.05;
   private static final double INTERCEPT_SPEED_UPPER_BOUND_FACTOR = 1.5;
   private static final double LANDING_DETOUR_MIN_VALUE_TICKS = 4.0;
   private static final double LANDING_DETOUR_MIN_VALUE_RATE = 0.15;
   private static final long NEW_LANDING_DETOUR_PICKUP_RESET_TICK = -1L;
   private static final double LANDING_DETOUR_PICKUP_DISTANCE = 0.45;
   private static final long LANDING_DETOUR_PICKUP_TIMEOUT_TICKS = 15L;
   private static final long LANDING_DETOUR_BLOCK_TICKS = 400L;
   private static final long FAR_LANDING_DETOUR_PICKUP_RESET_TICK = -1L;
   private static final String LANDING_DETOUR_REASON = "detour";
   private static final double GRAB_DETOUR_MIN_TARGET_DISTANCE = 1.5;
   private static final double GRAB_DETOUR_MIN_DELTA_Y = -0.75;
   private static final double GRAB_DETOUR_MAX_DELTA_Y = 2.3;
   private static final double EXISTING_GRAB_DETOUR_MIN_CONTEST = 0.1;
   private static final double NEW_GRAB_DETOUR_MIN_CONTEST = 0.2;
   private static final long NEW_GRAB_DETOUR_PICKUP_RESET_TICK = -1L;
   private static final double GRAB_DETOUR_PICKUP_DISTANCE = 0.45;
   private static final long GRAB_DETOUR_PICKUP_TIMEOUT_TICKS = 15L;
   private static final long GRAB_DETOUR_BLOCK_TICKS = 400L;
   private static final long FAR_GRAB_DETOUR_PICKUP_RESET_TICK = -1L;
   private static final String GRAB_DETOUR_REASON = "grab";
   private static final double NEAR_ESCAPE_LOOT_MIN_COSINE = -0.5;
   private static final double FAR_ESCAPE_LOOT_MIN_COSINE = 0.3;
   private static final double NEAR_ESCAPE_LOOT_OPPONENT_RADIUS = 2.5;
   private static final double ESCAPE_LOOT_SWITCH_RATE_FACTOR = 1.5;
   private static final double NEAR_BLOCKED_ITEM_DISTANCE = 2.0;
   private static final double ZONE_VALUE_FACTOR = 0.4;
   private static final String ZONE_SCORE_FLAG = "zone ";
   private static final double SCORE_CLOSING_REACTION_THRESHOLD = 0.12;
   private static final double SCORE_INTENT_MIN_SEPARATION = 3.0;
   private static final double SCORE_INTENT_MAX_CLOSING_SPEED = 0.12;
   private static final String INTENT_SCORE_FLAG_FRAGMENT = "intent";
   private static final String INTENT_SCORE_FLAG = "intent ";
   private static final double CONTEST_GAMMA_APPLY_THRESHOLD = 0.999;
   private static final double KNOCK_RISK_VALUE_FACTOR = 0.2;
   private static final String KNOCK_SCORE_FLAG = "knock ";
   private static final double HOSTILE_SCORE_RADIUS = 2.5;
   private static final double HOSTILE_VALUE_FACTOR = 0.3;
   private static final String HOSTILE_SCORE_FLAG = "hostile ";
   private static final double SURVIVAL_FLAG_THRESHOLD = 0.9;
   private static final String SURVIVAL_SCORE_FLAG_FORMAT = "surv%.2f ";
   private static final double CHAIN_VALUE_CAP_FACTOR = 2.0;
   private static final double MIN_SCORE_TIME_TICKS = 4.0;
   private static final String EXIT_SCORE_FLAG = "exit";
   private static final double MIN_FOV_PENALTY_DISTANCE = 1.5;
   private static final double FOV_SIDE_COSINE_THRESHOLD = 0.34;
   private static final String FOV_SCORE_FLAG = "fov ";
   private static final double FOV_BACK_COSINE_THRESHOLD = -0.34;
   private static final String BACK_SCORE_FLAG = "back ";
   private static final double MIN_FOV_SCORE_TIME_TICKS = 4.0;
   private static final double MAX_LOOKAHEAD_DISTANCE = 14.0;
   private static final double MIN_LOOKAHEAD_SCORE_TIME_TICKS = 4.0;
   private static final String LOOKAHEAD_SCORE_FLAG = "look ";
   private static final double RETURN_BLOCK_RATE_FACTOR = 0.5;
   private static final String RETURN_SCORE_FLAG = "ret ";
   private static final long MISSING_LAST_SEEN_AGE = Long.MAX_VALUE;
   private static final double READY_GRAB_DISTANCE = 2.0;
   private static final double STAND_GRAB_DISTANCE = 2.0;
   private static final int IDLE_WAIT_REMAINING_TICKS = Integer.MAX_VALUE;
   private static final int UNTARGETED_WAIT_REMAINING_TICKS = Integer.MAX_VALUE;
   private static final double MIN_SEGMENT_LENGTH_SQUARED = 1.0E-9;
   private static final double MIN_EFFECTIVE_PLAYER_SPEED = 0.15;
   private static final double MAX_CLOSE_ITEM_VERTICAL_DISTANCE = 1.5;
   private static final double MAX_CLOSE_ITEM_RADIUS = 4.0;
   private static final double MIN_CLOSE_ITEM_RADIUS = 3.0;
   private static final double CLOSE_ITEM_SPEED_LOOKAHEAD_TICKS = 14.0;
   private static final double CLOSE_ITEM_INITIAL_RADIUS_EXTENSION = 3.0;
   private static final double MIN_TRAVEL_SPEED = 0.05;
   private static final double MIN_WATER_ROUTE_DISTANCE = 0.5;
   private static final double UPWARD_TRAVEL_TICKS_PER_BLOCK = 7.5;
   private static final double DOWNWARD_TRAVEL_HEIGHT_THRESHOLD = -0.5;
   private static final double DOWNWARD_TRAVEL_TICKS_PER_BLOCK = 0.5;
   private static final double MIN_WORLD_COST_SPEED = 0.05;
   private static final double WORLD_COST_ANALYTIC_CAP_FACTOR = 2.5;
   private static final double WORLD_COST_ANALYTIC_CAP_PADDING = 10.0;
   private static final double MIN_START_PENALTY_SPEED = 0.1;
   private static final double START_MOVEMENT_PENALTY_TICKS = 3.0;
   private static final double MIN_TURN_PENALTY_SPEED = 0.1;
   private static final double MIN_TURN_PENALTY_DISTANCE = 0.5;
   private static final double MIN_TRAVEL_HEADING_COSINE = -1.0;
   private static final double TRAVEL_TURN_HALF_CIRCLE = Math.PI;
   private static final double ATTENTION_CLOSING_REACTION_THRESHOLD = 0.12;
   private static final double ATTENTION_INTENT_MIN_SEPARATION = 3.0;
   private static final double ATTENTION_INTENT_MAX_CLOSING_SPEED = 0.12;
   private static final double MIN_ATTENTION_NORMALIZER = 1.0E-9;
   private static final double CONTEST_DROP_SMOOTHING = 0.6;
   private static final double CONTEST_RISE_SMOOTHING = 0.15;
   private static final double MIN_OPPONENT_INTENT_SPEED = 0.15;
   private static final double MAX_OPPONENT_INTENT_DISTANCE = 20.0;
   private static final double MIN_OPPONENT_INTENT_HEADING_COSINE = 0.94;
   private static final double OPPONENT_INTENT_DISTANCE_OFFSET = 4.0;
   private static final double ATTACKED_EVADE_RADIUS_FACTOR = 1.5;
   private static final long STRONG_HOSTILITY_REMAINING_TICKS = 400L;
   private static final double STRONG_THREAT_OUTER_RADIUS_FACTOR = 1.6;
   private static final double STRONG_THREAT_CLOSING_SPEED = 0.15;
   private static final double WEAK_THREAT_INNER_RADIUS_FACTOR = 0.5;
   private static final double WEAK_THREAT_INNER_CLOSING_SPEED = 0.08;
   private static final double WEAK_THREAT_OUTER_RADIUS_FACTOR = 1.6;
   private static final double WEAK_THREAT_OUTER_CLOSING_SPEED = 0.15;
   private static final long THREAT_HYSTERESIS_TICKS = 15L;
   private static final double THREAT_HYSTERESIS_RADIUS_FACTOR = 2.0;
   private static final double MIN_AWAY_OPPONENT_DISTANCE = 0.5;
   private static final double MIN_AWAY_VECTOR_LENGTH = 1.0E-6;
   private static final double AWAY_RANDOM_HALF_TURN = Math.PI;
   private static final double AWAY_RANDOM_TURN_FACTOR = 2.0;
   private static final double AWAY_BIAS_X_FACTOR = 0.5;
   private static final double AWAY_BIAS_Z_FACTOR = 0.5;
   private static final double MIN_BIASED_AWAY_VECTOR_LENGTH = 1.0E-6;
   private static final double INITIAL_EVADE_DIRECTION_COST = Double.MAX_VALUE;
   private static final double EVADE_ANGLE_STEP_DEGREES = 30.0;
   private static final double EVADE_LANDING_MIN_DISTANCE_FACTOR = 0.6;
   private static final double UNBOUNDED_FIRST_PASS_KNOCK_RADIUS = Double.MAX_VALUE;
   private static final String FIRST_SAFE_EVADE_DIAGNOSTIC_PREFIX = "safe evade ";
   private static final String FIRST_KNOCK_RISK_EVADE_DIAGNOSTIC_PREFIX = "knock-risk evade ";
   private static final String FIRST_DRY_EVADE_DIAGNOSTIC_PREFIX = "dry evade ";
   private static final double EVADE_ARRIVAL_MIN_DISTANCE_FACTOR = 0.6;
   private static final double EVADE_TURN_STEP_COST = 2.0;
   private static final double UNBOUNDED_SECOND_PASS_KNOCK_RADIUS = Double.MAX_VALUE;
   private static final double SECOND_PASS_KNOCK_RISK_COST = 20.0;
   private static final String BEST_SAFE_EVADE_DIAGNOSTIC_PREFIX = "safe evade ";
   private static final String BEST_KNOCK_RISK_EVADE_DIAGNOSTIC_PREFIX = "knock-risk evade ";
   private static final String BEST_DRY_EVADE_DIAGNOSTIC_PREFIX = "dry evade ";
   private static final String WET_EVADE_DIAGNOSTIC_FLAG = "wet evade";
   private static final String KNOCK_EVADE_DIAGNOSTIC_FLAG = "knock evade";
   private static final double FIRST_KNOCK_PATH_SAMPLE_DISTANCE = 1.5;
   private static final double LAST_KNOCK_PATH_SAMPLE_DISTANCE = 4.5;
   private static final double KNOCK_PATH_BACKWARD_TRACE_DISTANCE = -2.0;
   private static final double KNOCK_PATH_SAMPLE_STEP = 1.5;
   private static final double INITIAL_MIN_OPPONENT_DISTANCE_GAIN = Double.MAX_VALUE;
   private static final double NO_OPPONENT_DISTANCE_GAIN = Double.MAX_VALUE;
   private static final double HOSTILE_OPPONENT_SCAN_RADIUS = 10.0;
   private static final double DEFAULT_KNOCK_RISK_RADIUS = 6.0;
   private static final double EVADE_VALIDATION_MIN_DISTANCE_FACTOR = 0.6;
   private static final long LANDING_CENTER_RETENTION_TICKS = 1200L;
   private static final String NO_STANDBY_CENTER_REASON = "idle";
   private static final double INITIAL_STANDBY_ARRIVAL_DISTANCE = 2.0;
   private static final long MIN_STANDBY_PAUSE_TICKS = 6L;
   private static final long STANDBY_POINT_REFRESH_TICKS = 200L;
   private static final double STANDBY_HALF_TURN = Math.PI;
   private static final double STANDBY_TURN_FACTOR = 2.0;
   private static final double STANDBY_RADIUS_BASE_FACTOR = 0.75;
   private static final double STANDBY_RADIUS_RANGE_FACTOR = 0.5;
   private static final double STANDBY_ZONE_RADIUS_PADDING = 2.0;
   private static final double MIN_NEW_STANDBY_POINT_DISTANCE = 2.5;
   private static final long NEW_STANDBY_PAUSE_RESET_TICK = -1L;
   private static final double NEW_STANDBY_ARRIVAL_DISTANCE = 2.0;
   private static final String STANDBY_IDLE_REASON = "standby";
   private static final String STANDBY_GOTO_REASON = "standby";
   private static final long INTERCEPTION_RETENTION_TICKS = 20L;
   private static final long LAST_SEEN_RETENTION_TICKS = 600L;
   private static final long FIRST_SEEN_RETENTION_TICKS = 6000L;
   private static final double NEARBY_HIT_POSITION_RADIUS = 4.0;
   private static final String NEIGHBOR_HOLD_DISABLED_VALUE = "false";
   private static final String NEIGHBOR_HOLD_PROPERTY = "brain.neighborHold";
   private static final String ZONE_GRAB_DISABLED_VALUE = "false";
   private static final String ZONE_GRAB_PROPERTY = "brain.zoneGrab";
   private static final String NO_CLOSE_SWITCH_PROPERTY = "brain.noCloseSwitch";
   private static final String LYING_SURVIVAL_PROPERTY = "brain.lyingSurv";
   private static final String DEFAULT_LYING_SURVIVAL_PROPERTY_VALUE = "120";
   private static final String CONTEST_GAMMA_PROPERTY = "brain.contestGamma";
   private static final String DEFAULT_CONTEST_GAMMA_PROPERTY_VALUE = "0.70";
   private static final String FOV_TIME_DISABLED_VALUE = "false";
   private static final String FOV_TIME_PROPERTY = "brain.fovTime";
   private static final String FOV_SIDE_PROPERTY = "brain.fovSide";
   private static final String DEFAULT_FOV_SIDE_PROPERTY_VALUE = "8";
   private static final String FOV_BACK_PROPERTY = "brain.fovBack";
   private static final String DEFAULT_FOV_BACK_PROPERTY_VALUE = "8";
   private static final String FOV_BACK_VALUE_PROPERTY = "brain.fovBackValue";
   private static final String DEFAULT_FOV_BACK_VALUE_PROPERTY_VALUE = "0.8";
   private static final String PACE_DISABLED_VALUE = "false";
   private static final String PACE_PROPERTY = "brain.pace";
   private static final String PACE_FLOOR_PROPERTY = "brain.paceFloor";
   private static final String DEFAULT_PACE_FLOOR_PROPERTY_VALUE = "0.6";
   private static final String SWIM_TICKS_PROPERTY = "brain.swimTicks";
   private static final String DEFAULT_SWIM_TICKS_PROPERTY_VALUE = "9";
   private static final String STAND_GRAB_DISABLED_VALUE = "false";
   private static final String STAND_GRAB_PROPERTY = "brain.standGrab";
   private static final String STAND_GRAB_TICKS_PROPERTY = "brain.standGrabTicks";
   private static final String REACTION_REJECTION_LABEL = "react";
   private static final String NO_PICKUP_REJECTION_LABEL = "nopick";
   private static final String BLOCKED_REJECTION_LABEL = "blocked";
   private static final String NO_LANDING_REJECTION_LABEL = "noland";
   private static final String FLEE_REJECTION_LABEL = "flee";
   private static final String NO_EXIT_REJECTION_LABEL = "noexit";
   private static final String RIVAL_APPROACH_PROPERTY = "brain.rivalApproach";
   private static final String DEFAULT_RIVAL_APPROACH_PROPERTY_VALUE = "1";
   private static final String CHASER_FLEE_DISABLED_VALUE = "false";
   private static final String CHASER_FLEE_PROPERTY = "brain.chaserFlee";
   private static final String FAST_EVADE_DISABLED_VALUE = "false";
   private static final String FAST_EVADE_PROPERTY = "brain.evadeFast";

   @Override
   public sg.LootPlan choosePlan(
      long nowTick,
      sg.LootPlayerState player,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents,
      sg.PlanningVector3 standbyCenter
   ) {
      if (this.diagnosticSink == null) {
         return this.choosePlanInternal(nowTick, player, items, opponents, standbyCenter);
      }

      this.currentDiagnosticEvents.setLength(0);
      this.currentDiagnosticEvents.append(this.pendingDiagnosticEvents);
      this.pendingDiagnosticEvents.setLength(0);
      this.scoredCandidates = List.of();
      Arrays.fill(this.rejectedCounts, 0);
      this.diagnosticCaptureActive = true;

      sg.LootPlan plan;
      try {
         plan = this.choosePlanInternal(
            nowTick, player, items, opponents, standbyCenter
         );
      } catch (RuntimeException planningFailure) {
         this.diagnosticSink.accept(nowTick + " ERROR " + planningFailure);
         throw planningFailure;
      } finally {
         this.diagnosticCaptureActive = false;
      }

      try {
         this.diagnosticSink.accept(this.formatDiagnostics(nowTick, player, items, opponents, plan));
      } catch (RuntimeException diagnosticFailure) {
      }

      return plan;
   }

   private void calibrateContest(int itemId, double predictedProbability, double actualOutcome) {
      this.contestCalibration = Math.max(UPDATE_CALIBRATION_MIN, Math.min(UPDATE_CALIBRATION_MAX, this.contestCalibration * Math.exp(CALIBRATION_LEARNING_RATE * (predictedProbability - actualOutcome))));
      if (actualOutcome > CALIBRATION_WIN_THRESHOLD) {
         this.calibrationWins++;
      } else {
         this.calibrationLosses++;
      }

      this.appendDiagnosticEvent(String.format(Locale.ROOT, CALIBRATION_DIAGNOSTIC_FORMAT, itemId, predictedProbability, actualOutcome, this.contestCalibration));
   }

   private int arrivalTicks(sg.LootPlayerState player, sg.PlanningVector3 point) {
      double distance = player.pos().flatDist(point);
      double travelTicks = this.travelTicks(player.pos(), point, this.effectivePlayerSpeed(player));
      double velocitySpeed = player.vel().flatLen();
      if (velocitySpeed < MIN_START_PENALTY_SPEED && distance > 1.0) {
         travelTicks += START_MOVEMENT_PENALTY_TICKS;
      }

      if (velocitySpeed > MIN_TURN_PENALTY_SPEED && distance > MIN_TURN_PENALTY_DISTANCE) {
         sg.PlanningVector3 direction = player.pos().flatDirTo(point);
         double headingCosine = (
               player.vel().x() * direction.x() + player.vel().z() * direction.z()
            )
            / velocitySpeed;
         double turnRadians = Math.acos(Math.max(MIN_TRAVEL_HEADING_COSINE, Math.min(1.0, headingCosine)));
         travelTicks += turnRadians / TRAVEL_TURN_HALF_CIRCLE * this.parameters.turnCostTicks();
      }

      return (int)Math.ceil(travelTicks);
   }

   public sg.LootPlan getLastPlan() {
      return this.lastPlan;
   }

   @Override
   public void onItemPicked(int itemId) {
      Double predictedProbability = this.predictedSuccessByItem.remove(itemId);
      this.missingPredictionSinceTickByItem.remove(itemId);
      this.lastPredictionStateByItem.remove(itemId);
      if (predictedProbability != null) {
         this.calibrateContest(itemId, predictedProbability, 1.0);
      }

      this.firstSeenTickByItem.remove(itemId);
      this.initialDistanceByItem.remove(itemId);
      this.rememberedCandidates.remove(itemId);
      if (itemId == this.targetItemId) {
         this.targetItemId = -1;
         this.landingWaitSinceTick = PICKED_LANDING_WAIT_RESET_TICK;
      }

      if (itemId == this.detourItemId) {
         this.detourItemId = -1;
      }
   }

   private boolean hasKnockRisk(sg.PlanningVector3 point, List<sg.LootOpponentState> opponents) {
      return this.hasKnockRisk(point, opponents, DEFAULT_KNOCK_RISK_RADIUS);
   }

   private boolean hasKnockRisk(sg.PlanningVector3 point, List<sg.LootOpponentState> opponents, double radius) {
      if (this.reachability != null && point != null && !opponents.isEmpty()) {
         for (sg.LootOpponentState opponent : opponents) {
            if (opponent.pos().flatDist(point) < radius
               && this.reachability.canSimulateKnockFlight(point, opponent.pos())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private sg.LootCandidate predictIntercept(long nowTick, sg.LootPlayerState player, sg.LootCandidate item) {
      if (item.moving() && item.landing() != null) {
         if (item.onGround() && item.pickupIn() <= this.arrivalTicks(player, item.pos())) {
            this.interceptionTickByItem.remove(item.id());
            return item.withPoint(item.pos(), 0);
         }

         sg.PlanningVector3[] path = item.path();
         int landTicks = item.onGround() ? 0 : item.landTicks();
         int firstPickupTick = Math.max(Math.max(1, landTicks), item.pickupIn());
         int lastPredictionTick = Math.min(path.length, this.parameters.maxAheadTicks());
         if (firstPickupTick <= lastPredictionTick) {
            Long cachedInterceptTick = this.interceptionTickByItem.get(item.id());
            if (cachedInterceptTick != null) {
               int cachedTicksAhead = (int)(cachedInterceptTick - nowTick);
               if (cachedTicksAhead >= firstPickupTick
                  && cachedTicksAhead <= lastPredictionTick
                  && this.arrivalTicks(player, path[cachedTicksAhead - 1])
                        + Math.min(Math.min(3, this.reactionLatencyTicks), cachedTicksAhead - 1)
                     <= cachedTicksAhead) {
                  return item.withPoint(
                     path[cachedTicksAhead - 1],
                     Math.max(
                        landTicks,
                        findPathArrivalTick(path, landTicks, path[cachedTicksAhead - 1])
                     )
                  );
               }
            }

            double speedUpperBound = Math.max(MIN_INTERCEPT_SPEED, this.effectivePlayerSpeed(player)) * INTERCEPT_SPEED_UPPER_BOUND_FACTOR;

            for (int pathTick = firstPickupTick;
               pathTick <= lastPredictionTick;
               pathTick++
            ) {
               sg.PlanningVector3 interceptPoint = path[pathTick - 1];
               if (!(
                     player.pos().flatDist(interceptPoint) / speedUpperBound + this.reactionLatencyTicks
                        > pathTick
                  )
                  && this.arrivalTicks(player, interceptPoint) + this.reactionLatencyTicks <= pathTick) {
                  this.interceptionTickByItem.put(item.id(), nowTick + pathTick);
                  return item.withPoint(
                     interceptPoint,
                     Math.max(landTicks, findPathArrivalTick(path, landTicks, interceptPoint))
                  );
               }
            }
         }

         this.interceptionTickByItem.remove(item.id());
         int fallbackLandTicks = Math.max(
            landTicks, findPathArrivalTick(path, landTicks, item.point())
         );
         return fallbackLandTicks == item.landTicks()
            ? item
            : item.withPoint(item.point(), fallbackLandTicks);
      } else {
         this.interceptionTickByItem.remove(item.id());
         return item;
      }
   }

   public int getDangerZoneCount() {
      return this.dangerZones.size();
   }

   private boolean playerNeedsExit(sg.LootPlayerState player) {
      return this.reachability != null && this.reachability.getExitCost(player.pos()) > 0;
   }

   private sg.LootPlan choosePlanInternal(
      long nowTick,
      sg.LootPlayerState player,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents,
      sg.PlanningVector3 standbyCenter
   ) {
      items = this.predictCandidateInterceptions(nowTick, player, items);

      for (sg.LootCandidate seenItem : items) {
         if (this.firstSeenTickByItem.putIfAbsent(seenItem.id(), nowTick) == null) {
            this.initialDistanceByItem.put(seenItem.id(), player.pos().flatDist(seenItem.point()));
         }

         this.lastSeenTickByItem.put(seenItem.id(), nowTick);
      }

      this.effectiveCandidates = this.retainMissingCandidates(nowTick, items);
      if ((nowTick & MEMORY_PRUNE_TICK_MASK) == 0L) {
         this.firstSeenTickByItem.entrySet().removeIf(seenEntry -> nowTick - seenEntry.getValue() > FIRST_SEEN_RETENTION_TICKS);
         this.initialDistanceByItem.keySet().removeIf(itemId -> !this.firstSeenTickByItem.containsKey(itemId));
         this.lastSeenTickByItem.entrySet().removeIf(lastSeenEntry -> nowTick - lastSeenEntry.getValue() > LAST_SEEN_RETENTION_TICKS);
         this.interceptionTickByItem.entrySet().removeIf(interceptionEntry -> interceptionEntry.getValue() < nowTick - INTERCEPTION_RETENTION_TICKS);
         this.blockedUntilByItem.entrySet().removeIf(blockedEntry -> blockedEntry.getValue() < nowTick);
         this.noPickupUntilByItem.entrySet().removeIf(noPickupEntry -> noPickupEntry.getValue() < nowTick);
         this.hostileUntilByOpponent.entrySet().removeIf(hostilityEntry -> hostilityEntry.getValue() < nowTick);
         this.abandonedAtByItem.entrySet().removeIf(abandonedEntry -> nowTick - abandonedEntry.getValue() > this.parameters.returnBlockTicks());
      }

      this.calibrateMissingPredictions(nowTick, player, items);
      this.playerExitCost = this.reachability == null ? 0 : Math.max(0, Math.min(400, this.reachability.getExitCost(player.pos())));
      this.currentBaseSpeed = player.speed() > 0.0 ? player.speed() : this.parameters.speed();
      if (nowTick - this.previousPaceTick == 1L && this.playerExitCost <= 0) {
         double movedDistance = player.pos().flatDist(this.previousPlayerPosition);
         if (movedDistance > MIN_PACE_SAMPLE_DISTANCE) {
            this.measuredPace = this.measuredPace < 0.0 ? movedDistance : this.measuredPace * PACE_PREVIOUS_SAMPLE_FACTOR + movedDistance * PACE_CURRENT_SAMPLE_FACTOR;
            this.paceSamples++;
         }
      }

      this.previousPaceTick = nowTick;
      this.previousPlayerPosition = player.pos();
      if (player.vel().flatLen() > MIN_HEADING_SPEED) {
         double headingSpeed = player.vel().flatLen();
         this.movementHeading = new sg.PlanningVector3(
            player.vel().x() / headingSpeed, 0.0, player.vel().z() / headingSpeed
         );
      }

      this.dangerZones.removeIf(zone -> zone.expiresAtTick < nowTick);
      this.healthHistory.addLast(new double[]{nowTick, player.hp()});

      while (!this.healthHistory.isEmpty() && nowTick - ((double[])this.healthHistory.peekFirst())[0] > HEALTH_HISTORY_WINDOW_TICKS) {
         this.healthHistory.pollFirst();
      }

      double recentHealthLoss = this.healthHistory.isEmpty() ? 0.0 : this.healthHistory.peekFirst()[1] - player.hp();
      if (CHASER_FLEE_ENABLED
         && nowTick >= this.zoneFleeUntilTick
         && recentHealthLoss >= BLEEDING_FLEE_HEALTH_FRACTION * player.maxHp()
         && !this.findNearbyHostileOpponents(nowTick, player, opponents).isEmpty()) {
         this.appendDiagnosticEvent(String.format(Locale.ROOT, BLEEDING_FLEE_DIAGNOSTIC_FORMAT, recentHealthLoss));
         this.zoneFleeUntilTick = nowTick + BLEEDING_FLEE_TICKS;
         this.zoneFleePoint = null;
         this.evadePoint = null;
         this.healthHistory.clear();
      }

      for (sg.LootCandidate airborneItem : items) {
         if (airborneItem.landing() != null && !airborneItem.onGround()) {
            sg.PlanningVector3 landingPoint = airborneItem.landing();
            this.smoothedLandingCenter = this.smoothedLandingCenter == null
               ? landingPoint
               : new sg.PlanningVector3(
                  this.smoothedLandingCenter.x() + (landingPoint.x() - this.smoothedLandingCenter.x()) * LANDING_CENTER_X_SMOOTHING,
                  this.smoothedLandingCenter.y() + (landingPoint.y() - this.smoothedLandingCenter.y()) * LANDING_CENTER_Y_SMOOTHING,
                  this.smoothedLandingCenter.z() + (landingPoint.z() - this.smoothedLandingCenter.z()) * LANDING_CENTER_Z_SMOOTHING
               );
            this.landingCenterUpdatedAtTick = nowTick;
         }
      }

      this.zoneGrabActive = ZONE_GRAB_ENABLED
         && nowTick < this.zoneFleeUntilTick
         && this.targetItemId >= 0
         && this.canGrabDuringZoneFlee(nowTick, player, items, opponents);
      if (this.zoneGrabActive) {
         this.appendDiagnosticEvent("zone grab " + this.targetItemId);
      }

      if (nowTick < this.zoneFleeUntilTick && !this.zoneGrabActive) {
         if (this.zoneFleePoint == null || player.pos().flatDist(this.zoneFleePoint) < ZONE_FLEE_ARRIVAL_DISTANCE) {
            if (this.zoneFleePoint != null) {
               this.zoneFleeUntilTick = nowTick;
            } else {
               sg.AdaptiveLootPlanner.DangerZone latestZone = this.dangerZones.isEmpty() ? null : this.dangerZones.get(this.dangerZones.size() - 1);
               sg.PlanningVector3 zoneCenter = latestZone == null
                  ? player.pos()
                  : latestZone.center;
               sg.PlanningVector3 zoneAwayDirection = zoneCenter.flatDist(player.pos()) < ZONE_CENTER_AWAY_DIRECTION_DISTANCE
                  ? this.weightedAwayDirection(player, opponents, null)
                  : zoneCenter.flatDirTo(player.pos());
               sg.PlanningVector3 lootBiasDirection = this.bestLootDirection(
                  nowTick, player, items, opponents
               );
               if (lootBiasDirection != null) {
                  double zoneDirectionX = zoneAwayDirection.x() + ZONE_LOOT_BIAS_X_FACTOR * lootBiasDirection.x();
                  double zoneDirectionZ = zoneAwayDirection.z() + ZONE_LOOT_BIAS_Z_FACTOR * lootBiasDirection.z();
                  double zoneDirectionLength = Math.sqrt(
                     zoneDirectionX * zoneDirectionX + zoneDirectionZ * zoneDirectionZ
                  );
                  if (zoneDirectionLength > MIN_ZONE_DIRECTION_LENGTH) {
                     zoneAwayDirection = new sg.PlanningVector3(
                        zoneDirectionX / zoneDirectionLength, 0.0, zoneDirectionZ / zoneDirectionLength
                     );
                  }
               }

               this.zoneFleePoint = player.pos().add(zoneAwayDirection.scale(ZONE_FLEE_DISTANCE));
            }
         }

         if (nowTick < this.zoneFleeUntilTick) {
            this.evasionCount++;
            this.targetItemId = -1;
            this.landingWaitSinceTick = ZONE_FLEE_LANDING_WAIT_RESET_TICK;
            return this.lastPlan = new sg.LootPlan(sg.LootPlan.Kind.EVADE, this.zoneFleePoint, -1, 0, ZONE_FLEE_REASON);
         }
      }

      if (this.retreatingForHealth && player.hp() >= this.parameters.recoverHp()) {
         this.retreatingForHealth = false;
      }

      if (!this.retreatingForHealth && player.hp() < this.parameters.retreatHp() && !opponents.isEmpty()) {
         this.retreatingForHealth = true;
      }

      while (!this.hitTickHistory.isEmpty() && nowTick - ((long[])this.hitTickHistory.peekFirst())[0] > PLAN_HIT_HISTORY_WINDOW_TICKS) {
         this.hitTickHistory.pollFirst();
         this.hitPositionHistory.pollFirst();
      }

      List<sg.LootOpponentState> threats = this.findImmediateThreats(nowTick, player, opponents);
      this.hostileOpponents = this.findNearbyHostileOpponents(nowTick, player, opponents);
      boolean playerHasKnockRisk = this.hasKnockRisk(player.pos(), this.hostileOpponents);
      if (playerHasKnockRisk) {
         this.appendDiagnosticEvent(KNOCK_EDGE_DIAGNOSTIC_FLAG);
      }

      if (!threats.isEmpty() && player.hp() >= player.maxHp() * TAP_IGNORE_MIN_HEALTH_FRACTION && this.hitTickHistory.size() < 3) {
         boolean hasClosingThreat = false;

         for (sg.LootOpponentState closingOpponent : threats) {
            if (closingOpponent.closingSpeed(player.pos()) > MIN_THREAT_CLOSING_SPEED) {
               this.closingThreatUntilByOpponent.put(closingOpponent.id(), nowTick + CLOSING_THREAT_HOLD_TICKS);
            }

            Long closingUntilTick = this.closingThreatUntilByOpponent.get(closingOpponent.id());
            if (closingUntilTick != null && closingUntilTick > nowTick) {
               hasClosingThreat = true;
            }
         }

         if (!hasClosingThreat && !playerHasKnockRisk) {
            this.appendDiagnosticEvent(TAP_IGNORED_DIAGNOSTIC_FLAG);
            threats = Collections.emptyList();
         }
      }

      if (threats.isEmpty() || this.retreatingForHealth) {
         this.consecutiveEvasionTicks = 0;
      } else if (nowTick < this.evasionCooldownUntilTick) {
         threats = Collections.emptyList();
      } else {
         this.consecutiveEvasionTicks++;
         boolean hasFastChaser = false;

         for (sg.LootOpponentState chaser : threats) {
            if (chaser.speed() >= this.effectivePlayerSpeed(player) * FAST_CHASER_SPEED_FRACTION) {
               hasFastChaser = true;
            }
         }

         if (!playerHasKnockRisk && (this.consecutiveEvasionTicks > 60 || hasFastChaser && this.consecutiveEvasionTicks > 30)) {
            this.evasionCooldownUntilTick = nowTick + FUTILE_EVADE_COOLDOWN_TICKS;
            this.appendDiagnosticEvent(FUTILE_EVADE_DIAGNOSTIC_FLAG);
            this.consecutiveEvasionTicks = 0;
            this.evadePoint = null;
            threats = Collections.emptyList();
         }
      }

      this.inferOpponentIntents(items, opponents);
      List<sg.AdaptiveLootPlanner.ScoredCandidate> candidateScores = new ArrayList<>();
      sg.AdaptiveLootPlanner.ScoredCandidate currentCandidate = null;

      for (sg.LootCandidate item : items) {
         sg.AdaptiveLootPlanner.ScoredCandidate score = this.scoreCandidate(
            nowTick, player, item, items, opponents
         );
         if (score != null) {
            candidateScores.add(score);
            if (item.id() == this.targetItemId) {
               currentCandidate = score;
            }
         }
      }

      this.scoredCandidates = candidateScores;
      boolean grabBeforeEvading = false;
      if (!threats.isEmpty()
         && !this.retreatingForHealth
         && currentCandidate != null
         && this.canGrabBeforeEvading(player, currentCandidate)
         && !playerHasKnockRisk
         && !this.hasKnockRisk(currentCandidate.item.point(), threats)) {
         this.appendDiagnosticEvent(GRAB_FIRST_DIAGNOSTIC_FLAG);
         threats = Collections.emptyList();
         grabBeforeEvading = true;
      }

      if (!threats.isEmpty()) {
         this.appendDiagnosticEvent("threats=" + threats.size() + (this.retreatingForHealth ? RETREATING_DIAGNOSTIC_FLAG : ""));
      }

      if (!threats.isEmpty() && !this.retreatingForHealth) {
         sg.PlanningVector3 awayDirection = this.weightedAwayDirection(player, threats, null);
         sg.AdaptiveLootPlanner.ScoredCandidate escapeLoot = this.findLootAlongEscape(
            player, candidateScores, threats, awayDirection
         );
         if (escapeLoot != null) {
            this.evasionCount++;
            if (escapeLoot.item.id() != this.targetItemId) {
               this.targetItemId = escapeLoot.item.id();
               this.targetCommittedAtTick = nowTick;
               this.landingWaitSinceTick = ESCAPE_LOOT_LANDING_WAIT_RESET_TICK;
            }

            this.detourItemId = -1;
            return this.lastPlan = new sg.LootPlan(
               sg.LootPlan.Kind.GOTO,
               escapeLoot.item.point(),
               escapeLoot.item.id(),
               escapeLoot.pickupTicks,
               ESCAPE_LOOT_REASON
            );
         }
      }

      if (!this.retreatingForHealth && threats.isEmpty()) {
         this.evadePoint = null;
         if (currentCandidate == null
            && this.targetItemId != -1
            && this.lastPlan != null
            && this.lastPlan.targetId() == this.targetItemId
            && this.lastPlan.point() != null
            && (this.lastPlan.kind() == sg.LootPlan.Kind.GOTO || this.lastPlan.kind() == sg.LootPlan.Kind.WAIT)) {
            if (this.missingTargetSinceTick < 0L) {
               this.missingTargetSinceTick = nowTick;
            }

            Long targetLastSeenTick = this.lastSeenTickByItem.get(this.targetItemId);
            boolean wasWaitingForLanding = this.lastPlan.why().contains(LANDING_REASON_FRAGMENT) || this.lastPlan.why().contains(WAIT_REASON_FRAGMENT) || this.lastPlan.why().contains(FIDGET_REASON_FRAGMENT);
            int missingTargetHoldTicks = targetLastSeenTick != null && targetLastSeenTick == nowTick
               ? 20
               : (wasWaitingForLanding ? 12 : 4);
            if (nowTick - this.missingTargetSinceTick <= missingTargetHoldTicks) {
               this.appendDiagnosticEvent(
                  "hold "
                     + (nowTick - this.missingTargetSinceTick)
                     + "/"
                     + missingTargetHoldTicks
                     + (targetLastSeenTick != null && targetLastSeenTick == nowTick ? UNSCORED_TARGET_DIAGNOSTIC_SUFFIX : ABSENT_TARGET_DIAGNOSTIC_SUFFIX)
               );
               String holdReason = this.lastPlan.why().startsWith(HOLD_REASON_PREFIX) ? this.lastPlan.why() : "hold " + this.lastPlan.why();
               return this.lastPlan = new sg.LootPlan(this.lastPlan.kind(), this.lastPlan.point(), this.targetItemId, this.lastPlan.etaTicks(), holdReason);
            }
         } else {
            this.missingTargetSinceTick = MISSING_TARGET_RESET_TICK;
         }

         sg.AdaptiveLootPlanner.ScoredCandidate bestCandidate = null;

         for (sg.AdaptiveLootPlanner.ScoredCandidate candidate : candidateScores) {
            if (bestCandidate == null || candidate.rate > bestCandidate.rate) {
               bestCandidate = candidate;
            }
         }

         if (bestCandidate == null) {
            this.targetItemId = -1;
            this.landingWaitSinceTick = NO_CANDIDATES_LANDING_WAIT_RESET_TICK;
            return this.lastPlan = this.chooseStandbyPlan(nowTick, player, standbyCenter);
         }

         sg.AdaptiveLootPlanner.ScoredCandidate selectedCandidate;
         if (grabBeforeEvading) {
            selectedCandidate = currentCandidate;
         } else if (currentCandidate != null) {
            double switchTurnDegrees = 0.0;
            if (player.pos().flatDist(currentCandidate.item.point()) > MIN_CURRENT_TARGET_TURN_DISTANCE
               && player.pos().flatDist(bestCandidate.item.point()) > MIN_BEST_TARGET_TURN_DISTANCE) {
               sg.PlanningVector3 currentTargetDirection = player.pos().flatDirTo(currentCandidate.item.point());
               sg.PlanningVector3 bestTargetDirection = player.pos().flatDirTo(bestCandidate.item.point());
               switchTurnDegrees = Math.toDegrees(
                  Math.acos(
                     Math.max(
                        MIN_SWITCH_DIRECTION_COSINE,
                        Math.min(
                           1.0,
                           currentTargetDirection.x() * bestTargetDirection.x()
                              + currentTargetDirection.z() * bestTargetDirection.z()
                        )
                     )
                  )
               );
            }

            double requiredRateFactor = 1.0
               + this.parameters.hysteresis()
               + SWITCH_TURN_HYSTERESIS_FACTOR * switchTurnDegrees / SWITCH_HALF_TURN_DEGREES
               + SWITCH_PICKUP_TIME_HYSTERESIS_FACTOR * Math.min(1.0, currentCandidate.pickupTicks / SWITCH_PICKUP_TIME_SCALE_TICKS);
            if (currentCandidate.item.readyIn() > 0 && bestCandidate.item.readyIn() > 0) {
               requiredRateFactor = Math.max(requiredRateFactor, MIN_AIRBORNE_SWITCH_RATE_FACTOR);
            }

            boolean bestIsBetter = bestCandidate.rate > currentCandidate.rate * requiredRateFactor;
            boolean targetIsYoung = nowTick - this.targetCommittedAtTick < this.parameters.minCommitTicks();
            boolean switchIsCooling = nowTick - this.lastTargetSwitchTick < this.parameters.switchCooldownTicks();
            boolean currentIsNearlyReady = currentCandidate.item.readyIn() <= 40
               && player.pos().flatDist(currentCandidate.item.point()) < NEAR_COMMITTED_TARGET_DISTANCE
               && currentCandidate.contestProbability > MIN_COMMITTED_TARGET_CONTEST_PROBABILITY;
            boolean bestIsNewlyClose = CLOSE_SWITCH_ENABLED
               && this.isCloseItem(player, bestCandidate.item)
               && !this.isCloseItem(player, currentCandidate.item);
            if (bestIsNewlyClose && !currentIsNearlyReady) {
               requiredRateFactor = CLOSE_SWITCH_RATE_FACTOR;
               bestIsBetter = bestCandidate.rate > currentCandidate.rate * requiredRateFactor;
            }

            if (this.diagnosticSink != null && bestCandidate != currentCandidate) {
               this.appendDiagnosticEvent(
                  String.format(
                     Locale.ROOT,
                     SWITCH_DIAGNOSTIC_FORMAT,
                     currentCandidate.item.id(),
                     currentCandidate.rate,
                     bestCandidate.item.id(),
                     bestCandidate.rate,
                     requiredRateFactor,
                     switchTurnDegrees,
                     bestIsBetter ? BETTER_TARGET_DIAGNOSTIC_SUFFIX : "",
                     targetIsYoung ? YOUNG_TARGET_DIAGNOSTIC_SUFFIX : "",
                     switchIsCooling ? SWITCH_COOLING_DIAGNOSTIC_SUFFIX : "",
                     currentIsNearlyReady ? COMMITTED_TARGET_DIAGNOSTIC_SUFFIX : "",
                     bestIsNewlyClose ? CLOSE_TARGET_DIAGNOSTIC_SUFFIX : ""
                  )
               );
            }

            if (!currentIsNearlyReady
               && bestIsBetter
               && (
                  bestIsNewlyClose
                     || !targetIsYoung && !switchIsCooling
                     || !(bestCandidate.rate < currentCandidate.rate * COMMIT_OVERRIDE_RATE_FACTOR)
               )) {
               selectedCandidate = bestCandidate;
            } else {
               selectedCandidate = currentCandidate;
            }
         } else {
            selectedCandidate = bestCandidate;
         }

         if (selectedCandidate.item.id() != this.targetItemId) {
            this.appendDiagnosticEvent("switch " + this.targetItemId + "->" + selectedCandidate.item.id());
            if (this.targetItemId != -1) {
               this.predictedSuccessByItem.remove(this.targetItemId);
               this.missingPredictionSinceTickByItem.remove(this.targetItemId);
               this.lastPredictionStateByItem.remove(this.targetItemId);
            }

            this.predictedSuccessByItem.put(selectedCandidate.item.id(), selectedCandidate.contestProbability);
            if (this.targetItemId != -1) {
               this.targetSwitchCount++;
               if (currentCandidate != null) {
                  this.abandonedAtByItem.put(this.targetItemId, nowTick);
                  this.lastTargetSwitchTick = nowTick;
               }
            }

            this.targetItemId = selectedCandidate.item.id();
            this.targetCommittedAtTick = nowTick;
            this.landingWaitSinceTick = TARGET_SWITCH_LANDING_WAIT_RESET_TICK;
            this.pickupAttemptSinceTick = TARGET_SWITCH_PICKUP_ATTEMPT_RESET_TICK;
            this.lastFidgetTick = TARGET_SWITCH_FIDGET_RESET_TICK;
            double waitAngle = this.random.nextDouble() * WAIT_OFFSET_HALF_TURN * WAIT_OFFSET_TURN_FACTOR;
            double waitRadius = this.parameters.waitOffset() * (WAIT_OFFSET_RADIUS_BASE_FACTOR + this.random.nextDouble());
            this.waitOffset = new sg.PlanningVector3(
               Math.cos(waitAngle) * waitRadius,
               0.0,
               Math.sin(waitAngle) * waitRadius
            );
         }

         sg.LootCandidate selectedItem = selectedCandidate.item;
         sg.PlanningVector3 targetPoint = selectedItem.point();
         boolean itemIsReady = selectedItem.readyIn() <= 0
            || selectedItem.pickupIn() <= 0
               && selectedItem.landTicks() <= 4
               && selectedItem.pos().flatDist(targetPoint) < NEAR_LANDING_READY_DISTANCE;
         if (!itemIsReady) {
            sg.PlanningVector3 waitPoint = targetPoint.add(this.waitOffset);
            sg.LootPlan landingDetourPlan = this.chooseLandingDetourPlan(
               nowTick, player, selectedCandidate, candidateScores, waitPoint
            );
            if (landingDetourPlan != null) {
               return this.lastPlan = landingDetourPlan;
            }

            double waitPointDistance = player.pos().flatDist(waitPoint);
            double landingDeltaY = targetPoint.y() - player.pos().y();
            boolean landingLevelCompatible = landingDeltaY > MIN_WAIT_LEVEL_DELTA_Y && landingDeltaY < MAX_WAIT_LEVEL_DELTA_Y;
            if (this.diagnosticSink != null) {
               this.appendDiagnosticEvent(
                  String.format(
                     Locale.ROOT,
                     LANDING_DIAGNOSTIC_FORMAT,
                     player.pos().flatDist(targetPoint),
                     waitPointDistance,
                     landingDeltaY,
                     selectedItem.readyIn(),
                     landingLevelCompatible ? "" : OFF_LEVEL_DIAGNOSTIC_SUFFIX
                  )
               );
            }

            if (!landingLevelCompatible && player.pos().flatDist(targetPoint) < OFF_LEVEL_DIRECT_TARGET_DISTANCE) {
               return this.lastPlan = new sg.LootPlan(
                  sg.LootPlan.Kind.GOTO, targetPoint, selectedItem.id(), selectedCandidate.pickupTicks, OFF_LEVEL_DIRECT_TARGET_REASON
               );
            }

            if (!(waitPointDistance < WAIT_POINT_ARRIVAL_DISTANCE) && !(player.pos().flatDist(targetPoint) < LANDING_POINT_ARRIVAL_DISTANCE)) {
               return this.lastPlan = new sg.LootPlan(
                  sg.LootPlan.Kind.GOTO, waitPoint, selectedItem.id(), selectedCandidate.pickupTicks, LANDING_APPROACH_REASON
               );
            }

            if (this.landingWaitSinceTick < 0L) {
               this.landingWaitSinceTick = nowTick;
            }

            int readyTicks = selectedItem.readyIn();
            sg.PlanningVector3 radialOffset = player.pos().sub(targetPoint);
            double radialDistance = radialOffset.flatLen();
            if (readyTicks > 8 && nowTick - this.lastFidgetTick > 5 + this.random.nextInt(5) && radialDistance > MIN_FIDGET_RADIAL_DISTANCE
               )
             {
               this.lastFidgetTick = nowTick;
               double fidgetScale = (FIDGET_RADIUS_BASE + this.random.nextDouble() * FIDGET_RADIUS_RANGE) / radialDistance;
               this.waitOffset = new sg.PlanningVector3(
                  -radialOffset.x() * fidgetScale, 0.0, -radialOffset.z() * fidgetScale
               );
               sg.PlanningVector3 fidgetPoint = targetPoint.add(this.waitOffset);
               if (player.pos().flatDist(fidgetPoint) >= FIDGET_MOVE_MIN_DISTANCE) {
                  return this.lastPlan = new sg.LootPlan(
                     sg.LootPlan.Kind.GOTO, fidgetPoint, selectedItem.id(), readyTicks, FIDGET_REASON
                  );
               }
            } else if (readyTicks <= 8 && this.waitOffset.flatLen() > READY_WAIT_OFFSET_MAX_LENGTH && radialDistance > MIN_READY_RADIAL_DISTANCE
               )
             {
               double readyOffsetScale = READY_WAIT_OFFSET_LENGTH / radialDistance;
               this.waitOffset = new sg.PlanningVector3(
                  radialOffset.x() * readyOffsetScale, 0.0, radialOffset.z() * readyOffsetScale
               );
            }

            return this.lastPlan = new sg.LootPlan(
               sg.LootPlan.Kind.WAIT,
               waitPoint,
               selectedItem.id(),
               selectedItem.readyIn(),
               "wait land=" + selectedItem.readyIn()
            );
         } else {
            sg.LootPlan grabDetourPlan = this.chooseGrabDetourPlan(
               nowTick, player, selectedCandidate, candidateScores
            );
            if (grabDetourPlan != null) {
               return this.lastPlan = grabDetourPlan;
            }

            if (selectedItem.onGround() || selectedItem.landTicks() <= 4) {
               targetPoint = selectedItem.pos();
            }

            double readyItemDistance = player.pos().flatDist(targetPoint);
            double readyDeltaY = targetPoint.y() - player.pos().y();
            boolean readyHeightCompatible = readyDeltaY > MIN_READY_HEIGHT_DELTA_Y && readyDeltaY < MAX_READY_HEIGHT_DELTA_Y;
            if (this.diagnosticSink != null) {
               this.appendDiagnosticEvent(
                  String.format(
                     Locale.ROOT, READY_DIAGNOSTIC_FORMAT, readyItemDistance, readyDeltaY, readyHeightCompatible ? "" : OFF_HEIGHT_DIAGNOSTIC_SUFFIX
                  )
               );
            }

            boolean insidePickupBox = Math.abs(targetPoint.x() - player.pos().x()) < PICKUP_BOX_X_HALF_EXTENT
               && Math.abs(targetPoint.z() - player.pos().z()) < PICKUP_BOX_Z_HALF_EXTENT
               && readyDeltaY > MIN_PICKUP_BOX_DELTA_Y
               && readyDeltaY < MAX_PICKUP_BOX_DELTA_Y;
            boolean canJumpGrab = Math.abs(targetPoint.x() - player.pos().x()) < JUMP_GRAB_BOX_X_HALF_EXTENT
               && Math.abs(targetPoint.z() - player.pos().z()) < JUMP_GRAB_BOX_Z_HALF_EXTENT
               && readyDeltaY >= MIN_JUMP_GRAB_DELTA_Y
               && readyDeltaY < MAX_JUMP_GRAB_DELTA_Y
               && player.onGround();
            if ((!(readyItemDistance <= PICKUP_WAIT_DISTANCE) || !readyHeightCompatible)
               && !insidePickupBox
               && !canJumpGrab) {
               this.pickupAttemptSinceTick = APPROACH_PICKUP_ATTEMPT_RESET_TICK;
               this.landingWaitSinceTick = APPROACH_LANDING_WAIT_RESET_TICK;
               return this.lastPlan = new sg.LootPlan(
                  sg.LootPlan.Kind.GOTO, targetPoint, selectedItem.id(), selectedCandidate.pickupTicks, READY_ITEM_APPROACH_REASON
               );
            }

            if (this.pickupAttemptSinceTick < 0L) {
               this.pickupAttemptSinceTick = nowTick;
            } else {
               if (readyItemDistance > PICKUP_REAPPROACH_DISTANCE
                  && nowTick - this.pickupAttemptSinceTick > PICKUP_REAPPROACH_DELAY_TICKS
                  && nowTick - this.pickupAttemptSinceTick <= PICKUP_REAPPROACH_END_TICKS) {
                  return this.lastPlan = new sg.LootPlan(
                     sg.LootPlan.Kind.GOTO, targetPoint, selectedItem.id(), selectedCandidate.pickupTicks, PICKUP_REAPPROACH_REASON
                  );
               }

               if (nowTick - this.pickupAttemptSinceTick > PICKUP_TIMEOUT_TICKS) {
                  this.noPickupUntilByItem.put(selectedItem.id(), nowTick + PICKUP_TIMEOUT_BLOCK_TICKS);
                  this.targetItemId = -1;
                  this.pickupAttemptSinceTick = TIMED_OUT_PICKUP_RESET_TICK;
                  this.landingWaitSinceTick = TIMED_OUT_LANDING_WAIT_RESET_TICK;
                  return this.lastPlan = sg.LootPlan.idle(player.pos(), UNREACHABLE_REASON);
               }
            }

            return this.lastPlan = new sg.LootPlan(sg.LootPlan.Kind.WAIT, targetPoint, selectedItem.id(), 0, PICKING_REASON);
         }
      } else {
         this.evasionCount++;
         this.landingWaitSinceTick = EVADE_LANDING_WAIT_RESET_TICK;
         boolean reuseEvadePoint = this.evadePoint != null
            && nowTick - this.evadePointCreatedAtTick < EVADE_POINT_REUSE_TICKS
            && player.pos().flatDist(this.evadePoint) > EVADE_POINT_REUSE_MIN_DISTANCE;
         if (!reuseEvadePoint) {
            sg.PlanningVector3 evadeDirection = this.weightedAwayDirection(
               player,
               this.retreatingForHealth ? opponents : threats,
               this.bestLootDirection(nowTick, player, items, opponents)
            );
            sg.PlanningVector3 previousGoalPoint = this.lastPlan != null && this.lastPlan.point() != null && this.lastPlan.kind() != sg.LootPlan.Kind.IDLE
               ? this.lastPlan.point()
               : null;
            boolean previousGoalNeedsDryRoute = previousGoalPoint != null
               && (
                  this.lastPlan.kind() == sg.LootPlan.Kind.EVADE
                     ? !this.hasReachableEvadeLanding(player, previousGoalPoint)
                     : this.requiresDryRoute(player, previousGoalPoint)
               );
            boolean previousGoalHasKnockRisk = previousGoalPoint != null
               && this.hasKnockRisk(previousGoalPoint, this.retreatingForHealth ? opponents : threats, UNBOUNDED_PREVIOUS_GOAL_KNOCK_RADIUS);
            if (previousGoalPoint != null
               && player.pos().flatDist(previousGoalPoint) > PREVIOUS_GOAL_REUSE_MIN_DISTANCE
               && !previousGoalNeedsDryRoute
               && !previousGoalHasKnockRisk) {
               sg.PlanningVector3 previousGoalDirection = player.pos().flatDirTo(previousGoalPoint);
               if (previousGoalDirection.x() * evadeDirection.x() + previousGoalDirection.z() * evadeDirection.z()
                  > PREVIOUS_GOAL_REUSE_MIN_COSINE) {
                  this.evadePoint = previousGoalPoint;
                  this.evadePointCreatedAtTick = nowTick;
                  reuseEvadePoint = true;
               }
            }

            if (!reuseEvadePoint) {
               double evadeDistance = this.retreatingForHealth ? this.parameters.evadeDist() * HEALTH_RETREAT_DISTANCE_FACTOR : this.parameters.evadeDist();
               this.evadePoint = player.pos()
                  .add(
                     this.chooseReachableEvadeDirection(
                           player,
                           evadeDirection,
                           evadeDistance,
                           this.retreatingForHealth ? opponents : threats
                        )
                        .scale(evadeDistance)
                  );
               this.evadePointCreatedAtTick = nowTick;
            }
         }

         return this.lastPlan = new sg.LootPlan(sg.LootPlan.Kind.EVADE, this.evadePoint, -1, 0, this.retreatingForHealth ? HEALTH_RETREAT_REASON : EVADE_REASON);
      }
   }

   private sg.LootPlan chooseStandbyPlan(long nowTick, sg.LootPlayerState player, sg.PlanningVector3 standbyCenter) {
      sg.PlanningVector3 center = this.smoothedLandingCenter != null && nowTick - this.landingCenterUpdatedAtTick < LANDING_CENTER_RETENTION_TICKS ? this.smoothedLandingCenter : standbyCenter;
      if (center == null) {
         return sg.LootPlan.idle(player.pos(), NO_STANDBY_CENTER_REASON);
      }

      boolean atStandbyPoint = this.standbyPoint != null && player.pos().flatDist(this.standbyPoint) < INITIAL_STANDBY_ARRIVAL_DISTANCE;
      if (atStandbyPoint && this.standbyPauseUntilTick < 0L) {
         this.standbyPauseUntilTick = nowTick + MIN_STANDBY_PAUSE_TICKS + this.random.nextInt(16);
      }

      boolean refreshStandbyPoint = this.standbyPoint == null || nowTick - this.standbyPointCreatedAtTick > STANDBY_POINT_REFRESH_TICKS;
      if (refreshStandbyPoint || atStandbyPoint && nowTick >= this.standbyPauseUntilTick) {
         for (int attempt = 0; attempt < 6; attempt++) {
            double angle = this.random.nextDouble() * STANDBY_HALF_TURN * STANDBY_TURN_FACTOR;
            double radius = this.parameters.standbyRadius() * (STANDBY_RADIUS_BASE_FACTOR + this.random.nextDouble() * STANDBY_RADIUS_RANGE_FACTOR);
            sg.PlanningVector3 point = new sg.PlanningVector3(
               center.x() + Math.cos(angle) * radius,
               player.pos().y(),
               center.z() + Math.sin(angle) * radius
            );
            boolean pointRejected = false;

            for (sg.AdaptiveLootPlanner.DangerZone zone : this.dangerZones) {
               if (zone.center.flatDist(point) < zone.radius + STANDBY_ZONE_RADIUS_PADDING) {
                  pointRejected = true;
               }
            }

            if (!pointRejected && this.reachability != null && !this.reachability.hasNearbyReachableCell(point)) {
               pointRejected = true;
            }

            if (!pointRejected && point.flatDist(player.pos()) > MIN_NEW_STANDBY_POINT_DISTANCE) {
               this.standbyPoint = point;
               break;
            }
         }

         this.standbyPointCreatedAtTick = nowTick;
         this.standbyPauseUntilTick = NEW_STANDBY_PAUSE_RESET_TICK;
         atStandbyPoint = this.standbyPoint != null && player.pos().flatDist(this.standbyPoint) < NEW_STANDBY_ARRIVAL_DISTANCE;
      }

      return this.standbyPoint != null && !atStandbyPoint
         ? new sg.LootPlan(sg.LootPlan.Kind.GOTO, this.standbyPoint, -1, 0, STANDBY_GOTO_REASON)
         : sg.LootPlan.idle(player.pos(), STANDBY_IDLE_REASON);
   }

   private double effectivePlayerSpeed(sg.LootPlayerState player) {
      double baseSpeed = player.speed() > 0.0 ? player.speed() : this.parameters.speed();
      return PACE_CALIBRATION_ENABLED && this.paceSamples >= 20 && !(this.measuredPace <= 0.0)
         ? Math.max(Math.max(MIN_EFFECTIVE_PLAYER_SPEED, baseSpeed * PACE_FLOOR), Math.min(baseSpeed, this.measuredPace))
         : baseSpeed;
   }

   private sg.PlanningVector3 chooseReachableEvadeDirection(
      sg.LootPlayerState player,
      sg.PlanningVector3 direction,
      double distance,
      List<sg.LootOpponentState> opponents
   ) {
      boolean requireDryLanding = this.dryRouteAvoidanceTicks > 0 && this.playerExitCost <= 0 && this.reachability != null;
      boolean avoidKnockRisk = this.playerExitCost <= 0 && this.reachability != null && !opponents.isEmpty();
      if (!requireDryLanding && !avoidKnockRisk) {
         return direction;
      }

      boolean playerHasKnockRisk = avoidKnockRisk && this.hasKnockRisk(player.pos(), opponents);
      boolean rejectedKnockDirection = false;

      for (int pass = avoidKnockRisk ? 0 : 1; pass < 2; pass++) {
         sg.PlanningVector3 bestDirection = null;
         int bestAngleStep = 0;
         double bestCost = INITIAL_EVADE_DIRECTION_COST;

         for (int angleStep : pass == 0 && playerHasKnockRisk ? WIDE_EVADE_ANGLE_OFFSETS : NARROW_EVADE_ANGLE_OFFSETS) {
            double angleRadians = Math.toRadians(EVADE_ANGLE_STEP_DEGREES * angleStep);
            double cosine = Math.cos(angleRadians);
            double sine = Math.sin(angleRadians);
            sg.PlanningVector3 candidateDirection = new sg.PlanningVector3(
               direction.x() * cosine - direction.z() * sine,
               0.0,
               direction.x() * sine + direction.z() * cosine
            );
            sg.PlanningVector3 landingPoint = player.pos().add(candidateDirection.scale(distance));
            if (!requireDryLanding
               || this.reachability
                  .hasReachableLanding(player.pos(), landingPoint, EVADE_LANDING_MIN_DISTANCE_FACTOR * distance)) {
               if (pass != 0
                  || !this.hasKnockRisk(landingPoint, opponents, UNBOUNDED_FIRST_PASS_KNOCK_RADIUS)
                     && !this.hasKnockRiskAlongPath(player.pos(), candidateDirection, distance)) {
                  if (!FAST_EVADE_ENABLED) {
                     if (angleStep != 0 || pass > 0) {
                        this.appendDiagnosticEvent(
                           (rejectedKnockDirection ? (pass == 0 ? FIRST_SAFE_EVADE_DIAGNOSTIC_PREFIX : FIRST_KNOCK_RISK_EVADE_DIAGNOSTIC_PREFIX) : FIRST_DRY_EVADE_DIAGNOSTIC_PREFIX)
                              + 30 * angleStep
                        );
                     }

                     return candidateDirection;
                  }

                  if (pass <= 0 || !(minimumOpponentDistanceGain(player.pos(), landingPoint, opponents) < 1.0)) {
                     int arrivalCost = this.reachability == null
                        ? -1
                        : this.reachability.getLandingArrivalCost(player.pos(), landingPoint, EVADE_ARRIVAL_MIN_DISTANCE_FACTOR * distance);
                     double directionCost = (
                           arrivalCost >= 0
                              ? arrivalCost
                              : this.travelTicks(player.pos(), landingPoint, this.effectivePlayerSpeed(player))
                        )
                        + EVADE_TURN_STEP_COST * Math.abs(angleStep);
                     if (pass > 0
                        && avoidKnockRisk
                        && this.hasKnockRisk(landingPoint, opponents, UNBOUNDED_SECOND_PASS_KNOCK_RADIUS)) {
                        directionCost += SECOND_PASS_KNOCK_RISK_COST;
                     }

                     if (directionCost < bestCost) {
                        bestCost = directionCost;
                        bestDirection = candidateDirection;
                        bestAngleStep = angleStep;
                     }
                  }
               } else {
                  rejectedKnockDirection = true;
               }
            }
         }

         if (bestDirection != null) {
            if (bestAngleStep != 0 || pass > 0) {
               this.appendDiagnosticEvent((rejectedKnockDirection ? (pass == 0 ? BEST_SAFE_EVADE_DIAGNOSTIC_PREFIX : BEST_KNOCK_RISK_EVADE_DIAGNOSTIC_PREFIX) : BEST_DRY_EVADE_DIAGNOSTIC_PREFIX) + 30 * bestAngleStep);
            }

            return bestDirection;
         }

         if (!requireDryLanding) {
            break;
         }
      }

      this.appendDiagnosticEvent(requireDryLanding ? WET_EVADE_DIAGNOSTIC_FLAG : KNOCK_EVADE_DIAGNOSTIC_FLAG);
      return direction;
   }

   public void setDiagnosticCandidateLimit(int limit) {
      this.diagnosticCandidateLimit = Math.max(1, limit);
   }

   private List<sg.LootCandidate> retainMissingCandidates(long nowTick, List<sg.LootCandidate> items) {
      List<sg.LootCandidate> extendedItems = null;
      if (!this.rememberedCandidates.isEmpty()) {
         Set<Integer> visibleItemIds = new HashSet<>(items.size() * 2);

         for (sg.LootCandidate visibleCandidate : items) {
            visibleItemIds.add(visibleCandidate.id());
         }

         Iterator<Entry<Integer, sg.LootCandidate>> memoryIterator = this.rememberedCandidates.entrySet().iterator();

         while (memoryIterator.hasNext()) {
            Entry<Integer, sg.LootCandidate> memoryEntry = memoryIterator.next();
            if (!visibleItemIds.contains(memoryEntry.getKey())) {
               Long lastSeenTick = this.lastSeenTickByItem.get(memoryEntry.getKey());
               long missingTicks = lastSeenTick == null ? MISSING_LAST_SEEN_AGE : nowTick - lastSeenTick;
               sg.LootCandidate rememberedItem = memoryEntry.getValue();
               if (NEIGHBOR_HOLD_ENABLED && missingTicks <= (rememberedItem.landTicks() > 0 ? 12 : 4)) {
                  int remainingLandTicks = (int)Math.max(0L, rememberedItem.landTicks() - missingTicks);
                  int remainingPickupTicks = (int)Math.max(0L, rememberedItem.pickupIn() - missingTicks);
                  if (extendedItems == null) {
                     extendedItems = new ArrayList<>(items);
                  }

                  extendedItems.add(
                     new sg.LootCandidate(
                        rememberedItem.id(),
                        rememberedItem.value(),
                        remainingLandTicks == 0 ? rememberedItem.point() : rememberedItem.pos(),
                        rememberedItem.onGround() || remainingLandTicks == 0,
                        rememberedItem.landing(),
                        remainingLandTicks,
                        remainingPickupTicks
                     )
                  );
               } else {
                  memoryIterator.remove();
               }
            }
         }
      }

      for (sg.LootCandidate visibleItem : items) {
         this.rememberedCandidates.put(visibleItem.id(), visibleItem);
      }

      return extendedItems == null ? items : extendedItems;
   }

   public void setContestCalibration(double calibration) {
      this.contestCalibration = Math.max(SET_CALIBRATION_MIN, Math.min(SET_CALIBRATION_MAX, calibration));
   }

   private sg.PlanningVector3 weightedAwayDirection(sg.LootPlayerState player, List<sg.LootOpponentState> opponents, sg.PlanningVector3 biasDirection) {
      double awayX = 0.0;
      double awayZ = 0.0;

      for (sg.LootOpponentState opponent : opponents) {
         double deltaX = player.pos().x() - opponent.pos().x();
         double deltaZ = player.pos().z() - opponent.pos().z();
         double distance = Math.max(
            MIN_AWAY_OPPONENT_DISTANCE, Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
         );
         awayX += deltaX / (distance * distance);
         awayZ += deltaZ / (distance * distance);
      }

      double vectorLength = Math.sqrt(
         awayX * awayX + awayZ * awayZ
      );
      if (vectorLength < MIN_AWAY_VECTOR_LENGTH) {
         double randomAngle = this.random.nextDouble() * AWAY_RANDOM_HALF_TURN * AWAY_RANDOM_TURN_FACTOR;
         awayX = Math.cos(randomAngle);
         awayZ = Math.sin(randomAngle);
      } else {
         awayX /= vectorLength;
         awayZ /= vectorLength;
      }

      if (biasDirection != null) {
         awayX += biasDirection.x() * AWAY_BIAS_X_FACTOR;
         awayZ += biasDirection.z() * AWAY_BIAS_Z_FACTOR;
         vectorLength = Math.sqrt(
            awayX * awayX + awayZ * awayZ
         );
         if (vectorLength > MIN_BIASED_AWAY_VECTOR_LENGTH) {
            awayX /= vectorLength;
            awayZ /= vectorLength;
         }
      }

      return new sg.PlanningVector3(awayX, 0.0, awayZ);
   }

   private sg.AdaptiveLootPlanner.ScoredCandidate findLootAlongEscape(
      sg.LootPlayerState player,
      List<sg.AdaptiveLootPlanner.ScoredCandidate> candidates,
      List<sg.LootOpponentState> opponents,
      sg.PlanningVector3 escapeDirection
   ) {
      sg.AdaptiveLootPlanner.ScoredCandidate bestCandidate = null;
      sg.AdaptiveLootPlanner.ScoredCandidate currentCandidate = null;

      for (sg.AdaptiveLootPlanner.ScoredCandidate candidate : candidates) {
         sg.PlanningVector3 point = candidate.item.point();
         double distance = player.pos().flatDist(point);
         boolean isCurrent = candidate.item.id() == this.targetItemId;
         if (!(distance < 1.0) || isCurrent) {
            sg.PlanningVector3 direction = player.pos().flatDirTo(point);
            int arrivalTicks = this.arrivalTicks(player, point);
            if (arrivalTicks <= 45) {
               double minEscapeCosine = arrivalTicks <= 10
                  ? NEAR_ESCAPE_LOOT_MIN_COSINE
                  : (arrivalTicks <= 25 ? 0.0 : FAR_ESCAPE_LOOT_MIN_COSINE);
               if (isCurrent) {
                  minEscapeCosine = Math.min(minEscapeCosine, 0.0);
               }

               if (!(distance >= 1.0)
                  || !(
                     direction.x() * escapeDirection.x() + direction.z() * escapeDirection.z()
                        < minEscapeCosine
                  )) {
                  boolean opponentTooNear = false;

                  for (sg.LootOpponentState opponent : opponents) {
                     double opponentDistance = opponent.pos().flatDist(point);
                     boolean opponentBlocksEscape = arrivalTicks <= 10
                        ? opponentDistance < NEAR_ESCAPE_LOOT_OPPONENT_RADIUS
                        : opponentDistance < this.parameters.evadeRadius()
                           || opponentDistance < opponent.pos().flatDist(player.pos());
                     if (opponentBlocksEscape) {
                        opponentTooNear = true;
                        break;
                     }
                  }

                  if (!opponentTooNear
                     && !this.hasKnockRisk(point, opponents)
                     && candidate.item.readyIn() <= arrivalTicks + 20
                     && !this.requiresDryRoute(player, point)) {
                     if (isCurrent) {
                        currentCandidate = candidate;
                     }

                     if (bestCandidate == null || candidate.rate > bestCandidate.rate) {
                        bestCandidate = candidate;
                     }
                  }
               }
            }
         }
      }

      return currentCandidate != null
            && bestCandidate != null
            && bestCandidate.rate < currentCandidate.rate * ESCAPE_LOOT_SWITCH_RATE_FACTOR
         ? currentCandidate
         : bestCandidate;
   }

   private boolean canGrabBeforeEvading(sg.LootPlayerState player, sg.AdaptiveLootPlanner.ScoredCandidate candidate) {
      if (candidate == null) {
         return false;
      }

      double distance = player.pos().flatDist(candidate.item.point());
      return candidate.pickupTicks <= 12
         || candidate.item.readyIn() <= 12 && distance <= READY_GRAB_DISTANCE
         || STAND_GRAB_ENABLED && candidate.pickupTicks <= STAND_GRAB_TICKS && distance <= STAND_GRAB_DISTANCE;
   }

   private List<sg.LootOpponentState> findImmediateThreats(long nowTick, sg.LootPlayerState player, List<sg.LootOpponentState> opponents) {
      List<sg.LootOpponentState> threats = new ArrayList<>();

      for (sg.LootOpponentState opponent : opponents) {
         Long hostileUntilTick = this.hostileUntilByOpponent.get(opponent.id());
         boolean isHostile = opponent.hostile()
            || hostileUntilTick != null && hostileUntilTick > nowTick;
         if (isHostile) {
            double distance = opponent.pos().flatDist(player.pos());
            double evadeRadius = nowTick < this.attackedEvadeHoldUntilTick ? this.parameters.evadeRadius() * ATTACKED_EVADE_RADIUS_FACTOR : this.parameters.evadeRadius();
            double closingSpeed = opponent.closingSpeed(player.pos());
            boolean stronglyHostile = opponent.hostile()
               || hostileUntilTick != null && hostileUntilTick > nowTick + STRONG_HOSTILITY_REMAINING_TICKS;
            boolean isThreat = stronglyHostile
               ? distance < evadeRadius
                  || distance < evadeRadius * STRONG_THREAT_OUTER_RADIUS_FACTOR && closingSpeed > STRONG_THREAT_CLOSING_SPEED
               : distance < evadeRadius * WEAK_THREAT_INNER_RADIUS_FACTOR
                  || distance < evadeRadius && closingSpeed > WEAK_THREAT_INNER_CLOSING_SPEED
                  || distance < evadeRadius * WEAK_THREAT_OUTER_RADIUS_FACTOR && closingSpeed > WEAK_THREAT_OUTER_CLOSING_SPEED;
            Long heldUntilTick = this.threatHoldUntilByOpponent.get(opponent.id());
            if (isThreat) {
               this.threatHoldUntilByOpponent.put(opponent.id(), nowTick + THREAT_HYSTERESIS_TICKS);
            } else if (heldUntilTick != null
               && heldUntilTick > nowTick
               && distance < evadeRadius * THREAT_HYSTERESIS_RADIUS_FACTOR) {
               isThreat = true;
            }

            if (isThreat) {
               threats.add(opponent);
            }
         }
      }

      return threats;
   }

   private void updateAttentionContestCache(
      long nowTick,
      sg.LootPlayerState player,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents
   ) {
      if (this.attentionCacheTick != nowTick) {
         this.attentionCacheTick = nowTick;
         this.currentContestProbabilities.clear();
         int itemCount = items.size();
         if (itemCount != 0) {
            sg.PlanningVector3[] points = new sg.PlanningVector3[itemCount];
            int[] playerArrivalTicks = new int[itemCount];
            int[] playerPickupTicks = new int[itemCount];

            for (int initialItemIndex = 0; initialItemIndex < itemCount; initialItemIndex++) {
               sg.LootCandidate initialItem = items.get(initialItemIndex);
               points[initialItemIndex] = initialItem.point();
               playerArrivalTicks[initialItemIndex] = this.arrivalTicks(player, points[initialItemIndex]);
               playerPickupTicks[initialItemIndex] = Math.max(
                     playerArrivalTicks[initialItemIndex], initialItem.readyIn()
                  )
                  + 1;
            }

            double[] contestProbabilities = new double[itemCount];
            Arrays.fill(contestProbabilities, 1.0);
            double attentionTau = this.parameters.attentionTau();
            double idleAttentionWeight = Math.exp(-this.parameters.idleTicks() / attentionTau);
            int[] opponentPickupTicks = new int[itemCount];
            double[] attentionWeights = new double[itemCount];

            for (sg.LootOpponentState opponent : opponents) {
               double opponentSpeed = this.effectiveOpponentSpeed(opponent);
               sg.AdaptiveLootPlanner.OpponentIntent intent = this.opponentIntents.get(opponent.id());
               double totalAttentionWeight = idleAttentionWeight;
               double intentAttentionWeight = 0.0;
               boolean hasVisibleItem = false;

               for (int itemIndex = 0; itemIndex < itemCount; itemIndex++) {
                  sg.LootCandidate item = items.get(itemIndex);
                  sg.PlanningVector3 point = points[itemIndex];
                  attentionWeights[itemIndex] = 0.0;
                  if (item.landing() != null
                     && !(opponent.pos().flatDist(point) > this.parameters.rivalSight())) {
                     double closingSpeed = opponent.closingSpeed(point);
                     int reactionTicks = closingSpeed > ATTENTION_CLOSING_REACTION_THRESHOLD ? 0 : this.parameters.rivalReaction();
                     int opponentArrivalTicks;
                     if (intent != null
                        && intent.itemId() != item.id()
                        && intent.point().flatDist(point) > ATTENTION_INTENT_MIN_SEPARATION
                        && closingSpeed < ATTENTION_INTENT_MAX_CLOSING_SPEED) {
                        opponentArrivalTicks = intent.eta()
                           + (int)Math.ceil(this.travelTicks(intent.point(), point, opponentSpeed))
                           + 2;
                     } else {
                        opponentArrivalTicks = (int)Math.ceil(
                              this.travelTicks(opponent.pos(), point, opponentSpeed)
                           )
                           + reactionTicks;
                     }

                     opponentPickupTicks[itemIndex] = Math.max(opponentArrivalTicks, item.readyIn())
                        + 1;
                     double attentionWeight = Math.exp(-opponentPickupTicks[itemIndex] / attentionTau);
                     if (intent != null && intent.itemId() == item.id()) {
                        attentionWeight *= this.parameters.intentBoost();
                        intentAttentionWeight = attentionWeight;
                     }

                     attentionWeights[itemIndex] = attentionWeight;
                     totalAttentionWeight += attentionWeight;
                     hasVisibleItem = true;
                  }
               }

               if (hasVisibleItem) {
                  for (int contestItemIndex = 0; contestItemIndex < itemCount; contestItemIndex++) {
                     if (!(attentionWeights[contestItemIndex] <= 0.0)) {
                        int opponentContestTicks = opponentPickupTicks[contestItemIndex];
                        if (playerArrivalTicks[contestItemIndex] <= 3) {
                           opponentContestTicks += 4;
                        }

                        double opponentWinProbability = 1.0
                           / (
                              1.0
                                 + Math.exp(
                                    -(playerPickupTicks[contestItemIndex] - opponentContestTicks) / this.parameters.contestSoftness()
                                 )
                           );
                        boolean excludeIntentWeight = intentAttentionWeight > 0.0
                           && (
                              intent == null
                                 || intent.itemId() != items.get(contestItemIndex).id()
                           );
                        double attentionShare = attentionWeights[contestItemIndex]
                           / (
                              excludeIntentWeight
                                 ? Math.max(MIN_ATTENTION_NORMALIZER, totalAttentionWeight - intentAttentionWeight)
                                 : totalAttentionWeight
                           );
                        contestProbabilities[contestItemIndex] *= 1.0
                           - Math.min(1.0, this.contestCalibration * attentionShare * opponentWinProbability);
                     }
                  }
               }
            }

            Map<Integer, Double> nextSmoothedProbabilities = new HashMap<>(itemCount * 2);

            for (int smoothingItemIndex = 0; smoothingItemIndex < itemCount; smoothingItemIndex++) {
               int itemId = items.get(smoothingItemIndex).id();
               Double previousProbability = this.smoothedContestProbabilities.get(itemId);
               double smoothedProbability = previousProbability == null
                  ? contestProbabilities[smoothingItemIndex]
                  : previousProbability
                     + (contestProbabilities[smoothingItemIndex] < previousProbability ? CONTEST_DROP_SMOOTHING : CONTEST_RISE_SMOOTHING)
                        * (contestProbabilities[smoothingItemIndex] - previousProbability);
               nextSmoothedProbabilities.put(itemId, smoothedProbability);
               this.currentContestProbabilities.put(itemId, smoothedProbability);
            }

            this.smoothedContestProbabilities.clear();
            this.smoothedContestProbabilities.putAll(nextSmoothedProbabilities);
         }
      }
   }

   private boolean hasReachableEvadeLanding(sg.LootPlayerState player, sg.PlanningVector3 point) {
      return this.dryRouteAvoidanceTicks <= 0
         || this.playerExitCost > 0
         || this.reachability == null
         || this.reachability
            .hasReachableLanding(
               player.pos(), point, EVADE_VALIDATION_MIN_DISTANCE_FACTOR * player.pos().flatDist(point)
            );
   }

   public void updateStandbyPoint(sg.PlanningVector3 point) {
      if (this.standbyPoint != null && point != null) {
         this.standbyPoint = point;
      }
   }

   private sg.LootPlan chooseGrabDetourPlan(
      long nowTick,
      sg.LootPlayerState player,
      sg.AdaptiveLootPlanner.ScoredCandidate current,
      List<sg.AdaptiveLootPlanner.ScoredCandidate> candidates
   ) {
      sg.PlanningVector3 currentPoint = !current.item.onGround() && current.item.landTicks() > 4
         ? current.item.point()
         : current.item.pos();
      if (player.pos().flatDist(currentPoint) < GRAB_DETOUR_MIN_TARGET_DISTANCE) {
         return null;
      }

      int currentArrivalTicks = this.arrivalTicks(player, currentPoint);
      sg.AdaptiveLootPlanner.ScoredCandidate bestDetour = null;

      for (int pass = 0; pass < 2 && bestDetour == null; pass++) {
         for (sg.AdaptiveLootPlanner.ScoredCandidate candidate : candidates) {
            if (candidate.item.id() != current.item.id()
               && (pass != 0 || candidate.item.id() == this.detourItemId)) {
               sg.PlanningVector3 point = candidate.item.point();
               if (candidate.exitCost <= 0 || this.playerNeedsExit(player)) {
                  int arrivalTicks = this.arrivalTicks(player, point);
                  boolean isExistingDetour = candidate.item.id() == this.detourItemId;
                  if (arrivalTicks <= (isExistingDetour ? 22 : 18)
                     && candidate.item.readyIn() <= arrivalTicks + (isExistingDetour ? 13 : 3)) {
                     double deltaY = point.y() - player.pos().y();
                     if (!(deltaY < GRAB_DETOUR_MIN_DELTA_Y) && !(deltaY > GRAB_DETOUR_MAX_DELTA_Y)) {
                        int returnTicks = (int)Math.ceil(
                           this.travelTicks(point, currentPoint, this.effectivePlayerSpeed(player))
                        );
                        if (arrivalTicks + returnTicks <= currentArrivalTicks + 30
                           && !(candidate.contestProbability < (isExistingDetour ? EXISTING_GRAB_DETOUR_MIN_CONTEST : NEW_GRAB_DETOUR_MIN_CONTEST))
                           && (bestDetour == null || candidate.rate > bestDetour.rate)) {
                           bestDetour = candidate;
                        }
                     }
                  }
               }
            }
         }
      }

      if (bestDetour == null) {
         return null;
      }

      if (bestDetour.item.id() != this.detourItemId) {
         this.detourItemId = bestDetour.item.id();
         this.detourPickupSinceTick = NEW_GRAB_DETOUR_PICKUP_RESET_TICK;
         this.detourCount++;
      }

      sg.PlanningVector3 detourPoint = bestDetour.item.point();
      if (player.pos().flatDist(detourPoint) <= GRAB_DETOUR_PICKUP_DISTANCE) {
         if (this.detourPickupSinceTick < 0L) {
            this.detourPickupSinceTick = nowTick;
         } else if (nowTick - this.detourPickupSinceTick > GRAB_DETOUR_PICKUP_TIMEOUT_TICKS) {
            this.noPickupUntilByItem.put(bestDetour.item.id(), nowTick + GRAB_DETOUR_BLOCK_TICKS);
            this.detourItemId = -1;
            return null;
         }
      } else {
         this.detourPickupSinceTick = FAR_GRAB_DETOUR_PICKUP_RESET_TICK;
      }

      return new sg.LootPlan(
         sg.LootPlan.Kind.GOTO, detourPoint, bestDetour.item.id(), bestDetour.pickupTicks, GRAB_DETOUR_REASON
      );
   }

   private sg.AdaptiveLootPlanner.ScoredCandidate scoreCandidate(
      long nowTick,
      sg.LootPlayerState player,
      sg.LootCandidate item,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents
   ) {
      Long firstSeenTick = this.firstSeenTickByItem.get(item.id());
      if (firstSeenTick != null && nowTick - firstSeenTick >= this.parameters.reactionTicks()) {
         Long noPickupUntilTick = this.noPickupUntilByItem.get(item.id());
         if (noPickupUntilTick != null && noPickupUntilTick > nowTick) {
            return this.rejectCandidate(1);
         }

         Long blockedUntilTick = this.blockedUntilByItem.get(item.id());
         if (blockedUntilTick != null && blockedUntilTick > nowTick) {
            sg.PlanningVector3 blockedPoint = item.point();
            boolean blockedItemIsNear = player.pos().flatDist(blockedPoint) < NEAR_BLOCKED_ITEM_DISTANCE
               && Math.abs(blockedPoint.y() - player.pos().y()) < 1.0;
            if (!blockedItemIsNear) {
               return this.rejectCandidate(2);
            }
         }

         if (item.landing() != null && item.readyIn() <= this.parameters.maxAheadTicks()) {
            sg.PlanningVector3 point = item.point();
            StringBuilder flags = this.diagnosticSink == null ? null : new StringBuilder();
            double zoneValueFactor = 1.0;

            for (sg.AdaptiveLootPlanner.DangerZone zone : this.dangerZones) {
               boolean insideZone = zone.center.flatDist(point) < zone.radius;
               if (nowTick < this.zoneFleeUntilTick
                  && (!this.zoneGrabActive || item.id() != this.targetItemId)
                  && (
                     insideZone
                        || segmentIntersectsZone(player.pos(), point, zone.center, zone.radius)
                  )) {
                  return this.rejectCandidate(4);
               }

               if (insideZone) {
                  zoneValueFactor = Math.min(zoneValueFactor, ZONE_VALUE_FACTOR);
                  if (flags != null) {
                     flags.append(ZONE_SCORE_FLAG);
                  }
               }
            }

            int arrivalTicks = this.arrivalTicks(player, point);
            int pickupTicks = Math.max(arrivalTicks, item.readyIn()) + 1;
            int exitCost = this.reachability == null ? 0 : Math.max(0, this.reachability.getExitCost(point));
            if (exitCost >= 400) {
               return this.rejectCandidate(5);
            }

            boolean attentionEnabled = this.parameters.attentionTau() > 0.0;
            if (attentionEnabled) {
               this.updateAttentionContestCache(nowTick, player, this.effectiveCandidates, opponents);
            }

            double contestProbability = attentionEnabled ? this.currentContestProbabilities.getOrDefault(item.id(), 1.0) : 1.0;
            List<Double> opponentWinProbabilities = this.parameters.contestTopK() > 0 && !attentionEnabled ? new ArrayList<>() : null;

            for (sg.LootOpponentState opponent : attentionEnabled ? List.<sg.LootOpponentState>of() : opponents) {
               double opponentDistance = opponent.pos().flatDist(point);
               if (!(opponentDistance > this.parameters.rivalSight())) {
                  double closingSpeed = opponent.closingSpeed(point);
                  int reactionTicks = closingSpeed > SCORE_CLOSING_REACTION_THRESHOLD ? 0 : this.parameters.rivalReaction();
                  double opponentSpeed = this.effectiveOpponentSpeed(opponent);
                  sg.AdaptiveLootPlanner.OpponentIntent intent = this.opponentIntents.get(opponent.id());
                  int opponentArrivalTicks;
                  if (intent != null
                     && intent.itemId() != item.id()
                     && intent.point().flatDist(point) > SCORE_INTENT_MIN_SEPARATION
                     && closingSpeed < SCORE_INTENT_MAX_CLOSING_SPEED) {
                     opponentArrivalTicks = intent.eta()
                        + (int)Math.ceil(this.travelTicks(intent.point(), point, opponentSpeed))
                        + 2;
                     if (flags != null && flags.indexOf(INTENT_SCORE_FLAG_FRAGMENT) < 0) {
                        flags.append(INTENT_SCORE_FLAG);
                     }
                  } else {
                     opponentArrivalTicks = (int)Math.ceil(
                           this.travelTicks(opponent.pos(), point, opponentSpeed)
                        )
                        + reactionTicks;
                  }

                  int opponentPickupTicks = Math.max(opponentArrivalTicks, item.readyIn()) + 1;
                  if (arrivalTicks <= 3) {
                     opponentPickupTicks += 4;
                  }

                  double contestTimeDifference = (pickupTicks - opponentPickupTicks) / this.parameters.contestSoftness();
                  double opponentWinProbability = 1.0 / (1.0 + Math.exp(-contestTimeDifference));
                  if (this.parameters.contestTopK() > 0) {
                     opponentWinProbabilities.add(opponentWinProbability);
                  } else {
                     contestProbability *= 1.0 - opponentWinProbability;
                  }
               }
            }

            if (this.parameters.contestTopK() > 0 && !opponentWinProbabilities.isEmpty()) {
               opponentWinProbabilities.sort(Collections.reverseOrder());

               for (int contestRank = 0;
                  contestRank < Math.min(this.parameters.contestTopK(), opponentWinProbabilities.size());
                  contestRank++
               ) {
                  contestProbability *= 1.0 - opponentWinProbabilities.get(contestRank);
               }
            }

            if (CONTEST_GAMMA < CONTEST_GAMMA_APPLY_THRESHOLD) {
               contestProbability = Math.pow(contestProbability, CONTEST_GAMMA);
            }

            double effectiveValue = item.value() * contestProbability * zoneValueFactor;
            if (!this.hostileOpponents.isEmpty() && this.hasKnockRisk(point, this.hostileOpponents)) {
               effectiveValue *= KNOCK_RISK_VALUE_FACTOR;
               if (flags != null) {
                  flags.append(KNOCK_SCORE_FLAG);
               }
            }

            for (sg.LootOpponentState nearbyOpponent : opponents) {
               Long hostileUntilTick = this.hostileUntilByOpponent.get(nearbyOpponent.id());
               if ((nearbyOpponent.hostile() || hostileUntilTick != null && hostileUntilTick > nowTick)
                  && nearbyOpponent.pos().flatDist(point) < HOSTILE_SCORE_RADIUS) {
                  effectiveValue *= HOSTILE_VALUE_FACTOR;
                  if (flags != null) {
                     flags.append(HOSTILE_SCORE_FLAG);
                  }
                  break;
               }
            }

            int lyingTicks = Math.max(0, pickupTicks - Math.max(0, item.readyIn()) - 1);
            double survivalProbability = Math.exp(-lyingTicks / LYING_SURVIVAL_TICKS);
            effectiveValue *= survivalProbability;
            if (flags != null && survivalProbability < SURVIVAL_FLAG_THRESHOLD) {
               flags.append(String.format(Locale.ROOT, SURVIVAL_SCORE_FLAG_FORMAT, survivalProbability));
            }

            double chainValue = 0.0;

            for (sg.LootCandidate chainItem : this.effectiveCandidates) {
               if (chainItem.id() != item.id()
                  && chainItem.landing() != null
                  && chainItem.point().flatDist(point) <= this.parameters.chainRadius()
                  && chainItem.readyIn() <= pickupTicks + 20) {
                  chainValue += chainItem.value()
                     * (attentionEnabled ? this.currentContestProbabilities.getOrDefault(chainItem.id(), 1.0) : 1.0);
               }
            }

            effectiveValue += Math.min(chainValue, item.value() * CHAIN_VALUE_CAP_FACTOR) * this.parameters.chainWeight();
            int exitOverheadTicks = Math.max(0, exitCost - this.playerExitCost) + this.dryRouteExitPenalty(exitCost);
            double fovPenaltyTicks = 0.0;
            double fovValueFactor = 1.0;
            double rate = effectiveValue
               / Math.max(MIN_SCORE_TIME_TICKS, pickupTicks + exitOverheadTicks);
            if (flags != null && exitCost > 0) {
               flags.append(EXIT_SCORE_FLAG)
                  .append(exitCost)
                  .append(exitOverheadTicks != exitCost ? "+" + exitOverheadTicks : "")
                  .append(' ');
            }

            double headingCosine = Double.NaN;
            if (this.parameters.fovPenalty() < 1.0
               && this.movementHeading != null
               && item.id() != this.targetItemId
               && player.pos().flatDist(point) > MIN_FOV_PENALTY_DISTANCE
               && arrivalTicks > 25
               && (!CLOSE_SWITCH_ENABLED || !this.isCloseItem(player, item))) {
               sg.PlanningVector3 itemDirection = player.pos().flatDirTo(point);
               double itemHeadingCosine = itemDirection.x() * this.movementHeading.x() + itemDirection.z() * this.movementHeading.z();
               headingCosine = itemHeadingCosine;
               if (itemHeadingCosine < FOV_SIDE_COSINE_THRESHOLD) {
                  if (FOV_TIME_PENALTY_ENABLED) {
                     fovPenaltyTicks += FOV_SIDE_TICKS;
                  } else {
                     rate *= this.parameters.fovPenalty();
                  }

                  if (flags != null) {
                     flags.append(FOV_SCORE_FLAG);
                  }
               }

               if (itemHeadingCosine < FOV_BACK_COSINE_THRESHOLD) {
                  if (FOV_TIME_PENALTY_ENABLED) {
                     fovPenaltyTicks += FOV_BACK_TICKS;
                     fovValueFactor = FOV_BACK_VALUE_FACTOR;
                  } else {
                     rate *= this.parameters.fovPenalty();
                  }

                  if (flags != null) {
                     flags.append(BACK_SCORE_FLAG);
                  }
               }

               if (fovPenaltyTicks > 0.0) {
                  rate = effectiveValue
                     * fovValueFactor
                     / Math.max(MIN_FOV_SCORE_TIME_TICKS, pickupTicks + exitOverheadTicks + fovPenaltyTicks);
               }
            }

            if (this.parameters.lookaheadWeight() > 0.0) {
               double bestLookaheadRate = 0.0;

               for (sg.LootCandidate nextItem : this.effectiveCandidates) {
                  if (nextItem.id() != item.id() && nextItem.landing() != null) {
                     Long nextBlockedUntilTick = this.noPickupUntilByItem.containsKey(nextItem.id())
                        ? this.noPickupUntilByItem.get(nextItem.id())
                        : this.blockedUntilByItem.get(nextItem.id());
                     if (nextBlockedUntilTick == null || nextBlockedUntilTick <= nowTick) {
                        sg.PlanningVector3 nextPoint = nextItem.point();
                        double nextDistance = nextPoint.flatDist(point);
                        if (!(nextDistance <= this.parameters.chainRadius()) && !(nextDistance > MAX_LOOKAHEAD_DISTANCE)) {
                           int nextTravelTicks = (int)Math.ceil(
                              this.travelTicks(point, nextPoint, this.effectivePlayerSpeed(player))
                           );
                           int nextExitCost = this.reachability == null
                              ? 0
                              : Math.max(0, this.reachability.getExitCost(nextPoint));
                           if (exitCost > 0 && nextExitCost == 0) {
                              nextTravelTicks = Math.max(nextTravelTicks, exitCost);
                           }

                           if (nextItem.readyIn() <= pickupTicks + nextTravelTicks + 30) {
                              int nextPickupTicks = Math.max(
                                    pickupTicks + nextTravelTicks, nextItem.readyIn()
                                 )
                                 + 1;
                              double nextContestProbability = 1.0;

                              for (sg.LootOpponentState nextOpponent : opponents) {
                                 if (!(nextOpponent.pos().flatDist(nextPoint) > this.parameters.rivalSight())) {
                                    double nextOpponentSpeed = this.effectiveOpponentSpeed(nextOpponent);
                                    int nextOpponentPickupTicks = Math.max(
                                          (int)Math.ceil(
                                                this.travelTicks(nextOpponent.pos(), nextPoint, nextOpponentSpeed)
                                             )
                                             + this.parameters.rivalReaction(),
                                          nextItem.readyIn()
                                       )
                                       + 1;
                                    nextContestProbability *= 1.0
                                       - 1.0 / (1.0 + Math.exp(-(nextPickupTicks - nextOpponentPickupTicks) / this.parameters.contestSoftness()));
                                 }
                              }

                              int nextLyingTicks = Math.max(
                                 0, nextPickupTicks - Math.max(0, nextItem.readyIn()) - 1
                              );
                              double nextEffectiveValue = nextItem.value()
                                 * nextContestProbability
                                 * Math.exp(-nextLyingTicks / LYING_SURVIVAL_TICKS);
                              double combinedRate = (effectiveValue + nextEffectiveValue)
                                 / Math.max(
                                    MIN_LOOKAHEAD_SCORE_TIME_TICKS,
                                    nextPickupTicks
                                       + Math.max(0, nextExitCost - this.playerExitCost)
                                       + this.dryRouteExitPenalty(nextExitCost)
                                 );
                              if (combinedRate > bestLookaheadRate) {
                                 bestLookaheadRate = combinedRate;
                              }
                           }
                        }
                     }
                  }
               }

               if (bestLookaheadRate > rate) {
                  rate += this.parameters.lookaheadWeight() * (bestLookaheadRate - rate);
                  if (flags != null) {
                     flags.append(LOOKAHEAD_SCORE_FLAG);
                  }
               }
            }

            Long abandonedAtTick = this.abandonedAtByItem.get(item.id());
            if (abandonedAtTick != null
               && item.id() != this.targetItemId
               && nowTick - abandonedAtTick < this.parameters.returnBlockTicks()
               && arrivalTicks > 25) {
               rate *= RETURN_BLOCK_RATE_FACTOR;
               if (flags != null) {
                  flags.append(RETURN_SCORE_FLAG);
               }
            }

            return new sg.AdaptiveLootPlanner.ScoredCandidate(
               item,
               pickupTicks,
               rate,
               contestProbability,
               arrivalTicks,
               effectiveValue,
               headingCosine,
               flags == null ? "" : flags.toString().trim(),
               exitCost
            );
         } else {
            return this.rejectCandidate(3);
         }
      } else {
         return this.rejectCandidate(0);
      }
   }

   public void setReactionLatencyTicks(int ticks) {
      this.reactionLatencyTicks = ticks;
   }

   private String formatDiagnostics(
      long nowTick,
      sg.LootPlayerState player,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents,
      sg.LootPlan plan
   ) {
      StringBuilder diagnostics = new StringBuilder(640);
      diagnostics.append(nowTick);
      diagnostics.append(
         String.format(
            Locale.ROOT,
            PLAYER_DIAGNOSTIC_FORMAT,
            player.pos().x(),
            player.pos().y(),
            player.pos().z(),
            player.vel().flatLen(),
            player.speed(),
            player.hp()
         )
      );
      if (this.dryRouteAvoidanceTicks > 0) {
         diagnostics.append(String.format(Locale.ROOT, DRY_ROUTE_DIAGNOSTIC_FORMAT, this.dryRouteAvoidanceTicks, this.movementSpeedFactor));
      }

      if (this.movementHeading != null) {
         diagnostics.append(String.format(Locale.ROOT, HEADING_DIAGNOSTIC_FORMAT, Math.toDegrees(Math.atan2(-this.movementHeading.x(), this.movementHeading.z()))));
      }

      diagnostics.append(ITEMS_DIAGNOSTIC_LABEL).append(items.size());
      StringBuilder rejections = new StringBuilder();

      for (int rejectionIndex = 0; rejectionIndex < this.rejectedCounts.length; rejectionIndex++) {
         if (this.rejectedCounts[rejectionIndex] > 0) {
            rejections.append(rejections.length() == 0 ? REJECTIONS_DIAGNOSTIC_LABEL : REJECTION_DIAGNOSTIC_SEPARATOR)
               .append(REJECTION_LABELS[rejectionIndex])
               .append(':')
               .append(this.rejectedCounts[rejectionIndex]);
         }
      }

      diagnostics.append(rejections);
      diagnostics.append(RIVALS_DIAGNOSTIC_LABEL).append(opponents.size());
      diagnostics.append(RIVAL_DIAGNOSTIC_SEPARATOR)
         .append(plan.kind())
         .append(' ')
         .append(plan.why())
         .append(TARGET_DIAGNOSTIC_LABEL)
         .append(plan.targetId())
         .append(ETA_DIAGNOSTIC_LABEL)
         .append(plan.etaTicks());
      if (plan.point() != null) {
         diagnostics.append(
            String.format(Locale.ROOT, PLAN_POINT_DIAGNOSTIC_FORMAT, plan.point().x(), plan.point().y(), plan.point().z())
         );
      }

      diagnostics.append(PLAN_DIAGNOSTIC_LABEL)
         .append(this.targetItemId)
         .append(TARGET_AGE_DIAGNOSTIC_LABEL)
         .append(this.targetItemId < 0 ? 0L : nowTick - this.targetCommittedAtTick)
         .append(DETOUR_DIAGNOSTIC_LABEL)
         .append(this.detourItemId)
         .append(SWITCH_COUNT_DIAGNOSTIC_LABEL)
         .append(this.targetSwitchCount)
         .append(EVADE_COUNT_DIAGNOSTIC_LABEL)
         .append(this.evasionCount)
         .append(ZONE_COUNT_DIAGNOSTIC_LABEL)
         .append(this.dangerZones.size())
         .append(String.format(Locale.ROOT, CALIBRATION_COUNTS_DIAGNOSTIC_FORMAT, this.contestCalibration, this.calibrationWins, this.calibrationLosses));
      if (this.currentDiagnosticEvents.length() > 0) {
         diagnostics.append(EVENTS_DIAGNOSTIC_SEPARATOR).append(this.currentDiagnosticEvents);
      }

      List<sg.AdaptiveLootPlanner.ScoredCandidate> sortedCandidates = new ArrayList<>(this.scoredCandidates);
      sortedCandidates.sort((left, right) -> Double.compare(right.rate, left.rate));
      diagnostics.append(CANDIDATES_DIAGNOSTIC_LABEL).append(sortedCandidates.size());
      int printedCandidates = 0;

      for (sg.AdaptiveLootPlanner.ScoredCandidate candidate : sortedCandidates) {
         boolean isCurrent = candidate.item.id() == this.targetItemId;
         if (printedCandidates < this.diagnosticCandidateLimit || isCurrent) {
            printedCandidates++;
            sg.LootCandidate item = candidate.item;
            sg.PlanningVector3 point = item.point();
            diagnostics.append(' ').append(item.id()).append(':');
            diagnostics.append(
               String.format(
                  Locale.ROOT,
                  CANDIDATE_DIAGNOSTIC_FORMAT,
                  player.pos().flatDist(point),
                  point.y() - player.pos().y(),
                  item.readyIn(),
                  candidate.arrivalTicks,
                  candidate.pickupTicks,
                  candidate.contestProbability,
                  candidate.effectiveValue,
                  candidate.rate
               )
            );
            if (!Double.isNaN(candidate.headingCosine)) {
               diagnostics.append(String.format(Locale.ROOT, HEADING_COSINE_DIAGNOSTIC_FORMAT, candidate.headingCosine));
            }

            if (!candidate.flags.isEmpty()) {
               diagnostics.append(CANDIDATE_FLAGS_DIAGNOSTIC_LABEL).append(candidate.flags.replace(' ', '+'));
            }

            if (!item.onGround()) {
               diagnostics.append(AIRBORNE_CANDIDATE_DIAGNOSTIC_FLAG);
            }
         }
      }

      return diagnostics.toString();
   }

   private double effectiveOpponentSpeed(sg.LootOpponentState opponent) {
      return (opponent.speed() > 0.0 ? opponent.speed() : this.parameters.rivalSpeed()) * RIVAL_APPROACH_FACTOR;
   }

   public void clearNavigationPoints() {
      this.evadePoint = null;
      this.zoneFleePoint = null;
      this.standbyPoint = null;
   }

   private boolean isCloseItem(sg.LootPlayerState player, sg.LootCandidate item) {
      sg.PlanningVector3 point = item.point();
      if (Math.abs(point.y() - player.pos().y()) >= MAX_CLOSE_ITEM_VERTICAL_DISTANCE) {
         return false;
      }

      double radius = Math.min(MAX_CLOSE_ITEM_RADIUS, Math.max(MIN_CLOSE_ITEM_RADIUS, CLOSE_ITEM_SPEED_LOOKAHEAD_TICKS * this.effectivePlayerSpeed(player)));
      double distance = player.pos().flatDist(point);
      if (distance <= radius) {
         return true;
      }

      Double initialDistance = this.initialDistanceByItem.get(item.id());
      return initialDistance != null
         && initialDistance <= radius
         && distance <= radius + CLOSE_ITEM_INITIAL_RADIUS_EXTENSION;
   }

   private sg.LootPlan chooseLandingDetourPlan(
      long nowTick,
      sg.LootPlayerState player,
      sg.AdaptiveLootPlanner.ScoredCandidate current,
      List<sg.AdaptiveLootPlanner.ScoredCandidate> candidates,
      sg.PlanningVector3 waitPoint
   ) {
      int readyTicks = current.item.readyIn();
      if (readyTicks < 12) {
         this.detourItemId = -1;
         return null;
      }

      sg.AdaptiveLootPlanner.ScoredCandidate bestDetour = null;

      for (int pass = 0; pass < 2 && bestDetour == null; pass++) {
         for (sg.AdaptiveLootPlanner.ScoredCandidate candidate : candidates) {
            if (candidate.item.id() != current.item.id()
               && (pass != 0 || candidate.item.id() == this.detourItemId)) {
               sg.PlanningVector3 point = candidate.item.point();
               if (candidate.exitCost <= 0 || this.playerNeedsExit(player)) {
                  int arrivalTicks = this.arrivalTicks(player, point);
                  if (candidate.item.readyIn() <= arrivalTicks + 3) {
                     int returnTicks = (int)Math.ceil(
                           this.travelTicks(point, waitPoint, this.effectivePlayerSpeed(player))
                        )
                        + 4;
                     if (arrivalTicks + returnTicks + 6 <= readyTicks
                        && !(candidate.rate * Math.max(LANDING_DETOUR_MIN_VALUE_TICKS, candidate.pickupTicks) < LANDING_DETOUR_MIN_VALUE_RATE)
                        && (bestDetour == null || candidate.rate > bestDetour.rate)) {
                        bestDetour = candidate;
                     }
                  }
               }
            }
         }
      }

      if (bestDetour == null) {
         this.detourItemId = -1;
         return null;
      }

      if (bestDetour.item.id() != this.detourItemId) {
         this.detourItemId = bestDetour.item.id();
         this.detourPickupSinceTick = NEW_LANDING_DETOUR_PICKUP_RESET_TICK;
         this.detourCount++;
      }

      sg.PlanningVector3 detourPoint = bestDetour.item.point();
      if (player.pos().flatDist(detourPoint) <= LANDING_DETOUR_PICKUP_DISTANCE) {
         if (this.detourPickupSinceTick < 0L) {
            this.detourPickupSinceTick = nowTick;
         } else if (nowTick - this.detourPickupSinceTick > LANDING_DETOUR_PICKUP_TIMEOUT_TICKS) {
            this.noPickupUntilByItem.put(bestDetour.item.id(), nowTick + LANDING_DETOUR_BLOCK_TICKS);
            this.detourItemId = -1;
            return null;
         }
      } else {
         this.detourPickupSinceTick = FAR_LANDING_DETOUR_PICKUP_RESET_TICK;
      }

      return new sg.LootPlan(
         sg.LootPlan.Kind.GOTO, detourPoint, bestDetour.item.id(), bestDetour.pickupTicks, LANDING_DETOUR_REASON
      );
   }

   @Override
   public String getName() {
      return POLICY_NAME;
   }

   private sg.AdaptiveLootPlanner.ScoredCandidate rejectCandidate(int rejectionIndex) {
      if (this.diagnosticCaptureActive) {
         this.rejectedCounts[rejectionIndex]++;
      }

      return null;
   }

   private static boolean segmentIntersectsZone(
      sg.PlanningVector3 from, sg.PlanningVector3 to, sg.PlanningVector3 center, double radius
   ) {
      double deltaX = to.x() - from.x();
      double deltaZ = to.z() - from.z();
      double lengthSquared = deltaX * deltaX + deltaZ * deltaZ;
      double projection = lengthSquared < MIN_SEGMENT_LENGTH_SQUARED
         ? 0.0
         : Math.max(
            0.0,
            Math.min(
               1.0,
               (
                     (center.x() - from.x()) * deltaX
                        + (center.z() - from.z()) * deltaZ
                  )
                  / lengthSquared
            )
         );
      double nearestDeltaX = from.x() + deltaX * projection - center.x();
      double nearestDeltaZ = from.z() + deltaZ * projection - center.z();
      return nearestDeltaX * nearestDeltaX + nearestDeltaZ * nearestDeltaZ
         < radius * radius;
   }

   public int getTargetItemId() {
      return this.targetItemId;
   }

   public void setDiagnosticSink(Consumer<String> sink) {
      this.diagnosticSink = sink;
   }

   public int remainingWaitTicks() {
      sg.LootPlan plan = this.lastPlan;
      if (plan != null && plan.kind() != sg.LootPlan.Kind.IDLE) {
         if (plan.kind() == sg.LootPlan.Kind.EVADE) {
            return 0;
         }

         if (plan.targetId() < 0) {
            return UNTARGETED_WAIT_REMAINING_TICKS;
         }

         for (sg.AdaptiveLootPlanner.ScoredCandidate candidate : this.scoredCandidates) {
            if (candidate.item.id() == plan.targetId()) {
               return Math.max(0, candidate.item.readyIn() - candidate.arrivalTicks);
            }
         }

         return 0;
      } else {
         return IDLE_WAIT_REMAINING_TICKS;
      }
   }

   private boolean hasKnockRiskAlongPath(sg.PlanningVector3 from, sg.PlanningVector3 direction, double distance) {
      for (double sampleDistance = FIRST_KNOCK_PATH_SAMPLE_DISTANCE;
         sampleDistance <= Math.min(LAST_KNOCK_PATH_SAMPLE_DISTANCE, distance - 1.0);
         sampleDistance += KNOCK_PATH_SAMPLE_STEP
      ) {
         sg.PlanningVector3 point = from.add(direction.scale(sampleDistance));
         if (this.reachability.canSimulateKnockFlight(point, point.add(direction.scale(KNOCK_PATH_BACKWARD_TRACE_DISTANCE)))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onAttacked(long nowTick, int attackerId) {
      if (attackerId >= 0) {
         this.attackedEvadeHoldUntilTick = nowTick + this.parameters.evadeHoldTicks();
         this.hostileUntilByOpponent.put(attackerId, nowTick + ATTACK_HOSTILITY_TICKS);
         this.hitTickHistory.addLast(new long[]{nowTick});
         this.hitPositionHistory.addLast(this.previousPlayerPosition);

         while (!this.hitTickHistory.isEmpty() && nowTick - ((long[])this.hitTickHistory.peekFirst())[0] > HIT_HISTORY_WINDOW_TICKS) {
            this.hitTickHistory.pollFirst();
            this.hitPositionHistory.pollFirst();
         }

         long nearbyHitCount = this.hitPositionHistory.stream().filter(hitPosition -> hitPosition.flatDist(this.previousPlayerPosition) < NEARBY_HIT_POSITION_RADIUS).count();
         if (this.hitTickHistory.size() >= 3 && nearbyHitCount >= MIN_NEARBY_HITS_FOR_ZONE) {
            this.dangerZones.removeIf(zone -> zone.center.flatDist(this.previousPlayerPosition) < zone.radius);
            this.dangerZones.add(new sg.AdaptiveLootPlanner.DangerZone(this.previousPlayerPosition, DANGER_ZONE_RADIUS, nowTick + DANGER_ZONE_LIFETIME_TICKS));
            this.zoneFleeUntilTick = nowTick + ATTACK_ZONE_FLEE_TICKS;
            this.zoneFleePoint = null;
            this.evadePoint = null;
            if (!ZONE_GRAB_ENABLED) {
               this.targetItemId = -1;
            }

            this.hitTickHistory.clear();
            this.hitPositionHistory.clear();
         }
      }
   }

   private boolean requiresDryRoute(sg.LootPlayerState player, sg.PlanningVector3 point) {
      return this.dryRouteAvoidanceTicks > 0
         && this.playerExitCost <= 0
         && this.reachability != null
         && (this.reachability.getWaterFraction(player.pos(), point) > 0.0 || this.reachability.getExitCost(point) > 0);
   }

   public void setDryRouteAvoidance(int ticks, double speedFactor) {
      this.dryRouteAvoidanceTicks = Math.max(0, ticks);
      this.movementSpeedFactor = Math.max(0.0, Math.min(1.0, speedFactor));
   }

   private double travelTicks(sg.PlanningVector3 from, sg.PlanningVector3 to, double speed) {
      double distance = from.flatDist(to);
      double deltaY = to.y() - from.y();
      double moveDistance = Math.max(0.0, distance - this.parameters.pickupRange());
      double ticksPerBlock = 1.0 / Math.max(MIN_TRAVEL_SPEED, speed);
      double waterFraction = this.reachability != null && !(moveDistance < MIN_WATER_ROUTE_DISTANCE) && this.playerExitCost > 0
         ? Math.max(
            0.0,
            Math.min(
               1.0,
               this.reachability
                  .getWaterFraction(
                     from,
                     new sg.PlanningVector3(
                        from.x()
                           + (to.x() - from.x()) * moveDistance / distance,
                        from.y(),
                        from.z()
                           + (to.z() - from.z()) * moveDistance / distance
                     )
                  )
            )
         )
         : 0.0;
      double flatTravelTicks = distance * ticksPerBlock
         + moveDistance * waterFraction * Math.max(0.0, SWIM_TICKS_PER_BLOCK - ticksPerBlock);
      double analyticTicks = Math.max(flatTravelTicks, Math.max(0.0, deltaY) * UPWARD_TRAVEL_TICKS_PER_BLOCK);
      if (deltaY < DOWNWARD_TRAVEL_HEIGHT_THRESHOLD) {
         analyticTicks += -deltaY * DOWNWARD_TRAVEL_TICKS_PER_BLOCK;
      }

      if (this.reachability != null) {
         int worldCost = this.reachability.getTravelCost(from, to, speed);
         if (worldCost >= 0) {
            double scaledWorldTicks = worldCost * this.currentBaseSpeed / Math.max(MIN_WORLD_COST_SPEED, speed);
            return Math.min(scaledWorldTicks, analyticTicks * WORLD_COST_ANALYTIC_CAP_FACTOR + WORLD_COST_ANALYTIC_CAP_PADDING);
         }
      }

      return analyticTicks;
   }

   public void blockItem(int itemId, long nowTick, int durationTicks) {
      this.blockedUntilByItem.put(itemId, nowTick + durationTicks);
      if (itemId == this.targetItemId) {
         this.targetItemId = -1;
         this.landingWaitSinceTick = BLOCKED_LANDING_WAIT_RESET_TICK;
      }
   }

   private boolean canGrabDuringZoneFlee(
      long nowTick,
      sg.LootPlayerState player,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents
   ) {
      sg.LootCandidate currentItem = null;

      for (sg.LootCandidate item : items) {
         if (item.id() == this.targetItemId) {
            currentItem = item;
            break;
         }
      }

      if (currentItem == null) {
         return false;
      } else {
         this.hostileOpponents = this.findNearbyHostileOpponents(nowTick, player, opponents);
         if (!this.hasKnockRisk(player.pos(), this.hostileOpponents) && !this.hasKnockRisk(currentItem.point(), this.hostileOpponents)) {
            this.inferOpponentIntents(items, opponents);
            boolean previousZoneGrabActive = this.zoneGrabActive;
            this.zoneGrabActive = true;
            sg.AdaptiveLootPlanner.ScoredCandidate candidate = this.scoreCandidate(
               nowTick, player, currentItem, items, opponents
            );
            this.zoneGrabActive = previousZoneGrabActive;
            return this.canGrabBeforeEvading(player, candidate);
         } else {
            return false;
         }
      }
   }

   public double getContestCalibration() {
      return this.contestCalibration;
   }

   private List<sg.LootCandidate> predictCandidateInterceptions(long nowTick, sg.LootPlayerState player, List<sg.LootCandidate> items) {
      if (this.reactionLatencyTicks < 0) {
         return items;
      }

      List<sg.LootCandidate> updatedItems = null;

      for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
         sg.LootCandidate item = items.get(itemIndex);
         sg.LootCandidate predictedItem = this.predictIntercept(nowTick, player, item);
         if (predictedItem != item) {
            if (updatedItems == null) {
               updatedItems = new ArrayList<>(items);
            }

            updatedItems.set(itemIndex, predictedItem);
         }
      }

      return updatedItems == null ? items : updatedItems;
   }

   private void appendDiagnosticEvent(String event) {
      if (this.diagnosticSink != null) {
         (this.diagnosticCaptureActive ? this.currentDiagnosticEvents : this.pendingDiagnosticEvents).append(' ').append(event);
      }
   }

   private static double minimumOpponentDistanceGain(sg.PlanningVector3 from, sg.PlanningVector3 to, List<sg.LootOpponentState> opponents) {
      double minimumGain = INITIAL_MIN_OPPONENT_DISTANCE_GAIN;

      for (sg.LootOpponentState opponent : opponents) {
         minimumGain = Math.min(
            minimumGain,
            to.flatDist(opponent.pos()) - from.flatDist(opponent.pos())
         );
      }

      return opponents.isEmpty() ? NO_OPPONENT_DISTANCE_GAIN : minimumGain;
   }

   private void calibrateMissingPredictions(long nowTick, sg.LootPlayerState player, List<sg.LootCandidate> items) {
      if (!this.predictedSuccessByItem.isEmpty()) {
         Set<Integer> visiblePredictionIds = new HashSet<>();

         for (sg.LootCandidate item : items) {
            if (this.predictedSuccessByItem.containsKey(item.id())) {
               visiblePredictionIds.add(item.id());
               this.missingPredictionSinceTickByItem.remove(item.id());
               this.lastPredictionStateByItem
                  .put(
                     item.id(),
                     new double[]{player.pos().flatDist(item.pos()), item.readyIn()}
                  );
            }
         }

         Iterator<Entry<Integer, Double>> predictionIterator = this.predictedSuccessByItem.entrySet().iterator();

         while (predictionIterator.hasNext()) {
            Entry<Integer, Double> predictionEntry = predictionIterator.next();
            int itemId = predictionEntry.getKey();
            if (!visiblePredictionIds.contains(itemId)) {
               Long missingSinceTick = this.missingPredictionSinceTickByItem.get(itemId);
               if (missingSinceTick == null) {
                  this.missingPredictionSinceTickByItem.put(itemId, nowTick);
               } else if (nowTick - missingSinceTick >= MISSING_PREDICTION_GRACE_TICKS) {
                  double[] lastState = this.lastPredictionStateByItem.get(itemId);
                  if (lastState != null
                     && lastState[0] <= MAX_CALIBRATION_LOSS_DISTANCE
                     && lastState[1] <= MAX_CALIBRATION_LOSS_READY_TICKS) {
                     this.calibrateContest(itemId, predictionEntry.getValue(), 0.0);
                  }

                  predictionIterator.remove();
                  this.missingPredictionSinceTickByItem.remove(itemId);
                  this.lastPredictionStateByItem.remove(itemId);
               }
            }
         }
      }
   }

   public void setReachability(sg.LootReachability reachability) {
      this.reachability = reachability;
   }

   @Override
   public void onItemLost(int itemId) {
      Double predictedProbability = this.predictedSuccessByItem.remove(itemId);
      this.missingPredictionSinceTickByItem.remove(itemId);
      this.lastPredictionStateByItem.remove(itemId);
      if (predictedProbability != null) {
         this.calibrateContest(itemId, predictedProbability, 0.0);
      }

      this.firstSeenTickByItem.remove(itemId);
      this.initialDistanceByItem.remove(itemId);
      this.rememberedCandidates.remove(itemId);
      if (itemId == this.targetItemId) {
         this.targetItemId = -1;
         this.landingWaitSinceTick = LOST_LANDING_WAIT_RESET_TICK;
      }

      if (itemId == this.detourItemId) {
         this.detourItemId = -1;
      }
   }

   private List<sg.LootOpponentState> findNearbyHostileOpponents(long nowTick, sg.LootPlayerState player, List<sg.LootOpponentState> opponents) {
      List<sg.LootOpponentState> hostiles = null;

      for (sg.LootOpponentState opponent : opponents) {
         Long hostileUntilTick = this.hostileUntilByOpponent.get(opponent.id());
         if ((opponent.hostile() || hostileUntilTick != null && hostileUntilTick > nowTick)
            && opponent.pos().flatDist(player.pos()) < HOSTILE_OPPONENT_SCAN_RADIUS) {
            if (hostiles == null) {
               hostiles = new ArrayList<>();
            }

            hostiles.add(opponent);
         }
      }

      return hostiles == null ? Collections.emptyList() : hostiles;
   }

   private void inferOpponentIntents(List<sg.LootCandidate> items, List<sg.LootOpponentState> opponents) {
      this.opponentIntents.clear();
      if (this.parameters.intentAware()) {
         for (sg.LootOpponentState opponent : opponents) {
            double speed = opponent.vel().flatLen();
            if (!(speed < MIN_OPPONENT_INTENT_SPEED)) {
               double headingX = opponent.vel().x() / speed;
               double headingZ = opponent.vel().z() / speed;
               sg.LootCandidate bestItem = null;
               double bestScore = 0.0;

               for (sg.LootCandidate item : items) {
                  if (item.landing() != null) {
                     sg.PlanningVector3 point = item.point();
                     double distance = opponent.pos().flatDist(point);
                     if (!(distance < 1.0) && !(distance > MAX_OPPONENT_INTENT_DISTANCE)) {
                        sg.PlanningVector3 direction = opponent.pos().flatDirTo(point);
                        double headingCosine = direction.x() * headingX
                           + direction.z() * headingZ;
                        if (!(headingCosine < MIN_OPPONENT_INTENT_HEADING_COSINE)) {
                           double score = headingCosine / (OPPONENT_INTENT_DISTANCE_OFFSET + distance);
                           if (bestItem == null || score > bestScore) {
                              bestItem = item;
                              bestScore = score;
                           }
                        }
                     }
                  }
               }

               if (bestItem != null) {
                  sg.PlanningVector3 targetPoint = bestItem.point();
                  int arrivalTicks = (int)Math.ceil(
                     this.travelTicks(opponent.pos(), targetPoint, this.effectiveOpponentSpeed(opponent))
                  );
                  this.opponentIntents
                     .put(
                        opponent.id(),
                        new sg.AdaptiveLootPlanner.OpponentIntent(
                           bestItem.id(),
                           targetPoint,
                           Math.max(arrivalTicks, bestItem.readyIn())
                        )
                     );
               }
            }
         }
      }
   }

   private sg.PlanningVector3 bestLootDirection(
      long nowTick,
      sg.LootPlayerState player,
      List<sg.LootCandidate> items,
      List<sg.LootOpponentState> opponents
   ) {
      sg.AdaptiveLootPlanner.ScoredCandidate bestCandidate = null;

      for (sg.LootCandidate item : items) {
         sg.AdaptiveLootPlanner.ScoredCandidate candidate = this.scoreCandidate(
            nowTick, player, item, items, opponents
         );
         if (candidate != null && (bestCandidate == null || candidate.rate > bestCandidate.rate)) {
            bestCandidate = candidate;
         }
      }

      return bestCandidate == null ? null : player.pos().flatDirTo(bestCandidate.item.point());
   }

   public AdaptiveLootPlanner(sg.LootPlanningParameters parameters, long seed) {
      this.lastTargetSwitchTick = INITIAL_TARGET_SWITCH_TICK;
      this.lastSeenTickByItem = new HashMap<>();
      this.interceptionTickByItem = new HashMap<>();
      this.missingTargetSinceTick = INITIAL_MISSING_TARGET_TICK;
      this.rememberedCandidates = new HashMap<>();
      this.effectiveCandidates = List.of();
      this.opponentIntents = new HashMap<>();
      this.attentionCacheTick = INITIAL_ATTENTION_CACHE_TICK;
      this.currentContestProbabilities = new HashMap<>();
      this.smoothedContestProbabilities = new HashMap<>();
      this.contestCalibration = 1.0;
      this.predictedSuccessByItem = new HashMap<>();
      this.missingPredictionSinceTickByItem = new HashMap<>();
      this.lastPredictionStateByItem = new HashMap<>();
      this.targetItemId = -1;
      this.waitOffset = sg.PlanningVector3.ZERO;
      this.landingWaitSinceTick = INITIAL_LANDING_WAIT_TICK;
      this.lastFidgetTick = INITIAL_FIDGET_TICK;
      this.pickupAttemptSinceTick = INITIAL_PICKUP_ATTEMPT_TICK;
      this.threatHoldUntilByOpponent = new HashMap<>();
      this.attackedEvadeHoldUntilTick = INITIAL_ATTACKED_HOLD_TICK;
      this.evadePointCreatedAtTick = INITIAL_EVADE_POINT_TICK;
      this.hitTickHistory = new ArrayDeque<>();
      this.hitPositionHistory = new ArrayDeque<>();
      this.landingCenterUpdatedAtTick = INITIAL_LANDING_CENTER_TICK;
      this.dangerZones = new ArrayList<>();
      this.zoneFleeUntilTick = INITIAL_ZONE_FLEE_TICK;
      this.healthHistory = new ArrayDeque<>();
      this.detourItemId = -1;
      this.detourPickupSinceTick = INITIAL_DETOUR_PICKUP_TICK;
      this.measuredPace = INITIAL_MEASURED_PACE;
      this.previousPaceTick = INITIAL_PACE_TICK;
      this.currentBaseSpeed = DEFAULT_BASE_SPEED;
      this.reactionLatencyTicks = 10;
      this.movementSpeedFactor = 1.0;
      this.evasionCooldownUntilTick = INITIAL_EVASION_COOLDOWN_TICK;
      this.closingThreatUntilByOpponent = new HashMap<>();
      this.previousPlayerPosition = sg.PlanningVector3.ZERO;
      this.currentDiagnosticEvents = new StringBuilder();
      this.scoredCandidates = List.of();
      this.rejectedCounts = new int[REJECTION_LABELS.length];
      this.diagnosticCandidateLimit = 6;
      this.pendingDiagnosticEvents = new StringBuilder();
      this.hostileOpponents = Collections.emptyList();
      this.standbyPointCreatedAtTick = INITIAL_STANDBY_POINT_TICK;
      this.standbyPauseUntilTick = INITIAL_STANDBY_PAUSE_TICK;
      this.parameters = parameters;
      this.random = new Random(seed);
      this.initialRandomAngle = this.random.nextDouble() * INITIAL_RANDOM_ANGLE_HALF_TURN * INITIAL_RANDOM_ANGLE_TURN_FACTOR;
   }

   private static int findPathArrivalTick(sg.PlanningVector3[] path, int startTick, sg.PlanningVector3 point) {
      for (int tick = Math.max(1, startTick);
         tick <= path.length;
         tick++
      ) {
         if (path[tick - 1].flatDist(point) <= 1.0) {
            return tick;
         }
      }

      return path.length;
   }

   private int dryRouteExitPenalty(int exitCost) {
      return exitCost > 0 && this.playerExitCost == 0 ? (int)Math.round(this.dryRouteAvoidanceTicks * (1.0 - this.movementSpeedFactor)) : 0;
   }

   private static final class ScoredCandidate {
      final sg.LootCandidate item;
      final int pickupTicks;
      final double rate;
      final double contestProbability;
      final int arrivalTicks;
      final double effectiveValue;
      final double headingCosine;
      final String flags;
      final int exitCost;

      ScoredCandidate(sg.LootCandidate item, int pickupTicks, double rate, double contestProbability) {
         this(item, pickupTicks, rate, contestProbability, 0, 0.0, Double.NaN, "", 0);
      }

      ScoredCandidate(
         sg.LootCandidate item,
         int pickupTicks,
         double rate,
         double contestProbability,
         int arrivalTicks,
         double effectiveValue,
         double headingCosine,
         String flags,
         int exitCost
      ) {
         this.exitCost = exitCost;
         this.item = item;
         this.pickupTicks = pickupTicks;
         this.rate = rate;
         this.contestProbability = contestProbability;
         this.arrivalTicks = arrivalTicks;
         this.effectiveValue = effectiveValue;
         this.headingCosine = headingCosine;
         this.flags = flags;
      }
   }

   private record OpponentIntent(int itemId, sg.PlanningVector3 point, int eta) {
   }

   private static final class DangerZone {
      final sg.PlanningVector3 center;
      final double radius;
      final long expiresAtTick;

      DangerZone(sg.PlanningVector3 center, double radius, long expiresAtTick) {
         this.center = center;
         this.radius = radius;
         this.expiresAtTick = expiresAtTick;
      }
   }
}
