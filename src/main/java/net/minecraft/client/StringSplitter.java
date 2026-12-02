package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableObject;

@OnlyIn(Dist.CLIENT)
public class StringSplitter {
   final StringSplitter.WidthProvider widthProvider;

   public String plainTailByWidth(String arg0_mf8139cc6695e952d, int arg1_mf8139cc6695e952d, Style arg2_mf8139cc6695e952d) {
      MutableFloat local4_1_mf8139cc6695e952d = new MutableFloat();
      MutableInt local5_2_mf8139cc6695e952d = new MutableInt(arg0_mf8139cc6695e952d.length());
      StringDecomposer.iterateBackwards(
         arg0_mf8139cc6695e952d, arg2_mf8139cc6695e952d, (arg3_m439f1f1641544b66, arg4_m439f1f1641544b66, arg5_m439f1f1641544b66) -> {
            float local7_1_m439f1f1641544b66 = local4_1_mf8139cc6695e952d.addAndGet(this.widthProvider.getWidth(arg5_m439f1f1641544b66, arg4_m439f1f1641544b66));
            if (local7_1_m439f1f1641544b66 > arg1_mf8139cc6695e952d) {
               return false;
            }

            local5_2_mf8139cc6695e952d.setValue(arg3_m439f1f1641544b66);
            return true;
         }
      );
      return arg0_mf8139cc6695e952d.substring(local5_2_mf8139cc6695e952d.intValue());
   }

   @Nullable
   public Style componentStyleAtWidth(FormattedCharSequence arg0_mcd9f92dc35575c4e, int arg1_mcd9f92dc35575c4e) {
      StringSplitter.WidthLimitedCharSink local3_1_mcd9f92dc35575c4e = new StringSplitter.WidthLimitedCharSink(arg1_mcd9f92dc35575c4e);
      MutableObject<Style> local4_2_mcd9f92dc35575c4e = new MutableObject<>();
      arg0_mcd9f92dc35575c4e.accept((arg2_m2e5ffa13cb3f075c, arg3_m2e5ffa13cb3f075c, arg4_m2e5ffa13cb3f075c) -> {
         if (!local3_1_mcd9f92dc35575c4e.accept(arg2_m2e5ffa13cb3f075c, arg3_m2e5ffa13cb3f075c, arg4_m2e5ffa13cb3f075c)) {
            local4_2_mcd9f92dc35575c4e.setValue(arg3_m2e5ffa13cb3f075c);
            return false;
         } else {
            return true;
         }
      });
      return local4_2_mcd9f92dc35575c4e.getValue();
   }

