package baritone.pathing.path;

import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.Moves;
import baritone.pathing.movement.movements.MovementDiagonal;
import baritone.pathing.movement.movements.MovementTraverse;
import baritone.utils.pathing.MutableMoveResult;
import baritone.utils.pathing.PathBase;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class PathStraightener {
   private static final int MIN_RUN = 3;
   private static final double SQRT_2 = Math.sqrt(2.0);

   private static boolean allPlain(List<BetterBlockPos> arg0_mdc833cff1c11581c, CalculationContext arg1_mdc833cff1c11581c) {
      for (int local2_1_mdc833cff1c11581c = 0; local2_1_mdc833cff1c11581c < arg0_mdc833cff1c11581c.size() - 1; local2_1_mdc833cff1c11581c++) {
         if (plainCost(
               arg1_mdc833cff1c11581c, arg0_mdc833cff1c11581c.get(local2_1_mdc833cff1c11581c), arg0_mdc833cff1c11581c.get(local2_1_mdc833cff1c11581c + 1)
            )
            >= 1000000.0) {
            return false;
         }
      }

      return true;
   }

   public static IPath straighten(IPath arg0_me80d839fc8a49741, CalculationContext arg1_me80d839fc8a49741, long arg2_me80d839fc8a49741) {
      try {
         return straighten0(arg0_me80d839fc8a49741, arg1_me80d839fc8a49741, arg2_me80d839fc8a49741);
      } catch (Exception local4_3_me80d839fc8a49741) {
         Helper.HELPER.logDebug("PathStraightener: " + local4_3_me80d839fc8a49741 + ", путь оставлен как есть");
         return arg0_me80d839fc8a49741;
      }
   }

   static double plainCost(CalculationContext arg0_m84098e398dabc3df, BetterBlockPos arg1_m84098e398dabc3df, BetterBlockPos arg2_m84098e398dabc3df) {
      int local3_1_m84098e398dabc3df = arg2_m84098e398dabc3df.x - arg1_m84098e398dabc3df.x;
      int local4_2_m84098e398dabc3df = arg2_m84098e398dabc3df.z - arg1_m84098e398dabc3df.z;
      if (arg1_m84098e398dabc3df.y == arg2_m84098e398dabc3df.y
         && Math.abs(local3_1_m84098e398dabc3df) <= 1
         && Math.abs(local4_2_m84098e398dabc3df) <= 1
         && (local3_1_m84098e398dabc3df != 0 || local4_2_m84098e398dabc3df != 0)) {
         double local5_7_m84098e398dabc3df = 4.63284688441047 * (arg0_m84098e398dabc3df.canSprint ? 0.7692444761225944 : 1.0);
         if (local3_1_m84098e398dabc3df == 0 || local4_2_m84098e398dabc3df == 0) {
            double local7_14_m84098e398dabc3df = MovementTraverse.cost(
               arg0_m84098e398dabc3df,
               arg1_m84098e398dabc3df.x,
               arg1_m84098e398dabc3df.y,
               arg1_m84098e398dabc3df.z,
               arg2_m84098e398dabc3df.x,
               arg2_m84098e398dabc3df.z
            );
            return local7_14_m84098e398dabc3df > local5_7_m84098e398dabc3df + 0.001 ? 1000000.0 : local7_14_m84098e398dabc3df;
         } else if (MovementHelper.canWalkThrough(arg0_m84098e398dabc3df, arg1_m84098e398dabc3df.x, arg1_m84098e398dabc3df.y, arg2_m84098e398dabc3df.z)
            && MovementHelper.canWalkThrough(arg0_m84098e398dabc3df, arg1_m84098e398dabc3df.x, arg1_m84098e398dabc3df.y + 1, arg2_m84098e398dabc3df.z)
            && MovementHelper.canWalkThrough(arg0_m84098e398dabc3df, arg2_m84098e398dabc3df.x, arg1_m84098e398dabc3df.y, arg1_m84098e398dabc3df.z)
            && MovementHelper.canWalkThrough(arg0_m84098e398dabc3df, arg2_m84098e398dabc3df.x, arg1_m84098e398dabc3df.y + 1, arg1_m84098e398dabc3df.z)) {
            MutableMoveResult local7_10_m84098e398dabc3df = new MutableMoveResult();
            MovementDiagonal.cost(
               arg0_m84098e398dabc3df,
               arg1_m84098e398dabc3df.x,
               arg1_m84098e398dabc3df.y,
               arg1_m84098e398dabc3df.z,
               arg2_m84098e398dabc3df.x,
               arg2_m84098e398dabc3df.z,
               local7_10_m84098e398dabc3df
            );
            return local7_10_m84098e398dabc3df.y == arg1_m84098e398dabc3df.y
                  && !(local7_10_m84098e398dabc3df.cost > local5_7_m84098e398dabc3df * SQRT_2 + 0.001)
               ? local7_10_m84098e398dabc3df.cost
               : 1000000.0;
         } else {
            return 1000000.0;
         }
      } else {
         return 1000000.0;
      }
   }

   private static boolean plainOriginal(IMovement arg0_m22ad18de042cabb0, CalculationContext arg1_m22ad18de042cabb0) {
      if (!(arg0_m22ad18de042cabb0 instanceof MovementTraverse) && !(arg0_m22ad18de042cabb0 instanceof MovementDiagonal)) {
         return false;
      }

      BetterBlockPos local2_2_m22ad18de042cabb0 = arg0_m22ad18de042cabb0.getSrc();
      BetterBlockPos local3_3_m22ad18de042cabb0 = arg0_m22ad18de042cabb0.getDest();
      return local2_2_m22ad18de042cabb0.y != local3_3_m22ad18de042cabb0.y
         ? false
         : plainCost(arg1_m22ad18de042cabb0, local2_2_m22ad18de042cabb0, local3_3_m22ad18de042cabb0) < 1000000.0;
   }

   private static List<BetterBlockPos> segment(
      List<BetterBlockPos> arg0_m3b0eb0a53387253a,
      int arg1_m3b0eb0a53387253a,
      int arg2_m3b0eb0a53387253a,
      CalculationContext arg3_m3b0eb0a53387253a,
      Random arg4_m3b0eb0a53387253a
   ) {
      if (arg2_m3b0eb0a53387253a - arg1_m3b0eb0a53387253a < 3) {
         return null;
      }

      List<BetterBlockPos> local5_2_m3b0eb0a53387253a = bresenham(
         arg0_m3b0eb0a53387253a.get(arg1_m3b0eb0a53387253a), arg0_m3b0eb0a53387253a.get(arg2_m3b0eb0a53387253a), arg4_m3b0eb0a53387253a
      );
      if (local5_2_m3b0eb0a53387253a != null && allPlain(local5_2_m3b0eb0a53387253a, arg3_m3b0eb0a53387253a)) {
         return local5_2_m3b0eb0a53387253a;
      }

      int local6_4_m3b0eb0a53387253a = (arg1_m3b0eb0a53387253a + arg2_m3b0eb0a53387253a) / 2;
      List<BetterBlockPos> local7_5_m3b0eb0a53387253a = segment(
         arg0_m3b0eb0a53387253a, arg1_m3b0eb0a53387253a, local6_4_m3b0eb0a53387253a, arg3_m3b0eb0a53387253a, arg4_m3b0eb0a53387253a
      );
      List<BetterBlockPos> local8_6_m3b0eb0a53387253a = segment(
         arg0_m3b0eb0a53387253a, local6_4_m3b0eb0a53387253a, arg2_m3b0eb0a53387253a, arg3_m3b0eb0a53387253a, arg4_m3b0eb0a53387253a
      );
      if (local7_5_m3b0eb0a53387253a == null && local8_6_m3b0eb0a53387253a == null) {
         return null;
      }

      List<BetterBlockPos> local9_8_m3b0eb0a53387253a = new ArrayList<>(arg2_m3b0eb0a53387253a - arg1_m3b0eb0a53387253a + 1);
      if (local7_5_m3b0eb0a53387253a == null) {
         local9_8_m3b0eb0a53387253a.addAll(arg0_m3b0eb0a53387253a.subList(arg1_m3b0eb0a53387253a, local6_4_m3b0eb0a53387253a + 1));
      } else {
         local9_8_m3b0eb0a53387253a.addAll(local7_5_m3b0eb0a53387253a);
      }

      if (local8_6_m3b0eb0a53387253a == null) {
         local9_8_m3b0eb0a53387253a.addAll(arg0_m3b0eb0a53387253a.subList(local6_4_m3b0eb0a53387253a + 1, arg2_m3b0eb0a53387253a + 1));
      } else {
         local9_8_m3b0eb0a53387253a.addAll(local8_6_m3b0eb0a53387253a.subList(1, local8_6_m3b0eb0a53387253a.size()));
      }

      return local9_8_m3b0eb0a53387253a;
   }

   static List<BetterBlockPos> bresenham(BetterBlockPos arg0_m754b120433ab21c4, BetterBlockPos arg1_m754b120433ab21c4, Random arg2_m754b120433ab21c4) {
      if (arg0_m754b120433ab21c4.y != arg1_m754b120433ab21c4.y) {
         return null;
      }

      int local3_2_m754b120433ab21c4 = arg1_m754b120433ab21c4.x - arg0_m754b120433ab21c4.x;
      int local4_3_m754b120433ab21c4 = arg1_m754b120433ab21c4.z - arg0_m754b120433ab21c4.z;
      int local5_4_m754b120433ab21c4 = Integer.signum(local3_2_m754b120433ab21c4);
      int local6_5_m754b120433ab21c4 = Integer.signum(local4_3_m754b120433ab21c4);
      int local7_6_m754b120433ab21c4 = Math.min(Math.abs(local3_2_m754b120433ab21c4), Math.abs(local4_3_m754b120433ab21c4));
      int local8_7_m754b120433ab21c4 = Math.max(Math.abs(local3_2_m754b120433ab21c4), Math.abs(local4_3_m754b120433ab21c4));
      if (local8_7_m754b120433ab21c4 == 0) {
         return null;
      }

      boolean local9_11_m754b120433ab21c4 = Math.abs(local3_2_m754b120433ab21c4) >= Math.abs(local4_3_m754b120433ab21c4);
      List<BetterBlockPos> local10_12_m754b120433ab21c4 = new ArrayList<>(local8_7_m754b120433ab21c4 + 1);
      local10_12_m754b120433ab21c4.add(arg0_m754b120433ab21c4);
      int local11_13_m754b120433ab21c4 = arg0_m754b120433ab21c4.x;
      int local12_14_m754b120433ab21c4 = arg0_m754b120433ab21c4.z;
      int local13_15_m754b120433ab21c4 = arg2_m754b120433ab21c4.nextInt(local8_7_m754b120433ab21c4);

      for (int local14_16_m754b120433ab21c4 = 0; local14_16_m754b120433ab21c4 < local8_7_m754b120433ab21c4; local14_16_m754b120433ab21c4++) {
         local13_15_m754b120433ab21c4 += local7_6_m754b120433ab21c4;
         if (local13_15_m754b120433ab21c4 >= local8_7_m754b120433ab21c4) {
            local13_15_m754b120433ab21c4 -= local8_7_m754b120433ab21c4;
            local11_13_m754b120433ab21c4 += local5_4_m754b120433ab21c4;
            local12_14_m754b120433ab21c4 += local6_5_m754b120433ab21c4;
         } else if (local9_11_m754b120433ab21c4) {
            local11_13_m754b120433ab21c4 += local5_4_m754b120433ab21c4;
         } else {
            local12_14_m754b120433ab21c4 += local6_5_m754b120433ab21c4;
         }

         local10_12_m754b120433ab21c4.add(new BetterBlockPos(local11_13_m754b120433ab21c4, arg0_m754b120433ab21c4.y, local12_14_m754b120433ab21c4));
      }

      return !local10_12_m754b120433ab21c4.get(local10_12_m754b120433ab21c4.size() - 1).equals(arg1_m754b120433ab21c4) ? null : local10_12_m754b120433ab21c4;
   }

   private static List<IMovement> build(List<BetterBlockPos> arg0_m0ace50c6bb5adf02, CalculationContext arg1_m0ace50c6bb5adf02) {
      List<IMovement> local2_1_m0ace50c6bb5adf02 = new ArrayList<>(arg0_m0ace50c6bb5adf02.size() - 1);

      for (int local3_2_m0ace50c6bb5adf02 = 0; local3_2_m0ace50c6bb5adf02 < arg0_m0ace50c6bb5adf02.size() - 1; local3_2_m0ace50c6bb5adf02++) {
         BetterBlockPos local4_3_m0ace50c6bb5adf02 = arg0_m0ace50c6bb5adf02.get(local3_2_m0ace50c6bb5adf02);
         BetterBlockPos local5_4_m0ace50c6bb5adf02 = arg0_m0ace50c6bb5adf02.get(local3_2_m0ace50c6bb5adf02 + 1);
         Movement local6_5_m0ace50c6bb5adf02 = null;

         for (Moves local10_7_m0ace50c6bb5adf02 : Moves.values()) {
            if (local10_7_m0ace50c6bb5adf02.xOffset == local5_4_m0ace50c6bb5adf02.x - local4_3_m0ace50c6bb5adf02.x
               && local10_7_m0ace50c6bb5adf02.zOffset == local5_4_m0ace50c6bb5adf02.z - local4_3_m0ace50c6bb5adf02.z
               && local10_7_m0ace50c6bb5adf02.yOffset == 0) {
               Movement local11_9_m0ace50c6bb5adf02 = local10_7_m0ace50c6bb5adf02.apply0(arg1_m0ace50c6bb5adf02, local4_3_m0ace50c6bb5adf02);
               if ((local11_9_m0ace50c6bb5adf02 instanceof MovementTraverse || local11_9_m0ace50c6bb5adf02 instanceof MovementDiagonal)
                  && local11_9_m0ace50c6bb5adf02.getDest().equals(local5_4_m0ace50c6bb5adf02)) {
                  local6_5_m0ace50c6bb5adf02 = local11_9_m0ace50c6bb5adf02;
                  break;
               }
            }
         }

         if (local6_5_m0ace50c6bb5adf02 == null) {
            return null;
         }

         double local7_15_m0ace50c6bb5adf02 = plainCost(arg1_m0ace50c6bb5adf02, local4_3_m0ace50c6bb5adf02, local5_4_m0ace50c6bb5adf02);
         if (local7_15_m0ace50c6bb5adf02 >= 1000000.0) {
            return null;
         }

         local6_5_m0ace50c6bb5adf02.override(local7_15_m0ace50c6bb5adf02);
         local6_5_m0ace50c6bb5adf02.checkLoadedChunk(arg1_m0ace50c6bb5adf02);
         local2_1_m0ace50c6bb5adf02.add(local6_5_m0ace50c6bb5adf02);
      }

      return local2_1_m0ace50c6bb5adf02;
   }

   private static IPath straighten0(IPath arg0_m7f0e519210d9ce41, CalculationContext arg1_m7f0e519210d9ce41, long arg2_m7f0e519210d9ce41) {
      List<BetterBlockPos> local4_1_m7f0e519210d9ce41 = arg0_m7f0e519210d9ce41.positions();
      List<IMovement> local5_2_m7f0e519210d9ce41 = arg0_m7f0e519210d9ce41.movements();
      int local6_3_m7f0e519210d9ce41 = local4_1_m7f0e519210d9ce41.size();
      if (local6_3_m7f0e519210d9ce41 >= 4 && local5_2_m7f0e519210d9ce41.size() == local6_3_m7f0e519210d9ce41 - 1) {
         Random local7_6_m7f0e519210d9ce41 = new Random(arg2_m7f0e519210d9ce41);
         List<BetterBlockPos> local8_7_m7f0e519210d9ce41 = new ArrayList<>(local6_3_m7f0e519210d9ce41);
         List<IMovement> local9_8_m7f0e519210d9ce41 = new ArrayList<>(local6_3_m7f0e519210d9ce41);
         local8_7_m7f0e519210d9ce41.add(local4_1_m7f0e519210d9ce41.get(0));
         boolean local10_9_m7f0e519210d9ce41 = false;
         int local11_10_m7f0e519210d9ce41 = 0;

         while (local11_10_m7f0e519210d9ce41 < local6_3_m7f0e519210d9ce41 - 1) {
            int local12_11_m7f0e519210d9ce41 = local11_10_m7f0e519210d9ce41;

            while (
               local12_11_m7f0e519210d9ce41 < local6_3_m7f0e519210d9ce41 - 1
                  && plainOriginal(local5_2_m7f0e519210d9ce41.get(local12_11_m7f0e519210d9ce41), arg1_m7f0e519210d9ce41)
            ) {
               local12_11_m7f0e519210d9ce41++;
            }

            if (local12_11_m7f0e519210d9ce41 == local11_10_m7f0e519210d9ce41) {
               local8_7_m7f0e519210d9ce41.add(local4_1_m7f0e519210d9ce41.get(local11_10_m7f0e519210d9ce41 + 1));
               local9_8_m7f0e519210d9ce41.add(local5_2_m7f0e519210d9ce41.get(local11_10_m7f0e519210d9ce41));
               local11_10_m7f0e519210d9ce41++;
            } else {
               List<BetterBlockPos> local13_14_m7f0e519210d9ce41 = segment(
                  local4_1_m7f0e519210d9ce41, local11_10_m7f0e519210d9ce41, local12_11_m7f0e519210d9ce41, arg1_m7f0e519210d9ce41, local7_6_m7f0e519210d9ce41
               );
               if (local13_14_m7f0e519210d9ce41 == null) {
                  for (int local14_15_m7f0e519210d9ce41 = local11_10_m7f0e519210d9ce41;
                     local14_15_m7f0e519210d9ce41 < local12_11_m7f0e519210d9ce41;
                     local14_15_m7f0e519210d9ce41++
                  ) {
                     local8_7_m7f0e519210d9ce41.add(local4_1_m7f0e519210d9ce41.get(local14_15_m7f0e519210d9ce41 + 1));
                     local9_8_m7f0e519210d9ce41.add(local5_2_m7f0e519210d9ce41.get(local14_15_m7f0e519210d9ce41));
                  }
               } else {
                  List<IMovement> local14_18_m7f0e519210d9ce41 = build(local13_14_m7f0e519210d9ce41, arg1_m7f0e519210d9ce41);
                  if (local14_18_m7f0e519210d9ce41 == null) {
                     for (int local15_19_m7f0e519210d9ce41 = local11_10_m7f0e519210d9ce41;
                        local15_19_m7f0e519210d9ce41 < local12_11_m7f0e519210d9ce41;
                        local15_19_m7f0e519210d9ce41++
                     ) {
                        local8_7_m7f0e519210d9ce41.add(local4_1_m7f0e519210d9ce41.get(local15_19_m7f0e519210d9ce41 + 1));
                        local9_8_m7f0e519210d9ce41.add(local5_2_m7f0e519210d9ce41.get(local15_19_m7f0e519210d9ce41));
                     }
                  } else {
                     local10_9_m7f0e519210d9ce41 = true;

                     for (int local15_22_m7f0e519210d9ce41 = 1;
                        local15_22_m7f0e519210d9ce41 < local13_14_m7f0e519210d9ce41.size();
                        local15_22_m7f0e519210d9ce41++
                     ) {
                        local8_7_m7f0e519210d9ce41.add(local13_14_m7f0e519210d9ce41.get(local15_22_m7f0e519210d9ce41));
                     }

                     local9_8_m7f0e519210d9ce41.addAll(local14_18_m7f0e519210d9ce41);
                  }
               }

               local11_10_m7f0e519210d9ce41 = local12_11_m7f0e519210d9ce41;
            }
         }

         if (!local10_9_m7f0e519210d9ce41) {
            return arg0_m7f0e519210d9ce41;
         }

         PathStraightener.StraightenedPath local12_28_m7f0e519210d9ce41 = new PathStraightener.StraightenedPath(
            local8_7_m7f0e519210d9ce41, local9_8_m7f0e519210d9ce41, arg0_m7f0e519210d9ce41.getNumNodesConsidered(), arg0_m7f0e519210d9ce41.getGoal()
         );
         Helper.HELPER.logDebug("PathStraightener: путь выпрямлен, " + local6_3_m7f0e519210d9ce41 + " -> " + local8_7_m7f0e519210d9ce41.size() + " узлов");
         return local12_28_m7f0e519210d9ce41;
      } else {
         return arg0_m7f0e519210d9ce41;
      }
   }

   private PathStraightener() {
   }

   static final class StraightenedPath extends PathBase {
      private final List<BetterBlockPos> path;
      private final List<IMovement> movements;
      private final int numNodes;
      private final Goal goal;

      @Override
      public Goal getGoal() {
         return this.goal;
      }

      @Override
      public int getNumNodesConsidered() {
         return this.numNodes;
      }

      @Override
      public List<IMovement> movements() {
         return Collections.unmodifiableList(this.movements);
      }

      @Override
      public List<BetterBlockPos> positions() {
         return Collections.unmodifiableList(this.path);
      }

      StraightenedPath(
         List<BetterBlockPos> arg0_mc3083b3537b8ee15, List<IMovement> arg1_mc3083b3537b8ee15, int arg2_mc3083b3537b8ee15, Goal arg3_mc3083b3537b8ee15
      ) {
         this.path = arg0_mc3083b3537b8ee15;
         this.movements = arg1_mc3083b3537b8ee15;
         this.numNodes = arg2_mc3083b3537b8ee15;
         this.goal = arg3_mc3083b3537b8ee15;
         this.sanityCheck();
      }
   }
}
