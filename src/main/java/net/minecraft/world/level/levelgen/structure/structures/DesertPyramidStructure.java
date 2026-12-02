package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SortedArraySet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class DesertPyramidStructure extends SinglePieceStructure {
   public static final MapCodec<DesertPyramidStructure> CODEC = simpleCodec(DesertPyramidStructure::new);

   public DesertPyramidStructure(Structure.StructureSettings arg0_m75320b4adf7cc075) {
      super(DesertPyramidPiece::new, 21, 21, arg0_m75320b4adf7cc075);
   }

   private static void placeSuspiciousSand(BoundingBox arg0_ma1c5151465206b97, WorldGenLevel arg1_ma1c5151465206b97, BlockPos arg2_ma1c5151465206b97) {
      if (arg0_ma1c5151465206b97.isInside(arg2_ma1c5151465206b97)) {
         arg1_ma1c5151465206b97.setBlock(arg2_ma1c5151465206b97, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 2);
         arg1_ma1c5151465206b97.getBlockEntity(arg2_ma1c5151465206b97, BlockEntityType.BRUSHABLE_BLOCK)
            .ifPresent(
               arg1_mc3588d31be030dfe -> arg1_mc3588d31be030dfe.setLootTable(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY, arg2_ma1c5151465206b97.asLong())
            );
      }
   }

   @Override
   public StructureType<?> type() {
      return StructureType.DESERT_PYRAMID;
   }

   @Override
   public void afterPlace(
      WorldGenLevel arg0_m5bbb7667178aa163,
      StructureManager arg1_m5bbb7667178aa163,
      ChunkGenerator arg2_m5bbb7667178aa163,
      RandomSource arg3_m5bbb7667178aa163,
      BoundingBox arg4_m5bbb7667178aa163,
      ChunkPos arg5_m5bbb7667178aa163,
      PiecesContainer arg6_m5bbb7667178aa163
   ) {
      Set<BlockPos> local8_1_m5bbb7667178aa163 = SortedArraySet.create(Vec3i::compareTo);

      for (StructurePiece local10_3_m5bbb7667178aa163 : arg6_m5bbb7667178aa163.pieces()) {
         if (local10_3_m5bbb7667178aa163 instanceof DesertPyramidPiece local11_4_m5bbb7667178aa163) {
            local8_1_m5bbb7667178aa163.addAll(local11_4_m5bbb7667178aa163.getPotentialSuspiciousSandWorldPositions());
            placeSuspiciousSand(arg4_m5bbb7667178aa163, arg0_m5bbb7667178aa163, local11_4_m5bbb7667178aa163.getRandomCollapsedRoofPos());
         }
      }

      ObjectArrayList<BlockPos> local9_7_m5bbb7667178aa163 = new ObjectArrayList<>(local8_1_m5bbb7667178aa163.stream().toList());
      RandomSource local10_8_m5bbb7667178aa163 = RandomSource.create(arg0_m5bbb7667178aa163.getSeed())
         .forkPositional()
         .at(arg6_m5bbb7667178aa163.calculateBoundingBox().getCenter());
      Util.shuffle(local9_7_m5bbb7667178aa163, local10_8_m5bbb7667178aa163);
      int local11_9_m5bbb7667178aa163 = Math.min(local8_1_m5bbb7667178aa163.size(), local10_8_m5bbb7667178aa163.nextInt(5, 8));

      for (BlockPos local13_11_m5bbb7667178aa163 : local9_7_m5bbb7667178aa163) {
         if (local11_9_m5bbb7667178aa163 > 0) {
            local11_9_m5bbb7667178aa163--;
            placeSuspiciousSand(arg4_m5bbb7667178aa163, arg0_m5bbb7667178aa163, local13_11_m5bbb7667178aa163);
         } else if (arg4_m5bbb7667178aa163.isInside(local13_11_m5bbb7667178aa163)) {
            arg0_m5bbb7667178aa163.setBlock(local13_11_m5bbb7667178aa163, Blocks.SAND.defaultBlockState(), 2);
         }
      }
   }
}
