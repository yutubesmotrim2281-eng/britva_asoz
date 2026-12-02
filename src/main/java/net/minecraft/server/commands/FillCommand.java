package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class FillCommand {
   private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(
      (arg0_m4af8115b9534daa4, arg1_m4af8115b9534daa4) -> Component.translatableEscape("commands.fill.toobig", arg0_m4af8115b9534daa4, arg1_m4af8115b9534daa4)
   );
   static final BlockInput HOLLOW_CORE = new BlockInput(Blocks.AIR.defaultBlockState(), Collections.emptySet(), null);
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.fill.failed"));

   private static int fillBlocks(
      CommandSourceStack arg0_ma1d93a1b21cb7dc1,
      BoundingBox arg1_ma1d93a1b21cb7dc1,
      BlockInput arg2_ma1d93a1b21cb7dc1,
      FillCommand.Mode arg3_ma1d93a1b21cb7dc1,
      @Nullable Predicate<BlockInWorld> arg4_ma1d93a1b21cb7dc1
   ) throws CommandSyntaxException {
      int local5_1_ma1d93a1b21cb7dc1 = arg1_ma1d93a1b21cb7dc1.getXSpan() * arg1_ma1d93a1b21cb7dc1.getYSpan() * arg1_ma1d93a1b21cb7dc1.getZSpan();
      int local6_2_ma1d93a1b21cb7dc1 = arg0_ma1d93a1b21cb7dc1.getLevel().getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
      if (local5_1_ma1d93a1b21cb7dc1 > local6_2_ma1d93a1b21cb7dc1) {
         throw ERROR_AREA_TOO_LARGE.create(local6_2_ma1d93a1b21cb7dc1, local5_1_ma1d93a1b21cb7dc1);
      }

      List<BlockPos> local7_4_ma1d93a1b21cb7dc1 = Lists.newArrayList();
      ServerLevel local8_5_ma1d93a1b21cb7dc1 = arg0_ma1d93a1b21cb7dc1.getLevel();
      int local9_6_ma1d93a1b21cb7dc1 = 0;

      for (BlockPos local11_8_ma1d93a1b21cb7dc1 : BlockPos.betweenClosed(
         arg1_ma1d93a1b21cb7dc1.minX(),
         arg1_ma1d93a1b21cb7dc1.minY(),
         arg1_ma1d93a1b21cb7dc1.minZ(),
         arg1_ma1d93a1b21cb7dc1.maxX(),
         arg1_ma1d93a1b21cb7dc1.maxY(),
         arg1_ma1d93a1b21cb7dc1.maxZ()
      )) {
         if (arg4_ma1d93a1b21cb7dc1 == null || arg4_ma1d93a1b21cb7dc1.test(new BlockInWorld(local8_5_ma1d93a1b21cb7dc1, local11_8_ma1d93a1b21cb7dc1, true))) {
            BlockInput local12_10_ma1d93a1b21cb7dc1 = arg3_ma1d93a1b21cb7dc1.filter
               .filter(arg1_ma1d93a1b21cb7dc1, local11_8_ma1d93a1b21cb7dc1, arg2_ma1d93a1b21cb7dc1, local8_5_ma1d93a1b21cb7dc1);
            if (local12_10_ma1d93a1b21cb7dc1 != null) {
               BlockEntity local13_11_ma1d93a1b21cb7dc1 = local8_5_ma1d93a1b21cb7dc1.getBlockEntity(local11_8_ma1d93a1b21cb7dc1);
               Clearable.tryClear(local13_11_ma1d93a1b21cb7dc1);
               if (local12_10_ma1d93a1b21cb7dc1.place(local8_5_ma1d93a1b21cb7dc1, local11_8_ma1d93a1b21cb7dc1, 2)) {
                  local7_4_ma1d93a1b21cb7dc1.add(local11_8_ma1d93a1b21cb7dc1.immutable());
                  local9_6_ma1d93a1b21cb7dc1++;
               }
            }
         }
      }

      for (BlockPos local11_15_ma1d93a1b21cb7dc1 : local7_4_ma1d93a1b21cb7dc1) {
         Block local12_16_ma1d93a1b21cb7dc1 = local8_5_ma1d93a1b21cb7dc1.getBlockState(local11_15_ma1d93a1b21cb7dc1).getBlock();
         local8_5_ma1d93a1b21cb7dc1.blockUpdated(local11_15_ma1d93a1b21cb7dc1, local12_16_ma1d93a1b21cb7dc1);
      }

      if (local9_6_ma1d93a1b21cb7dc1 == 0) {
         throw ERROR_FAILED.create();
      }

      int local10_20_ma1d93a1b21cb7dc1 = local9_6_ma1d93a1b21cb7dc1;
      arg0_ma1d93a1b21cb7dc1.sendSuccess(() -> Component.translatable("commands.fill.success", local10_20_ma1d93a1b21cb7dc1), true);
      return local9_6_ma1d93a1b21cb7dc1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mdbc92f89d576e94c, CommandBuildContext arg1_mdbc92f89d576e94c) {
      arg0_mdbc92f89d576e94c.register(
         Commands.literal("fill")
            .requires(arg0_m140660ef4f0a9741 -> arg0_m140660ef4f0a9741.hasPermission(2))
            .then(
               Commands.argument("from", BlockPosArgument.blockPos())
                  .then(
                     Commands.argument("to", BlockPosArgument.blockPos())
                        .then(
                           Commands.argument("block", BlockStateArgument.block(arg1_mdbc92f89d576e94c))
                              .executes(
                                 arg0_mf5eb2b7bd5dcaf51 -> fillBlocks(
                                    arg0_mf5eb2b7bd5dcaf51.getSource(),
                                    BoundingBox.fromCorners(
                                       BlockPosArgument.getLoadedBlockPos(arg0_mf5eb2b7bd5dcaf51, "from"),
                                       BlockPosArgument.getLoadedBlockPos(arg0_mf5eb2b7bd5dcaf51, "to")
                                    ),
                                    BlockStateArgument.getBlock(arg0_mf5eb2b7bd5dcaf51, "block"),
                                    FillCommand.Mode.REPLACE,
                                    null
                                 )
                              )
                              .then(
                                 Commands.literal("replace")
                                    .executes(
                                       arg0_m33c156ffb8d18876 -> fillBlocks(
                                          arg0_m33c156ffb8d18876.getSource(),
                                          BoundingBox.fromCorners(
                                             BlockPosArgument.getLoadedBlockPos(arg0_m33c156ffb8d18876, "from"),
                                             BlockPosArgument.getLoadedBlockPos(arg0_m33c156ffb8d18876, "to")
                                          ),
                                          BlockStateArgument.getBlock(arg0_m33c156ffb8d18876, "block"),
                                          FillCommand.Mode.REPLACE,
                                          null
                                       )
                                    )
                                    .then(
                                       Commands.argument("filter", BlockPredicateArgument.blockPredicate(arg1_mdbc92f89d576e94c))
                                          .executes(
                                             arg0_m945d5309bd21433c -> fillBlocks(
                                                arg0_m945d5309bd21433c.getSource(),
                                                BoundingBox.fromCorners(
                                                   BlockPosArgument.getLoadedBlockPos(arg0_m945d5309bd21433c, "from"),
                                                   BlockPosArgument.getLoadedBlockPos(arg0_m945d5309bd21433c, "to")
                                                ),
                                                BlockStateArgument.getBlock(arg0_m945d5309bd21433c, "block"),
                                                FillCommand.Mode.REPLACE,
                                                BlockPredicateArgument.getBlockPredicate(arg0_m945d5309bd21433c, "filter")
                                             )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("keep")
                                    .executes(
                                       arg0_mb25b54b7e394a182 -> fillBlocks(
                                          arg0_mb25b54b7e394a182.getSource(),
                                          BoundingBox.fromCorners(
                                             BlockPosArgument.getLoadedBlockPos(arg0_mb25b54b7e394a182, "from"),
                                             BlockPosArgument.getLoadedBlockPos(arg0_mb25b54b7e394a182, "to")
                                          ),
                                          BlockStateArgument.getBlock(arg0_mb25b54b7e394a182, "block"),
                                          FillCommand.Mode.REPLACE,
                                          arg0_made55505fb61a26b -> arg0_made55505fb61a26b.getLevel().isEmptyBlock(arg0_made55505fb61a26b.getPos())
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("outline")
                                    .executes(
                                       arg0_m405d2dda4891301f -> fillBlocks(
                                          arg0_m405d2dda4891301f.getSource(),
                                          BoundingBox.fromCorners(
                                             BlockPosArgument.getLoadedBlockPos(arg0_m405d2dda4891301f, "from"),
                                             BlockPosArgument.getLoadedBlockPos(arg0_m405d2dda4891301f, "to")
                                          ),
                                          BlockStateArgument.getBlock(arg0_m405d2dda4891301f, "block"),
                                          FillCommand.Mode.OUTLINE,
                                          null
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("hollow")
                                    .executes(
                                       arg0_mcbe542f8b5b5abe5 -> fillBlocks(
                                          arg0_mcbe542f8b5b5abe5.getSource(),
                                          BoundingBox.fromCorners(
                                             BlockPosArgument.getLoadedBlockPos(arg0_mcbe542f8b5b5abe5, "from"),
                                             BlockPosArgument.getLoadedBlockPos(arg0_mcbe542f8b5b5abe5, "to")
                                          ),
                                          BlockStateArgument.getBlock(arg0_mcbe542f8b5b5abe5, "block"),
                                          FillCommand.Mode.HOLLOW,
                                          null
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("destroy")
                                    .executes(
                                       arg0_mfd080f00d9fbe513 -> fillBlocks(
                                          arg0_mfd080f00d9fbe513.getSource(),
                                          BoundingBox.fromCorners(
                                             BlockPosArgument.getLoadedBlockPos(arg0_mfd080f00d9fbe513, "from"),
                                             BlockPosArgument.getLoadedBlockPos(arg0_mfd080f00d9fbe513, "to")
                                          ),
                                          BlockStateArgument.getBlock(arg0_mfd080f00d9fbe513, "block"),
                                          FillCommand.Mode.DESTROY,
                                          null
                                       )
                                    )
                              )
                        )
                  )
            )
      );
   }

   enum Mode {
      REPLACE((var0, var1, var2, var3) -> var2),
      OUTLINE(
         (var0, var1, var2, var3) -> var1.getX() != var0.minX()
               && var1.getX() != var0.maxX()
               && var1.getY() != var0.minY()
               && var1.getY() != var0.maxY()
               && var1.getZ() != var0.minZ()
               && var1.getZ() != var0.maxZ()
            ? null
            : var2
      ),
      HOLLOW(
         (var0, var1, var2, var3) -> var1.getX() != var0.minX()
               && var1.getX() != var0.maxX()
               && var1.getY() != var0.minY()
               && var1.getY() != var0.maxY()
               && var1.getZ() != var0.minZ()
               && var1.getZ() != var0.maxZ()
            ? FillCommand.HOLLOW_CORE
            : var2
      ),
      DESTROY((var0, var1, var2, var3) -> {
         var3.destroyBlock(var1, true);
         return var2;
      });

      public final SetBlockCommand.Filter filter;

      Mode(SetBlockCommand.Filter var3) {
         this.filter = var3;
      }
   }
}
