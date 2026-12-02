package net.minecraft.client.resources.sounds;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BiomeAmbientSoundsHandler implements AmbientSoundHandler {
   private static final int LOOP_SOUND_CROSS_FADE_TIME = 40;
   private static final float SKY_MOOD_RECOVERY_RATE = 0.001F;
   private final LocalPlayer player;
   private final SoundManager soundManager;
   private final BiomeManager biomeManager;
   private final RandomSource random;
   private final Object2ObjectArrayMap<Biome, BiomeAmbientSoundsHandler.LoopSoundInstance> loopSounds = new Object2ObjectArrayMap<>();
   private Optional<AmbientMoodSettings> moodSettings = Optional.empty();
   private Optional<AmbientAdditionsSettings> additionsSettings = Optional.empty();
   private float moodiness;
   @Nullable
   private Biome previousBiome;

   public BiomeAmbientSoundsHandler(LocalPlayer arg0_m256fe21ec785f399, SoundManager arg1_m256fe21ec785f399, BiomeManager arg2_m256fe21ec785f399) {
      this.random = arg0_m256fe21ec785f399.level().getRandom();
      this.player = arg0_m256fe21ec785f399;
      this.soundManager = arg1_m256fe21ec785f399;
      this.biomeManager = arg2_m256fe21ec785f399;
   }

   public float getMoodiness() {
      return this.moodiness;
   }

   @Override
   public void tick() {
      this.loopSounds.values().removeIf(AbstractTickableSoundInstance::isStopped);
      Biome local1_1_m960cee1ba61177aa = this.biomeManager.getNoiseBiomeAtPosition(this.player.getX(), this.player.getY(), this.player.getZ()).value();
      if (local1_1_m960cee1ba61177aa != this.previousBiome) {
         this.previousBiome = local1_1_m960cee1ba61177aa;
         this.moodSettings = local1_1_m960cee1ba61177aa.getAmbientMood();
         this.additionsSettings = local1_1_m960cee1ba61177aa.getAmbientAdditions();
         this.loopSounds.values().forEach(BiomeAmbientSoundsHandler.LoopSoundInstance::fadeOut);
         local1_1_m960cee1ba61177aa.getAmbientLoop()
            .ifPresent(arg1_m22b71a13a369bbac -> this.loopSounds.compute(local1_1_m960cee1ba61177aa, (arg1_mdbfdde6bde44d41e, arg2_mdbfdde6bde44d41e) -> {
               if (arg2_mdbfdde6bde44d41e == null) {
                  arg2_mdbfdde6bde44d41e = new BiomeAmbientSoundsHandler.LoopSoundInstance((SoundEvent)arg1_m22b71a13a369bbac.value());
                  this.soundManager.play(arg2_mdbfdde6bde44d41e);
               }

               arg2_mdbfdde6bde44d41e.fadeIn();
               return (BiomeAmbientSoundsHandler.LoopSoundInstance)arg2_mdbfdde6bde44d41e;
            }));
      }

      this.additionsSettings.ifPresent(arg0_mc9248c84f23ffdc0 -> {
         if (this.random.nextDouble() < arg0_mc9248c84f23ffdc0.getTickChance()) {
            this.soundManager.play(SimpleSoundInstance.forAmbientAddition(arg0_mc9248c84f23ffdc0.getSoundEvent().value()));
         }
      });
      this.moodSettings
         .ifPresent(
            arg0_maa0c2768dea7f053 -> {
               Level local2_1_maa0c2768dea7f053 = this.player.level();
               int local3_2_maa0c2768dea7f053 = arg0_maa0c2768dea7f053.getBlockSearchExtent() * 2 + 1;
               BlockPos local4_3_maa0c2768dea7f053 = BlockPos.containing(
                  this.player.getX() + this.random.nextInt(local3_2_maa0c2768dea7f053) - arg0_maa0c2768dea7f053.getBlockSearchExtent(),
                  this.player.getEyeY() + this.random.nextInt(local3_2_maa0c2768dea7f053) - arg0_maa0c2768dea7f053.getBlockSearchExtent(),
                  this.player.getZ() + this.random.nextInt(local3_2_maa0c2768dea7f053) - arg0_maa0c2768dea7f053.getBlockSearchExtent()
               );
               int local5_4_maa0c2768dea7f053 = local2_1_maa0c2768dea7f053.getBrightness(LightLayer.SKY, local4_3_maa0c2768dea7f053);
               if (local5_4_maa0c2768dea7f053 > 0) {
                  this.moodiness -= local5_4_maa0c2768dea7f053 / 15.0F * 0.001F;
               } else {
                  this.moodiness = this.moodiness
                     - (float)(local2_1_maa0c2768dea7f053.getBrightness(LightLayer.BLOCK, local4_3_maa0c2768dea7f053) - 1)
                        / arg0_maa0c2768dea7f053.getTickDelay();
               }

               if (this.moodiness >= 1.0F) {
                  double local6_7_maa0c2768dea7f053 = local4_3_maa0c2768dea7f053.getX() + 0.5;
                  double local8_8_maa0c2768dea7f053 = local4_3_maa0c2768dea7f053.getY() + 0.5;
                  double local10_9_maa0c2768dea7f053 = local4_3_maa0c2768dea7f053.getZ() + 0.5;
                  double local12_10_maa0c2768dea7f053 = local6_7_maa0c2768dea7f053 - this.player.getX();
                  double local14_11_maa0c2768dea7f053 = local8_8_maa0c2768dea7f053 - this.player.getEyeY();
                  double local16_12_maa0c2768dea7f053 = local10_9_maa0c2768dea7f053 - this.player.getZ();
                  double local18_13_maa0c2768dea7f053 = Math.sqrt(
                     local12_10_maa0c2768dea7f053 * local12_10_maa0c2768dea7f053
                        + local14_11_maa0c2768dea7f053 * local14_11_maa0c2768dea7f053
                        + local16_12_maa0c2768dea7f053 * local16_12_maa0c2768dea7f053
                  );
                  double local20_14_maa0c2768dea7f053 = local18_13_maa0c2768dea7f053 + arg0_maa0c2768dea7f053.getSoundPositionOffset();
                  SimpleSoundInstance local22_15_maa0c2768dea7f053 = SimpleSoundInstance.forAmbientMood(
                     arg0_maa0c2768dea7f053.getSoundEvent().value(),
                     this.random,
                     this.player.getX() + local12_10_maa0c2768dea7f053 / local18_13_maa0c2768dea7f053 * local20_14_maa0c2768dea7f053,
                     this.player.getEyeY() + local14_11_maa0c2768dea7f053 / local18_13_maa0c2768dea7f053 * local20_14_maa0c2768dea7f053,
                     this.player.getZ() + local16_12_maa0c2768dea7f053 / local18_13_maa0c2768dea7f053 * local20_14_maa0c2768dea7f053
                  );
                  this.soundManager.play(local22_15_maa0c2768dea7f053);
                  this.moodiness = 0.0F;
               } else {
                  this.moodiness = Math.max(this.moodiness, 0.0F);
               }
            }
         );
   }

   @OnlyIn(Dist.CLIENT)
   public static class LoopSoundInstance extends AbstractTickableSoundInstance {
      private int fadeDirection;
      private int fade;

      public void fadeIn() {
         this.fade = Math.max(0, this.fade);
         this.fadeDirection = 1;
      }

      public void fadeOut() {
         this.fade = Math.min(this.fade, 40);
         this.fadeDirection = -1;
      }

      @Override
      public void tick() {
         if (this.fade < 0) {
            this.stop();
         }

         this.fade = this.fade + this.fadeDirection;
         this.volume = Mth.clamp(this.fade / 40.0F, 0.0F, 1.0F);
      }

      public LoopSoundInstance(SoundEvent var1) {
         super(var1, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.looping = true;
         this.delay = 0;
         this.volume = 1.0F;
         this.relative = true;
      }
   }
}