   public static int getWordPosition(String arg0_m9a8d40bf8a08ed6b, int arg1_m9a8d40bf8a08ed6b, int arg2_m9a8d40bf8a08ed6b, boolean arg3_m9a8d40bf8a08ed6b) {
      int local4_1_m9a8d40bf8a08ed6b = arg2_m9a8d40bf8a08ed6b;
      boolean local5_4_m9a8d40bf8a08ed6b = arg1_m9a8d40bf8a08ed6b < 0;
      int local6_5_m9a8d40bf8a08ed6b = Math.abs(arg1_m9a8d40bf8a08ed6b);

      for (int local7_6_m9a8d40bf8a08ed6b = 0; local7_6_m9a8d40bf8a08ed6b < local6_5_m9a8d40bf8a08ed6b; local7_6_m9a8d40bf8a08ed6b++) {
         if (local5_4_m9a8d40bf8a08ed6b) {
            while (
               arg3_m9a8d40bf8a08ed6b
                  && local4_1_m9a8d40bf8a08ed6b > 0
                  && (
                     arg0_m9a8d40bf8a08ed6b.charAt(local4_1_m9a8d40bf8a08ed6b - 1) == ' '
                        || arg0_m9a8d40bf8a08ed6b.charAt(local4_1_m9a8d40bf8a08ed6b - 1) == '\n'
                  )
            ) {
               local4_1_m9a8d40bf8a08ed6b--;
            }

            while (
               local4_1_m9a8d40bf8a08ed6b > 0
                  && arg0_m9a8d40bf8a08ed6b.charAt(local4_1_m9a8d40bf8a08ed6b - 1) != ' '
                  && arg0_m9a8d40bf8a08ed6b.charAt(local4_1_m9a8d40bf8a08ed6b - 1) != '\n'
            ) {
               local4_1_m9a8d40bf8a08ed6b--;
            }
         } else {
            int local8_11_m9a8d40bf8a08ed6b = arg0_m9a8d40bf8a08ed6b.length();
            int local9_12_m9a8d40bf8a08ed6b = arg0_m9a8d40bf8a08ed6b.indexOf(32, local4_1_m9a8d40bf8a08ed6b);
            int local10_13_m9a8d40bf8a08ed6b = arg0_m9a8d40bf8a08ed6b.indexOf(10, local4_1_m9a8d40bf8a08ed6b);
            if (local9_12_m9a8d40bf8a08ed6b == -1 && local10_13_m9a8d40bf8a08ed6b == -1) {
               local4_1_m9a8d40bf8a08ed6b = -1;
            } else if (local9_12_m9a8d40bf8a08ed6b != -1 && local10_13_m9a8d40bf8a08ed6b != -1) {
               local4_1_m9a8d40bf8a08ed6b = Math.min(local9_12_m9a8d40bf8a08ed6b, local10_13_m9a8d40bf8a08ed6b);
            } else if (local9_12_m9a8d40bf8a08ed6b != -1) {
               local4_1_m9a8d40bf8a08ed6b = local9_12_m9a8d40bf8a08ed6b;
            } else {
               local4_1_m9a8d40bf8a08ed6b = local10_13_m9a8d40bf8a08ed6b;
            }

            if (local4_1_m9a8d40bf8a08ed6b == -1) {
               local4_1_m9a8d40bf8a08ed6b = local8_11_m9a8d40bf8a08ed6b;
            } else {
               while (
                  arg3_m9a8d40bf8a08ed6b
                     && local4_1_m9a8d40bf8a08ed6b < local8_11_m9a8d40bf8a08ed6b
                     && (arg0_m9a8d40bf8a08ed6b.charAt(local4_1_m9a8d40bf8a08ed6b) == ' ' || arg0_m9a8d40bf8a08ed6b.charAt(local4_1_m9a8d40bf8a08ed6b) == '\n')
               ) {
                  local4_1_m9a8d40bf8a08ed6b++;
               }
            }
         }
      }

      return local4_1_m9a8d40bf8a08ed6b;
   }

   public int plainIndexAtWidth(String arg0_m6657755f744f292e, int arg1_m6657755f744f292e, Style arg2_m6657755f744f292e) {
      StringSplitter.WidthLimitedCharSink local4_1_m6657755f744f292e = new StringSplitter.WidthLimitedCharSink(arg1_m6657755f744f292e);
      StringDecomposer.iterate(arg0_m6657755f744f292e, arg2_m6657755f744f292e, local4_1_m6657755f744f292e);
      return local4_1_m6657755f744f292e.getPosition();
   }

   public List<FormattedText> splitLines(String arg0_m26b9c5f75567214f, int arg1_m26b9c5f75567214f, Style arg2_m26b9c5f75567214f) {
      List<FormattedText> local4_1_m26b9c5f75567214f = Lists.newArrayList();
      this.splitLines(
         arg0_m26b9c5f75567214f,
         arg1_m26b9c5f75567214f,
         arg2_m26b9c5f75567214f,
         false,
         (arg2_mbd105bd9458846cc, arg3_mbd105bd9458846cc, arg4_mbd105bd9458846cc) -> local4_1_m26b9c5f75567214f.add(
            FormattedText.of(arg0_m26b9c5f75567214f.substring(arg3_mbd105bd9458846cc, arg4_mbd105bd9458846cc), arg2_mbd105bd9458846cc)
         )
      );
      return local4_1_m26b9c5f75567214f;
   }

