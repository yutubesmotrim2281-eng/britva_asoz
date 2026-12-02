package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class RunAroundLikeCrazyGoal extends Goal {
   private final AbstractHorse horse;
   private final double speedModifier;
   private double posX;
   private double posY;
   private double posZ;

   @Override
   public boolean canUse() {
      if (!this.horse.isTamed() && this.horse.isVehicle()) {
         Vec3 local1_1_m2304717765360a73 = DefaultRandomPos.getPos(this.horse, 5, 4);
         if (local1_1_m2304717765360a73 == null) {
            return false;
         }

         this.posX = local1_1_m2304717765360a73.x;
         this.posY = local1_1_m2304717765360a73.y;
         this.posZ = local1_1_m2304717765360a73.z;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean canContinueToUse() {
      return !this.horse.isTamed() && !this.horse.getNavigation().isDone() && this.horse.isVehicle();
   }

   @Override
   public void start() {
      this.horse.getNavigation().moveTo(this.posX, this.posY, this.posZ, this.speedModifier);
   }

   public RunAroundLikeCrazyGoal(AbstractHorse arg0_ma44ef6776201b883, double arg1_ma44ef6776201b883) {
      this.horse = arg0_ma44ef6776201b883;
      this.speedModifier = arg1_ma44ef6776201b883;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public void tick() {
      if (!this.horse.isTamed() && this.horse.getRandom().nextInt(this.adjustedTickDelay(50)) == 0) {
         Entity local1_1_mbd1d638baa215ce3 = this.horse.getFirstPassenger();
         if (local1_1_mbd1d638baa215ce3 == null) {
            return;
         }

         if (local1_1_mbd1d638baa215ce3 instanceof Player local2_3_mbd1d638baa215ce3) {
            int local3_4_mbd1d638baa215ce3 = this.horse.getTemper();
            int local4_5_mbd1d638baa215ce3 = this.horse.getMaxTemper();
            if (local4_5_mbd1d638baa215ce3 > 0 && this.horse.getRandom().nextInt(local4_5_mbd1d638baa215ce3) < local3_4_mbd1d638baa215ce3) {
               this.horse.tameWithName(local2_3_mbd1d638baa215ce3);
               return;
            }

            this.horse.modifyTemper(5);
         }

         this.horse.ejectPassengers();
         this.horse.makeMad();
         this.horse.level().broadcastEntityEvent(this.horse, (byte)6);
      }
   }
}
