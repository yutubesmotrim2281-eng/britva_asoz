package baritone.command.argparser;

import baritone.api.command.argparser.IArgParser;
import baritone.api.command.argparser.IArgParserManager;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.exception.CommandNoParserForTypeException;
import baritone.api.command.registry.Registry;

public enum ArgParserManager implements IArgParserManager {
   INSTANCE;

   public final Registry<IArgParser> registry = new Registry<>();

   ArgParserManager() {
      DefaultArgParsers.ALL.forEach(this.registry::register);
   }

   @Override
   public <T> IArgParser.Stateless<T> getParserStateless(Class<T> arg0_meb1da07bb3c1d959) {
      return this.registry
         .descendingStream()
         .filter(IArgParser.Stateless.class::isInstance)
         .map(IArgParser.Stateless.class::cast)
         .filter(arg1_mb0b7fa7cb5250698 -> arg1_mb0b7fa7cb5250698.getTarget().isAssignableFrom(arg0_meb1da07bb3c1d959))
         .findFirst()
         .orElse(null);
   }

   @Override
   public <T, S> IArgParser.Stated<T, S> getParserStated(Class<T> arg0_m7d2406aec7dcf40f, Class<S> arg1_m7d2406aec7dcf40f) {
      return this.registry
         .descendingStream()
         .filter(IArgParser.Stated.class::isInstance)
         .map(IArgParser.Stated.class::cast)
         .filter(arg1_mba18bf5a8d49ce48 -> arg1_mba18bf5a8d49ce48.getTarget().isAssignableFrom(arg0_m7d2406aec7dcf40f))
         .filter(arg1_mf672830385932b33 -> arg1_mf672830385932b33.getStateType().isAssignableFrom(arg1_m7d2406aec7dcf40f))
         .map(IArgParser.Stated.class::cast)
         .findFirst()
         .orElse(null);
   }

   @Override
   public <T> T parseStateless(Class<T> arg0_m16b50ee6d03fc7c3, ICommandArgument arg1_m16b50ee6d03fc7c3) throws CommandInvalidTypeException {
      IArgParser.Stateless<T> local3_1_m16b50ee6d03fc7c3 = this.getParserStateless(arg0_m16b50ee6d03fc7c3);
      if (local3_1_m16b50ee6d03fc7c3 == null) {
         throw new CommandNoParserForTypeException(arg0_m16b50ee6d03fc7c3);
      }

      try {
         return local3_1_m16b50ee6d03fc7c3.parseArg(arg1_m16b50ee6d03fc7c3);
      } catch (Exception local4_5_m16b50ee6d03fc7c3) {
         throw new CommandInvalidTypeException(arg1_m16b50ee6d03fc7c3, arg0_m16b50ee6d03fc7c3.getSimpleName());
      }
   }

   @Override
   public <T, S> T parseStated(
      Class<T> arg0_ma066ac74f591c604, Class<S> arg1_ma066ac74f591c604, ICommandArgument arg2_ma066ac74f591c604, S arg3_ma066ac74f591c604
   ) throws CommandInvalidTypeException {
      IArgParser.Stated<T, S> local5_1_ma066ac74f591c604 = this.getParserStated(arg0_ma066ac74f591c604, arg1_ma066ac74f591c604);
      if (local5_1_ma066ac74f591c604 == null) {
         throw new CommandNoParserForTypeException(arg0_ma066ac74f591c604);
      }

      try {
         return local5_1_ma066ac74f591c604.parseArg(arg2_ma066ac74f591c604, arg3_ma066ac74f591c604);
      } catch (Exception local6_5_ma066ac74f591c604) {
         throw new CommandInvalidTypeException(arg2_ma066ac74f591c604, arg0_ma066ac74f591c604.getSimpleName());
      }
   }

   @Override
   public Registry<IArgParser> getRegistry() {
      return this.registry;
   }
}
