package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class Biome {
   public static final Codec<Biome> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m63ee1e697eebc08c -> arg0_m63ee1e697eebc08c.group(
            Biome.ClimateSettings.CODEC.forGetter(arg0_m615908cbcc19b037 -> arg0_m615908cbcc19b037.climateSettings),
            BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(arg0_m020ffba3e00a0c55 -> arg0_m020ffba3e00a0c55.specialEffects),
            BiomeGenerationSettings.CODEC.forGetter(arg0_md711fca4d7a05ccb -> arg0_md711fca4d7a05ccb.generationSettings),
            MobSpawnSettings.CODEC.forGetter(arg0_ma992d35abb2a3bc3 -> arg0_ma992d35abb2a3bc3.mobSettings)
         )
         .apply(arg0_m63ee1e697eebc08c, Biome::new)
   );
   public static final Codec<Biome> NETWORK_CODEC = RecordCodecBuilder.create(
      arg0_mba419100daef4c4b -> arg0_mba419100daef4c4b.group(
            Biome.ClimateSettings.CODEC.forGetter(arg0_m0e4738e5c4f26fa5 -> arg0_m0e4738e5c4f26fa5.climateSettings),
            BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(arg0_m197a63fa5948b13e -> arg0_m197a63fa5948b13e.specialEffects)
         )
         .apply(
            arg0_mba419100daef4c4b,
            (arg0_ma4fb1b9f5f342eec, arg1_ma4fb1b9f5f342eec) -> new Biome(
               arg0_ma4fb1b9f5f342eec, arg1_ma4fb1b9f5f342eec, BiomeGenerationSettings.EMPTY, MobSpawnSettings.EMPTY
            )
         )
   );
   public static final Codec<Holder<Biome>> CODEC = RegistryFileCodec.create(Registries.BIOME, DIRECT_CODEC);
   public static final Codec<HolderSet<Biome>> LIST_CODEC = RegistryCodecs.homogeneousList(Registries.BIOME, DIRECT_CODEC);
   private static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(new LegacyRandomSource(1234L)), ImmutableList.of(0));
   static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(
      new WorldgenRandom(new LegacyRandomSource(3456L)), ImmutableList.of(-2, -1, 0)
   );
   @Deprecated(forRemoval = true)
   public static final PerlinSimplexNoise BIOME_INFO_NOISE = new PerlinSimplexNoise(new WorldgenRandom(new LegacyRandomSource(2345L)), ImmutableList.of(0));
   private static final int TEMPERATURE_CACHE_SIZE = 1024;
   private final Biome.ClimateSettings climateSettings;
   private final BiomeGenerationSettings generationSettings;
   private final MobSpawnSettings mobSettings;
   private final BiomeSpecialEffects specialEffects;
   private final ThreadLocal<Long2FloatLinkedOpenHashMap> temperatureCache = ThreadLocal.withInitial(() -> Util.make(() -> {
      Long2FloatLinkedOpenHashMap local1_1_m7a139b146f64fef8 = new Long2FloatLinkedOpenHashMap(1024, 0.25F) {
         @Override
         protected void rehash(int arg0_mc64428aae29b4c83) {
         }
      };
      local1_1_m7a139b146f64fef8.defaultReturnValue(Float.NaN);
      return local1_1_m7a139b146f64fef8;
   }));

   public MobSpawnSettings getMobSettings() {
      return this.mobSettings;
   }

   public boolean shouldMeltFrozenOceanIcebergSlightly(BlockPos arg0_mff7cca6ef6254719, int arg1_mff7cca6ef6254719) {
      return this.getTemperature(arg0_mff7cca6ef6254719, arg1_mff7cca6ef6254719) > 0.1F;
   }

   public Optional<AmbientAdditionsSettings> getAmbientAdditions() {
      return this.specialEffects.getAmbientAdditionsSettings();
   }

   public float getBaseTemperature() {
      return this.climateSettings.temperature;
   }

   public int getSkyColor() {
      return this.specialEffects.getSkyColor();
   }

   public int getWaterFogColor() {
      return this.specialEffects.getWaterFogColor();
   }

   public Optional<SimpleWeightedRandomList<Music>> getBackgroundMusic() {
      return this.specialEffects.getBackgroundMusic();
   }

   public boolean shouldSnow(LevelReader arg0_me7f03211fcc69ea1, BlockPos arg1_me7f03211fcc69ea1) {
      if (this.warmEnoughToRain(arg1_me7f03211fcc69ea1, arg0_me7f03211fcc69ea1.getSeaLevel())) {
         return false;
      }

      if (arg0_me7f03211fcc69ea1.isInsideBuildHeight(arg1_me7f03211fcc69ea1.getY())
         && arg0_me7f03211fcc69ea1.getBrightness(LightLayer.BLOCK, arg1_me7f03211fcc69ea1) < 10) {
         BlockState local3_2_me7f03211fcc69ea1 = arg0_me7f03211fcc69ea1.getBlockState(arg1_me7f03211fcc69ea1);
         if ((local3_2_me7f03211fcc69ea1.isAir() || local3_2_me7f03211fcc69ea1.is(Blocks.SNOW))
            && Blocks.SNOW.defaultBlockState().canSurvive(arg0_me7f03211fcc69ea1, arg1_me7f03211fcc69ea1)) {
            return true;
         }
      }

      return false;
   }

   @Deprecated
   private float getTemperature(BlockPos arg0_m88ff9584bb473682, int arg1_m88ff9584bb473682) {
      long local3_1_m88ff9584bb473682 = arg0_m88ff9584bb473682.asLong();
      Long2FloatLinkedOpenHashMap local5_2_m88ff9584bb473682 = this.temperatureCache.get();
      float local6_3_m88ff9584bb473682 = local5_2_m88ff9584bb473682.get(local3_1_m88ff9584bb473682);
      if (!Float.isNaN(local6_3_m88ff9584bb473682)) {
         return local6_3_m88ff9584bb473682;
      }

      float local7_5_m88ff9584bb473682 = this.getHeightAdjustedTemperature(arg0_m88ff9584bb473682, arg1_m88ff9584bb473682);
      if (local5_2_m88ff9584bb473682.size() == 1024) {
         local5_2_m88ff9584bb473682.removeFirstFloat();
      }

      local5_2_m88ff9584bb473682.put(local3_1_m88ff9584bb473682, local7_5_m88ff9584bb473682);
      return local7_5_m88ff9584bb473682;
   }

   public int getGrassColor(double arg0_mf9eb00862c53982e, double arg1_mf9eb00862c53982e) {
      int local5_1_mf9eb00862c53982e = this.specialEffects.getGrassColorOverride().orElseGet(this::getGrassColorFromTexture);
      return this.specialEffects.getGrassColorModifier().modifyColor(arg0_mf9eb00862c53982e, arg1_mf9eb00862c53982e, local5_1_mf9eb00862c53982e);
   }

   private int getFoliageColorFromTexture() {
      double local1_1_m56c3159fe1a9e235 = Mth.clamp(this.climateSettings.temperature, 0.0F, 1.0F);
      double local3_2_m56c3159fe1a9e235 = Mth.clamp(this.climateSettings.downfall, 0.0F, 1.0F);
      return FoliageColor.get(local1_1_m56c3159fe1a9e235, local3_2_m56c3159fe1a9e235);
   }

   public boolean shouldFreeze(LevelReader arg0_mdf1113d305c8761c, BlockPos arg1_mdf1113d305c8761c, boolean arg2_mdf1113d305c8761c) {
      if (this.warmEnoughToRain(arg1_mdf1113d305c8761c, arg0_mdf1113d305c8761c.getSeaLevel())) {
         return false;
      }

      if (arg0_mdf1113d305c8761c.isInsideBuildHeight(arg1_mdf1113d305c8761c.getY())
         && arg0_mdf1113d305c8761c.getBrightness(LightLayer.BLOCK, arg1_mdf1113d305c8761c) < 10) {
         BlockState local4_2_mdf1113d305c8761c = arg0_mdf1113d305c8761c.getBlockState(arg1_mdf1113d305c8761c);
         FluidState local5_3_mdf1113d305c8761c = arg0_mdf1113d305c8761c.getFluidState(arg1_mdf1113d305c8761c);
         if (local5_3_mdf1113d305c8761c.getType() == Fluids.WATER && local4_2_mdf1113d305c8761c.getBlock() instanceof LiquidBlock) {
            if (!arg2_mdf1113d305c8761c) {
               return true;
            }

            boolean local6_7_mdf1113d305c8761c = arg0_mdf1113d305c8761c.isWaterAt(arg1_mdf1113d305c8761c.west())
               && arg0_mdf1113d305c8761c.isWaterAt(arg1_mdf1113d305c8761c.east())
               && arg0_mdf1113d305c8761c.isWaterAt(arg1_mdf1113d305c8761c.north())
               && arg0_mdf1113d305c8761c.isWaterAt(arg1_mdf1113d305c8761c.south());
            if (!local6_7_mdf1113d305c8761c) {
               return true;
            }
         }
      }

      return false;
   }

   public int getWaterColor() {
      return this.specialEffects.getWaterColor();
   }

   public Biome.Precipitation getPrecipitationAt(BlockPos arg0_m973c824f4ced5ced, int arg1_m973c824f4ced5ced) {
      if (!this.hasPrecipitation()) {
         return Biome.Precipitation.NONE;
      } else {
         return this.coldEnoughToSnow(arg0_m973c824f4ced5ced, arg1_m973c824f4ced5ced) ? Biome.Precipitation.SNOW : Biome.Precipitation.RAIN;
      }
   }

   public boolean coldEnoughToSnow(BlockPos arg0_m7049abb0d7707d9d, int arg1_m7049abb0d7707d9d) {
      return !this.warmEnoughToRain(arg0_m7049abb0d7707d9d, arg1_m7049abb0d7707d9d);
   }

   public Optional<Holder<SoundEvent>> getAmbientLoop() {
      return this.specialEffects.getAmbientLoopSoundEvent();
   }

   public int getFoliageColor() {
      return this.specialEffects.getFoliageColorOverride().orElseGet(this::getFoliageColorFromTexture);
   }

   public float britvaDownfall() {
      return this.climateSettings.downfall;
   }

   public Optional<AmbientParticleSettings> getAmbientParticle() {
      return this.specialEffects.getAmbientParticleSettings();
   }

   public BiomeGenerationSettings getGenerationSettings() {
      return this.generationSettings;
   }

   public boolean shouldFreeze(LevelReader arg0_m7f85e0f4f6efcca4, BlockPos arg1_m7f85e0f4f6efcca4) {
      return this.shouldFreeze(arg0_m7f85e0f4f6efcca4, arg1_m7f85e0f4f6efcca4, true);
   }

   private float getHeightAdjustedTemperature(BlockPos arg0_m4110dcb29af9bd9e, int arg1_m4110dcb29af9bd9e) {
      float local3_1_m4110dcb29af9bd9e = this.climateSettings.temperatureModifier.modifyTemperature(arg0_m4110dcb29af9bd9e, this.getBaseTemperature());
      int local4_2_m4110dcb29af9bd9e = arg1_m4110dcb29af9bd9e + 17;
      if (arg0_m4110dcb29af9bd9e.getY() > local4_2_m4110dcb29af9bd9e) {
         float local5_3_m4110dcb29af9bd9e = (float)(
            TEMPERATURE_NOISE.getValue(arg0_m4110dcb29af9bd9e.getX() / 8.0F, arg0_m4110dcb29af9bd9e.getZ() / 8.0F, false) * 8.0
         );
         return local3_1_m4110dcb29af9bd9e - (local5_3_m4110dcb29af9bd9e + arg0_m4110dcb29af9bd9e.getY() - local4_2_m4110dcb29af9bd9e) * 0.05F / 40.0F;
      } else {
         return local3_1_m4110dcb29af9bd9e;
      }
   }

   private int getGrassColorFromTexture() {
      double local1_1_m41413c8d20f48555 = Mth.clamp(this.climateSettings.temperature, 0.0F, 1.0F);
      double local3_2_m41413c8d20f48555 = Mth.clamp(this.climateSettings.downfall, 0.0F, 1.0F);
      return GrassColor.get(local1_1_m41413c8d20f48555, local3_2_m41413c8d20f48555);
   }

   public float getBackgroundMusicVolume() {
      return this.specialEffects.getBackgroundMusicVolume();
   }

   Biome(
      Biome.ClimateSettings arg0_mc063486f85c95fc4,
      BiomeSpecialEffects arg1_mc063486f85c95fc4,
      BiomeGenerationSettings arg2_mc063486f85c95fc4,
      MobSpawnSettings arg3_mc063486f85c95fc4
   ) {
      this.climateSettings = arg0_mc063486f85c95fc4;
      this.generationSettings = arg2_mc063486f85c95fc4;
      this.mobSettings = arg3_mc063486f85c95fc4;
      this.specialEffects = arg1_mc063486f85c95fc4;
   }

   public boolean warmEnoughToRain(BlockPos arg0_m721521af19feec9b, int arg1_m721521af19feec9b) {
      return this.getTemperature(arg0_m721521af19feec9b, arg1_m721521af19feec9b) >= 0.15F;
   }

   public boolean hasPrecipitation() {
      return this.climateSettings.hasPrecipitation();
   }

   public int getFogColor() {
      return this.specialEffects.getFogColor();
   }

   public Optional<AmbientMoodSettings> getAmbientMood() {
      return this.specialEffects.getAmbientMoodSettings();
   }

   public BiomeSpecialEffects getSpecialEffects() {
      return this.specialEffects;
   }

   public static class BiomeBuilder {
      private boolean hasPrecipitation = true;
      @Nullable
      private Float temperature;
      private Biome.TemperatureModifier temperatureModifier = Biome.TemperatureModifier.NONE;
      @Nullable
      private Float downfall;
      @Nullable
      private BiomeSpecialEffects specialEffects;
      @Nullable
      private MobSpawnSettings mobSpawnSettings;
      @Nullable
      private BiomeGenerationSettings generationSettings;

      @Override
      public String toString() {
         return "BiomeBuilder{\nhasPrecipitation="
            + this.hasPrecipitation
            + ",\ntemperature="
            + this.temperature
            + ",\ntemperatureModifier="
            + this.temperatureModifier
            + ",\ndownfall="
            + this.downfall
            + ",\nspecialEffects="
            + this.specialEffects
            + ",\nmobSpawnSettings="
            + this.mobSpawnSettings
            + ",\ngenerationSettings="
            + this.generationSettings
            + ",\n}";
      }

      public Biome.BiomeBuilder temperature(float arg0_m8cbb770ea553c954) {
         this.temperature = arg0_m8cbb770ea553c954;
         return this;
      }

      public Biome.BiomeBuilder generationSettings(BiomeGenerationSettings arg0_m7eb36ff93bb79685) {
         this.generationSettings = arg0_m7eb36ff93bb79685;
         return this;
      }

      public Biome.BiomeBuilder downfall(float arg0_m11531ad5ab44f940) {
         this.downfall = arg0_m11531ad5ab44f940;
         return this;
      }

      public Biome.BiomeBuilder temperatureAdjustment(Biome.TemperatureModifier arg0_mccb78d7062f60545) {
         this.temperatureModifier = arg0_mccb78d7062f60545;
         return this;
      }

      public Biome.BiomeBuilder mobSpawnSettings(MobSpawnSettings arg0_m3e6d66e28e8ed872) {
         this.mobSpawnSettings = arg0_m3e6d66e28e8ed872;
         return this;
      }

      public Biome.BiomeBuilder hasPrecipitation(boolean arg0_mee4a3e77872a5f47) {
         this.hasPrecipitation = arg0_mee4a3e77872a5f47;
         return this;
      }

      public Biome build() {
         if (this.temperature != null
            && this.downfall != null
            && this.specialEffects != null
            && this.mobSpawnSettings != null
            && this.generationSettings != null) {
            return new Biome(
               new Biome.ClimateSettings(this.hasPrecipitation, this.temperature, this.temperatureModifier, this.downfall),
               this.specialEffects,
               this.generationSettings,
               this.mobSpawnSettings
            );
         } else {
            throw new IllegalStateException("You are missing parameters to build a proper biome\n" + this);
         }
      }

      public Biome.BiomeBuilder specialEffects(BiomeSpecialEffects arg0_m424532f2b2172a0d) {
         this.specialEffects = arg0_m424532f2b2172a0d;
         return this;
      }
   }

   record ClimateSettings(boolean hasPrecipitation, float temperature, Biome.TemperatureModifier temperatureModifier, float downfall) {
      public static final MapCodec<Biome.ClimateSettings> CODEC = RecordCodecBuilder.mapCodec(
         arg0_me38d4cc812f26e97 -> arg0_me38d4cc812f26e97.group(
               Codec.BOOL.fieldOf("has_precipitation").forGetter(arg0_m9508eda99ce96a5d -> arg0_m9508eda99ce96a5d.hasPrecipitation),
               Codec.FLOAT.fieldOf("temperature").forGetter(arg0_m9a01d12e51fdca0d -> arg0_m9a01d12e51fdca0d.temperature),
               Biome.TemperatureModifier.CODEC
                  .optionalFieldOf("temperature_modifier", Biome.TemperatureModifier.NONE)
                  .forGetter(arg0_m4dd031b8e146f4c8 -> arg0_m4dd031b8e146f4c8.temperatureModifier),
               Codec.FLOAT.fieldOf("downfall").forGetter(arg0_m08842fe8b45666d1 -> arg0_m08842fe8b45666d1.downfall)
            )
            .apply(arg0_me38d4cc812f26e97, Biome.ClimateSettings::new)
      );
   }

   public enum Precipitation implements StringRepresentable {
      NONE("none"),
      RAIN("rain"),
      SNOW("snow");

      public static final Codec<Biome.Precipitation> CODEC = StringRepresentable.fromEnum(Biome.Precipitation::values);
      private final String name;

      Precipitation(String var3) {
         this.name = var3;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   public enum TemperatureModifier implements StringRepresentable {
      NONE("none") {
         @Override
         public float modifyTemperature(BlockPos arg0_mef5fb634123f2367, float arg1_mef5fb634123f2367) {
            return arg1_mef5fb634123f2367;
         }
      },
      FROZEN("frozen") {
         @Override
         public float modifyTemperature(BlockPos arg0_mc180e001ea47407f, float arg1_mc180e001ea47407f) {
            double local3_1_mc180e001ea47407f = Biome.FROZEN_TEMPERATURE_NOISE
                  .getValue(arg0_mc180e001ea47407f.getX() * 0.05, arg0_mc180e001ea47407f.getZ() * 0.05, false)
               * 7.0;
            double local5_2_mc180e001ea47407f = Biome.BIOME_INFO_NOISE
               .getValue(arg0_mc180e001ea47407f.getX() * 0.2, arg0_mc180e001ea47407f.getZ() * 0.2, false);
            double local7_3_mc180e001ea47407f = local3_1_mc180e001ea47407f + local5_2_mc180e001ea47407f;
            if (local7_3_mc180e001ea47407f < 0.3) {
               double local9_4_mc180e001ea47407f = Biome.BIOME_INFO_NOISE
                  .getValue(arg0_mc180e001ea47407f.getX() * 0.09, arg0_mc180e001ea47407f.getZ() * 0.09, false);
               if (local9_4_mc180e001ea47407f < 0.8) {
                  return 0.2F;
               }
            }

            return arg1_mc180e001ea47407f;
         }
      };

      private final String name;
      public static final Codec<Biome.TemperatureModifier> CODEC = StringRepresentable.fromEnum(Biome.TemperatureModifier::values);

      public abstract float modifyTemperature(BlockPos var1, float var2);

      TemperatureModifier(String var3) {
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
