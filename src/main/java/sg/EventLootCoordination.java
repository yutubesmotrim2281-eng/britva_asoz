package sg;

import britva.client.bot.BotSession;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

public final class EventLootCoordination {
   public static final long Бц = 15000L;
   private static final Map<Object, sg.EventLootCoordination.Claim> anarchyClaims = new ConcurrentHashMap<>();
   private static final long Ба = 10000L;
   private static final Map<Object, Long> workerHeartbeats = new ConcurrentHashMap<>();
   private static final Map<Object, Boolean> scanningWorkers = new ConcurrentHashMap<>();
   private static final Map<Object, Boolean> finishedWorkers = new ConcurrentHashMap<>();
   private static volatile long sharedPauseUntil;
   private static final Map<String, sg.EventLootCoordination.Found> foundEvents = new ConcurrentHashMap<>();
   private static final Object scanLock = new Object();
   private static long nextScanAt;
   private static final Map<String, sg.EventLootCoordination.Soon> upcomingEvents = new ConcurrentHashMap<>();
   private static final Map<Integer, Long> blockedAnarchies = new ConcurrentHashMap<>();
   public static final long Би = 300000L;
   private static final long Б诶 = 3600000L;
   private static final Map<Integer, Integer> anarchyFailureCounts = new ConcurrentHashMap<>();
   private static final Map<Object, sg.EventLootCoordination.ChestClaim> chestClaims = new ConcurrentHashMap<>();
   private static final Map<BlockPos, Long> lootedChests = new ConcurrentHashMap<>();
   private static final long Б6 = 300000L;
   private static final Map<String, sg.EventLootCoordination.SlotClaim> slotClaims = new ConcurrentHashMap<>();
   private static final long Бг = 400L;
   private static final long NANOS_PER_MILLISECOND = 1000000L;
   private static final long WORKER_HEARTBEAT_TTL = 10000L;
   private static final long UPCOMING_EVENT_GRACE = 120000L;
   private static final long MAX_ANARCHY_BACKOFF = 3600000L;
   private static final long BASE_ANARCHY_BACKOFF = 300000L;
   private static final long CHEST_CLAIM_TTL = 15000L;
   private static final long SLOT_CLAIM_TTL = 400L;
   private static final long LOOTED_CHEST_TTL = 300000L;
   private static final long ANARCHY_CLAIM_TTL = 15000L;

   public static void claimAnarchy(Object worker, int anarchy) {
      if (worker != null && anarchy > 0) {
         anarchyClaims.put(worker, new sg.EventLootCoordination.Claim(anarchy, nowMillis() + ANARCHY_CLAIM_TTL));
      }
   }

   public static boolean otherScannersFinished(Object worker) {
      long now = nowMillis();
      Object excludedWorkerName = worker == null ? null : workerName(worker);

      for (Entry<Object, Long> heartbeatEntry : workerHeartbeats.entrySet()) {
         Object workerName = heartbeatEntry.getKey();
         if (!workerName.equals(excludedWorkerName)
            && heartbeatEntry.getValue() >= now
            && Boolean.TRUE.equals(scanningWorkers.get(workerName))
            && !Boolean.TRUE.equals(finishedWorkers.get(workerName))) {
            return false;
         }
      }

      return true;
   }

   public static void releaseAnarchy(Object worker) {
      if (worker != null) {
         anarchyClaims.remove(worker);
      }
   }

   public static long sharedPauseUntil() {
      return sharedPauseUntil > nowMillis() ? sharedPauseUntil : 0L;
   }

   public static List<sg.EventLootCoordination.Soon> upcomingEvents() {
      long now = nowMillis();
      List<sg.EventLootCoordination.Soon> events = new ArrayList<>();

      for (Entry<String, sg.EventLootCoordination.Soon> eventEntry : upcomingEvents.entrySet()) {
         sg.EventLootCoordination.Soon event = eventEntry.getValue();
         if (event.startsAt() + UPCOMING_EVENT_GRACE < now) {
            upcomingEvents.remove(eventEntry.getKey());
         } else {
            events.add(event);
         }
      }

      return events;
   }

   public static void claimSlot(Object owner, BlockPos chestPos, int slot) {
      if (owner != null && chestPos != null) {
         slotClaims.put(slotKey(chestPos, slot), new sg.EventLootCoordination.SlotClaim(owner, nowMillis() + SLOT_CLAIM_TTL));
      }
   }

