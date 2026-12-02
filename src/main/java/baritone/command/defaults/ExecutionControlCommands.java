package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ExecutionControlCommands {
   Command pauseCommand;
   Command resumeCommand;
   Command pausedCommand;
   Command cancelCommand;

   public ExecutionControlCommands(final IBaritone arg0_m8d22bb3409e6e7a5) {
      final boolean[] local2_1_m8d22bb3409e6e7a5 = new boolean[]{false};
      arg0_m8d22bb3409e6e7a5.getPathingControlManager().registerProcess(new IBaritoneProcess() {
         @Override
         public void onLostControl() {
         }

         @Override
         public double priority() {
            return 0.0;
         }

         @Override
         public String displayName0() {
            return "Pause/Resume Commands";
         }

         @Override
         public boolean isTemporary() {
            return true;
         }

         @Override
         public PathingCommand onTick(boolean arg0_mbe3b65c42f582e90, boolean arg1_mbe3b65c42f582e90) {
            arg0_m8d22bb3409e6e7a5.getInputOverrideHandler().clearAllKeys();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         }

         @Override
         public boolean isActive() {
            return local2_1_m8d22bb3409e6e7a5[0];
         }
      });
      this.pauseCommand = new Command(arg0_m8d22bb3409e6e7a5, new String[]{"pause", "p", "paws"}) {
         @Override
         public Stream<String> tabComplete(String arg0_m7043a27584530ff0, IArgConsumer arg1_m7043a27584530ff0) {
            return Stream.empty();
         }

         @Override
         public void execute(String arg0_me3af975648cc0771, IArgConsumer arg1_me3af975648cc0771) throws CommandException {
            arg1_me3af975648cc0771.requireMax(0);
            if (local2_1_m8d22bb3409e6e7a5[0]) {
               throw new CommandInvalidStateException("Already paused");
            }

            local2_1_m8d22bb3409e6e7a5[0] = true;
            this.logDirect("Paused");
         }

         @Override
         public String getShortDesc() {
            return "Pauses Baritone until you use resume";
         }

         @Override
         public List<String> getLongDesc() {
            return Arrays.asList(
               "The pause command tells Baritone to temporarily stop whatever it's doing.",
               "",
               "This can be used to pause pathing, building, following, whatever. A single use of the resume command will start it right back up again!",
               "",
               "Usage:",
               "> pause"
            );
         }
      };
      this.resumeCommand = new Command(arg0_m8d22bb3409e6e7a5, new String[]{"resume", "r", "unpause", "unpaws"}) {
         @Override
         public List<String> getLongDesc() {
            return Arrays.asList("The resume command tells Baritone to resume whatever it was doing when you last used pause.", "", "Usage:", "> resume");
         }

         @Override
         public void execute(String arg0_m05e13f8a0e3af11f, IArgConsumer arg1_m05e13f8a0e3af11f) throws CommandException {
            arg1_m05e13f8a0e3af11f.requireMax(0);
            this.baritone.getBuilderProcess().resume();
            if (!local2_1_m8d22bb3409e6e7a5[0]) {
               throw new CommandInvalidStateException("Not paused");
            }

            local2_1_m8d22bb3409e6e7a5[0] = false;
            this.logDirect("Resumed");
         }

         @Override
         public Stream<String> tabComplete(String arg0_m2f8acface90a94d5, IArgConsumer arg1_m2f8acface90a94d5) {
            return Stream.empty();
         }

         @Override
         public String getShortDesc() {
            return "Resumes Baritone after a pause";
         }
      };
      this.pausedCommand = new Command(arg0_m8d22bb3409e6e7a5, new String[]{"paused"}) {
         @Override
         public String getShortDesc() {
            return "Tells you if Baritone is paused";
         }

         @Override
         public Stream<String> tabComplete(String arg0_m35ab33e31476f184, IArgConsumer arg1_m35ab33e31476f184) {
            return Stream.empty();
         }

         @Override
         public List<String> getLongDesc() {
            return Arrays.asList("The paused command tells you if Baritone is currently paused by use of the pause command.", "", "Usage:", "> paused");
         }

         @Override
         public void execute(String arg0_md685ecad41f0372d, IArgConsumer arg1_md685ecad41f0372d) throws CommandException {
            arg1_md685ecad41f0372d.requireMax(0);
            this.logDirect(String.format("Baritone is %spaused", local2_1_m8d22bb3409e6e7a5[0] ? "" : "not "));
         }
      };
      this.cancelCommand = new Command(arg0_m8d22bb3409e6e7a5, new String[]{"cancel", "c", "stop"}) {
         @Override
         public Stream<String> tabComplete(String arg0_mbff1ab50b973f2ec, IArgConsumer arg1_mbff1ab50b973f2ec) {
            return Stream.empty();
         }

         @Override
         public List<String> getLongDesc() {
            return Arrays.asList("The cancel command tells Baritone to stop whatever it's currently doing.", "", "Usage:", "> cancel");
         }

         @Override
         public void execute(String arg0_m01655a8ef1209a57, IArgConsumer arg1_m01655a8ef1209a57) throws CommandException {
            arg1_m01655a8ef1209a57.requireMax(0);
            if (local2_1_m8d22bb3409e6e7a5[0]) {
               local2_1_m8d22bb3409e6e7a5[0] = false;
            }

            this.baritone.getPathingBehavior().cancelEverything();
            this.logDirect("ok canceled");
         }

         @Override
         public String getShortDesc() {
            return "Cancel what Baritone is currently doing";
         }
      };
   }
}
