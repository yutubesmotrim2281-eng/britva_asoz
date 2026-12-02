package net.minecraft.world.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.chunk.StructureAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

public class StructureManager {
   private final LevelAccessor level;
   private final WorldOptions worldOptions;
   private final StructureCheck structureCheck;

   public StructureManager forWorldGenRegion(WorldGenRegion arg0_mfaeb739f0d50f389) {
      if (arg0_mfaeb739f0d50f389.getLevel() != this.level) {
         throw new IllegalStateException(
            "Using invalid structure manager (source level: " + arg0_mfaeb739f0d50f389.getLevel() + ", region: " + arg0_mfaeb739f0d50f389
         );
      } else {
         return new StructureManager(arg0_mfaeb739f0d50f389, this.worldOptions, this.structureCheck);
      }
   }

   public StructureStart getStructureWithPieceAt(BlockPos arg0_m6d8467ff122ecef7, Structure arg1_m6d8467ff122ecef7) {
      for (StructureStart local4_2_m6d8467ff122ecef7 : this.startsForStructure(SectionPos.of(arg0_m6d8467ff122ecef7), arg1_m6d8467ff122ecef7)) {
         if (this.structureHasPieceAt(arg0_m6d8467ff122ecef7, local4_2_m6d8467ff122ecef7)) {
            return local4_2_m6d8467ff122ecef7;
         }
      }

      return StructureStart.INVALID_START;
   }

   @Nullable
   public StructureStart getStartForStructure(SectionPos arg0_mb43621c4c55f1cfe, Structure arg1_mb43621c4c55f1cfe, StructureAccess arg2_mb43621c4c55f1cfe) {
      return arg2_mb43621c4c55f1cfe.getStartForStructure(arg1_mb43621c4c55f1cfe);
   }

   public List<StructureStart> startsForStructure(ChunkPos arg0_ma7a0148e81f9d329, Predicate<Structure> arg1_ma7a0148e81f9d329) {
      Map<Structure, LongSet> local3_1_ma7a0148e81f9d329 = this.level
         .getChunk(arg0_ma7a0148e81f9d329.x, arg0_ma7a0148e81f9d329.z, ChunkStatus.STRUCTURE_REFERENCES)
         .getAllReferences();
      Builder<StructureStart> local4_2_ma7a0148e81f9d329 = ImmutableList.builder();

      for (Entry<Structure, LongSet> local6_4_ma7a0148e81f9d329 : local3_1_ma7a0148e81f9d329.entrySet()) {
         Structure local7_5_ma7a0148e81f9d329 = local6_4_ma7a0148e81f9d329.getKey();
         if (arg1_ma7a0148e81f9d329.test(local7_5_ma7a0148e81f9d329)) {
            this.fillStartsForStructure(local7_5_ma7a0148e81f9d329, local6_4_ma7a0148e81f9d329.getValue(), local4_2_ma7a0148e81f9d329::add);
         }
      }

      return local4_2_ma7a0148e81f9d329.build();
   }

   public boolean structureHasPieceAt(BlockPos arg0_mcddc7078c72cf324, StructureStart arg1_mcddc7078c72cf324) {
      for (StructurePiece local4_2_mcddc7078c72cf324 : arg1_mcddc7078c72cf324.getPieces()) {
         if (local4_2_mcddc7078c72cf324.getBoundingBox().isInside(arg0_mcddc7078c72cf324)) {
            return true;
         }
      }

      return false;
   }

   public StructureManager(LevelAccessor arg0_m0b083b2adcfdf2c4, WorldOptions arg1_m0b083b2adcfdf2c4, StructureCheck arg2_m0b083b2adcfdf2c4) {
      this.level = arg0_m0b083b2adcfdf2c4;
      this.worldOptions = arg1_m0b083b2adcfdf2c4;
      this.structureCheck = arg2_m0b083b2adcfdf2c4;
   }

   public RegistryAccess registryAccess() {
      return this.level.registryAccess();
   }

   public StructureStart getStructureWithPieceAt(BlockPos arg0_m3459772aa2257510, Predicate<Holder<Structure>> arg1_m3459772aa2257510) {
      Registry<Structure> local3_1_m3459772aa2257510 = this.registryAccess().lookupOrThrow(Registries.STRUCTURE);

      for (StructureStart local5_3_m3459772aa2257510 : this.startsForStructure(
         new ChunkPos(arg0_m3459772aa2257510),
         arg2_m540331fafdc118ea -> local3_1_m3459772aa2257510.get(local3_1_m3459772aa2257510.getId(arg2_m540331fafdc118ea))
            .map(arg1_m3459772aa2257510::test)
            .orElse(false)
      )) {
         if (this.structureHasPieceAt(arg0_m3459772aa2257510, local5_3_m3459772aa2257510)) {
            return local5_3_m3459772aa2257510;
         }
      }

      return StructureStart.INVALID_START;
   }

