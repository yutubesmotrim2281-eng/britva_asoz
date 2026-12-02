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
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;

public class WhitelistCommand {
   private static final SimpleCommandExceptionType ERROR_ALREADY_ENABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.whitelist.alreadyOn")
   );
   private static final SimpleCommandExceptionType ERROR_ALREADY_DISABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.whitelist.alreadyOff")
   );
   private static final SimpleCommandExceptionType ERROR_ALREADY_WHITELISTED = new SimpleCommandExceptionType(
      Component.translatable("commands.whitelist.add.failed")
   );
   private static final SimpleCommandExceptionType ERROR_NOT_WHITELISTED = new SimpleCommandExceptionType(
      Component.translatable("commands.whitelist.remove.failed")
   );

   private static int removePlayers(CommandSourceStack arg0_m682dc6ea93af1645, Collection<GameProfile> arg1_m682dc6ea93af1645) throws CommandSyntaxException {
      UserWhiteList local2_1_m682dc6ea93af1645 = arg0_m682dc6ea93af1645.getServer().getPlayerList().getWhiteList();
      int local3_2_m682dc6ea93af1645 = 0;

      for (GameProfile local5_4_m682dc6ea93af1645 : arg1_m682dc6ea93af1645) {
         if (local2_1_m682dc6ea93af1645.isWhiteListed(local5_4_m682dc6ea93af1645)) {
            UserWhiteListEntry local6_5_m682dc6ea93af1645 = new UserWhiteListEntry(local5_4_m682dc6ea93af1645);
            local2_1_m682dc6ea93af1645.remove(local6_5_m682dc6ea93af1645);
            arg0_m682dc6ea93af1645.sendSuccess(
               () -> Component.translatable("commands.whitelist.remove.success", Component.literal(local5_4_m682dc6ea93af1645.getName())), true
            );
            local3_2_m682dc6ea93af1645++;
         }
      }

      if (local3_2_m682dc6ea93af1645 == 0) {
         throw ERROR_NOT_WHITELISTED.create();
      }

      arg0_m682dc6ea93af1645.getServer().kickUnlistedPlayers(arg0_m682dc6ea93af1645);
      return local3_2_m682dc6ea93af1645;
   }

   private static int reload(CommandSourceStack arg0_m4bc71038dfe38af9) {
      arg0_m4bc71038dfe38af9.getServer().getPlayerList().reloadWhiteList();
      arg0_m4bc71038dfe38af9.sendSuccess(() -> Component.translatable("commands.whitelist.reloaded"), true);
      arg0_m4bc71038dfe38af9.getServer().kickUnlistedPlayers(arg0_m4bc71038dfe38af9);
      return 1;
   }

   private static int addPlayers(CommandSourceStack arg0_m35953bb05f3396d7, Collection<GameProfile> arg1_m35953bb05f3396d7) throws CommandSyntaxException {
      UserWhiteList local2_1_m35953bb05f3396d7 = arg0_m35953bb05f3396d7.getServer().getPlayerList().getWhiteList();
      int local3_2_m35953bb05f3396d7 = 0;

      for (GameProfile local5_4_m35953bb05f3396d7 : arg1_m35953bb05f3396d7) {
         if (!local2_1_m35953bb05f3396d7.isWhiteListed(local5_4_m35953bb05f3396d7)) {
            UserWhiteListEntry local6_5_m35953bb05f3396d7 = new UserWhiteListEntry(local5_4_m35953bb05f3396d7);
            local2_1_m35953bb05f3396d7.add(local6_5_m35953bb05f3396d7);
            arg0_m35953bb05f3396d7.sendSuccess(
               () -> Component.translatable("commands.whitelist.add.success", Component.literal(local5_4_m35953bb05f3396d7.getName())), true
            );
            local3_2_m35953bb05f3396d7++;
         }
      }

      if (local3_2_m35953bb05f3396d7 == 0) {
         throw ERROR_ALREADY_WHITELISTED.create();
      } else {
         return local3_2_m35953bb05f3396d7;
      }
   }

   private static int enableWhitelist(CommandSourceStack arg0_ma3409343fa6bc72f) throws CommandSyntaxException {
      PlayerList local1_1_ma3409343fa6bc72f = arg0_ma3409343fa6bc72f.getServer().getPlayerList();
      if (local1_1_ma3409343fa6bc72f.isUsingWhitelist()) {
         throw ERROR_ALREADY_ENABLED.create();
      }

      local1_1_ma3409343fa6bc72f.setUsingWhiteList(true);
      arg0_ma3409343fa6bc72f.sendSuccess(() -> Component.translatable("commands.whitelist.enabled"), true);
      arg0_ma3409343fa6bc72f.getServer().kickUnlistedPlayers(arg0_ma3409343fa6bc72f);
      return 1;
   }

   private static int showList(CommandSourceStack arg0_m78a2da2f9b4947d1) {
      String[] local1_1_m78a2da2f9b4947d1 = arg0_m78a2da2f9b4947d1.getServer().getPlayerList().getWhiteListNames();
      if (local1_1_m78a2da2f9b4947d1.length == 0) {
         arg0_m78a2da2f9b4947d1.sendSuccess(() -> Component.translatable("commands.whitelist.none"), false);
      } else {
         arg0_m78a2da2f9b4947d1.sendSuccess(
            () -> Component.translatable("commands.whitelist.list", local1_1_m78a2da2f9b4947d1.length, String.join(", ", local1_1_m78a2da2f9b4947d1)), false
         );
      }

      return local1_1_m78a2da2f9b4947d1.length;
   }

   private static int disableWhitelist(CommandSourceStack arg0_m4cecf0ebd2a7cb4c) throws CommandSyntaxException {
      PlayerList local1_1_m4cecf0ebd2a7cb4c = arg0_m4cecf0ebd2a7cb4c.getServer().getPlayerList();
      if (!local1_1_m4cecf0ebd2a7cb4c.isUsingWhitelist()) {
         throw ERROR_ALREADY_DISABLED.create();
      }

      local1_1_m4cecf0ebd2a7cb4c.setUsingWhiteList(false);
      arg0_m4cecf0ebd2a7cb4c.sendSuccess(() -> Component.translatable("commands.whitelist.disabled"), true);
      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_me4f89f9bad93eb18) {
      arg0_me4f89f9bad93eb18.register(
         Commands.literal("whitelist")
            .requires(arg0_m4390162e1ed47a56 -> arg0_m4390162e1ed47a56.hasPermission(3))
            .then(Commands.literal("on").executes(arg0_m25969417fdd4b1e3 -> enableWhitelist(arg0_m25969417fdd4b1e3.getSource())))
            .then(Commands.literal("off").executes(arg0_m26475de9a8d75dea -> disableWhitelist(arg0_m26475de9a8d75dea.getSource())))
            .then(Commands.literal("list").executes(arg0_m3eda3ff0fdb9acc7 -> showList(arg0_m3eda3ff0fdb9acc7.getSource())))
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("targets", GameProfileArgument.gameProfile())
                        .suggests(
                           (arg0_mf2663db33dbd7af2, arg1_mf2663db33dbd7af2) -> {
                              PlayerList local2_1_mf2663db33dbd7af2 = arg0_mf2663db33dbd7af2.getSource().getServer().getPlayerList();
                              return SharedSuggestionProvider.suggest(
                                 local2_1_mf2663db33dbd7af2.getPlayers()
                                    .stream()
                                    .filter(
                                       arg1_m98e37c50991a25f5 -> !local2_1_mf2663db33dbd7af2.getWhiteList()
                                          .isWhiteListed(arg1_m98e37c50991a25f5.getGameProfile())
                                    )
                                    .map(arg0_mfe9df92c78b47076 -> arg0_mfe9df92c78b47076.getGameProfile().getName()),
                                 arg1_mf2663db33dbd7af2
                              );
                           }
                        )
                        .executes(
                           arg0_mb983797eada457b7 -> addPlayers(
                              arg0_mb983797eada457b7.getSource(), GameProfileArgument.getGameProfiles(arg0_mb983797eada457b7, "targets")
                           )
                        )
                  )
            )
            .then(
               Commands.literal("remove")
                  .then(
                     Commands.argument("targets", GameProfileArgument.gameProfile())
                        .suggests(
                           (arg0_medf6014d207a43d1, arg1_medf6014d207a43d1) -> SharedSuggestionProvider.suggest(
                              arg0_medf6014d207a43d1.getSource().getServer().getPlayerList().getWhiteListNames(), arg1_medf6014d207a43d1
                           )
                        )
                        .executes(
                           arg0_m798776d07a4bf200 -> removePlayers(
                              arg0_m798776d07a4bf200.getSource(), GameProfileArgument.getGameProfiles(arg0_m798776d07a4bf200, "targets")
                           )
                        )
                  )
            )
            .then(Commands.literal("reload").executes(arg0_mdba66abd51a4bc6a -> reload(arg0_mdba66abd51a4bc6a.getSource())))
      );
   }
}
