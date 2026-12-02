package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;

public class HoglinSpecificSensor extends Sensor<Hoglin> {
   private Optional<BlockPos> findNearestRepellent(ServerLevel arg0_me1dcb5561dad51fb, Hoglin arg1_me1dcb5561dad51fb) {
      return BlockPos.findClosestMatch(
         arg1_me1dcb5561dad51fb.blockPosition(),
         8,
         4,
         arg1_mc88dd4865d01277e -> arg0_me1dcb5561dad51fb.getBlockState(arg1_mc88dd4865d01277e).is(BlockTags.HOGLIN_REPELLENTS)
      );
   }

   protected void doTick(ServerLevel arg0_maca49b19a3fb13f2, Hoglin arg1_maca49b19a3fb13f2) {
      Brain<?> local3_1_maca49b19a3fb13f2 = arg1_maca49b19a3fb13f2.getBrain();
      local3_1_maca49b19a3fb13f2.setMemory(MemoryModuleType.NEAREST_REPELLENT, this.findNearestRepellent(arg0_maca49b19a3fb13f2, arg1_maca49b19a3fb13f2));
      Optional<Piglin> local4_2_maca49b19a3fb13f2 = Optional.empty();
      int local5_3_maca49b19a3fb13f2 = 0;
      List<Hoglin> local6_4_maca49b19a3fb13f2 = Lists.newArrayList();
      NearestVisibleLivingEntities local7_5_maca49b19a3fb13f2 = local3_1_maca49b19a3fb13f2.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
         .orElse(NearestVisibleLivingEntities.empty());

      for (LivingEntity local9_7_maca49b19a3fb13f2 : local7_5_maca49b19a3fb13f2.findAll(
         arg0_m8802f6a4c0f9d972 -> !arg0_m8802f6a4c0f9d972.isBaby() && (arg0_m8802f6a4c0f9d972 instanceof Piglin || arg0_m8802f6a4c0f9d972 instanceof Hoglin)
      )) {
         if (local9_7_maca49b19a3fb13f2 instanceof Piglin local10_8_maca49b19a3fb13f2) {
            local5_3_maca49b19a3fb13f2++;
            if (local4_2_maca49b19a3fb13f2.isEmpty()) {
               local4_2_maca49b19a3fb13f2 = Optional.of(local10_8_maca49b19a3fb13f2);
            }
         }

         if (local9_7_maca49b19a3fb13f2 instanceof Hoglin local10_10_maca49b19a3fb13f2) {
            local6_4_maca49b19a3fb13f2.add(local10_10_maca49b19a3fb13f2);
         }
      }

      local3_1_maca49b19a3fb13f2.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, local4_2_maca49b19a3fb13f2);
      local3_1_maca49b19a3fb13f2.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS, local6_4_maca49b19a3fb13f2);
      local3_1_maca49b19a3fb13f2.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, local5_3_maca49b19a3fb13f2);
      local3_1_maca49b19a3fb13f2.setMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, local6_4_maca49b19a3fb13f2.size());
   }

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(
         MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
         MemoryModuleType.NEAREST_REPELLENT,
         MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN,
         MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS,
         MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT,
         MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT
      );
   }
}
