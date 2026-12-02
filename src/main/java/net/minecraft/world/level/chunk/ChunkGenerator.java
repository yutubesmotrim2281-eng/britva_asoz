package net.minecraft.world.level.chunk;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.commons.lang3.mutable.MutableBoolean;

public abstract class ChunkGenerator {
   public static final Codec<ChunkGenerator> CODEC = BuiltInRegistries.CHUNK_GENERATOR.byNameCodec().dispatchStable(ChunkGenerator::codec, Function.identity());
   protected final BiomeSource biomeSource;
   private final Supplier<List<FeatureSorter.StepFeatureData>> featuresPerStep;
   private final Function<Holder<Biome>, BiomeGenerationSettings> generationSettingsGetter;

   public int getFirstFreeHeight(
      int arg0_mc63cb98c1ff56515,
      int arg1_mc63cb98c1ff56515,
      Heightmap.Types arg2_mc63cb98c1ff56515,
      LevelHeightAccessor arg3_mc63cb98c1ff56515,
      RandomState arg4_mc63cb98c1ff56515
   ) {
      return this.getBaseHeight(arg0_mc63cb98c1ff56515, arg1_mc63cb98c1ff56515, arg2_mc63cb98c1ff56515, arg3_mc63cb98c1ff56515, arg4_mc63cb98c1ff56515);
   }

   public abstract CompletableFuture<ChunkAccess> fillFromNoise(Blender var1, RandomState var2, StructureManager var3, ChunkAccess var4);

   public abstract int getGenDepth();

   public void createReferences(WorldGenLevel arg0_mf801d7d432302acf, StructureManager arg1_mf801d7d432302acf, ChunkAccess arg2_mf801d7d432302acf) {
      int local4_1_mf801d7d432302acf = 8;
      ChunkPos local5_2_mf801d7d432302acf = arg2_mf801d7d432302acf.getPos();
      int local6_3_mf801d7d432302acf = local5_2_mf801d7d432302acf.x;
      int local7_4_mf801d7d432302acf = local5_2_mf801d7d432302acf.z;
      int local8_5_mf801d7d432302acf = local5_2_mf801d7d432302acf.getMinBlockX();
      int local9_6_mf801d7d432302acf = local5_2_mf801d7d432302acf.getMinBlockZ();
      SectionPos local10_7_mf801d7d432302acf = SectionPos.bottomOf(arg2_mf801d7d432302acf);

      for (int local11_8_mf801d7d432302acf = local6_3_mf801d7d432302acf - 8;
         local11_8_mf801d7d432302acf <= local6_3_mf801d7d432302acf + 8;
         local11_8_mf801d7d432302acf++
      ) {
         for (int local12_9_mf801d7d432302acf = local7_4_mf801d7d432302acf - 8;
            local12_9_mf801d7d432302acf <= local7_4_mf801d7d432302acf + 8;
            local12_9_mf801d7d432302acf++
         ) {
            long local13_10_mf801d7d432302acf = ChunkPos.asLong(local11_8_mf801d7d432302acf, local12_9_mf801d7d432302acf);

            for (StructureStart local16_12_mf801d7d432302acf : arg0_mf801d7d432302acf.getChunk(local11_8_mf801d7d432302acf, local12_9_mf801d7d432302acf)
               .getAllStarts()
               .values()) {
               try {
                  if (local16_12_mf801d7d432302acf.isValid()
                     && local16_12_mf801d7d432302acf.getBoundingBox()
                        .intersects(local8_5_mf801d7d432302acf, local9_6_mf801d7d432302acf, local8_5_mf801d7d432302acf + 15, local9_6_mf801d7d432302acf + 15)) {
                     arg1_mf801d7d432302acf.addReferenceForStructure(
                        local10_7_mf801d7d432302acf, local16_12_mf801d7d432302acf.getStructure(), local13_10_mf801d7d432302acf, arg2_mf801d7d432302acf
                     );
                     DebugPackets.sendStructurePacket(arg0_mf801d7d432302acf, local16_12_mf801d7d432302acf);
                  }
               } catch (Exception local17_15_mf801d7d432302acf) {
                  CrashReport local18_16_mf801d7d432302acf = CrashReport.forThrowable(local17_15_mf801d7d432302acf, "Generating structure reference");
                  CrashReportCategory local19_17_mf801d7d432302acf = local18_16_mf801d7d432302acf.addCategory("Structure");
                  Optional<? extends Registry<Structure>> local20_18_mf801d7d432302acf = arg0_mf801d7d432302acf.registryAccess().lookup(Registries.STRUCTURE);
                  local19_17_mf801d7d432302acf.setDetail(
                     "Id",
                     () -> local20_18_mf801d7d432302acf.<String>map(
                           arg1_m8176b8be5a271878 -> arg1_m8176b8be5a271878.getKey(local16_12_mf801d7d432302acf.getStructure()).toString()
                        )
                        .orElse("UNKNOWN")
                  );
                  local19_17_mf801d7d432302acf.setDetail(
                     "Name", () -> BuiltInRegistries.STRUCTURE_TYPE.getKey(local16_12_mf801d7d432302acf.getStructure().type()).toString()
                  );
                  local19_17_mf801d7d432302acf.setDetail("Class", () -> local16_12_mf801d7d432302acf.getStructure().getClass().getCanonicalName());
                  throw new ReportedException(local18_16_mf801d7d432302acf);
               }
            }
         }
      }
   }

