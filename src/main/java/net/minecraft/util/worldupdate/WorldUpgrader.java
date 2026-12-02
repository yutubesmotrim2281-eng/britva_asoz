package net.minecraft.util.worldupdate;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Reference2FloatMap;
import it.unimi.dsi.fastutil.objects.Reference2FloatMaps;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.chunk.storage.RecreatingChunkStorage;
import net.minecraft.world.level.chunk.storage.RecreatingSimpleRegionStorage;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

public class WorldUpgrader implements AutoCloseable {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final ThreadFactory THREAD_FACTORY = new ThreadFactoryBuilder().setDaemon(true).build();
   private static final String NEW_DIRECTORY_PREFIX = "new_";
   static final Component STATUS_UPGRADING_POI = Component.translatable("optimizeWorld.stage.upgrading.poi");
   static final Component STATUS_FINISHED_POI = Component.translatable("optimizeWorld.stage.finished.poi");
   static final Component STATUS_UPGRADING_ENTITIES = Component.translatable("optimizeWorld.stage.upgrading.entities");
   static final Component STATUS_FINISHED_ENTITIES = Component.translatable("optimizeWorld.stage.finished.entities");
   static final Component STATUS_UPGRADING_CHUNKS = Component.translatable("optimizeWorld.stage.upgrading.chunks");
   static final Component STATUS_FINISHED_CHUNKS = Component.translatable("optimizeWorld.stage.finished.chunks");
   final Registry<LevelStem> dimensions;
   final Set<ResourceKey<Level>> levels;
   final boolean eraseCache;
   final boolean recreateRegionFiles;
   final LevelStorageSource.LevelStorageAccess levelStorage;
   private final Thread thread;
   final DataFixer dataFixer;
   volatile boolean running = true;
   private volatile boolean finished;
   volatile float progress;
   volatile int totalChunks;
   volatile int totalFiles;
   volatile int converted;
   volatile int skipped;
   final Reference2FloatMap<ResourceKey<Level>> progressMap = Reference2FloatMaps.synchronize(new Reference2FloatOpenHashMap<>());
   volatile Component status = Component.translatable("optimizeWorld.stage.counting");
   static final Pattern REGEX = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
   final DimensionDataStorage overworldDataStorage;

   public WorldUpgrader(
      LevelStorageSource.LevelStorageAccess arg0_m7517e9817172bd2b,
      DataFixer arg1_m7517e9817172bd2b,
      RegistryAccess arg2_m7517e9817172bd2b,
      boolean arg3_m7517e9817172bd2b,
      boolean arg4_m7517e9817172bd2b
   ) {
      this.dimensions = arg2_m7517e9817172bd2b.lookupOrThrow(Registries.LEVEL_STEM);
      this.levels = this.dimensions.registryKeySet().stream().map(Registries::levelStemToLevel).collect(Collectors.toUnmodifiableSet());
      this.eraseCache = arg3_m7517e9817172bd2b;
      this.dataFixer = arg1_m7517e9817172bd2b;
      this.levelStorage = arg0_m7517e9817172bd2b;
      this.overworldDataStorage = new DimensionDataStorage(
         this.levelStorage.getDimensionPath(Level.OVERWORLD).resolve("data"), arg1_m7517e9817172bd2b, arg2_m7517e9817172bd2b
      );
      this.recreateRegionFiles = arg4_m7517e9817172bd2b;
      this.thread = THREAD_FACTORY.newThread(this::work);
      this.thread.setUncaughtExceptionHandler((arg0_m9b10012be9f34389, arg1_m9b10012be9f34389) -> {
         LOGGER.error("Error upgrading world", arg1_m9b10012be9f34389);
         this.status = Component.translatable("optimizeWorld.stage.failed");
         this.finished = true;
      });
      this.thread.start();
   }

   public int getSkipped() {
      return this.skipped;
   }

   public boolean isFinished() {
      return this.finished;
   }

