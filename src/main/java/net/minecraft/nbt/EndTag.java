package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class EndTag implements Tag {
   private static final int SELF_SIZE_IN_BYTES = 8;
   public static final TagType<EndTag> TYPE = new TagType<EndTag>() {
      @Override
      public String getPrettyName() {
         return "TAG_End";
      }

      @Override
      public String getName() {
         return "END";
      }

      @Override
      public boolean isValue() {
         return true;
      }

      public EndTag load(DataInput arg0_mfe50e1e0e97d7a21, NbtAccounter arg1_mfe50e1e0e97d7a21) {
         arg1_mfe50e1e0e97d7a21.accountBytes(8L);
         return EndTag.INSTANCE;
      }

      @Override
      public void skip(DataInput arg0_mab11e92fb0b13b46, int arg1_mab11e92fb0b13b46, NbtAccounter arg2_mab11e92fb0b13b46) {
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput arg0_m42ddd3003dc9d9bd, StreamTagVisitor arg1_m42ddd3003dc9d9bd, NbtAccounter arg2_m42ddd3003dc9d9bd) {
         arg2_m42ddd3003dc9d9bd.accountBytes(8L);
         return arg1_m42ddd3003dc9d9bd.visitEnd();
      }

      @Override
      public void skip(DataInput arg0_mf13ddfc7b9449709, NbtAccounter arg1_mf13ddfc7b9449709) {
      }
   };
   public static final EndTag INSTANCE = new EndTag();

   public EndTag copy() {
      return this;
   }

   private EndTag() {
   }

   @Override
   public int sizeInBytes() {
      return 8;
   }

   @Override
   public void write(DataOutput var1) throws IOException {
   }

   @Override
   public void accept(TagVisitor var1) {
      var1.visitEnd(this);
   }

   @Override
   public TagType<EndTag> getType() {
      return TYPE;
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor var1) {
      return var1.visitEnd();
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   @Override
   public byte getId() {
      return 0;
   }
}
