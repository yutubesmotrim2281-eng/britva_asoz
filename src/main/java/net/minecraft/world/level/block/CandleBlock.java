package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CandleBlock extends AbstractCandleBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<CandleBlock> CODEC = simpleCodec(CandleBlock::new);
   public static final int MIN_CANDLES = 1;
   public static final int MAX_CANDLES = 4;
   public static final IntegerProperty CANDLES = BlockStateProperties.CANDLES;
   public static final BooleanProperty LIT = AbstractCandleBlock.LIT;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final ToIntFunction<BlockState> LIGHT_EMISSION = arg0_m96f2f60be1238a60 -> arg0_m96f2f60be1238a60.getValue(LIT)
      ? 3 * arg0_m96f2f60be1238a60.getValue(CANDLES)
      : 0;
   private static final Int2ObjectMap<List<Vec3>> PARTICLE_OFFSETS = Util.make(
      () -> {
         Int2ObjectMap<List<Vec3>> local0_0_m1ec3f891d8c6e067 = new Int2ObjectOpenHashMap<>();
         local0_0_m1ec3f891d8c6e067.defaultReturnValue(ImmutableList.of());
         local0_0_m1ec3f891d8c6e067.put(1, ImmutableList.of(new Vec3(0.5, 0.5, 0.5)));
         local0_0_m1ec3f891d8c6e067.put(2, ImmutableList.of(new Vec3(0.375, 0.44, 0.5), new Vec3(0.625, 0.5, 0.44)));
         local0_0_m1ec3f891d8c6e067.put(3, ImmutableList.of(new Vec3(0.5, 0.313, 0.625), new Vec3(0.375, 0.44, 0.5), new Vec3(0.56, 0.5, 0.44)));
         local0_0_m1ec3f891d8c6e067.put(
            4, ImmutableList.of(new Vec3(0.44, 0.313, 0.56), new Vec3(0.625, 0.44, 0.56), new Vec3(0.375, 0.44, 0.375), new Vec3(0.56, 0.5, 0.375))
         );
         return Int2ObjectMaps.unmodifiable(local0_0_m1ec3f891d8c6e067);
      }
   );
   private static final VoxelShape ONE_AABB = Block.box(7.0, 0.0, 7.0, 9.0, 6.0, 9.0);
   private static final VoxelShape TWO_AABB = Block.box(5.0, 0.0, 6.0, 11.0, 6.0, 9.0);
   private static final VoxelShape THREE_AABB = Block.box(5.0, 0.0, 6.0, 10.0, 6.0, 11.0);
   private static final VoxelShape FOUR_AABB = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 10.0);

   public CandleBlock(BlockBehaviour.Properties arg0_me38d4acce4ca838d) {
      super(arg0_me38d4acce4ca838d);
      this.registerDefaultState(this.stateDefinition.any().setValue(CANDLES, 1).setValue(LIT, false).setValue(WATERLOGGED, false));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m273d94e809acc860) {
      BlockState local2_1_m273d94e809acc860 = arg0_m273d94e809acc860.getLevel().getBlockState(arg0_m273d94e809acc860.getClickedPos());
      if (local2_1_m273d94e809acc860.is(this)) {
         return local2_1_m273d94e809acc860.cycle(CANDLES);
      }

      FluidState local3_3_m273d94e809acc860 = arg0_m273d94e809acc860.getLevel().getFluidState(arg0_m273d94e809acc860.getClickedPos());
      boolean local4_6_m273d94e809acc860 = local3_3_m273d94e809acc860.getType() == Fluids.WATER;
      return super.getStateForPlacement(arg0_m273d94e809acc860).setValue(WATERLOGGED, local4_6_m273d94e809acc860);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_me5ee8e492b62ba6a, BlockGetter arg1_me5ee8e492b62ba6a, BlockPos arg2_me5ee8e492b62ba6a, CollisionContext arg3_me5ee8e492b62ba6a
   ) {
      switch (arg0_me5ee8e492b62ba6a.getValue(CANDLES)) {
         case 1:
         default:
            return ONE_AABB;
         case 2:
            return TWO_AABB;
         case 3:
            return THREE_AABB;
         case 4:
            return FOUR_AABB;
      }
   }

   @Override
   public MapCodec<CandleBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb97716b442ff27d0) {
      arg0_mb97716b442ff27d0.add(CANDLES, LIT, WATERLOGGED);
   }

   @Override
   protected Iterable<Vec3> getParticleOffsets(BlockState arg0_m75b0bc2e99faa604) {
      return PARTICLE_OFFSETS.get(arg0_m75b0bc2e99faa604.getValue(CANDLES).intValue());
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m91d4c79e556f1fd2,
      BlockState arg1_m91d4c79e556f1fd2,
      Level arg2_m91d4c79e556f1fd2,
      BlockPos arg3_m91d4c79e556f1fd2,
      Player arg4_m91d4c79e556f1fd2,
      InteractionHand arg5_m91d4c79e556f1fd2,
      BlockHitResult arg6_m91d4c79e556f1fd2
   ) {
      if (arg0_m91d4c79e556f1fd2.isEmpty() && arg4_m91d4c79e556f1fd2.getAbilities().mayBuild && arg1_m91d4c79e556f1fd2.getValue(LIT)) {
         extinguish(arg4_m91d4c79e556f1fd2, arg1_m91d4c79e556f1fd2, arg2_m91d4c79e556f1fd2, arg3_m91d4c79e556f1fd2);
         return InteractionResult.SUCCESS;
      } else {
         return super.useItemOn(
            arg0_m91d4c79e556f1fd2,
            arg1_m91d4c79e556f1fd2,
            arg2_m91d4c79e556f1fd2,
            arg3_m91d4c79e556f1fd2,
            arg4_m91d4c79e556f1fd2,
            arg5_m91d4c79e556f1fd2,
            arg6_m91d4c79e556f1fd2
         );
      }
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_mb99f92f4cdd69f39, BlockPlaceContext arg1_mb99f92f4cdd69f39) {
      return !arg1_mb99f92f4cdd69f39.isSecondaryUseActive()
            && arg1_mb99f92f4cdd69f39.getItemInHand().getItem() == this.asItem()
            && arg0_mb99f92f4cdd69f39.getValue(CANDLES) < 4
         ? true
         : super.canBeReplaced(arg0_mb99f92f4cdd69f39, arg1_mb99f92f4cdd69f39);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mf2fb08630ea07e95,
      LevelReader arg1_mf2fb08630ea07e95,
      ScheduledTickAccess arg2_mf2fb08630ea07e95,
      BlockPos arg3_mf2fb08630ea07e95,
      Direction arg4_mf2fb08630ea07e95,
      BlockPos arg5_mf2fb08630ea07e95,
      BlockState arg6_mf2fb08630ea07e95,
      RandomSource arg7_mf2fb08630ea07e95
   ) {
      if (arg0_mf2fb08630ea07e95.getValue(WATERLOGGED)) {
         arg2_mf2fb08630ea07e95.scheduleTick(arg3_mf2fb08630ea07e95, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mf2fb08630ea07e95));
      }

      return super.updateShape(
         arg0_mf2fb08630ea07e95,
         arg1_mf2fb08630ea07e95,
         arg2_mf2fb08630ea07e95,
         arg3_mf2fb08630ea07e95,
         arg4_mf2fb08630ea07e95,
         arg5_mf2fb08630ea07e95,
         arg6_mf2fb08630ea07e95,
         arg7_mf2fb08630ea07e95
      );
   }

   @Override
   protected boolean canSurvive(BlockState arg0_mcc4abbb3b414dc46, LevelReader arg1_mcc4abbb3b414dc46, BlockPos arg2_mcc4abbb3b414dc46) {
      return Block.canSupportCenter(arg1_mcc4abbb3b414dc46, arg2_mcc4abbb3b414dc46.below(), Direction.UP);
   }

   @Override
   public boolean placeLiquid(
      LevelAccessor arg0_m46b169d515e65381, BlockPos arg1_m46b169d515e65381, BlockState arg2_m46b169d515e65381, FluidState arg3_m46b169d515e65381
   ) {
      if (!arg2_m46b169d515e65381.getValue(WATERLOGGED) && arg3_m46b169d515e65381.getType() == Fluids.WATER) {
         BlockState local5_1_m46b169d515e65381 = arg2_m46b169d515e65381.setValue(WATERLOGGED, true);
         if (arg2_m46b169d515e65381.getValue(LIT)) {
            extinguish(null, local5_1_m46b169d515e65381, arg0_m46b169d515e65381, arg1_m46b169d515e65381);
         } else {
            arg0_m46b169d515e65381.setBlock(arg1_m46b169d515e65381, local5_1_m46b169d515e65381, 3);
         }

         arg0_m46b169d515e65381.scheduleTick(
            arg1_m46b169d515e65381, arg3_m46b169d515e65381.getType(), arg3_m46b169d515e65381.getType().getTickDelay(arg0_m46b169d515e65381)
         );
         return true;
      } else {
         return false;
      }
   }

   public static boolean canLight(BlockState arg0_m1cdd67ffd894e501) {
      return arg0_m1cdd67ffd894e501.is(
            BlockTags.CANDLES, arg0_m0fc1708564418a69 -> arg0_m0fc1708564418a69.hasProperty(LIT) && arg0_m0fc1708564418a69.hasProperty(WATERLOGGED)
         )
         && !arg0_m1cdd67ffd894e501.getValue(LIT)
         && !arg0_m1cdd67ffd894e501.getValue(WATERLOGGED);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m542e16f06d794e26) {
      return arg0_m542e16f06d794e26.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m542e16f06d794e26);
   }

   @Override
   protected boolean canBeLit(BlockState arg0_mbbf8957ad9e17485) {
      return !arg0_mbbf8957ad9e17485.getValue(WATERLOGGED) && super.canBeLit(arg0_mbbf8957ad9e17485);
   }
}
