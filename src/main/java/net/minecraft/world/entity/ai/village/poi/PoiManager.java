package net.minecraft.world.entity.ai.village.poi;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.SectionTracker;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.util.VisibleForDebug;

public class PoiManager extends SectionStorage<PoiSection, PoiSection.Packed> {
   public static final int MAX_VILLAGE_DISTANCE = 6;
   public static final int VILLAGE_SECTION_SIZE = 1;
   private final PoiManager.DistanceTracker distanceTracker;
   private final LongSet loadedChunks = new LongOpenHashSet();

   public Optional<Pair<Holder<PoiType>, BlockPos>> findClosestWithType(
      Predicate<Holder<PoiType>> arg0_m968c0fa89175d3b7,
      BlockPos arg1_m968c0fa89175d3b7,
      int arg2_m968c0fa89175d3b7,
      PoiManager.Occupancy arg3_m968c0fa89175d3b7
   ) {
      return this.getInRange(arg0_m968c0fa89175d3b7, arg1_m968c0fa89175d3b7, arg2_m968c0fa89175d3b7, arg3_m968c0fa89175d3b7)
         .min(Comparator.comparingDouble(arg1_m9ae6c8f66b5a48cc -> arg1_m9ae6c8f66b5a48cc.getPos().distSqr(arg1_m968c0fa89175d3b7)))
         .map(arg0_me4bcdab4cf7ae868 -> Pair.of(arg0_me4bcdab4cf7ae868.getPoiType(), arg0_me4bcdab4cf7ae868.getPos()));
   }

   public Stream<BlockPos> findAll(
      Predicate<Holder<PoiType>> arg0_maf074f11db5508bf,
      Predicate<BlockPos> arg1_maf074f11db5508bf,
      BlockPos arg2_maf074f11db5508bf,
      int arg3_maf074f11db5508bf,
      PoiManager.Occupancy arg4_maf074f11db5508bf
   ) {
      return this.getInRange(arg0_maf074f11db5508bf, arg2_maf074f11db5508bf, arg3_maf074f11db5508bf, arg4_maf074f11db5508bf)
         .map(PoiRecord::getPos)
         .filter(arg1_maf074f11db5508bf);
   }

   public void checkConsistencyWithBlocks(SectionPos arg0_m9ad1ecb3730fa3f2, LevelChunkSection arg1_m9ad1ecb3730fa3f2) {
      Util.ifElse(this.getOrLoad(arg0_m9ad1ecb3730fa3f2.asLong()), arg2_m21829d1f0a4c515e -> arg2_m21829d1f0a4c515e.refresh(arg2_meee7c77adcafcd72 -> {
         if (mayHavePoi(arg1_m9ad1ecb3730fa3f2)) {
            this.updateFromSection(arg1_m9ad1ecb3730fa3f2, arg0_m9ad1ecb3730fa3f2, arg2_meee7c77adcafcd72);
         }
      }), () -> {
         if (mayHavePoi(arg1_m9ad1ecb3730fa3f2)) {
            PoiSection local3_1_m4575b979c9bc025f = this.getOrCreate(arg0_m9ad1ecb3730fa3f2.asLong());
            this.updateFromSection(arg1_m9ad1ecb3730fa3f2, arg0_m9ad1ecb3730fa3f2, local3_1_m4575b979c9bc025f::add);
         }
      });
   }

   public Stream<PoiRecord> getInRange(
      Predicate<Holder<PoiType>> arg0_m73d97e49d06e5c69,
      BlockPos arg1_m73d97e49d06e5c69,
      int arg2_m73d97e49d06e5c69,
      PoiManager.Occupancy arg3_m73d97e49d06e5c69
   ) {
      int local5_1_m73d97e49d06e5c69 = arg2_m73d97e49d06e5c69 * arg2_m73d97e49d06e5c69;
      return this.getInSquare(arg0_m73d97e49d06e5c69, arg1_m73d97e49d06e5c69, arg2_m73d97e49d06e5c69, arg3_m73d97e49d06e5c69)
         .filter(arg2_mb6a756c5552110bc -> arg2_mb6a756c5552110bc.getPos().distSqr(arg1_m73d97e49d06e5c69) <= local5_1_m73d97e49d06e5c69);
   }

