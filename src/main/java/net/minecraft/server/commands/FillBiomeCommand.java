package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.apache.commons.lang3.mutable.MutableInt;

public class FillBiomeCommand {
   public static final SimpleCommandExceptionType ERROR_NOT_LOADED = new SimpleCommandExceptionType(Component.translatable("argument.pos.unloaded"));
   private static final Dynamic2CommandExceptionType ERROR_VOLUME_TOO_LARGE = new Dynamic2CommandExceptionType(
      (arg0_m5bed4d5b8693acc8, arg1_m5bed4d5b8693acc8) -> Component.translatableEscape(
         "commands.fillbiome.toobig", arg0_m5bed4d5b8693acc8, arg1_m5bed4d5b8693acc8
      )
   );

   private static int fill(
      CommandSourceStack arg0_m1c7c903510cb8aaa,
      BlockPos arg1_m1c7c903510cb8aaa,
      BlockPos arg2_m1c7c903510cb8aaa,
      Holder.Reference<Biome> arg3_m1c7c903510cb8aaa,
      Predicate<Holder<Biome>> arg4_m1c7c903510cb8aaa
   ) throws CommandSyntaxException {
      Either<Integer, CommandSyntaxException> local5_1_m1c7c903510cb8aaa = fill(
         arg0_m1c7c903510cb8aaa.getLevel(),
         arg1_m1c7c903510cb8aaa,
         arg2_m1c7c903510cb8aaa,
         arg3_m1c7c903510cb8aaa,
         arg4_m1c7c903510cb8aaa,
         arg1_m7473285fec04e768 -> arg0_m1c7c903510cb8aaa.sendSuccess(arg1_m7473285fec04e768, true)
      );
      Optional<CommandSyntaxException> local6_2_m1c7c903510cb8aaa = local5_1_m1c7c903510cb8aaa.right();
      if (local6_2_m1c7c903510cb8aaa.isPresent()) {
         throw (CommandSyntaxException)local6_2_m1c7c903510cb8aaa.get();
      } else {
         return local5_1_m1c7c903510cb8aaa.left().get();
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_ma302683facd30b9f, CommandBuildContext arg1_ma302683facd30b9f) {
      arg0_ma302683facd30b9f.register(
         Commands.literal("fillbiome")
            .requires(arg0_mfe933e1bc9713ea9 -> arg0_mfe933e1bc9713ea9.hasPermission(2))
            .then(
               Commands.argument("from", BlockPosArgument.blockPos())
                  .then(
                     Commands.argument("to", BlockPosArgument.blockPos())
                        .then(
                           Commands.argument("biome", ResourceArgument.resource(arg1_ma302683facd30b9f, Registries.BIOME))
                              .executes(
                                 arg0_m9513e769d28e1d72 -> fill(
                                    arg0_m9513e769d28e1d72.getSource(),
                                    BlockPosArgument.getLoadedBlockPos(arg0_m9513e769d28e1d72, "from"),
                                    BlockPosArgument.getLoadedBlockPos(arg0_m9513e769d28e1d72, "to"),
                                    ResourceArgument.getResource(arg0_m9513e769d28e1d72, "biome", Registries.BIOME),
                                    arg0_m350d90f6e6ec6ff9 -> true
                                 )
                              )
                              .then(
                                 Commands.literal("replace")
                                    .then(
                                       Commands.argument("filter", ResourceOrTagArgument.resourceOrTag(arg1_ma302683facd30b9f, Registries.BIOME))
                                          .executes(
                                             arg0_mde3b3af114df1e06 -> fill(
                                                arg0_mde3b3af114df1e06.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(arg0_mde3b3af114df1e06, "from"),
                                                BlockPosArgument.getLoadedBlockPos(arg0_mde3b3af114df1e06, "to"),
                                                ResourceArgument.getResource(arg0_mde3b3af114df1e06, "biome", Registries.BIOME),
                                                ResourceOrTagArgument.getResourceOrTag(arg0_mde3b3af114df1e06, "filter", Registries.BIOME)::test
                                             )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static int quantize(int arg0_me39086ba842403ed) {
      return QuartPos.toBlock(QuartPos.fromBlock(arg0_me39086ba842403ed));
   }

   public static Either<Integer, CommandSyntaxException> fill(
      ServerLevel arg0_m0f6a8cb8fe583bf9, BlockPos arg1_m0f6a8cb8fe583bf9, BlockPos arg2_m0f6a8cb8fe583bf9, Holder<Biome> arg3_m0f6a8cb8fe583bf9
   ) {
      return fill(
         arg0_m0f6a8cb8fe583bf9,
         arg1_m0f6a8cb8fe583bf9,
         arg2_m0f6a8cb8fe583bf9,
         arg3_m0f6a8cb8fe583bf9,
         arg0_m90dedd19f97c5a60 -> true,
         arg0_m5b8aef232f2a2901 -> {}
      );
   }

   private static BlockPos quantize(BlockPos arg0_mef1bd983704a8a12) {
      return new BlockPos(quantize(arg0_mef1bd983704a8a12.getX()), quantize(arg0_mef1bd983704a8a12.getY()), quantize(arg0_mef1bd983704a8a12.getZ()));
   }

   public static Either<Integer, CommandSyntaxException> fill(
      ServerLevel arg0_mcdc7b62acdec94f0,
      BlockPos arg1_mcdc7b62acdec94f0,
      BlockPos arg2_mcdc7b62acdec94f0,
      Holder<Biome> arg3_mcdc7b62acdec94f0,
      Predicate<Holder<Biome>> arg4_mcdc7b62acdec94f0,
      Consumer<Supplier<Component>> arg5_mcdc7b62acdec94f0
   ) {
      BlockPos local6_1_mcdc7b62acdec94f0 = quantize(arg1_mcdc7b62acdec94f0);
      BlockPos local7_2_mcdc7b62acdec94f0 = quantize(arg2_mcdc7b62acdec94f0);
      BoundingBox local8_3_mcdc7b62acdec94f0 = BoundingBox.fromCorners(local6_1_mcdc7b62acdec94f0, local7_2_mcdc7b62acdec94f0);
      int local9_4_mcdc7b62acdec94f0 = local8_3_mcdc7b62acdec94f0.getXSpan() * local8_3_mcdc7b62acdec94f0.getYSpan() * local8_3_mcdc7b62acdec94f0.getZSpan();
      int local10_5_mcdc7b62acdec94f0 = arg0_mcdc7b62acdec94f0.getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
      if (local9_4_mcdc7b62acdec94f0 > local10_5_mcdc7b62acdec94f0) {
         return Either.right(ERROR_VOLUME_TOO_LARGE.create(local10_5_mcdc7b62acdec94f0, local9_4_mcdc7b62acdec94f0));
      }

      List<ChunkAccess> local11_7_mcdc7b62acdec94f0 = new ArrayList<>();

      for (int local12_8_mcdc7b62acdec94f0 = SectionPos.blockToSectionCoord(local8_3_mcdc7b62acdec94f0.minZ());
         local12_8_mcdc7b62acdec94f0 <= SectionPos.blockToSectionCoord(local8_3_mcdc7b62acdec94f0.maxZ());
         local12_8_mcdc7b62acdec94f0++
      ) {
         for (int local13_9_mcdc7b62acdec94f0 = SectionPos.blockToSectionCoord(local8_3_mcdc7b62acdec94f0.minX());
            local13_9_mcdc7b62acdec94f0 <= SectionPos.blockToSectionCoord(local8_3_mcdc7b62acdec94f0.maxX());
            local13_9_mcdc7b62acdec94f0++
         ) {
            ChunkAccess local14_10_mcdc7b62acdec94f0 = arg0_mcdc7b62acdec94f0.getChunk(
               local13_9_mcdc7b62acdec94f0, local12_8_mcdc7b62acdec94f0, ChunkStatus.FULL, false
            );
            if (local14_10_mcdc7b62acdec94f0 == null) {
               return Either.right(ERROR_NOT_LOADED.create());
            }

            local11_7_mcdc7b62acdec94f0.add(local14_10_mcdc7b62acdec94f0);
         }
      }

      MutableInt local12_15_mcdc7b62acdec94f0 = new MutableInt(0);

      for (ChunkAccess local14_17_mcdc7b62acdec94f0 : local11_7_mcdc7b62acdec94f0) {
         local14_17_mcdc7b62acdec94f0.fillBiomesFromNoise(
            makeResolver(local12_15_mcdc7b62acdec94f0, local14_17_mcdc7b62acdec94f0, local8_3_mcdc7b62acdec94f0, arg3_mcdc7b62acdec94f0, arg4_mcdc7b62acdec94f0),
            arg0_mcdc7b62acdec94f0.getChunkSource().randomState().sampler()
         );
         local14_17_mcdc7b62acdec94f0.markUnsaved();
      }

      arg0_mcdc7b62acdec94f0.getChunkSource().chunkMap.resendBiomesForChunks(local11_7_mcdc7b62acdec94f0);
      arg5_mcdc7b62acdec94f0.accept(
         () -> Component.translatable(
            "commands.fillbiome.success.count",
            local12_15_mcdc7b62acdec94f0.getValue(),
            local8_3_mcdc7b62acdec94f0.minX(),
            local8_3_mcdc7b62acdec94f0.minY(),
            local8_3_mcdc7b62acdec94f0.minZ(),
            local8_3_mcdc7b62acdec94f0.maxX(),
            local8_3_mcdc7b62acdec94f0.maxY(),
            local8_3_mcdc7b62acdec94f0.maxZ()
         )
      );
      return Either.left(local12_15_mcdc7b62acdec94f0.getValue());
   }

   private static BiomeResolver makeResolver(
      MutableInt arg0_m41266dd5e34f6f9e,
      ChunkAccess arg1_m41266dd5e34f6f9e,
      BoundingBox arg2_m41266dd5e34f6f9e,
      Holder<Biome> arg3_m41266dd5e34f6f9e,
      Predicate<Holder<Biome>> arg4_m41266dd5e34f6f9e
   ) {
      return (arg5_mb58eb6b8289c2c81, arg6_mb58eb6b8289c2c81, arg7_mb58eb6b8289c2c81, arg8_mb58eb6b8289c2c81) -> {
         int local9_1_mb58eb6b8289c2c81 = QuartPos.toBlock(arg5_mb58eb6b8289c2c81);
         int local10_2_mb58eb6b8289c2c81 = QuartPos.toBlock(arg6_mb58eb6b8289c2c81);
         int local11_3_mb58eb6b8289c2c81 = QuartPos.toBlock(arg7_mb58eb6b8289c2c81);
         Holder<Biome> local12_4_mb58eb6b8289c2c81 = arg1_m41266dd5e34f6f9e.getNoiseBiome(
            arg5_mb58eb6b8289c2c81, arg6_mb58eb6b8289c2c81, arg7_mb58eb6b8289c2c81
         );
         if (arg2_m41266dd5e34f6f9e.isInside(local9_1_mb58eb6b8289c2c81, local10_2_mb58eb6b8289c2c81, local11_3_mb58eb6b8289c2c81)
            && arg4_m41266dd5e34f6f9e.test(local12_4_mb58eb6b8289c2c81)) {
            arg0_m41266dd5e34f6f9e.increment();
            return arg3_m41266dd5e34f6f9e;
         } else {
            return local12_4_mb58eb6b8289c2c81;
         }
      };
   }
}
