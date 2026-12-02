package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.TraceCallbacks;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.ProfileResults;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class DebugCommand {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final SimpleCommandExceptionType ERROR_NOT_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.debug.notRunning"));
   private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(
      Component.translatable("commands.debug.alreadyRunning")
   );
   static final SimpleCommandExceptionType NO_RECURSIVE_TRACES = new SimpleCommandExceptionType(Component.translatable("commands.debug.function.noRecursion"));
   static final SimpleCommandExceptionType NO_RETURN_RUN = new SimpleCommandExceptionType(Component.translatable("commands.debug.function.noReturnRun"));

   private static int stop(CommandSourceStack arg0_mce00c9b2007cd1cb) throws CommandSyntaxException {
      MinecraftServer local1_1_mce00c9b2007cd1cb = arg0_mce00c9b2007cd1cb.getServer();
      if (!local1_1_mce00c9b2007cd1cb.isTimeProfilerRunning()) {
         throw ERROR_NOT_RUNNING.create();
      }

      ProfileResults local2_3_mce00c9b2007cd1cb = local1_1_mce00c9b2007cd1cb.stopTimeProfiler();
      double local3_4_mce00c9b2007cd1cb = (double)local2_3_mce00c9b2007cd1cb.getNanoDuration() / TimeUtil.NANOSECONDS_PER_SECOND;
      double local5_5_mce00c9b2007cd1cb = local2_3_mce00c9b2007cd1cb.getTickDuration() / local3_4_mce00c9b2007cd1cb;
      arg0_mce00c9b2007cd1cb.sendSuccess(
         () -> Component.translatable(
            "commands.debug.stopped",
            String.format(Locale.ROOT, "%.2f", local3_4_mce00c9b2007cd1cb),
            local2_3_mce00c9b2007cd1cb.getTickDuration(),
            String.format(Locale.ROOT, "%.2f", local5_5_mce00c9b2007cd1cb)
         ),
         true
      );
      return (int)local5_5_mce00c9b2007cd1cb;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mb697b4de1c92e72a) {
      arg0_mb697b4de1c92e72a.register(
         Commands.literal("debug")
            .requires(arg0_mbf352260fb3341bc -> arg0_mbf352260fb3341bc.hasPermission(3))
            .then(Commands.literal("start").executes(arg0_m87aafcfa5c1d8faa -> start(arg0_m87aafcfa5c1d8faa.getSource())))
            .then(Commands.literal("stop").executes(arg0_m0a36e981cdd7e02f -> stop(arg0_m0a36e981cdd7e02f.getSource())))
            .then(
               Commands.literal("function")
                  .requires(arg0_m7c1aa77ee207e775 -> arg0_m7c1aa77ee207e775.hasPermission(3))
                  .then(
                     Commands.argument("name", FunctionArgument.functions())
                        .suggests(FunctionCommand.SUGGEST_FUNCTION)
                        .executes(new DebugCommand.TraceCustomExecutor())
                  )
            )
      );
   }

   private static int start(CommandSourceStack arg0_mdacd5bc2536e894f) throws CommandSyntaxException {
      MinecraftServer local1_1_mdacd5bc2536e894f = arg0_mdacd5bc2536e894f.getServer();
      if (local1_1_mdacd5bc2536e894f.isTimeProfilerRunning()) {
         throw ERROR_ALREADY_RUNNING.create();
      }

      local1_1_mdacd5bc2536e894f.startTimeProfiler();
      arg0_mdacd5bc2536e894f.sendSuccess(() -> Component.translatable("commands.debug.started"), true);
      return 0;
   }

   static class TraceCustomExecutor
      extends CustomCommandExecutor.WithErrorHandling<CommandSourceStack>
      implements CustomCommandExecutor.CommandAdapter<CommandSourceStack> {
      public void runGuarded(
         CommandSourceStack arg0_m265586c1b2c09f2c,
         ContextChain<CommandSourceStack> arg1_m265586c1b2c09f2c,
         ChainModifiers arg2_m265586c1b2c09f2c,
         ExecutionControl<CommandSourceStack> arg3_m265586c1b2c09f2c
      ) throws CommandSyntaxException {
         if (arg2_m265586c1b2c09f2c.isReturn()) {
            throw DebugCommand.NO_RETURN_RUN.create();
         }

         if (arg3_m265586c1b2c09f2c.tracer() != null) {
            throw DebugCommand.NO_RECURSIVE_TRACES.create();
         }

         CommandContext<CommandSourceStack> local5_3_m265586c1b2c09f2c = arg1_m265586c1b2c09f2c.getTopContext();
         Collection<CommandFunction<CommandSourceStack>> local6_4_m265586c1b2c09f2c = FunctionArgument.getFunctions(local5_3_m265586c1b2c09f2c, "name");
         MinecraftServer local7_5_m265586c1b2c09f2c = arg0_m265586c1b2c09f2c.getServer();
         String local8_6_m265586c1b2c09f2c = "debug-trace-" + Util.getFilenameFormattedDateTime() + ".txt";
         CommandDispatcher<CommandSourceStack> local9_7_m265586c1b2c09f2c = arg0_m265586c1b2c09f2c.getServer().getFunctions().getDispatcher();
         int local10_8_m265586c1b2c09f2c = 0;

         try {
            Path local11_9_m265586c1b2c09f2c = local7_5_m265586c1b2c09f2c.getFile("debug");
            Files.createDirectories(local11_9_m265586c1b2c09f2c);
            final PrintWriter local12_10_m265586c1b2c09f2c = new PrintWriter(
               Files.newBufferedWriter(local11_9_m265586c1b2c09f2c.resolve(local8_6_m265586c1b2c09f2c), StandardCharsets.UTF_8)
            );
            DebugCommand.Tracer local13_11_m265586c1b2c09f2c = new DebugCommand.Tracer(local12_10_m265586c1b2c09f2c);
            arg3_m265586c1b2c09f2c.tracer(local13_11_m265586c1b2c09f2c);

            for (final CommandFunction<CommandSourceStack> local15_13_m265586c1b2c09f2c : local6_4_m265586c1b2c09f2c) {
               try {
                  CommandSourceStack local16_14_m265586c1b2c09f2c = arg0_m265586c1b2c09f2c.withSource(local13_11_m265586c1b2c09f2c).withMaximumPermission(2);
                  InstantiatedFunction<CommandSourceStack> local17_15_m265586c1b2c09f2c = local15_13_m265586c1b2c09f2c.instantiate(
                     null, local9_7_m265586c1b2c09f2c
                  );
                  arg3_m265586c1b2c09f2c.queueNext(
                     (new CallFunction<CommandSourceStack>(local17_15_m265586c1b2c09f2c, CommandResultCallback.EMPTY, false) {
                           public void execute(
                              CommandSourceStack arg0_mc260b7800dca9239,
                              ExecutionContext<CommandSourceStack> arg1_mc260b7800dca9239,
                              Frame arg2_mc260b7800dca9239
                           ) {
                              local12_10_m265586c1b2c09f2c.println(local15_13_m265586c1b2c09f2c.id());
                              super.execute(arg0_mc260b7800dca9239, arg1_mc260b7800dca9239, arg2_mc260b7800dca9239);
                           }
                        })
                        .bind(local16_14_m265586c1b2c09f2c)
                  );
                  local10_8_m265586c1b2c09f2c += local17_15_m265586c1b2c09f2c.entries().size();
               } catch (FunctionInstantiationException local16_18_m265586c1b2c09f2c) {
                  arg0_m265586c1b2c09f2c.sendFailure(local16_18_m265586c1b2c09f2c.messageComponent());
               }
            }
         } catch (IOException | UncheckedIOException local11_22_m265586c1b2c09f2c) {
            DebugCommand.LOGGER.warn("Tracing failed", local11_22_m265586c1b2c09f2c);
            arg0_m265586c1b2c09f2c.sendFailure(Component.translatable("commands.debug.function.traceFailed"));
         }

         int local11_24_m265586c1b2c09f2c = local10_8_m265586c1b2c09f2c;
         arg3_m265586c1b2c09f2c.queueNext(
            (arg4_m6a4da74453b33ea2, arg5_m6a4da74453b33ea2) -> {
               if (local6_4_m265586c1b2c09f2c.size() == 1) {
                  arg0_m265586c1b2c09f2c.sendSuccess(
                     () -> Component.translatable(
                        "commands.debug.function.success.single",
                        local11_24_m265586c1b2c09f2c,
                        Component.translationArg(local6_4_m265586c1b2c09f2c.iterator().next().id()),
                        local8_6_m265586c1b2c09f2c
                     ),
                     true
                  );
               } else {
                  arg0_m265586c1b2c09f2c.sendSuccess(
                     () -> Component.translatable(
                        "commands.debug.function.success.multiple", local11_24_m265586c1b2c09f2c, local6_4_m265586c1b2c09f2c.size(), local8_6_m265586c1b2c09f2c
                     ),
                     true
                  );
               }
            }
         );
      }
   }

   static class Tracer implements CommandSource, TraceCallbacks {
      public static final int INDENT_OFFSET = 1;
      private final PrintWriter output;
      private int lastIndent;
      private boolean waitingForResult;

      @Override
      public void sendSystemMessage(Component arg0_m4582023eb5c52ebd) {
         this.newLine();
         this.printIndent(this.lastIndent + 1);
         this.output.print("[M] ");
         this.output.println(arg0_m4582023eb5c52ebd.getString());
      }

      @Override
      public void onCall(int arg0_m16047caedbac292a, ResourceLocation arg1_m16047caedbac292a, int arg2_m16047caedbac292a) {
         this.newLine();
         this.indentAndSave(arg0_m16047caedbac292a);
         this.output.print("[F] ");
         this.output.print(arg1_m16047caedbac292a);
         this.output.print(" size=");
         this.output.println(arg2_m16047caedbac292a);
      }

      @Override
      public void close() {
         IOUtils.closeQuietly(this.output);
      }

      @Override
      public boolean alwaysAccepts() {
         return true;
      }

      private void newLine() {
         if (this.waitingForResult) {
            this.output.println();
            this.waitingForResult = false;
         }
      }

      Tracer(PrintWriter arg0_m5090926ad945e9f3) {
         this.output = arg0_m5090926ad945e9f3;
      }

      private void printIndent(int arg0_m055a189fcd5a493b) {
         for (int local2_1_m055a189fcd5a493b = 0; local2_1_m055a189fcd5a493b < arg0_m055a189fcd5a493b + 1; local2_1_m055a189fcd5a493b++) {
            this.output.write("    ");
         }
      }

      @Override
      public void onError(String arg0_m997e456bb2a63414) {
         this.newLine();
         this.indentAndSave(this.lastIndent + 1);
         this.output.print("[E] ");
         this.output.print(arg0_m997e456bb2a63414);
      }

      @Override
      public boolean acceptsFailure() {
         return true;
      }

      @Override
      public boolean acceptsSuccess() {
         return true;
      }

      private void indentAndSave(int arg0_mbe67508df6e489e3) {
         this.printIndent(arg0_mbe67508df6e489e3);
         this.lastIndent = arg0_mbe67508df6e489e3;
      }

      @Override
      public boolean shouldInformAdmins() {
         return false;
      }

      @Override
      public void onReturn(int arg0_m357f2816fd7536b0, String arg1_m357f2816fd7536b0, int arg2_m357f2816fd7536b0) {
         if (this.waitingForResult) {
            this.output.print(" -> ");
            this.output.println(arg2_m357f2816fd7536b0);
            this.waitingForResult = false;
         } else {
            this.indentAndSave(arg0_m357f2816fd7536b0);
            this.output.print("[R = ");
            this.output.print(arg2_m357f2816fd7536b0);
            this.output.print("] ");
            this.output.println(arg1_m357f2816fd7536b0);
         }
      }

      @Override
      public void onCommand(int arg0_m391899e4f9a04ad5, String arg1_m391899e4f9a04ad5) {
         this.newLine();
         this.indentAndSave(arg0_m391899e4f9a04ad5);
         this.output.print("[C] ");
         this.output.print(arg1_m391899e4f9a04ad5);
         this.waitingForResult = true;
      }
   }
}