   public Component getStatus() {
      return this.status;
   }

   public void cancel() {
      this.running = false;

      try {
         this.thread.join();
      } catch (InterruptedException var2) {
      }
   }

   static Path resolveRecreateDirectory(Path arg0_m11e7c1df97a55c67) {
      return arg0_m11e7c1df97a55c67.resolveSibling("new_" + arg0_m11e7c1df97a55c67.getFileName().toString());
   }

   private void work() {
      long local1_1_me0046404ad785f7a = Util.getMillis();
      LOGGER.info("Upgrading entities");
      new WorldUpgrader.EntityUpgrader().upgrade();
      LOGGER.info("Upgrading POIs");
      new WorldUpgrader.PoiUpgrader().upgrade();
      LOGGER.info("Upgrading blocks");
      new WorldUpgrader.ChunkUpgrader().upgrade();
      this.overworldDataStorage.saveAndJoin();
      local1_1_me0046404ad785f7a = Util.getMillis() - local1_1_me0046404ad785f7a;
      LOGGER.info("World optimizaton finished after {} seconds", local1_1_me0046404ad785f7a / 1000L);
      this.finished = true;
   }

   public float getProgress() {
      return this.progress;
   }

   public float dimensionProgress(ResourceKey<Level> arg0_mafeb6b2a114a6a7e) {
      return this.progressMap.getFloat(arg0_mafeb6b2a114a6a7e);
   }

   public int getTotalChunks() {
      return this.totalChunks;
   }

   @Override
   public void close() {
      this.overworldDataStorage.close();
   }

   public Set<ResourceKey<Level>> levels() {
      return this.levels;
   }

   public int getConverted() {
      return this.converted;
   }

   abstract class AbstractUpgrader<T extends AutoCloseable> {
      private final Component upgradingStatus;
      private final Component finishedStatus;
      private final String type;
      private final String folderName;
      @Nullable
      protected CompletableFuture<Void> previousWriteFuture;
      protected final DataFixTypes dataFixType;

      private ListIterator<WorldUpgrader.FileToUpgrade> getFilesToProcess(RegionStorageInfo arg0_m42ca92055a927fce, Path arg1_m42ca92055a927fce) {
         List<WorldUpgrader.FileToUpgrade> local3_1_m42ca92055a927fce = getAllChunkPositions(arg0_m42ca92055a927fce, arg1_m42ca92055a927fce);
         WorldUpgrader.this.totalFiles = WorldUpgrader.this.totalFiles + local3_1_m42ca92055a927fce.size();
         WorldUpgrader.this.totalChunks = WorldUpgrader.this.totalChunks
            + local3_1_m42ca92055a927fce.stream().mapToInt(arg0_m6280b72d48f0f378 -> arg0_m6280b72d48f0f378.chunksToUpgrade.size()).sum();
         return local3_1_m42ca92055a927fce.listIterator();
      }

      private void onFileFinished(RegionFile arg0_m6e5d4750b7a51fd3) {
         if (WorldUpgrader.this.recreateRegionFiles) {
            if (this.previousWriteFuture != null) {
               this.previousWriteFuture.join();
            }

            Path local2_2_m6e5d4750b7a51fd3 = arg0_m6e5d4750b7a51fd3.getPath();
            Path local3_3_m6e5d4750b7a51fd3 = local2_2_m6e5d4750b7a51fd3.getParent();
            Path local4_4_m6e5d4750b7a51fd3 = WorldUpgrader.resolveRecreateDirectory(local3_3_m6e5d4750b7a51fd3)
               .resolve(local2_2_m6e5d4750b7a51fd3.getFileName().toString());

            try {
               if (local4_4_m6e5d4750b7a51fd3.toFile().exists()) {
                  Files.delete(local2_2_m6e5d4750b7a51fd3);
                  Files.move(local4_4_m6e5d4750b7a51fd3, local2_2_m6e5d4750b7a51fd3);
               } else {
                  WorldUpgrader.LOGGER.error("Failed to replace an old region file. New file {} does not exist.", local4_4_m6e5d4750b7a51fd3);
               }
            } catch (IOException local5_8_m6e5d4750b7a51fd3) {
               WorldUpgrader.LOGGER.error("Failed to replace an old region file", local5_8_m6e5d4750b7a51fd3);
            }
         }
      }

