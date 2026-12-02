package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomSequences;

public class RandomCommand {
   private static final SimpleCommandExceptionType ERROR_RANGE_TOO_LARGE = new SimpleCommandExceptionType(
      Component.translatable("commands.random.error.range_too_large")
   );
   private static final SimpleCommandExceptionType ERROR_RANGE_TOO_SMALL = new SimpleCommandExceptionType(
      Component.translatable("commands.random.error.range_too_small")
   );

   private static int resetSequence(CommandSourceStack arg0_m27d99aed325e11cd, ResourceLocation arg1_m27d99aed325e11cd) throws CommandSyntaxException {
      arg0_m27d99aed325e11cd.getLevel().getRandomSequences().reset(arg1_m27d99aed325e11cd);
      arg0_m27d99aed325e11cd.sendSuccess(() -> Component.translatable("commands.random.reset.success", Component.translationArg(arg1_m27d99aed325e11cd)), false);
      return 1;
   }

   private static int resetAllSequencesAndSetNewDefaults(
      CommandSourceStack arg0_m8c3b557dae4b77cc, int arg1_m8c3b557dae4b77cc, boolean arg2_m8c3b557dae4b77cc, boolean arg3_m8c3b557dae4b77cc
   ) {
      RandomSequences local4_1_m8c3b557dae4b77cc = arg0_m8c3b557dae4b77cc.getLevel().getRandomSequences();
      local4_1_m8c3b557dae4b77cc.setSeedDefaults(arg1_m8c3b557dae4b77cc, arg2_m8c3b557dae4b77cc, arg3_m8c3b557dae4b77cc);
      int local5_2_m8c3b557dae4b77cc = local4_1_m8c3b557dae4b77cc.clear();
      arg0_m8c3b557dae4b77cc.sendSuccess(() -> Component.translatable("commands.random.reset.all.success", local5_2_m8c3b557dae4b77cc), false);
      return local5_2_m8c3b557dae4b77cc;
   }

   private static int randomSample(
      CommandSourceStack arg0_m24cf33e581a756ed,
      MinMaxBounds.Ints arg1_m24cf33e581a756ed,
      @Nullable ResourceLocation arg2_m24cf33e581a756ed,
      boolean arg3_m24cf33e581a756ed
   ) throws CommandSyntaxException {
      RandomSource local4_1_m24cf33e581a756ed;
      if (arg2_m24cf33e581a756ed != null) {
         local4_1_m24cf33e581a756ed = arg0_m24cf33e581a756ed.getLevel().getRandomSequence(arg2_m24cf33e581a756ed);
      } else {
         local4_1_m24cf33e581a756ed = arg0_m24cf33e581a756ed.getLevel().getRandom();
      }

      int local5_4_m24cf33e581a756ed = arg1_m24cf33e581a756ed.min().orElse(Integer.MIN_VALUE);
      int local6_5_m24cf33e581a756ed = arg1_m24cf33e581a756ed.max().orElse(Integer.MAX_VALUE);
      long local7_6_m24cf33e581a756ed = (long)local6_5_m24cf33e581a756ed - local5_4_m24cf33e581a756ed;
      if (local7_6_m24cf33e581a756ed == 0L) {
         throw ERROR_RANGE_TOO_SMALL.create();
      }

      if (local7_6_m24cf33e581a756ed >= 2147483647L) {
         throw ERROR_RANGE_TOO_LARGE.create();
      }

      int local9_9_m24cf33e581a756ed = Mth.randomBetweenInclusive(local4_1_m24cf33e581a756ed, local5_4_m24cf33e581a756ed, local6_5_m24cf33e581a756ed);
      if (arg3_m24cf33e581a756ed) {
         arg0_m24cf33e581a756ed.getServer()
            .getPlayerList()
            .broadcastSystemMessage(
               Component.translatable(
                  "commands.random.roll",
                  arg0_m24cf33e581a756ed.getDisplayName(),
                  local9_9_m24cf33e581a756ed,
                  local5_4_m24cf33e581a756ed,
                  local6_5_m24cf33e581a756ed
               ),
               false
            );
      } else {
         arg0_m24cf33e581a756ed.sendSuccess(() -> Component.translatable("commands.random.sample.success", local9_9_m24cf33e581a756ed), false);
      }

      return local9_9_m24cf33e581a756ed;
   }