   private void updateFromSection(
      LevelChunkSection arg0_mb436d072a0289d98, SectionPos arg1_mb436d072a0289d98, BiConsumer<BlockPos, Holder<PoiType>> arg2_mb436d072a0289d98
   ) {
      arg1_mb436d072a0289d98.blocksInside()
         .forEach(
            arg2_mea02447e8bf99b96 -> {
               BlockState local3_1_mea02447e8bf99b96 = arg0_mb436d072a0289d98.getBlockState(
                  SectionPos.sectionRelative(arg2_mea02447e8bf99b96.getX()),
                  SectionPos.sectionRelative(arg2_mea02447e8bf99b96.getY()),
                  SectionPos.sectionRelative(arg2_mea02447e8bf99b96.getZ())
               );
               PoiTypes.forState(local3_1_mea02447e8bf99b96)
                  .ifPresent(arg2_m1fc2dacdb713d75e -> arg2_mb436d072a0289d98.accept(arg2_mea02447e8bf99b96, (Holder<PoiType>)arg2_m1fc2dacdb713d75e));
            }
         );
   }

   @net.minecraft.util.VisibleForDebug
   public Stream<PoiRecord> getInChunk(
      Predicate<Holder<PoiType>> arg0_m85fdaee5d20b967a, ChunkPos arg1_m85fdaee5d20b967a, PoiManager.Occupancy arg2_m85fdaee5d20b967a
   ) {
      return IntStream.rangeClosed(this.levelHeightAccessor.getMinSectionY(), this.levelHeightAccessor.getMaxSectionY())
         .boxed()
         .map(arg1_me4ad7523c7e97b70 -> this.getOrLoad(SectionPos.of(arg1_m85fdaee5d20b967a, arg1_me4ad7523c7e97b70).asLong()))
         .filter(Optional::isPresent)
         .flatMap(arg2_m01112f6c27bc8a7a -> arg2_m01112f6c27bc8a7a.get().getRecords(arg0_m85fdaee5d20b967a, arg2_m85fdaee5d20b967a));
   }

   public boolean release(BlockPos arg0_m3473f47b51a3975f) {
      return this.getOrLoad(SectionPos.asLong(arg0_m3473f47b51a3975f))
         .map(arg1_m942dfa0d67567475 -> arg1_m942dfa0d67567475.release(arg0_m3473f47b51a3975f))
         .orElseThrow(() -> Util.pauseInIde(new IllegalStateException("POI never registered at " + arg0_m3473f47b51a3975f)));
   }

   public int sectionsToVillage(SectionPos arg0_m256c153a44d9b9aa) {
      this.distanceTracker.runAllUpdates();
      return this.distanceTracker.getLevel(arg0_m256c153a44d9b9aa.asLong());
   }

   public long getCountInRange(
      Predicate<Holder<PoiType>> arg0_m01da9f11c4310290,
      BlockPos arg1_m01da9f11c4310290,
      int arg2_m01da9f11c4310290,
      PoiManager.Occupancy arg3_m01da9f11c4310290
   ) {
      return this.getInRange(arg0_m01da9f11c4310290, arg1_m01da9f11c4310290, arg2_m01da9f11c4310290, arg3_m01da9f11c4310290).count();
   }

