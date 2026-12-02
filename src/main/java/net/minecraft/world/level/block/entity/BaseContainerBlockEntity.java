package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BaseContainerBlockEntity extends BlockEntity implements Nameable, MenuProvider, Container {
   private LockCode lockKey = LockCode.NO_LOCK;
   @Nullable
   private Component name;

   protected abstract Component getDefaultName();

   @Override
   public ItemStack getItem(int arg0_m21d3fe5b90e9dbc3) {
      return this.getItems().get(arg0_m21d3fe5b90e9dbc3);
   }

   @Override
   public void setItem(int arg0_m9277d7e408d05ac9, ItemStack arg1_m9277d7e408d05ac9) {
      this.getItems().set(arg0_m9277d7e408d05ac9, arg1_m9277d7e408d05ac9);
      arg1_m9277d7e408d05ac9.limitSize(this.getMaxStackSize(arg1_m9277d7e408d05ac9));
      this.setChanged();
   }

   @Override
   public void clearContent() {
      this.getItems().clear();
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_m05d2bbdbab243ba3) {
      return ContainerHelper.takeItem(this.getItems(), arg0_m05d2bbdbab243ba3);
   }

   @Override
   public ItemStack removeItem(int arg0_m721858d260d3d8b2, int arg1_m721858d260d3d8b2) {
      ItemStack local3_1_m721858d260d3d8b2 = ContainerHelper.removeItem(this.getItems(), arg0_m721858d260d3d8b2, arg1_m721858d260d3d8b2);
      if (!local3_1_m721858d260d3d8b2.isEmpty()) {
         this.setChanged();
      }

      return local3_1_m721858d260d3d8b2;
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_m15763b6f20416d97 : this.getItems()) {
         if (!local2_2_m15763b6f20416d97.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m98648497f6f149c5, HolderLookup.Provider arg1_m98648497f6f149c5) {
      super.loadAdditional(arg0_m98648497f6f149c5, arg1_m98648497f6f149c5);
      this.lockKey = LockCode.fromTag(arg0_m98648497f6f149c5, arg1_m98648497f6f149c5);
      if (arg0_m98648497f6f149c5.contains("CustomName", 8)) {
         this.name = parseCustomNameSafe(arg0_m98648497f6f149c5.getString("CustomName"), arg1_m98648497f6f149c5);
      }
   }

   @Nullable
   @Override
   public AbstractContainerMenu createMenu(int arg0_m73fa2718a566da2c, Inventory arg1_m73fa2718a566da2c, Player arg2_m73fa2718a566da2c) {
      return this.canOpen(arg2_m73fa2718a566da2c) ? this.createMenu(arg0_m73fa2718a566da2c, arg1_m73fa2718a566da2c) : null;
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_md3b4c3207bfd2b84) {
      super.applyImplicitComponents(arg0_md3b4c3207bfd2b84);
      this.name = arg0_md3b4c3207bfd2b84.get(DataComponents.CUSTOM_NAME);
      this.lockKey = arg0_md3b4c3207bfd2b84.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
      arg0_md3b4c3207bfd2b84.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
   }

   @Override
   public Component getName() {
      return this.name != null ? this.name : this.getDefaultName();
   }

   @Override
   public boolean stillValid(Player arg0_m75da8012568b66d9) {
      return Container.stillValidBlockEntity(this, arg0_m75da8012568b66d9);
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_md120065a9ff3110f) {
      super.collectImplicitComponents(arg0_md120065a9ff3110f);
      arg0_md120065a9ff3110f.set(DataComponents.CUSTOM_NAME, this.name);
      if (!this.lockKey.equals(LockCode.NO_LOCK)) {
         arg0_md120065a9ff3110f.set(DataComponents.LOCK, this.lockKey);
      }

      arg0_md120065a9ff3110f.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
   }

   public static boolean canUnlock(Player arg0_m78d2aa5565403abc, LockCode arg1_m78d2aa5565403abc, Component arg2_m78d2aa5565403abc) {
      if (!arg0_m78d2aa5565403abc.isSpectator() && !arg1_m78d2aa5565403abc.unlocksWith(arg0_m78d2aa5565403abc.getMainHandItem())) {
         arg0_m78d2aa5565403abc.displayClientMessage(Component.translatable("container.isLocked", arg2_m78d2aa5565403abc), true);
         arg0_m78d2aa5565403abc.playNotifySound(SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 1.0F);
         return false;
      } else {
         return true;
      }
   }

   protected abstract NonNullList<ItemStack> getItems();

   protected abstract AbstractContainerMenu createMenu(int var1, Inventory var2);

   protected BaseContainerBlockEntity(BlockEntityType<?> arg0_mcc6fe97b36895d4c, BlockPos arg1_mcc6fe97b36895d4c, BlockState arg2_mcc6fe97b36895d4c) {
      super(arg0_mcc6fe97b36895d4c, arg1_mcc6fe97b36895d4c, arg2_mcc6fe97b36895d4c);
   }

   public boolean canOpen(Player arg0_m8a2564cb98865b77) {
      return canUnlock(arg0_m8a2564cb98865b77, this.lockKey, this.getDisplayName());
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_mf3a88ab6d58c37f4) {
      arg0_mf3a88ab6d58c37f4.remove("CustomName");
      arg0_mf3a88ab6d58c37f4.remove("lock");
      arg0_mf3a88ab6d58c37f4.remove("Items");
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mbad74759b325c946, HolderLookup.Provider arg1_mbad74759b325c946) {
      super.saveAdditional(arg0_mbad74759b325c946, arg1_mbad74759b325c946);
      this.lockKey.addToTag(arg0_mbad74759b325c946, arg1_mbad74759b325c946);
      if (this.name != null) {
         arg0_mbad74759b325c946.putString("CustomName", Component.Serializer.toJson(this.name, arg1_mbad74759b325c946));
      }
   }

   @Nullable
   @Override
   public Component getCustomName() {
      return this.name;
   }

   @Override
   public Component getDisplayName() {
      return this.getName();
   }

   protected abstract void setItems(NonNullList<ItemStack> var1);
}