   public int getFirstOccupiedHeight(
      int arg0_m747e51701fcd27ba,
      int arg1_m747e51701fcd27ba,
      Heightmap.Types arg2_m747e51701fcd27ba,
      LevelHeightAccessor arg3_m747e51701fcd27ba,
      RandomState arg4_m747e51701fcd27ba
   ) {
      return this.getBaseHeight(arg0_m747e51701fcd27ba, arg1_m747e51701fcd27ba, arg2_m747e51701fcd27ba, arg3_m747e51701fcd27ba, arg4_m747e51701fcd27ba) - 1;
   }

   public int getSpawnHeight(LevelHeightAccessor arg0_ma6cfda054f03ab4b) {
      return 64;
   }

   public abstract void applyCarvers(WorldGenRegion var1, long var2, RandomState var4, BiomeManager var5, StructureManager var6, ChunkAccess var7);

   public abstract int getMinY();

   @Nullable
   private static Pair<BlockPos, Holder<Structure>> getNearestGeneratedStructure(
      Set<Holder<Structure>> arg0_ma12e2505ecc9628d,
      LevelReader arg1_ma12e2505ecc9628d,
      StructureManager arg2_ma12e2505ecc9628d,
      int arg3_ma12e2505ecc9628d,
      int arg4_ma12e2505ecc9628d,
      int arg5_ma12e2505ecc9628d,
      boolean arg6_ma12e2505ecc9628d,
      long arg7_ma12e2505ecc9628d,
      RandomSpreadStructurePlacement arg8_ma12e2505ecc9628d
   ) {
      int local10_1_ma12e2505ecc9628d = arg8_ma12e2505ecc9628d.spacing();

      for (int local11_2_ma12e2505ecc9628d = -arg5_ma12e2505ecc9628d; local11_2_ma12e2505ecc9628d <= arg5_ma12e2505ecc9628d; local11_2_ma12e2505ecc9628d++) {
         boolean local12_6_ma12e2505ecc9628d = local11_2_ma12e2505ecc9628d == -arg5_ma12e2505ecc9628d || local11_2_ma12e2505ecc9628d == arg5_ma12e2505ecc9628d;

         for (int local13_7_ma12e2505ecc9628d = -arg5_ma12e2505ecc9628d; local13_7_ma12e2505ecc9628d <= arg5_ma12e2505ecc9628d; local13_7_ma12e2505ecc9628d++) {
            boolean local14_11_ma12e2505ecc9628d = local13_7_ma12e2505ecc9628d == -arg5_ma12e2505ecc9628d
               || local13_7_ma12e2505ecc9628d == arg5_ma12e2505ecc9628d;
            if (local12_6_ma12e2505ecc9628d || local14_11_ma12e2505ecc9628d) {
               int local15_13_ma12e2505ecc9628d = arg3_ma12e2505ecc9628d + local10_1_ma12e2505ecc9628d * local11_2_ma12e2505ecc9628d;
               int local16_14_ma12e2505ecc9628d = arg4_ma12e2505ecc9628d + local10_1_ma12e2505ecc9628d * local13_7_ma12e2505ecc9628d;
               ChunkPos local17_15_ma12e2505ecc9628d = arg8_ma12e2505ecc9628d.getPotentialStructureChunk(
                  arg7_ma12e2505ecc9628d, local15_13_ma12e2505ecc9628d, local16_14_ma12e2505ecc9628d
               );
               Pair<BlockPos, Holder<Structure>> local18_16_ma12e2505ecc9628d = getStructureGeneratingAt(
                  arg0_ma12e2505ecc9628d,
                  arg1_ma12e2505ecc9628d,
                  arg2_ma12e2505ecc9628d,
                  arg6_ma12e2505ecc9628d,
                  arg8_ma12e2505ecc9628d,
                  local17_15_ma12e2505ecc9628d
               );
               if (local18_16_ma12e2505ecc9628d != null) {
                  return local18_16_ma12e2505ecc9628d;
               }
            }
         }
      }

      return null;
   }

