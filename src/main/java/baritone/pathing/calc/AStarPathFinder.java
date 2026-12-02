package baritone.pathing.calc;

import baritone.Baritone;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanMotion;
import baritone.api.utils.SettingsUtil;
import baritone.pathing.calc.openset.BinaryHeapOpenSet;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.Moves;
import baritone.utils.pathing.BetterWorldBorder;
import baritone.utils.pathing.Favoring;
import baritone.utils.pathing.MutableMoveResult;
import java.util.Optional;

public final class AStarPathFinder extends AbstractNodeCostSearch {
   private final Favoring favoring;
   private final CalculationContext calcContext;

   public AStarPathFinder(
      BetterBlockPos arg0_m6ab3c4e07df9eda6,
      int arg1_m6ab3c4e07df9eda6,
      int arg2_m6ab3c4e07df9eda6,
      int arg3_m6ab3c4e07df9eda6,
      Goal arg4_m6ab3c4e07df9eda6,
      Favoring arg5_m6ab3c4e07df9eda6,
      CalculationContext arg6_m6ab3c4e07df9eda6
   ) {
      super(arg0_m6ab3c4e07df9eda6, arg1_m6ab3c4e07df9eda6, arg2_m6ab3c4e07df9eda6, arg3_m6ab3c4e07df9eda6, arg4_m6ab3c4e07df9eda6, arg6_m6ab3c4e07df9eda6);
      this.favoring = arg5_m6ab3c4e07df9eda6;
      this.calcContext = arg6_m6ab3c4e07df9eda6;
   }

