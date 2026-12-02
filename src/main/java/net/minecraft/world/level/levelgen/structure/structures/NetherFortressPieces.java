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
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class NetherFortressPieces {
   private static final int MAX_DEPTH = 30;
   private static final int LOWEST_Y_POSITION = 10;
   public static final int MAGIC_START_Y = 64;
   static final NetherFortressPieces.PieceWeight[] BRIDGE_PIECE_WEIGHTS = new NetherFortressPieces.PieceWeight[]{
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.BridgeStraight.class, 30, 0, true),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.BridgeCrossing.class, 10, 4),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.RoomCrossing.class, 10, 4),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.StairsRoom.class, 10, 3),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.MonsterThrone.class, 5, 2),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleEntrance.class, 5, 1)
   };
   static final NetherFortressPieces.PieceWeight[] CASTLE_PIECE_WEIGHTS = new NetherFortressPieces.PieceWeight[]{
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleSmallCorridorPiece.class, 25, 0, true),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleSmallCorridorCrossingPiece.class, 15, 5),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleSmallCorridorRightTurnPiece.class, 5, 10),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleSmallCorridorLeftTurnPiece.class, 5, 10),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleCorridorStairsPiece.class, 10, 3, true),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleCorridorTBalconyPiece.class, 7, 2),
      new NetherFortressPieces.PieceWeight(NetherFortressPieces.CastleStalkRoom.class, 5, 2)
   };

   static NetherFortressPieces.NetherBridgePiece findAndCreateBridgePieceFactory(
      NetherFortressPieces.PieceWeight arg0_mb2a08e6a53319046,
      StructurePieceAccessor arg1_mb2a08e6a53319046,
      RandomSource arg2_mb2a08e6a53319046,
      int arg3_mb2a08e6a53319046,
      int arg4_mb2a08e6a53319046,
      int arg5_mb2a08e6a53319046,
      Direction arg6_mb2a08e6a53319046,
      int arg7_mb2a08e6a53319046
   ) {
      Class<? extends NetherFortressPieces.NetherBridgePiece> local8_1_mb2a08e6a53319046 = arg0_mb2a08e6a53319046.pieceClass;
      NetherFortressPieces.NetherBridgePiece local9_2_mb2a08e6a53319046 = null;
      if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.BridgeStraight.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.BridgeStraight.createPiece(
            arg1_mb2a08e6a53319046,
            arg2_mb2a08e6a53319046,
            arg3_mb2a08e6a53319046,
            arg4_mb2a08e6a53319046,
            arg5_mb2a08e6a53319046,
            arg6_mb2a08e6a53319046,
            arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.BridgeCrossing.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.BridgeCrossing.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.RoomCrossing.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.RoomCrossing.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.StairsRoom.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.StairsRoom.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg7_mb2a08e6a53319046, arg6_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.MonsterThrone.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.MonsterThrone.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg7_mb2a08e6a53319046, arg6_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleEntrance.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleEntrance.createPiece(
            arg1_mb2a08e6a53319046,
            arg2_mb2a08e6a53319046,
            arg3_mb2a08e6a53319046,
            arg4_mb2a08e6a53319046,
            arg5_mb2a08e6a53319046,
            arg6_mb2a08e6a53319046,
            arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleSmallCorridorPiece.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleSmallCorridorPiece.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleSmallCorridorRightTurnPiece.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleSmallCorridorRightTurnPiece.createPiece(
            arg1_mb2a08e6a53319046,
            arg2_mb2a08e6a53319046,
            arg3_mb2a08e6a53319046,
            arg4_mb2a08e6a53319046,
            arg5_mb2a08e6a53319046,
            arg6_mb2a08e6a53319046,
            arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleSmallCorridorLeftTurnPiece.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleSmallCorridorLeftTurnPiece.createPiece(
            arg1_mb2a08e6a53319046,
            arg2_mb2a08e6a53319046,
            arg3_mb2a08e6a53319046,
            arg4_mb2a08e6a53319046,
            arg5_mb2a08e6a53319046,
            arg6_mb2a08e6a53319046,
            arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleCorridorStairsPiece.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleCorridorStairsPiece.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleCorridorTBalconyPiece.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleCorridorTBalconyPiece.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleSmallCorridorCrossingPiece.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleSmallCorridorCrossingPiece.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      } else if (local8_1_mb2a08e6a53319046 == NetherFortressPieces.CastleStalkRoom.class) {
         local9_2_mb2a08e6a53319046 = NetherFortressPieces.CastleStalkRoom.createPiece(
            arg1_mb2a08e6a53319046, arg3_mb2a08e6a53319046, arg4_mb2a08e6a53319046, arg5_mb2a08e6a53319046, arg6_mb2a08e6a53319046, arg7_mb2a08e6a53319046
         );
      }

      return local9_2_mb2a08e6a53319046;
   }

   public static class BridgeCrossing extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 19;
      private static final int HEIGHT = 10;
      private static final int DEPTH = 19;

      protected BridgeCrossing(StructurePieceType arg0_me1cd2f1a100b6d1f, CompoundTag arg1_me1cd2f1a100b6d1f) {
         super(arg0_me1cd2f1a100b6d1f, arg1_me1cd2f1a100b6d1f);
      }

      public BridgeCrossing(CompoundTag arg0_md7328ef5b6a574ee) {
         this(StructurePieceType.NETHER_FORTRESS_BRIDGE_CROSSING, arg0_md7328ef5b6a574ee);
      }

      protected BridgeCrossing(int arg0_m2842fef09d445828, int arg1_m2842fef09d445828, Direction arg2_m2842fef09d445828) {
         super(
            StructurePieceType.NETHER_FORTRESS_BRIDGE_CROSSING,
            0,
            StructurePiece.makeBoundingBox(arg0_m2842fef09d445828, 64, arg1_m2842fef09d445828, arg2_m2842fef09d445828, 19, 10, 19)
         );
         this.setOrientation(arg2_m2842fef09d445828);
      }

      public static NetherFortressPieces.BridgeCrossing createPiece(
         StructurePieceAccessor arg0_m700f2a8ef74242b5,
         int arg1_m700f2a8ef74242b5,
         int arg2_m700f2a8ef74242b5,
         int arg3_m700f2a8ef74242b5,
         Direction arg4_m700f2a8ef74242b5,
         int arg5_m700f2a8ef74242b5
      ) {
         BoundingBox local6_1_m700f2a8ef74242b5 = BoundingBox.orientBox(
            arg1_m700f2a8ef74242b5, arg2_m700f2a8ef74242b5, arg3_m700f2a8ef74242b5, -8, -3, 0, 19, 10, 19, arg4_m700f2a8ef74242b5
         );
         return isOkBox(local6_1_m700f2a8ef74242b5) && arg0_m700f2a8ef74242b5.findCollisionPiece(local6_1_m700f2a8ef74242b5) == null
            ? new NetherFortressPieces.BridgeCrossing(arg5_m700f2a8ef74242b5, local6_1_m700f2a8ef74242b5, arg4_m700f2a8ef74242b5)
            : null;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mf99e7efb0ce024cc,
         StructureManager arg1_mf99e7efb0ce024cc,
         ChunkGenerator arg2_mf99e7efb0ce024cc,
         RandomSource arg3_mf99e7efb0ce024cc,
         BoundingBox arg4_mf99e7efb0ce024cc,
         ChunkPos arg5_mf99e7efb0ce024cc,
         BlockPos arg6_mf99e7efb0ce024cc
      ) {
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            3,
            0,
            11,
            4,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            0,
            3,
            7,
            18,
            4,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc, arg4_mf99e7efb0ce024cc, 8, 5, 0, 10, 7, 18, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc, arg4_mf99e7efb0ce024cc, 0, 5, 8, 18, 7, 10, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            5,
            0,
            7,
            5,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            5,
            11,
            7,
            5,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            11,
            5,
            0,
            11,
            5,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            11,
            5,
            11,
            11,
            5,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            0,
            5,
            7,
            7,
            5,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            11,
            5,
            7,
            18,
            5,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            0,
            5,
            11,
            7,
            5,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            11,
            5,
            11,
            18,
            5,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            2,
            0,
            11,
            2,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            2,
            13,
            11,
            2,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            0,
            0,
            11,
            1,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            7,
            0,
            15,
            11,
            1,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local8_1_mf99e7efb0ce024cc = 7; local8_1_mf99e7efb0ce024cc <= 11; local8_1_mf99e7efb0ce024cc++) {
            for (int local9_2_mf99e7efb0ce024cc = 0; local9_2_mf99e7efb0ce024cc <= 2; local9_2_mf99e7efb0ce024cc++) {
               this.fillColumnDown(
                  arg0_mf99e7efb0ce024cc,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local8_1_mf99e7efb0ce024cc,
                  -1,
                  local9_2_mf99e7efb0ce024cc,
                  arg4_mf99e7efb0ce024cc
               );
               this.fillColumnDown(
                  arg0_mf99e7efb0ce024cc,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local8_1_mf99e7efb0ce024cc,
                  -1,
                  18 - local9_2_mf99e7efb0ce024cc,
                  arg4_mf99e7efb0ce024cc
               );
            }
         }

         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            0,
            2,
            7,
            5,
            2,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            13,
            2,
            7,
            18,
            2,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            0,
            0,
            7,
            3,
            1,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mf99e7efb0ce024cc,
            arg4_mf99e7efb0ce024cc,
            15,
            0,
            7,
            18,
            1,
            11,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local8_5_mf99e7efb0ce024cc = 0; local8_5_mf99e7efb0ce024cc <= 2; local8_5_mf99e7efb0ce024cc++) {
            for (int local9_6_mf99e7efb0ce024cc = 7; local9_6_mf99e7efb0ce024cc <= 11; local9_6_mf99e7efb0ce024cc++) {
               this.fillColumnDown(
                  arg0_mf99e7efb0ce024cc,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local8_5_mf99e7efb0ce024cc,
                  -1,
                  local9_6_mf99e7efb0ce024cc,
                  arg4_mf99e7efb0ce024cc
               );
               this.fillColumnDown(
                  arg0_mf99e7efb0ce024cc,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  18 - local8_5_mf99e7efb0ce024cc,
                  -1,
                  local9_6_mf99e7efb0ce024cc,
                  arg4_mf99e7efb0ce024cc
               );
            }
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_mb183fb068220e475, StructurePieceAccessor arg1_mb183fb068220e475, RandomSource arg2_mb183fb068220e475) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_mb183fb068220e475, arg1_mb183fb068220e475, arg2_mb183fb068220e475, 8, 3, false);
         this.generateChildLeft((NetherFortressPieces.StartPiece)arg0_mb183fb068220e475, arg1_mb183fb068220e475, arg2_mb183fb068220e475, 3, 8, false);
         this.generateChildRight((NetherFortressPieces.StartPiece)arg0_mb183fb068220e475, arg1_mb183fb068220e475, arg2_mb183fb068220e475, 3, 8, false);
      }

      public BridgeCrossing(int arg0_m2815997aa73f7cf2, BoundingBox arg1_m2815997aa73f7cf2, Direction arg2_m2815997aa73f7cf2) {
         super(StructurePieceType.NETHER_FORTRESS_BRIDGE_CROSSING, arg0_m2815997aa73f7cf2, arg1_m2815997aa73f7cf2);
         this.setOrientation(arg2_m2815997aa73f7cf2);
      }
   }

   public static class BridgeEndFiller extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 10;
      private static final int DEPTH = 8;
      private final int selfSeed;

      public static NetherFortressPieces.BridgeEndFiller createPiece(
         StructurePieceAccessor arg0_mc2bc95ce38fcf003,
         RandomSource arg1_mc2bc95ce38fcf003,
         int arg2_mc2bc95ce38fcf003,
         int arg3_mc2bc95ce38fcf003,
         int arg4_mc2bc95ce38fcf003,
         Direction arg5_mc2bc95ce38fcf003,
         int arg6_mc2bc95ce38fcf003
      ) {
         BoundingBox local7_1_mc2bc95ce38fcf003 = BoundingBox.orientBox(
            arg2_mc2bc95ce38fcf003, arg3_mc2bc95ce38fcf003, arg4_mc2bc95ce38fcf003, -1, -3, 0, 5, 10, 8, arg5_mc2bc95ce38fcf003
         );
         return isOkBox(local7_1_mc2bc95ce38fcf003) && arg0_mc2bc95ce38fcf003.findCollisionPiece(local7_1_mc2bc95ce38fcf003) == null
            ? new NetherFortressPieces.BridgeEndFiller(arg6_mc2bc95ce38fcf003, arg1_mc2bc95ce38fcf003, local7_1_mc2bc95ce38fcf003, arg5_mc2bc95ce38fcf003)
            : null;
      }

      public BridgeEndFiller(
         int arg0_mc90acc9bd13e2144, RandomSource arg1_mc90acc9bd13e2144, BoundingBox arg2_mc90acc9bd13e2144, Direction arg3_mc90acc9bd13e2144
      ) {
         super(StructurePieceType.NETHER_FORTRESS_BRIDGE_END_FILLER, arg0_mc90acc9bd13e2144, arg2_mc90acc9bd13e2144);
         this.setOrientation(arg3_mc90acc9bd13e2144);
         this.selfSeed = arg1_mc90acc9bd13e2144.nextInt();
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m083bdd291333f325, CompoundTag arg1_m083bdd291333f325) {
         super.addAdditionalSaveData(arg0_m083bdd291333f325, arg1_m083bdd291333f325);
         arg1_m083bdd291333f325.putInt("Seed", this.selfSeed);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m09c44ecc3fce5149,
         StructureManager arg1_m09c44ecc3fce5149,
         ChunkGenerator arg2_m09c44ecc3fce5149,
         RandomSource arg3_m09c44ecc3fce5149,
         BoundingBox arg4_m09c44ecc3fce5149,
         ChunkPos arg5_m09c44ecc3fce5149,
         BlockPos arg6_m09c44ecc3fce5149
      ) {
         RandomSource local8_1_m09c44ecc3fce5149 = RandomSource.create(this.selfSeed);

         for (int local9_2_m09c44ecc3fce5149 = 0; local9_2_m09c44ecc3fce5149 <= 4; local9_2_m09c44ecc3fce5149++) {
            for (int local10_3_m09c44ecc3fce5149 = 3; local10_3_m09c44ecc3fce5149 <= 4; local10_3_m09c44ecc3fce5149++) {
               int local11_4_m09c44ecc3fce5149 = local8_1_m09c44ecc3fce5149.nextInt(8);
               this.generateBox(
                  arg0_m09c44ecc3fce5149,
                  arg4_m09c44ecc3fce5149,
                  local9_2_m09c44ecc3fce5149,
                  local10_3_m09c44ecc3fce5149,
                  0,
                  local9_2_m09c44ecc3fce5149,
                  local10_3_m09c44ecc3fce5149,
                  local11_4_m09c44ecc3fce5149,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  false
               );
            }
         }

         int local9_8_m09c44ecc3fce5149 = local8_1_m09c44ecc3fce5149.nextInt(8);
         this.generateBox(
            arg0_m09c44ecc3fce5149,
            arg4_m09c44ecc3fce5149,
            0,
            5,
            0,
            0,
            5,
            local9_8_m09c44ecc3fce5149,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         local9_8_m09c44ecc3fce5149 = local8_1_m09c44ecc3fce5149.nextInt(8);
         this.generateBox(
            arg0_m09c44ecc3fce5149,
            arg4_m09c44ecc3fce5149,
            4,
            5,
            0,
            4,
            5,
            local9_8_m09c44ecc3fce5149,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local10_9_m09c44ecc3fce5149 = 0; local10_9_m09c44ecc3fce5149 <= 4; local10_9_m09c44ecc3fce5149++) {
            int local11_10_m09c44ecc3fce5149 = local8_1_m09c44ecc3fce5149.nextInt(5);
            this.generateBox(
               arg0_m09c44ecc3fce5149,
               arg4_m09c44ecc3fce5149,
               local10_9_m09c44ecc3fce5149,
               2,
               0,
               local10_9_m09c44ecc3fce5149,
               2,
               local11_10_m09c44ecc3fce5149,
               Blocks.NETHER_BRICKS.defaultBlockState(),
               Blocks.NETHER_BRICKS.defaultBlockState(),
               false
            );
         }

         for (int local10_13_m09c44ecc3fce5149 = 0; local10_13_m09c44ecc3fce5149 <= 4; local10_13_m09c44ecc3fce5149++) {
            for (int local11_14_m09c44ecc3fce5149 = 0; local11_14_m09c44ecc3fce5149 <= 1; local11_14_m09c44ecc3fce5149++) {
               int local12_15_m09c44ecc3fce5149 = local8_1_m09c44ecc3fce5149.nextInt(3);
               this.generateBox(
                  arg0_m09c44ecc3fce5149,
                  arg4_m09c44ecc3fce5149,
                  local10_13_m09c44ecc3fce5149,
                  local11_14_m09c44ecc3fce5149,
                  0,
                  local10_13_m09c44ecc3fce5149,
                  local11_14_m09c44ecc3fce5149,
                  local12_15_m09c44ecc3fce5149,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  false
               );
            }
         }
      }

      public BridgeEndFiller(CompoundTag arg0_mf71198109dd5b293) {
         super(StructurePieceType.NETHER_FORTRESS_BRIDGE_END_FILLER, arg0_mf71198109dd5b293);
         this.selfSeed = arg0_mf71198109dd5b293.getInt("Seed");
      }
   }

   public static class BridgeStraight extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 10;
      private static final int DEPTH = 19;

      public BridgeStraight(CompoundTag arg0_meb11ea5be3ad5f7d) {
         super(StructurePieceType.NETHER_FORTRESS_BRIDGE_STRAIGHT, arg0_meb11ea5be3ad5f7d);
      }

      @Override
      public void addChildren(StructurePiece arg0_md13e323a8c75b8d5, StructurePieceAccessor arg1_md13e323a8c75b8d5, RandomSource arg2_md13e323a8c75b8d5) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_md13e323a8c75b8d5, arg1_md13e323a8c75b8d5, arg2_md13e323a8c75b8d5, 1, 3, false);
      }

      public static NetherFortressPieces.BridgeStraight createPiece(
         StructurePieceAccessor arg0_m1dc351ad97a5c057,
         RandomSource arg1_m1dc351ad97a5c057,
         int arg2_m1dc351ad97a5c057,
         int arg3_m1dc351ad97a5c057,
         int arg4_m1dc351ad97a5c057,
         Direction arg5_m1dc351ad97a5c057,
         int arg6_m1dc351ad97a5c057
      ) {
         BoundingBox local7_1_m1dc351ad97a5c057 = BoundingBox.orientBox(
            arg2_m1dc351ad97a5c057, arg3_m1dc351ad97a5c057, arg4_m1dc351ad97a5c057, -1, -3, 0, 5, 10, 19, arg5_m1dc351ad97a5c057
         );
         return isOkBox(local7_1_m1dc351ad97a5c057) && arg0_m1dc351ad97a5c057.findCollisionPiece(local7_1_m1dc351ad97a5c057) == null
            ? new NetherFortressPieces.BridgeStraight(arg6_m1dc351ad97a5c057, arg1_m1dc351ad97a5c057, local7_1_m1dc351ad97a5c057, arg5_m1dc351ad97a5c057)
            : null;
      }

      public BridgeStraight(
         int arg0_mf4906b293c745f23, RandomSource arg1_mf4906b293c745f23, BoundingBox arg2_mf4906b293c745f23, Direction arg3_mf4906b293c745f23
      ) {
         super(StructurePieceType.NETHER_FORTRESS_BRIDGE_STRAIGHT, arg0_mf4906b293c745f23, arg2_mf4906b293c745f23);
         this.setOrientation(arg3_mf4906b293c745f23);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mc149e909e6fbb976,
         StructureManager arg1_mc149e909e6fbb976,
         ChunkGenerator arg2_mc149e909e6fbb976,
         RandomSource arg3_mc149e909e6fbb976,
         BoundingBox arg4_mc149e909e6fbb976,
         ChunkPos arg5_mc149e909e6fbb976,
         BlockPos arg6_mc149e909e6fbb976
      ) {
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            0,
            3,
            0,
            4,
            4,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 1, 5, 0, 3, 7, 18, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            0,
            5,
            0,
            0,
            5,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            4,
            5,
            0,
            4,
            5,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            0,
            2,
            0,
            4,
            2,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            0,
            2,
            13,
            4,
            2,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            0,
            0,
            0,
            4,
            1,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc149e909e6fbb976,
            arg4_mc149e909e6fbb976,
            0,
            0,
            15,
            4,
            1,
            18,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local8_1_mc149e909e6fbb976 = 0; local8_1_mc149e909e6fbb976 <= 4; local8_1_mc149e909e6fbb976++) {
            for (int local9_2_mc149e909e6fbb976 = 0; local9_2_mc149e909e6fbb976 <= 2; local9_2_mc149e909e6fbb976++) {
               this.fillColumnDown(
                  arg0_mc149e909e6fbb976,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local8_1_mc149e909e6fbb976,
                  -1,
                  local9_2_mc149e909e6fbb976,
                  arg4_mc149e909e6fbb976
               );
               this.fillColumnDown(
                  arg0_mc149e909e6fbb976,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local8_1_mc149e909e6fbb976,
                  -1,
                  18 - local9_2_mc149e909e6fbb976,
                  arg4_mc149e909e6fbb976
               );
            }
         }

         BlockState local8_5_mc149e909e6fbb976 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         BlockState local9_6_mc149e909e6fbb976 = local8_5_mc149e909e6fbb976.setValue(FenceBlock.EAST, true);
         BlockState local10_7_mc149e909e6fbb976 = local8_5_mc149e909e6fbb976.setValue(FenceBlock.WEST, true);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 0, 1, 1, 0, 4, 1, local9_6_mc149e909e6fbb976, local9_6_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 0, 3, 4, 0, 4, 4, local9_6_mc149e909e6fbb976, local9_6_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 0, 3, 14, 0, 4, 14, local9_6_mc149e909e6fbb976, local9_6_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 0, 1, 17, 0, 4, 17, local9_6_mc149e909e6fbb976, local9_6_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 4, 1, 1, 4, 4, 1, local10_7_mc149e909e6fbb976, local10_7_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 4, 3, 4, 4, 4, 4, local10_7_mc149e909e6fbb976, local10_7_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 4, 3, 14, 4, 4, 14, local10_7_mc149e909e6fbb976, local10_7_mc149e909e6fbb976, false);
         this.generateBox(arg0_mc149e909e6fbb976, arg4_mc149e909e6fbb976, 4, 1, 17, 4, 4, 17, local10_7_mc149e909e6fbb976, local10_7_mc149e909e6fbb976, false);
      }
   }

   public static class CastleCorridorStairsPiece extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 14;
      private static final int DEPTH = 10;

      public static NetherFortressPieces.CastleCorridorStairsPiece createPiece(
         StructurePieceAccessor arg0_m588801ac8d60faf9,
         int arg1_m588801ac8d60faf9,
         int arg2_m588801ac8d60faf9,
         int arg3_m588801ac8d60faf9,
         Direction arg4_m588801ac8d60faf9,
         int arg5_m588801ac8d60faf9
      ) {
         BoundingBox local6_1_m588801ac8d60faf9 = BoundingBox.orientBox(
            arg1_m588801ac8d60faf9, arg2_m588801ac8d60faf9, arg3_m588801ac8d60faf9, -1, -7, 0, 5, 14, 10, arg4_m588801ac8d60faf9
         );
         return isOkBox(local6_1_m588801ac8d60faf9) && arg0_m588801ac8d60faf9.findCollisionPiece(local6_1_m588801ac8d60faf9) == null
            ? new NetherFortressPieces.CastleCorridorStairsPiece(arg5_m588801ac8d60faf9, local6_1_m588801ac8d60faf9, arg4_m588801ac8d60faf9)
            : null;
      }

      public CastleCorridorStairsPiece(CompoundTag arg0_m70463ef76de770aa) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_STAIRS, arg0_m70463ef76de770aa);
      }

      @Override
      public void addChildren(StructurePiece arg0_m21101515d9da9886, StructurePieceAccessor arg1_m21101515d9da9886, RandomSource arg2_m21101515d9da9886) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_m21101515d9da9886, arg1_m21101515d9da9886, arg2_m21101515d9da9886, 1, 0, true);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m0d54f42b7bbe445a,
         StructureManager arg1_m0d54f42b7bbe445a,
         ChunkGenerator arg2_m0d54f42b7bbe445a,
         RandomSource arg3_m0d54f42b7bbe445a,
         BoundingBox arg4_m0d54f42b7bbe445a,
         ChunkPos arg5_m0d54f42b7bbe445a,
         BlockPos arg6_m0d54f42b7bbe445a
      ) {
         BlockState local8_1_m0d54f42b7bbe445a = Blocks.NETHER_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
         BlockState local9_2_m0d54f42b7bbe445a = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);

         for (int local10_3_m0d54f42b7bbe445a = 0; local10_3_m0d54f42b7bbe445a <= 9; local10_3_m0d54f42b7bbe445a++) {
            int local11_4_m0d54f42b7bbe445a = Math.max(1, 7 - local10_3_m0d54f42b7bbe445a);
            int local12_5_m0d54f42b7bbe445a = Math.min(Math.max(local11_4_m0d54f42b7bbe445a + 5, 14 - local10_3_m0d54f42b7bbe445a), 13);
            int local13_6_m0d54f42b7bbe445a = local10_3_m0d54f42b7bbe445a;
            this.generateBox(
               arg0_m0d54f42b7bbe445a,
               arg4_m0d54f42b7bbe445a,
               0,
               0,
               local10_3_m0d54f42b7bbe445a,
               4,
               local11_4_m0d54f42b7bbe445a,
               local10_3_m0d54f42b7bbe445a,
               Blocks.NETHER_BRICKS.defaultBlockState(),
               Blocks.NETHER_BRICKS.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m0d54f42b7bbe445a,
               arg4_m0d54f42b7bbe445a,
               1,
               local11_4_m0d54f42b7bbe445a + 1,
               local10_3_m0d54f42b7bbe445a,
               3,
               local12_5_m0d54f42b7bbe445a - 1,
               local10_3_m0d54f42b7bbe445a,
               Blocks.AIR.defaultBlockState(),
               Blocks.AIR.defaultBlockState(),
               false
            );
            if (local10_3_m0d54f42b7bbe445a <= 6) {
               this.placeBlock(
                  arg0_m0d54f42b7bbe445a, local8_1_m0d54f42b7bbe445a, 1, local11_4_m0d54f42b7bbe445a + 1, local10_3_m0d54f42b7bbe445a, arg4_m0d54f42b7bbe445a
               );
               this.placeBlock(
                  arg0_m0d54f42b7bbe445a, local8_1_m0d54f42b7bbe445a, 2, local11_4_m0d54f42b7bbe445a + 1, local10_3_m0d54f42b7bbe445a, arg4_m0d54f42b7bbe445a
               );
               this.placeBlock(
                  arg0_m0d54f42b7bbe445a, local8_1_m0d54f42b7bbe445a, 3, local11_4_m0d54f42b7bbe445a + 1, local10_3_m0d54f42b7bbe445a, arg4_m0d54f42b7bbe445a
               );
            }

            this.generateBox(
               arg0_m0d54f42b7bbe445a,
               arg4_m0d54f42b7bbe445a,
               0,
               local12_5_m0d54f42b7bbe445a,
               local10_3_m0d54f42b7bbe445a,
               4,
               local12_5_m0d54f42b7bbe445a,
               local10_3_m0d54f42b7bbe445a,
               Blocks.NETHER_BRICKS.defaultBlockState(),
               Blocks.NETHER_BRICKS.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m0d54f42b7bbe445a,
               arg4_m0d54f42b7bbe445a,
               0,
               local11_4_m0d54f42b7bbe445a + 1,
               local10_3_m0d54f42b7bbe445a,
               0,
               local12_5_m0d54f42b7bbe445a - 1,
               local10_3_m0d54f42b7bbe445a,
               Blocks.NETHER_BRICKS.defaultBlockState(),
               Blocks.NETHER_BRICKS.defaultBlockState(),
               false
            );
            this.generateBox(
               arg0_m0d54f42b7bbe445a,
               arg4_m0d54f42b7bbe445a,
               4,
               local11_4_m0d54f42b7bbe445a + 1,
               local10_3_m0d54f42b7bbe445a,
               4,
               local12_5_m0d54f42b7bbe445a - 1,
               local10_3_m0d54f42b7bbe445a,
               Blocks.NETHER_BRICKS.defaultBlockState(),
               Blocks.NETHER_BRICKS.defaultBlockState(),
               false
            );
            if ((local10_3_m0d54f42b7bbe445a & 1) == 0) {
               this.generateBox(
                  arg0_m0d54f42b7bbe445a,
                  arg4_m0d54f42b7bbe445a,
                  0,
                  local11_4_m0d54f42b7bbe445a + 2,
                  local10_3_m0d54f42b7bbe445a,
                  0,
                  local11_4_m0d54f42b7bbe445a + 3,
                  local10_3_m0d54f42b7bbe445a,
                  local9_2_m0d54f42b7bbe445a,
                  local9_2_m0d54f42b7bbe445a,
                  false
               );
               this.generateBox(
                  arg0_m0d54f42b7bbe445a,
                  arg4_m0d54f42b7bbe445a,
                  4,
                  local11_4_m0d54f42b7bbe445a + 2,
                  local10_3_m0d54f42b7bbe445a,
                  4,
                  local11_4_m0d54f42b7bbe445a + 3,
                  local10_3_m0d54f42b7bbe445a,
                  local9_2_m0d54f42b7bbe445a,
                  local9_2_m0d54f42b7bbe445a,
                  false
               );
            }

            for (int local14_9_m0d54f42b7bbe445a = 0; local14_9_m0d54f42b7bbe445a <= 4; local14_9_m0d54f42b7bbe445a++) {
               this.fillColumnDown(
                  arg0_m0d54f42b7bbe445a,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local14_9_m0d54f42b7bbe445a,
                  -1,
                  local13_6_m0d54f42b7bbe445a,
                  arg4_m0d54f42b7bbe445a
               );
            }
         }
      }

      public CastleCorridorStairsPiece(int arg0_m159e9dfd53079779, BoundingBox arg1_m159e9dfd53079779, Direction arg2_m159e9dfd53079779) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_STAIRS, arg0_m159e9dfd53079779, arg1_m159e9dfd53079779);
         this.setOrientation(arg2_m159e9dfd53079779);
      }
   }

   public static class CastleCorridorTBalconyPiece extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 9;
      private static final int HEIGHT = 7;
      private static final int DEPTH = 9;

      public CastleCorridorTBalconyPiece(CompoundTag arg0_m436f7b56d7e3d633) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_T_BALCONY, arg0_m436f7b56d7e3d633);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m8e2f05db77999271,
         StructureManager arg1_m8e2f05db77999271,
         ChunkGenerator arg2_m8e2f05db77999271,
         RandomSource arg3_m8e2f05db77999271,
         BoundingBox arg4_m8e2f05db77999271,
         ChunkPos arg5_m8e2f05db77999271,
         BlockPos arg6_m8e2f05db77999271
      ) {
         BlockState local8_1_m8e2f05db77999271 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         BlockState local9_2_m8e2f05db77999271 = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            0,
            0,
            0,
            8,
            1,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 0, 2, 0, 8, 5, 8, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            0,
            6,
            0,
            8,
            6,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            0,
            2,
            0,
            2,
            5,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            6,
            2,
            0,
            8,
            5,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 1, 3, 0, 1, 4, 0, local9_2_m8e2f05db77999271, local9_2_m8e2f05db77999271, false);
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 7, 3, 0, 7, 4, 0, local9_2_m8e2f05db77999271, local9_2_m8e2f05db77999271, false);
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            0,
            2,
            4,
            8,
            2,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 1, 1, 4, 2, 2, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 6, 1, 4, 7, 2, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 1, 3, 8, 7, 3, 8, local9_2_m8e2f05db77999271, local9_2_m8e2f05db77999271, false);
         this.placeBlock(
            arg0_m8e2f05db77999271,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true).setValue(FenceBlock.SOUTH, true),
            0,
            3,
            8,
            arg4_m8e2f05db77999271
         );
         this.placeBlock(
            arg0_m8e2f05db77999271,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.SOUTH, true),
            8,
            3,
            8,
            arg4_m8e2f05db77999271
         );
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 0, 3, 6, 0, 3, 7, local8_1_m8e2f05db77999271, local8_1_m8e2f05db77999271, false);
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 8, 3, 6, 8, 3, 7, local8_1_m8e2f05db77999271, local8_1_m8e2f05db77999271, false);
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            0,
            3,
            4,
            0,
            5,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            8,
            3,
            4,
            8,
            5,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            1,
            3,
            5,
            2,
            5,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8e2f05db77999271,
            arg4_m8e2f05db77999271,
            6,
            3,
            5,
            7,
            5,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 1, 4, 5, 1, 5, 5, local9_2_m8e2f05db77999271, local9_2_m8e2f05db77999271, false);
         this.generateBox(arg0_m8e2f05db77999271, arg4_m8e2f05db77999271, 7, 4, 5, 7, 5, 5, local9_2_m8e2f05db77999271, local9_2_m8e2f05db77999271, false);

         for (int local10_3_m8e2f05db77999271 = 0; local10_3_m8e2f05db77999271 <= 5; local10_3_m8e2f05db77999271++) {
            for (int local11_4_m8e2f05db77999271 = 0; local11_4_m8e2f05db77999271 <= 8; local11_4_m8e2f05db77999271++) {
               this.fillColumnDown(
                  arg0_m8e2f05db77999271,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local11_4_m8e2f05db77999271,
                  -1,
                  local10_3_m8e2f05db77999271,
                  arg4_m8e2f05db77999271
               );
            }
         }
      }

      public CastleCorridorTBalconyPiece(int arg0_m2e94b7316457d3f5, BoundingBox arg1_m2e94b7316457d3f5, Direction arg2_m2e94b7316457d3f5) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_T_BALCONY, arg0_m2e94b7316457d3f5, arg1_m2e94b7316457d3f5);
         this.setOrientation(arg2_m2e94b7316457d3f5);
      }

      @Override
      public void addChildren(StructurePiece arg0_m84692a64a1d32397, StructurePieceAccessor arg1_m84692a64a1d32397, RandomSource arg2_m84692a64a1d32397) {
         int local4_1_m84692a64a1d32397 = 1;
         Direction local5_2_m84692a64a1d32397 = this.getOrientation();
         if (local5_2_m84692a64a1d32397 == Direction.WEST || local5_2_m84692a64a1d32397 == Direction.NORTH) {
            local4_1_m84692a64a1d32397 = 5;
         }

         this.generateChildLeft(
            (NetherFortressPieces.StartPiece)arg0_m84692a64a1d32397,
            arg1_m84692a64a1d32397,
            arg2_m84692a64a1d32397,
            0,
            local4_1_m84692a64a1d32397,
            arg2_m84692a64a1d32397.nextInt(8) > 0
         );
         this.generateChildRight(
            (NetherFortressPieces.StartPiece)arg0_m84692a64a1d32397,
            arg1_m84692a64a1d32397,
            arg2_m84692a64a1d32397,
            0,
            local4_1_m84692a64a1d32397,
            arg2_m84692a64a1d32397.nextInt(8) > 0
         );
      }

      public static NetherFortressPieces.CastleCorridorTBalconyPiece createPiece(
         StructurePieceAccessor arg0_me6197adb5af2dabe,
         int arg1_me6197adb5af2dabe,
         int arg2_me6197adb5af2dabe,
         int arg3_me6197adb5af2dabe,
         Direction arg4_me6197adb5af2dabe,
         int arg5_me6197adb5af2dabe
      ) {
         BoundingBox local6_1_me6197adb5af2dabe = BoundingBox.orientBox(
            arg1_me6197adb5af2dabe, arg2_me6197adb5af2dabe, arg3_me6197adb5af2dabe, -3, 0, 0, 9, 7, 9, arg4_me6197adb5af2dabe
         );
         return isOkBox(local6_1_me6197adb5af2dabe) && arg0_me6197adb5af2dabe.findCollisionPiece(local6_1_me6197adb5af2dabe) == null
            ? new NetherFortressPieces.CastleCorridorTBalconyPiece(arg5_me6197adb5af2dabe, local6_1_me6197adb5af2dabe, arg4_me6197adb5af2dabe)
            : null;
      }
   }

   public static class CastleEntrance extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 13;
      private static final int HEIGHT = 14;
      private static final int DEPTH = 13;

      @Override
      public void addChildren(StructurePiece arg0_m46023a4bb8ba8b7d, StructurePieceAccessor arg1_m46023a4bb8ba8b7d, RandomSource arg2_m46023a4bb8ba8b7d) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_m46023a4bb8ba8b7d, arg1_m46023a4bb8ba8b7d, arg2_m46023a4bb8ba8b7d, 5, 3, true);
      }

      public CastleEntrance(CompoundTag arg0_mdcc669292e7d9e1d) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_ENTRANCE, arg0_mdcc669292e7d9e1d);
      }

      public static NetherFortressPieces.CastleEntrance createPiece(
         StructurePieceAccessor arg0_m9274196528ef82fe,
         RandomSource arg1_m9274196528ef82fe,
         int arg2_m9274196528ef82fe,
         int arg3_m9274196528ef82fe,
         int arg4_m9274196528ef82fe,
         Direction arg5_m9274196528ef82fe,
         int arg6_m9274196528ef82fe
      ) {
         BoundingBox local7_1_m9274196528ef82fe = BoundingBox.orientBox(
            arg2_m9274196528ef82fe, arg3_m9274196528ef82fe, arg4_m9274196528ef82fe, -5, -3, 0, 13, 14, 13, arg5_m9274196528ef82fe
         );
         return isOkBox(local7_1_m9274196528ef82fe) && arg0_m9274196528ef82fe.findCollisionPiece(local7_1_m9274196528ef82fe) == null
            ? new NetherFortressPieces.CastleEntrance(arg6_m9274196528ef82fe, arg1_m9274196528ef82fe, local7_1_m9274196528ef82fe, arg5_m9274196528ef82fe)
            : null;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m7e81bd8f1c0d2577,
         StructureManager arg1_m7e81bd8f1c0d2577,
         ChunkGenerator arg2_m7e81bd8f1c0d2577,
         RandomSource arg3_m7e81bd8f1c0d2577,
         BoundingBox arg4_m7e81bd8f1c0d2577,
         ChunkPos arg5_m7e81bd8f1c0d2577,
         BlockPos arg6_m7e81bd8f1c0d2577
      ) {
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            0,
            3,
            0,
            12,
            4,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577, arg4_m7e81bd8f1c0d2577, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            0,
            5,
            0,
            1,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            11,
            5,
            0,
            12,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            2,
            5,
            11,
            4,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            8,
            5,
            11,
            10,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            5,
            9,
            11,
            7,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            2,
            5,
            0,
            4,
            12,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            8,
            5,
            0,
            10,
            12,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            5,
            9,
            0,
            7,
            12,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            2,
            11,
            2,
            10,
            12,
            10,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            5,
            8,
            0,
            7,
            8,
            0,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState(),
            Blocks.NETHER_BRICK_FENCE.defaultBlockState(),
            false
         );
         BlockState local8_1_m7e81bd8f1c0d2577 = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_m7e81bd8f1c0d2577 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);

         for (int local10_3_m7e81bd8f1c0d2577 = 1; local10_3_m7e81bd8f1c0d2577 <= 11; local10_3_m7e81bd8f1c0d2577 += 2) {
            this.generateBox(
               arg0_m7e81bd8f1c0d2577,
               arg4_m7e81bd8f1c0d2577,
               local10_3_m7e81bd8f1c0d2577,
               10,
               0,
               local10_3_m7e81bd8f1c0d2577,
               11,
               0,
               local8_1_m7e81bd8f1c0d2577,
               local8_1_m7e81bd8f1c0d2577,
               false
            );
            this.generateBox(
               arg0_m7e81bd8f1c0d2577,
               arg4_m7e81bd8f1c0d2577,
               local10_3_m7e81bd8f1c0d2577,
               10,
               12,
               local10_3_m7e81bd8f1c0d2577,
               11,
               12,
               local8_1_m7e81bd8f1c0d2577,
               local8_1_m7e81bd8f1c0d2577,
               false
            );
            this.generateBox(
               arg0_m7e81bd8f1c0d2577,
               arg4_m7e81bd8f1c0d2577,
               0,
               10,
               local10_3_m7e81bd8f1c0d2577,
               0,
               11,
               local10_3_m7e81bd8f1c0d2577,
               local9_2_m7e81bd8f1c0d2577,
               local9_2_m7e81bd8f1c0d2577,
               false
            );
            this.generateBox(
               arg0_m7e81bd8f1c0d2577,
               arg4_m7e81bd8f1c0d2577,
               12,
               10,
               local10_3_m7e81bd8f1c0d2577,
               12,
               11,
               local10_3_m7e81bd8f1c0d2577,
               local9_2_m7e81bd8f1c0d2577,
               local9_2_m7e81bd8f1c0d2577,
               false
            );
            this.placeBlock(arg0_m7e81bd8f1c0d2577, Blocks.NETHER_BRICKS.defaultBlockState(), local10_3_m7e81bd8f1c0d2577, 13, 0, arg4_m7e81bd8f1c0d2577);
            this.placeBlock(arg0_m7e81bd8f1c0d2577, Blocks.NETHER_BRICKS.defaultBlockState(), local10_3_m7e81bd8f1c0d2577, 13, 12, arg4_m7e81bd8f1c0d2577);
            this.placeBlock(arg0_m7e81bd8f1c0d2577, Blocks.NETHER_BRICKS.defaultBlockState(), 0, 13, local10_3_m7e81bd8f1c0d2577, arg4_m7e81bd8f1c0d2577);
            this.placeBlock(arg0_m7e81bd8f1c0d2577, Blocks.NETHER_BRICKS.defaultBlockState(), 12, 13, local10_3_m7e81bd8f1c0d2577, arg4_m7e81bd8f1c0d2577);
            if (local10_3_m7e81bd8f1c0d2577 != 11) {
               this.placeBlock(arg0_m7e81bd8f1c0d2577, local8_1_m7e81bd8f1c0d2577, local10_3_m7e81bd8f1c0d2577 + 1, 13, 0, arg4_m7e81bd8f1c0d2577);
               this.placeBlock(arg0_m7e81bd8f1c0d2577, local8_1_m7e81bd8f1c0d2577, local10_3_m7e81bd8f1c0d2577 + 1, 13, 12, arg4_m7e81bd8f1c0d2577);
               this.placeBlock(arg0_m7e81bd8f1c0d2577, local9_2_m7e81bd8f1c0d2577, 0, 13, local10_3_m7e81bd8f1c0d2577 + 1, arg4_m7e81bd8f1c0d2577);
               this.placeBlock(arg0_m7e81bd8f1c0d2577, local9_2_m7e81bd8f1c0d2577, 12, 13, local10_3_m7e81bd8f1c0d2577 + 1, arg4_m7e81bd8f1c0d2577);
            }
         }

         this.placeBlock(
            arg0_m7e81bd8f1c0d2577,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.EAST, true),
            0,
            13,
            0,
            arg4_m7e81bd8f1c0d2577
         );
         this.placeBlock(
            arg0_m7e81bd8f1c0d2577,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.SOUTH, true).setValue(FenceBlock.EAST, true),
            0,
            13,
            12,
            arg4_m7e81bd8f1c0d2577
         );
         this.placeBlock(
            arg0_m7e81bd8f1c0d2577,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.SOUTH, true).setValue(FenceBlock.WEST, true),
            12,
            13,
            12,
            arg4_m7e81bd8f1c0d2577
         );
         this.placeBlock(
            arg0_m7e81bd8f1c0d2577,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.WEST, true),
            12,
            13,
            0,
            arg4_m7e81bd8f1c0d2577
         );

         for (int local10_6_m7e81bd8f1c0d2577 = 3; local10_6_m7e81bd8f1c0d2577 <= 9; local10_6_m7e81bd8f1c0d2577 += 2) {
            this.generateBox(
               arg0_m7e81bd8f1c0d2577,
               arg4_m7e81bd8f1c0d2577,
               1,
               7,
               local10_6_m7e81bd8f1c0d2577,
               1,
               8,
               local10_6_m7e81bd8f1c0d2577,
               local9_2_m7e81bd8f1c0d2577.setValue(FenceBlock.WEST, true),
               local9_2_m7e81bd8f1c0d2577.setValue(FenceBlock.WEST, true),
               false
            );
            this.generateBox(
               arg0_m7e81bd8f1c0d2577,
               arg4_m7e81bd8f1c0d2577,
               11,
               7,
               local10_6_m7e81bd8f1c0d2577,
               11,
               8,
               local10_6_m7e81bd8f1c0d2577,
               local9_2_m7e81bd8f1c0d2577.setValue(FenceBlock.EAST, true),
               local9_2_m7e81bd8f1c0d2577.setValue(FenceBlock.EAST, true),
               false
            );
         }

         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            4,
            2,
            0,
            8,
            2,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            0,
            2,
            4,
            12,
            2,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            4,
            0,
            0,
            8,
            1,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            4,
            0,
            9,
            8,
            1,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            0,
            0,
            4,
            3,
            1,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            9,
            0,
            4,
            12,
            1,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local10_8_m7e81bd8f1c0d2577 = 4; local10_8_m7e81bd8f1c0d2577 <= 8; local10_8_m7e81bd8f1c0d2577++) {
            for (int local11_9_m7e81bd8f1c0d2577 = 0; local11_9_m7e81bd8f1c0d2577 <= 2; local11_9_m7e81bd8f1c0d2577++) {
               this.fillColumnDown(
                  arg0_m7e81bd8f1c0d2577,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_8_m7e81bd8f1c0d2577,
                  -1,
                  local11_9_m7e81bd8f1c0d2577,
                  arg4_m7e81bd8f1c0d2577
               );
               this.fillColumnDown(
                  arg0_m7e81bd8f1c0d2577,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_8_m7e81bd8f1c0d2577,
                  -1,
                  12 - local11_9_m7e81bd8f1c0d2577,
                  arg4_m7e81bd8f1c0d2577
               );
            }
         }

         for (int local10_12_m7e81bd8f1c0d2577 = 0; local10_12_m7e81bd8f1c0d2577 <= 2; local10_12_m7e81bd8f1c0d2577++) {
            for (int local11_13_m7e81bd8f1c0d2577 = 4; local11_13_m7e81bd8f1c0d2577 <= 8; local11_13_m7e81bd8f1c0d2577++) {
               this.fillColumnDown(
                  arg0_m7e81bd8f1c0d2577,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_12_m7e81bd8f1c0d2577,
                  -1,
                  local11_13_m7e81bd8f1c0d2577,
                  arg4_m7e81bd8f1c0d2577
               );
               this.fillColumnDown(
                  arg0_m7e81bd8f1c0d2577,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  12 - local10_12_m7e81bd8f1c0d2577,
                  -1,
                  local11_13_m7e81bd8f1c0d2577,
                  arg4_m7e81bd8f1c0d2577
               );
            }
         }

         this.generateBox(
            arg0_m7e81bd8f1c0d2577,
            arg4_m7e81bd8f1c0d2577,
            5,
            5,
            5,
            7,
            5,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7e81bd8f1c0d2577, arg4_m7e81bd8f1c0d2577, 6, 1, 6, 6, 4, 6, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.placeBlock(arg0_m7e81bd8f1c0d2577, Blocks.NETHER_BRICKS.defaultBlockState(), 6, 0, 6, arg4_m7e81bd8f1c0d2577);
         this.placeBlock(arg0_m7e81bd8f1c0d2577, Blocks.LAVA.defaultBlockState(), 6, 5, 6, arg4_m7e81bd8f1c0d2577);
         BlockPos local10_16_m7e81bd8f1c0d2577 = this.getWorldPos(6, 5, 6);
         if (arg4_m7e81bd8f1c0d2577.isInside(local10_16_m7e81bd8f1c0d2577)) {
            arg0_m7e81bd8f1c0d2577.scheduleTick(local10_16_m7e81bd8f1c0d2577, Fluids.LAVA, 0);
         }
      }

      public CastleEntrance(
         int arg0_madb8715d08000a85, RandomSource arg1_madb8715d08000a85, BoundingBox arg2_madb8715d08000a85, Direction arg3_madb8715d08000a85
      ) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_ENTRANCE, arg0_madb8715d08000a85, arg2_madb8715d08000a85);
         this.setOrientation(arg3_madb8715d08000a85);
      }
   }

   public static class CastleSmallCorridorCrossingPiece extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 7;
      private static final int DEPTH = 5;

      public CastleSmallCorridorCrossingPiece(CompoundTag arg0_md8ca572c9fbe73d8) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_CROSSING, arg0_md8ca572c9fbe73d8);
      }

      public static NetherFortressPieces.CastleSmallCorridorCrossingPiece createPiece(
         StructurePieceAccessor arg0_m55fa4eec9f77b0af,
         int arg1_m55fa4eec9f77b0af,
         int arg2_m55fa4eec9f77b0af,
         int arg3_m55fa4eec9f77b0af,
         Direction arg4_m55fa4eec9f77b0af,
         int arg5_m55fa4eec9f77b0af
      ) {
         BoundingBox local6_1_m55fa4eec9f77b0af = BoundingBox.orientBox(
            arg1_m55fa4eec9f77b0af, arg2_m55fa4eec9f77b0af, arg3_m55fa4eec9f77b0af, -1, 0, 0, 5, 7, 5, arg4_m55fa4eec9f77b0af
         );
         return isOkBox(local6_1_m55fa4eec9f77b0af) && arg0_m55fa4eec9f77b0af.findCollisionPiece(local6_1_m55fa4eec9f77b0af) == null
            ? new NetherFortressPieces.CastleSmallCorridorCrossingPiece(arg5_m55fa4eec9f77b0af, local6_1_m55fa4eec9f77b0af, arg4_m55fa4eec9f77b0af)
            : null;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m7c54ce5607cae12a,
         StructureManager arg1_m7c54ce5607cae12a,
         ChunkGenerator arg2_m7c54ce5607cae12a,
         RandomSource arg3_m7c54ce5607cae12a,
         BoundingBox arg4_m7c54ce5607cae12a,
         ChunkPos arg5_m7c54ce5607cae12a,
         BlockPos arg6_m7c54ce5607cae12a
      ) {
         this.generateBox(
            arg0_m7c54ce5607cae12a,
            arg4_m7c54ce5607cae12a,
            0,
            0,
            0,
            4,
            1,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7c54ce5607cae12a, arg4_m7c54ce5607cae12a, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m7c54ce5607cae12a,
            arg4_m7c54ce5607cae12a,
            0,
            2,
            0,
            0,
            5,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7c54ce5607cae12a,
            arg4_m7c54ce5607cae12a,
            4,
            2,
            0,
            4,
            5,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7c54ce5607cae12a,
            arg4_m7c54ce5607cae12a,
            0,
            2,
            4,
            0,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7c54ce5607cae12a,
            arg4_m7c54ce5607cae12a,
            4,
            2,
            4,
            4,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7c54ce5607cae12a,
            arg4_m7c54ce5607cae12a,
            0,
            6,
            0,
            4,
            6,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local8_1_m7c54ce5607cae12a = 0; local8_1_m7c54ce5607cae12a <= 4; local8_1_m7c54ce5607cae12a++) {
            for (int local9_2_m7c54ce5607cae12a = 0; local9_2_m7c54ce5607cae12a <= 4; local9_2_m7c54ce5607cae12a++) {
               this.fillColumnDown(
                  arg0_m7c54ce5607cae12a,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local8_1_m7c54ce5607cae12a,
                  -1,
                  local9_2_m7c54ce5607cae12a,
                  arg4_m7c54ce5607cae12a
               );
            }
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_me1ee199dd01f1d81, StructurePieceAccessor arg1_me1ee199dd01f1d81, RandomSource arg2_me1ee199dd01f1d81) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_me1ee199dd01f1d81, arg1_me1ee199dd01f1d81, arg2_me1ee199dd01f1d81, 1, 0, true);
         this.generateChildLeft((NetherFortressPieces.StartPiece)arg0_me1ee199dd01f1d81, arg1_me1ee199dd01f1d81, arg2_me1ee199dd01f1d81, 0, 1, true);
         this.generateChildRight((NetherFortressPieces.StartPiece)arg0_me1ee199dd01f1d81, arg1_me1ee199dd01f1d81, arg2_me1ee199dd01f1d81, 0, 1, true);
      }

      public CastleSmallCorridorCrossingPiece(int arg0_m08ff6678de341012, BoundingBox arg1_m08ff6678de341012, Direction arg2_m08ff6678de341012) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_CROSSING, arg0_m08ff6678de341012, arg1_m08ff6678de341012);
         this.setOrientation(arg2_m08ff6678de341012);
      }
   }

   public static class CastleSmallCorridorLeftTurnPiece extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 7;
      private static final int DEPTH = 5;
      private boolean isNeedingChest;

      public CastleSmallCorridorLeftTurnPiece(CompoundTag arg0_maee0e2b0a6f13856) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_LEFT_TURN, arg0_maee0e2b0a6f13856);
         this.isNeedingChest = arg0_maee0e2b0a6f13856.getBoolean("Chest");
      }

      public static NetherFortressPieces.CastleSmallCorridorLeftTurnPiece createPiece(
         StructurePieceAccessor arg0_m923e7ea0b9d8b12b,
         RandomSource arg1_m923e7ea0b9d8b12b,
         int arg2_m923e7ea0b9d8b12b,
         int arg3_m923e7ea0b9d8b12b,
         int arg4_m923e7ea0b9d8b12b,
         Direction arg5_m923e7ea0b9d8b12b,
         int arg6_m923e7ea0b9d8b12b
      ) {
         BoundingBox local7_1_m923e7ea0b9d8b12b = BoundingBox.orientBox(
            arg2_m923e7ea0b9d8b12b, arg3_m923e7ea0b9d8b12b, arg4_m923e7ea0b9d8b12b, -1, 0, 0, 5, 7, 5, arg5_m923e7ea0b9d8b12b
         );
         return isOkBox(local7_1_m923e7ea0b9d8b12b) && arg0_m923e7ea0b9d8b12b.findCollisionPiece(local7_1_m923e7ea0b9d8b12b) == null
            ? new NetherFortressPieces.CastleSmallCorridorLeftTurnPiece(
               arg6_m923e7ea0b9d8b12b, arg1_m923e7ea0b9d8b12b, local7_1_m923e7ea0b9d8b12b, arg5_m923e7ea0b9d8b12b
            )
            : null;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mfc0876a0b8eead17,
         StructureManager arg1_mfc0876a0b8eead17,
         ChunkGenerator arg2_mfc0876a0b8eead17,
         RandomSource arg3_mfc0876a0b8eead17,
         BoundingBox arg4_mfc0876a0b8eead17,
         ChunkPos arg5_mfc0876a0b8eead17,
         BlockPos arg6_mfc0876a0b8eead17
      ) {
         this.generateBox(
            arg0_mfc0876a0b8eead17,
            arg4_mfc0876a0b8eead17,
            0,
            0,
            0,
            4,
            1,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mfc0876a0b8eead17, arg4_mfc0876a0b8eead17, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         BlockState local8_1_mfc0876a0b8eead17 = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_mfc0876a0b8eead17 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         this.generateBox(
            arg0_mfc0876a0b8eead17,
            arg4_mfc0876a0b8eead17,
            4,
            2,
            0,
            4,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_mfc0876a0b8eead17, arg4_mfc0876a0b8eead17, 4, 3, 1, 4, 4, 1, local9_2_mfc0876a0b8eead17, local9_2_mfc0876a0b8eead17, false);
         this.generateBox(arg0_mfc0876a0b8eead17, arg4_mfc0876a0b8eead17, 4, 3, 3, 4, 4, 3, local9_2_mfc0876a0b8eead17, local9_2_mfc0876a0b8eead17, false);
         this.generateBox(
            arg0_mfc0876a0b8eead17,
            arg4_mfc0876a0b8eead17,
            0,
            2,
            0,
            0,
            5,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mfc0876a0b8eead17,
            arg4_mfc0876a0b8eead17,
            0,
            2,
            4,
            3,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_mfc0876a0b8eead17, arg4_mfc0876a0b8eead17, 1, 3, 4, 1, 4, 4, local8_1_mfc0876a0b8eead17, local8_1_mfc0876a0b8eead17, false);
         this.generateBox(arg0_mfc0876a0b8eead17, arg4_mfc0876a0b8eead17, 3, 3, 4, 3, 4, 4, local8_1_mfc0876a0b8eead17, local8_1_mfc0876a0b8eead17, false);
         if (this.isNeedingChest && arg4_mfc0876a0b8eead17.isInside(this.getWorldPos(3, 2, 3))) {
            this.isNeedingChest = false;
            this.createChest(arg0_mfc0876a0b8eead17, arg4_mfc0876a0b8eead17, arg3_mfc0876a0b8eead17, 3, 2, 3, BuiltInLootTables.NETHER_BRIDGE);
         }

         this.generateBox(
            arg0_mfc0876a0b8eead17,
            arg4_mfc0876a0b8eead17,
            0,
            6,
            0,
            4,
            6,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local10_4_mfc0876a0b8eead17 = 0; local10_4_mfc0876a0b8eead17 <= 4; local10_4_mfc0876a0b8eead17++) {
            for (int local11_5_mfc0876a0b8eead17 = 0; local11_5_mfc0876a0b8eead17 <= 4; local11_5_mfc0876a0b8eead17++) {
               this.fillColumnDown(
                  arg0_mfc0876a0b8eead17,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_4_mfc0876a0b8eead17,
                  -1,
                  local11_5_mfc0876a0b8eead17,
                  arg4_mfc0876a0b8eead17
               );
            }
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_m5a7d43d1ef6ff153, StructurePieceAccessor arg1_m5a7d43d1ef6ff153, RandomSource arg2_m5a7d43d1ef6ff153) {
         this.generateChildLeft((NetherFortressPieces.StartPiece)arg0_m5a7d43d1ef6ff153, arg1_m5a7d43d1ef6ff153, arg2_m5a7d43d1ef6ff153, 0, 1, true);
      }

      public CastleSmallCorridorLeftTurnPiece(
         int arg0_mf413e8fd50d26a83, RandomSource arg1_mf413e8fd50d26a83, BoundingBox arg2_mf413e8fd50d26a83, Direction arg3_mf413e8fd50d26a83
      ) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_LEFT_TURN, arg0_mf413e8fd50d26a83, arg2_mf413e8fd50d26a83);
         this.setOrientation(arg3_mf413e8fd50d26a83);
         this.isNeedingChest = arg1_mf413e8fd50d26a83.nextInt(3) == 0;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m8b9947def8c6fe6f, CompoundTag arg1_m8b9947def8c6fe6f) {
         super.addAdditionalSaveData(arg0_m8b9947def8c6fe6f, arg1_m8b9947def8c6fe6f);
         arg1_m8b9947def8c6fe6f.putBoolean("Chest", this.isNeedingChest);
      }
   }

   public static class CastleSmallCorridorPiece extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 7;
      private static final int DEPTH = 5;

      public static NetherFortressPieces.CastleSmallCorridorPiece createPiece(
         StructurePieceAccessor arg0_ma20ef69002b9b4ad,
         int arg1_ma20ef69002b9b4ad,
         int arg2_ma20ef69002b9b4ad,
         int arg3_ma20ef69002b9b4ad,
         Direction arg4_ma20ef69002b9b4ad,
         int arg5_ma20ef69002b9b4ad
      ) {
         BoundingBox local6_1_ma20ef69002b9b4ad = BoundingBox.orientBox(
            arg1_ma20ef69002b9b4ad, arg2_ma20ef69002b9b4ad, arg3_ma20ef69002b9b4ad, -1, 0, 0, 5, 7, 5, arg4_ma20ef69002b9b4ad
         );
         return isOkBox(local6_1_ma20ef69002b9b4ad) && arg0_ma20ef69002b9b4ad.findCollisionPiece(local6_1_ma20ef69002b9b4ad) == null
            ? new NetherFortressPieces.CastleSmallCorridorPiece(arg5_ma20ef69002b9b4ad, local6_1_ma20ef69002b9b4ad, arg4_ma20ef69002b9b4ad)
            : null;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m54072173c168ef84,
         StructureManager arg1_m54072173c168ef84,
         ChunkGenerator arg2_m54072173c168ef84,
         RandomSource arg3_m54072173c168ef84,
         BoundingBox arg4_m54072173c168ef84,
         ChunkPos arg5_m54072173c168ef84,
         BlockPos arg6_m54072173c168ef84
      ) {
         this.generateBox(
            arg0_m54072173c168ef84,
            arg4_m54072173c168ef84,
            0,
            0,
            0,
            4,
            1,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m54072173c168ef84, arg4_m54072173c168ef84, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         BlockState local8_1_m54072173c168ef84 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         this.generateBox(
            arg0_m54072173c168ef84,
            arg4_m54072173c168ef84,
            0,
            2,
            0,
            0,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m54072173c168ef84,
            arg4_m54072173c168ef84,
            4,
            2,
            0,
            4,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m54072173c168ef84, arg4_m54072173c168ef84, 0, 3, 1, 0, 4, 1, local8_1_m54072173c168ef84, local8_1_m54072173c168ef84, false);
         this.generateBox(arg0_m54072173c168ef84, arg4_m54072173c168ef84, 0, 3, 3, 0, 4, 3, local8_1_m54072173c168ef84, local8_1_m54072173c168ef84, false);
         this.generateBox(arg0_m54072173c168ef84, arg4_m54072173c168ef84, 4, 3, 1, 4, 4, 1, local8_1_m54072173c168ef84, local8_1_m54072173c168ef84, false);
         this.generateBox(arg0_m54072173c168ef84, arg4_m54072173c168ef84, 4, 3, 3, 4, 4, 3, local8_1_m54072173c168ef84, local8_1_m54072173c168ef84, false);
         this.generateBox(
            arg0_m54072173c168ef84,
            arg4_m54072173c168ef84,
            0,
            6,
            0,
            4,
            6,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local9_2_m54072173c168ef84 = 0; local9_2_m54072173c168ef84 <= 4; local9_2_m54072173c168ef84++) {
            for (int local10_3_m54072173c168ef84 = 0; local10_3_m54072173c168ef84 <= 4; local10_3_m54072173c168ef84++) {
               this.fillColumnDown(
                  arg0_m54072173c168ef84,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local9_2_m54072173c168ef84,
                  -1,
                  local10_3_m54072173c168ef84,
                  arg4_m54072173c168ef84
               );
            }
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_m54cb7ad6581f085c, StructurePieceAccessor arg1_m54cb7ad6581f085c, RandomSource arg2_m54cb7ad6581f085c) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_m54cb7ad6581f085c, arg1_m54cb7ad6581f085c, arg2_m54cb7ad6581f085c, 1, 0, true);
      }

      public CastleSmallCorridorPiece(int arg0_m80572764632bc7b2, BoundingBox arg1_m80572764632bc7b2, Direction arg2_m80572764632bc7b2) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR, arg0_m80572764632bc7b2, arg1_m80572764632bc7b2);
         this.setOrientation(arg2_m80572764632bc7b2);
      }

      public CastleSmallCorridorPiece(CompoundTag arg0_m98e09f98f8cc656b) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR, arg0_m98e09f98f8cc656b);
      }
   }

   public static class CastleSmallCorridorRightTurnPiece extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 5;
      private static final int HEIGHT = 7;
      private static final int DEPTH = 5;
      private boolean isNeedingChest;

      @Override
      public void addChildren(StructurePiece arg0_mf12988a0055a27c0, StructurePieceAccessor arg1_mf12988a0055a27c0, RandomSource arg2_mf12988a0055a27c0) {
         this.generateChildRight((NetherFortressPieces.StartPiece)arg0_mf12988a0055a27c0, arg1_mf12988a0055a27c0, arg2_mf12988a0055a27c0, 0, 1, true);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m9b6760388aca30ab,
         StructureManager arg1_m9b6760388aca30ab,
         ChunkGenerator arg2_m9b6760388aca30ab,
         RandomSource arg3_m9b6760388aca30ab,
         BoundingBox arg4_m9b6760388aca30ab,
         ChunkPos arg5_m9b6760388aca30ab,
         BlockPos arg6_m9b6760388aca30ab
      ) {
         this.generateBox(
            arg0_m9b6760388aca30ab,
            arg4_m9b6760388aca30ab,
            0,
            0,
            0,
            4,
            1,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m9b6760388aca30ab, arg4_m9b6760388aca30ab, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         BlockState local8_1_m9b6760388aca30ab = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_m9b6760388aca30ab = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         this.generateBox(
            arg0_m9b6760388aca30ab,
            arg4_m9b6760388aca30ab,
            0,
            2,
            0,
            0,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m9b6760388aca30ab, arg4_m9b6760388aca30ab, 0, 3, 1, 0, 4, 1, local9_2_m9b6760388aca30ab, local9_2_m9b6760388aca30ab, false);
         this.generateBox(arg0_m9b6760388aca30ab, arg4_m9b6760388aca30ab, 0, 3, 3, 0, 4, 3, local9_2_m9b6760388aca30ab, local9_2_m9b6760388aca30ab, false);
         this.generateBox(
            arg0_m9b6760388aca30ab,
            arg4_m9b6760388aca30ab,
            4,
            2,
            0,
            4,
            5,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m9b6760388aca30ab,
            arg4_m9b6760388aca30ab,
            1,
            2,
            4,
            4,
            5,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m9b6760388aca30ab, arg4_m9b6760388aca30ab, 1, 3, 4, 1, 4, 4, local8_1_m9b6760388aca30ab, local8_1_m9b6760388aca30ab, false);
         this.generateBox(arg0_m9b6760388aca30ab, arg4_m9b6760388aca30ab, 3, 3, 4, 3, 4, 4, local8_1_m9b6760388aca30ab, local8_1_m9b6760388aca30ab, false);
         if (this.isNeedingChest && arg4_m9b6760388aca30ab.isInside(this.getWorldPos(1, 2, 3))) {
            this.isNeedingChest = false;
            this.createChest(arg0_m9b6760388aca30ab, arg4_m9b6760388aca30ab, arg3_m9b6760388aca30ab, 1, 2, 3, BuiltInLootTables.NETHER_BRIDGE);
         }

         this.generateBox(
            arg0_m9b6760388aca30ab,
            arg4_m9b6760388aca30ab,
            0,
            6,
            0,
            4,
            6,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local10_4_m9b6760388aca30ab = 0; local10_4_m9b6760388aca30ab <= 4; local10_4_m9b6760388aca30ab++) {
            for (int local11_5_m9b6760388aca30ab = 0; local11_5_m9b6760388aca30ab <= 4; local11_5_m9b6760388aca30ab++) {
               this.fillColumnDown(
                  arg0_m9b6760388aca30ab,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_4_m9b6760388aca30ab,
                  -1,
                  local11_5_m9b6760388aca30ab,
                  arg4_m9b6760388aca30ab
               );
            }
         }
      }

      public static NetherFortressPieces.CastleSmallCorridorRightTurnPiece createPiece(
         StructurePieceAccessor arg0_m4f7c958ae177c0cf,
         RandomSource arg1_m4f7c958ae177c0cf,
         int arg2_m4f7c958ae177c0cf,
         int arg3_m4f7c958ae177c0cf,
         int arg4_m4f7c958ae177c0cf,
         Direction arg5_m4f7c958ae177c0cf,
         int arg6_m4f7c958ae177c0cf
      ) {
         BoundingBox local7_1_m4f7c958ae177c0cf = BoundingBox.orientBox(
            arg2_m4f7c958ae177c0cf, arg3_m4f7c958ae177c0cf, arg4_m4f7c958ae177c0cf, -1, 0, 0, 5, 7, 5, arg5_m4f7c958ae177c0cf
         );
         return isOkBox(local7_1_m4f7c958ae177c0cf) && arg0_m4f7c958ae177c0cf.findCollisionPiece(local7_1_m4f7c958ae177c0cf) == null
            ? new NetherFortressPieces.CastleSmallCorridorRightTurnPiece(
               arg6_m4f7c958ae177c0cf, arg1_m4f7c958ae177c0cf, local7_1_m4f7c958ae177c0cf, arg5_m4f7c958ae177c0cf
            )
            : null;
      }

      public CastleSmallCorridorRightTurnPiece(CompoundTag arg0_m41ea950c613f1540) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_RIGHT_TURN, arg0_m41ea950c613f1540);
         this.isNeedingChest = arg0_m41ea950c613f1540.getBoolean("Chest");
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m433dde5e60796a11, CompoundTag arg1_m433dde5e60796a11) {
         super.addAdditionalSaveData(arg0_m433dde5e60796a11, arg1_m433dde5e60796a11);
         arg1_m433dde5e60796a11.putBoolean("Chest", this.isNeedingChest);
      }

      public CastleSmallCorridorRightTurnPiece(
         int arg0_mf5115b096665d43b, RandomSource arg1_mf5115b096665d43b, BoundingBox arg2_mf5115b096665d43b, Direction arg3_mf5115b096665d43b
      ) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_RIGHT_TURN, arg0_mf5115b096665d43b, arg2_mf5115b096665d43b);
         this.setOrientation(arg3_mf5115b096665d43b);
         this.isNeedingChest = arg1_mf5115b096665d43b.nextInt(3) == 0;
      }
   }

   public static class CastleStalkRoom extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 13;
      private static final int HEIGHT = 14;
      private static final int DEPTH = 13;

      @Override
      public void postProcess(
         WorldGenLevel arg0_mc0a0534e30c93703,
         StructureManager arg1_mc0a0534e30c93703,
         ChunkGenerator arg2_mc0a0534e30c93703,
         RandomSource arg3_mc0a0534e30c93703,
         BoundingBox arg4_mc0a0534e30c93703,
         ChunkPos arg5_mc0a0534e30c93703,
         BlockPos arg6_mc0a0534e30c93703
      ) {
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            0,
            3,
            0,
            12,
            4,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703, arg4_mc0a0534e30c93703, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            0,
            5,
            0,
            1,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            11,
            5,
            0,
            12,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            2,
            5,
            11,
            4,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            8,
            5,
            11,
            10,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            5,
            9,
            11,
            7,
            12,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            2,
            5,
            0,
            4,
            12,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            8,
            5,
            0,
            10,
            12,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            5,
            9,
            0,
            7,
            12,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            2,
            11,
            2,
            10,
            12,
            10,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         BlockState local8_1_mc0a0534e30c93703 = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_mc0a0534e30c93703 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         BlockState local10_3_mc0a0534e30c93703 = local9_2_mc0a0534e30c93703.setValue(FenceBlock.WEST, true);
         BlockState local11_4_mc0a0534e30c93703 = local9_2_mc0a0534e30c93703.setValue(FenceBlock.EAST, true);

         for (int local12_5_mc0a0534e30c93703 = 1; local12_5_mc0a0534e30c93703 <= 11; local12_5_mc0a0534e30c93703 += 2) {
            this.generateBox(
               arg0_mc0a0534e30c93703,
               arg4_mc0a0534e30c93703,
               local12_5_mc0a0534e30c93703,
               10,
               0,
               local12_5_mc0a0534e30c93703,
               11,
               0,
               local8_1_mc0a0534e30c93703,
               local8_1_mc0a0534e30c93703,
               false
            );
            this.generateBox(
               arg0_mc0a0534e30c93703,
               arg4_mc0a0534e30c93703,
               local12_5_mc0a0534e30c93703,
               10,
               12,
               local12_5_mc0a0534e30c93703,
               11,
               12,
               local8_1_mc0a0534e30c93703,
               local8_1_mc0a0534e30c93703,
               false
            );
            this.generateBox(
               arg0_mc0a0534e30c93703,
               arg4_mc0a0534e30c93703,
               0,
               10,
               local12_5_mc0a0534e30c93703,
               0,
               11,
               local12_5_mc0a0534e30c93703,
               local9_2_mc0a0534e30c93703,
               local9_2_mc0a0534e30c93703,
               false
            );
            this.generateBox(
               arg0_mc0a0534e30c93703,
               arg4_mc0a0534e30c93703,
               12,
               10,
               local12_5_mc0a0534e30c93703,
               12,
               11,
               local12_5_mc0a0534e30c93703,
               local9_2_mc0a0534e30c93703,
               local9_2_mc0a0534e30c93703,
               false
            );
            this.placeBlock(arg0_mc0a0534e30c93703, Blocks.NETHER_BRICKS.defaultBlockState(), local12_5_mc0a0534e30c93703, 13, 0, arg4_mc0a0534e30c93703);
            this.placeBlock(arg0_mc0a0534e30c93703, Blocks.NETHER_BRICKS.defaultBlockState(), local12_5_mc0a0534e30c93703, 13, 12, arg4_mc0a0534e30c93703);
            this.placeBlock(arg0_mc0a0534e30c93703, Blocks.NETHER_BRICKS.defaultBlockState(), 0, 13, local12_5_mc0a0534e30c93703, arg4_mc0a0534e30c93703);
            this.placeBlock(arg0_mc0a0534e30c93703, Blocks.NETHER_BRICKS.defaultBlockState(), 12, 13, local12_5_mc0a0534e30c93703, arg4_mc0a0534e30c93703);
            if (local12_5_mc0a0534e30c93703 != 11) {
               this.placeBlock(arg0_mc0a0534e30c93703, local8_1_mc0a0534e30c93703, local12_5_mc0a0534e30c93703 + 1, 13, 0, arg4_mc0a0534e30c93703);
               this.placeBlock(arg0_mc0a0534e30c93703, local8_1_mc0a0534e30c93703, local12_5_mc0a0534e30c93703 + 1, 13, 12, arg4_mc0a0534e30c93703);
               this.placeBlock(arg0_mc0a0534e30c93703, local9_2_mc0a0534e30c93703, 0, 13, local12_5_mc0a0534e30c93703 + 1, arg4_mc0a0534e30c93703);
               this.placeBlock(arg0_mc0a0534e30c93703, local9_2_mc0a0534e30c93703, 12, 13, local12_5_mc0a0534e30c93703 + 1, arg4_mc0a0534e30c93703);
            }
         }

         this.placeBlock(
            arg0_mc0a0534e30c93703,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.EAST, true),
            0,
            13,
            0,
            arg4_mc0a0534e30c93703
         );
         this.placeBlock(
            arg0_mc0a0534e30c93703,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.SOUTH, true).setValue(FenceBlock.EAST, true),
            0,
            13,
            12,
            arg4_mc0a0534e30c93703
         );
         this.placeBlock(
            arg0_mc0a0534e30c93703,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.SOUTH, true).setValue(FenceBlock.WEST, true),
            12,
            13,
            12,
            arg4_mc0a0534e30c93703
         );
         this.placeBlock(
            arg0_mc0a0534e30c93703,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, true).setValue(FenceBlock.WEST, true),
            12,
            13,
            0,
            arg4_mc0a0534e30c93703
         );

         for (int local12_8_mc0a0534e30c93703 = 3; local12_8_mc0a0534e30c93703 <= 9; local12_8_mc0a0534e30c93703 += 2) {
            this.generateBox(
               arg0_mc0a0534e30c93703,
               arg4_mc0a0534e30c93703,
               1,
               7,
               local12_8_mc0a0534e30c93703,
               1,
               8,
               local12_8_mc0a0534e30c93703,
               local10_3_mc0a0534e30c93703,
               local10_3_mc0a0534e30c93703,
               false
            );
            this.generateBox(
               arg0_mc0a0534e30c93703,
               arg4_mc0a0534e30c93703,
               11,
               7,
               local12_8_mc0a0534e30c93703,
               11,
               8,
               local12_8_mc0a0534e30c93703,
               local11_4_mc0a0534e30c93703,
               local11_4_mc0a0534e30c93703,
               false
            );
         }

         BlockState local12_10_mc0a0534e30c93703 = Blocks.NETHER_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);

         for (int local13_11_mc0a0534e30c93703 = 0; local13_11_mc0a0534e30c93703 <= 6; local13_11_mc0a0534e30c93703++) {
            int local14_12_mc0a0534e30c93703 = local13_11_mc0a0534e30c93703 + 4;

            for (int local15_13_mc0a0534e30c93703 = 5; local15_13_mc0a0534e30c93703 <= 7; local15_13_mc0a0534e30c93703++) {
               this.placeBlock(
                  arg0_mc0a0534e30c93703,
                  local12_10_mc0a0534e30c93703,
                  local15_13_mc0a0534e30c93703,
                  5 + local13_11_mc0a0534e30c93703,
                  local14_12_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703
               );
            }

            if (local14_12_mc0a0534e30c93703 >= 5 && local14_12_mc0a0534e30c93703 <= 8) {
               this.generateBox(
                  arg0_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703,
                  5,
                  5,
                  local14_12_mc0a0534e30c93703,
                  7,
                  local13_11_mc0a0534e30c93703 + 4,
                  local14_12_mc0a0534e30c93703,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  false
               );
            } else if (local14_12_mc0a0534e30c93703 >= 9 && local14_12_mc0a0534e30c93703 <= 10) {
               this.generateBox(
                  arg0_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703,
                  5,
                  8,
                  local14_12_mc0a0534e30c93703,
                  7,
                  local13_11_mc0a0534e30c93703 + 4,
                  local14_12_mc0a0534e30c93703,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  false
               );
            }

            if (local13_11_mc0a0534e30c93703 >= 1) {
               this.generateBox(
                  arg0_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703,
                  5,
                  6 + local13_11_mc0a0534e30c93703,
                  local14_12_mc0a0534e30c93703,
                  7,
                  9 + local13_11_mc0a0534e30c93703,
                  local14_12_mc0a0534e30c93703,
                  Blocks.AIR.defaultBlockState(),
                  Blocks.AIR.defaultBlockState(),
                  false
               );
            }
         }

         for (int local13_19_mc0a0534e30c93703 = 5; local13_19_mc0a0534e30c93703 <= 7; local13_19_mc0a0534e30c93703++) {
            this.placeBlock(arg0_mc0a0534e30c93703, local12_10_mc0a0534e30c93703, local13_19_mc0a0534e30c93703, 12, 11, arg4_mc0a0534e30c93703);
         }

         this.generateBox(arg0_mc0a0534e30c93703, arg4_mc0a0534e30c93703, 5, 6, 7, 5, 7, 7, local11_4_mc0a0534e30c93703, local11_4_mc0a0534e30c93703, false);
         this.generateBox(arg0_mc0a0534e30c93703, arg4_mc0a0534e30c93703, 7, 6, 7, 7, 7, 7, local10_3_mc0a0534e30c93703, local10_3_mc0a0534e30c93703, false);
         this.generateBox(
            arg0_mc0a0534e30c93703, arg4_mc0a0534e30c93703, 5, 13, 12, 7, 13, 12, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            2,
            5,
            2,
            3,
            5,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            2,
            5,
            9,
            3,
            5,
            10,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            2,
            5,
            4,
            2,
            5,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            9,
            5,
            2,
            10,
            5,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            9,
            5,
            9,
            10,
            5,
            10,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            10,
            5,
            4,
            10,
            5,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         BlockState local13_21_mc0a0534e30c93703 = local12_10_mc0a0534e30c93703.setValue(StairBlock.FACING, Direction.EAST);
         BlockState local14_22_mc0a0534e30c93703 = local12_10_mc0a0534e30c93703.setValue(StairBlock.FACING, Direction.WEST);
         this.placeBlock(arg0_mc0a0534e30c93703, local14_22_mc0a0534e30c93703, 4, 5, 2, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local14_22_mc0a0534e30c93703, 4, 5, 3, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local14_22_mc0a0534e30c93703, 4, 5, 9, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local14_22_mc0a0534e30c93703, 4, 5, 10, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local13_21_mc0a0534e30c93703, 8, 5, 2, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local13_21_mc0a0534e30c93703, 8, 5, 3, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local13_21_mc0a0534e30c93703, 8, 5, 9, arg4_mc0a0534e30c93703);
         this.placeBlock(arg0_mc0a0534e30c93703, local13_21_mc0a0534e30c93703, 8, 5, 10, arg4_mc0a0534e30c93703);
         this.generateBox(
            arg0_mc0a0534e30c93703, arg4_mc0a0534e30c93703, 3, 4, 4, 4, 4, 8, Blocks.SOUL_SAND.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703, arg4_mc0a0534e30c93703, 8, 4, 4, 9, 4, 8, Blocks.SOUL_SAND.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            3,
            5,
            4,
            4,
            5,
            8,
            Blocks.NETHER_WART.defaultBlockState(),
            Blocks.NETHER_WART.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            8,
            5,
            4,
            9,
            5,
            8,
            Blocks.NETHER_WART.defaultBlockState(),
            Blocks.NETHER_WART.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            4,
            2,
            0,
            8,
            2,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            0,
            2,
            4,
            12,
            2,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            4,
            0,
            0,
            8,
            1,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            4,
            0,
            9,
            8,
            1,
            12,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            0,
            0,
            4,
            3,
            1,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_mc0a0534e30c93703,
            arg4_mc0a0534e30c93703,
            9,
            0,
            4,
            12,
            1,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );

         for (int local15_23_mc0a0534e30c93703 = 4; local15_23_mc0a0534e30c93703 <= 8; local15_23_mc0a0534e30c93703++) {
            for (int local16_24_mc0a0534e30c93703 = 0; local16_24_mc0a0534e30c93703 <= 2; local16_24_mc0a0534e30c93703++) {
               this.fillColumnDown(
                  arg0_mc0a0534e30c93703,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local15_23_mc0a0534e30c93703,
                  -1,
                  local16_24_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703
               );
               this.fillColumnDown(
                  arg0_mc0a0534e30c93703,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local15_23_mc0a0534e30c93703,
                  -1,
                  12 - local16_24_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703
               );
            }
         }

         for (int local15_27_mc0a0534e30c93703 = 0; local15_27_mc0a0534e30c93703 <= 2; local15_27_mc0a0534e30c93703++) {
            for (int local16_28_mc0a0534e30c93703 = 4; local16_28_mc0a0534e30c93703 <= 8; local16_28_mc0a0534e30c93703++) {
               this.fillColumnDown(
                  arg0_mc0a0534e30c93703,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local15_27_mc0a0534e30c93703,
                  -1,
                  local16_28_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703
               );
               this.fillColumnDown(
                  arg0_mc0a0534e30c93703,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  12 - local15_27_mc0a0534e30c93703,
                  -1,
                  local16_28_mc0a0534e30c93703,
                  arg4_mc0a0534e30c93703
               );
            }
         }
      }

      public CastleStalkRoom(int arg0_m2523e17dbdbfde19, BoundingBox arg1_m2523e17dbdbfde19, Direction arg2_m2523e17dbdbfde19) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_STALK_ROOM, arg0_m2523e17dbdbfde19, arg1_m2523e17dbdbfde19);
         this.setOrientation(arg2_m2523e17dbdbfde19);
      }

      public static NetherFortressPieces.CastleStalkRoom createPiece(
         StructurePieceAccessor arg0_m47221413d97a0d41,
         int arg1_m47221413d97a0d41,
         int arg2_m47221413d97a0d41,
         int arg3_m47221413d97a0d41,
         Direction arg4_m47221413d97a0d41,
         int arg5_m47221413d97a0d41
      ) {
         BoundingBox local6_1_m47221413d97a0d41 = BoundingBox.orientBox(
            arg1_m47221413d97a0d41, arg2_m47221413d97a0d41, arg3_m47221413d97a0d41, -5, -3, 0, 13, 14, 13, arg4_m47221413d97a0d41
         );
         return isOkBox(local6_1_m47221413d97a0d41) && arg0_m47221413d97a0d41.findCollisionPiece(local6_1_m47221413d97a0d41) == null
            ? new NetherFortressPieces.CastleStalkRoom(arg5_m47221413d97a0d41, local6_1_m47221413d97a0d41, arg4_m47221413d97a0d41)
            : null;
      }

      @Override
      public void addChildren(StructurePiece arg0_m3bf794a5eab0731c, StructurePieceAccessor arg1_m3bf794a5eab0731c, RandomSource arg2_m3bf794a5eab0731c) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_m3bf794a5eab0731c, arg1_m3bf794a5eab0731c, arg2_m3bf794a5eab0731c, 5, 3, true);
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_m3bf794a5eab0731c, arg1_m3bf794a5eab0731c, arg2_m3bf794a5eab0731c, 5, 11, true);
      }

      public CastleStalkRoom(CompoundTag arg0_m8c26f4963e527654) {
         super(StructurePieceType.NETHER_FORTRESS_CASTLE_STALK_ROOM, arg0_m8c26f4963e527654);
      }
   }

   public static class MonsterThrone extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 7;
      private static final int HEIGHT = 8;
      private static final int DEPTH = 9;
      private boolean hasPlacedSpawner;

      public static NetherFortressPieces.MonsterThrone createPiece(
         StructurePieceAccessor arg0_ma0d5507e695c73bd,
         int arg1_ma0d5507e695c73bd,
         int arg2_ma0d5507e695c73bd,
         int arg3_ma0d5507e695c73bd,
         int arg4_ma0d5507e695c73bd,
         Direction arg5_ma0d5507e695c73bd
      ) {
         BoundingBox local6_1_ma0d5507e695c73bd = BoundingBox.orientBox(
            arg1_ma0d5507e695c73bd, arg2_ma0d5507e695c73bd, arg3_ma0d5507e695c73bd, -2, 0, 0, 7, 8, 9, arg5_ma0d5507e695c73bd
         );
         return isOkBox(local6_1_ma0d5507e695c73bd) && arg0_ma0d5507e695c73bd.findCollisionPiece(local6_1_ma0d5507e695c73bd) == null
            ? new NetherFortressPieces.MonsterThrone(arg4_ma0d5507e695c73bd, local6_1_ma0d5507e695c73bd, arg5_ma0d5507e695c73bd)
            : null;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m373ab5014ff17851, CompoundTag arg1_m373ab5014ff17851) {
         super.addAdditionalSaveData(arg0_m373ab5014ff17851, arg1_m373ab5014ff17851);
         arg1_m373ab5014ff17851.putBoolean("Mob", this.hasPlacedSpawner);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m8faf644816e665d1,
         StructureManager arg1_m8faf644816e665d1,
         ChunkGenerator arg2_m8faf644816e665d1,
         RandomSource arg3_m8faf644816e665d1,
         BoundingBox arg4_m8faf644816e665d1,
         ChunkPos arg5_m8faf644816e665d1,
         BlockPos arg6_m8faf644816e665d1
      ) {
         this.generateBox(
            arg0_m8faf644816e665d1, arg4_m8faf644816e665d1, 0, 2, 0, 6, 7, 7, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            0,
            0,
            5,
            1,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            2,
            1,
            5,
            2,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            3,
            2,
            5,
            3,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            4,
            3,
            5,
            4,
            7,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            2,
            0,
            1,
            4,
            2,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            5,
            2,
            0,
            5,
            4,
            2,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            5,
            2,
            1,
            5,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            5,
            5,
            2,
            5,
            5,
            3,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            0,
            5,
            3,
            0,
            5,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            6,
            5,
            3,
            6,
            5,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m8faf644816e665d1,
            arg4_m8faf644816e665d1,
            1,
            5,
            8,
            5,
            5,
            8,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         BlockState local8_1_m8faf644816e665d1 = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_m8faf644816e665d1 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         this.placeBlock(arg0_m8faf644816e665d1, Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true), 1, 6, 3, arg4_m8faf644816e665d1);
         this.placeBlock(arg0_m8faf644816e665d1, Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true), 5, 6, 3, arg4_m8faf644816e665d1);
         this.placeBlock(
            arg0_m8faf644816e665d1,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true).setValue(FenceBlock.NORTH, true),
            0,
            6,
            3,
            arg4_m8faf644816e665d1
         );
         this.placeBlock(
            arg0_m8faf644816e665d1,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.NORTH, true),
            6,
            6,
            3,
            arg4_m8faf644816e665d1
         );
         this.generateBox(arg0_m8faf644816e665d1, arg4_m8faf644816e665d1, 0, 6, 4, 0, 6, 7, local9_2_m8faf644816e665d1, local9_2_m8faf644816e665d1, false);
         this.generateBox(arg0_m8faf644816e665d1, arg4_m8faf644816e665d1, 6, 6, 4, 6, 6, 7, local9_2_m8faf644816e665d1, local9_2_m8faf644816e665d1, false);
         this.placeBlock(
            arg0_m8faf644816e665d1,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true).setValue(FenceBlock.SOUTH, true),
            0,
            6,
            8,
            arg4_m8faf644816e665d1
         );
         this.placeBlock(
            arg0_m8faf644816e665d1,
            Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.SOUTH, true),
            6,
            6,
            8,
            arg4_m8faf644816e665d1
         );
         this.generateBox(arg0_m8faf644816e665d1, arg4_m8faf644816e665d1, 1, 6, 8, 5, 6, 8, local8_1_m8faf644816e665d1, local8_1_m8faf644816e665d1, false);
         this.placeBlock(arg0_m8faf644816e665d1, Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true), 1, 7, 8, arg4_m8faf644816e665d1);
         this.generateBox(arg0_m8faf644816e665d1, arg4_m8faf644816e665d1, 2, 7, 8, 4, 7, 8, local8_1_m8faf644816e665d1, local8_1_m8faf644816e665d1, false);
         this.placeBlock(arg0_m8faf644816e665d1, Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true), 5, 7, 8, arg4_m8faf644816e665d1);
         this.placeBlock(arg0_m8faf644816e665d1, Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.EAST, true), 2, 8, 8, arg4_m8faf644816e665d1);
         this.placeBlock(arg0_m8faf644816e665d1, local8_1_m8faf644816e665d1, 3, 8, 8, arg4_m8faf644816e665d1);
         this.placeBlock(arg0_m8faf644816e665d1, Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true), 4, 8, 8, arg4_m8faf644816e665d1);
         if (!this.hasPlacedSpawner) {
            BlockPos local10_3_m8faf644816e665d1 = this.getWorldPos(3, 5, 5);
            if (arg4_m8faf644816e665d1.isInside(local10_3_m8faf644816e665d1)) {
               this.hasPlacedSpawner = true;
               arg0_m8faf644816e665d1.setBlock(local10_3_m8faf644816e665d1, Blocks.SPAWNER.defaultBlockState(), 2);
               if (arg0_m8faf644816e665d1.getBlockEntity(local10_3_m8faf644816e665d1) instanceof SpawnerBlockEntity local11_4_m8faf644816e665d1) {
                  local11_4_m8faf644816e665d1.setEntityId(EntityType.BLAZE, arg3_m8faf644816e665d1);
               }
            }
         }

         for (int local10_6_m8faf644816e665d1 = 0; local10_6_m8faf644816e665d1 <= 6; local10_6_m8faf644816e665d1++) {
            for (int local11_7_m8faf644816e665d1 = 0; local11_7_m8faf644816e665d1 <= 6; local11_7_m8faf644816e665d1++) {
               this.fillColumnDown(
                  arg0_m8faf644816e665d1,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_6_m8faf644816e665d1,
                  -1,
                  local11_7_m8faf644816e665d1,
                  arg4_m8faf644816e665d1
               );
            }
         }
      }

      public MonsterThrone(int arg0_mecf58b596a82ba6a, BoundingBox arg1_mecf58b596a82ba6a, Direction arg2_mecf58b596a82ba6a) {
         super(StructurePieceType.NETHER_FORTRESS_MONSTER_THRONE, arg0_mecf58b596a82ba6a, arg1_mecf58b596a82ba6a);
         this.setOrientation(arg2_mecf58b596a82ba6a);
      }

      public MonsterThrone(CompoundTag arg0_m542f179aafc8d2f6) {
         super(StructurePieceType.NETHER_FORTRESS_MONSTER_THRONE, arg0_m542f179aafc8d2f6);
         this.hasPlacedSpawner = arg0_m542f179aafc8d2f6.getBoolean("Mob");
      }
   }

   abstract static class NetherBridgePiece extends StructurePiece {
      @Nullable
      protected StructurePiece generateChildRight(
         NetherFortressPieces.StartPiece arg0_m1adc7e53b8e37f46,
         StructurePieceAccessor arg1_m1adc7e53b8e37f46,
         RandomSource arg2_m1adc7e53b8e37f46,
         int arg3_m1adc7e53b8e37f46,
         int arg4_m1adc7e53b8e37f46,
         boolean arg5_m1adc7e53b8e37f46
      ) {
         Direction local7_1_m1adc7e53b8e37f46 = this.getOrientation();
         if (local7_1_m1adc7e53b8e37f46 != null) {
            switch (local7_1_m1adc7e53b8e37f46) {
               case NORTH:
                  return this.generateAndAddPiece(
                     arg0_m1adc7e53b8e37f46,
                     arg1_m1adc7e53b8e37f46,
                     arg2_m1adc7e53b8e37f46,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY() + arg3_m1adc7e53b8e37f46,
                     this.boundingBox.minZ() + arg4_m1adc7e53b8e37f46,
                     Direction.EAST,
                     this.getGenDepth(),
                     arg5_m1adc7e53b8e37f46
                  );
               case SOUTH:
                  return this.generateAndAddPiece(
                     arg0_m1adc7e53b8e37f46,
                     arg1_m1adc7e53b8e37f46,
                     arg2_m1adc7e53b8e37f46,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY() + arg3_m1adc7e53b8e37f46,
                     this.boundingBox.minZ() + arg4_m1adc7e53b8e37f46,
                     Direction.EAST,
                     this.getGenDepth(),
                     arg5_m1adc7e53b8e37f46
                  );
               case WEST:
                  return this.generateAndAddPiece(
                     arg0_m1adc7e53b8e37f46,
                     arg1_m1adc7e53b8e37f46,
                     arg2_m1adc7e53b8e37f46,
                     this.boundingBox.minX() + arg4_m1adc7e53b8e37f46,
                     this.boundingBox.minY() + arg3_m1adc7e53b8e37f46,
                     this.boundingBox.maxZ() + 1,
                     Direction.SOUTH,
                     this.getGenDepth(),
                     arg5_m1adc7e53b8e37f46
                  );
               case EAST:
                  return this.generateAndAddPiece(
                     arg0_m1adc7e53b8e37f46,
                     arg1_m1adc7e53b8e37f46,
                     arg2_m1adc7e53b8e37f46,
                     this.boundingBox.minX() + arg4_m1adc7e53b8e37f46,
                     this.boundingBox.minY() + arg3_m1adc7e53b8e37f46,
                     this.boundingBox.maxZ() + 1,
                     Direction.SOUTH,
                     this.getGenDepth(),
                     arg5_m1adc7e53b8e37f46
                  );
            }
         }

         return null;
      }

      protected NetherBridgePiece(StructurePieceType arg0_m8407ee365c32b1e1, int arg1_m8407ee365c32b1e1, BoundingBox arg2_m8407ee365c32b1e1) {
         super(arg0_m8407ee365c32b1e1, arg1_m8407ee365c32b1e1, arg2_m8407ee365c32b1e1);
      }

      public NetherBridgePiece(StructurePieceType arg0_m5afd0f4842c4c15f, CompoundTag arg1_m5afd0f4842c4c15f) {
         super(arg0_m5afd0f4842c4c15f, arg1_m5afd0f4842c4c15f);
      }

      @Nullable
      protected StructurePiece generateChildForward(
         NetherFortressPieces.StartPiece arg0_m1f05a552016c2026,
         StructurePieceAccessor arg1_m1f05a552016c2026,
         RandomSource arg2_m1f05a552016c2026,
         int arg3_m1f05a552016c2026,
         int arg4_m1f05a552016c2026,
         boolean arg5_m1f05a552016c2026
      ) {
         Direction local7_1_m1f05a552016c2026 = this.getOrientation();
         if (local7_1_m1f05a552016c2026 != null) {
            switch (local7_1_m1f05a552016c2026) {
               case NORTH:
                  return this.generateAndAddPiece(
                     arg0_m1f05a552016c2026,
                     arg1_m1f05a552016c2026,
                     arg2_m1f05a552016c2026,
                     this.boundingBox.minX() + arg3_m1f05a552016c2026,
                     this.boundingBox.minY() + arg4_m1f05a552016c2026,
                     this.boundingBox.minZ() - 1,
                     local7_1_m1f05a552016c2026,
                     this.getGenDepth(),
                     arg5_m1f05a552016c2026
                  );
               case SOUTH:
                  return this.generateAndAddPiece(
                     arg0_m1f05a552016c2026,
                     arg1_m1f05a552016c2026,
                     arg2_m1f05a552016c2026,
                     this.boundingBox.minX() + arg3_m1f05a552016c2026,
                     this.boundingBox.minY() + arg4_m1f05a552016c2026,
                     this.boundingBox.maxZ() + 1,
                     local7_1_m1f05a552016c2026,
                     this.getGenDepth(),
                     arg5_m1f05a552016c2026
                  );
               case WEST:
                  return this.generateAndAddPiece(
                     arg0_m1f05a552016c2026,
                     arg1_m1f05a552016c2026,
                     arg2_m1f05a552016c2026,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY() + arg4_m1f05a552016c2026,
                     this.boundingBox.minZ() + arg3_m1f05a552016c2026,
                     local7_1_m1f05a552016c2026,
                     this.getGenDepth(),
                     arg5_m1f05a552016c2026
                  );
               case EAST:
                  return this.generateAndAddPiece(
                     arg0_m1f05a552016c2026,
                     arg1_m1f05a552016c2026,
                     arg2_m1f05a552016c2026,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY() + arg4_m1f05a552016c2026,
                     this.boundingBox.minZ() + arg3_m1f05a552016c2026,
                     local7_1_m1f05a552016c2026,
                     this.getGenDepth(),
                     arg5_m1f05a552016c2026
                  );
            }
         }

         return null;
      }

      private StructurePiece generateAndAddPiece(
         NetherFortressPieces.StartPiece arg0_m765e47357bcbb11e,
         StructurePieceAccessor arg1_m765e47357bcbb11e,
         RandomSource arg2_m765e47357bcbb11e,
         int arg3_m765e47357bcbb11e,
         int arg4_m765e47357bcbb11e,
         int arg5_m765e47357bcbb11e,
         @Nullable Direction arg6_m765e47357bcbb11e,
         int arg7_m765e47357bcbb11e,
         boolean arg8_m765e47357bcbb11e
      ) {
         if (Math.abs(arg3_m765e47357bcbb11e - arg0_m765e47357bcbb11e.getBoundingBox().minX()) <= 112
            && Math.abs(arg5_m765e47357bcbb11e - arg0_m765e47357bcbb11e.getBoundingBox().minZ()) <= 112) {
            List<NetherFortressPieces.PieceWeight> local10_1_m765e47357bcbb11e = arg0_m765e47357bcbb11e.availableBridgePieces;
            if (arg8_m765e47357bcbb11e) {
               local10_1_m765e47357bcbb11e = arg0_m765e47357bcbb11e.availableCastlePieces;
            }

            StructurePiece local11_3_m765e47357bcbb11e = this.generatePiece(
               arg0_m765e47357bcbb11e,
               local10_1_m765e47357bcbb11e,
               arg1_m765e47357bcbb11e,
               arg2_m765e47357bcbb11e,
               arg3_m765e47357bcbb11e,
               arg4_m765e47357bcbb11e,
               arg5_m765e47357bcbb11e,
               arg6_m765e47357bcbb11e,
               arg7_m765e47357bcbb11e + 1
            );
            if (local11_3_m765e47357bcbb11e != null) {
               arg1_m765e47357bcbb11e.addPiece(local11_3_m765e47357bcbb11e);
               arg0_m765e47357bcbb11e.pendingChildren.add(local11_3_m765e47357bcbb11e);
            }

            return local11_3_m765e47357bcbb11e;
         } else {
            return NetherFortressPieces.BridgeEndFiller.createPiece(
               arg1_m765e47357bcbb11e,
               arg2_m765e47357bcbb11e,
               arg3_m765e47357bcbb11e,
               arg4_m765e47357bcbb11e,
               arg5_m765e47357bcbb11e,
               arg6_m765e47357bcbb11e,
               arg7_m765e47357bcbb11e
            );
         }
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m1961663d3d01b73f, CompoundTag arg1_m1961663d3d01b73f) {
      }

      @Nullable
      protected StructurePiece generateChildLeft(
         NetherFortressPieces.StartPiece arg0_mbdf42127cebbc462,
         StructurePieceAccessor arg1_mbdf42127cebbc462,
         RandomSource arg2_mbdf42127cebbc462,
         int arg3_mbdf42127cebbc462,
         int arg4_mbdf42127cebbc462,
         boolean arg5_mbdf42127cebbc462
      ) {
         Direction local7_1_mbdf42127cebbc462 = this.getOrientation();
         if (local7_1_mbdf42127cebbc462 != null) {
            switch (local7_1_mbdf42127cebbc462) {
               case NORTH:
                  return this.generateAndAddPiece(
                     arg0_mbdf42127cebbc462,
                     arg1_mbdf42127cebbc462,
                     arg2_mbdf42127cebbc462,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY() + arg3_mbdf42127cebbc462,
                     this.boundingBox.minZ() + arg4_mbdf42127cebbc462,
                     Direction.WEST,
                     this.getGenDepth(),
                     arg5_mbdf42127cebbc462
                  );
               case SOUTH:
                  return this.generateAndAddPiece(
                     arg0_mbdf42127cebbc462,
                     arg1_mbdf42127cebbc462,
                     arg2_mbdf42127cebbc462,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY() + arg3_mbdf42127cebbc462,
                     this.boundingBox.minZ() + arg4_mbdf42127cebbc462,
                     Direction.WEST,
                     this.getGenDepth(),
                     arg5_mbdf42127cebbc462
                  );
               case WEST:
                  return this.generateAndAddPiece(
                     arg0_mbdf42127cebbc462,
                     arg1_mbdf42127cebbc462,
                     arg2_mbdf42127cebbc462,
                     this.boundingBox.minX() + arg4_mbdf42127cebbc462,
                     this.boundingBox.minY() + arg3_mbdf42127cebbc462,
                     this.boundingBox.minZ() - 1,
                     Direction.NORTH,
                     this.getGenDepth(),
                     arg5_mbdf42127cebbc462
                  );
               case EAST:
                  return this.generateAndAddPiece(
                     arg0_mbdf42127cebbc462,
                     arg1_mbdf42127cebbc462,
                     arg2_mbdf42127cebbc462,
                     this.boundingBox.minX() + arg4_mbdf42127cebbc462,
                     this.boundingBox.minY() + arg3_mbdf42127cebbc462,
                     this.boundingBox.minZ() - 1,
                     Direction.NORTH,
                     this.getGenDepth(),
                     arg5_mbdf42127cebbc462
                  );
            }
         }

         return null;
      }

      protected static boolean isOkBox(BoundingBox arg0_m5ad5ed0dbe05ba64) {
         return arg0_m5ad5ed0dbe05ba64 != null && arg0_m5ad5ed0dbe05ba64.minY() > 10;
      }

      private int updatePieceWeight(List<NetherFortressPieces.PieceWeight> arg0_m9d88d99803a23f9d) {
         boolean local2_1_m9d88d99803a23f9d = false;
         int local3_2_m9d88d99803a23f9d = 0;

         for (NetherFortressPieces.PieceWeight local5_4_m9d88d99803a23f9d : arg0_m9d88d99803a23f9d) {
            if (local5_4_m9d88d99803a23f9d.maxPlaceCount > 0 && local5_4_m9d88d99803a23f9d.placeCount < local5_4_m9d88d99803a23f9d.maxPlaceCount) {
               local2_1_m9d88d99803a23f9d = true;
            }

            local3_2_m9d88d99803a23f9d += local5_4_m9d88d99803a23f9d.weight;
         }

         return local2_1_m9d88d99803a23f9d ? local3_2_m9d88d99803a23f9d : -1;
      }

      private NetherFortressPieces.NetherBridgePiece generatePiece(
         NetherFortressPieces.StartPiece arg0_m43992db0147ddf10,
         List<NetherFortressPieces.PieceWeight> arg1_m43992db0147ddf10,
         StructurePieceAccessor arg2_m43992db0147ddf10,
         RandomSource arg3_m43992db0147ddf10,
         int arg4_m43992db0147ddf10,
         int arg5_m43992db0147ddf10,
         int arg6_m43992db0147ddf10,
         Direction arg7_m43992db0147ddf10,
         int arg8_m43992db0147ddf10
      ) {
         int local10_1_m43992db0147ddf10 = this.updatePieceWeight(arg1_m43992db0147ddf10);
         boolean local11_4_m43992db0147ddf10 = local10_1_m43992db0147ddf10 > 0 && arg8_m43992db0147ddf10 <= 30;
         int local12_5_m43992db0147ddf10 = 0;

         while (local12_5_m43992db0147ddf10 < 5 && local11_4_m43992db0147ddf10) {
            local12_5_m43992db0147ddf10++;
            int local13_6_m43992db0147ddf10 = arg3_m43992db0147ddf10.nextInt(local10_1_m43992db0147ddf10);

            for (NetherFortressPieces.PieceWeight local15_8_m43992db0147ddf10 : arg1_m43992db0147ddf10) {
               local13_6_m43992db0147ddf10 -= local15_8_m43992db0147ddf10.weight;
               if (local13_6_m43992db0147ddf10 < 0) {
                  if (!local15_8_m43992db0147ddf10.doPlace(arg8_m43992db0147ddf10)
                     || local15_8_m43992db0147ddf10 == arg0_m43992db0147ddf10.previousPiece && !local15_8_m43992db0147ddf10.allowInRow) {
                     break;
                  }

                  NetherFortressPieces.NetherBridgePiece local16_10_m43992db0147ddf10 = NetherFortressPieces.findAndCreateBridgePieceFactory(
                     local15_8_m43992db0147ddf10,
                     arg2_m43992db0147ddf10,
                     arg3_m43992db0147ddf10,
                     arg4_m43992db0147ddf10,
                     arg5_m43992db0147ddf10,
                     arg6_m43992db0147ddf10,
                     arg7_m43992db0147ddf10,
                     arg8_m43992db0147ddf10
                  );
                  if (local16_10_m43992db0147ddf10 != null) {
                     local15_8_m43992db0147ddf10.placeCount++;
                     arg0_m43992db0147ddf10.previousPiece = local15_8_m43992db0147ddf10;
                     if (!local15_8_m43992db0147ddf10.isValid()) {
                        arg1_m43992db0147ddf10.remove(local15_8_m43992db0147ddf10);
                     }

                     return local16_10_m43992db0147ddf10;
                  }
               }
            }
         }

         return NetherFortressPieces.BridgeEndFiller.createPiece(
            arg2_m43992db0147ddf10,
            arg3_m43992db0147ddf10,
            arg4_m43992db0147ddf10,
            arg5_m43992db0147ddf10,
            arg6_m43992db0147ddf10,
            arg7_m43992db0147ddf10,
            arg8_m43992db0147ddf10
         );
      }
   }

   static class PieceWeight {
      public final Class<? extends NetherFortressPieces.NetherBridgePiece> pieceClass;
      public final int weight;
      public int placeCount;
      public final int maxPlaceCount;
      public final boolean allowInRow;

      public boolean isValid() {
         return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
      }

      public PieceWeight(Class<? extends NetherFortressPieces.NetherBridgePiece> arg0_m797e63c3fcad38ac, int arg1_m797e63c3fcad38ac, int arg2_m797e63c3fcad38ac) {
         this(arg0_m797e63c3fcad38ac, arg1_m797e63c3fcad38ac, arg2_m797e63c3fcad38ac, false);
      }

      public PieceWeight(
         Class<? extends NetherFortressPieces.NetherBridgePiece> arg0_m7b756737cc86aaca,
         int arg1_m7b756737cc86aaca,
         int arg2_m7b756737cc86aaca,
         boolean arg3_m7b756737cc86aaca
      ) {
         this.pieceClass = arg0_m7b756737cc86aaca;
         this.weight = arg1_m7b756737cc86aaca;
         this.maxPlaceCount = arg2_m7b756737cc86aaca;
         this.allowInRow = arg3_m7b756737cc86aaca;
      }

      public boolean doPlace(int arg0_md278c40c6c01143d) {
         return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
      }
   }

   public static class RoomCrossing extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 7;
      private static final int HEIGHT = 9;
      private static final int DEPTH = 7;

      public RoomCrossing(CompoundTag arg0_mbbb7b3babe2f35c1) {
         super(StructurePieceType.NETHER_FORTRESS_ROOM_CROSSING, arg0_mbbb7b3babe2f35c1);
      }

      public RoomCrossing(int arg0_ma3d2c060a43a3e16, BoundingBox arg1_ma3d2c060a43a3e16, Direction arg2_ma3d2c060a43a3e16) {
         super(StructurePieceType.NETHER_FORTRESS_ROOM_CROSSING, arg0_ma3d2c060a43a3e16, arg1_ma3d2c060a43a3e16);
         this.setOrientation(arg2_ma3d2c060a43a3e16);
      }

      public static NetherFortressPieces.RoomCrossing createPiece(
         StructurePieceAccessor arg0_mf7f590b55b3b5365,
         int arg1_mf7f590b55b3b5365,
         int arg2_mf7f590b55b3b5365,
         int arg3_mf7f590b55b3b5365,
         Direction arg4_mf7f590b55b3b5365,
         int arg5_mf7f590b55b3b5365
      ) {
         BoundingBox local6_1_mf7f590b55b3b5365 = BoundingBox.orientBox(
            arg1_mf7f590b55b3b5365, arg2_mf7f590b55b3b5365, arg3_mf7f590b55b3b5365, -2, 0, 0, 7, 9, 7, arg4_mf7f590b55b3b5365
         );
         return isOkBox(local6_1_mf7f590b55b3b5365) && arg0_mf7f590b55b3b5365.findCollisionPiece(local6_1_mf7f590b55b3b5365) == null
            ? new NetherFortressPieces.RoomCrossing(arg5_mf7f590b55b3b5365, local6_1_mf7f590b55b3b5365, arg4_mf7f590b55b3b5365)
            : null;
      }

      @Override
      public void addChildren(StructurePiece arg0_mc63dda6b2175de13, StructurePieceAccessor arg1_mc63dda6b2175de13, RandomSource arg2_mc63dda6b2175de13) {
         this.generateChildForward((NetherFortressPieces.StartPiece)arg0_mc63dda6b2175de13, arg1_mc63dda6b2175de13, arg2_mc63dda6b2175de13, 2, 0, false);
         this.generateChildLeft((NetherFortressPieces.StartPiece)arg0_mc63dda6b2175de13, arg1_mc63dda6b2175de13, arg2_mc63dda6b2175de13, 0, 2, false);
         this.generateChildRight((NetherFortressPieces.StartPiece)arg0_mc63dda6b2175de13, arg1_mc63dda6b2175de13, arg2_mc63dda6b2175de13, 0, 2, false);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m33bf7bf68d5dd945,
         StructureManager arg1_m33bf7bf68d5dd945,
         ChunkGenerator arg2_m33bf7bf68d5dd945,
         RandomSource arg3_m33bf7bf68d5dd945,
         BoundingBox arg4_m33bf7bf68d5dd945,
         ChunkPos arg5_m33bf7bf68d5dd945,
         BlockPos arg6_m33bf7bf68d5dd945
      ) {
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            0,
            0,
            0,
            6,
            1,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945, arg4_m33bf7bf68d5dd945, 0, 2, 0, 6, 7, 6, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            0,
            2,
            0,
            1,
            6,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            0,
            2,
            6,
            1,
            6,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            5,
            2,
            0,
            6,
            6,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            5,
            2,
            6,
            6,
            6,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            0,
            2,
            0,
            0,
            6,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            0,
            2,
            5,
            0,
            6,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            6,
            2,
            0,
            6,
            6,
            1,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            6,
            2,
            5,
            6,
            6,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         BlockState local8_1_m33bf7bf68d5dd945 = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_m33bf7bf68d5dd945 = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            2,
            6,
            0,
            4,
            6,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m33bf7bf68d5dd945, arg4_m33bf7bf68d5dd945, 2, 5, 0, 4, 5, 0, local8_1_m33bf7bf68d5dd945, local8_1_m33bf7bf68d5dd945, false);
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            2,
            6,
            6,
            4,
            6,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m33bf7bf68d5dd945, arg4_m33bf7bf68d5dd945, 2, 5, 6, 4, 5, 6, local8_1_m33bf7bf68d5dd945, local8_1_m33bf7bf68d5dd945, false);
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            0,
            6,
            2,
            0,
            6,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m33bf7bf68d5dd945, arg4_m33bf7bf68d5dd945, 0, 5, 2, 0, 5, 4, local9_2_m33bf7bf68d5dd945, local9_2_m33bf7bf68d5dd945, false);
         this.generateBox(
            arg0_m33bf7bf68d5dd945,
            arg4_m33bf7bf68d5dd945,
            6,
            6,
            2,
            6,
            6,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m33bf7bf68d5dd945, arg4_m33bf7bf68d5dd945, 6, 5, 2, 6, 5, 4, local9_2_m33bf7bf68d5dd945, local9_2_m33bf7bf68d5dd945, false);

         for (int local10_3_m33bf7bf68d5dd945 = 0; local10_3_m33bf7bf68d5dd945 <= 6; local10_3_m33bf7bf68d5dd945++) {
            for (int local11_4_m33bf7bf68d5dd945 = 0; local11_4_m33bf7bf68d5dd945 <= 6; local11_4_m33bf7bf68d5dd945++) {
               this.fillColumnDown(
                  arg0_m33bf7bf68d5dd945,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_3_m33bf7bf68d5dd945,
                  -1,
                  local11_4_m33bf7bf68d5dd945,
                  arg4_m33bf7bf68d5dd945
               );
            }
         }
      }
   }

   public static class StairsRoom extends NetherFortressPieces.NetherBridgePiece {
      private static final int WIDTH = 7;
      private static final int HEIGHT = 11;
      private static final int DEPTH = 7;

      public StairsRoom(CompoundTag arg0_mc32dc5670a4993d4) {
         super(StructurePieceType.NETHER_FORTRESS_STAIRS_ROOM, arg0_mc32dc5670a4993d4);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m7f4d15ecf26a336f,
         StructureManager arg1_m7f4d15ecf26a336f,
         ChunkGenerator arg2_m7f4d15ecf26a336f,
         RandomSource arg3_m7f4d15ecf26a336f,
         BoundingBox arg4_m7f4d15ecf26a336f,
         ChunkPos arg5_m7f4d15ecf26a336f,
         BlockPos arg6_m7f4d15ecf26a336f
      ) {
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            0,
            0,
            0,
            6,
            1,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f, arg4_m7f4d15ecf26a336f, 0, 2, 0, 6, 10, 6, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            0,
            2,
            0,
            1,
            8,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            5,
            2,
            0,
            6,
            8,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            0,
            2,
            1,
            0,
            8,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            6,
            2,
            1,
            6,
            8,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            1,
            2,
            6,
            5,
            8,
            6,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         BlockState local8_1_m7f4d15ecf26a336f = Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true).setValue(FenceBlock.EAST, true);
         BlockState local9_2_m7f4d15ecf26a336f = Blocks.NETHER_BRICK_FENCE
            .defaultBlockState()
            .setValue(FenceBlock.NORTH, true)
            .setValue(FenceBlock.SOUTH, true);
         this.generateBox(arg0_m7f4d15ecf26a336f, arg4_m7f4d15ecf26a336f, 0, 3, 2, 0, 5, 4, local9_2_m7f4d15ecf26a336f, local9_2_m7f4d15ecf26a336f, false);
         this.generateBox(arg0_m7f4d15ecf26a336f, arg4_m7f4d15ecf26a336f, 6, 3, 2, 6, 5, 2, local9_2_m7f4d15ecf26a336f, local9_2_m7f4d15ecf26a336f, false);
         this.generateBox(arg0_m7f4d15ecf26a336f, arg4_m7f4d15ecf26a336f, 6, 3, 4, 6, 5, 4, local9_2_m7f4d15ecf26a336f, local9_2_m7f4d15ecf26a336f, false);
         this.placeBlock(arg0_m7f4d15ecf26a336f, Blocks.NETHER_BRICKS.defaultBlockState(), 5, 2, 5, arg4_m7f4d15ecf26a336f);
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            4,
            2,
            5,
            4,
            3,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            3,
            2,
            5,
            3,
            4,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            2,
            2,
            5,
            2,
            5,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            1,
            2,
            5,
            1,
            6,
            5,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            1,
            7,
            1,
            5,
            7,
            4,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f, arg4_m7f4d15ecf26a336f, 6, 8, 2, 6, 8, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false
         );
         this.generateBox(
            arg0_m7f4d15ecf26a336f,
            arg4_m7f4d15ecf26a336f,
            2,
            6,
            0,
            4,
            8,
            0,
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.NETHER_BRICKS.defaultBlockState(),
            false
         );
         this.generateBox(arg0_m7f4d15ecf26a336f, arg4_m7f4d15ecf26a336f, 2, 5, 0, 4, 5, 0, local8_1_m7f4d15ecf26a336f, local8_1_m7f4d15ecf26a336f, false);

         for (int local10_3_m7f4d15ecf26a336f = 0; local10_3_m7f4d15ecf26a336f <= 6; local10_3_m7f4d15ecf26a336f++) {
            for (int local11_4_m7f4d15ecf26a336f = 0; local11_4_m7f4d15ecf26a336f <= 6; local11_4_m7f4d15ecf26a336f++) {
               this.fillColumnDown(
                  arg0_m7f4d15ecf26a336f,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  local10_3_m7f4d15ecf26a336f,
                  -1,
                  local11_4_m7f4d15ecf26a336f,
                  arg4_m7f4d15ecf26a336f
               );
            }
         }
      }

      public StairsRoom(int arg0_ma5798adc7159ec78, BoundingBox arg1_ma5798adc7159ec78, Direction arg2_ma5798adc7159ec78) {
         super(StructurePieceType.NETHER_FORTRESS_STAIRS_ROOM, arg0_ma5798adc7159ec78, arg1_ma5798adc7159ec78);
         this.setOrientation(arg2_ma5798adc7159ec78);
      }

      public static NetherFortressPieces.StairsRoom createPiece(
         StructurePieceAccessor arg0_m856fcee83ab3990f,
         int arg1_m856fcee83ab3990f,
         int arg2_m856fcee83ab3990f,
         int arg3_m856fcee83ab3990f,
         int arg4_m856fcee83ab3990f,
         Direction arg5_m856fcee83ab3990f
      ) {
         BoundingBox local6_1_m856fcee83ab3990f = BoundingBox.orientBox(
            arg1_m856fcee83ab3990f, arg2_m856fcee83ab3990f, arg3_m856fcee83ab3990f, -2, 0, 0, 7, 11, 7, arg5_m856fcee83ab3990f
         );
         return isOkBox(local6_1_m856fcee83ab3990f) && arg0_m856fcee83ab3990f.findCollisionPiece(local6_1_m856fcee83ab3990f) == null
            ? new NetherFortressPieces.StairsRoom(arg4_m856fcee83ab3990f, local6_1_m856fcee83ab3990f, arg5_m856fcee83ab3990f)
            : null;
      }

      @Override
      public void addChildren(StructurePiece arg0_m2a1953b5207c84e1, StructurePieceAccessor arg1_m2a1953b5207c84e1, RandomSource arg2_m2a1953b5207c84e1) {
         this.generateChildRight((NetherFortressPieces.StartPiece)arg0_m2a1953b5207c84e1, arg1_m2a1953b5207c84e1, arg2_m2a1953b5207c84e1, 6, 2, false);
      }
   }

   public static class StartPiece extends NetherFortressPieces.BridgeCrossing {
      public NetherFortressPieces.PieceWeight previousPiece;
      public List<NetherFortressPieces.PieceWeight> availableBridgePieces;
      public List<NetherFortressPieces.PieceWeight> availableCastlePieces;
      public final List<StructurePiece> pendingChildren = Lists.newArrayList();

      public StartPiece(RandomSource arg0_m95f3bbe3919aa8cf, int arg1_m95f3bbe3919aa8cf, int arg2_m95f3bbe3919aa8cf) {
         super(arg1_m95f3bbe3919aa8cf, arg2_m95f3bbe3919aa8cf, getRandomHorizontalDirection(arg0_m95f3bbe3919aa8cf));
         this.availableBridgePieces = Lists.newArrayList();

         for (NetherFortressPieces.PieceWeight local7_2_m95f3bbe3919aa8cf : NetherFortressPieces.BRIDGE_PIECE_WEIGHTS) {
            local7_2_m95f3bbe3919aa8cf.placeCount = 0;
            this.availableBridgePieces.add(local7_2_m95f3bbe3919aa8cf);
         }

         this.availableCastlePieces = Lists.newArrayList();

         for (NetherFortressPieces.PieceWeight local7_6_m95f3bbe3919aa8cf : NetherFortressPieces.CASTLE_PIECE_WEIGHTS) {
            local7_6_m95f3bbe3919aa8cf.placeCount = 0;
            this.availableCastlePieces.add(local7_6_m95f3bbe3919aa8cf);
         }
      }

      public StartPiece(CompoundTag arg0_mfb48f63d22d7156c) {
         super(StructurePieceType.NETHER_FORTRESS_START, arg0_mfb48f63d22d7156c);
      }
   }
}
