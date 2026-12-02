package net.minecraft.world.level.gameevent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.Vec3;

public class GameEventDispatcher {
   private final ServerLevel level;

   public void post(Holder<GameEvent> arg0_m9a5e01295403b722, Vec3 arg1_m9a5e01295403b722, GameEvent.Context arg2_m9a5e01295403b722) {
      int local4_1_m9a5e01295403b722 = arg0_m9a5e01295403b722.value().notificationRadius();
      BlockPos local5_2_m9a5e01295403b722 = BlockPos.containing(arg1_m9a5e01295403b722);
      int local6_3_m9a5e01295403b722 = SectionPos.blockToSectionCoord(local5_2_m9a5e01295403b722.getX() - local4_1_m9a5e01295403b722);
      int local7_4_m9a5e01295403b722 = SectionPos.blockToSectionCoord(local5_2_m9a5e01295403b722.getY() - local4_1_m9a5e01295403b722);
      int local8_5_m9a5e01295403b722 = SectionPos.blockToSectionCoord(local5_2_m9a5e01295403b722.getZ() - local4_1_m9a5e01295403b722);
      int local9_6_m9a5e01295403b722 = SectionPos.blockToSectionCoord(local5_2_m9a5e01295403b722.getX() + local4_1_m9a5e01295403b722);
      int local10_7_m9a5e01295403b722 = SectionPos.blockToSectionCoord(local5_2_m9a5e01295403b722.getY() + local4_1_m9a5e01295403b722);
      int local11_8_m9a5e01295403b722 = SectionPos.blockToSectionCoord(local5_2_m9a5e01295403b722.getZ() + local4_1_m9a5e01295403b722);
      List<GameEvent.ListenerInfo> local12_9_m9a5e01295403b722 = new ArrayList<>();
      GameEventListenerRegistry.ListenerVisitor local13_10_m9a5e01295403b722 = (arg4_mc6f1e24f1a86d7e6, arg5_mc6f1e24f1a86d7e6) -> {
         if (arg4_mc6f1e24f1a86d7e6.getDeliveryMode() == GameEventListener.DeliveryMode.BY_DISTANCE) {
            local12_9_m9a5e01295403b722.add(
               new GameEvent.ListenerInfo(
                  arg0_m9a5e01295403b722, arg1_m9a5e01295403b722, arg2_m9a5e01295403b722, arg4_mc6f1e24f1a86d7e6, arg5_mc6f1e24f1a86d7e6
               )
            );
         } else {
            arg4_mc6f1e24f1a86d7e6.handleGameEvent(this.level, arg0_m9a5e01295403b722, arg2_m9a5e01295403b722, arg1_m9a5e01295403b722);
         }
      };
      boolean local14_11_m9a5e01295403b722 = false;

      for (int local15_12_m9a5e01295403b722 = local6_3_m9a5e01295403b722;
         local15_12_m9a5e01295403b722 <= local9_6_m9a5e01295403b722;
         local15_12_m9a5e01295403b722++
      ) {
         for (int local16_13_m9a5e01295403b722 = local8_5_m9a5e01295403b722;
            local16_13_m9a5e01295403b722 <= local11_8_m9a5e01295403b722;
            local16_13_m9a5e01295403b722++
         ) {
            ChunkAccess local17_14_m9a5e01295403b722 = this.level.getChunkSource().getChunkNow(local15_12_m9a5e01295403b722, local16_13_m9a5e01295403b722);
            if (local17_14_m9a5e01295403b722 != null) {
               for (int local18_15_m9a5e01295403b722 = local7_4_m9a5e01295403b722;
                  local18_15_m9a5e01295403b722 <= local10_7_m9a5e01295403b722;
                  local18_15_m9a5e01295403b722++
               ) {
                  local14_11_m9a5e01295403b722 |= local17_14_m9a5e01295403b722.getListenerRegistry(local18_15_m9a5e01295403b722)
                     .visitInRangeListeners(arg0_m9a5e01295403b722, arg1_m9a5e01295403b722, arg2_m9a5e01295403b722, local13_10_m9a5e01295403b722);
               }
            }
         }
      }

      if (!local12_9_m9a5e01295403b722.isEmpty()) {
         this.handleGameEventMessagesInQueue(local12_9_m9a5e01295403b722);
      }

      if (local14_11_m9a5e01295403b722) {
         DebugPackets.sendGameEventInfo(this.level, arg0_m9a5e01295403b722, arg1_m9a5e01295403b722);
      }
   }

   private void handleGameEventMessagesInQueue(List<GameEvent.ListenerInfo> arg0_m037252c53c4c8773) {
      Collections.sort(arg0_m037252c53c4c8773);

      for (GameEvent.ListenerInfo local3_2_m037252c53c4c8773 : arg0_m037252c53c4c8773) {
         GameEventListener local4_3_m037252c53c4c8773 = local3_2_m037252c53c4c8773.recipient();
         local4_3_m037252c53c4c8773.handleGameEvent(
            this.level, local3_2_m037252c53c4c8773.gameEvent(), local3_2_m037252c53c4c8773.context(), local3_2_m037252c53c4c8773.source()
         );
      }
   }

   public GameEventDispatcher(ServerLevel arg0_m0f55953a2d0c1050) {
      this.level = arg0_m0f55953a2d0c1050;
   }
}
