package baritone.cache;

import baritone.Baritone;
import baritone.api.cache.ICachedWorld;
import baritone.api.cache.IWaypointCollection;
import baritone.api.cache.IWorldData;
import java.nio.file.Path;
import net.minecraft.world.level.dimension.DimensionType;

public class WorldData implements IWorldData {
   public final CachedWorld cache;
   private final WaypointCollection waypoints;
   public final Path directory;
   public final DimensionType dimension;

   @Override
   public IWaypointCollection getWaypoints() {
      return this.waypoints;
   }

   public void onClose() {
      Baritone.getExecutor().execute(() -> {
         System.out.println("Started saving the world in a new thread");
         this.cache.save();
      });
   }

   WorldData(Path arg0_m939dfdac3e6fca80, DimensionType arg1_m939dfdac3e6fca80) {
      this.directory = arg0_m939dfdac3e6fca80;
      this.cache = new CachedWorld(arg0_m939dfdac3e6fca80.resolve("cache"), arg1_m939dfdac3e6fca80);
      this.waypoints = new WaypointCollection(arg0_m939dfdac3e6fca80.resolve("waypoints"));
      this.dimension = arg1_m939dfdac3e6fca80;
   }

   @Override
   public ICachedWorld getCachedWorld() {
      return this.cache;
   }
}