   @Nullable
   public Pair<BlockPos, Holder<Structure>> findNearestMapStructure(
      ServerLevel arg0_m0a74ee6bd828a965,
      HolderSet<Structure> arg1_m0a74ee6bd828a965,
      BlockPos arg2_m0a74ee6bd828a965,
      int arg3_m0a74ee6bd828a965,
      boolean arg4_m0a74ee6bd828a965
   ) {
      ChunkGeneratorStructureState local6_1_m0a74ee6bd828a965 = arg0_m0a74ee6bd828a965.getChunkSource().getGeneratorState();
      Map<StructurePlacement, Set<Holder<Structure>>> local7_2_m0a74ee6bd828a965 = new Object2ObjectArrayMap<>();

      for (Holder<Structure> local9_4_m0a74ee6bd828a965 : arg1_m0a74ee6bd828a965) {
         for (StructurePlacement local11_6_m0a74ee6bd828a965 : local6_1_m0a74ee6bd828a965.getPlacementsForStructure(local9_4_m0a74ee6bd828a965)) {
            local7_2_m0a74ee6bd828a965.computeIfAbsent(local11_6_m0a74ee6bd828a965, arg0_m855a0b83acd0af8d -> new ObjectArraySet<>())
               .add(local9_4_m0a74ee6bd828a965);
         }
      }

      if (local7_2_m0a74ee6bd828a965.isEmpty()) {
         return null;
      }

      Pair<BlockPos, Holder<Structure>> local8_11_m0a74ee6bd828a965 = null;
      double local9_12_m0a74ee6bd828a965 = Double.MAX_VALUE;
      StructureManager local11_13_m0a74ee6bd828a965 = arg0_m0a74ee6bd828a965.structureManager();
      List<Entry<StructurePlacement, Set<Holder<Structure>>>> local12_14_m0a74ee6bd828a965 = new ArrayList<>(local7_2_m0a74ee6bd828a965.size());

      for (Entry<StructurePlacement, Set<Holder<Structure>>> local14_16_m0a74ee6bd828a965 : local7_2_m0a74ee6bd828a965.entrySet()) {
         StructurePlacement local15_17_m0a74ee6bd828a965 = local14_16_m0a74ee6bd828a965.getKey();
         if (local15_17_m0a74ee6bd828a965 instanceof ConcentricRingsStructurePlacement local16_18_m0a74ee6bd828a965) {
            Pair<BlockPos, Holder<Structure>> local17_19_m0a74ee6bd828a965 = this.getNearestGeneratedStructure(
               local14_16_m0a74ee6bd828a965.getValue(),
               arg0_m0a74ee6bd828a965,
               local11_13_m0a74ee6bd828a965,
               arg2_m0a74ee6bd828a965,
               arg4_m0a74ee6bd828a965,
               local16_18_m0a74ee6bd828a965
            );
            if (local17_19_m0a74ee6bd828a965 != null) {
               BlockPos local18_20_m0a74ee6bd828a965 = local17_19_m0a74ee6bd828a965.getFirst();
               double local19_21_m0a74ee6bd828a965 = arg2_m0a74ee6bd828a965.distSqr(local18_20_m0a74ee6bd828a965);
               if (local19_21_m0a74ee6bd828a965 < local9_12_m0a74ee6bd828a965) {
                  local9_12_m0a74ee6bd828a965 = local19_21_m0a74ee6bd828a965;
                  local8_11_m0a74ee6bd828a965 = local17_19_m0a74ee6bd828a965;
               }
            }
         } else if (local15_17_m0a74ee6bd828a965 instanceof RandomSpreadStructurePlacement) {
            local12_14_m0a74ee6bd828a965.add(local14_16_m0a74ee6bd828a965);
         }
      }

      if (!local12_14_m0a74ee6bd828a965.isEmpty()) {
         int local13_26_m0a74ee6bd828a965 = SectionPos.blockToSectionCoord(arg2_m0a74ee6bd828a965.getX());
         int local14_27_m0a74ee6bd828a965 = SectionPos.blockToSectionCoord(arg2_m0a74ee6bd828a965.getZ());

         for (int local15_28_m0a74ee6bd828a965 = 0; local15_28_m0a74ee6bd828a965 <= arg3_m0a74ee6bd828a965; local15_28_m0a74ee6bd828a965++) {
            boolean local16_29_m0a74ee6bd828a965 = false;

            for (Entry<StructurePlacement, Set<Holder<Structure>>> local18_31_m0a74ee6bd828a965 : local12_14_m0a74ee6bd828a965) {
               RandomSpreadStructurePlacement local19_32_m0a74ee6bd828a965 = (RandomSpreadStructurePlacement)local18_31_m0a74ee6bd828a965.getKey();
               Pair<BlockPos, Holder<Structure>> local20_33_m0a74ee6bd828a965 = getNearestGeneratedStructure(
                  local18_31_m0a74ee6bd828a965.getValue(),
                  arg0_m0a74ee6bd828a965,
                  local11_13_m0a74ee6bd828a965,
                  local13_26_m0a74ee6bd828a965,
                  local14_27_m0a74ee6bd828a965,
                  local15_28_m0a74ee6bd828a965,
                  arg4_m0a74ee6bd828a965,
                  local6_1_m0a74ee6bd828a965.getLevelSeed(),
                  local19_32_m0a74ee6bd828a965
               );
               if (local20_33_m0a74ee6bd828a965 != null) {
                  local16_29_m0a74ee6bd828a965 = true;
                  double local21_34_m0a74ee6bd828a965 = arg2_m0a74ee6bd828a965.distSqr(local20_33_m0a74ee6bd828a965.getFirst());
                  if (local21_34_m0a74ee6bd828a965 < local9_12_m0a74ee6bd828a965) {
                     local9_12_m0a74ee6bd828a965 = local21_34_m0a74ee6bd828a965;
                     local8_11_m0a74ee6bd828a965 = local20_33_m0a74ee6bd828a965;
                  }
               }
            }

            if (local16_29_m0a74ee6bd828a965) {
               return local8_11_m0a74ee6bd828a965;
            }
         }
      }

      return local8_11_m0a74ee6bd828a965;
   }

   public ChunkGenerator(BiomeSource arg0_mdd534af2eabc97bd) {
      this(arg0_mdd534af2eabc97bd, arg0_mefb347aaf3e67006 -> arg0_mefb347aaf3e67006.value().getGenerationSettings());
   }

