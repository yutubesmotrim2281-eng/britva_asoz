package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LightBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<LightBlock> CODEC = simpleCodec(LightBlock::new);
   public static final int MAX_LEVEL = 15;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final ToIntFunction<BlockState> LIGHT_EMISSION = arg0_m65a626dccbb84791 -> arg0_m65a626dccbb84791.getValue(LEVEL);

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m9da967e245f3332f) {
      arg0_m9da967e245f3332f.add(LEVEL, WATERLOGGED);
   }

   public static ItemStack setLightOnStack(ItemStack arg0_m969c3957f618c1a2, int arg1_m969c3957f618c1a2) {
      arg0_m969c3957f618c1a2.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(LEVEL, arg1_m969c3957f618c1a2));
      return arg0_m969c3957f618c1a2;
   }

   @Override
   protected float getShadeBrightness(BlockState arg0_m8671dc40004f9a29, BlockGetter arg1_m8671dc40004f9a29, BlockPos arg2_m8671dc40004f9a29) {
      return 1.0F;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mb58f706075d453ae,
      Level arg1_mb58f706075d453ae,
      BlockPos arg2_mb58f706075d453ae,
      Player arg3_mb58f706075d453ae,
      BlockHitResult arg4_mb58f706075d453ae
   ) {
      if (!arg1_mb58f706075d453ae.isClientSide && arg3_mb58f706075d453ae.canUseGameMasterBlocks()) {
         arg1_mb58f706075d453ae.setBlock(arg2_mb58f706075d453ae, arg0_mb58f706075d453ae.cycle(LEVEL), 2);
         return InteractionResult.SUCCESS_SERVER;
      } else {
         return InteractionResult.CONSUME;
      }
   }

   @Override
   public MapCodec<LightBlock> codec() {
      return CODEC;
   }

   @Override
   protected RenderShape getRenderShape(BlockState arg0_m19d191d7839d1a8e) {
      return RenderShape.INVISIBLE;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m27e2e2b18450902b, BlockPos arg1_m27e2e2b18450902b, BlockState arg2_m27e2e2b18450902b, boolean arg3_m27e2e2b18450902b
   ) {
      return setLightOnStack(
         super.getCloneItemStack(arg0_m27e2e2b18450902b, arg1_m27e2e2b18450902b, arg2_m27e2e2b18450902b, arg3_m27e2e2b18450902b),
         arg2_m27e2e2b18450902b.getValue(LEVEL)
      );
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mdf9fd7b3ffb23e89,
      LevelReader arg1_mdf9fd7b3ffb23e89,
      ScheduledTickAccess arg2_mdf9fd7b3ffb23e89,
      BlockPos arg3_mdf9fd7b3ffb23e89,
      Direction arg4_mdf9fd7b3ffb23e89,
      BlockPos arg5_mdf9fd7b3ffb23e89,
      BlockState arg6_mdf9fd7b3ffb23e89,
      RandomSource arg7_mdf9fd7b3ffb23e89
   ) {
      if (arg0_mdf9fd7b3ffb23e89.getValue(WATERLOGGED)) {
         arg2_mdf9fd7b3ffb23e89.scheduleTick(arg3_mdf9fd7b3ffb23e89, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mdf9fd7b3ffb23e89));
      }

      return super.updateShape(
         arg0_mdf9fd7b3ffb23e89,
         arg1_mdf9fd7b3ffb23e89,
         arg2_mdf9fd7b3ffb23e89,
         arg3_mdf9fd7b3ffb23e89,
         arg4_mdf9fd7b3ffb23e89,
         arg5_mdf9fd7b3ffb23e89,
         arg6_mdf9fd7b3ffb23e89,
         arg7_mdf9fd7b3ffb23e89
      );
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m6b913c5bd0ca0585) {
      return arg0_m6b913c5bd0ca0585.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m6b913c5bd0ca0585);
   }

   public LightBlock(BlockBehaviour.Properties arg0_mfc9d28cbec2f088f) {
      super(arg0_mfc9d28cbec2f088f);
      this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 15).setValue(WATERLOGGED, false));
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mc3c18b8891cbd6d0, BlockGetter arg1_mc3c18b8891cbd6d0, BlockPos arg2_mc3c18b8891cbd6d0, CollisionContext arg3_mc3c18b8891cbd6d0
   ) {
      return arg3_mc3c18b8891cbd6d0.isHoldingItem(Items.LIGHT) ? Shapes.block() : Shapes.empty();
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m8cfa0fc4e836dbb1) {
      return arg0_m8cfa0fc4e836dbb1.getFluidState().isEmpty();
   }
}
