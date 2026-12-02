package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.ArrayUtils;

public class BedBlock extends HorizontalDirectionalBlock implements EntityBlock {
   public static final MapCodec<BedBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mba2a136e98ad70b7 -> arg0_mba2a136e98ad70b7.group(DyeColor.CODEC.fieldOf("color").forGetter(BedBlock::getColor), propertiesCodec())
         .apply(arg0_mba2a136e98ad70b7, BedBlock::new)
   );
   public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
   public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
   protected static final int HEIGHT = 9;
   protected static final VoxelShape BASE = Block.box(0.0, 3.0, 0.0, 16.0, 9.0, 16.0);
   private static final int LEG_WIDTH = 3;
   protected static final VoxelShape LEG_NORTH_WEST = Block.box(0.0, 0.0, 0.0, 3.0, 3.0, 3.0);
   protected static final VoxelShape LEG_SOUTH_WEST = Block.box(0.0, 0.0, 13.0, 3.0, 3.0, 16.0);
   protected static final VoxelShape LEG_NORTH_EAST = Block.box(13.0, 0.0, 0.0, 16.0, 3.0, 3.0);
   protected static final VoxelShape LEG_SOUTH_EAST = Block.box(13.0, 0.0, 13.0, 16.0, 3.0, 16.0);
   protected static final VoxelShape NORTH_SHAPE = Shapes.or(BASE, LEG_NORTH_WEST, LEG_NORTH_EAST);
   protected static final VoxelShape SOUTH_SHAPE = Shapes.or(BASE, LEG_SOUTH_WEST, LEG_SOUTH_EAST);
   protected static final VoxelShape WEST_SHAPE = Shapes.or(BASE, LEG_NORTH_WEST, LEG_SOUTH_WEST);
   protected static final VoxelShape EAST_SHAPE = Shapes.or(BASE, LEG_NORTH_EAST, LEG_SOUTH_EAST);
   private final DyeColor color;

   private static Direction getNeighbourDirection(BedPart arg0_m31017abbef7ed937, Direction arg1_m31017abbef7ed937) {
      return arg0_m31017abbef7ed937 == BedPart.FOOT ? arg1_m31017abbef7ed937 : arg1_m31017abbef7ed937.getOpposite();
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m2c6982fef3484b10, BlockGetter arg1_m2c6982fef3484b10, BlockPos arg2_m2c6982fef3484b10, CollisionContext arg3_m2c6982fef3484b10
   ) {
      Direction local5_1_m2c6982fef3484b10 = getConnectedDirection(arg0_m2c6982fef3484b10).getOpposite();
      switch (local5_1_m2c6982fef3484b10) {
         case NORTH:
            return NORTH_SHAPE;
         case SOUTH:
            return SOUTH_SHAPE;
         case WEST:
            return WEST_SHAPE;
         default:
            return EAST_SHAPE;
      }
   }

   public BedBlock(DyeColor arg0_m851f36be89f42a10, BlockBehaviour.Properties arg1_m851f36be89f42a10) {
      super(arg1_m851f36be89f42a10);
      this.color = arg0_m851f36be89f42a10;
      this.registerDefaultState(this.stateDefinition.any().setValue(PART, BedPart.FOOT).setValue(OCCUPIED, false));
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m21a778d44906f1ed) {
      Direction local2_1_m21a778d44906f1ed = arg0_m21a778d44906f1ed.getHorizontalDirection();
      BlockPos local3_2_m21a778d44906f1ed = arg0_m21a778d44906f1ed.getClickedPos();
      BlockPos local4_3_m21a778d44906f1ed = local3_2_m21a778d44906f1ed.relative(local2_1_m21a778d44906f1ed);
      Level local5_4_m21a778d44906f1ed = arg0_m21a778d44906f1ed.getLevel();
      return local5_4_m21a778d44906f1ed.getBlockState(local4_3_m21a778d44906f1ed).canBeReplaced(arg0_m21a778d44906f1ed)
            && local5_4_m21a778d44906f1ed.getWorldBorder().isWithinBounds(local4_3_m21a778d44906f1ed)
         ? this.defaultBlockState().setValue(FACING, local2_1_m21a778d44906f1ed)
         : null;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m519e95bd810943e6, BlockState arg1_m519e95bd810943e6) {
      return new BedBlockEntity(arg0_m519e95bd810943e6, arg1_m519e95bd810943e6, this.color);
   }

   @Override
   public MapCodec<BedBlock> codec() {
      return CODEC;
   }

   private static int[][] bedAboveStandUpOffsets(Direction arg0_mc0bf43a538d058ac) {
      return new int[][]{{0, 0}, {-arg0_mc0bf43a538d058ac.getStepX(), -arg0_mc0bf43a538d058ac.getStepZ()}};
   }

   public static DoubleBlockCombiner.BlockType getBlockType(BlockState arg0_mbcdcadf9bae8fef2) {
      BedPart local1_1_mbcdcadf9bae8fef2 = arg0_mbcdcadf9bae8fef2.getValue(PART);
      return local1_1_mbcdcadf9bae8fef2 == BedPart.HEAD ? DoubleBlockCombiner.BlockType.FIRST : DoubleBlockCombiner.BlockType.SECOND;
   }

   @Nullable
   public static Direction getBedOrientation(BlockGetter arg0_mb8555fa0fd759bb0, BlockPos arg1_mb8555fa0fd759bb0) {
      BlockState local2_1_mb8555fa0fd759bb0 = arg0_mb8555fa0fd759bb0.getBlockState(arg1_mb8555fa0fd759bb0);
      return local2_1_mb8555fa0fd759bb0.getBlock() instanceof BedBlock ? local2_1_mb8555fa0fd759bb0.getValue(FACING) : null;
   }

   @Override
   public void setPlacedBy(
      Level arg0_mc8488d873922dbc9,
      BlockPos arg1_mc8488d873922dbc9,
      BlockState arg2_mc8488d873922dbc9,
      @Nullable LivingEntity arg3_mc8488d873922dbc9,
      ItemStack arg4_mc8488d873922dbc9
   ) {
      super.setPlacedBy(arg0_mc8488d873922dbc9, arg1_mc8488d873922dbc9, arg2_mc8488d873922dbc9, arg3_mc8488d873922dbc9, arg4_mc8488d873922dbc9);
      if (!arg0_mc8488d873922dbc9.isClientSide) {
         BlockPos local6_1_mc8488d873922dbc9 = arg1_mc8488d873922dbc9.relative(arg2_mc8488d873922dbc9.getValue(FACING));
         arg0_mc8488d873922dbc9.setBlock(local6_1_mc8488d873922dbc9, arg2_mc8488d873922dbc9.setValue(PART, BedPart.HEAD), 3);
         arg0_mc8488d873922dbc9.blockUpdated(arg1_mc8488d873922dbc9, Blocks.AIR);
         arg2_mc8488d873922dbc9.updateNeighbourShapes(arg0_mc8488d873922dbc9, arg1_mc8488d873922dbc9, 3);
      }
   }

   public DyeColor getColor() {
      return this.color;
   }

   @Override
   public void updateEntityMovementAfterFallOn(BlockGetter arg0_m04e08d618b0eaceb, Entity arg1_m04e08d618b0eaceb) {
      if (arg1_m04e08d618b0eaceb.isSuppressingBounce()) {
         super.updateEntityMovementAfterFallOn(arg0_m04e08d618b0eaceb, arg1_m04e08d618b0eaceb);
      } else {
         this.bounceUp(arg1_m04e08d618b0eaceb);
      }
   }

   private static int[][] bedStandUpOffsets(Direction arg0_mb5c1d61d231814ab, Direction arg1_mb5c1d61d231814ab) {
      return ArrayUtils.addAll(bedSurroundStandUpOffsets(arg0_mb5c1d61d231814ab, arg1_mb5c1d61d231814ab), bedAboveStandUpOffsets(arg0_mb5c1d61d231814ab));
   }

   private void bounceUp(Entity arg0_mbb685da7b31a640a) {
      Vec3 local2_1_mbb685da7b31a640a = arg0_mbb685da7b31a640a.getDeltaMovement();
      if (local2_1_mbb685da7b31a640a.y < 0.0) {
         double local3_4_mbb685da7b31a640a = arg0_mbb685da7b31a640a instanceof LivingEntity ? 1.0 : 0.8;
         arg0_mbb685da7b31a640a.setDeltaMovement(
            local2_1_mbb685da7b31a640a.x, -local2_1_mbb685da7b31a640a.y * 0.66F * local3_4_mbb685da7b31a640a, local2_1_mbb685da7b31a640a.z
         );
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_ma5f15a077f2d65c4,
      LevelReader arg1_ma5f15a077f2d65c4,
      ScheduledTickAccess arg2_ma5f15a077f2d65c4,
      BlockPos arg3_ma5f15a077f2d65c4,
      Direction arg4_ma5f15a077f2d65c4,
      BlockPos arg5_ma5f15a077f2d65c4,
      BlockState arg6_ma5f15a077f2d65c4,
      RandomSource arg7_ma5f15a077f2d65c4
   ) {
      if (arg4_ma5f15a077f2d65c4 != getNeighbourDirection(arg0_ma5f15a077f2d65c4.getValue(PART), arg0_ma5f15a077f2d65c4.getValue(FACING))) {
         return super.updateShape(
            arg0_ma5f15a077f2d65c4,
            arg1_ma5f15a077f2d65c4,
            arg2_ma5f15a077f2d65c4,
            arg3_ma5f15a077f2d65c4,
            arg4_ma5f15a077f2d65c4,
            arg5_ma5f15a077f2d65c4,
            arg6_ma5f15a077f2d65c4,
            arg7_ma5f15a077f2d65c4
         );
      } else {
         return arg6_ma5f15a077f2d65c4.is(this) && arg6_ma5f15a077f2d65c4.getValue(PART) != arg0_ma5f15a077f2d65c4.getValue(PART)
            ? arg0_ma5f15a077f2d65c4.setValue(OCCUPIED, arg6_ma5f15a077f2d65c4.getValue(OCCUPIED))
            : Blocks.AIR.defaultBlockState();
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m781e2fd39bfc5347, PathComputationType arg1_m781e2fd39bfc5347) {
      return false;
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m1baafae70493f684, BlockPos arg1_m1baafae70493f684, BlockState arg2_m1baafae70493f684, Player arg3_m1baafae70493f684
   ) {
      if (!arg0_m1baafae70493f684.isClientSide && arg3_m1baafae70493f684.isCreative()) {
         BedPart local5_1_m1baafae70493f684 = arg2_m1baafae70493f684.getValue(PART);
         if (local5_1_m1baafae70493f684 == BedPart.FOOT) {
            BlockPos local6_2_m1baafae70493f684 = arg1_m1baafae70493f684.relative(
               getNeighbourDirection(local5_1_m1baafae70493f684, arg2_m1baafae70493f684.getValue(FACING))
            );
            BlockState local7_3_m1baafae70493f684 = arg0_m1baafae70493f684.getBlockState(local6_2_m1baafae70493f684);
            if (local7_3_m1baafae70493f684.is(this) && local7_3_m1baafae70493f684.getValue(PART) == BedPart.HEAD) {
               arg0_m1baafae70493f684.setBlock(local6_2_m1baafae70493f684, Blocks.AIR.defaultBlockState(), 35);
               arg0_m1baafae70493f684.levelEvent(arg3_m1baafae70493f684, 2001, local6_2_m1baafae70493f684, Block.getId(local7_3_m1baafae70493f684));
            }
         }
      }

      return super.playerWillDestroy(arg0_m1baafae70493f684, arg1_m1baafae70493f684, arg2_m1baafae70493f684, arg3_m1baafae70493f684);
   }

   public static boolean canSetSpawn(Level arg0_m1d36f89fdff87f7f) {
      return arg0_m1d36f89fdff87f7f.dimensionType().bedWorks();
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m836885229925961c) {
      arg0_m836885229925961c.add(FACING, PART, OCCUPIED);
   }

   @Override
   protected long getSeed(BlockState arg0_mfe601b47803493bd, BlockPos arg1_mfe601b47803493bd) {
      BlockPos local3_3_mfe601b47803493bd = arg1_mfe601b47803493bd.relative(
         arg0_mfe601b47803493bd.getValue(FACING), arg0_mfe601b47803493bd.getValue(PART) == BedPart.HEAD ? 0 : 1
      );
      return Mth.getSeed(local3_3_mfe601b47803493bd.getX(), arg1_mfe601b47803493bd.getY(), local3_3_mfe601b47803493bd.getZ());
   }

   private static Optional<Vec3> findStandUpPositionAtOffset(
      EntityType<?> arg0_m11033123a56f06b7,
      CollisionGetter arg1_m11033123a56f06b7,
      BlockPos arg2_m11033123a56f06b7,
      int[][] arg3_m11033123a56f06b7,
      boolean arg4_m11033123a56f06b7
   ) {
      BlockPos.MutableBlockPos local5_1_m11033123a56f06b7 = new BlockPos.MutableBlockPos();

      for (int[] local9_3_m11033123a56f06b7 : arg3_m11033123a56f06b7) {
         local5_1_m11033123a56f06b7.set(
            arg2_m11033123a56f06b7.getX() + local9_3_m11033123a56f06b7[0],
            arg2_m11033123a56f06b7.getY(),
            arg2_m11033123a56f06b7.getZ() + local9_3_m11033123a56f06b7[1]
         );
         Vec3 local10_4_m11033123a56f06b7 = DismountHelper.findSafeDismountLocation(
            arg0_m11033123a56f06b7, arg1_m11033123a56f06b7, local5_1_m11033123a56f06b7, arg4_m11033123a56f06b7
         );
         if (local10_4_m11033123a56f06b7 != null) {
            return Optional.of(local10_4_m11033123a56f06b7);
         }
      }

      return Optional.empty();
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m517e9d36487598bd,
      Level arg1_m517e9d36487598bd,
      BlockPos arg2_m517e9d36487598bd,
      Player arg3_m517e9d36487598bd,
      BlockHitResult arg4_m517e9d36487598bd
   ) {
      if (arg1_m517e9d36487598bd.isClientSide) {
         return InteractionResult.SUCCESS_SERVER;
      }

      if (arg0_m517e9d36487598bd.getValue(PART) != BedPart.HEAD) {
         arg2_m517e9d36487598bd = arg2_m517e9d36487598bd.relative(arg0_m517e9d36487598bd.getValue(FACING));
         arg0_m517e9d36487598bd = arg1_m517e9d36487598bd.getBlockState(arg2_m517e9d36487598bd);
         if (!arg0_m517e9d36487598bd.is(this)) {
            return InteractionResult.CONSUME;
         }
      }

      if (!canSetSpawn(arg1_m517e9d36487598bd)) {
         arg1_m517e9d36487598bd.removeBlock(arg2_m517e9d36487598bd, false);
         BlockPos local6_3_m517e9d36487598bd = arg2_m517e9d36487598bd.relative(arg0_m517e9d36487598bd.getValue(FACING).getOpposite());
         if (arg1_m517e9d36487598bd.getBlockState(local6_3_m517e9d36487598bd).is(this)) {
            arg1_m517e9d36487598bd.removeBlock(local6_3_m517e9d36487598bd, false);
         }

         Vec3 local7_5_m517e9d36487598bd = arg2_m517e9d36487598bd.getCenter();
         arg1_m517e9d36487598bd.explode(
            null,
            arg1_m517e9d36487598bd.damageSources().badRespawnPointExplosion(local7_5_m517e9d36487598bd),
            null,
            local7_5_m517e9d36487598bd,
            5.0F,
            true,
            Level.ExplosionInteraction.BLOCK
         );
         return InteractionResult.SUCCESS_SERVER;
      } else if (arg0_m517e9d36487598bd.getValue(OCCUPIED)) {
         if (!this.kickVillagerOutOfBed(arg1_m517e9d36487598bd, arg2_m517e9d36487598bd)) {
            arg3_m517e9d36487598bd.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
         }

         return InteractionResult.SUCCESS_SERVER;
      } else {
         arg3_m517e9d36487598bd.startSleepInBed(arg2_m517e9d36487598bd).ifLeft(arg1_me778591bf6940919 -> {
            if (arg1_me778591bf6940919.getMessage() != null) {
               arg3_m517e9d36487598bd.displayClientMessage(arg1_me778591bf6940919.getMessage(), true);
            }
         });
         return InteractionResult.SUCCESS_SERVER;
      }
   }

   private static boolean isBunkBed(BlockGetter arg0_ma6556ca9bccdbe6d, BlockPos arg1_ma6556ca9bccdbe6d) {
      return arg0_ma6556ca9bccdbe6d.getBlockState(arg1_ma6556ca9bccdbe6d.below()).getBlock() instanceof BedBlock;
   }

   private static Optional<Vec3> findBunkBedStandUpPosition(
      EntityType<?> arg0_m6ca32c92f4a1078b,
      CollisionGetter arg1_m6ca32c92f4a1078b,
      BlockPos arg2_m6ca32c92f4a1078b,
      Direction arg3_m6ca32c92f4a1078b,
      Direction arg4_m6ca32c92f4a1078b
   ) {
      int[][] local5_1_m6ca32c92f4a1078b = bedSurroundStandUpOffsets(arg3_m6ca32c92f4a1078b, arg4_m6ca32c92f4a1078b);
      Optional<Vec3> local6_2_m6ca32c92f4a1078b = findStandUpPositionAtOffset(
         arg0_m6ca32c92f4a1078b, arg1_m6ca32c92f4a1078b, arg2_m6ca32c92f4a1078b, local5_1_m6ca32c92f4a1078b, true
      );
      if (local6_2_m6ca32c92f4a1078b.isPresent()) {
         return local6_2_m6ca32c92f4a1078b;
      }

      BlockPos local7_4_m6ca32c92f4a1078b = arg2_m6ca32c92f4a1078b.below();
      Optional<Vec3> local8_5_m6ca32c92f4a1078b = findStandUpPositionAtOffset(
         arg0_m6ca32c92f4a1078b, arg1_m6ca32c92f4a1078b, local7_4_m6ca32c92f4a1078b, local5_1_m6ca32c92f4a1078b, true
      );
      if (local8_5_m6ca32c92f4a1078b.isPresent()) {
         return local8_5_m6ca32c92f4a1078b;
      }

      int[][] local9_7_m6ca32c92f4a1078b = bedAboveStandUpOffsets(arg3_m6ca32c92f4a1078b);
      Optional<Vec3> local10_8_m6ca32c92f4a1078b = findStandUpPositionAtOffset(
         arg0_m6ca32c92f4a1078b, arg1_m6ca32c92f4a1078b, arg2_m6ca32c92f4a1078b, local9_7_m6ca32c92f4a1078b, true
      );
      if (local10_8_m6ca32c92f4a1078b.isPresent()) {
         return local10_8_m6ca32c92f4a1078b;
      }

      Optional<Vec3> local11_10_m6ca32c92f4a1078b = findStandUpPositionAtOffset(
         arg0_m6ca32c92f4a1078b, arg1_m6ca32c92f4a1078b, arg2_m6ca32c92f4a1078b, local5_1_m6ca32c92f4a1078b, false
      );
      if (local11_10_m6ca32c92f4a1078b.isPresent()) {
         return local11_10_m6ca32c92f4a1078b;
      }

      Optional<Vec3> local12_12_m6ca32c92f4a1078b = findStandUpPositionAtOffset(
         arg0_m6ca32c92f4a1078b, arg1_m6ca32c92f4a1078b, local7_4_m6ca32c92f4a1078b, local5_1_m6ca32c92f4a1078b, false
      );
      return local12_12_m6ca32c92f4a1078b.isPresent()
         ? local12_12_m6ca32c92f4a1078b
         : findStandUpPositionAtOffset(arg0_m6ca32c92f4a1078b, arg1_m6ca32c92f4a1078b, arg2_m6ca32c92f4a1078b, local9_7_m6ca32c92f4a1078b, false);
   }

   @Override
   public void fallOn(
      Level arg0_m98482c2e709a7874,
      BlockState arg1_m98482c2e709a7874,
      BlockPos arg2_m98482c2e709a7874,
      Entity arg3_m98482c2e709a7874,
      float arg4_m98482c2e709a7874
   ) {
      super.fallOn(arg0_m98482c2e709a7874, arg1_m98482c2e709a7874, arg2_m98482c2e709a7874, arg3_m98482c2e709a7874, arg4_m98482c2e709a7874 * 0.5F);
   }

   public static Direction getConnectedDirection(BlockState arg0_m46af603555d6fdba) {
      Direction local1_1_m46af603555d6fdba = arg0_m46af603555d6fdba.getValue(FACING);
      return arg0_m46af603555d6fdba.getValue(PART) == BedPart.HEAD ? local1_1_m46af603555d6fdba.getOpposite() : local1_1_m46af603555d6fdba;
   }

   private static int[][] bedSurroundStandUpOffsets(Direction arg0_m44bc64b474877244, Direction arg1_m44bc64b474877244) {
      return new int[][]{
         {arg1_m44bc64b474877244.getStepX(), arg1_m44bc64b474877244.getStepZ()},
         {arg1_m44bc64b474877244.getStepX() - arg0_m44bc64b474877244.getStepX(), arg1_m44bc64b474877244.getStepZ() - arg0_m44bc64b474877244.getStepZ()},
         {arg1_m44bc64b474877244.getStepX() - arg0_m44bc64b474877244.getStepX() * 2, arg1_m44bc64b474877244.getStepZ() - arg0_m44bc64b474877244.getStepZ() * 2},
         {-arg0_m44bc64b474877244.getStepX() * 2, -arg0_m44bc64b474877244.getStepZ() * 2},
         {
               -arg1_m44bc64b474877244.getStepX() - arg0_m44bc64b474877244.getStepX() * 2,
               -arg1_m44bc64b474877244.getStepZ() - arg0_m44bc64b474877244.getStepZ() * 2
         },
         {-arg1_m44bc64b474877244.getStepX() - arg0_m44bc64b474877244.getStepX(), -arg1_m44bc64b474877244.getStepZ() - arg0_m44bc64b474877244.getStepZ()},
         {-arg1_m44bc64b474877244.getStepX(), -arg1_m44bc64b474877244.getStepZ()},
         {-arg1_m44bc64b474877244.getStepX() + arg0_m44bc64b474877244.getStepX(), -arg1_m44bc64b474877244.getStepZ() + arg0_m44bc64b474877244.getStepZ()},
         {arg0_m44bc64b474877244.getStepX(), arg0_m44bc64b474877244.getStepZ()},
         {arg1_m44bc64b474877244.getStepX() + arg0_m44bc64b474877244.getStepX(), arg1_m44bc64b474877244.getStepZ() + arg0_m44bc64b474877244.getStepZ()}
      };
   }

   private boolean kickVillagerOutOfBed(Level arg0_md3e11430d850b281, BlockPos arg1_md3e11430d850b281) {
      List<Villager> local3_1_md3e11430d850b281 = arg0_md3e11430d850b281.getEntitiesOfClass(
         Villager.class, new AABB(arg1_md3e11430d850b281), LivingEntity::isSleeping
      );
      if (local3_1_md3e11430d850b281.isEmpty()) {
         return false;
      }

      local3_1_md3e11430d850b281.get(0).stopSleeping();
      return true;
   }

   public static Optional<Vec3> findStandUpPosition(
      EntityType<?> arg0_m5036aa26104a32eb,
      CollisionGetter arg1_m5036aa26104a32eb,
      BlockPos arg2_m5036aa26104a32eb,
      Direction arg3_m5036aa26104a32eb,
      float arg4_m5036aa26104a32eb
   ) {
      Direction local5_1_m5036aa26104a32eb = arg3_m5036aa26104a32eb.getClockWise();
      Direction local6_4_m5036aa26104a32eb = local5_1_m5036aa26104a32eb.isFacingAngle(arg4_m5036aa26104a32eb)
         ? local5_1_m5036aa26104a32eb.getOpposite()
         : local5_1_m5036aa26104a32eb;
      if (isBunkBed(arg1_m5036aa26104a32eb, arg2_m5036aa26104a32eb)) {
         return findBunkBedStandUpPosition(
            arg0_m5036aa26104a32eb, arg1_m5036aa26104a32eb, arg2_m5036aa26104a32eb, arg3_m5036aa26104a32eb, local6_4_m5036aa26104a32eb
         );
      }

      int[][] local7_6_m5036aa26104a32eb = bedStandUpOffsets(arg3_m5036aa26104a32eb, local6_4_m5036aa26104a32eb);
      Optional<Vec3> local8_7_m5036aa26104a32eb = findStandUpPositionAtOffset(
         arg0_m5036aa26104a32eb, arg1_m5036aa26104a32eb, arg2_m5036aa26104a32eb, local7_6_m5036aa26104a32eb, true
      );
      return local8_7_m5036aa26104a32eb.isPresent()
         ? local8_7_m5036aa26104a32eb
         : findStandUpPositionAtOffset(arg0_m5036aa26104a32eb, arg1_m5036aa26104a32eb, arg2_m5036aa26104a32eb, local7_6_m5036aa26104a32eb, false);
   }
}