   public Optional<BlockPos> findClosest(
      Predicate<Holder<PoiType>> arg0_ma27c754faa40ef7e,
      BlockPos arg1_ma27c754faa40ef7e,
      int arg2_ma27c754faa40ef7e,
      PoiManager.Occupancy arg3_ma27c754faa40ef7e
   ) {
      return this.getInRange(arg0_ma27c754faa40ef7e, arg1_ma27c754faa40ef7e, arg2_ma27c754faa40ef7e, arg3_ma27c754faa40ef7e)
         .map(PoiRecord::getPos)
         .min(Comparator.comparingDouble(arg1_m6e181d6c9bd7b59d -> arg1_m6e181d6c9bd7b59d.distSqr(arg1_ma27c754faa40ef7e)));
   }

   @Override
   public void tick(BooleanSupplier arg0_mcba94b813f74417e) {
      super.tick(arg0_mcba94b813f74417e);
      this.distanceTracker.runAllUpdates();
   }

   public Optional<BlockPos> getRandom(
      Predicate<Holder<PoiType>> arg0_mce8e37e61be6bf1f,
      Predicate<BlockPos> arg1_mce8e37e61be6bf1f,
      PoiManager.Occupancy arg2_mce8e37e61be6bf1f,
      BlockPos arg3_mce8e37e61be6bf1f,
      int arg4_mce8e37e61be6bf1f,
      RandomSource arg5_mce8e37e61be6bf1f
   ) {
      List<PoiRecord> local7_1_mce8e37e61be6bf1f = Util.toShuffledList(
         this.getInRange(arg0_mce8e37e61be6bf1f, arg3_mce8e37e61be6bf1f, arg4_mce8e37e61be6bf1f, arg2_mce8e37e61be6bf1f), arg5_mce8e37e61be6bf1f
      );
      return local7_1_mce8e37e61be6bf1f.stream()
         .filter(arg1_m84fbecd168cd1929 -> arg1_mce8e37e61be6bf1f.test(arg1_m84fbecd168cd1929.getPos()))
         .findFirst()
         .map(PoiRecord::getPos);
   }

   public boolean existsAtPosition(ResourceKey<PoiType> arg0_m40ac2e50ccdbd76e, BlockPos arg1_m40ac2e50ccdbd76e) {
      return this.exists(arg1_m40ac2e50ccdbd76e, arg1_m0774bfa0ecc082ab -> arg1_m0774bfa0ecc082ab.is(arg0_m40ac2e50ccdbd76e));
   }

   public void add(BlockPos arg0_m2139a70978ac5c0e, Holder<PoiType> arg1_m2139a70978ac5c0e) {
      this.getOrCreate(SectionPos.asLong(arg0_m2139a70978ac5c0e)).add(arg0_m2139a70978ac5c0e, arg1_m2139a70978ac5c0e);
   }

   public Stream<Pair<Holder<PoiType>, BlockPos>> findAllClosestFirstWithType(
      Predicate<Holder<PoiType>> arg0_m3411db4ab0a72f89,
      Predicate<BlockPos> arg1_m3411db4ab0a72f89,
      BlockPos arg2_m3411db4ab0a72f89,
      int arg3_m3411db4ab0a72f89,
      PoiManager.Occupancy arg4_m3411db4ab0a72f89
   ) {
      return this.findAllWithType(arg0_m3411db4ab0a72f89, arg1_m3411db4ab0a72f89, arg2_m3411db4ab0a72f89, arg3_m3411db4ab0a72f89, arg4_m3411db4ab0a72f89)
         .sorted(Comparator.comparingDouble(arg1_me5472102fed24036 -> arg1_me5472102fed24036.getSecond().distSqr(arg2_m3411db4ab0a72f89)));
   }

   public Optional<BlockPos> find(
      Predicate<Holder<PoiType>> arg0_m6f67374ba4dcf47a,
      Predicate<BlockPos> arg1_m6f67374ba4dcf47a,
      BlockPos arg2_m6f67374ba4dcf47a,
      int arg3_m6f67374ba4dcf47a,
      PoiManager.Occupancy arg4_m6f67374ba4dcf47a
   ) {
      return this.findAll(arg0_m6f67374ba4dcf47a, arg1_m6f67374ba4dcf47a, arg2_m6f67374ba4dcf47a, arg3_m6f67374ba4dcf47a, arg4_m6f67374ba4dcf47a).findFirst();
   }

