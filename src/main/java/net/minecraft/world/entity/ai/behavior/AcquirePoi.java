package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableLong;

public class AcquirePoi {
   public static final int SCAN_RANGE = 48;

   @Nullable
   public static Path findPathToPois(Mob arg0_me0184a1f1c31ec54, Set<Pair<Holder<PoiType>, BlockPos>> arg1_me0184a1f1c31ec54) {
      if (arg1_me0184a1f1c31ec54.isEmpty()) {
         return null;
      }

      Set<BlockPos> local2_2_me0184a1f1c31ec54 = new HashSet<>();
      int local3_3_me0184a1f1c31ec54 = 1;

      for (Pair<Holder<PoiType>, BlockPos> local5_5_me0184a1f1c31ec54 : arg1_me0184a1f1c31ec54) {
         local3_3_me0184a1f1c31ec54 = Math.max(local3_3_me0184a1f1c31ec54, local5_5_me0184a1f1c31ec54.getFirst().value().validRange());
         local2_2_me0184a1f1c31ec54.add(local5_5_me0184a1f1c31ec54.getSecond());
      }

      return arg0_me0184a1f1c31ec54.getNavigation().createPath(local2_2_me0184a1f1c31ec54, local3_3_me0184a1f1c31ec54);
   }

   public static BehaviorControl<PathfinderMob> create(
      Predicate<Holder<PoiType>> arg0_m0f362833da210018,
      MemoryModuleType<GlobalPos> arg1_m0f362833da210018,
      MemoryModuleType<GlobalPos> arg2_m0f362833da210018,
      boolean arg3_m0f362833da210018,
      Optional<Byte> arg4_m0f362833da210018,
      BiPredicate<ServerLevel, BlockPos> arg5_m0f362833da210018
   ) {
      int local6_1_m0f362833da210018 = 5;
      int local7_2_m0f362833da210018 = 20;
      MutableLong local8_3_m0f362833da210018 = new MutableLong(0L);
      Long2ObjectMap<AcquirePoi.JitteredLinearRetry> local9_4_m0f362833da210018 = new Long2ObjectOpenHashMap<>();
      OneShot<PathfinderMob> local10_5_m0f362833da210018 = BehaviorBuilder.create(
         arg7_m572f9db1520ec3c2 -> arg7_m572f9db1520ec3c2.group(arg7_m572f9db1520ec3c2.absent(arg2_m0f362833da210018))
            .apply(
               arg7_m572f9db1520ec3c2,
               arg6_m11315599ef2c3a15 -> (arg7_m85662eeff55f237f, arg8_m85662eeff55f237f, arg9_m85662eeff55f237f) -> {
                  if (arg3_m0f362833da210018 && arg8_m85662eeff55f237f.isBaby()) {
                     return false;
                  }

                  if (local8_3_m0f362833da210018.getValue() == 0L) {
                     local8_3_m0f362833da210018.setValue(arg7_m85662eeff55f237f.getGameTime() + arg7_m85662eeff55f237f.random.nextInt(20));
                     return false;
                  }

                  if (arg7_m85662eeff55f237f.getGameTime() < local8_3_m0f362833da210018.getValue()) {
                     return false;
                  }

                  local8_3_m0f362833da210018.setValue(arg9_m85662eeff55f237f + 20L + arg7_m85662eeff55f237f.getRandom().nextInt(20));
                  PoiManager local11_4_m85662eeff55f237f = arg7_m85662eeff55f237f.getPoiManager();
                  local9_4_m0f362833da210018.long2ObjectEntrySet()
                     .removeIf(arg1_mc4f7022889ac4777 -> !arg1_mc4f7022889ac4777.getValue().isStillValid(arg9_m85662eeff55f237f));
                  Predicate<BlockPos> local12_5_m85662eeff55f237f = arg2_md6628f9fc2089ac4 -> {
                     AcquirePoi.JitteredLinearRetry local4_1_md6628f9fc2089ac4 = local9_4_m0f362833da210018.get(arg2_md6628f9fc2089ac4.asLong());
                     if (local4_1_md6628f9fc2089ac4 == null) {
                        return true;
                     }

                     if (!local4_1_md6628f9fc2089ac4.shouldRetry(arg9_m85662eeff55f237f)) {
                        return false;
                     }

                     local4_1_md6628f9fc2089ac4.markAttempt(arg9_m85662eeff55f237f);
                     return true;
                  };
                  Set<Pair<Holder<PoiType>, BlockPos>> local13_6_m85662eeff55f237f = local11_4_m85662eeff55f237f.findAllClosestFirstWithType(
                        arg0_m0f362833da210018, local12_5_m85662eeff55f237f, arg8_m85662eeff55f237f.blockPosition(), 48, PoiManager.Occupancy.HAS_SPACE
                     )
                     .limit(5L)
                     .filter(arg2_me70fd23660cdddfc -> arg5_m0f362833da210018.test(arg7_m85662eeff55f237f, arg2_me70fd23660cdddfc.getSecond()))
                     .collect(Collectors.toSet());
                  Path local14_7_m85662eeff55f237f = findPathToPois(arg8_m85662eeff55f237f, local13_6_m85662eeff55f237f);
                  if (local14_7_m85662eeff55f237f != null && local14_7_m85662eeff55f237f.canReach()) {
                     BlockPos local15_8_m85662eeff55f237f = local14_7_m85662eeff55f237f.getTarget();
                     local11_4_m85662eeff55f237f.getType(local15_8_m85662eeff55f237f)
                        .ifPresent(
                           arg8_mf74cd0b8fdcadc92 -> {
                              local11_4_m85662eeff55f237f.take(
                                 arg0_m0f362833da210018,
                                 (arg1_m392e60b8b0c7a92d, arg2_m392e60b8b0c7a92d) -> arg2_m392e60b8b0c7a92d.equals(local15_8_m85662eeff55f237f),
                                 local15_8_m85662eeff55f237f,
                                 1
                              );
                              arg6_m11315599ef2c3a15.set(GlobalPos.of(arg7_m85662eeff55f237f.dimension(), local15_8_m85662eeff55f237f));
                              arg4_m0f362833da210018.ifPresent(
                                 arg2_mce62d6a547504b82 -> arg7_m85662eeff55f237f.broadcastEntityEvent(arg8_m85662eeff55f237f, arg2_mce62d6a547504b82)
                              );
                              local9_4_m0f362833da210018.clear();
                              DebugPackets.sendPoiTicketCountPacket(arg7_m85662eeff55f237f, local15_8_m85662eeff55f237f);
                           }
                        );
                  } else {
                     for (Pair<Holder<PoiType>, BlockPos> local16_12_m85662eeff55f237f : local13_6_m85662eeff55f237f) {
                        local9_4_m0f362833da210018.computeIfAbsent(
                           local16_12_m85662eeff55f237f.getSecond().asLong(),
                           arg2_m65cec8d8e9b679f3 -> new AcquirePoi.JitteredLinearRetry(arg7_m85662eeff55f237f.random, arg9_m85662eeff55f237f)
                        );
                     }
                  }

                  return true;
               }
            )
      );
      return arg2_m0f362833da210018 == arg1_m0f362833da210018
         ? local10_5_m0f362833da210018
         : BehaviorBuilder.create(
            arg2_mff2cfe3a305247dd -> arg2_mff2cfe3a305247dd.group(arg2_mff2cfe3a305247dd.absent(arg1_m0f362833da210018))
               .apply(arg2_mff2cfe3a305247dd, arg1_m4102246d046a7ed7 -> local10_5_m0f362833da210018)
         );
   }

