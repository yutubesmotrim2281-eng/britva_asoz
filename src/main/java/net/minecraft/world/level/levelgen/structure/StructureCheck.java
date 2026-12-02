package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

public class StructureCheck {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int NO_STRUCTURE = -1;
   private final ChunkScanAccess storageAccess;
   private final RegistryAccess registryAccess;
   private final StructureTemplateManager structureTemplateManager;
   private final ResourceKey<Level> dimension;
   private final ChunkGenerator chunkGenerator;
   private final RandomState randomState;
   private final LevelHeightAccessor heightAccessor;
   private final BiomeSource biomeSource;
   private final long seed;
   private final DataFixer fixerUpper;
   private final Long2ObjectMap<Object2IntMap<Structure>> loadedChunks = new Long2ObjectOpenHashMap<>();
   private final Map<Structure, Long2BooleanMap> featureChecks = new HashMap<>();

   private static Object2IntMap<Structure> deduplicateEmptyMap(Object2IntMap<Structure> arg0_m9f9fb280770a8cce) {
      return arg0_m9f9fb280770a8cce.isEmpty() ? Object2IntMaps.emptyMap() : arg0_m9f9fb280770a8cce;
   }

   public StructureCheck(
      ChunkScanAccess arg0_m74092855fefcd541,
      RegistryAccess arg1_m74092855fefcd541,
      StructureTemplateManager arg2_m74092855fefcd541,
      ResourceKey<Level> arg3_m74092855fefcd541,
      ChunkGenerator arg4_m74092855fefcd541,
      RandomState arg5_m74092855fefcd541,
      LevelHeightAccessor arg6_m74092855fefcd541,
      BiomeSource arg7_m74092855fefcd541,
      long arg8_m74092855fefcd541,
      DataFixer arg9_m74092855fefcd541
   ) {
      this.storageAccess = arg0_m74092855fefcd541;
      this.registryAccess = arg1_m74092855fefcd541;
      this.structureTemplateManager = arg2_m74092855fefcd541;
      this.dimension = arg3_m74092855fefcd541;
      this.chunkGenerator = arg4_m74092855fefcd541;
      this.randomState = arg5_m74092855fefcd541;
      this.heightAccessor = arg6_m74092855fefcd541;
      this.biomeSource = arg7_m74092855fefcd541;
      this.seed = arg8_m74092855fefcd541;
      this.fixerUpper = arg9_m74092855fefcd541;
   }

   private void storeFullResults(long arg0_m5215e17a9c32db26, Object2IntMap<Structure> arg1_m5215e17a9c32db26) {
      this.loadedChunks.put(arg0_m5215e17a9c32db26, deduplicateEmptyMap(arg1_m5215e17a9c32db26));
      this.featureChecks.values().forEach(arg1_m8e0315a370443115 -> arg1_m8e0315a370443115.remove(arg0_m5215e17a9c32db26));
   }

   public void onStructureLoad(ChunkPos arg0_m331c5d090426c5d9, Map<Structure, StructureStart> arg1_m331c5d090426c5d9) {
      long local3_1_m331c5d090426c5d9 = arg0_m331c5d090426c5d9.toLong();
      Object2IntMap<Structure> local5_2_m331c5d090426c5d9 = new Object2IntOpenHashMap<>();
      arg1_m331c5d090426c5d9.forEach((arg1_m337ff2cae3061d9c, arg2_m337ff2cae3061d9c) -> {
         if (arg2_m337ff2cae3061d9c.isValid()) {
            local5_2_m331c5d090426c5d9.put(arg1_m337ff2cae3061d9c, arg2_m337ff2cae3061d9c.getReferences());
         }
      });
      this.storeFullResults(local3_1_m331c5d090426c5d9, local5_2_m331c5d090426c5d9);
   }

   private boolean canCreateStructure(ChunkPos arg0_m1aa12ea7eb209495, Structure arg1_m1aa12ea7eb209495) {
      return arg1_m1aa12ea7eb209495.findValidGenerationPoint(
            new Structure.GenerationContext(
               this.registryAccess,
               this.chunkGenerator,
               this.biomeSource,
               this.randomState,
               this.structureTemplateManager,
               this.seed,
               arg0_m1aa12ea7eb209495,
               this.heightAccessor,
               arg1_m1aa12ea7eb209495.biomes()::contains
            )
         )
         .isPresent();
   }

