package net.minecraft.data.worldgen.placement;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

public class OrePlacements {
   public static final ResourceKey<PlacedFeature> ORE_MAGMA = PlacementUtils.createKey("ore_magma");
   public static final ResourceKey<PlacedFeature> ORE_SOUL_SAND = PlacementUtils.createKey("ore_soul_sand");
   public static final ResourceKey<PlacedFeature> ORE_GOLD_DELTAS = PlacementUtils.createKey("ore_gold_deltas");
   public static final ResourceKey<PlacedFeature> ORE_QUARTZ_DELTAS = PlacementUtils.createKey("ore_quartz_deltas");
   public static final ResourceKey<PlacedFeature> ORE_GOLD_NETHER = PlacementUtils.createKey("ore_gold_nether");
   public static final ResourceKey<PlacedFeature> ORE_QUARTZ_NETHER = PlacementUtils.createKey("ore_quartz_nether");
   public static final ResourceKey<PlacedFeature> ORE_GRAVEL_NETHER = PlacementUtils.createKey("ore_gravel_nether");
   public static final ResourceKey<PlacedFeature> ORE_BLACKSTONE = PlacementUtils.createKey("ore_blackstone");
   public static final ResourceKey<PlacedFeature> ORE_DIRT = PlacementUtils.createKey("ore_dirt");
   public static final ResourceKey<PlacedFeature> ORE_GRAVEL = PlacementUtils.createKey("ore_gravel");
   public static final ResourceKey<PlacedFeature> ORE_GRANITE_UPPER = PlacementUtils.createKey("ore_granite_upper");
   public static final ResourceKey<PlacedFeature> ORE_GRANITE_LOWER = PlacementUtils.createKey("ore_granite_lower");
   public static final ResourceKey<PlacedFeature> ORE_DIORITE_UPPER = PlacementUtils.createKey("ore_diorite_upper");
   public static final ResourceKey<PlacedFeature> ORE_DIORITE_LOWER = PlacementUtils.createKey("ore_diorite_lower");
   public static final ResourceKey<PlacedFeature> ORE_ANDESITE_UPPER = PlacementUtils.createKey("ore_andesite_upper");
   public static final ResourceKey<PlacedFeature> ORE_ANDESITE_LOWER = PlacementUtils.createKey("ore_andesite_lower");
   public static final ResourceKey<PlacedFeature> ORE_TUFF = PlacementUtils.createKey("ore_tuff");
   public static final ResourceKey<PlacedFeature> ORE_COAL_UPPER = PlacementUtils.createKey("ore_coal_upper");
   public static final ResourceKey<PlacedFeature> ORE_COAL_LOWER = PlacementUtils.createKey("ore_coal_lower");
   public static final ResourceKey<PlacedFeature> ORE_IRON_UPPER = PlacementUtils.createKey("ore_iron_upper");
   public static final ResourceKey<PlacedFeature> ORE_IRON_MIDDLE = PlacementUtils.createKey("ore_iron_middle");
   public static final ResourceKey<PlacedFeature> ORE_IRON_SMALL = PlacementUtils.createKey("ore_iron_small");
   public static final ResourceKey<PlacedFeature> ORE_GOLD_EXTRA = PlacementUtils.createKey("ore_gold_extra");
   public static final ResourceKey<PlacedFeature> ORE_GOLD = PlacementUtils.createKey("ore_gold");
   public static final ResourceKey<PlacedFeature> ORE_GOLD_LOWER = PlacementUtils.createKey("ore_gold_lower");
   public static final ResourceKey<PlacedFeature> ORE_REDSTONE = PlacementUtils.createKey("ore_redstone");
   public static final ResourceKey<PlacedFeature> ORE_REDSTONE_LOWER = PlacementUtils.createKey("ore_redstone_lower");
   public static final ResourceKey<PlacedFeature> ORE_DIAMOND = PlacementUtils.createKey("ore_diamond");
   public static final ResourceKey<PlacedFeature> ORE_DIAMOND_MEDIUM = PlacementUtils.createKey("ore_diamond_medium");
   public static final ResourceKey<PlacedFeature> ORE_DIAMOND_LARGE = PlacementUtils.createKey("ore_diamond_large");
   public static final ResourceKey<PlacedFeature> ORE_DIAMOND_BURIED = PlacementUtils.createKey("ore_diamond_buried");
   public static final ResourceKey<PlacedFeature> ORE_LAPIS = PlacementUtils.createKey("ore_lapis");
   public static final ResourceKey<PlacedFeature> ORE_LAPIS_BURIED = PlacementUtils.createKey("ore_lapis_buried");
   public static final ResourceKey<PlacedFeature> ORE_INFESTED = PlacementUtils.createKey("ore_infested");
   public static final ResourceKey<PlacedFeature> ORE_EMERALD = PlacementUtils.createKey("ore_emerald");
   public static final ResourceKey<PlacedFeature> ORE_ANCIENT_DEBRIS_LARGE = PlacementUtils.createKey("ore_ancient_debris_large");
   public static final ResourceKey<PlacedFeature> ORE_ANCIENT_DEBRIS_SMALL = PlacementUtils.createKey("ore_debris_small");
   public static final ResourceKey<PlacedFeature> ORE_COPPER = PlacementUtils.createKey("ore_copper");
   public static final ResourceKey<PlacedFeature> ORE_COPPER_LARGE = PlacementUtils.createKey("ore_copper_large");
   public static final ResourceKey<PlacedFeature> ORE_CLAY = PlacementUtils.createKey("ore_clay");

