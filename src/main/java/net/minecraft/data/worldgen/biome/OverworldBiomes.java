package net.minecraft.data.worldgen.biome;

import javax.annotation.Nullable;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class OverworldBiomes {
   protected static final int NORMAL_WATER_COLOR = 4159204;
   protected static final int NORMAL_WATER_FOG_COLOR = 329011;
   private static final int OVERWORLD_FOG_COLOR = 12638463;
   @Nullable
   private static final Music NORMAL_MUSIC = null;
   public static final int SWAMP_SKELETON_WEIGHT = 70;

   public static Biome dripstoneCaves(HolderGetter<PlacedFeature> arg0_mebee2a28653bc904, HolderGetter<ConfiguredWorldCarver<?>> arg1_mebee2a28653bc904) {
      MobSpawnSettings.Builder local2_1_mebee2a28653bc904 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.dripstoneCavesSpawns(local2_1_mebee2a28653bc904);
      BiomeGenerationSettings.Builder local3_2_mebee2a28653bc904 = new BiomeGenerationSettings.Builder(arg0_mebee2a28653bc904, arg1_mebee2a28653bc904);
      globalOverworldGeneration(local3_2_mebee2a28653bc904);
      BiomeDefaultFeatures.addPlainGrass(local3_2_mebee2a28653bc904);
      BiomeDefaultFeatures.addDefaultOres(local3_2_mebee2a28653bc904, true);
      BiomeDefaultFeatures.addDefaultSoftDisks(local3_2_mebee2a28653bc904);
      BiomeDefaultFeatures.addPlainVegetation(local3_2_mebee2a28653bc904);
      BiomeDefaultFeatures.addDefaultMushrooms(local3_2_mebee2a28653bc904);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local3_2_mebee2a28653bc904);
      BiomeDefaultFeatures.addDripstone(local3_2_mebee2a28653bc904);
      Music local4_3_mebee2a28653bc904 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES);
      return biome(true, 0.8F, 0.4F, local2_1_mebee2a28653bc904, local3_2_mebee2a28653bc904, local4_3_mebee2a28653bc904);
   }

   private static BiomeGenerationSettings.Builder baseOceanGeneration(
      HolderGetter<PlacedFeature> arg0_m3fd44268a459936b, HolderGetter<ConfiguredWorldCarver<?>> arg1_m3fd44268a459936b
   ) {
      BiomeGenerationSettings.Builder local2_1_m3fd44268a459936b = new BiomeGenerationSettings.Builder(arg0_m3fd44268a459936b, arg1_m3fd44268a459936b);
      globalOverworldGeneration(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addDefaultOres(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addDefaultSoftDisks(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addWaterTrees(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addDefaultFlowers(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addDefaultGrass(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addDefaultMushrooms(local2_1_m3fd44268a459936b);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local2_1_m3fd44268a459936b);
      return local2_1_m3fd44268a459936b;
   }

   public static Biome theVoid(HolderGetter<PlacedFeature> arg0_m3943baf306fed2a7, HolderGetter<ConfiguredWorldCarver<?>> arg1_m3943baf306fed2a7) {
      BiomeGenerationSettings.Builder local2_1_m3943baf306fed2a7 = new BiomeGenerationSettings.Builder(arg0_m3943baf306fed2a7, arg1_m3943baf306fed2a7);
      local2_1_m3943baf306fed2a7.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, MiscOverworldPlacements.VOID_START_PLATFORM);
      return biome(false, 0.5F, 0.5F, new MobSpawnSettings.Builder(), local2_1_m3943baf306fed2a7, NORMAL_MUSIC);
   }

   public static Biome windsweptHills(
      HolderGetter<PlacedFeature> arg0_mb2dded5d7a9f8570, HolderGetter<ConfiguredWorldCarver<?>> arg1_mb2dded5d7a9f8570, boolean arg2_mb2dded5d7a9f8570
   ) {
      MobSpawnSettings.Builder local3_1_mb2dded5d7a9f8570 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(local3_1_mb2dded5d7a9f8570);
      local3_1_mb2dded5d7a9f8570.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.LLAMA, 5, 4, 6));
      BiomeDefaultFeatures.commonSpawns(local3_1_mb2dded5d7a9f8570);
      BiomeGenerationSettings.Builder local4_2_mb2dded5d7a9f8570 = new BiomeGenerationSettings.Builder(arg0_mb2dded5d7a9f8570, arg1_mb2dded5d7a9f8570);
      globalOverworldGeneration(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addDefaultOres(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addDefaultSoftDisks(local4_2_mb2dded5d7a9f8570);
      if (arg2_mb2dded5d7a9f8570) {
         BiomeDefaultFeatures.addMountainForestTrees(local4_2_mb2dded5d7a9f8570);
      } else {
         BiomeDefaultFeatures.addMountainTrees(local4_2_mb2dded5d7a9f8570);
      }

      BiomeDefaultFeatures.addDefaultFlowers(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addDefaultGrass(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addDefaultMushrooms(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addExtraEmeralds(local4_2_mb2dded5d7a9f8570);
      BiomeDefaultFeatures.addInfestedStone(local4_2_mb2dded5d7a9f8570);
      return biome(true, 0.2F, 0.3F, local3_1_mb2dded5d7a9f8570, local4_2_mb2dded5d7a9f8570, NORMAL_MUSIC);
   }

   public static Biome lushCaves(HolderGetter<PlacedFeature> arg0_m1b4a90f1cc672e24, HolderGetter<ConfiguredWorldCarver<?>> arg1_m1b4a90f1cc672e24) {
      MobSpawnSettings.Builder local2_1_m1b4a90f1cc672e24 = new MobSpawnSettings.Builder();
      local2_1_m1b4a90f1cc672e24.addSpawn(MobCategory.AXOLOTLS, new MobSpawnSettings.SpawnerData(EntityType.AXOLOTL, 10, 4, 6));
      local2_1_m1b4a90f1cc672e24.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 25, 8, 8));
      BiomeDefaultFeatures.commonSpawns(local2_1_m1b4a90f1cc672e24);
      BiomeGenerationSettings.Builder local3_2_m1b4a90f1cc672e24 = new BiomeGenerationSettings.Builder(arg0_m1b4a90f1cc672e24, arg1_m1b4a90f1cc672e24);
      globalOverworldGeneration(local3_2_m1b4a90f1cc672e24);
      BiomeDefaultFeatures.addPlainGrass(local3_2_m1b4a90f1cc672e24);
      BiomeDefaultFeatures.addDefaultOres(local3_2_m1b4a90f1cc672e24);
      BiomeDefaultFeatures.addLushCavesSpecialOres(local3_2_m1b4a90f1cc672e24);
      BiomeDefaultFeatures.addDefaultSoftDisks(local3_2_m1b4a90f1cc672e24);
      BiomeDefaultFeatures.addLushCavesVegetationFeatures(local3_2_m1b4a90f1cc672e24);
      Music local4_3_m1b4a90f1cc672e24 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_LUSH_CAVES);
      return biome(true, 0.5F, 0.5F, local2_1_m1b4a90f1cc672e24, local3_2_m1b4a90f1cc672e24, local4_3_m1b4a90f1cc672e24);
   }

   public static Biome river(
      HolderGetter<PlacedFeature> arg0_m753edb7edbbb2a22, HolderGetter<ConfiguredWorldCarver<?>> arg1_m753edb7edbbb2a22, boolean arg2_m753edb7edbbb2a22
   ) {
      MobSpawnSettings.Builder local3_1_m753edb7edbbb2a22 = new MobSpawnSettings.Builder()
         .addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 2, 1, 4))
         .addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 5, 1, 5));
      BiomeDefaultFeatures.commonSpawns(local3_1_m753edb7edbbb2a22);
      local3_1_m753edb7edbbb2a22.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, arg2_m753edb7edbbb2a22 ? 1 : 100, 1, 1));
      BiomeGenerationSettings.Builder local4_5_m753edb7edbbb2a22 = new BiomeGenerationSettings.Builder(arg0_m753edb7edbbb2a22, arg1_m753edb7edbbb2a22);
      globalOverworldGeneration(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addDefaultOres(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addDefaultSoftDisks(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addWaterTrees(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addDefaultFlowers(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addDefaultGrass(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addDefaultMushrooms(local4_5_m753edb7edbbb2a22);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local4_5_m753edb7edbbb2a22);
      if (!arg2_m753edb7edbbb2a22) {
         local4_5_m753edb7edbbb2a22.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_RIVER);
      }

      float local5_9_m753edb7edbbb2a22 = arg2_m753edb7edbbb2a22 ? 0.0F : 0.5F;
      return biome(
         true,
         local5_9_m753edb7edbbb2a22,
         0.5F,
         arg2_m753edb7edbbb2a22 ? 3750089 : 4159204,
         329011,
         null,
         null,
         local3_1_m753edb7edbbb2a22,
         local4_5_m753edb7edbbb2a22,
         NORMAL_MUSIC
      );
   }

   public static Biome plains(
      HolderGetter<PlacedFeature> arg0_mb18806832a19b465,
      HolderGetter<ConfiguredWorldCarver<?>> arg1_mb18806832a19b465,
      boolean arg2_mb18806832a19b465,
      boolean arg3_mb18806832a19b465,
      boolean arg4_mb18806832a19b465
   ) {
      MobSpawnSettings.Builder local5_1_mb18806832a19b465 = new MobSpawnSettings.Builder();
      BiomeGenerationSettings.Builder local6_2_mb18806832a19b465 = new BiomeGenerationSettings.Builder(arg0_mb18806832a19b465, arg1_mb18806832a19b465);
      globalOverworldGeneration(local6_2_mb18806832a19b465);
      if (arg3_mb18806832a19b465) {
         local5_1_mb18806832a19b465.creatureGenerationProbability(0.07F);
         BiomeDefaultFeatures.snowySpawns(local5_1_mb18806832a19b465);
         if (arg4_mb18806832a19b465) {
            local6_2_mb18806832a19b465.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, MiscOverworldPlacements.ICE_SPIKE);
            local6_2_mb18806832a19b465.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, MiscOverworldPlacements.ICE_PATCH);
         }
      } else {
         BiomeDefaultFeatures.plainsSpawns(local5_1_mb18806832a19b465);
         BiomeDefaultFeatures.addPlainGrass(local6_2_mb18806832a19b465);
         if (arg2_mb18806832a19b465) {
            local6_2_mb18806832a19b465.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUNFLOWER);
         }
      }

      BiomeDefaultFeatures.addDefaultOres(local6_2_mb18806832a19b465);
      BiomeDefaultFeatures.addDefaultSoftDisks(local6_2_mb18806832a19b465);
      if (arg3_mb18806832a19b465) {
         BiomeDefaultFeatures.addSnowyTrees(local6_2_mb18806832a19b465);
         BiomeDefaultFeatures.addDefaultFlowers(local6_2_mb18806832a19b465);
         BiomeDefaultFeatures.addDefaultGrass(local6_2_mb18806832a19b465);
      } else {
         BiomeDefaultFeatures.addPlainVegetation(local6_2_mb18806832a19b465);
      }

      BiomeDefaultFeatures.addDefaultMushrooms(local6_2_mb18806832a19b465);
      if (arg2_mb18806832a19b465) {
         local6_2_mb18806832a19b465.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
         local6_2_mb18806832a19b465.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      } else {
         BiomeDefaultFeatures.addDefaultExtraVegetation(local6_2_mb18806832a19b465);
      }

      float local7_11_mb18806832a19b465 = arg3_mb18806832a19b465 ? 0.0F : 0.8F;
      return biome(
         true, local7_11_mb18806832a19b465, arg3_mb18806832a19b465 ? 0.5F : 0.4F, local5_1_mb18806832a19b465, local6_2_mb18806832a19b465, NORMAL_MUSIC
      );
   }

   private static Biome biome(
      boolean arg0_mc76ef68eab85c3f1,
      float arg1_mc76ef68eab85c3f1,
      float arg2_mc76ef68eab85c3f1,
      MobSpawnSettings.Builder arg3_mc76ef68eab85c3f1,
      BiomeGenerationSettings.Builder arg4_mc76ef68eab85c3f1,
      @Nullable Music arg5_mc76ef68eab85c3f1
   ) {
      return biome(
         arg0_mc76ef68eab85c3f1,
         arg1_mc76ef68eab85c3f1,
         arg2_mc76ef68eab85c3f1,
         4159204,
         329011,
         null,
         null,
         arg3_mc76ef68eab85c3f1,
         arg4_mc76ef68eab85c3f1,
         arg5_mc76ef68eab85c3f1
      );
   }

   public static Biome badlands(
      HolderGetter<PlacedFeature> arg0_m4487f4433a776a9e, HolderGetter<ConfiguredWorldCarver<?>> arg1_m4487f4433a776a9e, boolean arg2_m4487f4433a776a9e
   ) {
      MobSpawnSettings.Builder local3_1_m4487f4433a776a9e = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(local3_1_m4487f4433a776a9e);
      local3_1_m4487f4433a776a9e.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.ARMADILLO, 6, 1, 2));
      local3_1_m4487f4433a776a9e.creatureGenerationProbability(0.03F);
      if (arg2_m4487f4433a776a9e) {
         local3_1_m4487f4433a776a9e.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 2, 4, 8));
         local3_1_m4487f4433a776a9e.creatureGenerationProbability(0.04F);
      }

      BiomeGenerationSettings.Builder local4_3_m4487f4433a776a9e = new BiomeGenerationSettings.Builder(arg0_m4487f4433a776a9e, arg1_m4487f4433a776a9e);
      globalOverworldGeneration(local4_3_m4487f4433a776a9e);
      BiomeDefaultFeatures.addDefaultOres(local4_3_m4487f4433a776a9e);
      BiomeDefaultFeatures.addExtraGold(local4_3_m4487f4433a776a9e);
      BiomeDefaultFeatures.addDefaultSoftDisks(local4_3_m4487f4433a776a9e);
      if (arg2_m4487f4433a776a9e) {
         BiomeDefaultFeatures.addBadlandsTrees(local4_3_m4487f4433a776a9e);
      }

      BiomeDefaultFeatures.addBadlandGrass(local4_3_m4487f4433a776a9e);
      BiomeDefaultFeatures.addDefaultMushrooms(local4_3_m4487f4433a776a9e);
      BiomeDefaultFeatures.addBadlandExtraVegetation(local4_3_m4487f4433a776a9e);
      return new Biome.BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(
            new BiomeSpecialEffects.Builder()
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(12638463)
               .skyColor(calculateSkyColor(2.0F))
               .foliageColorOverride(10387789)
               .grassColorOverride(9470285)
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_BADLANDS))
               .build()
         )
         .mobSpawnSettings(local3_1_m4487f4433a776a9e.build())
         .generationSettings(local4_3_m4487f4433a776a9e.build())
         .build();
   }

   public static Biome coldOcean(
      HolderGetter<PlacedFeature> arg0_mf747cf74f5200236, HolderGetter<ConfiguredWorldCarver<?>> arg1_mf747cf74f5200236, boolean arg2_mf747cf74f5200236
   ) {
      MobSpawnSettings.Builder local3_1_mf747cf74f5200236 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.oceanSpawns(local3_1_mf747cf74f5200236, 3, 4, 15);
      local3_1_mf747cf74f5200236.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 15, 1, 5));
      BiomeGenerationSettings.Builder local4_2_mf747cf74f5200236 = baseOceanGeneration(arg0_mf747cf74f5200236, arg1_mf747cf74f5200236);
      local4_2_mf747cf74f5200236.addFeature(
         GenerationStep.Decoration.VEGETAL_DECORATION, arg2_mf747cf74f5200236 ? AquaticPlacements.SEAGRASS_DEEP_COLD : AquaticPlacements.SEAGRASS_COLD
      );
      BiomeDefaultFeatures.addColdOceanExtraVegetation(local4_2_mf747cf74f5200236);
      return baseOcean(local3_1_mf747cf74f5200236, 4020182, 329011, local4_2_mf747cf74f5200236);
   }

   public static Biome frozenPeaks(HolderGetter<PlacedFeature> arg0_m337f4a22b56a4242, HolderGetter<ConfiguredWorldCarver<?>> arg1_m337f4a22b56a4242) {
      BiomeGenerationSettings.Builder local2_1_m337f4a22b56a4242 = new BiomeGenerationSettings.Builder(arg0_m337f4a22b56a4242, arg1_m337f4a22b56a4242);
      MobSpawnSettings.Builder local3_2_m337f4a22b56a4242 = new MobSpawnSettings.Builder();
      local3_2_m337f4a22b56a4242.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 5, 1, 3));
      BiomeDefaultFeatures.commonSpawns(local3_2_m337f4a22b56a4242);
      globalOverworldGeneration(local2_1_m337f4a22b56a4242);
      BiomeDefaultFeatures.addFrozenSprings(local2_1_m337f4a22b56a4242);
      BiomeDefaultFeatures.addDefaultOres(local2_1_m337f4a22b56a4242);
      BiomeDefaultFeatures.addDefaultSoftDisks(local2_1_m337f4a22b56a4242);
      BiomeDefaultFeatures.addExtraEmeralds(local2_1_m337f4a22b56a4242);
      BiomeDefaultFeatures.addInfestedStone(local2_1_m337f4a22b56a4242);
      Music local4_3_m337f4a22b56a4242 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FROZEN_PEAKS);
      return biome(true, -0.7F, 0.9F, local3_2_m337f4a22b56a4242, local2_1_m337f4a22b56a4242, local4_3_m337f4a22b56a4242);
   }

   public static Biome lukeWarmOcean(
      HolderGetter<PlacedFeature> arg0_m63294d64df3494ea, HolderGetter<ConfiguredWorldCarver<?>> arg1_m63294d64df3494ea, boolean arg2_m63294d64df3494ea
   ) {
      MobSpawnSettings.Builder local3_1_m63294d64df3494ea = new MobSpawnSettings.Builder();
      if (arg2_m63294d64df3494ea) {
         BiomeDefaultFeatures.oceanSpawns(local3_1_m63294d64df3494ea, 8, 4, 8);
      } else {
         BiomeDefaultFeatures.oceanSpawns(local3_1_m63294d64df3494ea, 10, 2, 15);
      }

      local3_1_m63294d64df3494ea.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.PUFFERFISH, 5, 1, 3))
         .addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 25, 8, 8))
         .addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.DOLPHIN, 2, 1, 2));
      BiomeGenerationSettings.Builder local4_4_m63294d64df3494ea = baseOceanGeneration(arg0_m63294d64df3494ea, arg1_m63294d64df3494ea);
      local4_4_m63294d64df3494ea.addFeature(
         GenerationStep.Decoration.VEGETAL_DECORATION, arg2_m63294d64df3494ea ? AquaticPlacements.SEAGRASS_DEEP_WARM : AquaticPlacements.SEAGRASS_WARM
      );
      BiomeDefaultFeatures.addLukeWarmKelp(local4_4_m63294d64df3494ea);
      return baseOcean(local3_1_m63294d64df3494ea, 4566514, 267827, local4_4_m63294d64df3494ea);
   }

   public static Biome jungle(HolderGetter<PlacedFeature> arg0_m6f74dd5935d4dae3, HolderGetter<ConfiguredWorldCarver<?>> arg1_m6f74dd5935d4dae3) {
      MobSpawnSettings.Builder local2_1_m6f74dd5935d4dae3 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.baseJungleSpawns(local2_1_m6f74dd5935d4dae3);
      local2_1_m6f74dd5935d4dae3.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.PARROT, 40, 1, 2))
         .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.OCELOT, 2, 1, 3))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.PANDA, 1, 1, 2));
      return baseJungle(
         arg0_m6f74dd5935d4dae3,
         arg1_m6f74dd5935d4dae3,
         0.9F,
         false,
         false,
         true,
         local2_1_m6f74dd5935d4dae3,
         Musics.createGameMusic(SoundEvents.MUSIC_BIOME_JUNGLE)
      );
   }

   public static Biome swamp(HolderGetter<PlacedFeature> arg0_m5bd7ba4ec5a091ba, HolderGetter<ConfiguredWorldCarver<?>> arg1_m5bd7ba4ec5a091ba) {
      MobSpawnSettings.Builder local2_1_m5bd7ba4ec5a091ba = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(local2_1_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.commonSpawns(local2_1_m5bd7ba4ec5a091ba, 70);
      local2_1_m5bd7ba4ec5a091ba.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SLIME, 1, 1, 1));
      local2_1_m5bd7ba4ec5a091ba.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.BOGGED, 30, 4, 4));
      local2_1_m5bd7ba4ec5a091ba.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FROG, 10, 2, 5));
      BiomeGenerationSettings.Builder local3_2_m5bd7ba4ec5a091ba = new BiomeGenerationSettings.Builder(arg0_m5bd7ba4ec5a091ba, arg1_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.addFossilDecoration(local3_2_m5bd7ba4ec5a091ba);
      globalOverworldGeneration(local3_2_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.addDefaultOres(local3_2_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.addSwampClayDisk(local3_2_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.addSwampVegetation(local3_2_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.addDefaultMushrooms(local3_2_m5bd7ba4ec5a091ba);
      BiomeDefaultFeatures.addSwampExtraVegetation(local3_2_m5bd7ba4ec5a091ba);
      local3_2_m5bd7ba4ec5a091ba.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      Music local4_3_m5bd7ba4ec5a091ba = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SWAMP);
      return new Biome.BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.8F)
         .downfall(0.9F)
         .specialEffects(
            new BiomeSpecialEffects.Builder()
               .waterColor(6388580)
               .waterFogColor(2302743)
               .fogColor(12638463)
               .skyColor(calculateSkyColor(0.8F))
               .foliageColorOverride(6975545)
               .grassColorModifier(BiomeSpecialEffects.GrassColorModifier.SWAMP)
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(local4_3_m5bd7ba4ec5a091ba)
               .build()
         )
         .mobSpawnSettings(local2_1_m5bd7ba4ec5a091ba.build())
         .generationSettings(local3_2_m5bd7ba4ec5a091ba.build())
         .build();
   }

   public static Biome forest(
      HolderGetter<PlacedFeature> arg0_m858e48b1de932d02,
      HolderGetter<ConfiguredWorldCarver<?>> arg1_m858e48b1de932d02,
      boolean arg2_m858e48b1de932d02,
      boolean arg3_m858e48b1de932d02,
      boolean arg4_m858e48b1de932d02
   ) {
      BiomeGenerationSettings.Builder local5_1_m858e48b1de932d02 = new BiomeGenerationSettings.Builder(arg0_m858e48b1de932d02, arg1_m858e48b1de932d02);
      globalOverworldGeneration(local5_1_m858e48b1de932d02);
      Music local6_2_m858e48b1de932d02;
      if (arg4_m858e48b1de932d02) {
         local6_2_m858e48b1de932d02 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FLOWER_FOREST);
         local5_1_m858e48b1de932d02.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_FOREST_FLOWERS);
      } else {
         local6_2_m858e48b1de932d02 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST);
         BiomeDefaultFeatures.addForestFlowers(local5_1_m858e48b1de932d02);
      }

      BiomeDefaultFeatures.addDefaultOres(local5_1_m858e48b1de932d02);
      BiomeDefaultFeatures.addDefaultSoftDisks(local5_1_m858e48b1de932d02);
      if (arg4_m858e48b1de932d02) {
         local5_1_m858e48b1de932d02.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_FLOWER_FOREST);
         local5_1_m858e48b1de932d02.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_FLOWER_FOREST);
         BiomeDefaultFeatures.addDefaultGrass(local5_1_m858e48b1de932d02);
      } else {
         if (arg2_m858e48b1de932d02) {
            if (arg3_m858e48b1de932d02) {
               BiomeDefaultFeatures.addTallBirchTrees(local5_1_m858e48b1de932d02);
            } else {
               BiomeDefaultFeatures.addBirchTrees(local5_1_m858e48b1de932d02);
            }
         } else {
            BiomeDefaultFeatures.addOtherBirchTrees(local5_1_m858e48b1de932d02);
         }

         BiomeDefaultFeatures.addDefaultFlowers(local5_1_m858e48b1de932d02);
         BiomeDefaultFeatures.addForestGrass(local5_1_m858e48b1de932d02);
      }

      BiomeDefaultFeatures.addDefaultMushrooms(local5_1_m858e48b1de932d02);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local5_1_m858e48b1de932d02);
      MobSpawnSettings.Builder local7_11_m858e48b1de932d02 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(local7_11_m858e48b1de932d02);
      BiomeDefaultFeatures.commonSpawns(local7_11_m858e48b1de932d02);
      if (arg4_m858e48b1de932d02) {
         local7_11_m858e48b1de932d02.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 4, 2, 3));
      } else if (!arg2_m858e48b1de932d02) {
         local7_11_m858e48b1de932d02.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 5, 4, 4));
      }

      float local8_16_m858e48b1de932d02 = arg2_m858e48b1de932d02 ? 0.6F : 0.7F;
      return biome(
         true,
         local8_16_m858e48b1de932d02,
         arg2_m858e48b1de932d02 ? 0.6F : 0.8F,
         local7_11_m858e48b1de932d02,
         local5_1_m858e48b1de932d02,
         local6_2_m858e48b1de932d02
      );
   }

   public static Biome desert(HolderGetter<PlacedFeature> arg0_m92fc757280d8e9f0, HolderGetter<ConfiguredWorldCarver<?>> arg1_m92fc757280d8e9f0) {
      MobSpawnSettings.Builder local2_1_m92fc757280d8e9f0 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.desertSpawns(local2_1_m92fc757280d8e9f0);
      BiomeGenerationSettings.Builder local3_2_m92fc757280d8e9f0 = new BiomeGenerationSettings.Builder(arg0_m92fc757280d8e9f0, arg1_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addFossilDecoration(local3_2_m92fc757280d8e9f0);
      globalOverworldGeneration(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDefaultOres(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDefaultSoftDisks(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDefaultFlowers(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDefaultGrass(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDesertVegetation(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDefaultMushrooms(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDesertExtraVegetation(local3_2_m92fc757280d8e9f0);
      BiomeDefaultFeatures.addDesertExtraDecoration(local3_2_m92fc757280d8e9f0);
      return biome(false, 2.0F, 0.0F, local2_1_m92fc757280d8e9f0, local3_2_m92fc757280d8e9f0, Musics.createGameMusic(SoundEvents.MUSIC_BIOME_DESERT));
   }

   public static Biome taiga(
      HolderGetter<PlacedFeature> arg0_me7f916272a00ff63, HolderGetter<ConfiguredWorldCarver<?>> arg1_me7f916272a00ff63, boolean arg2_me7f916272a00ff63
   ) {
      MobSpawnSettings.Builder local3_1_me7f916272a00ff63 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(local3_1_me7f916272a00ff63);
      local3_1_me7f916272a00ff63.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 8, 4, 4))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 4, 2, 3))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FOX, 8, 2, 4));
      BiomeDefaultFeatures.commonSpawns(local3_1_me7f916272a00ff63);
      float local4_4_me7f916272a00ff63 = arg2_me7f916272a00ff63 ? -0.5F : 0.25F;
      BiomeGenerationSettings.Builder local5_5_me7f916272a00ff63 = new BiomeGenerationSettings.Builder(arg0_me7f916272a00ff63, arg1_me7f916272a00ff63);
      globalOverworldGeneration(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addFerns(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addDefaultOres(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addDefaultSoftDisks(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addTaigaTrees(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addDefaultFlowers(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addTaigaGrass(local5_5_me7f916272a00ff63);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local5_5_me7f916272a00ff63);
      if (arg2_me7f916272a00ff63) {
         BiomeDefaultFeatures.addRareBerryBushes(local5_5_me7f916272a00ff63);
      } else {
         BiomeDefaultFeatures.addCommonBerryBushes(local5_5_me7f916272a00ff63);
      }

      return biome(
         true,
         local4_4_me7f916272a00ff63,
         arg2_me7f916272a00ff63 ? 0.4F : 0.8F,
         arg2_me7f916272a00ff63 ? 4020182 : 4159204,
         329011,
         null,
         null,
         local3_1_me7f916272a00ff63,
         local5_5_me7f916272a00ff63,
         NORMAL_MUSIC
      );
   }

   public static Biome frozenOcean(
      HolderGetter<PlacedFeature> arg0_m15eb909dd3d47b0e, HolderGetter<ConfiguredWorldCarver<?>> arg1_m15eb909dd3d47b0e, boolean arg2_m15eb909dd3d47b0e
   ) {
      MobSpawnSettings.Builder local3_1_m15eb909dd3d47b0e = new MobSpawnSettings.Builder()
         .addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 1, 1, 4))
         .addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 15, 1, 5))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.POLAR_BEAR, 1, 1, 2));
      BiomeDefaultFeatures.commonSpawns(local3_1_m15eb909dd3d47b0e);
      local3_1_m15eb909dd3d47b0e.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 5, 1, 1));
      float local4_4_m15eb909dd3d47b0e = arg2_m15eb909dd3d47b0e ? 0.5F : 0.0F;
      BiomeGenerationSettings.Builder local5_5_m15eb909dd3d47b0e = new BiomeGenerationSettings.Builder(arg0_m15eb909dd3d47b0e, arg1_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addIcebergs(local5_5_m15eb909dd3d47b0e);
      globalOverworldGeneration(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addBlueIce(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addDefaultOres(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addDefaultSoftDisks(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addWaterTrees(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addDefaultFlowers(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addDefaultGrass(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addDefaultMushrooms(local5_5_m15eb909dd3d47b0e);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local5_5_m15eb909dd3d47b0e);
      return new Biome.BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(local4_4_m15eb909dd3d47b0e)
         .temperatureAdjustment(Biome.TemperatureModifier.FROZEN)
         .downfall(0.5F)
         .specialEffects(
            new BiomeSpecialEffects.Builder()
               .waterColor(3750089)
               .waterFogColor(329011)
               .fogColor(12638463)
               .skyColor(calculateSkyColor(local4_4_m15eb909dd3d47b0e))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .build()
         )
         .mobSpawnSettings(local3_1_m15eb909dd3d47b0e.build())
         .generationSettings(local5_5_m15eb909dd3d47b0e.build())
         .build();
   }

   public static Biome mangroveSwamp(HolderGetter<PlacedFeature> arg0_m6fffee02bb21b44d, HolderGetter<ConfiguredWorldCarver<?>> arg1_m6fffee02bb21b44d) {
      MobSpawnSettings.Builder local2_1_m6fffee02bb21b44d = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(local2_1_m6fffee02bb21b44d, 70);
      local2_1_m6fffee02bb21b44d.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SLIME, 1, 1, 1));
      local2_1_m6fffee02bb21b44d.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.BOGGED, 30, 4, 4));
      local2_1_m6fffee02bb21b44d.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FROG, 10, 2, 5));
      local2_1_m6fffee02bb21b44d.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 25, 8, 8));
      BiomeGenerationSettings.Builder local3_2_m6fffee02bb21b44d = new BiomeGenerationSettings.Builder(arg0_m6fffee02bb21b44d, arg1_m6fffee02bb21b44d);
      BiomeDefaultFeatures.addFossilDecoration(local3_2_m6fffee02bb21b44d);
      globalOverworldGeneration(local3_2_m6fffee02bb21b44d);
      BiomeDefaultFeatures.addDefaultOres(local3_2_m6fffee02bb21b44d);
      BiomeDefaultFeatures.addMangroveSwampDisks(local3_2_m6fffee02bb21b44d);
      BiomeDefaultFeatures.addMangroveSwampVegetation(local3_2_m6fffee02bb21b44d);
      local3_2_m6fffee02bb21b44d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      Music local4_3_m6fffee02bb21b44d = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SWAMP);
      return new Biome.BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.8F)
         .downfall(0.9F)
         .specialEffects(
            new BiomeSpecialEffects.Builder()
               .waterColor(3832426)
               .waterFogColor(5077600)
               .fogColor(12638463)
               .skyColor(calculateSkyColor(0.8F))
               .foliageColorOverride(9285927)
               .grassColorModifier(BiomeSpecialEffects.GrassColorModifier.SWAMP)
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(local4_3_m6fffee02bb21b44d)
               .build()
         )
         .mobSpawnSettings(local2_1_m6fffee02bb21b44d.build())
         .generationSettings(local3_2_m6fffee02bb21b44d.build())
         .build();
   }

   public static Biome warmOcean(HolderGetter<PlacedFeature> arg0_m5d7e4e544ce87909, HolderGetter<ConfiguredWorldCarver<?>> arg1_m5d7e4e544ce87909) {
      MobSpawnSettings.Builder local2_1_m5d7e4e544ce87909 = new MobSpawnSettings.Builder()
         .addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.PUFFERFISH, 15, 1, 3));
      BiomeDefaultFeatures.warmOceanSpawns(local2_1_m5d7e4e544ce87909, 10, 4);
      BiomeGenerationSettings.Builder local3_2_m5d7e4e544ce87909 = baseOceanGeneration(arg0_m5d7e4e544ce87909, arg1_m5d7e4e544ce87909)
         .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.WARM_OCEAN_VEGETATION)
         .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_WARM)
         .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEA_PICKLE);
      return baseOcean(local2_1_m5d7e4e544ce87909, 4445678, 270131, local3_2_m5d7e4e544ce87909);
   }

   public static Biome stonyPeaks(HolderGetter<PlacedFeature> arg0_m8a80ece3737eee19, HolderGetter<ConfiguredWorldCarver<?>> arg1_m8a80ece3737eee19) {
      BiomeGenerationSettings.Builder local2_1_m8a80ece3737eee19 = new BiomeGenerationSettings.Builder(arg0_m8a80ece3737eee19, arg1_m8a80ece3737eee19);
      MobSpawnSettings.Builder local3_2_m8a80ece3737eee19 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(local3_2_m8a80ece3737eee19);
      globalOverworldGeneration(local2_1_m8a80ece3737eee19);
      BiomeDefaultFeatures.addDefaultOres(local2_1_m8a80ece3737eee19);
      BiomeDefaultFeatures.addDefaultSoftDisks(local2_1_m8a80ece3737eee19);
      BiomeDefaultFeatures.addExtraEmeralds(local2_1_m8a80ece3737eee19);
      BiomeDefaultFeatures.addInfestedStone(local2_1_m8a80ece3737eee19);
      Music local4_3_m8a80ece3737eee19 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_STONY_PEAKS);
      return biome(true, 1.0F, 0.3F, local3_2_m8a80ece3737eee19, local2_1_m8a80ece3737eee19, local4_3_m8a80ece3737eee19);
   }

   public static Biome beach(
      HolderGetter<PlacedFeature> arg0_mfb9edfb47ef52f00,
      HolderGetter<ConfiguredWorldCarver<?>> arg1_mfb9edfb47ef52f00,
      boolean arg2_mfb9edfb47ef52f00,
      boolean arg3_mfb9edfb47ef52f00
   ) {
      MobSpawnSettings.Builder local4_1_mfb9edfb47ef52f00 = new MobSpawnSettings.Builder();
      boolean local5_4_mfb9edfb47ef52f00 = !arg3_mfb9edfb47ef52f00 && !arg2_mfb9edfb47ef52f00;
      if (local5_4_mfb9edfb47ef52f00) {
         local4_1_mfb9edfb47ef52f00.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.TURTLE, 5, 2, 5));
      }

      BiomeDefaultFeatures.commonSpawns(local4_1_mfb9edfb47ef52f00);
      BiomeGenerationSettings.Builder local6_6_mfb9edfb47ef52f00 = new BiomeGenerationSettings.Builder(arg0_mfb9edfb47ef52f00, arg1_mfb9edfb47ef52f00);
      globalOverworldGeneration(local6_6_mfb9edfb47ef52f00);
      BiomeDefaultFeatures.addDefaultOres(local6_6_mfb9edfb47ef52f00);
      BiomeDefaultFeatures.addDefaultSoftDisks(local6_6_mfb9edfb47ef52f00);
      BiomeDefaultFeatures.addDefaultFlowers(local6_6_mfb9edfb47ef52f00);
      BiomeDefaultFeatures.addDefaultGrass(local6_6_mfb9edfb47ef52f00);
      BiomeDefaultFeatures.addDefaultMushrooms(local6_6_mfb9edfb47ef52f00);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local6_6_mfb9edfb47ef52f00);
      float local7_7_mfb9edfb47ef52f00;
      if (arg2_mfb9edfb47ef52f00) {
         local7_7_mfb9edfb47ef52f00 = 0.05F;
      } else if (arg3_mfb9edfb47ef52f00) {
         local7_7_mfb9edfb47ef52f00 = 0.2F;
      } else {
         local7_7_mfb9edfb47ef52f00 = 0.8F;
      }

      return biome(
         true,
         local7_7_mfb9edfb47ef52f00,
         local5_4_mfb9edfb47ef52f00 ? 0.4F : 0.3F,
         arg2_mfb9edfb47ef52f00 ? 4020182 : 4159204,
         329011,
         null,
         null,
         local4_1_mfb9edfb47ef52f00,
         local6_6_mfb9edfb47ef52f00,
         NORMAL_MUSIC
      );
   }

   public static Biome bambooJungle(HolderGetter<PlacedFeature> arg0_mdee04bb2a56b1055, HolderGetter<ConfiguredWorldCarver<?>> arg1_mdee04bb2a56b1055) {
      MobSpawnSettings.Builder local2_1_mdee04bb2a56b1055 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.baseJungleSpawns(local2_1_mdee04bb2a56b1055);
      local2_1_mdee04bb2a56b1055.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.PARROT, 40, 1, 2))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.PANDA, 80, 1, 2))
         .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.OCELOT, 2, 1, 1));
      return baseJungle(
         arg0_mdee04bb2a56b1055,
         arg1_mdee04bb2a56b1055,
         0.9F,
         true,
         false,
         true,
         local2_1_mdee04bb2a56b1055,
         Musics.createGameMusic(SoundEvents.MUSIC_BIOME_BAMBOO_JUNGLE)
      );
   }

   private static void globalOverworldGeneration(BiomeGenerationSettings.Builder arg0_m61c5195d3c7d67f7) {
      BiomeDefaultFeatures.addDefaultCarversAndLakes(arg0_m61c5195d3c7d67f7);
      BiomeDefaultFeatures.addDefaultCrystalFormations(arg0_m61c5195d3c7d67f7);
      BiomeDefaultFeatures.addDefaultMonsterRoom(arg0_m61c5195d3c7d67f7);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(arg0_m61c5195d3c7d67f7);
      BiomeDefaultFeatures.addDefaultSprings(arg0_m61c5195d3c7d67f7);
      BiomeDefaultFeatures.addSurfaceFreezing(arg0_m61c5195d3c7d67f7);
   }

   public static Biome ocean(
      HolderGetter<PlacedFeature> arg0_mfff2b06452ba05d4, HolderGetter<ConfiguredWorldCarver<?>> arg1_mfff2b06452ba05d4, boolean arg2_mfff2b06452ba05d4
   ) {
      MobSpawnSettings.Builder local3_1_mfff2b06452ba05d4 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.oceanSpawns(local3_1_mfff2b06452ba05d4, 1, 4, 10);
      local3_1_mfff2b06452ba05d4.addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.DOLPHIN, 1, 1, 2));
      BiomeGenerationSettings.Builder local4_2_mfff2b06452ba05d4 = baseOceanGeneration(arg0_mfff2b06452ba05d4, arg1_mfff2b06452ba05d4);
      local4_2_mfff2b06452ba05d4.addFeature(
         GenerationStep.Decoration.VEGETAL_DECORATION, arg2_mfff2b06452ba05d4 ? AquaticPlacements.SEAGRASS_DEEP : AquaticPlacements.SEAGRASS_NORMAL
      );
      BiomeDefaultFeatures.addColdOceanExtraVegetation(local4_2_mfff2b06452ba05d4);
      return baseOcean(local3_1_mfff2b06452ba05d4, 4159204, 329011, local4_2_mfff2b06452ba05d4);
   }

   public static Biome deepDark(HolderGetter<PlacedFeature> arg0_m3e71fe3ae996f126, HolderGetter<ConfiguredWorldCarver<?>> arg1_m3e71fe3ae996f126) {
      MobSpawnSettings.Builder local2_1_m3e71fe3ae996f126 = new MobSpawnSettings.Builder();
      BiomeGenerationSettings.Builder local3_2_m3e71fe3ae996f126 = new BiomeGenerationSettings.Builder(arg0_m3e71fe3ae996f126, arg1_m3e71fe3ae996f126);
      local3_2_m3e71fe3ae996f126.addCarver(Carvers.CAVE);
      local3_2_m3e71fe3ae996f126.addCarver(Carvers.CAVE_EXTRA_UNDERGROUND);
      local3_2_m3e71fe3ae996f126.addCarver(Carvers.CANYON);
      BiomeDefaultFeatures.addDefaultCrystalFormations(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addDefaultMonsterRoom(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addSurfaceFreezing(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addPlainGrass(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addDefaultOres(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addDefaultSoftDisks(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addPlainVegetation(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addDefaultMushrooms(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local3_2_m3e71fe3ae996f126);
      BiomeDefaultFeatures.addSculk(local3_2_m3e71fe3ae996f126);
      Music local4_3_m3e71fe3ae996f126 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_DEEP_DARK);
      return biome(true, 0.8F, 0.4F, local2_1_m3e71fe3ae996f126, local3_2_m3e71fe3ae996f126, local4_3_m3e71fe3ae996f126);
   }

   public static Biome meadowOrCherryGrove(
      HolderGetter<PlacedFeature> arg0_ma6f16ef15ceb5aa6, HolderGetter<ConfiguredWorldCarver<?>> arg1_ma6f16ef15ceb5aa6, boolean arg2_ma6f16ef15ceb5aa6
   ) {
      BiomeGenerationSettings.Builder local3_1_ma6f16ef15ceb5aa6 = new BiomeGenerationSettings.Builder(arg0_ma6f16ef15ceb5aa6, arg1_ma6f16ef15ceb5aa6);
      MobSpawnSettings.Builder local4_2_ma6f16ef15ceb5aa6 = new MobSpawnSettings.Builder();
      local4_2_ma6f16ef15ceb5aa6.addSpawn(
            MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(arg2_ma6f16ef15ceb5aa6 ? EntityType.PIG : EntityType.DONKEY, 1, 1, 2)
         )
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 2, 6))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 2, 2, 4));
      BiomeDefaultFeatures.commonSpawns(local4_2_ma6f16ef15ceb5aa6);
      globalOverworldGeneration(local3_1_ma6f16ef15ceb5aa6);
      BiomeDefaultFeatures.addPlainGrass(local3_1_ma6f16ef15ceb5aa6);
      BiomeDefaultFeatures.addDefaultOres(local3_1_ma6f16ef15ceb5aa6);
      BiomeDefaultFeatures.addDefaultSoftDisks(local3_1_ma6f16ef15ceb5aa6);
      if (arg2_ma6f16ef15ceb5aa6) {
         BiomeDefaultFeatures.addCherryGroveVegetation(local3_1_ma6f16ef15ceb5aa6);
      } else {
         BiomeDefaultFeatures.addMeadowVegetation(local3_1_ma6f16ef15ceb5aa6);
      }

      BiomeDefaultFeatures.addExtraEmeralds(local3_1_ma6f16ef15ceb5aa6);
      BiomeDefaultFeatures.addInfestedStone(local3_1_ma6f16ef15ceb5aa6);
      Music local5_10_ma6f16ef15ceb5aa6 = Musics.createGameMusic(arg2_ma6f16ef15ceb5aa6 ? SoundEvents.MUSIC_BIOME_CHERRY_GROVE : SoundEvents.MUSIC_BIOME_MEADOW);
      return arg2_ma6f16ef15ceb5aa6
         ? biome(true, 0.5F, 0.8F, 6141935, 6141935, 11983713, 11983713, local4_2_ma6f16ef15ceb5aa6, local3_1_ma6f16ef15ceb5aa6, local5_10_ma6f16ef15ceb5aa6)
         : biome(true, 0.5F, 0.8F, 937679, 329011, null, null, local4_2_ma6f16ef15ceb5aa6, local3_1_ma6f16ef15ceb5aa6, local5_10_ma6f16ef15ceb5aa6);
   }

   public static Biome darkForest(
      HolderGetter<PlacedFeature> arg0_m06a82207ed06c123, HolderGetter<ConfiguredWorldCarver<?>> arg1_m06a82207ed06c123, boolean arg2_m06a82207ed06c123
   ) {
      MobSpawnSettings.Builder local3_1_m06a82207ed06c123 = new MobSpawnSettings.Builder();
      if (!arg2_m06a82207ed06c123) {
         BiomeDefaultFeatures.farmAnimals(local3_1_m06a82207ed06c123);
      }

      BiomeDefaultFeatures.commonSpawns(local3_1_m06a82207ed06c123);
      BiomeGenerationSettings.Builder local4_3_m06a82207ed06c123 = new BiomeGenerationSettings.Builder(arg0_m06a82207ed06c123, arg1_m06a82207ed06c123);
      globalOverworldGeneration(local4_3_m06a82207ed06c123);
      local4_3_m06a82207ed06c123.addFeature(
         GenerationStep.Decoration.VEGETAL_DECORATION,
         arg2_m06a82207ed06c123 ? VegetationPlacements.PALE_GARDEN_VEGETATION : VegetationPlacements.DARK_FOREST_VEGETATION
      );
      if (!arg2_m06a82207ed06c123) {
         BiomeDefaultFeatures.addForestFlowers(local4_3_m06a82207ed06c123);
      } else {
         local4_3_m06a82207ed06c123.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PALE_MOSS_PATCH);
         local4_3_m06a82207ed06c123.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PALE_GARDEN_FLOWERS);
      }

      BiomeDefaultFeatures.addDefaultOres(local4_3_m06a82207ed06c123);
      BiomeDefaultFeatures.addDefaultSoftDisks(local4_3_m06a82207ed06c123);
      if (!arg2_m06a82207ed06c123) {
         BiomeDefaultFeatures.addDefaultFlowers(local4_3_m06a82207ed06c123);
      } else {
         local4_3_m06a82207ed06c123.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PALE_GARDEN);
      }

      BiomeDefaultFeatures.addForestGrass(local4_3_m06a82207ed06c123);
      if (!arg2_m06a82207ed06c123) {
         BiomeDefaultFeatures.addDefaultMushrooms(local4_3_m06a82207ed06c123);
      }

      BiomeDefaultFeatures.addDefaultExtraVegetation(local4_3_m06a82207ed06c123);
      return new Biome.BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.7F)
         .downfall(0.8F)
         .specialEffects(
            arg2_m06a82207ed06c123
               ? new BiomeSpecialEffects.Builder()
                  .waterColor(7768221)
                  .waterFogColor(5597568)
                  .fogColor(8484720)
                  .skyColor(12171705)
                  .grassColorOverride(7832178)
                  .foliageColorOverride(8883574)
                  .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                  .silenceAllBackgroundMusic()
                  .build()
               : new BiomeSpecialEffects.Builder()
                  .waterColor(4159204)
                  .waterFogColor(329011)
                  .fogColor(12638463)
                  .skyColor(calculateSkyColor(0.7F))
                  .grassColorModifier(BiomeSpecialEffects.GrassColorModifier.DARK_FOREST)
                  .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                  .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST))
                  .build()
         )
         .mobSpawnSettings(local3_1_m06a82207ed06c123.build())
         .generationSettings(local4_3_m06a82207ed06c123.build())
         .build();
   }

   public static Biome oldGrowthTaiga(
      HolderGetter<PlacedFeature> arg0_m891ddbdb6ff2b462, HolderGetter<ConfiguredWorldCarver<?>> arg1_m891ddbdb6ff2b462, boolean arg2_m891ddbdb6ff2b462
   ) {
      MobSpawnSettings.Builder local3_1_m891ddbdb6ff2b462 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(local3_1_m891ddbdb6ff2b462);
      local3_1_m891ddbdb6ff2b462.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 8, 4, 4));
      local3_1_m891ddbdb6ff2b462.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 4, 2, 3));
      local3_1_m891ddbdb6ff2b462.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FOX, 8, 2, 4));
      if (arg2_m891ddbdb6ff2b462) {
         BiomeDefaultFeatures.commonSpawns(local3_1_m891ddbdb6ff2b462);
      } else {
         BiomeDefaultFeatures.caveSpawns(local3_1_m891ddbdb6ff2b462);
         BiomeDefaultFeatures.monsters(local3_1_m891ddbdb6ff2b462, 100, 25, 100, false);
      }

      BiomeGenerationSettings.Builder local4_4_m891ddbdb6ff2b462 = new BiomeGenerationSettings.Builder(arg0_m891ddbdb6ff2b462, arg1_m891ddbdb6ff2b462);
      globalOverworldGeneration(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addMossyStoneBlock(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addFerns(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addDefaultOres(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addDefaultSoftDisks(local4_4_m891ddbdb6ff2b462);
      local4_4_m891ddbdb6ff2b462.addFeature(
         GenerationStep.Decoration.VEGETAL_DECORATION,
         arg2_m891ddbdb6ff2b462 ? VegetationPlacements.TREES_OLD_GROWTH_SPRUCE_TAIGA : VegetationPlacements.TREES_OLD_GROWTH_PINE_TAIGA
      );
      BiomeDefaultFeatures.addDefaultFlowers(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addGiantTaigaVegetation(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addDefaultMushrooms(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local4_4_m891ddbdb6ff2b462);
      BiomeDefaultFeatures.addCommonBerryBushes(local4_4_m891ddbdb6ff2b462);
      Music local5_7_m891ddbdb6ff2b462 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_OLD_GROWTH_TAIGA);
      return biome(true, arg2_m891ddbdb6ff2b462 ? 0.25F : 0.3F, 0.8F, local3_1_m891ddbdb6ff2b462, local4_4_m891ddbdb6ff2b462, local5_7_m891ddbdb6ff2b462);
   }

   protected static int calculateSkyColor(float arg0_m31a2d6f71b753098) {
      float local1_1_m31a2d6f71b753098 = arg0_m31a2d6f71b753098 / 3.0F;
      local1_1_m31a2d6f71b753098 = Mth.clamp(local1_1_m31a2d6f71b753098, -1.0F, 1.0F);
      return Mth.hsvToRgb(0.62222224F - local1_1_m31a2d6f71b753098 * 0.05F, 0.5F + local1_1_m31a2d6f71b753098 * 0.1F, 1.0F);
   }

   private static Biome baseJungle(
      HolderGetter<PlacedFeature> arg0_m1b066e560b73ba23,
      HolderGetter<ConfiguredWorldCarver<?>> arg1_m1b066e560b73ba23,
      float arg2_m1b066e560b73ba23,
      boolean arg3_m1b066e560b73ba23,
      boolean arg4_m1b066e560b73ba23,
      boolean arg5_m1b066e560b73ba23,
      MobSpawnSettings.Builder arg6_m1b066e560b73ba23,
      Music arg7_m1b066e560b73ba23
   ) {
      BiomeGenerationSettings.Builder local8_1_m1b066e560b73ba23 = new BiomeGenerationSettings.Builder(arg0_m1b066e560b73ba23, arg1_m1b066e560b73ba23);
      globalOverworldGeneration(local8_1_m1b066e560b73ba23);
      BiomeDefaultFeatures.addDefaultOres(local8_1_m1b066e560b73ba23);
      BiomeDefaultFeatures.addDefaultSoftDisks(local8_1_m1b066e560b73ba23);
      if (arg3_m1b066e560b73ba23) {
         BiomeDefaultFeatures.addBambooVegetation(local8_1_m1b066e560b73ba23);
      } else {
         if (arg5_m1b066e560b73ba23) {
            BiomeDefaultFeatures.addLightBambooVegetation(local8_1_m1b066e560b73ba23);
         }

         if (arg4_m1b066e560b73ba23) {
            BiomeDefaultFeatures.addSparseJungleTrees(local8_1_m1b066e560b73ba23);
         } else {
            BiomeDefaultFeatures.addJungleTrees(local8_1_m1b066e560b73ba23);
         }
      }

      BiomeDefaultFeatures.addWarmFlowers(local8_1_m1b066e560b73ba23);
      BiomeDefaultFeatures.addJungleGrass(local8_1_m1b066e560b73ba23);
      BiomeDefaultFeatures.addDefaultMushrooms(local8_1_m1b066e560b73ba23);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local8_1_m1b066e560b73ba23);
      BiomeDefaultFeatures.addJungleVines(local8_1_m1b066e560b73ba23);
      if (arg4_m1b066e560b73ba23) {
         BiomeDefaultFeatures.addSparseJungleMelons(local8_1_m1b066e560b73ba23);
      } else {
         BiomeDefaultFeatures.addJungleMelons(local8_1_m1b066e560b73ba23);
      }

      return biome(true, 0.95F, arg2_m1b066e560b73ba23, arg6_m1b066e560b73ba23, local8_1_m1b066e560b73ba23, arg7_m1b066e560b73ba23);
   }

   public static Biome jaggedPeaks(HolderGetter<PlacedFeature> arg0_mca831b0a12ac60b2, HolderGetter<ConfiguredWorldCarver<?>> arg1_mca831b0a12ac60b2) {
      BiomeGenerationSettings.Builder local2_1_mca831b0a12ac60b2 = new BiomeGenerationSettings.Builder(arg0_mca831b0a12ac60b2, arg1_mca831b0a12ac60b2);
      MobSpawnSettings.Builder local3_2_mca831b0a12ac60b2 = new MobSpawnSettings.Builder();
      local3_2_mca831b0a12ac60b2.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 5, 1, 3));
      BiomeDefaultFeatures.commonSpawns(local3_2_mca831b0a12ac60b2);
      globalOverworldGeneration(local2_1_mca831b0a12ac60b2);
      BiomeDefaultFeatures.addFrozenSprings(local2_1_mca831b0a12ac60b2);
      BiomeDefaultFeatures.addDefaultOres(local2_1_mca831b0a12ac60b2);
      BiomeDefaultFeatures.addDefaultSoftDisks(local2_1_mca831b0a12ac60b2);
      BiomeDefaultFeatures.addExtraEmeralds(local2_1_mca831b0a12ac60b2);
      BiomeDefaultFeatures.addInfestedStone(local2_1_mca831b0a12ac60b2);
      Music local4_3_mca831b0a12ac60b2 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS);
      return biome(true, -0.7F, 0.9F, local3_2_mca831b0a12ac60b2, local2_1_mca831b0a12ac60b2, local4_3_mca831b0a12ac60b2);
   }

   public static Biome snowySlopes(HolderGetter<PlacedFeature> arg0_mf126912b63352f44, HolderGetter<ConfiguredWorldCarver<?>> arg1_mf126912b63352f44) {
      BiomeGenerationSettings.Builder local2_1_mf126912b63352f44 = new BiomeGenerationSettings.Builder(arg0_mf126912b63352f44, arg1_mf126912b63352f44);
      MobSpawnSettings.Builder local3_2_mf126912b63352f44 = new MobSpawnSettings.Builder();
      local3_2_mf126912b63352f44.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 4, 2, 3))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 5, 1, 3));
      BiomeDefaultFeatures.commonSpawns(local3_2_mf126912b63352f44);
      globalOverworldGeneration(local2_1_mf126912b63352f44);
      BiomeDefaultFeatures.addFrozenSprings(local2_1_mf126912b63352f44);
      BiomeDefaultFeatures.addDefaultOres(local2_1_mf126912b63352f44);
      BiomeDefaultFeatures.addDefaultSoftDisks(local2_1_mf126912b63352f44);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local2_1_mf126912b63352f44);
      BiomeDefaultFeatures.addExtraEmeralds(local2_1_mf126912b63352f44);
      BiomeDefaultFeatures.addInfestedStone(local2_1_mf126912b63352f44);
      Music local4_3_mf126912b63352f44 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SNOWY_SLOPES);
      return biome(true, -0.3F, 0.9F, local3_2_mf126912b63352f44, local2_1_mf126912b63352f44, local4_3_mf126912b63352f44);
   }

   public static Biome grove(HolderGetter<PlacedFeature> arg0_mbcf8d97cd91adba4, HolderGetter<ConfiguredWorldCarver<?>> arg1_mbcf8d97cd91adba4) {
      BiomeGenerationSettings.Builder local2_1_mbcf8d97cd91adba4 = new BiomeGenerationSettings.Builder(arg0_mbcf8d97cd91adba4, arg1_mbcf8d97cd91adba4);
      MobSpawnSettings.Builder local3_2_mbcf8d97cd91adba4 = new MobSpawnSettings.Builder();
      local3_2_mbcf8d97cd91adba4.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 1, 1))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 8, 2, 3))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FOX, 4, 2, 4));
      BiomeDefaultFeatures.commonSpawns(local3_2_mbcf8d97cd91adba4);
      globalOverworldGeneration(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addFrozenSprings(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addDefaultOres(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addDefaultSoftDisks(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addGroveTrees(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addExtraEmeralds(local2_1_mbcf8d97cd91adba4);
      BiomeDefaultFeatures.addInfestedStone(local2_1_mbcf8d97cd91adba4);
      Music local4_3_mbcf8d97cd91adba4 = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_GROVE);
      return biome(true, -0.2F, 0.8F, local3_2_mbcf8d97cd91adba4, local2_1_mbcf8d97cd91adba4, local4_3_mbcf8d97cd91adba4);
   }

   public static Biome mushroomFields(HolderGetter<PlacedFeature> arg0_m9ab27d5f4811fb8e, HolderGetter<ConfiguredWorldCarver<?>> arg1_m9ab27d5f4811fb8e) {
      MobSpawnSettings.Builder local2_1_m9ab27d5f4811fb8e = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.mooshroomSpawns(local2_1_m9ab27d5f4811fb8e);
      BiomeGenerationSettings.Builder local3_2_m9ab27d5f4811fb8e = new BiomeGenerationSettings.Builder(arg0_m9ab27d5f4811fb8e, arg1_m9ab27d5f4811fb8e);
      globalOverworldGeneration(local3_2_m9ab27d5f4811fb8e);
      BiomeDefaultFeatures.addDefaultOres(local3_2_m9ab27d5f4811fb8e);
      BiomeDefaultFeatures.addDefaultSoftDisks(local3_2_m9ab27d5f4811fb8e);
      BiomeDefaultFeatures.addMushroomFieldVegetation(local3_2_m9ab27d5f4811fb8e);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local3_2_m9ab27d5f4811fb8e);
      return biome(true, 0.9F, 1.0F, local2_1_m9ab27d5f4811fb8e, local3_2_m9ab27d5f4811fb8e, NORMAL_MUSIC);
   }

   private static Biome biome(
      boolean arg0_mdda0c79fca78553a,
      float arg1_mdda0c79fca78553a,
      float arg2_mdda0c79fca78553a,
      int arg3_mdda0c79fca78553a,
      int arg4_mdda0c79fca78553a,
      @Nullable Integer arg5_mdda0c79fca78553a,
      @Nullable Integer arg6_mdda0c79fca78553a,
      MobSpawnSettings.Builder arg7_mdda0c79fca78553a,
      BiomeGenerationSettings.Builder arg8_mdda0c79fca78553a,
      @Nullable Music arg9_mdda0c79fca78553a
   ) {
      BiomeSpecialEffects.Builder local10_1_mdda0c79fca78553a = new BiomeSpecialEffects.Builder()
         .waterColor(arg3_mdda0c79fca78553a)
         .waterFogColor(arg4_mdda0c79fca78553a)
         .fogColor(12638463)
         .skyColor(calculateSkyColor(arg1_mdda0c79fca78553a))
         .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
         .backgroundMusic(arg9_mdda0c79fca78553a);
      if (arg5_mdda0c79fca78553a != null) {
         local10_1_mdda0c79fca78553a.grassColorOverride(arg5_mdda0c79fca78553a);
      }

      if (arg6_mdda0c79fca78553a != null) {
         local10_1_mdda0c79fca78553a.foliageColorOverride(arg6_mdda0c79fca78553a);
      }

      return new Biome.BiomeBuilder()
         .hasPrecipitation(arg0_mdda0c79fca78553a)
         .temperature(arg1_mdda0c79fca78553a)
         .downfall(arg2_mdda0c79fca78553a)
         .specialEffects(local10_1_mdda0c79fca78553a.build())
         .mobSpawnSettings(arg7_mdda0c79fca78553a.build())
         .generationSettings(arg8_mdda0c79fca78553a.build())
         .build();
   }

   public static Biome savanna(
      HolderGetter<PlacedFeature> arg0_m7dac6c52d6bc5784,
      HolderGetter<ConfiguredWorldCarver<?>> arg1_m7dac6c52d6bc5784,
      boolean arg2_m7dac6c52d6bc5784,
      boolean arg3_m7dac6c52d6bc5784
   ) {
      BiomeGenerationSettings.Builder local4_1_m7dac6c52d6bc5784 = new BiomeGenerationSettings.Builder(arg0_m7dac6c52d6bc5784, arg1_m7dac6c52d6bc5784);
      globalOverworldGeneration(local4_1_m7dac6c52d6bc5784);
      if (!arg2_m7dac6c52d6bc5784) {
         BiomeDefaultFeatures.addSavannaGrass(local4_1_m7dac6c52d6bc5784);
      }

      BiomeDefaultFeatures.addDefaultOres(local4_1_m7dac6c52d6bc5784);
      BiomeDefaultFeatures.addDefaultSoftDisks(local4_1_m7dac6c52d6bc5784);
      if (arg2_m7dac6c52d6bc5784) {
         BiomeDefaultFeatures.addShatteredSavannaTrees(local4_1_m7dac6c52d6bc5784);
         BiomeDefaultFeatures.addDefaultFlowers(local4_1_m7dac6c52d6bc5784);
         BiomeDefaultFeatures.addShatteredSavannaGrass(local4_1_m7dac6c52d6bc5784);
      } else {
         BiomeDefaultFeatures.addSavannaTrees(local4_1_m7dac6c52d6bc5784);
         BiomeDefaultFeatures.addWarmFlowers(local4_1_m7dac6c52d6bc5784);
         BiomeDefaultFeatures.addSavannaExtraGrass(local4_1_m7dac6c52d6bc5784);
      }

      BiomeDefaultFeatures.addDefaultMushrooms(local4_1_m7dac6c52d6bc5784);
      BiomeDefaultFeatures.addDefaultExtraVegetation(local4_1_m7dac6c52d6bc5784);
      MobSpawnSettings.Builder local5_5_m7dac6c52d6bc5784 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(local5_5_m7dac6c52d6bc5784);
      local5_5_m7dac6c52d6bc5784.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 2, 6))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 1, 1))
         .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.ARMADILLO, 10, 2, 3));
      BiomeDefaultFeatures.commonSpawns(local5_5_m7dac6c52d6bc5784);
      if (arg3_m7dac6c52d6bc5784) {
         local5_5_m7dac6c52d6bc5784.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.LLAMA, 8, 4, 4));
         local5_5_m7dac6c52d6bc5784.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 8, 4, 8));
      }

      return biome(false, 2.0F, 0.0F, local5_5_m7dac6c52d6bc5784, local4_1_m7dac6c52d6bc5784, NORMAL_MUSIC);
   }

   public static Biome sparseJungle(HolderGetter<PlacedFeature> arg0_md6ef13a9ad084ea7, HolderGetter<ConfiguredWorldCarver<?>> arg1_md6ef13a9ad084ea7) {
      MobSpawnSettings.Builder local2_1_md6ef13a9ad084ea7 = new MobSpawnSettings.Builder();
      BiomeDefaultFeatures.baseJungleSpawns(local2_1_md6ef13a9ad084ea7);
      local2_1_md6ef13a9ad084ea7.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 8, 2, 4));
      return baseJungle(
         arg0_md6ef13a9ad084ea7,
         arg1_md6ef13a9ad084ea7,
         0.8F,
         false,
         true,
         false,
         local2_1_md6ef13a9ad084ea7,
         Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SPARSE_JUNGLE)
      );
   }

   private static Biome baseOcean(
      MobSpawnSettings.Builder arg0_m2ebd7a4567e90858,
      int arg1_m2ebd7a4567e90858,
      int arg2_m2ebd7a4567e90858,
      BiomeGenerationSettings.Builder arg3_m2ebd7a4567e90858
   ) {
      return biome(true, 0.5F, 0.5F, arg1_m2ebd7a4567e90858, arg2_m2ebd7a4567e90858, null, null, arg0_m2ebd7a4567e90858, arg3_m2ebd7a4567e90858, NORMAL_MUSIC);
   }
}
