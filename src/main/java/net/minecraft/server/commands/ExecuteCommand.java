package net.minecraft.server.commands;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.HeightmapTypeArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.SlotsArgument;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.execution.tasks.FallthroughTask;
import net.minecraft.commands.execution.tasks.IsolatedCall;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Attackable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

public class ExecuteCommand {
   private static final int MAX_TEST_AREA = 32768;
   private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(
      (arg0_m52089b588cff4041, arg1_m52089b588cff4041) -> Component.translatableEscape(
         "commands.execute.blocks.toobig", arg0_m52089b588cff4041, arg1_m52089b588cff4041
      )
   );
   private static final SimpleCommandExceptionType ERROR_CONDITIONAL_FAILED = new SimpleCommandExceptionType(
      Component.translatable("commands.execute.conditional.fail")
   );
   private static final DynamicCommandExceptionType ERROR_CONDITIONAL_FAILED_COUNT = new DynamicCommandExceptionType(
      arg0_m18f6a243ee0f5859 -> Component.translatableEscape("commands.execute.conditional.fail_count", arg0_m18f6a243ee0f5859)
   );
   @VisibleForTesting
   public static final Dynamic2CommandExceptionType ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE = new Dynamic2CommandExceptionType(
      (arg0_mf1f1ad3e03d3cf97, arg1_mf1f1ad3e03d3cf97) -> Component.translatableEscape(
         "commands.execute.function.instantiationFailure", arg0_mf1f1ad3e03d3cf97, arg1_mf1f1ad3e03d3cf97
      )
   );
   private static final SuggestionProvider<CommandSourceStack> SUGGEST_PREDICATE = (arg0_m4fb15315ec730328, arg1_m4fb15315ec730328) -> {
      ReloadableServerRegistries.Holder local2_1_m4fb15315ec730328 = arg0_m4fb15315ec730328.getSource().getServer().reloadableRegistries();
      return SharedSuggestionProvider.suggestResource(local2_1_m4fb15315ec730328.getKeys(Registries.PREDICATE), arg1_m4fb15315ec730328);
   };

