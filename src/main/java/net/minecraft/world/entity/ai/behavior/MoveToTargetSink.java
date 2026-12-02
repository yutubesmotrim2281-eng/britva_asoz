package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class MoveToTargetSink extends Behavior<Mob> {
   private static final int MAX_COOLDOWN_BEFORE_RETRYING = 40;
   private int remainingCooldown;
   @Nullable
   private Path path;
   @Nullable
   private BlockPos lastTargetPos;
   private float speedModifier;

   protected boolean checkExtraStartConditions(ServerLevel arg0_mbe49869accd479c3, Mob arg1_mbe49869accd479c3) {
      if (this.remainingCooldown > 0) {
         this.remainingCooldown--;
         return false;
      }

      Brain<?> local3_2_mbe49869accd479c3 = arg1_mbe49869accd479c3.getBrain();
      WalkTarget local4_3_mbe49869accd479c3 = local3_2_mbe49869accd479c3.getMemory(MemoryModuleType.WALK_TARGET).get();
      boolean local5_4_mbe49869accd479c3 = this.reachedTarget(arg1_mbe49869accd479c3, local4_3_mbe49869accd479c3);
      if (!local5_4_mbe49869accd479c3 && this.tryComputePath(arg1_mbe49869accd479c3, local4_3_mbe49869accd479c3, arg0_mbe49869accd479c3.getGameTime())) {
         this.lastTargetPos = local4_3_mbe49869accd479c3.getTarget().currentBlockPosition();
         return true;
      }

      local3_2_mbe49869accd479c3.eraseMemory(MemoryModuleType.WALK_TARGET);
      if (local5_4_mbe49869accd479c3) {
         local3_2_mbe49869accd479c3.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
      }

      return false;
   }

   protected void start(ServerLevel arg0_m8b446c6655a1c5c3, Mob arg1_m8b446c6655a1c5c3, long arg2_m8b446c6655a1c5c3) {
      arg1_m8b446c6655a1c5c3.getBrain().setMemory(MemoryModuleType.PATH, this.path);
      arg1_m8b446c6655a1c5c3.getNavigation().moveTo(this.path, this.speedModifier);
   }

   protected void tick(ServerLevel arg0_m18a3aa67aa54b727, Mob arg1_m18a3aa67aa54b727, long arg2_m18a3aa67aa54b727) {
      Path local5_1_m18a3aa67aa54b727 = arg1_m18a3aa67aa54b727.getNavigation().getPath();
      Brain<?> local6_2_m18a3aa67aa54b727 = arg1_m18a3aa67aa54b727.getBrain();
      if (this.path != local5_1_m18a3aa67aa54b727) {
         this.path = local5_1_m18a3aa67aa54b727;
         local6_2_m18a3aa67aa54b727.setMemory(MemoryModuleType.PATH, local5_1_m18a3aa67aa54b727);
      }

      if (local5_1_m18a3aa67aa54b727 != null && this.lastTargetPos != null) {
         WalkTarget local7_4_m18a3aa67aa54b727 = local6_2_m18a3aa67aa54b727.getMemory(MemoryModuleType.WALK_TARGET).get();
         if (local7_4_m18a3aa67aa54b727.getTarget().currentBlockPosition().distSqr(this.lastTargetPos) > 4.0
            && this.tryComputePath(arg1_m18a3aa67aa54b727, local7_4_m18a3aa67aa54b727, arg0_m18a3aa67aa54b727.getGameTime())) {
            this.lastTargetPos = local7_4_m18a3aa67aa54b727.getTarget().currentBlockPosition();
            this.start(arg0_m18a3aa67aa54b727, arg1_m18a3aa67aa54b727, arg2_m18a3aa67aa54b727);
         }
      }
   }

   protected boolean canStillUse(ServerLevel arg0_m7656858cdd90e0f2, Mob arg1_m7656858cdd90e0f2, long arg2_m7656858cdd90e0f2) {
      if (this.path != null && this.lastTargetPos != null) {
         Optional<WalkTarget> local5_1_m7656858cdd90e0f2 = arg1_m7656858cdd90e0f2.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
         boolean local6_2_m7656858cdd90e0f2 = local5_1_m7656858cdd90e0f2.map(MoveToTargetSink::isWalkTargetSpectator).orElse(false);
         PathNavigation local7_3_m7656858cdd90e0f2 = arg1_m7656858cdd90e0f2.getNavigation();
         return !local7_3_m7656858cdd90e0f2.isDone()
            && local5_1_m7656858cdd90e0f2.isPresent()
            && !this.reachedTarget(arg1_m7656858cdd90e0f2, local5_1_m7656858cdd90e0f2.get())
            && !local6_2_m7656858cdd90e0f2;
      } else {
         return false;
      }
   }

   public MoveToTargetSink() {
      this(150, 250);
   }

   public MoveToTargetSink(int arg0_md041109f9d27593a, int arg1_md041109f9d27593a) {
      super(
         ImmutableMap.of(
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            MemoryStatus.REGISTERED,
            MemoryModuleType.PATH,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_PRESENT
         ),
         arg0_md041109f9d27593a,
         arg1_md041109f9d27593a
      );
   }

   protected void stop(ServerLevel arg0_m0c441a49a864f241, Mob arg1_m0c441a49a864f241, long arg2_m0c441a49a864f241) {
      if (arg1_m0c441a49a864f241.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
         && !this.reachedTarget(arg1_m0c441a49a864f241, arg1_m0c441a49a864f241.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get())
         && arg1_m0c441a49a864f241.getNavigation().isStuck()) {
         this.remainingCooldown = arg0_m0c441a49a864f241.getRandom().nextInt(40);
      }

      arg1_m0c441a49a864f241.getNavigation().stop();
      arg1_m0c441a49a864f241.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      arg1_m0c441a49a864f241.getBrain().eraseMemory(MemoryModuleType.PATH);
      this.path = null;
   }

   private static boolean isWalkTargetSpectator(WalkTarget arg0_m72d6f872cd11c4e1) {
      return arg0_m72d6f872cd11c4e1.getTarget() instanceof EntityTracker local1_1_m72d6f872cd11c4e1
         ? local1_1_m72d6f872cd11c4e1.getEntity().isSpectator()
         : false;
   }

   private boolean tryComputePath(Mob arg0_m4782c1542222291c, WalkTarget arg1_m4782c1542222291c, long arg2_m4782c1542222291c) {
      BlockPos local5_1_m4782c1542222291c = arg1_m4782c1542222291c.getTarget().currentBlockPosition();
      this.path = arg0_m4782c1542222291c.getNavigation().createPath(local5_1_m4782c1542222291c, 0);
      this.speedModifier = arg1_m4782c1542222291c.getSpeedModifier();
      Brain<?> local6_2_m4782c1542222291c = arg0_m4782c1542222291c.getBrain();
      if (this.reachedTarget(arg0_m4782c1542222291c, arg1_m4782c1542222291c)) {
         local6_2_m4782c1542222291c.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
      } else {
         boolean local7_6_m4782c1542222291c = this.path != null && this.path.canReach();
         if (local7_6_m4782c1542222291c) {
            local6_2_m4782c1542222291c.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
         } else if (!local6_2_m4782c1542222291c.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
            local6_2_m4782c1542222291c.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, arg2_m4782c1542222291c);
         }

         if (this.path != null) {
            return true;
         }

         Vec3 local8_10_m4782c1542222291c = DefaultRandomPos.getPosTowards(
            (PathfinderMob)arg0_m4782c1542222291c, 10, 7, Vec3.atBottomCenterOf(local5_1_m4782c1542222291c), (float) (Math.PI / 2)
         );
         if (local8_10_m4782c1542222291c != null) {
            this.path = arg0_m4782c1542222291c.getNavigation()
               .createPath(local8_10_m4782c1542222291c.x, local8_10_m4782c1542222291c.y, local8_10_m4782c1542222291c.z, 0);
            return this.path != null;
         }
      }

      return false;
   }

   private boolean reachedTarget(Mob arg0_m501089f32617f07e, WalkTarget arg1_m501089f32617f07e) {
      return arg1_m501089f32617f07e.getTarget().currentBlockPosition().distManhattan(arg0_m501089f32617f07e.blockPosition())
         <= arg1_m501089f32617f07e.getCloseEnoughDist();
   }
}
