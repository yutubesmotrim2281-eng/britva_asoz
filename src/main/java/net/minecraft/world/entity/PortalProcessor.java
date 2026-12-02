package net.minecraft.world.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.portal.TeleportTransition;

public class PortalProcessor {
   private final Portal portal;
   private BlockPos entryPosition;
   private int portalTime;
   private boolean insidePortalThisTick;

   public int getPortalTime() {
      return this.portalTime;
   }

   public boolean isSamePortal(Portal arg0_m62ca8cbf75bc1cdd) {
      return this.portal == arg0_m62ca8cbf75bc1cdd;
   }

   public Portal.Transition getPortalLocalTransition() {
      return this.portal.getLocalTransition();
   }

   public BlockPos getEntryPosition() {
      return this.entryPosition;
   }

   public boolean isInsidePortalThisTick() {
      return this.insidePortalThisTick;
   }

   @Nullable
   public TeleportTransition getPortalDestination(ServerLevel arg0_m2e0d179b2b18dace, Entity arg1_m2e0d179b2b18dace) {
      return this.portal.getPortalDestination(arg0_m2e0d179b2b18dace, arg1_m2e0d179b2b18dace, this.entryPosition);
   }

   public void setAsInsidePortalThisTick(boolean arg0_m1fec1ae9be976044) {
      this.insidePortalThisTick = arg0_m1fec1ae9be976044;
   }

   public boolean hasExpired() {
      return this.portalTime <= 0;
   }

   public void updateEntryPosition(BlockPos arg0_m6a4bb0ed18f4301b) {
      this.entryPosition = arg0_m6a4bb0ed18f4301b;
   }

   private void decayTick() {
      this.portalTime = Math.max(this.portalTime - 4, 0);
   }

   public boolean processPortalTeleportation(ServerLevel arg0_me3b6a89f1f87440c, Entity arg1_me3b6a89f1f87440c, boolean arg2_me3b6a89f1f87440c) {
      if (!this.insidePortalThisTick) {
         this.decayTick();
         return false;
      } else {
         this.insidePortalThisTick = false;
         return arg2_me3b6a89f1f87440c && this.portalTime++ >= this.portal.getPortalTransitionTime(arg0_me3b6a89f1f87440c, arg1_me3b6a89f1f87440c);
      }
   }

   public PortalProcessor(Portal arg0_m9ffefb3fad2cb9c2, BlockPos arg1_m9ffefb3fad2cb9c2) {
      this.portal = arg0_m9ffefb3fad2cb9c2;
      this.entryPosition = arg1_m9ffefb3fad2cb9c2;
      this.insidePortalThisTick = true;
   }
}
