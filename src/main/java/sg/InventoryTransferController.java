package sg;

import britva.client.bot.BotSessionManager;
import britva.client.util.time.Stopwatch;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class InventoryTransferController {
   private static final Map<Object, sg.InventoryTransferController.PendingTransfer> pendingTransfersBySession = new WeakHashMap<>();
   private static final String AUCTION_TITLE_RUSSIAN = "аукцион";
   private static final String AUCTION_TITLE_SHORT_RUSSIAN = "аук";
   private static final String SEARCH_TITLE_RUSSIAN = "поиск";
   private static final String SEARCH_TITLE_ENGLISH = "search";
   private static final String LOT_TITLE_RUSSIAN = "лот";
   private static final String BUY_TITLE_ENGLISH = "buy";
   private static final String PURCHASE_TITLE_RUSSIAN = "покупк";
   private static final String CONFIRM_TITLE_RUSSIAN = "подтверждение";
   private static final String SUSPICIOUS_TITLE_RUSSIAN = "подозритель";
   private static final String CURSOR_BLOCKED_MESSAGE = "Предмет застрял в курсоре, освободи слот инвентаря";
   private static final int INITIAL_SMALLEST_COUNT = Integer.MAX_VALUE;

   public static int findCarriedReturnSlot(AbstractContainerMenu menu, Inventory inventory, ItemStack carried) {
      int mergeSlot = -1;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() && slot.mayPlace(carried)) {
               return slot.index;
            }

            if (mergeSlot == -1 && canMergeIntoSlot(slot, carried)) {
               mergeSlot = slot.index;
            }
         }
      }

      return mergeSlot;
   }

   private static int findSmallestStackSlot(AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate) {
      int bestSlot = -1;
      int bestCount = INITIAL_SMALLEST_COUNT;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            int count = slot.getItem().getCount();
            if (count < bestCount) {
               bestCount = count;
               bestSlot = slot.index;
            }
         }
      }

      return bestSlot;
   }

   public static int findHotbarSlot(Inventory inventory, Predicate<ItemStack> predicate) {
      for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
         if (predicate.test(inventory.getItem(hotbarIndex))) {
            return hotbarIndex;
         }
      }

      return -1;
   }

   private static int hotbarMenuStart(AbstractContainerMenu menu) {
      return Math.max(0, menu.slots.size() - 9);
   }

   public static boolean returnCarriedStack(
      Minecraft minecraft, Stopwatch stopwatch, BooleanSupplier canClick, Consumer<String> onBlocked
   ) {
      if (minecraft.player != null && minecraft.gameMode != null) {
         AbstractContainerMenu menu = minecraft.player.containerMenu;
         if (menu == null) {
            return false;
         }

         ItemStack carried = menu.getCarried();
         if (carried.isEmpty()) {
            return false;
         }

         int returnSlot = findCarriedReturnSlot(menu, minecraft.player.getInventory(), carried);
         if (returnSlot == -1) {
            onBlocked.accept(CURSOR_BLOCKED_MESSAGE);
            return true;
         }

         if (!canClick.getAsBoolean()) {
            return true;
         }

         minecraft.gameMode
            .handleInventoryMouseClick(menu.containerId, returnSlot, 0, ClickType.PICKUP, minecraft.player);
         stopwatch.reset();
         return true;
      } else {
         return false;
      }
   }

   private static void setPendingTransfer(sg.InventoryTransferController.PendingTransfer transfer) {
      Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      if (transfer == null) {
         pendingTransfersBySession.remove(sessionKey);
      } else {
         pendingTransfersBySession.put(sessionKey, transfer);
      }
   }

   private static boolean containsSlot(int slotIndex, int... slots) {
      for (int candidate : slots) {
         if (candidate == slotIndex) {
            return true;
         }
      }

      return false;
   }

   private static boolean quickMoveMatchingSlot(
      Minecraft minecraft,
      AbstractContainerMenu menu,
      int slotIndex,
      Predicate<ItemStack> predicate,
      Stopwatch stopwatch
   ) {
      ItemStack beforeStack = menu.getSlot(slotIndex).getItem();
      if (!beforeStack.isEmpty() && predicate.test(beforeStack)) {
         ItemStack snapshot = beforeStack.copy();
         minecraft.gameMode
            .handleInventoryMouseClick(menu.containerId, slotIndex, 0, ClickType.QUICK_MOVE, minecraft.player);
         ItemStack afterStack = menu.getSlot(slotIndex).getItem();
         boolean changed = afterStack.isEmpty()
            || !ItemStack.isSameItemSameComponents(afterStack, snapshot)
            || afterStack.getCount() != snapshot.getCount();
         if (changed) {
            stopwatch.reset();
         }

         return changed;
      } else {
         return false;
      }
   }

   public static boolean fillCraftingSlots(
      Minecraft minecraft,
      CraftingMenu menu,
      Item ingredient,
      Item resultItem,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked,
      int... targetSlots
   ) {
      if (clearUnexpectedCraftingItem(minecraft, menu, ingredient, stopwatch, targetSlots)) {
         return true;
      }

      if (hasUnexpectedCraftingItem(menu, ingredient, targetSlots)) {
         return false;
      }

      if (craftingTargetsFilled(menu, ingredient, targetSlots)) {
         return true;
      }

      Predicate<ItemStack> ingredientPredicate = stack -> stack.getItem() == ingredient;
      int targetCount = targetSlots.length;
      int missingItems = Math.max(0, targetCount - countCraftingTargetItems(menu, ingredient, targetSlots));
      if (countInventoryItems(menu, minecraft.player.getInventory(), ingredientPredicate) < missingItems) {
         return false;
      }

      if (!canClick.getAsBoolean()) {
         return true;
      }

      int[] emptySlots = findEmptyCraftingTargets(menu, targetSlots);
      if (emptySlots.length == 0) {
         return false;
      }

      if (targetSlots.length > 1
         && consolidateInventoryStacks(
            minecraft,
            ingredientPredicate,
            ingredient.getDefaultInstance().getMaxStackSize(),
            stopwatch,
            canClick,
            onBlocked
         )) {
         return true;
      }

      int sourceSlot = findLargestStackSlot(menu, minecraft.player.getInventory(), ingredientPredicate);
      if (sourceSlot == -1) {
         return false;
      }

      int sourceCount = menu.getSlot(sourceSlot).getItem().getCount();
      if (targetSlots.length == 1) {
         return fillStackSlot(
            minecraft,
            targetSlots[0],
            ingredientPredicate,
            stopwatch,
            canClick,
            onBlocked
         );
      }

      if (sourceCount >= targetSlots.length) {
         return splitStackAcrossSlots(
            minecraft, targetSlots, ingredientPredicate, stopwatch, canClick, onBlocked
         );
      }

      int splitTargetCount = Math.min(sourceCount, emptySlots.length);
      return splitTargetCount > 1
         ? splitStackAcrossSlots(
            minecraft,
            Arrays.copyOf(emptySlots, splitTargetCount),
            ingredientPredicate,
            stopwatch,
            canClick,
            onBlocked
         )
         : fillStackSlot(
            minecraft,
            emptySlots[0],
            ingredientPredicate,
            stopwatch,
            canClick,
            onBlocked
         );
   }

   public static boolean isAuctionTitle(String title) {
      String normalizedTitle = title == null ? "" : title.toLowerCase(Locale.ROOT);
      return containsAny(normalizedTitle, AUCTION_TITLE_RUSSIAN, AUCTION_TITLE_SHORT_RUSSIAN, SEARCH_TITLE_RUSSIAN, SEARCH_TITLE_ENGLISH, LOT_TITLE_RUSSIAN, BUY_TITLE_ENGLISH, PURCHASE_TITLE_RUSSIAN, CONFIRM_TITLE_RUSSIAN, SUSPICIOUS_TITLE_RUSSIAN);
   }

   public static boolean containsAny(String text, String... needles) {
      for (String needle : needles) {
         if (text.contains(needle)) {
            return true;
         }
      }

      return false;
   }

   private static sg.InventoryTransferController.PendingTransfer getPendingTransfer() {
      return pendingTransfersBySession.get(BotSessionManager.getInstance().getCurrentOwnerKey());
   }

   private static boolean swapBrewingBottle(
      Minecraft minecraft, int targetSlot, Predicate<ItemStack> predicate, Stopwatch stopwatch
   ) {
      AbstractContainerMenu menu = minecraft.player.containerMenu;
      if (menu != null && menu.getSlot(targetSlot).getItem().isEmpty()) {
         int sourceSlot = findSmallestStackSlot(menu, minecraft.player.getInventory(), predicate);
         if (sourceSlot == -1) {
            return false;
         }

         int hotbarStart = hotbarMenuStart(menu);
         if (sourceSlot < hotbarStart) {
            int emptyHotbarSlot = findEmptyHotbarSlot(minecraft.player.getInventory());
            if (emptyHotbarSlot == -1) {
               return false;
            }

            minecraft.gameMode
               .handleInventoryMouseClick(
                  menu.containerId,
                  sourceSlot,
                  emptyHotbarSlot,
                  ClickType.SWAP,
                  minecraft.player
               );
            stopwatch.reset();
            return true;
         } else {
            int hotbarIndex = sourceSlot - hotbarStart;
            ItemStack beforeStack = menu.getSlot(targetSlot).getItem().copy();
            minecraft.gameMode
               .handleInventoryMouseClick(
                  menu.containerId, targetSlot, hotbarIndex, ClickType.SWAP, minecraft.player
               );
            ItemStack afterStack = menu.getSlot(targetSlot).getItem();
            boolean changed = !afterStack.isEmpty()
               && (
                  beforeStack.isEmpty()
                     || !ItemStack.isSameItemSameComponents(afterStack, beforeStack)
                     || afterStack.getCount() != beforeStack.getCount()
               );
            if (changed) {
               stopwatch.reset();
            }

            return changed;
         }
      } else {
         return false;
      }
   }

   public static boolean hasAuctionNavigationItem(AbstractContainerMenu menu) {
      if (menu != null && menu.slots.size() > 49) {
         ItemStack stack = menu.getSlot(49).getItem();
         return !stack.isEmpty() && stack.getItem() == Items.NETHER_STAR;
      } else {
         return false;
      }
   }

   private static boolean craftingTargetsFilled(CraftingMenu menu, Item ingredient, int... targetSlots) {
      for (int slotIndex : targetSlots) {
         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (stack.isEmpty() || stack.getItem() != ingredient) {
            return false;
         }
      }

      return targetSlots.length > 0;
   }

   private static boolean isBrewingIngredientOrFuelSlot(Minecraft minecraft, int slotIndex) {
      return minecraft.player != null
         && minecraft.player.containerMenu instanceof BrewingStandMenu
         && (slotIndex == 3 || slotIndex == 4);
   }

   public static boolean fillOneSlot(
      Minecraft minecraft,
      int targetSlot,
      Predicate<ItemStack> predicate,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked
   ) {
      if (isBrewingBottleSlot(minecraft, targetSlot)) {
         if (swapBrewingBottle(minecraft, targetSlot, predicate, stopwatch)) {
            return true;
         } else if (getPendingTransfer() != null) {
            return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
         } else if (returnCarriedStack(minecraft, stopwatch, canClick, onBlocked)) {
            return true;
         } else {
            return !minecraft.player.containerMenu.getSlot(targetSlot).getItem().isEmpty()
               ? false
               : startTransfer(
                  minecraft,
                  new int[]{targetSlot},
                  predicate,
                  sg.InventoryTransferController.TransferMode.One,
                  stopwatch,
                  canClick,
                  onBlocked
               );
         }
      } else if (isBrewingIngredientOrFuelSlot(minecraft, targetSlot)) {
         if (getPendingTransfer() != null) {
            return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
         } else {
            return returnCarriedStack(minecraft, stopwatch, canClick, onBlocked)
               ? true
               : fillBrewingSupplySlot(
                  minecraft,
                  targetSlot,
                  predicate,
                  stopwatch,
                  canClick,
                  onBlocked
               );
         }
      } else if (getPendingTransfer() != null) {
         return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
      } else if (returnCarriedStack(minecraft, stopwatch, canClick, onBlocked)) {
         return true;
      } else {
         return !minecraft.player.containerMenu.getSlot(targetSlot).getItem().isEmpty()
            ? false
            : startTransfer(
               minecraft,
               new int[]{targetSlot},
               predicate,
               sg.InventoryTransferController.TransferMode.One,
               stopwatch,
               canClick,
               onBlocked
            );
      }
   }

   public static boolean hasPendingTransfer() {
      return getPendingTransfer() != null;
   }

   private static int countInventoryStacks(AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate) {
      int count = 0;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            count++;
         }
      }

      return count;
   }

   public static boolean quickMoveBrewingSlots(
      Minecraft minecraft,
      BrewingStandMenu menu,
      Stopwatch stopwatch,
      Predicate<ItemStack> predicate,
      int... slots
   ) {
      for (int slotIndex : slots) {
         if (quickMoveMatchingSlot(minecraft, menu, slotIndex, predicate, stopwatch)) {
            return true;
         }
      }

      return false;
   }

   public static boolean takeCraftingResult(Minecraft minecraft, CraftingMenu menu, Item resultItem, Stopwatch stopwatch) {
      return quickMoveMatchingSlot(
         minecraft,
         menu,
         0,
         stack -> stack.getItem() == resultItem,
         stopwatch
      );
   }

   private static boolean isBrewingBottleSlot(Minecraft minecraft, int slotIndex) {
      return minecraft.player != null
         && minecraft.player.containerMenu instanceof BrewingStandMenu
         && slotIndex >= 0
         && slotIndex <= 2;
   }

   public static void swapMatchingStackToHotbar(Minecraft minecraft, Predicate<ItemStack> predicate, Stopwatch stopwatch) {
      int sourceSlot = findInventorySlot(minecraft.player.inventoryMenu, minecraft.player.getInventory(), predicate);
      if (sourceSlot != -1) {
         int hotbarSlot = findEmptyHotbarSlot(minecraft.player.getInventory());
         if (hotbarSlot == -1) {
            hotbarSlot = minecraft.player.getInventory().selected;
         }

         minecraft.gameMode
            .handleInventoryMouseClick(
               minecraft.player.inventoryMenu.containerId,
               sourceSlot,
               hotbarSlot,
               ClickType.SWAP,
               minecraft.player
            );
         stopwatch.reset();
      }
   }

   public static int findLargestStackSlot(
      AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate
   ) {
      int bestSlot = -1;
      int bestCount = -1;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            int count = slot.getItem().getCount();
            if (count > bestCount) {
               bestCount = count;
               bestSlot = slot.index;
            }
         }
      }

      return bestSlot;
   }

   private static boolean fillBrewingSupplySlot(
      Minecraft minecraft,
      int targetSlot,
      Predicate<ItemStack> predicate,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked
   ) {
      AbstractContainerMenu menu = minecraft.player.containerMenu;
      if (menu == null) {
         return false;
      }

      Slot target = menu.getSlot(targetSlot);
      if (target.hasItem()) {
         return false;
      }

      int sourceSlot = findSmallestStackSlot(menu, minecraft.player.getInventory(), predicate);
      if (sourceSlot == -1) {
         return false;
      }

      Slot source = menu.getSlot(sourceSlot);
      ItemStack stack = source.getItem();
      if (stack.isEmpty() || !target.mayPlace(stack)) {
         return false;
      }

      if (!canClick.getAsBoolean()) {
         return true;
      }

      setPendingTransfer(
         new sg.InventoryTransferController.PendingTransfer(
            menu.containerId,
            sourceSlot,
            new int[]{targetSlot},
            stack.copy(),
            sg.InventoryTransferController.TransferMode.One
         )
      );
      return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
   }

   private static int countInventoryItems(AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate) {
      int count = 0;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            count += slot.getItem().getCount();
         }
      }

      return count;
   }

   public static boolean fillStackSlot(
      Minecraft minecraft,
      int targetSlot,
      Predicate<ItemStack> predicate,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked
   ) {
      if (isBrewingBottleSlot(minecraft, targetSlot)) {
         return swapBrewingBottle(minecraft, targetSlot, predicate, stopwatch);
      } else if (getPendingTransfer() != null) {
         return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
      } else {
         return returnCarriedStack(minecraft, stopwatch, canClick, onBlocked)
            ? true
            : startTransfer(
               minecraft,
               new int[]{targetSlot},
               predicate,
               sg.InventoryTransferController.TransferMode.Stack,
               stopwatch,
               canClick,
               onBlocked
            );
      }
   }

   private static boolean hasUnexpectedCraftingItem(CraftingMenu menu, Item ingredient, int... targetSlots) {
      for (int slotIndex = 1; slotIndex <= 9; slotIndex++) {
         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()
            && (!containsSlot(slotIndex, targetSlots) || stack.getItem() != ingredient)) {
            return true;
         }
      }

      return false;
   }

   public static boolean splitStackAcrossSlots(
      Minecraft minecraft,
      int[] targetSlots,
      Predicate<ItemStack> predicate,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked
   ) {
      if (getPendingTransfer() != null) {
         return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
      } else if (targetSlots == null || targetSlots.length == 0) {
         return false;
      } else {
         return returnCarriedStack(minecraft, stopwatch, canClick, onBlocked)
            ? true
            : startTransfer(
               minecraft,
               targetSlots,
               predicate,
               sg.InventoryTransferController.TransferMode.Split,
               stopwatch,
               canClick,
               onBlocked
            );
      }
   }

   public static boolean advancePendingTransfer(
      Minecraft minecraft, Stopwatch stopwatch, BooleanSupplier canClick, Consumer<String> onBlocked
   ) {
      sg.InventoryTransferController.PendingTransfer transfer = getPendingTransfer();
      return transfer == null
         ? false
         : transfer.advance(minecraft, stopwatch, canClick, onBlocked);
   }

   private static int countIncompleteStacks(
      AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate, int stackLimit
   ) {
      int count = 0;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory
            && predicate.test(slot.getItem())
            && slot.getItem().getCount() < stackLimit) {
            count++;
         }
      }

      return count;
   }

   public static boolean clearUnexpectedCraftingItem(
      Minecraft minecraft,
      CraftingMenu menu,
      Item ingredient,
      Stopwatch stopwatch,
      int... targetSlots
   ) {
      for (int slotIndex = 1; slotIndex <= 9; slotIndex++) {
         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()
            && (!containsSlot(slotIndex, targetSlots) || stack.getItem() != ingredient)) {
            return quickMoveSlot(minecraft, menu, slotIndex, stopwatch);
         }
      }

      return false;
   }

   private static int countCraftingTargetItems(CraftingMenu menu, Item ingredient, int... targetSlots) {
      int count = 0;

      for (int slotIndex : targetSlots) {
         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty() && stack.getItem() == ingredient) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public static boolean takeFinishedPotions(
      Minecraft minecraft,
      BrewingStandMenu menu,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      Stopwatch stopwatch
   ) {
      for (int bottleSlot = 0; bottleSlot < 3; bottleSlot++) {
         if (quickMoveMatchingSlot(
            minecraft,
            menu,
            bottleSlot,
            stack -> sg.BrewingSupplyPlanner.matchesFinalPotion(stack, recipe),
            stopwatch
         )) {
            return true;
         }
      }

      return false;
   }

   private static int findLargestIncompleteStackSlot(
      AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate, int stackLimit
   ) {
      int bestSlot = -1;
      int bestCount = -1;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            int count = slot.getItem().getCount();
            if (count < stackLimit && count > bestCount) {
               bestCount = count;
               bestSlot = slot.index;
            }
         }
      }

      return bestSlot;
   }

   public static boolean hasCarriedStack(Minecraft minecraft) {
      return minecraft.player != null && !minecraft.player.containerMenu.getCarried().isEmpty();
   }

   public static void clearPendingTransfer() {
      setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
   }

   public static boolean consolidateInventoryStacks(
      Minecraft minecraft,
      Predicate<ItemStack> predicate,
      int stackLimit,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked
   ) {
      if (getPendingTransfer() != null) {
         return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
      } else if (returnCarriedStack(minecraft, stopwatch, canClick, onBlocked)) {
         return true;
      } else {
         AbstractContainerMenu menu = minecraft.player.containerMenu;
         if (menu == null) {
            return false;
         } else {
            Inventory inventory = minecraft.player.getInventory();
            int sourceSlot = findConsolidationSourceSlot(menu, inventory, predicate, stackLimit);
            if (sourceSlot == -1) {
               return false;
            } else {
               ItemStack template = menu.getSlot(sourceSlot).getItem().copy();
               Predicate<ItemStack> sameStackPredicate = stack -> ItemStack.isSameItemSameComponents(
                  stack, template
               );
               int stackCount = countInventoryStacks(menu, inventory, sameStackPredicate);
               int incompleteStackCount = countIncompleteStacks(menu, inventory, sameStackPredicate, stackLimit);
               if (stackCount >= 2 && incompleteStackCount >= 2) {
                  setPendingTransfer(
                     new sg.InventoryTransferController.PendingTransfer(
                        menu.containerId,
                        sourceSlot,
                        new int[0],
                        template,
                        sg.InventoryTransferController.TransferMode.AllSetup,
                        countInventoryItems(menu, inventory, sameStackPredicate),
                        stackCount,
                        stackLimit
                     )
                  );
                  return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
               } else {
                  return false;
               }
            }
         }
      }
   }

   public static boolean canMergeIntoSlot(Slot slot, ItemStack carried) {
      if (slot.hasItem() && slot.mayPlace(carried)) {
         ItemStack stack = slot.getItem();
         if (!ItemStack.isSameItemSameComponents(stack, carried)) {
            return false;
         }

         int maxCount = Math.min(slot.getMaxStackSize(), stack.getMaxStackSize());
         return stack.getCount() < maxCount;
      } else {
         return false;
      }
   }

   private static int findConsolidationSourceSlot(
      AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate, int stackLimit
   ) {
      int bestSlot = -1;
      int bestCount = -1;

      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            ItemStack stack = slot.getItem();
            if (stack.getCount() < stackLimit) {
               int incompleteCount = countIncompleteStacks(
                  menu,
                  inventory,
                  candidate -> ItemStack.isSameItemSameComponents(candidate, stack),
                  stackLimit
               );
               if (incompleteCount >= 2 && stack.getCount() > bestCount) {
                  bestCount = stack.getCount();
                  bestSlot = slot.index;
               }
            }
         }
      }

      return bestSlot;
   }

   public static boolean quickMoveSlot(
      Minecraft minecraft, AbstractContainerMenu menu, int slotIndex, Stopwatch stopwatch
   ) {
      return quickMoveMatchingSlot(
         minecraft,
         menu,
         slotIndex,
         stack -> !stack.isEmpty(),
         stopwatch
      );
   }

   private static int findEmptyHotbarSlot(Inventory inventory) {
      for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
         if (inventory.getItem(hotbarIndex).isEmpty()) {
            return hotbarIndex;
         }
      }

      return -1;
   }

   private static int[] findEmptyCraftingTargets(CraftingMenu menu, int... targetSlots) {
      int emptyCount = 0;

      for (int slotIndex : targetSlots) {
         if (menu.getSlot(slotIndex).getItem().isEmpty()) {
            emptyCount++;
         }
      }

      int[] emptySlots = new int[emptyCount];
      int outputIndex = 0;

      for (int candidateSlot : targetSlots) {
         if (menu.getSlot(candidateSlot).getItem().isEmpty()) {
            emptySlots[outputIndex++] = candidateSlot;
         }
      }

      return emptySlots;
   }

   public static int findInventorySlot(AbstractContainerMenu menu, Inventory inventory, Predicate<ItemStack> predicate) {
      for (Slot slot : menu.slots) {
         if (slot.container == inventory && predicate.test(slot.getItem())) {
            return slot.index;
         }
      }

      return -1;
   }

   public static boolean canStoreWholeStack(
      AbstractContainerMenu menu, Inventory inventory, ItemStack stack
   ) {
      if (menu != null && inventory != null && stack != null && !stack.isEmpty()) {
         int remainingCount = stack.getCount();

         for (Slot mergeSlot : menu.slots) {
            if (mergeSlot.container == inventory) {
               ItemStack mergeStack = mergeSlot.getItem();
               if (!mergeStack.isEmpty() && ItemStack.isSameItemSameComponents(mergeStack, stack)) {
                  int maxCount = Math.min(mergeSlot.getMaxStackSize(), mergeStack.getMaxStackSize());
                  int freeCount = Math.max(0, maxCount - mergeStack.getCount());
                  if (freeCount > 0) {
                     remainingCount -= freeCount;
                     if (remainingCount <= 0) {
                        return true;
                     }
                  }
               }
            }
         }

         int stackLimit = stack.getMaxStackSize();

         for (Slot emptySlot : menu.slots) {
            if (emptySlot.container == inventory
               && emptySlot.getItem().isEmpty()
               && emptySlot.mayPlace(stack)) {
               remainingCount -= Math.min(stackLimit, emptySlot.getMaxStackSize());
               if (remainingCount <= 0) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean startTransfer(
      Minecraft minecraft,
      int[] targetSlots,
      Predicate<ItemStack> predicate,
      sg.InventoryTransferController.TransferMode mode,
      Stopwatch stopwatch,
      BooleanSupplier canClick,
      Consumer<String> onBlocked
   ) {
      AbstractContainerMenu menu = minecraft.player.containerMenu;
      if (menu == null) {
         return false;
      }

      int sourceSlot = findLargestStackSlot(menu, minecraft.player.getInventory(), predicate);
      if (sourceSlot == -1) {
         return false;
      }

      setPendingTransfer(
         new sg.InventoryTransferController.PendingTransfer(
            menu.containerId,
            sourceSlot,
            targetSlots,
            menu.getSlot(sourceSlot).getItem().copy(),
            mode
         )
      );
      return advancePendingTransfer(minecraft, stopwatch, canClick, onBlocked);
   }

   private static final class PendingTransfer {
      private final int containerId;
      private final int sourceSlot;
      private final int[] targetSlots;
      private final ItemStack template;
      private final sg.InventoryTransferController.TransferMode mode;
      private final int initialTotalCount;
      private final int initialStackCount;
      private final int stackLimit;
      private int phase;
      private int expectedRemainder;
      private int returnSlot = -1;
      private long phaseStartedAtMillis;
      private static final String RETURN_CURSOR_BLOCKED_MESSAGE = "Предмет застрял в курсоре, освободи слот инвентаря";
      private static final String CONSOLIDATE_CURSOR_BLOCKED_MESSAGE = "Предмет застрял в курсоре, освободи слот инвентаря";
      private static final long PHASE_TIMEOUT_MILLIS = 1500L;

      private boolean isConsumedBrewingFuelTarget(AbstractContainerMenu menu, int slotIndex) {
         return slotIndex == 4
            && menu instanceof BrewingStandMenu brewingMenu
            && this.template.is(ItemTags.BREWING_FUEL)
            && brewingMenu.getFuel() > 0;
      }

      private static boolean isInvalidSlot(AbstractContainerMenu menu, int slotIndex) {
         return slotIndex < 0 || slotIndex >= menu.slots.size();
      }

      private boolean waitForTransferConfirmation(
         Minecraft minecraft, Stopwatch stopwatch, BooleanSupplier canClick, Consumer<String> onBlocked
      ) {
         AbstractContainerMenu menu = minecraft.player.containerMenu;
         if (menu.getCarried().isEmpty() && this.finishIfConfirmed(menu)) {
            return true;
         } else {
            return this.phaseTimedOut() ? this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked) : true;
         }
      }

      private PendingTransfer(
         int containerId,
         int sourceSlot,
         int[] targetSlots,
         ItemStack template,
         sg.InventoryTransferController.TransferMode mode
      ) {
         this(containerId, sourceSlot, targetSlots, template, mode, 0, 0, 0);
      }

      private boolean collectMatchingStacks(
         Minecraft minecraft,
         AbstractContainerMenu menu,
         Stopwatch stopwatch,
         BooleanSupplier canClick,
         Consumer<String> onBlocked
      ) {
         ItemStack carried = menu.getCarried();
         if (carried.isEmpty()) {
            return this.waitForSourceOrRetry(menu, menu.getSlot(this.sourceSlot));
         }

         if (!this.matchesTemplate(carried)) {
            return this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked);
         }

         if (!canClick.getAsBoolean()) {
            return true;
         }

         minecraft.gameMode.handleInventoryMouseClick(this.containerId, this.sourceSlot, 0, ClickType.PICKUP_ALL, minecraft.player);
         stopwatch.reset();
         this.setPhase(2);
         return true;
      }

      private boolean phaseTimedOut() {
         return System.currentTimeMillis() - this.phaseStartedAtMillis > PHASE_TIMEOUT_MILLIS;
      }

      private boolean finishIfConfirmed(AbstractContainerMenu menu) {
         if (menu != null && this.targetsFilled(menu) && this.hasExpectedRemainder(menu)) {
            sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
            return true;
         } else {
            return false;
         }
      }

      private boolean hasExpectedRemainder(AbstractContainerMenu menu) {
         if (this.expectedRemainder <= 0) {
            return true;
         }

         if (this.returnSlot >= 0 && this.returnSlot < menu.slots.size()) {
            ItemStack returnStack = menu.getSlot(this.returnSlot).getItem();
            if (this.matchesTemplate(returnStack) && returnStack.getCount() >= this.expectedRemainder) {
               return true;
            }
         }

         for (Slot slot : menu.slots) {
            if (this.matchesTemplate(slot.getItem()) && slot.getItem().getCount() >= this.expectedRemainder) {
               return true;
            }
         }

         return false;
      }

      private boolean cancelAndReturnCursor(
         Minecraft minecraft, Stopwatch stopwatch, BooleanSupplier canClick, Consumer<String> onBlocked
      ) {
         if (sg.InventoryTransferController.hasCarriedStack(minecraft)) {
            boolean returned = sg.InventoryTransferController.returnCarriedStack(
               minecraft, stopwatch, canClick, onBlocked
            );
            if (!sg.InventoryTransferController.hasCarriedStack(minecraft)) {
               sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
               return true;
            } else {
               return returned;
            }
         } else {
            sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
            return false;
         }
      }

      private boolean waitForSourceOrRetry(AbstractContainerMenu menu, Slot source) {
         if (this.phaseTimedOut()) {
            if (!this.targetsFilled(menu) && this.matchesTemplate(source.getItem())) {
               this.setPhase(0);
               return true;
            } else {
               sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
               return false;
            }
         } else {
            return true;
         }
      }

      private int largestMatchingCount(AbstractContainerMenu menu) {
         int count = 0;

         for (Slot slot : menu.slots) {
            if (this.matchesTemplate(slot.getItem())) {
               count = Math.max(count, slot.getItem().getCount());
            }
         }

         return count;
      }

      private int totalMatchingCount(AbstractContainerMenu menu) {
         int count = 0;

         for (Slot slot : menu.slots) {
            if (this.matchesTemplate(slot.getItem())) {
               count += slot.getItem().getCount();
            }
         }

         return count;
      }

      private PendingTransfer(
         int containerId,
         int sourceSlot,
         int[] targetSlots,
         ItemStack template,
         sg.InventoryTransferController.TransferMode mode,
         int initialTotalCount,
         int initialStackCount,
         int stackLimit
      ) {
         this.containerId = containerId;
         this.sourceSlot = sourceSlot;
         this.targetSlots = targetSlots;
         this.template = template;
         this.mode = mode;
         this.initialTotalCount = initialTotalCount;
         this.initialStackCount = initialStackCount;
         this.stackLimit = stackLimit;
         this.phaseStartedAtMillis = System.currentTimeMillis();
      }

      private void distributeQuickCraft(Minecraft minecraft, AbstractContainerMenu menu) {
         minecraft.gameMode
            .handleInventoryMouseClick(this.containerId, -999, AbstractContainerMenu.getQuickcraftMask(0, 0), ClickType.QUICK_CRAFT, minecraft.player);

         for (int slotIndex : this.targetSlots) {
            Slot slot = menu.getSlot(slotIndex);
            if (slot.mayPlace(menu.getCarried())) {
               minecraft.gameMode
                  .handleInventoryMouseClick(
                     this.containerId, slotIndex, AbstractContainerMenu.getQuickcraftMask(1, 0), ClickType.QUICK_CRAFT, minecraft.player
                  );
            }
         }

         minecraft.gameMode
            .handleInventoryMouseClick(this.containerId, -999, AbstractContainerMenu.getQuickcraftMask(2, 0), ClickType.QUICK_CRAFT, minecraft.player);
      }

      private static int findPreferredReturnSlot(
         AbstractContainerMenu menu, Inventory inventory, int preferredSlot, ItemStack carried
      ) {
         if (preferredSlot >= 0 && preferredSlot < menu.slots.size()) {
            Slot slot = menu.getSlot(preferredSlot);
            if (slot.container == inventory
               && (
                  slot.getItem().isEmpty() && slot.mayPlace(carried)
                     || sg.InventoryTransferController.canMergeIntoSlot(slot, carried)
               )) {
               return preferredSlot;
            }
         }

         return sg.InventoryTransferController.findCarriedReturnSlot(menu, inventory, carried);
      }

      private boolean targetsAcceptTransfer(AbstractContainerMenu menu) {
         for (int slotIndex : this.targetSlots) {
            Slot slot = menu.getSlot(slotIndex);
            if (this.mode != sg.InventoryTransferController.TransferMode.One && this.mode != sg.InventoryTransferController.TransferMode.Stack) {
               if (slot.hasItem() && !this.matchesTemplate(slot.getItem())) {
                  return false;
               }
            } else if (slot.hasItem()) {
               return false;
            }
         }

         return true;
      }

      private boolean placeTransfer(
         Minecraft minecraft,
         AbstractContainerMenu menu,
         Stopwatch stopwatch,
         BooleanSupplier canClick,
         Consumer<String> onBlocked
      ) {
         Slot source = menu.getSlot(this.sourceSlot);
         ItemStack carried = menu.getCarried();
         if (this.targetsFilled(menu)) {
            this.setPhase(2);
            return true;
         }

         if (carried.isEmpty()) {
            return this.waitForSourceOrRetry(menu, source);
         }

         if (!this.matchesTemplate(carried)) {
            return this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked);
         }

         if (!canClick.getAsBoolean()) {
            return true;
         }

         switch (this.mode) {
            case One:
               this.expectedRemainder = Math.max(0, this.template.getCount() - 1);
               minecraft.gameMode.handleInventoryMouseClick(this.containerId, this.targetSlots[0], 1, ClickType.PICKUP, minecraft.player);
               break;
            case Stack:
               this.expectedRemainder = 0;
               minecraft.gameMode.handleInventoryMouseClick(this.containerId, this.targetSlots[0], 0, ClickType.PICKUP, minecraft.player);
               break;
            case Split:
               this.expectedRemainder = 0;
               this.distributeQuickCraft(minecraft, menu);
               break;
            case AllSetup:
               return this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked);
         }

         stopwatch.reset();
         this.setPhase(2);
         return true;
      }

      private boolean returnRemainder(
         Minecraft minecraft,
         AbstractContainerMenu menu,
         Stopwatch stopwatch,
         BooleanSupplier canClick,
         Consumer<String> onBlocked
      ) {
         ItemStack carried = menu.getCarried();
         if (!this.targetsFilled(menu)) {
            if (this.phaseTimedOut()) {
               this.setPhase(1);
            }

            return true;
         } else if (carried.isEmpty()) {
            if (this.finishIfConfirmed(menu)) {
               return true;
            }

            this.setPhase(3);
            return true;
         } else if (!canClick.getAsBoolean()) {
            return true;
         } else {
            int returnSlot = findPreferredReturnSlot(menu, minecraft.player.getInventory(), this.sourceSlot, carried);
            if (returnSlot == -1) {
               onBlocked.accept(RETURN_CURSOR_BLOCKED_MESSAGE);
               return true;
            } else {
               this.returnSlot = returnSlot;
               minecraft.gameMode
                  .handleInventoryMouseClick(this.containerId, returnSlot, 0, ClickType.PICKUP, minecraft.player);
               stopwatch.reset();
               this.setPhase(3);
               return true;
            }
         }
      }

      private boolean storeConsolidatedStack(
         Minecraft minecraft,
         AbstractContainerMenu menu,
         Stopwatch stopwatch,
         BooleanSupplier canClick,
         Consumer<String> onBlocked
      ) {
         ItemStack carried = menu.getCarried();
         if (carried.isEmpty()) {
            if (this.consolidationConfirmed(menu)) {
               sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
               return true;
            } else {
               return this.phaseTimedOut() ? this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked) : true;
            }
         } else if (!this.matchesTemplate(carried)) {
            return this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked);
         } else if (!canClick.getAsBoolean()) {
            return true;
         } else {
            int returnSlot = findPreferredReturnSlot(menu, minecraft.player.getInventory(), this.sourceSlot, carried);
            if (returnSlot == -1) {
               onBlocked.accept(CONSOLIDATE_CURSOR_BLOCKED_MESSAGE);
               return true;
            } else {
               this.returnSlot = returnSlot;
               minecraft.gameMode
                  .handleInventoryMouseClick(this.containerId, returnSlot, 0, ClickType.PICKUP, minecraft.player);
               stopwatch.reset();
               this.setPhase(3);
               return true;
            }
         }
      }

      private boolean targetSlotsValid(AbstractContainerMenu menu) {
         for (int slotIndex : this.targetSlots) {
            if (isInvalidSlot(menu, slotIndex)) {
               return false;
            }
         }

         return true;
      }

      private void setPhase(int phase) {
         this.phase = phase;
         this.phaseStartedAtMillis = System.currentTimeMillis();
      }

      private boolean consolidationConfirmed(AbstractContainerMenu menu) {
         if (menu != null && this.initialStackCount >= 2) {
            int totalCount = this.totalMatchingCount(menu);
            if (totalCount != this.initialTotalCount) {
               return false;
            } else {
               int stackCount = this.matchingStackCount(menu);
               if (stackCount > 0 && stackCount <= this.initialStackCount) {
                  int largestCount = this.largestMatchingCount(menu);
                  int expectedCount = this.stackLimit > 0 ? Math.min(this.initialTotalCount, this.stackLimit) : this.template.getCount() + 1;
                  return stackCount < this.initialStackCount
                     || largestCount >= expectedCount
                     || largestCount > this.template.getCount();
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      }

      private boolean matchesTemplate(ItemStack stack) {
         return !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, this.template);
      }

      private boolean clearAndReturn(boolean result) {
         sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
         return result;
      }

      private boolean pickUpSource(
         Minecraft minecraft,
         AbstractContainerMenu menu,
         Stopwatch stopwatch,
         BooleanSupplier canClick
      ) {
         if (!menu.getCarried().isEmpty()) {
            return this.clearAndReturn(true);
         }

         Slot source = menu.getSlot(this.sourceSlot);
         if (!this.targetsAcceptTransfer(menu) || !this.matchesTemplate(source.getItem())) {
            return this.clearAndReturn(false);
         }

         if (!canClick.getAsBoolean()) {
            return true;
         }

         minecraft.gameMode.handleInventoryMouseClick(this.containerId, this.sourceSlot, 0, ClickType.PICKUP, minecraft.player);
         stopwatch.reset();
         this.setPhase(1);
         return true;
      }

      private boolean advance(
         Minecraft minecraft, Stopwatch stopwatch, BooleanSupplier canClick, Consumer<String> onBlocked
      ) {
         if (minecraft.player != null && minecraft.gameMode != null) {
            AbstractContainerMenu menu = minecraft.player.containerMenu;
            if (menu == null) {
               sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
               return false;
            }

            if (menu.containerId != this.containerId || isInvalidSlot(menu, this.sourceSlot) || !this.targetSlotsValid(menu)) {
               return this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked);
            }

            if (this.mode == sg.InventoryTransferController.TransferMode.AllSetup) {
               return switch (this.phase) {
                  case 0 -> this.pickUpSource(minecraft, menu, stopwatch, canClick);
                  case 1 -> this.collectMatchingStacks(minecraft, menu, stopwatch, canClick, onBlocked);
                  case 2 -> this.storeConsolidatedStack(minecraft, menu, stopwatch, canClick, onBlocked);
                  case 3 -> this.waitForConsolidationConfirmation(minecraft, stopwatch, canClick, onBlocked);
                  default -> {
                     sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
                     yield false;
                  }
               };
            } else {
               return switch (this.phase) {
                  case 0 -> this.pickUpSource(minecraft, menu, stopwatch, canClick);
                  case 1 -> this.placeTransfer(minecraft, menu, stopwatch, canClick, onBlocked);
                  case 2 -> this.returnRemainder(
                     minecraft, menu, stopwatch, canClick, onBlocked
                  );
                  case 3 -> this.waitForTransferConfirmation(minecraft, stopwatch, canClick, onBlocked);
                  default -> {
                     sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
                     yield false;
                  }
               };
            }
         } else {
            sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
            return false;
         }
      }

      private boolean waitForConsolidationConfirmation(
         Minecraft minecraft, Stopwatch stopwatch, BooleanSupplier canClick, Consumer<String> onBlocked
      ) {
         AbstractContainerMenu menu = minecraft.player.containerMenu;
         if (menu.getCarried().isEmpty() && this.consolidationConfirmed(menu)) {
            sg.InventoryTransferController.setPendingTransfer((sg.InventoryTransferController.PendingTransfer)null);
            return true;
         } else {
            return this.phaseTimedOut() ? this.cancelAndReturnCursor(minecraft, stopwatch, canClick, onBlocked) : true;
         }
      }

      private int matchingStackCount(AbstractContainerMenu menu) {
         int count = 0;

         for (Slot slot : menu.slots) {
            if (this.matchesTemplate(slot.getItem())) {
               count++;
            }
         }

         return count;
      }

      private boolean targetsFilled(AbstractContainerMenu menu) {
         for (int slotIndex : this.targetSlots) {
            Slot slot = menu.getSlot(slotIndex);
            if ((!slot.hasItem() || !this.matchesTemplate(slot.getItem()))
               && !this.isConsumedBrewingFuelTarget(menu, slotIndex)) {
               return false;
            }
         }

         return true;
      }
   }

   private enum TransferMode {
      One,
      Stack,
      Split,
      AllSetup;
   }
}
