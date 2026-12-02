package baritone.process.elytra;

import baritone.Baritone;
import baritone.api.event.events.BlockChangeEvent;
import dev.babbaj.pathfinder.NetherPathfinder;
import dev.babbaj.pathfinder.Octree;
import dev.babbaj.pathfinder.PathSegment;
import java.lang.ref.SoftReference;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.Vec3;

public final class NetherPathfinderContext {
   private static final BlockState AIR_BLOCK_STATE = Blocks.AIR.defaultBlockState();
   public final Object cullingLock = new Object();
   final long context;
   private final long seed;
   private final ExecutorService executor;

   public boolean raytrace(
      double arg0_m416d4d7f704b397e,
      double arg1_m416d4d7f704b397e,
      double arg2_m416d4d7f704b397e,
      double arg3_m416d4d7f704b397e,
      double arg4_m416d4d7f704b397e,
      double arg5_m416d4d7f704b397e
   ) {
      return NetherPathfinder.isVisible(
         this.context,
         NetherPathfinder.CACHE_MISS_SOLID,
         arg0_m416d4d7f704b397e,
         arg1_m416d4d7f704b397e,
         arg2_m416d4d7f704b397e,
         arg3_m416d4d7f704b397e,
         arg4_m416d4d7f704b397e,
         arg5_m416d4d7f704b397e
      );
   }

   public boolean raytrace(Vec3 arg0_m9720b29f7fa90be5, Vec3 arg1_m9720b29f7fa90be5) {
      return NetherPathfinder.isVisible(
         this.context,
         NetherPathfinder.CACHE_MISS_SOLID,
         arg0_m9720b29f7fa90be5.x,
         arg0_m9720b29f7fa90be5.y,
         arg0_m9720b29f7fa90be5.z,
         arg1_m9720b29f7fa90be5.x,
         arg1_m9720b29f7fa90be5.y,
         arg1_m9720b29f7fa90be5.z
      );
   }

   public boolean raytrace(int arg0_mbd95d17e3752e1d7, double[] arg1_mbd95d17e3752e1d7, double[] arg2_mbd95d17e3752e1d7, int arg3_mbd95d17e3752e1d7) {
      switch (arg3_mbd95d17e3752e1d7) {
         case 0:
            return NetherPathfinder.isVisibleMulti(
                  this.context, NetherPathfinder.CACHE_MISS_SOLID, arg0_mbd95d17e3752e1d7, arg1_mbd95d17e3752e1d7, arg2_mbd95d17e3752e1d7, false
               )
               == -1;
         case 1:
            return NetherPathfinder.isVisibleMulti(
                  this.context, NetherPathfinder.CACHE_MISS_SOLID, arg0_mbd95d17e3752e1d7, arg1_mbd95d17e3752e1d7, arg2_mbd95d17e3752e1d7, true
               )
               == -1;
         case 2:
            return NetherPathfinder.isVisibleMulti(
                  this.context, NetherPathfinder.CACHE_MISS_SOLID, arg0_mbd95d17e3752e1d7, arg1_mbd95d17e3752e1d7, arg2_mbd95d17e3752e1d7, true
               )
               != -1;
         default:
            throw new IllegalArgumentException("lol");
      }
   }

   public void queueCacheCulling(
      int arg0_mec2e9a047b925cf6, int arg1_mec2e9a047b925cf6, int arg2_mec2e9a047b925cf6, BlockStateOctreeInterface arg3_mec2e9a047b925cf6
   ) {
      this.executor.execute(() -> {
         synchronized (this.cullingLock) {
            arg3_mec2e9a047b925cf6.chunkPtr = 0L;
            NetherPathfinder.cullFarChunks(this.context, arg0_mec2e9a047b925cf6, arg1_mec2e9a047b925cf6, arg2_mec2e9a047b925cf6);
         }
      });
   }

   public static boolean isSupported() {
      return NetherPathfinder.isThisSystemSupported();
   }

