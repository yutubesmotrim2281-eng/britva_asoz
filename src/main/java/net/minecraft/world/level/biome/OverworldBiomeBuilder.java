package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.util.VisibleForDebug;

public final class OverworldBiomeBuilder {
   private static final float VALLEY_SIZE = 0.05F;
   private static final float LOW_START = 0.26666668F;
   public static final float HIGH_START = 0.4F;
   private static final float HIGH_END = 0.93333334F;
   private static final float PEAK_SIZE = 0.1F;
   public static final float PEAK_START = 0.56666666F;
   private static final float PEAK_END = 0.7666667F;
   public static final float NEAR_INLAND_START = -0.11F;
   public static final float MID_INLAND_START = 0.03F;
   public static final float FAR_INLAND_START = 0.3F;
   public static final float EROSION_INDEX_1_START = -0.78F;
   public static final float EROSION_INDEX_2_START = -0.375F;
   private static final float EROSION_DEEP_DARK_DRYNESS_THRESHOLD = -0.225F;
   private static final float DEPTH_DEEP_DARK_DRYNESS_THRESHOLD = 0.9F;
   private final Climate.Parameter FULL_RANGE = Climate.Parameter.span(-1.0F, 1.0F);
   private final Climate.Parameter[] temperatures = new Climate.Parameter[]{
      Climate.Parameter.span(-1.0F, -0.45F),
      Climate.Parameter.span(-0.45F, -0.15F),
      Climate.Parameter.span(-0.15F, 0.2F),
      Climate.Parameter.span(0.2F, 0.55F),
      Climate.Parameter.span(0.55F, 1.0F)
   };
   private final Climate.Parameter[] humidities = new Climate.Parameter[]{
      Climate.Parameter.span(-1.0F, -0.35F),
      Climate.Parameter.span(-0.35F, -0.1F),
      Climate.Parameter.span(-0.1F, 0.1F),
      Climate.Parameter.span(0.1F, 0.3F),
      Climate.Parameter.span(0.3F, 1.0F)
   };
   private final Climate.Parameter[] erosions = new Climate.Parameter[]{
      Climate.Parameter.span(-1.0F, -0.78F),
      Climate.Parameter.span(-0.78F, -0.375F),
      Climate.Parameter.span(-0.375F, -0.2225F),
      Climate.Parameter.span(-0.2225F, 0.05F),
      Climate.Parameter.span(0.05F, 0.45F),
      Climate.Parameter.span(0.45F, 0.55F),
      Climate.Parameter.span(0.55F, 1.0F)
   };
   private final Climate.Parameter FROZEN_RANGE = this.temperatures[0];
   private final Climate.Parameter UNFROZEN_RANGE = Climate.Parameter.span(this.temperatures[1], this.temperatures[4]);
   private final Climate.Parameter mushroomFieldsContinentalness = Climate.Parameter.span(-1.2F, -1.05F);
   private final Climate.Parameter deepOceanContinentalness = Climate.Parameter.span(-1.05F, -0.455F);
   private final Climate.Parameter oceanContinentalness = Climate.Parameter.span(-0.455F, -0.19F);
   private final Climate.Parameter coastContinentalness = Climate.Parameter.span(-0.19F, -0.11F);
   private final Climate.Parameter inlandContinentalness = Climate.Parameter.span(-0.11F, 0.55F);
   private final Climate.Parameter nearInlandContinentalness = Climate.Parameter.span(-0.11F, 0.03F);
   private final Climate.Parameter midInlandContinentalness = Climate.Parameter.span(0.03F, 0.3F);
   private final Climate.Parameter farInlandContinentalness = Climate.Parameter.span(0.3F, 1.0F);
   private final ResourceKey<Biome>[][] OCEANS = new ResourceKey[][]{
      {Biomes.DEEP_FROZEN_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN},
      {Biomes.FROZEN_OCEAN, Biomes.COLD_OCEAN, Biomes.OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.WARM_OCEAN}
   };
   private final ResourceKey<Biome>[][] MIDDLE_BIOMES = new ResourceKey[][]{
      {Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.TAIGA},
      {Biomes.PLAINS, Biomes.PLAINS, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA},
      {Biomes.FLOWER_FOREST, Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST},
      {Biomes.SAVANNA, Biomes.SAVANNA, Biomes.FOREST, Biomes.JUNGLE, Biomes.JUNGLE},
      {Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT}
   };
   private final ResourceKey<Biome>[][] MIDDLE_BIOMES_VARIANT = new ResourceKey[][]{
      {Biomes.ICE_SPIKES, null, Biomes.SNOWY_TAIGA, null, null},
      {null, null, null, null, Biomes.OLD_GROWTH_PINE_TAIGA},
      {Biomes.SUNFLOWER_PLAINS, null, null, Biomes.OLD_GROWTH_BIRCH_FOREST, null},
      {null, null, Biomes.PLAINS, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE},
      {null, null, null, null, null}
   };
   private final ResourceKey<Biome>[][] PLATEAU_BIOMES = new ResourceKey[][]{
      {Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.SNOWY_TAIGA},
      {Biomes.MEADOW, Biomes.MEADOW, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA},
      {Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.DARK_FOREST},
      {Biomes.SAVANNA_PLATEAU, Biomes.SAVANNA_PLATEAU, Biomes.FOREST, Biomes.FOREST, Biomes.JUNGLE},
      {Biomes.BADLANDS, Biomes.BADLANDS, Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.WOODED_BADLANDS}
   };
   private final ResourceKey<Biome>[][] PLATEAU_BIOMES_VARIANT = new ResourceKey[][]{
      {Biomes.ICE_SPIKES, null, null, null, null},
      {Biomes.CHERRY_GROVE, null, Biomes.MEADOW, Biomes.MEADOW, Biomes.OLD_GROWTH_PINE_TAIGA},
      {Biomes.CHERRY_GROVE, Biomes.CHERRY_GROVE, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.PALE_GARDEN},
      {null, null, null, null, null},
      {Biomes.ERODED_BADLANDS, Biomes.ERODED_BADLANDS, null, null, null}
   };
   private final ResourceKey<Biome>[][] SHATTERED_BIOMES = new ResourceKey[][]{
      {Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST},
      {Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST},
      {Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST},
      {null, null, null, null, null},
      {null, null, null, null, null}
   };