   public String formattedHeadByWidth(String arg0_me6dbb6a511d0c4c8, int arg1_me6dbb6a511d0c4c8, Style arg2_me6dbb6a511d0c4c8) {
      return arg0_me6dbb6a511d0c4c8.substring(0, this.formattedIndexByWidth(arg0_me6dbb6a511d0c4c8, arg1_me6dbb6a511d0c4c8, arg2_me6dbb6a511d0c4c8));
   }

   public StringSplitter(StringSplitter.WidthProvider arg0_ma960eebec6ac5778) {
      this.widthProvider = arg0_ma960eebec6ac5778;
   }

   public float stringWidth(@Nullable String arg0_m7e73255a0cf8ecbd) {
      if (arg0_m7e73255a0cf8ecbd == null) {
         return 0.0F;
      }

      MutableFloat local2_2_m7e73255a0cf8ecbd = new MutableFloat();
      StringDecomposer.iterateFormatted(arg0_m7e73255a0cf8ecbd, Style.EMPTY, (arg1_mb72129a08c2b463a, arg2_mb72129a08c2b463a, arg3_mb72129a08c2b463a) -> {
         local2_2_m7e73255a0cf8ecbd.add(this.widthProvider.getWidth(arg3_mb72129a08c2b463a, arg2_mb72129a08c2b463a));
         return true;
      });
      return local2_2_m7e73255a0cf8ecbd.floatValue();
   }

   public String plainHeadByWidth(String arg0_m28ee3d08b308cc7a, int arg1_m28ee3d08b308cc7a, Style arg2_m28ee3d08b308cc7a) {
      return arg0_m28ee3d08b308cc7a.substring(0, this.plainIndexAtWidth(arg0_m28ee3d08b308cc7a, arg1_m28ee3d08b308cc7a, arg2_m28ee3d08b308cc7a));
   }

   public int formattedIndexByWidth(String arg0_m0ee30cafbeec82ea, int arg1_m0ee30cafbeec82ea, Style arg2_m0ee30cafbeec82ea) {
      StringSplitter.WidthLimitedCharSink local4_1_m0ee30cafbeec82ea = new StringSplitter.WidthLimitedCharSink(arg1_m0ee30cafbeec82ea);
      StringDecomposer.iterateFormatted(arg0_m0ee30cafbeec82ea, arg2_m0ee30cafbeec82ea, local4_1_m0ee30cafbeec82ea);
      return local4_1_m0ee30cafbeec82ea.getPosition();
   }

   public FormattedText headByWidth(FormattedText arg0_mebe54174a958ea9a, int arg1_mebe54174a958ea9a, Style arg2_mebe54174a958ea9a) {
      final StringSplitter.WidthLimitedCharSink local4_1_mebe54174a958ea9a = new StringSplitter.WidthLimitedCharSink(arg1_mebe54174a958ea9a);
      return arg0_mebe54174a958ea9a.visit(new FormattedText.StyledContentConsumer<FormattedText>() {
         private final ComponentCollector collector = new ComponentCollector();

         @Override
         public Optional<FormattedText> accept(Style var1, String var2) {
            local4_1_mebe54174a958ea9a.resetPosition();
            if (!StringDecomposer.iterateFormatted(var2, var1, local4_1_mebe54174a958ea9a)) {
               String var3 = var2.substring(0, local4_1_mebe54174a958ea9a.getPosition());
               if (!var3.isEmpty()) {
                  this.collector.append(FormattedText.of(var3, var1));
               }

               return Optional.of(this.collector.getResultOrEmpty());
            } else {
               if (!var2.isEmpty()) {
                  this.collector.append(FormattedText.of(var2, var1));
               }

               return Optional.empty();
            }
         }
      }, arg2_mebe54174a958ea9a).orElse(arg0_mebe54174a958ea9a);
   }

