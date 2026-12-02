package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.Mth;

public class DoubleTag extends NumericTag {
   private static final int SELF_SIZE_IN_BYTES = 16;
   public static final DoubleTag ZERO = new DoubleTag(0.0);
   public static final TagType<DoubleTag> TYPE = new TagType.StaticSize<DoubleTag>() {
      @Override
      public int size() {
         return 8;
      }

      private static double readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(16L);
         return var0.readDouble();
      }

      @Override
      public boolean isValue() {
         return true;
      }

      @Override
      public String getPrettyName() {
         return "TAG_Double";
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      public DoubleTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return DoubleTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public String getName() {
         return "DOUBLE";
      }
   };
   private final double data;

   @Override
   public int hashCode() {
      long local1_1_mad7f6a45fba27926 = Double.doubleToLongBits(this.data);
      return (int)(local1_1_mad7f6a45fba27926 ^ local1_1_mad7f6a45fba27926 >>> 32);
   }

   @Override
   public int getAsInt() {
      return Mth.floor(this.data);
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_m2d911072bbe1128d) {
      return arg0_m2d911072bbe1128d.visit(this.data);
   }

   @Override
   public void write(DataOutput arg0_m8702b127c5cfe33d) throws IOException {
      arg0_m8702b127c5cfe33d.writeDouble(this.data);
   }

   @Override
   public int sizeInBytes() {
      return 16;
   }

   @Override
   public boolean equals(Object arg0_m15a87937d8c2eaa2) {
      return this == arg0_m15a87937d8c2eaa2 ? true : arg0_m15a87937d8c2eaa2 instanceof DoubleTag && this.data == ((DoubleTag)arg0_m15a87937d8c2eaa2).data;
   }

   @Override
   public double getAsDouble() {
      return this.data;
   }

   public DoubleTag copy() {
      return this;
   }

   @Override
   public long getAsLong() {
      return (long)Math.floor(this.data);
   }

   public static DoubleTag valueOf(double arg0_mda273985dab223aa) {
      return arg0_mda273985dab223aa == 0.0 ? ZERO : new DoubleTag(arg0_mda273985dab223aa);
   }

   @Override
   public TagType<DoubleTag> getType() {
      return TYPE;
   }

   @Override
   public Number getAsNumber() {
      return this.data;
   }

   private DoubleTag(double arg0_m6a2fe9b0200f3ccf) {
      this.data = arg0_m6a2fe9b0200f3ccf;
   }

   @Override
   public byte getAsByte() {
      return (byte)(Mth.floor(this.data) & 0xFF);
   }

   @Override
   public float getAsFloat() {
      return (float)this.data;
   }

   @Override
   public short getAsShort() {
      return (short)(Mth.floor(this.data) & 65535);
   }

   @Override
   public byte getId() {
      return 6;
   }

   @Override
   public void accept(TagVisitor arg0_m3f6c9259b97c9d85) {
      arg0_m3f6c9259b97c9d85.visitDouble(this);
   }
}
