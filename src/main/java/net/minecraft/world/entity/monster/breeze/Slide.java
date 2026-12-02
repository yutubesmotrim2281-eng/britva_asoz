package net.minecraft.world.entity.monster.breeze;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public class Slide extends Behavior<Breeze> {
   public Slide() {
      super(
         Map.of(
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_JUMP_COOLDOWN,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_SHOOT,
            MemoryStatus.VALUE_ABSENT
         )
      );
   }

   private static Vec3 randomPointInMiddleCircle(Breeze arg0_m015e748483598c3c, LivingEntity arg1_m015e748483598c3c) {
      Vec3 local2_1_m015e748483598c3c = arg1_m015e748483598c3c.position().subtract(arg0_m015e748483598c3c.position());
      double local3_2_m015e748483598c3c = local2_1_m015e748483598c3c.length() - Mth.lerp(arg0_m015e748483598c3c.getRandom().nextDouble(), 8.0, 4.0);
      Vec3 local5_3_m015e748483598c3c = local2_1_m015e748483598c3c.normalize()
         .multiply(local3_2_m015e748483598c3c, local3_2_m015e748483598c3c, local3_2_m015e748483598c3c);
      return arg0_m015e748483598c3c.position().add(local5_3_m015e748483598c3c);
   }

   protected void start(ServerLevel arg0_m1a10ddf8b369484d, Breeze arg1_m1a10ddf8b369484d, long arg2_m1a10ddf8b369484d) {
      LivingEntity local5_1_m1a10ddf8b369484d = arg1_m1a10ddf8b369484d.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
      if (local5_1_m1a10ddf8b369484d != null) {
         boolean local6_2_m1a10ddf8b369484d = arg1_m1a10ddf8b369484d.withinInnerCircleRange(local5_1_m1a10ddf8b369484d.position());
         Vec3 local7_3_m1a10ddf8b369484d = null;
         if (local6_2_m1a10ddf8b369484d) {
            Vec3 local8_4_m1a10ddf8b369484d = DefaultRandomPos.getPosAway(arg1_m1a10ddf8b369484d, 5, 5, local5_1_m1a10ddf8b369484d.position());
            if (local8_4_m1a10ddf8b369484d != null
               && BreezeUtil.hasLineOfSight(arg1_m1a10ddf8b369484d, local8_4_m1a10ddf8b369484d)
               && local5_1_m1a10ddf8b369484d.distanceToSqr(local8_4_m1a10ddf8b369484d.x, local8_4_m1a10ddf8b369484d.y, local8_4_m1a10ddf8b369484d.z)
                  > local5_1_m1a10ddf8b369484d.distanceToSqr(arg1_m1a10ddf8b369484d)) {
               local7_3_m1a10ddf8b369484d = local8_4_m1a10ddf8b369484d;
            }
         }

         if (local7_3_m1a10ddf8b369484d == null) {
            local7_3_m1a10ddf8b369484d = arg1_m1a10ddf8b369484d.getRandom().nextBoolean()
               ? BreezeUtil.randomPointBehindTarget(local5_1_m1a10ddf8b369484d, arg1_m1a10ddf8b369484d.getRandom())
               : randomPointInMiddleCircle(arg1_m1a10ddf8b369484d, local5_1_m1a10ddf8b369484d);
         }

         arg1_m1a10ddf8b369484d.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(BlockPos.containing(local7_3_m1a10ddf8b369484d), 0.6F, 1));
      }
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_md50c6b126315856f, Breeze arg1_md50c6b126315856f) {
      return arg1_md50c6b126315856f.onGround() && !arg1_md50c6b126315856f.isInWater() && arg1_md50c6b126315856f.getPose() == Pose.STANDING;
   }
}
