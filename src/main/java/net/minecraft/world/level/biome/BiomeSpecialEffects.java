package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.SimpleWeightedRandomList;

public class BiomeSpecialEffects {
   public static final Codec<BiomeSpecialEffects> CODEC = RecordCodecBuilder.create(
      arg0_m7c9516129b8b1043 -> arg0_m7c9516129b8b1043.group(
            Codec.INT.fieldOf("fog_color").forGetter(arg0_m329dbdefe4cec3b6 -> arg0_m329dbdefe4cec3b6.fogColor),
            Codec.INT.fieldOf("water_color").forGetter(arg0_meb369d4106c302ab -> arg0_meb369d4106c302ab.waterColor),
            Codec.INT.fieldOf("water_fog_color").forGetter(arg0_mdfdea33347116a70 -> arg0_mdfdea33347116a70.waterFogColor),
            Codec.INT.fieldOf("sky_color").forGetter(arg0_mae532acee9c6fe78 -> arg0_mae532acee9c6fe78.skyColor),
            Codec.INT.optionalFieldOf("foliage_color").forGetter(arg0_mbe4ab1c054536eb4 -> arg0_mbe4ab1c054536eb4.foliageColorOverride),
            Codec.INT.optionalFieldOf("grass_color").forGetter(arg0_m652597063577583d -> arg0_m652597063577583d.grassColorOverride),
            BiomeSpecialEffects.GrassColorModifier.CODEC
               .optionalFieldOf("grass_color_modifier", BiomeSpecialEffects.GrassColorModifier.NONE)
               .forGetter(arg0_m17dafec13a8a00e4 -> arg0_m17dafec13a8a00e4.grassColorModifier),
            AmbientParticleSettings.CODEC.optionalFieldOf("particle").forGetter(arg0_mdc2af9a8670b1a83 -> arg0_mdc2af9a8670b1a83.ambientParticleSettings),
            SoundEvent.CODEC.optionalFieldOf("ambient_sound").forGetter(arg0_maf16dd369c3c7938 -> arg0_maf16dd369c3c7938.ambientLoopSoundEvent),
            AmbientMoodSettings.CODEC.optionalFieldOf("mood_sound").forGetter(arg0_m07caef358c5ceba0 -> arg0_m07caef358c5ceba0.ambientMoodSettings),
            AmbientAdditionsSettings.CODEC
               .optionalFieldOf("additions_sound")
               .forGetter(arg0_maccaebb65bf0ac89 -> arg0_maccaebb65bf0ac89.ambientAdditionsSettings),
            SimpleWeightedRandomList.wrappedCodecAllowingEmpty(Music.CODEC)
               .optionalFieldOf("music")
               .forGetter(arg0_md731c98cc6a67477 -> arg0_md731c98cc6a67477.backgroundMusic),
            Codec.FLOAT.fieldOf("music_volume").orElse(1.0F).forGetter(arg0_mdc9bf7c177670212 -> arg0_mdc9bf7c177670212.backgroundMusicVolume)
         )
         .apply(arg0_m7c9516129b8b1043, BiomeSpecialEffects::new)
   );
   private final int fogColor;
   private final int waterColor;
   private final int waterFogColor;
   private final int skyColor;
   private final Optional<Integer> foliageColorOverride;
   private final Optional<Integer> grassColorOverride;
   private final BiomeSpecialEffects.GrassColorModifier grassColorModifier;
   private final Optional<AmbientParticleSettings> ambientParticleSettings;
   private final Optional<Holder<SoundEvent>> ambientLoopSoundEvent;
   private final Optional<AmbientMoodSettings> ambientMoodSettings;
   private final Optional<AmbientAdditionsSettings> ambientAdditionsSettings;
   private final Optional<SimpleWeightedRandomList<Music>> backgroundMusic;
   private final float backgroundMusicVolume;

