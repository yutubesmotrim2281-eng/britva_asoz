package net.minecraft.data.worldgen.features;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class FeatureUtils {
   public static ResourceKey<ConfiguredFeature<?, ?>> createKey(String arg0_m68e25410fdd904d4) {
      return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.withDefaultNamespace(arg0_m68e25410fdd904d4));
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
      BootstrapContext<ConfiguredFeature<?, ?>> arg0_m77bc0af9ea97dade,
      ResourceKey<ConfiguredFeature<?, ?>> arg1_m77bc0af9ea97dade,
      F arg2_m77bc0af9ea97dade,
      FC arg3_m77bc0af9ea97dade
   ) {
      arg0_m77bc0af9ea97dade.register(arg1_m77bc0af9ea97dade, new ConfiguredFeature(arg2_m77bc0af9ea97dade, arg3_m77bc0af9ea97dade));
   }

   public static RandomPatchConfiguration simpleRandomPatchConfiguration(int arg0_mb008206c37e749a5, Holder<PlacedFeature> arg1_mb008206c37e749a5) {
      return new RandomPatchConfiguration(arg0_mb008206c37e749a5, 7, 3, arg1_mb008206c37e749a5);
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> RandomPatchConfiguration simplePatchConfiguration(
      F arg0_m37f9834fae27a1b7, FC arg1_m37f9834fae27a1b7, List<Block> arg2_m37f9834fae27a1b7, int arg3_m37f9834fae27a1b7
   ) {
      return simpleRandomPatchConfiguration(
         arg3_m37f9834fae27a1b7, PlacementUtils.filtered(arg0_m37f9834fae27a1b7, arg1_m37f9834fae27a1b7, simplePatchPredicate(arg2_m37f9834fae27a1b7))
      );
   }

   public static void register(
      BootstrapContext<ConfiguredFeature<?, ?>> arg0_m445002867a907443,
      ResourceKey<ConfiguredFeature<?, ?>> arg1_m445002867a907443,
      Feature<NoneFeatureConfiguration> arg2_m445002867a907443
   ) {
      register(arg0_m445002867a907443, arg1_m445002867a907443, arg2_m445002867a907443, FeatureConfiguration.NONE);
   }

   private static BlockPredicate simplePatchPredicate(List<Block> arg0_m42b719cd3bb0b41a) {
      BlockPredicate local1_1_m42b719cd3bb0b41a;
      if (!arg0_m42b719cd3bb0b41a.isEmpty()) {
         local1_1_m42b719cd3bb0b41a = BlockPredicate.allOf(
            BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), arg0_m42b719cd3bb0b41a)
         );
      } else {
         local1_1_m42b719cd3bb0b41a = BlockPredicate.ONLY_IN_AIR_PREDICATE;
      }

      return local1_1_m42b719cd3bb0b41a;
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> RandomPatchConfiguration simplePatchConfiguration(
      F arg0_mfb41b4ccf0d257e2, FC arg1_mfb41b4ccf0d257e2
   ) {
      return simplePatchConfiguration(arg0_mfb41b4ccf0d257e2, arg1_mfb41b4ccf0d257e2, List.of(), 96);
   }

   public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> arg0_mfd8081b2a03c7959) {
      AquaticFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      CaveFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      EndFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      MiscOverworldFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      NetherFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      OreFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      PileFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      TreeFeatures.bootstrap(arg0_mfd8081b2a03c7959);
      VegetationFeatures.bootstrap(arg0_mfd8081b2a03c7959);
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> RandomPatchConfiguration simplePatchConfiguration(
      F arg0_m4eb839c4258f8cf2, FC arg1_m4eb839c4258f8cf2, List<Block> arg2_m4eb839c4258f8cf2
   ) {
      return simplePatchConfiguration(arg0_m4eb839c4258f8cf2, arg1_m4eb839c4258f8cf2, arg2_m4eb839c4258f8cf2, 96);
   }
}
