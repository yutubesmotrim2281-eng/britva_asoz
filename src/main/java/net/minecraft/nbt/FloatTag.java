package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.Mth;

public class FloatTag extends NumericTag {
   private static final int SELF_SIZE_IN_BYTES = 12;
   public static final FloatTag ZERO = new FloatTag(0.0F);
   public static final TagType<FloatTag> TYPE = new TagType.StaticSize<FloatTag>() {
      public FloatTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return FloatTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      private static float readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(12L);
         return var0.readFloat();
      }

      @Override
      public String getPrettyName() {
         return "TAG_Float";
      }

      @Override
      public boolean isValue() {
         return true;
      }

      @Override
      public String getName() {
         return "FLOAT";
      }

      @Override
      public int size() {
         return 4;
      }
   };
   private final float data;

   @Override
   public long getAsLong() {
      return (long)this.data;
   }

   @Override
   public void write(DataOutput arg0_m2dd2559c25810a9c) throws IOException {
      arg0_m2dd2559c25810a9c.writeFloat(this.data);
   }

   public FloatTag copy() {
      return this;
   }

   @Override
   public TagType<FloatTag> getType() {
      return TYPE;
   }

   @Override
   public int sizeInBytes() {
      return 12;
   }

   @Override
   public boolean equals(Object arg0_meb522b6559bdcc1e) {
      return this == arg0_meb522b6559bdcc1e ? true : arg0_meb522b6559bdcc1e instanceof FloatTag && this.data == ((FloatTag)arg0_meb522b6559bdcc1e).data;
   }

   @Override
   public void accept(TagVisitor arg0_m6d15423d99ca14bb) {
      arg0_m6d15423d99ca14bb.visitFloat(this);
   }

   public static FloatTag valueOf(float arg0_me8fb3d26804bafe1) {
      return arg0_me8fb3d26804bafe1 == 0.0F ? ZERO : new FloatTag(arg0_me8fb3d26804bafe1);
   }

   @Override
   public int getAsInt() {
      return Mth.floor(this.data);
   }

   @Override
   public Number getAsNumber() {
      return this.data;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_ma02b8ac307bfbd3a) {
      return arg0_ma02b8ac307bfbd3a.visit(this.data);
   }

   @Override
   public int hashCode() {
      return Float.floatToIntBits(this.data);
   }

   @Override
   public double getAsDouble() {
      return this.data;
   }

   @Override
   public float getAsFloat() {
      return this.data;
   }

   private FloatTag(float arg0_me16ffc6be25dace2) {
      this.data = arg0_me16ffc6be25dace2;
   }

   @Override
   public byte getId() {
      return 5;
   }

   @Override
   public byte getAsByte() {
      return (byte)(Mth.floor(this.data) & 0xFF);
   }

   @Override
   public short getAsShort() {
      return (short)(Mth.floor(this.data) & 65535);
   }
}