   public List<FormattedText> splitLines(FormattedText arg0_m2245d54d7ef80082, int arg1_m2245d54d7ef80082, Style arg2_m2245d54d7ef80082) {
      List<FormattedText> local4_1_m2245d54d7ef80082 = Lists.newArrayList();
      this.splitLines(
         arg0_m2245d54d7ef80082,
         arg1_m2245d54d7ef80082,
         arg2_m2245d54d7ef80082,
         (arg1_m92202951744f21cb, arg2_m92202951744f21cb) -> local4_1_m2245d54d7ef80082.add(arg1_m92202951744f21cb)
      );
      return local4_1_m2245d54d7ef80082;
   }

   public float stringWidth(FormattedText arg0_m611d4d4a3320f267) {
      MutableFloat local2_1_m611d4d4a3320f267 = new MutableFloat();
      StringDecomposer.iterateFormatted(arg0_m611d4d4a3320f267, Style.EMPTY, (arg1_m013013204cf440db, arg2_m013013204cf440db, arg3_m013013204cf440db) -> {
         local2_1_m611d4d4a3320f267.add(this.widthProvider.getWidth(arg3_m013013204cf440db, arg2_m013013204cf440db));
         return true;
      });
      return local2_1_m611d4d4a3320f267.floatValue();
   }

   public void splitLines(
      String arg0_m0ca9ab7c7ce85123,
      int arg1_m0ca9ab7c7ce85123,
      Style arg2_m0ca9ab7c7ce85123,
      boolean arg3_m0ca9ab7c7ce85123,
      StringSplitter.LinePosConsumer arg4_m0ca9ab7c7ce85123
   ) {
      int local6_1_m0ca9ab7c7ce85123 = 0;
      int local7_2_m0ca9ab7c7ce85123 = arg0_m0ca9ab7c7ce85123.length();
      Style local8_3_m0ca9ab7c7ce85123 = arg2_m0ca9ab7c7ce85123;

      while (local6_1_m0ca9ab7c7ce85123 < local7_2_m0ca9ab7c7ce85123) {
         StringSplitter.LineBreakFinder local9_4_m0ca9ab7c7ce85123 = new StringSplitter.LineBreakFinder(arg1_m0ca9ab7c7ce85123);
         boolean local10_5_m0ca9ab7c7ce85123 = StringDecomposer.iterateFormatted(
            arg0_m0ca9ab7c7ce85123, local6_1_m0ca9ab7c7ce85123, local8_3_m0ca9ab7c7ce85123, arg2_m0ca9ab7c7ce85123, local9_4_m0ca9ab7c7ce85123
         );
         if (local10_5_m0ca9ab7c7ce85123) {
            arg4_m0ca9ab7c7ce85123.accept(local8_3_m0ca9ab7c7ce85123, local6_1_m0ca9ab7c7ce85123, local7_2_m0ca9ab7c7ce85123);
            break;
         }

         int local11_7_m0ca9ab7c7ce85123 = local9_4_m0ca9ab7c7ce85123.getSplitPosition();
         char local12_8_m0ca9ab7c7ce85123 = arg0_m0ca9ab7c7ce85123.charAt(local11_7_m0ca9ab7c7ce85123);
         int local13_11_m0ca9ab7c7ce85123 = local12_8_m0ca9ab7c7ce85123 != '\n' && local12_8_m0ca9ab7c7ce85123 != ' '
            ? local11_7_m0ca9ab7c7ce85123
            : local11_7_m0ca9ab7c7ce85123 + 1;
         arg4_m0ca9ab7c7ce85123.accept(
            local8_3_m0ca9ab7c7ce85123, local6_1_m0ca9ab7c7ce85123, arg3_m0ca9ab7c7ce85123 ? local13_11_m0ca9ab7c7ce85123 : local11_7_m0ca9ab7c7ce85123
         );
         local6_1_m0ca9ab7c7ce85123 = local13_11_m0ca9ab7c7ce85123;
         local8_3_m0ca9ab7c7ce85123 = local9_4_m0ca9ab7c7ce85123.getSplitStyle();
      }
   }

