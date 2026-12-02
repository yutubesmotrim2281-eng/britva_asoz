package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;

public class OverreachingTickFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_madf1c9bafc151e3e = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_madf1c9bafc151e3e = local1_1_madf1c9bafc151e3e.findField("block_ticks");
      return this.fixTypeEverywhereTyped(
         "Handle ticks saved in the wrong chunk",
         local1_1_madf1c9bafc151e3e,
         arg1_m20298260a7df1bbf -> {
            Optional<? extends Typed<?>> local2_1_m20298260a7df1bbf = arg1_m20298260a7df1bbf.getOptionalTyped(local2_2_madf1c9bafc151e3e);
            Optional<? extends Dynamic<?>> local3_4_m20298260a7df1bbf = local2_1_m20298260a7df1bbf.isPresent()
               ? local2_1_m20298260a7df1bbf.get().write().result()
               : Optional.empty();
            return arg1_m20298260a7df1bbf.update(
               DSL.remainderFinder(),
               arg1_m72c7dd32869f0e7b -> {
                  int local2_1_m72c7dd32869f0e7b = arg1_m72c7dd32869f0e7b.get("xPos").asInt(0);
                  int local3_2_m72c7dd32869f0e7b = arg1_m72c7dd32869f0e7b.get("zPos").asInt(0);
                  Optional<? extends Dynamic<?>> local4_3_m72c7dd32869f0e7b = arg1_m72c7dd32869f0e7b.get("fluid_ticks").get().result();
                  arg1_m72c7dd32869f0e7b = extractOverreachingTicks(
                     arg1_m72c7dd32869f0e7b, local2_1_m72c7dd32869f0e7b, local3_2_m72c7dd32869f0e7b, local3_4_m20298260a7df1bbf, "neighbor_block_ticks"
                  );
                  return extractOverreachingTicks(
                     arg1_m72c7dd32869f0e7b, local2_1_m72c7dd32869f0e7b, local3_2_m72c7dd32869f0e7b, local4_3_m72c7dd32869f0e7b, "neighbor_fluid_ticks"
                  );
               }
            );
         }
      );
   }

   private static Dynamic<?> extractOverreachingTicks(
      Dynamic<?> arg0_m708bc8524a7d605a,
      int arg1_m708bc8524a7d605a,
      int arg2_m708bc8524a7d605a,
      Optional<? extends Dynamic<?>> arg3_m708bc8524a7d605a,
      String arg4_m708bc8524a7d605a
   ) {
      if (arg3_m708bc8524a7d605a.isPresent()) {
         List<? extends Dynamic<?>> local5_1_m708bc8524a7d605a = arg3_m708bc8524a7d605a.get().asStream().filter(arg2_m83d5e92b32a931ba -> {
            int local3_1_m83d5e92b32a931ba = arg2_m83d5e92b32a931ba.get("x").asInt(0);
            int local4_2_m83d5e92b32a931ba = arg2_m83d5e92b32a931ba.get("z").asInt(0);
            int local5_3_m83d5e92b32a931ba = Math.abs(arg1_m708bc8524a7d605a - (local3_1_m83d5e92b32a931ba >> 4));
            int local6_4_m83d5e92b32a931ba = Math.abs(arg2_m708bc8524a7d605a - (local4_2_m83d5e92b32a931ba >> 4));
            return (local5_3_m83d5e92b32a931ba != 0 || local6_4_m83d5e92b32a931ba != 0) && local5_3_m83d5e92b32a931ba <= 1 && local6_4_m83d5e92b32a931ba <= 1;
         }).toList();
         if (!local5_1_m708bc8524a7d605a.isEmpty()) {
            arg0_m708bc8524a7d605a = arg0_m708bc8524a7d605a.set(
               "UpgradeData",
               arg0_m708bc8524a7d605a.get("UpgradeData")
                  .orElseEmptyMap()
                  .set(arg4_m708bc8524a7d605a, arg0_m708bc8524a7d605a.createList(local5_1_m708bc8524a7d605a.stream()))
            );
         }
      }

      return arg0_m708bc8524a7d605a;
   }

   public OverreachingTickFix(Schema arg0_m577140949ebbffb6) {
      super(arg0_m577140949ebbffb6, false);
   }
}
