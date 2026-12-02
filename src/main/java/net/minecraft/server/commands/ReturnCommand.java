package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.ContextChain;
import java.util.List;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.FallthroughTask;

public class ReturnCommand {
   public static <T extends ExecutionCommandSource<T>> void register(CommandDispatcher<T> var0) {
      var0.register(
         LiteralArgumentBuilder.<T>literal("return")
            .requires(var0x -> var0x.hasPermission(2))
            .then(
               RequiredArgumentBuilder.<T, Integer>argument("value", IntegerArgumentType.integer()).executes(new ReturnCommand.ReturnValueCustomExecutor<>())
            )
            .then(LiteralArgumentBuilder.<T>literal("fail").executes(new ReturnCommand.ReturnFailCustomExecutor<>()))
            .then(LiteralArgumentBuilder.<T>literal("run").forward(var0.getRoot(), new ReturnCommand.ReturnFromCommandCustomModifier<>(), false))
      );
   }

   static class ReturnFailCustomExecutor<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor.CommandAdapter<T> {
      public void run(T var1, ContextChain<T> var2, ChainModifiers var3, ExecutionControl<T> var4) {
         var1.callback().onFailure();
         Frame var5 = var4.currentFrame();
         var5.returnFailure();
         var5.discard();
      }
   }

   static class ReturnFromCommandCustomModifier<T extends ExecutionCommandSource<T>> implements CustomModifierExecutor.ModifierAdapter<T> {
      public void apply(T var1, List<T> var2, ContextChain<T> var3, ChainModifiers var4, ExecutionControl<T> var5) {
         if (var2.isEmpty()) {
            if (var4.isReturn()) {
               var5.queueNext(FallthroughTask.instance());
            }
         } else {
            var5.currentFrame().discard();
            com.mojang.brigadier.context.ContextChain<T> var6 = var3.nextStage();
            String var7 = var6.getTopContext().getInput();
            var5.queueNext(new BuildContexts.Continuation<>(var7, var6, var4.setReturn(), (T)var1, var2));
         }
      }
   }

   static class ReturnValueCustomExecutor<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor.CommandAdapter<T> {
      public void run(
         T arg0_m3406184d13295409, ContextChain<T> arg1_m3406184d13295409, ChainModifiers arg2_m3406184d13295409, ExecutionControl<T> arg3_m3406184d13295409
      ) {
         int local5_1_m3406184d13295409 = IntegerArgumentType.getInteger(arg1_m3406184d13295409.getTopContext(), "value");
         arg0_m3406184d13295409.callback().onSuccess(local5_1_m3406184d13295409);
         Frame local6_2_m3406184d13295409 = arg3_m3406184d13295409.currentFrame();
         local6_2_m3406184d13295409.returnSuccess(local5_1_m3406184d13295409);
         local6_2_m3406184d13295409.discard();
      }
   }
}
