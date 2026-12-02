package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoralPlantBlock extends BaseCoralPlantTypeBlock {
   public static final MapCodec<CoralPlantBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1bfb6b5bca4e34ab -> arg0_m1bfb6b5bca4e34ab.group(
            CoralBlock.DEAD_CORAL_FIELD.forGetter(arg0_m97ac2fb58cbefd34 -> arg0_m97ac2fb58cbefd34.deadBlock), propertiesCodec()
         )
         .apply(arg0_m1bfb6b5bca4e34ab, CoralPlantBlock::new)
   );
   private final Block deadBlock;
   protected static final float AABB_OFFSET = 6.0F;
   protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 15.0, 14.0);

   @Override
   protected BlockState updateShape(
      BlockState arg0_mb86b3a11fa86f1a4,
      LevelReader arg1_mb86b3a11fa86f1a4,
      ScheduledTickAccess arg2_mb86b3a11fa86f1a4,
      BlockPos arg3_mb86b3a11fa86f1a4,
      Direction arg4_mb86b3a11fa86f1a4,
      BlockPos arg5_mb86b3a11fa86f1a4,
      BlockState arg6_mb86b3a11fa86f1a4,
      RandomSource arg7_mb86b3a11fa86f1a4
   ) {
      if (arg4_mb86b3a11fa86f1a4 == Direction.DOWN && !arg0_mb86b3a11fa86f1a4.canSurvive(arg1_mb86b3a11fa86f1a4, arg3_mb86b3a11fa86f1a4)) {
         return Blocks.AIR.defaultBlockState();
      }

      this.tryScheduleDieTick(arg0_mb86b3a11fa86f1a4, arg1_mb86b3a11fa86f1a4, arg2_mb86b3a11fa86f1a4, arg7_mb86b3a11fa86f1a4, arg3_mb86b3a11fa86f1a4);
      if (arg0_mb86b3a11fa86f1a4.getValue(WATERLOGGED)) {
         arg2_mb86b3a11fa86f1a4.scheduleTick(arg3_mb86b3a11fa86f1a4, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mb86b3a11fa86f1a4));
      }

      return super.updateShape(
         arg0_mb86b3a11fa86f1a4,
         arg1_mb86b3a11fa86f1a4,
         arg2_mb86b3a11fa86f1a4,
         arg3_mb86b3a11fa86f1a4,
         arg4_mb86b3a11fa86f1a4,
         arg5_mb86b3a11fa86f1a4,
         arg6_mb86b3a11fa86f1a4,
         arg7_mb86b3a11fa86f1a4
      );
   }

   protected CoralPlantBlock(Block arg0_m173c3489ac673cf4, BlockBehaviour.Properties arg1_m173c3489ac673cf4) {
      super(arg1_m173c3489ac673cf4);
      this.deadBlock = arg0_m173c3489ac673cf4;
   }

   @Override
   public MapCodec<CoralPlantBlock> codec() {
      return CODEC;
   }

   @Override
   protected void tick(
      BlockState arg0_m106612ef258679e9, ServerLevel arg1_m106612ef258679e9, BlockPos arg2_m106612ef258679e9, RandomSource arg3_m106612ef258679e9
   ) {
      if (!scanForWater(arg0_m106612ef258679e9, arg1_m106612ef258679e9, arg2_m106612ef258679e9)) {
         arg1_m106612ef258679e9.setBlock(arg2_m106612ef258679e9, this.deadBlock.defaultBlockState().setValue(WATERLOGGED, false), 2);
      }
   }

   @Override
   protected void onPlace(
      BlockState arg0_mcebe3b6480f60606,
      Level arg1_mcebe3b6480f60606,
      BlockPos arg2_mcebe3b6480f60606,
      BlockState arg3_mcebe3b6480f60606,
      boolean arg4_mcebe3b6480f60606
   ) {
      this.tryScheduleDieTick(arg0_mcebe3b6480f60606, arg1_mcebe3b6480f60606, arg1_mcebe3b6480f60606, arg1_mcebe3b6480f60606.random, arg2_mcebe3b6480f60606);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m55829acb58d68a1c, BlockGetter arg1_m55829acb58d68a1c, BlockPos arg2_m55829acb58d68a1c, CollisionContext arg3_m55829acb58d68a1c
   ) {
      return SHAPE;
   }
}
