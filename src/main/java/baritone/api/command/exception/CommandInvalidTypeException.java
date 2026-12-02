package baritone.api.command.exception;

import baritone.api.command.argument.ICommandArgument;

public class CommandInvalidTypeException extends CommandInvalidArgumentException {
   public CommandInvalidTypeException(ICommandArgument arg0_me4c6f4abbbd8479e, String arg1_me4c6f4abbbd8479e) {
      super(arg0_me4c6f4abbbd8479e, String.format("Expected %s", arg1_me4c6f4abbbd8479e));
   }

   public CommandInvalidTypeException(ICommandArgument arg0_md2ee45ebaf442b33, String arg1_md2ee45ebaf442b33, String arg2_md2ee45ebaf442b33) {
      super(arg0_md2ee45ebaf442b33, String.format("Expected %s, but got %s instead", arg1_md2ee45ebaf442b33, arg2_md2ee45ebaf442b33));
   }

   public CommandInvalidTypeException(ICommandArgument arg0_m25ab3edec70b931e, String arg1_m25ab3edec70b931e, Throwable arg2_m25ab3edec70b931e) {
      super(arg0_m25ab3edec70b931e, String.format("Expected %s", arg1_m25ab3edec70b931e), arg2_m25ab3edec70b931e);
   }

   public CommandInvalidTypeException(
      ICommandArgument arg0_m722280c271cd35d5, String arg1_m722280c271cd35d5, String arg2_m722280c271cd35d5, Throwable arg3_m722280c271cd35d5
   ) {
      super(arg0_m722280c271cd35d5, String.format("Expected %s, but got %s instead", arg1_m722280c271cd35d5, arg2_m722280c271cd35d5), arg3_m722280c271cd35d5);
   }
}
