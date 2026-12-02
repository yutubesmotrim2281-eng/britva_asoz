package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class RandomStroll {
   private static final int MAX_XZ_DIST = 10;
   private static final int MAX_Y_DIST = 7;
   private static final int[][] SWIM_XY_DISTANCE_TIERS = new int[][]{{1, 1}, {3, 3}, {5, 5}, {6, 5}, {7, 7}, {10, 7}};

   public static OneShot<PathfinderMob> stroll(float arg0_mac38b3c2d76258f6) {
      return stroll(arg0_mac38b3c2d76258f6, true);
   }

   public static BehaviorControl<PathfinderMob> swim(float arg0_m1ca87921ee719c48) {
      return strollFlyOrSwim(arg0_m1ca87921ee719c48, RandomStroll::getTargetSwimPos, Entity::isInWaterOrBubble);
   }

   @Nullable
   private static Vec3 getTargetSwimPos(PathfinderMob arg0_m80c02279c68b9bae) {
      Vec3 local1_1_m80c02279c68b9bae = null;
      Vec3 local2_2_m80c02279c68b9bae = null;

      for (int[] local6_4_m80c02279c68b9bae : SWIM_XY_DISTANCE_TIERS) {
         if (local1_1_m80c02279c68b9bae == null) {
            local2_2_m80c02279c68b9bae = BehaviorUtils.getRandomSwimmablePos(
               arg0_m80c02279c68b9bae, local6_4_m80c02279c68b9bae[0], local6_4_m80c02279c68b9bae[1]
            );
         } else {
            local2_2_m80c02279c68b9bae = arg0_m80c02279c68b9bae.position()
               .add(
                  arg0_m80c02279c68b9bae.position()
                     .vectorTo(local1_1_m80c02279c68b9bae)
                     .normalize()
                     .multiply(local6_4_m80c02279c68b9bae[0], local6_4_m80c02279c68b9bae[1], local6_4_m80c02279c68b9bae[0])
               );
         }

         if (local2_2_m80c02279c68b9bae == null || arg0_m80c02279c68b9bae.level().getFluidState(BlockPos.containing(local2_2_m80c02279c68b9bae)).isEmpty()) {
            return local1_1_m80c02279c68b9bae;
         }

         local1_1_m80c02279c68b9bae = local2_2_m80c02279c68b9bae;
      }

      return local2_2_m80c02279c68b9bae;
   }

   @Nullable
   private static Vec3 getTargetFlyPos(PathfinderMob arg0_m972672866e8c03e5, int arg1_m972672866e8c03e5, int arg2_m972672866e8c03e5) {
      Vec3 local3_1_m972672866e8c03e5 = arg0_m972672866e8c03e5.getViewVector(0.0F);
      return AirAndWaterRandomPos.getPos(
         arg0_m972672866e8c03e5,
         arg1_m972672866e8c03e5,
         arg2_m972672866e8c03e5,
         -2,
         local3_1_m972672866e8c03e5.x,
         local3_1_m972672866e8c03e5.z,
         (float) (Math.PI / 2)
      );
   }

   public static OneShot<PathfinderMob> stroll(float arg0_m959b39988a46cb48, boolean arg1_m959b39988a46cb48) {
      return strollFlyOrSwim(
         arg0_m959b39988a46cb48,
         arg0_m2e85408e7e9c7bf2 -> LandRandomPos.getPos(arg0_m2e85408e7e9c7bf2, 10, 7),
         arg1_m959b39988a46cb48 ? arg0_m349013af23ff0b60 -> true : arg0_mfa7880fe2ddc3bcd -> !arg0_mfa7880fe2ddc3bcd.isInWaterOrBubble()
      );
   }

   public static BehaviorControl<PathfinderMob> stroll(float arg0_mf7e9d0293adb510b, int arg1_mf7e9d0293adb510b, int arg2_mf7e9d0293adb510b) {
      return strollFlyOrSwim(
         arg0_mf7e9d0293adb510b,
         arg2_m582c094cda73596b -> LandRandomPos.getPos(arg2_m582c094cda73596b, arg1_mf7e9d0293adb510b, arg2_mf7e9d0293adb510b),
         arg0_m0a762996664abab5 -> true
      );
   }

   private static OneShot<PathfinderMob> strollFlyOrSwim(
      float arg0_m5b9e0691d6b839de, Function<PathfinderMob, Vec3> arg1_m5b9e0691d6b839de, Predicate<PathfinderMob> arg2_m5b9e0691d6b839de
   ) {
      return BehaviorBuilder.create(
         arg3_ma65b293b2ee59034 -> arg3_ma65b293b2ee59034.group(arg3_ma65b293b2ee59034.absent(MemoryModuleType.WALK_TARGET))
            .apply(
               arg3_ma65b293b2ee59034,
               arg3_md868ea1b0760a7b4 -> (arg4_ma35c86a61f2a306c, arg5_ma35c86a61f2a306c, arg6_ma35c86a61f2a306c) -> {
                  if (!arg2_m5b9e0691d6b839de.test(arg5_ma35c86a61f2a306c)) {
                     return false;
                  }

                  Optional<Vec3> local8_2_ma35c86a61f2a306c = Optional.ofNullable(arg1_m5b9e0691d6b839de.apply(arg5_ma35c86a61f2a306c));
                  arg3_md868ea1b0760a7b4.setOrErase(
                     local8_2_ma35c86a61f2a306c.map(arg1_m39ff49be7553b81e -> new WalkTarget(arg1_m39ff49be7553b81e, arg0_m5b9e0691d6b839de, 0))
                  );
                  return true;
               }
            )
      );
   }

   public static BehaviorControl<PathfinderMob> fly(float arg0_m8858371caa1fb114) {
      return strollFlyOrSwim(arg0_m8858371caa1fb114, arg0_m72f6a7a36a376509 -> getTargetFlyPos(arg0_m72f6a7a36a376509, 10, 7), arg0_mcd74627671de8c98 -> true);
   }
}
