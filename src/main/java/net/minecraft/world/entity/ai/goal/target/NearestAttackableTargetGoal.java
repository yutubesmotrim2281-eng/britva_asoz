package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class NearestAttackableTargetGoal<T extends LivingEntity> extends TargetGoal {
   private static final int DEFAULT_RANDOM_INTERVAL = 10;
   protected final Class<T> targetType;
   protected final int randomInterval;
   @Nullable
   protected LivingEntity target;
   protected TargetingConditions targetConditions;

   public NearestAttackableTargetGoal(
      Mob arg0_m7e77141b6675ee4b, Class<T> arg1_m7e77141b6675ee4b, boolean arg2_m7e77141b6675ee4b, TargetingConditions.Selector arg3_m7e77141b6675ee4b
   ) {
      this(arg0_m7e77141b6675ee4b, arg1_m7e77141b6675ee4b, 10, arg2_m7e77141b6675ee4b, false, arg3_m7e77141b6675ee4b);
   }

   @Override
   public boolean canUse() {
      if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
         return false;
      }

      this.findTarget();
      return this.target != null;
   }

   protected AABB getTargetSearchArea(double arg0_m3b123f75155e0e43) {
      return this.mob.getBoundingBox().inflate(arg0_m3b123f75155e0e43, arg0_m3b123f75155e0e43, arg0_m3b123f75155e0e43);
   }

   public void setTarget(@Nullable LivingEntity arg0_m52ede503efa38499) {
      this.target = arg0_m52ede503efa38499;
   }

   public NearestAttackableTargetGoal(
      Mob arg0_mf2296ecb7f22c95d,
      Class<T> arg1_mf2296ecb7f22c95d,
      int arg2_mf2296ecb7f22c95d,
      boolean arg3_mf2296ecb7f22c95d,
      boolean arg4_mf2296ecb7f22c95d,
      @Nullable TargetingConditions.Selector arg5_mf2296ecb7f22c95d
   ) {
      super(arg0_mf2296ecb7f22c95d, arg3_mf2296ecb7f22c95d, arg4_mf2296ecb7f22c95d);
      this.targetType = arg1_mf2296ecb7f22c95d;
      this.randomInterval = reducedTickDelay(arg2_mf2296ecb7f22c95d);
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
      this.targetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).selector(arg5_mf2296ecb7f22c95d);
   }

   protected void findTarget() {
      ServerLevel local1_1_m79b2957e50136009 = getServerLevel(this.mob);
      if (this.targetType != Player.class && this.targetType != ServerPlayer.class) {
         this.target = local1_1_m79b2957e50136009.getNearestEntity(
            this.mob.level().getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), arg0_ma2262e75c8e9c048 -> true),
            this.getTargetConditions(),
            this.mob,
            this.mob.getX(),
            this.mob.getEyeY(),
            this.mob.getZ()
         );
      } else {
         this.target = local1_1_m79b2957e50136009.getNearestPlayer(this.getTargetConditions(), this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
      }
   }

   public NearestAttackableTargetGoal(Mob arg0_m0d5f8d32a8ac71ab, Class<T> arg1_m0d5f8d32a8ac71ab, boolean arg2_m0d5f8d32a8ac71ab) {
      this(arg0_m0d5f8d32a8ac71ab, arg1_m0d5f8d32a8ac71ab, 10, arg2_m0d5f8d32a8ac71ab, false, null);
   }

   public NearestAttackableTargetGoal(
      Mob arg0_m2f5e0e1a87583647, Class<T> arg1_m2f5e0e1a87583647, boolean arg2_m2f5e0e1a87583647, boolean arg3_m2f5e0e1a87583647
   ) {
      this(arg0_m2f5e0e1a87583647, arg1_m2f5e0e1a87583647, 10, arg2_m2f5e0e1a87583647, arg3_m2f5e0e1a87583647, null);
   }

   @Override
   public void start() {
      this.mob.setTarget(this.target);
      super.start();
   }

   private TargetingConditions getTargetConditions() {
      return this.targetConditions.range(this.getFollowDistance());
   }
}
