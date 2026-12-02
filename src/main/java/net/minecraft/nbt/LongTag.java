package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class LongTag extends NumericTag {
   private static final int SELF_SIZE_IN_BYTES = 16;
   public static final TagType<LongTag> TYPE = new TagType.StaticSize<LongTag>() {
      @Override
      public String getPrettyName() {
         return "TAG_Long";
      }

      @Override
      public boolean isValue() {
         return true;
      }

      public LongTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return LongTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      private static long readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(16L);
         return var0.readLong();
      }

      @Override
      public String getName() {
         return "LONG";
      }

      @Override
      public int size() {
         return 8;
      }
   };
   private final long data;

   @Override
   public long getAsLong() {
      return this.data;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_m05f8d5a3ae891e0c) {
      return arg0_m05f8d5a3ae891e0c.visit(this.data);
   }

   @Override
   public short getAsShort() {
      return (short)(this.data & 65535L);
   }

   @Override
   public void accept(TagVisitor arg0_me21afb9ed715b159) {
      arg0_me21afb9ed715b159.visitLong(this);
   }

   LongTag(long arg0_m87088da87e34e513) {
      this.data = arg0_m87088da87e34e513;
   }

   @Override
   public void write(DataOutput arg0_m5773546a55cdbd26) throws IOException {
      arg0_m5773546a55cdbd26.writeLong(this.data);
   }

   @Override
   public byte getAsByte() {
      return (byte)(this.data & 255L);
   }

   @Override
   public int hashCode() {
      return (int)(this.data ^ this.data >>> 32);
   }

   @Override
   public byte getId() {
      return 4;
   }

   @Override
   public Number getAsNumber() {
      return this.data;
   }

   @Override
   public int getAsInt() {
      return (int)(this.data & -1L);
   }

   public static LongTag valueOf(long arg0_m36b92dffabbddb07) {
      return arg0_m36b92dffabbddb07 >= -128L && arg0_m36b92dffabbddb07 <= 1024L
         ? LongTag.Cache.cache[(int)arg0_m36b92dffabbddb07 - -128]
         : new LongTag(arg0_m36b92dffabbddb07);
   }

   public LongTag copy() {
      return this;
   }

   @Override
   public float getAsFloat() {
      return (float)this.data;
   }

   @Override
   public double getAsDouble() {
      return this.data;
   }

   @Override
   public TagType<LongTag> getType() {
      return TYPE;
   }

   @Override
   public boolean equals(Object arg0_me7eb162cb840bdb3) {
      return this == arg0_me7eb162cb840bdb3 ? true : arg0_me7eb162cb840bdb3 instanceof LongTag && this.data == ((LongTag)arg0_me7eb162cb840bdb3).data;
   }

   @Override
   public int sizeInBytes() {
      return 16;
   }

   static class Cache {
      private static final int HIGH = 1024;
      private static final int LOW = -128;
      static final LongTag[] cache = new LongTag[1153];

      static {
         for (int local0_0_mcbe3571da0549447 = 0; local0_0_mcbe3571da0549447 < cache.length; local0_0_mcbe3571da0549447++) {
            cache[local0_0_mcbe3571da0549447] = new LongTag(-128 + local0_0_mcbe3571da0549447);
         }
      }

      private Cache() {
      }
   }
}
