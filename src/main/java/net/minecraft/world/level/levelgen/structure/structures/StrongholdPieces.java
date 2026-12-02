package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class StrongholdPieces {
   private static final int SMALL_DOOR_WIDTH = 3;
   private static final int SMALL_DOOR_HEIGHT = 3;
   private static final int MAX_DEPTH = 50;
   private static final int LOWEST_Y_POSITION = 10;
   private static final boolean CHECK_AIR = true;
   public static final int MAGIC_START_Y = 64;
   private static final StrongholdPieces.PieceWeight[] STRONGHOLD_PIECE_WEIGHTS = new StrongholdPieces.PieceWeight[]{
      new StrongholdPieces.PieceWeight(StrongholdPieces.Straight.class, 40, 0),
      new StrongholdPieces.PieceWeight(StrongholdPieces.PrisonHall.class, 5, 5),
      new StrongholdPieces.PieceWeight(StrongholdPieces.LeftTurn.class, 20, 0),
      new StrongholdPieces.PieceWeight(StrongholdPieces.RightTurn.class, 20, 0),
      new StrongholdPieces.PieceWeight(StrongholdPieces.RoomCrossing.class, 10, 6),
      new StrongholdPieces.PieceWeight(StrongholdPieces.StraightStairsDown.class, 5, 5),
      new StrongholdPieces.PieceWeight(StrongholdPieces.StairsDown.class, 5, 5),
      new StrongholdPieces.PieceWeight(StrongholdPieces.FiveCrossing.class, 5, 4),
      new StrongholdPieces.PieceWeight(StrongholdPieces.ChestCorridor.class, 5, 4),
      new StrongholdPieces.PieceWeight(StrongholdPieces.Library.class, 10, 2) {
         @Override
         public boolean doPlace(int arg0_maf2e0f2914c87a25) {
            return super.doPlace(arg0_maf2e0f2914c87a25) && arg0_maf2e0f2914c87a25 > 4;
         }
      },
      new StrongholdPieces.PieceWeight(StrongholdPieces.PortalRoom.class, 20, 1) {
         @Override
         public boolean doPlace(int arg0_ma530dd9ffe3f1702) {
            return super.doPlace(arg0_ma530dd9ffe3f1702) && arg0_ma530dd9ffe3f1702 > 5;
         }
      }
   };
   private static List<StrongholdPieces.PieceWeight> currentPieces;
   static Class<? extends StrongholdPieces.StrongholdPiece> imposedPiece;
   private static int totalWeight;
   static final StrongholdPieces.SmoothStoneSelector SMOOTH_STONE_SELECTOR = new StrongholdPieces.SmoothStoneSelector();

   private static StrongholdPieces.StrongholdPiece findAndCreatePieceFactory(
      Class<? extends StrongholdPieces.StrongholdPiece> arg0_m80ac7c36a46bbdb3,
      StructurePieceAccessor arg1_m80ac7c36a46bbdb3,
      RandomSource arg2_m80ac7c36a46bbdb3,
      int arg3_m80ac7c36a46bbdb3,
      int arg4_m80ac7c36a46bbdb3,
      int arg5_m80ac7c36a46bbdb3,
      @Nullable Direction arg6_m80ac7c36a46bbdb3,
      int arg7_m80ac7c36a46bbdb3
   ) {
      StrongholdPieces.StrongholdPiece local8_1_m80ac7c36a46bbdb3 = null;
      if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.Straight.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.Straight.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.PrisonHall.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.PrisonHall.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.LeftTurn.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.LeftTurn.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.RightTurn.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.RightTurn.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.RoomCrossing.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.RoomCrossing.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.StraightStairsDown.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.StraightStairsDown.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.StairsDown.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.StairsDown.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.FiveCrossing.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.FiveCrossing.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.ChestCorridor.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.ChestCorridor.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.Library.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.Library.createPiece(
            arg1_m80ac7c36a46bbdb3,
            arg2_m80ac7c36a46bbdb3,
            arg3_m80ac7c36a46bbdb3,
            arg4_m80ac7c36a46bbdb3,
            arg5_m80ac7c36a46bbdb3,
            arg6_m80ac7c36a46bbdb3,
            arg7_m80ac7c36a46bbdb3
         );
      } else if (arg0_m80ac7c36a46bbdb3 == StrongholdPieces.PortalRoom.class) {
         local8_1_m80ac7c36a46bbdb3 = StrongholdPieces.PortalRoom.createPiece(
            arg1_m80ac7c36a46bbdb3, arg3_m80ac7c36a46bbdb3, arg4_m80ac7c36a46bbdb3, arg5_m80ac7c36a46bbdb3, arg6_m80ac7c36a46bbdb3, arg7_m80ac7c36a46bbdb3
         );
      }

      return local8_1_m80ac7c36a46bbdb3;
   }

   private static boolean updatePieceWeight() {
      boolean local0_0_m00316bd1f957fe85 = false;
      totalWeight = 0;

      for (StrongholdPieces.PieceWeight local2_2_m00316bd1f957fe85 : currentPieces) {
         if (local2_2_m00316bd1f957fe85.maxPlaceCount > 0 && local2_2_m00316bd1f957fe85.placeCount < local2_2_m00316bd1f957fe85.maxPlaceCount) {
            local0_0_m00316bd1f957fe85 = true;
         }

         totalWeight = totalWeight + local2_2_m00316bd1f957fe85.weight;
      }

      return local0_0_m00316bd1f957fe85;
   }

   static StructurePiece generateAndAddPiece(
      StrongholdPieces.StartPiece arg0_m9bfed089281f6b73,
      StructurePieceAccessor arg1_m9bfed089281f6b73,
      RandomSource arg2_m9bfed089281f6b73,
      int arg3_m9bfed089281f6b73,
      int arg4_m9bfed089281f6b73,
      int arg5_m9bfed089281f6b73,
      @Nullable Direction arg6_m9bfed089281f6b73,
      int arg7_m9bfed089281f6b73
   ) {
      if (arg7_m9bfed089281f6b73 > 50) {
         return null;
      }

      if (Math.abs(arg3_m9bfed089281f6b73 - arg0_m9bfed089281f6b73.getBoundingBox().minX()) <= 112
         && Math.abs(arg5_m9bfed089281f6b73 - arg0_m9bfed089281f6b73.getBoundingBox().minZ()) <= 112) {
         StructurePiece local8_2_m9bfed089281f6b73 = generatePieceFromSmallDoor(
            arg0_m9bfed089281f6b73,
            arg1_m9bfed089281f6b73,
            arg2_m9bfed089281f6b73,
            arg3_m9bfed089281f6b73,
            arg4_m9bfed089281f6b73,
            arg5_m9bfed089281f6b73,
            arg6_m9bfed089281f6b73,
            arg7_m9bfed089281f6b73 + 1
         );
         if (local8_2_m9bfed089281f6b73 != null) {
            arg1_m9bfed089281f6b73.addPiece(local8_2_m9bfed089281f6b73);
            arg0_m9bfed089281f6b73.pendingChildren.add(local8_2_m9bfed089281f6b73);
         }

         return local8_2_m9bfed089281f6b73;
      } else {
         return null;
      }
   }

   public static void resetPieces() {
      currentPieces = Lists.newArrayList();

      for (StrongholdPieces.PieceWeight local3_1_mfae22e34b05564a8 : STRONGHOLD_PIECE_WEIGHTS) {
         local3_1_mfae22e34b05564a8.placeCount = 0;
         currentPieces.add(local3_1_mfae22e34b05564a8);
      }

      imposedPiece = null;
   }

   private static StrongholdPieces.StrongholdPiece generatePieceFromSmallDoor(
      StrongholdPieces.StartPiece arg0_m883af3e17274c969,
      StructurePieceAccessor arg1_m883af3e17274c969,
      RandomSource arg2_m883af3e17274c969,
      int arg3_m883af3e17274c969,
      int arg4_m883af3e17274c969,
      int arg5_m883af3e17274c969,
      Direction arg6_m883af3e17274c969,
      int arg7_m883af3e17274c969
   ) {
      if (!updatePieceWeight()) {
         return null;
      }

      if (imposedPiece != null) {
         StrongholdPieces.StrongholdPiece local8_2_m883af3e17274c969 = findAndCreatePieceFactory(
            imposedPiece,
            arg1_m883af3e17274c969,
            arg2_m883af3e17274c969,
            arg3_m883af3e17274c969,
            arg4_m883af3e17274c969,
            arg5_m883af3e17274c969,
            arg6_m883af3e17274c969,
            arg7_m883af3e17274c969
         );
         imposedPiece = null;
         if (local8_2_m883af3e17274c969 != null) {
            return local8_2_m883af3e17274c969;
         }
      }

      int local8_4_m883af3e17274c969 = 0;

      while (local8_4_m883af3e17274c969 < 5) {
         local8_4_m883af3e17274c969++;
         int local9_5_m883af3e17274c969 = arg2_m883af3e17274c969.nextInt(totalWeight);

         for (StrongholdPieces.PieceWeight local11_7_m883af3e17274c969 : currentPieces) {
            local9_5_m883af3e17274c969 -= local11_7_m883af3e17274c969.weight;
            if (local9_5_m883af3e17274c969 < 0) {
               if (!local11_7_m883af3e17274c969.doPlace(arg7_m883af3e17274c969) || local11_7_m883af3e17274c969 == arg0_m883af3e17274c969.previousPiece) {
                  break;
               }

               StrongholdPieces.StrongholdPiece local12_9_m883af3e17274c969 = findAndCreatePieceFactory(
                  local11_7_m883af3e17274c969.pieceClass,
                  arg1_m883af3e17274c969,
                  arg2_m883af3e17274c969,
                  arg3_m883af3e17274c969,
                  arg4_m883af3e17274c969,
                  arg5_m883af3e17274c969,
                  arg6_m883af3e17274c969,
                  arg7_m883af3e17274c969
               );
               if (local12_9_m883af3e17274c969 != null) {
                  local11_7_m883af3e17274c969.placeCount++;
                  arg0_m883af3e17274c969.previousPiece = local11_7_m883af3e17274c969;
                  if (!local11_7_m883af3e17274c969.isValid()) {
                     currentPieces.remove(local11_7_m883af3e17274c969);
                  }

                  return local12_9_m883af3e17274c969;
               }
            }
         }
      }

      BoundingBox local9_14_m883af3e17274c969 = StrongholdPieces.FillerCorridor.findPieceBox(
         arg1_m883af3e17274c969, arg2_m883af3e17274c969, arg3_m883af3e17274c969, arg4_m883af3e17274c969, arg5_m883af3e17274c969, arg6_m883af3e17274c969
      );
      return local9_14_m883af3e17274c969 != null && local9_14_m883af3e17274c969.minY() > 1
         ? new StrongholdPieces.FillerCorridor(arg7_m883af3e17274c969, local9_14_m883af3e17274c969, arg6_m883af3e17274c969)
         : null;
   }

   public static class ChestCorridor extends StrongholdPieces.StrongholdPiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 5;
      private static final int DEPTH = 7;
      private boolean hasPlacedChest;

      public static StrongholdPieces.ChestCorridor createPiece(
         StructurePieceAccessor arg0_m1c698a2f10e19cec,
         RandomSource arg1_m1c698a2f10e19cec,
         int arg2_m1c698a2f10e19cec,
         int arg3_m1c698a2f10e19cec,
         int arg4_m1c698a2f10e19cec,
         Direction arg5_m1c698a2f10e19cec,
         int arg6_m1c698a2f10e19cec
      ) {
         BoundingBox local7_1_m1c698a2f10e19cec = BoundingBox.orientBox(
            arg2_m1c698a2f10e19cec, arg3_m1c698a2f10e19cec, arg4_m1c698a2f10e19cec, -1, -1, 0, 5, 5, 7, arg5_m1c698a2f10e19cec
         );
         return isOkBox(local7_1_m1c698a2f10e19cec) && arg0_m1c698a2f10e19cec.findCollisionPiece(local7_1_m1c698a2f10e19cec) == null
            ? new StrongholdPieces.ChestCorridor(arg6_m1c698a2f10e19cec, arg1_m1c698a2f10e19cec, local7_1_m1c698a2f10e19cec, arg5_m1c698a2f10e19cec)
            : null;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m448eba449aad40c0, CompoundTag arg1_m448eba449aad40c0) {
         super.addAdditionalSaveData(arg0_m448eba449aad40c0, arg1_m448eba449aad40c0);
         arg1_m448eba449aad40c0.putBoolean("Chest", this.hasPlacedChest);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m932920166d5640bf,
         StructureManager arg1_m932920166d5640bf,
         ChunkGenerator arg2_m932920166d5640bf,
         RandomSource arg3_m932920166d5640bf,
         BoundingBox arg4_m932920166d5640bf,
         ChunkPos arg5_m932920166d5640bf,
         BlockPos arg6_m932920166d5640bf
      ) {
         this.generateBox(
            arg0_m932920166d5640bf, arg4_m932920166d5640bf, 0, 0, 0, 4, 4, 6, true, arg3_m932920166d5640bf, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m932920166d5640bf, arg3_m932920166d5640bf, arg4_m932920166d5640bf, this.entryDoor, 1, 1, 0);
         this.generateSmallDoor(
            arg0_m932920166d5640bf, arg3_m932920166d5640bf, arg4_m932920166d5640bf, StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING, 1, 1, 6
         );
         this.generateBox(
            arg0_m932920166d5640bf,
            arg4_m932920166d5640bf,
            3,
            1,
            2,
            3,
            1,
            4,
            Blocks.STONE_BRICKS.defaultBlockState(),
            Blocks.STONE_BRICKS.defaultBlockState(),
            false
         );
         this.placeBlock(arg0_m932920166d5640bf, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 1, 1, arg4_m932920166d5640bf);
         this.placeBlock(arg0_m932920166d5640bf, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 1, 5, arg4_m932920166d5640bf);
         this.placeBlock(arg0_m932920166d5640bf, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 2, 2, arg4_m932920166d5640bf);
         this.placeBlock(arg0_m932920166d5640bf, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 2, 4, arg4_m932920166d5640bf);

         for (int local8_1_m932920166d5640bf = 2; local8_1_m932920166d5640bf <= 4; local8_1_m932920166d5640bf++) {
            this.placeBlock(arg0_m932920166d5640bf, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 2, 1, local8_1_m932920166d5640bf, arg4_m932920166d5640bf);
         }

         if (!this.hasPlacedChest && arg4_m932920166d5640bf.isInside(this.getWorldPos(3, 2, 3))) {
            this.hasPlacedChest = true;
            this.createChest(arg0_m932920166d5640bf, arg4_m932920166d5640bf, arg3_m932920166d5640bf, 3, 2, 3, BuiltInLootTables.STRONGHOLD_CORRIDOR);
         }
      }

      public ChestCorridor(
         int arg0_m54089918e81ab5bd, RandomSource arg1_m54089918e81ab5bd, BoundingBox arg2_m54089918e81ab5bd, Direction arg3_m54089918e81ab5bd
      ) {
         super(StructurePieceType.STRONGHOLD_CHEST_CORRIDOR, arg0_m54089918e81ab5bd, arg2_m54089918e81ab5bd);
         this.setOrientation(arg3_m54089918e81ab5bd);
         this.entryDoor = this.randomSmallDoor(arg1_m54089918e81ab5bd);
      }

      public ChestCorridor(CompoundTag arg0_m02417da12123f641) {
         super(StructurePieceType.STRONGHOLD_CHEST_CORRIDOR, arg0_m02417da12123f641);
         this.hasPlacedChest = arg0_m02417da12123f641.getBoolean("Chest");
      }

      @Override
      public void addChildren(StructurePiece arg0_m207008c72aa9bc73, StructurePieceAccessor arg1_m207008c72aa9bc73, RandomSource arg2_m207008c72aa9bc73) {
         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_m207008c72aa9bc73, arg1_m207008c72aa9bc73, arg2_m207008c72aa9bc73, 1, 1);
      }
   }

   public static class FillerCorridor extends StrongholdPieces.StrongholdPiece {
      private final int steps;

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_mc6061b64456638c9, CompoundTag arg1_mc6061b64456638c9) {
         super.addAdditionalSaveData(arg0_mc6061b64456638c9, arg1_mc6061b64456638c9);
         arg1_mc6061b64456638c9.putInt("Steps", this.steps);
      }

      public FillerCorridor(CompoundTag arg0_mfb326e321ece9adf) {
         super(StructurePieceType.STRONGHOLD_FILLER_CORRIDOR, arg0_mfb326e321ece9adf);
         this.steps = arg0_mfb326e321ece9adf.getInt("Steps");
      }

      public FillerCorridor(int arg0_m7ad6096fe8491258, BoundingBox arg1_m7ad6096fe8491258, Direction arg2_m7ad6096fe8491258) {
         super(StructurePieceType.STRONGHOLD_FILLER_CORRIDOR, arg0_m7ad6096fe8491258, arg1_m7ad6096fe8491258);
         this.setOrientation(arg2_m7ad6096fe8491258);
         this.steps = arg2_m7ad6096fe8491258 != Direction.NORTH && arg2_m7ad6096fe8491258 != Direction.SOUTH
            ? arg1_m7ad6096fe8491258.getXSpan()
            : arg1_m7ad6096fe8491258.getZSpan();
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mb4a2138f7dc03f2e,
         StructureManager arg1_mb4a2138f7dc03f2e,
         ChunkGenerator arg2_mb4a2138f7dc03f2e,
         RandomSource arg3_mb4a2138f7dc03f2e,
         BoundingBox arg4_mb4a2138f7dc03f2e,
         ChunkPos arg5_mb4a2138f7dc03f2e,
         BlockPos arg6_mb4a2138f7dc03f2e
      ) {
         for (int local8_1_mb4a2138f7dc03f2e = 0; local8_1_mb4a2138f7dc03f2e < this.steps; local8_1_mb4a2138f7dc03f2e++) {
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 0, 0, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 1, 0, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 2, 0, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 3, 0, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 4, 0, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);

            for (int local9_2_mb4a2138f7dc03f2e = 1; local9_2_mb4a2138f7dc03f2e <= 3; local9_2_mb4a2138f7dc03f2e++) {
               this.placeBlock(
                  arg0_mb4a2138f7dc03f2e,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  0,
                  local9_2_mb4a2138f7dc03f2e,
                  local8_1_mb4a2138f7dc03f2e,
                  arg4_mb4a2138f7dc03f2e
               );
               this.placeBlock(
                  arg0_mb4a2138f7dc03f2e,
                  Blocks.CAVE_AIR.defaultBlockState(),
                  1,
                  local9_2_mb4a2138f7dc03f2e,
                  local8_1_mb4a2138f7dc03f2e,
                  arg4_mb4a2138f7dc03f2e
               );
               this.placeBlock(
                  arg0_mb4a2138f7dc03f2e,
                  Blocks.CAVE_AIR.defaultBlockState(),
                  2,
                  local9_2_mb4a2138f7dc03f2e,
                  local8_1_mb4a2138f7dc03f2e,
                  arg4_mb4a2138f7dc03f2e
               );
               this.placeBlock(
                  arg0_mb4a2138f7dc03f2e,
                  Blocks.CAVE_AIR.defaultBlockState(),
                  3,
                  local9_2_mb4a2138f7dc03f2e,
                  local8_1_mb4a2138f7dc03f2e,
                  arg4_mb4a2138f7dc03f2e
               );
               this.placeBlock(
                  arg0_mb4a2138f7dc03f2e,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  4,
                  local9_2_mb4a2138f7dc03f2e,
                  local8_1_mb4a2138f7dc03f2e,
                  arg4_mb4a2138f7dc03f2e
               );
            }

            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 0, 4, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 1, 4, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 2, 4, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 3, 4, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
            this.placeBlock(arg0_mb4a2138f7dc03f2e, Blocks.STONE_BRICKS.defaultBlockState(), 4, 4, local8_1_mb4a2138f7dc03f2e, arg4_mb4a2138f7dc03f2e);
         }
      }

      public static BoundingBox findPieceBox(
         StructurePieceAccessor arg0_mb69cbb8026170c6f,
         RandomSource arg1_mb69cbb8026170c6f,
         int arg2_mb69cbb8026170c6f,
         int arg3_mb69cbb8026170c6f,
         int arg4_mb69cbb8026170c6f,
         Direction arg5_mb69cbb8026170c6f
      ) {
         int local6_1_mb69cbb8026170c6f = 3;
         BoundingBox local7_2_mb69cbb8026170c6f = BoundingBox.orientBox(
            arg2_mb69cbb8026170c6f, arg3_mb69cbb8026170c6f, arg4_mb69cbb8026170c6f, -1, -1, 0, 5, 5, 4, arg5_mb69cbb8026170c6f
         );
         StructurePiece local8_3_mb69cbb8026170c6f = arg0_mb69cbb8026170c6f.findCollisionPiece(local7_2_mb69cbb8026170c6f);
         if (local8_3_mb69cbb8026170c6f == null) {
            return null;
         }

         if (local8_3_mb69cbb8026170c6f.getBoundingBox().minY() == local7_2_mb69cbb8026170c6f.minY()) {
            for (int local9_5_mb69cbb8026170c6f = 2; local9_5_mb69cbb8026170c6f >= 1; local9_5_mb69cbb8026170c6f--) {
               local7_2_mb69cbb8026170c6f = BoundingBox.orientBox(
                  arg2_mb69cbb8026170c6f, arg3_mb69cbb8026170c6f, arg4_mb69cbb8026170c6f, -1, -1, 0, 5, 5, local9_5_mb69cbb8026170c6f, arg5_mb69cbb8026170c6f
               );
               if (!local8_3_mb69cbb8026170c6f.getBoundingBox().intersects(local7_2_mb69cbb8026170c6f)) {
                  return BoundingBox.orientBox(
                     arg2_mb69cbb8026170c6f,
                     arg3_mb69cbb8026170c6f,
                     arg4_mb69cbb8026170c6f,
                     -1,
                     -1,
                     0,
                     5,
                     5,
                     local9_5_mb69cbb8026170c6f + 1,
                     arg5_mb69cbb8026170c6f
                  );
               }
            }
         }

         return null;
      }
   }

   public static class FiveCrossing extends StrongholdPieces.StrongholdPiece {
      protected static final int WIDTH = 10;
      protected static final int HEIGHT = 9;
      protected static final int DEPTH = 11;
      private final boolean leftLow;
      private final boolean leftHigh;
      private final boolean rightLow;
      private final boolean rightHigh;

      @Override
      public void addChildren(StructurePiece arg0_mf8dfb61968763e40, StructurePieceAccessor arg1_mf8dfb61968763e40, RandomSource arg2_mf8dfb61968763e40) {
         int local4_1_mf8dfb61968763e40 = 3;
         int local5_2_mf8dfb61968763e40 = 5;
         Direction local6_3_mf8dfb61968763e40 = this.getOrientation();
         if (local6_3_mf8dfb61968763e40 == Direction.WEST || local6_3_mf8dfb61968763e40 == Direction.NORTH) {
            local4_1_mf8dfb61968763e40 = 8 - local4_1_mf8dfb61968763e40;
            local5_2_mf8dfb61968763e40 = 8 - local5_2_mf8dfb61968763e40;
         }

         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_mf8dfb61968763e40, arg1_mf8dfb61968763e40, arg2_mf8dfb61968763e40, 5, 1);
         if (this.leftLow) {
            this.generateSmallDoorChildLeft(
               (StrongholdPieces.StartPiece)arg0_mf8dfb61968763e40, arg1_mf8dfb61968763e40, arg2_mf8dfb61968763e40, local4_1_mf8dfb61968763e40, 1
            );
         }

         if (this.leftHigh) {
            this.generateSmallDoorChildLeft(
               (StrongholdPieces.StartPiece)arg0_mf8dfb61968763e40, arg1_mf8dfb61968763e40, arg2_mf8dfb61968763e40, local5_2_mf8dfb61968763e40, 7
            );
         }

         if (this.rightLow) {
            this.generateSmallDoorChildRight(
               (StrongholdPieces.StartPiece)arg0_mf8dfb61968763e40, arg1_mf8dfb61968763e40, arg2_mf8dfb61968763e40, local4_1_mf8dfb61968763e40, 1
            );
         }

         if (this.rightHigh) {
            this.generateSmallDoorChildRight(
               (StrongholdPieces.StartPiece)arg0_mf8dfb61968763e40, arg1_mf8dfb61968763e40, arg2_mf8dfb61968763e40, local5_2_mf8dfb61968763e40, 7
            );
         }
      }

      public static StrongholdPieces.FiveCrossing createPiece(
         StructurePieceAccessor arg0_m80f9be250d0a6a48,
         RandomSource arg1_m80f9be250d0a6a48,
         int arg2_m80f9be250d0a6a48,
         int arg3_m80f9be250d0a6a48,
         int arg4_m80f9be250d0a6a48,
         Direction arg5_m80f9be250d0a6a48,
         int arg6_m80f9be250d0a6a48
      ) {
         BoundingBox local7_1_m80f9be250d0a6a48 = BoundingBox.orientBox(
            arg2_m80f9be250d0a6a48, arg3_m80f9be250d0a6a48, arg4_m80f9be250d0a6a48, -4, -3, 0, 10, 9, 11, arg5_m80f9be250d0a6a48
         );
         return isOkBox(local7_1_m80f9be250d0a6a48) && arg0_m80f9be250d0a6a48.findCollisionPiece(local7_1_m80f9be250d0a6a48) == null
            ? new StrongholdPieces.FiveCrossing(arg6_m80f9be250d0a6a48, arg1_m80f9be250d0a6a48, local7_1_m80f9be250d0a6a48, arg5_m80f9be250d0a6a48)
            : null;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m64a24548c5998b57,
         StructureManager arg1_m64a24548c5998b57,
         ChunkGenerator arg2_m64a24548c5998b57,
         RandomSource arg3_m64a24548c5998b57,
         BoundingBox arg4_m64a24548c5998b57,
         ChunkPos arg5_m64a24548c5998b57,
         BlockPos arg6_m64a24548c5998b57
      ) {
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 0, 0, 0, 9, 8, 10, true, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m64a24548c5998b57, arg3_m64a24548c5998b57, arg4_m64a24548c5998b57, this.entryDoor, 4, 3, 0);
         if (this.leftLow) {
            this.generateBox(arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 0, 3, 1, 0, 5, 3, CAVE_AIR, CAVE_AIR, false);
         }

         if (this.rightLow) {
            this.generateBox(arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 9, 3, 1, 9, 5, 3, CAVE_AIR, CAVE_AIR, false);
         }

         if (this.leftHigh) {
            this.generateBox(arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 0, 5, 7, 0, 7, 9, CAVE_AIR, CAVE_AIR, false);
         }

         if (this.rightHigh) {
            this.generateBox(arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 9, 5, 7, 9, 7, 9, CAVE_AIR, CAVE_AIR, false);
         }

         this.generateBox(arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 5, 1, 10, 7, 3, 10, CAVE_AIR, CAVE_AIR, false);
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 1, 2, 1, 8, 2, 6, false, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 4, 1, 5, 4, 4, 9, false, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 8, 1, 5, 8, 4, 9, false, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 1, 4, 7, 3, 4, 9, false, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 1, 3, 5, 3, 3, 6, false, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            1,
            3,
            4,
            3,
            3,
            4,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            1,
            4,
            6,
            3,
            4,
            6,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m64a24548c5998b57, arg4_m64a24548c5998b57, 5, 1, 7, 7, 1, 8, false, arg3_m64a24548c5998b57, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            5,
            1,
            9,
            7,
            1,
            9,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            5,
            2,
            7,
            7,
            2,
            7,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            4,
            5,
            7,
            4,
            5,
            9,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            8,
            5,
            7,
            8,
            5,
            9,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m64a24548c5998b57,
            arg4_m64a24548c5998b57,
            5,
            5,
            7,
            7,
            5,
            9,
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE),
            Blocks.SMOOTH_STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE),
            false
         );
         this.placeBlock(
            arg0_m64a24548c5998b57, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH), 6, 5, 6, arg4_m64a24548c5998b57
         );
      }

      public FiveCrossing(CompoundTag arg0_m3a42a8ebd60a3bd7) {
         super(StructurePieceType.STRONGHOLD_FIVE_CROSSING, arg0_m3a42a8ebd60a3bd7);
         this.leftLow = arg0_m3a42a8ebd60a3bd7.getBoolean("leftLow");
         this.leftHigh = arg0_m3a42a8ebd60a3bd7.getBoolean("leftHigh");
         this.rightLow = arg0_m3a42a8ebd60a3bd7.getBoolean("rightLow");
         this.rightHigh = arg0_m3a42a8ebd60a3bd7.getBoolean("rightHigh");
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_md1311be9ec146b91, CompoundTag arg1_md1311be9ec146b91) {
         super.addAdditionalSaveData(arg0_md1311be9ec146b91, arg1_md1311be9ec146b91);
         arg1_md1311be9ec146b91.putBoolean("leftLow", this.leftLow);
         arg1_md1311be9ec146b91.putBoolean("leftHigh", this.leftHigh);
         arg1_md1311be9ec146b91.putBoolean("rightLow", this.rightLow);
         arg1_md1311be9ec146b91.putBoolean("rightHigh", this.rightHigh);
      }

      public FiveCrossing(int arg0_m6532766ce05078ed, RandomSource arg1_m6532766ce05078ed, BoundingBox arg2_m6532766ce05078ed, Direction arg3_m6532766ce05078ed) {
         super(StructurePieceType.STRONGHOLD_FIVE_CROSSING, arg0_m6532766ce05078ed, arg2_m6532766ce05078ed);
         this.setOrientation(arg3_m6532766ce05078ed);
         this.entryDoor = this.randomSmallDoor(arg1_m6532766ce05078ed);
         this.leftLow = arg1_m6532766ce05078ed.nextBoolean();
         this.leftHigh = arg1_m6532766ce05078ed.nextBoolean();
         this.rightLow = arg1_m6532766ce05078ed.nextBoolean();
         this.rightHigh = arg1_m6532766ce05078ed.nextInt(3) > 0;
      }
   }

   public static class LeftTurn extends StrongholdPieces.Turn {
      @Override
      public void addChildren(StructurePiece arg0_m10b8fe0916bc088d, StructurePieceAccessor arg1_m10b8fe0916bc088d, RandomSource arg2_m10b8fe0916bc088d) {
         Direction local4_1_m10b8fe0916bc088d = this.getOrientation();
         if (local4_1_m10b8fe0916bc088d != Direction.NORTH && local4_1_m10b8fe0916bc088d != Direction.EAST) {
            this.generateSmallDoorChildRight((StrongholdPieces.StartPiece)arg0_m10b8fe0916bc088d, arg1_m10b8fe0916bc088d, arg2_m10b8fe0916bc088d, 1, 1);
         } else {
            this.generateSmallDoorChildLeft((StrongholdPieces.StartPiece)arg0_m10b8fe0916bc088d, arg1_m10b8fe0916bc088d, arg2_m10b8fe0916bc088d, 1, 1);
         }
      }

      public LeftTurn(CompoundTag arg0_m795715bf3c390c05) {
         super(StructurePieceType.STRONGHOLD_LEFT_TURN, arg0_m795715bf3c390c05);
      }

      public LeftTurn(int arg0_mdb17148fedb8261e, RandomSource arg1_mdb17148fedb8261e, BoundingBox arg2_mdb17148fedb8261e, Direction arg3_mdb17148fedb8261e) {
         super(StructurePieceType.STRONGHOLD_LEFT_TURN, arg0_mdb17148fedb8261e, arg2_mdb17148fedb8261e);
         this.setOrientation(arg3_mdb17148fedb8261e);
         this.entryDoor = this.randomSmallDoor(arg1_mdb17148fedb8261e);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m68ba2c4675010aba,
         StructureManager arg1_m68ba2c4675010aba,
         ChunkGenerator arg2_m68ba2c4675010aba,
         RandomSource arg3_m68ba2c4675010aba,
         BoundingBox arg4_m68ba2c4675010aba,
         ChunkPos arg5_m68ba2c4675010aba,
         BlockPos arg6_m68ba2c4675010aba
      ) {
         this.generateBox(
            arg0_m68ba2c4675010aba, arg4_m68ba2c4675010aba, 0, 0, 0, 4, 4, 4, true, arg3_m68ba2c4675010aba, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m68ba2c4675010aba, arg3_m68ba2c4675010aba, arg4_m68ba2c4675010aba, this.entryDoor, 1, 1, 0);
         Direction local8_1_m68ba2c4675010aba = this.getOrientation();
         if (local8_1_m68ba2c4675010aba != Direction.NORTH && local8_1_m68ba2c4675010aba != Direction.EAST) {
            this.generateBox(arg0_m68ba2c4675010aba, arg4_m68ba2c4675010aba, 4, 1, 1, 4, 3, 3, CAVE_AIR, CAVE_AIR, false);
         } else {
            this.generateBox(arg0_m68ba2c4675010aba, arg4_m68ba2c4675010aba, 0, 1, 1, 0, 3, 3, CAVE_AIR, CAVE_AIR, false);
         }
      }

      public static StrongholdPieces.LeftTurn createPiece(
         StructurePieceAccessor arg0_mc5f8f9c38bac8bdc,
         RandomSource arg1_mc5f8f9c38bac8bdc,
         int arg2_mc5f8f9c38bac8bdc,
         int arg3_mc5f8f9c38bac8bdc,
         int arg4_mc5f8f9c38bac8bdc,
         Direction arg5_mc5f8f9c38bac8bdc,
         int arg6_mc5f8f9c38bac8bdc
      ) {
         BoundingBox local7_1_mc5f8f9c38bac8bdc = BoundingBox.orientBox(
            arg2_mc5f8f9c38bac8bdc, arg3_mc5f8f9c38bac8bdc, arg4_mc5f8f9c38bac8bdc, -1, -1, 0, 5, 5, 5, arg5_mc5f8f9c38bac8bdc
         );
         return isOkBox(local7_1_mc5f8f9c38bac8bdc) && arg0_mc5f8f9c38bac8bdc.findCollisionPiece(local7_1_mc5f8f9c38bac8bdc) == null
            ? new StrongholdPieces.LeftTurn(arg6_mc5f8f9c38bac8bdc, arg1_mc5f8f9c38bac8bdc, local7_1_mc5f8f9c38bac8bdc, arg5_mc5f8f9c38bac8bdc)
            : null;
      }
   }

   public static class Library extends StrongholdPieces.StrongholdPiece {
      protected static final int WIDTH = 14;
      protected static final int HEIGHT = 6;
      protected static final int TALL_HEIGHT = 11;
      protected static final int DEPTH = 15;
      private final boolean isTall;

      public Library(CompoundTag arg0_mcd87cbb0742d64e2) {
         super(StructurePieceType.STRONGHOLD_LIBRARY, arg0_mcd87cbb0742d64e2);
         this.isTall = arg0_mcd87cbb0742d64e2.getBoolean("Tall");
      }

      public Library(int arg0_m6cb64ed99926c2ae, RandomSource arg1_m6cb64ed99926c2ae, BoundingBox arg2_m6cb64ed99926c2ae, Direction arg3_m6cb64ed99926c2ae) {
         super(StructurePieceType.STRONGHOLD_LIBRARY, arg0_m6cb64ed99926c2ae, arg2_m6cb64ed99926c2ae);
         this.setOrientation(arg3_m6cb64ed99926c2ae);
         this.entryDoor = this.randomSmallDoor(arg1_m6cb64ed99926c2ae);
         this.isTall = arg2_m6cb64ed99926c2ae.getYSpan() > 6;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_md38b347179b7aeb9, CompoundTag arg1_md38b347179b7aeb9) {
         super.addAdditionalSaveData(arg0_md38b347179b7aeb9, arg1_md38b347179b7aeb9);
         arg1_md38b347179b7aeb9.putBoolean("Tall", this.isTall);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m90036c3049b5387d,
         StructureManager arg1_m90036c3049b5387d,
         ChunkGenerator arg2_m90036c3049b5387d,
         RandomSource arg3_m90036c3049b5387d,
         BoundingBox arg4_m90036c3049b5387d,
         ChunkPos arg5_m90036c3049b5387d,
         BlockPos arg6_m90036c3049b5387d
      ) {
         int local8_1_m90036c3049b5387d = 11;
         if (!this.isTall) {
            local8_1_m90036c3049b5387d = 6;
         }

         this.generateBox(
            arg0_m90036c3049b5387d,
            arg4_m90036c3049b5387d,
            0,
            0,
            0,
            13,
            local8_1_m90036c3049b5387d - 1,
            14,
            true,
            arg3_m90036c3049b5387d,
            StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m90036c3049b5387d, arg3_m90036c3049b5387d, arg4_m90036c3049b5387d, this.entryDoor, 4, 1, 0);
         this.generateMaybeBox(
            arg0_m90036c3049b5387d,
            arg4_m90036c3049b5387d,
            arg3_m90036c3049b5387d,
            0.07F,
            2,
            1,
            1,
            11,
            4,
            13,
            Blocks.COBWEB.defaultBlockState(),
            Blocks.COBWEB.defaultBlockState(),
            false,
            false
         );
         int local9_3_m90036c3049b5387d = 1;
         int local10_4_m90036c3049b5387d = 12;

         for (int local11_5_m90036c3049b5387d = 1; local11_5_m90036c3049b5387d <= 13; local11_5_m90036c3049b5387d++) {
            if ((local11_5_m90036c3049b5387d - 1) % 4 == 0) {
               this.generateBox(
                  arg0_m90036c3049b5387d,
                  arg4_m90036c3049b5387d,
                  1,
                  1,
                  local11_5_m90036c3049b5387d,
                  1,
                  4,
                  local11_5_m90036c3049b5387d,
                  Blocks.OAK_PLANKS.defaultBlockState(),
                  Blocks.OAK_PLANKS.defaultBlockState(),
                  false
               );
               this.generateBox(
                  arg0_m90036c3049b5387d,
                  arg4_m90036c3049b5387d,
                  12,
                  1,
                  local11_5_m90036c3049b5387d,
                  12,
                  4,
                  local11_5_m90036c3049b5387d,
                  Blocks.OAK_PLANKS.defaultBlockState(),
                  Blocks.OAK_PLANKS.defaultBlockState(),
                  false
               );
               this.placeBlock(
                  arg0_m90036c3049b5387d,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST),
                  2,
                  3,
                  local11_5_m90036c3049b5387d,
                  arg4_m90036c3049b5387d
               );
               this.placeBlock(
                  arg0_m90036c3049b5387d,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.WEST),
                  11,
                  3,
                  local11_5_m90036c3049b5387d,
                  arg4_m90036c3049b5387d
               );
               if (this.isTall) {
                  this.generateBox(
                     arg0_m90036c3049b5387d,
                     arg4_m90036c3049b5387d,
                     1,
                     6,
                     local11_5_m90036c3049b5387d,
                     1,
                     9,
                     local11_5_m90036c3049b5387d,
                     Blocks.OAK_PLANKS.defaultBlockState(),
                     Blocks.OAK_PLANKS.defaultBlockState(),
                     false
                  );
                  this.generateBox(
                     arg0_m90036c3049b5387d,
                     arg4_m90036c3049b5387d,
                     12,
                     6,
                     local11_5_m90036c3049b5387d,
                     12,
                     9,
                     local11_5_m90036c3049b5387d,
                     Blocks.OAK_PLANKS.defaultBlockState(),
                     Blocks.OAK_PLANKS.defaultBlockState(),
                     false
                  );
               }
            } else {
               this.generateBox(
                  arg0_m90036c3049b5387d,
                  arg4_m90036c3049b5387d,
                  1,
                  1,
                  local11_5_m90036c3049b5387d,
                  1,
                  4,
                  local11_5_m90036c3049b5387d,
                  Blocks.BOOKSHELF.defaultBlockState(),
                  Blocks.BOOKSHELF.defaultBlockState(),
                  false
               );
               this.generateBox(
                  arg0_m90036c3049b5387d,
                  arg4_m90036c3049b5387d,
                  12,
                  1,
                  local11_5_m90036c3049b5387d,
                  12,
                  4,
                  local11_5_m90036c3049b5387d,
                  Blocks.BOOKSHELF.defaultBlockState(),
                  Blocks.BOOKSHELF.defaultBlockState(),
                  false
               );
               if (this.isTall) {
                  this.generateBox(
                     arg0_m90036c3049b5387d,
                     arg4_m90036c3049b5387d,
                     1,
                     6,
                     local11_5_m90036c3049b5387d,
                     1,
                     9,
                     local11_5_m90036c3049b5387d,
                     Blocks.BOOKSHELF.defaultBlockState(),
                     Blocks.BOOKSHELF.defaultBlockState(),
                     false
                  );
                  this.generateBox(
                     arg0_m90036c3049b5387d,
                     arg4_m90036c3049b5387d,
                     12,
                     6,
                     local11_5_m90036c3049b5387d,
                     12,
                     9,
                     local11_5_m90036c3049b5387d,
                     Blocks.BOOKSHELF.defaultBlockState(),
                     Blocks.BOOKSHELF.defaultBlockState(),
                     false
                  );
               }
            }
         }

         for (int local11_9_m90036c3049b5387d = 3; local11_9_m90036c3049b5387d < 12; local11_9_m90036c3049b5387d += 2) {
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               3,
               1,
               local11_9_m90036c3049b5387d,
               4,
               3,
               local11_9_m90036c3049b5387d,
               Blocks.BOOKSHELF.defaultBlockState(),
               Blocks.BOOKSHELF.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               6,
               1,
               local11_9_m90036c3049b5387d,
               7,
               3,
               local11_9_m90036c3049b5387d,
               Blocks.BOOKSHELF.defaultBlockState(),
               Blocks.BOOKSHELF.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               9,
               1,
               local11_9_m90036c3049b5387d,
               10,
               3,
               local11_9_m90036c3049b5387d,
               Blocks.BOOKSHELF.defaultBlockState(),
               Blocks.BOOKSHELF.defaultBlockState(),
               false
            );
         }

         if (this.isTall) {
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               1,
               5,
               1,
               3,
               5,
               13,
               Blocks.OAK_PLANKS.defaultBlockState(),
               Blocks.OAK_PLANKS.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               10,
               5,
               1,
               12,
               5,
               13,
               Blocks.OAK_PLANKS.defaultBlockState(),
               Blocks.OAK_PLANKS.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               4,
               5,
               1,
               9,
               5,
               2,
               Blocks.OAK_PLANKS.defaultBlockState(),
               Blocks.OAK_PLANKS.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m90036c3049b5387d,
               arg4_m90036c3049b5387d,
               4,
               5,
               12,
               9,
               5,
               13,
               Blocks.OAK_PLANKS.defaultBlockState(),
               Blocks.OAK_PLANKS.defaultBlockState(),
               false
            );
            this.placeBlock(arg0_m90036c3049b5387d, Blocks.OAK_PLANKS.defaultBlockState(), 9, 5, 11, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, Blocks.OAK_PLANKS.defaultBlockState(), 8, 5, 11, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, Blocks.OAK_PLANKS.defaultBlockState(), 9, 5, 10, arg4_m90036c3049b5387d);
            BlockState local11_11_m90036c3049b5387d = Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
            BlockState local12_12_m90036c3049b5387d = Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.SOUTH, true);
            this.generateBox(
               arg0_m90036c3049b5387d, arg4_m90036c3049b5387d, 3, 6, 3, 3, 6, 11, local12_12_m90036c3049b5387d, local12_12_m90036c3049b5387d, false
            );
            this.generateBox(
               arg0_m90036c3049b5387d, arg4_m90036c3049b5387d, 10, 6, 3, 10, 6, 9, local12_12_m90036c3049b5387d, local12_12_m90036c3049b5387d, false
            );
            this.generateBox(
               arg0_m90036c3049b5387d, arg4_m90036c3049b5387d, 4, 6, 2, 9, 6, 2, local11_11_m90036c3049b5387d, local11_11_m90036c3049b5387d, false
            );
            this.generateBox(
               arg0_m90036c3049b5387d, arg4_m90036c3049b5387d, 4, 6, 12, 7, 6, 12, local11_11_m90036c3049b5387d, local11_11_m90036c3049b5387d, false
            );
            this.placeBlock(
               arg0_m90036c3049b5387d,
               Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.EAST, true),
               3,
               6,
               2,
               arg4_m90036c3049b5387d
            );
            this.placeBlock(
               arg0_m90036c3049b5387d,
               Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.SOUTH, true).setValue(FenceBlock.EAST, true),
               3,
               6,
               12,
               arg4_m90036c3049b5387d
            );
            this.placeBlock(
               arg0_m90036c3049b5387d,
               Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.WEST, true),
               10,
               6,
               2,
               arg4_m90036c3049b5387d
            );

            for (int local13_13_m90036c3049b5387d = 0; local13_13_m90036c3049b5387d <= 2; local13_13_m90036c3049b5387d++) {
               this.placeBlock(
                  arg0_m90036c3049b5387d,
                  Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.SOUTH, true).setValue(FenceBlock.WEST, true),
                  8 + local13_13_m90036c3049b5387d,
                  6,
                  12 - local13_13_m90036c3049b5387d,
                  arg4_m90036c3049b5387d
               );
               if (local13_13_m90036c3049b5387d != 2) {
                  this.placeBlock(
                     arg0_m90036c3049b5387d,
                     Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.EAST, true),
                     8 + local13_13_m90036c3049b5387d,
                     6,
                     11 - local13_13_m90036c3049b5387d,
                     arg4_m90036c3049b5387d
                  );
               }
            }

            BlockState local13_16_m90036c3049b5387d = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 1, 13, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 2, 13, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 3, 13, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 4, 13, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 5, 13, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 6, 13, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local13_16_m90036c3049b5387d, 10, 7, 13, arg4_m90036c3049b5387d);
            int local14_17_m90036c3049b5387d = 7;
            int local15_18_m90036c3049b5387d = 7;
            BlockState local16_19_m90036c3049b5387d = Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true);
            this.placeBlock(arg0_m90036c3049b5387d, local16_19_m90036c3049b5387d, 6, 9, 7, arg4_m90036c3049b5387d);
            BlockState local17_20_m90036c3049b5387d = Blocks.OAK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true);
            this.placeBlock(arg0_m90036c3049b5387d, local17_20_m90036c3049b5387d, 7, 9, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local16_19_m90036c3049b5387d, 6, 8, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local17_20_m90036c3049b5387d, 7, 8, 7, arg4_m90036c3049b5387d);
            BlockState local18_21_m90036c3049b5387d = local12_12_m90036c3049b5387d.setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
            this.placeBlock(arg0_m90036c3049b5387d, local18_21_m90036c3049b5387d, 6, 7, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local18_21_m90036c3049b5387d, 7, 7, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local16_19_m90036c3049b5387d, 5, 7, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local17_20_m90036c3049b5387d, 8, 7, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local16_19_m90036c3049b5387d.setValue(FenceBlock.NORTH, true), 6, 7, 6, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local16_19_m90036c3049b5387d.setValue(FenceBlock.SOUTH, true), 6, 7, 8, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local17_20_m90036c3049b5387d.setValue(FenceBlock.NORTH, true), 7, 7, 6, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local17_20_m90036c3049b5387d.setValue(FenceBlock.SOUTH, true), 7, 7, 8, arg4_m90036c3049b5387d);
            BlockState local19_22_m90036c3049b5387d = Blocks.TORCH.defaultBlockState();
            this.placeBlock(arg0_m90036c3049b5387d, local19_22_m90036c3049b5387d, 5, 8, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local19_22_m90036c3049b5387d, 8, 8, 7, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local19_22_m90036c3049b5387d, 6, 8, 6, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local19_22_m90036c3049b5387d, 6, 8, 8, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local19_22_m90036c3049b5387d, 7, 8, 6, arg4_m90036c3049b5387d);
            this.placeBlock(arg0_m90036c3049b5387d, local19_22_m90036c3049b5387d, 7, 8, 8, arg4_m90036c3049b5387d);
         }

         this.createChest(arg0_m90036c3049b5387d, arg4_m90036c3049b5387d, arg3_m90036c3049b5387d, 3, 3, 5, BuiltInLootTables.STRONGHOLD_LIBRARY);
         if (this.isTall) {
            this.placeBlock(arg0_m90036c3049b5387d, CAVE_AIR, 12, 9, 1, arg4_m90036c3049b5387d);
            this.createChest(arg0_m90036c3049b5387d, arg4_m90036c3049b5387d, arg3_m90036c3049b5387d, 12, 8, 1, BuiltInLootTables.STRONGHOLD_LIBRARY);
         }
      }

      public static StrongholdPieces.Library createPiece(
         StructurePieceAccessor arg0_mc32b2f7bc42257f4,
         RandomSource arg1_mc32b2f7bc42257f4,
         int arg2_mc32b2f7bc42257f4,
         int arg3_mc32b2f7bc42257f4,
         int arg4_mc32b2f7bc42257f4,
         Direction arg5_mc32b2f7bc42257f4,
         int arg6_mc32b2f7bc42257f4
      ) {
         BoundingBox local7_1_mc32b2f7bc42257f4 = BoundingBox.orientBox(
            arg2_mc32b2f7bc42257f4, arg3_mc32b2f7bc42257f4, arg4_mc32b2f7bc42257f4, -4, -1, 0, 14, 11, 15, arg5_mc32b2f7bc42257f4
         );
         if (!isOkBox(local7_1_mc32b2f7bc42257f4) || arg0_mc32b2f7bc42257f4.findCollisionPiece(local7_1_mc32b2f7bc42257f4) != null) {
            local7_1_mc32b2f7bc42257f4 = BoundingBox.orientBox(
               arg2_mc32b2f7bc42257f4, arg3_mc32b2f7bc42257f4, arg4_mc32b2f7bc42257f4, -4, -1, 0, 14, 6, 15, arg5_mc32b2f7bc42257f4
            );
            if (!isOkBox(local7_1_mc32b2f7bc42257f4) || arg0_mc32b2f7bc42257f4.findCollisionPiece(local7_1_mc32b2f7bc42257f4) != null) {
               return null;
            }
         }

         return new StrongholdPieces.Library(arg6_mc32b2f7bc42257f4, arg1_mc32b2f7bc42257f4, local7_1_mc32b2f7bc42257f4, arg5_mc32b2f7bc42257f4);
      }
   }

   static class PieceWeight {
      public final Class<? extends StrongholdPieces.StrongholdPiece> pieceClass;
      public final int weight;
      public int placeCount;
      public final int maxPlaceCount;

      public boolean isValid() {
         return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
      }

      public boolean doPlace(int arg0_m8fe4e17507c59d9a) {
         return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
      }

      public PieceWeight(Class<? extends StrongholdPieces.StrongholdPiece> arg0_mb164737cb2313741, int arg1_mb164737cb2313741, int arg2_mb164737cb2313741) {
         this.pieceClass = arg0_mb164737cb2313741;
         this.weight = arg1_mb164737cb2313741;
         this.maxPlaceCount = arg2_mb164737cb2313741;
      }
   }

   public static class PortalRoom extends StrongholdPieces.StrongholdPiece {
      protected static final int WIDTH = 11;
      protected static final int HEIGHT = 8;
      protected static final int DEPTH = 16;
      private boolean hasPlacedSpawner;

      @Override
      public void postProcess(
         WorldGenLevel arg0_mbfb9c47fea5e89f4,
         StructureManager arg1_mbfb9c47fea5e89f4,
         ChunkGenerator arg2_mbfb9c47fea5e89f4,
         RandomSource arg3_mbfb9c47fea5e89f4,
         BoundingBox arg4_mbfb9c47fea5e89f4,
         ChunkPos arg5_mbfb9c47fea5e89f4,
         BlockPos arg6_mbfb9c47fea5e89f4
      ) {
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 0, 0, 0, 10, 7, 15, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(
            arg0_mbfb9c47fea5e89f4, arg3_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, StrongholdPieces.StrongholdPiece.SmallDoorType.GRATES, 4, 1, 0
         );
         int local8_1_mbfb9c47fea5e89f4 = 6;
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 1, 6, 1, 1, 6, 14, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 9, 6, 1, 9, 6, 14, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 2, 6, 1, 8, 6, 2, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 2, 6, 14, 8, 6, 14, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 1, 1, 1, 2, 1, 4, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 8, 1, 1, 9, 1, 4, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 1, 1, 1, 1, 1, 3, Blocks.LAVA.defaultBlockState(), Blocks.LAVA.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 9, 1, 1, 9, 1, 3, Blocks.LAVA.defaultBlockState(), Blocks.LAVA.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 3, 1, 8, 7, 1, 12, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 4, 1, 9, 6, 1, 11, Blocks.LAVA.defaultBlockState(), Blocks.LAVA.defaultBlockState(), false
         );
         BlockState local9_2_mbfb9c47fea5e89f4 = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
         BlockState local10_3_mbfb9c47fea5e89f4 = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.WEST, true).setValue(IronBarsBlock.EAST, true);

         for (int local11_4_mbfb9c47fea5e89f4 = 3; local11_4_mbfb9c47fea5e89f4 < 14; local11_4_mbfb9c47fea5e89f4 += 2) {
            this.generateBox(
               arg0_mbfb9c47fea5e89f4,
               arg4_mbfb9c47fea5e89f4,
               0,
               3,
               local11_4_mbfb9c47fea5e89f4,
               0,
               4,
               local11_4_mbfb9c47fea5e89f4,
               local9_2_mbfb9c47fea5e89f4,
               local9_2_mbfb9c47fea5e89f4,
               false
            );
            this.generateBox(
               arg0_mbfb9c47fea5e89f4,
               arg4_mbfb9c47fea5e89f4,
               10,
               3,
               local11_4_mbfb9c47fea5e89f4,
               10,
               4,
               local11_4_mbfb9c47fea5e89f4,
               local9_2_mbfb9c47fea5e89f4,
               local9_2_mbfb9c47fea5e89f4,
               false
            );
         }

         for (int local11_6_mbfb9c47fea5e89f4 = 2; local11_6_mbfb9c47fea5e89f4 < 9; local11_6_mbfb9c47fea5e89f4 += 2) {
            this.generateBox(
               arg0_mbfb9c47fea5e89f4,
               arg4_mbfb9c47fea5e89f4,
               local11_6_mbfb9c47fea5e89f4,
               3,
               15,
               local11_6_mbfb9c47fea5e89f4,
               4,
               15,
               local10_3_mbfb9c47fea5e89f4,
               local10_3_mbfb9c47fea5e89f4,
               false
            );
         }

         BlockState local11_8_mbfb9c47fea5e89f4 = Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 4, 1, 5, 6, 1, 7, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 4, 2, 6, 6, 2, 7, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_mbfb9c47fea5e89f4, arg4_mbfb9c47fea5e89f4, 4, 3, 7, 6, 3, 7, false, arg3_mbfb9c47fea5e89f4, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );

         for (int local12_9_mbfb9c47fea5e89f4 = 4; local12_9_mbfb9c47fea5e89f4 <= 6; local12_9_mbfb9c47fea5e89f4++) {
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local11_8_mbfb9c47fea5e89f4, local12_9_mbfb9c47fea5e89f4, 1, 4, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local11_8_mbfb9c47fea5e89f4, local12_9_mbfb9c47fea5e89f4, 2, 5, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local11_8_mbfb9c47fea5e89f4, local12_9_mbfb9c47fea5e89f4, 3, 6, arg4_mbfb9c47fea5e89f4);
         }

         BlockState local12_11_mbfb9c47fea5e89f4 = Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.FACING, Direction.NORTH);
         BlockState local13_12_mbfb9c47fea5e89f4 = Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.FACING, Direction.SOUTH);
         BlockState local14_13_mbfb9c47fea5e89f4 = Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.FACING, Direction.EAST);
         BlockState local15_14_mbfb9c47fea5e89f4 = Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.FACING, Direction.WEST);
         boolean local16_15_mbfb9c47fea5e89f4 = true;
         boolean[] local17_16_mbfb9c47fea5e89f4 = new boolean[12];

         for (int local18_17_mbfb9c47fea5e89f4 = 0; local18_17_mbfb9c47fea5e89f4 < local17_16_mbfb9c47fea5e89f4.length; local18_17_mbfb9c47fea5e89f4++) {
            local17_16_mbfb9c47fea5e89f4[local18_17_mbfb9c47fea5e89f4] = arg3_mbfb9c47fea5e89f4.nextFloat() > 0.9F;
            local16_15_mbfb9c47fea5e89f4 &= local17_16_mbfb9c47fea5e89f4[local18_17_mbfb9c47fea5e89f4];
         }

         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local12_11_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[0]),
            4,
            3,
            8,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local12_11_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[1]),
            5,
            3,
            8,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local12_11_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[2]),
            6,
            3,
            8,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local13_12_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[3]),
            4,
            3,
            12,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local13_12_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[4]),
            5,
            3,
            12,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local13_12_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[5]),
            6,
            3,
            12,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local14_13_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[6]),
            3,
            3,
            9,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local14_13_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[7]),
            3,
            3,
            10,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local14_13_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[8]),
            3,
            3,
            11,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local15_14_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[9]),
            7,
            3,
            9,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local15_14_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[10]),
            7,
            3,
            10,
            arg4_mbfb9c47fea5e89f4
         );
         this.placeBlock(
            arg0_mbfb9c47fea5e89f4,
            local15_14_mbfb9c47fea5e89f4.setValue(EndPortalFrameBlock.HAS_EYE, local17_16_mbfb9c47fea5e89f4[11]),
            7,
            3,
            11,
            arg4_mbfb9c47fea5e89f4
         );
         if (local16_15_mbfb9c47fea5e89f4) {
            BlockState local18_21_mbfb9c47fea5e89f4 = Blocks.END_PORTAL.defaultBlockState();
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 4, 3, 9, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 5, 3, 9, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 6, 3, 9, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 4, 3, 10, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 5, 3, 10, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 6, 3, 10, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 4, 3, 11, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 5, 3, 11, arg4_mbfb9c47fea5e89f4);
            this.placeBlock(arg0_mbfb9c47fea5e89f4, local18_21_mbfb9c47fea5e89f4, 6, 3, 11, arg4_mbfb9c47fea5e89f4);
         }

         if (!this.hasPlacedSpawner) {
            BlockPos local18_23_mbfb9c47fea5e89f4 = this.getWorldPos(5, 3, 6);
            if (arg4_mbfb9c47fea5e89f4.isInside(local18_23_mbfb9c47fea5e89f4)) {
               this.hasPlacedSpawner = true;
               arg0_mbfb9c47fea5e89f4.setBlock(local18_23_mbfb9c47fea5e89f4, Blocks.SPAWNER.defaultBlockState(), 2);
               if (arg0_mbfb9c47fea5e89f4.getBlockEntity(local18_23_mbfb9c47fea5e89f4) instanceof SpawnerBlockEntity local19_24_mbfb9c47fea5e89f4) {
                  local19_24_mbfb9c47fea5e89f4.setEntityId(EntityType.SILVERFISH, arg3_mbfb9c47fea5e89f4);
               }
            }
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_me8ea713ab24de04f, StructurePieceAccessor arg1_me8ea713ab24de04f, RandomSource arg2_me8ea713ab24de04f) {
         if (arg0_me8ea713ab24de04f != null) {
            ((StrongholdPieces.StartPiece)arg0_me8ea713ab24de04f).portalRoomPiece = this;
         }
      }

      public PortalRoom(CompoundTag arg0_m1695efdd94795571) {
         super(StructurePieceType.STRONGHOLD_PORTAL_ROOM, arg0_m1695efdd94795571);
         this.hasPlacedSpawner = arg0_m1695efdd94795571.getBoolean("Mob");
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_me0389fe0bc39c42f, CompoundTag arg1_me0389fe0bc39c42f) {
         super.addAdditionalSaveData(arg0_me0389fe0bc39c42f, arg1_me0389fe0bc39c42f);
         arg1_me0389fe0bc39c42f.putBoolean("Mob", this.hasPlacedSpawner);
      }

      public PortalRoom(int arg0_m2615815990c0471e, BoundingBox arg1_m2615815990c0471e, Direction arg2_m2615815990c0471e) {
         super(StructurePieceType.STRONGHOLD_PORTAL_ROOM, arg0_m2615815990c0471e, arg1_m2615815990c0471e);
         this.setOrientation(arg2_m2615815990c0471e);
      }

      public static StrongholdPieces.PortalRoom createPiece(
         StructurePieceAccessor arg0_m36bfa0a574c67d1a,
         int arg1_m36bfa0a574c67d1a,
         int arg2_m36bfa0a574c67d1a,
         int arg3_m36bfa0a574c67d1a,
         Direction arg4_m36bfa0a574c67d1a,
         int arg5_m36bfa0a574c67d1a
      ) {
         BoundingBox local6_1_m36bfa0a574c67d1a = BoundingBox.orientBox(
            arg1_m36bfa0a574c67d1a, arg2_m36bfa0a574c67d1a, arg3_m36bfa0a574c67d1a, -4, -1, 0, 11, 8, 16, arg4_m36bfa0a574c67d1a
         );
         return isOkBox(local6_1_m36bfa0a574c67d1a) && arg0_m36bfa0a574c67d1a.findCollisionPiece(local6_1_m36bfa0a574c67d1a) == null
            ? new StrongholdPieces.PortalRoom(arg5_m36bfa0a574c67d1a, local6_1_m36bfa0a574c67d1a, arg4_m36bfa0a574c67d1a)
            : null;
      }
   }

   public static class PrisonHall extends StrongholdPieces.StrongholdPiece {
      protected static final int WIDTH = 9;
      protected static final int HEIGHT = 5;
      protected static final int DEPTH = 11;

      @Override
      public void addChildren(StructurePiece arg0_mfc2efd1311b8974c, StructurePieceAccessor arg1_mfc2efd1311b8974c, RandomSource arg2_mfc2efd1311b8974c) {
         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_mfc2efd1311b8974c, arg1_mfc2efd1311b8974c, arg2_mfc2efd1311b8974c, 1, 1);
      }

      public PrisonHall(CompoundTag arg0_m2ed899cc08c94507) {
         super(StructurePieceType.STRONGHOLD_PRISON_HALL, arg0_m2ed899cc08c94507);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m8556d4e981f84a83,
         StructureManager arg1_m8556d4e981f84a83,
         ChunkGenerator arg2_m8556d4e981f84a83,
         RandomSource arg3_m8556d4e981f84a83,
         BoundingBox arg4_m8556d4e981f84a83,
         ChunkPos arg5_m8556d4e981f84a83,
         BlockPos arg6_m8556d4e981f84a83
      ) {
         this.generateBox(
            arg0_m8556d4e981f84a83, arg4_m8556d4e981f84a83, 0, 0, 0, 8, 4, 10, true, arg3_m8556d4e981f84a83, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m8556d4e981f84a83, arg3_m8556d4e981f84a83, arg4_m8556d4e981f84a83, this.entryDoor, 1, 1, 0);
         this.generateBox(arg0_m8556d4e981f84a83, arg4_m8556d4e981f84a83, 1, 1, 10, 3, 3, 10, CAVE_AIR, CAVE_AIR, false);
         this.generateBox(
            arg0_m8556d4e981f84a83, arg4_m8556d4e981f84a83, 4, 1, 1, 4, 3, 1, false, arg3_m8556d4e981f84a83, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m8556d4e981f84a83, arg4_m8556d4e981f84a83, 4, 1, 3, 4, 3, 3, false, arg3_m8556d4e981f84a83, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m8556d4e981f84a83, arg4_m8556d4e981f84a83, 4, 1, 7, 4, 3, 7, false, arg3_m8556d4e981f84a83, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateBox(
            arg0_m8556d4e981f84a83, arg4_m8556d4e981f84a83, 4, 1, 9, 4, 3, 9, false, arg3_m8556d4e981f84a83, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );

         for (int local8_1_m8556d4e981f84a83 = 1; local8_1_m8556d4e981f84a83 <= 3; local8_1_m8556d4e981f84a83++) {
            this.placeBlock(
               arg0_m8556d4e981f84a83,
               Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true),
               4,
               local8_1_m8556d4e981f84a83,
               4,
               arg4_m8556d4e981f84a83
            );
            this.placeBlock(
               arg0_m8556d4e981f84a83,
               Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true).setValue(IronBarsBlock.EAST, true),
               4,
               local8_1_m8556d4e981f84a83,
               5,
               arg4_m8556d4e981f84a83
            );
            this.placeBlock(
               arg0_m8556d4e981f84a83,
               Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true),
               4,
               local8_1_m8556d4e981f84a83,
               6,
               arg4_m8556d4e981f84a83
            );
            this.placeBlock(
               arg0_m8556d4e981f84a83,
               Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.WEST, true).setValue(IronBarsBlock.EAST, true),
               5,
               local8_1_m8556d4e981f84a83,
               5,
               arg4_m8556d4e981f84a83
            );
            this.placeBlock(
               arg0_m8556d4e981f84a83,
               Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.WEST, true).setValue(IronBarsBlock.EAST, true),
               6,
               local8_1_m8556d4e981f84a83,
               5,
               arg4_m8556d4e981f84a83
            );
            this.placeBlock(
               arg0_m8556d4e981f84a83,
               Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.WEST, true).setValue(IronBarsBlock.EAST, true),
               7,
               local8_1_m8556d4e981f84a83,
               5,
               arg4_m8556d4e981f84a83
            );
         }

         this.placeBlock(
            arg0_m8556d4e981f84a83,
            Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true),
            4,
            3,
            2,
            arg4_m8556d4e981f84a83
         );
         this.placeBlock(
            arg0_m8556d4e981f84a83,
            Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true),
            4,
            3,
            8,
            arg4_m8556d4e981f84a83
         );
         BlockState local8_3_m8556d4e981f84a83 = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST);
         BlockState local9_4_m8556d4e981f84a83 = Blocks.IRON_DOOR
            .defaultBlockState()
            .setValue(DoorBlock.FACING, Direction.WEST)
            .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
         this.placeBlock(arg0_m8556d4e981f84a83, local8_3_m8556d4e981f84a83, 4, 1, 2, arg4_m8556d4e981f84a83);
         this.placeBlock(arg0_m8556d4e981f84a83, local9_4_m8556d4e981f84a83, 4, 2, 2, arg4_m8556d4e981f84a83);
         this.placeBlock(arg0_m8556d4e981f84a83, local8_3_m8556d4e981f84a83, 4, 1, 8, arg4_m8556d4e981f84a83);
         this.placeBlock(arg0_m8556d4e981f84a83, local9_4_m8556d4e981f84a83, 4, 2, 8, arg4_m8556d4e981f84a83);
      }

      public PrisonHall(int arg0_m3b1deeef827e38a8, RandomSource arg1_m3b1deeef827e38a8, BoundingBox arg2_m3b1deeef827e38a8, Direction arg3_m3b1deeef827e38a8) {
         super(StructurePieceType.STRONGHOLD_PRISON_HALL, arg0_m3b1deeef827e38a8, arg2_m3b1deeef827e38a8);
         this.setOrientation(arg3_m3b1deeef827e38a8);
         this.entryDoor = this.randomSmallDoor(arg1_m3b1deeef827e38a8);
      }

      public static StrongholdPieces.PrisonHall createPiece(
         StructurePieceAccessor arg0_ma089d82f019d6362,
         RandomSource arg1_ma089d82f019d6362,
         int arg2_ma089d82f019d6362,
         int arg3_ma089d82f019d6362,
         int arg4_ma089d82f019d6362,
         Direction arg5_ma089d82f019d6362,
         int arg6_ma089d82f019d6362
      ) {
         BoundingBox local7_1_ma089d82f019d6362 = BoundingBox.orientBox(
            arg2_ma089d82f019d6362, arg3_ma089d82f019d6362, arg4_ma089d82f019d6362, -1, -1, 0, 9, 5, 11, arg5_ma089d82f019d6362
         );
         return isOkBox(local7_1_ma089d82f019d6362) && arg0_ma089d82f019d6362.findCollisionPiece(local7_1_ma089d82f019d6362) == null
            ? new StrongholdPieces.PrisonHall(arg6_ma089d82f019d6362, arg1_ma089d82f019d6362, local7_1_ma089d82f019d6362, arg5_ma089d82f019d6362)
            : null;
      }
   }

   public static class RightTurn extends StrongholdPieces.Turn {
      @Override
      public void addChildren(StructurePiece arg0_ma38240e9c3d01ab6, StructurePieceAccessor arg1_ma38240e9c3d01ab6, RandomSource arg2_ma38240e9c3d01ab6) {
         Direction local4_1_ma38240e9c3d01ab6 = this.getOrientation();
         if (local4_1_ma38240e9c3d01ab6 != Direction.NORTH && local4_1_ma38240e9c3d01ab6 != Direction.EAST) {
            this.generateSmallDoorChildLeft((StrongholdPieces.StartPiece)arg0_ma38240e9c3d01ab6, arg1_ma38240e9c3d01ab6, arg2_ma38240e9c3d01ab6, 1, 1);
         } else {
            this.generateSmallDoorChildRight((StrongholdPieces.StartPiece)arg0_ma38240e9c3d01ab6, arg1_ma38240e9c3d01ab6, arg2_ma38240e9c3d01ab6, 1, 1);
         }
      }

      public RightTurn(CompoundTag arg0_m06b7dfbede240e04) {
         super(StructurePieceType.STRONGHOLD_RIGHT_TURN, arg0_m06b7dfbede240e04);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m3ac0be2ef6403985,
         StructureManager arg1_m3ac0be2ef6403985,
         ChunkGenerator arg2_m3ac0be2ef6403985,
         RandomSource arg3_m3ac0be2ef6403985,
         BoundingBox arg4_m3ac0be2ef6403985,
         ChunkPos arg5_m3ac0be2ef6403985,
         BlockPos arg6_m3ac0be2ef6403985
      ) {
         this.generateBox(
            arg0_m3ac0be2ef6403985, arg4_m3ac0be2ef6403985, 0, 0, 0, 4, 4, 4, true, arg3_m3ac0be2ef6403985, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m3ac0be2ef6403985, arg3_m3ac0be2ef6403985, arg4_m3ac0be2ef6403985, this.entryDoor, 1, 1, 0);
         Direction local8_1_m3ac0be2ef6403985 = this.getOrientation();
         if (local8_1_m3ac0be2ef6403985 != Direction.NORTH && local8_1_m3ac0be2ef6403985 != Direction.EAST) {
            this.generateBox(arg0_m3ac0be2ef6403985, arg4_m3ac0be2ef6403985, 0, 1, 1, 0, 3, 3, CAVE_AIR, CAVE_AIR, false);
         } else {
            this.generateBox(arg0_m3ac0be2ef6403985, arg4_m3ac0be2ef6403985, 4, 1, 1, 4, 3, 3, CAVE_AIR, CAVE_AIR, false);
         }
      }

      public static StrongholdPieces.RightTurn createPiece(
         StructurePieceAccessor arg0_m513fa89805a3560d,
         RandomSource arg1_m513fa89805a3560d,
         int arg2_m513fa89805a3560d,
         int arg3_m513fa89805a3560d,
         int arg4_m513fa89805a3560d,
         Direction arg5_m513fa89805a3560d,
         int arg6_m513fa89805a3560d
      ) {
         BoundingBox local7_1_m513fa89805a3560d = BoundingBox.orientBox(
            arg2_m513fa89805a3560d, arg3_m513fa89805a3560d, arg4_m513fa89805a3560d, -1, -1, 0, 5, 5, 5, arg5_m513fa89805a3560d
         );
         return isOkBox(local7_1_m513fa89805a3560d) && arg0_m513fa89805a3560d.findCollisionPiece(local7_1_m513fa89805a3560d) == null
            ? new StrongholdPieces.RightTurn(arg6_m513fa89805a3560d, arg1_m513fa89805a3560d, local7_1_m513fa89805a3560d, arg5_m513fa89805a3560d)
            : null;
      }

      public RightTurn(int arg0_mb17ce64b43748d2a, RandomSource arg1_mb17ce64b43748d2a, BoundingBox arg2_mb17ce64b43748d2a, Direction arg3_mb17ce64b43748d2a) {
         super(StructurePieceType.STRONGHOLD_RIGHT_TURN, arg0_mb17ce64b43748d2a, arg2_mb17ce64b43748d2a);
         this.setOrientation(arg3_mb17ce64b43748d2a);
         this.entryDoor = this.randomSmallDoor(arg1_mb17ce64b43748d2a);
      }
   }

   public static class RoomCrossing extends StrongholdPieces.StrongholdPiece {
      protected static final int WIDTH = 11;
      protected static final int HEIGHT = 7;
      protected static final int DEPTH = 11;
      protected final int type;

      public RoomCrossing(CompoundTag arg0_m72b2c4558130f45a) {
         super(StructurePieceType.STRONGHOLD_ROOM_CROSSING, arg0_m72b2c4558130f45a);
         this.type = arg0_m72b2c4558130f45a.getInt("Type");
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mf4f8398bf5117570,
         StructureManager arg1_mf4f8398bf5117570,
         ChunkGenerator arg2_mf4f8398bf5117570,
         RandomSource arg3_mf4f8398bf5117570,
         BoundingBox arg4_mf4f8398bf5117570,
         ChunkPos arg5_mf4f8398bf5117570,
         BlockPos arg6_mf4f8398bf5117570
      ) {
         this.generateBox(
            arg0_mf4f8398bf5117570, arg4_mf4f8398bf5117570, 0, 0, 0, 10, 6, 10, true, arg3_mf4f8398bf5117570, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_mf4f8398bf5117570, arg3_mf4f8398bf5117570, arg4_mf4f8398bf5117570, this.entryDoor, 4, 1, 0);
         this.generateBox(arg0_mf4f8398bf5117570, arg4_mf4f8398bf5117570, 4, 1, 10, 6, 3, 10, CAVE_AIR, CAVE_AIR, false);
         this.generateBox(arg0_mf4f8398bf5117570, arg4_mf4f8398bf5117570, 0, 1, 4, 0, 3, 6, CAVE_AIR, CAVE_AIR, false);
         this.generateBox(arg0_mf4f8398bf5117570, arg4_mf4f8398bf5117570, 10, 1, 4, 10, 3, 6, CAVE_AIR, CAVE_AIR, false);
         switch (this.type) {
            case 0:
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 5, 1, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 5, 2, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 5, 3, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(
                  arg0_mf4f8398bf5117570,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.WEST),
                  4,
                  3,
                  5,
                  arg4_mf4f8398bf5117570
               );
               this.placeBlock(
                  arg0_mf4f8398bf5117570,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST),
                  6,
                  3,
                  5,
                  arg4_mf4f8398bf5117570
               );
               this.placeBlock(
                  arg0_mf4f8398bf5117570,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH),
                  5,
                  3,
                  4,
                  arg4_mf4f8398bf5117570
               );
               this.placeBlock(
                  arg0_mf4f8398bf5117570,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH),
                  5,
                  3,
                  6,
                  arg4_mf4f8398bf5117570
               );
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 4, 1, 4, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 4, 1, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 4, 1, 6, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 6, 1, 4, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 6, 1, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 6, 1, 6, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 5, 1, 4, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 5, 1, 6, arg4_mf4f8398bf5117570);
               break;
            case 1:
               for (int local8_3_mf4f8398bf5117570 = 0; local8_3_mf4f8398bf5117570 < 5; local8_3_mf4f8398bf5117570++) {
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 3, 1, 3 + local8_3_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 7, 1, 3 + local8_3_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 3 + local8_3_mf4f8398bf5117570, 1, 3, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 3 + local8_3_mf4f8398bf5117570, 1, 7, arg4_mf4f8398bf5117570);
               }

               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 5, 1, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 5, 2, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.STONE_BRICKS.defaultBlockState(), 5, 3, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.WATER.defaultBlockState(), 5, 4, 5, arg4_mf4f8398bf5117570);
               break;
            case 2:
               for (int local8_6_mf4f8398bf5117570 = 1; local8_6_mf4f8398bf5117570 <= 9; local8_6_mf4f8398bf5117570++) {
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 1, 3, local8_6_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 9, 3, local8_6_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
               }

               for (int local8_8_mf4f8398bf5117570 = 1; local8_8_mf4f8398bf5117570 <= 9; local8_8_mf4f8398bf5117570++) {
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), local8_8_mf4f8398bf5117570, 3, 1, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), local8_8_mf4f8398bf5117570, 3, 9, arg4_mf4f8398bf5117570);
               }

               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 5, 1, 4, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 5, 1, 6, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 5, 3, 4, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 5, 3, 6, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 4, 1, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 6, 1, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 4, 3, 5, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 6, 3, 5, arg4_mf4f8398bf5117570);

               for (int local8_10_mf4f8398bf5117570 = 1; local8_10_mf4f8398bf5117570 <= 3; local8_10_mf4f8398bf5117570++) {
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 4, local8_10_mf4f8398bf5117570, 4, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 6, local8_10_mf4f8398bf5117570, 4, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 4, local8_10_mf4f8398bf5117570, 6, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.COBBLESTONE.defaultBlockState(), 6, local8_10_mf4f8398bf5117570, 6, arg4_mf4f8398bf5117570);
               }

               this.placeBlock(arg0_mf4f8398bf5117570, Blocks.WALL_TORCH.defaultBlockState(), 5, 3, 5, arg4_mf4f8398bf5117570);

               for (int local8_12_mf4f8398bf5117570 = 2; local8_12_mf4f8398bf5117570 <= 8; local8_12_mf4f8398bf5117570++) {
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 2, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 3, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  if (local8_12_mf4f8398bf5117570 <= 3 || local8_12_mf4f8398bf5117570 >= 7) {
                     this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 4, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                     this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 5, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                     this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 6, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  }

                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 7, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
                  this.placeBlock(arg0_mf4f8398bf5117570, Blocks.OAK_PLANKS.defaultBlockState(), 8, 3, local8_12_mf4f8398bf5117570, arg4_mf4f8398bf5117570);
               }

               BlockState local8_16_mf4f8398bf5117570 = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST);
               this.placeBlock(arg0_mf4f8398bf5117570, local8_16_mf4f8398bf5117570, 9, 1, 3, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, local8_16_mf4f8398bf5117570, 9, 2, 3, arg4_mf4f8398bf5117570);
               this.placeBlock(arg0_mf4f8398bf5117570, local8_16_mf4f8398bf5117570, 9, 3, 3, arg4_mf4f8398bf5117570);
               this.createChest(arg0_mf4f8398bf5117570, arg4_mf4f8398bf5117570, arg3_mf4f8398bf5117570, 3, 4, 8, BuiltInLootTables.STRONGHOLD_CROSSING);
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_m1503e459ef029457, StructurePieceAccessor arg1_m1503e459ef029457, RandomSource arg2_m1503e459ef029457) {
         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_m1503e459ef029457, arg1_m1503e459ef029457, arg2_m1503e459ef029457, 4, 1);
         this.generateSmallDoorChildLeft((StrongholdPieces.StartPiece)arg0_m1503e459ef029457, arg1_m1503e459ef029457, arg2_m1503e459ef029457, 1, 4);
         this.generateSmallDoorChildRight((StrongholdPieces.StartPiece)arg0_m1503e459ef029457, arg1_m1503e459ef029457, arg2_m1503e459ef029457, 1, 4);
      }

      public static StrongholdPieces.RoomCrossing createPiece(
         StructurePieceAccessor arg0_m987f777c0e20bcee,
         RandomSource arg1_m987f777c0e20bcee,
         int arg2_m987f777c0e20bcee,
         int arg3_m987f777c0e20bcee,
         int arg4_m987f777c0e20bcee,
         Direction arg5_m987f777c0e20bcee,
         int arg6_m987f777c0e20bcee
      ) {
         BoundingBox local7_1_m987f777c0e20bcee = BoundingBox.orientBox(
            arg2_m987f777c0e20bcee, arg3_m987f777c0e20bcee, arg4_m987f777c0e20bcee, -4, -1, 0, 11, 7, 11, arg5_m987f777c0e20bcee
         );
         return isOkBox(local7_1_m987f777c0e20bcee) && arg0_m987f777c0e20bcee.findCollisionPiece(local7_1_m987f777c0e20bcee) == null
            ? new StrongholdPieces.RoomCrossing(arg6_m987f777c0e20bcee, arg1_m987f777c0e20bcee, local7_1_m987f777c0e20bcee, arg5_m987f777c0e20bcee)
            : null;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m8fe750629f18b200, CompoundTag arg1_m8fe750629f18b200) {
         super.addAdditionalSaveData(arg0_m8fe750629f18b200, arg1_m8fe750629f18b200);
         arg1_m8fe750629f18b200.putInt("Type", this.type);
      }

      public RoomCrossing(int arg0_mec065f3eb5ec3b93, RandomSource arg1_mec065f3eb5ec3b93, BoundingBox arg2_mec065f3eb5ec3b93, Direction arg3_mec065f3eb5ec3b93) {
         super(StructurePieceType.STRONGHOLD_ROOM_CROSSING, arg0_mec065f3eb5ec3b93, arg2_mec065f3eb5ec3b93);
         this.setOrientation(arg3_mec065f3eb5ec3b93);
         this.entryDoor = this.randomSmallDoor(arg1_mec065f3eb5ec3b93);
         this.type = arg1_mec065f3eb5ec3b93.nextInt(5);
      }
   }

   static class SmoothStoneSelector extends StructurePiece.BlockSelector {
      @Override
      public void next(
         RandomSource arg0_m4255636f3c903175,
         int arg1_m4255636f3c903175,
         int arg2_m4255636f3c903175,
         int arg3_m4255636f3c903175,
         boolean arg4_m4255636f3c903175
      ) {
         if (arg4_m4255636f3c903175) {
            float local6_1_m4255636f3c903175 = arg0_m4255636f3c903175.nextFloat();
            if (local6_1_m4255636f3c903175 < 0.2F) {
               this.next = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            } else if (local6_1_m4255636f3c903175 < 0.5F) {
               this.next = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            } else if (local6_1_m4255636f3c903175 < 0.55F) {
               this.next = Blocks.INFESTED_STONE_BRICKS.defaultBlockState();
            } else {
               this.next = Blocks.STONE_BRICKS.defaultBlockState();
            }
         } else {
            this.next = Blocks.CAVE_AIR.defaultBlockState();
         }
      }
   }

   public static class StairsDown extends StrongholdPieces.StrongholdPiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 11;
      private static final int DEPTH = 5;
      private final boolean isSource;

      public StairsDown(StructurePieceType arg0_mb232a28d5425251c, CompoundTag arg1_mb232a28d5425251c) {
         super(arg0_mb232a28d5425251c, arg1_mb232a28d5425251c);
         this.isSource = arg1_mb232a28d5425251c.getBoolean("Source");
      }

      public static StrongholdPieces.StairsDown createPiece(
         StructurePieceAccessor arg0_m8b140223c884a5dc,
         RandomSource arg1_m8b140223c884a5dc,
         int arg2_m8b140223c884a5dc,
         int arg3_m8b140223c884a5dc,
         int arg4_m8b140223c884a5dc,
         Direction arg5_m8b140223c884a5dc,
         int arg6_m8b140223c884a5dc
      ) {
         BoundingBox local7_1_m8b140223c884a5dc = BoundingBox.orientBox(
            arg2_m8b140223c884a5dc, arg3_m8b140223c884a5dc, arg4_m8b140223c884a5dc, -1, -7, 0, 5, 11, 5, arg5_m8b140223c884a5dc
         );
         return isOkBox(local7_1_m8b140223c884a5dc) && arg0_m8b140223c884a5dc.findCollisionPiece(local7_1_m8b140223c884a5dc) == null
            ? new StrongholdPieces.StairsDown(arg6_m8b140223c884a5dc, arg1_m8b140223c884a5dc, local7_1_m8b140223c884a5dc, arg5_m8b140223c884a5dc)
            : null;
      }

      @Override
      public void addChildren(StructurePiece arg0_m4d06a54bd4cde9ac, StructurePieceAccessor arg1_m4d06a54bd4cde9ac, RandomSource arg2_m4d06a54bd4cde9ac) {
         if (this.isSource) {
            StrongholdPieces.imposedPiece = StrongholdPieces.FiveCrossing.class;
         }

         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_m4d06a54bd4cde9ac, arg1_m4d06a54bd4cde9ac, arg2_m4d06a54bd4cde9ac, 1, 1);
      }

      public StairsDown(CompoundTag arg0_m21677faf8671bea2) {
         this(StructurePieceType.STRONGHOLD_STAIRS_DOWN, arg0_m21677faf8671bea2);
      }

      public StairsDown(int arg0_m8c4133e52a46bb0e, RandomSource arg1_m8c4133e52a46bb0e, BoundingBox arg2_m8c4133e52a46bb0e, Direction arg3_m8c4133e52a46bb0e) {
         super(StructurePieceType.STRONGHOLD_STAIRS_DOWN, arg0_m8c4133e52a46bb0e, arg2_m8c4133e52a46bb0e);
         this.isSource = false;
         this.setOrientation(arg3_m8c4133e52a46bb0e);
         this.entryDoor = this.randomSmallDoor(arg1_m8c4133e52a46bb0e);
      }

      public StairsDown(
         StructurePieceType arg0_m0b1a0b9777ebc166,
         int arg1_m0b1a0b9777ebc166,
         int arg2_m0b1a0b9777ebc166,
         int arg3_m0b1a0b9777ebc166,
         Direction arg4_m0b1a0b9777ebc166
      ) {
         super(
            arg0_m0b1a0b9777ebc166,
            arg1_m0b1a0b9777ebc166,
            makeBoundingBox(arg2_m0b1a0b9777ebc166, 64, arg3_m0b1a0b9777ebc166, arg4_m0b1a0b9777ebc166, 5, 11, 5)
         );
         this.isSource = true;
         this.setOrientation(arg4_m0b1a0b9777ebc166);
         this.entryDoor = StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m80b9e7ad611f290a, CompoundTag arg1_m80b9e7ad611f290a) {
         super.addAdditionalSaveData(arg0_m80b9e7ad611f290a, arg1_m80b9e7ad611f290a);
         arg1_m80b9e7ad611f290a.putBoolean("Source", this.isSource);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m3eb720ac1d8db317,
         StructureManager arg1_m3eb720ac1d8db317,
         ChunkGenerator arg2_m3eb720ac1d8db317,
         RandomSource arg3_m3eb720ac1d8db317,
         BoundingBox arg4_m3eb720ac1d8db317,
         ChunkPos arg5_m3eb720ac1d8db317,
         BlockPos arg6_m3eb720ac1d8db317
      ) {
         this.generateBox(
            arg0_m3eb720ac1d8db317, arg4_m3eb720ac1d8db317, 0, 0, 0, 4, 10, 4, true, arg3_m3eb720ac1d8db317, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m3eb720ac1d8db317, arg3_m3eb720ac1d8db317, arg4_m3eb720ac1d8db317, this.entryDoor, 1, 7, 0);
         this.generateSmallDoor(
            arg0_m3eb720ac1d8db317, arg3_m3eb720ac1d8db317, arg4_m3eb720ac1d8db317, StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING, 1, 1, 4
         );
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 2, 6, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 1, 5, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 6, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 1, 5, 2, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 1, 4, 3, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 5, 3, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 2, 4, 3, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 3, 3, 3, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 3, 4, 3, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 3, 3, 2, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 3, 2, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 3, 3, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 2, 2, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 1, 1, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 2, 1, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.STONE_BRICKS.defaultBlockState(), 1, 1, 2, arg4_m3eb720ac1d8db317);
         this.placeBlock(arg0_m3eb720ac1d8db317, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 1, 3, arg4_m3eb720ac1d8db317);
      }
   }

   public static class StartPiece extends StrongholdPieces.StairsDown {
      public StrongholdPieces.PieceWeight previousPiece;
      @Nullable
      public StrongholdPieces.PortalRoom portalRoomPiece;
      public final List<StructurePiece> pendingChildren = Lists.newArrayList();

      public StartPiece(RandomSource arg0_m07e1cdcaaac501c4, int arg1_m07e1cdcaaac501c4, int arg2_m07e1cdcaaac501c4) {
         super(StructurePieceType.STRONGHOLD_START, 0, arg1_m07e1cdcaaac501c4, arg2_m07e1cdcaaac501c4, getRandomHorizontalDirection(arg0_m07e1cdcaaac501c4));
      }

      public StartPiece(CompoundTag arg0_mf3c358011f20e60e) {
         super(StructurePieceType.STRONGHOLD_START, arg0_mf3c358011f20e60e);
      }

      @Override
      public BlockPos getLocatorPosition() {
         return this.portalRoomPiece != null ? this.portalRoomPiece.getLocatorPosition() : super.getLocatorPosition();
      }
   }

   public static class Straight extends StrongholdPieces.StrongholdPiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 5;
      private static final int DEPTH = 7;
      private final boolean leftChild;
      private final boolean rightChild;

      public static StrongholdPieces.Straight createPiece(
         StructurePieceAccessor arg0_m369b5bc2391f67ea,
         RandomSource arg1_m369b5bc2391f67ea,
         int arg2_m369b5bc2391f67ea,
         int arg3_m369b5bc2391f67ea,
         int arg4_m369b5bc2391f67ea,
         Direction arg5_m369b5bc2391f67ea,
         int arg6_m369b5bc2391f67ea
      ) {
         BoundingBox local7_1_m369b5bc2391f67ea = BoundingBox.orientBox(
            arg2_m369b5bc2391f67ea, arg3_m369b5bc2391f67ea, arg4_m369b5bc2391f67ea, -1, -1, 0, 5, 5, 7, arg5_m369b5bc2391f67ea
         );
         return isOkBox(local7_1_m369b5bc2391f67ea) && arg0_m369b5bc2391f67ea.findCollisionPiece(local7_1_m369b5bc2391f67ea) == null
            ? new StrongholdPieces.Straight(arg6_m369b5bc2391f67ea, arg1_m369b5bc2391f67ea, local7_1_m369b5bc2391f67ea, arg5_m369b5bc2391f67ea)
            : null;
      }

      @Override
      public void addChildren(StructurePiece arg0_md4cd3164b1ba5db4, StructurePieceAccessor arg1_md4cd3164b1ba5db4, RandomSource arg2_md4cd3164b1ba5db4) {
         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_md4cd3164b1ba5db4, arg1_md4cd3164b1ba5db4, arg2_md4cd3164b1ba5db4, 1, 1);
         if (this.leftChild) {
            this.generateSmallDoorChildLeft((StrongholdPieces.StartPiece)arg0_md4cd3164b1ba5db4, arg1_md4cd3164b1ba5db4, arg2_md4cd3164b1ba5db4, 1, 2);
         }

         if (this.rightChild) {
            this.generateSmallDoorChildRight((StrongholdPieces.StartPiece)arg0_md4cd3164b1ba5db4, arg1_md4cd3164b1ba5db4, arg2_md4cd3164b1ba5db4, 1, 2);
         }
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m42441be62ad13848, CompoundTag arg1_m42441be62ad13848) {
         super.addAdditionalSaveData(arg0_m42441be62ad13848, arg1_m42441be62ad13848);
         arg1_m42441be62ad13848.putBoolean("Left", this.leftChild);
         arg1_m42441be62ad13848.putBoolean("Right", this.rightChild);
      }

      public Straight(CompoundTag arg0_m8d8c0e6f31ba6aa2) {
         super(StructurePieceType.STRONGHOLD_STRAIGHT, arg0_m8d8c0e6f31ba6aa2);
         this.leftChild = arg0_m8d8c0e6f31ba6aa2.getBoolean("Left");
         this.rightChild = arg0_m8d8c0e6f31ba6aa2.getBoolean("Right");
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m37e26cfb50a0c066,
         StructureManager arg1_m37e26cfb50a0c066,
         ChunkGenerator arg2_m37e26cfb50a0c066,
         RandomSource arg3_m37e26cfb50a0c066,
         BoundingBox arg4_m37e26cfb50a0c066,
         ChunkPos arg5_m37e26cfb50a0c066,
         BlockPos arg6_m37e26cfb50a0c066
      ) {
         this.generateBox(
            arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, 0, 0, 0, 4, 4, 6, true, arg3_m37e26cfb50a0c066, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m37e26cfb50a0c066, arg3_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, this.entryDoor, 1, 1, 0);
         this.generateSmallDoor(
            arg0_m37e26cfb50a0c066, arg3_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING, 1, 1, 6
         );
         BlockState local8_1_m37e26cfb50a0c066 = Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST);
         BlockState local9_2_m37e26cfb50a0c066 = Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.WEST);
         this.maybeGenerateBlock(arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, arg3_m37e26cfb50a0c066, 0.1F, 1, 2, 1, local8_1_m37e26cfb50a0c066);
         this.maybeGenerateBlock(arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, arg3_m37e26cfb50a0c066, 0.1F, 3, 2, 1, local9_2_m37e26cfb50a0c066);
         this.maybeGenerateBlock(arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, arg3_m37e26cfb50a0c066, 0.1F, 1, 2, 5, local8_1_m37e26cfb50a0c066);
         this.maybeGenerateBlock(arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, arg3_m37e26cfb50a0c066, 0.1F, 3, 2, 5, local9_2_m37e26cfb50a0c066);
         if (this.leftChild) {
            this.generateBox(arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, 0, 1, 2, 0, 3, 4, CAVE_AIR, CAVE_AIR, false);
         }

         if (this.rightChild) {
            this.generateBox(arg0_m37e26cfb50a0c066, arg4_m37e26cfb50a0c066, 4, 1, 2, 4, 3, 4, CAVE_AIR, CAVE_AIR, false);
         }
      }

      public Straight(int arg0_m580d63444d257baf, RandomSource arg1_m580d63444d257baf, BoundingBox arg2_m580d63444d257baf, Direction arg3_m580d63444d257baf) {
         super(StructurePieceType.STRONGHOLD_STRAIGHT, arg0_m580d63444d257baf, arg2_m580d63444d257baf);
         this.setOrientation(arg3_m580d63444d257baf);
         this.entryDoor = this.randomSmallDoor(arg1_m580d63444d257baf);
         this.leftChild = arg1_m580d63444d257baf.nextInt(2) == 0;
         this.rightChild = arg1_m580d63444d257baf.nextInt(2) == 0;
      }
   }

   public static class StraightStairsDown extends StrongholdPieces.StrongholdPiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 11;
      private static final int DEPTH = 8;

      @Override
      public void postProcess(
         WorldGenLevel arg0_m7c69f4d3fe977653,
         StructureManager arg1_m7c69f4d3fe977653,
         ChunkGenerator arg2_m7c69f4d3fe977653,
         RandomSource arg3_m7c69f4d3fe977653,
         BoundingBox arg4_m7c69f4d3fe977653,
         ChunkPos arg5_m7c69f4d3fe977653,
         BlockPos arg6_m7c69f4d3fe977653
      ) {
         this.generateBox(
            arg0_m7c69f4d3fe977653, arg4_m7c69f4d3fe977653, 0, 0, 0, 4, 10, 7, true, arg3_m7c69f4d3fe977653, StrongholdPieces.SMOOTH_STONE_SELECTOR
         );
         this.generateSmallDoor(arg0_m7c69f4d3fe977653, arg3_m7c69f4d3fe977653, arg4_m7c69f4d3fe977653, this.entryDoor, 1, 7, 0);
         this.generateSmallDoor(
            arg0_m7c69f4d3fe977653, arg3_m7c69f4d3fe977653, arg4_m7c69f4d3fe977653, StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING, 1, 1, 7
         );
         BlockState local8_1_m7c69f4d3fe977653 = Blocks.COBBLESTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);

         for (int local9_2_m7c69f4d3fe977653 = 0; local9_2_m7c69f4d3fe977653 < 6; local9_2_m7c69f4d3fe977653++) {
            this.placeBlock(
               arg0_m7c69f4d3fe977653, local8_1_m7c69f4d3fe977653, 1, 6 - local9_2_m7c69f4d3fe977653, 1 + local9_2_m7c69f4d3fe977653, arg4_m7c69f4d3fe977653
            );
            this.placeBlock(
               arg0_m7c69f4d3fe977653, local8_1_m7c69f4d3fe977653, 2, 6 - local9_2_m7c69f4d3fe977653, 1 + local9_2_m7c69f4d3fe977653, arg4_m7c69f4d3fe977653
            );
            this.placeBlock(
               arg0_m7c69f4d3fe977653, local8_1_m7c69f4d3fe977653, 3, 6 - local9_2_m7c69f4d3fe977653, 1 + local9_2_m7c69f4d3fe977653, arg4_m7c69f4d3fe977653
            );
            if (local9_2_m7c69f4d3fe977653 < 5) {
               this.placeBlock(
                  arg0_m7c69f4d3fe977653,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  1,
                  5 - local9_2_m7c69f4d3fe977653,
                  1 + local9_2_m7c69f4d3fe977653,
                  arg4_m7c69f4d3fe977653
               );
               this.placeBlock(
                  arg0_m7c69f4d3fe977653,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  2,
                  5 - local9_2_m7c69f4d3fe977653,
                  1 + local9_2_m7c69f4d3fe977653,
                  arg4_m7c69f4d3fe977653
               );
               this.placeBlock(
                  arg0_m7c69f4d3fe977653,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  3,
                  5 - local9_2_m7c69f4d3fe977653,
                  1 + local9_2_m7c69f4d3fe977653,
                  arg4_m7c69f4d3fe977653
               );
            }
         }
      }

      public StraightStairsDown(
         int arg0_m40b2eb3091869ba8, RandomSource arg1_m40b2eb3091869ba8, BoundingBox arg2_m40b2eb3091869ba8, Direction arg3_m40b2eb3091869ba8
      ) {
         super(StructurePieceType.STRONGHOLD_STRAIGHT_STAIRS_DOWN, arg0_m40b2eb3091869ba8, arg2_m40b2eb3091869ba8);
         this.setOrientation(arg3_m40b2eb3091869ba8);
         this.entryDoor = this.randomSmallDoor(arg1_m40b2eb3091869ba8);
      }

      @Override
      public void addChildren(StructurePiece arg0_meb71ef77a8da0ce7, StructurePieceAccessor arg1_meb71ef77a8da0ce7, RandomSource arg2_meb71ef77a8da0ce7) {
         this.generateSmallDoorChildForward((StrongholdPieces.StartPiece)arg0_meb71ef77a8da0ce7, arg1_meb71ef77a8da0ce7, arg2_meb71ef77a8da0ce7, 1, 1);
      }

      public static StrongholdPieces.StraightStairsDown createPiece(
         StructurePieceAccessor arg0_m4cb417493df254f7,
         RandomSource arg1_m4cb417493df254f7,
         int arg2_m4cb417493df254f7,
         int arg3_m4cb417493df254f7,
         int arg4_m4cb417493df254f7,
         Direction arg5_m4cb417493df254f7,
         int arg6_m4cb417493df254f7
      ) {
         BoundingBox local7_1_m4cb417493df254f7 = BoundingBox.orientBox(
            arg2_m4cb417493df254f7, arg3_m4cb417493df254f7, arg4_m4cb417493df254f7, -1, -7, 0, 5, 11, 8, arg5_m4cb417493df254f7
         );
         return isOkBox(local7_1_m4cb417493df254f7) && arg0_m4cb417493df254f7.findCollisionPiece(local7_1_m4cb417493df254f7) == null
            ? new StrongholdPieces.StraightStairsDown(arg6_m4cb417493df254f7, arg1_m4cb417493df254f7, local7_1_m4cb417493df254f7, arg5_m4cb417493df254f7)
            : null;
      }

      public StraightStairsDown(CompoundTag arg0_m80678ccbbdf4b777) {
         super(StructurePieceType.STRONGHOLD_STRAIGHT_STAIRS_DOWN, arg0_m80678ccbbdf4b777);
      }
   }

   abstract static class StrongholdPiece extends StructurePiece {
      protected StrongholdPieces.StrongholdPiece.SmallDoorType entryDoor = StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING;

      protected void generateSmallDoor(
         WorldGenLevel arg0_m084c109a2d2b153f,
         RandomSource arg1_m084c109a2d2b153f,
         BoundingBox arg2_m084c109a2d2b153f,
         StrongholdPieces.StrongholdPiece.SmallDoorType arg3_m084c109a2d2b153f,
         int arg4_m084c109a2d2b153f,
         int arg5_m084c109a2d2b153f,
         int arg6_m084c109a2d2b153f
      ) {
         switch (arg3_m084c109a2d2b153f) {
            case OPENING:
               this.generateBox(
                  arg0_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f,
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg4_m084c109a2d2b153f + 3 - 1,
                  arg5_m084c109a2d2b153f + 3 - 1,
                  arg6_m084c109a2d2b153f,
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
               break;
            case WOOD_DOOR:
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.OAK_DOOR.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               break;
            case GRATES:
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.CAVE_AIR.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.CAVE_AIR.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.WEST, true),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.WEST, true),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               break;
            case IRON_DOOR:
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 2,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BRICKS.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_DOOR.defaultBlockState(),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER),
                  arg4_m084c109a2d2b153f + 1,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACING, Direction.NORTH),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f + 1,
                  arg2_m084c109a2d2b153f
               );
               this.placeBlock(
                  arg0_m084c109a2d2b153f,
                  Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACING, Direction.SOUTH),
                  arg4_m084c109a2d2b153f + 2,
                  arg5_m084c109a2d2b153f + 1,
                  arg6_m084c109a2d2b153f - 1,
                  arg2_m084c109a2d2b153f
               );
         }
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m0b97c32e7146f2cf, CompoundTag arg1_m0b97c32e7146f2cf) {
         arg1_m0b97c32e7146f2cf.putString("EntryDoor", this.entryDoor.name());
      }

      public StrongholdPiece(StructurePieceType arg0_m346359af1bc80e39, CompoundTag arg1_m346359af1bc80e39) {
         super(arg0_m346359af1bc80e39, arg1_m346359af1bc80e39);
         this.entryDoor = StrongholdPieces.StrongholdPiece.SmallDoorType.valueOf(arg1_m346359af1bc80e39.getString("EntryDoor"));
      }

      @Nullable
      protected StructurePiece generateSmallDoorChildRight(
         StrongholdPieces.StartPiece arg0_m9ce2596102cfb88d,
         StructurePieceAccessor arg1_m9ce2596102cfb88d,
         RandomSource arg2_m9ce2596102cfb88d,
         int arg3_m9ce2596102cfb88d,
         int arg4_m9ce2596102cfb88d
      ) {
         Direction local6_1_m9ce2596102cfb88d = this.getOrientation();
         if (local6_1_m9ce2596102cfb88d != null) {
            switch (local6_1_m9ce2596102cfb88d) {
               case NORTH:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9ce2596102cfb88d,
                     arg1_m9ce2596102cfb88d,
                     arg2_m9ce2596102cfb88d,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY() + arg3_m9ce2596102cfb88d,
                     this.boundingBox.minZ() + arg4_m9ce2596102cfb88d,
                     Direction.EAST,
                     this.getGenDepth()
                  );
               case SOUTH:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9ce2596102cfb88d,
                     arg1_m9ce2596102cfb88d,
                     arg2_m9ce2596102cfb88d,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY() + arg3_m9ce2596102cfb88d,
                     this.boundingBox.minZ() + arg4_m9ce2596102cfb88d,
                     Direction.EAST,
                     this.getGenDepth()
                  );
               case WEST:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9ce2596102cfb88d,
                     arg1_m9ce2596102cfb88d,
                     arg2_m9ce2596102cfb88d,
                     this.boundingBox.minX() + arg4_m9ce2596102cfb88d,
                     this.boundingBox.minY() + arg3_m9ce2596102cfb88d,
                     this.boundingBox.maxZ() + 1,
                     Direction.SOUTH,
                     this.getGenDepth()
                  );
               case EAST:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9ce2596102cfb88d,
                     arg1_m9ce2596102cfb88d,
                     arg2_m9ce2596102cfb88d,
                     this.boundingBox.minX() + arg4_m9ce2596102cfb88d,
                     this.boundingBox.minY() + arg3_m9ce2596102cfb88d,
                     this.boundingBox.maxZ() + 1,
                     Direction.SOUTH,
                     this.getGenDepth()
                  );
            }
         }

         return null;
      }

      protected StrongholdPieces.StrongholdPiece.SmallDoorType randomSmallDoor(RandomSource arg0_mfaa77fa6cd2d031c) {
         int local2_1_mfaa77fa6cd2d031c = arg0_mfaa77fa6cd2d031c.nextInt(5);
         switch (local2_1_mfaa77fa6cd2d031c) {
            case 0:
            case 1:
            default:
               return StrongholdPieces.StrongholdPiece.SmallDoorType.OPENING;
            case 2:
               return StrongholdPieces.StrongholdPiece.SmallDoorType.WOOD_DOOR;
            case 3:
               return StrongholdPieces.StrongholdPiece.SmallDoorType.GRATES;
            case 4:
               return StrongholdPieces.StrongholdPiece.SmallDoorType.IRON_DOOR;
         }
      }

      @Nullable
      protected StructurePiece generateSmallDoorChildForward(
         StrongholdPieces.StartPiece arg0_m9c083fdcf156b097,
         StructurePieceAccessor arg1_m9c083fdcf156b097,
         RandomSource arg2_m9c083fdcf156b097,
         int arg3_m9c083fdcf156b097,
         int arg4_m9c083fdcf156b097
      ) {
         Direction local6_1_m9c083fdcf156b097 = this.getOrientation();
         if (local6_1_m9c083fdcf156b097 != null) {
            switch (local6_1_m9c083fdcf156b097) {
               case NORTH:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9c083fdcf156b097,
                     arg1_m9c083fdcf156b097,
                     arg2_m9c083fdcf156b097,
                     this.boundingBox.minX() + arg3_m9c083fdcf156b097,
                     this.boundingBox.minY() + arg4_m9c083fdcf156b097,
                     this.boundingBox.minZ() - 1,
                     local6_1_m9c083fdcf156b097,
                     this.getGenDepth()
                  );
               case SOUTH:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9c083fdcf156b097,
                     arg1_m9c083fdcf156b097,
                     arg2_m9c083fdcf156b097,
                     this.boundingBox.minX() + arg3_m9c083fdcf156b097,
                     this.boundingBox.minY() + arg4_m9c083fdcf156b097,
                     this.boundingBox.maxZ() + 1,
                     local6_1_m9c083fdcf156b097,
                     this.getGenDepth()
                  );
               case WEST:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9c083fdcf156b097,
                     arg1_m9c083fdcf156b097,
                     arg2_m9c083fdcf156b097,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY() + arg4_m9c083fdcf156b097,
                     this.boundingBox.minZ() + arg3_m9c083fdcf156b097,
                     local6_1_m9c083fdcf156b097,
                     this.getGenDepth()
                  );
               case EAST:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m9c083fdcf156b097,
                     arg1_m9c083fdcf156b097,
                     arg2_m9c083fdcf156b097,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY() + arg4_m9c083fdcf156b097,
                     this.boundingBox.minZ() + arg3_m9c083fdcf156b097,
                     local6_1_m9c083fdcf156b097,
                     this.getGenDepth()
                  );
            }
         }

         return null;
      }

      @Nullable
      protected StructurePiece generateSmallDoorChildLeft(
         StrongholdPieces.StartPiece arg0_m013907afff22712f,
         StructurePieceAccessor arg1_m013907afff22712f,
         RandomSource arg2_m013907afff22712f,
         int arg3_m013907afff22712f,
         int arg4_m013907afff22712f
      ) {
         Direction local6_1_m013907afff22712f = this.getOrientation();
         if (local6_1_m013907afff22712f != null) {
            switch (local6_1_m013907afff22712f) {
               case NORTH:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m013907afff22712f,
                     arg1_m013907afff22712f,
                     arg2_m013907afff22712f,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY() + arg3_m013907afff22712f,
                     this.boundingBox.minZ() + arg4_m013907afff22712f,
                     Direction.WEST,
                     this.getGenDepth()
                  );
               case SOUTH:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m013907afff22712f,
                     arg1_m013907afff22712f,
                     arg2_m013907afff22712f,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY() + arg3_m013907afff22712f,
                     this.boundingBox.minZ() + arg4_m013907afff22712f,
                     Direction.WEST,
                     this.getGenDepth()
                  );
               case WEST:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m013907afff22712f,
                     arg1_m013907afff22712f,
                     arg2_m013907afff22712f,
                     this.boundingBox.minX() + arg4_m013907afff22712f,
                     this.boundingBox.minY() + arg3_m013907afff22712f,
                     this.boundingBox.minZ() - 1,
                     Direction.NORTH,
                     this.getGenDepth()
                  );
               case EAST:
                  return StrongholdPieces.generateAndAddPiece(
                     arg0_m013907afff22712f,
                     arg1_m013907afff22712f,
                     arg2_m013907afff22712f,
                     this.boundingBox.minX() + arg4_m013907afff22712f,
                     this.boundingBox.minY() + arg3_m013907afff22712f,
                     this.boundingBox.minZ() - 1,
                     Direction.NORTH,
                     this.getGenDepth()
                  );
            }
         }

         return null;
      }

      protected StrongholdPiece(StructurePieceType arg0_m0affada04dda9d46, int arg1_m0affada04dda9d46, BoundingBox arg2_m0affada04dda9d46) {
         super(arg0_m0affada04dda9d46, arg1_m0affada04dda9d46, arg2_m0affada04dda9d46);
      }

      protected static boolean isOkBox(BoundingBox arg0_m07a3ee2c755316d7) {
         return arg0_m07a3ee2c755316d7 != null && arg0_m07a3ee2c755316d7.minY() > 10;
      }

      protected enum SmallDoorType {
         OPENING,
         WOOD_DOOR,
         GRATES,
         IRON_DOOR;
      }
   }

   public abstract static class Turn extends StrongholdPieces.StrongholdPiece {
      protected static final int WIDTH = 5;
      protected static final int HEIGHT = 5;
      protected static final int DEPTH = 5;

      protected Turn(StructurePieceType arg0_m92e2eb09ece60d93, int arg1_m92e2eb09ece60d93, BoundingBox arg2_m92e2eb09ece60d93) {
         super(arg0_m92e2eb09ece60d93, arg1_m92e2eb09ece60d93, arg2_m92e2eb09ece60d93);
      }

      public Turn(StructurePieceType arg0_mf9a69cc5a6d54130, CompoundTag arg1_mf9a69cc5a6d54130) {
         super(arg0_mf9a69cc5a6d54130, arg1_mf9a69cc5a6d54130);
      }
   }
}
