package net.minecraft.nbt;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.bytes.ByteCollection;
import it.unimi.dsi.fastutil.bytes.ByteOpenHashSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;

public class TextComponentTagVisitor implements TagVisitor {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int INLINE_LIST_THRESHOLD = 8;
   private static final int MAX_DEPTH = 64;
   private static final int MAX_LENGTH = 128;
   private static final ByteCollection INLINE_ELEMENT_TYPES = new ByteOpenHashSet(Arrays.asList((byte)1, (byte)2, (byte)3, (byte)4, (byte)5, (byte)6));
   private static final ChatFormatting SYNTAX_HIGHLIGHTING_KEY = ChatFormatting.AQUA;
   private static final ChatFormatting SYNTAX_HIGHLIGHTING_STRING = ChatFormatting.GREEN;
   private static final ChatFormatting SYNTAX_HIGHLIGHTING_NUMBER = ChatFormatting.GOLD;
   private static final ChatFormatting SYNTAX_HIGHLIGHTING_NUMBER_TYPE = ChatFormatting.RED;
   private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
   private static final String LIST_OPEN = "[";
   private static final String LIST_CLOSE = "]";
   private static final String LIST_TYPE_SEPARATOR = ";";
   private static final String ELEMENT_SPACING = " ";
   private static final String STRUCT_OPEN = "{";
   private static final String STRUCT_CLOSE = "}";
   private static final String NEWLINE = "\n";
   private static final String NAME_VALUE_SEPARATOR = ": ";
   private static final String ELEMENT_SEPARATOR = String.valueOf(',');
   private static final String WRAPPED_ELEMENT_SEPARATOR = ELEMENT_SEPARATOR + "\n";
   private static final String SPACED_ELEMENT_SEPARATOR = ELEMENT_SEPARATOR + " ";
   private static final Component FOLDED = Component.literal("<...>").withStyle(ChatFormatting.GRAY);
   private static final Component BYTE_TYPE = Component.literal("b").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private static final Component SHORT_TYPE = Component.literal("s").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private static final Component INT_TYPE = Component.literal("I").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private static final Component LONG_TYPE = Component.literal("L").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private static final Component FLOAT_TYPE = Component.literal("f").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private static final Component DOUBLE_TYPE = Component.literal("d").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private static final Component BYTE_ARRAY_TYPE = Component.literal("B").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
   private final String indentation;
   private int indentDepth;
   private int depth;
   private final MutableComponent result = Component.empty();

   @Override
   public void visitFloat(FloatTag arg0_mc853c9492b9951e6) {
      this.result.append(Component.literal(String.valueOf(arg0_mc853c9492b9951e6.getAsFloat())).withStyle(SYNTAX_HIGHLIGHTING_NUMBER)).append(FLOAT_TYPE);
   }

   @Override
   public void visitByteArray(ByteArrayTag arg0_mf7824de364e50460) {
      this.result.append("[").append(BYTE_ARRAY_TYPE).append(";");
      byte[] local2_1_mf7824de364e50460 = arg0_mf7824de364e50460.getAsByteArray();

      for (int local3_2_mf7824de364e50460 = 0;
         local3_2_mf7824de364e50460 < local2_1_mf7824de364e50460.length && local3_2_mf7824de364e50460 < 128;
         local3_2_mf7824de364e50460++
      ) {
         MutableComponent local4_3_mf7824de364e50460 = Component.literal(String.valueOf(local2_1_mf7824de364e50460[local3_2_mf7824de364e50460]))
            .withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
         this.result.append(" ").append(local4_3_mf7824de364e50460).append(BYTE_ARRAY_TYPE);
         if (local3_2_mf7824de364e50460 != local2_1_mf7824de364e50460.length - 1) {
            this.result.append(ELEMENT_SEPARATOR);
         }
      }

      if (local2_1_mf7824de364e50460.length > 128) {
         this.result.append(FOLDED);
      }

      this.result.append("]");
   }

   @Override
   public void visitLongArray(LongArrayTag arg0_m561c7644ef7b548c) {
      this.result.append("[").append(LONG_TYPE).append(";");
      long[] local2_1_m561c7644ef7b548c = arg0_m561c7644ef7b548c.getAsLongArray();

      for (int local3_2_m561c7644ef7b548c = 0;
         local3_2_m561c7644ef7b548c < local2_1_m561c7644ef7b548c.length && local3_2_m561c7644ef7b548c < 128;
         local3_2_m561c7644ef7b548c++
      ) {
         Component local4_3_m561c7644ef7b548c = Component.literal(String.valueOf(local2_1_m561c7644ef7b548c[local3_2_m561c7644ef7b548c]))
            .withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
         this.result.append(" ").append(local4_3_m561c7644ef7b548c).append(LONG_TYPE);
         if (local3_2_m561c7644ef7b548c != local2_1_m561c7644ef7b548c.length - 1) {
            this.result.append(ELEMENT_SEPARATOR);
         }
      }

      if (local2_1_m561c7644ef7b548c.length > 128) {
         this.result.append(FOLDED);
      }

      this.result.append("]");
   }

