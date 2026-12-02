package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalStrictDirection;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class TunnelCommand extends Command {
   @Override
   public void execute(String arg0_m88f6a58a9f125afe, IArgConsumer arg1_m88f6a58a9f125afe) throws CommandException {
      arg1_m88f6a58a9f125afe.requireMax(3);
      if (arg1_m88f6a58a9f125afe.hasExactly(3)) {
         boolean local3_1_m88f6a58a9f125afe = true;
         int local4_2_m88f6a58a9f125afe = Integer.parseInt(arg1_m88f6a58a9f125afe.getArgs().get(0).getValue());
         int local5_3_m88f6a58a9f125afe = Integer.parseInt(arg1_m88f6a58a9f125afe.getArgs().get(1).getValue());
         int local6_4_m88f6a58a9f125afe = Integer.parseInt(arg1_m88f6a58a9f125afe.getArgs().get(2).getValue());
         if (local5_3_m88f6a58a9f125afe < 1
            || local4_2_m88f6a58a9f125afe < 2
            || local6_4_m88f6a58a9f125afe < 1
            || local4_2_m88f6a58a9f125afe > this.ctx.world().getMaxY()) {
            this.logDirect("Width and depth must at least be 1 block; Height must at least be 2 blocks, and cannot be greater than the build limit.");
            local3_1_m88f6a58a9f125afe = false;
         }

         if (local3_1_m88f6a58a9f125afe) {
            local4_2_m88f6a58a9f125afe--;
            local5_3_m88f6a58a9f125afe--;
            Direction local9_7_m88f6a58a9f125afe = this.ctx.player().getDirection();
            int local10_10_m88f6a58a9f125afe = local5_3_m88f6a58a9f125afe % 2 == 0 ? 0 : 1;
            BlockPos local7_12_m88f6a58a9f125afe;
            BlockPos local8_13_m88f6a58a9f125afe;
            switch (local9_7_m88f6a58a9f125afe) {
               case EAST:
                  local7_12_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x, this.ctx.playerFeet().y, this.ctx.playerFeet().z - local5_3_m88f6a58a9f125afe / 2
                  );
                  local8_13_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x + local6_4_m88f6a58a9f125afe,
                     this.ctx.playerFeet().y + local4_2_m88f6a58a9f125afe,
                     this.ctx.playerFeet().z + local5_3_m88f6a58a9f125afe / 2 + local10_10_m88f6a58a9f125afe
                  );
                  break;
               case WEST:
                  local7_12_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x, this.ctx.playerFeet().y, this.ctx.playerFeet().z + local5_3_m88f6a58a9f125afe / 2 + local10_10_m88f6a58a9f125afe
                  );
                  local8_13_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x - local6_4_m88f6a58a9f125afe,
                     this.ctx.playerFeet().y + local4_2_m88f6a58a9f125afe,
                     this.ctx.playerFeet().z - local5_3_m88f6a58a9f125afe / 2
                  );
                  break;
               case NORTH:
                  local7_12_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x - local5_3_m88f6a58a9f125afe / 2, this.ctx.playerFeet().y, this.ctx.playerFeet().z
                  );
                  local8_13_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x + local5_3_m88f6a58a9f125afe / 2 + local10_10_m88f6a58a9f125afe,
                     this.ctx.playerFeet().y + local4_2_m88f6a58a9f125afe,
                     this.ctx.playerFeet().z - local6_4_m88f6a58a9f125afe
                  );
                  break;
               case SOUTH:
                  local7_12_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x + local5_3_m88f6a58a9f125afe / 2 + local10_10_m88f6a58a9f125afe, this.ctx.playerFeet().y, this.ctx.playerFeet().z
                  );
                  local8_13_m88f6a58a9f125afe = new BlockPos(
                     this.ctx.playerFeet().x - local5_3_m88f6a58a9f125afe / 2,
                     this.ctx.playerFeet().y + local4_2_m88f6a58a9f125afe,
                     this.ctx.playerFeet().z + local6_4_m88f6a58a9f125afe
                  );
                  break;
               default:
                  throw new IllegalStateException("Unexpected value: " + local9_7_m88f6a58a9f125afe);
            }

            this.logDirect(
               String.format(
                  "Creating a tunnel %s block(s) high, %s block(s) wide, and %s block(s) deep",
                  local4_2_m88f6a58a9f125afe + 1,
                  local5_3_m88f6a58a9f125afe + 1,
                  local6_4_m88f6a58a9f125afe
               )
            );
            this.baritone.getBuilderProcess().clearArea(local7_12_m88f6a58a9f125afe, local8_13_m88f6a58a9f125afe);
         }
      } else {
         Goal local3_27_m88f6a58a9f125afe = new GoalStrictDirection(this.ctx.playerFeet(), this.ctx.player().getDirection());
         this.baritone.getCustomGoalProcess().setGoalAndPath(local3_27_m88f6a58a9f125afe);
         this.logDirect(String.format("Goal: %s", local3_27_m88f6a58a9f125afe.toString()));
      }
   }

   public TunnelCommand(IBaritone arg0_md0fbd7fc201d4c33) {
      super(arg0_md0fbd7fc201d4c33, "tunnel");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The tunnel command sets a goal that tells Baritone to mine completely straight in the direction that you're facing.",
         "",
         "Usage:",
         "> tunnel - No arguments, mines in a 1x2 radius.",
         "> tunnel <height> <width> <depth> - Tunnels in a user defined height, width and depth."
      );
   }

   @Override
   public String getShortDesc() {
      return "Set a goal to tunnel in your current direction";
   }

   @Override
   public Stream<String> tabComplete(String arg0_m3ccfee75193c3898, IArgConsumer arg1_m3ccfee75193c3898) {
      return Stream.empty();
   }
}
