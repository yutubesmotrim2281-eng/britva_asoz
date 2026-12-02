package sg;

import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.util.time.Stopwatch;
import java.util.stream.IntStream;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;

public class InventoryActions {
   private static final Minecraft minecraft = Minecraft.getInstance();
   private static final sg.InventoryActions INSTANCE = new sg.InventoryActions();
   private static sg.InventoryActions.ItemUseTask task;
   private static final Stopwatch serverSlotGuardTimer = new Stopwatch();
   private static final long ч8 = 120L;
   private static final long ч5 = 10L;
   private static final long ч衣 = 10L;
   private static final long чЪ = 10L;
   private static final long чЧ = 100L;
   private static final Stopwatch swapCompletedTimer = new Stopwatch();
   private static final Stopwatch stopwatch = new Stopwatch();
   private static boolean inventoryUseBusy;
   private static final Stopwatch inventoryUseTimer = new Stopwatch();
   private static int inventoryUseStage;
   private static int inventoryUseSlot;
   private static final Stopwatch hotbarUseTimer = new Stopwatch();
   private static int hotbarUseStage;
   private static int savedHotbarSlot;
   private static int hotbarUseSlot;
   private static final long SERVER_SLOT_GUARD_MILLIS = 500L;
   private static final double HOTBAR_RESTORE_DELAY_MILLIS = 50.0;
   private static final double INVENTORY_SWAP_DELAY_MILLIS = 120.0;
   private static final double INVENTORY_USE_DELAY_MILLIS = 10.0;
   private static final double INVENTORY_SWAP_BACK_DELAY_MILLIS = 10.0;
   private static final double INVENTORY_FINISH_DELAY_MILLIS = 10.0;

   public int findTemporaryHotbarSlot() {
      int slot = this.findEmptyUnselectedHotbarSlot();
      return slot != -1 ? slot : this.findReplaceableHotbarSlot();
   }

   private static void beginHotbarUse(int slot) {
      if (hotbarUseStage != 0) {
         minecraft.player.getInventory().selected = savedHotbarSlot;
         hotbarUseStage = 0;
      }

      if (minecraft.player.getInventory().selected == slot) {
         useMainHand();
      } else {
         savedHotbarSlot = minecraft.player.getInventory().selected;
         hotbarUseSlot = slot;
         hotbarUseStage = 1;
         hotbarUseTimer.reset();
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive() && event.getPacket() instanceof ClientboundSetHeldSlotPacket && !serverSlotGuardTimer.hasElapsed(SERVER_SLOT_GUARD_MILLIS)) {
         int selectedSlot = minecraft.player.getInventory().selected;
         minecraft.player.connection.send(new ServerboundSetCarriedItemPacket(selectedSlot % 8 + 1));
         minecraft.player.connection.send(new ServerboundSetCarriedItemPacket(selectedSlot));
         event.setCancelled(true);
      }
   }

   public int findAxe(boolean hotbar) {
      int start = hotbar ? 0 : 9;
      int end = hotbar ? 9 : 36;

      for (int slot = start; slot < end; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() instanceof AxeItem) {
            return slot;
         }
      }

