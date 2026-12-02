package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.ScoreAccess;

public class OperationArgument implements ArgumentType<OperationArgument.Operation> {
   private static final Collection<String> EXAMPLES = Arrays.asList("=", ">", "<");
   private static final SimpleCommandExceptionType ERROR_INVALID_OPERATION = new SimpleCommandExceptionType(
      Component.translatable("arguments.operation.invalid")
   );
   private static final SimpleCommandExceptionType ERROR_DIVIDE_BY_ZERO = new SimpleCommandExceptionType(Component.translatable("arguments.operation.div0"));

   private static OperationArgument.SimpleOperation getSimpleOperation(String arg0_m349e73098fce5ed7) throws CommandSyntaxException {
      return switch (arg0_m349e73098fce5ed7) {
         case "=" -> (arg0_m5a2014957e39574b, arg1_m5a2014957e39574b) -> arg1_m5a2014957e39574b;
         case "+=" -> Integer::sum;
         case "-=" -> (arg0_m03d9e300c9afcfb2, arg1_m03d9e300c9afcfb2) -> arg0_m03d9e300c9afcfb2 - arg1_m03d9e300c9afcfb2;
         case "*=" -> (arg0_m7bd75ccc41cfe48c, arg1_m7bd75ccc41cfe48c) -> arg0_m7bd75ccc41cfe48c * arg1_m7bd75ccc41cfe48c;
         case "/=" -> (arg0_m5808bc6414db5646, arg1_m5808bc6414db5646) -> {
            if (arg1_m5808bc6414db5646 == 0) {
               throw ERROR_DIVIDE_BY_ZERO.create();
            } else {
               return Mth.floorDiv(arg0_m5808bc6414db5646, arg1_m5808bc6414db5646);
            }
         };
         case "%=" -> (arg0_mf4cfa7acdfaabd17, arg1_mf4cfa7acdfaabd17) -> {
            if (arg1_mf4cfa7acdfaabd17 == 0) {
               throw ERROR_DIVIDE_BY_ZERO.create();
            } else {
               return Mth.positiveModulo(arg0_mf4cfa7acdfaabd17, arg1_mf4cfa7acdfaabd17);
            }
         };
         case "<" -> Math::min;
         case ">" -> Math::max;
         default -> throw ERROR_INVALID_OPERATION.create();
      };
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m50a4b15ab52ca5bd, SuggestionsBuilder arg1_m50a4b15ab52ca5bd) {
      return SharedSuggestionProvider.suggest(new String[]{"=", "+=", "-=", "*=", "/=", "%=", "<", ">", "><"}, arg1_m50a4b15ab52ca5bd);
   }

   public static OperationArgument.Operation getOperation(CommandContext<CommandSourceStack> arg0_mf3b5cf1a2ff744be, String arg1_mf3b5cf1a2ff744be) {
      return arg0_mf3b5cf1a2ff744be.getArgument(arg1_mf3b5cf1a2ff744be, OperationArgument.Operation.class);
   }

   private static OperationArgument.Operation getOperation(String arg0_m1a83505c65264697) throws CommandSyntaxException {
      return arg0_m1a83505c65264697.equals("><") ? (arg0_m981a34331d84f079, arg1_m981a34331d84f079) -> {
         int local2_1_m981a34331d84f079 = arg0_m981a34331d84f079.get();
         arg0_m981a34331d84f079.set(arg1_m981a34331d84f079.get());
         arg1_m981a34331d84f079.set(local2_1_m981a34331d84f079);
      } : getSimpleOperation(arg0_m1a83505c65264697);
   }

   public OperationArgument.Operation parse(StringReader arg0_m116031b191ae86f9) throws CommandSyntaxException {
      if (!arg0_m116031b191ae86f9.canRead()) {
         throw ERROR_INVALID_OPERATION.createWithContext(arg0_m116031b191ae86f9);
      }

      int local2_2_m116031b191ae86f9 = arg0_m116031b191ae86f9.getCursor();

      while (arg0_m116031b191ae86f9.canRead() && arg0_m116031b191ae86f9.peek() != ' ') {
         arg0_m116031b191ae86f9.skip();
      }

      return getOperation(arg0_m116031b191ae86f9.getString().substring(local2_2_m116031b191ae86f9, arg0_m116031b191ae86f9.getCursor()));
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static OperationArgument operation() {
      return new OperationArgument();
   }

   @FunctionalInterface
   public interface Operation {
      void apply(ScoreAccess var1, ScoreAccess var2) throws CommandSyntaxException;
   }

   @FunctionalInterface
   interface SimpleOperation extends OperationArgument.Operation {
      int apply(int var1, int var2) throws CommandSyntaxException;

      @Override
      default void apply(ScoreAccess var1, ScoreAccess var2) throws CommandSyntaxException {
         var1.set(this.apply(var1.get(), var2.get()));
      }
   }
}
