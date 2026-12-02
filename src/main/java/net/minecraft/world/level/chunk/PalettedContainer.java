package net.minecraft.world.level.chunk;

import baritone.utils.accessor.IPalettedContainer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.util.ZeroBitStorage;

public class PalettedContainer<T> implements PaletteResize<T>, IPalettedContainer<T>, PalettedContainerRO<T> {
   private static final int MIN_PALETTE_BITS = 0;
   private final PaletteResize<T> dummyPaletteResize = (arg0_m9fc94d83937f36cf, arg1_m9fc94d83937f36cf) -> 0;
   private final IdMap<T> registry;
   private volatile PalettedContainer.Data<T> data;
   private final PalettedContainer.Strategy strategy;
   private final ThreadingDetector threadingDetector = new ThreadingDetector("PalettedContainer");

   private PalettedContainer.Data<T> createOrReuseData(@Nullable PalettedContainer.Data<T> arg0_mf13280bd317eaff6, int arg1_mf13280bd317eaff6) {
      PalettedContainer.Configuration<T> local3_1_mf13280bd317eaff6 = this.strategy.getConfiguration(this.registry, arg1_mf13280bd317eaff6);
      return arg0_mf13280bd317eaff6 != null && local3_1_mf13280bd317eaff6.equals(arg0_mf13280bd317eaff6.configuration())
         ? arg0_mf13280bd317eaff6
         : local3_1_mf13280bd317eaff6.createData(this.registry, this, this.strategy.size());
   }

   private void set(int arg0_m990148b2b78cb0dc, T arg1_m990148b2b78cb0dc) {
      int local3_1_m990148b2b78cb0dc = this.data.palette.idFor(arg1_m990148b2b78cb0dc);
      this.data.storage.set(arg0_m990148b2b78cb0dc, local3_1_m990148b2b78cb0dc);
   }

   public void set(int arg0_m63b68596d992ef16, int arg1_m63b68596d992ef16, int arg2_m63b68596d992ef16, T arg3_m63b68596d992ef16) {
      this.acquire();

      try {
         this.set(this.strategy.getIndex(arg0_m63b68596d992ef16, arg1_m63b68596d992ef16, arg2_m63b68596d992ef16), arg3_m63b68596d992ef16);
      } finally {
         this.release();
      }
   }

   private T getAndSet(int arg0_m4e30e2c8a9cdeec4, T arg1_m4e30e2c8a9cdeec4) {
      int local3_1_m4e30e2c8a9cdeec4 = this.data.palette.idFor(arg1_m4e30e2c8a9cdeec4);
      int local4_2_m4e30e2c8a9cdeec4 = this.data.storage.getAndSet(arg0_m4e30e2c8a9cdeec4, local3_1_m4e30e2c8a9cdeec4);
      return this.data.palette.valueFor(local4_2_m4e30e2c8a9cdeec4);
   }

   @Override
   public Palette<T> getPalette() {
      return this.data.palette();
   }

   public void acquire() {
      this.threadingDetector.checkAndLock();
   }

   public void read(FriendlyByteBuf arg0_m23c09e808759014c) {
      this.acquire();

      try {
         int local2_2_m23c09e808759014c = arg0_m23c09e808759014c.readByte();
         PalettedContainer.Data<T> local3_3_m23c09e808759014c = this.createOrReuseData(this.data, local2_2_m23c09e808759014c);
         local3_3_m23c09e808759014c.palette.read(arg0_m23c09e808759014c);
         arg0_m23c09e808759014c.readLongArray(local3_3_m23c09e808759014c.storage.getRaw());
         this.data = local3_3_m23c09e808759014c;
      } finally {
         this.release();
      }
   }

   public static <T> Codec<PalettedContainer<T>> codecRW(
      IdMap<T> arg0_m960fbd8342879af0, Codec<T> arg1_m960fbd8342879af0, PalettedContainer.Strategy arg2_m960fbd8342879af0, T arg3_m960fbd8342879af0
   ) {
      PalettedContainerRO.Unpacker<T, PalettedContainer<T>> local4_1_m960fbd8342879af0 = PalettedContainer::unpack;
      return codec(arg0_m960fbd8342879af0, arg1_m960fbd8342879af0, arg2_m960fbd8342879af0, arg3_m960fbd8342879af0, local4_1_m960fbd8342879af0);
   }

   private PalettedContainer(PalettedContainer<T> arg0_m346d97fb53ffdf51) {
      this.registry = arg0_m346d97fb53ffdf51.registry;
      this.strategy = arg0_m346d97fb53ffdf51.strategy;
      this.data = arg0_m346d97fb53ffdf51.data.copy(this);
   }

