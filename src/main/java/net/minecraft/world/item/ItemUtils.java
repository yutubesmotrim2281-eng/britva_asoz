package net.minecraft.world.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemUtils {
   public static ItemStack createFilledResult(
      ItemStack arg0_m37b805b2681adf63, Player arg1_m37b805b2681adf63, ItemStack arg2_m37b805b2681adf63, boolean arg3_m37b805b2681adf63
   ) {
      boolean local4_1_m37b805b2681adf63 = arg1_m37b805b2681adf63.hasInfiniteMaterials();
      if (arg3_m37b805b2681adf63 && local4_1_m37b805b2681adf63) {
         if (!arg1_m37b805b2681adf63.getInventory().contains(arg2_m37b805b2681adf63)) {
            arg1_m37b805b2681adf63.getInventory().add(arg2_m37b805b2681adf63);
         }

         return arg0_m37b805b2681adf63;
      } else {
         arg0_m37b805b2681adf63.consume(1, arg1_m37b805b2681adf63);
         if (arg0_m37b805b2681adf63.isEmpty()) {
            return arg2_m37b805b2681adf63;
         }

         if (!arg1_m37b805b2681adf63.getInventory().add(arg2_m37b805b2681adf63)) {
            arg1_m37b805b2681adf63.drop(arg2_m37b805b2681adf63, false);
         }

         return arg0_m37b805b2681adf63;
      }
   }

   public static ItemStack createFilledResult(ItemStack arg0_m13d548374a1d6c93, Player arg1_m13d548374a1d6c93, ItemStack arg2_m13d548374a1d6c93) {
      return createFilledResult(arg0_m13d548374a1d6c93, arg1_m13d548374a1d6c93, arg2_m13d548374a1d6c93, true);
   }

   public static void onContainerDestroyed(ItemEntity arg0_m97132916d7efec2a, Iterable<ItemStack> arg1_m97132916d7efec2a) {
      Level local2_1_m97132916d7efec2a = arg0_m97132916d7efec2a.level();
      if (!local2_1_m97132916d7efec2a.isClientSide) {
         arg1_m97132916d7efec2a.forEach(
            arg2_md7865fb70401d7a3 -> local2_1_m97132916d7efec2a.addFreshEntity(
               new ItemEntity(
                  local2_1_m97132916d7efec2a,
                  arg0_m97132916d7efec2a.getX(),
                  arg0_m97132916d7efec2a.getY(),
                  arg0_m97132916d7efec2a.getZ(),
                  arg2_md7865fb70401d7a3
               )
            )
         );
      }
   }

   public static InteractionResult startUsingInstantly(Level arg0_m4cfbeb1e0548378b, Player arg1_m4cfbeb1e0548378b, InteractionHand arg2_m4cfbeb1e0548378b) {
      arg1_m4cfbeb1e0548378b.startUsingItem(arg2_m4cfbeb1e0548378b);
      return InteractionResult.CONSUME;
   }
}
