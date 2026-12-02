package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class StructureUtils {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int DEFAULT_Y_SEARCH_RADIUS = 10;
   public static final String DEFAULT_TEST_STRUCTURES_DIR = "gameteststructures";
   public static String testStructuresDir = "gameteststructures";

   public static StructureBlockEntity prepareTestStructure(
      GameTestInfo arg0_m86e5da0d7690d678, BlockPos arg1_m86e5da0d7690d678, Rotation arg2_m86e5da0d7690d678, ServerLevel arg3_m86e5da0d7690d678
   ) {
      Vec3i local4_1_m86e5da0d7690d678 = arg3_m86e5da0d7690d678.getStructureManager()
         .get(ResourceLocation.parse(arg0_m86e5da0d7690d678.getStructureName()))
         .orElseThrow(() -> new IllegalStateException("Missing test structure: " + arg0_m86e5da0d7690d678.getStructureName()))
         .getSize();
      BoundingBox local5_2_m86e5da0d7690d678 = getStructureBoundingBox(arg1_m86e5da0d7690d678, local4_1_m86e5da0d7690d678, arg2_m86e5da0d7690d678);
      BlockPos local6_3_m86e5da0d7690d678 = getStartCorner(arg0_m86e5da0d7690d678, arg1_m86e5da0d7690d678, arg2_m86e5da0d7690d678, arg3_m86e5da0d7690d678);
      forceLoadChunks(local5_2_m86e5da0d7690d678, arg3_m86e5da0d7690d678);
      clearSpaceForStructure(local5_2_m86e5da0d7690d678, arg3_m86e5da0d7690d678);
      return createStructureBlock(arg0_m86e5da0d7690d678, local6_3_m86e5da0d7690d678.below(), arg2_m86e5da0d7690d678, arg3_m86e5da0d7690d678);
   }

   public static void encaseStructure(AABB arg0_ma6a6905a3b3d8baf, ServerLevel arg1_ma6a6905a3b3d8baf, boolean arg2_ma6a6905a3b3d8baf) {
      BlockPos local3_1_ma6a6905a3b3d8baf = BlockPos.containing(arg0_ma6a6905a3b3d8baf.minX, arg0_ma6a6905a3b3d8baf.minY, arg0_ma6a6905a3b3d8baf.minZ)
         .offset(-1, 0, -1);
      BlockPos local4_2_ma6a6905a3b3d8baf = BlockPos.containing(arg0_ma6a6905a3b3d8baf.maxX, arg0_ma6a6905a3b3d8baf.maxY, arg0_ma6a6905a3b3d8baf.maxZ);
      BlockPos.betweenClosedStream(local3_1_ma6a6905a3b3d8baf, local4_2_ma6a6905a3b3d8baf)
         .forEach(
            arg4_m06873e69a9f8279d -> {
               boolean local5_4_m06873e69a9f8279d = arg4_m06873e69a9f8279d.getX() == local3_1_ma6a6905a3b3d8baf.getX()
                  || arg4_m06873e69a9f8279d.getX() == local4_2_ma6a6905a3b3d8baf.getX()
                  || arg4_m06873e69a9f8279d.getZ() == local3_1_ma6a6905a3b3d8baf.getZ()
                  || arg4_m06873e69a9f8279d.getZ() == local4_2_ma6a6905a3b3d8baf.getZ();
               boolean local6_7_m06873e69a9f8279d = arg4_m06873e69a9f8279d.getY() == local4_2_ma6a6905a3b3d8baf.getY();
               if (local5_4_m06873e69a9f8279d || local6_7_m06873e69a9f8279d && arg2_ma6a6905a3b3d8baf) {
                  arg1_ma6a6905a3b3d8baf.setBlockAndUpdate(arg4_m06873e69a9f8279d, Blocks.BARRIER.defaultBlockState());
               }
            }
         );
   }

   public static BlockPos getTransformedFarCorner(BlockPos arg0_m0ec5f1d4642a90a3, Vec3i arg1_m0ec5f1d4642a90a3, Rotation arg2_m0ec5f1d4642a90a3) {
      BlockPos local3_1_m0ec5f1d4642a90a3 = arg0_m0ec5f1d4642a90a3.offset(arg1_m0ec5f1d4642a90a3).offset(-1, -1, -1);
      return StructureTemplate.transform(local3_1_m0ec5f1d4642a90a3, Mirror.NONE, arg2_m0ec5f1d4642a90a3, arg0_m0ec5f1d4642a90a3);
   }

   public static int getRotationStepsForRotation(Rotation arg0_m2e85176304cc1f12) {
      switch (arg0_m2e85176304cc1f12) {
         case NONE:
            return 0;
         case CLOCKWISE_90:
            return 1;
         case CLOCKWISE_180:
            return 2;
         case COUNTERCLOCKWISE_90:
            return 3;
         default:
            throw new IllegalArgumentException("Unknown rotation value, don't know how many steps it represents: " + arg0_m2e85176304cc1f12);
      }
   }

   public static void clearSpaceForStructure(BoundingBox arg0_mfcc10ac1ff9e42f6, ServerLevel arg1_mfcc10ac1ff9e42f6) {
      int local2_1_mfcc10ac1ff9e42f6 = arg0_mfcc10ac1ff9e42f6.minY() - 1;
      BoundingBox local3_2_mfcc10ac1ff9e42f6 = new BoundingBox(
         arg0_mfcc10ac1ff9e42f6.minX() - 2,
         arg0_mfcc10ac1ff9e42f6.minY() - 3,
         arg0_mfcc10ac1ff9e42f6.minZ() - 3,
         arg0_mfcc10ac1ff9e42f6.maxX() + 3,
         arg0_mfcc10ac1ff9e42f6.maxY() + 20,
         arg0_mfcc10ac1ff9e42f6.maxZ() + 3
      );
      BlockPos.betweenClosedStream(local3_2_mfcc10ac1ff9e42f6)
         .forEach(arg2_m427d0d272d12d8eb -> clearBlock(local2_1_mfcc10ac1ff9e42f6, arg2_m427d0d272d12d8eb, arg1_mfcc10ac1ff9e42f6));
      arg1_mfcc10ac1ff9e42f6.getBlockTicks().clearArea(local3_2_mfcc10ac1ff9e42f6);
      arg1_mfcc10ac1ff9e42f6.clearBlockEvents(local3_2_mfcc10ac1ff9e42f6);
      AABB local4_3_mfcc10ac1ff9e42f6 = AABB.of(local3_2_mfcc10ac1ff9e42f6);
      List<Entity> local5_4_mfcc10ac1ff9e42f6 = arg1_mfcc10ac1ff9e42f6.getEntitiesOfClass(
         Entity.class, local4_3_mfcc10ac1ff9e42f6, arg0_m73d3764f4a34e304 -> !(arg0_m73d3764f4a34e304 instanceof Player)
      );
      local5_4_mfcc10ac1ff9e42f6.forEach(Entity::discard);
   }

   public static Optional<BlockPos> findStructureBlockContainingPos(
      BlockPos arg0_m34bf2502db603923, int arg1_m34bf2502db603923, ServerLevel arg2_m34bf2502db603923
   ) {
      return findStructureBlocks(arg0_m34bf2502db603923, arg1_m34bf2502db603923, arg2_m34bf2502db603923)
         .filter(arg2_m0cab3eb7e9b6ac91 -> doesStructureContain(arg2_m0cab3eb7e9b6ac91, arg0_m34bf2502db603923, arg2_m34bf2502db603923))
         .findFirst();
   }

   private static BoundingBox getBoundingBoxAtGround(BlockPos arg0_m99dcd2eb5ada6447, int arg1_m99dcd2eb5ada6447, ServerLevel arg2_m99dcd2eb5ada6447) {
      BlockPos local3_1_m99dcd2eb5ada6447 = BlockPos.containing(
         arg0_m99dcd2eb5ada6447.getX(),
         arg2_m99dcd2eb5ada6447.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, arg0_m99dcd2eb5ada6447).getY(),
         arg0_m99dcd2eb5ada6447.getZ()
      );
      return new BoundingBox(local3_1_m99dcd2eb5ada6447).inflatedBy(arg1_m99dcd2eb5ada6447, 10, arg1_m99dcd2eb5ada6447);
   }

   public static void createNewEmptyStructureBlock(
      String arg0_m91a4f4ff633a1ef7,
      BlockPos arg1_m91a4f4ff633a1ef7,
      Vec3i arg2_m91a4f4ff633a1ef7,
      Rotation arg3_m91a4f4ff633a1ef7,
      ServerLevel arg4_m91a4f4ff633a1ef7
   ) {
      BoundingBox local5_1_m91a4f4ff633a1ef7 = getStructureBoundingBox(arg1_m91a4f4ff633a1ef7.above(), arg2_m91a4f4ff633a1ef7, arg3_m91a4f4ff633a1ef7);
      clearSpaceForStructure(local5_1_m91a4f4ff633a1ef7, arg4_m91a4f4ff633a1ef7);
      arg4_m91a4f4ff633a1ef7.setBlockAndUpdate(arg1_m91a4f4ff633a1ef7, Blocks.STRUCTURE_BLOCK.defaultBlockState());
      StructureBlockEntity local6_2_m91a4f4ff633a1ef7 = (StructureBlockEntity)arg4_m91a4f4ff633a1ef7.getBlockEntity(arg1_m91a4f4ff633a1ef7);
      local6_2_m91a4f4ff633a1ef7.setIgnoreEntities(false);
      local6_2_m91a4f4ff633a1ef7.setStructureName(ResourceLocation.parse(arg0_m91a4f4ff633a1ef7));
      local6_2_m91a4f4ff633a1ef7.setMetaData(arg0_m91a4f4ff633a1ef7);
      local6_2_m91a4f4ff633a1ef7.setStructureSize(arg2_m91a4f4ff633a1ef7);
      local6_2_m91a4f4ff633a1ef7.setMode(StructureMode.SAVE);
      local6_2_m91a4f4ff633a1ef7.setShowBoundingBox(true);
   }

   private static void clearBlock(int arg0_m07a0754de8461852, BlockPos arg1_m07a0754de8461852, ServerLevel arg2_m07a0754de8461852) {
      BlockState local3_1_m07a0754de8461852;
      if (arg1_m07a0754de8461852.getY() < arg0_m07a0754de8461852) {
         local3_1_m07a0754de8461852 = Blocks.STONE.defaultBlockState();
      } else {
         local3_1_m07a0754de8461852 = Blocks.AIR.defaultBlockState();
      }

      BlockInput local4_4_m07a0754de8461852 = new BlockInput(local3_1_m07a0754de8461852, Collections.emptySet(), null);
      local4_4_m07a0754de8461852.place(arg2_m07a0754de8461852, arg1_m07a0754de8461852, 2);
      arg2_m07a0754de8461852.blockUpdated(arg1_m07a0754de8461852, local3_1_m07a0754de8461852.getBlock());
   }

   public static void addCommandBlockAndButtonToStartTest(
      BlockPos arg0_mfa5ca6ec49a87120, BlockPos arg1_mfa5ca6ec49a87120, Rotation arg2_mfa5ca6ec49a87120, ServerLevel arg3_mfa5ca6ec49a87120
   ) {
      BlockPos local4_1_mfa5ca6ec49a87120 = StructureTemplate.transform(
         arg0_mfa5ca6ec49a87120.offset(arg1_mfa5ca6ec49a87120), Mirror.NONE, arg2_mfa5ca6ec49a87120, arg0_mfa5ca6ec49a87120
      );
      arg3_mfa5ca6ec49a87120.setBlockAndUpdate(local4_1_mfa5ca6ec49a87120, Blocks.COMMAND_BLOCK.defaultBlockState());
      CommandBlockEntity local5_2_mfa5ca6ec49a87120 = (CommandBlockEntity)arg3_mfa5ca6ec49a87120.getBlockEntity(local4_1_mfa5ca6ec49a87120);
      local5_2_mfa5ca6ec49a87120.getCommandBlock().setCommand("test runclosest");
      BlockPos local6_3_mfa5ca6ec49a87120 = StructureTemplate.transform(
         local4_1_mfa5ca6ec49a87120.offset(0, 0, -1), Mirror.NONE, arg2_mfa5ca6ec49a87120, local4_1_mfa5ca6ec49a87120
      );
      arg3_mfa5ca6ec49a87120.setBlockAndUpdate(local6_3_mfa5ca6ec49a87120, Blocks.STONE_BUTTON.defaultBlockState().rotate(arg2_mfa5ca6ec49a87120));
   }

   public static AABB getStructureBounds(StructureBlockEntity arg0_m9d65e9c6ad4f950b) {
      return AABB.of(getStructureBoundingBox(arg0_m9d65e9c6ad4f950b));
   }

   public static BoundingBox getStructureBoundingBox(StructureBlockEntity arg0_m57cfe296acbc5d1e) {
      BlockPos local1_1_m57cfe296acbc5d1e = getStructureOrigin(arg0_m57cfe296acbc5d1e);
      BlockPos local2_2_m57cfe296acbc5d1e = getTransformedFarCorner(
         local1_1_m57cfe296acbc5d1e, arg0_m57cfe296acbc5d1e.getStructureSize(), arg0_m57cfe296acbc5d1e.getRotation()
      );
      return BoundingBox.fromCorners(local1_1_m57cfe296acbc5d1e, local2_2_m57cfe296acbc5d1e);
   }

   public static Stream<BlockPos> findStructureBlocks(BlockPos arg0_m582d393aceab4a79, int arg1_m582d393aceab4a79, ServerLevel arg2_m582d393aceab4a79) {
      BoundingBox local3_1_m582d393aceab4a79 = getBoundingBoxAtGround(arg0_m582d393aceab4a79, arg1_m582d393aceab4a79, arg2_m582d393aceab4a79);
      return BlockPos.betweenClosedStream(local3_1_m582d393aceab4a79)
         .filter(arg1_md70f8aab4498995e -> arg2_m582d393aceab4a79.getBlockState(arg1_md70f8aab4498995e).is(Blocks.STRUCTURE_BLOCK))
         .map(BlockPos::immutable);
   }

   public static BoundingBox getStructureBoundingBox(BlockPos arg0_m8942f984dcdbd0c1, Vec3i arg1_m8942f984dcdbd0c1, Rotation arg2_m8942f984dcdbd0c1) {
      BlockPos local3_1_m8942f984dcdbd0c1 = getTransformedFarCorner(arg0_m8942f984dcdbd0c1, arg1_m8942f984dcdbd0c1, arg2_m8942f984dcdbd0c1);
      BoundingBox local4_2_m8942f984dcdbd0c1 = BoundingBox.fromCorners(arg0_m8942f984dcdbd0c1, local3_1_m8942f984dcdbd0c1);
      int local5_3_m8942f984dcdbd0c1 = Math.min(local4_2_m8942f984dcdbd0c1.minX(), local4_2_m8942f984dcdbd0c1.maxX());
      int local6_4_m8942f984dcdbd0c1 = Math.min(local4_2_m8942f984dcdbd0c1.minZ(), local4_2_m8942f984dcdbd0c1.maxZ());
      return local4_2_m8942f984dcdbd0c1.move(
         arg0_m8942f984dcdbd0c1.getX() - local5_3_m8942f984dcdbd0c1, 0, arg0_m8942f984dcdbd0c1.getZ() - local6_4_m8942f984dcdbd0c1
      );
   }

   private static void forceLoadChunks(BoundingBox arg0_m2d203d6e811211ab, ServerLevel arg1_m2d203d6e811211ab) {
      arg0_m2d203d6e811211ab.intersectingChunks()
         .forEach(arg1_m24a815eb9b8a9ad9 -> arg1_m2d203d6e811211ab.setChunkForced(arg1_m24a815eb9b8a9ad9.x, arg1_m24a815eb9b8a9ad9.z, true));
   }

   private static boolean doesStructureContain(BlockPos arg0_m50eda58156a5cd70, BlockPos arg1_m50eda58156a5cd70, ServerLevel arg2_m50eda58156a5cd70) {
      StructureBlockEntity local3_1_m50eda58156a5cd70 = (StructureBlockEntity)arg2_m50eda58156a5cd70.getBlockEntity(arg0_m50eda58156a5cd70);
      return getStructureBoundingBox(local3_1_m50eda58156a5cd70).isInside(arg1_m50eda58156a5cd70);
   }

   public static BlockPos getStructureOrigin(StructureBlockEntity arg0_md8243538ecbe1451) {
      return arg0_md8243538ecbe1451.getBlockPos().offset(arg0_md8243538ecbe1451.getStructurePos());
   }

   public static Optional<BlockPos> findNearestStructureBlock(BlockPos arg0_m468f1d4a7adb43e8, int arg1_m468f1d4a7adb43e8, ServerLevel arg2_m468f1d4a7adb43e8) {
      Comparator<BlockPos> local3_1_m468f1d4a7adb43e8 = Comparator.comparingInt(
         arg1_mb936e093dd909b44 -> arg1_mb936e093dd909b44.distManhattan(arg0_m468f1d4a7adb43e8)
      );
      return findStructureBlocks(arg0_m468f1d4a7adb43e8, arg1_m468f1d4a7adb43e8, arg2_m468f1d4a7adb43e8).min(local3_1_m468f1d4a7adb43e8);
   }

   public static Rotation getRotationForRotationSteps(int arg0_m66ffef11b569a83f) {
      switch (arg0_m66ffef11b569a83f) {
         case 0:
            return Rotation.NONE;
         case 1:
            return Rotation.CLOCKWISE_90;
         case 2:
            return Rotation.CLOCKWISE_180;
         case 3:
            return Rotation.COUNTERCLOCKWISE_90;
         default:
            throw new IllegalArgumentException("rotationSteps must be a value from 0-3. Got value " + arg0_m66ffef11b569a83f);
      }
   }

   public static Stream<BlockPos> lookedAtStructureBlockPos(BlockPos arg0_mc83a3e3ff63fd42c, Entity arg1_mc83a3e3ff63fd42c, ServerLevel arg2_mc83a3e3ff63fd42c) {
      int local3_1_mc83a3e3ff63fd42c = 200;
      Vec3 local4_2_mc83a3e3ff63fd42c = arg1_mc83a3e3ff63fd42c.getEyePosition();
      Vec3 local5_3_mc83a3e3ff63fd42c = local4_2_mc83a3e3ff63fd42c.add(arg1_mc83a3e3ff63fd42c.getLookAngle().scale(200.0));
      return findStructureBlocks(arg0_mc83a3e3ff63fd42c, 200, arg2_mc83a3e3ff63fd42c)
         .map(arg1_me8afee3bdc017441 -> arg2_mc83a3e3ff63fd42c.getBlockEntity(arg1_me8afee3bdc017441, BlockEntityType.STRUCTURE_BLOCK))
         .flatMap(Optional::stream)
         .filter(arg2_m8abb4317958805af -> getStructureBounds(arg2_m8abb4317958805af).clip(local4_2_mc83a3e3ff63fd42c, local5_3_mc83a3e3ff63fd42c).isPresent())
         .map(BlockEntity::getBlockPos)
         .sorted(Comparator.comparing(arg0_mc83a3e3ff63fd42c::distSqr))
         .limit(1L);
   }

   public static Stream<BlockPos> findStructureByTestFunction(
      BlockPos arg0_m7e1c9c5938493845, int arg1_m7e1c9c5938493845, ServerLevel arg2_m7e1c9c5938493845, String arg3_m7e1c9c5938493845
   ) {
      return findStructureBlocks(arg0_m7e1c9c5938493845, arg1_m7e1c9c5938493845, arg2_m7e1c9c5938493845)
         .map(arg1_m00069a707f16fbb9 -> (StructureBlockEntity)arg2_m7e1c9c5938493845.getBlockEntity(arg1_m00069a707f16fbb9))
         .filter(Objects::nonNull)
         .filter(arg1_m20cf648fe16d2de1 -> Objects.equals(arg1_m20cf648fe16d2de1.getStructureName(), arg3_m7e1c9c5938493845))
         .map(BlockEntity::getBlockPos)
         .map(BlockPos::immutable);
   }

   public static BlockPos getStartCorner(
      GameTestInfo arg0_m965c0b445269f61e, BlockPos arg1_m965c0b445269f61e, Rotation arg2_m965c0b445269f61e, ServerLevel arg3_m965c0b445269f61e
   ) {
      Vec3i local4_1_m965c0b445269f61e = arg3_m965c0b445269f61e.getStructureManager()
         .get(ResourceLocation.parse(arg0_m965c0b445269f61e.getStructureName()))
         .orElseThrow(() -> new IllegalStateException("Missing test structure: " + arg0_m965c0b445269f61e.getStructureName()))
         .getSize();
      BlockPos local5_2_m965c0b445269f61e;
      if (arg2_m965c0b445269f61e == Rotation.NONE) {
         local5_2_m965c0b445269f61e = arg1_m965c0b445269f61e;
      } else if (arg2_m965c0b445269f61e == Rotation.CLOCKWISE_90) {
         local5_2_m965c0b445269f61e = arg1_m965c0b445269f61e.offset(local4_1_m965c0b445269f61e.getZ() - 1, 0, 0);
      } else if (arg2_m965c0b445269f61e == Rotation.CLOCKWISE_180) {
         local5_2_m965c0b445269f61e = arg1_m965c0b445269f61e.offset(local4_1_m965c0b445269f61e.getX() - 1, 0, local4_1_m965c0b445269f61e.getZ() - 1);
      } else {
         if (arg2_m965c0b445269f61e != Rotation.COUNTERCLOCKWISE_90) {
            throw new IllegalArgumentException("Invalid rotation: " + arg2_m965c0b445269f61e);
         }

         local5_2_m965c0b445269f61e = arg1_m965c0b445269f61e.offset(0, 0, local4_1_m965c0b445269f61e.getX() - 1);
      }

      return local5_2_m965c0b445269f61e;
   }

   private static StructureBlockEntity createStructureBlock(
      GameTestInfo arg0_m9c4fd4ee21d0bb35, BlockPos arg1_m9c4fd4ee21d0bb35, Rotation arg2_m9c4fd4ee21d0bb35, ServerLevel arg3_m9c4fd4ee21d0bb35
   ) {
      arg3_m9c4fd4ee21d0bb35.setBlockAndUpdate(arg1_m9c4fd4ee21d0bb35, Blocks.STRUCTURE_BLOCK.defaultBlockState());
      StructureBlockEntity local4_1_m9c4fd4ee21d0bb35 = (StructureBlockEntity)arg3_m9c4fd4ee21d0bb35.getBlockEntity(arg1_m9c4fd4ee21d0bb35);
      local4_1_m9c4fd4ee21d0bb35.setMode(StructureMode.LOAD);
      local4_1_m9c4fd4ee21d0bb35.setRotation(arg2_m9c4fd4ee21d0bb35);
      local4_1_m9c4fd4ee21d0bb35.setIgnoreEntities(false);
      local4_1_m9c4fd4ee21d0bb35.setStructureName(ResourceLocation.parse(arg0_m9c4fd4ee21d0bb35.getStructureName()));
      local4_1_m9c4fd4ee21d0bb35.setMetaData(arg0_m9c4fd4ee21d0bb35.getTestName());
      if (!local4_1_m9c4fd4ee21d0bb35.loadStructureInfo(arg3_m9c4fd4ee21d0bb35)) {
         throw new RuntimeException(
            "Failed to load structure info for test: "
               + arg0_m9c4fd4ee21d0bb35.getTestName()
               + ". Structure name: "
               + arg0_m9c4fd4ee21d0bb35.getStructureName()
         );
      } else {
         return local4_1_m9c4fd4ee21d0bb35;
      }
   }

   public static void removeBarriers(AABB arg0_m78bb9c5b410d65bf, ServerLevel arg1_m78bb9c5b410d65bf) {
      BlockPos local2_1_m78bb9c5b410d65bf = BlockPos.containing(arg0_m78bb9c5b410d65bf.minX, arg0_m78bb9c5b410d65bf.minY, arg0_m78bb9c5b410d65bf.minZ)
         .offset(-1, 0, -1);
      BlockPos local3_2_m78bb9c5b410d65bf = BlockPos.containing(arg0_m78bb9c5b410d65bf.maxX, arg0_m78bb9c5b410d65bf.maxY, arg0_m78bb9c5b410d65bf.maxZ);
      BlockPos.betweenClosedStream(local2_1_m78bb9c5b410d65bf, local3_2_m78bb9c5b410d65bf)
         .forEach(
            arg3_m776efd06fb8ecb00 -> {
               boolean local4_4_m776efd06fb8ecb00 = arg3_m776efd06fb8ecb00.getX() == local2_1_m78bb9c5b410d65bf.getX()
                  || arg3_m776efd06fb8ecb00.getX() == local3_2_m78bb9c5b410d65bf.getX()
                  || arg3_m776efd06fb8ecb00.getZ() == local2_1_m78bb9c5b410d65bf.getZ()
                  || arg3_m776efd06fb8ecb00.getZ() == local3_2_m78bb9c5b410d65bf.getZ();
               boolean local5_7_m776efd06fb8ecb00 = arg3_m776efd06fb8ecb00.getY() == local3_2_m78bb9c5b410d65bf.getY();
               if (arg1_m78bb9c5b410d65bf.getBlockState(arg3_m776efd06fb8ecb00).is(Blocks.BARRIER)
                  && (local4_4_m776efd06fb8ecb00 || local5_7_m776efd06fb8ecb00)) {
                  arg1_m78bb9c5b410d65bf.setBlockAndUpdate(arg3_m776efd06fb8ecb00, Blocks.AIR.defaultBlockState());
               }
            }
         );
   }
}
