package net.minecraft.world.level;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;

public class LocalMobCapCalculator {
   private final Long2ObjectMap<List<ServerPlayer>> playersNearChunk = new Long2ObjectOpenHashMap<>();
   private final Map<ServerPlayer, LocalMobCapCalculator.MobCounts> playerMobCounts = Maps.newHashMap();
   private final ChunkMap chunkMap;

   public LocalMobCapCalculator(ChunkMap arg0_m3ce722787b5d257b) {
      this.chunkMap = arg0_m3ce722787b5d257b;
   }

   public void addMob(ChunkPos arg0_m6a08da22c74f9e39, MobCategory arg1_m6a08da22c74f9e39) {
      for (ServerPlayer local4_2_m6a08da22c74f9e39 : this.getPlayersNear(arg0_m6a08da22c74f9e39)) {
         this.playerMobCounts
            .computeIfAbsent(local4_2_m6a08da22c74f9e39, arg0_m59baa8b04296ec5f -> new LocalMobCapCalculator.MobCounts())
            .add(arg1_m6a08da22c74f9e39);
      }
   }

   private List<ServerPlayer> getPlayersNear(ChunkPos arg0_maacce103c5a04a1c) {
      return this.playersNearChunk
         .computeIfAbsent(arg0_maacce103c5a04a1c.toLong(), arg1_m2ac73dc7b215ccc7 -> this.chunkMap.getPlayersCloseForSpawning(arg0_maacce103c5a04a1c));
   }

   public boolean canSpawn(MobCategory arg0_mb29f95688042fe1b, ChunkPos arg1_mb29f95688042fe1b) {
      for (ServerPlayer local4_2_mb29f95688042fe1b : this.getPlayersNear(arg1_mb29f95688042fe1b)) {
         LocalMobCapCalculator.MobCounts local5_3_mb29f95688042fe1b = this.playerMobCounts.get(local4_2_mb29f95688042fe1b);
         if (local5_3_mb29f95688042fe1b == null || local5_3_mb29f95688042fe1b.canSpawn(arg0_mb29f95688042fe1b)) {
            return true;
         }
      }

      return false;
   }

   static class MobCounts {
      private final Object2IntMap<MobCategory> counts = new Object2IntOpenHashMap<>(MobCategory.values().length);

      public boolean canSpawn(MobCategory var1) {
         return this.counts.getOrDefault(var1, 0) < var1.getMaxInstancesPerChunk();
      }

      public void add(MobCategory var1) {
         this.counts.computeInt(var1, (var0, var1x) -> var1x == null ? 1 : var1x + 1);
      }
   }
}
