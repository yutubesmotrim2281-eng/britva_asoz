package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public class LocateHidingPlace {
   public static OneShot<LivingEntity> create(int arg0_m8bab1408d0d37abe, float arg1_m8bab1408d0d37abe, int arg2_m8bab1408d0d37abe) {
      return BehaviorBuilder.create(
         arg3_m768eb3f055f081ee -> arg3_m768eb3f055f081ee.group(
               arg3_m768eb3f055f081ee.absent(MemoryModuleType.WALK_TARGET),
               arg3_m768eb3f055f081ee.registered(MemoryModuleType.HOME),
               arg3_m768eb3f055f081ee.registered(MemoryModuleType.HIDING_PLACE),
               arg3_m768eb3f055f081ee.registered(MemoryModuleType.PATH),
               arg3_m768eb3f055f081ee.registered(MemoryModuleType.LOOK_TARGET),
               arg3_m768eb3f055f081ee.registered(MemoryModuleType.BREED_TARGET),
               arg3_m768eb3f055f081ee.registered(MemoryModuleType.INTERACTION_TARGET)
            )
            .apply(
               arg3_m768eb3f055f081ee,
               (arg4_m89dad48380a9da2c, arg5_m89dad48380a9da2c, arg6_m89dad48380a9da2c, arg7_m89dad48380a9da2c, arg8_m89dad48380a9da2c, arg9_m89dad48380a9da2c, arg10_m89dad48380a9da2c) -> (arg11_m190c6c73d03a9760, arg12_m190c6c73d03a9760, arg13_m190c6c73d03a9760) -> {
                  arg11_m190c6c73d03a9760.getPoiManager()
                     .find(
                        arg0_m2b4d438ae87e502f -> arg0_m2b4d438ae87e502f.is(PoiTypes.HOME),
                        arg0_m69187f35f9fd9c3b -> true,
                        arg12_m190c6c73d03a9760.blockPosition(),
                        arg2_m8bab1408d0d37abe + 1,
                        PoiManager.Occupancy.ANY
                     )
                     .filter(arg2_m1df5e8289eb04a38 -> arg2_m1df5e8289eb04a38.closerToCenterThan(arg12_m190c6c73d03a9760.position(), arg2_m8bab1408d0d37abe))
                     .or(
                        () -> arg11_m190c6c73d03a9760.getPoiManager()
                           .getRandom(
                              arg0_mf7feaf681513bc3e -> arg0_mf7feaf681513bc3e.is(PoiTypes.HOME),
                              arg0_ma21ca49b4816bf32 -> true,
                              PoiManager.Occupancy.ANY,
                              arg12_m190c6c73d03a9760.blockPosition(),
                              arg0_m8bab1408d0d37abe,
                              arg12_m190c6c73d03a9760.getRandom()
                           )
                     )
                     .or(() -> arg3_m768eb3f055f081ee.<GlobalPos>tryGet(arg5_m89dad48380a9da2c).map(GlobalPos::pos))
                     .ifPresent(arg10_m8c427464f6c633f4 -> {
                        arg7_m89dad48380a9da2c.erase();
                        arg8_m89dad48380a9da2c.erase();
                        arg9_m89dad48380a9da2c.erase();
                        arg10_m89dad48380a9da2c.erase();
                        arg6_m89dad48380a9da2c.set(GlobalPos.of(arg11_m190c6c73d03a9760.dimension(), arg10_m8c427464f6c633f4));
                        if (!arg10_m8c427464f6c633f4.closerToCenterThan(arg12_m190c6c73d03a9760.position(), arg2_m8bab1408d0d37abe)) {
                           arg4_m89dad48380a9da2c.set(new WalkTarget(arg10_m8c427464f6c633f4, arg1_m8bab1408d0d37abe, arg2_m8bab1408d0d37abe));
                        }
                     });
                  return true;
               }
            )
      );
   }
}
