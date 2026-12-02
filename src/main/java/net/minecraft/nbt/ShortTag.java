package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class ShortTag extends NumericTag {
   private static final int SELF_SIZE_IN_BYTES = 10;
   public static final TagType<ShortTag> TYPE = new TagType.StaticSize<ShortTag>() {
      private static short readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(10L);
         return var0.readShort();
      }

      @Override
      public boolean isValue() {
         return true;
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      @Override
      public int size() {
         return 2;
      }

      @Override
      public String getName() {
         return "SHORT";
      }

      public ShortTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return ShortTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public String getPrettyName() {
         return "TAG_Short";
      }
   };
   private final short data;

   @Override
   public void write(DataOutput arg0_md099636a3835bc6b) throws IOException {
      arg0_md099636a3835bc6b.writeShort(this.data);
   }

   public ShortTag copy() {
      return this;
   }

   @Override
   public byte getId() {
      return 2;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_md5de5a8dd647e8ee) {
      return arg0_md5de5a8dd647e8ee.visit(this.data);
   }

   @Override
   public Number getAsNumber() {
      return this.data;
   }

   @Override
   public boolean equals(Object arg0_m5f3ba685471f50ac) {
      return this == arg0_m5f3ba685471f50ac ? true : arg0_m5f3ba685471f50ac instanceof ShortTag && this.data == ((ShortTag)arg0_m5f3ba685471f50ac).data;
   }

   public static ShortTag valueOf(short arg0_m59c61c0f969a494d) {
      return arg0_m59c61c0f969a494d >= -128 && arg0_m59c61c0f969a494d <= 1024
         ? ShortTag.Cache.cache[arg0_m59c61c0f969a494d - -128]
         : new ShortTag(arg0_m59c61c0f969a494d);
   }

   ShortTag(short arg0_ma8750d8353dcfd8c) {
      this.data = arg0_ma8750d8353dcfd8c;
   }

   @Override
   public double getAsDouble() {
      return this.data;
   }

   @Override
   public int sizeInBytes() {
      return 10;
   }

   @Override
   public int getAsInt() {
      return this.data;
   }

   @Override
   public float getAsFloat() {
      return this.data;
   }

   @Override
   public byte getAsByte() {
      return (byte)(this.data & 0xFF);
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
   public TagType<ShortTag> getType() {
      return TYPE;
   }

   @Override
   public short getAsShort() {
      return this.data;
   }

   @Override
   public void accept(TagVisitor arg0_m172967e04094049a) {
      arg0_m172967e04094049a.visitShort(this);
   }

   static class Cache {
      private static final int HIGH = 1024;
      private static final int LOW = -128;
      static final ShortTag[] cache = new ShortTag[1153];

      static {
         for (int local0_0_m5c7101d7f2c02762 = 0; local0_0_m5c7101d7f2c02762 < cache.length; local0_0_m5c7101d7f2c02762++) {
            cache[local0_0_m5c7101d7f2c02762] = new ShortTag((short)(-128 + local0_0_m5c7101d7f2c02762));
         }
      }

      private Cache() {
      }
   }
}
