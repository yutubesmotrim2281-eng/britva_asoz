package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ColorArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.TeamArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public class TeamCommand {
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_EXISTS = new SimpleCommandExceptionType(
      Component.translatable("commands.team.add.duplicate")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_EMPTY = new SimpleCommandExceptionType(
      Component.translatable("commands.team.empty.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_NAME = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.name.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_COLOR = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.color.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYFIRE_ENABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.friendlyfire.alreadyEnabled")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYFIRE_DISABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.friendlyfire.alreadyDisabled")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_ENABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.seeFriendlyInvisibles.alreadyEnabled")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_DISABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.seeFriendlyInvisibles.alreadyDisabled")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_NAMETAG_VISIBLITY_UNCHANGED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.nametagVisibility.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_DEATH_MESSAGE_VISIBLITY_UNCHANGED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.deathMessageVisibility.unchanged")
   );
   private static final SimpleCommandExceptionType ERROR_TEAM_COLLISION_UNCHANGED = new SimpleCommandExceptionType(
      Component.translatable("commands.team.option.collisionRule.unchanged")
   );

   private static int emptyTeam(CommandSourceStack arg0_m2e24159d9b474184, PlayerTeam arg1_m2e24159d9b474184) throws CommandSyntaxException {
      Scoreboard local2_1_m2e24159d9b474184 = arg0_m2e24159d9b474184.getServer().getScoreboard();
      Collection<String> local3_2_m2e24159d9b474184 = Lists.newArrayList(arg1_m2e24159d9b474184.getPlayers());
      if (local3_2_m2e24159d9b474184.isEmpty()) {
         throw ERROR_TEAM_ALREADY_EMPTY.create();
      }

      for (String local5_5_m2e24159d9b474184 : local3_2_m2e24159d9b474184) {
         local2_1_m2e24159d9b474184.removePlayerFromTeam(local5_5_m2e24159d9b474184, arg1_m2e24159d9b474184);
      }

      arg0_m2e24159d9b474184.sendSuccess(
         () -> Component.translatable("commands.team.empty.success", local3_2_m2e24159d9b474184.size(), arg1_m2e24159d9b474184.getFormattedDisplayName()), true
      );
      return local3_2_m2e24159d9b474184.size();
   }

   private static int setDeathMessageVisibility(
      CommandSourceStack arg0_m77ef25aa56b265dc, PlayerTeam arg1_m77ef25aa56b265dc, Team.Visibility arg2_m77ef25aa56b265dc
   ) throws CommandSyntaxException {
      if (arg1_m77ef25aa56b265dc.getDeathMessageVisibility() == arg2_m77ef25aa56b265dc) {
         throw ERROR_TEAM_DEATH_MESSAGE_VISIBLITY_UNCHANGED.create();
      }

      arg1_m77ef25aa56b265dc.setDeathMessageVisibility(arg2_m77ef25aa56b265dc);
      arg0_m77ef25aa56b265dc.sendSuccess(
         () -> Component.translatable(
            "commands.team.option.deathMessageVisibility.success", arg1_m77ef25aa56b265dc.getFormattedDisplayName(), arg2_m77ef25aa56b265dc.getDisplayName()
         ),
         true
      );
      return 0;
   }

   private static int setFriendlyFire(CommandSourceStack arg0_m73648ebdc8342a43, PlayerTeam arg1_m73648ebdc8342a43, boolean arg2_m73648ebdc8342a43) throws CommandSyntaxException {
      if (arg1_m73648ebdc8342a43.isAllowFriendlyFire() == arg2_m73648ebdc8342a43) {
         if (arg2_m73648ebdc8342a43) {
            throw ERROR_TEAM_ALREADY_FRIENDLYFIRE_ENABLED.create();
         } else {
            throw ERROR_TEAM_ALREADY_FRIENDLYFIRE_DISABLED.create();
         }
      } else {
         arg1_m73648ebdc8342a43.setAllowFriendlyFire(arg2_m73648ebdc8342a43);
         arg0_m73648ebdc8342a43.sendSuccess(
            () -> Component.translatable(
               "commands.team.option.friendlyfire." + (arg2_m73648ebdc8342a43 ? "enabled" : "disabled"), arg1_m73648ebdc8342a43.getFormattedDisplayName()
            ),
            true
         );
         return 0;
      }
   }

   private static Component getFirstMemberName(Collection<ScoreHolder> arg0_mcfd6e62d1df236aa) {
      return arg0_mcfd6e62d1df236aa.iterator().next().getFeedbackDisplayName();
   }

   private static int createTeam(CommandSourceStack arg0_macad90d7d174bf3e, String arg1_macad90d7d174bf3e) throws CommandSyntaxException {
      return createTeam(arg0_macad90d7d174bf3e, arg1_macad90d7d174bf3e, Component.literal(arg1_macad90d7d174bf3e));
   }

   private static int setSuffix(CommandSourceStack arg0_mb60ae96c7aa8b0b0, PlayerTeam arg1_mb60ae96c7aa8b0b0, Component arg2_mb60ae96c7aa8b0b0) {
      arg1_mb60ae96c7aa8b0b0.setPlayerSuffix(arg2_mb60ae96c7aa8b0b0);
      arg0_mb60ae96c7aa8b0b0.sendSuccess(() -> Component.translatable("commands.team.option.suffix.success", arg2_mb60ae96c7aa8b0b0), false);
      return 1;
   }

   private static int setNametagVisibility(CommandSourceStack arg0_m121fd50ff9e918c6, PlayerTeam arg1_m121fd50ff9e918c6, Team.Visibility arg2_m121fd50ff9e918c6) throws CommandSyntaxException {
      if (arg1_m121fd50ff9e918c6.getNameTagVisibility() == arg2_m121fd50ff9e918c6) {
         throw ERROR_TEAM_NAMETAG_VISIBLITY_UNCHANGED.create();
      }

      arg1_m121fd50ff9e918c6.setNameTagVisibility(arg2_m121fd50ff9e918c6);
      arg0_m121fd50ff9e918c6.sendSuccess(
         () -> Component.translatable(
            "commands.team.option.nametagVisibility.success", arg1_m121fd50ff9e918c6.getFormattedDisplayName(), arg2_m121fd50ff9e918c6.getDisplayName()
         ),
         true
      );
      return 0;
   }

   private static int leaveTeam(CommandSourceStack arg0_m7795274cd53ef376, Collection<ScoreHolder> arg1_m7795274cd53ef376) {
      Scoreboard local2_1_m7795274cd53ef376 = arg0_m7795274cd53ef376.getServer().getScoreboard();

      for (ScoreHolder local4_3_m7795274cd53ef376 : arg1_m7795274cd53ef376) {
         local2_1_m7795274cd53ef376.removePlayerFromTeam(local4_3_m7795274cd53ef376.getScoreboardName());
      }

      if (arg1_m7795274cd53ef376.size() == 1) {
         arg0_m7795274cd53ef376.sendSuccess(
            () -> Component.translatable("commands.team.leave.success.single", getFirstMemberName(arg1_m7795274cd53ef376)), true
         );
      } else {
         arg0_m7795274cd53ef376.sendSuccess(() -> Component.translatable("commands.team.leave.success.multiple", arg1_m7795274cd53ef376.size()), true);
      }

      return arg1_m7795274cd53ef376.size();
   }

   private static int setDisplayName(CommandSourceStack arg0_med94abd3bd7d0019, PlayerTeam arg1_med94abd3bd7d0019, Component arg2_med94abd3bd7d0019) throws CommandSyntaxException {
      if (arg1_med94abd3bd7d0019.getDisplayName().equals(arg2_med94abd3bd7d0019)) {
         throw ERROR_TEAM_ALREADY_NAME.create();
      }

      arg1_med94abd3bd7d0019.setDisplayName(arg2_med94abd3bd7d0019);
      arg0_med94abd3bd7d0019.sendSuccess(
         () -> Component.translatable("commands.team.option.name.success", arg1_med94abd3bd7d0019.getFormattedDisplayName()), true
      );
      return 0;
   }

   private static int listMembers(CommandSourceStack arg0_mdbff475861d33429, PlayerTeam arg1_mdbff475861d33429) {
      Collection<String> local2_1_mdbff475861d33429 = arg1_mdbff475861d33429.getPlayers();
      if (local2_1_mdbff475861d33429.isEmpty()) {
         arg0_mdbff475861d33429.sendSuccess(
            () -> Component.translatable("commands.team.list.members.empty", arg1_mdbff475861d33429.getFormattedDisplayName()), false
         );
      } else {
         arg0_mdbff475861d33429.sendSuccess(
            () -> Component.translatable(
               "commands.team.list.members.success",
               arg1_mdbff475861d33429.getFormattedDisplayName(),
               local2_1_mdbff475861d33429.size(),
               ComponentUtils.formatList(local2_1_mdbff475861d33429)
            ),
            false
         );
      }

      return local2_1_mdbff475861d33429.size();
   }

   private static int setCollision(CommandSourceStack arg0_m68f3d96bfc5cb77e, PlayerTeam arg1_m68f3d96bfc5cb77e, Team.CollisionRule arg2_m68f3d96bfc5cb77e) throws CommandSyntaxException {
      if (arg1_m68f3d96bfc5cb77e.getCollisionRule() == arg2_m68f3d96bfc5cb77e) {
         throw ERROR_TEAM_COLLISION_UNCHANGED.create();
      }

      arg1_m68f3d96bfc5cb77e.setCollisionRule(arg2_m68f3d96bfc5cb77e);
      arg0_m68f3d96bfc5cb77e.sendSuccess(
         () -> Component.translatable(
            "commands.team.option.collisionRule.success", arg1_m68f3d96bfc5cb77e.getFormattedDisplayName(), arg2_m68f3d96bfc5cb77e.getDisplayName()
         ),
         true
      );
      return 0;
   }

   private static int deleteTeam(CommandSourceStack arg0_mbac59b768f20767d, PlayerTeam arg1_mbac59b768f20767d) {
      Scoreboard local2_1_mbac59b768f20767d = arg0_mbac59b768f20767d.getServer().getScoreboard();
      local2_1_mbac59b768f20767d.removePlayerTeam(arg1_mbac59b768f20767d);
      arg0_mbac59b768f20767d.sendSuccess(() -> Component.translatable("commands.team.remove.success", arg1_mbac59b768f20767d.getFormattedDisplayName()), true);
      return local2_1_mbac59b768f20767d.getPlayerTeams().size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m8c5efea5a5a0b9a3, CommandBuildContext arg1_m8c5efea5a5a0b9a3) {
      arg0_m8c5efea5a5a0b9a3.register(
         Commands.literal("team")
            .requires(arg0_me3f8d5ea5ed692a5 -> arg0_me3f8d5ea5ed692a5.hasPermission(2))
            .then(
               Commands.literal("list")
                  .executes(arg0_m664dc3a0ffc89f51 -> listTeams(arg0_m664dc3a0ffc89f51.getSource()))
                  .then(
                     Commands.argument("team", TeamArgument.team())
                        .executes(
                           arg0_m2fc4e35ee13271bb -> listMembers(arg0_m2fc4e35ee13271bb.getSource(), TeamArgument.getTeam(arg0_m2fc4e35ee13271bb, "team"))
                        )
                  )
            )
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("team", StringArgumentType.word())
                        .executes(
                           arg0_me904b1e11b0a2647 -> createTeam(
                              arg0_me904b1e11b0a2647.getSource(), StringArgumentType.getString(arg0_me904b1e11b0a2647, "team")
                           )
                        )
                        .then(
                           Commands.argument("displayName", ComponentArgument.textComponent(arg1_m8c5efea5a5a0b9a3))
                              .executes(
                                 arg0_m88c95ef1e0fc7cc3 -> createTeam(
                                    arg0_m88c95ef1e0fc7cc3.getSource(),
                                    StringArgumentType.getString(arg0_m88c95ef1e0fc7cc3, "team"),
                                    ComponentArgument.getComponent(arg0_m88c95ef1e0fc7cc3, "displayName")
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("remove")
                  .then(
                     Commands.argument("team", TeamArgument.team())
                        .executes(
                           arg0_m81a658c70ac0db2c -> deleteTeam(arg0_m81a658c70ac0db2c.getSource(), TeamArgument.getTeam(arg0_m81a658c70ac0db2c, "team"))
                        )
                  )
            )
            .then(
               Commands.literal("empty")
                  .then(
                     Commands.argument("team", TeamArgument.team())
                        .executes(arg0_m4d50d51721dc205c -> emptyTeam(arg0_m4d50d51721dc205c.getSource(), TeamArgument.getTeam(arg0_m4d50d51721dc205c, "team")))
                  )
            )
            .then(
               Commands.literal("join")
                  .then(
                     Commands.argument("team", TeamArgument.team())
                        .executes(
                           arg0_m8640979ddd0fe3e4 -> joinTeam(
                              arg0_m8640979ddd0fe3e4.getSource(),
                              TeamArgument.getTeam(arg0_m8640979ddd0fe3e4, "team"),
                              Collections.singleton(arg0_m8640979ddd0fe3e4.getSource().getEntityOrException())
                           )
                        )
                        .then(
                           Commands.argument("members", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .executes(
                                 arg0_mdb609fefc34af4f6 -> joinTeam(
                                    arg0_mdb609fefc34af4f6.getSource(),
                                    TeamArgument.getTeam(arg0_mdb609fefc34af4f6, "team"),
                                    ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_mdb609fefc34af4f6, "members")
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("leave")
                  .then(
                     Commands.argument("members", ScoreHolderArgument.scoreHolders())
                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                        .executes(
                           arg0_me68e1f6eab8951e2 -> leaveTeam(
                              arg0_me68e1f6eab8951e2.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_me68e1f6eab8951e2, "members")
                           )
                        )
                  )
            )
            .then(
               Commands.literal("modify")
                  .then(
                     Commands.argument("team", TeamArgument.team())
                        .then(
                           Commands.literal("displayName")
                              .then(
                                 Commands.argument("displayName", ComponentArgument.textComponent(arg1_m8c5efea5a5a0b9a3))
                                    .executes(
                                       arg0_m70d0018da1ac978a -> setDisplayName(
                                          arg0_m70d0018da1ac978a.getSource(),
                                          TeamArgument.getTeam(arg0_m70d0018da1ac978a, "team"),
                                          ComponentArgument.getComponent(arg0_m70d0018da1ac978a, "displayName")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("color")
                              .then(
                                 Commands.argument("value", ColorArgument.color())
                                    .executes(
                                       arg0_ma73a348e83f9757a -> setColor(
                                          arg0_ma73a348e83f9757a.getSource(),
                                          TeamArgument.getTeam(arg0_ma73a348e83f9757a, "team"),
                                          ColorArgument.getColor(arg0_ma73a348e83f9757a, "value")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("friendlyFire")
                              .then(
                                 Commands.argument("allowed", BoolArgumentType.bool())
                                    .executes(
                                       arg0_m5e262ea4d910d548 -> setFriendlyFire(
                                          arg0_m5e262ea4d910d548.getSource(),
                                          TeamArgument.getTeam(arg0_m5e262ea4d910d548, "team"),
                                          BoolArgumentType.getBool(arg0_m5e262ea4d910d548, "allowed")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("seeFriendlyInvisibles")
                              .then(
                                 Commands.argument("allowed", BoolArgumentType.bool())
                                    .executes(
                                       arg0_md8a005436d2f62fd -> setFriendlySight(
                                          arg0_md8a005436d2f62fd.getSource(),
                                          TeamArgument.getTeam(arg0_md8a005436d2f62fd, "team"),
                                          BoolArgumentType.getBool(arg0_md8a005436d2f62fd, "allowed")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("nametagVisibility")
                              .then(
                                 Commands.literal("never")
                                    .executes(
                                       arg0_meecdc85440ece0cf -> setNametagVisibility(
                                          arg0_meecdc85440ece0cf.getSource(), TeamArgument.getTeam(arg0_meecdc85440ece0cf, "team"), Team.Visibility.NEVER
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("hideForOtherTeams")
                                    .executes(
                                       arg0_m467b6e2729bf4635 -> setNametagVisibility(
                                          arg0_m467b6e2729bf4635.getSource(),
                                          TeamArgument.getTeam(arg0_m467b6e2729bf4635, "team"),
                                          Team.Visibility.HIDE_FOR_OTHER_TEAMS
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("hideForOwnTeam")
                                    .executes(
                                       arg0_m9638cbc1001dd195 -> setNametagVisibility(
                                          arg0_m9638cbc1001dd195.getSource(),
                                          TeamArgument.getTeam(arg0_m9638cbc1001dd195, "team"),
                                          Team.Visibility.HIDE_FOR_OWN_TEAM
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("always")
                                    .executes(
                                       arg0_mfdd7c9a99fd91542 -> setNametagVisibility(
                                          arg0_mfdd7c9a99fd91542.getSource(), TeamArgument.getTeam(arg0_mfdd7c9a99fd91542, "team"), Team.Visibility.ALWAYS
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("deathMessageVisibility")
                              .then(
                                 Commands.literal("never")
                                    .executes(
                                       arg0_m13e529010281985c -> setDeathMessageVisibility(
                                          arg0_m13e529010281985c.getSource(), TeamArgument.getTeam(arg0_m13e529010281985c, "team"), Team.Visibility.NEVER
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("hideForOtherTeams")
                                    .executes(
                                       arg0_ma47a6ff711c0a10f -> setDeathMessageVisibility(
                                          arg0_ma47a6ff711c0a10f.getSource(),
                                          TeamArgument.getTeam(arg0_ma47a6ff711c0a10f, "team"),
                                          Team.Visibility.HIDE_FOR_OTHER_TEAMS
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("hideForOwnTeam")
                                    .executes(
                                       arg0_m0f891748876f19a8 -> setDeathMessageVisibility(
                                          arg0_m0f891748876f19a8.getSource(),
                                          TeamArgument.getTeam(arg0_m0f891748876f19a8, "team"),
                                          Team.Visibility.HIDE_FOR_OWN_TEAM
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("always")
                                    .executes(
                                       arg0_mb0ccd04aaca5bd24 -> setDeathMessageVisibility(
                                          arg0_mb0ccd04aaca5bd24.getSource(), TeamArgument.getTeam(arg0_mb0ccd04aaca5bd24, "team"), Team.Visibility.ALWAYS
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("collisionRule")
                              .then(
                                 Commands.literal("never")
                                    .executes(
                                       arg0_m39407ed75d63a545 -> setCollision(
                                          arg0_m39407ed75d63a545.getSource(), TeamArgument.getTeam(arg0_m39407ed75d63a545, "team"), Team.CollisionRule.NEVER
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("pushOwnTeam")
                                    .executes(
                                       arg0_m2345a2cab27244d6 -> setCollision(
                                          arg0_m2345a2cab27244d6.getSource(),
                                          TeamArgument.getTeam(arg0_m2345a2cab27244d6, "team"),
                                          Team.CollisionRule.PUSH_OWN_TEAM
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("pushOtherTeams")
                                    .executes(
                                       arg0_mf285a5ed517820b8 -> setCollision(
                                          arg0_mf285a5ed517820b8.getSource(),
                                          TeamArgument.getTeam(arg0_mf285a5ed517820b8, "team"),
                                          Team.CollisionRule.PUSH_OTHER_TEAMS
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("always")
                                    .executes(
                                       arg0_m4f7bd9f8a00d56f4 -> setCollision(
                                          arg0_m4f7bd9f8a00d56f4.getSource(), TeamArgument.getTeam(arg0_m4f7bd9f8a00d56f4, "team"), Team.CollisionRule.ALWAYS
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("prefix")
                              .then(
                                 Commands.argument("prefix", ComponentArgument.textComponent(arg1_m8c5efea5a5a0b9a3))
                                    .executes(
                                       arg0_mbd926dc1be63dec1 -> setPrefix(
                                          arg0_mbd926dc1be63dec1.getSource(),
                                          TeamArgument.getTeam(arg0_mbd926dc1be63dec1, "team"),
                                          ComponentArgument.getComponent(arg0_mbd926dc1be63dec1, "prefix")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("suffix")
                              .then(
                                 Commands.argument("suffix", ComponentArgument.textComponent(arg1_m8c5efea5a5a0b9a3))
                                    .executes(
                                       arg0_m212196b52e336315 -> setSuffix(
                                          arg0_m212196b52e336315.getSource(),
                                          TeamArgument.getTeam(arg0_m212196b52e336315, "team"),
                                          ComponentArgument.getComponent(arg0_m212196b52e336315, "suffix")
                                       )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static int setPrefix(CommandSourceStack arg0_m2980bafab9c2b1fa, PlayerTeam arg1_m2980bafab9c2b1fa, Component arg2_m2980bafab9c2b1fa) {
      arg1_m2980bafab9c2b1fa.setPlayerPrefix(arg2_m2980bafab9c2b1fa);
      arg0_m2980bafab9c2b1fa.sendSuccess(() -> Component.translatable("commands.team.option.prefix.success", arg2_m2980bafab9c2b1fa), false);
      return 1;
   }

   private static int setColor(CommandSourceStack arg0_m8a9419ee7f8d15fd, PlayerTeam arg1_m8a9419ee7f8d15fd, ChatFormatting arg2_m8a9419ee7f8d15fd) throws CommandSyntaxException {
      if (arg1_m8a9419ee7f8d15fd.getColor() == arg2_m8a9419ee7f8d15fd) {
         throw ERROR_TEAM_ALREADY_COLOR.create();
      }

      arg1_m8a9419ee7f8d15fd.setColor(arg2_m8a9419ee7f8d15fd);
      arg0_m8a9419ee7f8d15fd.sendSuccess(
         () -> Component.translatable("commands.team.option.color.success", arg1_m8a9419ee7f8d15fd.getFormattedDisplayName(), arg2_m8a9419ee7f8d15fd.getName()),
         true
      );
      return 0;
   }

   private static int listTeams(CommandSourceStack arg0_me17e0bf1010749ea) {
      Collection<PlayerTeam> local1_1_me17e0bf1010749ea = arg0_me17e0bf1010749ea.getServer().getScoreboard().getPlayerTeams();
      if (local1_1_me17e0bf1010749ea.isEmpty()) {
         arg0_me17e0bf1010749ea.sendSuccess(() -> Component.translatable("commands.team.list.teams.empty"), false);
      } else {
         arg0_me17e0bf1010749ea.sendSuccess(
            () -> Component.translatable(
               "commands.team.list.teams.success",
               local1_1_me17e0bf1010749ea.size(),
               ComponentUtils.formatList(local1_1_me17e0bf1010749ea, PlayerTeam::getFormattedDisplayName)
            ),
            false
         );
      }

      return local1_1_me17e0bf1010749ea.size();
   }

   private static int createTeam(CommandSourceStack arg0_m706ba1c8c740ee28, String arg1_m706ba1c8c740ee28, Component arg2_m706ba1c8c740ee28) throws CommandSyntaxException {
      Scoreboard local3_1_m706ba1c8c740ee28 = arg0_m706ba1c8c740ee28.getServer().getScoreboard();
      if (local3_1_m706ba1c8c740ee28.getPlayerTeam(arg1_m706ba1c8c740ee28) != null) {
         throw ERROR_TEAM_ALREADY_EXISTS.create();
      }

      PlayerTeam local4_3_m706ba1c8c740ee28 = local3_1_m706ba1c8c740ee28.addPlayerTeam(arg1_m706ba1c8c740ee28);
      local4_3_m706ba1c8c740ee28.setDisplayName(arg2_m706ba1c8c740ee28);
      arg0_m706ba1c8c740ee28.sendSuccess(() -> Component.translatable("commands.team.add.success", local4_3_m706ba1c8c740ee28.getFormattedDisplayName()), true);
      return local3_1_m706ba1c8c740ee28.getPlayerTeams().size();
   }

   private static int joinTeam(CommandSourceStack arg0_m47267375b5829a06, PlayerTeam arg1_m47267375b5829a06, Collection<ScoreHolder> arg2_m47267375b5829a06) {
      Scoreboard local3_1_m47267375b5829a06 = arg0_m47267375b5829a06.getServer().getScoreboard();

      for (ScoreHolder local5_3_m47267375b5829a06 : arg2_m47267375b5829a06) {
         local3_1_m47267375b5829a06.addPlayerToTeam(local5_3_m47267375b5829a06.getScoreboardName(), arg1_m47267375b5829a06);
      }

      if (arg2_m47267375b5829a06.size() == 1) {
         arg0_m47267375b5829a06.sendSuccess(
            () -> Component.translatable(
               "commands.team.join.success.single", getFirstMemberName(arg2_m47267375b5829a06), arg1_m47267375b5829a06.getFormattedDisplayName()
            ),
            true
         );
      } else {
         arg0_m47267375b5829a06.sendSuccess(
            () -> Component.translatable("commands.team.join.success.multiple", arg2_m47267375b5829a06.size(), arg1_m47267375b5829a06.getFormattedDisplayName()),
            true
         );
      }

      return arg2_m47267375b5829a06.size();
   }

   private static int setFriendlySight(CommandSourceStack arg0_m0895b2f5c4e936fc, PlayerTeam arg1_m0895b2f5c4e936fc, boolean arg2_m0895b2f5c4e936fc) throws CommandSyntaxException {
      if (arg1_m0895b2f5c4e936fc.canSeeFriendlyInvisibles() == arg2_m0895b2f5c4e936fc) {
         if (arg2_m0895b2f5c4e936fc) {
            throw ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_ENABLED.create();
         } else {
            throw ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_DISABLED.create();
         }
      } else {
         arg1_m0895b2f5c4e936fc.setSeeFriendlyInvisibles(arg2_m0895b2f5c4e936fc);
         arg0_m0895b2f5c4e936fc.sendSuccess(
            () -> Component.translatable(
               "commands.team.option.seeFriendlyInvisibles." + (arg2_m0895b2f5c4e936fc ? "enabled" : "disabled"),
               arg1_m0895b2f5c4e936fc.getFormattedDisplayName()
            ),
            true
         );
         return 0;
      }
   }
}
