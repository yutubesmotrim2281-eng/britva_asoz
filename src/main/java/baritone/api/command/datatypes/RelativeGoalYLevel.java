package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.utils.BetterBlockPos;
import java.util.stream.Stream;
import net.minecraft.util.Mth;

public enum RelativeGoalYLevel implements IDatatypePost<GoalYLevel, BetterBlockPos> {
   INSTANCE;

   public GoalYLevel apply(IDatatypeContext arg0_ma8086a41ca9efc9e, BetterBlockPos arg1_ma8086a41ca9efc9e) throws CommandException {
      if (arg1_ma8086a41ca9efc9e == null) {
         arg1_ma8086a41ca9efc9e = BetterBlockPos.ORIGIN;
      }

      return new GoalYLevel(Mth.floor(arg0_ma8086a41ca9efc9e.getConsumer().getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_ma8086a41ca9efc9e.y)));
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m3dd86db5f2c5f7a4) {
      IArgConsumer local2_1_m3dd86db5f2c5f7a4 = arg0_m3dd86db5f2c5f7a4.getConsumer();
      return local2_1_m3dd86db5f2c5f7a4.hasAtMost(1) ? local2_1_m3dd86db5f2c5f7a4.tabCompleteDatatype(RelativeCoordinate.INSTANCE) : Stream.empty();
   }
}
