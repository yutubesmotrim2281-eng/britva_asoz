package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.BlockStateInterface;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

public class MovementPillar extends Movement {
   private static final boolean PILLAR_KEYS = !"false".equals(System.getProperty("exec.pillarKeys"));

   @Override
   public double calculateCost(CalculationContext arg0_m5a2779002ef57647) {
      return cost(arg0_m5a2779002ef57647, this.src.x, this.src.y, this.src.z);
   }

   public static double cost(CalculationContext arg0_m07d042471f6ec810, int arg1_m07d042471f6ec810, int arg2_m07d042471f6ec810, int arg3_m07d042471f6ec810) {
      if (arg0_m07d042471f6ec810.allowFly) {
         return 1000000.0;
      }

      BlockState local4_2_m07d042471f6ec810 = arg0_m07d042471f6ec810.get(arg1_m07d042471f6ec810, arg2_m07d042471f6ec810, arg3_m07d042471f6ec810);
      Block local5_3_m07d042471f6ec810 = local4_2_m07d042471f6ec810.getBlock();
      boolean local6_7_m07d042471f6ec810 = local5_3_m07d042471f6ec810 == Blocks.LADDER || local5_3_m07d042471f6ec810 == Blocks.VINE;
      BlockState local7_8_m07d042471f6ec810 = arg0_m07d042471f6ec810.get(arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 - 1, arg3_m07d042471f6ec810);
      if (!local6_7_m07d042471f6ec810) {
         if (local7_8_m07d042471f6ec810.getBlock() == Blocks.LADDER || local7_8_m07d042471f6ec810.getBlock() == Blocks.VINE) {
            return 1000000.0;
         }

         if (local7_8_m07d042471f6ec810.getBlock() instanceof SlabBlock && local7_8_m07d042471f6ec810.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
            return 1000000.0;
         }
      }

      if (local5_3_m07d042471f6ec810 == Blocks.VINE
         && !hasAgainst(arg0_m07d042471f6ec810, arg1_m07d042471f6ec810, arg2_m07d042471f6ec810, arg3_m07d042471f6ec810)) {
         return 1000000.0;
      }

      BlockState local8_13_m07d042471f6ec810 = arg0_m07d042471f6ec810.get(arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 + 2, arg3_m07d042471f6ec810);
      Block local9_14_m07d042471f6ec810 = local8_13_m07d042471f6ec810.getBlock();
      if (local9_14_m07d042471f6ec810 instanceof FenceGateBlock) {
         return 1000000.0;
      }

      BlockState local10_16_m07d042471f6ec810 = null;
      if (MovementHelper.isWater(local8_13_m07d042471f6ec810) && MovementHelper.isWater(local4_2_m07d042471f6ec810)) {
         local10_16_m07d042471f6ec810 = arg0_m07d042471f6ec810.get(arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 + 1, arg3_m07d042471f6ec810);
         if (MovementHelper.isWater(local10_16_m07d042471f6ec810)) {
            return 8.51063829787234;
         }
      }

      double local11_18_m07d042471f6ec810 = 0.0;
      if (!local6_7_m07d042471f6ec810) {
         local11_18_m07d042471f6ec810 = arg0_m07d042471f6ec810.costOfPlacingAt(
            arg1_m07d042471f6ec810, arg2_m07d042471f6ec810, arg3_m07d042471f6ec810, local4_2_m07d042471f6ec810
         );
         if (local11_18_m07d042471f6ec810 >= 1000000.0) {
            return 1000000.0;
         }

         if (local7_8_m07d042471f6ec810.getBlock() instanceof AirBlock) {
            local11_18_m07d042471f6ec810 += 0.1;
         }
      }

      if (MovementHelper.isLiquid(local4_2_m07d042471f6ec810)
            && !MovementHelper.canPlaceAgainst(
               arg0_m07d042471f6ec810.bsi, arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 - 1, arg3_m07d042471f6ec810, local7_8_m07d042471f6ec810
            )
         || MovementHelper.isLiquid(local7_8_m07d042471f6ec810) && arg0_m07d042471f6ec810.assumeWalkOnWater) {
         return 1000000.0;
      }

      if ((local5_3_m07d042471f6ec810 == Blocks.LILY_PAD || local5_3_m07d042471f6ec810 instanceof CarpetBlock)
         && !local7_8_m07d042471f6ec810.getFluidState().isEmpty()) {
         return 1000000.0;
      }

      double local13_26_m07d042471f6ec810 = MovementHelper.getMiningDurationTicks(
         arg0_m07d042471f6ec810, arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 + 2, arg3_m07d042471f6ec810, local8_13_m07d042471f6ec810, true
      );
      if (local13_26_m07d042471f6ec810 >= 1000000.0) {
         return 1000000.0;
      }

      if (local13_26_m07d042471f6ec810 != 0.0) {
         if (local9_14_m07d042471f6ec810 != Blocks.LADDER && local9_14_m07d042471f6ec810 != Blocks.VINE) {
            BlockState local15_30_m07d042471f6ec810 = arg0_m07d042471f6ec810.get(arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 + 3, arg3_m07d042471f6ec810);
            if (local15_30_m07d042471f6ec810.getBlock() instanceof FallingBlock) {
               if (local10_16_m07d042471f6ec810 == null) {
                  local10_16_m07d042471f6ec810 = arg0_m07d042471f6ec810.get(arg1_m07d042471f6ec810, arg2_m07d042471f6ec810 + 1, arg3_m07d042471f6ec810);
               }

               if (!(local9_14_m07d042471f6ec810 instanceof FallingBlock) || !(local10_16_m07d042471f6ec810.getBlock() instanceof FallingBlock)) {
                  return 1000000.0;
               }
            }
         } else {
            local13_26_m07d042471f6ec810 = 0.0;
         }
      }

      return local6_7_m07d042471f6ec810
         ? 8.51063829787234 + local13_26_m07d042471f6ec810 * 5.0
         : JUMP_ONE_BLOCK_COST + local11_18_m07d042471f6ec810 + arg0_m07d042471f6ec810.jumpPenalty + local13_26_m07d042471f6ec810;
   }