   public void queueBlockUpdate(BlockChangeEvent arg0_mb68e0996ac1a8cda) {
      this.executor
         .execute(
            () -> {
               ChunkPos local2_1_m92622fc2befee95a = arg0_mb68e0996ac1a8cda.getChunkPos();
               long local3_2_m92622fc2befee95a = NetherPathfinder.getChunkPointer(this.context, local2_1_m92622fc2befee95a.x, local2_1_m92622fc2befee95a.z);
               if (local3_2_m92622fc2befee95a != 0L) {
                  arg0_mb68e0996ac1a8cda.getBlocks()
                     .forEach(
                        arg1_mfb50c23a18f5e726 -> {
                           BlockPos local3_1_mfb50c23a18f5e726 = arg1_mfb50c23a18f5e726.first();
                           if (local3_1_mfb50c23a18f5e726.getY() < 128) {
                              boolean local4_5_mfb50c23a18f5e726 = arg1_mfb50c23a18f5e726.second() != AIR_BLOCK_STATE;
                              Octree.setBlock(
                                 local3_2_m92622fc2befee95a,
                                 local3_1_mfb50c23a18f5e726.getX() & 15,
                                 local3_1_mfb50c23a18f5e726.getY(),
                                 local3_1_mfb50c23a18f5e726.getZ() & 15,
                                 local4_5_mfb50c23a18f5e726
                              );
                           }
                        }
                     );
               }
            }
         );
   }

   public void destroy() {
      this.cancel();
      this.executor.shutdownNow();

      try {
         while (!this.executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)) {
         }
      } catch (InterruptedException local1_4_m45768bcd1316e173) {
         local1_4_m45768bcd1316e173.printStackTrace();
      }

