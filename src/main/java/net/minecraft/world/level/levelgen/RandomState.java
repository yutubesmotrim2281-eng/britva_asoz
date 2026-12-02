package net.minecraft.world.level.levelgen;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public final class RandomState {
   final PositionalRandomFactory random;
   private final HolderGetter<NormalNoise.NoiseParameters> noises;
   private final NoiseRouter router;
   private final Climate.Sampler sampler;
   private final SurfaceSystem surfaceSystem;
   private final PositionalRandomFactory aquiferRandom;
   private final PositionalRandomFactory oreRandom;
   private final Map<ResourceKey<NormalNoise.NoiseParameters>, NormalNoise> noiseIntances;
   private final Map<ResourceLocation, PositionalRandomFactory> positionalRandoms;

   public static RandomState create(
      HolderGetter.Provider arg0_m4d35d2612f56f2f3, ResourceKey<NoiseGeneratorSettings> arg1_m4d35d2612f56f2f3, long arg2_m4d35d2612f56f2f3
   ) {
      return create(
         arg0_m4d35d2612f56f2f3.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(arg1_m4d35d2612f56f2f3).value(),
         arg0_m4d35d2612f56f2f3.lookupOrThrow(Registries.NOISE),
         arg2_m4d35d2612f56f2f3
      );
   }

   public PositionalRandomFactory oreRandom() {
      return this.oreRandom;
   }

   public PositionalRandomFactory aquiferRandom() {
      return this.aquiferRandom;
   }

   public SurfaceSystem surfaceSystem() {
      return this.surfaceSystem;
   }

   public static RandomState create(
      NoiseGeneratorSettings arg0_m8ab7f556e4c477c5, HolderGetter<NormalNoise.NoiseParameters> arg1_m8ab7f556e4c477c5, long arg2_m8ab7f556e4c477c5
   ) {
      return new RandomState(arg0_m8ab7f556e4c477c5, arg1_m8ab7f556e4c477c5, arg2_m8ab7f556e4c477c5);
   }

   public PositionalRandomFactory getOrCreateRandomFactory(ResourceLocation arg0_me97ebed9c3018158) {
      return this.positionalRandoms
         .computeIfAbsent(arg0_me97ebed9c3018158, arg1_mf802257febd77ebb -> this.random.fromHashOf(arg0_me97ebed9c3018158).forkPositional());
   }

   private RandomState(
      NoiseGeneratorSettings arg0_m3461e19aaaee4057, HolderGetter<NormalNoise.NoiseParameters> arg1_m3461e19aaaee4057, final long arg2_m3461e19aaaee4057
   ) {
      this.random = arg0_m3461e19aaaee4057.getRandomSource().newInstance(arg2_m3461e19aaaee4057).forkPositional();
      this.noises = arg1_m3461e19aaaee4057;
      this.aquiferRandom = this.random.fromHashOf(ResourceLocation.withDefaultNamespace("aquifer")).forkPositional();
      this.oreRandom = this.random.fromHashOf(ResourceLocation.withDefaultNamespace("ore")).forkPositional();
      this.noiseIntances = new ConcurrentHashMap<>();
      this.positionalRandoms = new ConcurrentHashMap<>();
      this.surfaceSystem = new SurfaceSystem(this, arg0_m3461e19aaaee4057.defaultBlock(), arg0_m3461e19aaaee4057.seaLevel(), this.random);
      final boolean local5_1_m3461e19aaaee4057 = arg0_m3461e19aaaee4057.useLegacyRandomSource();

      class NoiseWiringHelper implements DensityFunction.Visitor {
         private final Map<DensityFunction, DensityFunction> wrapped = new HashMap<>();

         @Override
         public DensityFunction apply(DensityFunction arg0_me3615d6b0876e2af) {
            return this.wrapped.computeIfAbsent(arg0_me3615d6b0876e2af, this::wrapNew);
         }

         private DensityFunction wrapNew(DensityFunction arg0_mb0b9e9cdcc0b4082) {
            if (arg0_mb0b9e9cdcc0b4082 instanceof BlendedNoise local2_1_mb0b9e9cdcc0b4082) {
               RandomSource local3_4_mb0b9e9cdcc0b4082 = local5_1_m3461e19aaaee4057
                  ? this.newLegacyInstance(0L)
                  : RandomState.this.random.fromHashOf(ResourceLocation.withDefaultNamespace("terrain"));
               return local2_1_mb0b9e9cdcc0b4082.withNewRandom(local3_4_mb0b9e9cdcc0b4082);
            } else {
               return arg0_mb0b9e9cdcc0b4082 instanceof DensityFunctions.EndIslandDensityFunction
                  ? new DensityFunctions.EndIslandDensityFunction(arg2_m3461e19aaaee4057)
                  : arg0_mb0b9e9cdcc0b4082;
            }
         }

         private RandomSource newLegacyInstance(long arg0_m829685f36dd6218b) {
            return new LegacyRandomSource(arg2_m3461e19aaaee4057 + arg0_m829685f36dd6218b);
         }

         @Override
         public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder arg0_m6ee4661f98ae5f64) {
            Holder<NormalNoise.NoiseParameters> local2_1_m6ee4661f98ae5f64 = arg0_m6ee4661f98ae5f64.noiseData();
            if (local5_1_m3461e19aaaee4057) {
               if (local2_1_m6ee4661f98ae5f64.is(Noises.TEMPERATURE)) {
                  NormalNoise local3_2_m6ee4661f98ae5f64 = NormalNoise.createLegacyNetherBiome(
                     this.newLegacyInstance(0L), new NormalNoise.NoiseParameters(-7, 1.0, 1.0)
                  );
                  return new DensityFunction.NoiseHolder(local2_1_m6ee4661f98ae5f64, local3_2_m6ee4661f98ae5f64);
               }

               if (local2_1_m6ee4661f98ae5f64.is(Noises.VEGETATION)) {
                  NormalNoise local3_4_m6ee4661f98ae5f64 = NormalNoise.createLegacyNetherBiome(
                     this.newLegacyInstance(1L), new NormalNoise.NoiseParameters(-7, 1.0, 1.0)
                  );
                  return new DensityFunction.NoiseHolder(local2_1_m6ee4661f98ae5f64, local3_4_m6ee4661f98ae5f64);
               }

               if (local2_1_m6ee4661f98ae5f64.is(Noises.SHIFT)) {
                  NormalNoise local3_6_m6ee4661f98ae5f64 = NormalNoise.create(
                     RandomState.this.random.fromHashOf(Noises.SHIFT.location()), new NormalNoise.NoiseParameters(0, 0.0)
                  );
                  return new DensityFunction.NoiseHolder(local2_1_m6ee4661f98ae5f64, local3_6_m6ee4661f98ae5f64);
               }
            }

            NormalNoise local3_8_m6ee4661f98ae5f64 = RandomState.this.getOrCreateNoise(local2_1_m6ee4661f98ae5f64.unwrapKey().orElseThrow());
            return new DensityFunction.NoiseHolder(local2_1_m6ee4661f98ae5f64, local3_8_m6ee4661f98ae5f64);
         }
      }

      this.router = arg0_m3461e19aaaee4057.noiseRouter().mapAll(new NoiseWiringHelper());
      DensityFunction.Visitor local6_2_m3461e19aaaee4057 = new DensityFunction.Visitor() {
         private final Map<DensityFunction, DensityFunction> wrapped = new HashMap<>();

         @Override
         public DensityFunction apply(DensityFunction var1) {
            return this.wrapped.computeIfAbsent(var1, this::wrapNew);
         }

         private DensityFunction wrapNew(DensityFunction var1) {
            if (var1 instanceof DensityFunctions.HolderHolder var2) {
               return var2.function().value();
            } else {
               return var1 instanceof DensityFunctions.Marker var3 ? var3.wrapped() : var1;
            }
         }
      };
      this.sampler = new Climate.Sampler(
         this.router.temperature().mapAll(local6_2_m3461e19aaaee4057),
         this.router.vegetation().mapAll(local6_2_m3461e19aaaee4057),
         this.router.continents().mapAll(local6_2_m3461e19aaaee4057),
         this.router.erosion().mapAll(local6_2_m3461e19aaaee4057),
         this.router.depth().mapAll(local6_2_m3461e19aaaee4057),
         this.router.ridges().mapAll(local6_2_m3461e19aaaee4057),
         arg0_m3461e19aaaee4057.spawnTarget()
      );
   }

   public Climate.Sampler sampler() {
      return this.sampler;
   }

   public NormalNoise getOrCreateNoise(ResourceKey<NormalNoise.NoiseParameters> arg0_m68fd30c8c2c00024) {
      return this.noiseIntances
         .computeIfAbsent(arg0_m68fd30c8c2c00024, arg1_mb7e60491641318c0 -> Noises.instantiate(this.noises, this.random, arg0_m68fd30c8c2c00024));
   }

   public NoiseRouter router() {
      return this.router;
   }
}
