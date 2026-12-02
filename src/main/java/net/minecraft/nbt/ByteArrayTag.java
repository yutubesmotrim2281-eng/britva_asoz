package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;

public class ByteArrayTag extends CollectionTag<ByteTag> {
   private static final int SELF_SIZE_IN_BYTES = 24;
   public static final TagType<ByteArrayTag> TYPE = new TagType.VariableSize<ByteArrayTag>() {
      private static byte[] readAccounted(DataInput arg0_m1434b43486943419, NbtAccounter arg1_m1434b43486943419) throws IOException {
         arg1_m1434b43486943419.accountBytes(24L);
         int local2_1_m1434b43486943419 = arg0_m1434b43486943419.readInt();
         arg1_m1434b43486943419.accountBytes(1L, local2_1_m1434b43486943419);
         byte[] local3_2_m1434b43486943419 = new byte[local2_1_m1434b43486943419];
         arg0_m1434b43486943419.readFully(local3_2_m1434b43486943419);
         return local3_2_m1434b43486943419;
      }

      @Override
      public String getName() {
         return "BYTE[]";
      }

      @Override
      public String getPrettyName() {
         return "TAG_Byte_Array";
      }

      @Override
      public void skip(DataInput arg0_m685401803f5be7b2, NbtAccounter arg1_m685401803f5be7b2) throws IOException {
         arg0_m685401803f5be7b2.skipBytes(arg0_m685401803f5be7b2.readInt() * 1);
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput arg0_mb6dd8e6613df50d4, StreamTagVisitor arg1_mb6dd8e6613df50d4, NbtAccounter arg2_mb6dd8e6613df50d4) throws IOException {
         return arg1_mb6dd8e6613df50d4.visit(readAccounted(arg0_mb6dd8e6613df50d4, arg2_mb6dd8e6613df50d4));
      }

      public ByteArrayTag load(DataInput arg0_me219e7a97ff85311, NbtAccounter arg1_me219e7a97ff85311) throws IOException {
         return new ByteArrayTag(readAccounted(arg0_me219e7a97ff85311, arg1_me219e7a97ff85311));
      }
   };
   private byte[] data;

   @Override
   public TagType<ByteArrayTag> getType() {
      return TYPE;
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   @Override
   public Tag copy() {
      byte[] local1_1_m08439fcd40f7d42a = new byte[this.data.length];
      System.arraycopy(this.data, 0, local1_1_m08439fcd40f7d42a, 0, this.data.length);
      return new ByteArrayTag(local1_1_m08439fcd40f7d42a);
   }

   @Override
   public int size() {
      return this.data.length;
   }

   public ByteTag remove(int arg0_m748f8dd08b3155a0) {
      byte local2_1_m748f8dd08b3155a0 = this.data[arg0_m748f8dd08b3155a0];
      this.data = ArrayUtils.remove(this.data, arg0_m748f8dd08b3155a0);
      return ByteTag.valueOf(local2_1_m748f8dd08b3155a0);
   }

   @Override
   public boolean addTag(int arg0_mb85c877e760f5865, Tag arg1_mb85c877e760f5865) {
      if (arg1_mb85c877e760f5865 instanceof NumericTag) {
         this.data = ArrayUtils.add(this.data, arg0_mb85c877e760f5865, ((NumericTag)arg1_mb85c877e760f5865).getAsByte());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_ma5cfdd7524002256) {
      return arg0_ma5cfdd7524002256.visit(this.data);
   }

   @Override
   public boolean equals(Object arg0_mdeb1fec657806252) {
      return this == arg0_mdeb1fec657806252
         ? true
         : arg0_mdeb1fec657806252 instanceof ByteArrayTag && Arrays.equals(this.data, ((ByteArrayTag)arg0_mdeb1fec657806252).data);
   }

   @Override
   public void write(DataOutput arg0_m427da65e7ff6a563) throws IOException {
      arg0_m427da65e7ff6a563.writeInt(this.data.length);
      arg0_m427da65e7ff6a563.write(this.data);
   }

   public ByteArrayTag(List<Byte> arg0_m883a86148f7000d7) {
      this(toArray(arg0_m883a86148f7000d7));
   }

   @Override
   public int sizeInBytes() {
      return 24 + 1 * this.data.length;
   }

   public ByteArrayTag(byte[] arg0_md6f064586387673c) {
      this.data = arg0_md6f064586387673c;
   }

   public ByteTag set(int arg0_mfa67bbed1ca51325, ByteTag arg1_mfa67bbed1ca51325) {
      byte local3_1_mfa67bbed1ca51325 = this.data[arg0_mfa67bbed1ca51325];
      this.data[arg0_mfa67bbed1ca51325] = arg1_mfa67bbed1ca51325.getAsByte();
      return ByteTag.valueOf(local3_1_mfa67bbed1ca51325);
   }

   @Override
   public void accept(TagVisitor arg0_m9570097edcee489e) {
      arg0_m9570097edcee489e.visitByteArray(this);
   }

   @Override
   public byte getId() {
      return 7;
   }

   public ByteTag get(int arg0_ma3afcbe20f2b4cbe) {
      return ByteTag.valueOf(this.data[arg0_ma3afcbe20f2b4cbe]);
   }

   @Override
   public boolean setTag(int arg0_m1532aa1c0ef54bd4, Tag arg1_m1532aa1c0ef54bd4) {
      if (arg1_m1532aa1c0ef54bd4 instanceof NumericTag) {
         this.data[arg0_m1532aa1c0ef54bd4] = ((NumericTag)arg1_m1532aa1c0ef54bd4).getAsByte();
         return true;
      } else {
         return false;
      }
   }

   private static byte[] toArray(List<Byte> arg0_mb610a98ee3484045) {
      byte[] local1_1_mb610a98ee3484045 = new byte[arg0_mb610a98ee3484045.size()];

      for (int local2_2_mb610a98ee3484045 = 0; local2_2_mb610a98ee3484045 < arg0_mb610a98ee3484045.size(); local2_2_mb610a98ee3484045++) {
         Byte local3_3_mb610a98ee3484045 = arg0_mb610a98ee3484045.get(local2_2_mb610a98ee3484045);
         local1_1_mb610a98ee3484045[local2_2_mb610a98ee3484045] = local3_3_mb610a98ee3484045 == null ? 0 : local3_3_mb610a98ee3484045;
      }

      return local1_1_mb610a98ee3484045;
   }

   public byte[] getAsByteArray() {
      return this.data;
   }

   @Override
   public void clear() {
      this.data = new byte[0];
   }

   @Override
   public byte getElementType() {
      return 1;
   }

   public void add(int arg0_m7efef76f5a12261f, ByteTag arg1_m7efef76f5a12261f) {
      this.data = ArrayUtils.add(this.data, arg0_m7efef76f5a12261f, arg1_m7efef76f5a12261f.getAsByte());
   }

   @Override
   public int hashCode() {
      return Arrays.hashCode(this.data);
   }
}
