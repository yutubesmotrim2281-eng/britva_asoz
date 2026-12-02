package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class TriggerCommand {
   private static final SimpleCommandExceptionType ERROR_NOT_PRIMED = new SimpleCommandExceptionType(Component.translatable("commands.trigger.failed.unprimed"));
   private static final SimpleCommandExceptionType ERROR_INVALID_OBJECTIVE = new SimpleCommandExceptionType(
      Component.translatable("commands.trigger.failed.invalid")
   );

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m569408623c571589) {
      arg0_m569408623c571589.register(
         Commands.literal("trigger")
            .then(
               Commands.argument("objective", ObjectiveArgument.objective())
                  .suggests((arg0_md211495d132e816e, arg1_md211495d132e816e) -> suggestObjectives(arg0_md211495d132e816e.getSource(), arg1_md211495d132e816e))
                  .executes(
                     arg0_mce0fef2c15a75fcb -> simpleTrigger(
                        arg0_mce0fef2c15a75fcb.getSource(),
                        arg0_mce0fef2c15a75fcb.getSource().getPlayerOrException(),
                        ObjectiveArgument.getObjective(arg0_mce0fef2c15a75fcb, "objective")
                     )
                  )
                  .then(
                     Commands.literal("add")
                        .then(
                           Commands.argument("value", IntegerArgumentType.integer())
                              .executes(
                                 arg0_m3d7879688cee6408 -> addValue(
                                    arg0_m3d7879688cee6408.getSource(),
                                    arg0_m3d7879688cee6408.getSource().getPlayerOrException(),
                                    ObjectiveArgument.getObjective(arg0_m3d7879688cee6408, "objective"),
                                    IntegerArgumentType.getInteger(arg0_m3d7879688cee6408, "value")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("set")
                        .then(
                           Commands.argument("value", IntegerArgumentType.integer())
                              .executes(
                                 arg0_m44bd49b2daca8a76 -> setValue(
                                    arg0_m44bd49b2daca8a76.getSource(),
                                    arg0_m44bd49b2daca8a76.getSource().getPlayerOrException(),
                                    ObjectiveArgument.getObjective(arg0_m44bd49b2daca8a76, "objective"),
                                    IntegerArgumentType.getInteger(arg0_m44bd49b2daca8a76, "value")
                                 )
                              )
                        )
                  )
            )
      );
   }

   private static int setValue(
      CommandSourceStack arg0_mb8048d3ea77dabb6, ServerPlayer arg1_mb8048d3ea77dabb6, Objective arg2_mb8048d3ea77dabb6, int arg3_mb8048d3ea77dabb6
   ) throws CommandSyntaxException {
      ScoreAccess local4_1_mb8048d3ea77dabb6 = getScore(arg0_mb8048d3ea77dabb6.getServer().getScoreboard(), arg1_mb8048d3ea77dabb6, arg2_mb8048d3ea77dabb6);
      local4_1_mb8048d3ea77dabb6.set(arg3_mb8048d3ea77dabb6);
      arg0_mb8048d3ea77dabb6.sendSuccess(
         () -> Component.translatable("commands.trigger.set.success", arg2_mb8048d3ea77dabb6.getFormattedDisplayName(), arg3_mb8048d3ea77dabb6), true
      );
      return arg3_mb8048d3ea77dabb6;
   }

   private static ScoreAccess getScore(Scoreboard arg0_ma51c83dce376a9c8, ScoreHolder arg1_ma51c83dce376a9c8, Objective arg2_ma51c83dce376a9c8) throws CommandSyntaxException {
      if (arg2_ma51c83dce376a9c8.getCriteria() != ObjectiveCriteria.TRIGGER) {
         throw ERROR_INVALID_OBJECTIVE.create();
      } else {
         ReadOnlyScoreInfo local3_2_ma51c83dce376a9c8 = arg0_ma51c83dce376a9c8.getPlayerScoreInfo(arg1_ma51c83dce376a9c8, arg2_ma51c83dce376a9c8);
         if (local3_2_ma51c83dce376a9c8 != null && !local3_2_ma51c83dce376a9c8.isLocked()) {
            ScoreAccess local4_3_ma51c83dce376a9c8 = arg0_ma51c83dce376a9c8.getOrCreatePlayerScore(arg1_ma51c83dce376a9c8, arg2_ma51c83dce376a9c8);
            local4_3_ma51c83dce376a9c8.lock();
            return local4_3_ma51c83dce376a9c8;
         } else {
            throw ERROR_NOT_PRIMED.create();
         }
      }
   }

   private static int simpleTrigger(CommandSourceStack arg0_m750e7fe81cbf5c50, ServerPlayer arg1_m750e7fe81cbf5c50, Objective arg2_m750e7fe81cbf5c50) throws CommandSyntaxException {
      ScoreAccess local3_1_m750e7fe81cbf5c50 = getScore(arg0_m750e7fe81cbf5c50.getServer().getScoreboard(), arg1_m750e7fe81cbf5c50, arg2_m750e7fe81cbf5c50);
      int local4_2_m750e7fe81cbf5c50 = local3_1_m750e7fe81cbf5c50.add(1);
      arg0_m750e7fe81cbf5c50.sendSuccess(
         () -> Component.translatable("commands.trigger.simple.success", arg2_m750e7fe81cbf5c50.getFormattedDisplayName()), true
      );
      return local4_2_m750e7fe81cbf5c50;
   }

   private static int addValue(
      CommandSourceStack arg0_mad1cc566254df08f, ServerPlayer arg1_mad1cc566254df08f, Objective arg2_mad1cc566254df08f, int arg3_mad1cc566254df08f
   ) throws CommandSyntaxException {
      ScoreAccess local4_1_mad1cc566254df08f = getScore(arg0_mad1cc566254df08f.getServer().getScoreboard(), arg1_mad1cc566254df08f, arg2_mad1cc566254df08f);
      int local5_2_mad1cc566254df08f = local4_1_mad1cc566254df08f.add(arg3_mad1cc566254df08f);
      arg0_mad1cc566254df08f.sendSuccess(
         () -> Component.translatable("commands.trigger.add.success", arg2_mad1cc566254df08f.getFormattedDisplayName(), arg3_mad1cc566254df08f), true
      );
      return local5_2_mad1cc566254df08f;
   }

   public static CompletableFuture<Suggestions> suggestObjectives(CommandSourceStack arg0_m4c0675a41c8434f0, SuggestionsBuilder arg1_m4c0675a41c8434f0) {
      ScoreHolder local2_1_m4c0675a41c8434f0 = arg0_m4c0675a41c8434f0.getEntity();
      List<String> local3_2_m4c0675a41c8434f0 = Lists.newArrayList();
      if (local2_1_m4c0675a41c8434f0 != null) {
         Scoreboard local4_3_m4c0675a41c8434f0 = arg0_m4c0675a41c8434f0.getServer().getScoreboard();

         for (Objective local6_5_m4c0675a41c8434f0 : local4_3_m4c0675a41c8434f0.getObjectives()) {
            if (local6_5_m4c0675a41c8434f0.getCriteria() == ObjectiveCriteria.TRIGGER) {
               ReadOnlyScoreInfo local7_6_m4c0675a41c8434f0 = local4_3_m4c0675a41c8434f0.getPlayerScoreInfo(
                  local2_1_m4c0675a41c8434f0, local6_5_m4c0675a41c8434f0
               );
               if (local7_6_m4c0675a41c8434f0 != null && !local7_6_m4c0675a41c8434f0.isLocked()) {
                  local3_2_m4c0675a41c8434f0.add(local6_5_m4c0675a41c8434f0.getName());
               }
            }
         }
      }

      return SharedSuggestionProvider.suggest(local3_2_m4c0675a41c8434f0, arg1_m4c0675a41c8434f0);
   }
}
