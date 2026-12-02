package net.minecraft.data.worldgen.placement;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ClampedInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;

public class VegetationPlacements {
   public static final ResourceKey<PlacedFeature> BAMBOO_LIGHT = PlacementUtils.createKey("bamboo_light");
   public static final ResourceKey<PlacedFeature> BAMBOO = PlacementUtils.createKey("bamboo");
   public static final ResourceKey<PlacedFeature> VINES = PlacementUtils.createKey("vines");
   public static final ResourceKey<PlacedFeature> PATCH_SUNFLOWER = PlacementUtils.createKey("patch_sunflower");
   public static final ResourceKey<PlacedFeature> PATCH_PUMPKIN = PlacementUtils.createKey("patch_pumpkin");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_PLAIN = PlacementUtils.createKey("patch_grass_plain");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_FOREST = PlacementUtils.createKey("patch_grass_forest");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_BADLANDS = PlacementUtils.createKey("patch_grass_badlands");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_SAVANNA = PlacementUtils.createKey("patch_grass_savanna");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_NORMAL = PlacementUtils.createKey("patch_grass_normal");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_TAIGA_2 = PlacementUtils.createKey("patch_grass_taiga_2");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_TAIGA = PlacementUtils.createKey("patch_grass_taiga");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_JUNGLE = PlacementUtils.createKey("patch_grass_jungle");
   public static final ResourceKey<PlacedFeature> GRASS_BONEMEAL = PlacementUtils.createKey("grass_bonemeal");
   public static final ResourceKey<PlacedFeature> PATCH_DEAD_BUSH_2 = PlacementUtils.createKey("patch_dead_bush_2");
   public static final ResourceKey<PlacedFeature> PATCH_DEAD_BUSH = PlacementUtils.createKey("patch_dead_bush");
   public static final ResourceKey<PlacedFeature> PATCH_DEAD_BUSH_BADLANDS = PlacementUtils.createKey("patch_dead_bush_badlands");
   public static final ResourceKey<PlacedFeature> PATCH_MELON = PlacementUtils.createKey("patch_melon");
   public static final ResourceKey<PlacedFeature> PATCH_MELON_SPARSE = PlacementUtils.createKey("patch_melon_sparse");
   public static final ResourceKey<PlacedFeature> PATCH_BERRY_COMMON = PlacementUtils.createKey("patch_berry_common");
   public static final ResourceKey<PlacedFeature> PATCH_BERRY_RARE = PlacementUtils.createKey("patch_berry_rare");
   public static final ResourceKey<PlacedFeature> PATCH_WATERLILY = PlacementUtils.createKey("patch_waterlily");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS_2 = PlacementUtils.createKey("patch_tall_grass_2");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS = PlacementUtils.createKey("patch_tall_grass");
   public static final ResourceKey<PlacedFeature> PATCH_LARGE_FERN = PlacementUtils.createKey("patch_large_fern");
   public static final ResourceKey<PlacedFeature> PATCH_CACTUS_DESERT = PlacementUtils.createKey("patch_cactus_desert");
   public static final ResourceKey<PlacedFeature> PATCH_CACTUS_DECORATED = PlacementUtils.createKey("patch_cactus_decorated");
   public static final ResourceKey<PlacedFeature> PATCH_SUGAR_CANE_SWAMP = PlacementUtils.createKey("patch_sugar_cane_swamp");
   public static final ResourceKey<PlacedFeature> PATCH_SUGAR_CANE_DESERT = PlacementUtils.createKey("patch_sugar_cane_desert");
   public static final ResourceKey<PlacedFeature> PATCH_SUGAR_CANE_BADLANDS = PlacementUtils.createKey("patch_sugar_cane_badlands");
   public static final ResourceKey<PlacedFeature> PATCH_SUGAR_CANE = PlacementUtils.createKey("patch_sugar_cane");
   public static final ResourceKey<PlacedFeature> BROWN_MUSHROOM_NETHER = PlacementUtils.createKey("brown_mushroom_nether");
   public static final ResourceKey<PlacedFeature> RED_MUSHROOM_NETHER = PlacementUtils.createKey("red_mushroom_nether");
   public static final ResourceKey<PlacedFeature> BROWN_MUSHROOM_NORMAL = PlacementUtils.createKey("brown_mushroom_normal");
   public static final ResourceKey<PlacedFeature> RED_MUSHROOM_NORMAL = PlacementUtils.createKey("red_mushroom_normal");
   public static final ResourceKey<PlacedFeature> BROWN_MUSHROOM_TAIGA = PlacementUtils.createKey("brown_mushroom_taiga");
   public static final ResourceKey<PlacedFeature> RED_MUSHROOM_TAIGA = PlacementUtils.createKey("red_mushroom_taiga");
   public static final ResourceKey<PlacedFeature> BROWN_MUSHROOM_OLD_GROWTH = PlacementUtils.createKey("brown_mushroom_old_growth");
   public static final ResourceKey<PlacedFeature> RED_MUSHROOM_OLD_GROWTH = PlacementUtils.createKey("red_mushroom_old_growth");
   public static final ResourceKey<PlacedFeature> BROWN_MUSHROOM_SWAMP = PlacementUtils.createKey("brown_mushroom_swamp");
   public static final ResourceKey<PlacedFeature> RED_MUSHROOM_SWAMP = PlacementUtils.createKey("red_mushroom_swamp");
   public static final ResourceKey<PlacedFeature> FLOWER_WARM = PlacementUtils.createKey("flower_warm");
   public static final ResourceKey<PlacedFeature> FLOWER_DEFAULT = PlacementUtils.createKey("flower_default");
   public static final ResourceKey<PlacedFeature> FLOWER_FLOWER_FOREST = PlacementUtils.createKey("flower_flower_forest");
   public static final ResourceKey<PlacedFeature> FLOWER_SWAMP = PlacementUtils.createKey("flower_swamp");
   public static final ResourceKey<PlacedFeature> FLOWER_PLAINS = PlacementUtils.createKey("flower_plains");
   public static final ResourceKey<PlacedFeature> FLOWER_MEADOW = PlacementUtils.createKey("flower_meadow");
   public static final ResourceKey<PlacedFeature> FLOWER_CHERRY = PlacementUtils.createKey("flower_cherry");
   public static final ResourceKey<PlacedFeature> FLOWER_PALE_GARDEN = PlacementUtils.createKey("flower_pale_garden");
   public static final ResourceKey<PlacedFeature> TREES_PLAINS = PlacementUtils.createKey("trees_plains");
   public static final ResourceKey<PlacedFeature> DARK_FOREST_VEGETATION = PlacementUtils.createKey("dark_forest_vegetation");
   public static final ResourceKey<PlacedFeature> PALE_GARDEN_VEGETATION = PlacementUtils.createKey("pale_garden_vegetation");
   public static final ResourceKey<PlacedFeature> FLOWER_FOREST_FLOWERS = PlacementUtils.createKey("flower_forest_flowers");
   public static final ResourceKey<PlacedFeature> FOREST_FLOWERS = PlacementUtils.createKey("forest_flowers");
   public static final ResourceKey<PlacedFeature> PALE_GARDEN_FLOWERS = PlacementUtils.createKey("pale_garden_flowers");
   public static final ResourceKey<PlacedFeature> PALE_MOSS_PATCH = PlacementUtils.createKey("pale_moss_patch");
   public static final ResourceKey<PlacedFeature> TREES_FLOWER_FOREST = PlacementUtils.createKey("trees_flower_forest");
   public static final ResourceKey<PlacedFeature> TREES_MEADOW = PlacementUtils.createKey("trees_meadow");
   public static final ResourceKey<PlacedFeature> TREES_CHERRY = PlacementUtils.createKey("trees_cherry");
   public static final ResourceKey<PlacedFeature> TREES_TAIGA = PlacementUtils.createKey("trees_taiga");
   public static final ResourceKey<PlacedFeature> TREES_GROVE = PlacementUtils.createKey("trees_grove");
   public static final ResourceKey<PlacedFeature> TREES_BADLANDS = PlacementUtils.createKey("trees_badlands");
   public static final ResourceKey<PlacedFeature> TREES_SNOWY = PlacementUtils.createKey("trees_snowy");
   public static final ResourceKey<PlacedFeature> TREES_SWAMP = PlacementUtils.createKey("trees_swamp");
   public static final ResourceKey<PlacedFeature> TREES_WINDSWEPT_SAVANNA = PlacementUtils.createKey("trees_windswept_savanna");
   public static final ResourceKey<PlacedFeature> TREES_SAVANNA = PlacementUtils.createKey("trees_savanna");
   public static final ResourceKey<PlacedFeature> BIRCH_TALL = PlacementUtils.createKey("birch_tall");
   public static final ResourceKey<PlacedFeature> TREES_BIRCH = PlacementUtils.createKey("trees_birch");
   public static final ResourceKey<PlacedFeature> TREES_WINDSWEPT_FOREST = PlacementUtils.createKey("trees_windswept_forest");
   public static final ResourceKey<PlacedFeature> TREES_WINDSWEPT_HILLS = PlacementUtils.createKey("trees_windswept_hills");
   public static final ResourceKey<PlacedFeature> TREES_WATER = PlacementUtils.createKey("trees_water");
   public static final ResourceKey<PlacedFeature> TREES_BIRCH_AND_OAK = PlacementUtils.createKey("trees_birch_and_oak");
   public static final ResourceKey<PlacedFeature> TREES_SPARSE_JUNGLE = PlacementUtils.createKey("trees_sparse_jungle");
   public static final ResourceKey<PlacedFeature> TREES_OLD_GROWTH_SPRUCE_TAIGA = PlacementUtils.createKey("trees_old_growth_spruce_taiga");
   public static final ResourceKey<PlacedFeature> TREES_OLD_GROWTH_PINE_TAIGA = PlacementUtils.createKey("trees_old_growth_pine_taiga");
   public static final ResourceKey<PlacedFeature> TREES_JUNGLE = PlacementUtils.createKey("trees_jungle");
   public static final ResourceKey<PlacedFeature> BAMBOO_VEGETATION = PlacementUtils.createKey("bamboo_vegetation");
   public static final ResourceKey<PlacedFeature> MUSHROOM_ISLAND_VEGETATION = PlacementUtils.createKey("mushroom_island_vegetation");
   public static final ResourceKey<PlacedFeature> TREES_MANGROVE = PlacementUtils.createKey("trees_mangrove");
   private static final PlacementModifier TREE_THRESHOLD = SurfaceWaterDepthFilter.forMaxDepth(0);

