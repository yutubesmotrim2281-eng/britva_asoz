package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.RecordBuilder.AbstractUniversalBuilder;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class NullOps implements DynamicOps<Unit> {
   public static final NullOps INSTANCE = new NullOps();

   public DataResult<String> getStringValue(Unit arg0_m7920a33078080da2) {
      return DataResult.error(() -> "Not a string");
   }

   public DataResult<Boolean> getBooleanValue(Unit arg0_m08db37af5561bd78) {
      return DataResult.error(() -> "Not a boolean");
   }

   public DataResult<Unit> mergeToMap(Unit arg0_mcafa3d5f91376453, MapLike<Unit> arg1_mcafa3d5f91376453) {
      return DataResult.success(Unit.INSTANCE);
   }

   public Unit createFloat(float arg0_m256acc16af093b9d) {
      return Unit.INSTANCE;
   }

   public Unit createMap(Stream<Pair<Unit, Unit>> arg0_mc10f3722215ff660) {
      return Unit.INSTANCE;
   }

   public Unit createNumeric(Number arg0_m13871e0627b0319f) {
      return Unit.INSTANCE;
   }

   public DataResult<LongStream> getLongStream(Unit arg0_mbc98facc1c4362b3) {
      return DataResult.error(() -> "Not a long list");
   }

   public Unit createByteList(ByteBuffer arg0_m0e532fdec5e70986) {
      return Unit.INSTANCE;
   }

   public DataResult<Unit> mergeToMap(Unit arg0_mf2f403e8c912a2f1, Map<Unit, Unit> arg1_mf2f403e8c912a2f1) {
      return DataResult.success(Unit.INSTANCE);
   }

   public Unit createLongList(LongStream arg0_me853cb6ac97338d6) {
      return Unit.INSTANCE;
   }

   public DataResult<Consumer<Consumer<Unit>>> getList(Unit arg0_mcd446b19b8ffe2e3) {
      return DataResult.error(() -> "Not a list");
   }

   public DataResult<Consumer<BiConsumer<Unit, Unit>>> getMapEntries(Unit arg0_m22da0f58f0534232) {
      return DataResult.error(() -> "Not a map");
   }

   public Unit remove(Unit arg0_m79a2faa5c740afa9, String arg1_m79a2faa5c740afa9) {
      return arg0_m79a2faa5c740afa9;
   }

   public Unit createInt(int arg0_m2e1f83de35849f1e) {
      return Unit.INSTANCE;
   }

   public Unit createLong(long arg0_m01c595f48044c61e) {
      return Unit.INSTANCE;
   }

   @Override
   public RecordBuilder<Unit> mapBuilder() {
      return new NullOps.NullMapBuilder(this);
   }

   public Unit createIntList(IntStream arg0_me85b761d8ff37025) {
      return Unit.INSTANCE;
   }

   public DataResult<Unit> mergeToMap(Unit arg0_mbb9586741b22e79a, Unit arg1_mbb9586741b22e79a, Unit arg2_mbb9586741b22e79a) {
      return DataResult.success(Unit.INSTANCE);
   }

   public DataResult<Number> getNumberValue(Unit arg0_m2a1645a4f9eb6119) {
      return DataResult.error(() -> "Not a number");
   }

   public Unit createBoolean(boolean arg0_ma503d38269abb27d) {
      return Unit.INSTANCE;
   }

   public DataResult<ByteBuffer> getByteBuffer(Unit arg0_me158dd504f9939c5) {
      return DataResult.error(() -> "Not a byte list");
   }

   @Override
   public String toString() {
      return "Null";
   }

   public Unit createShort(short arg0_m0849440aa77d235b) {
      return Unit.INSTANCE;
   }

   public Unit createByte(byte arg0_m1ab64e7aaa72b17f) {
      return Unit.INSTANCE;
   }

   public Unit createString(String arg0_m5046ebed8bee5ae2) {
      return Unit.INSTANCE;
   }

   public Unit emptyMap() {
      return Unit.INSTANCE;
   }

   public Unit createList(Stream<Unit> arg0_m8f3530461ebb11ed) {
      return Unit.INSTANCE;
   }

   public Unit empty() {
      return Unit.INSTANCE;
   }

   public DataResult<Unit> mergeToList(Unit arg0_m16b3d295cbf18c71, Unit arg1_m16b3d295cbf18c71) {
      return DataResult.success(Unit.INSTANCE);
   }

   public DataResult<Stream<Pair<Unit, Unit>>> getMapValues(Unit arg0_m3616066e9b59065f) {
      return DataResult.error(() -> "Not a map");
   }

   public DataResult<Unit> mergeToList(Unit arg0_m759667ea954900f0, List<Unit> arg1_m759667ea954900f0) {
      return DataResult.success(Unit.INSTANCE);
   }

   public Unit createDouble(double arg0_m5e62cad0b60369c4) {
      return Unit.INSTANCE;
   }

   public DataResult<Stream<Unit>> getStream(Unit arg0_m2e1f8a62417ec33b) {
      return DataResult.error(() -> "Not a list");
   }

   public <U> U convertTo(DynamicOps<U> arg0_m55c0ddd5951e046e, Unit arg1_m55c0ddd5951e046e) {
      return arg0_m55c0ddd5951e046e.empty();
   }

   public Unit emptyList() {
      return Unit.INSTANCE;
   }

   public DataResult<IntStream> getIntStream(Unit arg0_mf91cd3d3a9677bfa) {
      return DataResult.error(() -> "Not an int list");
   }

   public DataResult<MapLike<Unit>> getMap(Unit arg0_mb2b0fc692d5a885e) {
      return DataResult.error(() -> "Not a map");
   }

   private NullOps() {
   }

   public Unit createMap(Map<Unit, Unit> arg0_m7fab885e9c436269) {
      return Unit.INSTANCE;
   }

   static final class NullMapBuilder extends AbstractUniversalBuilder<Unit, Unit> {
      protected Unit append(Unit var1, Unit var2, Unit var3) {
         return var3;
      }

      public NullMapBuilder(DynamicOps<Unit> var1) {
         super(var1);
      }

      protected DataResult<Unit> build(Unit var1, Unit var2) {
         return DataResult.success(var2);
      }

      protected Unit initBuilder() {
         return Unit.INSTANCE;
      }
   }
}
