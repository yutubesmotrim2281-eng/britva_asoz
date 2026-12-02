package net.minecraft.client.resources.sounds;

import javax.annotation.Nullable;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface SoundInstance {
   SoundSource getSource();

   double getX();

   default boolean canPlaySound() {
      return true;
   }

   @Nullable
   WeighedSoundEvents resolve(SoundManager var1);

   default boolean canStartSilent() {
      return false;
   }

   double getY();

   float getVolume();

   boolean isRelative();

   int getDelay();

   ResourceLocation getLocation();

   float getPitch();

   double getZ();

   SoundInstance.Attenuation getAttenuation();

   Sound getSound();

   static RandomSource createUnseededRandom() {
      return RandomSource.create();
   }

   boolean isLooping();

   @OnlyIn(Dist.CLIENT)
   enum Attenuation {
      NONE,
      LINEAR;
   }
}
