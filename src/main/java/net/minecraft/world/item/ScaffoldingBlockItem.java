package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ScaffoldingBlockItem extends BlockItem {
   @Nullable
   @Override
   public BlockPlaceContext updatePlacementContext(BlockPlaceContext arg0_m06e3c21471ccf26a) {
      BlockPos local2_1_m06e3c21471ccf26a = arg0_m06e3c21471ccf26a.getClickedPos();
      Level local3_2_m06e3c21471ccf26a = arg0_m06e3c21471ccf26a.getLevel();
      BlockState local4_3_m06e3c21471ccf26a = local3_2_m06e3c21471ccf26a.getBlockState(local2_1_m06e3c21471ccf26a);
      Block local5_4_m06e3c21471ccf26a = this.getBlock();
      if (!local4_3_m06e3c21471ccf26a.is(local5_4_m06e3c21471ccf26a)) {
         return ScaffoldingBlock.getDistance(local3_2_m06e3c21471ccf26a, local2_1_m06e3c21471ccf26a) == 7 ? null : arg0_m06e3c21471ccf26a;
      }

      Direction local6_10_m06e3c21471ccf26a;
      if (arg0_m06e3c21471ccf26a.isSecondaryUseActive()) {
         local6_10_m06e3c21471ccf26a = arg0_m06e3c21471ccf26a.isInside()
            ? arg0_m06e3c21471ccf26a.getClickedFace().getOpposite()
            : arg0_m06e3c21471ccf26a.getClickedFace();
      } else {
         local6_10_m06e3c21471ccf26a = arg0_m06e3c21471ccf26a.getClickedFace() == Direction.UP ? arg0_m06e3c21471ccf26a.getHorizontalDirection() : Direction.UP;
      }

      int local7_15_m06e3c21471ccf26a = 0;
      BlockPos.MutableBlockPos local8_16_m06e3c21471ccf26a = local2_1_m06e3c21471ccf26a.mutable().move(local6_10_m06e3c21471ccf26a);

      while (local7_15_m06e3c21471ccf26a < 7) {
         if (!local3_2_m06e3c21471ccf26a.isClientSide && !local3_2_m06e3c21471ccf26a.isInWorldBounds(local8_16_m06e3c21471ccf26a)) {
            Player local9_17_m06e3c21471ccf26a = arg0_m06e3c21471ccf26a.getPlayer();
            int local10_18_m06e3c21471ccf26a = local3_2_m06e3c21471ccf26a.getMaxY();
            if (local9_17_m06e3c21471ccf26a instanceof ServerPlayer && local8_16_m06e3c21471ccf26a.getY() > local10_18_m06e3c21471ccf26a) {
               ((ServerPlayer)local9_17_m06e3c21471ccf26a)
                  .sendSystemMessage(Component.translatable("build.tooHigh", local10_18_m06e3c21471ccf26a).withStyle(ChatFormatting.RED), true);
            }
            break;
         }

         local4_3_m06e3c21471ccf26a = local3_2_m06e3c21471ccf26a.getBlockState(local8_16_m06e3c21471ccf26a);
         if (!local4_3_m06e3c21471ccf26a.is(this.getBlock())) {
            if (local4_3_m06e3c21471ccf26a.canBeReplaced(arg0_m06e3c21471ccf26a)) {
               return BlockPlaceContext.at(arg0_m06e3c21471ccf26a, local8_16_m06e3c21471ccf26a, local6_10_m06e3c21471ccf26a);
            }
            break;
         }

         local8_16_m06e3c21471ccf26a.move(local6_10_m06e3c21471ccf26a);
         if (local6_10_m06e3c21471ccf26a.getAxis().isHorizontal()) {
            local7_15_m06e3c21471ccf26a++;
         }
      }

      return null;
   }

   public ScaffoldingBlockItem(Block arg0_m17cb1519ba3b7edc, Item.Properties arg1_m17cb1519ba3b7edc) {
      super(arg0_m17cb1519ba3b7edc, arg1_m17cb1519ba3b7edc);
   }

   @Override
   protected boolean mustSurvive() {
      return false;
   }
}