   private static int resetAllSequences(CommandSourceStack arg0_mec2083be01138a46) {
      int local1_1_mec2083be01138a46 = arg0_mec2083be01138a46.getLevel().getRandomSequences().clear();
      arg0_mec2083be01138a46.sendSuccess(() -> Component.translatable("commands.random.reset.all.success", local1_1_mec2083be01138a46), false);
      return local1_1_mec2083be01138a46;
   }

   private static LiteralArgumentBuilder<CommandSourceStack> drawRandomValueTree(String arg0_mbb86fca0c245dd1d, boolean arg1_mbb86fca0c245dd1d) {
      return Commands.literal(arg0_mbb86fca0c245dd1d)
         .then(
            Commands.argument("range", RangeArgument.intRange())
               .executes(
                  arg1_mef7fdc3b9e235748 -> randomSample(
                     arg1_mef7fdc3b9e235748.getSource(), RangeArgument.Ints.getRange(arg1_mef7fdc3b9e235748, "range"), null, arg1_mbb86fca0c245dd1d
                  )
               )
               .then(
                  Commands.argument("sequence", ResourceLocationArgument.id())
                     .suggests(RandomCommand::suggestRandomSequence)
                     .requires(arg0_m1ba1cdaa56b31bff -> arg0_m1ba1cdaa56b31bff.hasPermission(2))
                     .executes(
                        arg1_m17879543032fe6e6 -> randomSample(
                           arg1_m17879543032fe6e6.getSource(),
                           RangeArgument.Ints.getRange(arg1_m17879543032fe6e6, "range"),
                           ResourceLocationArgument.getId(arg1_m17879543032fe6e6, "sequence"),
                           arg1_mbb86fca0c245dd1d
                        )
                     )
               )
         );
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m074078b7909f40db) {
      arg0_m074078b7909f40db.register(
         Commands.literal("random")
            .then(drawRandomValueTree("value", false))
            .then(drawRandomValueTree("roll", true))
            .then(
               Commands.literal("reset")
                  .requires(arg0_m1566df37f9369368 -> arg0_m1566df37f9369368.hasPermission(2))
                  .then(
                     Commands.literal("*")
                        .executes(arg0_mb62847086d455442 -> resetAllSequences(arg0_mb62847086d455442.getSource()))
                        .then(
                           Commands.argument("seed", IntegerArgumentType.integer())
                              .executes(
                                 arg0_mbf3ad6246869f4d1 -> resetAllSequencesAndSetNewDefaults(
                                    arg0_mbf3ad6246869f4d1.getSource(), IntegerArgumentType.getInteger(arg0_mbf3ad6246869f4d1, "seed"), true, true
                                 )
                              )
                              .then(
                                 Commands.argument("includeWorldSeed", BoolArgumentType.bool())
                                    .executes(
                                       arg0_m536a1c173fa9a9bc -> resetAllSequencesAndSetNewDefaults(
                                          arg0_m536a1c173fa9a9bc.getSource(),
                                          IntegerArgumentType.getInteger(arg0_m536a1c173fa9a9bc, "seed"),
                                          BoolArgumentType.getBool(arg0_m536a1c173fa9a9bc, "includeWorldSeed"),
                                          true
                                       )
                                    )
                                    .then(
                                       Commands.argument("includeSequenceId", BoolArgumentType.bool())
                                          .executes(
                                             arg0_mb20170f3bc9b00fa -> resetAllSequencesAndSetNewDefaults(
                                                arg0_mb20170f3bc9b00fa.getSource(),
                                                IntegerArgumentType.getInteger(arg0_mb20170f3bc9b00fa, "seed"),
                                                BoolArgumentType.getBool(arg0_mb20170f3bc9b00fa, "includeWorldSeed"),
                                                BoolArgumentType.getBool(arg0_mb20170f3bc9b00fa, "includeSequenceId")
                                             )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.argument("sequence", ResourceLocationArgument.id())
                        .suggests(RandomCommand::suggestRandomSequence)
                        .executes(
                           arg0_mbad61822e2d229bc -> resetSequence(
                              arg0_mbad61822e2d229bc.getSource(), ResourceLocationArgument.getId(arg0_mbad61822e2d229bc, "sequence")
                           )
                        )
                        .then(
                           Commands.argument("seed", IntegerArgumentType.integer())
                              .executes(
                                 arg0_mec1b257bba9e8cac -> resetSequence(
                                    arg0_mec1b257bba9e8cac.getSource(),
                                    ResourceLocationArgument.getId(arg0_mec1b257bba9e8cac, "sequence"),
                                    IntegerArgumentType.getInteger(arg0_mec1b257bba9e8cac, "seed"),
                                    true,
                                    true
                                 )
                              )
                              .then(
                                 Commands.argument("includeWorldSeed", BoolArgumentType.bool())
                                    .executes(
                                       arg0_mdd64ef6c106d5972 -> resetSequence(
                                          arg0_mdd64ef6c106d5972.getSource(),
                                          ResourceLocationArgument.getId(arg0_mdd64ef6c106d5972, "sequence"),
                                          IntegerArgumentType.getInteger(arg0_mdd64ef6c106d5972, "seed"),
                                          BoolArgumentType.getBool(arg0_mdd64ef6c106d5972, "includeWorldSeed"),
                                          true
                                       )
                                    )
                                    .then(
                                       Commands.argument("includeSequenceId", BoolArgumentType.bool())
                                          .executes(
                                             arg0_m22d61ef8fb66c6e5 -> resetSequence(
                                                arg0_m22d61ef8fb66c6e5.getSource(),
                                                ResourceLocationArgument.getId(arg0_m22d61ef8fb66c6e5, "sequence"),
                                                IntegerArgumentType.getInteger(arg0_m22d61ef8fb66c6e5, "seed"),
                                                BoolArgumentType.getBool(arg0_m22d61ef8fb66c6e5, "includeWorldSeed"),
                                                BoolArgumentType.getBool(arg0_m22d61ef8fb66c6e5, "includeSequenceId")
                                             )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static int resetSequence(
      CommandSourceStack arg0_m5b51f33b1f5768c1,
      ResourceLocation arg1_m5b51f33b1f5768c1,
      int arg2_m5b51f33b1f5768c1,
      boolean arg3_m5b51f33b1f5768c1,
      boolean arg4_m5b51f33b1f5768c1
   ) throws CommandSyntaxException {
      arg0_m5b51f33b1f5768c1.getLevel()
         .getRandomSequences()
         .reset(arg1_m5b51f33b1f5768c1, arg2_m5b51f33b1f5768c1, arg3_m5b51f33b1f5768c1, arg4_m5b51f33b1f5768c1);
      arg0_m5b51f33b1f5768c1.sendSuccess(() -> Component.translatable("commands.random.reset.success", Component.translationArg(arg1_m5b51f33b1f5768c1)), false);
      return 1;
   }

   private static CompletableFuture<Suggestions> suggestRandomSequence(
      CommandContext<CommandSourceStack> arg0_mc62bc488b87f0aeb, SuggestionsBuilder arg1_mc62bc488b87f0aeb
   ) {
      List<String> local2_1_mc62bc488b87f0aeb = Lists.newArrayList();
      arg0_mc62bc488b87f0aeb.getSource()
         .getLevel()
         .getRandomSequences()
         .forAllSequences((arg1_ma8b937857ea80737, arg2_ma8b937857ea80737) -> local2_1_mc62bc488b87f0aeb.add(arg1_ma8b937857ea80737.toString()));
      return SharedSuggestionProvider.suggest(local2_1_mc62bc488b87f0aeb, arg1_mc62bc488b87f0aeb);
   }
}
