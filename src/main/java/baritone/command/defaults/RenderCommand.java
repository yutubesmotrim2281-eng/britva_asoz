package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.utils.BetterBlockPos;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class RenderCommand extends Command {
   @Override
   public String getShortDesc() {
      return "Fix glitched chunks";
   }

   public RenderCommand(IBaritone arg0_m5f5e49b1675a4b4d) {
      super(arg0_m5f5e49b1675a4b4d, "render");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("The render command fixes glitched chunk rendering without having to reload all of them.", "", "Usage:", "> render");
   }

   @Override
   public void execute(String arg0_mc585efb9d84ecd86, IArgConsumer arg1_mc585efb9d84ecd86) throws CommandException {
      arg1_mc585efb9d84ecd86.requireMax(0);
      BetterBlockPos local3_1_mc585efb9d84ecd86 = this.ctx.playerFeet();
      int local4_2_mc585efb9d84ecd86 = (this.ctx.minecraft().options.renderDistance().get() + 1) * 16;
      this.ctx
         .minecraft()
         .levelRenderer
         .setBlocksDirty(
            local3_1_mc585efb9d84ecd86.x - local4_2_mc585efb9d84ecd86,
            this.ctx.world().getMinY(),
            local3_1_mc585efb9d84ecd86.z - local4_2_mc585efb9d84ecd86,
            local3_1_mc585efb9d84ecd86.x + local4_2_mc585efb9d84ecd86,
            this.ctx.world().getMaxY(),
            local3_1_mc585efb9d84ecd86.z + local4_2_mc585efb9d84ecd86
         );
      this.logDirect("Done");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m081d5314142cddd2, IArgConsumer arg1_m081d5314142cddd2) {
      return Stream.empty();
   }
}
