package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.MacroFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.timers.FunctionCallback;
import net.minecraft.world.level.timers.FunctionTagCallback;
import net.minecraft.world.level.timers.TimerQueue;

public class ScheduleCommand {
   private static final SimpleCommandExceptionType ERROR_SAME_TICK = new SimpleCommandExceptionType(Component.translatable("commands.schedule.same_tick"));
   private static final DynamicCommandExceptionType ERROR_CANT_REMOVE = new DynamicCommandExceptionType(
      arg0_mb0c1fae29b1941d8 -> Component.translatableEscape("commands.schedule.cleared.failure", arg0_mb0c1fae29b1941d8)
   );
   private static final SimpleCommandExceptionType ERROR_MACRO = new SimpleCommandExceptionType(Component.translatableEscape("commands.schedule.macro"));
   private static final SuggestionProvider<CommandSourceStack> SUGGEST_SCHEDULE = (arg0_m7854203970b8acc2, arg1_m7854203970b8acc2) -> SharedSuggestionProvider.suggest(
      arg0_m7854203970b8acc2.getSource().getServer().getWorldData().overworldData().getScheduledEvents().getEventsIds(), arg1_m7854203970b8acc2
   );

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m4bd1849b3d302218) {
      arg0_m4bd1849b3d302218.register(
         Commands.literal("schedule")
            .requires(arg0_mefadb198e10f82f8 -> arg0_mefadb198e10f82f8.hasPermission(2))
            .then(
               Commands.literal("function")
                  .then(
                     Commands.argument("function", FunctionArgument.functions())
                        .suggests(FunctionCommand.SUGGEST_FUNCTION)
                        .then(
                           Commands.argument("time", TimeArgument.time())
                              .executes(
                                 arg0_m1bd009fc3566d40d -> schedule(
                                    arg0_m1bd009fc3566d40d.getSource(),
                                    FunctionArgument.getFunctionOrTag(arg0_m1bd009fc3566d40d, "function"),
                                    IntegerArgumentType.getInteger(arg0_m1bd009fc3566d40d, "time"),
                                    true
                                 )
                              )
                              .then(
                                 Commands.literal("append")
                                    .executes(
                                       arg0_mb4d19603e1aca6f3 -> schedule(
                                          arg0_mb4d19603e1aca6f3.getSource(),
                                          FunctionArgument.getFunctionOrTag(arg0_mb4d19603e1aca6f3, "function"),
                                          IntegerArgumentType.getInteger(arg0_mb4d19603e1aca6f3, "time"),
                                          false
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("replace")
                                    .executes(
                                       arg0_mb6cc08c4f7923aed -> schedule(
                                          arg0_mb6cc08c4f7923aed.getSource(),
                                          FunctionArgument.getFunctionOrTag(arg0_mb6cc08c4f7923aed, "function"),
                                          IntegerArgumentType.getInteger(arg0_mb6cc08c4f7923aed, "time"),
                                          true
                                       )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("clear")
                  .then(
                     Commands.argument("function", StringArgumentType.greedyString())
                        .suggests(SUGGEST_SCHEDULE)
                        .executes(
                           arg0_ma512dd2d28ae270a -> remove(
                              arg0_ma512dd2d28ae270a.getSource(), StringArgumentType.getString(arg0_ma512dd2d28ae270a, "function")
                           )
                        )
                  )
            )
      );
   }

   private static int schedule(
      CommandSourceStack arg0_m8e0b99f66848bd0b,
      Pair<ResourceLocation, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> arg1_m8e0b99f66848bd0b,
      int arg2_m8e0b99f66848bd0b,
      boolean arg3_m8e0b99f66848bd0b
   ) throws CommandSyntaxException {
      if (arg2_m8e0b99f66848bd0b == 0) {
         throw ERROR_SAME_TICK.create();
      }

      long local4_2_m8e0b99f66848bd0b = arg0_m8e0b99f66848bd0b.getLevel().getGameTime() + arg2_m8e0b99f66848bd0b;
      ResourceLocation local6_3_m8e0b99f66848bd0b = arg1_m8e0b99f66848bd0b.getFirst();
      TimerQueue<MinecraftServer> local7_4_m8e0b99f66848bd0b = arg0_m8e0b99f66848bd0b.getServer().getWorldData().overworldData().getScheduledEvents();
      Optional<CommandFunction<CommandSourceStack>> local8_5_m8e0b99f66848bd0b = arg1_m8e0b99f66848bd0b.getSecond().left();
      if (local8_5_m8e0b99f66848bd0b.isPresent()) {
         if (local8_5_m8e0b99f66848bd0b.get() instanceof MacroFunction) {
            throw ERROR_MACRO.create();
         }

         String local9_7_m8e0b99f66848bd0b = local6_3_m8e0b99f66848bd0b.toString();
         if (arg3_m8e0b99f66848bd0b) {
            local7_4_m8e0b99f66848bd0b.remove(local9_7_m8e0b99f66848bd0b);
         }

         local7_4_m8e0b99f66848bd0b.schedule(local9_7_m8e0b99f66848bd0b, local4_2_m8e0b99f66848bd0b, new FunctionCallback(local6_3_m8e0b99f66848bd0b));
         arg0_m8e0b99f66848bd0b.sendSuccess(
            () -> Component.translatable(
               "commands.schedule.created.function", Component.translationArg(local6_3_m8e0b99f66848bd0b), arg2_m8e0b99f66848bd0b, local4_2_m8e0b99f66848bd0b
            ),
            true
         );
      } else {
         String local9_11_m8e0b99f66848bd0b = "#" + local6_3_m8e0b99f66848bd0b;
         if (arg3_m8e0b99f66848bd0b) {
            local7_4_m8e0b99f66848bd0b.remove(local9_11_m8e0b99f66848bd0b);
         }

         local7_4_m8e0b99f66848bd0b.schedule(local9_11_m8e0b99f66848bd0b, local4_2_m8e0b99f66848bd0b, new FunctionTagCallback(local6_3_m8e0b99f66848bd0b));
         arg0_m8e0b99f66848bd0b.sendSuccess(
            () -> Component.translatable(
               "commands.schedule.created.tag", Component.translationArg(local6_3_m8e0b99f66848bd0b), arg2_m8e0b99f66848bd0b, local4_2_m8e0b99f66848bd0b
            ),
            true
         );
      }

      return Math.floorMod(local4_2_m8e0b99f66848bd0b, Integer.MAX_VALUE);
   }

   private static int remove(CommandSourceStack arg0_m01da428d59251ab6, String arg1_m01da428d59251ab6) throws CommandSyntaxException {
      int local2_1_m01da428d59251ab6 = arg0_m01da428d59251ab6.getServer().getWorldData().overworldData().getScheduledEvents().remove(arg1_m01da428d59251ab6);
      if (local2_1_m01da428d59251ab6 == 0) {
         throw ERROR_CANT_REMOVE.create(arg1_m01da428d59251ab6);
      }

      arg0_m01da428d59251ab6.sendSuccess(
         () -> Component.translatable("commands.schedule.cleared.success", local2_1_m01da428d59251ab6, arg1_m01da428d59251ab6), true
      );
      return local2_1_m01da428d59251ab6;
   }
}
