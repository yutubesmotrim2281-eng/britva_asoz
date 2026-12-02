package baritone.cache;

import baritone.api.cache.ICachedWorld;
import baritone.api.cache.IWorldScanner;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.IPlayerContext;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;

public enum WorldScanner implements IWorldScanner {
   INSTANCE;

   @Override
   public List<BlockPos> scanChunkRadius(
      IPlayerContext arg0_m39f0b377d0d4b0f2,
      BlockOptionalMetaLookup arg1_m39f0b377d0d4b0f2,
      int arg2_m39f0b377d0d4b0f2,
      int arg3_m39f0b377d0d4b0f2,
      int arg4_m39f0b377d0d4b0f2
   ) {
      ArrayList<BlockPos> local6_1_m39f0b377d0d4b0f2 = new ArrayList<>();
      if (arg1_m39f0b377d0d4b0f2.blocks().isEmpty()) {
         return local6_1_m39f0b377d0d4b0f2;
      }

      ClientChunkCache local7_3_m39f0b377d0d4b0f2 = (ClientChunkCache)arg0_m39f0b377d0d4b0f2.world().getChunkSource();
      int local8_4_m39f0b377d0d4b0f2 = arg4_m39f0b377d0d4b0f2 * arg4_m39f0b377d0d4b0f2;
      int local9_5_m39f0b377d0d4b0f2 = arg0_m39f0b377d0d4b0f2.playerFeet().getX() >> 4;
      int local10_6_m39f0b377d0d4b0f2 = arg0_m39f0b377d0d4b0f2.playerFeet().getZ() >> 4;
      int local11_7_m39f0b377d0d4b0f2 = arg0_m39f0b377d0d4b0f2.playerFeet().getY() - arg0_m39f0b377d0d4b0f2.world().dimensionType().minY();
      int local12_8_m39f0b377d0d4b0f2 = local11_7_m39f0b377d0d4b0f2 >> 4;
      int[] local13_9_m39f0b377d0d4b0f2 = IntStream.range(0, arg0_m39f0b377d0d4b0f2.world().dimensionType().height() / 16)
         .boxed()
         .sorted(Comparator.comparingInt(arg1_m75e6e2d04c8828d1 -> Math.abs(arg1_m75e6e2d04c8828d1 - local12_8_m39f0b377d0d4b0f2)))
         .mapToInt(arg0_mcd320851bde37ee9 -> arg0_mcd320851bde37ee9)
         .toArray();
      int local14_10_m39f0b377d0d4b0f2 = 0;
      boolean local15_11_m39f0b377d0d4b0f2 = false;

      while (true) {
         boolean local16_12_m39f0b377d0d4b0f2 = true;
         boolean local17_13_m39f0b377d0d4b0f2 = false;

         for (int local18_14_m39f0b377d0d4b0f2 = -local14_10_m39f0b377d0d4b0f2;
            local18_14_m39f0b377d0d4b0f2 <= local14_10_m39f0b377d0d4b0f2;
            local18_14_m39f0b377d0d4b0f2++
         ) {
            for (int local19_15_m39f0b377d0d4b0f2 = -local14_10_m39f0b377d0d4b0f2;
               local19_15_m39f0b377d0d4b0f2 <= local14_10_m39f0b377d0d4b0f2;
               local19_15_m39f0b377d0d4b0f2++
            ) {
               int local20_16_m39f0b377d0d4b0f2 = local18_14_m39f0b377d0d4b0f2 * local18_14_m39f0b377d0d4b0f2
                  + local19_15_m39f0b377d0d4b0f2 * local19_15_m39f0b377d0d4b0f2;
               if (local20_16_m39f0b377d0d4b0f2 == local14_10_m39f0b377d0d4b0f2) {
                  local17_13_m39f0b377d0d4b0f2 = true;
                  int local21_18_m39f0b377d0d4b0f2 = local18_14_m39f0b377d0d4b0f2 + local9_5_m39f0b377d0d4b0f2;
                  int local22_19_m39f0b377d0d4b0f2 = local19_15_m39f0b377d0d4b0f2 + local10_6_m39f0b377d0d4b0f2;
                  LevelChunk local23_20_m39f0b377d0d4b0f2 = local7_3_m39f0b377d0d4b0f2.getChunk(
                     local21_18_m39f0b377d0d4b0f2, local22_19_m39f0b377d0d4b0f2, null, false
                  );
                  if (local23_20_m39f0b377d0d4b0f2 != null) {
                     local16_12_m39f0b377d0d4b0f2 = false;
                     if (this.scanChunkInto(
                        local21_18_m39f0b377d0d4b0f2 << 4,
                        local22_19_m39f0b377d0d4b0f2 << 4,
                        arg0_m39f0b377d0d4b0f2.world().dimensionType().minY(),
                        local23_20_m39f0b377d0d4b0f2,
                        arg1_m39f0b377d0d4b0f2,
                        local6_1_m39f0b377d0d4b0f2,
                        arg2_m39f0b377d0d4b0f2,
                        arg3_m39f0b377d0d4b0f2,
                        local11_7_m39f0b377d0d4b0f2,
                        local13_9_m39f0b377d0d4b0f2
                     )) {
                        local15_11_m39f0b377d0d4b0f2 = true;
                     }
                  }
               }
            }
         }

         if (local16_12_m39f0b377d0d4b0f2 && local17_13_m39f0b377d0d4b0f2
            || local6_1_m39f0b377d0d4b0f2.size() >= arg2_m39f0b377d0d4b0f2
               && (local14_10_m39f0b377d0d4b0f2 > local8_4_m39f0b377d0d4b0f2 || local14_10_m39f0b377d0d4b0f2 > 1 && local15_11_m39f0b377d0d4b0f2)) {
            return local6_1_m39f0b377d0d4b0f2;
         }

         local14_10_m39f0b377d0d4b0f2++;
      }
   }

