package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class OceanMonumentStructure extends Structure {
   public static final MapCodec<OceanMonumentStructure> CODEC = simpleCodec(OceanMonumentStructure::new);

   private static StructurePiece createTopPiece(ChunkPos arg0_me62b094039e1eeb9, WorldgenRandom arg1_me62b094039e1eeb9) {
      int local2_1_me62b094039e1eeb9 = arg0_me62b094039e1eeb9.getMinBlockX() - 29;
      int local3_2_me62b094039e1eeb9 = arg0_me62b094039e1eeb9.getMinBlockZ() - 29;
      Direction local4_3_me62b094039e1eeb9 = Direction.Plane.HORIZONTAL.getRandomDirection(arg1_me62b094039e1eeb9);
      return new OceanMonumentPieces.MonumentBuilding(
         arg1_me62b094039e1eeb9, local2_1_me62b094039e1eeb9, local3_2_me62b094039e1eeb9, local4_3_me62b094039e1eeb9
      );
   }

   @Override
   public StructureType<?> type() {
      return StructureType.OCEAN_MONUMENT;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_m9dd5ab83653cecfd) {
      int local2_1_m9dd5ab83653cecfd = arg0_m9dd5ab83653cecfd.chunkPos().getBlockX(9);
      int local3_2_m9dd5ab83653cecfd = arg0_m9dd5ab83653cecfd.chunkPos().getBlockZ(9);

      for (Holder<Biome> local5_4_m9dd5ab83653cecfd : arg0_m9dd5ab83653cecfd.biomeSource()
         .getBiomesWithin(
            local2_1_m9dd5ab83653cecfd,
            arg0_m9dd5ab83653cecfd.chunkGenerator().getSeaLevel(),
            local3_2_m9dd5ab83653cecfd,
            29,
            arg0_m9dd5ab83653cecfd.randomState().sampler()
         )) {
         if (!local5_4_m9dd5ab83653cecfd.is(BiomeTags.REQUIRED_OCEAN_MONUMENT_SURROUNDING)) {
            return Optional.empty();
         }
      }

      return onTopOfChunkCenter(
         arg0_m9dd5ab83653cecfd, Heightmap.Types.OCEAN_FLOOR_WG, arg1_m0268bb74d5816d4c -> generatePieces(arg1_m0268bb74d5816d4c, arg0_m9dd5ab83653cecfd)
      );
   }

   private static void generatePieces(StructurePiecesBuilder arg0_m5deb2b33551d711c, Structure.GenerationContext arg1_m5deb2b33551d711c) {
      arg0_m5deb2b33551d711c.addPiece(createTopPiece(arg1_m5deb2b33551d711c.chunkPos(), arg1_m5deb2b33551d711c.random()));
   }

   public OceanMonumentStructure(Structure.StructureSettings arg0_m66ff5c4e0f55ec83) {
      super(arg0_m66ff5c4e0f55ec83);
   }

   public static PiecesContainer regeneratePiecesAfterLoad(ChunkPos arg0_m7baca565f89c736b, long arg1_m7baca565f89c736b, PiecesContainer arg2_m7baca565f89c736b) {
      if (arg2_m7baca565f89c736b.isEmpty()) {
         return arg2_m7baca565f89c736b;
      }

      WorldgenRandom local4_2_m7baca565f89c736b = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
      local4_2_m7baca565f89c736b.setLargeFeatureSeed(arg1_m7baca565f89c736b, arg0_m7baca565f89c736b.x, arg0_m7baca565f89c736b.z);
      StructurePiece local5_3_m7baca565f89c736b = arg2_m7baca565f89c736b.pieces().get(0);
      BoundingBox local6_4_m7baca565f89c736b = local5_3_m7baca565f89c736b.getBoundingBox();
      int local7_5_m7baca565f89c736b = local6_4_m7baca565f89c736b.minX();
      int local8_6_m7baca565f89c736b = local6_4_m7baca565f89c736b.minZ();
      Direction local9_7_m7baca565f89c736b = Direction.Plane.HORIZONTAL.getRandomDirection(local4_2_m7baca565f89c736b);
      Direction local10_8_m7baca565f89c736b = Objects.requireNonNullElse(local5_3_m7baca565f89c736b.getOrientation(), local9_7_m7baca565f89c736b);
      StructurePiece local11_9_m7baca565f89c736b = new OceanMonumentPieces.MonumentBuilding(
         local4_2_m7baca565f89c736b, local7_5_m7baca565f89c736b, local8_6_m7baca565f89c736b, local10_8_m7baca565f89c736b
      );
      StructurePiecesBuilder local12_10_m7baca565f89c736b = new StructurePiecesBuilder();
      local12_10_m7baca565f89c736b.addPiece(local11_9_m7baca565f89c736b);
      return local12_10_m7baca565f89c736b.build();
   }
}
