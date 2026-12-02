package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public class KillCommand {
   private static int kill(CommandSourceStack var0, Collection<? extends Entity> var1) {
      for (Entity var3 : var1) {
         var3.kill(var0.getLevel());
      }

      if (var1.size() == 1) {
         var0.sendSuccess(() -> Component.translatable("commands.kill.success.single", ((Entity)var1.iterator().next()).getDisplayName()), true);
      } else {
         var0.sendSuccess(() -> Component.translatable("commands.kill.success.multiple", var1.size()), true);
      }

      return var1.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      var0.register(
         Commands.literal("kill")
            .requires(var0x -> var0x.hasPermission(2))
            .executes(var0x -> kill(var0x.getSource(), ImmutableList.of(var0x.getSource().getEntityOrException())))
            .then(
               Commands.argument("targets", EntityArgument.entities()).executes(var0x -> kill(var0x.getSource(), EntityArgument.getEntities(var0x, "targets")))
            )
      );
   }
}
