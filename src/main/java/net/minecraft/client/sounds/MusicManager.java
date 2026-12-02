package net.minecraft.client.sounds;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.Music;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MusicManager {
   private static final int STARTING_DELAY = 100;
   private final RandomSource random = RandomSource.create();
   private final Minecraft minecraft;
   @Nullable
   private SoundInstance currentMusic;
   private float currentGain = 1.0F;
   private int nextSongDelay = 100;

   public boolean isPlayingMusic(Music arg0_m809870f2354656ed) {
      return this.currentMusic == null ? false : arg0_m809870f2354656ed.getEvent().value().location().equals(this.currentMusic.getLocation());
   }

   public void startPlaying(MusicInfo arg0_ma397b547e7fd8ce5) {
      this.currentMusic = SimpleSoundInstance.forMusic(arg0_ma397b547e7fd8ce5.music().getEvent().value());
      if (this.currentMusic.getSound() != SoundManager.EMPTY_SOUND) {
         this.minecraft.getSoundManager().play(this.currentMusic);
         this.minecraft.getSoundManager().setVolume(this.currentMusic, arg0_ma397b547e7fd8ce5.volume());
      }

      this.nextSongDelay = Integer.MAX_VALUE;
      this.currentGain = arg0_ma397b547e7fd8ce5.volume();
   }

   public void tick() {
      MusicInfo local1_1_mcfb308a5225a8c93 = this.minecraft.getSituationalMusic();
      float local2_2_mcfb308a5225a8c93 = local1_1_mcfb308a5225a8c93.volume();
      if (this.currentMusic != null && this.currentGain != local2_2_mcfb308a5225a8c93) {
         boolean local3_3_mcfb308a5225a8c93 = this.fadePlaying(local2_2_mcfb308a5225a8c93);
         if (!local3_3_mcfb308a5225a8c93) {
            return;
         }
      }

      Music local3_5_mcfb308a5225a8c93 = local1_1_mcfb308a5225a8c93.music();
      if (local3_5_mcfb308a5225a8c93 == null) {
         this.nextSongDelay = Math.max(this.nextSongDelay, 100);
      } else {
         if (this.currentMusic != null) {
            if (local1_1_mcfb308a5225a8c93.canReplace(this.currentMusic)) {
               this.minecraft.getSoundManager().stop(this.currentMusic);
               this.nextSongDelay = Mth.nextInt(this.random, 0, local3_5_mcfb308a5225a8c93.getMinDelay() / 2);
            }

            if (!this.minecraft.getSoundManager().isActive(this.currentMusic)) {
               this.currentMusic = null;
               this.nextSongDelay = Math.min(
                  this.nextSongDelay, Mth.nextInt(this.random, local3_5_mcfb308a5225a8c93.getMinDelay(), local3_5_mcfb308a5225a8c93.getMaxDelay())
               );
            }
         }

         this.nextSongDelay = Math.min(this.nextSongDelay, local3_5_mcfb308a5225a8c93.getMaxDelay());
         if (this.currentMusic == null && this.nextSongDelay-- <= 0) {
            this.startPlaying(local1_1_mcfb308a5225a8c93);
         }
      }
   }

   public MusicManager(Minecraft arg0_me2644905512ea69c) {
      this.minecraft = arg0_me2644905512ea69c;
   }

   public void stopPlaying() {
      if (this.currentMusic != null) {
         this.minecraft.getSoundManager().stop(this.currentMusic);
         this.currentMusic = null;
      }

      this.nextSongDelay += 100;
   }

   public void stopPlaying(Music arg0_m1e8754a5b89955c0) {
      if (this.isPlayingMusic(arg0_m1e8754a5b89955c0)) {
         this.stopPlaying();
      }
   }

   private boolean fadePlaying(float arg0_mee869444a29f08be) {
      if (this.currentMusic == null) {
         return false;
      }

      if (this.currentGain == arg0_mee869444a29f08be) {
         return true;
      }

      if (this.currentGain < arg0_mee869444a29f08be) {
         this.currentGain = this.currentGain + Mth.clamp(this.currentGain, 5.0E-4F, 0.005F);
         if (this.currentGain > arg0_mee869444a29f08be) {
            this.currentGain = arg0_mee869444a29f08be;
         }
      } else {
         this.currentGain = 0.03F * arg0_mee869444a29f08be + 0.97F * this.currentGain;
         if (Math.abs(this.currentGain - arg0_mee869444a29f08be) < 1.0E-4F || this.currentGain < arg0_mee869444a29f08be) {
            this.currentGain = arg0_mee869444a29f08be;
         }
      }

      this.currentGain = Mth.clamp(this.currentGain, 0.0F, 1.0F);
      if (this.currentGain <= 1.0E-4F) {
         this.stopPlaying();
         return false;
      } else {
         this.minecraft.getSoundManager().setVolume(this.currentMusic, this.currentGain);
         return true;
      }
   }
}
