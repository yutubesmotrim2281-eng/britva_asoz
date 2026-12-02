package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;

public class Digging<E extends Warden> extends Behavior<E> {
   protected boolean checkExtraStartConditions(ServerLevel arg0_md81068c2a1fb0519, E arg1_md81068c2a1fb0519) {
      return arg1_md81068c2a1fb0519.onGround() || arg1_md81068c2a1fb0519.isInWater() || arg1_md81068c2a1fb0519.isInLava();
   }

   protected void start(ServerLevel arg0_me2ffa85c44320b28, E arg1_me2ffa85c44320b28, long arg2_me2ffa85c44320b28) {
      if (arg1_me2ffa85c44320b28.onGround()) {
         arg1_me2ffa85c44320b28.setPose(Pose.DIGGING);
         arg1_me2ffa85c44320b28.playSound(SoundEvents.WARDEN_DIG, 5.0F, 1.0F);
      } else {
         arg1_me2ffa85c44320b28.playSound(SoundEvents.WARDEN_AGITATED, 5.0F, 1.0F);
         this.stop(arg0_me2ffa85c44320b28, arg1_me2ffa85c44320b28, arg2_me2ffa85c44320b28);
      }
   }

   public Digging(int arg0_m432879b557e387ce) {
      super(
         ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
         arg0_m432879b557e387ce
      );
   }

   protected boolean canStillUse(ServerLevel arg0_mc513e5937012344b, E arg1_mc513e5937012344b, long arg2_mc513e5937012344b) {
      return arg1_mc513e5937012344b.getRemovalReason() == null;
   }

   protected void stop(ServerLevel arg0_mc2be834b57cf7615, E arg1_mc2be834b57cf7615, long arg2_mc2be834b57cf7615) {
      if (arg1_mc2be834b57cf7615.getRemovalReason() == null) {
         arg1_mc2be834b57cf7615.remove(Entity.RemovalReason.DISCARDED);
      }
   }
}