   BiomeSpecialEffects(
      int arg0_m23353bfdd9a170ce,
      int arg1_m23353bfdd9a170ce,
      int arg2_m23353bfdd9a170ce,
      int arg3_m23353bfdd9a170ce,
      Optional<Integer> arg4_m23353bfdd9a170ce,
      Optional<Integer> arg5_m23353bfdd9a170ce,
      BiomeSpecialEffects.GrassColorModifier arg6_m23353bfdd9a170ce,
      Optional<AmbientParticleSettings> arg7_m23353bfdd9a170ce,
      Optional<Holder<SoundEvent>> arg8_m23353bfdd9a170ce,
      Optional<AmbientMoodSettings> arg9_m23353bfdd9a170ce,
      Optional<AmbientAdditionsSettings> arg10_m23353bfdd9a170ce,
      Optional<SimpleWeightedRandomList<Music>> arg11_m23353bfdd9a170ce,
      float arg12_m23353bfdd9a170ce
   ) {
      this.fogColor = arg0_m23353bfdd9a170ce;
      this.waterColor = arg1_m23353bfdd9a170ce;
      this.waterFogColor = arg2_m23353bfdd9a170ce;
      this.skyColor = arg3_m23353bfdd9a170ce;
      this.foliageColorOverride = arg4_m23353bfdd9a170ce;
      this.grassColorOverride = arg5_m23353bfdd9a170ce;
      this.grassColorModifier = arg6_m23353bfdd9a170ce;
      this.ambientParticleSettings = arg7_m23353bfdd9a170ce;
      this.ambientLoopSoundEvent = arg8_m23353bfdd9a170ce;
      this.ambientMoodSettings = arg9_m23353bfdd9a170ce;
      this.ambientAdditionsSettings = arg10_m23353bfdd9a170ce;
      this.backgroundMusic = arg11_m23353bfdd9a170ce;
      this.backgroundMusicVolume = arg12_m23353bfdd9a170ce;
   }

   public Optional<AmbientMoodSettings> getAmbientMoodSettings() {
      return this.ambientMoodSettings;
   }

   public int getWaterFogColor() {
      return this.waterFogColor;
   }

   public Optional<Holder<SoundEvent>> getAmbientLoopSoundEvent() {
      return this.ambientLoopSoundEvent;
   }

   public Optional<AmbientAdditionsSettings> getAmbientAdditionsSettings() {
      return this.ambientAdditionsSettings;
   }

   public Optional<AmbientParticleSettings> getAmbientParticleSettings() {
      return this.ambientParticleSettings;
   }

   public Optional<SimpleWeightedRandomList<Music>> getBackgroundMusic() {
      return this.backgroundMusic;
   }

   public int getSkyColor() {
      return this.skyColor;
   }

   public Optional<Integer> getFoliageColorOverride() {
      return this.foliageColorOverride;
   }

   public float getBackgroundMusicVolume() {
      return this.backgroundMusicVolume;
   }

   public Optional<Integer> getGrassColorOverride() {
      return this.grassColorOverride;
   }

   public int getWaterColor() {
      return this.waterColor;
   }

   public BiomeSpecialEffects.GrassColorModifier getGrassColorModifier() {
      return this.grassColorModifier;
   }

   public int getFogColor() {
      return this.fogColor;
   }

   public static class Builder {
      private OptionalInt fogColor = OptionalInt.empty();
      private OptionalInt waterColor = OptionalInt.empty();
      private OptionalInt waterFogColor = OptionalInt.empty();
      private OptionalInt skyColor = OptionalInt.empty();
      private Optional<Integer> foliageColorOverride = Optional.empty();
      private Optional<Integer> grassColorOverride = Optional.empty();
      private BiomeSpecialEffects.GrassColorModifier grassColorModifier = BiomeSpecialEffects.GrassColorModifier.NONE;
      private Optional<AmbientParticleSettings> ambientParticle = Optional.empty();
      private Optional<Holder<SoundEvent>> ambientLoopSoundEvent = Optional.empty();
      private Optional<AmbientMoodSettings> ambientMoodSettings = Optional.empty();
      private Optional<AmbientAdditionsSettings> ambientAdditionsSettings = Optional.empty();
      private Optional<SimpleWeightedRandomList<Music>> backgroundMusic = Optional.empty();
      private float backgroundMusicVolume = 1.0F;

      public BiomeSpecialEffects.Builder foliageColorOverride(int arg0_m5d6473a21f8224be) {
         this.foliageColorOverride = Optional.of(arg0_m5d6473a21f8224be);
         return this;
      }

      public BiomeSpecialEffects.Builder ambientLoopSound(Holder<SoundEvent> arg0_m6eb4ca10d8832ecb) {
         this.ambientLoopSoundEvent = Optional.of(arg0_m6eb4ca10d8832ecb);
         return this;
      }

      public BiomeSpecialEffects build() {
         return new BiomeSpecialEffects(
            this.fogColor.orElseThrow(() -> new IllegalStateException("Missing 'fog' color.")),
            this.waterColor.orElseThrow(() -> new IllegalStateException("Missing 'water' color.")),
            this.waterFogColor.orElseThrow(() -> new IllegalStateException("Missing 'water fog' color.")),
            this.skyColor.orElseThrow(() -> new IllegalStateException("Missing 'sky' color.")),
            this.foliageColorOverride,
            this.grassColorOverride,
            this.grassColorModifier,
            this.ambientParticle,
            this.ambientLoopSoundEvent,
            this.ambientMoodSettings,
            this.ambientAdditionsSettings,
            this.backgroundMusic,
            this.backgroundMusicVolume
         );
      }

