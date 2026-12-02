package net.minecraft.world.level.block;

import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface CaveVines {
   VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
   BooleanProperty BERRIES = BlockStateProperties.BERRIES;

   static InteractionResult use(
      @Nullable Entity arg0_m4a80452f95465221, BlockState arg1_m4a80452f95465221, Level arg2_m4a80452f95465221, BlockPos arg3_m4a80452f95465221
   ) {
      if (arg1_m4a80452f95465221.getValue(BERRIES)) {
         Block.popResource(arg2_m4a80452f95465221, arg3_m4a80452f95465221, new ItemStack(Items.GLOW_BERRIES, 1));
         float local4_1_m4a80452f95465221 = Mth.randomBetween(arg2_m4a80452f95465221.random, 0.8F, 1.2F);
         arg2_m4a80452f95465221.playSound(
            (Player)null, arg3_m4a80452f95465221, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, local4_1_m4a80452f95465221
         );
         BlockState local5_2_m4a80452f95465221 = arg1_m4a80452f95465221.setValue(BERRIES, false);
         arg2_m4a80452f95465221.setBlock(arg3_m4a80452f95465221, local5_2_m4a80452f95465221, 2);
         arg2_m4a80452f95465221.gameEvent(
            GameEvent.BLOCK_CHANGE, arg3_m4a80452f95465221, GameEvent.Context.of(arg0_m4a80452f95465221, local5_2_m4a80452f95465221)
         );
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   static boolean hasGlowBerries(BlockState arg0_m74ae4f09a2b8d0bb) {
      return arg0_m74ae4f09a2b8d0bb.hasProperty(BERRIES) && arg0_m74ae4f09a2b8d0bb.getValue(BERRIES);
   }

   static ToIntFunction<BlockState> emission(int arg0_mfbdc209f26538809) {
      return arg1_m90aed97b61048afa -> arg1_m90aed97b61048afa.getValue(BlockStateProperties.BERRIES) ? arg0_mfbdc209f26538809 : 0;
   }
}
