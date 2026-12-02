package net.minecraft.server.commands;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.execution.tasks.FallthroughTask;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.commands.data.DataCommands;

public class FunctionCommand {
   private static final DynamicCommandExceptionType ERROR_ARGUMENT_NOT_COMPOUND = new DynamicCommandExceptionType(
      arg0_m6d285d71a4700831 -> Component.translatableEscape("commands.function.error.argument_not_compound", arg0_m6d285d71a4700831)
   );
   static final DynamicCommandExceptionType ERROR_NO_FUNCTIONS = new DynamicCommandExceptionType(
      arg0_me1af61e5030d21cd -> Component.translatableEscape("commands.function.scheduled.no_functions", arg0_me1af61e5030d21cd)
   );
   @VisibleForTesting
   public static final Dynamic2CommandExceptionType ERROR_FUNCTION_INSTANTATION_FAILURE = new Dynamic2CommandExceptionType(
      (arg0_m7d2b659b40e64ad5, arg1_m7d2b659b40e64ad5) -> Component.translatableEscape(
         "commands.function.instantiationFailure", arg0_m7d2b659b40e64ad5, arg1_m7d2b659b40e64ad5
      )
   );
   public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = (arg0_m4a1cc515a008e817, arg1_m4a1cc515a008e817) -> {
      ServerFunctionManager local2_1_m4a1cc515a008e817 = arg0_m4a1cc515a008e817.getSource().getServer().getFunctions();
      SharedSuggestionProvider.suggestResource(local2_1_m4a1cc515a008e817.getTagNames(), arg1_m4a1cc515a008e817, "#");
      return SharedSuggestionProvider.suggestResource(local2_1_m4a1cc515a008e817.getFunctionNames(), arg1_m4a1cc515a008e817);
   };
   static final FunctionCommand.Callbacks<CommandSourceStack> FULL_CONTEXT_CALLBACKS = new FunctionCommand.Callbacks<CommandSourceStack>() {
      public void signalResult(CommandSourceStack arg0_me836caeb50c766b6, ResourceLocation arg1_me836caeb50c766b6, int arg2_me836caeb50c766b6) {
         arg0_me836caeb50c766b6.sendSuccess(
            () -> Component.translatable("commands.function.result", Component.translationArg(arg1_me836caeb50c766b6), arg2_me836caeb50c766b6), true
         );
      }
   };

   static CompoundTag getArgumentTag(NbtPathArgument.NbtPath arg0_m8f90d7290c29d6c4, DataAccessor arg1_m8f90d7290c29d6c4) throws CommandSyntaxException {
      Tag local2_1_m8f90d7290c29d6c4 = DataCommands.getSingleTag(arg0_m8f90d7290c29d6c4, arg1_m8f90d7290c29d6c4);
      if (local2_1_m8f90d7290c29d6c4 instanceof CompoundTag) {
         return (CompoundTag)local2_1_m8f90d7290c29d6c4;
      } else {
         throw ERROR_ARGUMENT_NOT_COMPOUND.create(local2_1_m8f90d7290c29d6c4.getType().getName());
      }
   }

