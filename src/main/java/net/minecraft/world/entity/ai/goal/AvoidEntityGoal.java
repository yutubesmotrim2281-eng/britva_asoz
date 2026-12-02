package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class AvoidEntityGoal<T extends LivingEntity> extends Goal {
   protected final PathfinderMob mob;
   private final double walkSpeedModifier;
   private final double sprintSpeedModifier;
   @Nullable
   protected T toAvoid;
   protected final float maxDist;
   @Nullable
   protected Path path;
   protected final PathNavigation pathNav;
   protected final Class<T> avoidClass;
   protected final Predicate<LivingEntity> avoidPredicate;
   protected final Predicate<LivingEntity> predicateOnAvoidEntity;
   private final TargetingConditions avoidEntityTargeting;

   @Override
   public void stop() {
      this.toAvoid = null;
   }

   public AvoidEntityGoal(
      PathfinderMob arg0_mcd36b82ce6ffe839,
      Class<T> arg1_mcd36b82ce6ffe839,
      float arg2_mcd36b82ce6ffe839,
      double arg3_mcd36b82ce6ffe839,
      double arg4_mcd36b82ce6ffe839
   ) {
      this(
         arg0_mcd36b82ce6ffe839,
         arg1_mcd36b82ce6ffe839,
         arg0_m0300f21aa73b0426 -> true,
         arg2_mcd36b82ce6ffe839,
         arg3_mcd36b82ce6ffe839,
         arg4_mcd36b82ce6ffe839,
         EntitySelector.NO_CREATIVE_OR_SPECTATOR::test
      );
   }

   @Override
   public boolean canUse() {
      this.toAvoid = getServerLevel(this.mob)
         .getNearestEntity(
            this.mob
               .level()
               .getEntitiesOfClass(this.avoidClass, this.mob.getBoundingBox().inflate(this.maxDist, 3.0, this.maxDist), arg0_m779bc6a7600334b3 -> true),
            this.avoidEntityTargeting,
            this.mob,
            this.mob.getX(),
            this.mob.getY(),
            this.mob.getZ()
         );
      if (this.toAvoid == null) {
         return false;
      }

      Vec3 local1_2_m084caa7701c29ffc = DefaultRandomPos.getPosAway(this.mob, 16, 7, this.toAvoid.position());
      if (local1_2_m084caa7701c29ffc == null) {
         return false;
      }

      if (this.toAvoid.distanceToSqr(local1_2_m084caa7701c29ffc.x, local1_2_m084caa7701c29ffc.y, local1_2_m084caa7701c29ffc.z)
         < this.toAvoid.distanceToSqr(this.mob)) {
         return false;
      }

      this.path = this.pathNav.createPath(local1_2_m084caa7701c29ffc.x, local1_2_m084caa7701c29ffc.y, local1_2_m084caa7701c29ffc.z, 0);
      return this.path != null;
   }

   @Override
   public boolean canContinueToUse() {
      return !this.pathNav.isDone();
   }

   @Override
   public void start() {
      this.pathNav.moveTo(this.path, this.walkSpeedModifier);
   }

   @Override
   public void tick() {
      if (this.mob.distanceToSqr(this.toAvoid) < 49.0) {
         this.mob.getNavigation().setSpeedModifier(this.sprintSpeedModifier);
      } else {
         this.mob.getNavigation().setSpeedModifier(this.walkSpeedModifier);
      }
   }

   public AvoidEntityGoal(
      PathfinderMob arg0_m9d324f894dadc9b0,
      Class<T> arg1_m9d324f894dadc9b0,
      float arg2_m9d324f894dadc9b0,
      double arg3_m9d324f894dadc9b0,
      double arg4_m9d324f894dadc9b0,
      Predicate<LivingEntity> arg5_m9d324f894dadc9b0
   ) {
      this(
         arg0_m9d324f894dadc9b0,
         arg1_m9d324f894dadc9b0,
         arg0_mf93c441f3868233c -> true,
         arg2_m9d324f894dadc9b0,
         arg3_m9d324f894dadc9b0,
         arg4_m9d324f894dadc9b0,
         arg5_m9d324f894dadc9b0
      );
   }

   public AvoidEntityGoal(
      PathfinderMob arg0_m6e3de5671440c625,
      Class<T> arg1_m6e3de5671440c625,
      Predicate<LivingEntity> arg2_m6e3de5671440c625,
      float arg3_m6e3de5671440c625,
      double arg4_m6e3de5671440c625,
      double arg5_m6e3de5671440c625,
      Predicate<LivingEntity> arg6_m6e3de5671440c625
   ) {
      this.mob = arg0_m6e3de5671440c625;
      this.avoidClass = arg1_m6e3de5671440c625;
      this.avoidPredicate = arg2_m6e3de5671440c625;
      this.maxDist = arg3_m6e3de5671440c625;
      this.walkSpeedModifier = arg4_m6e3de5671440c625;
      this.sprintSpeedModifier = arg5_m6e3de5671440c625;
      this.predicateOnAvoidEntity = arg6_m6e3de5671440c625;
      this.pathNav = arg0_m6e3de5671440c625.getNavigation();
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      this.avoidEntityTargeting = TargetingConditions.forCombat()
         .range(arg3_m6e3de5671440c625)
         .selector(
            (arg2_mc2315aa4de242fed, arg3_mc2315aa4de242fed) -> arg6_m6e3de5671440c625.test(arg2_mc2315aa4de242fed)
               && arg2_m6e3de5671440c625.test(arg2_mc2315aa4de242fed)
         );
   }
}
