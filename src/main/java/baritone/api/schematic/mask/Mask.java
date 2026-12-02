package baritone.api.schematic.mask;

import baritone.api.schematic.mask.operator.BinaryOperatorMask;
import baritone.api.schematic.mask.operator.NotMask;
import baritone.api.utils.BooleanBinaryOperators;
import net.minecraft.world.level.block.state.BlockState;

public interface Mask {
   boolean partOfMask(int var1, int var2, int var3, BlockState var4);

   int lengthZ();

   int widthX();

   int heightY();

   default Mask not() {
      return new NotMask(this);
   }

   default Mask xor(Mask arg0_m72e04c0890aea45d) {
      return new BinaryOperatorMask(this, arg0_m72e04c0890aea45d, BooleanBinaryOperators.XOR);
   }

   default Mask intersection(Mask arg0_m0bec7012ee27ad2a) {
      return new BinaryOperatorMask(this, arg0_m0bec7012ee27ad2a, BooleanBinaryOperators.AND);
   }

   default Mask union(Mask arg0_m0519006bdd768dcd) {
      return new BinaryOperatorMask(this, arg0_m0519006bdd768dcd, BooleanBinaryOperators.OR);
   }
}
