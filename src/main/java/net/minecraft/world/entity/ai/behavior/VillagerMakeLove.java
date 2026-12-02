package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.pathfinder.Path;

public class VillagerMakeLove extends Behavior<Villager> {
   private long birthTimestamp;

   private void giveBedToChild(ServerLevel arg0_mb6e3a02206bb5a17, Villager arg1_mb6e3a02206bb5a17, BlockPos arg2_mb6e3a02206bb5a17) {
      GlobalPos local4_1_mb6e3a02206bb5a17 = GlobalPos.of(arg0_mb6e3a02206bb5a17.dimension(), arg2_mb6e3a02206bb5a17);
      arg1_mb6e3a02206bb5a17.getBrain().setMemory(MemoryModuleType.HOME, local4_1_mb6e3a02206bb5a17);
   }

   private boolean isBreedingPossible(Villager arg0_m1a9f741777062a10) {
      Brain<Villager> local2_1_m1a9f741777062a10 = arg0_m1a9f741777062a10.getBrain();
      Optional<AgeableMob> local3_2_m1a9f741777062a10 = local2_1_m1a9f741777062a10.getMemory(MemoryModuleType.BREED_TARGET)
         .filter(arg0_mb59584359465b4a7 -> arg0_mb59584359465b4a7.getType() == EntityType.VILLAGER);
      return local3_2_m1a9f741777062a10.isEmpty()
         ? false
         : BehaviorUtils.targetIsValid(local2_1_m1a9f741777062a10, MemoryModuleType.BREED_TARGET, EntityType.VILLAGER)
            && arg0_m1a9f741777062a10.canBreed()
            && local3_2_m1a9f741777062a10.get().canBreed();
   }

   public VillagerMakeLove() {
      super(
         ImmutableMap.of(
            MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
         ),
         350,
         350
      );
   }

   protected void tick(ServerLevel arg0_m28c22fbdc1fe9243, Villager arg1_m28c22fbdc1fe9243, long arg2_m28c22fbdc1fe9243) {
      Villager local5_1_m28c22fbdc1fe9243 = (Villager)arg1_m28c22fbdc1fe9243.getBrain().getMemory(MemoryModuleType.BREED_TARGET).get();
      if (!(arg1_m28c22fbdc1fe9243.distanceToSqr(local5_1_m28c22fbdc1fe9243) > 5.0)) {
         BehaviorUtils.lockGazeAndWalkToEachOther(arg1_m28c22fbdc1fe9243, local5_1_m28c22fbdc1fe9243, 0.5F, 2);
         if (arg2_m28c22fbdc1fe9243 >= this.birthTimestamp) {
            arg1_m28c22fbdc1fe9243.eatAndDigestFood();
            local5_1_m28c22fbdc1fe9243.eatAndDigestFood();
            this.tryToGiveBirth(arg0_m28c22fbdc1fe9243, arg1_m28c22fbdc1fe9243, local5_1_m28c22fbdc1fe9243);
         } else if (arg1_m28c22fbdc1fe9243.getRandom().nextInt(35) == 0) {
            arg0_m28c22fbdc1fe9243.broadcastEntityEvent(local5_1_m28c22fbdc1fe9243, (byte)12);
            arg0_m28c22fbdc1fe9243.broadcastEntityEvent(arg1_m28c22fbdc1fe9243, (byte)12);
         }
      }
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m411edff6c547f63d, Villager arg1_m411edff6c547f63d) {
      return this.isBreedingPossible(arg1_m411edff6c547f63d);
   }

   protected boolean canStillUse(ServerLevel arg0_m9e32462490829157, Villager arg1_m9e32462490829157, long arg2_m9e32462490829157) {
      return arg2_m9e32462490829157 <= this.birthTimestamp && this.isBreedingPossible(arg1_m9e32462490829157);
   }

   private boolean canReach(Villager arg0_m94a8802f1115f59f, BlockPos arg1_m94a8802f1115f59f, Holder<PoiType> arg2_m94a8802f1115f59f) {
      Path local4_1_m94a8802f1115f59f = arg0_m94a8802f1115f59f.getNavigation().createPath(arg1_m94a8802f1115f59f, arg2_m94a8802f1115f59f.value().validRange());
      return local4_1_m94a8802f1115f59f != null && local4_1_m94a8802f1115f59f.canReach();
   }

   protected void stop(ServerLevel arg0_mfe25dd517658927b, Villager arg1_mfe25dd517658927b, long arg2_mfe25dd517658927b) {
      arg1_mfe25dd517658927b.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
   }

