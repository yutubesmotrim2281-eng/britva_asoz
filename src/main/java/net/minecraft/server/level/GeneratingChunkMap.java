package net.minecraft.server.level;

import java.util.concurrent.CompletableFuture;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;

public interface GeneratingChunkMap {
   CompletableFuture<ChunkAccess> applyStep(GenerationChunkHolder var1, ChunkStep var2, StaticCache2D<GenerationChunkHolder> var3);

   void releaseGeneration(GenerationChunkHolder var1);

   ChunkGenerationTask scheduleGenerationTask(ChunkStatus var1, ChunkPos var2);

   void runGenerationTasks();

   GenerationChunkHolder acquireGeneration(long var1);
}
