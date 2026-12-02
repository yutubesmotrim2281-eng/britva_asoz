package baritone.api.schematic;

import net.minecraft.world.level.block.state.BlockState;

public class WallsSchematic extends MaskSchematic {
   public WallsSchematic(ISchematic arg0_m10147c9eac5c8da1) {
      super(arg0_m10147c9eac5c8da1);
   }

   @Override
   protected boolean partOfMask(int arg0_ma385f83bae6282f6, int arg1_ma385f83bae6282f6, int arg2_ma385f83bae6282f6, BlockState arg3_ma385f83bae6282f6) {
      return arg0_ma385f83bae6282f6 == 0
         || arg2_ma385f83bae6282f6 == 0
         || arg0_ma385f83bae6282f6 == this.widthX() - 1
         || arg2_ma385f83bae6282f6 == this.lengthZ() - 1;
   }
}