   @Override
   public PalettedContainerRO.PackedData<T> pack(IdMap<T> arg0_m34501cf1a4509a62, PalettedContainer.Strategy arg1_m34501cf1a4509a62) {
      this.acquire();

      PalettedContainerRO.PackedData local3_10_m34501cf1a4509a62;
      try {
         HashMapPalette<T> local4_2_m34501cf1a4509a62 = new HashMapPalette<>(arg0_m34501cf1a4509a62, this.data.storage.getBits(), this.dummyPaletteResize);
         int local5_3_m34501cf1a4509a62 = arg1_m34501cf1a4509a62.size();
         int[] local6_4_m34501cf1a4509a62 = new int[local5_3_m34501cf1a4509a62];
         this.data.storage.unpack(local6_4_m34501cf1a4509a62);
         swapPalette(local6_4_m34501cf1a4509a62, arg1_mcb003e86689c56ba -> local4_2_m34501cf1a4509a62.idFor(this.data.palette.valueFor(arg1_mcb003e86689c56ba)));
         int local7_5_m34501cf1a4509a62 = arg1_m34501cf1a4509a62.calculateBitsForSerialization(arg0_m34501cf1a4509a62, local4_2_m34501cf1a4509a62.getSize());
         Optional<LongStream> local8_7_m34501cf1a4509a62;
         if (local7_5_m34501cf1a4509a62 != 0) {
            SimpleBitStorage local9_6_m34501cf1a4509a62 = new SimpleBitStorage(
               local7_5_m34501cf1a4509a62, local5_3_m34501cf1a4509a62, local6_4_m34501cf1a4509a62
            );
            local8_7_m34501cf1a4509a62 = Optional.of(Arrays.stream(local9_6_m34501cf1a4509a62.getRaw()));
         } else {
            local8_7_m34501cf1a4509a62 = Optional.empty();
         }

         local3_10_m34501cf1a4509a62 = new PalettedContainerRO.PackedData<>(local4_2_m34501cf1a4509a62.getEntries(), local8_7_m34501cf1a4509a62);
      } finally {
         this.release();
      }

      return local3_10_m34501cf1a4509a62;
   }

   private PalettedContainer(
      IdMap<T> arg0_m0b161ed031911f53, PalettedContainer.Strategy arg1_m0b161ed031911f53, PalettedContainer.Data<T> arg2_m0b161ed031911f53
   ) {
      this.registry = arg0_m0b161ed031911f53;
      this.strategy = arg1_m0b161ed031911f53;
      this.data = arg2_m0b161ed031911f53;
   }

   @Override
   public int getSerializedSize() {
      return this.data.getSerializedSize();
   }

   @Override
   public void count(PalettedContainer.CountConsumer<T> arg0_mb62aaf2de10cd64c) {
      if (this.data.palette.getSize() == 1) {
         arg0_mb62aaf2de10cd64c.accept(this.data.palette.valueFor(0), this.data.storage.getSize());
      } else {
         Int2IntOpenHashMap local2_2_mb62aaf2de10cd64c = new Int2IntOpenHashMap();
         this.data.storage.getAll(arg1_ma4360eb75168fda4 -> local2_2_mb62aaf2de10cd64c.addTo(arg1_ma4360eb75168fda4, 1));
         local2_2_mb62aaf2de10cd64c.int2IntEntrySet()
            .forEach(
               arg1_mf854830061d6eee8 -> arg0_mb62aaf2de10cd64c.accept(
                  this.data.palette.valueFor(arg1_mf854830061d6eee8.getIntKey()), arg1_mf854830061d6eee8.getIntValue()
               )
            );
      }
   }

   public PalettedContainer(
      IdMap<T> arg0_me7adcddf5c8d6977,
      PalettedContainer.Strategy arg1_me7adcddf5c8d6977,
      PalettedContainer.Configuration<T> arg2_me7adcddf5c8d6977,
      BitStorage arg3_me7adcddf5c8d6977,
      List<T> arg4_me7adcddf5c8d6977
   ) {
      this.registry = arg0_me7adcddf5c8d6977;
      this.strategy = arg1_me7adcddf5c8d6977;
      this.data = new PalettedContainer.Data<>(
         arg2_me7adcddf5c8d6977,
         arg3_me7adcddf5c8d6977,
         arg2_me7adcddf5c8d6977.factory().create(arg2_me7adcddf5c8d6977.bits(), arg0_me7adcddf5c8d6977, this, arg4_me7adcddf5c8d6977)
      );
   }

