package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.BlockStateInterface;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import sg.ClientTraceLog;

public class MovementAscend extends Movement {
   public static final boolean ASCEND_FLIGHT_JUMP = !"false".equals(System.getProperty("exec.ascendFlightJump"));
   private static final int MAX_TICKS_WITHOUT_PLACEMENT = 40;
   private static final boolean STUCK_JUMP = !"false".equals(System.getProperty("exec.ascendStuckJump"));
   private static final int STUCK_JUMP_TICKS = 2;
   private int ticksWithoutPlacement = 0;
   private int pressedTicks = 0;

   public static double cost(
      CalculationContext arg0_mababbb6e6bdb028b,
      int arg1_mababbb6e6bdb028b,
      int arg2_mababbb6e6bdb028b,
      int arg3_mababbb6e6bdb028b,
      int arg4_mababbb6e6bdb028b,
      int arg5_mababbb6e6bdb028b
   ) {
      if (arg0_mababbb6e6bdb028b.allowFly) {
         return 1000000.0;
      }

      BlockState local6_2_mababbb6e6bdb028b = arg0_mababbb6e6bdb028b.get(arg4_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b, arg5_mababbb6e6bdb028b);
      double local7_3_mababbb6e6bdb028b = 0.0;
      if (!MovementHelper.canWalkOn(arg0_mababbb6e6bdb028b, arg4_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b, arg5_mababbb6e6bdb028b, local6_2_mababbb6e6bdb028b)
         )
       {
         local7_3_mababbb6e6bdb028b = arg0_mababbb6e6bdb028b.costOfPlacingAt(
            arg4_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b, arg5_mababbb6e6bdb028b, local6_2_mababbb6e6bdb028b
         );
         if (local7_3_mababbb6e6bdb028b >= 1000000.0) {
            return 1000000.0;
         }

         if (!MovementHelper.isReplaceable(
            arg4_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b, arg5_mababbb6e6bdb028b, local6_2_mababbb6e6bdb028b, arg0_mababbb6e6bdb028b.bsi
         )) {
            return 1000000.0;
         }

         boolean local9_6_mababbb6e6bdb028b = false;

         for (int local10_7_mababbb6e6bdb028b = 0; local10_7_mababbb6e6bdb028b < 5; local10_7_mababbb6e6bdb028b++) {
            int local11_8_mababbb6e6bdb028b = arg4_mababbb6e6bdb028b
               + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local10_7_mababbb6e6bdb028b].getStepX();
            int local12_9_mababbb6e6bdb028b = arg2_mababbb6e6bdb028b
               + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local10_7_mababbb6e6bdb028b].getStepY();
            int local13_10_mababbb6e6bdb028b = arg5_mababbb6e6bdb028b
               + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local10_7_mababbb6e6bdb028b].getStepZ();
            if ((local11_8_mababbb6e6bdb028b != arg1_mababbb6e6bdb028b || local13_10_mababbb6e6bdb028b != arg3_mababbb6e6bdb028b)
               && MovementHelper.canPlaceAgainst(
                  arg0_mababbb6e6bdb028b.bsi, local11_8_mababbb6e6bdb028b, local12_9_mababbb6e6bdb028b, local13_10_mababbb6e6bdb028b
               )) {
               local9_6_mababbb6e6bdb028b = true;
               break;
            }
         }

         if (!local9_6_mababbb6e6bdb028b) {
            return 1000000.0;
         }
      }

      BlockState local9_15_mababbb6e6bdb028b = arg0_mababbb6e6bdb028b.get(arg1_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b + 2, arg3_mababbb6e6bdb028b);
      if (!(arg0_mababbb6e6bdb028b.get(arg1_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b + 3, arg3_mababbb6e6bdb028b).getBlock() instanceof FallingBlock)
         || !MovementHelper.canWalkThrough(arg0_mababbb6e6bdb028b, arg1_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b + 1, arg3_mababbb6e6bdb028b)
            && local9_15_mababbb6e6bdb028b.getBlock() instanceof FallingBlock) {
         BlockState local10_18_mababbb6e6bdb028b = arg0_mababbb6e6bdb028b.get(arg1_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b - 1, arg3_mababbb6e6bdb028b);
         if (local10_18_mababbb6e6bdb028b.getBlock() != Blocks.LADDER && local10_18_mababbb6e6bdb028b.getBlock() != Blocks.VINE) {
            boolean local11_21_mababbb6e6bdb028b = MovementHelper.isBottomSlab(local10_18_mababbb6e6bdb028b);
            boolean local12_22_mababbb6e6bdb028b = MovementHelper.isBottomSlab(local6_2_mababbb6e6bdb028b);
            if (local11_21_mababbb6e6bdb028b && !local12_22_mababbb6e6bdb028b) {
               return 1000000.0;
            }

            double local13_26_mababbb6e6bdb028b;
            if (local12_22_mababbb6e6bdb028b) {
               if (local11_21_mababbb6e6bdb028b) {
                  local13_26_mababbb6e6bdb028b = Math.max(JUMP_ONE_BLOCK_COST, 4.63284688441047);
                  local13_26_mababbb6e6bdb028b += arg0_mababbb6e6bdb028b.jumpPenalty;
               } else {
                  local13_26_mababbb6e6bdb028b = 4.63284688441047;
               }
            } else {
               if (local6_2_mababbb6e6bdb028b.is(Blocks.SOUL_SAND)) {
                  local13_26_mababbb6e6bdb028b = 9.26569376882094;
               } else {
                  local13_26_mababbb6e6bdb028b = Math.max(JUMP_ONE_BLOCK_COST, 4.63284688441047);
               }

               local13_26_mababbb6e6bdb028b += arg0_mababbb6e6bdb028b.jumpPenalty;
            }

            double local15_32_mababbb6e6bdb028b = local13_26_mababbb6e6bdb028b + local7_3_mababbb6e6bdb028b;
            local15_32_mababbb6e6bdb028b += MovementHelper.getMiningDurationTicks(
               arg0_mababbb6e6bdb028b, arg1_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b + 2, arg3_mababbb6e6bdb028b, local9_15_mababbb6e6bdb028b, false
            );
            if (local15_32_mababbb6e6bdb028b >= 1000000.0) {
               return 1000000.0;
            }

            local15_32_mababbb6e6bdb028b += MovementHelper.getMiningDurationTicks(
               arg0_mababbb6e6bdb028b, arg4_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b + 1, arg5_mababbb6e6bdb028b, false
            );
            return local15_32_mababbb6e6bdb028b >= 1000000.0
               ? 1000000.0
               : local15_32_mababbb6e6bdb028b
                  + MovementHelper.getMiningDurationTicks(
                     arg0_mababbb6e6bdb028b, arg4_mababbb6e6bdb028b, arg2_mababbb6e6bdb028b + 2, arg5_mababbb6e6bdb028b, true
                  );
         } else {
            return 1000000.0;
         }
      } else {
         return 1000000.0;
      }
   }

   @Override
   public void reset() {
      super.reset();
      this.ticksWithoutPlacement = 0;
      this.pressedTicks = 0;
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      BetterBlockPos local1_1_m66a2ea4150f08da3 = new BetterBlockPos(this.src.subtract(this.getDirection()).above());
      return ImmutableSet.of(this.src, this.src.above(), this.dest, local1_1_m66a2ea4150f08da3, local1_1_m66a2ea4150f08da3.above());
   }

   public boolean headBonkClear() {
      BetterBlockPos local1_1_m39e1008451b8f3e2 = this.src.above(2);

      for (int local2_2_m39e1008451b8f3e2 = 0; local2_2_m39e1008451b8f3e2 < 4; local2_2_m39e1008451b8f3e2++) {
         BetterBlockPos local3_3_m39e1008451b8f3e2 = local1_1_m39e1008451b8f3e2.relative(Direction.from2DDataValue(local2_2_m39e1008451b8f3e2));
         if (!MovementHelper.canWalkThrough(this.ctx, local3_3_m39e1008451b8f3e2)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public double calculateCost(CalculationContext arg0_m6a33a7f4bcdbd5b4) {
      return cost(arg0_m6a33a7f4bcdbd5b4, this.src.x, this.src.y, this.src.z, this.dest.x, this.dest.z);
   }

   @Override
   public MovementState updateState(MovementState arg0_m4b347fc2fbc63e26) {
      BetterBlockPos local2_1_m4b347fc2fbc63e26 = this.ctx.playerFeet();
      boolean local3_4_m4b347fc2fbc63e26 = local2_1_m4b347fc2fbc63e26.y < this.src.y
         && MovementHelper.swimOffLayer(this.ctx, local2_1_m4b347fc2fbc63e26, this.src);
      if (local2_1_m4b347fc2fbc63e26.y < this.src.y && !local3_4_m4b347fc2fbc63e26) {
         return arg0_m4b347fc2fbc63e26.setStatus(MovementStatus.UNREACHABLE);
      }

      super.updateState(arg0_m4b347fc2fbc63e26);
      if (arg0_m4b347fc2fbc63e26.getStatus() != MovementStatus.RUNNING) {
         return arg0_m4b347fc2fbc63e26;
      }

      if (!this.ctx.playerFeet().equals(this.dest)
         && !this.ctx.playerFeet().equals(this.dest.offset(this.getDirection().below()))
         && !MovementHelper.swimInColumn(this.ctx, local2_1_m4b347fc2fbc63e26, this.dest)) {
         BlockState local4_9_m4b347fc2fbc63e26 = BlockStateInterface.get(this.ctx, this.positionToPlace);
         if (!MovementHelper.canWalkOn(this.ctx, this.positionToPlace, local4_9_m4b347fc2fbc63e26)) {
            this.ticksWithoutPlacement++;
            if (MovementHelper.attemptToPlaceABlock(arg0_m4b347fc2fbc63e26, this.baritone, this.dest.below(), false, true)
               == MovementHelper.PlaceResult.READY_TO_PLACE) {
               arg0_m4b347fc2fbc63e26.setInput(Input.SNEAK, true);
               if (this.ctx.player().isCrouching()) {
                  arg0_m4b347fc2fbc63e26.setInput(Input.CLICK_RIGHT, true);
               }
            }

            if (this.ticksWithoutPlacement > 10) {
               arg0_m4b347fc2fbc63e26.setInput(Input.MOVE_BACK, true);
            }

            return this.ticksWithoutPlacement > 40 ? arg0_m4b347fc2fbc63e26.setStatus(MovementStatus.UNREACHABLE) : arg0_m4b347fc2fbc63e26;
         } else {
            if (!MovementHelper.isLiquid(this.ctx, this.ctx.playerFeet())) {
               arg0_m4b347fc2fbc63e26.gaze(HumanGaze.Mode.FREE);
            }

            MovementHelper.moveTowards(this.ctx, arg0_m4b347fc2fbc63e26, this.dest);
            arg0_m4b347fc2fbc63e26.setInput(Input.SNEAK, false);
            if (this.ctx.player().onGround() && Baritone.settings().ascendHangStep.value) {
               int local5_15_m4b347fc2fbc63e26 = MoveGeom.hangSideKeys(
                  MovementHelper.voxels(this.ctx),
                  this.ctx.player().getX(),
                  this.ctx.player().getZ(),
                  this.ctx.playerRotations().getYaw(),
                  this.src.x,
                  this.src.y,
                  this.src.z,
                  this.dest.x - this.src.x,
                  this.dest.z - this.src.z
               );
               if (local5_15_m4b347fc2fbc63e26 != 0) {
                  arg0_m4b347fc2fbc63e26.setInput(Input.MOVE_FORWARD, (local5_15_m4b347fc2fbc63e26 & 1) != 0);
                  arg0_m4b347fc2fbc63e26.setInput(Input.MOVE_BACK, (local5_15_m4b347fc2fbc63e26 & 64) != 0);
                  arg0_m4b347fc2fbc63e26.setInput(Input.MOVE_LEFT, (local5_15_m4b347fc2fbc63e26 & 2) != 0);
                  arg0_m4b347fc2fbc63e26.setInput(Input.MOVE_RIGHT, (local5_15_m4b347fc2fbc63e26 & 4) != 0);
                  arg0_m4b347fc2fbc63e26.setInput(Input.SPRINT, false);
                  return arg0_m4b347fc2fbc63e26;
               }
            }

            if (STUCK_JUMP && !MovementHelper.isBottomSlab(local4_9_m4b347fc2fbc63e26) && this.pressedAtStep()) {
               if (++this.pressedTicks >= 2) {
                  arg0_m4b347fc2fbc63e26.setInput(Input.MOVE_FORWARD, true);
                  arg0_m4b347fc2fbc63e26.setInput(Input.SPRINT, false);
                  arg0_m4b347fc2fbc63e26.setInput(Input.JUMP, true);
                  ((Baritone)this.baritone).getInputOverrideHandler().jumpNow();
                  if (this.pressedTicks == 2) {
                     sg.ClientTraceLog.log(
                        "path",
                        "подъём "
                           + this.src.x
                           + ","
                           + this.src.y
                           + ","
                           + this.src.z
                           + " -> "
                           + this.dest.x
                           + ","
                           + this.dest.y
                           + ","
                           + this.dest.z
                           + ": упёрлись в ступеньку "
                           + this.pressedTicks
                           + " т — прыгаю"
                     );
                  }

                  return arg0_m4b347fc2fbc63e26;
               }
            } else {
               this.pressedTicks = 0;
            }

            BetterBlockPos local5_28_m4b347fc2fbc63e26 = new BetterBlockPos(
               this.dest.x + this.getDirection().getX(), this.dest.y, this.dest.z + this.getDirection().getZ()
            );
            boolean local6_31_m4b347fc2fbc63e26 = !MovementHelper.canWalkThrough(this.ctx, local5_28_m4b347fc2fbc63e26);
            boolean local7_34_m4b347fc2fbc63e26 = MovementHelper.canWalkOn(this.ctx, local5_28_m4b347fc2fbc63e26.below())
               && MovementHelper.canWalkThrough(this.ctx, local5_28_m4b347fc2fbc63e26)
               && MovementHelper.canWalkThrough(this.ctx, local5_28_m4b347fc2fbc63e26.above());
            if ((local7_34_m4b347fc2fbc63e26 || local6_31_m4b347fc2fbc63e26) && this.headBonkClear()) {
               arg0_m4b347fc2fbc63e26.setInput(Input.SPRINT, true);
            }

            if (MovementHelper.isBottomSlab(local4_9_m4b347fc2fbc63e26) && !MovementHelper.isBottomSlab(BlockStateInterface.get(this.ctx, this.src.below()))) {
               return arg0_m4b347fc2fbc63e26;
            } else if (Baritone.settings().assumeStep.value || this.ctx.playerFeet().equals(this.src.above())) {
               return arg0_m4b347fc2fbc63e26;
            } else if (ASCEND_FLIGHT_JUMP && Baritone.settings().stepJumpFlight.value && this.headBonkClear() && this.ctx.player().onGround()) {
               return arg0_m4b347fc2fbc63e26.setInput(Input.JUMP, true);
            } else {
               int local8_41_m4b347fc2fbc63e26 = Math.abs(this.src.getX() - this.dest.getX());
               int local9_42_m4b347fc2fbc63e26 = Math.abs(this.src.getZ() - this.dest.getZ());
               double local10_43_m4b347fc2fbc63e26 = local8_41_m4b347fc2fbc63e26 * Math.abs(this.dest.getX() + 0.5 - this.ctx.player().position().x)
                  + local9_42_m4b347fc2fbc63e26 * Math.abs(this.dest.getZ() + 0.5 - this.ctx.player().position().z);
               double local12_44_m4b347fc2fbc63e26 = local9_42_m4b347fc2fbc63e26 * Math.abs(this.dest.getX() + 0.5 - this.ctx.player().position().x)
                  + local8_41_m4b347fc2fbc63e26 * Math.abs(this.dest.getZ() + 0.5 - this.ctx.player().position().z);
               double local14_45_m4b347fc2fbc63e26 = local8_41_m4b347fc2fbc63e26 * this.ctx.player().getDeltaMovement().z
                  + local9_42_m4b347fc2fbc63e26 * this.ctx.player().getDeltaMovement().x;
               boolean local16_48_m4b347fc2fbc63e26 = this.ctx.player().horizontalCollision && local10_43_m4b347fc2fbc63e26 < 1.1;
               if (Math.abs(local14_45_m4b347fc2fbc63e26) > 0.2 && !local16_48_m4b347fc2fbc63e26) {
                  return arg0_m4b347fc2fbc63e26;
               } else if (this.headBonkClear()) {
                  return arg0_m4b347fc2fbc63e26.setInput(Input.JUMP, true);
               } else {
                  return (local10_43_m4b347fc2fbc63e26 > 1.2 || local12_44_m4b347fc2fbc63e26 > 0.35) && !local16_48_m4b347fc2fbc63e26
                     ? arg0_m4b347fc2fbc63e26
                     : arg0_m4b347fc2fbc63e26.setInput(Input.JUMP, true);
               }
            }
         }
      } else {
         return arg0_m4b347fc2fbc63e26.setStatus(MovementStatus.SUCCESS);
      }
   }

   @Override
   public boolean safeToCancel(MovementState arg0_m312d097e7dfd16b8) {
      return arg0_m312d097e7dfd16b8.getStatus() != MovementStatus.RUNNING || this.ticksWithoutPlacement == 0;
   }

   private boolean pressedAtStep() {
      LocalPlayer local1_1_m4c4a6464dac49914 = this.ctx.player();
      if (local1_1_m4c4a6464dac49914 == null
         || !local1_1_m4c4a6464dac49914.onGround()
         || !local1_1_m4c4a6464dac49914.horizontalCollision
         || local1_1_m4c4a6464dac49914.isInWater()
         || local1_1_m4c4a6464dac49914.isInLava()
         || !this.ctx.playerFeet().equals(this.src)) {
         return false;
      }

      if (local1_1_m4c4a6464dac49914.getDeltaMovement().horizontalDistanceSqr() > 0.0016) {
         return false;
      }

      int local2_5_m4c4a6464dac49914 = Math.abs(this.src.getX() - this.dest.getX());
      int local3_6_m4c4a6464dac49914 = Math.abs(this.src.getZ() - this.dest.getZ());
      double local4_7_m4c4a6464dac49914 = local2_5_m4c4a6464dac49914 * Math.abs(this.dest.getX() + 0.5 - local1_1_m4c4a6464dac49914.getX())
         + local3_6_m4c4a6464dac49914 * Math.abs(this.dest.getZ() + 0.5 - local1_1_m4c4a6464dac49914.getZ());
      double local6_8_m4c4a6464dac49914 = local3_6_m4c4a6464dac49914 * Math.abs(this.dest.getX() + 0.5 - local1_1_m4c4a6464dac49914.getX())
         + local2_5_m4c4a6464dac49914 * Math.abs(this.dest.getZ() + 0.5 - local1_1_m4c4a6464dac49914.getZ());
      return local4_7_m4c4a6464dac49914 < 0.95 && local6_8_m4c4a6464dac49914 < 0.45;
   }

   public MovementAscend(IBaritone arg0_m9a5454caed899c71, BetterBlockPos arg1_m9a5454caed899c71, BetterBlockPos arg2_m9a5454caed899c71) {
      super(
         arg0_m9a5454caed899c71,
         arg1_m9a5454caed899c71,
         arg2_m9a5454caed899c71,
         new BetterBlockPos[]{arg2_m9a5454caed899c71, arg1_m9a5454caed899c71.above(2), arg2_m9a5454caed899c71.above()},
         arg2_m9a5454caed899c71.below()
      );
   }
}
