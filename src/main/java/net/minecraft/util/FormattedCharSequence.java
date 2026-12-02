package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.List;
import net.minecraft.network.chat.Style;

@FunctionalInterface
public interface FormattedCharSequence {
   FormattedCharSequence EMPTY = arg0_m19aa9987174568f5 -> true;

   static FormattedCharSequence forward(String arg0_m506108be54f98107, Style arg1_m506108be54f98107, Int2IntFunction arg2_m506108be54f98107) {
      return arg0_m506108be54f98107.isEmpty()
         ? EMPTY
         : arg3_mdc915cee3f63929b -> StringDecomposer.iterate(
            arg0_m506108be54f98107, arg1_m506108be54f98107, decorateOutput(arg3_mdc915cee3f63929b, arg2_m506108be54f98107)
         );
   }

   static FormattedCharSequence fromList(List<FormattedCharSequence> arg0_m44fcaa4c5757ea40) {
      return arg1_m3cc27d9f1f1636a1 -> {
         for (FormattedCharSequence local3_2_m3cc27d9f1f1636a1 : arg0_m44fcaa4c5757ea40) {
            if (!local3_2_m3cc27d9f1f1636a1.accept(arg1_m3cc27d9f1f1636a1)) {
               return false;
            }
         }

         return true;
      };
   }

   static FormattedCharSequence codepoint(int arg0_mf08a91105d57a71b, Style arg1_mf08a91105d57a71b) {
      return arg2_m13ade4c8fd521ffd -> arg2_m13ade4c8fd521ffd.accept(0, arg1_mf08a91105d57a71b, arg0_mf08a91105d57a71b);
   }

   static FormattedCharSequence composite(FormattedCharSequence arg0_m40ad50618dddc12d) {
      return arg0_m40ad50618dddc12d;
   }

   static FormattedCharSequence fromPair(FormattedCharSequence arg0_m1adaa4d3e5e88f2f, FormattedCharSequence arg1_m1adaa4d3e5e88f2f) {
      return arg2_m47fe0e2fd940a0c2 -> arg0_m1adaa4d3e5e88f2f.accept(arg2_m47fe0e2fd940a0c2) && arg1_m1adaa4d3e5e88f2f.accept(arg2_m47fe0e2fd940a0c2);
   }

   boolean accept(FormattedCharSink var1);

   static FormattedCharSequence forward(String arg0_me428c191ab6c93ad, Style arg1_me428c191ab6c93ad) {
      return arg0_me428c191ab6c93ad.isEmpty()
         ? EMPTY
         : arg2_m78a36f40c9fb1521 -> StringDecomposer.iterate(arg0_me428c191ab6c93ad, arg1_me428c191ab6c93ad, arg2_m78a36f40c9fb1521);
   }

   static FormattedCharSequence composite() {
      return EMPTY;
   }

   static FormattedCharSink decorateOutput(FormattedCharSink arg0_m828de852da377f37, Int2IntFunction arg1_m828de852da377f37) {
      return (arg2_md616fc5fd18a9fff, arg3_md616fc5fd18a9fff, arg4_md616fc5fd18a9fff) -> arg0_m828de852da377f37.accept(
         arg2_md616fc5fd18a9fff, arg3_md616fc5fd18a9fff, arg1_m828de852da377f37.apply(arg4_md616fc5fd18a9fff)
      );
   }

   static FormattedCharSequence backward(String arg0_meac3d656446f6924, Style arg1_meac3d656446f6924, Int2IntFunction arg2_meac3d656446f6924) {
      return arg0_meac3d656446f6924.isEmpty()
         ? EMPTY
         : arg3_mb388e2179614711b -> StringDecomposer.iterateBackwards(
            arg0_meac3d656446f6924, arg1_meac3d656446f6924, decorateOutput(arg3_mb388e2179614711b, arg2_meac3d656446f6924)
         );
   }

   static FormattedCharSequence backward(String arg0_meaf103a40a5b414a, Style arg1_meaf103a40a5b414a) {
      return arg0_meaf103a40a5b414a.isEmpty()
         ? EMPTY
         : arg2_m2588dfa0efca5995 -> StringDecomposer.iterateBackwards(arg0_meaf103a40a5b414a, arg1_meaf103a40a5b414a, arg2_m2588dfa0efca5995);
   }

   static FormattedCharSequence composite(List<FormattedCharSequence> arg0_mb194ad14b6a3b6c2) {
      int local1_1_mb194ad14b6a3b6c2 = arg0_mb194ad14b6a3b6c2.size();
      switch (local1_1_mb194ad14b6a3b6c2) {
         case 0:
            return EMPTY;
         case 1:
            return arg0_mb194ad14b6a3b6c2.get(0);
         case 2:
            return fromPair(arg0_mb194ad14b6a3b6c2.get(0), arg0_mb194ad14b6a3b6c2.get(1));
         default:
            return fromList(ImmutableList.copyOf(arg0_mb194ad14b6a3b6c2));
      }
   }

   static FormattedCharSequence composite(FormattedCharSequence arg0_me69cef9d360d5d03, FormattedCharSequence arg1_me69cef9d360d5d03) {
      return fromPair(arg0_me69cef9d360d5d03, arg1_me69cef9d360d5d03);
   }

   static FormattedCharSequence composite(FormattedCharSequence... arg0_m6eecc7b2ce031f99) {
      return fromList(ImmutableList.copyOf(arg0_m6eecc7b2ce031f99));
   }
}
