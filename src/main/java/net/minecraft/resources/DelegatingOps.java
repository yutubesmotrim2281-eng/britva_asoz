package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.ListBuilder.Builder;
import com.mojang.serialization.RecordBuilder.MapBuilder;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public abstract class DelegatingOps<T> implements DynamicOps<T> {
   protected final DynamicOps<T> delegate;

   @Override
   public T createMap(Map<T, T> arg0_me61c70962adda9de) {
      return this.delegate.createMap(arg0_me61c70962adda9de);
   }

   @Override
   public T createFloat(float arg0_m4fea519d6bbc47af) {
      return this.delegate.createFloat(arg0_m4fea519d6bbc47af);
   }

   @Override
   public RecordBuilder<T> mapBuilder() {
      return new MapBuilder<>(this);
   }

   @Override
   public T createByte(byte arg0_m1a223d972f57c1b5) {
      return this.delegate.createByte(arg0_m1a223d972f57c1b5);
   }

   @Override
   public T createMap(Stream<Pair<T, T>> arg0_m9cbd5ff0987cbdde) {
      return this.delegate.createMap(arg0_m9cbd5ff0987cbdde);
   }

   @Override
   public T createLong(long arg0_mfdc12ad5118f66fd) {
      return this.delegate.createLong(arg0_mfdc12ad5118f66fd);
   }

   @Override
   public DataResult<ByteBuffer> getByteBuffer(T arg0_m803a381def3aeb8f) {
      return this.delegate.getByteBuffer(arg0_m803a381def3aeb8f);
   }

   @Override
   public DataResult<IntStream> getIntStream(T arg0_mf81c5d5be92027d1) {
      return this.delegate.getIntStream(arg0_mf81c5d5be92027d1);
   }

   @Override
   public T createNumeric(Number arg0_mbcebe0d5d78df7be) {
      return this.delegate.createNumeric(arg0_mbcebe0d5d78df7be);
   }

   @Override
   public T createList(Stream<T> arg0_m3ca5343af02260a3) {
      return this.delegate.createList(arg0_m3ca5343af02260a3);
   }

   @Override
   public ListBuilder<T> listBuilder() {
      return new Builder<>(this);
   }

   @Override
   public T createInt(int arg0_m352c04cc9e988697) {
      return this.delegate.createInt(arg0_m352c04cc9e988697);
   }

   @Override
   public T createLongList(LongStream arg0_m746cd1b0626c75aa) {
      return this.delegate.createLongList(arg0_m746cd1b0626c75aa);
   }

   @Override
   public DataResult<Stream<T>> getStream(T arg0_m592b53ea02597b59) {
      return this.delegate.getStream(arg0_m592b53ea02597b59);
   }

   @Override
   public DataResult<T> mergeToList(T arg0_m423bab3ce56e643d, T arg1_m423bab3ce56e643d) {
      return this.delegate.mergeToList(arg0_m423bab3ce56e643d, arg1_m423bab3ce56e643d);
   }

   @Override
   public T createDouble(double arg0_mbc749262d6d58290) {
      return this.delegate.createDouble(arg0_mbc749262d6d58290);
   }

   @Override
   public DataResult<Boolean> getBooleanValue(T arg0_mc98f0f6c801e2399) {
      return this.delegate.getBooleanValue(arg0_mc98f0f6c801e2399);
   }

   @Override
   public T remove(T arg0_m84d89e18448758ee, String arg1_m84d89e18448758ee) {
      return this.delegate.remove(arg0_m84d89e18448758ee, arg1_m84d89e18448758ee);
   }

   @Override
   public T createString(String arg0_me5819385ede579cb) {
      return this.delegate.createString(arg0_me5819385ede579cb);
   }

   @Override
   public DataResult<String> getStringValue(T arg0_mfe502c270ad2eefc) {
      return this.delegate.getStringValue(arg0_mfe502c270ad2eefc);
   }

   protected DelegatingOps(DynamicOps<T> arg0_m4dfe84cc9d38a41a) {
      this.delegate = arg0_m4dfe84cc9d38a41a;
   }

   @Override
   public DataResult<Stream<Pair<T, T>>> getMapValues(T arg0_m17299277020d6cec) {
      return this.delegate.getMapValues(arg0_m17299277020d6cec);
   }

   @Override
   public T createIntList(IntStream arg0_m87a307f8ec836c50) {
      return this.delegate.createIntList(arg0_m87a307f8ec836c50);
   }

   @Override
   public DataResult<T> mergeToList(T arg0_m2857ed9da9a0082a, List<T> arg1_m2857ed9da9a0082a) {
      return this.delegate.mergeToList(arg0_m2857ed9da9a0082a, arg1_m2857ed9da9a0082a);
   }

   @Override
   public DataResult<T> mergeToMap(T arg0_m916112ae3c3d6350, MapLike<T> arg1_m916112ae3c3d6350) {
      return this.delegate.mergeToMap(arg0_m916112ae3c3d6350, arg1_m916112ae3c3d6350);
   }

   @Override
   public DataResult<MapLike<T>> getMap(T arg0_m2826ffe5d57cd465) {
      return this.delegate.getMap(arg0_m2826ffe5d57cd465);
   }

   @Override
   public DataResult<LongStream> getLongStream(T arg0_me95df9d2a89ad06d) {
      return this.delegate.getLongStream(arg0_me95df9d2a89ad06d);
   }

   @Override
   public DataResult<T> mergeToPrimitive(T arg0_mda52d65cfe4f10f0, T arg1_mda52d65cfe4f10f0) {
      return this.delegate.mergeToPrimitive(arg0_mda52d65cfe4f10f0, arg1_mda52d65cfe4f10f0);
   }

   @Override
   public DataResult<Consumer<Consumer<T>>> getList(T arg0_m4eb3412f2b6a125c) {
      return this.delegate.getList(arg0_m4eb3412f2b6a125c);
   }

   @Override
   public T createByteList(ByteBuffer arg0_m81029705778e1b51) {
      return this.delegate.createByteList(arg0_m81029705778e1b51);
   }

   @Override
   public DataResult<Number> getNumberValue(T arg0_mfa03b220b8259b42) {
      return this.delegate.getNumberValue(arg0_mfa03b220b8259b42);
   }

   @Override
   public DataResult<T> mergeToMap(T arg0_mf98f0e52a42de7fc, Map<T, T> arg1_mf98f0e52a42de7fc) {
      return this.delegate.mergeToMap(arg0_mf98f0e52a42de7fc, arg1_mf98f0e52a42de7fc);
   }

   @Override
   public DataResult<T> mergeToMap(T arg0_m2742c64094472735, T arg1_m2742c64094472735, T arg2_m2742c64094472735) {
      return this.delegate.mergeToMap(arg0_m2742c64094472735, arg1_m2742c64094472735, arg2_m2742c64094472735);
   }

   @Override
   public boolean compressMaps() {
      return this.delegate.compressMaps();
   }

   @Override
   public T emptyList() {
      return this.delegate.emptyList();
   }

   @Override
   public T createShort(short arg0_m1d8353b5b83ff2c4) {
      return this.delegate.createShort(arg0_m1d8353b5b83ff2c4);
   }

   @Override
   public T createBoolean(boolean arg0_me839231791bfa362) {
      return this.delegate.createBoolean(arg0_me839231791bfa362);
   }

   @Override
   public T empty() {
      return this.delegate.empty();
   }

   @Override
   public <U> U convertTo(DynamicOps<U> arg0_m9990141184b91342, T arg1_m9990141184b91342) {
      return this.delegate.convertTo(arg0_m9990141184b91342, arg1_m9990141184b91342);
   }

   @Override
   public T emptyMap() {
      return this.delegate.emptyMap();
   }

   @Override
   public DataResult<Consumer<BiConsumer<T, T>>> getMapEntries(T arg0_m534d62e8ecdce7cf) {
      return this.delegate.getMapEntries(arg0_m534d62e8ecdce7cf);
   }
}
