package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class CloneCommands {
   private static final SimpleCommandExceptionType ERROR_OVERLAP = new SimpleCommandExceptionType(Component.translatable("commands.clone.overlap"));
   private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(
      (arg0_m55957268c2103a96, arg1_m55957268c2103a96) -> Component.translatableEscape("commands.clone.toobig", arg0_m55957268c2103a96, arg1_m55957268c2103a96)
   );
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.clone.failed"));
   public static final Predicate<BlockInWorld> FILTER_AIR = arg0_m167fbfc894b2f231 -> !arg0_m167fbfc894b2f231.getState().isAir();

   private static CloneCommands.DimensionAndPosition getLoadedDimensionAndPosition(
      CommandContext<CommandSourceStack> arg0_m77de9c77289da32e, ServerLevel arg1_m77de9c77289da32e, String arg2_m77de9c77289da32e
   ) throws CommandSyntaxException {
      BlockPos local3_1_m77de9c77289da32e = BlockPosArgument.getLoadedBlockPos(arg0_m77de9c77289da32e, arg1_m77de9c77289da32e, arg2_m77de9c77289da32e);
      return new CloneCommands.DimensionAndPosition(arg1_m77de9c77289da32e, local3_1_m77de9c77289da32e);
   }

   private static ArgumentBuilder<CommandSourceStack, ?> destinationAndModeSuffix(
      CommandBuildContext arg0_mdcfe2623d80677d3,
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, ServerLevel> arg1_mdcfe2623d80677d3,
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, ServerLevel> arg2_mdcfe2623d80677d3
   ) {
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> local3_1_mdcfe2623d80677d3 = arg1_m5aa5fe0d50449871 -> getLoadedDimensionAndPosition(
         arg1_m5aa5fe0d50449871, arg1_mdcfe2623d80677d3.apply(arg1_m5aa5fe0d50449871), "begin"
      );
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> local4_2_mdcfe2623d80677d3 = arg1_mead08cc6b3c8ef75 -> getLoadedDimensionAndPosition(
         arg1_mead08cc6b3c8ef75, arg1_mdcfe2623d80677d3.apply(arg1_mead08cc6b3c8ef75), "end"
      );
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> local5_3_mdcfe2623d80677d3 = arg1_mad62e443b9bae4bf -> getLoadedDimensionAndPosition(
         arg1_mad62e443b9bae4bf, arg2_mdcfe2623d80677d3.apply(arg1_mad62e443b9bae4bf), "destination"
      );
      return Commands.argument("destination", BlockPosArgument.blockPos())
         .executes(
            arg3_m646340bbc36b01c8 -> clone(
               arg3_m646340bbc36b01c8.getSource(),
               local3_1_mdcfe2623d80677d3.apply(arg3_m646340bbc36b01c8),
               local4_2_mdcfe2623d80677d3.apply(arg3_m646340bbc36b01c8),
               local5_3_mdcfe2623d80677d3.apply(arg3_m646340bbc36b01c8),
               arg0_m1aec21cd2e2292cc -> true,
               CloneCommands.Mode.NORMAL
            )
         )
         .then(
            wrapWithCloneMode(
               local3_1_mdcfe2623d80677d3,
               local4_2_mdcfe2623d80677d3,
               local5_3_mdcfe2623d80677d3,
               arg0_mb0e7d91a11135eea -> arg0_m36ffb131eed51791 -> true,
               Commands.literal("replace")
                  .executes(
                     arg3_ma91b3bb6d9c8bdff -> clone(
                        arg3_ma91b3bb6d9c8bdff.getSource(),
                        local3_1_mdcfe2623d80677d3.apply(arg3_ma91b3bb6d9c8bdff),
                        local4_2_mdcfe2623d80677d3.apply(arg3_ma91b3bb6d9c8bdff),
                        local5_3_mdcfe2623d80677d3.apply(arg3_ma91b3bb6d9c8bdff),
                        arg0_m3ca35b02fa6a7367 -> true,
                        CloneCommands.Mode.NORMAL
                     )
                  )
            )
         )
         .then(
            wrapWithCloneMode(
               local3_1_mdcfe2623d80677d3,
               local4_2_mdcfe2623d80677d3,
               local5_3_mdcfe2623d80677d3,
               arg0_mbbde66698385c13a -> FILTER_AIR,
               Commands.literal("masked")
                  .executes(
                     arg3_m58aa2821e984016a -> clone(
                        arg3_m58aa2821e984016a.getSource(),
                        local3_1_mdcfe2623d80677d3.apply(arg3_m58aa2821e984016a),
                        local4_2_mdcfe2623d80677d3.apply(arg3_m58aa2821e984016a),
                        local5_3_mdcfe2623d80677d3.apply(arg3_m58aa2821e984016a),
                        FILTER_AIR,
                        CloneCommands.Mode.NORMAL
                     )
                  )
            )
         )
         .then(
            Commands.literal("filtered")
               .then(
                  wrapWithCloneMode(
                     local3_1_mdcfe2623d80677d3,
                     local4_2_mdcfe2623d80677d3,
                     local5_3_mdcfe2623d80677d3,
                     arg0_md29158240fa59532 -> BlockPredicateArgument.getBlockPredicate(arg0_md29158240fa59532, "filter"),
                     Commands.argument("filter", BlockPredicateArgument.blockPredicate(arg0_mdcfe2623d80677d3))
                        .executes(
                           arg3_m58b6b1b83a9fe026 -> clone(
                              arg3_m58b6b1b83a9fe026.getSource(),
                              local3_1_mdcfe2623d80677d3.apply(arg3_m58b6b1b83a9fe026),
                              local4_2_mdcfe2623d80677d3.apply(arg3_m58b6b1b83a9fe026),
                              local5_3_mdcfe2623d80677d3.apply(arg3_m58b6b1b83a9fe026),
                              BlockPredicateArgument.getBlockPredicate(arg3_m58b6b1b83a9fe026, "filter"),
                              CloneCommands.Mode.NORMAL
                           )
                        )
                  )
               )
         );
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m68402c7d4efd5838, CommandBuildContext arg1_m68402c7d4efd5838) {
      arg0_m68402c7d4efd5838.register(
         Commands.literal("clone")
            .requires(arg0_m9a804cf0f326073f -> arg0_m9a804cf0f326073f.hasPermission(2))
            .then(beginEndDestinationAndModeSuffix(arg1_m68402c7d4efd5838, arg0_m6af36372237450e4 -> arg0_m6af36372237450e4.getSource().getLevel()))
            .then(
               Commands.literal("from")
                  .then(
                     Commands.argument("sourceDimension", DimensionArgument.dimension())
                        .then(
                           beginEndDestinationAndModeSuffix(
                              arg1_m68402c7d4efd5838, arg0_m2c54171619a5b56b -> DimensionArgument.getDimension(arg0_m2c54171619a5b56b, "sourceDimension")
                           )
                        )
                  )
            )
      );
   }

   private static ArgumentBuilder<CommandSourceStack, ?> beginEndDestinationAndModeSuffix(
      CommandBuildContext arg0_m9cabde72b15e5b35, CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, ServerLevel> arg1_m9cabde72b15e5b35
   ) {
      return Commands.argument("begin", BlockPosArgument.blockPos())
         .then(
            Commands.argument("end", BlockPosArgument.blockPos())
               .then(
                  destinationAndModeSuffix(
                     arg0_m9cabde72b15e5b35, arg1_m9cabde72b15e5b35, arg0_m7c46fcb42cedbbd4 -> arg0_m7c46fcb42cedbbd4.getSource().getLevel()
                  )
               )
               .then(
                  Commands.literal("to")
                     .then(
                        Commands.argument("targetDimension", DimensionArgument.dimension())
                           .then(
                              destinationAndModeSuffix(
                                 arg0_m9cabde72b15e5b35,
                                 arg1_m9cabde72b15e5b35,
                                 arg0_md10f926d07837e3e -> DimensionArgument.getDimension(arg0_md10f926d07837e3e, "targetDimension")
                              )
                           )
                     )
               )
         );
   }

   private static int clone(
      CommandSourceStack arg0_m5370c92bfce0ba97,
      CloneCommands.DimensionAndPosition arg1_m5370c92bfce0ba97,
      CloneCommands.DimensionAndPosition arg2_m5370c92bfce0ba97,
      CloneCommands.DimensionAndPosition arg3_m5370c92bfce0ba97,
      Predicate<BlockInWorld> arg4_m5370c92bfce0ba97,
      CloneCommands.Mode arg5_m5370c92bfce0ba97
   ) throws CommandSyntaxException {
      BlockPos local6_1_m5370c92bfce0ba97 = arg1_m5370c92bfce0ba97.position();
      BlockPos local7_2_m5370c92bfce0ba97 = arg2_m5370c92bfce0ba97.position();
      BoundingBox local8_3_m5370c92bfce0ba97 = BoundingBox.fromCorners(local6_1_m5370c92bfce0ba97, local7_2_m5370c92bfce0ba97);
      BlockPos local9_4_m5370c92bfce0ba97 = arg3_m5370c92bfce0ba97.position();
      BlockPos local10_5_m5370c92bfce0ba97 = local9_4_m5370c92bfce0ba97.offset(local8_3_m5370c92bfce0ba97.getLength());
      BoundingBox local11_6_m5370c92bfce0ba97 = BoundingBox.fromCorners(local9_4_m5370c92bfce0ba97, local10_5_m5370c92bfce0ba97);
      ServerLevel local12_7_m5370c92bfce0ba97 = arg1_m5370c92bfce0ba97.dimension();
      ServerLevel local13_8_m5370c92bfce0ba97 = arg3_m5370c92bfce0ba97.dimension();
      if (!arg5_m5370c92bfce0ba97.canOverlap()
         && local12_7_m5370c92bfce0ba97 == local13_8_m5370c92bfce0ba97
         && local11_6_m5370c92bfce0ba97.intersects(local8_3_m5370c92bfce0ba97)) {
         throw ERROR_OVERLAP.create();
      }

      int local14_10_m5370c92bfce0ba97 = local8_3_m5370c92bfce0ba97.getXSpan() * local8_3_m5370c92bfce0ba97.getYSpan() * local8_3_m5370c92bfce0ba97.getZSpan();
      int local15_11_m5370c92bfce0ba97 = arg0_m5370c92bfce0ba97.getLevel().getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
      if (local14_10_m5370c92bfce0ba97 > local15_11_m5370c92bfce0ba97) {
         throw ERROR_AREA_TOO_LARGE.create(local15_11_m5370c92bfce0ba97, local14_10_m5370c92bfce0ba97);
      }

      if (local12_7_m5370c92bfce0ba97.hasChunksAt(local6_1_m5370c92bfce0ba97, local7_2_m5370c92bfce0ba97)
         && local13_8_m5370c92bfce0ba97.hasChunksAt(local9_4_m5370c92bfce0ba97, local10_5_m5370c92bfce0ba97)) {
         List<CloneCommands.CloneBlockInfo> local16_13_m5370c92bfce0ba97 = Lists.newArrayList();
         List<CloneCommands.CloneBlockInfo> local17_14_m5370c92bfce0ba97 = Lists.newArrayList();
         List<CloneCommands.CloneBlockInfo> local18_15_m5370c92bfce0ba97 = Lists.newArrayList();
         Deque<BlockPos> local19_16_m5370c92bfce0ba97 = Lists.newLinkedList();
         BlockPos local20_17_m5370c92bfce0ba97 = new BlockPos(
            local11_6_m5370c92bfce0ba97.minX() - local8_3_m5370c92bfce0ba97.minX(),
            local11_6_m5370c92bfce0ba97.minY() - local8_3_m5370c92bfce0ba97.minY(),
            local11_6_m5370c92bfce0ba97.minZ() - local8_3_m5370c92bfce0ba97.minZ()
         );

         for (int local21_18_m5370c92bfce0ba97 = local8_3_m5370c92bfce0ba97.minZ();
            local21_18_m5370c92bfce0ba97 <= local8_3_m5370c92bfce0ba97.maxZ();
            local21_18_m5370c92bfce0ba97++
         ) {
            for (int local22_19_m5370c92bfce0ba97 = local8_3_m5370c92bfce0ba97.minY();
               local22_19_m5370c92bfce0ba97 <= local8_3_m5370c92bfce0ba97.maxY();
               local22_19_m5370c92bfce0ba97++
            ) {
               for (int local23_20_m5370c92bfce0ba97 = local8_3_m5370c92bfce0ba97.minX();
                  local23_20_m5370c92bfce0ba97 <= local8_3_m5370c92bfce0ba97.maxX();
                  local23_20_m5370c92bfce0ba97++
               ) {
                  BlockPos local24_21_m5370c92bfce0ba97 = new BlockPos(local23_20_m5370c92bfce0ba97, local22_19_m5370c92bfce0ba97, local21_18_m5370c92bfce0ba97);
                  BlockPos local25_22_m5370c92bfce0ba97 = local24_21_m5370c92bfce0ba97.offset(local20_17_m5370c92bfce0ba97);
                  BlockInWorld local26_23_m5370c92bfce0ba97 = new BlockInWorld(local12_7_m5370c92bfce0ba97, local24_21_m5370c92bfce0ba97, false);
                  BlockState local27_24_m5370c92bfce0ba97 = local26_23_m5370c92bfce0ba97.getState();
                  if (arg4_m5370c92bfce0ba97.test(local26_23_m5370c92bfce0ba97)) {
                     BlockEntity local28_25_m5370c92bfce0ba97 = local12_7_m5370c92bfce0ba97.getBlockEntity(local24_21_m5370c92bfce0ba97);
                     if (local28_25_m5370c92bfce0ba97 != null) {
                        CloneCommands.CloneBlockEntityInfo local29_26_m5370c92bfce0ba97 = new CloneCommands.CloneBlockEntityInfo(
                           local28_25_m5370c92bfce0ba97.saveCustomOnly(arg0_m5370c92bfce0ba97.registryAccess()), local28_25_m5370c92bfce0ba97.components()
                        );
                        local17_14_m5370c92bfce0ba97.add(
                           new CloneCommands.CloneBlockInfo(local25_22_m5370c92bfce0ba97, local27_24_m5370c92bfce0ba97, local29_26_m5370c92bfce0ba97)
                        );
                        local19_16_m5370c92bfce0ba97.addLast(local24_21_m5370c92bfce0ba97);
                     } else if (!local27_24_m5370c92bfce0ba97.isSolidRender()
                        && !local27_24_m5370c92bfce0ba97.isCollisionShapeFullBlock(local12_7_m5370c92bfce0ba97, local24_21_m5370c92bfce0ba97)) {
                        local18_15_m5370c92bfce0ba97.add(new CloneCommands.CloneBlockInfo(local25_22_m5370c92bfce0ba97, local27_24_m5370c92bfce0ba97, null));
                        local19_16_m5370c92bfce0ba97.addFirst(local24_21_m5370c92bfce0ba97);
                     } else {
                        local16_13_m5370c92bfce0ba97.add(new CloneCommands.CloneBlockInfo(local25_22_m5370c92bfce0ba97, local27_24_m5370c92bfce0ba97, null));
                        local19_16_m5370c92bfce0ba97.addLast(local24_21_m5370c92bfce0ba97);
                     }
                  }
               }
            }
         }

         if (arg5_m5370c92bfce0ba97 == CloneCommands.Mode.MOVE) {
            for (BlockPos local22_35_m5370c92bfce0ba97 : local19_16_m5370c92bfce0ba97) {
               BlockEntity local23_36_m5370c92bfce0ba97 = local12_7_m5370c92bfce0ba97.getBlockEntity(local22_35_m5370c92bfce0ba97);
               Clearable.tryClear(local23_36_m5370c92bfce0ba97);
               local12_7_m5370c92bfce0ba97.setBlock(local22_35_m5370c92bfce0ba97, Blocks.BARRIER.defaultBlockState(), 2);
            }

            for (BlockPos local22_40_m5370c92bfce0ba97 : local19_16_m5370c92bfce0ba97) {
               local12_7_m5370c92bfce0ba97.setBlock(local22_40_m5370c92bfce0ba97, Blocks.AIR.defaultBlockState(), 3);
            }
         }

         List<CloneCommands.CloneBlockInfo> local21_43_m5370c92bfce0ba97 = Lists.newArrayList();
         local21_43_m5370c92bfce0ba97.addAll(local16_13_m5370c92bfce0ba97);
         local21_43_m5370c92bfce0ba97.addAll(local17_14_m5370c92bfce0ba97);
         local21_43_m5370c92bfce0ba97.addAll(local18_15_m5370c92bfce0ba97);
         List<CloneCommands.CloneBlockInfo> local22_44_m5370c92bfce0ba97 = Lists.reverse(local21_43_m5370c92bfce0ba97);

         for (CloneCommands.CloneBlockInfo local24_46_m5370c92bfce0ba97 : local22_44_m5370c92bfce0ba97) {
            BlockEntity local25_47_m5370c92bfce0ba97 = local13_8_m5370c92bfce0ba97.getBlockEntity(local24_46_m5370c92bfce0ba97.pos);
            Clearable.tryClear(local25_47_m5370c92bfce0ba97);
            local13_8_m5370c92bfce0ba97.setBlock(local24_46_m5370c92bfce0ba97.pos, Blocks.BARRIER.defaultBlockState(), 2);
         }

         int local23_50_m5370c92bfce0ba97 = 0;

         for (CloneCommands.CloneBlockInfo local25_52_m5370c92bfce0ba97 : local21_43_m5370c92bfce0ba97) {
            if (local13_8_m5370c92bfce0ba97.setBlock(local25_52_m5370c92bfce0ba97.pos, local25_52_m5370c92bfce0ba97.state, 2)) {
               local23_50_m5370c92bfce0ba97++;
            }
         }

         for (CloneCommands.CloneBlockInfo local25_56_m5370c92bfce0ba97 : local17_14_m5370c92bfce0ba97) {
            BlockEntity local26_57_m5370c92bfce0ba97 = local13_8_m5370c92bfce0ba97.getBlockEntity(local25_56_m5370c92bfce0ba97.pos);
            if (local25_56_m5370c92bfce0ba97.blockEntityInfo != null && local26_57_m5370c92bfce0ba97 != null) {
               local26_57_m5370c92bfce0ba97.loadCustomOnly(local25_56_m5370c92bfce0ba97.blockEntityInfo.tag, local13_8_m5370c92bfce0ba97.registryAccess());
               local26_57_m5370c92bfce0ba97.setComponents(local25_56_m5370c92bfce0ba97.blockEntityInfo.components);
               local26_57_m5370c92bfce0ba97.setChanged();
            }

            local13_8_m5370c92bfce0ba97.setBlock(local25_56_m5370c92bfce0ba97.pos, local25_56_m5370c92bfce0ba97.state, 2);
         }

         for (CloneCommands.CloneBlockInfo local25_62_m5370c92bfce0ba97 : local22_44_m5370c92bfce0ba97) {
            local13_8_m5370c92bfce0ba97.blockUpdated(local25_62_m5370c92bfce0ba97.pos, local25_62_m5370c92bfce0ba97.state.getBlock());
         }

         local13_8_m5370c92bfce0ba97.getBlockTicks()
            .copyAreaFrom(local12_7_m5370c92bfce0ba97.getBlockTicks(), local8_3_m5370c92bfce0ba97, local20_17_m5370c92bfce0ba97);
         if (local23_50_m5370c92bfce0ba97 == 0) {
            throw ERROR_FAILED.create();
         }

         int local24_66_m5370c92bfce0ba97 = local23_50_m5370c92bfce0ba97;
         arg0_m5370c92bfce0ba97.sendSuccess(() -> Component.translatable("commands.clone.success", local24_66_m5370c92bfce0ba97), true);
         return local23_50_m5370c92bfce0ba97;
      } else {
         throw BlockPosArgument.ERROR_NOT_LOADED.create();
      }
   }

   private static ArgumentBuilder<CommandSourceStack, ?> wrapWithCloneMode(
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> arg0_mbfca5bdd4b70deb1,
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> arg1_mbfca5bdd4b70deb1,
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> arg2_mbfca5bdd4b70deb1,
      CloneCommands.CommandFunction<CommandContext<CommandSourceStack>, Predicate<BlockInWorld>> arg3_mbfca5bdd4b70deb1,
      ArgumentBuilder<CommandSourceStack, ?> arg4_mbfca5bdd4b70deb1
   ) {
      return arg4_mbfca5bdd4b70deb1.then(
            Commands.literal("force")
               .executes(
                  arg4_m1a48df34132dcb01 -> clone(
                     arg4_m1a48df34132dcb01.getSource(),
                     arg0_mbfca5bdd4b70deb1.apply(arg4_m1a48df34132dcb01),
                     arg1_mbfca5bdd4b70deb1.apply(arg4_m1a48df34132dcb01),
                     arg2_mbfca5bdd4b70deb1.apply(arg4_m1a48df34132dcb01),
                     arg3_mbfca5bdd4b70deb1.apply(arg4_m1a48df34132dcb01),
                     CloneCommands.Mode.FORCE
                  )
               )
         )
         .then(
            Commands.literal("move")
               .executes(
                  arg4_ma0b9ae5ae6133040 -> clone(
                     arg4_ma0b9ae5ae6133040.getSource(),
                     arg0_mbfca5bdd4b70deb1.apply(arg4_ma0b9ae5ae6133040),
                     arg1_mbfca5bdd4b70deb1.apply(arg4_ma0b9ae5ae6133040),
                     arg2_mbfca5bdd4b70deb1.apply(arg4_ma0b9ae5ae6133040),
                     arg3_mbfca5bdd4b70deb1.apply(arg4_ma0b9ae5ae6133040),
                     CloneCommands.Mode.MOVE
                  )
               )
         )
         .then(
            Commands.literal("normal")
               .executes(
                  arg4_m359ab7d616af2422 -> clone(
                     arg4_m359ab7d616af2422.getSource(),
                     arg0_mbfca5bdd4b70deb1.apply(arg4_m359ab7d616af2422),
                     arg1_mbfca5bdd4b70deb1.apply(arg4_m359ab7d616af2422),
                     arg2_mbfca5bdd4b70deb1.apply(arg4_m359ab7d616af2422),
                     arg3_mbfca5bdd4b70deb1.apply(arg4_m359ab7d616af2422),
                     CloneCommands.Mode.NORMAL
                  )
               )
         );
   }

   record CloneBlockEntityInfo(CompoundTag tag, DataComponentMap components) {
   }

   record CloneBlockInfo(BlockPos pos, BlockState state, @Nullable CloneCommands.CloneBlockEntityInfo blockEntityInfo) {
   }

   @FunctionalInterface
   interface CommandFunction<T, R> {
      R apply(T var1) throws CommandSyntaxException;
   }

   record DimensionAndPosition(ServerLevel dimension, BlockPos position) {
   }

   enum Mode {
      FORCE(true),
      MOVE(true),
      NORMAL(false);

      private final boolean canOverlap;

      Mode(boolean arg2_mff6d8892f0a65fc7) {
         this.canOverlap = arg2_mff6d8892f0a65fc7;
      }

      public boolean canOverlap() {
         return this.canOverlap;
      }
   }
}
