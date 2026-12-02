package net.minecraft.nbt;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;

public class CompoundTag implements Tag {
   public static final Codec<CompoundTag> CODEC = Codec.PASSTHROUGH
      .comapFlatMap(
         arg0_m71f1aac10c94e144 -> {
            Tag local1_1_m71f1aac10c94e144 = arg0_m71f1aac10c94e144.convert(NbtOps.INSTANCE).getValue();
            return local1_1_m71f1aac10c94e144 instanceof CompoundTag local2_2_m71f1aac10c94e144
               ? DataResult.success(
                  local2_2_m71f1aac10c94e144 == arg0_m71f1aac10c94e144.getValue() ? local2_2_m71f1aac10c94e144.copy() : local2_2_m71f1aac10c94e144
               )
               : DataResult.error(() -> "Not a compound tag: " + local1_1_m71f1aac10c94e144);
         },
         arg0_me6032c90394188d8 -> new Dynamic<>(NbtOps.INSTANCE, arg0_me6032c90394188d8.copy())
      );
   private static final int SELF_SIZE_IN_BYTES = 48;
   private static final int MAP_ENTRY_SIZE_IN_BYTES = 32;
   public static final TagType<CompoundTag> TYPE = new TagType.VariableSize<CompoundTag>() {
      private static CompoundTag loadCompound(DataInput arg0_ma7cd04a757c32bde, NbtAccounter arg1_ma7cd04a757c32bde) throws IOException {
         arg1_ma7cd04a757c32bde.accountBytes(48L);
         Map<String, Tag> local2_1_ma7cd04a757c32bde = Maps.newHashMap();

         byte local3_2_ma7cd04a757c32bde;
         while ((local3_2_ma7cd04a757c32bde = arg0_ma7cd04a757c32bde.readByte()) != 0) {
            String local4_3_ma7cd04a757c32bde = readString(arg0_ma7cd04a757c32bde, arg1_ma7cd04a757c32bde);
            Tag local5_4_ma7cd04a757c32bde = CompoundTag.readNamedTagData(
               TagTypes.getType(local3_2_ma7cd04a757c32bde), local4_3_ma7cd04a757c32bde, arg0_ma7cd04a757c32bde, arg1_ma7cd04a757c32bde
            );
            if (local2_1_ma7cd04a757c32bde.put(local4_3_ma7cd04a757c32bde, local5_4_ma7cd04a757c32bde) == null) {
               arg1_ma7cd04a757c32bde.accountBytes(36L);
            }
         }

         return new CompoundTag(local2_1_ma7cd04a757c32bde);
      }

      private static StreamTagVisitor.ValueResult parseCompound(
         DataInput arg0_m5d758ea3a7c386a5, StreamTagVisitor arg1_m5d758ea3a7c386a5, NbtAccounter arg2_m5d758ea3a7c386a5
      ) throws IOException {
         arg2_m5d758ea3a7c386a5.accountBytes(48L);

         byte local3_2_m5d758ea3a7c386a5;
         label35:
         while ((local3_2_m5d758ea3a7c386a5 = arg0_m5d758ea3a7c386a5.readByte()) != 0) {
            TagType<?> local4_3_m5d758ea3a7c386a5 = TagTypes.getType(local3_2_m5d758ea3a7c386a5);
            switch (arg1_m5d758ea3a7c386a5.visitEntry(local4_3_m5d758ea3a7c386a5)) {
               case HALT:
                  return StreamTagVisitor.ValueResult.HALT;
               case BREAK:
                  StringTag.skipString(arg0_m5d758ea3a7c386a5);
                  local4_3_m5d758ea3a7c386a5.skip(arg0_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5);
                  break label35;
               case SKIP:
                  StringTag.skipString(arg0_m5d758ea3a7c386a5);
                  local4_3_m5d758ea3a7c386a5.skip(arg0_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5);
                  break;
               default:
                  String local5_8_m5d758ea3a7c386a5 = readString(arg0_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5);
                  switch (arg1_m5d758ea3a7c386a5.visitEntry(local4_3_m5d758ea3a7c386a5, local5_8_m5d758ea3a7c386a5)) {
                     case HALT:
                        return StreamTagVisitor.ValueResult.HALT;
                     case BREAK:
                        local4_3_m5d758ea3a7c386a5.skip(arg0_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5);
                        break label35;
                     case SKIP:
                        local4_3_m5d758ea3a7c386a5.skip(arg0_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5);
                        break;
                     default:
                        arg2_m5d758ea3a7c386a5.accountBytes(36L);
                        switch (local4_3_m5d758ea3a7c386a5.parse(arg0_m5d758ea3a7c386a5, arg1_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5)) {
                           case HALT:
                              return StreamTagVisitor.ValueResult.HALT;
                           case BREAK:
                        }
                  }
            }
         }

         if (local3_2_m5d758ea3a7c386a5 != 0) {
            while ((local3_2_m5d758ea3a7c386a5 = arg0_m5d758ea3a7c386a5.readByte()) != 0) {
               StringTag.skipString(arg0_m5d758ea3a7c386a5);
               TagTypes.getType(local3_2_m5d758ea3a7c386a5).skip(arg0_m5d758ea3a7c386a5, arg2_m5d758ea3a7c386a5);
            }
         }

         return arg1_m5d758ea3a7c386a5.visitContainerEnd();
      }

      private static String readString(DataInput arg0_m44c841e826e24b5d, NbtAccounter arg1_m44c841e826e24b5d) throws IOException {
         String local2_1_m44c841e826e24b5d = arg0_m44c841e826e24b5d.readUTF();
         arg1_m44c841e826e24b5d.accountBytes(28L);
         arg1_m44c841e826e24b5d.accountBytes(2L, local2_1_m44c841e826e24b5d.length());
         return local2_1_m44c841e826e24b5d;
      }

      @Override
      public String getPrettyName() {
         return "TAG_Compound";
      }

      @Override
      public String getName() {
         return "COMPOUND";
      }

      @Override
      public void skip(DataInput arg0_mbba86f40297967b9, NbtAccounter arg1_mbba86f40297967b9) throws IOException {
         arg1_mbba86f40297967b9.pushDepth();

         byte local3_2_mbba86f40297967b9;
         try {
            while ((local3_2_mbba86f40297967b9 = arg0_mbba86f40297967b9.readByte()) != 0) {
               StringTag.skipString(arg0_mbba86f40297967b9);
               TagTypes.getType(local3_2_mbba86f40297967b9).skip(arg0_mbba86f40297967b9, arg1_mbba86f40297967b9);
            }
         } finally {
            arg1_mbba86f40297967b9.popDepth();
         }
      }

      public CompoundTag load(DataInput arg0_m35683ec03dd1c55e, NbtAccounter arg1_m35683ec03dd1c55e) throws IOException {
         arg1_m35683ec03dd1c55e.pushDepth();

         CompoundTag local3_2_m35683ec03dd1c55e;
         try {
            local3_2_m35683ec03dd1c55e = loadCompound(arg0_m35683ec03dd1c55e, arg1_m35683ec03dd1c55e);
         } finally {
            arg1_m35683ec03dd1c55e.popDepth();
         }

         return local3_2_m35683ec03dd1c55e;
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput arg0_m7fd1a93833a91733, StreamTagVisitor arg1_m7fd1a93833a91733, NbtAccounter arg2_m7fd1a93833a91733) throws IOException {
         arg2_m7fd1a93833a91733.pushDepth();

         StreamTagVisitor.ValueResult local4_2_m7fd1a93833a91733;
         try {
            local4_2_m7fd1a93833a91733 = parseCompound(arg0_m7fd1a93833a91733, arg1_m7fd1a93833a91733, arg2_m7fd1a93833a91733);
         } finally {
            arg2_m7fd1a93833a91733.popDepth();
         }

         return local4_2_m7fd1a93833a91733;
      }
   };
   private final Map<String, Tag> tags;

