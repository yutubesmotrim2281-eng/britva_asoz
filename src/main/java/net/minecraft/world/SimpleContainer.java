package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SimpleContainer implements Container, StackedContentsCompatible {
   private final int size;
   private final NonNullList<ItemStack> items;
   @Nullable
   private List<ContainerListener> listeners;

   public ItemStack addItem(ItemStack arg0_m47f72ca54b623d7e) {
      if (arg0_m47f72ca54b623d7e.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack local2_2_m47f72ca54b623d7e = arg0_m47f72ca54b623d7e.copy();
      this.moveItemToOccupiedSlotsWithSameType(local2_2_m47f72ca54b623d7e);
      if (local2_2_m47f72ca54b623d7e.isEmpty()) {
         return ItemStack.EMPTY;
      }

      this.moveItemToEmptySlots(local2_2_m47f72ca54b623d7e);
      return local2_2_m47f72ca54b623d7e.isEmpty() ? ItemStack.EMPTY : local2_2_m47f72ca54b623d7e;
   }

   public void removeListener(ContainerListener arg0_m4ee91137ed188a09) {
      if (this.listeners != null) {
         this.listeners.remove(arg0_m4ee91137ed188a09);
      }
   }

   public void addListener(ContainerListener arg0_mae29d8b94cbf0044) {
      if (this.listeners == null) {
         this.listeners = Lists.newArrayList();
      }

      this.listeners.add(arg0_mae29d8b94cbf0044);
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_m3d8ba41afe93a747 : this.items) {
         if (!local2_2_m3d8ba41afe93a747.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void fromTag(ListTag arg0_mbccf07812284a601, HolderLookup.Provider arg1_mbccf07812284a601) {
      this.clearContent();

      for (int local3_1_mbccf07812284a601 = 0; local3_1_mbccf07812284a601 < arg0_mbccf07812284a601.size(); local3_1_mbccf07812284a601++) {
         ItemStack.parse(arg1_mbccf07812284a601, arg0_mbccf07812284a601.getCompound(local3_1_mbccf07812284a601)).ifPresent(this::addItem);
      }
   }

   private void moveItemToEmptySlots(ItemStack arg0_m992b0f4c78e48a7d) {
      for (int local2_1_m992b0f4c78e48a7d = 0; local2_1_m992b0f4c78e48a7d < this.size; local2_1_m992b0f4c78e48a7d++) {
         ItemStack local3_2_m992b0f4c78e48a7d = this.getItem(local2_1_m992b0f4c78e48a7d);
         if (local3_2_m992b0f4c78e48a7d.isEmpty()) {
            this.setItem(local2_1_m992b0f4c78e48a7d, arg0_m992b0f4c78e48a7d.copyAndClear());
            return;
         }
      }
   }

   @Override
   public void setItem(int arg0_me392dd09eeed84eb, ItemStack arg1_me392dd09eeed84eb) {
      this.items.set(arg0_me392dd09eeed84eb, arg1_me392dd09eeed84eb);
      arg1_me392dd09eeed84eb.limitSize(this.getMaxStackSize(arg1_me392dd09eeed84eb));
      this.setChanged();
   }

   public List<ItemStack> removeAllItems() {
      List<ItemStack> local1_1_maa915df0695c8a7b = this.items
         .stream()
         .filter(arg0_m3585575d7a8354e3 -> !arg0_m3585575d7a8354e3.isEmpty())
         .collect(Collectors.toList());
      this.clearContent();
      return local1_1_maa915df0695c8a7b;
   }

   private void moveItemToOccupiedSlotsWithSameType(ItemStack arg0_ma1d6784f5caefaf4) {
      for (int local2_1_ma1d6784f5caefaf4 = 0; local2_1_ma1d6784f5caefaf4 < this.size; local2_1_ma1d6784f5caefaf4++) {
         ItemStack local3_2_ma1d6784f5caefaf4 = this.getItem(local2_1_ma1d6784f5caefaf4);
         if (ItemStack.isSameItemSameComponents(local3_2_ma1d6784f5caefaf4, arg0_ma1d6784f5caefaf4)) {
            this.moveItemsBetweenStacks(arg0_ma1d6784f5caefaf4, local3_2_ma1d6784f5caefaf4);
            if (arg0_ma1d6784f5caefaf4.isEmpty()) {
               return;
            }
         }
      }
   }

   private void moveItemsBetweenStacks(ItemStack arg0_m8eccf37b01851c68, ItemStack arg1_m8eccf37b01851c68) {
      int local3_1_m8eccf37b01851c68 = this.getMaxStackSize(arg1_m8eccf37b01851c68);
      int local4_2_m8eccf37b01851c68 = Math.min(arg0_m8eccf37b01851c68.getCount(), local3_1_m8eccf37b01851c68 - arg1_m8eccf37b01851c68.getCount());
      if (local4_2_m8eccf37b01851c68 > 0) {
         arg1_m8eccf37b01851c68.grow(local4_2_m8eccf37b01851c68);
         arg0_m8eccf37b01851c68.shrink(local4_2_m8eccf37b01851c68);
         this.setChanged();
      }
   }

   public NonNullList<ItemStack> getItems() {
      return this.items;
   }

   public boolean canAddItem(ItemStack arg0_m9d99f5a9db4d8adc) {
      boolean local2_1_m9d99f5a9db4d8adc = false;

      for (ItemStack local4_3_m9d99f5a9db4d8adc : this.items) {
         if (local4_3_m9d99f5a9db4d8adc.isEmpty()
            || ItemStack.isSameItemSameComponents(local4_3_m9d99f5a9db4d8adc, arg0_m9d99f5a9db4d8adc)
               && local4_3_m9d99f5a9db4d8adc.getCount() < local4_3_m9d99f5a9db4d8adc.getMaxStackSize()) {
            local2_1_m9d99f5a9db4d8adc = true;
            break;
         }
      }

      return local2_1_m9d99f5a9db4d8adc;
   }

   @Override
   public int getContainerSize() {
      return this.size;
   }

   @Override
   public String toString() {
      return this.items.stream().filter(arg0_m36f5a8d393e79f1a -> !arg0_m36f5a8d393e79f1a.isEmpty()).collect(Collectors.toList()).toString();
   }

   public ItemStack removeItemType(Item arg0_m071a5efce0fd405e, int arg1_m071a5efce0fd405e) {
      ItemStack local3_1_m071a5efce0fd405e = new ItemStack(arg0_m071a5efce0fd405e, 0);

      for (int local4_2_m071a5efce0fd405e = this.size - 1; local4_2_m071a5efce0fd405e >= 0; local4_2_m071a5efce0fd405e--) {
         ItemStack local5_3_m071a5efce0fd405e = this.getItem(local4_2_m071a5efce0fd405e);
         if (local5_3_m071a5efce0fd405e.getItem().equals(arg0_m071a5efce0fd405e)) {
            int local6_4_m071a5efce0fd405e = arg1_m071a5efce0fd405e - local3_1_m071a5efce0fd405e.getCount();
            ItemStack local7_5_m071a5efce0fd405e = local5_3_m071a5efce0fd405e.split(local6_4_m071a5efce0fd405e);
            local3_1_m071a5efce0fd405e.grow(local7_5_m071a5efce0fd405e.getCount());
            if (local3_1_m071a5efce0fd405e.getCount() == arg1_m071a5efce0fd405e) {
               break;
            }
         }
      }

      if (!local3_1_m071a5efce0fd405e.isEmpty()) {
         this.setChanged();
      }

      return local3_1_m071a5efce0fd405e;
   }

   @Override
   public ItemStack getItem(int arg0_m82a71403f002d53d) {
      return arg0_m82a71403f002d53d >= 0 && arg0_m82a71403f002d53d < this.items.size() ? this.items.get(arg0_m82a71403f002d53d) : ItemStack.EMPTY;
   }

   @Override
   public void setChanged() {
      if (this.listeners != null) {
         for (ContainerListener local2_2_m6504f03b52924e55 : this.listeners) {
            local2_2_m6504f03b52924e55.containerChanged(this);
         }
      }
   }

   public SimpleContainer(int arg0_mbdd0c0c67eae3a19) {
      this.size = arg0_mbdd0c0c67eae3a19;
      this.items = NonNullList.withSize(arg0_mbdd0c0c67eae3a19, ItemStack.EMPTY);
   }

   @Override
   public void fillStackedContents(StackedItemContents arg0_m9a4ed8256c3d48f0) {
      for (ItemStack local3_2_m9a4ed8256c3d48f0 : this.items) {
         arg0_m9a4ed8256c3d48f0.accountStack(local3_2_m9a4ed8256c3d48f0);
      }
   }

   @Override
   public void clearContent() {
      this.items.clear();
      this.setChanged();
   }

   public ListTag createTag(HolderLookup.Provider arg0_m7187dbea90af24b4) {
      ListTag local2_1_m7187dbea90af24b4 = new ListTag();

      for (int local3_2_m7187dbea90af24b4 = 0; local3_2_m7187dbea90af24b4 < this.getContainerSize(); local3_2_m7187dbea90af24b4++) {
         ItemStack local4_3_m7187dbea90af24b4 = this.getItem(local3_2_m7187dbea90af24b4);
         if (!local4_3_m7187dbea90af24b4.isEmpty()) {
            local2_1_m7187dbea90af24b4.add(local4_3_m7187dbea90af24b4.save(arg0_m7187dbea90af24b4));
         }
      }

      return local2_1_m7187dbea90af24b4;
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_m636b9eea75e59883) {
      ItemStack local2_1_m636b9eea75e59883 = this.items.get(arg0_m636b9eea75e59883);
      if (local2_1_m636b9eea75e59883.isEmpty()) {
         return ItemStack.EMPTY;
      }

      this.items.set(arg0_m636b9eea75e59883, ItemStack.EMPTY);
      return local2_1_m636b9eea75e59883;
   }

   @Override
   public ItemStack removeItem(int arg0_md06cd656e8f5cf2e, int arg1_md06cd656e8f5cf2e) {
      ItemStack local3_1_md06cd656e8f5cf2e = ContainerHelper.removeItem(this.items, arg0_md06cd656e8f5cf2e, arg1_md06cd656e8f5cf2e);
      if (!local3_1_md06cd656e8f5cf2e.isEmpty()) {
         this.setChanged();
      }

      return local3_1_md06cd656e8f5cf2e;
   }

   @Override
   public boolean stillValid(Player arg0_m96176f55fdde0e24) {
      return true;
   }

   public SimpleContainer(ItemStack... arg0_md721db67bd3e27fd) {
      this.size = arg0_md721db67bd3e27fd.length;
      this.items = NonNullList.of(ItemStack.EMPTY, arg0_md721db67bd3e27fd);
   }
}
