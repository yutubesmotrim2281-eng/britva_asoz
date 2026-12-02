package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class TimeCommand {
   public static int addTime(CommandSourceStack arg0_m63205f7bd1c0a62a, int arg1_m63205f7bd1c0a62a) {
      for (ServerLevel local3_2_m63205f7bd1c0a62a : arg0_m63205f7bd1c0a62a.getServer().getAllLevels()) {
         local3_2_m63205f7bd1c0a62a.setDayTime(local3_2_m63205f7bd1c0a62a.getDayTime() + arg1_m63205f7bd1c0a62a);
      }

      arg0_m63205f7bd1c0a62a.getServer().forceTimeSynchronization();
      int local2_5_m63205f7bd1c0a62a = getDayTime(arg0_m63205f7bd1c0a62a.getLevel());
      arg0_m63205f7bd1c0a62a.sendSuccess(() -> Component.translatable("commands.time.set", local2_5_m63205f7bd1c0a62a), true);
      return local2_5_m63205f7bd1c0a62a;
   }

   private static int queryTime(CommandSourceStack arg0_m5f80be13cff9673a, int arg1_m5f80be13cff9673a) {
      arg0_m5f80be13cff9673a.sendSuccess(() -> Component.translatable("commands.time.query", arg1_m5f80be13cff9673a), false);
      return arg1_m5f80be13cff9673a;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m15e0c1046cb2ce67) {
      arg0_m15e0c1046cb2ce67.register(
         Commands.literal("time")
            .requires(arg0_m00bfcacced169a1f -> arg0_m00bfcacced169a1f.hasPermission(2))
            .then(
               Commands.literal("set")
                  .then(Commands.literal("day").executes(arg0_m43222de11fc3d1d6 -> setTime(arg0_m43222de11fc3d1d6.getSource(), 1000)))
                  .then(Commands.literal("noon").executes(arg0_mc6947dd7aa96853a -> setTime(arg0_mc6947dd7aa96853a.getSource(), 6000)))
                  .then(Commands.literal("night").executes(arg0_m6ca5f01c87f52f1a -> setTime(arg0_m6ca5f01c87f52f1a.getSource(), 13000)))
                  .then(Commands.literal("midnight").executes(arg0_m4be9e3d4e84f99aa -> setTime(arg0_m4be9e3d4e84f99aa.getSource(), 18000)))
                  .then(
                     Commands.argument("time", TimeArgument.time())
                        .executes(
                           arg0_m00f4811dba067149 -> setTime(arg0_m00f4811dba067149.getSource(), IntegerArgumentType.getInteger(arg0_m00f4811dba067149, "time"))
                        )
                  )
            )
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("time", TimeArgument.time())
                        .executes(
                           arg0_m6671cc770a67d499 -> addTime(arg0_m6671cc770a67d499.getSource(), IntegerArgumentType.getInteger(arg0_m6671cc770a67d499, "time"))
                        )
                  )
            )
            .then(
               Commands.literal("query")
                  .then(
                     Commands.literal("daytime")
                        .executes(
                           arg0_m51df5ca7b7ef97e4 -> queryTime(arg0_m51df5ca7b7ef97e4.getSource(), getDayTime(arg0_m51df5ca7b7ef97e4.getSource().getLevel()))
                        )
                  )
                  .then(
                     Commands.literal("gametime")
                        .executes(
                           arg0_m175ad17ec4da793f -> queryTime(
                              arg0_m175ad17ec4da793f.getSource(), (int)(arg0_m175ad17ec4da793f.getSource().getLevel().getGameTime() % 2147483647L)
                           )
                        )
                  )
                  .then(
                     Commands.literal("day")
                        .executes(
                           arg0_m91dc06382653a15e -> queryTime(
                              arg0_m91dc06382653a15e.getSource(), (int)(arg0_m91dc06382653a15e.getSource().getLevel().getDayTime() / 24000L % 2147483647L)
                           )
                        )
                  )
            )
      );
   }

   private static int getDayTime(ServerLevel arg0_m820744f04e613ec8) {
      return (int)(arg0_m820744f04e613ec8.getDayTime() % 24000L);
   }

   public static int setTime(CommandSourceStack arg0_m0fa87c24f82da03a, int arg1_m0fa87c24f82da03a) {
      for (ServerLevel local3_2_m0fa87c24f82da03a : arg0_m0fa87c24f82da03a.getServer().getAllLevels()) {
         local3_2_m0fa87c24f82da03a.setDayTime(arg1_m0fa87c24f82da03a);
      }

      arg0_m0fa87c24f82da03a.getServer().forceTimeSynchronization();
      arg0_m0fa87c24f82da03a.sendSuccess(() -> Component.translatable("commands.time.set", arg1_m0fa87c24f82da03a), true);
      return getDayTime(arg0_m0fa87c24f82da03a.getLevel());
   }
}
