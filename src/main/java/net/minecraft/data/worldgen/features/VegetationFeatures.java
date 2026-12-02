package net.minecraft.data.worldgen.features;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.TreePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.BiasedToBottomInt;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.DualNoiseProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseThresholdProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.Fluids;

public class VegetationFeatures {
   public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_NO_PODZOL = FeatureUtils.createKey("bamboo_no_podzol");
   public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_SOME_PODZOL = FeatureUtils.createKey("bamboo_some_podzol");
   public static final ResourceKey<ConfiguredFeature<?, ?>> VINES = FeatureUtils.createKey("vines");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_BROWN_MUSHROOM = FeatureUtils.createKey("patch_brown_mushroom");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_RED_MUSHROOM = FeatureUtils.createKey("patch_red_mushroom");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SUNFLOWER = FeatureUtils.createKey("patch_sunflower");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_PUMPKIN = FeatureUtils.createKey("patch_pumpkin");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_BERRY_BUSH = FeatureUtils.createKey("patch_berry_bush");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_TAIGA_GRASS = FeatureUtils.createKey("patch_taiga_grass");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_GRASS = FeatureUtils.createKey("patch_grass");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_GRASS_JUNGLE = FeatureUtils.createKey("patch_grass_jungle");
   public static final ResourceKey<ConfiguredFeature<?, ?>> SINGLE_PIECE_OF_GRASS = FeatureUtils.createKey("single_piece_of_grass");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_DEAD_BUSH = FeatureUtils.createKey("patch_dead_bush");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_MELON = FeatureUtils.createKey("patch_melon");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_WATERLILY = FeatureUtils.createKey("patch_waterlily");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_TALL_GRASS = FeatureUtils.createKey("patch_tall_grass");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_LARGE_FERN = FeatureUtils.createKey("patch_large_fern");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_CACTUS = FeatureUtils.createKey("patch_cactus");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SUGAR_CANE = FeatureUtils.createKey("patch_sugar_cane");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_DEFAULT = FeatureUtils.createKey("flower_default");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_FLOWER_FOREST = FeatureUtils.createKey("flower_flower_forest");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_SWAMP = FeatureUtils.createKey("flower_swamp");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_PLAIN = FeatureUtils.createKey("flower_plain");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_MEADOW = FeatureUtils.createKey("flower_meadow");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_CHERRY = FeatureUtils.createKey("flower_cherry");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_PALE_GARDEN = FeatureUtils.createKey("flower_pale_garden");
   public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_FLOWERS = FeatureUtils.createKey("forest_flowers");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_FOREST_FLOWERS = FeatureUtils.createKey("pale_forest_flowers");
   public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_FOREST_VEGETATION = FeatureUtils.createKey("dark_forest_vegetation");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_GARDEN_VEGETATION = FeatureUtils.createKey("pale_garden_vegetation");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_VEGETATION = FeatureUtils.createKey("pale_moss_vegetation");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_PATCH = FeatureUtils.createKey("pale_moss_patch");
   public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_PATCH_BONEMEAL = FeatureUtils.createKey("pale_moss_patch_bonemeal");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_FLOWER_FOREST = FeatureUtils.createKey("trees_flower_forest");
   public static final ResourceKey<ConfiguredFeature<?, ?>> MEADOW_TREES = FeatureUtils.createKey("meadow_trees");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_TAIGA = FeatureUtils.createKey("trees_taiga");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_GROVE = FeatureUtils.createKey("trees_grove");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_SAVANNA = FeatureUtils.createKey("trees_savanna");
   public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_TALL = FeatureUtils.createKey("birch_tall");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_WINDSWEPT_HILLS = FeatureUtils.createKey("trees_windswept_hills");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_WATER = FeatureUtils.createKey("trees_water");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_BIRCH_AND_OAK = FeatureUtils.createKey("trees_birch_and_oak");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_PLAINS = FeatureUtils.createKey("trees_plains");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_SPARSE_JUNGLE = FeatureUtils.createKey("trees_sparse_jungle");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_OLD_GROWTH_SPRUCE_TAIGA = FeatureUtils.createKey("trees_old_growth_spruce_taiga");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_OLD_GROWTH_PINE_TAIGA = FeatureUtils.createKey("trees_old_growth_pine_taiga");
   public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_JUNGLE = FeatureUtils.createKey("trees_jungle");
   public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_VEGETATION = FeatureUtils.createKey("bamboo_vegetation");
   public static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_ISLAND_VEGETATION = FeatureUtils.createKey("mushroom_island_vegetation");
   public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_VEGETATION = FeatureUtils.createKey("mangrove_vegetation");

