package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EnderChestBlock extends AbstractChestBlock<EnderChestBlockEntity> implements SimpleWaterloggedBlock {
   public static final MapCodec<EnderChestBlock> CODEC = simpleCodec(EnderChestBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);
   private static final Component CONTAINER_TITLE = Component.translatable("container.enderchest");

   @Override
   protected BlockState updateShape(
      BlockState arg0_m19084378293c5f8f,
      LevelReader arg1_m19084378293c5f8f,
      ScheduledTickAccess arg2_m19084378293c5f8f,
      BlockPos arg3_m19084378293c5f8f,
      Direction arg4_m19084378293c5f8f,
      BlockPos arg5_m19084378293c5f8f,
      BlockState arg6_m19084378293c5f8f,
      RandomSource arg7_m19084378293c5f8f
   ) {
      if (arg0_m19084378293c5f8f.getValue(WATERLOGGED)) {
         arg2_m19084378293c5f8f.scheduleTick(arg3_m19084378293c5f8f, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m19084378293c5f8f));
      }

      return super.updateShape(
         arg0_m19084378293c5f8f,
         arg1_m19084378293c5f8f,
         arg2_m19084378293c5f8f,
         arg3_m19084378293c5f8f,
         arg4_m19084378293c5f8f,
         arg5_m19084378293c5f8f,
         arg6_m19084378293c5f8f,
         arg7_m19084378293c5f8f
      );
   }

   @Override
   public DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(
      BlockState arg0_m655e0d7909632c2c, Level arg1_m655e0d7909632c2c, BlockPos arg2_m655e0d7909632c2c, boolean arg3_m655e0d7909632c2c
   ) {
      return DoubleBlockCombiner.Combiner::acceptNone;
   }

   @Override
   public MapCodec<EnderChestBlock> codec() {
      return CODEC;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m3ea2113017362c91, BlockState arg1_m3ea2113017362c91, BlockEntityType<T> arg2_m3ea2113017362c91
   ) {
      return arg0_m3ea2113017362c91.isClientSide
         ? createTickerHelper(arg2_m3ea2113017362c91, BlockEntityType.ENDER_CHEST, EnderChestBlockEntity::lidAnimateTick)
         : null;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m044195a6b8c77779,
      Level arg1_m044195a6b8c77779,
      BlockPos arg2_m044195a6b8c77779,
      Player arg3_m044195a6b8c77779,
      BlockHitResult arg4_m044195a6b8c77779
   ) {
      PlayerEnderChestContainer local6_1_m044195a6b8c77779 = arg3_m044195a6b8c77779.getEnderChestInventory();
      if (local6_1_m044195a6b8c77779 != null
         && arg1_m044195a6b8c77779.getBlockEntity(arg2_m044195a6b8c77779) instanceof EnderChestBlockEntity local7_2_m044195a6b8c77779) {
         BlockPos local8_3_m044195a6b8c77779 = arg2_m044195a6b8c77779.above();
         if (arg1_m044195a6b8c77779.getBlockState(local8_3_m044195a6b8c77779).isRedstoneConductor(arg1_m044195a6b8c77779, local8_3_m044195a6b8c77779)) {
            return InteractionResult.SUCCESS;
         }

         if (arg1_m044195a6b8c77779 instanceof ServerLevel local9_5_m044195a6b8c77779) {
            local6_1_m044195a6b8c77779.setActiveChest(local7_2_m044195a6b8c77779);
            arg3_m044195a6b8c77779.openMenu(
               new SimpleMenuProvider(
                  (arg1_m3e64909481f07741, arg2_m3e64909481f07741, arg3_m3e64909481f07741) -> ChestMenu.threeRows(
                     arg1_m3e64909481f07741, arg2_m3e64909481f07741, local6_1_m044195a6b8c77779
                  ),
                  CONTAINER_TITLE
               )
            );
            arg3_m044195a6b8c77779.awardStat(Stats.OPEN_ENDERCHEST);
            PiglinAi.angerNearbyPiglins(local9_5_m044195a6b8c77779, arg3_m044195a6b8c77779, true);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_m0602f24967b78296, Rotation arg1_m0602f24967b78296) {
      return arg0_m0602f24967b78296.setValue(FACING, arg1_m0602f24967b78296.rotate(arg0_m0602f24967b78296.getValue(FACING)));
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_me01453e9476403f8) {
      return arg0_me01453e9476403f8.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_me01453e9476403f8);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mf52d624b7f5ee304, BlockState arg1_mf52d624b7f5ee304) {
      return new EnderChestBlockEntity(arg0_mf52d624b7f5ee304, arg1_mf52d624b7f5ee304);
   }

   protected EnderChestBlock(BlockBehaviour.Properties arg0_maae2eaf1e0598a20) {
      super(arg0_maae2eaf1e0598a20, () -> BlockEntityType.ENDER_CHEST);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m20e4906b6f6b981b) {
      arg0_m20e4906b6f6b981b.add(FACING, WATERLOGGED);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m1a57078274f23c5c, Mirror arg1_m1a57078274f23c5c) {
      return arg0_m1a57078274f23c5c.rotate(arg1_m1a57078274f23c5c.getRotation(arg0_m1a57078274f23c5c.getValue(FACING)));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m9e92a1277be5df85) {
      FluidState local2_1_m9e92a1277be5df85 = arg0_m9e92a1277be5df85.getLevel().getFluidState(arg0_m9e92a1277be5df85.getClickedPos());
      return this.defaultBlockState()
         .setValue(FACING, arg0_m9e92a1277be5df85.getHorizontalDirection().getOpposite())
         .setValue(WATERLOGGED, local2_1_m9e92a1277be5df85.getType() == Fluids.WATER);
   }

   @Override
   protected void tick(
      BlockState arg0_m5db3019fdff7110a, ServerLevel arg1_m5db3019fdff7110a, BlockPos arg2_m5db3019fdff7110a, RandomSource arg3_m5db3019fdff7110a
   ) {
      BlockEntity local5_1_m5db3019fdff7110a = arg1_m5db3019fdff7110a.getBlockEntity(arg2_m5db3019fdff7110a);
      if (local5_1_m5db3019fdff7110a instanceof EnderChestBlockEntity) {
         ((EnderChestBlockEntity)local5_1_m5db3019fdff7110a).recheckOpen();
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m1ca739bf2a168299, BlockGetter arg1_m1ca739bf2a168299, BlockPos arg2_m1ca739bf2a168299, CollisionContext arg3_m1ca739bf2a168299
   ) {
      return SHAPE;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m2df16e4d05adb854, PathComputationType arg1_m2df16e4d05adb854) {
      return false;
   }

   @Override
   public void animateTick(
      BlockState arg0_m509fb2254be2319d, Level arg1_m509fb2254be2319d, BlockPos arg2_m509fb2254be2319d, RandomSource arg3_m509fb2254be2319d
   ) {
      for (int local5_1_m509fb2254be2319d = 0; local5_1_m509fb2254be2319d < 3; local5_1_m509fb2254be2319d++) {
         int local6_2_m509fb2254be2319d = arg3_m509fb2254be2319d.nextInt(2) * 2 - 1;
         int local7_3_m509fb2254be2319d = arg3_m509fb2254be2319d.nextInt(2) * 2 - 1;
         double local8_4_m509fb2254be2319d = arg2_m509fb2254be2319d.getX() + 0.5 + 0.25 * local6_2_m509fb2254be2319d;
         double local10_5_m509fb2254be2319d = arg2_m509fb2254be2319d.getY() + arg3_m509fb2254be2319d.nextFloat();
         double local12_6_m509fb2254be2319d = arg2_m509fb2254be2319d.getZ() + 0.5 + 0.25 * local7_3_m509fb2254be2319d;
         double local14_7_m509fb2254be2319d = arg3_m509fb2254be2319d.nextFloat() * local6_2_m509fb2254be2319d;
         double local16_8_m509fb2254be2319d = (arg3_m509fb2254be2319d.nextFloat() - 0.5) * 0.125;
         double local18_9_m509fb2254be2319d = arg3_m509fb2254be2319d.nextFloat() * local7_3_m509fb2254be2319d;
         arg1_m509fb2254be2319d.addParticle(
            ParticleTypes.PORTAL,
            local8_4_m509fb2254be2319d,
            local10_5_m509fb2254be2319d,
            local12_6_m509fb2254be2319d,
            local14_7_m509fb2254be2319d,
            local16_8_m509fb2254be2319d,
            local18_9_m509fb2254be2319d
         );
      }
   }
}