   public T getAndSetUnchecked(int arg0_mee76e0c292ec2554, int arg1_mee76e0c292ec2554, int arg2_mee76e0c292ec2554, T arg3_mee76e0c292ec2554) {
      return this.getAndSet(this.strategy.getIndex(arg0_mee76e0c292ec2554, arg1_mee76e0c292ec2554, arg2_mee76e0c292ec2554), arg3_mee76e0c292ec2554);
   }

   public T getAndSet(int arg0_md1dab446d8663b08, int arg1_md1dab446d8663b08, int arg2_md1dab446d8663b08, T arg3_md1dab446d8663b08) {
      this.acquire();

      Object local5_2_md1dab446d8663b08;
      try {
         local5_2_md1dab446d8663b08 = this.getAndSet(
            this.strategy.getIndex(arg0_md1dab446d8663b08, arg1_md1dab446d8663b08, arg2_md1dab446d8663b08), arg3_md1dab446d8663b08
         );
      } finally {
         this.release();
      }

      return (T)local5_2_md1dab446d8663b08;
   }

   @Override
   public boolean maybeHas(Predicate<T> arg0_m719db20fa7f0c8d5) {
      return this.data.palette.maybeHas(arg0_m719db20fa7f0c8d5);
   }

   @Override
   public void getAll(Consumer<T> arg0_mb20b16807e6a46d9) {
      Palette<T> local2_1_mb20b16807e6a46d9 = this.data.palette();
      IntSet local3_2_mb20b16807e6a46d9 = new IntArraySet();
      this.data.storage.getAll(local3_2_mb20b16807e6a46d9::add);
      local3_2_mb20b16807e6a46d9.forEach(arg2_m5f6a2d930f4cdf81 -> arg0_mb20b16807e6a46d9.accept(local2_1_mb20b16807e6a46d9.valueFor(arg2_m5f6a2d930f4cdf81)));
   }

   @Override
   public PalettedContainer<T> recreate() {
      return new PalettedContainer<>(this.registry, this.data.palette.valueFor(0), this.strategy);
   }

   public static <T> Codec<PalettedContainerRO<T>> codecRO(
      IdMap<T> arg0_m49712e443700f506, Codec<T> arg1_m49712e443700f506, PalettedContainer.Strategy arg2_m49712e443700f506, T arg3_m49712e443700f506
   ) {
      PalettedContainerRO.Unpacker<T, PalettedContainerRO<T>> local4_1_m49712e443700f506 = (arg0_m303aa1f9419cb4bf, arg1_m303aa1f9419cb4bf, arg2_m303aa1f9419cb4bf) -> unpack(
            arg0_m303aa1f9419cb4bf, arg1_m303aa1f9419cb4bf, arg2_m303aa1f9419cb4bf
         )
         .map(arg0_m6cbc606241732175 -> (PalettedContainerRO<T>)arg0_m6cbc606241732175);
      return codec(arg0_m49712e443700f506, arg1_m49712e443700f506, arg2_m49712e443700f506, arg3_m49712e443700f506, local4_1_m49712e443700f506);
   }

   private static <T, C extends PalettedContainerRO<T>> Codec<C> codec(
      IdMap<T> arg0_m140e05481ec02489,
      Codec<T> arg1_m140e05481ec02489,
      PalettedContainer.Strategy arg2_m140e05481ec02489,
      T arg3_m140e05481ec02489,
      PalettedContainerRO.Unpacker<T, C> arg4_m140e05481ec02489
   ) {
      return RecordCodecBuilder.<PalettedContainerRO.PackedData>create(
            arg2_m69bf1e46f4802c2f -> arg2_m69bf1e46f4802c2f.group(
                  arg1_m140e05481ec02489.mapResult(ExtraCodecs.orElsePartial(arg3_m140e05481ec02489))
                     .listOf()
                     .fieldOf("palette")
                     .forGetter(PalettedContainerRO.PackedData::paletteEntries),
                  Codec.LONG_STREAM.lenientOptionalFieldOf("data").forGetter(PalettedContainerRO.PackedData::storage)
               )
               .apply(arg2_m69bf1e46f4802c2f, PalettedContainerRO.PackedData::new)
         )
         .comapFlatMap(
            arg3_m9445f7da3a621db2 -> arg4_m140e05481ec02489.read(
               arg0_m140e05481ec02489, arg2_m140e05481ec02489, (PalettedContainerRO.PackedData<T>)arg3_m9445f7da3a621db2
            ),
            arg2_m162fe19a83f98449 -> arg2_m162fe19a83f98449.pack(arg0_m140e05481ec02489, arg2_m140e05481ec02489)
         );
   }

