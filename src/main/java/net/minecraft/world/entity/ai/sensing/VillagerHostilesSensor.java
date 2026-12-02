package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class VillagerHostilesSensor extends NearestVisibleLivingEntitySensor {
   private static final ImmutableMap<EntityType<?>, Float> ACCEPTABLE_DISTANCE_FROM_HOSTILES = ImmutableMap.<EntityType<?>, Float>builder()
      .put(EntityType.DROWNED, 8.0F)
      .put(EntityType.EVOKER, 12.0F)
      .put(EntityType.HUSK, 8.0F)
      .put(EntityType.ILLUSIONER, 12.0F)
      .put(EntityType.PILLAGER, 15.0F)
      .put(EntityType.RAVAGER, 12.0F)
      .put(EntityType.VEX, 8.0F)
      .put(EntityType.VINDICATOR, 10.0F)
      .put(EntityType.ZOGLIN, 10.0F)
      .put(EntityType.ZOMBIE, 8.0F)
      .put(EntityType.ZOMBIE_VILLAGER, 8.0F)
      .build();

   private boolean isClose(LivingEntity arg0_mcbfa9d89206c6507, LivingEntity arg1_mcbfa9d89206c6507) {
      float local3_1_mcbfa9d89206c6507 = ACCEPTABLE_DISTANCE_FROM_HOSTILES.get(arg1_mcbfa9d89206c6507.getType());
      return arg1_mcbfa9d89206c6507.distanceToSqr(arg0_mcbfa9d89206c6507) <= local3_1_mcbfa9d89206c6507 * local3_1_mcbfa9d89206c6507;
   }

   private boolean isHostile(LivingEntity arg0_m4e3a89a69e4fbf4c) {
      return ACCEPTABLE_DISTANCE_FROM_HOSTILES.containsKey(arg0_m4e3a89a69e4fbf4c.getType());
   }

   @Override
   protected boolean isMatchingEntity(ServerLevel arg0_m984b35514ec4107f, LivingEntity arg1_m984b35514ec4107f, LivingEntity arg2_m984b35514ec4107f) {
      return this.isHostile(arg2_m984b35514ec4107f) && this.isClose(arg1_m984b35514ec4107f, arg2_m984b35514ec4107f);
   }

   @Override
   protected MemoryModuleType<LivingEntity> getMemory() {
      return MemoryModuleType.NEAREST_HOSTILE;
   }
}
