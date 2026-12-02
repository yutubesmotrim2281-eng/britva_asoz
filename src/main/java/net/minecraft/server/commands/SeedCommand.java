package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

public class SeedCommand {
   public static void register(CommandDispatcher<CommandSourceStack> arg0_m8d2ae1582fcd1586, boolean arg1_m8d2ae1582fcd1586) {
      arg0_m8d2ae1582fcd1586.register(
         Commands.literal("seed")
            .requires(arg1_me5316ffbfab21a3b -> !arg1_m8d2ae1582fcd1586 || arg1_me5316ffbfab21a3b.hasPermission(2))
            .executes(arg0_m1137d8bc192d7eed -> {
               long local1_1_m1137d8bc192d7eed = arg0_m1137d8bc192d7eed.getSource().getLevel().getSeed();
               Component local3_2_m1137d8bc192d7eed = ComponentUtils.copyOnClickText(String.valueOf(local1_1_m1137d8bc192d7eed));
               arg0_m1137d8bc192d7eed.getSource().sendSuccess(() -> Component.translatable("commands.seed.success", local3_2_m1137d8bc192d7eed), false);
               return (int)local1_1_m1137d8bc192d7eed;
            })
      );
   }
}