   public void incrementReference(ChunkPos arg0_m83c7b43884e3d5f1, Structure arg1_m83c7b43884e3d5f1) {
      this.loadedChunks
         .compute(
            arg0_m83c7b43884e3d5f1.toLong(),
            (arg1_me806aaecf5c1f0a4, arg2_me806aaecf5c1f0a4) -> {
               if (arg2_me806aaecf5c1f0a4 == null || arg2_me806aaecf5c1f0a4.isEmpty()) {
                  arg2_me806aaecf5c1f0a4 = new Object2IntOpenHashMap<>();
               }

               arg2_me806aaecf5c1f0a4.computeInt(
                  arg1_m83c7b43884e3d5f1, (arg0_me4dea232f56a418a, arg1_me4dea232f56a418a) -> arg1_me4dea232f56a418a == null ? 1 : arg1_me4dea232f56a418a + 1
               );
               return arg2_me806aaecf5c1f0a4;
            }
         );
   }

   private StructureCheckResult checkStructureInfo(
      Object2IntMap<Structure> arg0_m2947af3006f1601b, Structure arg1_m2947af3006f1601b, boolean arg2_m2947af3006f1601b
   ) {
      int local4_1_m2947af3006f1601b = arg0_m2947af3006f1601b.getOrDefault(arg1_m2947af3006f1601b, -1);
      return local4_1_m2947af3006f1601b != -1 && (!arg2_m2947af3006f1601b || local4_1_m2947af3006f1601b == 0)
         ? StructureCheckResult.START_PRESENT
         : StructureCheckResult.START_NOT_PRESENT;
   }

   @Nullable
   private StructureCheckResult tryLoadFromStorage(
      ChunkPos arg0_m81a4b057a507d201, Structure arg1_m81a4b057a507d201, boolean arg2_m81a4b057a507d201, long arg3_m81a4b057a507d201
   ) {
      CollectFields local6_1_m81a4b057a507d201 = new CollectFields(
         new FieldSelector(IntTag.TYPE, "DataVersion"),
         new FieldSelector("Level", "Structures", CompoundTag.TYPE, "Starts"),
         new FieldSelector("structures", CompoundTag.TYPE, "starts")
      );

      try {
         this.storageAccess.scanChunk(arg0_m81a4b057a507d201, local6_1_m81a4b057a507d201).join();
      } catch (Exception local7_4_m81a4b057a507d201) {
         LOGGER.warn("Failed to read chunk {}", arg0_m81a4b057a507d201, local7_4_m81a4b057a507d201);
         return StructureCheckResult.CHUNK_LOAD_NEEDED;
      }

      if (local6_1_m81a4b057a507d201.getResult() instanceof CompoundTag local7_6_m81a4b057a507d201) {
         int local8_9_m81a4b057a507d201 = ChunkStorage.getVersion(local7_6_m81a4b057a507d201);
         if (local8_9_m81a4b057a507d201 <= 1493) {
            return StructureCheckResult.CHUNK_LOAD_NEEDED;
         }

         ChunkStorage.injectDatafixingContext(local7_6_m81a4b057a507d201, this.dimension, this.chunkGenerator.getTypeNameForDataFixer());

         CompoundTag local9_12_m81a4b057a507d201;
         try {
            local9_12_m81a4b057a507d201 = DataFixTypes.CHUNK.updateToCurrentVersion(this.fixerUpper, local7_6_m81a4b057a507d201, local8_9_m81a4b057a507d201);
         } catch (Exception local10_14_m81a4b057a507d201) {
            LOGGER.warn("Failed to partially datafix chunk {}", arg0_m81a4b057a507d201, local10_14_m81a4b057a507d201);
            return StructureCheckResult.CHUNK_LOAD_NEEDED;
         }

         Object2IntMap<Structure> local10_16_m81a4b057a507d201 = this.loadStructures(local9_12_m81a4b057a507d201);
         if (local10_16_m81a4b057a507d201 == null) {
            return null;
         }

         this.storeFullResults(arg3_m81a4b057a507d201, local10_16_m81a4b057a507d201);
         return this.checkStructureInfo(local10_16_m81a4b057a507d201, arg1_m81a4b057a507d201, arg2_m81a4b057a507d201);
      } else {
         return null;
      }
   }

