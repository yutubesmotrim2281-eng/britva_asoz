package baritone.command.argument;

import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.command.argparser.ArgParserManager;
import java.util.stream.Stream;

class CommandArgument implements ICommandArgument {
   private final int index;
   private final String value;
   private final String rawRest;

   @Override
   public <T, S> T getAs(Class<T> arg0_m292a82b3c50c9115, Class<S> arg1_m292a82b3c50c9115, S arg2_m292a82b3c50c9115) throws CommandInvalidTypeException {
      return ArgParserManager.INSTANCE.parseStated(arg0_m292a82b3c50c9115, arg1_m292a82b3c50c9115, this, arg2_m292a82b3c50c9115);
   }

   @Override
   public <E extends Enum<?>> E getEnum(Class<E> arg0_m9d5ba68a0ce2717f) throws CommandInvalidTypeException {
      return Stream.of(arg0_m9d5ba68a0ce2717f.getEnumConstants())
         .filter(arg0_ma145d4c320b90850 -> arg0_ma145d4c320b90850.name().equalsIgnoreCase(this.value))
         .findFirst()
         .orElseThrow(() -> new CommandInvalidTypeException(this, arg0_m9d5ba68a0ce2717f.getSimpleName()));
   }

   @Override
   public <T> T getAs(Class<T> arg0_m0dbf26c734da5223) throws CommandInvalidTypeException {
      return ArgParserManager.INSTANCE.parseStateless(arg0_m0dbf26c734da5223, this);
   }

   @Override
   public String getValue() {
      return this.value;
   }

   @Override
   public <T> boolean is(Class<T> arg0_mf2bf1ca0b54cfa1c) {
      try {
         this.getAs(arg0_mf2bf1ca0b54cfa1c);
         return true;
      } catch (Throwable local2_3_mf2bf1ca0b54cfa1c) {
         return false;
      }
   }

   @Override
   public String getRawRest() {
      return this.rawRest;
   }

   CommandArgument(int arg0_meca4795afdc54136, String arg1_meca4795afdc54136, String arg2_meca4795afdc54136) {
      this.index = arg0_meca4795afdc54136;
      this.value = arg1_meca4795afdc54136;
      this.rawRest = arg2_meca4795afdc54136;
   }

   @Override
   public int getIndex() {
      return this.index;
   }

   @Override
   public <T, S> boolean is(Class<T> arg0_m2267af65d368e5b5, Class<S> arg1_m2267af65d368e5b5, S arg2_m2267af65d368e5b5) {
      try {
         this.getAs(arg0_m2267af65d368e5b5, arg1_m2267af65d368e5b5, arg2_m2267af65d368e5b5);
         return true;
      } catch (Throwable local4_3_m2267af65d368e5b5) {
         return false;
      }
   }
}
