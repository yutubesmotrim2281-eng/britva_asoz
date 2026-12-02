package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;

public class MineshaftPieces {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int DEFAULT_SHAFT_WIDTH = 3;
   private static final int DEFAULT_SHAFT_HEIGHT = 3;
   private static final int DEFAULT_SHAFT_LENGTH = 5;
   private static final int MAX_PILLAR_HEIGHT = 20;
   private static final int MAX_CHAIN_HEIGHT = 50;
   private static final int MAX_DEPTH = 8;
   public static final int MAGIC_START_Y = 50;

   static MineshaftPieces.MineShaftPiece generateAndAddPiece(
      StructurePiece arg0_md50cd55834eba50b,
      StructurePieceAccessor arg1_md50cd55834eba50b,
      RandomSource arg2_md50cd55834eba50b,
      int arg3_md50cd55834eba50b,
      int arg4_md50cd55834eba50b,
      int arg5_md50cd55834eba50b,
      Direction arg6_md50cd55834eba50b,
      int arg7_md50cd55834eba50b
   ) {
      if (arg7_md50cd55834eba50b > 8) {
         return null;
      }

      if (Math.abs(arg3_md50cd55834eba50b - arg0_md50cd55834eba50b.getBoundingBox().minX()) <= 80
         && Math.abs(arg5_md50cd55834eba50b - arg0_md50cd55834eba50b.getBoundingBox().minZ()) <= 80) {
         MineshaftStructure.Type local8_2_md50cd55834eba50b = ((MineshaftPieces.MineShaftPiece)arg0_md50cd55834eba50b).type;
         MineshaftPieces.MineShaftPiece local9_3_md50cd55834eba50b = createRandomShaftPiece(
            arg1_md50cd55834eba50b,
            arg2_md50cd55834eba50b,
            arg3_md50cd55834eba50b,
            arg4_md50cd55834eba50b,
            arg5_md50cd55834eba50b,
            arg6_md50cd55834eba50b,
            arg7_md50cd55834eba50b + 1,
            local8_2_md50cd55834eba50b
         );
         if (local9_3_md50cd55834eba50b != null) {
            arg1_md50cd55834eba50b.addPiece(local9_3_md50cd55834eba50b);
            local9_3_md50cd55834eba50b.addChildren(arg0_md50cd55834eba50b, arg1_md50cd55834eba50b, arg2_md50cd55834eba50b);
         }

         return local9_3_md50cd55834eba50b;
      } else {
         return null;
      }
   }

   private static MineshaftPieces.MineShaftPiece createRandomShaftPiece(
      StructurePieceAccessor arg0_m2cf208d3ebcfdb5b,
      RandomSource arg1_m2cf208d3ebcfdb5b,
      int arg2_m2cf208d3ebcfdb5b,
      int arg3_m2cf208d3ebcfdb5b,
      int arg4_m2cf208d3ebcfdb5b,
      @Nullable Direction arg5_m2cf208d3ebcfdb5b,
      int arg6_m2cf208d3ebcfdb5b,
      MineshaftStructure.Type arg7_m2cf208d3ebcfdb5b
   ) {
      int local8_1_m2cf208d3ebcfdb5b = arg1_m2cf208d3ebcfdb5b.nextInt(100);
      if (local8_1_m2cf208d3ebcfdb5b >= 80) {
         BoundingBox local9_2_m2cf208d3ebcfdb5b = MineshaftPieces.MineShaftCrossing.findCrossing(
            arg0_m2cf208d3ebcfdb5b, arg1_m2cf208d3ebcfdb5b, arg2_m2cf208d3ebcfdb5b, arg3_m2cf208d3ebcfdb5b, arg4_m2cf208d3ebcfdb5b, arg5_m2cf208d3ebcfdb5b
         );
         if (local9_2_m2cf208d3ebcfdb5b != null) {
            return new MineshaftPieces.MineShaftCrossing(arg6_m2cf208d3ebcfdb5b, local9_2_m2cf208d3ebcfdb5b, arg5_m2cf208d3ebcfdb5b, arg7_m2cf208d3ebcfdb5b);
         }
      } else if (local8_1_m2cf208d3ebcfdb5b >= 70) {
         BoundingBox local9_5_m2cf208d3ebcfdb5b = MineshaftPieces.MineShaftStairs.findStairs(
            arg0_m2cf208d3ebcfdb5b, arg1_m2cf208d3ebcfdb5b, arg2_m2cf208d3ebcfdb5b, arg3_m2cf208d3ebcfdb5b, arg4_m2cf208d3ebcfdb5b, arg5_m2cf208d3ebcfdb5b
         );
         if (local9_5_m2cf208d3ebcfdb5b != null) {
            return new MineshaftPieces.MineShaftStairs(arg6_m2cf208d3ebcfdb5b, local9_5_m2cf208d3ebcfdb5b, arg5_m2cf208d3ebcfdb5b, arg7_m2cf208d3ebcfdb5b);
         }
      } else {
         BoundingBox local9_8_m2cf208d3ebcfdb5b = MineshaftPieces.MineShaftCorridor.findCorridorSize(
            arg0_m2cf208d3ebcfdb5b, arg1_m2cf208d3ebcfdb5b, arg2_m2cf208d3ebcfdb5b, arg3_m2cf208d3ebcfdb5b, arg4_m2cf208d3ebcfdb5b, arg5_m2cf208d3ebcfdb5b
         );
         if (local9_8_m2cf208d3ebcfdb5b != null) {
            return new MineshaftPieces.MineShaftCorridor(
               arg6_m2cf208d3ebcfdb5b, arg1_m2cf208d3ebcfdb5b, local9_8_m2cf208d3ebcfdb5b, arg5_m2cf208d3ebcfdb5b, arg7_m2cf208d3ebcfdb5b
            );
         }
      }

      return null;
   }

   public static class MineShaftCorridor extends MineshaftPieces.MineShaftPiece {
      private final boolean hasRails;
      private final boolean spiderCorridor;
      private boolean hasPlacedSpider;
      private final int numSections;

      public MineShaftCorridor(CompoundTag arg0_mc4fe0ba555a27308) {
         super(StructurePieceType.MINE_SHAFT_CORRIDOR, arg0_mc4fe0ba555a27308);
         this.hasRails = arg0_mc4fe0ba555a27308.getBoolean("hr");
         this.spiderCorridor = arg0_mc4fe0ba555a27308.getBoolean("sc");
         this.hasPlacedSpider = arg0_mc4fe0ba555a27308.getBoolean("hps");
         this.numSections = arg0_mc4fe0ba555a27308.getInt("Num");
      }

      public MineShaftCorridor(
         int arg0_mf1d360cf8cda0f84,
         RandomSource arg1_mf1d360cf8cda0f84,
         BoundingBox arg2_mf1d360cf8cda0f84,
         Direction arg3_mf1d360cf8cda0f84,
         MineshaftStructure.Type arg4_mf1d360cf8cda0f84
      ) {
         super(StructurePieceType.MINE_SHAFT_CORRIDOR, arg0_mf1d360cf8cda0f84, arg4_mf1d360cf8cda0f84, arg2_mf1d360cf8cda0f84);
         this.setOrientation(arg3_mf1d360cf8cda0f84);
         this.hasRails = arg1_mf1d360cf8cda0f84.nextInt(3) == 0;
         this.spiderCorridor = !this.hasRails && arg1_mf1d360cf8cda0f84.nextInt(23) == 0;
         if (this.getOrientation().getAxis() == Direction.Axis.Z) {
            this.numSections = arg2_mf1d360cf8cda0f84.getZSpan() / 5;
         } else {
            this.numSections = arg2_mf1d360cf8cda0f84.getXSpan() / 5;
         }
      }

      @Nullable
      public static BoundingBox findCorridorSize(
         StructurePieceAccessor arg0_m9a76a7838cb29aa6,
         RandomSource arg1_m9a76a7838cb29aa6,
         int arg2_m9a76a7838cb29aa6,
         int arg3_m9a76a7838cb29aa6,
         int arg4_m9a76a7838cb29aa6,
         Direction arg5_m9a76a7838cb29aa6
      ) {
         for (int local6_1_m9a76a7838cb29aa6 = arg1_m9a76a7838cb29aa6.nextInt(3) + 2; local6_1_m9a76a7838cb29aa6 > 0; local6_1_m9a76a7838cb29aa6--) {
            int local7_2_m9a76a7838cb29aa6 = local6_1_m9a76a7838cb29aa6 * 5;

            BoundingBox local8_8_m9a76a7838cb29aa6 = switch (arg5_m9a76a7838cb29aa6) {
               case SOUTH -> new BoundingBox(0, 0, 0, 2, 2, local7_2_m9a76a7838cb29aa6 - 1);
               case WEST -> new BoundingBox(-(local7_2_m9a76a7838cb29aa6 - 1), 0, 0, 0, 2, 2);
               case EAST -> new BoundingBox(0, 0, 0, local7_2_m9a76a7838cb29aa6 - 1, 2, 2);
               default -> new BoundingBox(0, 0, -(local7_2_m9a76a7838cb29aa6 - 1), 2, 2, 0);
            };
            local8_8_m9a76a7838cb29aa6.move(arg2_m9a76a7838cb29aa6, arg3_m9a76a7838cb29aa6, arg4_m9a76a7838cb29aa6);
            if (arg0_m9a76a7838cb29aa6.findCollisionPiece(local8_8_m9a76a7838cb29aa6) == null) {
               return local8_8_m9a76a7838cb29aa6;
            }
         }

         return null;
      }

      private static void fillColumnBetween(
         WorldGenLevel arg0_me4a720bc4866f336,
         BlockState arg1_me4a720bc4866f336,
         BlockPos.MutableBlockPos arg2_me4a720bc4866f336,
         int arg3_me4a720bc4866f336,
         int arg4_me4a720bc4866f336
      ) {
         for (int local5_1_me4a720bc4866f336 = arg3_me4a720bc4866f336; local5_1_me4a720bc4866f336 < arg4_me4a720bc4866f336; local5_1_me4a720bc4866f336++) {
            arg0_me4a720bc4866f336.setBlock(arg2_me4a720bc4866f336.setY(local5_1_me4a720bc4866f336), arg1_me4a720bc4866f336, 2);
         }
      }

