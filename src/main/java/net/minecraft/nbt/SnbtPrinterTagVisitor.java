package net.minecraft.nbt;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.Util;

public class SnbtPrinterTagVisitor implements TagVisitor {
   private static final Map<String, List<String>> KEY_ORDER = Util.make(Maps.newHashMap(), arg0_md8980e3af7789414 -> {
      arg0_md8980e3af7789414.put("{}", Lists.newArrayList("DataVersion", "author", "size", "data", "entities", "palette", "palettes"));
      arg0_md8980e3af7789414.put("{}.data.[].{}", Lists.newArrayList("pos", "state", "nbt"));
      arg0_md8980e3af7789414.put("{}.entities.[].{}", Lists.newArrayList("blockPos", "pos"));
   });
   private static final Set<String> NO_INDENTATION = Sets.newHashSet("{}.size.[]", "{}.data.[].{}", "{}.palette.[].{}", "{}.entities.[].{}");
   private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
   private static final String NAME_VALUE_SEPARATOR = String.valueOf(':');
   private static final String ELEMENT_SEPARATOR = String.valueOf(',');
   private static final String LIST_OPEN = "[";
   private static final String LIST_CLOSE = "]";
   private static final String LIST_TYPE_SEPARATOR = ";";
   private static final String ELEMENT_SPACING = " ";
   private static final String STRUCT_OPEN = "{";
   private static final String STRUCT_CLOSE = "}";
   private static final String NEWLINE = "\n";
   private final String indentation;
   private final int depth;
   private final List<String> path;
   private String result = "";

   @Override
   public void visitByte(ByteTag arg0_md16c2bab320ab052) {
      this.result = arg0_md16c2bab320ab052.getAsNumber() + "b";
   }

   protected static String handleEscapePretty(String arg0_ma66a1583a36c6d27) {
      return SIMPLE_VALUE.matcher(arg0_ma66a1583a36c6d27).matches() ? arg0_ma66a1583a36c6d27 : StringTag.quoteAndEscape(arg0_ma66a1583a36c6d27);
   }

   public String visit(Tag arg0_m4393600271e1cd90) {
      arg0_m4393600271e1cd90.accept(this);
      return this.result;
   }

   @Override
   public void visitFloat(FloatTag arg0_m8250f50e28c036b2) {
      this.result = arg0_m8250f50e28c036b2.getAsFloat() + "f";
   }

   public SnbtPrinterTagVisitor(String arg0_m8edddb3864064889, int arg1_m8edddb3864064889, List<String> arg2_m8edddb3864064889) {
      this.indentation = arg0_m8edddb3864064889;
      this.depth = arg1_m8edddb3864064889;
      this.path = arg2_m8edddb3864064889;
   }

   @Override
   public void visitByteArray(ByteArrayTag arg0_m928dc87585381078) {
      StringBuilder local2_1_m928dc87585381078 = new StringBuilder("[").append("B").append(";");
      byte[] local3_2_m928dc87585381078 = arg0_m928dc87585381078.getAsByteArray();

      for (int local4_3_m928dc87585381078 = 0; local4_3_m928dc87585381078 < local3_2_m928dc87585381078.length; local4_3_m928dc87585381078++) {
         local2_1_m928dc87585381078.append(" ").append(local3_2_m928dc87585381078[local4_3_m928dc87585381078]).append("B");
         if (local4_3_m928dc87585381078 != local3_2_m928dc87585381078.length - 1) {
            local2_1_m928dc87585381078.append(ELEMENT_SEPARATOR);
         }
      }

      local2_1_m928dc87585381078.append("]");
      this.result = local2_1_m928dc87585381078.toString();
   }

   public String pathString() {
      return String.join(".", this.path);
   }

