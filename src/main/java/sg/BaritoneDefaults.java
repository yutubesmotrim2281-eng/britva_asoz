package sg;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import net.minecraft.world.level.block.Blocks;

public final class BaritoneDefaults {
   public static void restoreGlobal() {
      try {
         restore(BaritoneAPI.getSettings());
      } catch (Throwable var1) {
      }
   }

   private BaritoneDefaults() {
   }

   public static void restore(Settings settings) {
      settings.jumpPenalty.reset();
      settings.costHeuristic.reset();
      settings.maxCostIncrease.reset();
      settings.backtrackCostFavoringCoefficient.reset();
      settings.walkOnWaterOnePenalty.reset();
      settings.blockPlacementPenalty.reset();
      settings.avoidance.reset();
      settings.mobAvoidanceCoefficient.reset();
      settings.mobAvoidanceRadius.reset();
      settings.allowParkour.reset();
      settings.allowParkourAscend.reset();
      settings.allowParkourPlace.reset();
      settings.allowDownward.reset();
      settings.allowPlace.reset();
      settings.allowInventory.reset();
      settings.assumeSafeWalk.reset();
      settings.assumeWalkOnLava.reset();
      settings.allowWalkOnMagmaBlocks.reset();
      settings.maxFallHeightNoWater.reset();
      settings.maxFallHeightBucket.reset();
      settings.minYLevelWhileMining.reset();
      settings.maxYLevelWhileMining.reset();
      settings.legitMine.reset();
      settings.exploreForBlocks.reset();
      settings.primaryTimeoutMS.reset();
      settings.failureTimeoutMS.reset();
      settings.planAheadPrimaryTimeoutMS.reset();
      settings.planAheadFailureTimeoutMS.reset();
      settings.blacklistClosestOnFailure.reset();
      settings.blocksToAvoid.value.remove(Blocks.SCULK_SENSOR);
      settings.blocksToAvoid.value.remove(Blocks.CALIBRATED_SCULK_SENSOR);
      settings.blocksToAvoid.value.remove(Blocks.SCULK_SHRIEKER);
      settings.humanSwimCost.reset();
      settings.humanCarrot.reset();
   }
}
