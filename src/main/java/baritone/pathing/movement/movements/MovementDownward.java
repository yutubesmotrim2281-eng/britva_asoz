package baritone.pathing.movement.movements;

import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MovementDownward extends Movement {
   private int numTicks = 0;

   @Override
   public void reset() {
      super.reset();
      this.numTicks = 0;
   }

   @Override
   public MovementState updateState(MovementState arg0_me47d9171cfd0f3aa) {
      super.updateState(arg0_me47d9171cfd0f3aa);
      if (arg0_me47d9171cfd0f3aa.getStatus() != MovementStatus.RUNNING) {
         return arg0_me47d9171cfd0f3aa;
      }

      if (this.ctx.playerFeet().equals(this.dest)) {
         return arg0_me47d9171cfd0f3aa.setStatus(MovementStatus.SUCCESS);
      }

      if (!this.playerInValidPosition()) {
         return arg0_me47d9171cfd0f3aa.setStatus(MovementStatus.UNREACHABLE);
      }

      double local2_4_me47d9171cfd0f3aa = this.ctx.player().position().x - (this.dest.getX() + 0.5);
      double local4_5_me47d9171cfd0f3aa = this.ctx.player().position().z - (this.dest.getZ() + 0.5);
      double local6_6_me47d9171cfd0f3aa = Math.sqrt(
         local2_4_me47d9171cfd0f3aa * local2_4_me47d9171cfd0f3aa + local4_5_me47d9171cfd0f3aa * local4_5_me47d9171cfd0f3aa
      );
      if (this.numTicks++ < 10 && local6_6_me47d9171cfd0f3aa < 0.2) {
         return arg0_me47d9171cfd0f3aa;
      }

      MovementHelper.moveTowards(this.ctx, arg0_me47d9171cfd0f3aa, this.positionsToBreak[0]);
      return arg0_me47d9171cfd0f3aa;
   }

   @Override
   public double calculateCost(CalculationContext arg0_mb379926b0b5f11b0) {
      return cost(arg0_mb379926b0b5f11b0, this.src.x, this.src.y, this.src.z);
   }

   public MovementDownward(IBaritone arg0_m91823a2394da63ba, BetterBlockPos arg1_m91823a2394da63ba, BetterBlockPos arg2_m91823a2394da63ba) {
      super(arg0_m91823a2394da63ba, arg1_m91823a2394da63ba, arg2_m91823a2394da63ba, new BetterBlockPos[]{arg2_m91823a2394da63ba});
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   public static double cost(CalculationContext arg0_m2c8bb0a12dc04ff6, int arg1_m2c8bb0a12dc04ff6, int arg2_m2c8bb0a12dc04ff6, int arg3_m2c8bb0a12dc04ff6) {
      if (arg0_m2c8bb0a12dc04ff6.allowFly) {
         return 1000000.0;
      }

      if (!arg0_m2c8bb0a12dc04ff6.allowDownward) {
         return 1000000.0;
      }

      if (!MovementHelper.canWalkOn(arg0_m2c8bb0a12dc04ff6, arg1_m2c8bb0a12dc04ff6, arg2_m2c8bb0a12dc04ff6 - 2, arg3_m2c8bb0a12dc04ff6)) {
         return 1000000.0;
      }

      BlockState local4_4_m2c8bb0a12dc04ff6 = arg0_m2c8bb0a12dc04ff6.get(arg1_m2c8bb0a12dc04ff6, arg2_m2c8bb0a12dc04ff6 - 1, arg3_m2c8bb0a12dc04ff6);
      Block local5_5_m2c8bb0a12dc04ff6 = local4_4_m2c8bb0a12dc04ff6.getBlock();
      return local5_5_m2c8bb0a12dc04ff6 != Blocks.LADDER && local5_5_m2c8bb0a12dc04ff6 != Blocks.VINE
         ? FALL_N_BLOCKS_COST[1]
            + MovementHelper.getMiningDurationTicks(
               arg0_m2c8bb0a12dc04ff6, arg1_m2c8bb0a12dc04ff6, arg2_m2c8bb0a12dc04ff6 - 1, arg3_m2c8bb0a12dc04ff6, local4_4_m2c8bb0a12dc04ff6, false
            )
         : 6.666666666666667;
   }
}
