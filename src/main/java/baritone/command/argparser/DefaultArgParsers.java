package baritone.command.argparser;

import baritone.api.command.argparser.IArgParser;
import baritone.api.command.argument.ICommandArgument;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DefaultArgParsers {
   public static final List<IArgParser<?>> ALL = Arrays.asList(
      DefaultArgParsers.IntArgumentParser.INSTANCE,
      DefaultArgParsers.LongArgumentParser.INSTANCE,
      DefaultArgParsers.FloatArgumentParser.INSTANCE,
      DefaultArgParsers.DoubleArgumentParser.INSTANCE,
      DefaultArgParsers.BooleanArgumentParser.INSTANCE
   );

   public static class BooleanArgumentParser implements IArgParser.Stateless<Boolean> {
      public static final DefaultArgParsers.BooleanArgumentParser INSTANCE = new DefaultArgParsers.BooleanArgumentParser();
      public static final List<String> TRUTHY_VALUES = Arrays.asList("1", "true", "yes", "t", "y", "on", "enable");
      public static final List<String> FALSY_VALUES = Arrays.asList("0", "false", "no", "f", "n", "off", "disable");

      public Boolean parseArg(ICommandArgument arg0_m1af2319e9ccc7534) throws RuntimeException {
         String local2_1_m1af2319e9ccc7534 = arg0_m1af2319e9ccc7534.getValue();
         if (TRUTHY_VALUES.contains(local2_1_m1af2319e9ccc7534.toLowerCase(Locale.US))) {
            return true;
         } else if (FALSY_VALUES.contains(local2_1_m1af2319e9ccc7534.toLowerCase(Locale.US))) {
            return false;
         } else {
            throw new IllegalArgumentException("invalid boolean");
         }
      }

      @Override
      public Class<Boolean> getTarget() {
         return Boolean.class;
      }
   }

   public enum DoubleArgumentParser implements IArgParser.Stateless<Double> {
      INSTANCE;

      @Override
      public Class<Double> getTarget() {
         return Double.class;
      }

      public Double parseArg(ICommandArgument arg0_md0c538a526cd572c) throws RuntimeException {
         String local2_1_md0c538a526cd572c = arg0_md0c538a526cd572c.getValue();
         if (!local2_1_md0c538a526cd572c.matches("^([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)|)$")) {
            throw new IllegalArgumentException("failed double format check");
         } else {
            return Double.parseDouble(local2_1_md0c538a526cd572c);
         }
      }
   }

   public enum FloatArgumentParser implements IArgParser.Stateless<Float> {
      INSTANCE;

      @Override
      public Class<Float> getTarget() {
         return Float.class;
      }

      public Float parseArg(ICommandArgument arg0_md11b6cf2f7b94cc8) throws RuntimeException {
         String local2_1_md11b6cf2f7b94cc8 = arg0_md11b6cf2f7b94cc8.getValue();
         if (!local2_1_md11b6cf2f7b94cc8.matches("^([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)|)$")) {
            throw new IllegalArgumentException("failed float format check");
         } else {
            return Float.parseFloat(local2_1_md11b6cf2f7b94cc8);
         }
      }
   }

   public enum IntArgumentParser implements IArgParser.Stateless<Integer> {
      INSTANCE;

      @Override
      public Class<Integer> getTarget() {
         return Integer.class;
      }

      public Integer parseArg(ICommandArgument arg0_m8d7e42ea060076e7) throws RuntimeException {
         return Integer.parseInt(arg0_m8d7e42ea060076e7.getValue());
      }
   }

   public enum LongArgumentParser implements IArgParser.Stateless<Long> {
      INSTANCE;

      @Override
      public Class<Long> getTarget() {
         return Long.class;
      }

      public Long parseArg(ICommandArgument arg0_m8c2edd596e8631d9) throws RuntimeException {
         return Long.parseLong(arg0_m8c2edd596e8631d9.getValue());
      }
   }
}
