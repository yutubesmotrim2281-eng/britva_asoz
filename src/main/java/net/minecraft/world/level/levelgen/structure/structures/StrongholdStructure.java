package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class StrongholdStructure extends Structure {
   public static final MapCodec<StrongholdStructure> CODEC = simpleCodec(StrongholdStructure::new);

   private static void generatePieces(StructurePiecesBuilder arg0_m424af6fa2b0145da, Structure.GenerationContext arg1_m424af6fa2b0145da) {
      int local2_1_m424af6fa2b0145da = 0;

      StrongholdPieces.StartPiece local3_2_m424af6fa2b0145da;
      do {
         arg0_m424af6fa2b0145da.clear();
         arg1_m424af6fa2b0145da.random()
            .setLargeFeatureSeed(
               arg1_m424af6fa2b0145da.seed() + local2_1_m424af6fa2b0145da++, arg1_m424af6fa2b0145da.chunkPos().x, arg1_m424af6fa2b0145da.chunkPos().z
            );
         StrongholdPieces.resetPieces();
         local3_2_m424af6fa2b0145da = new StrongholdPieces.StartPiece(
            arg1_m424af6fa2b0145da.random(), arg1_m424af6fa2b0145da.chunkPos().getBlockX(2), arg1_m424af6fa2b0145da.chunkPos().getBlockZ(2)
         );
         arg0_m424af6fa2b0145da.addPiece(local3_2_m424af6fa2b0145da);
         local3_2_m424af6fa2b0145da.addChildren(local3_2_m424af6fa2b0145da, arg0_m424af6fa2b0145da, arg1_m424af6fa2b0145da.random());
         List<StructurePiece> local4_3_m424af6fa2b0145da = local3_2_m424af6fa2b0145da.pendingChildren;

         while (!local4_3_m424af6fa2b0145da.isEmpty()) {
            int local5_4_m424af6fa2b0145da = arg1_m424af6fa2b0145da.random().nextInt(local4_3_m424af6fa2b0145da.size());
            StructurePiece local6_5_m424af6fa2b0145da = local4_3_m424af6fa2b0145da.remove(local5_4_m424af6fa2b0145da);
            local6_5_m424af6fa2b0145da.addChildren(local3_2_m424af6fa2b0145da, arg0_m424af6fa2b0145da, arg1_m424af6fa2b0145da.random());
         }

         arg0_m424af6fa2b0145da.moveBelowSeaLevel(
            arg1_m424af6fa2b0145da.chunkGenerator().getSeaLevel(), arg1_m424af6fa2b0145da.chunkGenerator().getMinY(), arg1_m424af6fa2b0145da.random(), 10
         );
      } while (arg0_m424af6fa2b0145da.isEmpty() || local3_2_m424af6fa2b0145da.portalRoomPiece == null);
   }

   @Override
   public StructureType<?> type() {
      return StructureType.STRONGHOLD;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_ma506ba0c3a28a137) {
      return Optional.of(
         new Structure.GenerationStub(
            arg0_ma506ba0c3a28a137.chunkPos().getWorldPosition(), arg1_mb6a1b698b6d292c4 -> generatePieces(arg1_mb6a1b698b6d292c4, arg0_ma506ba0c3a28a137)
         )
      );
   }

   public StrongholdStructure(Structure.StructureSettings arg0_m26727725cf744a4c) {
      super(arg0_m26727725cf744a4c);
   }
}
