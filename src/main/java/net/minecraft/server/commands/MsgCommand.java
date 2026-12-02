package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

public class MsgCommand {
   public static void register(CommandDispatcher<CommandSourceStack> arg0_m555ae5ff57b54dde) {
      LiteralCommandNode<CommandSourceStack> local1_1_m555ae5ff57b54dde = arg0_m555ae5ff57b54dde.register(
         Commands.literal("msg")
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .then(
                     Commands.argument("message", MessageArgument.message())
                        .executes(
                           arg0_m8754def51f9cd7fe -> {
                              Collection<ServerPlayer> local1_1_m8754def51f9cd7fe = EntityArgument.getPlayers(arg0_m8754def51f9cd7fe, "targets");
                              if (!local1_1_m8754def51f9cd7fe.isEmpty()) {
                                 MessageArgument.resolveChatMessage(
                                    arg0_m8754def51f9cd7fe,
                                    "message",
                                    arg2_m033c6236df4996d3 -> sendMessage(
                                       arg0_m8754def51f9cd7fe.getSource(), local1_1_m8754def51f9cd7fe, arg2_m033c6236df4996d3
                                    )
                                 );
                              }

                              return local1_1_m8754def51f9cd7fe.size();
                           }
                        )
                  )
            )
      );
      arg0_m555ae5ff57b54dde.register(Commands.literal("tell").redirect(local1_1_m555ae5ff57b54dde));
      arg0_m555ae5ff57b54dde.register(Commands.literal("w").redirect(local1_1_m555ae5ff57b54dde));
   }

   private static void sendMessage(
      CommandSourceStack arg0_m4af8703686ad4327, Collection<ServerPlayer> arg1_m4af8703686ad4327, PlayerChatMessage arg2_m4af8703686ad4327
   ) {
      ChatType.Bound local3_1_m4af8703686ad4327 = ChatType.bind(ChatType.MSG_COMMAND_INCOMING, arg0_m4af8703686ad4327);
      OutgoingChatMessage local4_2_m4af8703686ad4327 = OutgoingChatMessage.create(arg2_m4af8703686ad4327);
      boolean local5_3_m4af8703686ad4327 = false;

      for (ServerPlayer local7_5_m4af8703686ad4327 : arg1_m4af8703686ad4327) {
         ChatType.Bound local8_6_m4af8703686ad4327 = ChatType.bind(ChatType.MSG_COMMAND_OUTGOING, arg0_m4af8703686ad4327)
            .withTargetName(local7_5_m4af8703686ad4327.getDisplayName());
         arg0_m4af8703686ad4327.sendChatMessage(local4_2_m4af8703686ad4327, false, local8_6_m4af8703686ad4327);
         boolean local9_7_m4af8703686ad4327 = arg0_m4af8703686ad4327.shouldFilterMessageTo(local7_5_m4af8703686ad4327);
         local7_5_m4af8703686ad4327.sendChatMessage(local4_2_m4af8703686ad4327, local9_7_m4af8703686ad4327, local3_1_m4af8703686ad4327);
         local5_3_m4af8703686ad4327 |= local9_7_m4af8703686ad4327 && arg2_m4af8703686ad4327.isFullyFiltered();
      }

      if (local5_3_m4af8703686ad4327) {
         arg0_m4af8703686ad4327.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
      }
   }
}
