package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ColumnFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DripstoneClusterConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MultifaceGrowthConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.PointedDripstoneConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceSphereConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RootSystemConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SculkPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TwistingVinesConfig;
import net.minecraft.world.level.levelgen.feature.configurations.UnderwaterMagmaConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.BlueIceFeature;
import net.minecraft.world.level.levelgen.feature.CoralTreeFeature;
import net.minecraft.world.level.levelgen.feature.ReplaceBlockFeature;
import net.minecraft.world.level.levelgen.feature.SeaPickleFeature;
import net.minecraft.world.level.levelgen.feature.CoralClawFeature;
import net.minecraft.world.level.levelgen.feature.NetherForestVegetationFeature;
import net.minecraft.world.level.levelgen.feature.FillLayerFeature;
import net.minecraft.world.level.levelgen.feature.IceSpikeFeature;
import net.minecraft.world.level.levelgen.feature.SeagrassFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.GlowstoneFeature;
import net.minecraft.world.level.levelgen.feature.ChorusPlantFeature;
import net.minecraft.world.level.levelgen.feature.NoOpFeature;
import net.minecraft.world.level.levelgen.feature.BonusChestFeature;
import net.minecraft.world.level.levelgen.feature.EndIslandFeature;
import net.minecraft.world.level.levelgen.feature.CoralMushroomFeature;
import net.minecraft.world.level.levelgen.feature.BlockBlobFeature;
import net.minecraft.world.level.levelgen.feature.VinesFeature;
import net.minecraft.world.level.levelgen.feature.SpringFeature;
import net.minecraft.world.level.levelgen.feature.KelpFeature;
import net.minecraft.world.level.levelgen.feature.SnowAndFreezeFeature;