   @Override
   public MovementState updateState(MovementState arg0_m825d73ef46b6ccda) {
      super.updateState(arg0_m825d73ef46b6ccda);
      if (arg0_m825d73ef46b6ccda.getStatus() != MovementStatus.RUNNING) {
         return arg0_m825d73ef46b6ccda;
      }

      if (this.ctx.playerFeet().y < this.src.y && !MovementHelper.swimOffLayer(this.ctx, this.ctx.playerFeet(), this.src)) {
         return arg0_m825d73ef46b6ccda.setStatus(MovementStatus.UNREACHABLE);
      }

      BlockState local2_3_m825d73ef46b6ccda = BlockStateInterface.get(this.ctx, this.src);
      if (MovementHelper.isWater(local2_3_m825d73ef46b6ccda) && MovementHelper.isWater(this.ctx, this.dest)) {
         arg0_m825d73ef46b6ccda.setTarget(
            new MovementState.MovementTarget(
               RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations()), false
            )
         );
         Vec3 local3_4_m825d73ef46b6ccda = VecUtils.getBlockPosCenter(this.dest);
         if (Math.abs(this.ctx.player().position().x - local3_4_m825d73ef46b6ccda.x) > 0.2
            || Math.abs(this.ctx.player().position().z - local3_4_m825d73ef46b6ccda.z) > 0.2) {
            arg0_m825d73ef46b6ccda.setInput(Input.MOVE_FORWARD, true);
         }

         BetterBlockPos local4_7_m825d73ef46b6ccda = this.ctx.playerFeet();
         return !local4_7_m825d73ef46b6ccda.equals(this.dest)
               && (
                  !Baritone.settings().humanSwim.value
                     || local4_7_m825d73ef46b6ccda.x != this.dest.x
                     || local4_7_m825d73ef46b6ccda.z != this.dest.z
                     || (int)Math.floor(this.ctx.player().position().y) < this.dest.y
               )
            ? arg0_m825d73ef46b6ccda
            : arg0_m825d73ef46b6ccda.setStatus(MovementStatus.SUCCESS);
      } else {
         boolean local3_14_m825d73ef46b6ccda = local2_3_m825d73ef46b6ccda.getBlock() == Blocks.LADDER || local2_3_m825d73ef46b6ccda.getBlock() == Blocks.VINE;
         boolean local4_17_m825d73ef46b6ccda = local2_3_m825d73ef46b6ccda.getBlock() == Blocks.VINE;
         Rotation local5_18_m825d73ef46b6ccda = RotationUtils.calcRotationFromVec3d(
            this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.positionToPlace), this.ctx.playerRotations()
         );
         if (!local3_14_m825d73ef46b6ccda) {
            arg0_m825d73ef46b6ccda.setTarget(
               new MovementState.MovementTarget(this.ctx.playerRotations().withPitch(local5_18_m825d73ef46b6ccda.getPitch()), true)
            );
         }