   public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> arg0_mc8d51f65ee76f34c) {
      HolderGetter<ConfiguredFeature<?, ?>> local1_1_mc8d51f65ee76f34c = arg0_mc8d51f65ee76f34c.lookup(Registries.CONFIGURED_FEATURE);
      Holder<ConfiguredFeature<?, ?>> local2_2_mc8d51f65ee76f34c = local1_1_mc8d51f65ee76f34c.getOrThrow(TreeFeatures.HUGE_BROWN_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> local3_3_mc8d51f65ee76f34c = local1_1_mc8d51f65ee76f34c.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> local4_4_mc8d51f65ee76f34c = local1_1_mc8d51f65ee76f34c.getOrThrow(TreeFeatures.FANCY_OAK_BEES_005);
      Holder<ConfiguredFeature<?, ?>> local5_5_mc8d51f65ee76f34c = local1_1_mc8d51f65ee76f34c.getOrThrow(TreeFeatures.OAK_BEES_005);
      Holder<ConfiguredFeature<?, ?>> local6_6_mc8d51f65ee76f34c = local1_1_mc8d51f65ee76f34c.getOrThrow(PATCH_GRASS_JUNGLE);
      HolderGetter<PlacedFeature> local7_7_mc8d51f65ee76f34c = arg0_mc8d51f65ee76f34c.lookup(Registries.PLACED_FEATURE);
      Holder<PlacedFeature> local8_8_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.DARK_OAK_CHECKED);
      Holder<PlacedFeature> local9_9_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.PALE_OAK_CHECKED);
      Holder<PlacedFeature> local10_10_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.PALE_OAK_CREAKING_CHECKED);
      Holder<PlacedFeature> local11_11_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.BIRCH_CHECKED);
      Holder<PlacedFeature> local12_12_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.FANCY_OAK_CHECKED);
      Holder<PlacedFeature> local13_13_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.BIRCH_BEES_002);
      Holder<PlacedFeature> local14_14_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.FANCY_OAK_BEES_002);
      Holder<PlacedFeature> local15_15_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.FANCY_OAK_BEES);
      Holder<PlacedFeature> local16_16_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.PINE_CHECKED);
      Holder<PlacedFeature> local17_17_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.SPRUCE_CHECKED);
      Holder<PlacedFeature> local18_18_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.PINE_ON_SNOW);
      Holder<PlacedFeature> local19_19_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.ACACIA_CHECKED);
      Holder<PlacedFeature> local20_20_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.SUPER_BIRCH_BEES_0002);
      Holder<PlacedFeature> local21_21_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.BIRCH_BEES_0002_PLACED);
      Holder<PlacedFeature> local22_22_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.FANCY_OAK_BEES_0002);
      Holder<PlacedFeature> local23_23_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.JUNGLE_BUSH);
      Holder<PlacedFeature> local24_24_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.MEGA_SPRUCE_CHECKED);
      Holder<PlacedFeature> local25_25_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.MEGA_PINE_CHECKED);
      Holder<PlacedFeature> local26_26_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.MEGA_JUNGLE_TREE_CHECKED);
      Holder<PlacedFeature> local27_27_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.TALL_MANGROVE_CHECKED);
      Holder<PlacedFeature> local28_28_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.OAK_CHECKED);
      Holder<PlacedFeature> local29_29_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.OAK_BEES_002);
      Holder<PlacedFeature> local30_30_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.SUPER_BIRCH_BEES);
      Holder<PlacedFeature> local31_31_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.SPRUCE_ON_SNOW);
      Holder<PlacedFeature> local32_32_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.OAK_BEES_0002);
      Holder<PlacedFeature> local33_33_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.JUNGLE_TREE_CHECKED);
      Holder<PlacedFeature> local34_34_mc8d51f65ee76f34c = local7_7_mc8d51f65ee76f34c.getOrThrow(TreePlacements.MANGROVE_CHECKED);
      FeatureUtils.register(arg0_mc8d51f65ee76f34c, BAMBOO_NO_PODZOL, Feature.BAMBOO, new ProbabilityFeatureConfiguration(0.0F));
      FeatureUtils.register(arg0_mc8d51f65ee76f34c, BAMBOO_SOME_PODZOL, Feature.BAMBOO, new ProbabilityFeatureConfiguration(0.2F));
      FeatureUtils.register(arg0_mc8d51f65ee76f34c, VINES, Feature.VINES);
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_BROWN_MUSHROOM,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.BROWN_MUSHROOM)))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_RED_MUSHROOM,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.RED_MUSHROOM)))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_SUNFLOWER,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SUNFLOWER)))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_PUMPKIN,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(
            Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.PUMPKIN)), List.of(Blocks.GRASS_BLOCK)
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_BERRY_BUSH,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(
            Feature.SIMPLE_BLOCK,
            new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3))),
            List.of(Blocks.GRASS_BLOCK)
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_TAIGA_GRASS,
         Feature.RANDOM_PATCH,
         grassPatch(
            new WeightedStateProvider(
               SimpleWeightedRandomList.<BlockState>builder().add(Blocks.SHORT_GRASS.defaultBlockState(), 1).add(Blocks.FERN.defaultBlockState(), 4)
            ),
            32
         )
      );
      FeatureUtils.register(arg0_mc8d51f65ee76f34c, PATCH_GRASS, Feature.RANDOM_PATCH, grassPatch(BlockStateProvider.simple(Blocks.SHORT_GRASS), 32));
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_GRASS_JUNGLE,
         Feature.RANDOM_PATCH,
         new RandomPatchConfiguration(
            32,
            7,
            3,
            PlacementUtils.filtered(
               Feature.SIMPLE_BLOCK,
               new SimpleBlockConfiguration(
                  new WeightedStateProvider(
                     SimpleWeightedRandomList.<BlockState>builder().add(Blocks.SHORT_GRASS.defaultBlockState(), 3).add(Blocks.FERN.defaultBlockState(), 1)
                  )
               ),
               BlockPredicate.allOf(
                  BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.not(BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.PODZOL))
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         SINGLE_PIECE_OF_GRASS,
         Feature.SIMPLE_BLOCK,
         new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SHORT_GRASS.defaultBlockState()))
      );
      FeatureUtils.register(arg0_mc8d51f65ee76f34c, PATCH_DEAD_BUSH, Feature.RANDOM_PATCH, grassPatch(BlockStateProvider.simple(Blocks.DEAD_BUSH), 4));
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_MELON,
         Feature.RANDOM_PATCH,
         new RandomPatchConfiguration(
            64,
            7,
            3,
            PlacementUtils.filtered(
               Feature.SIMPLE_BLOCK,
               new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MELON)),
               BlockPredicate.allOf(
                  BlockPredicate.replaceable(), BlockPredicate.noFluid(), BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.GRASS_BLOCK)
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_WATERLILY,
         Feature.RANDOM_PATCH,
         new RandomPatchConfiguration(
            10, 7, 3, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILY_PAD)))
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_TALL_GRASS,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.TALL_GRASS)))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_LARGE_FERN,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LARGE_FERN)))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_CACTUS,
         Feature.RANDOM_PATCH,
         FeatureUtils.simpleRandomPatchConfiguration(
            10,
            PlacementUtils.inlinePlaced(
               Feature.BLOCK_COLUMN,
               BlockColumnConfiguration.simple(BiasedToBottomInt.of(1, 3), BlockStateProvider.simple(Blocks.CACTUS)),
               BlockPredicateFilter.forPredicate(
                  BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.wouldSurvive(Blocks.CACTUS.defaultBlockState(), BlockPos.ZERO))
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PATCH_SUGAR_CANE,
         Feature.RANDOM_PATCH,
         new RandomPatchConfiguration(
            20,
            4,
            0,
            PlacementUtils.inlinePlaced(
               Feature.BLOCK_COLUMN,
               BlockColumnConfiguration.simple(BiasedToBottomInt.of(2, 4), BlockStateProvider.simple(Blocks.SUGAR_CANE)),
               BlockPredicateFilter.forPredicate(
                  BlockPredicate.allOf(
                     BlockPredicate.ONLY_IN_AIR_PREDICATE,
                     BlockPredicate.wouldSurvive(Blocks.SUGAR_CANE.defaultBlockState(), BlockPos.ZERO),
                     BlockPredicate.anyOf(
                        BlockPredicate.matchesFluids(new BlockPos(1, -1, 0), Fluids.WATER, Fluids.FLOWING_WATER),
                        BlockPredicate.matchesFluids(new BlockPos(-1, -1, 0), Fluids.WATER, Fluids.FLOWING_WATER),
                        BlockPredicate.matchesFluids(new BlockPos(0, -1, 1), Fluids.WATER, Fluids.FLOWING_WATER),
                        BlockPredicate.matchesFluids(new BlockPos(0, -1, -1), Fluids.WATER, Fluids.FLOWING_WATER)
                     )
                  )
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_DEFAULT,
         Feature.FLOWER,
         grassPatch(
            new WeightedStateProvider(
               SimpleWeightedRandomList.<BlockState>builder().add(Blocks.POPPY.defaultBlockState(), 2).add(Blocks.DANDELION.defaultBlockState(), 1)
            ),
            64
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_FLOWER_FOREST,
         Feature.FLOWER,
         new RandomPatchConfiguration(
            96,
            6,
            2,
            PlacementUtils.onlyWhenEmpty(
               Feature.SIMPLE_BLOCK,
               new SimpleBlockConfiguration(
                  new NoiseProvider(
                     2345L,
                     new NormalNoise.NoiseParameters(0, 1.0),
                     0.020833334F,
                     List.of(
                        Blocks.DANDELION.defaultBlockState(),
                        Blocks.POPPY.defaultBlockState(),
                        Blocks.ALLIUM.defaultBlockState(),
                        Blocks.AZURE_BLUET.defaultBlockState(),
                        Blocks.RED_TULIP.defaultBlockState(),
                        Blocks.ORANGE_TULIP.defaultBlockState(),
                        Blocks.WHITE_TULIP.defaultBlockState(),
                        Blocks.PINK_TULIP.defaultBlockState(),
                        Blocks.OXEYE_DAISY.defaultBlockState(),
                        Blocks.CORNFLOWER.defaultBlockState(),
                        Blocks.LILY_OF_THE_VALLEY.defaultBlockState()
                     )
                  )
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_SWAMP,
         Feature.FLOWER,
         new RandomPatchConfiguration(
            64, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.BLUE_ORCHID)))
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_PLAIN,
         Feature.FLOWER,
         new RandomPatchConfiguration(
            64,
            6,
            2,
            PlacementUtils.onlyWhenEmpty(
               Feature.SIMPLE_BLOCK,
               new SimpleBlockConfiguration(
                  new NoiseThresholdProvider(
                     2345L,
                     new NormalNoise.NoiseParameters(0, 1.0),
                     0.005F,
                     -0.8F,
                     0.33333334F,
                     Blocks.DANDELION.defaultBlockState(),
                     List.of(
                        Blocks.ORANGE_TULIP.defaultBlockState(),
                        Blocks.RED_TULIP.defaultBlockState(),
                        Blocks.PINK_TULIP.defaultBlockState(),
                        Blocks.WHITE_TULIP.defaultBlockState()
                     ),
                     List.of(
                        Blocks.POPPY.defaultBlockState(),
                        Blocks.AZURE_BLUET.defaultBlockState(),
                        Blocks.OXEYE_DAISY.defaultBlockState(),
                        Blocks.CORNFLOWER.defaultBlockState()
                     )
                  )
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_MEADOW,
         Feature.FLOWER,
         new RandomPatchConfiguration(
            96,
            6,
            2,
            PlacementUtils.onlyWhenEmpty(
               Feature.SIMPLE_BLOCK,
               new SimpleBlockConfiguration(
                  new DualNoiseProvider(
                     new InclusiveRange<>(1, 3),
                     new NormalNoise.NoiseParameters(-10, 1.0),
                     1.0F,
                     2345L,
                     new NormalNoise.NoiseParameters(-3, 1.0),
                     1.0F,
                     List.of(
                        Blocks.TALL_GRASS.defaultBlockState(),
                        Blocks.ALLIUM.defaultBlockState(),
                        Blocks.POPPY.defaultBlockState(),
                        Blocks.AZURE_BLUET.defaultBlockState(),
                        Blocks.DANDELION.defaultBlockState(),
                        Blocks.CORNFLOWER.defaultBlockState(),
                        Blocks.OXEYE_DAISY.defaultBlockState(),
                        Blocks.SHORT_GRASS.defaultBlockState()
                     )
                  )
               )
            )
         )
      );
      SimpleWeightedRandomList.Builder<BlockState> local35_35_mc8d51f65ee76f34c = SimpleWeightedRandomList.builder();

      for (int local36_36_mc8d51f65ee76f34c = 1; local36_36_mc8d51f65ee76f34c <= 4; local36_36_mc8d51f65ee76f34c++) {
         for (Direction local38_38_mc8d51f65ee76f34c : Direction.Plane.HORIZONTAL) {
            local35_35_mc8d51f65ee76f34c.add(
               Blocks.PINK_PETALS
                  .defaultBlockState()
                  .setValue(PinkPetalsBlock.AMOUNT, local36_36_mc8d51f65ee76f34c)
                  .setValue(PinkPetalsBlock.FACING, local38_38_mc8d51f65ee76f34c),
               1
            );
         }
      }

      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_CHERRY,
         Feature.FLOWER,
         new RandomPatchConfiguration(
            96, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(local35_35_mc8d51f65ee76f34c)))
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FLOWER_PALE_GARDEN,
         Feature.FLOWER,
         new RandomPatchConfiguration(
            1,
            0,
            0,
            PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.CLOSED_EYEBLOSSOM), true))
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         FOREST_FLOWERS,
         Feature.SIMPLE_RANDOM_SELECTOR,
         new SimpleRandomFeatureConfiguration(
            HolderSet.direct(
               PlacementUtils.inlinePlaced(
                  Feature.RANDOM_PATCH,
                  FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILAC)))
               ),
               PlacementUtils.inlinePlaced(
                  Feature.RANDOM_PATCH,
                  FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.ROSE_BUSH)))
               ),
               PlacementUtils.inlinePlaced(
                  Feature.RANDOM_PATCH,
                  FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.PEONY)))
               ),
               PlacementUtils.inlinePlaced(
                  Feature.NO_BONEMEAL_FLOWER,
                  FeatureUtils.simplePatchConfiguration(
                     Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILY_OF_THE_VALLEY))
                  )
               )
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PALE_FOREST_FLOWERS,
         Feature.RANDOM_PATCH,
         FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.CLOSED_EYEBLOSSOM), true))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         DARK_FOREST_VEGETATION,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(
               new WeightedPlacedFeature(PlacementUtils.inlinePlaced(local2_2_mc8d51f65ee76f34c), 0.025F),
               new WeightedPlacedFeature(PlacementUtils.inlinePlaced(local3_3_mc8d51f65ee76f34c), 0.05F),
               new WeightedPlacedFeature(local8_8_mc8d51f65ee76f34c, 0.6666667F),
               new WeightedPlacedFeature(local11_11_mc8d51f65ee76f34c, 0.2F),
               new WeightedPlacedFeature(local12_12_mc8d51f65ee76f34c, 0.1F)
            ),
            local28_28_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PALE_GARDEN_VEGETATION,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(local10_10_mc8d51f65ee76f34c, 0.1F), new WeightedPlacedFeature(local9_9_mc8d51f65ee76f34c, 0.9F)),
            local9_9_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PALE_MOSS_VEGETATION,
         Feature.SIMPLE_BLOCK,
         new SimpleBlockConfiguration(
            new WeightedStateProvider(
               SimpleWeightedRandomList.<BlockState>builder()
                  .add(Blocks.PALE_MOSS_CARPET.defaultBlockState(), 25)
                  .add(Blocks.SHORT_GRASS.defaultBlockState(), 25)
                  .add(Blocks.TALL_GRASS.defaultBlockState(), 10)
            )
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PALE_MOSS_PATCH,
         Feature.VEGETATION_PATCH,
         new VegetationPatchConfiguration(
            BlockTags.MOSS_REPLACEABLE,
            BlockStateProvider.simple(Blocks.PALE_MOSS_BLOCK),
            PlacementUtils.inlinePlaced(local1_1_mc8d51f65ee76f34c.getOrThrow(PALE_MOSS_VEGETATION)),
            CaveSurface.FLOOR,
            ConstantInt.of(1),
            0.0F,
            5,
            0.3F,
            UniformInt.of(2, 4),
            0.75F
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         PALE_MOSS_PATCH_BONEMEAL,
         Feature.VEGETATION_PATCH,
         new VegetationPatchConfiguration(
            BlockTags.MOSS_REPLACEABLE,
            BlockStateProvider.simple(Blocks.PALE_MOSS_BLOCK),
            PlacementUtils.inlinePlaced(local1_1_mc8d51f65ee76f34c.getOrThrow(PALE_MOSS_VEGETATION)),
            CaveSurface.FLOOR,
            ConstantInt.of(1),
            0.0F,
            5,
            0.6F,
            UniformInt.of(1, 2),
            0.75F
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_FLOWER_FOREST,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(local13_13_mc8d51f65ee76f34c, 0.2F), new WeightedPlacedFeature(local14_14_mc8d51f65ee76f34c, 0.1F)),
            local29_29_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         MEADOW_TREES,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local15_15_mc8d51f65ee76f34c, 0.5F)), local30_30_mc8d51f65ee76f34c)
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_TAIGA,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local16_16_mc8d51f65ee76f34c, 0.33333334F)), local17_17_mc8d51f65ee76f34c)
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_GROVE,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local18_18_mc8d51f65ee76f34c, 0.33333334F)), local31_31_mc8d51f65ee76f34c)
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_SAVANNA,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local19_19_mc8d51f65ee76f34c, 0.8F)), local28_28_mc8d51f65ee76f34c)
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         BIRCH_TALL,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local20_20_mc8d51f65ee76f34c, 0.5F)), local21_21_mc8d51f65ee76f34c)
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_WINDSWEPT_HILLS,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(local17_17_mc8d51f65ee76f34c, 0.666F), new WeightedPlacedFeature(local12_12_mc8d51f65ee76f34c, 0.1F)),
            local28_28_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_WATER,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local12_12_mc8d51f65ee76f34c, 0.1F)), local28_28_mc8d51f65ee76f34c)
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_BIRCH_AND_OAK,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(local21_21_mc8d51f65ee76f34c, 0.2F), new WeightedPlacedFeature(local22_22_mc8d51f65ee76f34c, 0.1F)),
            local32_32_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_PLAINS,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(PlacementUtils.inlinePlaced(local4_4_mc8d51f65ee76f34c), 0.33333334F)),
            PlacementUtils.inlinePlaced(local5_5_mc8d51f65ee76f34c)
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_SPARSE_JUNGLE,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(local12_12_mc8d51f65ee76f34c, 0.1F), new WeightedPlacedFeature(local23_23_mc8d51f65ee76f34c, 0.5F)),
            local33_33_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_OLD_GROWTH_SPRUCE_TAIGA,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(new WeightedPlacedFeature(local24_24_mc8d51f65ee76f34c, 0.33333334F), new WeightedPlacedFeature(local16_16_mc8d51f65ee76f34c, 0.33333334F)),
            local17_17_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_OLD_GROWTH_PINE_TAIGA,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(
               new WeightedPlacedFeature(local24_24_mc8d51f65ee76f34c, 0.025641026F),
               new WeightedPlacedFeature(local25_25_mc8d51f65ee76f34c, 0.30769232F),
               new WeightedPlacedFeature(local16_16_mc8d51f65ee76f34c, 0.33333334F)
            ),
            local17_17_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         TREES_JUNGLE,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(
               new WeightedPlacedFeature(local12_12_mc8d51f65ee76f34c, 0.1F),
               new WeightedPlacedFeature(local23_23_mc8d51f65ee76f34c, 0.5F),
               new WeightedPlacedFeature(local26_26_mc8d51f65ee76f34c, 0.33333334F)
            ),
            local33_33_mc8d51f65ee76f34c
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         BAMBOO_VEGETATION,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(
            List.of(
               new WeightedPlacedFeature(local12_12_mc8d51f65ee76f34c, 0.05F),
               new WeightedPlacedFeature(local23_23_mc8d51f65ee76f34c, 0.15F),
               new WeightedPlacedFeature(local26_26_mc8d51f65ee76f34c, 0.7F)
            ),
            PlacementUtils.inlinePlaced(local6_6_mc8d51f65ee76f34c)
         )
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         MUSHROOM_ISLAND_VEGETATION,
         Feature.RANDOM_BOOLEAN_SELECTOR,
         new RandomBooleanFeatureConfiguration(PlacementUtils.inlinePlaced(local3_3_mc8d51f65ee76f34c), PlacementUtils.inlinePlaced(local2_2_mc8d51f65ee76f34c))
      );
      FeatureUtils.register(
         arg0_mc8d51f65ee76f34c,
         MANGROVE_VEGETATION,
         Feature.RANDOM_SELECTOR,
         new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(local27_27_mc8d51f65ee76f34c, 0.85F)), local34_34_mc8d51f65ee76f34c)
      );
   }

   private static RandomPatchConfiguration grassPatch(BlockStateProvider arg0_m52846f36e4d5b987, int arg1_m52846f36e4d5b987) {
      return FeatureUtils.simpleRandomPatchConfiguration(
         arg1_m52846f36e4d5b987, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(arg0_m52846f36e4d5b987))
      );
   }
}
