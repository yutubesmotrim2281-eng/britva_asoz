package britva.client.module.impl.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AutoLooterPolicy {
   static final double ч诶 = 1.5;
   static final long БУ = 500L;
   static final int ЙМ = 2;
   static final long Б8 = 250L;
   static final long Б5 = 400L;
   static final long Б衣 = 2000L;
   static final long[] CHEST_RETRY_BACKOFF_MILLIS = new long[]{AutoLooterPolicy.FIRST_RETRY_BACKOFF_MILLIS, AutoLooterPolicy.SECOND_RETRY_BACKOFF_MILLIS, AutoLooterPolicy.THIRD_RETRY_BACKOFF_MILLIS};
   static final long БЪ = 800L;
   static final long БЧ = 3000L;
   static final long Бп = 8000L;
   static final double ч6 = 1.8;
   static final double чг = 8.0;
   static final long БР = 8000L;
   static final long БМ = 20000L;
   static final double чл = 2.5;
   static final double чХ = 0.45;
   public static final double чЦ = 15.0;
   public static final double чъ = 10.0;
   public static final int Йб = 80;
   public static final double чя = 5.0;
   public static final double чЭ = 6.0;
   public static final int ЙГ = 2;
   public static final long Бб = 150L;
   public static final double чД = 28.0;
   public static final double ч弟 = 1.0;
   public static final int ЙЕ = 2;
   private static final Pattern KILLER_PATTERN = Pattern.compile(AutoLooterPolicy.KILLER_MESSAGE_REGEX);
   public static final long БГ = 1200000L;
   public static final double чт = 24.0;
   public static final double ч7 = 0.25;
   public static final double чщ = 14.0;
   public static final double чЖ = 20.0;
   public static final long БЕ = 2000L;
   public static final double чЩ = 48.0;
   public static final double чl = 10.0;
   public static final long Бю = 6000L;
   public static final long БТ = 700L;
   public static final long БН = 120000L;
   public static final long БИ = 300L;
   public static final double чВ = 7.0;
   public static final int Йю = 2;
   public static final long БА = 350L;
   public static final double ч9 = 160.0;
   public static final long БЯ = 30000L;
   public static final long БO = 20000L;
   public static final double чх = 0.2;
   public static final double чЫ = 0.25;
   public static final long Бф = 1500L;
   public static final double чУ = 6.0;
   public static final long Бы = 600000L;
   public static final double ч8 = 0.6;
   public static final long Бь = 8000L;
   public static final double ч5 = 20.0;
   public static final long Б必 = 10000L;
   public static final long Б0 = 6000L;
   public static final long Бс = 30000L;
   public static final double ч衣 = 16.0;
   public static final double чЪ = 24.0;
   public static final int ЙТ = 10;
   public static final int ЙН = 4;
   public static final double чЧ = 16.0;
   public static final long Бу = 5000L;
   public static final double чп = 160.0;
   public static final double чР = 12.0;
   public static final long Б3 = 3000L;
   public static final long БП = 180000L;
   public static final long Бэ = 240000L;
   public static final double чМ = 0.4;
   public static final double чб = 1.62;
   public static final double чГ = 3.9;
   public static final double чЕ = 4.7;
   public static final int ЙИ = 4;
   public static final long Б1 = 180000L;
   public static final double чю = 0.7;
   public static final long БО = 60000L;
   public static final long Бз = 600L;
   public static final long БС = 20000L;
   public static final int ЙА = 150;
   public static final int ЙЯ = 9;
   public static final double чТ = 12.0;
   public static final int ЙO = 8;
   public static final double чН = 3.0;
   public static final long БЗ = 4000L;
   public static final long БЮ = 10000L;
   public static final double чИ = 2.0;
   public static final double чА = 48.0;
   public static final double чЯ = 1.25;
   public static final double чO = 20.0;
   public static final long БЛ = 6000L;
   public static final long Б_ = 3000L;
   public static final int Йф = 3;
   public static final double чф = 4.3;
   public static final double чы = 1.3;
   public static final double чь = 15.0;
   public static final double ч必 = 20.0;
   public static final double ч0 = 10.0;
   public static final double чс = 1.4;
   public static final long Бм = 300000L;
   public static final long БШ = 1500L;
   public static final double чу = 1.4;
   public static final double ч3 = 25.0;
   public static final double чП = 4.0;
   public static final long Бд = 12L;
   public static final double чэ = 0.25;
   public static final long longValue51 = 2500L;
   public static final double ч1 = 8.0;
   public static final double чО = 7.0;
   public static final double чз = 28.0;
   public static final double чС = 28.0;
   public static final double чЗ = 6.0;
   public static final double чЮ = 3.0;
   public static final double чЛ = 8.0;
   public static final double ч_ = 26.0;
   static final double чм = 4.5;
   static final double чШ = 6.0;
   static final long longValue26 = 12000L;
   static final long longValue = 1500L;
   private static final long CONTENTS_SETTLE_TIMEOUT_MILLIS = 2000L;
   private static final long EMPTY_CONTENTS_SETTLE_MILLIS = 400L;
   private static final long CONTENTS_CHANGE_SETTLE_MILLIS = 250L;
   private static final double MIN_DIRECTION_COSINE = -1.0;
   private static final double DIRECTION_PENALTY_DIVISOR = 2.0;
   private static final double DIRECTION_DISTANCE_PENALTY = 0.8;
   private static final double DIRECTION_FIXED_PENALTY = 8.0;
   private static final double DETOUR_TIME_RESERVE_SECONDS = 1.5;
   private static final double MIN_ALIGNMENT_COSINE = -1.0;
   private static final double ALIGNMENT_WEIGHT = 1.5;
   private static final double ALIGNMENT_DIVISOR = 2.0;
   private static final double CALM_WARDEN_DISTANCE = 10.0;
   private static final double MIN_CALM_DETOUR_MARGIN = 6.0;
   private static final double CALM_TRAVEL_DISTANCE = 10.0;
   private static final double MIN_CALM_TRAVEL_MARGIN = 5.0;
   private static final String CHECK_MESSAGE_PREFIX = "Вы были вызваны на проверку";
   private static final String KICK_MESSAGE_PREFIX = "Вы были кикнуты";
   private static final String BAN_MESSAGE_PREFIX = "ВЫ ЗАБАНЕНЫ";
   private static final String BAN_MESSAGE_MARKER = "ВЫ ЗАБАНЕНЫ";
   private static final long MIN_REPATH_STALL_MILLIS = 150L;
   private static final double ANGRY_WARDEN_RANGE = 28.0;
   private static final double CLICK_REACH_RESERVE = 0.25;
   private static final double MIN_FLEE_DISTANCE = 20.0;
   private static final double FLEE_DISTANCE_EXTRA = 14.0;
   private static final long LONG_REPATH_INTERVAL_MILLIS = 6000L;
   private static final long SHORT_REPATH_INTERVAL_MILLIS = 700L;
   private static final double THREAT_DISTANCE_NORMALIZER = 15.0;
   private static final double WARDEN_DISTANCE_NORMALIZER = 24.0;
   private static final long POST_COMBAT_GRACE_MILLIS = 300L;
   private static final double NEAR_PLAYER_RANGE = 7.0;
   private static final double NEAR_WARDEN_RANGE = 28.0;
   private static final double RETURN_SAFE_PLAYER_DISTANCE = 7.0;
   private static final long RETURN_DAMAGE_GRACE_MILLIS = 2500L;
   private static final long POST_TIMER_MARGIN_MILLIS = 30000L;
   private static final long RECENT_CHEST_READ_MILLIS = 20000L;
   private static final double FAST_OBSERVATION_RANGE = 6.0;
   private static final long FAST_OBSERVATION_MILLIS = 1500L;
   private static final long RECENT_READY_OBSERVATION_MILLIS = 600000L;
   private static final long MODE_SWITCH_GRACE_MILLIS = 8000L;
   private static final long HUB_PREPARE_MILLIS = 6000L;
   private static final long HUB_RETURN_RESERVE_MILLIS = 10000L;
   private static final long MIN_HUB_WAIT_MILLIS = 30000L;
   private static final double CALM_TOUR_WARDEN_DISTANCE = 16.0;
   private static final double CALM_TOUR_PLAYER_DISTANCE = 24.0;
   private static final long HUB_PROGRESS_GRACE_MILLIS = 5000L;
   private static final long HUB_RETURN_GRACE_MILLIS = 5000L;
   private static final long MIN_APPROACH_TIMEOUT_MILLIS = 12000L;
   private static final double APPROACH_DISTANCE_MULTIPLIER = 1.3;
   private static final double APPROACH_SPEED = 4.3;
   private static final double APPROACH_MILLIS_PER_SECOND = 1000.0;
   private static final long APPROACH_TIMEOUT_EXTRA_MILLIS = 4000L;
   private static final double APPROACH_NEAR_DISTANCE = 4.5;
   private static final long STUCK_APPROACH_GRACE_MILLIS = 700L;
   private static final long INVALID_APPROACH_GRACE_MILLIS = 1500L;
   private static final long LONG_PATH_PROGRESS_MILLIS = 3000L;
   private static final long APPROACH_TIMEOUT_MULTIPLIER = 3L;
   private static final double TARGET_CELL_CENTER_X = 0.5;
   private static final double TARGET_CELL_CENTER_Y = 0.5;
   private static final double TARGET_CELL_CENTER_Z = 0.5;
   private static final double CANDIDATE_CELL_CENTER_X = 0.5;
   private static final double CANDIDATE_EYE_HEIGHT = 1.62;
   private static final double CANDIDATE_CELL_CENTER_Z = 0.5;
   private static final double MAX_INTERACTION_DISTANCE_SQUARED = 15.209999999999999;
   private static final double TRACE_TARGET_CENTER_X = 0.5;
   private static final double TRACE_TARGET_CENTER_Y = 0.5;
   private static final double TRACE_TARGET_CENTER_Z = 0.5;
   private static final double TRACE_STEP_DISTANCE = 0.1;
   private static final double LARGE_HEIGHT_TRAVEL_MULTIPLIER = 2.2;
   private static final double SMALL_HEIGHT_TRAVEL_MULTIPLIER = 1.3;
   private static final double FEASIBILITY_MILLIS_PER_SECOND = 1000.0;
   private static final double FEASIBILITY_TIME_RESERVE_SECONDS = 2.0;
   private static final long RECENT_TIMER_EXPIRY_MILLIS = 180000L;
   private static final long OPEN_TIMER_STALE_MILLIS = 60000L;
   private static final long IDLE_PATH_GRACE_MILLIS = 600L;
   private static final long MIN_LOOT_APPROACH_TIMEOUT_MILLIS = 20000L;
   private static final double LOOT_ETA_TIMEOUT_MULTIPLIER = 2.5;
   private static final double LOOT_ETA_MILLIS_PER_SECOND = 1000.0;
   private static final long LOOT_TIMEOUT_EXTRA_MILLIS = 10000L;
   private static final long RETRY_TIMEOUT_EXTRA_MILLIS = 5000L;
   private static final long MIN_PREVIEW_CLICK_MILLIS = 400L;
   private static final long PREVIEW_CLICK_LATENCY_EXTRA_MILLIS = 200L;
   private static final long MIN_PREVIEW_WINDOW_MILLIS = 1000L;
   private static final long PREVIEW_WINDOW_LATENCY_EXTRA_MILLIS = 700L;
   private static final long MIN_LOOT_REFRESH_MILLIS = 2000L;
   private static final long LOOT_REFRESH_LATENCY_MULTIPLIER = 4L;
   private static final long MIN_OPEN_CLICK_MILLIS = 2500L;
   private static final long OPEN_CLICK_LATENCY_MULTIPLIER = 3L;
   private static final long MIN_LAG_ADJUSTED_DELAY_MILLIS = 200L;
   private static final double LATENCY_SECONDS_DIVISOR = 1000.0;
   private static final double CALM_WARDEN_RANGE = 15.0;
   private static final double HIGH_ANGER_WARDEN_RANGE = 28.0;
   private static final long RECENT_DAMAGE_MILLIS = 10000L;
   private static final double TRAVEL_DISTANCE_MULTIPLIER = 1.3;
   private static final double TRAVEL_SPEED = 4.3;
   private static final double TRAVEL_MILLIS_PER_SECOND = 1000.0;
   private static final double TRAVEL_DISTANCE_RESERVE = 4.0;
   private static final double TRAVEL_TIME_BASE_MILLIS = 6000.0;
   private static final long WAIT_DISTANCE_GRACE_MILLIS = 6000L;
   private static final double WAIT_DISTANCE_MILLIS_PER_SECOND = 1000.0;
   private static final double MIN_WAIT_DISTANCE = 20.0;
   private static final double MAX_WAIT_DISTANCE = 160.0;
   private static final double WAIT_DISTANCE_SPEED = 4.3;
   private static final double WAIT_DISTANCE_SPEED_DIVISOR = 2.0;
   private static final double WAIT_DISTANCE_MULTIPLIER = 1.3;
   private static final double MIN_PROJECTION_LENGTH = 0.1;
   private static final double FOLLOWING_PLAYER_EXIT_RANGE = 20.0;
   private static final double FOLLOWING_PLAYER_ENTER_RANGE = 15.0;
   private static final double TRAVEL_ETA_MULTIPLIER = 1.4;
   private static final double COMBAT_SECONDS_RESERVE = 12.0;
   private static final double LOW_CURRENT_VALUE_THRESHOLD = 8.0;
   private static final long RECENT_DROP_WINDOW_MILLIS = 2500L;
   private static final double MIN_REFERENCE_DROP_FRACTION = 0.25;
   private static final double MIN_ENTITY_COMBAT_TIME = 7.0;
   private static final double UNSAFE_PLAYER_RANGE = 15.0;
   private static final double UNSAFE_WARDEN_RANGE = 28.0;
   private static final double CHEST_DETOUR_TIME_RESERVE_SECONDS = 6.0;
   private static final double CHEST_DETOUR_SECOND_RESERVE = 3.0;
   private static final double STATIC_MOVEMENT_STALL_MILLIS = 26.0;
   private static final double MOVING_REPATH_STALL_MILLIS = 8.0;
   private static final double NEAR_APPROACH_DISTANCE = 4.5;
   private static final long STUCK_APPROACH_MILLIS = 700L;
   private static final long INVALID_APPROACH_MILLIS = 1500L;
   private static final long MAX_APPROACH_MILLIS = 12000L;
   private static final double SORT_CELL_CENTER_X = 0.5;
   private static final double SORT_CELL_CENTER_Z = 0.5;
   private static final double SORT_HEIGHT_WEIGHT = 4.0;
   private static final long FIRST_RETRY_BACKOFF_MILLIS = 600000L;
   private static final long SECOND_RETRY_BACKOFF_MILLIS = 1200000L;
   private static final long THIRD_RETRY_BACKOFF_MILLIS = 1800000L;
   private static final String KILLER_MESSAGE_REGEX = "Вас убил\\s+([A-Za-z0-9_]{3,16})";

   public static boolean canFitChestDetourWithReturnReserve(
      double firstTravelSeconds, double secondTravelSeconds, double availableSeconds, double reserveSeconds
   ) {
      return canFitChestDetour(firstTravelSeconds, secondTravelSeconds, availableSeconds - CHEST_DETOUR_SECOND_RESERVE, reserveSeconds);
   }

   public static boolean isWithinRecentDamageWindow(long elapsedMillis) {
      return elapsedMillis >= 0L && elapsedMillis <= RECENT_DAMAGE_MILLIS;
   }

   public static long getChestObservationDelay(double distance, boolean fastObservation, long fallbackDelay) {
      return distance <= FAST_OBSERVATION_RANGE && fastObservation ? FAST_OBSERVATION_MILLIS : fallbackDelay;
   }

   public static long getLagAdjustedClickDelay(long baseDelay, int latencyMillis) {
      return Math.max(MIN_LAG_ADJUSTED_DELAY_MILLIS, baseDelay - Math.max(0, latencyMillis - 150));
   }

   public static List<int[]> findChestInteractionCells(
      AutoLooterPolicy.Cells cells,
      int targetX,
      int targetY,
      int targetZ,
      double playerX,
      double playerY,
      double playerZ
   ) {
      List<int[]> candidates = new ArrayList<>();
      double targetCenterX = targetX + TARGET_CELL_CENTER_X;
      double targetCenterY = targetY + TARGET_CELL_CENTER_Y;
      double targetCenterZ = targetZ + TARGET_CELL_CENTER_Z;

      for (int offsetY = -2; offsetY <= 1; offsetY++) {
         for (int offsetX = -4; offsetX <= 4; offsetX++) {
            for (int offsetZ = -4; offsetZ <= 4; offsetZ++) {
               int candidateX = targetX + offsetX;
               int candidateY = targetY + offsetY;
               int candidateZ = targetZ + offsetZ;
               if (cells.isWalkable(candidateX, candidateY, candidateZ)) {
                  double eyeX = candidateX + CANDIDATE_CELL_CENTER_X;
                  double eyeY = candidateY + CANDIDATE_EYE_HEIGHT;
                  double eyeZ = candidateZ + CANDIDATE_CELL_CENTER_Z;
                  double deltaX = targetCenterX - eyeX;
                  double deltaY = targetCenterY - eyeY;
                  double deltaZ = targetCenterZ - eyeZ;
                  if (!(
                        deltaX * deltaX
                              + deltaY * deltaY
                              + deltaZ * deltaZ
                           > MAX_INTERACTION_DISTANCE_SQUARED
                     )
                     && hasUnblockedCellRay(
                        cells,
                        eyeX,
                        eyeY,
                        eyeZ,
                        targetX,
                        targetY,
                        targetZ
                     )) {
                     candidates.add(new int[]{candidateX, candidateY, candidateZ});
                  }
               }
            }
         }
      }

      candidates.sort(
         Comparator.comparingDouble(
            cell -> {
               double deltaX = cell[0] + SORT_CELL_CENTER_X - playerX;
               double deltaZ = cell[2] + SORT_CELL_CENTER_Z - playerZ;
               return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
                  + SORT_HEIGHT_WEIGHT * Math.abs(cell[1] - playerY);
            }
         )
      );
      return candidates;
   }

   public static boolean isTimestampAfter(long eventAt, long startedAt) {
      return eventAt > startedAt;
   }

   public static boolean canScheduleHubBreak(boolean allowed, long progressElapsed, long returnElapsed) {
      return allowed && progressElapsed >= HUB_PROGRESS_GRACE_MILLIS && returnElapsed >= HUB_RETURN_GRACE_MILLIS;
   }

   static boolean canAbandonApproach(long elapsedMillis, double distance, boolean stuck, boolean invalidTarget) {
      if (distance <= NEAR_APPROACH_DISTANCE) {
         return true;
      } else if (stuck && elapsedMillis > STUCK_APPROACH_MILLIS) {
         return true;
      } else {
         return invalidTarget && elapsedMillis > INVALID_APPROACH_MILLIS ? true : elapsedMillis > MAX_APPROACH_MILLIS;
      }
   }

   public static String extractKillerName(String message) {
      if (message == null) {
         return null;
      }

      Matcher matcher = KILLER_PATTERN.matcher(message);
      return matcher.find() ? matcher.group(1) : null;
   }

   static String stripLeadingDecoration(String text) {
      if (text == null) {
         return "";
      }

      int offset;
      for (offset = 0; offset < text.length(); offset++) {
         char character = text.charAt(offset);
         if (!Character.isWhitespace(character) && (character < 9472 || character > 9599)) {
            break;
         }
      }

      return text.substring(offset);
   }

   public static boolean hasCalmWardenDetourWindow(double wardenDistance, int anger, boolean retreating, double timeMargin) {
      return !retreating && !(wardenDistance > CALM_WARDEN_DISTANCE) && anger < 80
         ? timeMargin >= MIN_CALM_DETOUR_MARGIN
         : false;
   }

   public static boolean isWithinClickReach(double distance, double reach) {
      return distance <= reach - CLICK_REACH_RESERVE;
   }

   public static boolean isLowOrRecentlyDropped(double currentValue, double previousValue, double referenceValue, long elapsedMillis) {
      return currentValue <= LOW_CURRENT_VALUE_THRESHOLD
         ? true
         : elapsedMillis <= RECENT_DROP_WINDOW_MILLIS && previousValue - currentValue >= referenceValue * MIN_REFERENCE_DROP_FRACTION;
   }

   public static boolean isChestOpeningPending(boolean timedTarget, long opensAt, long nowMillis) {
      return timedTarget && opensAt > nowMillis;
   }

   public static long getRetryTimeout(long baseTimeout, int retryMultiplier) {
      return baseTimeout * retryMultiplier + RETRY_TIMEOUT_EXTRA_MILLIS;
   }

   public static boolean hasSafeReturnWindow(double playerDistance, long sinceDamage, boolean safeZone) {
      return playerDistance > RETURN_SAFE_PLAYER_DISTANCE && sinceDamage > RETURN_DAMAGE_GRACE_MILLIS && !safeZone;
   }

   public static long updateProximityObservationTime(long observedAt, double distance, double maxDistance, long nowMillis) {
      if (distance > maxDistance) {
         return 0L;
      } else {
         return observedAt == 0L ? nowMillis : observedAt;
      }
   }

   public static long getLootRefreshTimeout(int latencyMillis) {
      return Math.max(MIN_LOOT_REFRESH_MILLIS, LOOT_REFRESH_LATENCY_MULTIPLIER * latencyMillis);
   }

   public static boolean isChestTimerRecentlyExpired(long expiredAt, long nowMillis) {
      return expiredAt != 0L && nowMillis - expiredAt < RECENT_TIMER_EXPIRY_MILLIS;
   }

   public static long getHubReturnDeadline(long opensAt, long travelMillis) {
      return opensAt - HUB_PREPARE_MILLIS - travelMillis - HUB_RETURN_RESERVE_MILLIS;
   }

   private AutoLooterPolicy() {
   }

   public static boolean hasCalmWardenTravelWindow(double wardenDistance, int anger, boolean retreating, double timeMargin) {
      if (retreating) {
         return false;
      } else if (wardenDistance > CALM_TRAVEL_DISTANCE) {
         return false;
      } else {
         return anger > 0 && anger < 80 ? timeMargin > MIN_CALM_TRAVEL_MARGIN : false;
      }
   }

   public static boolean isBanMessage(String message) {
      String strippedMessage = stripLeadingDecoration(message);
      return (strippedMessage.startsWith(KICK_MESSAGE_PREFIX) || strippedMessage.startsWith(BAN_MESSAGE_PREFIX)) && strippedMessage.contains(BAN_MESSAGE_MARKER);
   }

   static boolean areContainerContentsSettled(long nowMillis, long openedAt, long changedAt, int remainingStacks) {
      if (nowMillis - openedAt >= CONTENTS_SETTLE_TIMEOUT_MILLIS) {
         return true;
      } else {
         return remainingStacks == 0
            ? nowMillis - openedAt >= EMPTY_CONTENTS_SETTLE_MILLIS
            : nowMillis - changedAt >= CONTENTS_CHANGE_SETTLE_MILLIS;
      }
   }

   public static boolean isPostCombatGraceElapsed(boolean inCombat, long elapsedMillis) {
      return !inCombat && elapsedMillis >= POST_COMBAT_GRACE_MILLIS;
   }

   public static boolean isChestTimedOrRecentlyReady(long opensAt, long readyAt, long nowMillis) {
      return opensAt > nowMillis || isReadyObservationRecent(readyAt, nowMillis);
   }

   static boolean canAbandonApproach(
      long elapsedMillis,
      double distance,
      boolean stuck,
      boolean invalidTarget,
      long pathTimeoutMillis,
      long pathTravelMillis
   ) {
      if (distance <= APPROACH_NEAR_DISTANCE) {
         return true;
      } else if (stuck && elapsedMillis > STUCK_APPROACH_GRACE_MILLIS) {
         return true;
      } else {
         return invalidTarget && elapsedMillis > INVALID_APPROACH_GRACE_MILLIS
            ? true
            : elapsedMillis > pathTimeoutMillis
               && (pathTravelMillis > LONG_PATH_PROGRESS_MILLIS || elapsedMillis > APPROACH_TIMEOUT_MULTIPLIER * pathTimeoutMillis);
      }
   }

   public static boolean canReachBeforeOpening(double distance, int heightDelta, long remainingMillis, double travelSpeed) {
      return distance * getHeightTravelMultiplier(heightDelta) / travelSpeed <= remainingMillis / FEASIBILITY_MILLIS_PER_SECOND + FEASIBILITY_TIME_RESERVE_SECONDS;
   }

   public static boolean isChestReadRecent(long readAt, long nowMillis) {
      return readAt != 0L && nowMillis - readAt < RECENT_CHEST_READ_MILLIS;
   }

   public static double getLatencySecondsReserve(int latencyMillis) {
      return Math.max(0, latencyMillis - 150) / LATENCY_SECONDS_DIVISOR;
   }

   public static boolean shouldRetreatFromWarden(boolean threatPresent, boolean retreating, int anger, boolean sonicThreat) {
      return threatPresent && (retreating || anger >= 80 || sonicThreat);
   }

   public static int getApproachRadiusForHeight(int heightDelta) {
      return Math.abs(heightDelta) >= 4 ? 10 : 2;
   }

   public static boolean exceedsTimeoutWithMargin(long elapsedMillis, long baseTimeout) {
      return elapsedMillis > Math.max(0L, baseTimeout) + POST_TIMER_MARGIN_MILLIS;
   }

   public static int getPlayerAvoidanceAction(double playerDistance, boolean alreadyFollowing, boolean avoidPlayers, boolean combatClear) {
      if (!avoidPlayers) {
         return 0;
      } else {
         double avoidanceRange = alreadyFollowing ? FOLLOWING_PLAYER_EXIT_RANGE : FOLLOWING_PLAYER_ENTER_RANGE;
         if (playerDistance >= avoidanceRange) {
            return 0;
         } else {
            return avoidPlayers && !combatClear ? 2 : 1;
         }
      }
   }

   static double scoreDirectionalDistance(double distance, double directionCosine) {
      double cosine = Math.max(MIN_DIRECTION_COSINE, Math.min(1.0, directionCosine));
      double backwardFraction = (1.0 - cosine) / DIRECTION_PENALTY_DIVISOR;
      return distance * (1.0 + DIRECTION_DISTANCE_PENALTY * backwardFraction) + DIRECTION_FIXED_PENALTY * backwardFraction;
   }

   public static boolean canWaitInHubForOpening(
      long nowMillis, long opensAt, long travelMillis, boolean inCombat, boolean busy
   ) {
      return inCombat && !busy && getHubReturnDeadline(opensAt, travelMillis) - nowMillis >= MIN_HUB_WAIT_MILLIS;
   }

   public static boolean isReadyObservationRecent(long readyAt, long nowMillis) {
      return readyAt != 0L && nowMillis - readyAt < RECENT_READY_OBSERVATION_MILLIS;
   }

   public static boolean isWardenWithinThreatRange(double distance, int anger) {
      return distance <= CALM_WARDEN_RANGE || anger >= 40 && distance <= HIGH_ANGER_WARDEN_RANGE;
   }

   public static boolean shouldRetryStalledPath(long elapsedMillis, boolean pathIdle, boolean moving) {
      return elapsedMillis > MIN_REPATH_STALL_MILLIS && !pathIdle && !moving;
   }

   public static boolean isRepathIntervalElapsed(boolean sameTarget, long elapsedMillis) {
      return elapsedMillis > (sameTarget ? LONG_REPATH_INTERVAL_MILLIS : SHORT_REPATH_INTERVAL_MILLIS);
   }

   public static long getOpenClickDelay(int latencyMillis) {
      return Math.max(MIN_OPEN_CLICK_MILLIS, OPEN_CLICK_LATENCY_MULTIPLIER * latencyMillis);
   }

   public static boolean shouldCircleReadyChest(double distance, long combatMillis) {
      double travelMillis = distance * TRAVEL_DISTANCE_MULTIPLIER / TRAVEL_SPEED * TRAVEL_MILLIS_PER_SECOND;
      return distance > getCombatWaitDistance(combatMillis) + TRAVEL_DISTANCE_RESERVE || combatMillis <= TRAVEL_TIME_BASE_MILLIS + travelMillis;
   }

   public static boolean isNearbyHeight(int playerY, int targetY) {
      return Math.abs(playerY - targetY) <= 2;
   }

   public static boolean canResumeChestTarget(long opensAt, long expiredAt, long retryAfter, long nowMillis) {
      if (nowMillis < retryAfter) {
         return false;
      } else {
         return opensAt > 0L
            ? opensAt - nowMillis < OPEN_TIMER_STALE_MILLIS
            : isChestTimerRecentlyExpired(expiredAt, nowMillis);
      }
   }

   public static long getPreviewClickDelay(int latencyMillis) {
      return Math.max(MIN_PREVIEW_CLICK_MILLIS, latencyMillis + PREVIEW_CLICK_LATENCY_EXTRA_MILLIS);
   }

   public static boolean hasUnblockedCellRay(
      AutoLooterPolicy.Cells cells,
      double eyeX,
      double eyeY,
      double eyeZ,
      int targetX,
      int targetY,
      int targetZ
   ) {
      double deltaX = targetX + TRACE_TARGET_CENTER_X - eyeX;
      double deltaY = targetY + TRACE_TARGET_CENTER_Y - eyeY;
      double deltaZ = targetZ + TRACE_TARGET_CENTER_Z - eyeZ;
      double distance = Math.sqrt(
         deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ
      );
      int steps = Math.max(1, (int)Math.ceil(distance / TRACE_STEP_DISTANCE));

      for (int step = 1; step <= steps; step++) {
         double progress = (double)step / steps;
         int cellX = (int)Math.floor(eyeX + deltaX * progress);
         int cellY = (int)Math.floor(eyeY + deltaY * progress);
         int cellZ = (int)Math.floor(eyeZ + deltaZ * progress);
         if (cellX == targetX
            && cellY == targetY
            && cellZ == targetZ) {
            return true;
         }

         if (cells.isSolid(cellX, cellY, cellZ)) {
            return false;
         }
      }

      return true;
   }

   static double getAlignmentWeight(double directionCosine) {
      double cosine = Math.max(MIN_ALIGNMENT_COSINE, Math.min(1.0, directionCosine));
      return 1.0 + ALIGNMENT_WEIGHT * (1.0 + cosine) / ALIGNMENT_DIVISOR;
   }

   public static double getCombatWaitDistance(long combatMillis) {
      double remainingSeconds = Math.max(0L, combatMillis - WAIT_DISTANCE_GRACE_MILLIS) / WAIT_DISTANCE_MILLIS_PER_SECOND;
      return Math.max(MIN_WAIT_DISTANCE, Math.min(MAX_WAIT_DISTANCE, remainingSeconds * WAIT_DISTANCE_SPEED / WAIT_DISTANCE_SPEED_DIVISOR / WAIT_DISTANCE_MULTIPLIER));
   }

   public static boolean hasNearbyThreat(double playerDistance, double wardenDistance) {
      return playerDistance <= NEAR_PLAYER_RANGE || wardenDistance < NEAR_WARDEN_RANGE;
   }

   public static long getApproachTimeout(double distance) {
      return Math.max(MIN_APPROACH_TIMEOUT_MILLIS, (long)(distance * APPROACH_DISTANCE_MULTIPLIER / APPROACH_SPEED * APPROACH_MILLIS_PER_SECOND) + APPROACH_TIMEOUT_EXTRA_MILLIS);
   }

   public static long getPreviewWindow(int latencyMillis) {
      return Math.max(MIN_PREVIEW_WINDOW_MILLIS, latencyMillis + PREVIEW_WINDOW_LATENCY_EXTRA_MILLIS);
   }

   public static boolean isModeSwitchGraceElapsed(boolean modeChanged, long elapsedMillis) {
      return !modeChanged || elapsedMillis >= MODE_SWITCH_GRACE_MILLIS;
   }

   public static double normalizeWardenDistance(double wardenDistance) {
      return wardenDistance * THREAT_DISTANCE_NORMALIZER / WARDEN_DISTANCE_NORMALIZER;
   }

   public static boolean hasCloseThreat(double playerDistance, double wardenDistance) {
      return playerDistance < UNSAFE_PLAYER_RANGE || wardenDistance < UNSAFE_WARDEN_RANGE;
   }

   public static long getLootApproachTimeout(double travelSeconds) {
      return Math.max(MIN_LOOT_APPROACH_TIMEOUT_MILLIS, (long)(travelSeconds * LOOT_ETA_TIMEOUT_MULTIPLIER * LOOT_ETA_MILLIS_PER_SECOND) + LOOT_TIMEOUT_EXTRA_MILLIS);
   }

   static int nextRetryBackoffIndex(int index) {
      return (Math.max(index, 0) + 1) % CHEST_RETRY_BACKOFF_MILLIS.length;
   }

   public static boolean hasCombatTimeReserve(long combatSeconds, double requiredSeconds) {
      return combatSeconds - requiredSeconds > COMBAT_SECONDS_RESERVE;
   }

   public static boolean isWithinLootCountReserve(int lootedCount, int limit) {
      return lootedCount < limit + 2;
   }

   public static boolean hasCalmTourWindow(double wardenDistance, int anger, boolean retreating, double playerDistance) {
      return !retreating && wardenDistance <= CALM_TOUR_WARDEN_DISTANCE && anger < 80 && playerDistance > CALM_TOUR_PLAYER_DISTANCE;
   }

   public static boolean isOpeningWithinTravelWindow(double openingSeconds, double travelSeconds) {
      return travelSeconds * TRAVEL_ETA_MULTIPLIER > openingSeconds;
   }

   public static boolean isCheckMessage(String message) {
      return stripLeadingDecoration(message).startsWith(CHECK_MESSAGE_PREFIX);
   }

   public static boolean isAngryWardenInSonicRange(double distance, int anger, double projectedDistance) {
      return anger >= 80 && distance <= ANGRY_WARDEN_RANGE && projectedDistance >= 1.0;
   }

   public static double getFleeDistance(double threatDistance) {
      return Math.max(MIN_FLEE_DISTANCE, threatDistance + FLEE_DISTANCE_EXTRA);
   }

   public static boolean hasWardenEscapeTarget(int anger, boolean safeTargetReached, boolean hasSafeTarget, boolean hasCandidate) {
      return anger >= 80 ? safeTargetReached : hasSafeTarget || hasCandidate;
   }

   public static boolean isWithinConditionalDistance(boolean extendedRange, boolean enabled, double distance) {
      return enabled && distance <= (extendedRange ? STATIC_MOVEMENT_STALL_MILLIS : MOVING_REPATH_STALL_MILLIS);
   }

   static boolean canFitDetourTime(double travelSeconds, double availableSeconds) {
      return travelSeconds + DETOUR_TIME_RESERVE_SECONDS <= availableSeconds;
   }

   public static boolean isPathIdle(boolean moving, boolean pathIdle, long elapsedMillis) {
      return moving ? false : pathIdle || elapsedMillis > IDLE_PATH_GRACE_MILLIS;
   }

   public static double projectMovementTowardThreat(double movementX, double movementZ, double threatX, double threatZ) {
      double threatLength = Math.sqrt(threatX * threatX + threatZ * threatZ);
      return threatLength < MIN_PROJECTION_LENGTH
         ? 0.0
         : (movementX * threatX + movementZ * threatZ) / threatLength;
   }

   public static double getHeightTravelMultiplier(int heightDelta) {
      return Math.abs(heightDelta) >= 3 ? LARGE_HEIGHT_TRAVEL_MULTIPLIER : SMALL_HEIGHT_TRAVEL_MULTIPLIER;
   }

   public static boolean shouldStopForFullSave(int consecutiveFailures) {
      return consecutiveFailures >= 2;
   }

   public static boolean canFitChestDetour(double firstTravelSeconds, double secondTravelSeconds, double availableSeconds, double reserveSeconds) {
      return firstTravelSeconds + secondTravelSeconds + reserveSeconds + CHEST_DETOUR_TIME_RESERVE_SECONDS <= availableSeconds;
   }

   static long getRetryBackoff(int index) {
      return CHEST_RETRY_BACKOFF_MILLIS[Math.min(Math.max(index, 0), CHEST_RETRY_BACKOFF_MILLIS.length - 1)];
   }

   public static boolean hasEnoughEntityCombatTime(double combatSeconds) {
      return combatSeconds >= MIN_ENTITY_COMBAT_TIME;
   }

   public interface Cells {
      boolean isSolid(int x, int y, int z);

      boolean isWalkable(int x, int y, int z);
   }

   enum Dead {
      WAIT,
      RETRY,
      GIVE_UP;
   }

   static final class DeadPathGuard {
      private long deadSince;
      private int retryCount;
      private static final long DEAD_PATH_CONFIRM_MILLIS = 500L;

      AutoLooterPolicy.Dead update(long nowMillis, boolean tooFar, boolean pathIdle) {
         if (!tooFar || !pathIdle) {
            this.deadSince = 0L;
            return AutoLooterPolicy.Dead.WAIT;
         }

         if (this.deadSince == 0L) {
            this.deadSince = nowMillis;
            return AutoLooterPolicy.Dead.WAIT;
         }

         if (nowMillis - this.deadSince <= DEAD_PATH_CONFIRM_MILLIS) {
            return AutoLooterPolicy.Dead.WAIT;
         }

         this.deadSince = 0L;
         this.retryCount++;
         return this.retryCount < 2 ? AutoLooterPolicy.Dead.RETRY : AutoLooterPolicy.Dead.GIVE_UP;
      }

      int getRetryCount() {
         return this.retryCount;
      }

      void reset() {
         this.deadSince = 0L;
         this.retryCount = 0;
      }
   }

   static final class RelaxGate {
      private long activeUntil;
      private long nextAllowedAt;
      private static final long ACTIVE_MILLIS = 8000L;
      private static final long COOLDOWN_ACTIVE_MILLIS = 8000L;
      private static final long COOLDOWN_EXTRA_MILLIS = 20000L;

      void reset() {
         this.activeUntil = 0L;
         this.nextAllowedAt = 0L;
      }

      boolean tryEnter(long nowMillis) {
         if (nowMillis >= this.activeUntil && nowMillis >= this.nextAllowedAt) {
            this.activeUntil = nowMillis + ACTIVE_MILLIS;
            this.nextAllowedAt = nowMillis + COOLDOWN_ACTIVE_MILLIS + COOLDOWN_EXTRA_MILLIS;
            return true;
         } else {
            return false;
         }
      }

      boolean isActive(long nowMillis) {
         return nowMillis < this.activeUntil;
      }
   }

   static final class StuckPushGuard {
      private long stuckSince;
      private boolean collisionObserved;
      private long lastPushAt;
      private int consecutivePushes;
      private long pushSeriesAt;
      private static final long MIN_STUCK_MILLIS = 800L;
      private static final long PUSH_COOLDOWN_MILLIS = 3000L;
      private static final long PUSH_SERIES_MILLIS = 8000L;

      boolean shouldJump() {
         return this.consecutivePushes >= 2;
      }

      void reset() {
         this.stuckSince = 0L;
         this.collisionObserved = false;
         this.consecutivePushes = 0;
         this.pushSeriesAt = 0L;
      }

      boolean shouldPush(long nowMillis, boolean moved, boolean colliding, boolean pathActive) {
         if (!pathActive) {
            this.stuckSince = 0L;
            this.collisionObserved = false;
            return false;
         }

         if (colliding) {
            this.collisionObserved = true;
         }

         if (!moved && this.stuckSince != 0L) {
            if (!this.collisionObserved || nowMillis - this.stuckSince <= MIN_STUCK_MILLIS) {
               return false;
            }

            if (this.lastPushAt != 0L && nowMillis - this.lastPushAt <= PUSH_COOLDOWN_MILLIS) {
               return false;
            }

            this.consecutivePushes = this.pushSeriesAt != 0L && nowMillis - this.pushSeriesAt <= PUSH_SERIES_MILLIS ? this.consecutivePushes + 1 : 1;
            this.pushSeriesAt = nowMillis;
            this.lastPushAt = nowMillis;
            this.stuckSince = 0L;
            this.collisionObserved = false;
            return true;
         } else {
            this.stuckSince = nowMillis;
            this.collisionObserved = colliding;
            return false;
         }
      }
   }
}
