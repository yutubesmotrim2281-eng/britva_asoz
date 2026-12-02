package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

public class BlockAgeProcessor extends StructureProcessor {
   public static final MapCodec<BlockAgeProcessor> CODEC = Codec.FLOAT
      .fieldOf("mossiness")
      .xmap(BlockAgeProcessor::new, arg0_m7801058ef04ef8d1 -> arg0_m7801058ef04ef8d1.mossiness);
   private static final float PROBABILITY_OF_REPLACING_FULL_BLOCK = 0.5F;
   private static final float PROBABILITY_OF_REPLACING_STAIRS = 0.5F;
   private static final float PROBABILITY_OF_REPLACING_OBSIDIAN = 0.15F;
   private static final BlockState[] NON_MOSSY_REPLACEMENTS = new BlockState[]{
      Blocks.STONE_SLAB.defaultBlockState(), Blocks.STONE_BRICK_SLAB.defaultBlockState()
   };
   private final float mossiness;

   public BlockAgeProcessor(float arg0_m6cac7d6fe9466871) {
      this.mossiness = arg0_m6cac7d6fe9466871;
   }

   @Nullable
   private BlockState maybeReplaceWall(RandomSource arg0_me3d25f7bd90cdd04) {
      return arg0_me3d25f7bd90cdd04.nextFloat() < this.mossiness ? Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState() : null;
   }

   @Nullable
   private BlockState maybeReplaceSlab(RandomSource arg0_md1598fae844eaba2) {
      return arg0_md1598fae844eaba2.nextFloat() < this.mossiness ? Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState() : null;
   }

   @Nullable
   private BlockState maybeReplaceFullStoneBlock(RandomSource arg0_m7696d3c5ac8cac48) {
      if (arg0_m7696d3c5ac8cac48.nextFloat() >= 0.5F) {
         return null;
      }

      BlockState[] local2_2_m7696d3c5ac8cac48 = new BlockState[]{
         Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), getRandomFacingStairs(arg0_m7696d3c5ac8cac48, Blocks.STONE_BRICK_STAIRS)
      };
      BlockState[] local3_3_m7696d3c5ac8cac48 = new BlockState[]{
         Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), getRandomFacingStairs(arg0_m7696d3c5ac8cac48, Blocks.MOSSY_STONE_BRICK_STAIRS)
      };
      return this.getRandomBlock(arg0_m7696d3c5ac8cac48, local2_2_m7696d3c5ac8cac48, local3_3_m7696d3c5ac8cac48);
   }

   private static BlockState getRandomFacingStairs(RandomSource arg0_m585a5a1b8807b9a1, Block arg1_m585a5a1b8807b9a1) {
      return arg1_m585a5a1b8807b9a1.defaultBlockState()
         .setValue(StairBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(arg0_m585a5a1b8807b9a1))
         .setValue(StairBlock.HALF, Util.getRandom(Half.values(), arg0_m585a5a1b8807b9a1));
   }

   @Nullable
   @Override
   public StructureTemplate.StructureBlockInfo processBlock(
      LevelReader arg0_m99992718dd3259ba,
      BlockPos arg1_m99992718dd3259ba,
      BlockPos arg2_m99992718dd3259ba,
      StructureTemplate.StructureBlockInfo arg3_m99992718dd3259ba,
      StructureTemplate.StructureBlockInfo arg4_m99992718dd3259ba,
      StructurePlaceSettings arg5_m99992718dd3259ba
   ) {
      RandomSource local7_1_m99992718dd3259ba = arg5_m99992718dd3259ba.getRandom(arg4_m99992718dd3259ba.pos());
      BlockState local8_2_m99992718dd3259ba = arg4_m99992718dd3259ba.state();
      BlockPos local9_3_m99992718dd3259ba = arg4_m99992718dd3259ba.pos();
      BlockState local10_4_m99992718dd3259ba = null;
      if (local8_2_m99992718dd3259ba.is(Blocks.STONE_BRICKS)
         || local8_2_m99992718dd3259ba.is(Blocks.STONE)
         || local8_2_m99992718dd3259ba.is(Blocks.CHISELED_STONE_BRICKS)) {
         local10_4_m99992718dd3259ba = this.maybeReplaceFullStoneBlock(local7_1_m99992718dd3259ba);
      } else if (local8_2_m99992718dd3259ba.is(BlockTags.STAIRS)) {
         local10_4_m99992718dd3259ba = this.maybeReplaceStairs(local7_1_m99992718dd3259ba, arg4_m99992718dd3259ba.state());
      } else if (local8_2_m99992718dd3259ba.is(BlockTags.SLABS)) {
         local10_4_m99992718dd3259ba = this.maybeReplaceSlab(local7_1_m99992718dd3259ba);
      } else if (local8_2_m99992718dd3259ba.is(BlockTags.WALLS)) {
         local10_4_m99992718dd3259ba = this.maybeReplaceWall(local7_1_m99992718dd3259ba);
      } else if (local8_2_m99992718dd3259ba.is(Blocks.OBSIDIAN)) {
         local10_4_m99992718dd3259ba = this.maybeReplaceObsidian(local7_1_m99992718dd3259ba);
      }

      return local10_4_m99992718dd3259ba != null
         ? new StructureTemplate.StructureBlockInfo(local9_3_m99992718dd3259ba, local10_4_m99992718dd3259ba, arg4_m99992718dd3259ba.nbt())
         : arg4_m99992718dd3259ba;
   }

   @Nullable
   private BlockState maybeReplaceStairs(RandomSource arg0_m3241bbe3177dc458, BlockState arg1_m3241bbe3177dc458) {
      Direction local3_1_m3241bbe3177dc458 = arg1_m3241bbe3177dc458.getValue(StairBlock.FACING);
      Half local4_2_m3241bbe3177dc458 = arg1_m3241bbe3177dc458.getValue(StairBlock.HALF);
      if (arg0_m3241bbe3177dc458.nextFloat() >= 0.5F) {
         return null;
      }

      BlockState[] local5_4_m3241bbe3177dc458 = new BlockState[]{
         Blocks.MOSSY_STONE_BRICK_STAIRS
            .defaultBlockState()
            .setValue(StairBlock.FACING, local3_1_m3241bbe3177dc458)
            .setValue(StairBlock.HALF, local4_2_m3241bbe3177dc458),
         Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState()
      };
      return this.getRandomBlock(arg0_m3241bbe3177dc458, NON_MOSSY_REPLACEMENTS, local5_4_m3241bbe3177dc458);
   }

   private static BlockState getRandomBlock(RandomSource arg0_me431d2540fb0c257, BlockState[] arg1_me431d2540fb0c257) {
      return arg1_me431d2540fb0c257[arg0_me431d2540fb0c257.nextInt(arg1_me431d2540fb0c257.length)];
   }

   @Override
   protected StructureProcessorType<?> getType() {
      return StructureProcessorType.BLOCK_AGE;
   }

   private BlockState getRandomBlock(RandomSource arg0_m0cb569e91cb28644, BlockState[] arg1_m0cb569e91cb28644, BlockState[] arg2_m0cb569e91cb28644) {
      return arg0_m0cb569e91cb28644.nextFloat() < this.mossiness
         ? getRandomBlock(arg0_m0cb569e91cb28644, arg2_m0cb569e91cb28644)
         : getRandomBlock(arg0_m0cb569e91cb28644, arg1_m0cb569e91cb28644);
   }

   @Nullable
   private BlockState maybeReplaceObsidian(RandomSource arg0_m82fec31626653130) {
      return arg0_m82fec31626653130.nextFloat() < 0.15F ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : null;
   }
}