   @Override
   public List<BlockPos> scanChunk(
      IPlayerContext arg0_m16d101e60c475c5f,
      BlockOptionalMetaLookup arg1_m16d101e60c475c5f,
      ChunkPos arg2_m16d101e60c475c5f,
      int arg3_m16d101e60c475c5f,
      int arg4_m16d101e60c475c5f
   ) {
      if (arg1_m16d101e60c475c5f.blocks().isEmpty()) {
         return Collections.emptyList();
      } else {
         ClientChunkCache local6_2_m16d101e60c475c5f = (ClientChunkCache)arg0_m16d101e60c475c5f.world().getChunkSource();
         LevelChunk local7_3_m16d101e60c475c5f = local6_2_m16d101e60c475c5f.getChunk(arg2_m16d101e60c475c5f.x, arg2_m16d101e60c475c5f.z, null, false);
         int local8_4_m16d101e60c475c5f = arg0_m16d101e60c475c5f.playerFeet().getY();
         if (local7_3_m16d101e60c475c5f != null && !local7_3_m16d101e60c475c5f.isEmpty()) {
            ArrayList<BlockPos> local9_7_m16d101e60c475c5f = new ArrayList<>();
            this.scanChunkInto(
               arg2_m16d101e60c475c5f.x << 4,
               arg2_m16d101e60c475c5f.z << 4,
               arg0_m16d101e60c475c5f.world().dimensionType().minY(),
               local7_3_m16d101e60c475c5f,
               arg1_m16d101e60c475c5f,
               local9_7_m16d101e60c475c5f,
               arg3_m16d101e60c475c5f,
               arg4_m16d101e60c475c5f,
               local8_4_m16d101e60c475c5f,
               IntStream.range(0, arg0_m16d101e60c475c5f.world().dimensionType().height() / 16).toArray()
            );
            return local9_7_m16d101e60c475c5f;
         } else {
            return Collections.emptyList();
         }
      }
   }

   @Override
   public int repack(IPlayerContext arg0_mfbe282605ed214d2) {
      return this.repack(arg0_mfbe282605ed214d2, 40);
   }

   @Override
   public int repack(IPlayerContext arg0_maff5af8a3f435f22, int arg1_maff5af8a3f435f22) {
      if (arg0_maff5af8a3f435f22.worldData() == null) {
         return 0;
      }

      ChunkSource local3_2_maff5af8a3f435f22 = arg0_maff5af8a3f435f22.world().getChunkSource();
      ICachedWorld local4_3_maff5af8a3f435f22 = arg0_maff5af8a3f435f22.worldData().getCachedWorld();
      BetterBlockPos local5_4_maff5af8a3f435f22 = arg0_maff5af8a3f435f22.playerFeet();
      int local6_5_maff5af8a3f435f22 = local5_4_maff5af8a3f435f22.getX() >> 4;
      int local7_6_maff5af8a3f435f22 = local5_4_maff5af8a3f435f22.getZ() >> 4;
      int local8_7_maff5af8a3f435f22 = local6_5_maff5af8a3f435f22 - arg1_maff5af8a3f435f22;
      int local9_8_maff5af8a3f435f22 = local7_6_maff5af8a3f435f22 - arg1_maff5af8a3f435f22;
      int local10_9_maff5af8a3f435f22 = local6_5_maff5af8a3f435f22 + arg1_maff5af8a3f435f22;
      int local11_10_maff5af8a3f435f22 = local7_6_maff5af8a3f435f22 + arg1_maff5af8a3f435f22;
      int local12_11_maff5af8a3f435f22 = 0;

      for (int local13_12_maff5af8a3f435f22 = local8_7_maff5af8a3f435f22;
         local13_12_maff5af8a3f435f22 <= local10_9_maff5af8a3f435f22;
         local13_12_maff5af8a3f435f22++
      ) {
         for (int local14_13_maff5af8a3f435f22 = local9_8_maff5af8a3f435f22;
            local14_13_maff5af8a3f435f22 <= local11_10_maff5af8a3f435f22;
            local14_13_maff5af8a3f435f22++
         ) {
            LevelChunk local15_14_maff5af8a3f435f22 = local3_2_maff5af8a3f435f22.getChunk(local13_12_maff5af8a3f435f22, local14_13_maff5af8a3f435f22, false);
            if (local15_14_maff5af8a3f435f22 != null && !local15_14_maff5af8a3f435f22.isEmpty()) {
               local12_11_maff5af8a3f435f22++;
               local4_3_maff5af8a3f435f22.queueForPacking(local15_14_maff5af8a3f435f22);
            }
         }
      }

      return local12_11_maff5af8a3f435f22;
   }

