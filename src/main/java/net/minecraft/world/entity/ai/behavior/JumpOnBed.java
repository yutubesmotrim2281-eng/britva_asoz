package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class JumpOnBed extends Behavior<Mob> {
   private static final int MAX_TIME_TO_REACH_BED = 100;
   private static final int MIN_JUMPS = 3;
   private static final int MAX_JUMPS = 6;
   private static final int COOLDOWN_BETWEEN_JUMPS = 5;
   private final float speedModifier;
   @Nullable
   private BlockPos targetBed;
   private int remainingTimeToReachBed;
   private int remainingJumps;
   private int remainingCooldownUntilNextJump;

   private boolean tiredOfWalking(ServerLevel arg0_m4532bbb3d09073ad, Mob arg1_m4532bbb3d09073ad) {
      return !this.onOrOverBed(arg0_m4532bbb3d09073ad, arg1_m4532bbb3d09073ad) && this.remainingTimeToReachBed <= 0;
   }

   protected void stop(ServerLevel arg0_m7e1a4947c291351d, Mob arg1_m7e1a4947c291351d, long arg2_m7e1a4947c291351d) {
      super.stop(arg0_m7e1a4947c291351d, arg1_m7e1a4947c291351d, arg2_m7e1a4947c291351d);
      this.targetBed = null;
      this.remainingTimeToReachBed = 0;
      this.remainingJumps = 0;
      this.remainingCooldownUntilNextJump = 0;
   }

   private Optional<BlockPos> getNearestBed(Mob arg0_m6eb42b6345512473) {
      return arg0_m6eb42b6345512473.getBrain().getMemory(MemoryModuleType.NEAREST_BED);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m10a60e1e3f3133aa, Mob arg1_m10a60e1e3f3133aa) {
      return arg1_m10a60e1e3f3133aa.isBaby() && this.nearBed(arg0_m10a60e1e3f3133aa, arg1_m10a60e1e3f3133aa);
   }

   private void startWalkingTowardsBed(Mob arg0_ma5717dc4a361d102, BlockPos arg1_ma5717dc4a361d102) {
      arg0_ma5717dc4a361d102.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(arg1_ma5717dc4a361d102, this.speedModifier, 0));
   }

   protected void start(ServerLevel arg0_mba8b196c3a4eea41, Mob arg1_mba8b196c3a4eea41, long arg2_mba8b196c3a4eea41) {
      super.start(arg0_mba8b196c3a4eea41, arg1_mba8b196c3a4eea41, arg2_mba8b196c3a4eea41);
      this.getNearestBed(arg1_mba8b196c3a4eea41).ifPresent(arg2_mcd4e32e514e4aa59 -> {
         this.targetBed = arg2_mcd4e32e514e4aa59;
         this.remainingTimeToReachBed = 100;
         this.remainingJumps = 3 + arg0_mba8b196c3a4eea41.random.nextInt(4);
         this.remainingCooldownUntilNextJump = 0;
         this.startWalkingTowardsBed(arg1_mba8b196c3a4eea41, arg2_mcd4e32e514e4aa59);
      });
   }

   public JumpOnBed(float arg0_m3a7ea4359cd240ec) {
      super(ImmutableMap.of(MemoryModuleType.NEAREST_BED, MemoryStatus.VALUE_PRESENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
      this.speedModifier = arg0_m3a7ea4359cd240ec;
   }

   private boolean onOrOverBed(ServerLevel arg0_m243cd8d55a9ec785, Mob arg1_m243cd8d55a9ec785) {
      BlockPos local3_1_m243cd8d55a9ec785 = arg1_m243cd8d55a9ec785.blockPosition();
      BlockPos local4_2_m243cd8d55a9ec785 = local3_1_m243cd8d55a9ec785.below();
      return this.isBed(arg0_m243cd8d55a9ec785, local3_1_m243cd8d55a9ec785) || this.isBed(arg0_m243cd8d55a9ec785, local4_2_m243cd8d55a9ec785);
   }

   @Override
   protected boolean timedOut(long arg0_mb1425af222f2c661) {
      return false;
   }

   protected void tick(ServerLevel arg0_m20301df3bdb96ff4, Mob arg1_m20301df3bdb96ff4, long arg2_m20301df3bdb96ff4) {
      if (!this.onOrOverBed(arg0_m20301df3bdb96ff4, arg1_m20301df3bdb96ff4)) {
         this.remainingTimeToReachBed--;
      } else if (this.remainingCooldownUntilNextJump > 0) {
         this.remainingCooldownUntilNextJump--;
      } else if (this.onBedSurface(arg0_m20301df3bdb96ff4, arg1_m20301df3bdb96ff4)) {
         arg1_m20301df3bdb96ff4.getJumpControl().jump();
         this.remainingJumps--;
         this.remainingCooldownUntilNextJump = 5;
      }
   }

   protected boolean canStillUse(ServerLevel arg0_m0c1cd525f604e4f4, Mob arg1_m0c1cd525f604e4f4, long arg2_m0c1cd525f604e4f4) {
      return arg1_m0c1cd525f604e4f4.isBaby()
         && this.targetBed != null
         && this.isBed(arg0_m0c1cd525f604e4f4, this.targetBed)
         && !this.tiredOfWalking(arg0_m0c1cd525f604e4f4, arg1_m0c1cd525f604e4f4)
         && !this.tiredOfJumping(arg0_m0c1cd525f604e4f4, arg1_m0c1cd525f604e4f4);
   }

   private boolean tiredOfJumping(ServerLevel arg0_m57da63a8cc977efb, Mob arg1_m57da63a8cc977efb) {
      return this.onOrOverBed(arg0_m57da63a8cc977efb, arg1_m57da63a8cc977efb) && this.remainingJumps <= 0;
   }

   private boolean isBed(ServerLevel arg0_m8e8cd106a87a65d8, BlockPos arg1_m8e8cd106a87a65d8) {
      return arg0_m8e8cd106a87a65d8.getBlockState(arg1_m8e8cd106a87a65d8).is(BlockTags.BEDS);
   }

   private boolean onBedSurface(ServerLevel arg0_mcea2c576180ba941, Mob arg1_mcea2c576180ba941) {
      return this.isBed(arg0_mcea2c576180ba941, arg1_mcea2c576180ba941.blockPosition());
   }

   private boolean nearBed(ServerLevel arg0_mf1b8d38371b5413f, Mob arg1_mf1b8d38371b5413f) {
      return this.onOrOverBed(arg0_mf1b8d38371b5413f, arg1_mf1b8d38371b5413f) || this.getNearestBed(arg1_mf1b8d38371b5413f).isPresent();
   }
}
