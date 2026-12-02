package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FunctionArgument implements ArgumentType<FunctionArgument.Result> {
   private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "#foo");
   private static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(
      tagId -> Component.translatableEscape("arguments.function.tag.unknown", tagId)
   );
   private static final DynamicCommandExceptionType ERROR_UNKNOWN_FUNCTION = new DynamicCommandExceptionType(
      functionId -> Component.translatableEscape("arguments.function.unknown", functionId)
   );

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static Pair<ResourceLocation, Collection<CommandFunction<CommandSourceStack>>> getFunctionCollection(
      CommandContext<CommandSourceStack> context, String argumentName
   ) throws CommandSyntaxException {
      return context.getArgument(argumentName, FunctionArgument.Result.class).unwrapToCollection(context);
   }

   public static Pair<ResourceLocation, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> getFunctionOrTag(
      CommandContext<CommandSourceStack> context, String argumentName
   ) throws CommandSyntaxException {
      return context.getArgument(argumentName, FunctionArgument.Result.class).unwrap(context);
   }

   static Collection<CommandFunction<CommandSourceStack>> getFunctionTag(CommandContext<CommandSourceStack> context, ResourceLocation tagId) throws CommandSyntaxException {
      java.util.List<net.minecraft.commands.functions.CommandFunction<net.minecraft.commands.CommandSourceStack>> functions = ((CommandSourceStack)context.getSource()).getServer().getFunctions().getTag(tagId);
      if (functions == null) {
         throw ERROR_UNKNOWN_TAG.create(tagId.toString());
      } else {
         return functions;
      }
   }

   public static FunctionArgument functions() {
      return new FunctionArgument();
   }

   public FunctionArgument.Result parse(StringReader reader) throws CommandSyntaxException {
      if (reader.canRead() && reader.peek() == '#') {
         reader.skip();
         final ResourceLocation tagId = ResourceLocation.read(reader);
         return new FunctionArgument.Result() {
            @Override
            public Pair<ResourceLocation, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(
               CommandContext<CommandSourceStack> context
            ) throws CommandSyntaxException {
               return Pair.of(tagId, Either.right(FunctionArgument.getFunctionTag(context, tagId)));
            }

            @Override
            public Pair<ResourceLocation, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
               return Pair.of(tagId, FunctionArgument.getFunctionTag(context, tagId));
            }

            @Override
            public Collection<CommandFunction<CommandSourceStack>> create(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
               return FunctionArgument.getFunctionTag(context, tagId);
            }
         };
      } else {
         final ResourceLocation functionId = ResourceLocation.read(reader);
         return new FunctionArgument.Result() {
            @Override
            public Pair<ResourceLocation, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(
               CommandContext<CommandSourceStack> context
            ) throws CommandSyntaxException {
               return Pair.of(functionId, Either.left(FunctionArgument.getFunction(context, functionId)));
            }

            @Override
            public Pair<ResourceLocation, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
               return Pair.of(functionId, Collections.singleton(FunctionArgument.getFunction(context, functionId)));
            }

            @Override
            public Collection<CommandFunction<CommandSourceStack>> create(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
               return Collections.singleton(FunctionArgument.getFunction(context, functionId));
            }
         };
      }
   }

   public static Collection<CommandFunction<CommandSourceStack>> getFunctions(CommandContext<CommandSourceStack> context, String argumentName) throws CommandSyntaxException {
      return context.getArgument(argumentName, FunctionArgument.Result.class).create(context);
   }

   static CommandFunction<CommandSourceStack> getFunction(CommandContext<CommandSourceStack> context, ResourceLocation functionId) throws CommandSyntaxException {
      return ((CommandSourceStack)context.getSource()).getServer().getFunctions().get(functionId).orElseThrow(() -> ERROR_UNKNOWN_FUNCTION.create(functionId.toString()));
   }

   public interface Result {
      Pair<ResourceLocation, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(
         CommandContext<CommandSourceStack> context
      ) throws CommandSyntaxException;

      Collection<CommandFunction<CommandSourceStack>> create(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;

      Pair<ResourceLocation, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
   }
}
