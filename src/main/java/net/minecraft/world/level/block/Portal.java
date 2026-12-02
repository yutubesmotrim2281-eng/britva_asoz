package net.minecraft.world.level.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;

public interface Portal {
   default Portal.Transition getLocalTransition() {
      return Portal.Transition.NONE;
   }

   @Nullable
   TeleportTransition getPortalDestination(ServerLevel var1, Entity var2, BlockPos var3);

   default int getPortalTransitionTime(ServerLevel var1, Entity var2) {
      return 0;
   }

   enum Transition {
      CONFUSION,
      NONE;
   }
}
