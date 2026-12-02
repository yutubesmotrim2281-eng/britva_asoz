package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.OptionalDynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import org.slf4j.Logger;

public class SectionStorage<R, P> implements AutoCloseable {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final String SECTIONS_TAG = "Sections";
   private final SimpleRegionStorage simpleRegionStorage;
   private final Long2ObjectMap<Optional<R>> storage = new Long2ObjectOpenHashMap<>();
   private final LongLinkedOpenHashSet dirtyChunks = new LongLinkedOpenHashSet();
   private final Codec<P> codec;
   private final Function<R, P> packer;
   private final BiFunction<P, Runnable, R> unpacker;
   private final Function<Runnable, R> factory;
   private final RegistryAccess registryAccess;
   private final ChunkIOErrorReporter errorReporter;
   protected final LevelHeightAccessor levelHeightAccessor;
   private final LongSet loadedChunks = new LongOpenHashSet();
   private final Long2ObjectMap<CompletableFuture<Optional<SectionStorage.PackedChunk<P>>>> pendingLoads = new Long2ObjectOpenHashMap<>();
   private final Object loadLock = new Object();

   private CompletableFuture<Optional<SectionStorage.PackedChunk<P>>> tryRead(ChunkPos arg0_m3e6a23e6ac9e75de) {
      RegistryOps<Tag> local2_1_m3e6a23e6ac9e75de = this.registryAccess.createSerializationContext(NbtOps.INSTANCE);
      return this.simpleRegionStorage
         .read(arg0_m3e6a23e6ac9e75de)
         .thenApplyAsync(
            arg1_m66095da8c14a7cce -> arg1_m66095da8c14a7cce.map(
               arg1_mf849db28b3e2b8bd -> SectionStorage.PackedChunk.parse(
                  this.codec, local2_1_m3e6a23e6ac9e75de, arg1_mf849db28b3e2b8bd, this.simpleRegionStorage, this.levelHeightAccessor
               )
            ),
            Util.backgroundExecutor().forName("parseSection")
         )
         .exceptionally(arg1_m411e57024e90b6d4 -> {
            if (arg1_m411e57024e90b6d4 instanceof CompletionException) {
               arg1_m411e57024e90b6d4 = arg1_m411e57024e90b6d4.getCause();
            }

            if (arg1_m411e57024e90b6d4 instanceof IOException local3_2_m411e57024e90b6d4) {
               LOGGER.error("Error reading chunk {} data from disk", arg0_m3e6a23e6ac9e75de, local3_2_m411e57024e90b6d4);
               this.errorReporter.reportChunkLoadFailure(local3_2_m411e57024e90b6d4, this.simpleRegionStorage.storageInfo(), arg0_m3e6a23e6ac9e75de);
               return Optional.empty();
            } else {
               throw new CompletionException(arg1_m411e57024e90b6d4);
            }
         });
   }

   protected Optional<R> getOrLoad(long arg0_m43bf7da254b856ee) {
      if (this.outsideStoredRange(arg0_m43bf7da254b856ee)) {
         return Optional.empty();
      } else {
         Optional<R> local3_2_m43bf7da254b856ee = this.get(arg0_m43bf7da254b856ee);
         if (local3_2_m43bf7da254b856ee != null) {
            return local3_2_m43bf7da254b856ee;
         } else {
            this.unpackChunk(SectionPos.of(arg0_m43bf7da254b856ee).chunk());
            local3_2_m43bf7da254b856ee = this.get(arg0_m43bf7da254b856ee);
            if (local3_2_m43bf7da254b856ee == null) {
               throw (IllegalStateException)Util.pauseInIde(new IllegalStateException());
            } else {
               return local3_2_m43bf7da254b856ee;
            }
         }
      }
   }

   public void flushAll() {
      if (!this.dirtyChunks.isEmpty()) {
         this.dirtyChunks.forEach(arg0_m412f41bca53e67e4 -> this.writeChunk(new ChunkPos(arg0_m412f41bca53e67e4)));
         this.dirtyChunks.clear();
      }
   }

