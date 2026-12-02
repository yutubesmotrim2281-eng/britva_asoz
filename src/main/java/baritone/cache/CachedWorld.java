package baritone.cache;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.cache.ICachedWorld;
import baritone.api.cache.IWorldData;
import baritone.api.utils.Helper;
import com.google.common.cache.CacheBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;

public final class CachedWorld implements ICachedWorld, Helper {
   private static final int REGION_MAX = 58594;
   private final ConcurrentHashMap<Long, CachedRegion> cachedRegions = new ConcurrentHashMap<>();
   private final String directory;
   private final LinkedBlockingQueue<ChunkPos> toPackQueue = new LinkedBlockingQueue<>();
   private final Map<ChunkPos, LevelChunk> toPackMap = CacheBuilder.newBuilder().softValues().<ChunkPos, LevelChunk>build().asMap();
   private final DimensionType dimension;
   private final Set<Long> loadingRegions = ConcurrentHashMap.newKeySet();

   private CachedRegion getOrCreateRegion(int arg0_m6a29d24bb0f61fae, int arg1_m6a29d24bb0f61fae) {
      long local3_1_m6a29d24bb0f61fae = this.getRegionID(arg0_m6a29d24bb0f61fae, arg1_m6a29d24bb0f61fae);
      CachedRegion local5_2_m6a29d24bb0f61fae = this.cachedRegions.get(local3_1_m6a29d24bb0f61fae);
      if (local5_2_m6a29d24bb0f61fae != null) {
         return local5_2_m6a29d24bb0f61fae;
      }

      CachedRegion local6_4_m6a29d24bb0f61fae = new CachedRegion(arg0_m6a29d24bb0f61fae, arg1_m6a29d24bb0f61fae, this.dimension);
      local6_4_m6a29d24bb0f61fae.load(this.directory);
      CachedRegion local7_5_m6a29d24bb0f61fae = this.cachedRegions.putIfAbsent(local3_1_m6a29d24bb0f61fae, local6_4_m6a29d24bb0f61fae);
      return local7_5_m6a29d24bb0f61fae != null ? local7_5_m6a29d24bb0f61fae : local6_4_m6a29d24bb0f61fae;
   }

   public final CachedRegion getRegion(int arg0_m212c85ede60a5d2f, int arg1_m212c85ede60a5d2f) {
      return this.cachedRegions.get(this.getRegionID(arg0_m212c85ede60a5d2f, arg1_m212c85ede60a5d2f));
   }

   private void prune() {
      if (Baritone.settings().pruneRegionsFromRAM.value) {
         BlockPos local1_2_m799a81115dafd923 = this.guessPosition();

         for (CachedRegion local3_4_m799a81115dafd923 : this.allRegions()) {
            if (local3_4_m799a81115dafd923 != null) {
               int local4_6_m799a81115dafd923 = (local3_4_m799a81115dafd923.getX() << 9) + 256 - local1_2_m799a81115dafd923.getX();
               int local5_7_m799a81115dafd923 = (local3_4_m799a81115dafd923.getZ() << 9) + 256 - local1_2_m799a81115dafd923.getZ();
               double local6_8_m799a81115dafd923 = Math.sqrt(
                  local4_6_m799a81115dafd923 * local4_6_m799a81115dafd923 + local5_7_m799a81115dafd923 * local5_7_m799a81115dafd923
               );
               if (local6_8_m799a81115dafd923 > 1024.0) {
                  this.logDebug("Deleting cached region from ram");
                  this.cachedRegions.remove(this.getRegionID(local3_4_m799a81115dafd923.getX(), local3_4_m799a81115dafd923.getZ()));
               }
            }
         }
      }
   }

   public final boolean regionLoaded(int arg0_m0b465a6a72566a10, int arg1_m0b465a6a72566a10) {
      return this.getRegion(arg0_m0b465a6a72566a10 >> 9, arg1_m0b465a6a72566a10 >> 9) != null;
   }

   public void tryLoadFromDisk(int arg0_m87dd6b51080a6d2b, int arg1_m87dd6b51080a6d2b) {
      this.getOrCreateRegion(arg0_m87dd6b51080a6d2b, arg1_m87dd6b51080a6d2b);
   }