   public static void recordUpcomingEvent(String kind, long startsAt, int anarchy) {
      upcomingEvents.put(
         anarchy + ":" + kind,
         new sg.EventLootCoordination.Soon(kind, startsAt, anarchy)
      );
   }

   public static void extendSharedPause(long until) {
      if (until > sharedPauseUntil) {
         sharedPauseUntil = until;
      }
   }

   private static String workerName(Object worker) {
      if (worker instanceof BotSession session) {
         String sessionName = session.getNickname();
         if (sessionName != null && !sessionName.isEmpty()) {
            return sessionName;
         }
      }

      if (worker instanceof String stringName) {
         return stringName;
      } else {
         LocalPlayer player = Minecraft.getInstance().player;
         return player != null ? player.getGameProfile().getName() : String.valueOf(worker);
      }
   }

   public static void removeWorker(Object worker) {
      if (worker != null) {
         Object workerName = workerName(worker);
         workerHeartbeats.remove(workerName);
         scanningWorkers.remove(workerName);
         finishedWorkers.remove(workerName);
      }
   }

   public static void removeUpcomingEvent(int anarchy, String kind) {
      upcomingEvents.remove(anarchy + ":" + kind);
   }

   public static void markChestLooted(BlockPos chestPos) {
      if (chestPos != null) {
         lootedChests.put(chestPos.immutable(), nowMillis() + LOOTED_CHEST_TTL);
      }
   }

   public static boolean isChestLooted(BlockPos chestPos) {
      Long until = lootedChests.get(chestPos);
      if (until == null) {
         return false;
      } else if (until < nowMillis()) {
         lootedChests.remove(chestPos);
         return false;
      } else {
         return true;
      }
   }

   public static void claimChest(Object owner, BlockPos chestPos) {
      if (owner != null && chestPos != null) {
         chestClaims.put(owner, new sg.EventLootCoordination.ChestClaim(chestPos.immutable(), nowMillis() + CHEST_CLAIM_TTL));
      }
   }

   public static boolean isAnarchyBlocked(int anarchy) {
      Long until = blockedAnarchies.get(anarchy);
      if (until == null) {
         return false;
      } else if (until < nowMillis()) {
         blockedAnarchies.remove(anarchy);
         return false;
      } else {
         return true;
      }
   }

   public static void resetAnarchyFailures(int anarchy) {
      if (anarchy > 0) {
         anarchyFailureCounts.remove(anarchy);
      }
   }

   public static void removeFoundEvent(int anarchy, String kind) {
      foundEvents.remove(anarchy + ":" + kind);
   }

   private EventLootCoordination() {
   }

   public static boolean tryAcquireScan(long intervalMillis) {
      synchronized (scanLock) {
         long now = nowMillis();
         if (now < nextScanAt) {
            return false;
         }

         nextScanAt = now + intervalMillis;
         return true;
      }
   }

   public static long scanDelayMillis() {
      synchronized (scanLock) {
         return Math.max(0L, nextScanAt - nowMillis());
      }
   }

   public static void setWorkerFinished(Object worker, boolean finished) {
      if (worker != null) {
         finishedWorkers.put(workerName(worker), finished);
      }
   }

   public static int[] workerPartition(Object worker) {
      long now = nowMillis();
      List<String> workerNames = new ArrayList<>();

      for (Entry<Object, Long> heartbeatEntry : workerHeartbeats.entrySet()) {
         if (heartbeatEntry.getValue() < now) {
            workerHeartbeats.remove(heartbeatEntry.getKey());
         } else {
            workerNames.add(workerName(heartbeatEntry.getKey()));
         }
      }

      if (workerNames.isEmpty()) {
         return new int[]{0, 1};
      }

      Collections.sort(workerNames);
      int workerIndex = workerNames.indexOf(workerName(worker));
      return workerIndex < 0 ? new int[]{0, 1} : new int[]{workerIndex, workerNames.size()};
   }

   public static int otherAnarchyClaims(int anarchy, Object excludedOwner) {
      long now = nowMillis();
      int claimCount = 0;

      for (Entry<Object, sg.EventLootCoordination.Claim> claimEntry : anarchyClaims.entrySet()) {
         if (claimEntry.getKey() != excludedOwner) {
            sg.EventLootCoordination.Claim claim = claimEntry.getValue();
            if (claim.until() < now) {
               anarchyClaims.remove(claimEntry.getKey());
            } else if (claim.anarchy() == anarchy) {
               claimCount++;
            }
         }
      }

      return claimCount;
   }