         boolean local6_23_m825d73ef46b6ccda = MovementHelper.canWalkOn(this.ctx, this.src) || local3_14_m825d73ef46b6ccda;
         if (local3_14_m825d73ef46b6ccda) {
            BlockPos local7_26_m825d73ef46b6ccda = local4_17_m825d73ef46b6ccda
               ? getAgainst(new CalculationContext(this.baritone), this.src)
               : this.src.relative(local2_3_m825d73ef46b6ccda.getValue(LadderBlock.FACING).getOpposite());
            if (local7_26_m825d73ef46b6ccda == null) {
               this.logDirect("Unable to climb vines. Consider disabling allowVines.");
               return arg0_m825d73ef46b6ccda.setStatus(MovementStatus.UNREACHABLE);
            }

            if (!this.ctx.playerFeet().equals(local7_26_m825d73ef46b6ccda.above()) && !this.ctx.playerFeet().equals(this.dest)) {
               if (MovementHelper.isBottomSlab(BlockStateInterface.get(this.ctx, this.src.below()))) {
                  arg0_m825d73ef46b6ccda.setInput(Input.JUMP, true);
               }

               MovementHelper.moveTowards(this.ctx, arg0_m825d73ef46b6ccda, local7_26_m825d73ef46b6ccda);
               return arg0_m825d73ef46b6ccda;
            } else {
               return arg0_m825d73ef46b6ccda.setStatus(MovementStatus.SUCCESS);
            }
         } else {
            if (!((Baritone)this.baritone).getInventoryBehavior().selectThrowawayForLocation(true, this.src.x, this.src.y, this.src.z)) {
               return arg0_m825d73ef46b6ccda.setStatus(MovementStatus.UNREACHABLE);
            }

            arg0_m825d73ef46b6ccda.setInput(Input.SNEAK, true);
            double local7_33_m825d73ef46b6ccda = this.ctx.player().position().x - (this.dest.getX() + 0.5);
            double local9_34_m825d73ef46b6ccda = this.ctx.player().position().z - (this.dest.getZ() + 0.5);
            double local11_35_m825d73ef46b6ccda = Math.sqrt(
               local7_33_m825d73ef46b6ccda * local7_33_m825d73ef46b6ccda + local9_34_m825d73ef46b6ccda * local9_34_m825d73ef46b6ccda
            );
            double local13_36_m825d73ef46b6ccda = Math.sqrt(
               this.ctx.player().getDeltaMovement().x * this.ctx.player().getDeltaMovement().x
                  + this.ctx.player().getDeltaMovement().z * this.ctx.player().getDeltaMovement().z
            );
            if (local11_35_m825d73ef46b6ccda > 0.17) {
               if (PILLAR_KEYS) {
                  MovementHelper.moveTowardsWithoutRotation(this.ctx, arg0_m825d73ef46b6ccda, local5_18_m825d73ef46b6ccda.getYaw());
               } else {
                  arg0_m825d73ef46b6ccda.setInput(Input.MOVE_FORWARD, true);
                  arg0_m825d73ef46b6ccda.setTarget(new MovementState.MovementTarget(local5_18_m825d73ef46b6ccda, true));
               }
            } else if (local13_36_m825d73ef46b6ccda < 0.05) {
               arg0_m825d73ef46b6ccda.setInput(Input.JUMP, this.ctx.player().position().y < this.dest.getY());
            }

            if (!local6_23_m825d73ef46b6ccda) {
               BlockState local15_42_m825d73ef46b6ccda = BlockStateInterface.get(this.ctx, this.src);
               Block local16_43_m825d73ef46b6ccda = local15_42_m825d73ef46b6ccda.getBlock();
               if (!(local16_43_m825d73ef46b6ccda instanceof AirBlock) && !local15_42_m825d73ef46b6ccda.canBeReplaced()) {
                  RotationUtils.reachable(this.ctx, this.src, this.ctx.playerController().getBlockReachDistance())
                     .map(arg0_m6d7c662fa4afd6de -> new MovementState.MovementTarget(arg0_m6d7c662fa4afd6de, true))
                     .ifPresent(arg0_m825d73ef46b6ccda::setTarget);
                  arg0_m825d73ef46b6ccda.setInput(Input.JUMP, false);
                  if (this.ctx.isLookingAt(this.src)) {
                     arg0_m825d73ef46b6ccda.setInput(Input.CLICK_LEFT, true);
                  }

                  local6_23_m825d73ef46b6ccda = false;
               } else if (this.ctx.player().isCrouching()
                  && (this.ctx.isLookingAt(this.src.below()) || this.ctx.isLookingAt(this.src))
                  && this.ctx.player().position().y > this.dest.getY() + 0.1) {
                  arg0_m825d73ef46b6ccda.setInput(Input.CLICK_RIGHT, true);
               }
            }

            return this.ctx.playerFeet().equals(this.dest) && local6_23_m825d73ef46b6ccda
               ? arg0_m825d73ef46b6ccda.setStatus(MovementStatus.SUCCESS)
               : arg0_m825d73ef46b6ccda;
         }
      }
   }

   public static boolean hasAgainst(
      CalculationContext arg0_m6eafd1aebfbb139c, int arg1_m6eafd1aebfbb139c, int arg2_m6eafd1aebfbb139c, int arg3_m6eafd1aebfbb139c
   ) {
      return MovementHelper.isBlockNormalCube(arg0_m6eafd1aebfbb139c.get(arg1_m6eafd1aebfbb139c + 1, arg2_m6eafd1aebfbb139c, arg3_m6eafd1aebfbb139c))
         || MovementHelper.isBlockNormalCube(arg0_m6eafd1aebfbb139c.get(arg1_m6eafd1aebfbb139c - 1, arg2_m6eafd1aebfbb139c, arg3_m6eafd1aebfbb139c))
         || MovementHelper.isBlockNormalCube(arg0_m6eafd1aebfbb139c.get(arg1_m6eafd1aebfbb139c, arg2_m6eafd1aebfbb139c, arg3_m6eafd1aebfbb139c + 1))
         || MovementHelper.isBlockNormalCube(arg0_m6eafd1aebfbb139c.get(arg1_m6eafd1aebfbb139c, arg2_m6eafd1aebfbb139c, arg3_m6eafd1aebfbb139c - 1));
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   public static BlockPos getAgainst(CalculationContext arg0_m4c9a83a418bf73f5, BetterBlockPos arg1_m4c9a83a418bf73f5) {
      if (MovementHelper.isBlockNormalCube(arg0_m4c9a83a418bf73f5.get(arg1_m4c9a83a418bf73f5.north()))) {
         return arg1_m4c9a83a418bf73f5.north();
      } else if (MovementHelper.isBlockNormalCube(arg0_m4c9a83a418bf73f5.get(arg1_m4c9a83a418bf73f5.south()))) {
         return arg1_m4c9a83a418bf73f5.south();
      } else if (MovementHelper.isBlockNormalCube(arg0_m4c9a83a418bf73f5.get(arg1_m4c9a83a418bf73f5.east()))) {
         return arg1_m4c9a83a418bf73f5.east();
      } else {
         return MovementHelper.isBlockNormalCube(arg0_m4c9a83a418bf73f5.get(arg1_m4c9a83a418bf73f5.west())) ? arg1_m4c9a83a418bf73f5.west() : null;
      }
   }

   @Override
   protected boolean prepared(MovementState arg0_me2eb953cb2e925c3) {
      if (this.ctx.playerFeet().equals(this.src) || this.ctx.playerFeet().equals(this.src.below())) {
         Block local2_2_me2eb953cb2e925c3 = BlockStateInterface.getBlock(this.ctx, this.src.below());
         if (local2_2_me2eb953cb2e925c3 == Blocks.LADDER || local2_2_me2eb953cb2e925c3 == Blocks.VINE) {
            arg0_me2eb953cb2e925c3.setInput(Input.SNEAK, true);
         }
      }

      return MovementHelper.isWater(this.ctx, this.dest.above()) ? true : super.prepared(arg0_me2eb953cb2e925c3);
   }

   public MovementPillar(IBaritone arg0_mf6803bf03354bd98, BetterBlockPos arg1_mf6803bf03354bd98, BetterBlockPos arg2_mf6803bf03354bd98) {
      super(
         arg0_mf6803bf03354bd98, arg1_mf6803bf03354bd98, arg2_mf6803bf03354bd98, new BetterBlockPos[]{arg1_mf6803bf03354bd98.above(2)}, arg1_mf6803bf03354bd98
      );
   }
}