   public void createStructures(
      RegistryAccess arg0_m103bb13735525b24,
      ChunkGeneratorStructureState arg1_m103bb13735525b24,
      StructureManager arg2_m103bb13735525b24,
      ChunkAccess arg3_m103bb13735525b24,
      StructureTemplateManager arg4_m103bb13735525b24,
      ResourceKey<Level> arg5_m103bb13735525b24
   ) {
      ChunkPos local7_1_m103bb13735525b24 = arg3_m103bb13735525b24.getPos();
      SectionPos local8_2_m103bb13735525b24 = SectionPos.bottomOf(arg3_m103bb13735525b24);
      RandomState local9_3_m103bb13735525b24 = arg1_m103bb13735525b24.randomState();
      arg1_m103bb13735525b24.possibleStructureSets()
         .forEach(
            arg9_mb17c2ebe8d1d1c0d -> {
               StructurePlacement local11_1_mb17c2ebe8d1d1c0d = arg9_mb17c2ebe8d1d1c0d.value().placement();
               List<StructureSet.StructureSelectionEntry> local12_2_mb17c2ebe8d1d1c0d = arg9_mb17c2ebe8d1d1c0d.value().structures();

               for (StructureSet.StructureSelectionEntry local14_4_mb17c2ebe8d1d1c0d : local12_2_mb17c2ebe8d1d1c0d) {
                  StructureStart local15_5_mb17c2ebe8d1d1c0d = arg2_m103bb13735525b24.getStartForStructure(
                     local8_2_m103bb13735525b24, local14_4_mb17c2ebe8d1d1c0d.structure().value(), arg3_m103bb13735525b24
                  );
                  if (local15_5_mb17c2ebe8d1d1c0d != null && local15_5_mb17c2ebe8d1d1c0d.isValid()) {
                     return;
                  }
               }

               if (local11_1_mb17c2ebe8d1d1c0d.isStructureChunk(arg1_m103bb13735525b24, local7_1_m103bb13735525b24.x, local7_1_m103bb13735525b24.z)) {
                  if (local12_2_mb17c2ebe8d1d1c0d.size() == 1) {
                     this.tryGenerateStructure(
                        local12_2_mb17c2ebe8d1d1c0d.get(0),
                        arg2_m103bb13735525b24,
                        arg0_m103bb13735525b24,
                        local9_3_m103bb13735525b24,
                        arg4_m103bb13735525b24,
                        arg1_m103bb13735525b24.getLevelSeed(),
                        arg3_m103bb13735525b24,
                        local7_1_m103bb13735525b24,
                        local8_2_m103bb13735525b24,
                        arg5_m103bb13735525b24
                     );
                  } else {
                     ArrayList<StructureSet.StructureSelectionEntry> local13_9_mb17c2ebe8d1d1c0d = new ArrayList<>(local12_2_mb17c2ebe8d1d1c0d.size());
                     local13_9_mb17c2ebe8d1d1c0d.addAll(local12_2_mb17c2ebe8d1d1c0d);
                     WorldgenRandom local14_10_mb17c2ebe8d1d1c0d = new WorldgenRandom(new LegacyRandomSource(0L));
                     local14_10_mb17c2ebe8d1d1c0d.setLargeFeatureSeed(
                        arg1_m103bb13735525b24.getLevelSeed(), local7_1_m103bb13735525b24.x, local7_1_m103bb13735525b24.z
                     );
                     int local15_11_mb17c2ebe8d1d1c0d = 0;

                     for (StructureSet.StructureSelectionEntry local17_13_mb17c2ebe8d1d1c0d : local13_9_mb17c2ebe8d1d1c0d) {
                        local15_11_mb17c2ebe8d1d1c0d += local17_13_mb17c2ebe8d1d1c0d.weight();
                     }

                     while (!local13_9_mb17c2ebe8d1d1c0d.isEmpty()) {
                        int local16_16_mb17c2ebe8d1d1c0d = local14_10_mb17c2ebe8d1d1c0d.nextInt(local15_11_mb17c2ebe8d1d1c0d);
                        int local17_17_mb17c2ebe8d1d1c0d = 0;

                        for (StructureSet.StructureSelectionEntry local19_19_mb17c2ebe8d1d1c0d : local13_9_mb17c2ebe8d1d1c0d) {
                           local16_16_mb17c2ebe8d1d1c0d -= local19_19_mb17c2ebe8d1d1c0d.weight();
                           if (local16_16_mb17c2ebe8d1d1c0d < 0) {
                              break;
                           }

                           local17_17_mb17c2ebe8d1d1c0d++;
                        }

                        StructureSet.StructureSelectionEntry local18_23_mb17c2ebe8d1d1c0d = local13_9_mb17c2ebe8d1d1c0d.get(local17_17_mb17c2ebe8d1d1c0d);
                        if (this.tryGenerateStructure(
                           local18_23_mb17c2ebe8d1d1c0d,
                           arg2_m103bb13735525b24,
                           arg0_m103bb13735525b24,
                           local9_3_m103bb13735525b24,
                           arg4_m103bb13735525b24,
                           arg1_m103bb13735525b24.getLevelSeed(),
                           arg3_m103bb13735525b24,
                           local7_1_m103bb13735525b24,
                           local8_2_m103bb13735525b24,
                           arg5_m103bb13735525b24
                        )) {
                           return;
                        }

                        local13_9_mb17c2ebe8d1d1c0d.remove(local17_17_mb17c2ebe8d1d1c0d);
                        local15_11_mb17c2ebe8d1d1c0d -= local18_23_mb17c2ebe8d1d1c0d.weight();
                     }
                  }
               }
            }
         );
   }

