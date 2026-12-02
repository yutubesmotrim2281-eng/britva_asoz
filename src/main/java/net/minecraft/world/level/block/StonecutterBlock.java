package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StonecutterBlock extends Block {
   public static final MapCodec<StonecutterBlock> CODEC = simpleCodec(StonecutterBlock::new);
   private static final Component CONTAINER_TITLE = Component.translatable("container.stonecutter");
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0);

   @Override
   protected BlockState rotate(BlockState arg0_mc202bfccab3f91f5, Rotation arg1_mc202bfccab3f91f5) {
      return arg0_mc202bfccab3f91f5.setValue(FACING, arg1_mc202bfccab3f91f5.rotate(arg0_mc202bfccab3f91f5.getValue(FACING)));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mf17c667439f882ec,
      Level arg1_mf17c667439f882ec,
      BlockPos arg2_mf17c667439f882ec,
      Player arg3_mf17c667439f882ec,
      BlockHitResult arg4_mf17c667439f882ec
   ) {
      if (!arg1_mf17c667439f882ec.isClientSide) {
         arg3_mf17c667439f882ec.openMenu(arg0_mf17c667439f882ec.getMenuProvider(arg1_mf17c667439f882ec, arg2_mf17c667439f882ec));
         arg3_mf17c667439f882ec.awardStat(Stats.INTERACT_WITH_STONECUTTER);
      }

      return InteractionResult.SUCCESS;
   }

   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_mac6f12ef8671b2a8, Level arg1_mac6f12ef8671b2a8, BlockPos arg2_mac6f12ef8671b2a8) {
      return new SimpleMenuProvider(
         (arg2_m682b1de1767c51a6, arg3_m682b1de1767c51a6, arg4_m682b1de1767c51a6) -> new StonecutterMenu(
            arg2_m682b1de1767c51a6, arg3_m682b1de1767c51a6, ContainerLevelAccess.create(arg1_mac6f12ef8671b2a8, arg2_mac6f12ef8671b2a8)
         ),
         CONTAINER_TITLE
      );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma7460cc03e5c760b, BlockGetter arg1_ma7460cc03e5c760b, BlockPos arg2_ma7460cc03e5c760b, CollisionContext arg3_ma7460cc03e5c760b
   ) {
      return SHAPE;
   }

   public StonecutterBlock(BlockBehaviour.Properties arg0_m3f97da3da6d56978) {
      super(arg0_m3f97da3da6d56978);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m4704f141a4256864) {
      return this.defaultBlockState().setValue(FACING, arg0_m4704f141a4256864.getHorizontalDirection().getOpposite());
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m5457fc9afc3c3849) {
      arg0_m5457fc9afc3c3849.add(FACING);
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m41a4394323f28a72) {
      return true;
   }

   @Override
   protected BlockState mirror(BlockState arg0_m0e346888c714c678, Mirror arg1_m0e346888c714c678) {
      return arg0_m0e346888c714c678.rotate(arg1_m0e346888c714c678.getRotation(arg0_m0e346888c714c678.getValue(FACING)));
   }

   @Override
   public MapCodec<StonecutterBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mea38a31473dffdad, PathComputationType arg1_mea38a31473dffdad) {
      return false;
   }
}
