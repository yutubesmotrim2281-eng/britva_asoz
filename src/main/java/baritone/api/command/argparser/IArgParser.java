package baritone.api.command.argparser;

import baritone.api.command.argument.ICommandArgument;

public interface IArgParser<T> {
   Class<T> getTarget();

   interface Stated<T, S> extends IArgParser<T> {
      T parseArg(ICommandArgument var1, S var2) throws Exception;

      Class<S> getStateType();
   }

   interface Stateless<T> extends IArgParser<T> {
      T parseArg(ICommandArgument var1) throws Exception;
   }
}
