package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class ByteTag extends NumericTag {
   private static final int SELF_SIZE_IN_BYTES = 9;
   public static final TagType<ByteTag> TYPE = new TagType.StaticSize<ByteTag>() {
      @Override
      public int size() {
         return 1;
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      private static byte readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(9L);
         return var0.readByte();
      }

      public ByteTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return ByteTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public boolean isValue() {
         return true;
      }

      @Override
      public String getPrettyName() {
         return "TAG_Byte";
      }

      @Override
      public String getName() {
         return "BYTE";
      }
   };
   public static final ByteTag ZERO = valueOf((byte)0);
   public static final ByteTag ONE = valueOf((byte)1);
   private final byte data;

   public static ByteTag valueOf(boolean arg0_mf4612dec49958671) {
      return arg0_mf4612dec49958671 ? ONE : ZERO;
   }

   @Override
   public short getAsShort() {
      return this.data;
   }

   @Override
   public boolean equals(Object arg0_m8fdae26392d27320) {
      return this == arg0_m8fdae26392d27320 ? true : arg0_m8fdae26392d27320 instanceof ByteTag && this.data == ((ByteTag)arg0_m8fdae26392d27320).data;
   }

   public ByteTag copy() {
      return this;
   }

   @Override
   public void write(DataOutput arg0_mc0d710ed5f15f505) throws IOException {
      arg0_mc0d710ed5f15f505.writeByte(this.data);
   }

   public static ByteTag valueOf(byte arg0_m21d536f269d63f14) {
      return ByteTag.Cache.cache[128 + arg0_m21d536f269d63f14];
   }

   @Override
   public byte getAsByte() {
      return this.data;
   }

   @Override
   public float getAsFloat() {
      return this.data;
   }

   @Override
   public double getAsDouble() {
      return this.data;
   }

   @Override
   public TagType<ByteTag> getType() {
      return TYPE;
   }

   ByteTag(byte arg0_m6a3648b196bdf7ef) {
      this.data = arg0_m6a3648b196bdf7ef;
   }

   @Override
   public byte getId() {
      return 1;
   }

   @Override
   public int getAsInt() {
      return this.data;
   }

   @Override
   public long getAsLong() {
      return this.data;
   }

   @Override
   public int hashCode() {
      return this.data;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_medccfbc45da5b57a) {
      return arg0_medccfbc45da5b57a.visit(this.data);
   }

   @Override
   public int sizeInBytes() {
      return 9;
   }

   @Override
   public void accept(TagVisitor arg0_m2b100787e3921384) {
      arg0_m2b100787e3921384.visitByte(this);
   }

   @Override
   public Number getAsNumber() {
      return this.data;
   }

   static class Cache {
      static final ByteTag[] cache = new ByteTag[256];

      private Cache() {
      }

      static {
         for (int local0_0_ma33286c9012ba14a = 0; local0_0_ma33286c9012ba14a < cache.length; local0_0_ma33286c9012ba14a++) {
            cache[local0_0_ma33286c9012ba14a] = new ByteTag((byte)(local0_0_ma33286c9012ba14a - 128));
         }
      }
   }
}
