package net.minecraft.world.level.levelgen.flat;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.slf4j.Logger;

public class FlatLevelGeneratorSettings {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Codec<FlatLevelGeneratorSettings> CODEC = RecordCodecBuilder.<FlatLevelGeneratorSettings>create(
         arg0_m6f0bb2216c922bee -> arg0_m6f0bb2216c922bee.group(
               RegistryCodecs.homogeneousList(Registries.STRUCTURE_SET)
                  .lenientOptionalFieldOf("structure_overrides")
                  .forGetter(arg0_m22cdbb4f6455b5c7 -> arg0_m22cdbb4f6455b5c7.structureOverrides),
               FlatLayerInfo.CODEC.listOf().fieldOf("layers").forGetter(FlatLevelGeneratorSettings::getLayersInfo),
               Codec.BOOL.fieldOf("lakes").orElse(false).forGetter(arg0_mfdfda00953a5e31b -> arg0_mfdfda00953a5e31b.addLakes),
               Codec.BOOL.fieldOf("features").orElse(false).forGetter(arg0_medcc72c070c7fe1c -> arg0_medcc72c070c7fe1c.decoration),
               Biome.CODEC
                  .lenientOptionalFieldOf("biome")
                  .orElseGet(Optional::empty)
                  .forGetter(arg0_m3744a3a4bd297b1f -> Optional.of(arg0_m3744a3a4bd297b1f.biome)),
               RegistryOps.retrieveElement(Biomes.PLAINS),
               RegistryOps.retrieveElement(MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND),
               RegistryOps.retrieveElement(MiscOverworldPlacements.LAKE_LAVA_SURFACE)
            )
            .apply(arg0_m6f0bb2216c922bee, FlatLevelGeneratorSettings::new)
      )
      .comapFlatMap(FlatLevelGeneratorSettings::validateHeight, Function.identity())
      .stable();
   private final Optional<HolderSet<StructureSet>> structureOverrides;
   private final List<FlatLayerInfo> layersInfo = Lists.newArrayList();
   private final Holder<Biome> biome;
   private final List<BlockState> layers;
   private boolean voidGen;
   private boolean decoration;
   private boolean addLakes;
   private final List<Holder<PlacedFeature>> lakes;

   public void setDecoration() {
      this.decoration = true;
   }

   public static FlatLevelGeneratorSettings getDefault(
      HolderGetter<Biome> arg0_m8ba7214459cd26fe, HolderGetter<StructureSet> arg1_m8ba7214459cd26fe, HolderGetter<PlacedFeature> arg2_m8ba7214459cd26fe
   ) {
      HolderSet<StructureSet> local3_1_m8ba7214459cd26fe = HolderSet.direct(
         arg1_m8ba7214459cd26fe.getOrThrow(BuiltinStructureSets.STRONGHOLDS), arg1_m8ba7214459cd26fe.getOrThrow(BuiltinStructureSets.VILLAGES)
      );
      FlatLevelGeneratorSettings local4_2_m8ba7214459cd26fe = new FlatLevelGeneratorSettings(
         Optional.of(local3_1_m8ba7214459cd26fe), getDefaultBiome(arg0_m8ba7214459cd26fe), createLakesList(arg2_m8ba7214459cd26fe)
      );
      local4_2_m8ba7214459cd26fe.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
      local4_2_m8ba7214459cd26fe.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
      local4_2_m8ba7214459cd26fe.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
      local4_2_m8ba7214459cd26fe.updateLayers();
      return local4_2_m8ba7214459cd26fe;
   }

   public Optional<HolderSet<StructureSet>> structureOverrides() {
      return this.structureOverrides;
   }

   public void setAddLakes() {
      this.addLakes = true;
   }

   public Holder<Biome> getBiome() {
      return this.biome;
   }

