package baritone.utils.schematic;

import baritone.api.schematic.ISchematic;
import baritone.api.schematic.MaskSchematic;
import baritone.api.selection.ISelection;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;

public class SelectionSchematic extends MaskSchematic {
   private final ISelection[] selections;

   @Override
   protected boolean partOfMask(int arg0_mbd14b79b8da4c0d1, int arg1_mbd14b79b8da4c0d1, int arg2_mbd14b79b8da4c0d1, BlockState arg3_mbd14b79b8da4c0d1) {
      for (ISelection local8_2_mbd14b79b8da4c0d1 : this.selections) {
         if (arg0_mbd14b79b8da4c0d1 >= local8_2_mbd14b79b8da4c0d1.min().x
            && arg1_mbd14b79b8da4c0d1 >= local8_2_mbd14b79b8da4c0d1.min().y
            && arg2_mbd14b79b8da4c0d1 >= local8_2_mbd14b79b8da4c0d1.min().z
            && arg0_mbd14b79b8da4c0d1 <= local8_2_mbd14b79b8da4c0d1.max().x
            && arg1_mbd14b79b8da4c0d1 <= local8_2_mbd14b79b8da4c0d1.max().y
            && arg2_mbd14b79b8da4c0d1 <= local8_2_mbd14b79b8da4c0d1.max().z) {
            return true;
         }
      }

      return false;
   }

   public SelectionSchematic(ISchematic arg0_m47fd2904fb9aaa67, Vec3i arg1_m47fd2904fb9aaa67, ISelection[] arg2_m47fd2904fb9aaa67) {
      super(arg0_m47fd2904fb9aaa67);
      this.selections = Stream.of(arg2_m47fd2904fb9aaa67)
         .map(
            arg1_m5c3841504c552669 -> arg1_m5c3841504c552669.shift(Direction.WEST, arg1_m47fd2904fb9aaa67.getX())
               .shift(Direction.DOWN, arg1_m47fd2904fb9aaa67.getY())
               .shift(Direction.NORTH, arg1_m47fd2904fb9aaa67.getZ())
         )
         .toArray(ISelection[]::new);
   }
}