      NetherPathfinder.freeContext(this.context);
   }

   public CompletableFuture<PathSegment> pathFindAsync(BlockPos arg0_maf773c3782873f8f, BlockPos arg1_maf773c3782873f8f) {
      return CompletableFuture.supplyAsync(
         () -> {
            PathSegment local3_3_m55d270459ac964eb = NetherPathfinder.pathFind(
               this.context,
               arg0_maf773c3782873f8f.getX(),
               arg0_maf773c3782873f8f.getY(),
               arg0_maf773c3782873f8f.getZ(),
               arg1_maf773c3782873f8f.getX(),
               arg1_maf773c3782873f8f.getY(),
               arg1_maf773c3782873f8f.getZ(),
               true,
               false,
               10000,
               !Baritone.settings().elytraPredictTerrain.value
            );
            if (local3_3_m55d270459ac964eb == null) {
               throw new PathCalculationException("Path calculation failed");
            } else {
               return local3_3_m55d270459ac964eb;
            }
         },
         this.executor
      );
   }

   public boolean hasChunk(ChunkPos arg0_m2fa635b3f2c340d3) {
      return NetherPathfinder.hasChunkFromJava(this.context, arg0_m2fa635b3f2c340d3.x, arg0_m2fa635b3f2c340d3.z);
   }

   public void cancel() {
      NetherPathfinder.cancel(this.context);
   }

   private static void writeChunkData(LevelChunk arg0_m46f24f433ae0d32f, long arg1_m46f24f433ae0d32f) {
      try {
         LevelChunkSection[] local3_1_m46f24f433ae0d32f = arg0_m46f24f433ae0d32f.getSections();

         for (int local4_2_m46f24f433ae0d32f = 0; local4_2_m46f24f433ae0d32f < 8; local4_2_m46f24f433ae0d32f++) {
            LevelChunkSection local5_3_m46f24f433ae0d32f = local3_1_m46f24f433ae0d32f[local4_2_m46f24f433ae0d32f];
            if (local5_3_m46f24f433ae0d32f != null) {
               PalettedContainer<BlockState> local6_5_m46f24f433ae0d32f = local5_3_m46f24f433ae0d32f.getStates();
               int local7_6_m46f24f433ae0d32f = local6_5_m46f24f433ae0d32f.getPalette().idFor(AIR_BLOCK_STATE);
               BitStorage local8_7_m46f24f433ae0d32f = local6_5_m46f24f433ae0d32f.getStorage();
               if (local8_7_m46f24f433ae0d32f != null) {
                  long[] local9_9_m46f24f433ae0d32f = local8_7_m46f24f433ae0d32f.getRaw();
                  int local10_10_m46f24f433ae0d32f = local8_7_m46f24f433ae0d32f.getSize();
                  int local11_11_m46f24f433ae0d32f = local8_7_m46f24f433ae0d32f.getBits();
                  long local12_12_m46f24f433ae0d32f = (1L << local11_11_m46f24f433ae0d32f) - 1L;
                  int local14_13_m46f24f433ae0d32f = local4_2_m46f24f433ae0d32f << 4;
                  int local15_14_m46f24f433ae0d32f = 0;

                  for (int local16_15_m46f24f433ae0d32f = 0;
                     local15_14_m46f24f433ae0d32f < local9_9_m46f24f433ae0d32f.length && local16_15_m46f24f433ae0d32f < local10_10_m46f24f433ae0d32f;
                     local15_14_m46f24f433ae0d32f++
                  ) {
                     long local17_16_m46f24f433ae0d32f = local9_9_m46f24f433ae0d32f[local15_14_m46f24f433ae0d32f];

                     for (int local19_17_m46f24f433ae0d32f = 0;
                        local19_17_m46f24f433ae0d32f <= 64 - local11_11_m46f24f433ae0d32f && local16_15_m46f24f433ae0d32f < local10_10_m46f24f433ae0d32f;
                        local16_15_m46f24f433ae0d32f++
                     ) {
                        int local20_18_m46f24f433ae0d32f = (int)(local17_16_m46f24f433ae0d32f >> local19_17_m46f24f433ae0d32f & local12_12_m46f24f433ae0d32f);
                        int local21_19_m46f24f433ae0d32f = local16_15_m46f24f433ae0d32f & 15;
                        int local22_20_m46f24f433ae0d32f = local14_13_m46f24f433ae0d32f + (local16_15_m46f24f433ae0d32f >> 8);
                        int local23_21_m46f24f433ae0d32f = local16_15_m46f24f433ae0d32f >> 4 & 15;
                        Octree.setBlock(
                           arg1_m46f24f433ae0d32f,
                           local21_19_m46f24f433ae0d32f,
                           local22_20_m46f24f433ae0d32f,
                           local23_21_m46f24f433ae0d32f,
                           local20_18_m46f24f433ae0d32f != local7_6_m46f24f433ae0d32f
                        );
                        local19_17_m46f24f433ae0d32f += local11_11_m46f24f433ae0d32f;
                     }
                  }
               }
            }
         }

         Octree.setIsFromJava(arg1_m46f24f433ae0d32f);
      } catch (Exception local3_30_m46f24f433ae0d32f) {
         local3_30_m46f24f433ae0d32f.printStackTrace();
         throw new RuntimeException(local3_30_m46f24f433ae0d32f);
      }
   }

   public NetherPathfinderContext(long arg0_mdfe2b85e392aa46f) {
      this.context = NetherPathfinder.newContext(arg0_mdfe2b85e392aa46f);
      this.seed = arg0_mdfe2b85e392aa46f;
      this.executor = Executors.newSingleThreadExecutor();
   }

   public long getSeed() {
      return this.seed;
   }

   public void queueForPacking(LevelChunk arg0_mc9db363ceb7a05be) {
      SoftReference<LevelChunk> local2_1_mc9db363ceb7a05be = new SoftReference<>(arg0_mc9db363ceb7a05be);
      this.executor
         .execute(
            () -> {
               LevelChunk local2_1_mdc2acce87ae8b5aa = local2_1_mc9db363ceb7a05be.get();
               if (local2_1_mdc2acce87ae8b5aa != null) {
                  long local3_2_mdc2acce87ae8b5aa = NetherPathfinder.getOrCreateChunk(
                     this.context, local2_1_mdc2acce87ae8b5aa.getPos().x, local2_1_mdc2acce87ae8b5aa.getPos().z
                  );
                  writeChunkData(local2_1_mdc2acce87ae8b5aa, local3_2_mdc2acce87ae8b5aa);
               }
            }
         );
   }

   public void raytrace(
      int arg0_m96c9a24d9d547b4a,
      double[] arg1_m96c9a24d9d547b4a,
      double[] arg2_m96c9a24d9d547b4a,
      boolean[] arg3_m96c9a24d9d547b4a,
      double[] arg4_m96c9a24d9d547b4a
   ) {
      NetherPathfinder.raytrace(
         this.context,
         NetherPathfinder.CACHE_MISS_SOLID,
         arg0_m96c9a24d9d547b4a,
         arg1_m96c9a24d9d547b4a,
         arg2_m96c9a24d9d547b4a,
         arg3_m96c9a24d9d547b4a,
         arg4_m96c9a24d9d547b4a
      );
   }

   public static final class Visibility {
      public static final int ALL = 0;
      public static final int NONE = 1;
      public static final int ANY = 2;

      private Visibility() {
      }
   }
}
