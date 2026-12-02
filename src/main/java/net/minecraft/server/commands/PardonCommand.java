package net.minecraft.server.commands;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.UserBanList;

public class PardonCommand {
   private static final SimpleCommandExceptionType ERROR_NOT_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.pardon.failed"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mc3e949366f0e80d1) {
      arg0_mc3e949366f0e80d1.register(
         Commands.literal("pardon")
            .requires(arg0_m6ae5a0927a6ef027 -> arg0_m6ae5a0927a6ef027.hasPermission(3))
            .then(
               Commands.argument("targets", GameProfileArgument.gameProfile())
                  .suggests(
                     (arg0_m6608d688d53242c6, arg1_m6608d688d53242c6) -> SharedSuggestionProvider.suggest(
                        arg0_m6608d688d53242c6.getSource().getServer().getPlayerList().getBans().getUserList(), arg1_m6608d688d53242c6
                     )
                  )
                  .executes(
                     arg0_m0df3c0c22c898cac -> pardonPlayers(
                        arg0_m0df3c0c22c898cac.getSource(), GameProfileArgument.getGameProfiles(arg0_m0df3c0c22c898cac, "targets")
                     )
                  )
            )
      );
   }

   private static int pardonPlayers(CommandSourceStack arg0_m0ef5566bf1989d5d, Collection<GameProfile> arg1_m0ef5566bf1989d5d) throws CommandSyntaxException {
      UserBanList local2_1_m0ef5566bf1989d5d = arg0_m0ef5566bf1989d5d.getServer().getPlayerList().getBans();
      int local3_2_m0ef5566bf1989d5d = 0;

      for (GameProfile local5_4_m0ef5566bf1989d5d : arg1_m0ef5566bf1989d5d) {
         if (local2_1_m0ef5566bf1989d5d.isBanned(local5_4_m0ef5566bf1989d5d)) {
            local2_1_m0ef5566bf1989d5d.remove(local5_4_m0ef5566bf1989d5d);
            local3_2_m0ef5566bf1989d5d++;
            arg0_m0ef5566bf1989d5d.sendSuccess(
               () -> Component.translatable("commands.pardon.success", Component.literal(local5_4_m0ef5566bf1989d5d.getName())), true
            );
         }
      }

      if (local3_2_m0ef5566bf1989d5d == 0) {
         throw ERROR_NOT_BANNED.create();
      } else {
         return local3_2_m0ef5566bf1989d5d;
      }
   }
}
