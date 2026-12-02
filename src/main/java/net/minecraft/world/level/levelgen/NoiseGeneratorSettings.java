package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.SurfaceRuleData;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public record NoiseGeneratorSettings(
   NoiseSettings noiseSettings,
   BlockState defaultBlock,
   BlockState defaultFluid,
   NoiseRouter noiseRouter,
   SurfaceRules.RuleSource surfaceRule,
   List<Climate.ParameterPoint> spawnTarget,
   int seaLevel,
   @Deprecated boolean disableMobGeneration,
   boolean aquifersEnabled,
   boolean oreVeinsEnabled,
   boolean useLegacyRandomSource
) {
   public static final Codec<NoiseGeneratorSettings> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m053424cbff5b9d62 -> arg0_m053424cbff5b9d62.group(
            NoiseSettings.CODEC.fieldOf("noise").forGetter(NoiseGeneratorSettings::noiseSettings),
            BlockState.CODEC.fieldOf("default_block").forGetter(NoiseGeneratorSettings::defaultBlock),
            BlockState.CODEC.fieldOf("default_fluid").forGetter(NoiseGeneratorSettings::defaultFluid),
            NoiseRouter.CODEC.fieldOf("noise_router").forGetter(NoiseGeneratorSettings::noiseRouter),
            SurfaceRules.RuleSource.CODEC.fieldOf("surface_rule").forGetter(NoiseGeneratorSettings::surfaceRule),
            Climate.ParameterPoint.CODEC.listOf().fieldOf("spawn_target").forGetter(NoiseGeneratorSettings::spawnTarget),
            Codec.INT.fieldOf("sea_level").forGetter(NoiseGeneratorSettings::seaLevel),
            Codec.BOOL.fieldOf("disable_mob_generation").forGetter(NoiseGeneratorSettings::disableMobGeneration),
            Codec.BOOL.fieldOf("aquifers_enabled").forGetter(NoiseGeneratorSettings::isAquifersEnabled),
            Codec.BOOL.fieldOf("ore_veins_enabled").forGetter(NoiseGeneratorSettings::oreVeinsEnabled),
            Codec.BOOL.fieldOf("legacy_random_source").forGetter(NoiseGeneratorSettings::useLegacyRandomSource)
         )
         .apply(arg0_m053424cbff5b9d62, NoiseGeneratorSettings::new)
   );
   public static final Codec<Holder<NoiseGeneratorSettings>> CODEC = RegistryFileCodec.create(Registries.NOISE_SETTINGS, DIRECT_CODEC);
   public static final ResourceKey<NoiseGeneratorSettings> OVERWORLD = ResourceKey.create(
      Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("overworld")
   );
   public static final ResourceKey<NoiseGeneratorSettings> LARGE_BIOMES = ResourceKey.create(
      Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("large_biomes")
   );
   public static final ResourceKey<NoiseGeneratorSettings> AMPLIFIED = ResourceKey.create(
      Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("amplified")
   );
   public static final ResourceKey<NoiseGeneratorSettings> NETHER = ResourceKey.create(
      Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("nether")
   );
   public static final ResourceKey<NoiseGeneratorSettings> END = ResourceKey.create(Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("end"));
   public static final ResourceKey<NoiseGeneratorSettings> CAVES = ResourceKey.create(Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("caves"));
   public static final ResourceKey<NoiseGeneratorSettings> FLOATING_ISLANDS = ResourceKey.create(
      Registries.NOISE_SETTINGS, ResourceLocation.withDefaultNamespace("floating_islands")
   );

   private static NoiseGeneratorSettings overworld(BootstrapContext<?> arg0_mb9a12680ff08a22b, boolean arg1_mb9a12680ff08a22b, boolean arg2_mb9a12680ff08a22b) {
      return new NoiseGeneratorSettings(
         NoiseSettings.OVERWORLD_NOISE_SETTINGS,
         Blocks.STONE.defaultBlockState(),
         Blocks.WATER.defaultBlockState(),
         NoiseRouterData.overworld(
            arg0_mb9a12680ff08a22b.lookup(Registries.DENSITY_FUNCTION),
            arg0_mb9a12680ff08a22b.lookup(Registries.NOISE),
            arg2_mb9a12680ff08a22b,
            arg1_mb9a12680ff08a22b
         ),
         SurfaceRuleData.overworld(),
         new OverworldBiomeBuilder().spawnTarget(),
         63,
         false,
         true,
         true,
         false
      );
   }

   public static NoiseGeneratorSettings dummy() {
      return new NoiseGeneratorSettings(
         NoiseSettings.OVERWORLD_NOISE_SETTINGS,
         Blocks.STONE.defaultBlockState(),
         Blocks.AIR.defaultBlockState(),
         NoiseRouterData.none(),
         SurfaceRuleData.air(),
         List.of(),
         63,
         true,
         false,
         false,
         false
      );
   }

   private static NoiseGeneratorSettings nether(BootstrapContext<?> arg0_mac89659fb86bd88d) {
      return new NoiseGeneratorSettings(
         NoiseSettings.NETHER_NOISE_SETTINGS,
         Blocks.NETHERRACK.defaultBlockState(),
         Blocks.LAVA.defaultBlockState(),
         NoiseRouterData.nether(arg0_mac89659fb86bd88d.lookup(Registries.DENSITY_FUNCTION), arg0_mac89659fb86bd88d.lookup(Registries.NOISE)),
         SurfaceRuleData.nether(),
         List.of(),
         32,
         false,
         false,
         false,
         true
      );
   }

   public WorldgenRandom.Algorithm getRandomSource() {
      return this.useLegacyRandomSource ? WorldgenRandom.Algorithm.LEGACY : WorldgenRandom.Algorithm.XOROSHIRO;
   }

   private static NoiseGeneratorSettings end(BootstrapContext<?> arg0_m6f6298028a0e64fd) {
      return new NoiseGeneratorSettings(
         NoiseSettings.END_NOISE_SETTINGS,
         Blocks.END_STONE.defaultBlockState(),
         Blocks.AIR.defaultBlockState(),
         NoiseRouterData.end(arg0_m6f6298028a0e64fd.lookup(Registries.DENSITY_FUNCTION)),
         SurfaceRuleData.end(),
         List.of(),
         0,
         true,
         false,
         false,
         true
      );
   }

   private static NoiseGeneratorSettings caves(BootstrapContext<?> arg0_m2c58f6bce84f76af) {
      return new NoiseGeneratorSettings(
         NoiseSettings.CAVES_NOISE_SETTINGS,
         Blocks.STONE.defaultBlockState(),
         Blocks.WATER.defaultBlockState(),
         NoiseRouterData.caves(arg0_m2c58f6bce84f76af.lookup(Registries.DENSITY_FUNCTION), arg0_m2c58f6bce84f76af.lookup(Registries.NOISE)),
         SurfaceRuleData.overworldLike(false, true, true),
         List.of(),
         32,
         false,
         false,
         false,
         true
      );
   }

   public boolean isAquifersEnabled() {
      return this.aquifersEnabled;
   }

   private static NoiseGeneratorSettings floatingIslands(BootstrapContext<?> arg0_mfd5ea05343e116c3) {
      return new NoiseGeneratorSettings(
         NoiseSettings.FLOATING_ISLANDS_NOISE_SETTINGS,
         Blocks.STONE.defaultBlockState(),
         Blocks.WATER.defaultBlockState(),
         NoiseRouterData.floatingIslands(arg0_mfd5ea05343e116c3.lookup(Registries.DENSITY_FUNCTION), arg0_mfd5ea05343e116c3.lookup(Registries.NOISE)),
         SurfaceRuleData.overworldLike(false, false, false),
         List.of(),
         -64,
         false,
         false,
         false,
         true
      );
   }

   public static void bootstrap(BootstrapContext<NoiseGeneratorSettings> arg0_ma6336f308930af81) {
      arg0_ma6336f308930af81.register(OVERWORLD, overworld(arg0_ma6336f308930af81, false, false));
      arg0_ma6336f308930af81.register(LARGE_BIOMES, overworld(arg0_ma6336f308930af81, false, true));
      arg0_ma6336f308930af81.register(AMPLIFIED, overworld(arg0_ma6336f308930af81, true, false));
      arg0_ma6336f308930af81.register(NETHER, nether(arg0_ma6336f308930af81));
      arg0_ma6336f308930af81.register(END, end(arg0_ma6336f308930af81));
      arg0_ma6336f308930af81.register(CAVES, caves(arg0_ma6336f308930af81));
      arg0_ma6336f308930af81.register(FLOATING_ISLANDS, floatingIslands(arg0_ma6336f308930af81));
   }
}
