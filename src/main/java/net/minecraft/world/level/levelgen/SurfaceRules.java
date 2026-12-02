package net.minecraft.world.level.levelgen;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class SurfaceRules {
   public static final SurfaceRules.ConditionSource ON_FLOOR = stoneDepthCheck(0, false, CaveSurface.FLOOR);
   public static final SurfaceRules.ConditionSource UNDER_FLOOR = stoneDepthCheck(0, true, CaveSurface.FLOOR);
   public static final SurfaceRules.ConditionSource DEEP_UNDER_FLOOR = stoneDepthCheck(0, true, 6, CaveSurface.FLOOR);
   public static final SurfaceRules.ConditionSource VERY_DEEP_UNDER_FLOOR = stoneDepthCheck(0, true, 30, CaveSurface.FLOOR);
   public static final SurfaceRules.ConditionSource ON_CEILING = stoneDepthCheck(0, false, CaveSurface.CEILING);
   public static final SurfaceRules.ConditionSource UNDER_CEILING = stoneDepthCheck(0, true, CaveSurface.CEILING);

   public static SurfaceRules.ConditionSource steep() {
      return SurfaceRules.Steep.INSTANCE;
   }

   @SafeVarargs
   public static SurfaceRules.ConditionSource isBiome(ResourceKey<Biome>... arg0_madc026feaee73d8e) {
      return isBiome(List.of(arg0_madc026feaee73d8e));
   }

   public static SurfaceRules.ConditionSource noiseCondition(
      ResourceKey<NormalNoise.NoiseParameters> arg0_m8ba63b42b74bb570, double arg1_m8ba63b42b74bb570, double arg2_m8ba63b42b74bb570
   ) {
      return new SurfaceRules.NoiseThresholdConditionSource(arg0_m8ba63b42b74bb570, arg1_m8ba63b42b74bb570, arg2_m8ba63b42b74bb570);
   }

   public static SurfaceRules.ConditionSource abovePreliminarySurface() {
      return SurfaceRules.AbovePreliminarySurface.INSTANCE;
   }

   public static SurfaceRules.RuleSource ifTrue(SurfaceRules.ConditionSource arg0_m0ca0853016cbce84, SurfaceRules.RuleSource arg1_m0ca0853016cbce84) {
      return new SurfaceRules.TestRuleSource(arg0_m0ca0853016cbce84, arg1_m0ca0853016cbce84);
   }

   public static SurfaceRules.ConditionSource temperature() {
      return SurfaceRules.Temperature.INSTANCE;
   }

   static <A> MapCodec<? extends A> register(
      Registry<MapCodec<? extends A>> arg0_m0c1e5a7acf79982f, String arg1_m0c1e5a7acf79982f, KeyDispatchDataCodec<? extends A> arg2_m0c1e5a7acf79982f
   ) {
      return Registry.register(arg0_m0c1e5a7acf79982f, arg1_m0c1e5a7acf79982f, arg2_m0c1e5a7acf79982f.codec());
   }

   public static SurfaceRules.ConditionSource waterBlockCheck(int arg0_mc8cc9fd27480d261, int arg1_mc8cc9fd27480d261) {
      return new SurfaceRules.WaterConditionSource(arg0_mc8cc9fd27480d261, arg1_mc8cc9fd27480d261, false);
   }

   public static SurfaceRules.ConditionSource yStartCheck(VerticalAnchor arg0_mc49fa0e330a9f27e, int arg1_mc49fa0e330a9f27e) {
      return new SurfaceRules.YConditionSource(arg0_mc49fa0e330a9f27e, arg1_mc49fa0e330a9f27e, true);
   }

   public static SurfaceRules.ConditionSource not(SurfaceRules.ConditionSource arg0_me6e8238b9d07e827) {
      return new SurfaceRules.NotConditionSource(arg0_me6e8238b9d07e827);
   }

   public static SurfaceRules.RuleSource bandlands() {
      return SurfaceRules.Bandlands.INSTANCE;
   }

   public static SurfaceRules.ConditionSource stoneDepthCheck(int arg0_m2cb803eae8b77c23, boolean arg1_m2cb803eae8b77c23, CaveSurface arg2_m2cb803eae8b77c23) {
      return new SurfaceRules.StoneDepthCheck(arg0_m2cb803eae8b77c23, arg1_m2cb803eae8b77c23, 0, arg2_m2cb803eae8b77c23);
   }

   public static SurfaceRules.ConditionSource noiseCondition(ResourceKey<NormalNoise.NoiseParameters> arg0_m58bb669f2b265012, double arg1_m58bb669f2b265012) {
      return noiseCondition(arg0_m58bb669f2b265012, arg1_m58bb669f2b265012, Double.MAX_VALUE);
   }

   public static SurfaceRules.ConditionSource verticalGradient(
      String arg0_m9609108d5be89fc0, VerticalAnchor arg1_m9609108d5be89fc0, VerticalAnchor arg2_m9609108d5be89fc0
   ) {
      return new SurfaceRules.VerticalGradientConditionSource(ResourceLocation.parse(arg0_m9609108d5be89fc0), arg1_m9609108d5be89fc0, arg2_m9609108d5be89fc0);
   }

   public static SurfaceRules.ConditionSource hole() {
      return SurfaceRules.Hole.INSTANCE;
   }

   public static SurfaceRules.RuleSource state(BlockState arg0_m9db6db8abe17e65a) {
      return new SurfaceRules.BlockRuleSource(arg0_m9db6db8abe17e65a);
   }

   public static SurfaceRules.RuleSource sequence(SurfaceRules.RuleSource... arg0_ma73f9070871907ae) {
      if (arg0_ma73f9070871907ae.length == 0) {
         throw new IllegalArgumentException("Need at least 1 rule for a sequence");
      } else {
         return new SurfaceRules.SequenceRuleSource(Arrays.asList(arg0_ma73f9070871907ae));
      }
   }

   public static SurfaceRules.ConditionSource waterStartCheck(int arg0_m4dbe685d38e667b7, int arg1_m4dbe685d38e667b7) {
      return new SurfaceRules.WaterConditionSource(arg0_m4dbe685d38e667b7, arg1_m4dbe685d38e667b7, true);
   }

   public static SurfaceRules.ConditionSource yBlockCheck(VerticalAnchor arg0_m803473f90402a971, int arg1_m803473f90402a971) {
      return new SurfaceRules.YConditionSource(arg0_m803473f90402a971, arg1_m803473f90402a971, false);
   }

   private static SurfaceRules.BiomeConditionSource isBiome(List<ResourceKey<Biome>> arg0_m97ddf38c98716417) {
      return new SurfaceRules.BiomeConditionSource(arg0_m97ddf38c98716417);
   }

   public static SurfaceRules.ConditionSource stoneDepthCheck(
      int arg0_m1ad3b6f3de023579, boolean arg1_m1ad3b6f3de023579, int arg2_m1ad3b6f3de023579, CaveSurface arg3_m1ad3b6f3de023579
   ) {
      return new SurfaceRules.StoneDepthCheck(arg0_m1ad3b6f3de023579, arg1_m1ad3b6f3de023579, arg2_m1ad3b6f3de023579, arg3_m1ad3b6f3de023579);
   }

   enum AbovePreliminarySurface implements SurfaceRules.ConditionSource {
      INSTANCE;

      static final KeyDispatchDataCodec<SurfaceRules.AbovePreliminarySurface> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(SurfaceRules.Context var1) {
         return var1.abovePreliminarySurface;
      }
   }

   enum Bandlands implements SurfaceRules.RuleSource {
      INSTANCE;

      static final KeyDispatchDataCodec<SurfaceRules.Bandlands> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec() {
         return CODEC;
      }

      public SurfaceRules.SurfaceRule apply(SurfaceRules.Context var1) {
         return var1.system::getBand;
      }
   }

   static final class BiomeConditionSource implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.BiomeConditionSource> CODEC = KeyDispatchDataCodec.of(
         ResourceKey.codec(Registries.BIOME).listOf().fieldOf("biome_is").xmap(SurfaceRules::isBiome, var0 -> var0.biomes)
      );
      private final List<ResourceKey<Biome>> biomes;
      final Predicate<ResourceKey<Biome>> biomeNameTest;

      @Override
      public boolean equals(Object var1) {
         if (this == var1) {
            return true;
         } else {
            return var1 instanceof SurfaceRules.BiomeConditionSource var2 ? this.biomes.equals(var2.biomes) : false;
         }
      }

      @Override
      public int hashCode() {
         return this.biomes.hashCode();
      }

      public SurfaceRules.Condition apply(final SurfaceRules.Context var1) {
         class BiomeCondition extends SurfaceRules.LazyYCondition {
            BiomeCondition() {
               super(var1);
            }

            @Override
            protected boolean compute() {
               return this.context.biome.get().is(BiomeConditionSource.this.biomeNameTest);
            }
         }

         return new BiomeCondition();
      }

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      @Override
      public String toString() {
         return "BiomeConditionSource[biomes=" + this.biomes + "]";
      }

      BiomeConditionSource(List<ResourceKey<Biome>> var1) {
         this.biomes = var1;
         this.biomeNameTest = Set.copyOf(var1)::contains;
      }
   }

   record BlockRuleSource(BlockState resultState, SurfaceRules.StateRule rule) implements SurfaceRules.RuleSource {
      static final KeyDispatchDataCodec<SurfaceRules.BlockRuleSource> CODEC = KeyDispatchDataCodec.of(
         BlockState.CODEC.xmap(SurfaceRules.BlockRuleSource::new, SurfaceRules.BlockRuleSource::resultState).fieldOf("result_state")
      );

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec() {
         return CODEC;
      }

      BlockRuleSource(BlockState var1) {
         this(var1, new SurfaceRules.StateRule(var1));
      }

      public SurfaceRules.SurfaceRule apply(SurfaceRules.Context var1) {
         return this.rule;
      }
   }

   interface Condition {
      boolean test();
   }

   public interface ConditionSource extends Function<SurfaceRules.Context, SurfaceRules.Condition> {
      Codec<SurfaceRules.ConditionSource> CODEC = BuiltInRegistries.MATERIAL_CONDITION
         .byNameCodec()
         .dispatch(var0 -> var0.codec().codec(), Function.identity());

      KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec();

      static MapCodec<? extends SurfaceRules.ConditionSource> bootstrap(Registry<MapCodec<? extends SurfaceRules.ConditionSource>> var0) {
         SurfaceRules.register(var0, "biome", SurfaceRules.BiomeConditionSource.CODEC);
         SurfaceRules.register(var0, "noise_threshold", SurfaceRules.NoiseThresholdConditionSource.CODEC);
         SurfaceRules.register(var0, "vertical_gradient", SurfaceRules.VerticalGradientConditionSource.CODEC);
         SurfaceRules.register(var0, "y_above", SurfaceRules.YConditionSource.CODEC);
         SurfaceRules.register(var0, "water", SurfaceRules.WaterConditionSource.CODEC);
         SurfaceRules.register(var0, "temperature", SurfaceRules.Temperature.CODEC);
         SurfaceRules.register(var0, "steep", SurfaceRules.Steep.CODEC);
         SurfaceRules.register(var0, "not", SurfaceRules.NotConditionSource.CODEC);
         SurfaceRules.register(var0, "hole", SurfaceRules.Hole.CODEC);
         SurfaceRules.register(var0, "above_preliminary_surface", SurfaceRules.AbovePreliminarySurface.CODEC);
         return SurfaceRules.register(var0, "stone_depth", SurfaceRules.StoneDepthCheck.CODEC);
      }
   }

   protected static final class Context {
      private static final int HOW_FAR_BELOW_PRELIMINARY_SURFACE_LEVEL_TO_BUILD_SURFACE = 8;
      private static final int SURFACE_CELL_BITS = 4;
      private static final int SURFACE_CELL_SIZE = 16;
      private static final int SURFACE_CELL_MASK = 15;
      final SurfaceSystem system;
      final SurfaceRules.Condition temperature = new SurfaceRules.Context.TemperatureHelperCondition(this);
      final SurfaceRules.Condition steep = new SurfaceRules.Context.SteepMaterialCondition(this);
      final SurfaceRules.Condition hole = new SurfaceRules.Context.HoleCondition(this);
      final SurfaceRules.Condition abovePreliminarySurface = new SurfaceRules.Context.AbovePreliminarySurfaceCondition();
      final RandomState randomState;
      final ChunkAccess chunk;
      private final NoiseChunk noiseChunk;
      private final Function<BlockPos, Holder<Biome>> biomeGetter;
      final WorldGenerationContext context;
      private long lastPreliminarySurfaceCellOrigin = Long.MAX_VALUE;
      private final int[] preliminarySurfaceCache = new int[4];
      long lastUpdateXZ = -9223372036854775807L;
      int blockX;
      int blockZ;
      int surfaceDepth;
      private long lastSurfaceDepth2Update = this.lastUpdateXZ - 1L;
      private double surfaceSecondary;
      private long lastMinSurfaceLevelUpdate = this.lastUpdateXZ - 1L;
      private int minSurfaceLevel;
      long lastUpdateY = -9223372036854775807L;
      final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      Supplier<Holder<Biome>> biome;
      int blockY;
      int waterHeight;
      int stoneDepthBelow;
      int stoneDepthAbove;

      protected int getMinSurfaceLevel() {
         if (this.lastMinSurfaceLevelUpdate != this.lastUpdateXZ) {
            this.lastMinSurfaceLevelUpdate = this.lastUpdateXZ;
            int local1_1_mfeb0ce0219a5cee7 = blockCoordToSurfaceCell(this.blockX);
            int local2_2_mfeb0ce0219a5cee7 = blockCoordToSurfaceCell(this.blockZ);
            long local3_3_mfeb0ce0219a5cee7 = ChunkPos.asLong(local1_1_mfeb0ce0219a5cee7, local2_2_mfeb0ce0219a5cee7);
            if (this.lastPreliminarySurfaceCellOrigin != local3_3_mfeb0ce0219a5cee7) {
               this.lastPreliminarySurfaceCellOrigin = local3_3_mfeb0ce0219a5cee7;
               this.preliminarySurfaceCache[0] = this.noiseChunk
                  .preliminarySurfaceLevel(surfaceCellToBlockCoord(local1_1_mfeb0ce0219a5cee7), surfaceCellToBlockCoord(local2_2_mfeb0ce0219a5cee7));
               this.preliminarySurfaceCache[1] = this.noiseChunk
                  .preliminarySurfaceLevel(surfaceCellToBlockCoord(local1_1_mfeb0ce0219a5cee7 + 1), surfaceCellToBlockCoord(local2_2_mfeb0ce0219a5cee7));
               this.preliminarySurfaceCache[2] = this.noiseChunk
                  .preliminarySurfaceLevel(surfaceCellToBlockCoord(local1_1_mfeb0ce0219a5cee7), surfaceCellToBlockCoord(local2_2_mfeb0ce0219a5cee7 + 1));
               this.preliminarySurfaceCache[3] = this.noiseChunk
                  .preliminarySurfaceLevel(surfaceCellToBlockCoord(local1_1_mfeb0ce0219a5cee7 + 1), surfaceCellToBlockCoord(local2_2_mfeb0ce0219a5cee7 + 1));
            }

            int local5_5_mfeb0ce0219a5cee7 = Mth.floor(
               Mth.lerp2(
                  (this.blockX & 15) / 16.0F,
                  (this.blockZ & 15) / 16.0F,
                  this.preliminarySurfaceCache[0],
                  this.preliminarySurfaceCache[1],
                  this.preliminarySurfaceCache[2],
                  this.preliminarySurfaceCache[3]
               )
            );
            this.minSurfaceLevel = local5_5_mfeb0ce0219a5cee7 + this.surfaceDepth - 8;
         }

         return this.minSurfaceLevel;
      }

      protected void updateXZ(int arg0_m62adbe13fcfe374e, int arg1_m62adbe13fcfe374e) {
         this.lastUpdateXZ++;
         this.lastUpdateY++;
         this.blockX = arg0_m62adbe13fcfe374e;
         this.blockZ = arg1_m62adbe13fcfe374e;
         this.surfaceDepth = this.system.getSurfaceDepth(arg0_m62adbe13fcfe374e, arg1_m62adbe13fcfe374e);
      }

      private static int blockCoordToSurfaceCell(int arg0_m5c4dcf2160bbe255) {
         return arg0_m5c4dcf2160bbe255 >> 4;
      }

      protected void updateY(
         int arg0_m8ac346c860662d30,
         int arg1_m8ac346c860662d30,
         int arg2_m8ac346c860662d30,
         int arg3_m8ac346c860662d30,
         int arg4_m8ac346c860662d30,
         int arg5_m8ac346c860662d30
      ) {
         this.lastUpdateY++;
         this.biome = Suppliers.memoize(() -> this.biomeGetter.apply(this.pos.set(arg3_m8ac346c860662d30, arg4_m8ac346c860662d30, arg5_m8ac346c860662d30)));
         this.blockY = arg4_m8ac346c860662d30;
         this.waterHeight = arg2_m8ac346c860662d30;
         this.stoneDepthBelow = arg1_m8ac346c860662d30;
         this.stoneDepthAbove = arg0_m8ac346c860662d30;
      }

      protected double getSurfaceSecondary() {
         if (this.lastSurfaceDepth2Update != this.lastUpdateXZ) {
            this.lastSurfaceDepth2Update = this.lastUpdateXZ;
            this.surfaceSecondary = this.system.getSurfaceSecondary(this.blockX, this.blockZ);
         }

         return this.surfaceSecondary;
      }

      public int getSeaLevel() {
         return this.system.getSeaLevel();
      }

      protected Context(
         SurfaceSystem arg0_ma1ec8be3827017d4,
         RandomState arg1_ma1ec8be3827017d4,
         ChunkAccess arg2_ma1ec8be3827017d4,
         NoiseChunk arg3_ma1ec8be3827017d4,
         Function<BlockPos, Holder<Biome>> arg4_ma1ec8be3827017d4,
         Registry<Biome> arg5_ma1ec8be3827017d4,
         WorldGenerationContext arg6_ma1ec8be3827017d4
      ) {
         this.system = arg0_ma1ec8be3827017d4;
         this.randomState = arg1_ma1ec8be3827017d4;
         this.chunk = arg2_ma1ec8be3827017d4;
         this.noiseChunk = arg3_ma1ec8be3827017d4;
         this.biomeGetter = arg4_ma1ec8be3827017d4;
         this.context = arg6_ma1ec8be3827017d4;
      }

      private static int surfaceCellToBlockCoord(int arg0_m78acec0365e20ae8) {
         return arg0_m78acec0365e20ae8 << 4;
      }

      final class AbovePreliminarySurfaceCondition implements SurfaceRules.Condition {
         @Override
         public boolean test() {
            return Context.this.blockY >= Context.this.getMinSurfaceLevel();
         }
      }

      static final class HoleCondition extends SurfaceRules.LazyXZCondition {
         HoleCondition(SurfaceRules.Context var1) {
            super(var1);
         }

         @Override
         protected boolean compute() {
            return this.context.surfaceDepth <= 0;
         }
      }

      static class SteepMaterialCondition extends SurfaceRules.LazyXZCondition {
         SteepMaterialCondition(SurfaceRules.Context arg0_me5623489d08cd18c) {
            super(arg0_me5623489d08cd18c);
         }

         @Override
         protected boolean compute() {
            int local1_1_m2811f653d55c88b5 = this.context.blockX & 15;
            int local2_2_m2811f653d55c88b5 = this.context.blockZ & 15;
            int local3_3_m2811f653d55c88b5 = Math.max(local2_2_m2811f653d55c88b5 - 1, 0);
            int local4_4_m2811f653d55c88b5 = Math.min(local2_2_m2811f653d55c88b5 + 1, 15);
            ChunkAccess local5_5_m2811f653d55c88b5 = this.context.chunk;
            int local6_6_m2811f653d55c88b5 = local5_5_m2811f653d55c88b5.getHeight(
               Heightmap.Types.WORLD_SURFACE_WG, local1_1_m2811f653d55c88b5, local3_3_m2811f653d55c88b5
            );
            int local7_7_m2811f653d55c88b5 = local5_5_m2811f653d55c88b5.getHeight(
               Heightmap.Types.WORLD_SURFACE_WG, local1_1_m2811f653d55c88b5, local4_4_m2811f653d55c88b5
            );
            if (local7_7_m2811f653d55c88b5 >= local6_6_m2811f653d55c88b5 + 4) {
               return true;
            }

            int local8_9_m2811f653d55c88b5 = Math.max(local1_1_m2811f653d55c88b5 - 1, 0);
            int local9_10_m2811f653d55c88b5 = Math.min(local1_1_m2811f653d55c88b5 + 1, 15);
            int local10_11_m2811f653d55c88b5 = local5_5_m2811f653d55c88b5.getHeight(
               Heightmap.Types.WORLD_SURFACE_WG, local8_9_m2811f653d55c88b5, local2_2_m2811f653d55c88b5
            );
            int local11_12_m2811f653d55c88b5 = local5_5_m2811f653d55c88b5.getHeight(
               Heightmap.Types.WORLD_SURFACE_WG, local9_10_m2811f653d55c88b5, local2_2_m2811f653d55c88b5
            );
            return local10_11_m2811f653d55c88b5 >= local11_12_m2811f653d55c88b5 + 4;
         }
      }

      static class TemperatureHelperCondition extends SurfaceRules.LazyYCondition {
         @Override
         protected boolean compute() {
            return this.context
               .biome
               .get()
               .value()
               .coldEnoughToSnow(this.context.pos.set(this.context.blockX, this.context.blockY, this.context.blockZ), this.context.getSeaLevel());
         }

         TemperatureHelperCondition(SurfaceRules.Context var1) {
            super(var1);
         }
      }
   }

   enum Hole implements SurfaceRules.ConditionSource {
      INSTANCE;

      static final KeyDispatchDataCodec<SurfaceRules.Hole> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(SurfaceRules.Context var1) {
         return var1.hole;
      }
   }

   abstract static class LazyCondition implements SurfaceRules.Condition {
      protected final SurfaceRules.Context context;
      private long lastUpdate;
      @Nullable
      Boolean result;

      protected abstract boolean compute();

      @Override
      public boolean test() {
         long local1_1_m2a027cae4acd7b5d = this.getContextLastUpdate();
         if (local1_1_m2a027cae4acd7b5d == this.lastUpdate) {
            if (this.result == null) {
               throw new IllegalStateException("Update triggered but the result is null");
            } else {
               return this.result;
            }
         } else {
            this.lastUpdate = local1_1_m2a027cae4acd7b5d;
            this.result = this.compute();
            return this.result;
         }
      }

      protected LazyCondition(SurfaceRules.Context arg0_m3da93b8ceb2c27de) {
         this.context = arg0_m3da93b8ceb2c27de;
         this.lastUpdate = this.getContextLastUpdate() - 1L;
      }

      protected abstract long getContextLastUpdate();
   }

   abstract static class LazyXZCondition extends SurfaceRules.LazyCondition {
      @Override
      protected long getContextLastUpdate() {
         return this.context.lastUpdateXZ;
      }

      protected LazyXZCondition(SurfaceRules.Context var1) {
         super(var1);
      }
   }

   abstract static class LazyYCondition extends SurfaceRules.LazyCondition {
      @Override
      protected long getContextLastUpdate() {
         return this.context.lastUpdateY;
      }

      protected LazyYCondition(SurfaceRules.Context var1) {
         super(var1);
      }
   }

   record NoiseThresholdConditionSource(ResourceKey<NormalNoise.NoiseParameters> noise, double minThreshold, double maxThreshold)
      implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.NoiseThresholdConditionSource> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            arg0_m3ca55dbda962da8a -> arg0_m3ca55dbda962da8a.group(
                  ResourceKey.codec(Registries.NOISE).fieldOf("noise").forGetter(SurfaceRules.NoiseThresholdConditionSource::noise),
                  Codec.DOUBLE.fieldOf("min_threshold").forGetter(SurfaceRules.NoiseThresholdConditionSource::minThreshold),
                  Codec.DOUBLE.fieldOf("max_threshold").forGetter(SurfaceRules.NoiseThresholdConditionSource::maxThreshold)
               )
               .apply(arg0_m3ca55dbda962da8a, SurfaceRules.NoiseThresholdConditionSource::new)
         )
      );

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(final SurfaceRules.Context arg0_m692cf2c19913a0b3) {
         final NormalNoise local2_1_m692cf2c19913a0b3 = arg0_m692cf2c19913a0b3.randomState.getOrCreateNoise(this.noise);

         class NoiseThresholdCondition extends SurfaceRules.LazyXZCondition {
            NoiseThresholdCondition() {
               super(arg0_m692cf2c19913a0b3);
            }

            @Override
            protected boolean compute() {
               double local1_1_m2730e7f01979be3e = local2_1_m692cf2c19913a0b3.getValue(this.context.blockX, 0.0, this.context.blockZ);
               return local1_1_m2730e7f01979be3e >= NoiseThresholdConditionSource.this.minThreshold
                  && local1_1_m2730e7f01979be3e <= NoiseThresholdConditionSource.this.maxThreshold;
            }
         }

         return new NoiseThresholdCondition();
      }
   }

   record NotCondition(SurfaceRules.Condition target) implements SurfaceRules.Condition {
      @Override
      public boolean test() {
         return !this.target.test();
      }
   }

   record NotConditionSource(SurfaceRules.ConditionSource target) implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.NotConditionSource> CODEC = KeyDispatchDataCodec.of(
         SurfaceRules.ConditionSource.CODEC.xmap(SurfaceRules.NotConditionSource::new, SurfaceRules.NotConditionSource::target).fieldOf("invert")
      );

      public SurfaceRules.Condition apply(SurfaceRules.Context var1) {
         return new SurfaceRules.NotCondition(this.target.apply(var1));
      }

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }
   }

   public interface RuleSource extends Function<SurfaceRules.Context, SurfaceRules.SurfaceRule> {
      Codec<SurfaceRules.RuleSource> CODEC = BuiltInRegistries.MATERIAL_RULE.byNameCodec().dispatch(var0 -> var0.codec().codec(), Function.identity());

      KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec();

      static MapCodec<? extends SurfaceRules.RuleSource> bootstrap(Registry<MapCodec<? extends SurfaceRules.RuleSource>> var0) {
         SurfaceRules.register(var0, "bandlands", SurfaceRules.Bandlands.CODEC);
         SurfaceRules.register(var0, "block", SurfaceRules.BlockRuleSource.CODEC);
         SurfaceRules.register(var0, "sequence", SurfaceRules.SequenceRuleSource.CODEC);
         return SurfaceRules.register(var0, "condition", SurfaceRules.TestRuleSource.CODEC);
      }
   }

   record SequenceRule(List<SurfaceRules.SurfaceRule> rules) implements SurfaceRules.SurfaceRule {
      @Nullable
      @Override
      public BlockState tryApply(int arg0_m7c38c99503d5490f, int arg1_m7c38c99503d5490f, int arg2_m7c38c99503d5490f) {
         for (SurfaceRules.SurfaceRule local5_2_m7c38c99503d5490f : this.rules) {
            BlockState local6_3_m7c38c99503d5490f = local5_2_m7c38c99503d5490f.tryApply(arg0_m7c38c99503d5490f, arg1_m7c38c99503d5490f, arg2_m7c38c99503d5490f);
            if (local6_3_m7c38c99503d5490f != null) {
               return local6_3_m7c38c99503d5490f;
            }
         }

         return null;
      }
   }

   record SequenceRuleSource(List<SurfaceRules.RuleSource> sequence) implements SurfaceRules.RuleSource {
      static final KeyDispatchDataCodec<SurfaceRules.SequenceRuleSource> CODEC = KeyDispatchDataCodec.of(
         SurfaceRules.RuleSource.CODEC.listOf().xmap(SurfaceRules.SequenceRuleSource::new, SurfaceRules.SequenceRuleSource::sequence).fieldOf("sequence")
      );

      public SurfaceRules.SurfaceRule apply(SurfaceRules.Context var1) {
         if (this.sequence.size() == 1) {
            return this.sequence.get(0).apply(var1);
         }

         Builder var2 = ImmutableList.builder();

         for (SurfaceRules.RuleSource var4 : this.sequence) {
            var2.add(var4.apply(var1));
         }

         return new SurfaceRules.SequenceRule(var2.build());
      }

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec() {
         return CODEC;
      }
   }

   record StateRule(BlockState state) implements SurfaceRules.SurfaceRule {
      @Override
      public BlockState tryApply(int arg0_m2ad656aadfc8cf78, int arg1_m2ad656aadfc8cf78, int arg2_m2ad656aadfc8cf78) {
         return this.state;
      }
   }

   enum Steep implements SurfaceRules.ConditionSource {
      INSTANCE;

      static final KeyDispatchDataCodec<SurfaceRules.Steep> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(SurfaceRules.Context var1) {
         return var1.steep;
      }
   }

   record StoneDepthCheck(int offset, boolean addSurfaceDepth, int secondaryDepthRange, CaveSurface surfaceType) implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.StoneDepthCheck> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            arg0_m1e2840b96b50d098 -> arg0_m1e2840b96b50d098.group(
                  Codec.INT.fieldOf("offset").forGetter(SurfaceRules.StoneDepthCheck::offset),
                  Codec.BOOL.fieldOf("add_surface_depth").forGetter(SurfaceRules.StoneDepthCheck::addSurfaceDepth),
                  Codec.INT.fieldOf("secondary_depth_range").forGetter(SurfaceRules.StoneDepthCheck::secondaryDepthRange),
                  CaveSurface.CODEC.fieldOf("surface_type").forGetter(SurfaceRules.StoneDepthCheck::surfaceType)
               )
               .apply(arg0_m1e2840b96b50d098, SurfaceRules.StoneDepthCheck::new)
         )
      );

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(final SurfaceRules.Context arg0_mfd18034de82d8463) {
         final boolean local2_3_mfd18034de82d8463 = this.surfaceType == CaveSurface.CEILING;

         class StoneDepthCondition extends SurfaceRules.LazyYCondition {
            @Override
            protected boolean compute() {
               int local1_3_mceb9366873418617 = local2_3_mfd18034de82d8463 ? this.context.stoneDepthBelow : this.context.stoneDepthAbove;
               int local2_6_mceb9366873418617 = StoneDepthCheck.this.addSurfaceDepth ? this.context.surfaceDepth : 0;
               int local3_9_mceb9366873418617 = StoneDepthCheck.this.secondaryDepthRange == 0
                  ? 0
                  : (int)Mth.map(this.context.getSurfaceSecondary(), -1.0, 1.0, 0.0, StoneDepthCheck.this.secondaryDepthRange);
               return local1_3_mceb9366873418617 <= 1 + StoneDepthCheck.this.offset + local2_6_mceb9366873418617 + local3_9_mceb9366873418617;
            }

            StoneDepthCondition() {
               super(arg0_mfd18034de82d8463);
            }
         }

         return new StoneDepthCondition();
      }
   }

   protected interface SurfaceRule {
      @Nullable
      BlockState tryApply(int var1, int var2, int var3);
   }

   enum Temperature implements SurfaceRules.ConditionSource {
      INSTANCE;

      static final KeyDispatchDataCodec<SurfaceRules.Temperature> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(SurfaceRules.Context var1) {
         return var1.temperature;
      }
   }

   record TestRule(SurfaceRules.Condition condition, SurfaceRules.SurfaceRule followup) implements SurfaceRules.SurfaceRule {
      @Nullable
      @Override
      public BlockState tryApply(int arg0_m9a99b47a4ab44a5c, int arg1_m9a99b47a4ab44a5c, int arg2_m9a99b47a4ab44a5c) {
         return !this.condition.test() ? null : this.followup.tryApply(arg0_m9a99b47a4ab44a5c, arg1_m9a99b47a4ab44a5c, arg2_m9a99b47a4ab44a5c);
      }
   }

   record TestRuleSource(SurfaceRules.ConditionSource ifTrue, SurfaceRules.RuleSource thenRun) implements SurfaceRules.RuleSource {
      static final KeyDispatchDataCodec<SurfaceRules.TestRuleSource> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            var0 -> var0.group(
                  SurfaceRules.ConditionSource.CODEC.fieldOf("if_true").forGetter(SurfaceRules.TestRuleSource::ifTrue),
                  SurfaceRules.RuleSource.CODEC.fieldOf("then_run").forGetter(SurfaceRules.TestRuleSource::thenRun)
               )
               .apply(var0, SurfaceRules.TestRuleSource::new)
         )
      );

      public SurfaceRules.SurfaceRule apply(SurfaceRules.Context var1) {
         return new SurfaceRules.TestRule(this.ifTrue.apply(var1), this.thenRun.apply(var1));
      }

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec() {
         return CODEC;
      }
   }

   record VerticalGradientConditionSource(ResourceLocation randomName, VerticalAnchor trueAtAndBelow, VerticalAnchor falseAtAndAbove)
      implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.VerticalGradientConditionSource> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            arg0_m6528c1bfc74e512e -> arg0_m6528c1bfc74e512e.group(
                  ResourceLocation.CODEC.fieldOf("random_name").forGetter(SurfaceRules.VerticalGradientConditionSource::randomName),
                  VerticalAnchor.CODEC.fieldOf("true_at_and_below").forGetter(SurfaceRules.VerticalGradientConditionSource::trueAtAndBelow),
                  VerticalAnchor.CODEC.fieldOf("false_at_and_above").forGetter(SurfaceRules.VerticalGradientConditionSource::falseAtAndAbove)
               )
               .apply(arg0_m6528c1bfc74e512e, SurfaceRules.VerticalGradientConditionSource::new)
         )
      );

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(final SurfaceRules.Context arg0_m62275c3ce0d5e64e) {
         final int local2_1_m62275c3ce0d5e64e = this.trueAtAndBelow().resolveY(arg0_m62275c3ce0d5e64e.context);
         final int local3_2_m62275c3ce0d5e64e = this.falseAtAndAbove().resolveY(arg0_m62275c3ce0d5e64e.context);
         final PositionalRandomFactory local4_3_m62275c3ce0d5e64e = arg0_m62275c3ce0d5e64e.randomState.getOrCreateRandomFactory(this.randomName());

         class VerticalGradientCondition extends SurfaceRules.LazyYCondition {
            @Override
            protected boolean compute() {
               int local1_1_me374695870a3f87a = this.context.blockY;
               if (local1_1_me374695870a3f87a <= local2_1_m62275c3ce0d5e64e) {
                  return true;
               }

               if (local1_1_me374695870a3f87a >= local3_2_m62275c3ce0d5e64e) {
                  return false;
               }

               double local2_4_me374695870a3f87a = Mth.map(local1_1_me374695870a3f87a, local2_1_m62275c3ce0d5e64e, local3_2_m62275c3ce0d5e64e, 1.0, 0.0);
               RandomSource local4_5_me374695870a3f87a = local4_3_m62275c3ce0d5e64e.at(this.context.blockX, local1_1_me374695870a3f87a, this.context.blockZ);
               return local4_5_me374695870a3f87a.nextFloat() < local2_4_me374695870a3f87a;
            }

            VerticalGradientCondition(SurfaceRules.VerticalGradientConditionSource arg0_m8f0b563aa0833b91) {
               super(arg0_m62275c3ce0d5e64e);
            }
         }

         return new VerticalGradientCondition(this);
      }
   }

   record WaterConditionSource(int offset, int surfaceDepthMultiplier, boolean addStoneDepth) implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.WaterConditionSource> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            arg0_m1f740ab223cd566e -> arg0_m1f740ab223cd566e.group(
                  Codec.INT.fieldOf("offset").forGetter(SurfaceRules.WaterConditionSource::offset),
                  Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(SurfaceRules.WaterConditionSource::surfaceDepthMultiplier),
                  Codec.BOOL.fieldOf("add_stone_depth").forGetter(SurfaceRules.WaterConditionSource::addStoneDepth)
               )
               .apply(arg0_m1f740ab223cd566e, SurfaceRules.WaterConditionSource::new)
         )
      );

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(final SurfaceRules.Context arg0_m8316a32ca0d3dc32) {
         class WaterCondition extends SurfaceRules.LazyYCondition {
            WaterCondition() {
               super(arg0_m8316a32ca0d3dc32);
            }

            @Override
            protected boolean compute() {
               return this.context.waterHeight == Integer.MIN_VALUE
                  || this.context.blockY + (WaterConditionSource.this.addStoneDepth ? this.context.stoneDepthAbove : 0)
                     >= this.context.waterHeight
                        + WaterConditionSource.this.offset
                        + this.context.surfaceDepth * WaterConditionSource.this.surfaceDepthMultiplier;
            }
         }

         return new WaterCondition();
      }
   }

   record YConditionSource(VerticalAnchor anchor, int surfaceDepthMultiplier, boolean addStoneDepth) implements SurfaceRules.ConditionSource {
      static final KeyDispatchDataCodec<SurfaceRules.YConditionSource> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            arg0_m54a082a146acdd09 -> arg0_m54a082a146acdd09.group(
                  VerticalAnchor.CODEC.fieldOf("anchor").forGetter(SurfaceRules.YConditionSource::anchor),
                  Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(SurfaceRules.YConditionSource::surfaceDepthMultiplier),
                  Codec.BOOL.fieldOf("add_stone_depth").forGetter(SurfaceRules.YConditionSource::addStoneDepth)
               )
               .apply(arg0_m54a082a146acdd09, SurfaceRules.YConditionSource::new)
         )
      );

      @Override
      public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
         return CODEC;
      }

      public SurfaceRules.Condition apply(final SurfaceRules.Context arg0_m88595d7bffb21db4) {
         class YCondition extends SurfaceRules.LazyYCondition {
            YCondition() {
               super(arg0_m88595d7bffb21db4);
            }

            @Override
            protected boolean compute() {
               return this.context.blockY + (YConditionSource.this.addStoneDepth ? this.context.stoneDepthAbove : 0)
                  >= YConditionSource.this.anchor.resolveY(this.context.context) + this.context.surfaceDepth * YConditionSource.this.surfaceDepthMultiplier;
            }
         }

         return new YCondition();
      }
   }
}
