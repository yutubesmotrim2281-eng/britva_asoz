package sg;

import net.minecraft.world.level.Level;

public abstract class LitematicaWorld extends Level {
   private LitematicaWorld() {
      super(null, null, null, null, false, false, 0L, 0);
      throw new LinkageError();
   }
}
