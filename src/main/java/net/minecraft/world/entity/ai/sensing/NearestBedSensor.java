package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.pathfinder.Path;

public class NearestBedSensor extends Sensor<Mob> {
   private static final int CACHE_TIMEOUT = 40;
   private static final int BATCH_SIZE = 5;
   private static final int RATE = 20;
   private final Long2LongMap batchCache = new Long2LongOpenHashMap();
   private int triedCount;
   private long lastUpdate;

   protected void doTick(ServerLevel arg0_m6bbb487caa44d268, Mob arg1_m6bbb487caa44d268) {
      if (arg1_m6bbb487caa44d268.isBaby()) {
         this.triedCount = 0;
         this.lastUpdate = arg0_m6bbb487caa44d268.getGameTime() + arg0_m6bbb487caa44d268.getRandom().nextInt(20);
         PoiManager local3_1_m6bbb487caa44d268 = arg0_m6bbb487caa44d268.getPoiManager();
         Predicate<BlockPos> local4_2_m6bbb487caa44d268 = arg0_m19ade7c52b7b1464 -> {
            long local2_1_m19ade7c52b7b1464 = arg0_m19ade7c52b7b1464.asLong();
            if (this.batchCache.containsKey(local2_1_m19ade7c52b7b1464)) {
               return false;
            }

            if (++this.triedCount >= 5) {
               return false;
            }

            this.batchCache.put(local2_1_m19ade7c52b7b1464, this.lastUpdate + 40L);
            return true;
         };
         Set<Pair<Holder<PoiType>, BlockPos>> local5_3_m6bbb487caa44d268 = local3_1_m6bbb487caa44d268.findAllWithType(
               arg0_m7c351d00c26ccd96 -> arg0_m7c351d00c26ccd96.is(PoiTypes.HOME),
               local4_2_m6bbb487caa44d268,
               arg1_m6bbb487caa44d268.blockPosition(),
               48,
               PoiManager.Occupancy.ANY
            )
            .collect(Collectors.toSet());
         Path local6_4_m6bbb487caa44d268 = AcquirePoi.findPathToPois(arg1_m6bbb487caa44d268, local5_3_m6bbb487caa44d268);
         if (local6_4_m6bbb487caa44d268 != null && local6_4_m6bbb487caa44d268.canReach()) {
            BlockPos local7_5_m6bbb487caa44d268 = local6_4_m6bbb487caa44d268.getTarget();
            Optional<Holder<PoiType>> local8_6_m6bbb487caa44d268 = local3_1_m6bbb487caa44d268.getType(local7_5_m6bbb487caa44d268);
            if (local8_6_m6bbb487caa44d268.isPresent()) {
               arg1_m6bbb487caa44d268.getBrain().setMemory(MemoryModuleType.NEAREST_BED, local7_5_m6bbb487caa44d268);
            }
         } else if (this.triedCount < 5) {
            this.batchCache.long2LongEntrySet().removeIf(arg0_m360582d691527090 -> arg0_m360582d691527090.getLongValue() < this.lastUpdate);
         }
      }
   }

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(MemoryModuleType.NEAREST_BED);
   }

   public NearestBedSensor() {
      super(20);
   }
}
