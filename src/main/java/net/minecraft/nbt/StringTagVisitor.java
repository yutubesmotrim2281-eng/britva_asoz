package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class StringTagVisitor implements TagVisitor {
   private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
   private final StringBuilder builder = new StringBuilder();

   protected static String handleEscape(String arg0_m28c6d5038eadfcff) {
      return SIMPLE_VALUE.matcher(arg0_m28c6d5038eadfcff).matches() ? arg0_m28c6d5038eadfcff : StringTag.quoteAndEscape(arg0_m28c6d5038eadfcff);
   }

   public String visit(Tag arg0_m712c6b98c02676e3) {
      arg0_m712c6b98c02676e3.accept(this);
      return this.builder.toString();
   }

   @Override
   public void visitByte(ByteTag arg0_m48dc31fe7cea9dfe) {
      this.builder.append(arg0_m48dc31fe7cea9dfe.getAsNumber()).append('b');
   }

   @Override
   public void visitByteArray(ByteArrayTag arg0_mda5a71a811f8000c) {
      this.builder.append("[B;");
      byte[] local2_1_mda5a71a811f8000c = arg0_mda5a71a811f8000c.getAsByteArray();

      for (int local3_2_mda5a71a811f8000c = 0; local3_2_mda5a71a811f8000c < local2_1_mda5a71a811f8000c.length; local3_2_mda5a71a811f8000c++) {
         if (local3_2_mda5a71a811f8000c != 0) {
            this.builder.append(',');
         }

         this.builder.append(local2_1_mda5a71a811f8000c[local3_2_mda5a71a811f8000c]).append('B');
      }

      this.builder.append(']');
   }

   @Override
   public void visitInt(IntTag arg0_m24c40d4928ff8bff) {
      this.builder.append(arg0_m24c40d4928ff8bff.getAsNumber());
   }

   @Override
   public void visitString(StringTag arg0_m04d2eebfaced4f0c) {
      this.builder.append(StringTag.quoteAndEscape(arg0_m04d2eebfaced4f0c.getAsString()));
   }

   @Override
   public void visitIntArray(IntArrayTag arg0_m511c5a9981031da7) {
      this.builder.append("[I;");
      int[] local2_1_m511c5a9981031da7 = arg0_m511c5a9981031da7.getAsIntArray();

      for (int local3_2_m511c5a9981031da7 = 0; local3_2_m511c5a9981031da7 < local2_1_m511c5a9981031da7.length; local3_2_m511c5a9981031da7++) {
         if (local3_2_m511c5a9981031da7 != 0) {
            this.builder.append(',');
         }

         this.builder.append(local2_1_m511c5a9981031da7[local3_2_m511c5a9981031da7]);
      }

      this.builder.append(']');
   }

   @Override
   public void visitFloat(FloatTag arg0_mb78227fcabc7a1e4) {
      this.builder.append(arg0_mb78227fcabc7a1e4.getAsFloat()).append('f');
   }

   @Override
   public void visitShort(ShortTag arg0_me16d7d1d4c6cef05) {
      this.builder.append(arg0_me16d7d1d4c6cef05.getAsNumber()).append('s');
   }

   @Override
   public void visitLongArray(LongArrayTag arg0_ma8d4eea4ad1401f2) {
      this.builder.append("[L;");
      long[] local2_1_ma8d4eea4ad1401f2 = arg0_ma8d4eea4ad1401f2.getAsLongArray();

      for (int local3_2_ma8d4eea4ad1401f2 = 0; local3_2_ma8d4eea4ad1401f2 < local2_1_ma8d4eea4ad1401f2.length; local3_2_ma8d4eea4ad1401f2++) {
         if (local3_2_ma8d4eea4ad1401f2 != 0) {
            this.builder.append(',');
         }

         this.builder.append(local2_1_ma8d4eea4ad1401f2[local3_2_ma8d4eea4ad1401f2]).append('L');
      }

      this.builder.append(']');
   }

   @Override
   public void visitDouble(DoubleTag arg0_m8f760b06474cafc6) {
      this.builder.append(arg0_m8f760b06474cafc6.getAsDouble()).append('d');
   }

   @Override
   public void visitCompound(CompoundTag arg0_me818edaa7d52fada) {
      this.builder.append('{');
      List<String> local2_1_me818edaa7d52fada = Lists.newArrayList(arg0_me818edaa7d52fada.getAllKeys());
      Collections.sort(local2_1_me818edaa7d52fada);

      for (String local4_3_me818edaa7d52fada : local2_1_me818edaa7d52fada) {
         if (this.builder.length() != 1) {
            this.builder.append(',');
         }

         this.builder
            .append(handleEscape(local4_3_me818edaa7d52fada))
            .append(':')
            .append(new StringTagVisitor().visit(arg0_me818edaa7d52fada.get(local4_3_me818edaa7d52fada)));
      }

      this.builder.append('}');
   }

   @Override
   public void visitEnd(EndTag arg0_m4e877f682f996f5f) {
      this.builder.append("END");
   }

   @Override
   public void visitLong(LongTag arg0_m5481caa9c4b1f16c) {
      this.builder.append(arg0_m5481caa9c4b1f16c.getAsNumber()).append('L');
   }

   @Override
   public void visitList(ListTag arg0_m8ad509ab6ce4b181) {
      this.builder.append('[');

      for (int local2_1_m8ad509ab6ce4b181 = 0; local2_1_m8ad509ab6ce4b181 < arg0_m8ad509ab6ce4b181.size(); local2_1_m8ad509ab6ce4b181++) {
         if (local2_1_m8ad509ab6ce4b181 != 0) {
            this.builder.append(',');
         }

         this.builder.append(new StringTagVisitor().visit(arg0_m8ad509ab6ce4b181.get(local2_1_m8ad509ab6ce4b181)));
      }

      this.builder.append(']');
   }
}
