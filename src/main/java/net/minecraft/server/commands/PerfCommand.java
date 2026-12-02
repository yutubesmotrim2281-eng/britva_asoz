package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.FileZipper;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

public class PerfCommand {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final SimpleCommandExceptionType ERROR_NOT_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.perf.notRunning"));
   private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(
      Component.translatable("commands.perf.alreadyRunning")
   );

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m3b861f68b118c727) {
      arg0_m3b861f68b118c727.register(
         Commands.literal("perf")
            .requires(arg0_mb4de8ee6d6ec4d94 -> arg0_mb4de8ee6d6ec4d94.hasPermission(4))
            .then(Commands.literal("start").executes(arg0_m9e25dfb71cc58114 -> startProfilingDedicatedServer(arg0_m9e25dfb71cc58114.getSource())))
            .then(Commands.literal("stop").executes(arg0_m4aa0b701bb5ba0cf -> stopProfilingDedicatedServer(arg0_m4aa0b701bb5ba0cf.getSource())))
      );
   }

   private static int stopProfilingDedicatedServer(CommandSourceStack arg0_m46d6841263261981) throws CommandSyntaxException {
      MinecraftServer local1_1_m46d6841263261981 = arg0_m46d6841263261981.getServer();
      if (!local1_1_m46d6841263261981.isRecordingMetrics()) {
         throw ERROR_NOT_RUNNING.create();
      }

      local1_1_m46d6841263261981.finishRecordingMetrics();
      return 0;
   }

   private static int startProfilingDedicatedServer(CommandSourceStack arg0_m277a271f2843ecf0) throws CommandSyntaxException {
      MinecraftServer local1_1_m277a271f2843ecf0 = arg0_m277a271f2843ecf0.getServer();
      if (local1_1_m277a271f2843ecf0.isRecordingMetrics()) {
         throw ERROR_ALREADY_RUNNING.create();
      }

      Consumer<ProfileResults> local2_3_m277a271f2843ecf0 = arg1_m94beff98644a15a7 -> whenStopped(arg0_m277a271f2843ecf0, arg1_m94beff98644a15a7);
      Consumer<Path> local3_4_m277a271f2843ecf0 = arg2_mc09f745784a28ab0 -> saveResults(
         arg0_m277a271f2843ecf0, arg2_mc09f745784a28ab0, local1_1_m277a271f2843ecf0
      );
      local1_1_m277a271f2843ecf0.startRecordingMetrics(local2_3_m277a271f2843ecf0, local3_4_m277a271f2843ecf0);
      arg0_m277a271f2843ecf0.sendSuccess(() -> Component.translatable("commands.perf.started"), false);
      return 0;
   }

   private static void whenStopped(CommandSourceStack arg0_m32098b8f3e8a84e7, ProfileResults arg1_m32098b8f3e8a84e7) {
      if (arg1_m32098b8f3e8a84e7 != EmptyProfileResults.EMPTY) {
         int local2_1_m32098b8f3e8a84e7 = arg1_m32098b8f3e8a84e7.getTickDuration();
         double local3_2_m32098b8f3e8a84e7 = (double)arg1_m32098b8f3e8a84e7.getNanoDuration() / TimeUtil.NANOSECONDS_PER_SECOND;
         arg0_m32098b8f3e8a84e7.sendSuccess(
            () -> Component.translatable(
               "commands.perf.stopped",
               String.format(Locale.ROOT, "%.2f", local3_2_m32098b8f3e8a84e7),
               local2_1_m32098b8f3e8a84e7,
               String.format(Locale.ROOT, "%.2f", local2_1_m32098b8f3e8a84e7 / local3_2_m32098b8f3e8a84e7)
            ),
            false
         );
      }
   }

   private static void saveResults(CommandSourceStack arg0_m4defef84959b4e6d, Path arg1_m4defef84959b4e6d, MinecraftServer arg2_m4defef84959b4e6d) {
      String local3_1_m4defef84959b4e6d = String.format(
         Locale.ROOT,
         "%s-%s-%s",
         Util.getFilenameFormattedDateTime(),
         arg2_m4defef84959b4e6d.getWorldData().getLevelName(),
         SharedConstants.getCurrentVersion().getId()
      );

      String local4_2_m4defef84959b4e6d;
      try {
         local4_2_m4defef84959b4e6d = FileUtil.findAvailableName(MetricsPersister.PROFILING_RESULTS_DIR, local3_1_m4defef84959b4e6d, ".zip");
      } catch (IOException local5_4_m4defef84959b4e6d) {
         arg0_m4defef84959b4e6d.sendFailure(Component.translatable("commands.perf.reportFailed"));
         LOGGER.error("Failed to create report name", local5_4_m4defef84959b4e6d);
         return;
      }

      try (FileZipper local5_6_m4defef84959b4e6d = new FileZipper(MetricsPersister.PROFILING_RESULTS_DIR.resolve(local4_2_m4defef84959b4e6d))) {
         local5_6_m4defef84959b4e6d.add(Paths.get("system.txt"), arg2_m4defef84959b4e6d.fillSystemReport(new SystemReport()).toLineSeparatedString());
         local5_6_m4defef84959b4e6d.add(arg1_m4defef84959b4e6d);
      }

      try {
         FileUtils.forceDelete(arg1_m4defef84959b4e6d.toFile());
      } catch (IOException local5_16_m4defef84959b4e6d) {
         LOGGER.warn("Failed to delete temporary profiling file {}", arg1_m4defef84959b4e6d, local5_16_m4defef84959b4e6d);
      }

      arg0_m4defef84959b4e6d.sendSuccess(() -> Component.translatable("commands.perf.reportSaved", local4_2_m4defef84959b4e6d), false);
   }
}
