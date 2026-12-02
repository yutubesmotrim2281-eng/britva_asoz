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
import net.minecraft.server.players.PlayerList;

public class DeOpCommands {
   private static final SimpleCommandExceptionType ERROR_NOT_OP = new SimpleCommandExceptionType(Component.translatable("commands.deop.failed"));

   private static int deopPlayers(CommandSourceStack arg0_m7c1dfbb11f978a39, Collection<GameProfile> arg1_m7c1dfbb11f978a39) throws CommandSyntaxException {
      PlayerList local2_1_m7c1dfbb11f978a39 = arg0_m7c1dfbb11f978a39.getServer().getPlayerList();
      int local3_2_m7c1dfbb11f978a39 = 0;

      for (GameProfile local5_4_m7c1dfbb11f978a39 : arg1_m7c1dfbb11f978a39) {
         if (local2_1_m7c1dfbb11f978a39.isOp(local5_4_m7c1dfbb11f978a39)) {
            local2_1_m7c1dfbb11f978a39.deop(local5_4_m7c1dfbb11f978a39);
            local3_2_m7c1dfbb11f978a39++;
            arg0_m7c1dfbb11f978a39.sendSuccess(() -> Component.translatable("commands.deop.success", arg1_m7c1dfbb11f978a39.iterator().next().getName()), true);
         }
      }

      if (local3_2_m7c1dfbb11f978a39 == 0) {
         throw ERROR_NOT_OP.create();
      }

      arg0_m7c1dfbb11f978a39.getServer().kickUnlistedPlayers(arg0_m7c1dfbb11f978a39);
      return local3_2_m7c1dfbb11f978a39;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m7352516e8e16fc53) {
      arg0_m7352516e8e16fc53.register(
         Commands.literal("deop")
            .requires(arg0_m47a07d141a2a6cf9 -> arg0_m47a07d141a2a6cf9.hasPermission(3))
            .then(
               Commands.argument("targets", GameProfileArgument.gameProfile())
                  .suggests(
                     (arg0_m6cb799ea323259f4, arg1_m6cb799ea323259f4) -> SharedSuggestionProvider.suggest(
                        arg0_m6cb799ea323259f4.getSource().getServer().getPlayerList().getOpNames(), arg1_m6cb799ea323259f4
                     )
                  )
                  .executes(
                     arg0_m5976d1f39e22ca20 -> deopPlayers(
                        arg0_m5976d1f39e22ca20.getSource(), GameProfileArgument.getGameProfiles(arg0_m5976d1f39e22ca20, "targets")
                     )
                  )
            )
      );
   }
}
