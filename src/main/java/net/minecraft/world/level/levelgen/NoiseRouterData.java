package net.minecraft.world.level.levelgen;

import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseRouterData {
   public static final float GLOBAL_OFFSET = -0.50375F;
   private static final float ORE_THICKNESS = 0.08F;
   private static final double VEININESS_FREQUENCY = 1.5;
   private static final double NOODLE_SPACING_AND_STRAIGHTNESS = 1.5;
   private static final double SURFACE_DENSITY_THRESHOLD = 1.5625;
   private static final double CHEESE_NOISE_TARGET = -0.703125;
   public static final int ISLAND_CHUNK_DISTANCE = 64;
   public static final long ISLAND_CHUNK_DISTANCE_SQR = 4096L;
   private static final DensityFunction BLENDING_FACTOR = DensityFunctions.constant(10.0);
   private static final DensityFunction BLENDING_JAGGEDNESS = DensityFunctions.zero();
   private static final ResourceKey<DensityFunction> ZERO = createKey("zero");
   private static final ResourceKey<DensityFunction> Y = createKey("y");
   private static final ResourceKey<DensityFunction> SHIFT_X = createKey("shift_x");
   private static final ResourceKey<DensityFunction> SHIFT_Z = createKey("shift_z");
   private static final ResourceKey<DensityFunction> BASE_3D_NOISE_OVERWORLD = createKey("overworld/base_3d_noise");
   private static final ResourceKey<DensityFunction> BASE_3D_NOISE_NETHER = createKey("nether/base_3d_noise");
   private static final ResourceKey<DensityFunction> BASE_3D_NOISE_END = createKey("end/base_3d_noise");
   public static final ResourceKey<DensityFunction> CONTINENTS = createKey("overworld/continents");
   public static final ResourceKey<DensityFunction> EROSION = createKey("overworld/erosion");
   public static final ResourceKey<DensityFunction> RIDGES = createKey("overworld/ridges");
   public static final ResourceKey<DensityFunction> RIDGES_FOLDED = createKey("overworld/ridges_folded");
   public static final ResourceKey<DensityFunction> OFFSET = createKey("overworld/offset");
   public static final ResourceKey<DensityFunction> FACTOR = createKey("overworld/factor");
   public static final ResourceKey<DensityFunction> JAGGEDNESS = createKey("overworld/jaggedness");
   public static final ResourceKey<DensityFunction> DEPTH = createKey("overworld/depth");
   private static final ResourceKey<DensityFunction> SLOPED_CHEESE = createKey("overworld/sloped_cheese");
   public static final ResourceKey<DensityFunction> CONTINENTS_LARGE = createKey("overworld_large_biomes/continents");
   public static final ResourceKey<DensityFunction> EROSION_LARGE = createKey("overworld_large_biomes/erosion");
   private static final ResourceKey<DensityFunction> OFFSET_LARGE = createKey("overworld_large_biomes/offset");
   private static final ResourceKey<DensityFunction> FACTOR_LARGE = createKey("overworld_large_biomes/factor");
   private static final ResourceKey<DensityFunction> JAGGEDNESS_LARGE = createKey("overworld_large_biomes/jaggedness");
   private static final ResourceKey<DensityFunction> DEPTH_LARGE = createKey("overworld_large_biomes/depth");
   private static final ResourceKey<DensityFunction> SLOPED_CHEESE_LARGE = createKey("overworld_large_biomes/sloped_cheese");
   private static final ResourceKey<DensityFunction> OFFSET_AMPLIFIED = createKey("overworld_amplified/offset");
   private static final ResourceKey<DensityFunction> FACTOR_AMPLIFIED = createKey("overworld_amplified/factor");
   private static final ResourceKey<DensityFunction> JAGGEDNESS_AMPLIFIED = createKey("overworld_amplified/jaggedness");
   private static final ResourceKey<DensityFunction> DEPTH_AMPLIFIED = createKey("overworld_amplified/depth");
   private static final ResourceKey<DensityFunction> SLOPED_CHEESE_AMPLIFIED = createKey("overworld_amplified/sloped_cheese");
   private static final ResourceKey<DensityFunction> SLOPED_CHEESE_END = createKey("end/sloped_cheese");
   private static final ResourceKey<DensityFunction> SPAGHETTI_ROUGHNESS_FUNCTION = createKey("overworld/caves/spaghetti_roughness_function");
   private static final ResourceKey<DensityFunction> ENTRANCES = createKey("overworld/caves/entrances");
   private static final ResourceKey<DensityFunction> NOODLE = createKey("overworld/caves/noodle");
   private static final ResourceKey<DensityFunction> PILLARS = createKey("overworld/caves/pillars");
   private static final ResourceKey<DensityFunction> SPAGHETTI_2D_THICKNESS_MODULATOR = createKey("overworld/caves/spaghetti_2d_thickness_modulator");
   private static final ResourceKey<DensityFunction> SPAGHETTI_2D = createKey("overworld/caves/spaghetti_2d");

   private static DensityFunction splineWithBlending(DensityFunction arg0_m68b6b1ff2ca16740, DensityFunction arg1_m68b6b1ff2ca16740) {
      DensityFunction local2_1_m68b6b1ff2ca16740 = DensityFunctions.lerp(DensityFunctions.blendAlpha(), arg1_m68b6b1ff2ca16740, arg0_m68b6b1ff2ca16740);
      return DensityFunctions.flatCache(DensityFunctions.cache2d(local2_1_m68b6b1ff2ca16740));
   }

   private static void registerTerrainNoises(
      BootstrapContext<DensityFunction> arg0_mb36d1d005df39641,
      HolderGetter<DensityFunction> arg1_mb36d1d005df39641,
      DensityFunction arg2_mb36d1d005df39641,
      Holder<DensityFunction> arg3_mb36d1d005df39641,
      Holder<DensityFunction> arg4_mb36d1d005df39641,
      ResourceKey<DensityFunction> arg5_mb36d1d005df39641,
      ResourceKey<DensityFunction> arg6_mb36d1d005df39641,
      ResourceKey<DensityFunction> arg7_mb36d1d005df39641,
      ResourceKey<DensityFunction> arg8_mb36d1d005df39641,
      ResourceKey<DensityFunction> arg9_mb36d1d005df39641,
      boolean arg10_mb36d1d005df39641
   ) {
      DensityFunctions.Spline.Coordinate local11_1_mb36d1d005df39641 = new DensityFunctions.Spline.Coordinate(arg3_mb36d1d005df39641);
      DensityFunctions.Spline.Coordinate local12_2_mb36d1d005df39641 = new DensityFunctions.Spline.Coordinate(arg4_mb36d1d005df39641);
      DensityFunctions.Spline.Coordinate local13_3_mb36d1d005df39641 = new DensityFunctions.Spline.Coordinate(arg1_mb36d1d005df39641.getOrThrow(RIDGES));
      DensityFunctions.Spline.Coordinate local14_4_mb36d1d005df39641 = new DensityFunctions.Spline.Coordinate(arg1_mb36d1d005df39641.getOrThrow(RIDGES_FOLDED));
      DensityFunction local15_5_mb36d1d005df39641 = registerAndWrap(
         arg0_mb36d1d005df39641,
         arg5_mb36d1d005df39641,
         splineWithBlending(
            DensityFunctions.add(
               DensityFunctions.constant(-0.50375F),
               DensityFunctions.spline(
                  TerrainProvider.overworldOffset(
                     local11_1_mb36d1d005df39641, local12_2_mb36d1d005df39641, local14_4_mb36d1d005df39641, arg10_mb36d1d005df39641
                  )
               )
            ),
            DensityFunctions.blendOffset()
         )
      );
      DensityFunction local16_6_mb36d1d005df39641 = registerAndWrap(
         arg0_mb36d1d005df39641,
         arg6_mb36d1d005df39641,
         splineWithBlending(
            DensityFunctions.spline(
               TerrainProvider.overworldFactor(
                  local11_1_mb36d1d005df39641, local12_2_mb36d1d005df39641, local13_3_mb36d1d005df39641, local14_4_mb36d1d005df39641, arg10_mb36d1d005df39641
               )
            ),
            BLENDING_FACTOR
         )
      );
      DensityFunction local17_7_mb36d1d005df39641 = registerAndWrap(
         arg0_mb36d1d005df39641,
         arg8_mb36d1d005df39641,
         DensityFunctions.add(DensityFunctions.yClampedGradient(-64, 320, 1.5, -1.5), local15_5_mb36d1d005df39641)
      );
      DensityFunction local18_8_mb36d1d005df39641 = registerAndWrap(
         arg0_mb36d1d005df39641,
         arg7_mb36d1d005df39641,
         splineWithBlending(
            DensityFunctions.spline(
               TerrainProvider.overworldJaggedness(
                  local11_1_mb36d1d005df39641, local12_2_mb36d1d005df39641, local13_3_mb36d1d005df39641, local14_4_mb36d1d005df39641, arg10_mb36d1d005df39641
               )
            ),
            BLENDING_JAGGEDNESS
         )
      );
      DensityFunction local19_9_mb36d1d005df39641 = DensityFunctions.mul(local18_8_mb36d1d005df39641, arg2_mb36d1d005df39641.halfNegative());
      DensityFunction local20_10_mb36d1d005df39641 = noiseGradientDensity(
         local16_6_mb36d1d005df39641, DensityFunctions.add(local17_7_mb36d1d005df39641, local19_9_mb36d1d005df39641)
      );
      arg0_mb36d1d005df39641.register(
         arg9_mb36d1d005df39641, DensityFunctions.add(local20_10_mb36d1d005df39641, getFunction(arg1_mb36d1d005df39641, BASE_3D_NOISE_OVERWORLD))
      );
   }

   private static DensityFunction slideNetherLike(HolderGetter<DensityFunction> arg0_mf4c8b24e8dbf84b0, int arg1_mf4c8b24e8dbf84b0, int arg2_mf4c8b24e8dbf84b0) {
      return slide(getFunction(arg0_mf4c8b24e8dbf84b0, BASE_3D_NOISE_NETHER), arg1_mf4c8b24e8dbf84b0, arg2_mf4c8b24e8dbf84b0, 24, 0, 0.9375, -8, 24, 2.5);
   }

   private static DensityFunction yLimitedInterpolatable(
      DensityFunction arg0_m8375b63e422aa91e,
      DensityFunction arg1_m8375b63e422aa91e,
      int arg2_m8375b63e422aa91e,
      int arg3_m8375b63e422aa91e,
      int arg4_m8375b63e422aa91e
   ) {
      return DensityFunctions.interpolated(
         DensityFunctions.rangeChoice(
            arg0_m8375b63e422aa91e,
            arg2_m8375b63e422aa91e,
            arg3_m8375b63e422aa91e + 1,
            arg1_m8375b63e422aa91e,
            DensityFunctions.constant(arg4_m8375b63e422aa91e)
         )
      );
   }

   private static DensityFunction noiseGradientDensity(DensityFunction arg0_m1ecba5d5767185da, DensityFunction arg1_m1ecba5d5767185da) {
      DensityFunction local2_1_m1ecba5d5767185da = DensityFunctions.mul(arg1_m1ecba5d5767185da, arg0_m1ecba5d5767185da);
      return DensityFunctions.mul(DensityFunctions.constant(4.0), local2_1_m1ecba5d5767185da.quarterNegative());
   }

   public static float peaksAndValleys(float arg0_m381dd6d9113fcb8b) {
      return -(Math.abs(Math.abs(arg0_m381dd6d9113fcb8b) - 0.6666667F) - 0.33333334F) * 3.0F;
   }

   protected static NoiseRouter caves(HolderGetter<DensityFunction> arg0_m7c79fc5bab06240a, HolderGetter<NormalNoise.NoiseParameters> arg1_m7c79fc5bab06240a) {
      return noNewCaves(arg0_m7c79fc5bab06240a, arg1_m7c79fc5bab06240a, slideNetherLike(arg0_m7c79fc5bab06240a, -64, 192));
   }

   private static DensityFunction underground(
      HolderGetter<DensityFunction> arg0_m2d2261f53b2fc289,
      HolderGetter<NormalNoise.NoiseParameters> arg1_m2d2261f53b2fc289,
      DensityFunction arg2_m2d2261f53b2fc289
   ) {
      DensityFunction local3_1_m2d2261f53b2fc289 = getFunction(arg0_m2d2261f53b2fc289, SPAGHETTI_2D);
      DensityFunction local4_2_m2d2261f53b2fc289 = getFunction(arg0_m2d2261f53b2fc289, SPAGHETTI_ROUGHNESS_FUNCTION);
      DensityFunction local5_3_m2d2261f53b2fc289 = DensityFunctions.noise(arg1_m2d2261f53b2fc289.getOrThrow(Noises.CAVE_LAYER), 8.0);
      DensityFunction local6_4_m2d2261f53b2fc289 = DensityFunctions.mul(DensityFunctions.constant(4.0), local5_3_m2d2261f53b2fc289.square());
      DensityFunction local7_5_m2d2261f53b2fc289 = DensityFunctions.noise(arg1_m2d2261f53b2fc289.getOrThrow(Noises.CAVE_CHEESE), 0.6666666666666666);
      DensityFunction local8_6_m2d2261f53b2fc289 = DensityFunctions.add(
         DensityFunctions.add(DensityFunctions.constant(0.27), local7_5_m2d2261f53b2fc289).clamp(-1.0, 1.0),
         DensityFunctions.add(DensityFunctions.constant(1.5), DensityFunctions.mul(DensityFunctions.constant(-0.64), arg2_m2d2261f53b2fc289)).clamp(0.0, 0.5)
      );
      DensityFunction local9_7_m2d2261f53b2fc289 = DensityFunctions.add(local6_4_m2d2261f53b2fc289, local8_6_m2d2261f53b2fc289);
      DensityFunction local10_8_m2d2261f53b2fc289 = DensityFunctions.min(
         DensityFunctions.min(local9_7_m2d2261f53b2fc289, getFunction(arg0_m2d2261f53b2fc289, ENTRANCES)),
         DensityFunctions.add(local3_1_m2d2261f53b2fc289, local4_2_m2d2261f53b2fc289)
      );
      DensityFunction local11_9_m2d2261f53b2fc289 = getFunction(arg0_m2d2261f53b2fc289, PILLARS);
      DensityFunction local12_10_m2d2261f53b2fc289 = DensityFunctions.rangeChoice(
         local11_9_m2d2261f53b2fc289, -1000000.0, 0.03, DensityFunctions.constant(-1000000.0), local11_9_m2d2261f53b2fc289
      );
      return DensityFunctions.max(local10_8_m2d2261f53b2fc289, local12_10_m2d2261f53b2fc289);
   }

   private static DensityFunction registerAndWrap(
      BootstrapContext<DensityFunction> arg0_mb06c551652cbb592, ResourceKey<DensityFunction> arg1_mb06c551652cbb592, DensityFunction arg2_mb06c551652cbb592
   ) {
      return new DensityFunctions.HolderHolder(arg0_mb06c551652cbb592.register(arg1_mb06c551652cbb592, arg2_mb06c551652cbb592));
   }

   private static DensityFunction peaksAndValleys(DensityFunction arg0_mcf341ebf9ae6ff9b) {
      return DensityFunctions.mul(
         DensityFunctions.add(
            DensityFunctions.add(arg0_mcf341ebf9ae6ff9b.abs(), DensityFunctions.constant(-0.6666666666666666)).abs(),
            DensityFunctions.constant(-0.3333333333333333)
         ),
         DensityFunctions.constant(-3.0)
      );
   }

   protected static NoiseRouter nether(HolderGetter<DensityFunction> arg0_m8d1c7d5a79de14c6, HolderGetter<NormalNoise.NoiseParameters> arg1_m8d1c7d5a79de14c6) {
      return noNewCaves(arg0_m8d1c7d5a79de14c6, arg1_m8d1c7d5a79de14c6, slideNetherLike(arg0_m8d1c7d5a79de14c6, 0, 128));
   }

   private static DensityFunction slideEndLike(DensityFunction arg0_mcdffbe2474c58502, int arg1_mcdffbe2474c58502, int arg2_mcdffbe2474c58502) {
      return slide(arg0_mcdffbe2474c58502, arg1_mcdffbe2474c58502, arg2_mcdffbe2474c58502, 72, -184, -23.4375, 4, 32, -0.234375);
   }

   private static DensityFunction pillars(HolderGetter<NormalNoise.NoiseParameters> arg0_m7ebe69a334fb0eef) {
      double local1_1_m7ebe69a334fb0eef = 25.0;
      double local3_2_m7ebe69a334fb0eef = 0.3;
      DensityFunction local5_3_m7ebe69a334fb0eef = DensityFunctions.noise(arg0_m7ebe69a334fb0eef.getOrThrow(Noises.PILLAR), 25.0, 0.3);
      DensityFunction local6_4_m7ebe69a334fb0eef = DensityFunctions.mappedNoise(arg0_m7ebe69a334fb0eef.getOrThrow(Noises.PILLAR_RARENESS), 0.0, -2.0);
      DensityFunction local7_5_m7ebe69a334fb0eef = DensityFunctions.mappedNoise(arg0_m7ebe69a334fb0eef.getOrThrow(Noises.PILLAR_THICKNESS), 0.0, 1.1);
      DensityFunction local8_6_m7ebe69a334fb0eef = DensityFunctions.add(
         DensityFunctions.mul(local5_3_m7ebe69a334fb0eef, DensityFunctions.constant(2.0)), local6_4_m7ebe69a334fb0eef
      );
      return DensityFunctions.cacheOnce(DensityFunctions.mul(local8_6_m7ebe69a334fb0eef, local7_5_m7ebe69a334fb0eef.cube()));
   }

   protected static NoiseRouter floatingIslands(
      HolderGetter<DensityFunction> arg0_m58262c8bed282bb1, HolderGetter<NormalNoise.NoiseParameters> arg1_m58262c8bed282bb1
   ) {
      return noNewCaves(arg0_m58262c8bed282bb1, arg1_m58262c8bed282bb1, slideEndLike(getFunction(arg0_m58262c8bed282bb1, BASE_3D_NOISE_END), 0, 256));
   }

   private static DensityFunction postProcess(DensityFunction arg0_m48fda9bdec20ad08) {
      DensityFunction local1_1_m48fda9bdec20ad08 = DensityFunctions.blendDensity(arg0_m48fda9bdec20ad08);
      return DensityFunctions.mul(DensityFunctions.interpolated(local1_1_m48fda9bdec20ad08), DensityFunctions.constant(0.64)).squeeze();
   }

   private static DensityFunction getFunction(HolderGetter<DensityFunction> arg0_me3ef280231cd3eee, ResourceKey<DensityFunction> arg1_me3ef280231cd3eee) {
      return new DensityFunctions.HolderHolder(arg0_me3ef280231cd3eee.getOrThrow(arg1_me3ef280231cd3eee));
   }

   protected static NoiseRouter none() {
      return new NoiseRouter(
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero()
      );
   }

   private static DensityFunction spaghetti2D(
      HolderGetter<DensityFunction> arg0_m4b1735d03731f56a, HolderGetter<NormalNoise.NoiseParameters> arg1_m4b1735d03731f56a
   ) {
      DensityFunction local2_1_m4b1735d03731f56a = DensityFunctions.noise(arg1_m4b1735d03731f56a.getOrThrow(Noises.SPAGHETTI_2D_MODULATOR), 2.0, 1.0);
      DensityFunction local3_2_m4b1735d03731f56a = DensityFunctions.weirdScaledSampler(
         local2_1_m4b1735d03731f56a, arg1_m4b1735d03731f56a.getOrThrow(Noises.SPAGHETTI_2D), DensityFunctions.WeirdScaledSampler.RarityValueMapper.TYPE2
      );
      DensityFunction local4_3_m4b1735d03731f56a = DensityFunctions.mappedNoise(
         arg1_m4b1735d03731f56a.getOrThrow(Noises.SPAGHETTI_2D_ELEVATION), 0.0, Math.floorDiv(-64, 8), 8.0
      );
      DensityFunction local5_4_m4b1735d03731f56a = getFunction(arg0_m4b1735d03731f56a, SPAGHETTI_2D_THICKNESS_MODULATOR);
      DensityFunction local6_5_m4b1735d03731f56a = DensityFunctions.add(local4_3_m4b1735d03731f56a, DensityFunctions.yClampedGradient(-64, 320, 8.0, -40.0))
         .abs();
      DensityFunction local7_6_m4b1735d03731f56a = DensityFunctions.add(local6_5_m4b1735d03731f56a, local5_4_m4b1735d03731f56a).cube();
      double local8_7_m4b1735d03731f56a = 0.083;
      DensityFunction local10_8_m4b1735d03731f56a = DensityFunctions.add(
         local3_2_m4b1735d03731f56a, DensityFunctions.mul(DensityFunctions.constant(0.083), local5_4_m4b1735d03731f56a)
      );
      return DensityFunctions.max(local10_8_m4b1735d03731f56a, local7_6_m4b1735d03731f56a).clamp(-1.0, 1.0);
   }

   private static DensityFunction entrances(
      HolderGetter<DensityFunction> arg0_mde0d0b0e62edeb94, HolderGetter<NormalNoise.NoiseParameters> arg1_mde0d0b0e62edeb94
   ) {
      DensityFunction local2_1_mde0d0b0e62edeb94 = DensityFunctions.cacheOnce(
         DensityFunctions.noise(arg1_mde0d0b0e62edeb94.getOrThrow(Noises.SPAGHETTI_3D_RARITY), 2.0, 1.0)
      );
      DensityFunction local3_2_mde0d0b0e62edeb94 = DensityFunctions.mappedNoise(
         arg1_mde0d0b0e62edeb94.getOrThrow(Noises.SPAGHETTI_3D_THICKNESS), -0.065, -0.088
      );
      DensityFunction local4_3_mde0d0b0e62edeb94 = DensityFunctions.weirdScaledSampler(
         local2_1_mde0d0b0e62edeb94, arg1_mde0d0b0e62edeb94.getOrThrow(Noises.SPAGHETTI_3D_1), DensityFunctions.WeirdScaledSampler.RarityValueMapper.TYPE1
      );
      DensityFunction local5_4_mde0d0b0e62edeb94 = DensityFunctions.weirdScaledSampler(
         local2_1_mde0d0b0e62edeb94, arg1_mde0d0b0e62edeb94.getOrThrow(Noises.SPAGHETTI_3D_2), DensityFunctions.WeirdScaledSampler.RarityValueMapper.TYPE1
      );
      DensityFunction local6_5_mde0d0b0e62edeb94 = DensityFunctions.add(
            DensityFunctions.max(local4_3_mde0d0b0e62edeb94, local5_4_mde0d0b0e62edeb94), local3_2_mde0d0b0e62edeb94
         )
         .clamp(-1.0, 1.0);
      DensityFunction local7_6_mde0d0b0e62edeb94 = getFunction(arg0_mde0d0b0e62edeb94, SPAGHETTI_ROUGHNESS_FUNCTION);
      DensityFunction local8_7_mde0d0b0e62edeb94 = DensityFunctions.noise(arg1_mde0d0b0e62edeb94.getOrThrow(Noises.CAVE_ENTRANCE), 0.75, 0.5);
      DensityFunction local9_8_mde0d0b0e62edeb94 = DensityFunctions.add(
         DensityFunctions.add(local8_7_mde0d0b0e62edeb94, DensityFunctions.constant(0.37)), DensityFunctions.yClampedGradient(-10, 30, 0.3, 0.0)
      );
      return DensityFunctions.cacheOnce(
         DensityFunctions.min(local9_8_mde0d0b0e62edeb94, DensityFunctions.add(local7_6_mde0d0b0e62edeb94, local6_5_mde0d0b0e62edeb94))
      );
   }

   private static DensityFunction slideEnd(DensityFunction arg0_mf47ea00585553112) {
      return slideEndLike(arg0_mf47ea00585553112, 0, 128);
   }

   public static Holder<? extends DensityFunction> bootstrap(BootstrapContext<DensityFunction> arg0_m258a5574f3b4110b) {
      HolderGetter<NormalNoise.NoiseParameters> local1_1_m258a5574f3b4110b = arg0_m258a5574f3b4110b.lookup(Registries.NOISE);
      HolderGetter<DensityFunction> local2_2_m258a5574f3b4110b = arg0_m258a5574f3b4110b.lookup(Registries.DENSITY_FUNCTION);
      arg0_m258a5574f3b4110b.register(ZERO, DensityFunctions.zero());
      int local3_3_m258a5574f3b4110b = DimensionType.MIN_Y * 2;
      int local4_4_m258a5574f3b4110b = DimensionType.MAX_Y * 2;
      arg0_m258a5574f3b4110b.register(
         Y, DensityFunctions.yClampedGradient(local3_3_m258a5574f3b4110b, local4_4_m258a5574f3b4110b, local3_3_m258a5574f3b4110b, local4_4_m258a5574f3b4110b)
      );
      DensityFunction local5_5_m258a5574f3b4110b = registerAndWrap(
         arg0_m258a5574f3b4110b,
         SHIFT_X,
         DensityFunctions.flatCache(DensityFunctions.cache2d(DensityFunctions.shiftA(local1_1_m258a5574f3b4110b.getOrThrow(Noises.SHIFT))))
      );
      DensityFunction local6_6_m258a5574f3b4110b = registerAndWrap(
         arg0_m258a5574f3b4110b,
         SHIFT_Z,
         DensityFunctions.flatCache(DensityFunctions.cache2d(DensityFunctions.shiftB(local1_1_m258a5574f3b4110b.getOrThrow(Noises.SHIFT))))
      );
      arg0_m258a5574f3b4110b.register(BASE_3D_NOISE_OVERWORLD, BlendedNoise.createUnseeded(0.25, 0.125, 80.0, 160.0, 8.0));
      arg0_m258a5574f3b4110b.register(BASE_3D_NOISE_NETHER, BlendedNoise.createUnseeded(0.25, 0.375, 80.0, 60.0, 8.0));
      arg0_m258a5574f3b4110b.register(BASE_3D_NOISE_END, BlendedNoise.createUnseeded(0.25, 0.25, 80.0, 160.0, 4.0));
      Holder<DensityFunction> local7_7_m258a5574f3b4110b = arg0_m258a5574f3b4110b.register(
         CONTINENTS,
         DensityFunctions.flatCache(
            DensityFunctions.shiftedNoise2d(
               local5_5_m258a5574f3b4110b, local6_6_m258a5574f3b4110b, 0.25, local1_1_m258a5574f3b4110b.getOrThrow(Noises.CONTINENTALNESS)
            )
         )
      );
      Holder<DensityFunction> local8_8_m258a5574f3b4110b = arg0_m258a5574f3b4110b.register(
         EROSION,
         DensityFunctions.flatCache(
            DensityFunctions.shiftedNoise2d(local5_5_m258a5574f3b4110b, local6_6_m258a5574f3b4110b, 0.25, local1_1_m258a5574f3b4110b.getOrThrow(Noises.EROSION))
         )
      );
      DensityFunction local9_9_m258a5574f3b4110b = registerAndWrap(
         arg0_m258a5574f3b4110b,
         RIDGES,
         DensityFunctions.flatCache(
            DensityFunctions.shiftedNoise2d(local5_5_m258a5574f3b4110b, local6_6_m258a5574f3b4110b, 0.25, local1_1_m258a5574f3b4110b.getOrThrow(Noises.RIDGE))
         )
      );
      arg0_m258a5574f3b4110b.register(RIDGES_FOLDED, peaksAndValleys(local9_9_m258a5574f3b4110b));
      DensityFunction local10_10_m258a5574f3b4110b = DensityFunctions.noise(local1_1_m258a5574f3b4110b.getOrThrow(Noises.JAGGED), 1500.0, 0.0);
      registerTerrainNoises(
         arg0_m258a5574f3b4110b,
         local2_2_m258a5574f3b4110b,
         local10_10_m258a5574f3b4110b,
         local7_7_m258a5574f3b4110b,
         local8_8_m258a5574f3b4110b,
         OFFSET,
         FACTOR,
         JAGGEDNESS,
         DEPTH,
         SLOPED_CHEESE,
         false
      );
      Holder<DensityFunction> local11_11_m258a5574f3b4110b = arg0_m258a5574f3b4110b.register(
         CONTINENTS_LARGE,
         DensityFunctions.flatCache(
            DensityFunctions.shiftedNoise2d(
               local5_5_m258a5574f3b4110b, local6_6_m258a5574f3b4110b, 0.25, local1_1_m258a5574f3b4110b.getOrThrow(Noises.CONTINENTALNESS_LARGE)
            )
         )
      );
      Holder<DensityFunction> local12_12_m258a5574f3b4110b = arg0_m258a5574f3b4110b.register(
         EROSION_LARGE,
         DensityFunctions.flatCache(
            DensityFunctions.shiftedNoise2d(
               local5_5_m258a5574f3b4110b, local6_6_m258a5574f3b4110b, 0.25, local1_1_m258a5574f3b4110b.getOrThrow(Noises.EROSION_LARGE)
            )
         )
      );
      registerTerrainNoises(
         arg0_m258a5574f3b4110b,
         local2_2_m258a5574f3b4110b,
         local10_10_m258a5574f3b4110b,
         local11_11_m258a5574f3b4110b,
         local12_12_m258a5574f3b4110b,
         OFFSET_LARGE,
         FACTOR_LARGE,
         JAGGEDNESS_LARGE,
         DEPTH_LARGE,
         SLOPED_CHEESE_LARGE,
         false
      );
      registerTerrainNoises(
         arg0_m258a5574f3b4110b,
         local2_2_m258a5574f3b4110b,
         local10_10_m258a5574f3b4110b,
         local7_7_m258a5574f3b4110b,
         local8_8_m258a5574f3b4110b,
         OFFSET_AMPLIFIED,
         FACTOR_AMPLIFIED,
         JAGGEDNESS_AMPLIFIED,
         DEPTH_AMPLIFIED,
         SLOPED_CHEESE_AMPLIFIED,
         true
      );
      arg0_m258a5574f3b4110b.register(
         SLOPED_CHEESE_END, DensityFunctions.add(DensityFunctions.endIslands(0L), getFunction(local2_2_m258a5574f3b4110b, BASE_3D_NOISE_END))
      );
      arg0_m258a5574f3b4110b.register(SPAGHETTI_ROUGHNESS_FUNCTION, spaghettiRoughnessFunction(local1_1_m258a5574f3b4110b));
      arg0_m258a5574f3b4110b.register(
         SPAGHETTI_2D_THICKNESS_MODULATOR,
         DensityFunctions.cacheOnce(DensityFunctions.mappedNoise(local1_1_m258a5574f3b4110b.getOrThrow(Noises.SPAGHETTI_2D_THICKNESS), 2.0, 1.0, -0.6, -1.3))
      );
      arg0_m258a5574f3b4110b.register(SPAGHETTI_2D, spaghetti2D(local2_2_m258a5574f3b4110b, local1_1_m258a5574f3b4110b));
      arg0_m258a5574f3b4110b.register(ENTRANCES, entrances(local2_2_m258a5574f3b4110b, local1_1_m258a5574f3b4110b));
      arg0_m258a5574f3b4110b.register(NOODLE, noodle(local2_2_m258a5574f3b4110b, local1_1_m258a5574f3b4110b));
      return arg0_m258a5574f3b4110b.register(PILLARS, pillars(local1_1_m258a5574f3b4110b));
   }

   private static NoiseRouter noNewCaves(
      HolderGetter<DensityFunction> arg0_m8dc2426ddf43062c,
      HolderGetter<NormalNoise.NoiseParameters> arg1_m8dc2426ddf43062c,
      DensityFunction arg2_m8dc2426ddf43062c
   ) {
      DensityFunction local3_1_m8dc2426ddf43062c = getFunction(arg0_m8dc2426ddf43062c, SHIFT_X);
      DensityFunction local4_2_m8dc2426ddf43062c = getFunction(arg0_m8dc2426ddf43062c, SHIFT_Z);
      DensityFunction local5_3_m8dc2426ddf43062c = DensityFunctions.shiftedNoise2d(
         local3_1_m8dc2426ddf43062c, local4_2_m8dc2426ddf43062c, 0.25, arg1_m8dc2426ddf43062c.getOrThrow(Noises.TEMPERATURE)
      );
      DensityFunction local6_4_m8dc2426ddf43062c = DensityFunctions.shiftedNoise2d(
         local3_1_m8dc2426ddf43062c, local4_2_m8dc2426ddf43062c, 0.25, arg1_m8dc2426ddf43062c.getOrThrow(Noises.VEGETATION)
      );
      DensityFunction local7_5_m8dc2426ddf43062c = postProcess(arg2_m8dc2426ddf43062c);
      return new NoiseRouter(
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         local5_3_m8dc2426ddf43062c,
         local6_4_m8dc2426ddf43062c,
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         local7_5_m8dc2426ddf43062c,
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero()
      );
   }

   protected static NoiseRouter end(HolderGetter<DensityFunction> arg0_m2b74d39f9cae4ce2) {
      DensityFunction local1_1_m2b74d39f9cae4ce2 = DensityFunctions.cache2d(DensityFunctions.endIslands(0L));
      DensityFunction local2_2_m2b74d39f9cae4ce2 = postProcess(slideEnd(getFunction(arg0_m2b74d39f9cae4ce2, SLOPED_CHEESE_END)));
      return new NoiseRouter(
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         local1_1_m2b74d39f9cae4ce2,
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         slideEnd(DensityFunctions.add(local1_1_m2b74d39f9cae4ce2, DensityFunctions.constant(-0.703125))),
         local2_2_m2b74d39f9cae4ce2,
         DensityFunctions.zero(),
         DensityFunctions.zero(),
         DensityFunctions.zero()
      );
   }

   private static DensityFunction slideOverworld(boolean arg0_m90e181074460a794, DensityFunction arg1_m90e181074460a794) {
      return slide(
         arg1_m90e181074460a794,
         -64,
         384,
         arg0_m90e181074460a794 ? 16 : 80,
         arg0_m90e181074460a794 ? 0 : 64,
         -0.078125,
         0,
         24,
         arg0_m90e181074460a794 ? 0.4 : 0.1171875
      );
   }

   private static DensityFunction spaghettiRoughnessFunction(HolderGetter<NormalNoise.NoiseParameters> arg0_mb7d2b21c0042ee6a) {
      DensityFunction local1_1_mb7d2b21c0042ee6a = DensityFunctions.noise(arg0_mb7d2b21c0042ee6a.getOrThrow(Noises.SPAGHETTI_ROUGHNESS));
      DensityFunction local2_2_mb7d2b21c0042ee6a = DensityFunctions.mappedNoise(
         arg0_mb7d2b21c0042ee6a.getOrThrow(Noises.SPAGHETTI_ROUGHNESS_MODULATOR), 0.0, -0.1
      );
      return DensityFunctions.cacheOnce(
         DensityFunctions.mul(local2_2_mb7d2b21c0042ee6a, DensityFunctions.add(local1_1_mb7d2b21c0042ee6a.abs(), DensityFunctions.constant(-0.4)))
      );
   }

   private static ResourceKey<DensityFunction> createKey(String arg0_me3cc4028afce2e89) {
      return ResourceKey.create(Registries.DENSITY_FUNCTION, ResourceLocation.withDefaultNamespace(arg0_me3cc4028afce2e89));
   }

   private static DensityFunction slide(
      DensityFunction arg0_mfedd851fdb44be83,
      int arg1_mfedd851fdb44be83,
      int arg2_mfedd851fdb44be83,
      int arg3_mfedd851fdb44be83,
      int arg4_mfedd851fdb44be83,
      double arg5_mfedd851fdb44be83,
      int arg6_mfedd851fdb44be83,
      int arg7_mfedd851fdb44be83,
      double arg8_mfedd851fdb44be83
   ) {
      DensityFunction local11_1_mfedd851fdb44be83 = DensityFunctions.yClampedGradient(
         arg1_mfedd851fdb44be83 + arg2_mfedd851fdb44be83 - arg3_mfedd851fdb44be83,
         arg1_mfedd851fdb44be83 + arg2_mfedd851fdb44be83 - arg4_mfedd851fdb44be83,
         1.0,
         0.0
      );
      DensityFunction local12_2_mfedd851fdb44be83 = DensityFunctions.lerp(local11_1_mfedd851fdb44be83, arg5_mfedd851fdb44be83, arg0_mfedd851fdb44be83);
      DensityFunction local13_3_mfedd851fdb44be83 = DensityFunctions.yClampedGradient(
         arg1_mfedd851fdb44be83 + arg6_mfedd851fdb44be83, arg1_mfedd851fdb44be83 + arg7_mfedd851fdb44be83, 0.0, 1.0
      );
      return DensityFunctions.lerp(local13_3_mfedd851fdb44be83, arg8_mfedd851fdb44be83, local12_2_mfedd851fdb44be83);
   }

   protected static NoiseRouter overworld(
      HolderGetter<DensityFunction> arg0_mf92ac0a109735c4d,
      HolderGetter<NormalNoise.NoiseParameters> arg1_mf92ac0a109735c4d,
      boolean arg2_mf92ac0a109735c4d,
      boolean arg3_mf92ac0a109735c4d
   ) {
      DensityFunction local4_1_mf92ac0a109735c4d = DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.AQUIFER_BARRIER), 0.5);
      DensityFunction local5_2_mf92ac0a109735c4d = DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_FLOODEDNESS), 0.67);
      DensityFunction local6_3_mf92ac0a109735c4d = DensityFunctions.noise(
         arg1_mf92ac0a109735c4d.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_SPREAD), 0.7142857142857143
      );
      DensityFunction local7_4_mf92ac0a109735c4d = DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.AQUIFER_LAVA));
      DensityFunction local8_5_mf92ac0a109735c4d = getFunction(arg0_mf92ac0a109735c4d, SHIFT_X);
      DensityFunction local9_6_mf92ac0a109735c4d = getFunction(arg0_mf92ac0a109735c4d, SHIFT_Z);
      DensityFunction local10_9_mf92ac0a109735c4d = DensityFunctions.shiftedNoise2d(
         local8_5_mf92ac0a109735c4d,
         local9_6_mf92ac0a109735c4d,
         0.25,
         arg1_mf92ac0a109735c4d.getOrThrow(arg2_mf92ac0a109735c4d ? Noises.TEMPERATURE_LARGE : Noises.TEMPERATURE)
      );
      DensityFunction local11_12_mf92ac0a109735c4d = DensityFunctions.shiftedNoise2d(
         local8_5_mf92ac0a109735c4d,
         local9_6_mf92ac0a109735c4d,
         0.25,
         arg1_mf92ac0a109735c4d.getOrThrow(arg2_mf92ac0a109735c4d ? Noises.VEGETATION_LARGE : Noises.VEGETATION)
      );
      DensityFunction local12_16_mf92ac0a109735c4d = getFunction(
         arg0_mf92ac0a109735c4d, arg2_mf92ac0a109735c4d ? FACTOR_LARGE : (arg3_mf92ac0a109735c4d ? FACTOR_AMPLIFIED : FACTOR)
      );
      DensityFunction local13_20_mf92ac0a109735c4d = getFunction(
         arg0_mf92ac0a109735c4d, arg2_mf92ac0a109735c4d ? DEPTH_LARGE : (arg3_mf92ac0a109735c4d ? DEPTH_AMPLIFIED : DEPTH)
      );
      DensityFunction local14_21_mf92ac0a109735c4d = noiseGradientDensity(DensityFunctions.cache2d(local12_16_mf92ac0a109735c4d), local13_20_mf92ac0a109735c4d);
      DensityFunction local15_25_mf92ac0a109735c4d = getFunction(
         arg0_mf92ac0a109735c4d, arg2_mf92ac0a109735c4d ? SLOPED_CHEESE_LARGE : (arg3_mf92ac0a109735c4d ? SLOPED_CHEESE_AMPLIFIED : SLOPED_CHEESE)
      );
      DensityFunction local16_26_mf92ac0a109735c4d = DensityFunctions.min(
         local15_25_mf92ac0a109735c4d, DensityFunctions.mul(DensityFunctions.constant(5.0), getFunction(arg0_mf92ac0a109735c4d, ENTRANCES))
      );
      DensityFunction local17_27_mf92ac0a109735c4d = DensityFunctions.rangeChoice(
         local15_25_mf92ac0a109735c4d,
         -1000000.0,
         1.5625,
         local16_26_mf92ac0a109735c4d,
         underground(arg0_mf92ac0a109735c4d, arg1_mf92ac0a109735c4d, local15_25_mf92ac0a109735c4d)
      );
      DensityFunction local18_28_mf92ac0a109735c4d = DensityFunctions.min(
         postProcess(slideOverworld(arg3_mf92ac0a109735c4d, local17_27_mf92ac0a109735c4d)), getFunction(arg0_mf92ac0a109735c4d, NOODLE)
      );
      DensityFunction local19_29_mf92ac0a109735c4d = getFunction(arg0_mf92ac0a109735c4d, Y);
      int local20_30_mf92ac0a109735c4d = Stream.of(OreVeinifier.VeinType.values())
         .mapToInt(arg0_ma09f1c3784772602 -> arg0_ma09f1c3784772602.minY)
         .min()
         .orElse(-DimensionType.MIN_Y * 2);
      int local21_31_mf92ac0a109735c4d = Stream.of(OreVeinifier.VeinType.values())
         .mapToInt(arg0_m5fcede96b899dacb -> arg0_m5fcede96b899dacb.maxY)
         .max()
         .orElse(-DimensionType.MIN_Y * 2);
      DensityFunction local22_32_mf92ac0a109735c4d = yLimitedInterpolatable(
         local19_29_mf92ac0a109735c4d,
         DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.ORE_VEININESS), 1.5, 1.5),
         local20_30_mf92ac0a109735c4d,
         local21_31_mf92ac0a109735c4d,
         0
      );
      float local23_33_mf92ac0a109735c4d = 4.0F;
      DensityFunction local24_34_mf92ac0a109735c4d = yLimitedInterpolatable(
            local19_29_mf92ac0a109735c4d,
            DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.ORE_VEIN_A), 4.0, 4.0),
            local20_30_mf92ac0a109735c4d,
            local21_31_mf92ac0a109735c4d,
            0
         )
         .abs();
      DensityFunction local25_35_mf92ac0a109735c4d = yLimitedInterpolatable(
            local19_29_mf92ac0a109735c4d,
            DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.ORE_VEIN_B), 4.0, 4.0),
            local20_30_mf92ac0a109735c4d,
            local21_31_mf92ac0a109735c4d,
            0
         )
         .abs();
      DensityFunction local26_36_mf92ac0a109735c4d = DensityFunctions.add(
         DensityFunctions.constant(-0.08F), DensityFunctions.max(local24_34_mf92ac0a109735c4d, local25_35_mf92ac0a109735c4d)
      );
      DensityFunction local27_37_mf92ac0a109735c4d = DensityFunctions.noise(arg1_mf92ac0a109735c4d.getOrThrow(Noises.ORE_GAP));
      return new NoiseRouter(
         local4_1_mf92ac0a109735c4d,
         local5_2_mf92ac0a109735c4d,
         local6_3_mf92ac0a109735c4d,
         local7_4_mf92ac0a109735c4d,
         local10_9_mf92ac0a109735c4d,
         local11_12_mf92ac0a109735c4d,
         getFunction(arg0_mf92ac0a109735c4d, arg2_mf92ac0a109735c4d ? CONTINENTS_LARGE : CONTINENTS),
         getFunction(arg0_mf92ac0a109735c4d, arg2_mf92ac0a109735c4d ? EROSION_LARGE : EROSION),
         local13_20_mf92ac0a109735c4d,
         getFunction(arg0_mf92ac0a109735c4d, RIDGES),
         slideOverworld(arg3_mf92ac0a109735c4d, DensityFunctions.add(local14_21_mf92ac0a109735c4d, DensityFunctions.constant(-0.703125)).clamp(-64.0, 64.0)),
         local18_28_mf92ac0a109735c4d,
         local22_32_mf92ac0a109735c4d,
         local26_36_mf92ac0a109735c4d,
         local27_37_mf92ac0a109735c4d
      );
   }

   private static DensityFunction noodle(HolderGetter<DensityFunction> arg0_m750cedeffbfc8e44, HolderGetter<NormalNoise.NoiseParameters> arg1_m750cedeffbfc8e44) {
      DensityFunction local2_1_m750cedeffbfc8e44 = getFunction(arg0_m750cedeffbfc8e44, Y);
      int local3_2_m750cedeffbfc8e44 = -64;
      int local4_3_m750cedeffbfc8e44 = -60;
      int local5_4_m750cedeffbfc8e44 = 320;
      DensityFunction local6_5_m750cedeffbfc8e44 = yLimitedInterpolatable(
         local2_1_m750cedeffbfc8e44, DensityFunctions.noise(arg1_m750cedeffbfc8e44.getOrThrow(Noises.NOODLE), 1.0, 1.0), -60, 320, -1
      );
      DensityFunction local7_6_m750cedeffbfc8e44 = yLimitedInterpolatable(
         local2_1_m750cedeffbfc8e44,
         DensityFunctions.mappedNoise(arg1_m750cedeffbfc8e44.getOrThrow(Noises.NOODLE_THICKNESS), 1.0, 1.0, -0.05, -0.1),
         -60,
         320,
         0
      );
      double local8_7_m750cedeffbfc8e44 = 2.6666666666666665;
      DensityFunction local10_8_m750cedeffbfc8e44 = yLimitedInterpolatable(
         local2_1_m750cedeffbfc8e44,
         DensityFunctions.noise(arg1_m750cedeffbfc8e44.getOrThrow(Noises.NOODLE_RIDGE_A), 2.6666666666666665, 2.6666666666666665),
         -60,
         320,
         0
      );
      DensityFunction local11_9_m750cedeffbfc8e44 = yLimitedInterpolatable(
         local2_1_m750cedeffbfc8e44,
         DensityFunctions.noise(arg1_m750cedeffbfc8e44.getOrThrow(Noises.NOODLE_RIDGE_B), 2.6666666666666665, 2.6666666666666665),
         -60,
         320,
         0
      );
      DensityFunction local12_10_m750cedeffbfc8e44 = DensityFunctions.mul(
         DensityFunctions.constant(1.5), DensityFunctions.max(local10_8_m750cedeffbfc8e44.abs(), local11_9_m750cedeffbfc8e44.abs())
      );
      return DensityFunctions.rangeChoice(
         local6_5_m750cedeffbfc8e44,
         -1000000.0,
         0.0,
         DensityFunctions.constant(64.0),
         DensityFunctions.add(local7_6_m750cedeffbfc8e44, local12_10_m750cedeffbfc8e44)
      );
   }

   protected static final class QuantizedSpaghettiRarity {
      protected static double getSpaghettiRarity3D(double arg0_m7f3436c8a9ddfb49) {
         if (arg0_m7f3436c8a9ddfb49 < -0.5) {
            return 0.75;
         } else if (arg0_m7f3436c8a9ddfb49 < 0.0) {
            return 1.0;
         } else {
            return arg0_m7f3436c8a9ddfb49 < 0.5 ? 1.5 : 2.0;
         }
      }

      protected static double getSphaghettiRarity2D(double arg0_m6327848167958158) {
         if (arg0_m6327848167958158 < -0.75) {
            return 0.5;
         } else if (arg0_m6327848167958158 < -0.5) {
            return 0.75;
         } else if (arg0_m6327848167958158 < 0.5) {
            return 1.0;
         } else {
            return arg0_m6327848167958158 < 0.75 ? 2.0 : 3.0;
         }
      }
   }
}
