package net.minecraft.world.level.entity;

import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public interface EntityAccess {
   Stream<? extends EntityAccess> getSelfAndPassengers();

   boolean isAlwaysTicking();

   int getId();

   UUID getUUID();

   AABB getBoundingBox();

   void setRemoved(Entity.RemovalReason var1);

   boolean shouldBeSaved();

   Stream<? extends EntityAccess> getPassengersAndSelf();

   BlockPos blockPosition();

   void setLevelCallback(EntityInLevelCallback var1);
}
