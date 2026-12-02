package net.minecraft.world.entity.ai.goal;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.ShoulderRidingEntity;

public class LandOnOwnersShoulderGoal extends Goal {
   private final ShoulderRidingEntity entity;
   private ServerPlayer owner;
   private boolean isSittingOnShoulder;

   @Override
   public boolean canUse() {
      ServerPlayer local1_1_m6f4b934f7799b1ac = (ServerPlayer)this.entity.getOwner();
      boolean local2_4_m6f4b934f7799b1ac = local1_1_m6f4b934f7799b1ac != null
         && !local1_1_m6f4b934f7799b1ac.isSpectator()
         && !local1_1_m6f4b934f7799b1ac.getAbilities().flying
         && !local1_1_m6f4b934f7799b1ac.isInWater()
         && !local1_1_m6f4b934f7799b1ac.isInPowderSnow;
      return !this.entity.isOrderedToSit() && local2_4_m6f4b934f7799b1ac && this.entity.canSitOnShoulder();
   }

   @Override
   public boolean isInterruptable() {
      return !this.isSittingOnShoulder;
   }

   public LandOnOwnersShoulderGoal(ShoulderRidingEntity arg0_m1bd63763a584935c) {
      this.entity = arg0_m1bd63763a584935c;
   }

   @Override
   public void tick() {
      if (!this.isSittingOnShoulder
         && !this.entity.isInSittingPose()
         && !this.entity.isLeashed()
         && this.entity.getBoundingBox().intersects(this.owner.getBoundingBox())) {
         this.isSittingOnShoulder = this.entity.setEntityOnShoulder(this.owner);
      }
   }

   @Override
   public void start() {
      this.owner = (ServerPlayer)this.entity.getOwner();
      this.isSittingOnShoulder = false;
   }
}
