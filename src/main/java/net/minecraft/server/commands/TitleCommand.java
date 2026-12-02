package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.function.Function;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;

public class TitleCommand {
   public static void register(CommandDispatcher<CommandSourceStack> arg0_mf82b0123833fd358, CommandBuildContext arg1_mf82b0123833fd358) {
      arg0_mf82b0123833fd358.register(
         Commands.literal("title")
            .requires(arg0_m86421f3491b43cf5 -> arg0_m86421f3491b43cf5.hasPermission(2))
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .then(
                     Commands.literal("clear")
                        .executes(
                           arg0_m9bcded8c6b0a16dd -> clearTitle(
                              arg0_m9bcded8c6b0a16dd.getSource(), EntityArgument.getPlayers(arg0_m9bcded8c6b0a16dd, "targets")
                           )
                        )
                  )
                  .then(
                     Commands.literal("reset")
                        .executes(
                           arg0_mdfbe9112c7ec7e1c -> resetTitle(
                              arg0_mdfbe9112c7ec7e1c.getSource(), EntityArgument.getPlayers(arg0_mdfbe9112c7ec7e1c, "targets")
                           )
                        )
                  )
                  .then(
                     Commands.literal("title")
                        .then(
                           Commands.argument("title", ComponentArgument.textComponent(arg1_mf82b0123833fd358))
                              .executes(
                                 arg0_m5556ae8851577453 -> showTitle(
                                    arg0_m5556ae8851577453.getSource(),
                                    EntityArgument.getPlayers(arg0_m5556ae8851577453, "targets"),
                                    ComponentArgument.getComponent(arg0_m5556ae8851577453, "title"),
                                    "title",
                                    ClientboundSetTitleTextPacket::new
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("subtitle")
                        .then(
                           Commands.argument("title", ComponentArgument.textComponent(arg1_mf82b0123833fd358))
                              .executes(
                                 arg0_mfe0c74f23676d232 -> showTitle(
                                    arg0_mfe0c74f23676d232.getSource(),
                                    EntityArgument.getPlayers(arg0_mfe0c74f23676d232, "targets"),
                                    ComponentArgument.getComponent(arg0_mfe0c74f23676d232, "title"),
                                    "subtitle",
                                    ClientboundSetSubtitleTextPacket::new
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("actionbar")
                        .then(
                           Commands.argument("title", ComponentArgument.textComponent(arg1_mf82b0123833fd358))
                              .executes(
                                 arg0_m75efb854b65d8d07 -> showTitle(
                                    arg0_m75efb854b65d8d07.getSource(),
                                    EntityArgument.getPlayers(arg0_m75efb854b65d8d07, "targets"),
                                    ComponentArgument.getComponent(arg0_m75efb854b65d8d07, "title"),
                                    "actionbar",
                                    ClientboundSetActionBarTextPacket::new
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("times")
                        .then(
                           Commands.argument("fadeIn", TimeArgument.time())
                              .then(
                                 Commands.argument("stay", TimeArgument.time())
                                    .then(
                                       Commands.argument("fadeOut", TimeArgument.time())
                                          .executes(
                                             arg0_m25a8367c2d1968c1 -> setTimes(
                                                arg0_m25a8367c2d1968c1.getSource(),
                                                EntityArgument.getPlayers(arg0_m25a8367c2d1968c1, "targets"),
                                                IntegerArgumentType.getInteger(arg0_m25a8367c2d1968c1, "fadeIn"),
                                                IntegerArgumentType.getInteger(arg0_m25a8367c2d1968c1, "stay"),
                                                IntegerArgumentType.getInteger(arg0_m25a8367c2d1968c1, "fadeOut")
                                             )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static int setTimes(
      CommandSourceStack arg0_mcbb495834f5880d0,
      Collection<ServerPlayer> arg1_mcbb495834f5880d0,
      int arg2_mcbb495834f5880d0,
      int arg3_mcbb495834f5880d0,
      int arg4_mcbb495834f5880d0
   ) {
      ClientboundSetTitlesAnimationPacket local5_1_mcbb495834f5880d0 = new ClientboundSetTitlesAnimationPacket(
         arg2_mcbb495834f5880d0, arg3_mcbb495834f5880d0, arg4_mcbb495834f5880d0
      );

      for (ServerPlayer local7_3_mcbb495834f5880d0 : arg1_mcbb495834f5880d0) {
         local7_3_mcbb495834f5880d0.connection.send(local5_1_mcbb495834f5880d0);
      }

      if (arg1_mcbb495834f5880d0.size() == 1) {
         arg0_mcbb495834f5880d0.sendSuccess(
            () -> Component.translatable("commands.title.times.single", arg1_mcbb495834f5880d0.iterator().next().getDisplayName()), true
         );
      } else {
         arg0_mcbb495834f5880d0.sendSuccess(() -> Component.translatable("commands.title.times.multiple", arg1_mcbb495834f5880d0.size()), true);
      }

      return arg1_mcbb495834f5880d0.size();
   }

   private static int showTitle(
      CommandSourceStack arg0_mc5829de7387d9150,
      Collection<ServerPlayer> arg1_mc5829de7387d9150,
      Component arg2_mc5829de7387d9150,
      String arg3_mc5829de7387d9150,
      Function<Component, Packet<?>> arg4_mc5829de7387d9150
   ) throws CommandSyntaxException {
      for (ServerPlayer local6_2_mc5829de7387d9150 : arg1_mc5829de7387d9150) {
         local6_2_mc5829de7387d9150.connection
            .send(arg4_mc5829de7387d9150.apply(ComponentUtils.updateForEntity(arg0_mc5829de7387d9150, arg2_mc5829de7387d9150, local6_2_mc5829de7387d9150, 0)));
      }

      if (arg1_mc5829de7387d9150.size() == 1) {
         arg0_mc5829de7387d9150.sendSuccess(
            () -> Component.translatable("commands.title.show." + arg3_mc5829de7387d9150 + ".single", arg1_mc5829de7387d9150.iterator().next().getDisplayName()),
            true
         );
      } else {
         arg0_mc5829de7387d9150.sendSuccess(
            () -> Component.translatable("commands.title.show." + arg3_mc5829de7387d9150 + ".multiple", arg1_mc5829de7387d9150.size()), true
         );
      }

      return arg1_mc5829de7387d9150.size();
   }

   private static int resetTitle(CommandSourceStack arg0_m68221bcf4fa0807d, Collection<ServerPlayer> arg1_m68221bcf4fa0807d) {
      ClientboundClearTitlesPacket local2_1_m68221bcf4fa0807d = new ClientboundClearTitlesPacket(true);

      for (ServerPlayer local4_3_m68221bcf4fa0807d : arg1_m68221bcf4fa0807d) {
         local4_3_m68221bcf4fa0807d.connection.send(local2_1_m68221bcf4fa0807d);
      }

      if (arg1_m68221bcf4fa0807d.size() == 1) {
         arg0_m68221bcf4fa0807d.sendSuccess(
            () -> Component.translatable("commands.title.reset.single", arg1_m68221bcf4fa0807d.iterator().next().getDisplayName()), true
         );
      } else {
         arg0_m68221bcf4fa0807d.sendSuccess(() -> Component.translatable("commands.title.reset.multiple", arg1_m68221bcf4fa0807d.size()), true);
      }

      return arg1_m68221bcf4fa0807d.size();
   }

   private static int clearTitle(CommandSourceStack arg0_m0c2583d1ff01886e, Collection<ServerPlayer> arg1_m0c2583d1ff01886e) {
      ClientboundClearTitlesPacket local2_1_m0c2583d1ff01886e = new ClientboundClearTitlesPacket(false);

      for (ServerPlayer local4_3_m0c2583d1ff01886e : arg1_m0c2583d1ff01886e) {
         local4_3_m0c2583d1ff01886e.connection.send(local2_1_m0c2583d1ff01886e);
      }

      if (arg1_m0c2583d1ff01886e.size() == 1) {
         arg0_m0c2583d1ff01886e.sendSuccess(
            () -> Component.translatable("commands.title.cleared.single", arg1_m0c2583d1ff01886e.iterator().next().getDisplayName()), true
         );
      } else {
         arg0_m0c2583d1ff01886e.sendSuccess(() -> Component.translatable("commands.title.cleared.multiple", arg1_m0c2583d1ff01886e.size()), true);
      }

      return arg1_m0c2583d1ff01886e.size();
   }
}
