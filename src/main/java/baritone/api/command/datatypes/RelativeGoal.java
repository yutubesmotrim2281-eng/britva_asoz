package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.utils.BetterBlockPos;
import java.util.stream.Stream;

public enum RelativeGoal implements IDatatypePost<Goal, BetterBlockPos> {
   INSTANCE;

   public Goal apply(IDatatypeContext arg0_m0d79d60a3b4eb7c3, BetterBlockPos arg1_m0d79d60a3b4eb7c3) throws CommandException {
      if (arg1_m0d79d60a3b4eb7c3 == null) {
         arg1_m0d79d60a3b4eb7c3 = BetterBlockPos.ORIGIN;
      }

      IArgConsumer local3_2_m0d79d60a3b4eb7c3 = arg0_m0d79d60a3b4eb7c3.getConsumer();
      GoalBlock local4_3_m0d79d60a3b4eb7c3 = local3_2_m0d79d60a3b4eb7c3.peekDatatypePostOrNull(RelativeGoalBlock.INSTANCE, arg1_m0d79d60a3b4eb7c3);
      if (local4_3_m0d79d60a3b4eb7c3 != null) {
         return local4_3_m0d79d60a3b4eb7c3;
      }

      GoalXZ local5_5_m0d79d60a3b4eb7c3 = local3_2_m0d79d60a3b4eb7c3.peekDatatypePostOrNull(RelativeGoalXZ.INSTANCE, arg1_m0d79d60a3b4eb7c3);
      if (local5_5_m0d79d60a3b4eb7c3 != null) {
         return local5_5_m0d79d60a3b4eb7c3;
      }

      GoalYLevel local6_7_m0d79d60a3b4eb7c3 = local3_2_m0d79d60a3b4eb7c3.peekDatatypePostOrNull(RelativeGoalYLevel.INSTANCE, arg1_m0d79d60a3b4eb7c3);
      return local6_7_m0d79d60a3b4eb7c3 != null ? local6_7_m0d79d60a3b4eb7c3 : new GoalBlock(arg1_m0d79d60a3b4eb7c3);
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m5723b9abf2d7daaa) {
      return arg0_m5723b9abf2d7daaa.getConsumer().tabCompleteDatatype(RelativeCoordinate.INSTANCE);
   }
}
