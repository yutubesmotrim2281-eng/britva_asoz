package net.minecraft.world.level.block;

import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.references.Items;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.WeepingVinesPlantBlock;
import net.minecraft.world.level.block.RootsBlock;
import net.minecraft.world.level.block.TwistingVinesBlock;
import net.minecraft.world.level.block.WeepingVinesBlock;
import net.minecraft.world.level.block.PotatoBlock;
import net.minecraft.world.level.block.CarrotBlock;
import net.minecraft.world.level.block.TwistingVinesPlantBlock;
import net.minecraft.world.level.block.DeadBushBlock;

public class Blocks {
   private static final BlockBehaviour.StatePredicate NOT_CLOSED_SHULKER = (arg0_mc372e3d612b45cb8, arg1_mc372e3d612b45cb8, arg2_mc372e3d612b45cb8) -> arg1_mc372e3d612b45cb8.getBlockEntity(
         arg2_mc372e3d612b45cb8
      ) instanceof ShulkerBoxBlockEntity local3_2_mc372e3d612b45cb8
      ? local3_2_mc372e3d612b45cb8.isClosed()
      : true;
   private static final BlockBehaviour.StatePredicate NOT_EXTENDED_PISTON = (arg0_m1a8d21381fefe7fc, arg1_m1a8d21381fefe7fc, arg2_m1a8d21381fefe7fc) -> !arg0_m1a8d21381fefe7fc.getValue(
      PistonBaseBlock.EXTENDED
   );
   public static final Block AIR = register("air", AirBlock::new, BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().air());
   public static final Block STONE = register(
      "stone",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block GRANITE = register(
      "granite",
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block POLISHED_GRANITE = register(
      "polished_granite",
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block DIORITE = register(
      "diorite",
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block POLISHED_DIORITE = register(
      "polished_diorite",
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block ANDESITE = register(
      "andesite",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block POLISHED_ANDESITE = register(
      "polished_andesite",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block GRASS_BLOCK = register(
      "grass_block", GrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).randomTicks().strength(0.6F).sound(SoundType.GRASS)
   );
   public static final Block DIRT = register("dirt", BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5F).sound(SoundType.GRAVEL));
   public static final Block COARSE_DIRT = register(
      "coarse_dirt", BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5F).sound(SoundType.GRAVEL)
   );
   public static final Block PODZOL = register(
      "podzol", SnowyDirtBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5F).sound(SoundType.GRAVEL)
   );
   public static final Block COBBLESTONE = register(
      "cobblestone",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block OAK_PLANKS = register(
      "oak_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block SPRUCE_PLANKS = register(
      "spruce_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block BIRCH_PLANKS = register(
      "birch_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block JUNGLE_PLANKS = register(
      "jungle_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block ACACIA_PLANKS = register(
      "acacia_planks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block CHERRY_PLANKS = register(
      "cherry_planks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_WHITE)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.CHERRY_WOOD)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_PLANKS = register(
      "dark_oak_planks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BROWN)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_WOOD = register(
      "pale_oak_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block PALE_OAK_PLANKS = register(
      "pale_oak_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block MANGROVE_PLANKS = register(
      "mangrove_planks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_RED)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BAMBOO_PLANKS = register(
      "bamboo_planks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.BAMBOO_WOOD)
         .ignitedByLava()
   );
   public static final Block BAMBOO_MOSAIC = register(
      "bamboo_mosaic",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.BAMBOO_WOOD)
         .ignitedByLava()
   );
   public static final Block OAK_SAPLING = register(
      "oak_sapling",
      arg0_m2fecb82367ab1720 -> new SaplingBlock(TreeGrower.OAK, arg0_m2fecb82367ab1720),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SPRUCE_SAPLING = register(
      "spruce_sapling",
      arg0_m61607e94e9fdea16 -> new SaplingBlock(TreeGrower.SPRUCE, arg0_m61607e94e9fdea16),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BIRCH_SAPLING = register(
      "birch_sapling",
      arg0_m539d1935cf2b0f52 -> new SaplingBlock(TreeGrower.BIRCH, arg0_m539d1935cf2b0f52),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block JUNGLE_SAPLING = register(
      "jungle_sapling",
      arg0_mc8580367a5326c05 -> new SaplingBlock(TreeGrower.JUNGLE, arg0_mc8580367a5326c05),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ACACIA_SAPLING = register(
      "acacia_sapling",
      arg0_mf3599fdac6d8f20c -> new SaplingBlock(TreeGrower.ACACIA, arg0_mf3599fdac6d8f20c),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CHERRY_SAPLING = register(
      "cherry_sapling",
      arg0_m58d5c0cc43f10531 -> new SaplingBlock(TreeGrower.CHERRY, arg0_m58d5c0cc43f10531),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PINK)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CHERRY_SAPLING)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block DARK_OAK_SAPLING = register(
      "dark_oak_sapling",
      arg0_m16dced184d9bae96 -> new SaplingBlock(TreeGrower.DARK_OAK, arg0_m16dced184d9bae96),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PALE_OAK_SAPLING = register(
      "pale_oak_sapling",
      arg0_mfdfe0c40fa30950f -> new SaplingBlock(TreeGrower.PALE_OAK, arg0_mfdfe0c40fa30950f),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.QUARTZ)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block MANGROVE_PROPAGULE = register(
      "mangrove_propagule",
      arg0_mbc97e1dcd660c037 -> new MangrovePropaguleBlock(TreeGrower.MANGROVE, arg0_mbc97e1dcd660c037),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BEDROCK = register(
      "bedrock",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .strength(-1.0F, 3600000.0F)
         .noLootTable()
         .isValidSpawn(Blocks::never)
   );
   public static final Block WATER = register(
      "water",
      arg0_mafc31bb99c459b1f -> new LiquidBlock(Fluids.WATER, arg0_mafc31bb99c459b1f),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WATER)
         .replaceable()
         .noCollission()
         .strength(100.0F)
         .pushReaction(PushReaction.DESTROY)
         .noLootTable()
         .liquid()
         .sound(SoundType.EMPTY)
   );
   public static final Block LAVA = register(
      "lava",
      arg0_me326facfc1533c63 -> new LiquidBlock(Fluids.LAVA, arg0_me326facfc1533c63),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.FIRE)
         .replaceable()
         .noCollission()
         .randomTicks()
         .strength(100.0F)
         .lightLevel(arg0_mc3681c8d6b8e6fe8 -> 15)
         .pushReaction(PushReaction.DESTROY)
         .noLootTable()
         .liquid()
         .sound(SoundType.EMPTY)
   );
   public static final Block SAND = register(
      "sand",
      arg0_m33706f0f5e32034f -> new ColoredFallingBlock(new ColorRGBA(14406560), arg0_m33706f0f5e32034f),
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block SUSPICIOUS_SAND = register(
      "suspicious_sand",
      arg0_mebf6d1fd10b1ac07 -> new BrushableBlock(SAND, SoundEvents.BRUSH_SAND, SoundEvents.BRUSH_SAND, arg0_mebf6d1fd10b1ac07),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SAND)
         .instrument(NoteBlockInstrument.SNARE)
         .strength(0.25F)
         .sound(SoundType.SUSPICIOUS_SAND)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block RED_SAND = register(
      "red_sand",
      arg0_m34affd9f7a266479 -> new ColoredFallingBlock(new ColorRGBA(11098145), arg0_m34affd9f7a266479),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block GRAVEL = register(
      "gravel",
      arg0_mf6e75364f501d1c3 -> new ColoredFallingBlock(new ColorRGBA(-8356741), arg0_mf6e75364f501d1c3),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.SNARE).strength(0.6F).sound(SoundType.GRAVEL)
   );
   public static final Block SUSPICIOUS_GRAVEL = register(
      "suspicious_gravel",
      arg0_maba22d99d2c54a07 -> new BrushableBlock(GRAVEL, SoundEvents.BRUSH_GRAVEL, SoundEvents.BRUSH_GRAVEL, arg0_maba22d99d2c54a07),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.SNARE)
         .strength(0.25F)
         .sound(SoundType.SUSPICIOUS_GRAVEL)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block GOLD_ORE = register(
      "gold_ore",
      arg0_m9d2fb0108760070f -> new DropExperienceBlock(ConstantInt.of(0), arg0_m9d2fb0108760070f),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_GOLD_ORE = register(
      "deepslate_gold_ore",
      arg0_mdfb1b41fd2c2b34b -> new DropExperienceBlock(ConstantInt.of(0), arg0_mdfb1b41fd2c2b34b),
      BlockBehaviour.Properties.ofLegacyCopy(GOLD_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block IRON_ORE = register(
      "iron_ore",
      arg0_m3989d1bc6c912801 -> new DropExperienceBlock(ConstantInt.of(0), arg0_m3989d1bc6c912801),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_IRON_ORE = register(
      "deepslate_iron_ore",
      arg0_m58898e683c0bff5e -> new DropExperienceBlock(ConstantInt.of(0), arg0_m58898e683c0bff5e),
      BlockBehaviour.Properties.ofLegacyCopy(IRON_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block COAL_ORE = register(
      "coal_ore",
      arg0_m29a4292045edbe32 -> new DropExperienceBlock(UniformInt.of(0, 2), arg0_m29a4292045edbe32),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_COAL_ORE = register(
      "deepslate_coal_ore",
      arg0_mfbb9869f8610d22a -> new DropExperienceBlock(UniformInt.of(0, 2), arg0_mfbb9869f8610d22a),
      BlockBehaviour.Properties.ofLegacyCopy(COAL_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block NETHER_GOLD_ORE = register(
      "nether_gold_ore",
      arg0_m9a7aae7edaf7d240 -> new DropExperienceBlock(UniformInt.of(0, 1), arg0_m9a7aae7edaf7d240),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(3.0F, 3.0F)
         .sound(SoundType.NETHER_GOLD_ORE)
   );
   public static final Block OAK_LOG = register("oak_log", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.PODZOL, SoundType.WOOD));
   public static final Block SPRUCE_LOG = register("spruce_log", RotatedPillarBlock::new, logProperties(MapColor.PODZOL, MapColor.COLOR_BROWN, SoundType.WOOD));
   public static final Block BIRCH_LOG = register("birch_log", RotatedPillarBlock::new, logProperties(MapColor.SAND, MapColor.QUARTZ, SoundType.WOOD));
   public static final Block JUNGLE_LOG = register("jungle_log", RotatedPillarBlock::new, logProperties(MapColor.DIRT, MapColor.PODZOL, SoundType.WOOD));
   public static final Block ACACIA_LOG = register("acacia_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_ORANGE, MapColor.STONE, SoundType.WOOD));
   public static final Block CHERRY_LOG = register(
      "cherry_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_GRAY, SoundType.CHERRY_WOOD)
   );
   public static final Block DARK_OAK_LOG = register(
      "dark_oak_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_BROWN, MapColor.COLOR_BROWN, SoundType.WOOD)
   );
   public static final Block PALE_OAK_LOG = register(
      "pale_oak_log", RotatedPillarBlock::new, logProperties(PALE_OAK_PLANKS.defaultMapColor(), PALE_OAK_WOOD.defaultMapColor(), SoundType.WOOD)
   );
   public static final Block MANGROVE_LOG = register(
      "mangrove_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_RED, MapColor.PODZOL, SoundType.WOOD)
   );
   public static final Block MANGROVE_ROOTS = register(
      "mangrove_roots",
      MangroveRootsBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PODZOL)
         .instrument(NoteBlockInstrument.BASS)
         .strength(0.7F)
         .sound(SoundType.MANGROVE_ROOTS)
         .noOcclusion()
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
         .noOcclusion()
         .ignitedByLava()
   );
   public static final Block MUDDY_MANGROVE_ROOTS = register(
      "muddy_mangrove_roots",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.7F).sound(SoundType.MUDDY_MANGROVE_ROOTS)
   );
   public static final Block BAMBOO_BLOCK = register(
      "bamboo_block", RotatedPillarBlock::new, logProperties(MapColor.COLOR_YELLOW, MapColor.PLANT, SoundType.BAMBOO_WOOD)
   );
   public static final Block STRIPPED_SPRUCE_LOG = register(
      "stripped_spruce_log", RotatedPillarBlock::new, logProperties(MapColor.PODZOL, MapColor.PODZOL, SoundType.WOOD)
   );
   public static final Block STRIPPED_BIRCH_LOG = register(
      "stripped_birch_log", RotatedPillarBlock::new, logProperties(MapColor.SAND, MapColor.SAND, SoundType.WOOD)
   );
   public static final Block STRIPPED_JUNGLE_LOG = register(
      "stripped_jungle_log", RotatedPillarBlock::new, logProperties(MapColor.DIRT, MapColor.DIRT, SoundType.WOOD)
   );
   public static final Block STRIPPED_ACACIA_LOG = register(
      "stripped_acacia_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_ORANGE, MapColor.COLOR_ORANGE, SoundType.WOOD)
   );
   public static final Block STRIPPED_CHERRY_LOG = register(
      "stripped_cherry_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_PINK, SoundType.CHERRY_WOOD)
   );
   public static final Block STRIPPED_DARK_OAK_LOG = register(
      "stripped_dark_oak_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_BROWN, MapColor.COLOR_BROWN, SoundType.WOOD)
   );
   public static final Block STRIPPED_PALE_OAK_LOG = register(
      "stripped_pale_oak_log", RotatedPillarBlock::new, logProperties(PALE_OAK_PLANKS.defaultMapColor(), PALE_OAK_PLANKS.defaultMapColor(), SoundType.WOOD)
   );
   public static final Block STRIPPED_OAK_LOG = register(
      "stripped_oak_log", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.WOOD, SoundType.WOOD)
   );
   public static final Block STRIPPED_MANGROVE_LOG = register(
      "stripped_mangrove_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_RED, MapColor.COLOR_RED, SoundType.WOOD)
   );
   public static final Block STRIPPED_BAMBOO_BLOCK = register(
      "stripped_bamboo_block", RotatedPillarBlock::new, logProperties(MapColor.COLOR_YELLOW, MapColor.COLOR_YELLOW, SoundType.BAMBOO_WOOD)
   );
   public static final Block OAK_WOOD = register(
      "oak_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block SPRUCE_WOOD = register(
      "spruce_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block BIRCH_WOOD = register(
      "birch_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block JUNGLE_WOOD = register(
      "jungle_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block ACACIA_WOOD = register(
      "acacia_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block CHERRY_WOOD = register(
      "cherry_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_GRAY)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(SoundType.CHERRY_WOOD)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_WOOD = register(
      "dark_oak_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block MANGROVE_WOOD = register(
      "mangrove_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_OAK_WOOD = register(
      "stripped_oak_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_SPRUCE_WOOD = register(
      "stripped_spruce_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_BIRCH_WOOD = register(
      "stripped_birch_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_JUNGLE_WOOD = register(
      "stripped_jungle_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_ACACIA_WOOD = register(
      "stripped_acacia_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_CHERRY_WOOD = register(
      "stripped_cherry_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_PINK)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(SoundType.CHERRY_WOOD)
         .ignitedByLava()
   );
   public static final Block STRIPPED_DARK_OAK_WOOD = register(
      "stripped_dark_oak_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STRIPPED_PALE_OAK_WOOD = register(
      "stripped_pale_oak_wood",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block STRIPPED_MANGROVE_WOOD = register(
      "stripped_mangrove_wood", RotatedPillarBlock::new, logProperties(MapColor.COLOR_RED, MapColor.COLOR_RED, SoundType.WOOD)
   );
   public static final Block OAK_LEAVES = register("oak_leaves", LeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block SPRUCE_LEAVES = register("spruce_leaves", LeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block BIRCH_LEAVES = register("birch_leaves", LeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block JUNGLE_LEAVES = register("jungle_leaves", LeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block ACACIA_LEAVES = register("acacia_leaves", LeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block CHERRY_LEAVES = register(
      "cherry_leaves",
      arg0_m09935a39ba23d382 -> new ParticleLeavesBlock(10, ParticleTypes.CHERRY_LEAVES, arg0_m09935a39ba23d382),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PINK)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.CHERRY_LEAVES)
         .noOcclusion()
         .isValidSpawn(Blocks::ocelotOrParrot)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block DARK_OAK_LEAVES = register("dark_oak_leaves", LeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block PALE_OAK_LEAVES = register(
      "pale_oak_leaves",
      arg0_m8d13001884b9f73b -> new ParticleLeavesBlock(50, ParticleTypes.PALE_OAK_LEAVES, arg0_m8d13001884b9f73b),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_GREEN)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.GRASS)
         .noOcclusion()
         .isValidSpawn(Blocks::ocelotOrParrot)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block MANGROVE_LEAVES = register("mangrove_leaves", MangroveLeavesBlock::new, leavesProperties(SoundType.GRASS));
   public static final Block AZALEA_LEAVES = register("azalea_leaves", LeavesBlock::new, leavesProperties(SoundType.AZALEA_LEAVES));
   public static final Block FLOWERING_AZALEA_LEAVES = register("flowering_azalea_leaves", LeavesBlock::new, leavesProperties(SoundType.AZALEA_LEAVES));
   public static final Block SPONGE = register(
      "sponge", SpongeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6F).sound(SoundType.SPONGE)
   );
   public static final Block WET_SPONGE = register(
      "wet_sponge", WetSpongeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6F).sound(SoundType.WET_SPONGE)
   );
   public static final Block GLASS = register(
      "glass",
      TransparentBlock::new,
      BlockBehaviour.Properties.of()
         .instrument(NoteBlockInstrument.HAT)
         .strength(0.3F)
         .sound(SoundType.GLASS)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .isRedstoneConductor(Blocks::never)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
   );
   public static final Block LAPIS_ORE = register(
      "lapis_ore",
      arg0_m0143b1d396c40397 -> new DropExperienceBlock(UniformInt.of(2, 5), arg0_m0143b1d396c40397),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_LAPIS_ORE = register(
      "deepslate_lapis_ore",
      arg0_m61e12a2362bfd289 -> new DropExperienceBlock(UniformInt.of(2, 5), arg0_m61e12a2362bfd289),
      BlockBehaviour.Properties.ofLegacyCopy(LAPIS_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block LAPIS_BLOCK = register(
      "lapis_block", BlockBehaviour.Properties.of().mapColor(MapColor.LAPIS).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DISPENSER = register(
      "dispenser",
      DispenserBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5F)
   );
   public static final Block SANDSTONE = register(
      "sandstone", BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block CHISELED_SANDSTONE = register(
      "chiseled_sandstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block CUT_SANDSTONE = register(
      "cut_sandstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block NOTE_BLOCK = register(
      "note_block",
      NoteBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(0.8F).ignitedByLava()
   );
   public static final Block WHITE_BED = registerBed("white_bed", DyeColor.WHITE);
   public static final Block ORANGE_BED = registerBed("orange_bed", DyeColor.ORANGE);
   public static final Block MAGENTA_BED = registerBed("magenta_bed", DyeColor.MAGENTA);
   public static final Block LIGHT_BLUE_BED = registerBed("light_blue_bed", DyeColor.LIGHT_BLUE);
   public static final Block YELLOW_BED = registerBed("yellow_bed", DyeColor.YELLOW);
   public static final Block LIME_BED = registerBed("lime_bed", DyeColor.LIME);
   public static final Block PINK_BED = registerBed("pink_bed", DyeColor.PINK);
   public static final Block GRAY_BED = registerBed("gray_bed", DyeColor.GRAY);
   public static final Block LIGHT_GRAY_BED = registerBed("light_gray_bed", DyeColor.LIGHT_GRAY);
   public static final Block CYAN_BED = registerBed("cyan_bed", DyeColor.CYAN);
   public static final Block PURPLE_BED = registerBed("purple_bed", DyeColor.PURPLE);
   public static final Block BLUE_BED = registerBed("blue_bed", DyeColor.BLUE);
   public static final Block BROWN_BED = registerBed("brown_bed", DyeColor.BROWN);
   public static final Block GREEN_BED = registerBed("green_bed", DyeColor.GREEN);
   public static final Block RED_BED = registerBed("red_bed", DyeColor.RED);
   public static final Block BLACK_BED = registerBed("black_bed", DyeColor.BLACK);
   public static final Block POWERED_RAIL = register(
      "powered_rail", PoweredRailBlock::new, BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.METAL)
   );
   public static final Block DETECTOR_RAIL = register(
      "detector_rail", DetectorRailBlock::new, BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.METAL)
   );
   public static final Block STICKY_PISTON = register(
      "sticky_piston", arg0_ma69e87c994eb4401 -> new PistonBaseBlock(true, arg0_ma69e87c994eb4401), pistonProperties()
   );
   public static final Block COBWEB = register(
      "cobweb",
      WebBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOL)
         .sound(SoundType.COBWEB)
         .forceSolidOn()
         .noCollission()
         .requiresCorrectToolForDrops()
         .strength(4.0F)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SHORT_GRASS = register(
      "short_grass",
      TallGrassBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XYZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block FERN = register(
      "fern",
      TallGrassBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XYZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block DEAD_BUSH = register(
      "dead_bush",
      DeadBushBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SEAGRASS = register(
      "seagrass",
      SeagrassBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WATER)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block TALL_SEAGRASS = register(
      "tall_seagrass",
      TallSeagrassBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WATER)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PISTON = register("piston", arg0_mc1c6380bf8b135fa -> new PistonBaseBlock(false, arg0_mc1c6380bf8b135fa), pistonProperties());
   public static final Block PISTON_HEAD = register(
      "piston_head",
      PistonHeadBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F).noLootTable().pushReaction(PushReaction.BLOCK)
   );
   public static final Block WHITE_WOOL = register(
      "white_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block ORANGE_WOOL = register(
      "orange_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block MAGENTA_WOOL = register(
      "magenta_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_MAGENTA)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block LIGHT_BLUE_WOOL = register(
      "light_blue_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_LIGHT_BLUE)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block YELLOW_WOOL = register(
      "yellow_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block LIME_WOOL = register(
      "lime_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_LIGHT_GREEN)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block PINK_WOOL = register(
      "pink_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block GRAY_WOOL = register(
      "gray_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block LIGHT_GRAY_WOOL = register(
      "light_gray_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_LIGHT_GRAY)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block CYAN_WOOL = register(
      "cyan_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block PURPLE_WOOL = register(
      "purple_wool",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .instrument(NoteBlockInstrument.GUITAR)
         .strength(0.8F)
         .sound(SoundType.WOOL)
         .ignitedByLava()
   );
   public static final Block BLUE_WOOL = register(
      "blue_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block BROWN_WOOL = register(
      "brown_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block GREEN_WOOL = register(
      "green_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block RED_WOOL = register(
      "red_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block BLACK_WOOL = register(
      "black_wool",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.GUITAR).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block MOVING_PISTON = register(
      "moving_piston",
      MovingPistonBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .forceSolidOn()
         .strength(-1.0F)
         .dynamicShape()
         .noLootTable()
         .noOcclusion()
         .isRedstoneConductor(Blocks::never)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block DANDELION = register(
      "dandelion",
      arg0_m2a32b46f241dd255 -> new FlowerBlock(MobEffects.SATURATION, 0.35F, arg0_m2a32b46f241dd255),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block TORCHFLOWER = register(
      "torchflower",
      arg0_mf2109d3931641b41 -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, arg0_mf2109d3931641b41),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block POPPY = register(
      "poppy",
      arg0_m405da26277b493ee -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, arg0_m405da26277b493ee),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BLUE_ORCHID = register(
      "blue_orchid",
      arg0_m0cf29d130b5dda36 -> new FlowerBlock(MobEffects.SATURATION, 0.35F, arg0_m0cf29d130b5dda36),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ALLIUM = register(
      "allium",
      arg0_mce0d191ea097364d -> new FlowerBlock(MobEffects.FIRE_RESISTANCE, 3.0F, arg0_mce0d191ea097364d),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block AZURE_BLUET = register(
      "azure_bluet",
      arg0_m1c97b1dfa8cd75a7 -> new FlowerBlock(MobEffects.BLINDNESS, 11.0F, arg0_m1c97b1dfa8cd75a7),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block RED_TULIP = register(
      "red_tulip",
      arg0_m65d70e388196c657 -> new FlowerBlock(MobEffects.WEAKNESS, 7.0F, arg0_m65d70e388196c657),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ORANGE_TULIP = register(
      "orange_tulip",
      arg0_mee622f29265bd843 -> new FlowerBlock(MobEffects.WEAKNESS, 7.0F, arg0_mee622f29265bd843),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WHITE_TULIP = register(
      "white_tulip",
      arg0_m157c6afa2656b2cb -> new FlowerBlock(MobEffects.WEAKNESS, 7.0F, arg0_m157c6afa2656b2cb),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PINK_TULIP = register(
      "pink_tulip",
      arg0_m5ee2c891bacb5c7c -> new FlowerBlock(MobEffects.WEAKNESS, 7.0F, arg0_m5ee2c891bacb5c7c),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block OXEYE_DAISY = register(
      "oxeye_daisy",
      arg0_mb9f1ea91aa59aed9 -> new FlowerBlock(MobEffects.REGENERATION, 7.0F, arg0_mb9f1ea91aa59aed9),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CORNFLOWER = register(
      "cornflower",
      arg0_m9be71e91e6a8dffd -> new FlowerBlock(MobEffects.JUMP, 5.0F, arg0_m9be71e91e6a8dffd),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WITHER_ROSE = register(
      "wither_rose",
      arg0_me1b4e4f577418557 -> new WitherRoseBlock(MobEffects.WITHER, 7.0F, arg0_me1b4e4f577418557),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block LILY_OF_THE_VALLEY = register(
      "lily_of_the_valley",
      arg0_m0d3f9cdecca0f3b0 -> new FlowerBlock(MobEffects.POISON, 11.0F, arg0_m0d3f9cdecca0f3b0),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BROWN_MUSHROOM = register(
      "brown_mushroom",
      arg0_me404abe109e98493 -> new MushroomBlock(TreeFeatures.HUGE_BROWN_MUSHROOM, arg0_me404abe109e98493),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BROWN)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .lightLevel(arg0_m35c7b093edf4dd06 -> 1)
         .hasPostProcess(Blocks::always)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block RED_MUSHROOM = register(
      "red_mushroom",
      arg0_mb6ba52a4305dc937 -> new MushroomBlock(TreeFeatures.HUGE_RED_MUSHROOM, arg0_mb6ba52a4305dc937),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_RED)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .hasPostProcess(Blocks::always)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block GOLD_BLOCK = register(
      "gold_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.GOLD)
         .instrument(NoteBlockInstrument.BELL)
         .requiresCorrectToolForDrops()
         .strength(3.0F, 6.0F)
         .sound(SoundType.METAL)
   );
   public static final Block IRON_BLOCK = register(
      "iron_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 6.0F)
         .sound(SoundType.METAL)
   );
   public static final Block BRICKS = register(
      "bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block TNT = register(
      "tnt",
      TntBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).instabreak().sound(SoundType.GRASS).ignitedByLava().isRedstoneConductor(Blocks::never)
   );
   public static final Block BOOKSHELF = register(
      "bookshelf",
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(1.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block CHISELED_BOOKSHELF = register(
      "chiseled_bookshelf",
      ChiseledBookShelfBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .instrument(NoteBlockInstrument.BASS)
         .strength(1.5F)
         .sound(SoundType.CHISELED_BOOKSHELF)
         .ignitedByLava()
   );
   public static final Block MOSSY_COBBLESTONE = register(
      "mossy_cobblestone",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block OBSIDIAN = register(
      "obsidian",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(50.0F, 1200.0F)
   );
   public static final Block TORCH = register(
      "torch",
      arg0_m64e846b74a6a4215 -> new TorchBlock(ParticleTypes.FLAME, arg0_m64e846b74a6a4215),
      BlockBehaviour.Properties.of()
         .noCollission()
         .instabreak()
         .lightLevel(arg0_m617b7ef347e7e5db -> 14)
         .sound(SoundType.WOOD)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WALL_TORCH = register(
      "wall_torch",
      arg0_m39bd94d14884fbdc -> new WallTorchBlock(ParticleTypes.FLAME, arg0_m39bd94d14884fbdc),
      wallVariant(TORCH, true).noCollission().instabreak().lightLevel(arg0_m6d146f29818058e0 -> 14).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block FIRE = register(
      "fire",
      FireBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.FIRE)
         .replaceable()
         .noCollission()
         .instabreak()
         .lightLevel(arg0_m4427c6b8b06ec257 -> 15)
         .sound(SoundType.WOOL)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SOUL_FIRE = register(
      "soul_fire",
      SoulFireBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_LIGHT_BLUE)
         .replaceable()
         .noCollission()
         .instabreak()
         .lightLevel(arg0_mdbff0a421e91cc14 -> 10)
         .sound(SoundType.WOOL)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SPAWNER = register(
      "spawner",
      SpawnerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(5.0F)
         .sound(SoundType.SPAWNER)
         .noOcclusion()
   );
   public static final Block CREAKING_HEART = register(
      "creaking_heart",
      CreakingHeartBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(10.0F).sound(SoundType.CREAKING_HEART)
   );
   public static final Block OAK_STAIRS = registerLegacyStair("oak_stairs", OAK_PLANKS);
   public static final Block CHEST = register(
      "chest",
      arg0_m3d87042b759c6afd -> new ChestBlock(() -> BlockEntityType.CHEST, arg0_m3d87042b759c6afd),
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block REDSTONE_WIRE = register(
      "redstone_wire", RedStoneWireBlock::new, BlockBehaviour.Properties.of().noCollission().instabreak().pushReaction(PushReaction.DESTROY)
   );
   public static final Block DIAMOND_ORE = register(
      "diamond_ore",
      arg0_m0058cec7e24bf8ca -> new DropExperienceBlock(UniformInt.of(3, 7), arg0_m0058cec7e24bf8ca),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_DIAMOND_ORE = register(
      "deepslate_diamond_ore",
      arg0_m6062fb3613e3647e -> new DropExperienceBlock(UniformInt.of(3, 7), arg0_m6062fb3613e3647e),
      BlockBehaviour.Properties.ofLegacyCopy(DIAMOND_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block DIAMOND_BLOCK = register(
      "diamond_block", BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL)
   );
   public static final Block CRAFTING_TABLE = register(
      "crafting_table",
      CraftingTableBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block WHEAT = register(
      "wheat",
      CropBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(arg0_m8a04823886ff7ac9 -> arg0_m8a04823886ff7ac9.getValue(CropBlock.AGE) >= 6 ? MapColor.COLOR_YELLOW : MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block FARMLAND = register(
      "farmland",
      FarmBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DIRT)
         .randomTicks()
         .strength(0.6F)
         .sound(SoundType.GRAVEL)
         .isViewBlocking(Blocks::always)
         .isSuffocating(Blocks::always)
   );
   public static final Block FURNACE = register(
      "furnace",
      FurnaceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(3.5F)
         .lightLevel(litBlockEmission(13))
   );
   public static final Block OAK_SIGN = register(
      "oak_sign",
      arg0_m7d44c1b51fce9723 -> new StandingSignBlock(WoodType.OAK, arg0_m7d44c1b51fce9723),
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F).ignitedByLava()
   );
   public static final Block SPRUCE_SIGN = register(
      "spruce_sign",
      arg0_ma14bf77dfeffe353 -> new StandingSignBlock(WoodType.SPRUCE, arg0_ma14bf77dfeffe353),
      BlockBehaviour.Properties.of()
         .mapColor(SPRUCE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BIRCH_SIGN = register(
      "birch_sign",
      arg0_m1c09f565e17d4930 -> new StandingSignBlock(WoodType.BIRCH, arg0_m1c09f565e17d4930),
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F).ignitedByLava()
   );
   public static final Block ACACIA_SIGN = register(
      "acacia_sign",
      arg0_mca6e86b20af758c0 -> new StandingSignBlock(WoodType.ACACIA, arg0_mca6e86b20af758c0),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block CHERRY_SIGN = register(
      "cherry_sign",
      arg0_mf8d7ddc34c7c9403 -> new StandingSignBlock(WoodType.CHERRY, arg0_mf8d7ddc34c7c9403),
      BlockBehaviour.Properties.of()
         .mapColor(CHERRY_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block JUNGLE_SIGN = register(
      "jungle_sign",
      arg0_m99f0db1a577bf8b4 -> new StandingSignBlock(WoodType.JUNGLE, arg0_m99f0db1a577bf8b4),
      BlockBehaviour.Properties.of()
         .mapColor(JUNGLE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_SIGN = register(
      "dark_oak_sign",
      arg0_m87052dd2bd94f611 -> new StandingSignBlock(WoodType.DARK_OAK, arg0_m87052dd2bd94f611),
      BlockBehaviour.Properties.of()
         .mapColor(DARK_OAK_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_SIGN = register(
      "pale_oak_sign",
      arg0_mebd8283ece7aea0e -> new StandingSignBlock(WoodType.PALE_OAK, arg0_mebd8283ece7aea0e),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block MANGROVE_SIGN = register(
      "mangrove_sign",
      arg0_m491242bd2a776c1f -> new StandingSignBlock(WoodType.MANGROVE, arg0_m491242bd2a776c1f),
      BlockBehaviour.Properties.of()
         .mapColor(MANGROVE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BAMBOO_SIGN = register(
      "bamboo_sign",
      arg0_m8172161467e05458 -> new StandingSignBlock(WoodType.BAMBOO, arg0_m8172161467e05458),
      BlockBehaviour.Properties.of()
         .mapColor(BAMBOO_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block OAK_DOOR = register(
      "oak_door",
      arg0_m56a0d605e096229a -> new DoorBlock(BlockSetType.OAK, arg0_m56a0d605e096229a),
      BlockBehaviour.Properties.of()
         .mapColor(OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block LADDER = register(
      "ladder",
      LadderBlock::new,
      BlockBehaviour.Properties.of().forceSolidOff().strength(0.4F).sound(SoundType.LADDER).noOcclusion().pushReaction(PushReaction.DESTROY)
   );
   public static final Block RAIL = register("rail", RailBlock::new, BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.METAL));
   public static final Block COBBLESTONE_STAIRS = registerLegacyStair("cobblestone_stairs", COBBLESTONE);
   public static final Block OAK_WALL_SIGN = register(
      "oak_wall_sign",
      arg0_m04d00138d9825a17 -> new WallSignBlock(WoodType.OAK, arg0_m04d00138d9825a17),
      wallVariant(OAK_SIGN, true).mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F).ignitedByLava()
   );
   public static final Block SPRUCE_WALL_SIGN = register(
      "spruce_wall_sign",
      arg0_m3da84435a5050074 -> new WallSignBlock(WoodType.SPRUCE, arg0_m3da84435a5050074),
      wallVariant(SPRUCE_SIGN, true)
         .mapColor(SPRUCE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BIRCH_WALL_SIGN = register(
      "birch_wall_sign",
      arg0_mbf0dc28517b5bee1 -> new WallSignBlock(WoodType.BIRCH, arg0_mbf0dc28517b5bee1),
      wallVariant(BIRCH_SIGN, true).mapColor(MapColor.SAND).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F).ignitedByLava()
   );
   public static final Block ACACIA_WALL_SIGN = register(
      "acacia_wall_sign",
      arg0_m20cc7682181e26c1 -> new WallSignBlock(WoodType.ACACIA, arg0_m20cc7682181e26c1),
      wallVariant(ACACIA_SIGN, true)
         .mapColor(MapColor.COLOR_ORANGE)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block CHERRY_WALL_SIGN = register(
      "cherry_wall_sign",
      arg0_mb045a01fa5442fce -> new WallSignBlock(WoodType.CHERRY, arg0_mb045a01fa5442fce),
      wallVariant(CHERRY_SIGN, true)
         .mapColor(CHERRY_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block JUNGLE_WALL_SIGN = register(
      "jungle_wall_sign",
      arg0_mdf3e761822d7ad59 -> new WallSignBlock(WoodType.JUNGLE, arg0_mdf3e761822d7ad59),
      wallVariant(JUNGLE_SIGN, true)
         .mapColor(JUNGLE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_WALL_SIGN = register(
      "dark_oak_wall_sign",
      arg0_m21c2e90e691cbb60 -> new WallSignBlock(WoodType.DARK_OAK, arg0_m21c2e90e691cbb60),
      wallVariant(DARK_OAK_SIGN, true)
         .mapColor(DARK_OAK_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_WALL_SIGN = register(
      "pale_oak_wall_sign",
      arg0_m335a105b3dc62d90 -> new WallSignBlock(WoodType.PALE_OAK, arg0_m335a105b3dc62d90),
      wallVariant(PALE_OAK_SIGN, true)
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block MANGROVE_WALL_SIGN = register(
      "mangrove_wall_sign",
      arg0_mcef02345f11c4af5 -> new WallSignBlock(WoodType.MANGROVE, arg0_mcef02345f11c4af5),
      wallVariant(MANGROVE_SIGN, true)
         .mapColor(MANGROVE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BAMBOO_WALL_SIGN = register(
      "bamboo_wall_sign",
      arg0_m1cb19648eb1e92ff -> new WallSignBlock(WoodType.BAMBOO, arg0_m1cb19648eb1e92ff),
      wallVariant(BAMBOO_SIGN, true)
         .mapColor(BAMBOO_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block OAK_HANGING_SIGN = register(
      "oak_hanging_sign",
      arg0_mdeca3d8201506778 -> new CeilingHangingSignBlock(WoodType.OAK, arg0_mdeca3d8201506778),
      BlockBehaviour.Properties.of()
         .mapColor(OAK_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block SPRUCE_HANGING_SIGN = register(
      "spruce_hanging_sign",
      arg0_m8c7a3205b91998be -> new CeilingHangingSignBlock(WoodType.SPRUCE, arg0_m8c7a3205b91998be),
      BlockBehaviour.Properties.of()
         .mapColor(SPRUCE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BIRCH_HANGING_SIGN = register(
      "birch_hanging_sign",
      arg0_m112977f6b4b26f19 -> new CeilingHangingSignBlock(WoodType.BIRCH, arg0_m112977f6b4b26f19),
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F).ignitedByLava()
   );
   public static final Block ACACIA_HANGING_SIGN = register(
      "acacia_hanging_sign",
      arg0_mfb428a43d218646c -> new CeilingHangingSignBlock(WoodType.ACACIA, arg0_mfb428a43d218646c),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block CHERRY_HANGING_SIGN = register(
      "cherry_hanging_sign",
      arg0_m4ffa202a7cd6ef5a -> new CeilingHangingSignBlock(WoodType.CHERRY, arg0_m4ffa202a7cd6ef5a),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_PINK)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block JUNGLE_HANGING_SIGN = register(
      "jungle_hanging_sign",
      arg0_me891bba93927b145 -> new CeilingHangingSignBlock(WoodType.JUNGLE, arg0_me891bba93927b145),
      BlockBehaviour.Properties.of()
         .mapColor(JUNGLE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_HANGING_SIGN = register(
      "dark_oak_hanging_sign",
      arg0_m349a5ea91003b4a2 -> new CeilingHangingSignBlock(WoodType.DARK_OAK, arg0_m349a5ea91003b4a2),
      BlockBehaviour.Properties.of()
         .mapColor(DARK_OAK_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_HANGING_SIGN = register(
      "pale_oak_hanging_sign",
      arg0_m798ce14d73086ba4 -> new CeilingHangingSignBlock(WoodType.PALE_OAK, arg0_m798ce14d73086ba4),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block CRIMSON_HANGING_SIGN = register(
      "crimson_hanging_sign",
      arg0_m009b3a49e4de6910 -> new CeilingHangingSignBlock(WoodType.CRIMSON, arg0_m009b3a49e4de6910),
      BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F)
   );
   public static final Block WARPED_HANGING_SIGN = register(
      "warped_hanging_sign",
      arg0_m5373b31350e84b75 -> new CeilingHangingSignBlock(WoodType.WARPED, arg0_m5373b31350e84b75),
      BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F)
   );
   public static final Block MANGROVE_HANGING_SIGN = register(
      "mangrove_hanging_sign",
      arg0_m399db0953800c2ec -> new CeilingHangingSignBlock(WoodType.MANGROVE, arg0_m399db0953800c2ec),
      BlockBehaviour.Properties.of()
         .mapColor(MANGROVE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BAMBOO_HANGING_SIGN = register(
      "bamboo_hanging_sign",
      arg0_m030523bc7db1ca61 -> new CeilingHangingSignBlock(WoodType.BAMBOO, arg0_m030523bc7db1ca61),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block OAK_WALL_HANGING_SIGN = register(
      "oak_wall_hanging_sign",
      arg0_m494299459b73fc03 -> new WallHangingSignBlock(WoodType.OAK, arg0_m494299459b73fc03),
      wallVariant(OAK_HANGING_SIGN, true)
         .mapColor(OAK_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block SPRUCE_WALL_HANGING_SIGN = register(
      "spruce_wall_hanging_sign",
      arg0_mf3671f90afbc5830 -> new WallHangingSignBlock(WoodType.SPRUCE, arg0_mf3671f90afbc5830),
      wallVariant(SPRUCE_HANGING_SIGN, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block BIRCH_WALL_HANGING_SIGN = register(
      "birch_wall_hanging_sign",
      arg0_m9fbccfa05c6fd06d -> new WallHangingSignBlock(WoodType.BIRCH, arg0_m9fbccfa05c6fd06d),
      wallVariant(BIRCH_HANGING_SIGN, true)
         .mapColor(MapColor.SAND)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block ACACIA_WALL_HANGING_SIGN = register(
      "acacia_wall_hanging_sign",
      arg0_mf84e7e6b7679198a -> new WallHangingSignBlock(WoodType.ACACIA, arg0_mf84e7e6b7679198a),
      wallVariant(ACACIA_HANGING_SIGN, true)
         .mapColor(MapColor.COLOR_ORANGE)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block CHERRY_WALL_HANGING_SIGN = register(
      "cherry_wall_hanging_sign",
      arg0_maad905041dc62bba -> new WallHangingSignBlock(WoodType.CHERRY, arg0_maad905041dc62bba),
      wallVariant(CHERRY_HANGING_SIGN, true)
         .mapColor(MapColor.TERRACOTTA_PINK)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block JUNGLE_WALL_HANGING_SIGN = register(
      "jungle_wall_hanging_sign",
      arg0_m63950b05a6386020 -> new WallHangingSignBlock(WoodType.JUNGLE, arg0_m63950b05a6386020),
      wallVariant(JUNGLE_HANGING_SIGN, true)
         .mapColor(JUNGLE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_WALL_HANGING_SIGN = register(
      "dark_oak_wall_hanging_sign",
      arg0_mb1bf79f2835dffa8 -> new WallHangingSignBlock(WoodType.DARK_OAK, arg0_mb1bf79f2835dffa8),
      wallVariant(DARK_OAK_HANGING_SIGN, true)
         .mapColor(DARK_OAK_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_WALL_HANGING_SIGN = register(
      "pale_oak_wall_hanging_sign",
      arg0_ma0d2dfa43cd80bb4 -> new WallHangingSignBlock(WoodType.PALE_OAK, arg0_ma0d2dfa43cd80bb4),
      wallVariant(PALE_OAK_HANGING_SIGN, true)
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block MANGROVE_WALL_HANGING_SIGN = register(
      "mangrove_wall_hanging_sign",
      arg0_m53f9e736d568301e -> new WallHangingSignBlock(WoodType.MANGROVE, arg0_m53f9e736d568301e),
      wallVariant(MANGROVE_HANGING_SIGN, true)
         .mapColor(MANGROVE_LOG.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block CRIMSON_WALL_HANGING_SIGN = register(
      "crimson_wall_hanging_sign",
      arg0_mab67472a8f7c0422 -> new WallHangingSignBlock(WoodType.CRIMSON, arg0_mab67472a8f7c0422),
      wallVariant(CRIMSON_HANGING_SIGN, true).mapColor(MapColor.CRIMSON_STEM).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F)
   );
   public static final Block WARPED_WALL_HANGING_SIGN = register(
      "warped_wall_hanging_sign",
      arg0_mf78d4dabb45fbcaf -> new WallHangingSignBlock(WoodType.WARPED, arg0_mf78d4dabb45fbcaf),
      wallVariant(WARPED_HANGING_SIGN, true).mapColor(MapColor.WARPED_STEM).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F)
   );
   public static final Block BAMBOO_WALL_HANGING_SIGN = register(
      "bamboo_wall_hanging_sign",
      arg0_mbbd88082f40c45da -> new WallHangingSignBlock(WoodType.BAMBOO, arg0_mbbd88082f40c45da),
      wallVariant(BAMBOO_HANGING_SIGN, true)
         .mapColor(MapColor.COLOR_YELLOW)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .ignitedByLava()
   );
   public static final Block LEVER = register(
      "lever", LeverBlock::new, BlockBehaviour.Properties.of().noCollission().strength(0.5F).sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)
   );
   public static final Block STONE_PRESSURE_PLATE = register(
      "stone_pressure_plate",
      arg0_mcbec8e1e73d3217c -> new PressurePlateBlock(BlockSetType.STONE, arg0_mcbec8e1e73d3217c),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .noCollission()
         .strength(0.5F)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block IRON_DOOR = register(
      "iron_door",
      arg0_m336d089fc4a095ac -> new DoorBlock(BlockSetType.IRON, arg0_m336d089fc4a095ac),
      BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F).noOcclusion().pushReaction(PushReaction.DESTROY)
   );
   public static final Block OAK_PRESSURE_PLATE = register(
      "oak_pressure_plate",
      arg0_m11e780cc95274f5e -> new PressurePlateBlock(BlockSetType.OAK, arg0_m11e780cc95274f5e),
      BlockBehaviour.Properties.of()
         .mapColor(OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SPRUCE_PRESSURE_PLATE = register(
      "spruce_pressure_plate",
      arg0_mf6d596d9354d7e82 -> new PressurePlateBlock(BlockSetType.SPRUCE, arg0_mf6d596d9354d7e82),
      BlockBehaviour.Properties.of()
         .mapColor(SPRUCE_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BIRCH_PRESSURE_PLATE = register(
      "birch_pressure_plate",
      arg0_m1644ca52a21ce784 -> new PressurePlateBlock(BlockSetType.BIRCH, arg0_m1644ca52a21ce784),
      BlockBehaviour.Properties.of()
         .mapColor(BIRCH_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block JUNGLE_PRESSURE_PLATE = register(
      "jungle_pressure_plate",
      arg0_md51b802685763298 -> new PressurePlateBlock(BlockSetType.JUNGLE, arg0_md51b802685763298),
      BlockBehaviour.Properties.of()
         .mapColor(JUNGLE_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ACACIA_PRESSURE_PLATE = register(
      "acacia_pressure_plate",
      arg0_m63eab16f132a581c -> new PressurePlateBlock(BlockSetType.ACACIA, arg0_m63eab16f132a581c),
      BlockBehaviour.Properties.of()
         .mapColor(ACACIA_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CHERRY_PRESSURE_PLATE = register(
      "cherry_pressure_plate",
      arg0_m0e26051bab67c08d -> new PressurePlateBlock(BlockSetType.CHERRY, arg0_m0e26051bab67c08d),
      BlockBehaviour.Properties.of()
         .mapColor(CHERRY_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block DARK_OAK_PRESSURE_PLATE = register(
      "dark_oak_pressure_plate",
      arg0_m92f63c21bdd028e8 -> new PressurePlateBlock(BlockSetType.DARK_OAK, arg0_m92f63c21bdd028e8),
      BlockBehaviour.Properties.of()
         .mapColor(DARK_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PALE_OAK_PRESSURE_PLATE = register(
      "pale_oak_pressure_plate",
      arg0_m0046d90878c81a80 -> new PressurePlateBlock(BlockSetType.PALE_OAK, arg0_m0046d90878c81a80),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block MANGROVE_PRESSURE_PLATE = register(
      "mangrove_pressure_plate",
      arg0_m7553392e1ff346df -> new PressurePlateBlock(BlockSetType.MANGROVE, arg0_m7553392e1ff346df),
      BlockBehaviour.Properties.of()
         .mapColor(MANGROVE_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BAMBOO_PRESSURE_PLATE = register(
      "bamboo_pressure_plate",
      arg0_mf382dc882e7e232c -> new PressurePlateBlock(BlockSetType.BAMBOO, arg0_mf382dc882e7e232c),
      BlockBehaviour.Properties.of()
         .mapColor(BAMBOO_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block REDSTONE_ORE = register(
      "redstone_ore",
      RedStoneOreBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .randomTicks()
         .lightLevel(litBlockEmission(9))
         .strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_REDSTONE_ORE = register(
      "deepslate_redstone_ore",
      RedStoneOreBlock::new,
      BlockBehaviour.Properties.ofLegacyCopy(REDSTONE_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block REDSTONE_TORCH = register(
      "redstone_torch",
      RedstoneTorchBlock::new,
      BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(litBlockEmission(7)).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block REDSTONE_WALL_TORCH = register(
      "redstone_wall_torch",
      RedstoneWallTorchBlock::new,
      wallVariant(REDSTONE_TORCH, true).noCollission().instabreak().lightLevel(litBlockEmission(7)).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block STONE_BUTTON = register(
      "stone_button", arg0_mbe65feac5564d17c -> new ButtonBlock(BlockSetType.STONE, 20, arg0_mbe65feac5564d17c), buttonProperties()
   );
   public static final Block SNOW = register(
      "snow",
      SnowLayerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SNOW)
         .replaceable()
         .forceSolidOff()
         .randomTicks()
         .strength(0.1F)
         .requiresCorrectToolForDrops()
         .sound(SoundType.SNOW)
         .isViewBlocking(
            (arg0_m4e0c2cc55b381138, arg1_m4e0c2cc55b381138, arg2_m4e0c2cc55b381138) -> arg0_m4e0c2cc55b381138.getValue(SnowLayerBlock.LAYERS) >= 8
         )
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ICE = register(
      "ice",
      IceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.ICE)
         .friction(0.98F)
         .randomTicks()
         .strength(0.5F)
         .sound(SoundType.GLASS)
         .noOcclusion()
         .isValidSpawn(
            (arg0_m25be4f57a7de7b0a, arg1_m25be4f57a7de7b0a, arg2_m25be4f57a7de7b0a, arg3_m25be4f57a7de7b0a) -> arg3_m25be4f57a7de7b0a == EntityType.POLAR_BEAR
         )
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block SNOW_BLOCK = register(
      "snow_block", BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).requiresCorrectToolForDrops().strength(0.2F).sound(SoundType.SNOW)
   );
   public static final Block CACTUS = register(
      "cactus",
      CactusBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().strength(0.4F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)
   );
   public static final Block CLAY = register(
      "clay", BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).instrument(NoteBlockInstrument.FLUTE).strength(0.6F).sound(SoundType.GRAVEL)
   );
   public static final Block SUGAR_CANE = register(
      "sugar_cane",
      SugarCaneBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block JUKEBOX = register(
      "jukebox",
      JukeboxBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F, 6.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block OAK_FENCE = register(
      "oak_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block NETHERRACK = register(
      "netherrack",
      NetherrackBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(0.4F)
         .sound(SoundType.NETHERRACK)
   );
   public static final Block SOUL_SAND = register(
      "soul_sand",
      SoulSandBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BROWN)
         .instrument(NoteBlockInstrument.COW_BELL)
         .strength(0.5F)
         .speedFactor(0.4F)
         .sound(SoundType.SOUL_SAND)
         .isValidSpawn(Blocks::always)
         .isRedstoneConductor(Blocks::always)
         .isViewBlocking(Blocks::always)
         .isSuffocating(Blocks::always)
   );
   public static final Block SOUL_SOIL = register(
      "soul_soil", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5F).sound(SoundType.SOUL_SOIL)
   );
   public static final Block BASALT = register(
      "basalt",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
         .sound(SoundType.BASALT)
   );
   public static final Block POLISHED_BASALT = register(
      "polished_basalt",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
         .sound(SoundType.BASALT)
   );
   public static final Block SOUL_TORCH = register(
      "soul_torch",
      arg0_m82a36fec7f2a38df -> new TorchBlock(ParticleTypes.SOUL_FIRE_FLAME, arg0_m82a36fec7f2a38df),
      BlockBehaviour.Properties.of()
         .noCollission()
         .instabreak()
         .lightLevel(arg0_mc82b2bc01161b083 -> 10)
         .sound(SoundType.WOOD)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SOUL_WALL_TORCH = register(
      "soul_wall_torch",
      arg0_mbe7e80450c02bbab -> new WallTorchBlock(ParticleTypes.SOUL_FIRE_FLAME, arg0_mbe7e80450c02bbab),
      wallVariant(SOUL_TORCH, true)
         .noCollission()
         .instabreak()
         .lightLevel(arg0_m57a2b4a09d604f35 -> 10)
         .sound(SoundType.WOOD)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block GLOWSTONE = register(
      "glowstone",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SAND)
         .instrument(NoteBlockInstrument.PLING)
         .strength(0.3F)
         .sound(SoundType.GLASS)
         .lightLevel(arg0_m07cdb6448641a8fa -> 15)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block NETHER_PORTAL = register(
      "nether_portal",
      NetherPortalBlock::new,
      BlockBehaviour.Properties.of()
         .noCollission()
         .randomTicks()
         .strength(-1.0F)
         .sound(SoundType.GLASS)
         .lightLevel(arg0_m6e0ac3593843525a -> 11)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block CARVED_PUMPKIN = register(
      "carved_pumpkin",
      CarvedPumpkinBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .isValidSpawn(Blocks::always)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block JACK_O_LANTERN = register(
      "jack_o_lantern",
      CarvedPumpkinBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .lightLevel(arg0_m86a8e3ce3538255e -> 15)
         .isValidSpawn(Blocks::always)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CAKE = register(
      "cake", CakeBlock::new, BlockBehaviour.Properties.of().forceSolidOn().strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)
   );
   public static final Block REPEATER = register(
      "repeater", RepeaterBlock::new, BlockBehaviour.Properties.of().instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)
   );
   public static final Block WHITE_STAINED_GLASS = registerStainedGlass("white_stained_glass", DyeColor.WHITE);
   public static final Block ORANGE_STAINED_GLASS = registerStainedGlass("orange_stained_glass", DyeColor.ORANGE);
   public static final Block MAGENTA_STAINED_GLASS = registerStainedGlass("magenta_stained_glass", DyeColor.MAGENTA);
   public static final Block LIGHT_BLUE_STAINED_GLASS = registerStainedGlass("light_blue_stained_glass", DyeColor.LIGHT_BLUE);
   public static final Block YELLOW_STAINED_GLASS = registerStainedGlass("yellow_stained_glass", DyeColor.YELLOW);
   public static final Block LIME_STAINED_GLASS = registerStainedGlass("lime_stained_glass", DyeColor.LIME);
   public static final Block PINK_STAINED_GLASS = registerStainedGlass("pink_stained_glass", DyeColor.PINK);
   public static final Block GRAY_STAINED_GLASS = registerStainedGlass("gray_stained_glass", DyeColor.GRAY);
   public static final Block LIGHT_GRAY_STAINED_GLASS = registerStainedGlass("light_gray_stained_glass", DyeColor.LIGHT_GRAY);
   public static final Block CYAN_STAINED_GLASS = registerStainedGlass("cyan_stained_glass", DyeColor.CYAN);
   public static final Block PURPLE_STAINED_GLASS = registerStainedGlass("purple_stained_glass", DyeColor.PURPLE);
   public static final Block BLUE_STAINED_GLASS = registerStainedGlass("blue_stained_glass", DyeColor.BLUE);
   public static final Block BROWN_STAINED_GLASS = registerStainedGlass("brown_stained_glass", DyeColor.BROWN);
   public static final Block GREEN_STAINED_GLASS = registerStainedGlass("green_stained_glass", DyeColor.GREEN);
   public static final Block RED_STAINED_GLASS = registerStainedGlass("red_stained_glass", DyeColor.RED);
   public static final Block BLACK_STAINED_GLASS = registerStainedGlass("black_stained_glass", DyeColor.BLACK);
   public static final Block OAK_TRAPDOOR = register(
      "oak_trapdoor",
      arg0_me2be0157d4ca06f4 -> new TrapDoorBlock(BlockSetType.OAK, arg0_me2be0157d4ca06f4),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block SPRUCE_TRAPDOOR = register(
      "spruce_trapdoor",
      arg0_m10ec3455d58745a5 -> new TrapDoorBlock(BlockSetType.SPRUCE, arg0_m10ec3455d58745a5),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PODZOL)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block BIRCH_TRAPDOOR = register(
      "birch_trapdoor",
      arg0_m4bdd8b4affa61084 -> new TrapDoorBlock(BlockSetType.BIRCH, arg0_m4bdd8b4affa61084),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SAND)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block JUNGLE_TRAPDOOR = register(
      "jungle_trapdoor",
      arg0_mb8209980f27c07b6 -> new TrapDoorBlock(BlockSetType.JUNGLE, arg0_mb8209980f27c07b6),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DIRT)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block ACACIA_TRAPDOOR = register(
      "acacia_trapdoor",
      arg0_mead47a964ef9ff8f -> new TrapDoorBlock(BlockSetType.ACACIA, arg0_mead47a964ef9ff8f),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block CHERRY_TRAPDOOR = register(
      "cherry_trapdoor",
      arg0_mb22f6297e591b7d2 -> new TrapDoorBlock(BlockSetType.CHERRY, arg0_mb22f6297e591b7d2),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_WHITE)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_TRAPDOOR = register(
      "dark_oak_trapdoor",
      arg0_m509a82592de6d5e8 -> new TrapDoorBlock(BlockSetType.DARK_OAK, arg0_m509a82592de6d5e8),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BROWN)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_TRAPDOOR = register(
      "pale_oak_trapdoor",
      arg0_m1c42a032b41bbd1d -> new TrapDoorBlock(BlockSetType.PALE_OAK, arg0_m1c42a032b41bbd1d),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block MANGROVE_TRAPDOOR = register(
      "mangrove_trapdoor",
      arg0_mf3b4797081f67031 -> new TrapDoorBlock(BlockSetType.MANGROVE, arg0_mf3b4797081f67031),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_RED)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block BAMBOO_TRAPDOOR = register(
      "bamboo_trapdoor",
      arg0_m322c3187381707fc -> new TrapDoorBlock(BlockSetType.BAMBOO, arg0_m322c3187381707fc),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .ignitedByLava()
   );
   public static final Block STONE_BRICKS = register(
      "stone_bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block MOSSY_STONE_BRICKS = register(
      "mossy_stone_bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block CRACKED_STONE_BRICKS = register(
      "cracked_stone_bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block CHISELED_STONE_BRICKS = register(
      "chiseled_stone_bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block PACKED_MUD = register("packed_mud", BlockBehaviour.Properties.ofLegacyCopy(DIRT).strength(1.0F, 3.0F).sound(SoundType.PACKED_MUD));
   public static final Block MUD_BRICKS = register(
      "mud_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 3.0F)
         .sound(SoundType.MUD_BRICKS)
   );
   public static final Block INFESTED_STONE = register(
      "infested_stone", arg0_m5bb922b01d70afd5 -> new InfestedBlock(STONE, arg0_m5bb922b01d70afd5), BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
   );
   public static final Block INFESTED_COBBLESTONE = register(
      "infested_cobblestone",
      arg0_m6b6f8ed320931eec -> new InfestedBlock(COBBLESTONE, arg0_m6b6f8ed320931eec),
      BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
   );
   public static final Block INFESTED_STONE_BRICKS = register(
      "infested_stone_bricks",
      arg0_mee8aab3ddc67cbfc -> new InfestedBlock(STONE_BRICKS, arg0_mee8aab3ddc67cbfc),
      BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
   );
   public static final Block INFESTED_MOSSY_STONE_BRICKS = register(
      "infested_mossy_stone_bricks",
      arg0_m3ddd441da151efc6 -> new InfestedBlock(MOSSY_STONE_BRICKS, arg0_m3ddd441da151efc6),
      BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
   );
   public static final Block INFESTED_CRACKED_STONE_BRICKS = register(
      "infested_cracked_stone_bricks",
      arg0_me24c9a56ad91053a -> new InfestedBlock(CRACKED_STONE_BRICKS, arg0_me24c9a56ad91053a),
      BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
   );
   public static final Block INFESTED_CHISELED_STONE_BRICKS = register(
      "infested_chiseled_stone_bricks",
      arg0_m752804e840cbedc5 -> new InfestedBlock(CHISELED_STONE_BRICKS, arg0_m752804e840cbedc5),
      BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
   );
   public static final Block BROWN_MUSHROOM_BLOCK = register(
      "brown_mushroom_block",
      HugeMushroomBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(0.2F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block RED_MUSHROOM_BLOCK = register(
      "red_mushroom_block",
      HugeMushroomBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(0.2F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block MUSHROOM_STEM = register(
      "mushroom_stem",
      HugeMushroomBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).instrument(NoteBlockInstrument.BASS).strength(0.2F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block IRON_BARS = register(
      "iron_bars", IronBarsBlock::new, BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()
   );
   public static final Block CHAIN = register(
      "chain",
      ChainBlock::new,
      BlockBehaviour.Properties.of().forceSolidOn().requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.CHAIN).noOcclusion()
   );
   public static final Block GLASS_PANE = register(
      "glass_pane", IronBarsBlock::new, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block PUMPKIN = register(
      net.minecraft.references.Blocks.PUMPKIN,
      PumpkinBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.DIDGERIDOO)
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block MELON = register(
      net.minecraft.references.Blocks.MELON,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.0F).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block ATTACHED_PUMPKIN_STEM = register(
      net.minecraft.references.Blocks.ATTACHED_PUMPKIN_STEM,
      arg0_m18630fa07e463064 -> new AttachedStemBlock(
         net.minecraft.references.Blocks.PUMPKIN_STEM, net.minecraft.references.Blocks.PUMPKIN, Items.PUMPKIN_SEEDS, arg0_m18630fa07e463064
      ),
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block ATTACHED_MELON_STEM = register(
      net.minecraft.references.Blocks.ATTACHED_MELON_STEM,
      arg0_m7be7bdc81bce406d -> new AttachedStemBlock(
         net.minecraft.references.Blocks.MELON_STEM, net.minecraft.references.Blocks.MELON, Items.MELON_SEEDS, arg0_m7be7bdc81bce406d
      ),
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block PUMPKIN_STEM = register(
      net.minecraft.references.Blocks.PUMPKIN_STEM,
      arg0_m47e89b7f233503c2 -> new StemBlock(
         net.minecraft.references.Blocks.PUMPKIN, net.minecraft.references.Blocks.ATTACHED_PUMPKIN_STEM, Items.PUMPKIN_SEEDS, arg0_m47e89b7f233503c2
      ),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.HARD_CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block MELON_STEM = register(
      net.minecraft.references.Blocks.MELON_STEM,
      arg0_m5e28dc0fdf09ae76 -> new StemBlock(
         net.minecraft.references.Blocks.MELON, net.minecraft.references.Blocks.ATTACHED_MELON_STEM, Items.MELON_SEEDS, arg0_m5e28dc0fdf09ae76
      ),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.HARD_CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block VINE = register(
      "vine",
      VineBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .replaceable()
         .noCollission()
         .randomTicks()
         .strength(0.2F)
         .sound(SoundType.VINE)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block GLOW_LICHEN = register(
      "glow_lichen",
      GlowLichenBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.GLOW_LICHEN)
         .replaceable()
         .noCollission()
         .strength(0.2F)
         .sound(SoundType.GLOW_LICHEN)
         .lightLevel(GlowLichenBlock.emission(7))
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block RESIN_CLUMP = register(
      "resin_clump",
      MultifaceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .replaceable()
         .noCollission()
         .sound(SoundType.RESIN)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block OAK_FENCE_GATE = register(
      "oak_fence_gate",
      arg0_m58a160b645e7a3bc -> new FenceGateBlock(WoodType.OAK, arg0_m58a160b645e7a3bc),
      BlockBehaviour.Properties.of()
         .mapColor(OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block BRICK_STAIRS = registerLegacyStair("brick_stairs", BRICKS);
   public static final Block STONE_BRICK_STAIRS = registerLegacyStair("stone_brick_stairs", STONE_BRICKS);
   public static final Block MUD_BRICK_STAIRS = registerLegacyStair("mud_brick_stairs", MUD_BRICKS);
   public static final Block MYCELIUM = register(
      "mycelium", MyceliumBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).randomTicks().strength(0.6F).sound(SoundType.GRASS)
   );
   public static final Block LILY_PAD = register(
      "lily_pad",
      WaterlilyBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).instabreak().sound(SoundType.LILY_PAD).noOcclusion().pushReaction(PushReaction.DESTROY)
   );
   public static final Block RESIN_BLOCK = register(
      "resin_block", BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.RESIN)
   );
   public static final Block RESIN_BRICKS = register(
      "resin_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .sound(SoundType.RESIN_BRICKS)
         .strength(1.5F, 6.0F)
   );
   public static final Block RESIN_BRICK_STAIRS = registerLegacyStair("resin_brick_stairs", RESIN_BRICKS);
   public static final Block RESIN_BRICK_SLAB = register(
      "resin_brick_slab",
      arg0_m6078ed910347f526 -> new SlabBlock(arg0_m6078ed910347f526),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .sound(SoundType.RESIN_BRICKS)
         .strength(1.5F, 6.0F)
   );
   public static final Block RESIN_BRICK_WALL = register(
      "resin_brick_wall",
      arg0_mcae6e11e653d1628 -> new WallBlock(arg0_mcae6e11e653d1628),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .sound(SoundType.RESIN_BRICKS)
         .strength(1.5F, 6.0F)
   );
   public static final Block CHISELED_RESIN_BRICKS = register(
      "chiseled_resin_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .sound(SoundType.RESIN_BRICKS)
         .strength(1.5F, 6.0F)
   );
   public static final Block NETHER_BRICKS = register(
      "nether_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.NETHER_BRICKS)
   );
   public static final Block NETHER_BRICK_FENCE = register(
      "nether_brick_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.NETHER_BRICKS)
   );
   public static final Block NETHER_BRICK_STAIRS = registerLegacyStair("nether_brick_stairs", NETHER_BRICKS);
   public static final Block NETHER_WART = register(
      "nether_wart",
      NetherWartBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollission().randomTicks().sound(SoundType.NETHER_WART).pushReaction(PushReaction.DESTROY)
   );
   public static final Block ENCHANTING_TABLE = register(
      "enchanting_table",
      EnchantingTableBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_RED)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .lightLevel(arg0_mf352f6e35415da0c -> 7)
         .strength(5.0F, 1200.0F)
   );
   public static final Block BREWING_STAND = register(
      "brewing_stand",
      BrewingStandBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.5F).lightLevel(arg0_m083e91637826ba3c -> 1).noOcclusion()
   );
   public static final Block CAULDRON = register(
      "cauldron", CauldronBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.0F).noOcclusion()
   );
   public static final Block WATER_CAULDRON = register(
      "water_cauldron",
      arg0_m63cb2adb0ef335fe -> new LayeredCauldronBlock(Biome.Precipitation.RAIN, CauldronInteraction.WATER, arg0_m63cb2adb0ef335fe),
      BlockBehaviour.Properties.ofLegacyCopy(CAULDRON)
   );
   public static final Block LAVA_CAULDRON = register(
      "lava_cauldron", LavaCauldronBlock::new, BlockBehaviour.Properties.ofLegacyCopy(CAULDRON).lightLevel(arg0_mef077af8e420590a -> 15)
   );
   public static final Block POWDER_SNOW_CAULDRON = register(
      "powder_snow_cauldron",
      arg0_mdefbcec757cb3538 -> new LayeredCauldronBlock(Biome.Precipitation.SNOW, CauldronInteraction.POWDER_SNOW, arg0_mdefbcec757cb3538),
      BlockBehaviour.Properties.ofLegacyCopy(CAULDRON)
   );
   public static final Block END_PORTAL = register(
      "end_portal",
      EndPortalBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .noCollission()
         .lightLevel(arg0_me00b13acc5869331 -> 15)
         .strength(-1.0F, 3600000.0F)
         .noLootTable()
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block END_PORTAL_FRAME = register(
      "end_portal_frame",
      EndPortalFrameBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GREEN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .sound(SoundType.GLASS)
         .lightLevel(arg0_mf10357b2fee9d3df -> 1)
         .strength(-1.0F, 3600000.0F)
         .noLootTable()
   );
   public static final Block END_STONE = register(
      "end_stone",
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 9.0F)
   );
   public static final Block DRAGON_EGG = register(
      "dragon_egg",
      DragonEggBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .strength(3.0F, 9.0F)
         .lightLevel(arg0_m41f279dfdb4fa7a7 -> 1)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block REDSTONE_LAMP = register(
      "redstone_lamp",
      RedstoneLampBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .lightLevel(litBlockEmission(15))
         .strength(0.3F)
         .sound(SoundType.GLASS)
         .isValidSpawn(Blocks::always)
   );
   public static final Block COCOA = register(
      "cocoa",
      CocoaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .randomTicks()
         .strength(0.2F, 3.0F)
         .sound(SoundType.WOOD)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SANDSTONE_STAIRS = registerLegacyStair("sandstone_stairs", SANDSTONE);
   public static final Block EMERALD_ORE = register(
      "emerald_ore",
      arg0_m927624e6d8583e62 -> new DropExperienceBlock(UniformInt.of(3, 7), arg0_m927624e6d8583e62),
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
   );
   public static final Block DEEPSLATE_EMERALD_ORE = register(
      "deepslate_emerald_ore",
      arg0_mc53030faeb7a30ea -> new DropExperienceBlock(UniformInt.of(3, 7), arg0_mc53030faeb7a30ea),
      BlockBehaviour.Properties.ofLegacyCopy(EMERALD_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block ENDER_CHEST = register(
      "ender_chest",
      EnderChestBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .strength(22.5F, 600.0F)
         .lightLevel(arg0_m4e668ebf252f9b00 -> 7)
   );
   public static final Block TRIPWIRE_HOOK = register(
      "tripwire_hook", TripWireHookBlock::new, BlockBehaviour.Properties.of().noCollission().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
   );
   public static final Block TRIPWIRE = register(
      "tripwire",
      arg0_m1f50defb575aced7 -> new TripWireBlock(TRIPWIRE_HOOK, arg0_m1f50defb575aced7),
      BlockBehaviour.Properties.of().noCollission().pushReaction(PushReaction.DESTROY)
   );
   public static final Block EMERALD_BLOCK = register(
      "emerald_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.EMERALD)
         .instrument(NoteBlockInstrument.BIT)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 6.0F)
         .sound(SoundType.METAL)
   );
   public static final Block SPRUCE_STAIRS = registerLegacyStair("spruce_stairs", SPRUCE_PLANKS);
   public static final Block BIRCH_STAIRS = registerLegacyStair("birch_stairs", BIRCH_PLANKS);
   public static final Block JUNGLE_STAIRS = registerLegacyStair("jungle_stairs", JUNGLE_PLANKS);
   public static final Block COMMAND_BLOCK = register(
      "command_block",
      arg0_mb30cb4f7fa2913df -> new CommandBlock(false, arg0_mb30cb4f7fa2913df),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noLootTable()
   );
   public static final Block BEACON = register(
      "beacon",
      BeaconBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DIAMOND)
         .instrument(NoteBlockInstrument.HAT)
         .strength(3.0F)
         .lightLevel(arg0_m76bbfe978312e10d -> 15)
         .noOcclusion()
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block COBBLESTONE_WALL = register("cobblestone_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(COBBLESTONE).forceSolidOn());
   public static final Block MOSSY_COBBLESTONE_WALL = register(
      "mossy_cobblestone_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(COBBLESTONE).forceSolidOn()
   );
   public static final Block FLOWER_POT = register(
      "flower_pot", arg0_m10c4e5b20eb47a2a -> new FlowerPotBlock(AIR, arg0_m10c4e5b20eb47a2a), flowerPotProperties()
   );
   public static final Block POTTED_TORCHFLOWER = register(
      "potted_torchflower", arg0_m043fb9cec6e3d4b0 -> new FlowerPotBlock(TORCHFLOWER, arg0_m043fb9cec6e3d4b0), flowerPotProperties()
   );
   public static final Block POTTED_OAK_SAPLING = register(
      "potted_oak_sapling", arg0_m277227321f1ada07 -> new FlowerPotBlock(OAK_SAPLING, arg0_m277227321f1ada07), flowerPotProperties()
   );
   public static final Block POTTED_SPRUCE_SAPLING = register(
      "potted_spruce_sapling", arg0_m51cf956e7b3c31ff -> new FlowerPotBlock(SPRUCE_SAPLING, arg0_m51cf956e7b3c31ff), flowerPotProperties()
   );
   public static final Block POTTED_BIRCH_SAPLING = register(
      "potted_birch_sapling", arg0_m7b97e8c7b4dc49e0 -> new FlowerPotBlock(BIRCH_SAPLING, arg0_m7b97e8c7b4dc49e0), flowerPotProperties()
   );
   public static final Block POTTED_JUNGLE_SAPLING = register(
      "potted_jungle_sapling", arg0_ma4316751855143d8 -> new FlowerPotBlock(JUNGLE_SAPLING, arg0_ma4316751855143d8), flowerPotProperties()
   );
   public static final Block POTTED_ACACIA_SAPLING = register(
      "potted_acacia_sapling", arg0_mfe8ca6f8af6a7e8a -> new FlowerPotBlock(ACACIA_SAPLING, arg0_mfe8ca6f8af6a7e8a), flowerPotProperties()
   );
   public static final Block POTTED_CHERRY_SAPLING = register(
      "potted_cherry_sapling", arg0_m015ddd06b66ffa45 -> new FlowerPotBlock(CHERRY_SAPLING, arg0_m015ddd06b66ffa45), flowerPotProperties()
   );
   public static final Block POTTED_DARK_OAK_SAPLING = register(
      "potted_dark_oak_sapling", arg0_m8740131a5a7be03f -> new FlowerPotBlock(DARK_OAK_SAPLING, arg0_m8740131a5a7be03f), flowerPotProperties()
   );
   public static final Block POTTED_PALE_OAK_SAPLING = register(
      "potted_pale_oak_sapling", arg0_md42a14eb1c5bb174 -> new FlowerPotBlock(PALE_OAK_SAPLING, arg0_md42a14eb1c5bb174), flowerPotProperties()
   );
   public static final Block POTTED_MANGROVE_PROPAGULE = register(
      "potted_mangrove_propagule", arg0_m42a7fa03bd7c7f0d -> new FlowerPotBlock(MANGROVE_PROPAGULE, arg0_m42a7fa03bd7c7f0d), flowerPotProperties()
   );
   public static final Block POTTED_FERN = register(
      "potted_fern", arg0_m76baa3013a8eef01 -> new FlowerPotBlock(FERN, arg0_m76baa3013a8eef01), flowerPotProperties()
   );
   public static final Block POTTED_DANDELION = register(
      "potted_dandelion", arg0_mab00e0bf26a85ef1 -> new FlowerPotBlock(DANDELION, arg0_mab00e0bf26a85ef1), flowerPotProperties()
   );
   public static final Block POTTED_POPPY = register(
      "potted_poppy", arg0_md5fde0cd9942ca8f -> new FlowerPotBlock(POPPY, arg0_md5fde0cd9942ca8f), flowerPotProperties()
   );
   public static final Block POTTED_BLUE_ORCHID = register(
      "potted_blue_orchid", arg0_m56166d9c82e723b8 -> new FlowerPotBlock(BLUE_ORCHID, arg0_m56166d9c82e723b8), flowerPotProperties()
   );
   public static final Block POTTED_ALLIUM = register(
      "potted_allium", arg0_me040c1a3cb4f7679 -> new FlowerPotBlock(ALLIUM, arg0_me040c1a3cb4f7679), flowerPotProperties()
   );
   public static final Block POTTED_AZURE_BLUET = register(
      "potted_azure_bluet", arg0_m98cf35861b01419a -> new FlowerPotBlock(AZURE_BLUET, arg0_m98cf35861b01419a), flowerPotProperties()
   );
   public static final Block POTTED_RED_TULIP = register(
      "potted_red_tulip", arg0_mf283dee3fc981508 -> new FlowerPotBlock(RED_TULIP, arg0_mf283dee3fc981508), flowerPotProperties()
   );
   public static final Block POTTED_ORANGE_TULIP = register(
      "potted_orange_tulip", arg0_m08768b834dd47afd -> new FlowerPotBlock(ORANGE_TULIP, arg0_m08768b834dd47afd), flowerPotProperties()
   );
   public static final Block POTTED_WHITE_TULIP = register(
      "potted_white_tulip", arg0_m864d1bed0ada47b7 -> new FlowerPotBlock(WHITE_TULIP, arg0_m864d1bed0ada47b7), flowerPotProperties()
   );
   public static final Block POTTED_PINK_TULIP = register(
      "potted_pink_tulip", arg0_m352d2d380b61848e -> new FlowerPotBlock(PINK_TULIP, arg0_m352d2d380b61848e), flowerPotProperties()
   );
   public static final Block POTTED_OXEYE_DAISY = register(
      "potted_oxeye_daisy", arg0_mb16ccd579dda6102 -> new FlowerPotBlock(OXEYE_DAISY, arg0_mb16ccd579dda6102), flowerPotProperties()
   );
   public static final Block POTTED_CORNFLOWER = register(
      "potted_cornflower", arg0_m98e1fde3fcc4768b -> new FlowerPotBlock(CORNFLOWER, arg0_m98e1fde3fcc4768b), flowerPotProperties()
   );
   public static final Block POTTED_LILY_OF_THE_VALLEY = register(
      "potted_lily_of_the_valley", arg0_m83fe8df8146308b8 -> new FlowerPotBlock(LILY_OF_THE_VALLEY, arg0_m83fe8df8146308b8), flowerPotProperties()
   );
   public static final Block POTTED_WITHER_ROSE = register(
      "potted_wither_rose", arg0_mf4625f60217a5bd7 -> new FlowerPotBlock(WITHER_ROSE, arg0_mf4625f60217a5bd7), flowerPotProperties()
   );
   public static final Block POTTED_RED_MUSHROOM = register(
      "potted_red_mushroom", arg0_m75d661eeaf73930f -> new FlowerPotBlock(RED_MUSHROOM, arg0_m75d661eeaf73930f), flowerPotProperties()
   );
   public static final Block POTTED_BROWN_MUSHROOM = register(
      "potted_brown_mushroom", arg0_m0184e40b9c7d1c05 -> new FlowerPotBlock(BROWN_MUSHROOM, arg0_m0184e40b9c7d1c05), flowerPotProperties()
   );
   public static final Block POTTED_DEAD_BUSH = register(
      "potted_dead_bush", arg0_mb7e41cd9fe05fc49 -> new FlowerPotBlock(DEAD_BUSH, arg0_mb7e41cd9fe05fc49), flowerPotProperties()
   );
   public static final Block POTTED_CACTUS = register(
      "potted_cactus", arg0_mcbe35353a997f00a -> new FlowerPotBlock(CACTUS, arg0_mcbe35353a997f00a), flowerPotProperties()
   );
   public static final Block CARROTS = register(
      "carrots",
      net.minecraft.world.level.block.CarrotBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block POTATOES = register(
      "potatoes",
      net.minecraft.world.level.block.PotatoBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block OAK_BUTTON = register(
      "oak_button", arg0_m108b9807e6300637 -> new ButtonBlock(BlockSetType.OAK, 30, arg0_m108b9807e6300637), buttonProperties()
   );
   public static final Block SPRUCE_BUTTON = register(
      "spruce_button", arg0_md467c26e3c156eef -> new ButtonBlock(BlockSetType.SPRUCE, 30, arg0_md467c26e3c156eef), buttonProperties()
   );
   public static final Block BIRCH_BUTTON = register(
      "birch_button", arg0_m04d5e9f2ed575a6b -> new ButtonBlock(BlockSetType.BIRCH, 30, arg0_m04d5e9f2ed575a6b), buttonProperties()
   );
   public static final Block JUNGLE_BUTTON = register(
      "jungle_button", arg0_m750a4b2e730e2254 -> new ButtonBlock(BlockSetType.JUNGLE, 30, arg0_m750a4b2e730e2254), buttonProperties()
   );
   public static final Block ACACIA_BUTTON = register(
      "acacia_button", arg0_mc6beb5c7922c0365 -> new ButtonBlock(BlockSetType.ACACIA, 30, arg0_mc6beb5c7922c0365), buttonProperties()
   );
   public static final Block CHERRY_BUTTON = register(
      "cherry_button", arg0_me92cbc755314032a -> new ButtonBlock(BlockSetType.CHERRY, 30, arg0_me92cbc755314032a), buttonProperties()
   );
   public static final Block DARK_OAK_BUTTON = register(
      "dark_oak_button", arg0_maa25725775dfea10 -> new ButtonBlock(BlockSetType.DARK_OAK, 30, arg0_maa25725775dfea10), buttonProperties()
   );
   public static final Block PALE_OAK_BUTTON = register(
      "pale_oak_button", arg0_mf25ce02b826c2963 -> new ButtonBlock(BlockSetType.PALE_OAK, 30, arg0_mf25ce02b826c2963), buttonProperties()
   );
   public static final Block MANGROVE_BUTTON = register(
      "mangrove_button", arg0_m39e7eeae57d699e9 -> new ButtonBlock(BlockSetType.MANGROVE, 30, arg0_m39e7eeae57d699e9), buttonProperties()
   );
   public static final Block BAMBOO_BUTTON = register(
      "bamboo_button", arg0_mcf3baaa65dde29d3 -> new ButtonBlock(BlockSetType.BAMBOO, 30, arg0_mcf3baaa65dde29d3), buttonProperties()
   );
   public static final Block SKELETON_SKULL = register(
      "skeleton_skull",
      arg0_m7946f89d8db602da -> new SkullBlock(SkullBlock.Types.SKELETON, arg0_m7946f89d8db602da),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.SKELETON).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block SKELETON_WALL_SKULL = register(
      "skeleton_wall_skull",
      arg0_m76b55d8e7e4a2472 -> new WallSkullBlock(SkullBlock.Types.SKELETON, arg0_m76b55d8e7e4a2472),
      wallVariant(SKELETON_SKULL, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block WITHER_SKELETON_SKULL = register(
      "wither_skeleton_skull",
      WitherSkullBlock::new,
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.WITHER_SKELETON).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block WITHER_SKELETON_WALL_SKULL = register(
      "wither_skeleton_wall_skull", WitherWallSkullBlock::new, wallVariant(WITHER_SKELETON_SKULL, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block ZOMBIE_HEAD = register(
      "zombie_head",
      arg0_m1027afb921ccec54 -> new SkullBlock(SkullBlock.Types.ZOMBIE, arg0_m1027afb921ccec54),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.ZOMBIE).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block ZOMBIE_WALL_HEAD = register(
      "zombie_wall_head",
      arg0_m3c22b65a5c7327d0 -> new WallSkullBlock(SkullBlock.Types.ZOMBIE, arg0_m3c22b65a5c7327d0),
      wallVariant(ZOMBIE_HEAD, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block PLAYER_HEAD = register(
      "player_head",
      PlayerHeadBlock::new,
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block PLAYER_WALL_HEAD = register(
      "player_wall_head", PlayerWallHeadBlock::new, wallVariant(PLAYER_HEAD, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block CREEPER_HEAD = register(
      "creeper_head",
      arg0_mca5cf03783ed04e5 -> new SkullBlock(SkullBlock.Types.CREEPER, arg0_mca5cf03783ed04e5),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CREEPER).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block CREEPER_WALL_HEAD = register(
      "creeper_wall_head",
      arg0_m6d1f4dc1fc687883 -> new WallSkullBlock(SkullBlock.Types.CREEPER, arg0_m6d1f4dc1fc687883),
      wallVariant(CREEPER_HEAD, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block DRAGON_HEAD = register(
      "dragon_head",
      arg0_mbcdb8938a5bd82f7 -> new SkullBlock(SkullBlock.Types.DRAGON, arg0_mbcdb8938a5bd82f7),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.DRAGON).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block DRAGON_WALL_HEAD = register(
      "dragon_wall_head",
      arg0_m3c5ca421e68e1a72 -> new WallSkullBlock(SkullBlock.Types.DRAGON, arg0_m3c5ca421e68e1a72),
      wallVariant(DRAGON_HEAD, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block PIGLIN_HEAD = register(
      "piglin_head",
      arg0_m4ac2d5bf42ab0ae5 -> new SkullBlock(SkullBlock.Types.PIGLIN, arg0_m4ac2d5bf42ab0ae5),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.PIGLIN).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block PIGLIN_WALL_HEAD = register(
      "piglin_wall_head", PiglinWallSkullBlock::new, wallVariant(PIGLIN_HEAD, true).strength(1.0F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block ANVIL = register(
      "anvil",
      AnvilBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 1200.0F)
         .sound(SoundType.ANVIL)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block CHIPPED_ANVIL = register(
      "chipped_anvil",
      AnvilBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 1200.0F)
         .sound(SoundType.ANVIL)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block DAMAGED_ANVIL = register(
      "damaged_anvil",
      AnvilBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 1200.0F)
         .sound(SoundType.ANVIL)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block TRAPPED_CHEST = register(
      "trapped_chest",
      TrappedChestBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block LIGHT_WEIGHTED_PRESSURE_PLATE = register(
      "light_weighted_pressure_plate",
      arg0_m9c6552b1b0599342 -> new WeightedPressurePlateBlock(15, BlockSetType.GOLD, arg0_m9c6552b1b0599342),
      BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOn().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block HEAVY_WEIGHTED_PRESSURE_PLATE = register(
      "heavy_weighted_pressure_plate",
      arg0_ma8d7647d3de2bbe1 -> new WeightedPressurePlateBlock(150, BlockSetType.IRON, arg0_ma8d7647d3de2bbe1),
      BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY)
   );
   public static final Block COMPARATOR = register(
      "comparator", ComparatorBlock::new, BlockBehaviour.Properties.of().instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)
   );
   public static final Block DAYLIGHT_DETECTOR = register(
      "daylight_detector",
      DaylightDetectorBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.2F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block REDSTONE_BLOCK = register(
      "redstone_block",
      PoweredBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.FIRE)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 6.0F)
         .sound(SoundType.METAL)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block NETHER_QUARTZ_ORE = register(
      "nether_quartz_ore",
      arg0_m6fd615784c10661d -> new DropExperienceBlock(UniformInt.of(2, 5), arg0_m6fd615784c10661d),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(3.0F, 3.0F)
         .sound(SoundType.NETHER_ORE)
   );
   public static final Block HOPPER = register(
      "hopper",
      HopperBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 4.8F).sound(SoundType.METAL).noOcclusion()
   );
   public static final Block QUARTZ_BLOCK = register(
      "quartz_block",
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block CHISELED_QUARTZ_BLOCK = register(
      "chiseled_quartz_block",
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block QUARTZ_PILLAR = register(
      "quartz_pillar",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block QUARTZ_STAIRS = registerLegacyStair("quartz_stairs", QUARTZ_BLOCK);
   public static final Block ACTIVATOR_RAIL = register(
      "activator_rail", PoweredRailBlock::new, BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.METAL)
   );
   public static final Block DROPPER = register(
      "dropper",
      DropperBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5F)
   );
   public static final Block WHITE_TERRACOTTA = register(
      "white_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_WHITE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block ORANGE_TERRACOTTA = register(
      "orange_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block MAGENTA_TERRACOTTA = register(
      "magenta_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_MAGENTA)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block LIGHT_BLUE_TERRACOTTA = register(
      "light_blue_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_LIGHT_BLUE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block YELLOW_TERRACOTTA = register(
      "yellow_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_YELLOW)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block LIME_TERRACOTTA = register(
      "lime_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block PINK_TERRACOTTA = register(
      "pink_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_PINK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block GRAY_TERRACOTTA = register(
      "gray_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block LIGHT_GRAY_TERRACOTTA = register(
      "light_gray_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block CYAN_TERRACOTTA = register(
      "cyan_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_CYAN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block PURPLE_TERRACOTTA = register(
      "purple_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_PURPLE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block BLUE_TERRACOTTA = register(
      "blue_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_BLUE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block BROWN_TERRACOTTA = register(
      "brown_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_BROWN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block GREEN_TERRACOTTA = register(
      "green_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_GREEN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block RED_TERRACOTTA = register(
      "red_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_RED)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block BLACK_TERRACOTTA = register(
      "black_terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block WHITE_STAINED_GLASS_PANE = register(
      "white_stained_glass_pane",
      arg0_m8040e9fede9447ae -> new StainedGlassPaneBlock(DyeColor.WHITE, arg0_m8040e9fede9447ae),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block ORANGE_STAINED_GLASS_PANE = register(
      "orange_stained_glass_pane",
      arg0_m0b3f0752808e29f8 -> new StainedGlassPaneBlock(DyeColor.ORANGE, arg0_m0b3f0752808e29f8),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block MAGENTA_STAINED_GLASS_PANE = register(
      "magenta_stained_glass_pane",
      arg0_m677ae92670fdbbd4 -> new StainedGlassPaneBlock(DyeColor.MAGENTA, arg0_m677ae92670fdbbd4),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block LIGHT_BLUE_STAINED_GLASS_PANE = register(
      "light_blue_stained_glass_pane",
      arg0_ma379cdf8bf03ffc1 -> new StainedGlassPaneBlock(DyeColor.LIGHT_BLUE, arg0_ma379cdf8bf03ffc1),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block YELLOW_STAINED_GLASS_PANE = register(
      "yellow_stained_glass_pane",
      arg0_maee385e9e6328a9c -> new StainedGlassPaneBlock(DyeColor.YELLOW, arg0_maee385e9e6328a9c),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block LIME_STAINED_GLASS_PANE = register(
      "lime_stained_glass_pane",
      arg0_m9ed0f0514e16ce0d -> new StainedGlassPaneBlock(DyeColor.LIME, arg0_m9ed0f0514e16ce0d),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block PINK_STAINED_GLASS_PANE = register(
      "pink_stained_glass_pane",
      arg0_m41a471b0e27b3ff9 -> new StainedGlassPaneBlock(DyeColor.PINK, arg0_m41a471b0e27b3ff9),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block GRAY_STAINED_GLASS_PANE = register(
      "gray_stained_glass_pane",
      arg0_mc955663d6edfae43 -> new StainedGlassPaneBlock(DyeColor.GRAY, arg0_mc955663d6edfae43),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block LIGHT_GRAY_STAINED_GLASS_PANE = register(
      "light_gray_stained_glass_pane",
      arg0_m187d0733c5c9d12a -> new StainedGlassPaneBlock(DyeColor.LIGHT_GRAY, arg0_m187d0733c5c9d12a),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block CYAN_STAINED_GLASS_PANE = register(
      "cyan_stained_glass_pane",
      arg0_m400a577a190bb902 -> new StainedGlassPaneBlock(DyeColor.CYAN, arg0_m400a577a190bb902),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block PURPLE_STAINED_GLASS_PANE = register(
      "purple_stained_glass_pane",
      arg0_mff865aa6c120c63f -> new StainedGlassPaneBlock(DyeColor.PURPLE, arg0_mff865aa6c120c63f),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block BLUE_STAINED_GLASS_PANE = register(
      "blue_stained_glass_pane",
      arg0_mfa6e11b3175bab81 -> new StainedGlassPaneBlock(DyeColor.BLUE, arg0_mfa6e11b3175bab81),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block BROWN_STAINED_GLASS_PANE = register(
      "brown_stained_glass_pane",
      arg0_m8867f2265588b64f -> new StainedGlassPaneBlock(DyeColor.BROWN, arg0_m8867f2265588b64f),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block GREEN_STAINED_GLASS_PANE = register(
      "green_stained_glass_pane",
      arg0_m41ef0aaa255c54c6 -> new StainedGlassPaneBlock(DyeColor.GREEN, arg0_m41ef0aaa255c54c6),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block RED_STAINED_GLASS_PANE = register(
      "red_stained_glass_pane",
      arg0_m93458c38cdc3f58d -> new StainedGlassPaneBlock(DyeColor.RED, arg0_m93458c38cdc3f58d),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block BLACK_STAINED_GLASS_PANE = register(
      "black_stained_glass_pane",
      arg0_m53e2fa030765dbc8 -> new StainedGlassPaneBlock(DyeColor.BLACK, arg0_m53e2fa030765dbc8),
      BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()
   );
   public static final Block ACACIA_STAIRS = registerLegacyStair("acacia_stairs", ACACIA_PLANKS);
   public static final Block CHERRY_STAIRS = registerLegacyStair("cherry_stairs", CHERRY_PLANKS);
   public static final Block DARK_OAK_STAIRS = registerLegacyStair("dark_oak_stairs", DARK_OAK_PLANKS);
   public static final Block PALE_OAK_STAIRS = registerLegacyStair("pale_oak_stairs", PALE_OAK_PLANKS);
   public static final Block MANGROVE_STAIRS = registerLegacyStair("mangrove_stairs", MANGROVE_PLANKS);
   public static final Block BAMBOO_STAIRS = registerLegacyStair("bamboo_stairs", BAMBOO_PLANKS);
   public static final Block BAMBOO_MOSAIC_STAIRS = registerLegacyStair("bamboo_mosaic_stairs", BAMBOO_MOSAIC);
   public static final Block SLIME_BLOCK = register(
      "slime_block", SlimeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).friction(0.8F).sound(SoundType.SLIME_BLOCK).noOcclusion()
   );
   public static final Block BARRIER = register(
      "barrier",
      BarrierBlock::new,
      BlockBehaviour.Properties.of()
         .strength(-1.0F, 3600000.8F)
         .mapColor(waterloggedMapColor(MapColor.NONE))
         .noLootTable()
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .noTerrainParticles()
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block LIGHT = register(
      "light",
      LightBlock::new,
      BlockBehaviour.Properties.of()
         .replaceable()
         .strength(-1.0F, 3600000.8F)
         .mapColor(waterloggedMapColor(MapColor.NONE))
         .noLootTable()
         .noOcclusion()
         .lightLevel(LightBlock.LIGHT_EMISSION)
   );
   public static final Block IRON_TRAPDOOR = register(
      "iron_trapdoor",
      arg0_m26cfd0bb7b9cddfc -> new TrapDoorBlock(BlockSetType.IRON, arg0_m26cfd0bb7b9cddfc),
      BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F).noOcclusion().isValidSpawn(Blocks::never)
   );
   public static final Block PRISMARINE = register(
      "prismarine",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block PRISMARINE_BRICKS = register(
      "prismarine_bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block DARK_PRISMARINE = register(
      "dark_prismarine",
      BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block PRISMARINE_STAIRS = registerLegacyStair("prismarine_stairs", PRISMARINE);
   public static final Block PRISMARINE_BRICK_STAIRS = registerLegacyStair("prismarine_brick_stairs", PRISMARINE_BRICKS);
   public static final Block DARK_PRISMARINE_STAIRS = registerLegacyStair("dark_prismarine_stairs", DARK_PRISMARINE);
   public static final Block PRISMARINE_SLAB = register(
      "prismarine_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block PRISMARINE_BRICK_SLAB = register(
      "prismarine_brick_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block DARK_PRISMARINE_SLAB = register(
      "dark_prismarine_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block SEA_LANTERN = register(
      "sea_lantern",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.QUARTZ)
         .instrument(NoteBlockInstrument.HAT)
         .strength(0.3F)
         .sound(SoundType.GLASS)
         .lightLevel(arg0_m2764a1a14ea48831 -> 15)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block HAY_BLOCK = register(
      "hay_block",
      HayBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BANJO).strength(0.5F).sound(SoundType.GRASS)
   );
   public static final Block WHITE_CARPET = register(
      "white_carpet",
      arg0_mb846c95406f0c776 -> new WoolCarpetBlock(DyeColor.WHITE, arg0_mb846c95406f0c776),
      BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block ORANGE_CARPET = register(
      "orange_carpet",
      arg0_m0190feec4c02c66b -> new WoolCarpetBlock(DyeColor.ORANGE, arg0_m0190feec4c02c66b),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block MAGENTA_CARPET = register(
      "magenta_carpet",
      arg0_m23dc277a71cf8e26 -> new WoolCarpetBlock(DyeColor.MAGENTA, arg0_m23dc277a71cf8e26),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block LIGHT_BLUE_CARPET = register(
      "light_blue_carpet",
      arg0_m3bc54d7976bcbce9 -> new WoolCarpetBlock(DyeColor.LIGHT_BLUE, arg0_m3bc54d7976bcbce9),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block YELLOW_CARPET = register(
      "yellow_carpet",
      arg0_m68fd7ba22b85e7b3 -> new WoolCarpetBlock(DyeColor.YELLOW, arg0_m68fd7ba22b85e7b3),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block LIME_CARPET = register(
      "lime_carpet",
      arg0_m36f9c5c9ca1bd2b7 -> new WoolCarpetBlock(DyeColor.LIME, arg0_m36f9c5c9ca1bd2b7),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block PINK_CARPET = register(
      "pink_carpet",
      arg0_mfb73da4d84b3494b -> new WoolCarpetBlock(DyeColor.PINK, arg0_mfb73da4d84b3494b),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block GRAY_CARPET = register(
      "gray_carpet",
      arg0_m5cc20d43985b4699 -> new WoolCarpetBlock(DyeColor.GRAY, arg0_m5cc20d43985b4699),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block LIGHT_GRAY_CARPET = register(
      "light_gray_carpet",
      arg0_m32ece89a134924a1 -> new WoolCarpetBlock(DyeColor.LIGHT_GRAY, arg0_m32ece89a134924a1),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block CYAN_CARPET = register(
      "cyan_carpet",
      arg0_maa5d42dbdb8a4669 -> new WoolCarpetBlock(DyeColor.CYAN, arg0_maa5d42dbdb8a4669),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block PURPLE_CARPET = register(
      "purple_carpet",
      arg0_m26ea1652619a5f42 -> new WoolCarpetBlock(DyeColor.PURPLE, arg0_m26ea1652619a5f42),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block BLUE_CARPET = register(
      "blue_carpet",
      arg0_mf68bd1c83b11b235 -> new WoolCarpetBlock(DyeColor.BLUE, arg0_mf68bd1c83b11b235),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block BROWN_CARPET = register(
      "brown_carpet",
      arg0_me647f5d755b00462 -> new WoolCarpetBlock(DyeColor.BROWN, arg0_me647f5d755b00462),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block GREEN_CARPET = register(
      "green_carpet",
      arg0_ma20bcbaeed681730 -> new WoolCarpetBlock(DyeColor.GREEN, arg0_ma20bcbaeed681730),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block RED_CARPET = register(
      "red_carpet",
      arg0_mb9d83d53afa4ea3f -> new WoolCarpetBlock(DyeColor.RED, arg0_mb9d83d53afa4ea3f),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block BLACK_CARPET = register(
      "black_carpet",
      arg0_m01ccde0e896eb69d -> new WoolCarpetBlock(DyeColor.BLACK, arg0_m01ccde0e896eb69d),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.1F).sound(SoundType.WOOL).ignitedByLava()
   );
   public static final Block TERRACOTTA = register(
      "terracotta",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.25F, 4.2F)
   );
   public static final Block COAL_BLOCK = register(
      "coal_block",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F)
   );
   public static final Block PACKED_ICE = register(
      "packed_ice",
      BlockBehaviour.Properties.of().mapColor(MapColor.ICE).instrument(NoteBlockInstrument.CHIME).friction(0.98F).strength(0.5F).sound(SoundType.GLASS)
   );
   public static final Block SUNFLOWER = register(
      "sunflower",
      TallFlowerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block LILAC = register(
      "lilac",
      TallFlowerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ROSE_BUSH = register(
      "rose_bush",
      TallFlowerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PEONY = register(
      "peony",
      TallFlowerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block TALL_GRASS = register(
      "tall_grass",
      DoublePlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block LARGE_FERN = register(
      "large_fern",
      DoublePlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WHITE_BANNER = register(
      "white_banner",
      arg0_m1534b05a50397fba -> new BannerBlock(DyeColor.WHITE, arg0_m1534b05a50397fba),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block ORANGE_BANNER = register(
      "orange_banner",
      arg0_mdb8b23eba7dca73c -> new BannerBlock(DyeColor.ORANGE, arg0_mdb8b23eba7dca73c),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block MAGENTA_BANNER = register(
      "magenta_banner",
      arg0_m35008e8480e7271a -> new BannerBlock(DyeColor.MAGENTA, arg0_m35008e8480e7271a),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block LIGHT_BLUE_BANNER = register(
      "light_blue_banner",
      arg0_m5f2f9261e3c31e0b -> new BannerBlock(DyeColor.LIGHT_BLUE, arg0_m5f2f9261e3c31e0b),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block YELLOW_BANNER = register(
      "yellow_banner",
      arg0_m369aaf060f160c03 -> new BannerBlock(DyeColor.YELLOW, arg0_m369aaf060f160c03),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block LIME_BANNER = register(
      "lime_banner",
      arg0_mb33a2575aee77937 -> new BannerBlock(DyeColor.LIME, arg0_mb33a2575aee77937),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block PINK_BANNER = register(
      "pink_banner",
      arg0_me7b847ec65f771cb -> new BannerBlock(DyeColor.PINK, arg0_me7b847ec65f771cb),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block GRAY_BANNER = register(
      "gray_banner",
      arg0_m5318f547c32ceda7 -> new BannerBlock(DyeColor.GRAY, arg0_m5318f547c32ceda7),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block LIGHT_GRAY_BANNER = register(
      "light_gray_banner",
      arg0_m96c9899ef776abf6 -> new BannerBlock(DyeColor.LIGHT_GRAY, arg0_m96c9899ef776abf6),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block CYAN_BANNER = register(
      "cyan_banner",
      arg0_m8aced86bdc413b5b -> new BannerBlock(DyeColor.CYAN, arg0_m8aced86bdc413b5b),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block PURPLE_BANNER = register(
      "purple_banner",
      arg0_m510ad348a92857df -> new BannerBlock(DyeColor.PURPLE, arg0_m510ad348a92857df),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BLUE_BANNER = register(
      "blue_banner",
      arg0_m0dd8440f47f3e996 -> new BannerBlock(DyeColor.BLUE, arg0_m0dd8440f47f3e996),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BROWN_BANNER = register(
      "brown_banner",
      arg0_m1b5346ad446087ae -> new BannerBlock(DyeColor.BROWN, arg0_m1b5346ad446087ae),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block GREEN_BANNER = register(
      "green_banner",
      arg0_m65b79a92c55c397a -> new BannerBlock(DyeColor.GREEN, arg0_m65b79a92c55c397a),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block RED_BANNER = register(
      "red_banner",
      arg0_m4da3b560ad5e386a -> new BannerBlock(DyeColor.RED, arg0_m4da3b560ad5e386a),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BLACK_BANNER = register(
      "black_banner",
      arg0_mc81f9dfee21d5ed8 -> new BannerBlock(DyeColor.BLACK, arg0_mc81f9dfee21d5ed8),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block WHITE_WALL_BANNER = register(
      "white_wall_banner",
      arg0_m87f22bc94735ab65 -> new WallBannerBlock(DyeColor.WHITE, arg0_m87f22bc94735ab65),
      wallVariant(WHITE_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block ORANGE_WALL_BANNER = register(
      "orange_wall_banner",
      arg0_md69febc174aa1a26 -> new WallBannerBlock(DyeColor.ORANGE, arg0_md69febc174aa1a26),
      wallVariant(ORANGE_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block MAGENTA_WALL_BANNER = register(
      "magenta_wall_banner",
      arg0_ma39fb4001d328be5 -> new WallBannerBlock(DyeColor.MAGENTA, arg0_ma39fb4001d328be5),
      wallVariant(MAGENTA_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block LIGHT_BLUE_WALL_BANNER = register(
      "light_blue_wall_banner",
      arg0_mf04efdba67bcce0b -> new WallBannerBlock(DyeColor.LIGHT_BLUE, arg0_mf04efdba67bcce0b),
      wallVariant(LIGHT_BLUE_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block YELLOW_WALL_BANNER = register(
      "yellow_wall_banner",
      arg0_m4403eea340cc5605 -> new WallBannerBlock(DyeColor.YELLOW, arg0_m4403eea340cc5605),
      wallVariant(YELLOW_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block LIME_WALL_BANNER = register(
      "lime_wall_banner",
      arg0_m7197e19c04f75e70 -> new WallBannerBlock(DyeColor.LIME, arg0_m7197e19c04f75e70),
      wallVariant(LIME_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block PINK_WALL_BANNER = register(
      "pink_wall_banner",
      arg0_m96795de32fe4951a -> new WallBannerBlock(DyeColor.PINK, arg0_m96795de32fe4951a),
      wallVariant(PINK_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block GRAY_WALL_BANNER = register(
      "gray_wall_banner",
      arg0_m03290b93939169d1 -> new WallBannerBlock(DyeColor.GRAY, arg0_m03290b93939169d1),
      wallVariant(GRAY_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block LIGHT_GRAY_WALL_BANNER = register(
      "light_gray_wall_banner",
      arg0_m5efc71ec9a7434c6 -> new WallBannerBlock(DyeColor.LIGHT_GRAY, arg0_m5efc71ec9a7434c6),
      wallVariant(LIGHT_GRAY_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block CYAN_WALL_BANNER = register(
      "cyan_wall_banner",
      arg0_m507a31d258b0d032 -> new WallBannerBlock(DyeColor.CYAN, arg0_m507a31d258b0d032),
      wallVariant(CYAN_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block PURPLE_WALL_BANNER = register(
      "purple_wall_banner",
      arg0_m2f5f767247d4b9db -> new WallBannerBlock(DyeColor.PURPLE, arg0_m2f5f767247d4b9db),
      wallVariant(PURPLE_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BLUE_WALL_BANNER = register(
      "blue_wall_banner",
      arg0_ma7561586bd214102 -> new WallBannerBlock(DyeColor.BLUE, arg0_ma7561586bd214102),
      wallVariant(BLUE_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BROWN_WALL_BANNER = register(
      "brown_wall_banner",
      arg0_mff59f7936fada572 -> new WallBannerBlock(DyeColor.BROWN, arg0_mff59f7936fada572),
      wallVariant(BROWN_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block GREEN_WALL_BANNER = register(
      "green_wall_banner",
      arg0_mf4d565883220664f -> new WallBannerBlock(DyeColor.GREEN, arg0_mf4d565883220664f),
      wallVariant(GREEN_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block RED_WALL_BANNER = register(
      "red_wall_banner",
      arg0_m3bdf3ec1822092aa -> new WallBannerBlock(DyeColor.RED, arg0_m3bdf3ec1822092aa),
      wallVariant(RED_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BLACK_WALL_BANNER = register(
      "black_wall_banner",
      arg0_ma203a0826457c206 -> new WallBannerBlock(DyeColor.BLACK, arg0_ma203a0826457c206),
      wallVariant(BLACK_BANNER, true)
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block RED_SANDSTONE = register(
      "red_sandstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block CHISELED_RED_SANDSTONE = register(
      "chiseled_red_sandstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block CUT_RED_SANDSTONE = register(
      "cut_red_sandstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F)
   );
   public static final Block RED_SANDSTONE_STAIRS = registerLegacyStair("red_sandstone_stairs", RED_SANDSTONE);
   public static final Block OAK_SLAB = register(
      "oak_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block SPRUCE_SLAB = register(
      "spruce_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block BIRCH_SLAB = register(
      "birch_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block JUNGLE_SLAB = register(
      "jungle_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block ACACIA_SLAB = register(
      "acacia_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block CHERRY_SLAB = register(
      "cherry_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_WHITE)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.CHERRY_WOOD)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_SLAB = register(
      "dark_oak_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BROWN)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_SLAB = register(
      "pale_oak_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block MANGROVE_SLAB = register(
      "mangrove_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_RED)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.WOOD)
         .ignitedByLava()
   );
   public static final Block BAMBOO_SLAB = register(
      "bamboo_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.BAMBOO_WOOD)
         .ignitedByLava()
   );
   public static final Block BAMBOO_MOSAIC_SLAB = register(
      "bamboo_mosaic_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.BAMBOO_WOOD)
         .ignitedByLava()
   );
   public static final Block STONE_SLAB = register(
      "stone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block SMOOTH_STONE_SLAB = register(
      "smooth_stone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block SANDSTONE_SLAB = register(
      "sandstone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block CUT_SANDSTONE_SLAB = register(
      "cut_sandstone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block PETRIFIED_OAK_SLAB = register(
      "petrified_oak_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block COBBLESTONE_SLAB = register(
      "cobblestone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block BRICK_SLAB = register(
      "brick_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block STONE_BRICK_SLAB = register(
      "stone_brick_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block MUD_BRICK_SLAB = register(
      "mud_brick_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 3.0F)
         .sound(SoundType.MUD_BRICKS)
   );
   public static final Block NETHER_BRICK_SLAB = register(
      "nether_brick_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.NETHER_BRICKS)
   );
   public static final Block QUARTZ_SLAB = register(
      "quartz_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block RED_SANDSTONE_SLAB = register(
      "red_sandstone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
   );
   public static final Block CUT_RED_SANDSTONE_SLAB = register(
      "cut_red_sandstone_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
   );
   public static final Block PURPUR_SLAB = register(
      "purpur_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_MAGENTA)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
   );
   public static final Block SMOOTH_STONE = register(
      "smooth_stone",
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block SMOOTH_SANDSTONE = register(
      "smooth_sandstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block SMOOTH_QUARTZ = register(
      "smooth_quartz",
      BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
   );
   public static final Block SMOOTH_RED_SANDSTONE = register(
      "smooth_red_sandstone",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
   );
   public static final Block SPRUCE_FENCE_GATE = register(
      "spruce_fence_gate",
      arg0_m023a82211be53cc1 -> new FenceGateBlock(WoodType.SPRUCE, arg0_m023a82211be53cc1),
      BlockBehaviour.Properties.of()
         .mapColor(SPRUCE_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block BIRCH_FENCE_GATE = register(
      "birch_fence_gate",
      arg0_m516731ca02d2402a -> new FenceGateBlock(WoodType.BIRCH, arg0_m516731ca02d2402a),
      BlockBehaviour.Properties.of()
         .mapColor(BIRCH_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block JUNGLE_FENCE_GATE = register(
      "jungle_fence_gate",
      arg0_mbbf884d52b9423ba -> new FenceGateBlock(WoodType.JUNGLE, arg0_mbbf884d52b9423ba),
      BlockBehaviour.Properties.of()
         .mapColor(JUNGLE_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block ACACIA_FENCE_GATE = register(
      "acacia_fence_gate",
      arg0_m75b9fa0d6d58f9dc -> new FenceGateBlock(WoodType.ACACIA, arg0_m75b9fa0d6d58f9dc),
      BlockBehaviour.Properties.of()
         .mapColor(ACACIA_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block CHERRY_FENCE_GATE = register(
      "cherry_fence_gate",
      arg0_mb810e7cb2cc8682a -> new FenceGateBlock(WoodType.CHERRY, arg0_mb810e7cb2cc8682a),
      BlockBehaviour.Properties.of()
         .mapColor(CHERRY_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block DARK_OAK_FENCE_GATE = register(
      "dark_oak_fence_gate",
      arg0_md198a791dcbdd08d -> new FenceGateBlock(WoodType.DARK_OAK, arg0_md198a791dcbdd08d),
      BlockBehaviour.Properties.of()
         .mapColor(DARK_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block PALE_OAK_FENCE_GATE = register(
      "pale_oak_fence_gate",
      arg0_m799cbad360b0255d -> new FenceGateBlock(WoodType.PALE_OAK, arg0_m799cbad360b0255d),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block MANGROVE_FENCE_GATE = register(
      "mangrove_fence_gate",
      arg0_m0ed3cdd8a1cc1187 -> new FenceGateBlock(WoodType.MANGROVE, arg0_m0ed3cdd8a1cc1187),
      BlockBehaviour.Properties.of()
         .mapColor(MANGROVE_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block BAMBOO_FENCE_GATE = register(
      "bamboo_fence_gate",
      arg0_m1ba947cc575c0688 -> new FenceGateBlock(WoodType.BAMBOO, arg0_m1ba947cc575c0688),
      BlockBehaviour.Properties.of()
         .mapColor(BAMBOO_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
   );
   public static final Block SPRUCE_FENCE = register(
      "spruce_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(SPRUCE_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block BIRCH_FENCE = register(
      "birch_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(BIRCH_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block JUNGLE_FENCE = register(
      "jungle_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(JUNGLE_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block ACACIA_FENCE = register(
      "acacia_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(ACACIA_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block CHERRY_FENCE = register(
      "cherry_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(CHERRY_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.CHERRY_WOOD)
   );
   public static final Block DARK_OAK_FENCE = register(
      "dark_oak_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DARK_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block PALE_OAK_FENCE = register(
      "pale_oak_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block MANGROVE_FENCE = register(
      "mangrove_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MANGROVE_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .ignitedByLava()
         .sound(SoundType.WOOD)
   );
   public static final Block BAMBOO_FENCE = register(
      "bamboo_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(BAMBOO_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.BAMBOO_WOOD)
         .ignitedByLava()
   );
   public static final Block SPRUCE_DOOR = register(
      "spruce_door",
      arg0_meda2535c384800a2 -> new DoorBlock(BlockSetType.SPRUCE, arg0_meda2535c384800a2),
      BlockBehaviour.Properties.of()
         .mapColor(SPRUCE_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BIRCH_DOOR = register(
      "birch_door",
      arg0_mc8d59310f72e3124 -> new DoorBlock(BlockSetType.BIRCH, arg0_mc8d59310f72e3124),
      BlockBehaviour.Properties.of()
         .mapColor(BIRCH_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block JUNGLE_DOOR = register(
      "jungle_door",
      arg0_m8d8b98e3a5c9ebfe -> new DoorBlock(BlockSetType.JUNGLE, arg0_m8d8b98e3a5c9ebfe),
      BlockBehaviour.Properties.of()
         .mapColor(JUNGLE_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ACACIA_DOOR = register(
      "acacia_door",
      arg0_m090dec579c45b2ea -> new DoorBlock(BlockSetType.ACACIA, arg0_m090dec579c45b2ea),
      BlockBehaviour.Properties.of()
         .mapColor(ACACIA_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CHERRY_DOOR = register(
      "cherry_door",
      arg0_ma34f0788541b5e58 -> new DoorBlock(BlockSetType.CHERRY, arg0_ma34f0788541b5e58),
      BlockBehaviour.Properties.of()
         .mapColor(CHERRY_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block DARK_OAK_DOOR = register(
      "dark_oak_door",
      arg0_m84b3b77b75ec7d7d -> new DoorBlock(BlockSetType.DARK_OAK, arg0_m84b3b77b75ec7d7d),
      BlockBehaviour.Properties.of()
         .mapColor(DARK_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PALE_OAK_DOOR = register(
      "pale_oak_door",
      arg0_m357b9fcf799e78a2 -> new DoorBlock(BlockSetType.PALE_OAK, arg0_m357b9fcf799e78a2),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block MANGROVE_DOOR = register(
      "mangrove_door",
      arg0_mc51d45028ac00569 -> new DoorBlock(BlockSetType.MANGROVE, arg0_mc51d45028ac00569),
      BlockBehaviour.Properties.of()
         .mapColor(MANGROVE_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BAMBOO_DOOR = register(
      "bamboo_door",
      arg0_mbdf3d72c3a70632a -> new DoorBlock(BlockSetType.BAMBOO, arg0_mbdf3d72c3a70632a),
      BlockBehaviour.Properties.of()
         .mapColor(BAMBOO_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block END_ROD = register(
      "end_rod",
      EndRodBlock::new,
      BlockBehaviour.Properties.of().forceSolidOff().instabreak().lightLevel(arg0_m6fe0d1c642649e6f -> 14).sound(SoundType.WOOD).noOcclusion()
   );
   public static final Block CHORUS_PLANT = register(
      "chorus_plant",
      ChorusPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .forceSolidOff()
         .strength(0.4F)
         .sound(SoundType.WOOD)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CHORUS_FLOWER = register(
      "chorus_flower",
      arg0_ma2378b6e961e51d3 -> new ChorusFlowerBlock(CHORUS_PLANT, arg0_ma2378b6e961e51d3),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .forceSolidOff()
         .randomTicks()
         .strength(0.4F)
         .sound(SoundType.WOOD)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block PURPUR_BLOCK = register(
      "purpur_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_MAGENTA)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block PURPUR_PILLAR = register(
      "purpur_pillar",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_MAGENTA)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block PURPUR_STAIRS = registerLegacyStair("purpur_stairs", PURPUR_BLOCK);
   public static final Block END_STONE_BRICKS = register(
      "end_stone_bricks",
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 9.0F)
   );
   public static final Block TORCHFLOWER_CROP = register(
      "torchflower_crop",
      TorchflowerCropBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PITCHER_CROP = register(
      "pitcher_crop",
      PitcherCropBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PITCHER_PLANT = register(
      "pitcher_plant",
      DoublePlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.CROP)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BEETROOTS = register(
      "beetroots",
      BeetrootBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.CROP)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block DIRT_PATH = register(
      "dirt_path",
      DirtPathBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DIRT)
         .strength(0.65F)
         .sound(SoundType.GRASS)
         .isViewBlocking(Blocks::always)
         .isSuffocating(Blocks::always)
   );
   public static final Block END_GATEWAY = register(
      "end_gateway",
      EndGatewayBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .noCollission()
         .lightLevel(arg0_m30fe815372cf4cb8 -> 15)
         .strength(-1.0F, 3600000.0F)
         .noLootTable()
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block REPEATING_COMMAND_BLOCK = register(
      "repeating_command_block",
      arg0_m5f185a0b00bff7d9 -> new CommandBlock(false, arg0_m5f185a0b00bff7d9),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noLootTable()
   );
   public static final Block CHAIN_COMMAND_BLOCK = register(
      "chain_command_block",
      arg0_m7b1cbf6a1720d4d3 -> new CommandBlock(true, arg0_m7b1cbf6a1720d4d3),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noLootTable()
   );
   public static final Block FROSTED_ICE = register(
      "frosted_ice",
      FrostedIceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.ICE)
         .friction(0.98F)
         .strength(0.5F)
         .sound(SoundType.GLASS)
         .noOcclusion()
         .isValidSpawn(
            (arg0_m5b5afbbf09e750a1, arg1_m5b5afbbf09e750a1, arg2_m5b5afbbf09e750a1, arg3_m5b5afbbf09e750a1) -> arg3_m5b5afbbf09e750a1 == EntityType.POLAR_BEAR
         )
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block MAGMA_BLOCK = register(
      "magma_block",
      MagmaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .lightLevel(arg0_m0b9bcdd1cb5e5dc4 -> 3)
         .strength(0.5F)
         .isValidSpawn((arg0_m7e9fcb80ad7a0388, arg1_m7e9fcb80ad7a0388, arg2_m7e9fcb80ad7a0388, arg3_m7e9fcb80ad7a0388) -> arg3_m7e9fcb80ad7a0388.fireImmune())
         .hasPostProcess(Blocks::always)
         .emissiveRendering(Blocks::always)
   );
   public static final Block NETHER_WART_BLOCK = register(
      "nether_wart_block", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0F).sound(SoundType.WART_BLOCK)
   );
   public static final Block RED_NETHER_BRICKS = register(
      "red_nether_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.NETHER_BRICKS)
   );
   public static final Block BONE_BLOCK = register(
      "bone_block",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SAND)
         .instrument(NoteBlockInstrument.XYLOPHONE)
         .requiresCorrectToolForDrops()
         .strength(2.0F)
         .sound(SoundType.BONE_BLOCK)
   );
   public static final Block STRUCTURE_VOID = register(
      "structure_void",
      StructureVoidBlock::new,
      BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().noTerrainParticles().pushReaction(PushReaction.DESTROY)
   );
   public static final Block OBSERVER = register(
      "observer",
      ObserverBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .strength(3.0F)
         .requiresCorrectToolForDrops()
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block SHULKER_BOX = register(
      "shulker_box", arg0_m3b69251d4d96e561 -> new ShulkerBoxBlock(null, arg0_m3b69251d4d96e561), shulkerBoxProperties(MapColor.COLOR_PURPLE)
   );
   public static final Block WHITE_SHULKER_BOX = register(
      "white_shulker_box", arg0_m5a930a8ff6a5f91f -> new ShulkerBoxBlock(DyeColor.WHITE, arg0_m5a930a8ff6a5f91f), shulkerBoxProperties(MapColor.SNOW)
   );
   public static final Block ORANGE_SHULKER_BOX = register(
      "orange_shulker_box", arg0_m65b2ea8648d21b51 -> new ShulkerBoxBlock(DyeColor.ORANGE, arg0_m65b2ea8648d21b51), shulkerBoxProperties(MapColor.COLOR_ORANGE)
   );
   public static final Block MAGENTA_SHULKER_BOX = register(
      "magenta_shulker_box",
      arg0_m224e097489863879 -> new ShulkerBoxBlock(DyeColor.MAGENTA, arg0_m224e097489863879),
      shulkerBoxProperties(MapColor.COLOR_MAGENTA)
   );
   public static final Block LIGHT_BLUE_SHULKER_BOX = register(
      "light_blue_shulker_box",
      arg0_m98305ac2ccaf0892 -> new ShulkerBoxBlock(DyeColor.LIGHT_BLUE, arg0_m98305ac2ccaf0892),
      shulkerBoxProperties(MapColor.COLOR_LIGHT_BLUE)
   );
   public static final Block YELLOW_SHULKER_BOX = register(
      "yellow_shulker_box", arg0_m63564f333bba689c -> new ShulkerBoxBlock(DyeColor.YELLOW, arg0_m63564f333bba689c), shulkerBoxProperties(MapColor.COLOR_YELLOW)
   );
   public static final Block LIME_SHULKER_BOX = register(
      "lime_shulker_box",
      arg0_mea9bc92797a94a85 -> new ShulkerBoxBlock(DyeColor.LIME, arg0_mea9bc92797a94a85),
      shulkerBoxProperties(MapColor.COLOR_LIGHT_GREEN)
   );
   public static final Block PINK_SHULKER_BOX = register(
      "pink_shulker_box", arg0_meeefb12b35192160 -> new ShulkerBoxBlock(DyeColor.PINK, arg0_meeefb12b35192160), shulkerBoxProperties(MapColor.COLOR_PINK)
   );
   public static final Block GRAY_SHULKER_BOX = register(
      "gray_shulker_box", arg0_me95bd5f1779cf731 -> new ShulkerBoxBlock(DyeColor.GRAY, arg0_me95bd5f1779cf731), shulkerBoxProperties(MapColor.COLOR_GRAY)
   );
   public static final Block LIGHT_GRAY_SHULKER_BOX = register(
      "light_gray_shulker_box",
      arg0_me494bf0d04dc82d4 -> new ShulkerBoxBlock(DyeColor.LIGHT_GRAY, arg0_me494bf0d04dc82d4),
      shulkerBoxProperties(MapColor.COLOR_LIGHT_GRAY)
   );
   public static final Block CYAN_SHULKER_BOX = register(
      "cyan_shulker_box", arg0_ma0b04fb9f45f6d1c -> new ShulkerBoxBlock(DyeColor.CYAN, arg0_ma0b04fb9f45f6d1c), shulkerBoxProperties(MapColor.COLOR_CYAN)
   );
   public static final Block PURPLE_SHULKER_BOX = register(
      "purple_shulker_box",
      arg0_m81f652a8b97a5196 -> new ShulkerBoxBlock(DyeColor.PURPLE, arg0_m81f652a8b97a5196),
      shulkerBoxProperties(MapColor.TERRACOTTA_PURPLE)
   );
   public static final Block BLUE_SHULKER_BOX = register(
      "blue_shulker_box", arg0_mf062a7c1f84dd985 -> new ShulkerBoxBlock(DyeColor.BLUE, arg0_mf062a7c1f84dd985), shulkerBoxProperties(MapColor.COLOR_BLUE)
   );
   public static final Block BROWN_SHULKER_BOX = register(
      "brown_shulker_box", arg0_mf0e8c7d42a8beac6 -> new ShulkerBoxBlock(DyeColor.BROWN, arg0_mf0e8c7d42a8beac6), shulkerBoxProperties(MapColor.COLOR_BROWN)
   );
   public static final Block GREEN_SHULKER_BOX = register(
      "green_shulker_box", arg0_maa5e5893c0f96a40 -> new ShulkerBoxBlock(DyeColor.GREEN, arg0_maa5e5893c0f96a40), shulkerBoxProperties(MapColor.COLOR_GREEN)
   );
   public static final Block RED_SHULKER_BOX = register(
      "red_shulker_box", arg0_m68cd902c8df63b52 -> new ShulkerBoxBlock(DyeColor.RED, arg0_m68cd902c8df63b52), shulkerBoxProperties(MapColor.COLOR_RED)
   );
   public static final Block BLACK_SHULKER_BOX = register(
      "black_shulker_box", arg0_mf62aa3e5cb790d99 -> new ShulkerBoxBlock(DyeColor.BLACK, arg0_mf62aa3e5cb790d99), shulkerBoxProperties(MapColor.COLOR_BLACK)
   );
   public static final Block WHITE_GLAZED_TERRACOTTA = register(
      "white_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.WHITE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block ORANGE_GLAZED_TERRACOTTA = register(
      "orange_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block MAGENTA_GLAZED_TERRACOTTA = register(
      "magenta_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.MAGENTA)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block LIGHT_BLUE_GLAZED_TERRACOTTA = register(
      "light_blue_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.LIGHT_BLUE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block YELLOW_GLAZED_TERRACOTTA = register(
      "yellow_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.YELLOW)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block LIME_GLAZED_TERRACOTTA = register(
      "lime_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.LIME)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block PINK_GLAZED_TERRACOTTA = register(
      "pink_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.PINK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block GRAY_GLAZED_TERRACOTTA = register(
      "gray_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block LIGHT_GRAY_GLAZED_TERRACOTTA = register(
      "light_gray_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.LIGHT_GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block CYAN_GLAZED_TERRACOTTA = register(
      "cyan_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.CYAN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block PURPLE_GLAZED_TERRACOTTA = register(
      "purple_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.PURPLE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block BLUE_GLAZED_TERRACOTTA = register(
      "blue_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.BLUE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block BROWN_GLAZED_TERRACOTTA = register(
      "brown_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.BROWN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block GREEN_GLAZED_TERRACOTTA = register(
      "green_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.GREEN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block RED_GLAZED_TERRACOTTA = register(
      "red_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.RED)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block BLACK_GLAZED_TERRACOTTA = register(
      "black_glazed_terracotta",
      GlazedTerracottaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(DyeColor.BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.4F)
         .pushReaction(PushReaction.PUSH_ONLY)
   );
   public static final Block WHITE_CONCRETE = register(
      "white_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block ORANGE_CONCRETE = register(
      "orange_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block MAGENTA_CONCRETE = register(
      "magenta_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block LIGHT_BLUE_CONCRETE = register(
      "light_blue_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.LIGHT_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block YELLOW_CONCRETE = register(
      "yellow_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block LIME_CONCRETE = register(
      "lime_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.LIME).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block PINK_CONCRETE = register(
      "pink_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.PINK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block GRAY_CONCRETE = register(
      "gray_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block LIGHT_GRAY_CONCRETE = register(
      "light_gray_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block CYAN_CONCRETE = register(
      "cyan_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block PURPLE_CONCRETE = register(
      "purple_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.PURPLE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block BLUE_CONCRETE = register(
      "blue_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block BROWN_CONCRETE = register(
      "brown_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.BROWN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block GREEN_CONCRETE = register(
      "green_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.GREEN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block RED_CONCRETE = register(
      "red_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block BLACK_CONCRETE = register(
      "black_concrete",
      BlockBehaviour.Properties.of().mapColor(DyeColor.BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F)
   );
   public static final Block WHITE_CONCRETE_POWDER = register(
      "white_concrete_powder",
      arg0_m6a00cd08d83c210b -> new ConcretePowderBlock(WHITE_CONCRETE, arg0_m6a00cd08d83c210b),
      BlockBehaviour.Properties.of().mapColor(DyeColor.WHITE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block ORANGE_CONCRETE_POWDER = register(
      "orange_concrete_powder",
      arg0_m0b92aff017af3851 -> new ConcretePowderBlock(ORANGE_CONCRETE, arg0_m0b92aff017af3851),
      BlockBehaviour.Properties.of().mapColor(DyeColor.ORANGE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block MAGENTA_CONCRETE_POWDER = register(
      "magenta_concrete_powder",
      arg0_ma0cd715f72e64088 -> new ConcretePowderBlock(MAGENTA_CONCRETE, arg0_ma0cd715f72e64088),
      BlockBehaviour.Properties.of().mapColor(DyeColor.MAGENTA).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block LIGHT_BLUE_CONCRETE_POWDER = register(
      "light_blue_concrete_powder",
      arg0_m4c5646b88fa63c2d -> new ConcretePowderBlock(LIGHT_BLUE_CONCRETE, arg0_m4c5646b88fa63c2d),
      BlockBehaviour.Properties.of().mapColor(DyeColor.LIGHT_BLUE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block YELLOW_CONCRETE_POWDER = register(
      "yellow_concrete_powder",
      arg0_mf443225ba1f7ee45 -> new ConcretePowderBlock(YELLOW_CONCRETE, arg0_mf443225ba1f7ee45),
      BlockBehaviour.Properties.of().mapColor(DyeColor.YELLOW).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block LIME_CONCRETE_POWDER = register(
      "lime_concrete_powder",
      arg0_m248a51198e1674b5 -> new ConcretePowderBlock(LIME_CONCRETE, arg0_m248a51198e1674b5),
      BlockBehaviour.Properties.of().mapColor(DyeColor.LIME).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block PINK_CONCRETE_POWDER = register(
      "pink_concrete_powder",
      arg0_m69f35c6262acf8a5 -> new ConcretePowderBlock(PINK_CONCRETE, arg0_m69f35c6262acf8a5),
      BlockBehaviour.Properties.of().mapColor(DyeColor.PINK).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block GRAY_CONCRETE_POWDER = register(
      "gray_concrete_powder",
      arg0_m78fbc5630362b670 -> new ConcretePowderBlock(GRAY_CONCRETE, arg0_m78fbc5630362b670),
      BlockBehaviour.Properties.of().mapColor(DyeColor.GRAY).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block LIGHT_GRAY_CONCRETE_POWDER = register(
      "light_gray_concrete_powder",
      arg0_m25975aae5722ecd1 -> new ConcretePowderBlock(LIGHT_GRAY_CONCRETE, arg0_m25975aae5722ecd1),
      BlockBehaviour.Properties.of().mapColor(DyeColor.LIGHT_GRAY).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block CYAN_CONCRETE_POWDER = register(
      "cyan_concrete_powder",
      arg0_mca89df52097b6b60 -> new ConcretePowderBlock(CYAN_CONCRETE, arg0_mca89df52097b6b60),
      BlockBehaviour.Properties.of().mapColor(DyeColor.CYAN).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block PURPLE_CONCRETE_POWDER = register(
      "purple_concrete_powder",
      arg0_m5a1c3f6bcdd882d4 -> new ConcretePowderBlock(PURPLE_CONCRETE, arg0_m5a1c3f6bcdd882d4),
      BlockBehaviour.Properties.of().mapColor(DyeColor.PURPLE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block BLUE_CONCRETE_POWDER = register(
      "blue_concrete_powder",
      arg0_me5f613da1c98ad2b -> new ConcretePowderBlock(BLUE_CONCRETE, arg0_me5f613da1c98ad2b),
      BlockBehaviour.Properties.of().mapColor(DyeColor.BLUE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block BROWN_CONCRETE_POWDER = register(
      "brown_concrete_powder",
      arg0_m1689e8226c52027e -> new ConcretePowderBlock(BROWN_CONCRETE, arg0_m1689e8226c52027e),
      BlockBehaviour.Properties.of().mapColor(DyeColor.BROWN).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block GREEN_CONCRETE_POWDER = register(
      "green_concrete_powder",
      arg0_m167630c87ed33105 -> new ConcretePowderBlock(GREEN_CONCRETE, arg0_m167630c87ed33105),
      BlockBehaviour.Properties.of().mapColor(DyeColor.GREEN).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block RED_CONCRETE_POWDER = register(
      "red_concrete_powder",
      arg0_m5fca05b3ad93d437 -> new ConcretePowderBlock(RED_CONCRETE, arg0_m5fca05b3ad93d437),
      BlockBehaviour.Properties.of().mapColor(DyeColor.RED).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block BLACK_CONCRETE_POWDER = register(
      "black_concrete_powder",
      arg0_md649da2500adf677 -> new ConcretePowderBlock(BLACK_CONCRETE, arg0_md649da2500adf677),
      BlockBehaviour.Properties.of().mapColor(DyeColor.BLACK).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)
   );
   public static final Block KELP = register(
      "kelp",
      KelpBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WATER)
         .noCollission()
         .randomTicks()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block KELP_PLANT = register(
      "kelp_plant",
      KelpPlantBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block DRIED_KELP_BLOCK = register(
      "dried_kelp_block", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5F, 2.5F).sound(SoundType.GRASS)
   );
   public static final Block TURTLE_EGG = register(
      "turtle_egg",
      TurtleEggBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SAND)
         .forceSolidOn()
         .strength(0.5F)
         .sound(SoundType.METAL)
         .randomTicks()
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SNIFFER_EGG = register(
      "sniffer_egg", SnifferEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.METAL).noOcclusion()
   );
   public static final Block DEAD_TUBE_CORAL_BLOCK = register(
      "dead_tube_coral_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block DEAD_BRAIN_CORAL_BLOCK = register(
      "dead_brain_coral_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block DEAD_BUBBLE_CORAL_BLOCK = register(
      "dead_bubble_coral_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block DEAD_FIRE_CORAL_BLOCK = register(
      "dead_fire_coral_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block DEAD_HORN_CORAL_BLOCK = register(
      "dead_horn_coral_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block TUBE_CORAL_BLOCK = register(
      "tube_coral_block",
      arg0_mc65eccb3af033ef3 -> new CoralBlock(DEAD_TUBE_CORAL_BLOCK, arg0_mc65eccb3af033ef3),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLUE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
         .sound(SoundType.CORAL_BLOCK)
   );
   public static final Block BRAIN_CORAL_BLOCK = register(
      "brain_coral_block",
      arg0_m6be8910b726cb7ba -> new CoralBlock(DEAD_BRAIN_CORAL_BLOCK, arg0_m6be8910b726cb7ba),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PINK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
         .sound(SoundType.CORAL_BLOCK)
   );
   public static final Block BUBBLE_CORAL_BLOCK = register(
      "bubble_coral_block",
      arg0_m547c0ba87ce366f3 -> new CoralBlock(DEAD_BUBBLE_CORAL_BLOCK, arg0_m547c0ba87ce366f3),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
         .sound(SoundType.CORAL_BLOCK)
   );
   public static final Block FIRE_CORAL_BLOCK = register(
      "fire_coral_block",
      arg0_mc94a41c75bb05afc -> new CoralBlock(DEAD_FIRE_CORAL_BLOCK, arg0_mc94a41c75bb05afc),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_RED)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
         .sound(SoundType.CORAL_BLOCK)
   );
   public static final Block HORN_CORAL_BLOCK = register(
      "horn_coral_block",
      arg0_m91ff5a2c69a85369 -> new CoralBlock(DEAD_HORN_CORAL_BLOCK, arg0_m91ff5a2c69a85369),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_YELLOW)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
         .sound(SoundType.CORAL_BLOCK)
   );
   public static final Block DEAD_TUBE_CORAL = register(
      "dead_tube_coral",
      BaseCoralPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_BRAIN_CORAL = register(
      "dead_brain_coral",
      BaseCoralPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_BUBBLE_CORAL = register(
      "dead_bubble_coral",
      BaseCoralPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_FIRE_CORAL = register(
      "dead_fire_coral",
      BaseCoralPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_HORN_CORAL = register(
      "dead_horn_coral",
      BaseCoralPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block TUBE_CORAL = register(
      "tube_coral",
      arg0_m7e27243e32a2a819 -> new CoralPlantBlock(DEAD_TUBE_CORAL, arg0_m7e27243e32a2a819),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block BRAIN_CORAL = register(
      "brain_coral",
      arg0_m9a0263904ac25bb1 -> new CoralPlantBlock(DEAD_BRAIN_CORAL, arg0_m9a0263904ac25bb1),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block BUBBLE_CORAL = register(
      "bubble_coral",
      arg0_m8a1a930465f70006 -> new CoralPlantBlock(DEAD_BUBBLE_CORAL, arg0_m8a1a930465f70006),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block FIRE_CORAL = register(
      "fire_coral",
      arg0_m24e5619c2e9364ec -> new CoralPlantBlock(DEAD_FIRE_CORAL, arg0_m24e5619c2e9364ec),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block HORN_CORAL = register(
      "horn_coral",
      arg0_m99d11a96e0c163e4 -> new CoralPlantBlock(DEAD_HORN_CORAL, arg0_m99d11a96e0c163e4),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block DEAD_TUBE_CORAL_FAN = register(
      "dead_tube_coral_fan",
      BaseCoralFanBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_BRAIN_CORAL_FAN = register(
      "dead_brain_coral_fan",
      BaseCoralFanBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_BUBBLE_CORAL_FAN = register(
      "dead_bubble_coral_fan",
      BaseCoralFanBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_FIRE_CORAL_FAN = register(
      "dead_fire_coral_fan",
      BaseCoralFanBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_HORN_CORAL_FAN = register(
      "dead_horn_coral_fan",
      BaseCoralFanBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block TUBE_CORAL_FAN = register(
      "tube_coral_fan",
      arg0_mb044d6ef99e0001a -> new CoralFanBlock(DEAD_TUBE_CORAL_FAN, arg0_mb044d6ef99e0001a),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block BRAIN_CORAL_FAN = register(
      "brain_coral_fan",
      arg0_m07708cdeb0315a8b -> new CoralFanBlock(DEAD_BRAIN_CORAL_FAN, arg0_m07708cdeb0315a8b),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block BUBBLE_CORAL_FAN = register(
      "bubble_coral_fan",
      arg0_mde4236b3c2db5daf -> new CoralFanBlock(DEAD_BUBBLE_CORAL_FAN, arg0_mde4236b3c2db5daf),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block FIRE_CORAL_FAN = register(
      "fire_coral_fan",
      arg0_m3333a486e7e705e6 -> new CoralFanBlock(DEAD_FIRE_CORAL_FAN, arg0_m3333a486e7e705e6),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block HORN_CORAL_FAN = register(
      "horn_coral_fan",
      arg0_m51c76e8518cef3da -> new CoralFanBlock(DEAD_HORN_CORAL_FAN, arg0_m51c76e8518cef3da),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block DEAD_TUBE_CORAL_WALL_FAN = register(
      "dead_tube_coral_wall_fan",
      BaseCoralWallFanBlock::new,
      wallVariant(DEAD_TUBE_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_BRAIN_CORAL_WALL_FAN = register(
      "dead_brain_coral_wall_fan",
      BaseCoralWallFanBlock::new,
      wallVariant(DEAD_BRAIN_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_BUBBLE_CORAL_WALL_FAN = register(
      "dead_bubble_coral_wall_fan",
      BaseCoralWallFanBlock::new,
      wallVariant(DEAD_BUBBLE_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_FIRE_CORAL_WALL_FAN = register(
      "dead_fire_coral_wall_fan",
      BaseCoralWallFanBlock::new,
      wallVariant(DEAD_FIRE_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block DEAD_HORN_CORAL_WALL_FAN = register(
      "dead_horn_coral_wall_fan",
      BaseCoralWallFanBlock::new,
      wallVariant(DEAD_HORN_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_GRAY)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .noCollission()
         .instabreak()
   );
   public static final Block TUBE_CORAL_WALL_FAN = register(
      "tube_coral_wall_fan",
      arg0_mb1e2d1c2972d8f5e -> new CoralWallFanBlock(DEAD_TUBE_CORAL_WALL_FAN, arg0_mb1e2d1c2972d8f5e),
      wallVariant(TUBE_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_BLUE)
         .noCollission()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BRAIN_CORAL_WALL_FAN = register(
      "brain_coral_wall_fan",
      arg0_m8fabb0d0fb19a87b -> new CoralWallFanBlock(DEAD_BRAIN_CORAL_WALL_FAN, arg0_m8fabb0d0fb19a87b),
      wallVariant(BRAIN_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_PINK)
         .noCollission()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BUBBLE_CORAL_WALL_FAN = register(
      "bubble_coral_wall_fan",
      arg0_m0a4a460f0a48b46b -> new CoralWallFanBlock(DEAD_BUBBLE_CORAL_WALL_FAN, arg0_m0a4a460f0a48b46b),
      wallVariant(BUBBLE_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_PURPLE)
         .noCollission()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block FIRE_CORAL_WALL_FAN = register(
      "fire_coral_wall_fan",
      arg0_m497528d322ea18ad -> new CoralWallFanBlock(DEAD_FIRE_CORAL_WALL_FAN, arg0_m497528d322ea18ad),
      wallVariant(FIRE_CORAL_FAN, false).mapColor(MapColor.COLOR_RED).noCollission().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block HORN_CORAL_WALL_FAN = register(
      "horn_coral_wall_fan",
      arg0_mf244da02e0358864 -> new CoralWallFanBlock(DEAD_HORN_CORAL_WALL_FAN, arg0_mf244da02e0358864),
      wallVariant(HORN_CORAL_FAN, false)
         .mapColor(MapColor.COLOR_YELLOW)
         .noCollission()
         .instabreak()
         .sound(SoundType.WET_GRASS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SEA_PICKLE = register(
      "sea_pickle",
      SeaPickleBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_GREEN)
         .lightLevel(
            arg0_m2ba85159bd59a5ce -> SeaPickleBlock.isDead(arg0_m2ba85159bd59a5ce) ? 0 : 3 + 3 * arg0_m2ba85159bd59a5ce.getValue(SeaPickleBlock.PICKLES)
         )
         .sound(SoundType.SLIME_BLOCK)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BLUE_ICE = register(
      "blue_ice", HalfTransparentBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(2.8F).friction(0.989F).sound(SoundType.GLASS)
   );
   public static final Block CONDUIT = register(
      "conduit",
      ConduitBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DIAMOND)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.HAT)
         .strength(3.0F)
         .lightLevel(arg0_m72fd851a8f745b63 -> 15)
         .noOcclusion()
   );
   public static final Block BAMBOO_SAPLING = register(
      "bamboo_sapling",
      BambooSaplingBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WOOD)
         .forceSolidOn()
         .randomTicks()
         .instabreak()
         .noCollission()
         .strength(1.0F)
         .sound(SoundType.BAMBOO_SAPLING)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block BAMBOO = register(
      "bamboo",
      BambooStalkBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .forceSolidOn()
         .randomTicks()
         .instabreak()
         .strength(1.0F)
         .sound(SoundType.BAMBOO)
         .noOcclusion()
         .dynamicShape()
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block POTTED_BAMBOO = register(
      "potted_bamboo", arg0_mb2e706c9886da406 -> new FlowerPotBlock(BAMBOO, arg0_mb2e706c9886da406), flowerPotProperties()
   );
   public static final Block VOID_AIR = register("void_air", AirBlock::new, BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().air());
   public static final Block CAVE_AIR = register("cave_air", AirBlock::new, BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().air());
   public static final Block BUBBLE_COLUMN = register(
      "bubble_column",
      BubbleColumnBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WATER)
         .replaceable()
         .noCollission()
         .noLootTable()
         .pushReaction(PushReaction.DESTROY)
         .liquid()
         .sound(SoundType.EMPTY)
   );
   public static final Block POLISHED_GRANITE_STAIRS = registerLegacyStair("polished_granite_stairs", POLISHED_GRANITE);
   public static final Block SMOOTH_RED_SANDSTONE_STAIRS = registerLegacyStair("smooth_red_sandstone_stairs", SMOOTH_RED_SANDSTONE);
   public static final Block MOSSY_STONE_BRICK_STAIRS = registerLegacyStair("mossy_stone_brick_stairs", MOSSY_STONE_BRICKS);
   public static final Block POLISHED_DIORITE_STAIRS = registerLegacyStair("polished_diorite_stairs", POLISHED_DIORITE);
   public static final Block MOSSY_COBBLESTONE_STAIRS = registerLegacyStair("mossy_cobblestone_stairs", MOSSY_COBBLESTONE);
   public static final Block END_STONE_BRICK_STAIRS = registerLegacyStair("end_stone_brick_stairs", END_STONE_BRICKS);
   public static final Block STONE_STAIRS = registerLegacyStair("stone_stairs", STONE);
   public static final Block SMOOTH_SANDSTONE_STAIRS = registerLegacyStair("smooth_sandstone_stairs", SMOOTH_SANDSTONE);
   public static final Block SMOOTH_QUARTZ_STAIRS = registerLegacyStair("smooth_quartz_stairs", SMOOTH_QUARTZ);
   public static final Block GRANITE_STAIRS = registerLegacyStair("granite_stairs", GRANITE);
   public static final Block ANDESITE_STAIRS = registerLegacyStair("andesite_stairs", ANDESITE);
   public static final Block RED_NETHER_BRICK_STAIRS = registerLegacyStair("red_nether_brick_stairs", RED_NETHER_BRICKS);
   public static final Block POLISHED_ANDESITE_STAIRS = registerLegacyStair("polished_andesite_stairs", POLISHED_ANDESITE);
   public static final Block DIORITE_STAIRS = registerLegacyStair("diorite_stairs", DIORITE);
   public static final Block POLISHED_GRANITE_SLAB = register("polished_granite_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_GRANITE));
   public static final Block SMOOTH_RED_SANDSTONE_SLAB = register(
      "smooth_red_sandstone_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SMOOTH_RED_SANDSTONE)
   );
   public static final Block MOSSY_STONE_BRICK_SLAB = register(
      "mossy_stone_brick_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MOSSY_STONE_BRICKS)
   );
   public static final Block POLISHED_DIORITE_SLAB = register("polished_diorite_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_DIORITE));
   public static final Block MOSSY_COBBLESTONE_SLAB = register(
      "mossy_cobblestone_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MOSSY_COBBLESTONE)
   );
   public static final Block END_STONE_BRICK_SLAB = register("end_stone_brick_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(END_STONE_BRICKS));
   public static final Block SMOOTH_SANDSTONE_SLAB = register("smooth_sandstone_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SMOOTH_SANDSTONE));
   public static final Block SMOOTH_QUARTZ_SLAB = register("smooth_quartz_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SMOOTH_QUARTZ));
   public static final Block GRANITE_SLAB = register("granite_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(GRANITE));
   public static final Block ANDESITE_SLAB = register("andesite_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(ANDESITE));
   public static final Block RED_NETHER_BRICK_SLAB = register(
      "red_nether_brick_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(RED_NETHER_BRICKS)
   );
   public static final Block POLISHED_ANDESITE_SLAB = register(
      "polished_andesite_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_ANDESITE)
   );
   public static final Block DIORITE_SLAB = register("diorite_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DIORITE));
   public static final Block BRICK_WALL = register("brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(BRICKS).forceSolidOn());
   public static final Block PRISMARINE_WALL = register("prismarine_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(PRISMARINE).forceSolidOn());
   public static final Block RED_SANDSTONE_WALL = register(
      "red_sandstone_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(RED_SANDSTONE).forceSolidOn()
   );
   public static final Block MOSSY_STONE_BRICK_WALL = register(
      "mossy_stone_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MOSSY_STONE_BRICKS).forceSolidOn()
   );
   public static final Block GRANITE_WALL = register("granite_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(GRANITE).forceSolidOn());
   public static final Block STONE_BRICK_WALL = register(
      "stone_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STONE_BRICKS).forceSolidOn()
   );
   public static final Block MUD_BRICK_WALL = register("mud_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MUD_BRICKS).forceSolidOn());
   public static final Block NETHER_BRICK_WALL = register(
      "nether_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(NETHER_BRICKS).forceSolidOn()
   );
   public static final Block ANDESITE_WALL = register("andesite_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(ANDESITE).forceSolidOn());
   public static final Block RED_NETHER_BRICK_WALL = register(
      "red_nether_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(RED_NETHER_BRICKS).forceSolidOn()
   );
   public static final Block SANDSTONE_WALL = register("sandstone_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SANDSTONE).forceSolidOn());
   public static final Block END_STONE_BRICK_WALL = register(
      "end_stone_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(END_STONE_BRICKS).forceSolidOn()
   );
   public static final Block DIORITE_WALL = register("diorite_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DIORITE).forceSolidOn());
   public static final Block SCAFFOLDING = register(
      "scaffolding",
      ScaffoldingBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SAND)
         .noCollission()
         .sound(SoundType.SCAFFOLDING)
         .dynamicShape()
         .isValidSpawn(Blocks::never)
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block LOOM = register(
      "loom",
      LoomBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block BARREL = register(
      "barrel",
      BarrelBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block SMOKER = register(
      "smoker",
      SmokerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(3.5F)
         .lightLevel(litBlockEmission(13))
   );
   public static final Block BLAST_FURNACE = register(
      "blast_furnace",
      BlastFurnaceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(3.5F)
         .lightLevel(litBlockEmission(13))
   );
   public static final Block CARTOGRAPHY_TABLE = register(
      "cartography_table",
      CartographyTableBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block FLETCHING_TABLE = register(
      "fletching_table",
      FletchingTableBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block GRINDSTONE = register(
      "grindstone",
      GrindstoneBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.STONE)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block LECTERN = register(
      "lectern",
      LecternBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block SMITHING_TABLE = register(
      "smithing_table",
      SmithingTableBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block STONECUTTER = register(
      "stonecutter",
      StonecutterBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5F)
   );
   public static final Block BELL = register(
      "bell",
      BellBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOn().strength(5.0F).sound(SoundType.ANVIL).pushReaction(PushReaction.DESTROY)
   );
   public static final Block LANTERN = register(
      "lantern",
      LanternBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .forceSolidOn()
         .strength(3.5F)
         .sound(SoundType.LANTERN)
         .lightLevel(arg0_mdef0cd2dc7cb785b -> 15)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SOUL_LANTERN = register(
      "soul_lantern",
      LanternBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .forceSolidOn()
         .strength(3.5F)
         .sound(SoundType.LANTERN)
         .lightLevel(arg0_mb371930050220ea7 -> 10)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CAMPFIRE = register(
      "campfire",
      arg0_mdc95a067fdd6c3b1 -> new CampfireBlock(true, 1, arg0_mdc95a067fdd6c3b1),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PODZOL)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(SoundType.WOOD)
         .lightLevel(litBlockEmission(15))
         .noOcclusion()
         .ignitedByLava()
   );
   public static final Block SOUL_CAMPFIRE = register(
      "soul_campfire",
      arg0_mee06e6342875938b -> new CampfireBlock(false, 2, arg0_mee06e6342875938b),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PODZOL)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(SoundType.WOOD)
         .lightLevel(litBlockEmission(10))
         .noOcclusion()
         .ignitedByLava()
   );
   public static final Block SWEET_BERRY_BUSH = register(
      "sweet_berry_bush",
      SweetBerryBushBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().noCollission().sound(SoundType.SWEET_BERRY_BUSH).pushReaction(PushReaction.DESTROY)
   );
   public static final Block WARPED_STEM = register("warped_stem", RotatedPillarBlock::new, netherStemProperties(MapColor.WARPED_STEM));
   public static final Block STRIPPED_WARPED_STEM = register("stripped_warped_stem", RotatedPillarBlock::new, netherStemProperties(MapColor.WARPED_STEM));
   public static final Block WARPED_HYPHAE = register(
      "warped_hyphae",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.STEM)
   );
   public static final Block STRIPPED_WARPED_HYPHAE = register(
      "stripped_warped_hyphae",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.STEM)
   );
   public static final Block WARPED_NYLIUM = register(
      "warped_nylium",
      NyliumBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WARPED_NYLIUM)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(0.4F)
         .sound(SoundType.NYLIUM)
         .randomTicks()
   );
   public static final Block WARPED_FUNGUS = register(
      "warped_fungus",
      arg0_mb7fb392bd27723f9 -> new FungusBlock(TreeFeatures.WARPED_FUNGUS_PLANTED, WARPED_NYLIUM, arg0_mb7fb392bd27723f9),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instabreak().noCollission().sound(SoundType.FUNGUS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block WARPED_WART_BLOCK = register(
      "warped_wart_block", BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_WART_BLOCK).strength(1.0F).sound(SoundType.WART_BLOCK)
   );
   public static final Block WARPED_ROOTS = register(
      "warped_roots",
      RootsBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_CYAN)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.ROOTS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block NETHER_SPROUTS = register(
      "nether_sprouts",
      NetherSproutsBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_CYAN)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.NETHER_SPROUTS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CRIMSON_STEM = register("crimson_stem", RotatedPillarBlock::new, netherStemProperties(MapColor.CRIMSON_STEM));
   public static final Block STRIPPED_CRIMSON_STEM = register("stripped_crimson_stem", RotatedPillarBlock::new, netherStemProperties(MapColor.CRIMSON_STEM));
   public static final Block CRIMSON_HYPHAE = register(
      "crimson_hyphae",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.STEM)
   );
   public static final Block STRIPPED_CRIMSON_HYPHAE = register(
      "stripped_crimson_hyphae",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.STEM)
   );
   public static final Block CRIMSON_NYLIUM = register(
      "crimson_nylium",
      NyliumBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.CRIMSON_NYLIUM)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(0.4F)
         .sound(SoundType.NYLIUM)
         .randomTicks()
   );
   public static final Block CRIMSON_FUNGUS = register(
      "crimson_fungus",
      arg0_ma86c89eb4916a650 -> new FungusBlock(TreeFeatures.CRIMSON_FUNGUS_PLANTED, CRIMSON_NYLIUM, arg0_ma86c89eb4916a650),
      BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instabreak().noCollission().sound(SoundType.FUNGUS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block SHROOMLIGHT = register(
      "shroomlight",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0F).sound(SoundType.SHROOMLIGHT).lightLevel(arg0_m067c18cb344c012b -> 15)
   );
   public static final Block WEEPING_VINES = register(
      "weeping_vines",
      net.minecraft.world.level.block.WeepingVinesBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .randomTicks()
         .noCollission()
         .instabreak()
         .sound(SoundType.WEEPING_VINES)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WEEPING_VINES_PLANT = register(
      "weeping_vines_plant",
      net.minecraft.world.level.block.WeepingVinesPlantBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).noCollission().instabreak().sound(SoundType.WEEPING_VINES).pushReaction(PushReaction.DESTROY)
   );
   public static final Block TWISTING_VINES = register(
      "twisting_vines",
      net.minecraft.world.level.block.TwistingVinesBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_CYAN)
         .randomTicks()
         .noCollission()
         .instabreak()
         .sound(SoundType.WEEPING_VINES)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block TWISTING_VINES_PLANT = register(
      "twisting_vines_plant",
      net.minecraft.world.level.block.TwistingVinesPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_CYAN)
         .noCollission()
         .instabreak()
         .sound(SoundType.WEEPING_VINES)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CRIMSON_ROOTS = register(
      "crimson_roots",
      RootsBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.ROOTS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CRIMSON_PLANKS = register(
      "crimson_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
   );
   public static final Block WARPED_PLANKS = register(
      "warped_planks",
      BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
   );
   public static final Block CRIMSON_SLAB = register(
      "crimson_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.NETHER_WOOD)
   );
   public static final Block WARPED_SLAB = register(
      "warped_slab",
      SlabBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.NETHER_WOOD)
   );
   public static final Block CRIMSON_PRESSURE_PLATE = register(
      "crimson_pressure_plate",
      arg0_m40798d8febdfd87f -> new PressurePlateBlock(BlockSetType.CRIMSON, arg0_m40798d8febdfd87f),
      BlockBehaviour.Properties.of()
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WARPED_PRESSURE_PLATE = register(
      "warped_pressure_plate",
      arg0_m062c5ebf18a15ecc -> new PressurePlateBlock(BlockSetType.WARPED, arg0_m062c5ebf18a15ecc),
      BlockBehaviour.Properties.of()
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASS)
         .noCollission()
         .strength(0.5F)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CRIMSON_FENCE = register(
      "crimson_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.NETHER_WOOD)
   );
   public static final Block WARPED_FENCE = register(
      "warped_fence",
      FenceBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F, 3.0F)
         .sound(SoundType.NETHER_WOOD)
   );
   public static final Block CRIMSON_TRAPDOOR = register(
      "crimson_trapdoor",
      arg0_m2d5df8d2c6ff13b1 -> new TrapDoorBlock(BlockSetType.CRIMSON, arg0_m2d5df8d2c6ff13b1),
      BlockBehaviour.Properties.of()
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
   );
   public static final Block WARPED_TRAPDOOR = register(
      "warped_trapdoor",
      arg0_m76b42fa14eb081e5 -> new TrapDoorBlock(BlockSetType.WARPED, arg0_m76b42fa14eb081e5),
      BlockBehaviour.Properties.of()
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
   );
   public static final Block CRIMSON_FENCE_GATE = register(
      "crimson_fence_gate",
      arg0_m3dcdf17143b755a3 -> new FenceGateBlock(WoodType.CRIMSON, arg0_m3dcdf17143b755a3),
      BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F)
   );
   public static final Block WARPED_FENCE_GATE = register(
      "warped_fence_gate",
      arg0_m7b85a5d0db4552a4 -> new FenceGateBlock(WoodType.WARPED, arg0_m7b85a5d0db4552a4),
      BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F)
   );
   public static final Block CRIMSON_STAIRS = registerLegacyStair("crimson_stairs", CRIMSON_PLANKS);
   public static final Block WARPED_STAIRS = registerLegacyStair("warped_stairs", WARPED_PLANKS);
   public static final Block CRIMSON_BUTTON = register(
      "crimson_button", arg0_m4907c843aa2990ab -> new ButtonBlock(BlockSetType.CRIMSON, 30, arg0_m4907c843aa2990ab), buttonProperties()
   );
   public static final Block WARPED_BUTTON = register(
      "warped_button", arg0_mb4ca43da018033d2 -> new ButtonBlock(BlockSetType.WARPED, 30, arg0_mb4ca43da018033d2), buttonProperties()
   );
   public static final Block CRIMSON_DOOR = register(
      "crimson_door",
      arg0_m8e2518832a2f96a5 -> new DoorBlock(BlockSetType.CRIMSON, arg0_m8e2518832a2f96a5),
      BlockBehaviour.Properties.of()
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block WARPED_DOOR = register(
      "warped_door",
      arg0_m82b1ae819e504073 -> new DoorBlock(BlockSetType.WARPED, arg0_m82b1ae819e504073),
      BlockBehaviour.Properties.of()
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .strength(3.0F)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CRIMSON_SIGN = register(
      "crimson_sign",
      arg0_mac698d701331c5c7 -> new StandingSignBlock(WoodType.CRIMSON, arg0_mac698d701331c5c7),
      BlockBehaviour.Properties.of()
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .forceSolidOn()
         .noCollission()
         .strength(1.0F)
   );
   public static final Block WARPED_SIGN = register(
      "warped_sign",
      arg0_m0eddea1af747fd50 -> new StandingSignBlock(WoodType.WARPED, arg0_m0eddea1af747fd50),
      BlockBehaviour.Properties.of()
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .forceSolidOn()
         .noCollission()
         .strength(1.0F)
   );
   public static final Block CRIMSON_WALL_SIGN = register(
      "crimson_wall_sign",
      arg0_m6b858e6cee65fed3 -> new WallSignBlock(WoodType.CRIMSON, arg0_m6b858e6cee65fed3),
      wallVariant(CRIMSON_SIGN, true)
         .mapColor(CRIMSON_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .forceSolidOn()
         .noCollission()
         .strength(1.0F)
   );
   public static final Block WARPED_WALL_SIGN = register(
      "warped_wall_sign",
      arg0_mbd82690f8d545d32 -> new WallSignBlock(WoodType.WARPED, arg0_mbd82690f8d545d32),
      wallVariant(WARPED_SIGN, true)
         .mapColor(WARPED_PLANKS.defaultMapColor())
         .instrument(NoteBlockInstrument.BASS)
         .forceSolidOn()
         .noCollission()
         .strength(1.0F)
   );
   public static final Block STRUCTURE_BLOCK = register(
      "structure_block",
      StructureBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noLootTable()
   );
   public static final Block JIGSAW = register(
      "jigsaw",
      JigsawBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noLootTable()
   );
   public static final Block COMPOSTER = register(
      "composter",
      ComposterBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block TARGET = register(
      "target", TargetBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.5F).sound(SoundType.GRASS)
   );
   public static final Block BEE_NEST = register(
      "bee_nest",
      BeehiveBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(0.3F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block BEEHIVE = register(
      "beehive",
      BeehiveBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(SoundType.WOOD).ignitedByLava()
   );
   public static final Block HONEY_BLOCK = register(
      "honey_block",
      HoneyBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).speedFactor(0.4F).jumpFactor(0.5F).noOcclusion().sound(SoundType.HONEY_BLOCK)
   );
   public static final Block HONEYCOMB_BLOCK = register(
      "honeycomb_block", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.6F).sound(SoundType.CORAL_BLOCK)
   );
   public static final Block NETHERITE_BLOCK = register(
      "netherite_block",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK)
   );
   public static final Block ANCIENT_DEBRIS = register(
      "ancient_debris",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(30.0F, 1200.0F).sound(SoundType.ANCIENT_DEBRIS)
   );
   public static final Block CRYING_OBSIDIAN = register(
      "crying_obsidian",
      CryingObsidianBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(50.0F, 1200.0F)
         .lightLevel(arg0_m86f3e0b14044604e -> 10)
   );
   public static final Block RESPAWN_ANCHOR = register(
      "respawn_anchor",
      RespawnAnchorBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(50.0F, 1200.0F)
         .lightLevel(arg0_ma18200d50c0940a6 -> RespawnAnchorBlock.getScaledChargeLevel(arg0_ma18200d50c0940a6, 15))
   );
   public static final Block POTTED_CRIMSON_FUNGUS = register(
      "potted_crimson_fungus", arg0_m08653c26f34e1bc1 -> new FlowerPotBlock(CRIMSON_FUNGUS, arg0_m08653c26f34e1bc1), flowerPotProperties()
   );
   public static final Block POTTED_WARPED_FUNGUS = register(
      "potted_warped_fungus", arg0_m59530dadefb8ad09 -> new FlowerPotBlock(WARPED_FUNGUS, arg0_m59530dadefb8ad09), flowerPotProperties()
   );
   public static final Block POTTED_CRIMSON_ROOTS = register(
      "potted_crimson_roots", arg0_mbf4a3657114470ff -> new FlowerPotBlock(CRIMSON_ROOTS, arg0_mbf4a3657114470ff), flowerPotProperties()
   );
   public static final Block POTTED_WARPED_ROOTS = register(
      "potted_warped_roots", arg0_m87233021dd6157c5 -> new FlowerPotBlock(WARPED_ROOTS, arg0_m87233021dd6157c5), flowerPotProperties()
   );
   public static final Block LODESTONE = register(
      "lodestone",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .requiresCorrectToolForDrops()
         .strength(3.5F)
         .sound(SoundType.LODESTONE)
         .pushReaction(PushReaction.BLOCK)
   );
   public static final Block BLACKSTONE = register(
      "blackstone",
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
   );
   public static final Block BLACKSTONE_STAIRS = registerLegacyStair("blackstone_stairs", BLACKSTONE);
   public static final Block BLACKSTONE_WALL = register("blackstone_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(BLACKSTONE).forceSolidOn());
   public static final Block BLACKSTONE_SLAB = register(
      "blackstone_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(BLACKSTONE).strength(2.0F, 6.0F)
   );
   public static final Block POLISHED_BLACKSTONE = register("polished_blackstone", BlockBehaviour.Properties.ofLegacyCopy(BLACKSTONE).strength(2.0F, 6.0F));
   public static final Block POLISHED_BLACKSTONE_BRICKS = register(
      "polished_blackstone_bricks", BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE).strength(1.5F, 6.0F)
   );
   public static final Block CRACKED_POLISHED_BLACKSTONE_BRICKS = register(
      "cracked_polished_blackstone_bricks", BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE_BRICKS)
   );
   public static final Block CHISELED_POLISHED_BLACKSTONE = register(
      "chiseled_polished_blackstone", BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE).strength(1.5F, 6.0F)
   );
   public static final Block POLISHED_BLACKSTONE_BRICK_SLAB = register(
      "polished_blackstone_brick_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE_BRICKS).strength(2.0F, 6.0F)
   );
   public static final Block POLISHED_BLACKSTONE_BRICK_STAIRS = registerLegacyStair("polished_blackstone_brick_stairs", POLISHED_BLACKSTONE_BRICKS);
   public static final Block POLISHED_BLACKSTONE_BRICK_WALL = register(
      "polished_blackstone_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE_BRICKS).forceSolidOn()
   );
   public static final Block GILDED_BLACKSTONE = register(
      "gilded_blackstone", BlockBehaviour.Properties.ofLegacyCopy(BLACKSTONE).sound(SoundType.GILDED_BLACKSTONE)
   );
   public static final Block POLISHED_BLACKSTONE_STAIRS = registerLegacyStair("polished_blackstone_stairs", POLISHED_BLACKSTONE);
   public static final Block POLISHED_BLACKSTONE_SLAB = register(
      "polished_blackstone_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE)
   );
   public static final Block POLISHED_BLACKSTONE_PRESSURE_PLATE = register(
      "polished_blackstone_pressure_plate",
      arg0_mca8fc70ff7d22c1f -> new PressurePlateBlock(BlockSetType.POLISHED_BLACKSTONE, arg0_mca8fc70ff7d22c1f),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .noCollission()
         .strength(0.5F)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block POLISHED_BLACKSTONE_BUTTON = register(
      "polished_blackstone_button", arg0_mdeb85a3baaa1467f -> new ButtonBlock(BlockSetType.STONE, 20, arg0_mdeb85a3baaa1467f), buttonProperties()
   );
   public static final Block POLISHED_BLACKSTONE_WALL = register(
      "polished_blackstone_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE).forceSolidOn()
   );
   public static final Block CHISELED_NETHER_BRICKS = register(
      "chiseled_nether_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.NETHER_BRICKS)
   );
   public static final Block CRACKED_NETHER_BRICKS = register(
      "cracked_nether_bricks",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.NETHER)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(2.0F, 6.0F)
         .sound(SoundType.NETHER_BRICKS)
   );
   public static final Block QUARTZ_BRICKS = register("quartz_bricks", BlockBehaviour.Properties.ofLegacyCopy(QUARTZ_BLOCK));
   public static final Block CANDLE = register("candle", CandleBlock::new, candleProperties(MapColor.SAND));
   public static final Block WHITE_CANDLE = register("white_candle", CandleBlock::new, candleProperties(MapColor.WOOL));
   public static final Block ORANGE_CANDLE = register("orange_candle", CandleBlock::new, candleProperties(MapColor.COLOR_ORANGE));
   public static final Block MAGENTA_CANDLE = register("magenta_candle", CandleBlock::new, candleProperties(MapColor.COLOR_MAGENTA));
   public static final Block LIGHT_BLUE_CANDLE = register("light_blue_candle", CandleBlock::new, candleProperties(MapColor.COLOR_LIGHT_BLUE));
   public static final Block YELLOW_CANDLE = register("yellow_candle", CandleBlock::new, candleProperties(MapColor.COLOR_YELLOW));
   public static final Block LIME_CANDLE = register("lime_candle", CandleBlock::new, candleProperties(MapColor.COLOR_LIGHT_GREEN));
   public static final Block PINK_CANDLE = register("pink_candle", CandleBlock::new, candleProperties(MapColor.COLOR_PINK));
   public static final Block GRAY_CANDLE = register("gray_candle", CandleBlock::new, candleProperties(MapColor.COLOR_GRAY));
   public static final Block LIGHT_GRAY_CANDLE = register("light_gray_candle", CandleBlock::new, candleProperties(MapColor.COLOR_LIGHT_GRAY));
   public static final Block CYAN_CANDLE = register("cyan_candle", CandleBlock::new, candleProperties(MapColor.COLOR_CYAN));
   public static final Block PURPLE_CANDLE = register("purple_candle", CandleBlock::new, candleProperties(MapColor.COLOR_PURPLE));
   public static final Block BLUE_CANDLE = register("blue_candle", CandleBlock::new, candleProperties(MapColor.COLOR_BLUE));
   public static final Block BROWN_CANDLE = register("brown_candle", CandleBlock::new, candleProperties(MapColor.COLOR_BROWN));
   public static final Block GREEN_CANDLE = register("green_candle", CandleBlock::new, candleProperties(MapColor.COLOR_GREEN));
   public static final Block RED_CANDLE = register("red_candle", CandleBlock::new, candleProperties(MapColor.COLOR_RED));
   public static final Block BLACK_CANDLE = register("black_candle", CandleBlock::new, candleProperties(MapColor.COLOR_BLACK));
   public static final Block CANDLE_CAKE = register(
      "candle_cake",
      arg0_m2e78a45cadc3c06e -> new CandleCakeBlock(CANDLE, arg0_m2e78a45cadc3c06e),
      BlockBehaviour.Properties.ofLegacyCopy(CAKE).lightLevel(litBlockEmission(3))
   );
   public static final Block WHITE_CANDLE_CAKE = register(
      "white_candle_cake",
      arg0_m4e2541f0cdd7b4b2 -> new CandleCakeBlock(WHITE_CANDLE, arg0_m4e2541f0cdd7b4b2),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block ORANGE_CANDLE_CAKE = register(
      "orange_candle_cake",
      arg0_m9ef85e27cd5da28b -> new CandleCakeBlock(ORANGE_CANDLE, arg0_m9ef85e27cd5da28b),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block MAGENTA_CANDLE_CAKE = register(
      "magenta_candle_cake",
      arg0_macac15737498b871 -> new CandleCakeBlock(MAGENTA_CANDLE, arg0_macac15737498b871),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block LIGHT_BLUE_CANDLE_CAKE = register(
      "light_blue_candle_cake",
      arg0_m0fdaf9ee6a7b8af6 -> new CandleCakeBlock(LIGHT_BLUE_CANDLE, arg0_m0fdaf9ee6a7b8af6),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block YELLOW_CANDLE_CAKE = register(
      "yellow_candle_cake",
      arg0_m5face4928db0e4a9 -> new CandleCakeBlock(YELLOW_CANDLE, arg0_m5face4928db0e4a9),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block LIME_CANDLE_CAKE = register(
      "lime_candle_cake",
      arg0_m543c5b26865c9366 -> new CandleCakeBlock(LIME_CANDLE, arg0_m543c5b26865c9366),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block PINK_CANDLE_CAKE = register(
      "pink_candle_cake",
      arg0_m615ef1ce46068cb8 -> new CandleCakeBlock(PINK_CANDLE, arg0_m615ef1ce46068cb8),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block GRAY_CANDLE_CAKE = register(
      "gray_candle_cake",
      arg0_m5e78af30e69a5171 -> new CandleCakeBlock(GRAY_CANDLE, arg0_m5e78af30e69a5171),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block LIGHT_GRAY_CANDLE_CAKE = register(
      "light_gray_candle_cake",
      arg0_mece5efa58f1323be -> new CandleCakeBlock(LIGHT_GRAY_CANDLE, arg0_mece5efa58f1323be),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block CYAN_CANDLE_CAKE = register(
      "cyan_candle_cake",
      arg0_m6a53b0af85495e11 -> new CandleCakeBlock(CYAN_CANDLE, arg0_m6a53b0af85495e11),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block PURPLE_CANDLE_CAKE = register(
      "purple_candle_cake",
      arg0_m440bb009dbb1f650 -> new CandleCakeBlock(PURPLE_CANDLE, arg0_m440bb009dbb1f650),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block BLUE_CANDLE_CAKE = register(
      "blue_candle_cake",
      arg0_m390ca40e99ff13e6 -> new CandleCakeBlock(BLUE_CANDLE, arg0_m390ca40e99ff13e6),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block BROWN_CANDLE_CAKE = register(
      "brown_candle_cake",
      arg0_m15c42c052ae2c860 -> new CandleCakeBlock(BROWN_CANDLE, arg0_m15c42c052ae2c860),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block GREEN_CANDLE_CAKE = register(
      "green_candle_cake",
      arg0_mfd8afa0f5c724414 -> new CandleCakeBlock(GREEN_CANDLE, arg0_mfd8afa0f5c724414),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block RED_CANDLE_CAKE = register(
      "red_candle_cake", arg0_m6ead07cd0e295eda -> new CandleCakeBlock(RED_CANDLE, arg0_m6ead07cd0e295eda), BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block BLACK_CANDLE_CAKE = register(
      "black_candle_cake",
      arg0_m2f93c247bac71ff8 -> new CandleCakeBlock(BLACK_CANDLE, arg0_m2f93c247bac71ff8),
      BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE)
   );
   public static final Block AMETHYST_BLOCK = register(
      "amethyst_block",
      AmethystBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()
   );
   public static final Block BUDDING_AMETHYST = register(
      "budding_amethyst",
      BuddingAmethystBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .randomTicks()
         .strength(1.5F)
         .sound(SoundType.AMETHYST)
         .requiresCorrectToolForDrops()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block AMETHYST_CLUSTER = register(
      "amethyst_cluster",
      arg0_mafa61c304a3ff2cb -> new AmethystClusterBlock(7.0F, 3.0F, arg0_mafa61c304a3ff2cb),
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .forceSolidOn()
         .noOcclusion()
         .sound(SoundType.AMETHYST_CLUSTER)
         .strength(1.5F)
         .lightLevel(arg0_m9915cae5200c7c09 -> 5)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block LARGE_AMETHYST_BUD = register(
      "large_amethyst_bud",
      arg0_m93ef4c08236c788f -> new AmethystClusterBlock(5.0F, 3.0F, arg0_m93ef4c08236c788f),
      BlockBehaviour.Properties.ofLegacyCopy(AMETHYST_CLUSTER).sound(SoundType.MEDIUM_AMETHYST_BUD).lightLevel(arg0_m92ec129ce9c28507 -> 4)
   );
   public static final Block MEDIUM_AMETHYST_BUD = register(
      "medium_amethyst_bud",
      arg0_mbd877ed9a9b59fe4 -> new AmethystClusterBlock(4.0F, 3.0F, arg0_mbd877ed9a9b59fe4),
      BlockBehaviour.Properties.ofLegacyCopy(AMETHYST_CLUSTER).sound(SoundType.LARGE_AMETHYST_BUD).lightLevel(arg0_m5267117c950d4af6 -> 2)
   );
   public static final Block SMALL_AMETHYST_BUD = register(
      "small_amethyst_bud",
      arg0_mbf280bc9785c4c0d -> new AmethystClusterBlock(3.0F, 4.0F, arg0_mbf280bc9785c4c0d),
      BlockBehaviour.Properties.ofLegacyCopy(AMETHYST_CLUSTER).sound(SoundType.SMALL_AMETHYST_BUD).lightLevel(arg0_m3ae15c3a288e0951 -> 1)
   );
   public static final Block TUFF = register(
      "tuff",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_GRAY)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .sound(SoundType.TUFF)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 6.0F)
   );
   public static final Block TUFF_SLAB = register("tuff_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(TUFF));
   public static final Block TUFF_STAIRS = register(
      "tuff_stairs", arg0_m77f870fd922e80e3 -> new StairBlock(TUFF.defaultBlockState(), arg0_m77f870fd922e80e3), BlockBehaviour.Properties.ofLegacyCopy(TUFF)
   );
   public static final Block TUFF_WALL = register("tuff_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(TUFF).forceSolidOn());
   public static final Block POLISHED_TUFF = register("polished_tuff", BlockBehaviour.Properties.ofLegacyCopy(TUFF).sound(SoundType.POLISHED_TUFF));
   public static final Block POLISHED_TUFF_SLAB = register("polished_tuff_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_TUFF));
   public static final Block POLISHED_TUFF_STAIRS = register(
      "polished_tuff_stairs",
      arg0_m8d81d317b3911d78 -> new StairBlock(POLISHED_TUFF.defaultBlockState(), arg0_m8d81d317b3911d78),
      BlockBehaviour.Properties.ofLegacyCopy(POLISHED_TUFF)
   );
   public static final Block POLISHED_TUFF_WALL = register(
      "polished_tuff_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_TUFF).forceSolidOn()
   );
   public static final Block CHISELED_TUFF = register("chiseled_tuff", BlockBehaviour.Properties.ofLegacyCopy(TUFF));
   public static final Block TUFF_BRICKS = register("tuff_bricks", BlockBehaviour.Properties.ofLegacyCopy(TUFF).sound(SoundType.TUFF_BRICKS));
   public static final Block TUFF_BRICK_SLAB = register("tuff_brick_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(TUFF_BRICKS));
   public static final Block TUFF_BRICK_STAIRS = register(
      "tuff_brick_stairs",
      arg0_m09694eb38a3e0428 -> new StairBlock(TUFF_BRICKS.defaultBlockState(), arg0_m09694eb38a3e0428),
      BlockBehaviour.Properties.ofLegacyCopy(TUFF_BRICKS)
   );
   public static final Block TUFF_BRICK_WALL = register("tuff_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(TUFF_BRICKS).forceSolidOn());
   public static final Block CHISELED_TUFF_BRICKS = register("chiseled_tuff_bricks", BlockBehaviour.Properties.ofLegacyCopy(TUFF_BRICKS));
   public static final Block CALCITE = register(
      "calcite",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_WHITE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .sound(SoundType.CALCITE)
         .requiresCorrectToolForDrops()
         .strength(0.75F)
   );
   public static final Block TINTED_GLASS = register(
      "tinted_glass",
      TintedGlassBlock::new,
      BlockBehaviour.Properties.ofLegacyCopy(GLASS)
         .mapColor(MapColor.COLOR_GRAY)
         .noOcclusion()
         .isValidSpawn(Blocks::never)
         .isRedstoneConductor(Blocks::never)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
   );
   public static final Block POWDER_SNOW = register(
      "powder_snow",
      PowderSnowBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.SNOW)
         .strength(0.25F)
         .sound(SoundType.POWDER_SNOW)
         .dynamicShape()
         .noOcclusion()
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block SCULK_SENSOR = register(
      "sculk_sensor",
      SculkSensorBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_CYAN)
         .strength(1.5F)
         .sound(SoundType.SCULK_SENSOR)
         .lightLevel(arg0_mf780f7f66e1bc42f -> 1)
         .emissiveRendering(
            (arg0_m118b68d7be5d284e, arg1_m118b68d7be5d284e, arg2_m118b68d7be5d284e) -> SculkSensorBlock.getPhase(arg0_m118b68d7be5d284e)
               == SculkSensorPhase.ACTIVE
         )
   );
   public static final Block CALIBRATED_SCULK_SENSOR = register(
      "calibrated_sculk_sensor", CalibratedSculkSensorBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SCULK_SENSOR)
   );
   public static final Block SCULK = register(
      "sculk", SculkBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.2F).sound(SoundType.SCULK)
   );
   public static final Block SCULK_VEIN = register(
      "sculk_vein",
      SculkVeinBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .forceSolidOn()
         .noCollission()
         .strength(0.2F)
         .sound(SoundType.SCULK_VEIN)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SCULK_CATALYST = register(
      "sculk_catalyst",
      SculkCatalystBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_BLACK)
         .strength(3.0F, 3.0F)
         .sound(SoundType.SCULK_CATALYST)
         .lightLevel(arg0_m6de1b0815256b71a -> 6)
   );
   public static final Block SCULK_SHRIEKER = register(
      "sculk_shrieker",
      SculkShriekerBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0F, 3.0F).sound(SoundType.SCULK_SHRIEKER)
   );
   public static final Block COPPER_BLOCK = register(
      "copper_block",
      arg0_m19a6d77c25a45c2b -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.UNAFFECTED, arg0_m19a6d77c25a45c2b),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.COPPER)
   );
   public static final Block EXPOSED_COPPER = register(
      "exposed_copper",
      arg0_mf0ad54abc754b935 -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.EXPOSED, arg0_mf0ad54abc754b935),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
   );
   public static final Block WEATHERED_COPPER = register(
      "weathered_copper",
      arg0_m4555063da6b99100 -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.WEATHERED, arg0_m4555063da6b99100),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK).mapColor(MapColor.WARPED_STEM)
   );
   public static final Block OXIDIZED_COPPER = register(
      "oxidized_copper",
      arg0_mcfde05697ae6cd4c -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.OXIDIZED, arg0_mcfde05697ae6cd4c),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK).mapColor(MapColor.WARPED_NYLIUM)
   );
   public static final Block COPPER_ORE = register(
      "copper_ore",
      arg0_mad2dc40673e904d9 -> new DropExperienceBlock(ConstantInt.of(0), arg0_mad2dc40673e904d9),
      BlockBehaviour.Properties.ofLegacyCopy(IRON_ORE)
   );
   public static final Block DEEPSLATE_COPPER_ORE = register(
      "deepslate_copper_ore",
      arg0_m8a6e7ff93a294428 -> new DropExperienceBlock(ConstantInt.of(0), arg0_m8a6e7ff93a294428),
      BlockBehaviour.Properties.ofLegacyCopy(COPPER_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
   );
   public static final Block OXIDIZED_CUT_COPPER = register(
      "oxidized_cut_copper",
      arg0_mc5f63bb422d48bbb -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.OXIDIZED, arg0_mc5f63bb422d48bbb),
      BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER)
   );
   public static final Block WEATHERED_CUT_COPPER = register(
      "weathered_cut_copper",
      arg0_m6da63f3f7317bbbf -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.WEATHERED, arg0_m6da63f3f7317bbbf),
      BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER)
   );
   public static final Block EXPOSED_CUT_COPPER = register(
      "exposed_cut_copper",
      arg0_m577c2bf1417f960a -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.EXPOSED, arg0_m577c2bf1417f960a),
      BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER)
   );
   public static final Block CUT_COPPER = register(
      "cut_copper",
      arg0_me7e8e254f0a9faf5 -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.UNAFFECTED, arg0_me7e8e254f0a9faf5),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK)
   );
   public static final Block OXIDIZED_CHISELED_COPPER = register(
      "oxidized_chiseled_copper",
      arg0_m2387a31b6c455942 -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.OXIDIZED, arg0_m2387a31b6c455942),
      BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER)
   );
   public static final Block WEATHERED_CHISELED_COPPER = register(
      "weathered_chiseled_copper",
      arg0_md193994a31ffb914 -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.WEATHERED, arg0_md193994a31ffb914),
      BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER)
   );
   public static final Block EXPOSED_CHISELED_COPPER = register(
      "exposed_chiseled_copper",
      arg0_m53275f1cd69475ab -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.EXPOSED, arg0_m53275f1cd69475ab),
      BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER)
   );
   public static final Block CHISELED_COPPER = register(
      "chiseled_copper",
      arg0_m1fe2cd548e3936ec -> new WeatheringCopperFullBlock(WeatheringCopper.WeatherState.UNAFFECTED, arg0_m1fe2cd548e3936ec),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK)
   );
   public static final Block WAXED_OXIDIZED_CHISELED_COPPER = register(
      "waxed_oxidized_chiseled_copper", BlockBehaviour.Properties.ofFullCopy(OXIDIZED_CHISELED_COPPER)
   );
   public static final Block WAXED_WEATHERED_CHISELED_COPPER = register(
      "waxed_weathered_chiseled_copper", BlockBehaviour.Properties.ofFullCopy(WEATHERED_CHISELED_COPPER)
   );
   public static final Block WAXED_EXPOSED_CHISELED_COPPER = register(
      "waxed_exposed_chiseled_copper", BlockBehaviour.Properties.ofFullCopy(EXPOSED_CHISELED_COPPER)
   );
   public static final Block WAXED_CHISELED_COPPER = register("waxed_chiseled_copper", BlockBehaviour.Properties.ofFullCopy(CHISELED_COPPER));
   public static final Block OXIDIZED_CUT_COPPER_STAIRS = register(
      "oxidized_cut_copper_stairs",
      arg0_mf45f8398e64451cc -> new WeatheringCopperStairBlock(
         WeatheringCopper.WeatherState.OXIDIZED, OXIDIZED_CUT_COPPER.defaultBlockState(), arg0_mf45f8398e64451cc
      ),
      BlockBehaviour.Properties.ofFullCopy(OXIDIZED_CUT_COPPER)
   );
   public static final Block WEATHERED_CUT_COPPER_STAIRS = register(
      "weathered_cut_copper_stairs",
      arg0_m3fb51597d26f6517 -> new WeatheringCopperStairBlock(
         WeatheringCopper.WeatherState.WEATHERED, WEATHERED_CUT_COPPER.defaultBlockState(), arg0_m3fb51597d26f6517
      ),
      BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER)
   );
   public static final Block EXPOSED_CUT_COPPER_STAIRS = register(
      "exposed_cut_copper_stairs",
      arg0_md10c008e920c7c0c -> new WeatheringCopperStairBlock(
         WeatheringCopper.WeatherState.EXPOSED, EXPOSED_CUT_COPPER.defaultBlockState(), arg0_md10c008e920c7c0c
      ),
      BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER)
   );
   public static final Block CUT_COPPER_STAIRS = register(
      "cut_copper_stairs",
      arg0_mbcfedb9000dc50b7 -> new WeatheringCopperStairBlock(WeatheringCopper.WeatherState.UNAFFECTED, CUT_COPPER.defaultBlockState(), arg0_mbcfedb9000dc50b7),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK)
   );
   public static final Block OXIDIZED_CUT_COPPER_SLAB = register(
      "oxidized_cut_copper_slab",
      arg0_m9e8a88369812a3a2 -> new WeatheringCopperSlabBlock(WeatheringCopper.WeatherState.OXIDIZED, arg0_m9e8a88369812a3a2),
      BlockBehaviour.Properties.ofFullCopy(OXIDIZED_CUT_COPPER)
   );
   public static final Block WEATHERED_CUT_COPPER_SLAB = register(
      "weathered_cut_copper_slab",
      arg0_m8d08206b0b7f2a58 -> new WeatheringCopperSlabBlock(WeatheringCopper.WeatherState.WEATHERED, arg0_m8d08206b0b7f2a58),
      BlockBehaviour.Properties.ofFullCopy(WEATHERED_CUT_COPPER)
   );
   public static final Block EXPOSED_CUT_COPPER_SLAB = register(
      "exposed_cut_copper_slab",
      arg0_mc1e23b63e63f1294 -> new WeatheringCopperSlabBlock(WeatheringCopper.WeatherState.EXPOSED, arg0_mc1e23b63e63f1294),
      BlockBehaviour.Properties.ofFullCopy(EXPOSED_CUT_COPPER)
   );
   public static final Block CUT_COPPER_SLAB = register(
      "cut_copper_slab",
      arg0_m5652e10e95127e02 -> new WeatheringCopperSlabBlock(WeatheringCopper.WeatherState.UNAFFECTED, arg0_m5652e10e95127e02),
      BlockBehaviour.Properties.ofFullCopy(CUT_COPPER)
   );
   public static final Block WAXED_COPPER_BLOCK = register("waxed_copper_block", BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK));
   public static final Block WAXED_WEATHERED_COPPER = register("waxed_weathered_copper", BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER));
   public static final Block WAXED_EXPOSED_COPPER = register("waxed_exposed_copper", BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER));
   public static final Block WAXED_OXIDIZED_COPPER = register("waxed_oxidized_copper", BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER));
   public static final Block WAXED_OXIDIZED_CUT_COPPER = register("waxed_oxidized_cut_copper", BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER));
   public static final Block WAXED_WEATHERED_CUT_COPPER = register("waxed_weathered_cut_copper", BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER));
   public static final Block WAXED_EXPOSED_CUT_COPPER = register("waxed_exposed_cut_copper", BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER));
   public static final Block WAXED_CUT_COPPER = register("waxed_cut_copper", BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK));
   public static final Block WAXED_OXIDIZED_CUT_COPPER_STAIRS = registerStair("waxed_oxidized_cut_copper_stairs", WAXED_OXIDIZED_CUT_COPPER);
   public static final Block WAXED_WEATHERED_CUT_COPPER_STAIRS = registerStair("waxed_weathered_cut_copper_stairs", WAXED_WEATHERED_CUT_COPPER);
   public static final Block WAXED_EXPOSED_CUT_COPPER_STAIRS = registerStair("waxed_exposed_cut_copper_stairs", WAXED_EXPOSED_CUT_COPPER);
   public static final Block WAXED_CUT_COPPER_STAIRS = registerStair("waxed_cut_copper_stairs", WAXED_CUT_COPPER);
   public static final Block WAXED_OXIDIZED_CUT_COPPER_SLAB = register(
      "waxed_oxidized_cut_copper_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(WAXED_OXIDIZED_CUT_COPPER).requiresCorrectToolForDrops()
   );
   public static final Block WAXED_WEATHERED_CUT_COPPER_SLAB = register(
      "waxed_weathered_cut_copper_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(WAXED_WEATHERED_CUT_COPPER).requiresCorrectToolForDrops()
   );
   public static final Block WAXED_EXPOSED_CUT_COPPER_SLAB = register(
      "waxed_exposed_cut_copper_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(WAXED_EXPOSED_CUT_COPPER).requiresCorrectToolForDrops()
   );
   public static final Block WAXED_CUT_COPPER_SLAB = register(
      "waxed_cut_copper_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(WAXED_CUT_COPPER).requiresCorrectToolForDrops()
   );
   public static final Block COPPER_DOOR = register(
      "copper_door",
      arg0_m67a5506c520a77c8 -> new WeatheringCopperDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.UNAFFECTED, arg0_m67a5506c520a77c8),
      BlockBehaviour.Properties.of().mapColor(COPPER_BLOCK.defaultMapColor()).strength(3.0F, 6.0F).noOcclusion().pushReaction(PushReaction.DESTROY)
   );
   public static final Block EXPOSED_COPPER_DOOR = register(
      "exposed_copper_door",
      arg0_mf8d413e0b0c77647 -> new WeatheringCopperDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.EXPOSED, arg0_mf8d413e0b0c77647),
      BlockBehaviour.Properties.ofFullCopy(COPPER_DOOR).mapColor(EXPOSED_COPPER.defaultMapColor())
   );
   public static final Block OXIDIZED_COPPER_DOOR = register(
      "oxidized_copper_door",
      arg0_me7888e56ec5e8b27 -> new WeatheringCopperDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.OXIDIZED, arg0_me7888e56ec5e8b27),
      BlockBehaviour.Properties.ofFullCopy(COPPER_DOOR).mapColor(OXIDIZED_COPPER.defaultMapColor())
   );
   public static final Block WEATHERED_COPPER_DOOR = register(
      "weathered_copper_door",
      arg0_m02aee2b2f44cd41d -> new WeatheringCopperDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.WEATHERED, arg0_m02aee2b2f44cd41d),
      BlockBehaviour.Properties.ofFullCopy(COPPER_DOOR).mapColor(WEATHERED_COPPER.defaultMapColor())
   );
   public static final Block WAXED_COPPER_DOOR = register(
      "waxed_copper_door",
      arg0_mbc6274cd84f73c60 -> new DoorBlock(BlockSetType.COPPER, arg0_mbc6274cd84f73c60),
      BlockBehaviour.Properties.ofFullCopy(COPPER_DOOR)
   );
   public static final Block WAXED_EXPOSED_COPPER_DOOR = register(
      "waxed_exposed_copper_door",
      arg0_m8b1b806496110ce7 -> new DoorBlock(BlockSetType.COPPER, arg0_m8b1b806496110ce7),
      BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER_DOOR)
   );
   public static final Block WAXED_OXIDIZED_COPPER_DOOR = register(
      "waxed_oxidized_copper_door",
      arg0_m7a32030079fab6d2 -> new DoorBlock(BlockSetType.COPPER, arg0_m7a32030079fab6d2),
      BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER_DOOR)
   );
   public static final Block WAXED_WEATHERED_COPPER_DOOR = register(
      "waxed_weathered_copper_door",
      arg0_m3e2c455f7ab77fad -> new DoorBlock(BlockSetType.COPPER, arg0_m3e2c455f7ab77fad),
      BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER_DOOR)
   );
   public static final Block COPPER_TRAPDOOR = register(
      "copper_trapdoor",
      arg0_m28c8e40325582974 -> new WeatheringCopperTrapDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.UNAFFECTED, arg0_m28c8e40325582974),
      BlockBehaviour.Properties.of()
         .mapColor(COPPER_BLOCK.defaultMapColor())
         .strength(3.0F, 6.0F)
         .requiresCorrectToolForDrops()
         .noOcclusion()
         .isValidSpawn(Blocks::never)
   );
   public static final Block EXPOSED_COPPER_TRAPDOOR = register(
      "exposed_copper_trapdoor",
      arg0_mbf5f3ab5077708b9 -> new WeatheringCopperTrapDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.EXPOSED, arg0_mbf5f3ab5077708b9),
      BlockBehaviour.Properties.ofFullCopy(COPPER_TRAPDOOR).mapColor(EXPOSED_COPPER.defaultMapColor())
   );
   public static final Block OXIDIZED_COPPER_TRAPDOOR = register(
      "oxidized_copper_trapdoor",
      arg0_m946351e2fcc2c38a -> new WeatheringCopperTrapDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.OXIDIZED, arg0_m946351e2fcc2c38a),
      BlockBehaviour.Properties.ofFullCopy(COPPER_TRAPDOOR).mapColor(OXIDIZED_COPPER.defaultMapColor())
   );
   public static final Block WEATHERED_COPPER_TRAPDOOR = register(
      "weathered_copper_trapdoor",
      arg0_m30bddaae47c6e4fa -> new WeatheringCopperTrapDoorBlock(BlockSetType.COPPER, WeatheringCopper.WeatherState.WEATHERED, arg0_m30bddaae47c6e4fa),
      BlockBehaviour.Properties.ofFullCopy(COPPER_TRAPDOOR).mapColor(WEATHERED_COPPER.defaultMapColor())
   );
   public static final Block WAXED_COPPER_TRAPDOOR = register(
      "waxed_copper_trapdoor",
      arg0_m98f64b9f408fa7aa -> new TrapDoorBlock(BlockSetType.COPPER, arg0_m98f64b9f408fa7aa),
      BlockBehaviour.Properties.ofFullCopy(COPPER_TRAPDOOR)
   );
   public static final Block WAXED_EXPOSED_COPPER_TRAPDOOR = register(
      "waxed_exposed_copper_trapdoor",
      arg0_mdb6f808ba9e2a183 -> new TrapDoorBlock(BlockSetType.COPPER, arg0_mdb6f808ba9e2a183),
      BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER_TRAPDOOR)
   );
   public static final Block WAXED_OXIDIZED_COPPER_TRAPDOOR = register(
      "waxed_oxidized_copper_trapdoor",
      arg0_m5939b6beb77ab059 -> new TrapDoorBlock(BlockSetType.COPPER, arg0_m5939b6beb77ab059),
      BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER_TRAPDOOR)
   );
   public static final Block WAXED_WEATHERED_COPPER_TRAPDOOR = register(
      "waxed_weathered_copper_trapdoor",
      arg0_m76c2fa27fd128a9d -> new TrapDoorBlock(BlockSetType.COPPER, arg0_m76c2fa27fd128a9d),
      BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER_TRAPDOOR)
   );
   public static final Block COPPER_GRATE = register(
      "copper_grate",
      arg0_m15b4a047b36fef17 -> new WeatheringCopperGrateBlock(WeatheringCopper.WeatherState.UNAFFECTED, arg0_m15b4a047b36fef17),
      BlockBehaviour.Properties.of()
         .strength(3.0F, 6.0F)
         .sound(SoundType.COPPER_GRATE)
         .mapColor(MapColor.COLOR_ORANGE)
         .noOcclusion()
         .requiresCorrectToolForDrops()
         .isValidSpawn(Blocks::never)
         .isRedstoneConductor(Blocks::never)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
   );
   public static final Block EXPOSED_COPPER_GRATE = register(
      "exposed_copper_grate",
      arg0_m1769d68a356a2d0b -> new WeatheringCopperGrateBlock(WeatheringCopper.WeatherState.EXPOSED, arg0_m1769d68a356a2d0b),
      BlockBehaviour.Properties.ofFullCopy(COPPER_GRATE).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
   );
   public static final Block WEATHERED_COPPER_GRATE = register(
      "weathered_copper_grate",
      arg0_m78dc0a10a0394d79 -> new WeatheringCopperGrateBlock(WeatheringCopper.WeatherState.WEATHERED, arg0_m78dc0a10a0394d79),
      BlockBehaviour.Properties.ofFullCopy(COPPER_GRATE).mapColor(MapColor.WARPED_STEM)
   );
   public static final Block OXIDIZED_COPPER_GRATE = register(
      "oxidized_copper_grate",
      arg0_mfdb1f2df9fb805e8 -> new WeatheringCopperGrateBlock(WeatheringCopper.WeatherState.OXIDIZED, arg0_mfdb1f2df9fb805e8),
      BlockBehaviour.Properties.ofFullCopy(COPPER_GRATE).mapColor(MapColor.WARPED_NYLIUM)
   );
   public static final Block WAXED_COPPER_GRATE = register(
      "waxed_copper_grate", WaterloggedTransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(COPPER_GRATE)
   );
   public static final Block WAXED_EXPOSED_COPPER_GRATE = register(
      "waxed_exposed_copper_grate", WaterloggedTransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER_GRATE)
   );
   public static final Block WAXED_WEATHERED_COPPER_GRATE = register(
      "waxed_weathered_copper_grate", WaterloggedTransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER_GRATE)
   );
   public static final Block WAXED_OXIDIZED_COPPER_GRATE = register(
      "waxed_oxidized_copper_grate", WaterloggedTransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER_GRATE)
   );
   public static final Block COPPER_BULB = register(
      "copper_bulb",
      arg0_m7567bae07a6b7483 -> new WeatheringCopperBulbBlock(WeatheringCopper.WeatherState.UNAFFECTED, arg0_m7567bae07a6b7483),
      BlockBehaviour.Properties.of()
         .mapColor(COPPER_BLOCK.defaultMapColor())
         .strength(3.0F, 6.0F)
         .sound(SoundType.COPPER_BULB)
         .requiresCorrectToolForDrops()
         .isRedstoneConductor(Blocks::never)
         .lightLevel(litBlockEmission(15))
   );
   public static final Block EXPOSED_COPPER_BULB = register(
      "exposed_copper_bulb",
      arg0_m9aee164a32eff625 -> new WeatheringCopperBulbBlock(WeatheringCopper.WeatherState.EXPOSED, arg0_m9aee164a32eff625),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BULB).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).lightLevel(litBlockEmission(12))
   );
   public static final Block WEATHERED_COPPER_BULB = register(
      "weathered_copper_bulb",
      arg0_m905ae47065cbc5fa -> new WeatheringCopperBulbBlock(WeatheringCopper.WeatherState.WEATHERED, arg0_m905ae47065cbc5fa),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BULB).mapColor(MapColor.WARPED_STEM).lightLevel(litBlockEmission(8))
   );
   public static final Block OXIDIZED_COPPER_BULB = register(
      "oxidized_copper_bulb",
      arg0_m105dab870d155566 -> new WeatheringCopperBulbBlock(WeatheringCopper.WeatherState.OXIDIZED, arg0_m105dab870d155566),
      BlockBehaviour.Properties.ofFullCopy(COPPER_BULB).mapColor(MapColor.WARPED_NYLIUM).lightLevel(litBlockEmission(4))
   );
   public static final Block WAXED_COPPER_BULB = register("waxed_copper_bulb", CopperBulbBlock::new, BlockBehaviour.Properties.ofFullCopy(COPPER_BULB));
   public static final Block WAXED_EXPOSED_COPPER_BULB = register(
      "waxed_exposed_copper_bulb", CopperBulbBlock::new, BlockBehaviour.Properties.ofFullCopy(EXPOSED_COPPER_BULB)
   );
   public static final Block WAXED_WEATHERED_COPPER_BULB = register(
      "waxed_weathered_copper_bulb", CopperBulbBlock::new, BlockBehaviour.Properties.ofFullCopy(WEATHERED_COPPER_BULB)
   );
   public static final Block WAXED_OXIDIZED_COPPER_BULB = register(
      "waxed_oxidized_copper_bulb", CopperBulbBlock::new, BlockBehaviour.Properties.ofFullCopy(OXIDIZED_COPPER_BULB)
   );
   public static final Block LIGHTNING_ROD = register(
      "lightning_rod",
      LightningRodBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .forceSolidOn()
         .requiresCorrectToolForDrops()
         .strength(3.0F, 6.0F)
         .sound(SoundType.COPPER)
         .noOcclusion()
   );
   public static final Block POINTED_DRIPSTONE = register(
      "pointed_dripstone",
      PointedDripstoneBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_BROWN)
         .forceSolidOn()
         .instrument(NoteBlockInstrument.BASEDRUM)
         .noOcclusion()
         .sound(SoundType.POINTED_DRIPSTONE)
         .randomTicks()
         .strength(1.5F, 3.0F)
         .dynamicShape()
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never)
   );
   public static final Block DRIPSTONE_BLOCK = register(
      "dripstone_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.TERRACOTTA_BROWN)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .sound(SoundType.DRIPSTONE_BLOCK)
         .requiresCorrectToolForDrops()
         .strength(1.5F, 1.0F)
   );
   public static final Block CAVE_VINES = register(
      "cave_vines",
      CaveVinesBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .randomTicks()
         .noCollission()
         .lightLevel(CaveVines.emission(14))
         .instabreak()
         .sound(SoundType.CAVE_VINES)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block CAVE_VINES_PLANT = register(
      "cave_vines_plant",
      CaveVinesPlantBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .lightLevel(CaveVines.emission(14))
         .instabreak()
         .sound(SoundType.CAVE_VINES)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block SPORE_BLOSSOM = register(
      "spore_blossom",
      SporeBlossomBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).instabreak().noCollission().sound(SoundType.SPORE_BLOSSOM).pushReaction(PushReaction.DESTROY)
   );
   public static final Block AZALEA = register(
      "azalea",
      AzaleaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .forceSolidOff()
         .instabreak()
         .sound(SoundType.AZALEA)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block FLOWERING_AZALEA = register(
      "flowering_azalea",
      AzaleaBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .forceSolidOff()
         .instabreak()
         .sound(SoundType.FLOWERING_AZALEA)
         .noOcclusion()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block MOSS_CARPET = register(
      "moss_carpet",
      CarpetBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1F).sound(SoundType.MOSS_CARPET).pushReaction(PushReaction.DESTROY)
   );
   public static final Block PINK_PETALS = register(
      "pink_petals",
      PinkPetalsBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().sound(SoundType.PINK_PETALS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block MOSS_BLOCK = register(
      "moss_block",
      arg0_me724b3ff7d17ff36 -> new BonemealableFeaturePlacerBlock(CaveFeatures.MOSS_PATCH_BONEMEAL, arg0_me724b3ff7d17ff36),
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1F).sound(SoundType.MOSS).pushReaction(PushReaction.DESTROY)
   );
   public static final Block BIG_DRIPLEAF = register(
      "big_dripleaf",
      BigDripleafBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).forceSolidOff().strength(0.1F).sound(SoundType.BIG_DRIPLEAF).pushReaction(PushReaction.DESTROY)
   );
   public static final Block BIG_DRIPLEAF_STEM = register(
      "big_dripleaf_stem",
      BigDripleafStemBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().strength(0.1F).sound(SoundType.BIG_DRIPLEAF).pushReaction(PushReaction.DESTROY)
   );
   public static final Block SMALL_DRIPLEAF = register(
      "small_dripleaf",
      SmallDripleafBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .noCollission()
         .instabreak()
         .sound(SoundType.SMALL_DRIPLEAF)
         .offsetType(BlockBehaviour.OffsetType.XYZ)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block HANGING_ROOTS = register(
      "hanging_roots",
      HangingRootsBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DIRT)
         .replaceable()
         .noCollission()
         .instabreak()
         .sound(SoundType.HANGING_ROOTS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block ROOTED_DIRT = register(
      "rooted_dirt", RootedDirtBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5F).sound(SoundType.ROOTED_DIRT)
   );
   public static final Block MUD = register(
      "mud",
      MudBlock::new,
      BlockBehaviour.Properties.ofLegacyCopy(DIRT)
         .mapColor(MapColor.TERRACOTTA_CYAN)
         .isValidSpawn(Blocks::always)
         .isRedstoneConductor(Blocks::always)
         .isViewBlocking(Blocks::always)
         .isSuffocating(Blocks::always)
         .sound(SoundType.MUD)
   );
   public static final Block DEEPSLATE = register(
      "deepslate",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.DEEPSLATE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(3.0F, 6.0F)
         .sound(SoundType.DEEPSLATE)
   );
   public static final Block COBBLED_DEEPSLATE = register("cobbled_deepslate", BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE).strength(3.5F, 6.0F));
   public static final Block COBBLED_DEEPSLATE_STAIRS = registerLegacyStair("cobbled_deepslate_stairs", COBBLED_DEEPSLATE);
   public static final Block COBBLED_DEEPSLATE_SLAB = register(
      "cobbled_deepslate_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE)
   );
   public static final Block COBBLED_DEEPSLATE_WALL = register(
      "cobbled_deepslate_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).forceSolidOn()
   );
   public static final Block POLISHED_DEEPSLATE = register(
      "polished_deepslate", BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(SoundType.POLISHED_DEEPSLATE)
   );
   public static final Block POLISHED_DEEPSLATE_STAIRS = registerLegacyStair("polished_deepslate_stairs", POLISHED_DEEPSLATE);
   public static final Block POLISHED_DEEPSLATE_SLAB = register(
      "polished_deepslate_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_DEEPSLATE)
   );
   public static final Block POLISHED_DEEPSLATE_WALL = register(
      "polished_deepslate_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_DEEPSLATE).forceSolidOn()
   );
   public static final Block DEEPSLATE_TILES = register(
      "deepslate_tiles", BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(SoundType.DEEPSLATE_TILES)
   );
   public static final Block DEEPSLATE_TILE_STAIRS = registerLegacyStair("deepslate_tile_stairs", DEEPSLATE_TILES);
   public static final Block DEEPSLATE_TILE_SLAB = register("deepslate_tile_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_TILES));
   public static final Block DEEPSLATE_TILE_WALL = register(
      "deepslate_tile_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_TILES).forceSolidOn()
   );
   public static final Block DEEPSLATE_BRICKS = register(
      "deepslate_bricks", BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(SoundType.DEEPSLATE_BRICKS)
   );
   public static final Block DEEPSLATE_BRICK_STAIRS = registerLegacyStair("deepslate_brick_stairs", DEEPSLATE_BRICKS);
   public static final Block DEEPSLATE_BRICK_SLAB = register("deepslate_brick_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_BRICKS));
   public static final Block DEEPSLATE_BRICK_WALL = register(
      "deepslate_brick_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_BRICKS).forceSolidOn()
   );
   public static final Block CHISELED_DEEPSLATE = register(
      "chiseled_deepslate", BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(SoundType.DEEPSLATE_BRICKS)
   );
   public static final Block CRACKED_DEEPSLATE_BRICKS = register("cracked_deepslate_bricks", BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_BRICKS));
   public static final Block CRACKED_DEEPSLATE_TILES = register("cracked_deepslate_tiles", BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_TILES));
   public static final Block INFESTED_DEEPSLATE = register(
      "infested_deepslate",
      arg0_m722873285f1fdafe -> new InfestedRotatedPillarBlock(DEEPSLATE, arg0_m722873285f1fdafe),
      BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE)
   );
   public static final Block SMOOTH_BASALT = register("smooth_basalt", BlockBehaviour.Properties.ofLegacyCopy(BASALT));
   public static final Block RAW_IRON_BLOCK = register(
      "raw_iron_block",
      BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F)
   );
   public static final Block RAW_COPPER_BLOCK = register(
      "raw_copper_block",
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_ORANGE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .requiresCorrectToolForDrops()
         .strength(5.0F, 6.0F)
   );
   public static final Block RAW_GOLD_BLOCK = register(
      "raw_gold_block",
      BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F)
   );
   public static final Block POTTED_AZALEA = register(
      "potted_azalea_bush", arg0_md64a853c9e22c792 -> new FlowerPotBlock(AZALEA, arg0_md64a853c9e22c792), flowerPotProperties()
   );
   public static final Block POTTED_FLOWERING_AZALEA = register(
      "potted_flowering_azalea_bush", arg0_m61721fa6f8abd8a1 -> new FlowerPotBlock(FLOWERING_AZALEA, arg0_m61721fa6f8abd8a1), flowerPotProperties()
   );
   public static final Block OCHRE_FROGLIGHT = register(
      "ochre_froglight",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.3F).lightLevel(arg0_m4d5badde254d1686 -> 15).sound(SoundType.FROGLIGHT)
   );
   public static final Block VERDANT_FROGLIGHT = register(
      "verdant_froglight",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).strength(0.3F).lightLevel(arg0_md8b745b8dd8e603e -> 15).sound(SoundType.FROGLIGHT)
   );
   public static final Block PEARLESCENT_FROGLIGHT = register(
      "pearlescent_froglight",
      RotatedPillarBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.3F).lightLevel(arg0_mc22af80ae7c36222 -> 15).sound(SoundType.FROGLIGHT)
   );
   public static final Block FROGSPAWN = register(
      "frogspawn",
      FrogspawnBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.WATER)
         .instabreak()
         .noOcclusion()
         .noCollission()
         .sound(SoundType.FROGSPAWN)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block REINFORCED_DEEPSLATE = register(
      "reinforced_deepslate",
      BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.DEEPSLATE).strength(55.0F, 1200.0F)
   );
   public static final Block DECORATED_POT = register(
      "decorated_pot",
      DecoratedPotBlock::new,
      BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(0.0F, 0.0F).pushReaction(PushReaction.DESTROY).noOcclusion()
   );
   public static final Block CRAFTER = register("crafter", CrafterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 3.5F));
   public static final Block TRIAL_SPAWNER = register(
      "trial_spawner",
      TrialSpawnerBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .lightLevel(arg0_m782983c523e6468c -> arg0_m782983c523e6468c.getValue(TrialSpawnerBlock.STATE).lightLevel())
         .strength(50.0F)
         .sound(SoundType.TRIAL_SPAWNER)
         .isViewBlocking(Blocks::never)
         .noOcclusion()
   );
   public static final Block VAULT = register(
      "vault",
      VaultBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .instrument(NoteBlockInstrument.BASEDRUM)
         .noOcclusion()
         .sound(SoundType.VAULT)
         .lightLevel(arg0_m2e2c9ab891602289 -> arg0_m2e2c9ab891602289.getValue(VaultBlock.STATE).lightLevel())
         .strength(50.0F)
         .isViewBlocking(Blocks::never)
   );
   public static final Block HEAVY_CORE = register(
      "heavy_core",
      HeavyCoreBlock::new,
      BlockBehaviour.Properties.of()
         .mapColor(MapColor.METAL)
         .instrument(NoteBlockInstrument.SNARE)
         .sound(SoundType.HEAVY_CORE)
         .strength(10.0F)
         .pushReaction(PushReaction.NORMAL)
         .explosionResistance(1200.0F)
   );
   public static final Block PALE_MOSS_BLOCK = register(
      "pale_moss_block",
      arg0_m087b6829e7396ecb -> new BonemealableFeaturePlacerBlock(VegetationFeatures.PALE_MOSS_PATCH_BONEMEAL, arg0_m087b6829e7396ecb),
      BlockBehaviour.Properties.of()
         .ignitedByLava()
         .mapColor(MapColor.COLOR_LIGHT_GRAY)
         .strength(0.1F)
         .sound(SoundType.MOSS)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PALE_MOSS_CARPET = register(
      "pale_moss_carpet",
      MossyCarpetBlock::new,
      BlockBehaviour.Properties.of()
         .ignitedByLava()
         .mapColor(PALE_MOSS_BLOCK.defaultMapColor())
         .strength(0.1F)
         .sound(SoundType.MOSS_CARPET)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block PALE_HANGING_MOSS = register(
      "pale_hanging_moss",
      HangingMossBlock::new,
      BlockBehaviour.Properties.of()
         .ignitedByLava()
         .mapColor(PALE_MOSS_BLOCK.defaultMapColor())
         .noCollission()
         .sound(SoundType.MOSS_CARPET)
         .pushReaction(PushReaction.DESTROY)
   );
   public static final Block OPEN_EYEBLOSSOM = register(
      "open_eyeblossom",
      arg0_m8c0ef9844c3c7098 -> new EyeblossomBlock(EyeblossomBlock.Type.OPEN, arg0_m8c0ef9844c3c7098),
      BlockBehaviour.Properties.of()
         .mapColor(CREAKING_HEART.defaultMapColor())
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
         .randomTicks()
   );
   public static final Block CLOSED_EYEBLOSSOM = register(
      "closed_eyeblossom",
      arg0_m04f22f3f84e3307a -> new EyeblossomBlock(EyeblossomBlock.Type.CLOSED, arg0_m04f22f3f84e3307a),
      BlockBehaviour.Properties.of()
         .mapColor(PALE_OAK_LEAVES.defaultMapColor())
         .noCollission()
         .instabreak()
         .sound(SoundType.GRASS)
         .offsetType(BlockBehaviour.OffsetType.XZ)
         .pushReaction(PushReaction.DESTROY)
         .randomTicks()
   );
   public static final Block POTTED_OPEN_EYEBLOSSOM = register(
      "potted_open_eyeblossom", arg0_m514ef01ef60d792a -> new FlowerPotBlock(OPEN_EYEBLOSSOM, arg0_m514ef01ef60d792a), flowerPotProperties().randomTicks()
   );
   public static final Block POTTED_CLOSED_EYEBLOSSOM = register(
      "potted_closed_eyeblossom", arg0_m8ce4e74b97a01f4d -> new FlowerPotBlock(CLOSED_EYEBLOSSOM, arg0_m8ce4e74b97a01f4d), flowerPotProperties().randomTicks()
   );

   private static boolean always(BlockState arg0_m4e10a234972a8995, BlockGetter arg1_m4e10a234972a8995, BlockPos arg2_m4e10a234972a8995) {
      return true;
   }

   private static ResourceKey<Block> vanillaBlockId(String arg0_m9d503896ffc8539c) {
      return ResourceKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace(arg0_m9d503896ffc8539c));
   }

   private static ToIntFunction<BlockState> litBlockEmission(int arg0_m0e7e4271ca7a486f) {
      return arg1_m716fdf6dce20037f -> arg1_m716fdf6dce20037f.getValue(BlockStateProperties.LIT) ? arg0_m0e7e4271ca7a486f : 0;
   }

   private static boolean never(BlockState arg0_meea8ef9c890c6f37, BlockGetter arg1_meea8ef9c890c6f37, BlockPos arg2_meea8ef9c890c6f37) {
      return false;
   }

   private static Function<BlockState, MapColor> waterloggedMapColor(MapColor arg0_mc99d1527016860e1) {
      return arg1_m9863e313bcb79e84 -> arg1_m9863e313bcb79e84.getValue(BlockStateProperties.WATERLOGGED) ? MapColor.WATER : arg0_mc99d1527016860e1;
   }

   @Deprecated
   private static Block registerLegacyStair(String arg0_ma21c356b36e2d18c, Block arg1_ma21c356b36e2d18c) {
      return register(
         arg0_ma21c356b36e2d18c,
         arg1_me6b9ba67b41e1253 -> new StairBlock(arg1_ma21c356b36e2d18c.defaultBlockState(), arg1_me6b9ba67b41e1253),
         BlockBehaviour.Properties.ofLegacyCopy(arg1_ma21c356b36e2d18c)
      );
   }

   private static BlockBehaviour.Properties buttonProperties() {
      return BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY);
   }

   static {
      for (Block local1_1_m66de95e6c3fe4f8f : BuiltInRegistries.BLOCK) {
         for (BlockState local3_3_m66de95e6c3fe4f8f : local1_1_m66de95e6c3fe4f8f.getStateDefinition().getPossibleStates()) {
            Block.BLOCK_STATE_REGISTRY.add(local3_3_m66de95e6c3fe4f8f);
            local3_3_m66de95e6c3fe4f8f.initCache();
         }
      }
   }

   private static Block register(
      ResourceKey<Block> arg0_m29258364dfcae7a8,
      Function<BlockBehaviour.Properties, Block> arg1_m29258364dfcae7a8,
      BlockBehaviour.Properties arg2_m29258364dfcae7a8
   ) {
      Block local3_1_m29258364dfcae7a8 = arg1_m29258364dfcae7a8.apply(arg2_m29258364dfcae7a8.setId(arg0_m29258364dfcae7a8));
      return Registry.register(BuiltInRegistries.BLOCK, arg0_m29258364dfcae7a8, local3_1_m29258364dfcae7a8);
   }

   private static Block registerStainedGlass(String arg0_m8bc1e3c91b7b2460, DyeColor arg1_m8bc1e3c91b7b2460) {
      return register(
         arg0_m8bc1e3c91b7b2460,
         arg1_mef8d99940f363749 -> new StainedGlassBlock(arg1_m8bc1e3c91b7b2460, arg1_mef8d99940f363749),
         BlockBehaviour.Properties.of()
            .mapColor(arg1_m8bc1e3c91b7b2460)
            .instrument(NoteBlockInstrument.HAT)
            .strength(0.3F)
            .sound(SoundType.GLASS)
            .noOcclusion()
            .isValidSpawn(Blocks::never)
            .isRedstoneConductor(Blocks::never)
            .isSuffocating(Blocks::never)
            .isViewBlocking(Blocks::never)
      );
   }

   private static Block register(String arg0_m8783e409ed4e4344, BlockBehaviour.Properties arg1_m8783e409ed4e4344) {
      return register(arg0_m8783e409ed4e4344, Block::new, arg1_m8783e409ed4e4344);
   }

   private static Boolean ocelotOrParrot(
      BlockState arg0_m34a6aba6c9efaa3b, BlockGetter arg1_m34a6aba6c9efaa3b, BlockPos arg2_m34a6aba6c9efaa3b, EntityType<?> arg3_m34a6aba6c9efaa3b
   ) {
      return arg3_m34a6aba6c9efaa3b == EntityType.OCELOT || arg3_m34a6aba6c9efaa3b == EntityType.PARROT;
   }

   private static Block register(ResourceKey<Block> arg0_m7801d21d80380b58, BlockBehaviour.Properties arg1_m7801d21d80380b58) {
      return register(arg0_m7801d21d80380b58, Block::new, arg1_m7801d21d80380b58);
   }

   private static BlockBehaviour.Properties flowerPotProperties() {
      return BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY);
   }

   private static BlockBehaviour.Properties logProperties(MapColor arg0_m8290dce165b0f761, MapColor arg1_m8290dce165b0f761, SoundType arg2_m8290dce165b0f761) {
      return BlockBehaviour.Properties.of()
         .mapColor(
            arg2_m32045755b397d175 -> arg2_m32045755b397d175.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y
               ? arg0_m8290dce165b0f761
               : arg1_m8290dce165b0f761
         )
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(arg2_m8290dce165b0f761)
         .ignitedByLava();
   }

   private static BlockBehaviour.Properties leavesProperties(SoundType arg0_m6a4624a48e17a016) {
      return BlockBehaviour.Properties.of()
         .mapColor(MapColor.PLANT)
         .strength(0.2F)
         .randomTicks()
         .sound(arg0_m6a4624a48e17a016)
         .noOcclusion()
         .isValidSpawn(Blocks::ocelotOrParrot)
         .isSuffocating(Blocks::never)
         .isViewBlocking(Blocks::never)
         .ignitedByLava()
         .pushReaction(PushReaction.DESTROY)
         .isRedstoneConductor(Blocks::never);
   }

   private static Block registerBed(String arg0_m0e5b8da0719bd161, DyeColor arg1_m0e5b8da0719bd161) {
      return register(
         arg0_m0e5b8da0719bd161,
         arg1_m6e46e85026ee5822 -> new BedBlock(arg1_m0e5b8da0719bd161, arg1_m6e46e85026ee5822),
         BlockBehaviour.Properties.of()
            .mapColor(
               arg1_m3ccd0e79c3024d94 -> arg1_m3ccd0e79c3024d94.getValue(BedBlock.PART) == BedPart.FOOT ? arg1_m0e5b8da0719bd161.getMapColor() : MapColor.WOOL
            )
            .sound(SoundType.WOOD)
            .strength(0.2F)
            .noOcclusion()
            .ignitedByLava()
            .pushReaction(PushReaction.DESTROY)
      );
   }

   private static BlockBehaviour.Properties shulkerBoxProperties(MapColor arg0_mc8994027a2c5fa6a) {
      return BlockBehaviour.Properties.of()
         .mapColor(arg0_mc8994027a2c5fa6a)
         .forceSolidOn()
         .strength(2.0F)
         .dynamicShape()
         .noOcclusion()
         .isSuffocating(NOT_CLOSED_SHULKER)
         .isViewBlocking(NOT_CLOSED_SHULKER)
         .pushReaction(PushReaction.DESTROY);
   }

   private static BlockBehaviour.Properties wallVariant(Block arg0_mc62de3c81e9fdbe8, boolean arg1_mc62de3c81e9fdbe8) {
      BlockBehaviour.Properties local2_1_mc62de3c81e9fdbe8 = arg0_mc62de3c81e9fdbe8.properties();
      BlockBehaviour.Properties local3_2_mc62de3c81e9fdbe8 = BlockBehaviour.Properties.of().overrideLootTable(arg0_mc62de3c81e9fdbe8.getLootTable());
      if (arg1_mc62de3c81e9fdbe8) {
         local3_2_mc62de3c81e9fdbe8 = local3_2_mc62de3c81e9fdbe8.overrideDescription(arg0_mc62de3c81e9fdbe8.getDescriptionId());
      }

      return local3_2_mc62de3c81e9fdbe8;
   }

   private static Block register(
      String arg0_m014154dc17e3e368, Function<BlockBehaviour.Properties, Block> arg1_m014154dc17e3e368, BlockBehaviour.Properties arg2_m014154dc17e3e368
   ) {
      return register(vanillaBlockId(arg0_m014154dc17e3e368), arg1_m014154dc17e3e368, arg2_m014154dc17e3e368);
   }

   private static Boolean always(
      BlockState arg0_m47b6a19032856062, BlockGetter arg1_m47b6a19032856062, BlockPos arg2_m47b6a19032856062, EntityType<?> arg3_m47b6a19032856062
   ) {
      return true;
   }

   private static BlockBehaviour.Properties pistonProperties() {
      return BlockBehaviour.Properties.of()
         .mapColor(MapColor.STONE)
         .strength(1.5F)
         .isRedstoneConductor(Blocks::never)
         .isSuffocating(NOT_EXTENDED_PISTON)
         .isViewBlocking(NOT_EXTENDED_PISTON)
         .pushReaction(PushReaction.BLOCK);
   }

   private static BlockBehaviour.Properties netherStemProperties(MapColor arg0_mf3f7afdbcd10981f) {
      return BlockBehaviour.Properties.of()
         .mapColor(arg1_m4ea0d7c0d19ef433 -> arg0_mf3f7afdbcd10981f)
         .instrument(NoteBlockInstrument.BASS)
         .strength(2.0F)
         .sound(SoundType.STEM);
   }

   private static BlockBehaviour.Properties candleProperties(MapColor arg0_m73f95165d9885d38) {
      return BlockBehaviour.Properties.of()
         .mapColor(arg0_m73f95165d9885d38)
         .noOcclusion()
         .strength(0.1F)
         .sound(SoundType.CANDLE)
         .lightLevel(CandleBlock.LIGHT_EMISSION)
         .pushReaction(PushReaction.DESTROY);
   }

   private static Boolean never(
      BlockState arg0_m9c90a4283d718450, BlockGetter arg1_m9c90a4283d718450, BlockPos arg2_m9c90a4283d718450, EntityType<?> arg3_m9c90a4283d718450
   ) {
      return false;
   }

   private static Block registerStair(String arg0_m15a12acc9fc9fe0e, Block arg1_m15a12acc9fc9fe0e) {
      return register(
         arg0_m15a12acc9fc9fe0e,
         arg1_m0f890da70551322b -> new StairBlock(arg1_m15a12acc9fc9fe0e.defaultBlockState(), arg1_m0f890da70551322b),
         BlockBehaviour.Properties.ofFullCopy(arg1_m15a12acc9fc9fe0e)
      );
   }
}
