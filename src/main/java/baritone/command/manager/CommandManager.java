package baritone.command.manager;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.command.ICommand;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandUnhandledException;
import baritone.api.command.exception.ICommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.command.manager.ICommandManager;
import baritone.api.command.registry.Registry;
import baritone.command.argument.ArgConsumer;
import baritone.command.argument.CommandArguments;
import baritone.command.defaults.DefaultCommands;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.util.Tuple;

public class CommandManager implements ICommandManager {
   private final Registry<ICommand> registry = new Registry<>();
   private final Baritone baritone;

   @Override
   public boolean execute(Tuple<String, List<ICommandArgument>> arg0_m1bfe885fe012835e) {
      CommandManager.ExecutionWrapper local2_1_m1bfe885fe012835e = this.from(arg0_m1bfe885fe012835e);
      if (local2_1_m1bfe885fe012835e != null) {
         local2_1_m1bfe885fe012835e.execute();
      }

      return local2_1_m1bfe885fe012835e != null;
   }

   @Override
   public Registry<ICommand> getRegistry() {
      return this.registry;
   }

   public CommandManager(Baritone arg0_m15b5d1274e644103) {
      this.baritone = arg0_m15b5d1274e644103;
      DefaultCommands.createAll(arg0_m15b5d1274e644103).forEach(this.registry::register);
   }

   @Override
   public ICommand getCommand(String arg0_m47215fedf4dfa3d4) {
      for (ICommand local3_2_m47215fedf4dfa3d4 : this.registry.entries) {
         if (local3_2_m47215fedf4dfa3d4.getNames().contains(arg0_m47215fedf4dfa3d4.toLowerCase(Locale.US))) {
            return local3_2_m47215fedf4dfa3d4;
         }
      }

      return null;
   }

   private CommandManager.ExecutionWrapper from(Tuple<String, List<ICommandArgument>> arg0_m0d941de85a4ed5a9) {
      String local2_1_m0d941de85a4ed5a9 = arg0_m0d941de85a4ed5a9.getA();
      ArgConsumer local3_2_m0d941de85a4ed5a9 = new ArgConsumer(this, arg0_m0d941de85a4ed5a9.getB());
      ICommand local4_3_m0d941de85a4ed5a9 = this.getCommand(local2_1_m0d941de85a4ed5a9);
      return local4_3_m0d941de85a4ed5a9 == null
         ? null
         : new CommandManager.ExecutionWrapper(local4_3_m0d941de85a4ed5a9, local2_1_m0d941de85a4ed5a9, local3_2_m0d941de85a4ed5a9);
   }

   @Override
   public Stream<String> tabComplete(Tuple<String, List<ICommandArgument>> arg0_m60a09e012b54a9bc) {
      CommandManager.ExecutionWrapper local2_1_m60a09e012b54a9bc = this.from(arg0_m60a09e012b54a9bc);
      return local2_1_m60a09e012b54a9bc == null ? Stream.empty() : local2_1_m60a09e012b54a9bc.tabComplete();
   }

   public static Tuple<String, List<ICommandArgument>> expand(String arg0_mc292d6700b980bbd) {
      return expand(arg0_mc292d6700b980bbd, false);
   }

   private static Tuple<String, List<ICommandArgument>> expand(String arg0_m20be3253ec4640ed, boolean arg1_m20be3253ec4640ed) {
      String local2_1_m20be3253ec4640ed = arg0_m20be3253ec4640ed.split("\\s", 2)[0];
      List<ICommandArgument> local3_2_m20be3253ec4640ed = CommandArguments.from(
         arg0_m20be3253ec4640ed.substring(local2_1_m20be3253ec4640ed.length()), arg1_m20be3253ec4640ed
      );
      return new Tuple<>(local2_1_m20be3253ec4640ed, local3_2_m20be3253ec4640ed);
   }

   @Override
   public boolean execute(String arg0_mc39398b91b89f2b7) {
      return this.execute(expand(arg0_mc39398b91b89f2b7));
   }

   @Override
   public IBaritone getBaritone() {
      return this.baritone;
   }

   @Override
   public Stream<String> tabComplete(String arg0_m9a20fcc5f85683b1) {
      Tuple<String, List<ICommandArgument>> local2_1_m9a20fcc5f85683b1 = expand(arg0_m9a20fcc5f85683b1, true);
      String local3_2_m9a20fcc5f85683b1 = local2_1_m9a20fcc5f85683b1.getA();
      List<ICommandArgument> local4_3_m9a20fcc5f85683b1 = local2_1_m9a20fcc5f85683b1.getB();
      return local4_3_m9a20fcc5f85683b1.isEmpty()
         ? new TabCompleteHelper().addCommands(this.baritone.getCommandManager()).filterPrefix(local3_2_m9a20fcc5f85683b1).stream()
         : this.tabComplete(local2_1_m9a20fcc5f85683b1);
   }

   private static final class ExecutionWrapper {
      private ICommand command;
      private String label;
      private ArgConsumer args;

      private void execute() {
         try {
            this.command.execute(this.label, this.args);
         } catch (Throwable local1_3_mae75ea3a0b003cde) {
            ICommandException local2_6_mae75ea3a0b003cde = local1_3_mae75ea3a0b003cde instanceof ICommandException
               ? (ICommandException)local1_3_mae75ea3a0b003cde
               : new CommandUnhandledException(local1_3_mae75ea3a0b003cde);
            local2_6_mae75ea3a0b003cde.handle(this.command, this.args.getArgs());
         }
      }

      private Stream<String> tabComplete() {
         try {
            return this.command.tabComplete(this.label, this.args);
         } catch (CommandException var2) {
         } catch (Throwable local1_4_meb1e6c71c8640495) {
            local1_4_meb1e6c71c8640495.printStackTrace();
         }

         return Stream.empty();
      }

      private ExecutionWrapper(ICommand arg0_mce06f22d6b0781b4, String arg1_mce06f22d6b0781b4, ArgConsumer arg2_mce06f22d6b0781b4) {
         this.command = arg0_mce06f22d6b0781b4;
         this.label = arg1_mce06f22d6b0781b4;
         this.args = arg2_mce06f22d6b0781b4;
      }
   }
}
