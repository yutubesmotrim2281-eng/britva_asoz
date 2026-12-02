package baritone.api.command.manager;

import baritone.api.IBaritone;
import baritone.api.command.ICommand;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.registry.Registry;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.Tuple;

public interface ICommandManager {
   boolean execute(String var1);

   ICommand getCommand(String var1);

   IBaritone getBaritone();

   Stream<String> tabComplete(Tuple<String, List<ICommandArgument>> var1);

   Stream<String> tabComplete(String var1);

   Registry<ICommand> getRegistry();

   boolean execute(Tuple<String, List<ICommandArgument>> var1);
}