   @Deprecated
   @net.minecraft.util.VisibleForDebug
   public int getFreeTickets(BlockPos arg0_m82d916c834114122) {
      return this.getOrLoad(SectionPos.asLong(arg0_m82d916c834114122))
         .map(arg1_m801d8cdaf896f63c -> arg1_m801d8cdaf896f63c.getFreeTickets(arg0_m82d916c834114122))
         .orElse(0);
   }

   public void remove(BlockPos arg0_m7814a17637a8066e) {
      this.getOrLoad(SectionPos.asLong(arg0_m7814a17637a8066e)).ifPresent(arg1_me83bc2bd68c6c530 -> arg1_me83bc2bd68c6c530.remove(arg0_m7814a17637a8066e));
   }

   @Override
   protected void setDirty(long arg0_mc99e3f8ad48fd6f8) {
      super.setDirty(arg0_mc99e3f8ad48fd6f8);
      this.distanceTracker.update(arg0_mc99e3f8ad48fd6f8, this.distanceTracker.getLevelFromSource(arg0_mc99e3f8ad48fd6f8), false);
   }

   boolean isVillageCenter(long arg0_mf0ac67cb55f3677e) {
      Optional<PoiSection> local3_1_mf0ac67cb55f3677e = this.get(arg0_mf0ac67cb55f3677e);
      return local3_1_mf0ac67cb55f3677e == null
         ? false
         : local3_1_mf0ac67cb55f3677e.<Boolean>map(
               arg0_mc224290e3e211881 -> arg0_mc224290e3e211881.getRecords(
                     arg0_m3b07909a25048286 -> arg0_m3b07909a25048286.is(PoiTypeTags.VILLAGE), PoiManager.Occupancy.IS_OCCUPIED
                  )
                  .findAny()
                  .isPresent()
            )
            .orElse(false);
   }

   private static boolean mayHavePoi(LevelChunkSection arg0_mb5433389d2ab5d37) {
      return arg0_mb5433389d2ab5d37.maybeHas(PoiTypes::hasPoi);
   }

   public PoiManager(
      RegionStorageInfo arg0_m0fbebf373ad7cfab,
      Path arg1_m0fbebf373ad7cfab,
      DataFixer arg2_m0fbebf373ad7cfab,
      boolean arg3_m0fbebf373ad7cfab,
      RegistryAccess arg4_m0fbebf373ad7cfab,
      ChunkIOErrorReporter arg5_m0fbebf373ad7cfab,
      LevelHeightAccessor arg6_m0fbebf373ad7cfab
   ) {
      super(
         new SimpleRegionStorage(arg0_m0fbebf373ad7cfab, arg1_m0fbebf373ad7cfab, arg2_m0fbebf373ad7cfab, arg3_m0fbebf373ad7cfab, DataFixTypes.POI_CHUNK),
         PoiSection.Packed.CODEC,
         PoiSection::pack,
         PoiSection.Packed::unpack,
         PoiSection::new,
         arg4_m0fbebf373ad7cfab,
         arg5_m0fbebf373ad7cfab,
         arg6_m0fbebf373ad7cfab
      );
      this.distanceTracker = new PoiManager.DistanceTracker();
   }