   public PalettedContainer(IdMap<T> arg0_m424fc8b2691660e8, T arg1_m424fc8b2691660e8, PalettedContainer.Strategy arg2_m424fc8b2691660e8) {
      this.strategy = arg2_m424fc8b2691660e8;
      this.registry = arg0_m424fc8b2691660e8;
      this.data = this.createOrReuseData(null, 0);
      this.data.palette.idFor(arg1_m424fc8b2691660e8);
   }

   @Override
   public BitStorage getStorage() {
      return this.data.storage();
   }

   @Override
   public int onResize(int arg0_m3e5a2b860b035f7f, T arg1_m3e5a2b860b035f7f) {
      PalettedContainer.Data<T> local3_1_m3e5a2b860b035f7f = this.data;
      PalettedContainer.Data<T> local4_2_m3e5a2b860b035f7f = this.createOrReuseData(local3_1_m3e5a2b860b035f7f, arg0_m3e5a2b860b035f7f);
      local4_2_m3e5a2b860b035f7f.copyFrom(local3_1_m3e5a2b860b035f7f.palette, local3_1_m3e5a2b860b035f7f.storage);
      this.data = local4_2_m3e5a2b860b035f7f;
      return local4_2_m3e5a2b860b035f7f.palette.idFor(arg1_m3e5a2b860b035f7f);
   }

   @Override
   public PalettedContainer<T> copy() {
      return new PalettedContainer<>(this);
   }

   public void release() {
      this.threadingDetector.checkAndUnlock();
   }

   private static <T> DataResult<PalettedContainer<T>> unpack(
      IdMap<T> arg0_mff74875efa2d911f, PalettedContainer.Strategy arg1_mff74875efa2d911f, PalettedContainerRO.PackedData<T> arg2_mff74875efa2d911f
   ) {
      List<T> local3_1_mff74875efa2d911f = arg2_mff74875efa2d911f.paletteEntries();
      int local4_2_mff74875efa2d911f = arg1_mff74875efa2d911f.size();
      int local5_3_mff74875efa2d911f = arg1_mff74875efa2d911f.calculateBitsForSerialization(arg0_mff74875efa2d911f, local3_1_mff74875efa2d911f.size());
      PalettedContainer.Configuration<T> local6_4_mff74875efa2d911f = arg1_mff74875efa2d911f.getConfiguration(
         arg0_mff74875efa2d911f, local5_3_mff74875efa2d911f
      );
      BitStorage local7_5_mff74875efa2d911f;
      if (local5_3_mff74875efa2d911f == 0) {
         local7_5_mff74875efa2d911f = new ZeroBitStorage(local4_2_mff74875efa2d911f);
      } else {
         Optional<LongStream> local8_7_mff74875efa2d911f = arg2_mff74875efa2d911f.storage();
         if (local8_7_mff74875efa2d911f.isEmpty()) {
            return DataResult.error(() -> "Missing values for non-zero storage");
         }

         long[] local9_9_mff74875efa2d911f = local8_7_mff74875efa2d911f.get().toArray();

         try {
            if (local6_4_mff74875efa2d911f.factory() == PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY) {
               Palette<T> local10_10_mff74875efa2d911f = new HashMapPalette<>(
                  arg0_mff74875efa2d911f, local5_3_mff74875efa2d911f, (arg0_mc78dbe097981aa89, arg1_mc78dbe097981aa89) -> 0, local3_1_mff74875efa2d911f
               );
               SimpleBitStorage local11_11_mff74875efa2d911f = new SimpleBitStorage(
                  local5_3_mff74875efa2d911f, local4_2_mff74875efa2d911f, local9_9_mff74875efa2d911f
               );
               int[] local12_12_mff74875efa2d911f = new int[local4_2_mff74875efa2d911f];
               local11_11_mff74875efa2d911f.unpack(local12_12_mff74875efa2d911f);
               swapPalette(
                  local12_12_mff74875efa2d911f,
                  arg2_m46542c048196d03e -> arg0_mff74875efa2d911f.getId(local10_10_mff74875efa2d911f.valueFor(arg2_m46542c048196d03e))
               );
               local7_5_mff74875efa2d911f = new SimpleBitStorage(local6_4_mff74875efa2d911f.bits(), local4_2_mff74875efa2d911f, local12_12_mff74875efa2d911f);
            } else {
               local7_5_mff74875efa2d911f = new SimpleBitStorage(local6_4_mff74875efa2d911f.bits(), local4_2_mff74875efa2d911f, local9_9_mff74875efa2d911f);
            }
         } catch (SimpleBitStorage.InitializationException local10_17_mff74875efa2d911f) {
            return DataResult.error(() -> "Failed to read PalettedContainer: " + local10_17_mff74875efa2d911f.getMessage());
         }
      }

      return DataResult.success(
         new PalettedContainer<>(
            arg0_mff74875efa2d911f, arg1_mff74875efa2d911f, local6_4_mff74875efa2d911f, local7_5_mff74875efa2d911f, local3_1_mff74875efa2d911f
         )
      );
   }

