package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MultifaceBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<MultifaceBlock> CODEC = simpleCodec(MultifaceBlock::new);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final float AABB_OFFSET = 1.0F;
   private static final VoxelShape UP_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
   private static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
   private static final VoxelShape EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
   private static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
   private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION;
   private static final Map<Direction, VoxelShape> SHAPE_BY_DIRECTION = Util.make(Maps.newEnumMap(Direction.class), arg0_mc91b302e3c523d7f -> {
      arg0_mc91b302e3c523d7f.put(Direction.NORTH, NORTH_AABB);
      arg0_mc91b302e3c523d7f.put(Direction.EAST, EAST_AABB);
      arg0_mc91b302e3c523d7f.put(Direction.SOUTH, SOUTH_AABB);
      arg0_mc91b302e3c523d7f.put(Direction.WEST, WEST_AABB);
      arg0_mc91b302e3c523d7f.put(Direction.UP, UP_AABB);
      arg0_mc91b302e3c523d7f.put(Direction.DOWN, DOWN_AABB);
   });
   protected static final Direction[] DIRECTIONS = Direction.values();
   private final ImmutableMap<BlockState, VoxelShape> shapesCache;
   private final boolean canRotate;
   private final boolean canMirrorX;
   private final boolean canMirrorZ;

   protected static boolean hasAnyFace(BlockState arg0_m765b7c77c7653065) {
      for (Direction local4_2_m765b7c77c7653065 : DIRECTIONS) {
         if (hasFace(arg0_m765b7c77c7653065, local4_2_m765b7c77c7653065)) {
            return true;
         }
      }

      return false;
   }

   @Override
   protected MapCodec<? extends MultifaceBlock> codec() {
      return CODEC;
   }

   public static Set<Direction> availableFaces(BlockState arg0_m707d764d596bdff0) {
      if (!(arg0_m707d764d596bdff0.getBlock() instanceof MultifaceBlock)) {
         return Set.of();
      }

      Set<Direction> local1_2_m707d764d596bdff0 = EnumSet.noneOf(Direction.class);

      for (Direction local5_4_m707d764d596bdff0 : Direction.values()) {
         if (hasFace(arg0_m707d764d596bdff0, local5_4_m707d764d596bdff0)) {
            local1_2_m707d764d596bdff0.add(local5_4_m707d764d596bdff0);
         }
      }

      return local1_2_m707d764d596bdff0;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m764f4c5f84569469) {
      for (Direction local5_2_m764f4c5f84569469 : DIRECTIONS) {
         if (this.isFaceSupported(local5_2_m764f4c5f84569469)) {
            arg0_m764f4c5f84569469.add(getFaceProperty(local5_2_m764f4c5f84569469));
         }
      }

      arg0_m764f4c5f84569469.add(WATERLOGGED);
   }

   public static boolean canAttachTo(BlockGetter arg0_m2441c3092a98cf4f, BlockPos arg1_m2441c3092a98cf4f, Direction arg2_m2441c3092a98cf4f) {
      BlockPos local3_1_m2441c3092a98cf4f = arg1_m2441c3092a98cf4f.relative(arg2_m2441c3092a98cf4f);
      BlockState local4_2_m2441c3092a98cf4f = arg0_m2441c3092a98cf4f.getBlockState(local3_1_m2441c3092a98cf4f);
      return canAttachTo(arg0_m2441c3092a98cf4f, arg2_m2441c3092a98cf4f, local3_1_m2441c3092a98cf4f, local4_2_m2441c3092a98cf4f);
   }

   public static Set<Direction> unpack(byte arg0_m6446722f411e86eb) {
      Set<Direction> local1_1_m6446722f411e86eb = EnumSet.noneOf(Direction.class);

      for (Direction local5_3_m6446722f411e86eb : Direction.values()) {
         if ((arg0_m6446722f411e86eb & (byte)(1 << local5_3_m6446722f411e86eb.ordinal())) > 0) {
            local1_1_m6446722f411e86eb.add(local5_3_m6446722f411e86eb);
         }
      }

      return local1_1_m6446722f411e86eb;
   }

   private BlockState mapDirections(BlockState arg0_mfba8d39cbaf866fa, Function<Direction, Direction> arg1_mfba8d39cbaf866fa) {
      BlockState local3_1_mfba8d39cbaf866fa = arg0_mfba8d39cbaf866fa;

      for (Direction local7_3_mfba8d39cbaf866fa : DIRECTIONS) {
         if (this.isFaceSupported(local7_3_mfba8d39cbaf866fa)) {
            local3_1_mfba8d39cbaf866fa = local3_1_mfba8d39cbaf866fa.setValue(
               getFaceProperty(arg1_mfba8d39cbaf866fa.apply(local7_3_mfba8d39cbaf866fa)),
               arg0_mfba8d39cbaf866fa.getValue(getFaceProperty(local7_3_mfba8d39cbaf866fa))
            );
         }
      }

      return local3_1_mfba8d39cbaf866fa;
   }

   public static boolean hasFace(BlockState arg0_m13e1f7cc35f2af95, Direction arg1_m13e1f7cc35f2af95) {
      BooleanProperty local2_1_m13e1f7cc35f2af95 = getFaceProperty(arg1_m13e1f7cc35f2af95);
      return arg0_m13e1f7cc35f2af95.getValueOrElse(local2_1_m13e1f7cc35f2af95, false);
   }

   @Nullable
   public BlockState getStateForPlacement(
      BlockState arg0_m1d5e76fb06f07440, BlockGetter arg1_m1d5e76fb06f07440, BlockPos arg2_m1d5e76fb06f07440, Direction arg3_m1d5e76fb06f07440
   ) {
      if (!this.isValidStateForPlacement(arg1_m1d5e76fb06f07440, arg0_m1d5e76fb06f07440, arg2_m1d5e76fb06f07440, arg3_m1d5e76fb06f07440)) {
         return null;
      }

      BlockState local5_2_m1d5e76fb06f07440;
      if (arg0_m1d5e76fb06f07440.is(this)) {
         local5_2_m1d5e76fb06f07440 = arg0_m1d5e76fb06f07440;
      } else if (arg0_m1d5e76fb06f07440.getFluidState().isSourceOfType(Fluids.WATER)) {
         local5_2_m1d5e76fb06f07440 = this.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
      } else {
         local5_2_m1d5e76fb06f07440 = this.defaultBlockState();
      }

      return local5_2_m1d5e76fb06f07440.setValue(getFaceProperty(arg3_m1d5e76fb06f07440), true);
   }

   public MultifaceBlock(BlockBehaviour.Properties arg0_m38f037746dbe068d) {
      super(arg0_m38f037746dbe068d);
      this.registerDefaultState(getDefaultMultifaceState(this.stateDefinition));
      this.shapesCache = this.getShapeForEachState(MultifaceBlock::calculateMultifaceShape);
      this.canRotate = Direction.Plane.HORIZONTAL.stream().allMatch(this::isFaceSupported);
      this.canMirrorX = Direction.Plane.HORIZONTAL.stream().filter(Direction.Axis.X).filter(this::isFaceSupported).count() % 2L == 0L;
      this.canMirrorZ = Direction.Plane.HORIZONTAL.stream().filter(Direction.Axis.Z).filter(this::isFaceSupported).count() % 2L == 0L;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mf2f3954cc1f59555, BlockGetter arg1_mf2f3954cc1f59555, BlockPos arg2_mf2f3954cc1f59555, CollisionContext arg3_mf2f3954cc1f59555
   ) {
      return this.shapesCache.get(arg0_mf2f3954cc1f59555);
   }

   private static BlockState getDefaultMultifaceState(StateDefinition<Block, BlockState> arg0_mca7d5f049e037012) {
      BlockState local1_1_mca7d5f049e037012 = arg0_mca7d5f049e037012.any().setValue(WATERLOGGED, false);

      for (BooleanProperty local3_3_mca7d5f049e037012 : PROPERTY_BY_DIRECTION.values()) {
         local1_1_mca7d5f049e037012 = local1_1_mca7d5f049e037012.trySetValue(local3_3_mca7d5f049e037012, false);
      }

      return local1_1_mca7d5f049e037012;
   }

   public static byte pack(Collection<Direction> arg0_m60298a7a24ad217e) {
      byte local1_1_m60298a7a24ad217e = 0;

      for (Direction local3_3_m60298a7a24ad217e : arg0_m60298a7a24ad217e) {
         local1_1_m60298a7a24ad217e = (byte)(local1_1_m60298a7a24ad217e | 1 << local3_3_m60298a7a24ad217e.ordinal());
      }

      return local1_1_m60298a7a24ad217e;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m3a3fccdaf89532cf) {
      Level local2_1_m3a3fccdaf89532cf = arg0_m3a3fccdaf89532cf.getLevel();
      BlockPos local3_2_m3a3fccdaf89532cf = arg0_m3a3fccdaf89532cf.getClickedPos();
      BlockState local4_3_m3a3fccdaf89532cf = local2_1_m3a3fccdaf89532cf.getBlockState(local3_2_m3a3fccdaf89532cf);
      return Arrays.stream(arg0_m3a3fccdaf89532cf.getNearestLookingDirections())
         .map(
            arg3_m004c333e016d8b78 -> this.getStateForPlacement(
               local4_3_m3a3fccdaf89532cf, local2_1_m3a3fccdaf89532cf, local3_2_m3a3fccdaf89532cf, arg3_m004c333e016d8b78
            )
         )
         .filter(Objects::nonNull)
         .findFirst()
         .orElse(null);
   }

   public boolean isValidStateForPlacement(
      BlockGetter arg0_m42191aaaacc49513, BlockState arg1_m42191aaaacc49513, BlockPos arg2_m42191aaaacc49513, Direction arg3_m42191aaaacc49513
   ) {
      if (!this.isFaceSupported(arg3_m42191aaaacc49513) || arg1_m42191aaaacc49513.is(this) && hasFace(arg1_m42191aaaacc49513, arg3_m42191aaaacc49513)) {
         return false;
      }

      BlockPos local5_2_m42191aaaacc49513 = arg2_m42191aaaacc49513.relative(arg3_m42191aaaacc49513);
      return canAttachTo(
         arg0_m42191aaaacc49513, arg3_m42191aaaacc49513, local5_2_m42191aaaacc49513, arg0_m42191aaaacc49513.getBlockState(local5_2_m42191aaaacc49513)
      );
   }

   public static boolean canAttachTo(
      BlockGetter arg0_mb1fc9d68658b42a2, Direction arg1_mb1fc9d68658b42a2, BlockPos arg2_mb1fc9d68658b42a2, BlockState arg3_mb1fc9d68658b42a2
   ) {
      return Block.isFaceFull(arg3_mb1fc9d68658b42a2.getBlockSupportShape(arg0_mb1fc9d68658b42a2, arg2_mb1fc9d68658b42a2), arg1_mb1fc9d68658b42a2.getOpposite())
         || Block.isFaceFull(arg3_mb1fc9d68658b42a2.getCollisionShape(arg0_mb1fc9d68658b42a2, arg2_mb1fc9d68658b42a2), arg1_mb1fc9d68658b42a2.getOpposite());
   }

   public static BooleanProperty getFaceProperty(Direction arg0_m2130ff0c757c3f5c) {
      return PROPERTY_BY_DIRECTION.get(arg0_m2130ff0c757c3f5c);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m23698ac3e4d970d5,
      LevelReader arg1_m23698ac3e4d970d5,
      ScheduledTickAccess arg2_m23698ac3e4d970d5,
      BlockPos arg3_m23698ac3e4d970d5,
      Direction arg4_m23698ac3e4d970d5,
      BlockPos arg5_m23698ac3e4d970d5,
      BlockState arg6_m23698ac3e4d970d5,
      RandomSource arg7_m23698ac3e4d970d5
   ) {
      if (arg0_m23698ac3e4d970d5.getValue(WATERLOGGED)) {
         arg2_m23698ac3e4d970d5.scheduleTick(arg3_m23698ac3e4d970d5, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m23698ac3e4d970d5));
      }

      if (!hasAnyFace(arg0_m23698ac3e4d970d5)) {
         return this.getFluidState(arg0_m23698ac3e4d970d5).createLegacyBlock();
      } else {
         return hasFace(arg0_m23698ac3e4d970d5, arg4_m23698ac3e4d970d5)
               && !canAttachTo(arg1_m23698ac3e4d970d5, arg4_m23698ac3e4d970d5, arg5_m23698ac3e4d970d5, arg6_m23698ac3e4d970d5)
            ? removeFace(arg0_m23698ac3e4d970d5, getFaceProperty(arg4_m23698ac3e4d970d5))
            : arg0_m23698ac3e4d970d5;
      }
   }

   private static BlockState removeFace(BlockState arg0_mebe91a672eb1800e, BooleanProperty arg1_mebe91a672eb1800e) {
      BlockState local2_1_mebe91a672eb1800e = arg0_mebe91a672eb1800e.setValue(arg1_mebe91a672eb1800e, false);
      return hasAnyFace(local2_1_mebe91a672eb1800e) ? local2_1_mebe91a672eb1800e : Blocks.AIR.defaultBlockState();
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m26358e7417c93d92) {
      return arg0_m26358e7417c93d92.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m26358e7417c93d92);
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_m96c4075e6d88c72a, BlockPlaceContext arg1_m96c4075e6d88c72a) {
      return !arg1_m96c4075e6d88c72a.getItemInHand().is(this.asItem()) || hasAnyVacantFace(arg0_m96c4075e6d88c72a);
   }

   private static boolean hasAnyVacantFace(BlockState arg0_mb930c463b93f84ce) {
      for (Direction local4_2_mb930c463b93f84ce : DIRECTIONS) {
         if (!hasFace(arg0_mb930c463b93f84ce, local4_2_mb930c463b93f84ce)) {
            return true;
         }
      }

      return false;
   }

   @Override
   protected BlockState mirror(BlockState arg0_me74e99b9b7ed03b4, Mirror arg1_me74e99b9b7ed03b4) {
      if (arg1_me74e99b9b7ed03b4 == Mirror.FRONT_BACK && !this.canMirrorX) {
         return arg0_me74e99b9b7ed03b4;
      } else {
         return arg1_me74e99b9b7ed03b4 == Mirror.LEFT_RIGHT && !this.canMirrorZ
            ? arg0_me74e99b9b7ed03b4
            : this.mapDirections(arg0_me74e99b9b7ed03b4, arg1_me74e99b9b7ed03b4::mirror);
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_mc83053de59185c3b, Rotation arg1_mc83053de59185c3b) {
      return !this.canRotate ? arg0_mc83053de59185c3b : this.mapDirections(arg0_mc83053de59185c3b, arg1_mc83053de59185c3b::rotate);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m6bb24cb549b7207b, LevelReader arg1_m6bb24cb549b7207b, BlockPos arg2_m6bb24cb549b7207b) {
      boolean local4_1_m6bb24cb549b7207b = false;

      for (Direction local8_3_m6bb24cb549b7207b : DIRECTIONS) {
         if (hasFace(arg0_m6bb24cb549b7207b, local8_3_m6bb24cb549b7207b)) {
            if (!canAttachTo(arg1_m6bb24cb549b7207b, arg2_m6bb24cb549b7207b, local8_3_m6bb24cb549b7207b)) {
               return false;
            }

            local4_1_m6bb24cb549b7207b = true;
         }
      }

      return local4_1_m6bb24cb549b7207b;
   }

   protected boolean isFaceSupported(Direction arg0_mfae498c42f7a43a4) {
      return true;
   }

   private static VoxelShape calculateMultifaceShape(BlockState arg0_m9469859bc7968c1b) {
      VoxelShape local1_1_m9469859bc7968c1b = Shapes.empty();

      for (Direction local5_3_m9469859bc7968c1b : DIRECTIONS) {
         if (hasFace(arg0_m9469859bc7968c1b, local5_3_m9469859bc7968c1b)) {
            local1_1_m9469859bc7968c1b = Shapes.or(local1_1_m9469859bc7968c1b, SHAPE_BY_DIRECTION.get(local5_3_m9469859bc7968c1b));
         }
      }

      return local1_1_m9469859bc7968c1b.isEmpty() ? Shapes.block() : local1_1_m9469859bc7968c1b;
   }
}