   public int findLineBreak(String arg0_m15d4352e1d2aae02, int arg1_m15d4352e1d2aae02, Style arg2_m15d4352e1d2aae02) {
      StringSplitter.LineBreakFinder local4_1_m15d4352e1d2aae02 = new StringSplitter.LineBreakFinder(arg1_m15d4352e1d2aae02);
      StringDecomposer.iterateFormatted(arg0_m15d4352e1d2aae02, arg2_m15d4352e1d2aae02, local4_1_m15d4352e1d2aae02);
      return local4_1_m15d4352e1d2aae02.getSplitPosition();
   }

   public float stringWidth(FormattedCharSequence arg0_md56bb94facebede9) {
      MutableFloat local2_1_md56bb94facebede9 = new MutableFloat();
      arg0_md56bb94facebede9.accept((arg1_m20e402a45dab71cd, arg2_m20e402a45dab71cd, arg3_m20e402a45dab71cd) -> {
         local2_1_md56bb94facebede9.add(this.widthProvider.getWidth(arg3_m20e402a45dab71cd, arg2_m20e402a45dab71cd));
         return true;
      });
      return local2_1_md56bb94facebede9.floatValue();
   }

   public void splitLines(
      FormattedText arg0_m700e90a6b8c48d18, int arg1_m700e90a6b8c48d18, Style arg2_m700e90a6b8c48d18, BiConsumer<FormattedText, Boolean> arg3_m700e90a6b8c48d18
   ) {
      List<StringSplitter.LineComponent> local5_1_m700e90a6b8c48d18 = Lists.newArrayList();
      arg0_m700e90a6b8c48d18.visit((arg1_mbe5fb3afdf710c1b, arg2_mbe5fb3afdf710c1b) -> {
         if (!arg2_mbe5fb3afdf710c1b.isEmpty()) {
            local5_1_m700e90a6b8c48d18.add(new StringSplitter.LineComponent(arg2_mbe5fb3afdf710c1b, arg1_mbe5fb3afdf710c1b));
         }

         return Optional.empty();
      }, arg2_m700e90a6b8c48d18);
      StringSplitter.FlatComponents local6_2_m700e90a6b8c48d18 = new StringSplitter.FlatComponents(local5_1_m700e90a6b8c48d18);
      boolean local7_3_m700e90a6b8c48d18 = true;
      boolean local8_4_m700e90a6b8c48d18 = false;
      boolean local9_5_m700e90a6b8c48d18 = false;

      while (local7_3_m700e90a6b8c48d18) {
         local7_3_m700e90a6b8c48d18 = false;
         StringSplitter.LineBreakFinder local10_6_m700e90a6b8c48d18 = new StringSplitter.LineBreakFinder(arg1_m700e90a6b8c48d18);

         for (StringSplitter.LineComponent local12_8_m700e90a6b8c48d18 : local6_2_m700e90a6b8c48d18.parts) {
            boolean local13_9_m700e90a6b8c48d18 = StringDecomposer.iterateFormatted(
               local12_8_m700e90a6b8c48d18.contents, 0, local12_8_m700e90a6b8c48d18.style, arg2_m700e90a6b8c48d18, local10_6_m700e90a6b8c48d18
            );
            if (!local13_9_m700e90a6b8c48d18) {
               int local14_10_m700e90a6b8c48d18 = local10_6_m700e90a6b8c48d18.getSplitPosition();
               Style local15_11_m700e90a6b8c48d18 = local10_6_m700e90a6b8c48d18.getSplitStyle();
               char local16_12_m700e90a6b8c48d18 = local6_2_m700e90a6b8c48d18.charAt(local14_10_m700e90a6b8c48d18);
               boolean local17_15_m700e90a6b8c48d18 = local16_12_m700e90a6b8c48d18 == '\n';
               boolean local18_19_m700e90a6b8c48d18 = local17_15_m700e90a6b8c48d18 || local16_12_m700e90a6b8c48d18 == ' ';
               local8_4_m700e90a6b8c48d18 = local17_15_m700e90a6b8c48d18;
               FormattedText local19_22_m700e90a6b8c48d18 = local6_2_m700e90a6b8c48d18.splitAt(
                  local14_10_m700e90a6b8c48d18, local18_19_m700e90a6b8c48d18 ? 1 : 0, local15_11_m700e90a6b8c48d18
               );
               arg3_m700e90a6b8c48d18.accept(local19_22_m700e90a6b8c48d18, local9_5_m700e90a6b8c48d18);
               local9_5_m700e90a6b8c48d18 = !local17_15_m700e90a6b8c48d18;
               local7_3_m700e90a6b8c48d18 = true;
               break;
            }

            local10_6_m700e90a6b8c48d18.addToOffset(local12_8_m700e90a6b8c48d18.contents.length());
         }
      }

      FormattedText local10_29_m700e90a6b8c48d18 = local6_2_m700e90a6b8c48d18.getRemainder();
      if (local10_29_m700e90a6b8c48d18 != null) {
         arg3_m700e90a6b8c48d18.accept(local10_29_m700e90a6b8c48d18, local9_5_m700e90a6b8c48d18);
      } else if (local8_4_m700e90a6b8c48d18) {
         arg3_m700e90a6b8c48d18.accept(FormattedText.EMPTY, false);
      }
   }

