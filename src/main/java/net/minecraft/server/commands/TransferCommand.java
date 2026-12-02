package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.server.level.ServerPlayer;

public class TransferCommand {
   private static final SimpleCommandExceptionType ERROR_NO_PLAYERS = new SimpleCommandExceptionType(
      Component.translatable("commands.transfer.error.no_players")
   );

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m5d1a00808c8aae55) {
      arg0_m5d1a00808c8aae55.register(
         Commands.literal("transfer")
            .requires(arg0_mfea7f389c2416a96 -> arg0_mfea7f389c2416a96.hasPermission(3))
            .then(
               Commands.argument("hostname", StringArgumentType.string())
                  .executes(
                     arg0_maea3576f33553f4d -> transfer(
                        arg0_maea3576f33553f4d.getSource(),
                        StringArgumentType.getString(arg0_maea3576f33553f4d, "hostname"),
                        25565,
                        List.of(arg0_maea3576f33553f4d.getSource().getPlayerOrException())
                     )
                  )
                  .then(
                     Commands.argument("port", IntegerArgumentType.integer(1, 65535))
                        .executes(
                           arg0_m9910ed860b07a225 -> transfer(
                              arg0_m9910ed860b07a225.getSource(),
                              StringArgumentType.getString(arg0_m9910ed860b07a225, "hostname"),
                              IntegerArgumentType.getInteger(arg0_m9910ed860b07a225, "port"),
                              List.of(arg0_m9910ed860b07a225.getSource().getPlayerOrException())
                           )
                        )
                        .then(
                           Commands.argument("players", EntityArgument.players())
                              .executes(
                                 arg0_m97e5f41149cad491 -> transfer(
                                    arg0_m97e5f41149cad491.getSource(),
                                    StringArgumentType.getString(arg0_m97e5f41149cad491, "hostname"),
                                    IntegerArgumentType.getInteger(arg0_m97e5f41149cad491, "port"),
                                    EntityArgument.getPlayers(arg0_m97e5f41149cad491, "players")
                                 )
                              )
                        )
                  )
            )
      );
   }

   private static int transfer(
      CommandSourceStack arg0_me7273bf32c082fd8, String arg1_me7273bf32c082fd8, int arg2_me7273bf32c082fd8, Collection<ServerPlayer> arg3_me7273bf32c082fd8
   ) throws CommandSyntaxException {
      if (arg3_me7273bf32c082fd8.isEmpty()) {
         throw ERROR_NO_PLAYERS.create();
      }

      for (ServerPlayer local5_3_me7273bf32c082fd8 : arg3_me7273bf32c082fd8) {
         local5_3_me7273bf32c082fd8.connection.send(new ClientboundTransferPacket(arg1_me7273bf32c082fd8, arg2_me7273bf32c082fd8));
      }

      if (arg3_me7273bf32c082fd8.size() == 1) {
         arg0_me7273bf32c082fd8.sendSuccess(
            () -> Component.translatable(
               "commands.transfer.success.single", arg3_me7273bf32c082fd8.iterator().next().getDisplayName(), arg1_me7273bf32c082fd8, arg2_me7273bf32c082fd8
            ),
            true
         );
      } else {
         arg0_me7273bf32c082fd8.sendSuccess(
            () -> Component.translatable("commands.transfer.success.multiple", arg3_me7273bf32c082fd8.size(), arg1_me7273bf32c082fd8, arg2_me7273bf32c082fd8),
            true
         );
      }

      return arg3_me7273bf32c082fd8.size();
   }
}
