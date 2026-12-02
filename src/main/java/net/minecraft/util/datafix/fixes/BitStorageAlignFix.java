package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.stream.LongStream;
import net.minecraft.util.Mth;

public class BitStorageAlignFix extends DataFix {
   private static final int BIT_TO_LONG_SHIFT = 6;
   private static final int SECTION_WIDTH = 16;
   private static final int SECTION_HEIGHT = 16;
   private static final int SECTION_SIZE = 4096;
   private static final int HEIGHTMAP_BITS = 9;
   private static final int HEIGHTMAP_SIZE = 256;

   private Typed<?> updateHeightmaps(Typed<?> arg0_m6a847b4f6051c338) {
      return arg0_m6a847b4f6051c338.update(
         DSL.remainderFinder(),
         arg0_mcb5abfdd0241900a -> arg0_mcb5abfdd0241900a.update(
            "Heightmaps",
            arg1_m2f305e9e57f8bc93 -> arg1_m2f305e9e57f8bc93.updateMapValues(
               arg1_m9b8f025932910b55 -> arg1_m9b8f025932910b55.mapSecond(
                  arg1_mbbf6074dcab60e65 -> updateBitStorage(arg0_mcb5abfdd0241900a, (Dynamic<?>)arg1_mbbf6074dcab60e65, 256, 9)
               )
            )
         )
      );
   }

   private static Typed<?> updateSections(
      OpticFinder<?> arg0_m683630acc07b4935,
      OpticFinder<?> arg1_m683630acc07b4935,
      OpticFinder<List<Pair<String, Dynamic<?>>>> arg2_m683630acc07b4935,
      Typed<?> arg3_m683630acc07b4935
   ) {
      return arg3_m683630acc07b4935.updateTyped(
         arg0_m683630acc07b4935,
         arg2_m50e8fac65d0fb808 -> arg2_m50e8fac65d0fb808.updateTyped(
            arg1_m683630acc07b4935,
            arg1_m9d36ce2134f7a027 -> {
               int local2_1_m9d36ce2134f7a027 = arg1_m9d36ce2134f7a027.getOptional(arg2_m683630acc07b4935)
                  .map(arg0_m9e4f9d87d9771acd -> Math.max(4, DataFixUtils.ceillog2(arg0_m9e4f9d87d9771acd.size())))
                  .orElse(0);
               return local2_1_m9d36ce2134f7a027 != 0 && !Mth.isPowerOfTwo(local2_1_m9d36ce2134f7a027)
                  ? arg1_m9d36ce2134f7a027.update(
                     DSL.remainderFinder(),
                     arg1_mb5e07a068a723760 -> arg1_mb5e07a068a723760.update(
                        "BlockStates",
                        arg2_m3a9cf92aa9192f5e -> updateBitStorage(arg1_mb5e07a068a723760, arg2_m3a9cf92aa9192f5e, 4096, local2_1_m9d36ce2134f7a027)
                     )
                  )
                  : arg1_m9d36ce2134f7a027;
            }
         )
      );
   }

