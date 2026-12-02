package net.minecraft.world.item;

import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class DebugStickItem extends Item {
   @Override
   public boolean canAttackBlock(
      BlockState arg0_mfb5405cc4af11a9b, Level arg1_mfb5405cc4af11a9b, BlockPos arg2_mfb5405cc4af11a9b, Player arg3_mfb5405cc4af11a9b
   ) {
      if (!arg1_mfb5405cc4af11a9b.isClientSide) {
         this.handleInteraction(
            arg3_mfb5405cc4af11a9b,
            arg0_mfb5405cc4af11a9b,
            arg1_mfb5405cc4af11a9b,
            arg2_mfb5405cc4af11a9b,
            false,
            arg3_mfb5405cc4af11a9b.getItemInHand(InteractionHand.MAIN_HAND)
         );
      }

      return false;
   }

   private boolean handleInteraction(
      Player arg0_m2c5d29c7e0940ae8,
      BlockState arg1_m2c5d29c7e0940ae8,
      LevelAccessor arg2_m2c5d29c7e0940ae8,
      BlockPos arg3_m2c5d29c7e0940ae8,
      boolean arg4_m2c5d29c7e0940ae8,
      ItemStack arg5_m2c5d29c7e0940ae8
   ) {
      if (!arg0_m2c5d29c7e0940ae8.canUseGameMasterBlocks()) {
         return false;
      }

      Holder<Block> local7_2_m2c5d29c7e0940ae8 = arg1_m2c5d29c7e0940ae8.getBlockHolder();
      StateDefinition<Block, BlockState> local8_3_m2c5d29c7e0940ae8 = local7_2_m2c5d29c7e0940ae8.value().getStateDefinition();
      Collection<Property<?>> local9_4_m2c5d29c7e0940ae8 = local8_3_m2c5d29c7e0940ae8.getProperties();
      if (local9_4_m2c5d29c7e0940ae8.isEmpty()) {
         message(arg0_m2c5d29c7e0940ae8, Component.translatable(this.descriptionId + ".empty", local7_2_m2c5d29c7e0940ae8.getRegisteredName()));
         return false;
      }

      DebugStickState local10_6_m2c5d29c7e0940ae8 = arg5_m2c5d29c7e0940ae8.get(DataComponents.DEBUG_STICK_STATE);
      if (local10_6_m2c5d29c7e0940ae8 == null) {
         return false;
      }

      Property<?> local11_8_m2c5d29c7e0940ae8 = local10_6_m2c5d29c7e0940ae8.properties().get(local7_2_m2c5d29c7e0940ae8);
      if (arg4_m2c5d29c7e0940ae8) {
         if (local11_8_m2c5d29c7e0940ae8 == null) {
            local11_8_m2c5d29c7e0940ae8 = local9_4_m2c5d29c7e0940ae8.iterator().next();
         }

         BlockState local12_10_m2c5d29c7e0940ae8 = cycleState(
            arg1_m2c5d29c7e0940ae8, local11_8_m2c5d29c7e0940ae8, arg0_m2c5d29c7e0940ae8.isSecondaryUseActive()
         );
         arg2_m2c5d29c7e0940ae8.setBlock(arg3_m2c5d29c7e0940ae8, local12_10_m2c5d29c7e0940ae8, 18);
         message(
            arg0_m2c5d29c7e0940ae8,
            Component.translatable(
               this.descriptionId + ".update", local11_8_m2c5d29c7e0940ae8.getName(), getNameHelper(local12_10_m2c5d29c7e0940ae8, local11_8_m2c5d29c7e0940ae8)
            )
         );
      } else {
         local11_8_m2c5d29c7e0940ae8 = getRelative(local9_4_m2c5d29c7e0940ae8, local11_8_m2c5d29c7e0940ae8, arg0_m2c5d29c7e0940ae8.isSecondaryUseActive());
         arg5_m2c5d29c7e0940ae8.set(
            DataComponents.DEBUG_STICK_STATE, local10_6_m2c5d29c7e0940ae8.withProperty(local7_2_m2c5d29c7e0940ae8, local11_8_m2c5d29c7e0940ae8)
         );
         message(
            arg0_m2c5d29c7e0940ae8,
            Component.translatable(
               this.descriptionId + ".select", local11_8_m2c5d29c7e0940ae8.getName(), getNameHelper(arg1_m2c5d29c7e0940ae8, local11_8_m2c5d29c7e0940ae8)
            )
         );
      }

      return true;
   }

   public DebugStickItem(Item.Properties arg0_m77f1c876b76f2dd2) {
      super(arg0_m77f1c876b76f2dd2);
   }

   private static <T extends Comparable<T>> BlockState cycleState(
      BlockState arg0_ma7d53118639f0702, Property<T> arg1_ma7d53118639f0702, boolean arg2_ma7d53118639f0702
   ) {
      return arg0_ma7d53118639f0702.setValue(
         arg1_ma7d53118639f0702,
         getRelative(arg1_ma7d53118639f0702.getPossibleValues(), arg0_ma7d53118639f0702.getValue(arg1_ma7d53118639f0702), arg2_ma7d53118639f0702)
      );
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m081ed2b009420551) {
      Player local2_1_m081ed2b009420551 = arg0_m081ed2b009420551.getPlayer();
      Level local3_2_m081ed2b009420551 = arg0_m081ed2b009420551.getLevel();
      if (!local3_2_m081ed2b009420551.isClientSide && local2_1_m081ed2b009420551 != null) {
         BlockPos local4_3_m081ed2b009420551 = arg0_m081ed2b009420551.getClickedPos();
         if (!this.handleInteraction(
            local2_1_m081ed2b009420551,
            local3_2_m081ed2b009420551.getBlockState(local4_3_m081ed2b009420551),
            local3_2_m081ed2b009420551,
            local4_3_m081ed2b009420551,
            true,
            arg0_m081ed2b009420551.getItemInHand()
         )) {
            return InteractionResult.FAIL;
         }
      }

      return InteractionResult.SUCCESS;
   }

   private static void message(Player arg0_mae52c2a573945c1a, Component arg1_mae52c2a573945c1a) {
      ((ServerPlayer)arg0_mae52c2a573945c1a).sendSystemMessage(arg1_mae52c2a573945c1a, true);
   }

   private static <T extends Comparable<T>> String getNameHelper(BlockState arg0_m07e8c238f97cdb73, Property<T> arg1_m07e8c238f97cdb73) {
      return arg1_m07e8c238f97cdb73.getName(arg0_m07e8c238f97cdb73.getValue(arg1_m07e8c238f97cdb73));
   }

   private static <T> T getRelative(Iterable<T> arg0_m408db5c3f82f355a, @Nullable T arg1_m408db5c3f82f355a, boolean arg2_m408db5c3f82f355a) {
      return arg2_m408db5c3f82f355a
         ? Util.findPreviousInIterable(arg0_m408db5c3f82f355a, arg1_m408db5c3f82f355a)
         : Util.findNextInIterable(arg0_m408db5c3f82f355a, arg1_m408db5c3f82f355a);
   }
}
