package net.minecraft.client.searchtree;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.Arrays;
import it.unimi.dsi.fastutil.Swapper;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparator;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SuffixArray<T> {
   private static final boolean DEBUG_COMPARISONS = Boolean.parseBoolean(System.getProperty("SuffixArray.printComparisons", "false"));
   private static final boolean DEBUG_ARRAY = Boolean.parseBoolean(System.getProperty("SuffixArray.printArray", "false"));
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int END_OF_TEXT_MARKER = -1;
   private static final int END_OF_DATA = -2;
   protected final List<T> list = Lists.newArrayList();
   private final IntList chars = new IntArrayList();
   private final IntList wordStarts = new IntArrayList();
   private IntList suffixToT = new IntArrayList();
   private IntList offsets = new IntArrayList();
   private int maxStringLength;

   private String getString(int arg0_mb371aedc416b1f11) {
      int local2_1_mb371aedc416b1f11 = this.offsets.getInt(arg0_mb371aedc416b1f11);
      int local3_2_mb371aedc416b1f11 = this.wordStarts.getInt(this.suffixToT.getInt(arg0_mb371aedc416b1f11));
      StringBuilder local4_3_mb371aedc416b1f11 = new StringBuilder();

      for (int local5_4_mb371aedc416b1f11 = 0; local3_2_mb371aedc416b1f11 + local5_4_mb371aedc416b1f11 < this.chars.size(); local5_4_mb371aedc416b1f11++) {
         if (local5_4_mb371aedc416b1f11 == local2_1_mb371aedc416b1f11) {
            local4_3_mb371aedc416b1f11.append('^');
         }

         int local6_6_mb371aedc416b1f11 = this.chars.getInt(local3_2_mb371aedc416b1f11 + local5_4_mb371aedc416b1f11);
         if (local6_6_mb371aedc416b1f11 == -1) {
            break;
         }

         local4_3_mb371aedc416b1f11.append((char)local6_6_mb371aedc416b1f11);
      }

      return local4_3_mb371aedc416b1f11.toString();
   }

   public void generate() {
      int local1_1_m8a99b5e58103e645 = this.chars.size();
      int[] local2_2_m8a99b5e58103e645 = new int[local1_1_m8a99b5e58103e645];
      int[] local3_3_m8a99b5e58103e645 = new int[local1_1_m8a99b5e58103e645];
      int[] local4_4_m8a99b5e58103e645 = new int[local1_1_m8a99b5e58103e645];
      int[] local5_5_m8a99b5e58103e645 = new int[local1_1_m8a99b5e58103e645];
      IntComparator local6_6_m8a99b5e58103e645 = (arg2_mc0e53609c9fb4393, arg3_mc0e53609c9fb4393) -> local3_3_m8a99b5e58103e645[arg2_mc0e53609c9fb4393]
            == local3_3_m8a99b5e58103e645[arg3_mc0e53609c9fb4393]
         ? Integer.compare(local4_4_m8a99b5e58103e645[arg2_mc0e53609c9fb4393], local4_4_m8a99b5e58103e645[arg3_mc0e53609c9fb4393])
         : Integer.compare(local3_3_m8a99b5e58103e645[arg2_mc0e53609c9fb4393], local3_3_m8a99b5e58103e645[arg3_mc0e53609c9fb4393]);
      Swapper local7_7_m8a99b5e58103e645 = (arg3_m3bad0fbf2aa78c27, arg4_m3bad0fbf2aa78c27) -> {
         if (arg3_m3bad0fbf2aa78c27 != arg4_m3bad0fbf2aa78c27) {
            int local5_1_m3bad0fbf2aa78c27 = local3_3_m8a99b5e58103e645[arg3_m3bad0fbf2aa78c27];
            local3_3_m8a99b5e58103e645[arg3_m3bad0fbf2aa78c27] = local3_3_m8a99b5e58103e645[arg4_m3bad0fbf2aa78c27];
            local3_3_m8a99b5e58103e645[arg4_m3bad0fbf2aa78c27] = local5_1_m3bad0fbf2aa78c27;
            local5_1_m3bad0fbf2aa78c27 = local4_4_m8a99b5e58103e645[arg3_m3bad0fbf2aa78c27];
            local4_4_m8a99b5e58103e645[arg3_m3bad0fbf2aa78c27] = local4_4_m8a99b5e58103e645[arg4_m3bad0fbf2aa78c27];
            local4_4_m8a99b5e58103e645[arg4_m3bad0fbf2aa78c27] = local5_1_m3bad0fbf2aa78c27;
            local5_1_m3bad0fbf2aa78c27 = local5_5_m8a99b5e58103e645[arg3_m3bad0fbf2aa78c27];
            local5_5_m8a99b5e58103e645[arg3_m3bad0fbf2aa78c27] = local5_5_m8a99b5e58103e645[arg4_m3bad0fbf2aa78c27];
            local5_5_m8a99b5e58103e645[arg4_m3bad0fbf2aa78c27] = local5_1_m3bad0fbf2aa78c27;
         }
      };

      for (int local8_8_m8a99b5e58103e645 = 0; local8_8_m8a99b5e58103e645 < local1_1_m8a99b5e58103e645; local8_8_m8a99b5e58103e645++) {
         local2_2_m8a99b5e58103e645[local8_8_m8a99b5e58103e645] = this.chars.getInt(local8_8_m8a99b5e58103e645);
      }

      int local8_10_m8a99b5e58103e645 = 1;

      for (int local9_11_m8a99b5e58103e645 = Math.min(local1_1_m8a99b5e58103e645, this.maxStringLength);
         local8_10_m8a99b5e58103e645 * 2 < local9_11_m8a99b5e58103e645;
         local8_10_m8a99b5e58103e645 *= 2
      ) {
         for (int local10_12_m8a99b5e58103e645 = 0;
            local10_12_m8a99b5e58103e645 < local1_1_m8a99b5e58103e645;
            local5_5_m8a99b5e58103e645[local10_12_m8a99b5e58103e645] = local10_12_m8a99b5e58103e645++
         ) {
            local3_3_m8a99b5e58103e645[local10_12_m8a99b5e58103e645] = local2_2_m8a99b5e58103e645[local10_12_m8a99b5e58103e645];
            local4_4_m8a99b5e58103e645[local10_12_m8a99b5e58103e645] = local10_12_m8a99b5e58103e645 + local8_10_m8a99b5e58103e645 < local1_1_m8a99b5e58103e645
               ? local2_2_m8a99b5e58103e645[local10_12_m8a99b5e58103e645 + local8_10_m8a99b5e58103e645]
               : -2;
         }

         Arrays.quickSort(0, local1_1_m8a99b5e58103e645, local6_6_m8a99b5e58103e645, local7_7_m8a99b5e58103e645);

         for (int local10_16_m8a99b5e58103e645 = 0; local10_16_m8a99b5e58103e645 < local1_1_m8a99b5e58103e645; local10_16_m8a99b5e58103e645++) {
            if (local10_16_m8a99b5e58103e645 > 0
               && local3_3_m8a99b5e58103e645[local10_16_m8a99b5e58103e645] == local3_3_m8a99b5e58103e645[local10_16_m8a99b5e58103e645 - 1]
               && local4_4_m8a99b5e58103e645[local10_16_m8a99b5e58103e645] == local4_4_m8a99b5e58103e645[local10_16_m8a99b5e58103e645 - 1]) {
               local2_2_m8a99b5e58103e645[local5_5_m8a99b5e58103e645[local10_16_m8a99b5e58103e645]] = local2_2_m8a99b5e58103e645[local5_5_m8a99b5e58103e645[local10_16_m8a99b5e58103e645
                  - 1]];
            } else {
               local2_2_m8a99b5e58103e645[local5_5_m8a99b5e58103e645[local10_16_m8a99b5e58103e645]] = local10_16_m8a99b5e58103e645;
            }
         }
      }

      IntList local9_21_m8a99b5e58103e645 = this.suffixToT;
      IntList local10_22_m8a99b5e58103e645 = this.offsets;
      this.suffixToT = new IntArrayList(local9_21_m8a99b5e58103e645.size());
      this.offsets = new IntArrayList(local10_22_m8a99b5e58103e645.size());

      for (int local11_23_m8a99b5e58103e645 = 0; local11_23_m8a99b5e58103e645 < local1_1_m8a99b5e58103e645; local11_23_m8a99b5e58103e645++) {
         int local12_24_m8a99b5e58103e645 = local5_5_m8a99b5e58103e645[local11_23_m8a99b5e58103e645];
         this.suffixToT.add(local9_21_m8a99b5e58103e645.getInt(local12_24_m8a99b5e58103e645));
         this.offsets.add(local10_22_m8a99b5e58103e645.getInt(local12_24_m8a99b5e58103e645));
      }

      if (DEBUG_ARRAY) {
         this.print();
      }
   }

   private int compare(String arg0_mf1b747d5b7fb9700, int arg1_mf1b747d5b7fb9700) {
      int local3_1_mf1b747d5b7fb9700 = this.wordStarts.getInt(this.suffixToT.getInt(arg1_mf1b747d5b7fb9700));
      int local4_2_mf1b747d5b7fb9700 = this.offsets.getInt(arg1_mf1b747d5b7fb9700);

      for (int local5_3_mf1b747d5b7fb9700 = 0; local5_3_mf1b747d5b7fb9700 < arg0_mf1b747d5b7fb9700.length(); local5_3_mf1b747d5b7fb9700++) {
         int local6_4_mf1b747d5b7fb9700 = this.chars.getInt(local3_1_mf1b747d5b7fb9700 + local4_2_mf1b747d5b7fb9700 + local5_3_mf1b747d5b7fb9700);
         if (local6_4_mf1b747d5b7fb9700 == -1) {
            return 1;
         }

         char local7_6_mf1b747d5b7fb9700 = arg0_mf1b747d5b7fb9700.charAt(local5_3_mf1b747d5b7fb9700);
         char local8_7_mf1b747d5b7fb9700 = (char)local6_4_mf1b747d5b7fb9700;
         if (local7_6_mf1b747d5b7fb9700 < local8_7_mf1b747d5b7fb9700) {
            return -1;
         }

         if (local7_6_mf1b747d5b7fb9700 > local8_7_mf1b747d5b7fb9700) {
            return 1;
         }
      }

      return 0;
   }

   public List<T> search(String arg0_mfd65385eafa6e8eb) {
      int local2_1_mfd65385eafa6e8eb = this.suffixToT.size();
      int local3_2_mfd65385eafa6e8eb = 0;
      int local4_3_mfd65385eafa6e8eb = local2_1_mfd65385eafa6e8eb;

      while (local3_2_mfd65385eafa6e8eb < local4_3_mfd65385eafa6e8eb) {
         int local5_4_mfd65385eafa6e8eb = local3_2_mfd65385eafa6e8eb + (local4_3_mfd65385eafa6e8eb - local3_2_mfd65385eafa6e8eb) / 2;
         int local6_5_mfd65385eafa6e8eb = this.compare(arg0_mfd65385eafa6e8eb, local5_4_mfd65385eafa6e8eb);
         if (DEBUG_COMPARISONS) {
            LOGGER.debug(
               "comparing lower \"{}\" with {} \"{}\": {}",
               arg0_mfd65385eafa6e8eb,
               local5_4_mfd65385eafa6e8eb,
               this.getString(local5_4_mfd65385eafa6e8eb),
               local6_5_mfd65385eafa6e8eb
            );
         }

         if (local6_5_mfd65385eafa6e8eb > 0) {
            local3_2_mfd65385eafa6e8eb = local5_4_mfd65385eafa6e8eb + 1;
         } else {
            local4_3_mfd65385eafa6e8eb = local5_4_mfd65385eafa6e8eb;
         }
      }

      if (local3_2_mfd65385eafa6e8eb >= 0 && local3_2_mfd65385eafa6e8eb < local2_1_mfd65385eafa6e8eb) {
         int local5_10_mfd65385eafa6e8eb = local3_2_mfd65385eafa6e8eb;
         local4_3_mfd65385eafa6e8eb = local2_1_mfd65385eafa6e8eb;

         while (local3_2_mfd65385eafa6e8eb < local4_3_mfd65385eafa6e8eb) {
            int local6_12_mfd65385eafa6e8eb = local3_2_mfd65385eafa6e8eb + (local4_3_mfd65385eafa6e8eb - local3_2_mfd65385eafa6e8eb) / 2;
            int local7_13_mfd65385eafa6e8eb = this.compare(arg0_mfd65385eafa6e8eb, local6_12_mfd65385eafa6e8eb);
            if (DEBUG_COMPARISONS) {
               LOGGER.debug(
                  "comparing upper \"{}\" with {} \"{}\": {}",
                  arg0_mfd65385eafa6e8eb,
                  local6_12_mfd65385eafa6e8eb,
                  this.getString(local6_12_mfd65385eafa6e8eb),
                  local7_13_mfd65385eafa6e8eb
               );
            }

            if (local7_13_mfd65385eafa6e8eb >= 0) {
               local3_2_mfd65385eafa6e8eb = local6_12_mfd65385eafa6e8eb + 1;
            } else {
               local4_3_mfd65385eafa6e8eb = local6_12_mfd65385eafa6e8eb;
            }
         }

         int local6_18_mfd65385eafa6e8eb = local3_2_mfd65385eafa6e8eb;
         IntSet local7_19_mfd65385eafa6e8eb = new IntOpenHashSet();

         for (int local8_20_mfd65385eafa6e8eb = local5_10_mfd65385eafa6e8eb;
            local8_20_mfd65385eafa6e8eb < local6_18_mfd65385eafa6e8eb;
            local8_20_mfd65385eafa6e8eb++
         ) {
            local7_19_mfd65385eafa6e8eb.add(this.suffixToT.getInt(local8_20_mfd65385eafa6e8eb));
         }

         int[] local8_22_mfd65385eafa6e8eb = local7_19_mfd65385eafa6e8eb.toIntArray();
         java.util.Arrays.sort(local8_22_mfd65385eafa6e8eb);
         Set<T> local9_23_mfd65385eafa6e8eb = Sets.newLinkedHashSet();

         for (int local13_25_mfd65385eafa6e8eb : local8_22_mfd65385eafa6e8eb) {
            local9_23_mfd65385eafa6e8eb.add(this.list.get(local13_25_mfd65385eafa6e8eb));
         }

         return Lists.newArrayList(local9_23_mfd65385eafa6e8eb);
      } else {
         return Collections.emptyList();
      }
   }

   public void add(T arg0_m877728c9d7e27e09, String arg1_m877728c9d7e27e09) {
      this.maxStringLength = Math.max(this.maxStringLength, arg1_m877728c9d7e27e09.length());
      int local3_1_m877728c9d7e27e09 = this.list.size();
      this.list.add(arg0_m877728c9d7e27e09);
      this.wordStarts.add(this.chars.size());

      for (int local4_2_m877728c9d7e27e09 = 0; local4_2_m877728c9d7e27e09 < arg1_m877728c9d7e27e09.length(); local4_2_m877728c9d7e27e09++) {
         this.suffixToT.add(local3_1_m877728c9d7e27e09);
         this.offsets.add(local4_2_m877728c9d7e27e09);
         this.chars.add(arg1_m877728c9d7e27e09.charAt(local4_2_m877728c9d7e27e09));
      }

      this.suffixToT.add(local3_1_m877728c9d7e27e09);
      this.offsets.add(arg1_m877728c9d7e27e09.length());
      this.chars.add(-1);
   }

   private void print() {
      for (int local1_1_mf095582ae66f40ab = 0; local1_1_mf095582ae66f40ab < this.suffixToT.size(); local1_1_mf095582ae66f40ab++) {
         LOGGER.debug("{} {}", local1_1_mf095582ae66f40ab, this.getString(local1_1_mf095582ae66f40ab));
      }

      LOGGER.debug("");
   }
}
