package net.minecraft.world.level.levelgen.structure;

import java.util.Optional;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public abstract class SinglePieceStructure extends Structure {
   private final SinglePieceStructure.PieceConstructor constructor;
   private final int width;
   private final int depth;

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_me48ac6ca80249c13) {
      return getLowestY(arg0_me48ac6ca80249c13, this.width, this.depth) < arg0_me48ac6ca80249c13.chunkGenerator().getSeaLevel()
         ? Optional.empty()
         : onTopOfChunkCenter(
            arg0_me48ac6ca80249c13,
            Heightmap.Types.WORLD_SURFACE_WG,
            arg1_m340f2f06c9ca568f -> this.generatePieces(arg1_m340f2f06c9ca568f, arg0_me48ac6ca80249c13)
         );
   }

   protected SinglePieceStructure(
      SinglePieceStructure.PieceConstructor arg0_md3c3f98c18feca9c,
      int arg1_md3c3f98c18feca9c,
      int arg2_md3c3f98c18feca9c,
      Structure.StructureSettings arg3_md3c3f98c18feca9c
   ) {
      super(arg3_md3c3f98c18feca9c);
      this.constructor = arg0_md3c3f98c18feca9c;
      this.width = arg1_md3c3f98c18feca9c;
      this.depth = arg2_md3c3f98c18feca9c;
   }

   private void generatePieces(StructurePiecesBuilder arg0_m669ef9d3964f3d5e, Structure.GenerationContext arg1_m669ef9d3964f3d5e) {
      ChunkPos local3_1_m669ef9d3964f3d5e = arg1_m669ef9d3964f3d5e.chunkPos();
      arg0_m669ef9d3964f3d5e.addPiece(
         this.constructor.construct(arg1_m669ef9d3964f3d5e.random(), local3_1_m669ef9d3964f3d5e.getMinBlockX(), local3_1_m669ef9d3964f3d5e.getMinBlockZ())
      );
   }

   @FunctionalInterface
   protected interface PieceConstructor {
      StructurePiece construct(WorldgenRandom var1, int var2, int var3);
   }
}
