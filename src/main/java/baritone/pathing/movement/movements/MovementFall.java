package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.WalkHumanizer;
import baritone.utils.pathing.MutableMoveResult;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.WaterFluid;
import net.minecraft.world.phys.Vec3;

public class MovementFall extends Movement {
   public static final boolean AIR_BRAKE = !"false".equals(System.getProperty("exec.fallAirBrake"));
   private static final ItemStack STACK_BUCKET_WATER = new ItemStack(Items.WATER_BUCKET);
   private static final ItemStack STACK_BUCKET_EMPTY = new ItemStack(Items.BUCKET);
   public static final double LAND_NEAR = 1.1;
   public static final boolean LAND_BESIDE = !"false".equals(System.getProperty("exec.fallLand"));
   private boolean steppedOff;

   @Override
   public void reset() {
      super.reset();
      this.steppedOff = false;
   }

   private static BetterBlockPos[] buildPositionsToBreak(BetterBlockPos arg0_m54b624752c871a80, BetterBlockPos arg1_m54b624752c871a80) {
      int local3_1_m54b624752c871a80 = arg0_m54b624752c871a80.getX() - arg1_m54b624752c871a80.getX();
      int local4_2_m54b624752c871a80 = arg0_m54b624752c871a80.getZ() - arg1_m54b624752c871a80.getZ();
      int local5_3_m54b624752c871a80 = Math.abs(arg0_m54b624752c871a80.getY() - arg1_m54b624752c871a80.getY());
      BetterBlockPos[] local2_4_m54b624752c871a80 = new BetterBlockPos[local5_3_m54b624752c871a80 + 2];

      for (int local6_5_m54b624752c871a80 = 0; local6_5_m54b624752c871a80 < local2_4_m54b624752c871a80.length; local6_5_m54b624752c871a80++) {
         local2_4_m54b624752c871a80[local6_5_m54b624752c871a80] = new BetterBlockPos(
            arg0_m54b624752c871a80.getX() - local3_1_m54b624752c871a80,
            arg0_m54b624752c871a80.getY() + 1 - local6_5_m54b624752c871a80,
            arg0_m54b624752c871a80.getZ() - local4_2_m54b624752c871a80
         );
      }

      return local2_4_m54b624752c871a80;
   }

