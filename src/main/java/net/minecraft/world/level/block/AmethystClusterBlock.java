package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AmethystClusterBlock extends AmethystBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<AmethystClusterBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8f736ae150586768 -> arg0_m8f736ae150586768.group(
            Codec.FLOAT.fieldOf("height").forGetter(arg0_m0aac56bb40cbfb10 -> arg0_m0aac56bb40cbfb10.height),
            Codec.FLOAT.fieldOf("aabb_offset").forGetter(arg0_m860703417b8082fd -> arg0_m860703417b8082fd.aabbOffset),
            propertiesCodec()
         )
         .apply(arg0_m8f736ae150586768, AmethystClusterBlock::new)
   );
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
   private final float height;
   private final float aabbOffset;
   protected final VoxelShape northAabb;
   protected final VoxelShape southAabb;
   protected final VoxelShape eastAabb;
   protected final VoxelShape westAabb;
   protected final VoxelShape upAabb;
   protected final VoxelShape downAabb;

   @Override
   protected boolean canSurvive(BlockState arg0_m502fe3c550166a5d, LevelReader arg1_m502fe3c550166a5d, BlockPos arg2_m502fe3c550166a5d) {
      Direction local4_1_m502fe3c550166a5d = arg0_m502fe3c550166a5d.getValue(FACING);
      BlockPos local5_2_m502fe3c550166a5d = arg2_m502fe3c550166a5d.relative(local4_1_m502fe3c550166a5d.getOpposite());
      return arg1_m502fe3c550166a5d.getBlockState(local5_2_m502fe3c550166a5d)
         .isFaceSturdy(arg1_m502fe3c550166a5d, local5_2_m502fe3c550166a5d, local4_1_m502fe3c550166a5d);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m00f02338d30f719e,
      LevelReader arg1_m00f02338d30f719e,
      ScheduledTickAccess arg2_m00f02338d30f719e,
      BlockPos arg3_m00f02338d30f719e,
      Direction arg4_m00f02338d30f719e,
      BlockPos arg5_m00f02338d30f719e,
      BlockState arg6_m00f02338d30f719e,
      RandomSource arg7_m00f02338d30f719e
   ) {
      if (arg0_m00f02338d30f719e.getValue(WATERLOGGED)) {
         arg2_m00f02338d30f719e.scheduleTick(arg3_m00f02338d30f719e, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m00f02338d30f719e));
      }

      return arg4_m00f02338d30f719e == arg0_m00f02338d30f719e.getValue(FACING).getOpposite()
            && !arg0_m00f02338d30f719e.canSurvive(arg1_m00f02338d30f719e, arg3_m00f02338d30f719e)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m00f02338d30f719e,
            arg1_m00f02338d30f719e,
            arg2_m00f02338d30f719e,
            arg3_m00f02338d30f719e,
            arg4_m00f02338d30f719e,
            arg5_m00f02338d30f719e,
            arg6_m00f02338d30f719e,
            arg7_m00f02338d30f719e
         );
   }

   @Override
   protected BlockState mirror(BlockState arg0_mcb5f7569645d06f3, Mirror arg1_mcb5f7569645d06f3) {
      return arg0_mcb5f7569645d06f3.rotate(arg1_mcb5f7569645d06f3.getRotation(arg0_mcb5f7569645d06f3.getValue(FACING)));
   }

   public AmethystClusterBlock(float arg0_m4b80f2f428617b60, float arg1_m4b80f2f428617b60, BlockBehaviour.Properties arg2_m4b80f2f428617b60) {
      super(arg2_m4b80f2f428617b60);
      this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, false).setValue(FACING, Direction.UP));
      this.upAabb = Block.box(
         arg1_m4b80f2f428617b60, 0.0, arg1_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60, arg0_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60
      );
      this.downAabb = Block.box(
         arg1_m4b80f2f428617b60, 16.0F - arg0_m4b80f2f428617b60, arg1_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60, 16.0, 16.0F - arg1_m4b80f2f428617b60
      );
      this.northAabb = Block.box(
         arg1_m4b80f2f428617b60, arg1_m4b80f2f428617b60, 16.0F - arg0_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60, 16.0
      );
      this.southAabb = Block.box(
         arg1_m4b80f2f428617b60, arg1_m4b80f2f428617b60, 0.0, 16.0F - arg1_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60, arg0_m4b80f2f428617b60
      );
      this.eastAabb = Block.box(
         0.0, arg1_m4b80f2f428617b60, arg1_m4b80f2f428617b60, arg0_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60
      );
      this.westAabb = Block.box(
         16.0F - arg0_m4b80f2f428617b60, arg1_m4b80f2f428617b60, arg1_m4b80f2f428617b60, 16.0, 16.0F - arg1_m4b80f2f428617b60, 16.0F - arg1_m4b80f2f428617b60
      );
      this.height = arg0_m4b80f2f428617b60;
      this.aabbOffset = arg1_m4b80f2f428617b60;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_me7b2ee11dd2ccd2b) {
      LevelAccessor local2_1_me7b2ee11dd2ccd2b = arg0_me7b2ee11dd2ccd2b.getLevel();
      BlockPos local3_2_me7b2ee11dd2ccd2b = arg0_me7b2ee11dd2ccd2b.getClickedPos();
      return this.defaultBlockState()
         .setValue(WATERLOGGED, local2_1_me7b2ee11dd2ccd2b.getFluidState(local3_2_me7b2ee11dd2ccd2b).getType() == Fluids.WATER)
         .setValue(FACING, arg0_me7b2ee11dd2ccd2b.getClickedFace());
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m1450c4fae9edd2ad, BlockGetter arg1_m1450c4fae9edd2ad, BlockPos arg2_m1450c4fae9edd2ad, CollisionContext arg3_m1450c4fae9edd2ad
   ) {
      Direction local5_1_m1450c4fae9edd2ad = arg0_m1450c4fae9edd2ad.getValue(FACING);
      switch (local5_1_m1450c4fae9edd2ad) {
         case NORTH:
            return this.northAabb;
         case SOUTH:
            return this.southAabb;
         case EAST:
            return this.eastAabb;
         case WEST:
            return this.westAabb;
         case DOWN:
            return this.downAabb;
         case UP:
         default:
            return this.upAabb;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_md5bde1278516e6fa) {
      arg0_md5bde1278516e6fa.add(WATERLOGGED, FACING);
   }

   @Override
   protected BlockState rotate(BlockState arg0_ma69680093cb463fe, Rotation arg1_ma69680093cb463fe) {
      return arg0_ma69680093cb463fe.setValue(FACING, arg1_ma69680093cb463fe.rotate(arg0_ma69680093cb463fe.getValue(FACING)));
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m6384ce39d6d33d41) {
      return arg0_m6384ce39d6d33d41.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m6384ce39d6d33d41);
   }

   @Override
   public MapCodec<AmethystClusterBlock> codec() {
      return CODEC;
   }
}