   public void ensureLoadedAndValid(LevelReader arg0_mdb47d6dcb361e2f8, BlockPos arg1_mdb47d6dcb361e2f8, int arg2_mdb47d6dcb361e2f8) {
      SectionPos.aroundChunk(
            new ChunkPos(arg1_mdb47d6dcb361e2f8),
            Math.floorDiv(arg2_mdb47d6dcb361e2f8, 16),
            this.levelHeightAccessor.getMinSectionY(),
            this.levelHeightAccessor.getMaxSectionY()
         )
         .map(arg0_me0f760dc0153a02c -> Pair.of(arg0_me0f760dc0153a02c, this.getOrLoad(arg0_me0f760dc0153a02c.asLong())))
         .filter(arg0_m5f6efb5131fecf07 -> !arg0_m5f6efb5131fecf07.getSecond().map(PoiSection::isValid).orElse(false))
         .map(arg0_m3f302acec7096e92 -> arg0_m3f302acec7096e92.getFirst().chunk())
         .filter(arg0_m39b14ef0e9409930 -> this.loadedChunks.add(arg0_m39b14ef0e9409930.toLong()))
         .forEach(arg1_m440f69db4e9e7032 -> arg0_mdb47d6dcb361e2f8.getChunk(arg1_m440f69db4e9e7032.x, arg1_m440f69db4e9e7032.z, ChunkStatus.EMPTY));
   }

   public Stream<PoiRecord> getInSquare(
      Predicate<Holder<PoiType>> arg0_m568de28b050ee88f,
      BlockPos arg1_m568de28b050ee88f,
      int arg2_m568de28b050ee88f,
      PoiManager.Occupancy arg3_m568de28b050ee88f
   ) {
      int local5_1_m568de28b050ee88f = Math.floorDiv(arg2_m568de28b050ee88f, 16) + 1;
      return ChunkPos.rangeClosed(new ChunkPos(arg1_m568de28b050ee88f), local5_1_m568de28b050ee88f)
         .flatMap(arg2_m5bdf5cfb4d1b0ee7 -> this.getInChunk(arg0_m568de28b050ee88f, arg2_m5bdf5cfb4d1b0ee7, arg3_m568de28b050ee88f))
         .filter(
            arg2_m51efdfef211f61de -> {
               BlockPos local3_1_m51efdfef211f61de = arg2_m51efdfef211f61de.getPos();
               return Math.abs(local3_1_m51efdfef211f61de.getX() - arg1_m568de28b050ee88f.getX()) <= arg2_m568de28b050ee88f
                  && Math.abs(local3_1_m51efdfef211f61de.getZ() - arg1_m568de28b050ee88f.getZ()) <= arg2_m568de28b050ee88f;
            }
         );
   }

   public Stream<Pair<Holder<PoiType>, BlockPos>> findAllWithType(
      Predicate<Holder<PoiType>> arg0_m975dcbd40bcbd3c3,
      Predicate<BlockPos> arg1_m975dcbd40bcbd3c3,
      BlockPos arg2_m975dcbd40bcbd3c3,
      int arg3_m975dcbd40bcbd3c3,
      PoiManager.Occupancy arg4_m975dcbd40bcbd3c3
   ) {
      return this.getInRange(arg0_m975dcbd40bcbd3c3, arg2_m975dcbd40bcbd3c3, arg3_m975dcbd40bcbd3c3, arg4_m975dcbd40bcbd3c3)
         .filter(arg1_m408e30ad20938736 -> arg1_m975dcbd40bcbd3c3.test(arg1_m408e30ad20938736.getPos()))
         .map(arg0_m199ad6f0cf9139d0 -> Pair.of(arg0_m199ad6f0cf9139d0.getPoiType(), arg0_m199ad6f0cf9139d0.getPos()));
   }

   public boolean exists(BlockPos arg0_m9ce41e9b3324191f, Predicate<Holder<PoiType>> arg1_m9ce41e9b3324191f) {
      return this.getOrLoad(SectionPos.asLong(arg0_m9ce41e9b3324191f))
         .map(arg2_m9d3678e72d17be6b -> arg2_m9d3678e72d17be6b.exists(arg0_m9ce41e9b3324191f, arg1_m9ce41e9b3324191f))
         .orElse(false);
   }

