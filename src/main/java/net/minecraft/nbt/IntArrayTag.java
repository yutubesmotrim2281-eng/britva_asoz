package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;

public class IntArrayTag extends CollectionTag<IntTag> {
   private static final int SELF_SIZE_IN_BYTES = 24;
   public static final TagType<IntArrayTag> TYPE = new TagType.VariableSize<IntArrayTag>() {
      @Override
      public String getName() {
         return "INT[]";
      }

      private static int[] readAccounted(DataInput arg0_mefbc2ba1ec4de7bb, NbtAccounter arg1_mefbc2ba1ec4de7bb) throws IOException {
         arg1_mefbc2ba1ec4de7bb.accountBytes(24L);
         int local2_1_mefbc2ba1ec4de7bb = arg0_mefbc2ba1ec4de7bb.readInt();
         arg1_mefbc2ba1ec4de7bb.accountBytes(4L, local2_1_mefbc2ba1ec4de7bb);
         int[] local3_2_mefbc2ba1ec4de7bb = new int[local2_1_mefbc2ba1ec4de7bb];

         for (int local4_3_mefbc2ba1ec4de7bb = 0; local4_3_mefbc2ba1ec4de7bb < local2_1_mefbc2ba1ec4de7bb; local4_3_mefbc2ba1ec4de7bb++) {
            local3_2_mefbc2ba1ec4de7bb[local4_3_mefbc2ba1ec4de7bb] = arg0_mefbc2ba1ec4de7bb.readInt();
         }

         return local3_2_mefbc2ba1ec4de7bb;
      }

      @Override
      public void skip(DataInput arg0_m70434bf152596a05, NbtAccounter arg1_m70434bf152596a05) throws IOException {
         arg0_m70434bf152596a05.skipBytes(arg0_m70434bf152596a05.readInt() * 4);
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput arg0_m75b51f7bcb323d98, StreamTagVisitor arg1_m75b51f7bcb323d98, NbtAccounter arg2_m75b51f7bcb323d98) throws IOException {
         return arg1_m75b51f7bcb323d98.visit(readAccounted(arg0_m75b51f7bcb323d98, arg2_m75b51f7bcb323d98));
      }

      public IntArrayTag load(DataInput arg0_m99510bb6ec77738e, NbtAccounter arg1_m99510bb6ec77738e) throws IOException {
         return new IntArrayTag(readAccounted(arg0_m99510bb6ec77738e, arg1_m99510bb6ec77738e));
      }

      @Override
      public String getPrettyName() {
         return "TAG_Int_Array";
      }
   };
   private int[] data;

   public void add(int arg0_mb167caae9d3e04de, IntTag arg1_mb167caae9d3e04de) {
      this.data = ArrayUtils.add(this.data, arg0_mb167caae9d3e04de, arg1_mb167caae9d3e04de.getAsInt());
   }

   @Override
   public boolean setTag(int arg0_me1dae10aed51180c, Tag arg1_me1dae10aed51180c) {
      if (arg1_me1dae10aed51180c instanceof NumericTag) {
         this.data[arg0_me1dae10aed51180c] = ((NumericTag)arg1_me1dae10aed51180c).getAsInt();
         return true;
      } else {
         return false;
      }
   }

   public IntArrayTag(int[] arg0_m02eaa86a889d1970) {
      this.data = arg0_m02eaa86a889d1970;
   }

   @Override
   public TagType<IntArrayTag> getType() {
      return TYPE;
   }

   public IntTag remove(int arg0_m80634193610c734c) {
      int local2_1_m80634193610c734c = this.data[arg0_m80634193610c734c];
      this.data = ArrayUtils.remove(this.data, arg0_m80634193610c734c);
      return IntTag.valueOf(local2_1_m80634193610c734c);
   }

   @Override
   public byte getId() {
      return 11;
   }

   @Override
   public byte getElementType() {
      return 3;
   }

   public IntTag get(int arg0_m2a5683257ffd9ff6) {
      return IntTag.valueOf(this.data[arg0_m2a5683257ffd9ff6]);
   }

   @Override
   public int hashCode() {
      return Arrays.hashCode(this.data);
   }

   @Override
   public int sizeInBytes() {
      return 24 + 4 * this.data.length;
   }

   public IntArrayTag(List<Integer> arg0_m04389435a5003db6) {
      this(toArray(arg0_m04389435a5003db6));
   }

   @Override
   public void write(DataOutput arg0_me3a2fdf143a11d68) throws IOException {
      arg0_me3a2fdf143a11d68.writeInt(this.data.length);

      for (int local5_2_me3a2fdf143a11d68 : this.data) {
         arg0_me3a2fdf143a11d68.writeInt(local5_2_me3a2fdf143a11d68);
      }
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_mffee977bdaf9a25d) {
      return arg0_mffee977bdaf9a25d.visit(this.data);
   }

   @Override
   public void clear() {
      this.data = new int[0];
   }

   public int[] getAsIntArray() {
      return this.data;
   }

   @Override
   public int size() {
      return this.data.length;
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   @Override
   public boolean addTag(int arg0_m773db012cbc30599, Tag arg1_m773db012cbc30599) {
      if (arg1_m773db012cbc30599 instanceof NumericTag) {
         this.data = ArrayUtils.add(this.data, arg0_m773db012cbc30599, ((NumericTag)arg1_m773db012cbc30599).getAsInt());
         return true;
      } else {
         return false;
      }
   }

   public IntTag set(int arg0_m25c1f44d4552e577, IntTag arg1_m25c1f44d4552e577) {
      int local3_1_m25c1f44d4552e577 = this.data[arg0_m25c1f44d4552e577];
      this.data[arg0_m25c1f44d4552e577] = arg1_m25c1f44d4552e577.getAsInt();
      return IntTag.valueOf(local3_1_m25c1f44d4552e577);
   }

   @Override
   public void accept(TagVisitor arg0_m6846e0e4311c9269) {
      arg0_m6846e0e4311c9269.visitIntArray(this);
   }

   private static int[] toArray(List<Integer> arg0_mba32d26c908cee81) {
      int[] local1_1_mba32d26c908cee81 = new int[arg0_mba32d26c908cee81.size()];

      for (int local2_2_mba32d26c908cee81 = 0; local2_2_mba32d26c908cee81 < arg0_mba32d26c908cee81.size(); local2_2_mba32d26c908cee81++) {
         Integer local3_3_mba32d26c908cee81 = arg0_mba32d26c908cee81.get(local2_2_mba32d26c908cee81);
         local1_1_mba32d26c908cee81[local2_2_mba32d26c908cee81] = local3_3_mba32d26c908cee81 == null ? 0 : local3_3_mba32d26c908cee81;
      }

      return local1_1_mba32d26c908cee81;
   }

   public IntArrayTag copy() {
      int[] local1_1_m33a2915d1891195d = new int[this.data.length];
      System.arraycopy(this.data, 0, local1_1_m33a2915d1891195d, 0, this.data.length);
      return new IntArrayTag(local1_1_m33a2915d1891195d);
   }

   @Override
   public boolean equals(Object arg0_m7bbcbade3cd7ad31) {
      return this == arg0_m7bbcbade3cd7ad31
         ? true
         : arg0_m7bbcbade3cd7ad31 instanceof IntArrayTag && Arrays.equals(this.data, ((IntArrayTag)arg0_m7bbcbade3cd7ad31).data);
   }
}
