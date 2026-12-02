package net.minecraft.world.inventory;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class Slot {
   private final int slot;
   public final Container container;
   public int index;
   public final int x;
   public final int y;

   public void setByPlayer(ItemStack arg0_ma6df661013f1ba06, ItemStack arg1_ma6df661013f1ba06) {
      this.set(arg0_ma6df661013f1ba06);
   }

   public ItemStack safeTake(int arg0_m739f72d95be14019, int arg1_m739f72d95be14019, Player arg2_m739f72d95be14019) {
      Optional<ItemStack> local4_1_m739f72d95be14019 = this.tryRemove(arg0_m739f72d95be14019, arg1_m739f72d95be14019, arg2_m739f72d95be14019);
      local4_1_m739f72d95be14019.ifPresent(arg1_macf20df0fa74fde0 -> this.onTake(arg2_m739f72d95be14019, arg1_macf20df0fa74fde0));
      return local4_1_m739f72d95be14019.orElse(ItemStack.EMPTY);
   }

   public boolean isFake() {
      return false;
   }

   public int getMaxStackSize(ItemStack arg0_mdf9e2f9024f208f6) {
      return Math.min(this.getMaxStackSize(), arg0_mdf9e2f9024f208f6.getMaxStackSize());
   }

   public boolean isHighlightable() {
      return true;
   }

   public void onTake(Player arg0_m67ce5d1e4aa97c9b, ItemStack arg1_m67ce5d1e4aa97c9b) {
      this.setChanged();
   }

   public ItemStack remove(int arg0_m1ea8d2e5158d0abd) {
      return this.container.removeItem(this.slot, arg0_m1ea8d2e5158d0abd);
   }

   public boolean hasItem() {
      return !this.getItem().isEmpty();
   }

   public boolean mayPickup(Player arg0_mde9cf12791cf087f) {
      return true;
   }

   public ItemStack getItem() {
      return this.container.getItem(this.slot);
   }

   public int getContainerSlot() {
      return this.slot;
   }

   public boolean allowModification(Player arg0_m7c78a8ab7080c9da) {
      return this.mayPickup(arg0_m7c78a8ab7080c9da) && this.mayPlace(this.getItem());
   }

   public boolean isActive() {
      return true;
   }

   @Nullable
   public ResourceLocation getNoItemIcon() {
      return null;
   }

   public Slot(Container arg0_m4f52e95a5c155cf7, int arg1_m4f52e95a5c155cf7, int arg2_m4f52e95a5c155cf7, int arg3_m4f52e95a5c155cf7) {
      this.container = arg0_m4f52e95a5c155cf7;
      this.slot = arg1_m4f52e95a5c155cf7;
      this.x = arg2_m4f52e95a5c155cf7;
      this.y = arg3_m4f52e95a5c155cf7;
   }

   protected void checkTakeAchievements(ItemStack arg0_m01e5fc7b19507e1e) {
   }

   public Optional<ItemStack> tryRemove(int arg0_meb766d0495cd4041, int arg1_meb766d0495cd4041, Player arg2_meb766d0495cd4041) {
      if (!this.mayPickup(arg2_meb766d0495cd4041)) {
         return Optional.empty();
      }

      if (!this.allowModification(arg2_meb766d0495cd4041) && arg1_meb766d0495cd4041 < this.getItem().getCount()) {
         return Optional.empty();
      }

      arg0_meb766d0495cd4041 = Math.min(arg0_meb766d0495cd4041, arg1_meb766d0495cd4041);
      ItemStack local4_3_meb766d0495cd4041 = this.remove(arg0_meb766d0495cd4041);
      if (local4_3_meb766d0495cd4041.isEmpty()) {
         return Optional.empty();
      }

      if (this.getItem().isEmpty()) {
         this.setByPlayer(ItemStack.EMPTY, local4_3_meb766d0495cd4041);
      }

      return Optional.of(local4_3_meb766d0495cd4041);
   }

   public void setChanged() {
      this.container.setChanged();
   }

   public boolean mayPlace(ItemStack arg0_m5007e56cf8fc3127) {
      return true;
   }

   protected void onQuickCraft(ItemStack arg0_m30eca73effa66620, int arg1_m30eca73effa66620) {
   }

   public void setByPlayer(ItemStack arg0_m60fe358037a19b27) {
      this.setByPlayer(arg0_m60fe358037a19b27, this.getItem());
   }

   public void set(ItemStack arg0_mfd2a6def5cf9b7e5) {
      this.container.setItem(this.slot, arg0_mfd2a6def5cf9b7e5);
      this.setChanged();
   }

   public ItemStack safeInsert(ItemStack arg0_mf0627cc0c3f46503, int arg1_mf0627cc0c3f46503) {
      if (!arg0_mf0627cc0c3f46503.isEmpty() && this.mayPlace(arg0_mf0627cc0c3f46503)) {
         ItemStack local3_1_mf0627cc0c3f46503 = this.getItem();
         int local4_2_mf0627cc0c3f46503 = Math.min(
            Math.min(arg1_mf0627cc0c3f46503, arg0_mf0627cc0c3f46503.getCount()),
            this.getMaxStackSize(arg0_mf0627cc0c3f46503) - local3_1_mf0627cc0c3f46503.getCount()
         );
         if (local4_2_mf0627cc0c3f46503 <= 0) {
            return arg0_mf0627cc0c3f46503;
         }

         if (local3_1_mf0627cc0c3f46503.isEmpty()) {
            this.setByPlayer(arg0_mf0627cc0c3f46503.split(local4_2_mf0627cc0c3f46503));
         } else if (ItemStack.isSameItemSameComponents(local3_1_mf0627cc0c3f46503, arg0_mf0627cc0c3f46503)) {
            arg0_mf0627cc0c3f46503.shrink(local4_2_mf0627cc0c3f46503);
            local3_1_mf0627cc0c3f46503.grow(local4_2_mf0627cc0c3f46503);
            this.setByPlayer(local3_1_mf0627cc0c3f46503);
         }

         return arg0_mf0627cc0c3f46503;
      } else {
         return arg0_mf0627cc0c3f46503;
      }
   }

   public void onQuickCraft(ItemStack arg0_m8cc874d4835cd771, ItemStack arg1_m8cc874d4835cd771) {
      int local3_1_m8cc874d4835cd771 = arg1_m8cc874d4835cd771.getCount() - arg0_m8cc874d4835cd771.getCount();
      if (local3_1_m8cc874d4835cd771 > 0) {
         this.onQuickCraft(arg1_m8cc874d4835cd771, local3_1_m8cc874d4835cd771);
      }
   }

   public ItemStack safeInsert(ItemStack arg0_m5c491f3ad3a7c7c3) {
      return this.safeInsert(arg0_m5c491f3ad3a7c7c3, arg0_m5c491f3ad3a7c7c3.getCount());
   }

   public int getMaxStackSize() {
      return this.container.getMaxStackSize();
   }

   protected void onSwapCraft(int arg0_mca59e6cb8351951e) {
   }
}
