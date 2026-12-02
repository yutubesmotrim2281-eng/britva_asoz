package net.minecraft.world.level.redstone;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DefaultRedstoneWireEvaluator extends RedstoneWireEvaluator {
   public DefaultRedstoneWireEvaluator(RedStoneWireBlock arg0_maa711c2f2b508deb) {
      super(arg0_maa711c2f2b508deb);
   }

   @Override
   public void updatePowerStrength(
      Level arg0_m5bb9b6fd75a5fb5a,
      BlockPos arg1_m5bb9b6fd75a5fb5a,
      BlockState arg2_m5bb9b6fd75a5fb5a,
      @Nullable Orientation arg3_m5bb9b6fd75a5fb5a,
      boolean arg4_m5bb9b6fd75a5fb5a
   ) {
      int local6_1_m5bb9b6fd75a5fb5a = this.calculateTargetStrength(arg0_m5bb9b6fd75a5fb5a, arg1_m5bb9b6fd75a5fb5a);
      if (arg2_m5bb9b6fd75a5fb5a.getValue(RedStoneWireBlock.POWER) != local6_1_m5bb9b6fd75a5fb5a) {
         if (arg0_m5bb9b6fd75a5fb5a.getBlockState(arg1_m5bb9b6fd75a5fb5a) == arg2_m5bb9b6fd75a5fb5a) {
            arg0_m5bb9b6fd75a5fb5a.setBlock(arg1_m5bb9b6fd75a5fb5a, arg2_m5bb9b6fd75a5fb5a.setValue(RedStoneWireBlock.POWER, local6_1_m5bb9b6fd75a5fb5a), 2);
         }

         Set<BlockPos> local7_3_m5bb9b6fd75a5fb5a = Sets.newHashSet();
         local7_3_m5bb9b6fd75a5fb5a.add(arg1_m5bb9b6fd75a5fb5a);

         for (Direction local11_5_m5bb9b6fd75a5fb5a : Direction.values()) {
            local7_3_m5bb9b6fd75a5fb5a.add(arg1_m5bb9b6fd75a5fb5a.relative(local11_5_m5bb9b6fd75a5fb5a));
         }

         for (BlockPos local9_9_m5bb9b6fd75a5fb5a : local7_3_m5bb9b6fd75a5fb5a) {
            arg0_m5bb9b6fd75a5fb5a.updateNeighborsAt(local9_9_m5bb9b6fd75a5fb5a, this.wireBlock);
         }
      }
   }

   private int calculateTargetStrength(Level arg0_mbffc93ba0d92e250, BlockPos arg1_mbffc93ba0d92e250) {
      int local3_1_mbffc93ba0d92e250 = this.getBlockSignal(arg0_mbffc93ba0d92e250, arg1_mbffc93ba0d92e250);
      return local3_1_mbffc93ba0d92e250 == 15
         ? local3_1_mbffc93ba0d92e250
         : Math.max(local3_1_mbffc93ba0d92e250, this.getIncomingWireSignal(arg0_mbffc93ba0d92e250, arg1_mbffc93ba0d92e250));
   }
}
