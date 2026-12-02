package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

public class LookAtPlayerGoal extends Goal {
   public static final float DEFAULT_PROBABILITY = 0.02F;
   protected final Mob mob;
   @Nullable
   protected Entity lookAt;
   protected final float lookDistance;
   private int lookTime;
   protected final float probability;
   private final boolean onlyHorizontal;
   protected final Class<? extends LivingEntity> lookAtType;
   protected final TargetingConditions lookAtContext;

   @Override
   public void tick() {
      if (this.lookAt.isAlive()) {
         double local1_3_mef209bf98503b3ea = this.onlyHorizontal ? this.mob.getEyeY() : this.lookAt.getEyeY();
         this.mob.getLookControl().setLookAt(this.lookAt.getX(), local1_3_mef209bf98503b3ea, this.lookAt.getZ());
         this.lookTime--;
      }
   }

   @Override
   public boolean canContinueToUse() {
      if (!this.lookAt.isAlive()) {
         return false;
      } else {
         return this.mob.distanceToSqr(this.lookAt) > this.lookDistance * this.lookDistance ? false : this.lookTime > 0;
      }
   }

   public LookAtPlayerGoal(Mob arg0_mb227eae6aa350d2c, Class<? extends LivingEntity> arg1_mb227eae6aa350d2c, float arg2_mb227eae6aa350d2c) {
      this(arg0_mb227eae6aa350d2c, arg1_mb227eae6aa350d2c, arg2_mb227eae6aa350d2c, 0.02F);
   }

   @Override
   public void start() {
      this.lookTime = this.adjustedTickDelay(40 + this.mob.getRandom().nextInt(40));
   }

   @Override
   public boolean canUse() {
      if (this.mob.getRandom().nextFloat() >= this.probability) {
         return false;
      }

      if (this.mob.getTarget() != null) {
         this.lookAt = this.mob.getTarget();
      }

      ServerLevel local1_3_m5860b121053ff927 = getServerLevel(this.mob);
      if (this.lookAtType == Player.class) {
         this.lookAt = local1_3_m5860b121053ff927.getNearestPlayer(this.lookAtContext, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
      } else {
         this.lookAt = local1_3_m5860b121053ff927.getNearestEntity(
            this.mob
               .level()
               .getEntitiesOfClass(
                  this.lookAtType, this.mob.getBoundingBox().inflate(this.lookDistance, 3.0, this.lookDistance), arg0_m45a2655bf08f0f81 -> true
               ),
            this.lookAtContext,
            this.mob,
            this.mob.getX(),
            this.mob.getEyeY(),
            this.mob.getZ()
         );
      }

      return this.lookAt != null;
   }

   public LookAtPlayerGoal(
      Mob arg0_mb793bdffc79a620f, Class<? extends LivingEntity> arg1_mb793bdffc79a620f, float arg2_mb793bdffc79a620f, float arg3_mb793bdffc79a620f
   ) {
      this(arg0_mb793bdffc79a620f, arg1_mb793bdffc79a620f, arg2_mb793bdffc79a620f, arg3_mb793bdffc79a620f, false);
   }

   @Override
   public void stop() {
      this.lookAt = null;
   }

   public LookAtPlayerGoal(
      Mob arg0_m16488ea91c45385f,
      Class<? extends LivingEntity> arg1_m16488ea91c45385f,
      float arg2_m16488ea91c45385f,
      float arg3_m16488ea91c45385f,
      boolean arg4_m16488ea91c45385f
   ) {
      this.mob = arg0_m16488ea91c45385f;
      this.lookAtType = arg1_m16488ea91c45385f;
      this.lookDistance = arg2_m16488ea91c45385f;
      this.probability = arg3_m16488ea91c45385f;
      this.onlyHorizontal = arg4_m16488ea91c45385f;
      this.setFlags(EnumSet.of(Goal.Flag.LOOK));
      if (arg1_m16488ea91c45385f == Player.class) {
         Predicate<Entity> local6_1_m16488ea91c45385f = EntitySelector.notRiding(arg0_m16488ea91c45385f);
         this.lookAtContext = TargetingConditions.forNonCombat()
            .range(arg2_m16488ea91c45385f)
            .selector((arg1_mce1b4cb97103e0ca, arg2_mce1b4cb97103e0ca) -> local6_1_m16488ea91c45385f.test(arg1_mce1b4cb97103e0ca));
      } else {
         this.lookAtContext = TargetingConditions.forNonCombat().range(arg2_m16488ea91c45385f);
      }
   }
}