      private void maybePlaceCobWeb(
         WorldGenLevel arg0_md8ed9cda2347498f,
         BoundingBox arg1_md8ed9cda2347498f,
         RandomSource arg2_md8ed9cda2347498f,
         float arg3_md8ed9cda2347498f,
         int arg4_md8ed9cda2347498f,
         int arg5_md8ed9cda2347498f,
         int arg6_md8ed9cda2347498f
      ) {
         if (this.isInterior(arg0_md8ed9cda2347498f, arg4_md8ed9cda2347498f, arg5_md8ed9cda2347498f, arg6_md8ed9cda2347498f, arg1_md8ed9cda2347498f)
            && arg2_md8ed9cda2347498f.nextFloat() < arg3_md8ed9cda2347498f
            && this.hasSturdyNeighbours(
               arg0_md8ed9cda2347498f, arg1_md8ed9cda2347498f, arg4_md8ed9cda2347498f, arg5_md8ed9cda2347498f, arg6_md8ed9cda2347498f, 2
            )) {
            this.placeBlock(
               arg0_md8ed9cda2347498f,
               Blocks.COBWEB.defaultBlockState(),
               arg4_md8ed9cda2347498f,
               arg5_md8ed9cda2347498f,
               arg6_md8ed9cda2347498f,
               arg1_md8ed9cda2347498f
            );
         }
      }

      private boolean canHangChainBelow(LevelReader arg0_mc00ec7ade569a4c0, BlockPos arg1_mc00ec7ade569a4c0, BlockState arg2_mc00ec7ade569a4c0) {
         return Block.canSupportCenter(arg0_mc00ec7ade569a4c0, arg1_mc00ec7ade569a4c0, Direction.DOWN)
            && !(arg2_mc00ec7ade569a4c0.getBlock() instanceof FallingBlock);
      }

      private void placeDoubleLowerOrUpperSupport(
         WorldGenLevel arg0_m1f02a4ba9010a6c9,
         BoundingBox arg1_m1f02a4ba9010a6c9,
         int arg2_m1f02a4ba9010a6c9,
         int arg3_m1f02a4ba9010a6c9,
         int arg4_m1f02a4ba9010a6c9
      ) {
         BlockState local6_1_m1f02a4ba9010a6c9 = this.type.getWoodState();
         BlockState local7_2_m1f02a4ba9010a6c9 = this.type.getPlanksState();
         if (this.getBlock(arg0_m1f02a4ba9010a6c9, arg2_m1f02a4ba9010a6c9, arg3_m1f02a4ba9010a6c9, arg4_m1f02a4ba9010a6c9, arg1_m1f02a4ba9010a6c9)
            .is(local7_2_m1f02a4ba9010a6c9.getBlock())) {
            this.fillPillarDownOrChainUp(
               arg0_m1f02a4ba9010a6c9,
               local6_1_m1f02a4ba9010a6c9,
               arg2_m1f02a4ba9010a6c9,
               arg3_m1f02a4ba9010a6c9,
               arg4_m1f02a4ba9010a6c9,
               arg1_m1f02a4ba9010a6c9
            );
         }

         if (this.getBlock(arg0_m1f02a4ba9010a6c9, arg2_m1f02a4ba9010a6c9 + 2, arg3_m1f02a4ba9010a6c9, arg4_m1f02a4ba9010a6c9, arg1_m1f02a4ba9010a6c9)
            .is(local7_2_m1f02a4ba9010a6c9.getBlock())) {
            this.fillPillarDownOrChainUp(
               arg0_m1f02a4ba9010a6c9,
               local6_1_m1f02a4ba9010a6c9,
               arg2_m1f02a4ba9010a6c9 + 2,
               arg3_m1f02a4ba9010a6c9,
               arg4_m1f02a4ba9010a6c9,
               arg1_m1f02a4ba9010a6c9
            );
         }
      }

