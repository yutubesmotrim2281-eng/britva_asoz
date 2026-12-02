package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;

public class LightningRodBlock extends RodBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<LightningRodBlock> CODEC = simpleCodec(LightningRodBlock::new);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final int ACTIVATION_TICKS = 8;
   public static final int RANGE = 128;
   private static final int SPARK_CYCLE = 200;

   @Override
   protected void onPlace(
      BlockState arg0_m900777f857c13bea,
      Level arg1_m900777f857c13bea,
      BlockPos arg2_m900777f857c13bea,
      BlockState arg3_m900777f857c13bea,
      boolean arg4_m900777f857c13bea
   ) {
      if (!arg0_m900777f857c13bea.is(arg3_m900777f857c13bea.getBlock())
         && arg0_m900777f857c13bea.getValue(POWERED)
         && !arg1_m900777f857c13bea.getBlockTicks().hasScheduledTick(arg2_m900777f857c13bea, this)) {
         arg1_m900777f857c13bea.setBlock(arg2_m900777f857c13bea, arg0_m900777f857c13bea.setValue(POWERED, false), 18);
      }
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_m1230c831364a7b88, BlockGetter arg1_m1230c831364a7b88, BlockPos arg2_m1230c831364a7b88, Direction arg3_m1230c831364a7b88
   ) {
      return arg0_m1230c831364a7b88.getValue(POWERED) && arg0_m1230c831364a7b88.getValue(FACING) == arg3_m1230c831364a7b88 ? 15 : 0;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m848957f80b3a663f) {
      FluidState local2_1_m848957f80b3a663f = arg0_m848957f80b3a663f.getLevel().getFluidState(arg0_m848957f80b3a663f.getClickedPos());
      boolean local3_4_m848957f80b3a663f = local2_1_m848957f80b3a663f.getType() == Fluids.WATER;
      return this.defaultBlockState().setValue(FACING, arg0_m848957f80b3a663f.getClickedFace()).setValue(WATERLOGGED, local3_4_m848957f80b3a663f);
   }

   @Override
   public void animateTick(
      BlockState arg0_m3254c27c12c7023b, Level arg1_m3254c27c12c7023b, BlockPos arg2_m3254c27c12c7023b, RandomSource arg3_m3254c27c12c7023b
   ) {
      if (arg1_m3254c27c12c7023b.isThundering()
         && arg1_m3254c27c12c7023b.random.nextInt(200) <= arg1_m3254c27c12c7023b.getGameTime() % 200L
         && arg2_m3254c27c12c7023b.getY()
            == arg1_m3254c27c12c7023b.getHeight(Heightmap.Types.WORLD_SURFACE, arg2_m3254c27c12c7023b.getX(), arg2_m3254c27c12c7023b.getZ()) - 1) {
         ParticleUtils.spawnParticlesAlongAxis(
            arg0_m3254c27c12c7023b.getValue(FACING).getAxis(),
            arg1_m3254c27c12c7023b,
            arg2_m3254c27c12c7023b,
            0.125,
            ParticleTypes.ELECTRIC_SPARK,
            UniformInt.of(1, 2)
         );
      }
   }

   @Override
   protected void onRemove(
      BlockState arg0_me400cbc445b44b18,
      Level arg1_me400cbc445b44b18,
      BlockPos arg2_me400cbc445b44b18,
      BlockState arg3_me400cbc445b44b18,
      boolean arg4_me400cbc445b44b18
   ) {
      if (!arg0_me400cbc445b44b18.is(arg3_me400cbc445b44b18.getBlock())) {
         if (arg0_me400cbc445b44b18.getValue(POWERED)) {
            this.updateNeighbours(arg0_me400cbc445b44b18, arg1_me400cbc445b44b18, arg2_me400cbc445b44b18);
         }

         super.onRemove(arg0_me400cbc445b44b18, arg1_me400cbc445b44b18, arg2_me400cbc445b44b18, arg3_me400cbc445b44b18, arg4_me400cbc445b44b18);
      }
   }

   @Override
   protected int getSignal(
      BlockState arg0_m888eab941b28dad6, BlockGetter arg1_m888eab941b28dad6, BlockPos arg2_m888eab941b28dad6, Direction arg3_m888eab941b28dad6
   ) {
      return arg0_m888eab941b28dad6.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m51bbd2bec6b7ab33) {
      return true;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mad00d0b63d8c467f) {
      arg0_mad00d0b63d8c467f.add(FACING, POWERED, WATERLOGGED);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_mf1052bc50e004b8d) {
      return arg0_mf1052bc50e004b8d.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_mf1052bc50e004b8d);
   }

   public LightningRodBlock(BlockBehaviour.Properties arg0_ma628b4b37cde0531) {
      super(arg0_ma628b4b37cde0531);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, false).setValue(POWERED, false));
   }

   @Override
   protected void tick(
      BlockState arg0_m47137b44e57017b1, ServerLevel arg1_m47137b44e57017b1, BlockPos arg2_m47137b44e57017b1, RandomSource arg3_m47137b44e57017b1
   ) {
      arg1_m47137b44e57017b1.setBlock(arg2_m47137b44e57017b1, arg0_m47137b44e57017b1.setValue(POWERED, false), 3);
      this.updateNeighbours(arg0_m47137b44e57017b1, arg1_m47137b44e57017b1, arg2_m47137b44e57017b1);
   }

   public void onLightningStrike(BlockState arg0_m0770f933f21d07b9, Level arg1_m0770f933f21d07b9, BlockPos arg2_m0770f933f21d07b9) {
      arg1_m0770f933f21d07b9.setBlock(arg2_m0770f933f21d07b9, arg0_m0770f933f21d07b9.setValue(POWERED, true), 3);
      this.updateNeighbours(arg0_m0770f933f21d07b9, arg1_m0770f933f21d07b9, arg2_m0770f933f21d07b9);
      arg1_m0770f933f21d07b9.scheduleTick(arg2_m0770f933f21d07b9, this, 8);
      arg1_m0770f933f21d07b9.levelEvent(3002, arg2_m0770f933f21d07b9, arg0_m0770f933f21d07b9.getValue(FACING).getAxis().ordinal());
   }

   @Override
   public MapCodec<LightningRodBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mfd397734214f0d5e,
      LevelReader arg1_mfd397734214f0d5e,
      ScheduledTickAccess arg2_mfd397734214f0d5e,
      BlockPos arg3_mfd397734214f0d5e,
      Direction arg4_mfd397734214f0d5e,
      BlockPos arg5_mfd397734214f0d5e,
      BlockState arg6_mfd397734214f0d5e,
      RandomSource arg7_mfd397734214f0d5e
   ) {
      if (arg0_mfd397734214f0d5e.getValue(WATERLOGGED)) {
         arg2_mfd397734214f0d5e.scheduleTick(arg3_mfd397734214f0d5e, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mfd397734214f0d5e));
      }

      return super.updateShape(
         arg0_mfd397734214f0d5e,
         arg1_mfd397734214f0d5e,
         arg2_mfd397734214f0d5e,
         arg3_mfd397734214f0d5e,
         arg4_mfd397734214f0d5e,
         arg5_mfd397734214f0d5e,
         arg6_mfd397734214f0d5e,
         arg7_mfd397734214f0d5e
      );
   }

   private void updateNeighbours(BlockState arg0_m6d99b7fbf61c85d9, Level arg1_m6d99b7fbf61c85d9, BlockPos arg2_m6d99b7fbf61c85d9) {
      Direction local4_1_m6d99b7fbf61c85d9 = arg0_m6d99b7fbf61c85d9.getValue(FACING).getOpposite();
      arg1_m6d99b7fbf61c85d9.updateNeighborsAt(
         arg2_m6d99b7fbf61c85d9.relative(local4_1_m6d99b7fbf61c85d9),
         this,
         ExperimentalRedstoneUtils.initialOrientation(arg1_m6d99b7fbf61c85d9, local4_1_m6d99b7fbf61c85d9, null)
      );
   }
}