   public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(
      Holder<Biome> arg0_m375b97da70b1135d, StructureManager arg1_m375b97da70b1135d, MobCategory arg2_m375b97da70b1135d, BlockPos arg3_m375b97da70b1135d
   ) {
      Map<Structure, LongSet> local5_1_m375b97da70b1135d = arg1_m375b97da70b1135d.getAllStructuresAt(arg3_m375b97da70b1135d);

      for (Entry<Structure, LongSet> local7_3_m375b97da70b1135d : local5_1_m375b97da70b1135d.entrySet()) {
         Structure local8_4_m375b97da70b1135d = local7_3_m375b97da70b1135d.getKey();
         StructureSpawnOverride local9_5_m375b97da70b1135d = local8_4_m375b97da70b1135d.spawnOverrides().get(arg2_m375b97da70b1135d);
         if (local9_5_m375b97da70b1135d != null) {
            MutableBoolean local10_6_m375b97da70b1135d = new MutableBoolean(false);
            Predicate<StructureStart> local11_9_m375b97da70b1135d = local9_5_m375b97da70b1135d.boundingBox() == StructureSpawnOverride.BoundingBoxType.PIECE
               ? arg2_m2d3d7588ddf3ee73 -> arg1_m375b97da70b1135d.structureHasPieceAt(arg3_m375b97da70b1135d, arg2_m2d3d7588ddf3ee73)
               : arg1_mad932645062fe5ff -> arg1_mad932645062fe5ff.getBoundingBox().isInside(arg3_m375b97da70b1135d);
            arg1_m375b97da70b1135d.fillStartsForStructure(local8_4_m375b97da70b1135d, local7_3_m375b97da70b1135d.getValue(), arg2_m89f8a277ec1f2a16 -> {
               if (local10_6_m375b97da70b1135d.isFalse() && local11_9_m375b97da70b1135d.test(arg2_m89f8a277ec1f2a16)) {
                  local10_6_m375b97da70b1135d.setTrue();
               }
            });
            if (local10_6_m375b97da70b1135d.isTrue()) {
               return local9_5_m375b97da70b1135d.spawns();
            }
         }
      }

      return arg0_m375b97da70b1135d.value().getMobSettings().getMobs(arg2_m375b97da70b1135d);
   }

   private boolean tryGenerateStructure(
      StructureSet.StructureSelectionEntry arg0_m713a3ec01dc11f96,
      StructureManager arg1_m713a3ec01dc11f96,
      RegistryAccess arg2_m713a3ec01dc11f96,
      RandomState arg3_m713a3ec01dc11f96,
      StructureTemplateManager arg4_m713a3ec01dc11f96,
      long arg5_m713a3ec01dc11f96,
      ChunkAccess arg6_m713a3ec01dc11f96,
      ChunkPos arg7_m713a3ec01dc11f96,
      SectionPos arg8_m713a3ec01dc11f96,
      ResourceKey<Level> arg9_m713a3ec01dc11f96
   ) {
      Structure local12_1_m713a3ec01dc11f96 = arg0_m713a3ec01dc11f96.structure().value();
      int local13_2_m713a3ec01dc11f96 = fetchReferences(arg1_m713a3ec01dc11f96, arg6_m713a3ec01dc11f96, arg8_m713a3ec01dc11f96, local12_1_m713a3ec01dc11f96);
      HolderSet<Biome> local14_3_m713a3ec01dc11f96 = local12_1_m713a3ec01dc11f96.biomes();
      Predicate<Holder<Biome>> local15_4_m713a3ec01dc11f96 = local14_3_m713a3ec01dc11f96::contains;
      StructureStart local16_5_m713a3ec01dc11f96 = local12_1_m713a3ec01dc11f96.generate(
         arg0_m713a3ec01dc11f96.structure(),
         arg9_m713a3ec01dc11f96,
         arg2_m713a3ec01dc11f96,
         this,
         this.biomeSource,
         arg3_m713a3ec01dc11f96,
         arg4_m713a3ec01dc11f96,
         arg5_m713a3ec01dc11f96,
         arg7_m713a3ec01dc11f96,
         local13_2_m713a3ec01dc11f96,
         arg6_m713a3ec01dc11f96,
         local15_4_m713a3ec01dc11f96
      );
      if (local16_5_m713a3ec01dc11f96.isValid()) {
         arg1_m713a3ec01dc11f96.setStartForStructure(arg8_m713a3ec01dc11f96, local12_1_m713a3ec01dc11f96, local16_5_m713a3ec01dc11f96, arg6_m713a3ec01dc11f96);
         return true;
      } else {
         return false;
      }
   }

   public abstract void spawnOriginalMobs(WorldGenRegion var1);

   public abstract void addDebugScreenInfo(List<String> var1, RandomState var2, BlockPos var3);

   public BiomeSource getBiomeSource() {
      return this.biomeSource;
   }

   public CompletableFuture<ChunkAccess> createBiomes(
      RandomState arg0_m3096cf5e6457479d, Blender arg1_m3096cf5e6457479d, StructureManager arg2_m3096cf5e6457479d, ChunkAccess arg3_m3096cf5e6457479d
   ) {
      return CompletableFuture.supplyAsync(() -> {
         arg3_m3096cf5e6457479d.fillBiomesFromNoise(this.biomeSource, arg0_m3096cf5e6457479d.sampler());
         return arg3_m3096cf5e6457479d;
      }, Util.backgroundExecutor().forName("init_biomes"));
   }

   public ChunkGenerator(BiomeSource arg0_m89c2977e4f2a0dfd, Function<Holder<Biome>, BiomeGenerationSettings> arg1_m89c2977e4f2a0dfd) {
      this.biomeSource = arg0_m89c2977e4f2a0dfd;
      this.generationSettingsGetter = arg1_m89c2977e4f2a0dfd;
      this.featuresPerStep = Suppliers.memoize(
         () -> FeatureSorter.buildFeaturesPerStep(
            List.copyOf(arg0_m89c2977e4f2a0dfd.possibleBiomes()),
            arg1_mf07e6330c6bba83f -> arg1_m89c2977e4f2a0dfd.apply(arg1_mf07e6330c6bba83f).features(),
            true
         )
      );
   }

   public void validate() {
      this.featuresPerStep.get();
   }

   private static int fetchReferences(
      StructureManager arg0_m10db9b288f6893c0, ChunkAccess arg1_m10db9b288f6893c0, SectionPos arg2_m10db9b288f6893c0, Structure arg3_m10db9b288f6893c0
   ) {
      StructureStart local4_1_m10db9b288f6893c0 = arg0_m10db9b288f6893c0.getStartForStructure(
         arg2_m10db9b288f6893c0, arg3_m10db9b288f6893c0, arg1_m10db9b288f6893c0
      );
      return local4_1_m10db9b288f6893c0 != null ? local4_1_m10db9b288f6893c0.getReferences() : 0;
   }