      public BiomeSpecialEffects.Builder ambientAdditionsSound(AmbientAdditionsSettings arg0_m41fd71e7e29318ff) {
         this.ambientAdditionsSettings = Optional.of(arg0_m41fd71e7e29318ff);
         return this;
      }

      public BiomeSpecialEffects.Builder silenceAllBackgroundMusic() {
         return this.backgroundMusic(SimpleWeightedRandomList.empty()).backgroundMusicVolume(0.0F);
      }

      public BiomeSpecialEffects.Builder ambientMoodSound(AmbientMoodSettings arg0_m3df629e8a5819932) {
         this.ambientMoodSettings = Optional.of(arg0_m3df629e8a5819932);
         return this;
      }

      public BiomeSpecialEffects.Builder ambientParticle(AmbientParticleSettings arg0_m55ecebc5db8d0270) {
         this.ambientParticle = Optional.of(arg0_m55ecebc5db8d0270);
         return this;
      }

      public BiomeSpecialEffects.Builder backgroundMusic(@Nullable Music arg0_maa5368731c698633) {
         if (arg0_maa5368731c698633 == null) {
            this.backgroundMusic = Optional.empty();
            return this;
         } else {
            this.backgroundMusic = Optional.of(SimpleWeightedRandomList.single(arg0_maa5368731c698633));
            return this;
         }
      }

      public BiomeSpecialEffects.Builder backgroundMusic(SimpleWeightedRandomList<Music> arg0_m6b3b07fa0648f879) {
         this.backgroundMusic = Optional.of(arg0_m6b3b07fa0648f879);
         return this;
      }

      public BiomeSpecialEffects.Builder waterColor(int arg0_m7eeb101495c55b79) {
         this.waterColor = OptionalInt.of(arg0_m7eeb101495c55b79);
         return this;
      }

      public BiomeSpecialEffects.Builder fogColor(int arg0_mcd8d00b319112c62) {
         this.fogColor = OptionalInt.of(arg0_mcd8d00b319112c62);
         return this;
      }

      public BiomeSpecialEffects.Builder backgroundMusicVolume(float arg0_m7afd8013e425c886) {
         this.backgroundMusicVolume = arg0_m7afd8013e425c886;
         return this;
      }

      public BiomeSpecialEffects.Builder skyColor(int arg0_mcb12dffde17e921f) {
         this.skyColor = OptionalInt.of(arg0_mcb12dffde17e921f);
         return this;
      }

      public BiomeSpecialEffects.Builder waterFogColor(int arg0_m36719887a0b26282) {
         this.waterFogColor = OptionalInt.of(arg0_m36719887a0b26282);
         return this;
      }

      public BiomeSpecialEffects.Builder grassColorOverride(int arg0_mddc52444ec66328e) {
         this.grassColorOverride = Optional.of(arg0_mddc52444ec66328e);
         return this;
      }

      public BiomeSpecialEffects.Builder grassColorModifier(BiomeSpecialEffects.GrassColorModifier arg0_m3495bc181c8d7f8f) {
         this.grassColorModifier = arg0_m3495bc181c8d7f8f;
         return this;
      }
   }

   public enum GrassColorModifier implements StringRepresentable {
      NONE("none") {
         @Override
         public int modifyColor(double arg0_m4b8bc6a0efc2c8e5, double arg1_m4b8bc6a0efc2c8e5, int arg2_m4b8bc6a0efc2c8e5) {
            return arg2_m4b8bc6a0efc2c8e5;
         }
      },
      DARK_FOREST("dark_forest") {
         @Override
         public int modifyColor(double arg0_mdd4ae82b2d03cc1d, double arg1_mdd4ae82b2d03cc1d, int arg2_mdd4ae82b2d03cc1d) {
            return (arg2_mdd4ae82b2d03cc1d & 16711422) + 2634762 >> 1;
         }
      },
      SWAMP("swamp") {
         @Override
         public int modifyColor(double arg0_m8f10bc8bb0065658, double arg1_m8f10bc8bb0065658, int arg2_m8f10bc8bb0065658) {
            double local6_1_m8f10bc8bb0065658 = Biome.BIOME_INFO_NOISE.getValue(arg0_m8f10bc8bb0065658 * 0.0225, arg1_m8f10bc8bb0065658 * 0.0225, false);
            return local6_1_m8f10bc8bb0065658 < -0.1 ? 5011004 : 6975545;
         }
      };

      private final String name;
      public static final Codec<BiomeSpecialEffects.GrassColorModifier> CODEC = StringRepresentable.fromEnum(BiomeSpecialEffects.GrassColorModifier::values);

      public abstract int modifyColor(double var1, double var3, int var5);

      GrassColorModifier(String var3) {
         this.name = var3;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
