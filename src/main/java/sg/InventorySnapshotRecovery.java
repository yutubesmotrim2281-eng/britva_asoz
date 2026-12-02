package sg;

import britva.client.BritvaClient;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.module.impl.player.AutoEventLoot;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class InventorySnapshotRecovery {
   private static final long RESTORE_DELAY_MILLIS_ALIAS = 1500L;
   private static final long DEATH_GRACE_MILLIS_ALIAS = 30000L;
   private static final Map<UUID, sg.InventorySnapshotRecovery.Snapshot> snapshots = new ConcurrentHashMap<>();
   private static final long RESTORE_DEATH_GRACE_MILLIS = 30000L;
   private static final String EMPTY_INVENTORY_LOG_CHANNEL = "inv";
   private static final long RESTORE_DELAY_MILLIS = 1500L;
   private static final String DEATH_LOG_CHANNEL = "inv";
   private static final String EMPTY_WINDOW_LOG_CHANNEL = "inv";
   private static final long EMPTY_CHECK_DEATH_GRACE_MILLIS = 30000L;
   private static final String RESTORE_LOG_CHANNEL = "inv";
   private static final String CAPTURE_LOG_CHANNEL = "inv";
   private static final String EMPTY_ARMOR_LABEL = "-";

   private static boolean isRecoveryEnabled() {
      try {
         AutoEventLoot module = BritvaClient.getInstance().getModules().get(AutoEventLoot.class);
         return module != null && module.isEnabled() && BotSessionManager.getInstance().isModuleActiveForCurrentSession(module);
      } catch (Throwable failure) {
         return false;
      }
   }

   private static int occupiedSlots(Inventory inventory) {
      int occupied = 0;

      for (ItemStack stack : inventory.items) {
         if (!stack.isEmpty()) {
            occupied++;
         }
      }

      for (ItemStack stack : inventory.armor) {
         if (!stack.isEmpty()) {
            occupied++;
         }
      }

      for (ItemStack stack : inventory.offhand) {
         if (!stack.isEmpty()) {
            occupied++;
         }
      }

      return occupied;
   }

   private static void restore(LocalPlayer player, sg.InventorySnapshotRecovery.Snapshot snapshot, long nowMillis) {
      Inventory inventory = player.getInventory();

      for (int slot = 0; slot < 36; slot++) {
         inventory.items.set(slot, snapshot.items.get(slot).copy());
      }

      for (int slot = 0; slot < 4; slot++) {
         inventory.armor.set(slot, snapshot.armor.get(slot).copy());
      }

      inventory.offhand.set(0, snapshot.offhand.get(0).copy());
      long emptyDurationMillis = nowMillis - snapshot.emptySinceMillis;
      snapshot.emptySinceMillis = 0L;
      snapshot.restoreCount++;
      sg.ClientTraceLog.log(
         RESTORE_LOG_CHANNEL,
         "вернул инвентарь "
            + player.getGameProfile().getName()
            + ": "
            + occupiedSlots(snapshot)
            + " предметов, броня "
            + armorSummary(snapshot)
            + " (пусто было "
            + emptyDurationMillis
            + " мс, возврат №"
            + snapshot.restoreCount
            + ")"
      );
   }

   public static int occupiedSlots(LocalPlayer player) {
      return player == null ? -1 : occupiedSlots(player.getInventory());
   }

   public static boolean isEmptyAfterDeathGrace(LocalPlayer player) {
      if (player == null) {
         return false;
      } else {
         sg.InventorySnapshotRecovery.Snapshot snapshot = snapshots.get(player.getUUID());
         if (snapshot != null && snapshot.valid) {
            return System.currentTimeMillis() - snapshot.deathMillis < EMPTY_CHECK_DEATH_GRACE_MILLIS ? false : occupiedSlots(player.getInventory()) == 0;
         } else {
            return false;
         }
      }
   }

   private static boolean isInHub(LocalPlayer player) {
      try {
         for (BotSession session : BotSessionManager.getInstance().getSessions()) {
            LocalPlayer sessionPlayer = session.getRawPlayer();
            if (sessionPlayer != null && sessionPlayer.getUUID().equals(player.getUUID())) {
               return session.isHub();
            }
         }
      } catch (Throwable failure) {
      }

      return BossHealthOverlay.isHub;
   }

   private static String armorSummary(sg.InventorySnapshotRecovery.Snapshot snapshot) {
      StringBuilder summary = new StringBuilder();

      for (ItemStack stack : snapshot.armor) {
         if (summary.length() > 0) {
            summary.append('/');
         }

         summary.append(stack.isEmpty() ? EMPTY_ARMOR_LABEL : stack.getItem().toString());
      }

      return summary.toString();
   }

   private static int occupiedSlots(sg.InventorySnapshotRecovery.Snapshot snapshot) {
      int occupied = 0;

      for (ItemStack stack : snapshot.items) {
         if (!stack.isEmpty()) {
            occupied++;
         }
      }

      for (ItemStack stack : snapshot.armor) {
         if (!stack.isEmpty()) {
            occupied++;
         }
      }

      for (ItemStack stack : snapshot.offhand) {
         if (!stack.isEmpty()) {
            occupied++;
         }
      }

      return occupied;
   }

   public static void tick(LocalPlayer player) {
      if (player != null) {
         sg.InventorySnapshotRecovery.Snapshot snapshot = snapshots.computeIfAbsent(
            player.getUUID(), uuid -> new sg.InventorySnapshotRecovery.Snapshot()
         );
         long nowMillis = System.currentTimeMillis();
         if (!isRecoveryEnabled()) {
            snapshot.emptySinceMillis = 0L;
         } else {
            Inventory inventory = player.getInventory();
            if (player.isDeadOrDying()) {
               snapshot.deathMillis = nowMillis;
               snapshot.emptySinceMillis = 0L;
            } else if (isInHub(player)) {
               snapshot.emptySinceMillis = 0L;
            } else {
               int occupied = occupiedSlots(inventory);
               if (occupied > 0) {
                  snapshot.emptySinceMillis = 0L;
                  capture(snapshot, player, inventory);
               } else if (snapshot.valid) {
                  if (nowMillis - snapshot.deathMillis >= RESTORE_DEATH_GRACE_MILLIS) {
                     if (snapshot.emptySinceMillis == 0L) {
                        snapshot.emptySinceMillis = nowMillis;
                        sg.ClientTraceLog.log(
                           EMPTY_INVENTORY_LOG_CHANNEL,
                           "инвентарь пуст у "
                              + player.getGameProfile().getName()
                              + " — жду 1500 мс, в снимке "
                              + occupiedSlots(snapshot)
                              + " предметов"
                        );
                     } else if (nowMillis - snapshot.emptySinceMillis >= RESTORE_DELAY_MILLIS) {
                        restore(player, snapshot, nowMillis);
                     }
                  }
               }
            }
         }
      }
   }

   public static void logEmptyWindow(Player player, int previousOccupiedSlots) {
      if (player != null) {
         sg.ClientTraceLog.log(
            EMPTY_WINDOW_LOG_CHANNEL, "сервер прислал пустое окно 0 для " + player.getGameProfile().getName() + ", было " + previousOccupiedSlots + " предметов"
         );
      }
   }

   public static void onDeath(LocalPlayer player) {
      if (player != null) {
         sg.InventorySnapshotRecovery.Snapshot snapshot = snapshots.computeIfAbsent(
            player.getUUID(), uuid -> new sg.InventorySnapshotRecovery.Snapshot()
         );
         snapshot.deathMillis = System.currentTimeMillis();
         snapshot.emptySinceMillis = 0L;
         snapshot.valid = false;
         sg.ClientTraceLog.log(DEATH_LOG_CHANNEL, "смерть " + player.getGameProfile().getName() + " — снимок инвентаря выброшен, возвращать нечего");
      }
   }

   private InventorySnapshotRecovery() {
   }

   private static void capture(sg.InventorySnapshotRecovery.Snapshot snapshot, LocalPlayer player, Inventory inventory) {
      boolean hasArmor = false;

      for (ItemStack stack : inventory.armor) {
         if (!stack.isEmpty()) {
            hasArmor = true;
            break;
         }
      }

      if (hasArmor) {
         boolean firstCapture = !snapshot.valid;

         for (int slot = 0; slot < 36; slot++) {
            snapshot.items.set(slot, inventory.items.get(slot).copy());
         }

         for (int slot = 0; slot < 4; slot++) {
            snapshot.armor.set(slot, inventory.armor.get(slot).copy());
         }

         snapshot.offhand.set(0, inventory.offhand.get(0).copy());
         snapshot.valid = true;
         if (firstCapture) {
            sg.ClientTraceLog.log(
               CAPTURE_LOG_CHANNEL,
               "снимок набора "
                  + player.getGameProfile().getName()
                  + ": "
                  + occupiedSlots(snapshot)
                  + " предметов, броня "
                  + armorSummary(snapshot)
            );
         }
      }
   }

   private static final class Snapshot {
      final NonNullList<ItemStack> items = NonNullList.withSize(36, ItemStack.EMPTY);
      final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);
      final NonNullList<ItemStack> offhand = NonNullList.withSize(1, ItemStack.EMPTY);
      boolean valid;
      long emptySinceMillis;
      long deathMillis;
      int restoreCount;
   }
}
