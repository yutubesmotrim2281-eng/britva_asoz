package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

public class DataPackCommand {
   private static final DynamicCommandExceptionType ERROR_UNKNOWN_PACK = new DynamicCommandExceptionType(
      arg0_m60689e32c8bb0141 -> Component.translatableEscape("commands.datapack.unknown", arg0_m60689e32c8bb0141)
   );
   private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_ENABLED = new DynamicCommandExceptionType(
      arg0_md4b743ba31be3eff -> Component.translatableEscape("commands.datapack.enable.failed", arg0_md4b743ba31be3eff)
   );
   private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_DISABLED = new DynamicCommandExceptionType(
      arg0_me64ffa383f8579f0 -> Component.translatableEscape("commands.datapack.disable.failed", arg0_me64ffa383f8579f0)
   );
   private static final DynamicCommandExceptionType ERROR_CANNOT_DISABLE_FEATURE = new DynamicCommandExceptionType(
      arg0_me2e6935b6fa1eeaa -> Component.translatableEscape("commands.datapack.disable.failed.feature", arg0_me2e6935b6fa1eeaa)
   );
   private static final Dynamic2CommandExceptionType ERROR_PACK_FEATURES_NOT_ENABLED = new Dynamic2CommandExceptionType(
      (arg0_mb3e4d2a8cec11bc9, arg1_mb3e4d2a8cec11bc9) -> Component.translatableEscape(
         "commands.datapack.enable.failed.no_flags", arg0_mb3e4d2a8cec11bc9, arg1_mb3e4d2a8cec11bc9
      )
   );
   private static final SuggestionProvider<CommandSourceStack> SELECTED_PACKS = (arg0_mf2cdd8151b1b29c2, arg1_mf2cdd8151b1b29c2) -> SharedSuggestionProvider.suggest(
      arg0_mf2cdd8151b1b29c2.getSource().getServer().getPackRepository().getSelectedIds().stream().map(StringArgumentType::escapeIfRequired),
      arg1_mf2cdd8151b1b29c2
   );
   private static final SuggestionProvider<CommandSourceStack> UNSELECTED_PACKS = (arg0_m6028ed245216cc59, arg1_m6028ed245216cc59) -> {
      PackRepository local2_1_m6028ed245216cc59 = arg0_m6028ed245216cc59.getSource().getServer().getPackRepository();
      Collection<String> local3_2_m6028ed245216cc59 = local2_1_m6028ed245216cc59.getSelectedIds();
      FeatureFlagSet local4_3_m6028ed245216cc59 = arg0_m6028ed245216cc59.getSource().enabledFeatures();
      return SharedSuggestionProvider.suggest(
         local2_1_m6028ed245216cc59.getAvailablePacks()
            .stream()
            .filter(arg1_m1ff5ff12191b2188 -> arg1_m1ff5ff12191b2188.getRequestedFeatures().isSubsetOf(local4_3_m6028ed245216cc59))
            .map(Pack::getId)
            .filter(arg1_m2a0ba509c38536d1 -> !local3_2_m6028ed245216cc59.contains(arg1_m2a0ba509c38536d1))
            .map(StringArgumentType::escapeIfRequired),
         arg1_m6028ed245216cc59
      );
   };

