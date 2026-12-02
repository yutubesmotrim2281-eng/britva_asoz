package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

public class AnimalPanic<E extends PathfinderMob> extends Behavior<E> {
   private static final int PANIC_MIN_DURATION = 100;
   private static final int PANIC_MAX_DURATION = 120;
   private static final int PANIC_DISTANCE_HORIZONTAL = 5;
   private static final int PANIC_DISTANCE_VERTICAL = 4;
   private final float speedMultiplier;
   private final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes;

   @Nullable
   private Vec3 getPanicPos(E arg0_mcf252e2e73469c20, ServerLevel arg1_mcf252e2e73469c20) {
      if (arg0_mcf252e2e73469c20.isOnFire()) {
         Optional<Vec3> local3_1_mcf252e2e73469c20 = this.lookForWater(arg1_mcf252e2e73469c20, arg0_mcf252e2e73469c20).map(Vec3::atBottomCenterOf);
         if (local3_1_mcf252e2e73469c20.isPresent()) {
            return local3_1_mcf252e2e73469c20.get();
         }
      }

      return LandRandomPos.getPos(arg0_mcf252e2e73469c20, 5, 4);
   }

   public AnimalPanic(float arg0_me82107614c074661) {
      this(arg0_me82107614c074661, arg0_m6a1487240ae937ee -> DamageTypeTags.PANIC_CAUSES);
   }

   protected void start(ServerLevel arg0_m622bda23103e956a, E arg1_m622bda23103e956a, long arg2_m622bda23103e956a) {
      arg1_m622bda23103e956a.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);
      arg1_m622bda23103e956a.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
   }

   private Optional<BlockPos> lookForWater(BlockGetter arg0_md9b773b687f5551a, Entity arg1_md9b773b687f5551a) {
      BlockPos local3_1_md9b773b687f5551a = arg1_md9b773b687f5551a.blockPosition();
      if (!arg0_md9b773b687f5551a.getBlockState(local3_1_md9b773b687f5551a).getCollisionShape(arg0_md9b773b687f5551a, local3_1_md9b773b687f5551a).isEmpty()) {
         return Optional.empty();
      }

      Predicate<BlockPos> local4_3_md9b773b687f5551a;
      if (Mth.ceil(arg1_md9b773b687f5551a.getBbWidth()) == 2) {
         local4_3_md9b773b687f5551a = arg1_m3a57b5126f848e2b -> BlockPos.squareOutSouthEast(arg1_m3a57b5126f848e2b)
            .allMatch(arg1_medc167ef6b96cf2e -> arg0_md9b773b687f5551a.getFluidState(arg1_medc167ef6b96cf2e).is(FluidTags.WATER));
      } else {
         local4_3_md9b773b687f5551a = arg1_m99073c198b71c965 -> arg0_md9b773b687f5551a.getFluidState(arg1_m99073c198b71c965).is(FluidTags.WATER);
      }

      return BlockPos.findClosestMatch(local3_1_md9b773b687f5551a, 5, 1, local4_3_md9b773b687f5551a);
   }

   protected boolean canStillUse(ServerLevel arg0_md39335bf704b1fd1, E arg1_md39335bf704b1fd1, long arg2_md39335bf704b1fd1) {
      return true;
   }

   public AnimalPanic(float arg0_m29100194c88546c5, Function<PathfinderMob, TagKey<DamageType>> arg1_m29100194c88546c5) {
      super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.REGISTERED, MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED), 100, 120);
      this.speedMultiplier = arg0_m29100194c88546c5;
      this.panicCausingDamageTypes = arg1_m29100194c88546c5;
   }

   protected void tick(ServerLevel arg0_m711b8627c1c6591c, E arg1_m711b8627c1c6591c, long arg2_m711b8627c1c6591c) {
      if (arg1_m711b8627c1c6591c.getNavigation().isDone()) {
         Vec3 local5_1_m711b8627c1c6591c = this.getPanicPos(arg1_m711b8627c1c6591c, arg0_m711b8627c1c6591c);
         if (local5_1_m711b8627c1c6591c != null) {
            arg1_m711b8627c1c6591c.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(local5_1_m711b8627c1c6591c, this.speedMultiplier, 0));
         }
      }
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m691abdac599879d0, E arg1_m691abdac599879d0) {
      return arg1_m691abdac599879d0.getBrain()
            .getMemory(MemoryModuleType.HURT_BY)
            .map(arg1_m5ca9b65c2873cd00 -> arg1_m5ca9b65c2873cd00.is(this.panicCausingDamageTypes.apply(arg1_m691abdac599879d0)))
            .orElse(false)
         || arg1_m691abdac599879d0.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
   }

   protected void stop(ServerLevel arg0_m8c43796b1fbc650b, E arg1_m8c43796b1fbc650b, long arg2_m8c43796b1fbc650b) {
      Brain<?> local5_1_m8c43796b1fbc650b = arg1_m8c43796b1fbc650b.getBrain();
      local5_1_m8c43796b1fbc650b.eraseMemory(MemoryModuleType.IS_PANICKING);
   }
}