   public Map<Structure, LongSet> getAllStructuresAt(BlockPos arg0_m267f875f138b0b1c) {
      SectionPos local2_1_m267f875f138b0b1c = SectionPos.of(arg0_m267f875f138b0b1c);
      return this.level.getChunk(local2_1_m267f875f138b0b1c.x(), local2_1_m267f875f138b0b1c.z(), ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
   }

   public StructureCheckResult checkStructurePresence(
      ChunkPos arg0_m37f93b49c5838aac, Structure arg1_m37f93b49c5838aac, StructurePlacement arg2_m37f93b49c5838aac, boolean arg3_m37f93b49c5838aac
   ) {
      return this.structureCheck.checkStart(arg0_m37f93b49c5838aac, arg1_m37f93b49c5838aac, arg2_m37f93b49c5838aac, arg3_m37f93b49c5838aac);
   }

   public StructureStart getStructureWithPieceAt(BlockPos arg0_md42282e71e9a5730, HolderSet<Structure> arg1_md42282e71e9a5730) {
      return this.getStructureWithPieceAt(arg0_md42282e71e9a5730, arg1_md42282e71e9a5730::contains);
   }

   public void setStartForStructure(
      SectionPos arg0_mef41acc9fa7d9cde, Structure arg1_mef41acc9fa7d9cde, StructureStart arg2_mef41acc9fa7d9cde, StructureAccess arg3_mef41acc9fa7d9cde
   ) {
      arg3_mef41acc9fa7d9cde.setStartForStructure(arg1_mef41acc9fa7d9cde, arg2_mef41acc9fa7d9cde);
   }

   public boolean shouldGenerateStructures() {
      return this.worldOptions.generateStructures();
   }

   public boolean hasAnyStructureAt(BlockPos arg0_m2b6e9335c6a6dfb0) {
      SectionPos local2_1_m2b6e9335c6a6dfb0 = SectionPos.of(arg0_m2b6e9335c6a6dfb0);
      return this.level.getChunk(local2_1_m2b6e9335c6a6dfb0.x(), local2_1_m2b6e9335c6a6dfb0.z(), ChunkStatus.STRUCTURE_REFERENCES).hasAnyStructureReferences();
   }

   public void addReferenceForStructure(
      SectionPos arg0_m393198e741a0355b, Structure arg1_m393198e741a0355b, long arg2_m393198e741a0355b, StructureAccess arg3_m393198e741a0355b
   ) {
      arg3_m393198e741a0355b.addReferenceForStructure(arg1_m393198e741a0355b, arg2_m393198e741a0355b);
   }

   public void fillStartsForStructure(Structure arg0_m0d375dad4769cc18, LongSet arg1_m0d375dad4769cc18, Consumer<StructureStart> arg2_m0d375dad4769cc18) {
      for (long local5_2_m0d375dad4769cc18 : arg1_m0d375dad4769cc18) {
         SectionPos local7_3_m0d375dad4769cc18 = SectionPos.of(new ChunkPos(local5_2_m0d375dad4769cc18), this.level.getMinSectionY());
         StructureStart local8_4_m0d375dad4769cc18 = this.getStartForStructure(
            local7_3_m0d375dad4769cc18,
            arg0_m0d375dad4769cc18,
            this.level.getChunk(local7_3_m0d375dad4769cc18.x(), local7_3_m0d375dad4769cc18.z(), ChunkStatus.STRUCTURE_STARTS)
         );
         if (local8_4_m0d375dad4769cc18 != null && local8_4_m0d375dad4769cc18.isValid()) {
            arg2_m0d375dad4769cc18.accept(local8_4_m0d375dad4769cc18);
         }
      }
   }

   public StructureStart getStructureAt(BlockPos arg0_m4e37833116e28385, Structure arg1_m4e37833116e28385) {
      for (StructureStart local4_2_m4e37833116e28385 : this.startsForStructure(SectionPos.of(arg0_m4e37833116e28385), arg1_m4e37833116e28385)) {
         if (local4_2_m4e37833116e28385.getBoundingBox().isInside(arg0_m4e37833116e28385)) {
            return local4_2_m4e37833116e28385;
         }
      }

      return StructureStart.INVALID_START;
   }

   public void addReference(StructureStart arg0_me2a2c6f310fbea0c) {
      arg0_me2a2c6f310fbea0c.addReference();
      this.structureCheck.incrementReference(arg0_me2a2c6f310fbea0c.getChunkPos(), arg0_me2a2c6f310fbea0c.getStructure());
   }

   public StructureStart getStructureWithPieceAt(BlockPos arg0_m5ed8bfe5ba09d425, TagKey<Structure> arg1_m5ed8bfe5ba09d425) {
      return this.getStructureWithPieceAt(arg0_m5ed8bfe5ba09d425, arg1_mb78f0ffc55b10dee -> arg1_mb78f0ffc55b10dee.is(arg1_m5ed8bfe5ba09d425));
   }

   public List<StructureStart> startsForStructure(SectionPos arg0_m5831f7982d9bce51, Structure arg1_m5831f7982d9bce51) {
      LongSet local3_1_m5831f7982d9bce51 = this.level
         .getChunk(arg0_m5831f7982d9bce51.x(), arg0_m5831f7982d9bce51.z(), ChunkStatus.STRUCTURE_REFERENCES)
         .getReferencesForStructure(arg1_m5831f7982d9bce51);
      Builder<StructureStart> local4_2_m5831f7982d9bce51 = ImmutableList.builder();
      this.fillStartsForStructure(arg1_m5831f7982d9bce51, local3_1_m5831f7982d9bce51, local4_2_m5831f7982d9bce51::add);
      return local4_2_m5831f7982d9bce51.build();
   }
}
