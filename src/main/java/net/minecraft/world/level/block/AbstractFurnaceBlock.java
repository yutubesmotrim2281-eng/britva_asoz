package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractFurnaceBlock extends BaseEntityBlock {
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;

   @Override
   protected void onRemove(
      BlockState arg0_m55adbda1363b2f3c,
      Level arg1_m55adbda1363b2f3c,
      BlockPos arg2_m55adbda1363b2f3c,
      BlockState arg3_m55adbda1363b2f3c,
      boolean arg4_m55adbda1363b2f3c
   ) {
      if (!arg0_m55adbda1363b2f3c.is(arg3_m55adbda1363b2f3c.getBlock())) {
         BlockEntity local6_1_m55adbda1363b2f3c = arg1_m55adbda1363b2f3c.getBlockEntity(arg2_m55adbda1363b2f3c);
         if (local6_1_m55adbda1363b2f3c instanceof AbstractFurnaceBlockEntity) {
            if (arg1_m55adbda1363b2f3c instanceof ServerLevel) {
               Containers.dropContents(arg1_m55adbda1363b2f3c, arg2_m55adbda1363b2f3c, (AbstractFurnaceBlockEntity)local6_1_m55adbda1363b2f3c);
               ((AbstractFurnaceBlockEntity)local6_1_m55adbda1363b2f3c)
                  .getRecipesToAwardAndPopExperience((ServerLevel)arg1_m55adbda1363b2f3c, Vec3.atCenterOf(arg2_m55adbda1363b2f3c));
            }

            super.onRemove(arg0_m55adbda1363b2f3c, arg1_m55adbda1363b2f3c, arg2_m55adbda1363b2f3c, arg3_m55adbda1363b2f3c, arg4_m55adbda1363b2f3c);
            arg1_m55adbda1363b2f3c.updateNeighbourForOutputSignal(arg2_m55adbda1363b2f3c, this);
         } else {
            super.onRemove(arg0_m55adbda1363b2f3c, arg1_m55adbda1363b2f3c, arg2_m55adbda1363b2f3c, arg3_m55adbda1363b2f3c, arg4_m55adbda1363b2f3c);
         }
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_me3d0c00d7110bb80, Level arg1_me3d0c00d7110bb80, BlockPos arg2_me3d0c00d7110bb80) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_me3d0c00d7110bb80.getBlockEntity(arg2_me3d0c00d7110bb80));
   }

   protected AbstractFurnaceBlock(BlockBehaviour.Properties arg0_meff32a472fdd1a35) {
      super(arg0_meff32a472fdd1a35);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
   }

   @Override
   protected BlockState mirror(BlockState arg0_md637d1b8b9fe5fea, Mirror arg1_md637d1b8b9fe5fea) {
      return arg0_md637d1b8b9fe5fea.rotate(arg1_md637d1b8b9fe5fea.getRotation(arg0_md637d1b8b9fe5fea.getValue(FACING)));
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_mad23086209eccef5) {
      return true;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m048617bce706015c) {
      arg0_m048617bce706015c.add(FACING, LIT);
   }

   protected abstract void openContainer(Level var1, BlockPos var2, Player var3);

   @Override
   protected abstract MapCodec<? extends AbstractFurnaceBlock> codec();

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m5a22a6eb3741685f) {
      return this.defaultBlockState().setValue(FACING, arg0_m5a22a6eb3741685f.getHorizontalDirection().getOpposite());
   }

   @Nullable
   protected static <T extends BlockEntity> BlockEntityTicker<T> createFurnaceTicker(
      Level arg0_m607283d002edd317, BlockEntityType<T> arg1_m607283d002edd317, BlockEntityType<? extends AbstractFurnaceBlockEntity> arg2_m607283d002edd317
   ) {
      return arg0_m607283d002edd317 instanceof ServerLevel local3_1_m607283d002edd317
         ? createTickerHelper(
            arg1_m607283d002edd317,
            arg2_m607283d002edd317,
            (arg1_ma684f0056971e943, arg2_ma684f0056971e943, arg3_ma684f0056971e943, arg4_ma684f0056971e943) -> AbstractFurnaceBlockEntity.serverTick(
               local3_1_m607283d002edd317, arg2_ma684f0056971e943, arg3_ma684f0056971e943, arg4_ma684f0056971e943
            )
         )
         : null;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m8fe0f2fb4684e5a8, Rotation arg1_m8fe0f2fb4684e5a8) {
      return arg0_m8fe0f2fb4684e5a8.setValue(FACING, arg1_m8fe0f2fb4684e5a8.rotate(arg0_m8fe0f2fb4684e5a8.getValue(FACING)));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m8cf274a08e754f3e,
      Level arg1_m8cf274a08e754f3e,
      BlockPos arg2_m8cf274a08e754f3e,
      Player arg3_m8cf274a08e754f3e,
      BlockHitResult arg4_m8cf274a08e754f3e
   ) {
      if (!arg1_m8cf274a08e754f3e.isClientSide) {
         this.openContainer(arg1_m8cf274a08e754f3e, arg2_m8cf274a08e754f3e, arg3_m8cf274a08e754f3e);
      }

      return InteractionResult.SUCCESS;
   }
}
