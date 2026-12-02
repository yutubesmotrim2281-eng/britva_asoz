package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.level.block.AirBlock;

public class SurfaceCommand extends Command {
   @Override
   public void execute(String arg0_m0ec439b5e99e769d, IArgConsumer arg1_m0ec439b5e99e769d) throws CommandException {
      BetterBlockPos local3_1_m0ec439b5e99e769d = this.ctx.playerFeet();
      int local4_2_m0ec439b5e99e769d = this.ctx.world().getSeaLevel();
      int local5_3_m0ec439b5e99e769d = this.ctx.world().getHeight();
      if (local3_1_m0ec439b5e99e769d.getY() > local4_2_m0ec439b5e99e769d
         && this.ctx.world().getBlockState(local3_1_m0ec439b5e99e769d.above()).getBlock() instanceof AirBlock) {
         this.logDirect("Already at surface");
      } else {
         int local6_5_m0ec439b5e99e769d = Math.max(local3_1_m0ec439b5e99e769d.getY(), local4_2_m0ec439b5e99e769d);

         for (int local7_6_m0ec439b5e99e769d = local6_5_m0ec439b5e99e769d;
            local7_6_m0ec439b5e99e769d < local5_3_m0ec439b5e99e769d;
            local7_6_m0ec439b5e99e769d++
         ) {
            BetterBlockPos local8_7_m0ec439b5e99e769d = new BetterBlockPos(
               local3_1_m0ec439b5e99e769d.getX(), local7_6_m0ec439b5e99e769d, local3_1_m0ec439b5e99e769d.getZ()
            );
            if (!(this.ctx.world().getBlockState(local8_7_m0ec439b5e99e769d).getBlock() instanceof AirBlock)
               && local8_7_m0ec439b5e99e769d.getY() > local3_1_m0ec439b5e99e769d.getY()) {
               Goal local9_8_m0ec439b5e99e769d = new GoalBlock(local8_7_m0ec439b5e99e769d.above());
               this.logDirect(String.format("Going to: %s", local9_8_m0ec439b5e99e769d.toString()));
               this.baritone.getCustomGoalProcess().setGoalAndPath(local9_8_m0ec439b5e99e769d);
               return;
            }
         }

         this.logDirect("No higher location found");
      }
   }

   @Override
   public String getShortDesc() {
      return "Used to get out of caves, mines, ...";
   }

   @Override
   public Stream<String> tabComplete(String arg0_mc1a2f3f7739f4f8d, IArgConsumer arg1_mc1a2f3f7739f4f8d) {
      return Stream.empty();
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The surface/top command tells Baritone to head towards the closest surface-like area.",
         "",
         "This can be the surface or the highest available air space, depending on circumstances.",
         "",
         "Usage:",
         "> surface - Used to get out of caves, mines, ...",
         "> top - Used to get out of caves, mines, ..."
      );
   }

   protected SurfaceCommand(IBaritone arg0_m5274e5483a040017) {
      super(arg0_m5274e5483a040017, "surface", "top");
   }
}
