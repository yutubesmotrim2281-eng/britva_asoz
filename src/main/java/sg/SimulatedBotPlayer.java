package sg;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.damagesource.DamageSource;

public final class SimulatedBotPlayer extends AbstractClientPlayer {
   private float forwardInput;
   private float strafeInput;
   private boolean jumpInput;
   private boolean sprintInput;
   private static final float USE_ITEM_FORWARD_MULTIPLIER = 0.2F;
   private static final float USE_ITEM_STRAFE_MULTIPLIER = 0.2F;
   private static final float MIN_SPRINT_FORWARD_INPUT = 1.0E-5F;
   private static final double BOUNDING_BOX_RENDER_SCALE = 10.0;
   private static final double RENDER_DISTANCE_SCALE = 64.0;

   @Override
   public boolean isEffectiveAi() {
      return true;
   }

   @Override
   public boolean isSpectator() {
      return false;
   }

   @Override
   public boolean isCreative() {
      return false;
   }

   @Override
   public void aiStep() {
      float forwardInput = this.forwardInput;
      float strafeInput = this.strafeInput;
      this.setSprinting(this.sprintInput);
      if (this.isUsingItem() && !this.isPassenger()) {
         forwardInput *= USE_ITEM_FORWARD_MULTIPLIER;
         strafeInput *= USE_ITEM_STRAFE_MULTIPLIER;
      }

      if (this.isSprinting() && (forwardInput <= MIN_SPRINT_FORWARD_INPUT || this.horizontalCollision && !this.minorHorizontalCollision)) {
         this.setSprinting(false);
      }

      this.zza = forwardInput;
      this.xxa = strafeInput;
      this.setJumping(this.jumpInput);
      super.aiStep();
   }

   void setMovementInput(double forwardInput, double strafeInput, boolean jumpInput, boolean sprintInput) {
      this.forwardInput = (float)forwardInput;
      this.strafeInput = (float)strafeInput;
      this.jumpInput = jumpInput;
      this.sprintInput = sprintInput;
   }

   @Override
   public boolean hurtClient(DamageSource damageSource) {
      return true;
   }

   @Override
   public boolean isControlledByClient() {
      return false;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double distanceSquared) {
      double renderDistance = this.getBoundingBox().getSize() * BOUNDING_BOX_RENDER_SCALE;
      if (Double.isNaN(renderDistance)) {
         renderDistance = 1.0;
      }

      renderDistance *= RENDER_DISTANCE_SCALE * getViewScale();
      return distanceSquared < renderDistance * renderDistance;
   }

   public SimulatedBotPlayer(ClientLevel level, GameProfile profile) {
      super(level, profile);
      this.noPhysics = false;
   }
}