   private static boolean tryAddReference(StructureManager arg0_m2ec8ce7d5eeac489, StructureStart arg1_m2ec8ce7d5eeac489) {
      if (arg1_m2ec8ce7d5eeac489.canBeReferenced()) {
         arg0_m2ec8ce7d5eeac489.addReference(arg1_m2ec8ce7d5eeac489);
         return true;
      } else {
         return false;
      }
   }

   public Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> getTypeNameForDataFixer() {
      return BuiltInRegistries.CHUNK_GENERATOR.getResourceKey(this.codec());
   }

   public abstract NoiseColumn getBaseColumn(int var1, int var2, LevelHeightAccessor var3, RandomState var4);

   protected abstract MapCodec<? extends ChunkGenerator> codec();

   public ChunkGeneratorStructureState createState(
      HolderLookup<StructureSet> arg0_mb4d5b2eea26be125, RandomState arg1_mb4d5b2eea26be125, long arg2_mb4d5b2eea26be125
   ) {
      return ChunkGeneratorStructureState.createForNormal(arg1_mb4d5b2eea26be125, arg2_mb4d5b2eea26be125, this.biomeSource, arg0_mb4d5b2eea26be125);
   }

   public abstract int getBaseHeight(int var1, int var2, Heightmap.Types var3, LevelHeightAccessor var4, RandomState var5);

   private static BoundingBox getWritableArea(ChunkAccess arg0_me469bf8765229780) {
      ChunkPos local1_1_me469bf8765229780 = arg0_me469bf8765229780.getPos();
      int local2_2_me469bf8765229780 = local1_1_me469bf8765229780.getMinBlockX();
      int local3_3_me469bf8765229780 = local1_1_me469bf8765229780.getMinBlockZ();
      LevelHeightAccessor local4_4_me469bf8765229780 = arg0_me469bf8765229780.getHeightAccessorForGeneration();
      int local5_5_me469bf8765229780 = local4_4_me469bf8765229780.getMinY() + 1;
      int local6_6_me469bf8765229780 = local4_4_me469bf8765229780.getMaxY();
      return new BoundingBox(
         local2_2_me469bf8765229780,
         local5_5_me469bf8765229780,
         local3_3_me469bf8765229780,
         local2_2_me469bf8765229780 + 15,
         local6_6_me469bf8765229780,
         local3_3_me469bf8765229780 + 15
      );
   }

   public abstract void buildSurface(WorldGenRegion var1, StructureManager var2, RandomState var3, ChunkAccess var4);

