package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SignItem extends StandingAndWallBlockItem {
   @Override
   protected boolean updateCustomBlockEntityTag(
      BlockPos arg0_m162045b9c170325d,
      Level arg1_m162045b9c170325d,
      @Nullable Player arg2_m162045b9c170325d,
      ItemStack arg3_m162045b9c170325d,
      BlockState arg4_m162045b9c170325d
   ) {
      boolean local6_1_m162045b9c170325d = super.updateCustomBlockEntityTag(
         arg0_m162045b9c170325d, arg1_m162045b9c170325d, arg2_m162045b9c170325d, arg3_m162045b9c170325d, arg4_m162045b9c170325d
      );
      if (!arg1_m162045b9c170325d.isClientSide
         && !local6_1_m162045b9c170325d
         && arg2_m162045b9c170325d != null
         && arg1_m162045b9c170325d.getBlockEntity(arg0_m162045b9c170325d) instanceof SignBlockEntity local7_2_m162045b9c170325d
         && arg1_m162045b9c170325d.getBlockState(arg0_m162045b9c170325d).getBlock() instanceof SignBlock local8_3_m162045b9c170325d) {
         local8_3_m162045b9c170325d.openTextEdit(arg2_m162045b9c170325d, local7_2_m162045b9c170325d, true);
      }

      return local6_1_m162045b9c170325d;
   }

   public SignItem(Item.Properties arg0_m60088d29ffab8097, Block arg1_m60088d29ffab8097, Block arg2_m60088d29ffab8097, Direction arg3_m60088d29ffab8097) {
      super(arg1_m60088d29ffab8097, arg2_m60088d29ffab8097, arg3_m60088d29ffab8097, arg0_m60088d29ffab8097);
   }

   public SignItem(Block arg0_mb36898298ef61e6e, Block arg1_mb36898298ef61e6e, Item.Properties arg2_mb36898298ef61e6e) {
      super(arg0_mb36898298ef61e6e, arg1_mb36898298ef61e6e, Direction.DOWN, arg2_mb36898298ef61e6e);
   }
}
