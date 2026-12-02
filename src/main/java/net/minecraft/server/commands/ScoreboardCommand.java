package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.ScoreboardSlotArgument;
import net.minecraft.commands.arguments.StyleArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.chat.numbers.FixedFormat;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class ScoreboardCommand {
   private static final SimpleCommandExceptionType ERROR_OBJECTIVE_ALREADY_EXISTS = new SimpleCommandExceptionType(
      Component.translatable("commands.scoreboard.objectives.add.duplicate")
   );
   private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_EMPTY = new SimpleCommandExceptionType(
      Component.translatable("commands.scoreboard.objectives.display.alreadyEmpty")
   );
   private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_SET = new SimpleCommandExceptionType(
      Component.translatable("commands.scoreboard.objectives.display.alreadySet")
   );
   private static final SimpleCommandExceptionType ERROR_TRIGGER_ALREADY_ENABLED = new SimpleCommandExceptionType(
      Component.translatable("commands.scoreboard.players.enable.failed")
   );
   private static final SimpleCommandExceptionType ERROR_NOT_TRIGGER = new SimpleCommandExceptionType(
      Component.translatable("commands.scoreboard.players.enable.invalid")
   );
   private static final Dynamic2CommandExceptionType ERROR_NO_VALUE = new Dynamic2CommandExceptionType(
      (arg0_me356cbabb180a43f, arg1_me356cbabb180a43f) -> Component.translatableEscape(
         "commands.scoreboard.players.get.null", arg0_me356cbabb180a43f, arg1_me356cbabb180a43f
      )
   );

   private static int listTrackedPlayers(CommandSourceStack arg0_mca58250a5f81c2c4) {
      Collection<ScoreHolder> local1_1_mca58250a5f81c2c4 = arg0_mca58250a5f81c2c4.getServer().getScoreboard().getTrackedPlayers();
      if (local1_1_mca58250a5f81c2c4.isEmpty()) {
         arg0_mca58250a5f81c2c4.sendSuccess(() -> Component.translatable("commands.scoreboard.players.list.empty"), false);
      } else {
         arg0_mca58250a5f81c2c4.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.list.success",
               local1_1_mca58250a5f81c2c4.size(),
               ComponentUtils.formatList(local1_1_mca58250a5f81c2c4, ScoreHolder::getFeedbackDisplayName)
            ),
            false
         );
      }

      return local1_1_mca58250a5f81c2c4.size();
   }

   private static int setRenderType(
      CommandSourceStack arg0_me17281708580d25e, Objective arg1_me17281708580d25e, ObjectiveCriteria.RenderType arg2_me17281708580d25e
   ) {
      if (arg1_me17281708580d25e.getRenderType() != arg2_me17281708580d25e) {
         arg1_me17281708580d25e.setRenderType(arg2_me17281708580d25e);
         arg0_me17281708580d25e.sendSuccess(
            () -> Component.translatable("commands.scoreboard.objectives.modify.rendertype", arg1_me17281708580d25e.getFormattedDisplayName()), true
         );
      }

      return 0;
   }

   private static int listTrackedPlayerScores(CommandSourceStack arg0_m9132e52fdefc41f8, ScoreHolder arg1_m9132e52fdefc41f8) {
      Object2IntMap<Objective> local2_1_m9132e52fdefc41f8 = arg0_m9132e52fdefc41f8.getServer().getScoreboard().listPlayerScores(arg1_m9132e52fdefc41f8);
      if (local2_1_m9132e52fdefc41f8.isEmpty()) {
         arg0_m9132e52fdefc41f8.sendSuccess(
            () -> Component.translatable("commands.scoreboard.players.list.entity.empty", arg1_m9132e52fdefc41f8.getFeedbackDisplayName()), false
         );
      } else {
         arg0_m9132e52fdefc41f8.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.list.entity.success", arg1_m9132e52fdefc41f8.getFeedbackDisplayName(), local2_1_m9132e52fdefc41f8.size()
            ),
            false
         );
         Object2IntMaps.fastForEach(
            local2_1_m9132e52fdefc41f8,
            arg1_m69802fa828bfc0ba -> arg0_m9132e52fdefc41f8.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.players.list.entity.entry",
                  ((Objective)arg1_m69802fa828bfc0ba.getKey()).getFormattedDisplayName(),
                  arg1_m69802fa828bfc0ba.getIntValue()
               ),
               false
            )
         );
      }

      return local2_1_m9132e52fdefc41f8.size();
   }

   private static int enableTrigger(CommandSourceStack arg0_m458c74c03928bcbb, Collection<ScoreHolder> arg1_m458c74c03928bcbb, Objective arg2_m458c74c03928bcbb) throws CommandSyntaxException {
      if (arg2_m458c74c03928bcbb.getCriteria() != ObjectiveCriteria.TRIGGER) {
         throw ERROR_NOT_TRIGGER.create();
      }

      Scoreboard local3_2_m458c74c03928bcbb = arg0_m458c74c03928bcbb.getServer().getScoreboard();
      int local4_3_m458c74c03928bcbb = 0;

      for (ScoreHolder local6_5_m458c74c03928bcbb : arg1_m458c74c03928bcbb) {
         ScoreAccess local7_6_m458c74c03928bcbb = local3_2_m458c74c03928bcbb.getOrCreatePlayerScore(local6_5_m458c74c03928bcbb, arg2_m458c74c03928bcbb);
         if (local7_6_m458c74c03928bcbb.locked()) {
            local7_6_m458c74c03928bcbb.unlock();
            local4_3_m458c74c03928bcbb++;
         }
      }

      if (local4_3_m458c74c03928bcbb == 0) {
         throw ERROR_TRIGGER_ALREADY_ENABLED.create();
      }

      if (arg1_m458c74c03928bcbb.size() == 1) {
         arg0_m458c74c03928bcbb.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.enable.success.single",
               arg2_m458c74c03928bcbb.getFormattedDisplayName(),
               getFirstTargetName(arg1_m458c74c03928bcbb)
            ),
            true
         );
      } else {
         arg0_m458c74c03928bcbb.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.enable.success.multiple", arg2_m458c74c03928bcbb.getFormattedDisplayName(), arg1_m458c74c03928bcbb.size()
            ),
            true
         );
      }

      return local4_3_m458c74c03928bcbb;
   }

   private static CompletableFuture<Suggestions> suggestTriggers(
      CommandSourceStack arg0_md76e14a82954166c, Collection<ScoreHolder> arg1_md76e14a82954166c, SuggestionsBuilder arg2_md76e14a82954166c
   ) {
      List<String> local3_1_md76e14a82954166c = Lists.newArrayList();
      Scoreboard local4_2_md76e14a82954166c = arg0_md76e14a82954166c.getServer().getScoreboard();

      for (Objective local6_4_md76e14a82954166c : local4_2_md76e14a82954166c.getObjectives()) {
         if (local6_4_md76e14a82954166c.getCriteria() == ObjectiveCriteria.TRIGGER) {
            boolean local7_5_md76e14a82954166c = false;

            for (ScoreHolder local9_7_md76e14a82954166c : arg1_md76e14a82954166c) {
               ReadOnlyScoreInfo local10_8_md76e14a82954166c = local4_2_md76e14a82954166c.getPlayerScoreInfo(
                  local9_7_md76e14a82954166c, local6_4_md76e14a82954166c
               );
               if (local10_8_md76e14a82954166c == null || local10_8_md76e14a82954166c.isLocked()) {
                  local7_5_md76e14a82954166c = true;
                  break;
               }
            }

            if (local7_5_md76e14a82954166c) {
               local3_1_md76e14a82954166c.add(local6_4_md76e14a82954166c.getName());
            }
         }
      }

      return SharedSuggestionProvider.suggest(local3_1_md76e14a82954166c, arg2_md76e14a82954166c);
   }

   private static ArgumentBuilder<CommandSourceStack, ?> addNumberFormats(
      CommandBuildContext arg0_m868db2638c11d4ff,
      ArgumentBuilder<CommandSourceStack, ?> arg1_m868db2638c11d4ff,
      ScoreboardCommand.NumberFormatCommandExecutor arg2_m868db2638c11d4ff
   ) {
      return arg1_m868db2638c11d4ff.then(
            Commands.literal("blank").executes(arg1_m1a3d2f2f0af9be58 -> arg2_m868db2638c11d4ff.run(arg1_m1a3d2f2f0af9be58, BlankFormat.INSTANCE))
         )
         .then(
            Commands.literal("fixed")
               .then(Commands.argument("contents", ComponentArgument.textComponent(arg0_m868db2638c11d4ff)).executes(arg1_mc64b8aa4314eb5ec -> {
                  Component local2_1_mc64b8aa4314eb5ec = ComponentArgument.getComponent(arg1_mc64b8aa4314eb5ec, "contents");
                  return arg2_m868db2638c11d4ff.run(arg1_mc64b8aa4314eb5ec, new FixedFormat(local2_1_mc64b8aa4314eb5ec));
               }))
         )
         .then(Commands.literal("styled").then(Commands.argument("style", StyleArgument.style(arg0_m868db2638c11d4ff)).executes(arg1_m7470a6ddb282a1b9 -> {
            Style local2_1_m7470a6ddb282a1b9 = StyleArgument.getStyle(arg1_m7470a6ddb282a1b9, "style");
            return arg2_m868db2638c11d4ff.run(arg1_m7470a6ddb282a1b9, new StyledFormat(local2_1_m7470a6ddb282a1b9));
         })))
         .executes(arg1_m8ecf4dd8f9757fdf -> arg2_m868db2638c11d4ff.run(arg1_m8ecf4dd8f9757fdf, null));
   }

   private static int addScore(
      CommandSourceStack arg0_md5b753fc30381089, Collection<ScoreHolder> arg1_md5b753fc30381089, Objective arg2_md5b753fc30381089, int arg3_md5b753fc30381089
   ) {
      Scoreboard local4_1_md5b753fc30381089 = arg0_md5b753fc30381089.getServer().getScoreboard();
      int local5_2_md5b753fc30381089 = 0;

      for (ScoreHolder local7_4_md5b753fc30381089 : arg1_md5b753fc30381089) {
         ScoreAccess local8_5_md5b753fc30381089 = local4_1_md5b753fc30381089.getOrCreatePlayerScore(local7_4_md5b753fc30381089, arg2_md5b753fc30381089);
         local8_5_md5b753fc30381089.set(local8_5_md5b753fc30381089.get() + arg3_md5b753fc30381089);
         local5_2_md5b753fc30381089 += local8_5_md5b753fc30381089.get();
      }

      if (arg1_md5b753fc30381089.size() == 1) {
         int local6_8_md5b753fc30381089 = local5_2_md5b753fc30381089;
         arg0_md5b753fc30381089.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.add.success.single",
               arg3_md5b753fc30381089,
               arg2_md5b753fc30381089.getFormattedDisplayName(),
               getFirstTargetName(arg1_md5b753fc30381089),
               local6_8_md5b753fc30381089
            ),
            true
         );
      } else {
         arg0_md5b753fc30381089.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.add.success.multiple",
               arg3_md5b753fc30381089,
               arg2_md5b753fc30381089.getFormattedDisplayName(),
               arg1_md5b753fc30381089.size()
            ),
            true
         );
      }

      return local5_2_md5b753fc30381089;
   }

   private static int setDisplaySlot(CommandSourceStack arg0_m53f927876b10da03, DisplaySlot arg1_m53f927876b10da03, Objective arg2_m53f927876b10da03) throws CommandSyntaxException {
      Scoreboard local3_1_m53f927876b10da03 = arg0_m53f927876b10da03.getServer().getScoreboard();
      if (local3_1_m53f927876b10da03.getDisplayObjective(arg1_m53f927876b10da03) == arg2_m53f927876b10da03) {
         throw ERROR_DISPLAY_SLOT_ALREADY_SET.create();
      }

      local3_1_m53f927876b10da03.setDisplayObjective(arg1_m53f927876b10da03, arg2_m53f927876b10da03);
      arg0_m53f927876b10da03.sendSuccess(
         () -> Component.translatable(
            "commands.scoreboard.objectives.display.set", arg1_m53f927876b10da03.getSerializedName(), arg2_m53f927876b10da03.getDisplayName()
         ),
         true
      );
      return 0;
   }

   private static int addObjective(
      CommandSourceStack arg0_ma1726fd154cd2274, String arg1_ma1726fd154cd2274, ObjectiveCriteria arg2_ma1726fd154cd2274, Component arg3_ma1726fd154cd2274
   ) throws CommandSyntaxException {
      Scoreboard local4_1_ma1726fd154cd2274 = arg0_ma1726fd154cd2274.getServer().getScoreboard();
      if (local4_1_ma1726fd154cd2274.getObjective(arg1_ma1726fd154cd2274) != null) {
         throw ERROR_OBJECTIVE_ALREADY_EXISTS.create();
      }

      local4_1_ma1726fd154cd2274.addObjective(
         arg1_ma1726fd154cd2274, arg2_ma1726fd154cd2274, arg3_ma1726fd154cd2274, arg2_ma1726fd154cd2274.getDefaultRenderType(), false, null
      );
      Objective local5_3_ma1726fd154cd2274 = local4_1_ma1726fd154cd2274.getObjective(arg1_ma1726fd154cd2274);
      arg0_ma1726fd154cd2274.sendSuccess(
         () -> Component.translatable("commands.scoreboard.objectives.add.success", local5_3_ma1726fd154cd2274.getFormattedDisplayName()), true
      );
      return local4_1_ma1726fd154cd2274.getObjectives().size();
   }

   private static int setObjectiveFormat(
      CommandSourceStack arg0_m9c34f8ee947ec8c7, Objective arg1_m9c34f8ee947ec8c7, @Nullable NumberFormat arg2_m9c34f8ee947ec8c7
   ) {
      arg1_m9c34f8ee947ec8c7.setNumberFormat(arg2_m9c34f8ee947ec8c7);
      if (arg2_m9c34f8ee947ec8c7 != null) {
         arg0_m9c34f8ee947ec8c7.sendSuccess(
            () -> Component.translatable("commands.scoreboard.objectives.modify.objectiveFormat.set", arg1_m9c34f8ee947ec8c7.getName()), true
         );
      } else {
         arg0_m9c34f8ee947ec8c7.sendSuccess(
            () -> Component.translatable("commands.scoreboard.objectives.modify.objectiveFormat.clear", arg1_m9c34f8ee947ec8c7.getName()), true
         );
      }

      return 0;
   }

   private static int listObjectives(CommandSourceStack arg0_m17002be9f824b6e1) {
      Collection<Objective> local1_1_m17002be9f824b6e1 = arg0_m17002be9f824b6e1.getServer().getScoreboard().getObjectives();
      if (local1_1_m17002be9f824b6e1.isEmpty()) {
         arg0_m17002be9f824b6e1.sendSuccess(() -> Component.translatable("commands.scoreboard.objectives.list.empty"), false);
      } else {
         arg0_m17002be9f824b6e1.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.objectives.list.success",
               local1_1_m17002be9f824b6e1.size(),
               ComponentUtils.formatList(local1_1_m17002be9f824b6e1, Objective::getFormattedDisplayName)
            ),
            false
         );
      }

      return local1_1_m17002be9f824b6e1.size();
   }

   private static Component getFirstTargetName(Collection<ScoreHolder> arg0_m763f3bbde947c91f) {
      return arg0_m763f3bbde947c91f.iterator().next().getFeedbackDisplayName();
   }

   private static int clearDisplaySlot(CommandSourceStack arg0_m7f108320a54adee3, DisplaySlot arg1_m7f108320a54adee3) throws CommandSyntaxException {
      Scoreboard local2_1_m7f108320a54adee3 = arg0_m7f108320a54adee3.getServer().getScoreboard();
      if (local2_1_m7f108320a54adee3.getDisplayObjective(arg1_m7f108320a54adee3) == null) {
         throw ERROR_DISPLAY_SLOT_ALREADY_EMPTY.create();
      }

      local2_1_m7f108320a54adee3.setDisplayObjective(arg1_m7f108320a54adee3, null);
      arg0_m7f108320a54adee3.sendSuccess(
         () -> Component.translatable("commands.scoreboard.objectives.display.cleared", arg1_m7f108320a54adee3.getSerializedName()), true
      );
      return 0;
   }

   private static int setScoreNumberFormat(
      CommandSourceStack arg0_m70b700a6cb753b4b,
      Collection<ScoreHolder> arg1_m70b700a6cb753b4b,
      Objective arg2_m70b700a6cb753b4b,
      @Nullable NumberFormat arg3_m70b700a6cb753b4b
   ) {
      Scoreboard local4_1_m70b700a6cb753b4b = arg0_m70b700a6cb753b4b.getServer().getScoreboard();

      for (ScoreHolder local6_3_m70b700a6cb753b4b : arg1_m70b700a6cb753b4b) {
         local4_1_m70b700a6cb753b4b.getOrCreatePlayerScore(local6_3_m70b700a6cb753b4b, arg2_m70b700a6cb753b4b).numberFormatOverride(arg3_m70b700a6cb753b4b);
      }

      if (arg3_m70b700a6cb753b4b == null) {
         if (arg1_m70b700a6cb753b4b.size() == 1) {
            arg0_m70b700a6cb753b4b.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.players.display.numberFormat.clear.success.single",
                  getFirstTargetName(arg1_m70b700a6cb753b4b),
                  arg2_m70b700a6cb753b4b.getFormattedDisplayName()
               ),
               true
            );
         } else {
            arg0_m70b700a6cb753b4b.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.players.display.numberFormat.clear.success.multiple",
                  arg1_m70b700a6cb753b4b.size(),
                  arg2_m70b700a6cb753b4b.getFormattedDisplayName()
               ),
               true
            );
         }
      } else if (arg1_m70b700a6cb753b4b.size() == 1) {
         arg0_m70b700a6cb753b4b.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.display.numberFormat.set.success.single",
               getFirstTargetName(arg1_m70b700a6cb753b4b),
               arg2_m70b700a6cb753b4b.getFormattedDisplayName()
            ),
            true
         );
      } else {
         arg0_m70b700a6cb753b4b.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.display.numberFormat.set.success.multiple",
               arg1_m70b700a6cb753b4b.size(),
               arg2_m70b700a6cb753b4b.getFormattedDisplayName()
            ),
            true
         );
      }

      return arg1_m70b700a6cb753b4b.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m65bd319f072e45f8, CommandBuildContext arg1_m65bd319f072e45f8) {
      arg0_m65bd319f072e45f8.register(
         Commands.literal("scoreboard")
            .requires(arg0_m0e9524b6523ece18 -> arg0_m0e9524b6523ece18.hasPermission(2))
            .then(
               Commands.literal("objectives")
                  .then(Commands.literal("list").executes(arg0_me30d2da9f3de77c5 -> listObjectives(arg0_me30d2da9f3de77c5.getSource())))
                  .then(
                     Commands.literal("add")
                        .then(
                           Commands.argument("objective", StringArgumentType.word())
                              .then(
                                 Commands.argument("criteria", ObjectiveCriteriaArgument.criteria())
                                    .executes(
                                       arg0_m2a61e6236dbe7157 -> addObjective(
                                          arg0_m2a61e6236dbe7157.getSource(),
                                          StringArgumentType.getString(arg0_m2a61e6236dbe7157, "objective"),
                                          ObjectiveCriteriaArgument.getCriteria(arg0_m2a61e6236dbe7157, "criteria"),
                                          Component.literal(StringArgumentType.getString(arg0_m2a61e6236dbe7157, "objective"))
                                       )
                                    )
                                    .then(
                                       Commands.argument("displayName", ComponentArgument.textComponent(arg1_m65bd319f072e45f8))
                                          .executes(
                                             arg0_m14ee7b23c35ef069 -> addObjective(
                                                arg0_m14ee7b23c35ef069.getSource(),
                                                StringArgumentType.getString(arg0_m14ee7b23c35ef069, "objective"),
                                                ObjectiveCriteriaArgument.getCriteria(arg0_m14ee7b23c35ef069, "criteria"),
                                                ComponentArgument.getComponent(arg0_m14ee7b23c35ef069, "displayName")
                                             )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("modify")
                        .then(
                           Commands.argument("objective", ObjectiveArgument.objective())
                              .then(
                                 Commands.literal("displayname")
                                    .then(
                                       Commands.argument("displayName", ComponentArgument.textComponent(arg1_m65bd319f072e45f8))
                                          .executes(
                                             arg0_m41e00f7be2274f18 -> setDisplayName(
                                                arg0_m41e00f7be2274f18.getSource(),
                                                ObjectiveArgument.getObjective(arg0_m41e00f7be2274f18, "objective"),
                                                ComponentArgument.getComponent(arg0_m41e00f7be2274f18, "displayName")
                                             )
                                          )
                                    )
                              )
                              .then(createRenderTypeModify())
                              .then(
                                 Commands.literal("displayautoupdate")
                                    .then(
                                       Commands.argument("value", BoolArgumentType.bool())
                                          .executes(
                                             arg0_m63c2d8373272e7e4 -> setDisplayAutoUpdate(
                                                arg0_m63c2d8373272e7e4.getSource(),
                                                ObjectiveArgument.getObjective(arg0_m63c2d8373272e7e4, "objective"),
                                                BoolArgumentType.getBool(arg0_m63c2d8373272e7e4, "value")
                                             )
                                          )
                                    )
                              )
                              .then(
                                 addNumberFormats(
                                    arg1_m65bd319f072e45f8,
                                    Commands.literal("numberformat"),
                                    (arg0_mfe0e1bd15114e93f, arg1_mfe0e1bd15114e93f) -> setObjectiveFormat(
                                       arg0_mfe0e1bd15114e93f.getSource(),
                                       ObjectiveArgument.getObjective(arg0_mfe0e1bd15114e93f, "objective"),
                                       arg1_mfe0e1bd15114e93f
                                    )
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("remove")
                        .then(
                           Commands.argument("objective", ObjectiveArgument.objective())
                              .executes(
                                 arg0_mfc59e1b508a2598b -> removeObjective(
                                    arg0_mfc59e1b508a2598b.getSource(), ObjectiveArgument.getObjective(arg0_mfc59e1b508a2598b, "objective")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("setdisplay")
                        .then(
                           Commands.argument("slot", ScoreboardSlotArgument.displaySlot())
                              .executes(
                                 arg0_mf4b3661022bb5589 -> clearDisplaySlot(
                                    arg0_mf4b3661022bb5589.getSource(), ScoreboardSlotArgument.getDisplaySlot(arg0_mf4b3661022bb5589, "slot")
                                 )
                              )
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .executes(
                                       arg0_m8beef7e13ca415bb -> setDisplaySlot(
                                          arg0_m8beef7e13ca415bb.getSource(),
                                          ScoreboardSlotArgument.getDisplaySlot(arg0_m8beef7e13ca415bb, "slot"),
                                          ObjectiveArgument.getObjective(arg0_m8beef7e13ca415bb, "objective")
                                       )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("players")
                  .then(
                     Commands.literal("list")
                        .executes(arg0_md0b246dd09b18bbb -> listTrackedPlayers(arg0_md0b246dd09b18bbb.getSource()))
                        .then(
                           Commands.argument("target", ScoreHolderArgument.scoreHolder())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .executes(
                                 arg0_m025b376872e6b430 -> listTrackedPlayerScores(
                                    arg0_m025b376872e6b430.getSource(), ScoreHolderArgument.getName(arg0_m025b376872e6b430, "target")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("set")
                        .then(
                           Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .then(
                                       Commands.argument("score", IntegerArgumentType.integer())
                                          .executes(
                                             arg0_m7f8efa44abdb6d50 -> setScore(
                                                arg0_m7f8efa44abdb6d50.getSource(),
                                                ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m7f8efa44abdb6d50, "targets"),
                                                ObjectiveArgument.getWritableObjective(arg0_m7f8efa44abdb6d50, "objective"),
                                                IntegerArgumentType.getInteger(arg0_m7f8efa44abdb6d50, "score")
                                             )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("get")
                        .then(
                           Commands.argument("target", ScoreHolderArgument.scoreHolder())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .executes(
                                       arg0_m510e4ca2e594e3c5 -> getScore(
                                          arg0_m510e4ca2e594e3c5.getSource(),
                                          ScoreHolderArgument.getName(arg0_m510e4ca2e594e3c5, "target"),
                                          ObjectiveArgument.getObjective(arg0_m510e4ca2e594e3c5, "objective")
                                       )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("add")
                        .then(
                           Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .then(
                                       Commands.argument("score", IntegerArgumentType.integer(0))
                                          .executes(
                                             arg0_m47757f719d61767c -> addScore(
                                                arg0_m47757f719d61767c.getSource(),
                                                ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m47757f719d61767c, "targets"),
                                                ObjectiveArgument.getWritableObjective(arg0_m47757f719d61767c, "objective"),
                                                IntegerArgumentType.getInteger(arg0_m47757f719d61767c, "score")
                                             )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("remove")
                        .then(
                           Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .then(
                                       Commands.argument("score", IntegerArgumentType.integer(0))
                                          .executes(
                                             arg0_m3eff5141442e2c67 -> removeScore(
                                                arg0_m3eff5141442e2c67.getSource(),
                                                ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m3eff5141442e2c67, "targets"),
                                                ObjectiveArgument.getWritableObjective(arg0_m3eff5141442e2c67, "objective"),
                                                IntegerArgumentType.getInteger(arg0_m3eff5141442e2c67, "score")
                                             )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("reset")
                        .then(
                           Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .executes(
                                 arg0_m7dd2c2ef5847a519 -> resetScores(
                                    arg0_m7dd2c2ef5847a519.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m7dd2c2ef5847a519, "targets")
                                 )
                              )
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .executes(
                                       arg0_m8353f9239cc02056 -> resetScore(
                                          arg0_m8353f9239cc02056.getSource(),
                                          ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m8353f9239cc02056, "targets"),
                                          ObjectiveArgument.getObjective(arg0_m8353f9239cc02056, "objective")
                                       )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("enable")
                        .then(
                           Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .then(
                                 Commands.argument("objective", ObjectiveArgument.objective())
                                    .suggests(
                                       (arg0_m1096fb13c3716cd7, arg1_m1096fb13c3716cd7) -> suggestTriggers(
                                          arg0_m1096fb13c3716cd7.getSource(),
                                          ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m1096fb13c3716cd7, "targets"),
                                          arg1_m1096fb13c3716cd7
                                       )
                                    )
                                    .executes(
                                       arg0_mba1a7b5b7ed2f526 -> enableTrigger(
                                          arg0_mba1a7b5b7ed2f526.getSource(),
                                          ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_mba1a7b5b7ed2f526, "targets"),
                                          ObjectiveArgument.getObjective(arg0_mba1a7b5b7ed2f526, "objective")
                                       )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("display")
                        .then(
                           Commands.literal("name")
                              .then(
                                 Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                    .then(
                                       Commands.argument("objective", ObjectiveArgument.objective())
                                          .then(
                                             Commands.argument("name", ComponentArgument.textComponent(arg1_m65bd319f072e45f8))
                                                .executes(
                                                   arg0_md34efa231b0ceb94 -> setScoreDisplay(
                                                      arg0_md34efa231b0ceb94.getSource(),
                                                      ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_md34efa231b0ceb94, "targets"),
                                                      ObjectiveArgument.getObjective(arg0_md34efa231b0ceb94, "objective"),
                                                      ComponentArgument.getComponent(arg0_md34efa231b0ceb94, "name")
                                                   )
                                                )
                                          )
                                          .executes(
                                             arg0_mec6ad501c86916f8 -> setScoreDisplay(
                                                arg0_mec6ad501c86916f8.getSource(),
                                                ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_mec6ad501c86916f8, "targets"),
                                                ObjectiveArgument.getObjective(arg0_mec6ad501c86916f8, "objective"),
                                                null
                                             )
                                          )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("numberformat")
                              .then(
                                 Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                    .then(
                                       addNumberFormats(
                                          arg1_m65bd319f072e45f8,
                                          Commands.argument("objective", ObjectiveArgument.objective()),
                                          (arg0_mb7fe9c47ba074fa9, arg1_mb7fe9c47ba074fa9) -> setScoreNumberFormat(
                                             arg0_mb7fe9c47ba074fa9.getSource(),
                                             ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_mb7fe9c47ba074fa9, "targets"),
                                             ObjectiveArgument.getObjective(arg0_mb7fe9c47ba074fa9, "objective"),
                                             arg1_mb7fe9c47ba074fa9
                                          )
                                       )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("operation")
                        .then(
                           Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                              .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                              .then(
                                 Commands.argument("targetObjective", ObjectiveArgument.objective())
                                    .then(
                                       Commands.argument("operation", OperationArgument.operation())
                                          .then(
                                             Commands.argument("source", ScoreHolderArgument.scoreHolders())
                                                .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                .then(
                                                   Commands.argument("sourceObjective", ObjectiveArgument.objective())
                                                      .executes(
                                                         arg0_m58705e22dd7d43ac -> performOperation(
                                                            arg0_m58705e22dd7d43ac.getSource(),
                                                            ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m58705e22dd7d43ac, "targets"),
                                                            ObjectiveArgument.getWritableObjective(arg0_m58705e22dd7d43ac, "targetObjective"),
                                                            OperationArgument.getOperation(arg0_m58705e22dd7d43ac, "operation"),
                                                            ScoreHolderArgument.getNamesWithDefaultWildcard(arg0_m58705e22dd7d43ac, "source"),
                                                            ObjectiveArgument.getObjective(arg0_m58705e22dd7d43ac, "sourceObjective")
                                                         )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static int setScoreDisplay(
      CommandSourceStack arg0_ma6c74480e8c6a3bb,
      Collection<ScoreHolder> arg1_ma6c74480e8c6a3bb,
      Objective arg2_ma6c74480e8c6a3bb,
      @Nullable Component arg3_ma6c74480e8c6a3bb
   ) {
      Scoreboard local4_1_ma6c74480e8c6a3bb = arg0_ma6c74480e8c6a3bb.getServer().getScoreboard();

      for (ScoreHolder local6_3_ma6c74480e8c6a3bb : arg1_ma6c74480e8c6a3bb) {
         local4_1_ma6c74480e8c6a3bb.getOrCreatePlayerScore(local6_3_ma6c74480e8c6a3bb, arg2_ma6c74480e8c6a3bb).display(arg3_ma6c74480e8c6a3bb);
      }

      if (arg3_ma6c74480e8c6a3bb == null) {
         if (arg1_ma6c74480e8c6a3bb.size() == 1) {
            arg0_ma6c74480e8c6a3bb.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.players.display.name.clear.success.single",
                  getFirstTargetName(arg1_ma6c74480e8c6a3bb),
                  arg2_ma6c74480e8c6a3bb.getFormattedDisplayName()
               ),
               true
            );
         } else {
            arg0_ma6c74480e8c6a3bb.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.players.display.name.clear.success.multiple",
                  arg1_ma6c74480e8c6a3bb.size(),
                  arg2_ma6c74480e8c6a3bb.getFormattedDisplayName()
               ),
               true
            );
         }
      } else if (arg1_ma6c74480e8c6a3bb.size() == 1) {
         arg0_ma6c74480e8c6a3bb.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.display.name.set.success.single",
               arg3_ma6c74480e8c6a3bb,
               getFirstTargetName(arg1_ma6c74480e8c6a3bb),
               arg2_ma6c74480e8c6a3bb.getFormattedDisplayName()
            ),
            true
         );
      } else {
         arg0_ma6c74480e8c6a3bb.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.display.name.set.success.multiple",
               arg3_ma6c74480e8c6a3bb,
               arg1_ma6c74480e8c6a3bb.size(),
               arg2_ma6c74480e8c6a3bb.getFormattedDisplayName()
            ),
            true
         );
      }

      return arg1_ma6c74480e8c6a3bb.size();
   }

   private static int resetScores(CommandSourceStack arg0_m41b22fbab836cc85, Collection<ScoreHolder> arg1_m41b22fbab836cc85) {
      Scoreboard local2_1_m41b22fbab836cc85 = arg0_m41b22fbab836cc85.getServer().getScoreboard();

      for (ScoreHolder local4_3_m41b22fbab836cc85 : arg1_m41b22fbab836cc85) {
         local2_1_m41b22fbab836cc85.resetAllPlayerScores(local4_3_m41b22fbab836cc85);
      }

      if (arg1_m41b22fbab836cc85.size() == 1) {
         arg0_m41b22fbab836cc85.sendSuccess(
            () -> Component.translatable("commands.scoreboard.players.reset.all.single", getFirstTargetName(arg1_m41b22fbab836cc85)), true
         );
      } else {
         arg0_m41b22fbab836cc85.sendSuccess(() -> Component.translatable("commands.scoreboard.players.reset.all.multiple", arg1_m41b22fbab836cc85.size()), true);
      }

      return arg1_m41b22fbab836cc85.size();
   }

   private static int removeScore(
      CommandSourceStack arg0_m1131e74699599ce5, Collection<ScoreHolder> arg1_m1131e74699599ce5, Objective arg2_m1131e74699599ce5, int arg3_m1131e74699599ce5
   ) {
      Scoreboard local4_1_m1131e74699599ce5 = arg0_m1131e74699599ce5.getServer().getScoreboard();
      int local5_2_m1131e74699599ce5 = 0;

      for (ScoreHolder local7_4_m1131e74699599ce5 : arg1_m1131e74699599ce5) {
         ScoreAccess local8_5_m1131e74699599ce5 = local4_1_m1131e74699599ce5.getOrCreatePlayerScore(local7_4_m1131e74699599ce5, arg2_m1131e74699599ce5);
         local8_5_m1131e74699599ce5.set(local8_5_m1131e74699599ce5.get() - arg3_m1131e74699599ce5);
         local5_2_m1131e74699599ce5 += local8_5_m1131e74699599ce5.get();
      }

      if (arg1_m1131e74699599ce5.size() == 1) {
         int local6_8_m1131e74699599ce5 = local5_2_m1131e74699599ce5;
         arg0_m1131e74699599ce5.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.remove.success.single",
               arg3_m1131e74699599ce5,
               arg2_m1131e74699599ce5.getFormattedDisplayName(),
               getFirstTargetName(arg1_m1131e74699599ce5),
               local6_8_m1131e74699599ce5
            ),
            true
         );
      } else {
         arg0_m1131e74699599ce5.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.remove.success.multiple",
               arg3_m1131e74699599ce5,
               arg2_m1131e74699599ce5.getFormattedDisplayName(),
               arg1_m1131e74699599ce5.size()
            ),
            true
         );
      }

      return local5_2_m1131e74699599ce5;
   }

   private static int setScore(
      CommandSourceStack arg0_mb012d010c6911dd4, Collection<ScoreHolder> arg1_mb012d010c6911dd4, Objective arg2_mb012d010c6911dd4, int arg3_mb012d010c6911dd4
   ) {
      Scoreboard local4_1_mb012d010c6911dd4 = arg0_mb012d010c6911dd4.getServer().getScoreboard();

      for (ScoreHolder local6_3_mb012d010c6911dd4 : arg1_mb012d010c6911dd4) {
         local4_1_mb012d010c6911dd4.getOrCreatePlayerScore(local6_3_mb012d010c6911dd4, arg2_mb012d010c6911dd4).set(arg3_mb012d010c6911dd4);
      }

      if (arg1_mb012d010c6911dd4.size() == 1) {
         arg0_mb012d010c6911dd4.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.set.success.single",
               arg2_mb012d010c6911dd4.getFormattedDisplayName(),
               getFirstTargetName(arg1_mb012d010c6911dd4),
               arg3_mb012d010c6911dd4
            ),
            true
         );
      } else {
         arg0_mb012d010c6911dd4.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.set.success.multiple",
               arg2_mb012d010c6911dd4.getFormattedDisplayName(),
               arg1_mb012d010c6911dd4.size(),
               arg3_mb012d010c6911dd4
            ),
            true
         );
      }

      return arg3_mb012d010c6911dd4 * arg1_mb012d010c6911dd4.size();
   }

   private static LiteralArgumentBuilder<CommandSourceStack> createRenderTypeModify() {
      LiteralArgumentBuilder<CommandSourceStack> local0_0_m42168f74deeb069d = Commands.literal("rendertype");

      for (ObjectiveCriteria.RenderType local4_2_m42168f74deeb069d : ObjectiveCriteria.RenderType.values()) {
         local0_0_m42168f74deeb069d.then(
            Commands.literal(local4_2_m42168f74deeb069d.getId())
               .executes(
                  arg1_m1be835e834f83002 -> setRenderType(
                     arg1_m1be835e834f83002.getSource(), ObjectiveArgument.getObjective(arg1_m1be835e834f83002, "objective"), local4_2_m42168f74deeb069d
                  )
               )
         );
      }

      return local0_0_m42168f74deeb069d;
   }

   private static int getScore(CommandSourceStack arg0_m34223e11afdd3a69, ScoreHolder arg1_m34223e11afdd3a69, Objective arg2_m34223e11afdd3a69) throws CommandSyntaxException {
      Scoreboard local3_1_m34223e11afdd3a69 = arg0_m34223e11afdd3a69.getServer().getScoreboard();
      ReadOnlyScoreInfo local4_2_m34223e11afdd3a69 = local3_1_m34223e11afdd3a69.getPlayerScoreInfo(arg1_m34223e11afdd3a69, arg2_m34223e11afdd3a69);
      if (local4_2_m34223e11afdd3a69 == null) {
         throw ERROR_NO_VALUE.create(arg2_m34223e11afdd3a69.getName(), arg1_m34223e11afdd3a69.getFeedbackDisplayName());
      }

      arg0_m34223e11afdd3a69.sendSuccess(
         () -> Component.translatable(
            "commands.scoreboard.players.get.success",
            arg1_m34223e11afdd3a69.getFeedbackDisplayName(),
            local4_2_m34223e11afdd3a69.value(),
            arg2_m34223e11afdd3a69.getFormattedDisplayName()
         ),
         false
      );
      return local4_2_m34223e11afdd3a69.value();
   }

   private static int setDisplayAutoUpdate(CommandSourceStack arg0_m1772f01b07e418a8, Objective arg1_m1772f01b07e418a8, boolean arg2_m1772f01b07e418a8) {
      if (arg1_m1772f01b07e418a8.displayAutoUpdate() != arg2_m1772f01b07e418a8) {
         arg1_m1772f01b07e418a8.setDisplayAutoUpdate(arg2_m1772f01b07e418a8);
         if (arg2_m1772f01b07e418a8) {
            arg0_m1772f01b07e418a8.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.objectives.modify.displayAutoUpdate.enable",
                  arg1_m1772f01b07e418a8.getName(),
                  arg1_m1772f01b07e418a8.getFormattedDisplayName()
               ),
               true
            );
         } else {
            arg0_m1772f01b07e418a8.sendSuccess(
               () -> Component.translatable(
                  "commands.scoreboard.objectives.modify.displayAutoUpdate.disable",
                  arg1_m1772f01b07e418a8.getName(),
                  arg1_m1772f01b07e418a8.getFormattedDisplayName()
               ),
               true
            );
         }
      }

      return 0;
   }

   private static int removeObjective(CommandSourceStack arg0_m3378e1118f94e0c2, Objective arg1_m3378e1118f94e0c2) {
      Scoreboard local2_1_m3378e1118f94e0c2 = arg0_m3378e1118f94e0c2.getServer().getScoreboard();
      local2_1_m3378e1118f94e0c2.removeObjective(arg1_m3378e1118f94e0c2);
      arg0_m3378e1118f94e0c2.sendSuccess(
         () -> Component.translatable("commands.scoreboard.objectives.remove.success", arg1_m3378e1118f94e0c2.getFormattedDisplayName()), true
      );
      return local2_1_m3378e1118f94e0c2.getObjectives().size();
   }

   private static int setDisplayName(CommandSourceStack arg0_md8d58614bf8f2975, Objective arg1_md8d58614bf8f2975, Component arg2_md8d58614bf8f2975) {
      if (!arg1_md8d58614bf8f2975.getDisplayName().equals(arg2_md8d58614bf8f2975)) {
         arg1_md8d58614bf8f2975.setDisplayName(arg2_md8d58614bf8f2975);
         arg0_md8d58614bf8f2975.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.objectives.modify.displayname", arg1_md8d58614bf8f2975.getName(), arg1_md8d58614bf8f2975.getFormattedDisplayName()
            ),
            true
         );
      }

      return 0;
   }

   private static int resetScore(CommandSourceStack arg0_m367e52aa1e3a0033, Collection<ScoreHolder> arg1_m367e52aa1e3a0033, Objective arg2_m367e52aa1e3a0033) {
      Scoreboard local3_1_m367e52aa1e3a0033 = arg0_m367e52aa1e3a0033.getServer().getScoreboard();

      for (ScoreHolder local5_3_m367e52aa1e3a0033 : arg1_m367e52aa1e3a0033) {
         local3_1_m367e52aa1e3a0033.resetSinglePlayerScore(local5_3_m367e52aa1e3a0033, arg2_m367e52aa1e3a0033);
      }

      if (arg1_m367e52aa1e3a0033.size() == 1) {
         arg0_m367e52aa1e3a0033.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.reset.specific.single",
               arg2_m367e52aa1e3a0033.getFormattedDisplayName(),
               getFirstTargetName(arg1_m367e52aa1e3a0033)
            ),
            true
         );
      } else {
         arg0_m367e52aa1e3a0033.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.reset.specific.multiple", arg2_m367e52aa1e3a0033.getFormattedDisplayName(), arg1_m367e52aa1e3a0033.size()
            ),
            true
         );
      }

      return arg1_m367e52aa1e3a0033.size();
   }

   private static int performOperation(
      CommandSourceStack arg0_m8907c50eecc23f69,
      Collection<ScoreHolder> arg1_m8907c50eecc23f69,
      Objective arg2_m8907c50eecc23f69,
      OperationArgument.Operation arg3_m8907c50eecc23f69,
      Collection<ScoreHolder> arg4_m8907c50eecc23f69,
      Objective arg5_m8907c50eecc23f69
   ) throws CommandSyntaxException {
      Scoreboard local6_1_m8907c50eecc23f69 = arg0_m8907c50eecc23f69.getServer().getScoreboard();
      int local7_2_m8907c50eecc23f69 = 0;

      for (ScoreHolder local9_4_m8907c50eecc23f69 : arg1_m8907c50eecc23f69) {
         ScoreAccess local10_5_m8907c50eecc23f69 = local6_1_m8907c50eecc23f69.getOrCreatePlayerScore(local9_4_m8907c50eecc23f69, arg2_m8907c50eecc23f69);

         for (ScoreHolder local12_7_m8907c50eecc23f69 : arg4_m8907c50eecc23f69) {
            ScoreAccess local13_8_m8907c50eecc23f69 = local6_1_m8907c50eecc23f69.getOrCreatePlayerScore(local12_7_m8907c50eecc23f69, arg5_m8907c50eecc23f69);
            arg3_m8907c50eecc23f69.apply(local10_5_m8907c50eecc23f69, local13_8_m8907c50eecc23f69);
         }

         local7_2_m8907c50eecc23f69 += local10_5_m8907c50eecc23f69.get();
      }

      if (arg1_m8907c50eecc23f69.size() == 1) {
         int local8_13_m8907c50eecc23f69 = local7_2_m8907c50eecc23f69;
         arg0_m8907c50eecc23f69.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.operation.success.single",
               arg2_m8907c50eecc23f69.getFormattedDisplayName(),
               getFirstTargetName(arg1_m8907c50eecc23f69),
               local8_13_m8907c50eecc23f69
            ),
            true
         );
      } else {
         arg0_m8907c50eecc23f69.sendSuccess(
            () -> Component.translatable(
               "commands.scoreboard.players.operation.success.multiple", arg2_m8907c50eecc23f69.getFormattedDisplayName(), arg1_m8907c50eecc23f69.size()
            ),
            true
         );
      }

      return local7_2_m8907c50eecc23f69;
   }

   @FunctionalInterface
   public interface NumberFormatCommandExecutor {
      int run(CommandContext<CommandSourceStack> var1, @Nullable NumberFormat var2) throws CommandSyntaxException;
   }
}
