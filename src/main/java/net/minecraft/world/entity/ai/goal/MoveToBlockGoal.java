package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.LevelReader;

public abstract class MoveToBlockGoal extends Goal {
   private static final int GIVE_UP_TICKS = 1200;
   private static final int STAY_TICKS = 1200;
   private static final int INTERVAL_TICKS = 200;
   protected final PathfinderMob mob;
   public final double speedModifier;
   protected int nextStartTick;
   protected int tryTicks;
   private int maxStayTicks;
   protected BlockPos blockPos = BlockPos.ZERO;
   private boolean reachedTarget;
   private final int searchRange;
   private final int verticalSearchRange;
   protected int verticalSearchStart;

   protected boolean findNearestBlock() {
      int local1_1_mcc7060e8bd523f4f = this.searchRange;
      int local2_2_mcc7060e8bd523f4f = this.verticalSearchRange;
      BlockPos local3_3_mcc7060e8bd523f4f = this.mob.blockPosition();
      BlockPos.MutableBlockPos local4_4_mcc7060e8bd523f4f = new BlockPos.MutableBlockPos();

      for (int local5_5_mcc7060e8bd523f4f = this.verticalSearchStart;
         local5_5_mcc7060e8bd523f4f <= local2_2_mcc7060e8bd523f4f;
         local5_5_mcc7060e8bd523f4f = local5_5_mcc7060e8bd523f4f > 0 ? -local5_5_mcc7060e8bd523f4f : 1 - local5_5_mcc7060e8bd523f4f
      ) {
         for (int local6_6_mcc7060e8bd523f4f = 0; local6_6_mcc7060e8bd523f4f < local1_1_mcc7060e8bd523f4f; local6_6_mcc7060e8bd523f4f++) {
            for (int local7_7_mcc7060e8bd523f4f = 0;
               local7_7_mcc7060e8bd523f4f <= local6_6_mcc7060e8bd523f4f;
               local7_7_mcc7060e8bd523f4f = local7_7_mcc7060e8bd523f4f > 0 ? -local7_7_mcc7060e8bd523f4f : 1 - local7_7_mcc7060e8bd523f4f
            ) {
               for (int local8_10_mcc7060e8bd523f4f = local7_7_mcc7060e8bd523f4f < local6_6_mcc7060e8bd523f4f
                        && local7_7_mcc7060e8bd523f4f > -local6_6_mcc7060e8bd523f4f
                     ? local6_6_mcc7060e8bd523f4f
                     : 0;
                  local8_10_mcc7060e8bd523f4f <= local6_6_mcc7060e8bd523f4f;
                  local8_10_mcc7060e8bd523f4f = local8_10_mcc7060e8bd523f4f > 0 ? -local8_10_mcc7060e8bd523f4f : 1 - local8_10_mcc7060e8bd523f4f
               ) {
                  local4_4_mcc7060e8bd523f4f.setWithOffset(
                     local3_3_mcc7060e8bd523f4f, local7_7_mcc7060e8bd523f4f, local5_5_mcc7060e8bd523f4f - 1, local8_10_mcc7060e8bd523f4f
                  );
                  if (this.mob.isWithinRestriction(local4_4_mcc7060e8bd523f4f) && this.isValidTarget(this.mob.level(), local4_4_mcc7060e8bd523f4f)) {
                     this.blockPos = local4_4_mcc7060e8bd523f4f;
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public MoveToBlockGoal(PathfinderMob arg0_m5e551cc5c625e867, double arg1_m5e551cc5c625e867, int arg2_m5e551cc5c625e867, int arg3_m5e551cc5c625e867) {
      this.mob = arg0_m5e551cc5c625e867;
      this.speedModifier = arg1_m5e551cc5c625e867;
      this.searchRange = arg2_m5e551cc5c625e867;
      this.verticalSearchStart = 0;
      this.verticalSearchRange = arg3_m5e551cc5c625e867;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
   }

   @Override
   public void start() {
      this.moveMobToBlock();
      this.tryTicks = 0;
      this.maxStayTicks = this.mob.getRandom().nextInt(this.mob.getRandom().nextInt(1200) + 1200) + 1200;
   }

   @Override
   public boolean canUse() {
      if (this.nextStartTick > 0) {
         this.nextStartTick--;
         return false;
      } else {
         this.nextStartTick = this.nextStartTick(this.mob);
         return this.findNearestBlock();
      }
   }

   @Override
   public boolean canContinueToUse() {
      return this.tryTicks >= -this.maxStayTicks && this.tryTicks <= 1200 && this.isValidTarget(this.mob.level(), this.blockPos);
   }

   protected void moveMobToBlock() {
      this.mob.getNavigation().moveTo(this.blockPos.getX() + 0.5, this.blockPos.getY() + 1, this.blockPos.getZ() + 0.5, this.speedModifier);
   }

   @Override
   public void tick() {
      BlockPos local1_1_mcaf5d84d5f85ed9a = this.getMoveToTarget();
      if (!local1_1_mcaf5d84d5f85ed9a.closerToCenterThan(this.mob.position(), this.acceptedDistance())) {
         this.reachedTarget = false;
         this.tryTicks++;
         if (this.shouldRecalculatePath()) {
            this.mob
               .getNavigation()
               .moveTo(local1_1_mcaf5d84d5f85ed9a.getX() + 0.5, local1_1_mcaf5d84d5f85ed9a.getY(), local1_1_mcaf5d84d5f85ed9a.getZ() + 0.5, this.speedModifier);
         }
      } else {
         this.reachedTarget = true;
         this.tryTicks--;
      }
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public MoveToBlockGoal(PathfinderMob arg0_m9156821d51c811a4, double arg1_m9156821d51c811a4, int arg2_m9156821d51c811a4) {
      this(arg0_m9156821d51c811a4, arg1_m9156821d51c811a4, arg2_m9156821d51c811a4, 1);
   }

   protected abstract boolean isValidTarget(LevelReader var1, BlockPos var2);

   protected BlockPos getMoveToTarget() {
      return this.blockPos.above();
   }

   protected boolean isReachedTarget() {
      return this.reachedTarget;
   }

   public boolean shouldRecalculatePath() {
      return this.tryTicks % 40 == 0;
   }

   protected int nextStartTick(PathfinderMob arg0_m01a016af8ff8af5e) {
      return reducedTickDelay(200 + arg0_m01a016af8ff8af5e.getRandom().nextInt(200));
   }

   public double acceptedDistance() {
      return 1.0;
   }
}