   public void applyBiomeDecoration(WorldGenLevel arg0_md7133c6570026f65, ChunkAccess arg1_md7133c6570026f65, StructureManager arg2_md7133c6570026f65) {
      ChunkPos local4_1_md7133c6570026f65 = arg1_md7133c6570026f65.getPos();
      if (!SharedConstants.debugVoidTerrain(local4_1_md7133c6570026f65)) {
         SectionPos local5_2_md7133c6570026f65 = SectionPos.of(local4_1_md7133c6570026f65, arg0_md7133c6570026f65.getMinSectionY());
         BlockPos local6_3_md7133c6570026f65 = local5_2_md7133c6570026f65.origin();
         Registry<Structure> local7_4_md7133c6570026f65 = arg0_md7133c6570026f65.registryAccess().lookupOrThrow(Registries.STRUCTURE);
         Map<Integer, List<Structure>> local8_5_md7133c6570026f65 = local7_4_md7133c6570026f65.stream()
            .collect(Collectors.groupingBy(arg0_m4e469ff6cce48375 -> arg0_m4e469ff6cce48375.step().ordinal()));
         List<FeatureSorter.StepFeatureData> local9_6_md7133c6570026f65 = this.featuresPerStep.get();
         WorldgenRandom local10_7_md7133c6570026f65 = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
         long local11_8_md7133c6570026f65 = local10_7_md7133c6570026f65.setDecorationSeed(
            arg0_md7133c6570026f65.getSeed(), local6_3_md7133c6570026f65.getX(), local6_3_md7133c6570026f65.getZ()
         );
         Set<Holder<Biome>> local13_9_md7133c6570026f65 = new ObjectArraySet<>();
         ChunkPos.rangeClosed(local5_2_md7133c6570026f65.chunk(), 1).forEach(arg2_mba47d4b2c706ddc4 -> {
            ChunkAccess local3_1_mba47d4b2c706ddc4 = arg0_md7133c6570026f65.getChunk(arg2_mba47d4b2c706ddc4.x, arg2_mba47d4b2c706ddc4.z);

            for (LevelChunkSection local7_3_mba47d4b2c706ddc4 : local3_1_mba47d4b2c706ddc4.getSections()) {
               local7_3_mba47d4b2c706ddc4.getBiomes().getAll(local13_9_md7133c6570026f65::add);
            }
         });
         local13_9_md7133c6570026f65.retainAll(this.biomeSource.possibleBiomes());
         int local14_10_md7133c6570026f65 = local9_6_md7133c6570026f65.size();

         try {
            Registry<PlacedFeature> local15_11_md7133c6570026f65 = arg0_md7133c6570026f65.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
            int local16_12_md7133c6570026f65 = Math.max(GenerationStep.Decoration.values().length, local14_10_md7133c6570026f65);

            for (int local17_13_md7133c6570026f65 = 0; local17_13_md7133c6570026f65 < local16_12_md7133c6570026f65; local17_13_md7133c6570026f65++) {
               int local18_14_md7133c6570026f65 = 0;
               if (arg2_md7133c6570026f65.shouldGenerateStructures()) {
                  for (Structure local20_16_md7133c6570026f65 : local8_5_md7133c6570026f65.getOrDefault(local17_13_md7133c6570026f65, Collections.emptyList())) {
                     local10_7_md7133c6570026f65.setFeatureSeed(local11_8_md7133c6570026f65, local18_14_md7133c6570026f65, local17_13_md7133c6570026f65);
                     Supplier<String> local21_17_md7133c6570026f65 = () -> local7_4_md7133c6570026f65.getResourceKey(local20_16_md7133c6570026f65)
                        .map(Object::toString)
                        .orElseGet(local20_16_md7133c6570026f65::toString);

                     try {
                        arg0_md7133c6570026f65.setCurrentlyGenerating(local21_17_md7133c6570026f65);
                        arg2_md7133c6570026f65.startsForStructure(local5_2_md7133c6570026f65, local20_16_md7133c6570026f65)
                           .forEach(
                              arg5_m3965ea7352c3dfda -> arg5_m3965ea7352c3dfda.placeInChunk(
                                 arg0_md7133c6570026f65,
                                 arg2_md7133c6570026f65,
                                 this,
                                 local10_7_md7133c6570026f65,
                                 getWritableArea(arg1_md7133c6570026f65),
                                 local4_1_md7133c6570026f65
                              )
                           );
                     } catch (Exception local22_20_md7133c6570026f65) {
                        CrashReport local23_21_md7133c6570026f65 = CrashReport.forThrowable(local22_20_md7133c6570026f65, "Feature placement");
                        local23_21_md7133c6570026f65.addCategory("Feature").setDetail("Description", local21_17_md7133c6570026f65::get);
                        throw new ReportedException(local23_21_md7133c6570026f65);
                     }

                     local18_14_md7133c6570026f65++;
                  }
               }

               if (local17_13_md7133c6570026f65 < local14_10_md7133c6570026f65) {
                  IntSet local19_25_md7133c6570026f65 = new IntArraySet();

                  for (Holder<Biome> local21_27_md7133c6570026f65 : local13_9_md7133c6570026f65) {
                     List<HolderSet<PlacedFeature>> local22_28_md7133c6570026f65 = this.generationSettingsGetter.apply(local21_27_md7133c6570026f65).features();
                     if (local17_13_md7133c6570026f65 < local22_28_md7133c6570026f65.size()) {
                        HolderSet<PlacedFeature> local23_29_md7133c6570026f65 = local22_28_md7133c6570026f65.get(local17_13_md7133c6570026f65);
                        FeatureSorter.StepFeatureData local24_30_md7133c6570026f65 = local9_6_md7133c6570026f65.get(local17_13_md7133c6570026f65);
                        local23_29_md7133c6570026f65.stream()
                           .map(Holder::value)
                           .forEach(
                              arg2_m04754586c9de85fa -> local19_25_md7133c6570026f65.add(
                                 local24_30_md7133c6570026f65.indexMapping().applyAsInt(arg2_m04754586c9de85fa)
                              )
                           );
                     }
                  }

                  int local20_33_md7133c6570026f65 = local19_25_md7133c6570026f65.size();
                  int[] local21_34_md7133c6570026f65 = local19_25_md7133c6570026f65.toIntArray();
                  Arrays.sort(local21_34_md7133c6570026f65);
                  FeatureSorter.StepFeatureData local22_35_md7133c6570026f65 = local9_6_md7133c6570026f65.get(local17_13_md7133c6570026f65);

                  for (int local23_36_md7133c6570026f65 = 0; local23_36_md7133c6570026f65 < local20_33_md7133c6570026f65; local23_36_md7133c6570026f65++) {
                     int local24_37_md7133c6570026f65 = local21_34_md7133c6570026f65[local23_36_md7133c6570026f65];
                     PlacedFeature local25_38_md7133c6570026f65 = local22_35_md7133c6570026f65.features().get(local24_37_md7133c6570026f65);
                     Supplier<String> local26_39_md7133c6570026f65 = () -> local15_11_md7133c6570026f65.getResourceKey(local25_38_md7133c6570026f65)
                        .map(Object::toString)
                        .orElseGet(local25_38_md7133c6570026f65::toString);
                     local10_7_md7133c6570026f65.setFeatureSeed(local11_8_md7133c6570026f65, local24_37_md7133c6570026f65, local17_13_md7133c6570026f65);

                     try {
                        arg0_md7133c6570026f65.setCurrentlyGenerating(local26_39_md7133c6570026f65);
                        local25_38_md7133c6570026f65.placeWithBiomeCheck(arg0_md7133c6570026f65, this, local10_7_md7133c6570026f65, local6_3_md7133c6570026f65);
                     } catch (Exception local27_43_md7133c6570026f65) {
                        CrashReport local28_44_md7133c6570026f65 = CrashReport.forThrowable(local27_43_md7133c6570026f65, "Feature placement");
                        local28_44_md7133c6570026f65.addCategory("Feature").setDetail("Description", local26_39_md7133c6570026f65::get);
                        throw new ReportedException(local28_44_md7133c6570026f65);
                     }
                  }
               }
            }

            arg0_md7133c6570026f65.setCurrentlyGenerating(null);
         } catch (Exception local15_50_md7133c6570026f65) {
            CrashReport local16_51_md7133c6570026f65 = CrashReport.forThrowable(local15_50_md7133c6570026f65, "Biome decoration");
            local16_51_md7133c6570026f65.addCategory("Generation")
               .setDetail("CenterX", local4_1_md7133c6570026f65.x)
               .setDetail("CenterZ", local4_1_md7133c6570026f65.z)
               .setDetail("Decoration Seed", local11_8_md7133c6570026f65);
            throw new ReportedException(local16_51_md7133c6570026f65);
         }
      }
   }

