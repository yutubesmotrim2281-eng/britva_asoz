package net.minecraft.world.entity.ai.navigation;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

public class WallClimberNavigation extends GroundPathNavigation {
   @Nullable
   private BlockPos pathToPosition;

   @Override
   public Path createPath(BlockPos arg0_m3ed1e51c33575663, int arg1_m3ed1e51c33575663) {
      this.pathToPosition = arg0_m3ed1e51c33575663;
      return super.createPath(arg0_m3ed1e51c33575663, arg1_m3ed1e51c33575663);
   }

   @Override
   public Path createPath(Entity arg0_mf92464d048a993f1, int arg1_mf92464d048a993f1) {
      this.pathToPosition = arg0_mf92464d048a993f1.blockPosition();
      return super.createPath(arg0_mf92464d048a993f1, arg1_mf92464d048a993f1);
   }

   public WallClimberNavigation(Mob arg0_mf2f90ff019e4fe20, Level arg1_mf2f90ff019e4fe20) {
      super(arg0_mf2f90ff019e4fe20, arg1_mf2f90ff019e4fe20);
   }

   @Override
   public void tick() {
      if (!this.isDone()) {
         super.tick();
      } else if (this.pathToPosition != null) {
         if (this.pathToPosition.closerToCenterThan(this.mob.position(), this.mob.getBbWidth())
            || this.mob.getY() > this.pathToPosition.getY()
               && BlockPos.containing(this.pathToPosition.getX(), this.mob.getY(), this.pathToPosition.getZ())
                  .closerToCenterThan(this.mob.position(), this.mob.getBbWidth())) {
            this.pathToPosition = null;
         } else {
            this.mob.getMoveControl().setWantedPosition(this.pathToPosition.getX(), this.pathToPosition.getY(), this.pathToPosition.getZ(), this.speedModifier);
         }
      }
   }

   @Override
   public boolean moveTo(Entity arg0_m6f6691a71deac4fd, double arg1_m6f6691a71deac4fd) {
      Path local4_1_m6f6691a71deac4fd = this.createPath(arg0_m6f6691a71deac4fd, 0);
      if (local4_1_m6f6691a71deac4fd != null) {
         return this.moveTo(local4_1_m6f6691a71deac4fd, arg1_m6f6691a71deac4fd);
      }

      this.pathToPosition = arg0_m6f6691a71deac4fd.blockPosition();
      this.speedModifier = arg1_m6f6691a71deac4fd;
      return true;
   }
}
