package baritone.api.command.argument;

import baritone.api.command.exception.CommandInvalidTypeException;

public interface ICommandArgument {
   String getRawRest();

   <T> T getAs(Class<T> var1) throws CommandInvalidTypeException;

   int getIndex();

   String getValue();

   <T, S> boolean is(Class<T> var1, Class<S> var2, S var3);

   <T> boolean is(Class<T> var1);

   <E extends Enum<?>> E getEnum(Class<E> var1) throws CommandInvalidTypeException;

   <T, S> T getAs(Class<T> var1, Class<S> var2, S var3) throws CommandInvalidTypeException;
}
