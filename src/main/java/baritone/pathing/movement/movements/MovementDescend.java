package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.BlockStateInterface;
import baritone.utils.WalkHumanizer;
import baritone.utils.pathing.MutableMoveResult;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MovementDescend extends Movement {
   private int numTicks = 0;
   public boolean forceSafeMode = false;
   private static final boolean SAFE_HOLD_CELLS = !"false".equals(System.getProperty("move.safeHoldCells"));

   public boolean skipToAscend() {
      BlockPos local1_1_m643736b37fd9b914 = this.dest.subtract(this.src.below()).offset(this.dest);
      return !MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(local1_1_m643736b37fd9b914))
         && MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(local1_1_m643736b37fd9b914).above())
         && MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(local1_1_m643736b37fd9b914).above(2));
   }

   private boolean edgeRisk() {
      int local1_1_m6ca36b7ff089930d = this.dest.getX() - this.src.getX();
      int local2_2_m6ca36b7ff089930d = this.dest.getZ() - this.src.getZ();
      BlockPos local3_3_m6ca36b7ff089930d = this.dest.offset(-local2_2_m6ca36b7ff089930d, 0, local1_1_m6ca36b7ff089930d);
      BlockPos local4_4_m6ca36b7ff089930d = this.dest.offset(local2_2_m6ca36b7ff089930d, 0, -local1_1_m6ca36b7ff089930d);
      return this.sideDrop(local3_3_m6ca36b7ff089930d) || this.sideDrop(local4_4_m6ca36b7ff089930d);
   }

   private boolean passedDest() {
      double local1_1_m5adbf7ddbdebc18d = 0.5;
      double local3_2_m5adbf7ddbdebc18d = 0.0;
      double local5_3_m5adbf7ddbdebc18d = this.dest.getX() - this.src.getX();
      double local7_4_m5adbf7ddbdebc18d = this.dest.getZ() - this.src.getZ();
      double local9_5_m5adbf7ddbdebc18d = this.ctx.player().position().x - (this.dest.getX() + local1_1_m5adbf7ddbdebc18d);
      double local11_6_m5adbf7ddbdebc18d = this.ctx.player().position().z - (this.dest.getZ() + local1_1_m5adbf7ddbdebc18d);
      return local9_5_m5adbf7ddbdebc18d * local5_3_m5adbf7ddbdebc18d + local11_6_m5adbf7ddbdebc18d * local7_4_m5adbf7ddbdebc18d > local3_2_m5adbf7ddbdebc18d;
   }

   public MovementDescend(IBaritone arg0_m64ef63f2acd36652, BetterBlockPos arg1_m64ef63f2acd36652, BetterBlockPos arg2_m64ef63f2acd36652) {
      super(
         arg0_m64ef63f2acd36652,
         arg1_m64ef63f2acd36652,
         arg2_m64ef63f2acd36652,
         new BetterBlockPos[]{arg2_m64ef63f2acd36652.above(2), arg2_m64ef63f2acd36652.above(), arg2_m64ef63f2acd36652},
         arg2_m64ef63f2acd36652.below()
      );
   }

   public void forceSafeMode() {
      this.forceSafeMode = true;
   }

   public boolean safeMode() {
      if (this.forceSafeMode) {
         return true;
      }

      if (this.edgeRisk()) {
         return true;
      }

      if (this.overshootDrop()) {
         return true;
      }

      BlockPos local1_4_me1a9c7a4a17eadb9 = this.dest.subtract(this.src.below()).offset(this.dest);
      if (this.skipToAscend()) {
         return true;
      }

      for (int local2_6_me1a9c7a4a17eadb9 = 0; local2_6_me1a9c7a4a17eadb9 <= 2; local2_6_me1a9c7a4a17eadb9++) {
         if (MovementHelper.avoidWalkingInto(BlockStateInterface.get(this.ctx, local1_4_me1a9c7a4a17eadb9.above(local2_6_me1a9c7a4a17eadb9)))) {
            return true;
         }
      }

      return false;
   }

   private boolean overshootDrop() {
      BlockPos local1_1_m0dc73609c62f010b = this.dest.offset(this.dest.getX() - this.src.getX(), 0, this.dest.getZ() - this.src.getZ());
      if (!MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(local1_1_m0dc73609c62f010b))) {
         return false;
      } else {
         BlockPos local2_3_m0dc73609c62f010b = local1_1_m0dc73609c62f010b.below();
         BlockPos local3_4_m0dc73609c62f010b = local1_1_m0dc73609c62f010b.below(2);
         if (MovementHelper.isLiquid(this.ctx, local2_3_m0dc73609c62f010b) || MovementHelper.isLiquid(this.ctx, local3_4_m0dc73609c62f010b)) {
            return true;
         } else {
            return MovementHelper.canWalkOn(this.ctx, local2_3_m0dc73609c62f010b) ? false : !MovementHelper.canWalkOn(this.ctx, local3_4_m0dc73609c62f010b);
         }
      }
   }

   private boolean sideDrop(BlockPos arg0_m03708e4c6bd8826d) {
      if (!MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(arg0_m03708e4c6bd8826d))) {
         return false;
      }

      if (MovementHelper.canWalkOn(this.ctx, arg0_m03708e4c6bd8826d.below())) {
         return false;
      }

      for (int local2_3_m03708e4c6bd8826d = 1; local2_3_m03708e4c6bd8826d <= 3; local2_3_m03708e4c6bd8826d++) {
         BlockPos local3_4_m03708e4c6bd8826d = arg0_m03708e4c6bd8826d.below(local2_3_m03708e4c6bd8826d);
         if (MovementHelper.isLiquid(this.ctx, local3_4_m03708e4c6bd8826d)) {
            return true;
         }

         if (local2_3_m03708e4c6bd8826d > 1 && MovementHelper.canWalkOn(this.ctx, local3_4_m03708e4c6bd8826d)) {
            return false;
         }
      }

      return true;
   }

   public static void cost(
      CalculationContext arg0_m82b4cd5fb91c5cc6,
      int arg1_m82b4cd5fb91c5cc6,
      int arg2_m82b4cd5fb91c5cc6,
      int arg3_m82b4cd5fb91c5cc6,
      int arg4_m82b4cd5fb91c5cc6,
      int arg5_m82b4cd5fb91c5cc6,
      MutableMoveResult arg6_m82b4cd5fb91c5cc6
   ) {
      if (!arg0_m82b4cd5fb91c5cc6.allowFly) {
         double local7_2_m82b4cd5fb91c5cc6 = 0.0;
         BlockState local9_3_m82b4cd5fb91c5cc6 = arg0_m82b4cd5fb91c5cc6.get(arg4_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6 - 1, arg5_m82b4cd5fb91c5cc6);
         local7_2_m82b4cd5fb91c5cc6 += MovementHelper.getMiningDurationTicks(
            arg0_m82b4cd5fb91c5cc6, arg4_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6 - 1, arg5_m82b4cd5fb91c5cc6, local9_3_m82b4cd5fb91c5cc6, false
         );
         if (!(local7_2_m82b4cd5fb91c5cc6 >= 1000000.0)) {
            local7_2_m82b4cd5fb91c5cc6 += MovementHelper.getMiningDurationTicks(
               arg0_m82b4cd5fb91c5cc6, arg4_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6, arg5_m82b4cd5fb91c5cc6, false
            );
            if (!(local7_2_m82b4cd5fb91c5cc6 >= 1000000.0)) {
               local7_2_m82b4cd5fb91c5cc6 += MovementHelper.getMiningDurationTicks(
                  arg0_m82b4cd5fb91c5cc6, arg4_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6 + 1, arg5_m82b4cd5fb91c5cc6, true
               );
               if (!(local7_2_m82b4cd5fb91c5cc6 >= 1000000.0)) {
                  Block local10_7_m82b4cd5fb91c5cc6 = arg0_m82b4cd5fb91c5cc6.get(arg1_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6 - 1, arg3_m82b4cd5fb91c5cc6)
                     .getBlock();
                  if (local10_7_m82b4cd5fb91c5cc6 != Blocks.LADDER && local10_7_m82b4cd5fb91c5cc6 != Blocks.VINE) {
                     BlockState local11_10_m82b4cd5fb91c5cc6 = arg0_m82b4cd5fb91c5cc6.get(
                        arg4_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6 - 2, arg5_m82b4cd5fb91c5cc6
                     );
                     if (!MovementHelper.canWalkOn(
                        arg0_m82b4cd5fb91c5cc6, arg4_m82b4cd5fb91c5cc6, arg2_m82b4cd5fb91c5cc6 - 2, arg5_m82b4cd5fb91c5cc6, local11_10_m82b4cd5fb91c5cc6
                     )) {
                        dynamicFallCost(
                           arg0_m82b4cd5fb91c5cc6,
                           arg1_m82b4cd5fb91c5cc6,
                           arg2_m82b4cd5fb91c5cc6,
                           arg3_m82b4cd5fb91c5cc6,
                           arg4_m82b4cd5fb91c5cc6,
                           arg5_m82b4cd5fb91c5cc6,
                           local7_2_m82b4cd5fb91c5cc6,
                           local11_10_m82b4cd5fb91c5cc6,
                           arg6_m82b4cd5fb91c5cc6
                        );
                     } else if (local9_3_m82b4cd5fb91c5cc6.getBlock() != Blocks.LADDER && local9_3_m82b4cd5fb91c5cc6.getBlock() != Blocks.VINE) {
                        if (!MovementHelper.canUseFrostWalker(arg0_m82b4cd5fb91c5cc6, local9_3_m82b4cd5fb91c5cc6)) {
                           double local12_15_m82b4cd5fb91c5cc6 = 3.7062775075283763;
                           if (local10_7_m82b4cd5fb91c5cc6 == Blocks.SOUL_SAND) {
                              local12_15_m82b4cd5fb91c5cc6 *= 2.0;
                           }

                           local7_2_m82b4cd5fb91c5cc6 += local12_15_m82b4cd5fb91c5cc6 + Math.max(FALL_N_BLOCKS_COST[1], 0.9265693768820937);
                           arg6_m82b4cd5fb91c5cc6.x = arg4_m82b4cd5fb91c5cc6;
                           arg6_m82b4cd5fb91c5cc6.y = arg2_m82b4cd5fb91c5cc6 - 1;
                           arg6_m82b4cd5fb91c5cc6.z = arg5_m82b4cd5fb91c5cc6;
                           arg6_m82b4cd5fb91c5cc6.cost = local7_2_m82b4cd5fb91c5cc6;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void reset() {
      super.reset();
      this.numTicks = 0;
      this.forceSafeMode = false;
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest.above(), this.dest);
   }

   @Override
   public MovementState updateState(MovementState arg0_mba7c1b512fa54751) {
      super.updateState(arg0_mba7c1b512fa54751);
      if (arg0_mba7c1b512fa54751.getStatus() != MovementStatus.RUNNING) {
         return arg0_mba7c1b512fa54751;
      }

      BlockPos local2_2_mba7c1b512fa54751 = this.ctx.playerFeet();
      BlockPos local3_3_mba7c1b512fa54751 = new BlockPos(this.dest.getX() * 2 - this.src.getX(), this.dest.getY(), this.dest.getZ() * 2 - this.src.getZ());
      if ((
            !local2_2_mba7c1b512fa54751.equals(this.dest) && !local2_2_mba7c1b512fa54751.equals(local3_3_mba7c1b512fa54751)
               || !MovementHelper.isLiquid(this.ctx, this.dest) && !(this.ctx.player().position().y - this.dest.getY() < 0.5)
         )
         && (!MovementHelper.isWater(this.ctx, this.src) || !MovementHelper.swimInColumn(this.ctx, local2_2_mba7c1b512fa54751, this.dest))) {
         if (Baritone.settings().descendWaterSink.value && this.ctx.player().isInWater() && this.ctx.player().position().y > this.dest.getY() + 0.1) {
            arg0_mba7c1b512fa54751.setInput(Input.SNEAK, false);
            MovementHelper.sinkInto(this.ctx, arg0_mba7c1b512fa54751, this.dest);
            return arg0_mba7c1b512fa54751;
         }

         if (this.safeMode()) {
            double local4_9_mba7c1b512fa54751 = (this.src.getX() + 0.5) * 0.17 + (this.dest.getX() + 0.5) * 0.83;
            double local6_10_mba7c1b512fa54751 = (this.src.getZ() + 0.5) * 0.17 + (this.dest.getZ() + 0.5) * 0.83;
            double local8_11_mba7c1b512fa54751 = local4_9_mba7c1b512fa54751 - this.ctx.player().position().x;
            double local10_12_mba7c1b512fa54751 = local6_10_mba7c1b512fa54751 - this.ctx.player().position().z;
            double local12_15_mba7c1b512fa54751 = this.ctx.player().onGround() ? 0.6 : 1.2;
            boolean local14_19_mba7c1b512fa54751 = !SAFE_HOLD_CELLS
               || !this.ctx.player().onGround()
               || local2_2_mba7c1b512fa54751.equals(this.src)
               || local2_2_mba7c1b512fa54751.equals(this.dest);
            boolean local15_22_mba7c1b512fa54751 = local14_19_mba7c1b512fa54751
               && local8_11_mba7c1b512fa54751 * local8_11_mba7c1b512fa54751 + local10_12_mba7c1b512fa54751 * local10_12_mba7c1b512fa54751
                  < local12_15_mba7c1b512fa54751 * local12_15_mba7c1b512fa54751;
            Rotation local16_25_mba7c1b512fa54751 = local15_22_mba7c1b512fa54751
               ? this.ctx.playerRotations()
               : RotationUtils.calcRotationFromVec3d(
                     this.ctx.playerHead(), new Vec3(local4_9_mba7c1b512fa54751, this.dest.getY(), local6_10_mba7c1b512fa54751), this.ctx.playerRotations()
                  )
                  .withPitch(this.ctx.playerRotations().getPitch());
            arg0_mba7c1b512fa54751.setTarget(new MovementState.MovementTarget(local16_25_mba7c1b512fa54751, false));
            WalkHumanizer local17_26_mba7c1b512fa54751 = WalkHumanizer.of(this.ctx);
            if (Baritone.settings().descendSafeSteer.value && local17_26_mba7c1b512fa54751 != null && !local15_22_mba7c1b512fa54751) {
               local17_26_mba7c1b512fa54751.steerInputs(
                  arg0_mba7c1b512fa54751,
                  Mth.wrapDegrees(local16_25_mba7c1b512fa54751.getYaw() - this.ctx.playerRotations().getYaw()),
                  this.ctx.player().onGround()
               );
            } else {
               arg0_mba7c1b512fa54751.setInput(Input.MOVE_FORWARD, true);
            }

            return arg0_mba7c1b512fa54751;
         } else {
            double local4_30_mba7c1b512fa54751 = this.ctx.player().position().x - (this.dest.getX() + 0.5);
            double local6_31_mba7c1b512fa54751 = this.ctx.player().position().z - (this.dest.getZ() + 0.5);
            double local8_32_mba7c1b512fa54751 = Math.sqrt(
               local4_30_mba7c1b512fa54751 * local4_30_mba7c1b512fa54751 + local6_31_mba7c1b512fa54751 * local6_31_mba7c1b512fa54751
            );
            double local10_33_mba7c1b512fa54751 = this.ctx.player().position().x - (this.src.getX() + 0.5);
            double local12_34_mba7c1b512fa54751 = this.ctx.player().position().z - (this.src.getZ() + 0.5);
            double local14_35_mba7c1b512fa54751 = Math.sqrt(
               local10_33_mba7c1b512fa54751 * local10_33_mba7c1b512fa54751 + local12_34_mba7c1b512fa54751 * local12_34_mba7c1b512fa54751
            );
            arg0_mba7c1b512fa54751.setInput(Input.SNEAK, false);
            if (!MovementHelper.isLiquid(this.ctx, local2_2_mba7c1b512fa54751)) {
               arg0_mba7c1b512fa54751.gaze(HumanGaze.Mode.FREE);
            }

            if (!local2_2_mba7c1b512fa54751.equals(this.dest) || local8_32_mba7c1b512fa54751 > 0.25) {
               if ((this.numTicks++ >= 20 || !(local14_35_mba7c1b512fa54751 < 1.25)) && !this.passedDest()) {
                  MovementHelper.moveTowards(this.ctx, arg0_mba7c1b512fa54751, this.dest);
               } else {
                  MovementHelper.moveTowards(this.ctx, arg0_mba7c1b512fa54751, local3_3_mba7c1b512fa54751);
               }
            }

            if (this.ctx.player().onGround()) {
               MovementHelper.keepCourse(this.ctx, arg0_mba7c1b512fa54751, 30.0F);
            }

            return arg0_mba7c1b512fa54751;
         }
      } else {
         return arg0_mba7c1b512fa54751.setStatus(MovementStatus.SUCCESS);
      }
   }

   @Override
   public double calculateCost(CalculationContext arg0_m728098e8d5aeab57) {
      MutableMoveResult local2_1_m728098e8d5aeab57 = new MutableMoveResult();
      cost(arg0_m728098e8d5aeab57, this.src.x, this.src.y, this.src.z, this.dest.x, this.dest.z, local2_1_m728098e8d5aeab57);
      return local2_1_m728098e8d5aeab57.y != this.dest.y ? 1000000.0 : local2_1_m728098e8d5aeab57.cost;
   }

   public static boolean dynamicFallCost(
      CalculationContext arg0_m8536a2939bce6362,
      int arg1_m8536a2939bce6362,
      int arg2_m8536a2939bce6362,
      int arg3_m8536a2939bce6362,
      int arg4_m8536a2939bce6362,
      int arg5_m8536a2939bce6362,
      double arg6_m8536a2939bce6362,
      BlockState arg7_m8536a2939bce6362,
      MutableMoveResult arg8_m8536a2939bce6362
   ) {
      if (arg6_m8536a2939bce6362 != 0.0
         && arg0_m8536a2939bce6362.get(arg4_m8536a2939bce6362, arg2_m8536a2939bce6362 + 2, arg5_m8536a2939bce6362).getBlock() instanceof FallingBlock) {
         return false;
      }

      if (!MovementHelper.canWalkThrough(
         arg0_m8536a2939bce6362, arg4_m8536a2939bce6362, arg2_m8536a2939bce6362 - 2, arg5_m8536a2939bce6362, arg7_m8536a2939bce6362
      )) {
         return false;
      }

      double local10_3_m8536a2939bce6362 = 0.0;
      int local12_4_m8536a2939bce6362 = arg2_m8536a2939bce6362;
      int local13_5_m8536a2939bce6362 = 3;

      while (true) {
         int local14_6_m8536a2939bce6362 = arg2_m8536a2939bce6362 - local13_5_m8536a2939bce6362;
         if (local14_6_m8536a2939bce6362 < arg0_m8536a2939bce6362.world.getMinY()) {
            return false;
         }

         boolean local15_10_m8536a2939bce6362 = local13_5_m8536a2939bce6362 >= arg0_m8536a2939bce6362.minFallHeight;
         BlockState local16_11_m8536a2939bce6362 = arg0_m8536a2939bce6362.get(arg4_m8536a2939bce6362, local14_6_m8536a2939bce6362, arg5_m8536a2939bce6362);
         int local17_12_m8536a2939bce6362 = local13_5_m8536a2939bce6362 - (arg2_m8536a2939bce6362 - local12_4_m8536a2939bce6362);
         double local18_13_m8536a2939bce6362 = 3.7062775075283763
            + FALL_N_BLOCKS_COST[local17_12_m8536a2939bce6362]
            + arg6_m8536a2939bce6362
            + local10_3_m8536a2939bce6362;
         if (local15_10_m8536a2939bce6362 && MovementHelper.isWater(local16_11_m8536a2939bce6362)) {
            if (!MovementHelper.canWalkThrough(
               arg0_m8536a2939bce6362, arg4_m8536a2939bce6362, local14_6_m8536a2939bce6362, arg5_m8536a2939bce6362, local16_11_m8536a2939bce6362
            )) {
               return false;
            }

            if (arg0_m8536a2939bce6362.assumeWalkOnWater) {
               return false;
            }

            if (MovementHelper.isFlowing(
               arg4_m8536a2939bce6362, local14_6_m8536a2939bce6362, arg5_m8536a2939bce6362, local16_11_m8536a2939bce6362, arg0_m8536a2939bce6362.bsi
            )) {
               return false;
            }

            if (!MovementHelper.canWalkOn(arg0_m8536a2939bce6362, arg4_m8536a2939bce6362, local14_6_m8536a2939bce6362 - 1, arg5_m8536a2939bce6362)) {
               return false;
            }

            arg8_m8536a2939bce6362.x = arg4_m8536a2939bce6362;
            arg8_m8536a2939bce6362.y = local14_6_m8536a2939bce6362;
            arg8_m8536a2939bce6362.z = arg5_m8536a2939bce6362;
            arg8_m8536a2939bce6362.cost = local18_13_m8536a2939bce6362;
            return false;
         }

         if (local15_10_m8536a2939bce6362 && arg0_m8536a2939bce6362.allowFallIntoLava && MovementHelper.isLava(local16_11_m8536a2939bce6362)) {
            arg8_m8536a2939bce6362.x = arg4_m8536a2939bce6362;
            arg8_m8536a2939bce6362.y = local14_6_m8536a2939bce6362;
            arg8_m8536a2939bce6362.z = arg5_m8536a2939bce6362;
            arg8_m8536a2939bce6362.cost = local18_13_m8536a2939bce6362;
            return false;
         }

         if (local17_12_m8536a2939bce6362 > 11
            || local16_11_m8536a2939bce6362.getBlock() != Blocks.VINE && local16_11_m8536a2939bce6362.getBlock() != Blocks.LADDER) {
            if (!MovementHelper.canWalkThrough(
               arg0_m8536a2939bce6362, arg4_m8536a2939bce6362, local14_6_m8536a2939bce6362, arg5_m8536a2939bce6362, local16_11_m8536a2939bce6362
            )) {
               if (!MovementHelper.canWalkOn(
                  arg0_m8536a2939bce6362, arg4_m8536a2939bce6362, local14_6_m8536a2939bce6362, arg5_m8536a2939bce6362, local16_11_m8536a2939bce6362
               )) {
                  return false;
               }

               if (MovementHelper.isBottomSlab(local16_11_m8536a2939bce6362)) {
                  return false;
               }

               if (local15_10_m8536a2939bce6362 && local17_12_m8536a2939bce6362 <= arg0_m8536a2939bce6362.maxFallHeightNoWater + 1) {
                  arg8_m8536a2939bce6362.x = arg4_m8536a2939bce6362;
                  arg8_m8536a2939bce6362.y = local14_6_m8536a2939bce6362 + 1;
                  arg8_m8536a2939bce6362.z = arg5_m8536a2939bce6362;
                  arg8_m8536a2939bce6362.cost = local18_13_m8536a2939bce6362;
                  return false;
               }

               if (local15_10_m8536a2939bce6362
                  && arg0_m8536a2939bce6362.hasWaterBucket
                  && local17_12_m8536a2939bce6362 <= arg0_m8536a2939bce6362.maxFallHeightBucket + 1) {
                  arg8_m8536a2939bce6362.x = arg4_m8536a2939bce6362;
                  arg8_m8536a2939bce6362.y = local14_6_m8536a2939bce6362 + 1;
                  arg8_m8536a2939bce6362.z = arg5_m8536a2939bce6362;
                  arg8_m8536a2939bce6362.cost = local18_13_m8536a2939bce6362 + arg0_m8536a2939bce6362.placeBucketCost();
                  return true;
               }

               return false;
            }
         } else {
            local10_3_m8536a2939bce6362 += FALL_N_BLOCKS_COST[local17_12_m8536a2939bce6362 - 1];
            local10_3_m8536a2939bce6362 += 6.666666666666667;
            local12_4_m8536a2939bce6362 = local14_6_m8536a2939bce6362;
         }

         local13_5_m8536a2939bce6362++;
      }
   }
}
