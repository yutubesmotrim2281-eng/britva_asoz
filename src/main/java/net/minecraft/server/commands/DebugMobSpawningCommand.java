package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;

public class DebugMobSpawningCommand {
   private static int spawnMobs(CommandSourceStack var0, MobCategory var1, BlockPos var2) {
      NaturalSpawner.spawnCategoryForPosition(var1, var0.getLevel(), var2);
      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> var1 = Commands.literal("debugmobspawning").requires(var0x -> var0x.hasPermission(2));

      for (MobCategory var5 : MobCategory.values()) {
         var1.then(
            Commands.literal(var5.getName())
               .then(
                  Commands.argument("at", BlockPosArgument.blockPos())
                     .executes(var1x -> spawnMobs(var1x.getSource(), var5, BlockPosArgument.getLoadedBlockPos(var1x, "at")))
               )
         );
      }

      var0.register(var1);
   }
}
