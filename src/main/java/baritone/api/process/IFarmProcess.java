package baritone.api.process;

import net.minecraft.core.BlockPos;

public interface IFarmProcess extends IBaritoneProcess {
   default void farm(int arg0_m6881e641c4cc8e3c) {
      this.farm(arg0_m6881e641c4cc8e3c, null);
   }

   default void farm() {
      this.farm(0, null);
   }

   void farm(int var1, BlockPos var2);
}
