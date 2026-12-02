package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.utils.BetterBlockPos;
import java.util.stream.Stream;
import net.minecraft.util.Mth;

public enum RelativeGoalXZ implements IDatatypePost<GoalXZ, BetterBlockPos> {
   INSTANCE;

   public GoalXZ apply(IDatatypeContext arg0_mefb1ecd2f975cbd4, BetterBlockPos arg1_mefb1ecd2f975cbd4) throws CommandException {
      if (arg1_mefb1ecd2f975cbd4 == null) {
         arg1_mefb1ecd2f975cbd4 = BetterBlockPos.ORIGIN;
      }

      IArgConsumer local3_2_mefb1ecd2f975cbd4 = arg0_mefb1ecd2f975cbd4.getConsumer();
      return new GoalXZ(
         Mth.floor(local3_2_mefb1ecd2f975cbd4.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_mefb1ecd2f975cbd4.x)),
         Mth.floor(local3_2_mefb1ecd2f975cbd4.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_mefb1ecd2f975cbd4.z))
      );
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m0d9e432b2e54dd4d) {
      IArgConsumer local2_1_m0d9e432b2e54dd4d = arg0_m0d9e432b2e54dd4d.getConsumer();
      return local2_1_m0d9e432b2e54dd4d.hasAtMost(2) ? local2_1_m0d9e432b2e54dd4d.tabCompleteDatatype(RelativeCoordinate.INSTANCE) : Stream.empty();
   }
}
