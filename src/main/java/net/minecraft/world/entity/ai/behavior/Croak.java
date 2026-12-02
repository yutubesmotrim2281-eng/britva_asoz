package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.frog.Frog;

public class Croak extends Behavior<Frog> {
   private static final int CROAK_TICKS = 60;
   private static final int TIME_OUT_DURATION = 100;
   private int croakCounter;

   protected void start(ServerLevel arg0_m92b0cf9fe26257ba, Frog arg1_m92b0cf9fe26257ba, long arg2_m92b0cf9fe26257ba) {
      if (!arg1_m92b0cf9fe26257ba.isInLiquid()) {
         arg1_m92b0cf9fe26257ba.setPose(Pose.CROAKING);
         this.croakCounter = 0;
      }
   }

   public Croak() {
      super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), 100);
   }

   protected void tick(ServerLevel arg0_m1543d16f284c3e56, Frog arg1_m1543d16f284c3e56, long arg2_m1543d16f284c3e56) {
      this.croakCounter++;
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_mf130007813622168, Frog arg1_mf130007813622168) {
      return arg1_mf130007813622168.getPose() == Pose.STANDING;
   }

   protected void stop(ServerLevel arg0_md22a69be01201a89, Frog arg1_md22a69be01201a89, long arg2_md22a69be01201a89) {
      arg1_md22a69be01201a89.setPose(Pose.STANDING);
   }

   protected boolean canStillUse(ServerLevel arg0_m16dd91492d11e04d, Frog arg1_m16dd91492d11e04d, long arg2_m16dd91492d11e04d) {
      return this.croakCounter < 60;
   }
}
