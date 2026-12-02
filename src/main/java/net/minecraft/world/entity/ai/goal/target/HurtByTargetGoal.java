package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

public class HurtByTargetGoal extends TargetGoal {
   private static final TargetingConditions HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
   private static final int ALERT_RANGE_Y = 10;
   private boolean alertSameType;
   private int timestamp;
   private final Class<?>[] toIgnoreDamage;
   @Nullable
   private Class<?>[] toIgnoreAlert;

   protected void alertOther(Mob arg0_m2eaefe40d2804068, LivingEntity arg1_m2eaefe40d2804068) {
      arg0_m2eaefe40d2804068.setTarget(arg1_m2eaefe40d2804068);
   }

   protected void alertOthers() {
      double local1_1_m3721e8ca3d28b0e7 = this.getFollowDistance();
      AABB local3_2_m3721e8ca3d28b0e7 = AABB.unitCubeFromLowerCorner(this.mob.position()).inflate(local1_1_m3721e8ca3d28b0e7, 10.0, local1_1_m3721e8ca3d28b0e7);

      label56:
      for (Mob local6_6_m3721e8ca3d28b0e7 : this.mob.level().getEntitiesOfClass(this.mob.getClass(), local3_2_m3721e8ca3d28b0e7, EntitySelector.NO_SPECTATORS)) {
         if (this.mob != local6_6_m3721e8ca3d28b0e7
            && local6_6_m3721e8ca3d28b0e7.getTarget() == null
            && (!(this.mob instanceof TamableAnimal) || ((TamableAnimal)this.mob).getOwner() == ((TamableAnimal)local6_6_m3721e8ca3d28b0e7).getOwner())
            && !local6_6_m3721e8ca3d28b0e7.isAlliedTo(this.mob.getLastHurtByMob())) {
            if (this.toIgnoreAlert != null) {
               boolean local7_9_m3721e8ca3d28b0e7 = false;
               Class[] var8 = this.toIgnoreAlert;
               int var9 = var8.length;
               int var10 = 0;

               while (true) {
                  if (var10 < var9) {
                     Class<?> local11_11_m3721e8ca3d28b0e7 = var8[var10];
                     if (local6_6_m3721e8ca3d28b0e7.getClass() != local11_11_m3721e8ca3d28b0e7) {
                        var10++;
                        continue;
                     }

                     local7_9_m3721e8ca3d28b0e7 = true;
                  }

                  if (!local7_9_m3721e8ca3d28b0e7) {
                     break;
                  }
                  continue label56;
               }
            }

            this.alertOther(local6_6_m3721e8ca3d28b0e7, this.mob.getLastHurtByMob());
         }
      }
   }

   public HurtByTargetGoal setAlertOthers(Class<?>... arg0_ma23ea15decef4cd3) {
      this.alertSameType = true;
      this.toIgnoreAlert = arg0_ma23ea15decef4cd3;
      return this;
   }

   @Override
   public void start() {
      this.mob.setTarget(this.mob.getLastHurtByMob());
      this.targetMob = this.mob.getTarget();
      this.timestamp = this.mob.getLastHurtByMobTimestamp();
      this.unseenMemoryTicks = 300;
      if (this.alertSameType) {
         this.alertOthers();
      }

      super.start();
   }

   public HurtByTargetGoal(PathfinderMob arg0_me7353146ff216365, Class<?>... arg1_me7353146ff216365) {
      super(arg0_me7353146ff216365, true);
      this.toIgnoreDamage = arg1_me7353146ff216365;
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
   }

   @Override
   public boolean canUse() {
      int local1_1_m58476c650aa9daad = this.mob.getLastHurtByMobTimestamp();
      LivingEntity local2_2_m58476c650aa9daad = this.mob.getLastHurtByMob();
      if (local1_1_m58476c650aa9daad != this.timestamp && local2_2_m58476c650aa9daad != null) {
         if (local2_2_m58476c650aa9daad.getType() == EntityType.PLAYER && getServerLevel(this.mob).getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER)) {
            return false;
         }

         for (Class<?> local6_5_m58476c650aa9daad : this.toIgnoreDamage) {
            if (local6_5_m58476c650aa9daad.isAssignableFrom(local2_2_m58476c650aa9daad.getClass())) {
               return false;
            }
         }

         return this.canAttack(local2_2_m58476c650aa9daad, HURT_BY_TARGETING);
      } else {
         return false;
      }
   }
}
