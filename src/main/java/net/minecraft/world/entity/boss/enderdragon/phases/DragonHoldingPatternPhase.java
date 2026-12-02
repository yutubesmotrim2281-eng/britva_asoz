package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class DragonHoldingPatternPhase extends AbstractDragonPhaseInstance {
   private static final TargetingConditions NEW_TARGET_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();
   @Nullable
   private Path currentPath;
   @Nullable
   private Vec3 targetLocation;
   private boolean clockwise;

   private void strafePlayer(Player arg0_m2e2d92e81a82c8df) {
      this.dragon.getPhaseManager().setPhase(EnderDragonPhase.STRAFE_PLAYER);
      this.dragon.getPhaseManager().getPhase(EnderDragonPhase.STRAFE_PLAYER).setTarget(arg0_m2e2d92e81a82c8df);
   }

   private void navigateToNextPathNode() {
      if (this.currentPath != null && !this.currentPath.isDone()) {
         Vec3i local1_1_ma4436719a90cf140 = this.currentPath.getNextNodePos();
         this.currentPath.advance();
         double local2_2_ma4436719a90cf140 = local1_1_ma4436719a90cf140.getX();
         double local4_3_ma4436719a90cf140 = local1_1_ma4436719a90cf140.getZ();

         double local6_4_ma4436719a90cf140;
         do {
            local6_4_ma4436719a90cf140 = local1_1_ma4436719a90cf140.getY() + this.dragon.getRandom().nextFloat() * 20.0F;
         } while (local6_4_ma4436719a90cf140 < local1_1_ma4436719a90cf140.getY());

         this.targetLocation = new Vec3(local2_2_ma4436719a90cf140, local6_4_ma4436719a90cf140, local4_3_ma4436719a90cf140);
      }
   }

   @Override
   public void onCrystalDestroyed(
      EndCrystal arg0_m2c3a020cebb48f88, BlockPos arg1_m2c3a020cebb48f88, DamageSource arg2_m2c3a020cebb48f88, @Nullable Player arg3_m2c3a020cebb48f88
   ) {
      if (arg3_m2c3a020cebb48f88 != null && this.dragon.canAttack(arg3_m2c3a020cebb48f88)) {
         this.strafePlayer(arg3_m2c3a020cebb48f88);
      }
   }

   @Override
   public void doServerTick(ServerLevel arg0_m0d107c2ce2605b00) {
      double local2_3_m0d107c2ce2605b00 = this.targetLocation == null
         ? 0.0
         : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
      if (local2_3_m0d107c2ce2605b00 < 100.0 || local2_3_m0d107c2ce2605b00 > 22500.0 || this.dragon.horizontalCollision || this.dragon.verticalCollision) {
         this.findNewTarget(arg0_m0d107c2ce2605b00);
      }
   }

   private void findNewTarget(ServerLevel arg0_m132613cbe3c4fd03) {
      if (this.currentPath != null && this.currentPath.isDone()) {
         BlockPos local2_1_m132613cbe3c4fd03 = arg0_m132613cbe3c4fd03.getHeightmapPos(
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.dragon.getFightOrigin())
         );
         int local3_4_m132613cbe3c4fd03 = this.dragon.getDragonFight() == null ? 0 : this.dragon.getDragonFight().getCrystalsAlive();
         if (this.dragon.getRandom().nextInt(local3_4_m132613cbe3c4fd03 + 3) == 0) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING_APPROACH);
            return;
         }

         Player local4_6_m132613cbe3c4fd03 = arg0_m132613cbe3c4fd03.getNearestPlayer(
            NEW_TARGET_TARGETING, this.dragon, local2_1_m132613cbe3c4fd03.getX(), local2_1_m132613cbe3c4fd03.getY(), local2_1_m132613cbe3c4fd03.getZ()
         );
         double local5_7_m132613cbe3c4fd03;
         if (local4_6_m132613cbe3c4fd03 != null) {
            local5_7_m132613cbe3c4fd03 = local2_1_m132613cbe3c4fd03.distToCenterSqr(local4_6_m132613cbe3c4fd03.position()) / 512.0;
         } else {
            local5_7_m132613cbe3c4fd03 = 64.0;
         }

         if (local4_6_m132613cbe3c4fd03 != null
            && (
               this.dragon.getRandom().nextInt((int)(local5_7_m132613cbe3c4fd03 + 2.0)) == 0
                  || this.dragon.getRandom().nextInt(local3_4_m132613cbe3c4fd03 + 2) == 0
            )) {
            this.strafePlayer(local4_6_m132613cbe3c4fd03);
            return;
         }
      }

      if (this.currentPath == null || this.currentPath.isDone()) {
         int local2_13_m132613cbe3c4fd03 = this.dragon.findClosestNode();
         int local3_14_m132613cbe3c4fd03 = local2_13_m132613cbe3c4fd03;
         if (this.dragon.getRandom().nextInt(8) == 0) {
            this.clockwise = !this.clockwise;
            local3_14_m132613cbe3c4fd03 = local2_13_m132613cbe3c4fd03 + 6;
         }

         if (this.clockwise) {
            local3_14_m132613cbe3c4fd03++;
         } else {
            local3_14_m132613cbe3c4fd03--;
         }

         if (this.dragon.getDragonFight() != null && this.dragon.getDragonFight().getCrystalsAlive() >= 0) {
            local3_14_m132613cbe3c4fd03 %= 12;
            if (local3_14_m132613cbe3c4fd03 < 0) {
               local3_14_m132613cbe3c4fd03 += 12;
            }
         } else {
            local3_14_m132613cbe3c4fd03 -= 12;
            local3_14_m132613cbe3c4fd03 &= 7;
            local3_14_m132613cbe3c4fd03 += 12;
         }

         this.currentPath = this.dragon.findPath(local2_13_m132613cbe3c4fd03, local3_14_m132613cbe3c4fd03, null);
         if (this.currentPath != null) {
            this.currentPath.advance();
         }
      }

      this.navigateToNextPathNode();
   }

   @Override
   public EnderDragonPhase<DragonHoldingPatternPhase> getPhase() {
      return EnderDragonPhase.HOLDING_PATTERN;
   }

   @Override
   public void begin() {
      this.currentPath = null;
      this.targetLocation = null;
   }

   public DragonHoldingPatternPhase(EnderDragon arg0_mcbd19b0b9dd0e101) {
      super(arg0_mcbd19b0b9dd0e101);
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }
}
