package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class CommandAlias extends Command {
   private final String shortDesc;
   public final String target;

   @Override
   public Stream<String> tabComplete(String arg0_m84a9712b696983f8, IArgConsumer arg1_m84a9712b696983f8) {
      return this.baritone.getCommandManager().tabComplete(String.format("%s %s", this.target, arg1_m84a9712b696983f8.rawRest()));
   }

   @Override
   public List<String> getLongDesc() {
      return Collections.singletonList(String.format("This command is an alias, for: %s ...", this.target));
   }

   @Override
   public void execute(String arg0_m6356f3b4f8640bda, IArgConsumer arg1_m6356f3b4f8640bda) {
      this.baritone.getCommandManager().execute(String.format("%s %s", this.target, arg1_m6356f3b4f8640bda.rawRest()));
   }

   public CommandAlias(IBaritone arg0_mef1607c232a2aa11, List<String> arg1_mef1607c232a2aa11, String arg2_mef1607c232a2aa11, String arg3_mef1607c232a2aa11) {
      super(arg0_mef1607c232a2aa11, arg1_mef1607c232a2aa11.toArray(new String[0]));
      this.shortDesc = arg2_mef1607c232a2aa11;
      this.target = arg3_mef1607c232a2aa11;
   }

   public CommandAlias(IBaritone arg0_mfbf1ea9c18f301f3, String arg1_mfbf1ea9c18f301f3, String arg2_mfbf1ea9c18f301f3, String arg3_mfbf1ea9c18f301f3) {
      super(arg0_mfbf1ea9c18f301f3, arg1_mfbf1ea9c18f301f3);
      this.shortDesc = arg2_mfbf1ea9c18f301f3;
      this.target = arg3_mfbf1ea9c18f301f3;
   }

   @Override
   public String getShortDesc() {
      return this.shortDesc;
   }
}