public abstract class Feature<FC extends FeatureConfiguration> {
   public static final Feature<NoneFeatureConfiguration> NO_OP = register("no_op", new net.minecraft.world.level.levelgen.feature.NoOpFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<TreeConfiguration> TREE = register("tree", new TreeFeature(TreeConfiguration.CODEC));
   public static final Feature<RandomPatchConfiguration> FLOWER = register("flower", new RandomPatchFeature(RandomPatchConfiguration.CODEC));
   public static final Feature<RandomPatchConfiguration> NO_BONEMEAL_FLOWER = register(
      "no_bonemeal_flower", new RandomPatchFeature(RandomPatchConfiguration.CODEC)
   );
   public static final Feature<RandomPatchConfiguration> RANDOM_PATCH = register("random_patch", new RandomPatchFeature(RandomPatchConfiguration.CODEC));
   public static final Feature<BlockPileConfiguration> BLOCK_PILE = register("block_pile", new BlockPileFeature(BlockPileConfiguration.CODEC));
   public static final Feature<SpringConfiguration> SPRING = register("spring_feature", new net.minecraft.world.level.levelgen.feature.SpringFeature(SpringConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> CHORUS_PLANT = register("chorus_plant", new net.minecraft.world.level.levelgen.feature.ChorusPlantFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<ReplaceBlockConfiguration> REPLACE_SINGLE_BLOCK = register(
      "replace_single_block", new net.minecraft.world.level.levelgen.feature.ReplaceBlockFeature(ReplaceBlockConfiguration.CODEC)
   );
   public static final Feature<NoneFeatureConfiguration> VOID_START_PLATFORM = register(
      "void_start_platform", new VoidStartPlatformFeature(NoneFeatureConfiguration.CODEC)
   );
   public static final Feature<NoneFeatureConfiguration> DESERT_WELL = register("desert_well", new DesertWellFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<FossilFeatureConfiguration> FOSSIL = register("fossil", new FossilFeature(FossilFeatureConfiguration.CODEC));
   public static final Feature<HugeMushroomFeatureConfiguration> HUGE_RED_MUSHROOM = register(
      "huge_red_mushroom", new HugeRedMushroomFeature(HugeMushroomFeatureConfiguration.CODEC)
   );
   public static final Feature<HugeMushroomFeatureConfiguration> HUGE_BROWN_MUSHROOM = register(
      "huge_brown_mushroom", new HugeBrownMushroomFeature(HugeMushroomFeatureConfiguration.CODEC)
   );
   public static final Feature<NoneFeatureConfiguration> ICE_SPIKE = register("ice_spike", new net.minecraft.world.level.levelgen.feature.IceSpikeFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> GLOWSTONE_BLOB = register("glowstone_blob", new net.minecraft.world.level.levelgen.feature.GlowstoneFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> FREEZE_TOP_LAYER = register("freeze_top_layer", new net.minecraft.world.level.levelgen.feature.SnowAndFreezeFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> VINES = register("vines", new net.minecraft.world.level.levelgen.feature.VinesFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<BlockColumnConfiguration> BLOCK_COLUMN = register("block_column", new BlockColumnFeature(BlockColumnConfiguration.CODEC));
   public static final Feature<VegetationPatchConfiguration> VEGETATION_PATCH = register(
      "vegetation_patch", new VegetationPatchFeature(VegetationPatchConfiguration.CODEC)
   );
   public static final Feature<VegetationPatchConfiguration> WATERLOGGED_VEGETATION_PATCH = register(
      "waterlogged_vegetation_patch", new WaterloggedVegetationPatchFeature(VegetationPatchConfiguration.CODEC)
   );
   public static final Feature<RootSystemConfiguration> ROOT_SYSTEM = register("root_system", new RootSystemFeature(RootSystemConfiguration.CODEC));
   public static final Feature<MultifaceGrowthConfiguration> MULTIFACE_GROWTH = register(
      "multiface_growth", new MultifaceGrowthFeature(MultifaceGrowthConfiguration.CODEC)
   );
   public static final Feature<UnderwaterMagmaConfiguration> UNDERWATER_MAGMA = register(
      "underwater_magma", new UnderwaterMagmaFeature(UnderwaterMagmaConfiguration.CODEC)
   );
   public static final Feature<NoneFeatureConfiguration> MONSTER_ROOM = register("monster_room", new MonsterRoomFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> BLUE_ICE = register("blue_ice", new net.minecraft.world.level.levelgen.feature.BlueIceFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<BlockStateConfiguration> ICEBERG = register("iceberg", new IcebergFeature(BlockStateConfiguration.CODEC));
   public static final Feature<BlockStateConfiguration> FOREST_ROCK = register("forest_rock", new net.minecraft.world.level.levelgen.feature.BlockBlobFeature(BlockStateConfiguration.CODEC));
   public static final Feature<DiskConfiguration> DISK = register("disk", new DiskFeature(DiskConfiguration.CODEC));
   public static final Feature<LakeFeature.Configuration> LAKE = register("lake", new LakeFeature(LakeFeature.Configuration.CODEC));
   public static final Feature<OreConfiguration> ORE = register("ore", new OreFeature(OreConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> END_PLATFORM = register("end_platform", new EndPlatformFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<SpikeConfiguration> END_SPIKE = register("end_spike", new SpikeFeature(SpikeConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> END_ISLAND = register("end_island", new net.minecraft.world.level.levelgen.feature.EndIslandFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<EndGatewayConfiguration> END_GATEWAY = register("end_gateway", new EndGatewayFeature(EndGatewayConfiguration.CODEC));
   public static final net.minecraft.world.level.levelgen.feature.SeagrassFeature SEAGRASS = register("seagrass", new net.minecraft.world.level.levelgen.feature.SeagrassFeature(ProbabilityFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> KELP = register("kelp", new net.minecraft.world.level.levelgen.feature.KelpFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> CORAL_TREE = register("coral_tree", new net.minecraft.world.level.levelgen.feature.CoralTreeFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> CORAL_MUSHROOM = register("coral_mushroom", new net.minecraft.world.level.levelgen.feature.CoralMushroomFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> CORAL_CLAW = register("coral_claw", new net.minecraft.world.level.levelgen.feature.CoralClawFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<CountConfiguration> SEA_PICKLE = register("sea_pickle", new net.minecraft.world.level.levelgen.feature.SeaPickleFeature(CountConfiguration.CODEC));
   public static final Feature<SimpleBlockConfiguration> SIMPLE_BLOCK = register("simple_block", new net.minecraft.world.level.levelgen.feature.SimpleBlockFeature(SimpleBlockConfiguration.CODEC));
   public static final Feature<ProbabilityFeatureConfiguration> BAMBOO = register("bamboo", new BambooFeature(ProbabilityFeatureConfiguration.CODEC));
   public static final Feature<HugeFungusConfiguration> HUGE_FUNGUS = register("huge_fungus", new HugeFungusFeature(HugeFungusConfiguration.CODEC));
   public static final Feature<NetherForestVegetationConfig> NETHER_FOREST_VEGETATION = register(
      "nether_forest_vegetation", new net.minecraft.world.level.levelgen.feature.NetherForestVegetationFeature(NetherForestVegetationConfig.CODEC)
   );
   public static final Feature<NoneFeatureConfiguration> WEEPING_VINES = register("weeping_vines", new WeepingVinesFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<TwistingVinesConfig> TWISTING_VINES = register("twisting_vines", new TwistingVinesFeature(TwistingVinesConfig.CODEC));
   public static final Feature<ColumnFeatureConfiguration> BASALT_COLUMNS = register(
      "basalt_columns", new BasaltColumnsFeature(ColumnFeatureConfiguration.CODEC)
   );
   public static final Feature<DeltaFeatureConfiguration> DELTA_FEATURE = register("delta_feature", new DeltaFeature(DeltaFeatureConfiguration.CODEC));
   public static final Feature<ReplaceSphereConfiguration> REPLACE_BLOBS = register(
      "netherrack_replace_blobs", new ReplaceBlobsFeature(ReplaceSphereConfiguration.CODEC)
   );
   public static final Feature<LayerConfiguration> FILL_LAYER = register("fill_layer", new net.minecraft.world.level.levelgen.feature.FillLayerFeature(LayerConfiguration.CODEC));
   public static final net.minecraft.world.level.levelgen.feature.BonusChestFeature BONUS_CHEST = register("bonus_chest", new net.minecraft.world.level.levelgen.feature.BonusChestFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<NoneFeatureConfiguration> BASALT_PILLAR = register("basalt_pillar", new BasaltPillarFeature(NoneFeatureConfiguration.CODEC));
   public static final Feature<OreConfiguration> SCATTERED_ORE = register("scattered_ore", new ScatteredOreFeature(OreConfiguration.CODEC));
   public static final Feature<RandomFeatureConfiguration> RANDOM_SELECTOR = register(
      "random_selector", new RandomSelectorFeature(RandomFeatureConfiguration.CODEC)
   );
   public static final Feature<SimpleRandomFeatureConfiguration> SIMPLE_RANDOM_SELECTOR = register(
      "simple_random_selector", new SimpleRandomSelectorFeature(SimpleRandomFeatureConfiguration.CODEC)
   );
   public static final Feature<RandomBooleanFeatureConfiguration> RANDOM_BOOLEAN_SELECTOR = register(
      "random_boolean_selector", new RandomBooleanSelectorFeature(RandomBooleanFeatureConfiguration.CODEC)
   );
   public static final Feature<GeodeConfiguration> GEODE = register("geode", new GeodeFeature(GeodeConfiguration.CODEC));
   public static final Feature<DripstoneClusterConfiguration> DRIPSTONE_CLUSTER = register(
      "dripstone_cluster", new DripstoneClusterFeature(DripstoneClusterConfiguration.CODEC)
   );
   public static final Feature<LargeDripstoneConfiguration> LARGE_DRIPSTONE = register(
      "large_dripstone", new LargeDripstoneFeature(LargeDripstoneConfiguration.CODEC)
   );
   public static final Feature<PointedDripstoneConfiguration> POINTED_DRIPSTONE = register(
      "pointed_dripstone", new PointedDripstoneFeature(PointedDripstoneConfiguration.CODEC)
   );
   public static final Feature<SculkPatchConfiguration> SCULK_PATCH = register("sculk_patch", new SculkPatchFeature(SculkPatchConfiguration.CODEC));
   private final MapCodec<ConfiguredFeature<FC, Feature<FC>>> configuredCodec;

   private static <C extends FeatureConfiguration, F extends Feature<C>> F register(String arg0_m90752234f45cefe4, F arg1_m90752234f45cefe4) {
      return Registry.register(BuiltInRegistries.FEATURE, arg0_m90752234f45cefe4, arg1_m90752234f45cefe4);
   }

   public static boolean isAdjacentToAir(Function<BlockPos, BlockState> arg0_mc28607927b75e4a9, BlockPos arg1_mc28607927b75e4a9) {
      return checkNeighbors(arg0_mc28607927b75e4a9, arg1_mc28607927b75e4a9, BlockBehaviour.BlockStateBase::isAir);
   }

   protected void setBlock(LevelWriter arg0_m8383037ec0eea0e2, BlockPos arg1_m8383037ec0eea0e2, BlockState arg2_m8383037ec0eea0e2) {
      arg0_m8383037ec0eea0e2.setBlock(arg1_m8383037ec0eea0e2, arg2_m8383037ec0eea0e2, 3);
   }

   protected void markAboveForPostProcessing(WorldGenLevel arg0_m04229b6c47f111d6, BlockPos arg1_m04229b6c47f111d6) {
      BlockPos.MutableBlockPos local3_1_m04229b6c47f111d6 = arg1_m04229b6c47f111d6.mutable();

      for (int local4_2_m04229b6c47f111d6 = 0; local4_2_m04229b6c47f111d6 < 2; local4_2_m04229b6c47f111d6++) {
         local3_1_m04229b6c47f111d6.move(Direction.UP);
         if (arg0_m04229b6c47f111d6.getBlockState(local3_1_m04229b6c47f111d6).isAir()) {
            return;
         }

         arg0_m04229b6c47f111d6.getChunk(local3_1_m04229b6c47f111d6).markPosForPostprocessing(local3_1_m04229b6c47f111d6);
      }
   }

   public static Predicate<BlockState> isReplaceable(TagKey<Block> arg0_ma175179124a924ce) {
      return arg1_mdddd5b4db483bddb -> !arg1_mdddd5b4db483bddb.is(arg0_ma175179124a924ce);
   }

   public static boolean isGrassOrDirt(LevelSimulatedReader arg0_ma7e1a02903c9bf82, BlockPos arg1_ma7e1a02903c9bf82) {
      return arg0_ma7e1a02903c9bf82.isStateAtPosition(arg1_ma7e1a02903c9bf82, Feature::isDirt);
   }

   protected void safeSetBlock(
      WorldGenLevel arg0_m9c2a43b999b1944f, BlockPos arg1_m9c2a43b999b1944f, BlockState arg2_m9c2a43b999b1944f, Predicate<BlockState> arg3_m9c2a43b999b1944f
   ) {
      if (arg3_m9c2a43b999b1944f.test(arg0_m9c2a43b999b1944f.getBlockState(arg1_m9c2a43b999b1944f))) {
         arg0_m9c2a43b999b1944f.setBlock(arg1_m9c2a43b999b1944f, arg2_m9c2a43b999b1944f, 2);
      }
   }

   public MapCodec<ConfiguredFeature<FC, Feature<FC>>> configuredCodec() {
      return this.configuredCodec;
   }

   protected static boolean isStone(BlockState arg0_m5ad9fcc6782d4534) {
      return arg0_m5ad9fcc6782d4534.is(BlockTags.BASE_STONE_OVERWORLD);
   }

   public Feature(Codec<FC> arg0_m7b00aa3fff9aee46) {
      this.configuredCodec = arg0_m7b00aa3fff9aee46.fieldOf("config")
         .xmap(arg0_mc763275050ef4240 -> new ConfiguredFeature<>(this, (FC)arg0_mc763275050ef4240), ConfiguredFeature::config);
   }

   public abstract boolean place(FeaturePlaceContext<FC> var1);

   public static boolean checkNeighbors(
      Function<BlockPos, BlockState> arg0_mf5af7d607ceb1bbe, BlockPos arg1_mf5af7d607ceb1bbe, Predicate<BlockState> arg2_mf5af7d607ceb1bbe
   ) {
      BlockPos.MutableBlockPos local3_1_mf5af7d607ceb1bbe = new BlockPos.MutableBlockPos();

      for (Direction local7_3_mf5af7d607ceb1bbe : Direction.values()) {
         local3_1_mf5af7d607ceb1bbe.setWithOffset(arg1_mf5af7d607ceb1bbe, local7_3_mf5af7d607ceb1bbe);
         if (arg2_mf5af7d607ceb1bbe.test(arg0_mf5af7d607ceb1bbe.apply(local3_1_mf5af7d607ceb1bbe))) {
            return true;
         }
      }

      return false;
   }

   public static boolean isDirt(BlockState arg0_ma9636dfe7d5b221d) {
      return arg0_ma9636dfe7d5b221d.is(BlockTags.DIRT);
   }

   public boolean place(
      FC arg0_mf4baa7de0012ac9c,
      WorldGenLevel arg1_mf4baa7de0012ac9c,
      ChunkGenerator arg2_mf4baa7de0012ac9c,
      RandomSource arg3_mf4baa7de0012ac9c,
      BlockPos arg4_mf4baa7de0012ac9c
   ) {
      return arg1_mf4baa7de0012ac9c.ensureCanWrite(arg4_mf4baa7de0012ac9c)
         ? this.place(
            new FeaturePlaceContext<>(
               Optional.empty(), arg1_mf4baa7de0012ac9c, arg2_mf4baa7de0012ac9c, arg3_mf4baa7de0012ac9c, arg4_mf4baa7de0012ac9c, arg0_mf4baa7de0012ac9c
            )
         )
         : false;
   }
}
