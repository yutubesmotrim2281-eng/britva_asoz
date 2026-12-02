package sg;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class PlayerCombatStats {
   private static final long KILL_ATTRIBUTION_WINDOW_MS = 6000L;
   private static final long TARGET_LIFETIME_MS = 90000L;
   private static final Map<Integer, sg.PlayerCombatStats.TargetStats> targets = new HashMap<>();
   private static UUID sessionPlayerId;
   private static Object sessionLevel;
   private static int totalKills;
   private static int killStreak;
   private static final long POP_RESET_WINDOW_MS = 90000L;
   private static final long KILL_CONFIRMATION_WINDOW_MS = 6000L;
   private static final long POP_DISPLAY_WINDOW_MS = 90000L;
   private static final long UNKNOWN_DEATH_TIME = -1L;
   private static final long STALE_TARGET_WINDOW_MS = 90000L;

   public static void recordTotemPop(Entity entity) {
      updateSession();
      sg.PlayerCombatStats.TargetStats stats = target(entity);
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - stats.lastTotemPopMillis > POP_RESET_WINDOW_MS) {
         stats.totemPops = 0;
      }

      stats.totemPops++;
      stats.lastTotemPopMillis = nowMillis;
   }

   public static boolean isAttributedKill(Entity entity) {
      sg.PlayerCombatStats.TargetStats stats = targets.get(entity.getId());
      return stats != null && stats.attributedKill;
   }

   private PlayerCombatStats() {
   }

   private static void updateSession() {
      Minecraft minecraft = Minecraft.getInstance();
      UUID playerId = minecraft.player == null ? null : minecraft.player.getUUID();
      if (playerId == null || !playerId.equals(sessionPlayerId) || minecraft.level != sessionLevel) {
         targets.clear();
         if (playerId == null || !playerId.equals(sessionPlayerId)) {
            totalKills = 0;
            killStreak = 0;
         }

         sessionPlayerId = playerId;
         sessionLevel = minecraft.level;
      }
   }

   public static int getTotemPops(Entity entity) {
      updateSession();
      sg.PlayerCombatStats.TargetStats stats = targets.get(entity.getId());
      return stats != null && System.currentTimeMillis() - stats.lastTotemPopMillis <= POP_DISPLAY_WINDOW_MS ? stats.totemPops : 0;
   }

   private static void pruneTargets(long nowMillis) {
      Iterator<sg.PlayerCombatStats.TargetStats> iterator = targets.values().iterator();

      while (iterator.hasNext()) {
         sg.PlayerCombatStats.TargetStats stats = iterator.next();
         long lastActivityMillis = Math.max(stats.lastLocalDamageMillis, Math.max(stats.lastTotemPopMillis, stats.deathMillis));
         if (nowMillis - lastActivityMillis > STALE_TARGET_WINDOW_MS) {
            iterator.remove();
         }
      }
   }

   public static int getKillStreak() {
      updateSession();
      return killStreak;
   }

   public static void recordDeath(Entity entity) {
      updateSession();
      Minecraft minecraft = Minecraft.getInstance();
      long nowMillis = System.currentTimeMillis();
      if (entity == minecraft.player) {
         killStreak = 0;
      } else {
         sg.PlayerCombatStats.TargetStats stats = target(entity);
         if (stats.deathMillis == 0L) {
            stats.deathMillis = nowMillis;
            if (nowMillis - stats.lastLocalDamageMillis <= KILL_CONFIRMATION_WINDOW_MS) {
               stats.attributedKill = true;
               totalKills++;
               killStreak++;
            }

            pruneTargets(nowMillis);
         }
      }
   }

   private static sg.PlayerCombatStats.TargetStats target(Entity entity) {
      return targets.computeIfAbsent(entity.getId(), entityId -> new sg.PlayerCombatStats.TargetStats());
   }

   public static long millisSinceDeath(Entity entity) {
      updateSession();
      sg.PlayerCombatStats.TargetStats stats = targets.get(entity.getId());
      return stats != null && stats.deathMillis != 0L ? System.currentTimeMillis() - stats.deathMillis : UNKNOWN_DEATH_TIME;
   }

   public static int getTotalKills() {
      updateSession();
      return totalKills;
   }

   public static void recordDamage(Entity entity, int sourceEntityId) {
      updateSession();
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null
         && entity != minecraft.player
         && sourceEntityId == minecraft.player.getId()) {
         target(entity).lastLocalDamageMillis = System.currentTimeMillis();
      }
   }

   private static final class TargetStats {
      long lastLocalDamageMillis;
      long lastTotemPopMillis;
      long deathMillis;
      int totemPops;
      boolean attributedKill;
      private static final long INITIAL_DAMAGE_TIME = -4611686018427387904L;
      private static final long INITIAL_POP_TIME = -4611686018427387904L;

      private TargetStats() {
         this.lastLocalDamageMillis = INITIAL_DAMAGE_TIME;
         this.lastTotemPopMillis = INITIAL_POP_TIME;
      }
   }
}
