package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SugarCaneBlock extends Block {
   public static final MapCodec<SugarCaneBlock> CODEC = simpleCodec(SugarCaneBlock::new);
   public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
   protected static final float AABB_OFFSET = 6.0F;
   protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

   @Override
   protected void randomTick(
      BlockState arg0_m284693dd81e1bcf4, ServerLevel arg1_m284693dd81e1bcf4, BlockPos arg2_m284693dd81e1bcf4, RandomSource arg3_m284693dd81e1bcf4
   ) {
      if (arg1_m284693dd81e1bcf4.isEmptyBlock(arg2_m284693dd81e1bcf4.above())) {
         int local5_1_m284693dd81e1bcf4 = 1;

         while (arg1_m284693dd81e1bcf4.getBlockState(arg2_m284693dd81e1bcf4.below(local5_1_m284693dd81e1bcf4)).is(this)) {
            local5_1_m284693dd81e1bcf4++;
         }

         if (local5_1_m284693dd81e1bcf4 < 3) {
            int local6_3_m284693dd81e1bcf4 = arg0_m284693dd81e1bcf4.getValue(AGE);
            if (local6_3_m284693dd81e1bcf4 == 15) {
               arg1_m284693dd81e1bcf4.setBlockAndUpdate(arg2_m284693dd81e1bcf4.above(), this.defaultBlockState());
               arg1_m284693dd81e1bcf4.setBlock(arg2_m284693dd81e1bcf4, arg0_m284693dd81e1bcf4.setValue(AGE, 0), 4);
            } else {
               arg1_m284693dd81e1bcf4.setBlock(arg2_m284693dd81e1bcf4, arg0_m284693dd81e1bcf4.setValue(AGE, local6_3_m284693dd81e1bcf4 + 1), 4);
            }
         }
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m3036c7df96684fef,
      LevelReader arg1_m3036c7df96684fef,
      ScheduledTickAccess arg2_m3036c7df96684fef,
      BlockPos arg3_m3036c7df96684fef,
      Direction arg4_m3036c7df96684fef,
      BlockPos arg5_m3036c7df96684fef,
      BlockState arg6_m3036c7df96684fef,
      RandomSource arg7_m3036c7df96684fef
   ) {
      if (!arg0_m3036c7df96684fef.canSurvive(arg1_m3036c7df96684fef, arg3_m3036c7df96684fef)) {
         arg2_m3036c7df96684fef.scheduleTick(arg3_m3036c7df96684fef, this, 1);
      }

      return super.updateShape(
         arg0_m3036c7df96684fef,
         arg1_m3036c7df96684fef,
         arg2_m3036c7df96684fef,
         arg3_m3036c7df96684fef,
         arg4_m3036c7df96684fef,
         arg5_m3036c7df96684fef,
         arg6_m3036c7df96684fef,
         arg7_m3036c7df96684fef
      );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m02946bf8a60a152c) {
      arg0_m02946bf8a60a152c.add(AGE);
   }

   protected SugarCaneBlock(BlockBehaviour.Properties arg0_m18c06450b36ebe41) {
      super(arg0_m18c06450b36ebe41);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   protected boolean canSurvive(BlockState arg0_ma1a49301a8e0a50b, LevelReader arg1_ma1a49301a8e0a50b, BlockPos arg2_ma1a49301a8e0a50b) {
      BlockState local4_1_ma1a49301a8e0a50b = arg1_ma1a49301a8e0a50b.getBlockState(arg2_ma1a49301a8e0a50b.below());
      if (local4_1_ma1a49301a8e0a50b.is(this)) {
         return true;
      }

      if (local4_1_ma1a49301a8e0a50b.is(BlockTags.DIRT) || local4_1_ma1a49301a8e0a50b.is(BlockTags.SAND)) {
         BlockPos local5_4_ma1a49301a8e0a50b = arg2_ma1a49301a8e0a50b.below();

         for (Direction local7_6_ma1a49301a8e0a50b : Direction.Plane.HORIZONTAL) {
            BlockState local8_7_ma1a49301a8e0a50b = arg1_ma1a49301a8e0a50b.getBlockState(local5_4_ma1a49301a8e0a50b.relative(local7_6_ma1a49301a8e0a50b));
            FluidState local9_8_ma1a49301a8e0a50b = arg1_ma1a49301a8e0a50b.getFluidState(local5_4_ma1a49301a8e0a50b.relative(local7_6_ma1a49301a8e0a50b));
            if (local9_8_ma1a49301a8e0a50b.is(FluidTags.WATER) || local8_7_ma1a49301a8e0a50b.is(Blocks.FROSTED_ICE)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   protected void tick(
      BlockState arg0_m5778d67b61a4250b, ServerLevel arg1_m5778d67b61a4250b, BlockPos arg2_m5778d67b61a4250b, RandomSource arg3_m5778d67b61a4250b
   ) {
      if (!arg0_m5778d67b61a4250b.canSurvive(arg1_m5778d67b61a4250b, arg2_m5778d67b61a4250b)) {
         arg1_m5778d67b61a4250b.destroyBlock(arg2_m5778d67b61a4250b, true);
      }
   }

   @Override
   public MapCodec<SugarCaneBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma16f5d9166ac8714, BlockGetter arg1_ma16f5d9166ac8714, BlockPos arg2_ma16f5d9166ac8714, CollisionContext arg3_ma16f5d9166ac8714
   ) {
      return SHAPE;
   }
}
