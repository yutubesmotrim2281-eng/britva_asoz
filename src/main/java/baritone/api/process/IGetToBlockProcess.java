package baritone.api.process;

import baritone.api.utils.BlockOptionalMeta;
import net.minecraft.world.level.block.Block;

public interface IGetToBlockProcess extends IBaritoneProcess {
   void getToBlock(BlockOptionalMeta var1);

   default void getToBlock(Block arg0_m12889a1038585b4d) {
      this.getToBlock(new BlockOptionalMeta(arg0_m12889a1038585b4d));
   }

   boolean blacklistClosest();
}
