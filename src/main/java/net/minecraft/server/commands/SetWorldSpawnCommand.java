package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class SetWorldSpawnCommand {
   private static int setSpawn(CommandSourceStack arg0_mf5441dfe085262a5, BlockPos arg1_mf5441dfe085262a5, float arg2_mf5441dfe085262a5) {
      ServerLevel local3_1_mf5441dfe085262a5 = arg0_mf5441dfe085262a5.getLevel();
      if (local3_1_mf5441dfe085262a5.dimension() != Level.OVERWORLD) {
         arg0_mf5441dfe085262a5.sendFailure(Component.translatable("commands.setworldspawn.failure.not_overworld"));
         return 0;
      } else {
         local3_1_mf5441dfe085262a5.setDefaultSpawnPos(arg1_mf5441dfe085262a5, arg2_mf5441dfe085262a5);
         arg0_mf5441dfe085262a5.sendSuccess(
            () -> Component.translatable(
               "commands.setworldspawn.success",
               arg1_mf5441dfe085262a5.getX(),
               arg1_mf5441dfe085262a5.getY(),
               arg1_mf5441dfe085262a5.getZ(),
               arg2_mf5441dfe085262a5
            ),
            true
         );
         return 1;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m8182762618db8f5a) {
      arg0_m8182762618db8f5a.register(
         Commands.literal("setworldspawn")
            .requires(arg0_mf5b2a3ed851d6862 -> arg0_mf5b2a3ed851d6862.hasPermission(2))
            .executes(
               arg0_m2364225e15383586 -> setSpawn(
                  arg0_m2364225e15383586.getSource(), BlockPos.containing(arg0_m2364225e15383586.getSource().getPosition()), 0.0F
               )
            )
            .then(
               Commands.argument("pos", BlockPosArgument.blockPos())
                  .executes(
                     arg0_mee651e1eaf54f028 -> setSpawn(
                        arg0_mee651e1eaf54f028.getSource(), BlockPosArgument.getSpawnablePos(arg0_mee651e1eaf54f028, "pos"), 0.0F
                     )
                  )
                  .then(
                     Commands.argument("angle", AngleArgument.angle())
                        .executes(
                           arg0_m23b90ad3c0e46c1a -> setSpawn(
                              arg0_m23b90ad3c0e46c1a.getSource(),
                              BlockPosArgument.getSpawnablePos(arg0_m23b90ad3c0e46c1a, "pos"),
                              AngleArgument.getAngle(arg0_m23b90ad3c0e46c1a, "angle")
                           )
                        )
                  )
            )
      );
   }
}
