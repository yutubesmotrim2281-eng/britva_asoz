package baritone.pathing.path;

import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import baritone.utils.pathing.PathBase;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public class SplicedPath extends PathBase {
   private final List<BetterBlockPos> path;
   private final List<IMovement> movements;
   private final int numNodes;
   private final Goal goal;

   @Override
   public List<IMovement> movements() {
      return Collections.unmodifiableList(this.movements);
   }

   @Override
   public int getNumNodesConsidered() {
      return this.numNodes;
   }

   @Override
   public Goal getGoal() {
      return this.goal;
   }

   public static Optional<SplicedPath> trySplice(IPath arg0_m12b51de8b93cf954, IPath arg1_m12b51de8b93cf954, boolean arg2_m12b51de8b93cf954) {
      if (arg1_m12b51de8b93cf954 != null && arg0_m12b51de8b93cf954 != null) {
         if (!arg0_m12b51de8b93cf954.getDest().equals(arg1_m12b51de8b93cf954.getSrc())) {
            return Optional.empty();
         }

         HashSet<BetterBlockPos> local3_4_m12b51de8b93cf954 = new HashSet<>(arg1_m12b51de8b93cf954.positions());
         int local4_5_m12b51de8b93cf954 = -1;

         for (int local5_6_m12b51de8b93cf954 = 0; local5_6_m12b51de8b93cf954 < arg0_m12b51de8b93cf954.length() - 1; local5_6_m12b51de8b93cf954++) {
            if (local3_4_m12b51de8b93cf954.contains(arg0_m12b51de8b93cf954.positions().get(local5_6_m12b51de8b93cf954))) {
               local4_5_m12b51de8b93cf954 = local5_6_m12b51de8b93cf954;
               break;
            }
         }

         if (local4_5_m12b51de8b93cf954 != -1) {
            if (!arg2_m12b51de8b93cf954) {
               return Optional.empty();
            }
         } else {
            local4_5_m12b51de8b93cf954 = arg0_m12b51de8b93cf954.length() - 1;
         }

         int local5_11_m12b51de8b93cf954 = arg1_m12b51de8b93cf954.positions().indexOf(arg0_m12b51de8b93cf954.positions().get(local4_5_m12b51de8b93cf954));
         if (!arg2_m12b51de8b93cf954 && local5_11_m12b51de8b93cf954 != 0) {
            throw new IllegalStateException("Paths to be spliced are overlapping incorrectly");
         }

         List<BetterBlockPos> local6_13_m12b51de8b93cf954 = new ArrayList<>();
         List<IMovement> local7_14_m12b51de8b93cf954 = new ArrayList<>();
         local6_13_m12b51de8b93cf954.addAll(arg0_m12b51de8b93cf954.positions().subList(0, local4_5_m12b51de8b93cf954 + 1));
         local7_14_m12b51de8b93cf954.addAll(arg0_m12b51de8b93cf954.movements().subList(0, local4_5_m12b51de8b93cf954));
         local6_13_m12b51de8b93cf954.addAll(arg1_m12b51de8b93cf954.positions().subList(local5_11_m12b51de8b93cf954 + 1, arg1_m12b51de8b93cf954.length()));
         local7_14_m12b51de8b93cf954.addAll(arg1_m12b51de8b93cf954.movements().subList(local5_11_m12b51de8b93cf954, arg1_m12b51de8b93cf954.length() - 1));
         return Optional.of(
            new SplicedPath(
               local6_13_m12b51de8b93cf954,
               local7_14_m12b51de8b93cf954,
               arg0_m12b51de8b93cf954.getNumNodesConsidered() + arg1_m12b51de8b93cf954.getNumNodesConsidered(),
               arg0_m12b51de8b93cf954.getGoal()
            )
         );
      } else {
         return Optional.empty();
      }
   }

   @Override
   public int length() {
      return this.path.size();
   }

   @Override
   public List<BetterBlockPos> positions() {
      return Collections.unmodifiableList(this.path);
   }

   private SplicedPath(
      List<BetterBlockPos> arg0_m704e7cf4082bfe5a, List<IMovement> arg1_m704e7cf4082bfe5a, int arg2_m704e7cf4082bfe5a, Goal arg3_m704e7cf4082bfe5a
   ) {
      this.path = arg0_m704e7cf4082bfe5a;
      this.movements = arg1_m704e7cf4082bfe5a;
      this.numNodes = arg2_m704e7cf4082bfe5a;
      this.goal = arg3_m704e7cf4082bfe5a;
      this.sanityCheck();
   }
}
