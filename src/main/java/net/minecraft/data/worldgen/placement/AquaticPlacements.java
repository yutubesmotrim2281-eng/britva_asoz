package net.minecraft.data.worldgen.placement;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

public class AquaticPlacements {
   public static final ResourceKey<PlacedFeature> SEAGRASS_WARM = PlacementUtils.createKey("seagrass_warm");
   public static final ResourceKey<PlacedFeature> SEAGRASS_NORMAL = PlacementUtils.createKey("seagrass_normal");
   public static final ResourceKey<PlacedFeature> SEAGRASS_COLD = PlacementUtils.createKey("seagrass_cold");
   public static final ResourceKey<PlacedFeature> SEAGRASS_RIVER = PlacementUtils.createKey("seagrass_river");
   public static final ResourceKey<PlacedFeature> SEAGRASS_SWAMP = PlacementUtils.createKey("seagrass_swamp");
   public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP_WARM = PlacementUtils.createKey("seagrass_deep_warm");
   public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP = PlacementUtils.createKey("seagrass_deep");
   public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP_COLD = PlacementUtils.createKey("seagrass_deep_cold");
   public static final ResourceKey<PlacedFeature> SEA_PICKLE = PlacementUtils.createKey("sea_pickle");
   public static final ResourceKey<PlacedFeature> KELP_COLD = PlacementUtils.createKey("kelp_cold");
   public static final ResourceKey<PlacedFeature> KELP_WARM = PlacementUtils.createKey("kelp_warm");
   public static final ResourceKey<PlacedFeature> WARM_OCEAN_VEGETATION = PlacementUtils.createKey("warm_ocean_vegetation");

   public static void bootstrap(BootstrapContext<PlacedFeature> arg0_mc07cecac2887c593) {
      HolderGetter<ConfiguredFeature<?, ?>> local1_1_mc07cecac2887c593 = arg0_mc07cecac2887c593.lookup(Registries.CONFIGURED_FEATURE);
      Holder.Reference<ConfiguredFeature<?, ?>> local2_2_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.SEAGRASS_SHORT);
      Holder.Reference<ConfiguredFeature<?, ?>> local3_3_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.SEAGRASS_SLIGHTLY_LESS_SHORT);
      Holder.Reference<ConfiguredFeature<?, ?>> local4_4_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.SEAGRASS_MID);
      Holder.Reference<ConfiguredFeature<?, ?>> local5_5_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.SEAGRASS_TALL);
      Holder.Reference<ConfiguredFeature<?, ?>> local6_6_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.SEA_PICKLE);
      Holder.Reference<ConfiguredFeature<?, ?>> local7_7_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.KELP);
      Holder.Reference<ConfiguredFeature<?, ?>> local8_8_mc07cecac2887c593 = local1_1_mc07cecac2887c593.getOrThrow(AquaticFeatures.WARM_OCEAN_VEGETATION);
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_WARM, local2_2_mc07cecac2887c593, seagrassPlacement(80));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_NORMAL, local2_2_mc07cecac2887c593, seagrassPlacement(48));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_COLD, local2_2_mc07cecac2887c593, seagrassPlacement(32));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_RIVER, local3_3_mc07cecac2887c593, seagrassPlacement(48));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_SWAMP, local4_4_mc07cecac2887c593, seagrassPlacement(64));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_DEEP_WARM, local5_5_mc07cecac2887c593, seagrassPlacement(80));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_DEEP, local5_5_mc07cecac2887c593, seagrassPlacement(48));
      PlacementUtils.register(arg0_mc07cecac2887c593, SEAGRASS_DEEP_COLD, local5_5_mc07cecac2887c593, seagrassPlacement(40));
      PlacementUtils.register(
         arg0_mc07cecac2887c593,
         SEA_PICKLE,
         local6_6_mc07cecac2887c593,
         RarityFilter.onAverageOnceEvery(16),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_TOP_SOLID,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_mc07cecac2887c593,
         KELP_COLD,
         local7_7_mc07cecac2887c593,
         NoiseBasedCountPlacement.of(120, 80.0, 0.0),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_TOP_SOLID,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_mc07cecac2887c593,
         KELP_WARM,
         local7_7_mc07cecac2887c593,
         NoiseBasedCountPlacement.of(80, 80.0, 0.0),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_TOP_SOLID,
         BiomeFilter.biome()
      );
      PlacementUtils.register(
         arg0_mc07cecac2887c593,
         WARM_OCEAN_VEGETATION,
         local8_8_mc07cecac2887c593,
         NoiseBasedCountPlacement.of(20, 400.0, 0.0),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP_TOP_SOLID,
         BiomeFilter.biome()
      );
   }

   private static List<PlacementModifier> seagrassPlacement(int arg0_m0f33a046204cfdfd) {
      return List.of(InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, CountPlacement.of(arg0_m0f33a046204cfdfd), BiomeFilter.biome());
   }
}