   @Override
   public T get(int arg0_mf4f15ba202393cd7, int arg1_mf4f15ba202393cd7, int arg2_mf4f15ba202393cd7) {
      return this.get(this.strategy.getIndex(arg0_mf4f15ba202393cd7, arg1_mf4f15ba202393cd7, arg2_mf4f15ba202393cd7));
   }

   protected T get(int arg0_m2053ccfe45d7a2d0) {
      PalettedContainer.Data<T> local2_1_m2053ccfe45d7a2d0 = this.data;
      return local2_1_m2053ccfe45d7a2d0.palette.valueFor(local2_1_m2053ccfe45d7a2d0.storage.get(arg0_m2053ccfe45d7a2d0));
   }

   private static <T> void swapPalette(int[] arg0_m02ab664387205452, IntUnaryOperator arg1_m02ab664387205452) {
      int local2_1_m02ab664387205452 = -1;
      int local3_2_m02ab664387205452 = -1;

      for (int local4_3_m02ab664387205452 = 0; local4_3_m02ab664387205452 < arg0_m02ab664387205452.length; local4_3_m02ab664387205452++) {
         int local5_4_m02ab664387205452 = arg0_m02ab664387205452[local4_3_m02ab664387205452];
         if (local5_4_m02ab664387205452 != local2_1_m02ab664387205452) {
            local2_1_m02ab664387205452 = local5_4_m02ab664387205452;
            local3_2_m02ab664387205452 = arg1_m02ab664387205452.applyAsInt(local5_4_m02ab664387205452);
         }

         arg0_m02ab664387205452[local4_3_m02ab664387205452] = local3_2_m02ab664387205452;
      }
   }

   @Override
   public void write(FriendlyByteBuf arg0_m2d108251c0022754) {
      this.acquire();

      try {
         this.data.write(arg0_m2d108251c0022754);
      } finally {
         this.release();
      }
   }

   record Configuration<T>(Palette.Factory factory, int bits) {
      public PalettedContainer.Data<T> createData(IdMap<T> arg0_m0db292d15c5aaa6b, PaletteResize<T> arg1_m0db292d15c5aaa6b, int arg2_m0db292d15c5aaa6b) {
         BitStorage local4_3_m0db292d15c5aaa6b = this.bits == 0
            ? new ZeroBitStorage(arg2_m0db292d15c5aaa6b)
            : new SimpleBitStorage(this.bits, arg2_m0db292d15c5aaa6b);
         Palette<T> local5_4_m0db292d15c5aaa6b = this.factory.create(this.bits, arg0_m0db292d15c5aaa6b, arg1_m0db292d15c5aaa6b, List.of());
         return new PalettedContainer.Data<>(this, local4_3_m0db292d15c5aaa6b, local5_4_m0db292d15c5aaa6b);
      }
   }

   @FunctionalInterface
   public interface CountConsumer<T> {
      void accept(T var1, int var2);
   }

   record Data<T>(PalettedContainer.Configuration<T> configuration, BitStorage storage, Palette<T> palette) {
      public void write(FriendlyByteBuf arg0_mdf1cf176954230f5) {
         arg0_mdf1cf176954230f5.writeByte(this.storage.getBits());
         this.palette.write(arg0_mdf1cf176954230f5);
         arg0_mdf1cf176954230f5.writeLongArray(this.storage.getRaw());
      }

      public int getSerializedSize() {
         return 1 + this.palette.getSerializedSize() + VarInt.getByteSize(this.storage.getRaw().length) + this.storage.getRaw().length * 8;
      }

