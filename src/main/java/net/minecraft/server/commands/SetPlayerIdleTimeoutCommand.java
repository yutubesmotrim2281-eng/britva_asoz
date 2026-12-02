package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class SetPlayerIdleTimeoutCommand {
   private static int setIdleTimeout(CommandSourceStack arg0_m8f76a984b380383c, int arg1_m8f76a984b380383c) {
      arg0_m8f76a984b380383c.getServer().setPlayerIdleTimeout(arg1_m8f76a984b380383c);
      if (arg1_m8f76a984b380383c > 0) {
         arg0_m8f76a984b380383c.sendSuccess(() -> Component.translatable("commands.setidletimeout.success", arg1_m8f76a984b380383c), true);
      } else {
         arg0_m8f76a984b380383c.sendSuccess(() -> Component.translatable("commands.setidletimeout.success.disabled"), true);
      }

      return arg1_m8f76a984b380383c;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m106f64733c55452c) {
      arg0_m106f64733c55452c.register(
         Commands.literal("setidletimeout")
            .requires(arg0_mf9837fe61dab3cef -> arg0_mf9837fe61dab3cef.hasPermission(3))
            .then(
               Commands.argument("minutes", IntegerArgumentType.integer(0))
                  .executes(
                     arg0_m65b8deb2ac3dee08 -> setIdleTimeout(
                        arg0_m65b8deb2ac3dee08.getSource(), IntegerArgumentType.getInteger(arg0_m65b8deb2ac3dee08, "minutes")
                     )
                  )
            )
      );
   }
}
