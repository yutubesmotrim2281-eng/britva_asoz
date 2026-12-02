package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class KickCommand {
   private static final SimpleCommandExceptionType ERROR_KICKING_OWNER = new SimpleCommandExceptionType(Component.translatable("commands.kick.owner.failed"));
   private static final SimpleCommandExceptionType ERROR_SINGLEPLAYER = new SimpleCommandExceptionType(
      Component.translatable("commands.kick.singleplayer.failed")
   );

   private static int kickPlayers(CommandSourceStack arg0_m08d060f9cad8372f, Collection<ServerPlayer> arg1_m08d060f9cad8372f, Component arg2_m08d060f9cad8372f) throws CommandSyntaxException {
      if (!arg0_m08d060f9cad8372f.getServer().isPublished()) {
         throw ERROR_SINGLEPLAYER.create();
      }

      int local3_2_m08d060f9cad8372f = 0;

      for (ServerPlayer local5_4_m08d060f9cad8372f : arg1_m08d060f9cad8372f) {
         if (!arg0_m08d060f9cad8372f.getServer().isSingleplayerOwner(local5_4_m08d060f9cad8372f.getGameProfile())) {
            local5_4_m08d060f9cad8372f.connection.disconnect(arg2_m08d060f9cad8372f);
            arg0_m08d060f9cad8372f.sendSuccess(
               () -> Component.translatable("commands.kick.success", local5_4_m08d060f9cad8372f.getDisplayName(), arg2_m08d060f9cad8372f), true
            );
            local3_2_m08d060f9cad8372f++;
         }
      }

      if (local3_2_m08d060f9cad8372f == 0) {
         throw ERROR_KICKING_OWNER.create();
      } else {
         return local3_2_m08d060f9cad8372f;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_md00bea457edd3540) {
      arg0_md00bea457edd3540.register(
         Commands.literal("kick")
            .requires(arg0_mab453da58f576588 -> arg0_mab453da58f576588.hasPermission(3))
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .executes(
                     arg0_mf945f30ff3a85b92 -> kickPlayers(
                        arg0_mf945f30ff3a85b92.getSource(),
                        EntityArgument.getPlayers(arg0_mf945f30ff3a85b92, "targets"),
                        Component.translatable("multiplayer.disconnect.kicked")
                     )
                  )
                  .then(
                     Commands.argument("reason", MessageArgument.message())
                        .executes(
                           arg0_md849ecfeffc5a461 -> kickPlayers(
                              arg0_md849ecfeffc5a461.getSource(),
                              EntityArgument.getPlayers(arg0_md849ecfeffc5a461, "targets"),
                              MessageArgument.getMessage(arg0_md849ecfeffc5a461, "reason")
                           )
                        )
                  )
            )
      );
   }
}
