package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableLong;

public class SetClosestHomeAsWalkTarget {
   private static final int CACHE_TIMEOUT = 40;
   private static final int BATCH_SIZE = 5;
   private static final int RATE = 20;
   private static final int OK_DISTANCE_SQR = 4;

   public static BehaviorControl<PathfinderMob> create(float arg0_m9f29f94601a71ecb) {
      Long2LongMap local1_1_m9f29f94601a71ecb = new Long2LongOpenHashMap();
      MutableLong local2_2_m9f29f94601a71ecb = new MutableLong(0L);
      return BehaviorBuilder.create(
         arg3_me65d44a692a22d8b -> arg3_me65d44a692a22d8b.group(
               arg3_me65d44a692a22d8b.absent(MemoryModuleType.WALK_TARGET), arg3_me65d44a692a22d8b.absent(MemoryModuleType.HOME)
            )
            .apply(
               arg3_me65d44a692a22d8b,
               (arg3_mc93467fffc3b9178, arg4_mc93467fffc3b9178) -> (arg4_m699a6438245d83cb, arg5_m699a6438245d83cb, arg6_m699a6438245d83cb) -> {
                  if (arg4_m699a6438245d83cb.getGameTime() - local2_2_m9f29f94601a71ecb.getValue() < 20L) {
                     return false;
                  }

                  PoiManager local8_2_m699a6438245d83cb = arg4_m699a6438245d83cb.getPoiManager();
                  Optional<BlockPos> local9_3_m699a6438245d83cb = local8_2_m699a6438245d83cb.findClosest(
                     arg0_mf4126a97259e07b9 -> arg0_mf4126a97259e07b9.is(PoiTypes.HOME), arg5_m699a6438245d83cb.blockPosition(), 48, PoiManager.Occupancy.ANY
                  );
                  if (!local9_3_m699a6438245d83cb.isEmpty() && !(local9_3_m699a6438245d83cb.get().distSqr(arg5_m699a6438245d83cb.blockPosition()) <= 4.0)) {
                     MutableInt local10_4_m699a6438245d83cb = new MutableInt(0);
                     local2_2_m9f29f94601a71ecb.setValue(arg4_m699a6438245d83cb.getGameTime() + arg4_m699a6438245d83cb.getRandom().nextInt(20));
                     Predicate<BlockPos> local11_5_m699a6438245d83cb = arg3_maa2084b28e694317 -> {
                        long local4_1_maa2084b28e694317 = arg3_maa2084b28e694317.asLong();
                        if (local1_1_m9f29f94601a71ecb.containsKey(local4_1_maa2084b28e694317)) {
                           return false;
                        }

                        if (local10_4_m699a6438245d83cb.incrementAndGet() >= 5) {
                           return false;
                        }

                        local1_1_m9f29f94601a71ecb.put(local4_1_maa2084b28e694317, local2_2_m9f29f94601a71ecb.getValue() + 40L);
                        return true;
                     };
                     Set<Pair<Holder<PoiType>, BlockPos>> local12_6_m699a6438245d83cb = local8_2_m699a6438245d83cb.findAllWithType(
                           arg0_m8d31dab46150a539 -> arg0_m8d31dab46150a539.is(PoiTypes.HOME),
                           local11_5_m699a6438245d83cb,
                           arg5_m699a6438245d83cb.blockPosition(),
                           48,
                           PoiManager.Occupancy.ANY
                        )
                        .collect(Collectors.toSet());
                     Path local13_7_m699a6438245d83cb = AcquirePoi.findPathToPois(arg5_m699a6438245d83cb, local12_6_m699a6438245d83cb);
                     if (local13_7_m699a6438245d83cb != null && local13_7_m699a6438245d83cb.canReach()) {
                        BlockPos local14_8_m699a6438245d83cb = local13_7_m699a6438245d83cb.getTarget();
                        Optional<Holder<PoiType>> local15_9_m699a6438245d83cb = local8_2_m699a6438245d83cb.getType(local14_8_m699a6438245d83cb);
                        if (local15_9_m699a6438245d83cb.isPresent()) {
                           arg3_mc93467fffc3b9178.set(new WalkTarget(local14_8_m699a6438245d83cb, arg0_m9f29f94601a71ecb, 1));
                           DebugPackets.sendPoiTicketCountPacket(arg4_m699a6438245d83cb, local14_8_m699a6438245d83cb);
                        }
                     } else if (local10_4_m699a6438245d83cb.getValue() < 5) {
                        local1_1_m9f29f94601a71ecb.long2LongEntrySet()
                           .removeIf(arg1_m40c909e79066280d -> arg1_m40c909e79066280d.getLongValue() < local2_2_m9f29f94601a71ecb.getValue());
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
