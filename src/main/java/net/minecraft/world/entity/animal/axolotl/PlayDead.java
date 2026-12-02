package net.minecraft.world.entity.animal.axolotl;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class PlayDead extends Behavior<Axolotl> {
   protected void start(ServerLevel arg0_m46d4fd657be7770b, Axolotl arg1_m46d4fd657be7770b, long arg2_m46d4fd657be7770b) {
      Brain<Axolotl> local5_1_m46d4fd657be7770b = arg1_m46d4fd657be7770b.getBrain();
      local5_1_m46d4fd657be7770b.eraseMemory(MemoryModuleType.WALK_TARGET);
      local5_1_m46d4fd657be7770b.eraseMemory(MemoryModuleType.LOOK_TARGET);
      arg1_m46d4fd657be7770b.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
   }

   public PlayDead() {
      super(ImmutableMap.of(MemoryModuleType.PLAY_DEAD_TICKS, MemoryStatus.VALUE_PRESENT, MemoryModuleType.HURT_BY_ENTITY, MemoryStatus.VALUE_PRESENT), 200);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m2d33953ee299b53a, Axolotl arg1_m2d33953ee299b53a) {
      return arg1_m2d33953ee299b53a.isInWaterOrBubble();
   }

   protected boolean canStillUse(ServerLevel arg0_ma3373ee3f94574c3, Axolotl arg1_ma3373ee3f94574c3, long arg2_ma3373ee3f94574c3) {
      return arg1_ma3373ee3f94574c3.isInWaterOrBubble() && arg1_ma3373ee3f94574c3.getBrain().hasMemoryValue(MemoryModuleType.PLAY_DEAD_TICKS);
   }
}
