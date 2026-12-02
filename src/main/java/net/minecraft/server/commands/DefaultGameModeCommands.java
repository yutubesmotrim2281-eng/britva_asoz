package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class DefaultGameModeCommands {
   public static void register(CommandDispatcher<CommandSourceStack> arg0_mffb123327e4bdc02) {
      arg0_mffb123327e4bdc02.register(
         Commands.literal("defaultgamemode")
            .requires(arg0_mf9536ef3cd34372e -> arg0_mf9536ef3cd34372e.hasPermission(2))
            .then(
               Commands.argument("gamemode", GameModeArgument.gameMode())
                  .executes(
                     arg0_m9979504c6ee8d40d -> setMode(arg0_m9979504c6ee8d40d.getSource(), GameModeArgument.getGameMode(arg0_m9979504c6ee8d40d, "gamemode"))
                  )
            )
      );
   }

   private static int setMode(CommandSourceStack arg0_mbc29cc1a8aa29b6e, GameType arg1_mbc29cc1a8aa29b6e) {
      int local2_1_mbc29cc1a8aa29b6e = 0;
      MinecraftServer local3_2_mbc29cc1a8aa29b6e = arg0_mbc29cc1a8aa29b6e.getServer();
      local3_2_mbc29cc1a8aa29b6e.setDefaultGameType(arg1_mbc29cc1a8aa29b6e);
      GameType local4_3_mbc29cc1a8aa29b6e = local3_2_mbc29cc1a8aa29b6e.getForcedGameType();
      if (local4_3_mbc29cc1a8aa29b6e != null) {
         for (ServerPlayer local6_5_mbc29cc1a8aa29b6e : local3_2_mbc29cc1a8aa29b6e.getPlayerList().getPlayers()) {
            if (local6_5_mbc29cc1a8aa29b6e.setGameMode(local4_3_mbc29cc1a8aa29b6e)) {
               local2_1_mbc29cc1a8aa29b6e++;
            }
         }
      }

      arg0_mbc29cc1a8aa29b6e.sendSuccess(() -> Component.translatable("commands.defaultgamemode.success", arg1_mbc29cc1a8aa29b6e.getLongDisplayName()), true);
      return local2_1_mbc29cc1a8aa29b6e;
   }
}