   @Override
   protected Optional<IPath> calculate0(long arg0_m67dd2b8fbea4f7f6, long arg1_m67dd2b8fbea4f7f6) {
      int local5_1_m67dd2b8fbea4f7f6 = this.calcContext.world.dimensionType().minY();
      int local6_2_m67dd2b8fbea4f7f6 = this.calcContext.world.dimensionType().height();
      this.startNode = this.getNodeAtPosition(this.startX, this.startY, this.startZ, BetterBlockPos.longHash(this.startX, this.startY, this.startZ));
      this.startNode.cost = 0.0;
      this.startNode.combinedCost = this.startNode.estimatedCostToGoal;
      BinaryHeapOpenSet local7_3_m67dd2b8fbea4f7f6 = new BinaryHeapOpenSet();
      local7_3_m67dd2b8fbea4f7f6.insert(this.startNode);
      double[] local8_4_m67dd2b8fbea4f7f6 = new double[COEFFICIENTS.length];

      for (int local9_5_m67dd2b8fbea4f7f6 = 0; local9_5_m67dd2b8fbea4f7f6 < local8_4_m67dd2b8fbea4f7f6.length; local9_5_m67dd2b8fbea4f7f6++) {
         local8_4_m67dd2b8fbea4f7f6[local9_5_m67dd2b8fbea4f7f6] = this.startNode.estimatedCostToGoal;
         this.bestSoFar[local9_5_m67dd2b8fbea4f7f6] = this.startNode;
      }

      MutableMoveResult local9_7_m67dd2b8fbea4f7f6 = new MutableMoveResult();
      BetterWorldBorder local10_8_m67dd2b8fbea4f7f6 = new BetterWorldBorder(this.calcContext.world.getWorldBorder());
      long local11_9_m67dd2b8fbea4f7f6 = System.currentTimeMillis();
      boolean local13_10_m67dd2b8fbea4f7f6 = Baritone.settings().slowPath.value;
      if (local13_10_m67dd2b8fbea4f7f6) {
         this.logDebug("slowPath is on, path timeout will be " + Baritone.settings().slowPathTimeoutMS.value + "ms instead of " + arg0_m67dd2b8fbea4f7f6 + "ms");
      }

      long local14_14_m67dd2b8fbea4f7f6 = local11_9_m67dd2b8fbea4f7f6
         + (local13_10_m67dd2b8fbea4f7f6 ? Baritone.settings().slowPathTimeoutMS.value : arg0_m67dd2b8fbea4f7f6);
      long local16_17_m67dd2b8fbea4f7f6 = local11_9_m67dd2b8fbea4f7f6
         + (local13_10_m67dd2b8fbea4f7f6 ? Baritone.settings().slowPathTimeoutMS.value : arg1_m67dd2b8fbea4f7f6);
      boolean local18_18_m67dd2b8fbea4f7f6 = true;
      int local19_19_m67dd2b8fbea4f7f6 = 0;
      int local20_20_m67dd2b8fbea4f7f6 = 0;
      int local21_21_m67dd2b8fbea4f7f6 = 0;
      boolean local22_24_m67dd2b8fbea4f7f6 = !this.favoring.isEmpty();
      Baritone.TrapCells local23_27_m67dd2b8fbea4f7f6 = this.calcContext.trapCells != null
            && !this.calcContext.trapCells.trapped(this.startX, this.startY, this.startZ)
         ? this.calcContext.trapCells
         : null;
      double local24_28_m67dd2b8fbea4f7f6 = this.calcContext.waterAvoidCost;
      double local26_29_m67dd2b8fbea4f7f6 = Baritone.settings().routeNoise.value;
      double local28_30_m67dd2b8fbea4f7f6 = Baritone.settings().routeNoiseField.value;
      double local30_31_m67dd2b8fbea4f7f6 = Math.max(2.0, Baritone.settings().routeNoiseFieldPeriod.value);
      int local32_32_m67dd2b8fbea4f7f6 = 64;
      int local33_33_m67dd2b8fbea4f7f6 = Baritone.settings().pathingMaxChunkBorderFetch.value;
      double local34_36_m67dd2b8fbea4f7f6 = Baritone.settings().minimumImprovementRepropagation.value ? 0.01 : 0.0;
      Moves[] local36_37_m67dd2b8fbea4f7f6 = Moves.values();

      while (!local7_3_m67dd2b8fbea4f7f6.isEmpty() && local21_21_m67dd2b8fbea4f7f6 < local33_33_m67dd2b8fbea4f7f6 && !this.cancelRequested) {
         if ((local19_19_m67dd2b8fbea4f7f6 & local32_32_m67dd2b8fbea4f7f6 - 1) == 0) {
            long local37_38_m67dd2b8fbea4f7f6 = System.currentTimeMillis();
            if (local37_38_m67dd2b8fbea4f7f6 - local16_17_m67dd2b8fbea4f7f6 >= 0L
               || !local18_18_m67dd2b8fbea4f7f6 && local37_38_m67dd2b8fbea4f7f6 - local14_14_m67dd2b8fbea4f7f6 >= 0L) {
               break;
            }
         }

         if (local13_10_m67dd2b8fbea4f7f6) {
            try {
               Thread.sleep(Baritone.settings().slowPathTimeDelayMS.value);
            } catch (InterruptedException var54) {
            }
         }

         PathNode local37_44_m67dd2b8fbea4f7f6 = local7_3_m67dd2b8fbea4f7f6.removeLowest();
         this.mostRecentConsidered = local37_44_m67dd2b8fbea4f7f6;
         local19_19_m67dd2b8fbea4f7f6++;
         if (this.goal.isInGoal(local37_44_m67dd2b8fbea4f7f6.x, local37_44_m67dd2b8fbea4f7f6.y, local37_44_m67dd2b8fbea4f7f6.z)) {
            this.logDebug(
               "Took " + (System.currentTimeMillis() - local11_9_m67dd2b8fbea4f7f6) + "ms, " + local20_20_m67dd2b8fbea4f7f6 + " movements considered"
            );
            return Optional.of(
               new Path(this.realStart, this.startNode, local37_44_m67dd2b8fbea4f7f6, local19_19_m67dd2b8fbea4f7f6, this.goal, this.calcContext)
            );
         }

         for (Moves local41_47_m67dd2b8fbea4f7f6 : local36_37_m67dd2b8fbea4f7f6) {
            int local42_48_m67dd2b8fbea4f7f6 = local37_44_m67dd2b8fbea4f7f6.x + local41_47_m67dd2b8fbea4f7f6.xOffset;
            int local43_49_m67dd2b8fbea4f7f6 = local37_44_m67dd2b8fbea4f7f6.z + local41_47_m67dd2b8fbea4f7f6.zOffset;
            if ((
                  local42_48_m67dd2b8fbea4f7f6 >> 4 != local37_44_m67dd2b8fbea4f7f6.x >> 4
                     || local43_49_m67dd2b8fbea4f7f6 >> 4 != local37_44_m67dd2b8fbea4f7f6.z >> 4
               )
               && !this.calcContext.isLoaded(local42_48_m67dd2b8fbea4f7f6, local43_49_m67dd2b8fbea4f7f6)) {
               if (!local41_47_m67dd2b8fbea4f7f6.dynamicXZ) {
                  local21_21_m67dd2b8fbea4f7f6++;
               }
            } else if ((
                  local41_47_m67dd2b8fbea4f7f6.dynamicXZ
                     || local10_8_m67dd2b8fbea4f7f6.entirelyContains(local42_48_m67dd2b8fbea4f7f6, local43_49_m67dd2b8fbea4f7f6)
               )
               && local37_44_m67dd2b8fbea4f7f6.y + local41_47_m67dd2b8fbea4f7f6.yOffset <= local6_2_m67dd2b8fbea4f7f6
               && local37_44_m67dd2b8fbea4f7f6.y + local41_47_m67dd2b8fbea4f7f6.yOffset >= local5_1_m67dd2b8fbea4f7f6) {
               local9_7_m67dd2b8fbea4f7f6.reset();
               local41_47_m67dd2b8fbea4f7f6.apply(
                  this.calcContext, local37_44_m67dd2b8fbea4f7f6.x, local37_44_m67dd2b8fbea4f7f6.y, local37_44_m67dd2b8fbea4f7f6.z, local9_7_m67dd2b8fbea4f7f6
               );
               local20_20_m67dd2b8fbea4f7f6++;
               double local44_54_m67dd2b8fbea4f7f6 = local9_7_m67dd2b8fbea4f7f6.cost;
               if (!(local44_54_m67dd2b8fbea4f7f6 >= 1000000.0)) {
                  if (local44_54_m67dd2b8fbea4f7f6 <= 0.0 || Double.isNaN(local44_54_m67dd2b8fbea4f7f6)) {
                     throw new IllegalStateException(
                        String.format(
                           "%s from %s %s %s calculated implausible cost %s",
                           local41_47_m67dd2b8fbea4f7f6,
                           SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.x),
                           SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.y),
                           SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.z),
                           local44_54_m67dd2b8fbea4f7f6
                        )
                     );
                  }

                  if (!local41_47_m67dd2b8fbea4f7f6.dynamicXZ
                     || local10_8_m67dd2b8fbea4f7f6.entirelyContains(local9_7_m67dd2b8fbea4f7f6.x, local9_7_m67dd2b8fbea4f7f6.z)) {
                     if (!local41_47_m67dd2b8fbea4f7f6.dynamicXZ
                        && (local9_7_m67dd2b8fbea4f7f6.x != local42_48_m67dd2b8fbea4f7f6 || local9_7_m67dd2b8fbea4f7f6.z != local43_49_m67dd2b8fbea4f7f6)) {
                        throw new IllegalStateException(
                           String.format(
                              "%s from %s %s %s ended at x z %s %s instead of %s %s",
                              local41_47_m67dd2b8fbea4f7f6,
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.x),
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.y),
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.z),
                              SettingsUtil.maybeCensor(local9_7_m67dd2b8fbea4f7f6.x),
                              SettingsUtil.maybeCensor(local9_7_m67dd2b8fbea4f7f6.z),
                              SettingsUtil.maybeCensor(local42_48_m67dd2b8fbea4f7f6),
                              SettingsUtil.maybeCensor(local43_49_m67dd2b8fbea4f7f6)
                           )
                        );
                     }

