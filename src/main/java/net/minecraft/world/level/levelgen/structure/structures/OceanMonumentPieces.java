package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class OceanMonumentPieces {
   private OceanMonumentPieces() {
   }

   static class FitDoubleXRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         return var1.hasOpening[Direction.EAST.get3DDataValue()] && !var1.connections[Direction.EAST.get3DDataValue()].claimed;
      }

      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         var2.claimed = true;
         var2.connections[Direction.EAST.get3DDataValue()].claimed = true;
         return new OceanMonumentPieces.OceanMonumentDoubleXRoom(var1, var2);
      }
   }

   static class FitDoubleXYRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         var2.claimed = true;
         var2.connections[Direction.EAST.get3DDataValue()].claimed = true;
         var2.connections[Direction.UP.get3DDataValue()].claimed = true;
         var2.connections[Direction.EAST.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
         return new OceanMonumentPieces.OceanMonumentDoubleXYRoom(var1, var2);
      }

      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         if (var1.hasOpening[Direction.EAST.get3DDataValue()]
            && !var1.connections[Direction.EAST.get3DDataValue()].claimed
            && var1.hasOpening[Direction.UP.get3DDataValue()]
            && !var1.connections[Direction.UP.get3DDataValue()].claimed) {
            OceanMonumentPieces.RoomDefinition var2 = var1.connections[Direction.EAST.get3DDataValue()];
            return var2.hasOpening[Direction.UP.get3DDataValue()] && !var2.connections[Direction.UP.get3DDataValue()].claimed;
         } else {
            return false;
         }
      }
   }

   static class FitDoubleYRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         return var1.hasOpening[Direction.UP.get3DDataValue()] && !var1.connections[Direction.UP.get3DDataValue()].claimed;
      }

      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         var2.claimed = true;
         var2.connections[Direction.UP.get3DDataValue()].claimed = true;
         return new OceanMonumentPieces.OceanMonumentDoubleYRoom(var1, var2);
      }
   }

   static class FitDoubleYZRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         if (var1.hasOpening[Direction.NORTH.get3DDataValue()]
            && !var1.connections[Direction.NORTH.get3DDataValue()].claimed
            && var1.hasOpening[Direction.UP.get3DDataValue()]
            && !var1.connections[Direction.UP.get3DDataValue()].claimed) {
            OceanMonumentPieces.RoomDefinition var2 = var1.connections[Direction.NORTH.get3DDataValue()];
            return var2.hasOpening[Direction.UP.get3DDataValue()] && !var2.connections[Direction.UP.get3DDataValue()].claimed;
         } else {
            return false;
         }
      }

      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         var2.claimed = true;
         var2.connections[Direction.NORTH.get3DDataValue()].claimed = true;
         var2.connections[Direction.UP.get3DDataValue()].claimed = true;
         var2.connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
         return new OceanMonumentPieces.OceanMonumentDoubleYZRoom(var1, var2);
      }
   }

   static class FitDoubleZRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         return var1.hasOpening[Direction.NORTH.get3DDataValue()] && !var1.connections[Direction.NORTH.get3DDataValue()].claimed;
      }

      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         OceanMonumentPieces.RoomDefinition var4 = var2;
         if (!var2.hasOpening[Direction.NORTH.get3DDataValue()] || var2.connections[Direction.NORTH.get3DDataValue()].claimed) {
            var4 = var2.connections[Direction.SOUTH.get3DDataValue()];
         }

         var4.claimed = true;
         var4.connections[Direction.NORTH.get3DDataValue()].claimed = true;
         return new OceanMonumentPieces.OceanMonumentDoubleZRoom(var1, var4);
      }
   }

   static class FitSimpleRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         return true;
      }

      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         var2.claimed = true;
         return new OceanMonumentPieces.OceanMonumentSimpleRoom(var1, var2, var3);
      }
   }

   static class FitSimpleTopRoom implements OceanMonumentPieces.MonumentRoomFitter {
      @Override
      public OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3) {
         var2.claimed = true;
         return new OceanMonumentPieces.OceanMonumentSimpleTopRoom(var1, var2);
      }

      @Override
      public boolean fits(OceanMonumentPieces.RoomDefinition var1) {
         return !var1.hasOpening[Direction.WEST.get3DDataValue()]
            && !var1.hasOpening[Direction.EAST.get3DDataValue()]
            && !var1.hasOpening[Direction.NORTH.get3DDataValue()]
            && !var1.hasOpening[Direction.SOUTH.get3DDataValue()]
            && !var1.hasOpening[Direction.UP.get3DDataValue()];
      }
   }

   public static class MonumentBuilding extends OceanMonumentPieces.OceanMonumentPiece {
      private static final int WIDTH = 58;
      private static final int HEIGHT = 22;
      private static final int DEPTH = 58;
      public static final int BIOME_RANGE_CHECK = 29;
      private static final int TOP_POSITION = 61;
      private OceanMonumentPieces.RoomDefinition sourceRoom;
      private OceanMonumentPieces.RoomDefinition coreRoom;
      private final List<OceanMonumentPieces.OceanMonumentPiece> childPieces = Lists.newArrayList();

      private void generateEntranceWall(WorldGenLevel arg0_m1d9175d80a6e0bfe, RandomSource arg1_m1d9175d80a6e0bfe, BoundingBox arg2_m1d9175d80a6e0bfe) {
         if (this.chunkIntersects(arg2_m1d9175d80a6e0bfe, 15, 20, 42, 21)) {
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 15, 0, 21, 42, 0, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 26, 1, 21, 31, 3, 21);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 21, 12, 21, 36, 12, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 17, 11, 21, 40, 11, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 16, 10, 21, 41, 10, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 15, 7, 21, 42, 9, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 16, 6, 21, 41, 6, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 17, 5, 21, 40, 5, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 21, 4, 21, 36, 4, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 22, 3, 21, 26, 3, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 31, 3, 21, 35, 3, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 23, 2, 21, 25, 2, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 32, 2, 21, 34, 2, 21, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 28, 4, 20, 29, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_LIGHT, 27, 3, 21, arg2_m1d9175d80a6e0bfe);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_LIGHT, 30, 3, 21, arg2_m1d9175d80a6e0bfe);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_LIGHT, 26, 2, 21, arg2_m1d9175d80a6e0bfe);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_LIGHT, 31, 2, 21, arg2_m1d9175d80a6e0bfe);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_LIGHT, 25, 1, 21, arg2_m1d9175d80a6e0bfe);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_LIGHT, 32, 1, 21, arg2_m1d9175d80a6e0bfe);

            for (int local4_1_m1d9175d80a6e0bfe = 0; local4_1_m1d9175d80a6e0bfe < 7; local4_1_m1d9175d80a6e0bfe++) {
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 28 - local4_1_m1d9175d80a6e0bfe, 6 + local4_1_m1d9175d80a6e0bfe, 21, arg2_m1d9175d80a6e0bfe);
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 29 + local4_1_m1d9175d80a6e0bfe, 6 + local4_1_m1d9175d80a6e0bfe, 21, arg2_m1d9175d80a6e0bfe);
            }

            for (int local4_3_m1d9175d80a6e0bfe = 0; local4_3_m1d9175d80a6e0bfe < 4; local4_3_m1d9175d80a6e0bfe++) {
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 28 - local4_3_m1d9175d80a6e0bfe, 9 + local4_3_m1d9175d80a6e0bfe, 21, arg2_m1d9175d80a6e0bfe);
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 29 + local4_3_m1d9175d80a6e0bfe, 9 + local4_3_m1d9175d80a6e0bfe, 21, arg2_m1d9175d80a6e0bfe);
            }

            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 28, 12, 21, arg2_m1d9175d80a6e0bfe);
            this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 29, 12, 21, arg2_m1d9175d80a6e0bfe);

            for (int local4_5_m1d9175d80a6e0bfe = 0; local4_5_m1d9175d80a6e0bfe < 3; local4_5_m1d9175d80a6e0bfe++) {
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 22 - local4_5_m1d9175d80a6e0bfe * 2, 8, 21, arg2_m1d9175d80a6e0bfe);
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 22 - local4_5_m1d9175d80a6e0bfe * 2, 9, 21, arg2_m1d9175d80a6e0bfe);
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 35 + local4_5_m1d9175d80a6e0bfe * 2, 8, 21, arg2_m1d9175d80a6e0bfe);
               this.placeBlock(arg0_m1d9175d80a6e0bfe, BASE_BLACK, 35 + local4_5_m1d9175d80a6e0bfe * 2, 9, 21, arg2_m1d9175d80a6e0bfe);
            }

            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 15, 13, 21, 42, 15, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 15, 1, 21, 15, 6, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 16, 1, 21, 16, 5, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 17, 1, 21, 20, 4, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 21, 1, 21, 21, 3, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 22, 1, 21, 22, 2, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 23, 1, 21, 24, 1, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 42, 1, 21, 42, 6, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 41, 1, 21, 41, 5, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 37, 1, 21, 40, 4, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 36, 1, 21, 36, 3, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 33, 1, 21, 34, 1, 21);
            this.generateWaterBox(arg0_m1d9175d80a6e0bfe, arg2_m1d9175d80a6e0bfe, 35, 1, 21, 35, 2, 21);
         }
      }

      private void generateLowerWall(WorldGenLevel arg0_me606df18f5e9bedd, RandomSource arg1_me606df18f5e9bedd, BoundingBox arg2_me606df18f5e9bedd) {
         if (this.chunkIntersects(arg2_me606df18f5e9bedd, 0, 21, 6, 58)) {
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 0, 0, 21, 6, 0, 57, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 0, 1, 21, 6, 7, 57);
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 4, 4, 21, 6, 4, 53, BASE_GRAY, BASE_GRAY, false);

            for (int local4_1_me606df18f5e9bedd = 0; local4_1_me606df18f5e9bedd < 4; local4_1_me606df18f5e9bedd++) {
               this.generateBox(
                  arg0_me606df18f5e9bedd,
                  arg2_me606df18f5e9bedd,
                  local4_1_me606df18f5e9bedd,
                  local4_1_me606df18f5e9bedd + 1,
                  21,
                  local4_1_me606df18f5e9bedd,
                  local4_1_me606df18f5e9bedd + 1,
                  57 - local4_1_me606df18f5e9bedd,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_3_me606df18f5e9bedd = 23; local4_3_me606df18f5e9bedd < 53; local4_3_me606df18f5e9bedd += 3) {
               this.placeBlock(arg0_me606df18f5e9bedd, DOT_DECO_DATA, 5, 5, local4_3_me606df18f5e9bedd, arg2_me606df18f5e9bedd);
            }

            this.placeBlock(arg0_me606df18f5e9bedd, DOT_DECO_DATA, 5, 5, 52, arg2_me606df18f5e9bedd);

            for (int local4_5_me606df18f5e9bedd = 0; local4_5_me606df18f5e9bedd < 4; local4_5_me606df18f5e9bedd++) {
               this.generateBox(
                  arg0_me606df18f5e9bedd,
                  arg2_me606df18f5e9bedd,
                  local4_5_me606df18f5e9bedd,
                  local4_5_me606df18f5e9bedd + 1,
                  21,
                  local4_5_me606df18f5e9bedd,
                  local4_5_me606df18f5e9bedd + 1,
                  57 - local4_5_me606df18f5e9bedd,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 4, 1, 52, 6, 3, 52, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 5, 1, 51, 5, 3, 53, BASE_GRAY, BASE_GRAY, false);
         }

         if (this.chunkIntersects(arg2_me606df18f5e9bedd, 51, 21, 58, 58)) {
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 51, 0, 21, 57, 0, 57, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 51, 1, 21, 57, 7, 57);
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 51, 4, 21, 53, 4, 53, BASE_GRAY, BASE_GRAY, false);

            for (int local4_8_me606df18f5e9bedd = 0; local4_8_me606df18f5e9bedd < 4; local4_8_me606df18f5e9bedd++) {
               this.generateBox(
                  arg0_me606df18f5e9bedd,
                  arg2_me606df18f5e9bedd,
                  57 - local4_8_me606df18f5e9bedd,
                  local4_8_me606df18f5e9bedd + 1,
                  21,
                  57 - local4_8_me606df18f5e9bedd,
                  local4_8_me606df18f5e9bedd + 1,
                  57 - local4_8_me606df18f5e9bedd,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_10_me606df18f5e9bedd = 23; local4_10_me606df18f5e9bedd < 53; local4_10_me606df18f5e9bedd += 3) {
               this.placeBlock(arg0_me606df18f5e9bedd, DOT_DECO_DATA, 52, 5, local4_10_me606df18f5e9bedd, arg2_me606df18f5e9bedd);
            }

            this.placeBlock(arg0_me606df18f5e9bedd, DOT_DECO_DATA, 52, 5, 52, arg2_me606df18f5e9bedd);
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 51, 1, 52, 53, 3, 52, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 52, 1, 51, 52, 3, 53, BASE_GRAY, BASE_GRAY, false);
         }

         if (this.chunkIntersects(arg2_me606df18f5e9bedd, 0, 51, 57, 57)) {
            this.generateBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 7, 0, 51, 50, 0, 57, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_me606df18f5e9bedd, arg2_me606df18f5e9bedd, 7, 1, 51, 50, 10, 57);

            for (int local4_13_me606df18f5e9bedd = 0; local4_13_me606df18f5e9bedd < 4; local4_13_me606df18f5e9bedd++) {
               this.generateBox(
                  arg0_me606df18f5e9bedd,
                  arg2_me606df18f5e9bedd,
                  local4_13_me606df18f5e9bedd + 1,
                  local4_13_me606df18f5e9bedd + 1,
                  57 - local4_13_me606df18f5e9bedd,
                  56 - local4_13_me606df18f5e9bedd,
                  local4_13_me606df18f5e9bedd + 1,
                  57 - local4_13_me606df18f5e9bedd,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }
         }
      }

      public MonumentBuilding(RandomSource arg0_ma522f84f2736f18f, int arg1_ma522f84f2736f18f, int arg2_ma522f84f2736f18f, Direction arg3_ma522f84f2736f18f) {
         super(
            StructurePieceType.OCEAN_MONUMENT_BUILDING,
            arg3_ma522f84f2736f18f,
            0,
            makeBoundingBox(arg1_ma522f84f2736f18f, 39, arg2_ma522f84f2736f18f, arg3_ma522f84f2736f18f, 58, 23, 58)
         );
         this.setOrientation(arg3_ma522f84f2736f18f);
         List<OceanMonumentPieces.RoomDefinition> local5_1_ma522f84f2736f18f = this.generateRoomGraph(arg0_ma522f84f2736f18f);
         this.sourceRoom.claimed = true;
         this.childPieces.add(new OceanMonumentPieces.OceanMonumentEntryRoom(arg3_ma522f84f2736f18f, this.sourceRoom));
         this.childPieces.add(new OceanMonumentPieces.OceanMonumentCoreRoom(arg3_ma522f84f2736f18f, this.coreRoom));
         List<OceanMonumentPieces.MonumentRoomFitter> local6_2_ma522f84f2736f18f = Lists.newArrayList();
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitDoubleXYRoom());
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitDoubleYZRoom());
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitDoubleZRoom());
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitDoubleXRoom());
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitDoubleYRoom());
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitSimpleTopRoom());
         local6_2_ma522f84f2736f18f.add(new OceanMonumentPieces.FitSimpleRoom());

         for (OceanMonumentPieces.RoomDefinition local8_4_ma522f84f2736f18f : local5_1_ma522f84f2736f18f) {
            if (!local8_4_ma522f84f2736f18f.claimed && !local8_4_ma522f84f2736f18f.isSpecial()) {
               for (OceanMonumentPieces.MonumentRoomFitter local10_6_ma522f84f2736f18f : local6_2_ma522f84f2736f18f) {
                  if (local10_6_ma522f84f2736f18f.fits(local8_4_ma522f84f2736f18f)) {
                     this.childPieces.add(local10_6_ma522f84f2736f18f.create(arg3_ma522f84f2736f18f, local8_4_ma522f84f2736f18f, arg0_ma522f84f2736f18f));
                     break;
                  }
               }
            }
         }

         BlockPos local7_10_ma522f84f2736f18f = this.getWorldPos(9, 0, 22);

         for (OceanMonumentPieces.OceanMonumentPiece local9_12_ma522f84f2736f18f : this.childPieces) {
            local9_12_ma522f84f2736f18f.getBoundingBox().move(local7_10_ma522f84f2736f18f);
         }

         BoundingBox local8_15_ma522f84f2736f18f = BoundingBox.fromCorners(this.getWorldPos(1, 1, 1), this.getWorldPos(23, 8, 21));
         BoundingBox local9_16_ma522f84f2736f18f = BoundingBox.fromCorners(this.getWorldPos(34, 1, 1), this.getWorldPos(56, 8, 21));
         BoundingBox local10_17_ma522f84f2736f18f = BoundingBox.fromCorners(this.getWorldPos(22, 13, 22), this.getWorldPos(35, 17, 35));
         int local11_18_ma522f84f2736f18f = arg0_ma522f84f2736f18f.nextInt();
         this.childPieces
            .add(new OceanMonumentPieces.OceanMonumentWingRoom(arg3_ma522f84f2736f18f, local8_15_ma522f84f2736f18f, local11_18_ma522f84f2736f18f++));
         this.childPieces
            .add(new OceanMonumentPieces.OceanMonumentWingRoom(arg3_ma522f84f2736f18f, local9_16_ma522f84f2736f18f, local11_18_ma522f84f2736f18f++));
         this.childPieces.add(new OceanMonumentPieces.OceanMonumentPenthouse(arg3_ma522f84f2736f18f, local10_17_ma522f84f2736f18f));
      }

      private void generateMiddleWall(WorldGenLevel arg0_m8f2a3d300db47248, RandomSource arg1_m8f2a3d300db47248, BoundingBox arg2_m8f2a3d300db47248) {
         if (this.chunkIntersects(arg2_m8f2a3d300db47248, 7, 21, 13, 50)) {
            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 7, 0, 21, 13, 0, 50, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 7, 1, 21, 13, 10, 50);
            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 11, 8, 21, 13, 8, 53, BASE_GRAY, BASE_GRAY, false);

            for (int local4_1_m8f2a3d300db47248 = 0; local4_1_m8f2a3d300db47248 < 4; local4_1_m8f2a3d300db47248++) {
               this.generateBox(
                  arg0_m8f2a3d300db47248,
                  arg2_m8f2a3d300db47248,
                  local4_1_m8f2a3d300db47248 + 7,
                  local4_1_m8f2a3d300db47248 + 5,
                  21,
                  local4_1_m8f2a3d300db47248 + 7,
                  local4_1_m8f2a3d300db47248 + 5,
                  54,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_3_m8f2a3d300db47248 = 21; local4_3_m8f2a3d300db47248 <= 45; local4_3_m8f2a3d300db47248 += 3) {
               this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, 12, 9, local4_3_m8f2a3d300db47248, arg2_m8f2a3d300db47248);
            }
         }

         if (this.chunkIntersects(arg2_m8f2a3d300db47248, 44, 21, 50, 54)) {
            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 44, 0, 21, 50, 0, 50, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 44, 1, 21, 50, 10, 50);
            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 44, 8, 21, 46, 8, 53, BASE_GRAY, BASE_GRAY, false);

            for (int local4_5_m8f2a3d300db47248 = 0; local4_5_m8f2a3d300db47248 < 4; local4_5_m8f2a3d300db47248++) {
               this.generateBox(
                  arg0_m8f2a3d300db47248,
                  arg2_m8f2a3d300db47248,
                  50 - local4_5_m8f2a3d300db47248,
                  local4_5_m8f2a3d300db47248 + 5,
                  21,
                  50 - local4_5_m8f2a3d300db47248,
                  local4_5_m8f2a3d300db47248 + 5,
                  54,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_7_m8f2a3d300db47248 = 21; local4_7_m8f2a3d300db47248 <= 45; local4_7_m8f2a3d300db47248 += 3) {
               this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, 45, 9, local4_7_m8f2a3d300db47248, arg2_m8f2a3d300db47248);
            }
         }

         if (this.chunkIntersects(arg2_m8f2a3d300db47248, 8, 44, 49, 54)) {
            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 14, 0, 44, 43, 0, 50, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 14, 1, 44, 43, 10, 50);

            for (int local4_9_m8f2a3d300db47248 = 12; local4_9_m8f2a3d300db47248 <= 45; local4_9_m8f2a3d300db47248 += 3) {
               this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 9, 45, arg2_m8f2a3d300db47248);
               this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 9, 52, arg2_m8f2a3d300db47248);
               if (local4_9_m8f2a3d300db47248 == 12
                  || local4_9_m8f2a3d300db47248 == 18
                  || local4_9_m8f2a3d300db47248 == 24
                  || local4_9_m8f2a3d300db47248 == 33
                  || local4_9_m8f2a3d300db47248 == 39
                  || local4_9_m8f2a3d300db47248 == 45) {
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 9, 47, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 9, 50, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 10, 45, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 10, 46, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 10, 51, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 10, 52, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 11, 47, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 11, 50, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 12, 48, arg2_m8f2a3d300db47248);
                  this.placeBlock(arg0_m8f2a3d300db47248, DOT_DECO_DATA, local4_9_m8f2a3d300db47248, 12, 49, arg2_m8f2a3d300db47248);
               }
            }

            for (int local4_13_m8f2a3d300db47248 = 0; local4_13_m8f2a3d300db47248 < 3; local4_13_m8f2a3d300db47248++) {
               this.generateBox(
                  arg0_m8f2a3d300db47248,
                  arg2_m8f2a3d300db47248,
                  8 + local4_13_m8f2a3d300db47248,
                  5 + local4_13_m8f2a3d300db47248,
                  54,
                  49 - local4_13_m8f2a3d300db47248,
                  5 + local4_13_m8f2a3d300db47248,
                  54,
                  BASE_GRAY,
                  BASE_GRAY,
                  false
               );
            }

            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 11, 8, 54, 46, 8, 54, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m8f2a3d300db47248, arg2_m8f2a3d300db47248, 14, 8, 44, 43, 8, 53, BASE_GRAY, BASE_GRAY, false);
         }
      }

      private void generateEntranceArchs(WorldGenLevel arg0_m97d2ec424dc0389e, RandomSource arg1_m97d2ec424dc0389e, BoundingBox arg2_m97d2ec424dc0389e) {
         if (this.chunkIntersects(arg2_m97d2ec424dc0389e, 22, 5, 35, 17)) {
            this.generateWaterBox(arg0_m97d2ec424dc0389e, arg2_m97d2ec424dc0389e, 25, 0, 0, 32, 8, 20);

            for (int local4_1_m97d2ec424dc0389e = 0; local4_1_m97d2ec424dc0389e < 4; local4_1_m97d2ec424dc0389e++) {
               this.generateBox(
                  arg0_m97d2ec424dc0389e,
                  arg2_m97d2ec424dc0389e,
                  24,
                  2,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  24,
                  4,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m97d2ec424dc0389e,
                  arg2_m97d2ec424dc0389e,
                  22,
                  4,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  23,
                  4,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.placeBlock(arg0_m97d2ec424dc0389e, BASE_LIGHT, 25, 5, 5 + local4_1_m97d2ec424dc0389e * 4, arg2_m97d2ec424dc0389e);
               this.placeBlock(arg0_m97d2ec424dc0389e, BASE_LIGHT, 26, 6, 5 + local4_1_m97d2ec424dc0389e * 4, arg2_m97d2ec424dc0389e);
               this.placeBlock(arg0_m97d2ec424dc0389e, LAMP_BLOCK, 26, 5, 5 + local4_1_m97d2ec424dc0389e * 4, arg2_m97d2ec424dc0389e);
               this.generateBox(
                  arg0_m97d2ec424dc0389e,
                  arg2_m97d2ec424dc0389e,
                  33,
                  2,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  33,
                  4,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m97d2ec424dc0389e,
                  arg2_m97d2ec424dc0389e,
                  34,
                  4,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  35,
                  4,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.placeBlock(arg0_m97d2ec424dc0389e, BASE_LIGHT, 32, 5, 5 + local4_1_m97d2ec424dc0389e * 4, arg2_m97d2ec424dc0389e);
               this.placeBlock(arg0_m97d2ec424dc0389e, BASE_LIGHT, 31, 6, 5 + local4_1_m97d2ec424dc0389e * 4, arg2_m97d2ec424dc0389e);
               this.placeBlock(arg0_m97d2ec424dc0389e, LAMP_BLOCK, 31, 5, 5 + local4_1_m97d2ec424dc0389e * 4, arg2_m97d2ec424dc0389e);
               this.generateBox(
                  arg0_m97d2ec424dc0389e,
                  arg2_m97d2ec424dc0389e,
                  27,
                  6,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  30,
                  6,
                  5 + local4_1_m97d2ec424dc0389e * 4,
                  BASE_GRAY,
                  BASE_GRAY,
                  false
               );
            }
         }
      }

      public MonumentBuilding(CompoundTag arg0_m16c3c407b2d9db37) {
         super(StructurePieceType.OCEAN_MONUMENT_BUILDING, arg0_m16c3c407b2d9db37);
      }

      private List<OceanMonumentPieces.RoomDefinition> generateRoomGraph(RandomSource arg0_mea6da0f116aa6498) {
         OceanMonumentPieces.RoomDefinition[] local2_1_mea6da0f116aa6498 = new OceanMonumentPieces.RoomDefinition[75];

         for (int local3_2_mea6da0f116aa6498 = 0; local3_2_mea6da0f116aa6498 < 5; local3_2_mea6da0f116aa6498++) {
            for (int local4_3_mea6da0f116aa6498 = 0; local4_3_mea6da0f116aa6498 < 4; local4_3_mea6da0f116aa6498++) {
               int local5_4_mea6da0f116aa6498 = 0;
               int local6_5_mea6da0f116aa6498 = getRoomIndex(local3_2_mea6da0f116aa6498, 0, local4_3_mea6da0f116aa6498);
               local2_1_mea6da0f116aa6498[local6_5_mea6da0f116aa6498] = new OceanMonumentPieces.RoomDefinition(local6_5_mea6da0f116aa6498);
            }
         }

         for (int local3_9_mea6da0f116aa6498 = 0; local3_9_mea6da0f116aa6498 < 5; local3_9_mea6da0f116aa6498++) {
            for (int local4_10_mea6da0f116aa6498 = 0; local4_10_mea6da0f116aa6498 < 4; local4_10_mea6da0f116aa6498++) {
               int local5_11_mea6da0f116aa6498 = 1;
               int local6_12_mea6da0f116aa6498 = getRoomIndex(local3_9_mea6da0f116aa6498, 1, local4_10_mea6da0f116aa6498);
               local2_1_mea6da0f116aa6498[local6_12_mea6da0f116aa6498] = new OceanMonumentPieces.RoomDefinition(local6_12_mea6da0f116aa6498);
            }
         }

         for (int local3_16_mea6da0f116aa6498 = 1; local3_16_mea6da0f116aa6498 < 4; local3_16_mea6da0f116aa6498++) {
            for (int local4_17_mea6da0f116aa6498 = 0; local4_17_mea6da0f116aa6498 < 2; local4_17_mea6da0f116aa6498++) {
               int local5_18_mea6da0f116aa6498 = 2;
               int local6_19_mea6da0f116aa6498 = getRoomIndex(local3_16_mea6da0f116aa6498, 2, local4_17_mea6da0f116aa6498);
               local2_1_mea6da0f116aa6498[local6_19_mea6da0f116aa6498] = new OceanMonumentPieces.RoomDefinition(local6_19_mea6da0f116aa6498);
            }
         }

         this.sourceRoom = local2_1_mea6da0f116aa6498[GRIDROOM_SOURCE_INDEX];

         for (int local3_23_mea6da0f116aa6498 = 0; local3_23_mea6da0f116aa6498 < 5; local3_23_mea6da0f116aa6498++) {
            for (int local4_24_mea6da0f116aa6498 = 0; local4_24_mea6da0f116aa6498 < 5; local4_24_mea6da0f116aa6498++) {
               for (int local5_25_mea6da0f116aa6498 = 0; local5_25_mea6da0f116aa6498 < 3; local5_25_mea6da0f116aa6498++) {
                  int local6_26_mea6da0f116aa6498 = getRoomIndex(local3_23_mea6da0f116aa6498, local5_25_mea6da0f116aa6498, local4_24_mea6da0f116aa6498);
                  if (local2_1_mea6da0f116aa6498[local6_26_mea6da0f116aa6498] != null) {
                     for (Direction local10_28_mea6da0f116aa6498 : Direction.values()) {
                        int local11_29_mea6da0f116aa6498 = local3_23_mea6da0f116aa6498 + local10_28_mea6da0f116aa6498.getStepX();
                        int local12_30_mea6da0f116aa6498 = local5_25_mea6da0f116aa6498 + local10_28_mea6da0f116aa6498.getStepY();
                        int local13_31_mea6da0f116aa6498 = local4_24_mea6da0f116aa6498 + local10_28_mea6da0f116aa6498.getStepZ();
                        if (local11_29_mea6da0f116aa6498 >= 0
                           && local11_29_mea6da0f116aa6498 < 5
                           && local13_31_mea6da0f116aa6498 >= 0
                           && local13_31_mea6da0f116aa6498 < 5
                           && local12_30_mea6da0f116aa6498 >= 0
                           && local12_30_mea6da0f116aa6498 < 3) {
                           int local14_32_mea6da0f116aa6498 = getRoomIndex(
                              local11_29_mea6da0f116aa6498, local12_30_mea6da0f116aa6498, local13_31_mea6da0f116aa6498
                           );
                           if (local2_1_mea6da0f116aa6498[local14_32_mea6da0f116aa6498] != null) {
                              if (local13_31_mea6da0f116aa6498 == local4_24_mea6da0f116aa6498) {
                                 local2_1_mea6da0f116aa6498[local6_26_mea6da0f116aa6498]
                                    .setConnection(local10_28_mea6da0f116aa6498, local2_1_mea6da0f116aa6498[local14_32_mea6da0f116aa6498]);
                              } else {
                                 local2_1_mea6da0f116aa6498[local6_26_mea6da0f116aa6498]
                                    .setConnection(local10_28_mea6da0f116aa6498.getOpposite(), local2_1_mea6da0f116aa6498[local14_32_mea6da0f116aa6498]);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         OceanMonumentPieces.RoomDefinition local3_39_mea6da0f116aa6498 = new OceanMonumentPieces.RoomDefinition(1003);
         OceanMonumentPieces.RoomDefinition local4_40_mea6da0f116aa6498 = new OceanMonumentPieces.RoomDefinition(1001);
         OceanMonumentPieces.RoomDefinition local5_41_mea6da0f116aa6498 = new OceanMonumentPieces.RoomDefinition(1002);
         local2_1_mea6da0f116aa6498[GRIDROOM_TOP_CONNECT_INDEX].setConnection(Direction.UP, local3_39_mea6da0f116aa6498);
         local2_1_mea6da0f116aa6498[GRIDROOM_LEFTWING_CONNECT_INDEX].setConnection(Direction.SOUTH, local4_40_mea6da0f116aa6498);
         local2_1_mea6da0f116aa6498[GRIDROOM_RIGHTWING_CONNECT_INDEX].setConnection(Direction.SOUTH, local5_41_mea6da0f116aa6498);
         local3_39_mea6da0f116aa6498.claimed = true;
         local4_40_mea6da0f116aa6498.claimed = true;
         local5_41_mea6da0f116aa6498.claimed = true;
         this.sourceRoom.isSource = true;
         this.coreRoom = local2_1_mea6da0f116aa6498[getRoomIndex(arg0_mea6da0f116aa6498.nextInt(4), 0, 2)];
         this.coreRoom.claimed = true;
         this.coreRoom.connections[Direction.EAST.get3DDataValue()].claimed = true;
         this.coreRoom.connections[Direction.NORTH.get3DDataValue()].claimed = true;
         this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.NORTH.get3DDataValue()].claimed = true;
         this.coreRoom.connections[Direction.UP.get3DDataValue()].claimed = true;
         this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
         this.coreRoom.connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
         this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
         ObjectArrayList<OceanMonumentPieces.RoomDefinition> local6_42_mea6da0f116aa6498 = new ObjectArrayList<>();

         for (OceanMonumentPieces.RoomDefinition local10_44_mea6da0f116aa6498 : local2_1_mea6da0f116aa6498) {
            if (local10_44_mea6da0f116aa6498 != null) {
               local10_44_mea6da0f116aa6498.updateOpenings();
               local6_42_mea6da0f116aa6498.add(local10_44_mea6da0f116aa6498);
            }
         }

         local3_39_mea6da0f116aa6498.updateOpenings();
         Util.shuffle(local6_42_mea6da0f116aa6498, arg0_mea6da0f116aa6498);
         int local7_47_mea6da0f116aa6498 = 1;

         for (OceanMonumentPieces.RoomDefinition local9_49_mea6da0f116aa6498 : local6_42_mea6da0f116aa6498) {
            int local10_50_mea6da0f116aa6498 = 0;
            int local11_51_mea6da0f116aa6498 = 0;

            while (local10_50_mea6da0f116aa6498 < 2 && local11_51_mea6da0f116aa6498 < 5) {
               local11_51_mea6da0f116aa6498++;
               int local12_52_mea6da0f116aa6498 = arg0_mea6da0f116aa6498.nextInt(6);
               if (local9_49_mea6da0f116aa6498.hasOpening[local12_52_mea6da0f116aa6498]) {
                  int local13_53_mea6da0f116aa6498 = Direction.from3DDataValue(local12_52_mea6da0f116aa6498).getOpposite().get3DDataValue();
                  local9_49_mea6da0f116aa6498.hasOpening[local12_52_mea6da0f116aa6498] = false;
                  local9_49_mea6da0f116aa6498.connections[local12_52_mea6da0f116aa6498].hasOpening[local13_53_mea6da0f116aa6498] = false;
                  if (local9_49_mea6da0f116aa6498.findSource(local7_47_mea6da0f116aa6498++)
                     && local9_49_mea6da0f116aa6498.connections[local12_52_mea6da0f116aa6498].findSource(local7_47_mea6da0f116aa6498++)) {
                     local10_50_mea6da0f116aa6498++;
                  } else {
                     local9_49_mea6da0f116aa6498.hasOpening[local12_52_mea6da0f116aa6498] = true;
                     local9_49_mea6da0f116aa6498.connections[local12_52_mea6da0f116aa6498].hasOpening[local13_53_mea6da0f116aa6498] = true;
                  }
               }
            }
         }

         local6_42_mea6da0f116aa6498.add(local3_39_mea6da0f116aa6498);
         local6_42_mea6da0f116aa6498.add(local4_40_mea6da0f116aa6498);
         local6_42_mea6da0f116aa6498.add(local5_41_mea6da0f116aa6498);
         return local6_42_mea6da0f116aa6498;
      }

      private void generateUpperWall(WorldGenLevel arg0_m24dcde8c6239ead5, RandomSource arg1_m24dcde8c6239ead5, BoundingBox arg2_m24dcde8c6239ead5) {
         if (this.chunkIntersects(arg2_m24dcde8c6239ead5, 14, 21, 20, 43)) {
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 14, 0, 21, 20, 0, 43, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 14, 1, 22, 20, 14, 43);
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 18, 12, 22, 20, 12, 39, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 18, 12, 21, 20, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

            for (int local4_1_m24dcde8c6239ead5 = 0; local4_1_m24dcde8c6239ead5 < 4; local4_1_m24dcde8c6239ead5++) {
               this.generateBox(
                  arg0_m24dcde8c6239ead5,
                  arg2_m24dcde8c6239ead5,
                  local4_1_m24dcde8c6239ead5 + 14,
                  local4_1_m24dcde8c6239ead5 + 9,
                  21,
                  local4_1_m24dcde8c6239ead5 + 14,
                  local4_1_m24dcde8c6239ead5 + 9,
                  43 - local4_1_m24dcde8c6239ead5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_3_m24dcde8c6239ead5 = 23; local4_3_m24dcde8c6239ead5 <= 39; local4_3_m24dcde8c6239ead5 += 3) {
               this.placeBlock(arg0_m24dcde8c6239ead5, DOT_DECO_DATA, 19, 13, local4_3_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5);
            }
         }

         if (this.chunkIntersects(arg2_m24dcde8c6239ead5, 37, 21, 43, 43)) {
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 37, 0, 21, 43, 0, 43, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 37, 1, 22, 43, 14, 43);
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 37, 12, 22, 39, 12, 39, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 37, 12, 21, 39, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

            for (int local4_5_m24dcde8c6239ead5 = 0; local4_5_m24dcde8c6239ead5 < 4; local4_5_m24dcde8c6239ead5++) {
               this.generateBox(
                  arg0_m24dcde8c6239ead5,
                  arg2_m24dcde8c6239ead5,
                  43 - local4_5_m24dcde8c6239ead5,
                  local4_5_m24dcde8c6239ead5 + 9,
                  21,
                  43 - local4_5_m24dcde8c6239ead5,
                  local4_5_m24dcde8c6239ead5 + 9,
                  43 - local4_5_m24dcde8c6239ead5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_7_m24dcde8c6239ead5 = 23; local4_7_m24dcde8c6239ead5 <= 39; local4_7_m24dcde8c6239ead5 += 3) {
               this.placeBlock(arg0_m24dcde8c6239ead5, DOT_DECO_DATA, 38, 13, local4_7_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5);
            }
         }

         if (this.chunkIntersects(arg2_m24dcde8c6239ead5, 15, 37, 42, 43)) {
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 21, 0, 37, 36, 0, 43, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 21, 1, 37, 36, 14, 43);
            this.generateBox(arg0_m24dcde8c6239ead5, arg2_m24dcde8c6239ead5, 21, 12, 37, 36, 12, 39, BASE_GRAY, BASE_GRAY, false);

            for (int local4_9_m24dcde8c6239ead5 = 0; local4_9_m24dcde8c6239ead5 < 4; local4_9_m24dcde8c6239ead5++) {
               this.generateBox(
                  arg0_m24dcde8c6239ead5,
                  arg2_m24dcde8c6239ead5,
                  15 + local4_9_m24dcde8c6239ead5,
                  local4_9_m24dcde8c6239ead5 + 9,
                  43 - local4_9_m24dcde8c6239ead5,
                  42 - local4_9_m24dcde8c6239ead5,
                  local4_9_m24dcde8c6239ead5 + 9,
                  43 - local4_9_m24dcde8c6239ead5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            for (int local4_11_m24dcde8c6239ead5 = 21; local4_11_m24dcde8c6239ead5 <= 36; local4_11_m24dcde8c6239ead5 += 3) {
               this.placeBlock(arg0_m24dcde8c6239ead5, DOT_DECO_DATA, local4_11_m24dcde8c6239ead5, 13, 38, arg2_m24dcde8c6239ead5);
            }
         }
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m2eab07033b6a0aa9,
         StructureManager arg1_m2eab07033b6a0aa9,
         ChunkGenerator arg2_m2eab07033b6a0aa9,
         RandomSource arg3_m2eab07033b6a0aa9,
         BoundingBox arg4_m2eab07033b6a0aa9,
         ChunkPos arg5_m2eab07033b6a0aa9,
         BlockPos arg6_m2eab07033b6a0aa9
      ) {
         int local8_1_m2eab07033b6a0aa9 = Math.max(arg0_m2eab07033b6a0aa9.getSeaLevel(), 64) - this.boundingBox.minY();
         this.generateWaterBox(arg0_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9, 0, 0, 0, 58, local8_1_m2eab07033b6a0aa9, 58);
         this.generateWing(false, 0, arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateWing(true, 33, arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateEntranceArchs(arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateEntranceWall(arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateRoofPiece(arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateLowerWall(arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateMiddleWall(arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);
         this.generateUpperWall(arg0_m2eab07033b6a0aa9, arg3_m2eab07033b6a0aa9, arg4_m2eab07033b6a0aa9);

         for (int local9_2_m2eab07033b6a0aa9 = 0; local9_2_m2eab07033b6a0aa9 < 7; local9_2_m2eab07033b6a0aa9++) {
            int local10_3_m2eab07033b6a0aa9 = 0;

            while (local10_3_m2eab07033b6a0aa9 < 7) {
               if (local10_3_m2eab07033b6a0aa9 == 0 && local9_2_m2eab07033b6a0aa9 == 3) {
                  local10_3_m2eab07033b6a0aa9 = 6;
               }

               int local11_5_m2eab07033b6a0aa9 = local9_2_m2eab07033b6a0aa9 * 9;
               int local12_6_m2eab07033b6a0aa9 = local10_3_m2eab07033b6a0aa9 * 9;

               for (int local13_7_m2eab07033b6a0aa9 = 0; local13_7_m2eab07033b6a0aa9 < 4; local13_7_m2eab07033b6a0aa9++) {
                  for (int local14_8_m2eab07033b6a0aa9 = 0; local14_8_m2eab07033b6a0aa9 < 4; local14_8_m2eab07033b6a0aa9++) {
                     this.placeBlock(
                        arg0_m2eab07033b6a0aa9,
                        BASE_LIGHT,
                        local11_5_m2eab07033b6a0aa9 + local13_7_m2eab07033b6a0aa9,
                        0,
                        local12_6_m2eab07033b6a0aa9 + local14_8_m2eab07033b6a0aa9,
                        arg4_m2eab07033b6a0aa9
                     );
                     this.fillColumnDown(
                        arg0_m2eab07033b6a0aa9,
                        BASE_LIGHT,
                        local11_5_m2eab07033b6a0aa9 + local13_7_m2eab07033b6a0aa9,
                        -1,
                        local12_6_m2eab07033b6a0aa9 + local14_8_m2eab07033b6a0aa9,
                        arg4_m2eab07033b6a0aa9
                     );
                  }
               }

               if (local9_2_m2eab07033b6a0aa9 != 0 && local9_2_m2eab07033b6a0aa9 != 6) {
                  local10_3_m2eab07033b6a0aa9 += 6;
               } else {
                  local10_3_m2eab07033b6a0aa9++;
               }
            }
         }

         for (int local9_15_m2eab07033b6a0aa9 = 0; local9_15_m2eab07033b6a0aa9 < 5; local9_15_m2eab07033b6a0aa9++) {
            this.generateWaterBox(
               arg0_m2eab07033b6a0aa9,
               arg4_m2eab07033b6a0aa9,
               -1 - local9_15_m2eab07033b6a0aa9,
               0 + local9_15_m2eab07033b6a0aa9 * 2,
               -1 - local9_15_m2eab07033b6a0aa9,
               -1 - local9_15_m2eab07033b6a0aa9,
               23,
               58 + local9_15_m2eab07033b6a0aa9
            );
            this.generateWaterBox(
               arg0_m2eab07033b6a0aa9,
               arg4_m2eab07033b6a0aa9,
               58 + local9_15_m2eab07033b6a0aa9,
               0 + local9_15_m2eab07033b6a0aa9 * 2,
               -1 - local9_15_m2eab07033b6a0aa9,
               58 + local9_15_m2eab07033b6a0aa9,
               23,
               58 + local9_15_m2eab07033b6a0aa9
            );
            this.generateWaterBox(
               arg0_m2eab07033b6a0aa9,
               arg4_m2eab07033b6a0aa9,
               0 - local9_15_m2eab07033b6a0aa9,
               0 + local9_15_m2eab07033b6a0aa9 * 2,
               -1 - local9_15_m2eab07033b6a0aa9,
               57 + local9_15_m2eab07033b6a0aa9,
               23,
               -1 - local9_15_m2eab07033b6a0aa9
            );
            this.generateWaterBox(
               arg0_m2eab07033b6a0aa9,
               arg4_m2eab07033b6a0aa9,
               0 - local9_15_m2eab07033b6a0aa9,
               0 + local9_15_m2eab07033b6a0aa9 * 2,
               58 + local9_15_m2eab07033b6a0aa9,
               57 + local9_15_m2eab07033b6a0aa9,
               23,
               58 + local9_15_m2eab07033b6a0aa9
            );
         }

         for (OceanMonumentPieces.OceanMonumentPiece local10_18_m2eab07033b6a0aa9 : this.childPieces) {
            if (local10_18_m2eab07033b6a0aa9.getBoundingBox().intersects(arg4_m2eab07033b6a0aa9)) {
               local10_18_m2eab07033b6a0aa9.postProcess(
                  arg0_m2eab07033b6a0aa9,
                  arg1_m2eab07033b6a0aa9,
                  arg2_m2eab07033b6a0aa9,
                  arg3_m2eab07033b6a0aa9,
                  arg4_m2eab07033b6a0aa9,
                  arg5_m2eab07033b6a0aa9,
                  arg6_m2eab07033b6a0aa9
               );
            }
         }
      }

      private void generateRoofPiece(WorldGenLevel arg0_m81525c1d1bc930e5, RandomSource arg1_m81525c1d1bc930e5, BoundingBox arg2_m81525c1d1bc930e5) {
         if (this.chunkIntersects(arg2_m81525c1d1bc930e5, 21, 21, 36, 36)) {
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 21, 0, 22, 36, 0, 36, BASE_GRAY, BASE_GRAY, false);
            this.generateWaterBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 21, 1, 22, 36, 23, 36);

            for (int local4_1_m81525c1d1bc930e5 = 0; local4_1_m81525c1d1bc930e5 < 4; local4_1_m81525c1d1bc930e5++) {
               this.generateBox(
                  arg0_m81525c1d1bc930e5,
                  arg2_m81525c1d1bc930e5,
                  21 + local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  21 + local4_1_m81525c1d1bc930e5,
                  36 - local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  21 + local4_1_m81525c1d1bc930e5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m81525c1d1bc930e5,
                  arg2_m81525c1d1bc930e5,
                  21 + local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  36 - local4_1_m81525c1d1bc930e5,
                  36 - local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  36 - local4_1_m81525c1d1bc930e5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m81525c1d1bc930e5,
                  arg2_m81525c1d1bc930e5,
                  21 + local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  22 + local4_1_m81525c1d1bc930e5,
                  21 + local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  35 - local4_1_m81525c1d1bc930e5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m81525c1d1bc930e5,
                  arg2_m81525c1d1bc930e5,
                  36 - local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  22 + local4_1_m81525c1d1bc930e5,
                  36 - local4_1_m81525c1d1bc930e5,
                  13 + local4_1_m81525c1d1bc930e5,
                  35 - local4_1_m81525c1d1bc930e5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 25, 16, 25, 32, 16, 32, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 25, 17, 25, 25, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 32, 17, 25, 32, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 25, 17, 32, 25, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 32, 17, 32, 32, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 26, 20, 26, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 27, 21, 27, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, LAMP_BLOCK, 27, 20, 27, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 26, 20, 31, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 27, 21, 30, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, LAMP_BLOCK, 27, 20, 30, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 31, 20, 31, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 30, 21, 30, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, LAMP_BLOCK, 30, 20, 30, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 31, 20, 26, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, BASE_LIGHT, 30, 21, 27, arg2_m81525c1d1bc930e5);
            this.placeBlock(arg0_m81525c1d1bc930e5, LAMP_BLOCK, 30, 20, 27, arg2_m81525c1d1bc930e5);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 28, 21, 27, 29, 21, 27, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 27, 21, 28, 27, 21, 29, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 28, 21, 30, 29, 21, 30, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m81525c1d1bc930e5, arg2_m81525c1d1bc930e5, 30, 21, 28, 30, 21, 29, BASE_GRAY, BASE_GRAY, false);
         }
      }

      private void generateWing(
         boolean arg0_mc35a82120438a782,
         int arg1_mc35a82120438a782,
         WorldGenLevel arg2_mc35a82120438a782,
         RandomSource arg3_mc35a82120438a782,
         BoundingBox arg4_mc35a82120438a782
      ) {
         int local6_1_mc35a82120438a782 = 24;
         if (this.chunkIntersects(arg4_mc35a82120438a782, arg1_mc35a82120438a782, 0, arg1_mc35a82120438a782 + 23, 20)) {
            this.generateBox(
               arg2_mc35a82120438a782,
               arg4_mc35a82120438a782,
               arg1_mc35a82120438a782 + 0,
               0,
               0,
               arg1_mc35a82120438a782 + 24,
               0,
               20,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateWaterBox(arg2_mc35a82120438a782, arg4_mc35a82120438a782, arg1_mc35a82120438a782 + 0, 1, 0, arg1_mc35a82120438a782 + 24, 10, 20);

            for (int local7_2_mc35a82120438a782 = 0; local7_2_mc35a82120438a782 < 4; local7_2_mc35a82120438a782++) {
               this.generateBox(
                  arg2_mc35a82120438a782,
                  arg4_mc35a82120438a782,
                  arg1_mc35a82120438a782 + local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 1,
                  local7_2_mc35a82120438a782,
                  arg1_mc35a82120438a782 + local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 1,
                  20,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg2_mc35a82120438a782,
                  arg4_mc35a82120438a782,
                  arg1_mc35a82120438a782 + local7_2_mc35a82120438a782 + 7,
                  local7_2_mc35a82120438a782 + 5,
                  local7_2_mc35a82120438a782 + 7,
                  arg1_mc35a82120438a782 + local7_2_mc35a82120438a782 + 7,
                  local7_2_mc35a82120438a782 + 5,
                  20,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg2_mc35a82120438a782,
                  arg4_mc35a82120438a782,
                  arg1_mc35a82120438a782 + 17 - local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 5,
                  local7_2_mc35a82120438a782 + 7,
                  arg1_mc35a82120438a782 + 17 - local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 5,
                  20,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg2_mc35a82120438a782,
                  arg4_mc35a82120438a782,
                  arg1_mc35a82120438a782 + 24 - local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 1,
                  local7_2_mc35a82120438a782,
                  arg1_mc35a82120438a782 + 24 - local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 1,
                  20,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg2_mc35a82120438a782,
                  arg4_mc35a82120438a782,
                  arg1_mc35a82120438a782 + local7_2_mc35a82120438a782 + 1,
                  local7_2_mc35a82120438a782 + 1,
                  local7_2_mc35a82120438a782,
                  arg1_mc35a82120438a782 + 23 - local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 1,
                  local7_2_mc35a82120438a782,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg2_mc35a82120438a782,
                  arg4_mc35a82120438a782,
                  arg1_mc35a82120438a782 + local7_2_mc35a82120438a782 + 8,
                  local7_2_mc35a82120438a782 + 5,
                  local7_2_mc35a82120438a782 + 7,
                  arg1_mc35a82120438a782 + 16 - local7_2_mc35a82120438a782,
                  local7_2_mc35a82120438a782 + 5,
                  local7_2_mc35a82120438a782 + 7,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            this.generateBox(
               arg2_mc35a82120438a782, arg4_mc35a82120438a782, arg1_mc35a82120438a782 + 4, 4, 4, arg1_mc35a82120438a782 + 6, 4, 20, BASE_GRAY, BASE_GRAY, false
            );
            this.generateBox(
               arg2_mc35a82120438a782, arg4_mc35a82120438a782, arg1_mc35a82120438a782 + 7, 4, 4, arg1_mc35a82120438a782 + 17, 4, 6, BASE_GRAY, BASE_GRAY, false
            );
            this.generateBox(
               arg2_mc35a82120438a782,
               arg4_mc35a82120438a782,
               arg1_mc35a82120438a782 + 18,
               4,
               4,
               arg1_mc35a82120438a782 + 20,
               4,
               20,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateBox(
               arg2_mc35a82120438a782,
               arg4_mc35a82120438a782,
               arg1_mc35a82120438a782 + 11,
               8,
               11,
               arg1_mc35a82120438a782 + 13,
               8,
               20,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, arg1_mc35a82120438a782 + 12, 9, 12, arg4_mc35a82120438a782);
            this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, arg1_mc35a82120438a782 + 12, 9, 15, arg4_mc35a82120438a782);
            this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, arg1_mc35a82120438a782 + 12, 9, 18, arg4_mc35a82120438a782);
            int local7_6_mc35a82120438a782 = arg1_mc35a82120438a782 + (arg0_mc35a82120438a782 ? 19 : 5);
            int local8_9_mc35a82120438a782 = arg1_mc35a82120438a782 + (arg0_mc35a82120438a782 ? 5 : 19);

            for (int local9_10_mc35a82120438a782 = 20; local9_10_mc35a82120438a782 >= 5; local9_10_mc35a82120438a782 -= 3) {
               this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, local7_6_mc35a82120438a782, 5, local9_10_mc35a82120438a782, arg4_mc35a82120438a782);
            }

            for (int local9_12_mc35a82120438a782 = 19; local9_12_mc35a82120438a782 >= 7; local9_12_mc35a82120438a782 -= 3) {
               this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, local8_9_mc35a82120438a782, 5, local9_12_mc35a82120438a782, arg4_mc35a82120438a782);
            }

            for (int local9_14_mc35a82120438a782 = 0; local9_14_mc35a82120438a782 < 4; local9_14_mc35a82120438a782++) {
               int local10_17_mc35a82120438a782 = arg0_mc35a82120438a782
                  ? arg1_mc35a82120438a782 + 24 - (17 - local9_14_mc35a82120438a782 * 3)
                  : arg1_mc35a82120438a782 + 17 - local9_14_mc35a82120438a782 * 3;
               this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, local10_17_mc35a82120438a782, 5, 5, arg4_mc35a82120438a782);
            }

            this.placeBlock(arg2_mc35a82120438a782, DOT_DECO_DATA, local8_9_mc35a82120438a782, 5, 5, arg4_mc35a82120438a782);
            this.generateBox(
               arg2_mc35a82120438a782,
               arg4_mc35a82120438a782,
               arg1_mc35a82120438a782 + 11,
               1,
               12,
               arg1_mc35a82120438a782 + 13,
               7,
               12,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateBox(
               arg2_mc35a82120438a782,
               arg4_mc35a82120438a782,
               arg1_mc35a82120438a782 + 12,
               1,
               11,
               arg1_mc35a82120438a782 + 12,
               7,
               13,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
         }
      }
   }

   interface MonumentRoomFitter {
      boolean fits(OceanMonumentPieces.RoomDefinition var1);

      OceanMonumentPieces.OceanMonumentPiece create(Direction var1, OceanMonumentPieces.RoomDefinition var2, RandomSource var3);
   }

   public static class OceanMonumentCoreRoom extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentCoreRoom(CompoundTag arg0_m4e99603e7411e5c5) {
         super(StructurePieceType.OCEAN_MONUMENT_CORE_ROOM, arg0_m4e99603e7411e5c5);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mc229139f424e2606,
         StructureManager arg1_mc229139f424e2606,
         ChunkGenerator arg2_mc229139f424e2606,
         RandomSource arg3_mc229139f424e2606,
         BoundingBox arg4_mc229139f424e2606,
         ChunkPos arg5_mc229139f424e2606,
         BlockPos arg6_mc229139f424e2606
      ) {
         this.generateBoxOnFillOnly(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 1, 8, 0, 14, 8, 14, BASE_GRAY);
         int local8_1_mc229139f424e2606 = 7;
         BlockState local9_2_mc229139f424e2606 = BASE_LIGHT;
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 0, 7, 0, 0, 7, 15, local9_2_mc229139f424e2606, local9_2_mc229139f424e2606, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 15, 7, 0, 15, 7, 15, local9_2_mc229139f424e2606, local9_2_mc229139f424e2606, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 1, 7, 0, 15, 7, 0, local9_2_mc229139f424e2606, local9_2_mc229139f424e2606, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 1, 7, 15, 14, 7, 15, local9_2_mc229139f424e2606, local9_2_mc229139f424e2606, false);

         for (int local10_3_mc229139f424e2606 = 1; local10_3_mc229139f424e2606 <= 6; local10_3_mc229139f424e2606++) {
            local9_2_mc229139f424e2606 = BASE_LIGHT;
            if (local10_3_mc229139f424e2606 == 2 || local10_3_mc229139f424e2606 == 6) {
               local9_2_mc229139f424e2606 = BASE_GRAY;
            }

            for (int local11_6_mc229139f424e2606 = 0; local11_6_mc229139f424e2606 <= 15; local11_6_mc229139f424e2606 += 15) {
               this.generateBox(
                  arg0_mc229139f424e2606,
                  arg4_mc229139f424e2606,
                  local11_6_mc229139f424e2606,
                  local10_3_mc229139f424e2606,
                  0,
                  local11_6_mc229139f424e2606,
                  local10_3_mc229139f424e2606,
                  1,
                  local9_2_mc229139f424e2606,
                  local9_2_mc229139f424e2606,
                  false
               );
               this.generateBox(
                  arg0_mc229139f424e2606,
                  arg4_mc229139f424e2606,
                  local11_6_mc229139f424e2606,
                  local10_3_mc229139f424e2606,
                  6,
                  local11_6_mc229139f424e2606,
                  local10_3_mc229139f424e2606,
                  9,
                  local9_2_mc229139f424e2606,
                  local9_2_mc229139f424e2606,
                  false
               );
               this.generateBox(
                  arg0_mc229139f424e2606,
                  arg4_mc229139f424e2606,
                  local11_6_mc229139f424e2606,
                  local10_3_mc229139f424e2606,
                  14,
                  local11_6_mc229139f424e2606,
                  local10_3_mc229139f424e2606,
                  15,
                  local9_2_mc229139f424e2606,
                  local9_2_mc229139f424e2606,
                  false
               );
            }

            this.generateBox(
               arg0_mc229139f424e2606,
               arg4_mc229139f424e2606,
               1,
               local10_3_mc229139f424e2606,
               0,
               1,
               local10_3_mc229139f424e2606,
               0,
               local9_2_mc229139f424e2606,
               local9_2_mc229139f424e2606,
               false
            );
            this.generateBox(
               arg0_mc229139f424e2606,
               arg4_mc229139f424e2606,
               6,
               local10_3_mc229139f424e2606,
               0,
               9,
               local10_3_mc229139f424e2606,
               0,
               local9_2_mc229139f424e2606,
               local9_2_mc229139f424e2606,
               false
            );
            this.generateBox(
               arg0_mc229139f424e2606,
               arg4_mc229139f424e2606,
               14,
               local10_3_mc229139f424e2606,
               0,
               14,
               local10_3_mc229139f424e2606,
               0,
               local9_2_mc229139f424e2606,
               local9_2_mc229139f424e2606,
               false
            );
            this.generateBox(
               arg0_mc229139f424e2606,
               arg4_mc229139f424e2606,
               1,
               local10_3_mc229139f424e2606,
               15,
               14,
               local10_3_mc229139f424e2606,
               15,
               local9_2_mc229139f424e2606,
               local9_2_mc229139f424e2606,
               false
            );
         }

         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 6, 3, 6, 9, 6, 9, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(
            arg0_mc229139f424e2606,
            arg4_mc229139f424e2606,
            7,
            4,
            7,
            8,
            5,
            8,
            Blocks.GOLD_BLOCK.defaultBlockState(),
            Blocks.GOLD_BLOCK.defaultBlockState(),
            false
         );

         for (int local10_9_mc229139f424e2606 = 3; local10_9_mc229139f424e2606 <= 6; local10_9_mc229139f424e2606 += 3) {
            for (int local11_10_mc229139f424e2606 = 6; local11_10_mc229139f424e2606 <= 9; local11_10_mc229139f424e2606 += 3) {
               this.placeBlock(arg0_mc229139f424e2606, LAMP_BLOCK, local11_10_mc229139f424e2606, local10_9_mc229139f424e2606, 6, arg4_mc229139f424e2606);
               this.placeBlock(arg0_mc229139f424e2606, LAMP_BLOCK, local11_10_mc229139f424e2606, local10_9_mc229139f424e2606, 9, arg4_mc229139f424e2606);
            }
         }

         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 5, 1, 6, 5, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 5, 1, 9, 5, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 10, 1, 6, 10, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 10, 1, 9, 10, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 6, 1, 5, 6, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 9, 1, 5, 9, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 6, 1, 10, 6, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 9, 1, 10, 9, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 5, 2, 5, 5, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 5, 2, 10, 5, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 10, 2, 5, 10, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 10, 2, 10, 10, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 5, 7, 1, 5, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 10, 7, 1, 10, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 5, 7, 9, 5, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 10, 7, 9, 10, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 1, 7, 5, 6, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 1, 7, 10, 6, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 9, 7, 5, 14, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 9, 7, 10, 14, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 2, 1, 2, 2, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 3, 1, 2, 3, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 13, 1, 2, 13, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 12, 1, 2, 12, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 2, 1, 12, 2, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 3, 1, 13, 3, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 13, 1, 12, 13, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_mc229139f424e2606, arg4_mc229139f424e2606, 12, 1, 13, 12, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
      }

      public OceanMonumentCoreRoom(Direction arg0_m6867f3eee7371c48, OceanMonumentPieces.RoomDefinition arg1_m6867f3eee7371c48) {
         super(StructurePieceType.OCEAN_MONUMENT_CORE_ROOM, 1, arg0_m6867f3eee7371c48, arg1_m6867f3eee7371c48, 2, 2, 2);
      }
   }

   public static class OceanMonumentDoubleXRoom extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentDoubleXRoom(CompoundTag var1) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_X_ROOM, var1);
      }

      public OceanMonumentDoubleXRoom(Direction var1, OceanMonumentPieces.RoomDefinition var2) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_X_ROOM, 1, var1, var2, 2, 1, 1);
      }

      @Override
      public void postProcess(WorldGenLevel var1, StructureManager var2, ChunkGenerator var3, RandomSource var4, BoundingBox var5, ChunkPos var6, BlockPos var7) {
         OceanMonumentPieces.RoomDefinition var8 = this.roomDefinition.connections[Direction.EAST.get3DDataValue()];
         OceanMonumentPieces.RoomDefinition var9 = this.roomDefinition;
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(var1, var5, 8, 0, var8.hasOpening[Direction.DOWN.get3DDataValue()]);
            this.generateDefaultFloor(var1, var5, 0, 0, var9.hasOpening[Direction.DOWN.get3DDataValue()]);
         }

         if (var9.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(var1, var5, 1, 4, 1, 7, 4, 6, BASE_GRAY);
         }

         if (var8.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(var1, var5, 8, 4, 1, 14, 4, 6, BASE_GRAY);
         }

         this.generateBox(var1, var5, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 15, 3, 0, 15, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 3, 0, 15, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 3, 7, 14, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 0, 2, 0, 0, 2, 7, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 15, 2, 0, 15, 2, 7, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 1, 2, 0, 15, 2, 0, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 1, 2, 7, 14, 2, 7, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 15, 1, 0, 15, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 0, 15, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 5, 1, 0, 10, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 6, 2, 0, 9, 2, 3, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 5, 3, 0, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.placeBlock(var1, LAMP_BLOCK, 6, 2, 3, var5);
         this.placeBlock(var1, LAMP_BLOCK, 9, 2, 3, var5);
         if (var9.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 3, 1, 0, 4, 2, 0);
         }

         if (var9.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 3, 1, 7, 4, 2, 7);
         }

         if (var9.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 0, 1, 3, 0, 2, 4);
         }

         if (var8.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 11, 1, 0, 12, 2, 0);
         }

         if (var8.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 11, 1, 7, 12, 2, 7);
         }

         if (var8.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 15, 1, 3, 15, 2, 4);
         }
      }
   }

   public static class OceanMonumentDoubleXYRoom extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentDoubleXYRoom(CompoundTag arg0_mdbe5c0c3e4a1c9f3) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_XY_ROOM, arg0_mdbe5c0c3e4a1c9f3);
      }

      public OceanMonumentDoubleXYRoom(Direction arg0_mecd59e5f4258d80a, OceanMonumentPieces.RoomDefinition arg1_mecd59e5f4258d80a) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_XY_ROOM, 1, arg0_mecd59e5f4258d80a, arg1_mecd59e5f4258d80a, 2, 2, 1);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m504d9ed9b996ebf7,
         StructureManager arg1_m504d9ed9b996ebf7,
         ChunkGenerator arg2_m504d9ed9b996ebf7,
         RandomSource arg3_m504d9ed9b996ebf7,
         BoundingBox arg4_m504d9ed9b996ebf7,
         ChunkPos arg5_m504d9ed9b996ebf7,
         BlockPos arg6_m504d9ed9b996ebf7
      ) {
         OceanMonumentPieces.RoomDefinition local8_1_m504d9ed9b996ebf7 = this.roomDefinition.connections[Direction.EAST.get3DDataValue()];
         OceanMonumentPieces.RoomDefinition local9_2_m504d9ed9b996ebf7 = this.roomDefinition;
         OceanMonumentPieces.RoomDefinition local10_3_m504d9ed9b996ebf7 = local9_2_m504d9ed9b996ebf7.connections[Direction.UP.get3DDataValue()];
         OceanMonumentPieces.RoomDefinition local11_4_m504d9ed9b996ebf7 = local8_1_m504d9ed9b996ebf7.connections[Direction.UP.get3DDataValue()];
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(
               arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 8, 0, local8_1_m504d9ed9b996ebf7.hasOpening[Direction.DOWN.get3DDataValue()]
            );
            this.generateDefaultFloor(
               arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 0, 0, local9_2_m504d9ed9b996ebf7.hasOpening[Direction.DOWN.get3DDataValue()]
            );
         }

         if (local10_3_m504d9ed9b996ebf7.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 1, 8, 1, 7, 8, 6, BASE_GRAY);
         }

         if (local11_4_m504d9ed9b996ebf7.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 8, 8, 1, 14, 8, 6, BASE_GRAY);
         }

         for (int local12_8_m504d9ed9b996ebf7 = 1; local12_8_m504d9ed9b996ebf7 <= 7; local12_8_m504d9ed9b996ebf7++) {
            BlockState local13_9_m504d9ed9b996ebf7 = BASE_LIGHT;
            if (local12_8_m504d9ed9b996ebf7 == 2 || local12_8_m504d9ed9b996ebf7 == 6) {
               local13_9_m504d9ed9b996ebf7 = BASE_GRAY;
            }

            this.generateBox(
               arg0_m504d9ed9b996ebf7,
               arg4_m504d9ed9b996ebf7,
               0,
               local12_8_m504d9ed9b996ebf7,
               0,
               0,
               local12_8_m504d9ed9b996ebf7,
               7,
               local13_9_m504d9ed9b996ebf7,
               local13_9_m504d9ed9b996ebf7,
               false
            );
            this.generateBox(
               arg0_m504d9ed9b996ebf7,
               arg4_m504d9ed9b996ebf7,
               15,
               local12_8_m504d9ed9b996ebf7,
               0,
               15,
               local12_8_m504d9ed9b996ebf7,
               7,
               local13_9_m504d9ed9b996ebf7,
               local13_9_m504d9ed9b996ebf7,
               false
            );
            this.generateBox(
               arg0_m504d9ed9b996ebf7,
               arg4_m504d9ed9b996ebf7,
               1,
               local12_8_m504d9ed9b996ebf7,
               0,
               15,
               local12_8_m504d9ed9b996ebf7,
               0,
               local13_9_m504d9ed9b996ebf7,
               local13_9_m504d9ed9b996ebf7,
               false
            );
            this.generateBox(
               arg0_m504d9ed9b996ebf7,
               arg4_m504d9ed9b996ebf7,
               1,
               local12_8_m504d9ed9b996ebf7,
               7,
               14,
               local12_8_m504d9ed9b996ebf7,
               7,
               local13_9_m504d9ed9b996ebf7,
               local13_9_m504d9ed9b996ebf7,
               false
            );
         }

         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 2, 1, 3, 2, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 3, 1, 2, 4, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 3, 1, 5, 4, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 13, 1, 3, 13, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 11, 1, 2, 12, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 11, 1, 5, 12, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 5, 1, 3, 5, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 10, 1, 3, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 5, 7, 2, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 5, 5, 2, 5, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 10, 5, 2, 10, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 5, 5, 5, 5, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 10, 5, 5, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.placeBlock(arg0_m504d9ed9b996ebf7, BASE_LIGHT, 6, 6, 2, arg4_m504d9ed9b996ebf7);
         this.placeBlock(arg0_m504d9ed9b996ebf7, BASE_LIGHT, 9, 6, 2, arg4_m504d9ed9b996ebf7);
         this.placeBlock(arg0_m504d9ed9b996ebf7, BASE_LIGHT, 6, 6, 5, arg4_m504d9ed9b996ebf7);
         this.placeBlock(arg0_m504d9ed9b996ebf7, BASE_LIGHT, 9, 6, 5, arg4_m504d9ed9b996ebf7);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 5, 4, 3, 6, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 9, 4, 3, 10, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
         this.placeBlock(arg0_m504d9ed9b996ebf7, LAMP_BLOCK, 5, 4, 2, arg4_m504d9ed9b996ebf7);
         this.placeBlock(arg0_m504d9ed9b996ebf7, LAMP_BLOCK, 5, 4, 5, arg4_m504d9ed9b996ebf7);
         this.placeBlock(arg0_m504d9ed9b996ebf7, LAMP_BLOCK, 10, 4, 2, arg4_m504d9ed9b996ebf7);
         this.placeBlock(arg0_m504d9ed9b996ebf7, LAMP_BLOCK, 10, 4, 5, arg4_m504d9ed9b996ebf7);
         if (local9_2_m504d9ed9b996ebf7.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 3, 1, 0, 4, 2, 0);
         }

         if (local9_2_m504d9ed9b996ebf7.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 3, 1, 7, 4, 2, 7);
         }

         if (local9_2_m504d9ed9b996ebf7.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 0, 1, 3, 0, 2, 4);
         }

         if (local8_1_m504d9ed9b996ebf7.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 11, 1, 0, 12, 2, 0);
         }

         if (local8_1_m504d9ed9b996ebf7.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 11, 1, 7, 12, 2, 7);
         }

         if (local8_1_m504d9ed9b996ebf7.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 15, 1, 3, 15, 2, 4);
         }

         if (local10_3_m504d9ed9b996ebf7.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 3, 5, 0, 4, 6, 0);
         }

         if (local10_3_m504d9ed9b996ebf7.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 3, 5, 7, 4, 6, 7);
         }

         if (local10_3_m504d9ed9b996ebf7.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 0, 5, 3, 0, 6, 4);
         }

         if (local11_4_m504d9ed9b996ebf7.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 11, 5, 0, 12, 6, 0);
         }

         if (local11_4_m504d9ed9b996ebf7.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 11, 5, 7, 12, 6, 7);
         }

         if (local11_4_m504d9ed9b996ebf7.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m504d9ed9b996ebf7, arg4_m504d9ed9b996ebf7, 15, 5, 3, 15, 6, 4);
         }
      }
   }

   public static class OceanMonumentDoubleYRoom extends OceanMonumentPieces.OceanMonumentPiece {
      @Override
      public void postProcess(
         WorldGenLevel arg0_m07d25521a4351d7a,
         StructureManager arg1_m07d25521a4351d7a,
         ChunkGenerator arg2_m07d25521a4351d7a,
         RandomSource arg3_m07d25521a4351d7a,
         BoundingBox arg4_m07d25521a4351d7a,
         ChunkPos arg5_m07d25521a4351d7a,
         BlockPos arg6_m07d25521a4351d7a
      ) {
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
         }

         OceanMonumentPieces.RoomDefinition local8_2_m07d25521a4351d7a = this.roomDefinition.connections[Direction.UP.get3DDataValue()];
         if (local8_2_m07d25521a4351d7a.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 1, 8, 1, 6, 8, 6, BASE_GRAY);
         }

         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 0, 4, 0, 0, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 7, 4, 0, 7, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 1, 4, 0, 6, 4, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 1, 4, 7, 6, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 2, 4, 1, 2, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 1, 4, 2, 1, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 5, 4, 1, 5, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 6, 4, 2, 6, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 2, 4, 5, 2, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 1, 4, 5, 1, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 5, 4, 5, 5, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m07d25521a4351d7a, arg4_m07d25521a4351d7a, 6, 4, 5, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
         OceanMonumentPieces.RoomDefinition local9_4_m07d25521a4351d7a = this.roomDefinition;

         for (int local10_5_m07d25521a4351d7a = 1; local10_5_m07d25521a4351d7a <= 5; local10_5_m07d25521a4351d7a += 4) {
            int local11_6_m07d25521a4351d7a = 0;
            if (local9_4_m07d25521a4351d7a.hasOpening[Direction.SOUTH.get3DDataValue()]) {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  2,
                  local10_5_m07d25521a4351d7a,
                  local11_6_m07d25521a4351d7a,
                  2,
                  local10_5_m07d25521a4351d7a + 2,
                  local11_6_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  5,
                  local10_5_m07d25521a4351d7a,
                  local11_6_m07d25521a4351d7a,
                  5,
                  local10_5_m07d25521a4351d7a + 2,
                  local11_6_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  3,
                  local10_5_m07d25521a4351d7a + 2,
                  local11_6_m07d25521a4351d7a,
                  4,
                  local10_5_m07d25521a4351d7a + 2,
                  local11_6_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            } else {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  0,
                  local10_5_m07d25521a4351d7a,
                  local11_6_m07d25521a4351d7a,
                  7,
                  local10_5_m07d25521a4351d7a + 2,
                  local11_6_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  0,
                  local10_5_m07d25521a4351d7a + 1,
                  local11_6_m07d25521a4351d7a,
                  7,
                  local10_5_m07d25521a4351d7a + 1,
                  local11_6_m07d25521a4351d7a,
                  BASE_GRAY,
                  BASE_GRAY,
                  false
               );
            }

            int local12_9_m07d25521a4351d7a = 7;
            if (local9_4_m07d25521a4351d7a.hasOpening[Direction.NORTH.get3DDataValue()]) {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  2,
                  local10_5_m07d25521a4351d7a,
                  local12_9_m07d25521a4351d7a,
                  2,
                  local10_5_m07d25521a4351d7a + 2,
                  local12_9_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  5,
                  local10_5_m07d25521a4351d7a,
                  local12_9_m07d25521a4351d7a,
                  5,
                  local10_5_m07d25521a4351d7a + 2,
                  local12_9_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  3,
                  local10_5_m07d25521a4351d7a + 2,
                  local12_9_m07d25521a4351d7a,
                  4,
                  local10_5_m07d25521a4351d7a + 2,
                  local12_9_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            } else {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  0,
                  local10_5_m07d25521a4351d7a,
                  local12_9_m07d25521a4351d7a,
                  7,
                  local10_5_m07d25521a4351d7a + 2,
                  local12_9_m07d25521a4351d7a,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  0,
                  local10_5_m07d25521a4351d7a + 1,
                  local12_9_m07d25521a4351d7a,
                  7,
                  local10_5_m07d25521a4351d7a + 1,
                  local12_9_m07d25521a4351d7a,
                  BASE_GRAY,
                  BASE_GRAY,
                  false
               );
            }

            int local13_12_m07d25521a4351d7a = 0;
            if (local9_4_m07d25521a4351d7a.hasOpening[Direction.WEST.get3DDataValue()]) {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a,
                  2,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  2,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a,
                  5,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  3,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  4,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            } else {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a,
                  0,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  7,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 1,
                  0,
                  local13_12_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 1,
                  7,
                  BASE_GRAY,
                  BASE_GRAY,
                  false
               );
            }

            int local14_15_m07d25521a4351d7a = 7;
            if (local9_4_m07d25521a4351d7a.hasOpening[Direction.EAST.get3DDataValue()]) {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a,
                  2,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  2,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a,
                  5,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  5,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  3,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  4,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            } else {
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a,
                  0,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 2,
                  7,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_m07d25521a4351d7a,
                  arg4_m07d25521a4351d7a,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 1,
                  0,
                  local14_15_m07d25521a4351d7a,
                  local10_5_m07d25521a4351d7a + 1,
                  7,
                  BASE_GRAY,
                  BASE_GRAY,
                  false
               );
            }

            local9_4_m07d25521a4351d7a = local8_2_m07d25521a4351d7a;
         }
      }

      public OceanMonumentDoubleYRoom(CompoundTag arg0_m50f2b2323379075e) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Y_ROOM, arg0_m50f2b2323379075e);
      }

      public OceanMonumentDoubleYRoom(Direction arg0_md0fd6da989743f15, OceanMonumentPieces.RoomDefinition arg1_md0fd6da989743f15) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Y_ROOM, 1, arg0_md0fd6da989743f15, arg1_md0fd6da989743f15, 1, 2, 1);
      }
   }

   public static class OceanMonumentDoubleYZRoom extends OceanMonumentPieces.OceanMonumentPiece {
      @Override
      public void postProcess(
         WorldGenLevel arg0_m400984d1593db3ee,
         StructureManager arg1_m400984d1593db3ee,
         ChunkGenerator arg2_m400984d1593db3ee,
         RandomSource arg3_m400984d1593db3ee,
         BoundingBox arg4_m400984d1593db3ee,
         ChunkPos arg5_m400984d1593db3ee,
         BlockPos arg6_m400984d1593db3ee
      ) {
         OceanMonumentPieces.RoomDefinition local8_1_m400984d1593db3ee = this.roomDefinition.connections[Direction.NORTH.get3DDataValue()];
         OceanMonumentPieces.RoomDefinition local9_2_m400984d1593db3ee = this.roomDefinition;
         OceanMonumentPieces.RoomDefinition local10_3_m400984d1593db3ee = local8_1_m400984d1593db3ee.connections[Direction.UP.get3DDataValue()];
         OceanMonumentPieces.RoomDefinition local11_4_m400984d1593db3ee = local9_2_m400984d1593db3ee.connections[Direction.UP.get3DDataValue()];
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(
               arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 0, 8, local8_1_m400984d1593db3ee.hasOpening[Direction.DOWN.get3DDataValue()]
            );
            this.generateDefaultFloor(
               arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 0, 0, local9_2_m400984d1593db3ee.hasOpening[Direction.DOWN.get3DDataValue()]
            );
         }

         if (local11_4_m400984d1593db3ee.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 8, 1, 6, 8, 7, BASE_GRAY);
         }

         if (local10_3_m400984d1593db3ee.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 8, 8, 6, 8, 14, BASE_GRAY);
         }

         for (int local12_8_m400984d1593db3ee = 1; local12_8_m400984d1593db3ee <= 7; local12_8_m400984d1593db3ee++) {
            BlockState local13_9_m400984d1593db3ee = BASE_LIGHT;
            if (local12_8_m400984d1593db3ee == 2 || local12_8_m400984d1593db3ee == 6) {
               local13_9_m400984d1593db3ee = BASE_GRAY;
            }

            this.generateBox(
               arg0_m400984d1593db3ee,
               arg4_m400984d1593db3ee,
               0,
               local12_8_m400984d1593db3ee,
               0,
               0,
               local12_8_m400984d1593db3ee,
               15,
               local13_9_m400984d1593db3ee,
               local13_9_m400984d1593db3ee,
               false
            );
            this.generateBox(
               arg0_m400984d1593db3ee,
               arg4_m400984d1593db3ee,
               7,
               local12_8_m400984d1593db3ee,
               0,
               7,
               local12_8_m400984d1593db3ee,
               15,
               local13_9_m400984d1593db3ee,
               local13_9_m400984d1593db3ee,
               false
            );
            this.generateBox(
               arg0_m400984d1593db3ee,
               arg4_m400984d1593db3ee,
               1,
               local12_8_m400984d1593db3ee,
               0,
               6,
               local12_8_m400984d1593db3ee,
               0,
               local13_9_m400984d1593db3ee,
               local13_9_m400984d1593db3ee,
               false
            );
            this.generateBox(
               arg0_m400984d1593db3ee,
               arg4_m400984d1593db3ee,
               1,
               local12_8_m400984d1593db3ee,
               15,
               6,
               local12_8_m400984d1593db3ee,
               15,
               local13_9_m400984d1593db3ee,
               local13_9_m400984d1593db3ee,
               false
            );
         }

         for (int local12_14_m400984d1593db3ee = 1; local12_14_m400984d1593db3ee <= 7; local12_14_m400984d1593db3ee++) {
            BlockState local13_15_m400984d1593db3ee = BASE_BLACK;
            if (local12_14_m400984d1593db3ee == 2 || local12_14_m400984d1593db3ee == 6) {
               local13_15_m400984d1593db3ee = LAMP_BLOCK;
            }

            this.generateBox(
               arg0_m400984d1593db3ee,
               arg4_m400984d1593db3ee,
               3,
               local12_14_m400984d1593db3ee,
               7,
               4,
               local12_14_m400984d1593db3ee,
               8,
               local13_15_m400984d1593db3ee,
               local13_15_m400984d1593db3ee,
               false
            );
         }

         if (local9_2_m400984d1593db3ee.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 3, 1, 0, 4, 2, 0);
         }

         if (local9_2_m400984d1593db3ee.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 7, 1, 3, 7, 2, 4);
         }

         if (local9_2_m400984d1593db3ee.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 0, 1, 3, 0, 2, 4);
         }

         if (local8_1_m400984d1593db3ee.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 3, 1, 15, 4, 2, 15);
         }

         if (local8_1_m400984d1593db3ee.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 0, 1, 11, 0, 2, 12);
         }

         if (local8_1_m400984d1593db3ee.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 7, 1, 11, 7, 2, 12);
         }

         if (local11_4_m400984d1593db3ee.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 3, 5, 0, 4, 6, 0);
         }

         if (local11_4_m400984d1593db3ee.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 7, 5, 3, 7, 6, 4);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 5, 4, 2, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 6, 1, 2, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 6, 1, 5, 6, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
         }

         if (local11_4_m400984d1593db3ee.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 0, 5, 3, 0, 6, 4);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 4, 2, 2, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 1, 2, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 1, 5, 1, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
         }

         if (local10_3_m400984d1593db3ee.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 3, 5, 15, 4, 6, 15);
         }

         if (local10_3_m400984d1593db3ee.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 0, 5, 11, 0, 6, 12);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 4, 10, 2, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 1, 10, 1, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 1, 1, 13, 1, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
         }

         if (local10_3_m400984d1593db3ee.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 7, 5, 11, 7, 6, 12);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 5, 4, 10, 6, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 6, 1, 10, 6, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m400984d1593db3ee, arg4_m400984d1593db3ee, 6, 1, 13, 6, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
         }
      }

      public OceanMonumentDoubleYZRoom(Direction arg0_ma2eaac337cc1262d, OceanMonumentPieces.RoomDefinition arg1_ma2eaac337cc1262d) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_YZ_ROOM, 1, arg0_ma2eaac337cc1262d, arg1_ma2eaac337cc1262d, 1, 2, 2);
      }

      public OceanMonumentDoubleYZRoom(CompoundTag arg0_m38775749f93060dc) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_YZ_ROOM, arg0_m38775749f93060dc);
      }
   }

   public static class OceanMonumentDoubleZRoom extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentDoubleZRoom(CompoundTag var1) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Z_ROOM, var1);
      }

      @Override
      public void postProcess(WorldGenLevel var1, StructureManager var2, ChunkGenerator var3, RandomSource var4, BoundingBox var5, ChunkPos var6, BlockPos var7) {
         OceanMonumentPieces.RoomDefinition var8 = this.roomDefinition.connections[Direction.NORTH.get3DDataValue()];
         OceanMonumentPieces.RoomDefinition var9 = this.roomDefinition;
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(var1, var5, 0, 8, var8.hasOpening[Direction.DOWN.get3DDataValue()]);
            this.generateDefaultFloor(var1, var5, 0, 0, var9.hasOpening[Direction.DOWN.get3DDataValue()]);
         }

         if (var9.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(var1, var5, 1, 4, 1, 6, 4, 7, BASE_GRAY);
         }

         if (var8.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(var1, var5, 1, 4, 8, 6, 4, 14, BASE_GRAY);
         }

         this.generateBox(var1, var5, 0, 3, 0, 0, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 7, 3, 0, 7, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 3, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 3, 15, 6, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 0, 2, 0, 0, 2, 15, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 7, 2, 0, 7, 2, 15, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 1, 2, 0, 7, 2, 0, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 1, 2, 15, 6, 2, 15, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(var1, var5, 0, 1, 0, 0, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 7, 1, 0, 7, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 0, 7, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 15, 6, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 1, 1, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 6, 1, 1, 6, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 3, 1, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 6, 3, 1, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 13, 1, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 6, 1, 13, 6, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 3, 13, 1, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 6, 3, 13, 6, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 2, 1, 6, 2, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 5, 1, 6, 5, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 2, 1, 9, 2, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 5, 1, 9, 5, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 3, 2, 6, 4, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 3, 2, 9, 4, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 2, 2, 7, 2, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 5, 2, 7, 5, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
         this.placeBlock(var1, LAMP_BLOCK, 2, 2, 5, var5);
         this.placeBlock(var1, LAMP_BLOCK, 5, 2, 5, var5);
         this.placeBlock(var1, LAMP_BLOCK, 2, 2, 10, var5);
         this.placeBlock(var1, LAMP_BLOCK, 5, 2, 10, var5);
         this.placeBlock(var1, BASE_LIGHT, 2, 3, 5, var5);
         this.placeBlock(var1, BASE_LIGHT, 5, 3, 5, var5);
         this.placeBlock(var1, BASE_LIGHT, 2, 3, 10, var5);
         this.placeBlock(var1, BASE_LIGHT, 5, 3, 10, var5);
         if (var9.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 3, 1, 0, 4, 2, 0);
         }

         if (var9.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 7, 1, 3, 7, 2, 4);
         }

         if (var9.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 0, 1, 3, 0, 2, 4);
         }

         if (var8.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 3, 1, 15, 4, 2, 15);
         }

         if (var8.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 0, 1, 11, 0, 2, 12);
         }

         if (var8.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 7, 1, 11, 7, 2, 12);
         }
      }

      public OceanMonumentDoubleZRoom(Direction var1, OceanMonumentPieces.RoomDefinition var2) {
         super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Z_ROOM, 1, var1, var2, 1, 1, 2);
      }
   }

   public static class OceanMonumentEntryRoom extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentEntryRoom(Direction var1, OceanMonumentPieces.RoomDefinition var2) {
         super(StructurePieceType.OCEAN_MONUMENT_ENTRY_ROOM, 1, var1, var2, 1, 1, 1);
      }

      @Override
      public void postProcess(WorldGenLevel var1, StructureManager var2, ChunkGenerator var3, RandomSource var4, BoundingBox var5, ChunkPos var6, BlockPos var7) {
         this.generateBox(var1, var5, 0, 3, 0, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 5, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 0, 2, 0, 1, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 6, 2, 0, 7, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 0, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 1, 1, 0, 2, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(var1, var5, 5, 1, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
         if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 3, 1, 7, 4, 2, 7);
         }

         if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 0, 1, 3, 1, 2, 4);
         }

         if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
            this.generateWaterBox(var1, var5, 6, 1, 3, 7, 2, 4);
         }
      }

      public OceanMonumentEntryRoom(CompoundTag var1) {
         super(StructurePieceType.OCEAN_MONUMENT_ENTRY_ROOM, var1);
      }
   }

   public static class OceanMonumentPenthouse extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentPenthouse(CompoundTag arg0_m44b1c3fa1b5252e7) {
         super(StructurePieceType.OCEAN_MONUMENT_PENTHOUSE, arg0_m44b1c3fa1b5252e7);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_ma6d76eb554f33a50,
         StructureManager arg1_ma6d76eb554f33a50,
         ChunkGenerator arg2_ma6d76eb554f33a50,
         RandomSource arg3_ma6d76eb554f33a50,
         BoundingBox arg4_ma6d76eb554f33a50,
         ChunkPos arg5_ma6d76eb554f33a50,
         BlockPos arg6_ma6d76eb554f33a50
      ) {
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 2, -1, 2, 11, -1, 11, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 0, -1, 0, 1, -1, 11, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 12, -1, 0, 13, -1, 11, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 2, -1, 0, 11, -1, 1, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 2, -1, 12, 11, -1, 13, BASE_GRAY, BASE_GRAY, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 0, 0, 0, 0, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 13, 0, 0, 13, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 1, 0, 0, 12, 0, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 1, 0, 13, 12, 0, 13, BASE_LIGHT, BASE_LIGHT, false);

         for (int local8_1_ma6d76eb554f33a50 = 2; local8_1_ma6d76eb554f33a50 <= 11; local8_1_ma6d76eb554f33a50 += 3) {
            this.placeBlock(arg0_ma6d76eb554f33a50, LAMP_BLOCK, 0, 0, local8_1_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50);
            this.placeBlock(arg0_ma6d76eb554f33a50, LAMP_BLOCK, 13, 0, local8_1_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50);
            this.placeBlock(arg0_ma6d76eb554f33a50, LAMP_BLOCK, local8_1_ma6d76eb554f33a50, 0, 0, arg4_ma6d76eb554f33a50);
         }

         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 2, 0, 3, 4, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 9, 0, 3, 11, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 4, 0, 9, 9, 0, 11, BASE_LIGHT, BASE_LIGHT, false);
         this.placeBlock(arg0_ma6d76eb554f33a50, BASE_LIGHT, 5, 0, 8, arg4_ma6d76eb554f33a50);
         this.placeBlock(arg0_ma6d76eb554f33a50, BASE_LIGHT, 8, 0, 8, arg4_ma6d76eb554f33a50);
         this.placeBlock(arg0_ma6d76eb554f33a50, BASE_LIGHT, 10, 0, 10, arg4_ma6d76eb554f33a50);
         this.placeBlock(arg0_ma6d76eb554f33a50, BASE_LIGHT, 3, 0, 10, arg4_ma6d76eb554f33a50);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 3, 0, 3, 3, 0, 7, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 10, 0, 3, 10, 0, 7, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 6, 0, 10, 7, 0, 10, BASE_BLACK, BASE_BLACK, false);
         int local8_3_ma6d76eb554f33a50 = 3;

         for (int local9_4_ma6d76eb554f33a50 = 0; local9_4_ma6d76eb554f33a50 < 2; local9_4_ma6d76eb554f33a50++) {
            for (int local10_5_ma6d76eb554f33a50 = 2; local10_5_ma6d76eb554f33a50 <= 8; local10_5_ma6d76eb554f33a50 += 3) {
               this.generateBox(
                  arg0_ma6d76eb554f33a50,
                  arg4_ma6d76eb554f33a50,
                  local8_3_ma6d76eb554f33a50,
                  0,
                  local10_5_ma6d76eb554f33a50,
                  local8_3_ma6d76eb554f33a50,
                  2,
                  local10_5_ma6d76eb554f33a50,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            local8_3_ma6d76eb554f33a50 = 10;
         }

         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 5, 0, 10, 5, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 8, 0, 10, 8, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 6, -1, 7, 7, -1, 8, BASE_BLACK, BASE_BLACK, false);
         this.generateWaterBox(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 6, -1, 3, 7, -1, 4);
         this.spawnElder(arg0_ma6d76eb554f33a50, arg4_ma6d76eb554f33a50, 6, 1, 6);
      }

      public OceanMonumentPenthouse(Direction arg0_m30539848e131ba67, BoundingBox arg1_m30539848e131ba67) {
         super(StructurePieceType.OCEAN_MONUMENT_PENTHOUSE, arg0_m30539848e131ba67, 1, arg1_m30539848e131ba67);
      }
   }

   protected abstract static class OceanMonumentPiece extends StructurePiece {
      protected static final BlockState BASE_GRAY = Blocks.PRISMARINE.defaultBlockState();
      protected static final BlockState BASE_LIGHT = Blocks.PRISMARINE_BRICKS.defaultBlockState();
      protected static final BlockState BASE_BLACK = Blocks.DARK_PRISMARINE.defaultBlockState();
      protected static final BlockState DOT_DECO_DATA = BASE_LIGHT;
      protected static final BlockState LAMP_BLOCK = Blocks.SEA_LANTERN.defaultBlockState();
      protected static final boolean DO_FILL = true;
      protected static final BlockState FILL_BLOCK = Blocks.WATER.defaultBlockState();
      protected static final Set<Block> FILL_KEEP = ImmutableSet.<Block>builder()
         .add(Blocks.ICE)
         .add(Blocks.PACKED_ICE)
         .add(Blocks.BLUE_ICE)
         .add(FILL_BLOCK.getBlock())
         .build();
      protected static final int GRIDROOM_WIDTH = 8;
      protected static final int GRIDROOM_DEPTH = 8;
      protected static final int GRIDROOM_HEIGHT = 4;
      protected static final int GRID_WIDTH = 5;
      protected static final int GRID_DEPTH = 5;
      protected static final int GRID_HEIGHT = 3;
      protected static final int GRID_FLOOR_COUNT = 25;
      protected static final int GRID_SIZE = 75;
      protected static final int GRIDROOM_SOURCE_INDEX = getRoomIndex(2, 0, 0);
      protected static final int GRIDROOM_TOP_CONNECT_INDEX = getRoomIndex(2, 2, 0);
      protected static final int GRIDROOM_LEFTWING_CONNECT_INDEX = getRoomIndex(0, 1, 0);
      protected static final int GRIDROOM_RIGHTWING_CONNECT_INDEX = getRoomIndex(4, 1, 0);
      protected static final int LEFTWING_INDEX = 1001;
      protected static final int RIGHTWING_INDEX = 1002;
      protected static final int PENTHOUSE_INDEX = 1003;
      protected OceanMonumentPieces.RoomDefinition roomDefinition;

      protected void generateBoxOnFillOnly(
         WorldGenLevel arg0_mff4e14128fd76bf5,
         BoundingBox arg1_mff4e14128fd76bf5,
         int arg2_mff4e14128fd76bf5,
         int arg3_mff4e14128fd76bf5,
         int arg4_mff4e14128fd76bf5,
         int arg5_mff4e14128fd76bf5,
         int arg6_mff4e14128fd76bf5,
         int arg7_mff4e14128fd76bf5,
         BlockState arg8_mff4e14128fd76bf5
      ) {
         for (int local10_1_mff4e14128fd76bf5 = arg3_mff4e14128fd76bf5; local10_1_mff4e14128fd76bf5 <= arg6_mff4e14128fd76bf5; local10_1_mff4e14128fd76bf5++) {
            for (int local11_2_mff4e14128fd76bf5 = arg2_mff4e14128fd76bf5; local11_2_mff4e14128fd76bf5 <= arg5_mff4e14128fd76bf5; local11_2_mff4e14128fd76bf5++) {
               for (int local12_3_mff4e14128fd76bf5 = arg4_mff4e14128fd76bf5;
                  local12_3_mff4e14128fd76bf5 <= arg7_mff4e14128fd76bf5;
                  local12_3_mff4e14128fd76bf5++
               ) {
                  if (this.getBlock(
                        arg0_mff4e14128fd76bf5, local11_2_mff4e14128fd76bf5, local10_1_mff4e14128fd76bf5, local12_3_mff4e14128fd76bf5, arg1_mff4e14128fd76bf5
                     )
                     == FILL_BLOCK) {
                     this.placeBlock(
                        arg0_mff4e14128fd76bf5,
                        arg8_mff4e14128fd76bf5,
                        local11_2_mff4e14128fd76bf5,
                        local10_1_mff4e14128fd76bf5,
                        local12_3_mff4e14128fd76bf5,
                        arg1_mff4e14128fd76bf5
                     );
                  }
               }
            }
         }
      }

      protected void spawnElder(
         WorldGenLevel arg0_mbfcc88da5358e980,
         BoundingBox arg1_mbfcc88da5358e980,
         int arg2_mbfcc88da5358e980,
         int arg3_mbfcc88da5358e980,
         int arg4_mbfcc88da5358e980
      ) {
         BlockPos local6_1_mbfcc88da5358e980 = this.getWorldPos(arg2_mbfcc88da5358e980, arg3_mbfcc88da5358e980, arg4_mbfcc88da5358e980);
         if (arg1_mbfcc88da5358e980.isInside(local6_1_mbfcc88da5358e980)) {
            ElderGuardian local7_2_mbfcc88da5358e980 = EntityType.ELDER_GUARDIAN.create(arg0_mbfcc88da5358e980.getLevel(), EntitySpawnReason.STRUCTURE);
            if (local7_2_mbfcc88da5358e980 != null) {
               local7_2_mbfcc88da5358e980.heal(local7_2_mbfcc88da5358e980.getMaxHealth());
               local7_2_mbfcc88da5358e980.moveTo(
                  local6_1_mbfcc88da5358e980.getX() + 0.5, local6_1_mbfcc88da5358e980.getY(), local6_1_mbfcc88da5358e980.getZ() + 0.5, 0.0F, 0.0F
               );
               local7_2_mbfcc88da5358e980.finalizeSpawn(
                  arg0_mbfcc88da5358e980,
                  arg0_mbfcc88da5358e980.getCurrentDifficultyAt(local7_2_mbfcc88da5358e980.blockPosition()),
                  EntitySpawnReason.STRUCTURE,
                  null
               );
               arg0_mbfcc88da5358e980.addFreshEntityWithPassengers(local7_2_mbfcc88da5358e980);
            }
         }
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m5517e71a4260e34a, CompoundTag arg1_m5517e71a4260e34a) {
      }

      protected static int getRoomIndex(int arg0_m4cd39eebbe800803, int arg1_m4cd39eebbe800803, int arg2_m4cd39eebbe800803) {
         return arg1_m4cd39eebbe800803 * 25 + arg2_m4cd39eebbe800803 * 5 + arg0_m4cd39eebbe800803;
      }

      private static BoundingBox makeBoundingBox(
         Direction arg0_m6507df506ce9f2b1,
         OceanMonumentPieces.RoomDefinition arg1_m6507df506ce9f2b1,
         int arg2_m6507df506ce9f2b1,
         int arg3_m6507df506ce9f2b1,
         int arg4_m6507df506ce9f2b1
      ) {
         int local5_1_m6507df506ce9f2b1 = arg1_m6507df506ce9f2b1.index;
         int local6_2_m6507df506ce9f2b1 = local5_1_m6507df506ce9f2b1 % 5;
         int local7_3_m6507df506ce9f2b1 = local5_1_m6507df506ce9f2b1 / 5 % 5;
         int local8_4_m6507df506ce9f2b1 = local5_1_m6507df506ce9f2b1 / 25;
         BoundingBox local9_5_m6507df506ce9f2b1 = makeBoundingBox(
            0, 0, 0, arg0_m6507df506ce9f2b1, arg2_m6507df506ce9f2b1 * 8, arg3_m6507df506ce9f2b1 * 4, arg4_m6507df506ce9f2b1 * 8
         );
         switch (arg0_m6507df506ce9f2b1) {
            case NORTH:
               local9_5_m6507df506ce9f2b1.move(
                  local6_2_m6507df506ce9f2b1 * 8, local8_4_m6507df506ce9f2b1 * 4, -(local7_3_m6507df506ce9f2b1 + arg4_m6507df506ce9f2b1) * 8 + 1
               );
               break;
            case SOUTH:
               local9_5_m6507df506ce9f2b1.move(local6_2_m6507df506ce9f2b1 * 8, local8_4_m6507df506ce9f2b1 * 4, local7_3_m6507df506ce9f2b1 * 8);
               break;
            case WEST:
               local9_5_m6507df506ce9f2b1.move(
                  -(local7_3_m6507df506ce9f2b1 + arg4_m6507df506ce9f2b1) * 8 + 1, local8_4_m6507df506ce9f2b1 * 4, local6_2_m6507df506ce9f2b1 * 8
               );
               break;
            case EAST:
            default:
               local9_5_m6507df506ce9f2b1.move(local7_3_m6507df506ce9f2b1 * 8, local8_4_m6507df506ce9f2b1 * 4, local6_2_m6507df506ce9f2b1 * 8);
         }

         return local9_5_m6507df506ce9f2b1;
      }

      protected boolean chunkIntersects(
         BoundingBox arg0_m423441561bd1070a, int arg1_m423441561bd1070a, int arg2_m423441561bd1070a, int arg3_m423441561bd1070a, int arg4_m423441561bd1070a
      ) {
         int local6_1_m423441561bd1070a = this.getWorldX(arg1_m423441561bd1070a, arg2_m423441561bd1070a);
         int local7_2_m423441561bd1070a = this.getWorldZ(arg1_m423441561bd1070a, arg2_m423441561bd1070a);
         int local8_3_m423441561bd1070a = this.getWorldX(arg3_m423441561bd1070a, arg4_m423441561bd1070a);
         int local9_4_m423441561bd1070a = this.getWorldZ(arg3_m423441561bd1070a, arg4_m423441561bd1070a);
         return arg0_m423441561bd1070a.intersects(
            Math.min(local6_1_m423441561bd1070a, local8_3_m423441561bd1070a),
            Math.min(local7_2_m423441561bd1070a, local9_4_m423441561bd1070a),
            Math.max(local6_1_m423441561bd1070a, local8_3_m423441561bd1070a),
            Math.max(local7_2_m423441561bd1070a, local9_4_m423441561bd1070a)
         );
      }

      public OceanMonumentPiece(
         StructurePieceType arg0_meb79087149be4c54, Direction arg1_meb79087149be4c54, int arg2_meb79087149be4c54, BoundingBox arg3_meb79087149be4c54
      ) {
         super(arg0_meb79087149be4c54, arg2_meb79087149be4c54, arg3_meb79087149be4c54);
         this.setOrientation(arg1_meb79087149be4c54);
      }

      protected void generateDefaultFloor(
         WorldGenLevel arg0_m83316b8a3cb11bc2,
         BoundingBox arg1_m83316b8a3cb11bc2,
         int arg2_m83316b8a3cb11bc2,
         int arg3_m83316b8a3cb11bc2,
         boolean arg4_m83316b8a3cb11bc2
      ) {
         if (arg4_m83316b8a3cb11bc2) {
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 0,
               0,
               arg3_m83316b8a3cb11bc2 + 0,
               arg2_m83316b8a3cb11bc2 + 2,
               0,
               arg3_m83316b8a3cb11bc2 + 8 - 1,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 5,
               0,
               arg3_m83316b8a3cb11bc2 + 0,
               arg2_m83316b8a3cb11bc2 + 8 - 1,
               0,
               arg3_m83316b8a3cb11bc2 + 8 - 1,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 3,
               0,
               arg3_m83316b8a3cb11bc2 + 0,
               arg2_m83316b8a3cb11bc2 + 4,
               0,
               arg3_m83316b8a3cb11bc2 + 2,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 3,
               0,
               arg3_m83316b8a3cb11bc2 + 5,
               arg2_m83316b8a3cb11bc2 + 4,
               0,
               arg3_m83316b8a3cb11bc2 + 8 - 1,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 3,
               0,
               arg3_m83316b8a3cb11bc2 + 2,
               arg2_m83316b8a3cb11bc2 + 4,
               0,
               arg3_m83316b8a3cb11bc2 + 2,
               BASE_LIGHT,
               BASE_LIGHT,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 3,
               0,
               arg3_m83316b8a3cb11bc2 + 5,
               arg2_m83316b8a3cb11bc2 + 4,
               0,
               arg3_m83316b8a3cb11bc2 + 5,
               BASE_LIGHT,
               BASE_LIGHT,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 2,
               0,
               arg3_m83316b8a3cb11bc2 + 3,
               arg2_m83316b8a3cb11bc2 + 2,
               0,
               arg3_m83316b8a3cb11bc2 + 4,
               BASE_LIGHT,
               BASE_LIGHT,
               false
            );
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 5,
               0,
               arg3_m83316b8a3cb11bc2 + 3,
               arg2_m83316b8a3cb11bc2 + 5,
               0,
               arg3_m83316b8a3cb11bc2 + 4,
               BASE_LIGHT,
               BASE_LIGHT,
               false
            );
         } else {
            this.generateBox(
               arg0_m83316b8a3cb11bc2,
               arg1_m83316b8a3cb11bc2,
               arg2_m83316b8a3cb11bc2 + 0,
               0,
               arg3_m83316b8a3cb11bc2 + 0,
               arg2_m83316b8a3cb11bc2 + 8 - 1,
               0,
               arg3_m83316b8a3cb11bc2 + 8 - 1,
               BASE_GRAY,
               BASE_GRAY,
               false
            );
         }
      }

      public OceanMonumentPiece(StructurePieceType arg0_m2e25841ffddf12a9, CompoundTag arg1_m2e25841ffddf12a9) {
         super(arg0_m2e25841ffddf12a9, arg1_m2e25841ffddf12a9);
      }

      protected void generateWaterBox(
         WorldGenLevel arg0_m0e827a1874dca978,
         BoundingBox arg1_m0e827a1874dca978,
         int arg2_m0e827a1874dca978,
         int arg3_m0e827a1874dca978,
         int arg4_m0e827a1874dca978,
         int arg5_m0e827a1874dca978,
         int arg6_m0e827a1874dca978,
         int arg7_m0e827a1874dca978
      ) {
         for (int local9_1_m0e827a1874dca978 = arg3_m0e827a1874dca978; local9_1_m0e827a1874dca978 <= arg6_m0e827a1874dca978; local9_1_m0e827a1874dca978++) {
            for (int local10_2_m0e827a1874dca978 = arg2_m0e827a1874dca978; local10_2_m0e827a1874dca978 <= arg5_m0e827a1874dca978; local10_2_m0e827a1874dca978++) {
               for (int local11_3_m0e827a1874dca978 = arg4_m0e827a1874dca978;
                  local11_3_m0e827a1874dca978 <= arg7_m0e827a1874dca978;
                  local11_3_m0e827a1874dca978++
               ) {
                  BlockState local12_4_m0e827a1874dca978 = this.getBlock(
                     arg0_m0e827a1874dca978, local10_2_m0e827a1874dca978, local9_1_m0e827a1874dca978, local11_3_m0e827a1874dca978, arg1_m0e827a1874dca978
                  );
                  if (!FILL_KEEP.contains(local12_4_m0e827a1874dca978.getBlock())) {
                     if (this.getWorldY(local9_1_m0e827a1874dca978) >= arg0_m0e827a1874dca978.getSeaLevel() && local12_4_m0e827a1874dca978 != FILL_BLOCK) {
                        this.placeBlock(
                           arg0_m0e827a1874dca978,
                           Blocks.AIR.defaultBlockState(),
                           local10_2_m0e827a1874dca978,
                           local9_1_m0e827a1874dca978,
                           local11_3_m0e827a1874dca978,
                           arg1_m0e827a1874dca978
                        );
                     } else {
                        this.placeBlock(
                           arg0_m0e827a1874dca978,
                           FILL_BLOCK,
                           local10_2_m0e827a1874dca978,
                           local9_1_m0e827a1874dca978,
                           local11_3_m0e827a1874dca978,
                           arg1_m0e827a1874dca978
                        );
                     }
                  }
               }
            }
         }
      }

      protected OceanMonumentPiece(
         StructurePieceType arg0_md03d5c9756dcff28,
         int arg1_md03d5c9756dcff28,
         Direction arg2_md03d5c9756dcff28,
         OceanMonumentPieces.RoomDefinition arg3_md03d5c9756dcff28,
         int arg4_md03d5c9756dcff28,
         int arg5_md03d5c9756dcff28,
         int arg6_md03d5c9756dcff28
      ) {
         super(
            arg0_md03d5c9756dcff28,
            arg1_md03d5c9756dcff28,
            makeBoundingBox(arg2_md03d5c9756dcff28, arg3_md03d5c9756dcff28, arg4_md03d5c9756dcff28, arg5_md03d5c9756dcff28, arg6_md03d5c9756dcff28)
         );
         this.setOrientation(arg2_md03d5c9756dcff28);
         this.roomDefinition = arg3_md03d5c9756dcff28;
      }
   }

   public static class OceanMonumentSimpleRoom extends OceanMonumentPieces.OceanMonumentPiece {
      private int mainDesign;

      @Override
      public void postProcess(
         WorldGenLevel arg0_m2da26113e63982ba,
         StructureManager arg1_m2da26113e63982ba,
         ChunkGenerator arg2_m2da26113e63982ba,
         RandomSource arg3_m2da26113e63982ba,
         BoundingBox arg4_m2da26113e63982ba,
         ChunkPos arg5_m2da26113e63982ba,
         BlockPos arg6_m2da26113e63982ba
      ) {
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
         }

         if (this.roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 4, 1, 6, 4, 6, BASE_GRAY);
         }

         boolean local8_5_m2da26113e63982ba = this.mainDesign != 0
            && arg3_m2da26113e63982ba.nextBoolean()
            && !this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]
            && !this.roomDefinition.hasOpening[Direction.UP.get3DDataValue()]
            && this.roomDefinition.countOpenings() > 1;
         if (this.mainDesign == 0) {
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 0, 2, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 3, 0, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 2, 0, 0, 2, 2, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 2, 0, 2, 2, 0, BASE_GRAY, BASE_GRAY, false);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 1, 2, 1, arg4_m2da26113e63982ba);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 1, 0, 7, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 3, 0, 7, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 2, 0, 7, 2, 2, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 2, 0, 6, 2, 0, BASE_GRAY, BASE_GRAY, false);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 6, 2, 1, arg4_m2da26113e63982ba);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 5, 2, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 3, 5, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 2, 5, 0, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 2, 7, 2, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 1, 2, 6, arg4_m2da26113e63982ba);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 1, 5, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 3, 5, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 2, 5, 7, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 2, 7, 6, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 6, 2, 6, arg4_m2da26113e63982ba);
            if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 3, 0, 4, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            } else {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 3, 0, 4, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 2, 0, 4, 2, 0, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 0, 4, 1, 1, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 3, 7, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            } else {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 3, 6, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 2, 7, 4, 2, 7, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 6, 4, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 3, 3, 0, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 3, 3, 1, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 2, 3, 0, 2, 4, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 3, 1, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 6, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 2, 3, 7, 2, 4, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 6, 1, 3, 7, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            }
         } else if (this.mainDesign == 1) {
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 2, 1, 2, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 2, 1, 5, 2, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 1, 5, 5, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 5, 1, 2, 5, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 2, 2, 2, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 2, 2, 5, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 5, 2, 5, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, LAMP_BLOCK, 5, 2, 2, arg4_m2da26113e63982ba);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 0, 1, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 1, 0, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 7, 1, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 6, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 6, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 1, 6, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 6, 1, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 1, 1, 7, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 1, 2, 0, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 0, 2, 1, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 1, 2, 7, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 0, 2, 6, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 6, 2, 7, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 7, 2, 6, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 6, 2, 0, arg4_m2da26113e63982ba);
            this.placeBlock(arg0_m2da26113e63982ba, BASE_GRAY, 7, 2, 1, arg4_m2da26113e63982ba);
            if (!this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 2, 0, 6, 2, 0, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (!this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 2, 7, 6, 2, 7, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (!this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 3, 1, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 2, 1, 0, 2, 6, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 1, 0, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (!this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 3, 1, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 2, 1, 7, 2, 6, BASE_GRAY, BASE_GRAY, false);
               this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 1, 1, 7, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
            }
         } else if (this.mainDesign == 2) {
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 2, 0, 0, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 2, 0, 7, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 2, 0, 6, 2, 0, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 2, 7, 6, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 3, 0, 2, 4, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 1, 3, 7, 2, 4, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 0, 4, 2, 0, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 7, 4, 2, 7, BASE_BLACK, BASE_BLACK, false);
            if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
               this.generateWaterBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 0, 4, 2, 0);
            }

            if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
               this.generateWaterBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 7, 4, 2, 7);
            }

            if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
               this.generateWaterBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 0, 1, 3, 0, 2, 4);
            }

            if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
               this.generateWaterBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 7, 1, 3, 7, 2, 4);
            }
         }

         if (local8_5_m2da26113e63982ba) {
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 1, 3, 4, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 2, 3, 4, 2, 4, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(arg0_m2da26113e63982ba, arg4_m2da26113e63982ba, 3, 3, 3, 4, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
         }
      }

      public OceanMonumentSimpleRoom(
         Direction arg0_mf32e6d6fe2c888a1, OceanMonumentPieces.RoomDefinition arg1_mf32e6d6fe2c888a1, RandomSource arg2_mf32e6d6fe2c888a1
      ) {
         super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_ROOM, 1, arg0_mf32e6d6fe2c888a1, arg1_mf32e6d6fe2c888a1, 1, 1, 1);
         this.mainDesign = arg2_mf32e6d6fe2c888a1.nextInt(3);
      }

      public OceanMonumentSimpleRoom(CompoundTag arg0_m580ae0767d89afd5) {
         super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_ROOM, arg0_m580ae0767d89afd5);
      }
   }

   public static class OceanMonumentSimpleTopRoom extends OceanMonumentPieces.OceanMonumentPiece {
      public OceanMonumentSimpleTopRoom(CompoundTag arg0_m599c5ffab412754c) {
         super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_TOP_ROOM, arg0_m599c5ffab412754c);
      }

      public OceanMonumentSimpleTopRoom(Direction arg0_m56a597b4595676a5, OceanMonumentPieces.RoomDefinition arg1_m56a597b4595676a5) {
         super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_TOP_ROOM, 1, arg0_m56a597b4595676a5, arg1_m56a597b4595676a5, 1, 1, 1);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m19b008973afeec93,
         StructureManager arg1_m19b008973afeec93,
         ChunkGenerator arg2_m19b008973afeec93,
         RandomSource arg3_m19b008973afeec93,
         BoundingBox arg4_m19b008973afeec93,
         ChunkPos arg5_m19b008973afeec93,
         BlockPos arg6_m19b008973afeec93
      ) {
         if (this.roomDefinition.index / 25 > 0) {
            this.generateDefaultFloor(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
         }

         if (this.roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
            this.generateBoxOnFillOnly(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 4, 1, 6, 4, 6, BASE_GRAY);
         }

         for (int local8_3_m19b008973afeec93 = 1; local8_3_m19b008973afeec93 <= 6; local8_3_m19b008973afeec93++) {
            for (int local9_4_m19b008973afeec93 = 1; local9_4_m19b008973afeec93 <= 6; local9_4_m19b008973afeec93++) {
               if (arg3_m19b008973afeec93.nextInt(3) != 0) {
                  int local10_7_m19b008973afeec93 = 2 + (arg3_m19b008973afeec93.nextInt(4) == 0 ? 0 : 1);
                  BlockState local11_8_m19b008973afeec93 = Blocks.WET_SPONGE.defaultBlockState();
                  this.generateBox(
                     arg0_m19b008973afeec93,
                     arg4_m19b008973afeec93,
                     local8_3_m19b008973afeec93,
                     local10_7_m19b008973afeec93,
                     local9_4_m19b008973afeec93,
                     local8_3_m19b008973afeec93,
                     3,
                     local9_4_m19b008973afeec93,
                     local11_8_m19b008973afeec93,
                     local11_8_m19b008973afeec93,
                     false
                  );
               }
            }
         }

         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 0, 2, 0, 0, 2, 7, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 7, 2, 0, 7, 2, 7, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 2, 0, 6, 2, 0, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 2, 7, 6, 2, 7, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 0, 1, 3, 0, 2, 4, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 7, 1, 3, 7, 2, 4, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 3, 1, 0, 4, 2, 0, BASE_BLACK, BASE_BLACK, false);
         this.generateBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 3, 1, 7, 4, 2, 7, BASE_BLACK, BASE_BLACK, false);
         if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
            this.generateWaterBox(arg0_m19b008973afeec93, arg4_m19b008973afeec93, 3, 1, 0, 4, 2, 0);
         }
      }
   }

   public static class OceanMonumentWingRoom extends OceanMonumentPieces.OceanMonumentPiece {
      private int mainDesign;

      @Override
      public void postProcess(
         WorldGenLevel arg0_mf09ca23845d11d95,
         StructureManager arg1_mf09ca23845d11d95,
         ChunkGenerator arg2_mf09ca23845d11d95,
         RandomSource arg3_mf09ca23845d11d95,
         BoundingBox arg4_mf09ca23845d11d95,
         ChunkPos arg5_mf09ca23845d11d95,
         BlockPos arg6_mf09ca23845d11d95
      ) {
         if (this.mainDesign == 0) {
            for (int local8_1_mf09ca23845d11d95 = 0; local8_1_mf09ca23845d11d95 < 4; local8_1_mf09ca23845d11d95++) {
               this.generateBox(
                  arg0_mf09ca23845d11d95,
                  arg4_mf09ca23845d11d95,
                  10 - local8_1_mf09ca23845d11d95,
                  3 - local8_1_mf09ca23845d11d95,
                  20 - local8_1_mf09ca23845d11d95,
                  12 + local8_1_mf09ca23845d11d95,
                  3 - local8_1_mf09ca23845d11d95,
                  20,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
            }

            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 7, 0, 6, 15, 0, 16, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 6, 0, 6, 6, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 16, 0, 6, 16, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 7, 1, 7, 7, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 15, 1, 7, 15, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 7, 1, 6, 9, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 13, 1, 6, 15, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 8, 1, 7, 9, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 13, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 9, 0, 5, 13, 0, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 10, 0, 7, 12, 0, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 8, 0, 10, 8, 0, 12, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 14, 0, 10, 14, 0, 12, BASE_BLACK, BASE_BLACK, false);

            for (int local8_3_mf09ca23845d11d95 = 18; local8_3_mf09ca23845d11d95 >= 7; local8_3_mf09ca23845d11d95 -= 3) {
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 6, 3, local8_3_mf09ca23845d11d95, arg4_mf09ca23845d11d95);
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 16, 3, local8_3_mf09ca23845d11d95, arg4_mf09ca23845d11d95);
            }

            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 10, 0, 10, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 12, 0, 10, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 10, 0, 12, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 12, 0, 12, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 8, 3, 6, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 14, 3, 6, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 4, 2, 4, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 4, 1, 4, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 4, 0, 4, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 18, 2, 4, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 18, 1, 4, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 18, 0, 4, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 4, 2, 18, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 4, 1, 18, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 4, 0, 18, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 18, 2, 18, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, 18, 1, 18, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 18, 0, 18, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 9, 7, 20, arg4_mf09ca23845d11d95);
            this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, 13, 7, 20, arg4_mf09ca23845d11d95);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 6, 0, 21, 7, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 15, 0, 21, 16, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
            this.spawnElder(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 11, 2, 16);
         } else if (this.mainDesign == 1) {
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 9, 3, 18, 13, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 9, 0, 18, 9, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 13, 0, 18, 13, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
            int local8_6_mf09ca23845d11d95 = 9;
            int local9_7_mf09ca23845d11d95 = 20;
            int local10_8_mf09ca23845d11d95 = 5;

            for (int local11_9_mf09ca23845d11d95 = 0; local11_9_mf09ca23845d11d95 < 2; local11_9_mf09ca23845d11d95++) {
               this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, local8_6_mf09ca23845d11d95, 6, 20, arg4_mf09ca23845d11d95);
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, local8_6_mf09ca23845d11d95, 5, 20, arg4_mf09ca23845d11d95);
               this.placeBlock(arg0_mf09ca23845d11d95, BASE_LIGHT, local8_6_mf09ca23845d11d95, 4, 20, arg4_mf09ca23845d11d95);
               local8_6_mf09ca23845d11d95 = 13;
            }

            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 7, 3, 7, 15, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            int local11_11_mf09ca23845d11d95 = 10;

            for (int local12_12_mf09ca23845d11d95 = 0; local12_12_mf09ca23845d11d95 < 2; local12_12_mf09ca23845d11d95++) {
               this.generateBox(
                  arg0_mf09ca23845d11d95,
                  arg4_mf09ca23845d11d95,
                  local11_11_mf09ca23845d11d95,
                  0,
                  10,
                  local11_11_mf09ca23845d11d95,
                  6,
                  10,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.generateBox(
                  arg0_mf09ca23845d11d95,
                  arg4_mf09ca23845d11d95,
                  local11_11_mf09ca23845d11d95,
                  0,
                  12,
                  local11_11_mf09ca23845d11d95,
                  6,
                  12,
                  BASE_LIGHT,
                  BASE_LIGHT,
                  false
               );
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, local11_11_mf09ca23845d11d95, 0, 10, arg4_mf09ca23845d11d95);
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, local11_11_mf09ca23845d11d95, 0, 12, arg4_mf09ca23845d11d95);
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, local11_11_mf09ca23845d11d95, 4, 10, arg4_mf09ca23845d11d95);
               this.placeBlock(arg0_mf09ca23845d11d95, LAMP_BLOCK, local11_11_mf09ca23845d11d95, 4, 12, arg4_mf09ca23845d11d95);
               local11_11_mf09ca23845d11d95 = 12;
            }

            int var16 = 8;

            for (int local12_14_mf09ca23845d11d95 = 0; local12_14_mf09ca23845d11d95 < 2; local12_14_mf09ca23845d11d95++) {
               this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, var16, 0, 7, var16, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
               this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, var16, 0, 14, var16, 2, 14, BASE_LIGHT, BASE_LIGHT, false);
               var16 = 14;
            }

            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 8, 3, 8, 8, 3, 13, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 14, 3, 8, 14, 3, 13, BASE_BLACK, BASE_BLACK, false);
            this.spawnElder(arg0_mf09ca23845d11d95, arg4_mf09ca23845d11d95, 11, 5, 13);
         }
      }

      public OceanMonumentWingRoom(CompoundTag arg0_m38d292be20aac8f0) {
         super(StructurePieceType.OCEAN_MONUMENT_WING_ROOM, arg0_m38d292be20aac8f0);
      }

      public OceanMonumentWingRoom(Direction arg0_m0e04dda3fa2f7c5e, BoundingBox arg1_m0e04dda3fa2f7c5e, int arg2_m0e04dda3fa2f7c5e) {
         super(StructurePieceType.OCEAN_MONUMENT_WING_ROOM, arg0_m0e04dda3fa2f7c5e, 1, arg1_m0e04dda3fa2f7c5e);
         this.mainDesign = arg2_m0e04dda3fa2f7c5e & 1;
      }
   }

   static class RoomDefinition {
      final int index;
      final OceanMonumentPieces.RoomDefinition[] connections = new OceanMonumentPieces.RoomDefinition[6];
      final boolean[] hasOpening = new boolean[6];
      boolean claimed;
      boolean isSource;
      private int scanIndex;

      public int countOpenings() {
         int local1_1_m0546cbf70c061b9f = 0;

         for (int local2_2_m0546cbf70c061b9f = 0; local2_2_m0546cbf70c061b9f < 6; local2_2_m0546cbf70c061b9f++) {
            if (this.hasOpening[local2_2_m0546cbf70c061b9f]) {
               local1_1_m0546cbf70c061b9f++;
            }
         }

         return local1_1_m0546cbf70c061b9f;
      }

      public void updateOpenings() {
         for (int local1_1_mc0d3c3fa0af994f1 = 0; local1_1_mc0d3c3fa0af994f1 < 6; local1_1_mc0d3c3fa0af994f1++) {
            this.hasOpening[local1_1_mc0d3c3fa0af994f1] = this.connections[local1_1_mc0d3c3fa0af994f1] != null;
         }
      }

      public void setConnection(Direction arg0_m7ed5f2a5af91e96e, OceanMonumentPieces.RoomDefinition arg1_m7ed5f2a5af91e96e) {
         this.connections[arg0_m7ed5f2a5af91e96e.get3DDataValue()] = arg1_m7ed5f2a5af91e96e;
         arg1_m7ed5f2a5af91e96e.connections[arg0_m7ed5f2a5af91e96e.getOpposite().get3DDataValue()] = this;
      }

      public boolean findSource(int arg0_m7ab9f3780a4efd62) {
         if (this.isSource) {
            return true;
         }

         this.scanIndex = arg0_m7ab9f3780a4efd62;

         for (int local2_2_m7ab9f3780a4efd62 = 0; local2_2_m7ab9f3780a4efd62 < 6; local2_2_m7ab9f3780a4efd62++) {
            if (this.connections[local2_2_m7ab9f3780a4efd62] != null
               && this.hasOpening[local2_2_m7ab9f3780a4efd62]
               && this.connections[local2_2_m7ab9f3780a4efd62].scanIndex != arg0_m7ab9f3780a4efd62
               && this.connections[local2_2_m7ab9f3780a4efd62].findSource(arg0_m7ab9f3780a4efd62)) {
               return true;
            }
         }

         return false;
      }

      public RoomDefinition(int arg0_m6bf212e7fa252c31) {
         this.index = arg0_m6bf212e7fa252c31;
      }

      public boolean isSpecial() {
         return this.index >= 75;
      }
   }
}
