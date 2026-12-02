package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.Products.P5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public abstract class StructurePlacement {
   public static final Codec<StructurePlacement> CODEC = BuiltInRegistries.STRUCTURE_PLACEMENT
      .byNameCodec()
      .dispatch(StructurePlacement::type, StructurePlacementType::codec);
   private static final int HIGHLY_ARBITRARY_RANDOM_SALT = 10387320;
   private final Vec3i locateOffset;
   private final StructurePlacement.FrequencyReductionMethod frequencyReductionMethod;
   private final float frequency;
   private final int salt;
   private final Optional<StructurePlacement.ExclusionZone> exclusionZone;

   protected Vec3i locateOffset() {
      return this.locateOffset;
   }

   public boolean applyInteractionsWithOtherStructures(
      ChunkGeneratorStructureState arg0_mfe9c83bea154fbac, int arg1_mfe9c83bea154fbac, int arg2_mfe9c83bea154fbac
   ) {
      return !this.exclusionZone.isPresent()
         || !this.exclusionZone.get().isPlacementForbidden(arg0_mfe9c83bea154fbac, arg1_mfe9c83bea154fbac, arg2_mfe9c83bea154fbac);
   }

   protected abstract boolean isPlacementChunk(ChunkGeneratorStructureState var1, int var2, int var3);

   protected StructurePlacement.FrequencyReductionMethod frequencyReductionMethod() {
      return this.frequencyReductionMethod;
   }

   protected Optional<StructurePlacement.ExclusionZone> exclusionZone() {
      return this.exclusionZone;
   }

   public boolean isStructureChunk(ChunkGeneratorStructureState arg0_m6ed8806b25c83d78, int arg1_m6ed8806b25c83d78, int arg2_m6ed8806b25c83d78) {
      return this.isPlacementChunk(arg0_m6ed8806b25c83d78, arg1_m6ed8806b25c83d78, arg2_m6ed8806b25c83d78)
         && this.applyAdditionalChunkRestrictions(arg1_m6ed8806b25c83d78, arg2_m6ed8806b25c83d78, arg0_m6ed8806b25c83d78.getLevelSeed())
         && this.applyInteractionsWithOtherStructures(arg0_m6ed8806b25c83d78, arg1_m6ed8806b25c83d78, arg2_m6ed8806b25c83d78);
   }

   private static boolean probabilityReducer(
      long arg0_m120bbc92c1ff770c, int arg1_m120bbc92c1ff770c, int arg2_m120bbc92c1ff770c, int arg3_m120bbc92c1ff770c, float arg4_m120bbc92c1ff770c
   ) {
      WorldgenRandom local6_1_m120bbc92c1ff770c = new WorldgenRandom(new LegacyRandomSource(0L));
      local6_1_m120bbc92c1ff770c.setLargeFeatureWithSalt(arg0_m120bbc92c1ff770c, arg1_m120bbc92c1ff770c, arg2_m120bbc92c1ff770c, arg3_m120bbc92c1ff770c);
      return local6_1_m120bbc92c1ff770c.nextFloat() < arg4_m120bbc92c1ff770c;
   }

   private static boolean legacyPillagerOutpostReducer(
      long arg0_m186f31115a33e4d9, int arg1_m186f31115a33e4d9, int arg2_m186f31115a33e4d9, int arg3_m186f31115a33e4d9, float arg4_m186f31115a33e4d9
   ) {
      int local6_1_m186f31115a33e4d9 = arg2_m186f31115a33e4d9 >> 4;
      int local7_2_m186f31115a33e4d9 = arg3_m186f31115a33e4d9 >> 4;
      WorldgenRandom local8_3_m186f31115a33e4d9 = new WorldgenRandom(new LegacyRandomSource(0L));
      local8_3_m186f31115a33e4d9.setSeed(local6_1_m186f31115a33e4d9 ^ local7_2_m186f31115a33e4d9 << 4 ^ arg0_m186f31115a33e4d9);
      local8_3_m186f31115a33e4d9.nextInt();
      return local8_3_m186f31115a33e4d9.nextInt((int)(1.0F / arg4_m186f31115a33e4d9)) == 0;
   }

   private static boolean legacyArbitrarySaltProbabilityReducer(
      long arg0_m98c5baf11f43bec1, int arg1_m98c5baf11f43bec1, int arg2_m98c5baf11f43bec1, int arg3_m98c5baf11f43bec1, float arg4_m98c5baf11f43bec1
   ) {
      WorldgenRandom local6_1_m98c5baf11f43bec1 = new WorldgenRandom(new LegacyRandomSource(0L));
      local6_1_m98c5baf11f43bec1.setLargeFeatureWithSalt(arg0_m98c5baf11f43bec1, arg2_m98c5baf11f43bec1, arg3_m98c5baf11f43bec1, 10387320);
      return local6_1_m98c5baf11f43bec1.nextFloat() < arg4_m98c5baf11f43bec1;
   }

   protected float frequency() {
      return this.frequency;
   }

   private static boolean legacyProbabilityReducerWithDouble(
      long arg0_m94b372c790cbecc0, int arg1_m94b372c790cbecc0, int arg2_m94b372c790cbecc0, int arg3_m94b372c790cbecc0, float arg4_m94b372c790cbecc0
   ) {
      WorldgenRandom local6_1_m94b372c790cbecc0 = new WorldgenRandom(new LegacyRandomSource(0L));
      local6_1_m94b372c790cbecc0.setLargeFeatureSeed(arg0_m94b372c790cbecc0, arg2_m94b372c790cbecc0, arg3_m94b372c790cbecc0);
      return local6_1_m94b372c790cbecc0.nextDouble() < arg4_m94b372c790cbecc0;
   }

   protected StructurePlacement(
      Vec3i arg0_mb23f088c3003f4d0,
      StructurePlacement.FrequencyReductionMethod arg1_mb23f088c3003f4d0,
      float arg2_mb23f088c3003f4d0,
      int arg3_mb23f088c3003f4d0,
      Optional<StructurePlacement.ExclusionZone> arg4_mb23f088c3003f4d0
   ) {
      this.locateOffset = arg0_mb23f088c3003f4d0;
      this.frequencyReductionMethod = arg1_mb23f088c3003f4d0;
      this.frequency = arg2_mb23f088c3003f4d0;
      this.salt = arg3_mb23f088c3003f4d0;
      this.exclusionZone = arg4_mb23f088c3003f4d0;
   }

   protected int salt() {
      return this.salt;
   }

   public abstract StructurePlacementType<?> type();

   protected static <S extends StructurePlacement> P5<Mu<S>, Vec3i, StructurePlacement.FrequencyReductionMethod, Float, Integer, Optional<StructurePlacement.ExclusionZone>> placementCodec(
      Instance<S> arg0_m98d97efd4c9a12fb
   ) {
      return arg0_m98d97efd4c9a12fb.group(
         Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(StructurePlacement::locateOffset),
         StructurePlacement.FrequencyReductionMethod.CODEC
            .optionalFieldOf("frequency_reduction_method", StructurePlacement.FrequencyReductionMethod.DEFAULT)
            .forGetter(StructurePlacement::frequencyReductionMethod),
         Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(StructurePlacement::frequency),
         ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(StructurePlacement::salt),
         StructurePlacement.ExclusionZone.CODEC.optionalFieldOf("exclusion_zone").forGetter(StructurePlacement::exclusionZone)
      );
   }

   public boolean applyAdditionalChunkRestrictions(int arg0_mbfbb6c8e5cd11426, int arg1_mbfbb6c8e5cd11426, long arg2_mbfbb6c8e5cd11426) {
      return !(this.frequency < 1.0F)
         || this.frequencyReductionMethod.shouldGenerate(arg2_mbfbb6c8e5cd11426, this.salt, arg0_mbfbb6c8e5cd11426, arg1_mbfbb6c8e5cd11426, this.frequency);
   }

   public BlockPos getLocatePos(ChunkPos arg0_mfecd4bddc3f587b4) {
      return new BlockPos(arg0_mfecd4bddc3f587b4.getMinBlockX(), 0, arg0_mfecd4bddc3f587b4.getMinBlockZ()).offset(this.locateOffset());
   }

   @Deprecated
   public record ExclusionZone(Holder<StructureSet> otherSet, int chunkCount) {
      public static final Codec<StructurePlacement.ExclusionZone> CODEC = RecordCodecBuilder.create(
         arg0_mf9fdd6b92942c184 -> arg0_mf9fdd6b92942c184.group(
               RegistryFileCodec.create(Registries.STRUCTURE_SET, StructureSet.DIRECT_CODEC, false)
                  .fieldOf("other_set")
                  .forGetter(StructurePlacement.ExclusionZone::otherSet),
               Codec.intRange(1, 16).fieldOf("chunk_count").forGetter(StructurePlacement.ExclusionZone::chunkCount)
            )
            .apply(arg0_mf9fdd6b92942c184, StructurePlacement.ExclusionZone::new)
      );

      boolean isPlacementForbidden(ChunkGeneratorStructureState arg0_mb32f879620dfa614, int arg1_mb32f879620dfa614, int arg2_mb32f879620dfa614) {
         return arg0_mb32f879620dfa614.hasStructureChunkInRange(this.otherSet, arg1_mb32f879620dfa614, arg2_mb32f879620dfa614, this.chunkCount);
      }
   }

   @FunctionalInterface
   public interface FrequencyReducer {
      boolean shouldGenerate(long var1, int var3, int var4, int var5, float var6);
   }

   public enum FrequencyReductionMethod implements StringRepresentable {
      DEFAULT("default", StructurePlacement::probabilityReducer),
      LEGACY_TYPE_1("legacy_type_1", StructurePlacement::legacyPillagerOutpostReducer),
      LEGACY_TYPE_2("legacy_type_2", StructurePlacement::legacyArbitrarySaltProbabilityReducer),
      LEGACY_TYPE_3("legacy_type_3", StructurePlacement::legacyProbabilityReducerWithDouble);

      public static final Codec<StructurePlacement.FrequencyReductionMethod> CODEC = StringRepresentable.fromEnum(
         StructurePlacement.FrequencyReductionMethod::values
      );
      private final String name;
      private final StructurePlacement.FrequencyReducer reducer;

      FrequencyReductionMethod(String arg2_m92edbaf3ada4478b, StructurePlacement.FrequencyReducer arg3_m92edbaf3ada4478b) {
         this.name = arg2_m92edbaf3ada4478b;
         this.reducer = arg3_m92edbaf3ada4478b;
      }

      public boolean shouldGenerate(
         long arg0_mc9fb91b7818344f9, int arg1_mc9fb91b7818344f9, int arg2_mc9fb91b7818344f9, int arg3_mc9fb91b7818344f9, float arg4_mc9fb91b7818344f9
      ) {
         return this.reducer
            .shouldGenerate(arg0_mc9fb91b7818344f9, arg1_mc9fb91b7818344f9, arg2_mc9fb91b7818344f9, arg3_mc9fb91b7818344f9, arg4_mc9fb91b7818344f9);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
