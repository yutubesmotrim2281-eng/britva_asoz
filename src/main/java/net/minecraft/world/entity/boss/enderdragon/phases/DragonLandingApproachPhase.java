package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class DragonLandingApproachPhase extends AbstractDragonPhaseInstance {
   private static final TargetingConditions NEAR_EGG_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();
   @Nullable
   private Path currentPath;
   @Nullable
   private Vec3 targetLocation;

   @Override
   public void begin() {
      this.currentPath = null;
      this.targetLocation = null;
   }

   @Override
   public void doServerTick(ServerLevel arg0_me15e41222f648206) {
      double local2_3_me15e41222f648206 = this.targetLocation == null
         ? 0.0
         : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
      if (local2_3_me15e41222f648206 < 100.0 || local2_3_me15e41222f648206 > 22500.0 || this.dragon.horizontalCollision || this.dragon.verticalCollision) {
         this.findNewTarget(arg0_me15e41222f648206);
      }
   }

   private void findNewTarget(ServerLevel arg0_m8d82fc54487bfdfd) {
      if (this.currentPath == null || this.currentPath.isDone()) {
         int local2_2_m8d82fc54487bfdfd = this.dragon.findClosestNode();
         BlockPos local3_3_m8d82fc54487bfdfd = arg0_m8d82fc54487bfdfd.getHeightmapPos(
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.dragon.getFightOrigin())
         );
         Player local4_4_m8d82fc54487bfdfd = arg0_m8d82fc54487bfdfd.getNearestPlayer(
            NEAR_EGG_TARGETING, this.dragon, local3_3_m8d82fc54487bfdfd.getX(), local3_3_m8d82fc54487bfdfd.getY(), local3_3_m8d82fc54487bfdfd.getZ()
         );
         int local5_6_m8d82fc54487bfdfd;
         if (local4_4_m8d82fc54487bfdfd != null) {
            Vec3 local6_5_m8d82fc54487bfdfd = new Vec3(local4_4_m8d82fc54487bfdfd.getX(), 0.0, local4_4_m8d82fc54487bfdfd.getZ()).normalize();
            local5_6_m8d82fc54487bfdfd = this.dragon.findClosestNode(-local6_5_m8d82fc54487bfdfd.x * 40.0, 105.0, -local6_5_m8d82fc54487bfdfd.z * 40.0);
         } else {
            local5_6_m8d82fc54487bfdfd = this.dragon.findClosestNode(40.0, local3_3_m8d82fc54487bfdfd.getY(), 0.0);
         }

         Node local6_9_m8d82fc54487bfdfd = new Node(local3_3_m8d82fc54487bfdfd.getX(), local3_3_m8d82fc54487bfdfd.getY(), local3_3_m8d82fc54487bfdfd.getZ());
         this.currentPath = this.dragon.findPath(local2_2_m8d82fc54487bfdfd, local5_6_m8d82fc54487bfdfd, local6_9_m8d82fc54487bfdfd);
         if (this.currentPath != null) {
            this.currentPath.advance();
         }
      }

      this.navigateToNextPathNode();
      if (this.currentPath != null && this.currentPath.isDone()) {
         this.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING);
      }
   }

   private void navigateToNextPathNode() {
      if (this.currentPath != null && !this.currentPath.isDone()) {
         Vec3i local1_1_me192bb04c0e9d5b6 = this.currentPath.getNextNodePos();
         this.currentPath.advance();
         double local2_2_me192bb04c0e9d5b6 = local1_1_me192bb04c0e9d5b6.getX();
         double local4_3_me192bb04c0e9d5b6 = local1_1_me192bb04c0e9d5b6.getZ();

         double local6_4_me192bb04c0e9d5b6;
         do {
            local6_4_me192bb04c0e9d5b6 = local1_1_me192bb04c0e9d5b6.getY() + this.dragon.getRandom().nextFloat() * 20.0F;
         } while (local6_4_me192bb04c0e9d5b6 < local1_1_me192bb04c0e9d5b6.getY());

         this.targetLocation = new Vec3(local2_2_me192bb04c0e9d5b6, local6_4_me192bb04c0e9d5b6, local4_3_me192bb04c0e9d5b6);
      }
   }

   public DragonLandingApproachPhase(EnderDragon arg0_mdbe354a0a20ce2b0) {
      super(arg0_mdbe354a0a20ce2b0);
   }

   @Override
   public EnderDragonPhase<DragonLandingApproachPhase> getPhase() {
      return EnderDragonPhase.LANDING_APPROACH;
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }
}
