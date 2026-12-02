package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.Animal;

public class AnimalMakeLove extends Behavior<Animal> {
   private static final int BREED_RANGE = 3;
   private static final int MIN_DURATION = 60;
   private static final int MAX_DURATION = 110;
   private final EntityType<? extends Animal> partnerType;
   private final float speedModifier;
   private final int closeEnoughDistance;
   private static final int DEFAULT_CLOSE_ENOUGH_DISTANCE = 2;
   private long spawnChildAtTime;

   protected void stop(ServerLevel arg0_m84ceb5b0a9a1fc3b, Animal arg1_m84ceb5b0a9a1fc3b, long arg2_m84ceb5b0a9a1fc3b) {
      arg1_m84ceb5b0a9a1fc3b.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
      arg1_m84ceb5b0a9a1fc3b.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      arg1_m84ceb5b0a9a1fc3b.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
      this.spawnChildAtTime = 0L;
   }

   private boolean hasBreedTargetOfRightType(Animal arg0_m8d3698d3a18ac885) {
      Brain<?> local2_1_m8d3698d3a18ac885 = arg0_m8d3698d3a18ac885.getBrain();
      return local2_1_m8d3698d3a18ac885.hasMemoryValue(MemoryModuleType.BREED_TARGET)
         && local2_1_m8d3698d3a18ac885.getMemory(MemoryModuleType.BREED_TARGET).get().getType() == this.partnerType;
   }

   public AnimalMakeLove(EntityType<? extends Animal> arg0_m446da6b906bf149b) {
      this(arg0_m446da6b906bf149b, 1.0F, 2);
   }

   protected void tick(ServerLevel arg0_m9896e64c40e3627f, Animal arg1_m9896e64c40e3627f, long arg2_m9896e64c40e3627f) {
      Animal local5_1_m9896e64c40e3627f = this.getBreedTarget(arg1_m9896e64c40e3627f);
      BehaviorUtils.lockGazeAndWalkToEachOther(arg1_m9896e64c40e3627f, local5_1_m9896e64c40e3627f, this.speedModifier, this.closeEnoughDistance);
      if (arg1_m9896e64c40e3627f.closerThan(local5_1_m9896e64c40e3627f, 3.0) && arg2_m9896e64c40e3627f >= this.spawnChildAtTime) {
         arg1_m9896e64c40e3627f.spawnChildFromBreeding(arg0_m9896e64c40e3627f, local5_1_m9896e64c40e3627f);
         arg1_m9896e64c40e3627f.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
         local5_1_m9896e64c40e3627f.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
      }
   }

   protected boolean canStillUse(ServerLevel arg0_m5386507fcae6ec1b, Animal arg1_m5386507fcae6ec1b, long arg2_m5386507fcae6ec1b) {
      if (!this.hasBreedTargetOfRightType(arg1_m5386507fcae6ec1b)) {
         return false;
      }

      Animal local5_2_m5386507fcae6ec1b = this.getBreedTarget(arg1_m5386507fcae6ec1b);
      return local5_2_m5386507fcae6ec1b.isAlive()
         && arg1_m5386507fcae6ec1b.canMate(local5_2_m5386507fcae6ec1b)
         && BehaviorUtils.entityIsVisible(arg1_m5386507fcae6ec1b.getBrain(), local5_2_m5386507fcae6ec1b)
         && arg2_m5386507fcae6ec1b <= this.spawnChildAtTime
         && !arg1_m5386507fcae6ec1b.isPanicking()
         && !local5_2_m5386507fcae6ec1b.isPanicking();
   }

   protected void start(ServerLevel arg0_m07f177721b64738c, Animal arg1_m07f177721b64738c, long arg2_m07f177721b64738c) {
      Animal local5_1_m07f177721b64738c = this.findValidBreedPartner(arg1_m07f177721b64738c).get();
      arg1_m07f177721b64738c.getBrain().setMemory(MemoryModuleType.BREED_TARGET, local5_1_m07f177721b64738c);
      local5_1_m07f177721b64738c.getBrain().setMemory(MemoryModuleType.BREED_TARGET, arg1_m07f177721b64738c);
      BehaviorUtils.lockGazeAndWalkToEachOther(arg1_m07f177721b64738c, local5_1_m07f177721b64738c, this.speedModifier, this.closeEnoughDistance);
      int local6_2_m07f177721b64738c = 60 + arg1_m07f177721b64738c.getRandom().nextInt(50);
      this.spawnChildAtTime = arg2_m07f177721b64738c + local6_2_m07f177721b64738c;
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m55c8641e28ffece7, Animal arg1_m55c8641e28ffece7) {
      return arg1_m55c8641e28ffece7.isInLove() && this.findValidBreedPartner(arg1_m55c8641e28ffece7).isPresent();
   }

   private Optional<? extends Animal> findValidBreedPartner(Animal arg0_m738e523c1714409f) {
      return arg0_m738e523c1714409f.getBrain()
         .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
         .get()
         .findClosest(
            arg1_m60c7a9da4ea1425a -> arg1_m60c7a9da4ea1425a.getType() == this.partnerType
               && arg1_m60c7a9da4ea1425a instanceof Animal local3_1_m60c7a9da4ea1425a
               && arg0_m738e523c1714409f.canMate(local3_1_m60c7a9da4ea1425a)
               && !local3_1_m60c7a9da4ea1425a.isPanicking()
         )
         .map(Animal.class::cast);
   }

   public AnimalMakeLove(EntityType<? extends Animal> arg0_m810584f594d2ebf8, float arg1_m810584f594d2ebf8, int arg2_m810584f594d2ebf8) {
      super(
         ImmutableMap.of(
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.BREED_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.IS_PANICKING,
            MemoryStatus.VALUE_ABSENT
         ),
         110
      );
      this.partnerType = arg0_m810584f594d2ebf8;
      this.speedModifier = arg1_m810584f594d2ebf8;
      this.closeEnoughDistance = arg2_m810584f594d2ebf8;
   }

   private Animal getBreedTarget(Animal arg0_m0b72c13a8262c370) {
      return (Animal)arg0_m0b72c13a8262c370.getBrain().getMemory(MemoryModuleType.BREED_TARGET).get();
   }
}
