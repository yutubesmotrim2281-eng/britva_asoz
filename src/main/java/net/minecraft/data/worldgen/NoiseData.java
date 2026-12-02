package net.minecraft.data.worldgen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseData {
   @Deprecated
   public static final NormalNoise.NoiseParameters DEFAULT_SHIFT = new NormalNoise.NoiseParameters(-3, 1.0, 1.0, 1.0, 0.0);

   private static void registerBiomeNoises(
      BootstrapContext<NormalNoise.NoiseParameters> arg0_m0d5d8f2ac1df849c,
      int arg1_m0d5d8f2ac1df849c,
      ResourceKey<NormalNoise.NoiseParameters> arg2_m0d5d8f2ac1df849c,
      ResourceKey<NormalNoise.NoiseParameters> arg3_m0d5d8f2ac1df849c,
      ResourceKey<NormalNoise.NoiseParameters> arg4_m0d5d8f2ac1df849c,
      ResourceKey<NormalNoise.NoiseParameters> arg5_m0d5d8f2ac1df849c
   ) {
      register(arg0_m0d5d8f2ac1df849c, arg2_m0d5d8f2ac1df849c, -10 + arg1_m0d5d8f2ac1df849c, 1.5, 0.0, 1.0, 0.0, 0.0, 0.0);
      register(arg0_m0d5d8f2ac1df849c, arg3_m0d5d8f2ac1df849c, -8 + arg1_m0d5d8f2ac1df849c, 1.0, 1.0, 0.0, 0.0, 0.0, 0.0);
      register(arg0_m0d5d8f2ac1df849c, arg4_m0d5d8f2ac1df849c, -9 + arg1_m0d5d8f2ac1df849c, 1.0, 1.0, 2.0, 2.0, 2.0, 1.0, 1.0, 1.0, 1.0);
      register(arg0_m0d5d8f2ac1df849c, arg5_m0d5d8f2ac1df849c, -9 + arg1_m0d5d8f2ac1df849c, 1.0, 1.0, 0.0, 1.0, 1.0);
   }

   private static void register(
      BootstrapContext<NormalNoise.NoiseParameters> arg0_m46b0272a9ac19980,
      ResourceKey<NormalNoise.NoiseParameters> arg1_m46b0272a9ac19980,
      int arg2_m46b0272a9ac19980,
      double arg3_m46b0272a9ac19980,
      double... arg4_m46b0272a9ac19980
   ) {
      arg0_m46b0272a9ac19980.register(
         arg1_m46b0272a9ac19980, new NormalNoise.NoiseParameters(arg2_m46b0272a9ac19980, arg3_m46b0272a9ac19980, arg4_m46b0272a9ac19980)
      );
   }

   public static void bootstrap(BootstrapContext<NormalNoise.NoiseParameters> arg0_mad3cca6eba9ec100) {
      registerBiomeNoises(arg0_mad3cca6eba9ec100, 0, Noises.TEMPERATURE, Noises.VEGETATION, Noises.CONTINENTALNESS, Noises.EROSION);
      registerBiomeNoises(arg0_mad3cca6eba9ec100, -2, Noises.TEMPERATURE_LARGE, Noises.VEGETATION_LARGE, Noises.CONTINENTALNESS_LARGE, Noises.EROSION_LARGE);
      register(arg0_mad3cca6eba9ec100, Noises.RIDGE, -7, 1.0, 2.0, 1.0, 0.0, 0.0, 0.0);
      arg0_mad3cca6eba9ec100.register(Noises.SHIFT, DEFAULT_SHIFT);
      register(arg0_mad3cca6eba9ec100, Noises.AQUIFER_BARRIER, -3, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.AQUIFER_FLUID_LEVEL_FLOODEDNESS, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.AQUIFER_LAVA, -1, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.AQUIFER_FLUID_LEVEL_SPREAD, -5, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.PILLAR, -7, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.PILLAR_RARENESS, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.PILLAR_THICKNESS, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_2D, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_2D_ELEVATION, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_2D_MODULATOR, -11, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_2D_THICKNESS, -11, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_3D_1, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_3D_2, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_3D_RARITY, -11, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_3D_THICKNESS, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_ROUGHNESS, -5, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SPAGHETTI_ROUGHNESS_MODULATOR, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.CAVE_ENTRANCE, -7, 0.4, 0.5, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.CAVE_LAYER, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.CAVE_CHEESE, -8, 0.5, 1.0, 2.0, 1.0, 2.0, 1.0, 0.0, 2.0, 0.0);
      register(arg0_mad3cca6eba9ec100, Noises.ORE_VEININESS, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ORE_VEIN_A, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ORE_VEIN_B, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ORE_GAP, -5, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.NOODLE, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.NOODLE_THICKNESS, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.NOODLE_RIDGE_A, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.NOODLE_RIDGE_B, -7, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.JAGGED, -16, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SURFACE, -6, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SURFACE_SECONDARY, -6, 1.0, 1.0, 0.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.CLAY_BANDS_OFFSET, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.BADLANDS_PILLAR, -2, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.BADLANDS_PILLAR_ROOF, -8, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.BADLANDS_SURFACE, -6, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ICEBERG_PILLAR, -6, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ICEBERG_PILLAR_ROOF, -3, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ICEBERG_SURFACE, -6, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SWAMP, -2, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.CALCITE, -9, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.GRAVEL, -8, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.POWDER_SNOW, -6, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.PACKED_ICE, -7, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.ICE, -4, 1.0, 1.0, 1.0, 1.0);
      register(arg0_mad3cca6eba9ec100, Noises.SOUL_SAND_LAYER, -8, 1.0, 1.0, 1.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.013333333333333334);
      register(arg0_mad3cca6eba9ec100, Noises.GRAVEL_LAYER, -8, 1.0, 1.0, 1.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.013333333333333334);
      register(arg0_mad3cca6eba9ec100, Noises.PATCH, -5, 1.0, 0.0, 0.0, 0.0, 0.0, 0.013333333333333334);
      register(arg0_mad3cca6eba9ec100, Noises.NETHERRACK, -3, 1.0, 0.0, 0.0, 0.35);
      register(arg0_mad3cca6eba9ec100, Noises.NETHER_WART, -3, 1.0, 0.0, 0.0, 0.9);
      register(arg0_mad3cca6eba9ec100, Noises.NETHER_STATE_SELECTOR, -4, 1.0);
   }
}