      private List<WorldUpgrader.DimensionToUpgrade<T>> getDimensionsToUpgrade() {
         List<WorldUpgrader.DimensionToUpgrade<T>> local1_1_m55bf624145d44587 = Lists.newArrayList();

         for (ResourceKey<Level> local3_3_m55bf624145d44587 : WorldUpgrader.this.levels) {
            RegionStorageInfo local4_4_m55bf624145d44587 = new RegionStorageInfo(
               WorldUpgrader.this.levelStorage.getLevelId(), local3_3_m55bf624145d44587, this.type
            );
            Path local5_5_m55bf624145d44587 = WorldUpgrader.this.levelStorage.getDimensionPath(local3_3_m55bf624145d44587).resolve(this.folderName);
            T local6_6_m55bf624145d44587 = this.createStorage(local4_4_m55bf624145d44587, local5_5_m55bf624145d44587);
            ListIterator<WorldUpgrader.FileToUpgrade> local7_7_m55bf624145d44587 = this.getFilesToProcess(
               local4_4_m55bf624145d44587, local5_5_m55bf624145d44587
            );
            local1_1_m55bf624145d44587.add(
               new WorldUpgrader.DimensionToUpgrade<>(local3_3_m55bf624145d44587, local6_6_m55bf624145d44587, local7_7_m55bf624145d44587)
            );
         }

         return local1_1_m55bf624145d44587;
      }

      AbstractUpgrader(
         DataFixTypes arg1_m83e84f36702ad385,
         String arg2_m83e84f36702ad385,
         String arg3_m83e84f36702ad385,
         Component arg4_m83e84f36702ad385,
         Component arg5_m83e84f36702ad385
      ) {
         this.dataFixType = arg1_m83e84f36702ad385;
         this.type = arg2_m83e84f36702ad385;
         this.folderName = arg3_m83e84f36702ad385;
         this.upgradingStatus = arg4_m83e84f36702ad385;
         this.finishedStatus = arg5_m83e84f36702ad385;
      }

      protected abstract T createStorage(RegionStorageInfo var1, Path var2);

      private boolean processOnePosition(ResourceKey<Level> arg0_m3af93b1f72527dc7, T arg1_m3af93b1f72527dc7, ChunkPos arg2_m3af93b1f72527dc7) {
         boolean local4_1_m3af93b1f72527dc7 = false;

         try {
            local4_1_m3af93b1f72527dc7 = this.tryProcessOnePosition(arg1_m3af93b1f72527dc7, arg2_m3af93b1f72527dc7, arg0_m3af93b1f72527dc7);
         } catch (CompletionException | ReportedException local5_4_m3af93b1f72527dc7) {
            Throwable local6_5_m3af93b1f72527dc7 = local5_4_m3af93b1f72527dc7.getCause();
            if (!(local6_5_m3af93b1f72527dc7 instanceof IOException)) {
               throw local5_4_m3af93b1f72527dc7;
            }

            WorldUpgrader.LOGGER.error("Error upgrading chunk {}", arg2_m3af93b1f72527dc7, local6_5_m3af93b1f72527dc7);
         }

         if (local4_1_m3af93b1f72527dc7) {
            WorldUpgrader.this.converted++;
         } else {
            WorldUpgrader.this.skipped++;
         }

         return local4_1_m3af93b1f72527dc7;
      }

