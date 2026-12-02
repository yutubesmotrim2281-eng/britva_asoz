package net.minecraft.nbt;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.RecordBuilder.AbstractStringBuilder;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class NbtOps implements DynamicOps<Tag> {
   public static final NbtOps INSTANCE = new NbtOps();
   private static final String WRAPPER_MARKER = "";

   public DataResult<Tag> mergeToMap(Tag arg0_m8e4ea6b0e75f229b, Tag arg1_m8e4ea6b0e75f229b, Tag arg2_m8e4ea6b0e75f229b) {
      if (!(arg0_m8e4ea6b0e75f229b instanceof CompoundTag) && !(arg0_m8e4ea6b0e75f229b instanceof EndTag)) {
         return DataResult.error(() -> "mergeToMap called with not a map: " + arg0_m8e4ea6b0e75f229b, arg0_m8e4ea6b0e75f229b);
      }

      if (!(arg1_m8e4ea6b0e75f229b instanceof StringTag)) {
         return DataResult.error(() -> "key is not a string: " + arg1_m8e4ea6b0e75f229b, arg0_m8e4ea6b0e75f229b);
      }

      CompoundTag local4_6_m8e4ea6b0e75f229b = arg0_m8e4ea6b0e75f229b instanceof CompoundTag local5_3_m8e4ea6b0e75f229b
         ? local5_3_m8e4ea6b0e75f229b.shallowCopy()
         : new CompoundTag();
      local4_6_m8e4ea6b0e75f229b.put(arg1_m8e4ea6b0e75f229b.getAsString(), arg2_m8e4ea6b0e75f229b);
      return DataResult.success(local4_6_m8e4ea6b0e75f229b);
   }

   public DataResult<Tag> mergeToMap(Tag arg0_m3141432a9c1ae022, MapLike<Tag> arg1_m3141432a9c1ae022) {
      if (!(arg0_m3141432a9c1ae022 instanceof CompoundTag) && !(arg0_m3141432a9c1ae022 instanceof EndTag)) {
         return DataResult.error(() -> "mergeToMap called with not a map: " + arg0_m3141432a9c1ae022, arg0_m3141432a9c1ae022);
      }

      CompoundTag local3_5_m3141432a9c1ae022 = arg0_m3141432a9c1ae022 instanceof CompoundTag local4_2_m3141432a9c1ae022
         ? local4_2_m3141432a9c1ae022.shallowCopy()
         : new CompoundTag();
      List<Tag> local4_6_m3141432a9c1ae022 = new ArrayList<>();
      arg1_m3141432a9c1ae022.entries().forEach(arg2_me75966c65d02c8d3 -> {
         Tag local3_1_me75966c65d02c8d3 = arg2_me75966c65d02c8d3.getFirst();
         if (!(local3_1_me75966c65d02c8d3 instanceof StringTag)) {
            local4_6_m3141432a9c1ae022.add(local3_1_me75966c65d02c8d3);
         } else {
            local3_5_m3141432a9c1ae022.put(local3_1_me75966c65d02c8d3.getAsString(), arg2_me75966c65d02c8d3.getSecond());
         }
      });
      return !local4_6_m3141432a9c1ae022.isEmpty()
         ? DataResult.error(() -> "some keys are not strings: " + local4_6_m3141432a9c1ae022, local3_5_m3141432a9c1ae022)
         : DataResult.success(local3_5_m3141432a9c1ae022);
   }

   public Tag createMap(Stream<Pair<Tag, Tag>> arg0_m2be97763f93ed80a) {
      CompoundTag local2_1_m2be97763f93ed80a = new CompoundTag();
      arg0_m2be97763f93ed80a.forEach(
         arg1_m05e702ad978a15cc -> local2_1_m2be97763f93ed80a.put(arg1_m05e702ad978a15cc.getFirst().getAsString(), arg1_m05e702ad978a15cc.getSecond())
      );
      return local2_1_m2be97763f93ed80a;
   }

   public DataResult<Tag> mergeToList(Tag arg0_m3761913e588f2226, Tag arg1_m3761913e588f2226) {
      return createCollector(arg0_m3761913e588f2226)
         .map(arg1_m2ec324371bd6492a -> DataResult.success(arg1_m2ec324371bd6492a.accept(arg1_m3761913e588f2226).result()))
         .orElseGet(() -> DataResult.error(() -> "mergeToList called with not a list: " + arg0_m3761913e588f2226, arg0_m3761913e588f2226));
   }

   public Tag createShort(short arg0_m6a8aa9142bb98214) {
      return ShortTag.valueOf(arg0_m6a8aa9142bb98214);
   }

   public DataResult<ByteBuffer> getByteBuffer(Tag arg0_me4e3283735fb5934) {
      return arg0_me4e3283735fb5934 instanceof ByteArrayTag local2_1_me4e3283735fb5934
         ? DataResult.success(ByteBuffer.wrap(local2_1_me4e3283735fb5934.getAsByteArray()))
         : DynamicOps.super.getByteBuffer(arg0_me4e3283735fb5934);
   }

   public DataResult<LongStream> getLongStream(Tag arg0_ma07e65b4e8e4be5c) {
      return arg0_ma07e65b4e8e4be5c instanceof LongArrayTag local2_1_ma07e65b4e8e4be5c
         ? DataResult.success(Arrays.stream(local2_1_ma07e65b4e8e4be5c.getAsLongArray()))
         : DynamicOps.super.getLongStream(arg0_ma07e65b4e8e4be5c);
   }

   public Tag empty() {
      return EndTag.INSTANCE;
   }

   public DataResult<IntStream> getIntStream(Tag arg0_mb7815bd6e19b9da4) {
      return arg0_mb7815bd6e19b9da4 instanceof IntArrayTag local2_1_mb7815bd6e19b9da4
         ? DataResult.success(Arrays.stream(local2_1_mb7815bd6e19b9da4.getAsIntArray()))
         : DynamicOps.super.getIntStream(arg0_mb7815bd6e19b9da4);
   }

   public DataResult<Stream<Tag>> getStream(Tag arg0_mef147a85e4e4aa87) {
      if (arg0_mef147a85e4e4aa87 instanceof ListTag local2_1_mef147a85e4e4aa87) {
         return local2_1_mef147a85e4e4aa87.getElementType() == 10
            ? DataResult.success(local2_1_mef147a85e4e4aa87.stream().map(arg0_m48c92a7b2317053a -> tryUnwrap((CompoundTag)arg0_m48c92a7b2317053a)))
            : DataResult.success(local2_1_mef147a85e4e4aa87.stream());
      } else {
         return arg0_mef147a85e4e4aa87 instanceof CollectionTag<?> local3_5_mef147a85e4e4aa87
            ? DataResult.success(local3_5_mef147a85e4e4aa87.stream().map(arg0_m30bea4e1f77f7e64 -> arg0_m30bea4e1f77f7e64))
            : DataResult.error(() -> "Not a list");
      }
   }

   public Tag createString(String arg0_m4d41dc186f70d29e) {
      return StringTag.valueOf(arg0_m4d41dc186f70d29e);
   }

   public Tag createIntList(IntStream arg0_md32bc4d424e4b61a) {
      return new IntArrayTag(arg0_md32bc4d424e4b61a.toArray());
   }

   public DataResult<Number> getNumberValue(Tag arg0_m5065b4a35ef2456f) {
      return arg0_m5065b4a35ef2456f instanceof NumericTag local2_1_m5065b4a35ef2456f
         ? DataResult.success(local2_1_m5065b4a35ef2456f.getAsNumber())
         : DataResult.error(() -> "Not a number");
   }

   protected NbtOps() {
   }

   @Override
   public RecordBuilder<Tag> mapBuilder() {
      return new NbtOps.NbtRecordBuilder();
   }

   public Tag createBoolean(boolean arg0_m017e8dccba650699) {
      return ByteTag.valueOf(arg0_m017e8dccba650699);
   }

   public Tag createLongList(LongStream arg0_m9cb639a3c211e696) {
      return new LongArrayTag(arg0_m9cb639a3c211e696.toArray());
   }

   public Tag createByte(byte arg0_m233afcb321cf8a00) {
      return ByteTag.valueOf(arg0_m233afcb321cf8a00);
   }

   public DataResult<Tag> mergeToList(Tag arg0_mc4db5efaba609176, List<Tag> arg1_mc4db5efaba609176) {
      return createCollector(arg0_mc4db5efaba609176)
         .map(arg1_m099a1ec3f4198e96 -> DataResult.success(arg1_m099a1ec3f4198e96.acceptAll(arg1_mc4db5efaba609176).result()))
         .orElseGet(() -> DataResult.error(() -> "mergeToList called with not a list: " + arg0_mc4db5efaba609176, arg0_mc4db5efaba609176));
   }

   public DataResult<MapLike<Tag>> getMap(Tag arg0_m3a4fb65c90441229) {
      return arg0_m3a4fb65c90441229 instanceof CompoundTag local2_1_m3a4fb65c90441229 ? DataResult.success(new MapLike<Tag>() {
         @Override
         public Stream<Pair<Tag, Tag>> entries() {
            return local2_1_m3a4fb65c90441229.entrySet().stream().map(var1 -> Pair.of(NbtOps.this.createString(var1.getKey()), var1.getValue()));
         }

         @Nullable
         public Tag get(String var1) {
            return local2_1_m3a4fb65c90441229.get(var1);
         }

         @Nullable
         public Tag get(Tag var1) {
            return local2_1_m3a4fb65c90441229.get(var1.getAsString());
         }

         @Override
         public String toString() {
            return "MapLike[" + local2_1_m3a4fb65c90441229 + "]";
         }
      }) : DataResult.error(() -> "Not a map: " + arg0_m3a4fb65c90441229);
   }

   public DataResult<Tag> mergeToMap(Tag arg0_m85b3a3d3058f845d, Map<Tag, Tag> arg1_m85b3a3d3058f845d) {
      if (!(arg0_m85b3a3d3058f845d instanceof CompoundTag) && !(arg0_m85b3a3d3058f845d instanceof EndTag)) {
         return DataResult.error(() -> "mergeToMap called with not a map: " + arg0_m85b3a3d3058f845d, arg0_m85b3a3d3058f845d);
      }

      CompoundTag local3_5_m85b3a3d3058f845d = arg0_m85b3a3d3058f845d instanceof CompoundTag local4_2_m85b3a3d3058f845d
         ? local4_2_m85b3a3d3058f845d.shallowCopy()
         : new CompoundTag();
      List<Tag> local4_6_m85b3a3d3058f845d = new ArrayList<>();

      for (Entry<Tag, Tag> local6_8_m85b3a3d3058f845d : arg1_m85b3a3d3058f845d.entrySet()) {
         Tag local7_9_m85b3a3d3058f845d = local6_8_m85b3a3d3058f845d.getKey();
         if (local7_9_m85b3a3d3058f845d instanceof StringTag) {
            local3_5_m85b3a3d3058f845d.put(local7_9_m85b3a3d3058f845d.getAsString(), local6_8_m85b3a3d3058f845d.getValue());
         } else {
            local4_6_m85b3a3d3058f845d.add(local7_9_m85b3a3d3058f845d);
         }
      }

      return !local4_6_m85b3a3d3058f845d.isEmpty()
         ? DataResult.error(() -> "some keys are not strings: " + local4_6_m85b3a3d3058f845d, local3_5_m85b3a3d3058f845d)
         : DataResult.success(local3_5_m85b3a3d3058f845d);
   }

   public Tag remove(Tag arg0_md845c9689a40764c, String arg1_md845c9689a40764c) {
      if (arg0_md845c9689a40764c instanceof CompoundTag local3_1_md845c9689a40764c) {
         CompoundTag local4_2_md845c9689a40764c = local3_1_md845c9689a40764c.shallowCopy();
         local4_2_md845c9689a40764c.remove(arg1_md845c9689a40764c);
         return local4_2_md845c9689a40764c;
      } else {
         return arg0_md845c9689a40764c;
      }
   }

   public Tag createDouble(double arg0_m496798b99e51be1b) {
      return DoubleTag.valueOf(arg0_m496798b99e51be1b);
   }

   public <U> U convertTo(DynamicOps<U> arg0_m001efaaa17ee5d34, Tag arg1_m001efaaa17ee5d34) {
      return (U)(switch (arg1_m001efaaa17ee5d34.getId()) {
         case 0 -> arg0_m001efaaa17ee5d34.empty();
         case 1 -> arg0_m001efaaa17ee5d34.createByte(((NumericTag)arg1_m001efaaa17ee5d34).getAsByte());
         case 2 -> arg0_m001efaaa17ee5d34.createShort(((NumericTag)arg1_m001efaaa17ee5d34).getAsShort());
         case 3 -> arg0_m001efaaa17ee5d34.createInt(((NumericTag)arg1_m001efaaa17ee5d34).getAsInt());
         case 4 -> arg0_m001efaaa17ee5d34.createLong(((NumericTag)arg1_m001efaaa17ee5d34).getAsLong());
         case 5 -> arg0_m001efaaa17ee5d34.createFloat(((NumericTag)arg1_m001efaaa17ee5d34).getAsFloat());
         case 6 -> arg0_m001efaaa17ee5d34.createDouble(((NumericTag)arg1_m001efaaa17ee5d34).getAsDouble());
         case 7 -> arg0_m001efaaa17ee5d34.createByteList(ByteBuffer.wrap(((ByteArrayTag)arg1_m001efaaa17ee5d34).getAsByteArray()));
         case 8 -> arg0_m001efaaa17ee5d34.createString(arg1_m001efaaa17ee5d34.getAsString());
         case 9 -> this.convertList(arg0_m001efaaa17ee5d34, arg1_m001efaaa17ee5d34);
         case 10 -> this.convertMap(arg0_m001efaaa17ee5d34, arg1_m001efaaa17ee5d34);
         case 11 -> arg0_m001efaaa17ee5d34.createIntList(Arrays.stream(((IntArrayTag)arg1_m001efaaa17ee5d34).getAsIntArray()));
         case 12 -> arg0_m001efaaa17ee5d34.createLongList(Arrays.stream(((LongArrayTag)arg1_m001efaaa17ee5d34).getAsLongArray()));
         default -> throw new IllegalStateException("Unknown tag type: " + arg1_m001efaaa17ee5d34);
      });
   }

   public Tag createLong(long arg0_mc548eaa3b278884c) {
      return LongTag.valueOf(arg0_mc548eaa3b278884c);
   }

   public DataResult<String> getStringValue(Tag arg0_m978099722e7fcc6f) {
      return arg0_m978099722e7fcc6f instanceof StringTag local2_1_m978099722e7fcc6f
         ? DataResult.success(local2_1_m978099722e7fcc6f.getAsString())
         : DataResult.error(() -> "Not a string");
   }

   public DataResult<Consumer<Consumer<Tag>>> getList(Tag arg0_m99398feb71d04d03) {
      if (arg0_m99398feb71d04d03 instanceof ListTag local2_1_m99398feb71d04d03) {
         return local2_1_m99398feb71d04d03.getElementType() == 10 ? DataResult.success(arg1_m6996ec0ead617804 -> {
            for (Tag local3_2_m6996ec0ead617804 : local2_1_m99398feb71d04d03) {
               arg1_m6996ec0ead617804.accept(tryUnwrap((CompoundTag)local3_2_m6996ec0ead617804));
            }
         }) : DataResult.success(local2_1_m99398feb71d04d03::forEach);
      } else {
         return arg0_m99398feb71d04d03 instanceof CollectionTag<?> local3_5_m99398feb71d04d03
            ? DataResult.success(arg1_m28ced5e10a2702e3 -> local3_5_m99398feb71d04d03.forEach(arg1_m28ced5e10a2702e3))
            : DataResult.error(() -> "Not a list: " + arg0_m99398feb71d04d03);
      }
   }

   public Tag createFloat(float arg0_m31ff8fc038a4bc6c) {
      return FloatTag.valueOf(arg0_m31ff8fc038a4bc6c);
   }

   @Override
   public String toString() {
      return "NBT";
   }

   private static Optional<NbtOps.ListCollector> createCollector(Tag arg0_mc835ee30b57dace6) {
      if (arg0_mc835ee30b57dace6 instanceof EndTag) {
         return Optional.of(NbtOps.InitialListCollector.INSTANCE);
      }

      if (arg0_mc835ee30b57dace6 instanceof CollectionTag<?> local1_2_mc835ee30b57dace6) {
         if (local1_2_mc835ee30b57dace6.isEmpty()) {
            return Optional.of(NbtOps.InitialListCollector.INSTANCE);
         }

         if (local1_2_mc835ee30b57dace6 instanceof ListTag local2_4_mc835ee30b57dace6) {
            return switch (local2_4_mc835ee30b57dace6.getElementType()) {
               case 0 -> Optional.of(NbtOps.InitialListCollector.INSTANCE);
               case 10 -> Optional.of(new NbtOps.HeterogenousListCollector(local2_4_mc835ee30b57dace6));
               default -> Optional.of(new NbtOps.HomogenousListCollector(local2_4_mc835ee30b57dace6));
            };
         }

         if (local1_2_mc835ee30b57dace6 instanceof ByteArrayTag local2_10_mc835ee30b57dace6) {
            return Optional.of(new NbtOps.ByteListCollector(local2_10_mc835ee30b57dace6.getAsByteArray()));
         }

         if (local1_2_mc835ee30b57dace6 instanceof IntArrayTag local2_12_mc835ee30b57dace6) {
            return Optional.of(new NbtOps.IntListCollector(local2_12_mc835ee30b57dace6.getAsIntArray()));
         }

         if (local1_2_mc835ee30b57dace6 instanceof LongArrayTag local2_14_mc835ee30b57dace6) {
            return Optional.of(new NbtOps.LongListCollector(local2_14_mc835ee30b57dace6.getAsLongArray()));
         }
      }

      return Optional.empty();
   }

   public Tag createInt(int arg0_me09d658e6fe0998d) {
      return IntTag.valueOf(arg0_me09d658e6fe0998d);
   }

   private static Tag tryUnwrap(CompoundTag arg0_m1d6880f245a9f31f) {
      if (arg0_m1d6880f245a9f31f.size() == 1) {
         Tag local1_1_m1d6880f245a9f31f = arg0_m1d6880f245a9f31f.get("");
         if (local1_1_m1d6880f245a9f31f != null) {
            return local1_1_m1d6880f245a9f31f;
         }
      }

      return arg0_m1d6880f245a9f31f;
   }

   public DataResult<Consumer<BiConsumer<Tag, Tag>>> getMapEntries(Tag arg0_m5d7c48d2270d58f5) {
      return arg0_m5d7c48d2270d58f5 instanceof CompoundTag local2_1_m5d7c48d2270d58f5 ? DataResult.success(arg1_mb9ff3c7f60ea98c5 -> {
         for (Entry<String, Tag> local4_2_mb9ff3c7f60ea98c5 : local2_1_m5d7c48d2270d58f5.entrySet()) {
            arg1_mb9ff3c7f60ea98c5.accept(this.createString(local4_2_mb9ff3c7f60ea98c5.getKey()), local4_2_mb9ff3c7f60ea98c5.getValue());
         }
      }) : DataResult.error(() -> "Not a map: " + arg0_m5d7c48d2270d58f5);
   }

   public DataResult<Stream<Pair<Tag, Tag>>> getMapValues(Tag arg0_m23342ff3a097cb16) {
      return arg0_m23342ff3a097cb16 instanceof CompoundTag local2_1_m23342ff3a097cb16
         ? DataResult.success(
            local2_1_m23342ff3a097cb16.entrySet()
               .stream()
               .map(arg0_m204bd5ff6e2e4428 -> Pair.of(this.createString(arg0_m204bd5ff6e2e4428.getKey()), arg0_m204bd5ff6e2e4428.getValue()))
         )
         : DataResult.error(() -> "Not a map: " + arg0_m23342ff3a097cb16);
   }

   public Tag createList(Stream<Tag> arg0_me30bdc17ba6bc389) {
      return NbtOps.InitialListCollector.INSTANCE.acceptAll(arg0_me30bdc17ba6bc389).result();
   }

   public Tag createByteList(ByteBuffer arg0_m2002d1a3079e8d58) {
      ByteBuffer local2_1_m2002d1a3079e8d58 = arg0_m2002d1a3079e8d58.duplicate().clear();
      byte[] local3_2_m2002d1a3079e8d58 = new byte[arg0_m2002d1a3079e8d58.capacity()];
      local2_1_m2002d1a3079e8d58.get(0, local3_2_m2002d1a3079e8d58, 0, local3_2_m2002d1a3079e8d58.length);
      return new ByteArrayTag(local3_2_m2002d1a3079e8d58);
   }

   public Tag createNumeric(Number arg0_mab17e34a79a9ee4b) {
      return DoubleTag.valueOf(arg0_mab17e34a79a9ee4b.doubleValue());
   }

   static class ByteListCollector implements NbtOps.ListCollector {
      private final ByteArrayList values = new ByteArrayList();

      @Override
      public NbtOps.ListCollector accept(Tag arg0_mde6ace8b2019bd46) {
         if (arg0_mde6ace8b2019bd46 instanceof ByteTag local2_1_mde6ace8b2019bd46) {
            this.values.add(local2_1_mde6ace8b2019bd46.getAsByte());
            return this;
         } else {
            return new NbtOps.HeterogenousListCollector(this.values).accept(arg0_mde6ace8b2019bd46);
         }
      }

      public ByteListCollector(byte arg0_m3ee66e150da481ca) {
         this.values.add(arg0_m3ee66e150da481ca);
      }

      @Override
      public Tag result() {
         return new ByteArrayTag(this.values.toByteArray());
      }

      public ByteListCollector(byte[] arg0_m518e2c46fddfbc55) {
         this.values.addElements(0, arg0_m518e2c46fddfbc55);
      }
   }

   static class HeterogenousListCollector implements NbtOps.ListCollector {
      private final ListTag result = new ListTag();

      @Override
      public NbtOps.ListCollector accept(Tag arg0_mb441f31a2a041c89) {
         this.result.add(wrapIfNeeded(arg0_mb441f31a2a041c89));
         return this;
      }

      public HeterogenousListCollector() {
      }

      private static Tag wrapIfNeeded(Tag arg0_m3330acb0b0007f24) {
         return arg0_m3330acb0b0007f24 instanceof CompoundTag local1_1_m3330acb0b0007f24 && !isWrapper(local1_1_m3330acb0b0007f24)
            ? local1_1_m3330acb0b0007f24
            : wrapElement(arg0_m3330acb0b0007f24);
      }

      public HeterogenousListCollector(IntArrayList arg0_mb6af4b2f9de793e3) {
         arg0_mb6af4b2f9de793e3.forEach(arg0_m7b6d977db7e5a53b -> this.result.add(wrapElement(IntTag.valueOf(arg0_m7b6d977db7e5a53b))));
      }

      @Override
      public Tag result() {
         return this.result;
      }

      public HeterogenousListCollector(Collection<Tag> arg0_m350c440d95a19cda) {
         this.result.addAll(arg0_m350c440d95a19cda);
      }

      private static CompoundTag wrapElement(Tag arg0_m595cfc36c13b5a14) {
         CompoundTag local1_1_m595cfc36c13b5a14 = new CompoundTag();
         local1_1_m595cfc36c13b5a14.put("", arg0_m595cfc36c13b5a14);
         return local1_1_m595cfc36c13b5a14;
      }

      public HeterogenousListCollector(ByteArrayList arg0_m49c70ae782f57baa) {
         arg0_m49c70ae782f57baa.forEach(arg0_m52d9f91ba06c681e -> this.result.add(wrapElement(ByteTag.valueOf(arg0_m52d9f91ba06c681e))));
      }

      public HeterogenousListCollector(LongArrayList arg0_m346feb0b79c27f8c) {
         arg0_m346feb0b79c27f8c.forEach(arg0_m17c54686382f538e -> this.result.add(wrapElement(LongTag.valueOf(arg0_m17c54686382f538e))));
      }

      private static boolean isWrapper(CompoundTag arg0_mf411c0cacba518d9) {
         return arg0_mf411c0cacba518d9.size() == 1 && arg0_mf411c0cacba518d9.contains("");
      }
   }

   static class HomogenousListCollector implements NbtOps.ListCollector {
      private final ListTag result = new ListTag();

      HomogenousListCollector(ListTag var1) {
         this.result.addAll(var1);
      }

      HomogenousListCollector(Tag var1) {
         this.result.add(var1);
      }

      @Override
      public NbtOps.ListCollector accept(Tag var1) {
         if (var1.getId() != this.result.getElementType()) {
            return new NbtOps.HeterogenousListCollector().acceptAll(this.result).accept(var1);
         }

         this.result.add(var1);
         return this;
      }

      @Override
      public Tag result() {
         return this.result;
      }
   }

   static class InitialListCollector implements NbtOps.ListCollector {
      public static final NbtOps.InitialListCollector INSTANCE = new NbtOps.InitialListCollector();

      private InitialListCollector() {
      }

      @Override
      public Tag result() {
         return new ListTag();
      }

      @Override
      public NbtOps.ListCollector accept(Tag var1) {
         if (var1 instanceof CompoundTag var2) {
            return new NbtOps.HeterogenousListCollector().accept(var2);
         } else if (var1 instanceof ByteTag var3) {
            return new NbtOps.ByteListCollector(var3.getAsByte());
         } else if (var1 instanceof IntTag var4) {
            return new NbtOps.IntListCollector(var4.getAsInt());
         } else {
            return var1 instanceof LongTag var5 ? new NbtOps.LongListCollector(var5.getAsLong()) : new NbtOps.HomogenousListCollector(var1);
         }
      }
   }

   static class IntListCollector implements NbtOps.ListCollector {
      private final IntArrayList values = new IntArrayList();

      @Override
      public NbtOps.ListCollector accept(Tag arg0_m36d730155fec34fc) {
         if (arg0_m36d730155fec34fc instanceof IntTag local2_1_m36d730155fec34fc) {
            this.values.add(local2_1_m36d730155fec34fc.getAsInt());
            return this;
         } else {
            return new NbtOps.HeterogenousListCollector(this.values).accept(arg0_m36d730155fec34fc);
         }
      }

      public IntListCollector(int arg0_mf39f4de8c99518b0) {
         this.values.add(arg0_mf39f4de8c99518b0);
      }

      public IntListCollector(int[] arg0_m3d796daa98a4347d) {
         this.values.addElements(0, arg0_m3d796daa98a4347d);
      }

      @Override
      public Tag result() {
         return new IntArrayTag(this.values.toIntArray());
      }
   }

   interface ListCollector {
      NbtOps.ListCollector accept(Tag var1);

      Tag result();

      default NbtOps.ListCollector acceptAll(Stream<Tag> var1) {
         return this.acceptAll(var1::iterator);
      }

      default NbtOps.ListCollector acceptAll(Iterable<Tag> var1) {
         NbtOps.ListCollector var2 = this;

         for (Tag var4 : var1) {
            var2 = var2.accept(var4);
         }

         return var2;
      }
   }

   static class LongListCollector implements NbtOps.ListCollector {
      private final LongArrayList values = new LongArrayList();

      public LongListCollector(long arg0_m5cfa88ceee7f448b) {
         this.values.add(arg0_m5cfa88ceee7f448b);
      }

      @Override
      public Tag result() {
         return new LongArrayTag(this.values.toLongArray());
      }

      @Override
      public NbtOps.ListCollector accept(Tag arg0_mdcb685c1a0f9cbe5) {
         if (arg0_mdcb685c1a0f9cbe5 instanceof LongTag local2_1_mdcb685c1a0f9cbe5) {
            this.values.add(local2_1_mdcb685c1a0f9cbe5.getAsLong());
            return this;
         } else {
            return new NbtOps.HeterogenousListCollector(this.values).accept(arg0_mdcb685c1a0f9cbe5);
         }
      }

      public LongListCollector(long[] arg0_m0c247c2c2803420a) {
         this.values.addElements(0, arg0_m0c247c2c2803420a);
      }
   }

   class NbtRecordBuilder extends AbstractStringBuilder<Tag, CompoundTag> {
      protected CompoundTag initBuilder() {
         return new CompoundTag();
      }

      protected DataResult<Tag> build(CompoundTag var1, Tag var2) {
         if (var2 == null || var2 == EndTag.INSTANCE) {
            return DataResult.success(var1);
         } else if (!(var2 instanceof CompoundTag var3)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + var2, var2);
         } else {
            CompoundTag var4 = var3.shallowCopy();

            for (java.util.Map.Entry<java.lang.String,net.minecraft.nbt.Tag> var6 : var1.entrySet()) {
               var4.put((String)var6.getKey(), (Tag)var6.getValue());
            }

            return DataResult.success(var4);
         }
      }

      protected CompoundTag append(String var1, Tag var2, CompoundTag var3) {
         var3.put(var1, var2);
         return var3;
      }

      protected NbtRecordBuilder() {
         super(NbtOps.this);
      }
   }
}
