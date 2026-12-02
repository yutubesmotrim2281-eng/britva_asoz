package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class EndCityPieces {
   private static final int MAX_GEN_DEPTH = 8;
   static final EndCityPieces.SectionGenerator HOUSE_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
      @Override
      public boolean generate(
         StructureTemplateManager arg0_m3effb4dc6c29bcf1,
         int arg1_m3effb4dc6c29bcf1,
         EndCityPieces.EndCityPiece arg2_m3effb4dc6c29bcf1,
         BlockPos arg3_m3effb4dc6c29bcf1,
         List<StructurePiece> arg4_m3effb4dc6c29bcf1,
         RandomSource arg5_m3effb4dc6c29bcf1
      ) {
         if (arg1_m3effb4dc6c29bcf1 > 8) {
            return false;
         }

         Rotation local7_2_m3effb4dc6c29bcf1 = arg2_m3effb4dc6c29bcf1.placeSettings().getRotation();
         EndCityPieces.EndCityPiece local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
            arg4_m3effb4dc6c29bcf1,
            EndCityPieces.addPiece(arg0_m3effb4dc6c29bcf1, arg2_m3effb4dc6c29bcf1, arg3_m3effb4dc6c29bcf1, "base_floor", local7_2_m3effb4dc6c29bcf1, true)
         );
         int local9_4_m3effb4dc6c29bcf1 = arg5_m3effb4dc6c29bcf1.nextInt(3);
         if (local9_4_m3effb4dc6c29bcf1 == 0) {
            local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
               arg4_m3effb4dc6c29bcf1,
               EndCityPieces.addPiece(
                  arg0_m3effb4dc6c29bcf1, local8_3_m3effb4dc6c29bcf1, new BlockPos(-1, 4, -1), "base_roof", local7_2_m3effb4dc6c29bcf1, true
               )
            );
         } else if (local9_4_m3effb4dc6c29bcf1 == 1) {
            local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
               arg4_m3effb4dc6c29bcf1,
               EndCityPieces.addPiece(
                  arg0_m3effb4dc6c29bcf1, local8_3_m3effb4dc6c29bcf1, new BlockPos(-1, 0, -1), "second_floor_2", local7_2_m3effb4dc6c29bcf1, false
               )
            );
            local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
               arg4_m3effb4dc6c29bcf1,
               EndCityPieces.addPiece(
                  arg0_m3effb4dc6c29bcf1, local8_3_m3effb4dc6c29bcf1, new BlockPos(-1, 8, -1), "second_roof", local7_2_m3effb4dc6c29bcf1, false
               )
            );
            EndCityPieces.recursiveChildren(
               arg0_m3effb4dc6c29bcf1,
               EndCityPieces.TOWER_GENERATOR,
               arg1_m3effb4dc6c29bcf1 + 1,
               local8_3_m3effb4dc6c29bcf1,
               null,
               arg4_m3effb4dc6c29bcf1,
               arg5_m3effb4dc6c29bcf1
            );
         } else if (local9_4_m3effb4dc6c29bcf1 == 2) {
            local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
               arg4_m3effb4dc6c29bcf1,
               EndCityPieces.addPiece(
                  arg0_m3effb4dc6c29bcf1, local8_3_m3effb4dc6c29bcf1, new BlockPos(-1, 0, -1), "second_floor_2", local7_2_m3effb4dc6c29bcf1, false
               )
            );
            local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
               arg4_m3effb4dc6c29bcf1,
               EndCityPieces.addPiece(
                  arg0_m3effb4dc6c29bcf1, local8_3_m3effb4dc6c29bcf1, new BlockPos(-1, 4, -1), "third_floor_2", local7_2_m3effb4dc6c29bcf1, false
               )
            );
            local8_3_m3effb4dc6c29bcf1 = EndCityPieces.addHelper(
               arg4_m3effb4dc6c29bcf1,
               EndCityPieces.addPiece(
                  arg0_m3effb4dc6c29bcf1, local8_3_m3effb4dc6c29bcf1, new BlockPos(-1, 8, -1), "third_roof", local7_2_m3effb4dc6c29bcf1, true
               )
            );
            EndCityPieces.recursiveChildren(
               arg0_m3effb4dc6c29bcf1,
               EndCityPieces.TOWER_GENERATOR,
               arg1_m3effb4dc6c29bcf1 + 1,
               local8_3_m3effb4dc6c29bcf1,
               null,
               arg4_m3effb4dc6c29bcf1,
               arg5_m3effb4dc6c29bcf1
            );
         }

         return true;
      }

      @Override
      public void init() {
      }
   };
   static final List<Tuple<Rotation, BlockPos>> TOWER_BRIDGES = Lists.newArrayList(
      new Tuple<>(Rotation.NONE, new BlockPos(1, -1, 0)),
      new Tuple<>(Rotation.CLOCKWISE_90, new BlockPos(6, -1, 1)),
      new Tuple<>(Rotation.COUNTERCLOCKWISE_90, new BlockPos(0, -1, 5)),
      new Tuple<>(Rotation.CLOCKWISE_180, new BlockPos(5, -1, 6))
   );
   static final EndCityPieces.SectionGenerator TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
      @Override
      public void init() {
      }

      @Override
      public boolean generate(
         StructureTemplateManager arg0_m96ffeeac3dc362da,
         int arg1_m96ffeeac3dc362da,
         EndCityPieces.EndCityPiece arg2_m96ffeeac3dc362da,
         BlockPos arg3_m96ffeeac3dc362da,
         List<StructurePiece> arg4_m96ffeeac3dc362da,
         RandomSource arg5_m96ffeeac3dc362da
      ) {
         Rotation local7_1_m96ffeeac3dc362da = arg2_m96ffeeac3dc362da.placeSettings().getRotation();
         EndCityPieces.EndCityPiece local8_2_m96ffeeac3dc362da = EndCityPieces.addHelper(
            arg4_m96ffeeac3dc362da,
            EndCityPieces.addPiece(
               arg0_m96ffeeac3dc362da,
               arg2_m96ffeeac3dc362da,
               new BlockPos(3 + arg5_m96ffeeac3dc362da.nextInt(2), -3, 3 + arg5_m96ffeeac3dc362da.nextInt(2)),
               "tower_base",
               local7_1_m96ffeeac3dc362da,
               true
            )
         );
         local8_2_m96ffeeac3dc362da = EndCityPieces.addHelper(
            arg4_m96ffeeac3dc362da,
            EndCityPieces.addPiece(arg0_m96ffeeac3dc362da, local8_2_m96ffeeac3dc362da, new BlockPos(0, 7, 0), "tower_piece", local7_1_m96ffeeac3dc362da, true)
         );
         EndCityPieces.EndCityPiece local9_5_m96ffeeac3dc362da = arg5_m96ffeeac3dc362da.nextInt(3) == 0 ? local8_2_m96ffeeac3dc362da : null;
         int local10_6_m96ffeeac3dc362da = 1 + arg5_m96ffeeac3dc362da.nextInt(3);

         for (int local11_7_m96ffeeac3dc362da = 0; local11_7_m96ffeeac3dc362da < local10_6_m96ffeeac3dc362da; local11_7_m96ffeeac3dc362da++) {
            local8_2_m96ffeeac3dc362da = EndCityPieces.addHelper(
               arg4_m96ffeeac3dc362da,
               EndCityPieces.addPiece(
                  arg0_m96ffeeac3dc362da, local8_2_m96ffeeac3dc362da, new BlockPos(0, 4, 0), "tower_piece", local7_1_m96ffeeac3dc362da, true
               )
            );
            if (local11_7_m96ffeeac3dc362da < local10_6_m96ffeeac3dc362da - 1 && arg5_m96ffeeac3dc362da.nextBoolean()) {
               local9_5_m96ffeeac3dc362da = local8_2_m96ffeeac3dc362da;
            }
         }

         if (local9_5_m96ffeeac3dc362da != null) {
            for (Tuple<Rotation, BlockPos> local12_11_m96ffeeac3dc362da : EndCityPieces.TOWER_BRIDGES) {
               if (arg5_m96ffeeac3dc362da.nextBoolean()) {
                  EndCityPieces.EndCityPiece local13_12_m96ffeeac3dc362da = EndCityPieces.addHelper(
                     arg4_m96ffeeac3dc362da,
                     EndCityPieces.addPiece(
                        arg0_m96ffeeac3dc362da,
                        local9_5_m96ffeeac3dc362da,
                        local12_11_m96ffeeac3dc362da.getB(),
                        "bridge_end",
                        local7_1_m96ffeeac3dc362da.getRotated(local12_11_m96ffeeac3dc362da.getA()),
                        true
                     )
                  );
                  EndCityPieces.recursiveChildren(
                     arg0_m96ffeeac3dc362da,
                     EndCityPieces.TOWER_BRIDGE_GENERATOR,
                     arg1_m96ffeeac3dc362da + 1,
                     local13_12_m96ffeeac3dc362da,
                     null,
                     arg4_m96ffeeac3dc362da,
                     arg5_m96ffeeac3dc362da
                  );
               }
            }

            local8_2_m96ffeeac3dc362da = EndCityPieces.addHelper(
               arg4_m96ffeeac3dc362da,
               EndCityPieces.addPiece(
                  arg0_m96ffeeac3dc362da, local8_2_m96ffeeac3dc362da, new BlockPos(-1, 4, -1), "tower_top", local7_1_m96ffeeac3dc362da, true
               )
            );
         } else {
            if (arg1_m96ffeeac3dc362da != 7) {
               return EndCityPieces.recursiveChildren(
                  arg0_m96ffeeac3dc362da,
                  EndCityPieces.FAT_TOWER_GENERATOR,
                  arg1_m96ffeeac3dc362da + 1,
                  local8_2_m96ffeeac3dc362da,
                  null,
                  arg4_m96ffeeac3dc362da,
                  arg5_m96ffeeac3dc362da
               );
            }

            local8_2_m96ffeeac3dc362da = EndCityPieces.addHelper(
               arg4_m96ffeeac3dc362da,
               EndCityPieces.addPiece(
                  arg0_m96ffeeac3dc362da, local8_2_m96ffeeac3dc362da, new BlockPos(-1, 4, -1), "tower_top", local7_1_m96ffeeac3dc362da, true
               )
            );
         }

         return true;
      }
   };
   static final EndCityPieces.SectionGenerator TOWER_BRIDGE_GENERATOR = new EndCityPieces.SectionGenerator() {
      public boolean shipCreated;

      @Override
      public void init() {
         this.shipCreated = false;
      }

      @Override
      public boolean generate(
         StructureTemplateManager arg0_m8c79a2dff076521a,
         int arg1_m8c79a2dff076521a,
         EndCityPieces.EndCityPiece arg2_m8c79a2dff076521a,
         BlockPos arg3_m8c79a2dff076521a,
         List<StructurePiece> arg4_m8c79a2dff076521a,
         RandomSource arg5_m8c79a2dff076521a
      ) {
         Rotation local7_1_m8c79a2dff076521a = arg2_m8c79a2dff076521a.placeSettings().getRotation();
         int local8_2_m8c79a2dff076521a = arg5_m8c79a2dff076521a.nextInt(4) + 1;
         EndCityPieces.EndCityPiece local9_3_m8c79a2dff076521a = EndCityPieces.addHelper(
            arg4_m8c79a2dff076521a,
            EndCityPieces.addPiece(arg0_m8c79a2dff076521a, arg2_m8c79a2dff076521a, new BlockPos(0, 0, -4), "bridge_piece", local7_1_m8c79a2dff076521a, true)
         );
         local9_3_m8c79a2dff076521a.setGenDepth(-1);
         int local10_4_m8c79a2dff076521a = 0;

         for (int local11_5_m8c79a2dff076521a = 0; local11_5_m8c79a2dff076521a < local8_2_m8c79a2dff076521a; local11_5_m8c79a2dff076521a++) {
            if (arg5_m8c79a2dff076521a.nextBoolean()) {
               local9_3_m8c79a2dff076521a = EndCityPieces.addHelper(
                  arg4_m8c79a2dff076521a,
                  EndCityPieces.addPiece(
                     arg0_m8c79a2dff076521a,
                     local9_3_m8c79a2dff076521a,
                     new BlockPos(0, local10_4_m8c79a2dff076521a, -4),
                     "bridge_piece",
                     local7_1_m8c79a2dff076521a,
                     true
                  )
               );
               local10_4_m8c79a2dff076521a = 0;
            } else {
               if (arg5_m8c79a2dff076521a.nextBoolean()) {
                  local9_3_m8c79a2dff076521a = EndCityPieces.addHelper(
                     arg4_m8c79a2dff076521a,
                     EndCityPieces.addPiece(
                        arg0_m8c79a2dff076521a,
                        local9_3_m8c79a2dff076521a,
                        new BlockPos(0, local10_4_m8c79a2dff076521a, -4),
                        "bridge_steep_stairs",
                        local7_1_m8c79a2dff076521a,
                        true
                     )
                  );
               } else {
                  local9_3_m8c79a2dff076521a = EndCityPieces.addHelper(
                     arg4_m8c79a2dff076521a,
                     EndCityPieces.addPiece(
                        arg0_m8c79a2dff076521a,
                        local9_3_m8c79a2dff076521a,
                        new BlockPos(0, local10_4_m8c79a2dff076521a, -8),
                        "bridge_gentle_stairs",
                        local7_1_m8c79a2dff076521a,
                        true
                     )
                  );
               }

               local10_4_m8c79a2dff076521a = 4;
            }
         }

         if (!this.shipCreated && arg5_m8c79a2dff076521a.nextInt(10 - arg1_m8c79a2dff076521a) == 0) {
            EndCityPieces.addHelper(
               arg4_m8c79a2dff076521a,
               EndCityPieces.addPiece(
                  arg0_m8c79a2dff076521a,
                  local9_3_m8c79a2dff076521a,
                  new BlockPos(-8 + arg5_m8c79a2dff076521a.nextInt(8), local10_4_m8c79a2dff076521a, -70 + arg5_m8c79a2dff076521a.nextInt(10)),
                  "ship",
                  local7_1_m8c79a2dff076521a,
                  true
               )
            );
            this.shipCreated = true;
         } else if (!EndCityPieces.recursiveChildren(
            arg0_m8c79a2dff076521a,
            EndCityPieces.HOUSE_TOWER_GENERATOR,
            arg1_m8c79a2dff076521a + 1,
            local9_3_m8c79a2dff076521a,
            new BlockPos(-3, local10_4_m8c79a2dff076521a + 1, -11),
            arg4_m8c79a2dff076521a,
            arg5_m8c79a2dff076521a
         )) {
            return false;
         }

         local9_3_m8c79a2dff076521a = EndCityPieces.addHelper(
            arg4_m8c79a2dff076521a,
            EndCityPieces.addPiece(
               arg0_m8c79a2dff076521a,
               local9_3_m8c79a2dff076521a,
               new BlockPos(4, local10_4_m8c79a2dff076521a, 0),
               "bridge_end",
               local7_1_m8c79a2dff076521a.getRotated(Rotation.CLOCKWISE_180),
               true
            )
         );
         local9_3_m8c79a2dff076521a.setGenDepth(-1);
         return true;
      }
   };
   static final List<Tuple<Rotation, BlockPos>> FAT_TOWER_BRIDGES = Lists.newArrayList(
      new Tuple<>(Rotation.NONE, new BlockPos(4, -1, 0)),
      new Tuple<>(Rotation.CLOCKWISE_90, new BlockPos(12, -1, 4)),
      new Tuple<>(Rotation.COUNTERCLOCKWISE_90, new BlockPos(0, -1, 8)),
      new Tuple<>(Rotation.CLOCKWISE_180, new BlockPos(8, -1, 12))
   );
   static final EndCityPieces.SectionGenerator FAT_TOWER_GENERATOR = new EndCityPieces.SectionGenerator() {
      @Override
      public void init() {
      }

      @Override
      public boolean generate(
         StructureTemplateManager arg0_me108d3338ebf2a2a,
         int arg1_me108d3338ebf2a2a,
         EndCityPieces.EndCityPiece arg2_me108d3338ebf2a2a,
         BlockPos arg3_me108d3338ebf2a2a,
         List<StructurePiece> arg4_me108d3338ebf2a2a,
         RandomSource arg5_me108d3338ebf2a2a
      ) {
         Rotation local7_1_me108d3338ebf2a2a = arg2_me108d3338ebf2a2a.placeSettings().getRotation();
         EndCityPieces.EndCityPiece local8_2_me108d3338ebf2a2a = EndCityPieces.addHelper(
            arg4_me108d3338ebf2a2a,
            EndCityPieces.addPiece(arg0_me108d3338ebf2a2a, arg2_me108d3338ebf2a2a, new BlockPos(-3, 4, -3), "fat_tower_base", local7_1_me108d3338ebf2a2a, true)
         );
         local8_2_me108d3338ebf2a2a = EndCityPieces.addHelper(
            arg4_me108d3338ebf2a2a,
            EndCityPieces.addPiece(
               arg0_me108d3338ebf2a2a, local8_2_me108d3338ebf2a2a, new BlockPos(0, 4, 0), "fat_tower_middle", local7_1_me108d3338ebf2a2a, true
            )
         );

         for (int local9_3_me108d3338ebf2a2a = 0; local9_3_me108d3338ebf2a2a < 2 && arg5_me108d3338ebf2a2a.nextInt(3) != 0; local9_3_me108d3338ebf2a2a++) {
            local8_2_me108d3338ebf2a2a = EndCityPieces.addHelper(
               arg4_me108d3338ebf2a2a,
               EndCityPieces.addPiece(
                  arg0_me108d3338ebf2a2a, local8_2_me108d3338ebf2a2a, new BlockPos(0, 8, 0), "fat_tower_middle", local7_1_me108d3338ebf2a2a, true
               )
            );

            for (Tuple<Rotation, BlockPos> local11_5_me108d3338ebf2a2a : EndCityPieces.FAT_TOWER_BRIDGES) {
               if (arg5_me108d3338ebf2a2a.nextBoolean()) {
                  EndCityPieces.EndCityPiece local12_6_me108d3338ebf2a2a = EndCityPieces.addHelper(
                     arg4_me108d3338ebf2a2a,
                     EndCityPieces.addPiece(
                        arg0_me108d3338ebf2a2a,
                        local8_2_me108d3338ebf2a2a,
                        local11_5_me108d3338ebf2a2a.getB(),
                        "bridge_end",
                        local7_1_me108d3338ebf2a2a.getRotated(local11_5_me108d3338ebf2a2a.getA()),
                        true
                     )
                  );
                  EndCityPieces.recursiveChildren(
                     arg0_me108d3338ebf2a2a,
                     EndCityPieces.TOWER_BRIDGE_GENERATOR,
                     arg1_me108d3338ebf2a2a + 1,
                     local12_6_me108d3338ebf2a2a,
                     null,
                     arg4_me108d3338ebf2a2a,
                     arg5_me108d3338ebf2a2a
                  );
               }
            }
         }

         local8_2_me108d3338ebf2a2a = EndCityPieces.addHelper(
            arg4_me108d3338ebf2a2a,
            EndCityPieces.addPiece(
               arg0_me108d3338ebf2a2a, local8_2_me108d3338ebf2a2a, new BlockPos(-2, 8, -2), "fat_tower_top", local7_1_me108d3338ebf2a2a, true
            )
         );
         return true;
      }
   };

   public static void startHouseTower(
      StructureTemplateManager arg0_me5377638828bd388,
      BlockPos arg1_me5377638828bd388,
      Rotation arg2_me5377638828bd388,
      List<StructurePiece> arg3_me5377638828bd388,
      RandomSource arg4_me5377638828bd388
   ) {
      FAT_TOWER_GENERATOR.init();
      HOUSE_TOWER_GENERATOR.init();
      TOWER_BRIDGE_GENERATOR.init();
      TOWER_GENERATOR.init();
      EndCityPieces.EndCityPiece local5_1_me5377638828bd388 = addHelper(
         arg3_me5377638828bd388, new EndCityPieces.EndCityPiece(arg0_me5377638828bd388, "base_floor", arg1_me5377638828bd388, arg2_me5377638828bd388, true)
      );
      local5_1_me5377638828bd388 = addHelper(
         arg3_me5377638828bd388,
         addPiece(arg0_me5377638828bd388, local5_1_me5377638828bd388, new BlockPos(-1, 0, -1), "second_floor_1", arg2_me5377638828bd388, false)
      );
      local5_1_me5377638828bd388 = addHelper(
         arg3_me5377638828bd388,
         addPiece(arg0_me5377638828bd388, local5_1_me5377638828bd388, new BlockPos(-1, 4, -1), "third_floor_1", arg2_me5377638828bd388, false)
      );
      local5_1_me5377638828bd388 = addHelper(
         arg3_me5377638828bd388,
         addPiece(arg0_me5377638828bd388, local5_1_me5377638828bd388, new BlockPos(-1, 8, -1), "third_roof", arg2_me5377638828bd388, true)
      );
      recursiveChildren(arg0_me5377638828bd388, TOWER_GENERATOR, 1, local5_1_me5377638828bd388, null, arg3_me5377638828bd388, arg4_me5377638828bd388);
   }

   static EndCityPieces.EndCityPiece addHelper(List<StructurePiece> arg0_m3bfcd3f6572c11cb, EndCityPieces.EndCityPiece arg1_m3bfcd3f6572c11cb) {
      arg0_m3bfcd3f6572c11cb.add(arg1_m3bfcd3f6572c11cb);
      return arg1_m3bfcd3f6572c11cb;
   }

   static boolean recursiveChildren(
      StructureTemplateManager arg0_m2a7cd5459cb4c351,
      EndCityPieces.SectionGenerator arg1_m2a7cd5459cb4c351,
      int arg2_m2a7cd5459cb4c351,
      EndCityPieces.EndCityPiece arg3_m2a7cd5459cb4c351,
      BlockPos arg4_m2a7cd5459cb4c351,
      List<StructurePiece> arg5_m2a7cd5459cb4c351,
      RandomSource arg6_m2a7cd5459cb4c351
   ) {
      if (arg2_m2a7cd5459cb4c351 > 8) {
         return false;
      }

      List<StructurePiece> local7_2_m2a7cd5459cb4c351 = Lists.newArrayList();
      if (arg1_m2a7cd5459cb4c351.generate(
         arg0_m2a7cd5459cb4c351, arg2_m2a7cd5459cb4c351, arg3_m2a7cd5459cb4c351, arg4_m2a7cd5459cb4c351, local7_2_m2a7cd5459cb4c351, arg6_m2a7cd5459cb4c351
      )) {
         boolean local8_3_m2a7cd5459cb4c351 = false;
         int local9_4_m2a7cd5459cb4c351 = arg6_m2a7cd5459cb4c351.nextInt();

         for (StructurePiece local11_6_m2a7cd5459cb4c351 : local7_2_m2a7cd5459cb4c351) {
            local11_6_m2a7cd5459cb4c351.setGenDepth(local9_4_m2a7cd5459cb4c351);
            StructurePiece local12_7_m2a7cd5459cb4c351 = StructurePiece.findCollisionPiece(arg5_m2a7cd5459cb4c351, local11_6_m2a7cd5459cb4c351.getBoundingBox());
            if (local12_7_m2a7cd5459cb4c351 != null && local12_7_m2a7cd5459cb4c351.getGenDepth() != arg3_m2a7cd5459cb4c351.getGenDepth()) {
               local8_3_m2a7cd5459cb4c351 = true;
               break;
            }
         }

         if (!local8_3_m2a7cd5459cb4c351) {
            arg5_m2a7cd5459cb4c351.addAll(local7_2_m2a7cd5459cb4c351);
            return true;
         }
      }

      return false;
   }

   static EndCityPieces.EndCityPiece addPiece(
      StructureTemplateManager arg0_me5bc6aa267c0bc40,
      EndCityPieces.EndCityPiece arg1_me5bc6aa267c0bc40,
      BlockPos arg2_me5bc6aa267c0bc40,
      String arg3_me5bc6aa267c0bc40,
      Rotation arg4_me5bc6aa267c0bc40,
      boolean arg5_me5bc6aa267c0bc40
   ) {
      EndCityPieces.EndCityPiece local6_1_me5bc6aa267c0bc40 = new EndCityPieces.EndCityPiece(
         arg0_me5bc6aa267c0bc40, arg3_me5bc6aa267c0bc40, arg1_me5bc6aa267c0bc40.templatePosition(), arg4_me5bc6aa267c0bc40, arg5_me5bc6aa267c0bc40
      );
      BlockPos local7_2_me5bc6aa267c0bc40 = arg1_me5bc6aa267c0bc40.template()
         .calculateConnectedPosition(arg1_me5bc6aa267c0bc40.placeSettings(), arg2_me5bc6aa267c0bc40, local6_1_me5bc6aa267c0bc40.placeSettings(), BlockPos.ZERO);
      local6_1_me5bc6aa267c0bc40.move(local7_2_me5bc6aa267c0bc40.getX(), local7_2_me5bc6aa267c0bc40.getY(), local7_2_me5bc6aa267c0bc40.getZ());
      return local6_1_me5bc6aa267c0bc40;
   }

   public static class EndCityPiece extends TemplateStructurePiece {
      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m20c0f775f9d613a7, CompoundTag arg1_m20c0f775f9d613a7) {
         super.addAdditionalSaveData(arg0_m20c0f775f9d613a7, arg1_m20c0f775f9d613a7);
         arg1_m20c0f775f9d613a7.putString("Rot", this.placeSettings.getRotation().name());
         arg1_m20c0f775f9d613a7.putBoolean("OW", this.placeSettings.getProcessors().get(0) == BlockIgnoreProcessor.STRUCTURE_BLOCK);
      }

      private static ResourceLocation makeResourceLocation(String arg0_mb1f56ed21de98ea3) {
         return ResourceLocation.withDefaultNamespace("end_city/" + arg0_mb1f56ed21de98ea3);
      }

      @Override
      protected void handleDataMarker(
         String arg0_m6c5611d5c0961234,
         BlockPos arg1_m6c5611d5c0961234,
         ServerLevelAccessor arg2_m6c5611d5c0961234,
         RandomSource arg3_m6c5611d5c0961234,
         BoundingBox arg4_m6c5611d5c0961234
      ) {
         if (arg0_m6c5611d5c0961234.startsWith("Chest")) {
            BlockPos local6_1_m6c5611d5c0961234 = arg1_m6c5611d5c0961234.below();
            if (arg4_m6c5611d5c0961234.isInside(local6_1_m6c5611d5c0961234)) {
               RandomizableContainer.setBlockEntityLootTable(
                  arg2_m6c5611d5c0961234, arg3_m6c5611d5c0961234, local6_1_m6c5611d5c0961234, BuiltInLootTables.END_CITY_TREASURE
               );
            }
         } else if (arg4_m6c5611d5c0961234.isInside(arg1_m6c5611d5c0961234) && Level.isInSpawnableBounds(arg1_m6c5611d5c0961234)) {
            if (arg0_m6c5611d5c0961234.startsWith("Sentry")) {
               Shulker local6_4_m6c5611d5c0961234 = EntityType.SHULKER.create(arg2_m6c5611d5c0961234.getLevel(), EntitySpawnReason.STRUCTURE);
               if (local6_4_m6c5611d5c0961234 != null) {
                  local6_4_m6c5611d5c0961234.setPos(arg1_m6c5611d5c0961234.getX() + 0.5, arg1_m6c5611d5c0961234.getY(), arg1_m6c5611d5c0961234.getZ() + 0.5);
                  arg2_m6c5611d5c0961234.addFreshEntity(local6_4_m6c5611d5c0961234);
               }
            } else if (arg0_m6c5611d5c0961234.startsWith("Elytra")) {
               ItemFrame local6_7_m6c5611d5c0961234 = new ItemFrame(
                  arg2_m6c5611d5c0961234.getLevel(), arg1_m6c5611d5c0961234, this.placeSettings.getRotation().rotate(Direction.SOUTH)
               );
               local6_7_m6c5611d5c0961234.setItem(new ItemStack(Items.ELYTRA), false);
               arg2_m6c5611d5c0961234.addFreshEntity(local6_7_m6c5611d5c0961234);
            }
         }
      }

      public EndCityPiece(StructureTemplateManager arg0_m21611ccfc7e987f6, CompoundTag arg1_m21611ccfc7e987f6) {
         super(
            StructurePieceType.END_CITY_PIECE,
            arg1_m21611ccfc7e987f6,
            arg0_m21611ccfc7e987f6,
            arg1_m21dfc46d6880f4f7 -> makeSettings(arg1_m21611ccfc7e987f6.getBoolean("OW"), Rotation.valueOf(arg1_m21611ccfc7e987f6.getString("Rot")))
         );
      }

      @Override
      protected ResourceLocation makeTemplateLocation() {
         return makeResourceLocation(this.templateName);
      }

      private static StructurePlaceSettings makeSettings(boolean arg0_m0a2c274e660bb96b, Rotation arg1_m0a2c274e660bb96b) {
         BlockIgnoreProcessor local2_3_m0a2c274e660bb96b = arg0_m0a2c274e660bb96b
            ? BlockIgnoreProcessor.STRUCTURE_BLOCK
            : BlockIgnoreProcessor.STRUCTURE_AND_AIR;
         return new StructurePlaceSettings().setIgnoreEntities(true).addProcessor(local2_3_m0a2c274e660bb96b).setRotation(arg1_m0a2c274e660bb96b);
      }

      public EndCityPiece(
         StructureTemplateManager arg0_m22565e719b8d412d,
         String arg1_m22565e719b8d412d,
         BlockPos arg2_m22565e719b8d412d,
         Rotation arg3_m22565e719b8d412d,
         boolean arg4_m22565e719b8d412d
      ) {
         super(
            StructurePieceType.END_CITY_PIECE,
            0,
            arg0_m22565e719b8d412d,
            makeResourceLocation(arg1_m22565e719b8d412d),
            arg1_m22565e719b8d412d,
            makeSettings(arg4_m22565e719b8d412d, arg3_m22565e719b8d412d),
            arg2_m22565e719b8d412d
         );
      }
   }

   interface SectionGenerator {
      boolean generate(StructureTemplateManager var1, int var2, EndCityPieces.EndCityPiece var3, BlockPos var4, List<StructurePiece> var5, RandomSource var6);

      void init();
   }
}
