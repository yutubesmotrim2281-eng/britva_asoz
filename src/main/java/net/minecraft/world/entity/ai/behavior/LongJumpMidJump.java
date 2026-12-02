package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class LongJumpMidJump extends Behavior<Mob> {
   public static final int TIME_OUT_DURATION = 100;
   private final UniformInt timeBetweenLongJumps;
   private final SoundEvent landingSound;

   protected boolean canStillUse(ServerLevel arg0_m7fe2bc7561d7a01d, Mob arg1_m7fe2bc7561d7a01d, long arg2_m7fe2bc7561d7a01d) {
      return !arg1_m7fe2bc7561d7a01d.onGround();
   }

   protected void start(ServerLevel arg0_m015dca43e695ddd1, Mob arg1_m015dca43e695ddd1, long arg2_m015dca43e695ddd1) {
      arg1_m015dca43e695ddd1.setDiscardFriction(true);
      arg1_m015dca43e695ddd1.setPose(Pose.LONG_JUMPING);
   }

   protected void stop(ServerLevel arg0_m905ca73f8f203aff, Mob arg1_m905ca73f8f203aff, long arg2_m905ca73f8f203aff) {
      if (arg1_m905ca73f8f203aff.onGround()) {
         arg1_m905ca73f8f203aff.setDeltaMovement(arg1_m905ca73f8f203aff.getDeltaMovement().multiply(0.1F, 1.0, 0.1F));
         arg0_m905ca73f8f203aff.playSound(null, arg1_m905ca73f8f203aff, this.landingSound, SoundSource.NEUTRAL, 2.0F, 1.0F);
      }

      arg1_m905ca73f8f203aff.setDiscardFriction(false);
      arg1_m905ca73f8f203aff.setPose(Pose.STANDING);
      arg1_m905ca73f8f203aff.getBrain().eraseMemory(MemoryModuleType.LONG_JUMP_MID_JUMP);
      arg1_m905ca73f8f203aff.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(arg0_m905ca73f8f203aff.random));
   }

   public LongJumpMidJump(UniformInt arg0_m89bdbb9d9cfbdf5e, SoundEvent arg1_m89bdbb9d9cfbdf5e) {
      super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_PRESENT), 100);
      this.timeBetweenLongJumps = arg0_m89bdbb9d9cfbdf5e;
      this.landingSound = arg1_m89bdbb9d9cfbdf5e;
   }
}
