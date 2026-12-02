package net.minecraft.client.color.block;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Arrays;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockTintCache {
   private static final int MAX_CACHE_ENTRIES = 256;
   private final ThreadLocal<BlockTintCache.LatestCacheInfo> latestChunkOnThread = ThreadLocal.withInitial(BlockTintCache.LatestCacheInfo::new);
   private final Long2ObjectLinkedOpenHashMap<BlockTintCache.CacheData> cache = new Long2ObjectLinkedOpenHashMap<>(256, 0.25F);
   private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
   private final ToIntFunction<BlockPos> source;

   public BlockTintCache(ToIntFunction<BlockPos> arg0_mb71a2bfa31ed159b) {
      this.source = arg0_mb71a2bfa31ed159b;
   }

   public void invalidateAll() {
      try {
         this.lock.writeLock().lock();
         this.cache.values().forEach(BlockTintCache.CacheData::invalidate);
         this.cache.clear();
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   private BlockTintCache.CacheData findOrCreateChunkCache(int arg0_m9faa4247bfa56b32, int arg1_m9faa4247bfa56b32) {
      long local3_1_m9faa4247bfa56b32 = ChunkPos.asLong(arg0_m9faa4247bfa56b32, arg1_m9faa4247bfa56b32);
      this.lock.readLock().lock();

      try {
         BlockTintCache.CacheData local5_3_m9faa4247bfa56b32 = this.cache.get(local3_1_m9faa4247bfa56b32);
         if (local5_3_m9faa4247bfa56b32 != null) {
            return local5_3_m9faa4247bfa56b32;
         }
      } finally {
         this.lock.readLock().unlock();
      }

      this.lock.writeLock().lock();

      BlockTintCache.CacheData local5_16_m9faa4247bfa56b32;
      try {
         BlockTintCache.CacheData local6_10_m9faa4247bfa56b32 = this.cache.get(local3_1_m9faa4247bfa56b32);
         if (local6_10_m9faa4247bfa56b32 == null) {
            local5_16_m9faa4247bfa56b32 = new BlockTintCache.CacheData();
            if (this.cache.size() >= 256) {
               BlockTintCache.CacheData local7_12_m9faa4247bfa56b32 = this.cache.removeFirst();
               if (local7_12_m9faa4247bfa56b32 != null) {
                  local7_12_m9faa4247bfa56b32.invalidate();
               }
            }

            this.cache.put(local3_1_m9faa4247bfa56b32, local5_16_m9faa4247bfa56b32);
            return local5_16_m9faa4247bfa56b32;
         }

         local5_16_m9faa4247bfa56b32 = local6_10_m9faa4247bfa56b32;
      } finally {
         this.lock.writeLock().unlock();
      }

      return local5_16_m9faa4247bfa56b32;
   }

   public int getColor(BlockPos arg0_m2e3612bed3b9c622) {
      int local2_1_m2e3612bed3b9c622 = SectionPos.blockToSectionCoord(arg0_m2e3612bed3b9c622.getX());
      int local3_2_m2e3612bed3b9c622 = SectionPos.blockToSectionCoord(arg0_m2e3612bed3b9c622.getZ());
      BlockTintCache.LatestCacheInfo local4_3_m2e3612bed3b9c622 = this.latestChunkOnThread.get();
      if (local4_3_m2e3612bed3b9c622.x != local2_1_m2e3612bed3b9c622
         || local4_3_m2e3612bed3b9c622.z != local3_2_m2e3612bed3b9c622
         || local4_3_m2e3612bed3b9c622.cache == null
         || local4_3_m2e3612bed3b9c622.cache.isInvalidated()) {
         local4_3_m2e3612bed3b9c622.x = local2_1_m2e3612bed3b9c622;
         local4_3_m2e3612bed3b9c622.z = local3_2_m2e3612bed3b9c622;
         local4_3_m2e3612bed3b9c622.cache = this.findOrCreateChunkCache(local2_1_m2e3612bed3b9c622, local3_2_m2e3612bed3b9c622);
      }

      int[] local5_6_m2e3612bed3b9c622 = local4_3_m2e3612bed3b9c622.cache.getLayer(arg0_m2e3612bed3b9c622.getY());
      int local6_7_m2e3612bed3b9c622 = arg0_m2e3612bed3b9c622.getX() & 15;
      int local7_8_m2e3612bed3b9c622 = arg0_m2e3612bed3b9c622.getZ() & 15;
      int local8_9_m2e3612bed3b9c622 = local7_8_m2e3612bed3b9c622 << 4 | local6_7_m2e3612bed3b9c622;
      int local9_10_m2e3612bed3b9c622 = local5_6_m2e3612bed3b9c622[local8_9_m2e3612bed3b9c622];
      if (local9_10_m2e3612bed3b9c622 != -1) {
         return local9_10_m2e3612bed3b9c622;
      }

      int local10_12_m2e3612bed3b9c622 = this.source.applyAsInt(arg0_m2e3612bed3b9c622);
      local5_6_m2e3612bed3b9c622[local8_9_m2e3612bed3b9c622] = local10_12_m2e3612bed3b9c622;
      return local10_12_m2e3612bed3b9c622;
   }

   public void invalidateForChunk(int arg0_mf6ec519f318555fe, int arg1_mf6ec519f318555fe) {
      try {
         this.lock.writeLock().lock();

         for (int local3_1_mf6ec519f318555fe = -1; local3_1_mf6ec519f318555fe <= 1; local3_1_mf6ec519f318555fe++) {
            for (int local4_2_mf6ec519f318555fe = -1; local4_2_mf6ec519f318555fe <= 1; local4_2_mf6ec519f318555fe++) {
               long local5_3_mf6ec519f318555fe = ChunkPos.asLong(
                  arg0_mf6ec519f318555fe + local3_1_mf6ec519f318555fe, arg1_mf6ec519f318555fe + local4_2_mf6ec519f318555fe
               );
               BlockTintCache.CacheData local7_4_mf6ec519f318555fe = this.cache.remove(local5_3_mf6ec519f318555fe);
               if (local7_4_mf6ec519f318555fe != null) {
                  local7_4_mf6ec519f318555fe.invalidate();
               }
            }
         }
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class CacheData {
      private final Int2ObjectArrayMap<int[]> cache = new Int2ObjectArrayMap<>(16);
      private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
      private static final int BLOCKS_PER_LAYER = Mth.square(16);
      private volatile boolean invalidated;

      public boolean isInvalidated() {
         return this.invalidated;
      }

      public void invalidate() {
         this.invalidated = true;
      }

      public int[] getLayer(int arg0_mfc52ca6aa412749e) {
         this.lock.readLock().lock();

         try {
            int[] local2_2_mfc52ca6aa412749e = this.cache.get(arg0_mfc52ca6aa412749e);
            if (local2_2_mfc52ca6aa412749e != null) {
               return local2_2_mfc52ca6aa412749e;
            }
         } finally {
            this.lock.readLock().unlock();
         }

         this.lock.writeLock().lock();

         int[] local2_9_mfc52ca6aa412749e;
         try {
            local2_9_mfc52ca6aa412749e = this.cache.computeIfAbsent(arg0_mfc52ca6aa412749e, arg0_m1ad5326e0a02b41b -> this.allocateLayer());
         } finally {
            this.lock.writeLock().unlock();
         }

         return local2_9_mfc52ca6aa412749e;
      }

      private int[] allocateLayer() {
         int[] local1_1_mbc55cac4d815d5d4 = new int[BLOCKS_PER_LAYER];
         Arrays.fill(local1_1_mbc55cac4d815d5d4, -1);
         return local1_1_mbc55cac4d815d5d4;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class LatestCacheInfo {
      public int x = Integer.MIN_VALUE;
      public int z = Integer.MIN_VALUE;
      @Nullable
      BlockTintCache.CacheData cache;

      private LatestCacheInfo() {
      }
   }
}