   public boolean getBoolean(String arg0_mce1fd05e1295bf86) {
      return this.getByte(arg0_mce1fd05e1295bf86) != 0;
   }

   @Nullable
   public Tag get(String arg0_mcc463648828a6cf2) {
      return this.tags.get(arg0_mcc463648828a6cf2);
   }

   public int size() {
      return this.tags.size();
   }

   public String getString(String arg0_m781dfdbef34ac82c) {
      try {
         if (this.contains(arg0_m781dfdbef34ac82c, 8)) {
            return this.tags.get(arg0_m781dfdbef34ac82c).getAsString();
         }
      } catch (ClassCastException var3) {
      }

      return "";
   }

   public void putByte(String arg0_mcc2d4448e9f3bb0c, byte arg1_mcc2d4448e9f3bb0c) {
      this.tags.put(arg0_mcc2d4448e9f3bb0c, ByteTag.valueOf(arg1_mcc2d4448e9f3bb0c));
   }

   protected Set<Entry<String, Tag>> entrySet() {
      return this.tags.entrySet();
   }

   public void putUUID(String arg0_me1b2e8cd5e828452, UUID arg1_me1b2e8cd5e828452) {
      this.tags.put(arg0_me1b2e8cd5e828452, NbtUtils.createUUID(arg1_me1b2e8cd5e828452));
   }

