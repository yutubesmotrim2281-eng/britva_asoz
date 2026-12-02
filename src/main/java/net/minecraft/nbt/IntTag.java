package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class IntTag extends NumericTag {
   private static final int SELF_SIZE_IN_BYTES = 12;
   public static final TagType<IntTag> TYPE = new TagType.StaticSize<IntTag>() {
      public IntTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return IntTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public String getName() {
         return "INT";
      }

      @Override
      public boolean isValue() {
         return true;
      }

      @Override
      public int size() {
         return 4;
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      private static int readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(12L);
         return var0.readInt();
      }

      @Override
      public String getPrettyName() {
         return "TAG_Int";
      }
   };
   private final int data;

   @Override
   public boolean equals(Object arg0_m7354f27c67267370) {
      return this == arg0_m7354f27c67267370 ? true : arg0_m7354f27c67267370 instanceof IntTag && this.data == ((IntTag)arg0_m7354f27c67267370).data;
   }

   @Override
   public TagType<IntTag> getType() {
      return TYPE;
   }

   IntTag(int arg0_mfe7d7e3c39c31cc1) {
      this.data = arg0_mfe7d7e3c39c31cc1;
   }

   @Override
   public int sizeInBytes() {
      return 12;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_m47981c38811327b7) {
      return arg0_m47981c38811327b7.visit(this.data);
   }

   @Override
   public double getAsDouble() {
      return this.data;
   }

   @Override
   public byte getAsByte() {
      return (byte)(this.data & 0xFF);
   }

   public IntTag copy() {
      return this;
   }

   @Override
   public short getAsShort() {
      return (short)(this.data & 65535);
   }

   @Override
   public int getAsInt() {
      return this.data;
   }

   @Override
   public void write(DataOutput arg0_mec7135456ede183e) throws IOException {
      arg0_mec7135456ede183e.writeInt(this.data);
   }

   @Override
   public Number getAsNumber() {
      return this.data;
   }

   public static IntTag valueOf(int arg0_m4f8bf2b32084dd9d) {
      return arg0_m4f8bf2b32084dd9d >= -128 && arg0_m4f8bf2b32084dd9d <= 1024
         ? IntTag.Cache.cache[arg0_m4f8bf2b32084dd9d - -128]
         : new IntTag(arg0_m4f8bf2b32084dd9d);
   }

   @Override
   public float getAsFloat() {
      return this.data;
   }

   @Override
   public void accept(TagVisitor arg0_mb69a59333956c0a1) {
      arg0_mb69a59333956c0a1.visitInt(this);
   }

   @Override
   public long getAsLong() {
      return this.data;
   }

   @Override
   public byte getId() {
      return 3;
   }

   @Override
   public int hashCode() {
      return this.data;
   }

   static class Cache {
      private static final int HIGH = 1024;
      private static final int LOW = -128;
      static final IntTag[] cache = new IntTag[1153];

      static {
         for (int local0_0_m74dbb12941479c5b = 0; local0_0_m74dbb12941479c5b < cache.length; local0_0_m74dbb12941479c5b++) {
            cache[local0_0_m74dbb12941479c5b] = new IntTag(-128 + local0_0_m74dbb12941479c5b);
         }
      }

      private Cache() {
      }
   }
}
