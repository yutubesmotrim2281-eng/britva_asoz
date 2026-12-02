package net.minecraft.world.level.storage;

import com.google.common.collect.Iterables;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class DimensionDataStorage implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<String, Optional<SavedData>> cache = new HashMap<>();
   private final DataFixer fixerUpper;
   private final HolderLookup.Provider registries;
   private final Path dataFolder;
   private CompletableFuture<?> pendingWriteFuture = CompletableFuture.completedFuture(null);

   public void saveAndJoin() {
      this.scheduleSave().join();
   }

   private static void tryWrite(Path arg0_md47bb1d1a48bc9a6, CompoundTag arg1_md47bb1d1a48bc9a6) {
      try {
         NbtIo.writeCompressed(arg1_md47bb1d1a48bc9a6, arg0_md47bb1d1a48bc9a6);
      } catch (IOException local2_3_md47bb1d1a48bc9a6) {
         LOGGER.error("Could not save data to {}", arg0_md47bb1d1a48bc9a6.getFileName(), local2_3_md47bb1d1a48bc9a6);
      }
   }

   private Path getDataFile(String arg0_m9936a019efd21742) {
      return this.dataFolder.resolve(arg0_m9936a019efd21742 + ".dat");
   }

   @Nullable
   private <T extends SavedData> T readSavedData(
      BiFunction<CompoundTag, HolderLookup.Provider, T> arg0_m59b069ff30d2ee96, DataFixTypes arg1_m59b069ff30d2ee96, String arg2_m59b069ff30d2ee96
   ) {
      try {
         Path local4_1_m59b069ff30d2ee96 = this.getDataFile(arg2_m59b069ff30d2ee96);
         if (Files.exists(local4_1_m59b069ff30d2ee96)) {
            CompoundTag local5_2_m59b069ff30d2ee96 = this.readTagFromDisk(
               arg2_m59b069ff30d2ee96, arg1_m59b069ff30d2ee96, SharedConstants.getCurrentVersion().getDataVersion().getVersion()
            );
            return arg0_m59b069ff30d2ee96.apply(local5_2_m59b069ff30d2ee96.getCompound("data"), this.registries);
         }
      } catch (Exception local4_6_m59b069ff30d2ee96) {
         LOGGER.error("Error loading saved data: {}", arg2_m59b069ff30d2ee96, local4_6_m59b069ff30d2ee96);
      }

      return null;
   }

   public CompoundTag readTagFromDisk(String arg0_m0b41cfb39f820088, DataFixTypes arg1_m0b41cfb39f820088, int arg2_m0b41cfb39f820088) throws IOException {
      try (
         InputStream local5_1_m0b41cfb39f820088 = Files.newInputStream(this.getDataFile(arg0_m0b41cfb39f820088));
         PushbackInputStream local6_2_m0b41cfb39f820088 = new PushbackInputStream(new FastBufferedInputStream(local5_1_m0b41cfb39f820088), 2);
      ) {
         CompoundTag local7_3_m0b41cfb39f820088;
         if (this.isGzip(local6_2_m0b41cfb39f820088)) {
            local7_3_m0b41cfb39f820088 = NbtIo.readCompressed(local6_2_m0b41cfb39f820088, NbtAccounter.unlimitedHeap());
         } else {
            try (DataInputStream local8_5_m0b41cfb39f820088 = new DataInputStream(local6_2_m0b41cfb39f820088)) {
               local7_3_m0b41cfb39f820088 = NbtIo.read(local8_5_m0b41cfb39f820088);
            }
         }

         int local8_13_m0b41cfb39f820088 = NbtUtils.getDataVersion(local7_3_m0b41cfb39f820088, 1343);
         return arg1_m0b41cfb39f820088.update(this.fixerUpper, local7_3_m0b41cfb39f820088, local8_13_m0b41cfb39f820088, arg2_m0b41cfb39f820088);
      }
   }

   public CompletableFuture<?> scheduleSave() {
      Map<Path, CompoundTag> local1_1_m6c5214a55993ae8f = this.collectDirtyTagsToSave();
      if (local1_1_m6c5214a55993ae8f.isEmpty()) {
         return CompletableFuture.completedFuture(null);
      }

      int local2_3_m6c5214a55993ae8f = Util.maxAllowedExecutorThreads();
      int local3_4_m6c5214a55993ae8f = local1_1_m6c5214a55993ae8f.size();
      if (local3_4_m6c5214a55993ae8f > local2_3_m6c5214a55993ae8f) {
         this.pendingWriteFuture = this.pendingWriteFuture
            .thenCompose(
               arg3_m2fcafb5b8c35a11b -> {
                  List<CompletableFuture<?>> local4_1_m2fcafb5b8c35a11b = new ArrayList<>(local2_3_m6c5214a55993ae8f);
                  int local5_2_m2fcafb5b8c35a11b = Mth.positiveCeilDiv(local3_4_m6c5214a55993ae8f, local2_3_m6c5214a55993ae8f);

                  for (List<Entry<Path, CompoundTag>> local7_4_m2fcafb5b8c35a11b : Iterables.partition(
                     local1_1_m6c5214a55993ae8f.entrySet(), local5_2_m2fcafb5b8c35a11b
                  )) {
                     local4_1_m2fcafb5b8c35a11b.add(CompletableFuture.runAsync(() -> {
                        for (Entry<Path, CompoundTag> local2_2_m3befd9b171c6d007 : local7_4_m2fcafb5b8c35a11b) {
                           tryWrite(local2_2_m3befd9b171c6d007.getKey(), local2_2_m3befd9b171c6d007.getValue());
                        }
                     }, Util.ioPool()));
                  }

                  return CompletableFuture.allOf(local4_1_m2fcafb5b8c35a11b.toArray(CompletableFuture[]::new));
               }
            );
      } else {
         this.pendingWriteFuture = this.pendingWriteFuture
            .thenCompose(
               arg1_mf372e5535b09fcf0 -> CompletableFuture.allOf(
                  local1_1_m6c5214a55993ae8f.entrySet()
                     .stream()
                     .map(
                        arg0_mf1161bec652bc758 -> CompletableFuture.runAsync(
                           () -> tryWrite(arg0_mf1161bec652bc758.getKey(), arg0_mf1161bec652bc758.getValue()), Util.ioPool()
                        )
                     )
                     .toArray(CompletableFuture[]::new)
               )
            );
      }

      return this.pendingWriteFuture;
   }

   @Nullable
   public <T extends SavedData> T get(SavedData.Factory<T> arg0_m9d5620c886b4e195, String arg1_m9d5620c886b4e195) {
      Optional<SavedData> local3_1_m9d5620c886b4e195 = this.cache.get(arg1_m9d5620c886b4e195);
      if (local3_1_m9d5620c886b4e195 == null) {
         local3_1_m9d5620c886b4e195 = Optional.ofNullable(
            this.readSavedData(arg0_m9d5620c886b4e195.deserializer(), arg0_m9d5620c886b4e195.type(), arg1_m9d5620c886b4e195)
         );
         this.cache.put(arg1_m9d5620c886b4e195, local3_1_m9d5620c886b4e195);
      }

      return (T)local3_1_m9d5620c886b4e195.orElse(null);
   }

   public DimensionDataStorage(Path arg0_m573e484d0ece4052, DataFixer arg1_m573e484d0ece4052, HolderLookup.Provider arg2_m573e484d0ece4052) {
      this.fixerUpper = arg1_m573e484d0ece4052;
      this.dataFolder = arg0_m573e484d0ece4052;
      this.registries = arg2_m573e484d0ece4052;
   }

   private boolean isGzip(PushbackInputStream arg0_me9c167e86b8d6bf3) throws IOException {
      byte[] local2_1_me9c167e86b8d6bf3 = new byte[2];
      boolean local3_2_me9c167e86b8d6bf3 = false;
      int local4_3_me9c167e86b8d6bf3 = arg0_me9c167e86b8d6bf3.read(local2_1_me9c167e86b8d6bf3, 0, 2);
      if (local4_3_me9c167e86b8d6bf3 == 2) {
         int local5_4_me9c167e86b8d6bf3 = (local2_1_me9c167e86b8d6bf3[1] & 255) << 8 | local2_1_me9c167e86b8d6bf3[0] & 255;
         if (local5_4_me9c167e86b8d6bf3 == 35615) {
            local3_2_me9c167e86b8d6bf3 = true;
         }
      }

      if (local4_3_me9c167e86b8d6bf3 != 0) {
         arg0_me9c167e86b8d6bf3.unread(local2_1_me9c167e86b8d6bf3, 0, local4_3_me9c167e86b8d6bf3);
      }

      return local3_2_me9c167e86b8d6bf3;
   }

   public void set(String arg0_m94b39221068b314c, SavedData arg1_m94b39221068b314c) {
      this.cache.put(arg0_m94b39221068b314c, Optional.of(arg1_m94b39221068b314c));
      arg1_m94b39221068b314c.setDirty();
   }

   @Override
   public void close() {
      this.saveAndJoin();
   }

   public <T extends SavedData> T computeIfAbsent(SavedData.Factory<T> arg0_m13845a41029936ae, String arg1_m13845a41029936ae) {
      T local3_1_m13845a41029936ae = this.get(arg0_m13845a41029936ae, arg1_m13845a41029936ae);
      if (local3_1_m13845a41029936ae != null) {
         return local3_1_m13845a41029936ae;
      }

      T local4_3_m13845a41029936ae = (T)arg0_m13845a41029936ae.constructor().get();
      this.set(arg1_m13845a41029936ae, local4_3_m13845a41029936ae);
      return local4_3_m13845a41029936ae;
   }

   private Map<Path, CompoundTag> collectDirtyTagsToSave() {
      Map<Path, CompoundTag> local1_1_mc08c1c195c829f29 = new Object2ObjectArrayMap<>();
      this.cache
         .forEach(
            (arg1_mabeaab3fe36b66ba, arg2_mabeaab3fe36b66ba) -> arg2_mabeaab3fe36b66ba.filter(SavedData::isDirty)
               .ifPresent(
                  arg2_m39b59cdb94d1c4b9 -> local1_1_mc08c1c195c829f29.put(
                     this.getDataFile(arg1_mabeaab3fe36b66ba), arg2_m39b59cdb94d1c4b9.save(this.registries)
                  )
               )
         );
      return local1_1_mc08c1c195c829f29;
   }
}
