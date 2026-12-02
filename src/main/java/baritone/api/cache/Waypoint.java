package baritone.api.cache;

import baritone.api.utils.BetterBlockPos;
import java.util.Date;

public class Waypoint implements IWaypoint {
   private final String name;
   private final IWaypoint.Tag tag;
   private final long creationTimestamp;
   private final BetterBlockPos location;

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public BetterBlockPos getLocation() {
      return this.location;
   }

   @Override
   public long getCreationTimestamp() {
      return this.creationTimestamp;
   }

   @Override
   public String toString() {
      return String.format("%s %s %s", this.name, BetterBlockPos.from(this.location).toString(), new Date(this.creationTimestamp).toString());
   }

   public Waypoint(String arg0_m35da71d846abb3df, IWaypoint.Tag arg1_m35da71d846abb3df, BetterBlockPos arg2_m35da71d846abb3df, long arg3_m35da71d846abb3df) {
      this.name = arg0_m35da71d846abb3df;
      this.tag = arg1_m35da71d846abb3df;
      this.location = arg2_m35da71d846abb3df;
      this.creationTimestamp = arg3_m35da71d846abb3df;
   }

   @Override
   public IWaypoint.Tag getTag() {
      return this.tag;
   }

   public Waypoint(String arg0_m5a7bafc56c8901e2, IWaypoint.Tag arg1_m5a7bafc56c8901e2, BetterBlockPos arg2_m5a7bafc56c8901e2) {
      this(arg0_m5a7bafc56c8901e2, arg1_m5a7bafc56c8901e2, arg2_m5a7bafc56c8901e2, System.currentTimeMillis());
   }

   @Override
   public boolean equals(Object arg0_meb7502eea3edf28a) {
      if (arg0_meb7502eea3edf28a == null) {
         return false;
      } else {
         return !(arg0_meb7502eea3edf28a instanceof IWaypoint local2_3_meb7502eea3edf28a)
            ? false
            : this.name.equals(local2_3_meb7502eea3edf28a.getName())
               && this.tag == local2_3_meb7502eea3edf28a.getTag()
               && this.location.equals(local2_3_meb7502eea3edf28a.getLocation());
      }
   }

   @Override
   public int hashCode() {
      return this.name.hashCode() ^ this.tag.hashCode() ^ this.location.hashCode() ^ Long.hashCode(this.creationTimestamp);
   }
}