   protected List<String> getKeys(CompoundTag arg0_mc083804836a7b80a) {
      Set<String> local2_1_mc083804836a7b80a = Sets.newHashSet(arg0_mc083804836a7b80a.getAllKeys());
      List<String> local3_2_mc083804836a7b80a = Lists.newArrayList();
      List<String> local4_3_mc083804836a7b80a = KEY_ORDER.get(this.pathString());
      if (local4_3_mc083804836a7b80a != null) {
         for (String local6_5_mc083804836a7b80a : local4_3_mc083804836a7b80a) {
            if (local2_1_mc083804836a7b80a.remove(local6_5_mc083804836a7b80a)) {
               local3_2_mc083804836a7b80a.add(local6_5_mc083804836a7b80a);
            }
         }

         if (!local2_1_mc083804836a7b80a.isEmpty()) {
            local2_1_mc083804836a7b80a.stream().sorted().forEach(local3_2_mc083804836a7b80a::add);
         }
      } else {
         local3_2_mc083804836a7b80a.addAll(local2_1_mc083804836a7b80a);
         Collections.sort(local3_2_mc083804836a7b80a);
      }

      return local3_2_mc083804836a7b80a;
   }

   @Override
   public void visitDouble(DoubleTag arg0_me9db7126ed35c539) {
      this.result = arg0_me9db7126ed35c539.getAsDouble() + "d";
   }

   private void pushPath(String arg0_m4b28037c7c389a26) {
      this.path.add(arg0_m4b28037c7c389a26);
   }

   @Override
   public void visitInt(IntTag arg0_mec8db840863d9881) {
      this.result = String.valueOf(arg0_mec8db840863d9881.getAsNumber());
   }

   @Override
   public void visitShort(ShortTag arg0_m3e8d76cd8cb58e06) {
      this.result = arg0_m3e8d76cd8cb58e06.getAsNumber() + "s";
   }

   public SnbtPrinterTagVisitor() {
      this("    ", 0, Lists.newArrayList());
   }

   @Override
   public void visitEnd(EndTag arg0_m37a97abfc7ac187c) {
   }

   @Override
   public void visitString(StringTag arg0_mdc0aabbad5c2f6bb) {
      this.result = StringTag.quoteAndEscape(arg0_mdc0aabbad5c2f6bb.getAsString());
   }

   private void popPath() {
      this.path.remove(this.path.size() - 1);
   }

   @Override
   public void visitList(ListTag arg0_mf3a83c3b33fba880) {
      if (arg0_mf3a83c3b33fba880.isEmpty()) {
         this.result = "[]";
      } else {
         StringBuilder local2_2_mf3a83c3b33fba880 = new StringBuilder("[");
         this.pushPath("[]");
         String local3_5_mf3a83c3b33fba880 = NO_INDENTATION.contains(this.pathString()) ? "" : this.indentation;
         if (!local3_5_mf3a83c3b33fba880.isEmpty()) {
            local2_2_mf3a83c3b33fba880.append("\n");
         }

         for (int local4_7_mf3a83c3b33fba880 = 0; local4_7_mf3a83c3b33fba880 < arg0_mf3a83c3b33fba880.size(); local4_7_mf3a83c3b33fba880++) {
            local2_2_mf3a83c3b33fba880.append(Strings.repeat(local3_5_mf3a83c3b33fba880, this.depth + 1));
            local2_2_mf3a83c3b33fba880.append(
               new SnbtPrinterTagVisitor(local3_5_mf3a83c3b33fba880, this.depth + 1, this.path).visit(arg0_mf3a83c3b33fba880.get(local4_7_mf3a83c3b33fba880))
            );
            if (local4_7_mf3a83c3b33fba880 != arg0_mf3a83c3b33fba880.size() - 1) {
               local2_2_mf3a83c3b33fba880.append(ELEMENT_SEPARATOR).append(local3_5_mf3a83c3b33fba880.isEmpty() ? " " : "\n");
            }
         }

         if (!local3_5_mf3a83c3b33fba880.isEmpty()) {
            local2_2_mf3a83c3b33fba880.append("\n").append(Strings.repeat(local3_5_mf3a83c3b33fba880, this.depth));
         }

         local2_2_mf3a83c3b33fba880.append("]");
         this.result = local2_2_mf3a83c3b33fba880.toString();
         this.popPath();
      }
   }

   @Override
   public void visitLong(LongTag arg0_m9a07d7bde5a287f2) {
      this.result = arg0_m9a07d7bde5a287f2.getAsNumber() + "L";
   }

