package net.minecraft.world.level.chunk.status;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;

public record ChunkStep(
   ChunkStatus targetStatus, ChunkDependencies directDependencies, ChunkDependencies accumulatedDependencies, int blockStateWriteRadius, ChunkStatusTask task
) {
   public int getAccumulatedRadiusOf(ChunkStatus arg0_m77638f526a65e97a) {
      return arg0_m77638f526a65e97a == this.targetStatus ? 0 : this.accumulatedDependencies.getRadiusOf(arg0_m77638f526a65e97a);
   }

   private ChunkAccess completeChunkGeneration(ChunkAccess arg0_m3d760be4870c11d4, @Nullable ProfiledDuration arg1_m3d760be4870c11d4) {
      if (arg0_m3d760be4870c11d4 instanceof ProtoChunk local3_1_m3d760be4870c11d4
         && local3_1_m3d760be4870c11d4.getPersistedStatus().isBefore(this.targetStatus)) {
         local3_1_m3d760be4870c11d4.setPersistedStatus(this.targetStatus);
      }

      if (arg1_m3d760be4870c11d4 != null) {
         arg1_m3d760be4870c11d4.finish(true);
      }

      return arg0_m3d760be4870c11d4;
   }

   public CompletableFuture<ChunkAccess> apply(
      WorldGenContext arg0_m345e38632105e5f7, StaticCache2D<GenerationChunkHolder> arg1_m345e38632105e5f7, ChunkAccess arg2_m345e38632105e5f7
   ) {
      if (arg2_m345e38632105e5f7.getPersistedStatus().isBefore(this.targetStatus)) {
         ProfiledDuration local4_1_m345e38632105e5f7 = JvmProfiler.INSTANCE
            .onChunkGenerate(arg2_m345e38632105e5f7.getPos(), arg0_m345e38632105e5f7.level().dimension(), this.targetStatus.getName());
         return this.task
            .doWork(arg0_m345e38632105e5f7, this, arg1_m345e38632105e5f7, arg2_m345e38632105e5f7)
            .thenApply(arg1_m9af535fcdcfe4b88 -> this.completeChunkGeneration(arg1_m9af535fcdcfe4b88, local4_1_m345e38632105e5f7));
      } else {
         return this.task.doWork(arg0_m345e38632105e5f7, this, arg1_m345e38632105e5f7, arg2_m345e38632105e5f7);
      }
   }

   public static class Builder {
      private final ChunkStatus status;
      @Nullable
      private final ChunkStep parent;
      private ChunkStatus[] directDependenciesByRadius;
      private int blockStateWriteRadius = -1;
      private ChunkStatusTask task = ChunkStatusTasks::passThrough;

      public ChunkStep.Builder blockStateWriteRadius(int arg0_m2d67bc80c64c70fd) {
         this.blockStateWriteRadius = arg0_m2d67bc80c64c70fd;
         return this;
      }

      private int getRadiusOfParent(ChunkStatus arg0_mfeba20cb5108f044) {
         for (int local2_1_mfeba20cb5108f044 = this.directDependenciesByRadius.length - 1; local2_1_mfeba20cb5108f044 >= 0; local2_1_mfeba20cb5108f044--) {
            if (this.directDependenciesByRadius[local2_1_mfeba20cb5108f044].isOrAfter(arg0_mfeba20cb5108f044)) {
               return local2_1_mfeba20cb5108f044;
            }
         }

         return 0;
      }

      protected Builder(ChunkStatus arg0_mcf1556fd2ebbf3d0) {
         if (arg0_mcf1556fd2ebbf3d0.getParent() != arg0_mcf1556fd2ebbf3d0) {
            throw new IllegalArgumentException("Not starting with the first status: " + arg0_mcf1556fd2ebbf3d0);
         }

         this.status = arg0_mcf1556fd2ebbf3d0;
         this.parent = null;
         this.directDependenciesByRadius = new ChunkStatus[0];
      }

      public ChunkStep.Builder setTask(ChunkStatusTask arg0_m034a19353eb565a4) {
         this.task = arg0_m034a19353eb565a4;
         return this;
      }

      private ChunkStatus[] buildAccumulatedDependencies() {
         if (this.parent == null) {
            return this.directDependenciesByRadius;
         }

         int local1_2_m7538910844a6a60c = this.getRadiusOfParent(this.parent.targetStatus);
         ChunkDependencies local2_3_m7538910844a6a60c = this.parent.accumulatedDependencies;
         ChunkStatus[] local3_4_m7538910844a6a60c = new ChunkStatus[Math.max(
            local1_2_m7538910844a6a60c + local2_3_m7538910844a6a60c.size(), this.directDependenciesByRadius.length
         )];

         for (int local4_5_m7538910844a6a60c = 0; local4_5_m7538910844a6a60c < local3_4_m7538910844a6a60c.length; local4_5_m7538910844a6a60c++) {
            int local5_6_m7538910844a6a60c = local4_5_m7538910844a6a60c - local1_2_m7538910844a6a60c;
            if (local5_6_m7538910844a6a60c < 0 || local5_6_m7538910844a6a60c >= local2_3_m7538910844a6a60c.size()) {
               local3_4_m7538910844a6a60c[local4_5_m7538910844a6a60c] = this.directDependenciesByRadius[local4_5_m7538910844a6a60c];
            } else if (local4_5_m7538910844a6a60c >= this.directDependenciesByRadius.length) {
               local3_4_m7538910844a6a60c[local4_5_m7538910844a6a60c] = local2_3_m7538910844a6a60c.get(local5_6_m7538910844a6a60c);
            } else {
               local3_4_m7538910844a6a60c[local4_5_m7538910844a6a60c] = ChunkStatus.max(
                  this.directDependenciesByRadius[local4_5_m7538910844a6a60c], local2_3_m7538910844a6a60c.get(local5_6_m7538910844a6a60c)
               );
            }
         }

         return local3_4_m7538910844a6a60c;
      }

      protected Builder(ChunkStatus arg0_m77d8f3ad30f29a1e, ChunkStep arg1_m77d8f3ad30f29a1e) {
         if (arg1_m77d8f3ad30f29a1e.targetStatus.getIndex() != arg0_m77d8f3ad30f29a1e.getIndex() - 1) {
            throw new IllegalArgumentException("Out of order status: " + arg0_m77d8f3ad30f29a1e);
         }

         this.status = arg0_m77d8f3ad30f29a1e;
         this.parent = arg1_m77d8f3ad30f29a1e;
         this.directDependenciesByRadius = new ChunkStatus[]{arg1_m77d8f3ad30f29a1e.targetStatus};
      }

      public ChunkStep build() {
         return new ChunkStep(
            this.status,
            new ChunkDependencies(ImmutableList.copyOf(this.directDependenciesByRadius)),
            new ChunkDependencies(ImmutableList.copyOf(this.buildAccumulatedDependencies())),
            this.blockStateWriteRadius,
            this.task
         );
      }

      public ChunkStep.Builder addRequirement(ChunkStatus arg0_m78b2de066d244932, int arg1_m78b2de066d244932) {
         if (arg0_m78b2de066d244932.isOrAfter(this.status)) {
            throw new IllegalArgumentException("Status " + arg0_m78b2de066d244932 + " can not be required by " + this.status);
         }

         ChunkStatus[] local3_2_m78b2de066d244932 = this.directDependenciesByRadius;
         int local4_3_m78b2de066d244932 = arg1_m78b2de066d244932 + 1;
         if (local4_3_m78b2de066d244932 > local3_2_m78b2de066d244932.length) {
            this.directDependenciesByRadius = new ChunkStatus[local4_3_m78b2de066d244932];
            Arrays.fill(this.directDependenciesByRadius, arg0_m78b2de066d244932);
         }

         for (int local5_5_m78b2de066d244932 = 0;
            local5_5_m78b2de066d244932 < Math.min(local4_3_m78b2de066d244932, local3_2_m78b2de066d244932.length);
            local5_5_m78b2de066d244932++
         ) {
            this.directDependenciesByRadius[local5_5_m78b2de066d244932] = ChunkStatus.max(
               local3_2_m78b2de066d244932[local5_5_m78b2de066d244932], arg0_m78b2de066d244932
            );
         }

         return this;
      }
   }
}
