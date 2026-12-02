package baritone.api.pathing.calc;

import baritone.api.pathing.goals.Goal;
import baritone.api.utils.PathCalculationResult;
import java.util.Optional;

public interface IPathFinder {
   PathCalculationResult calculate(long var1, long var3);

   Optional<IPath> bestPathSoFar();

   Goal getGoal();

   Optional<IPath> pathToMostRecentNodeConsidered();

   boolean isFinished();
}
