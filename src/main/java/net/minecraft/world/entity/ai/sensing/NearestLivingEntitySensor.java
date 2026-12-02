package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.phys.AABB;

public class NearestLivingEntitySensor<T extends LivingEntity> extends Sensor<T> {
   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
   }

   @Override
   protected void doTick(ServerLevel arg0_mfa7b213d20f3bc98, T arg1_mfa7b213d20f3bc98) {
      double local3_1_mfa7b213d20f3bc98 = arg1_mfa7b213d20f3bc98.getAttributeValue(Attributes.FOLLOW_RANGE);
      AABB local5_2_mfa7b213d20f3bc98 = arg1_mfa7b213d20f3bc98.getBoundingBox()
         .inflate(local3_1_mfa7b213d20f3bc98, local3_1_mfa7b213d20f3bc98, local3_1_mfa7b213d20f3bc98);
      List<LivingEntity> local6_3_mfa7b213d20f3bc98 = arg0_mfa7b213d20f3bc98.getEntitiesOfClass(
         LivingEntity.class,
         local5_2_mfa7b213d20f3bc98,
         arg1_m46bebb84a77f311d -> arg1_m46bebb84a77f311d != arg1_mfa7b213d20f3bc98 && arg1_m46bebb84a77f311d.isAlive()
      );
      local6_3_mfa7b213d20f3bc98.sort(Comparator.comparingDouble(arg1_mfa7b213d20f3bc98::distanceToSqr));
      Brain<?> local7_4_mfa7b213d20f3bc98 = arg1_mfa7b213d20f3bc98.getBrain();
      local7_4_mfa7b213d20f3bc98.setMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES, local6_3_mfa7b213d20f3bc98);
      local7_4_mfa7b213d20f3bc98.setMemory(
         MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
         new NearestVisibleLivingEntities(arg0_mfa7b213d20f3bc98, arg1_mfa7b213d20f3bc98, local6_3_mfa7b213d20f3bc98)
      );
   }
}
