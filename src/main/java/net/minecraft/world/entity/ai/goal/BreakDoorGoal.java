package net.minecraft.world.entity.ai.goal;

import java.util.function.Predicate;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;

public class BreakDoorGoal extends DoorInteractGoal {
   private static final int DEFAULT_DOOR_BREAK_TIME = 240;
   private final Predicate<Difficulty> validDifficulties;
   protected int breakTime;
   protected int lastBreakProgress = -1;
   protected int doorBreakTime = -1;

   private boolean isValidDifficulty(Difficulty arg0_m3e150bb6c733ad1f) {
      return this.validDifficulties.test(arg0_m3e150bb6c733ad1f);
   }

   @Override
   public boolean canUse() {
      if (!super.canUse()) {
         return false;
      } else {
         return !getServerLevel(this.mob).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
            ? false
            : this.isValidDifficulty(this.mob.level().getDifficulty()) && !this.isOpen();
      }
   }

   public BreakDoorGoal(Mob arg0_m7d69ab1db0f31810, Predicate<Difficulty> arg1_m7d69ab1db0f31810) {
      super(arg0_m7d69ab1db0f31810);
      this.validDifficulties = arg1_m7d69ab1db0f31810;
   }

   @Override
   public void stop() {
      super.stop();
      this.mob.level().destroyBlockProgress(this.mob.getId(), this.doorPos, -1);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.mob.getRandom().nextInt(20) == 0) {
         this.mob.level().levelEvent(1019, this.doorPos, 0);
         if (!this.mob.swinging) {
            this.mob.swing(this.mob.getUsedItemHand());
         }
      }

      this.breakTime++;
      int local1_2_mf1da7b694397de08 = (int)((float)this.breakTime / this.getDoorBreakTime() * 10.0F);
      if (local1_2_mf1da7b694397de08 != this.lastBreakProgress) {
         this.mob.level().destroyBlockProgress(this.mob.getId(), this.doorPos, local1_2_mf1da7b694397de08);
         this.lastBreakProgress = local1_2_mf1da7b694397de08;
      }

      if (this.breakTime == this.getDoorBreakTime() && this.isValidDifficulty(this.mob.level().getDifficulty())) {
         this.mob.level().removeBlock(this.doorPos, false);
         this.mob.level().levelEvent(1021, this.doorPos, 0);
         this.mob.level().levelEvent(2001, this.doorPos, Block.getId(this.mob.level().getBlockState(this.doorPos)));
      }
   }

   @Override
   public boolean canContinueToUse() {
      return this.breakTime <= this.getDoorBreakTime()
         && !this.isOpen()
         && this.doorPos.closerToCenterThan(this.mob.position(), 2.0)
         && this.isValidDifficulty(this.mob.level().getDifficulty());
   }

   @Override
   public void start() {
      super.start();
      this.breakTime = 0;
   }

   protected int getDoorBreakTime() {
      return Math.max(240, this.doorBreakTime);
   }

   public BreakDoorGoal(Mob arg0_mc9a422141805ff32, int arg1_mc9a422141805ff32, Predicate<Difficulty> arg2_mc9a422141805ff32) {
      this(arg0_mc9a422141805ff32, arg2_mc9a422141805ff32);
      this.doorBreakTime = arg1_mc9a422141805ff32;
   }
}