      private static List<WorldUpgrader.FileToUpgrade> getAllChunkPositions(RegionStorageInfo arg0_m4bdb5658555190e1, Path arg1_m4bdb5658555190e1) {
         File[] local2_1_m4bdb5658555190e1 = arg1_m4bdb5658555190e1.toFile()
            .listFiles((arg0_m9f08fffa67041810, arg1_m9f08fffa67041810) -> arg1_m9f08fffa67041810.endsWith(".mca"));
         if (local2_1_m4bdb5658555190e1 == null) {
            return List.of();
         }

         List<WorldUpgrader.FileToUpgrade> local3_3_m4bdb5658555190e1 = Lists.newArrayList();

         for (File local7_5_m4bdb5658555190e1 : local2_1_m4bdb5658555190e1) {
            Matcher local8_6_m4bdb5658555190e1 = WorldUpgrader.REGEX.matcher(local7_5_m4bdb5658555190e1.getName());
            if (local8_6_m4bdb5658555190e1.matches()) {
               int local9_7_m4bdb5658555190e1 = Integer.parseInt(local8_6_m4bdb5658555190e1.group(1)) << 5;
               int local10_8_m4bdb5658555190e1 = Integer.parseInt(local8_6_m4bdb5658555190e1.group(2)) << 5;
               List<ChunkPos> local11_9_m4bdb5658555190e1 = Lists.newArrayList();

               try (RegionFile local12_10_m4bdb5658555190e1 = new RegionFile(
                     arg0_m4bdb5658555190e1, local7_5_m4bdb5658555190e1.toPath(), arg1_m4bdb5658555190e1, true
                  )) {
                  for (int local13_11_m4bdb5658555190e1 = 0; local13_11_m4bdb5658555190e1 < 32; local13_11_m4bdb5658555190e1++) {
                     for (int local14_12_m4bdb5658555190e1 = 0; local14_12_m4bdb5658555190e1 < 32; local14_12_m4bdb5658555190e1++) {
                        ChunkPos local15_13_m4bdb5658555190e1 = new ChunkPos(
                           local13_11_m4bdb5658555190e1 + local9_7_m4bdb5658555190e1, local14_12_m4bdb5658555190e1 + local10_8_m4bdb5658555190e1
                        );
                        if (local12_10_m4bdb5658555190e1.doesChunkExist(local15_13_m4bdb5658555190e1)) {
                           local11_9_m4bdb5658555190e1.add(local15_13_m4bdb5658555190e1);
                        }
                     }
                  }

                  if (!local11_9_m4bdb5658555190e1.isEmpty()) {
                     local3_3_m4bdb5658555190e1.add(new WorldUpgrader.FileToUpgrade(local12_10_m4bdb5658555190e1, local11_9_m4bdb5658555190e1));
                  }
               } catch (Throwable local12_25_m4bdb5658555190e1) {
                  WorldUpgrader.LOGGER.error("Failed to read chunks from region file {}", local7_5_m4bdb5658555190e1.toPath(), local12_25_m4bdb5658555190e1);
               }
            }
         }

         return local3_3_m4bdb5658555190e1;
      }

      protected abstract boolean tryProcessOnePosition(T var1, ChunkPos var2, ResourceKey<Level> var3);

