package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.cache.IWaypoint;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForWaypoints;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.utils.BetterBlockPos;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class FarmCommand extends Command {
   public FarmCommand(IBaritone arg0_m17562567a5599464) {
      super(arg0_m17562567a5599464, "farm");
   }

   @Override
   public void execute(String arg0_m78327a0b2aa5d5f5, IArgConsumer arg1_m78327a0b2aa5d5f5) throws CommandException {
      arg1_m78327a0b2aa5d5f5.requireMax(2);
      int local3_1_m78327a0b2aa5d5f5 = 0;
      BetterBlockPos local4_2_m78327a0b2aa5d5f5 = null;
      if (arg1_m78327a0b2aa5d5f5.has(1)) {
         local3_1_m78327a0b2aa5d5f5 = arg1_m78327a0b2aa5d5f5.getAs(Integer.class);
      }

      if (arg1_m78327a0b2aa5d5f5.has(1)) {
         IWaypoint[] local5_4_m78327a0b2aa5d5f5 = arg1_m78327a0b2aa5d5f5.getDatatypeFor(ForWaypoints.INSTANCE);
         IWaypoint local6_5_m78327a0b2aa5d5f5 = null;
         switch (local5_4_m78327a0b2aa5d5f5.length) {
            case 0:
               throw new CommandInvalidStateException("No waypoints found");
            case 1:
               local6_5_m78327a0b2aa5d5f5 = local5_4_m78327a0b2aa5d5f5[0];
               local4_2_m78327a0b2aa5d5f5 = local6_5_m78327a0b2aa5d5f5.getLocation();
               break;
            default:
               throw new CommandInvalidStateException("Multiple waypoints were found");
         }
      }

      this.baritone.getFarmProcess().farm(local3_1_m78327a0b2aa5d5f5, local4_2_m78327a0b2aa5d5f5);
      this.logDirect("Farming");
   }

   @Override
   public String getShortDesc() {
      return "Farm nearby crops";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The farm command starts farming nearby plants. It harvests mature crops and plants new ones.",
         "",
         "Usage:",
         "> farm - farms every crop it can find.",
         "> farm <range> - farm crops within range from the starting position.",
         "> farm <range> <waypoint> - farm crops within range from waypoint."
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_mcab7fd6d022ac017, IArgConsumer arg1_mcab7fd6d022ac017) {
      return Stream.empty();
   }
}
