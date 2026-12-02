package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class ValidateNearbyPoi {
   private static final int MAX_DISTANCE = 16;

   private static boolean bedIsOccupied(ServerLevel arg0_mda54546769c211b7, BlockPos arg1_mda54546769c211b7, LivingEntity arg2_mda54546769c211b7) {
      BlockState local3_1_mda54546769c211b7 = arg0_mda54546769c211b7.getBlockState(arg1_mda54546769c211b7);
      return local3_1_mda54546769c211b7.is(BlockTags.BEDS) && local3_1_mda54546769c211b7.getValue(BedBlock.OCCUPIED) && !arg2_mda54546769c211b7.isSleeping();
   }

   public static BehaviorControl<LivingEntity> create(Predicate<Holder<PoiType>> arg0_mfb74c8e76a02d12e, MemoryModuleType<GlobalPos> arg1_mfb74c8e76a02d12e) {
      return BehaviorBuilder.create(
         arg2_m42fdfa70122a15d1 -> arg2_m42fdfa70122a15d1.group(arg2_m42fdfa70122a15d1.present(arg1_mfb74c8e76a02d12e))
            .apply(
               arg2_m42fdfa70122a15d1,
               arg2_mb86d44e21bf00a1f -> (arg3_ma87bfa275ddc77a8, arg4_ma87bfa275ddc77a8, arg5_ma87bfa275ddc77a8) -> {
                  GlobalPos local7_1_ma87bfa275ddc77a8 = arg2_m42fdfa70122a15d1.get(arg2_mb86d44e21bf00a1f);
                  BlockPos local8_2_ma87bfa275ddc77a8 = local7_1_ma87bfa275ddc77a8.pos();
                  if (arg3_ma87bfa275ddc77a8.dimension() == local7_1_ma87bfa275ddc77a8.dimension()
                     && local8_2_ma87bfa275ddc77a8.closerToCenterThan(arg4_ma87bfa275ddc77a8.position(), 16.0)) {
                     ServerLevel local9_3_ma87bfa275ddc77a8 = arg3_ma87bfa275ddc77a8.getServer().getLevel(local7_1_ma87bfa275ddc77a8.dimension());
                     if (local9_3_ma87bfa275ddc77a8 == null
                        || !local9_3_ma87bfa275ddc77a8.getPoiManager().exists(local8_2_ma87bfa275ddc77a8, arg0_mfb74c8e76a02d12e)) {
                        arg2_mb86d44e21bf00a1f.erase();
                     } else if (bedIsOccupied(local9_3_ma87bfa275ddc77a8, local8_2_ma87bfa275ddc77a8, arg4_ma87bfa275ddc77a8)) {
                        arg2_mb86d44e21bf00a1f.erase();
                        if (!bedIsOccupiedByVillager(local9_3_ma87bfa275ddc77a8, local8_2_ma87bfa275ddc77a8)) {
                           arg3_ma87bfa275ddc77a8.getPoiManager().release(local8_2_ma87bfa275ddc77a8);
                           DebugPackets.sendPoiTicketCountPacket(arg3_ma87bfa275ddc77a8, local8_2_ma87bfa275ddc77a8);
                        }
                     }

                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }

   private static boolean bedIsOccupiedByVillager(ServerLevel arg0_m80433b29313b4c37, BlockPos arg1_m80433b29313b4c37) {
      List<Villager> local2_1_m80433b29313b4c37 = arg0_m80433b29313b4c37.getEntitiesOfClass(
         Villager.class, new AABB(arg1_m80433b29313b4c37), LivingEntity::isSleeping
      );
      return !local2_1_m80433b29313b4c37.isEmpty();
   }
}
