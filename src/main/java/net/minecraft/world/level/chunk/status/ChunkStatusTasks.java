package net.minecraft.world.level.chunk.status;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.Blender;

public class ChunkStatusTasks {
   static CompletableFuture<ChunkAccess> generateCarvers(
      WorldGenContext arg0_m34eedc0886a6defe,
      ChunkStep arg1_m34eedc0886a6defe,
      StaticCache2D<GenerationChunkHolder> arg2_m34eedc0886a6defe,
      ChunkAccess arg3_m34eedc0886a6defe
   ) {
      ServerLevel local4_1_m34eedc0886a6defe = arg0_m34eedc0886a6defe.level();
      WorldGenRegion local5_2_m34eedc0886a6defe = new WorldGenRegion(
         local4_1_m34eedc0886a6defe, arg2_m34eedc0886a6defe, arg1_m34eedc0886a6defe, arg3_m34eedc0886a6defe
      );
      if (arg3_m34eedc0886a6defe instanceof ProtoChunk local6_3_m34eedc0886a6defe) {
         Blender.addAroundOldChunksCarvingMaskFilter(local5_2_m34eedc0886a6defe, local6_3_m34eedc0886a6defe);
      }

      arg0_m34eedc0886a6defe.generator()
         .applyCarvers(
            local5_2_m34eedc0886a6defe,
            local4_1_m34eedc0886a6defe.getSeed(),
            local4_1_m34eedc0886a6defe.getChunkSource().randomState(),
            local4_1_m34eedc0886a6defe.getBiomeManager(),
            local4_1_m34eedc0886a6defe.structureManager().forWorldGenRegion(local5_2_m34eedc0886a6defe),
            arg3_m34eedc0886a6defe
         );
      return CompletableFuture.completedFuture(arg3_m34eedc0886a6defe);
   }

