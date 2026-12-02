package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FleeSunGoal extends Goal {
   protected final PathfinderMob mob;
   private double wantedX;
   private double wantedY;
   private double wantedZ;
   private final double speedModifier;
   private final Level level;

   public FleeSunGoal(PathfinderMob arg0_m950948f3924d7fed, double arg1_m950948f3924d7fed) {
      this.mob = arg0_m950948f3924d7fed;
      this.speedModifier = arg1_m950948f3924d7fed;
      this.level = arg0_m950948f3924d7fed.level();
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   protected boolean setWantedPos() {
      Vec3 local1_1_ma1cae9100ec51020 = this.getHidePos();
      if (local1_1_ma1cae9100ec51020 == null) {
         return false;
      }

      this.wantedX = local1_1_ma1cae9100ec51020.x;
      this.wantedY = local1_1_ma1cae9100ec51020.y;
      this.wantedZ = local1_1_ma1cae9100ec51020.z;
      return true;
   }

   @Override
   public boolean canUse() {
      if (this.mob.getTarget() != null) {
         return false;
      } else if (!this.level.isDay()) {
         return false;
      } else if (!this.mob.isOnFire()) {
         return false;
      } else if (!this.level.canSeeSky(this.mob.blockPosition())) {
         return false;
      } else {
         return !this.mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty() ? false : this.setWantedPos();
      }
   }

   @Override
   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone();
   }

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
   }

   @Nullable
   protected Vec3 getHidePos() {
      RandomSource local1_1_mdb97bf1955a7984d = this.mob.getRandom();
      BlockPos local2_2_mdb97bf1955a7984d = this.mob.blockPosition();

      for (int local3_3_mdb97bf1955a7984d = 0; local3_3_mdb97bf1955a7984d < 10; local3_3_mdb97bf1955a7984d++) {
         BlockPos local4_4_mdb97bf1955a7984d = local2_2_mdb97bf1955a7984d.offset(
            local1_1_mdb97bf1955a7984d.nextInt(20) - 10, local1_1_mdb97bf1955a7984d.nextInt(6) - 3, local1_1_mdb97bf1955a7984d.nextInt(20) - 10
         );
         if (!this.level.canSeeSky(local4_4_mdb97bf1955a7984d) && this.mob.getWalkTargetValue(local4_4_mdb97bf1955a7984d) < 0.0F) {
            return Vec3.atBottomCenterOf(local4_4_mdb97bf1955a7984d);
         }
      }

      return null;
   }
}
