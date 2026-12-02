package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class DragonChargePlayerPhase extends AbstractDragonPhaseInstance {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int CHARGE_RECOVERY_TIME = 10;
   @Nullable
   private Vec3 targetLocation;
   private int timeSinceCharge;

   @Override
   public float getFlySpeed() {
      return 3.0F;
   }

   public void setTarget(Vec3 arg0_mae70b7c9a15c0f19) {
      this.targetLocation = arg0_mae70b7c9a15c0f19;
   }

   @Override
   public EnderDragonPhase<DragonChargePlayerPhase> getPhase() {
      return EnderDragonPhase.CHARGING_PLAYER;
   }

   @Override
   public void begin() {
      this.targetLocation = null;
      this.timeSinceCharge = 0;
   }

   public DragonChargePlayerPhase(EnderDragon arg0_mda68361f75802ac6) {
      super(arg0_mda68361f75802ac6);
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return this.targetLocation;
   }

   @Override
   public void doServerTick(ServerLevel arg0_mc40825315c4b66d1) {
      if (this.targetLocation == null) {
         LOGGER.warn("Aborting charge player as no target was set.");
         this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
      } else if (this.timeSinceCharge > 0 && this.timeSinceCharge++ >= 10) {
         this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
      } else {
         double local2_3_mc40825315c4b66d1 = this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
         if (local2_3_mc40825315c4b66d1 < 100.0 || local2_3_mc40825315c4b66d1 > 22500.0 || this.dragon.horizontalCollision || this.dragon.verticalCollision) {
            this.timeSinceCharge++;
         }
      }
   }
}
