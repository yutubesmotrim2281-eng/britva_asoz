package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;

public class LookAndFollowTradingPlayerSink extends Behavior<Villager> {
   private final float speedModifier;

   @Override
   protected boolean timedOut(long arg0_mfa03ccfc7c17b1ce) {
      return false;
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m62f9a46d93e37492, Villager arg1_m62f9a46d93e37492) {
      Player local3_1_m62f9a46d93e37492 = arg1_m62f9a46d93e37492.getTradingPlayer();
      return arg1_m62f9a46d93e37492.isAlive()
         && local3_1_m62f9a46d93e37492 != null
         && !arg1_m62f9a46d93e37492.isInWater()
         && !arg1_m62f9a46d93e37492.hurtMarked
         && arg1_m62f9a46d93e37492.distanceToSqr(local3_1_m62f9a46d93e37492) <= 16.0
         && local3_1_m62f9a46d93e37492.containerMenu != null;
   }

   protected void start(ServerLevel arg0_m296af36fa54aebdf, Villager arg1_m296af36fa54aebdf, long arg2_m296af36fa54aebdf) {
      this.followPlayer(arg1_m296af36fa54aebdf);
   }

   protected void tick(ServerLevel arg0_m66f03c64a6861196, Villager arg1_m66f03c64a6861196, long arg2_m66f03c64a6861196) {
      this.followPlayer(arg1_m66f03c64a6861196);
   }

   private void followPlayer(Villager arg0_m28976fb6cfc8a74d) {
      Brain<?> local2_1_m28976fb6cfc8a74d = arg0_m28976fb6cfc8a74d.getBrain();
      local2_1_m28976fb6cfc8a74d.setMemory(
         MemoryModuleType.WALK_TARGET, new WalkTarget(new EntityTracker(arg0_m28976fb6cfc8a74d.getTradingPlayer(), false), this.speedModifier, 2)
      );
      local2_1_m28976fb6cfc8a74d.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(arg0_m28976fb6cfc8a74d.getTradingPlayer(), true));
   }

   protected void stop(ServerLevel arg0_m5de7e8231741e61a, Villager arg1_m5de7e8231741e61a, long arg2_m5de7e8231741e61a) {
      Brain<?> local5_1_m5de7e8231741e61a = arg1_m5de7e8231741e61a.getBrain();
      local5_1_m5de7e8231741e61a.eraseMemory(MemoryModuleType.WALK_TARGET);
      local5_1_m5de7e8231741e61a.eraseMemory(MemoryModuleType.LOOK_TARGET);
   }

   public LookAndFollowTradingPlayerSink(float arg0_m1ebc300307308686) {
      super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED), Integer.MAX_VALUE);
      this.speedModifier = arg0_m1ebc300307308686;
   }

   protected boolean canStillUse(ServerLevel arg0_m9a366bbf40b3302d, Villager arg1_m9a366bbf40b3302d, long arg2_m9a366bbf40b3302d) {
      return this.checkExtraStartConditions(arg0_m9a366bbf40b3302d, arg1_m9a366bbf40b3302d);
   }
}
