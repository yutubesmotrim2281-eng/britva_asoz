package net.minecraft.commands;

import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.network.chat.Component;

public class BrigadierExceptions implements BuiltInExceptionProvider {
   private static final Dynamic2CommandExceptionType DOUBLE_TOO_SMALL = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.double.low", var1, var0)
   );
   private static final Dynamic2CommandExceptionType DOUBLE_TOO_BIG = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.double.big", var1, var0)
   );
   private static final Dynamic2CommandExceptionType FLOAT_TOO_SMALL = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.float.low", var1, var0)
   );
   private static final Dynamic2CommandExceptionType FLOAT_TOO_BIG = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.float.big", var1, var0)
   );
   private static final Dynamic2CommandExceptionType INTEGER_TOO_SMALL = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.integer.low", var1, var0)
   );
   private static final Dynamic2CommandExceptionType INTEGER_TOO_BIG = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.integer.big", var1, var0)
   );
   private static final Dynamic2CommandExceptionType LONG_TOO_SMALL = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.long.low", var1, var0)
   );
   private static final Dynamic2CommandExceptionType LONG_TOO_BIG = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.long.big", var1, var0)
   );
   private static final DynamicCommandExceptionType LITERAL_INCORRECT = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("argument.literal.incorrect", var0)
   );
   private static final SimpleCommandExceptionType READER_EXPECTED_START_OF_QUOTE = new SimpleCommandExceptionType(
      Component.translatable("parsing.quote.expected.start")
   );
   private static final SimpleCommandExceptionType READER_EXPECTED_END_OF_QUOTE = new SimpleCommandExceptionType(
      Component.translatable("parsing.quote.expected.end")
   );
   private static final DynamicCommandExceptionType READER_INVALID_ESCAPE = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.quote.escape", var0)
   );
   private static final DynamicCommandExceptionType READER_INVALID_BOOL = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.bool.invalid", var0)
   );
   private static final DynamicCommandExceptionType READER_INVALID_INT = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.int.invalid", var0)
   );
   private static final SimpleCommandExceptionType READER_EXPECTED_INT = new SimpleCommandExceptionType(Component.translatable("parsing.int.expected"));
   private static final DynamicCommandExceptionType READER_INVALID_LONG = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.long.invalid", var0)
   );
   private static final SimpleCommandExceptionType READER_EXPECTED_LONG = new SimpleCommandExceptionType(Component.translatable("parsing.long.expected"));
   private static final DynamicCommandExceptionType READER_INVALID_DOUBLE = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.double.invalid", var0)
   );
   private static final SimpleCommandExceptionType READER_EXPECTED_DOUBLE = new SimpleCommandExceptionType(Component.translatable("parsing.double.expected"));
   private static final DynamicCommandExceptionType READER_INVALID_FLOAT = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.float.invalid", var0)
   );
   private static final SimpleCommandExceptionType READER_EXPECTED_FLOAT = new SimpleCommandExceptionType(Component.translatable("parsing.float.expected"));
   private static final SimpleCommandExceptionType READER_EXPECTED_BOOL = new SimpleCommandExceptionType(Component.translatable("parsing.bool.expected"));
   private static final DynamicCommandExceptionType READER_EXPECTED_SYMBOL = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("parsing.expected", var0)
   );
   private static final SimpleCommandExceptionType DISPATCHER_UNKNOWN_COMMAND = new SimpleCommandExceptionType(
      Component.translatable("command.unknown.command")
   );
   private static final SimpleCommandExceptionType DISPATCHER_UNKNOWN_ARGUMENT = new SimpleCommandExceptionType(
      Component.translatable("command.unknown.argument")
   );
   private static final SimpleCommandExceptionType DISPATCHER_EXPECTED_ARGUMENT_SEPARATOR = new SimpleCommandExceptionType(
      Component.translatable("command.expected.separator")
   );
   private static final DynamicCommandExceptionType DISPATCHER_PARSE_EXCEPTION = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("command.exception", var0)
   );

   @Override
   public Dynamic2CommandExceptionType longTooHigh() {
      return LONG_TOO_BIG;
   }

   @Override
   public DynamicCommandExceptionType literalIncorrect() {
      return LITERAL_INCORRECT;
   }

   @Override
   public Dynamic2CommandExceptionType longTooLow() {
      return LONG_TOO_SMALL;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedLong() {
      return READER_EXPECTED_LONG;
   }

   @Override
   public DynamicCommandExceptionType readerExpectedSymbol() {
      return READER_EXPECTED_SYMBOL;
   }

   @Override
   public DynamicCommandExceptionType readerInvalidInt() {
      return READER_INVALID_INT;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedBool() {
      return READER_EXPECTED_BOOL;
   }

   @Override
   public SimpleCommandExceptionType dispatcherUnknownCommand() {
      return DISPATCHER_UNKNOWN_COMMAND;
   }

   @Override
   public SimpleCommandExceptionType dispatcherUnknownArgument() {
      return DISPATCHER_UNKNOWN_ARGUMENT;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedDouble() {
      return READER_EXPECTED_DOUBLE;
   }

   @Override
   public DynamicCommandExceptionType readerInvalidBool() {
      return READER_INVALID_BOOL;
   }

   @Override
   public Dynamic2CommandExceptionType floatTooHigh() {
      return FLOAT_TOO_BIG;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedStartOfQuote() {
      return READER_EXPECTED_START_OF_QUOTE;
   }

   @Override
   public DynamicCommandExceptionType dispatcherParseException() {
      return DISPATCHER_PARSE_EXCEPTION;
   }

   @Override
   public Dynamic2CommandExceptionType doubleTooHigh() {
      return DOUBLE_TOO_BIG;
   }

   @Override
   public Dynamic2CommandExceptionType floatTooLow() {
      return FLOAT_TOO_SMALL;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedEndOfQuote() {
      return READER_EXPECTED_END_OF_QUOTE;
   }

   @Override
   public DynamicCommandExceptionType readerInvalidLong() {
      return READER_INVALID_LONG;
   }

   @Override
   public DynamicCommandExceptionType readerInvalidDouble() {
      return READER_INVALID_DOUBLE;
   }

   @Override
   public DynamicCommandExceptionType readerInvalidEscape() {
      return READER_INVALID_ESCAPE;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedFloat() {
      return READER_EXPECTED_FLOAT;
   }

   @Override
   public SimpleCommandExceptionType dispatcherExpectedArgumentSeparator() {
      return DISPATCHER_EXPECTED_ARGUMENT_SEPARATOR;
   }

   @Override
   public Dynamic2CommandExceptionType integerTooHigh() {
      return INTEGER_TOO_BIG;
   }

   @Override
   public SimpleCommandExceptionType readerExpectedInt() {
      return READER_EXPECTED_INT;
   }

   @Override
   public Dynamic2CommandExceptionType integerTooLow() {
      return INTEGER_TOO_SMALL;
   }

   @Override
   public Dynamic2CommandExceptionType doubleTooLow() {
      return DOUBLE_TOO_SMALL;
   }

   @Override
   public DynamicCommandExceptionType readerInvalidFloat() {
      return READER_INVALID_FLOAT;
   }
}
