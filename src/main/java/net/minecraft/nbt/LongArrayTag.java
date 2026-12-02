package net.minecraft.nbt;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;

public class LongArrayTag extends CollectionTag<LongTag> {
   private static final int SELF_SIZE_IN_BYTES = 24;
   public static final TagType<LongArrayTag> TYPE = new TagType.VariableSize<LongArrayTag>() {
      @Override
      public StreamTagVisitor.ValueResult parse(DataInput arg0_m9e46f7cc3b167c3f, StreamTagVisitor arg1_m9e46f7cc3b167c3f, NbtAccounter arg2_m9e46f7cc3b167c3f) throws IOException {
         return arg1_m9e46f7cc3b167c3f.visit(readAccounted(arg0_m9e46f7cc3b167c3f, arg2_m9e46f7cc3b167c3f));
      }

      public LongArrayTag load(DataInput arg0_m636cb2da6b8c7cd2, NbtAccounter arg1_m636cb2da6b8c7cd2) throws IOException {
         return new LongArrayTag(readAccounted(arg0_m636cb2da6b8c7cd2, arg1_m636cb2da6b8c7cd2));
      }

      @Override
      public String getName() {
         return "LONG[]";
      }

      @Override
      public void skip(DataInput arg0_m408938c39d3fe830, NbtAccounter arg1_m408938c39d3fe830) throws IOException {
         arg0_m408938c39d3fe830.skipBytes(arg0_m408938c39d3fe830.readInt() * 8);
      }

      private static long[] readAccounted(DataInput arg0_m38b5348992749ec4, NbtAccounter arg1_m38b5348992749ec4) throws IOException {
         arg1_m38b5348992749ec4.accountBytes(24L);
         int local2_1_m38b5348992749ec4 = arg0_m38b5348992749ec4.readInt();
         arg1_m38b5348992749ec4.accountBytes(8L, local2_1_m38b5348992749ec4);
         long[] local3_2_m38b5348992749ec4 = new long[local2_1_m38b5348992749ec4];

         for (int local4_3_m38b5348992749ec4 = 0; local4_3_m38b5348992749ec4 < local2_1_m38b5348992749ec4; local4_3_m38b5348992749ec4++) {
            local3_2_m38b5348992749ec4[local4_3_m38b5348992749ec4] = arg0_m38b5348992749ec4.readLong();
         }

         return local3_2_m38b5348992749ec4;
      }

      @Override
      public String getPrettyName() {
         return "TAG_Long_Array";
      }
   };
   private long[] data;

   public LongArrayTag copy() {
      long[] local1_1_m185f151b007fd2d4 = new long[this.data.length];
      System.arraycopy(this.data, 0, local1_1_m185f151b007fd2d4, 0, this.data.length);
      return new LongArrayTag(local1_1_m185f151b007fd2d4);
   }

   @Override
   public boolean equals(Object arg0_mad069a7b2de627a2) {
      return this == arg0_mad069a7b2de627a2
         ? true
         : arg0_mad069a7b2de627a2 instanceof LongArrayTag && Arrays.equals(this.data, ((LongArrayTag)arg0_mad069a7b2de627a2).data);
   }

   public LongTag set(int arg0_m5d9d89ba07e3ff1f, LongTag arg1_m5d9d89ba07e3ff1f) {
      long local3_1_m5d9d89ba07e3ff1f = this.data[arg0_m5d9d89ba07e3ff1f];
      this.data[arg0_m5d9d89ba07e3ff1f] = arg1_m5d9d89ba07e3ff1f.getAsLong();
      return LongTag.valueOf(local3_1_m5d9d89ba07e3ff1f);
   }

   @Override
   public void accept(TagVisitor arg0_me5e9c111feff33a6) {
      arg0_me5e9c111feff33a6.visitLongArray(this);
   }

   public LongTag remove(int arg0_ma7b12742433a193f) {
      long local2_1_ma7b12742433a193f = this.data[arg0_ma7b12742433a193f];
      this.data = ArrayUtils.remove(this.data, arg0_ma7b12742433a193f);
      return LongTag.valueOf(local2_1_ma7b12742433a193f);
   }

   @Override
   public void clear() {
      this.data = new long[0];
   }

   @Override
   public TagType<LongArrayTag> getType() {
      return TYPE;
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   public LongArrayTag(List<Long> arg0_m04992105277b5d0c) {
      this(toArray(arg0_m04992105277b5d0c));
   }

   @Override
   public boolean setTag(int arg0_mec29406df8b4d708, Tag arg1_mec29406df8b4d708) {
      if (arg1_mec29406df8b4d708 instanceof NumericTag) {
         this.data[arg0_mec29406df8b4d708] = ((NumericTag)arg1_mec29406df8b4d708).getAsLong();
         return true;
      } else {
         return false;
      }
   }

   private static long[] toArray(List<Long> arg0_mfc285247423e7a1c) {
      long[] local1_1_mfc285247423e7a1c = new long[arg0_mfc285247423e7a1c.size()];

      for (int local2_2_mfc285247423e7a1c = 0; local2_2_mfc285247423e7a1c < arg0_mfc285247423e7a1c.size(); local2_2_mfc285247423e7a1c++) {
         Long local3_3_mfc285247423e7a1c = arg0_mfc285247423e7a1c.get(local2_2_mfc285247423e7a1c);
         local1_1_mfc285247423e7a1c[local2_2_mfc285247423e7a1c] = local3_3_mfc285247423e7a1c == null ? 0L : local3_3_mfc285247423e7a1c;
      }

      return local1_1_mfc285247423e7a1c;
   }

   public void add(int arg0_mc600073a29667bdb, LongTag arg1_mc600073a29667bdb) {
      this.data = ArrayUtils.add(this.data, arg0_mc600073a29667bdb, arg1_mc600073a29667bdb.getAsLong());
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_mb0207f5d567c4b82) {
      return arg0_mb0207f5d567c4b82.visit(this.data);
   }

   @Override
   public void write(DataOutput arg0_m1a37eba68a9b161f) throws IOException {
      arg0_m1a37eba68a9b161f.writeInt(this.data.length);

      for (long local5_2_m1a37eba68a9b161f : this.data) {
         arg0_m1a37eba68a9b161f.writeLong(local5_2_m1a37eba68a9b161f);
      }
   }

   public LongArrayTag(LongSet arg0_m47d38be12c56174a) {
      this.data = arg0_m47d38be12c56174a.toLongArray();
   }

   public LongTag get(int arg0_mf7b40cd72fa06af0) {
      return LongTag.valueOf(this.data[arg0_mf7b40cd72fa06af0]);
   }

   @Override
   public byte getElementType() {
      return 4;
   }

   @Override
   public int size() {
      return this.data.length;
   }

   @Override
   public byte getId() {
      return 12;
   }

   @Override
   public int hashCode() {
      return Arrays.hashCode(this.data);
   }

   @Override
   public int sizeInBytes() {
      return 24 + 8 * this.data.length;
   }

   public long[] getAsLongArray() {
      return this.data;
   }

   public LongArrayTag(long[] arg0_mcc3b900ec4a30de9) {
      this.data = arg0_mcc3b900ec4a30de9;
   }

   @Override
   public boolean addTag(int arg0_m3f825dcb91e2cce6, Tag arg1_m3f825dcb91e2cce6) {
      if (arg1_m3f825dcb91e2cce6 instanceof NumericTag) {
         this.data = ArrayUtils.add(this.data, arg0_m3f825dcb91e2cce6, ((NumericTag)arg1_m3f825dcb91e2cce6).getAsLong());
         return true;
      } else {
         return false;
      }
   }
}
