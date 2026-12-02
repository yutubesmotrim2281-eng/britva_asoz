package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class DragonStrafePlayerPhase extends AbstractDragonPhaseInstance {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int FIREBALL_CHARGE_AMOUNT = 5;
   private int fireballCharge;
   @Nullable
   private Path currentPath;
   @Nullable
   private Vec3 targetLocation;
   @Nullable
   private LivingEntity attackTarget;
   private boolean holdingPatternClockwise;

   private void findNewTarget() {
      if (this.currentPath == null || this.currentPath.isDone()) {
         int local1_2_m6bb5f95944f93610 = this.dragon.findClosestNode();
         int local2_3_m6bb5f95944f93610 = local1_2_m6bb5f95944f93610;
         if (this.dragon.getRandom().nextInt(8) == 0) {
            this.holdingPatternClockwise = !this.holdingPatternClockwise;
            local2_3_m6bb5f95944f93610 = local1_2_m6bb5f95944f93610 + 6;
         }

         if (this.holdingPatternClockwise) {
            local2_3_m6bb5f95944f93610++;
         } else {
            local2_3_m6bb5f95944f93610--;
         }

         if (this.dragon.getDragonFight() != null && this.dragon.getDragonFight().getCrystalsAlive() > 0) {
            local2_3_m6bb5f95944f93610 %= 12;
            if (local2_3_m6bb5f95944f93610 < 0) {
               local2_3_m6bb5f95944f93610 += 12;
            }
         } else {
            local2_3_m6bb5f95944f93610 -= 12;
            local2_3_m6bb5f95944f93610 &= 7;
            local2_3_m6bb5f95944f93610 += 12;
         }

         this.currentPath = this.dragon.findPath(local1_2_m6bb5f95944f93610, local2_3_m6bb5f95944f93610, null);
         if (this.currentPath != null) {
            this.currentPath.advance();
         }
      }

      this.navigateToNextPathNode();
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }

   private void navigateToNextPathNode() {
      if (this.currentPath != null && !this.currentPath.isDone()) {
         Vec3i local1_1_m5f10393812fbc5ec = this.currentPath.getNextNodePos();
         this.currentPath.advance();
         double local2_2_m5f10393812fbc5ec = local1_1_m5f10393812fbc5ec.getX();
         double local4_3_m5f10393812fbc5ec = local1_1_m5f10393812fbc5ec.getZ();

         double local6_4_m5f10393812fbc5ec;
         do {
            local6_4_m5f10393812fbc5ec = local1_1_m5f10393812fbc5ec.getY() + this.dragon.getRandom().nextFloat() * 20.0F;
         } while (local6_4_m5f10393812fbc5ec < local1_1_m5f10393812fbc5ec.getY());

         this.targetLocation = new Vec3(local2_2_m5f10393812fbc5ec, local6_4_m5f10393812fbc5ec, local4_3_m5f10393812fbc5ec);
      }
   }

   public DragonStrafePlayerPhase(EnderDragon arg0_mace856c84dabd596) {
      super(arg0_mace856c84dabd596);
   }

   @Override
   public void doServerTick(ServerLevel arg0_mc448aa2570e0cb8f) {
      if (this.attackTarget == null) {
         LOGGER.warn("Skipping player strafe phase because no player was found");
         this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
      } else {
         if (this.currentPath != null && this.currentPath.isDone()) {
            double local2_2_mc448aa2570e0cb8f = this.attackTarget.getX();
            double local4_3_mc448aa2570e0cb8f = this.attackTarget.getZ();
            double local6_4_mc448aa2570e0cb8f = local2_2_mc448aa2570e0cb8f - this.dragon.getX();
            double local8_5_mc448aa2570e0cb8f = local4_3_mc448aa2570e0cb8f - this.dragon.getZ();
            double local10_6_mc448aa2570e0cb8f = Math.sqrt(
               local6_4_mc448aa2570e0cb8f * local6_4_mc448aa2570e0cb8f + local8_5_mc448aa2570e0cb8f * local8_5_mc448aa2570e0cb8f
            );
            double local12_7_mc448aa2570e0cb8f = Math.min(0.4F + local10_6_mc448aa2570e0cb8f / 80.0 - 1.0, 10.0);
            this.targetLocation = new Vec3(local2_2_mc448aa2570e0cb8f, this.attackTarget.getY() + local12_7_mc448aa2570e0cb8f, local4_3_mc448aa2570e0cb8f);
         }

         double local2_11_mc448aa2570e0cb8f = this.targetLocation == null
            ? 0.0
            : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
         if (local2_11_mc448aa2570e0cb8f < 100.0 || local2_11_mc448aa2570e0cb8f > 22500.0) {
            this.findNewTarget();
         }

         double local4_14_mc448aa2570e0cb8f = 64.0;
         if (this.attackTarget.distanceToSqr(this.dragon) < 4096.0) {
            if (this.dragon.hasLineOfSight(this.attackTarget)) {
               this.fireballCharge++;
               Vec3 local6_15_mc448aa2570e0cb8f = new Vec3(this.attackTarget.getX() - this.dragon.getX(), 0.0, this.attackTarget.getZ() - this.dragon.getZ())
                  .normalize();
               Vec3 local7_16_mc448aa2570e0cb8f = new Vec3(
                     Mth.sin(this.dragon.getYRot() * (float) (Math.PI / 180.0)), 0.0, -Mth.cos(this.dragon.getYRot() * (float) (Math.PI / 180.0))
                  )
                  .normalize();
               float local8_17_mc448aa2570e0cb8f = (float)local7_16_mc448aa2570e0cb8f.dot(local6_15_mc448aa2570e0cb8f);
               float local9_18_mc448aa2570e0cb8f = (float)(Math.acos(local8_17_mc448aa2570e0cb8f) * 180.0 / (float) Math.PI);
               local9_18_mc448aa2570e0cb8f += 0.5F;
               if (this.fireballCharge >= 5 && local9_18_mc448aa2570e0cb8f >= 0.0F && local9_18_mc448aa2570e0cb8f < 10.0F) {
                  double local10_19_mc448aa2570e0cb8f = 1.0;
                  Vec3 local12_20_mc448aa2570e0cb8f = this.dragon.getViewVector(1.0F);
                  double local13_21_mc448aa2570e0cb8f = this.dragon.head.getX() - local12_20_mc448aa2570e0cb8f.x * 1.0;
                  double local15_22_mc448aa2570e0cb8f = this.dragon.head.getY(0.5) + 0.5;
                  double local17_23_mc448aa2570e0cb8f = this.dragon.head.getZ() - local12_20_mc448aa2570e0cb8f.z * 1.0;
                  double local19_24_mc448aa2570e0cb8f = this.attackTarget.getX() - local13_21_mc448aa2570e0cb8f;
                  double local21_25_mc448aa2570e0cb8f = this.attackTarget.getY(0.5) - local15_22_mc448aa2570e0cb8f;
                  double local23_26_mc448aa2570e0cb8f = this.attackTarget.getZ() - local17_23_mc448aa2570e0cb8f;
                  Vec3 local25_27_mc448aa2570e0cb8f = new Vec3(local19_24_mc448aa2570e0cb8f, local21_25_mc448aa2570e0cb8f, local23_26_mc448aa2570e0cb8f);
                  if (!this.dragon.isSilent()) {
                     arg0_mc448aa2570e0cb8f.levelEvent(null, 1017, this.dragon.blockPosition(), 0);
                  }

                  DragonFireball local26_29_mc448aa2570e0cb8f = new DragonFireball(
                     arg0_mc448aa2570e0cb8f, this.dragon, local25_27_mc448aa2570e0cb8f.normalize()
                  );
                  local26_29_mc448aa2570e0cb8f.moveTo(local13_21_mc448aa2570e0cb8f, local15_22_mc448aa2570e0cb8f, local17_23_mc448aa2570e0cb8f, 0.0F, 0.0F);
                  arg0_mc448aa2570e0cb8f.addFreshEntity(local26_29_mc448aa2570e0cb8f);
                  this.fireballCharge = 0;
                  if (this.currentPath != null) {
                     while (!this.currentPath.isDone()) {
                        this.currentPath.advance();
                     }
                  }

                  this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
               }
            } else if (this.fireballCharge > 0) {
               this.fireballCharge--;
            }
         } else if (this.fireballCharge > 0) {
            this.fireballCharge--;
         }
      }
   }

   @Override
   public EnderDragonPhase<DragonStrafePlayerPhase> getPhase() {
      return EnderDragonPhase.STRAFE_PLAYER;
   }

   @Override
   public void begin() {
      this.fireballCharge = 0;
      this.targetLocation = null;
      this.currentPath = null;
      this.attackTarget = null;
   }

   public void setTarget(LivingEntity arg0_m20dac06b4e8e05e5) {
      this.attackTarget = arg0_m20dac06b4e8e05e5;
      int local2_1_m20dac06b4e8e05e5 = this.dragon.findClosestNode();
      int local3_2_m20dac06b4e8e05e5 = this.dragon.findClosestNode(this.attackTarget.getX(), this.attackTarget.getY(), this.attackTarget.getZ());
      int local4_3_m20dac06b4e8e05e5 = this.attackTarget.getBlockX();
      int local5_4_m20dac06b4e8e05e5 = this.attackTarget.getBlockZ();
      double local6_5_m20dac06b4e8e05e5 = local4_3_m20dac06b4e8e05e5 - this.dragon.getX();
      double local8_6_m20dac06b4e8e05e5 = local5_4_m20dac06b4e8e05e5 - this.dragon.getZ();
      double local10_7_m20dac06b4e8e05e5 = Math.sqrt(
         local6_5_m20dac06b4e8e05e5 * local6_5_m20dac06b4e8e05e5 + local8_6_m20dac06b4e8e05e5 * local8_6_m20dac06b4e8e05e5
      );
      double local12_8_m20dac06b4e8e05e5 = Math.min(0.4F + local10_7_m20dac06b4e8e05e5 / 80.0 - 1.0, 10.0);
      int local14_9_m20dac06b4e8e05e5 = Mth.floor(this.attackTarget.getY() + local12_8_m20dac06b4e8e05e5);
      Node local15_10_m20dac06b4e8e05e5 = new Node(local4_3_m20dac06b4e8e05e5, local14_9_m20dac06b4e8e05e5, local5_4_m20dac06b4e8e05e5);
      this.currentPath = this.dragon.findPath(local2_1_m20dac06b4e8e05e5, local3_2_m20dac06b4e8e05e5, local15_10_m20dac06b4e8e05e5);
      if (this.currentPath != null) {
         this.currentPath.advance();
         this.navigateToNextPathNode();
      }
   }
}
