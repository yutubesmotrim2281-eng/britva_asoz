package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.utils.BetterBlockPos;
import java.util.stream.Stream;

public enum RelativeBlockPos implements IDatatypePost<BetterBlockPos, BetterBlockPos> {
   INSTANCE;

   public BetterBlockPos apply(IDatatypeContext arg0_m20d03fc9a9f6a1e5, BetterBlockPos arg1_m20d03fc9a9f6a1e5) throws CommandException {
      if (arg1_m20d03fc9a9f6a1e5 == null) {
         arg1_m20d03fc9a9f6a1e5 = BetterBlockPos.ORIGIN;
      }

      IArgConsumer local3_2_m20d03fc9a9f6a1e5 = arg0_m20d03fc9a9f6a1e5.getConsumer();
      return new BetterBlockPos(
         local3_2_m20d03fc9a9f6a1e5.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_m20d03fc9a9f6a1e5.x),
         local3_2_m20d03fc9a9f6a1e5.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_m20d03fc9a9f6a1e5.y),
         local3_2_m20d03fc9a9f6a1e5.getDatatypePost(RelativeCoordinate.INSTANCE, (double)arg1_m20d03fc9a9f6a1e5.z)
      );
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m2825a7944bde619b) throws CommandException {
      IArgConsumer local2_1_m2825a7944bde619b = arg0_m2825a7944bde619b.getConsumer();
      if (local2_1_m2825a7944bde619b.hasAny() && !local2_1_m2825a7944bde619b.has(4)) {
         while (local2_1_m2825a7944bde619b.has(2) && local2_1_m2825a7944bde619b.peekDatatypeOrNull(RelativeCoordinate.INSTANCE) != null) {
            local2_1_m2825a7944bde619b.get();
         }

         return local2_1_m2825a7944bde619b.tabCompleteDatatype(RelativeCoordinate.INSTANCE);
      } else {
         return Stream.empty();
      }
   }
}
