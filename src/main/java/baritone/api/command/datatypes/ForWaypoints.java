package baritone.api.command.datatypes;

import baritone.api.IBaritone;
import baritone.api.cache.IWaypoint;
import baritone.api.cache.IWaypointCollection;
import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Comparator;
import java.util.stream.Stream;

public enum ForWaypoints implements IDatatypeFor<IWaypoint[]> {
   INSTANCE;

   public IWaypoint[] get(IDatatypeContext arg0_mf5e241685535034f) throws CommandException {
      String local2_1_mf5e241685535034f = arg0_mf5e241685535034f.getConsumer().getString();
      IWaypoint.Tag local3_2_mf5e241685535034f = IWaypoint.Tag.getByName(local2_1_mf5e241685535034f);
      return local3_2_mf5e241685535034f == null
         ? getWaypointsByName(arg0_mf5e241685535034f.getBaritone(), local2_1_mf5e241685535034f)
         : getWaypointsByTag(arg0_mf5e241685535034f.getBaritone(), local3_2_mf5e241685535034f);
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_mc5ca4903e560c3ea) throws CommandException {
      return new TabCompleteHelper()
         .append(getWaypointNames(arg0_mc5ca4903e560c3ea.getBaritone()))
         .sortAlphabetically()
         .prepend(IWaypoint.Tag.getAllNames())
         .filterPrefix(arg0_mc5ca4903e560c3ea.getConsumer().getString())
         .stream();
   }

   public static IWaypointCollection waypoints(IBaritone arg0_m8405bcd97e0fc616) {
      return arg0_m8405bcd97e0fc616.getWorldProvider().getCurrentWorld().getWaypoints();
   }

   public static IWaypoint[] getWaypoints(IBaritone arg0_mf6084dc3a437ca25) {
      return waypoints(arg0_mf6084dc3a437ca25)
         .getAllWaypoints()
         .stream()
         .sorted(Comparator.comparingLong(IWaypoint::getCreationTimestamp).reversed())
         .toArray(IWaypoint[]::new);
   }

   public static String[] getWaypointNames(IBaritone arg0_m6b5fc45b5d6e94a9) {
      return Stream.of(getWaypoints(arg0_m6b5fc45b5d6e94a9))
         .map(IWaypoint::getName)
         .filter(arg0_m779517e3d2a16028 -> !arg0_m779517e3d2a16028.isEmpty())
         .toArray(String[]::new);
   }

   public static IWaypoint[] getWaypointsByTag(IBaritone arg0_mc8c17b173d6a1395, IWaypoint.Tag arg1_mc8c17b173d6a1395) {
      return waypoints(arg0_mc8c17b173d6a1395)
         .getByTag(arg1_mc8c17b173d6a1395)
         .stream()
         .sorted(Comparator.comparingLong(IWaypoint::getCreationTimestamp).reversed())
         .toArray(IWaypoint[]::new);
   }

   public static IWaypoint[] getWaypointsByName(IBaritone arg0_ma345975f6a86adf8, String arg1_ma345975f6a86adf8) {
      return Stream.of(getWaypoints(arg0_ma345975f6a86adf8))
         .filter(arg1_mad632ebbe590c7b1 -> arg1_mad632ebbe590c7b1.getName().equalsIgnoreCase(arg1_ma345975f6a86adf8))
         .toArray(IWaypoint[]::new);
   }
}
