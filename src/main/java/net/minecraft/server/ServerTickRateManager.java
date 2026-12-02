package net.minecraft.server;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTickingStatePacket;
import net.minecraft.network.protocol.game.ClientboundTickingStepPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TimeUtil;
import net.minecraft.world.TickRateManager;

public class ServerTickRateManager extends TickRateManager {
   private long remainingSprintTicks = 0L;
   private long sprintTickStartTime = 0L;
   private long sprintTimeSpend = 0L;
   private long scheduledCurrentSprintTicks = 0L;
   private boolean previousIsFrozen = false;
   private final MinecraftServer server;

   public boolean stepGameIfPaused(int arg0_m7cf81269f572e9f0) {
      if (!this.isFrozen()) {
         return false;
      }

      this.frozenTicksToRun = arg0_m7cf81269f572e9f0;
      this.updateStepTicks();
      return true;
   }

   public boolean stopSprinting() {
      if (this.remainingSprintTicks > 0L) {
         this.finishTickSprint();
         return true;
      } else {
         return false;
      }
   }

   private void updateStepTicks() {
      this.server.getPlayerList().broadcastAll(ClientboundTickingStepPacket.from(this));
   }

   public boolean checkShouldSprintThisTick() {
      if (!this.runGameElements) {
         return false;
      } else if (this.remainingSprintTicks > 0L) {
         this.sprintTickStartTime = System.nanoTime();
         this.remainingSprintTicks--;
         return true;
      } else {
         this.finishTickSprint();
         return false;
      }
   }

   public boolean requestGameToSprint(int arg0_m9522b38254ca5976) {
      boolean local2_3_m9522b38254ca5976 = this.remainingSprintTicks > 0L;
      this.sprintTimeSpend = 0L;
      this.scheduledCurrentSprintTicks = arg0_m9522b38254ca5976;
      this.remainingSprintTicks = arg0_m9522b38254ca5976;
      this.previousIsFrozen = this.isFrozen();
      this.setFrozen(false);
      return local2_3_m9522b38254ca5976;
   }

   public boolean isSprinting() {
      return this.scheduledCurrentSprintTicks > 0L;
   }

   public ServerTickRateManager(MinecraftServer arg0_mf1c61a851488804e) {
      this.server = arg0_mf1c61a851488804e;
   }

   public void updateJoiningPlayer(ServerPlayer arg0_m709ee01a75565f62) {
      arg0_m709ee01a75565f62.connection.send(ClientboundTickingStatePacket.from(this));
      arg0_m709ee01a75565f62.connection.send(ClientboundTickingStepPacket.from(this));
   }

   public boolean stopStepping() {
      if (this.frozenTicksToRun > 0) {
         this.frozenTicksToRun = 0;
         this.updateStepTicks();
         return true;
      } else {
         return false;
      }
   }

   private void finishTickSprint() {
      long local1_1_m2d3d4abeb12d34ef = this.scheduledCurrentSprintTicks - this.remainingSprintTicks;
      double local3_2_m2d3d4abeb12d34ef = Math.max(1.0, this.sprintTimeSpend) / TimeUtil.NANOSECONDS_PER_MILLISECOND;
      int local5_3_m2d3d4abeb12d34ef = (int)(TimeUtil.MILLISECONDS_PER_SECOND * local1_1_m2d3d4abeb12d34ef / local3_2_m2d3d4abeb12d34ef);
      String local6_6_m2d3d4abeb12d34ef = String.format(
         "%.2f", local1_1_m2d3d4abeb12d34ef == 0L ? this.millisecondsPerTick() : local3_2_m2d3d4abeb12d34ef / local1_1_m2d3d4abeb12d34ef
      );
      this.scheduledCurrentSprintTicks = 0L;
      this.sprintTimeSpend = 0L;
      this.server
         .createCommandSourceStack()
         .sendSuccess(() -> Component.translatable("commands.tick.sprint.report", local5_3_m2d3d4abeb12d34ef, local6_6_m2d3d4abeb12d34ef), true);
      this.remainingSprintTicks = 0L;
      this.setFrozen(this.previousIsFrozen);
      this.server.onTickRateChanged();
   }

   public void endTickWork() {
      this.sprintTimeSpend = this.sprintTimeSpend + (System.nanoTime() - this.sprintTickStartTime);
   }

   @Override
   public void setFrozen(boolean arg0_mdd88a2a1bca78e72) {
      super.setFrozen(arg0_mdd88a2a1bca78e72);
      this.updateStateToClients();
   }

   private void updateStateToClients() {
      this.server.getPlayerList().broadcastAll(ClientboundTickingStatePacket.from(this));
   }

   @Override
   public void setTickRate(float arg0_m731b83391c8eaeed) {
      super.setTickRate(arg0_m731b83391c8eaeed);
      this.server.onTickRateChanged();
      this.updateStateToClients();
   }
}
