package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.Vec3;

public class DragonDeathPhase extends AbstractDragonPhaseInstance {
   @Nullable
   private Vec3 targetLocation;
   private int time;

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }

   @Override
   public EnderDragonPhase<DragonDeathPhase> getPhase() {
      return EnderDragonPhase.DYING;
   }

   public DragonDeathPhase(EnderDragon arg0_md25de6c0ba3b5bce) {
      super(arg0_md25de6c0ba3b5bce);
   }

   @Override
   public void doServerTick(ServerLevel arg0_m6aa37d4b418da8cd) {
      this.time++;
      if (this.targetLocation == null) {
         BlockPos local2_1_m6aa37d4b418da8cd = arg0_m6aa37d4b418da8cd.getHeightmapPos(
            Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.getLocation(this.dragon.getFightOrigin())
         );
         this.targetLocation = Vec3.atBottomCenterOf(local2_1_m6aa37d4b418da8cd);
      }

      double local2_3_m6aa37d4b418da8cd = this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
      if (!(local2_3_m6aa37d4b418da8cd < 100.0)
         && !(local2_3_m6aa37d4b418da8cd > 22500.0)
         && !this.dragon.horizontalCollision
         && !this.dragon.verticalCollision) {
         this.dragon.setHealth(1.0F);
      } else {
         this.dragon.setHealth(0.0F);
      }
   }

   @Override
   public void begin() {
      this.targetLocation = null;
      this.time = 0;
   }

   @Override
   public void doClientTick() {
      if (this.time++ % 10 == 0) {
         float local1_1_me393289c3acfdc50 = (this.dragon.getRandom().nextFloat() - 0.5F) * 8.0F;
         float local2_2_me393289c3acfdc50 = (this.dragon.getRandom().nextFloat() - 0.5F) * 4.0F;
         float local3_3_me393289c3acfdc50 = (this.dragon.getRandom().nextFloat() - 0.5F) * 8.0F;
         this.dragon
            .level()
            .addParticle(
               ParticleTypes.EXPLOSION_EMITTER,
               this.dragon.getX() + local1_1_me393289c3acfdc50,
               this.dragon.getY() + 2.0 + local2_2_me393289c3acfdc50,
               this.dragon.getZ() + local3_3_me393289c3acfdc50,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   public float getFlySpeed() {
      return 3.0F;
   }
}
