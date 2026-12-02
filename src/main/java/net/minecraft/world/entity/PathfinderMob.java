package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

public abstract class PathfinderMob extends Mob {
   protected static final float DEFAULT_WALK_TARGET_VALUE = 0.0F;

   public boolean isPathFinding() {
      return !this.getNavigation().isDone();
   }

   @Override
   public boolean checkSpawnRules(LevelAccessor arg0_mad732c6e33212280, EntitySpawnReason arg1_mad732c6e33212280) {
      return this.getWalkTargetValue(this.blockPosition(), arg0_mad732c6e33212280) >= 0.0F;
   }

   @Override
   public boolean handleLeashAtDistance(Entity arg0_m079fee0027c86b70, float arg1_m079fee0027c86b70) {
      this.restrictTo(arg0_m079fee0027c86b70.blockPosition(), 5);
      return true;
   }

   protected PathfinderMob(EntityType<? extends PathfinderMob> arg0_m441837fb1b608d62, Level arg1_m441837fb1b608d62) {
      super(arg0_m441837fb1b608d62, arg1_m441837fb1b608d62);
   }

   public boolean isPanicking() {
      if (this.brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)) {
         return this.brain.getMemory(MemoryModuleType.IS_PANICKING).isPresent();
      }

      for (WrappedGoal local2_3_m88a03aaa4c61a5c3 : this.goalSelector.getAvailableGoals()) {
         if (local2_3_m88a03aaa4c61a5c3.isRunning() && local2_3_m88a03aaa4c61a5c3.getGoal() instanceof PanicGoal) {
            return true;
         }
      }

      return false;
   }

   public float getWalkTargetValue(BlockPos arg0_m88b4a17b1feadc3d, LevelReader arg1_m88b4a17b1feadc3d) {
      return 0.0F;
   }

   protected double followLeashSpeed() {
      return 1.0;
   }

   public float getWalkTargetValue(BlockPos arg0_m149e02effc8dd5ba) {
      return this.getWalkTargetValue(arg0_m149e02effc8dd5ba, this.level());
   }

   @Override
   public void closeRangeLeashBehaviour(Entity arg0_m659108f99213aa9e) {
      super.closeRangeLeashBehaviour(arg0_m659108f99213aa9e);
      if (this.shouldStayCloseToLeashHolder() && !this.isPanicking()) {
         this.goalSelector.enableControlFlag(Goal.Flag.MOVE);
         float local2_1_m659108f99213aa9e = 2.0F;
         float local3_2_m659108f99213aa9e = this.distanceTo(arg0_m659108f99213aa9e);
         Vec3 local4_3_m659108f99213aa9e = new Vec3(
               arg0_m659108f99213aa9e.getX() - this.getX(), arg0_m659108f99213aa9e.getY() - this.getY(), arg0_m659108f99213aa9e.getZ() - this.getZ()
            )
            .normalize()
            .scale(Math.max(local3_2_m659108f99213aa9e - 2.0F, 0.0F));
         this.getNavigation()
            .moveTo(
               this.getX() + local4_3_m659108f99213aa9e.x,
               this.getY() + local4_3_m659108f99213aa9e.y,
               this.getZ() + local4_3_m659108f99213aa9e.z,
               this.followLeashSpeed()
            );
      }
   }

   protected boolean shouldStayCloseToLeashHolder() {
      return true;
   }
}
