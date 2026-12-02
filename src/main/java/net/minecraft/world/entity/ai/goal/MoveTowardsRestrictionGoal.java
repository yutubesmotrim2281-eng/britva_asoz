package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public class MoveTowardsRestrictionGoal extends Goal {
   private final PathfinderMob mob;
   private double wantedX;
   private double wantedY;
   private double wantedZ;
   private final double speedModifier;

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
   }

   public MoveTowardsRestrictionGoal(PathfinderMob arg0_mc3eeabbe39ae0ce6, double arg1_mc3eeabbe39ae0ce6) {
      this.mob = arg0_mc3eeabbe39ae0ce6;
      this.speedModifier = arg1_mc3eeabbe39ae0ce6;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public boolean canUse() {
      if (this.mob.isWithinRestriction()) {
         return false;
      }

      Vec3 local1_2_mdf79f8b64cca8b9a = DefaultRandomPos.getPosTowards(
         this.mob, 16, 7, Vec3.atBottomCenterOf(this.mob.getRestrictCenter()), (float) (Math.PI / 2)
      );
      if (local1_2_mdf79f8b64cca8b9a == null) {
         return false;
      }

      this.wantedX = local1_2_mdf79f8b64cca8b9a.x;
      this.wantedY = local1_2_mdf79f8b64cca8b9a.y;
      this.wantedZ = local1_2_mdf79f8b64cca8b9a.z;
      return true;
   }

   @Override
   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone();
   }
}
