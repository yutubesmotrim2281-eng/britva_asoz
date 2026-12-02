package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;

public class WeatherCommand {
   private static final int DEFAULT_TIME = -1;

   private static int setClear(CommandSourceStack arg0_m7e76663ada39fe41, int arg1_m7e76663ada39fe41) {
      arg0_m7e76663ada39fe41.getServer()
         .overworld()
         .setWeatherParameters(getDuration(arg0_m7e76663ada39fe41, arg1_m7e76663ada39fe41, ServerLevel.RAIN_DELAY), 0, false, false);
      arg0_m7e76663ada39fe41.sendSuccess(() -> Component.translatable("commands.weather.set.clear"), true);
      return arg1_m7e76663ada39fe41;
   }

   private static int setRain(CommandSourceStack arg0_m5c044c1cde0d54cb, int arg1_m5c044c1cde0d54cb) {
      arg0_m5c044c1cde0d54cb.getServer()
         .overworld()
         .setWeatherParameters(0, getDuration(arg0_m5c044c1cde0d54cb, arg1_m5c044c1cde0d54cb, ServerLevel.RAIN_DURATION), true, false);
      arg0_m5c044c1cde0d54cb.sendSuccess(() -> Component.translatable("commands.weather.set.rain"), true);
      return arg1_m5c044c1cde0d54cb;
   }

   private static int getDuration(CommandSourceStack arg0_md7acac897e72068a, int arg1_md7acac897e72068a, IntProvider arg2_md7acac897e72068a) {
      return arg1_md7acac897e72068a == -1 ? arg2_md7acac897e72068a.sample(arg0_md7acac897e72068a.getServer().overworld().getRandom()) : arg1_md7acac897e72068a;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m34dbf3aff8bcc17f) {
      arg0_m34dbf3aff8bcc17f.register(
         Commands.literal("weather")
            .requires(arg0_m42635558a882faef -> arg0_m42635558a882faef.hasPermission(2))
            .then(
               Commands.literal("clear")
                  .executes(arg0_m1d2d483d4be8323f -> setClear(arg0_m1d2d483d4be8323f.getSource(), -1))
                  .then(
                     Commands.argument("duration", TimeArgument.time(1))
                        .executes(
                           arg0_ma521430b6c8242cb -> setClear(
                              arg0_ma521430b6c8242cb.getSource(), IntegerArgumentType.getInteger(arg0_ma521430b6c8242cb, "duration")
                           )
                        )
                  )
            )
            .then(
               Commands.literal("rain")
                  .executes(arg0_m8d51c6f5e57280ab -> setRain(arg0_m8d51c6f5e57280ab.getSource(), -1))
                  .then(
                     Commands.argument("duration", TimeArgument.time(1))
                        .executes(
                           arg0_mceaf0936692ffa99 -> setRain(
                              arg0_mceaf0936692ffa99.getSource(), IntegerArgumentType.getInteger(arg0_mceaf0936692ffa99, "duration")
                           )
                        )
                  )
            )
            .then(
               Commands.literal("thunder")
                  .executes(arg0_mda56e26abd0c0c48 -> setThunder(arg0_mda56e26abd0c0c48.getSource(), -1))
                  .then(
                     Commands.argument("duration", TimeArgument.time(1))
                        .executes(
                           arg0_m4190334dc2afa397 -> setThunder(
                              arg0_m4190334dc2afa397.getSource(), IntegerArgumentType.getInteger(arg0_m4190334dc2afa397, "duration")
                           )
                        )
                  )
            )
      );
   }

   private static int setThunder(CommandSourceStack arg0_m43e236cfec51645b, int arg1_m43e236cfec51645b) {
      arg0_m43e236cfec51645b.getServer()
         .overworld()
         .setWeatherParameters(0, getDuration(arg0_m43e236cfec51645b, arg1_m43e236cfec51645b, ServerLevel.THUNDER_DURATION), true, true);
      arg0_m43e236cfec51645b.sendSuccess(() -> Component.translatable("commands.weather.set.thunder"), true);
      return arg1_m43e236cfec51645b;
   }
}
