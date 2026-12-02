package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.LevelReader;

public class CatLieOnBedGoal extends MoveToBlockGoal {
   private final Cat cat;

   @Override
   public boolean canUse() {
      return this.cat.isTame() && !this.cat.isOrderedToSit() && !this.cat.isLying() && super.canUse();
   }

   public CatLieOnBedGoal(Cat arg0_m85d38593658f0526, double arg1_m85d38593658f0526, int arg2_m85d38593658f0526) {
      super(arg0_m85d38593658f0526, arg1_m85d38593658f0526, arg2_m85d38593658f0526, 6);
      this.cat = arg0_m85d38593658f0526;
      this.verticalSearchStart = -2;
      this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
   }

   @Override
   public void tick() {
      super.tick();
      this.cat.setInSittingPose(false);
      if (!this.isReachedTarget()) {
         this.cat.setLying(false);
      } else if (!this.cat.isLying()) {
         this.cat.setLying(true);
      }
   }

   @Override
   public void stop() {
      super.stop();
      this.cat.setLying(false);
   }

   @Override
   protected boolean isValidTarget(LevelReader arg0_md8e804660b39a587, BlockPos arg1_md8e804660b39a587) {
      return arg0_md8e804660b39a587.isEmptyBlock(arg1_md8e804660b39a587.above())
         && arg0_md8e804660b39a587.getBlockState(arg1_md8e804660b39a587).is(BlockTags.BEDS);
   }

   @Override
   public void start() {
      super.start();
      this.cat.setInSittingPose(false);
   }

   @Override
   protected int nextStartTick(PathfinderMob arg0_m785246dccdb9d26e) {
      return 40;
   }
}
