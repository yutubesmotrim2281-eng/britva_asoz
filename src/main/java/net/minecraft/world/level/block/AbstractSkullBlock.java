package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;

public abstract class AbstractSkullBlock extends BaseEntityBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private final SkullBlock.Type type;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m0ee322b7062615ef) {
      arg0_m0ee322b7062615ef.add(POWERED);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m90a4bc5ec0acadbd, BlockState arg1_m90a4bc5ec0acadbd) {
      return new SkullBlockEntity(arg0_m90a4bc5ec0acadbd, arg1_m90a4bc5ec0acadbd);
   }

   public SkullBlock.Type getType() {
      return this.type;
   }

   public AbstractSkullBlock(SkullBlock.Type arg0_m1ac00f38f6e6ca55, BlockBehaviour.Properties arg1_m1ac00f38f6e6ca55) {
      super(arg1_m1ac00f38f6e6ca55);
      this.type = arg0_m1ac00f38f6e6ca55;
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m459e3c0b20b322c5,
      Level arg1_m459e3c0b20b322c5,
      BlockPos arg2_m459e3c0b20b322c5,
      Block arg3_m459e3c0b20b322c5,
      @Nullable Orientation arg4_m459e3c0b20b322c5,
      boolean arg5_m459e3c0b20b322c5
   ) {
      if (!arg1_m459e3c0b20b322c5.isClientSide) {
         boolean local7_1_m459e3c0b20b322c5 = arg1_m459e3c0b20b322c5.hasNeighborSignal(arg2_m459e3c0b20b322c5);
         if (local7_1_m459e3c0b20b322c5 != arg0_m459e3c0b20b322c5.getValue(POWERED)) {
            arg1_m459e3c0b20b322c5.setBlock(arg2_m459e3c0b20b322c5, arg0_m459e3c0b20b322c5.setValue(POWERED, local7_1_m459e3c0b20b322c5), 2);
         }
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m109eff35023ef89b, PathComputationType arg1_m109eff35023ef89b) {
      return false;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_mfc603658a9f30e52, BlockState arg1_mfc603658a9f30e52, BlockEntityType<T> arg2_mfc603658a9f30e52
   ) {
      if (arg0_mfc603658a9f30e52.isClientSide) {
         boolean local4_4_mfc603658a9f30e52 = arg1_mfc603658a9f30e52.is(Blocks.DRAGON_HEAD)
            || arg1_mfc603658a9f30e52.is(Blocks.DRAGON_WALL_HEAD)
            || arg1_mfc603658a9f30e52.is(Blocks.PIGLIN_HEAD)
            || arg1_mfc603658a9f30e52.is(Blocks.PIGLIN_WALL_HEAD);
         if (local4_4_mfc603658a9f30e52) {
            return createTickerHelper(arg2_mfc603658a9f30e52, BlockEntityType.SKULL, SkullBlockEntity::animation);
         }
      }

      return null;
   }

   @Override
   protected abstract MapCodec<? extends AbstractSkullBlock> codec();

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m35e3fc46d86b5e32) {
      return this.defaultBlockState().setValue(POWERED, arg0_m35e3fc46d86b5e32.getLevel().hasNeighborSignal(arg0_m35e3fc46d86b5e32.getClickedPos()));
   }
}
