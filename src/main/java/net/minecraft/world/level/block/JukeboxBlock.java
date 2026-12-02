package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class JukeboxBlock extends BaseEntityBlock {
   public static final MapCodec<JukeboxBlock> CODEC = simpleCodec(JukeboxBlock::new);
   public static final BooleanProperty HAS_RECORD = BlockStateProperties.HAS_RECORD;

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m00157b1eb7533fc2, BlockState arg1_m00157b1eb7533fc2) {
      return new JukeboxBlockEntity(arg0_m00157b1eb7533fc2, arg1_m00157b1eb7533fc2);
   }

   @Override
   public MapCodec<JukeboxBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m0505d5646eb8a37f) {
      return true;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_mb277aa98a2a4d608, BlockState arg1_mb277aa98a2a4d608, BlockEntityType<T> arg2_mb277aa98a2a4d608
   ) {
      return arg1_mb277aa98a2a4d608.getValue(HAS_RECORD) ? createTickerHelper(arg2_mb277aa98a2a4d608, BlockEntityType.JUKEBOX, JukeboxBlockEntity::tick) : null;
   }

   @Override
   public int getSignal(
      BlockState arg0_m9b51412e1e22c65f, BlockGetter arg1_m9b51412e1e22c65f, BlockPos arg2_m9b51412e1e22c65f, Direction arg3_m9b51412e1e22c65f
   ) {
      return arg1_m9b51412e1e22c65f.getBlockEntity(arg2_m9b51412e1e22c65f) instanceof JukeboxBlockEntity local5_1_m9b51412e1e22c65f
            && local5_1_m9b51412e1e22c65f.getSongPlayer().isPlaying()
         ? 15
         : 0;
   }

   @Override
   public boolean isSignalSource(BlockState arg0_m50b0e2a7e2778544) {
      return true;
   }

   protected JukeboxBlock(BlockBehaviour.Properties arg0_md1c87dd8cca47fd5) {
      super(arg0_md1c87dd8cca47fd5);
      this.registerDefaultState(this.stateDefinition.any().setValue(HAS_RECORD, false));
   }

   @Override
   protected void onRemove(
      BlockState arg0_m59a6b56bc28e37b1,
      Level arg1_m59a6b56bc28e37b1,
      BlockPos arg2_m59a6b56bc28e37b1,
      BlockState arg3_m59a6b56bc28e37b1,
      boolean arg4_m59a6b56bc28e37b1
   ) {
      if (!arg0_m59a6b56bc28e37b1.is(arg3_m59a6b56bc28e37b1.getBlock())) {
         if (arg1_m59a6b56bc28e37b1.getBlockEntity(arg2_m59a6b56bc28e37b1) instanceof JukeboxBlockEntity local6_1_m59a6b56bc28e37b1) {
            local6_1_m59a6b56bc28e37b1.popOutTheItem();
         }

         super.onRemove(arg0_m59a6b56bc28e37b1, arg1_m59a6b56bc28e37b1, arg2_m59a6b56bc28e37b1, arg3_m59a6b56bc28e37b1, arg4_m59a6b56bc28e37b1);
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_mcca77839e9659b6e, Level arg1_mcca77839e9659b6e, BlockPos arg2_mcca77839e9659b6e) {
      return arg1_mcca77839e9659b6e.getBlockEntity(arg2_mcca77839e9659b6e) instanceof JukeboxBlockEntity local4_1_mcca77839e9659b6e
         ? local4_1_mcca77839e9659b6e.getComparatorOutput()
         : 0;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mcf69e19ea0bb0e82,
      Level arg1_mcf69e19ea0bb0e82,
      BlockPos arg2_mcf69e19ea0bb0e82,
      Player arg3_mcf69e19ea0bb0e82,
      BlockHitResult arg4_mcf69e19ea0bb0e82
   ) {
      if (arg0_mcf69e19ea0bb0e82.getValue(HAS_RECORD)
         && arg1_mcf69e19ea0bb0e82.getBlockEntity(arg2_mcf69e19ea0bb0e82) instanceof JukeboxBlockEntity local6_1_mcf69e19ea0bb0e82) {
         local6_1_mcf69e19ea0bb0e82.popOutTheItem();
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m146519eef3fd9a62) {
      arg0_m146519eef3fd9a62.add(HAS_RECORD);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_ma54048cd1a2ec39c,
      BlockState arg1_ma54048cd1a2ec39c,
      Level arg2_ma54048cd1a2ec39c,
      BlockPos arg3_ma54048cd1a2ec39c,
      Player arg4_ma54048cd1a2ec39c,
      InteractionHand arg5_ma54048cd1a2ec39c,
      BlockHitResult arg6_ma54048cd1a2ec39c
   ) {
      if (arg1_ma54048cd1a2ec39c.getValue(HAS_RECORD)) {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }

      ItemStack local8_2_ma54048cd1a2ec39c = arg4_ma54048cd1a2ec39c.getItemInHand(arg5_ma54048cd1a2ec39c);
      InteractionResult local9_3_ma54048cd1a2ec39c = JukeboxPlayable.tryInsertIntoJukebox(
         arg2_ma54048cd1a2ec39c, arg3_ma54048cd1a2ec39c, local8_2_ma54048cd1a2ec39c, arg4_ma54048cd1a2ec39c
      );
      return !local9_3_ma54048cd1a2ec39c.consumesAction() ? InteractionResult.TRY_WITH_EMPTY_HAND : local9_3_ma54048cd1a2ec39c;
   }

   @Override
   public void setPlacedBy(
      Level arg0_m4f4ac6e479b06b27,
      BlockPos arg1_m4f4ac6e479b06b27,
      BlockState arg2_m4f4ac6e479b06b27,
      @Nullable LivingEntity arg3_m4f4ac6e479b06b27,
      ItemStack arg4_m4f4ac6e479b06b27
   ) {
      super.setPlacedBy(arg0_m4f4ac6e479b06b27, arg1_m4f4ac6e479b06b27, arg2_m4f4ac6e479b06b27, arg3_m4f4ac6e479b06b27, arg4_m4f4ac6e479b06b27);
      CustomData local6_1_m4f4ac6e479b06b27 = arg4_m4f4ac6e479b06b27.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
      if (local6_1_m4f4ac6e479b06b27.contains("RecordItem")) {
         arg0_m4f4ac6e479b06b27.setBlock(arg1_m4f4ac6e479b06b27, arg2_m4f4ac6e479b06b27.setValue(HAS_RECORD, true), 2);
      }
   }
}
