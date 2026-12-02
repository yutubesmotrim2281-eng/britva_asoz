package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class WoodlandMansionPieces {
   public static void generateMansion(
      StructureTemplateManager var0, BlockPos var1, Rotation var2, List<WoodlandMansionPieces.WoodlandMansionPiece> var3, RandomSource var4
   ) {
      WoodlandMansionPieces.MansionGrid var5 = new WoodlandMansionPieces.MansionGrid(var4);
      WoodlandMansionPieces.MansionPiecePlacer var6 = new WoodlandMansionPieces.MansionPiecePlacer(var0, var4);
      var6.createMansion(var1, var2, var3, var5);
   }

   static class FirstFloorRoomCollection extends WoodlandMansionPieces.FloorRoomCollection {
      @Override
      public String get1x2FrontEntrance(RandomSource arg0_mc85acdfe86f31b8b, boolean arg1_mc85acdfe86f31b8b) {
         return "1x2_b" + (arg0_mc85acdfe86f31b8b.nextInt(5) + 1);
      }

      @Override
      public String get1x2SideEntrance(RandomSource arg0_m06e52c17380b7c3d, boolean arg1_m06e52c17380b7c3d) {
         return "1x2_a" + (arg0_m06e52c17380b7c3d.nextInt(9) + 1);
      }

      @Override
      public String get2x2Secret(RandomSource arg0_m6ead8a3d809518db) {
         return "2x2_s1";
      }

      @Override
      public String get1x1Secret(RandomSource arg0_m80f135ea329016b4) {
         return "1x1_as" + (arg0_m80f135ea329016b4.nextInt(4) + 1);
      }

      @Override
      public String get1x1(RandomSource arg0_md189a5484b52c2de) {
         return "1x1_a" + (arg0_md189a5484b52c2de.nextInt(5) + 1);
      }

      @Override
      public String get1x2Secret(RandomSource arg0_m15e06b76e0bd02ce) {
         return "1x2_s" + (arg0_m15e06b76e0bd02ce.nextInt(2) + 1);
      }

      @Override
      public String get2x2(RandomSource arg0_m97df71cbcaaf64ef) {
         return "2x2_a" + (arg0_m97df71cbcaaf64ef.nextInt(4) + 1);
      }
   }

   abstract static class FloorRoomCollection {
      public abstract String get1x2Secret(RandomSource var1);

      public abstract String get1x2FrontEntrance(RandomSource var1, boolean var2);

      public abstract String get2x2(RandomSource var1);

      public abstract String get2x2Secret(RandomSource var1);

      public abstract String get1x2SideEntrance(RandomSource var1, boolean var2);

      public abstract String get1x1(RandomSource var1);

      public abstract String get1x1Secret(RandomSource var1);
   }

   static class MansionGrid {
      private static final int DEFAULT_SIZE = 11;
      private static final int CLEAR = 0;
      private static final int CORRIDOR = 1;
      private static final int ROOM = 2;
      private static final int START_ROOM = 3;
      private static final int TEST_ROOM = 4;
      private static final int BLOCKED = 5;
      private static final int ROOM_1x1 = 65536;
      private static final int ROOM_1x2 = 131072;
      private static final int ROOM_2x2 = 262144;
      private static final int ROOM_ORIGIN_FLAG = 1048576;
      private static final int ROOM_DOOR_FLAG = 2097152;
      private static final int ROOM_STAIRS_FLAG = 4194304;
      private static final int ROOM_CORRIDOR_FLAG = 8388608;
      private static final int ROOM_TYPE_MASK = 983040;
      private static final int ROOM_ID_MASK = 65535;
      private final RandomSource random;
      final WoodlandMansionPieces.SimpleGrid baseGrid;
      final WoodlandMansionPieces.SimpleGrid thirdFloorGrid;
      final WoodlandMansionPieces.SimpleGrid[] floorRooms;
      final int entranceX;
      final int entranceY;

      public MansionGrid(RandomSource arg0_m1df84005aeb15b98) {
         this.random = arg0_m1df84005aeb15b98;
         int local2_1_m1df84005aeb15b98 = 11;
         this.entranceX = 7;
         this.entranceY = 4;
         this.baseGrid = new WoodlandMansionPieces.SimpleGrid(11, 11, 5);
         this.baseGrid.set(this.entranceX, this.entranceY, this.entranceX + 1, this.entranceY + 1, 3);
         this.baseGrid.set(this.entranceX - 1, this.entranceY, this.entranceX - 1, this.entranceY + 1, 2);
         this.baseGrid.set(this.entranceX + 2, this.entranceY - 2, this.entranceX + 3, this.entranceY + 3, 5);
         this.baseGrid.set(this.entranceX + 1, this.entranceY - 2, this.entranceX + 1, this.entranceY - 1, 1);
         this.baseGrid.set(this.entranceX + 1, this.entranceY + 2, this.entranceX + 1, this.entranceY + 3, 1);
         this.baseGrid.set(this.entranceX - 1, this.entranceY - 1, 1);
         this.baseGrid.set(this.entranceX - 1, this.entranceY + 2, 1);
         this.baseGrid.set(0, 0, 11, 1, 5);
         this.baseGrid.set(0, 9, 11, 11, 5);
         this.recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY - 2, Direction.WEST, 6);
         this.recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY + 3, Direction.WEST, 6);
         this.recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY - 1, Direction.WEST, 3);
         this.recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY + 2, Direction.WEST, 3);

         while (this.cleanEdges(this.baseGrid)) {
         }

         this.floorRooms = new WoodlandMansionPieces.SimpleGrid[3];
         this.floorRooms[0] = new WoodlandMansionPieces.SimpleGrid(11, 11, 5);
         this.floorRooms[1] = new WoodlandMansionPieces.SimpleGrid(11, 11, 5);
         this.floorRooms[2] = new WoodlandMansionPieces.SimpleGrid(11, 11, 5);
         this.identifyRooms(this.baseGrid, this.floorRooms[0]);
         this.identifyRooms(this.baseGrid, this.floorRooms[1]);
         this.floorRooms[0].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
         this.floorRooms[1].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
         this.thirdFloorGrid = new WoodlandMansionPieces.SimpleGrid(this.baseGrid.width, this.baseGrid.height, 5);
         this.setupThirdFloor();
         this.identifyRooms(this.thirdFloorGrid, this.floorRooms[2]);
      }

      private void identifyRooms(WoodlandMansionPieces.SimpleGrid arg0_m61d0e70deb0d69f3, WoodlandMansionPieces.SimpleGrid arg1_m61d0e70deb0d69f3) {
         ObjectArrayList<Tuple<Integer, Integer>> local3_1_m61d0e70deb0d69f3 = new ObjectArrayList<>();

         for (int local4_2_m61d0e70deb0d69f3 = 0; local4_2_m61d0e70deb0d69f3 < arg0_m61d0e70deb0d69f3.height; local4_2_m61d0e70deb0d69f3++) {
            for (int local5_3_m61d0e70deb0d69f3 = 0; local5_3_m61d0e70deb0d69f3 < arg0_m61d0e70deb0d69f3.width; local5_3_m61d0e70deb0d69f3++) {
               if (arg0_m61d0e70deb0d69f3.get(local5_3_m61d0e70deb0d69f3, local4_2_m61d0e70deb0d69f3) == 2) {
                  local3_1_m61d0e70deb0d69f3.add(new Tuple<>(local5_3_m61d0e70deb0d69f3, local4_2_m61d0e70deb0d69f3));
               }
            }
         }

         Util.shuffle(local3_1_m61d0e70deb0d69f3, this.random);
         int local4_7_m61d0e70deb0d69f3 = 10;

         for (Tuple<Integer, Integer> local6_9_m61d0e70deb0d69f3 : local3_1_m61d0e70deb0d69f3) {
            int local7_10_m61d0e70deb0d69f3 = local6_9_m61d0e70deb0d69f3.getA();
            int local8_11_m61d0e70deb0d69f3 = local6_9_m61d0e70deb0d69f3.getB();
            if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3) == 0) {
               int local9_12_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3;
               int local10_13_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3;
               int local11_14_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3;
               int local12_15_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3;
               int local13_16_m61d0e70deb0d69f3 = 65536;
               if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 + 1, local8_11_m61d0e70deb0d69f3) == 0
                  && arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 + 1) == 0
                  && arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 + 1, local8_11_m61d0e70deb0d69f3 + 1) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 + 1, local8_11_m61d0e70deb0d69f3) == 2
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 + 1) == 2
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 + 1, local8_11_m61d0e70deb0d69f3 + 1) == 2) {
                  local10_13_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3 + 1;
                  local12_15_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3 + 1;
                  local13_16_m61d0e70deb0d69f3 = 262144;
               } else if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3) == 0
                  && arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 + 1) == 0
                  && arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3 + 1) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3) == 2
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 + 1) == 2
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3 + 1) == 2) {
                  local9_12_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3 - 1;
                  local12_15_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3 + 1;
                  local13_16_m61d0e70deb0d69f3 = 262144;
               } else if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3) == 0
                  && arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 - 1) == 0
                  && arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3 - 1) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3) == 2
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 - 1) == 2
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3 - 1) == 2) {
                  local9_12_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3 - 1;
                  local11_14_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3 - 1;
                  local13_16_m61d0e70deb0d69f3 = 262144;
               } else if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 + 1, local8_11_m61d0e70deb0d69f3) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 + 1, local8_11_m61d0e70deb0d69f3) == 2) {
                  local10_13_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3 + 1;
                  local13_16_m61d0e70deb0d69f3 = 131072;
               } else if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 + 1) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 + 1) == 2) {
                  local12_15_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3 + 1;
                  local13_16_m61d0e70deb0d69f3 = 131072;
               } else if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3 - 1, local8_11_m61d0e70deb0d69f3) == 2) {
                  local9_12_m61d0e70deb0d69f3 = local7_10_m61d0e70deb0d69f3 - 1;
                  local13_16_m61d0e70deb0d69f3 = 131072;
               } else if (arg1_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 - 1) == 0
                  && arg0_m61d0e70deb0d69f3.get(local7_10_m61d0e70deb0d69f3, local8_11_m61d0e70deb0d69f3 - 1) == 2) {
                  local11_14_m61d0e70deb0d69f3 = local8_11_m61d0e70deb0d69f3 - 1;
                  local13_16_m61d0e70deb0d69f3 = 131072;
               }

               int local14_26_m61d0e70deb0d69f3 = this.random.nextBoolean() ? local9_12_m61d0e70deb0d69f3 : local10_13_m61d0e70deb0d69f3;
               int local15_29_m61d0e70deb0d69f3 = this.random.nextBoolean() ? local11_14_m61d0e70deb0d69f3 : local12_15_m61d0e70deb0d69f3;
               int local16_30_m61d0e70deb0d69f3 = 2097152;
               if (!arg0_m61d0e70deb0d69f3.edgesTo(local14_26_m61d0e70deb0d69f3, local15_29_m61d0e70deb0d69f3, 1)) {
                  local14_26_m61d0e70deb0d69f3 = local14_26_m61d0e70deb0d69f3 == local9_12_m61d0e70deb0d69f3
                     ? local10_13_m61d0e70deb0d69f3
                     : local9_12_m61d0e70deb0d69f3;
                  local15_29_m61d0e70deb0d69f3 = local15_29_m61d0e70deb0d69f3 == local11_14_m61d0e70deb0d69f3
                     ? local12_15_m61d0e70deb0d69f3
                     : local11_14_m61d0e70deb0d69f3;
                  if (!arg0_m61d0e70deb0d69f3.edgesTo(local14_26_m61d0e70deb0d69f3, local15_29_m61d0e70deb0d69f3, 1)) {
                     local15_29_m61d0e70deb0d69f3 = local15_29_m61d0e70deb0d69f3 == local11_14_m61d0e70deb0d69f3
                        ? local12_15_m61d0e70deb0d69f3
                        : local11_14_m61d0e70deb0d69f3;
                     if (!arg0_m61d0e70deb0d69f3.edgesTo(local14_26_m61d0e70deb0d69f3, local15_29_m61d0e70deb0d69f3, 1)) {
                        local14_26_m61d0e70deb0d69f3 = local14_26_m61d0e70deb0d69f3 == local9_12_m61d0e70deb0d69f3
                           ? local10_13_m61d0e70deb0d69f3
                           : local9_12_m61d0e70deb0d69f3;
                        local15_29_m61d0e70deb0d69f3 = local15_29_m61d0e70deb0d69f3 == local11_14_m61d0e70deb0d69f3
                           ? local12_15_m61d0e70deb0d69f3
                           : local11_14_m61d0e70deb0d69f3;
                        if (!arg0_m61d0e70deb0d69f3.edgesTo(local14_26_m61d0e70deb0d69f3, local15_29_m61d0e70deb0d69f3, 1)) {
                           local16_30_m61d0e70deb0d69f3 = 0;
                           local14_26_m61d0e70deb0d69f3 = local9_12_m61d0e70deb0d69f3;
                           local15_29_m61d0e70deb0d69f3 = local11_14_m61d0e70deb0d69f3;
                        }
                     }
                  }
               }

               for (int local17_42_m61d0e70deb0d69f3 = local11_14_m61d0e70deb0d69f3;
                  local17_42_m61d0e70deb0d69f3 <= local12_15_m61d0e70deb0d69f3;
                  local17_42_m61d0e70deb0d69f3++
               ) {
                  for (int local18_43_m61d0e70deb0d69f3 = local9_12_m61d0e70deb0d69f3;
                     local18_43_m61d0e70deb0d69f3 <= local10_13_m61d0e70deb0d69f3;
                     local18_43_m61d0e70deb0d69f3++
                  ) {
                     if (local18_43_m61d0e70deb0d69f3 == local14_26_m61d0e70deb0d69f3 && local17_42_m61d0e70deb0d69f3 == local15_29_m61d0e70deb0d69f3) {
                        arg1_m61d0e70deb0d69f3.set(
                           local18_43_m61d0e70deb0d69f3,
                           local17_42_m61d0e70deb0d69f3,
                           1048576 | local16_30_m61d0e70deb0d69f3 | local13_16_m61d0e70deb0d69f3 | local4_7_m61d0e70deb0d69f3
                        );
                     } else {
                        arg1_m61d0e70deb0d69f3.set(
                           local18_43_m61d0e70deb0d69f3, local17_42_m61d0e70deb0d69f3, local13_16_m61d0e70deb0d69f3 | local4_7_m61d0e70deb0d69f3
                        );
                     }
                  }
               }

               local4_7_m61d0e70deb0d69f3++;
            }
         }
      }

      @Nullable
      public Direction get1x2RoomDirection(
         WoodlandMansionPieces.SimpleGrid arg0_mcad6e050145ea112,
         int arg1_mcad6e050145ea112,
         int arg2_mcad6e050145ea112,
         int arg3_mcad6e050145ea112,
         int arg4_mcad6e050145ea112
      ) {
         for (Direction local7_2_mcad6e050145ea112 : Direction.Plane.HORIZONTAL) {
            if (this.isRoomId(
               arg0_mcad6e050145ea112,
               arg1_mcad6e050145ea112 + local7_2_mcad6e050145ea112.getStepX(),
               arg2_mcad6e050145ea112 + local7_2_mcad6e050145ea112.getStepZ(),
               arg3_mcad6e050145ea112,
               arg4_mcad6e050145ea112
            )) {
               return local7_2_mcad6e050145ea112;
            }
         }

         return null;
      }

      public boolean isRoomId(
         WoodlandMansionPieces.SimpleGrid arg0_m612b0ef7e91d082d,
         int arg1_m612b0ef7e91d082d,
         int arg2_m612b0ef7e91d082d,
         int arg3_m612b0ef7e91d082d,
         int arg4_m612b0ef7e91d082d
      ) {
         return (this.floorRooms[arg3_m612b0ef7e91d082d].get(arg1_m612b0ef7e91d082d, arg2_m612b0ef7e91d082d) & 65535) == arg4_m612b0ef7e91d082d;
      }

      private boolean cleanEdges(WoodlandMansionPieces.SimpleGrid arg0_mb2982f8c26df73ff) {
         boolean local2_1_mb2982f8c26df73ff = false;

         for (int local3_2_mb2982f8c26df73ff = 0; local3_2_mb2982f8c26df73ff < arg0_mb2982f8c26df73ff.height; local3_2_mb2982f8c26df73ff++) {
            for (int local4_3_mb2982f8c26df73ff = 0; local4_3_mb2982f8c26df73ff < arg0_mb2982f8c26df73ff.width; local4_3_mb2982f8c26df73ff++) {
               if (arg0_mb2982f8c26df73ff.get(local4_3_mb2982f8c26df73ff, local3_2_mb2982f8c26df73ff) == 0) {
                  int local5_4_mb2982f8c26df73ff = 0;
                  local5_4_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff + 1, local3_2_mb2982f8c26df73ff) ? 1 : 0;
                  local5_4_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff - 1, local3_2_mb2982f8c26df73ff) ? 1 : 0;
                  local5_4_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff, local3_2_mb2982f8c26df73ff + 1) ? 1 : 0;
                  local5_4_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff, local3_2_mb2982f8c26df73ff - 1) ? 1 : 0;
                  if (local5_4_mb2982f8c26df73ff >= 3) {
                     arg0_mb2982f8c26df73ff.set(local4_3_mb2982f8c26df73ff, local3_2_mb2982f8c26df73ff, 2);
                     local2_1_mb2982f8c26df73ff = true;
                  } else if (local5_4_mb2982f8c26df73ff == 2) {
                     int local6_14_mb2982f8c26df73ff = 0;
                     local6_14_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff + 1, local3_2_mb2982f8c26df73ff + 1) ? 1 : 0;
                     local6_14_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff - 1, local3_2_mb2982f8c26df73ff + 1) ? 1 : 0;
                     local6_14_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff + 1, local3_2_mb2982f8c26df73ff - 1) ? 1 : 0;
                     local6_14_mb2982f8c26df73ff += isHouse(arg0_mb2982f8c26df73ff, local4_3_mb2982f8c26df73ff - 1, local3_2_mb2982f8c26df73ff - 1) ? 1 : 0;
                     if (local6_14_mb2982f8c26df73ff <= 1) {
                        arg0_mb2982f8c26df73ff.set(local4_3_mb2982f8c26df73ff, local3_2_mb2982f8c26df73ff, 2);
                        local2_1_mb2982f8c26df73ff = true;
                     }
                  }
               }
            }
         }

         return local2_1_mb2982f8c26df73ff;
      }

      private void setupThirdFloor() {
         List<Tuple<Integer, Integer>> local1_1_m3421ac1ecc44ad54 = Lists.newArrayList();
         WoodlandMansionPieces.SimpleGrid local2_2_m3421ac1ecc44ad54 = this.floorRooms[1];

         for (int local3_3_m3421ac1ecc44ad54 = 0; local3_3_m3421ac1ecc44ad54 < this.thirdFloorGrid.height; local3_3_m3421ac1ecc44ad54++) {
            for (int local4_4_m3421ac1ecc44ad54 = 0; local4_4_m3421ac1ecc44ad54 < this.thirdFloorGrid.width; local4_4_m3421ac1ecc44ad54++) {
               int local5_5_m3421ac1ecc44ad54 = local2_2_m3421ac1ecc44ad54.get(local4_4_m3421ac1ecc44ad54, local3_3_m3421ac1ecc44ad54);
               int local6_6_m3421ac1ecc44ad54 = local5_5_m3421ac1ecc44ad54 & 983040;
               if (local6_6_m3421ac1ecc44ad54 == 131072 && (local5_5_m3421ac1ecc44ad54 & 2097152) == 2097152) {
                  local1_1_m3421ac1ecc44ad54.add(new Tuple<>(local4_4_m3421ac1ecc44ad54, local3_3_m3421ac1ecc44ad54));
               }
            }
         }

         if (local1_1_m3421ac1ecc44ad54.isEmpty()) {
            this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
         } else {
            Tuple<Integer, Integer> local3_11_m3421ac1ecc44ad54 = local1_1_m3421ac1ecc44ad54.get(this.random.nextInt(local1_1_m3421ac1ecc44ad54.size()));
            int local4_12_m3421ac1ecc44ad54 = local2_2_m3421ac1ecc44ad54.get(local3_11_m3421ac1ecc44ad54.getA(), local3_11_m3421ac1ecc44ad54.getB());
            local2_2_m3421ac1ecc44ad54.set(local3_11_m3421ac1ecc44ad54.getA(), local3_11_m3421ac1ecc44ad54.getB(), local4_12_m3421ac1ecc44ad54 | 4194304);
            Direction local5_13_m3421ac1ecc44ad54 = this.get1x2RoomDirection(
               this.baseGrid, local3_11_m3421ac1ecc44ad54.getA(), local3_11_m3421ac1ecc44ad54.getB(), 1, local4_12_m3421ac1ecc44ad54 & 65535
            );
            int local6_14_m3421ac1ecc44ad54 = local3_11_m3421ac1ecc44ad54.getA() + local5_13_m3421ac1ecc44ad54.getStepX();
            int local7_15_m3421ac1ecc44ad54 = local3_11_m3421ac1ecc44ad54.getB() + local5_13_m3421ac1ecc44ad54.getStepZ();

            for (int local8_16_m3421ac1ecc44ad54 = 0; local8_16_m3421ac1ecc44ad54 < this.thirdFloorGrid.height; local8_16_m3421ac1ecc44ad54++) {
               for (int local9_17_m3421ac1ecc44ad54 = 0; local9_17_m3421ac1ecc44ad54 < this.thirdFloorGrid.width; local9_17_m3421ac1ecc44ad54++) {
                  if (!isHouse(this.baseGrid, local9_17_m3421ac1ecc44ad54, local8_16_m3421ac1ecc44ad54)) {
                     this.thirdFloorGrid.set(local9_17_m3421ac1ecc44ad54, local8_16_m3421ac1ecc44ad54, 5);
                  } else if (local9_17_m3421ac1ecc44ad54 == local3_11_m3421ac1ecc44ad54.getA()
                     && local8_16_m3421ac1ecc44ad54 == local3_11_m3421ac1ecc44ad54.getB()) {
                     this.thirdFloorGrid.set(local9_17_m3421ac1ecc44ad54, local8_16_m3421ac1ecc44ad54, 3);
                  } else if (local9_17_m3421ac1ecc44ad54 == local6_14_m3421ac1ecc44ad54 && local8_16_m3421ac1ecc44ad54 == local7_15_m3421ac1ecc44ad54) {
                     this.thirdFloorGrid.set(local9_17_m3421ac1ecc44ad54, local8_16_m3421ac1ecc44ad54, 3);
                     this.floorRooms[2].set(local9_17_m3421ac1ecc44ad54, local8_16_m3421ac1ecc44ad54, 8388608);
                  }
               }
            }

            List<Direction> local8_23_m3421ac1ecc44ad54 = Lists.newArrayList();

            for (Direction local10_25_m3421ac1ecc44ad54 : Direction.Plane.HORIZONTAL) {
               if (this.thirdFloorGrid
                     .get(
                        local6_14_m3421ac1ecc44ad54 + local10_25_m3421ac1ecc44ad54.getStepX(),
                        local7_15_m3421ac1ecc44ad54 + local10_25_m3421ac1ecc44ad54.getStepZ()
                     )
                  == 0) {
                  local8_23_m3421ac1ecc44ad54.add(local10_25_m3421ac1ecc44ad54);
               }
            }

            if (local8_23_m3421ac1ecc44ad54.isEmpty()) {
               this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
               local2_2_m3421ac1ecc44ad54.set(local3_11_m3421ac1ecc44ad54.getA(), local3_11_m3421ac1ecc44ad54.getB(), local4_12_m3421ac1ecc44ad54);
            } else {
               Direction local9_29_m3421ac1ecc44ad54 = local8_23_m3421ac1ecc44ad54.get(this.random.nextInt(local8_23_m3421ac1ecc44ad54.size()));
               this.recursiveCorridor(
                  this.thirdFloorGrid,
                  local6_14_m3421ac1ecc44ad54 + local9_29_m3421ac1ecc44ad54.getStepX(),
                  local7_15_m3421ac1ecc44ad54 + local9_29_m3421ac1ecc44ad54.getStepZ(),
                  local9_29_m3421ac1ecc44ad54,
                  4
               );

               while (this.cleanEdges(this.thirdFloorGrid)) {
               }
            }
         }
      }

      private void recursiveCorridor(
         WoodlandMansionPieces.SimpleGrid arg0_m6194c2ace959f6c9,
         int arg1_m6194c2ace959f6c9,
         int arg2_m6194c2ace959f6c9,
         Direction arg3_m6194c2ace959f6c9,
         int arg4_m6194c2ace959f6c9
      ) {
         if (arg4_m6194c2ace959f6c9 > 0) {
            arg0_m6194c2ace959f6c9.set(arg1_m6194c2ace959f6c9, arg2_m6194c2ace959f6c9, 1);
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepX(), arg2_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepZ(), 0, 1
            );

            for (int local6_1_m6194c2ace959f6c9 = 0; local6_1_m6194c2ace959f6c9 < 8; local6_1_m6194c2ace959f6c9++) {
               Direction local7_2_m6194c2ace959f6c9 = Direction.from2DDataValue(this.random.nextInt(4));
               if (local7_2_m6194c2ace959f6c9 != arg3_m6194c2ace959f6c9.getOpposite()
                  && (local7_2_m6194c2ace959f6c9 != Direction.EAST || !this.random.nextBoolean())) {
                  int local8_4_m6194c2ace959f6c9 = arg1_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepX();
                  int local9_5_m6194c2ace959f6c9 = arg2_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepZ();
                  if (arg0_m6194c2ace959f6c9.get(
                           local8_4_m6194c2ace959f6c9 + local7_2_m6194c2ace959f6c9.getStepX(),
                           local9_5_m6194c2ace959f6c9 + local7_2_m6194c2ace959f6c9.getStepZ()
                        )
                        == 0
                     && arg0_m6194c2ace959f6c9.get(
                           local8_4_m6194c2ace959f6c9 + local7_2_m6194c2ace959f6c9.getStepX() * 2,
                           local9_5_m6194c2ace959f6c9 + local7_2_m6194c2ace959f6c9.getStepZ() * 2
                        )
                        == 0) {
                     this.recursiveCorridor(
                        arg0_m6194c2ace959f6c9,
                        arg1_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepX() + local7_2_m6194c2ace959f6c9.getStepX(),
                        arg2_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepZ() + local7_2_m6194c2ace959f6c9.getStepZ(),
                        local7_2_m6194c2ace959f6c9,
                        arg4_m6194c2ace959f6c9 - 1
                     );
                     break;
                  }
               }
            }

            Direction local6_8_m6194c2ace959f6c9 = arg3_m6194c2ace959f6c9.getClockWise();
            Direction local7_9_m6194c2ace959f6c9 = arg3_m6194c2ace959f6c9.getCounterClockWise();
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + local6_8_m6194c2ace959f6c9.getStepX(), arg2_m6194c2ace959f6c9 + local6_8_m6194c2ace959f6c9.getStepZ(), 0, 2
            );
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + local7_9_m6194c2ace959f6c9.getStepX(), arg2_m6194c2ace959f6c9 + local7_9_m6194c2ace959f6c9.getStepZ(), 0, 2
            );
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepX() + local6_8_m6194c2ace959f6c9.getStepX(),
               arg2_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepZ() + local6_8_m6194c2ace959f6c9.getStepZ(),
               0,
               2
            );
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepX() + local7_9_m6194c2ace959f6c9.getStepX(),
               arg2_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepZ() + local7_9_m6194c2ace959f6c9.getStepZ(),
               0,
               2
            );
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepX() * 2, arg2_m6194c2ace959f6c9 + arg3_m6194c2ace959f6c9.getStepZ() * 2, 0, 2
            );
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + local6_8_m6194c2ace959f6c9.getStepX() * 2, arg2_m6194c2ace959f6c9 + local6_8_m6194c2ace959f6c9.getStepZ() * 2, 0, 2
            );
            arg0_m6194c2ace959f6c9.setif(
               arg1_m6194c2ace959f6c9 + local7_9_m6194c2ace959f6c9.getStepX() * 2, arg2_m6194c2ace959f6c9 + local7_9_m6194c2ace959f6c9.getStepZ() * 2, 0, 2
            );
         }
      }

      public static boolean isHouse(WoodlandMansionPieces.SimpleGrid arg0_m4eacea515e9f57d3, int arg1_m4eacea515e9f57d3, int arg2_m4eacea515e9f57d3) {
         int local3_1_m4eacea515e9f57d3 = arg0_m4eacea515e9f57d3.get(arg1_m4eacea515e9f57d3, arg2_m4eacea515e9f57d3);
         return local3_1_m4eacea515e9f57d3 == 1 || local3_1_m4eacea515e9f57d3 == 2 || local3_1_m4eacea515e9f57d3 == 3 || local3_1_m4eacea515e9f57d3 == 4;
      }
   }

   static class MansionPiecePlacer {
      private final StructureTemplateManager structureTemplateManager;
      private final RandomSource random;
      private int startX;
      private int startY;

      private void traverseWallPiece(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_m79cd06db2e8a47b4, WoodlandMansionPieces.PlacementData arg1_m79cd06db2e8a47b4
      ) {
         arg0_m79cd06db2e8a47b4.add(
            new WoodlandMansionPieces.WoodlandMansionPiece(
               this.structureTemplateManager,
               arg1_m79cd06db2e8a47b4.wallType,
               arg1_m79cd06db2e8a47b4.position.relative(arg1_m79cd06db2e8a47b4.rotation.rotate(Direction.EAST), 7),
               arg1_m79cd06db2e8a47b4.rotation
            )
         );
         arg1_m79cd06db2e8a47b4.position = arg1_m79cd06db2e8a47b4.position.relative(arg1_m79cd06db2e8a47b4.rotation.rotate(Direction.SOUTH), 8);
      }

      private void addRoom2x2Secret(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_mff8fc5738202cadf,
         BlockPos arg1_mff8fc5738202cadf,
         Rotation arg2_mff8fc5738202cadf,
         WoodlandMansionPieces.FloorRoomCollection arg3_mff8fc5738202cadf
      ) {
         BlockPos local5_1_mff8fc5738202cadf = arg1_mff8fc5738202cadf.relative(arg2_mff8fc5738202cadf.rotate(Direction.EAST), 1);
         arg0_mff8fc5738202cadf.add(
            new WoodlandMansionPieces.WoodlandMansionPiece(
               this.structureTemplateManager, arg3_mff8fc5738202cadf.get2x2Secret(this.random), local5_1_mff8fc5738202cadf, arg2_mff8fc5738202cadf, Mirror.NONE
            )
         );
      }

      public MansionPiecePlacer(StructureTemplateManager arg0_md2b02c9276f48f14, RandomSource arg1_md2b02c9276f48f14) {
         this.structureTemplateManager = arg0_md2b02c9276f48f14;
         this.random = arg1_md2b02c9276f48f14;
      }

      private void traverseInnerTurn(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_m5f719b303849e29f, WoodlandMansionPieces.PlacementData arg1_m5f719b303849e29f
      ) {
         arg1_m5f719b303849e29f.position = arg1_m5f719b303849e29f.position.relative(arg1_m5f719b303849e29f.rotation.rotate(Direction.SOUTH), 6);
         arg1_m5f719b303849e29f.position = arg1_m5f719b303849e29f.position.relative(arg1_m5f719b303849e29f.rotation.rotate(Direction.EAST), 8);
         arg1_m5f719b303849e29f.rotation = arg1_m5f719b303849e29f.rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
      }

      private void addRoom1x2(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_m91949bd70c9c959c,
         BlockPos arg1_m91949bd70c9c959c,
         Rotation arg2_m91949bd70c9c959c,
         Direction arg3_m91949bd70c9c959c,
         Direction arg4_m91949bd70c9c959c,
         WoodlandMansionPieces.FloorRoomCollection arg5_m91949bd70c9c959c,
         boolean arg6_m91949bd70c9c959c
      ) {
         if (arg4_m91949bd70c9c959c == Direction.EAST && arg3_m91949bd70c9c959c == Direction.SOUTH) {
            BlockPos local8_1_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 1);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_1_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.EAST && arg3_m91949bd70c9c959c == Direction.NORTH) {
            BlockPos local8_4_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 1);
            local8_4_m91949bd70c9c959c = local8_4_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.SOUTH), 6);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_4_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c,
                  Mirror.LEFT_RIGHT
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.WEST && arg3_m91949bd70c9c959c == Direction.NORTH) {
            BlockPos local8_7_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 7);
            local8_7_m91949bd70c9c959c = local8_7_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.SOUTH), 6);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_7_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_180)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.WEST && arg3_m91949bd70c9c959c == Direction.SOUTH) {
            BlockPos local8_10_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 7);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_10_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c,
                  Mirror.FRONT_BACK
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.SOUTH && arg3_m91949bd70c9c959c == Direction.EAST) {
            BlockPos local8_13_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 1);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_13_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_90),
                  Mirror.LEFT_RIGHT
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.SOUTH && arg3_m91949bd70c9c959c == Direction.WEST) {
            BlockPos local8_16_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 7);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_16_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_90)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.NORTH && arg3_m91949bd70c9c959c == Direction.WEST) {
            BlockPos local8_19_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 7);
            local8_19_m91949bd70c9c959c = local8_19_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.SOUTH), 6);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_19_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_90),
                  Mirror.FRONT_BACK
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.NORTH && arg3_m91949bd70c9c959c == Direction.EAST) {
            BlockPos local8_22_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 1);
            local8_22_m91949bd70c9c959c = local8_22_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.SOUTH), 6);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2SideEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_22_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.COUNTERCLOCKWISE_90)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.SOUTH && arg3_m91949bd70c9c959c == Direction.NORTH) {
            BlockPos local8_25_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 1);
            local8_25_m91949bd70c9c959c = local8_25_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.NORTH), 8);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2FrontEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_25_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.NORTH && arg3_m91949bd70c9c959c == Direction.SOUTH) {
            BlockPos local8_28_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 7);
            local8_28_m91949bd70c9c959c = local8_28_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.SOUTH), 14);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2FrontEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_28_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_180)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.WEST && arg3_m91949bd70c9c959c == Direction.EAST) {
            BlockPos local8_31_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 15);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2FrontEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_31_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_90)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.EAST && arg3_m91949bd70c9c959c == Direction.WEST) {
            BlockPos local8_34_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.WEST), 7);
            local8_34_m91949bd70c9c959c = local8_34_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.SOUTH), 6);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2FrontEntrance(this.random, arg6_m91949bd70c9c959c),
                  local8_34_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.COUNTERCLOCKWISE_90)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.UP && arg3_m91949bd70c9c959c == Direction.EAST) {
            BlockPos local8_37_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 15);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager,
                  arg5_m91949bd70c9c959c.get1x2Secret(this.random),
                  local8_37_m91949bd70c9c959c,
                  arg2_m91949bd70c9c959c.getRotated(Rotation.CLOCKWISE_90)
               )
            );
         } else if (arg4_m91949bd70c9c959c == Direction.UP && arg3_m91949bd70c9c959c == Direction.SOUTH) {
            BlockPos local8_40_m91949bd70c9c959c = arg1_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.EAST), 1);
            local8_40_m91949bd70c9c959c = local8_40_m91949bd70c9c959c.relative(arg2_m91949bd70c9c959c.rotate(Direction.NORTH), 0);
            arg0_m91949bd70c9c959c.add(
               new WoodlandMansionPieces.WoodlandMansionPiece(
                  this.structureTemplateManager, arg5_m91949bd70c9c959c.get1x2Secret(this.random), local8_40_m91949bd70c9c959c, arg2_m91949bd70c9c959c
               )
            );
         }
      }

      private void traverseTurn(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_mc05011c65381e10b, WoodlandMansionPieces.PlacementData arg1_mc05011c65381e10b
      ) {
         arg1_mc05011c65381e10b.position = arg1_mc05011c65381e10b.position.relative(arg1_mc05011c65381e10b.rotation.rotate(Direction.SOUTH), -1);
         arg0_mc05011c65381e10b.add(
            new WoodlandMansionPieces.WoodlandMansionPiece(
               this.structureTemplateManager, "wall_corner", arg1_mc05011c65381e10b.position, arg1_mc05011c65381e10b.rotation
            )
         );
         arg1_mc05011c65381e10b.position = arg1_mc05011c65381e10b.position.relative(arg1_mc05011c65381e10b.rotation.rotate(Direction.SOUTH), -7);
         arg1_mc05011c65381e10b.position = arg1_mc05011c65381e10b.position.relative(arg1_mc05011c65381e10b.rotation.rotate(Direction.WEST), -6);
         arg1_mc05011c65381e10b.rotation = arg1_mc05011c65381e10b.rotation.getRotated(Rotation.CLOCKWISE_90);
      }

      private void createRoof(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_meb5d8ba080e02db7,
         BlockPos arg1_meb5d8ba080e02db7,
         Rotation arg2_meb5d8ba080e02db7,
         WoodlandMansionPieces.SimpleGrid arg3_meb5d8ba080e02db7,
         @Nullable WoodlandMansionPieces.SimpleGrid arg4_meb5d8ba080e02db7
      ) {
         for (int local6_1_meb5d8ba080e02db7 = 0; local6_1_meb5d8ba080e02db7 < arg3_meb5d8ba080e02db7.height; local6_1_meb5d8ba080e02db7++) {
            for (int local7_2_meb5d8ba080e02db7 = 0; local7_2_meb5d8ba080e02db7 < arg3_meb5d8ba080e02db7.width; local7_2_meb5d8ba080e02db7++) {
               BlockPos local8_3_meb5d8ba080e02db7 = arg1_meb5d8ba080e02db7.relative(
                  arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 8 + (local6_1_meb5d8ba080e02db7 - this.startY) * 8
               );
               local8_3_meb5d8ba080e02db7 = local8_3_meb5d8ba080e02db7.relative(
                  arg2_meb5d8ba080e02db7.rotate(Direction.EAST), (local7_2_meb5d8ba080e02db7 - this.startX) * 8
               );
               boolean local9_6_meb5d8ba080e02db7 = arg4_meb5d8ba080e02db7 != null
                  && WoodlandMansionPieces.MansionGrid.isHouse(arg4_meb5d8ba080e02db7, local7_2_meb5d8ba080e02db7, local6_1_meb5d8ba080e02db7);
               if (WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_2_meb5d8ba080e02db7, local6_1_meb5d8ba080e02db7)
                  && !local9_6_meb5d8ba080e02db7) {
                  arg0_meb5d8ba080e02db7.add(
                     new WoodlandMansionPieces.WoodlandMansionPiece(
                        this.structureTemplateManager, "roof", local8_3_meb5d8ba080e02db7.above(3), arg2_meb5d8ba080e02db7
                     )
                  );
                  if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_2_meb5d8ba080e02db7 + 1, local6_1_meb5d8ba080e02db7)) {
                     BlockPos local10_7_meb5d8ba080e02db7 = local8_3_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 6);
                     arg0_meb5d8ba080e02db7.add(
                        new WoodlandMansionPieces.WoodlandMansionPiece(
                           this.structureTemplateManager, "roof_front", local10_7_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7
                        )
                     );
                  }

                  if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_2_meb5d8ba080e02db7 - 1, local6_1_meb5d8ba080e02db7)) {
                     BlockPos local10_9_meb5d8ba080e02db7 = local8_3_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 0);
                     local10_9_meb5d8ba080e02db7 = local10_9_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 7);
                     arg0_meb5d8ba080e02db7.add(
                        new WoodlandMansionPieces.WoodlandMansionPiece(
                           this.structureTemplateManager, "roof_front", local10_9_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_180)
                        )
                     );
                  }

                  if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_2_meb5d8ba080e02db7, local6_1_meb5d8ba080e02db7 - 1)) {
                     BlockPos local10_11_meb5d8ba080e02db7 = local8_3_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.WEST), 1);
                     arg0_meb5d8ba080e02db7.add(
                        new WoodlandMansionPieces.WoodlandMansionPiece(
                           this.structureTemplateManager,
                           "roof_front",
                           local10_11_meb5d8ba080e02db7,
                           arg2_meb5d8ba080e02db7.getRotated(Rotation.COUNTERCLOCKWISE_90)
                        )
                     );
                  }

                  if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_2_meb5d8ba080e02db7, local6_1_meb5d8ba080e02db7 + 1)) {
                     BlockPos local10_13_meb5d8ba080e02db7 = local8_3_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 6);
                     local10_13_meb5d8ba080e02db7 = local10_13_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 6);
                     arg0_meb5d8ba080e02db7.add(
                        new WoodlandMansionPieces.WoodlandMansionPiece(
                           this.structureTemplateManager, "roof_front", local10_13_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_90)
                        )
                     );
                  }
               }
            }
         }

         if (arg4_meb5d8ba080e02db7 != null) {
            for (int local6_17_meb5d8ba080e02db7 = 0; local6_17_meb5d8ba080e02db7 < arg3_meb5d8ba080e02db7.height; local6_17_meb5d8ba080e02db7++) {
               for (int local7_18_meb5d8ba080e02db7 = 0; local7_18_meb5d8ba080e02db7 < arg3_meb5d8ba080e02db7.width; local7_18_meb5d8ba080e02db7++) {
                  BlockPos local8_19_meb5d8ba080e02db7 = arg1_meb5d8ba080e02db7.relative(
                     arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 8 + (local6_17_meb5d8ba080e02db7 - this.startY) * 8
                  );
                  local8_19_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(
                     arg2_meb5d8ba080e02db7.rotate(Direction.EAST), (local7_18_meb5d8ba080e02db7 - this.startX) * 8
                  );
                  boolean local9_20_meb5d8ba080e02db7 = WoodlandMansionPieces.MansionGrid.isHouse(
                     arg4_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7
                  );
                  if (WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7)
                     && local9_20_meb5d8ba080e02db7) {
                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7 + 1, local6_17_meb5d8ba080e02db7)) {
                        BlockPos local10_21_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 7);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager, "small_wall", local10_21_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7
                           )
                        );
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7 - 1, local6_17_meb5d8ba080e02db7)) {
                        BlockPos local10_23_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.WEST), 1);
                        local10_23_meb5d8ba080e02db7 = local10_23_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 6);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "small_wall",
                              local10_23_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_180)
                           )
                        );
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7 - 1)) {
                        BlockPos local10_25_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.WEST), 0);
                        local10_25_meb5d8ba080e02db7 = local10_25_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.NORTH), 1);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "small_wall",
                              local10_25_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.COUNTERCLOCKWISE_90)
                           )
                        );
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7 + 1)) {
                        BlockPos local10_27_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 6);
                        local10_27_meb5d8ba080e02db7 = local10_27_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 7);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "small_wall",
                              local10_27_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_90)
                           )
                        );
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7 + 1, local6_17_meb5d8ba080e02db7)) {
                        if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7 - 1)) {
                           BlockPos local10_29_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 7);
                           local10_29_meb5d8ba080e02db7 = local10_29_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.NORTH), 2);
                           arg0_meb5d8ba080e02db7.add(
                              new WoodlandMansionPieces.WoodlandMansionPiece(
                                 this.structureTemplateManager, "small_wall_corner", local10_29_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7
                              )
                           );
                        }

                        if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7 + 1)) {
                           BlockPos local10_31_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 8);
                           local10_31_meb5d8ba080e02db7 = local10_31_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 7);
                           arg0_meb5d8ba080e02db7.add(
                              new WoodlandMansionPieces.WoodlandMansionPiece(
                                 this.structureTemplateManager,
                                 "small_wall_corner",
                                 local10_31_meb5d8ba080e02db7,
                                 arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_90)
                              )
                           );
                        }
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7 - 1, local6_17_meb5d8ba080e02db7)) {
                        if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7 - 1)) {
                           BlockPos local10_33_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.WEST), 2);
                           local10_33_meb5d8ba080e02db7 = local10_33_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.NORTH), 1);
                           arg0_meb5d8ba080e02db7.add(
                              new WoodlandMansionPieces.WoodlandMansionPiece(
                                 this.structureTemplateManager,
                                 "small_wall_corner",
                                 local10_33_meb5d8ba080e02db7,
                                 arg2_meb5d8ba080e02db7.getRotated(Rotation.COUNTERCLOCKWISE_90)
                              )
                           );
                        }

                        if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_18_meb5d8ba080e02db7, local6_17_meb5d8ba080e02db7 + 1)) {
                           BlockPos local10_35_meb5d8ba080e02db7 = local8_19_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.WEST), 1);
                           local10_35_meb5d8ba080e02db7 = local10_35_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 8);
                           arg0_meb5d8ba080e02db7.add(
                              new WoodlandMansionPieces.WoodlandMansionPiece(
                                 this.structureTemplateManager,
                                 "small_wall_corner",
                                 local10_35_meb5d8ba080e02db7,
                                 arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_180)
                              )
                           );
                        }
                     }
                  }
               }
            }
         }

         for (int local6_39_meb5d8ba080e02db7 = 0; local6_39_meb5d8ba080e02db7 < arg3_meb5d8ba080e02db7.height; local6_39_meb5d8ba080e02db7++) {
            for (int local7_40_meb5d8ba080e02db7 = 0; local7_40_meb5d8ba080e02db7 < arg3_meb5d8ba080e02db7.width; local7_40_meb5d8ba080e02db7++) {
               BlockPos local8_41_meb5d8ba080e02db7 = arg1_meb5d8ba080e02db7.relative(
                  arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 8 + (local6_39_meb5d8ba080e02db7 - this.startY) * 8
               );
               local8_41_meb5d8ba080e02db7 = local8_41_meb5d8ba080e02db7.relative(
                  arg2_meb5d8ba080e02db7.rotate(Direction.EAST), (local7_40_meb5d8ba080e02db7 - this.startX) * 8
               );
               boolean local9_44_meb5d8ba080e02db7 = arg4_meb5d8ba080e02db7 != null
                  && WoodlandMansionPieces.MansionGrid.isHouse(arg4_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7, local6_39_meb5d8ba080e02db7);
               if (WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7, local6_39_meb5d8ba080e02db7)
                  && !local9_44_meb5d8ba080e02db7) {
                  if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7 + 1, local6_39_meb5d8ba080e02db7)) {
                     BlockPos local10_45_meb5d8ba080e02db7 = local8_41_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 6);
                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7, local6_39_meb5d8ba080e02db7 + 1)) {
                        BlockPos local11_46_meb5d8ba080e02db7 = local10_45_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 6);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager, "roof_corner", local11_46_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7
                           )
                        );
                     } else if (WoodlandMansionPieces.MansionGrid.isHouse(
                        arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7 + 1, local6_39_meb5d8ba080e02db7 + 1
                     )) {
                        BlockPos local11_49_meb5d8ba080e02db7 = local10_45_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 5);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager, "roof_inner_corner", local11_49_meb5d8ba080e02db7, arg2_meb5d8ba080e02db7
                           )
                        );
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7, local6_39_meb5d8ba080e02db7 - 1)) {
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "roof_corner",
                              local10_45_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.COUNTERCLOCKWISE_90)
                           )
                        );
                     } else if (WoodlandMansionPieces.MansionGrid.isHouse(
                        arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7 + 1, local6_39_meb5d8ba080e02db7 - 1
                     )) {
                        BlockPos local11_52_meb5d8ba080e02db7 = local8_41_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 9);
                        local11_52_meb5d8ba080e02db7 = local11_52_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.NORTH), 2);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "roof_inner_corner",
                              local11_52_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_90)
                           )
                        );
                     }
                  }

                  if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7 - 1, local6_39_meb5d8ba080e02db7)) {
                     BlockPos local10_54_meb5d8ba080e02db7 = local8_41_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.EAST), 0);
                     local10_54_meb5d8ba080e02db7 = local10_54_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 0);
                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7, local6_39_meb5d8ba080e02db7 + 1)) {
                        BlockPos local11_55_meb5d8ba080e02db7 = local10_54_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 6);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "roof_corner",
                              local11_55_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_90)
                           )
                        );
                     } else if (WoodlandMansionPieces.MansionGrid.isHouse(
                        arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7 - 1, local6_39_meb5d8ba080e02db7 + 1
                     )) {
                        BlockPos local11_58_meb5d8ba080e02db7 = local10_54_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 8);
                        local11_58_meb5d8ba080e02db7 = local11_58_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.WEST), 3);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "roof_inner_corner",
                              local11_58_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.COUNTERCLOCKWISE_90)
                           )
                        );
                     }

                     if (!WoodlandMansionPieces.MansionGrid.isHouse(arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7, local6_39_meb5d8ba080e02db7 - 1)) {
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "roof_corner",
                              local10_54_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_180)
                           )
                        );
                     } else if (WoodlandMansionPieces.MansionGrid.isHouse(
                        arg3_meb5d8ba080e02db7, local7_40_meb5d8ba080e02db7 - 1, local6_39_meb5d8ba080e02db7 - 1
                     )) {
                        BlockPos local11_61_meb5d8ba080e02db7 = local10_54_meb5d8ba080e02db7.relative(arg2_meb5d8ba080e02db7.rotate(Direction.SOUTH), 1);
                        arg0_meb5d8ba080e02db7.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "roof_inner_corner",
                              local11_61_meb5d8ba080e02db7,
                              arg2_meb5d8ba080e02db7.getRotated(Rotation.CLOCKWISE_180)
                           )
                        );
                     }
                  }
               }
            }
         }
      }

      public void createMansion(
         BlockPos arg0_me02d37da7e7ddd0b,
         Rotation arg1_me02d37da7e7ddd0b,
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg2_me02d37da7e7ddd0b,
         WoodlandMansionPieces.MansionGrid arg3_me02d37da7e7ddd0b
      ) {
         WoodlandMansionPieces.PlacementData local5_1_me02d37da7e7ddd0b = new WoodlandMansionPieces.PlacementData();
         local5_1_me02d37da7e7ddd0b.position = arg0_me02d37da7e7ddd0b;
         local5_1_me02d37da7e7ddd0b.rotation = arg1_me02d37da7e7ddd0b;
         local5_1_me02d37da7e7ddd0b.wallType = "wall_flat";
         WoodlandMansionPieces.PlacementData local6_2_me02d37da7e7ddd0b = new WoodlandMansionPieces.PlacementData();
         this.entrance(arg2_me02d37da7e7ddd0b, local5_1_me02d37da7e7ddd0b);
         local6_2_me02d37da7e7ddd0b.position = local5_1_me02d37da7e7ddd0b.position.above(8);
         local6_2_me02d37da7e7ddd0b.rotation = local5_1_me02d37da7e7ddd0b.rotation;
         local6_2_me02d37da7e7ddd0b.wallType = "wall_window";
         if (!arg2_me02d37da7e7ddd0b.isEmpty()) {
         }

         WoodlandMansionPieces.SimpleGrid local7_4_me02d37da7e7ddd0b = arg3_me02d37da7e7ddd0b.baseGrid;
         WoodlandMansionPieces.SimpleGrid local8_5_me02d37da7e7ddd0b = arg3_me02d37da7e7ddd0b.thirdFloorGrid;
         this.startX = arg3_me02d37da7e7ddd0b.entranceX + 1;
         this.startY = arg3_me02d37da7e7ddd0b.entranceY + 1;
         int local9_6_me02d37da7e7ddd0b = arg3_me02d37da7e7ddd0b.entranceX + 1;
         int local10_7_me02d37da7e7ddd0b = arg3_me02d37da7e7ddd0b.entranceY;
         this.traverseOuterWalls(
            arg2_me02d37da7e7ddd0b,
            local5_1_me02d37da7e7ddd0b,
            local7_4_me02d37da7e7ddd0b,
            Direction.SOUTH,
            this.startX,
            this.startY,
            local9_6_me02d37da7e7ddd0b,
            local10_7_me02d37da7e7ddd0b
         );
         this.traverseOuterWalls(
            arg2_me02d37da7e7ddd0b,
            local6_2_me02d37da7e7ddd0b,
            local7_4_me02d37da7e7ddd0b,
            Direction.SOUTH,
            this.startX,
            this.startY,
            local9_6_me02d37da7e7ddd0b,
            local10_7_me02d37da7e7ddd0b
         );
         WoodlandMansionPieces.PlacementData local11_8_me02d37da7e7ddd0b = new WoodlandMansionPieces.PlacementData();
         local11_8_me02d37da7e7ddd0b.position = local5_1_me02d37da7e7ddd0b.position.above(19);
         local11_8_me02d37da7e7ddd0b.rotation = local5_1_me02d37da7e7ddd0b.rotation;
         local11_8_me02d37da7e7ddd0b.wallType = "wall_window";
         boolean local12_9_me02d37da7e7ddd0b = false;

         for (int local13_10_me02d37da7e7ddd0b = 0;
            local13_10_me02d37da7e7ddd0b < local8_5_me02d37da7e7ddd0b.height && !local12_9_me02d37da7e7ddd0b;
            local13_10_me02d37da7e7ddd0b++
         ) {
            for (int local14_11_me02d37da7e7ddd0b = local8_5_me02d37da7e7ddd0b.width - 1;
               local14_11_me02d37da7e7ddd0b >= 0 && !local12_9_me02d37da7e7ddd0b;
               local14_11_me02d37da7e7ddd0b--
            ) {
               if (WoodlandMansionPieces.MansionGrid.isHouse(local8_5_me02d37da7e7ddd0b, local14_11_me02d37da7e7ddd0b, local13_10_me02d37da7e7ddd0b)) {
                  local11_8_me02d37da7e7ddd0b.position = local11_8_me02d37da7e7ddd0b.position
                     .relative(arg1_me02d37da7e7ddd0b.rotate(Direction.SOUTH), 8 + (local13_10_me02d37da7e7ddd0b - this.startY) * 8);
                  local11_8_me02d37da7e7ddd0b.position = local11_8_me02d37da7e7ddd0b.position
                     .relative(arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), (local14_11_me02d37da7e7ddd0b - this.startX) * 8);
                  this.traverseWallPiece(arg2_me02d37da7e7ddd0b, local11_8_me02d37da7e7ddd0b);
                  this.traverseOuterWalls(
                     arg2_me02d37da7e7ddd0b,
                     local11_8_me02d37da7e7ddd0b,
                     local8_5_me02d37da7e7ddd0b,
                     Direction.SOUTH,
                     local14_11_me02d37da7e7ddd0b,
                     local13_10_me02d37da7e7ddd0b,
                     local14_11_me02d37da7e7ddd0b,
                     local13_10_me02d37da7e7ddd0b
                  );
                  local12_9_me02d37da7e7ddd0b = true;
               }
            }
         }

         this.createRoof(
            arg2_me02d37da7e7ddd0b, arg0_me02d37da7e7ddd0b.above(16), arg1_me02d37da7e7ddd0b, local7_4_me02d37da7e7ddd0b, local8_5_me02d37da7e7ddd0b
         );
         this.createRoof(arg2_me02d37da7e7ddd0b, arg0_me02d37da7e7ddd0b.above(27), arg1_me02d37da7e7ddd0b, local8_5_me02d37da7e7ddd0b, null);
         if (!arg2_me02d37da7e7ddd0b.isEmpty()) {
         }

         WoodlandMansionPieces.FloorRoomCollection[] local13_16_me02d37da7e7ddd0b = new WoodlandMansionPieces.FloorRoomCollection[]{
            new WoodlandMansionPieces.FirstFloorRoomCollection(),
            new WoodlandMansionPieces.SecondFloorRoomCollection(),
            new WoodlandMansionPieces.ThirdFloorRoomCollection()
         };

         for (int local14_17_me02d37da7e7ddd0b = 0; local14_17_me02d37da7e7ddd0b < 3; local14_17_me02d37da7e7ddd0b++) {
            BlockPos local15_20_me02d37da7e7ddd0b = arg0_me02d37da7e7ddd0b.above(8 * local14_17_me02d37da7e7ddd0b + (local14_17_me02d37da7e7ddd0b == 2 ? 3 : 0));
            WoodlandMansionPieces.SimpleGrid local16_21_me02d37da7e7ddd0b = arg3_me02d37da7e7ddd0b.floorRooms[local14_17_me02d37da7e7ddd0b];
            WoodlandMansionPieces.SimpleGrid local17_24_me02d37da7e7ddd0b = local14_17_me02d37da7e7ddd0b == 2
               ? local8_5_me02d37da7e7ddd0b
               : local7_4_me02d37da7e7ddd0b;
            String local18_27_me02d37da7e7ddd0b = local14_17_me02d37da7e7ddd0b == 0 ? "carpet_south_1" : "carpet_south_2";
            String local19_30_me02d37da7e7ddd0b = local14_17_me02d37da7e7ddd0b == 0 ? "carpet_west_1" : "carpet_west_2";

            for (int local20_31_me02d37da7e7ddd0b = 0; local20_31_me02d37da7e7ddd0b < local17_24_me02d37da7e7ddd0b.height; local20_31_me02d37da7e7ddd0b++) {
               for (int local21_32_me02d37da7e7ddd0b = 0; local21_32_me02d37da7e7ddd0b < local17_24_me02d37da7e7ddd0b.width; local21_32_me02d37da7e7ddd0b++) {
                  if (local17_24_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b, local20_31_me02d37da7e7ddd0b) == 1) {
                     BlockPos local22_33_me02d37da7e7ddd0b = local15_20_me02d37da7e7ddd0b.relative(
                        arg1_me02d37da7e7ddd0b.rotate(Direction.SOUTH), 8 + (local20_31_me02d37da7e7ddd0b - this.startY) * 8
                     );
                     local22_33_me02d37da7e7ddd0b = local22_33_me02d37da7e7ddd0b.relative(
                        arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), (local21_32_me02d37da7e7ddd0b - this.startX) * 8
                     );
                     arg2_me02d37da7e7ddd0b.add(
                        new WoodlandMansionPieces.WoodlandMansionPiece(
                           this.structureTemplateManager, "corridor_floor", local22_33_me02d37da7e7ddd0b, arg1_me02d37da7e7ddd0b
                        )
                     );
                     if (local17_24_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b, local20_31_me02d37da7e7ddd0b - 1) == 1
                        || (local16_21_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b, local20_31_me02d37da7e7ddd0b - 1) & 8388608) == 8388608) {
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "carpet_north",
                              local22_33_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), 1).above(),
                              arg1_me02d37da7e7ddd0b
                           )
                        );
                     }

                     if (local17_24_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b + 1, local20_31_me02d37da7e7ddd0b) == 1
                        || (local16_21_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b + 1, local20_31_me02d37da7e7ddd0b) & 8388608) == 8388608) {
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              "carpet_east",
                              local22_33_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.SOUTH), 1)
                                 .relative(arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), 5)
                                 .above(),
                              arg1_me02d37da7e7ddd0b
                           )
                        );
                     }

                     if (local17_24_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b, local20_31_me02d37da7e7ddd0b + 1) == 1
                        || (local16_21_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b, local20_31_me02d37da7e7ddd0b + 1) & 8388608) == 8388608) {
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              local18_27_me02d37da7e7ddd0b,
                              local22_33_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.SOUTH), 5)
                                 .relative(arg1_me02d37da7e7ddd0b.rotate(Direction.WEST), 1),
                              arg1_me02d37da7e7ddd0b
                           )
                        );
                     }

                     if (local17_24_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b - 1, local20_31_me02d37da7e7ddd0b) == 1
                        || (local16_21_me02d37da7e7ddd0b.get(local21_32_me02d37da7e7ddd0b - 1, local20_31_me02d37da7e7ddd0b) & 8388608) == 8388608) {
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              local19_30_me02d37da7e7ddd0b,
                              local22_33_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.WEST), 1)
                                 .relative(arg1_me02d37da7e7ddd0b.rotate(Direction.NORTH), 1),
                              arg1_me02d37da7e7ddd0b
                           )
                        );
                     }
                  }
               }
            }

            String local20_46_me02d37da7e7ddd0b = local14_17_me02d37da7e7ddd0b == 0 ? "indoors_wall_1" : "indoors_wall_2";
            String local21_49_me02d37da7e7ddd0b = local14_17_me02d37da7e7ddd0b == 0 ? "indoors_door_1" : "indoors_door_2";
            List<Direction> local22_50_me02d37da7e7ddd0b = Lists.newArrayList();

            for (int local23_51_me02d37da7e7ddd0b = 0; local23_51_me02d37da7e7ddd0b < local17_24_me02d37da7e7ddd0b.height; local23_51_me02d37da7e7ddd0b++) {
               for (int local24_52_me02d37da7e7ddd0b = 0; local24_52_me02d37da7e7ddd0b < local17_24_me02d37da7e7ddd0b.width; local24_52_me02d37da7e7ddd0b++) {
                  boolean local25_55_me02d37da7e7ddd0b = local14_17_me02d37da7e7ddd0b == 2
                     && local17_24_me02d37da7e7ddd0b.get(local24_52_me02d37da7e7ddd0b, local23_51_me02d37da7e7ddd0b) == 3;
                  if (local17_24_me02d37da7e7ddd0b.get(local24_52_me02d37da7e7ddd0b, local23_51_me02d37da7e7ddd0b) == 2 || local25_55_me02d37da7e7ddd0b) {
                     int local26_57_me02d37da7e7ddd0b = local16_21_me02d37da7e7ddd0b.get(local24_52_me02d37da7e7ddd0b, local23_51_me02d37da7e7ddd0b);
                     int local27_58_me02d37da7e7ddd0b = local26_57_me02d37da7e7ddd0b & 983040;
                     int local28_59_me02d37da7e7ddd0b = local26_57_me02d37da7e7ddd0b & 65535;
                     local25_55_me02d37da7e7ddd0b = local25_55_me02d37da7e7ddd0b && (local26_57_me02d37da7e7ddd0b & 8388608) == 8388608;
                     local22_50_me02d37da7e7ddd0b.clear();
                     if ((local26_57_me02d37da7e7ddd0b & 2097152) == 2097152) {
                        for (Direction local30_63_me02d37da7e7ddd0b : Direction.Plane.HORIZONTAL) {
                           if (local17_24_me02d37da7e7ddd0b.get(
                                 local24_52_me02d37da7e7ddd0b + local30_63_me02d37da7e7ddd0b.getStepX(),
                                 local23_51_me02d37da7e7ddd0b + local30_63_me02d37da7e7ddd0b.getStepZ()
                              )
                              == 1) {
                              local22_50_me02d37da7e7ddd0b.add(local30_63_me02d37da7e7ddd0b);
                           }
                        }
                     }

                     Direction local29_66_me02d37da7e7ddd0b = null;
                     if (!local22_50_me02d37da7e7ddd0b.isEmpty()) {
                        local29_66_me02d37da7e7ddd0b = local22_50_me02d37da7e7ddd0b.get(this.random.nextInt(local22_50_me02d37da7e7ddd0b.size()));
                     } else if ((local26_57_me02d37da7e7ddd0b & 1048576) == 1048576) {
                        local29_66_me02d37da7e7ddd0b = Direction.UP;
                     }

                     BlockPos local30_69_me02d37da7e7ddd0b = local15_20_me02d37da7e7ddd0b.relative(
                        arg1_me02d37da7e7ddd0b.rotate(Direction.SOUTH), 8 + (local23_51_me02d37da7e7ddd0b - this.startY) * 8
                     );
                     local30_69_me02d37da7e7ddd0b = local30_69_me02d37da7e7ddd0b.relative(
                        arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), -1 + (local24_52_me02d37da7e7ddd0b - this.startX) * 8
                     );
                     if (WoodlandMansionPieces.MansionGrid.isHouse(local17_24_me02d37da7e7ddd0b, local24_52_me02d37da7e7ddd0b - 1, local23_51_me02d37da7e7ddd0b)
                        && !arg3_me02d37da7e7ddd0b.isRoomId(
                           local17_24_me02d37da7e7ddd0b,
                           local24_52_me02d37da7e7ddd0b - 1,
                           local23_51_me02d37da7e7ddd0b,
                           local14_17_me02d37da7e7ddd0b,
                           local28_59_me02d37da7e7ddd0b
                        )) {
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              local29_66_me02d37da7e7ddd0b == Direction.WEST ? local21_49_me02d37da7e7ddd0b : local20_46_me02d37da7e7ddd0b,
                              local30_69_me02d37da7e7ddd0b,
                              arg1_me02d37da7e7ddd0b
                           )
                        );
                     }

                     if (local17_24_me02d37da7e7ddd0b.get(local24_52_me02d37da7e7ddd0b + 1, local23_51_me02d37da7e7ddd0b) == 1 && !local25_55_me02d37da7e7ddd0b
                        )
                      {
                        BlockPos local31_74_me02d37da7e7ddd0b = local30_69_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), 8);
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              local29_66_me02d37da7e7ddd0b == Direction.EAST ? local21_49_me02d37da7e7ddd0b : local20_46_me02d37da7e7ddd0b,
                              local31_74_me02d37da7e7ddd0b,
                              arg1_me02d37da7e7ddd0b
                           )
                        );
                     }

                     if (WoodlandMansionPieces.MansionGrid.isHouse(local17_24_me02d37da7e7ddd0b, local24_52_me02d37da7e7ddd0b, local23_51_me02d37da7e7ddd0b + 1)
                        && !arg3_me02d37da7e7ddd0b.isRoomId(
                           local17_24_me02d37da7e7ddd0b,
                           local24_52_me02d37da7e7ddd0b,
                           local23_51_me02d37da7e7ddd0b + 1,
                           local14_17_me02d37da7e7ddd0b,
                           local28_59_me02d37da7e7ddd0b
                        )) {
                        BlockPos local31_79_me02d37da7e7ddd0b = local30_69_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.SOUTH), 7);
                        local31_79_me02d37da7e7ddd0b = local31_79_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), 7);
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              local29_66_me02d37da7e7ddd0b == Direction.SOUTH ? local21_49_me02d37da7e7ddd0b : local20_46_me02d37da7e7ddd0b,
                              local31_79_me02d37da7e7ddd0b,
                              arg1_me02d37da7e7ddd0b.getRotated(Rotation.CLOCKWISE_90)
                           )
                        );
                     }

                     if (local17_24_me02d37da7e7ddd0b.get(local24_52_me02d37da7e7ddd0b, local23_51_me02d37da7e7ddd0b - 1) == 1 && !local25_55_me02d37da7e7ddd0b
                        )
                      {
                        BlockPos local31_84_me02d37da7e7ddd0b = local30_69_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.NORTH), 1);
                        local31_84_me02d37da7e7ddd0b = local31_84_me02d37da7e7ddd0b.relative(arg1_me02d37da7e7ddd0b.rotate(Direction.EAST), 7);
                        arg2_me02d37da7e7ddd0b.add(
                           new WoodlandMansionPieces.WoodlandMansionPiece(
                              this.structureTemplateManager,
                              local29_66_me02d37da7e7ddd0b == Direction.NORTH ? local21_49_me02d37da7e7ddd0b : local20_46_me02d37da7e7ddd0b,
                              local31_84_me02d37da7e7ddd0b,
                              arg1_me02d37da7e7ddd0b.getRotated(Rotation.CLOCKWISE_90)
                           )
                        );
                     }

                     if (local27_58_me02d37da7e7ddd0b == 65536) {
                        this.addRoom1x1(
                           arg2_me02d37da7e7ddd0b,
                           local30_69_me02d37da7e7ddd0b,
                           arg1_me02d37da7e7ddd0b,
                           local29_66_me02d37da7e7ddd0b,
                           local13_16_me02d37da7e7ddd0b[local14_17_me02d37da7e7ddd0b]
                        );
                     } else if (local27_58_me02d37da7e7ddd0b == 131072 && local29_66_me02d37da7e7ddd0b != null) {
                        Direction local31_90_me02d37da7e7ddd0b = arg3_me02d37da7e7ddd0b.get1x2RoomDirection(
                           local17_24_me02d37da7e7ddd0b,
                           local24_52_me02d37da7e7ddd0b,
                           local23_51_me02d37da7e7ddd0b,
                           local14_17_me02d37da7e7ddd0b,
                           local28_59_me02d37da7e7ddd0b
                        );
                        boolean local32_93_me02d37da7e7ddd0b = (local26_57_me02d37da7e7ddd0b & 4194304) == 4194304;
                        this.addRoom1x2(
                           arg2_me02d37da7e7ddd0b,
                           local30_69_me02d37da7e7ddd0b,
                           arg1_me02d37da7e7ddd0b,
                           local31_90_me02d37da7e7ddd0b,
                           local29_66_me02d37da7e7ddd0b,
                           local13_16_me02d37da7e7ddd0b[local14_17_me02d37da7e7ddd0b],
                           local32_93_me02d37da7e7ddd0b
                        );
                     } else if (local27_58_me02d37da7e7ddd0b == 262144 && local29_66_me02d37da7e7ddd0b != null && local29_66_me02d37da7e7ddd0b != Direction.UP) {
                        Direction local31_96_me02d37da7e7ddd0b = local29_66_me02d37da7e7ddd0b.getClockWise();
                        if (!arg3_me02d37da7e7ddd0b.isRoomId(
                           local17_24_me02d37da7e7ddd0b,
                           local24_52_me02d37da7e7ddd0b + local31_96_me02d37da7e7ddd0b.getStepX(),
                           local23_51_me02d37da7e7ddd0b + local31_96_me02d37da7e7ddd0b.getStepZ(),
                           local14_17_me02d37da7e7ddd0b,
                           local28_59_me02d37da7e7ddd0b
                        )) {
                           local31_96_me02d37da7e7ddd0b = local31_96_me02d37da7e7ddd0b.getOpposite();
                        }

                        this.addRoom2x2(
                           arg2_me02d37da7e7ddd0b,
                           local30_69_me02d37da7e7ddd0b,
                           arg1_me02d37da7e7ddd0b,
                           local31_96_me02d37da7e7ddd0b,
                           local29_66_me02d37da7e7ddd0b,
                           local13_16_me02d37da7e7ddd0b[local14_17_me02d37da7e7ddd0b]
                        );
                     } else if (local27_58_me02d37da7e7ddd0b == 262144 && local29_66_me02d37da7e7ddd0b == Direction.UP) {
                        this.addRoom2x2Secret(
                           arg2_me02d37da7e7ddd0b,
                           local30_69_me02d37da7e7ddd0b,
                           arg1_me02d37da7e7ddd0b,
                           local13_16_me02d37da7e7ddd0b[local14_17_me02d37da7e7ddd0b]
                        );
                     }
                  }
               }
            }
         }
      }

      private void traverseOuterWalls(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_m0ac96d26d803f2a2,
         WoodlandMansionPieces.PlacementData arg1_m0ac96d26d803f2a2,
         WoodlandMansionPieces.SimpleGrid arg2_m0ac96d26d803f2a2,
         Direction arg3_m0ac96d26d803f2a2,
         int arg4_m0ac96d26d803f2a2,
         int arg5_m0ac96d26d803f2a2,
         int arg6_m0ac96d26d803f2a2,
         int arg7_m0ac96d26d803f2a2
      ) {
         int local9_1_m0ac96d26d803f2a2 = arg4_m0ac96d26d803f2a2;
         int local10_2_m0ac96d26d803f2a2 = arg5_m0ac96d26d803f2a2;
         Direction local11_3_m0ac96d26d803f2a2 = arg3_m0ac96d26d803f2a2;

         do {
            if (!WoodlandMansionPieces.MansionGrid.isHouse(
               arg2_m0ac96d26d803f2a2,
               local9_1_m0ac96d26d803f2a2 + arg3_m0ac96d26d803f2a2.getStepX(),
               local10_2_m0ac96d26d803f2a2 + arg3_m0ac96d26d803f2a2.getStepZ()
            )) {
               this.traverseTurn(arg0_m0ac96d26d803f2a2, arg1_m0ac96d26d803f2a2);
               arg3_m0ac96d26d803f2a2 = arg3_m0ac96d26d803f2a2.getClockWise();
               if (local9_1_m0ac96d26d803f2a2 != arg6_m0ac96d26d803f2a2
                  || local10_2_m0ac96d26d803f2a2 != arg7_m0ac96d26d803f2a2
                  || local11_3_m0ac96d26d803f2a2 != arg3_m0ac96d26d803f2a2) {
                  this.traverseWallPiece(arg0_m0ac96d26d803f2a2, arg1_m0ac96d26d803f2a2);
               }
            } else if (WoodlandMansionPieces.MansionGrid.isHouse(
                  arg2_m0ac96d26d803f2a2,
                  local9_1_m0ac96d26d803f2a2 + arg3_m0ac96d26d803f2a2.getStepX(),
                  local10_2_m0ac96d26d803f2a2 + arg3_m0ac96d26d803f2a2.getStepZ()
               )
               && WoodlandMansionPieces.MansionGrid.isHouse(
                  arg2_m0ac96d26d803f2a2,
                  local9_1_m0ac96d26d803f2a2 + arg3_m0ac96d26d803f2a2.getStepX() + arg3_m0ac96d26d803f2a2.getCounterClockWise().getStepX(),
                  local10_2_m0ac96d26d803f2a2 + arg3_m0ac96d26d803f2a2.getStepZ() + arg3_m0ac96d26d803f2a2.getCounterClockWise().getStepZ()
               )) {
               this.traverseInnerTurn(arg0_m0ac96d26d803f2a2, arg1_m0ac96d26d803f2a2);
               local9_1_m0ac96d26d803f2a2 += arg3_m0ac96d26d803f2a2.getStepX();
               local10_2_m0ac96d26d803f2a2 += arg3_m0ac96d26d803f2a2.getStepZ();
               arg3_m0ac96d26d803f2a2 = arg3_m0ac96d26d803f2a2.getCounterClockWise();
            } else {
               local9_1_m0ac96d26d803f2a2 += arg3_m0ac96d26d803f2a2.getStepX();
               local10_2_m0ac96d26d803f2a2 += arg3_m0ac96d26d803f2a2.getStepZ();
               if (local9_1_m0ac96d26d803f2a2 != arg6_m0ac96d26d803f2a2
                  || local10_2_m0ac96d26d803f2a2 != arg7_m0ac96d26d803f2a2
                  || local11_3_m0ac96d26d803f2a2 != arg3_m0ac96d26d803f2a2) {
                  this.traverseWallPiece(arg0_m0ac96d26d803f2a2, arg1_m0ac96d26d803f2a2);
               }
            }
         } while (
            local9_1_m0ac96d26d803f2a2 != arg6_m0ac96d26d803f2a2
               || local10_2_m0ac96d26d803f2a2 != arg7_m0ac96d26d803f2a2
               || local11_3_m0ac96d26d803f2a2 != arg3_m0ac96d26d803f2a2
         );
      }

      private void entrance(List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_m5c176c9b0e779788, WoodlandMansionPieces.PlacementData arg1_m5c176c9b0e779788) {
         Direction local3_1_m5c176c9b0e779788 = arg1_m5c176c9b0e779788.rotation.rotate(Direction.WEST);
         arg0_m5c176c9b0e779788.add(
            new WoodlandMansionPieces.WoodlandMansionPiece(
               this.structureTemplateManager,
               "entrance",
               arg1_m5c176c9b0e779788.position.relative(local3_1_m5c176c9b0e779788, 9),
               arg1_m5c176c9b0e779788.rotation
            )
         );
         arg1_m5c176c9b0e779788.position = arg1_m5c176c9b0e779788.position.relative(arg1_m5c176c9b0e779788.rotation.rotate(Direction.SOUTH), 16);
      }

      private void addRoom2x2(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_m47e8dee4abc3ebcc,
         BlockPos arg1_m47e8dee4abc3ebcc,
         Rotation arg2_m47e8dee4abc3ebcc,
         Direction arg3_m47e8dee4abc3ebcc,
         Direction arg4_m47e8dee4abc3ebcc,
         WoodlandMansionPieces.FloorRoomCollection arg5_m47e8dee4abc3ebcc
      ) {
         int local7_1_m47e8dee4abc3ebcc = 0;
         int local8_2_m47e8dee4abc3ebcc = 0;
         Rotation local9_3_m47e8dee4abc3ebcc = arg2_m47e8dee4abc3ebcc;
         Mirror local10_4_m47e8dee4abc3ebcc = Mirror.NONE;
         if (arg4_m47e8dee4abc3ebcc == Direction.EAST && arg3_m47e8dee4abc3ebcc == Direction.SOUTH) {
            local7_1_m47e8dee4abc3ebcc = -7;
         } else if (arg4_m47e8dee4abc3ebcc == Direction.EAST && arg3_m47e8dee4abc3ebcc == Direction.NORTH) {
            local7_1_m47e8dee4abc3ebcc = -7;
            local8_2_m47e8dee4abc3ebcc = 6;
            local10_4_m47e8dee4abc3ebcc = Mirror.LEFT_RIGHT;
         } else if (arg4_m47e8dee4abc3ebcc == Direction.NORTH && arg3_m47e8dee4abc3ebcc == Direction.EAST) {
            local7_1_m47e8dee4abc3ebcc = 1;
            local8_2_m47e8dee4abc3ebcc = 14;
            local9_3_m47e8dee4abc3ebcc = arg2_m47e8dee4abc3ebcc.getRotated(Rotation.COUNTERCLOCKWISE_90);
         } else if (arg4_m47e8dee4abc3ebcc == Direction.NORTH && arg3_m47e8dee4abc3ebcc == Direction.WEST) {
            local7_1_m47e8dee4abc3ebcc = 7;
            local8_2_m47e8dee4abc3ebcc = 14;
            local9_3_m47e8dee4abc3ebcc = arg2_m47e8dee4abc3ebcc.getRotated(Rotation.COUNTERCLOCKWISE_90);
            local10_4_m47e8dee4abc3ebcc = Mirror.LEFT_RIGHT;
         } else if (arg4_m47e8dee4abc3ebcc == Direction.SOUTH && arg3_m47e8dee4abc3ebcc == Direction.WEST) {
            local7_1_m47e8dee4abc3ebcc = 7;
            local8_2_m47e8dee4abc3ebcc = -8;
            local9_3_m47e8dee4abc3ebcc = arg2_m47e8dee4abc3ebcc.getRotated(Rotation.CLOCKWISE_90);
         } else if (arg4_m47e8dee4abc3ebcc == Direction.SOUTH && arg3_m47e8dee4abc3ebcc == Direction.EAST) {
            local7_1_m47e8dee4abc3ebcc = 1;
            local8_2_m47e8dee4abc3ebcc = -8;
            local9_3_m47e8dee4abc3ebcc = arg2_m47e8dee4abc3ebcc.getRotated(Rotation.CLOCKWISE_90);
            local10_4_m47e8dee4abc3ebcc = Mirror.LEFT_RIGHT;
         } else if (arg4_m47e8dee4abc3ebcc == Direction.WEST && arg3_m47e8dee4abc3ebcc == Direction.NORTH) {
            local7_1_m47e8dee4abc3ebcc = 15;
            local8_2_m47e8dee4abc3ebcc = 6;
            local9_3_m47e8dee4abc3ebcc = arg2_m47e8dee4abc3ebcc.getRotated(Rotation.CLOCKWISE_180);
         } else if (arg4_m47e8dee4abc3ebcc == Direction.WEST && arg3_m47e8dee4abc3ebcc == Direction.SOUTH) {
            local7_1_m47e8dee4abc3ebcc = 15;
            local10_4_m47e8dee4abc3ebcc = Mirror.FRONT_BACK;
         }

         BlockPos local11_13_m47e8dee4abc3ebcc = arg1_m47e8dee4abc3ebcc.relative(arg2_m47e8dee4abc3ebcc.rotate(Direction.EAST), local7_1_m47e8dee4abc3ebcc);
         local11_13_m47e8dee4abc3ebcc = local11_13_m47e8dee4abc3ebcc.relative(arg2_m47e8dee4abc3ebcc.rotate(Direction.SOUTH), local8_2_m47e8dee4abc3ebcc);
         arg0_m47e8dee4abc3ebcc.add(
            new WoodlandMansionPieces.WoodlandMansionPiece(
               this.structureTemplateManager,
               arg5_m47e8dee4abc3ebcc.get2x2(this.random),
               local11_13_m47e8dee4abc3ebcc,
               local9_3_m47e8dee4abc3ebcc,
               local10_4_m47e8dee4abc3ebcc
            )
         );
      }

      private void addRoom1x1(
         List<WoodlandMansionPieces.WoodlandMansionPiece> arg0_md8fe8786c3a8db60,
         BlockPos arg1_md8fe8786c3a8db60,
         Rotation arg2_md8fe8786c3a8db60,
         Direction arg3_md8fe8786c3a8db60,
         WoodlandMansionPieces.FloorRoomCollection arg4_md8fe8786c3a8db60
      ) {
         Rotation local6_1_md8fe8786c3a8db60 = Rotation.NONE;
         String local7_2_md8fe8786c3a8db60 = arg4_md8fe8786c3a8db60.get1x1(this.random);
         if (arg3_md8fe8786c3a8db60 != Direction.EAST) {
            if (arg3_md8fe8786c3a8db60 == Direction.NORTH) {
               local6_1_md8fe8786c3a8db60 = local6_1_md8fe8786c3a8db60.getRotated(Rotation.COUNTERCLOCKWISE_90);
            } else if (arg3_md8fe8786c3a8db60 == Direction.WEST) {
               local6_1_md8fe8786c3a8db60 = local6_1_md8fe8786c3a8db60.getRotated(Rotation.CLOCKWISE_180);
            } else if (arg3_md8fe8786c3a8db60 == Direction.SOUTH) {
               local6_1_md8fe8786c3a8db60 = local6_1_md8fe8786c3a8db60.getRotated(Rotation.CLOCKWISE_90);
            } else {
               local7_2_md8fe8786c3a8db60 = arg4_md8fe8786c3a8db60.get1x1Secret(this.random);
            }
         }

         BlockPos local8_7_md8fe8786c3a8db60 = StructureTemplate.getZeroPositionWithTransform(
            new BlockPos(1, 0, 0), Mirror.NONE, local6_1_md8fe8786c3a8db60, 7, 7
         );
         local6_1_md8fe8786c3a8db60 = local6_1_md8fe8786c3a8db60.getRotated(arg2_md8fe8786c3a8db60);
         local8_7_md8fe8786c3a8db60 = local8_7_md8fe8786c3a8db60.rotate(arg2_md8fe8786c3a8db60);
         BlockPos local9_8_md8fe8786c3a8db60 = arg1_md8fe8786c3a8db60.offset(local8_7_md8fe8786c3a8db60.getX(), 0, local8_7_md8fe8786c3a8db60.getZ());
         arg0_md8fe8786c3a8db60.add(
            new WoodlandMansionPieces.WoodlandMansionPiece(
               this.structureTemplateManager, local7_2_md8fe8786c3a8db60, local9_8_md8fe8786c3a8db60, local6_1_md8fe8786c3a8db60
            )
         );
      }
   }

   static class PlacementData {
      public Rotation rotation;
      public BlockPos position;
      public String wallType;
   }

   static class SecondFloorRoomCollection extends WoodlandMansionPieces.FloorRoomCollection {
      @Override
      public String get1x2Secret(RandomSource arg0_m9f3523d06b43aee5) {
         return "1x2_se" + (arg0_m9f3523d06b43aee5.nextInt(1) + 1);
      }

      @Override
      public String get1x2FrontEntrance(RandomSource arg0_m649a66d75cbc3712, boolean arg1_m649a66d75cbc3712) {
         return arg1_m649a66d75cbc3712 ? "1x2_d_stairs" : "1x2_d" + (arg0_m649a66d75cbc3712.nextInt(5) + 1);
      }

      @Override
      public String get2x2(RandomSource arg0_m4d3dbb1917e85d56) {
         return "2x2_b" + (arg0_m4d3dbb1917e85d56.nextInt(5) + 1);
      }

      @Override
      public String get2x2Secret(RandomSource arg0_me9f38dce76bfc31b) {
         return "2x2_s1";
      }

      @Override
      public String get1x1Secret(RandomSource arg0_m0dfd7ff658069436) {
         return "1x1_as" + (arg0_m0dfd7ff658069436.nextInt(4) + 1);
      }

      @Override
      public String get1x2SideEntrance(RandomSource arg0_m949c20b4bf44de3b, boolean arg1_m949c20b4bf44de3b) {
         return arg1_m949c20b4bf44de3b ? "1x2_c_stairs" : "1x2_c" + (arg0_m949c20b4bf44de3b.nextInt(4) + 1);
      }

      @Override
      public String get1x1(RandomSource arg0_m6cc121c748f4e877) {
         return "1x1_b" + (arg0_m6cc121c748f4e877.nextInt(4) + 1);
      }
   }

   static class SimpleGrid {
      private final int[][] grid;
      final int width;
      final int height;
      private final int valueIfOutside;

      public SimpleGrid(int arg0_mc2cba60c2c40b060, int arg1_mc2cba60c2c40b060, int arg2_mc2cba60c2c40b060) {
         this.width = arg0_mc2cba60c2c40b060;
         this.height = arg1_mc2cba60c2c40b060;
         this.valueIfOutside = arg2_mc2cba60c2c40b060;
         this.grid = new int[arg0_mc2cba60c2c40b060][arg1_mc2cba60c2c40b060];
      }

      public void set(
         int arg0_m8732723b391d5813, int arg1_m8732723b391d5813, int arg2_m8732723b391d5813, int arg3_m8732723b391d5813, int arg4_m8732723b391d5813
      ) {
         for (int local6_1_m8732723b391d5813 = arg1_m8732723b391d5813; local6_1_m8732723b391d5813 <= arg3_m8732723b391d5813; local6_1_m8732723b391d5813++) {
            for (int local7_2_m8732723b391d5813 = arg0_m8732723b391d5813; local7_2_m8732723b391d5813 <= arg2_m8732723b391d5813; local7_2_m8732723b391d5813++) {
               this.set(local7_2_m8732723b391d5813, local6_1_m8732723b391d5813, arg4_m8732723b391d5813);
            }
         }
      }

      public boolean edgesTo(int arg0_m80d09987531a540f, int arg1_m80d09987531a540f, int arg2_m80d09987531a540f) {
         return this.get(arg0_m80d09987531a540f - 1, arg1_m80d09987531a540f) == arg2_m80d09987531a540f
            || this.get(arg0_m80d09987531a540f + 1, arg1_m80d09987531a540f) == arg2_m80d09987531a540f
            || this.get(arg0_m80d09987531a540f, arg1_m80d09987531a540f + 1) == arg2_m80d09987531a540f
            || this.get(arg0_m80d09987531a540f, arg1_m80d09987531a540f - 1) == arg2_m80d09987531a540f;
      }

      public void setif(int arg0_me454c80a469b3f33, int arg1_me454c80a469b3f33, int arg2_me454c80a469b3f33, int arg3_me454c80a469b3f33) {
         if (this.get(arg0_me454c80a469b3f33, arg1_me454c80a469b3f33) == arg2_me454c80a469b3f33) {
            this.set(arg0_me454c80a469b3f33, arg1_me454c80a469b3f33, arg3_me454c80a469b3f33);
         }
      }

      public void set(int arg0_m67a45db19f17caaf, int arg1_m67a45db19f17caaf, int arg2_m67a45db19f17caaf) {
         if (arg0_m67a45db19f17caaf >= 0 && arg0_m67a45db19f17caaf < this.width && arg1_m67a45db19f17caaf >= 0 && arg1_m67a45db19f17caaf < this.height) {
            this.grid[arg0_m67a45db19f17caaf][arg1_m67a45db19f17caaf] = arg2_m67a45db19f17caaf;
         }
      }

      public int get(int arg0_mf12bf1f89a34bae5, int arg1_mf12bf1f89a34bae5) {
         return arg0_mf12bf1f89a34bae5 >= 0 && arg0_mf12bf1f89a34bae5 < this.width && arg1_mf12bf1f89a34bae5 >= 0 && arg1_mf12bf1f89a34bae5 < this.height
            ? this.grid[arg0_mf12bf1f89a34bae5][arg1_mf12bf1f89a34bae5]
            : this.valueIfOutside;
      }
   }

   static class ThirdFloorRoomCollection extends WoodlandMansionPieces.SecondFloorRoomCollection {
   }

   public static class WoodlandMansionPiece extends TemplateStructurePiece {
      @Override
      protected ResourceLocation makeTemplateLocation() {
         return makeLocation(this.templateName);
      }

      private static StructurePlaceSettings makeSettings(Mirror arg0_mc8b0583325177fce, Rotation arg1_mc8b0583325177fce) {
         return new StructurePlaceSettings()
            .setIgnoreEntities(true)
            .setRotation(arg1_mc8b0583325177fce)
            .setMirror(arg0_mc8b0583325177fce)
            .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_mea37d37f5f2ef25f, CompoundTag arg1_mea37d37f5f2ef25f) {
         super.addAdditionalSaveData(arg0_mea37d37f5f2ef25f, arg1_mea37d37f5f2ef25f);
         arg1_mea37d37f5f2ef25f.putString("Rot", this.placeSettings.getRotation().name());
         arg1_mea37d37f5f2ef25f.putString("Mi", this.placeSettings.getMirror().name());
      }

      private static ResourceLocation makeLocation(String arg0_md4d474c4d73fd3db) {
         return ResourceLocation.withDefaultNamespace("woodland_mansion/" + arg0_md4d474c4d73fd3db);
      }

      public WoodlandMansionPiece(
         StructureTemplateManager arg0_mc5b39ddf0936dde0, String arg1_mc5b39ddf0936dde0, BlockPos arg2_mc5b39ddf0936dde0, Rotation arg3_mc5b39ddf0936dde0
      ) {
         this(arg0_mc5b39ddf0936dde0, arg1_mc5b39ddf0936dde0, arg2_mc5b39ddf0936dde0, arg3_mc5b39ddf0936dde0, Mirror.NONE);
      }

      @Override
      protected void handleDataMarker(
         String arg0_m59f37dcc7dcc9fbd,
         BlockPos arg1_m59f37dcc7dcc9fbd,
         ServerLevelAccessor arg2_m59f37dcc7dcc9fbd,
         RandomSource arg3_m59f37dcc7dcc9fbd,
         BoundingBox arg4_m59f37dcc7dcc9fbd
      ) {
         if (arg0_m59f37dcc7dcc9fbd.startsWith("Chest")) {
            Rotation local6_1_m59f37dcc7dcc9fbd = this.placeSettings.getRotation();
            BlockState local7_2_m59f37dcc7dcc9fbd = Blocks.CHEST.defaultBlockState();
            if ("ChestWest".equals(arg0_m59f37dcc7dcc9fbd)) {
               local7_2_m59f37dcc7dcc9fbd = local7_2_m59f37dcc7dcc9fbd.setValue(ChestBlock.FACING, local6_1_m59f37dcc7dcc9fbd.rotate(Direction.WEST));
            } else if ("ChestEast".equals(arg0_m59f37dcc7dcc9fbd)) {
               local7_2_m59f37dcc7dcc9fbd = local7_2_m59f37dcc7dcc9fbd.setValue(ChestBlock.FACING, local6_1_m59f37dcc7dcc9fbd.rotate(Direction.EAST));
            } else if ("ChestSouth".equals(arg0_m59f37dcc7dcc9fbd)) {
               local7_2_m59f37dcc7dcc9fbd = local7_2_m59f37dcc7dcc9fbd.setValue(ChestBlock.FACING, local6_1_m59f37dcc7dcc9fbd.rotate(Direction.SOUTH));
            } else if ("ChestNorth".equals(arg0_m59f37dcc7dcc9fbd)) {
               local7_2_m59f37dcc7dcc9fbd = local7_2_m59f37dcc7dcc9fbd.setValue(ChestBlock.FACING, local6_1_m59f37dcc7dcc9fbd.rotate(Direction.NORTH));
            }

            this.createChest(
               arg2_m59f37dcc7dcc9fbd,
               arg4_m59f37dcc7dcc9fbd,
               arg3_m59f37dcc7dcc9fbd,
               arg1_m59f37dcc7dcc9fbd,
               BuiltInLootTables.WOODLAND_MANSION,
               local7_2_m59f37dcc7dcc9fbd
            );
         } else {
            List<Mob> local6_9_m59f37dcc7dcc9fbd = new ArrayList<>();
            switch (arg0_m59f37dcc7dcc9fbd) {
               case "Mage":
                  local6_9_m59f37dcc7dcc9fbd.add(EntityType.EVOKER.create(arg2_m59f37dcc7dcc9fbd.getLevel(), EntitySpawnReason.STRUCTURE));
                  break;
               case "Warrior":
                  local6_9_m59f37dcc7dcc9fbd.add(EntityType.VINDICATOR.create(arg2_m59f37dcc7dcc9fbd.getLevel(), EntitySpawnReason.STRUCTURE));
                  break;
               case "Group of Allays":
                  int local9_17_m59f37dcc7dcc9fbd = arg2_m59f37dcc7dcc9fbd.getRandom().nextInt(3) + 1;

                  for (int local10_18_m59f37dcc7dcc9fbd = 0; local10_18_m59f37dcc7dcc9fbd < local9_17_m59f37dcc7dcc9fbd; local10_18_m59f37dcc7dcc9fbd++) {
                     local6_9_m59f37dcc7dcc9fbd.add(EntityType.ALLAY.create(arg2_m59f37dcc7dcc9fbd.getLevel(), EntitySpawnReason.STRUCTURE));
                  }
                  break;
               default:
                  return;
            }

            for (Mob local8_23_m59f37dcc7dcc9fbd : local6_9_m59f37dcc7dcc9fbd) {
               if (local8_23_m59f37dcc7dcc9fbd != null) {
                  local8_23_m59f37dcc7dcc9fbd.setPersistenceRequired();
                  local8_23_m59f37dcc7dcc9fbd.moveTo(arg1_m59f37dcc7dcc9fbd, 0.0F, 0.0F);
                  local8_23_m59f37dcc7dcc9fbd.finalizeSpawn(
                     arg2_m59f37dcc7dcc9fbd,
                     arg2_m59f37dcc7dcc9fbd.getCurrentDifficultyAt(local8_23_m59f37dcc7dcc9fbd.blockPosition()),
                     EntitySpawnReason.STRUCTURE,
                     null
                  );
                  arg2_m59f37dcc7dcc9fbd.addFreshEntityWithPassengers(local8_23_m59f37dcc7dcc9fbd);
                  arg2_m59f37dcc7dcc9fbd.setBlock(arg1_m59f37dcc7dcc9fbd, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }

      public WoodlandMansionPiece(StructureTemplateManager arg0_m6621758c8c6aae01, CompoundTag arg1_m6621758c8c6aae01) {
         super(
            StructurePieceType.WOODLAND_MANSION_PIECE,
            arg1_m6621758c8c6aae01,
            arg0_m6621758c8c6aae01,
            arg1_ma21990ac8503f3ff -> makeSettings(
               Mirror.valueOf(arg1_m6621758c8c6aae01.getString("Mi")), Rotation.valueOf(arg1_m6621758c8c6aae01.getString("Rot"))
            )
         );
      }

      public WoodlandMansionPiece(
         StructureTemplateManager arg0_m315dd2aa3f5435ad,
         String arg1_m315dd2aa3f5435ad,
         BlockPos arg2_m315dd2aa3f5435ad,
         Rotation arg3_m315dd2aa3f5435ad,
         Mirror arg4_m315dd2aa3f5435ad
      ) {
         super(
            StructurePieceType.WOODLAND_MANSION_PIECE,
            0,
            arg0_m315dd2aa3f5435ad,
            makeLocation(arg1_m315dd2aa3f5435ad),
            arg1_m315dd2aa3f5435ad,
            makeSettings(arg4_m315dd2aa3f5435ad, arg3_m315dd2aa3f5435ad),
            arg2_m315dd2aa3f5435ad
         );
      }
   }
}