   private boolean isRegionInWorld(int arg0_m1d8be01bb2229df4, int arg1_m1d8be01bb2229df4) {
      return arg0_m1d8be01bb2229df4 <= 58594 && arg0_m1d8be01bb2229df4 >= -58594 && arg1_m1d8be01bb2229df4 <= 58594 && arg1_m1d8be01bb2229df4 >= -58594;
   }

   public final ArrayList<BlockPos> getLocationsOfLoaded(
      String arg0_md65df1f51e5033d4, int arg1_md65df1f51e5033d4, int arg2_md65df1f51e5033d4, int arg3_md65df1f51e5033d4, int arg4_md65df1f51e5033d4
   ) {
      ArrayList<BlockPos> local6_1_md65df1f51e5033d4 = new ArrayList<>();
      int local7_2_md65df1f51e5033d4 = arg2_md65df1f51e5033d4 >> 9;
      int local8_3_md65df1f51e5033d4 = arg3_md65df1f51e5033d4 >> 9;

      for (int local9_4_md65df1f51e5033d4 = 0; local9_4_md65df1f51e5033d4 <= arg4_md65df1f51e5033d4; local9_4_md65df1f51e5033d4++) {
         for (int local10_5_md65df1f51e5033d4 = -local9_4_md65df1f51e5033d4;
            local10_5_md65df1f51e5033d4 <= local9_4_md65df1f51e5033d4;
            local10_5_md65df1f51e5033d4++
         ) {
            for (int local11_6_md65df1f51e5033d4 = -local9_4_md65df1f51e5033d4;
               local11_6_md65df1f51e5033d4 <= local9_4_md65df1f51e5033d4;
               local11_6_md65df1f51e5033d4++
            ) {
               if (local10_5_md65df1f51e5033d4 * local10_5_md65df1f51e5033d4 + local11_6_md65df1f51e5033d4 * local11_6_md65df1f51e5033d4
                  == local9_4_md65df1f51e5033d4) {
                  int local12_8_md65df1f51e5033d4 = local10_5_md65df1f51e5033d4 + local7_2_md65df1f51e5033d4;
                  int local13_9_md65df1f51e5033d4 = local11_6_md65df1f51e5033d4 + local8_3_md65df1f51e5033d4;
                  CachedRegion local14_10_md65df1f51e5033d4 = this.getRegion(local12_8_md65df1f51e5033d4, local13_9_md65df1f51e5033d4);
                  if (local14_10_md65df1f51e5033d4 != null) {
                     local6_1_md65df1f51e5033d4.addAll(local14_10_md65df1f51e5033d4.getLocationsOf(arg0_md65df1f51e5033d4));
                  } else {
                     long local15_12_md65df1f51e5033d4 = this.getRegionID(local12_8_md65df1f51e5033d4, local13_9_md65df1f51e5033d4);
                     if (local15_12_md65df1f51e5033d4 >= 0L && this.loadingRegions.add(local15_12_md65df1f51e5033d4)) {
                        Baritone.getExecutor().execute(() -> {
                           try {
                              this.getOrCreateRegion(local12_8_md65df1f51e5033d4, local13_9_md65df1f51e5033d4);
                           } finally {
                              this.loadingRegions.remove(local15_12_md65df1f51e5033d4);
                           }
                        });
                     }
                  }
               }
            }
         }

         if (local6_1_md65df1f51e5033d4.size() >= arg1_md65df1f51e5033d4) {
            return local6_1_md65df1f51e5033d4;
         }
      }

      return local6_1_md65df1f51e5033d4;
   }