   public String getDebugStringForContinentalness(double arg0_m0b1f04793b4f0659) {
      double local3_1_m0b1f04793b4f0659 = Climate.quantizeCoord((float)arg0_m0b1f04793b4f0659);
      if (local3_1_m0b1f04793b4f0659 < this.mushroomFieldsContinentalness.max()) {
         return "Mushroom fields";
      } else if (local3_1_m0b1f04793b4f0659 < this.deepOceanContinentalness.max()) {
         return "Deep ocean";
      } else if (local3_1_m0b1f04793b4f0659 < this.oceanContinentalness.max()) {
         return "Ocean";
      } else if (local3_1_m0b1f04793b4f0659 < this.coastContinentalness.max()) {
         return "Coast";
      } else if (local3_1_m0b1f04793b4f0659 < this.nearInlandContinentalness.max()) {
         return "Near inland";
      } else {
         return local3_1_m0b1f04793b4f0659 < this.midInlandContinentalness.max() ? "Mid inland" : "Far inland";
      }
   }

   private void addPeaks(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m017210eb5b572cd8, Climate.Parameter arg1_m017210eb5b572cd8) {
      for (int local3_1_m017210eb5b572cd8 = 0; local3_1_m017210eb5b572cd8 < this.temperatures.length; local3_1_m017210eb5b572cd8++) {
         Climate.Parameter local4_2_m017210eb5b572cd8 = this.temperatures[local3_1_m017210eb5b572cd8];

         for (int local5_3_m017210eb5b572cd8 = 0; local5_3_m017210eb5b572cd8 < this.humidities.length; local5_3_m017210eb5b572cd8++) {
            Climate.Parameter local6_4_m017210eb5b572cd8 = this.humidities[local5_3_m017210eb5b572cd8];
            ResourceKey<Biome> local7_5_m017210eb5b572cd8 = this.pickMiddleBiome(local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8);
            ResourceKey<Biome> local8_6_m017210eb5b572cd8 = this.pickMiddleBiomeOrBadlandsIfHot(
               local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8
            );
            ResourceKey<Biome> local9_7_m017210eb5b572cd8 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(
               local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8
            );
            ResourceKey<Biome> local10_8_m017210eb5b572cd8 = this.pickPlateauBiome(
               local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8
            );
            ResourceKey<Biome> local11_9_m017210eb5b572cd8 = this.pickShatteredBiome(
               local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8
            );
            ResourceKey<Biome> local12_10_m017210eb5b572cd8 = this.maybePickWindsweptSavannaBiome(
               local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8, local11_9_m017210eb5b572cd8
            );
            ResourceKey<Biome> local13_11_m017210eb5b572cd8 = this.pickPeakBiome(local3_1_m017210eb5b572cd8, local5_3_m017210eb5b572cd8, arg1_m017210eb5b572cd8);
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
               this.erosions[0],
               arg1_m017210eb5b572cd8,
               0.0F,
               local13_11_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness),
               this.erosions[1],
               arg1_m017210eb5b572cd8,
               0.0F,
               local9_7_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[1],
               arg1_m017210eb5b572cd8,
               0.0F,
               local13_11_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness),
               Climate.Parameter.span(this.erosions[2], this.erosions[3]),
               arg1_m017210eb5b572cd8,
               0.0F,
               local7_5_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[2],
               arg1_m017210eb5b572cd8,
               0.0F,
               local10_8_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               this.midInlandContinentalness,
               this.erosions[3],
               arg1_m017210eb5b572cd8,
               0.0F,
               local8_6_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               this.farInlandContinentalness,
               this.erosions[3],
               arg1_m017210eb5b572cd8,
               0.0F,
               local10_8_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
               this.erosions[4],
               arg1_m017210eb5b572cd8,
               0.0F,
               local7_5_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness),
               this.erosions[5],
               arg1_m017210eb5b572cd8,
               0.0F,
               local12_10_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[5],
               arg1_m017210eb5b572cd8,
               0.0F,
               local11_9_m017210eb5b572cd8
            );
            this.addSurfaceBiome(
               arg0_m017210eb5b572cd8,
               local4_2_m017210eb5b572cd8,
               local6_4_m017210eb5b572cd8,
               Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
               this.erosions[6],
               arg1_m017210eb5b572cd8,
               0.0F,
               local7_5_m017210eb5b572cd8
            );
         }
      }
   }

   private void addSurfaceBiome(
      Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_mae235d43ebd68441,
      Climate.Parameter arg1_mae235d43ebd68441,
      Climate.Parameter arg2_mae235d43ebd68441,
      Climate.Parameter arg3_mae235d43ebd68441,
      Climate.Parameter arg4_mae235d43ebd68441,
      Climate.Parameter arg5_mae235d43ebd68441,
      float arg6_mae235d43ebd68441,
      ResourceKey<Biome> arg7_mae235d43ebd68441
   ) {
      arg0_mae235d43ebd68441.accept(
         Pair.of(
            Climate.parameters(
               arg1_mae235d43ebd68441,
               arg2_mae235d43ebd68441,
               arg3_mae235d43ebd68441,
               arg4_mae235d43ebd68441,
               Climate.Parameter.point(0.0F),
               arg5_mae235d43ebd68441,
               arg6_mae235d43ebd68441
            ),
            arg7_mae235d43ebd68441
         )
      );
      arg0_mae235d43ebd68441.accept(
         Pair.of(
            Climate.parameters(
               arg1_mae235d43ebd68441,
               arg2_mae235d43ebd68441,
               arg3_mae235d43ebd68441,
               arg4_mae235d43ebd68441,
               Climate.Parameter.point(1.0F),
               arg5_mae235d43ebd68441,
               arg6_mae235d43ebd68441
            ),
            arg7_mae235d43ebd68441
         )
      );
   }

   private ResourceKey<Biome> pickBeachBiome(int arg0_m293ab1b1058426c7, int arg1_m293ab1b1058426c7) {
      if (arg0_m293ab1b1058426c7 == 0) {
         return Biomes.SNOWY_BEACH;
      } else {
         return arg0_m293ab1b1058426c7 == 4 ? Biomes.DESERT : Biomes.BEACH;
      }
   }

   @net.minecraft.util.VisibleForDebug
   public Climate.Parameter[] getTemperatureThresholds() {
      return this.temperatures;
   }

   private void addOffCoastBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m8dbe078385a09829) {
      this.addSurfaceBiome(
         arg0_m8dbe078385a09829,
         this.FULL_RANGE,
         this.FULL_RANGE,
         this.mushroomFieldsContinentalness,
         this.FULL_RANGE,
         this.FULL_RANGE,
         0.0F,
         Biomes.MUSHROOM_FIELDS
      );

      for (int local2_1_m8dbe078385a09829 = 0; local2_1_m8dbe078385a09829 < this.temperatures.length; local2_1_m8dbe078385a09829++) {
         Climate.Parameter local3_2_m8dbe078385a09829 = this.temperatures[local2_1_m8dbe078385a09829];
         this.addSurfaceBiome(
            arg0_m8dbe078385a09829,
            local3_2_m8dbe078385a09829,
            this.FULL_RANGE,
            this.deepOceanContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0F,
            this.OCEANS[0][local2_1_m8dbe078385a09829]
         );
         this.addSurfaceBiome(
            arg0_m8dbe078385a09829,
            local3_2_m8dbe078385a09829,
            this.FULL_RANGE,
            this.oceanContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0F,
            this.OCEANS[1][local2_1_m8dbe078385a09829]
         );
      }
   }

   @net.minecraft.util.VisibleForDebug
   public Climate.Parameter[] getHumidityThresholds() {
      return this.humidities;
   }

   private void addUndergroundBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m4a002adfd845d794) {
      this.addUndergroundBiome(
         arg0_m4a002adfd845d794,
         this.FULL_RANGE,
         this.FULL_RANGE,
         Climate.Parameter.span(0.8F, 1.0F),
         this.FULL_RANGE,
         this.FULL_RANGE,
         0.0F,
         Biomes.DRIPSTONE_CAVES
      );
      this.addUndergroundBiome(
         arg0_m4a002adfd845d794,
         this.FULL_RANGE,
         Climate.Parameter.span(0.7F, 1.0F),
         this.FULL_RANGE,
         this.FULL_RANGE,
         this.FULL_RANGE,
         0.0F,
         Biomes.LUSH_CAVES
      );
      this.addBottomBiome(
         arg0_m4a002adfd845d794,
         this.FULL_RANGE,
         this.FULL_RANGE,
         this.FULL_RANGE,
         Climate.Parameter.span(this.erosions[0], this.erosions[1]),
         this.FULL_RANGE,
         0.0F,
         Biomes.DEEP_DARK
      );
   }

   private void addBottomBiome(
      Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m8370842eefb01e74,
      Climate.Parameter arg1_m8370842eefb01e74,
      Climate.Parameter arg2_m8370842eefb01e74,
      Climate.Parameter arg3_m8370842eefb01e74,
      Climate.Parameter arg4_m8370842eefb01e74,
      Climate.Parameter arg5_m8370842eefb01e74,
      float arg6_m8370842eefb01e74,
      ResourceKey<Biome> arg7_m8370842eefb01e74
   ) {
      arg0_m8370842eefb01e74.accept(
         Pair.of(
            Climate.parameters(
               arg1_m8370842eefb01e74,
               arg2_m8370842eefb01e74,
               arg3_m8370842eefb01e74,
               arg4_m8370842eefb01e74,
               Climate.Parameter.point(1.1F),
               arg5_m8370842eefb01e74,
               arg6_m8370842eefb01e74
            ),
            arg7_m8370842eefb01e74
         )
      );
   }

   private ResourceKey<Biome> pickBadlandsBiome(int arg0_mb81df1e6a92ec4af, Climate.Parameter arg1_mb81df1e6a92ec4af) {
      if (arg0_mb81df1e6a92ec4af < 2) {
         return arg1_mb81df1e6a92ec4af.max() < 0L ? Biomes.BADLANDS : Biomes.ERODED_BADLANDS;
      } else {
         return arg0_mb81df1e6a92ec4af < 3 ? Biomes.BADLANDS : Biomes.WOODED_BADLANDS;
      }
   }

   @net.minecraft.util.VisibleForDebug
   public Climate.Parameter[] getErosionThresholds() {
      return this.erosions;
   }

   public List<Climate.ParameterPoint> spawnTarget() {
      Climate.Parameter local1_1_m5dece585a2f5db6b = Climate.Parameter.point(0.0F);
      float local2_2_m5dece585a2f5db6b = 0.16F;
      return List.of(
         new Climate.ParameterPoint(
            this.FULL_RANGE,
            this.FULL_RANGE,
            Climate.Parameter.span(this.inlandContinentalness, this.FULL_RANGE),
            this.FULL_RANGE,
            local1_1_m5dece585a2f5db6b,
            Climate.Parameter.span(-1.0F, -0.16F),
            0L
         ),
         new Climate.ParameterPoint(
            this.FULL_RANGE,
            this.FULL_RANGE,
            Climate.Parameter.span(this.inlandContinentalness, this.FULL_RANGE),
            this.FULL_RANGE,
            local1_1_m5dece585a2f5db6b,
            Climate.Parameter.span(0.16F, 1.0F),
            0L
         )
      );
   }

   public String getDebugStringForTemperature(double arg0_m14960245744c6720) {
      return getDebugStringForNoiseValue(arg0_m14960245744c6720, this.temperatures);
   }

   private ResourceKey<Biome> pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(
      int arg0_m2e74fa46e41023b7, int arg1_m2e74fa46e41023b7, Climate.Parameter arg2_m2e74fa46e41023b7
   ) {
      return arg0_m2e74fa46e41023b7 == 0
         ? this.pickSlopeBiome(arg0_m2e74fa46e41023b7, arg1_m2e74fa46e41023b7, arg2_m2e74fa46e41023b7)
         : this.pickMiddleBiomeOrBadlandsIfHot(arg0_m2e74fa46e41023b7, arg1_m2e74fa46e41023b7, arg2_m2e74fa46e41023b7);
   }

   private static String getDebugStringForNoiseValue(double arg0_m28a036af4f7daf4e, Climate.Parameter[] arg1_m28a036af4f7daf4e) {
      double local3_1_m28a036af4f7daf4e = Climate.quantizeCoord((float)arg0_m28a036af4f7daf4e);

      for (int local5_2_m28a036af4f7daf4e = 0; local5_2_m28a036af4f7daf4e < arg1_m28a036af4f7daf4e.length; local5_2_m28a036af4f7daf4e++) {
         if (local3_1_m28a036af4f7daf4e < arg1_m28a036af4f7daf4e[local5_2_m28a036af4f7daf4e].max()) {
            return local5_2_m28a036af4f7daf4e + "";
         }
      }

      return "?";
   }

   public String getDebugStringForHumidity(double arg0_ma7dfcf84fd7568b6) {
      return getDebugStringForNoiseValue(arg0_ma7dfcf84fd7568b6, this.humidities);
   }

   protected void addBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_me06225f29c8f758b) {
      if (SharedConstants.debugGenerateSquareTerrainWithoutNoise) {
         this.addDebugBiomes(arg0_me06225f29c8f758b);
      } else {
         this.addOffCoastBiomes(arg0_me06225f29c8f758b);
         this.addInlandBiomes(arg0_me06225f29c8f758b);
         this.addUndergroundBiomes(arg0_me06225f29c8f758b);
      }
   }

   private ResourceKey<Biome> pickShatteredCoastBiome(int arg0_m44e01e2ed1929d12, int arg1_m44e01e2ed1929d12, Climate.Parameter arg2_m44e01e2ed1929d12) {
      ResourceKey<Biome> local4_3_m44e01e2ed1929d12 = arg2_m44e01e2ed1929d12.max() >= 0L
         ? this.pickMiddleBiome(arg0_m44e01e2ed1929d12, arg1_m44e01e2ed1929d12, arg2_m44e01e2ed1929d12)
         : this.pickBeachBiome(arg0_m44e01e2ed1929d12, arg1_m44e01e2ed1929d12);
      return this.maybePickWindsweptSavannaBiome(arg0_m44e01e2ed1929d12, arg1_m44e01e2ed1929d12, arg2_m44e01e2ed1929d12, local4_3_m44e01e2ed1929d12);
   }

   @net.minecraft.util.VisibleForDebug
   public Climate.Parameter[] getPeaksAndValleysThresholds() {
      return new Climate.Parameter[]{
         Climate.Parameter.span(-2.0F, NoiseRouterData.peaksAndValleys(0.05F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.05F), NoiseRouterData.peaksAndValleys(0.26666668F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.26666668F), NoiseRouterData.peaksAndValleys(0.4F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.4F), NoiseRouterData.peaksAndValleys(0.56666666F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.56666666F), 2.0F)
      };
   }

   private ResourceKey<Biome> pickPlateauBiome(int arg0_m871f5815930a87ce, int arg1_m871f5815930a87ce, Climate.Parameter arg2_m871f5815930a87ce) {
      if (arg2_m871f5815930a87ce.max() >= 0L) {
         ResourceKey<Biome> local4_1_m871f5815930a87ce = this.PLATEAU_BIOMES_VARIANT[arg0_m871f5815930a87ce][arg1_m871f5815930a87ce];
         if (local4_1_m871f5815930a87ce != null) {
            return local4_1_m871f5815930a87ce;
         }
      }

      return this.PLATEAU_BIOMES[arg0_m871f5815930a87ce][arg1_m871f5815930a87ce];
   }

   private ResourceKey<Biome> maybePickWindsweptSavannaBiome(
      int arg0_m866f448a65881e11, int arg1_m866f448a65881e11, Climate.Parameter arg2_m866f448a65881e11, ResourceKey<Biome> arg3_m866f448a65881e11
   ) {
      return arg0_m866f448a65881e11 > 1 && arg1_m866f448a65881e11 < 4 && arg2_m866f448a65881e11.max() >= 0L ? Biomes.WINDSWEPT_SAVANNA : arg3_m866f448a65881e11;
   }

   private ResourceKey<Biome> pickShatteredBiome(int arg0_m3c202895d18304f7, int arg1_m3c202895d18304f7, Climate.Parameter arg2_m3c202895d18304f7) {
      ResourceKey<Biome> local4_1_m3c202895d18304f7 = this.SHATTERED_BIOMES[arg0_m3c202895d18304f7][arg1_m3c202895d18304f7];
      return local4_1_m3c202895d18304f7 == null
         ? this.pickMiddleBiome(arg0_m3c202895d18304f7, arg1_m3c202895d18304f7, arg2_m3c202895d18304f7)
         : local4_1_m3c202895d18304f7;
   }

   private void addLowSlice(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m04b9907a1f030ec6, Climate.Parameter arg1_m04b9907a1f030ec6) {
      this.addSurfaceBiome(
         arg0_m04b9907a1f030ec6,
         this.FULL_RANGE,
         this.FULL_RANGE,
         this.coastContinentalness,
         Climate.Parameter.span(this.erosions[0], this.erosions[2]),
         arg1_m04b9907a1f030ec6,
         0.0F,
         Biomes.STONY_SHORE
      );
      this.addSurfaceBiome(
         arg0_m04b9907a1f030ec6,
         Climate.Parameter.span(this.temperatures[1], this.temperatures[2]),
         this.FULL_RANGE,
         Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_m04b9907a1f030ec6,
         0.0F,
         Biomes.SWAMP
      );
      this.addSurfaceBiome(
         arg0_m04b9907a1f030ec6,
         Climate.Parameter.span(this.temperatures[3], this.temperatures[4]),
         this.FULL_RANGE,
         Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_m04b9907a1f030ec6,
         0.0F,
         Biomes.MANGROVE_SWAMP
      );

      for (int local3_1_m04b9907a1f030ec6 = 0; local3_1_m04b9907a1f030ec6 < this.temperatures.length; local3_1_m04b9907a1f030ec6++) {
         Climate.Parameter local4_2_m04b9907a1f030ec6 = this.temperatures[local3_1_m04b9907a1f030ec6];

         for (int local5_3_m04b9907a1f030ec6 = 0; local5_3_m04b9907a1f030ec6 < this.humidities.length; local5_3_m04b9907a1f030ec6++) {
            Climate.Parameter local6_4_m04b9907a1f030ec6 = this.humidities[local5_3_m04b9907a1f030ec6];
            ResourceKey<Biome> local7_5_m04b9907a1f030ec6 = this.pickMiddleBiome(local3_1_m04b9907a1f030ec6, local5_3_m04b9907a1f030ec6, arg1_m04b9907a1f030ec6);
            ResourceKey<Biome> local8_6_m04b9907a1f030ec6 = this.pickMiddleBiomeOrBadlandsIfHot(
               local3_1_m04b9907a1f030ec6, local5_3_m04b9907a1f030ec6, arg1_m04b9907a1f030ec6
            );
            ResourceKey<Biome> local9_7_m04b9907a1f030ec6 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(
               local3_1_m04b9907a1f030ec6, local5_3_m04b9907a1f030ec6, arg1_m04b9907a1f030ec6
            );
            ResourceKey<Biome> local10_8_m04b9907a1f030ec6 = this.pickBeachBiome(local3_1_m04b9907a1f030ec6, local5_3_m04b9907a1f030ec6);
            ResourceKey<Biome> local11_9_m04b9907a1f030ec6 = this.maybePickWindsweptSavannaBiome(
               local3_1_m04b9907a1f030ec6, local5_3_m04b9907a1f030ec6, arg1_m04b9907a1f030ec6, local7_5_m04b9907a1f030ec6
            );
            ResourceKey<Biome> local12_10_m04b9907a1f030ec6 = this.pickShatteredCoastBiome(
               local3_1_m04b9907a1f030ec6, local5_3_m04b9907a1f030ec6, arg1_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               this.nearInlandContinentalness,
               Climate.Parameter.span(this.erosions[0], this.erosions[1]),
               arg1_m04b9907a1f030ec6,
               0.0F,
               local8_6_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               Climate.Parameter.span(this.erosions[0], this.erosions[1]),
               arg1_m04b9907a1f030ec6,
               0.0F,
               local9_7_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               this.nearInlandContinentalness,
               Climate.Parameter.span(this.erosions[2], this.erosions[3]),
               arg1_m04b9907a1f030ec6,
               0.0F,
               local7_5_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               Climate.Parameter.span(this.erosions[2], this.erosions[3]),
               arg1_m04b9907a1f030ec6,
               0.0F,
               local8_6_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               this.coastContinentalness,
               Climate.Parameter.span(this.erosions[3], this.erosions[4]),
               arg1_m04b9907a1f030ec6,
               0.0F,
               local10_8_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
               this.erosions[4],
               arg1_m04b9907a1f030ec6,
               0.0F,
               local7_5_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               this.coastContinentalness,
               this.erosions[5],
               arg1_m04b9907a1f030ec6,
               0.0F,
               local12_10_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               this.nearInlandContinentalness,
               this.erosions[5],
               arg1_m04b9907a1f030ec6,
               0.0F,
               local11_9_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[5],
               arg1_m04b9907a1f030ec6,
               0.0F,
               local7_5_m04b9907a1f030ec6
            );
            this.addSurfaceBiome(
               arg0_m04b9907a1f030ec6,
               local4_2_m04b9907a1f030ec6,
               local6_4_m04b9907a1f030ec6,
               this.coastContinentalness,
               this.erosions[6],
               arg1_m04b9907a1f030ec6,
               0.0F,
               local10_8_m04b9907a1f030ec6
            );
            if (local3_1_m04b9907a1f030ec6 == 0) {
               this.addSurfaceBiome(
                  arg0_m04b9907a1f030ec6,
                  local4_2_m04b9907a1f030ec6,
                  local6_4_m04b9907a1f030ec6,
                  Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
                  this.erosions[6],
                  arg1_m04b9907a1f030ec6,
                  0.0F,
                  local7_5_m04b9907a1f030ec6
               );
            }
         }
      }
   }

   public String getDebugStringForErosion(double arg0_m5894fe88c0cbfba9) {
      return getDebugStringForNoiseValue(arg0_m5894fe88c0cbfba9, this.erosions);
   }

   private void addMidSlice(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_mab3877c38515f82b, Climate.Parameter arg1_mab3877c38515f82b) {
      this.addSurfaceBiome(
         arg0_mab3877c38515f82b,
         this.FULL_RANGE,
         this.FULL_RANGE,
         this.coastContinentalness,
         Climate.Parameter.span(this.erosions[0], this.erosions[2]),
         arg1_mab3877c38515f82b,
         0.0F,
         Biomes.STONY_SHORE
      );
      this.addSurfaceBiome(
         arg0_mab3877c38515f82b,
         Climate.Parameter.span(this.temperatures[1], this.temperatures[2]),
         this.FULL_RANGE,
         Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_mab3877c38515f82b,
         0.0F,
         Biomes.SWAMP
      );
      this.addSurfaceBiome(
         arg0_mab3877c38515f82b,
         Climate.Parameter.span(this.temperatures[3], this.temperatures[4]),
         this.FULL_RANGE,
         Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_mab3877c38515f82b,
         0.0F,
         Biomes.MANGROVE_SWAMP
      );

      for (int local3_1_mab3877c38515f82b = 0; local3_1_mab3877c38515f82b < this.temperatures.length; local3_1_mab3877c38515f82b++) {
         Climate.Parameter local4_2_mab3877c38515f82b = this.temperatures[local3_1_mab3877c38515f82b];

         for (int local5_3_mab3877c38515f82b = 0; local5_3_mab3877c38515f82b < this.humidities.length; local5_3_mab3877c38515f82b++) {
            Climate.Parameter local6_4_mab3877c38515f82b = this.humidities[local5_3_mab3877c38515f82b];
            ResourceKey<Biome> local7_5_mab3877c38515f82b = this.pickMiddleBiome(local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b);
            ResourceKey<Biome> local8_6_mab3877c38515f82b = this.pickMiddleBiomeOrBadlandsIfHot(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b
            );
            ResourceKey<Biome> local9_7_mab3877c38515f82b = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b
            );
            ResourceKey<Biome> local10_8_mab3877c38515f82b = this.pickShatteredBiome(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b
            );
            ResourceKey<Biome> local11_9_mab3877c38515f82b = this.pickPlateauBiome(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b
            );
            ResourceKey<Biome> local12_10_mab3877c38515f82b = this.pickBeachBiome(local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b);
            ResourceKey<Biome> local13_11_mab3877c38515f82b = this.maybePickWindsweptSavannaBiome(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b, local7_5_mab3877c38515f82b
            );
            ResourceKey<Biome> local14_12_mab3877c38515f82b = this.pickShatteredCoastBiome(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b
            );
            ResourceKey<Biome> local15_13_mab3877c38515f82b = this.pickSlopeBiome(
               local3_1_mab3877c38515f82b, local5_3_mab3877c38515f82b, arg1_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
               this.erosions[0],
               arg1_mab3877c38515f82b,
               0.0F,
               local15_13_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               Climate.Parameter.span(this.nearInlandContinentalness, this.midInlandContinentalness),
               this.erosions[1],
               arg1_mab3877c38515f82b,
               0.0F,
               local9_7_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               this.farInlandContinentalness,
               this.erosions[1],
               arg1_mab3877c38515f82b,
               0.0F,
               local3_1_mab3877c38515f82b == 0 ? local15_13_mab3877c38515f82b : local11_9_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               this.nearInlandContinentalness,
               this.erosions[2],
               arg1_mab3877c38515f82b,
               0.0F,
               local7_5_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               this.midInlandContinentalness,
               this.erosions[2],
               arg1_mab3877c38515f82b,
               0.0F,
               local8_6_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               this.farInlandContinentalness,
               this.erosions[2],
               arg1_mab3877c38515f82b,
               0.0F,
               local11_9_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness),
               this.erosions[3],
               arg1_mab3877c38515f82b,
               0.0F,
               local7_5_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[3],
               arg1_mab3877c38515f82b,
               0.0F,
               local8_6_mab3877c38515f82b
            );
            if (arg1_mab3877c38515f82b.max() < 0L) {
               this.addSurfaceBiome(
                  arg0_mab3877c38515f82b,
                  local4_2_mab3877c38515f82b,
                  local6_4_mab3877c38515f82b,
                  this.coastContinentalness,
                  this.erosions[4],
                  arg1_mab3877c38515f82b,
                  0.0F,
                  local12_10_mab3877c38515f82b
               );
               this.addSurfaceBiome(
                  arg0_mab3877c38515f82b,
                  local4_2_mab3877c38515f82b,
                  local6_4_mab3877c38515f82b,
                  Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
                  this.erosions[4],
                  arg1_mab3877c38515f82b,
                  0.0F,
                  local7_5_mab3877c38515f82b
               );
            } else {
               this.addSurfaceBiome(
                  arg0_mab3877c38515f82b,
                  local4_2_mab3877c38515f82b,
                  local6_4_mab3877c38515f82b,
                  Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
                  this.erosions[4],
                  arg1_mab3877c38515f82b,
                  0.0F,
                  local7_5_mab3877c38515f82b
               );
            }

            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               this.coastContinentalness,
               this.erosions[5],
               arg1_mab3877c38515f82b,
               0.0F,
               local14_12_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               this.nearInlandContinentalness,
               this.erosions[5],
               arg1_mab3877c38515f82b,
               0.0F,
               local13_11_mab3877c38515f82b
            );
            this.addSurfaceBiome(
               arg0_mab3877c38515f82b,
               local4_2_mab3877c38515f82b,
               local6_4_mab3877c38515f82b,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[5],
               arg1_mab3877c38515f82b,
               0.0F,
               local10_8_mab3877c38515f82b
            );
            if (arg1_mab3877c38515f82b.max() < 0L) {
               this.addSurfaceBiome(
                  arg0_mab3877c38515f82b,
                  local4_2_mab3877c38515f82b,
                  local6_4_mab3877c38515f82b,
                  this.coastContinentalness,
                  this.erosions[6],
                  arg1_mab3877c38515f82b,
                  0.0F,
                  local12_10_mab3877c38515f82b
               );
            } else {
               this.addSurfaceBiome(
                  arg0_mab3877c38515f82b,
                  local4_2_mab3877c38515f82b,
                  local6_4_mab3877c38515f82b,
                  this.coastContinentalness,
                  this.erosions[6],
                  arg1_mab3877c38515f82b,
                  0.0F,
                  local7_5_mab3877c38515f82b
               );
            }

            if (local3_1_mab3877c38515f82b == 0) {
               this.addSurfaceBiome(
                  arg0_mab3877c38515f82b,
                  local4_2_mab3877c38515f82b,
                  local6_4_mab3877c38515f82b,
                  Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness),
                  this.erosions[6],
                  arg1_mab3877c38515f82b,
                  0.0F,
                  local7_5_mab3877c38515f82b
               );
            }
         }
      }
   }

   @net.minecraft.util.VisibleForDebug
   public Climate.Parameter[] getContinentalnessThresholds() {
      return new Climate.Parameter[]{
         this.mushroomFieldsContinentalness,
         this.deepOceanContinentalness,
         this.oceanContinentalness,
         this.coastContinentalness,
         this.nearInlandContinentalness,
         this.midInlandContinentalness,
         this.farInlandContinentalness
      };
   }

   public static boolean isDeepDarkRegion(
      DensityFunction arg0_m0355a04be5cd12f7, DensityFunction arg1_m0355a04be5cd12f7, DensityFunction.FunctionContext arg2_m0355a04be5cd12f7
   ) {
      return arg0_m0355a04be5cd12f7.compute(arg2_m0355a04be5cd12f7) < -0.225F && arg1_m0355a04be5cd12f7.compute(arg2_m0355a04be5cd12f7) > 0.9F;
   }

   private void addDebugBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m489595867078f8b3) {
      HolderLookup.Provider local2_1_m489595867078f8b3 = VanillaRegistries.createLookup();
      HolderGetter<DensityFunction> local3_2_m489595867078f8b3 = local2_1_m489595867078f8b3.lookupOrThrow(Registries.DENSITY_FUNCTION);
      DensityFunctions.Spline.Coordinate local4_3_m489595867078f8b3 = new DensityFunctions.Spline.Coordinate(
         local3_2_m489595867078f8b3.getOrThrow(NoiseRouterData.CONTINENTS)
      );
      DensityFunctions.Spline.Coordinate local5_4_m489595867078f8b3 = new DensityFunctions.Spline.Coordinate(
         local3_2_m489595867078f8b3.getOrThrow(NoiseRouterData.EROSION)
      );
      DensityFunctions.Spline.Coordinate local6_5_m489595867078f8b3 = new DensityFunctions.Spline.Coordinate(
         local3_2_m489595867078f8b3.getOrThrow(NoiseRouterData.RIDGES_FOLDED)
      );
      arg0_m489595867078f8b3.accept(
         Pair.of(
            Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(0.0F), this.FULL_RANGE, 0.01F),
            Biomes.PLAINS
         )
      );
      if (TerrainProvider.buildErosionOffsetSpline(
         local5_4_m489595867078f8b3, local6_5_m489595867078f8b3, -0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, ToFloatFunction.IDENTITY
      ) instanceof CubicSpline.Multipoint<?, ?> local7_6_m489595867078f8b3) {
         ResourceKey<Biome> local8_7_m489595867078f8b3 = Biomes.DESERT;

         for (float local12_9_m489595867078f8b3 : local7_6_m489595867078f8b3.locations()) {
            arg0_m489595867078f8b3.accept(
               Pair.of(
                  Climate.parameters(
                     this.FULL_RANGE,
                     this.FULL_RANGE,
                     this.FULL_RANGE,
                     Climate.Parameter.point(local12_9_m489595867078f8b3),
                     Climate.Parameter.point(0.0F),
                     this.FULL_RANGE,
                     0.0F
                  ),
                  local8_7_m489595867078f8b3
               )
            );
            local8_7_m489595867078f8b3 = local8_7_m489595867078f8b3 == Biomes.DESERT ? Biomes.BADLANDS : Biomes.DESERT;
         }
      }

      if (TerrainProvider.overworldOffset(local4_3_m489595867078f8b3, local5_4_m489595867078f8b3, local6_5_m489595867078f8b3, false) instanceof CubicSpline.Multipoint<?, ?> local7_14_m489595867078f8b3
         )
       {
         for (float local11_16_m489595867078f8b3 : local7_14_m489595867078f8b3.locations()) {
            arg0_m489595867078f8b3.accept(
               Pair.of(
                  Climate.parameters(
                     this.FULL_RANGE,
                     this.FULL_RANGE,
                     Climate.Parameter.point(local11_16_m489595867078f8b3),
                     this.FULL_RANGE,
                     Climate.Parameter.point(0.0F),
                     this.FULL_RANGE,
                     0.0F
                  ),
                  Biomes.SNOWY_TAIGA
               )
            );
         }
      }
   }

   public static String getDebugStringForPeaksAndValleys(double arg0_mfd91142deb3b9ebe) {
      if (arg0_mfd91142deb3b9ebe < NoiseRouterData.peaksAndValleys(0.05F)) {
         return "Valley";
      } else if (arg0_mfd91142deb3b9ebe < NoiseRouterData.peaksAndValleys(0.26666668F)) {
         return "Low";
      } else if (arg0_mfd91142deb3b9ebe < NoiseRouterData.peaksAndValleys(0.4F)) {
         return "Mid";
      } else {
         return arg0_mfd91142deb3b9ebe < NoiseRouterData.peaksAndValleys(0.56666666F) ? "High" : "Peak";
      }
   }

   private ResourceKey<Biome> pickPeakBiome(int arg0_m24700d6750cac707, int arg1_m24700d6750cac707, Climate.Parameter arg2_m24700d6750cac707) {
      if (arg0_m24700d6750cac707 <= 2) {
         return arg2_m24700d6750cac707.max() < 0L ? Biomes.JAGGED_PEAKS : Biomes.FROZEN_PEAKS;
      } else {
         return arg0_m24700d6750cac707 == 3 ? Biomes.STONY_PEAKS : this.pickBadlandsBiome(arg1_m24700d6750cac707, arg2_m24700d6750cac707);
      }
   }

   private ResourceKey<Biome> pickMiddleBiome(int arg0_m48146ca81f5999b0, int arg1_m48146ca81f5999b0, Climate.Parameter arg2_m48146ca81f5999b0) {
      if (arg2_m48146ca81f5999b0.max() < 0L) {
         return this.MIDDLE_BIOMES[arg0_m48146ca81f5999b0][arg1_m48146ca81f5999b0];
      }

      ResourceKey<Biome> local4_2_m48146ca81f5999b0 = this.MIDDLE_BIOMES_VARIANT[arg0_m48146ca81f5999b0][arg1_m48146ca81f5999b0];
      return local4_2_m48146ca81f5999b0 == null ? this.MIDDLE_BIOMES[arg0_m48146ca81f5999b0][arg1_m48146ca81f5999b0] : local4_2_m48146ca81f5999b0;
   }

   @net.minecraft.util.VisibleForDebug
   public Climate.Parameter[] getWeirdnessThresholds() {
      return new Climate.Parameter[]{Climate.Parameter.span(-2.0F, 0.0F), Climate.Parameter.span(0.0F, 2.0F)};
   }

   private void addValleys(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_mfdde99996d4762b2, Climate.Parameter arg1_mfdde99996d4762b2) {
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.FROZEN_RANGE,
         this.FULL_RANGE,
         this.coastContinentalness,
         Climate.Parameter.span(this.erosions[0], this.erosions[1]),
         arg1_mfdde99996d4762b2,
         0.0F,
         arg1_mfdde99996d4762b2.max() < 0L ? Biomes.STONY_SHORE : Biomes.FROZEN_RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.UNFROZEN_RANGE,
         this.FULL_RANGE,
         this.coastContinentalness,
         Climate.Parameter.span(this.erosions[0], this.erosions[1]),
         arg1_mfdde99996d4762b2,
         0.0F,
         arg1_mfdde99996d4762b2.max() < 0L ? Biomes.STONY_SHORE : Biomes.RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.FROZEN_RANGE,
         this.FULL_RANGE,
         this.nearInlandContinentalness,
         Climate.Parameter.span(this.erosions[0], this.erosions[1]),
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.FROZEN_RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.UNFROZEN_RANGE,
         this.FULL_RANGE,
         this.nearInlandContinentalness,
         Climate.Parameter.span(this.erosions[0], this.erosions[1]),
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.FROZEN_RANGE,
         this.FULL_RANGE,
         Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
         Climate.Parameter.span(this.erosions[2], this.erosions[5]),
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.FROZEN_RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.UNFROZEN_RANGE,
         this.FULL_RANGE,
         Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
         Climate.Parameter.span(this.erosions[2], this.erosions[5]),
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.FROZEN_RANGE,
         this.FULL_RANGE,
         this.coastContinentalness,
         this.erosions[6],
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.FROZEN_RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2, this.UNFROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, this.erosions[6], arg1_mfdde99996d4762b2, 0.0F, Biomes.RIVER
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         Climate.Parameter.span(this.temperatures[1], this.temperatures[2]),
         this.FULL_RANGE,
         Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.SWAMP
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         Climate.Parameter.span(this.temperatures[3], this.temperatures[4]),
         this.FULL_RANGE,
         Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.MANGROVE_SWAMP
      );
      this.addSurfaceBiome(
         arg0_mfdde99996d4762b2,
         this.FROZEN_RANGE,
         this.FULL_RANGE,
         Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness),
         this.erosions[6],
         arg1_mfdde99996d4762b2,
         0.0F,
         Biomes.FROZEN_RIVER
      );

      for (int local3_5_mfdde99996d4762b2 = 0; local3_5_mfdde99996d4762b2 < this.temperatures.length; local3_5_mfdde99996d4762b2++) {
         Climate.Parameter local4_6_mfdde99996d4762b2 = this.temperatures[local3_5_mfdde99996d4762b2];

         for (int local5_7_mfdde99996d4762b2 = 0; local5_7_mfdde99996d4762b2 < this.humidities.length; local5_7_mfdde99996d4762b2++) {
            Climate.Parameter local6_8_mfdde99996d4762b2 = this.humidities[local5_7_mfdde99996d4762b2];
            ResourceKey<Biome> local7_9_mfdde99996d4762b2 = this.pickMiddleBiomeOrBadlandsIfHot(
               local3_5_mfdde99996d4762b2, local5_7_mfdde99996d4762b2, arg1_mfdde99996d4762b2
            );
            this.addSurfaceBiome(
               arg0_mfdde99996d4762b2,
               local4_6_mfdde99996d4762b2,
               local6_8_mfdde99996d4762b2,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               Climate.Parameter.span(this.erosions[0], this.erosions[1]),
               arg1_mfdde99996d4762b2,
               0.0F,
               local7_9_mfdde99996d4762b2
            );
         }
      }
   }

   private void addInlandBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m2df11e7607175afb) {
      this.addMidSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(-1.0F, -0.93333334F));
      this.addHighSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(-0.93333334F, -0.7666667F));
      this.addPeaks(arg0_m2df11e7607175afb, Climate.Parameter.span(-0.7666667F, -0.56666666F));
      this.addHighSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(-0.56666666F, -0.4F));
      this.addMidSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(-0.4F, -0.26666668F));
      this.addLowSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(-0.26666668F, -0.05F));
      this.addValleys(arg0_m2df11e7607175afb, Climate.Parameter.span(-0.05F, 0.05F));
      this.addLowSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(0.05F, 0.26666668F));
      this.addMidSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(0.26666668F, 0.4F));
      this.addHighSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(0.4F, 0.56666666F));
      this.addPeaks(arg0_m2df11e7607175afb, Climate.Parameter.span(0.56666666F, 0.7666667F));
      this.addHighSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(0.7666667F, 0.93333334F));
      this.addMidSlice(arg0_m2df11e7607175afb, Climate.Parameter.span(0.93333334F, 1.0F));
   }

   private ResourceKey<Biome> pickMiddleBiomeOrBadlandsIfHot(int arg0_m1bcd87f0e50fa447, int arg1_m1bcd87f0e50fa447, Climate.Parameter arg2_m1bcd87f0e50fa447) {
      return arg0_m1bcd87f0e50fa447 == 4
         ? this.pickBadlandsBiome(arg1_m1bcd87f0e50fa447, arg2_m1bcd87f0e50fa447)
         : this.pickMiddleBiome(arg0_m1bcd87f0e50fa447, arg1_m1bcd87f0e50fa447, arg2_m1bcd87f0e50fa447);
   }

   private void addHighSlice(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_m081b364e585a4769, Climate.Parameter arg1_m081b364e585a4769) {
      for (int local3_1_m081b364e585a4769 = 0; local3_1_m081b364e585a4769 < this.temperatures.length; local3_1_m081b364e585a4769++) {
         Climate.Parameter local4_2_m081b364e585a4769 = this.temperatures[local3_1_m081b364e585a4769];

         for (int local5_3_m081b364e585a4769 = 0; local5_3_m081b364e585a4769 < this.humidities.length; local5_3_m081b364e585a4769++) {
            Climate.Parameter local6_4_m081b364e585a4769 = this.humidities[local5_3_m081b364e585a4769];
            ResourceKey<Biome> local7_5_m081b364e585a4769 = this.pickMiddleBiome(local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769);
            ResourceKey<Biome> local8_6_m081b364e585a4769 = this.pickMiddleBiomeOrBadlandsIfHot(
               local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769
            );
            ResourceKey<Biome> local9_7_m081b364e585a4769 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(
               local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769
            );
            ResourceKey<Biome> local10_8_m081b364e585a4769 = this.pickPlateauBiome(
               local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769
            );
            ResourceKey<Biome> local11_9_m081b364e585a4769 = this.pickShatteredBiome(
               local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769
            );
            ResourceKey<Biome> local12_10_m081b364e585a4769 = this.maybePickWindsweptSavannaBiome(
               local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769, local7_5_m081b364e585a4769
            );
            ResourceKey<Biome> local13_11_m081b364e585a4769 = this.pickSlopeBiome(
               local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769
            );
            ResourceKey<Biome> local14_12_m081b364e585a4769 = this.pickPeakBiome(local3_1_m081b364e585a4769, local5_3_m081b364e585a4769, arg1_m081b364e585a4769);
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               this.coastContinentalness,
               Climate.Parameter.span(this.erosions[0], this.erosions[1]),
               arg1_m081b364e585a4769,
               0.0F,
               local7_5_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               this.nearInlandContinentalness,
               this.erosions[0],
               arg1_m081b364e585a4769,
               0.0F,
               local13_11_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[0],
               arg1_m081b364e585a4769,
               0.0F,
               local14_12_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               this.nearInlandContinentalness,
               this.erosions[1],
               arg1_m081b364e585a4769,
               0.0F,
               local9_7_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[1],
               arg1_m081b364e585a4769,
               0.0F,
               local13_11_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness),
               Climate.Parameter.span(this.erosions[2], this.erosions[3]),
               arg1_m081b364e585a4769,
               0.0F,
               local7_5_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[2],
               arg1_m081b364e585a4769,
               0.0F,
               local10_8_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               this.midInlandContinentalness,
               this.erosions[3],
               arg1_m081b364e585a4769,
               0.0F,
               local8_6_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               this.farInlandContinentalness,
               this.erosions[3],
               arg1_m081b364e585a4769,
               0.0F,
               local10_8_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
               this.erosions[4],
               arg1_m081b364e585a4769,
               0.0F,
               local7_5_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness),
               this.erosions[5],
               arg1_m081b364e585a4769,
               0.0F,
               local12_10_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness),
               this.erosions[5],
               arg1_m081b364e585a4769,
               0.0F,
               local11_9_m081b364e585a4769
            );
            this.addSurfaceBiome(
               arg0_m081b364e585a4769,
               local4_2_m081b364e585a4769,
               local6_4_m081b364e585a4769,
               Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness),
               this.erosions[6],
               arg1_m081b364e585a4769,
               0.0F,
               local7_5_m081b364e585a4769
            );
         }
      }
   }

   private ResourceKey<Biome> pickSlopeBiome(int arg0_me51d7967faaf230c, int arg1_me51d7967faaf230c, Climate.Parameter arg2_me51d7967faaf230c) {
      if (arg0_me51d7967faaf230c >= 3) {
         return this.pickPlateauBiome(arg0_me51d7967faaf230c, arg1_me51d7967faaf230c, arg2_me51d7967faaf230c);
      } else {
         return arg1_me51d7967faaf230c <= 1 ? Biomes.SNOWY_SLOPES : Biomes.GROVE;
      }
   }

   private void addUndergroundBiome(
      Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> arg0_ma169462b56801b12,
      Climate.Parameter arg1_ma169462b56801b12,
      Climate.Parameter arg2_ma169462b56801b12,
      Climate.Parameter arg3_ma169462b56801b12,
      Climate.Parameter arg4_ma169462b56801b12,
      Climate.Parameter arg5_ma169462b56801b12,
      float arg6_ma169462b56801b12,
      ResourceKey<Biome> arg7_ma169462b56801b12
   ) {
      arg0_ma169462b56801b12.accept(
         Pair.of(
            Climate.parameters(
               arg1_ma169462b56801b12,
               arg2_ma169462b56801b12,
               arg3_ma169462b56801b12,
               arg4_ma169462b56801b12,
               Climate.Parameter.span(0.2F, 0.9F),
               arg5_ma169462b56801b12,
               arg6_ma169462b56801b12
            ),
            arg7_ma169462b56801b12
         )
      );
   }
}