   private static boolean isLighted(ChunkAccess arg0_m3ed7528fd3a6f0bd) {
      return arg0_m3ed7528fd3a6f0bd.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT) && arg0_m3ed7528fd3a6f0bd.isLightCorrect();
   }

   static CompletableFuture<ChunkAccess> generateFeatures(
      WorldGenContext arg0_mc4976100dfa1619e,
      ChunkStep arg1_mc4976100dfa1619e,
      StaticCache2D<GenerationChunkHolder> arg2_mc4976100dfa1619e,
      ChunkAccess arg3_mc4976100dfa1619e
   ) {
      ServerLevel local4_1_mc4976100dfa1619e = arg0_mc4976100dfa1619e.level();
      Heightmap.primeHeightmaps(
         arg3_mc4976100dfa1619e,
         EnumSet.of(Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE)
      );
      WorldGenRegion local5_2_mc4976100dfa1619e = new WorldGenRegion(
         local4_1_mc4976100dfa1619e, arg2_mc4976100dfa1619e, arg1_mc4976100dfa1619e, arg3_mc4976100dfa1619e
      );
      arg0_mc4976100dfa1619e.generator()
         .applyBiomeDecoration(
            local5_2_mc4976100dfa1619e, arg3_mc4976100dfa1619e, local4_1_mc4976100dfa1619e.structureManager().forWorldGenRegion(local5_2_mc4976100dfa1619e)
         );
      Blender.generateBorderTicks(local5_2_mc4976100dfa1619e, arg3_mc4976100dfa1619e);
      return CompletableFuture.completedFuture(arg3_mc4976100dfa1619e);
   }

   static CompletableFuture<ChunkAccess> generateNoise(
      WorldGenContext arg0_mc0f8311028c487cc,
      ChunkStep arg1_mc0f8311028c487cc,
      StaticCache2D<GenerationChunkHolder> arg2_mc0f8311028c487cc,
      ChunkAccess arg3_mc0f8311028c487cc
   ) {
      ServerLevel local4_1_mc0f8311028c487cc = arg0_mc0f8311028c487cc.level();
      WorldGenRegion local5_2_mc0f8311028c487cc = new WorldGenRegion(
         local4_1_mc0f8311028c487cc, arg2_mc0f8311028c487cc, arg1_mc0f8311028c487cc, arg3_mc0f8311028c487cc
      );
      return arg0_mc0f8311028c487cc.generator()
         .fillFromNoise(
            Blender.of(local5_2_mc0f8311028c487cc),
            local4_1_mc0f8311028c487cc.getChunkSource().randomState(),
            local4_1_mc0f8311028c487cc.structureManager().forWorldGenRegion(local5_2_mc0f8311028c487cc),
            arg3_mc0f8311028c487cc
         )
         .thenApply(arg0_maa12ed558c731c9d -> {
            if (arg0_maa12ed558c731c9d instanceof ProtoChunk local1_1_maa12ed558c731c9d) {
               BelowZeroRetrogen local2_2_maa12ed558c731c9d = local1_1_maa12ed558c731c9d.getBelowZeroRetrogen();
               if (local2_2_maa12ed558c731c9d != null) {
                  BelowZeroRetrogen.replaceOldBedrock(local1_1_maa12ed558c731c9d);
                  if (local2_2_maa12ed558c731c9d.hasBedrockHoles()) {
                     local2_2_maa12ed558c731c9d.applyBedrockMask(local1_1_maa12ed558c731c9d);
                  }
               }
            }

            return (ChunkAccess)arg0_maa12ed558c731c9d;
         });
   }

   static CompletableFuture<ChunkAccess> loadStructureStarts(
      WorldGenContext arg0_ma018cbde25142be4,
      ChunkStep arg1_ma018cbde25142be4,
      StaticCache2D<GenerationChunkHolder> arg2_ma018cbde25142be4,
      ChunkAccess arg3_ma018cbde25142be4
   ) {
      arg0_ma018cbde25142be4.level().onStructureStartsAvailable(arg3_ma018cbde25142be4);
      return CompletableFuture.completedFuture(arg3_ma018cbde25142be4);
   }

   static CompletableFuture<ChunkAccess> generateStructureStarts(
      WorldGenContext arg0_m6ea6af42cf17515d,
      ChunkStep arg1_m6ea6af42cf17515d,
      StaticCache2D<GenerationChunkHolder> arg2_m6ea6af42cf17515d,
      ChunkAccess arg3_m6ea6af42cf17515d
   ) {
      ServerLevel local4_1_m6ea6af42cf17515d = arg0_m6ea6af42cf17515d.level();
      if (local4_1_m6ea6af42cf17515d.getServer().getWorldData().worldGenOptions().generateStructures()) {
         arg0_m6ea6af42cf17515d.generator()
            .createStructures(
               local4_1_m6ea6af42cf17515d.registryAccess(),
               local4_1_m6ea6af42cf17515d.getChunkSource().getGeneratorState(),
               local4_1_m6ea6af42cf17515d.structureManager(),
               arg3_m6ea6af42cf17515d,
               arg0_m6ea6af42cf17515d.structureManager(),
               local4_1_m6ea6af42cf17515d.dimension()
            );
      }

      local4_1_m6ea6af42cf17515d.onStructureStartsAvailable(arg3_m6ea6af42cf17515d);
      return CompletableFuture.completedFuture(arg3_m6ea6af42cf17515d);
   }

   static CompletableFuture<ChunkAccess> full(
      WorldGenContext arg0_m9932c6834a654b31,
      ChunkStep arg1_m9932c6834a654b31,
      StaticCache2D<GenerationChunkHolder> arg2_m9932c6834a654b31,
      ChunkAccess arg3_m9932c6834a654b31
   ) {
      ChunkPos local4_1_m9932c6834a654b31 = arg3_m9932c6834a654b31.getPos();
      GenerationChunkHolder local5_2_m9932c6834a654b31 = arg2_m9932c6834a654b31.get(local4_1_m9932c6834a654b31.x, local4_1_m9932c6834a654b31.z);
      return CompletableFuture.supplyAsync(
         () -> {
            ProtoChunk local3_1_mdf988412eca85448 = (ProtoChunk)arg3_m9932c6834a654b31;
            ServerLevel local4_2_mdf988412eca85448 = arg0_m9932c6834a654b31.level();
            LevelChunk local5_4_mdf988412eca85448;
            if (local3_1_mdf988412eca85448 instanceof ImposterProtoChunk local6_3_mdf988412eca85448) {
               local5_4_mdf988412eca85448 = local6_3_mdf988412eca85448.getWrapped();
            } else {
               local5_4_mdf988412eca85448 = new LevelChunk(
                  local4_2_mdf988412eca85448,
                  local3_1_mdf988412eca85448,
                  arg2_m1e8d3ef0b03cac5f -> postLoadProtoChunk(local4_2_mdf988412eca85448, local3_1_mdf988412eca85448.getEntities())
               );
               local5_2_m9932c6834a654b31.replaceProtoChunk(new ImposterProtoChunk(local5_4_mdf988412eca85448, false));
            }

            local5_4_mdf988412eca85448.setFullStatus(local5_2_m9932c6834a654b31::getFullStatus);
            local5_4_mdf988412eca85448.runPostLoad();
            local5_4_mdf988412eca85448.setLoaded(true);
            local5_4_mdf988412eca85448.registerAllBlockEntitiesAfterLevelLoad();
            local5_4_mdf988412eca85448.registerTickContainerInLevel(local4_2_mdf988412eca85448);
            local5_4_mdf988412eca85448.setUnsavedListener(arg0_m9932c6834a654b31.unsavedListener());
            return local5_4_mdf988412eca85448;
         },
         arg0_m9932c6834a654b31.mainThreadExecutor()
      );
   }

   static CompletableFuture<ChunkAccess> passThrough(
      WorldGenContext arg0_mb8f8dafe31571105,
      ChunkStep arg1_mb8f8dafe31571105,
      StaticCache2D<GenerationChunkHolder> arg2_mb8f8dafe31571105,
      ChunkAccess arg3_mb8f8dafe31571105
   ) {
      return CompletableFuture.completedFuture(arg3_mb8f8dafe31571105);
   }

   static CompletableFuture<ChunkAccess> generateSurface(
      WorldGenContext arg0_m8b716a2633435d9d,
      ChunkStep arg1_m8b716a2633435d9d,
      StaticCache2D<GenerationChunkHolder> arg2_m8b716a2633435d9d,
      ChunkAccess arg3_m8b716a2633435d9d
   ) {
      ServerLevel local4_1_m8b716a2633435d9d = arg0_m8b716a2633435d9d.level();
      WorldGenRegion local5_2_m8b716a2633435d9d = new WorldGenRegion(
         local4_1_m8b716a2633435d9d, arg2_m8b716a2633435d9d, arg1_m8b716a2633435d9d, arg3_m8b716a2633435d9d
      );
      arg0_m8b716a2633435d9d.generator()
         .buildSurface(
            local5_2_m8b716a2633435d9d,
            local4_1_m8b716a2633435d9d.structureManager().forWorldGenRegion(local5_2_m8b716a2633435d9d),
            local4_1_m8b716a2633435d9d.getChunkSource().randomState(),
            arg3_m8b716a2633435d9d
         );
      return CompletableFuture.completedFuture(arg3_m8b716a2633435d9d);
   }

   static CompletableFuture<ChunkAccess> initializeLight(
      WorldGenContext arg0_m0ebe8f75ea7593c2,
      ChunkStep arg1_m0ebe8f75ea7593c2,
      StaticCache2D<GenerationChunkHolder> arg2_m0ebe8f75ea7593c2,
      ChunkAccess arg3_m0ebe8f75ea7593c2
   ) {
      ThreadedLevelLightEngine local4_1_m0ebe8f75ea7593c2 = arg0_m0ebe8f75ea7593c2.lightEngine();
      arg3_m0ebe8f75ea7593c2.initializeLightSources();
      ((ProtoChunk)arg3_m0ebe8f75ea7593c2).setLightEngine(local4_1_m0ebe8f75ea7593c2);
      boolean local5_2_m0ebe8f75ea7593c2 = isLighted(arg3_m0ebe8f75ea7593c2);
      return local4_1_m0ebe8f75ea7593c2.initializeLight(arg3_m0ebe8f75ea7593c2, local5_2_m0ebe8f75ea7593c2);
   }

   static CompletableFuture<ChunkAccess> generateSpawn(
      WorldGenContext arg0_mf59cb71c0bd87388,
      ChunkStep arg1_mf59cb71c0bd87388,
      StaticCache2D<GenerationChunkHolder> arg2_mf59cb71c0bd87388,
      ChunkAccess arg3_mf59cb71c0bd87388
   ) {
      if (!arg3_mf59cb71c0bd87388.isUpgrading()) {
         arg0_mf59cb71c0bd87388.generator()
            .spawnOriginalMobs(new WorldGenRegion(arg0_mf59cb71c0bd87388.level(), arg2_mf59cb71c0bd87388, arg1_mf59cb71c0bd87388, arg3_mf59cb71c0bd87388));
      }

      return CompletableFuture.completedFuture(arg3_mf59cb71c0bd87388);
   }

   static CompletableFuture<ChunkAccess> light(
      WorldGenContext arg0_mf63f11290c05ff6e,
      ChunkStep arg1_mf63f11290c05ff6e,
      StaticCache2D<GenerationChunkHolder> arg2_mf63f11290c05ff6e,
      ChunkAccess arg3_mf63f11290c05ff6e
   ) {
      boolean local4_1_mf63f11290c05ff6e = isLighted(arg3_mf63f11290c05ff6e);
      return arg0_mf63f11290c05ff6e.lightEngine().lightChunk(arg3_mf63f11290c05ff6e, local4_1_mf63f11290c05ff6e);
   }

   private static void postLoadProtoChunk(ServerLevel arg0_m0d04e9100226c006, List<CompoundTag> arg1_m0d04e9100226c006) {
      if (!arg1_m0d04e9100226c006.isEmpty()) {
         arg0_m0d04e9100226c006.addWorldGenChunkEntities(
            EntityType.loadEntitiesRecursive(arg1_m0d04e9100226c006, arg0_m0d04e9100226c006, EntitySpawnReason.LOAD)
         );
      }
   }

   static CompletableFuture<ChunkAccess> generateBiomes(
      WorldGenContext arg0_md1842e4873787520,
      ChunkStep arg1_md1842e4873787520,
      StaticCache2D<GenerationChunkHolder> arg2_md1842e4873787520,
      ChunkAccess arg3_md1842e4873787520
   ) {
      ServerLevel local4_1_md1842e4873787520 = arg0_md1842e4873787520.level();
      WorldGenRegion local5_2_md1842e4873787520 = new WorldGenRegion(
         local4_1_md1842e4873787520, arg2_md1842e4873787520, arg1_md1842e4873787520, arg3_md1842e4873787520
      );
      return arg0_md1842e4873787520.generator()
         .createBiomes(
            local4_1_md1842e4873787520.getChunkSource().randomState(),
            Blender.of(local5_2_md1842e4873787520),
            local4_1_md1842e4873787520.structureManager().forWorldGenRegion(local5_2_md1842e4873787520),
            arg3_md1842e4873787520
         );
   }

   static CompletableFuture<ChunkAccess> generateStructureReferences(
      WorldGenContext arg0_mf1628f51a811caca,
      ChunkStep arg1_mf1628f51a811caca,
      StaticCache2D<GenerationChunkHolder> arg2_mf1628f51a811caca,
      ChunkAccess arg3_mf1628f51a811caca
   ) {
      ServerLevel local4_1_mf1628f51a811caca = arg0_mf1628f51a811caca.level();
      WorldGenRegion local5_2_mf1628f51a811caca = new WorldGenRegion(
         local4_1_mf1628f51a811caca, arg2_mf1628f51a811caca, arg1_mf1628f51a811caca, arg3_mf1628f51a811caca
      );
      arg0_mf1628f51a811caca.generator()
         .createReferences(
            local5_2_mf1628f51a811caca, local4_1_mf1628f51a811caca.structureManager().forWorldGenRegion(local5_2_mf1628f51a811caca), arg3_mf1628f51a811caca
         );
      return CompletableFuture.completedFuture(arg3_mf1628f51a811caca);
   }
}
