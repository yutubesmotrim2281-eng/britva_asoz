package baritone.pathing.calc;

import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.Moves;
import baritone.pathing.path.CutoffPath;
import baritone.utils.pathing.PathBase;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Path extends PathBase {
   private final BetterBlockPos start;
   private final BetterBlockPos end;
   private final List<BetterBlockPos> path;
   private final List<Movement> movements;
   private final List<PathNode> nodes;
   private final Goal goal;
   private final int numNodes;
   private final CalculationContext context;
   private volatile boolean verified;

   private Movement runBackwards(BetterBlockPos arg0_m11da828b53416930, BetterBlockPos arg1_m11da828b53416930, double arg2_m11da828b53416930) {
      Movement local5_1_m11da828b53416930 = null;
      Movement local6_2_m11da828b53416930 = null;
      double local7_3_m11da828b53416930 = 0.0;
      double local9_4_m11da828b53416930 = Double.MAX_VALUE;

      for (Moves local14_6_m11da828b53416930 : Moves.values()) {
         Movement local15_7_m11da828b53416930 = local14_6_m11da828b53416930.apply0(this.context, arg0_m11da828b53416930);
         if (local15_7_m11da828b53416930.getDest().equals(arg1_m11da828b53416930)) {
            if (!this.context.allowFly) {
               local15_7_m11da828b53416930.override(Math.min(local15_7_m11da828b53416930.calculateCost(this.context), arg2_m11da828b53416930));
               return local15_7_m11da828b53416930;
            }

            double local16_9_m11da828b53416930 = local15_7_m11da828b53416930.calculateCost(this.context);
            if (local16_9_m11da828b53416930 >= 1000000.0) {
               if (local5_1_m11da828b53416930 == null) {
                  local5_1_m11da828b53416930 = local15_7_m11da828b53416930;
               }
            } else {
               double local18_11_m11da828b53416930 = Math.abs(local16_9_m11da828b53416930 - arg2_m11da828b53416930);
               if (local6_2_m11da828b53416930 == null || local18_11_m11da828b53416930 < local9_4_m11da828b53416930) {
                  local6_2_m11da828b53416930 = local15_7_m11da828b53416930;
                  local7_3_m11da828b53416930 = local16_9_m11da828b53416930;
                  local9_4_m11da828b53416930 = local18_11_m11da828b53416930;
               }
            }
         }
      }

      if (local6_2_m11da828b53416930 != null) {
         local6_2_m11da828b53416930.override(Math.min(local7_3_m11da828b53416930, arg2_m11da828b53416930));
         return local6_2_m11da828b53416930;
      } else if (local5_1_m11da828b53416930 != null) {
         local5_1_m11da828b53416930.override(arg2_m11da828b53416930);
         return local5_1_m11da828b53416930;
      } else {
         Helper.HELPER
            .logDebug(
               "Movement became impossible during calculation "
                  + arg0_m11da828b53416930
                  + " "
                  + arg1_m11da828b53416930
                  + " "
                  + arg1_m11da828b53416930.subtract(arg0_m11da828b53416930)
            );
         return null;
      }
   }

   @Override
   public List<IMovement> movements() {
      if (!this.verified) {
         throw new IllegalStateException("Path not yet verified");
      } else {
         return Collections.unmodifiableList(this.movements);
      }
   }

   Path(
      BetterBlockPos arg0_mf4b5600d4155fce0,
      PathNode arg1_mf4b5600d4155fce0,
      PathNode arg2_mf4b5600d4155fce0,
      int arg3_mf4b5600d4155fce0,
      Goal arg4_mf4b5600d4155fce0,
      CalculationContext arg5_mf4b5600d4155fce0
   ) {
      this.end = new BetterBlockPos(arg2_mf4b5600d4155fce0.x, arg2_mf4b5600d4155fce0.y, arg2_mf4b5600d4155fce0.z);
      this.numNodes = arg3_mf4b5600d4155fce0;
      this.movements = new ArrayList<>();
      this.goal = arg4_mf4b5600d4155fce0;
      this.context = arg5_mf4b5600d4155fce0;
      PathNode local7_1_mf4b5600d4155fce0 = arg2_mf4b5600d4155fce0;
      List<BetterBlockPos> local8_2_mf4b5600d4155fce0 = new ArrayList<>();
      List<PathNode> local9_3_mf4b5600d4155fce0 = new ArrayList<>();

      while (local7_1_mf4b5600d4155fce0 != null) {
         local9_3_mf4b5600d4155fce0.add(local7_1_mf4b5600d4155fce0);
         local8_2_mf4b5600d4155fce0.add(new BetterBlockPos(local7_1_mf4b5600d4155fce0.x, local7_1_mf4b5600d4155fce0.y, local7_1_mf4b5600d4155fce0.z));
         local7_1_mf4b5600d4155fce0 = local7_1_mf4b5600d4155fce0.previous;
      }

      BetterBlockPos local10_5_mf4b5600d4155fce0 = new BetterBlockPos(arg1_mf4b5600d4155fce0.x, arg1_mf4b5600d4155fce0.y, arg1_mf4b5600d4155fce0.z);
      if (!arg0_mf4b5600d4155fce0.equals(local10_5_mf4b5600d4155fce0) && arg1_mf4b5600d4155fce0.equals(arg2_mf4b5600d4155fce0)) {
         this.start = arg0_mf4b5600d4155fce0;
         PathNode local11_6_mf4b5600d4155fce0 = new PathNode(
            arg0_mf4b5600d4155fce0.x, arg0_mf4b5600d4155fce0.y, arg0_mf4b5600d4155fce0.z, arg4_mf4b5600d4155fce0
         );
         local11_6_mf4b5600d4155fce0.cost = 0.0;
         local9_3_mf4b5600d4155fce0.add(local11_6_mf4b5600d4155fce0);
         local8_2_mf4b5600d4155fce0.add(arg0_mf4b5600d4155fce0);
      } else {
         this.start = local10_5_mf4b5600d4155fce0;
      }

      this.path = Lists.reverse(local8_2_mf4b5600d4155fce0);
      this.nodes = Lists.reverse(local9_3_mf4b5600d4155fce0);
   }

   @Override
   public List<BetterBlockPos> positions() {
      return Collections.unmodifiableList(this.path);
   }

   @Override
   public IPath postProcess() {
      if (this.verified) {
         throw new IllegalStateException("Path must not be verified twice");
      }

      this.verified = true;
      boolean local1_2_mec9e27592bafb929 = this.assembleMovements();
      this.movements.forEach(arg0_md3b393e90f5fcca9 -> arg0_md3b393e90f5fcca9.checkLoadedChunk(this.context));
      if (local1_2_mec9e27592bafb929) {
         CutoffPath local2_3_mec9e27592bafb929 = new CutoffPath(this, this.movements().size());
         if (local2_3_mec9e27592bafb929.movements().size() != this.movements.size()) {
            throw new IllegalStateException("Path has wrong size after cutoff");
         } else {
            return local2_3_mec9e27592bafb929;
         }
      } else {
         this.sanityCheck();
         return this;
      }
   }

   @Override
   public BetterBlockPos getSrc() {
      return this.start;
   }

   private boolean assembleMovements() {
      if (!this.path.isEmpty() && this.movements.isEmpty()) {
         for (int local1_3_mce9b6afb6f6bf211 = 0; local1_3_mce9b6afb6f6bf211 < this.path.size() - 1; local1_3_mce9b6afb6f6bf211++) {
            double local2_4_mce9b6afb6f6bf211 = this.nodes.get(local1_3_mce9b6afb6f6bf211 + 1).cost - this.nodes.get(local1_3_mce9b6afb6f6bf211).cost;
            Movement local4_5_mce9b6afb6f6bf211 = this.runBackwards(
               this.path.get(local1_3_mce9b6afb6f6bf211), this.path.get(local1_3_mce9b6afb6f6bf211 + 1), local2_4_mce9b6afb6f6bf211
            );
            if (local4_5_mce9b6afb6f6bf211 == null) {
               return true;
            }

            this.movements.add(local4_5_mce9b6afb6f6bf211);
         }

         return false;
      } else {
         throw new IllegalStateException("Path must not be empty");
      }
   }

   @Override
   public BetterBlockPos getDest() {
      return this.end;
   }

   @Override
   public int getNumNodesConsidered() {
      return this.numNodes;
   }

   @Override
   public Goal getGoal() {
      return this.goal;
   }
}