      private void placeSupport(
         WorldGenLevel arg0_m2bbff8367b718924,
         BoundingBox arg1_m2bbff8367b718924,
         int arg2_m2bbff8367b718924,
         int arg3_m2bbff8367b718924,
         int arg4_m2bbff8367b718924,
         int arg5_m2bbff8367b718924,
         int arg6_m2bbff8367b718924,
         RandomSource arg7_m2bbff8367b718924
      ) {
         if (this.isSupportingBox(
            arg0_m2bbff8367b718924, arg1_m2bbff8367b718924, arg2_m2bbff8367b718924, arg6_m2bbff8367b718924, arg5_m2bbff8367b718924, arg4_m2bbff8367b718924
         )) {
            BlockState local9_1_m2bbff8367b718924 = this.type.getPlanksState();
            BlockState local10_2_m2bbff8367b718924 = this.type.getFenceState();
            this.generateBox(
               arg0_m2bbff8367b718924,
               arg1_m2bbff8367b718924,
               arg2_m2bbff8367b718924,
               arg3_m2bbff8367b718924,
               arg4_m2bbff8367b718924,
               arg2_m2bbff8367b718924,
               arg5_m2bbff8367b718924 - 1,
               arg4_m2bbff8367b718924,
               local10_2_m2bbff8367b718924.setValue(FenceBlock.WEST, true),
               CAVE_AIR,
               false
            );
            this.generateBox(
               arg0_m2bbff8367b718924,
               arg1_m2bbff8367b718924,
               arg6_m2bbff8367b718924,
               arg3_m2bbff8367b718924,
               arg4_m2bbff8367b718924,
               arg6_m2bbff8367b718924,
               arg5_m2bbff8367b718924 - 1,
               arg4_m2bbff8367b718924,
               local10_2_m2bbff8367b718924.setValue(FenceBlock.EAST, true),
               CAVE_AIR,
               false
            );
            if (arg7_m2bbff8367b718924.nextInt(4) == 0) {
               this.generateBox(
                  arg0_m2bbff8367b718924,
                  arg1_m2bbff8367b718924,
                  arg2_m2bbff8367b718924,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924,
                  arg2_m2bbff8367b718924,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924,
                  local9_1_m2bbff8367b718924,
                  CAVE_AIR,
                  false
               );
               this.generateBox(
                  arg0_m2bbff8367b718924,
                  arg1_m2bbff8367b718924,
                  arg6_m2bbff8367b718924,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924,
                  arg6_m2bbff8367b718924,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924,
                  local9_1_m2bbff8367b718924,
                  CAVE_AIR,
                  false
               );
            } else {
               this.generateBox(
                  arg0_m2bbff8367b718924,
                  arg1_m2bbff8367b718924,
                  arg2_m2bbff8367b718924,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924,
                  arg6_m2bbff8367b718924,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924,
                  local9_1_m2bbff8367b718924,
                  CAVE_AIR,
                  false
               );
               this.maybeGenerateBlock(
                  arg0_m2bbff8367b718924,
                  arg1_m2bbff8367b718924,
                  arg7_m2bbff8367b718924,
                  0.05F,
                  arg2_m2bbff8367b718924 + 1,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924 - 1,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH)
               );
               this.maybeGenerateBlock(
                  arg0_m2bbff8367b718924,
                  arg1_m2bbff8367b718924,
                  arg7_m2bbff8367b718924,
                  0.05F,
                  arg2_m2bbff8367b718924 + 1,
                  arg5_m2bbff8367b718924,
                  arg4_m2bbff8367b718924 + 1,
                  Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH)
               );
            }
         }
      }

      protected void fillPillarDownOrChainUp(
         WorldGenLevel arg0_m4e1fbcacda0ace79,
         BlockState arg1_m4e1fbcacda0ace79,
         int arg2_m4e1fbcacda0ace79,
         int arg3_m4e1fbcacda0ace79,
         int arg4_m4e1fbcacda0ace79,
         BoundingBox arg5_m4e1fbcacda0ace79
      ) {
         BlockPos.MutableBlockPos local7_1_m4e1fbcacda0ace79 = this.getWorldPos(arg2_m4e1fbcacda0ace79, arg3_m4e1fbcacda0ace79, arg4_m4e1fbcacda0ace79);
         if (arg5_m4e1fbcacda0ace79.isInside(local7_1_m4e1fbcacda0ace79)) {
            int local8_2_m4e1fbcacda0ace79 = local7_1_m4e1fbcacda0ace79.getY();
            int local9_3_m4e1fbcacda0ace79 = 1;
            boolean local10_4_m4e1fbcacda0ace79 = true;

            for (boolean local11_5_m4e1fbcacda0ace79 = true; local10_4_m4e1fbcacda0ace79 || local11_5_m4e1fbcacda0ace79; local9_3_m4e1fbcacda0ace79++) {
               if (local10_4_m4e1fbcacda0ace79) {
                  local7_1_m4e1fbcacda0ace79.setY(local8_2_m4e1fbcacda0ace79 - local9_3_m4e1fbcacda0ace79);
                  BlockState local12_7_m4e1fbcacda0ace79 = arg0_m4e1fbcacda0ace79.getBlockState(local7_1_m4e1fbcacda0ace79);
                  boolean local13_10_m4e1fbcacda0ace79 = this.isReplaceableByStructures(local12_7_m4e1fbcacda0ace79)
                     && !local12_7_m4e1fbcacda0ace79.is(Blocks.LAVA);
                  if (!local13_10_m4e1fbcacda0ace79
                     && this.canPlaceColumnOnTopOf(arg0_m4e1fbcacda0ace79, local7_1_m4e1fbcacda0ace79, local12_7_m4e1fbcacda0ace79)) {
                     fillColumnBetween(
                        arg0_m4e1fbcacda0ace79,
                        arg1_m4e1fbcacda0ace79,
                        local7_1_m4e1fbcacda0ace79,
                        local8_2_m4e1fbcacda0ace79 - local9_3_m4e1fbcacda0ace79 + 1,
                        local8_2_m4e1fbcacda0ace79
                     );
                     return;
                  }

                  local10_4_m4e1fbcacda0ace79 = local9_3_m4e1fbcacda0ace79 <= 20
                     && local13_10_m4e1fbcacda0ace79
                     && local7_1_m4e1fbcacda0ace79.getY() > arg0_m4e1fbcacda0ace79.getMinY() + 1;
               }

               if (local11_5_m4e1fbcacda0ace79) {
                  local7_1_m4e1fbcacda0ace79.setY(local8_2_m4e1fbcacda0ace79 + local9_3_m4e1fbcacda0ace79);
                  BlockState local12_15_m4e1fbcacda0ace79 = arg0_m4e1fbcacda0ace79.getBlockState(local7_1_m4e1fbcacda0ace79);
                  boolean local13_16_m4e1fbcacda0ace79 = this.isReplaceableByStructures(local12_15_m4e1fbcacda0ace79);
                  if (!local13_16_m4e1fbcacda0ace79 && this.canHangChainBelow(arg0_m4e1fbcacda0ace79, local7_1_m4e1fbcacda0ace79, local12_15_m4e1fbcacda0ace79)
                     )
                   {
                     arg0_m4e1fbcacda0ace79.setBlock(local7_1_m4e1fbcacda0ace79.setY(local8_2_m4e1fbcacda0ace79 + 1), this.type.getFenceState(), 2);
                     fillColumnBetween(
                        arg0_m4e1fbcacda0ace79,
                        Blocks.CHAIN.defaultBlockState(),
                        local7_1_m4e1fbcacda0ace79,
                        local8_2_m4e1fbcacda0ace79 + 2,
                        local8_2_m4e1fbcacda0ace79 + local9_3_m4e1fbcacda0ace79
                     );
                     return;
                  }

                  local11_5_m4e1fbcacda0ace79 = local9_3_m4e1fbcacda0ace79 <= 50
                     && local13_16_m4e1fbcacda0ace79
                     && local7_1_m4e1fbcacda0ace79.getY() < arg0_m4e1fbcacda0ace79.getMaxY();
               }
            }
         }
      }

      private boolean canPlaceColumnOnTopOf(LevelReader arg0_m3ee33adcdb81ce2c, BlockPos arg1_m3ee33adcdb81ce2c, BlockState arg2_m3ee33adcdb81ce2c) {
         return arg2_m3ee33adcdb81ce2c.isFaceSturdy(arg0_m3ee33adcdb81ce2c, arg1_m3ee33adcdb81ce2c, Direction.UP);
      }

      @Override
      protected boolean createChest(
         WorldGenLevel arg0_mad481fbd1083c4a5,
         BoundingBox arg1_mad481fbd1083c4a5,
         RandomSource arg2_mad481fbd1083c4a5,
         int arg3_mad481fbd1083c4a5,
         int arg4_mad481fbd1083c4a5,
         int arg5_mad481fbd1083c4a5,
         ResourceKey<LootTable> arg6_mad481fbd1083c4a5
      ) {
         BlockPos local8_1_mad481fbd1083c4a5 = this.getWorldPos(arg3_mad481fbd1083c4a5, arg4_mad481fbd1083c4a5, arg5_mad481fbd1083c4a5);
         if (arg1_mad481fbd1083c4a5.isInside(local8_1_mad481fbd1083c4a5)
            && arg0_mad481fbd1083c4a5.getBlockState(local8_1_mad481fbd1083c4a5).isAir()
            && !arg0_mad481fbd1083c4a5.getBlockState(local8_1_mad481fbd1083c4a5.below()).isAir()) {
            BlockState local9_4_mad481fbd1083c4a5 = Blocks.RAIL
               .defaultBlockState()
               .setValue(RailBlock.SHAPE, arg2_mad481fbd1083c4a5.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
            this.placeBlock(
               arg0_mad481fbd1083c4a5,
               local9_4_mad481fbd1083c4a5,
               arg3_mad481fbd1083c4a5,
               arg4_mad481fbd1083c4a5,
               arg5_mad481fbd1083c4a5,
               arg1_mad481fbd1083c4a5
            );
            MinecartChest local10_5_mad481fbd1083c4a5 = EntityType.CHEST_MINECART.create(arg0_mad481fbd1083c4a5.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
            if (local10_5_mad481fbd1083c4a5 != null) {
               local10_5_mad481fbd1083c4a5.setInitialPos(
                  local8_1_mad481fbd1083c4a5.getX() + 0.5, local8_1_mad481fbd1083c4a5.getY() + 0.5, local8_1_mad481fbd1083c4a5.getZ() + 0.5
               );
               local10_5_mad481fbd1083c4a5.setLootTable(arg6_mad481fbd1083c4a5, arg2_mad481fbd1083c4a5.nextLong());
               arg0_mad481fbd1083c4a5.addFreshEntity(local10_5_mad481fbd1083c4a5);
            }

            return true;
         } else {
            return false;
         }
      }

      private boolean hasSturdyNeighbours(
         WorldGenLevel arg0_m217ff1483b266859,
         BoundingBox arg1_m217ff1483b266859,
         int arg2_m217ff1483b266859,
         int arg3_m217ff1483b266859,
         int arg4_m217ff1483b266859,
         int arg5_m217ff1483b266859
      ) {
         BlockPos.MutableBlockPos local7_1_m217ff1483b266859 = this.getWorldPos(arg2_m217ff1483b266859, arg3_m217ff1483b266859, arg4_m217ff1483b266859);
         int local8_2_m217ff1483b266859 = 0;

         for (Direction local12_4_m217ff1483b266859 : Direction.values()) {
            local7_1_m217ff1483b266859.move(local12_4_m217ff1483b266859);
            if (arg1_m217ff1483b266859.isInside(local7_1_m217ff1483b266859)
               && arg0_m217ff1483b266859.getBlockState(local7_1_m217ff1483b266859)
                  .isFaceSturdy(arg0_m217ff1483b266859, local7_1_m217ff1483b266859, local12_4_m217ff1483b266859.getOpposite())) {
               if (++local8_2_m217ff1483b266859 >= arg5_m217ff1483b266859) {
                  return true;
               }
            }

            local7_1_m217ff1483b266859.move(local12_4_m217ff1483b266859.getOpposite());
         }

         return false;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m5b3dbf59cb163a36, CompoundTag arg1_m5b3dbf59cb163a36) {
         super.addAdditionalSaveData(arg0_m5b3dbf59cb163a36, arg1_m5b3dbf59cb163a36);
         arg1_m5b3dbf59cb163a36.putBoolean("hr", this.hasRails);
         arg1_m5b3dbf59cb163a36.putBoolean("sc", this.spiderCorridor);
         arg1_m5b3dbf59cb163a36.putBoolean("hps", this.hasPlacedSpider);
         arg1_m5b3dbf59cb163a36.putInt("Num", this.numSections);
      }

      @Override
      protected void fillColumnDown(
         WorldGenLevel arg0_mcad26400bc7c6be7,
         BlockState arg1_mcad26400bc7c6be7,
         int arg2_mcad26400bc7c6be7,
         int arg3_mcad26400bc7c6be7,
         int arg4_mcad26400bc7c6be7,
         BoundingBox arg5_mcad26400bc7c6be7
      ) {
         BlockPos.MutableBlockPos local7_1_mcad26400bc7c6be7 = this.getWorldPos(arg2_mcad26400bc7c6be7, arg3_mcad26400bc7c6be7, arg4_mcad26400bc7c6be7);
         if (arg5_mcad26400bc7c6be7.isInside(local7_1_mcad26400bc7c6be7)) {
            int local8_2_mcad26400bc7c6be7 = local7_1_mcad26400bc7c6be7.getY();

            while (
               this.isReplaceableByStructures(arg0_mcad26400bc7c6be7.getBlockState(local7_1_mcad26400bc7c6be7))
                  && local7_1_mcad26400bc7c6be7.getY() > arg0_mcad26400bc7c6be7.getMinY() + 1
            ) {
               local7_1_mcad26400bc7c6be7.move(Direction.DOWN);
            }

            if (this.canPlaceColumnOnTopOf(arg0_mcad26400bc7c6be7, local7_1_mcad26400bc7c6be7, arg0_mcad26400bc7c6be7.getBlockState(local7_1_mcad26400bc7c6be7))
               )
             {
               while (local7_1_mcad26400bc7c6be7.getY() < local8_2_mcad26400bc7c6be7) {
                  local7_1_mcad26400bc7c6be7.move(Direction.UP);
                  arg0_mcad26400bc7c6be7.setBlock(local7_1_mcad26400bc7c6be7, arg1_mcad26400bc7c6be7, 2);
               }
            }
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_m469828f7a09c0b23, StructurePieceAccessor arg1_m469828f7a09c0b23, RandomSource arg2_m469828f7a09c0b23) {
         int local4_1_m469828f7a09c0b23 = this.getGenDepth();
         int local5_2_m469828f7a09c0b23 = arg2_m469828f7a09c0b23.nextInt(4);
         Direction local6_3_m469828f7a09c0b23 = this.getOrientation();
         if (local6_3_m469828f7a09c0b23 != null) {
            switch (local6_3_m469828f7a09c0b23) {
               case SOUTH:
                  if (local5_2_m469828f7a09c0b23 <= 1) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX(),
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.maxZ() + 1,
                        local6_3_m469828f7a09c0b23,
                        local4_1_m469828f7a09c0b23
                     );
                  } else if (local5_2_m469828f7a09c0b23 == 2) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX() - 1,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.maxZ() - 3,
                        Direction.WEST,
                        local4_1_m469828f7a09c0b23
                     );
                  } else {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.maxX() + 1,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.maxZ() - 3,
                        Direction.EAST,
                        local4_1_m469828f7a09c0b23
                     );
                  }
                  break;
               case WEST:
                  if (local5_2_m469828f7a09c0b23 <= 1) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX() - 1,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ(),
                        local6_3_m469828f7a09c0b23,
                        local4_1_m469828f7a09c0b23
                     );
                  } else if (local5_2_m469828f7a09c0b23 == 2) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX(),
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ() - 1,
                        Direction.NORTH,
                        local4_1_m469828f7a09c0b23
                     );
                  } else {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX(),
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.maxZ() + 1,
                        Direction.SOUTH,
                        local4_1_m469828f7a09c0b23
                     );
                  }
                  break;
               case EAST:
                  if (local5_2_m469828f7a09c0b23 <= 1) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.maxX() + 1,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ(),
                        local6_3_m469828f7a09c0b23,
                        local4_1_m469828f7a09c0b23
                     );
                  } else if (local5_2_m469828f7a09c0b23 == 2) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.maxX() - 3,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ() - 1,
                        Direction.NORTH,
                        local4_1_m469828f7a09c0b23
                     );
                  } else {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.maxX() - 3,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.maxZ() + 1,
                        Direction.SOUTH,
                        local4_1_m469828f7a09c0b23
                     );
                  }
                  break;
               case NORTH:
               default:
                  if (local5_2_m469828f7a09c0b23 <= 1) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX(),
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ() - 1,
                        local6_3_m469828f7a09c0b23,
                        local4_1_m469828f7a09c0b23
                     );
                  } else if (local5_2_m469828f7a09c0b23 == 2) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX() - 1,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ(),
                        Direction.WEST,
                        local4_1_m469828f7a09c0b23
                     );
                  } else {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.maxX() + 1,
                        this.boundingBox.minY() - 1 + arg2_m469828f7a09c0b23.nextInt(3),
                        this.boundingBox.minZ(),
                        Direction.EAST,
                        local4_1_m469828f7a09c0b23
                     );
                  }
            }
         }

         if (local4_1_m469828f7a09c0b23 < 8) {
            if (local6_3_m469828f7a09c0b23 != Direction.NORTH && local6_3_m469828f7a09c0b23 != Direction.SOUTH) {
               for (int local7_17_m469828f7a09c0b23 = this.boundingBox.minX() + 3;
                  local7_17_m469828f7a09c0b23 + 3 <= this.boundingBox.maxX();
                  local7_17_m469828f7a09c0b23 += 5
               ) {
                  int local8_18_m469828f7a09c0b23 = arg2_m469828f7a09c0b23.nextInt(5);
                  if (local8_18_m469828f7a09c0b23 == 0) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        local7_17_m469828f7a09c0b23,
                        this.boundingBox.minY(),
                        this.boundingBox.minZ() - 1,
                        Direction.NORTH,
                        local4_1_m469828f7a09c0b23 + 1
                     );
                  } else if (local8_18_m469828f7a09c0b23 == 1) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        local7_17_m469828f7a09c0b23,
                        this.boundingBox.minY(),
                        this.boundingBox.maxZ() + 1,
                        Direction.SOUTH,
                        local4_1_m469828f7a09c0b23 + 1
                     );
                  }
               }
            } else {
               for (int local7_23_m469828f7a09c0b23 = this.boundingBox.minZ() + 3;
                  local7_23_m469828f7a09c0b23 + 3 <= this.boundingBox.maxZ();
                  local7_23_m469828f7a09c0b23 += 5
               ) {
                  int local8_24_m469828f7a09c0b23 = arg2_m469828f7a09c0b23.nextInt(5);
                  if (local8_24_m469828f7a09c0b23 == 0) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.minX() - 1,
                        this.boundingBox.minY(),
                        local7_23_m469828f7a09c0b23,
                        Direction.WEST,
                        local4_1_m469828f7a09c0b23 + 1
                     );
                  } else if (local8_24_m469828f7a09c0b23 == 1) {
                     MineshaftPieces.generateAndAddPiece(
                        arg0_m469828f7a09c0b23,
                        arg1_m469828f7a09c0b23,
                        arg2_m469828f7a09c0b23,
                        this.boundingBox.maxX() + 1,
                        this.boundingBox.minY(),
                        local7_23_m469828f7a09c0b23,
                        Direction.EAST,
                        local4_1_m469828f7a09c0b23 + 1
                     );
                  }
               }
            }
         }
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m282d58d03a5a2daf,
         StructureManager arg1_m282d58d03a5a2daf,
         ChunkGenerator arg2_m282d58d03a5a2daf,
         RandomSource arg3_m282d58d03a5a2daf,
         BoundingBox arg4_m282d58d03a5a2daf,
         ChunkPos arg5_m282d58d03a5a2daf,
         BlockPos arg6_m282d58d03a5a2daf
      ) {
         if (!this.isInInvalidLocation(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf)) {
            int local8_1_m282d58d03a5a2daf = 0;
            int local9_2_m282d58d03a5a2daf = 2;
            int local10_3_m282d58d03a5a2daf = 0;
            int local11_4_m282d58d03a5a2daf = 2;
            int local12_5_m282d58d03a5a2daf = this.numSections * 5 - 1;
            BlockState local13_6_m282d58d03a5a2daf = this.type.getPlanksState();
            this.generateBox(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, 0, 0, 0, 2, 1, local12_5_m282d58d03a5a2daf, CAVE_AIR, CAVE_AIR, false);
            this.generateMaybeBox(
               arg0_m282d58d03a5a2daf,
               arg4_m282d58d03a5a2daf,
               arg3_m282d58d03a5a2daf,
               0.8F,
               0,
               2,
               0,
               2,
               2,
               local12_5_m282d58d03a5a2daf,
               CAVE_AIR,
               CAVE_AIR,
               false,
               false
            );
            if (this.spiderCorridor) {
               this.generateMaybeBox(
                  arg0_m282d58d03a5a2daf,
                  arg4_m282d58d03a5a2daf,
                  arg3_m282d58d03a5a2daf,
                  0.6F,
                  0,
                  0,
                  0,
                  2,
                  1,
                  local12_5_m282d58d03a5a2daf,
                  Blocks.COBWEB.defaultBlockState(),
                  CAVE_AIR,
                  false,
                  true
               );
            }

            for (int local14_8_m282d58d03a5a2daf = 0; local14_8_m282d58d03a5a2daf < this.numSections; local14_8_m282d58d03a5a2daf++) {
               int local15_9_m282d58d03a5a2daf = 2 + local14_8_m282d58d03a5a2daf * 5;
               this.placeSupport(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, 0, 0, local15_9_m282d58d03a5a2daf, 2, 2, arg3_m282d58d03a5a2daf);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.1F, 0, 2, local15_9_m282d58d03a5a2daf - 1);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.1F, 2, 2, local15_9_m282d58d03a5a2daf - 1);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.1F, 0, 2, local15_9_m282d58d03a5a2daf + 1);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.1F, 2, 2, local15_9_m282d58d03a5a2daf + 1);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.05F, 0, 2, local15_9_m282d58d03a5a2daf - 2);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.05F, 2, 2, local15_9_m282d58d03a5a2daf - 2);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.05F, 0, 2, local15_9_m282d58d03a5a2daf + 2);
               this.maybePlaceCobWeb(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, arg3_m282d58d03a5a2daf, 0.05F, 2, 2, local15_9_m282d58d03a5a2daf + 2);
               if (arg3_m282d58d03a5a2daf.nextInt(100) == 0) {
                  this.createChest(
                     arg0_m282d58d03a5a2daf,
                     arg4_m282d58d03a5a2daf,
                     arg3_m282d58d03a5a2daf,
                     2,
                     0,
                     local15_9_m282d58d03a5a2daf - 1,
                     BuiltInLootTables.ABANDONED_MINESHAFT
                  );
               }

               if (arg3_m282d58d03a5a2daf.nextInt(100) == 0) {
                  this.createChest(
                     arg0_m282d58d03a5a2daf,
                     arg4_m282d58d03a5a2daf,
                     arg3_m282d58d03a5a2daf,
                     0,
                     0,
                     local15_9_m282d58d03a5a2daf + 1,
                     BuiltInLootTables.ABANDONED_MINESHAFT
                  );
               }

               if (this.spiderCorridor && !this.hasPlacedSpider) {
                  int local16_12_m282d58d03a5a2daf = 1;
                  int local17_13_m282d58d03a5a2daf = local15_9_m282d58d03a5a2daf - 1 + arg3_m282d58d03a5a2daf.nextInt(3);
                  BlockPos local18_14_m282d58d03a5a2daf = this.getWorldPos(1, 0, local17_13_m282d58d03a5a2daf);
                  if (arg4_m282d58d03a5a2daf.isInside(local18_14_m282d58d03a5a2daf)
                     && this.isInterior(arg0_m282d58d03a5a2daf, 1, 0, local17_13_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf)) {
                     this.hasPlacedSpider = true;
                     arg0_m282d58d03a5a2daf.setBlock(local18_14_m282d58d03a5a2daf, Blocks.SPAWNER.defaultBlockState(), 2);
                     if (arg0_m282d58d03a5a2daf.getBlockEntity(local18_14_m282d58d03a5a2daf) instanceof SpawnerBlockEntity local19_15_m282d58d03a5a2daf) {
                        local19_15_m282d58d03a5a2daf.setEntityId(EntityType.CAVE_SPIDER, arg3_m282d58d03a5a2daf);
                     }
                  }
               }
            }

            for (int local14_18_m282d58d03a5a2daf = 0; local14_18_m282d58d03a5a2daf <= 2; local14_18_m282d58d03a5a2daf++) {
               for (int local15_19_m282d58d03a5a2daf = 0; local15_19_m282d58d03a5a2daf <= local12_5_m282d58d03a5a2daf; local15_19_m282d58d03a5a2daf++) {
                  this.setPlanksBlock(
                     arg0_m282d58d03a5a2daf,
                     arg4_m282d58d03a5a2daf,
                     local13_6_m282d58d03a5a2daf,
                     local14_18_m282d58d03a5a2daf,
                     -1,
                     local15_19_m282d58d03a5a2daf
                  );
               }
            }

            int local14_22_m282d58d03a5a2daf = 2;
            this.placeDoubleLowerOrUpperSupport(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, 0, -1, 2);
            if (this.numSections > 1) {
               int local15_23_m282d58d03a5a2daf = local12_5_m282d58d03a5a2daf - 2;
               this.placeDoubleLowerOrUpperSupport(arg0_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf, 0, -1, local15_23_m282d58d03a5a2daf);
            }

            if (this.hasRails) {
               BlockState local15_25_m282d58d03a5a2daf = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);

               for (int local16_26_m282d58d03a5a2daf = 0; local16_26_m282d58d03a5a2daf <= local12_5_m282d58d03a5a2daf; local16_26_m282d58d03a5a2daf++) {
                  BlockState local17_27_m282d58d03a5a2daf = this.getBlock(arg0_m282d58d03a5a2daf, 1, -1, local16_26_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf);
                  if (!local17_27_m282d58d03a5a2daf.isAir() && local17_27_m282d58d03a5a2daf.isSolidRender()) {
                     float local18_30_m282d58d03a5a2daf = this.isInterior(arg0_m282d58d03a5a2daf, 1, 0, local16_26_m282d58d03a5a2daf, arg4_m282d58d03a5a2daf)
                        ? 0.7F
                        : 0.9F;
                     this.maybeGenerateBlock(
                        arg0_m282d58d03a5a2daf,
                        arg4_m282d58d03a5a2daf,
                        arg3_m282d58d03a5a2daf,
                        local18_30_m282d58d03a5a2daf,
                        1,
                        0,
                        local16_26_m282d58d03a5a2daf,
                        local15_25_m282d58d03a5a2daf
                     );
                  }
               }
            }
         }
      }
   }

   public static class MineShaftCrossing extends MineshaftPieces.MineShaftPiece {
      private final Direction direction;
      private final boolean isTwoFloored;

      private void placeSupportPillar(
         WorldGenLevel arg0_md62fab4148ce3451,
         BoundingBox arg1_md62fab4148ce3451,
         int arg2_md62fab4148ce3451,
         int arg3_md62fab4148ce3451,
         int arg4_md62fab4148ce3451,
         int arg5_md62fab4148ce3451
      ) {
         if (!this.getBlock(arg0_md62fab4148ce3451, arg2_md62fab4148ce3451, arg5_md62fab4148ce3451 + 1, arg4_md62fab4148ce3451, arg1_md62fab4148ce3451).isAir()
            )
          {
            this.generateBox(
               arg0_md62fab4148ce3451,
               arg1_md62fab4148ce3451,
               arg2_md62fab4148ce3451,
               arg3_md62fab4148ce3451,
               arg4_md62fab4148ce3451,
               arg2_md62fab4148ce3451,
               arg5_md62fab4148ce3451,
               arg4_md62fab4148ce3451,
               this.type.getPlanksState(),
               CAVE_AIR,
               false
            );
         }
      }

      @Nullable
      public static BoundingBox findCrossing(
         StructurePieceAccessor arg0_mec1975f1e328515d,
         RandomSource arg1_mec1975f1e328515d,
         int arg2_mec1975f1e328515d,
         int arg3_mec1975f1e328515d,
         int arg4_mec1975f1e328515d,
         Direction arg5_mec1975f1e328515d
      ) {
         int local6_1_mec1975f1e328515d;
         if (arg1_mec1975f1e328515d.nextInt(4) == 0) {
            local6_1_mec1975f1e328515d = 6;
         } else {
            local6_1_mec1975f1e328515d = 2;
         }
         BoundingBox local7_9_mec1975f1e328515d = switch (arg5_mec1975f1e328515d) {
            case SOUTH -> new BoundingBox(-1, 0, 0, 3, local6_1_mec1975f1e328515d, 4);
            case WEST -> new BoundingBox(-4, 0, -1, 0, local6_1_mec1975f1e328515d, 3);
            case EAST -> new BoundingBox(0, 0, -1, 4, local6_1_mec1975f1e328515d, 3);
            default -> new BoundingBox(-1, 0, -4, 3, local6_1_mec1975f1e328515d, 0);
         };
         local7_9_mec1975f1e328515d.move(arg2_mec1975f1e328515d, arg3_mec1975f1e328515d, arg4_mec1975f1e328515d);
         return arg0_mec1975f1e328515d.findCollisionPiece(local7_9_mec1975f1e328515d) != null ? null : local7_9_mec1975f1e328515d;
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m948af08eb44e1c64,
         StructureManager arg1_m948af08eb44e1c64,
         ChunkGenerator arg2_m948af08eb44e1c64,
         RandomSource arg3_m948af08eb44e1c64,
         BoundingBox arg4_m948af08eb44e1c64,
         ChunkPos arg5_m948af08eb44e1c64,
         BlockPos arg6_m948af08eb44e1c64
      ) {
         if (!this.isInInvalidLocation(arg0_m948af08eb44e1c64, arg4_m948af08eb44e1c64)) {
            BlockState local8_1_m948af08eb44e1c64 = this.type.getPlanksState();
            if (this.isTwoFloored) {
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ(),
                  this.boundingBox.maxX() - 1,
                  this.boundingBox.minY() + 3 - 1,
                  this.boundingBox.maxZ(),
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX(),
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  this.boundingBox.maxX(),
                  this.boundingBox.minY() + 3 - 1,
                  this.boundingBox.maxZ() - 1,
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.maxY() - 2,
                  this.boundingBox.minZ(),
                  this.boundingBox.maxX() - 1,
                  this.boundingBox.maxY(),
                  this.boundingBox.maxZ(),
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX(),
                  this.boundingBox.maxY() - 2,
                  this.boundingBox.minZ() + 1,
                  this.boundingBox.maxX(),
                  this.boundingBox.maxY(),
                  this.boundingBox.maxZ() - 1,
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY() + 3,
                  this.boundingBox.minZ() + 1,
                  this.boundingBox.maxX() - 1,
                  this.boundingBox.minY() + 3,
                  this.boundingBox.maxZ() - 1,
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
            } else {
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ(),
                  this.boundingBox.maxX() - 1,
                  this.boundingBox.maxY(),
                  this.boundingBox.maxZ(),
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
               this.generateBox(
                  arg0_m948af08eb44e1c64,
                  arg4_m948af08eb44e1c64,
                  this.boundingBox.minX(),
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  this.boundingBox.maxX(),
                  this.boundingBox.maxY(),
                  this.boundingBox.maxZ() - 1,
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
            }

            this.placeSupportPillar(
               arg0_m948af08eb44e1c64,
               arg4_m948af08eb44e1c64,
               this.boundingBox.minX() + 1,
               this.boundingBox.minY(),
               this.boundingBox.minZ() + 1,
               this.boundingBox.maxY()
            );
            this.placeSupportPillar(
               arg0_m948af08eb44e1c64,
               arg4_m948af08eb44e1c64,
               this.boundingBox.minX() + 1,
               this.boundingBox.minY(),
               this.boundingBox.maxZ() - 1,
               this.boundingBox.maxY()
            );
            this.placeSupportPillar(
               arg0_m948af08eb44e1c64,
               arg4_m948af08eb44e1c64,
               this.boundingBox.maxX() - 1,
               this.boundingBox.minY(),
               this.boundingBox.minZ() + 1,
               this.boundingBox.maxY()
            );
            this.placeSupportPillar(
               arg0_m948af08eb44e1c64,
               arg4_m948af08eb44e1c64,
               this.boundingBox.maxX() - 1,
               this.boundingBox.minY(),
               this.boundingBox.maxZ() - 1,
               this.boundingBox.maxY()
            );
            int local9_4_m948af08eb44e1c64 = this.boundingBox.minY() - 1;

            for (int local10_5_m948af08eb44e1c64 = this.boundingBox.minX();
               local10_5_m948af08eb44e1c64 <= this.boundingBox.maxX();
               local10_5_m948af08eb44e1c64++
            ) {
               for (int local11_6_m948af08eb44e1c64 = this.boundingBox.minZ();
                  local11_6_m948af08eb44e1c64 <= this.boundingBox.maxZ();
                  local11_6_m948af08eb44e1c64++
               ) {
                  this.setPlanksBlock(
                     arg0_m948af08eb44e1c64,
                     arg4_m948af08eb44e1c64,
                     local8_1_m948af08eb44e1c64,
                     local10_5_m948af08eb44e1c64,
                     local9_4_m948af08eb44e1c64,
                     local11_6_m948af08eb44e1c64
                  );
               }
            }
         }
      }

      public MineShaftCrossing(CompoundTag arg0_mc8a11e438509b8a8) {
         super(StructurePieceType.MINE_SHAFT_CROSSING, arg0_mc8a11e438509b8a8);
         this.isTwoFloored = arg0_mc8a11e438509b8a8.getBoolean("tf");
         this.direction = Direction.from2DDataValue(arg0_mc8a11e438509b8a8.getInt("D"));
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m1c4dbf63c866d15d, CompoundTag arg1_m1c4dbf63c866d15d) {
         super.addAdditionalSaveData(arg0_m1c4dbf63c866d15d, arg1_m1c4dbf63c866d15d);
         arg1_m1c4dbf63c866d15d.putBoolean("tf", this.isTwoFloored);
         arg1_m1c4dbf63c866d15d.putInt("D", this.direction.get2DDataValue());
      }

      @Override
      public void addChildren(StructurePiece arg0_m3f66254aa3831333, StructurePieceAccessor arg1_m3f66254aa3831333, RandomSource arg2_m3f66254aa3831333) {
         int local4_1_m3f66254aa3831333 = this.getGenDepth();
         switch (this.direction) {
            case SOUTH:
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.maxZ() + 1,
                  Direction.SOUTH,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() - 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  Direction.WEST,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.maxX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  Direction.EAST,
                  local4_1_m3f66254aa3831333
               );
               break;
            case WEST:
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() - 1,
                  Direction.NORTH,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.maxZ() + 1,
                  Direction.SOUTH,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() - 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  Direction.WEST,
                  local4_1_m3f66254aa3831333
               );
               break;
            case EAST:
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() - 1,
                  Direction.NORTH,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.maxZ() + 1,
                  Direction.SOUTH,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.maxX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  Direction.EAST,
                  local4_1_m3f66254aa3831333
               );
               break;
            case NORTH:
            default:
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() - 1,
                  Direction.NORTH,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() - 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  Direction.WEST,
                  local4_1_m3f66254aa3831333
               );
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.maxX() + 1,
                  this.boundingBox.minY(),
                  this.boundingBox.minZ() + 1,
                  Direction.EAST,
                  local4_1_m3f66254aa3831333
               );
         }

         if (this.isTwoFloored) {
            if (arg2_m3f66254aa3831333.nextBoolean()) {
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY() + 3 + 1,
                  this.boundingBox.minZ() - 1,
                  Direction.NORTH,
                  local4_1_m3f66254aa3831333
               );
            }

            if (arg2_m3f66254aa3831333.nextBoolean()) {
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() - 1,
                  this.boundingBox.minY() + 3 + 1,
                  this.boundingBox.minZ() + 1,
                  Direction.WEST,
                  local4_1_m3f66254aa3831333
               );
            }

            if (arg2_m3f66254aa3831333.nextBoolean()) {
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.maxX() + 1,
                  this.boundingBox.minY() + 3 + 1,
                  this.boundingBox.minZ() + 1,
                  Direction.EAST,
                  local4_1_m3f66254aa3831333
               );
            }

            if (arg2_m3f66254aa3831333.nextBoolean()) {
               MineshaftPieces.generateAndAddPiece(
                  arg0_m3f66254aa3831333,
                  arg1_m3f66254aa3831333,
                  arg2_m3f66254aa3831333,
                  this.boundingBox.minX() + 1,
                  this.boundingBox.minY() + 3 + 1,
                  this.boundingBox.maxZ() + 1,
                  Direction.SOUTH,
                  local4_1_m3f66254aa3831333
               );
            }
         }
      }

      public MineShaftCrossing(
         int arg0_mf7683fde16157ee6,
         BoundingBox arg1_mf7683fde16157ee6,
         @Nullable Direction arg2_mf7683fde16157ee6,
         MineshaftStructure.Type arg3_mf7683fde16157ee6
      ) {
         super(StructurePieceType.MINE_SHAFT_CROSSING, arg0_mf7683fde16157ee6, arg3_mf7683fde16157ee6, arg1_mf7683fde16157ee6);
         this.direction = arg2_mf7683fde16157ee6;
         this.isTwoFloored = arg1_mf7683fde16157ee6.getYSpan() > 3;
      }
   }

   abstract static class MineShaftPiece extends StructurePiece {
      protected MineshaftStructure.Type type;

      protected void setPlanksBlock(
         WorldGenLevel arg0_mf54158c080774455,
         BoundingBox arg1_mf54158c080774455,
         BlockState arg2_mf54158c080774455,
         int arg3_mf54158c080774455,
         int arg4_mf54158c080774455,
         int arg5_mf54158c080774455
      ) {
         if (this.isInterior(arg0_mf54158c080774455, arg3_mf54158c080774455, arg4_mf54158c080774455, arg5_mf54158c080774455, arg1_mf54158c080774455)) {
            BlockPos local7_1_mf54158c080774455 = this.getWorldPos(arg3_mf54158c080774455, arg4_mf54158c080774455, arg5_mf54158c080774455);
            BlockState local8_2_mf54158c080774455 = arg0_mf54158c080774455.getBlockState(local7_1_mf54158c080774455);
            if (!local8_2_mf54158c080774455.isFaceSturdy(arg0_mf54158c080774455, local7_1_mf54158c080774455, Direction.UP)) {
               arg0_mf54158c080774455.setBlock(local7_1_mf54158c080774455, arg2_mf54158c080774455, 2);
            }
         }
      }

      public MineShaftPiece(StructurePieceType arg0_m55f39410c52e465b, CompoundTag arg1_m55f39410c52e465b) {
         super(arg0_m55f39410c52e465b, arg1_m55f39410c52e465b);
         this.type = MineshaftStructure.Type.byId(arg1_m55f39410c52e465b.getInt("MST"));
      }

      public MineShaftPiece(
         StructurePieceType arg0_m205eb2507f0ca2d0,
         int arg1_m205eb2507f0ca2d0,
         MineshaftStructure.Type arg2_m205eb2507f0ca2d0,
         BoundingBox arg3_m205eb2507f0ca2d0
      ) {
         super(arg0_m205eb2507f0ca2d0, arg1_m205eb2507f0ca2d0, arg3_m205eb2507f0ca2d0);
         this.type = arg2_m205eb2507f0ca2d0;
      }

      protected boolean isInInvalidLocation(LevelAccessor arg0_m7e2c5008f6d48bcd, BoundingBox arg1_m7e2c5008f6d48bcd) {
         int local3_1_m7e2c5008f6d48bcd = Math.max(this.boundingBox.minX() - 1, arg1_m7e2c5008f6d48bcd.minX());
         int local4_2_m7e2c5008f6d48bcd = Math.max(this.boundingBox.minY() - 1, arg1_m7e2c5008f6d48bcd.minY());
         int local5_3_m7e2c5008f6d48bcd = Math.max(this.boundingBox.minZ() - 1, arg1_m7e2c5008f6d48bcd.minZ());
         int local6_4_m7e2c5008f6d48bcd = Math.min(this.boundingBox.maxX() + 1, arg1_m7e2c5008f6d48bcd.maxX());
         int local7_5_m7e2c5008f6d48bcd = Math.min(this.boundingBox.maxY() + 1, arg1_m7e2c5008f6d48bcd.maxY());
         int local8_6_m7e2c5008f6d48bcd = Math.min(this.boundingBox.maxZ() + 1, arg1_m7e2c5008f6d48bcd.maxZ());
         BlockPos.MutableBlockPos local9_7_m7e2c5008f6d48bcd = new BlockPos.MutableBlockPos(
            (local3_1_m7e2c5008f6d48bcd + local6_4_m7e2c5008f6d48bcd) / 2,
            (local4_2_m7e2c5008f6d48bcd + local7_5_m7e2c5008f6d48bcd) / 2,
            (local5_3_m7e2c5008f6d48bcd + local8_6_m7e2c5008f6d48bcd) / 2
         );
         if (arg0_m7e2c5008f6d48bcd.getBiome(local9_7_m7e2c5008f6d48bcd).is(BiomeTags.MINESHAFT_BLOCKING)) {
            return true;
         }

         for (int local10_9_m7e2c5008f6d48bcd = local3_1_m7e2c5008f6d48bcd;
            local10_9_m7e2c5008f6d48bcd <= local6_4_m7e2c5008f6d48bcd;
            local10_9_m7e2c5008f6d48bcd++
         ) {
            for (int local11_10_m7e2c5008f6d48bcd = local5_3_m7e2c5008f6d48bcd;
               local11_10_m7e2c5008f6d48bcd <= local8_6_m7e2c5008f6d48bcd;
               local11_10_m7e2c5008f6d48bcd++
            ) {
               if (arg0_m7e2c5008f6d48bcd.getBlockState(
                     local9_7_m7e2c5008f6d48bcd.set(local10_9_m7e2c5008f6d48bcd, local4_2_m7e2c5008f6d48bcd, local11_10_m7e2c5008f6d48bcd)
                  )
                  .liquid()) {
                  return true;
               }

               if (arg0_m7e2c5008f6d48bcd.getBlockState(
                     local9_7_m7e2c5008f6d48bcd.set(local10_9_m7e2c5008f6d48bcd, local7_5_m7e2c5008f6d48bcd, local11_10_m7e2c5008f6d48bcd)
                  )
                  .liquid()) {
                  return true;
               }
            }
         }

         for (int local10_15_m7e2c5008f6d48bcd = local3_1_m7e2c5008f6d48bcd;
            local10_15_m7e2c5008f6d48bcd <= local6_4_m7e2c5008f6d48bcd;
            local10_15_m7e2c5008f6d48bcd++
         ) {
            for (int local11_16_m7e2c5008f6d48bcd = local4_2_m7e2c5008f6d48bcd;
               local11_16_m7e2c5008f6d48bcd <= local7_5_m7e2c5008f6d48bcd;
               local11_16_m7e2c5008f6d48bcd++
            ) {
               if (arg0_m7e2c5008f6d48bcd.getBlockState(
                     local9_7_m7e2c5008f6d48bcd.set(local10_15_m7e2c5008f6d48bcd, local11_16_m7e2c5008f6d48bcd, local5_3_m7e2c5008f6d48bcd)
                  )
                  .liquid()) {
                  return true;
               }

               if (arg0_m7e2c5008f6d48bcd.getBlockState(
                     local9_7_m7e2c5008f6d48bcd.set(local10_15_m7e2c5008f6d48bcd, local11_16_m7e2c5008f6d48bcd, local8_6_m7e2c5008f6d48bcd)
                  )
                  .liquid()) {
                  return true;
               }
            }
         }

         for (int local10_21_m7e2c5008f6d48bcd = local5_3_m7e2c5008f6d48bcd;
            local10_21_m7e2c5008f6d48bcd <= local8_6_m7e2c5008f6d48bcd;
            local10_21_m7e2c5008f6d48bcd++
         ) {
            for (int local11_22_m7e2c5008f6d48bcd = local4_2_m7e2c5008f6d48bcd;
               local11_22_m7e2c5008f6d48bcd <= local7_5_m7e2c5008f6d48bcd;
               local11_22_m7e2c5008f6d48bcd++
            ) {
               if (arg0_m7e2c5008f6d48bcd.getBlockState(
                     local9_7_m7e2c5008f6d48bcd.set(local3_1_m7e2c5008f6d48bcd, local11_22_m7e2c5008f6d48bcd, local10_21_m7e2c5008f6d48bcd)
                  )
                  .liquid()) {
                  return true;
               }

               if (arg0_m7e2c5008f6d48bcd.getBlockState(
                     local9_7_m7e2c5008f6d48bcd.set(local6_4_m7e2c5008f6d48bcd, local11_22_m7e2c5008f6d48bcd, local10_21_m7e2c5008f6d48bcd)
                  )
                  .liquid()) {
                  return true;
               }
            }
         }

         return false;
      }

      protected boolean isSupportingBox(
         BlockGetter arg0_mdf3ec7a80d24ad74,
         BoundingBox arg1_mdf3ec7a80d24ad74,
         int arg2_mdf3ec7a80d24ad74,
         int arg3_mdf3ec7a80d24ad74,
         int arg4_mdf3ec7a80d24ad74,
         int arg5_mdf3ec7a80d24ad74
      ) {
         for (int local7_1_mdf3ec7a80d24ad74 = arg2_mdf3ec7a80d24ad74; local7_1_mdf3ec7a80d24ad74 <= arg3_mdf3ec7a80d24ad74; local7_1_mdf3ec7a80d24ad74++) {
            if (this.getBlock(arg0_mdf3ec7a80d24ad74, local7_1_mdf3ec7a80d24ad74, arg4_mdf3ec7a80d24ad74 + 1, arg5_mdf3ec7a80d24ad74, arg1_mdf3ec7a80d24ad74)
               .isAir()) {
               return false;
            }
         }

         return true;
      }

      @Override
      protected boolean canBeReplaced(
         LevelReader arg0_md8e0585ae7424ff0,
         int arg1_md8e0585ae7424ff0,
         int arg2_md8e0585ae7424ff0,
         int arg3_md8e0585ae7424ff0,
         BoundingBox arg4_md8e0585ae7424ff0
      ) {
         BlockState local6_1_md8e0585ae7424ff0 = this.getBlock(
            arg0_md8e0585ae7424ff0, arg1_md8e0585ae7424ff0, arg2_md8e0585ae7424ff0, arg3_md8e0585ae7424ff0, arg4_md8e0585ae7424ff0
         );
         return !local6_1_md8e0585ae7424ff0.is(this.type.getPlanksState().getBlock())
            && !local6_1_md8e0585ae7424ff0.is(this.type.getWoodState().getBlock())
            && !local6_1_md8e0585ae7424ff0.is(this.type.getFenceState().getBlock())
            && !local6_1_md8e0585ae7424ff0.is(Blocks.CHAIN);
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m71e6f948328dbb39, CompoundTag arg1_m71e6f948328dbb39) {
         arg1_m71e6f948328dbb39.putInt("MST", this.type.ordinal());
      }
   }

   public static class MineShaftRoom extends MineshaftPieces.MineShaftPiece {
      private final List<BoundingBox> childEntranceBoxes = Lists.newLinkedList();

      public MineShaftRoom(CompoundTag arg0_mb8e35b3efec12a59) {
         super(StructurePieceType.MINE_SHAFT_ROOM, arg0_mb8e35b3efec12a59);
         BoundingBox.CODEC
            .listOf()
            .parse(NbtOps.INSTANCE, arg0_mb8e35b3efec12a59.getList("Entrances", 11))
            .resultOrPartial(MineshaftPieces.LOGGER::error)
            .ifPresent(this.childEntranceBoxes::addAll);
      }

      public MineShaftRoom(
         int arg0_mc55f85a539d8389e,
         RandomSource arg1_mc55f85a539d8389e,
         int arg2_mc55f85a539d8389e,
         int arg3_mc55f85a539d8389e,
         MineshaftStructure.Type arg4_mc55f85a539d8389e
      ) {
         super(
            StructurePieceType.MINE_SHAFT_ROOM,
            arg0_mc55f85a539d8389e,
            arg4_mc55f85a539d8389e,
            new BoundingBox(
               arg2_mc55f85a539d8389e,
               50,
               arg3_mc55f85a539d8389e,
               arg2_mc55f85a539d8389e + 7 + arg1_mc55f85a539d8389e.nextInt(6),
               54 + arg1_mc55f85a539d8389e.nextInt(6),
               arg3_mc55f85a539d8389e + 7 + arg1_mc55f85a539d8389e.nextInt(6)
            )
         );
         this.type = arg4_mc55f85a539d8389e;
      }

      @Override
      public void move(int arg0_me6e49076617d7efe, int arg1_me6e49076617d7efe, int arg2_me6e49076617d7efe) {
         super.move(arg0_me6e49076617d7efe, arg1_me6e49076617d7efe, arg2_me6e49076617d7efe);

         for (BoundingBox local5_2_me6e49076617d7efe : this.childEntranceBoxes) {
            local5_2_me6e49076617d7efe.move(arg0_me6e49076617d7efe, arg1_me6e49076617d7efe, arg2_me6e49076617d7efe);
         }
      }

      @Override
      public void addChildren(StructurePiece arg0_m844cf6cc6fb5d9a3, StructurePieceAccessor arg1_m844cf6cc6fb5d9a3, RandomSource arg2_m844cf6cc6fb5d9a3) {
         int local4_1_m844cf6cc6fb5d9a3 = this.getGenDepth();
         int local5_2_m844cf6cc6fb5d9a3 = this.boundingBox.getYSpan() - 3 - 1;
         if (local5_2_m844cf6cc6fb5d9a3 <= 0) {
            local5_2_m844cf6cc6fb5d9a3 = 1;
         }

         int local6_4_m844cf6cc6fb5d9a3 = 0;

         while (local6_4_m844cf6cc6fb5d9a3 < this.boundingBox.getXSpan()) {
            local6_4_m844cf6cc6fb5d9a3 += arg2_m844cf6cc6fb5d9a3.nextInt(this.boundingBox.getXSpan());
            if (local6_4_m844cf6cc6fb5d9a3 + 3 > this.boundingBox.getXSpan()) {
               break;
            }

            MineshaftPieces.MineShaftPiece local7_6_m844cf6cc6fb5d9a3 = MineshaftPieces.generateAndAddPiece(
               arg0_m844cf6cc6fb5d9a3,
               arg1_m844cf6cc6fb5d9a3,
               arg2_m844cf6cc6fb5d9a3,
               this.boundingBox.minX() + local6_4_m844cf6cc6fb5d9a3,
               this.boundingBox.minY() + arg2_m844cf6cc6fb5d9a3.nextInt(local5_2_m844cf6cc6fb5d9a3) + 1,
               this.boundingBox.minZ() - 1,
               Direction.NORTH,
               local4_1_m844cf6cc6fb5d9a3
            );
            if (local7_6_m844cf6cc6fb5d9a3 != null) {
               BoundingBox local8_7_m844cf6cc6fb5d9a3 = local7_6_m844cf6cc6fb5d9a3.getBoundingBox();
               this.childEntranceBoxes
                  .add(
                     new BoundingBox(
                        local8_7_m844cf6cc6fb5d9a3.minX(),
                        local8_7_m844cf6cc6fb5d9a3.minY(),
                        this.boundingBox.minZ(),
                        local8_7_m844cf6cc6fb5d9a3.maxX(),
                        local8_7_m844cf6cc6fb5d9a3.maxY(),
                        this.boundingBox.minZ() + 1
                     )
                  );
            }

            local6_4_m844cf6cc6fb5d9a3 += 4;
         }

         local6_4_m844cf6cc6fb5d9a3 = 0;

         while (local6_4_m844cf6cc6fb5d9a3 < this.boundingBox.getXSpan()) {
            local6_4_m844cf6cc6fb5d9a3 += arg2_m844cf6cc6fb5d9a3.nextInt(this.boundingBox.getXSpan());
            if (local6_4_m844cf6cc6fb5d9a3 + 3 > this.boundingBox.getXSpan()) {
               break;
            }

            MineshaftPieces.MineShaftPiece local7_13_m844cf6cc6fb5d9a3 = MineshaftPieces.generateAndAddPiece(
               arg0_m844cf6cc6fb5d9a3,
               arg1_m844cf6cc6fb5d9a3,
               arg2_m844cf6cc6fb5d9a3,
               this.boundingBox.minX() + local6_4_m844cf6cc6fb5d9a3,
               this.boundingBox.minY() + arg2_m844cf6cc6fb5d9a3.nextInt(local5_2_m844cf6cc6fb5d9a3) + 1,
               this.boundingBox.maxZ() + 1,
               Direction.SOUTH,
               local4_1_m844cf6cc6fb5d9a3
            );
            if (local7_13_m844cf6cc6fb5d9a3 != null) {
               BoundingBox local8_14_m844cf6cc6fb5d9a3 = local7_13_m844cf6cc6fb5d9a3.getBoundingBox();
               this.childEntranceBoxes
                  .add(
                     new BoundingBox(
                        local8_14_m844cf6cc6fb5d9a3.minX(),
                        local8_14_m844cf6cc6fb5d9a3.minY(),
                        this.boundingBox.maxZ() - 1,
                        local8_14_m844cf6cc6fb5d9a3.maxX(),
                        local8_14_m844cf6cc6fb5d9a3.maxY(),
                        this.boundingBox.maxZ()
                     )
                  );
            }

            local6_4_m844cf6cc6fb5d9a3 += 4;
         }

         local6_4_m844cf6cc6fb5d9a3 = 0;

         while (local6_4_m844cf6cc6fb5d9a3 < this.boundingBox.getZSpan()) {
            local6_4_m844cf6cc6fb5d9a3 += arg2_m844cf6cc6fb5d9a3.nextInt(this.boundingBox.getZSpan());
            if (local6_4_m844cf6cc6fb5d9a3 + 3 > this.boundingBox.getZSpan()) {
               break;
            }

            MineshaftPieces.MineShaftPiece local7_20_m844cf6cc6fb5d9a3 = MineshaftPieces.generateAndAddPiece(
               arg0_m844cf6cc6fb5d9a3,
               arg1_m844cf6cc6fb5d9a3,
               arg2_m844cf6cc6fb5d9a3,
               this.boundingBox.minX() - 1,
               this.boundingBox.minY() + arg2_m844cf6cc6fb5d9a3.nextInt(local5_2_m844cf6cc6fb5d9a3) + 1,
               this.boundingBox.minZ() + local6_4_m844cf6cc6fb5d9a3,
               Direction.WEST,
               local4_1_m844cf6cc6fb5d9a3
            );
            if (local7_20_m844cf6cc6fb5d9a3 != null) {
               BoundingBox local8_21_m844cf6cc6fb5d9a3 = local7_20_m844cf6cc6fb5d9a3.getBoundingBox();
               this.childEntranceBoxes
                  .add(
                     new BoundingBox(
                        this.boundingBox.minX(),
                        local8_21_m844cf6cc6fb5d9a3.minY(),
                        local8_21_m844cf6cc6fb5d9a3.minZ(),
                        this.boundingBox.minX() + 1,
                        local8_21_m844cf6cc6fb5d9a3.maxY(),
                        local8_21_m844cf6cc6fb5d9a3.maxZ()
                     )
                  );
            }

            local6_4_m844cf6cc6fb5d9a3 += 4;
         }

         local6_4_m844cf6cc6fb5d9a3 = 0;

         while (local6_4_m844cf6cc6fb5d9a3 < this.boundingBox.getZSpan()) {
            local6_4_m844cf6cc6fb5d9a3 += arg2_m844cf6cc6fb5d9a3.nextInt(this.boundingBox.getZSpan());
            if (local6_4_m844cf6cc6fb5d9a3 + 3 > this.boundingBox.getZSpan()) {
               break;
            }

            StructurePiece local7_27_m844cf6cc6fb5d9a3 = MineshaftPieces.generateAndAddPiece(
               arg0_m844cf6cc6fb5d9a3,
               arg1_m844cf6cc6fb5d9a3,
               arg2_m844cf6cc6fb5d9a3,
               this.boundingBox.maxX() + 1,
               this.boundingBox.minY() + arg2_m844cf6cc6fb5d9a3.nextInt(local5_2_m844cf6cc6fb5d9a3) + 1,
               this.boundingBox.minZ() + local6_4_m844cf6cc6fb5d9a3,
               Direction.EAST,
               local4_1_m844cf6cc6fb5d9a3
            );
            if (local7_27_m844cf6cc6fb5d9a3 != null) {
               BoundingBox local8_28_m844cf6cc6fb5d9a3 = local7_27_m844cf6cc6fb5d9a3.getBoundingBox();
               this.childEntranceBoxes
                  .add(
                     new BoundingBox(
                        this.boundingBox.maxX() - 1,
                        local8_28_m844cf6cc6fb5d9a3.minY(),
                        local8_28_m844cf6cc6fb5d9a3.minZ(),
                        this.boundingBox.maxX(),
                        local8_28_m844cf6cc6fb5d9a3.maxY(),
                        local8_28_m844cf6cc6fb5d9a3.maxZ()
                     )
                  );
            }

            local6_4_m844cf6cc6fb5d9a3 += 4;
         }
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_mb1ed39fc8ce99460,
         StructureManager arg1_mb1ed39fc8ce99460,
         ChunkGenerator arg2_mb1ed39fc8ce99460,
         RandomSource arg3_mb1ed39fc8ce99460,
         BoundingBox arg4_mb1ed39fc8ce99460,
         ChunkPos arg5_mb1ed39fc8ce99460,
         BlockPos arg6_mb1ed39fc8ce99460
      ) {
         if (!this.isInInvalidLocation(arg0_mb1ed39fc8ce99460, arg4_mb1ed39fc8ce99460)) {
            this.generateBox(
               arg0_mb1ed39fc8ce99460,
               arg4_mb1ed39fc8ce99460,
               this.boundingBox.minX(),
               this.boundingBox.minY() + 1,
               this.boundingBox.minZ(),
               this.boundingBox.maxX(),
               Math.min(this.boundingBox.minY() + 3, this.boundingBox.maxY()),
               this.boundingBox.maxZ(),
               CAVE_AIR,
               CAVE_AIR,
               false
            );

            for (BoundingBox local9_2_mb1ed39fc8ce99460 : this.childEntranceBoxes) {
               this.generateBox(
                  arg0_mb1ed39fc8ce99460,
                  arg4_mb1ed39fc8ce99460,
                  local9_2_mb1ed39fc8ce99460.minX(),
                  local9_2_mb1ed39fc8ce99460.maxY() - 2,
                  local9_2_mb1ed39fc8ce99460.minZ(),
                  local9_2_mb1ed39fc8ce99460.maxX(),
                  local9_2_mb1ed39fc8ce99460.maxY(),
                  local9_2_mb1ed39fc8ce99460.maxZ(),
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
            }

            this.generateUpperHalfSphere(
               arg0_mb1ed39fc8ce99460,
               arg4_mb1ed39fc8ce99460,
               this.boundingBox.minX(),
               this.boundingBox.minY() + 4,
               this.boundingBox.minZ(),
               this.boundingBox.maxX(),
               this.boundingBox.maxY(),
               this.boundingBox.maxZ(),
               CAVE_AIR,
               false
            );
         }
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m6b5bd7e389197b01, CompoundTag arg1_m6b5bd7e389197b01) {
         super.addAdditionalSaveData(arg0_m6b5bd7e389197b01, arg1_m6b5bd7e389197b01);
         BoundingBox.CODEC
            .listOf()
            .encodeStart(NbtOps.INSTANCE, this.childEntranceBoxes)
            .resultOrPartial(MineshaftPieces.LOGGER::error)
            .ifPresent(arg1_mcebdf49d5ccdf3cc -> arg1_m6b5bd7e389197b01.put("Entrances", arg1_mcebdf49d5ccdf3cc));
      }
   }

   public static class MineShaftStairs extends MineshaftPieces.MineShaftPiece {
      @Override
      public void postProcess(
         WorldGenLevel arg0_mfba79211f7a7822c,
         StructureManager arg1_mfba79211f7a7822c,
         ChunkGenerator arg2_mfba79211f7a7822c,
         RandomSource arg3_mfba79211f7a7822c,
         BoundingBox arg4_mfba79211f7a7822c,
         ChunkPos arg5_mfba79211f7a7822c,
         BlockPos arg6_mfba79211f7a7822c
      ) {
         if (!this.isInInvalidLocation(arg0_mfba79211f7a7822c, arg4_mfba79211f7a7822c)) {
            this.generateBox(arg0_mfba79211f7a7822c, arg4_mfba79211f7a7822c, 0, 5, 0, 2, 7, 1, CAVE_AIR, CAVE_AIR, false);
            this.generateBox(arg0_mfba79211f7a7822c, arg4_mfba79211f7a7822c, 0, 0, 7, 2, 2, 8, CAVE_AIR, CAVE_AIR, false);

            for (int local8_1_mfba79211f7a7822c = 0; local8_1_mfba79211f7a7822c < 5; local8_1_mfba79211f7a7822c++) {
               this.generateBox(
                  arg0_mfba79211f7a7822c,
                  arg4_mfba79211f7a7822c,
                  0,
                  5 - local8_1_mfba79211f7a7822c - (local8_1_mfba79211f7a7822c < 4 ? 1 : 0),
                  2 + local8_1_mfba79211f7a7822c,
                  2,
                  7 - local8_1_mfba79211f7a7822c,
                  2 + local8_1_mfba79211f7a7822c,
                  CAVE_AIR,
                  CAVE_AIR,
                  false
               );
            }
         }
      }

      public MineShaftStairs(
         int arg0_m25da55526709bf60, BoundingBox arg1_m25da55526709bf60, Direction arg2_m25da55526709bf60, MineshaftStructure.Type arg3_m25da55526709bf60
      ) {
         super(StructurePieceType.MINE_SHAFT_STAIRS, arg0_m25da55526709bf60, arg3_m25da55526709bf60, arg1_m25da55526709bf60);
         this.setOrientation(arg2_m25da55526709bf60);
      }

      @Override
      public void addChildren(StructurePiece arg0_md8016d2b251d0fd7, StructurePieceAccessor arg1_md8016d2b251d0fd7, RandomSource arg2_md8016d2b251d0fd7) {
         int local4_1_md8016d2b251d0fd7 = this.getGenDepth();
         Direction local5_2_md8016d2b251d0fd7 = this.getOrientation();
         if (local5_2_md8016d2b251d0fd7 != null) {
            switch (local5_2_md8016d2b251d0fd7) {
               case SOUTH:
                  MineshaftPieces.generateAndAddPiece(
                     arg0_md8016d2b251d0fd7,
                     arg1_md8016d2b251d0fd7,
                     arg2_md8016d2b251d0fd7,
                     this.boundingBox.minX(),
                     this.boundingBox.minY(),
                     this.boundingBox.maxZ() + 1,
                     Direction.SOUTH,
                     local4_1_md8016d2b251d0fd7
                  );
                  break;
               case WEST:
                  MineshaftPieces.generateAndAddPiece(
                     arg0_md8016d2b251d0fd7,
                     arg1_md8016d2b251d0fd7,
                     arg2_md8016d2b251d0fd7,
                     this.boundingBox.minX() - 1,
                     this.boundingBox.minY(),
                     this.boundingBox.minZ(),
                     Direction.WEST,
                     local4_1_md8016d2b251d0fd7
                  );
                  break;
               case EAST:
                  MineshaftPieces.generateAndAddPiece(
                     arg0_md8016d2b251d0fd7,
                     arg1_md8016d2b251d0fd7,
                     arg2_md8016d2b251d0fd7,
                     this.boundingBox.maxX() + 1,
                     this.boundingBox.minY(),
                     this.boundingBox.minZ(),
                     Direction.EAST,
                     local4_1_md8016d2b251d0fd7
                  );
                  break;
               case NORTH:
               default:
                  MineshaftPieces.generateAndAddPiece(
                     arg0_md8016d2b251d0fd7,
                     arg1_md8016d2b251d0fd7,
                     arg2_md8016d2b251d0fd7,
                     this.boundingBox.minX(),
                     this.boundingBox.minY(),
                     this.boundingBox.minZ() - 1,
                     Direction.NORTH,
                     local4_1_md8016d2b251d0fd7
                  );
            }
         }
      }

      public MineShaftStairs(CompoundTag arg0_me7a5b959c6052fda) {
         super(StructurePieceType.MINE_SHAFT_STAIRS, arg0_me7a5b959c6052fda);
      }

      @Nullable
      public static BoundingBox findStairs(
         StructurePieceAccessor arg0_m845038870c18efd4,
         RandomSource arg1_m845038870c18efd4,
         int arg2_m845038870c18efd4,
         int arg3_m845038870c18efd4,
         int arg4_m845038870c18efd4,
         Direction arg5_m845038870c18efd4
      ) {
         BoundingBox local6_6_m845038870c18efd4 = switch (arg5_m845038870c18efd4) {
            case SOUTH -> new BoundingBox(0, -5, 0, 2, 2, 8);
            case WEST -> new BoundingBox(-8, -5, 0, 0, 2, 2);
            case EAST -> new BoundingBox(0, -5, 0, 8, 2, 2);
            default -> new BoundingBox(0, -5, -8, 2, 2, 0);
         };
         local6_6_m845038870c18efd4.move(arg2_m845038870c18efd4, arg3_m845038870c18efd4, arg4_m845038870c18efd4);
         return arg0_m845038870c18efd4.findCollisionPiece(local6_6_m845038870c18efd4) != null ? null : local6_6_m845038870c18efd4;
      }
   }
}