                     if (!local41_47_m67dd2b8fbea4f7f6.dynamicY
                        && local9_7_m67dd2b8fbea4f7f6.y != local37_44_m67dd2b8fbea4f7f6.y + local41_47_m67dd2b8fbea4f7f6.yOffset) {
                        throw new IllegalStateException(
                           String.format(
                              "%s from %s %s %s ended at y %s instead of %s",
                              local41_47_m67dd2b8fbea4f7f6,
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.x),
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.y),
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.z),
                              SettingsUtil.maybeCensor(local9_7_m67dd2b8fbea4f7f6.y),
                              SettingsUtil.maybeCensor(local37_44_m67dd2b8fbea4f7f6.y + local41_47_m67dd2b8fbea4f7f6.yOffset)
                           )
                        );
                     }

                     long local46_62_m67dd2b8fbea4f7f6 = BetterBlockPos.longHash(
                        local9_7_m67dd2b8fbea4f7f6.x, local9_7_m67dd2b8fbea4f7f6.y, local9_7_m67dd2b8fbea4f7f6.z
                     );
                     if ((
                           local23_27_m67dd2b8fbea4f7f6 == null
                              || !local23_27_m67dd2b8fbea4f7f6.trapped(local9_7_m67dd2b8fbea4f7f6.x, local9_7_m67dd2b8fbea4f7f6.y, local9_7_m67dd2b8fbea4f7f6.z)
                        )
                        && (
                           this.calcContext.failedEdges.isEmpty()
                              || !this.calcContext
                                 .failedEdges
                                 .contains(
                                    Baritone.edgeKey(
                                       local37_44_m67dd2b8fbea4f7f6.x,
                                       local37_44_m67dd2b8fbea4f7f6.y,
                                       local37_44_m67dd2b8fbea4f7f6.z,
                                       local9_7_m67dd2b8fbea4f7f6.x,
                                       local9_7_m67dd2b8fbea4f7f6.y,
                                       local9_7_m67dd2b8fbea4f7f6.z
                                    )
                                 )
                        )) {
                        if (local24_28_m67dd2b8fbea4f7f6 > 0.0
                           && MovementHelper.isWater(
                              this.calcContext.bsi.get0(local9_7_m67dd2b8fbea4f7f6.x, local9_7_m67dd2b8fbea4f7f6.y, local9_7_m67dd2b8fbea4f7f6.z)
                           )) {
                           local44_54_m67dd2b8fbea4f7f6 += local24_28_m67dd2b8fbea4f7f6;
                        }

                        if (local22_24_m67dd2b8fbea4f7f6) {
                           local44_54_m67dd2b8fbea4f7f6 *= this.favoring.calculate(local46_62_m67dd2b8fbea4f7f6);
                        }

                        if (local26_29_m67dd2b8fbea4f7f6 > 0.0 && !this.calcContext.allowFly) {
                           long local48_67_m67dd2b8fbea4f7f6 = local46_62_m67dd2b8fbea4f7f6 * -7046029254386353131L ^ this.calcContext.routeNoiseSeed;
                           local48_67_m67dd2b8fbea4f7f6 ^= local48_67_m67dd2b8fbea4f7f6 >>> 33;
                           local48_67_m67dd2b8fbea4f7f6 *= -49064778989728563L;
                           local48_67_m67dd2b8fbea4f7f6 ^= local48_67_m67dd2b8fbea4f7f6 >>> 33;
                           double local50_68_m67dd2b8fbea4f7f6 = (local48_67_m67dd2b8fbea4f7f6 >>> 11) / 9.007199E15F * 2.0 - 1.0;
                           local44_54_m67dd2b8fbea4f7f6 *= 1.0 + local50_68_m67dd2b8fbea4f7f6 * local26_29_m67dd2b8fbea4f7f6;
                        }

                        if (local28_30_m67dd2b8fbea4f7f6 > 0.0 && !this.calcContext.allowFly) {
                           local44_54_m67dd2b8fbea4f7f6 *= 1.0
                              + local28_30_m67dd2b8fbea4f7f6
                                 * HumanMotion.fieldNoise(
                                    local9_7_m67dd2b8fbea4f7f6.x,
                                    local9_7_m67dd2b8fbea4f7f6.z,
                                    local30_31_m67dd2b8fbea4f7f6,
                                    this.calcContext.routeNoiseSeed * 31L + 7L
                                 );
                        }

                        PathNode local48_71_m67dd2b8fbea4f7f6 = this.getNodeAtPosition(
                           local9_7_m67dd2b8fbea4f7f6.x, local9_7_m67dd2b8fbea4f7f6.y, local9_7_m67dd2b8fbea4f7f6.z, local46_62_m67dd2b8fbea4f7f6
                        );
                        double local49_72_m67dd2b8fbea4f7f6 = local37_44_m67dd2b8fbea4f7f6.cost + local44_54_m67dd2b8fbea4f7f6;
                        if (local48_71_m67dd2b8fbea4f7f6.cost - local49_72_m67dd2b8fbea4f7f6 > local34_36_m67dd2b8fbea4f7f6) {
                           local48_71_m67dd2b8fbea4f7f6.previous = local37_44_m67dd2b8fbea4f7f6;
                           local48_71_m67dd2b8fbea4f7f6.cost = local49_72_m67dd2b8fbea4f7f6;
                           local48_71_m67dd2b8fbea4f7f6.combinedCost = local49_72_m67dd2b8fbea4f7f6 + local48_71_m67dd2b8fbea4f7f6.estimatedCostToGoal;
                           if (local48_71_m67dd2b8fbea4f7f6.isOpen()) {
                              local7_3_m67dd2b8fbea4f7f6.update(local48_71_m67dd2b8fbea4f7f6);
                           } else {
                              local7_3_m67dd2b8fbea4f7f6.insert(local48_71_m67dd2b8fbea4f7f6);
                           }

                           for (int local51_75_m67dd2b8fbea4f7f6 = 0; local51_75_m67dd2b8fbea4f7f6 < COEFFICIENTS.length; local51_75_m67dd2b8fbea4f7f6++) {
                              double local52_76_m67dd2b8fbea4f7f6 = local48_71_m67dd2b8fbea4f7f6.estimatedCostToGoal
                                 + local48_71_m67dd2b8fbea4f7f6.cost / COEFFICIENTS[local51_75_m67dd2b8fbea4f7f6];
                              if (local8_4_m67dd2b8fbea4f7f6[local51_75_m67dd2b8fbea4f7f6] - local52_76_m67dd2b8fbea4f7f6 > local34_36_m67dd2b8fbea4f7f6) {
                                 local8_4_m67dd2b8fbea4f7f6[local51_75_m67dd2b8fbea4f7f6] = local52_76_m67dd2b8fbea4f7f6;
                                 this.bestSoFar[local51_75_m67dd2b8fbea4f7f6] = local48_71_m67dd2b8fbea4f7f6;
                                 if (local18_18_m67dd2b8fbea4f7f6 && this.getDistFromStartSq(local48_71_m67dd2b8fbea4f7f6) > 25.0) {
                                    local18_18_m67dd2b8fbea4f7f6 = false;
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

      if (this.cancelRequested) {
         return Optional.empty();
      }

      System.out.println(local20_20_m67dd2b8fbea4f7f6 + " movements considered");
      System.out.println("Open set size: " + local7_3_m67dd2b8fbea4f7f6.size());
      System.out.println("PathNode map size: " + this.mapSize());
      System.out
         .println(
            (int)(local19_19_m67dd2b8fbea4f7f6 * 1.0 / ((float)(System.currentTimeMillis() - local11_9_m67dd2b8fbea4f7f6) / 1000.0F)) + " nodes per second"
         );
      Optional<IPath> local37_82_m67dd2b8fbea4f7f6 = this.bestSoFar(true, local19_19_m67dd2b8fbea4f7f6);
      if (local37_82_m67dd2b8fbea4f7f6.isPresent()) {
         this.logDebug("Took " + (System.currentTimeMillis() - local11_9_m67dd2b8fbea4f7f6) + "ms, " + local20_20_m67dd2b8fbea4f7f6 + " movements considered");
      }

      return local37_82_m67dd2b8fbea4f7f6;
   }
}
