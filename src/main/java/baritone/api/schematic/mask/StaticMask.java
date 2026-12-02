package baritone.api.schematic.mask;

import baritone.api.schematic.mask.operator.BinaryOperatorMask;
import baritone.api.schematic.mask.operator.NotMask;
import baritone.api.utils.BooleanBinaryOperators;
import net.minecraft.world.level.block.state.BlockState;

public interface StaticMask extends Mask {
   default StaticMask intersection(StaticMask arg0_m1fc2b9c010be8f23) {
      return new BinaryOperatorMask.Static(this, arg0_m1fc2b9c010be8f23, BooleanBinaryOperators.AND);
   }

   boolean partOfMask(int var1, int var2, int var3);

   default StaticMask xor(StaticMask arg0_mabbf5166c7a4adab) {
      return new BinaryOperatorMask.Static(this, arg0_mabbf5166c7a4adab, BooleanBinaryOperators.XOR);
   }

   default StaticMask union(StaticMask arg0_m320f53f93dbca323) {
      return new BinaryOperatorMask.Static(this, arg0_m320f53f93dbca323, BooleanBinaryOperators.OR);
   }

   default StaticMask compute() {
      return new PreComputedMask(this);
   }

   @Override
   default boolean partOfMask(int arg0_m6705d1bcbd86aff8, int arg1_m6705d1bcbd86aff8, int arg2_m6705d1bcbd86aff8, BlockState arg3_m6705d1bcbd86aff8) {
      return this.partOfMask(arg0_m6705d1bcbd86aff8, arg1_m6705d1bcbd86aff8, arg2_m6705d1bcbd86aff8);
   }

   default StaticMask not() {
      return new NotMask.Static(this);
   }
}
