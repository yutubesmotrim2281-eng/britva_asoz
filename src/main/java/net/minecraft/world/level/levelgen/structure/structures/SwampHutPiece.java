package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class SwampHutPiece extends ScatteredFeaturePiece {
   private boolean spawnedWitch;
   private boolean spawnedCat;

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m7e43f62fe18fd69c, CompoundTag arg1_m7e43f62fe18fd69c) {
      super.addAdditionalSaveData(arg0_m7e43f62fe18fd69c, arg1_m7e43f62fe18fd69c);
      arg1_m7e43f62fe18fd69c.putBoolean("Witch", this.spawnedWitch);
      arg1_m7e43f62fe18fd69c.putBoolean("Cat", this.spawnedCat);
   }

   @Override
   public void postProcess(
      WorldGenLevel arg0_me499fae519a05ab6,
      StructureManager arg1_me499fae519a05ab6,
      ChunkGenerator arg2_me499fae519a05ab6,
      RandomSource arg3_me499fae519a05ab6,
      BoundingBox arg4_me499fae519a05ab6,
      ChunkPos arg5_me499fae519a05ab6,
      BlockPos arg6_me499fae519a05ab6
   ) {
      if (this.updateAverageGroundHeight(arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 0)) {
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            1,
            1,
            1,
            5,
            1,
            7,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            1,
            4,
            2,
            5,
            4,
            7,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            2,
            1,
            0,
            4,
            1,
            0,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            2,
            2,
            2,
            3,
            3,
            2,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            1,
            2,
            3,
            1,
            3,
            6,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            5,
            2,
            3,
            5,
            3,
            6,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6,
            arg4_me499fae519a05ab6,
            2,
            2,
            7,
            4,
            3,
            7,
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            Blocks.SPRUCE_PLANKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 1, 0, 2, 1, 3, 2, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false
         );
         this.generateBox(
            arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 5, 0, 2, 5, 3, 2, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false
         );
         this.generateBox(
            arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 1, 0, 7, 1, 3, 7, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false
         );
         this.generateBox(
            arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 5, 0, 7, 5, 3, 7, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false
         );
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.OAK_FENCE.defaultBlockState(), 2, 3, 2, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.OAK_FENCE.defaultBlockState(), 3, 3, 7, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.AIR.defaultBlockState(), 1, 3, 4, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.AIR.defaultBlockState(), 5, 3, 4, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.AIR.defaultBlockState(), 5, 3, 5, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.POTTED_RED_MUSHROOM.defaultBlockState(), 1, 3, 5, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.CRAFTING_TABLE.defaultBlockState(), 3, 2, 6, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.CAULDRON.defaultBlockState(), 4, 2, 6, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.OAK_FENCE.defaultBlockState(), 1, 2, 1, arg4_me499fae519a05ab6);
         this.placeBlock(arg0_me499fae519a05ab6, Blocks.OAK_FENCE.defaultBlockState(), 5, 2, 1, arg4_me499fae519a05ab6);
         BlockState local8_1_me499fae519a05ab6 = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
         BlockState local9_2_me499fae519a05ab6 = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
         BlockState local10_3_me499fae519a05ab6 = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
         BlockState local11_4_me499fae519a05ab6 = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
         this.generateBox(arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 0, 4, 1, 6, 4, 1, local8_1_me499fae519a05ab6, local8_1_me499fae519a05ab6, false);
         this.generateBox(arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 0, 4, 2, 0, 4, 7, local9_2_me499fae519a05ab6, local9_2_me499fae519a05ab6, false);
         this.generateBox(arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 6, 4, 2, 6, 4, 7, local10_3_me499fae519a05ab6, local10_3_me499fae519a05ab6, false);
         this.generateBox(arg0_me499fae519a05ab6, arg4_me499fae519a05ab6, 0, 4, 8, 6, 4, 8, local11_4_me499fae519a05ab6, local11_4_me499fae519a05ab6, false);
         this.placeBlock(
            arg0_me499fae519a05ab6, local8_1_me499fae519a05ab6.setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT), 0, 4, 1, arg4_me499fae519a05ab6
         );
         this.placeBlock(arg0_me499fae519a05ab6, local8_1_me499fae519a05ab6.setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT), 6, 4, 1, arg4_me499fae519a05ab6);
         this.placeBlock(
            arg0_me499fae519a05ab6, local11_4_me499fae519a05ab6.setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT), 0, 4, 8, arg4_me499fae519a05ab6
         );
         this.placeBlock(
            arg0_me499fae519a05ab6, local11_4_me499fae519a05ab6.setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT), 6, 4, 8, arg4_me499fae519a05ab6
         );

         for (int local12_5_me499fae519a05ab6 = 2; local12_5_me499fae519a05ab6 <= 7; local12_5_me499fae519a05ab6 += 5) {
            for (int local13_6_me499fae519a05ab6 = 1; local13_6_me499fae519a05ab6 <= 5; local13_6_me499fae519a05ab6 += 4) {
               this.fillColumnDown(
                  arg0_me499fae519a05ab6,
                  Blocks.OAK_LOG.defaultBlockState(),
                  local13_6_me499fae519a05ab6,
                  -1,
                  local12_5_me499fae519a05ab6,
                  arg4_me499fae519a05ab6
               );
            }
         }

         if (!this.spawnedWitch) {
            BlockPos local12_9_me499fae519a05ab6 = this.getWorldPos(2, 2, 5);
            if (arg4_me499fae519a05ab6.isInside(local12_9_me499fae519a05ab6)) {
               this.spawnedWitch = true;
               Witch local13_10_me499fae519a05ab6 = EntityType.WITCH.create(arg0_me499fae519a05ab6.getLevel(), EntitySpawnReason.STRUCTURE);
               if (local13_10_me499fae519a05ab6 != null) {
                  local13_10_me499fae519a05ab6.setPersistenceRequired();
                  local13_10_me499fae519a05ab6.moveTo(
                     local12_9_me499fae519a05ab6.getX() + 0.5, local12_9_me499fae519a05ab6.getY(), local12_9_me499fae519a05ab6.getZ() + 0.5, 0.0F, 0.0F
                  );
                  local13_10_me499fae519a05ab6.finalizeSpawn(
                     arg0_me499fae519a05ab6, arg0_me499fae519a05ab6.getCurrentDifficultyAt(local12_9_me499fae519a05ab6), EntitySpawnReason.STRUCTURE, null
                  );
                  arg0_me499fae519a05ab6.addFreshEntityWithPassengers(local13_10_me499fae519a05ab6);
               }
            }
         }

         this.spawnCat(arg0_me499fae519a05ab6, arg4_me499fae519a05ab6);
      }
   }

   public SwampHutPiece(RandomSource arg0_m66cee79ee403c73e, int arg1_m66cee79ee403c73e, int arg2_m66cee79ee403c73e) {
      super(StructurePieceType.SWAMPLAND_HUT, arg1_m66cee79ee403c73e, 64, arg2_m66cee79ee403c73e, 7, 7, 9, getRandomHorizontalDirection(arg0_m66cee79ee403c73e));
   }

   public SwampHutPiece(CompoundTag arg0_m7d9e2a89ba9e9dbe) {
      super(StructurePieceType.SWAMPLAND_HUT, arg0_m7d9e2a89ba9e9dbe);
      this.spawnedWitch = arg0_m7d9e2a89ba9e9dbe.getBoolean("Witch");
      this.spawnedCat = arg0_m7d9e2a89ba9e9dbe.getBoolean("Cat");
   }

   private void spawnCat(ServerLevelAccessor arg0_m050d9e62c2b15f98, BoundingBox arg1_m050d9e62c2b15f98) {
      if (!this.spawnedCat) {
         BlockPos local3_1_m050d9e62c2b15f98 = this.getWorldPos(2, 2, 5);
         if (arg1_m050d9e62c2b15f98.isInside(local3_1_m050d9e62c2b15f98)) {
            this.spawnedCat = true;
            Cat local4_2_m050d9e62c2b15f98 = EntityType.CAT.create(arg0_m050d9e62c2b15f98.getLevel(), EntitySpawnReason.STRUCTURE);
            if (local4_2_m050d9e62c2b15f98 != null) {
               local4_2_m050d9e62c2b15f98.setPersistenceRequired();
               local4_2_m050d9e62c2b15f98.moveTo(
                  local3_1_m050d9e62c2b15f98.getX() + 0.5, local3_1_m050d9e62c2b15f98.getY(), local3_1_m050d9e62c2b15f98.getZ() + 0.5, 0.0F, 0.0F
               );
               local4_2_m050d9e62c2b15f98.finalizeSpawn(
                  arg0_m050d9e62c2b15f98, arg0_m050d9e62c2b15f98.getCurrentDifficultyAt(local3_1_m050d9e62c2b15f98), EntitySpawnReason.STRUCTURE, null
               );
               arg0_m050d9e62c2b15f98.addFreshEntityWithPassengers(local4_2_m050d9e62c2b15f98);
            }
         }
      }
   }
}