      return -1;
   }

   public static void pickupClick(int slot, int button) {
      minecraft.gameMode.handleInventoryMouseClick(0, slot, button, ClickType.PICKUP, minecraft.player);
   }

   public static int countUsablePickaxes() {
      if (minecraft.player == null) {
         return 0;
      }

      int count = 0;

      for (ItemStack stack : minecraft.player.getInventory().items) {
         if (!stack.isEmpty()
            && (stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE)
            && stack.getMaxDamage() - stack.getDamageValue() > 1) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public static boolean isSlotOccupied(int slot) {
      return !minecraft.player.getInventory().getItem(slot).isEmpty();
   }

   private int findEmptyUnselectedHotbarSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (minecraft.player.getInventory().getItem(slot).isEmpty() && minecraft.player.getInventory().selected != slot) {
            return slot;
         }
      }

      return -1;
   }

   public static int findHotbarItem(Item item) {
      return IntStream.range(0, 9)
         .filter(slot -> minecraft.player.getInventory().getItem(slot).getItem() == item)
         .findFirst()
         .orElse(-1);
   }

   private static void useMainHand() {
      if (minecraft.player != null) {
         minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
      }
   }

   public int findLastItem(Item item, boolean hotbar) {
      int start = hotbar ? 0 : 9;
      int end = hotbar ? 9 : 36;
      int foundSlot = -1;

      for (int slot = start; slot < end; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            foundSlot = slot;
         }
      }

      return foundSlot;
   }

   public static int findItemContainerSlot(Item item) {
      for (ItemStack armorStack : minecraft.player.getArmorSlots()) {
         if (armorStack.getItem() == item) {
            return -2;
         }
      }

      int foundSlot = -1;

      for (int slot = 0; slot < 36; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            foundSlot = slot;
            break;
         }
      }

      if (foundSlot < 9 && foundSlot != -1) {
         foundSlot += 36;
      }

      return foundSlot;
   }

   public int findLastInventoryItem(Item item) {
      int foundSlot = -1;

      for (int slot = 0; slot < 36; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            foundSlot = slot;
         }
      }

      return foundSlot;
   }

   private static void beginInventoryUse(int slot) {
      inventoryUseSlot = slot;
      inventoryUseStage = 1;
      inventoryUseTimer.reset();
      inventoryUseBusy = true;
   }

   public static boolean isInventoryUseBusy() {
      return inventoryUseBusy;
   }

   public static boolean hasPlayerAndWorld() {
      return minecraft.level != null && minecraft.player != null;
   }

   public static boolean hasHotbarItem(Item item) {
      for (int slot = 0; slot < 9; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            return true;
         }
      }

      return false;
   }

   public static int findItemBefore(int endExclusive, Item item) {
      for (int slot = 0; slot < endExclusive; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            return slot;
         }
      }

      return -1;
   }

   private static void beginInventoryUseCooldown() {
      inventoryUseBusy = true;
      inventoryUseStage = 4;
      inventoryUseTimer.reset();
   }

   public static void moveStack(int fromSlot, int toSlot, boolean returnCursor) {
      if (fromSlot != toSlot) {
         pickupClick(fromSlot, 0);
         pickupClick(toSlot, 0);
         if (returnCursor) {
            pickupClick(fromSlot, 0);
         }
      }
   }

   public int findReplaceableHotbarSlot() {
      for (int slot = 0; slot < 9; slot++) {
         Item item = minecraft.player.getInventory().getItem(slot).getItem();
         if (!(item instanceof SwordItem)
            && item != Items.ELYTRA.asItem()
            && minecraft.player.getInventory().selected != slot) {
            return slot;
         }
      }

      return -1;
   }

   public static void useItem(Item item, boolean delayedInventoryUse) {
      int slot = findItemBefore(44, item);
      if (slot != -1 && minecraft.screen == null) {
         if (minecraft.player.getOffhandItem().getItem() == item) {
            useOffhand();
         } else {
            boolean inHotbar = slot <= 8;
            if (inHotbar) {
               beginHotbarUse(slot);
            } else if (delayedInventoryUse) {
               beginInventoryUse(slot);
            } else {
               beginInventoryUseCooldown();
               swapWithSelectedSlot(slot);
               useMainHand();
               swapWithSelectedSlot(slot);
               swapCompletedTimer.reset();
            }
         }
      }
   }

   private static void useOffhand() {
      if (minecraft.player != null) {
         minecraft.gameMode.useItem(minecraft.player, InteractionHand.OFF_HAND);
      }
   }

   public static int countItems(Item item) {
      if (minecraft.player == null) {
         return 0;
      }

      int count = 0;

      for (ItemStack stack : minecraft.player.getInventory().items) {
         if (!stack.isEmpty() && stack.getItem() == item) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public static void swapStacks(int firstSlot, int secondSlot) {
      if (firstSlot != secondSlot) {
         pickupClick(firstSlot, 0);
         pickupClick(secondSlot, 0);
         pickupClick(firstSlot, 0);
      }
   }

   public static int findItemContainerSlot(Item item, boolean checkArmor) {
      if (checkArmor) {
         for (ItemStack armorStack : minecraft.player.getArmorSlots()) {
            if (armorStack.getItem() == item) {
               return -2;
            }
         }
      }

      int foundSlot = -1;

      for (int slot = 0; slot < 36; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            foundSlot = slot;
            break;
         }
      }

      if (foundSlot < 9 && foundSlot != -1) {
         foundSlot += 36;
      }

      return foundSlot;
   }

   @Generated
   public static sg.InventoryActions getInstance() {
      return INSTANCE;
   }

   public static int findEmptySlot(boolean hotbar) {
      int start = hotbar ? 0 : 9;
      int end = hotbar ? 9 : 45;

      for (int slot = start; slot < end; slot++) {
         if (minecraft.player.getInventory().getItem(slot).isEmpty()) {
            return slot;
         }
      }

      return -1;
   }

   public static int findItemInRange(Item item, int startInclusive, int endExclusive) {
      if (minecraft.player == null) {
         return -1;
      }

      for (int slot = startInclusive; slot < endExclusive; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == item) {
            return slot;
         }
      }

      return -1;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (hotbarUseStage != 0) {
         switch (hotbarUseStage) {
            case 1:
               minecraft.player.getInventory().selected = hotbarUseSlot;
               hotbarUseStage = 2;
               hotbarUseTimer.reset();
               break;
            case 2:
               if (hotbarUseTimer.hasElapsedAtLeast(1.0)) {
                  useMainHand();
                  hotbarUseStage = 3;
                  hotbarUseTimer.reset();
               }
               break;
            case 3:
               if (hotbarUseTimer.hasElapsedAtLeast(HOTBAR_RESTORE_DELAY_MILLIS)) {
                  minecraft.player.getInventory().selected = savedHotbarSlot;
                  hotbarUseStage = 0;
               }
         }
      } else if (inventoryUseStage != 0) {
         switch (inventoryUseStage) {
            case 1:
               if (inventoryUseTimer.hasElapsedAtLeast(INVENTORY_SWAP_DELAY_MILLIS)) {
                  swapWithSelectedSlot(inventoryUseSlot);
                  inventoryUseStage = 2;
                  inventoryUseTimer.reset();
               }
               break;
            case 2:
               if (inventoryUseTimer.hasElapsedAtLeast(INVENTORY_USE_DELAY_MILLIS)) {
                  useMainHand();
                  inventoryUseStage = 3;
                  inventoryUseTimer.reset();
               }
               break;
            case 3:
               if (inventoryUseTimer.hasElapsedAtLeast(INVENTORY_SWAP_BACK_DELAY_MILLIS)) {
                  swapWithSelectedSlot(inventoryUseSlot);
                  swapCompletedTimer.reset();
                  inventoryUseStage = 4;
                  inventoryUseTimer.reset();
               }
               break;
            case 4:
               if (inventoryUseTimer.hasElapsedAtLeast(INVENTORY_FINISH_DELAY_MILLIS)) {
                  inventoryUseBusy = false;
                  inventoryUseStage = 0;
               }
         }
      } else {
         if (task != null) {
            task.ticks++;
            if (task.slot < 9) {
               switch (task.ticks) {
                  case 1:
                     minecraft.player.connection.send(new ServerboundSetCarriedItemPacket(task.slot));
                     break;
                  case 2:
                     useMainHand();
                     break;
                  case 3:
                     minecraft.player.connection.send(new ServerboundSetCarriedItemPacket(minecraft.player.getInventory().selected));
               }
            } else {
               switch (task.ticks) {
                  case 1:
                  case 3:
                     swapWithSelectedSlot(task.slot);
                     break;
                  case 2:
                     useMainHand();
               }
            }

            if (task.ticks > 3) {
               task = null;
            }
         }
      }
   }

   public static int findFireworkHotbarSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (minecraft.player.getInventory().getItem(slot).getItem() == Items.FIREWORK_ROCKET) {
            return slot;
         }
      }

      return -1;
   }

   public static int findEmptyContainerSlot() {
      for (int slot = 0; slot < 36; slot++) {
         if (minecraft.player.getInventory().getItem(slot).isEmpty()) {
            return slot < 9 ? slot + 36 : slot;
         }
      }

      return -1;
   }

   public static void useItem(Item item) {
      useItem(item, true);
   }

   private static void swapWithSelectedSlot(int slot) {
      int selectedSlot = minecraft.player.getInventory().selected;
      minecraft.gameMode.handleInventoryMouseClick(minecraft.player.containerMenu.containerId, slot, selectedSlot, ClickType.SWAP, minecraft.player);
   }

   public static int findEquippedOrInventorySlot(Item item) {
      return findItemContainerSlot(item, true);
   }

   public static int findLastSlabHotbarSlot() {
      int foundSlot = -1;

      for (int slot = 0; slot < 9; slot++) {
         if (Block.byItem(minecraft.player.getInventory().getItem(slot).getItem()) instanceof SlabBlock) {
            foundSlot = slot;
         }
      }

      return foundSlot;
   }

   public static class HeldSlotRestoreState {
      public static boolean restoringSlot;
      private boolean serverChangedSlot;
      private int savedSlot = -1;

      public void onPacket(EventPacket event) {
         if (event.isReceive()) {
            if (event.getPacket() instanceof ClientboundSetHeldSlotPacket) {
               this.serverChangedSlot = true;
            }
         }
      }

      public void saveSlot(int slot) {
         this.savedSlot = slot;
      }

      public void restoreSlot(boolean clearSavedState) {
         if (this.serverChangedSlot && this.savedSlot != -1) {
            restoringSlot = true;
            sg.InventoryActions.minecraft.player.getInventory().selected = this.savedSlot;
            if (clearSavedState) {
               this.serverChangedSlot = false;
               this.savedSlot = -1;
               restoringSlot = false;
            }
         }
      }
   }

   public static class ItemUseTask {
      final int slot;
      int ticks;

      ItemUseTask(int slot) {
         this.slot = slot;
      }
   }
}
