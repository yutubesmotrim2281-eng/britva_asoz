package net.minecraft.client.resources.sounds;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.BeeSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BeeAggressiveSoundInstance extends BeeSoundInstance {
   @Override
   protected AbstractTickableSoundInstance getAlternativeSoundInstance() {
      return new net.minecraft.client.resources.sounds.BeeFlyingSoundInstance(this.bee);
   }

   @Override
   protected boolean shouldSwitchSounds() {
      return !this.bee.isAngry();
   }

   public BeeAggressiveSoundInstance(Bee var1) {
      super(var1, SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.NEUTRAL);
      this.delay = 0;
   }
}