   @Override
   public void visitLongArray(LongArrayTag arg0_m94311620c23aded7) {
      StringBuilder local2_1_m94311620c23aded7 = new StringBuilder("[").append("L").append(";");
      long[] local3_2_m94311620c23aded7 = arg0_m94311620c23aded7.getAsLongArray();

      for (int local4_3_m94311620c23aded7 = 0; local4_3_m94311620c23aded7 < local3_2_m94311620c23aded7.length; local4_3_m94311620c23aded7++) {
         local2_1_m94311620c23aded7.append(" ").append(local3_2_m94311620c23aded7[local4_3_m94311620c23aded7]).append("L");
         if (local4_3_m94311620c23aded7 != local3_2_m94311620c23aded7.length - 1) {
            local2_1_m94311620c23aded7.append(ELEMENT_SEPARATOR);
         }
      }

      local2_1_m94311620c23aded7.append("]");
      this.result = local2_1_m94311620c23aded7.toString();
   }

   @Override
   public void visitCompound(CompoundTag arg0_mb78d7e80f0ac79ee) {
      if (arg0_mb78d7e80f0ac79ee.isEmpty()) {
         this.result = "{}";
      } else {
         StringBuilder local2_2_mb78d7e80f0ac79ee = new StringBuilder("{");
         this.pushPath("{}");
         String local3_5_mb78d7e80f0ac79ee = NO_INDENTATION.contains(this.pathString()) ? "" : this.indentation;
         if (!local3_5_mb78d7e80f0ac79ee.isEmpty()) {
            local2_2_mb78d7e80f0ac79ee.append("\n");
         }

         Collection<String> local4_7_mb78d7e80f0ac79ee = this.getKeys(arg0_mb78d7e80f0ac79ee);
         Iterator<String> local5_8_mb78d7e80f0ac79ee = local4_7_mb78d7e80f0ac79ee.iterator();

         while (local5_8_mb78d7e80f0ac79ee.hasNext()) {
            String local6_9_mb78d7e80f0ac79ee = local5_8_mb78d7e80f0ac79ee.next();
            Tag local7_10_mb78d7e80f0ac79ee = arg0_mb78d7e80f0ac79ee.get(local6_9_mb78d7e80f0ac79ee);
            this.pushPath(local6_9_mb78d7e80f0ac79ee);
            local2_2_mb78d7e80f0ac79ee.append(Strings.repeat(local3_5_mb78d7e80f0ac79ee, this.depth + 1))
               .append(handleEscapePretty(local6_9_mb78d7e80f0ac79ee))
               .append(NAME_VALUE_SEPARATOR)
               .append(" ")
               .append(new SnbtPrinterTagVisitor(local3_5_mb78d7e80f0ac79ee, this.depth + 1, this.path).visit(local7_10_mb78d7e80f0ac79ee));
            this.popPath();
            if (local5_8_mb78d7e80f0ac79ee.hasNext()) {
               local2_2_mb78d7e80f0ac79ee.append(ELEMENT_SEPARATOR).append(local3_5_mb78d7e80f0ac79ee.isEmpty() ? " " : "\n");
            }
         }

         if (!local3_5_mb78d7e80f0ac79ee.isEmpty()) {
            local2_2_mb78d7e80f0ac79ee.append("\n").append(Strings.repeat(local3_5_mb78d7e80f0ac79ee, this.depth));
         }

         local2_2_mb78d7e80f0ac79ee.append("}");
         this.result = local2_2_mb78d7e80f0ac79ee.toString();
         this.popPath();
      }
   }

   @Override
   public void visitIntArray(IntArrayTag arg0_mb32a3955aff0c776) {
      StringBuilder local2_1_mb32a3955aff0c776 = new StringBuilder("[").append("I").append(";");
      int[] local3_2_mb32a3955aff0c776 = arg0_mb32a3955aff0c776.getAsIntArray();

      for (int local4_3_mb32a3955aff0c776 = 0; local4_3_mb32a3955aff0c776 < local3_2_mb32a3955aff0c776.length; local4_3_mb32a3955aff0c776++) {
         local2_1_mb32a3955aff0c776.append(" ").append(local3_2_mb32a3955aff0c776[local4_3_mb32a3955aff0c776]);
         if (local4_3_mb32a3955aff0c776 != local3_2_mb32a3955aff0c776.length - 1) {
            local2_1_mb32a3955aff0c776.append(ELEMENT_SEPARATOR);
         }
      }

      local2_1_mb32a3955aff0c776.append("]");
      this.result = local2_1_mb32a3955aff0c776.toString();
   }
}
