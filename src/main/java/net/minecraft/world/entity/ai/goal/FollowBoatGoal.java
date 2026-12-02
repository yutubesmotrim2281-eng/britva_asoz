package net.minecraft.world.entity.ai.goal;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.phys.Vec3;

public class FollowBoatGoal extends Goal {
   private int timeToRecalcPath;
   private final PathfinderMob mob;
   @Nullable
   private Player following;
   private BoatGoals currentGoal;

   @Override
   public void start() {
      for (AbstractBoat local2_2_mb9d96884cee48f99 : this.mob.level().getEntitiesOfClass(AbstractBoat.class, this.mob.getBoundingBox().inflate(5.0))) {
         if (local2_2_mb9d96884cee48f99.getControllingPassenger() instanceof Player local3_3_mb9d96884cee48f99) {
            this.following = local3_3_mb9d96884cee48f99;
            break;
         }
      }

      this.timeToRecalcPath = 0;
      this.currentGoal = BoatGoals.GO_TO_BOAT;
   }

   @Override
   public boolean isInterruptable() {
      return true;
   }

   @Override
   public void tick() {
      boolean local1_4_m6d87fa1e97a2bd88 = Mth.abs(this.following.xxa) > 0.0F || Mth.abs(this.following.zza) > 0.0F;
      float local2_8_m6d87fa1e97a2bd88 = this.currentGoal == BoatGoals.GO_IN_BOAT_DIRECTION ? (local1_4_m6d87fa1e97a2bd88 ? 0.01F : 0.0F) : 0.015F;
      this.mob.moveRelative(local2_8_m6d87fa1e97a2bd88, new Vec3(this.mob.xxa, this.mob.yya, this.mob.zza));
      this.mob.move(MoverType.SELF, this.mob.getDeltaMovement());
      if (--this.timeToRecalcPath <= 0) {
         this.timeToRecalcPath = this.adjustedTickDelay(10);
         if (this.currentGoal == BoatGoals.GO_TO_BOAT) {
            BlockPos local3_9_m6d87fa1e97a2bd88 = this.following.blockPosition().relative(this.following.getDirection().getOpposite());
            local3_9_m6d87fa1e97a2bd88 = local3_9_m6d87fa1e97a2bd88.offset(0, -1, 0);
            this.mob.getNavigation().moveTo(local3_9_m6d87fa1e97a2bd88.getX(), local3_9_m6d87fa1e97a2bd88.getY(), local3_9_m6d87fa1e97a2bd88.getZ(), 1.0);
            if (this.mob.distanceTo(this.following) < 4.0F) {
               this.timeToRecalcPath = 0;
               this.currentGoal = BoatGoals.GO_IN_BOAT_DIRECTION;
            }
         } else if (this.currentGoal == BoatGoals.GO_IN_BOAT_DIRECTION) {
            Direction local3_12_m6d87fa1e97a2bd88 = this.following.getMotionDirection();
            BlockPos local4_13_m6d87fa1e97a2bd88 = this.following.blockPosition().relative(local3_12_m6d87fa1e97a2bd88, 10);
            this.mob
               .getNavigation()
               .moveTo(local4_13_m6d87fa1e97a2bd88.getX(), local4_13_m6d87fa1e97a2bd88.getY() - 1, local4_13_m6d87fa1e97a2bd88.getZ(), 1.0);
            if (this.mob.distanceTo(this.following) > 12.0F) {
               this.timeToRecalcPath = 0;
               this.currentGoal = BoatGoals.GO_TO_BOAT;
            }
         }
      }
   }

   @Override
   public void stop() {
      this.following = null;
   }

   public FollowBoatGoal(PathfinderMob arg0_m5260cee56272d65f) {
      this.mob = arg0_m5260cee56272d65f;
   }

   @Override
   public boolean canContinueToUse() {
      return this.following != null && this.following.isPassenger() && (Mth.abs(this.following.xxa) > 0.0F || Mth.abs(this.following.zza) > 0.0F);
   }

   @Override
   public boolean canUse() {
      List<AbstractBoat> local1_1_md30662ff508e5612 = this.mob.level().getEntitiesOfClass(AbstractBoat.class, this.mob.getBoundingBox().inflate(5.0));
      boolean local2_2_md30662ff508e5612 = false;

      for (AbstractBoat local4_4_md30662ff508e5612 : local1_1_md30662ff508e5612) {
         Entity local5_5_md30662ff508e5612 = local4_4_md30662ff508e5612.getControllingPassenger();
         if (local5_5_md30662ff508e5612 instanceof Player
            && (Mth.abs(((Player)local5_5_md30662ff508e5612).xxa) > 0.0F || Mth.abs(((Player)local5_5_md30662ff508e5612).zza) > 0.0F)) {
            local2_2_md30662ff508e5612 = true;
            break;
         }
      }

      return this.following != null && (Mth.abs(this.following.xxa) > 0.0F || Mth.abs(this.following.zza) > 0.0F) || local2_2_md30662ff508e5612;
   }
}