   private static int enablePack(CommandSourceStack arg0_mc58a8f29e37bc16e, Pack arg1_mc58a8f29e37bc16e, DataPackCommand.Inserter arg2_mc58a8f29e37bc16e) throws CommandSyntaxException {
      PackRepository local3_1_mc58a8f29e37bc16e = arg0_mc58a8f29e37bc16e.getServer().getPackRepository();
      List<Pack> local4_2_mc58a8f29e37bc16e = Lists.newArrayList(local3_1_mc58a8f29e37bc16e.getSelectedPacks());
      arg2_mc58a8f29e37bc16e.apply(local4_2_mc58a8f29e37bc16e, arg1_mc58a8f29e37bc16e);
      arg0_mc58a8f29e37bc16e.sendSuccess(() -> Component.translatable("commands.datapack.modify.enable", arg1_mc58a8f29e37bc16e.getChatLink(true)), true);
      ReloadCommand.reloadPacks(local4_2_mc58a8f29e37bc16e.stream().map(Pack::getId).collect(Collectors.toList()), arg0_mc58a8f29e37bc16e);
      return local4_2_mc58a8f29e37bc16e.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m3a3c1d197a00635e) {
      arg0_m3a3c1d197a00635e.register(
         Commands.literal("datapack")
            .requires(arg0_m6ac78524010d211e -> arg0_m6ac78524010d211e.hasPermission(2))
            .then(
               Commands.literal("enable")
                  .then(
                     Commands.argument("name", StringArgumentType.string())
                        .suggests(UNSELECTED_PACKS)
                        .executes(
                           arg0_me69a06ce07d75026 -> enablePack(
                              arg0_me69a06ce07d75026.getSource(),
                              getPack(arg0_me69a06ce07d75026, "name", true),
                              (arg0_m050e08b00888f893, arg1_m050e08b00888f893) -> arg1_m050e08b00888f893.getDefaultPosition()
                                 .insert(arg0_m050e08b00888f893, arg1_m050e08b00888f893, Pack::selectionConfig, false)
                           )
                        )
                        .then(
                           Commands.literal("after")
                              .then(
                                 Commands.argument("existing", StringArgumentType.string())
                                    .suggests(SELECTED_PACKS)
                                    .executes(
                                       arg0_mbd91ae1571cca322 -> enablePack(
                                          arg0_mbd91ae1571cca322.getSource(),
                                          getPack(arg0_mbd91ae1571cca322, "name", true),
                                          (arg1_m6df3b8eac908dfb2, arg2_m6df3b8eac908dfb2) -> arg1_m6df3b8eac908dfb2.add(
                                             arg1_m6df3b8eac908dfb2.indexOf(getPack(arg0_mbd91ae1571cca322, "existing", false)) + 1, arg2_m6df3b8eac908dfb2
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("before")
                              .then(
                                 Commands.argument("existing", StringArgumentType.string())
                                    .suggests(SELECTED_PACKS)
                                    .executes(
                                       arg0_m346ab9df4ad89d2d -> enablePack(
                                          arg0_m346ab9df4ad89d2d.getSource(),
                                          getPack(arg0_m346ab9df4ad89d2d, "name", true),
                                          (arg1_mf33ec5f1eb589575, arg2_mf33ec5f1eb589575) -> arg1_mf33ec5f1eb589575.add(
                                             arg1_mf33ec5f1eb589575.indexOf(getPack(arg0_m346ab9df4ad89d2d, "existing", false)), arg2_mf33ec5f1eb589575
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("last")
                              .executes(
                                 arg0_md04e1884629999c8 -> enablePack(
                                    arg0_md04e1884629999c8.getSource(), getPack(arg0_md04e1884629999c8, "name", true), List::add
                                 )
                              )
                        )
                        .then(
                           Commands.literal("first")
                              .executes(
                                 arg0_m5600b33fddd61ce9 -> enablePack(
                                    arg0_m5600b33fddd61ce9.getSource(),
                                    getPack(arg0_m5600b33fddd61ce9, "name", true),
                                    (arg0_m22f547ed493b340c, arg1_m22f547ed493b340c) -> arg0_m22f547ed493b340c.add(0, arg1_m22f547ed493b340c)
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("disable")
                  .then(
                     Commands.argument("name", StringArgumentType.string())
                        .suggests(SELECTED_PACKS)
                        .executes(arg0_m8695b013feed423e -> disablePack(arg0_m8695b013feed423e.getSource(), getPack(arg0_m8695b013feed423e, "name", false)))
                  )
            )
            .then(
               Commands.literal("list")
                  .executes(arg0_mb1928f7f3dc4763b -> listPacks(arg0_mb1928f7f3dc4763b.getSource()))
                  .then(Commands.literal("available").executes(arg0_m2c36329adcc8ccab -> listAvailablePacks(arg0_m2c36329adcc8ccab.getSource())))
                  .then(Commands.literal("enabled").executes(arg0_m6402d87033801b78 -> listEnabledPacks(arg0_m6402d87033801b78.getSource())))
            )
      );
   }

   private static int listAvailablePacks(CommandSourceStack arg0_m6c9985034498c765) {
      PackRepository local1_1_m6c9985034498c765 = arg0_m6c9985034498c765.getServer().getPackRepository();
      local1_1_m6c9985034498c765.reload();
      Collection<Pack> local2_2_m6c9985034498c765 = local1_1_m6c9985034498c765.getSelectedPacks();
      Collection<Pack> local3_3_m6c9985034498c765 = local1_1_m6c9985034498c765.getAvailablePacks();
      FeatureFlagSet local4_4_m6c9985034498c765 = arg0_m6c9985034498c765.enabledFeatures();
      List<Pack> local5_5_m6c9985034498c765 = local3_3_m6c9985034498c765.stream()
         .filter(
            arg2_mbe1675c2e1566542 -> !local2_2_m6c9985034498c765.contains(arg2_mbe1675c2e1566542)
               && arg2_mbe1675c2e1566542.getRequestedFeatures().isSubsetOf(local4_4_m6c9985034498c765)
         )
         .toList();
      if (local5_5_m6c9985034498c765.isEmpty()) {
         arg0_m6c9985034498c765.sendSuccess(() -> Component.translatable("commands.datapack.list.available.none"), false);
      } else {
         arg0_m6c9985034498c765.sendSuccess(
            () -> Component.translatable(
               "commands.datapack.list.available.success",
               local5_5_m6c9985034498c765.size(),
               ComponentUtils.formatList(local5_5_m6c9985034498c765, arg0_m90634a3c0c0c27d6 -> arg0_m90634a3c0c0c27d6.getChatLink(false))
            ),
            false
         );
      }

      return local5_5_m6c9985034498c765.size();
   }

   private static int listPacks(CommandSourceStack arg0_m28211c1ae5644a56) {
      return listEnabledPacks(arg0_m28211c1ae5644a56) + listAvailablePacks(arg0_m28211c1ae5644a56);
   }

   private static int listEnabledPacks(CommandSourceStack arg0_m7c9812e31d2a2146) {
      PackRepository local1_1_m7c9812e31d2a2146 = arg0_m7c9812e31d2a2146.getServer().getPackRepository();
      local1_1_m7c9812e31d2a2146.reload();
      Collection<? extends Pack> local2_2_m7c9812e31d2a2146 = local1_1_m7c9812e31d2a2146.getSelectedPacks();
      if (local2_2_m7c9812e31d2a2146.isEmpty()) {
         arg0_m7c9812e31d2a2146.sendSuccess(() -> Component.translatable("commands.datapack.list.enabled.none"), false);
      } else {
         arg0_m7c9812e31d2a2146.sendSuccess(
            () -> Component.translatable(
               "commands.datapack.list.enabled.success",
               local2_2_m7c9812e31d2a2146.size(),
               ComponentUtils.formatList(local2_2_m7c9812e31d2a2146, arg0_mb68a5380c188111f -> arg0_mb68a5380c188111f.getChatLink(true))
            ),
            false
         );
      }

      return local2_2_m7c9812e31d2a2146.size();
   }

   private static int disablePack(CommandSourceStack arg0_mc183264e55e71c35, Pack arg1_mc183264e55e71c35) {
      PackRepository local2_1_mc183264e55e71c35 = arg0_mc183264e55e71c35.getServer().getPackRepository();
      List<Pack> local3_2_mc183264e55e71c35 = Lists.newArrayList(local2_1_mc183264e55e71c35.getSelectedPacks());
      local3_2_mc183264e55e71c35.remove(arg1_mc183264e55e71c35);
      arg0_mc183264e55e71c35.sendSuccess(() -> Component.translatable("commands.datapack.modify.disable", arg1_mc183264e55e71c35.getChatLink(true)), true);
      ReloadCommand.reloadPacks(local3_2_mc183264e55e71c35.stream().map(Pack::getId).collect(Collectors.toList()), arg0_mc183264e55e71c35);
      return local3_2_mc183264e55e71c35.size();
   }

   private static Pack getPack(CommandContext<CommandSourceStack> arg0_m570cb81fb0860f71, String arg1_m570cb81fb0860f71, boolean arg2_m570cb81fb0860f71) throws CommandSyntaxException {
      String local3_1_m570cb81fb0860f71 = StringArgumentType.getString(arg0_m570cb81fb0860f71, arg1_m570cb81fb0860f71);
      PackRepository local4_2_m570cb81fb0860f71 = arg0_m570cb81fb0860f71.getSource().getServer().getPackRepository();
      Pack local5_3_m570cb81fb0860f71 = local4_2_m570cb81fb0860f71.getPack(local3_1_m570cb81fb0860f71);
      if (local5_3_m570cb81fb0860f71 == null) {
         throw ERROR_UNKNOWN_PACK.create(local3_1_m570cb81fb0860f71);
      } else {
         boolean local6_5_m570cb81fb0860f71 = local4_2_m570cb81fb0860f71.getSelectedPacks().contains(local5_3_m570cb81fb0860f71);
         if (arg2_m570cb81fb0860f71 && local6_5_m570cb81fb0860f71) {
            throw ERROR_PACK_ALREADY_ENABLED.create(local3_1_m570cb81fb0860f71);
         } else if (!arg2_m570cb81fb0860f71 && !local6_5_m570cb81fb0860f71) {
            throw ERROR_PACK_ALREADY_DISABLED.create(local3_1_m570cb81fb0860f71);
         } else {
            FeatureFlagSet local7_8_m570cb81fb0860f71 = arg0_m570cb81fb0860f71.getSource().enabledFeatures();
            FeatureFlagSet local8_9_m570cb81fb0860f71 = local5_3_m570cb81fb0860f71.getRequestedFeatures();
            if (!arg2_m570cb81fb0860f71 && !local8_9_m570cb81fb0860f71.isEmpty() && local5_3_m570cb81fb0860f71.getPackSource() == PackSource.FEATURE) {
               throw ERROR_CANNOT_DISABLE_FEATURE.create(local3_1_m570cb81fb0860f71);
            } else if (!local8_9_m570cb81fb0860f71.isSubsetOf(local7_8_m570cb81fb0860f71)) {
               throw ERROR_PACK_FEATURES_NOT_ENABLED.create(
                  local3_1_m570cb81fb0860f71, FeatureFlags.printMissingFlags(local7_8_m570cb81fb0860f71, local8_9_m570cb81fb0860f71)
               );
            } else {
               return local5_3_m570cb81fb0860f71;
            }
         }
      }
   }

   interface Inserter {
      void apply(List<Pack> var1, Pack var2) throws CommandSyntaxException;
   }
}
