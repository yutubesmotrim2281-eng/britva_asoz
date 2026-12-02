package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.BlockStateInterface;
import baritone.utils.WalkHumanizer;
import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

public class MovementTraverse extends Movement {
   private boolean wasTheBridgeBlockAlwaysThere = true;

   @Override
   public MovementState updateState(MovementState arg0_m48836b1762438541) {
      super.updateState(arg0_m48836b1762438541);
      BlockState local2_1_m48836b1762438541 = BlockStateInterface.get(this.ctx, this.positionsToBreak[0]);
      BlockState local3_2_m48836b1762438541 = BlockStateInterface.get(this.ctx, this.positionsToBreak[1]);
      if (arg0_m48836b1762438541.getStatus() != MovementStatus.RUNNING) {
         if (!Baritone.settings().walkWhileBreaking.value) {
            return arg0_m48836b1762438541;
         }

         if (arg0_m48836b1762438541.getStatus() != MovementStatus.PREPPING) {
            return arg0_m48836b1762438541;
         }

         if (MovementHelper.avoidWalkingInto(local2_1_m48836b1762438541)) {
            return arg0_m48836b1762438541;
         }

         if (MovementHelper.avoidWalkingInto(local3_2_m48836b1762438541)) {
            return arg0_m48836b1762438541;
         }

         double local4_7_m48836b1762438541 = Math.max(
            Math.abs(this.ctx.player().position().x - (this.dest.getX() + 0.5)), Math.abs(this.ctx.player().position().z - (this.dest.getZ() + 0.5))
         );
         if (local4_7_m48836b1762438541 < 0.83) {
            return arg0_m48836b1762438541;
         }

         if (!arg0_m48836b1762438541.getTarget().getRotation().isPresent()) {
            return arg0_m48836b1762438541;
         }

         float local6_10_m48836b1762438541 = RotationUtils.calcRotationFromVec3d(
               this.ctx.playerHead(), VecUtils.calculateBlockCenter(this.ctx.world(), this.dest), this.ctx.playerRotations()
            )
            .getYaw();
         float local7_11_m48836b1762438541 = arg0_m48836b1762438541.getTarget().getRotation().get().getPitch();
         if (MovementHelper.isBlockNormalCube(local2_1_m48836b1762438541)
            || local2_1_m48836b1762438541.getBlock() instanceof AirBlock
               && (MovementHelper.isBlockNormalCube(local3_2_m48836b1762438541) || local3_2_m48836b1762438541.getBlock() instanceof AirBlock)) {
            local7_11_m48836b1762438541 = 26.0F;
         }

         return arg0_m48836b1762438541.setTarget(new MovementState.MovementTarget(new Rotation(local6_10_m48836b1762438541, local7_11_m48836b1762438541), true))
            .setInput(Input.MOVE_FORWARD, true)
            .setInput(Input.SPRINT, true);
      } else {
         Block local4_15_m48836b1762438541 = BlockStateInterface.get(this.ctx, this.src.below()).getBlock();
         boolean local5_19_m48836b1762438541 = local4_15_m48836b1762438541 == Blocks.LADDER || local4_15_m48836b1762438541 == Blocks.VINE;
         arg0_m48836b1762438541.setInput(Input.SNEAK, false);
         if (local2_1_m48836b1762438541.getBlock() instanceof DoorBlock || local3_2_m48836b1762438541.getBlock() instanceof DoorBlock) {
            boolean local6_25_m48836b1762438541 = local2_1_m48836b1762438541.getBlock() instanceof DoorBlock
                  && !MovementHelper.isDoorPassable(this.ctx, this.src, this.dest)
               || local3_2_m48836b1762438541.getBlock() instanceof DoorBlock && !MovementHelper.isDoorPassable(this.ctx, this.dest, this.src);
            boolean local7_28_m48836b1762438541 = !Blocks.IRON_DOOR.equals(local2_1_m48836b1762438541.getBlock())
               && !Blocks.IRON_DOOR.equals(local3_2_m48836b1762438541.getBlock());
            if (local6_25_m48836b1762438541 && local7_28_m48836b1762438541) {
               return arg0_m48836b1762438541.setTarget(
                     new MovementState.MovementTarget(
                        RotationUtils.calcRotationFromVec3d(
                           this.ctx.playerHead(), VecUtils.calculateBlockCenter(this.ctx.world(), this.positionsToBreak[0]), this.ctx.playerRotations()
                        ),
                        true
                     )
                  )
                  .setInput(Input.CLICK_RIGHT, true);
            }
         }

         if (local2_1_m48836b1762438541.getBlock() instanceof FenceGateBlock || local3_2_m48836b1762438541.getBlock() instanceof FenceGateBlock) {
            BlockPos local6_34_m48836b1762438541 = !MovementHelper.isGatePassable(this.ctx, this.positionsToBreak[0], this.src.above())
               ? this.positionsToBreak[0]
               : (!MovementHelper.isGatePassable(this.ctx, this.positionsToBreak[1], this.src) ? this.positionsToBreak[1] : null);
            if (local6_34_m48836b1762438541 != null) {
               Optional<Rotation> local7_35_m48836b1762438541 = RotationUtils.reachable(this.ctx, local6_34_m48836b1762438541);
               if (local7_35_m48836b1762438541.isPresent()) {
                  return arg0_m48836b1762438541.setTarget(new MovementState.MovementTarget(local7_35_m48836b1762438541.get(), true))
                     .setInput(Input.CLICK_RIGHT, true);
               }
            }
         }

         boolean local6_40_m48836b1762438541 = MovementHelper.canWalkOn(this.ctx, this.positionToPlace)
            || local5_19_m48836b1762438541
            || MovementHelper.canUseFrostWalker(this.ctx, this.positionToPlace);
         BlockPos local7_41_m48836b1762438541 = this.ctx.playerFeet();
         boolean local8_42_m48836b1762438541 = MovementHelper.swimOffLayer(this.ctx, local7_41_m48836b1762438541, this.dest);
         if (local7_41_m48836b1762438541.getY() != this.dest.getY() && !local5_19_m48836b1762438541 && !local8_42_m48836b1762438541) {
            this.logDebug("Wrong Y coordinate");
            if (local7_41_m48836b1762438541.getY() < this.dest.getY()) {
               if (Baritone.settings().humanSwim.value
                  && MovementHelper.isLiquid(this.ctx, local7_41_m48836b1762438541)
                  && this.ctx.world().getFluidState(this.dest).isEmpty()) {
                  MovementHelper.moveTowards(this.ctx, arg0_m48836b1762438541, this.dest);
                  return arg0_m48836b1762438541.setInput(Input.JUMP, true);
               } else {
                  return arg0_m48836b1762438541.setInput(Input.JUMP, true);
               }
            } else {
               return arg0_m48836b1762438541;
            }
         } else if (local6_40_m48836b1762438541) {
            if (!local7_41_m48836b1762438541.equals(this.dest)
               && (!local8_42_m48836b1762438541 || !MovementHelper.swimInColumn(this.ctx, local7_41_m48836b1762438541, this.dest))) {
               if (!Baritone.settings().overshootTraverse.value
                  || !local7_41_m48836b1762438541.equals(this.dest.offset(this.getDirection()))
                     && !local7_41_m48836b1762438541.equals(this.dest.offset(this.getDirection()).offset(this.getDirection()))) {
                  Block local9_50_m48836b1762438541 = BlockStateInterface.get(this.ctx, this.src).getBlock();
                  Block local10_51_m48836b1762438541 = BlockStateInterface.get(this.ctx, this.src.above()).getBlock();
                  double var10001 = this.src.y;
                  if (!(this.ctx.player().position().y > var10001 + 0.1)
                     || this.ctx.player().onGround()
                     || local9_50_m48836b1762438541 != Blocks.VINE
                        && local9_50_m48836b1762438541 != Blocks.LADDER
                        && local10_51_m48836b1762438541 != Blocks.VINE
                        && local10_51_m48836b1762438541 != Blocks.LADDER) {
                     BlockPos local11_54_m48836b1762438541 = this.dest.subtract(this.src).offset(this.dest);
                     BlockState local12_55_m48836b1762438541 = BlockStateInterface.get(this.ctx, local11_54_m48836b1762438541);
                     BlockState local13_56_m48836b1762438541 = BlockStateInterface.get(this.ctx, local11_54_m48836b1762438541.above());
                     if (this.wasTheBridgeBlockAlwaysThere
                        && (!MovementHelper.isLiquid(this.ctx, local7_41_m48836b1762438541) || Baritone.settings().sprintInWater.value)
                        && (!MovementHelper.avoidWalkingInto(local12_55_m48836b1762438541) || MovementHelper.isWater(local12_55_m48836b1762438541))
                        && !MovementHelper.avoidWalkingInto(local13_56_m48836b1762438541)) {
                        arg0_m48836b1762438541.setInput(Input.SPRINT, true);
                     }

                     BlockState local14_60_m48836b1762438541 = BlockStateInterface.get(this.ctx, this.dest.below());
                     BlockPos local15_61_m48836b1762438541 = this.positionsToBreak[0];
                     if (local7_41_m48836b1762438541.getY() != this.dest.getY()
                        && local5_19_m48836b1762438541
                        && (local14_60_m48836b1762438541.getBlock() == Blocks.VINE || local14_60_m48836b1762438541.getBlock() == Blocks.LADDER)) {
                        local15_61_m48836b1762438541 = local14_60_m48836b1762438541.getBlock() == Blocks.VINE
                           ? MovementPillar.getAgainst(new CalculationContext(this.baritone), this.dest.below())
                           : this.dest.relative(local14_60_m48836b1762438541.getValue(LadderBlock.FACING).getOpposite());
                        if (local15_61_m48836b1762438541 == null) {
                           this.logDirect("Unable to climb vines. Consider disabling allowVines.");
                           return arg0_m48836b1762438541.setStatus(MovementStatus.UNREACHABLE);
                        }
                     }

                     if (!local5_19_m48836b1762438541 && this.wasTheBridgeBlockAlwaysThere && !MovementHelper.isLiquid(this.ctx, local7_41_m48836b1762438541)) {
                        arg0_m48836b1762438541.gaze(HumanGaze.Mode.FREE);
                        WalkHumanizer local16_66_m48836b1762438541 = WalkHumanizer.of(this.ctx);
                        if (local16_66_m48836b1762438541 != null && local15_61_m48836b1762438541.equals(this.dest)) {
                           MovementHelper.moveTowardsPoint(
                              this.ctx,
                              arg0_m48836b1762438541,
                              local16_66_m48836b1762438541.cornerSafeStep(this.src, this.dest, MovementHelper.humanStepPoint(this.ctx, this.dest)),
                              true
                           );
                           return arg0_m48836b1762438541;
                        }
                     }

                     MovementHelper.moveTowards(this.ctx, arg0_m48836b1762438541, local15_61_m48836b1762438541);
                     return arg0_m48836b1762438541;
                  } else {
                     return arg0_m48836b1762438541;
                  }
               } else {
                  return arg0_m48836b1762438541.setStatus(MovementStatus.SUCCESS);
               }
            } else {
               return arg0_m48836b1762438541.setStatus(MovementStatus.SUCCESS);
            }
         } else {
            this.wasTheBridgeBlockAlwaysThere = false;
            Block local9_69_m48836b1762438541 = BlockStateInterface.get(this.ctx, local7_41_m48836b1762438541.below()).getBlock();
            if (local9_69_m48836b1762438541.equals(Blocks.SOUL_SAND) || local9_69_m48836b1762438541 instanceof SlabBlock) {
               double local10_71_m48836b1762438541 = Math.max(
                  Math.abs(this.dest.getX() + 0.5 - this.ctx.player().position().x), Math.abs(this.dest.getZ() + 0.5 - this.ctx.player().position().z)
               );
               if (local10_71_m48836b1762438541 < 0.85) {
                  MovementHelper.moveTowards(this.ctx, arg0_m48836b1762438541, this.dest);
                  return arg0_m48836b1762438541.setInput(Input.MOVE_FORWARD, false).setInput(Input.MOVE_BACK, true);
               }
            }

            double local10_73_m48836b1762438541 = Math.max(
               Math.abs(this.ctx.player().position().x - (this.dest.getX() + 0.5)), Math.abs(this.ctx.player().position().z - (this.dest.getZ() + 0.5))
            );
            MovementHelper.PlaceResult local12_76_m48836b1762438541 = MovementHelper.attemptToPlaceABlock(
               arg0_m48836b1762438541, this.baritone, this.dest.below(), false, !Baritone.settings().assumeSafeWalk.value
            );
            if ((local12_76_m48836b1762438541 == MovementHelper.PlaceResult.READY_TO_PLACE || local10_73_m48836b1762438541 < 0.6)
               && !Baritone.settings().assumeSafeWalk.value) {
               arg0_m48836b1762438541.setInput(Input.SNEAK, true);
            }

            switch (local12_76_m48836b1762438541) {
               case READY_TO_PLACE:
                  if (this.ctx.player().isCrouching() || Baritone.settings().assumeSafeWalk.value) {
                     arg0_m48836b1762438541.setInput(Input.CLICK_RIGHT, true);
                  }

                  return arg0_m48836b1762438541;
               case ATTEMPTING:
                  if (local10_73_m48836b1762438541 > 0.83) {
                     float local13_83_m48836b1762438541 = RotationUtils.calcRotationFromVec3d(
                           this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations()
                        )
                        .getYaw();
                     if (Math.abs(arg0_m48836b1762438541.getTarget().rotation.getYaw() - local13_83_m48836b1762438541) < 0.1) {
                        return arg0_m48836b1762438541.setInput(Input.MOVE_FORWARD, true);
                     }
                  } else if (this.ctx.playerRotations().isReallyCloseTo(arg0_m48836b1762438541.getTarget().rotation)) {
                     return arg0_m48836b1762438541.setInput(Input.CLICK_LEFT, true);
                  }

                  return arg0_m48836b1762438541;
               default:
                  if (local7_41_m48836b1762438541.equals(this.dest)) {
                     double local13_88_m48836b1762438541 = (this.dest.getX() + this.src.getX() + 1.0) * 0.5;
                     double local15_89_m48836b1762438541 = (this.dest.getY() + this.src.getY() - 1.0) * 0.5;
                     double local17_90_m48836b1762438541 = (this.dest.getZ() + this.src.getZ() + 1.0) * 0.5;
                     BlockPos local19_91_m48836b1762438541 = this.src.below();
                     Rotation local20_92_m48836b1762438541 = RotationUtils.calcRotationFromVec3d(
                        this.ctx.playerHead(),
                        new Vec3(local13_88_m48836b1762438541, local15_89_m48836b1762438541, local17_90_m48836b1762438541),
                        this.ctx.playerRotations()
                     );
                     float local21_93_m48836b1762438541 = local20_92_m48836b1762438541.getPitch();
                     double local22_94_m48836b1762438541 = Math.max(
                        Math.abs(this.ctx.player().position().x - local13_88_m48836b1762438541),
                        Math.abs(this.ctx.player().position().z - local17_90_m48836b1762438541)
                     );
                     if (local22_94_m48836b1762438541 < 0.29) {
                        float local24_95_m48836b1762438541 = RotationUtils.calcRotationFromVec3d(
                              VecUtils.getBlockPosCenter(this.dest), this.ctx.playerHead(), this.ctx.playerRotations()
                           )
                           .getYaw();
                        arg0_m48836b1762438541.setTarget(
                           new MovementState.MovementTarget(new Rotation(local24_95_m48836b1762438541, local21_93_m48836b1762438541), true)
                        );
                        arg0_m48836b1762438541.setInput(Input.MOVE_BACK, true);
                     } else {
                        arg0_m48836b1762438541.setTarget(new MovementState.MovementTarget(local20_92_m48836b1762438541, true));
                     }

                     if (this.ctx.isLookingAt(local19_91_m48836b1762438541)) {
                        return arg0_m48836b1762438541.setInput(Input.CLICK_RIGHT, true);
                     } else {
                        if (this.ctx.playerRotations().isReallyCloseTo(arg0_m48836b1762438541.getTarget().rotation)) {
                           arg0_m48836b1762438541.setInput(Input.CLICK_LEFT, true);
                        }

                        return arg0_m48836b1762438541;
                     }
                  } else {
                     MovementHelper.moveTowardsWithSlightRotation(this.ctx, arg0_m48836b1762438541, this.dest);
                     return arg0_m48836b1762438541;
                  }
            }
         }
      }
   }

