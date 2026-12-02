package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;

public class TeamMsgCommand {
   private static final Style SUGGEST_STYLE = Style.EMPTY
      .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.type.team.hover")))
      .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/teammsg "));
   private static final SimpleCommandExceptionType ERROR_NOT_ON_TEAM = new SimpleCommandExceptionType(Component.translatable("commands.teammsg.failed.noteam"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mf45434751754c17c) {
      LiteralCommandNode<CommandSourceStack> local1_1_mf45434751754c17c = arg0_mf45434751754c17c.register(
         Commands.literal("teammsg")
            .then(
               Commands.argument("message", MessageArgument.message())
                  .executes(
                     arg0_md935ef4373fe513d -> {
                        CommandSourceStack local1_1_md935ef4373fe513d = arg0_md935ef4373fe513d.getSource();
                        Entity local2_2_md935ef4373fe513d = local1_1_md935ef4373fe513d.getEntityOrException();
                        PlayerTeam local3_3_md935ef4373fe513d = local2_2_md935ef4373fe513d.getTeam();
                        if (local3_3_md935ef4373fe513d == null) {
                           throw ERROR_NOT_ON_TEAM.create();
                        }

                        List<ServerPlayer> local4_5_md935ef4373fe513d = local1_1_md935ef4373fe513d.getServer()
                           .getPlayerList()
                           .getPlayers()
                           .stream()
                           .filter(
                              arg2_m8912ed79f1586a19 -> arg2_m8912ed79f1586a19 == local2_2_md935ef4373fe513d
                                 || arg2_m8912ed79f1586a19.getTeam() == local3_3_md935ef4373fe513d
                           )
                           .toList();
                        if (!local4_5_md935ef4373fe513d.isEmpty()) {
                           MessageArgument.resolveChatMessage(
                              arg0_md935ef4373fe513d,
                              "message",
                              arg4_me87be44bce51cb3c -> sendMessage(
                                 local1_1_md935ef4373fe513d,
                                 local2_2_md935ef4373fe513d,
                                 local3_3_md935ef4373fe513d,
                                 local4_5_md935ef4373fe513d,
                                 arg4_me87be44bce51cb3c
                              )
                           );
                        }

                        return local4_5_md935ef4373fe513d.size();
                     }
                  )
            )
      );
      arg0_mf45434751754c17c.register(Commands.literal("tm").redirect(local1_1_mf45434751754c17c));
   }

   private static void sendMessage(
      CommandSourceStack arg0_m20333d8b7ed2b6cf,
      Entity arg1_m20333d8b7ed2b6cf,
      PlayerTeam arg2_m20333d8b7ed2b6cf,
      List<ServerPlayer> arg3_m20333d8b7ed2b6cf,
      PlayerChatMessage arg4_m20333d8b7ed2b6cf
   ) {
      Component local5_1_m20333d8b7ed2b6cf = arg2_m20333d8b7ed2b6cf.getFormattedDisplayName().withStyle(SUGGEST_STYLE);
      ChatType.Bound local6_2_m20333d8b7ed2b6cf = ChatType.bind(ChatType.TEAM_MSG_COMMAND_INCOMING, arg0_m20333d8b7ed2b6cf)
         .withTargetName(local5_1_m20333d8b7ed2b6cf);
      ChatType.Bound local7_3_m20333d8b7ed2b6cf = ChatType.bind(ChatType.TEAM_MSG_COMMAND_OUTGOING, arg0_m20333d8b7ed2b6cf)
         .withTargetName(local5_1_m20333d8b7ed2b6cf);
      OutgoingChatMessage local8_4_m20333d8b7ed2b6cf = OutgoingChatMessage.create(arg4_m20333d8b7ed2b6cf);
      boolean local9_5_m20333d8b7ed2b6cf = false;

      for (ServerPlayer local11_7_m20333d8b7ed2b6cf : arg3_m20333d8b7ed2b6cf) {
         ChatType.Bound local12_10_m20333d8b7ed2b6cf = local11_7_m20333d8b7ed2b6cf == arg1_m20333d8b7ed2b6cf
            ? local7_3_m20333d8b7ed2b6cf
            : local6_2_m20333d8b7ed2b6cf;
         boolean local13_11_m20333d8b7ed2b6cf = arg0_m20333d8b7ed2b6cf.shouldFilterMessageTo(local11_7_m20333d8b7ed2b6cf);
         local11_7_m20333d8b7ed2b6cf.sendChatMessage(local8_4_m20333d8b7ed2b6cf, local13_11_m20333d8b7ed2b6cf, local12_10_m20333d8b7ed2b6cf);
         local9_5_m20333d8b7ed2b6cf |= local13_11_m20333d8b7ed2b6cf && arg4_m20333d8b7ed2b6cf.isFullyFiltered();
      }

      if (local9_5_m20333d8b7ed2b6cf) {
         arg0_m20333d8b7ed2b6cf.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
      }
   }
}
