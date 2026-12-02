package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.player.Player;

public class BossBarCommands {
   private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(
      arg0_m90878ba8e7c2114e -> Component.translatableEscape("commands.bossbar.create.failed", arg0_m90878ba8e7c2114e)
   );
   private static final DynamicCommandExceptionType ERROR_DOESNT_EXIST = new DynamicCommandExceptionType(
      arg0_m10aafdbf7a4d8675 -> Component.translatableEscape("commands.bossbar.unknown", arg0_m10aafdbf7a4d8675)
   );
   private static final SimpleCommandExceptionType ERROR_NO_PLAYER_CHANGE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.players.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_NO_NAME_CHANGE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.name.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_NO_COLOR_CHANGE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.color.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_NO_STYLE_CHANGE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.style.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_NO_VALUE_CHANGE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.value.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_NO_MAX_CHANGE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.max.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_ALREADY_HIDDEN = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.visibility.unchanged.hidden")
   );
   private static final SimpleCommandExceptionType ERROR_ALREADY_VISIBLE = new SimpleCommandExceptionType(
      Component.translatable("commands.bossbar.set.visibility.unchanged.visible")
   );
   public static final SuggestionProvider<CommandSourceStack> SUGGEST_BOSS_BAR = (arg0_me96cc6254cce59e6, arg1_me96cc6254cce59e6) -> SharedSuggestionProvider.suggestResource(
      arg0_me96cc6254cce59e6.getSource().getServer().getCustomBossEvents().getIds(), arg1_me96cc6254cce59e6
   );

   private static int setName(CommandSourceStack arg0_mbd55c05082b7c9a6, CustomBossEvent arg1_mbd55c05082b7c9a6, Component arg2_mbd55c05082b7c9a6) throws CommandSyntaxException {
      Component local3_1_mbd55c05082b7c9a6 = ComponentUtils.updateForEntity(arg0_mbd55c05082b7c9a6, arg2_mbd55c05082b7c9a6, null, 0);
      if (arg1_mbd55c05082b7c9a6.getName().equals(local3_1_mbd55c05082b7c9a6)) {
         throw ERROR_NO_NAME_CHANGE.create();
      }

      arg1_mbd55c05082b7c9a6.setName(local3_1_mbd55c05082b7c9a6);
      arg0_mbd55c05082b7c9a6.sendSuccess(() -> Component.translatable("commands.bossbar.set.name.success", arg1_mbd55c05082b7c9a6.getDisplayName()), true);
      return 0;
   }

   private static int setValue(CommandSourceStack arg0_m897e42c4d3ab4479, CustomBossEvent arg1_m897e42c4d3ab4479, int arg2_m897e42c4d3ab4479) throws CommandSyntaxException {
      if (arg1_m897e42c4d3ab4479.getValue() == arg2_m897e42c4d3ab4479) {
         throw ERROR_NO_VALUE_CHANGE.create();
      }

      arg1_m897e42c4d3ab4479.setValue(arg2_m897e42c4d3ab4479);
      arg0_m897e42c4d3ab4479.sendSuccess(
         () -> Component.translatable("commands.bossbar.set.value.success", arg1_m897e42c4d3ab4479.getDisplayName(), arg2_m897e42c4d3ab4479), true
      );
      return arg2_m897e42c4d3ab4479;
   }

   private static int setMax(CommandSourceStack arg0_mc76d91ef9b1b7044, CustomBossEvent arg1_mc76d91ef9b1b7044, int arg2_mc76d91ef9b1b7044) throws CommandSyntaxException {
      if (arg1_mc76d91ef9b1b7044.getMax() == arg2_mc76d91ef9b1b7044) {
         throw ERROR_NO_MAX_CHANGE.create();
      }

      arg1_mc76d91ef9b1b7044.setMax(arg2_mc76d91ef9b1b7044);
      arg0_mc76d91ef9b1b7044.sendSuccess(
         () -> Component.translatable("commands.bossbar.set.max.success", arg1_mc76d91ef9b1b7044.getDisplayName(), arg2_mc76d91ef9b1b7044), true
      );
      return arg2_mc76d91ef9b1b7044;
   }

   private static int setStyle(
      CommandSourceStack arg0_mba6c14948af06f07, CustomBossEvent arg1_mba6c14948af06f07, BossEvent.BossBarOverlay arg2_mba6c14948af06f07
   ) throws CommandSyntaxException {
      if (arg1_mba6c14948af06f07.getOverlay().equals(arg2_mba6c14948af06f07)) {
         throw ERROR_NO_STYLE_CHANGE.create();
      }

      arg1_mba6c14948af06f07.setOverlay(arg2_mba6c14948af06f07);
      arg0_mba6c14948af06f07.sendSuccess(() -> Component.translatable("commands.bossbar.set.style.success", arg1_mba6c14948af06f07.getDisplayName()), true);
      return 0;
   }

   private static int removeBar(CommandSourceStack arg0_m7927834769f59359, CustomBossEvent arg1_m7927834769f59359) {
      CustomBossEvents local2_1_m7927834769f59359 = arg0_m7927834769f59359.getServer().getCustomBossEvents();
      arg1_m7927834769f59359.removeAllPlayers();
      local2_1_m7927834769f59359.remove(arg1_m7927834769f59359);
      arg0_m7927834769f59359.sendSuccess(() -> Component.translatable("commands.bossbar.remove.success", arg1_m7927834769f59359.getDisplayName()), true);
      return local2_1_m7927834769f59359.getEvents().size();
   }

   private static int getMax(CommandSourceStack arg0_m82745c03a3fc3481, CustomBossEvent arg1_m82745c03a3fc3481) {
      arg0_m82745c03a3fc3481.sendSuccess(
         () -> Component.translatable("commands.bossbar.get.max", arg1_m82745c03a3fc3481.getDisplayName(), arg1_m82745c03a3fc3481.getMax()), true
      );
      return arg1_m82745c03a3fc3481.getMax();
   }

   private static int createBar(CommandSourceStack arg0_md0bf6b531d2b793c, ResourceLocation arg1_md0bf6b531d2b793c, Component arg2_md0bf6b531d2b793c) throws CommandSyntaxException {
      CustomBossEvents local3_1_md0bf6b531d2b793c = arg0_md0bf6b531d2b793c.getServer().getCustomBossEvents();
      if (local3_1_md0bf6b531d2b793c.get(arg1_md0bf6b531d2b793c) != null) {
         throw ERROR_ALREADY_EXISTS.create(arg1_md0bf6b531d2b793c.toString());
      }

      CustomBossEvent local4_3_md0bf6b531d2b793c = local3_1_md0bf6b531d2b793c.create(
         arg1_md0bf6b531d2b793c, ComponentUtils.updateForEntity(arg0_md0bf6b531d2b793c, arg2_md0bf6b531d2b793c, null, 0)
      );
      arg0_md0bf6b531d2b793c.sendSuccess(() -> Component.translatable("commands.bossbar.create.success", local4_3_md0bf6b531d2b793c.getDisplayName()), true);
      return local3_1_md0bf6b531d2b793c.getEvents().size();
   }

   private static int setPlayers(
      CommandSourceStack arg0_m524c7d97250d257b, CustomBossEvent arg1_m524c7d97250d257b, Collection<ServerPlayer> arg2_m524c7d97250d257b
   ) throws CommandSyntaxException {
      boolean local3_1_m524c7d97250d257b = arg1_m524c7d97250d257b.setPlayers(arg2_m524c7d97250d257b);
      if (!local3_1_m524c7d97250d257b) {
         throw ERROR_NO_PLAYER_CHANGE.create();
      }

      if (arg1_m524c7d97250d257b.getPlayers().isEmpty()) {
         arg0_m524c7d97250d257b.sendSuccess(
            () -> Component.translatable("commands.bossbar.set.players.success.none", arg1_m524c7d97250d257b.getDisplayName()), true
         );
      } else {
         arg0_m524c7d97250d257b.sendSuccess(
            () -> Component.translatable(
               "commands.bossbar.set.players.success.some",
               arg1_m524c7d97250d257b.getDisplayName(),
               arg2_m524c7d97250d257b.size(),
               ComponentUtils.formatList(arg2_m524c7d97250d257b, Player::getDisplayName)
            ),
            true
         );
      }

      return arg1_m524c7d97250d257b.getPlayers().size();
   }

   private static int setVisible(CommandSourceStack arg0_m91b733a825e70ed4, CustomBossEvent arg1_m91b733a825e70ed4, boolean arg2_m91b733a825e70ed4) throws CommandSyntaxException {
      if (arg1_m91b733a825e70ed4.isVisible() == arg2_m91b733a825e70ed4) {
         if (arg2_m91b733a825e70ed4) {
            throw ERROR_ALREADY_VISIBLE.create();
         } else {
            throw ERROR_ALREADY_HIDDEN.create();
         }
      } else {
         arg1_m91b733a825e70ed4.setVisible(arg2_m91b733a825e70ed4);
         if (arg2_m91b733a825e70ed4) {
            arg0_m91b733a825e70ed4.sendSuccess(
               () -> Component.translatable("commands.bossbar.set.visible.success.visible", arg1_m91b733a825e70ed4.getDisplayName()), true
            );
         } else {
            arg0_m91b733a825e70ed4.sendSuccess(
               () -> Component.translatable("commands.bossbar.set.visible.success.hidden", arg1_m91b733a825e70ed4.getDisplayName()), true
            );
         }

         return 0;
      }
   }

   private static int listBars(CommandSourceStack arg0_m6e409ab9102d9520) {
      Collection<CustomBossEvent> local1_1_m6e409ab9102d9520 = arg0_m6e409ab9102d9520.getServer().getCustomBossEvents().getEvents();
      if (local1_1_m6e409ab9102d9520.isEmpty()) {
         arg0_m6e409ab9102d9520.sendSuccess(() -> Component.translatable("commands.bossbar.list.bars.none"), false);
      } else {
         arg0_m6e409ab9102d9520.sendSuccess(
            () -> Component.translatable(
               "commands.bossbar.list.bars.some",
               local1_1_m6e409ab9102d9520.size(),
               ComponentUtils.formatList(local1_1_m6e409ab9102d9520, CustomBossEvent::getDisplayName)
            ),
            false
         );
      }

      return local1_1_m6e409ab9102d9520.size();
   }

   private static int getValue(CommandSourceStack arg0_m8e3bc21d625d5984, CustomBossEvent arg1_m8e3bc21d625d5984) {
      arg0_m8e3bc21d625d5984.sendSuccess(
         () -> Component.translatable("commands.bossbar.get.value", arg1_m8e3bc21d625d5984.getDisplayName(), arg1_m8e3bc21d625d5984.getValue()), true
      );
      return arg1_m8e3bc21d625d5984.getValue();
   }

   public static CustomBossEvent getBossBar(CommandContext<CommandSourceStack> arg0_mec8e18dc3837dc5c) throws CommandSyntaxException {
      ResourceLocation local1_1_mec8e18dc3837dc5c = ResourceLocationArgument.getId(arg0_mec8e18dc3837dc5c, "id");
      CustomBossEvent local2_2_mec8e18dc3837dc5c = arg0_mec8e18dc3837dc5c.getSource().getServer().getCustomBossEvents().get(local1_1_mec8e18dc3837dc5c);
      if (local2_2_mec8e18dc3837dc5c == null) {
         throw ERROR_DOESNT_EXIST.create(local1_1_mec8e18dc3837dc5c.toString());
      } else {
         return local2_2_mec8e18dc3837dc5c;
      }
   }

   private static int getVisible(CommandSourceStack arg0_m9528e4294662ca78, CustomBossEvent arg1_m9528e4294662ca78) {
      if (arg1_m9528e4294662ca78.isVisible()) {
         arg0_m9528e4294662ca78.sendSuccess(() -> Component.translatable("commands.bossbar.get.visible.visible", arg1_m9528e4294662ca78.getDisplayName()), true);
         return 1;
      } else {
         arg0_m9528e4294662ca78.sendSuccess(() -> Component.translatable("commands.bossbar.get.visible.hidden", arg1_m9528e4294662ca78.getDisplayName()), true);
         return 0;
      }
   }

   private static int getPlayers(CommandSourceStack arg0_m74050c4f1ae1f684, CustomBossEvent arg1_m74050c4f1ae1f684) {
      if (arg1_m74050c4f1ae1f684.getPlayers().isEmpty()) {
         arg0_m74050c4f1ae1f684.sendSuccess(() -> Component.translatable("commands.bossbar.get.players.none", arg1_m74050c4f1ae1f684.getDisplayName()), true);
      } else {
         arg0_m74050c4f1ae1f684.sendSuccess(
            () -> Component.translatable(
               "commands.bossbar.get.players.some",
               arg1_m74050c4f1ae1f684.getDisplayName(),
               arg1_m74050c4f1ae1f684.getPlayers().size(),
               ComponentUtils.formatList(arg1_m74050c4f1ae1f684.getPlayers(), Player::getDisplayName)
            ),
            true
         );
      }

      return arg1_m74050c4f1ae1f684.getPlayers().size();
   }

   private static int setColor(CommandSourceStack arg0_ma6da0495c0c72e23, CustomBossEvent arg1_ma6da0495c0c72e23, BossEvent.BossBarColor arg2_ma6da0495c0c72e23) throws CommandSyntaxException {
      if (arg1_ma6da0495c0c72e23.getColor().equals(arg2_ma6da0495c0c72e23)) {
         throw ERROR_NO_COLOR_CHANGE.create();
      }

      arg1_ma6da0495c0c72e23.setColor(arg2_ma6da0495c0c72e23);
      arg0_ma6da0495c0c72e23.sendSuccess(() -> Component.translatable("commands.bossbar.set.color.success", arg1_ma6da0495c0c72e23.getDisplayName()), true);
      return 0;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_ma711b7a61637c482, CommandBuildContext arg1_ma711b7a61637c482) {
      arg0_ma711b7a61637c482.register(
         Commands.literal("bossbar")
            .requires(arg0_m9ae3fe148fdffe75 -> arg0_m9ae3fe148fdffe75.hasPermission(2))
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("id", ResourceLocationArgument.id())
                        .then(
                           Commands.argument("name", ComponentArgument.textComponent(arg1_ma711b7a61637c482))
                              .executes(
                                 arg0_m22d99620d028aaf5 -> createBar(
                                    arg0_m22d99620d028aaf5.getSource(),
                                    ResourceLocationArgument.getId(arg0_m22d99620d028aaf5, "id"),
                                    ComponentArgument.getComponent(arg0_m22d99620d028aaf5, "name")
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("remove")
                  .then(
                     Commands.argument("id", ResourceLocationArgument.id())
                        .suggests(SUGGEST_BOSS_BAR)
                        .executes(arg0_m8facceb08c8ff451 -> removeBar(arg0_m8facceb08c8ff451.getSource(), getBossBar(arg0_m8facceb08c8ff451)))
                  )
            )
            .then(Commands.literal("list").executes(arg0_m74e575df77e840d1 -> listBars(arg0_m74e575df77e840d1.getSource())))
            .then(
               Commands.literal("set")
                  .then(
                     Commands.argument("id", ResourceLocationArgument.id())
                        .suggests(SUGGEST_BOSS_BAR)
                        .then(
                           Commands.literal("name")
                              .then(
                                 Commands.argument("name", ComponentArgument.textComponent(arg1_ma711b7a61637c482))
                                    .executes(
                                       arg0_m617158642e3273ba -> setName(
                                          arg0_m617158642e3273ba.getSource(),
                                          getBossBar(arg0_m617158642e3273ba),
                                          ComponentArgument.getComponent(arg0_m617158642e3273ba, "name")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("color")
                              .then(
                                 Commands.literal("pink")
                                    .executes(
                                       arg0_m929e71320f2587c3 -> setColor(
                                          arg0_m929e71320f2587c3.getSource(), getBossBar(arg0_m929e71320f2587c3), BossEvent.BossBarColor.PINK
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("blue")
                                    .executes(
                                       arg0_m2ceb5967c931dfc5 -> setColor(
                                          arg0_m2ceb5967c931dfc5.getSource(), getBossBar(arg0_m2ceb5967c931dfc5), BossEvent.BossBarColor.BLUE
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("red")
                                    .executes(
                                       arg0_mbdcd35c92a27cc6b -> setColor(
                                          arg0_mbdcd35c92a27cc6b.getSource(), getBossBar(arg0_mbdcd35c92a27cc6b), BossEvent.BossBarColor.RED
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("green")
                                    .executes(
                                       arg0_mc65987ae35eaf412 -> setColor(
                                          arg0_mc65987ae35eaf412.getSource(), getBossBar(arg0_mc65987ae35eaf412), BossEvent.BossBarColor.GREEN
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("yellow")
                                    .executes(
                                       arg0_m246e2cc02b7e05d7 -> setColor(
                                          arg0_m246e2cc02b7e05d7.getSource(), getBossBar(arg0_m246e2cc02b7e05d7), BossEvent.BossBarColor.YELLOW
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("purple")
                                    .executes(
                                       arg0_m4bd85ff64763c033 -> setColor(
                                          arg0_m4bd85ff64763c033.getSource(), getBossBar(arg0_m4bd85ff64763c033), BossEvent.BossBarColor.PURPLE
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("white")
                                    .executes(
                                       arg0_m96aecb269ea90ff1 -> setColor(
                                          arg0_m96aecb269ea90ff1.getSource(), getBossBar(arg0_m96aecb269ea90ff1), BossEvent.BossBarColor.WHITE
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("style")
                              .then(
                                 Commands.literal("progress")
                                    .executes(
                                       arg0_m00dfc6d8bf92e308 -> setStyle(
                                          arg0_m00dfc6d8bf92e308.getSource(), getBossBar(arg0_m00dfc6d8bf92e308), BossEvent.BossBarOverlay.PROGRESS
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("notched_6")
                                    .executes(
                                       arg0_m4f8151d940899bce -> setStyle(
                                          arg0_m4f8151d940899bce.getSource(), getBossBar(arg0_m4f8151d940899bce), BossEvent.BossBarOverlay.NOTCHED_6
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("notched_10")
                                    .executes(
                                       arg0_m2a0d1a995943a39d -> setStyle(
                                          arg0_m2a0d1a995943a39d.getSource(), getBossBar(arg0_m2a0d1a995943a39d), BossEvent.BossBarOverlay.NOTCHED_10
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("notched_12")
                                    .executes(
                                       arg0_m32f99eaecee59ad5 -> setStyle(
                                          arg0_m32f99eaecee59ad5.getSource(), getBossBar(arg0_m32f99eaecee59ad5), BossEvent.BossBarOverlay.NOTCHED_12
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("notched_20")
                                    .executes(
                                       arg0_m0caf8c9f2f2d6a84 -> setStyle(
                                          arg0_m0caf8c9f2f2d6a84.getSource(), getBossBar(arg0_m0caf8c9f2f2d6a84), BossEvent.BossBarOverlay.NOTCHED_20
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("value")
                              .then(
                                 Commands.argument("value", IntegerArgumentType.integer(0))
                                    .executes(
                                       arg0_m06fec37050b1ed6a -> setValue(
                                          arg0_m06fec37050b1ed6a.getSource(),
                                          getBossBar(arg0_m06fec37050b1ed6a),
                                          IntegerArgumentType.getInteger(arg0_m06fec37050b1ed6a, "value")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("max")
                              .then(
                                 Commands.argument("max", IntegerArgumentType.integer(1))
                                    .executes(
                                       arg0_m4d88c5a44a5aa8e8 -> setMax(
                                          arg0_m4d88c5a44a5aa8e8.getSource(),
                                          getBossBar(arg0_m4d88c5a44a5aa8e8),
                                          IntegerArgumentType.getInteger(arg0_m4d88c5a44a5aa8e8, "max")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("visible")
                              .then(
                                 Commands.argument("visible", BoolArgumentType.bool())
                                    .executes(
                                       arg0_mf97ac9b2a5bbdaf7 -> setVisible(
                                          arg0_mf97ac9b2a5bbdaf7.getSource(),
                                          getBossBar(arg0_mf97ac9b2a5bbdaf7),
                                          BoolArgumentType.getBool(arg0_mf97ac9b2a5bbdaf7, "visible")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("players")
                              .executes(
                                 arg0_m25e309ef81066fc9 -> setPlayers(
                                    arg0_m25e309ef81066fc9.getSource(), getBossBar(arg0_m25e309ef81066fc9), Collections.emptyList()
                                 )
                              )
                              .then(
                                 Commands.argument("targets", EntityArgument.players())
                                    .executes(
                                       arg0_mb8f085ecd10bb6bd -> setPlayers(
                                          arg0_mb8f085ecd10bb6bd.getSource(),
                                          getBossBar(arg0_mb8f085ecd10bb6bd),
                                          EntityArgument.getOptionalPlayers(arg0_mb8f085ecd10bb6bd, "targets")
                                       )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("get")
                  .then(
                     Commands.argument("id", ResourceLocationArgument.id())
                        .suggests(SUGGEST_BOSS_BAR)
                        .then(
                           Commands.literal("value")
                              .executes(arg0_m534fe8f283f54d45 -> getValue(arg0_m534fe8f283f54d45.getSource(), getBossBar(arg0_m534fe8f283f54d45)))
                        )
                        .then(
                           Commands.literal("max")
                              .executes(arg0_m09d4b29f41e874ba -> getMax(arg0_m09d4b29f41e874ba.getSource(), getBossBar(arg0_m09d4b29f41e874ba)))
                        )
                        .then(
                           Commands.literal("visible")
                              .executes(arg0_m7939e56e40c216af -> getVisible(arg0_m7939e56e40c216af.getSource(), getBossBar(arg0_m7939e56e40c216af)))
                        )
                        .then(
                           Commands.literal("players")
                              .executes(arg0_m1b7542b3165a5d91 -> getPlayers(arg0_m1b7542b3165a5d91.getSource(), getBossBar(arg0_m1b7542b3165a5d91)))
                        )
                  )
            )
      );
   }
}
