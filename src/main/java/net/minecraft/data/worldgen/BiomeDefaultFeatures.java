package net.minecraft.data.worldgen;

import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;

public class BiomeDefaultFeatures {
   public static void addMangroveSwampDisks(BiomeGenerationSettings.Builder arg0_m8bcd251a44d67928) {
      arg0_m8bcd251a44d67928.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_GRASS);
      arg0_m8bcd251a44d67928.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
   }

   public static void addWarmFlowers(BiomeGenerationSettings.Builder arg0_m593c57308b04db1c) {
      arg0_m593c57308b04db1c.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_WARM);
   }

   public static void addSnowyTrees(BiomeGenerationSettings.Builder arg0_m567b153b43e3d6b2) {
      arg0_m567b153b43e3d6b2.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_SNOWY);
   }

   public static void addDefaultExtraVegetation(BiomeGenerationSettings.Builder arg0_m20b833d7d7acd217) {
      arg0_m20b833d7d7acd217.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      arg0_m20b833d7d7acd217.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
   }

   public static void addShatteredSavannaTrees(BiomeGenerationSettings.Builder arg0_me93a566c9f74aa5a) {
      arg0_me93a566c9f74aa5a.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_WINDSWEPT_SAVANNA);
   }

   public static void addSwampVegetation(BiomeGenerationSettings.Builder arg0_m9fd9bae57b09637d) {
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_SWAMP);
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_SWAMP);
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH);
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_WATERLILY);
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_SWAMP);
      arg0_m9fd9bae57b09637d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_SWAMP);
   }

   public static void addDefaultSoftDisks(BiomeGenerationSettings.Builder arg0_me9624ae821f4b4b1) {
      arg0_me9624ae821f4b4b1.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_SAND);
      arg0_me9624ae821f4b4b1.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      arg0_me9624ae821f4b4b1.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_GRAVEL);
   }

   public static void baseJungleSpawns(MobSpawnSettings.Builder arg0_m700fae620bb63a88) {
      farmAnimals(arg0_m700fae620bb63a88);
      arg0_m700fae620bb63a88.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      commonSpawns(arg0_m700fae620bb63a88);
   }

   public static void addSparseJungleTrees(BiomeGenerationSettings.Builder arg0_m4aecdcc407da24bb) {
      arg0_m4aecdcc407da24bb.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_SPARSE_JUNGLE);
   }

   public static void addTaigaTrees(BiomeGenerationSettings.Builder arg0_m331c59e4f9e19974) {
      arg0_m331c59e4f9e19974.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_TAIGA);
   }

   public static void plainsSpawns(MobSpawnSettings.Builder arg0_mc63c98686f36aafd) {
      farmAnimals(arg0_mc63c98686f36aafd);
      arg0_mc63c98686f36aafd.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 5, 2, 6));
      arg0_mc63c98686f36aafd.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 1, 3));
      commonSpawns(arg0_mc63c98686f36aafd);
   }

   public static void addDefaultOres(BiomeGenerationSettings.Builder arg0_maf02c277b6a9c018, boolean arg1_maf02c277b6a9c018) {
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_COAL_UPPER);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_COAL_LOWER);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_UPPER);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_MIDDLE);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_SMALL);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD_LOWER);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_REDSTONE);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_REDSTONE_LOWER);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_MEDIUM);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_LARGE);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_BURIED);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_LAPIS);
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_LAPIS_BURIED);
      arg0_maf02c277b6a9c018.addFeature(
         GenerationStep.Decoration.UNDERGROUND_ORES, arg1_maf02c277b6a9c018 ? OrePlacements.ORE_COPPER_LARGE : OrePlacements.ORE_COPPER
      );
      arg0_maf02c277b6a9c018.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, CavePlacements.UNDERWATER_MAGMA);
   }

   public static void addShatteredSavannaGrass(BiomeGenerationSettings.Builder arg0_m3c6bec43cdfbff82) {
      arg0_m3c6bec43cdfbff82.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
   }

   public static void addWaterTrees(BiomeGenerationSettings.Builder arg0_m7803fb2c9de37c19) {
      arg0_m7803fb2c9de37c19.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_WATER);
   }

   public static void desertSpawns(MobSpawnSettings.Builder arg0_m77580d85f05d17f6) {
      arg0_m77580d85f05d17f6.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 4, 2, 3));
      caveSpawns(arg0_m77580d85f05d17f6);
      monsters(arg0_m77580d85f05d17f6, 19, 1, 100, false);
      arg0_m77580d85f05d17f6.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.HUSK, 80, 4, 4));
   }

   public static void addBadlandGrass(BiomeGenerationSettings.Builder arg0_m66fa5844c17b2d55) {
      arg0_m66fa5844c17b2d55.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_BADLANDS);
      arg0_m66fa5844c17b2d55.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH_BADLANDS);
   }

   public static void addJungleMelons(BiomeGenerationSettings.Builder arg0_mdfcd978dd9254bdc) {
      arg0_mdfcd978dd9254bdc.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_MELON);
   }

   public static void addGroveTrees(BiomeGenerationSettings.Builder arg0_m653af918ece528dc) {
      arg0_m653af918ece528dc.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_GROVE);
   }

   public static void addDefaultCarversAndLakes(BiomeGenerationSettings.Builder arg0_m238ce79593fa7985) {
      arg0_m238ce79593fa7985.addCarver(Carvers.CAVE);
      arg0_m238ce79593fa7985.addCarver(Carvers.CAVE_EXTRA_UNDERGROUND);
      arg0_m238ce79593fa7985.addCarver(Carvers.CANYON);
      arg0_m238ce79593fa7985.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND);
      arg0_m238ce79593fa7985.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_SURFACE);
   }

   public static void addDefaultFlowers(BiomeGenerationSettings.Builder arg0_m5525ab1eb1131743) {
      arg0_m5525ab1eb1131743.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_DEFAULT);
   }

   public static void addSparseJungleMelons(BiomeGenerationSettings.Builder arg0_m68979c2f526b382f) {
      arg0_m68979c2f526b382f.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_MELON_SPARSE);
   }

   public static void addForestGrass(BiomeGenerationSettings.Builder arg0_m358a8b2b12c9c3d2) {
      arg0_m358a8b2b12c9c3d2.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
   }

   public static void addSwampExtraVegetation(BiomeGenerationSettings.Builder arg0_m5973fe7be3fb06d9) {
      arg0_m5973fe7be3fb06d9.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_SWAMP);
      arg0_m5973fe7be3fb06d9.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
   }

   public static void addDesertExtraDecoration(BiomeGenerationSettings.Builder arg0_m6a1481ed06df59cc) {
      arg0_m6a1481ed06df59cc.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, MiscOverworldPlacements.DESERT_WELL);
   }

   public static void addDefaultMonsterRoom(BiomeGenerationSettings.Builder arg0_md1883cfdd16f4ead) {
      arg0_md1883cfdd16f4ead.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, CavePlacements.MONSTER_ROOM);
      arg0_md1883cfdd16f4ead.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, CavePlacements.MONSTER_ROOM_DEEP);
   }

   public static void addJungleGrass(BiomeGenerationSettings.Builder arg0_m05c85679922cbc11) {
      arg0_m05c85679922cbc11.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_JUNGLE);
   }

   public static void snowySpawns(MobSpawnSettings.Builder arg0_mf7e82693ffcf843c) {
      arg0_mf7e82693ffcf843c.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 10, 2, 3));
      arg0_mf7e82693ffcf843c.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.POLAR_BEAR, 1, 1, 2));
      caveSpawns(arg0_mf7e82693ffcf843c);
      monsters(arg0_mf7e82693ffcf843c, 95, 5, 20, false);
      arg0_mf7e82693ffcf843c.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.STRAY, 80, 4, 4));
   }

   public static void addDefaultGrass(BiomeGenerationSettings.Builder arg0_m710a4958b0cbf3b0) {
      arg0_m710a4958b0cbf3b0.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_BADLANDS);
   }

   public static void addLukeWarmKelp(BiomeGenerationSettings.Builder arg0_m5dd96a790e0f657e) {
      arg0_m5dd96a790e0f657e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.KELP_WARM);
   }

   public static void addExtraEmeralds(BiomeGenerationSettings.Builder arg0_m72b23220ce7d6c1e) {
      arg0_m72b23220ce7d6c1e.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_EMERALD);
   }

   public static void addFerns(BiomeGenerationSettings.Builder arg0_mb4c33bc5135eb2d9) {
      arg0_mb4c33bc5135eb2d9.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
   }

   public static void addRareBerryBushes(BiomeGenerationSettings.Builder arg0_m698e008001a9b00c) {
      arg0_m698e008001a9b00c.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_BERRY_RARE);
   }

   public static void addTallBirchTrees(BiomeGenerationSettings.Builder arg0_m2a5082bd7f771e81) {
      arg0_m2a5082bd7f771e81.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BIRCH_TALL);
   }

   public static void addMossyStoneBlock(BiomeGenerationSettings.Builder arg0_mb9075af3c12ae368) {
      arg0_mb9075af3c12ae368.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.FOREST_ROCK);
   }

   public static void addAncientDebris(BiomeGenerationSettings.Builder arg0_m853142b7fbb5aaf1) {
      arg0_m853142b7fbb5aaf1.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_ANCIENT_DEBRIS_LARGE);
      arg0_m853142b7fbb5aaf1.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_ANCIENT_DEBRIS_SMALL);
   }

   public static void addMountainTrees(BiomeGenerationSettings.Builder arg0_mf46bbbd51d5cce2f) {
      arg0_mf46bbbd51d5cce2f.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_WINDSWEPT_HILLS);
   }

   public static void addBadlandExtraVegetation(BiomeGenerationSettings.Builder arg0_md6d5f6824294c6e6) {
      arg0_md6d5f6824294c6e6.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_BADLANDS);
      arg0_md6d5f6824294c6e6.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      arg0_md6d5f6824294c6e6.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_CACTUS_DECORATED);
   }

   public static void addMushroomFieldVegetation(BiomeGenerationSettings.Builder arg0_mb3eeab0d3936383d) {
      arg0_mb3eeab0d3936383d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.MUSHROOM_ISLAND_VEGETATION);
      arg0_mb3eeab0d3936383d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_TAIGA);
      arg0_mb3eeab0d3936383d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_TAIGA);
   }

   public static void addDesertVegetation(BiomeGenerationSettings.Builder arg0_m5d2cc6ebb0eec009) {
      arg0_m5d2cc6ebb0eec009.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH_2);
   }

   public static void addSculk(BiomeGenerationSettings.Builder arg0_mea45a2141ac0061d) {
      arg0_mea45a2141ac0061d.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.SCULK_VEIN);
      arg0_mea45a2141ac0061d.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.SCULK_PATCH_DEEP_DARK);
   }

   public static void addColdOceanExtraVegetation(BiomeGenerationSettings.Builder arg0_m2bbec95bdc6a1913) {
      arg0_m2bbec95bdc6a1913.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.KELP_COLD);
   }

   public static void addDefaultUndergroundVariety(BiomeGenerationSettings.Builder arg0_mdb6ac4982c4b1bfa) {
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIRT);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRAVEL);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRANITE_UPPER);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRANITE_LOWER);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIORITE_UPPER);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIORITE_LOWER);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_ANDESITE_UPPER);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_ANDESITE_LOWER);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_TUFF);
      arg0_mdb6ac4982c4b1bfa.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.GLOW_LICHEN);
   }

   public static void addBlueIce(BiomeGenerationSettings.Builder arg0_m373d309357b1b4e0) {
      arg0_m373d309357b1b4e0.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, MiscOverworldPlacements.BLUE_ICE);
   }

   public static void addDripstone(BiomeGenerationSettings.Builder arg0_mee54e43a2202e311) {
      arg0_mee54e43a2202e311.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, CavePlacements.LARGE_DRIPSTONE);
      arg0_mee54e43a2202e311.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.DRIPSTONE_CLUSTER);
      arg0_mee54e43a2202e311.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.POINTED_DRIPSTONE);
   }

   public static void addDefaultCrystalFormations(BiomeGenerationSettings.Builder arg0_m422682785cdd52a3) {
      arg0_m422682785cdd52a3.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, CavePlacements.AMETHYST_GEODE);
   }

   public static void addBambooVegetation(BiomeGenerationSettings.Builder arg0_mb39ce5dc846d0147) {
      arg0_mb39ce5dc846d0147.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BAMBOO);
      arg0_mb39ce5dc846d0147.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BAMBOO_VEGETATION);
   }

   public static void addLightBambooVegetation(BiomeGenerationSettings.Builder arg0_mf7d1c13ee309eb40) {
      arg0_mf7d1c13ee309eb40.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BAMBOO_LIGHT);
   }

   public static void warmOceanSpawns(MobSpawnSettings.Builder arg0_mb4248267787d1ce9, int arg1_mb4248267787d1ce9, int arg2_mb4248267787d1ce9) {
      arg0_mb4248267787d1ce9.addSpawn(
         MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, arg1_mb4248267787d1ce9, arg2_mb4248267787d1ce9, 4)
      );
      arg0_mb4248267787d1ce9.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 25, 8, 8));
      arg0_mb4248267787d1ce9.addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.DOLPHIN, 2, 1, 2));
      arg0_mb4248267787d1ce9.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 5, 1, 1));
      commonSpawns(arg0_mb4248267787d1ce9);
   }

   public static void addInfestedStone(BiomeGenerationSettings.Builder arg0_mccb67053a98a9fea) {
      arg0_mccb67053a98a9fea.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_INFESTED);
   }

   public static void addCherryGroveVegetation(BiomeGenerationSettings.Builder arg0_meed4cf6482257448) {
      arg0_meed4cf6482257448.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_PLAIN);
      arg0_meed4cf6482257448.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_CHERRY);
      arg0_meed4cf6482257448.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_CHERRY);
   }

   public static void addSavannaGrass(BiomeGenerationSettings.Builder arg0_mcdec45ab13883a73) {
      arg0_mcdec45ab13883a73.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_TALL_GRASS);
   }

   public static void addDefaultSprings(BiomeGenerationSettings.Builder arg0_mf9a7a79a058115d9) {
      arg0_mf9a7a79a058115d9.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, MiscOverworldPlacements.SPRING_WATER);
      arg0_mf9a7a79a058115d9.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, MiscOverworldPlacements.SPRING_LAVA);
   }

   public static void addBirchTrees(BiomeGenerationSettings.Builder arg0_mdd2d4cb65a87bc42) {
      arg0_mdd2d4cb65a87bc42.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BIRCH);
   }

   public static void endSpawns(MobSpawnSettings.Builder arg0_mc6c8cd83f446d79a) {
      arg0_mc6c8cd83f446d79a.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.ENDERMAN, 10, 4, 4));
   }

   public static void dripstoneCavesSpawns(MobSpawnSettings.Builder arg0_me1ad943cb06a25c8) {
      caveSpawns(arg0_me1ad943cb06a25c8);
      int local1_1_me1ad943cb06a25c8 = 95;
      monsters(arg0_me1ad943cb06a25c8, 95, 5, 100, false);
      arg0_me1ad943cb06a25c8.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 95, 4, 4));
   }

   public static void addOtherBirchTrees(BiomeGenerationSettings.Builder arg0_m8c33e4293816ae11) {
      arg0_m8c33e4293816ae11.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BIRCH_AND_OAK);
   }

   public static void addMangroveSwampVegetation(BiomeGenerationSettings.Builder arg0_m1399aa2ec94f47c2) {
      arg0_m1399aa2ec94f47c2.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_MANGROVE);
      arg0_m1399aa2ec94f47c2.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
      arg0_m1399aa2ec94f47c2.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH);
      arg0_m1399aa2ec94f47c2.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_WATERLILY);
   }

   public static void addBadlandsTrees(BiomeGenerationSettings.Builder arg0_m250b8539fce8bee0) {
      arg0_m250b8539fce8bee0.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BADLANDS);
   }

   public static void addMeadowVegetation(BiomeGenerationSettings.Builder arg0_mc8bd2463ea042150) {
      arg0_mc8bd2463ea042150.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_PLAIN);
      arg0_mc8bd2463ea042150.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_MEADOW);
      arg0_mc8bd2463ea042150.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_MEADOW);
   }

   public static void addDefaultOres(BiomeGenerationSettings.Builder arg0_m2a85e5a42f1ab142) {
      addDefaultOres(arg0_m2a85e5a42f1ab142, false);
   }

   public static void addExtraGold(BiomeGenerationSettings.Builder arg0_md1765fc3d787b319) {
      arg0_md1765fc3d787b319.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD_EXTRA);
   }

   public static void mooshroomSpawns(MobSpawnSettings.Builder arg0_mc2a928041b0108a9) {
      arg0_mc2a928041b0108a9.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.MOOSHROOM, 8, 4, 8));
      caveSpawns(arg0_mc2a928041b0108a9);
   }

   public static void addFossilDecoration(BiomeGenerationSettings.Builder arg0_m8fe5c26f7b74a1a3) {
      arg0_m8fe5c26f7b74a1a3.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, CavePlacements.FOSSIL_UPPER);
      arg0_m8fe5c26f7b74a1a3.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, CavePlacements.FOSSIL_LOWER);
   }

   public static void addPlainGrass(BiomeGenerationSettings.Builder arg0_mbb5dba4d481dc76d) {
      arg0_mbb5dba4d481dc76d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_TALL_GRASS_2);
   }

   public static void addDesertExtraVegetation(BiomeGenerationSettings.Builder arg0_md9e9c53d9e56a643) {
      arg0_md9e9c53d9e56a643.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_DESERT);
      arg0_md9e9c53d9e56a643.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      arg0_md9e9c53d9e56a643.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_CACTUS_DESERT);
   }

   public static void commonSpawns(MobSpawnSettings.Builder arg0_m6c56dccf3273d381) {
      commonSpawns(arg0_m6c56dccf3273d381, 100);
   }

   public static void oceanSpawns(
      MobSpawnSettings.Builder arg0_mde9ce3194f856406, int arg1_mde9ce3194f856406, int arg2_mde9ce3194f856406, int arg3_mde9ce3194f856406
   ) {
      arg0_mde9ce3194f856406.addSpawn(
         MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, arg1_mde9ce3194f856406, 1, arg2_mde9ce3194f856406)
      );
      arg0_mde9ce3194f856406.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.COD, arg3_mde9ce3194f856406, 3, 6));
      commonSpawns(arg0_mde9ce3194f856406);
      arg0_mde9ce3194f856406.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 5, 1, 1));
   }

   public static void addNetherDefaultOres(BiomeGenerationSettings.Builder arg0_m4095a68664424a88) {
      arg0_m4095a68664424a88.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_GRAVEL_NETHER);
      arg0_m4095a68664424a88.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_BLACKSTONE);
      arg0_m4095a68664424a88.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_GOLD_NETHER);
      arg0_m4095a68664424a88.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_QUARTZ_NETHER);
      addAncientDebris(arg0_m4095a68664424a88);
   }

   public static void addTaigaGrass(BiomeGenerationSettings.Builder arg0_m9de8d084d0733be0) {
      arg0_m9de8d084d0733be0.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_TAIGA_2);
      arg0_m9de8d084d0733be0.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_TAIGA);
      arg0_m9de8d084d0733be0.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_TAIGA);
   }

   public static void addIcebergs(BiomeGenerationSettings.Builder arg0_mc3b8e250ebbdd478) {
      arg0_mc3b8e250ebbdd478.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.ICEBERG_PACKED);
      arg0_mc3b8e250ebbdd478.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.ICEBERG_BLUE);
   }

   public static void addDefaultMushrooms(BiomeGenerationSettings.Builder arg0_m5688be032d688506) {
      arg0_m5688be032d688506.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
      arg0_m5688be032d688506.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
   }

   public static void addFrozenSprings(BiomeGenerationSettings.Builder arg0_m2b18bc73973b64d2) {
      arg0_m2b18bc73973b64d2.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, MiscOverworldPlacements.SPRING_LAVA_FROZEN);
   }

   public static void addCommonBerryBushes(BiomeGenerationSettings.Builder arg0_m4c17b8dccbf50195) {
      arg0_m4c17b8dccbf50195.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_BERRY_COMMON);
   }

   public static void addLushCavesSpecialOres(BiomeGenerationSettings.Builder arg0_m750a1754e4ef0a75) {
      arg0_m750a1754e4ef0a75.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_CLAY);
   }

   public static void addJungleVines(BiomeGenerationSettings.Builder arg0_m988583ad40b22f58) {
      arg0_m988583ad40b22f58.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.VINES);
   }

   public static void addJungleTrees(BiomeGenerationSettings.Builder arg0_mbb79d6c4237570cc) {
      arg0_mbb79d6c4237570cc.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_JUNGLE);
   }

   public static void addSwampClayDisk(BiomeGenerationSettings.Builder arg0_mbb5dd107c4ece0d9) {
      arg0_mbb5dd107c4ece0d9.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
   }

   public static void addGiantTaigaVegetation(BiomeGenerationSettings.Builder arg0_mfcfc3f9ad743f1e5) {
      arg0_mfcfc3f9ad743f1e5.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_TAIGA);
      arg0_mfcfc3f9ad743f1e5.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH);
      arg0_mfcfc3f9ad743f1e5.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
      arg0_mfcfc3f9ad743f1e5.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
   }

   public static void addSavannaExtraGrass(BiomeGenerationSettings.Builder arg0_m33efb3d00484fe8d) {
      arg0_m33efb3d00484fe8d.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_SAVANNA);
   }

   public static void addMountainForestTrees(BiomeGenerationSettings.Builder arg0_mc0976fba1de79702) {
      arg0_mc0976fba1de79702.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_WINDSWEPT_FOREST);
   }

   public static void addSurfaceFreezing(BiomeGenerationSettings.Builder arg0_m4c435a2d3549cf33) {
      arg0_m4c435a2d3549cf33.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, MiscOverworldPlacements.FREEZE_TOP_LAYER);
   }

   public static void addLushCavesVegetationFeatures(BiomeGenerationSettings.Builder arg0_ma49cbc091c9f3e6e) {
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.LUSH_CAVES_CEILING_VEGETATION);
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.CAVE_VINES);
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.LUSH_CAVES_CLAY);
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.LUSH_CAVES_VEGETATION);
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.ROOTED_AZALEA_TREE);
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.SPORE_BLOSSOM);
      arg0_ma49cbc091c9f3e6e.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.CLASSIC_VINES);
   }

   public static void commonSpawns(MobSpawnSettings.Builder arg0_m921c39c03a239132, int arg1_m921c39c03a239132) {
      caveSpawns(arg0_m921c39c03a239132);
      monsters(arg0_m921c39c03a239132, 95, 5, arg1_m921c39c03a239132, false);
   }

   public static void addForestFlowers(BiomeGenerationSettings.Builder arg0_m3a669b0695571cea) {
      arg0_m3a669b0695571cea.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FOREST_FLOWERS);
   }

   public static void farmAnimals(MobSpawnSettings.Builder arg0_m4326bcadc5666595) {
      arg0_m4326bcadc5666595.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 12, 4, 4));
      arg0_m4326bcadc5666595.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.PIG, 10, 4, 4));
      arg0_m4326bcadc5666595.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      arg0_m4326bcadc5666595.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.COW, 8, 4, 4));
   }

   public static void addPlainVegetation(BiomeGenerationSettings.Builder arg0_mf176993081342acc) {
      arg0_mf176993081342acc.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_PLAINS);
      arg0_mf176993081342acc.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
      arg0_mf176993081342acc.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_PLAIN);
   }

   public static void monsters(
      MobSpawnSettings.Builder arg0_mb85f14399620c5d0,
      int arg1_mb85f14399620c5d0,
      int arg2_mb85f14399620c5d0,
      int arg3_mb85f14399620c5d0,
      boolean arg4_mb85f14399620c5d0
   ) {
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SPIDER, 100, 4, 4));
      arg0_mb85f14399620c5d0.addSpawn(
         MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(arg4_mb85f14399620c5d0 ? EntityType.DROWNED : EntityType.ZOMBIE, arg1_mb85f14399620c5d0, 4, 4)
      );
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE_VILLAGER, arg2_mb85f14399620c5d0, 1, 1));
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SKELETON, arg3_mb85f14399620c5d0, 4, 4));
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.CREEPER, 100, 4, 4));
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SLIME, 100, 4, 4));
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.ENDERMAN, 10, 1, 4));
      arg0_mb85f14399620c5d0.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.WITCH, 5, 1, 1));
   }

   public static void caveSpawns(MobSpawnSettings.Builder arg0_m0c969b583681fff9) {
      arg0_m0c969b583681fff9.addSpawn(MobCategory.AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.BAT, 10, 8, 8));
      arg0_m0c969b583681fff9.addSpawn(MobCategory.UNDERGROUND_WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GLOW_SQUID, 10, 4, 6));
   }

   public static void addSavannaTrees(BiomeGenerationSettings.Builder arg0_m5a04e025717a37bd) {
      arg0_m5a04e025717a37bd.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_SAVANNA);
   }
}
