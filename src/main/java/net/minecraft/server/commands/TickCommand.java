package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.util.TimeUtil;

public class TickCommand {
   private static final float MAX_TICKRATE = 10000.0F;
   private static final String DEFAULT_TICKRATE = String.valueOf(20);

   private static int step(CommandSourceStack arg0_m7ca0f876cf681e64, int arg1_m7ca0f876cf681e64) {
      ServerTickRateManager local2_1_m7ca0f876cf681e64 = arg0_m7ca0f876cf681e64.getServer().tickRateManager();
      boolean local3_2_m7ca0f876cf681e64 = local2_1_m7ca0f876cf681e64.stepGameIfPaused(arg1_m7ca0f876cf681e64);
      if (local3_2_m7ca0f876cf681e64) {
         arg0_m7ca0f876cf681e64.sendSuccess(() -> Component.translatable("commands.tick.step.success", arg1_m7ca0f876cf681e64), true);
      } else {
         arg0_m7ca0f876cf681e64.sendFailure(Component.translatable("commands.tick.step.fail"));
      }

      return 1;
   }

   private static int stopSprinting(CommandSourceStack arg0_m65204669ee8d1ea6) {
      ServerTickRateManager local1_1_m65204669ee8d1ea6 = arg0_m65204669ee8d1ea6.getServer().tickRateManager();
      boolean local2_2_m65204669ee8d1ea6 = local1_1_m65204669ee8d1ea6.stopSprinting();
      if (local2_2_m65204669ee8d1ea6) {
         arg0_m65204669ee8d1ea6.sendSuccess(() -> Component.translatable("commands.tick.sprint.stop.success"), true);
         return 1;
      } else {
         arg0_m65204669ee8d1ea6.sendFailure(Component.translatable("commands.tick.sprint.stop.fail"));
         return 0;
      }
   }

   private static int stopStepping(CommandSourceStack arg0_m15349014e352ae52) {
      ServerTickRateManager local1_1_m15349014e352ae52 = arg0_m15349014e352ae52.getServer().tickRateManager();
      boolean local2_2_m15349014e352ae52 = local1_1_m15349014e352ae52.stopStepping();
      if (local2_2_m15349014e352ae52) {
         arg0_m15349014e352ae52.sendSuccess(() -> Component.translatable("commands.tick.step.stop.success"), true);
         return 1;
      } else {
         arg0_m15349014e352ae52.sendFailure(Component.translatable("commands.tick.step.stop.fail"));
         return 0;
      }
   }