      public void upgrade() {
         WorldUpgrader.this.totalFiles = 0;
         WorldUpgrader.this.totalChunks = 0;
         WorldUpgrader.this.converted = 0;
         WorldUpgrader.this.skipped = 0;
         List<WorldUpgrader.DimensionToUpgrade<T>> local1_1_md1d168e52c5fae12 = this.getDimensionsToUpgrade();
         if (WorldUpgrader.this.totalChunks != 0) {
            float local2_2_md1d168e52c5fae12 = WorldUpgrader.this.totalFiles;
            WorldUpgrader.this.status = this.upgradingStatus;

            while (WorldUpgrader.this.running) {
               boolean local3_4_md1d168e52c5fae12 = false;
               float local4_5_md1d168e52c5fae12 = 0.0F;

               for (WorldUpgrader.DimensionToUpgrade<T> local6_7_md1d168e52c5fae12 : local1_1_md1d168e52c5fae12) {
                  ResourceKey<Level> local7_8_md1d168e52c5fae12 = local6_7_md1d168e52c5fae12.dimensionKey;
                  ListIterator<WorldUpgrader.FileToUpgrade> local8_9_md1d168e52c5fae12 = local6_7_md1d168e52c5fae12.files;
                  T local9_10_md1d168e52c5fae12 = local6_7_md1d168e52c5fae12.storage;
                  if (local8_9_md1d168e52c5fae12.hasNext()) {
                     WorldUpgrader.FileToUpgrade local10_11_md1d168e52c5fae12 = local8_9_md1d168e52c5fae12.next();
                     boolean local11_12_md1d168e52c5fae12 = true;

                     for (ChunkPos local13_14_md1d168e52c5fae12 : local10_11_md1d168e52c5fae12.chunksToUpgrade) {
                        local11_12_md1d168e52c5fae12 = local11_12_md1d168e52c5fae12
                           && this.processOnePosition(local7_8_md1d168e52c5fae12, local9_10_md1d168e52c5fae12, local13_14_md1d168e52c5fae12);
                        local3_4_md1d168e52c5fae12 = true;
                     }

                     if (WorldUpgrader.this.recreateRegionFiles) {
                        if (local11_12_md1d168e52c5fae12) {
                           this.onFileFinished(local10_11_md1d168e52c5fae12.file);
                        } else {
                           WorldUpgrader.LOGGER.error("Failed to convert region file {}", local10_11_md1d168e52c5fae12.file.getPath());
                        }
                     }
                  }

                  float local10_21_md1d168e52c5fae12 = local8_9_md1d168e52c5fae12.nextIndex() / local2_2_md1d168e52c5fae12;
                  WorldUpgrader.this.progressMap.put(local7_8_md1d168e52c5fae12, local10_21_md1d168e52c5fae12);
                  local4_5_md1d168e52c5fae12 += local10_21_md1d168e52c5fae12;
               }

               WorldUpgrader.this.progress = local4_5_md1d168e52c5fae12;
               if (!local3_4_md1d168e52c5fae12) {
                  break;
               }
            }

            WorldUpgrader.this.status = this.finishedStatus;

            for (WorldUpgrader.DimensionToUpgrade<T> local4_27_md1d168e52c5fae12 : local1_1_md1d168e52c5fae12) {
               try {
                  local4_27_md1d168e52c5fae12.storage.close();
               } catch (Exception local5_30_md1d168e52c5fae12) {
                  WorldUpgrader.LOGGER.error("Error upgrading chunk", local5_30_md1d168e52c5fae12);
               }
            }
         }
      }
   }

   class ChunkUpgrader extends WorldUpgrader.AbstractUpgrader<ChunkStorage> {
      ChunkUpgrader() {
         super(DataFixTypes.CHUNK, "chunk", "region", WorldUpgrader.STATUS_UPGRADING_CHUNKS, WorldUpgrader.STATUS_FINISHED_CHUNKS);
      }

      protected ChunkStorage createStorage(RegionStorageInfo arg0_m295026b5b4f70e48, Path arg1_m295026b5b4f70e48) {
         return WorldUpgrader.this.recreateRegionFiles
            ? new RecreatingChunkStorage(
               arg0_m295026b5b4f70e48.withTypeSuffix("source"),
               arg1_m295026b5b4f70e48,
               arg0_m295026b5b4f70e48.withTypeSuffix("target"),
               WorldUpgrader.resolveRecreateDirectory(arg1_m295026b5b4f70e48),
               WorldUpgrader.this.dataFixer,
               true
            )
            : new ChunkStorage(arg0_m295026b5b4f70e48, arg1_m295026b5b4f70e48, WorldUpgrader.this.dataFixer, true);
      }

