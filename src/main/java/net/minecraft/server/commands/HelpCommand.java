package net.minecraft.server.commands;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class HelpCommand {
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.help.failed"));

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      var0.register(Commands.literal("help").executes(var1 -> {
         java.util.Map<com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack>,java.lang.String> var2 = var0.getSmartUsage(var0.getRoot(), var1.getSource());

         for (String var4 : var2.values()) {
            var1.getSource().sendSuccess(() -> Component.literal("/" + var4), false);
         }

         return var2.size();
      }).then(Commands.argument("command", StringArgumentType.greedyString()).executes(var1 -> {
         com.mojang.brigadier.ParseResults<net.minecraft.commands.CommandSourceStack> var2 = var0.parse(StringArgumentType.getString(var1, "command"), var1.getSource());
         if (var2.getContext().getNodes().isEmpty()) {
            throw ERROR_FAILED.create();
         }

         Map<com.mojang.brigadier.tree.CommandNode<CommandSourceStack>, String> var3 = var0.getSmartUsage(Iterables.getLast(var2.getContext().getNodes()).getNode(), var1.getSource());

         for (String var5 : var3.values()) {
            var1.getSource().sendSuccess(() -> Component.literal("/" + var2.getReader().getString() + " " + var5), false);
         }

         return var3.size();
      })));
   }
}
