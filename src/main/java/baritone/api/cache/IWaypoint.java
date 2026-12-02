package baritone.api.cache;

import baritone.api.utils.BetterBlockPos;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public interface IWaypoint {
   String getName();

   IWaypoint.Tag getTag();

   BetterBlockPos getLocation();

   long getCreationTimestamp();

   enum Tag {
      HOME("home", "base"),
      DEATH("death"),
      BED("bed", "spawn"),
      USER("user");

      private static final List<IWaypoint.Tag> TAG_LIST = Collections.unmodifiableList(Arrays.asList(values()));
      public final String[] names;

      Tag(String... arg2_m8f937b5b10a2d82a) {
         this.names = arg2_m8f937b5b10a2d82a;
      }

      public String getName() {
         return this.names[0];
      }

      public static IWaypoint.Tag getByName(String arg0_mef5d5e61226e7a6f) {
         for (IWaypoint.Tag local4_2_mef5d5e61226e7a6f : values()) {
            for (String local8_4_mef5d5e61226e7a6f : local4_2_mef5d5e61226e7a6f.names) {
               if (local8_4_mef5d5e61226e7a6f.equalsIgnoreCase(arg0_mef5d5e61226e7a6f)) {
                  return local4_2_mef5d5e61226e7a6f;
               }
            }
         }

         return null;
      }

      public static String[] getAllNames() {
         Set<String> local0_0_m7f1bc883236a8a1e = new HashSet<>();

         for (IWaypoint.Tag local4_2_m7f1bc883236a8a1e : values()) {
            local0_0_m7f1bc883236a8a1e.addAll(Arrays.asList(local4_2_m7f1bc883236a8a1e.names));
         }

         return local0_0_m7f1bc883236a8a1e.toArray(new String[0]);
      }
   }
}
