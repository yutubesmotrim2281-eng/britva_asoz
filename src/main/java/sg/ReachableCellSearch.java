package sg;

import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;

public final class ReachableCellSearch {
   public static final double NEAR_RADIUS = 6.0;
   public static final double WIDE_RADIUS = 12.0;
   public static final long NO_CELL = Long.MIN_VALUE;
   private static final long NULL_STEPS_RESULT = Long.MIN_VALUE;
   private static final long INITIAL_NEAREST_CELL = Long.MIN_VALUE;
   private static final double CELL_X_CENTER = 0.5;
   private static final double CELL_Z_CENTER = 0.5;
   private static final double VERTICAL_DISTANCE_WEIGHT = 0.25;
   private static final double NEARBY_RADIUS = 6.0;
   private static final long NO_NEARBY_CELL = Long.MIN_VALUE;
   private static final double FIRST_SEARCH_RADIUS = 6.0;
   private static final long FIRST_SEARCH_MISS = Long.MIN_VALUE;
   private static final double SECOND_SEARCH_RADIUS = 12.0;
   private static final long SECOND_SEARCH_MISS = Long.MIN_VALUE;
   private static final long NO_FALLBACK_CELL = Long.MIN_VALUE;
   private static final long FALLBACK_MISS = Long.MIN_VALUE;

   public static long findNearest(
      Map<Long, Integer> steps,
      Set<Long> mainland,
      Set<Long> back,
      double x,
      double y,
      double z,
      double radius,
      boolean excludeBlocked,
      boolean requireMainland,
      LongPredicate blockedCell
   ) {
      if (steps == null) {
         return NULL_STEPS_RESULT;
      }

      long nearestCell = INITIAL_NEAREST_CELL;
      double nearestDistanceSquared = radius * radius;
      boolean filterMainland = requireMainland && mainland != null && !mainland.isEmpty();
      boolean filterBack = back != null && !back.isEmpty();

      for (long cell : steps.keySet()) {
         if ((!filterMainland || mainland.contains(cell))
            && (!filterBack || back.contains(cell))
            && (!excludeBlocked || blockedCell == null || !blockedCell.test(cell))) {
            double deltaX = sg.WorldReachabilitySearch.unpackX(cell) + CELL_X_CENTER - x;
            double deltaZ = sg.WorldReachabilitySearch.unpackZ(cell) + CELL_Z_CENTER - z;
            double deltaY = sg.WorldReachabilitySearch.unpackY(cell) - y;
            double distanceSquared = deltaX * deltaX
               + deltaZ * deltaZ
               + VERTICAL_DISTANCE_WEIGHT * deltaY * deltaY;
            if (distanceSquared < nearestDistanceSquared) {
               nearestDistanceSquared = distanceSquared;
               nearestCell = cell;
            }
         }
      }

      return nearestCell;
   }

   public static boolean hasNearby(
      Map<Long, Integer> steps,
      Set<Long> mainland,
      Set<Long> back,
      double x,
      double y,
      double z,
      LongPredicate blockedCell
   ) {
      return findNearest(
            steps,
            mainland,
            back,
            x,
            y,
            z,
            NEARBY_RADIUS,
            true,
            true,
            blockedCell
         )
         != NO_NEARBY_CELL;
   }

   public static long findWithFallback(
      Map<Long, Integer> steps,
      Set<Long> mainland,
      Set<Long> back,
      double x,
      double y,
      double z,
      long fallbackCell,
      LongPredicate blockedCell
   ) {
      long nearestCell = findNearest(
         steps,
         mainland,
         back,
         x,
         y,
         z,
         FIRST_SEARCH_RADIUS,
         true,
         true,
         blockedCell
      );
      if (nearestCell != FIRST_SEARCH_MISS) {
         return nearestCell;
      } else {
         nearestCell = findNearest(
            steps,
            mainland,
            back,
            x,
            y,
            z,
            SECOND_SEARCH_RADIUS,
            true,
            true,
            blockedCell
         );
         if (nearestCell != SECOND_SEARCH_MISS) {
            return nearestCell;
         } else {
            return fallbackCell == NO_FALLBACK_CELL
                  || steps == null
                  || !steps.containsKey(fallbackCell)
                  || back != null && !back.isEmpty() && !back.contains(fallbackCell)
               ? FALLBACK_MISS
               : fallbackCell;
         }
      }
   }

   private ReachableCellSearch() {
   }
}
