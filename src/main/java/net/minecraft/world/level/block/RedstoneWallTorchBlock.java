package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RedstoneWallTorchBlock extends RedstoneTorchBlock {
   public static final MapCodec<RedstoneWallTorchBlock> CODEC = simpleCodec(RedstoneWallTorchBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   @Override
   protected boolean canSurvive(BlockState arg0_m387ba6cffdca1743, LevelReader arg1_m387ba6cffdca1743, BlockPos arg2_m387ba6cffdca1743) {
      return WallTorchBlock.canSurvive(arg1_m387ba6cffdca1743, arg2_m387ba6cffdca1743, arg0_m387ba6cffdca1743.getValue(FACING));
   }

   protected RedstoneWallTorchBlock(BlockBehaviour.Properties arg0_ma6d5f4173d81e634) {
      super(arg0_ma6d5f4173d81e634);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, true));
   }

   @Nullable
   @Override
   protected Orientation randomOrientation(Level arg0_md8440db9f441e62b, BlockState arg1_md8440db9f441e62b) {
      return ExperimentalRedstoneUtils.initialOrientation(arg0_md8440db9f441e62b, arg1_md8440db9f441e62b.getValue(FACING).getOpposite(), Direction.UP);
   }

   @Override
   protected int getSignal(
      BlockState arg0_mca50cf9dc11c9bcb, BlockGetter arg1_mca50cf9dc11c9bcb, BlockPos arg2_mca50cf9dc11c9bcb, Direction arg3_mca50cf9dc11c9bcb
   ) {
      return arg0_mca50cf9dc11c9bcb.getValue(LIT) && arg0_mca50cf9dc11c9bcb.getValue(FACING) != arg3_mca50cf9dc11c9bcb ? 15 : 0;
   }

   @Override
   public MapCodec<RedstoneWallTorchBlock> codec() {
      return CODEC;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mc4ed3e0204604188) {
      BlockState local2_1_mc4ed3e0204604188 = Blocks.WALL_TORCH.getStateForPlacement(arg0_mc4ed3e0204604188);
      return local2_1_mc4ed3e0204604188 == null ? null : this.defaultBlockState().setValue(FACING, local2_1_mc4ed3e0204604188.getValue(FACING));
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m00feefd2d18ede1b, BlockGetter arg1_m00feefd2d18ede1b, BlockPos arg2_m00feefd2d18ede1b, CollisionContext arg3_m00feefd2d18ede1b
   ) {
      return WallTorchBlock.getShape(arg0_m00feefd2d18ede1b);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m751035c54b9e455f,
      LevelReader arg1_m751035c54b9e455f,
      ScheduledTickAccess arg2_m751035c54b9e455f,
      BlockPos arg3_m751035c54b9e455f,
      Direction arg4_m751035c54b9e455f,
      BlockPos arg5_m751035c54b9e455f,
      BlockState arg6_m751035c54b9e455f,
      RandomSource arg7_m751035c54b9e455f
   ) {
      return arg4_m751035c54b9e455f.getOpposite() == arg0_m751035c54b9e455f.getValue(FACING)
            && !arg0_m751035c54b9e455f.canSurvive(arg1_m751035c54b9e455f, arg3_m751035c54b9e455f)
         ? Blocks.AIR.defaultBlockState()
         : arg0_m751035c54b9e455f;
   }

   @Override
   public void animateTick(
      BlockState arg0_mfdc9a1ee49fa0aac, Level arg1_mfdc9a1ee49fa0aac, BlockPos arg2_mfdc9a1ee49fa0aac, RandomSource arg3_mfdc9a1ee49fa0aac
   ) {
      if (arg0_mfdc9a1ee49fa0aac.getValue(LIT)) {
         Direction local5_1_mfdc9a1ee49fa0aac = arg0_mfdc9a1ee49fa0aac.getValue(FACING).getOpposite();
         double local6_2_mfdc9a1ee49fa0aac = 0.27;
         double local8_3_mfdc9a1ee49fa0aac = arg2_mfdc9a1ee49fa0aac.getX()
            + 0.5
            + (arg3_mfdc9a1ee49fa0aac.nextDouble() - 0.5) * 0.2
            + 0.27 * local5_1_mfdc9a1ee49fa0aac.getStepX();
         double local10_4_mfdc9a1ee49fa0aac = arg2_mfdc9a1ee49fa0aac.getY() + 0.7 + (arg3_mfdc9a1ee49fa0aac.nextDouble() - 0.5) * 0.2 + 0.22;
         double local12_5_mfdc9a1ee49fa0aac = arg2_mfdc9a1ee49fa0aac.getZ()
            + 0.5
            + (arg3_mfdc9a1ee49fa0aac.nextDouble() - 0.5) * 0.2
            + 0.27 * local5_1_mfdc9a1ee49fa0aac.getStepZ();
         arg1_mfdc9a1ee49fa0aac.addParticle(
            DustParticleOptions.REDSTONE, local8_3_mfdc9a1ee49fa0aac, local10_4_mfdc9a1ee49fa0aac, local12_5_mfdc9a1ee49fa0aac, 0.0, 0.0, 0.0
         );
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mfd52d737ecffeec7) {
      arg0_mfd52d737ecffeec7.add(FACING, LIT);
   }

   @Override
   protected BlockState rotate(BlockState arg0_m27e0667bd4ef8743, Rotation arg1_m27e0667bd4ef8743) {
      return arg0_m27e0667bd4ef8743.setValue(FACING, arg1_m27e0667bd4ef8743.rotate(arg0_m27e0667bd4ef8743.getValue(FACING)));
   }

   @Override
   protected boolean hasNeighborSignal(Level arg0_m4516ad7bcf9ded2b, BlockPos arg1_m4516ad7bcf9ded2b, BlockState arg2_m4516ad7bcf9ded2b) {
      Direction local4_1_m4516ad7bcf9ded2b = arg2_m4516ad7bcf9ded2b.getValue(FACING).getOpposite();
      return arg0_m4516ad7bcf9ded2b.hasSignal(arg1_m4516ad7bcf9ded2b.relative(local4_1_m4516ad7bcf9ded2b), local4_1_m4516ad7bcf9ded2b);
   }

   @Override
   protected BlockState mirror(BlockState arg0_ma8d6559613c5afae, Mirror arg1_ma8d6559613c5afae) {
      return arg0_ma8d6559613c5afae.rotate(arg1_ma8d6559613c5afae.getRotation(arg0_ma8d6559613c5afae.getValue(FACING)));
   }
}