   public static void bootstrap(BootstrapContext<PlacedFeature> arg0_m69e4337f3ce89aac) {
      HolderGetter<ConfiguredFeature<?, ?>> local1_1_m69e4337f3ce89aac = arg0_m69e4337f3ce89aac.lookup(Registries.CONFIGURED_FEATURE);
      Holder<ConfiguredFeature<?, ?>> local2_2_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.BAMBOO_NO_PODZOL);
      Holder<ConfiguredFeature<?, ?>> local3_3_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.BAMBOO_SOME_PODZOL);
      Holder<ConfiguredFeature<?, ?>> local4_4_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.VINES);
      Holder<ConfiguredFeature<?, ?>> local5_5_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_SUNFLOWER);
      Holder<ConfiguredFeature<?, ?>> local6_6_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_PUMPKIN);
      Holder<ConfiguredFeature<?, ?>> local7_7_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_GRASS);
      Holder<ConfiguredFeature<?, ?>> local8_8_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_TAIGA_GRASS);
      Holder<ConfiguredFeature<?, ?>> local9_9_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_GRASS_JUNGLE);
      Holder<ConfiguredFeature<?, ?>> local10_10_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.SINGLE_PIECE_OF_GRASS);
      Holder<ConfiguredFeature<?, ?>> local11_11_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH);
      Holder<ConfiguredFeature<?, ?>> local12_12_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_MELON);
      Holder<ConfiguredFeature<?, ?>> local13_13_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH);
      Holder<ConfiguredFeature<?, ?>> local14_14_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_WATERLILY);
      Holder<ConfiguredFeature<?, ?>> local15_15_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS);
      Holder<ConfiguredFeature<?, ?>> local16_16_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN);
      Holder<ConfiguredFeature<?, ?>> local17_17_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_CACTUS);
      Holder<ConfiguredFeature<?, ?>> local18_18_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE);
      Holder<ConfiguredFeature<?, ?>> local19_19_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_BROWN_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> local20_20_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PATCH_RED_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> local21_21_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_DEFAULT);
      Holder<ConfiguredFeature<?, ?>> local22_22_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_FLOWER_FOREST);
      Holder<ConfiguredFeature<?, ?>> local23_23_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_SWAMP);
      Holder<ConfiguredFeature<?, ?>> local24_24_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_PLAIN);
      Holder<ConfiguredFeature<?, ?>> local25_25_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_MEADOW);
      Holder<ConfiguredFeature<?, ?>> local26_26_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_CHERRY);
      Holder<ConfiguredFeature<?, ?>> local27_27_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FLOWER_PALE_GARDEN);
      Holder<ConfiguredFeature<?, ?>> local28_28_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_PLAINS);
      Holder<ConfiguredFeature<?, ?>> local29_29_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.DARK_FOREST_VEGETATION);
      Holder<ConfiguredFeature<?, ?>> local30_30_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PALE_GARDEN_VEGETATION);
      Holder<ConfiguredFeature<?, ?>> local31_31_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.FOREST_FLOWERS);
      Holder<ConfiguredFeature<?, ?>> local32_32_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PALE_FOREST_FLOWERS);
      Holder<ConfiguredFeature<?, ?>> local33_33_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.PALE_MOSS_PATCH);
      Holder<ConfiguredFeature<?, ?>> local34_34_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_FLOWER_FOREST);
      Holder<ConfiguredFeature<?, ?>> local35_35_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.MEADOW_TREES);
      Holder<ConfiguredFeature<?, ?>> local36_36_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_TAIGA);
      Holder<ConfiguredFeature<?, ?>> local37_37_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_GROVE);
      Holder<ConfiguredFeature<?, ?>> local38_38_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(TreeFeatures.OAK);
      Holder<ConfiguredFeature<?, ?>> local39_39_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(TreeFeatures.SPRUCE);
      Holder<ConfiguredFeature<?, ?>> local40_40_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(TreeFeatures.CHERRY_BEES_005);
      Holder<ConfiguredFeature<?, ?>> local41_41_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(TreeFeatures.SWAMP_OAK);
      Holder<ConfiguredFeature<?, ?>> local42_42_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_SAVANNA);
      Holder<ConfiguredFeature<?, ?>> local43_43_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.BIRCH_TALL);
      Holder<ConfiguredFeature<?, ?>> local44_44_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(TreeFeatures.BIRCH_BEES_0002);
      Holder<ConfiguredFeature<?, ?>> local45_45_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_WINDSWEPT_HILLS);
      Holder<ConfiguredFeature<?, ?>> local46_46_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_WATER);
      Holder<ConfiguredFeature<?, ?>> local47_47_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_BIRCH_AND_OAK);
      Holder<ConfiguredFeature<?, ?>> local48_48_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_SPARSE_JUNGLE);
      Holder<ConfiguredFeature<?, ?>> local49_49_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_OLD_GROWTH_SPRUCE_TAIGA);
      Holder<ConfiguredFeature<?, ?>> local50_50_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_OLD_GROWTH_PINE_TAIGA);
      Holder<ConfiguredFeature<?, ?>> local51_51_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.TREES_JUNGLE);
      Holder<ConfiguredFeature<?, ?>> local52_52_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.BAMBOO_VEGETATION);
      Holder<ConfiguredFeature<?, ?>> local53_53_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.MUSHROOM_ISLAND_VEGETATION);
      Holder<ConfiguredFeature<?, ?>> local54_54_m69e4337f3ce89aac = local1_1_m69e4337f3ce89aac.getOrThrow(VegetationFeatures.MANGROVE_VEGETATION);
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         BAMBOO_LIGHT,
         local2_2_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         BAMBOO,
         local3_3_m69e4337f3ce89aac,
         NoiseBasedCountPlacement.of(160, 80.0, 0.3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         VINES,
         local4_4_m69e4337f3ce89aac,
         CountPlacement.of(127),
         InSquarePlacement.spread(),
         HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(100)),
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_SUNFLOWER,
         local5_5_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_PUMPKIN,
         local6_6_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(300),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_GRASS_PLAIN,
         local7_7_m69e4337f3ce89aac,
         NoiseThresholdCountPlacement.of(-0.8, 5, 10),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_GRASS_FOREST, local7_7_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(2));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_GRASS_BADLANDS,
         local7_7_m69e4337f3ce89aac,
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_GRASS_SAVANNA, local7_7_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(20));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_GRASS_NORMAL, local7_7_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(5));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_GRASS_TAIGA_2,
         local8_8_m69e4337f3ce89aac,
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_GRASS_TAIGA, local8_8_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(7));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_GRASS_JUNGLE, local9_9_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(25));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, GRASS_BONEMEAL, local10_10_m69e4337f3ce89aac, PlacementUtils.isEmpty());
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_DEAD_BUSH_2, local11_11_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(2));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_DEAD_BUSH,
         local11_11_m69e4337f3ce89aac,
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_DEAD_BUSH_BADLANDS, local11_11_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(20));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_MELON,
         local12_12_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(6),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_MELON_SPARSE,
         local12_12_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(64),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_BERRY_COMMON,
         local13_13_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(32),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_BERRY_RARE,
         local13_13_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(384),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, PATCH_WATERLILY, local14_14_m69e4337f3ce89aac, worldSurfaceSquaredWithCount(4));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_TALL_GRASS_2,
         local15_15_m69e4337f3ce89aac,
         NoiseThresholdCountPlacement.of(-0.8, 0, 7),
         RarityFilter.onAverageOnceEvery(32),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_TALL_GRASS,
         local15_15_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_LARGE_FERN,
         local16_16_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_CACTUS_DESERT,
         local17_17_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(6),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_CACTUS_DECORATED,
         local17_17_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(13),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_SUGAR_CANE_SWAMP,
         local18_18_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_SUGAR_CANE_DESERT,
         local18_18_m69e4337f3ce89aac,
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_SUGAR_CANE_BADLANDS,
         local18_18_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PATCH_SUGAR_CANE,
         local18_18_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(6),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         BROWN_MUSHROOM_NETHER,
         local19_19_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.FULL_RANGE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         RED_MUSHROOM_NETHER,
         local20_20_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.FULL_RANGE,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, BROWN_MUSHROOM_NORMAL, local19_19_m69e4337f3ce89aac, getMushroomPlacement(256, null));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, RED_MUSHROOM_NORMAL, local20_20_m69e4337f3ce89aac, getMushroomPlacement(512, null));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, BROWN_MUSHROOM_TAIGA, local19_19_m69e4337f3ce89aac, getMushroomPlacement(4, null));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, RED_MUSHROOM_TAIGA, local20_20_m69e4337f3ce89aac, getMushroomPlacement(256, null));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, BROWN_MUSHROOM_OLD_GROWTH, local19_19_m69e4337f3ce89aac, getMushroomPlacement(4, CountPlacement.of(3)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, RED_MUSHROOM_OLD_GROWTH, local20_20_m69e4337f3ce89aac, getMushroomPlacement(171, null));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, BROWN_MUSHROOM_SWAMP, local19_19_m69e4337f3ce89aac, getMushroomPlacement(0, CountPlacement.of(2)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, RED_MUSHROOM_SWAMP, local20_20_m69e4337f3ce89aac, getMushroomPlacement(64, null));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_WARM,
         local21_21_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(16),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_DEFAULT,
         local21_21_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(32),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_FLOWER_FOREST,
         local22_22_m69e4337f3ce89aac,
         CountPlacement.of(3),
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_SWAMP,
         local23_23_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(32),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_PLAINS,
         local24_24_m69e4337f3ce89aac,
         NoiseThresholdCountPlacement.of(-0.8, 15, 4),
         RarityFilter.onAverageOnceEvery(32),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_CHERRY,
         local26_26_m69e4337f3ce89aac,
         NoiseThresholdCountPlacement.of(-0.8, 5, 10),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, FLOWER_MEADOW, local25_25_m69e4337f3ce89aac, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_PALE_GARDEN,
         local27_27_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(32),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementModifier local55_55_m69e4337f3ce89aac = SurfaceWaterDepthFilter.forMaxDepth(0);
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         TREES_PLAINS,
         local28_28_m69e4337f3ce89aac,
         PlacementUtils.countExtra(0, 0.05F, 1),
         InSquarePlacement.spread(),
         local55_55_m69e4337f3ce89aac,
         PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
         BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.OAK_SAPLING.defaultBlockState(), BlockPos.ZERO)),
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         DARK_FOREST_VEGETATION,
         local29_29_m69e4337f3ce89aac,
         CountPlacement.of(16),
         InSquarePlacement.spread(),
         local55_55_m69e4337f3ce89aac,
         PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PALE_GARDEN_VEGETATION,
         local30_30_m69e4337f3ce89aac,
         CountPlacement.of(16),
         InSquarePlacement.spread(),
         local55_55_m69e4337f3ce89aac,
         PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FLOWER_FOREST_FLOWERS,
         local31_31_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(7),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         CountPlacement.of(ClampedInt.of(UniformInt.of(-1, 3), 0, 3)),
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         FOREST_FLOWERS,
         local31_31_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(7),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         CountPlacement.of(ClampedInt.of(UniformInt.of(-3, 1), 0, 1)),
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PALE_GARDEN_FLOWERS,
         local32_32_m69e4337f3ce89aac,
         RarityFilter.onAverageOnceEvery(8),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_NO_LEAVES,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         PALE_MOSS_PATCH,
         local33_33_m69e4337f3ce89aac,
         CountPlacement.of(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_NO_LEAVES,
         BiomeFilter.biome()
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_FLOWER_FOREST, local34_34_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(6, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_MEADOW, local35_35_m69e4337f3ce89aac, treePlacement(RarityFilter.onAverageOnceEvery(100)));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_CHERRY, local40_40_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1), Blocks.CHERRY_SAPLING)
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_TAIGA, local36_36_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_GROVE, local37_37_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1)));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_BADLANDS, local38_38_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(5, 0.1F, 1), Blocks.OAK_SAPLING)
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_SNOWY, local39_39_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(0, 0.1F, 1), Blocks.SPRUCE_SAPLING)
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         TREES_SWAMP,
         local41_41_m69e4337f3ce89aac,
         PlacementUtils.countExtra(2, 0.1F, 1),
         InSquarePlacement.spread(),
         SurfaceWaterDepthFilter.forMaxDepth(2),
         PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
         BiomeFilter.biome(),
         BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.OAK_SAPLING.defaultBlockState(), BlockPos.ZERO))
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_WINDSWEPT_SAVANNA, local42_42_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(2, 0.1F, 1))
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_SAVANNA, local42_42_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(1, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, BIRCH_TALL, local43_43_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1)));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_BIRCH, local44_44_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1), Blocks.BIRCH_SAPLING)
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_WINDSWEPT_FOREST, local45_45_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(3, 0.1F, 1))
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_WINDSWEPT_HILLS, local45_45_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(0, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_WATER, local46_46_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(0, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_BIRCH_AND_OAK, local47_47_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_SPARSE_JUNGLE, local48_48_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(2, 0.1F, 1)));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_OLD_GROWTH_SPRUCE_TAIGA, local49_49_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1))
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac, TREES_OLD_GROWTH_PINE_TAIGA, local50_50_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(10, 0.1F, 1))
      );
      PlacementUtils.register(arg0_m69e4337f3ce89aac, TREES_JUNGLE, local51_51_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(50, 0.1F, 1)));
      PlacementUtils.register(arg0_m69e4337f3ce89aac, BAMBOO_VEGETATION, local52_52_m69e4337f3ce89aac, treePlacement(PlacementUtils.countExtra(30, 0.1F, 1)));
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         MUSHROOM_ISLAND_VEGETATION,
         local53_53_m69e4337f3ce89aac,
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m69e4337f3ce89aac,
         TREES_MANGROVE,
         local54_54_m69e4337f3ce89aac,
         CountPlacement.of(25),
         InSquarePlacement.spread(),
         SurfaceWaterDepthFilter.forMaxDepth(5),
         PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
         BiomeFilter.biome(),
         BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.MANGROVE_PROPAGULE.defaultBlockState(), BlockPos.ZERO))
      );
   }

   public static List<PlacementModifier> worldSurfaceSquaredWithCount(int arg0_m9b34a14573d91a52) {
      return List.of(CountPlacement.of(arg0_m9b34a14573d91a52), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
   }

   private static List<PlacementModifier> getMushroomPlacement(int arg0_ma2fb8f8ecc837301, @Nullable PlacementModifier arg1_ma2fb8f8ecc837301) {
      Builder<PlacementModifier> local2_1_ma2fb8f8ecc837301 = ImmutableList.builder();
      if (arg1_ma2fb8f8ecc837301 != null) {
         local2_1_ma2fb8f8ecc837301.add(arg1_ma2fb8f8ecc837301);
      }

      if (arg0_ma2fb8f8ecc837301 != 0) {
         local2_1_ma2fb8f8ecc837301.add(RarityFilter.onAverageOnceEvery(arg0_ma2fb8f8ecc837301));
      }

      local2_1_ma2fb8f8ecc837301.add(InSquarePlacement.spread());
      local2_1_ma2fb8f8ecc837301.add(PlacementUtils.HEIGHTMAP);
      local2_1_ma2fb8f8ecc837301.add(BiomeFilter.biome());
      return local2_1_ma2fb8f8ecc837301.build();
   }

   public static List<PlacementModifier> treePlacement(PlacementModifier arg0_mf0687150a0ade8d3) {
      return treePlacementBase(arg0_mf0687150a0ade8d3).build();
   }

   public static List<PlacementModifier> treePlacement(PlacementModifier arg0_m9ec1275155d4e81b, Block arg1_m9ec1275155d4e81b) {
      return treePlacementBase(arg0_m9ec1275155d4e81b)
         .add(BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(arg1_m9ec1275155d4e81b.defaultBlockState(), BlockPos.ZERO)))
         .build();
   }

   private static Builder<PlacementModifier> treePlacementBase(PlacementModifier arg0_m0eb7259f0aae449d) {
      return ImmutableList.<PlacementModifier>builder()
         .add(arg0_m0eb7259f0aae449d)
         .add(InSquarePlacement.spread())
         .add(TREE_THRESHOLD)
         .add(PlacementUtils.HEIGHTMAP_OCEAN_FLOOR)
         .add(BiomeFilter.biome());
   }
}
