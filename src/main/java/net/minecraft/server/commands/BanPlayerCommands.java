package net.minecraft.server.commands;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;

public class BanPlayerCommands {
   private static final SimpleCommandExceptionType ERROR_ALREADY_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.ban.failed"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_md1e83d8ad047add5) {
      arg0_md1e83d8ad047add5.register(
         Commands.literal("ban")
            .requires(arg0_mb07afc8b97d05cad -> arg0_mb07afc8b97d05cad.hasPermission(3))
            .then(
               Commands.argument("targets", GameProfileArgument.gameProfile())
                  .executes(
                     arg0_me1633d5699c29863 -> banPlayers(
                        arg0_me1633d5699c29863.getSource(), GameProfileArgument.getGameProfiles(arg0_me1633d5699c29863, "targets"), null
                     )
                  )
                  .then(
                     Commands.argument("reason", MessageArgument.message())
                        .executes(
                           arg0_m0a28f938ecbc152c -> banPlayers(
                              arg0_m0a28f938ecbc152c.getSource(),
                              GameProfileArgument.getGameProfiles(arg0_m0a28f938ecbc152c, "targets"),
                              MessageArgument.getMessage(arg0_m0a28f938ecbc152c, "reason")
                           )
                        )
                  )
            )
      );
   }

   private static int banPlayers(
      CommandSourceStack arg0_m084b739ae3da0bb8, Collection<GameProfile> arg1_m084b739ae3da0bb8, @Nullable Component arg2_m084b739ae3da0bb8
   ) throws CommandSyntaxException {
      UserBanList local3_1_m084b739ae3da0bb8 = arg0_m084b739ae3da0bb8.getServer().getPlayerList().getBans();
      int local4_2_m084b739ae3da0bb8 = 0;

      for (GameProfile local6_4_m084b739ae3da0bb8 : arg1_m084b739ae3da0bb8) {
         if (!local3_1_m084b739ae3da0bb8.isBanned(local6_4_m084b739ae3da0bb8)) {
            UserBanListEntry local7_8_m084b739ae3da0bb8 = new UserBanListEntry(
               local6_4_m084b739ae3da0bb8,
               null,
               arg0_m084b739ae3da0bb8.getTextName(),
               null,
               arg2_m084b739ae3da0bb8 == null ? null : arg2_m084b739ae3da0bb8.getString()
            );
            local3_1_m084b739ae3da0bb8.add(local7_8_m084b739ae3da0bb8);
            local4_2_m084b739ae3da0bb8++;
            arg0_m084b739ae3da0bb8.sendSuccess(
               () -> Component.translatable(
                  "commands.ban.success", Component.literal(local6_4_m084b739ae3da0bb8.getName()), local7_8_m084b739ae3da0bb8.getReason()
               ),
               true
            );
            ServerPlayer local8_9_m084b739ae3da0bb8 = arg0_m084b739ae3da0bb8.getServer().getPlayerList().getPlayer(local6_4_m084b739ae3da0bb8.getId());
            if (local8_9_m084b739ae3da0bb8 != null) {
               local8_9_m084b739ae3da0bb8.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"));
            }
         }
      }

      if (local4_2_m084b739ae3da0bb8 == 0) {
         throw ERROR_ALREADY_BANNED.create();
      } else {
         return local4_2_m084b739ae3da0bb8;
      }
   }
}
