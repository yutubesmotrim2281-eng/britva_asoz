package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class DispenserBlockEntity extends RandomizableContainerBlockEntity {
   public static final int CONTAINER_SIZE = 9;
   private NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);

   @Override
   protected void loadAdditional(CompoundTag arg0_m7db53026ea5777d7, HolderLookup.Provider arg1_m7db53026ea5777d7) {
      super.loadAdditional(arg0_m7db53026ea5777d7, arg1_m7db53026ea5777d7);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(arg0_m7db53026ea5777d7)) {
         ContainerHelper.loadAllItems(arg0_m7db53026ea5777d7, this.items, arg1_m7db53026ea5777d7);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m61faca8a76ed4f61, HolderLookup.Provider arg1_m61faca8a76ed4f61) {
      super.saveAdditional(arg0_m61faca8a76ed4f61, arg1_m61faca8a76ed4f61);
      if (!this.trySaveLootTable(arg0_m61faca8a76ed4f61)) {
         ContainerHelper.saveAllItems(arg0_m61faca8a76ed4f61, this.items, arg1_m61faca8a76ed4f61);
      }
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   public ItemStack insertItem(ItemStack arg0_m6900053bd598d463) {
      int local2_1_m6900053bd598d463 = this.getMaxStackSize(arg0_m6900053bd598d463);

      for (int local3_2_m6900053bd598d463 = 0; local3_2_m6900053bd598d463 < this.items.size(); local3_2_m6900053bd598d463++) {
         ItemStack local4_3_m6900053bd598d463 = this.items.get(local3_2_m6900053bd598d463);
         if (local4_3_m6900053bd598d463.isEmpty() || ItemStack.isSameItemSameComponents(arg0_m6900053bd598d463, local4_3_m6900053bd598d463)) {
            int local5_5_m6900053bd598d463 = Math.min(arg0_m6900053bd598d463.getCount(), local2_1_m6900053bd598d463 - local4_3_m6900053bd598d463.getCount());
            if (local5_5_m6900053bd598d463 > 0) {
               if (local4_3_m6900053bd598d463.isEmpty()) {
                  this.setItem(local3_2_m6900053bd598d463, arg0_m6900053bd598d463.split(local5_5_m6900053bd598d463));
               } else {
                  arg0_m6900053bd598d463.shrink(local5_5_m6900053bd598d463);
                  local4_3_m6900053bd598d463.grow(local5_5_m6900053bd598d463);
               }
            }

            if (arg0_m6900053bd598d463.isEmpty()) {
               break;
            }
         }
      }

      return arg0_m6900053bd598d463;
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.dispenser");
   }

   public int getRandomSlot(RandomSource arg0_m9ecb53a5a9dc67a2) {
      this.unpackLootTable(null);
      int local2_1_m9ecb53a5a9dc67a2 = -1;
      int local3_2_m9ecb53a5a9dc67a2 = 1;

      for (int local4_3_m9ecb53a5a9dc67a2 = 0; local4_3_m9ecb53a5a9dc67a2 < this.items.size(); local4_3_m9ecb53a5a9dc67a2++) {
         if (!this.items.get(local4_3_m9ecb53a5a9dc67a2).isEmpty() && arg0_m9ecb53a5a9dc67a2.nextInt(local3_2_m9ecb53a5a9dc67a2++) == 0) {
            local2_1_m9ecb53a5a9dc67a2 = local4_3_m9ecb53a5a9dc67a2;
         }
      }

      return local2_1_m9ecb53a5a9dc67a2;
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_mfae870165f590b82) {
      this.items = arg0_mfae870165f590b82;
   }

   public DispenserBlockEntity(BlockPos arg0_m61ba785341fac36e, BlockState arg1_m61ba785341fac36e) {
      this(BlockEntityType.DISPENSER, arg0_m61ba785341fac36e, arg1_m61ba785341fac36e);
   }

   @Override
   public int getContainerSize() {
      return 9;
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_mf06e8211e92a7410, Inventory arg1_mf06e8211e92a7410) {
      return new DispenserMenu(arg0_mf06e8211e92a7410, arg1_mf06e8211e92a7410, this);
   }

   protected DispenserBlockEntity(BlockEntityType<?> arg0_mb7a44b370165008a, BlockPos arg1_mb7a44b370165008a, BlockState arg2_mb7a44b370165008a) {
      super(arg0_mb7a44b370165008a, arg1_mb7a44b370165008a, arg2_mb7a44b370165008a);
   }
}
