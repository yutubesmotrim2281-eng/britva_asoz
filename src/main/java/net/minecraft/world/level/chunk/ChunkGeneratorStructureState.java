package net.minecraft.world.level.chunk;

import com.google.common.base.Stopwatch;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.slf4j.Logger;

public class ChunkGeneratorStructureState {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final RandomState randomState;
   private final BiomeSource biomeSource;
   private final long levelSeed;
   private final long concentricRingsSeed;
   private final Map<Structure, List<StructurePlacement>> placementsForStructure = new Object2ObjectOpenHashMap<>();
   private final Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> ringPositions = new Object2ObjectArrayMap<>();
   private boolean hasGeneratedPositions;
   private final List<Holder<StructureSet>> possibleStructureSets;

   private void generatePositions() {
      Set<Holder<Biome>> local1_1_m083302206246398e = this.biomeSource.possibleBiomes();
      this.possibleStructureSets()
         .forEach(
            arg1_m335c9193f1eec949 -> {
               StructureSet local3_1_m335c9193f1eec949 = arg1_m335c9193f1eec949.value();
               boolean local4_2_m335c9193f1eec949 = false;

               for (StructureSet.StructureSelectionEntry local6_4_m335c9193f1eec949 : local3_1_m335c9193f1eec949.structures()) {
                  Structure local7_5_m335c9193f1eec949 = local6_4_m335c9193f1eec949.structure().value();
                  if (local7_5_m335c9193f1eec949.biomes().stream().anyMatch(local1_1_m083302206246398e::contains)) {
                     this.placementsForStructure
                        .computeIfAbsent(local7_5_m335c9193f1eec949, arg0_m60a2fc7ee55e5ca4 -> new ArrayList<>())
                        .add(local3_1_m335c9193f1eec949.placement());
                     local4_2_m335c9193f1eec949 = true;
                  }
               }

               if (local4_2_m335c9193f1eec949 && local3_1_m335c9193f1eec949.placement() instanceof ConcentricRingsStructurePlacement local5_9_m335c9193f1eec949
                  )
                {
                  this.ringPositions
                     .put(local5_9_m335c9193f1eec949, this.generateRingPositions((Holder<StructureSet>)arg1_m335c9193f1eec949, local5_9_m335c9193f1eec949));
               }
            }
         );
   }

   public void ensureStructuresGenerated() {
      if (!this.hasGeneratedPositions) {
         this.generatePositions();
         this.hasGeneratedPositions = true;
      }
   }

   public List<Holder<StructureSet>> possibleStructureSets() {
      return this.possibleStructureSets;
   }

   private static boolean hasBiomesForStructureSet(StructureSet arg0_m999f5d60b3cf7525, BiomeSource arg1_m999f5d60b3cf7525) {
      Stream<Holder<Biome>> local2_1_m999f5d60b3cf7525 = arg0_m999f5d60b3cf7525.structures().stream().flatMap(arg0_m4c52e14e8ce6cb99 -> {
         Structure local1_1_m4c52e14e8ce6cb99 = arg0_m4c52e14e8ce6cb99.structure().value();
         return local1_1_m4c52e14e8ce6cb99.biomes().stream();
      });
      return local2_1_m999f5d60b3cf7525.anyMatch(arg1_m999f5d60b3cf7525.possibleBiomes()::contains);
   }