   public void putLongArray(String arg0_m9953ac65d0b05296, long[] arg1_m9953ac65d0b05296) {
      this.tags.put(arg0_m9953ac65d0b05296, new LongArrayTag(arg1_m9953ac65d0b05296));
   }

   public boolean isEmpty() {
      return this.tags.isEmpty();
   }

   public boolean contains(String arg0_mc44ca9e011d6946c, int arg1_mc44ca9e011d6946c) {
      int local3_1_mc44ca9e011d6946c = this.getTagType(arg0_mc44ca9e011d6946c);
      if (local3_1_mc44ca9e011d6946c == arg1_mc44ca9e011d6946c) {
         return true;
      } else {
         return arg1_mc44ca9e011d6946c != 99
            ? false
            : local3_1_mc44ca9e011d6946c == 1
               || local3_1_mc44ca9e011d6946c == 2
               || local3_1_mc44ca9e011d6946c == 3
               || local3_1_mc44ca9e011d6946c == 4
               || local3_1_mc44ca9e011d6946c == 5
               || local3_1_mc44ca9e011d6946c == 6;
      }
   }

   public void putLongArray(String arg0_m20528698d6c9e69f, List<Long> arg1_m20528698d6c9e69f) {
      this.tags.put(arg0_m20528698d6c9e69f, new LongArrayTag(arg1_m20528698d6c9e69f));
   }

   @Override
   public int hashCode() {
      return this.tags.hashCode();
   }

   public void putByteArray(String arg0_m469004e11a6e75ab, byte[] arg1_m469004e11a6e75ab) {
      this.tags.put(arg0_m469004e11a6e75ab, new ByteArrayTag(arg1_m469004e11a6e75ab));
   }

   public CompoundTag() {
      this(Maps.newHashMap());
   }

   public long getLong(String arg0_mf3715315302fe1dc) {
      try {
         if (this.contains(arg0_mf3715315302fe1dc, 99)) {
            return ((NumericTag)this.tags.get(arg0_mf3715315302fe1dc)).getAsLong();
         }
      } catch (ClassCastException var3) {
      }

      return 0L;
   }