   @Override
   public final ArrayList<BlockPos> getLocationsOf(
      String arg0_m2104aac64dca7922, int arg1_m2104aac64dca7922, int arg2_m2104aac64dca7922, int arg3_m2104aac64dca7922, int arg4_m2104aac64dca7922
   ) {
      ArrayList<BlockPos> local6_1_m2104aac64dca7922 = new ArrayList<>();
      int local7_2_m2104aac64dca7922 = arg2_m2104aac64dca7922 >> 9;
      int local8_3_m2104aac64dca7922 = arg3_m2104aac64dca7922 >> 9;

      for (int local9_4_m2104aac64dca7922 = 0; local9_4_m2104aac64dca7922 <= arg4_m2104aac64dca7922; local9_4_m2104aac64dca7922++) {
         for (int local10_5_m2104aac64dca7922 = -local9_4_m2104aac64dca7922;
            local10_5_m2104aac64dca7922 <= local9_4_m2104aac64dca7922;
            local10_5_m2104aac64dca7922++
         ) {
            for (int local11_6_m2104aac64dca7922 = -local9_4_m2104aac64dca7922;
               local11_6_m2104aac64dca7922 <= local9_4_m2104aac64dca7922;
               local11_6_m2104aac64dca7922++
            ) {
               int local12_7_m2104aac64dca7922 = local10_5_m2104aac64dca7922 * local10_5_m2104aac64dca7922
                  + local11_6_m2104aac64dca7922 * local11_6_m2104aac64dca7922;
               if (local12_7_m2104aac64dca7922 == local9_4_m2104aac64dca7922) {
                  int local13_9_m2104aac64dca7922 = local10_5_m2104aac64dca7922 + local7_2_m2104aac64dca7922;
                  int local14_10_m2104aac64dca7922 = local11_6_m2104aac64dca7922 + local8_3_m2104aac64dca7922;
                  CachedRegion local15_11_m2104aac64dca7922 = this.getOrCreateRegion(local13_9_m2104aac64dca7922, local14_10_m2104aac64dca7922);
                  if (local15_11_m2104aac64dca7922 != null) {
                     local6_1_m2104aac64dca7922.addAll(local15_11_m2104aac64dca7922.getLocationsOf(arg0_m2104aac64dca7922));
                  }
               }
            }
         }

         if (local6_1_m2104aac64dca7922.size() >= arg1_m2104aac64dca7922) {
            return local6_1_m2104aac64dca7922;
         }
      }

      return local6_1_m2104aac64dca7922;
   }

   @Override
   public final boolean isCached(int arg0_m6cfa16dd0b684087, int arg1_m6cfa16dd0b684087) {
      CachedRegion local3_1_m6cfa16dd0b684087 = this.getRegion(arg0_m6cfa16dd0b684087 >> 9, arg1_m6cfa16dd0b684087 >> 9);
      return local3_1_m6cfa16dd0b684087 == null ? false : local3_1_m6cfa16dd0b684087.isCached(arg0_m6cfa16dd0b684087 & 511, arg1_m6cfa16dd0b684087 & 511);
   }

   @Override
   public final void save() {
      if (!Baritone.settings().chunkCaching.value) {
         System.out.println("Not saving to disk; chunk caching is disabled.");
         this.allRegions().forEach(arg0_m386b3b39811f84fd -> {
            if (arg0_m386b3b39811f84fd != null) {
               arg0_m386b3b39811f84fd.removeExpired();
            }
         });
         this.prune();
      } else {
         long local1_2_mc27b75a976cf8512 = System.nanoTime() / 1000000L;
         this.allRegions().parallelStream().forEach(arg0_m8810549fdd45d772 -> {
            if (arg0_m8810549fdd45d772 != null) {
               arg0_m8810549fdd45d772.save(this.directory);
            }
         });
         long local3_3_mc27b75a976cf8512 = System.nanoTime() / 1000000L;
         System.out.println("World save took " + (local3_3_mc27b75a976cf8512 - local1_2_mc27b75a976cf8512) + "ms");
         this.prune();
      }
   }

   private BlockPos guessPosition() {
      for (IBaritone local2_2_mfd88de038cdb1204 : BaritoneAPI.getProvider().getAllBaritones()) {
         IWorldData local3_3_mfd88de038cdb1204 = local2_2_mfd88de038cdb1204.getWorldProvider().getCurrentWorld();
         if (local3_3_mfd88de038cdb1204 != null
            && local3_3_mfd88de038cdb1204.getCachedWorld() == this
            && local2_2_mfd88de038cdb1204.getPlayerContext().player() != null) {
            return local2_2_mfd88de038cdb1204.getPlayerContext().playerFeet();
         }
      }

      CachedChunk local1_6_mfd88de038cdb1204 = null;

      for (CachedRegion local3_8_mfd88de038cdb1204 : this.allRegions()) {
         if (local3_8_mfd88de038cdb1204 != null) {
            CachedChunk local4_10_mfd88de038cdb1204 = local3_8_mfd88de038cdb1204.mostRecentlyModified();
            if (local4_10_mfd88de038cdb1204 != null
               && (local1_6_mfd88de038cdb1204 == null || local1_6_mfd88de038cdb1204.cacheTimestamp < local4_10_mfd88de038cdb1204.cacheTimestamp)) {
               local1_6_mfd88de038cdb1204 = local4_10_mfd88de038cdb1204;
            }
         }
      }

      return local1_6_mfd88de038cdb1204 == null
         ? new BlockPos(0, 0, 0)
         : new BlockPos((local1_6_mfd88de038cdb1204.x << 4) + 8, 0, (local1_6_mfd88de038cdb1204.z << 4) + 8);
   }

