package net.minecraft.client.resources.sounds;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class BeeSoundInstance extends AbstractTickableSoundInstance {
   private static final float VOLUME_MIN = 0.0F;
   private static final float VOLUME_MAX = 1.2F;
   private static final float PITCH_MIN = 0.0F;
   protected final Bee bee;
   private boolean hasSwitched;

   protected abstract boolean shouldSwitchSounds();

   protected abstract AbstractTickableSoundInstance getAlternativeSoundInstance();

   @Override
   public boolean canStartSilent() {
      return true;
   }

   @Override
   public void tick() {
      boolean local1_1_m1933a84241e4d3cc = this.shouldSwitchSounds();
      if (local1_1_m1933a84241e4d3cc && !this.isStopped()) {
         Minecraft.getInstance().getSoundManager().queueTickingSound(this.getAlternativeSoundInstance());
         this.hasSwitched = true;
      }

      if (!this.bee.isRemoved() && !this.hasSwitched) {
         this.x = (float)this.bee.getX();
         this.y = (float)this.bee.getY();
         this.z = (float)this.bee.getZ();
         float local2_3_m1933a84241e4d3cc = (float)this.bee.getDeltaMovement().horizontalDistance();
         if (local2_3_m1933a84241e4d3cc >= 0.01F) {
            this.pitch = Mth.lerp(Mth.clamp(local2_3_m1933a84241e4d3cc, this.getMinPitch(), this.getMaxPitch()), this.getMinPitch(), this.getMaxPitch());
            this.volume = Mth.lerp(Mth.clamp(local2_3_m1933a84241e4d3cc, 0.0F, 0.5F), 0.0F, 1.2F);
         } else {
            this.pitch = 0.0F;
            this.volume = 0.0F;
         }
      } else {
         this.stop();
      }
   }

   private float getMinPitch() {
      return this.bee.isBaby() ? 1.1F : 0.7F;
   }

   private float getMaxPitch() {
      return this.bee.isBaby() ? 1.5F : 1.1F;
   }

   @Override
   public boolean canPlaySound() {
      return !this.bee.isSilent();
   }

   public BeeSoundInstance(Bee arg0_mcfbad314302a9540, SoundEvent arg1_mcfbad314302a9540, SoundSource arg2_mcfbad314302a9540) {
      super(arg1_mcfbad314302a9540, arg2_mcfbad314302a9540, SoundInstance.createUnseededRandom());
      this.bee = arg0_mcfbad314302a9540;
      this.x = (float)arg0_mcfbad314302a9540.getX();
      this.y = (float)arg0_mcfbad314302a9540.getY();
      this.z = (float)arg0_mcfbad314302a9540.getZ();
      this.looping = true;
      this.delay = 0;
      this.volume = 0.0F;
   }
}
