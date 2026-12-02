package net.minecraft.gametest.framework;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class TestFunctionArgument implements ArgumentType<TestFunction> {
   private static final Collection<String> EXAMPLES = Arrays.asList("techtests.piston", "techtests");

   public static TestFunction getTestFunction(CommandContext<CommandSourceStack> var0, String var1) {
      return var0.getArgument(var1, TestFunction.class);
   }

   public TestFunction parse(StringReader var1) throws CommandSyntaxException {
      String var2 = var1.readUnquotedString();
      java.util.Optional<net.minecraft.gametest.framework.TestFunction> var3 = GameTestRegistry.findTestFunction(var2);
      if (var3.isPresent()) {
         return (TestFunction)var3.get();
      }

      MutableComponent var4 = Component.literal("No such test: " + var2);
      throw new CommandSyntaxException(new SimpleCommandExceptionType(var4), var4);
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static <S> CompletableFuture<Suggestions> suggestTestFunction(CommandContext<S> var0, SuggestionsBuilder var1) {
      java.util.stream.Stream<java.lang.String> var2 = GameTestRegistry.getAllTestFunctions().stream().map(TestFunction::testName);
      return SharedSuggestionProvider.suggest(var2, var1);
   }

   public static TestFunctionArgument testFunctionArgument() {
      return new TestFunctionArgument();
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      return suggestTestFunction(var1, var2);
   }
}
