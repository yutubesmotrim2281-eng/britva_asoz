package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class BuriedTreasurePieces {
   public static class BuriedTreasurePiece extends StructurePiece {
      private boolean isLiquid(BlockState arg0_maa0b0156b51b61ac) {
         return arg0_maa0b0156b51b61ac == Blocks.WATER.defaultBlockState() || arg0_maa0b0156b51b61ac == Blocks.LAVA.defaultBlockState();
      }

      public BuriedTreasurePiece(CompoundTag arg0_m04ba0d7cdbcba583) {
         super(StructurePieceType.BURIED_TREASURE_PIECE, arg0_m04ba0d7cdbcba583);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m81fee70a40324dc1,
         StructureManager arg1_m81fee70a40324dc1,
         ChunkGenerator arg2_m81fee70a40324dc1,
         RandomSource arg3_m81fee70a40324dc1,
         BoundingBox arg4_m81fee70a40324dc1,
         ChunkPos arg5_m81fee70a40324dc1,
         BlockPos arg6_m81fee70a40324dc1
      ) {
         int local8_1_m81fee70a40324dc1 = arg0_m81fee70a40324dc1.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, this.boundingBox.minX(), this.boundingBox.minZ());
         BlockPos.MutableBlockPos local9_2_m81fee70a40324dc1 = new BlockPos.MutableBlockPos(
            this.boundingBox.minX(), local8_1_m81fee70a40324dc1, this.boundingBox.minZ()
         );

         while (local9_2_m81fee70a40324dc1.getY() > arg0_m81fee70a40324dc1.getMinY()) {
            BlockState local10_3_m81fee70a40324dc1 = arg0_m81fee70a40324dc1.getBlockState(local9_2_m81fee70a40324dc1);
            BlockState local11_4_m81fee70a40324dc1 = arg0_m81fee70a40324dc1.getBlockState(local9_2_m81fee70a40324dc1.below());
            if (local11_4_m81fee70a40324dc1 == Blocks.SANDSTONE.defaultBlockState()
               || local11_4_m81fee70a40324dc1 == Blocks.STONE.defaultBlockState()
               || local11_4_m81fee70a40324dc1 == Blocks.ANDESITE.defaultBlockState()
               || local11_4_m81fee70a40324dc1 == Blocks.GRANITE.defaultBlockState()
               || local11_4_m81fee70a40324dc1 == Blocks.DIORITE.defaultBlockState()) {
               BlockState local12_8_m81fee70a40324dc1 = !local10_3_m81fee70a40324dc1.isAir() && !this.isLiquid(local10_3_m81fee70a40324dc1)
                  ? local10_3_m81fee70a40324dc1
                  : Blocks.SAND.defaultBlockState();

               for (Direction local16_10_m81fee70a40324dc1 : Direction.values()) {
                  BlockPos local17_11_m81fee70a40324dc1 = local9_2_m81fee70a40324dc1.relative(local16_10_m81fee70a40324dc1);
                  BlockState local18_12_m81fee70a40324dc1 = arg0_m81fee70a40324dc1.getBlockState(local17_11_m81fee70a40324dc1);
                  if (local18_12_m81fee70a40324dc1.isAir() || this.isLiquid(local18_12_m81fee70a40324dc1)) {
                     BlockPos local19_14_m81fee70a40324dc1 = local17_11_m81fee70a40324dc1.below();
                     BlockState local20_15_m81fee70a40324dc1 = arg0_m81fee70a40324dc1.getBlockState(local19_14_m81fee70a40324dc1);
                     if ((local20_15_m81fee70a40324dc1.isAir() || this.isLiquid(local20_15_m81fee70a40324dc1)) && local16_10_m81fee70a40324dc1 != Direction.UP) {
                        arg0_m81fee70a40324dc1.setBlock(local17_11_m81fee70a40324dc1, local11_4_m81fee70a40324dc1, 3);
                     } else {
                        arg0_m81fee70a40324dc1.setBlock(local17_11_m81fee70a40324dc1, local12_8_m81fee70a40324dc1, 3);
                     }
                  }
               }

               this.boundingBox = new BoundingBox(local9_2_m81fee70a40324dc1);
               this.createChest(
                  arg0_m81fee70a40324dc1, arg4_m81fee70a40324dc1, arg3_m81fee70a40324dc1, local9_2_m81fee70a40324dc1, BuiltInLootTables.BURIED_TREASURE, null
               );
               return;
            }

            local9_2_m81fee70a40324dc1.move(0, -1, 0);
         }
      }

      public BuriedTreasurePiece(BlockPos arg0_m4effa8131ff7c876) {
         super(StructurePieceType.BURIED_TREASURE_PIECE, 0, new BoundingBox(arg0_m4effa8131ff7c876));
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m465b0f9b1948f9f5, CompoundTag arg1_m465b0f9b1948f9f5) {
      }
   }
}
