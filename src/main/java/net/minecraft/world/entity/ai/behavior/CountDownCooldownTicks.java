package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class CountDownCooldownTicks extends Behavior<LivingEntity> {
   private final MemoryModuleType<Integer> cooldownTicks;

   @Override
   protected boolean canStillUse(ServerLevel arg0_m186e6d0c1f732585, LivingEntity arg1_m186e6d0c1f732585, long arg2_m186e6d0c1f732585) {
      Optional<Integer> local5_1_m186e6d0c1f732585 = this.getCooldownTickMemory(arg1_m186e6d0c1f732585);
      return local5_1_m186e6d0c1f732585.isPresent() && local5_1_m186e6d0c1f732585.get() > 0;
   }

   private Optional<Integer> getCooldownTickMemory(LivingEntity arg0_m998cefbb5465db58) {
      return arg0_m998cefbb5465db58.getBrain().getMemory(this.cooldownTicks);
   }

   public CountDownCooldownTicks(MemoryModuleType<Integer> arg0_m132c68f0f8196e57) {
      super(ImmutableMap.of(arg0_m132c68f0f8196e57, MemoryStatus.VALUE_PRESENT));
      this.cooldownTicks = arg0_m132c68f0f8196e57;
   }

   @Override
   protected void stop(ServerLevel arg0_md5a31007e746b959, LivingEntity arg1_md5a31007e746b959, long arg2_md5a31007e746b959) {
      arg1_md5a31007e746b959.getBrain().eraseMemory(this.cooldownTicks);
   }

   @Override
   protected boolean timedOut(long arg0_m165715e239d59088) {
      return false;
   }

   @Override
   protected void tick(ServerLevel arg0_m8bf0b533d38dfd6a, LivingEntity arg1_m8bf0b533d38dfd6a, long arg2_m8bf0b533d38dfd6a) {
      Optional<Integer> local5_1_m8bf0b533d38dfd6a = this.getCooldownTickMemory(arg1_m8bf0b533d38dfd6a);
      arg1_m8bf0b533d38dfd6a.getBrain().setMemory(this.cooldownTicks, local5_1_m8bf0b533d38dfd6a.get() - 1);
   }
}