      public void copyFrom(Palette<T> arg0_m2bfc0b49e07e8489, BitStorage arg1_m2bfc0b49e07e8489) {
         for (int local3_1_m2bfc0b49e07e8489 = 0; local3_1_m2bfc0b49e07e8489 < arg1_m2bfc0b49e07e8489.getSize(); local3_1_m2bfc0b49e07e8489++) {
            T local4_2_m2bfc0b49e07e8489 = arg0_m2bfc0b49e07e8489.valueFor(arg1_m2bfc0b49e07e8489.get(local3_1_m2bfc0b49e07e8489));
            this.storage.set(local3_1_m2bfc0b49e07e8489, this.palette.idFor(local4_2_m2bfc0b49e07e8489));
         }
      }

      public PalettedContainer.Data<T> copy(PaletteResize<T> arg0_mc8af874a8dc820ba) {
         return new PalettedContainer.Data<>(this.configuration, this.storage.copy(), this.palette.copy(arg0_mc8af874a8dc820ba));
      }
   }

   public abstract static class Strategy {
      public static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create;
      public static final Palette.Factory LINEAR_PALETTE_FACTORY = LinearPalette::create;
      public static final Palette.Factory HASHMAP_PALETTE_FACTORY = HashMapPalette::create;
      static final Palette.Factory GLOBAL_PALETTE_FACTORY = GlobalPalette::create;
      public static final PalettedContainer.Strategy SECTION_STATES = new PalettedContainer.Strategy(4) {
         @Override
         public <A> PalettedContainer.Configuration<A> getConfiguration(IdMap<A> arg0_m899b7b523d26c66f, int arg1_m899b7b523d26c66f) {
            return switch (arg1_m899b7b523d26c66f) {
               case 0 -> new PalettedContainer.Configuration(SINGLE_VALUE_PALETTE_FACTORY, arg1_m899b7b523d26c66f);
               case 1, 2, 3, 4 -> new PalettedContainer.Configuration(LINEAR_PALETTE_FACTORY, 4);
               case 5, 6, 7, 8 -> new PalettedContainer.Configuration(HASHMAP_PALETTE_FACTORY, arg1_m899b7b523d26c66f);
               default -> new PalettedContainer.Configuration(PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY, Mth.ceillog2(arg0_m899b7b523d26c66f.size()));
            };
         }
      };
      public static final PalettedContainer.Strategy SECTION_BIOMES = new PalettedContainer.Strategy(2) {
         @Override
         public <A> PalettedContainer.Configuration<A> getConfiguration(IdMap<A> arg0_m2145ff3b4bc3eec7, int arg1_m2145ff3b4bc3eec7) {
            return switch (arg1_m2145ff3b4bc3eec7) {
               case 0 -> new PalettedContainer.Configuration(SINGLE_VALUE_PALETTE_FACTORY, arg1_m2145ff3b4bc3eec7);
               case 1, 2, 3 -> new PalettedContainer.Configuration(LINEAR_PALETTE_FACTORY, arg1_m2145ff3b4bc3eec7);
               default -> new PalettedContainer.Configuration(PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY, Mth.ceillog2(arg0_m2145ff3b4bc3eec7.size()));
            };
         }
      };
      private final int sizeBits;

      public int getIndex(int arg0_m71e01faa51bdfd46, int arg1_m71e01faa51bdfd46, int arg2_m71e01faa51bdfd46) {
         return (arg1_m71e01faa51bdfd46 << this.sizeBits | arg2_m71e01faa51bdfd46) << this.sizeBits | arg0_m71e01faa51bdfd46;
      }

      public abstract <A> PalettedContainer.Configuration<A> getConfiguration(IdMap<A> var1, int var2);

      public int size() {
         return 1 << this.sizeBits * 3;
      }

      Strategy(int arg0_m5ce9f087d5d67f2b) {
         this.sizeBits = arg0_m5ce9f087d5d67f2b;
      }

      <A> int calculateBitsForSerialization(IdMap<A> arg0_m386be299f3bb9b13, int arg1_m386be299f3bb9b13) {
         int local3_1_m386be299f3bb9b13 = Mth.ceillog2(arg1_m386be299f3bb9b13);
         PalettedContainer.Configuration<A> local4_2_m386be299f3bb9b13 = this.getConfiguration(arg0_m386be299f3bb9b13, local3_1_m386be299f3bb9b13);
         return local4_2_m386be299f3bb9b13.factory() == GLOBAL_PALETTE_FACTORY ? local3_1_m386be299f3bb9b13 : local4_2_m386be299f3bb9b13.bits();
      }
   }
}
