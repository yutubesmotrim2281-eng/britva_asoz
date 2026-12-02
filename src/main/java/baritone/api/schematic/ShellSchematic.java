package baritone.api.schematic;

import net.minecraft.world.level.block.state.BlockState;

public class ShellSchematic extends MaskSchematic {
   @Override
   protected boolean partOfMask(int arg0_ma204f1ffc1028e7f, int arg1_ma204f1ffc1028e7f, int arg2_ma204f1ffc1028e7f, BlockState arg3_ma204f1ffc1028e7f) {
      return arg0_ma204f1ffc1028e7f == 0
         || arg1_ma204f1ffc1028e7f == 0
         || arg2_ma204f1ffc1028e7f == 0
         || arg0_ma204f1ffc1028e7f == this.widthX() - 1
         || arg1_ma204f1ffc1028e7f == this.heightY() - 1
         || arg2_ma204f1ffc1028e7f == this.lengthZ() - 1;
   }

   public ShellSchematic(ISchematic arg0_m2899bae1b5d99283) {
      super(arg0_m2899bae1b5d99283);
   }
}