   public Optional<BlockPos> findClosest(
      Predicate<Holder<PoiType>> arg0_m386c31d21e19bcad,
      Predicate<BlockPos> arg1_m386c31d21e19bcad,
      BlockPos arg2_m386c31d21e19bcad,
      int arg3_m386c31d21e19bcad,
      PoiManager.Occupancy arg4_m386c31d21e19bcad
   ) {
      return this.getInRange(arg0_m386c31d21e19bcad, arg2_m386c31d21e19bcad, arg3_m386c31d21e19bcad, arg4_m386c31d21e19bcad)
         .map(PoiRecord::getPos)
         .filter(arg1_m386c31d21e19bcad)
         .min(Comparator.comparingDouble(arg1_mab365bd21bb0d7e8 -> arg1_mab365bd21bb0d7e8.distSqr(arg2_m386c31d21e19bcad)));
   }

   public Optional<BlockPos> take(
      Predicate<Holder<PoiType>> arg0_m176eb5f7ed624cc7,
      BiPredicate<Holder<PoiType>, BlockPos> arg1_m176eb5f7ed624cc7,
      BlockPos arg2_m176eb5f7ed624cc7,
      int arg3_m176eb5f7ed624cc7
   ) {
      return this.getInRange(arg0_m176eb5f7ed624cc7, arg2_m176eb5f7ed624cc7, arg3_m176eb5f7ed624cc7, PoiManager.Occupancy.HAS_SPACE)
         .filter(arg1_mf8f5820f18d1cf8b -> arg1_m176eb5f7ed624cc7.test(arg1_mf8f5820f18d1cf8b.getPoiType(), arg1_mf8f5820f18d1cf8b.getPos()))
         .findFirst()
         .map(arg0_maaf3eff44c29ce70 -> {
            arg0_maaf3eff44c29ce70.acquireTicket();
            return arg0_maaf3eff44c29ce70.getPos();
         });
   }

   public Optional<Holder<PoiType>> getType(BlockPos arg0_me32cb038266fe2c3) {
      return this.getOrLoad(SectionPos.asLong(arg0_me32cb038266fe2c3))
         .flatMap(arg1_m5f49af5e402d2ce6 -> arg1_m5f49af5e402d2ce6.getType(arg0_me32cb038266fe2c3));
   }

   @Override
   protected void onSectionLoad(long arg0_m173c15d4e6873bc4) {
      this.distanceTracker.update(arg0_m173c15d4e6873bc4, this.distanceTracker.getLevelFromSource(arg0_m173c15d4e6873bc4), false);
   }

   final class DistanceTracker extends SectionTracker {
      private final Long2ByteMap levels = new Long2ByteOpenHashMap();

      @Override
      protected int getLevel(long arg0_me06ee408a503e0b9) {
         return this.levels.get(arg0_me06ee408a503e0b9);
      }

      @Override
      protected void setLevel(long arg0_m3ab32032dc56c0a9, int arg1_m3ab32032dc56c0a9) {
         if (arg1_m3ab32032dc56c0a9 > 6) {
            this.levels.remove(arg0_m3ab32032dc56c0a9);
         } else {
            this.levels.put(arg0_m3ab32032dc56c0a9, (byte)arg1_m3ab32032dc56c0a9);
         }
      }

      @Override
      protected int getLevelFromSource(long arg0_mb0e4556111eff9a5) {
         return PoiManager.this.isVillageCenter(arg0_mb0e4556111eff9a5) ? 0 : 7;
      }

      public void runAllUpdates() {
         super.runUpdates(Integer.MAX_VALUE);
      }

      protected DistanceTracker() {
         super(7, 16, 256);
         this.levels.defaultReturnValue((byte)7);
      }
   }

   public enum Occupancy {
      HAS_SPACE(PoiRecord::hasSpace),
      IS_OCCUPIED(PoiRecord::isOccupied),
      ANY(var0 -> true);

      private final Predicate<? super PoiRecord> test;

      Occupancy(Predicate<? super PoiRecord> var3) {
         this.test = var3;
      }

      public Predicate<? super PoiRecord> getTest() {
         return this.test;
      }
   }
}
