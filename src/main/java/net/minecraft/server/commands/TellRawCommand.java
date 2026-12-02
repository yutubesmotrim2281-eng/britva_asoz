package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerPlayer;

public class TellRawCommand {
   public static void register(CommandDispatcher<CommandSourceStack> arg0_m1e4b29715e79e3a0, CommandBuildContext arg1_m1e4b29715e79e3a0) {
      arg0_m1e4b29715e79e3a0.register(
         Commands.literal("tellraw")
            .requires(arg0_md69ecca30de58225 -> arg0_md69ecca30de58225.hasPermission(2))
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .then(
                     Commands.argument("message", ComponentArgument.textComponent(arg1_m1e4b29715e79e3a0))
                        .executes(
                           arg0_m373217e09bb0f6a2 -> {
                              int local1_1_m373217e09bb0f6a2 = 0;

                              for (ServerPlayer local3_3_m373217e09bb0f6a2 : EntityArgument.getPlayers(arg0_m373217e09bb0f6a2, "targets")) {
                                 local3_3_m373217e09bb0f6a2.sendSystemMessage(
                                    ComponentUtils.updateForEntity(
                                       arg0_m373217e09bb0f6a2.getSource(),
                                       ComponentArgument.getComponent(arg0_m373217e09bb0f6a2, "message"),
                                       local3_3_m373217e09bb0f6a2,
                                       0
                                    ),
                                    false
                                 );
                                 local1_1_m373217e09bb0f6a2++;
                              }

                              return local1_1_m373217e09bb0f6a2;
                           }
                        )
                  )
            )
      );
   }
}
