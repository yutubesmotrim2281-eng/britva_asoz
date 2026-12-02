package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public class MoveTowardsTargetGoal extends Goal {
   private final PathfinderMob mob;
   @Nullable
   private LivingEntity target;
   private double wantedX;
   private double wantedY;
   private double wantedZ;
   private final double speedModifier;
   private final float within;

   public MoveTowardsTargetGoal(PathfinderMob arg0_m6b569a8a55ad5c05, double arg1_m6b569a8a55ad5c05, float arg2_m6b569a8a55ad5c05) {
      this.mob = arg0_m6b569a8a55ad5c05;
      this.speedModifier = arg1_m6b569a8a55ad5c05;
      this.within = arg2_m6b569a8a55ad5c05;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone() && this.target.isAlive() && this.target.distanceToSqr(this.mob) < this.within * this.within;
   }

   @Override
   public void stop() {
      this.target = null;
   }

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
   }

   @Override
   public boolean canUse() {
      this.target = this.mob.getTarget();
      if (this.target == null) {
         return false;
      }

      if (this.target.distanceToSqr(this.mob) > this.within * this.within) {
         return false;
      }

      Vec3 local1_3_md60ba87a8cee7691 = DefaultRandomPos.getPosTowards(this.mob, 16, 7, this.target.position(), (float) (Math.PI / 2));
      if (local1_3_md60ba87a8cee7691 == null) {
         return false;
      }

      this.wantedX = local1_3_md60ba87a8cee7691.x;
      this.wantedY = local1_3_md60ba87a8cee7691.y;
      this.wantedZ = local1_3_md60ba87a8cee7691.z;
      return true;
   }
}
