package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.player.Player;

public class WardenSpawnTrackerCommand {
   private static int resetTracker(CommandSourceStack arg0_m224d235b2322276a, Collection<? extends Player> arg1_m224d235b2322276a) {
      for (Player local3_2_m224d235b2322276a : arg1_m224d235b2322276a) {
         local3_2_m224d235b2322276a.getWardenSpawnTracker().ifPresent(WardenSpawnTracker::reset);
      }

      if (arg1_m224d235b2322276a.size() == 1) {
         arg0_m224d235b2322276a.sendSuccess(
            () -> Component.translatable("commands.warden_spawn_tracker.clear.success.single", arg1_m224d235b2322276a.iterator().next().getDisplayName()), true
         );
      } else {
         arg0_m224d235b2322276a.sendSuccess(
            () -> Component.translatable("commands.warden_spawn_tracker.clear.success.multiple", arg1_m224d235b2322276a.size()), true
         );
      }

      return arg1_m224d235b2322276a.size();
   }

   private static int setWarningLevel(
      CommandSourceStack arg0_mc7c7e783ae184376, Collection<? extends Player> arg1_mc7c7e783ae184376, int arg2_mc7c7e783ae184376
   ) {
      for (Player local4_2_mc7c7e783ae184376 : arg1_mc7c7e783ae184376) {
         local4_2_mc7c7e783ae184376.getWardenSpawnTracker().ifPresent(arg1_mb22f4e88caf8897b -> arg1_mb22f4e88caf8897b.setWarningLevel(arg2_mc7c7e783ae184376));
      }

      if (arg1_mc7c7e783ae184376.size() == 1) {
         arg0_mc7c7e783ae184376.sendSuccess(
            () -> Component.translatable("commands.warden_spawn_tracker.set.success.single", arg1_mc7c7e783ae184376.iterator().next().getDisplayName()), true
         );
      } else {
         arg0_mc7c7e783ae184376.sendSuccess(
            () -> Component.translatable("commands.warden_spawn_tracker.set.success.multiple", arg1_mc7c7e783ae184376.size()), true
         );
      }

      return arg1_mc7c7e783ae184376.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m90c236f4338e72df) {
      arg0_m90c236f4338e72df.register(
         Commands.literal("warden_spawn_tracker")
            .requires(arg0_mb9d05a732d93fed7 -> arg0_mb9d05a732d93fed7.hasPermission(2))
            .then(
               Commands.literal("clear")
                  .executes(
                     arg0_m018f8720e7cae073 -> resetTracker(
                        arg0_m018f8720e7cae073.getSource(), ImmutableList.of(arg0_m018f8720e7cae073.getSource().getPlayerOrException())
                     )
                  )
            )
            .then(
               Commands.literal("set")
                  .then(
                     Commands.argument("warning_level", IntegerArgumentType.integer(0, 4))
                        .executes(
                           arg0_m0323cd32205a877b -> setWarningLevel(
                              arg0_m0323cd32205a877b.getSource(),
                              ImmutableList.of(arg0_m0323cd32205a877b.getSource().getPlayerOrException()),
                              IntegerArgumentType.getInteger(arg0_m0323cd32205a877b, "warning_level")
                           )
                        )
                  )
            )
      );
   }
}
