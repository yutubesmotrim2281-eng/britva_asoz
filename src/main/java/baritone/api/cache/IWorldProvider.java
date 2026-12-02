package baritone.api.cache;

import java.util.function.Consumer;

public interface IWorldProvider {
   default void ifWorldLoaded(Consumer<IWorldData> arg0_m50d0c4c1833a6b1e) {
      IWorldData local2_1_m50d0c4c1833a6b1e = this.getCurrentWorld();
      if (local2_1_m50d0c4c1833a6b1e != null) {
         arg0_m50d0c4c1833a6b1e.accept(local2_1_m50d0c4c1833a6b1e);
      }
   }

   IWorldData getCurrentWorld();
}
