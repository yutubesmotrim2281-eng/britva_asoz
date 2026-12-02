package baritone.api.cache;

import java.util.Set;

public interface IWaypointCollection {
   void removeWaypoint(IWaypoint var1);

   IWaypoint getMostRecentByTag(IWaypoint.Tag var1);

   Set<IWaypoint> getAllWaypoints();

   Set<IWaypoint> getByTag(IWaypoint.Tag var1);

   void addWaypoint(IWaypoint var1);
}