   public List<FormattedText> splitLines(
      FormattedText arg0_m5eec39c6a7fe9154, int arg1_m5eec39c6a7fe9154, Style arg2_m5eec39c6a7fe9154, FormattedText arg3_m5eec39c6a7fe9154
   ) {
      List<FormattedText> local5_1_m5eec39c6a7fe9154 = Lists.newArrayList();
      this.splitLines(
         arg0_m5eec39c6a7fe9154,
         arg1_m5eec39c6a7fe9154,
         arg2_m5eec39c6a7fe9154,
         (arg2_m792bcd5700c26606, arg3_m792bcd5700c26606) -> local5_1_m5eec39c6a7fe9154.add(
            arg3_m792bcd5700c26606 ? FormattedText.composite(arg3_m5eec39c6a7fe9154, arg2_m792bcd5700c26606) : arg2_m792bcd5700c26606
         )
      );
      return local5_1_m5eec39c6a7fe9154;
   }

   @Nullable
   public Style componentStyleAtWidth(FormattedText arg0_mc5c0acdb0e4d2454, int arg1_mc5c0acdb0e4d2454) {
      StringSplitter.WidthLimitedCharSink local3_1_mc5c0acdb0e4d2454 = new StringSplitter.WidthLimitedCharSink(arg1_mc5c0acdb0e4d2454);
      return arg0_mc5c0acdb0e4d2454.<Style>visit(
            (arg1_me8353d48fbfd53b1, arg2_me8353d48fbfd53b1) -> StringDecomposer.iterateFormatted(
                  arg2_me8353d48fbfd53b1, arg1_me8353d48fbfd53b1, local3_1_mc5c0acdb0e4d2454
               )
               ? Optional.empty()
               : Optional.of(arg1_me8353d48fbfd53b1),
            Style.EMPTY
         )
         .orElse(null);
   }

   @OnlyIn(Dist.CLIENT)
   static class FlatComponents {
      final List<StringSplitter.LineComponent> parts;
      private String flatParts;

