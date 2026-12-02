package net.minecraft.world.entity.ai.control;

import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public class LookControl implements Control {
   protected final Mob mob;
   protected float yMaxRotSpeed;
   protected float xMaxRotAngle;
   protected int lookAtCooldown;
   protected double wantedX;
   protected double wantedY;
   protected double wantedZ;

   public void tick() {
      if (this.resetXRotOnTick()) {
         this.mob.setXRot(0.0F);
      }

      if (this.lookAtCooldown > 0) {
         this.lookAtCooldown--;
         this.getYRotD()
            .ifPresent(arg0_m17708d1620d07b92 -> this.mob.yHeadRot = this.rotateTowards(this.mob.yHeadRot, arg0_m17708d1620d07b92, this.yMaxRotSpeed));
         this.getXRotD()
            .ifPresent(arg0_md029e3067ab6b29d -> this.mob.setXRot(this.rotateTowards(this.mob.getXRot(), arg0_md029e3067ab6b29d, this.xMaxRotAngle)));
      } else {
         this.mob.yHeadRot = this.rotateTowards(this.mob.yHeadRot, this.mob.yBodyRot, 10.0F);
      }

      this.clampHeadRotationToBody();
   }

   protected boolean resetXRotOnTick() {
      return true;
   }

   private static double getWantedY(Entity arg0_m34943e6985a1f473) {
      return arg0_m34943e6985a1f473 instanceof LivingEntity
         ? arg0_m34943e6985a1f473.getEyeY()
         : (arg0_m34943e6985a1f473.getBoundingBox().minY + arg0_m34943e6985a1f473.getBoundingBox().maxY) / 2.0;
   }

   public double getWantedZ() {
      return this.wantedZ;
   }

   public boolean isLookingAtTarget() {
      return this.lookAtCooldown > 0;
   }

   public double getWantedY() {
      return this.wantedY;
   }

   public void setLookAt(Entity arg0_m635aa0a398a5ad10, float arg1_m635aa0a398a5ad10, float arg2_m635aa0a398a5ad10) {
      this.setLookAt(
         arg0_m635aa0a398a5ad10.getX(), getWantedY(arg0_m635aa0a398a5ad10), arg0_m635aa0a398a5ad10.getZ(), arg1_m635aa0a398a5ad10, arg2_m635aa0a398a5ad10
      );
   }

   public void setLookAt(Entity arg0_me5fe9bb0f55c772a) {
      this.setLookAt(arg0_me5fe9bb0f55c772a.getX(), getWantedY(arg0_me5fe9bb0f55c772a), arg0_me5fe9bb0f55c772a.getZ());
   }

   public void setLookAt(
      double arg0_mdf47a2f0904bde4f, double arg1_mdf47a2f0904bde4f, double arg2_mdf47a2f0904bde4f, float arg3_mdf47a2f0904bde4f, float arg4_mdf47a2f0904bde4f
   ) {
      this.wantedX = arg0_mdf47a2f0904bde4f;
      this.wantedY = arg1_mdf47a2f0904bde4f;
      this.wantedZ = arg2_mdf47a2f0904bde4f;
      this.yMaxRotSpeed = arg3_mdf47a2f0904bde4f;
      this.xMaxRotAngle = arg4_mdf47a2f0904bde4f;
      this.lookAtCooldown = 2;
   }

   public void setLookAt(double arg0_m70e2d183d92a52ae, double arg1_m70e2d183d92a52ae, double arg2_m70e2d183d92a52ae) {
      this.setLookAt(arg0_m70e2d183d92a52ae, arg1_m70e2d183d92a52ae, arg2_m70e2d183d92a52ae, this.mob.getHeadRotSpeed(), this.mob.getMaxHeadXRot());
   }

   protected Optional<Float> getXRotD() {
      double local1_1_me165459bcecb1c09 = this.wantedX - this.mob.getX();
      double local3_2_me165459bcecb1c09 = this.wantedY - this.mob.getEyeY();
      double local5_3_me165459bcecb1c09 = this.wantedZ - this.mob.getZ();
      double local7_4_me165459bcecb1c09 = Math.sqrt(
         local1_1_me165459bcecb1c09 * local1_1_me165459bcecb1c09 + local5_3_me165459bcecb1c09 * local5_3_me165459bcecb1c09
      );
      return !(Math.abs(local3_2_me165459bcecb1c09) > 1.0E-5F) && !(Math.abs(local7_4_me165459bcecb1c09) > 1.0E-5F)
         ? Optional.empty()
         : Optional.of((float)(-(Mth.atan2(local3_2_me165459bcecb1c09, local7_4_me165459bcecb1c09) * 180.0 / (float) Math.PI)));
   }

   public double getWantedX() {
      return this.wantedX;
   }

   protected void clampHeadRotationToBody() {
      if (!this.mob.getNavigation().isDone()) {
         this.mob.yHeadRot = Mth.rotateIfNecessary(this.mob.yHeadRot, this.mob.yBodyRot, this.mob.getMaxHeadYRot());
      }
   }

   public void setLookAt(Vec3 arg0_m58c60461d1e68982) {
      this.setLookAt(arg0_m58c60461d1e68982.x, arg0_m58c60461d1e68982.y, arg0_m58c60461d1e68982.z);
   }

   protected Optional<Float> getYRotD() {
      double local1_1_me65c3ef3cb4ed99a = this.wantedX - this.mob.getX();
      double local3_2_me65c3ef3cb4ed99a = this.wantedZ - this.mob.getZ();
      return !(Math.abs(local3_2_me65c3ef3cb4ed99a) > 1.0E-5F) && !(Math.abs(local1_1_me65c3ef3cb4ed99a) > 1.0E-5F)
         ? Optional.empty()
         : Optional.of((float)(Mth.atan2(local3_2_me65c3ef3cb4ed99a, local1_1_me65c3ef3cb4ed99a) * 180.0 / (float) Math.PI) - 90.0F);
   }

   public LookControl(Mob arg0_m64e6874535c529a5) {
      this.mob = arg0_m64e6874535c529a5;
   }
}
