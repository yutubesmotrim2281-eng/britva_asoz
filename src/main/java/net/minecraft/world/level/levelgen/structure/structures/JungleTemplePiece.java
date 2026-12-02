package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class JungleTemplePiece extends ScatteredFeaturePiece {
   public static final int WIDTH = 12;
   public static final int DEPTH = 15;
   private boolean placedMainChest;
   private boolean placedHiddenChest;
   private boolean placedTrap1;
   private boolean placedTrap2;
   private static final JungleTemplePiece.MossStoneSelector STONE_SELECTOR = new JungleTemplePiece.MossStoneSelector();

   @Override
   public void postProcess(
      WorldGenLevel arg0_mb48bfa4abe2025f2,
      StructureManager arg1_mb48bfa4abe2025f2,
      ChunkGenerator arg2_mb48bfa4abe2025f2,
      RandomSource arg3_mb48bfa4abe2025f2,
      BoundingBox arg4_mb48bfa4abe2025f2,
      ChunkPos arg5_mb48bfa4abe2025f2,
      BlockPos arg6_mb48bfa4abe2025f2
   ) {
      if (this.updateAverageGroundHeight(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 0)) {
         this.generateBox(
            arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 0, -4, 0, this.width - 1, 0, this.depth - 1, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR
         );
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 1, 2, 9, 2, 2, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 1, 12, 9, 2, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 1, 3, 2, 2, 11, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 9, 1, 3, 9, 2, 11, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 1, 3, 1, 10, 6, 1, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 1, 3, 13, 10, 6, 13, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 1, 3, 2, 1, 6, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 10, 3, 2, 10, 6, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 3, 2, 9, 3, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 6, 2, 9, 6, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 3, 7, 3, 8, 7, 11, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 8, 4, 7, 8, 10, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 3, 1, 3, 8, 2, 11);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 3, 6, 7, 3, 9);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 4, 2, 9, 5, 12);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 6, 5, 7, 6, 9);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 7, 6, 6, 7, 8);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 1, 2, 6, 2, 2);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 2, 12, 6, 2, 12);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 5, 1, 6, 5, 1);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 5, 13, 6, 5, 13);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.AIR.defaultBlockState(), 1, 5, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.AIR.defaultBlockState(), 10, 5, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.AIR.defaultBlockState(), 1, 5, 9, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.AIR.defaultBlockState(), 10, 5, 9, arg4_mb48bfa4abe2025f2);

         for (int local8_1_mb48bfa4abe2025f2 = 0; local8_1_mb48bfa4abe2025f2 <= 14; local8_1_mb48bfa4abe2025f2 += 14) {
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               2,
               4,
               local8_1_mb48bfa4abe2025f2,
               2,
               5,
               local8_1_mb48bfa4abe2025f2,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               4,
               4,
               local8_1_mb48bfa4abe2025f2,
               4,
               5,
               local8_1_mb48bfa4abe2025f2,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               7,
               4,
               local8_1_mb48bfa4abe2025f2,
               7,
               5,
               local8_1_mb48bfa4abe2025f2,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               9,
               4,
               local8_1_mb48bfa4abe2025f2,
               9,
               5,
               local8_1_mb48bfa4abe2025f2,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
         }

         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 6, 0, 6, 6, 0, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);

         for (int local8_3_mb48bfa4abe2025f2 = 0; local8_3_mb48bfa4abe2025f2 <= 11; local8_3_mb48bfa4abe2025f2 += 11) {
            for (int local9_4_mb48bfa4abe2025f2 = 2; local9_4_mb48bfa4abe2025f2 <= 12; local9_4_mb48bfa4abe2025f2 += 2) {
               this.generateBox(
                  arg0_mb48bfa4abe2025f2,
                  arg4_mb48bfa4abe2025f2,
                  local8_3_mb48bfa4abe2025f2,
                  4,
                  local9_4_mb48bfa4abe2025f2,
                  local8_3_mb48bfa4abe2025f2,
                  5,
                  local9_4_mb48bfa4abe2025f2,
                  false,
                  arg3_mb48bfa4abe2025f2,
                  STONE_SELECTOR
               );
            }

            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               local8_3_mb48bfa4abe2025f2,
               6,
               5,
               local8_3_mb48bfa4abe2025f2,
               6,
               5,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               local8_3_mb48bfa4abe2025f2,
               6,
               9,
               local8_3_mb48bfa4abe2025f2,
               6,
               9,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
         }

         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 7, 2, 2, 9, 2, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 9, 7, 2, 9, 9, 2, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, 7, 12, 2, 9, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 9, 7, 12, 9, 9, 12, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 9, 4, 4, 9, 4, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 7, 9, 4, 7, 9, 4, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 9, 10, 4, 9, 10, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 7, 9, 10, 7, 9, 10, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 9, 7, 6, 9, 7, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         BlockState local8_7_mb48bfa4abe2025f2 = Blocks.COBBLESTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
         BlockState local9_8_mb48bfa4abe2025f2 = Blocks.COBBLESTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
         BlockState local10_9_mb48bfa4abe2025f2 = Blocks.COBBLESTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
         BlockState local11_10_mb48bfa4abe2025f2 = Blocks.COBBLESTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 5, 9, 6, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 6, 9, 6, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local10_9_mb48bfa4abe2025f2, 5, 9, 8, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local10_9_mb48bfa4abe2025f2, 6, 9, 8, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 4, 0, 0, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 5, 0, 0, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 6, 0, 0, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 7, 0, 0, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 4, 1, 8, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 4, 2, 9, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 4, 3, 10, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 7, 1, 8, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 7, 2, 9, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local11_10_mb48bfa4abe2025f2, 7, 3, 10, arg4_mb48bfa4abe2025f2);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 1, 9, 4, 1, 9, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 7, 1, 9, 7, 1, 9, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 4, 1, 10, 7, 2, 10, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 5, 4, 5, 6, 4, 5, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local8_7_mb48bfa4abe2025f2, 4, 4, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local9_8_mb48bfa4abe2025f2, 7, 4, 5, arg4_mb48bfa4abe2025f2);

         for (int local12_11_mb48bfa4abe2025f2 = 0; local12_11_mb48bfa4abe2025f2 < 4; local12_11_mb48bfa4abe2025f2++) {
            this.placeBlock(
               arg0_mb48bfa4abe2025f2,
               local10_9_mb48bfa4abe2025f2,
               5,
               0 - local12_11_mb48bfa4abe2025f2,
               6 + local12_11_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2
            );
            this.placeBlock(
               arg0_mb48bfa4abe2025f2,
               local10_9_mb48bfa4abe2025f2,
               6,
               0 - local12_11_mb48bfa4abe2025f2,
               6 + local12_11_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2
            );
            this.generateAirBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               5,
               0 - local12_11_mb48bfa4abe2025f2,
               7 + local12_11_mb48bfa4abe2025f2,
               6,
               0 - local12_11_mb48bfa4abe2025f2,
               9 + local12_11_mb48bfa4abe2025f2
            );
         }

         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 1, -3, 12, 10, -1, 13);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 1, -3, 1, 3, -1, 13);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 1, -3, 1, 9, -1, 5);

         for (int local12_13_mb48bfa4abe2025f2 = 1; local12_13_mb48bfa4abe2025f2 <= 13; local12_13_mb48bfa4abe2025f2 += 2) {
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               1,
               -3,
               local12_13_mb48bfa4abe2025f2,
               1,
               -2,
               local12_13_mb48bfa4abe2025f2,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
         }

         for (int local12_15_mb48bfa4abe2025f2 = 2; local12_15_mb48bfa4abe2025f2 <= 12; local12_15_mb48bfa4abe2025f2 += 2) {
            this.generateBox(
               arg0_mb48bfa4abe2025f2,
               arg4_mb48bfa4abe2025f2,
               1,
               -1,
               local12_15_mb48bfa4abe2025f2,
               3,
               -1,
               local12_15_mb48bfa4abe2025f2,
               false,
               arg3_mb48bfa4abe2025f2,
               STONE_SELECTOR
            );
         }

         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 2, -2, 1, 5, -2, 1, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 7, -2, 1, 9, -2, 1, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 6, -3, 1, 6, -3, 1, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 6, -1, 1, 6, -1, 1, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(TripWireHookBlock.FACING, Direction.EAST).setValue(TripWireHookBlock.ATTACHED, true),
            1,
            -3,
            8,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(TripWireHookBlock.FACING, Direction.WEST).setValue(TripWireHookBlock.ATTACHED, true),
            4,
            -3,
            8,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE.defaultBlockState().setValue(TripWireBlock.EAST, true).setValue(TripWireBlock.WEST, true).setValue(TripWireBlock.ATTACHED, true),
            2,
            -3,
            8,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE.defaultBlockState().setValue(TripWireBlock.EAST, true).setValue(TripWireBlock.WEST, true).setValue(TripWireBlock.ATTACHED, true),
            3,
            -3,
            8,
            arg4_mb48bfa4abe2025f2
         );
         BlockState local12_17_mb48bfa4abe2025f2 = Blocks.REDSTONE_WIRE
            .defaultBlockState()
            .setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE)
            .setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 5, -3, 7, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 5, -3, 6, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 5, -3, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 5, -3, 4, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 5, -3, 3, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 5, -3, 2, arg4_mb48bfa4abe2025f2);
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.REDSTONE_WIRE.defaultBlockState().setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE).setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE),
            5,
            -3,
            1,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.REDSTONE_WIRE.defaultBlockState().setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE).setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE),
            4,
            -3,
            1,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 3, -3, 1, arg4_mb48bfa4abe2025f2);
         if (!this.placedTrap1) {
            this.placedTrap1 = this.createDispenser(
               arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, arg3_mb48bfa4abe2025f2, 3, -2, 1, Direction.NORTH, BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER
            );
         }

         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.VINE.defaultBlockState().setValue(VineBlock.SOUTH, true), 3, -2, 2, arg4_mb48bfa4abe2025f2);
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(TripWireHookBlock.FACING, Direction.NORTH).setValue(TripWireHookBlock.ATTACHED, true),
            7,
            -3,
            1,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(TripWireHookBlock.FACING, Direction.SOUTH).setValue(TripWireHookBlock.ATTACHED, true),
            7,
            -3,
            5,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE.defaultBlockState().setValue(TripWireBlock.NORTH, true).setValue(TripWireBlock.SOUTH, true).setValue(TripWireBlock.ATTACHED, true),
            7,
            -3,
            2,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE.defaultBlockState().setValue(TripWireBlock.NORTH, true).setValue(TripWireBlock.SOUTH, true).setValue(TripWireBlock.ATTACHED, true),
            7,
            -3,
            3,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.TRIPWIRE.defaultBlockState().setValue(TripWireBlock.NORTH, true).setValue(TripWireBlock.SOUTH, true).setValue(TripWireBlock.ATTACHED, true),
            7,
            -3,
            4,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.REDSTONE_WIRE.defaultBlockState().setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE).setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE),
            8,
            -3,
            6,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.REDSTONE_WIRE.defaultBlockState().setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE).setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE),
            9,
            -3,
            6,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.REDSTONE_WIRE.defaultBlockState().setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE).setValue(RedStoneWireBlock.SOUTH, RedstoneSide.UP),
            9,
            -3,
            5,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 9, -3, 4, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 9, -2, 4, arg4_mb48bfa4abe2025f2);
         if (!this.placedTrap2) {
            this.placedTrap2 = this.createDispenser(
               arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, arg3_mb48bfa4abe2025f2, 9, -2, 3, Direction.WEST, BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER
            );
         }

         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.VINE.defaultBlockState().setValue(VineBlock.EAST, true), 8, -1, 3, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.VINE.defaultBlockState().setValue(VineBlock.EAST, true), 8, -2, 3, arg4_mb48bfa4abe2025f2);
         if (!this.placedMainChest) {
            this.placedMainChest = this.createChest(
               arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, arg3_mb48bfa4abe2025f2, 8, -3, 3, BuiltInLootTables.JUNGLE_TEMPLE
            );
         }

         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 9, -3, 2, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 8, -3, 1, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 4, -3, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 5, -2, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 5, -1, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 6, -3, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 7, -2, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 7, -1, 5, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 8, -3, 5, arg4_mb48bfa4abe2025f2);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 9, -1, 1, 9, -1, 5, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateAirBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 8, -3, 8, 10, -1, 10);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 8, -2, 11, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 9, -2, 11, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 10, -2, 11, arg4_mb48bfa4abe2025f2);
         BlockState local13_21_mb48bfa4abe2025f2 = Blocks.LEVER
            .defaultBlockState()
            .setValue(LeverBlock.FACING, Direction.NORTH)
            .setValue(LeverBlock.FACE, AttachFace.WALL);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local13_21_mb48bfa4abe2025f2, 8, -2, 12, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local13_21_mb48bfa4abe2025f2, 9, -2, 12, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local13_21_mb48bfa4abe2025f2, 10, -2, 12, arg4_mb48bfa4abe2025f2);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 8, -3, 8, 8, -3, 10, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.generateBox(arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, 10, -3, 8, 10, -3, 10, false, arg3_mb48bfa4abe2025f2, STONE_SELECTOR);
         this.placeBlock(arg0_mb48bfa4abe2025f2, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 10, -2, 9, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 8, -2, 9, arg4_mb48bfa4abe2025f2);
         this.placeBlock(arg0_mb48bfa4abe2025f2, local12_17_mb48bfa4abe2025f2, 8, -2, 10, arg4_mb48bfa4abe2025f2);
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.REDSTONE_WIRE
               .defaultBlockState()
               .setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE)
               .setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE)
               .setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE)
               .setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE),
            10,
            -1,
            9,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2, Blocks.STICKY_PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.UP), 9, -2, 8, arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.STICKY_PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.WEST),
            10,
            -2,
            8,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2,
            Blocks.STICKY_PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.WEST),
            10,
            -1,
            8,
            arg4_mb48bfa4abe2025f2
         );
         this.placeBlock(
            arg0_mb48bfa4abe2025f2, Blocks.REPEATER.defaultBlockState().setValue(RepeaterBlock.FACING, Direction.NORTH), 10, -2, 10, arg4_mb48bfa4abe2025f2
         );
         if (!this.placedHiddenChest) {
            this.placedHiddenChest = this.createChest(
               arg0_mb48bfa4abe2025f2, arg4_mb48bfa4abe2025f2, arg3_mb48bfa4abe2025f2, 9, -3, 10, BuiltInLootTables.JUNGLE_TEMPLE
            );
         }
      }
   }

   public JungleTemplePiece(CompoundTag arg0_m0eefa8d4e79fcc90) {
      super(StructurePieceType.JUNGLE_PYRAMID_PIECE, arg0_m0eefa8d4e79fcc90);
      this.placedMainChest = arg0_m0eefa8d4e79fcc90.getBoolean("placedMainChest");
      this.placedHiddenChest = arg0_m0eefa8d4e79fcc90.getBoolean("placedHiddenChest");
      this.placedTrap1 = arg0_m0eefa8d4e79fcc90.getBoolean("placedTrap1");
      this.placedTrap2 = arg0_m0eefa8d4e79fcc90.getBoolean("placedTrap2");
   }

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m3e84a8957333c951, CompoundTag arg1_m3e84a8957333c951) {
      super.addAdditionalSaveData(arg0_m3e84a8957333c951, arg1_m3e84a8957333c951);
      arg1_m3e84a8957333c951.putBoolean("placedMainChest", this.placedMainChest);
      arg1_m3e84a8957333c951.putBoolean("placedHiddenChest", this.placedHiddenChest);
      arg1_m3e84a8957333c951.putBoolean("placedTrap1", this.placedTrap1);
      arg1_m3e84a8957333c951.putBoolean("placedTrap2", this.placedTrap2);
   }

   public JungleTemplePiece(RandomSource arg0_m9eeb4573c98ef18d, int arg1_m9eeb4573c98ef18d, int arg2_m9eeb4573c98ef18d) {
      super(
         StructurePieceType.JUNGLE_PYRAMID_PIECE,
         arg1_m9eeb4573c98ef18d,
         64,
         arg2_m9eeb4573c98ef18d,
         12,
         10,
         15,
         getRandomHorizontalDirection(arg0_m9eeb4573c98ef18d)
      );
   }

   static class MossStoneSelector extends StructurePiece.BlockSelector {
      @Override
      public void next(
         RandomSource arg0_m22cefb93f9c97b66,
         int arg1_m22cefb93f9c97b66,
         int arg2_m22cefb93f9c97b66,
         int arg3_m22cefb93f9c97b66,
         boolean arg4_m22cefb93f9c97b66
      ) {
         if (arg0_m22cefb93f9c97b66.nextFloat() < 0.4F) {
            this.next = Blocks.COBBLESTONE.defaultBlockState();
         } else {
            this.next = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
         }
      }
   }
}
