package baritone.command.defaults;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForBlockOptionalMeta;
import baritone.api.command.exception.CommandException;
import baritone.api.utils.BlockOptionalMeta;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class MineCommand extends Command {
   @Override
   public Stream<String> tabComplete(String arg0_m7a46f87ec1c3afa7, IArgConsumer arg1_m7a46f87ec1c3afa7) throws CommandException {
      arg1_m7a46f87ec1c3afa7.getAsOrDefault(Integer.class, 0);

      while (arg1_m7a46f87ec1c3afa7.has(2)) {
         arg1_m7a46f87ec1c3afa7.getDatatypeFor(ForBlockOptionalMeta.INSTANCE);
      }

      return arg1_m7a46f87ec1c3afa7.tabCompleteDatatype(ForBlockOptionalMeta.INSTANCE);
   }

   @Override
   public String getShortDesc() {
      return "Mine some blocks";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The mine command allows you to tell Baritone to search for and mine individual blocks.",
         "",
         "The specified blocks can be ores, or any other block.",
         "",
         "Also see the legitMine settings (see #set l legitMine).",
         "",
         "Usage:",
         "> mine diamond_ore - Mines all diamonds it can find."
      );
   }

   @Override
   public void execute(String arg0_mb6ffcb7e6f0c86f1, IArgConsumer arg1_mb6ffcb7e6f0c86f1) throws CommandException {
      int local3_1_mb6ffcb7e6f0c86f1 = arg1_mb6ffcb7e6f0c86f1.getAsOrDefault(Integer.class, 0);
      arg1_mb6ffcb7e6f0c86f1.requireMin(1);
      List<BlockOptionalMeta> local4_2_mb6ffcb7e6f0c86f1 = new ArrayList<>();

      while (arg1_mb6ffcb7e6f0c86f1.hasAny()) {
         local4_2_mb6ffcb7e6f0c86f1.add(arg1_mb6ffcb7e6f0c86f1.getDatatypeFor(ForBlockOptionalMeta.INSTANCE));
      }

      BaritoneAPI.getProvider().getWorldScanner().repack(this.ctx);
      this.logDirect(String.format("Mining %s", local4_2_mb6ffcb7e6f0c86f1.toString()));
      this.baritone.getMineProcess().mine(local3_1_mb6ffcb7e6f0c86f1, local4_2_mb6ffcb7e6f0c86f1.toArray(new BlockOptionalMeta[0]));
   }

   public MineCommand(IBaritone arg0_m769664861f10807a) {
      super(arg0_m769664861f10807a, "mine");
   }
}
