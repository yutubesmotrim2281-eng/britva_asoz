package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.pathfinder.Path;

public class DebugPathCommand {
   private static final SimpleCommandExceptionType ERROR_NOT_MOB = new SimpleCommandExceptionType(Component.literal("Source is not a mob"));
   private static final SimpleCommandExceptionType ERROR_NO_PATH = new SimpleCommandExceptionType(Component.literal("Path not found"));
   private static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.literal("Target not reached"));

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      var0.register(
         Commands.literal("debugpath")
            .requires(var0x -> var0x.hasPermission(2))
            .then(
               Commands.argument("to", BlockPosArgument.blockPos())
                  .executes(var0x -> fillBlocks(var0x.getSource(), BlockPosArgument.getLoadedBlockPos(var0x, "to")))
            )
      );
   }

   private static int fillBlocks(CommandSourceStack var0, BlockPos var1) throws CommandSyntaxException {
      if (var0.getEntity() instanceof Mob var2) {
         GroundPathNavigation var5 = new GroundPathNavigation(var2, var0.getLevel());
         Path var4 = var5.createPath(var1, 0);
         DebugPackets.sendPathFindingPacket(var0.getLevel(), var2, var4, var5.getMaxDistanceToWaypoint());
         if (var4 == null) {
            throw ERROR_NO_PATH.create();
         }

         if (!var4.canReach()) {
            throw ERROR_NOT_COMPLETE.create();
         }

         var0.sendSuccess(() -> Component.literal("Made path"), true);
         return 1;
      } else {
         throw ERROR_NOT_MOB.create();
      }
   }
}
