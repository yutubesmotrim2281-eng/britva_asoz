package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import org.apache.commons.lang3.mutable.MutableLong;

public class StrollToPoiList {
   public static BehaviorControl<Villager> create(
      MemoryModuleType<List<GlobalPos>> arg0_m71f371efda70206f,
      float arg1_m71f371efda70206f,
      int arg2_m71f371efda70206f,
      int arg3_m71f371efda70206f,
      MemoryModuleType<GlobalPos> arg4_m71f371efda70206f
   ) {
      MutableLong local5_1_m71f371efda70206f = new MutableLong(0L);
      return BehaviorBuilder.create(
         arg6_m3da0c94cb76f1798 -> arg6_m3da0c94cb76f1798.group(
               arg6_m3da0c94cb76f1798.registered(MemoryModuleType.WALK_TARGET),
               arg6_m3da0c94cb76f1798.present(arg0_m71f371efda70206f),
               arg6_m3da0c94cb76f1798.present(arg4_m71f371efda70206f)
            )
            .apply(
               arg6_m3da0c94cb76f1798,
               (arg5_m48005284fe0360df, arg6_m48005284fe0360df, arg7_m48005284fe0360df) -> (arg8_m4f239a98c4b0b2d2, arg9_m4f239a98c4b0b2d2, arg10_m4f239a98c4b0b2d2) -> {
                  List<GlobalPos> local12_1_m4f239a98c4b0b2d2 = arg6_m3da0c94cb76f1798.get(arg6_m48005284fe0360df);
                  GlobalPos local13_2_m4f239a98c4b0b2d2 = arg6_m3da0c94cb76f1798.get(arg7_m48005284fe0360df);
                  if (local12_1_m4f239a98c4b0b2d2.isEmpty()) {
                     return false;
                  }

                  GlobalPos local14_4_m4f239a98c4b0b2d2 = local12_1_m4f239a98c4b0b2d2.get(
                     arg8_m4f239a98c4b0b2d2.getRandom().nextInt(local12_1_m4f239a98c4b0b2d2.size())
                  );
                  if (local14_4_m4f239a98c4b0b2d2 != null
                     && arg8_m4f239a98c4b0b2d2.dimension() == local14_4_m4f239a98c4b0b2d2.dimension()
                     && local13_2_m4f239a98c4b0b2d2.pos().closerToCenterThan(arg9_m4f239a98c4b0b2d2.position(), arg3_m71f371efda70206f)) {
                     if (arg10_m4f239a98c4b0b2d2 > local5_1_m71f371efda70206f.getValue()) {
                        arg5_m48005284fe0360df.set(new WalkTarget(local14_4_m4f239a98c4b0b2d2.pos(), arg1_m71f371efda70206f, arg2_m71f371efda70206f));
                        local5_1_m71f371efda70206f.setValue(arg10_m4f239a98c4b0b2d2 + 100L);
                     }

                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