   @Override
   public void visitIntArray(IntArrayTag arg0_me677187cdae3cda7) {
      this.result.append("[").append(INT_TYPE).append(";");
      int[] local2_1_me677187cdae3cda7 = arg0_me677187cdae3cda7.getAsIntArray();

      for (int local3_2_me677187cdae3cda7 = 0;
         local3_2_me677187cdae3cda7 < local2_1_me677187cdae3cda7.length && local3_2_me677187cdae3cda7 < 128;
         local3_2_me677187cdae3cda7++
      ) {
         this.result
            .append(" ")
            .append(Component.literal(String.valueOf(local2_1_me677187cdae3cda7[local3_2_me677187cdae3cda7])).withStyle(SYNTAX_HIGHLIGHTING_NUMBER));
         if (local3_2_me677187cdae3cda7 != local2_1_me677187cdae3cda7.length - 1) {
            this.result.append(ELEMENT_SEPARATOR);
         }
      }

      if (local2_1_me677187cdae3cda7.length > 128) {
         this.result.append(FOLDED);
      }

      this.result.append("]");
   }

   public TextComponentTagVisitor(String arg0_m53d62ceb64eca847) {
      this.indentation = arg0_m53d62ceb64eca847;
   }

   private void appendSubTag(Tag arg0_m13e7c23ce84f01b6, boolean arg1_m13e7c23ce84f01b6) {
      if (arg1_m13e7c23ce84f01b6) {
         this.indentDepth++;
      }

      this.depth++;

      try {
         arg0_m13e7c23ce84f01b6.accept(this);
      } finally {
         if (arg1_m13e7c23ce84f01b6) {
            this.indentDepth--;
         }

         this.depth--;
      }
   }

   public Component visit(Tag arg0_mdb7aa7cad2a5aae6) {
      arg0_mdb7aa7cad2a5aae6.accept(this);
      return this.result;
   }

   @Override
   public void visitCompound(CompoundTag arg0_m5fa7b326b414693d) {
      if (arg0_m5fa7b326b414693d.isEmpty()) {
         this.result.append("{}");
      } else if (this.depth >= 64) {
         this.result.append("{").append(FOLDED).append("}");
      } else {
         this.result.append("{");
         Collection<String> local2_3_m5fa7b326b414693d = arg0_m5fa7b326b414693d.getAllKeys();
         if (LOGGER.isDebugEnabled()) {
            List<String> local3_4_m5fa7b326b414693d = Lists.newArrayList(arg0_m5fa7b326b414693d.getAllKeys());
            Collections.sort(local3_4_m5fa7b326b414693d);
            local2_3_m5fa7b326b414693d = local3_4_m5fa7b326b414693d;
         }

         if (!this.indentation.isEmpty()) {
            this.result.append("\n");
         }

         String local3_7_m5fa7b326b414693d = Strings.repeat(this.indentation, this.indentDepth + 1);
         Iterator<String> local4_8_m5fa7b326b414693d = local2_3_m5fa7b326b414693d.iterator();

         while (local4_8_m5fa7b326b414693d.hasNext()) {
            String local5_9_m5fa7b326b414693d = local4_8_m5fa7b326b414693d.next();
            this.result.append(local3_7_m5fa7b326b414693d).append(handleEscapePretty(local5_9_m5fa7b326b414693d)).append(": ");
            this.appendSubTag(arg0_m5fa7b326b414693d.get(local5_9_m5fa7b326b414693d), true);
            if (local4_8_m5fa7b326b414693d.hasNext()) {
               this.result.append(this.indentation.isEmpty() ? SPACED_ELEMENT_SEPARATOR : WRAPPED_ELEMENT_SEPARATOR);
            }
         }

         if (!this.indentation.isEmpty()) {
            this.result.append("\n" + Strings.repeat(this.indentation, this.indentDepth));
         }

         this.result.append("}");
      }
   }

   @Override
   public void visitEnd(EndTag arg0_m6cc612796b81da83) {
   }

   protected static Component handleEscapePretty(String arg0_mcb16a0caa5016e56) {
      if (SIMPLE_VALUE.matcher(arg0_mcb16a0caa5016e56).matches()) {
         return Component.literal(arg0_mcb16a0caa5016e56).withStyle(SYNTAX_HIGHLIGHTING_KEY);
      }

      String local1_2_mcb16a0caa5016e56 = StringTag.quoteAndEscape(arg0_mcb16a0caa5016e56);
      String local2_3_mcb16a0caa5016e56 = local1_2_mcb16a0caa5016e56.substring(0, 1);
      Component local3_4_mcb16a0caa5016e56 = Component.literal(local1_2_mcb16a0caa5016e56.substring(1, local1_2_mcb16a0caa5016e56.length() - 1))
         .withStyle(SYNTAX_HIGHLIGHTING_KEY);
      return Component.literal(local2_3_mcb16a0caa5016e56).append(local3_4_mcb16a0caa5016e56).append(local2_3_mcb16a0caa5016e56);
   }

