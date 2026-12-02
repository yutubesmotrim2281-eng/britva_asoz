package net.minecraft.world.entity.player;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class Inventory implements Nameable, Container {
   public static final int POP_TIME_DURATION = 5;
   public static final int INVENTORY_SIZE = 36;
   public static final int SELECTION_SIZE = 9;
   public static final int SLOT_OFFHAND = 40;
   public static final int NOT_FOUND_INDEX = -1;
   public final NonNullList<ItemStack> items = NonNullList.withSize(36, ItemStack.EMPTY);
   public final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);
   public final NonNullList<ItemStack> offhand = NonNullList.withSize(1, ItemStack.EMPTY);
   private final List<NonNullList<ItemStack>> compartments = ImmutableList.of(this.items, this.armor, this.offhand);
   public int selected;
   public final Player player;
   private int timesChanged;

   public void placeItemBackInInventory(ItemStack arg0_mbabb36daa28a1530, boolean arg1_mbabb36daa28a1530) {
      while (!arg0_mbabb36daa28a1530.isEmpty()) {
         int local3_1_mbabb36daa28a1530 = this.getSlotWithRemainingSpace(arg0_mbabb36daa28a1530);
         if (local3_1_mbabb36daa28a1530 == -1) {
            local3_1_mbabb36daa28a1530 = this.getFreeSlot();
         }

         if (local3_1_mbabb36daa28a1530 == -1) {
            this.player.drop(arg0_mbabb36daa28a1530, false);
            break;
         }

         int local4_4_mbabb36daa28a1530 = arg0_mbabb36daa28a1530.getMaxStackSize() - this.getItem(local3_1_mbabb36daa28a1530).getCount();
         if (this.add(local3_1_mbabb36daa28a1530, arg0_mbabb36daa28a1530.split(local4_4_mbabb36daa28a1530))
            && arg1_mbabb36daa28a1530
            && this.player instanceof ServerPlayer local5_5_mbabb36daa28a1530) {
            local5_5_mbabb36daa28a1530.connection.send(this.createInventoryUpdatePacket(local3_1_mbabb36daa28a1530));
         }
      }
   }

   @Override
   public void setItem(int arg0_m58cfaf300d04076e, ItemStack arg1_m58cfaf300d04076e) {
      NonNullList<ItemStack> local3_1_m58cfaf300d04076e = null;

      for (NonNullList<ItemStack> local5_3_m58cfaf300d04076e : this.compartments) {
         if (arg0_m58cfaf300d04076e < local5_3_m58cfaf300d04076e.size()) {
            local3_1_m58cfaf300d04076e = local5_3_m58cfaf300d04076e;
            break;
         }

         arg0_m58cfaf300d04076e -= local5_3_m58cfaf300d04076e.size();
      }

      if (local3_1_m58cfaf300d04076e != null) {
         local3_1_m58cfaf300d04076e.set(arg0_m58cfaf300d04076e, arg1_m58cfaf300d04076e);
      }
   }

   public static int getSelectionSize() {
      return 9;
   }

   public boolean add(ItemStack arg0_m214830eb59c7b767) {
      return this.add(-1, arg0_m214830eb59c7b767);
   }

   public ListTag save(ListTag arg0_m2ee8eb698b37c9bb) {
      for (int local2_1_m2ee8eb698b37c9bb = 0; local2_1_m2ee8eb698b37c9bb < this.items.size(); local2_1_m2ee8eb698b37c9bb++) {
         if (!this.items.get(local2_1_m2ee8eb698b37c9bb).isEmpty()) {
            CompoundTag local3_2_m2ee8eb698b37c9bb = new CompoundTag();
            local3_2_m2ee8eb698b37c9bb.putByte("Slot", (byte)local2_1_m2ee8eb698b37c9bb);
            arg0_m2ee8eb698b37c9bb.add(this.items.get(local2_1_m2ee8eb698b37c9bb).save(this.player.registryAccess(), local3_2_m2ee8eb698b37c9bb));
         }
      }

      for (int local2_5_m2ee8eb698b37c9bb = 0; local2_5_m2ee8eb698b37c9bb < this.armor.size(); local2_5_m2ee8eb698b37c9bb++) {
         if (!this.armor.get(local2_5_m2ee8eb698b37c9bb).isEmpty()) {
            CompoundTag local3_6_m2ee8eb698b37c9bb = new CompoundTag();
            local3_6_m2ee8eb698b37c9bb.putByte("Slot", (byte)(local2_5_m2ee8eb698b37c9bb + 100));
            arg0_m2ee8eb698b37c9bb.add(this.armor.get(local2_5_m2ee8eb698b37c9bb).save(this.player.registryAccess(), local3_6_m2ee8eb698b37c9bb));
         }
      }

      for (int local2_9_m2ee8eb698b37c9bb = 0; local2_9_m2ee8eb698b37c9bb < this.offhand.size(); local2_9_m2ee8eb698b37c9bb++) {
         if (!this.offhand.get(local2_9_m2ee8eb698b37c9bb).isEmpty()) {
            CompoundTag local3_10_m2ee8eb698b37c9bb = new CompoundTag();
            local3_10_m2ee8eb698b37c9bb.putByte("Slot", (byte)(local2_9_m2ee8eb698b37c9bb + 150));
            arg0_m2ee8eb698b37c9bb.add(this.offhand.get(local2_9_m2ee8eb698b37c9bb).save(this.player.registryAccess(), local3_10_m2ee8eb698b37c9bb));
         }
      }

      return arg0_m2ee8eb698b37c9bb;
   }

   @Override
   public ItemStack getItem(int arg0_m73f6375eda28ad0b) {
      List<ItemStack> local2_1_m73f6375eda28ad0b = null;

      for (NonNullList<ItemStack> local4_3_m73f6375eda28ad0b : this.compartments) {
         if (arg0_m73f6375eda28ad0b < local4_3_m73f6375eda28ad0b.size()) {
            local2_1_m73f6375eda28ad0b = local4_3_m73f6375eda28ad0b;
            break;
         }

         arg0_m73f6375eda28ad0b -= local4_3_m73f6375eda28ad0b.size();
      }

      return local2_1_m73f6375eda28ad0b == null ? ItemStack.EMPTY : local2_1_m73f6375eda28ad0b.get(arg0_m73f6375eda28ad0b);
   }

   public void pickSlot(int arg0_m18467e9ade33581f) {
      this.selected = this.getSuitableHotbarSlot();
      ItemStack local2_1_m18467e9ade33581f = this.items.get(this.selected);
      this.items.set(this.selected, this.items.get(arg0_m18467e9ade33581f));
      this.items.set(arg0_m18467e9ade33581f, local2_1_m18467e9ade33581f);
   }

   public void fillStackedContents(StackedItemContents arg0_mca10755bf5d89db8) {
      for (ItemStack local3_2_mca10755bf5d89db8 : this.items) {
         arg0_mca10755bf5d89db8.accountSimpleStack(local3_2_mca10755bf5d89db8);
      }
   }

   public void removeItem(ItemStack arg0_m056d920a6184c58c) {
      for (NonNullList<ItemStack> local3_2_m056d920a6184c58c : this.compartments) {
         for (int local4_3_m056d920a6184c58c = 0; local4_3_m056d920a6184c58c < local3_2_m056d920a6184c58c.size(); local4_3_m056d920a6184c58c++) {
            if (local3_2_m056d920a6184c58c.get(local4_3_m056d920a6184c58c) == arg0_m056d920a6184c58c) {
               local3_2_m056d920a6184c58c.set(local4_3_m056d920a6184c58c, ItemStack.EMPTY);
               break;
            }
         }
      }
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_m4cb26474818fde6a) {
      NonNullList<ItemStack> local2_1_m4cb26474818fde6a = null;

      for (NonNullList<ItemStack> local4_3_m4cb26474818fde6a : this.compartments) {
         if (arg0_m4cb26474818fde6a < local4_3_m4cb26474818fde6a.size()) {
            local2_1_m4cb26474818fde6a = local4_3_m4cb26474818fde6a;
            break;
         }

         arg0_m4cb26474818fde6a -= local4_3_m4cb26474818fde6a.size();
      }

      if (local2_1_m4cb26474818fde6a != null && !local2_1_m4cb26474818fde6a.get(arg0_m4cb26474818fde6a).isEmpty()) {
         ItemStack local3_7_m4cb26474818fde6a = local2_1_m4cb26474818fde6a.get(arg0_m4cb26474818fde6a);
         local2_1_m4cb26474818fde6a.set(arg0_m4cb26474818fde6a, ItemStack.EMPTY);
         return local3_7_m4cb26474818fde6a;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public boolean contains(TagKey<Item> arg0_m8e36101652377dbf) {
      for (List<ItemStack> local3_2_m8e36101652377dbf : this.compartments) {
         for (ItemStack local5_4_m8e36101652377dbf : local3_2_m8e36101652377dbf) {
            if (!local5_4_m8e36101652377dbf.isEmpty() && local5_4_m8e36101652377dbf.is(arg0_m8e36101652377dbf)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public int getContainerSize() {
      return this.items.size() + this.armor.size() + this.offhand.size();
   }

   private int addResource(int arg0_ma4feba44fa88d98c, ItemStack arg1_ma4feba44fa88d98c) {
      int local3_1_ma4feba44fa88d98c = arg1_ma4feba44fa88d98c.getCount();
      ItemStack local4_2_ma4feba44fa88d98c = this.getItem(arg0_ma4feba44fa88d98c);
      if (local4_2_ma4feba44fa88d98c.isEmpty()) {
         local4_2_ma4feba44fa88d98c = arg1_ma4feba44fa88d98c.copyWithCount(0);
         this.setItem(arg0_ma4feba44fa88d98c, local4_2_ma4feba44fa88d98c);
      }

      int local5_4_ma4feba44fa88d98c = this.getMaxStackSize(local4_2_ma4feba44fa88d98c) - local4_2_ma4feba44fa88d98c.getCount();
      int local6_5_ma4feba44fa88d98c = Math.min(local3_1_ma4feba44fa88d98c, local5_4_ma4feba44fa88d98c);
      if (local6_5_ma4feba44fa88d98c == 0) {
         return local3_1_ma4feba44fa88d98c;
      }

      local3_1_ma4feba44fa88d98c -= local6_5_ma4feba44fa88d98c;
      local4_2_ma4feba44fa88d98c.grow(local6_5_ma4feba44fa88d98c);
      local4_2_ma4feba44fa88d98c.setPopTime(5);
      return local3_1_ma4feba44fa88d98c;
   }

   public void tick() {
      for (NonNullList<ItemStack> local2_2_m513a4b8c0980c71a : this.compartments) {
         for (int local3_3_m513a4b8c0980c71a = 0; local3_3_m513a4b8c0980c71a < local2_2_m513a4b8c0980c71a.size(); local3_3_m513a4b8c0980c71a++) {
            if (!local2_2_m513a4b8c0980c71a.get(local3_3_m513a4b8c0980c71a).isEmpty()) {
               local2_2_m513a4b8c0980c71a.get(local3_3_m513a4b8c0980c71a)
                  .inventoryTick(this.player.level(), this.player, local3_3_m513a4b8c0980c71a, this.selected == local3_3_m513a4b8c0980c71a);
            }
         }
      }
   }

   @Override
   public ItemStack removeItem(int arg0_md792e2161ef7385a, int arg1_md792e2161ef7385a) {
      List<ItemStack> local3_1_md792e2161ef7385a = null;

      for (NonNullList<ItemStack> local5_3_md792e2161ef7385a : this.compartments) {
         if (arg0_md792e2161ef7385a < local5_3_md792e2161ef7385a.size()) {
            local3_1_md792e2161ef7385a = local5_3_md792e2161ef7385a;
            break;
         }

         arg0_md792e2161ef7385a -= local5_3_md792e2161ef7385a.size();
      }

      return local3_1_md792e2161ef7385a != null && !local3_1_md792e2161ef7385a.get(arg0_md792e2161ef7385a).isEmpty()
         ? ContainerHelper.removeItem(local3_1_md792e2161ef7385a, arg0_md792e2161ef7385a, arg1_md792e2161ef7385a)
         : ItemStack.EMPTY;
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_me890c5ae6b37c329 : this.items) {
         if (!local2_2_me890c5ae6b37c329.isEmpty()) {
            return false;
         }
      }

      for (ItemStack local2_6_me890c5ae6b37c329 : this.armor) {
         if (!local2_6_me890c5ae6b37c329.isEmpty()) {
            return false;
         }
      }

      for (ItemStack local2_10_me890c5ae6b37c329 : this.offhand) {
         if (!local2_10_me890c5ae6b37c329.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public int findSlotMatchingCraftingIngredient(Holder<Item> arg0_m36a0ba1f4ec00476, ItemStack arg1_m36a0ba1f4ec00476) {
      for (int local3_1_m36a0ba1f4ec00476 = 0; local3_1_m36a0ba1f4ec00476 < this.items.size(); local3_1_m36a0ba1f4ec00476++) {
         ItemStack local4_2_m36a0ba1f4ec00476 = this.items.get(local3_1_m36a0ba1f4ec00476);
         if (!local4_2_m36a0ba1f4ec00476.isEmpty()
            && local4_2_m36a0ba1f4ec00476.is(arg0_m36a0ba1f4ec00476)
            && isUsableForCrafting(local4_2_m36a0ba1f4ec00476)
            && (arg1_m36a0ba1f4ec00476.isEmpty() || ItemStack.isSameItemSameComponents(arg1_m36a0ba1f4ec00476, local4_2_m36a0ba1f4ec00476))) {
            return local3_1_m36a0ba1f4ec00476;
         }
      }

      return -1;
   }

   public int getTimesChanged() {
      return this.timesChanged;
   }

   public ItemStack removeFromSelected(boolean arg0_ma7c6cb5eb03fa8c1) {
      ItemStack local2_1_ma7c6cb5eb03fa8c1 = this.getSelected();
      return local2_1_ma7c6cb5eb03fa8c1.isEmpty()
         ? ItemStack.EMPTY
         : this.removeItem(this.selected, arg0_ma7c6cb5eb03fa8c1 ? local2_1_ma7c6cb5eb03fa8c1.getCount() : 1);
   }

   public boolean contains(Predicate<ItemStack> arg0_mc65c83a035555a02) {
      for (List<ItemStack> local3_2_mc65c83a035555a02 : this.compartments) {
         for (ItemStack local5_4_mc65c83a035555a02 : local3_2_mc65c83a035555a02) {
            if (arg0_mc65c83a035555a02.test(local5_4_mc65c83a035555a02)) {
               return true;
            }
         }
      }

      return false;
   }

   public int getFreeSlot() {
      for (int local1_1_m385d1a3077981d11 = 0; local1_1_m385d1a3077981d11 < this.items.size(); local1_1_m385d1a3077981d11++) {
         if (this.items.get(local1_1_m385d1a3077981d11).isEmpty()) {
            return local1_1_m385d1a3077981d11;
         }
      }

      return -1;
   }

   public int getSuitableHotbarSlot() {
      for (int local1_1_ma839bd8ab7216a91 = 0; local1_1_ma839bd8ab7216a91 < 9; local1_1_ma839bd8ab7216a91++) {
         int local2_2_ma839bd8ab7216a91 = (this.selected + local1_1_ma839bd8ab7216a91) % 9;
         if (this.items.get(local2_2_ma839bd8ab7216a91).isEmpty()) {
            return local2_2_ma839bd8ab7216a91;
         }
      }

      for (int local1_5_ma839bd8ab7216a91 = 0; local1_5_ma839bd8ab7216a91 < 9; local1_5_ma839bd8ab7216a91++) {
         int local2_6_ma839bd8ab7216a91 = (this.selected + local1_5_ma839bd8ab7216a91) % 9;
         if (!this.items.get(local2_6_ma839bd8ab7216a91).isEnchanted()) {
            return local2_6_ma839bd8ab7216a91;
         }
      }

      return this.selected;
   }

   public void placeItemBackInInventory(ItemStack arg0_m30d90cde46b534cb) {
      this.placeItemBackInInventory(arg0_m30d90cde46b534cb, true);
   }

   public ItemStack getSelected() {
      return isHotbarSlot(this.selected) ? this.items.get(this.selected) : ItemStack.EMPTY;
   }

   public ClientboundSetPlayerInventoryPacket createInventoryUpdatePacket(int arg0_mdb999c3739fb7f51) {
      return new ClientboundSetPlayerInventoryPacket(arg0_mdb999c3739fb7f51, this.getItem(arg0_mdb999c3739fb7f51).copy());
   }

   @Override
   public Component getName() {
      return Component.translatable("container.inventory");
   }

   @Override
   public boolean stillValid(Player arg0_m07f124153c68d8e2) {
      return arg0_m07f124153c68d8e2.canInteractWithEntity(this.player, 4.0);
   }

   public float getDestroySpeed(BlockState arg0_m018f26fce4f4ae0d) {
      return this.items.get(this.selected).getDestroySpeed(arg0_m018f26fce4f4ae0d);
   }

   public void load(ListTag arg0_m7b9447d4956c8564) {
      this.items.clear();
      this.armor.clear();
      this.offhand.clear();

      for (int local2_1_m7b9447d4956c8564 = 0; local2_1_m7b9447d4956c8564 < arg0_m7b9447d4956c8564.size(); local2_1_m7b9447d4956c8564++) {
         CompoundTag local3_2_m7b9447d4956c8564 = arg0_m7b9447d4956c8564.getCompound(local2_1_m7b9447d4956c8564);
         int local4_3_m7b9447d4956c8564 = local3_2_m7b9447d4956c8564.getByte("Slot") & 255;
         ItemStack local5_4_m7b9447d4956c8564 = ItemStack.parse(this.player.registryAccess(), local3_2_m7b9447d4956c8564).orElse(ItemStack.EMPTY);
         if (local4_3_m7b9447d4956c8564 >= 0 && local4_3_m7b9447d4956c8564 < this.items.size()) {
            this.items.set(local4_3_m7b9447d4956c8564, local5_4_m7b9447d4956c8564);
         } else if (local4_3_m7b9447d4956c8564 >= 100 && local4_3_m7b9447d4956c8564 < this.armor.size() + 100) {
            this.armor.set(local4_3_m7b9447d4956c8564 - 100, local5_4_m7b9447d4956c8564);
         } else if (local4_3_m7b9447d4956c8564 >= 150 && local4_3_m7b9447d4956c8564 < this.offhand.size() + 150) {
            this.offhand.set(local4_3_m7b9447d4956c8564 - 150, local5_4_m7b9447d4956c8564);
         }
      }
   }

   public int clearOrCountMatchingItems(Predicate<ItemStack> arg0_mce095773ce278e0e, int arg1_mce095773ce278e0e, Container arg2_mce095773ce278e0e) {
      int local4_1_mce095773ce278e0e = 0;
      boolean local5_4_mce095773ce278e0e = arg1_mce095773ce278e0e == 0;
      local4_1_mce095773ce278e0e += ContainerHelper.clearOrCountMatchingItems(
         this, arg0_mce095773ce278e0e, arg1_mce095773ce278e0e - local4_1_mce095773ce278e0e, local5_4_mce095773ce278e0e
      );
      local4_1_mce095773ce278e0e += ContainerHelper.clearOrCountMatchingItems(
         arg2_mce095773ce278e0e, arg0_mce095773ce278e0e, arg1_mce095773ce278e0e - local4_1_mce095773ce278e0e, local5_4_mce095773ce278e0e
      );
      ItemStack local6_5_mce095773ce278e0e = this.player.containerMenu.getCarried();
      local4_1_mce095773ce278e0e += ContainerHelper.clearOrCountMatchingItems(
         local6_5_mce095773ce278e0e, arg0_mce095773ce278e0e, arg1_mce095773ce278e0e - local4_1_mce095773ce278e0e, local5_4_mce095773ce278e0e
      );
      if (local6_5_mce095773ce278e0e.isEmpty()) {
         this.player.containerMenu.setCarried(ItemStack.EMPTY);
      }

      return local4_1_mce095773ce278e0e;
   }

   public static boolean isHotbarSlot(int arg0_m668d8bf07a5f4609) {
      return arg0_m668d8bf07a5f4609 >= 0 && arg0_m668d8bf07a5f4609 < 9;
   }

   private boolean hasRemainingSpaceForItem(ItemStack arg0_m91aa5345d70db2eb, ItemStack arg1_m91aa5345d70db2eb) {
      return !arg0_m91aa5345d70db2eb.isEmpty()
         && ItemStack.isSameItemSameComponents(arg0_m91aa5345d70db2eb, arg1_m91aa5345d70db2eb)
         && arg0_m91aa5345d70db2eb.isStackable()
         && arg0_m91aa5345d70db2eb.getCount() < this.getMaxStackSize(arg0_m91aa5345d70db2eb);
   }

   public ItemStack getArmor(int arg0_m5533804296c08fb4) {
      return this.armor.get(arg0_m5533804296c08fb4);
   }

   public void dropAll() {
      for (List<ItemStack> local2_2_m087f4bb4fe9f72bc : this.compartments) {
         for (int local3_3_m087f4bb4fe9f72bc = 0; local3_3_m087f4bb4fe9f72bc < local2_2_m087f4bb4fe9f72bc.size(); local3_3_m087f4bb4fe9f72bc++) {
            ItemStack local4_4_m087f4bb4fe9f72bc = local2_2_m087f4bb4fe9f72bc.get(local3_3_m087f4bb4fe9f72bc);
            if (!local4_4_m087f4bb4fe9f72bc.isEmpty()) {
               this.player.drop(local4_4_m087f4bb4fe9f72bc, true, false);
               local2_2_m087f4bb4fe9f72bc.set(local3_3_m087f4bb4fe9f72bc, ItemStack.EMPTY);
            }
         }
      }
   }

   public Inventory(Player arg0_mb2978e649bc2881b) {
      this.player = arg0_mb2978e649bc2881b;
   }

   public void setSelectedHotbarSlot(int arg0_m41e351d52049476c) {
      this.selected = arg0_m41e351d52049476c;
   }

   public boolean contains(ItemStack arg0_m6a25fca56d6628b8) {
      for (List<ItemStack> local3_2_m6a25fca56d6628b8 : this.compartments) {
         for (ItemStack local5_4_m6a25fca56d6628b8 : local3_2_m6a25fca56d6628b8) {
            if (!local5_4_m6a25fca56d6628b8.isEmpty() && ItemStack.isSameItemSameComponents(local5_4_m6a25fca56d6628b8, arg0_m6a25fca56d6628b8)) {
               return true;
            }
         }
      }

      return false;
   }

   public int findSlotMatchingItem(ItemStack arg0_me05eb6f3a5b8ddc0) {
      for (int local2_1_me05eb6f3a5b8ddc0 = 0; local2_1_me05eb6f3a5b8ddc0 < this.items.size(); local2_1_me05eb6f3a5b8ddc0++) {
         if (!this.items.get(local2_1_me05eb6f3a5b8ddc0).isEmpty()
            && ItemStack.isSameItemSameComponents(arg0_me05eb6f3a5b8ddc0, this.items.get(local2_1_me05eb6f3a5b8ddc0))) {
            return local2_1_me05eb6f3a5b8ddc0;
         }
      }

      return -1;
   }

   public boolean add(int arg0_m89b74fd5164d8ff2, ItemStack arg1_m89b74fd5164d8ff2) {
      if (arg1_m89b74fd5164d8ff2.isEmpty()) {
         return false;
      }

      try {
         if (arg1_m89b74fd5164d8ff2.isDamaged()) {
            if (arg0_m89b74fd5164d8ff2 == -1) {
               arg0_m89b74fd5164d8ff2 = this.getFreeSlot();
            }

            if (arg0_m89b74fd5164d8ff2 >= 0) {
               this.items.set(arg0_m89b74fd5164d8ff2, arg1_m89b74fd5164d8ff2.copyAndClear());
               this.items.get(arg0_m89b74fd5164d8ff2).setPopTime(5);
               return true;
            } else if (this.player.hasInfiniteMaterials()) {
               arg1_m89b74fd5164d8ff2.setCount(0);
               return true;
            } else {
               return false;
            }
         } else {
            int local3_9_m89b74fd5164d8ff2;
            do {
               local3_9_m89b74fd5164d8ff2 = arg1_m89b74fd5164d8ff2.getCount();
               if (arg0_m89b74fd5164d8ff2 == -1) {
                  arg1_m89b74fd5164d8ff2.setCount(this.addResource(arg1_m89b74fd5164d8ff2));
               } else {
                  arg1_m89b74fd5164d8ff2.setCount(this.addResource(arg0_m89b74fd5164d8ff2, arg1_m89b74fd5164d8ff2));
               }
            } while (!arg1_m89b74fd5164d8ff2.isEmpty() && arg1_m89b74fd5164d8ff2.getCount() < local3_9_m89b74fd5164d8ff2);

            if (arg1_m89b74fd5164d8ff2.getCount() == local3_9_m89b74fd5164d8ff2 && this.player.hasInfiniteMaterials()) {
               arg1_m89b74fd5164d8ff2.setCount(0);
               return true;
            } else {
               return arg1_m89b74fd5164d8ff2.getCount() < local3_9_m89b74fd5164d8ff2;
            }
         }
      } catch (Throwable local3_18_m89b74fd5164d8ff2) {
         CrashReport local4_19_m89b74fd5164d8ff2 = CrashReport.forThrowable(local3_18_m89b74fd5164d8ff2, "Adding item to inventory");
         CrashReportCategory local5_20_m89b74fd5164d8ff2 = local4_19_m89b74fd5164d8ff2.addCategory("Item being added");
         local5_20_m89b74fd5164d8ff2.setDetail("Item ID", Item.getId(arg1_m89b74fd5164d8ff2.getItem()));
         local5_20_m89b74fd5164d8ff2.setDetail("Item data", arg1_m89b74fd5164d8ff2.getDamageValue());
         local5_20_m89b74fd5164d8ff2.setDetail("Item name", () -> arg1_m89b74fd5164d8ff2.getHoverName().getString());
         throw new ReportedException(local4_19_m89b74fd5164d8ff2);
      }
   }

   public static boolean isUsableForCrafting(ItemStack arg0_m2956ba71d507a9fc) {
      return !arg0_m2956ba71d507a9fc.isDamaged() && !arg0_m2956ba71d507a9fc.isEnchanted() && !arg0_m2956ba71d507a9fc.has(DataComponents.CUSTOM_NAME);
   }

   @Override
   public void clearContent() {
      for (List<ItemStack> local2_2_m6da112b0c26a7fdf : this.compartments) {
         local2_2_m6da112b0c26a7fdf.clear();
      }
   }

   @Override
   public void setChanged() {
      this.timesChanged++;
   }

   private int addResource(ItemStack arg0_mfd4f063ab61014be) {
      int local2_1_mfd4f063ab61014be = this.getSlotWithRemainingSpace(arg0_mfd4f063ab61014be);
      if (local2_1_mfd4f063ab61014be == -1) {
         local2_1_mfd4f063ab61014be = this.getFreeSlot();
      }

      return local2_1_mfd4f063ab61014be == -1 ? arg0_mfd4f063ab61014be.getCount() : this.addResource(local2_1_mfd4f063ab61014be, arg0_mfd4f063ab61014be);
   }

   public void replaceWith(Inventory arg0_ma5c749c8e7f84766) {
      for (int local2_1_ma5c749c8e7f84766 = 0; local2_1_ma5c749c8e7f84766 < this.getContainerSize(); local2_1_ma5c749c8e7f84766++) {
         this.setItem(local2_1_ma5c749c8e7f84766, arg0_ma5c749c8e7f84766.getItem(local2_1_ma5c749c8e7f84766));
      }

      this.selected = arg0_ma5c749c8e7f84766.selected;
   }

   public int getSlotWithRemainingSpace(ItemStack arg0_m508697388038ab35) {
      if (this.hasRemainingSpaceForItem(this.getItem(this.selected), arg0_m508697388038ab35)) {
         return this.selected;
      }

      if (this.hasRemainingSpaceForItem(this.getItem(40), arg0_m508697388038ab35)) {
         return 40;
      }

      for (int local2_3_m508697388038ab35 = 0; local2_3_m508697388038ab35 < this.items.size(); local2_3_m508697388038ab35++) {
         if (this.hasRemainingSpaceForItem(this.items.get(local2_3_m508697388038ab35), arg0_m508697388038ab35)) {
            return local2_3_m508697388038ab35;
         }
      }

      return -1;
   }

   public void addAndPickItem(ItemStack arg0_mcacb1ccd31d4a52f) {
      this.selected = this.getSuitableHotbarSlot();
      if (!this.items.get(this.selected).isEmpty()) {
         int local2_1_mcacb1ccd31d4a52f = this.getFreeSlot();
         if (local2_1_mcacb1ccd31d4a52f != -1) {
            this.items.set(local2_1_mcacb1ccd31d4a52f, this.items.get(this.selected));
         }
      }

      this.items.set(this.selected, arg0_mcacb1ccd31d4a52f);
   }
}
