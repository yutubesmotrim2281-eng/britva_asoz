package net.minecraft.world.level.levelgen.presets;

import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public class WorldPresets {
   public static final ResourceKey<WorldPreset> NORMAL = register("normal");
   public static final ResourceKey<WorldPreset> FLAT = register("flat");
   public static final ResourceKey<WorldPreset> LARGE_BIOMES = register("large_biomes");
   public static final ResourceKey<WorldPreset> AMPLIFIED = register("amplified");
   public static final ResourceKey<WorldPreset> SINGLE_BIOME_SURFACE = register("single_biome_surface");
   public static final ResourceKey<WorldPreset> DEBUG = register("debug_all_block_states");

   public static LevelStem getNormalOverworld(HolderLookup.Provider arg0_m9e9c772ab550178b) {
      return arg0_m9e9c772ab550178b.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(NORMAL).value().overworld().orElseThrow();
   }

   private static ResourceKey<WorldPreset> register(String arg0_m5a43f164ff88dcb5) {
      return ResourceKey.create(Registries.WORLD_PRESET, ResourceLocation.withDefaultNamespace(arg0_m5a43f164ff88dcb5));
   }

   public static void bootstrap(BootstrapContext<WorldPreset> arg0_m9a122b529251a03b) {
      new WorldPresets.Bootstrap(arg0_m9a122b529251a03b).bootstrap();
   }

   public static WorldDimensions createNormalWorldDimensions(HolderLookup.Provider arg0_m7b02b35cf507c999) {
      return arg0_m7b02b35cf507c999.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(NORMAL).value().createWorldDimensions();
   }

   public static Optional<ResourceKey<WorldPreset>> fromSettings(WorldDimensions arg0_m171cd99bc872059b) {
      return arg0_m171cd99bc872059b.get(LevelStem.OVERWORLD).flatMap(arg0_mb86a95077112076b -> {
         return switch (arg0_mb86a95077112076b.generator()) {
            case FlatLevelSource local3_4_mb86a95077112076b -> Optional.of(FLAT);
            case DebugLevelSource local4_6_mb86a95077112076b -> Optional.of(DEBUG);
            case NoiseBasedChunkGenerator local5_8_mb86a95077112076b -> Optional.of(NORMAL);
            default -> Optional.empty();
         };
      });
   }

   public static WorldDimensions createFlatWorldDimensions(HolderLookup.Provider arg0_mc7323ce46e5b1c42) {
      return arg0_mc7323ce46e5b1c42.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(FLAT).value().createWorldDimensions();
   }

   static class Bootstrap {
      private final BootstrapContext<WorldPreset> context;
      private final HolderGetter<NoiseGeneratorSettings> noiseSettings;
      private final HolderGetter<Biome> biomes;
      private final HolderGetter<PlacedFeature> placedFeatures;
      private final HolderGetter<StructureSet> structureSets;
      private final HolderGetter<MultiNoiseBiomeSourceParameterList> multiNoiseBiomeSourceParameterLists;
      private final Holder<DimensionType> overworldDimensionType;
      private final LevelStem netherStem;
      private final LevelStem endStem;

      public void bootstrap() {
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList> var1 = this.multiNoiseBiomeSourceParameterLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
         this.registerOverworlds(MultiNoiseBiomeSource.createFromPreset(var1));
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> var2 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.biome.Biome> var3 = this.biomes.getOrThrow(Biomes.PLAINS);
         this.registerCustomOverworldPreset(WorldPresets.SINGLE_BIOME_SURFACE, this.makeNoiseBasedOverworld(new FixedBiomeSource(var3), var2));
         this.registerCustomOverworldPreset(
            WorldPresets.FLAT,
            this.makeOverworld(new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(this.biomes, this.structureSets, this.placedFeatures)))
         );
         this.registerCustomOverworldPreset(WorldPresets.DEBUG, this.makeOverworld(new DebugLevelSource(var3)));
      }

      private LevelStem makeOverworld(ChunkGenerator var1) {
         return new LevelStem(this.overworldDimensionType, var1);
      }

      private void registerCustomOverworldPreset(ResourceKey<WorldPreset> var1, LevelStem var2) {
         this.context.register(var1, this.createPresetWithCustomOverworld(var2));
      }

      private void registerOverworlds(BiomeSource var1) {
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> var2 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
         this.registerCustomOverworldPreset(WorldPresets.NORMAL, this.makeNoiseBasedOverworld(var1, var2));
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> var3 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.LARGE_BIOMES);
         this.registerCustomOverworldPreset(WorldPresets.LARGE_BIOMES, this.makeNoiseBasedOverworld(var1, var3));
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> var4 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.AMPLIFIED);
         this.registerCustomOverworldPreset(WorldPresets.AMPLIFIED, this.makeNoiseBasedOverworld(var1, var4));
      }

      Bootstrap(BootstrapContext<WorldPreset> var1) {
         this.context = var1;
         net.minecraft.core.HolderGetter<net.minecraft.world.level.dimension.DimensionType> var2 = var1.lookup(Registries.DIMENSION_TYPE);
         this.noiseSettings = var1.lookup(Registries.NOISE_SETTINGS);
         this.biomes = var1.lookup(Registries.BIOME);
         this.placedFeatures = var1.lookup(Registries.PLACED_FEATURE);
         this.structureSets = var1.lookup(Registries.STRUCTURE_SET);
         this.multiNoiseBiomeSourceParameterLists = var1.lookup(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
         this.overworldDimensionType = var2.getOrThrow(BuiltinDimensionTypes.OVERWORLD);
         Holder.Reference var3 = var2.getOrThrow(BuiltinDimensionTypes.NETHER);
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> var4 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.NETHER);
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList> var5 = this.multiNoiseBiomeSourceParameterLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.NETHER);
         this.netherStem = new LevelStem(var3, new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromPreset(var5), var4));
         Holder.Reference var6 = var2.getOrThrow(BuiltinDimensionTypes.END);
         net.minecraft.core.Holder.Reference<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> var7 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.END);
         this.endStem = new LevelStem(var6, new NoiseBasedChunkGenerator(TheEndBiomeSource.create(this.biomes), var7));
      }

      private LevelStem makeNoiseBasedOverworld(BiomeSource var1, Holder<NoiseGeneratorSettings> var2) {
         return this.makeOverworld(new NoiseBasedChunkGenerator(var1, var2));
      }

      private WorldPreset createPresetWithCustomOverworld(LevelStem var1) {
         return new WorldPreset(Map.of(LevelStem.OVERWORLD, var1, LevelStem.NETHER, this.netherStem, LevelStem.END, this.endStem));
      }
   }
}