   private CompletableFuture<List<ChunkPos>> generateRingPositions(
      Holder<StructureSet> arg0_mfe5d300e8a3a292c, ConcentricRingsStructurePlacement arg1_mfe5d300e8a3a292c
   ) {
      if (arg1_mfe5d300e8a3a292c.count() == 0) {
         return CompletableFuture.completedFuture(List.of());
      }

      Stopwatch local3_2_mfe5d300e8a3a292c = Stopwatch.createStarted(Util.TICKER);
      int local4_3_mfe5d300e8a3a292c = arg1_mfe5d300e8a3a292c.distance();
      int local5_4_mfe5d300e8a3a292c = arg1_mfe5d300e8a3a292c.count();
      List<CompletableFuture<ChunkPos>> local6_5_mfe5d300e8a3a292c = new ArrayList<>(local5_4_mfe5d300e8a3a292c);
      int local7_6_mfe5d300e8a3a292c = arg1_mfe5d300e8a3a292c.spread();
      HolderSet<Biome> local8_7_mfe5d300e8a3a292c = arg1_mfe5d300e8a3a292c.preferredBiomes();
      RandomSource local9_8_mfe5d300e8a3a292c = RandomSource.create();
      local9_8_mfe5d300e8a3a292c.setSeed(this.concentricRingsSeed);
      double local10_9_mfe5d300e8a3a292c = local9_8_mfe5d300e8a3a292c.nextDouble() * Math.PI * 2.0;
      int local12_10_mfe5d300e8a3a292c = 0;
      int local13_11_mfe5d300e8a3a292c = 0;

      for (int local14_12_mfe5d300e8a3a292c = 0; local14_12_mfe5d300e8a3a292c < local5_4_mfe5d300e8a3a292c; local14_12_mfe5d300e8a3a292c++) {
         double local15_13_mfe5d300e8a3a292c = 4 * local4_3_mfe5d300e8a3a292c + local4_3_mfe5d300e8a3a292c * local13_11_mfe5d300e8a3a292c * 6
            + (local9_8_mfe5d300e8a3a292c.nextDouble() - 0.5) * local4_3_mfe5d300e8a3a292c * 2.5;
         int local17_14_mfe5d300e8a3a292c = (int)Math.round(Math.cos(local10_9_mfe5d300e8a3a292c) * local15_13_mfe5d300e8a3a292c);
         int local18_15_mfe5d300e8a3a292c = (int)Math.round(Math.sin(local10_9_mfe5d300e8a3a292c) * local15_13_mfe5d300e8a3a292c);
         RandomSource local19_16_mfe5d300e8a3a292c = local9_8_mfe5d300e8a3a292c.fork();
         local6_5_mfe5d300e8a3a292c.add(
            CompletableFuture.supplyAsync(
               () -> {
                  Pair<BlockPos, Holder<Biome>> local5_1_mdc7b70356719f004 = this.biomeSource
                     .findBiomeHorizontal(
                        SectionPos.sectionToBlockCoord(local17_14_mfe5d300e8a3a292c, 8),
                        0,
                        SectionPos.sectionToBlockCoord(local18_15_mfe5d300e8a3a292c, 8),
                        112,
                        local8_7_mfe5d300e8a3a292c::contains,
                        local19_16_mfe5d300e8a3a292c,
                        this.randomState.sampler()
                     );
                  if (local5_1_mdc7b70356719f004 != null) {
                     BlockPos local6_2_mdc7b70356719f004 = local5_1_mdc7b70356719f004.getFirst();
                     return new ChunkPos(
                        SectionPos.blockToSectionCoord(local6_2_mdc7b70356719f004.getX()), SectionPos.blockToSectionCoord(local6_2_mdc7b70356719f004.getZ())
                     );
                  } else {
                     return new ChunkPos(local17_14_mfe5d300e8a3a292c, local18_15_mfe5d300e8a3a292c);
                  }
               },
               Util.backgroundExecutor().forName("structureRings")
            )
         );
         local10_9_mfe5d300e8a3a292c += (Math.PI * 2) / local7_6_mfe5d300e8a3a292c;
         if (++local12_10_mfe5d300e8a3a292c == local7_6_mfe5d300e8a3a292c) {
            local13_11_mfe5d300e8a3a292c++;
            local12_10_mfe5d300e8a3a292c = 0;
            local7_6_mfe5d300e8a3a292c += 2 * local7_6_mfe5d300e8a3a292c / (local13_11_mfe5d300e8a3a292c + 1);
            local7_6_mfe5d300e8a3a292c = Math.min(local7_6_mfe5d300e8a3a292c, local5_4_mfe5d300e8a3a292c - local14_12_mfe5d300e8a3a292c);
            local10_9_mfe5d300e8a3a292c += local9_8_mfe5d300e8a3a292c.nextDouble() * Math.PI * 2.0;
         }
      }

      return Util.sequence(local6_5_mfe5d300e8a3a292c).thenApply(arg2_m701365678e101007 -> {
         double local3_1_m701365678e101007 = local3_2_mfe5d300e8a3a292c.stop().elapsed(TimeUnit.MILLISECONDS) / 1000.0;
         LOGGER.debug("Calculation for {} took {}s", arg0_mfe5d300e8a3a292c, local3_1_m701365678e101007);
         return arg2_m701365678e101007;
      });
   }