   private boolean scanChunkInto(
      int arg0_meb7fac4f3c8825a3,
      int arg1_meb7fac4f3c8825a3,
      int arg2_meb7fac4f3c8825a3,
      LevelChunk arg3_meb7fac4f3c8825a3,
      BlockOptionalMetaLookup arg4_meb7fac4f3c8825a3,
      Collection<BlockPos> arg5_meb7fac4f3c8825a3,
      int arg6_meb7fac4f3c8825a3,
      int arg7_meb7fac4f3c8825a3,
      int arg8_meb7fac4f3c8825a3,
      int[] arg9_meb7fac4f3c8825a3
   ) {
      LevelChunkSection[] local11_1_meb7fac4f3c8825a3 = arg3_meb7fac4f3c8825a3.getSections();
      boolean local12_2_meb7fac4f3c8825a3 = false;

      for (int local16_4_meb7fac4f3c8825a3 : arg9_meb7fac4f3c8825a3) {
         LevelChunkSection local17_5_meb7fac4f3c8825a3 = local11_1_meb7fac4f3c8825a3[local16_4_meb7fac4f3c8825a3];
         if (local17_5_meb7fac4f3c8825a3 != null && !local17_5_meb7fac4f3c8825a3.hasOnlyAir()) {
            int local18_7_meb7fac4f3c8825a3 = local16_4_meb7fac4f3c8825a3 << 4;
            PalettedContainer<BlockState> local19_8_meb7fac4f3c8825a3 = local17_5_meb7fac4f3c8825a3.getStates();

            for (int local20_9_meb7fac4f3c8825a3 = 0; local20_9_meb7fac4f3c8825a3 < 16; local20_9_meb7fac4f3c8825a3++) {
               for (int local21_10_meb7fac4f3c8825a3 = 0; local21_10_meb7fac4f3c8825a3 < 16; local21_10_meb7fac4f3c8825a3++) {
                  for (int local22_11_meb7fac4f3c8825a3 = 0; local22_11_meb7fac4f3c8825a3 < 16; local22_11_meb7fac4f3c8825a3++) {
                     BlockState local23_12_meb7fac4f3c8825a3 = local19_8_meb7fac4f3c8825a3.get(
                        local22_11_meb7fac4f3c8825a3, local20_9_meb7fac4f3c8825a3, local21_10_meb7fac4f3c8825a3
                     );
                     if (arg4_meb7fac4f3c8825a3.has(local23_12_meb7fac4f3c8825a3)) {
                        int local24_13_meb7fac4f3c8825a3 = local18_7_meb7fac4f3c8825a3 | local20_9_meb7fac4f3c8825a3;
                        if (arg5_meb7fac4f3c8825a3.size() >= arg6_meb7fac4f3c8825a3) {
                           if (Math.abs(local24_13_meb7fac4f3c8825a3 - arg8_meb7fac4f3c8825a3) < arg7_meb7fac4f3c8825a3) {
                              local12_2_meb7fac4f3c8825a3 = true;
                           } else if (local12_2_meb7fac4f3c8825a3) {
                              return true;
                           }
                        }

                        arg5_meb7fac4f3c8825a3.add(
                           new BlockPos(
                              arg0_meb7fac4f3c8825a3 | local22_11_meb7fac4f3c8825a3,
                              local24_13_meb7fac4f3c8825a3 + arg2_meb7fac4f3c8825a3,
                              arg1_meb7fac4f3c8825a3 | local21_10_meb7fac4f3c8825a3
                           )
                        );
                     }
                  }
               }
            }
         }
      }

      return local12_2_meb7fac4f3c8825a3;
   }
}
