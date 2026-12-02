package net.minecraft.server.level;

import javax.annotation.Nullable;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.jetbrains.annotations.Contract;

public class ChunkLevel {
   private static final int FULL_CHUNK_LEVEL = 33;
   private static final int BLOCK_TICKING_LEVEL = 32;
   private static final int ENTITY_TICKING_LEVEL = 31;
   private static final ChunkStep FULL_CHUNK_STEP = ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL);
   public static final int RADIUS_AROUND_FULL_CHUNK = FULL_CHUNK_STEP.accumulatedDependencies().getRadius();
   public static final int MAX_LEVEL = 33 + RADIUS_AROUND_FULL_CHUNK;

   public static int byStatus(FullChunkStatus arg0_m3ff9eda0a3eded4e) {
      return switch (arg0_m3ff9eda0a3eded4e) {
         case INACCESSIBLE -> MAX_LEVEL;
         case FULL -> 33;
         case BLOCK_TICKING -> 32;
         case ENTITY_TICKING -> 31;
      };
   }

   public static boolean isBlockTicking(int arg0_md9ce25c6f0b1154e) {
      return arg0_md9ce25c6f0b1154e <= 32;
   }

   @Nullable
   public static ChunkStatus generationStatus(int arg0_mfadce47d7bf8e70a) {
      return getStatusAroundFullChunk(arg0_mfadce47d7bf8e70a - 33, null);
   }

   @Nullable
   @Contract("_,!null->!null;_,_->_")
   public static ChunkStatus getStatusAroundFullChunk(int arg0_m7185b7e20040ba38, @Nullable ChunkStatus arg1_m7185b7e20040ba38) {
      if (arg0_m7185b7e20040ba38 > RADIUS_AROUND_FULL_CHUNK) {
         return arg1_m7185b7e20040ba38;
      } else {
         return arg0_m7185b7e20040ba38 <= 0 ? ChunkStatus.FULL : FULL_CHUNK_STEP.accumulatedDependencies().get(arg0_m7185b7e20040ba38);
      }
   }

   public static int byStatus(ChunkStatus arg0_md18c1bb9dc7782cf) {
      return 33 + FULL_CHUNK_STEP.getAccumulatedRadiusOf(arg0_md18c1bb9dc7782cf);
   }

   public static FullChunkStatus fullStatus(int arg0_md616a26d7094f724) {
      if (arg0_md616a26d7094f724 <= 31) {
         return FullChunkStatus.ENTITY_TICKING;
      } else if (arg0_md616a26d7094f724 <= 32) {
         return FullChunkStatus.BLOCK_TICKING;
      } else {
         return arg0_md616a26d7094f724 <= 33 ? FullChunkStatus.FULL : FullChunkStatus.INACCESSIBLE;
      }
   }

   public static ChunkStatus getStatusAroundFullChunk(int arg0_m4b0385716f8c094d) {
      return getStatusAroundFullChunk(arg0_m4b0385716f8c094d, ChunkStatus.EMPTY);
   }

   public static boolean isEntityTicking(int arg0_m2dad8599b9029746) {
      return arg0_m2dad8599b9029746 <= 31;
   }

   public static boolean isLoaded(int arg0_me5c960b8684a417c) {
      return arg0_me5c960b8684a417c <= MAX_LEVEL;
   }
}
