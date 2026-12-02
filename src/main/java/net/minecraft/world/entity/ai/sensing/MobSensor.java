package net.minecraft.world.entity.ai.sensing;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class MobSensor<T extends LivingEntity> extends Sensor<T> {
   private final BiPredicate<T, LivingEntity> mobTest;
   private final Predicate<T> readyTest;
   private final MemoryModuleType<Boolean> toSet;
   private final int memoryTimeToLive;

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return Set.of(MemoryModuleType.NEAREST_LIVING_ENTITIES);
   }

   public void checkForMobsNearby(T arg0_mb4dbfd53946d775b) {
      Optional<List<LivingEntity>> local2_1_mb4dbfd53946d775b = arg0_mb4dbfd53946d775b.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
      if (!local2_1_mb4dbfd53946d775b.isEmpty()) {
         boolean local3_2_mb4dbfd53946d775b = local2_1_mb4dbfd53946d775b.get()
            .stream()
            .anyMatch(arg1_mb4b9649e3647e139 -> this.mobTest.test(arg0_mb4dbfd53946d775b, arg1_mb4b9649e3647e139));
         if (local3_2_mb4dbfd53946d775b) {
            this.mobDetected(arg0_mb4dbfd53946d775b);
         }
      }
   }

   public void clearMemory(T arg0_m8779515609c1bd18) {
      arg0_m8779515609c1bd18.getBrain().eraseMemory(this.toSet);
   }

   public void mobDetected(T arg0_m650328937288aaeb) {
      arg0_m650328937288aaeb.getBrain().setMemoryWithExpiry(this.toSet, true, this.memoryTimeToLive);
   }

   public MobSensor(
      int arg0_m74a4397da4cb5d51,
      BiPredicate<T, LivingEntity> arg1_m74a4397da4cb5d51,
      Predicate<T> arg2_m74a4397da4cb5d51,
      MemoryModuleType<Boolean> arg3_m74a4397da4cb5d51,
      int arg4_m74a4397da4cb5d51
   ) {
      super(arg0_m74a4397da4cb5d51);
      this.mobTest = arg1_m74a4397da4cb5d51;
      this.readyTest = arg2_m74a4397da4cb5d51;
      this.toSet = arg3_m74a4397da4cb5d51;
      this.memoryTimeToLive = arg4_m74a4397da4cb5d51;
   }

   @Override
   protected void doTick(ServerLevel arg0_m6c7803cb27b41072, T arg1_m6c7803cb27b41072) {
      if (!this.readyTest.test(arg1_m6c7803cb27b41072)) {
         this.clearMemory(arg1_m6c7803cb27b41072);
      } else {
         this.checkForMobsNearby(arg1_m6c7803cb27b41072);
      }
   }
}