      protected boolean tryProcessOnePosition(ChunkStorage arg0_m4a3c075503b50c53, ChunkPos arg1_m4a3c075503b50c53, ResourceKey<Level> arg2_m4a3c075503b50c53) {
         CompoundTag local4_1_m4a3c075503b50c53 = arg0_m4a3c075503b50c53.read(arg1_m4a3c075503b50c53).join().orElse(null);
         if (local4_1_m4a3c075503b50c53 != null) {
            int local5_2_m4a3c075503b50c53 = ChunkStorage.getVersion(local4_1_m4a3c075503b50c53);
            ChunkGenerator local6_3_m4a3c075503b50c53 = WorldUpgrader.this.dimensions
               .getValueOrThrow(Registries.levelToLevelStem(arg2_m4a3c075503b50c53))
               .generator();
            CompoundTag local7_4_m4a3c075503b50c53 = arg0_m4a3c075503b50c53.upgradeChunkTag(
               arg2_m4a3c075503b50c53,
               () -> WorldUpgrader.this.overworldDataStorage,
               local4_1_m4a3c075503b50c53,
               local6_3_m4a3c075503b50c53.getTypeNameForDataFixer()
            );
            ChunkPos local8_5_m4a3c075503b50c53 = new ChunkPos(local7_4_m4a3c075503b50c53.getInt("xPos"), local7_4_m4a3c075503b50c53.getInt("zPos"));
            if (!local8_5_m4a3c075503b50c53.equals(arg1_m4a3c075503b50c53)) {
               WorldUpgrader.LOGGER.warn("Chunk {} has invalid position {}", arg1_m4a3c075503b50c53, local8_5_m4a3c075503b50c53);
            }

            boolean local9_9_m4a3c075503b50c53 = local5_2_m4a3c075503b50c53 < SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            if (WorldUpgrader.this.eraseCache) {
               local9_9_m4a3c075503b50c53 = local9_9_m4a3c075503b50c53 || local7_4_m4a3c075503b50c53.contains("Heightmaps");
               local7_4_m4a3c075503b50c53.remove("Heightmaps");
               local9_9_m4a3c075503b50c53 = local9_9_m4a3c075503b50c53 || local7_4_m4a3c075503b50c53.contains("isLightOn");
               local7_4_m4a3c075503b50c53.remove("isLightOn");
               ListTag local10_16_m4a3c075503b50c53 = local7_4_m4a3c075503b50c53.getList("sections", 10);

               for (int local11_17_m4a3c075503b50c53 = 0; local11_17_m4a3c075503b50c53 < local10_16_m4a3c075503b50c53.size(); local11_17_m4a3c075503b50c53++) {
                  CompoundTag local12_18_m4a3c075503b50c53 = local10_16_m4a3c075503b50c53.getCompound(local11_17_m4a3c075503b50c53);
                  local9_9_m4a3c075503b50c53 = local9_9_m4a3c075503b50c53 || local12_18_m4a3c075503b50c53.contains("BlockLight");
                  local12_18_m4a3c075503b50c53.remove("BlockLight");
                  local9_9_m4a3c075503b50c53 = local9_9_m4a3c075503b50c53 || local12_18_m4a3c075503b50c53.contains("SkyLight");
                  local12_18_m4a3c075503b50c53.remove("SkyLight");
               }
            }

            if (local9_9_m4a3c075503b50c53 || WorldUpgrader.this.recreateRegionFiles) {
               if (this.previousWriteFuture != null) {
                  this.previousWriteFuture.join();
               }

               this.previousWriteFuture = arg0_m4a3c075503b50c53.write(arg1_m4a3c075503b50c53, () -> local7_4_m4a3c075503b50c53);
               return true;
            }
         }

         return false;
      }
   }

   record DimensionToUpgrade<T>(ResourceKey<Level> dimensionKey, T storage, ListIterator<WorldUpgrader.FileToUpgrade> files) {
   }

