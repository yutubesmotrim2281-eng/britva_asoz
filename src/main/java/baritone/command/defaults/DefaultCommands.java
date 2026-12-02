package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.ICommand;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DefaultCommands {
   public static List<ICommand> createAll(IBaritone arg0_m0763075ff362f71b) {
      Objects.requireNonNull(arg0_m0763075ff362f71b);
      List<ICommand> local1_1_m0763075ff362f71b = new ArrayList<>(
         Arrays.asList(
            new HelpCommand(arg0_m0763075ff362f71b),
            new SetCommand(arg0_m0763075ff362f71b),
            new CommandAlias(arg0_m0763075ff362f71b, Arrays.asList("modified", "mod", "baritone", "modifiedsettings"), "List modified settings", "set modified"),
            new CommandAlias(arg0_m0763075ff362f71b, "reset", "Reset all settings or just one", "set reset"),
            new GoalCommand(arg0_m0763075ff362f71b),
            new GotoCommand(arg0_m0763075ff362f71b),
            new PathCommand(arg0_m0763075ff362f71b),
            new ProcCommand(arg0_m0763075ff362f71b),
            new ETACommand(arg0_m0763075ff362f71b),
            new VersionCommand(arg0_m0763075ff362f71b),
            new RepackCommand(arg0_m0763075ff362f71b),
            new BuildCommand(arg0_m0763075ff362f71b),
            new LitematicaCommand(arg0_m0763075ff362f71b),
            new ComeCommand(arg0_m0763075ff362f71b),
            new AxisCommand(arg0_m0763075ff362f71b),
            new ForceCancelCommand(arg0_m0763075ff362f71b),
            new GcCommand(arg0_m0763075ff362f71b),
            new InvertCommand(arg0_m0763075ff362f71b),
            new TunnelCommand(arg0_m0763075ff362f71b),
            new RenderCommand(arg0_m0763075ff362f71b),
            new FarmCommand(arg0_m0763075ff362f71b),
            new FollowCommand(arg0_m0763075ff362f71b),
            new PickupCommand(arg0_m0763075ff362f71b),
            new ExploreFilterCommand(arg0_m0763075ff362f71b),
            new ReloadAllCommand(arg0_m0763075ff362f71b),
            new SaveAllCommand(arg0_m0763075ff362f71b),
            new ExploreCommand(arg0_m0763075ff362f71b),
            new BlacklistCommand(arg0_m0763075ff362f71b),
            new FindCommand(arg0_m0763075ff362f71b),
            new MineCommand(arg0_m0763075ff362f71b),
            new ClickCommand(arg0_m0763075ff362f71b),
            new SurfaceCommand(arg0_m0763075ff362f71b),
            new ThisWayCommand(arg0_m0763075ff362f71b),
            new WaypointsCommand(arg0_m0763075ff362f71b),
            new CommandAlias(arg0_m0763075ff362f71b, "sethome", "Sets your home waypoint", "waypoints save home"),
            new CommandAlias(arg0_m0763075ff362f71b, "home", "Path to your home waypoint", "waypoints goto home"),
            new SelCommand(arg0_m0763075ff362f71b),
            new ElytraCommand(arg0_m0763075ff362f71b)
         )
      );
      ExecutionControlCommands local2_2_m0763075ff362f71b = new ExecutionControlCommands(arg0_m0763075ff362f71b);
      local1_1_m0763075ff362f71b.add(local2_2_m0763075ff362f71b.pauseCommand);
      local1_1_m0763075ff362f71b.add(local2_2_m0763075ff362f71b.resumeCommand);
      local1_1_m0763075ff362f71b.add(local2_2_m0763075ff362f71b.pausedCommand);
      local1_1_m0763075ff362f71b.add(local2_2_m0763075ff362f71b.cancelCommand);
      return Collections.unmodifiableList(local1_1_m0763075ff362f71b);
   }

   private DefaultCommands() {
   }
}
