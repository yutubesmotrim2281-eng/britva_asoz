package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class SetBlockCommand {
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.setblock.failed"));

   private static int setBlock(
      CommandSourceStack arg0_m0393d5a071e9b4e0,
      BlockPos arg1_m0393d5a071e9b4e0,
      BlockInput arg2_m0393d5a071e9b4e0,
      SetBlockCommand.Mode arg3_m0393d5a071e9b4e0,
      @Nullable Predicate<BlockInWorld> arg4_m0393d5a071e9b4e0
   ) throws CommandSyntaxException {
      ServerLevel local5_1_m0393d5a071e9b4e0 = arg0_m0393d5a071e9b4e0.getLevel();
      if (arg4_m0393d5a071e9b4e0 != null && !arg4_m0393d5a071e9b4e0.test(new BlockInWorld(local5_1_m0393d5a071e9b4e0, arg1_m0393d5a071e9b4e0, true))) {
         throw ERROR_FAILED.create();
      }

      boolean local6_6_m0393d5a071e9b4e0;
      if (arg3_m0393d5a071e9b4e0 == SetBlockCommand.Mode.DESTROY) {
         local5_1_m0393d5a071e9b4e0.destroyBlock(arg1_m0393d5a071e9b4e0, true);
         local6_6_m0393d5a071e9b4e0 = !arg2_m0393d5a071e9b4e0.getState().isAir() || !local5_1_m0393d5a071e9b4e0.getBlockState(arg1_m0393d5a071e9b4e0).isAir();
      } else {
         BlockEntity local7_8_m0393d5a071e9b4e0 = local5_1_m0393d5a071e9b4e0.getBlockEntity(arg1_m0393d5a071e9b4e0);
         Clearable.tryClear(local7_8_m0393d5a071e9b4e0);
         local6_6_m0393d5a071e9b4e0 = true;
      }

      if (local6_6_m0393d5a071e9b4e0 && !arg2_m0393d5a071e9b4e0.place(local5_1_m0393d5a071e9b4e0, arg1_m0393d5a071e9b4e0, 2)) {
         throw ERROR_FAILED.create();
      }

      local5_1_m0393d5a071e9b4e0.blockUpdated(arg1_m0393d5a071e9b4e0, arg2_m0393d5a071e9b4e0.getState().getBlock());
      arg0_m0393d5a071e9b4e0.sendSuccess(
         () -> Component.translatable("commands.setblock.success", arg1_m0393d5a071e9b4e0.getX(), arg1_m0393d5a071e9b4e0.getY(), arg1_m0393d5a071e9b4e0.getZ()),
         true
      );
      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m227d654ea92a183b, CommandBuildContext arg1_m227d654ea92a183b) {
      arg0_m227d654ea92a183b.register(
         Commands.literal("setblock")
            .requires(arg0_m31c8aa98c2a0993a -> arg0_m31c8aa98c2a0993a.hasPermission(2))
            .then(
               Commands.argument("pos", BlockPosArgument.blockPos())
                  .then(
                     Commands.argument("block", BlockStateArgument.block(arg1_m227d654ea92a183b))
                        .executes(
                           arg0_m5178cb515813733e -> setBlock(
                              arg0_m5178cb515813733e.getSource(),
                              BlockPosArgument.getLoadedBlockPos(arg0_m5178cb515813733e, "pos"),
                              BlockStateArgument.getBlock(arg0_m5178cb515813733e, "block"),
                              SetBlockCommand.Mode.REPLACE,
                              null
                           )
                        )
                        .then(
                           Commands.literal("destroy")
                              .executes(
                                 arg0_m5bb56146d494e82b -> setBlock(
                                    arg0_m5bb56146d494e82b.getSource(),
                                    BlockPosArgument.getLoadedBlockPos(arg0_m5bb56146d494e82b, "pos"),
                                    BlockStateArgument.getBlock(arg0_m5bb56146d494e82b, "block"),
                                    SetBlockCommand.Mode.DESTROY,
                                    null
                                 )
                              )
                        )
                        .then(
                           Commands.literal("keep")
                              .executes(
                                 arg0_m32c03d01f2e8ab42 -> setBlock(
                                    arg0_m32c03d01f2e8ab42.getSource(),
                                    BlockPosArgument.getLoadedBlockPos(arg0_m32c03d01f2e8ab42, "pos"),
                                    BlockStateArgument.getBlock(arg0_m32c03d01f2e8ab42, "block"),
                                    SetBlockCommand.Mode.REPLACE,
                                    arg0_m052c0d4a3159cf16 -> arg0_m052c0d4a3159cf16.getLevel().isEmptyBlock(arg0_m052c0d4a3159cf16.getPos())
                                 )
                              )
                        )
                        .then(
                           Commands.literal("replace")
                              .executes(
                                 arg0_me2cbd3c8f05d0102 -> setBlock(
                                    arg0_me2cbd3c8f05d0102.getSource(),
                                    BlockPosArgument.getLoadedBlockPos(arg0_me2cbd3c8f05d0102, "pos"),
                                    BlockStateArgument.getBlock(arg0_me2cbd3c8f05d0102, "block"),
                                    SetBlockCommand.Mode.REPLACE,
                                    null
                                 )
                              )
                        )
                  )
            )
      );
   }

   public interface Filter {
      @Nullable
      BlockInput filter(BoundingBox var1, BlockPos var2, BlockInput var3, ServerLevel var4);
   }

   public enum Mode {
      REPLACE,
      DESTROY;
   }
}
