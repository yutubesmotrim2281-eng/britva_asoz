package baritone.pathing.precompute;

import baritone.pathing.movement.MovementHelper;
import baritone.utils.BlockStateInterface;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PrecomputedData {
   private final byte[] data = new byte[Block.BLOCK_STATE_REGISTRY.size()];
   private static final byte COMPLETED_MASK = 1;
   private static final byte FULLY_PASSABLE_MAYBE_MASK = 2;
   private static final byte FULLY_PASSABLE_MASK = 4;
   private static final byte CAN_WALK_THROUGH_MAYBE_MASK = 8;
   private static final byte CAN_WALK_THROUGH_MASK = 16;
   private static final byte CAN_WALK_ON_MAYBE_MASK = 32;
   private static final byte CAN_WALK_ON_MASK = 64;

   public boolean canWalkThrough(
      BlockStateInterface arg0_m4ac44bb8a15c63d3,
      int arg1_m4ac44bb8a15c63d3,
      int arg2_m4ac44bb8a15c63d3,
      int arg3_m4ac44bb8a15c63d3,
      BlockState arg4_m4ac44bb8a15c63d3
   ) {
      int local6_1_m4ac44bb8a15c63d3 = Block.BLOCK_STATE_REGISTRY.getId(arg4_m4ac44bb8a15c63d3);
      int local7_2_m4ac44bb8a15c63d3 = this.data[local6_1_m4ac44bb8a15c63d3];
      if ((local7_2_m4ac44bb8a15c63d3 & 1) == 0) {
         local7_2_m4ac44bb8a15c63d3 = this.fillData(local6_1_m4ac44bb8a15c63d3, arg4_m4ac44bb8a15c63d3);
      }

      return (local7_2_m4ac44bb8a15c63d3 & 8) != 0
         ? MovementHelper.canWalkThroughPosition(
            arg0_m4ac44bb8a15c63d3, arg1_m4ac44bb8a15c63d3, arg2_m4ac44bb8a15c63d3, arg3_m4ac44bb8a15c63d3, arg4_m4ac44bb8a15c63d3
         )
         : (local7_2_m4ac44bb8a15c63d3 & 16) != 0;
   }

   private int fillData(int arg0_m2450e5ec822a57b8, BlockState arg1_m2450e5ec822a57b8) {
      byte local3_1_m2450e5ec822a57b8 = 0;
      Ternary local4_2_m2450e5ec822a57b8 = MovementHelper.canWalkOnBlockState(arg1_m2450e5ec822a57b8);
      switch (local4_2_m2450e5ec822a57b8) {
         case YES:
            local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 64);
            break;
         case MAYBE:
            local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 32);
      }

      Ternary local5_6_m2450e5ec822a57b8 = MovementHelper.canWalkThroughBlockState(arg1_m2450e5ec822a57b8);
      switch (local5_6_m2450e5ec822a57b8) {
         case YES:
            local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 16);
            break;
         case MAYBE:
            local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 8);
      }

      Ternary local6_10_m2450e5ec822a57b8 = MovementHelper.fullyPassableBlockState(arg1_m2450e5ec822a57b8);
      switch (local6_10_m2450e5ec822a57b8) {
         case YES:
            local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 4);
            break;
         case MAYBE:
            local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 2);
      }

      local3_1_m2450e5ec822a57b8 = (byte)(local3_1_m2450e5ec822a57b8 | 1);
      this.data[arg0_m2450e5ec822a57b8] = local3_1_m2450e5ec822a57b8;
      return local3_1_m2450e5ec822a57b8;
   }

   public boolean fullyPassable(
      BlockStateInterface arg0_mf11f6105c4dc9366,
      int arg1_mf11f6105c4dc9366,
      int arg2_mf11f6105c4dc9366,
      int arg3_mf11f6105c4dc9366,
      BlockState arg4_mf11f6105c4dc9366
   ) {
      int local6_1_mf11f6105c4dc9366 = Block.BLOCK_STATE_REGISTRY.getId(arg4_mf11f6105c4dc9366);
      int local7_2_mf11f6105c4dc9366 = this.data[local6_1_mf11f6105c4dc9366];
      if ((local7_2_mf11f6105c4dc9366 & 1) == 0) {
         local7_2_mf11f6105c4dc9366 = this.fillData(local6_1_mf11f6105c4dc9366, arg4_mf11f6105c4dc9366);
      }

      return (local7_2_mf11f6105c4dc9366 & 2) != 0
         ? MovementHelper.fullyPassablePosition(
            arg0_mf11f6105c4dc9366, arg1_mf11f6105c4dc9366, arg2_mf11f6105c4dc9366, arg3_mf11f6105c4dc9366, arg4_mf11f6105c4dc9366
         )
         : (local7_2_mf11f6105c4dc9366 & 4) != 0;
   }

   public boolean canWalkOn(
      BlockStateInterface arg0_m8b55736a98f336ce,
      int arg1_m8b55736a98f336ce,
      int arg2_m8b55736a98f336ce,
      int arg3_m8b55736a98f336ce,
      BlockState arg4_m8b55736a98f336ce
   ) {
      int local6_1_m8b55736a98f336ce = Block.BLOCK_STATE_REGISTRY.getId(arg4_m8b55736a98f336ce);
      int local7_2_m8b55736a98f336ce = this.data[local6_1_m8b55736a98f336ce];
      if ((local7_2_m8b55736a98f336ce & 1) == 0) {
         local7_2_m8b55736a98f336ce = this.fillData(local6_1_m8b55736a98f336ce, arg4_m8b55736a98f336ce);
      }

      return (local7_2_m8b55736a98f336ce & 32) != 0
         ? MovementHelper.canWalkOnPosition(
            arg0_m8b55736a98f336ce, arg1_m8b55736a98f336ce, arg2_m8b55736a98f336ce, arg3_m8b55736a98f336ce, arg4_m8b55736a98f336ce
         )
         : (local7_2_m8b55736a98f336ce & 64) != 0;
   }
}
