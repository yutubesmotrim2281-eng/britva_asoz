package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.Vec3;

public class DragonLandingPhase extends AbstractDragonPhaseInstance {
   @Nullable
   private Vec3 targetLocation;

   @Override
   public void doServerTick(ServerLevel arg0_mf16f0b24e5a29bea) {
      if (this.targetLocation == null) {
         this.targetLocation = Vec3.atBottomCenterOf(
            arg0_mf16f0b24e5a29bea.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.dragon.getFightOrigin()))
         );
      }

      if (this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ()) < 1.0) {
         this.dragon.getPhaseManager().getPhase(EnderDragonPhase.SITTING_FLAMING).resetFlameCount();
         this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
      }
   }

   @Override
   public float getTurnSpeed() {
      float local1_1_m1329f40daba60fc0 = (float)this.dragon.getDeltaMovement().horizontalDistance() + 1.0F;
      float local2_2_m1329f40daba60fc0 = Math.min(local1_1_m1329f40daba60fc0, 40.0F);
      return local2_2_m1329f40daba60fc0 / local1_1_m1329f40daba60fc0;
   }

   public DragonLandingPhase(EnderDragon arg0_mb138b29eccaa6254) {
      super(arg0_mb138b29eccaa6254);
   }

   @Override
   public EnderDragonPhase<DragonLandingPhase> getPhase() {
      return EnderDragonPhase.LANDING;
   }

   @Override
   public void doClientTick() {
      Vec3 local1_1_m599db8db965cfdd4 = this.dragon.getHeadLookVector(1.0F).normalize();
      local1_1_m599db8db965cfdd4.yRot((float) (-Math.PI / 4));
      double local2_2_m599db8db965cfdd4 = this.dragon.head.getX();
      double local4_3_m599db8db965cfdd4 = this.dragon.head.getY(0.5);
      double local6_4_m599db8db965cfdd4 = this.dragon.head.getZ();

      for (int local8_5_m599db8db965cfdd4 = 0; local8_5_m599db8db965cfdd4 < 8; local8_5_m599db8db965cfdd4++) {
         RandomSource local9_6_m599db8db965cfdd4 = this.dragon.getRandom();
         double local10_7_m599db8db965cfdd4 = local2_2_m599db8db965cfdd4 + local9_6_m599db8db965cfdd4.nextGaussian() / 2.0;
         double local12_8_m599db8db965cfdd4 = local4_3_m599db8db965cfdd4 + local9_6_m599db8db965cfdd4.nextGaussian() / 2.0;
         double local14_9_m599db8db965cfdd4 = local6_4_m599db8db965cfdd4 + local9_6_m599db8db965cfdd4.nextGaussian() / 2.0;
         Vec3 local16_10_m599db8db965cfdd4 = this.dragon.getDeltaMovement();
         this.dragon
            .level()
            .addParticle(
               ParticleTypes.DRAGON_BREATH,
               local10_7_m599db8db965cfdd4,
               local12_8_m599db8db965cfdd4,
               local14_9_m599db8db965cfdd4,
               -local1_1_m599db8db965cfdd4.x * 0.08F + local16_10_m599db8db965cfdd4.x,
               -local1_1_m599db8db965cfdd4.y * 0.3F + local16_10_m599db8db965cfdd4.y,
               -local1_1_m599db8db965cfdd4.z * 0.08F + local16_10_m599db8db965cfdd4.z
            );
         local1_1_m599db8db965cfdd4.yRot((float) (Math.PI / 16));
      }
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }

   @Override
   public void begin() {
      this.targetLocation = null;
   }

   @Override
   public float getFlySpeed() {
      return 1.5F;
   }
}
