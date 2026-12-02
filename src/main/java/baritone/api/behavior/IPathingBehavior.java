package baritone.api.behavior;

import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.calc.IPathFinder;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.path.IPathExecutor;
import java.util.Optional;

public interface IPathingBehavior extends IBehavior {
   boolean cancelEverything();

   IPathExecutor getNext();

   IPathExecutor getCurrent();

   Optional<? extends IPathFinder> getInProgress();

   boolean isPathing();

   default boolean hasPath() {
      return this.getCurrent() != null;
   }

   void forceCancel();

   default Optional<IPath> getPath() {
      return Optional.ofNullable(this.getCurrent()).map(IPathExecutor::getPath);
   }

   default Optional<Double> ticksRemainingInSegment() {
      return this.ticksRemainingInSegment(true);
   }

   default Optional<Double> ticksRemainingInSegment(boolean arg0_ma3bf14e311e90eda) {
      IPathExecutor local2_1_ma3bf14e311e90eda = this.getCurrent();
      if (local2_1_ma3bf14e311e90eda == null) {
         return Optional.empty();
      }

      int local3_5_ma3bf14e311e90eda = arg0_ma3bf14e311e90eda ? local2_1_ma3bf14e311e90eda.getPosition() : local2_1_ma3bf14e311e90eda.getPosition() + 1;
      return Optional.of(local2_1_ma3bf14e311e90eda.getPath().ticksRemainingFrom(local3_5_ma3bf14e311e90eda));
   }

   Optional<Double> estimatedTicksToGoal();

   Goal getGoal();
}