   protected boolean outsideStoredRange(long arg0_m1de56b39a4941b88) {
      int local3_1_m1de56b39a4941b88 = SectionPos.sectionToBlockCoord(SectionPos.y(arg0_m1de56b39a4941b88));
      return this.levelHeightAccessor.isOutsideBuildHeight(local3_1_m1de56b39a4941b88);
   }

   static int getVersion(Dynamic<?> arg0_mbb27051701cc4b8b) {
      return arg0_mbb27051701cc4b8b.get("DataVersion").asInt(1945);
   }

   protected void tick(BooleanSupplier arg0_m475a47245400044c) {
      LongIterator local2_1_m475a47245400044c = this.dirtyChunks.iterator();

      while (local2_1_m475a47245400044c.hasNext() && arg0_m475a47245400044c.getAsBoolean()) {
         ChunkPos local3_2_m475a47245400044c = new ChunkPos(local2_1_m475a47245400044c.nextLong());
         local2_1_m475a47245400044c.remove();
         this.writeChunk(local3_2_m475a47245400044c);
      }

      this.unpackPendingLoads();
   }

   public boolean hasWork() {
      return !this.dirtyChunks.isEmpty();
   }

   private void unpackPendingLoads() {
      synchronized (this.loadLock) {
         Iterator<Entry<CompletableFuture<Optional<SectionStorage.PackedChunk<P>>>>> local2_2_m11a7094fe5d8d64b = Long2ObjectMaps.fastIterator(
            this.pendingLoads
         );

         while (local2_2_m11a7094fe5d8d64b.hasNext()) {
            Entry<CompletableFuture<Optional<SectionStorage.PackedChunk<P>>>> local3_3_m11a7094fe5d8d64b = local2_2_m11a7094fe5d8d64b.next();
            Optional<SectionStorage.PackedChunk<P>> local4_4_m11a7094fe5d8d64b = local3_3_m11a7094fe5d8d64b.getValue().getNow(null);
            if (local4_4_m11a7094fe5d8d64b != null) {
               long local5_5_m11a7094fe5d8d64b = local3_3_m11a7094fe5d8d64b.getLongKey();
               this.unpackChunk(new ChunkPos(local5_5_m11a7094fe5d8d64b), local4_4_m11a7094fe5d8d64b.orElse(null));
               local2_2_m11a7094fe5d8d64b.remove();
               this.loadedChunks.add(local5_5_m11a7094fe5d8d64b);
            }
         }
      }
   }

   protected void setDirty(long arg0_mb687f1045692e540) {
      Optional<R> local3_1_mb687f1045692e540 = this.storage.get(arg0_mb687f1045692e540);
      if (local3_1_mb687f1045692e540 != null && !local3_1_mb687f1045692e540.isEmpty()) {
         this.dirtyChunks.add(ChunkPos.asLong(SectionPos.x(arg0_mb687f1045692e540), SectionPos.z(arg0_mb687f1045692e540)));
      } else {
         LOGGER.warn("No data for position: {}", SectionPos.of(arg0_mb687f1045692e540));
      }
   }

   public SectionStorage(
      SimpleRegionStorage arg0_m24d6fb83cf4ec1cb,
      Codec<P> arg1_m24d6fb83cf4ec1cb,
      Function<R, P> arg2_m24d6fb83cf4ec1cb,
      BiFunction<P, Runnable, R> arg3_m24d6fb83cf4ec1cb,
      Function<Runnable, R> arg4_m24d6fb83cf4ec1cb,
      RegistryAccess arg5_m24d6fb83cf4ec1cb,
      ChunkIOErrorReporter arg6_m24d6fb83cf4ec1cb,
      LevelHeightAccessor arg7_m24d6fb83cf4ec1cb
   ) {
      this.simpleRegionStorage = arg0_m24d6fb83cf4ec1cb;
      this.codec = arg1_m24d6fb83cf4ec1cb;
      this.packer = arg2_m24d6fb83cf4ec1cb;
      this.unpacker = arg3_m24d6fb83cf4ec1cb;
      this.factory = arg4_m24d6fb83cf4ec1cb;
      this.registryAccess = arg5_m24d6fb83cf4ec1cb;
      this.errorReporter = arg6_m24d6fb83cf4ec1cb;
      this.levelHeightAccessor = arg7_m24d6fb83cf4ec1cb;
   }

