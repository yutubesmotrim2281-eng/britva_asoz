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

public class OpCommand {
   private static final SimpleCommandExceptionType ERROR_ALREADY_OP = new SimpleCommandExceptionType(Component.translatable("commands.op.failed"));

   private static int opPlayers(CommandSourceStack arg0_m0d5a172f3c4fb03b, Collection<GameProfile> arg1_m0d5a172f3c4fb03b) throws CommandSyntaxException {
      PlayerList local2_1_m0d5a172f3c4fb03b = arg0_m0d5a172f3c4fb03b.getServer().getPlayerList();
      int local3_2_m0d5a172f3c4fb03b = 0;

      for (GameProfile local5_4_m0d5a172f3c4fb03b : arg1_m0d5a172f3c4fb03b) {
         if (!local2_1_m0d5a172f3c4fb03b.isOp(local5_4_m0d5a172f3c4fb03b)) {
            local2_1_m0d5a172f3c4fb03b.op(local5_4_m0d5a172f3c4fb03b);
            local3_2_m0d5a172f3c4fb03b++;
            arg0_m0d5a172f3c4fb03b.sendSuccess(() -> Component.translatable("commands.op.success", arg1_m0d5a172f3c4fb03b.iterator().next().getName()), true);
         }
      }

      if (local3_2_m0d5a172f3c4fb03b == 0) {
         throw ERROR_ALREADY_OP.create();
      } else {
         return local3_2_m0d5a172f3c4fb03b;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mc1d727b4d53f2206) {
      arg0_mc1d727b4d53f2206.register(
         Commands.literal("op")
            .requires(arg0_mefd46afcef6cea6d -> arg0_mefd46afcef6cea6d.hasPermission(3))
            .then(
               Commands.argument("targets", GameProfileArgument.gameProfile())
                  .suggests(
                     (arg0_m26c62c4404d8d746, arg1_m26c62c4404d8d746) -> {
                        PlayerList local2_1_m26c62c4404d8d746 = arg0_m26c62c4404d8d746.getSource().getServer().getPlayerList();
                        return SharedSuggestionProvider.suggest(
                           local2_1_m26c62c4404d8d746.getPlayers()
                              .stream()
                              .filter(arg1_m410227407d60ef15 -> !local2_1_m26c62c4404d8d746.isOp(arg1_m410227407d60ef15.getGameProfile()))
                              .map(arg0_m6a72f6802b598dd8 -> arg0_m6a72f6802b598dd8.getGameProfile().getName()),
                           arg1_m26c62c4404d8d746
                        );
                     }
                  )
                  .executes(
                     arg0_m74a4ee82424e3f8a -> opPlayers(
                        arg0_m74a4ee82424e3f8a.getSource(), GameProfileArgument.getGameProfiles(arg0_m74a4ee82424e3f8a, "targets")
                     )
                  )
            )
      );
   }
}
