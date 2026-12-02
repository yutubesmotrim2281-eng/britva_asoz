package net.minecraft.world.entity;

import net.minecraft.world.entity.PlayerRideable;

public interface PlayerRideableJumping extends net.minecraft.world.entity.PlayerRideable {
   default int getJumpCooldown() {
      return 0;
   }

   void onPlayerJump(int var1);

   void handleStopJump();

   boolean canJump();

   void handleStartJump(int var1);
}
