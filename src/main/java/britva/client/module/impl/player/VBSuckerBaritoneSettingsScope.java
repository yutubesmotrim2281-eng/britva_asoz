package britva.client.module.impl.player;

import baritone.api.Settings;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.level.block.Block;

final class VBSuckerBaritoneSettingsScope {
   private final Map<Settings.Setting<?>, Object> originalValues = new IdentityHashMap<>();
   private final List<Block> emptyBreakAllowlist = new ArrayList<>();
   private static final double FALLBACK_SMOOTH_LOOK_SPEED = 0.85;
   private static final double HUMAN_SWIM_COST = 9.0;
   private static final long PRIMARY_TIMEOUT_MILLIS = 250L;
   private static final long FAILURE_TIMEOUT_MILLIS = 700L;
   private static final long PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS = 500L;
   private static final long PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS = 900L;

   boolean hasOverrides() {
      return !this.originalValues.isEmpty();
   }

   private <T> void setDefault(Settings.Setting<T> setting) {
      this.setScopedValue(setting, setting.defaultValue);
   }

   void applyMovementProfile(Settings settings, boolean allowMagma) {
      this.setScopedValue(settings.smoothLook, Boolean.valueOf(true));
      double smoothLookSpeed = settings.smoothLookSpeed.value;
      if (!(smoothLookSpeed > 0.0) || !(smoothLookSpeed < 1.0)) {
         this.setScopedValue(settings.smoothLookSpeed, FALLBACK_SMOOTH_LOOK_SPEED);
      }

      this.setScopedValue(settings.freeLook, Boolean.valueOf(false));
      this.setScopedValue(settings.humanTurnProfile, Boolean.valueOf(true));
      this.setDefault(settings.humanJitterDeg);
      this.setDefault(settings.remainWithExistingLookDirection);
      this.setScopedValue(settings.humanSwim, Boolean.valueOf(true));
      this.setScopedValue(settings.humanSwimCost, HUMAN_SWIM_COST);
      this.setScopedValue(settings.humanHop, Boolean.valueOf(true));
      this.setScopedValue(settings.humanBridge, Boolean.valueOf(true));
      this.setScopedValue(settings.humanCarrot, Boolean.valueOf(true));
      this.setScopedValue(settings.humanRopeSteps, Boolean.valueOf(true));
      this.setScopedValue(settings.humanSprintGate, Boolean.valueOf(true));
      this.setScopedValue(settings.humanStraightenPath, Boolean.valueOf(true));
      this.setScopedValue(settings.stepJumpAim, Boolean.valueOf(true));
      this.setScopedValue(settings.stepJumpFlight, Boolean.valueOf(true));
      this.setScopedValue(settings.descendWaterSink, Boolean.valueOf(true));
      this.setScopedValue(settings.stepPointWall, Boolean.valueOf(true));
      this.setScopedValue(settings.wadeToCell, Boolean.valueOf(true));
      this.setScopedValue(settings.descendSafeSteer, Boolean.valueOf(true));
      this.setScopedValue(settings.ascendHangStep, Boolean.valueOf(true));
      this.setDefault(settings.humanLookahead);
      this.setDefault(settings.humanWalkWander);
      this.setDefault(settings.humanWalkLookWander);
      this.setDefault(settings.humanWalkOffset);
      this.setDefault(settings.humanJumpJitterTicks);
      this.setDefault(settings.routeNoise);
      this.setDefault(settings.routeNoiseField);
      this.setDefault(settings.routeNoiseFieldPeriod);
      this.setScopedValue(settings.allowSprint, Boolean.valueOf(true));
      this.setDefault(settings.sprintInWater);
      this.setDefault(settings.sprintAscends);
      this.setScopedValue(settings.allowParkour, Boolean.valueOf(true));
      this.setScopedValue(settings.allowParkourPlace, Boolean.valueOf(false));
      this.setScopedValue(settings.assumeStep, Boolean.valueOf(false));
      this.setScopedValue(settings.assumeSafeWalk, Boolean.valueOf(false));
      this.setScopedValue(settings.assumeWalkOnWater, Boolean.valueOf(false));
      this.setScopedValue(settings.assumeWalkOnLava, Boolean.valueOf(false));
      this.setDefault(settings.allowDownward);
      this.setDefault(settings.allowVines);
      this.setDefault(settings.allowWalkOnBottomSlab);
      this.setDefault(settings.allowWalkOnChests);
      this.setDefault(settings.overshootTraverse);
      this.setDefault(settings.allowOvershootDiagonalDescend);
      this.setDefault(settings.considerPotionEffects);
      this.setDefault(settings.strictLiquidCheck);
      this.setDefault(settings.jumpPenalty);
      this.setDefault(settings.walkOnWaterOnePenalty);
      this.setDefault(settings.costHeuristic);
      this.setDefault(settings.maxCostIncrease);
      this.setDefault(settings.backtrackCostFavoringCoefficient);
      this.setDefault(settings.avoidance);
      this.setDefault(settings.pathCutoffFactor);
      this.setDefault(settings.pathCutoffMinimumLength);
      this.setDefault(settings.planningTickLookahead);
      this.setDefault(settings.costVerificationLookahead);
      this.setDefault(settings.minimumImprovementRepropagation);
      this.setDefault(settings.cutoffAtLoadBoundary);
      this.setDefault(settings.splicePath);
      this.setDefault(settings.pathThroughCachedOnly);
      this.setDefault(settings.simplifyUnloadedYCoord);
      this.setDefault(settings.movementTimeoutTicks);
      this.setDefault(settings.avoidUpdatingFallingBlocks);
      this.setDefault(settings.cancelOnGoalInvalidation);
      this.setScopedValue(settings.slowPath, Boolean.valueOf(false));
      this.setScopedValue(settings.allowDiagonalDescend, Boolean.valueOf(true));
      this.setScopedValue(settings.allowDiagonalAscend, Boolean.valueOf(true));
      this.setScopedValue(settings.allowBreak, Boolean.valueOf(false));
      this.setScopedValue(settings.allowPlace, Boolean.valueOf(false));
      this.emptyBreakAllowlist.clear();
      this.setScopedValue(settings.allowBreakAnyway, this.emptyBreakAllowlist);
      this.setScopedValue(settings.allowWaterBucketFall, Boolean.valueOf(false));
      this.setScopedValue(settings.allowWalkOnMagmaBlocks, Boolean.valueOf(allowMagma));
      this.setScopedValue(settings.disconnectOnArrival, Boolean.valueOf(false));
      this.setScopedValue(settings.notificationOnPathComplete, Boolean.valueOf(false));
      this.setScopedValue(settings.primaryTimeoutMS, PRIMARY_TIMEOUT_MILLIS);
      this.setScopedValue(settings.failureTimeoutMS, FAILURE_TIMEOUT_MILLIS);
      this.setScopedValue(settings.planAheadPrimaryTimeoutMS, PLAN_AHEAD_PRIMARY_TIMEOUT_MILLIS);
      this.setScopedValue(settings.planAheadFailureTimeoutMS, PLAN_AHEAD_FAILURE_TIMEOUT_MILLIS);
   }

   <T> void setScopedValue(Settings.Setting<T> setting, T value) {
      if (!this.originalValues.containsKey(setting)) {
         this.originalValues.put(setting, setting.value);
      }

      setting.value = value;
   }

   void restore() {
      for (Entry<Settings.Setting<?>, Object> originalEntry : this.originalValues.entrySet()) {
         ((Settings.Setting)originalEntry.getKey()).value = originalEntry.getValue();
      }

      this.originalValues.clear();
   }
}
