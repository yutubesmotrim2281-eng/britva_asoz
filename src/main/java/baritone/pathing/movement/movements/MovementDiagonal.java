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
import baritone.utils.pathing.MutableMoveResult;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MovementDiagonal extends Movement {
   private static final double SQRT_2 = Math.sqrt(2.0);
   private boolean rowJump;
   private static final double CORNER_HUG = 0.4;

   private boolean sprint() {
      if (MovementHelper.isLiquid(this.ctx, this.ctx.playerFeet()) && !Baritone.settings().sprintInWater.value) {
         return false;
      }

      if (this.dest.y == this.src.y) {
         return true;
      }

      for (int local1_3_m75a06dcf05a1a0b4 = 0; local1_3_m75a06dcf05a1a0b4 < 4; local1_3_m75a06dcf05a1a0b4++) {
         if (!MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[local1_3_m75a06dcf05a1a0b4])) {
            return false;
         }
      }

      return true;
   }

   @Override
   protected boolean shouldBreak(BetterBlockPos arg0_m62a6e7423797cb67) {
      if (!Baritone.allowBreak(this.baritone)) {
         return false;
      }

      BlockState local2_2_m62a6e7423797cb67 = BlockStateInterface.get(this.ctx, arg0_m62a6e7423797cb67);
      return !local2_2_m62a6e7423797cb67.blocksMotion() && !local2_2_m62a6e7423797cb67.getFluidState().isEmpty()
         ? false
         : local2_2_m62a6e7423797cb67.getDestroySpeed(this.ctx.world(), arg0_m62a6e7423797cb67) >= 0.0F;
   }

   @Override
   public List<BlockPos> toBreak(BlockStateInterface arg0_m8ddd135632d69ca1) {
      if (this.toBreakCached != null) {
         return this.toBreakCached;
      }

      List<BlockPos> local2_2_m8ddd135632d69ca1 = new ArrayList<>();

      for (int local3_3_m8ddd135632d69ca1 = 4; local3_3_m8ddd135632d69ca1 < 6; local3_3_m8ddd135632d69ca1++) {
         if (!MovementHelper.canWalkThrough(
            arg0_m8ddd135632d69ca1,
            this.positionsToBreak[local3_3_m8ddd135632d69ca1].x,
            this.positionsToBreak[local3_3_m8ddd135632d69ca1].y,
            this.positionsToBreak[local3_3_m8ddd135632d69ca1].z
         )) {
            local2_2_m8ddd135632d69ca1.add(this.positionsToBreak[local3_3_m8ddd135632d69ca1]);
         }
      }

      this.toBreakCached = local2_2_m8ddd135632d69ca1;
      return local2_2_m8ddd135632d69ca1;
   }

   public boolean rowJumpWanted() {
      return this.rowJump;
   }

   @Override
   public MovementState updateState(MovementState arg0_m86d87094dd7ba7f2) {
      super.updateState(arg0_m86d87094dd7ba7f2);
      if (arg0_m86d87094dd7ba7f2.getStatus() != MovementStatus.RUNNING) {
         return arg0_m86d87094dd7ba7f2;
      }

      BetterBlockPos local2_2_m86d87094dd7ba7f2 = this.ctx.playerFeet();
      if (!local2_2_m86d87094dd7ba7f2.equals(this.dest) && !MovementHelper.swimInColumn(this.ctx, local2_2_m86d87094dd7ba7f2, this.dest)) {
         if (this.playerInValidPosition()
            || MovementHelper.isLiquid(this.ctx, this.src)
               && (
                  this.getValidPositions().contains(local2_2_m86d87094dd7ba7f2.above())
                     || this.getValidPositions()
                        .stream()
                        .anyMatch(arg1_m2620d420406caca9 -> MovementHelper.swimNear(this.ctx, local2_2_m86d87094dd7ba7f2, arg1_m2620d420406caca9))
               )) {
            BetterBlockPos local3_7_m86d87094dd7ba7f2 = this.freeCorner();
            Vec3 local4_8_m86d87094dd7ba7f2 = MovementHelper.humanStepPoint(this.ctx, this.dest);
            boolean local5_9_m86d87094dd7ba7f2 = false;
            BetterBlockPos local6_13_m86d87094dd7ba7f2 = local3_7_m86d87094dd7ba7f2 == null
               ? null
               : (local3_7_m86d87094dd7ba7f2 == this.positionsToBreak[0] ? this.positionsToBreak[2] : this.positionsToBreak[0]);
            boolean local7_16_m86d87094dd7ba7f2 = this.dest.y > this.src.y
               && local3_7_m86d87094dd7ba7f2 != null
               && MoveGeom.cornerDip(MovementHelper.voxels(this.ctx), local3_7_m86d87094dd7ba7f2.x, local3_7_m86d87094dd7ba7f2.y, local3_7_m86d87094dd7ba7f2.z);
            boolean local8_19_m86d87094dd7ba7f2 = !local7_16_m86d87094dd7ba7f2
               && this.dest.y > this.src.y
               && local3_7_m86d87094dd7ba7f2 != null
               && !MovementHelper.canWalkOn(this.ctx, local3_7_m86d87094dd7ba7f2.below())
               && this.ctx.world().getFluidState(local3_7_m86d87094dd7ba7f2.below()).isEmpty()
               && this.solidCount(local6_13_m86d87094dd7ba7f2) >= 2;
            if (local7_16_m86d87094dd7ba7f2) {
               local4_8_m86d87094dd7ba7f2 = new Vec3(this.dest.x + 0.5, this.dest.y, this.dest.z + 0.5);
            }

            if (local8_19_m86d87094dd7ba7f2) {
               double local9_21_m86d87094dd7ba7f2 = this.ctx.player().position().x;
               double local11_22_m86d87094dd7ba7f2 = this.ctx.player().position().z;
               local5_9_m86d87094dd7ba7f2 = local6_13_m86d87094dd7ba7f2.x != this.dest.x
                  ? local9_21_m86d87094dd7ba7f2 + 0.32 > local6_13_m86d87094dd7ba7f2.x
                     && local9_21_m86d87094dd7ba7f2 - 0.32 < local6_13_m86d87094dd7ba7f2.x + 1
                  : local11_22_m86d87094dd7ba7f2 + 0.32 > local6_13_m86d87094dd7ba7f2.z
                     && local11_22_m86d87094dd7ba7f2 - 0.32 < local6_13_m86d87094dd7ba7f2.z + 1;
               if (local5_9_m86d87094dd7ba7f2) {
                  double local13_27_m86d87094dd7ba7f2 = Math.max(this.src.x, this.dest.x);
                  double local15_28_m86d87094dd7ba7f2 = Math.max(this.src.z, this.dest.z);
                  local4_8_m86d87094dd7ba7f2 = new Vec3(
                     local13_27_m86d87094dd7ba7f2 + Math.signum(local3_7_m86d87094dd7ba7f2.x + 0.5 - local13_27_m86d87094dd7ba7f2) * 0.4,
                     this.dest.y,
                     local15_28_m86d87094dd7ba7f2 + Math.signum(local3_7_m86d87094dd7ba7f2.z + 0.5 - local15_28_m86d87094dd7ba7f2) * 0.4
                  );
               }
            }

            this.rowJump = false;
            boolean local9_30_m86d87094dd7ba7f2 = false;
            if (local6_13_m86d87094dd7ba7f2 != null && !local7_16_m86d87094dd7ba7f2) {
               double local10_31_m86d87094dd7ba7f2 = this.ctx.player().position().x;
               double local12_32_m86d87094dd7ba7f2 = this.ctx.player().position().z;
               local9_30_m86d87094dd7ba7f2 = local6_13_m86d87094dd7ba7f2.x != this.dest.x
                  ? local10_31_m86d87094dd7ba7f2 + 0.32 > local6_13_m86d87094dd7ba7f2.x
                     && local10_31_m86d87094dd7ba7f2 - 0.32 < local6_13_m86d87094dd7ba7f2.x + 1
                  : local12_32_m86d87094dd7ba7f2 + 0.32 > local6_13_m86d87094dd7ba7f2.z
                     && local12_32_m86d87094dd7ba7f2 - 0.32 < local6_13_m86d87094dd7ba7f2.z + 1;
            }

            if (this.dest.y > this.src.y && this.ctx.player().onGround()) {
               double var10001 = this.src.y;
               if (this.ctx.player().position().y < var10001 + 0.1) {
                  boolean local10_38_m86d87094dd7ba7f2 = MovementHelper.leavingSupport(this.ctx);
                  if (local7_16_m86d87094dd7ba7f2) {
                     float local11_42_m86d87094dd7ba7f2 = this.baritone instanceof Baritone local12_39_m86d87094dd7ba7f2
                        ? local12_39_m86d87094dd7ba7f2.getLookBehavior().steerYaw(this.ctx.player().getYRot())
                        : this.ctx.player().getYRot();
                     double var10003 = this.dest.x + 0.5;
                     if (MoveGeom.cornerFaceJump(
                        this.ctx.player().position().x,
                        this.ctx.player().position().z,
                        local11_42_m86d87094dd7ba7f2,
                        var10003,
                        this.dest.z + 0.5,
                        this.ctx.player().horizontalCollision,
                        local10_38_m86d87094dd7ba7f2
                     )) {
                        arg0_m86d87094dd7ba7f2.setInput(Input.JUMP, true);
                        if (this.baritone instanceof Baritone local12_43_m86d87094dd7ba7f2) {
                           local12_43_m86d87094dd7ba7f2.getInputOverrideHandler().jumpNow();
                        }
                     }
                  } else if ((local5_9_m86d87094dd7ba7f2 || local9_30_m86d87094dd7ba7f2 || !this.ctx.player().horizontalCollision)
                     && !local10_38_m86d87094dd7ba7f2) {
                     if (!local5_9_m86d87094dd7ba7f2
                        && local9_30_m86d87094dd7ba7f2
                        && this.ctx.player().horizontalCollision
                        && Baritone.settings().stepJumpFlight.value) {
                        this.rowJump = true;
                     }
                  } else {
                     arg0_m86d87094dd7ba7f2.setInput(Input.JUMP, true);
                  }
               }
            }

            if (this.sprint()) {
               arg0_m86d87094dd7ba7f2.setInput(Input.SPRINT, true);
            }

            arg0_m86d87094dd7ba7f2.setInput(Input.SNEAK, false);
            if (local3_7_m86d87094dd7ba7f2 == null && !MovementHelper.isLiquid(this.ctx, this.ctx.playerFeet())) {
               arg0_m86d87094dd7ba7f2.gaze(HumanGaze.Mode.FREE);
            }

            MovementHelper.moveTowardsPoint(this.ctx, arg0_m86d87094dd7ba7f2, local4_8_m86d87094dd7ba7f2, !local5_9_m86d87094dd7ba7f2);
            return arg0_m86d87094dd7ba7f2;
         } else {
            return arg0_m86d87094dd7ba7f2.setStatus(MovementStatus.UNREACHABLE);
         }
      } else {
         return arg0_m86d87094dd7ba7f2.setStatus(MovementStatus.SUCCESS);
      }
   }

   @Override
   public double calculateCost(CalculationContext arg0_m413dde44a1b0148b) {
      MutableMoveResult local2_1_m413dde44a1b0148b = new MutableMoveResult();
      cost(arg0_m413dde44a1b0148b, this.src.x, this.src.y, this.src.z, this.dest.x, this.dest.z, local2_1_m413dde44a1b0148b);
      return local2_1_m413dde44a1b0148b.y != this.dest.y ? 1000000.0 : local2_1_m413dde44a1b0148b.cost;
   }

   @Override
   public List<BlockPos> toWalkInto(BlockStateInterface arg0_mcdbe0a49966bab5a) {
      if (this.toWalkIntoCached == null) {
         this.toWalkIntoCached = new ArrayList<>();
      }

      List<BlockPos> local2_2_mcdbe0a49966bab5a = new ArrayList<>();

      for (int local3_3_mcdbe0a49966bab5a = 0; local3_3_mcdbe0a49966bab5a < 4; local3_3_mcdbe0a49966bab5a++) {
         if (!MovementHelper.canWalkThrough(
            arg0_mcdbe0a49966bab5a,
            this.positionsToBreak[local3_3_mcdbe0a49966bab5a].x,
            this.positionsToBreak[local3_3_mcdbe0a49966bab5a].y,
            this.positionsToBreak[local3_3_mcdbe0a49966bab5a].z
         )) {
            local2_2_mcdbe0a49966bab5a.add(this.positionsToBreak[local3_3_mcdbe0a49966bab5a]);
         }
      }

      this.toWalkIntoCached = local2_2_mcdbe0a49966bab5a;
      return this.toWalkIntoCached;
   }

   private MovementDiagonal(
      IBaritone arg0_m55d2a722eff3f411,
      BetterBlockPos arg1_m55d2a722eff3f411,
      BetterBlockPos arg2_m55d2a722eff3f411,
      BetterBlockPos arg3_m55d2a722eff3f411,
      Direction arg4_m55d2a722eff3f411,
      int arg5_m55d2a722eff3f411
   ) {
      this(
         arg0_m55d2a722eff3f411,
         arg1_m55d2a722eff3f411,
         arg2_m55d2a722eff3f411.relative(arg4_m55d2a722eff3f411).above(arg5_m55d2a722eff3f411),
         arg2_m55d2a722eff3f411,
         arg3_m55d2a722eff3f411
      );
   }

   public MovementDiagonal(
      IBaritone arg0_m8ac71334879c69dd,
      BetterBlockPos arg1_m8ac71334879c69dd,
      Direction arg2_m8ac71334879c69dd,
      Direction arg3_m8ac71334879c69dd,
      int arg4_m8ac71334879c69dd
   ) {
      this(
         arg0_m8ac71334879c69dd,
         arg1_m8ac71334879c69dd,
         arg1_m8ac71334879c69dd.relative(arg2_m8ac71334879c69dd),
         arg1_m8ac71334879c69dd.relative(arg3_m8ac71334879c69dd),
         arg3_m8ac71334879c69dd,
         arg4_m8ac71334879c69dd
      );
   }

   private int solidCount(BetterBlockPos arg0_mb376c858c3b995d2) {
      int local2_1_mb376c858c3b995d2 = 0;

      for (int local3_2_mb376c858c3b995d2 = 0; local3_2_mb376c858c3b995d2 < 3; local3_2_mb376c858c3b995d2++) {
         if (!MovementHelper.canWalkThrough(this.ctx, arg0_mb376c858c3b995d2.above(local3_2_mb376c858c3b995d2))) {
            local2_1_mb376c858c3b995d2++;
         }
      }

      return local2_1_mb376c858c3b995d2;
   }

   private MovementDiagonal(
      IBaritone arg0_m94742fb88c5a4b6b,
      BetterBlockPos arg1_m94742fb88c5a4b6b,
      BetterBlockPos arg2_m94742fb88c5a4b6b,
      BetterBlockPos arg3_m94742fb88c5a4b6b,
      BetterBlockPos arg4_m94742fb88c5a4b6b
   ) {
      super(
         arg0_m94742fb88c5a4b6b,
         arg1_m94742fb88c5a4b6b,
         arg2_m94742fb88c5a4b6b,
         new BetterBlockPos[]{
            arg3_m94742fb88c5a4b6b,
            arg3_m94742fb88c5a4b6b.above(),
            arg4_m94742fb88c5a4b6b,
            arg4_m94742fb88c5a4b6b.above(),
            arg2_m94742fb88c5a4b6b,
            arg2_m94742fb88c5a4b6b.above()
         }
      );
   }

   private BetterBlockPos freeCorner() {
      boolean local1_4_m482e67b5b880247d = !MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[0])
         || !MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[1]);
      boolean local2_8_m482e67b5b880247d = !MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[2])
         || !MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[3]);
      if (local1_4_m482e67b5b880247d == local2_8_m482e67b5b880247d) {
         return null;
      } else {
         return local1_4_m482e67b5b880247d ? this.positionsToBreak[2] : this.positionsToBreak[0];
      }
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      BetterBlockPos local1_1_mb2d315b4170b1a95 = new BetterBlockPos(this.src.x, this.src.y, this.dest.z);
      BetterBlockPos local2_2_mb2d315b4170b1a95 = new BetterBlockPos(this.dest.x, this.src.y, this.src.z);
      if (this.dest.y < this.src.y) {
         return ImmutableSet.of(
            this.src,
            this.dest.above(),
            local1_1_mb2d315b4170b1a95,
            local2_2_mb2d315b4170b1a95,
            this.dest,
            local1_1_mb2d315b4170b1a95.below(),
            local2_2_mb2d315b4170b1a95.below()
         );
      } else {
         return this.dest.y > this.src.y
            ? ImmutableSet.of(
               this.src,
               this.src.above(),
               local1_1_mb2d315b4170b1a95,
               local2_2_mb2d315b4170b1a95,
               this.dest,
               local1_1_mb2d315b4170b1a95.above(),
               local2_2_mb2d315b4170b1a95.above()
            )
            : ImmutableSet.of(this.src, this.dest, local1_1_mb2d315b4170b1a95, local2_2_mb2d315b4170b1a95);
      }
   }

   @Override
   protected boolean safeToCancel(MovementState arg0_m10fc9a65cb37d9f6) {
      LocalPlayer local2_1_m10fc9a65cb37d9f6 = this.ctx.player();
      double local3_2_m10fc9a65cb37d9f6 = 0.25;
      double local5_3_m10fc9a65cb37d9f6 = local2_1_m10fc9a65cb37d9f6.position().x;
      double local7_4_m10fc9a65cb37d9f6 = local2_1_m10fc9a65cb37d9f6.position().y - 1.0;
      double local9_5_m10fc9a65cb37d9f6 = local2_1_m10fc9a65cb37d9f6.position().z;
      if (this.ctx.playerFeet().equals(this.src)) {
         return true;
      } else if (MovementHelper.canWalkOn(this.ctx, new BlockPos(this.src.x, this.src.y - 1, this.dest.z))
         && MovementHelper.canWalkOn(this.ctx, new BlockPos(this.dest.x, this.src.y - 1, this.src.z))) {
         return true;
      } else {
         return !this.ctx.playerFeet().equals(new BetterBlockPos(this.src.x, this.src.y, this.dest.z))
               && !this.ctx.playerFeet().equals(new BetterBlockPos(this.dest.x, this.src.y, this.src.z))
            ? true
            : MovementHelper.canWalkOn(
                  this.ctx,
                  new BetterBlockPos(
                     local5_3_m10fc9a65cb37d9f6 + local3_2_m10fc9a65cb37d9f6,
                     local7_4_m10fc9a65cb37d9f6,
                     local9_5_m10fc9a65cb37d9f6 + local3_2_m10fc9a65cb37d9f6
                  )
               )
               || MovementHelper.canWalkOn(
                  this.ctx,
                  new BetterBlockPos(
                     local5_3_m10fc9a65cb37d9f6 + local3_2_m10fc9a65cb37d9f6,
                     local7_4_m10fc9a65cb37d9f6,
                     local9_5_m10fc9a65cb37d9f6 - local3_2_m10fc9a65cb37d9f6
                  )
               )
               || MovementHelper.canWalkOn(
                  this.ctx,
                  new BetterBlockPos(
                     local5_3_m10fc9a65cb37d9f6 - local3_2_m10fc9a65cb37d9f6,
                     local7_4_m10fc9a65cb37d9f6,
                     local9_5_m10fc9a65cb37d9f6 + local3_2_m10fc9a65cb37d9f6
                  )
               )
               || MovementHelper.canWalkOn(
                  this.ctx,
                  new BetterBlockPos(
                     local5_3_m10fc9a65cb37d9f6 - local3_2_m10fc9a65cb37d9f6,
                     local7_4_m10fc9a65cb37d9f6,
                     local9_5_m10fc9a65cb37d9f6 - local3_2_m10fc9a65cb37d9f6
                  )
               );
      }
   }

   public static void cost(
      CalculationContext arg0_m63b0afa9999c7856,
      int arg1_m63b0afa9999c7856,
      int arg2_m63b0afa9999c7856,
      int arg3_m63b0afa9999c7856,
      int arg4_m63b0afa9999c7856,
      int arg5_m63b0afa9999c7856,
      MutableMoveResult arg6_m63b0afa9999c7856
   ) {
      if (!arg0_m63b0afa9999c7856.allowFly) {
         if (MovementHelper.canWalkThrough(arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 1, arg5_m63b0afa9999c7856)) {
            BlockState local7_3_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg5_m63b0afa9999c7856);
            boolean local9_4_m63b0afa9999c7856 = false;
            boolean local11_5_m63b0afa9999c7856 = false;
            boolean local12_6_m63b0afa9999c7856 = false;
            boolean local13_7_m63b0afa9999c7856 = false;
            BlockState local8_11_m63b0afa9999c7856;
            BlockState local10_10_m63b0afa9999c7856;
            if (!MovementHelper.canWalkThrough(
               arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg5_m63b0afa9999c7856, local7_3_m63b0afa9999c7856
            )) {
               local9_4_m63b0afa9999c7856 = true;
               if (!arg0_m63b0afa9999c7856.allowDiagonalAscend
                  || !MovementHelper.canWalkThrough(arg0_m63b0afa9999c7856, arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 2, arg3_m63b0afa9999c7856)
                  || !MovementHelper.canWalkOn(
                     arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg5_m63b0afa9999c7856, local7_3_m63b0afa9999c7856
                  )
                  || !MovementHelper.canWalkThrough(arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 2, arg5_m63b0afa9999c7856)) {
                  return;
               }

               local10_10_m63b0afa9999c7856 = local7_3_m63b0afa9999c7856;
               local8_11_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg3_m63b0afa9999c7856);
            } else {
               local10_10_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg5_m63b0afa9999c7856);
               local8_11_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg3_m63b0afa9999c7856);
               boolean local14_15_m63b0afa9999c7856 = MovementHelper.mustBeSolidToWalkOn(
                  arg0_m63b0afa9999c7856, arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg3_m63b0afa9999c7856, local8_11_m63b0afa9999c7856
               );
               local12_6_m63b0afa9999c7856 = local14_15_m63b0afa9999c7856
                  && MovementHelper.canUseFrostWalker(arg0_m63b0afa9999c7856, local10_10_m63b0afa9999c7856);
               if (!local12_6_m63b0afa9999c7856
                  && !MovementHelper.canWalkOn(
                     arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg5_m63b0afa9999c7856, local10_10_m63b0afa9999c7856
                  )) {
                  local11_5_m63b0afa9999c7856 = true;
                  if (!arg0_m63b0afa9999c7856.allowDiagonalDescend
                     || !MovementHelper.canWalkOn(arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 2, arg5_m63b0afa9999c7856)
                     || !MovementHelper.canWalkThrough(
                        arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg5_m63b0afa9999c7856, local10_10_m63b0afa9999c7856
                     )) {
                     return;
                  }
               }

               local12_6_m63b0afa9999c7856 &= !arg0_m63b0afa9999c7856.assumeWalkOnWater;
            }

            double local14_23_m63b0afa9999c7856 = 4.63284688441047;
            if (local10_10_m63b0afa9999c7856.is(Blocks.SOUL_SAND)) {
               local14_23_m63b0afa9999c7856 += 2.316423442205235;
            } else if (!local12_6_m63b0afa9999c7856 && local10_10_m63b0afa9999c7856.getBlock() == Blocks.WATER) {
               local14_23_m63b0afa9999c7856 += arg0_m63b0afa9999c7856.walkOnWaterOnePenalty * SQRT_2;
            }

            Block local16_27_m63b0afa9999c7856 = local8_11_m63b0afa9999c7856.getBlock();
            if (local16_27_m63b0afa9999c7856 != Blocks.LADDER && local16_27_m63b0afa9999c7856 != Blocks.VINE) {
               if (local16_27_m63b0afa9999c7856 == Blocks.SOUL_SAND) {
                  local14_23_m63b0afa9999c7856 += 2.316423442205235;
               }

               BlockState local17_31_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg5_m63b0afa9999c7856);
               if ((arg0_m63b0afa9999c7856.allowWalkOnMagmaBlocks || !local17_31_m63b0afa9999c7856.is(Blocks.MAGMA_BLOCK))
                  && !MovementHelper.isLava(local17_31_m63b0afa9999c7856)) {
                  BlockState local18_35_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(
                     arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, arg3_m63b0afa9999c7856
                  );
                  if ((arg0_m63b0afa9999c7856.allowWalkOnMagmaBlocks || !local17_31_m63b0afa9999c7856.is(Blocks.MAGMA_BLOCK))
                     && !MovementHelper.isLava(local18_35_m63b0afa9999c7856)) {
                     boolean local19_39_m63b0afa9999c7856 = false;
                     BlockState local20_40_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(
                        arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg3_m63b0afa9999c7856
                     );
                     Block local21_41_m63b0afa9999c7856 = local20_40_m63b0afa9999c7856.getBlock();
                     if (MovementHelper.isWater(local20_40_m63b0afa9999c7856) || MovementHelper.isWater(local7_3_m63b0afa9999c7856)) {
                        if (local9_4_m63b0afa9999c7856) {
                           return;
                        }

                        local14_23_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.waterWalkSpeed;
                        local19_39_m63b0afa9999c7856 = true;
                     }

                     BlockState local22_45_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(
                        arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg5_m63b0afa9999c7856
                     );
                     BlockState local23_46_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(
                        arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg3_m63b0afa9999c7856
                     );
                     if (local9_4_m63b0afa9999c7856) {
                        boolean local24_47_m63b0afa9999c7856 = MovementHelper.canWalkThrough(
                           arg0_m63b0afa9999c7856, arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 2, arg5_m63b0afa9999c7856
                        );
                        boolean local25_48_m63b0afa9999c7856 = MovementHelper.canWalkThrough(
                           arg0_m63b0afa9999c7856, arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 1, arg5_m63b0afa9999c7856
                        );
                        boolean local26_49_m63b0afa9999c7856 = MovementHelper.canWalkThrough(
                           arg0_m63b0afa9999c7856, arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg5_m63b0afa9999c7856, local22_45_m63b0afa9999c7856
                        );
                        boolean local27_50_m63b0afa9999c7856 = MovementHelper.canWalkThrough(
                           arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 2, arg3_m63b0afa9999c7856
                        );
                        boolean local28_51_m63b0afa9999c7856 = MovementHelper.canWalkThrough(
                           arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 1, arg3_m63b0afa9999c7856
                        );
                        boolean local29_52_m63b0afa9999c7856 = MovementHelper.canWalkThrough(
                           arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg3_m63b0afa9999c7856, local23_46_m63b0afa9999c7856
                        );
                        if ((
                              local24_47_m63b0afa9999c7856 && local25_48_m63b0afa9999c7856 && local26_49_m63b0afa9999c7856
                                 || local27_50_m63b0afa9999c7856 && local28_51_m63b0afa9999c7856 && local29_52_m63b0afa9999c7856
                           )
                           && !MovementHelper.avoidWalkingInto(local22_45_m63b0afa9999c7856)
                           && !MovementHelper.avoidWalkingInto(local23_46_m63b0afa9999c7856)
                           && (
                              !local24_47_m63b0afa9999c7856
                                 || !local25_48_m63b0afa9999c7856
                                 || !MovementHelper.canWalkOn(
                                    arg0_m63b0afa9999c7856,
                                    arg1_m63b0afa9999c7856,
                                    arg2_m63b0afa9999c7856,
                                    arg5_m63b0afa9999c7856,
                                    local22_45_m63b0afa9999c7856
                                 )
                           )
                           && (
                              !local27_50_m63b0afa9999c7856
                                 || !local28_51_m63b0afa9999c7856
                                 || !MovementHelper.canWalkOn(
                                    arg0_m63b0afa9999c7856,
                                    arg4_m63b0afa9999c7856,
                                    arg2_m63b0afa9999c7856,
                                    arg3_m63b0afa9999c7856,
                                    local23_46_m63b0afa9999c7856
                                 )
                           )
                           && (local24_47_m63b0afa9999c7856 || !local25_48_m63b0afa9999c7856 || !local26_49_m63b0afa9999c7856)
                           && (local27_50_m63b0afa9999c7856 || !local28_51_m63b0afa9999c7856 || !local29_52_m63b0afa9999c7856)) {
                           arg6_m63b0afa9999c7856.cost = local14_23_m63b0afa9999c7856 * SQRT_2 + JUMP_ONE_BLOCK_COST;
                           arg6_m63b0afa9999c7856.x = arg4_m63b0afa9999c7856;
                           arg6_m63b0afa9999c7856.z = arg5_m63b0afa9999c7856;
                           arg6_m63b0afa9999c7856.y = arg2_m63b0afa9999c7856 + 1;
                        }
                     } else {
                        double local24_61_m63b0afa9999c7856 = MovementHelper.getMiningDurationTicks(
                           arg0_m63b0afa9999c7856, arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg5_m63b0afa9999c7856, local22_45_m63b0afa9999c7856, false
                        );
                        double local26_62_m63b0afa9999c7856 = MovementHelper.getMiningDurationTicks(
                           arg0_m63b0afa9999c7856, arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856, arg3_m63b0afa9999c7856, local23_46_m63b0afa9999c7856, false
                        );
                        if (local24_61_m63b0afa9999c7856 == 0.0 || local26_62_m63b0afa9999c7856 == 0.0) {
                           BlockState local28_64_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(
                              arg1_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 1, arg5_m63b0afa9999c7856
                           );
                           local24_61_m63b0afa9999c7856 += MovementHelper.getMiningDurationTicks(
                              arg0_m63b0afa9999c7856,
                              arg1_m63b0afa9999c7856,
                              arg2_m63b0afa9999c7856 + 1,
                              arg5_m63b0afa9999c7856,
                              local28_64_m63b0afa9999c7856,
                              true
                           );
                           if (local24_61_m63b0afa9999c7856 == 0.0 || local26_62_m63b0afa9999c7856 == 0.0) {
                              BlockState local29_66_m63b0afa9999c7856 = arg0_m63b0afa9999c7856.get(
                                 arg4_m63b0afa9999c7856, arg2_m63b0afa9999c7856 + 1, arg3_m63b0afa9999c7856
                              );
                              if (local24_61_m63b0afa9999c7856 != 0.0
                                 || (!MovementHelper.avoidWalkingInto(local23_46_m63b0afa9999c7856) || local23_46_m63b0afa9999c7856.getBlock() == Blocks.WATER)
                                    && !MovementHelper.avoidWalkingInto(local29_66_m63b0afa9999c7856)) {
                                 local26_62_m63b0afa9999c7856 += MovementHelper.getMiningDurationTicks(
                                    arg0_m63b0afa9999c7856,
                                    arg4_m63b0afa9999c7856,
                                    arg2_m63b0afa9999c7856 + 1,
                                    arg3_m63b0afa9999c7856,
                                    local29_66_m63b0afa9999c7856,
                                    true
                                 );
                                 if (local24_61_m63b0afa9999c7856 == 0.0 || local26_62_m63b0afa9999c7856 == 0.0) {
                                    if (local26_62_m63b0afa9999c7856 != 0.0
                                       || (
                                             !MovementHelper.avoidWalkingInto(local22_45_m63b0afa9999c7856)
                                                || local22_45_m63b0afa9999c7856.getBlock() == Blocks.WATER
                                          )
                                          && !MovementHelper.avoidWalkingInto(local28_64_m63b0afa9999c7856)) {
                                       if (local24_61_m63b0afa9999c7856 != 0.0 || local26_62_m63b0afa9999c7856 != 0.0) {
                                          int local30_77_m63b0afa9999c7856 = local24_61_m63b0afa9999c7856 == 0.0
                                             ? arg1_m63b0afa9999c7856
                                             : arg4_m63b0afa9999c7856;
                                          int local31_80_m63b0afa9999c7856 = local24_61_m63b0afa9999c7856 == 0.0
                                             ? arg5_m63b0afa9999c7856
                                             : arg3_m63b0afa9999c7856;
                                          if (!local19_39_m63b0afa9999c7856
                                             && !MovementHelper.canWalkOn(
                                                arg0_m63b0afa9999c7856, local30_77_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 1, local31_80_m63b0afa9999c7856
                                             )
                                             && !MovementHelper.canWalkOn(
                                                arg0_m63b0afa9999c7856, local30_77_m63b0afa9999c7856, arg2_m63b0afa9999c7856 - 2, local31_80_m63b0afa9999c7856
                                             )) {
                                             return;
                                          }

                                          local14_23_m63b0afa9999c7856 *= SQRT_2 - 0.001;
                                          if (local21_41_m63b0afa9999c7856 == Blocks.LADDER || local21_41_m63b0afa9999c7856 == Blocks.VINE) {
                                             return;
                                          }
                                       } else if (arg0_m63b0afa9999c7856.canSprint && !local19_39_m63b0afa9999c7856 && !local13_7_m63b0afa9999c7856) {
                                          local14_23_m63b0afa9999c7856 *= 0.7692444761225944;
                                       }

                                       arg6_m63b0afa9999c7856.cost = local14_23_m63b0afa9999c7856 * SQRT_2;
                                       if (local11_5_m63b0afa9999c7856) {
                                          arg6_m63b0afa9999c7856.cost = arg6_m63b0afa9999c7856.cost + Math.max(FALL_N_BLOCKS_COST[1], 0.9265693768820937);
                                          arg6_m63b0afa9999c7856.y = arg2_m63b0afa9999c7856 - 1;
                                       } else {
                                          arg6_m63b0afa9999c7856.y = arg2_m63b0afa9999c7856;
                                       }

                                       arg6_m63b0afa9999c7856.x = arg4_m63b0afa9999c7856;
                                       arg6_m63b0afa9999c7856.z = arg5_m63b0afa9999c7856;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
