package britva.client.module.impl.player;

import britva.client.api.MinecraftAccess;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import sg.MovementTraceRecorder;
import sg.LootPlan;

final class VBSuckerInventoryManager {
   private final VBSucker owner;
   private final Map<String, Integer> baselineCounts = new HashMap<>();
   private final Map<String, double[]> lastThrowByItem = new HashMap<>();
   private boolean baselineInitialized;
   private long tickCounter;
   private VBSuckerInventoryManager.Phase phase = VBSuckerInventoryManager.Phase.IDLE;
   private long phaseStartTick;
   private int idleInputTicks;
   private int fullInventoryTicks;
   private static final long MAX_STOPPING_TICKS = 30L;
   private static final String FULL_INVENTORY_DROP_REASON = "полный инвентарь";
   private static final String WAITING_DROP_REASON = "жду предмет";
   private static final String FULL_INVENTORY_STOP_TRACE = "inventory full: stop to throw";
   private static final String FULL_INVENTORY_CHAT_WARNING = "§c[VBSucker] инвентарь фулл - ливай";
   private static final String FULL_INVENTORY_DISABLE_TRACE = "inventory full: off";
   private static final double RECENT_THROW_COOLDOWN_TICKS = 200.0;
   private static final double RECENT_THROW_DISTANCE = 3.0;