      public FormattedText splitAt(int arg0_m325055c50c54934f, int arg1_m325055c50c54934f, Style arg2_m325055c50c54934f) {
         ComponentCollector local4_1_m325055c50c54934f = new ComponentCollector();
         ListIterator<StringSplitter.LineComponent> local5_2_m325055c50c54934f = this.parts.listIterator();
         int local6_3_m325055c50c54934f = arg0_m325055c50c54934f;
         boolean local7_4_m325055c50c54934f = false;

         while (local5_2_m325055c50c54934f.hasNext()) {
            StringSplitter.LineComponent local8_5_m325055c50c54934f = local5_2_m325055c50c54934f.next();
            String local9_6_m325055c50c54934f = local8_5_m325055c50c54934f.contents;
            int local10_7_m325055c50c54934f = local9_6_m325055c50c54934f.length();
            if (!local7_4_m325055c50c54934f) {
               if (local6_3_m325055c50c54934f > local10_7_m325055c50c54934f) {
                  local4_1_m325055c50c54934f.append(local8_5_m325055c50c54934f);
                  local5_2_m325055c50c54934f.remove();
                  local6_3_m325055c50c54934f -= local10_7_m325055c50c54934f;
               } else {
                  String local11_9_m325055c50c54934f = local9_6_m325055c50c54934f.substring(0, local6_3_m325055c50c54934f);
                  if (!local11_9_m325055c50c54934f.isEmpty()) {
                     local4_1_m325055c50c54934f.append(FormattedText.of(local11_9_m325055c50c54934f, local8_5_m325055c50c54934f.style));
                  }

                  local6_3_m325055c50c54934f += arg1_m325055c50c54934f;
                  local7_4_m325055c50c54934f = true;
               }
            }

            if (local7_4_m325055c50c54934f) {
               if (local6_3_m325055c50c54934f <= local10_7_m325055c50c54934f) {
                  String local11_12_m325055c50c54934f = local9_6_m325055c50c54934f.substring(local6_3_m325055c50c54934f);
                  if (local11_12_m325055c50c54934f.isEmpty()) {
                     local5_2_m325055c50c54934f.remove();
                  } else {
                     local5_2_m325055c50c54934f.set(new StringSplitter.LineComponent(local11_12_m325055c50c54934f, arg2_m325055c50c54934f));
                  }
                  break;
               }

               local5_2_m325055c50c54934f.remove();
               local6_3_m325055c50c54934f -= local10_7_m325055c50c54934f;
            }
         }

         this.flatParts = this.flatParts.substring(arg0_m325055c50c54934f + arg1_m325055c50c54934f);
         return local4_1_m325055c50c54934f.getResultOrEmpty();
      }

      @Nullable
      public FormattedText getRemainder() {
         ComponentCollector local1_1_md5d4982c8f64b988 = new ComponentCollector();
         this.parts.forEach(local1_1_md5d4982c8f64b988::append);
         this.parts.clear();
         return local1_1_md5d4982c8f64b988.getResult();
      }

      public FlatComponents(List<StringSplitter.LineComponent> arg0_m0ae8eadf8e67241f) {
         this.parts = arg0_m0ae8eadf8e67241f;
         this.flatParts = arg0_m0ae8eadf8e67241f.stream().map(arg0_mf5c1c0573c2475f0 -> arg0_mf5c1c0573c2475f0.contents).collect(Collectors.joining());
      }