   private static List<PlacementModifier> orePlacement(PlacementModifier arg0_mc3eb04713e68a4ab, PlacementModifier arg1_mc3eb04713e68a4ab) {
      return List.of(arg0_mc3eb04713e68a4ab, InSquarePlacement.spread(), arg1_mc3eb04713e68a4ab, BiomeFilter.biome());
   }

   private static List<PlacementModifier> commonOrePlacement(int arg0_m7027234013f56f1c, PlacementModifier arg1_m7027234013f56f1c) {
      return orePlacement(CountPlacement.of(arg0_m7027234013f56f1c), arg1_m7027234013f56f1c);
   }

   private static List<PlacementModifier> rareOrePlacement(int arg0_m5164f65ec48f56fd, PlacementModifier arg1_m5164f65ec48f56fd) {
      return orePlacement(RarityFilter.onAverageOnceEvery(arg0_m5164f65ec48f56fd), arg1_m5164f65ec48f56fd);
   }

   public static void bootstrap(BootstrapContext<PlacedFeature> arg0_m46e5f4d4e07f1b29) {
      HolderGetter<ConfiguredFeature<?, ?>> local1_1_m46e5f4d4e07f1b29 = arg0_m46e5f4d4e07f1b29.lookup(Registries.CONFIGURED_FEATURE);
      Holder<ConfiguredFeature<?, ?>> local2_2_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_MAGMA);
      Holder<ConfiguredFeature<?, ?>> local3_3_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_SOUL_SAND);
      Holder<ConfiguredFeature<?, ?>> local4_4_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_NETHER_GOLD);
      Holder<ConfiguredFeature<?, ?>> local5_5_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_QUARTZ);
      Holder<ConfiguredFeature<?, ?>> local6_6_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_GRAVEL_NETHER);
      Holder<ConfiguredFeature<?, ?>> local7_7_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_BLACKSTONE);
      Holder<ConfiguredFeature<?, ?>> local8_8_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_DIRT);
      Holder<ConfiguredFeature<?, ?>> local9_9_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_GRAVEL);
      Holder<ConfiguredFeature<?, ?>> local10_10_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_GRANITE);
      Holder<ConfiguredFeature<?, ?>> local11_11_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_DIORITE);
      Holder<ConfiguredFeature<?, ?>> local12_12_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_ANDESITE);
      Holder<ConfiguredFeature<?, ?>> local13_13_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_TUFF);
      Holder<ConfiguredFeature<?, ?>> local14_14_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_COAL);
      Holder<ConfiguredFeature<?, ?>> local15_15_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_COAL_BURIED);
      Holder<ConfiguredFeature<?, ?>> local16_16_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_IRON);
      Holder<ConfiguredFeature<?, ?>> local17_17_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_IRON_SMALL);
      Holder<ConfiguredFeature<?, ?>> local18_18_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_GOLD);
      Holder<ConfiguredFeature<?, ?>> local19_19_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_GOLD_BURIED);
      Holder<ConfiguredFeature<?, ?>> local20_20_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_REDSTONE);
      Holder<ConfiguredFeature<?, ?>> local21_21_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_DIAMOND_SMALL);
      Holder<ConfiguredFeature<?, ?>> local22_22_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_DIAMOND_MEDIUM);
      Holder<ConfiguredFeature<?, ?>> local23_23_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_DIAMOND_LARGE);
      Holder<ConfiguredFeature<?, ?>> local24_24_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_DIAMOND_BURIED);
      Holder<ConfiguredFeature<?, ?>> local25_25_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_LAPIS);
      Holder<ConfiguredFeature<?, ?>> local26_26_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_LAPIS_BURIED);
      Holder<ConfiguredFeature<?, ?>> local27_27_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_INFESTED);
      Holder<ConfiguredFeature<?, ?>> local28_28_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_EMERALD);
      Holder<ConfiguredFeature<?, ?>> local29_29_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_ANCIENT_DEBRIS_LARGE);
      Holder<ConfiguredFeature<?, ?>> local30_30_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_ANCIENT_DEBRIS_SMALL);
      Holder<ConfiguredFeature<?, ?>> local31_31_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_COPPPER_SMALL);
      Holder<ConfiguredFeature<?, ?>> local32_32_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_COPPER_LARGE);
      Holder<ConfiguredFeature<?, ?>> local33_33_m46e5f4d4e07f1b29 = local1_1_m46e5f4d4e07f1b29.getOrThrow(OreFeatures.ORE_CLAY);
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_MAGMA,
         local2_2_m46e5f4d4e07f1b29,
         commonOrePlacement(4, HeightRangePlacement.uniform(VerticalAnchor.absolute(27), VerticalAnchor.absolute(36)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_SOUL_SAND,
         local3_3_m46e5f4d4e07f1b29,
         commonOrePlacement(12, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(31)))
      );
      PlacementUtils.register(arg0_m46e5f4d4e07f1b29, ORE_GOLD_DELTAS, local4_4_m46e5f4d4e07f1b29, commonOrePlacement(20, PlacementUtils.RANGE_10_10));
      PlacementUtils.register(arg0_m46e5f4d4e07f1b29, ORE_QUARTZ_DELTAS, local5_5_m46e5f4d4e07f1b29, commonOrePlacement(32, PlacementUtils.RANGE_10_10));
      PlacementUtils.register(arg0_m46e5f4d4e07f1b29, ORE_GOLD_NETHER, local4_4_m46e5f4d4e07f1b29, commonOrePlacement(10, PlacementUtils.RANGE_10_10));
      PlacementUtils.register(arg0_m46e5f4d4e07f1b29, ORE_QUARTZ_NETHER, local5_5_m46e5f4d4e07f1b29, commonOrePlacement(16, PlacementUtils.RANGE_10_10));
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GRAVEL_NETHER,
         local6_6_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(5), VerticalAnchor.absolute(41)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_BLACKSTONE,
         local7_7_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(5), VerticalAnchor.absolute(31)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIRT,
         local8_8_m46e5f4d4e07f1b29,
         commonOrePlacement(7, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(160)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GRAVEL,
         local9_9_m46e5f4d4e07f1b29,
         commonOrePlacement(14, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.top()))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GRANITE_UPPER,
         local10_10_m46e5f4d4e07f1b29,
         rareOrePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GRANITE_LOWER,
         local10_10_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIORITE_UPPER,
         local11_11_m46e5f4d4e07f1b29,
         rareOrePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIORITE_LOWER,
         local11_11_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_ANDESITE_UPPER,
         local12_12_m46e5f4d4e07f1b29,
         rareOrePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_ANDESITE_LOWER,
         local12_12_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_TUFF,
         local13_13_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(0)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_COAL_UPPER,
         local14_14_m46e5f4d4e07f1b29,
         commonOrePlacement(30, HeightRangePlacement.uniform(VerticalAnchor.absolute(136), VerticalAnchor.top()))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_COAL_LOWER,
         local15_15_m46e5f4d4e07f1b29,
         commonOrePlacement(20, HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(192)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_IRON_UPPER,
         local16_16_m46e5f4d4e07f1b29,
         commonOrePlacement(90, HeightRangePlacement.triangle(VerticalAnchor.absolute(80), VerticalAnchor.absolute(384)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_IRON_MIDDLE,
         local16_16_m46e5f4d4e07f1b29,
         commonOrePlacement(10, HeightRangePlacement.triangle(VerticalAnchor.absolute(-24), VerticalAnchor.absolute(56)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_IRON_SMALL,
         local17_17_m46e5f4d4e07f1b29,
         commonOrePlacement(10, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(72)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GOLD_EXTRA,
         local18_18_m46e5f4d4e07f1b29,
         commonOrePlacement(50, HeightRangePlacement.uniform(VerticalAnchor.absolute(32), VerticalAnchor.absolute(256)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GOLD,
         local19_19_m46e5f4d4e07f1b29,
         commonOrePlacement(4, HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(32)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_GOLD_LOWER,
         local19_19_m46e5f4d4e07f1b29,
         orePlacement(CountPlacement.of(UniformInt.of(0, 1)), HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-48)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_REDSTONE,
         local20_20_m46e5f4d4e07f1b29,
         commonOrePlacement(4, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_REDSTONE_LOWER,
         local20_20_m46e5f4d4e07f1b29,
         commonOrePlacement(8, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-32), VerticalAnchor.aboveBottom(32)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIAMOND,
         local21_21_m46e5f4d4e07f1b29,
         commonOrePlacement(7, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIAMOND_MEDIUM,
         local22_22_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-4)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIAMOND_LARGE,
         local23_23_m46e5f4d4e07f1b29,
         rareOrePlacement(9, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_DIAMOND_BURIED,
         local24_24_m46e5f4d4e07f1b29,
         commonOrePlacement(4, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_LAPIS,
         local25_25_m46e5f4d4e07f1b29,
         commonOrePlacement(2, HeightRangePlacement.triangle(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(32)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_LAPIS_BURIED,
         local26_26_m46e5f4d4e07f1b29,
         commonOrePlacement(4, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(64)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_INFESTED,
         local27_27_m46e5f4d4e07f1b29,
         commonOrePlacement(14, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(63)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_EMERALD,
         local28_28_m46e5f4d4e07f1b29,
         commonOrePlacement(100, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(480)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_ANCIENT_DEBRIS_LARGE,
         local29_29_m46e5f4d4e07f1b29,
         InSquarePlacement.spread(),
         HeightRangePlacement.triangle(VerticalAnchor.absolute(8), VerticalAnchor.absolute(24)),
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_ANCIENT_DEBRIS_SMALL,
         local30_30_m46e5f4d4e07f1b29,
         InSquarePlacement.spread(),
         PlacementUtils.RANGE_8_8,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_COPPER,
         local31_31_m46e5f4d4e07f1b29,
         commonOrePlacement(16, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(112)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29,
         ORE_COPPER_LARGE,
         local32_32_m46e5f4d4e07f1b29,
         commonOrePlacement(16, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(112)))
      );
      PlacementUtils.register(
         arg0_m46e5f4d4e07f1b29, ORE_CLAY, local33_33_m46e5f4d4e07f1b29, commonOrePlacement(46, PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT)
      );
   }
}