   private static <T extends ExecutionCommandSource<T>> void queueFunctionsNoReturn(
      Collection<CommandFunction<T>> arg0_m98dd03e00d1985d2,
      @Nullable CompoundTag arg1_m98dd03e00d1985d2,
      T arg2_m98dd03e00d1985d2,
      T arg3_m98dd03e00d1985d2,
      ExecutionControl<T> arg4_m98dd03e00d1985d2,
      FunctionCommand.Callbacks<T> arg5_m98dd03e00d1985d2
   ) throws CommandSyntaxException {
      CommandDispatcher<T> local6_1_m98dd03e00d1985d2 = arg2_m98dd03e00d1985d2.dispatcher();
      T local7_2_m98dd03e00d1985d2 = arg3_m98dd03e00d1985d2.clearCallbacks();
      CommandResultCallback local8_3_m98dd03e00d1985d2 = arg2_m98dd03e00d1985d2.callback();
      if (!arg0_m98dd03e00d1985d2.isEmpty()) {
         if (arg0_m98dd03e00d1985d2.size() == 1) {
            CommandFunction<T> local9_4_m98dd03e00d1985d2 = arg0_m98dd03e00d1985d2.iterator().next();
            ResourceLocation local10_5_m98dd03e00d1985d2 = local9_4_m98dd03e00d1985d2.id();
            CommandResultCallback local11_6_m98dd03e00d1985d2 = decorateOutputIfNeeded(
               arg2_m98dd03e00d1985d2, arg5_m98dd03e00d1985d2, local10_5_m98dd03e00d1985d2, local8_3_m98dd03e00d1985d2
            );
            instantiateAndQueueFunctions(
               arg1_m98dd03e00d1985d2,
               arg4_m98dd03e00d1985d2,
               local6_1_m98dd03e00d1985d2,
               local7_2_m98dd03e00d1985d2,
               local9_4_m98dd03e00d1985d2,
               local10_5_m98dd03e00d1985d2,
               local11_6_m98dd03e00d1985d2,
               false
            );
         } else if (local8_3_m98dd03e00d1985d2 == CommandResultCallback.EMPTY) {
            for (CommandFunction<T> local10_10_m98dd03e00d1985d2 : arg0_m98dd03e00d1985d2) {
               ResourceLocation local11_11_m98dd03e00d1985d2 = local10_10_m98dd03e00d1985d2.id();
               CommandResultCallback local12_12_m98dd03e00d1985d2 = decorateOutputIfNeeded(
                  arg2_m98dd03e00d1985d2, arg5_m98dd03e00d1985d2, local11_11_m98dd03e00d1985d2, local8_3_m98dd03e00d1985d2
               );
               instantiateAndQueueFunctions(
                  arg1_m98dd03e00d1985d2,
                  arg4_m98dd03e00d1985d2,
                  local6_1_m98dd03e00d1985d2,
                  local7_2_m98dd03e00d1985d2,
                  local10_10_m98dd03e00d1985d2,
                  local11_11_m98dd03e00d1985d2,
                  local12_12_m98dd03e00d1985d2,
                  false
               );
            }
         } else {
            class Accumulator {
               boolean anyResult;
               int sum;

               public void add(int arg0_m707333b2a706c7d7) {
                  this.anyResult = true;
                  this.sum += arg0_m707333b2a706c7d7;
               }
            }

            Accumulator local9_16_m98dd03e00d1985d2 = new Accumulator();
            CommandResultCallback local10_17_m98dd03e00d1985d2 = (arg1_m536f6227e0888c54, arg2_m536f6227e0888c54) -> local9_16_m98dd03e00d1985d2.add(
               arg2_m536f6227e0888c54
            );

            for (CommandFunction<T> local12_19_m98dd03e00d1985d2 : arg0_m98dd03e00d1985d2) {
               ResourceLocation local13_20_m98dd03e00d1985d2 = local12_19_m98dd03e00d1985d2.id();
               CommandResultCallback local14_21_m98dd03e00d1985d2 = decorateOutputIfNeeded(
                  arg2_m98dd03e00d1985d2, arg5_m98dd03e00d1985d2, local13_20_m98dd03e00d1985d2, local10_17_m98dd03e00d1985d2
               );
               instantiateAndQueueFunctions(
                  arg1_m98dd03e00d1985d2,
                  arg4_m98dd03e00d1985d2,
                  local6_1_m98dd03e00d1985d2,
                  local7_2_m98dd03e00d1985d2,
                  local12_19_m98dd03e00d1985d2,
                  local13_20_m98dd03e00d1985d2,
                  local14_21_m98dd03e00d1985d2,
                  false
               );
            }

            arg4_m98dd03e00d1985d2.queueNext((arg2_m68f3f2655b90825e, arg3_m68f3f2655b90825e) -> {
               if (local9_16_m98dd03e00d1985d2.anyResult) {
                  local8_3_m98dd03e00d1985d2.onSuccess(local9_16_m98dd03e00d1985d2.sum);
               }
            });
         }
      }
   }

   private static <T extends ExecutionCommandSource<T>> CommandResultCallback decorateOutputIfNeeded(
      T arg0_m368f7882f68ad533,
      FunctionCommand.Callbacks<T> arg1_m368f7882f68ad533,
      ResourceLocation arg2_m368f7882f68ad533,
      CommandResultCallback arg3_m368f7882f68ad533
   ) {
      return arg0_m368f7882f68ad533.isSilent() ? arg3_m368f7882f68ad533 : (arg4_m89491e34e5e917ed, arg5_m89491e34e5e917ed) -> {
         arg1_m368f7882f68ad533.signalResult(arg0_m368f7882f68ad533, arg2_m368f7882f68ad533, arg5_m89491e34e5e917ed);
         arg3_m368f7882f68ad533.onResult(arg4_m89491e34e5e917ed, arg5_m89491e34e5e917ed);
      };
   }

