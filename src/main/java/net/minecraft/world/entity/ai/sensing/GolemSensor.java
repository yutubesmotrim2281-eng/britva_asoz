package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class GolemSensor extends Sensor<LivingEntity> {
   private static final int GOLEM_SCAN_RATE = 200;
   private static final int MEMORY_TIME_TO_LIVE = 599;

   public static void checkForNearbyGolem(LivingEntity arg0_mdbc4d9d06fe928bf) {
      Optional<List<LivingEntity>> local1_1_mdbc4d9d06fe928bf = arg0_mdbc4d9d06fe928bf.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
      if (!local1_1_mdbc4d9d06fe928bf.isEmpty()) {
         boolean local2_2_mdbc4d9d06fe928bf = local1_1_mdbc4d9d06fe928bf.get()
            .stream()
            .anyMatch(arg0_m0c202056a51ccfe0 -> arg0_m0c202056a51ccfe0.getType().equals(EntityType.IRON_GOLEM));
         if (local2_2_mdbc4d9d06fe928bf) {
            golemDetected(arg0_mdbc4d9d06fe928bf);
         }
      }
   }

   public GolemSensor() {
      this(200);
   }

   public static void golemDetected(LivingEntity arg0_m632b76e763a073a9) {
      arg0_m632b76e763a073a9.getBrain().setMemoryWithExpiry(MemoryModuleType.GOLEM_DETECTED_RECENTLY, true, 599L);
   }

   public GolemSensor(int arg0_m33327ec53948d444) {
      super(arg0_m33327ec53948d444);
   }

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(MemoryModuleType.NEAREST_LIVING_ENTITIES);
   }

   @Override
   protected void doTick(ServerLevel arg0_m7f71d9d120cf5018, LivingEntity arg1_m7f71d9d120cf5018) {
      checkForNearbyGolem(arg1_m7f71d9d120cf5018);
   }
}
