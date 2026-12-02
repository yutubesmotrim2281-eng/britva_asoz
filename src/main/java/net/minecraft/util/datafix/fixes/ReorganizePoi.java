package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class ReorganizePoi extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<Pair<String, Dynamic<?>>> local1_1_m4f8caf99a5b4cdef = DSL.named(References.POI_CHUNK.typeName(), DSL.remainderType());
      if (!Objects.equals(local1_1_m4f8caf99a5b4cdef, this.getInputSchema().getType(References.POI_CHUNK))) {
         throw new IllegalStateException("Poi type is not what was expected.");
      } else {
         return this.fixTypeEverywhere(
            "POI reorganization",
            local1_1_m4f8caf99a5b4cdef,
            arg0_m6563452110bcf499 -> arg0_mea2048cbdceedcce -> arg0_mea2048cbdceedcce.mapSecond(ReorganizePoi::cap)
         );
      }
   }

   private static <T> Dynamic<T> cap(Dynamic<T> arg0_me856ff84e47c0bb0) {
      Map<Dynamic<T>, Dynamic<T>> local1_1_me856ff84e47c0bb0 = Maps.newHashMap();

      for (int local2_2_me856ff84e47c0bb0 = 0; local2_2_me856ff84e47c0bb0 < 16; local2_2_me856ff84e47c0bb0++) {
         String local3_3_me856ff84e47c0bb0 = String.valueOf(local2_2_me856ff84e47c0bb0);
         Optional<Dynamic<T>> local4_4_me856ff84e47c0bb0 = arg0_me856ff84e47c0bb0.get(local3_3_me856ff84e47c0bb0).result();
         if (local4_4_me856ff84e47c0bb0.isPresent()) {
            Dynamic<T> local5_5_me856ff84e47c0bb0 = local4_4_me856ff84e47c0bb0.get();
            Dynamic<T> local6_6_me856ff84e47c0bb0 = arg0_me856ff84e47c0bb0.createMap(
               ImmutableMap.of(arg0_me856ff84e47c0bb0.createString("Records"), local5_5_me856ff84e47c0bb0)
            );
            local1_1_me856ff84e47c0bb0.put(arg0_me856ff84e47c0bb0.createInt(local2_2_me856ff84e47c0bb0), local6_6_me856ff84e47c0bb0);
            arg0_me856ff84e47c0bb0 = arg0_me856ff84e47c0bb0.remove(local3_3_me856ff84e47c0bb0);
         }
      }

      return arg0_me856ff84e47c0bb0.set("Sections", arg0_me856ff84e47c0bb0.createMap(local1_1_me856ff84e47c0bb0));
   }

   public ReorganizePoi(Schema arg0_m1424774dba5a52c2, boolean arg1_m1424774dba5a52c2) {
      super(arg0_m1424774dba5a52c2, arg1_m1424774dba5a52c2);
   }
}