   private static <T extends ExecutionCommandSource<T>> void queueFunctionsAsReturn(
      Collection<CommandFunction<T>> arg0_m5311ff03f3ec4014,
      @Nullable CompoundTag arg1_m5311ff03f3ec4014,
      T arg2_m5311ff03f3ec4014,
      T arg3_m5311ff03f3ec4014,
      ExecutionControl<T> arg4_m5311ff03f3ec4014,
      FunctionCommand.Callbacks<T> arg5_m5311ff03f3ec4014
   ) throws CommandSyntaxException {
      CommandDispatcher<T> local6_1_m5311ff03f3ec4014 = arg2_m5311ff03f3ec4014.dispatcher();
      T local7_2_m5311ff03f3ec4014 = arg3_m5311ff03f3ec4014.clearCallbacks();
      CommandResultCallback local8_3_m5311ff03f3ec4014 = CommandResultCallback.chain(
         arg2_m5311ff03f3ec4014.callback(), arg4_m5311ff03f3ec4014.currentFrame().returnValueConsumer()
      );

      for (CommandFunction<T> local10_5_m5311ff03f3ec4014 : arg0_m5311ff03f3ec4014) {
         ResourceLocation local11_6_m5311ff03f3ec4014 = local10_5_m5311ff03f3ec4014.id();
         CommandResultCallback local12_7_m5311ff03f3ec4014 = decorateOutputIfNeeded(
            arg2_m5311ff03f3ec4014, arg5_m5311ff03f3ec4014, local11_6_m5311ff03f3ec4014, local8_3_m5311ff03f3ec4014
         );
         instantiateAndQueueFunctions(
            arg1_m5311ff03f3ec4014,
            arg4_m5311ff03f3ec4014,
            local6_1_m5311ff03f3ec4014,
            local7_2_m5311ff03f3ec4014,
            local10_5_m5311ff03f3ec4014,
            local11_6_m5311ff03f3ec4014,
            local12_7_m5311ff03f3ec4014,
            true
         );
      }

      arg4_m5311ff03f3ec4014.queueNext(FallthroughTask.instance());
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mfbf9a5d0d7ea59d1) {
      LiteralArgumentBuilder<CommandSourceStack> local1_1_mfbf9a5d0d7ea59d1 = Commands.literal("with");

      for (DataCommands.DataProvider local3_3_mfbf9a5d0d7ea59d1 : DataCommands.SOURCE_PROVIDERS) {
         local3_3_mfbf9a5d0d7ea59d1.wrap(
            local1_1_mfbf9a5d0d7ea59d1, arg1_m6343ff66356156c1 -> arg1_m6343ff66356156c1.executes(new FunctionCommand.FunctionCustomExecutor() {
               @Override
               protected CompoundTag arguments(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException {
                  return local3_3_mfbf9a5d0d7ea59d1.access(var1).getData();
               }
            }).then(Commands.argument("path", NbtPathArgument.nbtPath()).executes(new FunctionCommand.FunctionCustomExecutor() {
               @Override
               protected CompoundTag arguments(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException {
                  return FunctionCommand.getArgumentTag(NbtPathArgument.getPath(var1, "path"), local3_3_mfbf9a5d0d7ea59d1.access(var1));
               }
            }))
         );
      }

      arg0_mfbf9a5d0d7ea59d1.register(
         Commands.literal("function")
            .requires(arg0_mc17829ea91ee0471 -> arg0_mc17829ea91ee0471.hasPermission(2))
            .then(Commands.argument("name", FunctionArgument.functions()).suggests(SUGGEST_FUNCTION).executes(new FunctionCommand.FunctionCustomExecutor() {
               @Nullable
               @Override
               protected CompoundTag arguments(CommandContext<CommandSourceStack> var1) {
                  return null;
               }
            }).then(Commands.argument("arguments", CompoundTagArgument.compoundTag()).executes(new FunctionCommand.FunctionCustomExecutor() {
               @Override
               protected CompoundTag arguments(CommandContext<CommandSourceStack> var1) {
                  return CompoundTagArgument.getCompoundTag(var1, "arguments");
               }
            })).then(local1_1_mfbf9a5d0d7ea59d1))
      );
   }

   public static <T extends ExecutionCommandSource<T>> void queueFunctions(
      Collection<CommandFunction<T>> arg0_mdaf4f9d537aad922,
      @Nullable CompoundTag arg1_mdaf4f9d537aad922,
      T arg2_mdaf4f9d537aad922,
      T arg3_mdaf4f9d537aad922,
      ExecutionControl<T> arg4_mdaf4f9d537aad922,
      FunctionCommand.Callbacks<T> arg5_mdaf4f9d537aad922,
      ChainModifiers arg6_mdaf4f9d537aad922
   ) throws CommandSyntaxException {
      if (arg6_mdaf4f9d537aad922.isReturn()) {
         queueFunctionsAsReturn(
            arg0_mdaf4f9d537aad922, arg1_mdaf4f9d537aad922, arg2_mdaf4f9d537aad922, arg3_mdaf4f9d537aad922, arg4_mdaf4f9d537aad922, arg5_mdaf4f9d537aad922
         );
      } else {
         queueFunctionsNoReturn(
            arg0_mdaf4f9d537aad922, arg1_mdaf4f9d537aad922, arg2_mdaf4f9d537aad922, arg3_mdaf4f9d537aad922, arg4_mdaf4f9d537aad922, arg5_mdaf4f9d537aad922
         );
      }
   }

   private static <T extends ExecutionCommandSource<T>> void instantiateAndQueueFunctions(
      @Nullable CompoundTag arg0_mc73fcafaf5a4a7b8,
      ExecutionControl<T> arg1_mc73fcafaf5a4a7b8,
      CommandDispatcher<T> arg2_mc73fcafaf5a4a7b8,
      T arg3_mc73fcafaf5a4a7b8,
      CommandFunction<T> arg4_mc73fcafaf5a4a7b8,
      ResourceLocation arg5_mc73fcafaf5a4a7b8,
      CommandResultCallback arg6_mc73fcafaf5a4a7b8,
      boolean arg7_mc73fcafaf5a4a7b8
   ) throws CommandSyntaxException {
      try {
         InstantiatedFunction<T> local8_1_mc73fcafaf5a4a7b8 = arg4_mc73fcafaf5a4a7b8.instantiate(arg0_mc73fcafaf5a4a7b8, arg2_mc73fcafaf5a4a7b8);
         arg1_mc73fcafaf5a4a7b8.queueNext(
            new CallFunction<>(local8_1_mc73fcafaf5a4a7b8, arg6_mc73fcafaf5a4a7b8, arg7_mc73fcafaf5a4a7b8).bind(arg3_mc73fcafaf5a4a7b8)
         );
      } catch (FunctionInstantiationException local8_4_mc73fcafaf5a4a7b8) {
         throw ERROR_FUNCTION_INSTANTATION_FAILURE.create(arg5_mc73fcafaf5a4a7b8, local8_4_mc73fcafaf5a4a7b8.messageComponent());
      }
   }

   public static CommandSourceStack modifySenderForExecution(CommandSourceStack arg0_mac26f8f9639617b3) {
      return arg0_mac26f8f9639617b3.withSuppressedOutput().withMaximumPermission(2);
   }

   public interface Callbacks<T> {
      void signalResult(T var1, ResourceLocation var2, int var3);
   }

   abstract static class FunctionCustomExecutor
      extends CustomCommandExecutor.WithErrorHandling<CommandSourceStack>
      implements CustomCommandExecutor.CommandAdapter<CommandSourceStack> {
      public void runGuarded(CommandSourceStack var1, ContextChain<CommandSourceStack> var2, ChainModifiers var3, ExecutionControl<CommandSourceStack> var4) throws CommandSyntaxException {
         com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> var5 = var2.getTopContext().copyFor(var1);
         Pair var6 = FunctionArgument.getFunctionCollection(var5, "name");
         Collection<CommandFunction<CommandSourceStack>> var7 = (Collection<CommandFunction<CommandSourceStack>>)var6.getSecond();
         if (var7.isEmpty()) {
            throw FunctionCommand.ERROR_NO_FUNCTIONS.create(Component.translationArg((ResourceLocation)var6.getFirst()));
         }

         CompoundTag var8 = this.arguments(var5);
         CommandSourceStack var9 = FunctionCommand.modifySenderForExecution(var1);
         if (var7.size() == 1) {
            var1.sendSuccess(
               () -> Component.translatable("commands.function.scheduled.single", Component.translationArg(((CommandFunction)var7.iterator().next()).id())),
               true
            );
         } else {
            var1.sendSuccess(
               () -> Component.translatable(
                  "commands.function.scheduled.multiple", ComponentUtils.formatList(var7.stream().map(CommandFunction::id).toList(), Component::translationArg)
               ),
               true
            );
         }

         FunctionCommand.queueFunctions(var7, var8, var1, var9, var4, FunctionCommand.FULL_CONTEXT_CALLBACKS, var3);
      }

      @Nullable
      protected abstract CompoundTag arguments(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;
   }
}