   public void putIntArray(String arg0_md7303b0386291a7d, int[] arg1_md7303b0386291a7d) {
      this.tags.put(arg0_md7303b0386291a7d, new IntArrayTag(arg1_md7303b0386291a7d));
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   public boolean hasUUID(String arg0_m2f4c2b934e3149cb) {
      Tag local2_1_m2f4c2b934e3149cb = this.get(arg0_m2f4c2b934e3149cb);
      return local2_1_m2f4c2b934e3149cb != null
         && local2_1_m2f4c2b934e3149cb.getType() == IntArrayTag.TYPE
         && ((IntArrayTag)local2_1_m2f4c2b934e3149cb).getAsIntArray().length == 4;
   }

   public byte[] getByteArray(String arg0_m57c174a57c5f7a91) {
      try {
         if (this.contains(arg0_m57c174a57c5f7a91, 7)) {
            return ((ByteArrayTag)this.tags.get(arg0_m57c174a57c5f7a91)).getAsByteArray();
         }
      } catch (ClassCastException local2_4_m57c174a57c5f7a91) {
         throw new ReportedException(this.createReport(arg0_m57c174a57c5f7a91, ByteArrayTag.TYPE, local2_4_m57c174a57c5f7a91));
      }

      return new byte[0];
   }

   public void putBoolean(String arg0_mf640fe4437476948, boolean arg1_mf640fe4437476948) {
      this.tags.put(arg0_mf640fe4437476948, ByteTag.valueOf(arg1_mf640fe4437476948));
   }

   public void putShort(String arg0_m113a69ef882ca874, short arg1_m113a69ef882ca874) {
      this.tags.put(arg0_m113a69ef882ca874, ShortTag.valueOf(arg1_m113a69ef882ca874));
   }

   public int[] getIntArray(String arg0_m1cf386c5ee68c1ad) {
      try {
         if (this.contains(arg0_m1cf386c5ee68c1ad, 11)) {
            return ((IntArrayTag)this.tags.get(arg0_m1cf386c5ee68c1ad)).getAsIntArray();
         }
      } catch (ClassCastException local2_4_m1cf386c5ee68c1ad) {
         throw new ReportedException(this.createReport(arg0_m1cf386c5ee68c1ad, IntArrayTag.TYPE, local2_4_m1cf386c5ee68c1ad));
      }

      return new int[0];
   }

   public short getShort(String arg0_m32e80a0e0a5ad895) {
      try {
         if (this.contains(arg0_m32e80a0e0a5ad895, 99)) {
            return ((NumericTag)this.tags.get(arg0_m32e80a0e0a5ad895)).getAsShort();
         }
      } catch (ClassCastException var3) {
      }

      return 0;
   }

   public UUID getUUID(String arg0_md125c7e2ddcf8946) {
      return NbtUtils.loadUUID(this.get(arg0_md125c7e2ddcf8946));
   }

   public boolean contains(String arg0_m13e8a53660f85d6c) {
      return this.tags.containsKey(arg0_m13e8a53660f85d6c);
   }

   public float getFloat(String arg0_m67184fdbadd5bd17) {
      try {
         if (this.contains(arg0_m67184fdbadd5bd17, 99)) {
            return ((NumericTag)this.tags.get(arg0_m67184fdbadd5bd17)).getAsFloat();
         }
      } catch (ClassCastException var3) {
      }

      return 0.0F;
   }

   @Nullable
   public Tag put(String arg0_m7f970ec71eb58698, Tag arg1_m7f970ec71eb58698) {
      return this.tags.put(arg0_m7f970ec71eb58698, arg1_m7f970ec71eb58698);
   }

   public void putDouble(String arg0_mf123cb6c2f7a46bf, double arg1_mf123cb6c2f7a46bf) {
      this.tags.put(arg0_mf123cb6c2f7a46bf, DoubleTag.valueOf(arg1_mf123cb6c2f7a46bf));
   }

   public long[] getLongArray(String arg0_m0d603732c8eb199b) {
      try {
         if (this.contains(arg0_m0d603732c8eb199b, 12)) {
            return ((LongArrayTag)this.tags.get(arg0_m0d603732c8eb199b)).getAsLongArray();
         }
      } catch (ClassCastException local2_4_m0d603732c8eb199b) {
         throw new ReportedException(this.createReport(arg0_m0d603732c8eb199b, LongArrayTag.TYPE, local2_4_m0d603732c8eb199b));
      }

      return new long[0];
   }

   public void putByteArray(String arg0_ma4cc500fd9b6dbff, List<Byte> arg1_ma4cc500fd9b6dbff) {
      this.tags.put(arg0_ma4cc500fd9b6dbff, new ByteArrayTag(arg1_ma4cc500fd9b6dbff));
   }

   @Override
   public void accept(TagVisitor arg0_m7512a045f96ef310) {
      arg0_m7512a045f96ef310.visitCompound(this);
   }

   @Override
   public byte getId() {
      return 10;
   }

   private static void writeNamedTag(String arg0_m44f27c102ff325cf, Tag arg1_m44f27c102ff325cf, DataOutput arg2_m44f27c102ff325cf) throws IOException {
      arg2_m44f27c102ff325cf.writeByte(arg1_m44f27c102ff325cf.getId());
      if (arg1_m44f27c102ff325cf.getId() != 0) {
         arg2_m44f27c102ff325cf.writeUTF(arg0_m44f27c102ff325cf);
         arg1_m44f27c102ff325cf.write(arg2_m44f27c102ff325cf);
      }
   }

   static Tag readNamedTagData(
      TagType<?> arg0_m63ff1260f0f0b92b, String arg1_m63ff1260f0f0b92b, DataInput arg2_m63ff1260f0f0b92b, NbtAccounter arg3_m63ff1260f0f0b92b
   ) {
      try {
         return arg0_m63ff1260f0f0b92b.load(arg2_m63ff1260f0f0b92b, arg3_m63ff1260f0f0b92b);
      } catch (IOException local4_3_m63ff1260f0f0b92b) {
         CrashReport local5_4_m63ff1260f0f0b92b = CrashReport.forThrowable(local4_3_m63ff1260f0f0b92b, "Loading NBT data");
         CrashReportCategory local6_5_m63ff1260f0f0b92b = local5_4_m63ff1260f0f0b92b.addCategory("NBT Tag");
         local6_5_m63ff1260f0f0b92b.setDetail("Tag name", arg1_m63ff1260f0f0b92b);
         local6_5_m63ff1260f0f0b92b.setDetail("Tag type", arg0_m63ff1260f0f0b92b.getName());
         throw new ReportedNbtException(local5_4_m63ff1260f0f0b92b);
      }
   }

   private CrashReport createReport(String arg0_mb6063a0e345981c2, TagType<?> arg1_mb6063a0e345981c2, ClassCastException arg2_mb6063a0e345981c2) {
      CrashReport local4_1_mb6063a0e345981c2 = CrashReport.forThrowable(arg2_mb6063a0e345981c2, "Reading NBT data");
      CrashReportCategory local5_2_mb6063a0e345981c2 = local4_1_mb6063a0e345981c2.addCategory("Corrupt NBT tag", 1);
      local5_2_mb6063a0e345981c2.setDetail("Tag type found", () -> this.tags.get(arg0_mb6063a0e345981c2).getType().getName());
      local5_2_mb6063a0e345981c2.setDetail("Tag type expected", arg1_mb6063a0e345981c2::getName);
      local5_2_mb6063a0e345981c2.setDetail("Tag name", arg0_mb6063a0e345981c2);
      return local4_1_mb6063a0e345981c2;
   }

   public void putFloat(String arg0_ma818fdc53f9b3538, float arg1_ma818fdc53f9b3538) {
      this.tags.put(arg0_ma818fdc53f9b3538, FloatTag.valueOf(arg1_ma818fdc53f9b3538));
   }

   public void putString(String arg0_m6c0d05f12247fef7, String arg1_m6c0d05f12247fef7) {
      this.tags.put(arg0_m6c0d05f12247fef7, StringTag.valueOf(arg1_m6c0d05f12247fef7));
   }

   @Override
   public boolean equals(Object arg0_mb94f4e14bfc06e80) {
      return this == arg0_mb94f4e14bfc06e80
         ? true
         : arg0_mb94f4e14bfc06e80 instanceof CompoundTag && Objects.equals(this.tags, ((CompoundTag)arg0_mb94f4e14bfc06e80).tags);
   }

   @Override
   public void write(DataOutput arg0_maad20714249cd379) throws IOException {
      for (String local3_2_maad20714249cd379 : this.tags.keySet()) {
         Tag local4_3_maad20714249cd379 = this.tags.get(local3_2_maad20714249cd379);
         writeNamedTag(local3_2_maad20714249cd379, local4_3_maad20714249cd379, arg0_maad20714249cd379);
      }

      arg0_maad20714249cd379.writeByte(0);
   }

   public void putIntArray(String arg0_ma58731034e87ff77, List<Integer> arg1_ma58731034e87ff77) {
      this.tags.put(arg0_ma58731034e87ff77, new IntArrayTag(arg1_ma58731034e87ff77));
   }

   public void putInt(String arg0_m4ffe6abd4b499be6, int arg1_m4ffe6abd4b499be6) {
      this.tags.put(arg0_m4ffe6abd4b499be6, IntTag.valueOf(arg1_m4ffe6abd4b499be6));
   }

   @Override
   public TagType<CompoundTag> getType() {
      return TYPE;
   }

   public double getDouble(String arg0_m5d91ed029c925302) {
      try {
         if (this.contains(arg0_m5d91ed029c925302, 99)) {
            return ((NumericTag)this.tags.get(arg0_m5d91ed029c925302)).getAsDouble();
         }
      } catch (ClassCastException var3) {
      }

      return 0.0;
   }

   public void remove(String arg0_mc14990be6a866c90) {
      this.tags.remove(arg0_mc14990be6a866c90);
   }

   public CompoundTag getCompound(String arg0_m82d8b55f564bc99b) {
      try {
         if (this.contains(arg0_m82d8b55f564bc99b, 10)) {
            return (CompoundTag)this.tags.get(arg0_m82d8b55f564bc99b);
         }
      } catch (ClassCastException local2_4_m82d8b55f564bc99b) {
         throw new ReportedException(this.createReport(arg0_m82d8b55f564bc99b, TYPE, local2_4_m82d8b55f564bc99b));
      }

      return new CompoundTag();
   }

   protected CompoundTag(Map<String, Tag> arg0_mb7dc1f675c0ea60e) {
      this.tags = arg0_mb7dc1f675c0ea60e;
   }

   public byte getTagType(String arg0_m7ee54353eaa47716) {
      Tag local2_1_m7ee54353eaa47716 = this.tags.get(arg0_m7ee54353eaa47716);
      return local2_1_m7ee54353eaa47716 == null ? 0 : local2_1_m7ee54353eaa47716.getId();
   }

   protected CompoundTag shallowCopy() {
      return new CompoundTag(new HashMap<>(this.tags));
   }

   public CompoundTag copy() {
      Map<String, Tag> local1_1_md522c8d6650c6583 = Maps.newHashMap(Maps.transformValues(this.tags, Tag::copy));
      return new CompoundTag(local1_1_md522c8d6650c6583);
   }

   public byte getByte(String arg0_m2b64164dc546458d) {
      try {
         if (this.contains(arg0_m2b64164dc546458d, 99)) {
            return ((NumericTag)this.tags.get(arg0_m2b64164dc546458d)).getAsByte();
         }
      } catch (ClassCastException var3) {
      }

      return 0;
   }

   public void putLong(String arg0_md2f365df8380a9a7, long arg1_md2f365df8380a9a7) {
      this.tags.put(arg0_md2f365df8380a9a7, LongTag.valueOf(arg1_md2f365df8380a9a7));
   }

   public CompoundTag merge(CompoundTag arg0_m8de6ee543e9e00db) {
      for (String local3_2_m8de6ee543e9e00db : arg0_m8de6ee543e9e00db.tags.keySet()) {
         Tag local4_3_m8de6ee543e9e00db = arg0_m8de6ee543e9e00db.tags.get(local3_2_m8de6ee543e9e00db);
         if (local4_3_m8de6ee543e9e00db.getId() == 10) {
            if (this.contains(local3_2_m8de6ee543e9e00db, 10)) {
               CompoundTag local5_4_m8de6ee543e9e00db = this.getCompound(local3_2_m8de6ee543e9e00db);
               local5_4_m8de6ee543e9e00db.merge((CompoundTag)local4_3_m8de6ee543e9e00db);
            } else {
               this.put(local3_2_m8de6ee543e9e00db, local4_3_m8de6ee543e9e00db.copy());
            }
         } else {
            this.put(local3_2_m8de6ee543e9e00db, local4_3_m8de6ee543e9e00db.copy());
         }
      }

      return this;
   }

   public int getInt(String arg0_mc000aa48ea0ce624) {
      try {
         if (this.contains(arg0_mc000aa48ea0ce624, 99)) {
            return ((NumericTag)this.tags.get(arg0_mc000aa48ea0ce624)).getAsInt();
         }
      } catch (ClassCastException var3) {
      }

      return 0;
   }

   public ListTag getList(String arg0_md16b7b9320ce1826, int arg1_md16b7b9320ce1826) {
      try {
         if (this.getTagType(arg0_md16b7b9320ce1826) == 9) {
            ListTag local3_1_md16b7b9320ce1826 = (ListTag)this.tags.get(arg0_md16b7b9320ce1826);
            if (!local3_1_md16b7b9320ce1826.isEmpty() && local3_1_md16b7b9320ce1826.getElementType() != arg1_md16b7b9320ce1826) {
               return new ListTag();
            }

            return local3_1_md16b7b9320ce1826;
         }
      } catch (ClassCastException local3_7_md16b7b9320ce1826) {
         throw new ReportedException(this.createReport(arg0_md16b7b9320ce1826, ListTag.TYPE, local3_7_md16b7b9320ce1826));
      }

      return new ListTag();
   }

   @Override
   public int sizeInBytes() {
      int local1_1_m318e1f40627da0e3 = 48;

      for (Entry<String, Tag> local3_3_m318e1f40627da0e3 : this.tags.entrySet()) {
         local1_1_m318e1f40627da0e3 += 28 + 2 * local3_3_m318e1f40627da0e3.getKey().length();
         local1_1_m318e1f40627da0e3 += 36;
         local1_1_m318e1f40627da0e3 += local3_3_m318e1f40627da0e3.getValue().sizeInBytes();
      }

      return local1_1_m318e1f40627da0e3;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_mfdecd284d7db7dde) {
      for (Entry<String, Tag> local3_2_mfdecd284d7db7dde : this.tags.entrySet()) {
         Tag local4_3_mfdecd284d7db7dde = local3_2_mfdecd284d7db7dde.getValue();
         TagType<?> local5_4_mfdecd284d7db7dde = local4_3_mfdecd284d7db7dde.getType();
         StreamTagVisitor.EntryResult local6_5_mfdecd284d7db7dde = arg0_mfdecd284d7db7dde.visitEntry(local5_4_mfdecd284d7db7dde);
         switch (local6_5_mfdecd284d7db7dde) {
            case HALT:
               return StreamTagVisitor.ValueResult.HALT;
            case BREAK:
               return arg0_mfdecd284d7db7dde.visitContainerEnd();
            case SKIP:
               break;
            default:
               local6_5_mfdecd284d7db7dde = arg0_mfdecd284d7db7dde.visitEntry(local5_4_mfdecd284d7db7dde, local3_2_mfdecd284d7db7dde.getKey());
               switch (local6_5_mfdecd284d7db7dde) {
                  case HALT:
                     return StreamTagVisitor.ValueResult.HALT;
                  case BREAK:
                     return arg0_mfdecd284d7db7dde.visitContainerEnd();
                  case SKIP:
                     break;
                  default:
                     StreamTagVisitor.ValueResult local7_14_mfdecd284d7db7dde = local4_3_mfdecd284d7db7dde.accept(arg0_mfdecd284d7db7dde);
                     switch (local7_14_mfdecd284d7db7dde) {
                        case HALT:
                           return StreamTagVisitor.ValueResult.HALT;
                        case BREAK:
                           return arg0_mfdecd284d7db7dde.visitContainerEnd();
                     }
               }
         }
      }

      return arg0_mfdecd284d7db7dde.visitContainerEnd();
   }

   public Set<String> getAllKeys() {
      return this.tags.keySet();
   }
}