   @Override
   public void visitList(ListTag arg0_me2335320493bf70c) {
      if (arg0_me2335320493bf70c.isEmpty()) {
         this.result.append("[]");
      } else if (this.depth >= 64) {
         this.result.append("[").append(FOLDED).append("]");
      } else if (INLINE_ELEMENT_TYPES.contains(arg0_me2335320493bf70c.getElementType()) && arg0_me2335320493bf70c.size() <= 8) {
         this.result.append("[");

         for (int local2_3_me2335320493bf70c = 0; local2_3_me2335320493bf70c < arg0_me2335320493bf70c.size(); local2_3_me2335320493bf70c++) {
            if (local2_3_me2335320493bf70c != 0) {
               this.result.append(SPACED_ELEMENT_SEPARATOR);
            }

            this.appendSubTag(arg0_me2335320493bf70c.get(local2_3_me2335320493bf70c), false);
         }

         this.result.append("]");
      } else {
         this.result.append("[");
         if (!this.indentation.isEmpty()) {
            this.result.append("\n");
         }

         String local2_8_me2335320493bf70c = Strings.repeat(this.indentation, this.indentDepth + 1);

         for (int local3_9_me2335320493bf70c = 0;
            local3_9_me2335320493bf70c < arg0_me2335320493bf70c.size() && local3_9_me2335320493bf70c < 128;
            local3_9_me2335320493bf70c++
         ) {
            this.result.append(local2_8_me2335320493bf70c);
            this.appendSubTag(arg0_me2335320493bf70c.get(local3_9_me2335320493bf70c), true);
            if (local3_9_me2335320493bf70c != arg0_me2335320493bf70c.size() - 1) {
               this.result.append(this.indentation.isEmpty() ? SPACED_ELEMENT_SEPARATOR : WRAPPED_ELEMENT_SEPARATOR);
            }
         }

         if (arg0_me2335320493bf70c.size() > 128) {
            this.result.append(local2_8_me2335320493bf70c).append(FOLDED);
         }

         if (!this.indentation.isEmpty()) {
            this.result.append("\n" + Strings.repeat(this.indentation, this.indentDepth));
         }

         this.result.append("]");
      }
   }

   @Override
   public void visitString(StringTag arg0_m6598e4c28d590a79) {
      String local2_1_m6598e4c28d590a79 = StringTag.quoteAndEscape(arg0_m6598e4c28d590a79.getAsString());
      String local3_2_m6598e4c28d590a79 = local2_1_m6598e4c28d590a79.substring(0, 1);
      Component local4_3_m6598e4c28d590a79 = Component.literal(local2_1_m6598e4c28d590a79.substring(1, local2_1_m6598e4c28d590a79.length() - 1))
         .withStyle(SYNTAX_HIGHLIGHTING_STRING);
      this.result.append(local3_2_m6598e4c28d590a79).append(local4_3_m6598e4c28d590a79).append(local3_2_m6598e4c28d590a79);
   }

   @Override
   public void visitShort(ShortTag arg0_m17bb3b9b5f9a9ff7) {
      this.result.append(Component.literal(String.valueOf(arg0_m17bb3b9b5f9a9ff7.getAsNumber())).withStyle(SYNTAX_HIGHLIGHTING_NUMBER)).append(SHORT_TYPE);
   }

   @Override
   public void visitInt(IntTag arg0_me3e6a5629309ef44) {
      this.result.append(Component.literal(String.valueOf(arg0_me3e6a5629309ef44.getAsNumber())).withStyle(SYNTAX_HIGHLIGHTING_NUMBER));
   }

   @Override
   public void visitByte(ByteTag arg0_m1f5b8e78abe79783) {
      this.result.append(Component.literal(String.valueOf(arg0_m1f5b8e78abe79783.getAsNumber())).withStyle(SYNTAX_HIGHLIGHTING_NUMBER)).append(BYTE_TYPE);
   }

   @Override
   public void visitDouble(DoubleTag arg0_m575ac29dd5ed4f3b) {
      this.result.append(Component.literal(String.valueOf(arg0_m575ac29dd5ed4f3b.getAsDouble())).withStyle(SYNTAX_HIGHLIGHTING_NUMBER)).append(DOUBLE_TYPE);
   }

   @Override
   public void visitLong(LongTag arg0_m00c27ab4ba1197dd) {
      this.result.append(Component.literal(String.valueOf(arg0_m00c27ab4ba1197dd.getAsNumber())).withStyle(SYNTAX_HIGHLIGHTING_NUMBER)).append(LONG_TYPE);
   }
}
