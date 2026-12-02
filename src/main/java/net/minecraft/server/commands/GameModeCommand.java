package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;

public class GameModeCommand {
   public static final int PERMISSION_LEVEL = 2;

   private static void logGamemodeChange(CommandSourceStack arg0_m1801ad53b13b22a8, ServerPlayer arg1_m1801ad53b13b22a8, GameType arg2_m1801ad53b13b22a8) {
      Component local3_1_m1801ad53b13b22a8 = Component.translatable("gameMode." + arg2_m1801ad53b13b22a8.getName());
      if (arg0_m1801ad53b13b22a8.getEntity() == arg1_m1801ad53b13b22a8) {
         arg0_m1801ad53b13b22a8.sendSuccess(() -> Component.translatable("commands.gamemode.success.self", local3_1_m1801ad53b13b22a8), true);
      } else {
         if (arg0_m1801ad53b13b22a8.getLevel().getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK)) {
            arg1_m1801ad53b13b22a8.sendSystemMessage(Component.translatable("gameMode.changed", local3_1_m1801ad53b13b22a8));
         }

         arg0_m1801ad53b13b22a8.sendSuccess(
            () -> Component.translatable("commands.gamemode.success.other", arg1_m1801ad53b13b22a8.getDisplayName(), local3_1_m1801ad53b13b22a8), true
         );
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_med2cb01679740ef2) {
      arg0_med2cb01679740ef2.register(
         Commands.literal("gamemode")
            .requires(arg0_mfcddeabd3e23df85 -> arg0_mfcddeabd3e23df85.hasPermission(2))
            .then(
               Commands.argument("gamemode", GameModeArgument.gameMode())
                  .executes(
                     arg0_m0dbd3f98723ced2c -> setMode(
                        arg0_m0dbd3f98723ced2c,
                        Collections.singleton(arg0_m0dbd3f98723ced2c.getSource().getPlayerOrException()),
                        GameModeArgument.getGameMode(arg0_m0dbd3f98723ced2c, "gamemode")
                     )
                  )
                  .then(
                     Commands.argument("target", EntityArgument.players())
                        .executes(
                           arg0_m8e497ef66fc77a63 -> setMode(
                              arg0_m8e497ef66fc77a63,
                              EntityArgument.getPlayers(arg0_m8e497ef66fc77a63, "target"),
                              GameModeArgument.getGameMode(arg0_m8e497ef66fc77a63, "gamemode")
                           )
                        )
                  )
            )
      );
   }

   private static int setMode(
      CommandContext<CommandSourceStack> arg0_m6e187c2fba21b453, Collection<ServerPlayer> arg1_m6e187c2fba21b453, GameType arg2_m6e187c2fba21b453
   ) {
      int local3_1_m6e187c2fba21b453 = 0;

      for (ServerPlayer local5_3_m6e187c2fba21b453 : arg1_m6e187c2fba21b453) {
         if (local5_3_m6e187c2fba21b453.setGameMode(arg2_m6e187c2fba21b453)) {
            logGamemodeChange(arg0_m6e187c2fba21b453.getSource(), local5_3_m6e187c2fba21b453, arg2_m6e187c2fba21b453);
            local3_1_m6e187c2fba21b453++;
         }
      }

      return local3_1_m6e187c2fba21b453;
   }
}