   public StructureCheckResult checkStart(
      ChunkPos arg0_mb3abf5ca5aa4fbae, Structure arg1_mb3abf5ca5aa4fbae, StructurePlacement arg2_mb3abf5ca5aa4fbae, boolean arg3_mb3abf5ca5aa4fbae
   ) {
      long local5_1_mb3abf5ca5aa4fbae = arg0_mb3abf5ca5aa4fbae.toLong();
      Object2IntMap<Structure> local7_2_mb3abf5ca5aa4fbae = this.loadedChunks.get(local5_1_mb3abf5ca5aa4fbae);
      if (local7_2_mb3abf5ca5aa4fbae != null) {
         return this.checkStructureInfo(local7_2_mb3abf5ca5aa4fbae, arg1_mb3abf5ca5aa4fbae, arg3_mb3abf5ca5aa4fbae);
      }

      StructureCheckResult local8_4_mb3abf5ca5aa4fbae = this.tryLoadFromStorage(
         arg0_mb3abf5ca5aa4fbae, arg1_mb3abf5ca5aa4fbae, arg3_mb3abf5ca5aa4fbae, local5_1_mb3abf5ca5aa4fbae
      );
      if (local8_4_mb3abf5ca5aa4fbae != null) {
         return local8_4_mb3abf5ca5aa4fbae;
      }

      if (!arg2_mb3abf5ca5aa4fbae.applyAdditionalChunkRestrictions(arg0_mb3abf5ca5aa4fbae.x, arg0_mb3abf5ca5aa4fbae.z, this.seed)) {
         return StructureCheckResult.START_NOT_PRESENT;
      }

      boolean local9_7_mb3abf5ca5aa4fbae = this.featureChecks
         .computeIfAbsent(arg1_mb3abf5ca5aa4fbae, arg0_m11e53c66c476888a -> new Long2BooleanOpenHashMap())
         .computeIfAbsent(local5_1_mb3abf5ca5aa4fbae, arg2_m758909f2625aa97c -> this.canCreateStructure(arg0_mb3abf5ca5aa4fbae, arg1_mb3abf5ca5aa4fbae));
      return !local9_7_mb3abf5ca5aa4fbae ? StructureCheckResult.START_NOT_PRESENT : StructureCheckResult.CHUNK_LOAD_NEEDED;
   }

   @Nullable
   private Object2IntMap<Structure> loadStructures(CompoundTag arg0_m1b6602160d4b884d) {
      if (!arg0_m1b6602160d4b884d.contains("structures", 10)) {
         return null;
      }

      CompoundTag local2_2_m1b6602160d4b884d = arg0_m1b6602160d4b884d.getCompound("structures");
      if (!local2_2_m1b6602160d4b884d.contains("starts", 10)) {
         return null;
      }

      CompoundTag local3_4_m1b6602160d4b884d = local2_2_m1b6602160d4b884d.getCompound("starts");
      if (local3_4_m1b6602160d4b884d.isEmpty()) {
         return Object2IntMaps.emptyMap();
      }

      Object2IntMap<Structure> local4_6_m1b6602160d4b884d = new Object2IntOpenHashMap<>();
      Registry<Structure> local5_7_m1b6602160d4b884d = this.registryAccess.lookupOrThrow(Registries.STRUCTURE);

      for (String local7_9_m1b6602160d4b884d : local3_4_m1b6602160d4b884d.getAllKeys()) {
         ResourceLocation local8_10_m1b6602160d4b884d = ResourceLocation.tryParse(local7_9_m1b6602160d4b884d);
         if (local8_10_m1b6602160d4b884d != null) {
            Structure local9_11_m1b6602160d4b884d = local5_7_m1b6602160d4b884d.getValue(local8_10_m1b6602160d4b884d);
            if (local9_11_m1b6602160d4b884d != null) {
               CompoundTag local10_12_m1b6602160d4b884d = local3_4_m1b6602160d4b884d.getCompound(local7_9_m1b6602160d4b884d);
               if (!local10_12_m1b6602160d4b884d.isEmpty()) {
                  String local11_13_m1b6602160d4b884d = local10_12_m1b6602160d4b884d.getString("id");
                  if (!"INVALID".equals(local11_13_m1b6602160d4b884d)) {
                     int local12_14_m1b6602160d4b884d = local10_12_m1b6602160d4b884d.getInt("references");
                     local4_6_m1b6602160d4b884d.put(local9_11_m1b6602160d4b884d, local12_14_m1b6602160d4b884d);
                  }
               }
            }
         }
      }

      return local4_6_m1b6602160d4b884d;
   }
}
