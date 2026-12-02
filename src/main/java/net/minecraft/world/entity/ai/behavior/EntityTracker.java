package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.phys.Vec3;

public class EntityTracker implements PositionTracker {
   private final Entity entity;
   private final boolean trackEyeHeight;

   @Override
   public Vec3 currentPosition() {
      return this.trackEyeHeight ? this.entity.position().add(0.0, this.entity.getEyeHeight(), 0.0) : this.entity.position();
   }

   @Override
   public String toString() {
      return "EntityTracker for " + this.entity;
   }

   public Entity getEntity() {
      return this.entity;
   }

   @Override
   public BlockPos currentBlockPosition() {
      return this.entity.blockPosition();
   }

   @Override
   public boolean isVisibleBy(LivingEntity arg0_m818b1c1c9fe459c0) {
      if (this.entity instanceof LivingEntity local2_1_m818b1c1c9fe459c0) {
         if (!local2_1_m818b1c1c9fe459c0.isAlive()) {
            return false;
         }

         Optional<NearestVisibleLivingEntities> local3_3_m818b1c1c9fe459c0 = arg0_m818b1c1c9fe459c0.getBrain()
            .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
         return local3_3_m818b1c1c9fe459c0.isPresent() && local3_3_m818b1c1c9fe459c0.get().contains(local2_1_m818b1c1c9fe459c0);
      } else {
         return true;
      }
   }

   public EntityTracker(Entity arg0_m00bd10cca43317b8, boolean arg1_m00bd10cca43317b8) {
      this.entity = arg0_m00bd10cca43317b8;
      this.trackEyeHeight = arg1_m00bd10cca43317b8;
   }
}
