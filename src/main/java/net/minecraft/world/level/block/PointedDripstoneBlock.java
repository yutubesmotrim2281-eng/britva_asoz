package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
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
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PointedDripstoneBlock extends Block implements SimpleWaterloggedBlock, Fallable {
   public static final MapCodec<PointedDripstoneBlock> CODEC = simpleCodec(PointedDripstoneBlock::new);
   public static final EnumProperty<Direction> TIP_DIRECTION = BlockStateProperties.VERTICAL_DIRECTION;
   public static final EnumProperty<DripstoneThickness> THICKNESS = BlockStateProperties.DRIPSTONE_THICKNESS;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final int MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE = 11;
   private static final int DELAY_BEFORE_FALLING = 2;
   private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02F;
   private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK_IF_UNDER_LIQUID_SOURCE = 0.12F;
   private static final int MAX_SEARCH_LENGTH_BETWEEN_STALACTITE_TIP_AND_CAULDRON = 11;
   private static final float WATER_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.17578125F;
   private static final float LAVA_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.05859375F;
   private static final double MIN_TRIDENT_VELOCITY_TO_BREAK_DRIPSTONE = 0.6;
   private static final float STALACTITE_DAMAGE_PER_FALL_DISTANCE_AND_SIZE = 1.0F;
   private static final int STALACTITE_MAX_DAMAGE = 40;
   private static final int MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION = 6;
   private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.0F;
   private static final int STALAGMITE_FALL_DAMAGE_MODIFIER = 2;
   private static final float AVERAGE_DAYS_PER_GROWTH = 5.0F;
   private static final float GROWTH_PROBABILITY_PER_RANDOM_TICK = 0.011377778F;
   private static final int MAX_GROWTH_LENGTH = 7;
   private static final int MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING = 10;
   private static final float STALACTITE_DRIP_START_PIXEL = 0.6875F;
   private static final VoxelShape TIP_MERGE_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
   private static final VoxelShape TIP_SHAPE_UP = Block.box(5.0, 0.0, 5.0, 11.0, 11.0, 11.0);
   private static final VoxelShape TIP_SHAPE_DOWN = Block.box(5.0, 5.0, 5.0, 11.0, 16.0, 11.0);
   private static final VoxelShape FRUSTUM_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
   private static final VoxelShape MIDDLE_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
   private static final VoxelShape BASE_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);
   private static final float MAX_HORIZONTAL_OFFSET = 0.125F;
   private static final VoxelShape REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);

   private static void createMergedTips(BlockState arg0_md825e520afa623bc, LevelAccessor arg1_md825e520afa623bc, BlockPos arg2_md825e520afa623bc) {
      BlockPos local3_2_md825e520afa623bc;
      BlockPos local4_1_md825e520afa623bc;
      if (arg0_md825e520afa623bc.getValue(TIP_DIRECTION) == Direction.UP) {
         local4_1_md825e520afa623bc = arg2_md825e520afa623bc;
         local3_2_md825e520afa623bc = arg2_md825e520afa623bc.above();
      } else {
         local3_2_md825e520afa623bc = arg2_md825e520afa623bc;
         local4_1_md825e520afa623bc = arg2_md825e520afa623bc.below();
      }

      createDripstone(arg1_md825e520afa623bc, local3_2_md825e520afa623bc, Direction.DOWN, DripstoneThickness.TIP_MERGE);
      createDripstone(arg1_md825e520afa623bc, local4_1_md825e520afa623bc, Direction.UP, DripstoneThickness.TIP_MERGE);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_mab0d3106ae96578c) {
      return arg0_mab0d3106ae96578c.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_mab0d3106ae96578c);
   }

   @Override
   protected void randomTick(
      BlockState arg0_mf53e621ec484cca3, ServerLevel arg1_mf53e621ec484cca3, BlockPos arg2_mf53e621ec484cca3, RandomSource arg3_mf53e621ec484cca3
   ) {
      maybeTransferFluid(arg0_mf53e621ec484cca3, arg1_mf53e621ec484cca3, arg2_mf53e621ec484cca3, arg3_mf53e621ec484cca3.nextFloat());
      if (arg3_mf53e621ec484cca3.nextFloat() < 0.011377778F && isStalactiteStartPos(arg0_mf53e621ec484cca3, arg1_mf53e621ec484cca3, arg2_mf53e621ec484cca3)) {
         growStalactiteOrStalagmiteIfPossible(arg0_mf53e621ec484cca3, arg1_mf53e621ec484cca3, arg2_mf53e621ec484cca3, arg3_mf53e621ec484cca3);
      }
   }

   private static Optional<PointedDripstoneBlock.FluidInfo> getFluidAboveStalactite(
      Level arg0_m612b1d167da9ec99, BlockPos arg1_m612b1d167da9ec99, BlockState arg2_m612b1d167da9ec99
   ) {
      return !isStalactite(arg2_m612b1d167da9ec99)
         ? Optional.empty()
         : findRootBlock(arg0_m612b1d167da9ec99, arg1_m612b1d167da9ec99, arg2_m612b1d167da9ec99, 11).map(arg1_m17dc6623f10b110e -> {
            BlockPos local2_1_m17dc6623f10b110e = arg1_m17dc6623f10b110e.above();
            BlockState local3_2_m17dc6623f10b110e = arg0_m612b1d167da9ec99.getBlockState(local2_1_m17dc6623f10b110e);
            Fluid local4_3_m17dc6623f10b110e;
            if (local3_2_m17dc6623f10b110e.is(Blocks.MUD) && !arg0_m612b1d167da9ec99.dimensionType().ultraWarm()) {
               local4_3_m17dc6623f10b110e = Fluids.WATER;
            } else {
               local4_3_m17dc6623f10b110e = arg0_m612b1d167da9ec99.getFluidState(local2_1_m17dc6623f10b110e).getType();
            }

            return new PointedDripstoneBlock.FluidInfo(local2_1_m17dc6623f10b110e, local4_3_m17dc6623f10b110e, local3_2_m17dc6623f10b110e);
         });
   }

   private static boolean isTip(BlockState arg0_mdbed77fc2420faaa, boolean arg1_mdbed77fc2420faaa) {
      if (!arg0_mdbed77fc2420faaa.is(Blocks.POINTED_DRIPSTONE)) {
         return false;
      }

      DripstoneThickness local2_2_mdbed77fc2420faaa = arg0_mdbed77fc2420faaa.getValue(THICKNESS);
      return local2_2_mdbed77fc2420faaa == DripstoneThickness.TIP || arg1_mdbed77fc2420faaa && local2_2_mdbed77fc2420faaa == DripstoneThickness.TIP_MERGE;
   }

   @Override
   protected void onProjectileHit(
      Level arg0_me7b6febe6ec030e9, BlockState arg1_me7b6febe6ec030e9, BlockHitResult arg2_me7b6febe6ec030e9, Projectile arg3_me7b6febe6ec030e9
   ) {
      if (!arg0_me7b6febe6ec030e9.isClientSide) {
         BlockPos local5_1_me7b6febe6ec030e9 = arg2_me7b6febe6ec030e9.getBlockPos();
         if (arg0_me7b6febe6ec030e9 instanceof ServerLevel local6_2_me7b6febe6ec030e9
            && arg3_me7b6febe6ec030e9.mayInteract(local6_2_me7b6febe6ec030e9, local5_1_me7b6febe6ec030e9)
            && arg3_me7b6febe6ec030e9.mayBreak(local6_2_me7b6febe6ec030e9)
            && arg3_me7b6febe6ec030e9 instanceof ThrownTrident
            && arg3_me7b6febe6ec030e9.getDeltaMovement().length() > 0.6) {
            arg0_me7b6febe6ec030e9.destroyBlock(local5_1_me7b6febe6ec030e9, true);
         }
      }
   }

   @Nullable
   private static Direction calculateTipDirection(LevelReader arg0_m1656819239f1bc13, BlockPos arg1_m1656819239f1bc13, Direction arg2_m1656819239f1bc13) {
      Direction local3_1_m1656819239f1bc13;
      if (isValidPointedDripstonePlacement(arg0_m1656819239f1bc13, arg1_m1656819239f1bc13, arg2_m1656819239f1bc13)) {
         local3_1_m1656819239f1bc13 = arg2_m1656819239f1bc13;
      } else {
         if (!isValidPointedDripstonePlacement(arg0_m1656819239f1bc13, arg1_m1656819239f1bc13, arg2_m1656819239f1bc13.getOpposite())) {
            return null;
         }

         local3_1_m1656819239f1bc13 = arg2_m1656819239f1bc13.getOpposite();
      }

      return local3_1_m1656819239f1bc13;
   }

   public static Fluid getCauldronFillFluidType(ServerLevel arg0_m0333ffdc45017741, BlockPos arg1_m0333ffdc45017741) {
      return getFluidAboveStalactite(arg0_m0333ffdc45017741, arg1_m0333ffdc45017741, arg0_m0333ffdc45017741.getBlockState(arg1_m0333ffdc45017741))
         .map(arg0_mbe44ca8d4e4a6f85 -> arg0_mbe44ca8d4e4a6f85.fluid)
         .filter(PointedDripstoneBlock::canFillCauldron)
         .orElse(Fluids.EMPTY);
   }

   private static void createDripstone(
      LevelAccessor arg0_m1e90195f0203c5b1, BlockPos arg1_m1e90195f0203c5b1, Direction arg2_m1e90195f0203c5b1, DripstoneThickness arg3_m1e90195f0203c5b1
   ) {
      BlockState local4_3_m1e90195f0203c5b1 = Blocks.POINTED_DRIPSTONE
         .defaultBlockState()
         .setValue(TIP_DIRECTION, arg2_m1e90195f0203c5b1)
         .setValue(THICKNESS, arg3_m1e90195f0203c5b1)
         .setValue(WATERLOGGED, arg0_m1e90195f0203c5b1.getFluidState(arg1_m1e90195f0203c5b1).getType() == Fluids.WATER);
      arg0_m1e90195f0203c5b1.setBlock(arg1_m1e90195f0203c5b1, local4_3_m1e90195f0203c5b1, 3);
   }

   @Override
   protected void tick(
      BlockState arg0_m9b98bade0af2b40d, ServerLevel arg1_m9b98bade0af2b40d, BlockPos arg2_m9b98bade0af2b40d, RandomSource arg3_m9b98bade0af2b40d
   ) {
      if (isStalagmite(arg0_m9b98bade0af2b40d) && !this.canSurvive(arg0_m9b98bade0af2b40d, arg1_m9b98bade0af2b40d, arg2_m9b98bade0af2b40d)) {
         arg1_m9b98bade0af2b40d.destroyBlock(arg2_m9b98bade0af2b40d, true);
      } else {
         spawnFallingStalactite(arg0_m9b98bade0af2b40d, arg1_m9b98bade0af2b40d, arg2_m9b98bade0af2b40d);
      }
   }

   @Override
   protected boolean isCollisionShapeFullBlock(BlockState arg0_m2830d6ed36d8197b, BlockGetter arg1_m2830d6ed36d8197b, BlockPos arg2_m2830d6ed36d8197b) {
      return false;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m7e36f79a35e2b13f, BlockGetter arg1_m7e36f79a35e2b13f, BlockPos arg2_m7e36f79a35e2b13f, CollisionContext arg3_m7e36f79a35e2b13f
   ) {
      DripstoneThickness local5_1_m7e36f79a35e2b13f = arg0_m7e36f79a35e2b13f.getValue(THICKNESS);
      VoxelShape local6_2_m7e36f79a35e2b13f;
      if (local5_1_m7e36f79a35e2b13f == DripstoneThickness.TIP_MERGE) {
         local6_2_m7e36f79a35e2b13f = TIP_MERGE_SHAPE;
      } else if (local5_1_m7e36f79a35e2b13f == DripstoneThickness.TIP) {
         if (arg0_m7e36f79a35e2b13f.getValue(TIP_DIRECTION) == Direction.DOWN) {
            local6_2_m7e36f79a35e2b13f = TIP_SHAPE_DOWN;
         } else {
            local6_2_m7e36f79a35e2b13f = TIP_SHAPE_UP;
         }
      } else if (local5_1_m7e36f79a35e2b13f == DripstoneThickness.FRUSTUM) {
         local6_2_m7e36f79a35e2b13f = FRUSTUM_SHAPE;
      } else if (local5_1_m7e36f79a35e2b13f == DripstoneThickness.MIDDLE) {
         local6_2_m7e36f79a35e2b13f = MIDDLE_SHAPE;
      } else {
         local6_2_m7e36f79a35e2b13f = BASE_SHAPE;
      }

      Vec3 local7_13_m7e36f79a35e2b13f = arg0_m7e36f79a35e2b13f.getOffset(arg2_m7e36f79a35e2b13f);
      return local6_2_m7e36f79a35e2b13f.move(local7_13_m7e36f79a35e2b13f.x, 0.0, local7_13_m7e36f79a35e2b13f.z);
   }

   public static boolean canDrip(BlockState arg0_me21c0bcc84c9ee89) {
      return isStalactite(arg0_me21c0bcc84c9ee89)
         && arg0_me21c0bcc84c9ee89.getValue(THICKNESS) == DripstoneThickness.TIP
         && !arg0_me21c0bcc84c9ee89.getValue(WATERLOGGED);
   }

   private static boolean canFillCauldron(Fluid arg0_m9baa34cc8c01dd04) {
      return arg0_m9baa34cc8c01dd04 == Fluids.LAVA || arg0_m9baa34cc8c01dd04 == Fluids.WATER;
   }

   public PointedDripstoneBlock(BlockBehaviour.Properties arg0_m43330d1b70021af8) {
      super(arg0_m43330d1b70021af8);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(TIP_DIRECTION, Direction.UP).setValue(THICKNESS, DripstoneThickness.TIP).setValue(WATERLOGGED, false)
      );
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState arg0_m4cc85eeb6f51d7ba) {
      return Shapes.empty();
   }

   @Nullable
   private static BlockPos findFillableCauldronBelowStalactiteTip(Level arg0_m3e3e4cb9c2790b12, BlockPos arg1_m3e3e4cb9c2790b12, Fluid arg2_m3e3e4cb9c2790b12) {
      Predicate<BlockState> local3_1_m3e3e4cb9c2790b12 = arg1_m852c4633ddff5b87 -> arg1_m852c4633ddff5b87.getBlock() instanceof AbstractCauldronBlock
         && ((AbstractCauldronBlock)arg1_m852c4633ddff5b87.getBlock()).canReceiveStalactiteDrip(arg2_m3e3e4cb9c2790b12);
      BiPredicate<BlockPos, BlockState> local4_2_m3e3e4cb9c2790b12 = (arg1_m65e218fa53ccadce, arg2_m65e218fa53ccadce) -> canDripThrough(
         arg0_m3e3e4cb9c2790b12, arg1_m65e218fa53ccadce, arg2_m65e218fa53ccadce
      );
      return findBlockVertical(
            arg0_m3e3e4cb9c2790b12, arg1_m3e3e4cb9c2790b12, Direction.DOWN.getAxisDirection(), local4_2_m3e3e4cb9c2790b12, local3_1_m3e3e4cb9c2790b12, 11
         )
         .orElse(null);
   }

   private static boolean isStalagmite(BlockState arg0_mb5f138e53f2125fc) {
      return isPointedDripstoneWithDirection(arg0_mb5f138e53f2125fc, Direction.UP);
   }

   private static Optional<BlockPos> findBlockVertical(
      LevelAccessor arg0_m3ecda3d4e46fd719,
      BlockPos arg1_m3ecda3d4e46fd719,
      Direction.AxisDirection arg2_m3ecda3d4e46fd719,
      BiPredicate<BlockPos, BlockState> arg3_m3ecda3d4e46fd719,
      Predicate<BlockState> arg4_m3ecda3d4e46fd719,
      int arg5_m3ecda3d4e46fd719
   ) {
      Direction local6_1_m3ecda3d4e46fd719 = Direction.get(arg2_m3ecda3d4e46fd719, Direction.Axis.Y);
      BlockPos.MutableBlockPos local7_2_m3ecda3d4e46fd719 = arg1_m3ecda3d4e46fd719.mutable();

      for (int local8_3_m3ecda3d4e46fd719 = 1; local8_3_m3ecda3d4e46fd719 < arg5_m3ecda3d4e46fd719; local8_3_m3ecda3d4e46fd719++) {
         local7_2_m3ecda3d4e46fd719.move(local6_1_m3ecda3d4e46fd719);
         BlockState local9_4_m3ecda3d4e46fd719 = arg0_m3ecda3d4e46fd719.getBlockState(local7_2_m3ecda3d4e46fd719);
         if (arg4_m3ecda3d4e46fd719.test(local9_4_m3ecda3d4e46fd719)) {
            return Optional.of(local7_2_m3ecda3d4e46fd719.immutable());
         }

         if (arg0_m3ecda3d4e46fd719.isOutsideBuildHeight(local7_2_m3ecda3d4e46fd719.getY())
            || !arg3_m3ecda3d4e46fd719.test(local7_2_m3ecda3d4e46fd719, local9_4_m3ecda3d4e46fd719)) {
            return Optional.empty();
         }
      }

      return Optional.empty();
   }

   private static boolean isValidPointedDripstonePlacement(
      LevelReader arg0_m7a0e907ce4d74fb1, BlockPos arg1_m7a0e907ce4d74fb1, Direction arg2_m7a0e907ce4d74fb1
   ) {
      BlockPos local3_1_m7a0e907ce4d74fb1 = arg1_m7a0e907ce4d74fb1.relative(arg2_m7a0e907ce4d74fb1.getOpposite());
      BlockState local4_2_m7a0e907ce4d74fb1 = arg0_m7a0e907ce4d74fb1.getBlockState(local3_1_m7a0e907ce4d74fb1);
      return local4_2_m7a0e907ce4d74fb1.isFaceSturdy(arg0_m7a0e907ce4d74fb1, local3_1_m7a0e907ce4d74fb1, arg2_m7a0e907ce4d74fb1)
         || isPointedDripstoneWithDirection(local4_2_m7a0e907ce4d74fb1, arg2_m7a0e907ce4d74fb1);
   }

   private static void spawnFallingStalactite(BlockState arg0_m17d1076feebb2d19, ServerLevel arg1_m17d1076feebb2d19, BlockPos arg2_m17d1076feebb2d19) {
      BlockPos.MutableBlockPos local3_1_m17d1076feebb2d19 = arg2_m17d1076feebb2d19.mutable();
      BlockState local4_2_m17d1076feebb2d19 = arg0_m17d1076feebb2d19;

      while (isStalactite(local4_2_m17d1076feebb2d19)) {
         FallingBlockEntity local5_3_m17d1076feebb2d19 = FallingBlockEntity.fall(arg1_m17d1076feebb2d19, local3_1_m17d1076feebb2d19, local4_2_m17d1076feebb2d19);
         if (isTip(local4_2_m17d1076feebb2d19, true)) {
            int local6_4_m17d1076feebb2d19 = Math.max(1 + arg2_m17d1076feebb2d19.getY() - local3_1_m17d1076feebb2d19.getY(), 6);
            float local7_5_m17d1076feebb2d19 = 1.0F * local6_4_m17d1076feebb2d19;
            local5_3_m17d1076feebb2d19.setHurtsEntities(local7_5_m17d1076feebb2d19, 40);
            break;
         }

         local3_1_m17d1076feebb2d19.move(Direction.DOWN);
         local4_2_m17d1076feebb2d19 = arg1_m17d1076feebb2d19.getBlockState(local3_1_m17d1076feebb2d19);
      }
   }

   private static boolean canTipGrow(BlockState arg0_m8c19e507175a6bb3, ServerLevel arg1_m8c19e507175a6bb3, BlockPos arg2_m8c19e507175a6bb3) {
      Direction local3_1_m8c19e507175a6bb3 = arg0_m8c19e507175a6bb3.getValue(TIP_DIRECTION);
      BlockPos local4_2_m8c19e507175a6bb3 = arg2_m8c19e507175a6bb3.relative(local3_1_m8c19e507175a6bb3);
      BlockState local5_3_m8c19e507175a6bb3 = arg1_m8c19e507175a6bb3.getBlockState(local4_2_m8c19e507175a6bb3);
      if (!local5_3_m8c19e507175a6bb3.getFluidState().isEmpty()) {
         return false;
      } else {
         return local5_3_m8c19e507175a6bb3.isAir() ? true : isUnmergedTipWithDirection(local5_3_m8c19e507175a6bb3, local3_1_m8c19e507175a6bb3.getOpposite());
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m10cc47e5ada03a53, PathComputationType arg1_m10cc47e5ada03a53) {
      return false;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m81eb4a35944a2990) {
      arg0_m81eb4a35944a2990.add(TIP_DIRECTION, THICKNESS, WATERLOGGED);
   }

   private static boolean isStalactite(BlockState arg0_m256c9d962e19d57e) {
      return isPointedDripstoneWithDirection(arg0_m256c9d962e19d57e, Direction.DOWN);
   }

   private static Fluid getDripFluid(Level arg0_m9ffeab585180b2c4, Fluid arg1_m9ffeab585180b2c4) {
      if (arg1_m9ffeab585180b2c4.isSame(Fluids.EMPTY)) {
         return arg0_m9ffeab585180b2c4.dimensionType().ultraWarm() ? Fluids.LAVA : Fluids.WATER;
      } else {
         return arg1_m9ffeab585180b2c4;
      }
   }

   private static Optional<BlockPos> findRootBlock(
      Level arg0_m44f57229319d25f9, BlockPos arg1_m44f57229319d25f9, BlockState arg2_m44f57229319d25f9, int arg3_m44f57229319d25f9
   ) {
      Direction local4_1_m44f57229319d25f9 = arg2_m44f57229319d25f9.getValue(TIP_DIRECTION);
      BiPredicate<BlockPos, BlockState> local5_2_m44f57229319d25f9 = (arg1_m897f1fc770cf787c, arg2_m897f1fc770cf787c) -> arg2_m897f1fc770cf787c.is(
            Blocks.POINTED_DRIPSTONE
         )
         && arg2_m897f1fc770cf787c.getValue(TIP_DIRECTION) == local4_1_m44f57229319d25f9;
      return findBlockVertical(
         arg0_m44f57229319d25f9,
         arg1_m44f57229319d25f9,
         local4_1_m44f57229319d25f9.getOpposite().getAxisDirection(),
         local5_2_m44f57229319d25f9,
         arg0_m4dab2769827722b6 -> !arg0_m4dab2769827722b6.is(Blocks.POINTED_DRIPSTONE),
         arg3_m44f57229319d25f9
      );
   }

   @Override
   public void onBrokenAfterFall(Level arg0_m4ea9b3210d0cc792, BlockPos arg1_m4ea9b3210d0cc792, FallingBlockEntity arg2_m4ea9b3210d0cc792) {
      if (!arg2_m4ea9b3210d0cc792.isSilent()) {
         arg0_m4ea9b3210d0cc792.levelEvent(1045, arg1_m4ea9b3210d0cc792, 0);
      }
   }

   private static void growStalagmiteBelow(ServerLevel arg0_me1815deba13ac9da, BlockPos arg1_me1815deba13ac9da) {
      BlockPos.MutableBlockPos local2_1_me1815deba13ac9da = arg1_me1815deba13ac9da.mutable();

      for (int local3_2_me1815deba13ac9da = 0; local3_2_me1815deba13ac9da < 10; local3_2_me1815deba13ac9da++) {
         local2_1_me1815deba13ac9da.move(Direction.DOWN);
         BlockState local4_3_me1815deba13ac9da = arg0_me1815deba13ac9da.getBlockState(local2_1_me1815deba13ac9da);
         if (!local4_3_me1815deba13ac9da.getFluidState().isEmpty()) {
            return;
         }

         if (isUnmergedTipWithDirection(local4_3_me1815deba13ac9da, Direction.UP)
            && canTipGrow(local4_3_me1815deba13ac9da, arg0_me1815deba13ac9da, local2_1_me1815deba13ac9da)) {
            grow(arg0_me1815deba13ac9da, local2_1_me1815deba13ac9da, Direction.UP);
            return;
         }

         if (isValidPointedDripstonePlacement(arg0_me1815deba13ac9da, local2_1_me1815deba13ac9da, Direction.UP)
            && !arg0_me1815deba13ac9da.isWaterAt(local2_1_me1815deba13ac9da.below())) {
            grow(arg0_me1815deba13ac9da, local2_1_me1815deba13ac9da.below(), Direction.UP);
            return;
         }

         if (!canDripThrough(arg0_me1815deba13ac9da, local2_1_me1815deba13ac9da, local4_3_me1815deba13ac9da)) {
            return;
         }
      }
   }

   @Override
   public void fallOn(
      Level arg0_m3f8b531b68eea43b,
      BlockState arg1_m3f8b531b68eea43b,
      BlockPos arg2_m3f8b531b68eea43b,
      Entity arg3_m3f8b531b68eea43b,
      float arg4_m3f8b531b68eea43b
   ) {
      if (arg1_m3f8b531b68eea43b.getValue(TIP_DIRECTION) == Direction.UP && arg1_m3f8b531b68eea43b.getValue(THICKNESS) == DripstoneThickness.TIP) {
         arg3_m3f8b531b68eea43b.causeFallDamage(arg4_m3f8b531b68eea43b + 2.0F, 2.0F, arg0_m3f8b531b68eea43b.damageSources().stalagmite());
      } else {
         super.fallOn(arg0_m3f8b531b68eea43b, arg1_m3f8b531b68eea43b, arg2_m3f8b531b68eea43b, arg3_m3f8b531b68eea43b, arg4_m3f8b531b68eea43b);
      }
   }

   private static boolean isUnmergedTipWithDirection(BlockState arg0_m0d7a7bf3a2f16b50, Direction arg1_m0d7a7bf3a2f16b50) {
      return isTip(arg0_m0d7a7bf3a2f16b50, false) && arg0_m0d7a7bf3a2f16b50.getValue(TIP_DIRECTION) == arg1_m0d7a7bf3a2f16b50;
   }

   private static boolean isStalactiteStartPos(BlockState arg0_m14c12658bf84089a, LevelReader arg1_m14c12658bf84089a, BlockPos arg2_m14c12658bf84089a) {
      return isStalactite(arg0_m14c12658bf84089a) && !arg1_m14c12658bf84089a.getBlockState(arg2_m14c12658bf84089a.above()).is(Blocks.POINTED_DRIPSTONE);
   }

   @Nullable
   private static BlockPos findTip(
      BlockState arg0_ma344a3f85f1ece4d,
      LevelAccessor arg1_ma344a3f85f1ece4d,
      BlockPos arg2_ma344a3f85f1ece4d,
      int arg3_ma344a3f85f1ece4d,
      boolean arg4_ma344a3f85f1ece4d
   ) {
      if (isTip(arg0_ma344a3f85f1ece4d, arg4_ma344a3f85f1ece4d)) {
         return arg2_ma344a3f85f1ece4d;
      }

      Direction local5_2_ma344a3f85f1ece4d = arg0_ma344a3f85f1ece4d.getValue(TIP_DIRECTION);
      BiPredicate<BlockPos, BlockState> local6_3_ma344a3f85f1ece4d = (arg1_m316ed674d26a641d, arg2_m316ed674d26a641d) -> arg2_m316ed674d26a641d.is(
            Blocks.POINTED_DRIPSTONE
         )
         && arg2_m316ed674d26a641d.getValue(TIP_DIRECTION) == local5_2_ma344a3f85f1ece4d;
      return findBlockVertical(
            arg1_ma344a3f85f1ece4d,
            arg2_ma344a3f85f1ece4d,
            local5_2_ma344a3f85f1ece4d.getAxisDirection(),
            local6_3_ma344a3f85f1ece4d,
            arg1_m17fc874159be9bed -> isTip(arg1_m17fc874159be9bed, arg4_ma344a3f85f1ece4d),
            arg3_ma344a3f85f1ece4d
         )
         .orElse(null);
   }

   private static boolean canGrow(BlockState arg0_m4d02af69132ce73d, BlockState arg1_m4d02af69132ce73d) {
      return arg0_m4d02af69132ce73d.is(Blocks.DRIPSTONE_BLOCK) && arg1_m4d02af69132ce73d.is(Blocks.WATER) && arg1_m4d02af69132ce73d.getFluidState().isSource();
   }

   @Override
   public MapCodec<PointedDripstoneBlock> codec() {
      return CODEC;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m7f3ed1f411feaf29) {
      LevelAccessor local2_1_m7f3ed1f411feaf29 = arg0_m7f3ed1f411feaf29.getLevel();
      BlockPos local3_2_m7f3ed1f411feaf29 = arg0_m7f3ed1f411feaf29.getClickedPos();
      Direction local4_3_m7f3ed1f411feaf29 = arg0_m7f3ed1f411feaf29.getNearestLookingVerticalDirection().getOpposite();
      Direction local5_4_m7f3ed1f411feaf29 = calculateTipDirection(local2_1_m7f3ed1f411feaf29, local3_2_m7f3ed1f411feaf29, local4_3_m7f3ed1f411feaf29);
      if (local5_4_m7f3ed1f411feaf29 == null) {
         return null;
      }

      boolean local6_8_m7f3ed1f411feaf29 = !arg0_m7f3ed1f411feaf29.isSecondaryUseActive();
      DripstoneThickness local7_9_m7f3ed1f411feaf29 = calculateDripstoneThickness(
         local2_1_m7f3ed1f411feaf29, local3_2_m7f3ed1f411feaf29, local5_4_m7f3ed1f411feaf29, local6_8_m7f3ed1f411feaf29
      );
      return local7_9_m7f3ed1f411feaf29 == null
         ? null
         : this.defaultBlockState()
            .setValue(TIP_DIRECTION, local5_4_m7f3ed1f411feaf29)
            .setValue(THICKNESS, local7_9_m7f3ed1f411feaf29)
            .setValue(WATERLOGGED, local2_1_m7f3ed1f411feaf29.getFluidState(local3_2_m7f3ed1f411feaf29).getType() == Fluids.WATER);
   }

   private static boolean isPointedDripstoneWithDirection(BlockState arg0_m418ce5c5001d88d2, Direction arg1_m418ce5c5001d88d2) {
      return arg0_m418ce5c5001d88d2.is(Blocks.POINTED_DRIPSTONE) && arg0_m418ce5c5001d88d2.getValue(TIP_DIRECTION) == arg1_m418ce5c5001d88d2;
   }

   public static void spawnDripParticle(Level arg0_m07f2c19fe4eab045, BlockPos arg1_m07f2c19fe4eab045, BlockState arg2_m07f2c19fe4eab045) {
      getFluidAboveStalactite(arg0_m07f2c19fe4eab045, arg1_m07f2c19fe4eab045, arg2_m07f2c19fe4eab045)
         .ifPresent(
            arg3_mf2934433afbecd30 -> spawnDripParticle(arg0_m07f2c19fe4eab045, arg1_m07f2c19fe4eab045, arg2_m07f2c19fe4eab045, arg3_mf2934433afbecd30.fluid)
         );
   }

   @Override
   protected boolean canSurvive(BlockState arg0_md6145c22552abc45, LevelReader arg1_md6145c22552abc45, BlockPos arg2_md6145c22552abc45) {
      return isValidPointedDripstonePlacement(arg1_md6145c22552abc45, arg2_md6145c22552abc45, arg0_md6145c22552abc45.getValue(TIP_DIRECTION));
   }

   @Nullable
   public static BlockPos findStalactiteTipAboveCauldron(Level arg0_m1b35a36f4d9853cf, BlockPos arg1_m1b35a36f4d9853cf) {
      BiPredicate<BlockPos, BlockState> local2_1_m1b35a36f4d9853cf = (arg1_m14c0a3fd195bfbd7, arg2_m14c0a3fd195bfbd7) -> canDripThrough(
         arg0_m1b35a36f4d9853cf, arg1_m14c0a3fd195bfbd7, arg2_m14c0a3fd195bfbd7
      );
      return findBlockVertical(
            arg0_m1b35a36f4d9853cf, arg1_m1b35a36f4d9853cf, Direction.UP.getAxisDirection(), local2_1_m1b35a36f4d9853cf, PointedDripstoneBlock::canDrip, 11
         )
         .orElse(null);
   }

   @Override
   public void animateTick(
      BlockState arg0_m8d84a45dc8e5f331, Level arg1_m8d84a45dc8e5f331, BlockPos arg2_m8d84a45dc8e5f331, RandomSource arg3_m8d84a45dc8e5f331
   ) {
      if (canDrip(arg0_m8d84a45dc8e5f331)) {
         float local5_1_m8d84a45dc8e5f331 = arg3_m8d84a45dc8e5f331.nextFloat();
         if (!(local5_1_m8d84a45dc8e5f331 > 0.12F)) {
            getFluidAboveStalactite(arg1_m8d84a45dc8e5f331, arg2_m8d84a45dc8e5f331, arg0_m8d84a45dc8e5f331)
               .filter(arg1_m5431193b99b944e5 -> local5_1_m8d84a45dc8e5f331 < 0.02F || canFillCauldron(arg1_m5431193b99b944e5.fluid))
               .ifPresent(
                  arg3_mb62d9eccb5f044c5 -> spawnDripParticle(
                     arg1_m8d84a45dc8e5f331, arg2_m8d84a45dc8e5f331, arg0_m8d84a45dc8e5f331, arg3_mb62d9eccb5f044c5.fluid
                  )
               );
         }
      }
   }

   private static DripstoneThickness calculateDripstoneThickness(
      LevelReader arg0_m8ddeae954b689d68, BlockPos arg1_m8ddeae954b689d68, Direction arg2_m8ddeae954b689d68, boolean arg3_m8ddeae954b689d68
   ) {
      Direction local4_1_m8ddeae954b689d68 = arg2_m8ddeae954b689d68.getOpposite();
      BlockState local5_2_m8ddeae954b689d68 = arg0_m8ddeae954b689d68.getBlockState(arg1_m8ddeae954b689d68.relative(arg2_m8ddeae954b689d68));
      if (!isPointedDripstoneWithDirection(local5_2_m8ddeae954b689d68, local4_1_m8ddeae954b689d68)) {
         if (!isPointedDripstoneWithDirection(local5_2_m8ddeae954b689d68, arg2_m8ddeae954b689d68)) {
            return DripstoneThickness.TIP;
         } else {
            DripstoneThickness local6_7_m8ddeae954b689d68 = local5_2_m8ddeae954b689d68.getValue(THICKNESS);
            if (local6_7_m8ddeae954b689d68 != DripstoneThickness.TIP && local6_7_m8ddeae954b689d68 != DripstoneThickness.TIP_MERGE) {
               BlockState local7_8_m8ddeae954b689d68 = arg0_m8ddeae954b689d68.getBlockState(arg1_m8ddeae954b689d68.relative(local4_1_m8ddeae954b689d68));
               return !isPointedDripstoneWithDirection(local7_8_m8ddeae954b689d68, arg2_m8ddeae954b689d68)
                  ? DripstoneThickness.BASE
                  : DripstoneThickness.MIDDLE;
            } else {
               return DripstoneThickness.FRUSTUM;
            }
         }
      } else {
         return !arg3_m8ddeae954b689d68 && local5_2_m8ddeae954b689d68.getValue(THICKNESS) != DripstoneThickness.TIP_MERGE
            ? DripstoneThickness.TIP
            : DripstoneThickness.TIP_MERGE;
      }
   }

   private static boolean canDripThrough(BlockGetter arg0_mf763c6aaea38e05e, BlockPos arg1_mf763c6aaea38e05e, BlockState arg2_mf763c6aaea38e05e) {
      if (arg2_mf763c6aaea38e05e.isAir()) {
         return true;
      }

      if (arg2_mf763c6aaea38e05e.isSolidRender()) {
         return false;
      }

      if (!arg2_mf763c6aaea38e05e.getFluidState().isEmpty()) {
         return false;
      }

      VoxelShape local3_4_mf763c6aaea38e05e = arg2_mf763c6aaea38e05e.getCollisionShape(arg0_mf763c6aaea38e05e, arg1_mf763c6aaea38e05e);
      return !Shapes.joinIsNotEmpty(REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK, local3_4_mf763c6aaea38e05e, BooleanOp.AND);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m252c15811d2cd870,
      LevelReader arg1_m252c15811d2cd870,
      ScheduledTickAccess arg2_m252c15811d2cd870,
      BlockPos arg3_m252c15811d2cd870,
      Direction arg4_m252c15811d2cd870,
      BlockPos arg5_m252c15811d2cd870,
      BlockState arg6_m252c15811d2cd870,
      RandomSource arg7_m252c15811d2cd870
   ) {
      if (arg0_m252c15811d2cd870.getValue(WATERLOGGED)) {
         arg2_m252c15811d2cd870.scheduleTick(arg3_m252c15811d2cd870, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m252c15811d2cd870));
      }

      if (arg4_m252c15811d2cd870 != Direction.UP && arg4_m252c15811d2cd870 != Direction.DOWN) {
         return arg0_m252c15811d2cd870;
      }

      Direction local9_3_m252c15811d2cd870 = arg0_m252c15811d2cd870.getValue(TIP_DIRECTION);
      if (local9_3_m252c15811d2cd870 == Direction.DOWN && arg2_m252c15811d2cd870.getBlockTicks().hasScheduledTick(arg3_m252c15811d2cd870, this)) {
         return arg0_m252c15811d2cd870;
      }

      if (arg4_m252c15811d2cd870 == local9_3_m252c15811d2cd870.getOpposite()
         && !this.canSurvive(arg0_m252c15811d2cd870, arg1_m252c15811d2cd870, arg3_m252c15811d2cd870)) {
         if (local9_3_m252c15811d2cd870 == Direction.DOWN) {
            arg2_m252c15811d2cd870.scheduleTick(arg3_m252c15811d2cd870, this, 2);
         } else {
            arg2_m252c15811d2cd870.scheduleTick(arg3_m252c15811d2cd870, this, 1);
         }

         return arg0_m252c15811d2cd870;
      } else {
         boolean local10_10_m252c15811d2cd870 = arg0_m252c15811d2cd870.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE;
         DripstoneThickness local11_11_m252c15811d2cd870 = calculateDripstoneThickness(
            arg1_m252c15811d2cd870, arg3_m252c15811d2cd870, local9_3_m252c15811d2cd870, local10_10_m252c15811d2cd870
         );
         return arg0_m252c15811d2cd870.setValue(THICKNESS, local11_11_m252c15811d2cd870);
      }
   }

   @VisibleForTesting
   public static void maybeTransferFluid(
      BlockState arg0_mcc916e272f59dc99, ServerLevel arg1_mcc916e272f59dc99, BlockPos arg2_mcc916e272f59dc99, float arg3_mcc916e272f59dc99
   ) {
      if ((!(arg3_mcc916e272f59dc99 > 0.17578125F) || !(arg3_mcc916e272f59dc99 > 0.05859375F))
         && isStalactiteStartPos(arg0_mcc916e272f59dc99, arg1_mcc916e272f59dc99, arg2_mcc916e272f59dc99)) {
         Optional<PointedDripstoneBlock.FluidInfo> local4_2_mcc916e272f59dc99 = getFluidAboveStalactite(
            arg1_mcc916e272f59dc99, arg2_mcc916e272f59dc99, arg0_mcc916e272f59dc99
         );
         if (!local4_2_mcc916e272f59dc99.isEmpty()) {
            Fluid local5_3_mcc916e272f59dc99 = local4_2_mcc916e272f59dc99.get().fluid;
            float local6_4_mcc916e272f59dc99;
            if (local5_3_mcc916e272f59dc99 == Fluids.WATER) {
               local6_4_mcc916e272f59dc99 = 0.17578125F;
            } else {
               if (local5_3_mcc916e272f59dc99 != Fluids.LAVA) {
                  return;
               }

               local6_4_mcc916e272f59dc99 = 0.05859375F;
            }

            if (!(arg3_mcc916e272f59dc99 >= local6_4_mcc916e272f59dc99)) {
               BlockPos local7_8_mcc916e272f59dc99 = findTip(arg0_mcc916e272f59dc99, arg1_mcc916e272f59dc99, arg2_mcc916e272f59dc99, 11, false);
               if (local7_8_mcc916e272f59dc99 != null) {
                  if (local4_2_mcc916e272f59dc99.get().sourceState.is(Blocks.MUD) && local5_3_mcc916e272f59dc99 == Fluids.WATER) {
                     BlockState local8_9_mcc916e272f59dc99 = Blocks.CLAY.defaultBlockState();
                     arg1_mcc916e272f59dc99.setBlockAndUpdate(local4_2_mcc916e272f59dc99.get().pos, local8_9_mcc916e272f59dc99);
                     Block.pushEntitiesUp(
                        local4_2_mcc916e272f59dc99.get().sourceState, local8_9_mcc916e272f59dc99, arg1_mcc916e272f59dc99, local4_2_mcc916e272f59dc99.get().pos
                     );
                     arg1_mcc916e272f59dc99.gameEvent(
                        GameEvent.BLOCK_CHANGE, local4_2_mcc916e272f59dc99.get().pos, GameEvent.Context.of(local8_9_mcc916e272f59dc99)
                     );
                     arg1_mcc916e272f59dc99.levelEvent(1504, local7_8_mcc916e272f59dc99, 0);
                  } else {
                     BlockPos local8_12_mcc916e272f59dc99 = findFillableCauldronBelowStalactiteTip(
                        arg1_mcc916e272f59dc99, local7_8_mcc916e272f59dc99, local5_3_mcc916e272f59dc99
                     );
                     if (local8_12_mcc916e272f59dc99 != null) {
                        arg1_mcc916e272f59dc99.levelEvent(1504, local7_8_mcc916e272f59dc99, 0);
                        int local9_13_mcc916e272f59dc99 = local7_8_mcc916e272f59dc99.getY() - local8_12_mcc916e272f59dc99.getY();
                        int local10_14_mcc916e272f59dc99 = 50 + local9_13_mcc916e272f59dc99;
                        BlockState local11_15_mcc916e272f59dc99 = arg1_mcc916e272f59dc99.getBlockState(local8_12_mcc916e272f59dc99);
                        arg1_mcc916e272f59dc99.scheduleTick(local8_12_mcc916e272f59dc99, local11_15_mcc916e272f59dc99.getBlock(), local10_14_mcc916e272f59dc99);
                     }
                  }
               }
            }
         }
      }
   }

   private static void grow(ServerLevel arg0_m5baa6725f9eb5462, BlockPos arg1_m5baa6725f9eb5462, Direction arg2_m5baa6725f9eb5462) {
      BlockPos local3_1_m5baa6725f9eb5462 = arg1_m5baa6725f9eb5462.relative(arg2_m5baa6725f9eb5462);
      BlockState local4_2_m5baa6725f9eb5462 = arg0_m5baa6725f9eb5462.getBlockState(local3_1_m5baa6725f9eb5462);
      if (isUnmergedTipWithDirection(local4_2_m5baa6725f9eb5462, arg2_m5baa6725f9eb5462.getOpposite())) {
         createMergedTips(local4_2_m5baa6725f9eb5462, arg0_m5baa6725f9eb5462, local3_1_m5baa6725f9eb5462);
      } else if (local4_2_m5baa6725f9eb5462.isAir() || local4_2_m5baa6725f9eb5462.is(Blocks.WATER)) {
         createDripstone(arg0_m5baa6725f9eb5462, local3_1_m5baa6725f9eb5462, arg2_m5baa6725f9eb5462, DripstoneThickness.TIP);
      }
   }

   @Override
   protected float getMaxHorizontalOffset() {
      return 0.125F;
   }

   private static void spawnDripParticle(
      Level arg0_m48075407eb6d82a7, BlockPos arg1_m48075407eb6d82a7, BlockState arg2_m48075407eb6d82a7, Fluid arg3_m48075407eb6d82a7
   ) {
      Vec3 local4_1_m48075407eb6d82a7 = arg2_m48075407eb6d82a7.getOffset(arg1_m48075407eb6d82a7);
      double local5_2_m48075407eb6d82a7 = 0.0625;
      double local7_3_m48075407eb6d82a7 = arg1_m48075407eb6d82a7.getX() + 0.5 + local4_1_m48075407eb6d82a7.x;
      double local9_4_m48075407eb6d82a7 = arg1_m48075407eb6d82a7.getY() + 1 - 0.6875F - 0.0625;
      double local11_5_m48075407eb6d82a7 = arg1_m48075407eb6d82a7.getZ() + 0.5 + local4_1_m48075407eb6d82a7.z;
      Fluid local13_6_m48075407eb6d82a7 = getDripFluid(arg0_m48075407eb6d82a7, arg3_m48075407eb6d82a7);
      ParticleOptions local14_9_m48075407eb6d82a7 = local13_6_m48075407eb6d82a7.is(FluidTags.LAVA)
         ? ParticleTypes.DRIPPING_DRIPSTONE_LAVA
         : ParticleTypes.DRIPPING_DRIPSTONE_WATER;
      arg0_m48075407eb6d82a7.addParticle(
         local14_9_m48075407eb6d82a7, local7_3_m48075407eb6d82a7, local9_4_m48075407eb6d82a7, local11_5_m48075407eb6d82a7, 0.0, 0.0, 0.0
      );
   }

   @Override
   public DamageSource getFallDamageSource(Entity arg0_m8d3ea3ab511867db) {
      return arg0_m8d3ea3ab511867db.damageSources().fallingStalactite(arg0_m8d3ea3ab511867db);
   }

   @VisibleForTesting
   public static void growStalactiteOrStalagmiteIfPossible(
      BlockState arg0_m88ce8dd066718439, ServerLevel arg1_m88ce8dd066718439, BlockPos arg2_m88ce8dd066718439, RandomSource arg3_m88ce8dd066718439
   ) {
      BlockState local4_1_m88ce8dd066718439 = arg1_m88ce8dd066718439.getBlockState(arg2_m88ce8dd066718439.above(1));
      BlockState local5_2_m88ce8dd066718439 = arg1_m88ce8dd066718439.getBlockState(arg2_m88ce8dd066718439.above(2));
      if (canGrow(local4_1_m88ce8dd066718439, local5_2_m88ce8dd066718439)) {
         BlockPos local6_3_m88ce8dd066718439 = findTip(arg0_m88ce8dd066718439, arg1_m88ce8dd066718439, arg2_m88ce8dd066718439, 7, false);
         if (local6_3_m88ce8dd066718439 != null) {
            BlockState local7_4_m88ce8dd066718439 = arg1_m88ce8dd066718439.getBlockState(local6_3_m88ce8dd066718439);
            if (canDrip(local7_4_m88ce8dd066718439) && canTipGrow(local7_4_m88ce8dd066718439, arg1_m88ce8dd066718439, local6_3_m88ce8dd066718439)) {
               if (arg3_m88ce8dd066718439.nextBoolean()) {
                  grow(arg1_m88ce8dd066718439, local6_3_m88ce8dd066718439, Direction.DOWN);
               } else {
                  growStalagmiteBelow(arg1_m88ce8dd066718439, local6_3_m88ce8dd066718439);
               }
            }
         }
      }
   }

   record FluidInfo(BlockPos pos, Fluid fluid, BlockState sourceState) {
   }
}
