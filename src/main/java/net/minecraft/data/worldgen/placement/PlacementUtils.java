package net.minecraft.data.worldgen.placement;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

public class PlacementUtils {
   public static final PlacementModifier HEIGHTMAP = HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING);
   public static final PlacementModifier HEIGHTMAP_NO_LEAVES = HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES);
   public static final PlacementModifier HEIGHTMAP_TOP_SOLID = HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG);
   public static final PlacementModifier HEIGHTMAP_WORLD_SURFACE = HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG);
   public static final PlacementModifier HEIGHTMAP_OCEAN_FLOOR = HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR);
   public static final PlacementModifier FULL_RANGE = HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.top());
   public static final PlacementModifier RANGE_10_10 = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(10), VerticalAnchor.belowTop(10));
   public static final PlacementModifier RANGE_8_8 = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(8), VerticalAnchor.belowTop(8));
   public static final PlacementModifier RANGE_4_4 = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(4), VerticalAnchor.belowTop(4));
   public static final PlacementModifier RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT = HeightRangePlacement.uniform(
      VerticalAnchor.bottom(), VerticalAnchor.absolute(256)
   );

   public static ResourceKey<PlacedFeature> createKey(String arg0_m1a6d4f70bd0cf485) {
      return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.withDefaultNamespace(arg0_m1a6d4f70bd0cf485));
   }

   public static BlockPredicateFilter filteredByBlockSurvival(Block arg0_m158aef66a87e1262) {
      return BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(arg0_m158aef66a87e1262.defaultBlockState(), BlockPos.ZERO));
   }

   public static PlacementModifier countExtra(int arg0_m0ad10d441c72f143, float arg1_m0ad10d441c72f143, int arg2_m0ad10d441c72f143) {
      float local3_1_m0ad10d441c72f143 = 1.0F / arg1_m0ad10d441c72f143;
      if (Math.abs(local3_1_m0ad10d441c72f143 - (int)local3_1_m0ad10d441c72f143) > 1.0E-5F) {
         throw new IllegalStateException("Chance data cannot be represented as list weight");
      }

      SimpleWeightedRandomList<IntProvider> local4_3_m0ad10d441c72f143 = SimpleWeightedRandomList.<IntProvider>builder()
         .add(ConstantInt.of(arg0_m0ad10d441c72f143), (int)local3_1_m0ad10d441c72f143 - 1)
         .add(ConstantInt.of(arg0_m0ad10d441c72f143 + arg2_m0ad10d441c72f143), 1)
         .build();
      return CountPlacement.of(new WeightedListInt(local4_3_m0ad10d441c72f143));
   }

   public static PlacementFilter isEmpty() {
      return BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE);
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> Holder<PlacedFeature> filtered(
      F arg0_m39eb074287887bd5, FC arg1_m39eb074287887bd5, BlockPredicate arg2_m39eb074287887bd5
   ) {
      return inlinePlaced(arg0_m39eb074287887bd5, arg1_m39eb074287887bd5, BlockPredicateFilter.forPredicate(arg2_m39eb074287887bd5));
   }

   public static void bootstrap(BootstrapContext<PlacedFeature> arg0_med36926b1ac616bf) {
      AquaticPlacements.bootstrap(arg0_med36926b1ac616bf);
      CavePlacements.bootstrap(arg0_med36926b1ac616bf);
      EndPlacements.bootstrap(arg0_med36926b1ac616bf);
      MiscOverworldPlacements.bootstrap(arg0_med36926b1ac616bf);
      NetherPlacements.bootstrap(arg0_med36926b1ac616bf);
      OrePlacements.bootstrap(arg0_med36926b1ac616bf);
      TreePlacements.bootstrap(arg0_med36926b1ac616bf);
      VegetationPlacements.bootstrap(arg0_med36926b1ac616bf);
      VillagePlacements.bootstrap(arg0_med36926b1ac616bf);
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> Holder<PlacedFeature> inlinePlaced(
      F arg0_m1c014c6a763bf4e2, FC arg1_m1c014c6a763bf4e2, PlacementModifier... arg2_m1c014c6a763bf4e2
   ) {
      return inlinePlaced(Holder.direct(new ConfiguredFeature(arg0_m1c014c6a763bf4e2, arg1_m1c014c6a763bf4e2)), arg2_m1c014c6a763bf4e2);
   }

   public static Holder<PlacedFeature> inlinePlaced(Holder<ConfiguredFeature<?, ?>> arg0_m42a6a241c47137a4, PlacementModifier... arg1_m42a6a241c47137a4) {
      return Holder.direct(new PlacedFeature(arg0_m42a6a241c47137a4, List.of(arg1_m42a6a241c47137a4)));
   }

   public static void register(
      BootstrapContext<PlacedFeature> arg0_maa02555418ca130c,
      ResourceKey<PlacedFeature> arg1_maa02555418ca130c,
      Holder<ConfiguredFeature<?, ?>> arg2_maa02555418ca130c,
      List<PlacementModifier> arg3_maa02555418ca130c
   ) {
      arg0_maa02555418ca130c.register(arg1_maa02555418ca130c, new PlacedFeature(arg2_maa02555418ca130c, List.copyOf(arg3_maa02555418ca130c)));
   }

   public static void register(
      BootstrapContext<PlacedFeature> arg0_meca1e48c57948f3b,
      ResourceKey<PlacedFeature> arg1_meca1e48c57948f3b,
      Holder<ConfiguredFeature<?, ?>> arg2_meca1e48c57948f3b,
      PlacementModifier... arg3_meca1e48c57948f3b
   ) {
      register(arg0_meca1e48c57948f3b, arg1_meca1e48c57948f3b, arg2_meca1e48c57948f3b, List.of(arg3_meca1e48c57948f3b));
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> Holder<PlacedFeature> onlyWhenEmpty(
      F arg0_mbf1dbc0b4ff5b65c, FC arg1_mbf1dbc0b4ff5b65c
   ) {
      return filtered(arg0_mbf1dbc0b4ff5b65c, arg1_mbf1dbc0b4ff5b65c, BlockPredicate.ONLY_IN_AIR_PREDICATE);
   }
}
