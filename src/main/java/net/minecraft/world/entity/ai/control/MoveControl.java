package net.minecraft.world.entity.ai.control;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MoveControl implements Control {
   public static final float MIN_SPEED = 5.0E-4F;
   public static final float MIN_SPEED_SQR = 2.5000003E-7F;
   protected static final int MAX_TURN = 90;
   protected final Mob mob;
   protected double wantedX;
   protected double wantedY;
   protected double wantedZ;
   protected double speedModifier;
   protected float strafeForwards;
   protected float strafeRight;
   protected MoveControl.Operation operation = MoveControl.Operation.WAIT;

   public MoveControl(Mob arg0_m7fbd92cacb53ba20) {
      this.mob = arg0_m7fbd92cacb53ba20;
   }

   protected float rotlerp(float arg0_m6707a79b501eee76, float arg1_m6707a79b501eee76, float arg2_m6707a79b501eee76) {
      float local4_1_m6707a79b501eee76 = Mth.wrapDegrees(arg1_m6707a79b501eee76 - arg0_m6707a79b501eee76);
      if (local4_1_m6707a79b501eee76 > arg2_m6707a79b501eee76) {
         local4_1_m6707a79b501eee76 = arg2_m6707a79b501eee76;
      }

      if (local4_1_m6707a79b501eee76 < -arg2_m6707a79b501eee76) {
         local4_1_m6707a79b501eee76 = -arg2_m6707a79b501eee76;
      }

      float local5_4_m6707a79b501eee76 = arg0_m6707a79b501eee76 + local4_1_m6707a79b501eee76;
      if (local5_4_m6707a79b501eee76 < 0.0F) {
         local5_4_m6707a79b501eee76 += 360.0F;
      } else if (local5_4_m6707a79b501eee76 > 360.0F) {
         local5_4_m6707a79b501eee76 -= 360.0F;
      }

      return local5_4_m6707a79b501eee76;
   }

   public void strafe(float arg0_m786b1fd0477ed345, float arg1_m786b1fd0477ed345) {
      this.operation = MoveControl.Operation.STRAFE;
      this.strafeForwards = arg0_m786b1fd0477ed345;
      this.strafeRight = arg1_m786b1fd0477ed345;
      this.speedModifier = 0.25;
   }

   private boolean isWalkable(float arg0_m1b1063767aa1f2b2, float arg1_m1b1063767aa1f2b2) {
      PathNavigation local3_1_m1b1063767aa1f2b2 = this.mob.getNavigation();
      if (local3_1_m1b1063767aa1f2b2 != null) {
         NodeEvaluator local4_2_m1b1063767aa1f2b2 = local3_1_m1b1063767aa1f2b2.getNodeEvaluator();
         if (local4_2_m1b1063767aa1f2b2 != null
            && local4_2_m1b1063767aa1f2b2.getPathType(
                  this.mob, BlockPos.containing(this.mob.getX() + arg0_m1b1063767aa1f2b2, this.mob.getBlockY(), this.mob.getZ() + arg1_m1b1063767aa1f2b2)
               )
               != PathType.WALKABLE) {
            return false;
         }
      }

      return true;
   }

   public double getWantedZ() {
      return this.wantedZ;
   }

   public double getWantedY() {
      return this.wantedY;
   }

   public void tick() {
      if (this.operation == MoveControl.Operation.STRAFE) {
         float local1_1_ma1288e30c8ca3635 = (float)this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
         float local2_2_ma1288e30c8ca3635 = (float)this.speedModifier * local1_1_ma1288e30c8ca3635;
         float local3_3_ma1288e30c8ca3635 = this.strafeForwards;
         float local4_4_ma1288e30c8ca3635 = this.strafeRight;
         float local5_5_ma1288e30c8ca3635 = Mth.sqrt(
            local3_3_ma1288e30c8ca3635 * local3_3_ma1288e30c8ca3635 + local4_4_ma1288e30c8ca3635 * local4_4_ma1288e30c8ca3635
         );
         if (local5_5_ma1288e30c8ca3635 < 1.0F) {
            local5_5_ma1288e30c8ca3635 = 1.0F;
         }

         local5_5_ma1288e30c8ca3635 = local2_2_ma1288e30c8ca3635 / local5_5_ma1288e30c8ca3635;
         local3_3_ma1288e30c8ca3635 *= local5_5_ma1288e30c8ca3635;
         local4_4_ma1288e30c8ca3635 *= local5_5_ma1288e30c8ca3635;
         float local6_7_ma1288e30c8ca3635 = Mth.sin(this.mob.getYRot() * (float) (Math.PI / 180.0));
         float local7_8_ma1288e30c8ca3635 = Mth.cos(this.mob.getYRot() * (float) (Math.PI / 180.0));
         float local8_9_ma1288e30c8ca3635 = local3_3_ma1288e30c8ca3635 * local7_8_ma1288e30c8ca3635 - local4_4_ma1288e30c8ca3635 * local6_7_ma1288e30c8ca3635;
         float local9_10_ma1288e30c8ca3635 = local4_4_ma1288e30c8ca3635 * local7_8_ma1288e30c8ca3635 + local3_3_ma1288e30c8ca3635 * local6_7_ma1288e30c8ca3635;
         if (!this.isWalkable(local8_9_ma1288e30c8ca3635, local9_10_ma1288e30c8ca3635)) {
            this.strafeForwards = 1.0F;
            this.strafeRight = 0.0F;
         }

         this.mob.setSpeed(local2_2_ma1288e30c8ca3635);
         this.mob.setZza(this.strafeForwards);
         this.mob.setXxa(this.strafeRight);
         this.operation = MoveControl.Operation.WAIT;
      } else if (this.operation == MoveControl.Operation.MOVE_TO) {
         this.operation = MoveControl.Operation.WAIT;
         double local1_14_ma1288e30c8ca3635 = this.wantedX - this.mob.getX();
         double local3_15_ma1288e30c8ca3635 = this.wantedZ - this.mob.getZ();
         double local5_16_ma1288e30c8ca3635 = this.wantedY - this.mob.getY();
         double local7_17_ma1288e30c8ca3635 = local1_14_ma1288e30c8ca3635 * local1_14_ma1288e30c8ca3635
            + local5_16_ma1288e30c8ca3635 * local5_16_ma1288e30c8ca3635
            + local3_15_ma1288e30c8ca3635 * local3_15_ma1288e30c8ca3635;
         if (local7_17_ma1288e30c8ca3635 < 2.5000003E-7F) {
            this.mob.setZza(0.0F);
            return;
         }

         float local9_19_ma1288e30c8ca3635 = (float)(Mth.atan2(local3_15_ma1288e30c8ca3635, local1_14_ma1288e30c8ca3635) * 180.0 / (float) Math.PI) - 90.0F;
         this.mob.setYRot(this.rotlerp(this.mob.getYRot(), local9_19_ma1288e30c8ca3635, 90.0F));
         this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
         BlockPos local10_20_ma1288e30c8ca3635 = this.mob.blockPosition();
         BlockState local11_21_ma1288e30c8ca3635 = this.mob.level().getBlockState(local10_20_ma1288e30c8ca3635);
         VoxelShape local12_22_ma1288e30c8ca3635 = local11_21_ma1288e30c8ca3635.getCollisionShape(this.mob.level(), local10_20_ma1288e30c8ca3635);
         if (local5_16_ma1288e30c8ca3635 > this.mob.maxUpStep()
               && local1_14_ma1288e30c8ca3635 * local1_14_ma1288e30c8ca3635 + local3_15_ma1288e30c8ca3635 * local3_15_ma1288e30c8ca3635
                  < Math.max(1.0F, this.mob.getBbWidth())
            || !local12_22_ma1288e30c8ca3635.isEmpty()
               && this.mob.getY() < local12_22_ma1288e30c8ca3635.max(Direction.Axis.Y) + local10_20_ma1288e30c8ca3635.getY()
               && !local11_21_ma1288e30c8ca3635.is(BlockTags.DOORS)
               && !local11_21_ma1288e30c8ca3635.is(BlockTags.FENCES)) {
            this.mob.getJumpControl().jump();
            this.operation = MoveControl.Operation.JUMPING;
         }
      } else if (this.operation == MoveControl.Operation.JUMPING) {
         this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
         if (this.mob.onGround()) {
            this.operation = MoveControl.Operation.WAIT;
         }
      } else {
         this.mob.setZza(0.0F);
      }
   }

   public double getWantedX() {
      return this.wantedX;
   }

   public double getSpeedModifier() {
      return this.speedModifier;
   }

   public void setWantedPosition(double arg0_m3b2251703cf080b1, double arg1_m3b2251703cf080b1, double arg2_m3b2251703cf080b1, double arg3_m3b2251703cf080b1) {
      this.wantedX = arg0_m3b2251703cf080b1;
      this.wantedY = arg1_m3b2251703cf080b1;
      this.wantedZ = arg2_m3b2251703cf080b1;
      this.speedModifier = arg3_m3b2251703cf080b1;
      if (this.operation != MoveControl.Operation.JUMPING) {
         this.operation = MoveControl.Operation.MOVE_TO;
      }
   }

   public boolean hasWanted() {
      return this.operation == MoveControl.Operation.MOVE_TO;
   }

   protected enum Operation {
      WAIT,
      MOVE_TO,
      STRAFE,
      JUMPING;
   }
}
