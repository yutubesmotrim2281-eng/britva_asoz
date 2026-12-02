package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;

public class PlayerEnderChestContainer extends SimpleContainer {
   @Nullable
   private EnderChestBlockEntity activeChest;

   @Override
   public boolean stillValid(Player arg0_m94dcebbdc3be2aae) {
      return this.activeChest != null && !this.activeChest.stillValid(arg0_m94dcebbdc3be2aae) ? false : super.stillValid(arg0_m94dcebbdc3be2aae);
   }

   @Override
   public void fromTag(ListTag arg0_me2a039602de4e849, HolderLookup.Provider arg1_me2a039602de4e849) {
      for (int local3_1_me2a039602de4e849 = 0; local3_1_me2a039602de4e849 < this.getContainerSize(); local3_1_me2a039602de4e849++) {
         this.setItem(local3_1_me2a039602de4e849, ItemStack.EMPTY);
      }

      for (int local3_3_me2a039602de4e849 = 0; local3_3_me2a039602de4e849 < arg0_me2a039602de4e849.size(); local3_3_me2a039602de4e849++) {
         CompoundTag local4_4_me2a039602de4e849 = arg0_me2a039602de4e849.getCompound(local3_3_me2a039602de4e849);
         int local5_5_me2a039602de4e849 = local4_4_me2a039602de4e849.getByte("Slot") & 255;
         if (local5_5_me2a039602de4e849 >= 0 && local5_5_me2a039602de4e849 < this.getContainerSize()) {
            this.setItem(local5_5_me2a039602de4e849, ItemStack.parse(arg1_me2a039602de4e849, local4_4_me2a039602de4e849).orElse(ItemStack.EMPTY));
         }
      }
   }

   @Override
   public void startOpen(Player arg0_mbb9284bd4c8b57ce) {
      if (this.activeChest != null) {
         this.activeChest.startOpen(arg0_mbb9284bd4c8b57ce);
      }

      super.startOpen(arg0_mbb9284bd4c8b57ce);
   }

   @Override
   public void stopOpen(Player arg0_m3f001c83149e8fde) {
      if (this.activeChest != null) {
         this.activeChest.stopOpen(arg0_m3f001c83149e8fde);
      }

      super.stopOpen(arg0_m3f001c83149e8fde);
      this.activeChest = null;
   }

   @Override
   public ListTag createTag(HolderLookup.Provider arg0_m0e3818c77397d168) {
      ListTag local2_1_m0e3818c77397d168 = new ListTag();

      for (int local3_2_m0e3818c77397d168 = 0; local3_2_m0e3818c77397d168 < this.getContainerSize(); local3_2_m0e3818c77397d168++) {
         ItemStack local4_3_m0e3818c77397d168 = this.getItem(local3_2_m0e3818c77397d168);
         if (!local4_3_m0e3818c77397d168.isEmpty()) {
            CompoundTag local5_4_m0e3818c77397d168 = new CompoundTag();
            local5_4_m0e3818c77397d168.putByte("Slot", (byte)local3_2_m0e3818c77397d168);
            local2_1_m0e3818c77397d168.add(local4_3_m0e3818c77397d168.save(arg0_m0e3818c77397d168, local5_4_m0e3818c77397d168));
         }
      }

      return local2_1_m0e3818c77397d168;
   }

   public void setActiveChest(EnderChestBlockEntity arg0_mf2ec17ff0cb42ab1) {
      this.activeChest = arg0_mf2ec17ff0cb42ab1;
   }

   public boolean isActiveChest(EnderChestBlockEntity arg0_mdcbb2e5a1579e8f4) {
      return this.activeChest == arg0_mdcbb2e5a1579e8f4;
   }

   public PlayerEnderChestContainer() {
      super(27);
   }
}
