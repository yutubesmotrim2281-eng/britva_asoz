package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;

public class RandomLookAroundGoal extends Goal {
   private final Mob mob;
   private double relX;
   private double relZ;
   private int lookTime;

   @Override
   public boolean canUse() {
      return this.mob.getRandom().nextFloat() < 0.02F;
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public boolean canContinueToUse() {
      return this.lookTime >= 0;
   }

   public RandomLookAroundGoal(Mob arg0_mae250ff2bb5b933d) {
      this.mob = arg0_mae250ff2bb5b933d;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   @Override
   public void start() {
      double local1_1_m6efb519b0193bec9 = (Math.PI * 2) * this.mob.getRandom().nextDouble();
      this.relX = Math.cos(local1_1_m6efb519b0193bec9);
      this.relZ = Math.sin(local1_1_m6efb519b0193bec9);
      this.lookTime = 20 + this.mob.getRandom().nextInt(20);
   }

   @Override
   public void tick() {
      this.lookTime--;
      this.mob.getLookControl().setLookAt(this.mob.getX() + this.relX, this.mob.getEyeY(), this.mob.getZ() + this.relZ);
   }
}