   @Deprecated
   public BiomeGenerationSettings getBiomeGenerationSettings(Holder<Biome> arg0_m45a5f2b04d1cb895) {
      return this.generationSettingsGetter.apply(arg0_m45a5f2b04d1cb895);
   }

   @Nullable
   private Pair<BlockPos, Holder<Structure>> getNearestGeneratedStructure(
      Set<Holder<Structure>> arg0_m3853ce309ed1d96b,
      ServerLevel arg1_m3853ce309ed1d96b,
      StructureManager arg2_m3853ce309ed1d96b,
      BlockPos arg3_m3853ce309ed1d96b,
      boolean arg4_m3853ce309ed1d96b,
      ConcentricRingsStructurePlacement arg5_m3853ce309ed1d96b
   ) {
      List<ChunkPos> local7_1_m3853ce309ed1d96b = arg1_m3853ce309ed1d96b.getChunkSource().getGeneratorState().getRingPositionsFor(arg5_m3853ce309ed1d96b);
      if (local7_1_m3853ce309ed1d96b == null) {
         throw new IllegalStateException("Somehow tried to find structures for a placement that doesn't exist");
      }

      Pair<BlockPos, Holder<Structure>> local8_3_m3853ce309ed1d96b = null;
      double local9_4_m3853ce309ed1d96b = Double.MAX_VALUE;
      BlockPos.MutableBlockPos local11_5_m3853ce309ed1d96b = new BlockPos.MutableBlockPos();

      for (ChunkPos local13_7_m3853ce309ed1d96b : local7_1_m3853ce309ed1d96b) {
         local11_5_m3853ce309ed1d96b.set(
            SectionPos.sectionToBlockCoord(local13_7_m3853ce309ed1d96b.x, 8), 32, SectionPos.sectionToBlockCoord(local13_7_m3853ce309ed1d96b.z, 8)
         );
         double local14_8_m3853ce309ed1d96b = local11_5_m3853ce309ed1d96b.distSqr(arg3_m3853ce309ed1d96b);
         boolean local16_12_m3853ce309ed1d96b = local8_3_m3853ce309ed1d96b == null || local14_8_m3853ce309ed1d96b < local9_4_m3853ce309ed1d96b;
         if (local16_12_m3853ce309ed1d96b) {
            Pair<BlockPos, Holder<Structure>> local17_13_m3853ce309ed1d96b = getStructureGeneratingAt(
               arg0_m3853ce309ed1d96b,
               arg1_m3853ce309ed1d96b,
               arg2_m3853ce309ed1d96b,
               arg4_m3853ce309ed1d96b,
               arg5_m3853ce309ed1d96b,
               local13_7_m3853ce309ed1d96b
            );
            if (local17_13_m3853ce309ed1d96b != null) {
               local8_3_m3853ce309ed1d96b = local17_13_m3853ce309ed1d96b;
               local9_4_m3853ce309ed1d96b = local14_8_m3853ce309ed1d96b;
            }
         }
      }

      return local8_3_m3853ce309ed1d96b;
   }

   @Nullable
   private static Pair<BlockPos, Holder<Structure>> getStructureGeneratingAt(
      Set<Holder<Structure>> arg0_m37453ce8b75da79c,
      LevelReader arg1_m37453ce8b75da79c,
      StructureManager arg2_m37453ce8b75da79c,
      boolean arg3_m37453ce8b75da79c,
      StructurePlacement arg4_m37453ce8b75da79c,
      ChunkPos arg5_m37453ce8b75da79c
   ) {
      for (Holder<Structure> local7_2_m37453ce8b75da79c : arg0_m37453ce8b75da79c) {
         StructureCheckResult local8_3_m37453ce8b75da79c = arg2_m37453ce8b75da79c.checkStructurePresence(
            arg5_m37453ce8b75da79c, local7_2_m37453ce8b75da79c.value(), arg4_m37453ce8b75da79c, arg3_m37453ce8b75da79c
         );
         if (local8_3_m37453ce8b75da79c != StructureCheckResult.START_NOT_PRESENT) {
            if (!arg3_m37453ce8b75da79c && local8_3_m37453ce8b75da79c == StructureCheckResult.START_PRESENT) {
               return Pair.of(arg4_m37453ce8b75da79c.getLocatePos(arg5_m37453ce8b75da79c), local7_2_m37453ce8b75da79c);
            }

            ChunkAccess local9_5_m37453ce8b75da79c = arg1_m37453ce8b75da79c.getChunk(
               arg5_m37453ce8b75da79c.x, arg5_m37453ce8b75da79c.z, ChunkStatus.STRUCTURE_STARTS
            );
            StructureStart local10_6_m37453ce8b75da79c = arg2_m37453ce8b75da79c.getStartForStructure(
               SectionPos.bottomOf(local9_5_m37453ce8b75da79c), local7_2_m37453ce8b75da79c.value(), local9_5_m37453ce8b75da79c
            );
            if (local10_6_m37453ce8b75da79c != null
               && local10_6_m37453ce8b75da79c.isValid()
               && (!arg3_m37453ce8b75da79c || tryAddReference(arg2_m37453ce8b75da79c, local10_6_m37453ce8b75da79c))) {
               return Pair.of(arg4_m37453ce8b75da79c.getLocatePos(local10_6_m37453ce8b75da79c.getChunkPos()), local7_2_m37453ce8b75da79c);
            }
         }
      }

      return null;
   }

   public abstract int getSeaLevel();
}