   protected void start(ServerLevel arg0_m0c0f1978133ef220, Villager arg1_m0c0f1978133ef220, long arg2_m0c0f1978133ef220) {
      AgeableMob local5_1_m0c0f1978133ef220 = arg1_m0c0f1978133ef220.getBrain().getMemory(MemoryModuleType.BREED_TARGET).get();
      BehaviorUtils.lockGazeAndWalkToEachOther(arg1_m0c0f1978133ef220, local5_1_m0c0f1978133ef220, 0.5F, 2);
      arg0_m0c0f1978133ef220.broadcastEntityEvent(local5_1_m0c0f1978133ef220, (byte)18);
      arg0_m0c0f1978133ef220.broadcastEntityEvent(arg1_m0c0f1978133ef220, (byte)18);
      int local6_2_m0c0f1978133ef220 = 275 + arg1_m0c0f1978133ef220.getRandom().nextInt(50);
      this.birthTimestamp = arg2_m0c0f1978133ef220 + local6_2_m0c0f1978133ef220;
   }

   private Optional<BlockPos> takeVacantBed(ServerLevel arg0_m36d1329fff89f336, Villager arg1_m36d1329fff89f336) {
      return arg0_m36d1329fff89f336.getPoiManager()
         .take(
            arg0_m0f15bb1cd8bb1174 -> arg0_m0f15bb1cd8bb1174.is(PoiTypes.HOME),
            (arg1_mf4e28d058ca280c2, arg2_mf4e28d058ca280c2) -> this.canReach(arg1_m36d1329fff89f336, arg2_mf4e28d058ca280c2, arg1_mf4e28d058ca280c2),
            arg1_m36d1329fff89f336.blockPosition(),
            48
         );
   }

   private void tryToGiveBirth(ServerLevel arg0_md12b8b65187291be, Villager arg1_md12b8b65187291be, Villager arg2_md12b8b65187291be) {
      Optional<BlockPos> local4_1_md12b8b65187291be = this.takeVacantBed(arg0_md12b8b65187291be, arg1_md12b8b65187291be);
      if (local4_1_md12b8b65187291be.isEmpty()) {
         arg0_md12b8b65187291be.broadcastEntityEvent(arg2_md12b8b65187291be, (byte)13);
         arg0_md12b8b65187291be.broadcastEntityEvent(arg1_md12b8b65187291be, (byte)13);
      } else {
         Optional<Villager> local5_3_md12b8b65187291be = this.breed(arg0_md12b8b65187291be, arg1_md12b8b65187291be, arg2_md12b8b65187291be);
         if (local5_3_md12b8b65187291be.isPresent()) {
            this.giveBedToChild(arg0_md12b8b65187291be, local5_3_md12b8b65187291be.get(), local4_1_md12b8b65187291be.get());
         } else {
            arg0_md12b8b65187291be.getPoiManager().release(local4_1_md12b8b65187291be.get());
            DebugPackets.sendPoiTicketCountPacket(arg0_md12b8b65187291be, local4_1_md12b8b65187291be.get());
         }
      }
   }

   private Optional<Villager> breed(ServerLevel arg0_m3d87bcbd05739b1e, Villager arg1_m3d87bcbd05739b1e, Villager arg2_m3d87bcbd05739b1e) {
      Villager local4_1_m3d87bcbd05739b1e = arg1_m3d87bcbd05739b1e.getBreedOffspring(arg0_m3d87bcbd05739b1e, arg2_m3d87bcbd05739b1e);
      if (local4_1_m3d87bcbd05739b1e == null) {
         return Optional.empty();
      }

      arg1_m3d87bcbd05739b1e.setAge(6000);
      arg2_m3d87bcbd05739b1e.setAge(6000);
      local4_1_m3d87bcbd05739b1e.setAge(-24000);
      local4_1_m3d87bcbd05739b1e.moveTo(arg1_m3d87bcbd05739b1e.getX(), arg1_m3d87bcbd05739b1e.getY(), arg1_m3d87bcbd05739b1e.getZ(), 0.0F, 0.0F);
      arg0_m3d87bcbd05739b1e.addFreshEntityWithPassengers(local4_1_m3d87bcbd05739b1e);
      arg0_m3d87bcbd05739b1e.broadcastEntityEvent(local4_1_m3d87bcbd05739b1e, (byte)12);
      return Optional.of(local4_1_m3d87bcbd05739b1e);
   }
}
