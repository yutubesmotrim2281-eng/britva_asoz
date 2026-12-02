package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

public class DragonSittingScanningPhase extends AbstractDragonSittingPhase {
   private static final int SITTING_SCANNING_IDLE_TICKS = 100;
   private static final int SITTING_ATTACK_Y_VIEW_RANGE = 10;
   private static final int SITTING_ATTACK_VIEW_RANGE = 20;
   private static final int SITTING_CHARGE_VIEW_RANGE = 150;
   private static final TargetingConditions CHARGE_TARGETING = TargetingConditions.forCombat().range(150.0);
   private final TargetingConditions scanTargeting;
   private int scanningTime;

   @Override
   public void doServerTick(ServerLevel arg0_m7f4f0d0ab836ca3d) {
      this.scanningTime++;
      LivingEntity local2_1_m7f4f0d0ab836ca3d = arg0_m7f4f0d0ab836ca3d.getNearestPlayer(
         this.scanTargeting, this.dragon, this.dragon.getX(), this.dragon.getY(), this.dragon.getZ()
      );
      if (local2_1_m7f4f0d0ab836ca3d != null) {
         if (this.scanningTime > 25) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_ATTACKING);
         } else {
            Vec3 local3_3_m7f4f0d0ab836ca3d = new Vec3(
                  local2_1_m7f4f0d0ab836ca3d.getX() - this.dragon.getX(), 0.0, local2_1_m7f4f0d0ab836ca3d.getZ() - this.dragon.getZ()
               )
               .normalize();
            Vec3 local4_4_m7f4f0d0ab836ca3d = new Vec3(
                  Mth.sin(this.dragon.getYRot() * (float) (Math.PI / 180.0)), 0.0, -Mth.cos(this.dragon.getYRot() * (float) (Math.PI / 180.0))
               )
               .normalize();
            float local5_5_m7f4f0d0ab836ca3d = (float)local4_4_m7f4f0d0ab836ca3d.dot(local3_3_m7f4f0d0ab836ca3d);
            float local6_6_m7f4f0d0ab836ca3d = (float)(Math.acos(local5_5_m7f4f0d0ab836ca3d) * 180.0 / (float) Math.PI) + 0.5F;
            if (local6_6_m7f4f0d0ab836ca3d < 0.0F || local6_6_m7f4f0d0ab836ca3d > 10.0F) {
               double local7_8_m7f4f0d0ab836ca3d = local2_1_m7f4f0d0ab836ca3d.getX() - this.dragon.head.getX();
               double local9_9_m7f4f0d0ab836ca3d = local2_1_m7f4f0d0ab836ca3d.getZ() - this.dragon.head.getZ();
               double local11_10_m7f4f0d0ab836ca3d = Mth.clamp(
                  Mth.wrapDegrees(180.0 - Mth.atan2(local7_8_m7f4f0d0ab836ca3d, local9_9_m7f4f0d0ab836ca3d) * 180.0 / (float) Math.PI - this.dragon.getYRot()),
                  -100.0,
                  100.0
               );
               this.dragon.yRotA *= 0.8F;
               float local13_11_m7f4f0d0ab836ca3d = (float)Math.sqrt(
                     local7_8_m7f4f0d0ab836ca3d * local7_8_m7f4f0d0ab836ca3d + local9_9_m7f4f0d0ab836ca3d * local9_9_m7f4f0d0ab836ca3d
                  )
                  + 1.0F;
               float local14_12_m7f4f0d0ab836ca3d = local13_11_m7f4f0d0ab836ca3d;
               if (local13_11_m7f4f0d0ab836ca3d > 40.0F) {
                  local13_11_m7f4f0d0ab836ca3d = 40.0F;
               }

               this.dragon.yRotA += (float)local11_10_m7f4f0d0ab836ca3d * (0.7F / local13_11_m7f4f0d0ab836ca3d / local14_12_m7f4f0d0ab836ca3d);
               this.dragon.setYRot(this.dragon.getYRot() + this.dragon.yRotA);
            }
         }
      } else if (this.scanningTime >= 100) {
         local2_1_m7f4f0d0ab836ca3d = arg0_m7f4f0d0ab836ca3d.getNearestPlayer(
            CHARGE_TARGETING, this.dragon, this.dragon.getX(), this.dragon.getY(), this.dragon.getZ()
         );
         this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
         if (local2_1_m7f4f0d0ab836ca3d != null) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
            this.dragon
               .getPhaseManager()
               .getPhase(EnderDragonPhase.CHARGING_PLAYER)
               .setTarget(new Vec3(local2_1_m7f4f0d0ab836ca3d.getX(), local2_1_m7f4f0d0ab836ca3d.getY(), local2_1_m7f4f0d0ab836ca3d.getZ()));
         }
      }
   }

   @Override
   public void begin() {
      this.scanningTime = 0;
   }

   @Override
   public EnderDragonPhase<DragonSittingScanningPhase> getPhase() {
      return EnderDragonPhase.SITTING_SCANNING;
   }

   public DragonSittingScanningPhase(EnderDragon arg0_m98faa0265d952cb5) {
      super(arg0_m98faa0265d952cb5);
      this.scanTargeting = TargetingConditions.forCombat()
         .range(20.0)
         .selector((arg1_m0ef40a5e232590f1, arg2_m0ef40a5e232590f1) -> Math.abs(arg1_m0ef40a5e232590f1.getY() - arg0_m98faa0265d952cb5.getY()) <= 10.0);
   }
}