   public void flush(ChunkPos arg0_mba7e32293a1bf869) {
      if (this.dirtyChunks.remove(arg0_mba7e32293a1bf869.toLong())) {
         this.writeChunk(arg0_mba7e32293a1bf869);
      }
   }

   private void unpackChunk(ChunkPos arg0_mdd1db3b84b409846) {
      long local2_1_mdd1db3b84b409846 = arg0_mdd1db3b84b409846.toLong();
      CompletableFuture<Optional<SectionStorage.PackedChunk<P>>> local4_5_mdd1db3b84b409846;
      synchronized (this.loadLock) {
         if (!this.loadedChunks.add(local2_1_mdd1db3b84b409846)) {
            return;
         }

         local4_5_mdd1db3b84b409846 = this.pendingLoads
            .computeIfAbsent(local2_1_mdd1db3b84b409846, arg1_m197f3d83b2dd70f0 -> this.tryRead(arg0_mdd1db3b84b409846));
      }

      this.unpackChunk(arg0_mdd1db3b84b409846, local4_5_mdd1db3b84b409846.join().orElse(null));
      synchronized (this.loadLock) {
         this.pendingLoads.remove(local2_1_mdd1db3b84b409846);
      }
   }

   protected R getOrCreate(long arg0_m1a0886805ebeb545) {
      if (this.outsideStoredRange(arg0_m1a0886805ebeb545)) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("sectionPos out of bounds"));
      }

      Optional<R> local3_2_m1a0886805ebeb545 = this.getOrLoad(arg0_m1a0886805ebeb545);
      if (local3_2_m1a0886805ebeb545.isPresent()) {
         return local3_2_m1a0886805ebeb545.get();
      }

      R local4_4_m1a0886805ebeb545 = this.factory.apply(() -> this.setDirty(arg0_m1a0886805ebeb545));
      this.storage.put(arg0_m1a0886805ebeb545, Optional.of(local4_4_m1a0886805ebeb545));
      return local4_4_m1a0886805ebeb545;
   }

   private void writeChunk(ChunkPos arg0_m99ca796af2dfaf6d) {
      RegistryOps<Tag> local2_1_m99ca796af2dfaf6d = this.registryAccess.createSerializationContext(NbtOps.INSTANCE);
      Dynamic<Tag> local3_2_m99ca796af2dfaf6d = this.writeChunk(arg0_m99ca796af2dfaf6d, local2_1_m99ca796af2dfaf6d);
      Tag local4_3_m99ca796af2dfaf6d = local3_2_m99ca796af2dfaf6d.getValue();
      if (local4_3_m99ca796af2dfaf6d instanceof CompoundTag) {
         this.simpleRegionStorage.write(arg0_m99ca796af2dfaf6d, (CompoundTag)local4_3_m99ca796af2dfaf6d).exceptionally(arg1_m9202dc3f796e0263 -> {
            this.errorReporter.reportChunkSaveFailure(arg1_m9202dc3f796e0263, this.simpleRegionStorage.storageInfo(), arg0_m99ca796af2dfaf6d);
            return null;
         });
      } else {
         LOGGER.error("Expected compound tag, got {}", local4_3_m99ca796af2dfaf6d);
      }
   }

   public CompletableFuture<?> prefetch(ChunkPos arg0_m19626c3a97edaba2) {
      synchronized (this.loadLock) {
         long local3_2_m19626c3a97edaba2 = arg0_m19626c3a97edaba2.toLong();
         return this.loadedChunks.contains(local3_2_m19626c3a97edaba2)
            ? CompletableFuture.completedFuture(null)
            : this.pendingLoads.computeIfAbsent(local3_2_m19626c3a97edaba2, arg1_medf58927a986153e -> this.tryRead(arg0_m19626c3a97edaba2));
      }
   }

   private void unpackChunk(ChunkPos arg0_m1aa235549d26f963, @Nullable SectionStorage.PackedChunk<P> arg1_m1aa235549d26f963) {
      if (arg1_m1aa235549d26f963 == null) {
         for (int local3_1_m1aa235549d26f963 = this.levelHeightAccessor.getMinSectionY();
            local3_1_m1aa235549d26f963 <= this.levelHeightAccessor.getMaxSectionY();
            local3_1_m1aa235549d26f963++
         ) {
            this.storage.put(getKey(arg0_m1aa235549d26f963, local3_1_m1aa235549d26f963), Optional.empty());
         }
      } else {
         boolean local3_4_m1aa235549d26f963 = arg1_m1aa235549d26f963.versionChanged();

         for (int local4_5_m1aa235549d26f963 = this.levelHeightAccessor.getMinSectionY();
            local4_5_m1aa235549d26f963 <= this.levelHeightAccessor.getMaxSectionY();
            local4_5_m1aa235549d26f963++
         ) {
            long local5_6_m1aa235549d26f963 = getKey(arg0_m1aa235549d26f963, local4_5_m1aa235549d26f963);
            Optional<R> local7_7_m1aa235549d26f963 = Optional.ofNullable(arg1_m1aa235549d26f963.sectionsByY.get(local4_5_m1aa235549d26f963))
               .map(arg1_mb0d78256ec37feee -> this.unpacker.apply((P)arg1_mb0d78256ec37feee, () -> this.setDirty(local5_6_m1aa235549d26f963)));
            this.storage.put(local5_6_m1aa235549d26f963, local7_7_m1aa235549d26f963);
            local7_7_m1aa235549d26f963.ifPresent(arg2_mafd5420ca434a4ca -> {
               this.onSectionLoad(local5_6_m1aa235549d26f963);
               if (local3_4_m1aa235549d26f963) {
                  this.setDirty(local5_6_m1aa235549d26f963);
               }
            });
         }
      }
   }

   private static long getKey(ChunkPos arg0_m2f89f108ec0a251d, int arg1_m2f89f108ec0a251d) {
      return SectionPos.asLong(arg0_m2f89f108ec0a251d.x, arg1_m2f89f108ec0a251d, arg0_m2f89f108ec0a251d.z);
   }

   @Nullable
   protected Optional<R> get(long arg0_m4f884aca122b9c8f) {
      return this.storage.get(arg0_m4f884aca122b9c8f);
   }

   protected void onSectionLoad(long arg0_mf09e4c664ef572e5) {
   }

   private <T> Dynamic<T> writeChunk(ChunkPos arg0_m31bfa8d8e4b86601, DynamicOps<T> arg1_m31bfa8d8e4b86601) {
      Map<T, T> local3_1_m31bfa8d8e4b86601 = Maps.newHashMap();

      for (int local4_2_m31bfa8d8e4b86601 = this.levelHeightAccessor.getMinSectionY();
         local4_2_m31bfa8d8e4b86601 <= this.levelHeightAccessor.getMaxSectionY();
         local4_2_m31bfa8d8e4b86601++
      ) {
         long local5_3_m31bfa8d8e4b86601 = getKey(arg0_m31bfa8d8e4b86601, local4_2_m31bfa8d8e4b86601);
         Optional<R> local7_4_m31bfa8d8e4b86601 = this.storage.get(local5_3_m31bfa8d8e4b86601);
         if (local7_4_m31bfa8d8e4b86601 != null && !local7_4_m31bfa8d8e4b86601.isEmpty()) {
            DataResult<T> local8_5_m31bfa8d8e4b86601 = this.codec.encodeStart(arg1_m31bfa8d8e4b86601, this.packer.apply(local7_4_m31bfa8d8e4b86601.get()));
            String local9_6_m31bfa8d8e4b86601 = Integer.toString(local4_2_m31bfa8d8e4b86601);
            local8_5_m31bfa8d8e4b86601.resultOrPartial(LOGGER::error)
               .ifPresent(
                  arg3_mcca92d535ab661dc -> local3_1_m31bfa8d8e4b86601.put(
                     arg1_m31bfa8d8e4b86601.createString(local9_6_m31bfa8d8e4b86601), (T)arg3_mcca92d535ab661dc
                  )
               );
         }
      }

      return new Dynamic<>(
         arg1_m31bfa8d8e4b86601,
         arg1_m31bfa8d8e4b86601.createMap(
            ImmutableMap.of(
               arg1_m31bfa8d8e4b86601.createString("Sections"),
               arg1_m31bfa8d8e4b86601.createMap(local3_1_m31bfa8d8e4b86601),
               arg1_m31bfa8d8e4b86601.createString("DataVersion"),
               arg1_m31bfa8d8e4b86601.createInt(SharedConstants.getCurrentVersion().getDataVersion().getVersion())
            )
         )
      );
   }

   @Override
   public void close() throws IOException {
      this.simpleRegionStorage.close();
   }

   record PackedChunk<T>(Int2ObjectMap<T> sectionsByY, boolean versionChanged) {
      public static <T> SectionStorage.PackedChunk<T> parse(
         Codec<T> arg0_mb0b24656c9e44697,
         DynamicOps<Tag> arg1_mb0b24656c9e44697,
         Tag arg2_mb0b24656c9e44697,
         SimpleRegionStorage arg3_mb0b24656c9e44697,
         LevelHeightAccessor arg4_mb0b24656c9e44697
      ) {
         Dynamic<Tag> local5_1_mb0b24656c9e44697 = new Dynamic<>(arg1_mb0b24656c9e44697, arg2_mb0b24656c9e44697);
         int local6_2_mb0b24656c9e44697 = SectionStorage.getVersion(local5_1_mb0b24656c9e44697);
         int local7_3_mb0b24656c9e44697 = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
         boolean local8_6_mb0b24656c9e44697 = local6_2_mb0b24656c9e44697 != local7_3_mb0b24656c9e44697;
         Dynamic<Tag> local9_7_mb0b24656c9e44697 = arg3_mb0b24656c9e44697.upgradeChunkTag(local5_1_mb0b24656c9e44697, local6_2_mb0b24656c9e44697);
         OptionalDynamic<Tag> local10_8_mb0b24656c9e44697 = local9_7_mb0b24656c9e44697.get("Sections");
         Int2ObjectMap<T> local11_9_mb0b24656c9e44697 = new Int2ObjectOpenHashMap<>();

         for (int local12_10_mb0b24656c9e44697 = arg4_mb0b24656c9e44697.getMinSectionY();
            local12_10_mb0b24656c9e44697 <= arg4_mb0b24656c9e44697.getMaxSectionY();
            local12_10_mb0b24656c9e44697++
         ) {
            Optional<T> local13_11_mb0b24656c9e44697 = local10_8_mb0b24656c9e44697.get(Integer.toString(local12_10_mb0b24656c9e44697))
               .result()
               .flatMap(
                  arg1_m10042aa154b4eef1 -> arg0_mb0b24656c9e44697.parse((Dynamic<Tag>)arg1_m10042aa154b4eef1).resultOrPartial(SectionStorage.LOGGER::error)
               );
            if (local13_11_mb0b24656c9e44697.isPresent()) {
               local11_9_mb0b24656c9e44697.put(local12_10_mb0b24656c9e44697, local13_11_mb0b24656c9e44697.get());
            }
         }

         return new SectionStorage.PackedChunk<>(local11_9_mb0b24656c9e44697, local8_6_mb0b24656c9e44697);
      }
   }
}
