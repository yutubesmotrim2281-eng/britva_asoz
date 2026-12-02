package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class ShipwreckStructure extends Structure {
   public static final MapCodec<ShipwreckStructure> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m998ff0128c6bd8fe -> arg0_m998ff0128c6bd8fe.group(
            settingsCodec(arg0_m998ff0128c6bd8fe), Codec.BOOL.fieldOf("is_beached").forGetter(arg0_m14ddb2729ed49eab -> arg0_m14ddb2729ed49eab.isBeached)
         )
         .apply(arg0_m998ff0128c6bd8fe, ShipwreckStructure::new)
   );
   public final boolean isBeached;

   public ShipwreckStructure(Structure.StructureSettings arg0_m84cb9378f4c5eff5, boolean arg1_m84cb9378f4c5eff5) {
      super(arg0_m84cb9378f4c5eff5);
      this.isBeached = arg1_m84cb9378f4c5eff5;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_mcdfe9734f2984d9f) {
      Heightmap.Types local2_3_mcdfe9734f2984d9f = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
      return onTopOfChunkCenter(
         arg0_mcdfe9734f2984d9f, local2_3_mcdfe9734f2984d9f, arg1_m4edaff6a9a832e57 -> this.generatePieces(arg1_m4edaff6a9a832e57, arg0_mcdfe9734f2984d9f)
      );
   }

   private void generatePieces(StructurePiecesBuilder arg0_m1444656acd6593f6, Structure.GenerationContext arg1_m1444656acd6593f6) {
      Rotation local3_1_m1444656acd6593f6 = Rotation.getRandom(arg1_m1444656acd6593f6.random());
      BlockPos local4_2_m1444656acd6593f6 = new BlockPos(arg1_m1444656acd6593f6.chunkPos().getMinBlockX(), 90, arg1_m1444656acd6593f6.chunkPos().getMinBlockZ());
      ShipwreckPieces.ShipwreckPiece local5_3_m1444656acd6593f6 = ShipwreckPieces.addRandomPiece(
         arg1_m1444656acd6593f6.structureTemplateManager(),
         local4_2_m1444656acd6593f6,
         local3_1_m1444656acd6593f6,
         arg0_m1444656acd6593f6,
         arg1_m1444656acd6593f6.random(),
         this.isBeached
      );
      if (local5_3_m1444656acd6593f6.isTooBigToFitInWorldGenRegion()) {
         BoundingBox local6_4_m1444656acd6593f6 = local5_3_m1444656acd6593f6.getBoundingBox();
         int local7_6_m1444656acd6593f6;
         if (this.isBeached) {
            int local8_5_m1444656acd6593f6 = Structure.getLowestY(
               arg1_m1444656acd6593f6,
               local6_4_m1444656acd6593f6.minX(),
               local6_4_m1444656acd6593f6.getXSpan(),
               local6_4_m1444656acd6593f6.minZ(),
               local6_4_m1444656acd6593f6.getZSpan()
            );
            local7_6_m1444656acd6593f6 = local5_3_m1444656acd6593f6.calculateBeachedPosition(local8_5_m1444656acd6593f6, arg1_m1444656acd6593f6.random());
         } else {
            local7_6_m1444656acd6593f6 = Structure.getMeanFirstOccupiedHeight(
               arg1_m1444656acd6593f6,
               local6_4_m1444656acd6593f6.minX(),
               local6_4_m1444656acd6593f6.getXSpan(),
               local6_4_m1444656acd6593f6.minZ(),
               local6_4_m1444656acd6593f6.getZSpan()
            );
         }

         local5_3_m1444656acd6593f6.adjustPositionHeight(local7_6_m1444656acd6593f6);
      }
   }

   @Override
   public StructureType<?> type() {
      return StructureType.SHIPWRECK;
   }
}
