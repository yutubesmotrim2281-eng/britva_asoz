package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;

public abstract class AbstractDragonSittingPhase extends AbstractDragonPhaseInstance {
   public AbstractDragonSittingPhase(EnderDragon arg0_m96554fb0e6050a1b) {
      super(arg0_m96554fb0e6050a1b);
   }

   @Override
   public float onHurt(DamageSource arg0_mb58df0206a34556b, float arg1_mb58df0206a34556b) {
      if (!(arg0_mb58df0206a34556b.getDirectEntity() instanceof AbstractArrow) && !(arg0_mb58df0206a34556b.getDirectEntity() instanceof WindCharge)) {
         return super.onHurt(arg0_mb58df0206a34556b, arg1_mb58df0206a34556b);
      }

      arg0_mb58df0206a34556b.getDirectEntity().igniteForSeconds(1.0F);
      return 0.0F;
   }

   @Override
   public boolean isSitting() {
      return true;
   }
}
