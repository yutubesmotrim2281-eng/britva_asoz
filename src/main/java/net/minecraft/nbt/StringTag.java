package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;

public class StringTag implements Tag {
   private static final int SELF_SIZE_IN_BYTES = 36;
   public static final TagType<StringTag> TYPE = new TagType.VariableSize<StringTag>() {
      public StringTag load(DataInput var1, NbtAccounter var2) throws IOException {
         return StringTag.valueOf(readAccounted(var1, var2));
      }

      @Override
      public String getName() {
         return "STRING";
      }

      @Override
      public void skip(DataInput var1, NbtAccounter var2) throws IOException {
         StringTag.skipString(var1);
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException {
         return var2.visit(readAccounted(var1, var3));
      }

      private static String readAccounted(DataInput var0, NbtAccounter var1) throws IOException {
         var1.accountBytes(36L);
         String var2 = var0.readUTF();
         var1.accountBytes(2L, var2.length());
         return var2;
      }

      @Override
      public boolean isValue() {
         return true;
      }

      @Override
      public String getPrettyName() {
         return "TAG_String";
      }
   };
   private static final StringTag EMPTY = new StringTag("");
   private static final char DOUBLE_QUOTE = '"';
   private static final char SINGLE_QUOTE = '\'';
   private static final char ESCAPE = '\\';
   private static final char NOT_SET = '\u0000';
   private final String data;

   @Override
   public int sizeInBytes() {
      return 36 + 2 * this.data.length();
   }

   public StringTag copy() {
      return this;
   }

   @Override
   public String getAsString() {
      return this.data;
   }

   private StringTag(String arg0_mffd62f3e254828fc) {
      Objects.requireNonNull(arg0_mffd62f3e254828fc, "Null string not allowed");
      this.data = arg0_mffd62f3e254828fc;
   }

   @Override
   public TagType<StringTag> getType() {
      return TYPE;
   }

   @Override
   public void write(DataOutput arg0_m94ee7836cb499cdd) throws IOException {
      arg0_m94ee7836cb499cdd.writeUTF(this.data);
   }

   @Override
   public String toString() {
      return Tag.super.getAsString();
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_m68dc481d512f90c4) {
      return arg0_m68dc481d512f90c4.visit(this.data);
   }

   public static StringTag valueOf(String arg0_mbfd698a8581cfdd7) {
      return arg0_mbfd698a8581cfdd7.isEmpty() ? EMPTY : new StringTag(arg0_mbfd698a8581cfdd7);
   }

   public static void skipString(DataInput arg0_mf5a2e3205d38ac93) throws IOException {
      arg0_mf5a2e3205d38ac93.skipBytes(arg0_mf5a2e3205d38ac93.readUnsignedShort());
   }

   @Override
   public boolean equals(Object arg0_m7119d4f3c34f6027) {
      return this == arg0_m7119d4f3c34f6027
         ? true
         : arg0_m7119d4f3c34f6027 instanceof StringTag && Objects.equals(this.data, ((StringTag)arg0_m7119d4f3c34f6027).data);
   }

   @Override
   public void accept(TagVisitor arg0_ma77c96b5a8f5aba5) {
      arg0_ma77c96b5a8f5aba5.visitString(this);
   }

   @Override
   public byte getId() {
      return 8;
   }

   public static String quoteAndEscape(String arg0_m98cf44615798a7d2) {
      StringBuilder local1_1_m98cf44615798a7d2 = new StringBuilder(" ");
      char local2_2_m98cf44615798a7d2 = 0;

      for (int local3_3_m98cf44615798a7d2 = 0; local3_3_m98cf44615798a7d2 < arg0_m98cf44615798a7d2.length(); local3_3_m98cf44615798a7d2++) {
         char local4_4_m98cf44615798a7d2 = arg0_m98cf44615798a7d2.charAt(local3_3_m98cf44615798a7d2);
         if (local4_4_m98cf44615798a7d2 == '\\') {
            local1_1_m98cf44615798a7d2.append('\\');
         } else if (local4_4_m98cf44615798a7d2 == '"' || local4_4_m98cf44615798a7d2 == '\'') {
            if (local2_2_m98cf44615798a7d2 == 0) {
               local2_2_m98cf44615798a7d2 = (char)(local4_4_m98cf44615798a7d2 == '"' ? 39 : 34);
            }

            if (local2_2_m98cf44615798a7d2 == local4_4_m98cf44615798a7d2) {
               local1_1_m98cf44615798a7d2.append('\\');
            }
         }

         local1_1_m98cf44615798a7d2.append(local4_4_m98cf44615798a7d2);
      }

      if (local2_2_m98cf44615798a7d2 == 0) {
         local2_2_m98cf44615798a7d2 = '"';
      }

      local1_1_m98cf44615798a7d2.setCharAt(0, local2_2_m98cf44615798a7d2);
      local1_1_m98cf44615798a7d2.append(local2_2_m98cf44615798a7d2);
      return local1_1_m98cf44615798a7d2.toString();
   }

   @Override
   public int hashCode() {
      return this.data.hashCode();
   }
}
