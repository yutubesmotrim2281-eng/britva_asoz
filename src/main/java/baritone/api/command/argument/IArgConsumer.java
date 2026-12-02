package baritone.api.command.argument;

import baritone.api.command.datatypes.IDatatype;
import baritone.api.command.datatypes.IDatatypeFor;
import baritone.api.command.datatypes.IDatatypePost;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.exception.CommandNotEnoughArgumentsException;
import baritone.api.command.exception.CommandTooManyArgumentsException;
import java.util.Deque;
import java.util.LinkedList;
import java.util.stream.Stream;

public interface IArgConsumer {
   <T> T peekDatatypeOrNull(IDatatypeFor<T> var1);

   String peekString(int var1) throws CommandNotEnoughArgumentsException;

   <T, O, D extends IDatatypePost<T, O>> T peekDatatypePost(D var1, O var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   <T> T peekAsOrNull(Class<T> var1, int var2) throws CommandNotEnoughArgumentsException;

   <T, D extends IDatatypeFor<T>> T getDatatypeForOrNull(D var1);

   ICommandArgument get() throws CommandNotEnoughArgumentsException;

   <T extends IDatatype> Stream<String> tabCompleteDatatype(T var1);

   <T, O> T peekDatatype(IDatatypePost<T, O> var1, O var2) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException;

   boolean hasExactlyOne();

   <T> T peekAs(Class<T> var1, int var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   boolean is(Class<?> var1, int var2) throws CommandNotEnoughArgumentsException;

   <E extends Enum<?>> E getEnum(Class<E> var1) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException;

   Deque<ICommandArgument> getConsumed();

   <T, D extends IDatatypeFor<T>> T getDatatypeForOrDefault(D var1, T var2);

   String consumedString();

   <E extends Enum<?>> E peekEnumOrNull(Class<E> var1, int var2) throws CommandNotEnoughArgumentsException;

   <T> T getAs(Class<T> var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   void requireMax(int var1) throws CommandTooManyArgumentsException;

   String peekString() throws CommandNotEnoughArgumentsException;

   boolean has(int var1);

   <T, O> T peekDatatype(IDatatypePost<T, O> var1) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException;

   void requireExactly(int var1) throws CommandException;

   <E extends Enum<?>> E peekEnum(Class<E> var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   ICommandArgument peek(int var1) throws CommandNotEnoughArgumentsException;

   <T> T peekAs(Class<T> var1) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException;

   <T, D extends IDatatypeFor<T>> T peekDatatypeForOrNull(Class<D> var1);

   void requireMin(int var1) throws CommandNotEnoughArgumentsException;

   <T> T peekAsOrDefault(Class<T> var1, T var2) throws CommandNotEnoughArgumentsException;

   <T, O, D extends IDatatypePost<T, O>> T peekDatatypePostOrNull(D var1, O var2);

   <T> T getAsOrDefault(Class<T> var1, T var2) throws CommandNotEnoughArgumentsException;

   <E extends Enum<?>> E getEnumOrDefault(Class<E> var1, E var2) throws CommandNotEnoughArgumentsException;

   boolean hasAtMostOne();

   ICommandArgument peek() throws CommandNotEnoughArgumentsException;

   boolean hasAny();

   IArgConsumer copy();

   <T, O, D extends IDatatypePost<T, O>> T getDatatypePostOrDefault(D var1, O var2, T var3);

   <T> T peekAsOrDefault(Class<T> var1, T var2, int var3) throws CommandNotEnoughArgumentsException;

   <T, O, D extends IDatatypePost<T, O>> T peekDatatypePostOrDefault(D var1, O var2, T var3);

   <T> T peekDatatype(IDatatypeFor<T> var1) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException;

   <T> T peekAsOrNull(Class<T> var1) throws CommandNotEnoughArgumentsException;

   <T, O> T peekDatatypeOrNull(IDatatypePost<T, O> var1);

   String rawRest();

   <E extends Enum<?>> E getEnumOrNull(Class<E> var1) throws CommandNotEnoughArgumentsException;

   <T, D extends IDatatypeFor<T>> T peekDatatypeForOrDefault(Class<D> var1, T var2);

   <T, D extends IDatatypeFor<T>> T peekDatatypeFor(Class<D> var1);

   <T, O, D extends IDatatypePost<T, O>> T getDatatypePostOrNull(D var1, O var2);

   <T, O, D extends IDatatypePost<T, O>> T getDatatypePost(D var1, O var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   <T, D extends IDatatypeFor<T>> T getDatatypeFor(D var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   String getString() throws CommandNotEnoughArgumentsException;

   <T> T getAsOrNull(Class<T> var1) throws CommandNotEnoughArgumentsException;

   LinkedList<ICommandArgument> getArgs();

   boolean hasConsumed();

   boolean is(Class<?> var1) throws CommandNotEnoughArgumentsException;

   <E extends Enum<?>> E peekEnumOrNull(Class<E> var1) throws CommandNotEnoughArgumentsException;

   boolean hasExactly(int var1);

   ICommandArgument consumed();

   <E extends Enum<?>> E peekEnum(Class<E> var1, int var2) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException;

   boolean hasAtMost(int var1);
}
