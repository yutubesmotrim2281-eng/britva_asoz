package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public enum RelativeCoordinate implements IDatatypePost<Double, Double> {
   INSTANCE;

   private static String ScalesAliasRegex = "[kKmM]";
   private static Pattern PATTERN = Pattern.compile("^(~?)([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(" + ScalesAliasRegex + "?)|)$");

   public Double apply(IDatatypeContext arg0_m32c6bfd05c03c968, Double arg1_m32c6bfd05c03c968) throws CommandException {
      if (arg1_m32c6bfd05c03c968 == null) {
         arg1_m32c6bfd05c03c968 = 0.0;
      }

      Matcher local3_2_m32c6bfd05c03c968 = PATTERN.matcher(arg0_m32c6bfd05c03c968.getConsumer().getString());
      if (!local3_2_m32c6bfd05c03c968.matches()) {
         throw new IllegalArgumentException("pattern doesn't match");
      }

      boolean local4_6_m32c6bfd05c03c968 = !local3_2_m32c6bfd05c03c968.group(1).isEmpty();
      double local5_9_m32c6bfd05c03c968 = local3_2_m32c6bfd05c03c968.group(2).isEmpty()
         ? 0.0
         : Double.parseDouble(local3_2_m32c6bfd05c03c968.group(2).replaceAll(ScalesAliasRegex, ""));
      if (local3_2_m32c6bfd05c03c968.group(2).toLowerCase().contains("k")) {
         local5_9_m32c6bfd05c03c968 *= 1000.0;
      }

      if (local3_2_m32c6bfd05c03c968.group(2).toLowerCase().contains("m")) {
         local5_9_m32c6bfd05c03c968 *= 1000000.0;
      }

      return local4_6_m32c6bfd05c03c968 ? arg1_m32c6bfd05c03c968 + local5_9_m32c6bfd05c03c968 : local5_9_m32c6bfd05c03c968;
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m887507bc4365c3b1) throws CommandException {
      IArgConsumer local2_1_m887507bc4365c3b1 = arg0_m887507bc4365c3b1.getConsumer();
      return !local2_1_m887507bc4365c3b1.has(2) && local2_1_m887507bc4365c3b1.getString().matches("^(~|$)") ? Stream.of("~") : Stream.empty();
   }
}