   public static BehaviorControl<PathfinderMob> create(
      Predicate<Holder<PoiType>> arg0_m8ef50e791a626067,
      MemoryModuleType<GlobalPos> arg1_m8ef50e791a626067,
      boolean arg2_m8ef50e791a626067,
      Optional<Byte> arg3_m8ef50e791a626067,
      BiPredicate<ServerLevel, BlockPos> arg4_m8ef50e791a626067
   ) {
      return create(
         arg0_m8ef50e791a626067, arg1_m8ef50e791a626067, arg1_m8ef50e791a626067, arg2_m8ef50e791a626067, arg3_m8ef50e791a626067, arg4_m8ef50e791a626067
      );
   }

   public static BehaviorControl<PathfinderMob> create(
      Predicate<Holder<PoiType>> arg0_m3b6a1cd7c126c304,
      MemoryModuleType<GlobalPos> arg1_m3b6a1cd7c126c304,
      boolean arg2_m3b6a1cd7c126c304,
      Optional<Byte> arg3_m3b6a1cd7c126c304
   ) {
      return create(
         arg0_m3b6a1cd7c126c304,
         arg1_m3b6a1cd7c126c304,
         arg1_m3b6a1cd7c126c304,
         arg2_m3b6a1cd7c126c304,
         arg3_m3b6a1cd7c126c304,
         (arg0_med326ee93328645a, arg1_med326ee93328645a) -> true
      );
   }

   static class JitteredLinearRetry {
      private static final int MIN_INTERVAL_INCREASE = 40;
      private static final int MAX_INTERVAL_INCREASE = 80;
      private static final int MAX_RETRY_PATHFINDING_INTERVAL = 400;
      private final RandomSource random;
      private long previousAttemptTimestamp;
      private long nextScheduledAttemptTimestamp;
      private int currentDelay;

      JitteredLinearRetry(RandomSource arg0_mae99676cf8a5e42a, long arg1_mae99676cf8a5e42a) {
         this.random = arg0_mae99676cf8a5e42a;
         this.markAttempt(arg1_mae99676cf8a5e42a);
      }

      public void markAttempt(long arg0_mae49b758e54af2f4) {
         this.previousAttemptTimestamp = arg0_mae49b758e54af2f4;
         int local3_1_mae49b758e54af2f4 = this.currentDelay + this.random.nextInt(40) + 40;
         this.currentDelay = Math.min(local3_1_mae49b758e54af2f4, 400);
         this.nextScheduledAttemptTimestamp = arg0_mae49b758e54af2f4 + this.currentDelay;
      }

      @Override
      public String toString() {
         return "RetryMarker{, previousAttemptAt="
            + this.previousAttemptTimestamp
            + ", nextScheduledAttemptAt="
            + this.nextScheduledAttemptTimestamp
            + ", currentDelay="
            + this.currentDelay
            + "}";
      }

      public boolean isStillValid(long arg0_m23d20bd5a73f6c32) {
         return arg0_m23d20bd5a73f6c32 - this.previousAttemptTimestamp < 400L;
      }

      public boolean shouldRetry(long arg0_m3deeb0856ca01d34) {
         return arg0_m3deeb0856ca01d34 >= this.nextScheduledAttemptTimestamp;
      }
   }
}
