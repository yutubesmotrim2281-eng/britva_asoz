package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class Structure {
   public static final Codec<Structure> DIRECT_CODEC = BuiltInRegistries.STRUCTURE_TYPE.byNameCodec().dispatch(Structure::type, StructureType::codec);
   public static final Codec<Holder<Structure>> CODEC = RegistryFileCodec.create(Registries.STRUCTURE, DIRECT_CODEC);
   protected final Structure.StructureSettings settings;

   @Deprecated
   protected BlockPos getLowestYIn5by5BoxOffset7Blocks(Structure.GenerationContext arg0_m539120c10a8c7885, Rotation arg1_m539120c10a8c7885) {
      int local3_1_m539120c10a8c7885 = 5;
      int local4_2_m539120c10a8c7885 = 5;
      if (arg1_m539120c10a8c7885 == Rotation.CLOCKWISE_90) {
         local3_1_m539120c10a8c7885 = -5;
      } else if (arg1_m539120c10a8c7885 == Rotation.CLOCKWISE_180) {
         local3_1_m539120c10a8c7885 = -5;
         local4_2_m539120c10a8c7885 = -5;
      } else if (arg1_m539120c10a8c7885 == Rotation.COUNTERCLOCKWISE_90) {
         local4_2_m539120c10a8c7885 = -5;
      }

      ChunkPos local5_6_m539120c10a8c7885 = arg0_m539120c10a8c7885.chunkPos();
      int local6_7_m539120c10a8c7885 = local5_6_m539120c10a8c7885.getBlockX(7);
      int local7_8_m539120c10a8c7885 = local5_6_m539120c10a8c7885.getBlockZ(7);
      return new BlockPos(
         local6_7_m539120c10a8c7885,
         getLowestY(arg0_m539120c10a8c7885, local6_7_m539120c10a8c7885, local7_8_m539120c10a8c7885, local3_1_m539120c10a8c7885, local4_2_m539120c10a8c7885),
         local7_8_m539120c10a8c7885
      );
   }

   public BoundingBox adjustBoundingBox(BoundingBox arg0_mf51665498d2909b8) {
      return this.terrainAdaptation() != TerrainAdjustment.NONE ? arg0_mf51665498d2909b8.inflatedBy(12) : arg0_mf51665498d2909b8;
   }

   public HolderSet<Biome> biomes() {
      return this.settings.biomes;
   }

   public Optional<Structure.GenerationStub> findValidGenerationPoint(Structure.GenerationContext arg0_mc6bebdb73d7b61cc) {
      return this.findGenerationPoint(arg0_mc6bebdb73d7b61cc).filter(arg1_m36d5efdd553b8482 -> isValidBiome(arg1_m36d5efdd553b8482, arg0_mc6bebdb73d7b61cc));
   }

   protected static Optional<Structure.GenerationStub> onTopOfChunkCenter(
      Structure.GenerationContext arg0_mae72a49ff9d25822, Heightmap.Types arg1_mae72a49ff9d25822, Consumer<StructurePiecesBuilder> arg2_mae72a49ff9d25822
   ) {
      ChunkPos local3_1_mae72a49ff9d25822 = arg0_mae72a49ff9d25822.chunkPos();
      int local4_2_mae72a49ff9d25822 = local3_1_mae72a49ff9d25822.getMiddleBlockX();
      int local5_3_mae72a49ff9d25822 = local3_1_mae72a49ff9d25822.getMiddleBlockZ();
      int local6_4_mae72a49ff9d25822 = arg0_mae72a49ff9d25822.chunkGenerator()
         .getFirstOccupiedHeight(
            local4_2_mae72a49ff9d25822,
            local5_3_mae72a49ff9d25822,
            arg1_mae72a49ff9d25822,
            arg0_mae72a49ff9d25822.heightAccessor(),
            arg0_mae72a49ff9d25822.randomState()
         );
      return Optional.of(
         new Structure.GenerationStub(new BlockPos(local4_2_mae72a49ff9d25822, local6_4_mae72a49ff9d25822, local5_3_mae72a49ff9d25822), arg2_mae72a49ff9d25822)
      );
   }

   public GenerationStep.Decoration step() {
      return this.settings.step;
   }

   public TerrainAdjustment terrainAdaptation() {
      return this.settings.terrainAdaptation;
   }

   private static boolean isValidBiome(Structure.GenerationStub arg0_m2a2d86280138ca44, Structure.GenerationContext arg1_m2a2d86280138ca44) {
      BlockPos local2_1_m2a2d86280138ca44 = arg0_m2a2d86280138ca44.position();
      return arg1_m2a2d86280138ca44.validBiome
         .test(
            arg1_m2a2d86280138ca44.chunkGenerator
               .getBiomeSource()
               .getNoiseBiome(
                  QuartPos.fromBlock(local2_1_m2a2d86280138ca44.getX()),
                  QuartPos.fromBlock(local2_1_m2a2d86280138ca44.getY()),
                  QuartPos.fromBlock(local2_1_m2a2d86280138ca44.getZ()),
                  arg1_m2a2d86280138ca44.randomState.sampler()
               )
         );
   }

   public void afterPlace(
      WorldGenLevel arg0_mdb73dd78a980f5ff,
      StructureManager arg1_mdb73dd78a980f5ff,
      ChunkGenerator arg2_mdb73dd78a980f5ff,
      RandomSource arg3_mdb73dd78a980f5ff,
      BoundingBox arg4_mdb73dd78a980f5ff,
      ChunkPos arg5_mdb73dd78a980f5ff,
      PiecesContainer arg6_mdb73dd78a980f5ff
   ) {
   }

   public Map<MobCategory, StructureSpawnOverride> spawnOverrides() {
      return this.settings.spawnOverrides;
   }

   protected static int getLowestY(Structure.GenerationContext arg0_maf0e1cfdfa2b2f28, int arg1_maf0e1cfdfa2b2f28, int arg2_maf0e1cfdfa2b2f28) {
      ChunkPos local3_1_maf0e1cfdfa2b2f28 = arg0_maf0e1cfdfa2b2f28.chunkPos();
      int local4_2_maf0e1cfdfa2b2f28 = local3_1_maf0e1cfdfa2b2f28.getMinBlockX();
      int local5_3_maf0e1cfdfa2b2f28 = local3_1_maf0e1cfdfa2b2f28.getMinBlockZ();
      return getLowestY(arg0_maf0e1cfdfa2b2f28, local4_2_maf0e1cfdfa2b2f28, local5_3_maf0e1cfdfa2b2f28, arg1_maf0e1cfdfa2b2f28, arg2_maf0e1cfdfa2b2f28);
   }

   public static <S extends Structure> MapCodec<S> simpleCodec(Function<Structure.StructureSettings, S> arg0_maeb91db70f8c93ca) {
      return RecordCodecBuilder.mapCodec(
         arg1_m8a747592d0817622 -> arg1_m8a747592d0817622.group(settingsCodec(arg1_m8a747592d0817622)).apply(arg1_m8a747592d0817622, arg0_maeb91db70f8c93ca)
      );
   }

   private static int[] getCornerHeights(
      Structure.GenerationContext arg0_m32eabdb848dc4a19,
      int arg1_m32eabdb848dc4a19,
      int arg2_m32eabdb848dc4a19,
      int arg3_m32eabdb848dc4a19,
      int arg4_m32eabdb848dc4a19
   ) {
      ChunkGenerator local5_1_m32eabdb848dc4a19 = arg0_m32eabdb848dc4a19.chunkGenerator();
      LevelHeightAccessor local6_2_m32eabdb848dc4a19 = arg0_m32eabdb848dc4a19.heightAccessor();
      RandomState local7_3_m32eabdb848dc4a19 = arg0_m32eabdb848dc4a19.randomState();
      return new int[]{
         local5_1_m32eabdb848dc4a19.getFirstOccupiedHeight(
            arg1_m32eabdb848dc4a19, arg3_m32eabdb848dc4a19, Heightmap.Types.WORLD_SURFACE_WG, local6_2_m32eabdb848dc4a19, local7_3_m32eabdb848dc4a19
         ),
         local5_1_m32eabdb848dc4a19.getFirstOccupiedHeight(
            arg1_m32eabdb848dc4a19,
            arg3_m32eabdb848dc4a19 + arg4_m32eabdb848dc4a19,
            Heightmap.Types.WORLD_SURFACE_WG,
            local6_2_m32eabdb848dc4a19,
            local7_3_m32eabdb848dc4a19
         ),
         local5_1_m32eabdb848dc4a19.getFirstOccupiedHeight(
            arg1_m32eabdb848dc4a19 + arg2_m32eabdb848dc4a19,
            arg3_m32eabdb848dc4a19,
            Heightmap.Types.WORLD_SURFACE_WG,
            local6_2_m32eabdb848dc4a19,
            local7_3_m32eabdb848dc4a19
         ),
         local5_1_m32eabdb848dc4a19.getFirstOccupiedHeight(
            arg1_m32eabdb848dc4a19 + arg2_m32eabdb848dc4a19,
            arg3_m32eabdb848dc4a19 + arg4_m32eabdb848dc4a19,
            Heightmap.Types.WORLD_SURFACE_WG,
            local6_2_m32eabdb848dc4a19,
            local7_3_m32eabdb848dc4a19
         )
      };
   }

   public static int getMeanFirstOccupiedHeight(
      Structure.GenerationContext arg0_mad3d0d8b74b52036,
      int arg1_mad3d0d8b74b52036,
      int arg2_mad3d0d8b74b52036,
      int arg3_mad3d0d8b74b52036,
      int arg4_mad3d0d8b74b52036
   ) {
      int[] local5_1_mad3d0d8b74b52036 = getCornerHeights(
         arg0_mad3d0d8b74b52036, arg1_mad3d0d8b74b52036, arg2_mad3d0d8b74b52036, arg3_mad3d0d8b74b52036, arg4_mad3d0d8b74b52036
      );
      return (local5_1_mad3d0d8b74b52036[0] + local5_1_mad3d0d8b74b52036[1] + local5_1_mad3d0d8b74b52036[2] + local5_1_mad3d0d8b74b52036[3]) / 4;
   }

   protected abstract Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext var1);

   protected static int getLowestY(
      Structure.GenerationContext arg0_mbec62edbbf15698f,
      int arg1_mbec62edbbf15698f,
      int arg2_mbec62edbbf15698f,
      int arg3_mbec62edbbf15698f,
      int arg4_mbec62edbbf15698f
   ) {
      int[] local5_1_mbec62edbbf15698f = getCornerHeights(
         arg0_mbec62edbbf15698f, arg1_mbec62edbbf15698f, arg3_mbec62edbbf15698f, arg2_mbec62edbbf15698f, arg4_mbec62edbbf15698f
      );
      return Math.min(
         Math.min(local5_1_mbec62edbbf15698f[0], local5_1_mbec62edbbf15698f[1]), Math.min(local5_1_mbec62edbbf15698f[2], local5_1_mbec62edbbf15698f[3])
      );
   }

   public static <S extends Structure> RecordCodecBuilder<S, Structure.StructureSettings> settingsCodec(Instance<S> arg0_mce20f9a8fde98ebe) {
      return Structure.StructureSettings.CODEC.forGetter(arg0_m6cfa28e53ed2a50d -> arg0_m6cfa28e53ed2a50d.settings);
   }

   public StructureStart generate(
      Holder<Structure> arg0_m877b123b8ce16075,
      ResourceKey<Level> arg1_m877b123b8ce16075,
      RegistryAccess arg2_m877b123b8ce16075,
      ChunkGenerator arg3_m877b123b8ce16075,
      BiomeSource arg4_m877b123b8ce16075,
      RandomState arg5_m877b123b8ce16075,
      StructureTemplateManager arg6_m877b123b8ce16075,
      long arg7_m877b123b8ce16075,
      ChunkPos arg8_m877b123b8ce16075,
      int arg9_m877b123b8ce16075,
      LevelHeightAccessor arg10_m877b123b8ce16075,
      Predicate<Holder<Biome>> arg11_m877b123b8ce16075
   ) {
      ProfiledDuration local14_1_m877b123b8ce16075 = JvmProfiler.INSTANCE
         .onStructureGenerate(arg8_m877b123b8ce16075, arg1_m877b123b8ce16075, arg0_m877b123b8ce16075);
      Structure.GenerationContext local15_2_m877b123b8ce16075 = new Structure.GenerationContext(
         arg2_m877b123b8ce16075,
         arg3_m877b123b8ce16075,
         arg4_m877b123b8ce16075,
         arg5_m877b123b8ce16075,
         arg6_m877b123b8ce16075,
         arg7_m877b123b8ce16075,
         arg8_m877b123b8ce16075,
         arg10_m877b123b8ce16075,
         arg11_m877b123b8ce16075
      );
      Optional<Structure.GenerationStub> local16_3_m877b123b8ce16075 = this.findValidGenerationPoint(local15_2_m877b123b8ce16075);
      if (local16_3_m877b123b8ce16075.isPresent()) {
         StructurePiecesBuilder local17_4_m877b123b8ce16075 = local16_3_m877b123b8ce16075.get().getPiecesBuilder();
         StructureStart local18_5_m877b123b8ce16075 = new StructureStart(
            this, arg8_m877b123b8ce16075, arg9_m877b123b8ce16075, local17_4_m877b123b8ce16075.build()
         );
         if (local18_5_m877b123b8ce16075.isValid()) {
            if (local14_1_m877b123b8ce16075 != null) {
               local14_1_m877b123b8ce16075.finish(true);
            }

            return local18_5_m877b123b8ce16075;
         }
      }

      if (local14_1_m877b123b8ce16075 != null) {
         local14_1_m877b123b8ce16075.finish(false);
      }

      return StructureStart.INVALID_START;
   }

   public abstract StructureType<?> type();

   protected Structure(Structure.StructureSettings arg0_mab2d08c2c13c6899) {
      this.settings = arg0_mab2d08c2c13c6899;
   }

   public record GenerationContext(
      RegistryAccess registryAccess,
      ChunkGenerator chunkGenerator,
      BiomeSource biomeSource,
      RandomState randomState,
      StructureTemplateManager structureTemplateManager,
      WorldgenRandom random,
      long seed,
      ChunkPos chunkPos,
      LevelHeightAccessor heightAccessor,
      Predicate<Holder<Biome>> validBiome
   ) {
      private static WorldgenRandom makeRandom(long arg0_m17e3fd40d4e71fbc, ChunkPos arg1_m17e3fd40d4e71fbc) {
         WorldgenRandom local3_1_m17e3fd40d4e71fbc = new WorldgenRandom(new LegacyRandomSource(0L));
         local3_1_m17e3fd40d4e71fbc.setLargeFeatureSeed(arg0_m17e3fd40d4e71fbc, arg1_m17e3fd40d4e71fbc.x, arg1_m17e3fd40d4e71fbc.z);
         return local3_1_m17e3fd40d4e71fbc;
      }

      public GenerationContext(
         RegistryAccess arg0_m6f38f3d2b1d9f610,
         ChunkGenerator arg1_m6f38f3d2b1d9f610,
         BiomeSource arg2_m6f38f3d2b1d9f610,
         RandomState arg3_m6f38f3d2b1d9f610,
         StructureTemplateManager arg4_m6f38f3d2b1d9f610,
         long arg5_m6f38f3d2b1d9f610,
         ChunkPos arg6_m6f38f3d2b1d9f610,
         LevelHeightAccessor arg7_m6f38f3d2b1d9f610,
         Predicate<Holder<Biome>> arg8_m6f38f3d2b1d9f610
      ) {
         this(
            arg0_m6f38f3d2b1d9f610,
            arg1_m6f38f3d2b1d9f610,
            arg2_m6f38f3d2b1d9f610,
            arg3_m6f38f3d2b1d9f610,
            arg4_m6f38f3d2b1d9f610,
            makeRandom(arg5_m6f38f3d2b1d9f610, arg6_m6f38f3d2b1d9f610),
            arg5_m6f38f3d2b1d9f610,
            arg6_m6f38f3d2b1d9f610,
            arg7_m6f38f3d2b1d9f610,
            arg8_m6f38f3d2b1d9f610
         );
      }
   }

   public record GenerationStub(BlockPos position, Either<Consumer<StructurePiecesBuilder>, StructurePiecesBuilder> generator) {
      public GenerationStub(BlockPos var1, Consumer<StructurePiecesBuilder> var2) {
         this(var1, Either.left(var2));
      }

      public StructurePiecesBuilder getPiecesBuilder() {
         return this.generator.map(var0 -> {
            StructurePiecesBuilder var1 = new StructurePiecesBuilder();
            var0.accept(var1);
            return var1;
         }, var0 -> (StructurePiecesBuilder)var0);
      }
   }

   public record StructureSettings(
      HolderSet<Biome> biomes, Map<MobCategory, StructureSpawnOverride> spawnOverrides, GenerationStep.Decoration step, TerrainAdjustment terrainAdaptation
   ) {
      static final Structure.StructureSettings DEFAULT = new Structure.StructureSettings(
         HolderSet.direct(), Map.of(), GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.NONE
      );
      public static final MapCodec<Structure.StructureSettings> CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(Structure.StructureSettings::biomes),
               Codec.simpleMap(MobCategory.CODEC, StructureSpawnOverride.CODEC, StringRepresentable.keys(MobCategory.values()))
                  .fieldOf("spawn_overrides")
                  .forGetter(Structure.StructureSettings::spawnOverrides),
               GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(Structure.StructureSettings::step),
               TerrainAdjustment.CODEC
                  .optionalFieldOf("terrain_adaptation", DEFAULT.terrainAdaptation)
                  .forGetter(Structure.StructureSettings::terrainAdaptation)
            )
            .apply(var0, Structure.StructureSettings::new)
      );

      public StructureSettings(HolderSet<Biome> var1) {
         this(var1, DEFAULT.spawnOverrides, DEFAULT.step, DEFAULT.terrainAdaptation);
      }

      public static class Builder {
         private final HolderSet<Biome> biomes;
         private Map<MobCategory, StructureSpawnOverride> spawnOverrides;
         private GenerationStep.Decoration step;
         private TerrainAdjustment terrainAdaption;

         public Structure.StructureSettings.Builder generationStep(GenerationStep.Decoration var1) {
            this.step = var1;
            return this;
         }

         public Structure.StructureSettings build() {
            return new Structure.StructureSettings(this.biomes, this.spawnOverrides, this.step, this.terrainAdaption);
         }

         public Builder(HolderSet<Biome> var1) {
            this.spawnOverrides = Structure.StructureSettings.DEFAULT.spawnOverrides;
            this.step = Structure.StructureSettings.DEFAULT.step;
            this.terrainAdaption = Structure.StructureSettings.DEFAULT.terrainAdaptation;
            this.biomes = var1;
         }

         public Structure.StructureSettings.Builder spawnOverrides(Map<MobCategory, StructureSpawnOverride> var1) {
            this.spawnOverrides = var1;
            return this;
         }

         public Structure.StructureSettings.Builder terrainAdapation(TerrainAdjustment var1) {
            this.terrainAdaption = var1;
            return this;
         }
      }
   }
}
