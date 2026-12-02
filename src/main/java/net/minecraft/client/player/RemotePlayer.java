package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RemotePlayer extends AbstractClientPlayer {
   private Vec3 lerpDeltaMovement = Vec3.ZERO;
   private int lerpDeltaMovementSteps;

   @Override
   public void lerpMotion(double arg0_mefb379a81edcd502, double arg1_mefb379a81edcd502, double arg2_mefb379a81edcd502) {
      this.lerpDeltaMovement = new Vec3(arg0_mefb379a81edcd502, arg1_mefb379a81edcd502, arg2_mefb379a81edcd502);
      this.lerpDeltaMovementSteps = this.getType().updateInterval() + 1;
   }

   @Override
   public void tick() {
      super.tick();
      this.calculateEntityAnimation(false);
   }

   public RemotePlayer(ClientLevel arg0_m913e38a5cb4a6b43, GameProfile arg1_m913e38a5cb4a6b43) {
      super(arg0_m913e38a5cb4a6b43, arg1_m913e38a5cb4a6b43);
      this.noPhysics = true;
   }

   @Override
   protected void updatePlayerPose() {
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m2683ea7cac02633a) {
      double local3_1_m2683ea7cac02633a = this.getBoundingBox().getSize() * 10.0;
      if (Double.isNaN(local3_1_m2683ea7cac02633a)) {
         local3_1_m2683ea7cac02633a = 1.0;
      }

      local3_1_m2683ea7cac02633a *= 64.0 * getViewScale();
      return arg0_m2683ea7cac02633a < local3_1_m2683ea7cac02633a * local3_1_m2683ea7cac02633a;
   }

   @Override
   public boolean hurtClient(DamageSource arg0_ma6772c66541dc8c6) {
      return true;
   }

   @Override
   public void aiStep() {
      if (this.lerpSteps > 0) {
         this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
         this.lerpSteps--;
      }

      if (this.lerpHeadSteps > 0) {
         this.lerpHeadRotationStep(this.lerpHeadSteps, this.lerpYHeadRot);
         this.lerpHeadSteps--;
      }

      if (this.lerpDeltaMovementSteps > 0) {
         this.addDeltaMovement(
            new Vec3(
               (this.lerpDeltaMovement.x - this.getDeltaMovement().x) / this.lerpDeltaMovementSteps,
               (this.lerpDeltaMovement.y - this.getDeltaMovement().y) / this.lerpDeltaMovementSteps,
               (this.lerpDeltaMovement.z - this.getDeltaMovement().z) / this.lerpDeltaMovementSteps
            )
         );
         this.lerpDeltaMovementSteps--;
      }

      this.oBob = this.bob;
      this.updateSwingTime();
      float local1_4_m6e839fa4e2847f1f;
      if (this.onGround() && !this.isDeadOrDying()) {
         local1_4_m6e839fa4e2847f1f = (float)Math.min(0.1, this.getDeltaMovement().horizontalDistance());
      } else {
         local1_4_m6e839fa4e2847f1f = 0.0F;
      }

      this.bob = this.bob + (local1_4_m6e839fa4e2847f1f - this.bob) * 0.4F;

      try (Zone local2_7_m6e839fa4e2847f1f = Profiler.get().zone("push")) {
         this.pushEntities();
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_me1d0d4065e927326) {
      super.recreateFromPacket(arg0_me1d0d4065e927326);
      this.setOldPosAndRot();
   }
}