   @Override
   public MovementState updateState(MovementState arg0_m9192ed11040735c6) {
      super.updateState(arg0_m9192ed11040735c6);
      if (arg0_m9192ed11040735c6.getStatus() != MovementStatus.RUNNING) {
         return arg0_m9192ed11040735c6;
      }

      BlockPos local2_2_m9192ed11040735c6 = this.ctx.playerFeet();
      if (this.ctx.player().onGround() && !this.ctx.player().isInWater()) {
         this.steppedOff = true;
      }

      Rotation local3_4_m9192ed11040735c6 = RotationUtils.calcRotationFromVec3d(
         this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations()
      );
      Rotation local4_5_m9192ed11040735c6 = null;
      BlockState local5_6_m9192ed11040735c6 = this.ctx.world().getBlockState(this.dest);
      Block local6_7_m9192ed11040735c6 = local5_6_m9192ed11040735c6.getBlock();
      boolean local7_8_m9192ed11040735c6 = local5_6_m9192ed11040735c6.getFluidState().getType() instanceof WaterFluid;
      if (!local7_8_m9192ed11040735c6 && this.willPlaceBucket() && !local2_2_m9192ed11040735c6.equals(this.dest)) {
         if (!Inventory.isHotbarSlot(this.ctx.player().getInventory().findSlotMatchingItem(STACK_BUCKET_WATER)) || this.ctx.world().dimension() == Level.NETHER
            )
          {
            return arg0_m9192ed11040735c6.setStatus(MovementStatus.UNREACHABLE);
         }

         if (this.ctx.player().position().y - this.dest.getY() < this.ctx.playerController().getBlockReachDistance() && !this.ctx.player().onGround()) {
            this.ctx.player().getInventory().selected = this.ctx.player().getInventory().findSlotMatchingItem(STACK_BUCKET_WATER);
            local4_5_m9192ed11040735c6 = new Rotation(local3_4_m9192ed11040735c6.getYaw(), 90.0F);
            if (this.ctx.isLookingAt(this.dest) || this.ctx.isLookingAt(this.dest.below())) {
               arg0_m9192ed11040735c6.setInput(Input.CLICK_RIGHT, true);
            }
         }
      }

      if (local4_5_m9192ed11040735c6 != null) {
         arg0_m9192ed11040735c6.setTarget(new MovementState.MovementTarget(local4_5_m9192ed11040735c6, true));
      } else {
         WalkHumanizer local8_14_m9192ed11040735c6 = WalkHumanizer.of(this.ctx);
         float local9_17_m9192ed11040735c6 = local8_14_m9192ed11040735c6 != null
            ? local8_14_m9192ed11040735c6.pitchTarget(this.ctx.playerRotations().getPitch())
            : local3_4_m9192ed11040735c6.getPitch();
         double local10_18_m9192ed11040735c6 = this.ctx.player().position().x - (this.dest.getX() + 0.5);
         double local12_19_m9192ed11040735c6 = this.ctx.player().position().z - (this.dest.getZ() + 0.5);
         double local14_23_m9192ed11040735c6 = !this.ctx.player().onGround() && !this.ctx.player().isInWater() ? 1.2 : 0.45;
         if (local8_14_m9192ed11040735c6 != null
            && local10_18_m9192ed11040735c6 * local10_18_m9192ed11040735c6 + local12_19_m9192ed11040735c6 * local12_19_m9192ed11040735c6
               < local14_23_m9192ed11040735c6 * local14_23_m9192ed11040735c6) {
            arg0_m9192ed11040735c6.setTarget(
               new MovementState.MovementTarget(new Rotation(this.ctx.playerRotations().getYaw(), local9_17_m9192ed11040735c6), false)
            );
         } else {
            arg0_m9192ed11040735c6.setTarget(new MovementState.MovementTarget(local3_4_m9192ed11040735c6.withPitch(local9_17_m9192ed11040735c6), false));
         }
      }

      if (local2_2_m9192ed11040735c6.equals(this.dest)
         && (this.ctx.player().position().y - local2_2_m9192ed11040735c6.getY() < 0.094 || local7_8_m9192ed11040735c6)) {
         if (!local7_8_m9192ed11040735c6) {
            return arg0_m9192ed11040735c6.setStatus(MovementStatus.SUCCESS);
         }

         if (Inventory.isHotbarSlot(this.ctx.player().getInventory().findSlotMatchingItem(STACK_BUCKET_EMPTY))) {
            this.ctx.player().getInventory().selected = this.ctx.player().getInventory().findSlotMatchingItem(STACK_BUCKET_EMPTY);
            if (this.ctx.player().getDeltaMovement().y >= 0.0) {
               return arg0_m9192ed11040735c6.setInput(Input.CLICK_RIGHT, true);
            }

            return arg0_m9192ed11040735c6;
         }

         if (this.ctx.player().getDeltaMovement().y >= 0.0 || Baritone.settings().humanSwim.value) {
            return arg0_m9192ed11040735c6.setStatus(MovementStatus.SUCCESS);
         }
      }

      Vec3 local8_32_m9192ed11040735c6 = VecUtils.getBlockPosCenter(this.dest);
      WalkHumanizer local9_33_m9192ed11040735c6 = WalkHumanizer.of(this.ctx);
      if (local9_33_m9192ed11040735c6 != null && landedBeside(this.ctx, local2_2_m9192ed11040735c6, this.dest)) {
         MovementHelper.moveTowardsPoint(
            this.ctx, arg0_m9192ed11040735c6, new Vec3(local8_32_m9192ed11040735c6.x, this.dest.getY(), local8_32_m9192ed11040735c6.z), true
         );
         return arg0_m9192ed11040735c6;
      }

      double local10_35_m9192ed11040735c6 = local8_32_m9192ed11040735c6.x - this.ctx.player().position().x;
      double local12_36_m9192ed11040735c6 = local8_32_m9192ed11040735c6.z - this.ctx.player().position().z;
      if (AIR_BRAKE
         && local9_33_m9192ed11040735c6 != null
         && this.steppedOff
         && !local7_8_m9192ed11040735c6
         && !this.ctx.player().onGround()
         && !this.ctx.player().isInWater()
         && local10_35_m9192ed11040735c6 * local10_35_m9192ed11040735c6 + local12_36_m9192ed11040735c6 * local12_36_m9192ed11040735c6 < 1.44
         && !((Baritone)this.baritone).getInputOverrideHandler().knockFlight()) {
         Vec3 local14_37_m9192ed11040735c6 = this.ctx.player().getDeltaMovement();
         int local15_38_m9192ed11040735c6 = MoveGeom.fallAirKeys(
            this.ctx.player().getX(),
            this.ctx.player().getY(),
            this.ctx.player().getZ(),
            local14_37_m9192ed11040735c6.x,
            local14_37_m9192ed11040735c6.y,
            local14_37_m9192ed11040735c6.z,
            this.ctx.playerRotations().getYaw(),
            local8_32_m9192ed11040735c6.x,
            this.dest.getY(),
            local8_32_m9192ed11040735c6.z
         );
         arg0_m9192ed11040735c6.setInput(Input.MOVE_FORWARD, (local15_38_m9192ed11040735c6 & 1) != 0);
         arg0_m9192ed11040735c6.setInput(Input.MOVE_BACK, (local15_38_m9192ed11040735c6 & 64) != 0);
         arg0_m9192ed11040735c6.setInput(Input.MOVE_LEFT, (local15_38_m9192ed11040735c6 & 2) != 0);
         arg0_m9192ed11040735c6.setInput(Input.MOVE_RIGHT, (local15_38_m9192ed11040735c6 & 4) != 0);
         arg0_m9192ed11040735c6.setInput(Input.SPRINT, false);
      } else if (local9_33_m9192ed11040735c6 != null
         && !this.ctx.player().onGround()
         && !this.ctx.player().isInWater()
         && local10_35_m9192ed11040735c6 * local10_35_m9192ed11040735c6 + local12_36_m9192ed11040735c6 * local12_36_m9192ed11040735c6 < 1.44) {
         float local14_49_m9192ed11040735c6 = Mth.wrapDegrees(
            (float)Math.toDegrees(Math.atan2(-local10_35_m9192ed11040735c6, local12_36_m9192ed11040735c6)) - this.ctx.player().getYRot()
         );
         int local15_50_m9192ed11040735c6 = MoveGeom.airHoldKeys(local14_49_m9192ed11040735c6);
         arg0_m9192ed11040735c6.setInput(Input.MOVE_FORWARD, (local15_50_m9192ed11040735c6 & 1) != 0);
         arg0_m9192ed11040735c6.setInput(Input.MOVE_LEFT, (local15_50_m9192ed11040735c6 & 2) != 0);
         arg0_m9192ed11040735c6.setInput(Input.MOVE_RIGHT, (local15_50_m9192ed11040735c6 & 4) != 0);
      } else if (Math.abs(this.ctx.player().position().x + this.ctx.player().getDeltaMovement().x - local8_32_m9192ed11040735c6.x) > 0.1
         || Math.abs(this.ctx.player().position().z + this.ctx.player().getDeltaMovement().z - local8_32_m9192ed11040735c6.z) > 0.1) {
         if (local9_33_m9192ed11040735c6 == null
            && !this.ctx.player().onGround()
            && Math.abs(this.ctx.player().getDeltaMovement().y) > 0.4
            && (!local7_8_m9192ed11040735c6 || !Baritone.settings().humanSwim.value)) {
            arg0_m9192ed11040735c6.setInput(Input.SNEAK, true);
         }

         arg0_m9192ed11040735c6.setInput(Input.MOVE_FORWARD, true);
      }

      Vec3i local14_63_m9192ed11040735c6 = Optional.ofNullable(this.avoid()).map(Direction::getUnitVec3i).orElse(null);
      if (local14_63_m9192ed11040735c6 == null) {
         local14_63_m9192ed11040735c6 = this.src.subtract(this.dest);
      } else {
         double local15_65_m9192ed11040735c6 = Math.abs(
               local14_63_m9192ed11040735c6.getX()
                  * (local8_32_m9192ed11040735c6.x - local14_63_m9192ed11040735c6.getX() / 2.0 - this.ctx.player().position().x)
            )
            + Math.abs(
               local14_63_m9192ed11040735c6.getZ()
                  * (local8_32_m9192ed11040735c6.z - local14_63_m9192ed11040735c6.getZ() / 2.0 - this.ctx.player().position().z)
            );
         if (local15_65_m9192ed11040735c6 < 0.6) {
            arg0_m9192ed11040735c6.setInput(Input.MOVE_FORWARD, true);
         } else if (!this.ctx.player().onGround()) {
            arg0_m9192ed11040735c6.setInput(Input.SNEAK, false);
         }
      }

      if (local4_5_m9192ed11040735c6 == null && WalkHumanizer.of(this.ctx) == null) {
         Vec3 local15_68_m9192ed11040735c6 = new Vec3(
            local8_32_m9192ed11040735c6.x + 0.125 * local14_63_m9192ed11040735c6.getX(),
            local8_32_m9192ed11040735c6.y,
            local8_32_m9192ed11040735c6.z + 0.125 * local14_63_m9192ed11040735c6.getZ()
         );
         arg0_m9192ed11040735c6.setTarget(
            new MovementState.MovementTarget(
               RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), local15_68_m9192ed11040735c6, this.ctx.playerRotations()), false
            )
         );
      }

      if (this.ctx.player().onGround()) {
         MovementHelper.keepCourse(this.ctx, arg0_m9192ed11040735c6, this.src.y - this.dest.y >= 3 ? 15.0F : 30.0F);
      }

      return arg0_m9192ed11040735c6;
   }

   @Override
   public double calculateCost(CalculationContext arg0_mcf27a533ba4816a3) {
      MutableMoveResult local2_1_mcf27a533ba4816a3 = new MutableMoveResult();
      MovementDescend.cost(arg0_mcf27a533ba4816a3, this.src.x, this.src.y, this.src.z, this.dest.x, this.dest.z, local2_1_mcf27a533ba4816a3);
      return local2_1_mcf27a533ba4816a3.y != this.dest.y ? 1000000.0 : local2_1_mcf27a533ba4816a3.cost;
   }

   private Direction avoid() {
      for (int local1_1_mc6a4298ecee80b4f = 0; local1_1_mc6a4298ecee80b4f < 15; local1_1_mc6a4298ecee80b4f++) {
         BlockState local2_2_mc6a4298ecee80b4f = this.ctx.world().getBlockState(this.ctx.playerFeet().below(local1_1_mc6a4298ecee80b4f));
         if (local2_2_mc6a4298ecee80b4f.getBlock() == Blocks.LADDER) {
            return local2_2_mc6a4298ecee80b4f.getValue(LadderBlock.FACING);
         }
      }

      return null;
   }

   private boolean willPlaceBucket() {
      CalculationContext local1_1_m21be69d267d689a2 = new CalculationContext(this.baritone);
      MutableMoveResult local2_2_m21be69d267d689a2 = new MutableMoveResult();
      return MovementDescend.dynamicFallCost(
         local1_1_m21be69d267d689a2,
         this.src.x,
         this.src.y,
         this.src.z,
         this.dest.x,
         this.dest.z,
         0.0,
         local1_1_m21be69d267d689a2.get(this.dest.x, this.src.y - 2, this.dest.z),
         local2_2_m21be69d267d689a2
      );
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      Set<BetterBlockPos> local1_1_mf9c737e233e7bbcd = new HashSet<>();
      local1_1_mf9c737e233e7bbcd.add(this.src);

      for (int local2_2_mf9c737e233e7bbcd = this.src.y - this.dest.y; local2_2_mf9c737e233e7bbcd >= 0; local2_2_mf9c737e233e7bbcd--) {
         local1_1_mf9c737e233e7bbcd.add(this.dest.above(local2_2_mf9c737e233e7bbcd));
      }

      return local1_1_mf9c737e233e7bbcd;
   }

   public static boolean landedBeside(IPlayerContext arg0_mb66b3fb314b9a4e0, BlockPos arg1_mb66b3fb314b9a4e0, BlockPos arg2_mb66b3fb314b9a4e0) {
      return LAND_BESIDE
         && arg1_mb66b3fb314b9a4e0.getY() == arg2_mb66b3fb314b9a4e0.getY()
         && arg0_mb66b3fb314b9a4e0.player().onGround()
         && !arg0_mb66b3fb314b9a4e0.player().isInWater()
         && (
            Math.abs(arg1_mb66b3fb314b9a4e0.getX() - arg2_mb66b3fb314b9a4e0.getX()) + Math.abs(arg1_mb66b3fb314b9a4e0.getZ() - arg2_mb66b3fb314b9a4e0.getZ())
                  == 1
               || VecUtils.entityFlatDistanceToCenter(arg0_mb66b3fb314b9a4e0.player(), arg2_mb66b3fb314b9a4e0) <= 1.1
         );
   }

   public MovementFall(IBaritone arg0_m817afba8ce1a80b8, BetterBlockPos arg1_m817afba8ce1a80b8, BetterBlockPos arg2_m817afba8ce1a80b8) {
      super(arg0_m817afba8ce1a80b8, arg1_m817afba8ce1a80b8, arg2_m817afba8ce1a80b8, buildPositionsToBreak(arg1_m817afba8ce1a80b8, arg2_m817afba8ce1a80b8));
   }

   @Override
   protected boolean prepared(MovementState arg0_m3b08861fb58ea6e7) {
      if (arg0_m3b08861fb58ea6e7.getStatus() == MovementStatus.WAITING) {
         return true;
      }

      for (int local2_2_m3b08861fb58ea6e7 = 0;
         local2_2_m3b08861fb58ea6e7 < 4 && local2_2_m3b08861fb58ea6e7 < this.positionsToBreak.length;
         local2_2_m3b08861fb58ea6e7++
      ) {
         if (!MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[local2_2_m3b08861fb58ea6e7])) {
            return super.prepared(arg0_m3b08861fb58ea6e7);
         }
      }

      return true;
   }

   @Override
   public boolean safeToCancel(MovementState arg0_med4843ecec0f17e6) {
      return this.ctx.playerFeet().equals(this.src) || arg0_med4843ecec0f17e6.getStatus() != MovementStatus.RUNNING;
   }
}
