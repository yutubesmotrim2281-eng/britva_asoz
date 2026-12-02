package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class DragonTakeoffPhase extends AbstractDragonPhaseInstance {
   private boolean firstTick;
   @Nullable
   private Path currentPath;
   @Nullable
   private Vec3 targetLocation;

   private void findNewTarget() {
      int local1_1_m92253e1d788478f1 = this.dragon.findClosestNode();
      Vec3 local2_2_m92253e1d788478f1 = this.dragon.getHeadLookVector(1.0F);
      int local3_3_m92253e1d788478f1 = this.dragon.findClosestNode(-local2_2_m92253e1d788478f1.x * 40.0, 105.0, -local2_2_m92253e1d788478f1.z * 40.0);
      if (this.dragon.getDragonFight() != null && this.dragon.getDragonFight().getCrystalsAlive() > 0) {
         local3_3_m92253e1d788478f1 %= 12;
         if (local3_3_m92253e1d788478f1 < 0) {
            local3_3_m92253e1d788478f1 += 12;
         }
      } else {
         local3_3_m92253e1d788478f1 -= 12;
         local3_3_m92253e1d788478f1 &= 7;
         local3_3_m92253e1d788478f1 += 12;
      }

      this.currentPath = this.dragon.findPath(local1_1_m92253e1d788478f1, local3_3_m92253e1d788478f1, null);
      this.navigateToNextPathNode();
   }

   private void navigateToNextPathNode() {
      if (this.currentPath != null) {
         this.currentPath.advance();
         if (!this.currentPath.isDone()) {
            Vec3i local1_1_m753f132c6a53b8a6 = this.currentPath.getNextNodePos();
            this.currentPath.advance();

            double local2_3_m753f132c6a53b8a6;
            do {
               local2_3_m753f132c6a53b8a6 = local1_1_m753f132c6a53b8a6.getY() + this.dragon.getRandom().nextFloat() * 20.0F;
            } while (local2_3_m753f132c6a53b8a6 < local1_1_m753f132c6a53b8a6.getY());

            this.targetLocation = new Vec3(local1_1_m753f132c6a53b8a6.getX(), local2_3_m753f132c6a53b8a6, local1_1_m753f132c6a53b8a6.getZ());
         }
      }
   }

   @Override
   public void doServerTick(ServerLevel arg0_m889ddaa16d4d5c81) {
      if (!this.firstTick && this.currentPath != null) {
         BlockPos local2_1_m889ddaa16d4d5c81 = arg0_m889ddaa16d4d5c81.getHeightmapPos(
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.dragon.getFightOrigin())
         );
         if (!local2_1_m889ddaa16d4d5c81.closerToCenterThan(this.dragon.position(), 10.0)) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
         }
      } else {
         this.firstTick = false;
         this.findNewTarget();
      }
   }

   public DragonTakeoffPhase(EnderDragon arg0_m88080fd9e5a66904) {
      super(arg0_m88080fd9e5a66904);
   }

   @Override
   public void begin() {
      this.firstTick = true;
      this.currentPath = null;
      this.targetLocation = null;
   }

   @Override
   public EnderDragonPhase<DragonTakeoffPhase> getPhase() {
      return EnderDragonPhase.TAKEOFF;
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }
}