   private List<int[]> collectDropCandidates(Map<String, Integer> currentCounts, boolean skipRecentNearbyThrows) {
      List<int[]> candidates = new ArrayList<>();
      Map<String, Integer> remainingSurplusByItem = new HashMap<>();
      Inventory inventory = MinecraftAccess.mc.player.getInventory();

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty() && !this.owner.isSelectedLootStack(stack)) {
            String itemKey = itemIdentityKey(stack);
            int surplus = remainingSurplusByItem.computeIfAbsent(
               itemKey,
               missingItemKey -> currentCounts.getOrDefault(missingItemKey, 0) - this.baselineCounts.getOrDefault(missingItemKey, 0)
            );
            if (surplus > 0) {
               if (skipRecentNearbyThrows) {
                  double[] lastThrow = this.lastThrowByItem.get(itemKey);
                  if (lastThrow != null
                     && this.tickCounter - lastThrow[0] < RECENT_THROW_COOLDOWN_TICKS
                     && Math.hypot(
                           MinecraftAccess.mc.player.getX() - lastThrow[1],
                           MinecraftAccess.mc.player.getZ() - lastThrow[2]
                        )
                        < RECENT_THROW_DISTANCE) {
                     continue;
                  }
               }

               int dropCount = Math.min(surplus, stack.getCount());
               remainingSurplusByItem.put(itemKey, surplus - dropCount);
               candidates.add(new int[]{slot, dropCount});
            }
         }
      }

      return candidates;
   }

   private Map<String, Integer> countInventoryItems() {
      Map<String, Integer> counts = new HashMap<>();
      Inventory inventory = MinecraftAccess.mc.player.getInventory();

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty()) {
            counts.merge(itemIdentityKey(stack), stack.getCount(), Integer::sum);
         }
      }

      return counts;
   }

   private static boolean hasNoMovementInput() {
      Input input = MinecraftAccess.mc.player.input == null ? null : MinecraftAccess.mc.player.input.keyPresses;
      return input == null
         || !input.forward()
            && !input.backward()
            && !input.left()
            && !input.right()
            && !input.jump()
            && !input.shift()
            && !input.sprint();
   }

   private static void showChatMessage(String message) {
      try {
         if (MinecraftAccess.mc.gui != null) {
            MinecraftAccess.mc.gui.getChat().addMessage(Component.literal(message));
         }
      } catch (Throwable chatFailure) {
      }
   }

   void update(sg.LootPlan plan) {
      if (MinecraftAccess.mc.player != null && MinecraftAccess.mc.gameMode != null) {
         this.tickCounter++;
         this.idleInputTicks = hasNoMovementInput() ? this.idleInputTicks + 1 : 0;
         Map<String, Integer> currentCounts = this.countInventoryItems();
         if (!this.baselineInitialized) {
            this.baselineCounts.putAll(currentCounts);
            this.baselineInitialized = true;
         } else {
            for (Entry<String, Integer> baselineEntry : this.baselineCounts.entrySet()) {
               int currentCount = currentCounts.getOrDefault(baselineEntry.getKey(), 0);
               if (currentCount < baselineEntry.getValue()) {
                  baselineEntry.setValue(currentCount);
               }
            }

            if (MinecraftAccess.mc.screen != null) {
               currentCounts.forEach(
                  (itemKey, count) -> this.baselineCounts.merge(itemKey, count, Math::max)
               );
               this.cancelDropPause();
            } else {
               boolean evading = plan != null && plan.kind() == sg.LootPlan.Kind.EVADE;
               Inventory inventory = MinecraftAccess.mc.player.getInventory();
               boolean inventoryFull = inventory.getFreeSlot() < 0;
               boolean dropDisabledItems = this.owner.getDiscardDisabledLoot().getValue();
               switch (this.phase) {
                  case STOPPING:
                     List<int[]> stoppingCandidates = dropDisabledItems ? this.collectDropCandidates(currentCounts, false) : List.of();
                     if (!stoppingCandidates.isEmpty() && !evading && this.tickCounter - this.phaseStartTick <= MAX_STOPPING_TICKS) {
                        if (this.idleInputTicks >= 2) {
                           this.throwCandidates(stoppingCandidates, FULL_INVENTORY_DROP_REASON);
                           this.phase = VBSuckerInventoryManager.Phase.AFTER;
                           this.phaseStartTick = this.tickCounter;
                        }

                        return;
                     }

                     this.cancelDropPause();
                     return;
                  case AFTER:
                     if (this.tickCounter - this.phaseStartTick >= 1L) {
                        this.owner.getPathingController().setThrowFrozen(false);
                        this.phase = VBSuckerInventoryManager.Phase.IDLE;
                     }

                     return;
                  default:
                     if (dropDisabledItems && !evading) {
                        if (plan != null && plan.kind() == sg.LootPlan.Kind.WAIT && this.idleInputTicks >= 2) {
                           List<int[]> waitingCandidates = this.collectDropCandidates(currentCounts, true);
                           if (!waitingCandidates.isEmpty()) {
                              this.throwCandidates(waitingCandidates, WAITING_DROP_REASON);
                              this.owner.getPathingController().setThrowFrozen(true);
                              this.phase = VBSuckerInventoryManager.Phase.AFTER;
                              this.phaseStartTick = this.tickCounter;
                              return;
                           }
                        }

                        if (inventoryFull && !this.collectDropCandidates(currentCounts, false).isEmpty()) {
                           this.owner.getPathingController().setThrowFrozen(true);
                           this.phase = VBSuckerInventoryManager.Phase.STOPPING;
                           this.phaseStartTick = this.tickCounter;
                           sg.MovementTraceRecorder.appendMark(FULL_INVENTORY_STOP_TRACE);
                           return;
                        }
                     }

                     boolean noDiscardableItems = !dropDisabledItems || this.collectDropCandidates(currentCounts, false).isEmpty();
                     if (inventoryFull && noDiscardableItems) {
                        if (++this.fullInventoryTicks >= 10) {
                           this.fullInventoryTicks = 0;
                           showChatMessage(FULL_INVENTORY_CHAT_WARNING);
                           sg.MovementTraceRecorder.appendMark(FULL_INVENTORY_DISABLE_TRACE);
                           this.owner.setEnabled(false);
                        }
                     } else {
                        this.fullInventoryTicks = 0;
                     }
               }
            }
         }
      }
   }

   private void cancelDropPause() {
      if (this.phase != VBSuckerInventoryManager.Phase.IDLE) {
         this.owner.getPathingController().setThrowFrozen(false);
         this.phase = VBSuckerInventoryManager.Phase.IDLE;
      }
   }

   private void throwCandidates(List<int[]> candidates, String reason) {
      Inventory inventory = MinecraftAccess.mc.player.getInventory();
      int clickCount = 0;

      for (int[] candidate : candidates) {
         ItemStack stack = inventory.getItem(candidate[0]);
         if (!stack.isEmpty()) {
            String itemKey = itemIdentityKey(stack);
            String itemPath = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (candidate[0] >= 0 && candidate[0] <= 35) {
               int containerSlot = candidate[0] < 9 ? candidate[0] + 36 : candidate[0];
               int containerId = MinecraftAccess.mc.player.inventoryMenu.containerId;
               if (candidate[1] >= stack.getCount()) {
                  int stackCount = stack.getCount();
                  MinecraftAccess.mc
                     .gameMode
                     .handleInventoryMouseClick(containerId, containerSlot, 1, ClickType.THROW, MinecraftAccess.mc.player);
                  clickCount++;
                  sg.MovementTraceRecorder.appendMark("throw " + itemPath + " x" + stackCount + " (" + reason + ")");
               } else {
                  int singleDropCount = Math.min(candidate[1], 16 - clickCount);

                  for (int dropIndex = 0; dropIndex < singleDropCount; dropIndex++) {
                     MinecraftAccess.mc
                        .gameMode
                        .handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.THROW, MinecraftAccess.mc.player);
                  }

                  clickCount += singleDropCount;
                  sg.MovementTraceRecorder.appendMark("throw " + itemPath + " x" + singleDropCount + " (" + reason + ")");
               }

               this.lastThrowByItem.put(itemKey, new double[]{this.tickCounter, MinecraftAccess.mc.player.getX(), MinecraftAccess.mc.player.getZ()});
               if (clickCount >= 16) {
                  break;
               }
            }
         }
      }
   }

   private static String itemIdentityKey(ItemStack stack) {
      return BuiltInRegistries.ITEM.getKey(stack.getItem()) + "|" + stack.getHoverName().getString();
   }

   void reset() {
      this.baselineCounts.clear();
      this.lastThrowByItem.clear();
      this.baselineInitialized = false;
      this.fullInventoryTicks = 0;
      this.idleInputTicks = 0;
      if (this.phase != VBSuckerInventoryManager.Phase.IDLE) {
         this.owner.getPathingController().setThrowFrozen(false);
      }

      this.phase = VBSuckerInventoryManager.Phase.IDLE;
   }

   VBSuckerInventoryManager(VBSucker owner) {
      this.owner = owner;
   }

   private enum Phase {
      IDLE,
      STOPPING,
      AFTER;
   }
}
