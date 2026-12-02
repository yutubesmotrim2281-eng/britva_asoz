package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class LoomBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<LoomBlock> CODEC = simpleCodec(LoomBlock::new);
   private static final Component CONTAINER_TITLE = Component.translatable("container.loom");

   @Override
   public MapCodec<LoomBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mf75068f9255d2f65) {
      return this.defaultBlockState().setValue(FACING, arg0_mf75068f9255d2f65.getHorizontalDirection().getOpposite());
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m99e26981d66c4548,
      Level arg1_m99e26981d66c4548,
      BlockPos arg2_m99e26981d66c4548,
      Player arg3_m99e26981d66c4548,
      BlockHitResult arg4_m99e26981d66c4548
   ) {
      if (!arg1_m99e26981d66c4548.isClientSide) {
         arg3_m99e26981d66c4548.openMenu(arg0_m99e26981d66c4548.getMenuProvider(arg1_m99e26981d66c4548, arg2_m99e26981d66c4548));
         arg3_m99e26981d66c4548.awardStat(Stats.INTERACT_WITH_LOOM);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mdff91719c700fa76) {
      arg0_mdff91719c700fa76.add(FACING);
   }

   protected LoomBlock(BlockBehaviour.Properties arg0_mccd3fa2b3e3d73ce) {
      super(arg0_mccd3fa2b3e3d73ce);
   }

   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m8be953822ec994e0, Level arg1_m8be953822ec994e0, BlockPos arg2_m8be953822ec994e0) {
      return new SimpleMenuProvider(
         (arg2_m0e697304ad3390d4, arg3_m0e697304ad3390d4, arg4_m0e697304ad3390d4) -> new LoomMenu(
            arg2_m0e697304ad3390d4, arg3_m0e697304ad3390d4, ContainerLevelAccess.create(arg1_m8be953822ec994e0, arg2_m8be953822ec994e0)
         ),
         CONTAINER_TITLE
      );
   }
}
