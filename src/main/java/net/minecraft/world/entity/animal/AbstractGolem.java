package net.minecraft.world.entity.animal;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class AbstractGolem extends PathfinderMob {
   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return null;
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m098c2a75189f17ed) {
      return null;
   }

   protected AbstractGolem(EntityType<? extends AbstractGolem> arg0_m968cb67a6ce7c741, Level arg1_m968cb67a6ce7c741) {
      super(arg0_m968cb67a6ce7c741, arg1_m968cb67a6ce7c741);
   }

   @Override
   public int getAmbientSoundInterval() {
      return 120;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m5de12c1ffa03bd38) {
      return false;
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return null;
   }
}
