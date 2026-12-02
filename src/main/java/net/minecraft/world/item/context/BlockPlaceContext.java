package net.minecraft.world.item.context;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class BlockPlaceContext extends UseOnContext {
   private final BlockPos relativePos;
   protected boolean replaceClicked = true;

   public Direction getNearestLookingVerticalDirection() {
      return Direction.getFacingAxis(this.getPlayer(), Direction.Axis.Y);
   }

   public BlockPlaceContext(UseOnContext arg0_m8c26c38652fa1c31) {
      this(
         arg0_m8c26c38652fa1c31.getLevel(),
         arg0_m8c26c38652fa1c31.getPlayer(),
         arg0_m8c26c38652fa1c31.getHand(),
         arg0_m8c26c38652fa1c31.getItemInHand(),
         arg0_m8c26c38652fa1c31.getHitResult()
      );
   }

   public Direction getNearestLookingDirection() {
      return Direction.orderedByNearest(this.getPlayer())[0];
   }

   @Override
   public BlockPos getClickedPos() {
      return this.replaceClicked ? super.getClickedPos() : this.relativePos;
   }

   public boolean replacingClickedOnBlock() {
      return this.replaceClicked;
   }

   public BlockPlaceContext(
      Player arg0_m6b683779f9c135cd, InteractionHand arg1_m6b683779f9c135cd, ItemStack arg2_m6b683779f9c135cd, BlockHitResult arg3_m6b683779f9c135cd
   ) {
      this(arg0_m6b683779f9c135cd.level(), arg0_m6b683779f9c135cd, arg1_m6b683779f9c135cd, arg2_m6b683779f9c135cd, arg3_m6b683779f9c135cd);
   }

   public static BlockPlaceContext at(BlockPlaceContext arg0_m9ded1dcddcd6d115, BlockPos arg1_m9ded1dcddcd6d115, Direction arg2_m9ded1dcddcd6d115) {
      return new BlockPlaceContext(
         arg0_m9ded1dcddcd6d115.getLevel(),
         arg0_m9ded1dcddcd6d115.getPlayer(),
         arg0_m9ded1dcddcd6d115.getHand(),
         arg0_m9ded1dcddcd6d115.getItemInHand(),
         new BlockHitResult(
            new Vec3(
               arg1_m9ded1dcddcd6d115.getX() + 0.5 + arg2_m9ded1dcddcd6d115.getStepX() * 0.5,
               arg1_m9ded1dcddcd6d115.getY() + 0.5 + arg2_m9ded1dcddcd6d115.getStepY() * 0.5,
               arg1_m9ded1dcddcd6d115.getZ() + 0.5 + arg2_m9ded1dcddcd6d115.getStepZ() * 0.5
            ),
            arg2_m9ded1dcddcd6d115,
            arg1_m9ded1dcddcd6d115,
            false
         )
      );
   }

   public Direction[] getNearestLookingDirections() {
      Direction[] local1_1_m2169071e9c9de373 = Direction.orderedByNearest(this.getPlayer());
      if (this.replaceClicked) {
         return local1_1_m2169071e9c9de373;
      }

      Direction local2_3_m2169071e9c9de373 = this.getClickedFace();
      int local3_4_m2169071e9c9de373 = 0;

      while (
         local3_4_m2169071e9c9de373 < local1_1_m2169071e9c9de373.length
            && local1_1_m2169071e9c9de373[local3_4_m2169071e9c9de373] != local2_3_m2169071e9c9de373.getOpposite()
      ) {
         local3_4_m2169071e9c9de373++;
      }

      if (local3_4_m2169071e9c9de373 > 0) {
         System.arraycopy(local1_1_m2169071e9c9de373, 0, local1_1_m2169071e9c9de373, 1, local3_4_m2169071e9c9de373);
         local1_1_m2169071e9c9de373[0] = local2_3_m2169071e9c9de373.getOpposite();
      }

      return local1_1_m2169071e9c9de373;
   }

   protected BlockPlaceContext(
      Level arg0_mf7e0deb3a0eff451,
      @Nullable Player arg1_mf7e0deb3a0eff451,
      InteractionHand arg2_mf7e0deb3a0eff451,
      ItemStack arg3_mf7e0deb3a0eff451,
      BlockHitResult arg4_mf7e0deb3a0eff451
   ) {
      super(arg0_mf7e0deb3a0eff451, arg1_mf7e0deb3a0eff451, arg2_mf7e0deb3a0eff451, arg3_mf7e0deb3a0eff451, arg4_mf7e0deb3a0eff451);
      this.relativePos = arg4_mf7e0deb3a0eff451.getBlockPos().relative(arg4_mf7e0deb3a0eff451.getDirection());
      this.replaceClicked = arg0_mf7e0deb3a0eff451.getBlockState(arg4_mf7e0deb3a0eff451.getBlockPos()).canBeReplaced(this);
   }

   public boolean canPlace() {
      return this.replaceClicked || this.getLevel().getBlockState(this.getClickedPos()).canBeReplaced(this);
   }
}
