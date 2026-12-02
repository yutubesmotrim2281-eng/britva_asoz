package net.minecraft.client.resources.sounds;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RidingMinecartSoundInstance extends AbstractTickableSoundInstance {
   private static final float VOLUME_MIN = 0.0F;
   private static final float VOLUME_MAX = 0.75F;
   private final Player player;
   private final AbstractMinecart minecart;
   private final boolean underwaterSound;

   @Override
   public boolean canStartSilent() {
      return true;
   }

   public RidingMinecartSoundInstance(Player arg0_m275cc366c1881866, AbstractMinecart arg1_m275cc366c1881866, boolean arg2_m275cc366c1881866) {
      super(
         arg2_m275cc366c1881866 ? SoundEvents.MINECART_INSIDE_UNDERWATER : SoundEvents.MINECART_INSIDE,
         SoundSource.NEUTRAL,
         SoundInstance.createUnseededRandom()
      );
      this.player = arg0_m275cc366c1881866;
      this.minecart = arg1_m275cc366c1881866;
      this.underwaterSound = arg2_m275cc366c1881866;
      this.attenuation = SoundInstance.Attenuation.NONE;
      this.looping = true;
      this.delay = 0;
      this.volume = 0.0F;
   }

   @Override
   public void tick() {
      if (this.minecart.isRemoved() || !this.player.isPassenger() || this.player.getVehicle() != this.minecart) {
         this.stop();
      } else if (this.underwaterSound != this.player.isUnderWater()) {
         this.volume = 0.0F;
      } else {
         float local1_4_ma01590a2cc40fb4e = (float)this.minecart.getDeltaMovement().horizontalDistance();
         boolean local2_7_ma01590a2cc40fb4e = !this.minecart.isOnRails() && this.minecart.getBehavior() instanceof NewMinecartBehavior;
         if (local1_4_ma01590a2cc40fb4e >= 0.01F && !local2_7_ma01590a2cc40fb4e) {
            this.volume = Mth.clampedLerp(0.0F, 0.75F, local1_4_ma01590a2cc40fb4e);
         } else {
            this.volume = 0.0F;
         }
      }
   }

   @Override
   public boolean canPlaySound() {
      return !this.minecart.isSilent();
   }
}