   public static long[] addPadding(int arg0_m4b558f2bdb418e1f, int arg1_m4b558f2bdb418e1f, long[] arg2_m4b558f2bdb418e1f) {
      int local3_1_m4b558f2bdb418e1f = arg2_m4b558f2bdb418e1f.length;
      if (local3_1_m4b558f2bdb418e1f == 0) {
         return arg2_m4b558f2bdb418e1f;
      }

      long local4_3_m4b558f2bdb418e1f = (1L << arg1_m4b558f2bdb418e1f) - 1L;
      int local6_4_m4b558f2bdb418e1f = 64 / arg1_m4b558f2bdb418e1f;
      int local7_5_m4b558f2bdb418e1f = (arg0_m4b558f2bdb418e1f + local6_4_m4b558f2bdb418e1f - 1) / local6_4_m4b558f2bdb418e1f;
      long[] local8_6_m4b558f2bdb418e1f = new long[local7_5_m4b558f2bdb418e1f];
      int local9_7_m4b558f2bdb418e1f = 0;
      int local10_8_m4b558f2bdb418e1f = 0;
      long local11_9_m4b558f2bdb418e1f = 0L;
      int local13_10_m4b558f2bdb418e1f = 0;
      long local14_11_m4b558f2bdb418e1f = arg2_m4b558f2bdb418e1f[0];
      long local16_14_m4b558f2bdb418e1f = local3_1_m4b558f2bdb418e1f > 1 ? arg2_m4b558f2bdb418e1f[1] : 0L;

      for (int local18_15_m4b558f2bdb418e1f = 0; local18_15_m4b558f2bdb418e1f < arg0_m4b558f2bdb418e1f; local18_15_m4b558f2bdb418e1f++) {
         int local19_16_m4b558f2bdb418e1f = local18_15_m4b558f2bdb418e1f * arg1_m4b558f2bdb418e1f;
         int local20_17_m4b558f2bdb418e1f = local19_16_m4b558f2bdb418e1f >> 6;
         int local21_18_m4b558f2bdb418e1f = (local18_15_m4b558f2bdb418e1f + 1) * arg1_m4b558f2bdb418e1f - 1 >> 6;
         int local22_19_m4b558f2bdb418e1f = local19_16_m4b558f2bdb418e1f ^ local20_17_m4b558f2bdb418e1f << 6;
         if (local20_17_m4b558f2bdb418e1f != local13_10_m4b558f2bdb418e1f) {
            local14_11_m4b558f2bdb418e1f = local16_14_m4b558f2bdb418e1f;
            local16_14_m4b558f2bdb418e1f = local20_17_m4b558f2bdb418e1f + 1 < local3_1_m4b558f2bdb418e1f
               ? arg2_m4b558f2bdb418e1f[local20_17_m4b558f2bdb418e1f + 1]
               : 0L;
            local13_10_m4b558f2bdb418e1f = local20_17_m4b558f2bdb418e1f;
         }

         long local23_23_m4b558f2bdb418e1f;
         if (local20_17_m4b558f2bdb418e1f == local21_18_m4b558f2bdb418e1f) {
            local23_23_m4b558f2bdb418e1f = local14_11_m4b558f2bdb418e1f >>> local22_19_m4b558f2bdb418e1f & local4_3_m4b558f2bdb418e1f;
         } else {
            int local25_25_m4b558f2bdb418e1f = 64 - local22_19_m4b558f2bdb418e1f;
            local23_23_m4b558f2bdb418e1f = (
                  local14_11_m4b558f2bdb418e1f >>> local22_19_m4b558f2bdb418e1f | local16_14_m4b558f2bdb418e1f << local25_25_m4b558f2bdb418e1f
               )
               & local4_3_m4b558f2bdb418e1f;
         }

         int local25_27_m4b558f2bdb418e1f = local10_8_m4b558f2bdb418e1f + arg1_m4b558f2bdb418e1f;
         if (local25_27_m4b558f2bdb418e1f >= 64) {
            local8_6_m4b558f2bdb418e1f[local9_7_m4b558f2bdb418e1f++] = local11_9_m4b558f2bdb418e1f;
            local11_9_m4b558f2bdb418e1f = local23_23_m4b558f2bdb418e1f;
            local10_8_m4b558f2bdb418e1f = arg1_m4b558f2bdb418e1f;
         } else {
            local11_9_m4b558f2bdb418e1f |= local23_23_m4b558f2bdb418e1f << local10_8_m4b558f2bdb418e1f;
            local10_8_m4b558f2bdb418e1f = local25_27_m4b558f2bdb418e1f;
         }
      }

      if (local11_9_m4b558f2bdb418e1f != 0L) {
         local8_6_m4b558f2bdb418e1f[local9_7_m4b558f2bdb418e1f] = local11_9_m4b558f2bdb418e1f;
      }

      return local8_6_m4b558f2bdb418e1f;
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_mde2e15178c6f4688 = this.getInputSchema().getType(References.CHUNK);
      Type<?> local2_2_mde2e15178c6f4688 = local1_1_mde2e15178c6f4688.findFieldType("Level");
      OpticFinder<?> local3_3_mde2e15178c6f4688 = DSL.fieldFinder("Level", local2_2_mde2e15178c6f4688);
      OpticFinder<?> local4_4_mde2e15178c6f4688 = local3_3_mde2e15178c6f4688.type().findField("Sections");
      Type<?> local5_5_mde2e15178c6f4688 = ((ListType)local4_4_mde2e15178c6f4688.type()).getElement();
      OpticFinder<?> local6_6_mde2e15178c6f4688 = DSL.typeFinder(local5_5_mde2e15178c6f4688);
      Type<Pair<String, Dynamic<?>>> local7_7_mde2e15178c6f4688 = DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType());
      OpticFinder<List<Pair<String, Dynamic<?>>>> local8_8_mde2e15178c6f4688 = DSL.fieldFinder("Palette", DSL.list(local7_7_mde2e15178c6f4688));
      return this.fixTypeEverywhereTyped(
         "BitStorageAlignFix",
         local1_1_mde2e15178c6f4688,
         this.getOutputSchema().getType(References.CHUNK),
         arg4_m2066d2812bd45bc9 -> arg4_m2066d2812bd45bc9.updateTyped(
            local3_3_mde2e15178c6f4688,
            arg3_m33136b8ee7c8fbf1 -> this.updateHeightmaps(
               updateSections(local4_4_mde2e15178c6f4688, local6_6_mde2e15178c6f4688, local8_8_mde2e15178c6f4688, arg3_m33136b8ee7c8fbf1)
            )
         )
      );
   }

   private static Dynamic<?> updateBitStorage(
      Dynamic<?> arg0_m0da518a1af930e69, Dynamic<?> arg1_m0da518a1af930e69, int arg2_m0da518a1af930e69, int arg3_m0da518a1af930e69
   ) {
      long[] local4_1_m0da518a1af930e69 = arg1_m0da518a1af930e69.asLongStream().toArray();
      long[] local5_2_m0da518a1af930e69 = addPadding(arg2_m0da518a1af930e69, arg3_m0da518a1af930e69, local4_1_m0da518a1af930e69);
      return arg0_m0da518a1af930e69.createLongList(LongStream.of(local5_2_m0da518a1af930e69));
   }

   public BitStorageAlignFix(Schema arg0_m15ebfd6698b770b3) {
      super(arg0_m15ebfd6698b770b3, false);
   }
}