   private FlatLevelGeneratorSettings(
      Optional<HolderSet<StructureSet>> arg0_m8c6b945e53ad54c8,
      List<FlatLayerInfo> arg1_m8c6b945e53ad54c8,
      boolean arg2_m8c6b945e53ad54c8,
      boolean arg3_m8c6b945e53ad54c8,
      Optional<Holder<Biome>> arg4_m8c6b945e53ad54c8,
      Holder.Reference<Biome> arg5_m8c6b945e53ad54c8,
      Holder<PlacedFeature> arg6_m8c6b945e53ad54c8,
      Holder<PlacedFeature> arg7_m8c6b945e53ad54c8
   ) {
      this(arg0_m8c6b945e53ad54c8, getBiome(arg4_m8c6b945e53ad54c8, arg5_m8c6b945e53ad54c8), List.of(arg6_m8c6b945e53ad54c8, arg7_m8c6b945e53ad54c8));
      if (arg2_m8c6b945e53ad54c8) {
         this.setAddLakes();
      }

      if (arg3_m8c6b945e53ad54c8) {
         this.setDecoration();
      }

      this.layersInfo.addAll(arg1_m8c6b945e53ad54c8);
      this.updateLayers();
   }

   public List<BlockState> getLayers() {
      return this.layers;
   }

   private static Holder<Biome> getBiome(Optional<? extends Holder<Biome>> arg0_m32fe63a6c5a45f7e, Holder<Biome> arg1_m32fe63a6c5a45f7e) {
      if (arg0_m32fe63a6c5a45f7e.isEmpty()) {
         LOGGER.error("Unknown biome, defaulting to plains");
         return arg1_m32fe63a6c5a45f7e;
      } else {
         return (Holder<Biome>)arg0_m32fe63a6c5a45f7e.get();
      }
   }

   public FlatLevelGeneratorSettings withBiomeAndLayers(
      List<FlatLayerInfo> arg0_m31cc3be028797fba, Optional<HolderSet<StructureSet>> arg1_m31cc3be028797fba, Holder<Biome> arg2_m31cc3be028797fba
   ) {
      FlatLevelGeneratorSettings local4_1_m31cc3be028797fba = new FlatLevelGeneratorSettings(arg1_m31cc3be028797fba, arg2_m31cc3be028797fba, this.lakes);

      for (FlatLayerInfo local6_3_m31cc3be028797fba : arg0_m31cc3be028797fba) {
         local4_1_m31cc3be028797fba.layersInfo
            .add(new FlatLayerInfo(local6_3_m31cc3be028797fba.getHeight(), local6_3_m31cc3be028797fba.getBlockState().getBlock()));
         local4_1_m31cc3be028797fba.updateLayers();
      }

      if (this.decoration) {
         local4_1_m31cc3be028797fba.setDecoration();
      }

      if (this.addLakes) {
         local4_1_m31cc3be028797fba.setAddLakes();
      }

      return local4_1_m31cc3be028797fba;
   }

   public static Holder<Biome> getDefaultBiome(HolderGetter<Biome> arg0_m696678ad253c212c) {
      return arg0_m696678ad253c212c.getOrThrow(Biomes.PLAINS);
   }

   public static List<Holder<PlacedFeature>> createLakesList(HolderGetter<PlacedFeature> arg0_med52a1b89841104e) {
      return List.of(
         arg0_med52a1b89841104e.getOrThrow(MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND),
         arg0_med52a1b89841104e.getOrThrow(MiscOverworldPlacements.LAKE_LAVA_SURFACE)
      );
   }