   private static int setFreeze(CommandSourceStack arg0_me67a98934e893e53, boolean arg1_me67a98934e893e53) {
      ServerTickRateManager local2_1_me67a98934e893e53 = arg0_me67a98934e893e53.getServer().tickRateManager();
      if (arg1_me67a98934e893e53) {
         if (local2_1_me67a98934e893e53.isSprinting()) {
            local2_1_me67a98934e893e53.stopSprinting();
         }

         if (local2_1_me67a98934e893e53.isSteppingForward()) {
            local2_1_me67a98934e893e53.stopStepping();
         }
      }

      local2_1_me67a98934e893e53.setFrozen(arg1_me67a98934e893e53);
      if (arg1_me67a98934e893e53) {
         arg0_me67a98934e893e53.sendSuccess(() -> Component.translatable("commands.tick.status.frozen"), true);
      } else {
         arg0_me67a98934e893e53.sendSuccess(() -> Component.translatable("commands.tick.status.running"), true);
      }

      return arg1_me67a98934e893e53 ? 1 : 0;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mf63ce2a509bb8f44) {
      arg0_mf63ce2a509bb8f44.register(
         Commands.literal("tick")
            .requires(arg0_md0781e65073be491 -> arg0_md0781e65073be491.hasPermission(3))
            .then(Commands.literal("query").executes(arg0_m36698d2adf4fcbe1 -> tickQuery(arg0_m36698d2adf4fcbe1.getSource())))
            .then(
               Commands.literal("rate")
                  .then(
                     Commands.argument("rate", FloatArgumentType.floatArg(1.0F, 10000.0F))
                        .suggests(
                           (arg0_mfd10d0df3a108788, arg1_mfd10d0df3a108788) -> SharedSuggestionProvider.suggest(
                              new String[]{DEFAULT_TICKRATE}, arg1_mfd10d0df3a108788
                           )
                        )
                        .executes(
                           arg0_m2202adee44a27e97 -> setTickingRate(
                              arg0_m2202adee44a27e97.getSource(), FloatArgumentType.getFloat(arg0_m2202adee44a27e97, "rate")
                           )
                        )
                  )
            )
            .then(
               Commands.literal("step")
                  .executes(arg0_me4e4f756904d1abe -> step(arg0_me4e4f756904d1abe.getSource(), 1))
                  .then(Commands.literal("stop").executes(arg0_m6d8fc30243186384 -> stopStepping(arg0_m6d8fc30243186384.getSource())))
                  .then(
                     Commands.argument("time", TimeArgument.time(1))
                        .suggests(
                           (arg0_m3a7a8c48f5b6a06e, arg1_m3a7a8c48f5b6a06e) -> SharedSuggestionProvider.suggest(
                              new String[]{"1t", "1s"}, arg1_m3a7a8c48f5b6a06e
                           )
                        )
                        .executes(
                           arg0_mcbd58713c31bc44f -> step(arg0_mcbd58713c31bc44f.getSource(), IntegerArgumentType.getInteger(arg0_mcbd58713c31bc44f, "time"))
                        )
                  )
            )
            .then(
               Commands.literal("sprint")
                  .then(Commands.literal("stop").executes(arg0_m15928ff55497945d -> stopSprinting(arg0_m15928ff55497945d.getSource())))
                  .then(
                     Commands.argument("time", TimeArgument.time(1))
                        .suggests(
                           (arg0_m8b7a1edc7b76bc2a, arg1_m8b7a1edc7b76bc2a) -> SharedSuggestionProvider.suggest(
                              new String[]{"60s", "1d", "3d"}, arg1_m8b7a1edc7b76bc2a
                           )
                        )
                        .executes(
                           arg0_m496382b20838f8e2 -> sprint(arg0_m496382b20838f8e2.getSource(), IntegerArgumentType.getInteger(arg0_m496382b20838f8e2, "time"))
                        )
                  )
            )
            .then(Commands.literal("unfreeze").executes(arg0_m213b7b498695c428 -> setFreeze(arg0_m213b7b498695c428.getSource(), false)))
            .then(Commands.literal("freeze").executes(arg0_m2f76a72c1368506d -> setFreeze(arg0_m2f76a72c1368506d.getSource(), true)))
      );
   }

   private static String nanosToMilisString(long arg0_m64cb7840239a6f9c) {
      return String.format(Locale.ROOT, "%.1f", (float)arg0_m64cb7840239a6f9c / (float)TimeUtil.NANOSECONDS_PER_MILLISECOND);
   }

   private static int setTickingRate(CommandSourceStack arg0_maaaeb4ab17a08b9c, float arg1_maaaeb4ab17a08b9c) {
      ServerTickRateManager local2_1_maaaeb4ab17a08b9c = arg0_maaaeb4ab17a08b9c.getServer().tickRateManager();
      local2_1_maaaeb4ab17a08b9c.setTickRate(arg1_maaaeb4ab17a08b9c);
      String local3_2_maaaeb4ab17a08b9c = String.format(Locale.ROOT, "%.1f", arg1_maaaeb4ab17a08b9c);
      arg0_maaaeb4ab17a08b9c.sendSuccess(() -> Component.translatable("commands.tick.rate.success", local3_2_maaaeb4ab17a08b9c), true);
      return (int)arg1_maaaeb4ab17a08b9c;
   }

