package sg;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;

record MenuWorldSceneParameters(double x, double y, double z, float yaw, float pitch, long timeOfDay, sg.MenuWorldSceneParameters.PlayerSpot player) {
   ChunkPos center() {
      return new ChunkPos(Mth.floor(this.x) >> 4, Mth.floor(this.z) >> 4);
   }

   record PlayerSpot(double x, double z) {
   }
}