   public MovementTraverse(IBaritone arg0_mad4d5bd465003544, BetterBlockPos arg1_mad4d5bd465003544, BetterBlockPos arg2_mad4d5bd465003544) {
      super(
         arg0_mad4d5bd465003544,
         arg1_mad4d5bd465003544,
         arg2_mad4d5bd465003544,
         new BetterBlockPos[]{arg2_mad4d5bd465003544.above(), arg2_mad4d5bd465003544},
         arg2_mad4d5bd465003544.below()
      );
   }

   public static double cost(
      CalculationContext arg0_m6d8ba826d4d52455,
      int arg1_m6d8ba826d4d52455,
      int arg2_m6d8ba826d4d52455,
      int arg3_m6d8ba826d4d52455,
      int arg4_m6d8ba826d4d52455,
      int arg5_m6d8ba826d4d52455
   ) {
      if (arg0_m6d8ba826d4d52455.allowFly) {
         return 1000000.0;
      }

      BlockState local6_2_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.get(arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 + 1, arg5_m6d8ba826d4d52455);
      BlockState local7_3_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.get(arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455, arg5_m6d8ba826d4d52455);
      BlockState local8_4_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.get(arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 - 1, arg5_m6d8ba826d4d52455);
      BlockState local9_5_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.get(arg1_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 - 1, arg3_m6d8ba826d4d52455);
      Block local10_6_m6d8ba826d4d52455 = local9_5_m6d8ba826d4d52455.getBlock();
      boolean local11_7_m6d8ba826d4d52455 = MovementHelper.mustBeSolidToWalkOn(
         arg0_m6d8ba826d4d52455, arg1_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 - 1, arg3_m6d8ba826d4d52455, local9_5_m6d8ba826d4d52455
      );
      boolean local12_10_m6d8ba826d4d52455 = local11_7_m6d8ba826d4d52455
         && !arg0_m6d8ba826d4d52455.assumeWalkOnWater
         && MovementHelper.canUseFrostWalker(arg0_m6d8ba826d4d52455, local8_4_m6d8ba826d4d52455);
      if (!local12_10_m6d8ba826d4d52455
         && !MovementHelper.canWalkOn(
            arg0_m6d8ba826d4d52455, arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 - 1, arg5_m6d8ba826d4d52455, local8_4_m6d8ba826d4d52455
         )) {
         if (local10_6_m6d8ba826d4d52455 != Blocks.LADDER && local10_6_m6d8ba826d4d52455 != Blocks.VINE) {
            if (!MovementHelper.isReplaceable(
               arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 - 1, arg5_m6d8ba826d4d52455, local8_4_m6d8ba826d4d52455, arg0_m6d8ba826d4d52455.bsi
            )) {
               return 1000000.0;
            }

            boolean local13_34_m6d8ba826d4d52455 = MovementHelper.isWater(local6_2_m6d8ba826d4d52455) || MovementHelper.isWater(local7_3_m6d8ba826d4d52455);
            if (MovementHelper.isWater(local8_4_m6d8ba826d4d52455) && local13_34_m6d8ba826d4d52455) {
               return 1000000.0;
            }

            double local14_36_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.costOfPlacingAt(
               arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 - 1, arg5_m6d8ba826d4d52455, local8_4_m6d8ba826d4d52455
            );
            if (local14_36_m6d8ba826d4d52455 >= 1000000.0) {
               return 1000000.0;
            }

            double local16_38_m6d8ba826d4d52455 = MovementHelper.getMiningDurationTicks(
               arg0_m6d8ba826d4d52455, arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455, arg5_m6d8ba826d4d52455, local7_3_m6d8ba826d4d52455, false
            );
            if (local16_38_m6d8ba826d4d52455 >= 1000000.0) {
               return 1000000.0;
            }

            double local18_40_m6d8ba826d4d52455 = MovementHelper.getMiningDurationTicks(
               arg0_m6d8ba826d4d52455, arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 + 1, arg5_m6d8ba826d4d52455, local6_2_m6d8ba826d4d52455, true
            );
            double local20_43_m6d8ba826d4d52455 = local13_34_m6d8ba826d4d52455 ? arg0_m6d8ba826d4d52455.waterWalkSpeed : 4.63284688441047;

            for (int local22_44_m6d8ba826d4d52455 = 0; local22_44_m6d8ba826d4d52455 < 5; local22_44_m6d8ba826d4d52455++) {
               int local23_45_m6d8ba826d4d52455 = arg4_m6d8ba826d4d52455
                  + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local22_44_m6d8ba826d4d52455].getStepX();
               int local24_46_m6d8ba826d4d52455 = arg2_m6d8ba826d4d52455
                  - 1
                  + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local22_44_m6d8ba826d4d52455].getStepY();
               int local25_47_m6d8ba826d4d52455 = arg5_m6d8ba826d4d52455
                  + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local22_44_m6d8ba826d4d52455].getStepZ();
               if ((local23_45_m6d8ba826d4d52455 != arg1_m6d8ba826d4d52455 || local25_47_m6d8ba826d4d52455 != arg3_m6d8ba826d4d52455)
                  && MovementHelper.canPlaceAgainst(
                     arg0_m6d8ba826d4d52455.bsi, local23_45_m6d8ba826d4d52455, local24_46_m6d8ba826d4d52455, local25_47_m6d8ba826d4d52455
                  )) {
                  return local20_43_m6d8ba826d4d52455 + local14_36_m6d8ba826d4d52455 + local16_38_m6d8ba826d4d52455 + local18_40_m6d8ba826d4d52455;
               }
            }

