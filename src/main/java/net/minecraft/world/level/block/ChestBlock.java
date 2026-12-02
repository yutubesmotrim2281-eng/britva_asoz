package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChestBlock extends AbstractChestBlock<ChestBlockEntity> implements SimpleWaterloggedBlock {
   public static final MapCodec<ChestBlock> CODEC = simpleCodec(arg0_m533dba2198ed5ffc -> new ChestBlock(() -> BlockEntityType.CHEST, arg0_m533dba2198ed5ffc));
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<ChestType> TYPE = BlockStateProperties.CHEST_TYPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final int EVENT_SET_OPEN_COUNT = 1;
   protected static final int AABB_OFFSET = 1;
   protected static final int AABB_HEIGHT = 14;
   protected static final VoxelShape NORTH_AABB = Block.box(1.0, 0.0, 0.0, 15.0, 14.0, 15.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 16.0);
   protected static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 1.0, 15.0, 14.0, 15.0);
   protected static final VoxelShape EAST_AABB = Block.box(1.0, 0.0, 1.0, 16.0, 14.0, 15.0);
   protected static final VoxelShape AABB = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);
   private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<Container>> CHEST_COMBINER = new DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<Container>>() {
      public Optional<Container> acceptDouble(ChestBlockEntity var1, ChestBlockEntity var2) {
         return Optional.of(new CompoundContainer(var1, var2));
      }

      public Optional<Container> acceptSingle(ChestBlockEntity var1) {
         return Optional.of(var1);
      }

      public Optional<Container> acceptNone() {
         return Optional.empty();
      }
   };
   private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<MenuProvider>> MENU_PROVIDER_COMBINER = new DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<MenuProvider>>() {
      public Optional<MenuProvider> acceptDouble(final ChestBlockEntity var1, final ChestBlockEntity var2) {
         final CompoundContainer var3 = new CompoundContainer(var1, var2);
         return Optional.of(new MenuProvider() {
            @Override
            public Component getDisplayName() {
               if (var1.hasCustomName()) {
                  return var1.getDisplayName();
               } else {
                  return var2.hasCustomName() ? var2.getDisplayName() : Component.translatable("container.chestDouble");
               }
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int arg0_m4c63c55174be80ad, Inventory arg1_m4c63c55174be80ad, Player arg2_m4c63c55174be80ad) {
               if (var1.canOpen(arg2_m4c63c55174be80ad) && var2.canOpen(arg2_m4c63c55174be80ad)) {
                  var1.unpackLootTable(arg1_m4c63c55174be80ad.player);
                  var2.unpackLootTable(arg1_m4c63c55174be80ad.player);
                  return ChestMenu.sixRows(arg0_m4c63c55174be80ad, arg1_m4c63c55174be80ad, var3);
               } else {
                  return null;
               }
            }
         });
      }

      public Optional<MenuProvider> acceptNone() {
         return Optional.empty();
      }

      public Optional<MenuProvider> acceptSingle(ChestBlockEntity var1) {
         return Optional.of(var1);
      }
   };

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m251f8efa50073705, BlockState arg1_m251f8efa50073705, BlockEntityType<T> arg2_m251f8efa50073705
   ) {
      return arg0_m251f8efa50073705.isClientSide ? createTickerHelper(arg2_m251f8efa50073705, this.blockEntityType(), ChestBlockEntity::lidAnimateTick) : null;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m6db608c5fcab6104) {
      arg0_m6db608c5fcab6104.add(FACING, TYPE, WATERLOGGED);
   }

   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_ma98b64350ffcbc49, Level arg1_ma98b64350ffcbc49, BlockPos arg2_ma98b64350ffcbc49) {
      return this.combine(arg0_ma98b64350ffcbc49, arg1_ma98b64350ffcbc49, arg2_ma98b64350ffcbc49, false).apply(MENU_PROVIDER_COMBINER).orElse(null);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m3190e6881cd1d0c2, BlockState arg1_m3190e6881cd1d0c2) {
      return new ChestBlockEntity(arg0_m3190e6881cd1d0c2, arg1_m3190e6881cd1d0c2);
   }

   @Override
   protected void tick(
      BlockState arg0_m3f755a69c8250e4e, ServerLevel arg1_m3f755a69c8250e4e, BlockPos arg2_m3f755a69c8250e4e, RandomSource arg3_m3f755a69c8250e4e
   ) {
      BlockEntity local5_1_m3f755a69c8250e4e = arg1_m3f755a69c8250e4e.getBlockEntity(arg2_m3f755a69c8250e4e);
      if (local5_1_m3f755a69c8250e4e instanceof ChestBlockEntity) {
         ((ChestBlockEntity)local5_1_m3f755a69c8250e4e).recheckOpen();
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_m7bdeddf67ff8e0e5, Mirror arg1_m7bdeddf67ff8e0e5) {
      return arg0_m7bdeddf67ff8e0e5.rotate(arg1_m7bdeddf67ff8e0e5.getRotation(arg0_m7bdeddf67ff8e0e5.getValue(FACING)));
   }

   private static boolean isCatSittingOnChest(LevelAccessor arg0_m37a75c29e9ae33eb, BlockPos arg1_m37a75c29e9ae33eb) {
      List<Cat> local2_1_m37a75c29e9ae33eb = arg0_m37a75c29e9ae33eb.getEntitiesOfClass(
         Cat.class,
         new AABB(
            arg1_m37a75c29e9ae33eb.getX(),
            arg1_m37a75c29e9ae33eb.getY() + 1,
            arg1_m37a75c29e9ae33eb.getZ(),
            arg1_m37a75c29e9ae33eb.getX() + 1,
            arg1_m37a75c29e9ae33eb.getY() + 2,
            arg1_m37a75c29e9ae33eb.getZ() + 1
         )
      );
      if (!local2_1_m37a75c29e9ae33eb.isEmpty()) {
         for (Cat local4_3_m37a75c29e9ae33eb : local2_1_m37a75c29e9ae33eb) {
            if (local4_3_m37a75c29e9ae33eb.isInSittingPose()) {
               return true;
            }
         }
      }

      return false;
   }

   protected ChestBlock(Supplier<BlockEntityType<? extends ChestBlockEntity>> arg0_mce9f8119e1a715a2, BlockBehaviour.Properties arg1_mce9f8119e1a715a2) {
      super(arg1_mce9f8119e1a715a2, arg0_mce9f8119e1a715a2);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, ChestType.SINGLE).setValue(WATERLOGGED, false));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_maabd41e6ff1438c7) {
      ChestType local2_1_maabd41e6ff1438c7 = ChestType.SINGLE;
      Direction local3_2_maabd41e6ff1438c7 = arg0_maabd41e6ff1438c7.getHorizontalDirection().getOpposite();
      FluidState local4_3_maabd41e6ff1438c7 = arg0_maabd41e6ff1438c7.getLevel().getFluidState(arg0_maabd41e6ff1438c7.getClickedPos());
      boolean local5_4_maabd41e6ff1438c7 = arg0_maabd41e6ff1438c7.isSecondaryUseActive();
      Direction local6_5_maabd41e6ff1438c7 = arg0_maabd41e6ff1438c7.getClickedFace();
      if (local6_5_maabd41e6ff1438c7.getAxis().isHorizontal() && local5_4_maabd41e6ff1438c7) {
         Direction local7_6_maabd41e6ff1438c7 = this.candidatePartnerFacing(arg0_maabd41e6ff1438c7, local6_5_maabd41e6ff1438c7.getOpposite());
         if (local7_6_maabd41e6ff1438c7 != null && local7_6_maabd41e6ff1438c7.getAxis() != local6_5_maabd41e6ff1438c7.getAxis()) {
            local3_2_maabd41e6ff1438c7 = local7_6_maabd41e6ff1438c7;
            local2_1_maabd41e6ff1438c7 = local7_6_maabd41e6ff1438c7.getCounterClockWise() == local6_5_maabd41e6ff1438c7.getOpposite()
               ? ChestType.RIGHT
               : ChestType.LEFT;
         }
      }

      if (local2_1_maabd41e6ff1438c7 == ChestType.SINGLE && !local5_4_maabd41e6ff1438c7) {
         if (local3_2_maabd41e6ff1438c7 == this.candidatePartnerFacing(arg0_maabd41e6ff1438c7, local3_2_maabd41e6ff1438c7.getClockWise())) {
            local2_1_maabd41e6ff1438c7 = ChestType.LEFT;
         } else if (local3_2_maabd41e6ff1438c7 == this.candidatePartnerFacing(arg0_maabd41e6ff1438c7, local3_2_maabd41e6ff1438c7.getCounterClockWise())) {
            local2_1_maabd41e6ff1438c7 = ChestType.RIGHT;
         }
      }

      return this.defaultBlockState()
         .setValue(FACING, local3_2_maabd41e6ff1438c7)
         .setValue(TYPE, local2_1_maabd41e6ff1438c7)
         .setValue(WATERLOGGED, local4_3_maabd41e6ff1438c7.getType() == Fluids.WATER);
   }

   @Nullable
   public static Container getContainer(
      ChestBlock arg0_m11bdbea900673577,
      BlockState arg1_m11bdbea900673577,
      Level arg2_m11bdbea900673577,
      BlockPos arg3_m11bdbea900673577,
      boolean arg4_m11bdbea900673577
   ) {
      return arg0_m11bdbea900673577.combine(arg1_m11bdbea900673577, arg2_m11bdbea900673577, arg3_m11bdbea900673577, arg4_m11bdbea900673577)
         .apply(CHEST_COMBINER)
         .orElse(null);
   }

   @Override
   public DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(
      BlockState arg0_m08c5e2ea93b408e6, Level arg1_m08c5e2ea93b408e6, BlockPos arg2_m08c5e2ea93b408e6, boolean arg3_m08c5e2ea93b408e6
   ) {
      BiPredicate<LevelAccessor, BlockPos> local5_1_m08c5e2ea93b408e6;
      if (arg3_m08c5e2ea93b408e6) {
         local5_1_m08c5e2ea93b408e6 = (arg0_m1490f8e582eb58b1, arg1_m1490f8e582eb58b1) -> false;
      } else {
         local5_1_m08c5e2ea93b408e6 = ChestBlock::isChestBlockedAt;
      }

      return DoubleBlockCombiner.combineWithNeigbour(
         this.blockEntityType.get(),
         ChestBlock::getBlockType,
         ChestBlock::getConnectedDirection,
         FACING,
         arg0_m08c5e2ea93b408e6,
         arg1_m08c5e2ea93b408e6,
         arg2_m08c5e2ea93b408e6,
         local5_1_m08c5e2ea93b408e6
      );
   }

   public BlockEntityType<? extends ChestBlockEntity> blockEntityType() {
      return this.blockEntityType.get();
   }

   public static DoubleBlockCombiner.BlockType getBlockType(BlockState arg0_mc6dc3e0500d597b7) {
      ChestType local1_1_mc6dc3e0500d597b7 = arg0_mc6dc3e0500d597b7.getValue(TYPE);
      if (local1_1_mc6dc3e0500d597b7 == ChestType.SINGLE) {
         return DoubleBlockCombiner.BlockType.SINGLE;
      } else {
         return local1_1_mc6dc3e0500d597b7 == ChestType.RIGHT ? DoubleBlockCombiner.BlockType.FIRST : DoubleBlockCombiner.BlockType.SECOND;
      }
   }

   public static boolean isChestBlockedAt(LevelAccessor arg0_m88415e06965ecf13, BlockPos arg1_m88415e06965ecf13) {
      return isBlockedChestByBlock(arg0_m88415e06965ecf13, arg1_m88415e06965ecf13) || isCatSittingOnChest(arg0_m88415e06965ecf13, arg1_m88415e06965ecf13);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m6c984b1490ebdcf5,
      LevelReader arg1_m6c984b1490ebdcf5,
      ScheduledTickAccess arg2_m6c984b1490ebdcf5,
      BlockPos arg3_m6c984b1490ebdcf5,
      Direction arg4_m6c984b1490ebdcf5,
      BlockPos arg5_m6c984b1490ebdcf5,
      BlockState arg6_m6c984b1490ebdcf5,
      RandomSource arg7_m6c984b1490ebdcf5
   ) {
      if (arg0_m6c984b1490ebdcf5.getValue(WATERLOGGED)) {
         arg2_m6c984b1490ebdcf5.scheduleTick(arg3_m6c984b1490ebdcf5, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m6c984b1490ebdcf5));
      }

      if (arg6_m6c984b1490ebdcf5.is(this) && arg4_m6c984b1490ebdcf5.getAxis().isHorizontal()) {
         ChestType local9_2_m6c984b1490ebdcf5 = arg6_m6c984b1490ebdcf5.getValue(TYPE);
         if (arg0_m6c984b1490ebdcf5.getValue(TYPE) == ChestType.SINGLE
            && local9_2_m6c984b1490ebdcf5 != ChestType.SINGLE
            && arg0_m6c984b1490ebdcf5.getValue(FACING) == arg6_m6c984b1490ebdcf5.getValue(FACING)
            && getConnectedDirection(arg6_m6c984b1490ebdcf5) == arg4_m6c984b1490ebdcf5.getOpposite()) {
            return arg0_m6c984b1490ebdcf5.setValue(TYPE, local9_2_m6c984b1490ebdcf5.getOpposite());
         }
      } else if (getConnectedDirection(arg0_m6c984b1490ebdcf5) == arg4_m6c984b1490ebdcf5) {
         return arg0_m6c984b1490ebdcf5.setValue(TYPE, ChestType.SINGLE);
      }

      return super.updateShape(
         arg0_m6c984b1490ebdcf5,
         arg1_m6c984b1490ebdcf5,
         arg2_m6c984b1490ebdcf5,
         arg3_m6c984b1490ebdcf5,
         arg4_m6c984b1490ebdcf5,
         arg5_m6c984b1490ebdcf5,
         arg6_m6c984b1490ebdcf5,
         arg7_m6c984b1490ebdcf5
      );
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mdbf9aabf90c70aab,
      Level arg1_mdbf9aabf90c70aab,
      BlockPos arg2_mdbf9aabf90c70aab,
      Player arg3_mdbf9aabf90c70aab,
      BlockHitResult arg4_mdbf9aabf90c70aab
   ) {
      if (arg1_mdbf9aabf90c70aab instanceof ServerLevel local6_1_mdbf9aabf90c70aab) {
         MenuProvider local7_2_mdbf9aabf90c70aab = this.getMenuProvider(arg0_mdbf9aabf90c70aab, arg1_mdbf9aabf90c70aab, arg2_mdbf9aabf90c70aab);
         if (local7_2_mdbf9aabf90c70aab != null) {
            arg3_mdbf9aabf90c70aab.openMenu(local7_2_mdbf9aabf90c70aab);
            arg3_mdbf9aabf90c70aab.awardStat(this.getOpenChestStat());
            PiglinAi.angerNearbyPiglins(local6_1_mdbf9aabf90c70aab, arg3_mdbf9aabf90c70aab, true);
         }
      }

      return InteractionResult.SUCCESS;
   }

   protected Stat<ResourceLocation> getOpenChestStat() {
      return Stats.CUSTOM.get(Stats.OPEN_CHEST);
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mc63c196523e254c5, PathComputationType arg1_mc63c196523e254c5) {
      return false;
   }

   @Override
   public MapCodec<? extends ChestBlock> codec() {
      return CODEC;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_ma38a051d446de149) {
      return arg0_ma38a051d446de149.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_ma38a051d446de149);
   }

   private static boolean isBlockedChestByBlock(BlockGetter arg0_mdaa582e669269a07, BlockPos arg1_mdaa582e669269a07) {
      BlockPos local2_1_mdaa582e669269a07 = arg1_mdaa582e669269a07.above();
      return arg0_mdaa582e669269a07.getBlockState(local2_1_mdaa582e669269a07).isRedstoneConductor(arg0_mdaa582e669269a07, local2_1_mdaa582e669269a07);
   }

   @Nullable
   private Direction candidatePartnerFacing(BlockPlaceContext arg0_m3b006fd67d590be3, Direction arg1_m3b006fd67d590be3) {
      BlockState local3_1_m3b006fd67d590be3 = arg0_m3b006fd67d590be3.getLevel()
         .getBlockState(arg0_m3b006fd67d590be3.getClickedPos().relative(arg1_m3b006fd67d590be3));
      return local3_1_m3b006fd67d590be3.is(this) && local3_1_m3b006fd67d590be3.getValue(TYPE) == ChestType.SINGLE
         ? local3_1_m3b006fd67d590be3.getValue(FACING)
         : null;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m4f55eed224f23f8f, Rotation arg1_m4f55eed224f23f8f) {
      return arg0_m4f55eed224f23f8f.setValue(FACING, arg1_m4f55eed224f23f8f.rotate(arg0_m4f55eed224f23f8f.getValue(FACING)));
   }

   public static Direction getConnectedDirection(BlockState arg0_m7e1c44a3f5b1341a) {
      Direction local1_1_m7e1c44a3f5b1341a = arg0_m7e1c44a3f5b1341a.getValue(FACING);
      return arg0_m7e1c44a3f5b1341a.getValue(TYPE) == ChestType.LEFT
         ? local1_1_m7e1c44a3f5b1341a.getClockWise()
         : local1_1_m7e1c44a3f5b1341a.getCounterClockWise();
   }

   public static DoubleBlockCombiner.Combiner<ChestBlockEntity, Float2FloatFunction> opennessCombiner(final LidBlockEntity arg0_m1fc58f69cc6cdc8c) {
      return new DoubleBlockCombiner.Combiner<ChestBlockEntity, Float2FloatFunction>() {
         public Float2FloatFunction acceptNone() {
            return arg0_m1fc58f69cc6cdc8c::getOpenNess;
         }

         public Float2FloatFunction acceptDouble(ChestBlockEntity arg0_m0a0eca9c6dd714cb, ChestBlockEntity arg1_m0a0eca9c6dd714cb) {
            return arg2_m7bae69365250c9f6 -> Math.max(
               arg0_m0a0eca9c6dd714cb.getOpenNess(arg2_m7bae69365250c9f6), arg1_m0a0eca9c6dd714cb.getOpenNess(arg2_m7bae69365250c9f6)
            );
         }

         public Float2FloatFunction acceptSingle(ChestBlockEntity arg0_m8daa4663dc9c6d8a) {
            return arg0_m8daa4663dc9c6d8a::getOpenNess;
         }
      };
   }

   @Override
   protected void onRemove(
      BlockState arg0_m5e6ab438c5a4b28a,
      Level arg1_m5e6ab438c5a4b28a,
      BlockPos arg2_m5e6ab438c5a4b28a,
      BlockState arg3_m5e6ab438c5a4b28a,
      boolean arg4_m5e6ab438c5a4b28a
   ) {
      Containers.dropContentsOnDestroy(arg0_m5e6ab438c5a4b28a, arg3_m5e6ab438c5a4b28a, arg1_m5e6ab438c5a4b28a, arg2_m5e6ab438c5a4b28a);
      super.onRemove(arg0_m5e6ab438c5a4b28a, arg1_m5e6ab438c5a4b28a, arg2_m5e6ab438c5a4b28a, arg3_m5e6ab438c5a4b28a, arg4_m5e6ab438c5a4b28a);
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m5c0e13c1e199bae0) {
      return true;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma17001be5dde873b, BlockGetter arg1_ma17001be5dde873b, BlockPos arg2_ma17001be5dde873b, CollisionContext arg3_ma17001be5dde873b
   ) {
      if (arg0_ma17001be5dde873b.getValue(TYPE) == ChestType.SINGLE) {
         return AABB;
      }

      switch (getConnectedDirection(arg0_ma17001be5dde873b)) {
         case NORTH:
         default:
            return NORTH_AABB;
         case SOUTH:
            return SOUTH_AABB;
         case WEST:
            return WEST_AABB;
         case EAST:
            return EAST_AABB;
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m811ed0ae1f4f7210, Level arg1_m811ed0ae1f4f7210, BlockPos arg2_m811ed0ae1f4f7210) {
      return AbstractContainerMenu.getRedstoneSignalFromContainer(
         getContainer(this, arg0_m811ed0ae1f4f7210, arg1_m811ed0ae1f4f7210, arg2_m811ed0ae1f4f7210, false)
      );
   }
}
