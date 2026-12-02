package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class SetSpawnCommand {
   private static int setSpawn(
      CommandSourceStack arg0_mabbb80a63ba8ee08, Collection<ServerPlayer> arg1_mabbb80a63ba8ee08, BlockPos arg2_mabbb80a63ba8ee08, float arg3_mabbb80a63ba8ee08
   ) {
      ResourceKey<Level> local4_1_mabbb80a63ba8ee08 = arg0_mabbb80a63ba8ee08.getLevel().dimension();

      for (ServerPlayer local6_3_mabbb80a63ba8ee08 : arg1_mabbb80a63ba8ee08) {
         local6_3_mabbb80a63ba8ee08.setRespawnPosition(local4_1_mabbb80a63ba8ee08, arg2_mabbb80a63ba8ee08, arg3_mabbb80a63ba8ee08, true, false);
      }

      String local5_6_mabbb80a63ba8ee08 = local4_1_mabbb80a63ba8ee08.location().toString();
      if (arg1_mabbb80a63ba8ee08.size() == 1) {
         arg0_mabbb80a63ba8ee08.sendSuccess(
            () -> Component.translatable(
               "commands.spawnpoint.success.single",
               arg2_mabbb80a63ba8ee08.getX(),
               arg2_mabbb80a63ba8ee08.getY(),
               arg2_mabbb80a63ba8ee08.getZ(),
               arg3_mabbb80a63ba8ee08,
               local5_6_mabbb80a63ba8ee08,
               arg1_mabbb80a63ba8ee08.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_mabbb80a63ba8ee08.sendSuccess(
            () -> Component.translatable(
               "commands.spawnpoint.success.multiple",
               arg2_mabbb80a63ba8ee08.getX(),
               arg2_mabbb80a63ba8ee08.getY(),
               arg2_mabbb80a63ba8ee08.getZ(),
               arg3_mabbb80a63ba8ee08,
               local5_6_mabbb80a63ba8ee08,
               arg1_mabbb80a63ba8ee08.size()
            ),
            true
         );
      }

      return arg1_mabbb80a63ba8ee08.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mfc5208e86b39dbd1) {
      arg0_mfc5208e86b39dbd1.register(
         Commands.literal("spawnpoint")
            .requires(arg0_m6816b27e639a437a -> arg0_m6816b27e639a437a.hasPermission(2))
            .executes(
               arg0_ma64c9a22b2b75653 -> setSpawn(
                  arg0_ma64c9a22b2b75653.getSource(),
                  Collections.singleton(arg0_ma64c9a22b2b75653.getSource().getPlayerOrException()),
                  BlockPos.containing(arg0_ma64c9a22b2b75653.getSource().getPosition()),
                  0.0F
               )
            )
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .executes(
                     arg0_mbbe4b3f4cbeb6e37 -> setSpawn(
                        arg0_mbbe4b3f4cbeb6e37.getSource(),
                        EntityArgument.getPlayers(arg0_mbbe4b3f4cbeb6e37, "targets"),
                        BlockPos.containing(arg0_mbbe4b3f4cbeb6e37.getSource().getPosition()),
                        0.0F
                     )
                  )
                  .then(
                     Commands.argument("pos", BlockPosArgument.blockPos())
                        .executes(
                           arg0_m5d31b3997819181b -> setSpawn(
                              arg0_m5d31b3997819181b.getSource(),
                              EntityArgument.getPlayers(arg0_m5d31b3997819181b, "targets"),
                              BlockPosArgument.getSpawnablePos(arg0_m5d31b3997819181b, "pos"),
                              0.0F
                           )
                        )
                        .then(
                           Commands.argument("angle", AngleArgument.angle())
                              .executes(
                                 arg0_mf2597ad844d67b39 -> setSpawn(
                                    arg0_mf2597ad844d67b39.getSource(),
                                    EntityArgument.getPlayers(arg0_mf2597ad844d67b39, "targets"),
                                    BlockPosArgument.getSpawnablePos(arg0_mf2597ad844d67b39, "pos"),
                                    AngleArgument.getAngle(arg0_mf2597ad844d67b39, "angle")
                                 )
                              )
                        )
                  )
            )
      );
   }
}