            if (local10_6_m6d8ba826d4d52455 == Blocks.SOUL_SAND
               || local10_6_m6d8ba826d4d52455 instanceof SlabBlock && local9_5_m6d8ba826d4d52455.getValue(SlabBlock.TYPE) != SlabType.DOUBLE) {
               return 1000000.0;
            }

            if (!local11_7_m6d8ba826d4d52455) {
               return 1000000.0;
            }

            Block local22_54_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.getBlock(arg1_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455, arg3_m6d8ba826d4d52455);
            if ((local22_54_m6d8ba826d4d52455 == Blocks.LILY_PAD || local22_54_m6d8ba826d4d52455 instanceof CarpetBlock)
               && !local9_5_m6d8ba826d4d52455.getFluidState().isEmpty()) {
               return 1000000.0;
            }

            local20_43_m6d8ba826d4d52455 *= 3.3207692307692307;
            return local20_43_m6d8ba826d4d52455 + local14_36_m6d8ba826d4d52455 + local16_38_m6d8ba826d4d52455 + local18_40_m6d8ba826d4d52455;
         } else {
            return 1000000.0;
         }
      } else {
         double local13_12_m6d8ba826d4d52455 = 4.63284688441047;
         boolean local15_13_m6d8ba826d4d52455 = false;
         boolean local16_14_m6d8ba826d4d52455 = false;
         if (!MovementHelper.isWater(local6_2_m6d8ba826d4d52455) && !MovementHelper.isWater(local7_3_m6d8ba826d4d52455)) {
            if (local8_4_m6d8ba826d4d52455.getBlock() == Blocks.SOUL_SAND) {
               local13_12_m6d8ba826d4d52455 += 2.316423442205235;
            } else if (!local12_10_m6d8ba826d4d52455 && local8_4_m6d8ba826d4d52455.getBlock() == Blocks.WATER) {
               local13_12_m6d8ba826d4d52455 += arg0_m6d8ba826d4d52455.walkOnWaterOnePenalty;
            }

            if (local10_6_m6d8ba826d4d52455 == Blocks.SOUL_SAND) {
               local13_12_m6d8ba826d4d52455 += 2.316423442205235;
            }
         } else {
            local13_12_m6d8ba826d4d52455 = arg0_m6d8ba826d4d52455.waterWalkSpeed;
            local15_13_m6d8ba826d4d52455 = true;
         }

         double local17_21_m6d8ba826d4d52455 = MovementHelper.getMiningDurationTicks(
            arg0_m6d8ba826d4d52455, arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455, arg5_m6d8ba826d4d52455, local7_3_m6d8ba826d4d52455, false
         );
         if (local17_21_m6d8ba826d4d52455 >= 1000000.0) {
            return 1000000.0;
         }

         double local19_23_m6d8ba826d4d52455 = MovementHelper.getMiningDurationTicks(
            arg0_m6d8ba826d4d52455, arg4_m6d8ba826d4d52455, arg2_m6d8ba826d4d52455 + 1, arg5_m6d8ba826d4d52455, local6_2_m6d8ba826d4d52455, true
         );
         if (local17_21_m6d8ba826d4d52455 == 0.0 && local19_23_m6d8ba826d4d52455 == 0.0) {
            if (!local15_13_m6d8ba826d4d52455 && !local16_14_m6d8ba826d4d52455 && arg0_m6d8ba826d4d52455.canSprint) {
               local13_12_m6d8ba826d4d52455 *= 0.7692444761225944;
            }

            return local13_12_m6d8ba826d4d52455;
         } else {
            if (local10_6_m6d8ba826d4d52455 == Blocks.LADDER || local10_6_m6d8ba826d4d52455 == Blocks.VINE) {
               local17_21_m6d8ba826d4d52455 *= 5.0;
               local19_23_m6d8ba826d4d52455 *= 5.0;
            }

            return local13_12_m6d8ba826d4d52455 + local17_21_m6d8ba826d4d52455 + local19_23_m6d8ba826d4d52455;
         }
      }
   }

   @Override
   public double calculateCost(CalculationContext arg0_m60f3a38b47b38306) {
      return cost(arg0_m60f3a38b47b38306, this.src.x, this.src.y, this.src.z, this.dest.x, this.dest.z);
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   @Override
   public boolean safeToCancel(MovementState arg0_mf3f978251cd057c5) {
      return arg0_mf3f978251cd057c5.getStatus() != MovementStatus.RUNNING || MovementHelper.canWalkOn(this.ctx, this.dest.below());
   }

   @Override
   protected boolean prepared(MovementState arg0_meaa25b4647688fa6) {
      if (this.ctx.playerFeet().equals(this.src) || this.ctx.playerFeet().equals(this.src.below())) {
         Block local2_2_meaa25b4647688fa6 = BlockStateInterface.getBlock(this.ctx, this.src.below());
         if (local2_2_meaa25b4647688fa6 == Blocks.LADDER || local2_2_meaa25b4647688fa6 == Blocks.VINE) {
            arg0_meaa25b4647688fa6.setInput(Input.SNEAK, true);
         }
      }

      return super.prepared(arg0_meaa25b4647688fa6);
   }

   @Override
   public void reset() {
      super.reset();
      this.wasTheBridgeBlockAlwaysThere = true;
   }
}
