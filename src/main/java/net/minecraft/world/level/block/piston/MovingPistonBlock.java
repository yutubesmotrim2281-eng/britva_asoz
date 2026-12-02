package net.minecraft.world.level.block.piston;

import com.mojang.serialization.MapCodec;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MovingPistonBlock extends BaseEntityBlock {
   public static final MapCodec<MovingPistonBlock> CODEC = simpleCodec(MovingPistonBlock::new);
   public static final EnumProperty<Direction> FACING = PistonHeadBlock.FACING;
   public static final EnumProperty<PistonType> TYPE = PistonHeadBlock.TYPE;

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m11c11574bc7f1ef8, BlockState arg1_m11c11574bc7f1ef8) {
      return null;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_mb96db5f2d9aae6ff, BlockState arg1_mb96db5f2d9aae6ff, BlockEntityType<T> arg2_mb96db5f2d9aae6ff
   ) {
      return createTickerHelper(arg2_mb96db5f2d9aae6ff, BlockEntityType.PISTON, PistonMovingBlockEntity::tick);
   }

   @Override
   protected RenderShape getRenderShape(BlockState arg0_mb36bd4f5e854bd5b) {
      return RenderShape.INVISIBLE;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m15d699602fe82781, PathComputationType arg1_m15d699602fe82781) {
      return false;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_me6af4b04c0367443) {
      arg0_me6af4b04c0367443.add(FACING, TYPE);
   }

   @Override
   protected void onRemove(
      BlockState arg0_mf8ad2ee6207c7d7f,
      Level arg1_mf8ad2ee6207c7d7f,
      BlockPos arg2_mf8ad2ee6207c7d7f,
      BlockState arg3_mf8ad2ee6207c7d7f,
      boolean arg4_mf8ad2ee6207c7d7f
   ) {
      if (!arg0_mf8ad2ee6207c7d7f.is(arg3_mf8ad2ee6207c7d7f.getBlock())) {
         BlockEntity local6_1_mf8ad2ee6207c7d7f = arg1_mf8ad2ee6207c7d7f.getBlockEntity(arg2_mf8ad2ee6207c7d7f);
         if (local6_1_mf8ad2ee6207c7d7f instanceof PistonMovingBlockEntity) {
            ((PistonMovingBlockEntity)local6_1_mf8ad2ee6207c7d7f).finalTick();
         }
      }
   }

   @Override
   public void destroy(LevelAccessor arg0_m6d221cf063564d31, BlockPos arg1_m6d221cf063564d31, BlockState arg2_m6d221cf063564d31) {
      BlockPos local4_1_m6d221cf063564d31 = arg1_m6d221cf063564d31.relative(arg2_m6d221cf063564d31.getValue(FACING).getOpposite());
      BlockState local5_2_m6d221cf063564d31 = arg0_m6d221cf063564d31.getBlockState(local4_1_m6d221cf063564d31);
      if (local5_2_m6d221cf063564d31.getBlock() instanceof PistonBaseBlock && local5_2_m6d221cf063564d31.getValue(PistonBaseBlock.EXTENDED)) {
         arg0_m6d221cf063564d31.removeBlock(local4_1_m6d221cf063564d31, false);
      }
   }

   public static BlockEntity newMovingBlockEntity(
      BlockPos arg0_m9972f57f446ccb4d,
      BlockState arg1_m9972f57f446ccb4d,
      BlockState arg2_m9972f57f446ccb4d,
      Direction arg3_m9972f57f446ccb4d,
      boolean arg4_m9972f57f446ccb4d,
      boolean arg5_m9972f57f446ccb4d
   ) {
      return new PistonMovingBlockEntity(
         arg0_m9972f57f446ccb4d, arg1_m9972f57f446ccb4d, arg2_m9972f57f446ccb4d, arg3_m9972f57f446ccb4d, arg4_m9972f57f446ccb4d, arg5_m9972f57f446ccb4d
      );
   }

   public MovingPistonBlock(BlockBehaviour.Properties arg0_m2ca477a713f3e929) {
      super(arg0_m2ca477a713f3e929);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, PistonType.DEFAULT));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m2eb68aa0d3ccee27,
      Level arg1_m2eb68aa0d3ccee27,
      BlockPos arg2_m2eb68aa0d3ccee27,
      Player arg3_m2eb68aa0d3ccee27,
      BlockHitResult arg4_m2eb68aa0d3ccee27
   ) {
      if (!arg1_m2eb68aa0d3ccee27.isClientSide && arg1_m2eb68aa0d3ccee27.getBlockEntity(arg2_m2eb68aa0d3ccee27) == null) {
         arg1_m2eb68aa0d3ccee27.removeBlock(arg2_m2eb68aa0d3ccee27, false);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_ma583592d270eb7d2, BlockPos arg1_ma583592d270eb7d2, BlockState arg2_ma583592d270eb7d2, boolean arg3_ma583592d270eb7d2
   ) {
      return ItemStack.EMPTY;
   }

   @Nullable
   private PistonMovingBlockEntity getBlockEntity(BlockGetter arg0_mfc9783f2b26d8888, BlockPos arg1_mfc9783f2b26d8888) {
      BlockEntity local3_1_mfc9783f2b26d8888 = arg0_mfc9783f2b26d8888.getBlockEntity(arg1_mfc9783f2b26d8888);
      return local3_1_mfc9783f2b26d8888 instanceof PistonMovingBlockEntity ? (PistonMovingBlockEntity)local3_1_mfc9783f2b26d8888 : null;
   }

   @Override
   public MapCodec<MovingPistonBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState mirror(BlockState arg0_m460b76474b171103, Mirror arg1_m460b76474b171103) {
      return arg0_m460b76474b171103.rotate(arg1_m460b76474b171103.getRotation(arg0_m460b76474b171103.getValue(FACING)));
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_ma00312f0f659a5b5, BlockGetter arg1_ma00312f0f659a5b5, BlockPos arg2_ma00312f0f659a5b5, CollisionContext arg3_ma00312f0f659a5b5
   ) {
      PistonMovingBlockEntity local5_1_ma00312f0f659a5b5 = this.getBlockEntity(arg1_ma00312f0f659a5b5, arg2_ma00312f0f659a5b5);
      return local5_1_ma00312f0f659a5b5 != null ? local5_1_ma00312f0f659a5b5.getCollisionShape(arg1_ma00312f0f659a5b5, arg2_ma00312f0f659a5b5) : Shapes.empty();
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mae579a4aa6141425, BlockGetter arg1_mae579a4aa6141425, BlockPos arg2_mae579a4aa6141425, CollisionContext arg3_mae579a4aa6141425
   ) {
      return Shapes.empty();
   }

   @Override
   protected List<ItemStack> getDrops(BlockState arg0_m984d51481cb4731f, LootParams.Builder arg1_m984d51481cb4731f) {
      PistonMovingBlockEntity local3_1_m984d51481cb4731f = this.getBlockEntity(
         arg1_m984d51481cb4731f.getLevel(), BlockPos.containing(arg1_m984d51481cb4731f.getParameter(LootContextParams.ORIGIN))
      );
      return local3_1_m984d51481cb4731f == null ? Collections.emptyList() : local3_1_m984d51481cb4731f.getMovedState().getDrops(arg1_m984d51481cb4731f);
   }

   @Override
   protected BlockState rotate(BlockState arg0_ma134e6e49ee1637d, Rotation arg1_ma134e6e49ee1637d) {
      return arg0_ma134e6e49ee1637d.setValue(FACING, arg1_ma134e6e49ee1637d.rotate(arg0_ma134e6e49ee1637d.getValue(FACING)));
   }
}
