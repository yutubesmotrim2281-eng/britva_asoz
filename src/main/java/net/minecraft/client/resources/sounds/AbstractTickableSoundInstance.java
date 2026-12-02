package net.minecraft.client.resources.sounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractTickableSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
   private boolean stopped;

   protected final void stop() {
      this.stopped = true;
      this.looping = false;
   }

   @Override
   public boolean isStopped() {
      return this.stopped;
   }

   protected AbstractTickableSoundInstance(SoundEvent var1, SoundSource var2, RandomSource var3) {
      super(var1, var2, var3);
   }
}
