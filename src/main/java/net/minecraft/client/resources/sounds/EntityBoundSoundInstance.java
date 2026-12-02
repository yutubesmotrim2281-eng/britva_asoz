package net.minecraft.client.resources.sounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EntityBoundSoundInstance extends AbstractTickableSoundInstance {
   private final Entity entity;

   public EntityBoundSoundInstance(
      SoundEvent arg0_m4e2aa7bc856ed78a,
      SoundSource arg1_m4e2aa7bc856ed78a,
      float arg2_m4e2aa7bc856ed78a,
      float arg3_m4e2aa7bc856ed78a,
      Entity arg4_m4e2aa7bc856ed78a,
      long arg5_m4e2aa7bc856ed78a
   ) {
      super(arg0_m4e2aa7bc856ed78a, arg1_m4e2aa7bc856ed78a, RandomSource.create(arg5_m4e2aa7bc856ed78a));
      this.volume = arg2_m4e2aa7bc856ed78a;
      this.pitch = arg3_m4e2aa7bc856ed78a;
      this.entity = arg4_m4e2aa7bc856ed78a;
      this.x = (float)this.entity.getX();
      this.y = (float)this.entity.getY();
      this.z = (float)this.entity.getZ();
   }

   @Override
   public boolean canPlaySound() {
      return !this.entity.isSilent();
   }

   @Override
   public void tick() {
      if (this.entity.isRemoved()) {
         this.stop();
      } else {
         this.x = (float)this.entity.getX();
         this.y = (float)this.entity.getY();
         this.z = (float)this.entity.getZ();
      }
   }
}
