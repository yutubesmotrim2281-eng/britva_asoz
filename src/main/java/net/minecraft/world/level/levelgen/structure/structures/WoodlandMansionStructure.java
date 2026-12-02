package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class WoodlandMansionStructure extends Structure {
   public static final MapCodec<WoodlandMansionStructure> CODEC = simpleCodec(WoodlandMansionStructure::new);

   private void generatePieces(
      StructurePiecesBuilder arg0_mc19f5a7b540458d9,
      Structure.GenerationContext arg1_mc19f5a7b540458d9,
      BlockPos arg2_mc19f5a7b540458d9,
      Rotation arg3_mc19f5a7b540458d9
   ) {
      List<WoodlandMansionPieces.WoodlandMansionPiece> local5_1_mc19f5a7b540458d9 = Lists.newLinkedList();
      WoodlandMansionPieces.generateMansion(
         arg1_mc19f5a7b540458d9.structureTemplateManager(),
         arg2_mc19f5a7b540458d9,
         arg3_mc19f5a7b540458d9,
         local5_1_mc19f5a7b540458d9,
         arg1_mc19f5a7b540458d9.random()
      );
      local5_1_mc19f5a7b540458d9.forEach(arg0_mc19f5a7b540458d9::addPiece);
   }

   public WoodlandMansionStructure(Structure.StructureSettings arg0_mee6de9491727b3b9) {
      super(arg0_mee6de9491727b3b9);
   }

   @Override
   public void afterPlace(
      WorldGenLevel arg0_m3635910fa41df1c0,
      StructureManager arg1_m3635910fa41df1c0,
      ChunkGenerator arg2_m3635910fa41df1c0,
      RandomSource arg3_m3635910fa41df1c0,
      BoundingBox arg4_m3635910fa41df1c0,
      ChunkPos arg5_m3635910fa41df1c0,
      PiecesContainer arg6_m3635910fa41df1c0
   ) {
      BlockPos.MutableBlockPos local8_1_m3635910fa41df1c0 = new BlockPos.MutableBlockPos();
      int local9_2_m3635910fa41df1c0 = arg0_m3635910fa41df1c0.getMinY();
      BoundingBox local10_3_m3635910fa41df1c0 = arg6_m3635910fa41df1c0.calculateBoundingBox();
      int local11_4_m3635910fa41df1c0 = local10_3_m3635910fa41df1c0.minY();

      for (int local12_5_m3635910fa41df1c0 = arg4_m3635910fa41df1c0.minX();
         local12_5_m3635910fa41df1c0 <= arg4_m3635910fa41df1c0.maxX();
         local12_5_m3635910fa41df1c0++
      ) {
         for (int local13_6_m3635910fa41df1c0 = arg4_m3635910fa41df1c0.minZ();
            local13_6_m3635910fa41df1c0 <= arg4_m3635910fa41df1c0.maxZ();
            local13_6_m3635910fa41df1c0++
         ) {
            local8_1_m3635910fa41df1c0.set(local12_5_m3635910fa41df1c0, local11_4_m3635910fa41df1c0, local13_6_m3635910fa41df1c0);
            if (!arg0_m3635910fa41df1c0.isEmptyBlock(local8_1_m3635910fa41df1c0)
               && local10_3_m3635910fa41df1c0.isInside(local8_1_m3635910fa41df1c0)
               && arg6_m3635910fa41df1c0.isInsidePiece(local8_1_m3635910fa41df1c0)) {
               for (int local14_7_m3635910fa41df1c0 = local11_4_m3635910fa41df1c0 - 1;
                  local14_7_m3635910fa41df1c0 > local9_2_m3635910fa41df1c0;
                  local14_7_m3635910fa41df1c0--
               ) {
                  local8_1_m3635910fa41df1c0.setY(local14_7_m3635910fa41df1c0);
                  if (!arg0_m3635910fa41df1c0.isEmptyBlock(local8_1_m3635910fa41df1c0)
                     && !arg0_m3635910fa41df1c0.getBlockState(local8_1_m3635910fa41df1c0).liquid()) {
                     break;
                  }

                  arg0_m3635910fa41df1c0.setBlock(local8_1_m3635910fa41df1c0, Blocks.COBBLESTONE.defaultBlockState(), 2);
               }
            }
         }
      }
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_m59b1ce069af2d8af) {
      Rotation local2_1_m59b1ce069af2d8af = Rotation.getRandom(arg0_m59b1ce069af2d8af.random());
      BlockPos local3_2_m59b1ce069af2d8af = this.getLowestYIn5by5BoxOffset7Blocks(arg0_m59b1ce069af2d8af, local2_1_m59b1ce069af2d8af);
      return local3_2_m59b1ce069af2d8af.getY() < 60
         ? Optional.empty()
         : Optional.of(
            new Structure.GenerationStub(
               local3_2_m59b1ce069af2d8af,
               arg3_mca4f6859d65ca11d -> this.generatePieces(
                  arg3_mca4f6859d65ca11d, arg0_m59b1ce069af2d8af, local3_2_m59b1ce069af2d8af, local2_1_m59b1ce069af2d8af
               )
            )
         );
   }

   @Override
   public StructureType<?> type() {
      return StructureType.WOODLAND_MANSION;
   }
}
