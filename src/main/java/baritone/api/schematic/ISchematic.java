package baritone.api.schematic;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface ISchematic {
   int heightY();

   BlockState desiredState(int var1, int var2, int var3, BlockState var4, List<BlockState> var5);

   default void reset() {
   }

   default int size(Direction.Axis arg0_m54590d6b94a38d49) {
      switch (arg0_m54590d6b94a38d49) {
         case X:
            return this.widthX();
         case Y:
            return this.heightY();
         case Z:
            return this.lengthZ();
         default:
            throw new UnsupportedOperationException(arg0_m54590d6b94a38d49 + "");
      }
   }

   int widthX();

   int lengthZ();

   default boolean inSchematic(int arg0_m751434fe51a71e22, int arg1_m751434fe51a71e22, int arg2_m751434fe51a71e22, BlockState arg3_m751434fe51a71e22) {
      return arg0_m751434fe51a71e22 >= 0
         && arg0_m751434fe51a71e22 < this.widthX()
         && arg1_m751434fe51a71e22 >= 0
         && arg1_m751434fe51a71e22 < this.heightY()
         && arg2_m751434fe51a71e22 >= 0
         && arg2_m751434fe51a71e22 < this.lengthZ();
   }
}
