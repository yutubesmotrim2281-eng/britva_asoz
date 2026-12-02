package net.minecraft.world.entity.animal.frog;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class ShootTongue extends Behavior<Frog> {
   public static final int TIME_OUT_DURATION = 100;
   public static final int CATCH_ANIMATION_DURATION = 6;
   public static final int TONGUE_ANIMATION_DURATION = 10;
   private static final float EATING_DISTANCE = 1.75F;
   private static final float EATING_MOVEMENT_FACTOR = 0.75F;
   public static final int UNREACHABLE_TONGUE_TARGETS_COOLDOWN_DURATION = 100;
   public static final int MAX_UNREACHBLE_TONGUE_TARGETS_IN_MEMORY = 5;
   private int eatAnimationTimer;
   private int calculatePathCounter;
   private final SoundEvent tongueSound;
   private final SoundEvent eatSound;
   private Vec3 itemSpawnPos;
   private ShootTongue.State state = ShootTongue.State.DONE;

   protected void stop(ServerLevel arg0_m83a33b5ced2ab2ca, Frog arg1_m83a33b5ced2ab2ca, long arg2_m83a33b5ced2ab2ca) {
      arg1_m83a33b5ced2ab2ca.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
      arg1_m83a33b5ced2ab2ca.eraseTongueTarget();
      arg1_m83a33b5ced2ab2ca.setPose(Pose.STANDING);
   }

   public ShootTongue(SoundEvent arg0_m44bacb0946a4127f, SoundEvent arg1_m44bacb0946a4127f) {
      super(
         ImmutableMap.of(
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.IS_PANICKING,
            MemoryStatus.VALUE_ABSENT
         ),
         100
      );
      this.tongueSound = arg0_m44bacb0946a4127f;
      this.eatSound = arg1_m44bacb0946a4127f;
   }

   protected void tick(ServerLevel arg0_mb9f6fea6baefe76e, Frog arg1_mb9f6fea6baefe76e, long arg2_mb9f6fea6baefe76e) {
      LivingEntity local5_1_mb9f6fea6baefe76e = arg1_mb9f6fea6baefe76e.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
      arg1_mb9f6fea6baefe76e.setTongueTarget(local5_1_mb9f6fea6baefe76e);
      switch (this.state) {
         case MOVE_TO_TARGET:
            if (local5_1_mb9f6fea6baefe76e.distanceTo(arg1_mb9f6fea6baefe76e) < 1.75F) {
               arg0_mb9f6fea6baefe76e.playSound(null, arg1_mb9f6fea6baefe76e, this.tongueSound, SoundSource.NEUTRAL, 2.0F, 1.0F);
               arg1_mb9f6fea6baefe76e.setPose(Pose.USING_TONGUE);
               local5_1_mb9f6fea6baefe76e.setDeltaMovement(
                  local5_1_mb9f6fea6baefe76e.position().vectorTo(arg1_mb9f6fea6baefe76e.position()).normalize().scale(0.75)
               );
               this.itemSpawnPos = local5_1_mb9f6fea6baefe76e.position();
               this.eatAnimationTimer = 0;
               this.state = ShootTongue.State.CATCH_ANIMATION;
            } else if (this.calculatePathCounter <= 0) {
               arg1_mb9f6fea6baefe76e.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(local5_1_mb9f6fea6baefe76e.position(), 2.0F, 0));
               this.calculatePathCounter = 10;
            } else {
               this.calculatePathCounter--;
            }
            break;
         case CATCH_ANIMATION:
            if (this.eatAnimationTimer++ >= 6) {
               this.state = ShootTongue.State.EAT_ANIMATION;
               this.eatEntity(arg0_mb9f6fea6baefe76e, arg1_mb9f6fea6baefe76e);
            }
            break;
         case EAT_ANIMATION:
            if (this.eatAnimationTimer >= 10) {
               this.state = ShootTongue.State.DONE;
            } else {
               this.eatAnimationTimer++;
            }
         case DONE:
      }
   }

   private boolean canPathfindToTarget(Frog arg0_mdf9a3c559e4a4427, LivingEntity arg1_mdf9a3c559e4a4427) {
      Path local3_1_mdf9a3c559e4a4427 = arg0_mdf9a3c559e4a4427.getNavigation().createPath(arg1_mdf9a3c559e4a4427, 0);
      return local3_1_mdf9a3c559e4a4427 != null && local3_1_mdf9a3c559e4a4427.getDistToTarget() < 1.75F;
   }

   protected void start(ServerLevel arg0_m0c25186a70a4d4a9, Frog arg1_m0c25186a70a4d4a9, long arg2_m0c25186a70a4d4a9) {
      LivingEntity local5_1_m0c25186a70a4d4a9 = arg1_m0c25186a70a4d4a9.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
      BehaviorUtils.lookAtEntity(arg1_m0c25186a70a4d4a9, local5_1_m0c25186a70a4d4a9);
      arg1_m0c25186a70a4d4a9.setTongueTarget(local5_1_m0c25186a70a4d4a9);
      arg1_m0c25186a70a4d4a9.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(local5_1_m0c25186a70a4d4a9.position(), 2.0F, 0));
      this.calculatePathCounter = 10;
      this.state = ShootTongue.State.MOVE_TO_TARGET;
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_mc696df7b4dc8a69a, Frog arg1_mc696df7b4dc8a69a) {
      LivingEntity local3_1_mc696df7b4dc8a69a = arg1_mc696df7b4dc8a69a.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
      boolean local4_2_mc696df7b4dc8a69a = this.canPathfindToTarget(arg1_mc696df7b4dc8a69a, local3_1_mc696df7b4dc8a69a);
      if (!local4_2_mc696df7b4dc8a69a) {
         arg1_mc696df7b4dc8a69a.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
         this.addUnreachableTargetToMemory(arg1_mc696df7b4dc8a69a, local3_1_mc696df7b4dc8a69a);
      }

      return local4_2_mc696df7b4dc8a69a && arg1_mc696df7b4dc8a69a.getPose() != Pose.CROAKING && Frog.canEat(local3_1_mc696df7b4dc8a69a);
   }

   private void eatEntity(ServerLevel arg0_m5de4745a6ff70122, Frog arg1_m5de4745a6ff70122) {
      arg0_m5de4745a6ff70122.playSound(null, arg1_m5de4745a6ff70122, this.eatSound, SoundSource.NEUTRAL, 2.0F, 1.0F);
      Optional<Entity> local3_1_m5de4745a6ff70122 = arg1_m5de4745a6ff70122.getTongueTarget();
      if (local3_1_m5de4745a6ff70122.isPresent()) {
         Entity local4_2_m5de4745a6ff70122 = local3_1_m5de4745a6ff70122.get();
         if (local4_2_m5de4745a6ff70122.isAlive()) {
            arg1_m5de4745a6ff70122.doHurtTarget(arg0_m5de4745a6ff70122, local4_2_m5de4745a6ff70122);
            if (!local4_2_m5de4745a6ff70122.isAlive()) {
               local4_2_m5de4745a6ff70122.remove(Entity.RemovalReason.KILLED);
            }
         }
      }
   }

   protected boolean canStillUse(ServerLevel arg0_m4ffddfa71d17056d, Frog arg1_m4ffddfa71d17056d, long arg2_m4ffddfa71d17056d) {
      return arg1_m4ffddfa71d17056d.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
         && this.state != ShootTongue.State.DONE
         && !arg1_m4ffddfa71d17056d.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
   }

   private void addUnreachableTargetToMemory(Frog arg0_mf93b87af7831c612, LivingEntity arg1_mf93b87af7831c612) {
      List<UUID> local3_1_mf93b87af7831c612 = arg0_mf93b87af7831c612.getBrain()
         .getMemory(MemoryModuleType.UNREACHABLE_TONGUE_TARGETS)
         .orElseGet(ArrayList::new);
      boolean local4_4_mf93b87af7831c612 = !local3_1_mf93b87af7831c612.contains(arg1_mf93b87af7831c612.getUUID());
      if (local3_1_mf93b87af7831c612.size() == 5 && local4_4_mf93b87af7831c612) {
         local3_1_mf93b87af7831c612.remove(0);
      }

      if (local4_4_mf93b87af7831c612) {
         local3_1_mf93b87af7831c612.add(arg1_mf93b87af7831c612.getUUID());
      }

      arg0_mf93b87af7831c612.getBrain().setMemoryWithExpiry(MemoryModuleType.UNREACHABLE_TONGUE_TARGETS, local3_1_mf93b87af7831c612, 100L);
   }

   enum State {
      MOVE_TO_TARGET,
      CATCH_ANIMATION,
      EAT_ANIMATION,
      DONE;
   }
}
