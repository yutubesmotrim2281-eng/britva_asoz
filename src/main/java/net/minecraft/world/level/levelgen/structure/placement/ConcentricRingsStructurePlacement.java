package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.Products.P4;
import com.mojang.datafixers.Products.P5;
import com.mojang.datafixers.Products.P9;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;

public class ConcentricRingsStructurePlacement extends StructurePlacement {
   public static final MapCodec<ConcentricRingsStructurePlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mee4f67f9b5e02ee9 -> codec(arg0_mee4f67f9b5e02ee9).apply(arg0_mee4f67f9b5e02ee9, ConcentricRingsStructurePlacement::new)
   );
   private final int distance;
   private final int spread;
   private final int count;
   private final HolderSet<Biome> preferredBiomes;

   private static P9<Mu<ConcentricRingsStructurePlacement>, Vec3i, StructurePlacement.FrequencyReductionMethod, Float, Integer, Optional<StructurePlacement.ExclusionZone>, Integer, Integer, Integer, HolderSet<Biome>> codec(
      Instance<ConcentricRingsStructurePlacement> arg0_m8eb355d3a921f8e4
   ) {
      P5<Mu<ConcentricRingsStructurePlacement>, Vec3i, StructurePlacement.FrequencyReductionMethod, Float, Integer, Optional<StructurePlacement.ExclusionZone>> local1_1_m8eb355d3a921f8e4 = placementCodec(
         arg0_m8eb355d3a921f8e4
      );
      P4<Mu<ConcentricRingsStructurePlacement>, Integer, Integer, Integer, HolderSet<Biome>> local2_2_m8eb355d3a921f8e4 = arg0_m8eb355d3a921f8e4.group(
         Codec.intRange(0, 1023).fieldOf("distance").forGetter(ConcentricRingsStructurePlacement::distance),
         Codec.intRange(0, 1023).fieldOf("spread").forGetter(ConcentricRingsStructurePlacement::spread),
         Codec.intRange(1, 4095).fieldOf("count").forGetter(ConcentricRingsStructurePlacement::count),
         RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("preferred_biomes").forGetter(ConcentricRingsStructurePlacement::preferredBiomes)
      );
      return new P9<>(
         local1_1_m8eb355d3a921f8e4.t1(),
         local1_1_m8eb355d3a921f8e4.t2(),
         local1_1_m8eb355d3a921f8e4.t3(),
         local1_1_m8eb355d3a921f8e4.t4(),
         local1_1_m8eb355d3a921f8e4.t5(),
         local2_2_m8eb355d3a921f8e4.t1(),
         local2_2_m8eb355d3a921f8e4.t2(),
         local2_2_m8eb355d3a921f8e4.t3(),
         local2_2_m8eb355d3a921f8e4.t4()
      );
   }

   @Override
   protected boolean isPlacementChunk(ChunkGeneratorStructureState arg0_m8f43824777c9caee, int arg1_m8f43824777c9caee, int arg2_m8f43824777c9caee) {
      List<ChunkPos> local4_1_m8f43824777c9caee = arg0_m8f43824777c9caee.getRingPositionsFor(this);
      return local4_1_m8f43824777c9caee == null ? false : local4_1_m8f43824777c9caee.contains(new ChunkPos(arg1_m8f43824777c9caee, arg2_m8f43824777c9caee));
   }

   public ConcentricRingsStructurePlacement(
      Vec3i arg0_mf60847f7ec39f57d,
      StructurePlacement.FrequencyReductionMethod arg1_mf60847f7ec39f57d,
      float arg2_mf60847f7ec39f57d,
      int arg3_mf60847f7ec39f57d,
      Optional<StructurePlacement.ExclusionZone> arg4_mf60847f7ec39f57d,
      int arg5_mf60847f7ec39f57d,
      int arg6_mf60847f7ec39f57d,
      int arg7_mf60847f7ec39f57d,
      HolderSet<Biome> arg8_mf60847f7ec39f57d
   ) {
      super(arg0_mf60847f7ec39f57d, arg1_mf60847f7ec39f57d, arg2_mf60847f7ec39f57d, arg3_mf60847f7ec39f57d, arg4_mf60847f7ec39f57d);
      this.distance = arg5_mf60847f7ec39f57d;
      this.spread = arg6_mf60847f7ec39f57d;
      this.count = arg7_mf60847f7ec39f57d;
      this.preferredBiomes = arg8_mf60847f7ec39f57d;
   }

   public HolderSet<Biome> preferredBiomes() {
      return this.preferredBiomes;
   }

   public int spread() {
      return this.spread;
   }

   @Override
   public StructurePlacementType<?> type() {
      return StructurePlacementType.CONCENTRIC_RINGS;
   }

   public int count() {
      return this.count;
   }

   public int distance() {
      return this.distance;
   }

   public ConcentricRingsStructurePlacement(
      int arg0_mdb02c79c1ee099c1, int arg1_mdb02c79c1ee099c1, int arg2_mdb02c79c1ee099c1, HolderSet<Biome> arg3_mdb02c79c1ee099c1
   ) {
      this(
         Vec3i.ZERO,
         StructurePlacement.FrequencyReductionMethod.DEFAULT,
         1.0F,
         0,
         Optional.empty(),
         arg0_mdb02c79c1ee099c1,
         arg1_mdb02c79c1ee099c1,
         arg2_mdb02c79c1ee099c1,
         arg3_mdb02c79c1ee099c1
      );
   }
}
