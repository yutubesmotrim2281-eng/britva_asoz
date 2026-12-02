package baritone.cache;

import baritone.api.cache.IWaypoint;
import baritone.api.cache.IWaypointCollection;
import baritone.api.cache.Waypoint;
import baritone.api.utils.BetterBlockPos;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class WaypointCollection implements IWaypointCollection {
   private static final long WAYPOINT_MAGIC_VALUE = 121977993584L;
   private final Path directory;
   private final Map<IWaypoint.Tag, Set<IWaypoint>> waypoints;

   @Override
   public IWaypoint getMostRecentByTag(IWaypoint.Tag arg0_m9c23a5b80ce8c37c) {
      return this.waypoints
         .get(arg0_m9c23a5b80ce8c37c)
         .stream()
         .min(Comparator.comparingLong(arg0_m3467d4df065a2e0d -> -arg0_m3467d4df065a2e0d.getCreationTimestamp()))
         .orElse(null);
   }

   private void load() {
      for (IWaypoint.Tag local4_2_mc40016c384903321 : IWaypoint.Tag.values()) {
         this.load(local4_2_mc40016c384903321);
      }
   }

   @Override
   public Set<IWaypoint> getByTag(IWaypoint.Tag arg0_m0b7e9264267cd513) {
      return Collections.unmodifiableSet(this.waypoints.get(arg0_m0b7e9264267cd513));
   }

   @Override
   public void addWaypoint(IWaypoint arg0_mba948c8c7037cac8) {
      if (this.waypoints.get(arg0_mba948c8c7037cac8.getTag()).add(arg0_mba948c8c7037cac8)) {
         this.save(arg0_mba948c8c7037cac8.getTag());
      }
   }

   private synchronized void save(IWaypoint.Tag arg0_mc47792ee3ef0da7a) {
      Path local2_1_mc47792ee3ef0da7a = this.directory.resolve(arg0_mc47792ee3ef0da7a.name().toLowerCase() + ".mp4");

      try (
         FileOutputStream local3_2_mc47792ee3ef0da7a = new FileOutputStream(local2_1_mc47792ee3ef0da7a.toFile());
         BufferedOutputStream local4_3_mc47792ee3ef0da7a = new BufferedOutputStream(local3_2_mc47792ee3ef0da7a);
         DataOutputStream local5_4_mc47792ee3ef0da7a = new DataOutputStream(local4_3_mc47792ee3ef0da7a);
      ) {
         local5_4_mc47792ee3ef0da7a.writeLong(121977993584L);
         local5_4_mc47792ee3ef0da7a.writeLong(this.waypoints.get(arg0_mc47792ee3ef0da7a).size());

         for (IWaypoint local7_6_mc47792ee3ef0da7a : this.waypoints.get(arg0_mc47792ee3ef0da7a)) {
            local5_4_mc47792ee3ef0da7a.writeUTF(local7_6_mc47792ee3ef0da7a.getName());
            local5_4_mc47792ee3ef0da7a.writeLong(local7_6_mc47792ee3ef0da7a.getCreationTimestamp());
            local5_4_mc47792ee3ef0da7a.writeInt(local7_6_mc47792ee3ef0da7a.getLocation().getX());
            local5_4_mc47792ee3ef0da7a.writeInt(local7_6_mc47792ee3ef0da7a.getLocation().getY());
            local5_4_mc47792ee3ef0da7a.writeInt(local7_6_mc47792ee3ef0da7a.getLocation().getZ());
         }
      } catch (IOException local3_28_mc47792ee3ef0da7a) {
         local3_28_mc47792ee3ef0da7a.printStackTrace();
      }
   }

   @Override
   public void removeWaypoint(IWaypoint arg0_md986fc649bfd2a78) {
      if (this.waypoints.get(arg0_md986fc649bfd2a78.getTag()).remove(arg0_md986fc649bfd2a78)) {
         this.save(arg0_md986fc649bfd2a78.getTag());
      }
   }

   WaypointCollection(Path arg0_ma281daf79dee6d0d) {
      this.directory = arg0_ma281daf79dee6d0d;
      if (!Files.exists(arg0_ma281daf79dee6d0d)) {
         try {
            Files.createDirectories(arg0_ma281daf79dee6d0d);
         } catch (IOException var3) {
         }
      }

      System.out.println("Would save waypoints to " + arg0_ma281daf79dee6d0d);
      this.waypoints = new HashMap<>();
      this.load();
   }

   private synchronized void load(IWaypoint.Tag arg0_m62ec83128b18d88b) {
      this.waypoints.put(arg0_m62ec83128b18d88b, new HashSet<>());
      Path local2_2_m62ec83128b18d88b = this.directory.resolve(arg0_m62ec83128b18d88b.name().toLowerCase() + ".mp4");
      if (Files.exists(local2_2_m62ec83128b18d88b)) {
         try (
            FileInputStream local3_4_m62ec83128b18d88b = new FileInputStream(local2_2_m62ec83128b18d88b.toFile());
            BufferedInputStream local4_5_m62ec83128b18d88b = new BufferedInputStream(local3_4_m62ec83128b18d88b);
            DataInputStream local5_6_m62ec83128b18d88b = new DataInputStream(local4_5_m62ec83128b18d88b);
         ) {
            long local6_7_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readLong();
            if (local6_7_m62ec83128b18d88b != 121977993584L) {
               throw new IOException("Bad magic value " + local6_7_m62ec83128b18d88b);
            }

            long local8_9_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readLong();

            while (local8_9_m62ec83128b18d88b-- > 0L) {
               String local10_10_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readUTF();
               long local11_11_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readLong();
               int local13_12_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readInt();
               int local14_13_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readInt();
               int local15_14_m62ec83128b18d88b = local5_6_m62ec83128b18d88b.readInt();
               this.waypoints
                  .get(arg0_m62ec83128b18d88b)
                  .add(
                     new Waypoint(
                        local10_10_m62ec83128b18d88b,
                        arg0_m62ec83128b18d88b,
                        new BetterBlockPos(local13_12_m62ec83128b18d88b, local14_13_m62ec83128b18d88b, local15_14_m62ec83128b18d88b),
                        local11_11_m62ec83128b18d88b
                     )
                  );
            }
         } catch (IOException var22) {
         }
      }
   }

   @Override
   public Set<IWaypoint> getAllWaypoints() {
      return this.waypoints.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
   }
}
