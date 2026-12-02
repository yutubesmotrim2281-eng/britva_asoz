package baritone.pathing.path;

import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import baritone.utils.pathing.PathBase;
import java.util.Collections;
import java.util.List;

public class CutoffPath extends PathBase {
   private final List<BetterBlockPos> path;
   private final List<IMovement> movements;
   private final int numNodes;
   private final Goal goal;

   @Override
   public int getNumNodesConsidered() {
      return this.numNodes;
   }

   @Override
   public Goal getGoal() {
      return this.goal;
   }

   @Override
   public List<IMovement> movements() {
      return Collections.unmodifiableList(this.movements);
   }

   public CutoffPath(IPath arg0_mc172bc856d4549a5, int arg1_mc172bc856d4549a5) {
      this(arg0_mc172bc856d4549a5, 0, arg1_mc172bc856d4549a5);
   }

   public CutoffPath(IPath arg0_mfd5c408417c97a29, int arg1_mfd5c408417c97a29, int arg2_mfd5c408417c97a29) {
      this.path = arg0_mfd5c408417c97a29.positions().subList(arg1_mfd5c408417c97a29, arg2_mfd5c408417c97a29 + 1);
      this.movements = arg0_mfd5c408417c97a29.movements().subList(arg1_mfd5c408417c97a29, arg2_mfd5c408417c97a29);
      this.numNodes = arg0_mfd5c408417c97a29.getNumNodesConsidered();
      this.goal = arg0_mfd5c408417c97a29.getGoal();
      this.sanityCheck();
   }

   @Override
   public List<BetterBlockPos> positions() {
      return Collections.unmodifiableList(this.path);
   }
}
