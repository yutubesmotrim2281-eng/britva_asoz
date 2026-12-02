package net.minecraft.world.level.levelgen.structure.structures;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class DesertPyramidPiece extends ScatteredFeaturePiece {
   public static final int WIDTH = 21;
   public static final int DEPTH = 21;
   private final boolean[] hasPlacedChest = new boolean[4];
   private final List<BlockPos> potentialSuspiciousSandWorldPositions = new ArrayList<>();
   private BlockPos randomCollapsedRoofPos = BlockPos.ZERO;

   public DesertPyramidPiece(CompoundTag arg0_m25d83fe95afd51e8) {
      super(StructurePieceType.DESERT_PYRAMID_PIECE, arg0_m25d83fe95afd51e8);
      this.hasPlacedChest[0] = arg0_m25d83fe95afd51e8.getBoolean("hasPlacedChest0");
      this.hasPlacedChest[1] = arg0_m25d83fe95afd51e8.getBoolean("hasPlacedChest1");
      this.hasPlacedChest[2] = arg0_m25d83fe95afd51e8.getBoolean("hasPlacedChest2");
      this.hasPlacedChest[3] = arg0_m25d83fe95afd51e8.getBoolean("hasPlacedChest3");
   }

   private void placeSand(int arg0_m10e921fb30a1b5eb, int arg1_m10e921fb30a1b5eb, int arg2_m10e921fb30a1b5eb) {
      BlockPos local4_1_m10e921fb30a1b5eb = this.getWorldPos(arg0_m10e921fb30a1b5eb, arg1_m10e921fb30a1b5eb, arg2_m10e921fb30a1b5eb);
      this.potentialSuspiciousSandWorldPositions.add(local4_1_m10e921fb30a1b5eb);
   }

   private void addCellarRoom(BlockPos arg0_m71c38042b6a34e51, WorldGenLevel arg1_m71c38042b6a34e51, BoundingBox arg2_m71c38042b6a34e51) {
      int local4_1_m71c38042b6a34e51 = arg0_m71c38042b6a34e51.getX();
      int local5_2_m71c38042b6a34e51 = arg0_m71c38042b6a34e51.getY();
      int local6_3_m71c38042b6a34e51 = arg0_m71c38042b6a34e51.getZ();
      BlockState local7_4_m71c38042b6a34e51 = Blocks.CUT_SANDSTONE.defaultBlockState();
      BlockState local8_5_m71c38042b6a34e51 = Blocks.CHISELED_SANDSTONE.defaultBlockState();
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 + 2,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 + 2,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 - 2,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 + 3,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 + 3,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 + 2,
         local8_5_m71c38042b6a34e51,
         local8_5_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 + 2,
         local8_5_m71c38042b6a34e51,
         local8_5_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 - 2,
         local8_5_m71c38042b6a34e51,
         local8_5_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 + 3,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 + 3,
         local8_5_m71c38042b6a34e51,
         local8_5_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         -1,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 - 3,
         -1,
         local6_3_m71c38042b6a34e51 + 2,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 3,
         -1,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 + 3,
         -1,
         local6_3_m71c38042b6a34e51 + 2,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         -1,
         local6_3_m71c38042b6a34e51 - 3,
         local4_1_m71c38042b6a34e51 + 3,
         -1,
         local6_3_m71c38042b6a34e51 - 2,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.generateBox(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         -1,
         local6_3_m71c38042b6a34e51 + 3,
         local4_1_m71c38042b6a34e51 + 3,
         -1,
         local6_3_m71c38042b6a34e51 + 3,
         local7_4_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         true
      );
      this.placeSandBox(
         local4_1_m71c38042b6a34e51 - 2,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 - 2,
         local4_1_m71c38042b6a34e51 + 2,
         local5_2_m71c38042b6a34e51 + 3,
         local6_3_m71c38042b6a34e51 + 2
      );
      this.placeCollapsedRoof(
         arg1_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 2,
         local5_2_m71c38042b6a34e51 + 4,
         local6_3_m71c38042b6a34e51 - 2,
         local4_1_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51 + 2
      );
      BlockState local9_6_m71c38042b6a34e51 = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
      BlockState local10_7_m71c38042b6a34e51 = Blocks.BLUE_TERRACOTTA.defaultBlockState();
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local10_7_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 1,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 - 1,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 1,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 + 1,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 1,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 - 1,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 1,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 + 1,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 2,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 2,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 + 2,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 - 2,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 3,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeSand(local4_1_m71c38042b6a34e51 + 3, local5_2_m71c38042b6a34e51 + 1, local6_3_m71c38042b6a34e51);
      this.placeSand(local4_1_m71c38042b6a34e51 + 3, local5_2_m71c38042b6a34e51 + 2, local6_3_m71c38042b6a34e51);
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 4,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local8_5_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 + 4,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 3,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeSand(local4_1_m71c38042b6a34e51 - 3, local5_2_m71c38042b6a34e51 + 1, local6_3_m71c38042b6a34e51);
      this.placeSand(local4_1_m71c38042b6a34e51 - 3, local5_2_m71c38042b6a34e51 + 2, local6_3_m71c38042b6a34e51);
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 4,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local8_5_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51 - 4,
         local5_2_m71c38042b6a34e51 + 2,
         local6_3_m71c38042b6a34e51,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 + 3,
         arg2_m71c38042b6a34e51
      );
      this.placeSand(local4_1_m71c38042b6a34e51, local5_2_m71c38042b6a34e51 + 1, local6_3_m71c38042b6a34e51 + 3);
      this.placeSand(local4_1_m71c38042b6a34e51, local5_2_m71c38042b6a34e51 + 2, local6_3_m71c38042b6a34e51 + 3);
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local9_6_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51,
         local5_2_m71c38042b6a34e51,
         local6_3_m71c38042b6a34e51 - 3,
         arg2_m71c38042b6a34e51
      );
      this.placeSand(local4_1_m71c38042b6a34e51, local5_2_m71c38042b6a34e51 + 1, local6_3_m71c38042b6a34e51 - 3);
      this.placeSand(local4_1_m71c38042b6a34e51, local5_2_m71c38042b6a34e51 + 2, local6_3_m71c38042b6a34e51 - 3);
      this.placeBlock(
         arg1_m71c38042b6a34e51,
         local7_4_m71c38042b6a34e51,
         local4_1_m71c38042b6a34e51,
         local5_2_m71c38042b6a34e51 + 1,
         local6_3_m71c38042b6a34e51 - 4,
         arg2_m71c38042b6a34e51
      );
      this.placeBlock(
         arg1_m71c38042b6a34e51, local8_5_m71c38042b6a34e51, local4_1_m71c38042b6a34e51, -2, local6_3_m71c38042b6a34e51 - 4, arg2_m71c38042b6a34e51
      );
   }

   private void addCellar(WorldGenLevel arg0_mb08e90fbd7cdc7d6, BoundingBox arg1_mb08e90fbd7cdc7d6) {
      BlockPos local3_1_mb08e90fbd7cdc7d6 = new BlockPos(16, -4, 13);
      this.addCellarStairs(local3_1_mb08e90fbd7cdc7d6, arg0_mb08e90fbd7cdc7d6, arg1_mb08e90fbd7cdc7d6);
      this.addCellarRoom(local3_1_mb08e90fbd7cdc7d6, arg0_mb08e90fbd7cdc7d6, arg1_mb08e90fbd7cdc7d6);
   }

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_mf3384ae692b9bf86, CompoundTag arg1_mf3384ae692b9bf86) {
      super.addAdditionalSaveData(arg0_mf3384ae692b9bf86, arg1_mf3384ae692b9bf86);
      arg1_mf3384ae692b9bf86.putBoolean("hasPlacedChest0", this.hasPlacedChest[0]);
      arg1_mf3384ae692b9bf86.putBoolean("hasPlacedChest1", this.hasPlacedChest[1]);
      arg1_mf3384ae692b9bf86.putBoolean("hasPlacedChest2", this.hasPlacedChest[2]);
      arg1_mf3384ae692b9bf86.putBoolean("hasPlacedChest3", this.hasPlacedChest[3]);
   }

   public DesertPyramidPiece(RandomSource arg0_m8f94881f0288e31b, int arg1_m8f94881f0288e31b, int arg2_m8f94881f0288e31b) {
      super(
         StructurePieceType.DESERT_PYRAMID_PIECE,
         arg1_m8f94881f0288e31b,
         64,
         arg2_m8f94881f0288e31b,
         21,
         15,
         21,
         getRandomHorizontalDirection(arg0_m8f94881f0288e31b)
      );
   }

   private void addCellarStairs(BlockPos arg0_m17c1606201e10739, WorldGenLevel arg1_m17c1606201e10739, BoundingBox arg2_m17c1606201e10739) {
      int local4_1_m17c1606201e10739 = arg0_m17c1606201e10739.getX();
      int local5_2_m17c1606201e10739 = arg0_m17c1606201e10739.getY();
      int local6_3_m17c1606201e10739 = arg0_m17c1606201e10739.getZ();
      BlockState local7_4_m17c1606201e10739 = Blocks.SANDSTONE_STAIRS.defaultBlockState();
      this.placeBlock(arg1_m17c1606201e10739, local7_4_m17c1606201e10739.rotate(Rotation.COUNTERCLOCKWISE_90), 13, -1, 17, arg2_m17c1606201e10739);
      this.placeBlock(arg1_m17c1606201e10739, local7_4_m17c1606201e10739.rotate(Rotation.COUNTERCLOCKWISE_90), 14, -2, 17, arg2_m17c1606201e10739);
      this.placeBlock(arg1_m17c1606201e10739, local7_4_m17c1606201e10739.rotate(Rotation.COUNTERCLOCKWISE_90), 15, -3, 17, arg2_m17c1606201e10739);
      BlockState local8_5_m17c1606201e10739 = Blocks.SAND.defaultBlockState();
      BlockState local9_6_m17c1606201e10739 = Blocks.SANDSTONE.defaultBlockState();
      boolean local10_7_m17c1606201e10739 = arg1_m17c1606201e10739.getRandom().nextBoolean();
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 4,
         local5_2_m17c1606201e10739 + 4,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 3,
         local5_2_m17c1606201e10739 + 4,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 2,
         local5_2_m17c1606201e10739 + 4,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 1,
         local5_2_m17c1606201e10739 + 4,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739,
         local5_2_m17c1606201e10739 + 4,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 2,
         local5_2_m17c1606201e10739 + 3,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local10_7_m17c1606201e10739 ? local8_5_m17c1606201e10739 : local9_6_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 1,
         local5_2_m17c1606201e10739 + 3,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         !local10_7_m17c1606201e10739 ? local8_5_m17c1606201e10739 : local9_6_m17c1606201e10739,
         local4_1_m17c1606201e10739,
         local5_2_m17c1606201e10739 + 3,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739 - 1,
         local5_2_m17c1606201e10739 + 2,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local9_6_m17c1606201e10739,
         local4_1_m17c1606201e10739,
         local5_2_m17c1606201e10739 + 2,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
      this.placeBlock(
         arg1_m17c1606201e10739,
         local8_5_m17c1606201e10739,
         local4_1_m17c1606201e10739,
         local5_2_m17c1606201e10739 + 1,
         local6_3_m17c1606201e10739 + 4,
         arg2_m17c1606201e10739
      );
   }

   @Override
   public void postProcess(
      WorldGenLevel arg0_m1139895650023a47,
      StructureManager arg1_m1139895650023a47,
      ChunkGenerator arg2_m1139895650023a47,
      RandomSource arg3_m1139895650023a47,
      BoundingBox arg4_m1139895650023a47,
      ChunkPos arg5_m1139895650023a47,
      BlockPos arg6_m1139895650023a47
   ) {
      if (this.updateHeightPositionToLowestGroundHeight(arg0_m1139895650023a47, -arg3_m1139895650023a47.nextInt(3))) {
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            0,
            -4,
            0,
            this.width - 1,
            0,
            this.depth - 1,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );

         for (int local8_1_m1139895650023a47 = 1; local8_1_m1139895650023a47 <= 9; local8_1_m1139895650023a47++) {
            this.generateBox(
               arg0_m1139895650023a47,
               arg4_m1139895650023a47,
               local8_1_m1139895650023a47,
               local8_1_m1139895650023a47,
               local8_1_m1139895650023a47,
               this.width - 1 - local8_1_m1139895650023a47,
               local8_1_m1139895650023a47,
               this.depth - 1 - local8_1_m1139895650023a47,
               Blocks.SANDSTONE.defaultBlockState(),
               Blocks.SANDSTONE.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m1139895650023a47,
               arg4_m1139895650023a47,
               local8_1_m1139895650023a47 + 1,
               local8_1_m1139895650023a47,
               local8_1_m1139895650023a47 + 1,
               this.width - 2 - local8_1_m1139895650023a47,
               local8_1_m1139895650023a47,
               this.depth - 2 - local8_1_m1139895650023a47,
               Blocks.AIR.defaultBlockState(),
               Blocks.AIR.defaultBlockState(),
               false
            );
         }

         for (int local8_3_m1139895650023a47 = 0; local8_3_m1139895650023a47 < this.width; local8_3_m1139895650023a47++) {
            for (int local9_4_m1139895650023a47 = 0; local9_4_m1139895650023a47 < this.depth; local9_4_m1139895650023a47++) {
               int local10_5_m1139895650023a47 = -5;
               this.fillColumnDown(
                  arg0_m1139895650023a47,
                  Blocks.SANDSTONE.defaultBlockState(),
                  local8_3_m1139895650023a47,
                  -5,
                  local9_4_m1139895650023a47,
                  arg4_m1139895650023a47
               );
            }
         }

         BlockState local8_9_m1139895650023a47 = Blocks.SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
         BlockState local9_10_m1139895650023a47 = Blocks.SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
         BlockState local10_11_m1139895650023a47 = Blocks.SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
         BlockState local11_12_m1139895650023a47 = Blocks.SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 0, 0, 0, 4, 9, 4, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            1,
            10,
            1,
            3,
            10,
            3,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m1139895650023a47, local8_9_m1139895650023a47, 2, 10, 0, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local9_10_m1139895650023a47, 2, 10, 4, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local10_11_m1139895650023a47, 0, 10, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local11_12_m1139895650023a47, 4, 10, 2, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 5,
            0,
            0,
            this.width - 1,
            9,
            4,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.AIR.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 4,
            10,
            1,
            this.width - 2,
            10,
            3,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m1139895650023a47, local8_9_m1139895650023a47, this.width - 3, 10, 0, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local9_10_m1139895650023a47, this.width - 3, 10, 4, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local10_11_m1139895650023a47, this.width - 5, 10, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local11_12_m1139895650023a47, this.width - 1, 10, 2, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 8, 0, 0, 12, 4, 4, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 9, 1, 0, 11, 3, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 9, 1, 1, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 9, 2, 1, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 9, 3, 1, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 10, 3, 1, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 11, 3, 1, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 11, 2, 1, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 11, 1, 1, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 4, 1, 1, 8, 3, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 4, 1, 2, 8, 2, 2, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 12, 1, 1, 16, 3, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 12, 1, 2, 16, 2, 2, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            5,
            4,
            5,
            this.width - 6,
            4,
            this.depth - 6,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 9, 4, 9, 11, 4, 11, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            1,
            8,
            8,
            3,
            8,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            12,
            1,
            8,
            12,
            3,
            8,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            1,
            12,
            8,
            3,
            12,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            12,
            1,
            12,
            12,
            3,
            12,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            1,
            1,
            5,
            4,
            4,
            11,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 5,
            1,
            5,
            this.width - 2,
            4,
            11,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            6,
            7,
            9,
            6,
            7,
            11,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 7,
            7,
            9,
            this.width - 7,
            7,
            11,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            5,
            5,
            9,
            5,
            7,
            11,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 6,
            5,
            9,
            this.width - 6,
            7,
            11,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 5, 5, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 5, 6, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 6, 6, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), this.width - 6, 5, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), this.width - 6, 6, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), this.width - 7, 6, 10, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 2, 4, 4, 2, 6, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 3,
            4,
            4,
            this.width - 3,
            6,
            4,
            Blocks.AIR.defaultBlockState(),
            Blocks.AIR.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m1139895650023a47, local8_9_m1139895650023a47, 2, 4, 5, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local8_9_m1139895650023a47, 2, 3, 4, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local8_9_m1139895650023a47, this.width - 3, 4, 5, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local8_9_m1139895650023a47, this.width - 3, 3, 4, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 1, 1, 3, 2, 2, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 3,
            1,
            3,
            this.width - 2,
            2,
            3,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m1139895650023a47, Blocks.SANDSTONE.defaultBlockState(), 1, 1, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.SANDSTONE.defaultBlockState(), this.width - 2, 1, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.SANDSTONE_SLAB.defaultBlockState(), 1, 2, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.SANDSTONE_SLAB.defaultBlockState(), this.width - 2, 2, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local11_12_m1139895650023a47, 2, 1, 2, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, local10_11_m1139895650023a47, this.width - 3, 1, 2, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            4,
            3,
            5,
            4,
            3,
            17,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 5,
            3,
            5,
            this.width - 5,
            3,
            17,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 3, 1, 5, 4, 2, 16, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            this.width - 6,
            1,
            5,
            this.width - 5,
            2,
            16,
            Blocks.AIR.defaultBlockState(),
            Blocks.AIR.defaultBlockState(),
            false
         );

         for (int local12_13_m1139895650023a47 = 5; local12_13_m1139895650023a47 <= 17; local12_13_m1139895650023a47 += 2) {
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 4, 1, local12_13_m1139895650023a47, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 4, 2, local12_13_m1139895650023a47, arg4_m1139895650023a47);
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), this.width - 5, 1, local12_13_m1139895650023a47, arg4_m1139895650023a47
            );
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), this.width - 5, 2, local12_13_m1139895650023a47, arg4_m1139895650023a47
            );
         }

         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 7, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 8, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 9, 0, 9, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 11, 0, 9, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 8, 0, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 12, 0, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 7, 0, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 13, 0, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 9, 0, 11, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 11, 0, 11, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 12, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 13, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.BLUE_TERRACOTTA.defaultBlockState(), 10, 0, 10, arg4_m1139895650023a47);

         for (int local12_15_m1139895650023a47 = 0; local12_15_m1139895650023a47 <= this.width - 1; local12_15_m1139895650023a47 += this.width - 1) {
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 2, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 2, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 2, 3, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 3, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 3, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 3, 3, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 4, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 4, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 4, 3, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 5, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 5, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 5, 3, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 6, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 6, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 6, 3, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 7, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 7, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_15_m1139895650023a47, 7, 3, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 8, 1, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 8, 2, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_15_m1139895650023a47, 8, 3, arg4_m1139895650023a47);
         }

         for (int local12_17_m1139895650023a47 = 2; local12_17_m1139895650023a47 <= this.width - 3; local12_17_m1139895650023a47 += this.width - 3 - 2) {
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 - 1, 2, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47, 2, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 + 1, 2, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 - 1, 3, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47, 3, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 + 1, 3, 0, arg4_m1139895650023a47);
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47 - 1, 4, 0, arg4_m1139895650023a47
            );
            this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47, 4, 0, arg4_m1139895650023a47);
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47 + 1, 4, 0, arg4_m1139895650023a47
            );
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 - 1, 5, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47, 5, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 + 1, 5, 0, arg4_m1139895650023a47);
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47 - 1, 6, 0, arg4_m1139895650023a47
            );
            this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47, 6, 0, arg4_m1139895650023a47);
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47 + 1, 6, 0, arg4_m1139895650023a47
            );
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47 - 1, 7, 0, arg4_m1139895650023a47
            );
            this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47, 7, 0, arg4_m1139895650023a47);
            this.placeBlock(
               arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), local12_17_m1139895650023a47 + 1, 7, 0, arg4_m1139895650023a47
            );
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 - 1, 8, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47, 8, 0, arg4_m1139895650023a47);
            this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), local12_17_m1139895650023a47 + 1, 8, 0, arg4_m1139895650023a47);
         }

         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            4,
            0,
            12,
            6,
            0,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 8, 6, 0, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 12, 6, 0, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 9, 5, 0, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 10, 5, 0, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 11, 5, 0, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            -14,
            8,
            12,
            -11,
            12,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            -10,
            8,
            12,
            -10,
            12,
            Blocks.CHISELED_SANDSTONE.defaultBlockState(),
            Blocks.CHISELED_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            -9,
            8,
            12,
            -9,
            12,
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47,
            arg4_m1139895650023a47,
            8,
            -8,
            8,
            12,
            -1,
            12,
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 9, -11, 9, 11, -1, 11, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.placeBlock(arg0_m1139895650023a47, Blocks.STONE_PRESSURE_PLATE.defaultBlockState(), 10, -11, 10, arg4_m1139895650023a47);
         this.generateBox(
            arg0_m1139895650023a47, arg4_m1139895650023a47, 9, -13, 9, 11, -13, 11, Blocks.TNT.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 8, -11, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 8, -10, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 7, -10, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 7, -11, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 12, -11, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 12, -10, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 13, -10, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 13, -11, 10, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 10, -11, 8, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 10, -10, 8, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 10, -10, 7, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 10, -11, 7, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 10, -11, 12, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.AIR.defaultBlockState(), 10, -10, 12, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 10, -10, 13, arg4_m1139895650023a47);
         this.placeBlock(arg0_m1139895650023a47, Blocks.CUT_SANDSTONE.defaultBlockState(), 10, -11, 13, arg4_m1139895650023a47);

         for (Direction local13_20_m1139895650023a47 : Direction.Plane.HORIZONTAL) {
            if (!this.hasPlacedChest[local13_20_m1139895650023a47.get2DDataValue()]) {
               int local14_21_m1139895650023a47 = local13_20_m1139895650023a47.getStepX() * 2;
               int local15_22_m1139895650023a47 = local13_20_m1139895650023a47.getStepZ() * 2;
               this.hasPlacedChest[local13_20_m1139895650023a47.get2DDataValue()] = this.createChest(
                  arg0_m1139895650023a47,
                  arg4_m1139895650023a47,
                  arg3_m1139895650023a47,
                  10 + local14_21_m1139895650023a47,
                  -11,
                  10 + local15_22_m1139895650023a47,
                  BuiltInLootTables.DESERT_PYRAMID
               );
            }
         }

         this.addCellar(arg0_m1139895650023a47, arg4_m1139895650023a47);
      }
   }

   public BlockPos getRandomCollapsedRoofPos() {
      return this.randomCollapsedRoofPos;
   }

   private void placeCollapsedRoof(
      WorldGenLevel arg0_m60632202dc54b2ae,
      BoundingBox arg1_m60632202dc54b2ae,
      int arg2_m60632202dc54b2ae,
      int arg3_m60632202dc54b2ae,
      int arg4_m60632202dc54b2ae,
      int arg5_m60632202dc54b2ae,
      int arg6_m60632202dc54b2ae
   ) {
      for (int local8_1_m60632202dc54b2ae = arg2_m60632202dc54b2ae; local8_1_m60632202dc54b2ae <= arg5_m60632202dc54b2ae; local8_1_m60632202dc54b2ae++) {
         for (int local9_2_m60632202dc54b2ae = arg4_m60632202dc54b2ae; local9_2_m60632202dc54b2ae <= arg6_m60632202dc54b2ae; local9_2_m60632202dc54b2ae++) {
            this.placeCollapsedRoofPiece(
               arg0_m60632202dc54b2ae, local8_1_m60632202dc54b2ae, arg3_m60632202dc54b2ae, local9_2_m60632202dc54b2ae, arg1_m60632202dc54b2ae
            );
         }
      }

      RandomSource local8_5_m60632202dc54b2ae = RandomSource.create(arg0_m60632202dc54b2ae.getSeed())
         .forkPositional()
         .at(this.getWorldPos(arg2_m60632202dc54b2ae, arg3_m60632202dc54b2ae, arg4_m60632202dc54b2ae));
      int local9_6_m60632202dc54b2ae = local8_5_m60632202dc54b2ae.nextIntBetweenInclusive(arg2_m60632202dc54b2ae, arg5_m60632202dc54b2ae);
      int local10_7_m60632202dc54b2ae = local8_5_m60632202dc54b2ae.nextIntBetweenInclusive(arg4_m60632202dc54b2ae, arg6_m60632202dc54b2ae);
      this.randomCollapsedRoofPos = new BlockPos(
         this.getWorldX(local9_6_m60632202dc54b2ae, local10_7_m60632202dc54b2ae),
         this.getWorldY(arg3_m60632202dc54b2ae),
         this.getWorldZ(local9_6_m60632202dc54b2ae, local10_7_m60632202dc54b2ae)
      );
   }

   public List<BlockPos> getPotentialSuspiciousSandWorldPositions() {
      return this.potentialSuspiciousSandWorldPositions;
   }

   private void placeSandBox(
      int arg0_m647ac782dbd8d671,
      int arg1_m647ac782dbd8d671,
      int arg2_m647ac782dbd8d671,
      int arg3_m647ac782dbd8d671,
      int arg4_m647ac782dbd8d671,
      int arg5_m647ac782dbd8d671
   ) {
      for (int local7_1_m647ac782dbd8d671 = arg1_m647ac782dbd8d671; local7_1_m647ac782dbd8d671 <= arg4_m647ac782dbd8d671; local7_1_m647ac782dbd8d671++) {
         for (int local8_2_m647ac782dbd8d671 = arg0_m647ac782dbd8d671; local8_2_m647ac782dbd8d671 <= arg3_m647ac782dbd8d671; local8_2_m647ac782dbd8d671++) {
            for (int local9_3_m647ac782dbd8d671 = arg2_m647ac782dbd8d671; local9_3_m647ac782dbd8d671 <= arg5_m647ac782dbd8d671; local9_3_m647ac782dbd8d671++) {
               this.placeSand(local8_2_m647ac782dbd8d671, local7_1_m647ac782dbd8d671, local9_3_m647ac782dbd8d671);
            }
         }
      }
   }

   private void placeCollapsedRoofPiece(
      WorldGenLevel arg0_m784c3876d2dfdc55,
      int arg1_m784c3876d2dfdc55,
      int arg2_m784c3876d2dfdc55,
      int arg3_m784c3876d2dfdc55,
      BoundingBox arg4_m784c3876d2dfdc55
   ) {
      if (arg0_m784c3876d2dfdc55.getRandom().nextFloat() < 0.33F) {
         BlockState local6_1_m784c3876d2dfdc55 = Blocks.SANDSTONE.defaultBlockState();
         this.placeBlock(
            arg0_m784c3876d2dfdc55, local6_1_m784c3876d2dfdc55, arg1_m784c3876d2dfdc55, arg2_m784c3876d2dfdc55, arg3_m784c3876d2dfdc55, arg4_m784c3876d2dfdc55
         );
      } else {
         BlockState local6_4_m784c3876d2dfdc55 = Blocks.SAND.defaultBlockState();
         this.placeBlock(
            arg0_m784c3876d2dfdc55, local6_4_m784c3876d2dfdc55, arg1_m784c3876d2dfdc55, arg2_m784c3876d2dfdc55, arg3_m784c3876d2dfdc55, arg4_m784c3876d2dfdc55
         );
      }
   }
}