   public static void heartbeat(Object worker) {
      if (worker != null) {
         workerHeartbeats.put(workerName(worker), nowMillis() + WORKER_HEARTBEAT_TTL);
      }
   }

   public static void recordFoundEvent(
      String kind,
      double x,
      double y,
      double z,
      long openAt,
      int anarchy,
      int loot
   ) {
      String eventKey = anarchy + ":" + kind;
      sg.EventLootCoordination.Found previousEvent = foundEvents.get(eventKey);
      if (loot <= 0 && previousEvent != null && previousEvent.loot() > 0) {
         loot = previousEvent.loot();
      }

      foundEvents.put(
         eventKey,
         new sg.EventLootCoordination.Found(
            kind,
            x,
            y,
            z,
            openAt,
            anarchy,
            loot
         )
      );
   }

   public static List<sg.EventLootCoordination.Found> foundEvents() {
      long now = nowMillis();
      List<sg.EventLootCoordination.Found> events = new ArrayList<>();

      for (Entry<String, sg.EventLootCoordination.Found> eventEntry : foundEvents.entrySet()) {
         if (eventEntry.getValue().openAt() <= now) {
            foundEvents.remove(eventEntry.getKey());
         } else {
            events.add(eventEntry.getValue());
         }
      }

      return events;
   }

   public static void releaseChest(Object owner) {
      if (owner != null) {
         chestClaims.remove(owner);
      }
   }

   public static void releaseSlots(Object owner) {
      long now = nowMillis();
      slotClaims.entrySet()
         .removeIf(
            slotClaimEntry -> slotClaimEntry.getValue().until() < now
               || slotClaimEntry.getValue().owner() == owner
         );
   }

   private static long nowMillis() {
      return System.nanoTime() / NANOS_PER_MILLISECOND;
   }

   public static void setWorkerScanning(Object worker, boolean scanning) {
      if (worker != null) {
         scanningWorkers.put(workerName(worker), scanning);
      }
   }

   public static long getOrSetSharedPause(long until) {
      long existingPauseUntil = sharedPauseUntil();
      if (existingPauseUntil > 0L) {
         return existingPauseUntil;
      }

      sharedPauseUntil = until;
      return until;
   }

   private static String slotKey(BlockPos chestPos, int slot) {
      return chestPos.asLong() + ":" + slot;
   }

   public static int otherChestClaims(BlockPos chestPos, Object excludedOwner) {
      long now = nowMillis();
      int claimCount = 0;

      for (Entry<Object, sg.EventLootCoordination.ChestClaim> claimEntry : chestClaims.entrySet()) {
         if (claimEntry.getKey() != excludedOwner) {
            sg.EventLootCoordination.ChestClaim claim = claimEntry.getValue();
            if (claim.until() < now) {
               chestClaims.remove(claimEntry.getKey());
            } else if (claim.pos().equals(chestPos)) {
               claimCount++;
            }
         }
      }

      return claimCount;
   }

   public static void recordAnarchyFailure(int anarchy) {
      if (anarchy > 0) {
         int failureCount = anarchyFailureCounts.merge(anarchy, 1, Integer::sum);
         long backoffMillis = Math.min(MAX_ANARCHY_BACKOFF, BASE_ANARCHY_BACKOFF << Math.min(4, failureCount - 1));
         blockedAnarchies.put(anarchy, nowMillis() + backoffMillis);
      }
   }

   public static boolean slotClaimedByOther(BlockPos chestPos, int slot, Object excludedOwner) {
      if (chestPos == null) {
         return false;
      } else {
         String key = slotKey(chestPos, slot);
         sg.EventLootCoordination.SlotClaim claim = slotClaims.get(key);
         if (claim == null) {
            return false;
         } else if (claim.until() < nowMillis()) {
            slotClaims.remove(key);
            return false;
         } else {
            return claim.owner() != excludedOwner;
         }
      }
   }

   private record ChestClaim(BlockPos pos, long until) {
   }

   private record Claim(int anarchy, long until) {
   }

   public record Found(String kind, double x, double y, double z, long openAt, int anarchy, int loot) {
   }

   private record SlotClaim(Object owner, long until) {
   }

   public record Soon(String kind, long startsAt, int anarchy) {
   }
}