      public char charAt(int arg0_m9cd33a76f379d782) {
         return this.flatParts.charAt(arg0_m9cd33a76f379d782);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class LineBreakFinder implements FormattedCharSink {
      private final float maxWidth;
      private int lineBreak = -1;
      private Style lineBreakStyle = Style.EMPTY;
      private boolean hadNonZeroWidthChar;
      private float width;
      private int lastSpace = -1;
      private Style lastSpaceStyle = Style.EMPTY;
      private int nextChar;
      private int offset;

      private boolean finishIteration(int arg0_m799da14ca217e8d6, Style arg1_m799da14ca217e8d6) {
         this.lineBreak = arg0_m799da14ca217e8d6;
         this.lineBreakStyle = arg1_m799da14ca217e8d6;
         return false;
      }

      public int getSplitPosition() {
         return this.lineBreakFound() ? this.lineBreak : this.nextChar;
      }

      public Style getSplitStyle() {
         return this.lineBreakStyle;
      }

      public LineBreakFinder(float arg1_mcb06c9e460084511) {
         this.maxWidth = Math.max(arg1_mcb06c9e460084511, 1.0F);
      }

      public void addToOffset(int arg0_mfaea73d7383123aa) {
         this.offset += arg0_mfaea73d7383123aa;
      }

      @Override
      public boolean accept(int arg0_m84939b1a96a79bb4, Style arg1_m84939b1a96a79bb4, int arg2_m84939b1a96a79bb4) {
         int local4_1_m84939b1a96a79bb4 = arg0_m84939b1a96a79bb4 + this.offset;
         switch (arg2_m84939b1a96a79bb4) {
            case 10:
               return this.finishIteration(local4_1_m84939b1a96a79bb4, arg1_m84939b1a96a79bb4);
            case 32:
               this.lastSpace = local4_1_m84939b1a96a79bb4;
               this.lastSpaceStyle = arg1_m84939b1a96a79bb4;
            default:
               float local5_5_m84939b1a96a79bb4 = StringSplitter.this.widthProvider.getWidth(arg2_m84939b1a96a79bb4, arg1_m84939b1a96a79bb4);
               this.width += local5_5_m84939b1a96a79bb4;
               if (this.hadNonZeroWidthChar && this.width > this.maxWidth) {
                  return this.lastSpace != -1
                     ? this.finishIteration(this.lastSpace, this.lastSpaceStyle)
                     : this.finishIteration(local4_1_m84939b1a96a79bb4, arg1_m84939b1a96a79bb4);
               } else {
                  this.hadNonZeroWidthChar |= local5_5_m84939b1a96a79bb4 != 0.0F;
                  this.nextChar = local4_1_m84939b1a96a79bb4 + Character.charCount(arg2_m84939b1a96a79bb4);
                  return true;
               }
         }
      }

      private boolean lineBreakFound() {
         return this.lineBreak != -1;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class LineComponent implements FormattedText {
      final String contents;
      final Style style;

      @Override
      public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> var1, Style var2) {
         return var1.accept(this.style.applyTo(var2), this.contents);
      }

      @Override
      public <T> Optional<T> visit(FormattedText.ContentConsumer<T> var1) {
         return var1.accept(this.contents);
      }

      public LineComponent(String var1, Style var2) {
         this.contents = var1;
         this.style = var2;
      }
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface LinePosConsumer {
      void accept(Style var1, int var2, int var3);
   }

   @OnlyIn(Dist.CLIENT)
   class WidthLimitedCharSink implements FormattedCharSink {
      private float maxWidth;
      private int position;

      @Override
      public boolean accept(int arg0_mcac2ac644da00f65, Style arg1_mcac2ac644da00f65, int arg2_mcac2ac644da00f65) {
         this.maxWidth = this.maxWidth - StringSplitter.this.widthProvider.getWidth(arg2_mcac2ac644da00f65, arg1_mcac2ac644da00f65);
         if (this.maxWidth >= 0.0F) {
            this.position = arg0_mcac2ac644da00f65 + Character.charCount(arg2_mcac2ac644da00f65);
            return true;
         } else {
            return false;
         }
      }

      public int getPosition() {
         return this.position;
      }

      public WidthLimitedCharSink(float arg1_m0b2caabf5113e367) {
         this.maxWidth = arg1_m0b2caabf5113e367;
      }

      public void resetPosition() {
         this.position = 0;
      }
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface WidthProvider {
      float getWidth(int var1, Style var2);
   }
}