   class EntityUpgrader extends WorldUpgrader.SimpleRegionStorageUpgrader {
      @Override
      protected CompoundTag upgradeTag(SimpleRegionStorage var1, CompoundTag var2) {
         return var1.upgradeChunkTag(var2, -1);
      }

      EntityUpgrader() {
         super(DataFixTypes.ENTITY_CHUNK, "entities", WorldUpgrader.STATUS_UPGRADING_ENTITIES, WorldUpgrader.STATUS_FINISHED_ENTITIES);
      }
   }

   record FileToUpgrade(RegionFile file, List<ChunkPos> chunksToUpgrade) {
   }

   class PoiUpgrader extends WorldUpgrader.SimpleRegionStorageUpgrader {
      @Override
      protected CompoundTag upgradeTag(SimpleRegionStorage var1, CompoundTag var2) {
         return var1.upgradeChunkTag(var2, 1945);
      }

      PoiUpgrader() {
         super(DataFixTypes.POI_CHUNK, "poi", WorldUpgrader.STATUS_UPGRADING_POI, WorldUpgrader.STATUS_FINISHED_POI);
      }
   }

   abstract class SimpleRegionStorageUpgrader extends WorldUpgrader.AbstractUpgrader<SimpleRegionStorage> {
      protected SimpleRegionStorage createStorage(RegionStorageInfo arg0_mb021fab05223556f, Path arg1_mb021fab05223556f) {
         return WorldUpgrader.this.recreateRegionFiles
            ? new RecreatingSimpleRegionStorage(
               arg0_mb021fab05223556f.withTypeSuffix("source"),
               arg1_mb021fab05223556f,
               arg0_mb021fab05223556f.withTypeSuffix("target"),
               WorldUpgrader.resolveRecreateDirectory(arg1_mb021fab05223556f),
               WorldUpgrader.this.dataFixer,
               true,
               this.dataFixType
            )
            : new SimpleRegionStorage(arg0_mb021fab05223556f, arg1_mb021fab05223556f, WorldUpgrader.this.dataFixer, true, this.dataFixType);
      }

      protected abstract CompoundTag upgradeTag(SimpleRegionStorage var1, CompoundTag var2);

      protected boolean tryProcessOnePosition(
         SimpleRegionStorage arg0_mc8f418d79e7d351f, ChunkPos arg1_mc8f418d79e7d351f, ResourceKey<Level> arg2_mc8f418d79e7d351f
      ) {
         CompoundTag local4_1_mc8f418d79e7d351f = arg0_mc8f418d79e7d351f.read(arg1_mc8f418d79e7d351f).join().orElse(null);
         if (local4_1_mc8f418d79e7d351f != null) {
            int local5_2_mc8f418d79e7d351f = ChunkStorage.getVersion(local4_1_mc8f418d79e7d351f);
            CompoundTag local6_3_mc8f418d79e7d351f = this.upgradeTag(arg0_mc8f418d79e7d351f, local4_1_mc8f418d79e7d351f);
            boolean local7_6_mc8f418d79e7d351f = local5_2_mc8f418d79e7d351f < SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            if (local7_6_mc8f418d79e7d351f || WorldUpgrader.this.recreateRegionFiles) {
               if (this.previousWriteFuture != null) {
                  this.previousWriteFuture.join();
               }

               this.previousWriteFuture = arg0_mc8f418d79e7d351f.write(arg1_mc8f418d79e7d351f, local6_3_mc8f418d79e7d351f);
               return true;
            }
         }

         return false;
      }

      SimpleRegionStorageUpgrader(
         DataFixTypes arg1_me5557e63a7e91dd3, String arg2_me5557e63a7e91dd3, Component arg3_me5557e63a7e91dd3, Component arg4_me5557e63a7e91dd3
      ) {
         super(arg1_me5557e63a7e91dd3, arg2_me5557e63a7e91dd3, arg2_me5557e63a7e91dd3, arg3_me5557e63a7e91dd3, arg4_me5557e63a7e91dd3);
      }
   }
}