   private static ArgumentBuilder<CommandSourceStack, ?> wrapStores(
      LiteralCommandNode<CommandSourceStack> arg0_m764c91e68da65075,
      LiteralArgumentBuilder<CommandSourceStack> arg1_m764c91e68da65075,
      boolean arg2_m764c91e68da65075
   ) {
      arg1_m764c91e68da65075.then(
         Commands.literal("score")
            .then(
               Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                  .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                  .then(
                     Commands.argument("objective", ObjectiveArgument.objective())
                        .redirect(
                           arg0_m764c91e68da65075,
                           arg1_m04f9d15756c5432d -> storeValue(
                              arg1_m04f9d15756c5432d.getSource(),
                              ScoreHolderArgument.getNamesWithDefaultWildcard(arg1_m04f9d15756c5432d, "targets"),
                              ObjectiveArgument.getObjective(arg1_m04f9d15756c5432d, "objective"),
                              arg2_m764c91e68da65075
                           )
                        )
                  )
            )
      );
      arg1_m764c91e68da65075.then(
         Commands.literal("bossbar")
            .then(
               Commands.argument("id", ResourceLocationArgument.id())
                  .suggests(BossBarCommands.SUGGEST_BOSS_BAR)
                  .then(
                     Commands.literal("value")
                        .redirect(
                           arg0_m764c91e68da65075,
                           arg1_me71138c725cd915d -> storeValue(
                              arg1_me71138c725cd915d.getSource(), BossBarCommands.getBossBar(arg1_me71138c725cd915d), true, arg2_m764c91e68da65075
                           )
                        )
                  )
                  .then(
                     Commands.literal("max")
                        .redirect(
                           arg0_m764c91e68da65075,
                           arg1_m7bcb71c1bb924f7e -> storeValue(
                              arg1_m7bcb71c1bb924f7e.getSource(), BossBarCommands.getBossBar(arg1_m7bcb71c1bb924f7e), false, arg2_m764c91e68da65075
                           )
                        )
                  )
            )
      );

      for (DataCommands.DataProvider local4_2_m764c91e68da65075 : DataCommands.TARGET_PROVIDERS) {
         local4_2_m764c91e68da65075.wrap(
            arg1_m764c91e68da65075,
            arg3_m8586b16e0d5fae9a -> arg3_m8586b16e0d5fae9a.then(
               Commands.argument("path", NbtPathArgument.nbtPath())
                  .then(
                     Commands.literal("int")
                        .then(
                           Commands.argument("scale", DoubleArgumentType.doubleArg())
                              .redirect(
                                 arg0_m764c91e68da65075,
                                 arg2_m0159b7f088b46bf4 -> storeData(
                                    arg2_m0159b7f088b46bf4.getSource(),
                                    local4_2_m764c91e68da65075.access(arg2_m0159b7f088b46bf4),
                                    NbtPathArgument.getPath(arg2_m0159b7f088b46bf4, "path"),
                                    arg1_ma93147a5740fbbe7 -> IntTag.valueOf(
                                       (int)(arg1_ma93147a5740fbbe7 * DoubleArgumentType.getDouble(arg2_m0159b7f088b46bf4, "scale"))
                                    ),
                                    arg2_m764c91e68da65075
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("float")
                        .then(
                           Commands.argument("scale", DoubleArgumentType.doubleArg())
                              .redirect(
                                 arg0_m764c91e68da65075,
                                 arg2_mfaa3730d6a222d9a -> storeData(
                                    arg2_mfaa3730d6a222d9a.getSource(),
                                    local4_2_m764c91e68da65075.access(arg2_mfaa3730d6a222d9a),
                                    NbtPathArgument.getPath(arg2_mfaa3730d6a222d9a, "path"),
                                    arg1_m293e1a2ff1b2a57e -> FloatTag.valueOf(
                                       (float)(arg1_m293e1a2ff1b2a57e * DoubleArgumentType.getDouble(arg2_mfaa3730d6a222d9a, "scale"))
                                    ),
                                    arg2_m764c91e68da65075
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("short")
                        .then(
                           Commands.argument("scale", DoubleArgumentType.doubleArg())
                              .redirect(
                                 arg0_m764c91e68da65075,
                                 arg2_m9eee7b93df585c31 -> storeData(
                                    arg2_m9eee7b93df585c31.getSource(),
                                    local4_2_m764c91e68da65075.access(arg2_m9eee7b93df585c31),
                                    NbtPathArgument.getPath(arg2_m9eee7b93df585c31, "path"),
                                    arg1_m3e1c005735b5ed10 -> ShortTag.valueOf(
                                       (short)(arg1_m3e1c005735b5ed10 * DoubleArgumentType.getDouble(arg2_m9eee7b93df585c31, "scale"))
                                    ),
                                    arg2_m764c91e68da65075
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("long")
                        .then(
                           Commands.argument("scale", DoubleArgumentType.doubleArg())
                              .redirect(
                                 arg0_m764c91e68da65075,
                                 arg2_m8ac7cf55ff1709b0 -> storeData(
                                    arg2_m8ac7cf55ff1709b0.getSource(),
                                    local4_2_m764c91e68da65075.access(arg2_m8ac7cf55ff1709b0),
                                    NbtPathArgument.getPath(arg2_m8ac7cf55ff1709b0, "path"),
                                    arg1_m649647dc867d4ce4 -> LongTag.valueOf(
                                       (long)(arg1_m649647dc867d4ce4 * DoubleArgumentType.getDouble(arg2_m8ac7cf55ff1709b0, "scale"))
                                    ),
                                    arg2_m764c91e68da65075
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("double")
                        .then(
                           Commands.argument("scale", DoubleArgumentType.doubleArg())
                              .redirect(
                                 arg0_m764c91e68da65075,
                                 arg2_mc519aac503025944 -> storeData(
                                    arg2_mc519aac503025944.getSource(),
                                    local4_2_m764c91e68da65075.access(arg2_mc519aac503025944),
                                    NbtPathArgument.getPath(arg2_mc519aac503025944, "path"),
                                    arg1_ma42d722d3a3acbb2 -> DoubleTag.valueOf(
                                       arg1_ma42d722d3a3acbb2 * DoubleArgumentType.getDouble(arg2_mc519aac503025944, "scale")
                                    ),
                                    arg2_m764c91e68da65075
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("byte")
                        .then(
                           Commands.argument("scale", DoubleArgumentType.doubleArg())
                              .redirect(
                                 arg0_m764c91e68da65075,
                                 arg2_m5e4d4af8b498d9f8 -> storeData(
                                    arg2_m5e4d4af8b498d9f8.getSource(),
                                    local4_2_m764c91e68da65075.access(arg2_m5e4d4af8b498d9f8),
                                    NbtPathArgument.getPath(arg2_m5e4d4af8b498d9f8, "path"),
                                    arg1_m28c7eeafd7b73cbb -> ByteTag.valueOf(
                                       (byte)(arg1_m28c7eeafd7b73cbb * DoubleArgumentType.getDouble(arg2_m5e4d4af8b498d9f8, "scale"))
                                    ),
                                    arg2_m764c91e68da65075
                                 )
                              )
                        )
                  )
            )
         );
      }

      return arg1_m764c91e68da65075;
   }

   private static int checkUnlessRegions(CommandContext<CommandSourceStack> arg0_mcef2e77acc98ae0a, boolean arg1_mcef2e77acc98ae0a) throws CommandSyntaxException {
      OptionalInt local2_1_mcef2e77acc98ae0a = checkRegions(arg0_mcef2e77acc98ae0a, arg1_mcef2e77acc98ae0a);
      if (local2_1_mcef2e77acc98ae0a.isPresent()) {
         throw ERROR_CONDITIONAL_FAILED_COUNT.create(local2_1_mcef2e77acc98ae0a.getAsInt());
      }

      arg0_mcef2e77acc98ae0a.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
      return 1;
   }

   private static RedirectModifier<CommandSourceStack> expandOneToManyEntityRelation(Function<Entity, Stream<Entity>> arg0_ma6296d1e7e881ae0) {
      return arg1_m8fe21ccbfc1c220d -> {
         CommandSourceStack local2_1_m8fe21ccbfc1c220d = arg1_m8fe21ccbfc1c220d.getSource();
         Entity local3_2_m8fe21ccbfc1c220d = local2_1_m8fe21ccbfc1c220d.getEntity();
         return local3_2_m8fe21ccbfc1c220d == null
            ? List.of()
            : arg0_ma6296d1e7e881ae0.apply(local3_2_m8fe21ccbfc1c220d)
               .filter(arg0_mb49d7e3d4844c197 -> !arg0_mb49d7e3d4844c197.isRemoved())
               .map(local2_1_m8fe21ccbfc1c220d::withEntity)
               .toList();
      };
   }

   private static LiteralArgumentBuilder<CommandSourceStack> createRelationOperations(
      CommandNode<CommandSourceStack> arg0_mec2e611a05ab8208, LiteralArgumentBuilder<CommandSourceStack> arg1_mec2e611a05ab8208
   ) {
      return arg1_mec2e611a05ab8208.then(
            Commands.literal("owner")
               .fork(
                  arg0_mec2e611a05ab8208,
                  expandOneToOneEntityRelation(
                     arg0_m94247f0609449430 -> arg0_m94247f0609449430 instanceof OwnableEntity local1_1_m94247f0609449430
                        ? Optional.ofNullable(local1_1_m94247f0609449430.getOwner())
                        : Optional.empty()
                  )
               )
         )
         .then(
            Commands.literal("leasher")
               .fork(
                  arg0_mec2e611a05ab8208,
                  expandOneToOneEntityRelation(
                     arg0_m64179335723f6aaf -> arg0_m64179335723f6aaf instanceof Leashable local1_1_m64179335723f6aaf
                        ? Optional.ofNullable(local1_1_m64179335723f6aaf.getLeashHolder())
                        : Optional.empty()
                  )
               )
         )
         .then(
            Commands.literal("target")
               .fork(
                  arg0_mec2e611a05ab8208,
                  expandOneToOneEntityRelation(
                     arg0_mf7e2b67c76e3ea00 -> arg0_mf7e2b67c76e3ea00 instanceof Targeting local1_1_mf7e2b67c76e3ea00
                        ? Optional.ofNullable(local1_1_mf7e2b67c76e3ea00.getTarget())
                        : Optional.empty()
                  )
               )
         )
         .then(
            Commands.literal("attacker")
               .fork(
                  arg0_mec2e611a05ab8208,
                  expandOneToOneEntityRelation(
                     arg0_m40d1396b1e14c2a8 -> arg0_m40d1396b1e14c2a8 instanceof Attackable local1_1_m40d1396b1e14c2a8
                        ? Optional.ofNullable(local1_1_m40d1396b1e14c2a8.getLastAttacker())
                        : Optional.empty()
                  )
               )
         )
         .then(
            Commands.literal("vehicle")
               .fork(arg0_mec2e611a05ab8208, expandOneToOneEntityRelation(arg0_m7daadbe4014e91c1 -> Optional.ofNullable(arg0_m7daadbe4014e91c1.getVehicle())))
         )
         .then(
            Commands.literal("controller")
               .fork(
                  arg0_mec2e611a05ab8208,
                  expandOneToOneEntityRelation(arg0_m72c1f07027d0ba95 -> Optional.ofNullable(arg0_m72c1f07027d0ba95.getControllingPassenger()))
               )
         )
         .then(
            Commands.literal("origin")
               .fork(
                  arg0_mec2e611a05ab8208,
                  expandOneToOneEntityRelation(
                     arg0_m26b2cc1edee0af94 -> arg0_m26b2cc1edee0af94 instanceof TraceableEntity local1_1_m26b2cc1edee0af94
                        ? Optional.ofNullable(local1_1_m26b2cc1edee0af94.getOwner())
                        : Optional.empty()
                  )
               )
         )
         .then(
            Commands.literal("passengers")
               .fork(arg0_mec2e611a05ab8208, expandOneToManyEntityRelation(arg0_md804481cc66b018e -> arg0_md804481cc66b018e.getPassengers().stream()))
         );
   }

   private static CommandSourceStack storeValue(
      CommandSourceStack arg0_m76d9899d9a82c516, CustomBossEvent arg1_m76d9899d9a82c516, boolean arg2_m76d9899d9a82c516, boolean arg3_m76d9899d9a82c516
   ) {
      return arg0_m76d9899d9a82c516.withCallback((arg3_md1467f31efded83b, arg4_md1467f31efded83b) -> {
         int local5_4_md1467f31efded83b = arg3_m76d9899d9a82c516 ? arg4_md1467f31efded83b : (arg3_md1467f31efded83b ? 1 : 0);
         if (arg2_m76d9899d9a82c516) {
            arg1_m76d9899d9a82c516.setValue(local5_4_md1467f31efded83b);
         } else {
            arg1_m76d9899d9a82c516.setMax(local5_4_md1467f31efded83b);
         }
      }, CommandResultCallback::chain);
   }

   private static Collection<CommandSourceStack> expect(
      CommandContext<CommandSourceStack> arg0_mc878896a151e7d08, boolean arg1_mc878896a151e7d08, boolean arg2_mc878896a151e7d08
   ) {
      return arg2_mc878896a151e7d08 == arg1_mc878896a151e7d08 ? Collections.singleton(arg0_mc878896a151e7d08.getSource()) : Collections.emptyList();
   }

   private static boolean checkScore(CommandContext<CommandSourceStack> arg0_ma82bc3bda67c4828, MinMaxBounds.Ints arg1_ma82bc3bda67c4828) throws CommandSyntaxException {
      ScoreHolder local2_1_ma82bc3bda67c4828 = ScoreHolderArgument.getName(arg0_ma82bc3bda67c4828, "target");
      Objective local3_2_ma82bc3bda67c4828 = ObjectiveArgument.getObjective(arg0_ma82bc3bda67c4828, "targetObjective");
      Scoreboard local4_3_ma82bc3bda67c4828 = arg0_ma82bc3bda67c4828.getSource().getServer().getScoreboard();
      ReadOnlyScoreInfo local5_4_ma82bc3bda67c4828 = local4_3_ma82bc3bda67c4828.getPlayerScoreInfo(local2_1_ma82bc3bda67c4828, local3_2_ma82bc3bda67c4828);
      return local5_4_ma82bc3bda67c4828 == null ? false : arg1_ma82bc3bda67c4828.matches(local5_4_ma82bc3bda67c4828.value());
   }

   private static int countItems(
      Iterable<? extends Entity> arg0_m68f4f0dd44d35381, SlotRange arg1_m68f4f0dd44d35381, Predicate<ItemStack> arg2_m68f4f0dd44d35381
   ) {
      int local3_1_m68f4f0dd44d35381 = 0;

      for (Entity local5_3_m68f4f0dd44d35381 : arg0_m68f4f0dd44d35381) {
         IntList local6_4_m68f4f0dd44d35381 = arg1_m68f4f0dd44d35381.slots();

         for (int local7_5_m68f4f0dd44d35381 = 0; local7_5_m68f4f0dd44d35381 < local6_4_m68f4f0dd44d35381.size(); local7_5_m68f4f0dd44d35381++) {
            int local8_6_m68f4f0dd44d35381 = local6_4_m68f4f0dd44d35381.getInt(local7_5_m68f4f0dd44d35381);
            SlotAccess local9_7_m68f4f0dd44d35381 = local5_3_m68f4f0dd44d35381.getSlot(local8_6_m68f4f0dd44d35381);
            ItemStack local10_8_m68f4f0dd44d35381 = local9_7_m68f4f0dd44d35381.get();
            if (arg2_m68f4f0dd44d35381.test(local10_8_m68f4f0dd44d35381)) {
               local3_1_m68f4f0dd44d35381 += local10_8_m68f4f0dd44d35381.getCount();
            }
         }
      }

      return local3_1_m68f4f0dd44d35381;
   }

   private static CommandSourceStack storeData(
      CommandSourceStack arg0_m3f2895fe2239d749,
      DataAccessor arg1_m3f2895fe2239d749,
      NbtPathArgument.NbtPath arg2_m3f2895fe2239d749,
      IntFunction<Tag> arg3_m3f2895fe2239d749,
      boolean arg4_m3f2895fe2239d749
   ) {
      return arg0_m3f2895fe2239d749.withCallback((arg4_mada2de0c709541f4, arg5_mada2de0c709541f4) -> {
         try {
            CompoundTag local6_1_mada2de0c709541f4 = arg1_m3f2895fe2239d749.getData();
            int local7_5_mada2de0c709541f4 = arg4_m3f2895fe2239d749 ? arg5_mada2de0c709541f4 : (arg4_mada2de0c709541f4 ? 1 : 0);
            arg2_m3f2895fe2239d749.set(local6_1_mada2de0c709541f4, arg3_m3f2895fe2239d749.apply(local7_5_mada2de0c709541f4));
            arg1_m3f2895fe2239d749.setData(local6_1_mada2de0c709541f4);
         } catch (CommandSyntaxException var8) {
         }
      }, CommandResultCallback::chain);
   }

   private static boolean checkCustomPredicate(CommandSourceStack arg0_m66f00bd8e3f44572, Holder<LootItemCondition> arg1_m66f00bd8e3f44572) {
      ServerLevel local2_1_m66f00bd8e3f44572 = arg0_m66f00bd8e3f44572.getLevel();
      LootParams local3_2_m66f00bd8e3f44572 = new LootParams.Builder(local2_1_m66f00bd8e3f44572)
         .withParameter(LootContextParams.ORIGIN, arg0_m66f00bd8e3f44572.getPosition())
         .withOptionalParameter(LootContextParams.THIS_ENTITY, arg0_m66f00bd8e3f44572.getEntity())
         .create(LootContextParamSets.COMMAND);
      LootContext local4_3_m66f00bd8e3f44572 = new LootContext.Builder(local3_2_m66f00bd8e3f44572).create(Optional.empty());
      local4_3_m66f00bd8e3f44572.pushVisitedElement(LootContext.createVisitedEntry(arg1_m66f00bd8e3f44572.value()));
      return arg1_m66f00bd8e3f44572.value().test(local4_3_m66f00bd8e3f44572);
   }

   private static int checkMatchingData(DataAccessor arg0_me6cd9d90fa4a2ccc, NbtPathArgument.NbtPath arg1_me6cd9d90fa4a2ccc) throws CommandSyntaxException {
      return arg1_me6cd9d90fa4a2ccc.countMatching(arg0_me6cd9d90fa4a2ccc.getData());
   }

   private static CommandSourceStack spawnEntityAndRedirect(CommandSourceStack arg0_me1d0abab26b17a2e, Holder.Reference<EntityType<?>> arg1_me1d0abab26b17a2e) throws CommandSyntaxException {
      Entity local2_1_me1d0abab26b17a2e = SummonCommand.createEntity(
         arg0_me1d0abab26b17a2e, arg1_me1d0abab26b17a2e, arg0_me1d0abab26b17a2e.getPosition(), new CompoundTag(), true
      );
      return arg0_me1d0abab26b17a2e.withEntity(local2_1_me1d0abab26b17a2e);
   }

   private static boolean checkScore(CommandContext<CommandSourceStack> arg0_meb47bff0b95952ea, ExecuteCommand.IntBiPredicate arg1_meb47bff0b95952ea) throws CommandSyntaxException {
      ScoreHolder local2_1_meb47bff0b95952ea = ScoreHolderArgument.getName(arg0_meb47bff0b95952ea, "target");
      Objective local3_2_meb47bff0b95952ea = ObjectiveArgument.getObjective(arg0_meb47bff0b95952ea, "targetObjective");
      ScoreHolder local4_3_meb47bff0b95952ea = ScoreHolderArgument.getName(arg0_meb47bff0b95952ea, "source");
      Objective local5_4_meb47bff0b95952ea = ObjectiveArgument.getObjective(arg0_meb47bff0b95952ea, "sourceObjective");
      Scoreboard local6_5_meb47bff0b95952ea = arg0_meb47bff0b95952ea.getSource().getServer().getScoreboard();
      ReadOnlyScoreInfo local7_6_meb47bff0b95952ea = local6_5_meb47bff0b95952ea.getPlayerScoreInfo(local2_1_meb47bff0b95952ea, local3_2_meb47bff0b95952ea);
      ReadOnlyScoreInfo local8_7_meb47bff0b95952ea = local6_5_meb47bff0b95952ea.getPlayerScoreInfo(local4_3_meb47bff0b95952ea, local5_4_meb47bff0b95952ea);
      return local7_6_meb47bff0b95952ea != null && local8_7_meb47bff0b95952ea != null
         ? arg1_meb47bff0b95952ea.test(local7_6_meb47bff0b95952ea.value(), local8_7_meb47bff0b95952ea.value())
         : false;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m76f6d4f4b7620b52, CommandBuildContext arg1_m76f6d4f4b7620b52) {
      LiteralCommandNode<CommandSourceStack> local2_1_m76f6d4f4b7620b52 = arg0_m76f6d4f4b7620b52.register(
         Commands.literal("execute").requires(arg0_m1ff8c492a5179372 -> arg0_m1ff8c492a5179372.hasPermission(2))
      );
      arg0_m76f6d4f4b7620b52.register(
         Commands.literal("execute")
            .requires(arg0_mdf11efb14a5c08c1 -> arg0_mdf11efb14a5c08c1.hasPermission(2))
            .then(Commands.literal("run").redirect(arg0_m76f6d4f4b7620b52.getRoot()))
            .then(addConditionals(local2_1_m76f6d4f4b7620b52, Commands.literal("if"), true, arg1_m76f6d4f4b7620b52))
            .then(addConditionals(local2_1_m76f6d4f4b7620b52, Commands.literal("unless"), false, arg1_m76f6d4f4b7620b52))
            .then(
               Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(local2_1_m76f6d4f4b7620b52, arg0_me75792e68310a73f -> {
                  List<CommandSourceStack> local1_1_me75792e68310a73f = Lists.newArrayList();

                  for (Entity local3_3_me75792e68310a73f : EntityArgument.getOptionalEntities(arg0_me75792e68310a73f, "targets")) {
                     local1_1_me75792e68310a73f.add(arg0_me75792e68310a73f.getSource().withEntity(local3_3_me75792e68310a73f));
                  }

                  return local1_1_me75792e68310a73f;
               }))
            )
            .then(
               Commands.literal("at")
                  .then(
                     Commands.argument("targets", EntityArgument.entities())
                        .fork(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_m621631ab43c6cb74 -> {
                              List<CommandSourceStack> local1_1_m621631ab43c6cb74 = Lists.newArrayList();

                              for (Entity local3_3_m621631ab43c6cb74 : EntityArgument.getOptionalEntities(arg0_m621631ab43c6cb74, "targets")) {
                                 local1_1_m621631ab43c6cb74.add(
                                    arg0_m621631ab43c6cb74.getSource()
                                       .withLevel((ServerLevel)local3_3_m621631ab43c6cb74.level())
                                       .withPosition(local3_3_m621631ab43c6cb74.position())
                                       .withRotation(local3_3_m621631ab43c6cb74.getRotationVector())
                                 );
                              }

                              return local1_1_m621631ab43c6cb74;
                           }
                        )
                  )
            )
            .then(
               Commands.literal("store")
                  .then(wrapStores(local2_1_m76f6d4f4b7620b52, Commands.literal("result"), true))
                  .then(wrapStores(local2_1_m76f6d4f4b7620b52, Commands.literal("success"), false))
            )
            .then(
               Commands.literal("positioned")
                  .then(
                     Commands.argument("pos", Vec3Argument.vec3())
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_mbe737998ac51338e -> arg0_mbe737998ac51338e.getSource()
                              .withPosition(Vec3Argument.getVec3(arg0_mbe737998ac51338e, "pos"))
                              .withAnchor(EntityAnchorArgument.Anchor.FEET)
                        )
                  )
                  .then(
                     Commands.literal("as")
                        .then(Commands.argument("targets", EntityArgument.entities()).fork(local2_1_m76f6d4f4b7620b52, arg0_m18fa4140cece6f5f -> {
                           List<CommandSourceStack> local1_1_m18fa4140cece6f5f = Lists.newArrayList();

                           for (Entity local3_3_m18fa4140cece6f5f : EntityArgument.getOptionalEntities(arg0_m18fa4140cece6f5f, "targets")) {
                              local1_1_m18fa4140cece6f5f.add(arg0_m18fa4140cece6f5f.getSource().withPosition(local3_3_m18fa4140cece6f5f.position()));
                           }

                           return local1_1_m18fa4140cece6f5f;
                        }))
                  )
                  .then(
                     Commands.literal("over")
                        .then(
                           Commands.argument("heightmap", HeightmapTypeArgument.heightmap())
                              .redirect(
                                 local2_1_m76f6d4f4b7620b52,
                                 arg0_m95910973b24f9baf -> {
                                    Vec3 local1_1_m95910973b24f9baf = arg0_m95910973b24f9baf.getSource().getPosition();
                                    ServerLevel local2_2_m95910973b24f9baf = arg0_m95910973b24f9baf.getSource().getLevel();
                                    double local3_3_m95910973b24f9baf = local1_1_m95910973b24f9baf.x();
                                    double local5_4_m95910973b24f9baf = local1_1_m95910973b24f9baf.z();
                                    if (!local2_2_m95910973b24f9baf.hasChunk(
                                       SectionPos.blockToSectionCoord(local3_3_m95910973b24f9baf), SectionPos.blockToSectionCoord(local5_4_m95910973b24f9baf)
                                    )) {
                                       throw BlockPosArgument.ERROR_NOT_LOADED.create();
                                    }

                                    int local7_6_m95910973b24f9baf = local2_2_m95910973b24f9baf.getHeight(
                                       HeightmapTypeArgument.getHeightmap(arg0_m95910973b24f9baf, "heightmap"),
                                       Mth.floor(local3_3_m95910973b24f9baf),
                                       Mth.floor(local5_4_m95910973b24f9baf)
                                    );
                                    return arg0_m95910973b24f9baf.getSource()
                                       .withPosition(new Vec3(local3_3_m95910973b24f9baf, local7_6_m95910973b24f9baf, local5_4_m95910973b24f9baf));
                                 }
                              )
                        )
                  )
            )
            .then(
               Commands.literal("rotated")
                  .then(
                     Commands.argument("rot", RotationArgument.rotation())
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_m036f732977f41565 -> arg0_m036f732977f41565.getSource()
                              .withRotation(RotationArgument.getRotation(arg0_m036f732977f41565, "rot").getRotation(arg0_m036f732977f41565.getSource()))
                        )
                  )
                  .then(
                     Commands.literal("as")
                        .then(Commands.argument("targets", EntityArgument.entities()).fork(local2_1_m76f6d4f4b7620b52, arg0_m82092e9668a85b88 -> {
                           List<CommandSourceStack> local1_1_m82092e9668a85b88 = Lists.newArrayList();

                           for (Entity local3_3_m82092e9668a85b88 : EntityArgument.getOptionalEntities(arg0_m82092e9668a85b88, "targets")) {
                              local1_1_m82092e9668a85b88.add(arg0_m82092e9668a85b88.getSource().withRotation(local3_3_m82092e9668a85b88.getRotationVector()));
                           }

                           return local1_1_m82092e9668a85b88;
                        }))
                  )
            )
            .then(
               Commands.literal("facing")
                  .then(
                     Commands.literal("entity")
                        .then(
                           Commands.argument("targets", EntityArgument.entities())
                              .then(Commands.argument("anchor", EntityAnchorArgument.anchor()).fork(local2_1_m76f6d4f4b7620b52, arg0_m413e18d9cff48280 -> {
                                 List<CommandSourceStack> local1_1_m413e18d9cff48280 = Lists.newArrayList();
                                 EntityAnchorArgument.Anchor local2_2_m413e18d9cff48280 = EntityAnchorArgument.getAnchor(arg0_m413e18d9cff48280, "anchor");

                                 for (Entity local4_4_m413e18d9cff48280 : EntityArgument.getOptionalEntities(arg0_m413e18d9cff48280, "targets")) {
                                    local1_1_m413e18d9cff48280.add(
                                       arg0_m413e18d9cff48280.getSource().facing(local4_4_m413e18d9cff48280, local2_2_m413e18d9cff48280)
                                    );
                                 }

                                 return local1_1_m413e18d9cff48280;
                              }))
                        )
                  )
                  .then(
                     Commands.argument("pos", Vec3Argument.vec3())
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_mb3a9a01494314c2f -> arg0_mb3a9a01494314c2f.getSource().facing(Vec3Argument.getVec3(arg0_mb3a9a01494314c2f, "pos"))
                        )
                  )
            )
            .then(
               Commands.literal("align")
                  .then(
                     Commands.argument("axes", SwizzleArgument.swizzle())
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_m008fa69e51df1355 -> arg0_m008fa69e51df1355.getSource()
                              .withPosition(arg0_m008fa69e51df1355.getSource().getPosition().align(SwizzleArgument.getSwizzle(arg0_m008fa69e51df1355, "axes")))
                        )
                  )
            )
            .then(
               Commands.literal("anchored")
                  .then(
                     Commands.argument("anchor", EntityAnchorArgument.anchor())
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_m64ee103f7e82b88c -> arg0_m64ee103f7e82b88c.getSource()
                              .withAnchor(EntityAnchorArgument.getAnchor(arg0_m64ee103f7e82b88c, "anchor"))
                        )
                  )
            )
            .then(
               Commands.literal("in")
                  .then(
                     Commands.argument("dimension", DimensionArgument.dimension())
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_mec8f8359434e5f60 -> arg0_mec8f8359434e5f60.getSource()
                              .withLevel(DimensionArgument.getDimension(arg0_mec8f8359434e5f60, "dimension"))
                        )
                  )
            )
            .then(
               Commands.literal("summon")
                  .then(
                     Commands.argument("entity", ResourceArgument.resource(arg1_m76f6d4f4b7620b52, Registries.ENTITY_TYPE))
                        .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                        .redirect(
                           local2_1_m76f6d4f4b7620b52,
                           arg0_m66ec09f7fd7f9051 -> spawnEntityAndRedirect(
                              arg0_m66ec09f7fd7f9051.getSource(), ResourceArgument.getSummonableEntityType(arg0_m66ec09f7fd7f9051, "entity")
                           )
                        )
                  )
            )
            .then(createRelationOperations(local2_1_m76f6d4f4b7620b52, Commands.literal("on")))
      );
   }

   private static CommandSourceStack storeValue(
      CommandSourceStack arg0_mc57e83a451067517,
      Collection<ScoreHolder> arg1_mc57e83a451067517,
      Objective arg2_mc57e83a451067517,
      boolean arg3_mc57e83a451067517
   ) {
      Scoreboard local4_1_mc57e83a451067517 = arg0_mc57e83a451067517.getServer().getScoreboard();
      return arg0_mc57e83a451067517.withCallback((arg4_m880a37d4ad6beb69, arg5_m880a37d4ad6beb69) -> {
         for (ScoreHolder local7_2_m880a37d4ad6beb69 : arg1_mc57e83a451067517) {
            ScoreAccess local8_3_m880a37d4ad6beb69 = local4_1_mc57e83a451067517.getOrCreatePlayerScore(local7_2_m880a37d4ad6beb69, arg2_mc57e83a451067517);
            int local9_7_m880a37d4ad6beb69 = arg3_mc57e83a451067517 ? arg5_m880a37d4ad6beb69 : (arg4_m880a37d4ad6beb69 ? 1 : 0);
            local8_3_m880a37d4ad6beb69.set(local9_7_m880a37d4ad6beb69);
         }
      }, CommandResultCallback::chain);
   }

   public static <T extends ExecutionCommandSource<T>> void scheduleFunctionConditionsAndTest(
      T arg0_m2372da55323b8ce7,
      List<T> arg1_m2372da55323b8ce7,
      Function<T, T> arg2_m2372da55323b8ce7,
      IntPredicate arg3_m2372da55323b8ce7,
      ContextChain<T> arg4_m2372da55323b8ce7,
      @Nullable CompoundTag arg5_m2372da55323b8ce7,
      ExecutionControl<T> arg6_m2372da55323b8ce7,
      ExecuteCommand.CommandGetter<T, Collection<CommandFunction<T>>> arg7_m2372da55323b8ce7,
      ChainModifiers arg8_m2372da55323b8ce7
   ) {
      List<T> local9_1_m2372da55323b8ce7 = new ArrayList<>(arg1_m2372da55323b8ce7.size());

      Collection<CommandFunction<T>> local10_2_m2372da55323b8ce7;
      try {
         local10_2_m2372da55323b8ce7 = arg7_m2372da55323b8ce7.get(arg4_m2372da55323b8ce7.getTopContext().copyFor(arg0_m2372da55323b8ce7));
      } catch (CommandSyntaxException local11_4_m2372da55323b8ce7) {
         arg0_m2372da55323b8ce7.handleError(local11_4_m2372da55323b8ce7, arg8_m2372da55323b8ce7.isForked(), arg6_m2372da55323b8ce7.tracer());
         return;
      }

      int local11_6_m2372da55323b8ce7 = local10_2_m2372da55323b8ce7.size();
      if (local11_6_m2372da55323b8ce7 != 0) {
         List<InstantiatedFunction<T>> local12_7_m2372da55323b8ce7 = new ArrayList<>(local11_6_m2372da55323b8ce7);

         try {
            for (CommandFunction<T> local14_9_m2372da55323b8ce7 : local10_2_m2372da55323b8ce7) {
               try {
                  local12_7_m2372da55323b8ce7.add(local14_9_m2372da55323b8ce7.instantiate(arg5_m2372da55323b8ce7, arg0_m2372da55323b8ce7.dispatcher()));
               } catch (FunctionInstantiationException local15_12_m2372da55323b8ce7) {
                  throw ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE.create(local14_9_m2372da55323b8ce7.id(), local15_12_m2372da55323b8ce7.messageComponent());
               }
            }
         } catch (CommandSyntaxException local13_16_m2372da55323b8ce7) {
            arg0_m2372da55323b8ce7.handleError(local13_16_m2372da55323b8ce7, arg8_m2372da55323b8ce7.isForked(), arg6_m2372da55323b8ce7.tracer());
         }

         for (T local14_19_m2372da55323b8ce7 : arg1_m2372da55323b8ce7) {
            T local15_20_m2372da55323b8ce7 = (T)arg2_m2372da55323b8ce7.apply(local14_19_m2372da55323b8ce7.clearCallbacks());
            CommandResultCallback local16_21_m2372da55323b8ce7 = (arg3_maaeef3462717fc16, arg4_maaeef3462717fc16) -> {
               if (arg3_m2372da55323b8ce7.test(arg4_maaeef3462717fc16)) {
                  local9_1_m2372da55323b8ce7.add(local14_19_m2372da55323b8ce7);
               }
            };
            arg6_m2372da55323b8ce7.queueNext(
               new IsolatedCall<>(
                  arg2_mf74fb1ae04f2c014 -> {
                     for (InstantiatedFunction<T> local4_2_mf74fb1ae04f2c014 : local12_7_m2372da55323b8ce7) {
                        arg2_mf74fb1ae04f2c014.queueNext(
                           new CallFunction<>(local4_2_mf74fb1ae04f2c014, arg2_mf74fb1ae04f2c014.currentFrame().returnValueConsumer(), true)
                              .bind(local15_20_m2372da55323b8ce7)
                        );
                     }

                     arg2_mf74fb1ae04f2c014.queueNext(FallthroughTask.instance());
                  },
                  local16_21_m2372da55323b8ce7
               )
            );
         }

         ContextChain<T> local13_24_m2372da55323b8ce7 = arg4_m2372da55323b8ce7.nextStage();
         String local14_25_m2372da55323b8ce7 = arg4_m2372da55323b8ce7.getTopContext().getInput();
         arg6_m2372da55323b8ce7.queueNext(
            new BuildContexts.Continuation<>(
               local14_25_m2372da55323b8ce7, local13_24_m2372da55323b8ce7, arg8_m2372da55323b8ce7, arg0_m2372da55323b8ce7, local9_1_m2372da55323b8ce7
            )
         );
      }
   }

   private static boolean isChunkLoaded(ServerLevel arg0_m4d71bb70828bff67, BlockPos arg1_m4d71bb70828bff67) {
      ChunkPos local2_1_m4d71bb70828bff67 = new ChunkPos(arg1_m4d71bb70828bff67);
      LevelChunk local3_2_m4d71bb70828bff67 = arg0_m4d71bb70828bff67.getChunkSource().getChunkNow(local2_1_m4d71bb70828bff67.x, local2_1_m4d71bb70828bff67.z);
      return local3_2_m4d71bb70828bff67 == null
         ? false
         : local3_2_m4d71bb70828bff67.getFullStatus() == FullChunkStatus.ENTITY_TICKING
            && arg0_m4d71bb70828bff67.areEntitiesLoaded(local2_1_m4d71bb70828bff67.toLong());
   }

   private static ArgumentBuilder<CommandSourceStack, ?> addIfBlocksConditional(
      CommandNode<CommandSourceStack> arg0_m93cc2ea57287dedd,
      ArgumentBuilder<CommandSourceStack, ?> arg1_m93cc2ea57287dedd,
      boolean arg2_m93cc2ea57287dedd,
      boolean arg3_m93cc2ea57287dedd
   ) {
      return arg1_m93cc2ea57287dedd.fork(
            arg0_m93cc2ea57287dedd,
            arg2_mfbe106085f5bc8b1 -> expect(
               arg2_mfbe106085f5bc8b1, arg2_m93cc2ea57287dedd, checkRegions(arg2_mfbe106085f5bc8b1, arg3_m93cc2ea57287dedd).isPresent()
            )
         )
         .executes(
            arg2_m93cc2ea57287dedd
               ? arg1_m228031464974254e -> checkIfRegions(arg1_m228031464974254e, arg3_m93cc2ea57287dedd)
               : arg1_mb5a731858384ba3e -> checkUnlessRegions(arg1_mb5a731858384ba3e, arg3_m93cc2ea57287dedd)
         );
   }

   private static Command<CommandSourceStack> createNumericConditionalHandler(
      boolean arg0_m1181fd9c29f9cdf6, ExecuteCommand.CommandNumericPredicate arg1_m1181fd9c29f9cdf6
   ) {
      return arg0_m1181fd9c29f9cdf6
         ? arg1_mdd60df43a038b128 -> {
            int local2_1_mdd60df43a038b128 = arg1_m1181fd9c29f9cdf6.test(arg1_mdd60df43a038b128);
            if (local2_1_mdd60df43a038b128 > 0) {
               arg1_mdd60df43a038b128.getSource()
                  .sendSuccess(() -> Component.translatable("commands.execute.conditional.pass_count", local2_1_mdd60df43a038b128), false);
               return local2_1_mdd60df43a038b128;
            } else {
               throw ERROR_CONDITIONAL_FAILED.create();
            }
         }
         : arg1_m829f62b63bccb474 -> {
            int local2_1_m829f62b63bccb474 = arg1_m1181fd9c29f9cdf6.test(arg1_m829f62b63bccb474);
            if (local2_1_m829f62b63bccb474 == 0) {
               arg1_m829f62b63bccb474.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
               return 1;
            } else {
               throw ERROR_CONDITIONAL_FAILED_COUNT.create(local2_1_m829f62b63bccb474);
            }
         };
   }

   private static int countItems(
      CommandSourceStack arg0_m681a28eca721ee49, BlockPos arg1_m681a28eca721ee49, SlotRange arg2_m681a28eca721ee49, Predicate<ItemStack> arg3_m681a28eca721ee49
   ) throws CommandSyntaxException {
      int local4_1_m681a28eca721ee49 = 0;
      Container local5_2_m681a28eca721ee49 = ItemCommands.getContainer(
         arg0_m681a28eca721ee49, arg1_m681a28eca721ee49, ItemCommands.ERROR_SOURCE_NOT_A_CONTAINER
      );
      int local6_3_m681a28eca721ee49 = local5_2_m681a28eca721ee49.getContainerSize();
      IntList local7_4_m681a28eca721ee49 = arg2_m681a28eca721ee49.slots();

      for (int local8_5_m681a28eca721ee49 = 0; local8_5_m681a28eca721ee49 < local7_4_m681a28eca721ee49.size(); local8_5_m681a28eca721ee49++) {
         int local9_6_m681a28eca721ee49 = local7_4_m681a28eca721ee49.getInt(local8_5_m681a28eca721ee49);
         if (local9_6_m681a28eca721ee49 >= 0 && local9_6_m681a28eca721ee49 < local6_3_m681a28eca721ee49) {
            ItemStack local10_7_m681a28eca721ee49 = local5_2_m681a28eca721ee49.getItem(local9_6_m681a28eca721ee49);
            if (arg3_m681a28eca721ee49.test(local10_7_m681a28eca721ee49)) {
               local4_1_m681a28eca721ee49 += local10_7_m681a28eca721ee49.getCount();
            }
         }
      }

      return local4_1_m681a28eca721ee49;
   }

   private static OptionalInt checkRegions(CommandContext<CommandSourceStack> arg0_me8dccb11df1354f4, boolean arg1_me8dccb11df1354f4) throws CommandSyntaxException {
      return checkRegions(
         arg0_me8dccb11df1354f4.getSource().getLevel(),
         BlockPosArgument.getLoadedBlockPos(arg0_me8dccb11df1354f4, "start"),
         BlockPosArgument.getLoadedBlockPos(arg0_me8dccb11df1354f4, "end"),
         BlockPosArgument.getLoadedBlockPos(arg0_me8dccb11df1354f4, "destination"),
         arg1_me8dccb11df1354f4
      );
   }

   private static int checkIfRegions(CommandContext<CommandSourceStack> arg0_m460779c28a5fd5d5, boolean arg1_m460779c28a5fd5d5) throws CommandSyntaxException {
      OptionalInt local2_1_m460779c28a5fd5d5 = checkRegions(arg0_m460779c28a5fd5d5, arg1_m460779c28a5fd5d5);
      if (local2_1_m460779c28a5fd5d5.isPresent()) {
         arg0_m460779c28a5fd5d5.getSource()
            .sendSuccess(() -> Component.translatable("commands.execute.conditional.pass_count", local2_1_m460779c28a5fd5d5.getAsInt()), false);
         return local2_1_m460779c28a5fd5d5.getAsInt();
      } else {
         throw ERROR_CONDITIONAL_FAILED.create();
      }
   }

   private static OptionalInt checkRegions(
      ServerLevel arg0_m835644d70f43ade0,
      BlockPos arg1_m835644d70f43ade0,
      BlockPos arg2_m835644d70f43ade0,
      BlockPos arg3_m835644d70f43ade0,
      boolean arg4_m835644d70f43ade0
   ) throws CommandSyntaxException {
      BoundingBox local5_1_m835644d70f43ade0 = BoundingBox.fromCorners(arg1_m835644d70f43ade0, arg2_m835644d70f43ade0);
      BoundingBox local6_2_m835644d70f43ade0 = BoundingBox.fromCorners(
         arg3_m835644d70f43ade0, arg3_m835644d70f43ade0.offset(local5_1_m835644d70f43ade0.getLength())
      );
      BlockPos local7_3_m835644d70f43ade0 = new BlockPos(
         local6_2_m835644d70f43ade0.minX() - local5_1_m835644d70f43ade0.minX(),
         local6_2_m835644d70f43ade0.minY() - local5_1_m835644d70f43ade0.minY(),
         local6_2_m835644d70f43ade0.minZ() - local5_1_m835644d70f43ade0.minZ()
      );
      int local8_4_m835644d70f43ade0 = local5_1_m835644d70f43ade0.getXSpan() * local5_1_m835644d70f43ade0.getYSpan() * local5_1_m835644d70f43ade0.getZSpan();
      if (local8_4_m835644d70f43ade0 > 32768) {
         throw ERROR_AREA_TOO_LARGE.create(32768, local8_4_m835644d70f43ade0);
      }

      RegistryAccess local9_6_m835644d70f43ade0 = arg0_m835644d70f43ade0.registryAccess();
      int local10_7_m835644d70f43ade0 = 0;

      for (int local11_8_m835644d70f43ade0 = local5_1_m835644d70f43ade0.minZ();
         local11_8_m835644d70f43ade0 <= local5_1_m835644d70f43ade0.maxZ();
         local11_8_m835644d70f43ade0++
      ) {
         for (int local12_9_m835644d70f43ade0 = local5_1_m835644d70f43ade0.minY();
            local12_9_m835644d70f43ade0 <= local5_1_m835644d70f43ade0.maxY();
            local12_9_m835644d70f43ade0++
         ) {
            for (int local13_10_m835644d70f43ade0 = local5_1_m835644d70f43ade0.minX();
               local13_10_m835644d70f43ade0 <= local5_1_m835644d70f43ade0.maxX();
               local13_10_m835644d70f43ade0++
            ) {
               BlockPos local14_11_m835644d70f43ade0 = new BlockPos(local13_10_m835644d70f43ade0, local12_9_m835644d70f43ade0, local11_8_m835644d70f43ade0);
               BlockPos local15_12_m835644d70f43ade0 = local14_11_m835644d70f43ade0.offset(local7_3_m835644d70f43ade0);
               BlockState local16_13_m835644d70f43ade0 = arg0_m835644d70f43ade0.getBlockState(local14_11_m835644d70f43ade0);
               if (!arg4_m835644d70f43ade0 || !local16_13_m835644d70f43ade0.is(Blocks.AIR)) {
                  if (local16_13_m835644d70f43ade0 != arg0_m835644d70f43ade0.getBlockState(local15_12_m835644d70f43ade0)) {
                     return OptionalInt.empty();
                  }

                  BlockEntity local17_16_m835644d70f43ade0 = arg0_m835644d70f43ade0.getBlockEntity(local14_11_m835644d70f43ade0);
                  BlockEntity local18_17_m835644d70f43ade0 = arg0_m835644d70f43ade0.getBlockEntity(local15_12_m835644d70f43ade0);
                  if (local17_16_m835644d70f43ade0 != null) {
                     if (local18_17_m835644d70f43ade0 == null) {
                        return OptionalInt.empty();
                     }

                     if (local18_17_m835644d70f43ade0.getType() != local17_16_m835644d70f43ade0.getType()) {
                        return OptionalInt.empty();
                     }

                     if (!local17_16_m835644d70f43ade0.components().equals(local18_17_m835644d70f43ade0.components())) {
                        return OptionalInt.empty();
                     }

                     CompoundTag local19_21_m835644d70f43ade0 = local17_16_m835644d70f43ade0.saveCustomOnly(local9_6_m835644d70f43ade0);
                     CompoundTag local20_22_m835644d70f43ade0 = local18_17_m835644d70f43ade0.saveCustomOnly(local9_6_m835644d70f43ade0);
                     if (!local19_21_m835644d70f43ade0.equals(local20_22_m835644d70f43ade0)) {
                        return OptionalInt.empty();
                     }
                  }

                  local10_7_m835644d70f43ade0++;
               }
            }
         }
      }

      return OptionalInt.of(local10_7_m835644d70f43ade0);
   }

   private static ArgumentBuilder<CommandSourceStack, ?> addConditionals(
      CommandNode<CommandSourceStack> arg0_m5317e7d7aefa7431,
      LiteralArgumentBuilder<CommandSourceStack> arg1_m5317e7d7aefa7431,
      boolean arg2_m5317e7d7aefa7431,
      CommandBuildContext arg3_m5317e7d7aefa7431
   ) {
      arg1_m5317e7d7aefa7431.then(
            Commands.literal("block")
               .then(
                  Commands.argument("pos", BlockPosArgument.blockPos())
                     .then(
                        addConditional(
                           arg0_m5317e7d7aefa7431,
                           Commands.argument("block", BlockPredicateArgument.blockPredicate(arg3_m5317e7d7aefa7431)),
                           arg2_m5317e7d7aefa7431,
                           arg0_m735ee394e56141ab -> BlockPredicateArgument.getBlockPredicate(arg0_m735ee394e56141ab, "block")
                              .test(
                                 new BlockInWorld(
                                    arg0_m735ee394e56141ab.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(arg0_m735ee394e56141ab, "pos"), true
                                 )
                              )
                        )
                     )
               )
         )
         .then(
            Commands.literal("biome")
               .then(
                  Commands.argument("pos", BlockPosArgument.blockPos())
                     .then(
                        addConditional(
                           arg0_m5317e7d7aefa7431,
                           Commands.argument("biome", ResourceOrTagArgument.resourceOrTag(arg3_m5317e7d7aefa7431, Registries.BIOME)),
                           arg2_m5317e7d7aefa7431,
                           arg0_m4f3775caf2ff6d89 -> ResourceOrTagArgument.getResourceOrTag(arg0_m4f3775caf2ff6d89, "biome", Registries.BIOME)
                              .test(arg0_m4f3775caf2ff6d89.getSource().getLevel().getBiome(BlockPosArgument.getLoadedBlockPos(arg0_m4f3775caf2ff6d89, "pos")))
                        )
                     )
               )
         )
         .then(
            Commands.literal("loaded")
               .then(
                  addConditional(
                     arg0_m5317e7d7aefa7431,
                     Commands.argument("pos", BlockPosArgument.blockPos()),
                     arg2_m5317e7d7aefa7431,
                     arg0_m890ba551043204c3 -> isChunkLoaded(
                        arg0_m890ba551043204c3.getSource().getLevel(), BlockPosArgument.getBlockPos(arg0_m890ba551043204c3, "pos")
                     )
                  )
               )
         )
         .then(
            Commands.literal("dimension")
               .then(
                  addConditional(
                     arg0_m5317e7d7aefa7431,
                     Commands.argument("dimension", DimensionArgument.dimension()),
                     arg2_m5317e7d7aefa7431,
                     arg0_mf844cbf9b7c945b0 -> DimensionArgument.getDimension(arg0_mf844cbf9b7c945b0, "dimension")
                        == arg0_mf844cbf9b7c945b0.getSource().getLevel()
                  )
               )
         )
         .then(
            Commands.literal("score")
               .then(
                  Commands.argument("target", ScoreHolderArgument.scoreHolder())
                     .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                     .then(
                        Commands.argument("targetObjective", ObjectiveArgument.objective())
                           .then(
                              Commands.literal("=")
                                 .then(
                                    Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                       .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                       .then(
                                          addConditional(
                                             arg0_m5317e7d7aefa7431,
                                             Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                             arg2_m5317e7d7aefa7431,
                                             arg0_m2cc10fa4f1ce59c4 -> checkScore(
                                                arg0_m2cc10fa4f1ce59c4,
                                                (arg0_m090a5a71c23667b4, arg1_m090a5a71c23667b4) -> arg0_m090a5a71c23667b4 == arg1_m090a5a71c23667b4
                                             )
                                          )
                                       )
                                 )
                           )
                           .then(
                              Commands.literal("<")
                                 .then(
                                    Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                       .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                       .then(
                                          addConditional(
                                             arg0_m5317e7d7aefa7431,
                                             Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                             arg2_m5317e7d7aefa7431,
                                             arg0_m47c811c7f853a009 -> checkScore(
                                                arg0_m47c811c7f853a009,
                                                (arg0_mddf555b71b52f1f1, arg1_mddf555b71b52f1f1) -> arg0_mddf555b71b52f1f1 < arg1_mddf555b71b52f1f1
                                             )
                                          )
                                       )
                                 )
                           )
                           .then(
                              Commands.literal("<=")
                                 .then(
                                    Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                       .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                       .then(
                                          addConditional(
                                             arg0_m5317e7d7aefa7431,
                                             Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                             arg2_m5317e7d7aefa7431,
                                             arg0_m6523fd4fc7b39380 -> checkScore(
                                                arg0_m6523fd4fc7b39380,
                                                (arg0_m9a205a0f3759c807, arg1_m9a205a0f3759c807) -> arg0_m9a205a0f3759c807 <= arg1_m9a205a0f3759c807
                                             )
                                          )
                                       )
                                 )
                           )
                           .then(
                              Commands.literal(">")
                                 .then(
                                    Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                       .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                       .then(
                                          addConditional(
                                             arg0_m5317e7d7aefa7431,
                                             Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                             arg2_m5317e7d7aefa7431,
                                             arg0_mcb2c238a907171ba -> checkScore(
                                                arg0_mcb2c238a907171ba,
                                                (arg0_m5d4798ea0d5ffaf6, arg1_m5d4798ea0d5ffaf6) -> arg0_m5d4798ea0d5ffaf6 > arg1_m5d4798ea0d5ffaf6
                                             )
                                          )
                                       )
                                 )
                           )
                           .then(
                              Commands.literal(">=")
                                 .then(
                                    Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                       .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                       .then(
                                          addConditional(
                                             arg0_m5317e7d7aefa7431,
                                             Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                             arg2_m5317e7d7aefa7431,
                                             arg0_mb1f2fbc17033da44 -> checkScore(
                                                arg0_mb1f2fbc17033da44,
                                                (arg0_m5aaacf176552bee1, arg1_m5aaacf176552bee1) -> arg0_m5aaacf176552bee1 >= arg1_m5aaacf176552bee1
                                             )
                                          )
                                       )
                                 )
                           )
                           .then(
                              Commands.literal("matches")
                                 .then(
                                    addConditional(
                                       arg0_m5317e7d7aefa7431,
                                       Commands.argument("range", RangeArgument.intRange()),
                                       arg2_m5317e7d7aefa7431,
                                       arg0_m301e099dd0d83880 -> checkScore(
                                          arg0_m301e099dd0d83880, RangeArgument.Ints.getRange(arg0_m301e099dd0d83880, "range")
                                       )
                                    )
                                 )
                           )
                     )
               )
         )
         .then(
            Commands.literal("blocks")
               .then(
                  Commands.argument("start", BlockPosArgument.blockPos())
                     .then(
                        Commands.argument("end", BlockPosArgument.blockPos())
                           .then(
                              Commands.argument("destination", BlockPosArgument.blockPos())
                                 .then(addIfBlocksConditional(arg0_m5317e7d7aefa7431, Commands.literal("all"), arg2_m5317e7d7aefa7431, false))
                                 .then(addIfBlocksConditional(arg0_m5317e7d7aefa7431, Commands.literal("masked"), arg2_m5317e7d7aefa7431, true))
                           )
                     )
               )
         )
         .then(
            Commands.literal("entity")
               .then(
                  Commands.argument("entities", EntityArgument.entities())
                     .fork(
                        arg0_m5317e7d7aefa7431,
                        arg1_m8380432ce0004070 -> expect(
                           arg1_m8380432ce0004070, arg2_m5317e7d7aefa7431, !EntityArgument.getOptionalEntities(arg1_m8380432ce0004070, "entities").isEmpty()
                        )
                     )
                     .executes(
                        createNumericConditionalHandler(
                           arg2_m5317e7d7aefa7431, arg0_mb264c32c97518a1a -> EntityArgument.getOptionalEntities(arg0_mb264c32c97518a1a, "entities").size()
                        )
                     )
               )
         )
         .then(
            Commands.literal("predicate")
               .then(
                  addConditional(
                     arg0_m5317e7d7aefa7431,
                     Commands.argument("predicate", ResourceOrIdArgument.lootPredicate(arg3_m5317e7d7aefa7431)).suggests(SUGGEST_PREDICATE),
                     arg2_m5317e7d7aefa7431,
                     arg0_m01dd7ad1b8b673e6 -> checkCustomPredicate(
                        arg0_m01dd7ad1b8b673e6.getSource(), ResourceOrIdArgument.getLootPredicate(arg0_m01dd7ad1b8b673e6, "predicate")
                     )
                  )
               )
         )
         .then(
            Commands.literal("function")
               .then(
                  Commands.argument("name", FunctionArgument.functions())
                     .suggests(FunctionCommand.SUGGEST_FUNCTION)
                     .fork(arg0_m5317e7d7aefa7431, new ExecuteCommand.ExecuteIfFunctionCustomModifier(arg2_m5317e7d7aefa7431))
               )
         )
         .then(
            Commands.literal("items")
               .then(
                  Commands.literal("entity")
                     .then(
                        Commands.argument("entities", EntityArgument.entities())
                           .then(
                              Commands.argument("slots", SlotsArgument.slots())
                                 .then(
                                    Commands.argument("item_predicate", ItemPredicateArgument.itemPredicate(arg3_m5317e7d7aefa7431))
                                       .fork(
                                          arg0_m5317e7d7aefa7431,
                                          arg1_m4d35f4722410377f -> expect(
                                             arg1_m4d35f4722410377f,
                                             arg2_m5317e7d7aefa7431,
                                             countItems(
                                                   EntityArgument.getEntities(arg1_m4d35f4722410377f, "entities"),
                                                   SlotsArgument.getSlots(arg1_m4d35f4722410377f, "slots"),
                                                   ItemPredicateArgument.getItemPredicate(arg1_m4d35f4722410377f, "item_predicate")
                                                )
                                                > 0
                                          )
                                       )
                                       .executes(
                                          createNumericConditionalHandler(
                                             arg2_m5317e7d7aefa7431,
                                             arg0_mdb9172fe77b83248 -> countItems(
                                                EntityArgument.getEntities(arg0_mdb9172fe77b83248, "entities"),
                                                SlotsArgument.getSlots(arg0_mdb9172fe77b83248, "slots"),
                                                ItemPredicateArgument.getItemPredicate(arg0_mdb9172fe77b83248, "item_predicate")
                                             )
                                          )
                                       )
                                 )
                           )
                     )
               )
               .then(
                  Commands.literal("block")
                     .then(
                        Commands.argument("pos", BlockPosArgument.blockPos())
                           .then(
                              Commands.argument("slots", SlotsArgument.slots())
                                 .then(
                                    Commands.argument("item_predicate", ItemPredicateArgument.itemPredicate(arg3_m5317e7d7aefa7431))
                                       .fork(
                                          arg0_m5317e7d7aefa7431,
                                          arg1_m4fde398ae49be47e -> expect(
                                             arg1_m4fde398ae49be47e,
                                             arg2_m5317e7d7aefa7431,
                                             countItems(
                                                   arg1_m4fde398ae49be47e.getSource(),
                                                   BlockPosArgument.getLoadedBlockPos(arg1_m4fde398ae49be47e, "pos"),
                                                   SlotsArgument.getSlots(arg1_m4fde398ae49be47e, "slots"),
                                                   ItemPredicateArgument.getItemPredicate(arg1_m4fde398ae49be47e, "item_predicate")
                                                )
                                                > 0
                                          )
                                       )
                                       .executes(
                                          createNumericConditionalHandler(
                                             arg2_m5317e7d7aefa7431,
                                             arg0_m07e37ae09c40eebb -> countItems(
                                                arg0_m07e37ae09c40eebb.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(arg0_m07e37ae09c40eebb, "pos"),
                                                SlotsArgument.getSlots(arg0_m07e37ae09c40eebb, "slots"),
                                                ItemPredicateArgument.getItemPredicate(arg0_m07e37ae09c40eebb, "item_predicate")
                                             )
                                          )
                                       )
                                 )
                           )
                     )
               )
         );

      for (DataCommands.DataProvider local5_2_m5317e7d7aefa7431 : DataCommands.SOURCE_PROVIDERS) {
         arg1_m5317e7d7aefa7431.then(
            local5_2_m5317e7d7aefa7431.wrap(
               Commands.literal("data"),
               arg3_ma4f3944907bfaf95 -> arg3_ma4f3944907bfaf95.then(
                  Commands.argument("path", NbtPathArgument.nbtPath())
                     .fork(
                        arg0_m5317e7d7aefa7431,
                        arg2_m226005a507d05afe -> expect(
                           arg2_m226005a507d05afe,
                           arg2_m5317e7d7aefa7431,
                           checkMatchingData(local5_2_m5317e7d7aefa7431.access(arg2_m226005a507d05afe), NbtPathArgument.getPath(arg2_m226005a507d05afe, "path"))
                              > 0
                        )
                     )
                     .executes(
                        createNumericConditionalHandler(
                           arg2_m5317e7d7aefa7431,
                           arg1_m1a3cc4754afdf5cf -> checkMatchingData(
                              local5_2_m5317e7d7aefa7431.access(arg1_m1a3cc4754afdf5cf), NbtPathArgument.getPath(arg1_m1a3cc4754afdf5cf, "path")
                           )
                        )
                     )
               )
            )
         );
      }

      return arg1_m5317e7d7aefa7431;
   }

   private static ArgumentBuilder<CommandSourceStack, ?> addConditional(
      CommandNode<CommandSourceStack> arg0_m8e0fbc93d1a14fd5,
      ArgumentBuilder<CommandSourceStack, ?> arg1_m8e0fbc93d1a14fd5,
      boolean arg2_m8e0fbc93d1a14fd5,
      ExecuteCommand.CommandPredicate arg3_m8e0fbc93d1a14fd5
   ) {
      return arg1_m8e0fbc93d1a14fd5.fork(
            arg0_m8e0fbc93d1a14fd5,
            arg2_m6e2e8b1a93446631 -> expect(arg2_m6e2e8b1a93446631, arg2_m8e0fbc93d1a14fd5, arg3_m8e0fbc93d1a14fd5.test(arg2_m6e2e8b1a93446631))
         )
         .executes(arg2_m27a43eef00377add -> {
            if (arg2_m8e0fbc93d1a14fd5 == arg3_m8e0fbc93d1a14fd5.test(arg2_m27a43eef00377add)) {
               arg2_m27a43eef00377add.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
               return 1;
            } else {
               throw ERROR_CONDITIONAL_FAILED.create();
            }
         });
   }

   private static RedirectModifier<CommandSourceStack> expandOneToOneEntityRelation(Function<Entity, Optional<Entity>> arg0_m940095212a23e109) {
      return arg1_mcd9135e19be2c626 -> {
         CommandSourceStack local2_1_mcd9135e19be2c626 = arg1_mcd9135e19be2c626.getSource();
         Entity local3_2_mcd9135e19be2c626 = local2_1_mcd9135e19be2c626.getEntity();
         return local3_2_mcd9135e19be2c626 == null
            ? List.of()
            : arg0_m940095212a23e109.apply(local3_2_mcd9135e19be2c626)
               .filter(arg0_m86105254f212d0a5 -> !arg0_m86105254f212d0a5.isRemoved())
               .map(arg1_m42b8df14ed636bd5 -> List.of(local2_1_mcd9135e19be2c626.withEntity(arg1_m42b8df14ed636bd5)))
               .orElse(List.of());
      };
   }

   @FunctionalInterface
   public interface CommandGetter<T, R> {
      R get(CommandContext<T> var1) throws CommandSyntaxException;
   }

   @FunctionalInterface
   interface CommandNumericPredicate {
      int test(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;
   }

   @FunctionalInterface
   interface CommandPredicate {
      boolean test(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;
   }

   static class ExecuteIfFunctionCustomModifier implements CustomModifierExecutor.ModifierAdapter<CommandSourceStack> {
      private final IntPredicate check;

      public void apply(
         CommandSourceStack arg0_m2ababca57bd39764,
         List<CommandSourceStack> arg1_m2ababca57bd39764,
         ContextChain<CommandSourceStack> arg2_m2ababca57bd39764,
         ChainModifiers arg3_m2ababca57bd39764,
         ExecutionControl<CommandSourceStack> arg4_m2ababca57bd39764
      ) {
         ExecuteCommand.scheduleFunctionConditionsAndTest(
            arg0_m2ababca57bd39764,
            arg1_m2ababca57bd39764,
            FunctionCommand::modifySenderForExecution,
            this.check,
            arg2_m2ababca57bd39764,
            null,
            arg4_m2ababca57bd39764,
            arg0_mec48fc426fb1ee5f -> FunctionArgument.getFunctions(arg0_mec48fc426fb1ee5f, "name"),
            arg3_m2ababca57bd39764
         );
      }

      ExecuteIfFunctionCustomModifier(boolean arg0_m1b6fdf46b0d5ccd4) {
         this.check = arg0_m1b6fdf46b0d5ccd4 ? arg0_mf1baccd6063cb28b -> arg0_mf1baccd6063cb28b != 0 : arg0_md4254bd3ca08cf7e -> arg0_md4254bd3ca08cf7e == 0;
      }
   }

   @FunctionalInterface
   interface IntBiPredicate {
      boolean test(int var1, int var2);
   }
}
