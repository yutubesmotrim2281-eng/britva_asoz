package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import java.util.stream.Stream;
import net.minecraft.util.Mth;

public enum RelativeGoalBlock implements IDatatypePost<GoalBlock, BetterBlockPos> {
   INSTANCE;

   public GoalBlock apply(IDatatypeContext arg0_m46f075b3f2b04ecc, BetterBlockPos arg1_m46f075b3f2b04ecc) throws CommandException {
      if (arg1_m46f075b3f2b04ecc == null) {
         arg1_m46f075b3f2b04ecc = BetterBlockPos.ORIGIN;
      }

      IArgConsumer local3_2_m46f075b3f2b04ecc = arg0_m46f075b3f2b04ecc.getConsumer();
      return new GoalBlock(
         Mth.floor(local3_2_m46f075b3f2b04ecc.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_m46f075b3f2b04ecc.x)),
         Mth.floor(local3_2_m46f075b3f2b04ecc.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_m46f075b3f2b04ecc.y)),
         Mth.floor(local3_2_m46f075b3f2b04ecc.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_m46f075b3f2b04ecc.z))
      );
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_me1180a140962188b) {
      IArgConsumer local2_1_me1180a140962188b = arg0_me1180a140962188b.getConsumer();
      return local2_1_me1180a140962188b.hasAtMost(3) ? local2_1_me1180a140962188b.tabCompleteDatatype(RelativeCoordinate.INSTANCE) : Stream.empty();
   }
}
