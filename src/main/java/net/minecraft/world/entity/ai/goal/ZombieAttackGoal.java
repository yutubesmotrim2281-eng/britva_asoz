package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.monster.Zombie;

public class ZombieAttackGoal extends MeleeAttackGoal {
   private final Zombie zombie;
   private int raiseArmTicks;

   public ZombieAttackGoal(Zombie arg0_m4c335afb38568c59, double arg1_m4c335afb38568c59, boolean arg2_m4c335afb38568c59) {
      super(arg0_m4c335afb38568c59, arg1_m4c335afb38568c59, arg2_m4c335afb38568c59);
      this.zombie = arg0_m4c335afb38568c59;
   }

   @Override
   public void tick() {
      super.tick();
      this.raiseArmTicks++;
      if (this.raiseArmTicks >= 5 && this.getTicksUntilNextAttack() < this.getAttackInterval() / 2) {
         this.zombie.setAggressive(true);
      } else {
         this.zombie.setAggressive(false);
      }
   }

   @Override
   public void stop() {
      super.stop();
      this.zombie.setAggressive(false);
   }

   @Override
   public void start() {
      super.start();
      this.raiseArmTicks = 0;
   }
}