   CachedWorld(Path arg0_ma99b66e300c2af18, DimensionType arg1_ma99b66e300c2af18) {
      if (!Files.exists(arg0_ma99b66e300c2af18)) {
         try {
            Files.createDirectories(arg0_ma99b66e300c2af18);
         } catch (IOException var4) {
         }
      }

      this.directory = arg0_ma99b66e300c2af18.toString();
      this.dimension = arg1_ma99b66e300c2af18;
      System.out.println("Cached world directory: " + arg0_ma99b66e300c2af18);
      Baritone.getExecutor().execute(new CachedWorld.PackerThread());
      Baritone.getExecutor().execute(() -> {
         try {
            Thread.sleep(30000L);

            while (true) {
               this.save();
               Thread.sleep(600000L);
            }
         } catch (InterruptedException local1_3_m9abe6279437bd0f9) {
            local1_3_m9abe6279437bd0f9.printStackTrace();
         }
      });
   }

   @Override
   public final void queueForPacking(LevelChunk arg0_m2fded782706ac18e) {
      if (this.toPackMap.put(arg0_m2fded782706ac18e.getPos(), arg0_m2fded782706ac18e) == null) {
         this.toPackQueue.add(arg0_m2fded782706ac18e.getPos());
      }
   }

   @Override
   public final void reloadAllFromDisk() {
      long local1_1_ma7e5b7d6ed069ac2 = System.nanoTime() / 1000000L;
      this.allRegions().forEach(arg0_mfad13d1f934d8c06 -> {
         if (arg0_mfad13d1f934d8c06 != null) {
            arg0_mfad13d1f934d8c06.load(this.directory);
         }
      });
      long local3_2_ma7e5b7d6ed069ac2 = System.nanoTime() / 1000000L;
      System.out.println("World load took " + (local3_2_ma7e5b7d6ed069ac2 - local1_1_ma7e5b7d6ed069ac2) + "ms");
   }

   private void updateCachedChunk(CachedChunk arg0_mb60b894f754b7a60) {
      CachedRegion local2_1_mb60b894f754b7a60 = this.getOrCreateRegion(arg0_mb60b894f754b7a60.x >> 5, arg0_mb60b894f754b7a60.z >> 5);
      local2_1_mb60b894f754b7a60.updateCachedChunk(arg0_mb60b894f754b7a60.x & 31, arg0_mb60b894f754b7a60.z & 31, arg0_mb60b894f754b7a60);
   }

   private long getRegionID(int arg0_m696d427eccb8626f, int arg1_m696d427eccb8626f) {
      return !this.isRegionInWorld(arg0_m696d427eccb8626f, arg1_m696d427eccb8626f)
         ? 0L
         : arg0_m696d427eccb8626f & 4294967295L | (arg1_m696d427eccb8626f & 4294967295L) << 32;
   }

   private List<CachedRegion> allRegions() {
      return new ArrayList<>(this.cachedRegions.values());
   }

   private class PackerThread implements Runnable {
      @Override
      public void run() {
         while (true) {
            try {
               ChunkPos local1_1_mb70a8dffee0e821e = CachedWorld.this.toPackQueue.take();
               LevelChunk local2_2_mb70a8dffee0e821e = CachedWorld.this.toPackMap.remove(local1_1_mb70a8dffee0e821e);
               if (CachedWorld.this.toPackQueue.size() <= Baritone.settings().chunkPackerQueueMaxSize.value) {
                  CachedChunk local3_5_mb70a8dffee0e821e = ChunkPacker.pack(local2_2_mb70a8dffee0e821e);
                  CachedWorld.this.updateCachedChunk(local3_5_mb70a8dffee0e821e);
               }
            } catch (InterruptedException local1_8_mb70a8dffee0e821e) {
               local1_8_mb70a8dffee0e821e.printStackTrace();
               return;
            } catch (Throwable local1_10_mb70a8dffee0e821e) {
               local1_10_mb70a8dffee0e821e.printStackTrace();
            }
         }
      }
   }
}
