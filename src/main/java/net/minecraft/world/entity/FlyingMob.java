package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class FlyingMob extends Mob {
   @Override
   public boolean onClimbable() {
      return false;
   }

   @Override
   public void travel(Vec3 arg0_m65bc27750bdee7ba) {
      if (this.isControlledByLocalInstance()) {
         if (this.isInWater()) {
            this.moveRelative(0.02F, arg0_m65bc27750bdee7ba);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
         } else if (this.isInLava()) {
            this.moveRelative(0.02F, arg0_m65bc27750bdee7ba);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
         } else {
            float local2_3_m65bc27750bdee7ba = 0.91F;
            if (this.onGround()) {
               local2_3_m65bc27750bdee7ba = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.91F;
            }

            float local3_5_m65bc27750bdee7ba = 0.16277137F / (local2_3_m65bc27750bdee7ba * local2_3_m65bc27750bdee7ba * local2_3_m65bc27750bdee7ba);
            local2_3_m65bc27750bdee7ba = 0.91F;
            if (this.onGround()) {
               local2_3_m65bc27750bdee7ba = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.91F;
            }

            this.moveRelative(this.onGround() ? 0.1F * local3_5_m65bc27750bdee7ba : 0.02F, arg0_m65bc27750bdee7ba);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(local2_3_m65bc27750bdee7ba));
         }
      }
   }

   protected FlyingMob(EntityType<? extends FlyingMob> arg0_m7cdb8a91970f4364, Level arg1_m7cdb8a91970f4364) {
      super(arg0_m7cdb8a91970f4364, arg1_m7cdb8a91970f4364);
   }

   @Override
   protected void checkFallDamage(
      double arg0_m955a8f7647bc5a07, boolean arg1_m955a8f7647bc5a07, BlockState arg2_m955a8f7647bc5a07, BlockPos arg3_m955a8f7647bc5a07
   ) {
   }
}
