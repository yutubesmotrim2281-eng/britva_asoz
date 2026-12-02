package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.IntStream;

public class ChunkBiomeFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m61cf49278c090bdb = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_m61cf49278c090bdb = local1_1_m61cf49278c090bdb.findField("Level");
      return this.fixTypeEverywhereTyped(
         "Leaves fix",
         local1_1_m61cf49278c090bdb,
         arg1_mc0a2282ce71072c9 -> arg1_mc0a2282ce71072c9.updateTyped(
            local2_2_m61cf49278c090bdb,
            arg0_m70f8f34372b9b706 -> arg0_m70f8f34372b9b706.update(
               DSL.remainderFinder(),
               arg0_m22faa4c7bcb4b60a -> {
                  Optional<IntStream> local1_1_m22faa4c7bcb4b60a = arg0_m22faa4c7bcb4b60a.get("Biomes").asIntStreamOpt().result();
                  if (local1_1_m22faa4c7bcb4b60a.isEmpty()) {
                     return arg0_m22faa4c7bcb4b60a;
                  }

                  int[] local2_3_m22faa4c7bcb4b60a = local1_1_m22faa4c7bcb4b60a.get().toArray();
                  if (local2_3_m22faa4c7bcb4b60a.length != 256) {
                     return arg0_m22faa4c7bcb4b60a;
                  }

                  int[] local3_5_m22faa4c7bcb4b60a = new int[1024];

                  for (int local4_6_m22faa4c7bcb4b60a = 0; local4_6_m22faa4c7bcb4b60a < 4; local4_6_m22faa4c7bcb4b60a++) {
                     for (int local5_7_m22faa4c7bcb4b60a = 0; local5_7_m22faa4c7bcb4b60a < 4; local5_7_m22faa4c7bcb4b60a++) {
                        int local6_8_m22faa4c7bcb4b60a = (local5_7_m22faa4c7bcb4b60a << 2) + 2;
                        int local7_9_m22faa4c7bcb4b60a = (local4_6_m22faa4c7bcb4b60a << 2) + 2;
                        int local8_10_m22faa4c7bcb4b60a = local7_9_m22faa4c7bcb4b60a << 4 | local6_8_m22faa4c7bcb4b60a;
                        local3_5_m22faa4c7bcb4b60a[local4_6_m22faa4c7bcb4b60a << 2 | local5_7_m22faa4c7bcb4b60a] = local2_3_m22faa4c7bcb4b60a[local8_10_m22faa4c7bcb4b60a];
                     }
                  }

                  for (int local4_14_m22faa4c7bcb4b60a = 1; local4_14_m22faa4c7bcb4b60a < 64; local4_14_m22faa4c7bcb4b60a++) {
                     System.arraycopy(local3_5_m22faa4c7bcb4b60a, 0, local3_5_m22faa4c7bcb4b60a, local4_14_m22faa4c7bcb4b60a * 16, 16);
                  }

                  return arg0_m22faa4c7bcb4b60a.set("Biomes", arg0_m22faa4c7bcb4b60a.createIntList(Arrays.stream(local3_5_m22faa4c7bcb4b60a)));
               }
            )
         )
      );
   }

   public ChunkBiomeFix(Schema arg0_md08a959c85494fbc, boolean arg1_md08a959c85494fbc) {
      super(arg0_md08a959c85494fbc, arg1_md08a959c85494fbc);
   }
}