   public static ChunkGeneratorStructureState createForFlat(
      RandomState arg0_m7cebff14adb7c1fc, long arg1_m7cebff14adb7c1fc, BiomeSource arg2_m7cebff14adb7c1fc, Stream<Holder<StructureSet>> arg3_m7cebff14adb7c1fc
   ) {
      List<Holder<StructureSet>> local5_1_m7cebff14adb7c1fc = arg3_m7cebff14adb7c1fc.filter(
            arg1_m1c25e2ace14ac9de -> hasBiomesForStructureSet(arg1_m1c25e2ace14ac9de.value(), arg2_m7cebff14adb7c1fc)
         )
         .toList();
      return new ChunkGeneratorStructureState(arg0_m7cebff14adb7c1fc, arg2_m7cebff14adb7c1fc, arg1_m7cebff14adb7c1fc, 0L, local5_1_m7cebff14adb7c1fc);
   }

   public static ChunkGeneratorStructureState createForNormal(
      RandomState arg0_m9bae05853aa01031, long arg1_m9bae05853aa01031, BiomeSource arg2_m9bae05853aa01031, HolderLookup<StructureSet> arg3_m9bae05853aa01031
   ) {
      List<Holder<StructureSet>> local5_1_m9bae05853aa01031 = arg3_m9bae05853aa01031.listElements()
         .filter(arg1_ma76ee016f28ffe61 -> hasBiomesForStructureSet(arg1_ma76ee016f28ffe61.value(), arg2_m9bae05853aa01031))
         .collect(Collectors.toUnmodifiableList());
      return new ChunkGeneratorStructureState(
         arg0_m9bae05853aa01031, arg2_m9bae05853aa01031, arg1_m9bae05853aa01031, arg1_m9bae05853aa01031, local5_1_m9bae05853aa01031
      );
   }

   public RandomState randomState() {
      return this.randomState;
   }

   @Nullable
   public List<ChunkPos> getRingPositionsFor(ConcentricRingsStructurePlacement arg0_mc5c384a70c97210c) {
      this.ensureStructuresGenerated();
      CompletableFuture<List<ChunkPos>> local2_1_mc5c384a70c97210c = this.ringPositions.get(arg0_mc5c384a70c97210c);
      return local2_1_mc5c384a70c97210c != null ? local2_1_mc5c384a70c97210c.join() : null;
   }

   public boolean hasStructureChunkInRange(
      Holder<StructureSet> arg0_m44dcb1228ee52b92, int arg1_m44dcb1228ee52b92, int arg2_m44dcb1228ee52b92, int arg3_m44dcb1228ee52b92
   ) {
      StructurePlacement local5_1_m44dcb1228ee52b92 = arg0_m44dcb1228ee52b92.value().placement();

      for (int local6_2_m44dcb1228ee52b92 = arg1_m44dcb1228ee52b92 - arg3_m44dcb1228ee52b92;
         local6_2_m44dcb1228ee52b92 <= arg1_m44dcb1228ee52b92 + arg3_m44dcb1228ee52b92;
         local6_2_m44dcb1228ee52b92++
      ) {
         for (int local7_3_m44dcb1228ee52b92 = arg2_m44dcb1228ee52b92 - arg3_m44dcb1228ee52b92;
            local7_3_m44dcb1228ee52b92 <= arg2_m44dcb1228ee52b92 + arg3_m44dcb1228ee52b92;
            local7_3_m44dcb1228ee52b92++
         ) {
            if (local5_1_m44dcb1228ee52b92.isStructureChunk(this, local6_2_m44dcb1228ee52b92, local7_3_m44dcb1228ee52b92)) {
               return true;
            }
         }
      }

      return false;
   }

   public long getLevelSeed() {
      return this.levelSeed;
   }

   public List<StructurePlacement> getPlacementsForStructure(Holder<Structure> arg0_madeebe32bf95b315) {
      this.ensureStructuresGenerated();
      return this.placementsForStructure.getOrDefault(arg0_madeebe32bf95b315.value(), List.of());
   }

   private ChunkGeneratorStructureState(
      RandomState arg0_m86bd4ea73b65e388,
      BiomeSource arg1_m86bd4ea73b65e388,
      long arg2_m86bd4ea73b65e388,
      long arg3_m86bd4ea73b65e388,
      List<Holder<StructureSet>> arg4_m86bd4ea73b65e388
   ) {
      this.randomState = arg0_m86bd4ea73b65e388;
      this.levelSeed = arg2_m86bd4ea73b65e388;
      this.biomeSource = arg1_m86bd4ea73b65e388;
      this.concentricRingsSeed = arg3_m86bd4ea73b65e388;
      this.possibleStructureSets = arg4_m86bd4ea73b65e388;
   }
}