   public BiomeGenerationSettings adjustGenerationSettings(Holder<Biome> arg0_m44c55743b6cc35e3) {
      if (!arg0_m44c55743b6cc35e3.equals(this.biome)) {
         return arg0_m44c55743b6cc35e3.value().getGenerationSettings();
      }

      BiomeGenerationSettings local2_2_m44c55743b6cc35e3 = this.getBiome().value().getGenerationSettings();
      BiomeGenerationSettings.PlainBuilder local3_3_m44c55743b6cc35e3 = new BiomeGenerationSettings.PlainBuilder();
      if (this.addLakes) {
         for (Holder<PlacedFeature> local5_5_m44c55743b6cc35e3 : this.lakes) {
            local3_3_m44c55743b6cc35e3.addFeature(GenerationStep.Decoration.LAKES, local5_5_m44c55743b6cc35e3);
         }
      }

      boolean local4_11_m44c55743b6cc35e3 = (!this.voidGen || arg0_m44c55743b6cc35e3.is(Biomes.THE_VOID)) && this.decoration;
      if (local4_11_m44c55743b6cc35e3) {
         List<HolderSet<PlacedFeature>> local5_12_m44c55743b6cc35e3 = local2_2_m44c55743b6cc35e3.features();

         for (int local6_13_m44c55743b6cc35e3 = 0; local6_13_m44c55743b6cc35e3 < local5_12_m44c55743b6cc35e3.size(); local6_13_m44c55743b6cc35e3++) {
            if (local6_13_m44c55743b6cc35e3 != GenerationStep.Decoration.UNDERGROUND_STRUCTURES.ordinal()
               && local6_13_m44c55743b6cc35e3 != GenerationStep.Decoration.SURFACE_STRUCTURES.ordinal()
               && (!this.addLakes || local6_13_m44c55743b6cc35e3 != GenerationStep.Decoration.LAKES.ordinal())) {
               for (Holder<PlacedFeature> local8_16_m44c55743b6cc35e3 : local5_12_m44c55743b6cc35e3.get(local6_13_m44c55743b6cc35e3)) {
                  local3_3_m44c55743b6cc35e3.addFeature(local6_13_m44c55743b6cc35e3, local8_16_m44c55743b6cc35e3);
               }
            }
         }
      }

      List<BlockState> local5_20_m44c55743b6cc35e3 = this.getLayers();

      for (int local6_21_m44c55743b6cc35e3 = 0; local6_21_m44c55743b6cc35e3 < local5_20_m44c55743b6cc35e3.size(); local6_21_m44c55743b6cc35e3++) {
         BlockState local7_22_m44c55743b6cc35e3 = local5_20_m44c55743b6cc35e3.get(local6_21_m44c55743b6cc35e3);
         if (!Heightmap.Types.MOTION_BLOCKING.isOpaque().test(local7_22_m44c55743b6cc35e3)) {
            local5_20_m44c55743b6cc35e3.set(local6_21_m44c55743b6cc35e3, null);
            local3_3_m44c55743b6cc35e3.addFeature(
               GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
               PlacementUtils.inlinePlaced(Feature.FILL_LAYER, new LayerConfiguration(local6_21_m44c55743b6cc35e3, local7_22_m44c55743b6cc35e3))
            );
         }
      }

      return local3_3_m44c55743b6cc35e3.build();
   }

   public void updateLayers() {
      this.layers.clear();

      for (FlatLayerInfo local2_2_mfcc8479ba0ef8135 : this.layersInfo) {
         for (int local3_3_mfcc8479ba0ef8135 = 0; local3_3_mfcc8479ba0ef8135 < local2_2_mfcc8479ba0ef8135.getHeight(); local3_3_mfcc8479ba0ef8135++) {
            this.layers.add(local2_2_mfcc8479ba0ef8135.getBlockState());
         }
      }

      this.voidGen = this.layers.stream().allMatch(arg0_me9561aa89ab8f950 -> arg0_me9561aa89ab8f950.is(Blocks.AIR));
   }

   private static DataResult<FlatLevelGeneratorSettings> validateHeight(FlatLevelGeneratorSettings arg0_m73893f7e5cd5f406) {
      int local1_1_m73893f7e5cd5f406 = arg0_m73893f7e5cd5f406.layersInfo.stream().mapToInt(FlatLayerInfo::getHeight).sum();
      return local1_1_m73893f7e5cd5f406 > DimensionType.Y_SIZE
         ? DataResult.error(() -> "Sum of layer heights is > " + DimensionType.Y_SIZE, arg0_m73893f7e5cd5f406)
         : DataResult.success(arg0_m73893f7e5cd5f406);
   }

   public List<FlatLayerInfo> getLayersInfo() {
      return this.layersInfo;
   }

   public FlatLevelGeneratorSettings(
      Optional<HolderSet<StructureSet>> arg0_ma894e20b2d2589a0, Holder<Biome> arg1_ma894e20b2d2589a0, List<Holder<PlacedFeature>> arg2_ma894e20b2d2589a0
   ) {
      this.structureOverrides = arg0_ma894e20b2d2589a0;
      this.biome = arg1_ma894e20b2d2589a0;
      this.layers = Lists.newArrayList();
      this.lakes = arg2_ma894e20b2d2589a0;
   }
}