   private static int tickQuery(CommandSourceStack arg0_m8fc69f9d21b0e11e) {
      ServerTickRateManager local1_1_m8fc69f9d21b0e11e = arg0_m8fc69f9d21b0e11e.getServer().tickRateManager();
      String local2_2_m8fc69f9d21b0e11e = nanosToMilisString(arg0_m8fc69f9d21b0e11e.getServer().getAverageTickTimeNanos());
      float local3_3_m8fc69f9d21b0e11e = local1_1_m8fc69f9d21b0e11e.tickrate();
      String local4_4_m8fc69f9d21b0e11e = String.format(Locale.ROOT, "%.1f", local3_3_m8fc69f9d21b0e11e);
      if (local1_1_m8fc69f9d21b0e11e.isSprinting()) {
         arg0_m8fc69f9d21b0e11e.sendSuccess(() -> Component.translatable("commands.tick.status.sprinting"), false);
         arg0_m8fc69f9d21b0e11e.sendSuccess(
            () -> Component.translatable("commands.tick.query.rate.sprinting", local4_4_m8fc69f9d21b0e11e, local2_2_m8fc69f9d21b0e11e), false
         );
      } else {
         if (local1_1_m8fc69f9d21b0e11e.isFrozen()) {
            arg0_m8fc69f9d21b0e11e.sendSuccess(() -> Component.translatable("commands.tick.status.frozen"), false);
         } else if (local1_1_m8fc69f9d21b0e11e.nanosecondsPerTick() < arg0_m8fc69f9d21b0e11e.getServer().getAverageTickTimeNanos()) {
            arg0_m8fc69f9d21b0e11e.sendSuccess(() -> Component.translatable("commands.tick.status.lagging"), false);
         } else {
            arg0_m8fc69f9d21b0e11e.sendSuccess(() -> Component.translatable("commands.tick.status.running"), false);
         }

         String local5_9_m8fc69f9d21b0e11e = nanosToMilisString(local1_1_m8fc69f9d21b0e11e.nanosecondsPerTick());
         arg0_m8fc69f9d21b0e11e.sendSuccess(
            () -> Component.translatable("commands.tick.query.rate.running", local4_4_m8fc69f9d21b0e11e, local2_2_m8fc69f9d21b0e11e, local5_9_m8fc69f9d21b0e11e),
            false
         );
      }

      long[] local5_11_m8fc69f9d21b0e11e = Arrays.copyOf(
         arg0_m8fc69f9d21b0e11e.getServer().getTickTimesNanos(), arg0_m8fc69f9d21b0e11e.getServer().getTickTimesNanos().length
      );
      Arrays.sort(local5_11_m8fc69f9d21b0e11e);
      String local6_12_m8fc69f9d21b0e11e = nanosToMilisString(local5_11_m8fc69f9d21b0e11e[local5_11_m8fc69f9d21b0e11e.length / 2]);
      String local7_13_m8fc69f9d21b0e11e = nanosToMilisString(local5_11_m8fc69f9d21b0e11e[(int)(local5_11_m8fc69f9d21b0e11e.length * 0.95)]);
      String local8_14_m8fc69f9d21b0e11e = nanosToMilisString(local5_11_m8fc69f9d21b0e11e[(int)(local5_11_m8fc69f9d21b0e11e.length * 0.99)]);
      arg0_m8fc69f9d21b0e11e.sendSuccess(
         () -> Component.translatable(
            "commands.tick.query.percentiles",
            local6_12_m8fc69f9d21b0e11e,
            local7_13_m8fc69f9d21b0e11e,
            local8_14_m8fc69f9d21b0e11e,
            local5_11_m8fc69f9d21b0e11e.length
         ),
         false
      );
      return (int)local3_3_m8fc69f9d21b0e11e;
   }

   private static int sprint(CommandSourceStack arg0_mbf92eb072af4e2cd, int arg1_mbf92eb072af4e2cd) {
      boolean local2_1_mbf92eb072af4e2cd = arg0_mbf92eb072af4e2cd.getServer().tickRateManager().requestGameToSprint(arg1_mbf92eb072af4e2cd);
      if (local2_1_mbf92eb072af4e2cd) {
         arg0_mbf92eb072af4e2cd.sendSuccess(() -> Component.translatable("commands.tick.sprint.stop.success"), true);
      }

      arg0_mbf92eb072af4e2cd.sendSuccess(() -> Component.translatable("commands.tick.status.sprinting"), true);
      return 1;
   }
}
